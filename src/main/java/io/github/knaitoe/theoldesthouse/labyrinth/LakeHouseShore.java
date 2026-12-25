package io.github.knaitoe.theoldesthouse.labyrinth;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/**
 * 0.4.830: the land round the lake house's two lakes, in the woods of the northern Great Lakes: white pine over spruce and hemlock, paper birch
 * and red maple where the light gets in, sand, gravel and reeds at the water, and the big rounded stones the ice left. Everything here is laid
 * by slow noise, never cell by cell: the shore wanders, the ground rolls, and what grows changes from stretch to stretch.
 */
final class LakeHouseShore {
    private static final int F=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE|Block.UPDATE_SUPPRESS_DROPS;
    private LakeHouseShore(){}

    // ------------------------------------------------------------------------------------------------ noise
    static int hash(int x,int z,int salt){return IdahoShore.hash(x,salt*31+7,z);}
    /** A chance for one cell, 0 to 1. */
    static double chance(int x,int z,int salt){return (hash(x,z,salt)%10007)/10007.0;}
    private static double knot(int x,int z,int salt){return (hash(x,z,salt)%4001)/4000.0;}
    /** Slow noise, 0 to 1: it takes about {@code scale} blocks to go from one value to another. */
    static double drift(int x,int z,int scale,int salt){
        double gx=x/(double)scale,gz=z/(double)scale;int x0=(int)Math.floor(gx),z0=(int)Math.floor(gz);
        double u=gx-x0,v=gz-z0;u=u*u*(3-2*u);v=v*v*(3-2*v);
        double a=knot(x0,z0,salt),b=knot(x0+1,z0,salt),c=knot(x0,z0+1,salt),d=knot(x0+1,z0+1,salt);
        return (a+(b-a)*u)*(1-v)+(c+(d-c)*u)*v;
    }

    // ------------------------------------------------------------------------------------------------ the shape of it
    /** How freely the shore may wander at a spot: not at all by the dock and the culvert's two mouths, which stand where they always have. */
    private static double free(int x,int z){
        double k=1;for(int at:new int[]{-14,-102,-126}){double dx=x-.5,dz=(z-at)*.8;k=Math.min(k,Math.max(0,Math.min(1,(Math.sqrt(dx*dx+dz*dz)-10)/10)));}
        return k;
    }
    private static double wandering(int x,int z){return free(x,z)*((drift(x,z,18,1)-.5)*.5+(drift(x,z,5,2)-.5)*.03);}
    private static final int RIM=4,WIDE=LakeHouse.MAX_X-LakeHouse.MIN_X+1+2*RIM,LONG=1-LakeHouse.MIN_Z+2*RIM;
    /** Worked out once: the shape of the shore is asked for many times over while the place is laid. */
    private static final float[] WANDER=new float[WIDE*LONG];
    static{for(int i=0;i<WIDE;i++)for(int k=0;k<LONG;k++)WANDER[i*LONG+k]=(float)wandering(i+LakeHouse.MIN_X-RIM,k+LakeHouse.MIN_Z-RIM);}
    /** What the noise adds to a lake's depth: it moves the shore by up to five blocks, and leaves no pool or islet beside it. */
    static double wander(int x,int z){int i=x-LakeHouse.MIN_X+RIM,k=z-LakeHouse.MIN_Z+RIM;return i>=0&&i<WIDE&&k>=0&&k<LONG?WANDER[i*LONG+k]:wandering(x,z);}
    /** About how far a cell is from the nearest water, in blocks. */
    static double inland(int x,int z){return Math.max(0,-Math.max(LakeHouse.clearDepth(x,z),LakeHouse.thirdDepth(x,z))*20);}
    /** The land's height: at the water's own level beside it, so that anybody can climb out anywhere, rolling a little further in, and banked up at the edges of the place. */
    static int height(int x,int z){
        double in=inland(x,z);
        double roll=3.2*Math.max(0,drift(x,z,19,5)-.25)*Math.max(0,Math.min(1,(in-2)/8));
        double r=Math.max(0,Math.min(19,17-edge(x,z))),bank=.5*r*r/(r+7);
        // The boathouse's own ground and the approaches to the culvert's mouths are level.
        double level=Math.min(part((Math.max(Math.abs(x)-11,-15-z))/8.0),part((Math.max(Math.abs(x-.5)-8,Math.max(z+94,-134-z)))/8.0));
        int h=-1+(int)Math.round((roll+bank)*level*Math.max(0,Math.min(1,in-1)));
        // The service drive goes on both ways as a grown-over track, till it comes to the bank.
        double track=drive(x,z);return track<0?h:Math.max(h,(int)Math.min(2,track)-Math.max(0,(Math.abs(x)-38)/4));
    }
    private static double part(double k){return Math.max(0,Math.min(1,k));}
    /** The service drive's bank, counted from its foot: it runs in and out along its length, no two stretches alike, but stands even behind the culvert's headwalls. */
    private static double drive(int x,int z){return 8-Math.abs(z+112)-2.7*drift(x,z<-112?1000:0,7,44)*part((Math.abs(x-.5)-6)/4);}
    static int slope(int x,int z){return Math.max(-1,(int)Math.floor(Math.min(2,drive(x,z))));}
    /** The lowest ground beside a cell of land that is lower than its own: down to there it is seen from the side. */
    static int lowestBeside(int x,int z,int own){
        int low=own;
        for(var d:Direction.Plane.HORIZONTAL){int nx=x+d.getStepX(),nz=z+d.getStepZ();if(nx>=LakeHouse.MIN_X&&nx<=LakeHouse.MAX_X&&nz>=LakeHouse.MIN_Z&&nz<=0&&(!wet(nx,nz)||LakeHouse.embankment(nx,nz)))low=Math.min(low,LakeHouse.surface(nx,nz));}
        return low;
    }
    static BlockState ledge(int x,int z){double n=drift(x,z,5,48);return (n<.45?Blocks.STONE:n<.8?Blocks.ANDESITE:Blocks.MOSSY_COBBLESTONE).defaultBlockState();}
    /** A lake's bed rises and sinks a little on its way down, so that it goes down in no even steps. */
    static double swell(int x,int z,double depth){return Math.min(1,depth*8)*2.6*(drift(x,z,7,47)-.5);}
    /** About how far a cell is from the edge of the place. The south side has the boathouse against it: the bank comes up to either side of that. */
    static double edge(int x,int z){
        double south=-z+Math.max(0,20-Math.abs(x))*1.2;
        return Math.min(Math.min(x-LakeHouse.MIN_X,LakeHouse.MAX_X-x),Math.min(z-LakeHouse.MIN_Z,south))+(drift(x,z,14,6)-.5)*7;
    }

    // ------------------------------------------------------------------------------------------------ what lies on it
    static boolean third(int z){return z<-112;}
    /** Where the reeds stand: in some stretches of the shore, never by the dock, the mouths of the culvert or where a canoe is brought in. */
    static double reeds(int x,int z){return free(x,z)<.35?0:Math.max(0,Math.min(1,(drift(x,z,12,third(z)?11:10)-.52)*5));}
    /** The first cells of land beside the water. */
    private static BlockState strand(int x,int z){
        double n=drift(x,z,13,12);
        if(z>-24)return Blocks.SAND.defaultBlockState();
        if(reeds(x,z)>.2)return Blocks.MUD.defaultBlockState();
        if(third(z))return (n<.34?Blocks.GRAVEL:n<.62?Blocks.MUD:Blocks.MOSS_BLOCK).defaultBlockState();
        return (n<.3?Blocks.SAND:n<.62?Blocks.GRAVEL:Blocks.GRASS_BLOCK).defaultBlockState();
    }
    /** The top of the ground anywhere: the strand, then grass in the open and needles, duff and moss under the trees. */
    static BlockState ground(int x,int z){
        // The track the service drive goes on as: two ruts with grass between them.
        if(Math.abs(z+112)<=2&&Math.abs(x)<=46)return (Math.abs(z+112)==1?(drift(x,z,5,18)<.4?Blocks.GRAVEL:Blocks.COARSE_DIRT):Blocks.GRASS_BLOCK).defaultBlockState();
        // Stone dumped on the drive's bank to either side of the culvert, so that no high water takes it.
        if(LakeHouse.embankment(x,z)&&Math.abs(z+112)>3&&Math.abs(x-.5)<6+10*drift(x,z<-112?1000:0,6,45)){
            double k=chance(x,z,46);return (k<.34?Blocks.ANDESITE:k<.6?Blocks.COBBLESTONE:k<.8?Blocks.MOSSY_COBBLESTONE:Blocks.STONE).defaultBlockState();
        }
        double in=inland(x,z);
        double strand=1.4+drift(x,z,7,13)*(z>-24?2.6:1.6);
        if(in<strand)return strand(x,z);
        double n=drift(x,z,9,14)+.18*(drift(x,z,3,15)-.5);
        if(third(z))return (n<.24?Blocks.MOSS_BLOCK:n<.72?Blocks.PODZOL:n<.84?Blocks.COARSE_DIRT:Blocks.GRASS_BLOCK).defaultBlockState();
        return (n<.14?Blocks.MOSS_BLOCK:n<.4?Blocks.PODZOL:n<.47?Blocks.COARSE_DIRT:Blocks.GRASS_BLOCK).defaultBlockState();
    }
    /** What is under that. */
    static BlockState soil(BlockState top){return (top.is(Blocks.SAND)?Blocks.SAND:top.is(Blocks.GRAVEL)?Blocks.GRAVEL:Blocks.DIRT).defaultBlockState();}
    /** The clear lake's bed: clean sand, gravel in drifts, and mud where the reeds root. */
    static BlockState clearBottom(int x,int z){
        if(reeds(x,z)>.2&&LakeHouse.clearDepth(x,z)<.2)return Blocks.MUD.defaultBlockState();
        double n=drift(x,z,8,16);return (n<.3?Blocks.GRAVEL:n>.86?Blocks.CLAY:Blocks.SAND).defaultBlockState();
    }
    /** The third lake's: silt over everything, clay and dead leaves in drifts. */
    static BlockState thirdBottom(int x,int z){double n=drift(x,z,8,17);return (n<.26?Blocks.CLAY:n<.72?Blocks.MUD:n<.86?Blocks.DIRT:Blocks.GRAVEL).defaultBlockState();}
    /** How far out a lake stays one block deep: a step or two, and further where the reeds stand. */
    static double shelf(int x,int z){return .03+.09*reeds(x,z);}

    // ------------------------------------------------------------------------------------------------ what grows
    private static BlockState at(ServerLevel l,BlockPos b,int x,int y,int z){return BuildBlocks.state(l,b.offset(x,y,z));}
    private static void set(ServerLevel l,BlockPos b,int x,int y,int z,BlockState s){if(z<1)BuildBlocks.set(l,b.offset(x,y,z),s,F);}
    private static void leaf(ServerLevel l,BlockPos b,int x,int y,int z,Block leaves){
        if(x>=LakeHouse.MIN_X&&x<=LakeHouse.MAX_X&&z>=LakeHouse.MIN_Z&&y<=LakeHouse.MAX_Y&&at(l,b,x,y,z).isAir())set(l,b,x,y,z,leaves.defaultBlockState().setValue(LeavesBlock.PERSISTENT,true));
    }
    private static boolean wet(int x,int z){return LakeHouse.clearLake(x,z)||LakeHouse.thirdLake(x,z)||LakeHouse.channel(x,z);}
    /** Where a tree may stand: off the water's edge, the boathouse's ground, the drive and its track, and the banks beside the culvert's mouths. */
    private static boolean woody(int x,int z){
        if(wet(x,z)||LakeHouse.embankment(x,z)||Math.abs(x)<=10&&z>=-14)return false;
        if(Math.abs(z+112)<=4&&Math.abs(x)<=44||Math.abs(x-.5)<=8&&z<=-95&&z>=-129)return false;
        return inland(x,z)>=2.2;
    }
    /** Everything that stands on the land, once the buildings are there. */
    static void grow(ServerLevel l,BlockPos b){
        BuildBlocks.part(l,()->stones(l,b));strips(l,x->reeds(l,b,x));BuildBlocks.parts(l,()->timber(l,b),()->woods(l,b));strips(l,x->thicket(l,b,x));BuildBlocks.part(l,()->brush(l,b));strips(l,x->undergrowth(l,b,x));
    }
    /** What goes over every column of the shore, a strip of it at a time. */
    private static void strips(ServerLevel l,java.util.function.IntConsumer row){BuildBlocks.parts(l,LakeHouse.MIN_X,LakeHouse.MAX_X,12,row);}
    /** Where the place ends the woods close: young spruce and alder so thick that nothing shows through, running in and out as the edge of any thicket does. */
    private static void thicket(ServerLevel l,BlockPos b,int x){
        for(int z=LakeHouse.MIN_Z;z<=0;z++){
            int rim=Math.min(Math.min(x-LakeHouse.MIN_X,LakeHouse.MAX_X-x),Math.min(z-LakeHouse.MIN_Z,-z));double deep=1.2+3.6*drift(x,z,6,89);
            if(rim>deep||wet(x,z)||Math.abs(x)<=8&&z>=-12)continue;
            int foot=LakeHouse.surface(x,z)+1,tall=2+(int)Math.round(2.4*drift(x,z,4,90)+1.4*(1-rim/deep));var leaves=drift(x,z,11,91)<(third(z)?.75:.45)?Blocks.SPRUCE_LEAVES:Blocks.OAK_LEAVES;
            for(int y=foot;y<foot+tall;y++)leaf(l,b,x,y,z,leaves);
        }
    }
    /** Bushes on the banks by the culvert's mouths, which half hide them; the channel, its walls and the headwalls are left clear. */
    private static void brush(ServerLevel l,BlockPos b){
        for(int side:new int[]{0,1})for(int gx=-22;gx<=22;gx+=5){
            int x=gx+hash(gx,side,92)%4,z=side==0?LakeHouse.COVER_SOUTH+1-hash(gx,side,93)%4:LakeHouse.COVER_NORTH-1+hash(gx,side,93)%4;double wide=1.2+1.1*chance(x,z,94);
            if(x-wide<LakeHouse.HEAD_EAST+1.5&&x+wide>LakeHouse.HEAD_WEST-1.5||chance(x,z,95)>.62)continue;
            bush(l,b,x,z,wide,2+hash(x,z,96)%2,hash(x,z,97)%3==0?Blocks.AZALEA_LEAVES:Blocks.OAK_LEAVES);
        }
    }
    /** One bush, round and with its leaves down to the ground. */
    private static void bush(ServerLevel l,BlockPos b,int x,int z,double wide,int tall,Block leaves){
        int n=(int)Math.ceil(wide);
        for(int dx=-n;dx<=n;dx++)for(int dz=-n;dz<=n;dz++){
            int px=x+dx,pz=z+dz;double off=(Math.sqrt(dx*dx+dz*dz)+.5*(chance(px,pz,88)-.5))/(wide+.3);if(off>1||wet(px,pz)&&!LakeHouse.embankment(px,pz))continue;
            int top=LakeHouse.surface(x,z)+(int)Math.round(tall*Math.sqrt(Math.max(0,1-off*off)));
            for(int y=LakeHouse.surface(px,pz)+1;y<=top;y++)leaf(l,b,px,y,pz,leaves);
        }
    }
    /** The woods: a tree to every patch of four blocks at the edges of the place, fewer further in, and here and there an opening. */
    static void woods(ServerLevel l,BlockPos b){
        for(int gx=LakeHouse.MIN_X;gx<=LakeHouse.MAX_X;gx+=4)for(int gz=LakeHouse.MIN_Z;gz<=-1;gz+=4){
            int x=gx+hash(gx,gz,20)%3,z=gz+hash(gx,gz,21)%3;if(x>LakeHouse.MAX_X||z>-1||!woody(x,z))continue;
            double edge=edge(x,z);
            if(edge>12&&(drift(x,z,15,22)<.34||chance(x,z,23)<.3))continue;
            int y=LakeHouse.surface(x,z)+1,room=LakeHouse.MAX_Y-1-y;if(room<6)continue;
            double k=chance(x,z,24),in=inland(x,z);
            if(third(z)){
                if(k<.48)IdahoShore.fir(l,b,x,y,z,Math.min(room,9+hash(x,z,25)%5));
                else if(k<.66)IdahoShore.spire(l,b,x,y,z,Math.min(room,8+hash(x,z,26)%4));
                else if(k<.88)pine(l,b,x,y,z,Math.min(room,12+hash(x,z,27)%5));
                else birch(l,b,x,y,z,Math.min(room,7+hash(x,z,28)%3));
            }else if(in<9){
                if(k<.44)birch(l,b,x,y,z,Math.min(room,7+hash(x,z,28)%4));
                else if(k<.72)maple(l,b,x,y,z,Math.min(room-1,6+hash(x,z,29)%3));
                else if(k<.88)pine(l,b,x,y,z,Math.min(room,12+hash(x,z,27)%5));
                else IdahoShore.fir(l,b,x,y,z,Math.min(room,8+hash(x,z,25)%4));
            }else{
                if(k<.36)pine(l,b,x,y,z,Math.min(room,12+hash(x,z,27)%5));
                else if(k<.62)IdahoShore.fir(l,b,x,y,z,Math.min(room,9+hash(x,z,25)%5));
                else if(k<.86)maple(l,b,x,y,z,Math.min(room-1,6+hash(x,z,29)%4));
                else birch(l,b,x,y,z,Math.min(room,7+hash(x,z,28)%4));
            }
        }
    }
    /** An eastern white pine: a straight trunk, bare for a third of its height, and over it long level limbs, each a flat plume, more to one side than the other. */
    static void pine(ServerLevel l,BlockPos b,int x,int y,int z,int height){
        for(int k=0;k<height;k++)set(l,b,x,y+k,z,Blocks.SPRUCE_LOG.defaultBlockState());
        int first=Math.max(3,height*2/5);
        for(int k=first;k<height;k++){
            double up=(k-first)/(double)(height-first);int reach=up<.18?2:up<.62?3:up<.86?2:1;
            if((k-first)%2==1){for(var d:Direction.Plane.HORIZONTAL)if(hash(x+d.getStepX(),z+d.getStepZ(),30+k)%3!=0)leaf(l,b,x+d.getStepX(),y+k,z+d.getStepZ(),Blocks.SPRUCE_LEAVES);continue;}
            int turn=hash(x,z,40+k)%4;
            for(int i=0;i<4;i++){
                var d=Direction.from2DDataValue((turn+i)%4);int far=i<2?reach:reach-1;var across=d.getClockWise();
                for(int n=1;n<=far;n++){
                    int px=x+d.getStepX()*n,pz=z+d.getStepZ()*n;leaf(l,b,px,y+k,pz,Blocks.SPRUCE_LEAVES);
                    if(n<far||far==1)for(int side:new int[]{-1,1})if(hash(px*side,pz,50+k)%4!=0)leaf(l,b,px+across.getStepX()*side,y+k,pz+across.getStepZ()*side,Blocks.SPRUCE_LEAVES);
                }
            }
        }
        leaf(l,b,x,y+height,z,Blocks.SPRUCE_LEAVES);for(var d:Direction.Plane.HORIZONTAL)leaf(l,b,x+d.getStepX(),y+height-1,z+d.getStepZ(),Blocks.SPRUCE_LEAVES);leaf(l,b,x,y+height+1,z,Blocks.SPRUCE_LEAVES);
    }
    /** A paper birch, or two out of one root: slim white trunks and a tall loose crown. */
    static void birch(ServerLevel l,BlockPos b,int x,int y,int z,int height){
        stem(l,b,x,y,z,height,Blocks.BIRCH_LOG,Blocks.BIRCH_LEAVES,2.1,height*2/5);
        if(hash(x,z,31)%10<4){var d=Direction.from2DDataValue(hash(x,z,32)%4);int bx=x+d.getStepX(),bz=z+d.getStepZ();
            if(!wet(bx,bz)&&LakeHouse.surface(bx,bz)==y-1&&height>7)stem(l,b,bx,y,bz,height-2,Blocks.BIRCH_LOG,Blocks.BIRCH_LEAVES,1.6,height*2/5);}
    }
    /** A red maple: a short trunk and a broad round crown with the sky showing through it. */
    static void maple(ServerLevel l,BlockPos b,int x,int y,int z,int height){stem(l,b,x,y,z,height,Blocks.OAK_LOG,Blocks.OAK_LEAVES,hash(x,z,33)%3==0?2.6:3.2,Math.max(3,height-5));}
    /** A trunk with an egg of leaves round its upper part, from {@code first} up to just over its top; holes only in its outer skin. */
    private static void stem(ServerLevel l,BlockPos b,int x,int y,int z,int height,Block log,Block leaves,double wide,int first){
        for(int k=0;k<height;k++)set(l,b,x,y+k,z,log.defaultBlockState());
        double middle=(first+height+1)/2.0,tall=(height+1-first)/2.0+.35;
        for(int k=first;k<=height+1;k++){
            double t=(k-middle)/tall,r=wide*Math.sqrt(Math.max(0,1-t*t));int n=(int)Math.ceil(r);
            for(int dx=-n;dx<=n;dx++)for(int dz=-n;dz<=n;dz++){
                double off=Math.sqrt(dx*dx+dz*dz);if(off>r+.3)continue;
                if(off>r-.7&&(dx!=0||dz!=0)&&IdahoShore.hash(x+dx,y+k,z+dz)%4==0)continue;
                leaf(l,b,x+dx,y+k,z+dz,leaves);
            }
        }
        leaf(l,b,x,y+height,z,leaves);
    }

    /** Cattails: in the water where it is one block deep, taller in the thick of a stand, and thinning out over the mud behind it. */
    private static void reeds(ServerLevel l,BlockPos b,int x){
        for(int z=LakeHouse.MIN_Z;z<=0;z++){
            double thick=reeds(x,z);if(thick<.12)continue;
            boolean water=LakeHouse.clearLake(x,z)||LakeHouse.thirdLake(x,z);int bed=!water?-1:LakeHouse.clearLake(x,z)?LakeHouse.clearBed(x,z):LakeHouse.thirdBed(x,z);
            if(LakeHouse.embankment(x,z)||bed<-2||!water&&inland(x,z)>2.4||chance(x,z,70)>(water?.3+.6*thick:.35*thick)||!at(l,b,x,0,z).isAir())continue;
            int clump=hash(x,z,71)%4;
            if(water){if(!at(l,b,x,-1,z).is(Blocks.WATER))continue;set(l,b,x,-1,z,LakeReedBlock.of(LakeReedBlock.Part.FOOT,clump));}
            else if(!at(l,b,x,-1,z).is(net.minecraft.tags.BlockTags.DIRT))continue;
            if(water&&chance(x,z,72)<thick*.6){set(l,b,x,0,z,LakeReedBlock.of(LakeReedBlock.Part.STEM,clump));set(l,b,x,1,z,LakeReedBlock.of(LakeReedBlock.Part.HEAD,clump));}
            else set(l,b,x,0,z,LakeReedBlock.of(LakeReedBlock.Part.HEAD,clump));
        }
    }

    // ------------------------------------------------------------------------------------------------ dead timber
    private static BlockState lying(Block log,Direction.Axis along){return log.defaultBlockState().setValue(RotatedPillarBlock.AXIS,along);}
    private static BlockState wet(BlockState s,int y){return y<0&&s.hasProperty(BlockStateProperties.WATERLOGGED)?s.setValue(BlockStateProperties.WATERLOGGED,true):s;}
    /** Trees that have died and gone into the water, the drowned trunks at the third lake's edge, and what has come down in the woods. */
    private static void timber(ServerLevel l,BlockPos b){
        fallen(l,b,-48,1);fallen(l,b,-196,-1);
        for(int gx=LakeHouse.MIN_X+3;gx<=LakeHouse.MAX_X-3;gx+=8)for(int gz=LakeHouse.MIN_Z+3;gz<=-122;gz+=8){
            int x=gx+hash(gx,gz,73)%6,z=gz+hash(gx,gz,74)%6;double depth=LakeHouse.thirdDepth(x,z);
            if(depth<.03||depth>.2||free(x,z)<.8||chance(x,z,75)>.34)continue;
            snag(l,b,x,z,LakeHouse.thirdBed(x,z)+1,3+hash(x,z,76)%4);
        }
        for(int gx=LakeHouse.MIN_X+4;gx<=LakeHouse.MAX_X-8;gx+=12)for(int gz=LakeHouse.MIN_Z+4;gz<=-20;gz+=12){
            int x=gx+hash(gx,gz,77)%6,z=gz+hash(gx,gz,78)%6;if(chance(x,z,79)>.42)continue;
            down(l,b,x,z,hash(x,z,80)%2==0?Direction.EAST:Direction.SOUTH,3+hash(x,z,81)%3);
        }
    }
    /** A pine over the bank and out into the lake, the plate of its roots standing at the end it stood on. {@code out} is the way it fell, east or west; it lies where the shore is on that side. */
    private static void fallen(ServerLevel l,BlockPos b,int z,int out){
        int x=out>0?LakeHouse.MIN_X:LakeHouse.MAX_X;while(!wet(x,z)&&Math.abs(x)>3)x+=out;
        int butt=x-3*out;if(!wet(x,z)||wet(butt,z)||LakeHouse.surface(butt,z)!=-1)return;
        for(int k=0;k<12;k++){
            int at=butt+k*out,y=k<4?0:k<8?-1:-2;
            for(int over=y;over<=y+1;over++)if(at(l,b,at,over,z).getBlock() instanceof LakeReedBlock)set(l,b,at,over,z,(over<0?Blocks.WATER:Blocks.AIR).defaultBlockState());
            set(l,b,at,y,z,lying(Blocks.SPRUCE_LOG,Direction.Axis.X));
            // The trunk goes on whole where it dips under.
            if(k==4||k==8)set(l,b,at,y+1,z,lying(Blocks.SPRUCE_LOG,Direction.Axis.X));
            if(k>4&&k%3!=0){int side=k%2==0?1:-1;for(int up=y;up<=y+(k%3==1?1:0);up++)set(l,b,at,up,z+side,wet(Blocks.SPRUCE_FENCE.defaultBlockState(),up));}
        }
        int plate=butt-out;
        for(int dz=-1;dz<=1;dz++)for(int y=0;y<=(dz==0?1:0);y++)if(!wet(plate,z+dz)&&LakeHouse.surface(plate,z+dz)<=y-1)set(l,b,plate,y,z+dz,(dz==0&&y==0?Blocks.ROOTED_DIRT:Blocks.MANGROVE_ROOTS).defaultBlockState());
    }
    /** What is left standing of a tree the lake has drowned: bark below, bare wood above, a stub or two of its limbs. */
    private static void snag(ServerLevel l,BlockPos b,int x,int z,int foot,int above){
        for(int y=foot;y<=above;y++)set(l,b,x,y,z,(y<=above-2?Blocks.SPRUCE_LOG:Blocks.STRIPPED_SPRUCE_LOG).defaultBlockState());
        for(int i=0;i<2;i++){var d=Direction.from2DDataValue(hash(x,z,82+i)%4);int y=1+hash(x,z,84+i)%Math.max(1,above-1);if(at(l,b,x+d.getStepX(),y,z+d.getStepZ()).isAir())set(l,b,x+d.getStepX(),y,z+d.getStepZ(),Blocks.SPRUCE_FENCE.defaultBlockState());}
    }
    /** A trunk come down on level ground, moss on it. */
    private static void down(ServerLevel l,BlockPos b,int x,int z,Direction to,int length){
        int y=LakeHouse.surface(x,z)+1;
        for(int k=-1;k<=length;k++){int px=x+to.getStepX()*k,pz=z+to.getStepZ()*k;if(!woody(px,pz)||LakeHouse.surface(px,pz)!=y-1||!at(l,b,px,y,pz).isAir()||px>LakeHouse.MAX_X)return;}
        for(int k=0;k<length;k++){
            int px=x+to.getStepX()*k,pz=z+to.getStepZ()*k;set(l,b,px,y,pz,lying(hash(x,z,86)%3==0?Blocks.BIRCH_LOG:Blocks.SPRUCE_LOG,to.getAxis()));
            if(hash(px,pz,87)%3==0)set(l,b,px,y+1,pz,Blocks.MOSS_CARPET.defaultBlockState());
        }
    }

    /** What grows on the ground, in patches: ferns under the trees, grass in the open, a few mushrooms in the needles; lily pads off the reeds. */
    private static void undergrowth(ServerLevel l,BlockPos b,int x){
        for(int z=LakeHouse.MIN_Z;z<=0;z++){
            if(LakeHouse.clearLake(x,z)&&!LakeHouse.embankment(x,z)){
                double depth=LakeHouse.clearDepth(x,z);
                if(depth>shelf(x,z)&&depth<.2&&reeds(x,z)>.1&&chance(x,z,34)<.2&&at(l,b,x,0,z).isAir()&&at(l,b,x,-1,z).is(Blocks.WATER))set(l,b,x,0,z,Blocks.LILY_PAD.defaultBlockState());
                continue;
            }
            if(wet(x,z)||LakeHouse.road(x,z)||Math.abs(x)<=7&&z>=-10||Math.abs(x)<=2&&z>=-24)continue;
            int y=LakeHouse.surface(x,z)+1;var ground=at(l,b,x,y-1,z);
            if(!ground.is(net.minecraft.tags.BlockTags.DIRT)||!at(l,b,x,y,z).isAir())continue;
            boolean grass=ground.is(Blocks.GRASS_BLOCK);double ferns=drift(x,z,7,35),k=chance(x,z,36);
            if(!grass&&ferns>.56&&k<.09&&at(l,b,x,y+1,z).isAir()){
                set(l,b,x,y,z,Blocks.LARGE_FERN.defaultBlockState());set(l,b,x,y+1,z,Blocks.LARGE_FERN.defaultBlockState().setValue(DoublePlantBlock.HALF,DoubleBlockHalf.UPPER));
            }else if(ferns>.5&&k<(grass?.06:.3))set(l,b,x,y,z,Blocks.FERN.defaultBlockState());
            else if(grass&&k<.1+.3*drift(x,z,6,37))set(l,b,x,y,z,Blocks.SHORT_GRASS.defaultBlockState());
            else if(ground.is(Blocks.PODZOL)&&k>.994)set(l,b,x,y,z,(hash(x,z,38)%3==0?Blocks.RED_MUSHROOM:Blocks.BROWN_MUSHROOM).defaultBlockState());
        }
    }

    /** The stones the ice left, rounded and half sunk, along the water and in it, and a few back among the trees. */
    static void stones(ServerLevel l,BlockPos b){
        for(int gx=LakeHouse.MIN_X+2;gx<=LakeHouse.MAX_X-3;gx+=7)for(int gz=LakeHouse.MIN_Z+2;gz<=-16;gz+=7){
            int x=gx+hash(gx,gz,60)%6,z=gz+hash(gx,gz,61)%6;if(z>-16||free(x,z)<.6||LakeHouse.embankment(x,z)||Math.abs(z+112)<=9)continue;
            double depth=Math.max(LakeHouse.clearDepth(x,z),LakeHouse.thirdDepth(x,z)),in=inland(x,z);boolean shore=depth>-.09&&depth<.035;
            if(chance(x,z,62)>(shore?.75:in>4?.13:0))continue;
            stone(l,b,x,z,1+hash(x,z,63)%(shore?4:3));
        }
    }
    private static void stone(ServerLevel l,BlockPos b,int x,int z,int size){
        int kind=hash(x,z,64)%8;var rock=(kind<3?Blocks.ANDESITE:kind<5?Blocks.GRANITE:kind<7?Blocks.STONE:Blocks.MOSSY_COBBLESTONE).defaultBlockState();
        int[][] cells=size==1?new int[][]{{0,0,0}}:size==2?new int[][]{{0,0,0},{1,0,0}}:size==3?new int[][]{{0,0,0},{1,0,0},{0,0,1}}:new int[][]{{0,0,0},{1,0,0},{0,0,1},{1,0,1},{0,1,0}};
        for(var c:cells){
            int px=x+c[0],pz=z+c[2];if(wet(px,pz)?LakeHouse.channel(px,pz):inland(px,pz)>40)continue;
            int foot=wet(px,pz)?(LakeHouse.clearLake(px,pz)?LakeHouse.clearBed(px,pz):LakeHouse.thirdBed(px,pz))+1:LakeHouse.surface(px,pz)+1;
            int top=(wet(x,z)?-1:LakeHouse.surface(x,z)+1)+c[1];if(foot<-4||top<foot)continue;
            for(int y=foot;y<=top;y++)set(l,b,px,y,pz,rock);
        }
    }
}

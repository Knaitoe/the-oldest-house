package io.github.knaitoe.theoldesthouse.labyrinth;

import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import static io.github.knaitoe.theoldesthouse.labyrinth.HouseReadDeckBlock.Kind.*;
import static io.github.knaitoe.theoldesthouse.labyrinth.HouseReadRemainingRooms.*;

/**
 * 0.4.842 (docs/QUIET_ROOMS_0_4_842.md): the boat shelter, the lake it stands in and the woods round that, under a low night of rain cloud. It had been
 * a bare deck in a flat tank of water with a rim of stone, and over the low night at its edge stood the hills that lie round all the House's inner
 * rooms. The night goes all the way round and over it now, one color, so that nothing shows where it has its corners; before it stand trees.
 * The rain itself is drawn on the reader's own screen (client/HouseReadRain).
 */
public final class HouseReadLakeside {
    private static final int F=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE,SALT=8613;
    /** The night's walls and its ceiling, and the lowest layer of the ground. */
    public static final int WEST=-34,EAST=34,FAR=-50,NEAR=12,SKY=15,LOW=-7;
    /** The lake's surface lies in this layer; the deck is one above it. */
    static final int WATER=-2;
    private HouseReadLakeside(){}

    // ------------------------------------------------------------------------------------------------ the shape of the land
    /** Above nothing a spot lies in the lake, the farther out the more; below nothing it is land. The shore wanders by some three blocks either way. */
    private static double lake(int x,int z){
        double dx=x/25.,dz=(z+19)/21.;
        return 1-Math.sqrt(dx*dx+dz*dz)+.28*(LakeHouseShore.drift(x,z,9,SALT)-.5)+.06*(LakeHouseShore.drift(x,z,4,SALT+1)-.5);
    }
    static boolean wet(int x,int z){return z<3&&lake(x,z)>0;}
    private static boolean deck(int x,int z){return Math.abs(x)<=10&&z>=-20&&z<=3;}
    /** The top layer of the ground, on land or under the water. */
    static int top(int x,int z){
        double out=lake(x,z);
        if(wet(x,z))return WATER-1-Math.min(3,(int)(out*7+LakeHouseShore.drift(x,z,6,SALT+2)*.9));
        double in=-out*23;int h=WATER+(int)Math.round(Math.max(0,Math.min(5,Math.max(0,in-1.5)*.3+1.7*(LakeHouseShore.drift(x,z,9,SALT+3)-.45))));
        // Behind the shelter the ground is level with its floor, and rises to either side of that by degrees.
        if(z>=3)h=Math.max(h,-1);
        if(z>=-6)h=Math.min(h,-1+Math.max(0,Math.abs(x)-10)/3);
        return deck(x,z)?Math.min(h,WATER):h;
    }
    /** How high in this block the rain comes to rest, or less than nothing if it falls past it, as it does past a post: that is too thin to keep it off what is round it. */
    public static double rests(BlockGetter l,BlockPos at,BlockState s){
        double water=s.getFluidState().isEmpty()?-1:s.getFluidState().getHeight(l,at);
        return s.blocksMotion()&&!(s.getBlock() instanceof FenceBlock)?Math.max(water,s.getCollisionShape(l,at).max(Direction.Axis.Y)):water;
    }
    /** The trodden way from the two doors, off among the trees. */
    private static boolean path(int x,int z){return z>=4&&(z<=5?Math.abs(x)<=5:Math.abs(x-(z-5)*1.2)<=1.6);}

    static void build(ServerLevel l,BlockPos b){
        box(l,b,WEST,LOW,FAR,EAST,LOW,NEAR,Blocks.DIRT);
        BuildBlocks.parts(l,WEST+1,EAST-1,6,x->land(l,b,x));
        var night=HouseReadRegistry.NIGHT.get();
        box(l,b,WEST,LOW,FAR,WEST,SKY,NEAR,night);box(l,b,EAST,LOW,FAR,EAST,SKY,NEAR,night);box(l,b,WEST,LOW,FAR,EAST,SKY,FAR,night);box(l,b,WEST,LOW,NEAR,EAST,SKY,NEAR,night);
        box(l,b,WEST,SKY,FAR,EAST,SKY,NEAR,night);
        BuildBlocks.part(l,()->{deck(l,b);roof(l,b);dock(l,b);});
        BuildBlocks.part(l,()->furnish(l,b));
        BuildBlocks.part(l,()->hedge(l,b));
        BuildBlocks.part(l,()->trees(l,b));
        BuildBlocks.part(l,()->plants(l,b));
    }

    // ------------------------------------------------------------------------------------------------ land and water
    private static void land(ServerLevel l,BlockPos b,int x){
        for(int z=FAR+1;z<NEAR;z++){
            int h=top(x,z);box(l,b,x,LOW+1,z,x,h-1,z,Blocks.DIRT);put(l,b,x,h,z,ground(x,z,h));
            if(wet(x,z))box(l,b,x,h+1,z,x,WATER,z,Blocks.WATER);
        }
    }
    private static BlockState ground(int x,int z,int h){
        if(wet(x,z))return (WATER-h>=3?Landscapes.patch(x,z,.3,SALT+4)?Blocks.CLAY:Blocks.MUD:Landscapes.patch(x,z,.4,SALT+5)?Blocks.GRAVEL:Blocks.SAND).defaultBlockState();
        if(deck(x,z))return Blocks.DIRT.defaultBlockState();
        if(path(x,z))return Blocks.GRAVEL.defaultBlockState();
        // A narrow beach in some stretches, mud in others, and the grass down to the water between them.
        if(h==WATER&&lake(x,z)>-.075){double n=LakeHouseShore.drift(x,z,8,SALT+6);if(n<.36)return Blocks.SAND.defaultBlockState();if(n>.68)return Blocks.MUD.defaultBlockState();}
        return (Landscapes.patch(x,z,.3,SALT+8)?Blocks.PODZOL:Blocks.GRASS_BLOCK).defaultBlockState();
    }

    // ------------------------------------------------------------------------------------------------ the shelter
    private static BlockState post(){return HouseReadRegistry.DOCK_POST.get().defaultBlockState();}
    private static BlockState beam(Direction.Axis along){return post().setValue(RotatedPillarBlock.AXIS,along);}
    private static BlockState rail(){return HouseReadRegistry.DOCK_RAIL.get().defaultBlockState();}
    /** From the bed of the lake, or the ground, up to the boards. */
    private static void pile(ServerLevel l,BlockPos b,int x,int z,int to){int from=top(x,z)+1;if(from<=to)box(l,b,x,from,z,x,to,z,post());}

    /** The land side is behind the reader; the lake opens ahead. The deck stands on piles, and where the rain gets in its boards are dark with it. */
    private static void deck(ServerLevel l,BlockPos b){
        var boards=HouseReadRegistry.PAVILION.get();var wet=HouseReadRegistry.WET_PAVILION.get();
        for(int x=-10;x<=10;x+=5)for(int z=-19;z<=1;z+=5)pile(l,b,x,z,WATER);
        box(l,b,-10,-1,-20,10,-1,3,boards);box(l,b,-10,-1,-20,-10,-1,3,wet);box(l,b,10,-1,-20,10,-1,3,wet);box(l,b,-9,-1,-20,9,-1,-19,wet);
        for(int x:new int[]{-10,10})for(int z:new int[]{-19,-9,1})box(l,b,x,0,z,x,4,z,post());
        // The west and east railings, unbroken, and the lake rail ahead with its steps down to the dock.
        for(int z=-20;z<=1;z++)if(z!=-19&&z!=-9&&z!=1){put(l,b,-10,0,z,rail());put(l,b,10,0,z,rail());}
        for(int x=-9;x<=9;x++)if(Math.abs(x)>1)put(l,b,x,0,-20,rail());
        // The back wall on the land side: the jukebox against it, the way back to its left and the way on to its right.
        box(l,b,-10,0,2,10,5,2,boards);
        HouseReadRooms.door(l,b,SHELTER_ENTRY,HouseReadRegistry.BOATHOUSE_DOOR.get(),Direction.SOUTH);HouseReadRooms.door(l,b,HouseReadMoments.exit(HouseReadSites.Room.SHELTER),HouseReadRegistry.BOATHOUSE_DOOR.get(),Direction.SOUTH);
    }
    /** An open roof over plates, tie beams and king posts: half a block's rise to a block, up to a ridge eleven over the floor, shakes above and boards below. */
    private static void roof(ServerLevel l,BlockPos b){
        for(int x:new int[]{-10,10})box(l,b,x,5,-21,x,5,4,beam(Direction.Axis.Z));
        for(int z:new int[]{-19,-9,1}){box(l,b,-11,5,z,11,5,z,beam(Direction.Axis.X));box(l,b,0,6,z,0,10,z,post());}
        var slab=HouseReadRegistry.ROOF_SLAB.get().defaultBlockState();
        for(int a=1;a<=11;a++){
            boolean upper=a%2==0;int y=6+(upper?10-a:11-a)/2;var s=slab.setValue(SlabBlock.TYPE,upper?SlabType.TOP:SlabType.BOTTOM);
            for(int x:new int[]{-a,a}){
                box(l,b,x,y,-21,x,y,4,s);
                // The gable over the back wall is boarded up to the shakes.
                if(a<=10){if(y>6)box(l,b,x,6,2,x,y-1,2,HouseReadRegistry.PAVILION.get());if(upper)put(l,b,x,y,2,slab.setValue(SlabBlock.TYPE,SlabType.DOUBLE));}
            }
        }
        box(l,b,0,6,2,0,10,2,HouseReadRegistry.PAVILION.get());box(l,b,0,11,-21,0,11,4,beam(Direction.Axis.Z));
    }
    /** Steps down from the lake rail to a short dock, a dry lantern by them, and a covered rowboat tied alongside. */
    private static void dock(ServerLevel l,BlockPos b){
        var wet=HouseReadRegistry.WET_PAVILION.get();
        for(int x=-1;x<=1;x++)put(l,b,x,-1,-21,HouseReadRegistry.DOCK_STEP.get().defaultBlockState().setValue(StairBlock.FACING,Direction.SOUTH));
        box(l,b,-1,-2,-27,1,-2,-22,wet);
        for(int z:new int[]{-22,-27})for(int x:new int[]{-2,2}){box(l,b,x,top(x,z)+1,z,x,WATER,z,rail().setValue(FenceBlock.WATERLOGGED,true));box(l,b,x,-1,z,x,z==-22&&x==2?1:0,z,rail());}
        // The lantern hangs out over the water from an arm on the dock's corner post, clear of the boards.
        put(l,b,3,1,-22,rail());HouseReadRooms.fitting(l,b,DOCK_LANTERN,HouseReadPropBlock.Part.DECK_LANTERN);
        HouseReadRooms.fitting(l,b,new BlockPos(3,-1,-25),HouseReadPropBlock.Part.ROWBOAT);
    }

    // ------------------------------------------------------------------------------------------------ what stands on the deck
    private static void furnish(ServerLevel l,BlockPos b){
        var north=Direction.NORTH;
        // The bulbs under the middle beam, and a second string over the wall one comes in by.
        for(int z:new int[]{-9,1})for(int x=-8;x<=8;x++)fit(l,b,x,4,z,HouseReadPropBlock.Part.STRING_LIGHT);
        // And one along either side, from post to post, over the rails; the lake end is left to its candle and the lantern on the dock.
        for(int x:new int[]{-10,10})for(int z=-18;z<=0;z++)if(z!=-9)put(l,b,x,4,z,HouseReadRooms.part(HouseReadPropBlock.Part.STRING_LIGHT).setValue(HorizontalDirectionalBlock.FACING,Direction.EAST));
        fit(l,b,-6,4,-9,HouseReadPropBlock.Part.DECK_LANTERN);fit(l,b,6,4,-9,HouseReadPropBlock.Part.DECK_LANTERN);
        for(var half:new HouseReadPropBlock.Part[]{HouseReadPropBlock.Part.JUKEBOX,HouseReadPropBlock.Part.JUKEBOX_TOP})put(l,b,JUKEBOX_AT.getX(),JUKEBOX_AT.getY()+(half==HouseReadPropBlock.Part.JUKEBOX?0:1),JUKEBOX_AT.getZ(),HouseReadRooms.part(half).setValue(HorizontalDirectionalBlock.FACING,north));
        put(l,b,EXIT_LAMP.getX(),EXIT_LAMP.getY(),EXIT_LAMP.getZ(),HouseReadRooms.part(HouseReadPropBlock.Part.PORCH_LIGHT).setValue(HorizontalDirectionalBlock.FACING,north).setValue(HouseReadPropBlock.TURNED,true));
        // A bottle on each rail beside its stranger, the two lit alike.
        for(int x:new int[]{-10,10})fit(l,b,x,1,-7,HouseReadPropBlock.Part.BOTTLE);
        // Along the back wall: a bench to either side, what the boats need between them and the doors, the notices, the vests.
        row(l,b,-9,-5,1,north,true);row(l,b,5,9,1,north,true);
        gear(l,b,-7,2,1,NOTICES,north);gear(l,b,7,2,1,VESTS,north);
        gear(l,b,-4,0,1,OARS_LOW,north);gear(l,b,-4,1,1,OARS_HIGH,north);gear(l,b,4,0,1,RODS_LOW,north);gear(l,b,4,1,1,RODS_HIGH,north);
        // The long tables have been pushed up to the lake end and out to the sides, so the middle of the floor is clear.
        for(int x:new int[]{-8,5}){row(l,b,x,x+3,-17,north,false);row(l,b,x,x+3,-16,north,true);row(l,b,x,x+3,-18,Direction.SOUTH,true);}
        gear(l,b,-6,1,-17,CANDLE,north);
        gear(l,b,-9,2,-19,LIFE_RING,Direction.EAST);gear(l,b,3,0,-19,ROPE,north);
        // The drinks by one rail; by the other a barrel, and a pail under a leak in the shakes.
        gear(l,b,-9,0,-4,ICE_CHEST,Direction.EAST);gear(l,b,-9,0,-3,CRATE,Direction.EAST);gear(l,b,9,0,-3,BARREL,Direction.WEST);
        gear(l,b,PAIL_AT.getX(),PAIL_AT.getY(),PAIL_AT.getZ(),PAIL,Direction.WEST);
    }
    /** A bench or a table from x0 to x1, its left end to the left of whoever stands before it. */
    private static void row(ServerLevel l,BlockPos b,int x0,int x1,int z,Direction facing,boolean bench){
        boolean north=facing==Direction.NORTH;
        for(int x=x0;x<=x1;x++){boolean left=x==(north?x1:x0),right=x==(north?x0:x1);gear(l,b,x,0,z,bench?left?BENCH_LEFT:right?BENCH_RIGHT:BENCH:left?TABLE_LEFT:right?TABLE_RIGHT:TABLE,facing);}
    }

    // ------------------------------------------------------------------------------------------------ what grows
    /** Thick growth at the foot of the night, all the way round. */
    private static void hedge(ServerLevel l,BlockPos b){
        var growth=new LandsEdge.Growth(Blocks.SPRUCE_LEAVES,Blocks.OAK_LEAVES,2.4,3,false);
        LandsEdge.grow(l,b,WEST+1,FAR+1,WEST+1,NEAR-1,Direction.EAST,-1,growth);LandsEdge.grow(l,b,EAST-1,FAR+1,EAST-1,NEAR-1,Direction.WEST,-1,growth);
        LandsEdge.grow(l,b,WEST+1,FAR+1,EAST-1,FAR+1,Direction.SOUTH,-1,growth);LandsEdge.grow(l,b,WEST+1,NEAR-1,EAST-1,NEAR-1,Direction.NORTH,-1,growth);
    }
    /** Spruce and birch with an oak here and there, close together, down to a few blocks from the water; none over the shelter or on the way behind it. */
    private static void trees(ServerLevel l,BlockPos b){
        for(int gx=WEST+3;gx<=EAST-2;gx+=4)for(int gz=FAR+3;gz<=NEAR-2;gz+=4){
            int x=gx+LakeHouseShore.hash(gx,gz,SALT+9)%3-1,z=gz+LakeHouseShore.hash(gx,gz,SALT+10)%3-1;
            if(wet(x,z)||lake(x,z)>-.09||LakeHouseShore.drift(x,z,7,SALT+11)<.2||z>-25&&Math.abs(x)<(z<6?16:7)||path(x,z)||path(x-1,z)||path(x+1,z))continue;
            double n=LakeHouseShore.drift(x,z,10,SALT+12);int type=n<.56?0:n<.8?2:1,tall=(type==0?8:7)+LakeHouseShore.hash(x,z,SALT+13)%3;
            int h=top(x,z);put(l,b,x,h,z,Blocks.PODZOL.defaultBlockState());Landscapes.tree(l,b,x,z,type,Math.min(tall,SKY-3-h),0,0);
        }
    }
    /** Long grass and ferns in stretches along the shore, sparser among the trees, and lily pads in the quiet water near the land. */
    private static void plants(ServerLevel l,BlockPos b){
        for(int x=WEST+1;x<EAST;x++)for(int z=FAR+1;z<NEAR;z++){
            double out=lake(x,z);var at=b.offset(x,wet(x,z)?WATER+1:top(x,z)+1,z);if(!BuildBlocks.state(l,at).isAir())continue;
            double chance=LakeHouseShore.chance(x,z,SALT+14);
            if(wet(x,z)){if(out<.2&&!deck(x,z)&&Math.abs(x-.5)>5&&LakeHouseShore.drift(x,z,6,SALT+15)>.6&&chance<.42)BuildBlocks.set(l,at,Blocks.LILY_PAD.defaultBlockState(),F);continue;}
            if(deck(x,z)||path(x,z))continue;
            double thick=out>-.12?LakeHouseShore.drift(x,z,7,SALT+16)*1.1-.15:.16;if(chance>thick)continue;
            boolean tall=out>-.12&&chance<thick*.45&&BuildBlocks.state(l,at.above()).isAir();
            var plant=LakeHouseShore.drift(x,z,5,SALT+17)<.6?tall?Blocks.TALL_GRASS:Blocks.SHORT_GRASS:tall?Blocks.LARGE_FERN:Blocks.FERN;
            var under=BuildBlocks.state(l,at.below());if(under.is(net.minecraft.tags.BlockTags.DIRT)&&!under.is(Blocks.MUD))BuildBlocks.plant(l,at,plant.defaultBlockState(),F);
        }
        // The least light there is over the water and along its edge, so that the rain on it can be made out.
        for(int x=WEST+4;x<EAST;x+=4)for(int z=FAR+4;z<NEAR;z+=4){int k=x+(Math.floorDiv(z,4)%2==0?0:2);if(lake(k,z)<-.12||deck(k,z)||k>=EAST)continue;
            var at=b.offset(k,1,z);if(BuildBlocks.state(l,at).isAir())BuildBlocks.set(l,at,Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL,5),F);}
    }

    // ------------------------------------------------------------------------------------------------ laying it
    private static void box(ServerLevel l,BlockPos b,int x,int y,int z,int X,int Y,int Z,BlockState s){BuildBlocks.box(l,b.offset(x,y,z),b.offset(X,Y,Z),s,F);}
    private static void box(ServerLevel l,BlockPos b,int x,int y,int z,int X,int Y,int Z,Block s){box(l,b,x,y,z,X,Y,Z,s.defaultBlockState());}
    private static void put(ServerLevel l,BlockPos b,int x,int y,int z,BlockState s){BuildBlocks.set(l,b.offset(x,y,z),s,F);}
    private static void fit(ServerLevel l,BlockPos b,int x,int y,int z,HouseReadPropBlock.Part part){HouseReadRooms.fitting(l,b,new BlockPos(x,y,z),part);}
    private static void gear(ServerLevel l,BlockPos b,int x,int y,int z,HouseReadDeckBlock.Kind kind,Direction facing){put(l,b,x,y,z,HouseReadDeckBlock.of(kind,facing));}
}

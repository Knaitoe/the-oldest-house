package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.Chunks;
import io.github.knaitoe.theoldesthouse.house.HouseSavedData;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * The house at the bottom of the lake: an adaptation of the premise of Josh Malerman's novella, in original words.
 * <p>A boathouse on a clear lake lends a canoe. A low culvert under a service drive leads into a murky third lake, and a
 * two-story brick house stands on its bottom, the roof a few blocks under the surface, a raft already tied to the chimney.
 * Readers dive to it on several visits, each with better gear, under one rule: don't ask how. See
 * docs/HOUSE_AT_THE_BOTTOM_OF_A_LAKE_DESIGN.md.
 * <p>The scene is built whole here; the polish, composition, review and playtest passes leave it alone. Its base stands at
 * a fixed height ({@link #BASE_Y}) rather than its slot's layer, so the deep lake and the basement fit in the world.
 */
@EventBusSubscriber(modid=TheOldestHouse.MOD_ID)
public final class LakeHouse {
    public static final LabyrinthPlace PLACE=LabyrinthPlace.LAKE_HOUSE;
    /** The layout version that first carves this scene in saved worlds. */
    public static final int LAYOUT=44;
    /** Outdoor scenes stand 4,096 blocks apart; this one keeps one height whatever its slot's layer. */
    public static final int BASE_Y=40;
    /** The scene's extent, relative to its base. The deepest cell is the basement under the house. */
    public static final int MIN_X=-56,MAX_X=56,MIN_Y=-44,MAX_Y=24,MIN_Z=-230;

    // ------------------------------------------------------------------------------------------------ the map
    /** The boathouse: the rental log in the middle of the counter, the account on it beside the log. */
    public static final BlockPos SOURCE=new BlockPos(-4,0,-5),ACCOUNT=new BlockPos(-4,1,-4);
    /** Where each reader's canoe is waiting, beside the end of the dock. */
    public static final BlockPos DOCK_END=new BlockPos(0,-1,-22),CANOE=new BlockPos(3,-1,-19);
    /** The culvert under the service drive: its two mouths. Its channel runs from the clear lake to the third. */
    public static final BlockPos CULVERT_SOUTH=new BlockPos(0,-1,-103),CULVERT_NORTH=new BlockPos(0,-1,-121);
    public static final int CHANNEL_SOUTH=-100,CHANNEL_NORTH=-127,COVER_SOUTH=-104,COVER_NORTH=-120;
    /** The house: its centre on the lake bed, the half front door, and the raft tied over the chimney. */
    public static final BlockPos HOUSE=new BlockPos(0,-26,-170),FRONT_DOOR=new BlockPos(0,-25,-161),RAFT=new BlockPos(6,-1,-173),CHIMNEY=new BlockPos(6,-3,-173);
    /** The compressor at the raft's west end, feeding the helmet's hose ({@link LakeHouseDive}). */
    public static final BlockPos COMPRESSOR=new BlockPos(4,0,-173);
    /** The house's walls: x -9..9, z -161..-179; ground floor y -25..-21, upstairs y -19..-15, roof ridge y -5. */
    public static final int HX=9,HZ_FRONT=-161,HZ_BACK=-179,GROUND=-26,UPPER=-20,EAVES=-14;

    private static final int F=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE|Block.UPDATE_SUPPRESS_DROPS;
    private LakeHouse(){}

    // ------------------------------------------------------------------------------------------------ shape of the land
    static boolean clearLake(int x,int z){return clearDepth(x,z)>=0;}
    static double clearDepth(int x,int z){double a=x/36.0,c=(z+58)/44.0;return 1-(a*a+c*c)+LakeHouseShore.wander(x,z);}
    static boolean thirdLake(int x,int z){return thirdDepth(x,z)>=0;}
    static double thirdDepth(int x,int z){double a=x/42.0,c=(z+172)/46.0;return 1-(a*a+c*c)+LakeHouseShore.wander(x,z);}
    static boolean underHouse(int x,int z){return Math.abs(x)<=14&&z<=-156&&z>=-184;}
    /** The culvert's water: two wide, under the service drive. */
    static boolean channel(int x,int z){return (x==0||x==1)&&z<=CHANNEL_SOUTH&&z>=CHANNEL_NORTH;}
    /** The embankment the service drive runs along. */
    static boolean embankment(int x,int z){return Math.abs(x)<=26&&z<=-104&&z>=-120;}
    static boolean road(int x,int z){return Math.abs(x)<=26&&z<=-110&&z>=-114;}
    static double noise(int x,int z){long h=x*341873128712L+z*132897987541L;h=(h^(h>>>13))*0x5DEECE66DL;h^=h>>>17;return (h&0xFFFF)/65535.0;}
    /** The lake bed under the clear lake: a step of shallows, then shelving, clean sand and gravel. */
    static int clearBed(int x,int z){double d=Math.max(0,clearDepth(x,z)-LakeHouseShore.shelf(x,z));return -2-(int)Math.round(7*Math.sqrt(d)+LakeHouseShore.swell(x,z,d));}
    /** The third lake's bed: deep and flat where the house stands. */
    static int thirdBed(int x,int z){if(underHouse(x,z))return GROUND-1;return Math.max(GROUND-1,thirdSlope(x,z,Math.max(0,thirdDepth(x,z)-LakeHouseShore.shelf(x,z))));}
    private static int thirdSlope(int x,int z,double d){return -2-(int)Math.round(27*Math.pow(d,.55)+LakeHouseShore.swell(x,z,d));}
    /** Land: low and level near the water, rising into wooded banks at the edges so no edge of the world shows. */
    static int surface(int x,int z){return embankment(x,z)?LakeHouseShore.slope(x,z):LakeHouseShore.height(x,z);}

    // ------------------------------------------------------------------------------------------------ building
    /** What a part of the scene is laid with: cells from its base, nothing in the vestibule, and a list of what joins its neighbors once everything stands. */
    static final class Site {
        final ServerLevel l;final BlockPos b;final List<BlockPos> connect=new ArrayList<>();
        Site(ServerLevel l,BlockPos b){this.l=l;this.b=b;}
        boolean vestibule(int x,int z){return z>=1;}
        void set(int x,int y,int z,BlockState s){if(vestibule(x,z))return;BuildBlocks.set(l,b.offset(x,y,z),s,F);
            if(s.getBlock() instanceof FenceBlock||s.getBlock() instanceof IronBarsBlock||s.getBlock() instanceof WallBlock)connect.add(b.offset(x,y,z));}
        void set(int x,int y,int z,Block s){set(x,y,z,s instanceof LeavesBlock?s.defaultBlockState().setValue(LeavesBlock.PERSISTENT,true):s.defaultBlockState());}
        void fill(int x0,int y0,int z0,int x1,int y1,int z1,BlockState s){for(int x=Math.min(x0,x1);x<=Math.max(x0,x1);x++)for(int y=Math.min(y0,y1);y<=Math.max(y0,y1);y++)for(int z=Math.min(z0,z1);z<=Math.max(z0,z1);z++)set(x,y,z,s);}
        void fill(int x0,int y0,int z0,int x1,int y1,int z1,Block s){fill(x0,y0,z0,x1,y1,z1,s.defaultBlockState());}
        BlockState at(int x,int y,int z){return BuildBlocks.state(l,b.offset(x,y,z));}
        /** A block that keeps the water round it: anything that can hold water is built holding it below the surface. */
        void wet(int x,int y,int z,BlockState s){set(x,y,z,y<=-1&&s.hasProperty(BlockStateProperties.WATERLOGGED)?s.setValue(BlockStateProperties.WATERLOGGED,true):s);}
        void wet(int x,int y,int z,Block s){wet(x,y,z,s.defaultBlockState());}
    }

    public static void build(ServerLevel l,BlockPos b){
        shore(l,b);piece(l,b,LakeHouse::house);piece(l,b,LakeHouseLanding::raft);LakeHouseShore.grow(l,b);BuildBlocks.part(l,()->LakeHouseInterior.build(l,b));
    }
    /** The land and its two lakes, the culvert between them, and what stands on the near shore. */
    private static void shore(ServerLevel l,BlockPos b){
        BuildBlocks.parts(l,MIN_X,MAX_X,8,x->land(new Site(l,b),x));
        piece(l,b,LakeHouse::culvert);piece(l,b,LakeHouseLanding::boathouse);piece(l,b,LakeHouseLanding::dock);piece(l,b,LakeHouseLanding::beach);
    }
    /** A piece of the scene for itself. Its fences, walls and panes take their joins from what was actually built around them. */
    private static void piece(ServerLevel l,BlockPos b,java.util.function.Consumer<Site> author){
        BuildBlocks.part(l,()->{var s=new Site(l,b);author.accept(s);
            BuildBlocks.after(l,()->{for(var at:s.connect){var st=l.getBlockState(at);var joined=Block.updateFromNeighbourShapes(st,l,at);if(!joined.equals(st))l.setBlock(at,joined,Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE);}});});
    }

    public static void buildEmpty(ServerLevel l,BlockPos b){
        var r=PLACE.room();BuildBlocks.box(l,b.offset(r.minX(),r.minY(),r.minZ()),b.offset(r.maxX(),r.maxY(),r.maxZ()),Blocks.AIR.defaultBlockState(),F);
        shore(l,b);LakeHouseShore.grow(l,b);
        BuildBlocks.then(l,()->{LiteraryRooms.paper(l,b,SOURCE,LiteraryTexts.source(PLACE),LiteraryRooms.holder(PLACE));LiteraryRooms.prop(l,b,ACCOUNT,LiteraryPropBlock.Kind.LEDGER,Direction.SOUTH);LabyrinthBuilder.entrance(l,b,LakeHouseRegistry.SIDING.get().defaultBlockState(),LakeHouseRegistry.DOCK.get().defaultBlockState(),Blocks.SPRUCE_PLANKS.defaultBlockState());LabyrinthBuilder.doors(l,b,LabyrinthPlace.LAKE_HOUSE_EMPTY);NovelRooms.safeApproach(l,b);});
    }

    /** The lowest water in a column, or none: the culvert's channel, then either lake. */
    static int lowestWater(int x,int z){
        if(channel(x,z))return -1;
        if(embankment(x,z))return Integer.MAX_VALUE;
        if(clearLake(x,z))return clearBed(x,z)+1;
        if(thirdLake(x,z))return thirdBed(x,z)+1;
        return Integer.MAX_VALUE;
    }
    /** How far down a column must be solid so that no neighbour's water stands against open space under it. */
    static int footing(int x,int z,int own){
        int low=Math.min(Math.min(lowestWater(x+1,z),lowestWater(x-1,z)),Math.min(lowestWater(x,z+1),lowestWater(x,z-1)));
        return Math.min(own,low==Integer.MAX_VALUE?own:low-1);
    }

    /** Ground, the two lakes and their beds. Water is only ever laid where solid ground holds it in, sides and all. */
    private static void land(Site s,int x){
        for(int z=MIN_Z;z<=0;z++){
            if(channel(x,z))continue;
            if(clearLake(x,z)&&!embankment(x,z)){
                int bed=clearBed(x,z);
                s.fill(x,footing(x,z,bed-2),z,x,bed-1,z,Blocks.STONE);
                s.set(x,bed,z,LakeHouseShore.clearBottom(x,z));
                s.fill(x,bed+1,z,x,-1,z,Blocks.WATER);
                if(bed<-3&&LakeHouseShore.drift(x,z,6,40)>.62&&LakeHouseShore.chance(x,z,41)<.4)s.set(x,bed+1,z,Blocks.SEAGRASS);
                continue;
            }
            if(thirdLake(x,z)&&!embankment(x,z)){
                int bed=thirdBed(x,z);
                s.fill(x,footing(x,z,bed-2),z,x,bed-1,z,Blocks.STONE);
                s.set(x,bed,z,LakeHouseShore.thirdBottom(x,z));
                s.fill(x,bed+1,z,x,-1,z,Blocks.WATER);
                continue;
            }
            int top=surface(x,z);
            int low=LakeHouseShore.lowestBeside(x,z,top),foot=Math.min(footing(x,z,top-3),low);
            if(foot<top-3)s.fill(x,foot,z,x,top-4,z,Blocks.STONE);
            var cover=road(x,z)?ProofrockSurface.ASPHALT.get().defaultBlockState():LakeHouseShore.ground(x,z);
            s.fill(x,top-3,z,x,top-1,z,Blocks.DIRT);
            if(cover.is(Blocks.SAND)||cover.is(Blocks.GRAVEL))s.set(x,top-1,z,cover);
            s.set(x,top,z,cover);
            // Too steep for soil: a ledge of the rock beneath.
            if(top-low>2)s.fill(x,low+1,z,x,top-1,z,LakeHouseShore.ledge(x,z));
        }
    }

    /** 0.4.560: the culvert's cast sections meet here, every eight blocks along the covered run. */
    public static boolean joint(int z){return z==-108||z==-116;}
    /** 0.4.560: each headwall runs from x -4 to 5 across its mouth, the channel two wide in the middle of it. */
    public static final int HEAD_WEST=-4,HEAD_EAST=5;
    /** Something painted on a wall of the culvert (0.4.560), on the face turned to the water. */
    public record Mark(int x,int z,Direction facing,CulvertMarkBlock.Mark mark){}
    /**
     * What is painted, at the height of a reader sitting in a canoe. Going in from the boathouse's lake the west wall is on the
     * left and the east on the right; the arrows on both point on, toward the third lake, and the house is on the west wall
     * under the drive. A hand is on each headwall, beside the mouth, where a canoe coming up to it passes.
     */
    public static final List<Mark> MARKS=List.of(
        new Mark(3,COVER_SOUTH,Direction.SOUTH,CulvertMarkBlock.Mark.HAND),
        new Mark(-1,-105,Direction.EAST,CulvertMarkBlock.Mark.ARROW_RIGHT),
        new Mark(2,-106,Direction.WEST,CulvertMarkBlock.Mark.TALLY),
        new Mark(-1,-107,Direction.EAST,CulvertMarkBlock.Mark.HAND),
        new Mark(2,-109,Direction.WEST,CulvertMarkBlock.Mark.HALF_DOOR),
        new Mark(-1,-110,Direction.EAST,CulvertMarkBlock.Mark.HOUSE_LEFT),
        new Mark(-1,-111,Direction.EAST,CulvertMarkBlock.Mark.HOUSE_RIGHT),
        new Mark(2,-111,Direction.WEST,CulvertMarkBlock.Mark.HAND),
        new Mark(-1,-113,Direction.EAST,CulvertMarkBlock.Mark.HELMET),
        new Mark(2,-113,Direction.WEST,CulvertMarkBlock.Mark.BUBBLES),
        new Mark(-1,-114,Direction.EAST,CulvertMarkBlock.Mark.HAND),
        new Mark(2,-115,Direction.WEST,CulvertMarkBlock.Mark.HAND),
        new Mark(2,-117,Direction.WEST,CulvertMarkBlock.Mark.SPIRAL),
        new Mark(-1,-118,Direction.EAST,CulvertMarkBlock.Mark.BUBBLES),
        new Mark(2,-119,Direction.WEST,CulvertMarkBlock.Mark.ARROW_LEFT),
        new Mark(-2,COVER_NORTH,Direction.NORTH,CulvertMarkBlock.Mark.HAND));

    /**
     * The service drive and its culvert: two wide, dark, and so low under the drive that a reader in a canoe has to duck.
     * One block of air over one of water; a canoe fits, and so does a reader swimming or wading.
     */
    private static void culvert(Site s){
        for(int z=CHANNEL_NORTH;z<=CHANNEL_SOUTH;z++){
            boolean covered=z<=COVER_SOUTH&&z>=COVER_NORTH;
            // Water floor and channel, footed deep enough that the lakes at either mouth stand against stone.
            for(int x=0;x<=1;x++){int foot=footing(x,z,-4);s.fill(x,foot,z,x,-4,z,Blocks.STONE);}
            s.fill(-1,-3,z,2,-2,z,Blocks.SMOOTH_STONE);
            s.set(0,-1,z,Blocks.WATER);s.set(1,-1,z,Blocks.WATER);
            s.fill(0,0,z,1,2,z,Blocks.AIR);
            // Concrete walls, stained low down where the water stands.
            for(int y=-1;y<=0;y++){s.set(-1,y,z,y==-1?LakeHouseRegistry.CULVERT_STAINED.get():LakeHouseRegistry.CULVERT.get());s.set(2,y,z,y==-1?LakeHouseRegistry.CULVERT_STAINED.get():LakeHouseRegistry.CULVERT.get());}
            if(covered){
                // The ceiling, and the drive's own surface over it.
                for(int x=0;x<=1;x++){s.set(x,1,z,LakeHouseRegistry.CULVERT.get());if(surface(x,z)>=2)s.set(x,2,z,road(x,z)?ProofrockSurface.ASPHALT.get():Blocks.GRASS_BLOCK);}
            }
            // 0.4.560: the tube is cast in sections, and where two meet a joint runs up both walls and across the ceiling.
            if(joint(z)){
                for(int x:new int[]{-1,2}){s.set(x,-1,z,LakeHouseRegistry.CULVERT_STAINED.get().defaultBlockState().setValue(CulvertBlock.JOINT,true));s.set(x,0,z,LakeHouseRegistry.CULVERT.get().defaultBlockState().setValue(CulvertBlock.JOINT,true));}
                for(int x=0;x<=1;x++)s.set(x,1,z,LakeHouseRegistry.CULVERT.get().defaultBlockState().setValue(CulvertBlock.JOINT,true));
            }
        }
        // The drive's curbs.
        for(int x=-26;x<=26;x++){s.wet(x,3,-110,Blocks.STONE_BRICK_WALL);s.wet(x,3,-114,Blocks.STONE_BRICK_WALL);}
        // A gate shuts it off at either end, where it goes on as a track.
        for(int x:new int[]{-26,26})for(int z=-113;z<=-111;z++)s.set(x,3,z,Blocks.SPRUCE_FENCE_GATE.defaultBlockState().setValue(FenceGateBlock.FACING,Direction.EAST).setValue(FenceGateBlock.IN_WALL,z!=-112));
        // 0.4.560: a concrete headwall round each mouth, coped, with stone dumped on the banks either side of the channel.
        for(int z:new int[]{COVER_SOUTH,COVER_NORTH}){
            for(int x=HEAD_WEST;x<=HEAD_EAST;x++){
                for(int y=-1;y<=1;y++)if(y==1||x<0||x>1)s.set(x,y,z,y==-1&&(x==-1||x==2)?LakeHouseRegistry.CULVERT_STAINED.get():LakeHouseRegistry.CULVERT.get());
                s.set(x,2,z,LakeHouseRegistry.CULVERT_COPING.get());
            }
            int out=z==COVER_SOUTH?1:-1;
            for(int d=1;d<=2;d++)for(int x=HEAD_WEST-1;x<=HEAD_EAST+1;x++){
                int at=z+out*d;
                if(x>=-1&&x<=2||lowestWater(x,at)!=Integer.MAX_VALUE||surface(x,at)!=-1||noise(x*5,at*3)>(d==1?.85:.55))continue;
                double n=noise(x*11,at*7);
                s.set(x,-1,at,n<.4?Blocks.COBBLESTONE:n<.7?Blocks.MOSSY_COBBLESTONE:Blocks.ANDESITE);
                // A few stones lie on the rest beyond the headwall's ends, where they hide no part of it; nothing that grew on the
                // bank is left standing on them.
                s.set(x,0,at,d==1&&n<.3&&(x<HEAD_WEST||x>HEAD_EAST)?(n<.15?Blocks.MOSSY_COBBLESTONE:Blocks.COBBLESTONE):Blocks.AIR);
            }
        }
        // What is painted on its walls, facing the water.
        for(var m:MARKS)s.set(m.x(),0,m.z(),CulvertMarkBlock.of(m.mark(),m.facing()));
    }

    /** The windows in the roof, two wide and two courses high: over the front slope four, over the back one those the raft does not cover. */
    static final List<BlockPos> SKYLIGHTS=skylights();
    private static final int SKYLIGHT=5;
    private static List<BlockPos> skylights(){
        var out=new ArrayList<BlockPos>();
        for(int i=SKYLIGHT;i<=SKYLIGHT+1;i++)for(int x:new int[]{-7,-6,-3,-2,2,3,6,7}){out.add(new BlockPos(x,EAVES+i,HZ_FRONT+1-i));if(x<6)out.add(new BlockPos(x,EAVES+i,HZ_BACK-1+i));}
        return List.copyOf(out);
    }
    /**
     * Where whoever left the lights on wakes: at the raft's west edge, over the back slope, turned to the windows in it; and where whoever is with them stands,
     * at their left hand, looking down as they do.
     */
    static final Vec3 LOOKING_DOWN=new Vec3(RAFT.getX()-2.55,0,RAFT.getZ()-1.5),BESIDE_THEM=new Vec3(RAFT.getX()-2.55,0,RAFT.getZ()-.2);
    static final float WESTWARD=90,DOWNWARD=50;
    /** The roof laid new over a house that stands: what is told of it from the raft has to be there to be seen. */
    static void roof(ServerLevel l,BlockPos b){roof(new Site(l,b));}
    /** A gabled roof, ridge along the house, shingles stepping down to the eaves on both sides. What sinks out of the lake lies thickest near the ridge, so that from the raft it can be told from the bottom. */
    private static void roof(Site s){
        int half=(HZ_FRONT-HZ_BACK)/2+1;
        for(int i=0;i<=half;i++){
            int y=EAVES+i;var course=LakeHouseRegistry.SHINGLE.get().defaultBlockState().setValue(LakeShingleBlock.COAT,i>=half-2?2:i>=half/2-1?1:0);
            for(int x=-HX-1;x<=HX+1;x++){s.wet(x,y,HZ_FRONT+1-i,course.setValue(StairBlock.FACING,Direction.NORTH));s.wet(x,y,HZ_BACK-1+i,course.setValue(StairBlock.FACING,Direction.SOUTH));}
            // The gable ends are brick.
            for(int z=HZ_BACK+i;z<=HZ_FRONT-i;z++){s.set(-HX,y,z,LakeHouseRegistry.DROWNED_BRICK.get());s.set(HX,y,z,LakeHouseRegistry.DROWNED_BRICK.get());}
        }
        for(int x=-HX-1;x<=HX+1;x++)s.wet(x,EAVES+half+1,(HZ_FRONT+HZ_BACK)/2,LakeHouseRegistry.RIDGE.get());
        for(var at:SKYLIGHTS)s.wet(at.getX(),at.getY(),at.getZ(),LakeHouseRegistry.SKYLIGHT.get().defaultBlockState().setValue(LakeSkylightBlock.FACING,at.getZ()>(HZ_FRONT+HZ_BACK)/2?Direction.NORTH:Direction.SOUTH));
    }

    /** The house on the bottom of the third lake: brick, two floors, a gabled roof a few blocks under the surface. */
    private static void house(Site s){
        int x0=-HX,x1=HX,zf=HZ_FRONT,zb=HZ_BACK;
        // Foundations and floors.
        s.fill(x0-1,GROUND-1,zf+1,x1+1,GROUND-1,zb-1,LakeHouseRegistry.SILT_STONE.get());
        s.fill(x0,GROUND,zf,x1,GROUND,zb,LakeHouseRegistry.FLOOR.get());
        s.fill(x0,UPPER,zf,x1,UPPER,zb,LakeHouseRegistry.FLOOR.get());
        s.fill(x0,EAVES,zf,x1,EAVES,zb,LakeHouseRegistry.FLOOR.get());
        // Walls: brick, with windows on both floors.
        for(int y=GROUND+1;y<EAVES;y++){
            if(y==UPPER)continue;
            for(int x=x0;x<=x1;x++){s.set(x,y,zf,LakeHouseRegistry.DROWNED_BRICK.get());s.set(x,y,zb,LakeHouseRegistry.DROWNED_BRICK.get());}
            for(int z=zb;z<=zf;z++){s.set(x0,y,z,LakeHouseRegistry.DROWNED_BRICK.get());s.set(x1,y,z,LakeHouseRegistry.DROWNED_BRICK.get());}
        }
        for(int sill:new int[]{GROUND+2,UPPER+2})for(int y=sill;y<=sill+1;y++){
            for(int x:new int[]{-6,-5,5,6}){s.wet(x,y,zf,Blocks.GLASS_PANE);s.wet(x,y,zb,Blocks.GLASS_PANE);}
            for(int z:new int[]{-165,-166,-174,-175}){s.wet(x0,y,z,Blocks.GLASS_PANE);s.wet(x1,y,z,Blocks.GLASS_PANE);}
        }
        // The front doorway: one block wide; its half door is hung in a later pass.
        s.set(FRONT_DOOR.getX(),FRONT_DOOR.getY(),zf,Blocks.WATER);s.set(FRONT_DOOR.getX(),FRONT_DOOR.getY()+1,zf,Blocks.WATER);
        // The stone step and its handrails.
        s.wet(0,GROUND,zf+1,Blocks.STONE_BRICK_SLAB);
        for(int x:new int[]{-1,1})s.wet(x,GROUND+1,zf+1,Blocks.IRON_BARS);
        roof(s);
        // The chimney comes up through the back slope to just under the surface.
        for(int y=EAVES;y<=CHIMNEY.getY();y++)for(int dx=0;dx<=1;dx++)s.set(CHIMNEY.getX()+dx,y,CHIMNEY.getZ(),LakeHouseRegistry.DROWNED_BRICK.get());
        // A garden under the front windows: kelp and seagrass, a glow of sea pickles, a low wall.
        for(int x=-8;x<=8;x++){
            if(Math.abs(x)<=1)continue;
            s.wet(x,GROUND,zf+3,Blocks.STONE_BRICK_WALL);
            for(int z=zf+1;z<=zf+2;z++){
                if(noise(x,z)<.45){int h=1+(int)(noise(z,x)*4);for(int y=GROUND;y<GROUND+h;y++)s.set(x,y,z,y==GROUND+h-1?Blocks.KELP:Blocks.KELP_PLANT);}
                else if(noise(x+1,z)<.7)s.set(x,GROUND,z,Blocks.SEAGRASS);
                else s.set(x,GROUND,z,Blocks.SEA_PICKLE.defaultBlockState().setValue(SeaPickleBlock.PICKLES,1+(int)(noise(x,z+1)*3)).setValue(SeaPickleBlock.WATERLOGGED,true));
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ helpers
    public static @Nullable BlockPos base(MinecraftServer s){var origin=HouseSavedData.get(s).houseOrigin();return origin==null?null:LabyrinthPlaces.base(origin,PLACE);}
    public static @Nullable BlockPos emptyBase(MinecraftServer s){var o=HouseSavedData.get(s).houseOrigin();return o==null?null:LabyrinthPlaces.base(o,LabyrinthPlace.LAKE_HOUSE_EMPTY);}
    public static boolean empty(ServerPlayer p){var b=emptyBase(p.server);return b!=null&&p.level().dimension()==NovelRooms.dimension(PLACE)&&IndianLakeRooms.bounds(b,PLACE).contains(p.position());}
    /** The reader's lake: the empty lake once their story has ended there, else the copy they stand in or keep (0.4.156: the lake house has copies, two readers to each). */
    public static @Nullable BlockPos readerBase(ServerPlayer p){return empty(p)?emptyBase(p.server):SceneInstances.base(p,PLACE);}
    public static LabyrinthData.Door destinationEntry(ServerPlayer p,LabyrinthData.Door supplied,LabyrinthPlace place){
        if(place!=PLACE)return supplied;var own=LiteraryVignettes.personal(LabyrinthData.get(p.server),p.getUUID(),PLACE);
        if(!SAID_HELLO.equals(own.getString("Outcome")))return supplied;
        var end=LabyrinthData.get(p.server).door(LabyrinthPlace.LAKE_HOUSE_EMPTY.entryDoorId());return end==null?supplied:end;
    }
    /** Whether a reader is in the lake house's grounds at all. */
    public static boolean inside(ServerPlayer p){
        if(p.level().dimension()!=NovelRooms.dimension(PLACE))return false;var b=readerBase(p);return b!=null&&IndianLakeRooms.bounds(b,PLACE).contains(p.position());
    }
    /** Whether the reader stands on the raft. Relative to the base. */
    public static boolean onRaft(Vec3 r){return Math.abs(r.x-RAFT.getX()-.5)<=3.6&&Math.abs(r.z-RAFT.getZ()-.5)<=2.6&&r.y>=-.3&&r.y<=1.5;}
    /** 0.4.830: that a reader has been told of the roof, and what Tess says of it. */
    private static final String ROOF="RoofSeen0830",ROOF_SAID="Look down. That's a roof.";
    /** Whether a reader above the water is where the roof is near enough under them to be seen: from halfway up its front slope to the raft. */
    private static boolean overTheRoof(ServerPlayer p,Vec3 r){return Math.abs(r.x-.5)<HX+2&&r.z<-164.5&&r.z>-176&&r.y>-1.5&&!p.isEyeInFluid(net.minecraft.tags.FluidTags.WATER);}
    /** Whether the reader's flashlight has gone out (the lounge, on the helmet visit). */
    static boolean flashlightOut(ServerPlayer p){return LiteraryVignettes.personal(LabyrinthData.get(p.server),p.getUUID(),PLACE).getBoolean("FlashlightOut")&&!LakeHouseStory.lit(p);}
    static int stage(CompoundTag own){return own.getInt("Stage");}

    // ------------------------------------------------------------------------------------------------ the reader's part
    /** Each visit starts on the reader's own clock. */
    public static void arrive(ServerPlayer p,CompoundTag own){
        if(own.getBoolean("LakeFreshVisit"))own.putInt("T",0);
        // A reader in Tess's place (0.4.156) has no partner of their own and rides in their diver's canoe.
        if(LakeHousePairs.isPartner(p)){LakeHouseStory.arrive(p,own);LakeHousePairs.takeTessPlace(p,own);return;}
        LakeHousePartner.choose(p,own);LakeHouseStory.arrive(p,own);
        own.putBoolean("CanoeLent",LakeHouseCanoe.ensure(p));
    }
    /** Every five ticks while the reader is in the scene. */
    public static void reader(ServerPlayer p,BlockPos b,CompoundTag own){
        own.putInt("T",own.getInt("T")+5);
        if(LakeHousePairs.partner(p,b,own))return;
        if(LakeHouseStory.reader(p,b,own))return;
        // A reader who arrived before the lake's people did is lent one as soon as they are here; one whose canoe was put away finds
        // another waiting within five seconds.
        if(!own.getBoolean("CanoeLent")||own.getInt("T")%100==5)own.putBoolean("CanoeLent",LakeHouseCanoe.ensure(p));
        var r=p.position().subtract(Vec3.atLowerCornerOf(b));int visit=Math.max(1,own.getInt("Visit"));
        // The flashlight hangs by the boathouse door. The visit's diving gear waits on the raft: the helmet on the second
        // visit, the tanks from the third.
        if(r.z>-10&&LakeHouseGear.give(p,LakeHouseRegistry.FLASHLIGHT.get()))p.displayClientMessage(Component.literal("A flashlight hangs on a nail by the door. You take it."),true);
        if(onRaft(r)){
            if(visit==2&&LakeHouseGear.give(p,LakeHouseRegistry.HELMET.get()))p.displayClientMessage(Component.literal("A gold diving helmet sits on the raft, its hose coupled to the compressor."),true);
            else if(visit>=3&&LakeHouseGear.give(p,LakeHouseRegistry.TANKS.get()))p.displayClientMessage(Component.literal("A pair of air tanks lies on the raft, filled."),true);
        }
        LakeHouseDive.hose(p,b,own);
        if(r.z<CHANNEL_NORTH)own.putBoolean("ReachedThird",true);
        // 0.4.830: what lies under them, the first time they come over it.
        if(visit==1&&overTheRoof(p,r)&&!own.getBoolean("SawFoyer")&&!own.getBoolean(ROOF)){
            own.putBoolean(ROOF,true);var with=LakeHouseTess.actor(p,own);boolean friend=LakeHousePairs.partnerHere(p)!=null;
            if(friend||with!=null&&with.distanceToSqr(p)<144)LakeHouseTess.line(p,with,ROOF_SAID);
            if(friend||with==null||with.distanceToSqr(p)>=144)p.displayClientMessage(Component.literal("There's a roof under the water here."),true);
        }
        // The visit's beat: how far into the house the reader got, and back up into the air.
        if(within(r)){
            if(r.z>HZ_FRONT-5)own.putBoolean("SawFoyer",true);
            if(visit>=2&&r.z<HZ_FRONT-9)own.putBoolean("SawBack",true);
        }
        boolean surfaced=r.z<CHANNEL_NORTH&&r.y>-1.5&&!p.isEyeInFluid(net.minecraft.tags.FluidTags.WATER);
        if(surfaced&&own.getInt("Beat")<visit){
            if(visit==1&&own.getBoolean("SawFoyer")){own.putInt("Beat",visit);p.displayClientMessage(Component.literal("There's furniture down there."),false);}
            else if(visit==2&&own.getBoolean("SawBack")){own.putInt("Beat",visit);p.displayClientMessage(Component.literal("There's a staircase at the back, with a red runner on it."),false);}
        }
    }
    /**
     * 0.4.830: anywhere in the house, from the scene's base: on its two floors, below them, and under its roof, which draws in a block for every block
     * up. The parts of the scene each had an answer of their own; for some the eaves were outside, for some the pool as well.
     */
    public static boolean within(Vec3 r){
        double in=Math.max(0,r.y-EAVES-1);
        return Math.abs(r.x-.5)<HX&&r.z<HZ_FRONT-in&&r.z>HZ_BACK+1+in&&r.y>MIN_Y;
    }
    /** True when a click in the scene is used up. */
    public static boolean click(ServerPlayer p,BlockPos b,BlockPos rel,CompoundTag own){return LakeHouseStory.click(p,b,rel,own);}
    public static void talk(ServerPlayer p,LiteraryActor a,CompoundTag own){LakeHouseStory.talk(p,a,own);}

    // ------------------------------------------------------------------------------------------------ the account
    public static final String SAID_HELLO="said_hello",LEFT_THE_LIGHTS_ON="left_the_lights_on",STAYED="stayed_a_little_longer";
    public static String account(CompoundTag own){
        if(own.getBoolean(LakeHousePairs.SIDE))return LakeHousePartner.partnerAccount(own);
        String ending=switch(own.getString("Outcome")){
            case LEFT_THE_LIGHTS_ON->"THE LIGHTS\n\nEvery light in the house came on at once. I didn't go up. I swam out through the half door and didn't look back until I was on the raft. From up there you can see it, lit, all the way down. It was still lit when I left.";
            case STAYED->"THE PLACE AT THE TABLE\n\nOne of the chairs at the table had air in it, so I sat down. The lights went down one at a time and I stayed where I was. I woke on the raft. They tell me it was days. My place is still set down there.";
            default->"THE EMPTY LAKE\n\nI went up the stairs with the lights on and put my hand on its shoulder. I said my name. Then it was dark, and when I came up there was nothing under me but water. I've been back. The roof isn't there. I still have the flashlight.";
        };return LakeHousePartner.accountOpening(own)+ending+(own.getBoolean("RuleBroken")?"\n\nI tested the rule twice. Nothing came loose, but someone walked upstairs afterward. I had asked how.":"");
    }

    // ------------------------------------------------------------------------------------------------ the shared clock
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){
        var s=e.getServer();if(s.getTickCount()%10!=1)return;var l=s.getLevel(NovelRooms.dimension(PLACE));if(l==null||!LabyrinthBuilder.isPlaceReady(LabyrinthData.get(s),PLACE))return;
        if(s.getTickCount()%40==11)LakeHousePairs.refresh(s);
        // The original and every copy that stands has its own compressor, canoes and lent gear.
        for(var b:SceneInstances.bases(s,PLACE)){
            if(!Chunks.column(l,b.offset(COMPRESSOR)))continue;
            LakeHouseDive.compressor(l,b,s.getTickCount());
            if(s.getTickCount()%40!=11)continue;
            if(Chunks.column(l,b.offset(CANOE)))LakeHouseCanoe.tidy(l,b);
            LakeHouseGear.tidy(l,box(b));LakeHouseInterior.renew(l,b);
        }
    }
    /** The scene's box, absolute. */
    public static AABB box(BlockPos b){return new AABB(b.getX()+MIN_X,b.getY()+MIN_Y,b.getZ()+MIN_Z,b.getX()+MAX_X+1,b.getY()+MAX_Y+1,b.getZ()+1);}
}

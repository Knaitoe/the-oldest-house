package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.Chunks;
import io.github.knaitoe.theoldesthouse.labyrinth.RepairBlock.Kind;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * 0.4.807, the Repair Visit (docs/REPAIR_VISIT_0_4_807.md): a two-story row house, built whole in its interior slot, with the night
 * over its back yard. The House's door is its front door, in the south wall at (0, 0, 0).
 * <p>
 * Downstairs, the front room, with the stair rising north along its east side, and through the door in its north wall the kitchen,
 * the back door, and the yard behind its walls. Upstairs, the landing at the stair's head, the front bedroom over the front room, the
 * bathroom over the kitchen, and a box room behind it. Under the floor, the crawl space, one and a half high, from the coal hole in the
 * yard to the stopcock under the front step. Its materials, doors and lights are its own (OrdinaryHallRegistry's repair_*), and so are
 * its fittings and furniture (RepairBlock), drawn by tools/draw_repair_visit.py.
 * <p>
 * All positions are relative to the place's base, the floor inside the front door; north is negative z.
 */
public final class RepairSite {
    private RepairSite(){}
    private static final int F=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE;
    public static final int WEST=-7,EAST=5,NORTH=-25,BOTTOM=-5,TOP=9,SOUTH=0;
    /** An area of the house: its air from (x0,y0,z0) to (x1,y1,z1), standing on y0. */
    public record Area(String name,int x0,int y0,int z0,int x1,int y1,int z1){
        public boolean contains(Vec3 r){return r.x>=x0&&r.x<x1+1&&r.z>=z0&&r.z<z1+1&&r.y>y0-1&&r.y<y1+1;}
        boolean holds(int x,int y,int z){return x>=x0&&x<=x1&&y>=y0&&y<=y1&&z>=z0&&z<=z1;}
    }
    public static final Area FRONT=new Area("front room",-5,0,-7,1,2,-1),NOOK=new Area("front room",2,0,-7,3,2,-6),
        KITCHEN=new Area("kitchen",-5,0,-14,3,2,-9),YARD=new Area("yard",-5,0,-23,3,8,-17),
        STAIR=new Area("stair",2,0,-5,3,6,-1),LANDING=new Area("landing",2,4,-14,3,6,-6),
        FRONT_BEDROOM=new Area("front bedroom",-5,4,-7,0,6,-1),BATHROOM=new Area("bathroom",-2,4,-11,0,6,-9),
        BOX_ROOM=new Area("box room",-5,4,-14,0,6,-13),CRAWL=new Area("crawl space",-5,-3,-17,3,-3,-1);
    public static final List<Area> ROOMS=List.of(FRONT,NOOK,KITCHEN,STAIR,LANDING,FRONT_BEDROOM,BATHROOM,BOX_ROOM);
    /** Whether a position is in the house above ground, or in the crawl space, or anywhere of the place's at all. */
    public static boolean indoors(Vec3 r){for(var a:ROOMS)if(a.contains(r))return true;return false;}
    public static boolean under(Vec3 r){return r.x>=CRAWL.x0()&&r.x<CRAWL.x1()+1&&r.z>=CRAWL.z0()&&r.z<CRAWL.z1()+1&&r.y>=-3.01&&r.y<-1;}
    /**
     * The doors: the kitchen's off the front room, the back door, the front bedroom's, the bathroom's and the box room's off the landing.
     * The back wall is two thick, papered inside and brick to the yard; the back door stands in its inner course.
     */
    public static final BlockPos KITCHEN_DOOR=new BlockPos(-1,0,-8),BACK_DOOR=new BlockPos(0,0,-15),BEDROOM_DOOR=new BlockPos(1,4,-6),
        BATH_DOOR=new BlockPos(1,4,-10),BOX_DOOR=new BlockPos(1,4,-13);
    public static final List<BlockPos> DOORS=List.of(KITCHEN_DOOR,BACK_DOOR,BEDROOM_DOOR,BATH_DOOR,BOX_DOOR);
    /** The n-th tread (from nought) stands at y n, z -2-n, over the stair's two columns. */
    public static final int TREADS=4;
    public static boolean onStair(Vec3 r){return r.x>=2&&r.x<4&&r.z>=-6&&r.z<-1&&r.y>=0&&r.y<4.6;}

    // ------------------------------------------------------------------------------------------------ the fittings
    /** Inside the front door: the doormat, with the job sheet on it (the source); the hall stand beside the door (the account); the coat stand. */
    public static final BlockPos DOORMAT=new BlockPos(0,-1,-1),HALL_STAND=new BlockPos(-2,0,-1),HOOKS=new BlockPos(1,0,-1);
    public static final BlockPos SOURCE=DOORMAT,ENDING=HALL_STAND;
    /** The chair in the way inside the door, and where it is moved to. */
    public static final BlockPos CHAIR=new BlockPos(-1,0,-2),CHAIR_MOVED=new BlockPos(-5,0,-2);
    /** The front room's low table under the middle of its ceiling, and that ceiling: the cells that sag. */
    public static final BlockPos LOW_TABLE=new BlockPos(-3,0,-4);
    public static final List<BlockPos> SAG=List.of(new BlockPos(-3,3,-4),new BlockPos(-2,3,-4),new BlockPos(-3,3,-5),new BlockPos(-2,3,-5),new BlockPos(-3,3,-3),new BlockPos(-2,3,-3));
    /** Each of those cells' part of the one bulge, in the same order. */
    public static final List<Kind> SAG_KINDS=List.of(Kind.SAG_W,Kind.SAG_E,Kind.SAG_NW,Kind.SAG_NE,Kind.SAG_SW,Kind.SAG_SE);
    /** Where the plaster comes down on the front room's floor once the ceiling bursts, round the low table and the rug. */
    public static final List<BlockPos> FALLEN=List.of(new BlockPos(-3,0,-5),new BlockPos(-2,0,-5),new BlockPos(-2,0,-4),new BlockPos(-2,0,-3));
    /** The front room's furniture: the fireplace on its west wall and the hearth rug before it, the settee, the armchair, the banister. */
    public static final BlockPos FIREPLACE=new BlockPos(-5,0,-3),RUG=new BlockPos(-4,0,-3),SETTEE=new BlockPos(-4,0,-7),ARMCHAIR=new BlockPos(-1,0,-5);
    /** The kitchen: the table under the drip, the drip in the ceiling over it, its chairs, the stove, the sink and the broom. */
    public static final BlockPos TABLE=new BlockPos(-1,0,-11),DRIP=new BlockPos(-1,3,-11),STOVE=new BlockPos(-4,0,-14),SINK=new BlockPos(-3,0,-14),BROOM=new BlockPos(3,0,-9);
    /** The bathroom's basin, over the kitchen table; the bucket on its floor. */
    public static final BlockPos TAP=new BlockPos(-1,4,-11),BUCKET=new BlockPos(-2,4,-9);
    /** The front bedroom's north wall, which the bathroom's pipe runs through; the skirting over the pipe; where the stain starts. */
    public static final int STAIN_Z=-8;
    public static final BlockPos SKIRTING=new BlockPos(-2,4,-8),STAIN_FROM=new BlockPos(-2,5,-8);
    /** The bed in the front bedroom, its head and foot, and where dinner goes on it. */
    public static final BlockPos BED_HEAD=new BlockPos(-5,4,-3),BED_FOOT=new BlockPos(-4,4,-3),BED_TRAY=new BlockPos(-4,5,-3);
    public static final BlockPos BOX_HEAD=new BlockPos(-5,4,-14),BOX_FOOT=new BlockPos(-4,4,-14),DRESSER=new BlockPos(-5,4,-6);
    /** The landing's top board, at the stair's head, over the stop valve; where dinner goes on the landing. */
    public static final BlockPos BOARD=new BlockPos(2,3,-6),LANDING_TRAY=new BlockPos(3,4,-11);
    /** Where the landing's plaster comes down once it sags: half a block lower over these. */
    public static final List<BlockPos> LOW_CEILING=List.of(new BlockPos(2,5,-8),new BlockPos(3,5,-8),new BlockPos(2,5,-9),new BlockPos(3,5,-9),new BlockPos(2,5,-10),new BlockPos(3,5,-10));
    /** The coal hole's plate in the yard, the ladder under it, and the stopcock under the front step. */
    public static final BlockPos HATCH=new BlockPos(2,-1,-17),STOPCOCK=new BlockPos(0,-3,-1);
    /** The front step's grating over the stopcock, letting a little street light in; the yard's bin; the outside toilet's door. */
    public static final BlockPos GRATING=new BlockPos(0,-2,-1),BIN=new BlockPos(-3,0,-17),PRIVY=new BlockPos(4,0,-22);
    /** The way on: the yard's back gate. */
    public static final BlockPos ONWARD=new BlockPos(-2,0,-24);
    /** Where the resident keeps with dinner in each of its places: the kitchen, the front room, the landing, the front bedroom. */
    public static final BlockPos[] RESIDENT={new BlockPos(-3,0,-12),new BlockPos(-4,0,-5),new BlockPos(2,4,-12),new BlockPos(-2,4,-3)};
    /**
     * The ways between those places, each a run of points walked straight from one to the next: round the kitchen table and its chair and
     * the front room's low table, and up the stair tread by tread.
     */
    public static final Vec3[][] CARRY={
        {new Vec3(-2.5,0,-11.5),new Vec3(-2.5,0,-9.5),new Vec3(-.5,0,-9.5),new Vec3(-.5,0,-6.5),new Vec3(-3.5,0,-4.5)},
        {new Vec3(-3.5,0,-4.5),new Vec3(-1.5,0,-4.5),new Vec3(-.5,0,-1.5),new Vec3(1.5,0,-1.5),new Vec3(2.5,0,-.5),new Vec3(2.5,1,-1.5),new Vec3(2.5,2,-2.5),new Vec3(2.5,3,-3.5),new Vec3(2.5,4,-4.5),
            new Vec3(2.5,4,-5.5),new Vec3(2.5,4,-11.5)},
        {new Vec3(2.5,4,-11.5),new Vec3(2.5,4,-5.5),new Vec3(-.5,4,-5.5),new Vec3(-1.5,4,-3.5)}};

    /** The floor cells of the kitchen the puddle spreads over, nearest the drip first. */
    public static List<BlockPos> kitchenFloor(){
        var out=new ArrayList<BlockPos>();
        for(int x=KITCHEN.x0();x<=KITCHEN.x1();x++)for(int z=KITCHEN.z0();z<=KITCHEN.z1();z++)out.add(new BlockPos(x,0,z));
        out.sort(Comparator.comparingDouble((BlockPos c)->c.distSqr(new BlockPos(TABLE.getX(),0,TABLE.getZ()))).thenComparingInt(BlockPos::getX).thenComparingInt(BlockPos::getZ));
        return out;
    }
    /** The front bedroom's north wall cell's slice of the one stain: columns A to F west to east, rows 1 to 3 up from the skirting. */
    public static Kind stain(int x,int y){return Kind.valueOf("STAIN_"+(char)('A'+x-FRONT_BEDROOM.x0())+(y-3));}
    /** The front bedroom's north wall, the stain's start first; the cell over the split is the skirting's. */
    public static List<BlockPos> stainWall(){
        var out=new ArrayList<BlockPos>();
        for(int x=FRONT_BEDROOM.x0();x<=FRONT_BEDROOM.x1();x++)for(int y=4;y<=6;y++)if(!(x==SKIRTING.getX()&&y==SKIRTING.getY()))out.add(new BlockPos(x,y,STAIN_Z));
        out.sort(Comparator.comparingDouble((BlockPos c)->c.distSqr(STAIN_FROM)).thenComparingInt(BlockPos::getX).thenComparingInt(BlockPos::getY));
        return out;
    }
    /** The front room's floor, flooded ankle deep once its ceiling has burst. */
    public static List<BlockPos> frontFloor(){
        var out=new ArrayList<BlockPos>();
        for(var a:List.of(FRONT,NOOK))for(int x=a.x0();x<=a.x1();x++)for(int z=a.z0();z<=a.z1();z++)out.add(new BlockPos(x,0,z));
        return out;
    }

    // ------------------------------------------------------------------------------------------------ building
    private static void set(ServerLevel l,BlockPos b,int x,int y,int z,BlockState s){BuildBlocks.set(l,b.offset(x,y,z),s,F);}
    private static void set(ServerLevel l,BlockPos b,BlockPos at,BlockState s){BuildBlocks.set(l,b.offset(at),s,F);}
    private static void box(ServerLevel l,BlockPos b,int x0,int y0,int z0,int x1,int y1,int z1,BlockState s){NovelRooms.box(l,b,x0,y0,z0,x1,y1,z1,s);}
    private static void air(ServerLevel l,BlockPos b,Area a){box(l,b,a.x0(),a.y0(),a.z0(),a.x1(),a.y1(),a.z1(),AIR);}
    public static BlockState mat(String name){return OrdinaryHallRegistry.repairMaterial(name).defaultBlockState();}
    static BlockState fit(Kind kind,Direction facing,int stage){return RepairBlock.of(kind,facing,stage);}
    private static final BlockState AIR=Blocks.AIR.defaultBlockState();
    private static final Direction N=Direction.NORTH,S=Direction.SOUTH,E=Direction.EAST,W=Direction.WEST;

    /** The house as it is before anything has happened in it: dry upstairs, the drip in the kitchen ceiling, dinner on the kitchen table. */
    public static void build(ServerLevel l,BlockPos b){
        box(l,b,WEST,BOTTOM,NORTH,EAST,TOP,SOUTH,mat("night"));
        box(l,b,WEST,BOTTOM,NORTH,EAST,-1,SOUTH,mat("crawl_earth"));
        box(l,b,-6,-1,-16,4,8,0,mat("brick"));
        for(var a:List.of(FRONT,NOOK,KITCHEN,STAIR,LANDING,FRONT_BEDROOM,BATHROOM,BOX_ROOM,YARD))air(l,b,a);
        floors(l,b);stair(l,b);yard(l,b);crawl(l,b);
        for(var d:DOORS)door(l,b,d);
        PartyWalls.paper(l,b,PAPERED.stream().map(a->new PartyWalls.Room(a.x0(),a.y0(),a.z0(),a.x1(),a.y1(),a.z1(),y->paper(a,y))).toList());
        downstairs(l,b);upstairs(l,b);
    }
    /** Each room's walls and what hangs them; where two rooms share a wall, each side of it wears its own room's (0.4.845: the later here had papered both). */
    private static final List<Area> PAPERED=List.of(LANDING,STAIR,NOOK,KITCHEN,FRONT,BOX_ROOM,FRONT_BEDROOM,BATHROOM);
    /** The front bedroom has a baseboard, as the wall with the pipe behind it has (0.4.845: that one wall had been the only one). */
    private static BlockState paper(Area a,int y){return mat(a==KITCHEN?"kitchen_paper":a==FRONT_BEDROOM&&y==a.y0()?"bedroom_foot":a==FRONT_BEDROOM||a==BOX_ROOM?"bedroom_paper":a==BATHROOM?"bath_tile":"paper");}
    /**
     * The paper and tiles on the walls, the boards and linoleum underfoot, the plaster overhead. Upstairs floors are downstairs' ceilings:
     * one block each, carpet or linoleum on top and plaster under. The doorways' sills are floor.
     */
    private static void floors(ServerLevel l,BlockPos b){
        for(var a:PAPERED)for(int x=a.x0()-1;x<=a.x1()+1;x++)for(int z=a.z0()-1;z<=a.z1()+1;z++)for(int y=a.y0();y<=a.y1();y++)if(!open(x,y,z))set(l,b,x,y,z,paper(a,y));
        for(int pass=1;pass<3;pass++)for(var a:ROOMS)for(int x=a.x0();x<=a.x1();x++)for(int z=a.z0();z<=a.z1();z++){
            if(pass==1&&!open(x,a.y0()-1,z))set(l,b,x,a.y0()-1,z,mat(a==KITCHEN?"lino":"boards"));
            if(pass==2&&!open(x,a.y1()+1,z))set(l,b,x,a.y1()+1,z,mat("plaster"));
        }
        for(var a:List.of(FRONT_BEDROOM,BOX_ROOM,BATHROOM,LANDING))box(l,b,a.x0(),3,a.z0(),a.x1(),3,a.z1(),mat(a==BATHROOM?"bath_floor":a==LANDING?"landing_floor":"bedroom_floor"));
        for(var d:DOORS)set(l,b,d.below(),mat(d.getY()>0?"landing_floor":"boards"));
    }
    /** Whether a cell is open by the plan; the build is worked out from the plan, never read back from the world. */
    static boolean open(int x,int y,int z){
        for(var a:ROOMS)if(a.holds(x,y,z))return true;
        for(var d:DOORS)if(x==d.getX()&&z==d.getZ()&&(y==d.getY()||y==d.getY()+1))return true;
        return x==0&&z==0&&(y==0||y==1);
    }
    /** The stair up the front room's east side, carpeted, under it filled, and the plaster over the hall at its foot. */
    private static void stair(ServerLevel l,BlockPos b){
        for(int n=0;n<TREADS;n++)for(int x=2;x<=3;x++)for(int y=0;y<n;y++)set(l,b,x,y,-2-n,mat("boards"));
        treads(l,b,false);
        for(int x=2;x<=3;x++){set(l,b,x,3,-1,mat("plaster"));set(l,b,x,4,-1,mat("paper"));}
        set(l,b,BOARD,fit(Kind.BOARD,N,0));
    }
    /**
     * 0.4.849: the plaster over the hall had reached over the first tread as well, a block and a half above the second one's carpet, and nobody had ever got upstairs, where the first of
     * the repairs waits. A house that stands already has it taken down when somebody comes in or is in it.
     */
    static void clearStair(ServerLevel l,BlockPos b){
        if(!Chunks.all(l,new AABB(b.offset(1,4,-2)).inflate(4,2,3)))return;
        boolean taken=false;for(int x=2;x<=3;x++)for(int y=3;y<=4;y++){var at=b.offset(x,y,-2);if(!NavigationAids.isClear(l.getBlockState(at))){l.setBlock(at,AIR,Block.UPDATE_ALL);taken=true;}}
        // The wall between the stair and the front bedroom had been papered as nobody could see it from the stair.
        if(taken)PartyWalls.paper(l,b,List.of(new PartyWalls.Room(2,4,-2,3,4,-2,y->paper(STAIR,y)),new PartyWalls.Room(0,4,-2,0,4,-2,y->paper(FRONT_BEDROOM,y))));
    }
    /** The n-th tread at y n, z -2-n; its carpet soaked while the water is on the stairs. */
    public static void treads(ServerLevel l,BlockPos b,boolean wet){
        var s=(wet?OrdinaryHallRegistry.REPAIR_TREADS_WET:OrdinaryHallRegistry.REPAIR_TREADS).get().defaultBlockState().setValue(StairBlock.FACING,N);
        for(int n=0;n<TREADS;n++)for(int x=2;x<=3;x++)set(l,b,x,n,-2-n,s);
    }
    private static void door(ServerLevel l,BlockPos b,BlockPos at){
        door(l,b,at,(at.equals(BACK_DOOR)?OrdinaryHallRegistry.REPAIR_BACK_DOOR:OrdinaryHallRegistry.REPAIR_DOOR).get(),at.getZ()==-8||at.getZ()==-15?N:W);
    }
    private static void door(ServerLevel l,BlockPos b,BlockPos at,DoorBlock door,Direction facing){
        var s=door.defaultBlockState().setValue(DoorBlock.FACING,facing).setValue(DoorBlock.HINGE,DoorHingeSide.LEFT).setValue(DoorBlock.OPEN,false);
        set(l,b,at,s.setValue(DoorBlock.HALF,DoubleBlockHalf.LOWER));set(l,b,at.above(),s.setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER));
    }
    private static BlockState hatch(){return OrdinaryHallRegistry.REPAIR_COAL_PLATE.get().defaultBlockState().setValue(TrapDoorBlock.FACING,S).setValue(TrapDoorBlock.HALF,Half.TOP).setValue(TrapDoorBlock.OPEN,false);}
    /** Across the yards, the next street's backs: their brick, a few lit windows on each floor, their roofs, and the night over them. */
    private static BlockState backs(int y,int k){return mat(y==8?"far_roof":(y==4||y==6)&&Math.floorMod(2*k+y,5)==0?"far_window":"far_wall");}
    /**
     * The yard: flags underfoot, its walls and the backs beyond them, the coal hole's plate, the outside toilet's door, the bin and the
     * washing line; on the house's back, its windows, the lights, the drainpipe and the gutter.
     */
    private static void yard(ServerLevel l,BlockPos b){
        box(l,b,-6,-1,-24,4,-1,-16,mat("flags"));
        box(l,b,-6,0,-24,-6,2,-17,mat("brick"));box(l,b,4,0,-24,4,2,-17,mat("brick"));box(l,b,-6,0,-24,4,2,-24,mat("brick"));
        for(int y=3;y<=8;y++){for(int z=-24;z<=-17;z++){set(l,b,-6,y,z,backs(y,z));set(l,b,4,y,z,backs(y,-z));}for(int x=-5;x<=3;x++)set(l,b,x,y,-24,backs(y,x));}
        set(l,b,BACK_DOOR.north(),AIR);set(l,b,BACK_DOOR.north().above(),AIR);
        set(l,b,HATCH,hatch());
        door(l,b,PRIVY,OrdinaryHallRegistry.REPAIR_PRIVY_DOOR.get(),E);
        set(l,b,BIN,fit(Kind.DUSTBIN,S,0));
        for(int x=YARD.x0();x<=YARD.x1();x++)set(l,b,x,2,-20,fit(Kind.WASHING_LINE,N,x==-4||x==1?1:x==-2?2:0));
        set(l,b,-2,1,-16,fit(Kind.WINDOW,S,2));set(l,b,-3,5,-16,fit(Kind.WINDOW,S,3));
        var light=OrdinaryHallRegistry.REPAIR_YARD_LIGHT.get().defaultBlockState();set(l,b,-4,2,-17,light);set(l,b,2,2,-17,light);
        for(int y=0;y<=7;y++)set(l,b,3,y,-17,fit(Kind.DRAINPIPE,N,y==0?2:y==7?1:0));
        for(int x=YARD.x0();x<=YARD.x1();x++)set(l,b,x,8,-17,fit(Kind.GUTTER,N,0));
    }
    /**
     * Under the floor: clay below, the joists overhead every other row with the boards showing between them, the shaft down from the coal
     * hole with its ladder, the lead pipe along the west side, the main, and the front step's grating letting a little light in.
     */
    private static void crawl(ServerLevel l,BlockPos b){
        air(l,b,CRAWL);
        var joist=fit(Kind.JOIST,N,0);
        for(int x=CRAWL.x0();x<=CRAWL.x1();x++)for(int z=CRAWL.z0();z<=CRAWL.z1();z++)set(l,b,x,-2,z,(z&1)==0||z==CRAWL.z0()?joist:AIR);
        set(l,b,GRATING,OrdinaryHallRegistry.REPAIR_GRATING.get().defaultBlockState());
        for(int y=-3;y<=-2;y++)set(l,b,HATCH.getX(),y,HATCH.getZ(),Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING,S));
        set(l,b,HATCH.getX(),-2,HATCH.getZ()+1,joist);
        for(int z=-2;z>=-16;z--)set(l,b,-5,-3,z,fit(Kind.PIPE,N,z==-9?1:0));
        set(l,b,STOPCOCK,fit(Kind.STOPCOCK,N,0));
    }
    private static void lamp(ServerLevel l,BlockPos b,int x,int y,int z){set(l,b,x,y,z,OrdinaryHallRegistry.REPAIR_LAMP.get().defaultBlockState());}
    private static void downstairs(ServerLevel l,BlockPos b){
        set(l,b,DOORMAT,fit(Kind.DOORMAT,N,0));
        set(l,b,HALL_STAND,fit(Kind.HALL_STAND,N,0));
        set(l,b,HOOKS,fit(Kind.COAT_STAND,N,1));
        set(l,b,CHAIR,fit(Kind.KITCHEN_CHAIR,S,0));
        set(l,b,LOW_TABLE,fit(Kind.LOW_TABLE,N,0));
        for(int i=0;i<SAG.size();i++)set(l,b,SAG.get(i),fit(SAG_KINDS.get(i),N,0));
        set(l,b,FIREPLACE,fit(Kind.FIREPLACE,E,0));set(l,b,FIREPLACE.above(),fit(Kind.FIREPLACE,E,1));
        for(int i=0;i<4;i++)set(l,b,RUG.offset(i&1,0,i>>1),fit(Kind.RUG,N,i));
        set(l,b,SETTEE,fit(Kind.SETTEE,S,0));set(l,b,SETTEE.west(),fit(Kind.SETTEE,S,1));
        set(l,b,ARMCHAIR,fit(Kind.ARMCHAIR,W,0));
        set(l,b,-3,1,-7,fit(Kind.PICTURE,S,0));
        set(l,b,-4,1,0,fit(Kind.WINDOW,N,0));set(l,b,-3,1,0,fit(Kind.WINDOW,N,1));
        for(int z=-5;z<=-4;z++)set(l,b,1,0,z,fit(Kind.BANISTER,N,0));
        set(l,b,1,0,-3,fit(Kind.BANISTER,N,1));
        set(l,b,2,0,-7,fit(Kind.VACUUM,S,0));set(l,b,3,0,-7,fit(Kind.BUCKET,S,0));set(l,b,3,1,-7,fit(Kind.METER,S,0));
        lamp(l,b,-4,2,-2);lamp(l,b,1,2,-12);
        set(l,b,TABLE,fit(Kind.TABLE,N,3));
        set(l,b,TABLE.west(),fit(Kind.KITCHEN_CHAIR,E,0));set(l,b,TABLE.east(),fit(Kind.KITCHEN_CHAIR,W,0));
        set(l,b,STOVE,fit(Kind.COOKER,S,0));set(l,b,SINK,fit(Kind.SINK,S,0));set(l,b,SINK.above(2),fit(Kind.WALL_CUPBOARD,S,0));
        set(l,b,1,1,-14,fit(Kind.CALENDAR,S,0));set(l,b,-2,1,-15,fit(Kind.WINDOW,S,2));
        set(l,b,BROOM,fit(Kind.BROOM,N,0));
    }
    private static void upstairs(ServerLevel l,BlockPos b){
        for(int x=FRONT_BEDROOM.x0();x<=FRONT_BEDROOM.x1();x++)for(int y=4;y<=6;y++)set(l,b,x,y,STAIN_Z,fit(stain(x,y),S,0));
        set(l,b,TAP,fit(Kind.TAP,S,0));
        set(l,b,-1,5,-11,fit(Kind.MIRROR,S,0));
        for(int i=0;i<3;i++)set(l,b,0,4+i,-11,fit(Kind.TOILET,S,i));
        set(l,b,-2,4,-11,fit(Kind.BATH,N,0));set(l,b,-2,4,-10,fit(Kind.BATH,N,1));
        set(l,b,0,5,-9,fit(Kind.TOWEL_RAIL,W,0));set(l,b,BUCKET,fit(Kind.BUCKET,S,0));
        set(l,b,BED_HEAD,fit(Kind.BED,E,0));set(l,b,BED_FOOT,fit(Kind.BED,E,1));
        set(l,b,BOX_HEAD,fit(Kind.BED,E,0));set(l,b,BOX_FOOT,fit(Kind.BED,E,1));
        set(l,b,DRESSER,fit(Kind.DRAWERS,E,0));set(l,b,-5,4,-4,fit(Kind.NIGHTSTAND,E,0));
        set(l,b,0,4,-14,fit(Kind.TANK,S,0));set(l,b,0,5,-14,fit(Kind.TANK,S,1));
        set(l,b,-3,4,-14,fit(Kind.BOXES,S,0));set(l,b,-2,4,-14,fit(Kind.BOXES,S,1));set(l,b,-1,4,-14,fit(Kind.SUITCASE,S,1));
        set(l,b,-3,4,-13,fit(Kind.CLOTHES_HORSE,S,0));set(l,b,-3,5,-15,fit(Kind.WINDOW,S,3));
        set(l,b,2,5,-12,fit(Kind.PICTURE,E,1));
        lamp(l,b,-2,6,-4);lamp(l,b,3,6,-10);lamp(l,b,-1,6,-10);lamp(l,b,-3,6,-13);
    }
    /** Every fitting put back as it was built, the doors shut, the chair back in the way, the stair dry and the landing's plaster up. */
    public static void refit(ServerLevel l,BlockPos b){
        for(var c:FALLEN)set(l,b,c,AIR);
        downstairs(l,b);upstairs(l,b);
        set(l,b,BOARD,fit(Kind.BOARD,N,0));set(l,b,STOPCOCK,fit(Kind.STOPCOCK,N,0));
        set(l,b,CHAIR_MOVED,AIR);set(l,b,LANDING_TRAY,AIR);set(l,b,BED_TRAY,AIR);
        for(var d:DOORS)door(l,b,d);
        door(l,b,PRIVY,OrdinaryHallRegistry.REPAIR_PRIVY_DOOR.get(),E);
        set(l,b,HATCH,hatch());
        treads(l,b,false);lowCeiling(l,b,false);
    }
    /** The landing's plaster come half a block lower, dripping, so that a reader goes under it crouching. */
    public static void lowCeiling(ServerLevel l,BlockPos b,boolean low){
        var s=low?fit(Kind.LOW_PLASTER,N,1):AIR;
        for(var c:LOW_CEILING)set(l,b,c,s);
    }
}

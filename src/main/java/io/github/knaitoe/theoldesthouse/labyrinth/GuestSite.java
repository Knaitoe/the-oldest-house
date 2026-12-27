package io.github.knaitoe.theoldesthouse.labyrinth;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * 0.4.814, Off Season (OffSeason, docs/OFF_SEASON_0_4_814.md): Gull House, a guesthouse on a sea front in October. The House's door
 * is its front door, into the hall: Mrs. Penrose, the table with the last lodger's diary on it, and the table where the bill is left.
 * A corridor runs across the house behind the hall, with a side door out at its east end (the way on), and off it the two guest rooms,
 * A to the west and B to the east, each with the guest's bed under the window, the spare bed beside it, the nightstand between them, a
 * chest of drawers and a washstand. Room B is room A turned about the house's middle. The windows look north over the sand to the sea.
 * <p>All positions are relative to the place's base, the floor under the entry door; north is negative z.
 */
public final class GuestSite {
    private GuestSite(){}
    private static final int F=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE;
    public static final int WEST=-12,EAST=12,NORTH=-32,BOTTOM=-5,TOP=8,SOUTH=0;
    /** An area of the house: its air from (x0,y0,z0) to (x1,y1,z1), standing on y0. */
    public record Area(int x0,int y0,int z0,int x1,int y1,int z1){
        public boolean contains(Vec3 r){return r.x>=x0&&r.x<x1+1&&r.z>=z0&&r.z<z1+1&&r.y>y0-1&&r.y<y1+1;}
    }
    public static final Area HALL=new Area(-3,0,-6,3,2,-1),CORRIDOR=new Area(-9,0,-9,9,2,-7);
    /** One guest room, by its number (0 is A, west; 1 is B, east). */
    public record Room(int n,Area area,BlockPos bed,BlockPos bedFoot,BlockPos spare,BlockPos spareFoot,BlockPos nightstand,BlockPos dresser,BlockPos washstand,
                       BlockPos sheet,BlockPos doorway,List<BlockPos> window){
        public boolean holds(BlockPos rel){return area.contains(Vec3.atBottomCenterOf(rel))||window.contains(rel);}
    }
    /** Room A as drawn; B is the same with x turned about the middle. */
    private static Room room(int n){
        int s=n==0?1:-1;
        return new Room(n,n==0?new Area(-9,0,-16,-2,2,-11):new Area(2,0,-16,9,2,-11),
            p(-7*s,-16),p(-7*s,-15),p(-3*s,-16),p(-3*s,-15),p(-5*s,-16),p(-8*s,-11),p(-2*s,-12),p(-2*s,-15),p(-5*s,-10),
            List.of(new BlockPos(-8*s,1,-17),new BlockPos(-7*s,1,-17),new BlockPos(-6*s,1,-17),new BlockPos(-8*s,2,-17),new BlockPos(-7*s,2,-17),new BlockPos(-6*s,2,-17)));
    }
    private static BlockPos p(int x,int z){return new BlockPos(x,0,z);}
    public static final List<Room> ROOMS=List.of(room(0),room(1));
    /** The beds' heads point to their feet, into the room from the north wall. */
    public static final Direction BED_FACING=Direction.SOUTH;

    /** The diary on the hall table (the first paper); the bill left on the other table by the door (the account). */
    public static final BlockPos SOURCE=new BlockPos(-3,0,-3),ENDING=new BlockPos(3,0,-3);
    /** Where Mrs. Penrose keeps, in the hall by the corridor. */
    public static final BlockPos LANDLADY=new BlockPos(2,0,-5);
    /** The side door at the corridor's east end, out onto the front: the way on. */
    public static final BlockPos ONWARD=new BlockPos(10,0,-8);
    /** Which part of the house a point (relative to the base) is in: a room's number, or -1. */
    public static int roomAt(Vec3 r){for(var room:ROOMS)if(room.area().contains(r))return room.n();return -1;}
    public static boolean inside(Vec3 r){return HALL.contains(r)||CORRIDOR.contains(r)||roomAt(r)>=0;}
    /** The room whose window, bed or anything else is at a cell, or null. */
    public static Room roomOf(BlockPos rel){for(var room:ROOMS)if(room.holds(rel))return room;return null;}

    // ------------------------------------------------------------------------------------------------ building
    static BlockState mat(String name){return OffSeasonRegistry.material(name).defaultBlockState();}
    static BlockState fit(OffSeasonBlock.Kind kind,Direction facing,int stage){return OffSeasonBlock.of(kind,facing,stage);}
    private static final BlockState AIR=Blocks.AIR.defaultBlockState(),WATER=Blocks.WATER.defaultBlockState(),
        SHORE=Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL,5),DAY=Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL,15);
    private static void set(ServerLevel l,BlockPos b,int x,int y,int z,BlockState s){BuildBlocks.set(l,b.offset(x,y,z),s,F);}
    static void set(ServerLevel l,BlockPos b,BlockPos at,BlockState s){BuildBlocks.set(l,b.offset(at),s,F);}
    private static void box(ServerLevel l,BlockPos b,int x0,int y0,int z0,int x1,int y1,int z1,BlockState s){NovelRooms.box(l,b,x0,y0,z0,x1,y1,z1,s);}
    private static void air(ServerLevel l,BlockPos b,Area a){box(l,b,a.x0(),a.y0(),a.z0(),a.x1(),a.y1(),a.z1(),AIR);}
    private static void floor(ServerLevel l,BlockPos b,Area a,BlockState s){box(l,b,a.x0(),-1,a.z0(),a.x1(),-1,a.z1(),s);}

    public static void build(ServerLevel l,BlockPos b){
        box(l,b,WEST,BOTTOM,NORTH,EAST,TOP,SOUTH,Blocks.BLACK_CONCRETE.defaultBlockState());
        // Outside to the north: the shingle and the sand under the windows, the surf, then the sea; the night over it, and the sea line.
        box(l,b,WEST+1,-4,NORTH+1,EAST-1,TOP-1,-18,AIR);
        box(l,b,WEST+1,BOTTOM,-24,EAST-1,-4,-18,mat("sand"));box(l,b,WEST+1,-4,-19,EAST-1,-4,-18,mat("shingle"));
        box(l,b,WEST+1,BOTTOM,NORTH+1,EAST-1,BOTTOM,-25,mat("sand"));
        box(l,b,WEST+1,-4,NORTH+1,EAST-1,-4,-26,WATER);box(l,b,WEST+1,-4,-25,EAST-1,-4,-25,mat("surf"));
        box(l,b,WEST,TOP,NORTH,EAST,TOP,-18,mat("night_sky"));
        for(int x:new int[]{WEST,EAST})box(l,b,x,-3,NORTH,x,TOP,-18,mat("night_sky"));
        box(l,b,WEST,0,NORTH,EAST,TOP,NORTH,mat("night_sky"));box(l,b,WEST,-1,NORTH,EAST,-1,NORTH,mat("horizon"));box(l,b,WEST,-4,NORTH,EAST,-2,NORTH,mat("far_sea"));
        // 0.4.839: the sea line goes on round either side; the stars had come down to the water there. The beach ends on either hand at a breakwater that runs out into the surf.
        for(int x:new int[]{WEST,EAST}){box(l,b,x,-1,NORTH,x,-1,-18,mat("horizon"));box(l,b,x,-4,NORTH,x,-2,-18,mat("far_sea"));}
        for(int x:new int[]{WEST+1,EAST-1}){box(l,b,x,-4,-28,x,-3,-18,Blocks.DARK_OAK_PLANKS.defaultBlockState());
            for(int z=-18;z>=-28;z-=2)box(l,b,x,-4,z,x,z<-24?-3:-2,z,Blocks.DARK_OAK_LOG.defaultBlockState());}
        // A little light along the water's edge, so the sea can be made out from the windows.
        for(int x=WEST+2;x<=EAST-2;x+=5)set(l,b,x,-3,-25,SHORE);
        // The house: the sea wall it stands on, its slates and the eaves over the windows; inside, the paper over a dado, the boards
        // and the ceiling, the hall's heavier paper and lino, and every room carved out of it. The front wall (z 0) is the house's own,
        // with the House's door in it.
        box(l,b,-10,BOTTOM,-17,10,-2,SOUTH,mat("sea_wall"));
        box(l,b,-10,4,-17,10,4,SOUTH,mat("slate"));box(l,b,-10,4,-18,10,4,-18,OffSeasonRegistry.SLATE_STAIRS.get().defaultBlockState().setValue(StairBlock.FACING,Direction.SOUTH));
        box(l,b,-10,-1,-17,10,3,SOUTH,mat("paper"));box(l,b,-10,0,-17,10,0,SOUTH,mat("dado"));box(l,b,-4,1,-6,4,2,SOUTH,mat("hall_paper"));
        box(l,b,-10,-1,-17,10,-1,SOUTH,mat("boards"));box(l,b,-10,3,-17,10,3,SOUTH,mat("ceiling"));
        air(l,b,HALL);air(l,b,CORRIDOR);floor(l,b,HALL,mat("lino"));box(l,b,CORRIDOR.x0(),-1,-8,CORRIDOR.x1(),-1,-8,mat("runner"));
        for(var room:ROOMS){
            air(l,b,room.area());
            var d=room.doorway();box(l,b,d.getX(),0,d.getZ(),d.getX(),1,d.getZ(),AIR);
            door(l,b,room,true);
            furnish(l,b,room,true,false,0);
            dress(l,b,room);
        }
        // 0.4.845: the hall's heavier paper ends inside the hall. A strip of it had stood at either side of its opening on the corridor.
        var papers=List.of(PartyWalls.room(HALL.x0(),0,HALL.z0(),HALL.x1(),HALL.y1(),HALL.z1(),mat("dado"),mat("hall_paper"),mat("hall_paper")),
            PartyWalls.room(CORRIDOR.x0(),0,CORRIDOR.z0(),CORRIDOR.x1(),CORRIDOR.y1(),CORRIDOR.z1(),mat("dado"),mat("paper"),mat("paper")));
        PartyWalls.paper(l,b,papers);
        // The hall: its two tables and the register by Mrs. Penrose, the linen press and a chair, the coat stand, the barometer and the
        // tide table by the door, a light hanging; the corridor's lights, its little table and the fire notice at its west end.
        set(l,b,SOURCE,fit(OffSeasonBlock.Kind.HALL_TABLE,Direction.EAST,1));
        set(l,b,ENDING,fit(OffSeasonBlock.Kind.HALL_TABLE,Direction.WEST,0));
        set(l,b,3,0,-5,fit(OffSeasonBlock.Kind.HALL_TABLE,Direction.WEST,3));
        // 0.4.836: three carpeted treads had stood here that went up into the corner of the ceiling.
        for(int y=0;y<=1;y++)set(l,b,-3,y,-6,fit(OffSeasonBlock.Kind.WARDROBE,Direction.EAST,y));set(l,b,-3,0,-5,fit(OffSeasonBlock.Kind.CHAIR,Direction.EAST,0));
        set(l,b,-2,0,-1,fit(OffSeasonBlock.Kind.COAT_STAND,Direction.NORTH,0));set(l,b,-2,1,-1,fit(OffSeasonBlock.Kind.COAT_STAND,Direction.NORTH,1));
        set(l,b,3,1,-1,fit(OffSeasonBlock.Kind.BAROMETER,Direction.NORTH,0));set(l,b,1,1,-1,fit(OffSeasonBlock.Kind.PICTURE,Direction.NORTH,3));
        var lamp=fit(OffSeasonBlock.Kind.PENDANT,Direction.NORTH,0);
        set(l,b,0,2,-3,lamp);set(l,b,-6,2,-8,lamp);set(l,b,6,2,-8,lamp);
        set(l,b,0,0,-9,fit(OffSeasonBlock.Kind.LAVENDER,Direction.SOUTH,0));set(l,b,-9,1,-8,fit(OffSeasonBlock.Kind.PICTURE,Direction.EAST,2));
    }
    /** The room's standing things: the wardrobe, the chair with the coat over it, the rug, the grate, the pictures, the mirror. */
    static void dress(ServerLevel l,BlockPos b,Room room){
        int s=room.n()==0?1:-1;var in=room.n()==0?Direction.EAST:Direction.WEST;
        set(l,b,-3*s,0,-11,fit(OffSeasonBlock.Kind.WARDROBE,Direction.NORTH,0));set(l,b,-3*s,1,-11,fit(OffSeasonBlock.Kind.WARDROBE,Direction.NORTH,1));
        set(l,b,-6*s,0,-12,fit(OffSeasonBlock.Kind.CHAIR,Direction.NORTH,1));
        for(int i=0;i<3;i++)set(l,b,(room.n()==0?-6:4)+i,0,-14,fit(OffSeasonBlock.Kind.RUG,Direction.NORTH,i));
        set(l,b,-9*s,0,-13,fit(OffSeasonBlock.Kind.GRATE,in,0));set(l,b,-9*s,1,-13,fit(OffSeasonBlock.Kind.GRATE,in,1));
        set(l,b,-3*s,2,-16,fit(OffSeasonBlock.Kind.PICTURE,Direction.SOUTH,0));set(l,b,-4*s,1,-11,fit(OffSeasonBlock.Kind.PICTURE,Direction.NORTH,1));
        set(l,b,room.washstand().above(),fit(OffSeasonBlock.Kind.MIRROR,room.n()==0?Direction.WEST:Direction.EAST,0));
    }
    /** A room as it is of an evening: the guest's bed made, the spare bed made or stripped, the glass full, empty or gone, the drawer. */
    public static void furnish(ServerLevel l,BlockPos b,Room room,boolean spareMade,boolean drawerOut,int glass){
        var s=BED_FACING;
        set(l,b,room.bed(),fit(OffSeasonBlock.Kind.BED,s,0));set(l,b,room.bedFoot(),fit(OffSeasonBlock.Kind.BED,s,1));
        spare(l,b,room,spareMade);
        set(l,b,room.nightstand(),fit(OffSeasonBlock.Kind.NIGHTSTAND,Direction.SOUTH,glass));
        set(l,b,room.dresser(),fit(OffSeasonBlock.Kind.DRESSER,Direction.NORTH,drawerOut?1:0));
        set(l,b,room.washstand(),fit(OffSeasonBlock.Kind.WASHSTAND,room.n()==0?Direction.WEST:Direction.EAST,0));
        sheet(l,b,room,false);sash(l,b,room,false);wet(l,b,room,false);
    }
    public static void spare(ServerLevel l,BlockPos b,Room room,boolean made){
        set(l,b,room.spare(),fit(OffSeasonBlock.Kind.BED,BED_FACING,made?0:2));set(l,b,room.spareFoot(),fit(OffSeasonBlock.Kind.BED,BED_FACING,made?1:3));
    }
    public static void glass(ServerLevel l,BlockPos b,Room room,int glass){set(l,b,room.nightstand(),fit(OffSeasonBlock.Kind.NIGHTSTAND,Direction.SOUTH,glass));}
    public static void drawer(ServerLevel l,BlockPos b,Room room,boolean out){set(l,b,room.dresser(),fit(OffSeasonBlock.Kind.DRESSER,Direction.NORTH,out?1:0));}
    public static void sheet(ServerLevel l,BlockPos b,Room room,boolean down){set(l,b,room.sheet(),down?fit(OffSeasonBlock.Kind.SHEET,Direction.SOUTH,0):AIR);}
    /** The room's window, three sashes wide: the middle one's lower sash pushed up once the whistle has gone out of it. */
    public static void sash(ServerLevel l,BlockPos b,Room room,boolean open){
        int mid=room.window().get(1).getX();for(var w:room.window())set(l,b,w,fit(OffSeasonBlock.Kind.WINDOW,Direction.SOUTH,(w.getY()==1?0:2)+(open&&w.getX()==mid?1:0)));
    }
    /** Wet sand on the boards in the morning, from under the window to the spare bed, after the whistle went into the sea. */
    public static final List<BlockPos> WET=List.of(p(-6,-16),p(-6,-15),p(-5,-15),p(-4,-15));
    public static void wet(ServerLevel l,BlockPos b,Room room,boolean on){
        int s=room.n()==0?1:-1;for(var c:WET)set(l,b,c.getX()*s,0,c.getZ(),on?fit(OffSeasonBlock.Kind.WET_SAND,Direction.NORTH,0):AIR);
    }
    /** The room's door, open or shut: its own numbered door hung in the doorway, opening into the room. */
    public static void door(ServerLevel l,BlockPos b,Room room,boolean open){
        var d=(room.n()==0?OffSeasonRegistry.DOOR_1:OffSeasonRegistry.DOOR_2).get().defaultBlockState().setValue(net.minecraft.world.level.block.DoorBlock.FACING,Direction.SOUTH).setValue(net.minecraft.world.level.block.DoorBlock.OPEN,open)
            .setValue(net.minecraft.world.level.block.DoorBlock.HINGE,room.n()==0?net.minecraft.world.level.block.state.properties.DoorHingeSide.LEFT:net.minecraft.world.level.block.state.properties.DoorHingeSide.RIGHT);
        set(l,b,room.doorway(),d.setValue(net.minecraft.world.level.block.DoorBlock.HALF,net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER));
        set(l,b,room.doorway().above(),d.setValue(net.minecraft.world.level.block.DoorBlock.HALF,net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER));
    }
    public static boolean open(ServerLevel l,BlockPos b,Room room){var s=l.getBlockState(b.offset(room.doorway()));return !(s.getBlock() instanceof net.minecraft.world.level.block.DoorBlock)||s.getValue(net.minecraft.world.level.block.DoorBlock.OPEN);}
    /** Morning outside a room's window after its reader's quiet night, or the night again. */
    public static void morning(ServerLevel l,BlockPos b,Room room,boolean on){for(var w:room.window())set(l,b,w.getX(),w.getY(),w.getZ()-1,on?DAY:AIR);}
    /** The House's door, which is the house's front door. */
    public static void frontDoor(ServerLevel l,BlockPos b){NovelRooms.door(l,b.offset(0,0,1),Direction.SOUTH,OffSeasonRegistry.FRONT_DOOR.get(),false);}
    public static void bill(ServerLevel l,BlockPos b,boolean left){set(l,b,ENDING,fit(OffSeasonBlock.Kind.HALL_TABLE,Direction.WEST,left?2:0));}
}

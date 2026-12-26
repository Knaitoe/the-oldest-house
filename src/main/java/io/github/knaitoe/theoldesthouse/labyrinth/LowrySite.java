package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import io.github.knaitoe.theoldesthouse.labyrinth.LowryBlock.Kind;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;

/**
 * 0.4.770, Until Evening (docs/UNTIL_EVENING_0_4_770.md): Lowry Transfer and the highway in front of it, built whole. The night coach
 * stands three times over: R, the coach on the road, whose rear door is the House's door; K, the same coach drawn up at the kiosk;
 * B, the same coach in the bay. The terminal is north of the bay, the kiosk west of the road.
 */
public final class LowrySite {
    private LowrySite(){}
    /** The place's extent, as LabyrinthPlace gives it. */
    public static final int WEST=-48,EAST=24,NORTH=-200,BOTTOM=-5,TOP=18,SOUTH=1;
    /** Where the three still coaches stand: each coach's origin is the middle of its rear wall's inside, at floor height. */
    public static final BlockPos R=BlockPos.ZERO,K=new BlockPos(-40,0,-40),B=new BlockPos(4,0,-133);
    /** The other coaches nosed in at the bay: shells, with nothing inside. */
    public static final BlockPos[] EXTERIORS={new BlockPos(-14,0,-133),new BlockPos(-5,0,-133),new BlockPos(13,0,-133)};
    /** The onward door: the service door in the office's west wall, facing east into it. */
    public static final BlockPos ONWARD=new BlockPos(-27,0,-175);
    /** The source: the passenger list on the office desk. The ending: the counter under the ticket window, on the waiting room side. */
    public static final BlockPos SOURCE=new BlockPos(-21,0,-178),ENDING=new BlockPos(15,0,-169);
    /** The kiosk's counter, in its west wall: the coffee, the register, the candy rack; the lit sign hung on the wall over the register. */
    public static final BlockPos KIOSK_COFFEE=new BlockPos(-33,-1,-55),KIOSK_REGISTER=new BlockPos(-33,-1,-54),KIOSK_CANDY=new BlockPos(-33,-1,-53),
        KIOSK_SIGN=new BlockPos(-34,1,-54);
    /** The four bay doors in the waiting room's platform wall, each by its lower-left cell seen from the room (three wide, two high), and
     * the one in front of B. */
    public static final List<BlockPos> BAY_DOORS=List.of(new BlockPos(-15,0,-155),new BlockPos(-6,0,-155),new BlockPos(3,0,-155),new BlockPos(12,0,-155));
    public static final BlockPos READERS_BAY_DOOR=BAY_DOORS.get(2);
    /** Just inside the readers' bay door, two steps into the waiting room. */
    public static final BlockPos INSIDE_BAY_DOOR=READERS_BAY_DOOR.offset(1,0,-2);
    /** The front door leaf that opens (its drifted twin is west of it), the cut's end, the staff door into the break room. */
    public static final BlockPos FRONT_LEAF=new BlockPos(0,0,-180),CUT_END=new BlockPos(-24,0,-196),STAFF_DOOR=new BlockPos(-16,0,-167);
    /** 0.4.795: the field of snow past the cut's end, open to the sky, which the reader walks in place (LowrySnow). */
    public static final BoundingBox WHITE=new BoundingBox(-47,0,-199,-25,4,-186);
    /** The board's day cell, the clock, the ticket window's shutter and its bell. */
    public static final BlockPos BOARD_DAY=new BlockPos(4,3,-179),CLOCK=new BlockPos(-6,4,-179),SHUTTER=new BlockPos(16,1,-169),BELL=new BlockPos(15,1,-170);
    /** The phones on the east wall, the working one first. */
    public static final List<BlockPos> PHONES=List.of(new BlockPos(15,1,-175),new BlockPos(15,1,-176));
    /** The snack machines, one by each wall, and the way each faces. */
    public static final List<BlockPos> MACHINES=List.of(new BlockPos(-1,0,-156),new BlockPos(15,0,-172),new BlockPos(-15,0,-174),new BlockPos(-8,0,-179));
    /** 0.4.774: the camp's box, from day 4: a carton under the north end of the Ashby camp's west row. */
    public static final BlockPos BOX=new BlockPos(-14,0,-172);
    /** 0.4.776: every ceiling light in the terminal: the waiting room's grid, the break room's and the office's, one in each washroom and
     * one in the ticket office (LowryFire puts them out). */
    public static final List<BlockPos> LIGHTS=lights();
    private static List<BlockPos> lights(){
        var out=new java.util.ArrayList<BlockPos>();
        for(int x=-12;x<=13;x+=5)for(int z=-158;z>=-178;z-=5)out.add(new BlockPos(x,4,z));
        out.add(new BlockPos(-21,3,-166));out.add(new BlockPos(-21,3,-175));
        for(int z:new int[]{-157,-162})out.add(new BlockPos(20,3,z-1));
        out.add(new BlockPos(20,3,-170));
        return List.copyOf(out);
    }
    /** 0.4.775: each camp's box, in LowryPeople.Camp's order (Ashby's is BOX, at the north end of its row; the others at the ends of
     * theirs), and which way each faces. */
    public static final List<BlockPos> BOXES=List.of(BOX,new BlockPos(13,0,-168),new BlockPos(2,0,-176),new BlockPos(-3,0,-161));
    /** 0.4.775: the end chair, the south end of the Ashby west row, where a reader keeps the watch. */
    public static final BlockPos END_CHAIR=new BlockPos(-14,0,-163);
    public static final List<Direction> BOX_FACING=List.of(Direction.EAST,Direction.WEST,Direction.SOUTH,Direction.NORTH);
    public static final List<Direction> MACHINE_FACING=List.of(Direction.NORTH,Direction.WEST,Direction.EAST,Direction.SOUTH);
    /** The waiting room's inside, and the bay: the lanes between the coaches and the platform, as far as the banks. */
    public static final AABB WAITING_ROOM=new AABB(-15,0,-179,16,5,-155),BAY=new AABB(-18,-1,-154,18,3,-131);
    /** The rooms off the waiting room, and the kiosk lot inside its banks. */
    public static final BoundingBox BREAK_ROOM=new BoundingBox(-26,0,-170,-17,3,-162),OFFICE=new BoundingBox(-26,0,-179,-17,3,-172),
        TICKET_OFFICE=new BoundingBox(17,0,-172,23,3,-167),KIOSK_LOT=new BoundingBox(-46,-1,-61,-29,1,-31);
    /** 0.4.777: day 19's fittings in the break room (LowryLast): the grill and the stockpot on the counter by the kettle, the coat pile in
     * the corner by the lockers, and the couch's west end. */
    public static final BlockPos GRILL=new BlockPos(-19,0,-170),STOCKPOT=new BlockPos(-20,0,-170),COAT_PILE=new BlockPos(-26,0,-169),
        COUCH=new BlockPos(-20,0,-162);
    /** 0.4.794: day 19's table in the break room, two counters long, the west one of them (LowryLast). */
    public static final BlockPos TABLE=new BlockPos(-22,0,-166);
    /** 0.4.772: the two washrooms off the waiting room's east wall (as rooms() builds them). */
    public static final List<BoundingBox> WASHROOMS=List.of(new BoundingBox(17,0,-160,23,3,-157),new BoundingBox(17,0,-165,23,3,-162));
    /** 0.4.789: the north washroom's door, the back room where the camp lays its dead (LowryScenes). */
    public static final BlockPos BACK_ROOM_DOOR=new BlockPos(16,0,-163);
    /** 0.4.789: the back room's door (the north washroom's), open or shut (LowryScenes). */
    public static boolean washroomOpen(ServerLevel l,BlockPos b){var s=l.getBlockState(b.offset(BACK_ROOM_DOOR));return s.getBlock() instanceof net.minecraft.world.level.block.DoorBlock&&s.getValue(net.minecraft.world.level.block.DoorBlock.OPEN);}
    static void washroomDoor(ServerLevel l,BlockPos b,boolean open){
        var at=b.offset(BACK_ROOM_DOOR);var s=l.getBlockState(at);
        if(s.getBlock() instanceof net.minecraft.world.level.block.DoorBlock d&&s.getValue(net.minecraft.world.level.block.DoorBlock.OPEN)!=open)d.setOpen(null,l,s,at,open);
    }
    /** Whether a spot (from the base) is in the building, where the loudspeaker is heard: the waiting room or a room off it. */
    public static boolean building(net.minecraft.world.phys.Vec3 at){
        if(WAITING_ROOM.contains(at))return true;
        var cell=BlockPos.containing(at);
        if(BREAK_ROOM.isInside(cell)||OFFICE.isInside(cell)||TICKET_OFFICE.isInside(cell))return true;
        for(var w:WASHROOMS)if(w.isInside(cell))return true;
        return false;
    }
    /** The middle of LOWRY TRANSFER's bottom row, standing on the canopy. */
    public static final BlockPos SIGN=new BlockPos(0,6,-152);

    private static final int F=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE;
    private static void set(ServerLevel l,BlockPos b,BlockPos at,BlockState s){BuildBlocks.set(l,b.offset(at),s,F);}
    private static void set(ServerLevel l,BlockPos b,int x,int y,int z,BlockState s){BuildBlocks.set(l,b.offset(x,y,z),s,F);}
    private static void fill(ServerLevel l,BlockPos b,int x0,int y0,int z0,int x1,int y1,int z1,Block block){NovelRooms.box(l,b,x0,y0,z0,x1,y1,z1,block.defaultBlockState());}
    private static void fill(ServerLevel l,BlockPos b,BoundingBox r,Block block){fill(l,b,r.minX(),r.minY(),r.minZ(),r.maxX(),r.maxY(),r.maxZ(),block);}
    private static BlockState fit(Kind k,Direction d){return LowryBlock.of(k,d,0);}

    /** Rolls the four bay doors down, each doorway shut from the floor up, with a long rattle at each; or up into their housings, as built. */
    static void bayDoors(ServerLevel l,BlockPos b,boolean down,boolean sound){
        for(var d:BAY_DOORS){
            for(int x=0;x<3;x++){set(l,b,d.offset(x,0,0),down?LowryBlock.of(Kind.BAY_DOOR,Direction.NORTH,1):Blocks.AIR.defaultBlockState());set(l,b,d.offset(x,1,0),LowryBlock.of(Kind.BAY_DOOR,Direction.NORTH,down?1:0));}
            if(sound)l.playSound(null,b.offset(d).offset(1,1,0),LowryRegistry.BAY_DOOR.get(),net.minecraft.sounds.SoundSource.BLOCKS,1.5F,1F);
        }
    }

    /** The two front leaves, open or shut, with the sound of the door if asked; nothing is set if they are already so. */
    static void frontLeaves(ServerLevel l,BlockPos b,boolean open,boolean sound){
        if(LowryBlock.stage(l.getBlockState(b.offset(FRONT_LEAF)))==(open?1:0))return;
        for(var leaf:new BlockPos[]{FRONT_LEAF.west(),FRONT_LEAF}){set(l,b,leaf,LowryBlock.of(Kind.FRONT_LEAF,Direction.SOUTH,open?1:0));set(l,b,leaf.above(),LowryBlock.of(Kind.FRONT_LEAF_TOP,Direction.SOUTH,open?1:0));}
        if(sound)l.playSound(null,b.offset(FRONT_LEAF),open?net.minecraft.sounds.SoundEvents.IRON_DOOR_OPEN:net.minecraft.sounds.SoundEvents.IRON_DOOR_CLOSE,net.minecraft.sounds.SoundSource.BLOCKS,1F,1F);
    }

    /** A room off the waiting room: its inside cleared, a floor under it and a ceiling over it. */
    private static void room(ServerLevel l,BlockPos b,BoundingBox r,Block floor){
        fill(l,b,r,Blocks.AIR);
        fill(l,b,r.minX(),r.minY()-1,r.minZ(),r.maxX(),r.minY()-1,r.maxZ(),floor);
        fill(l,b,r.minX(),r.maxY()+1,r.minZ(),r.maxX(),r.maxY()+1,r.maxZ(),Blocks.WHITE_TERRACOTTA);
    }

    public static void build(ServerLevel l,BlockPos b){
        // The ground: packed snow, walked on at y -1, and north of the bay drifted to the eaves.
        fill(l,b,WEST,-1,NORTH,EAST,TOP,SOUTH,Blocks.AIR);
        fill(l,b,WEST,BOTTOM,NORTH,EAST,-2,SOUTH,Blocks.SNOW_BLOCK);
        fill(l,b,WEST,-1,NORTH,EAST,4,-155,Blocks.SNOW_BLOCK);
        terminal(l,b);
        rooms(l,b);
        for(var at:LIGHTS)set(l,b,at,fit(Kind.CEILING_LIGHT,Direction.NORTH));
        bay(l,b);
        // The cut through the drift from the front door: north, then west, one wide, to the drift where it stops.
        fill(l,b,0,0,-196,0,4,-181,Blocks.AIR);
        fill(l,b,CUT_END.getX(),0,-196,-1,4,-196,Blocks.AIR);
        // 0.4.795: and past its end, the field of snow (LowrySnow).
        fill(l,b,WHITE.minX(),WHITE.minY(),WHITE.minZ(),WHITE.maxX(),WHITE.maxY(),WHITE.maxZ(),Blocks.AIR);
        kiosk(l,b);
        for(var c:new BlockPos[]{R,K,B})LowryCoach.build(l,b.offset(c),LowryCoach.Variant.INTERIOR);
        // 0.4.837: the road's snow goes on behind the coach one comes in by, and the coach has a back of its own there (OwnEntrance).
        fill(l,b,WEST,-3,SOUTH+1,EAST,-2,SOUTH+16,Blocks.SNOW_BLOCK);LowryCoach.back(l,b.offset(R));
        // 0.4.777: R's dash has a clock (LowryOut).
        LowryCoach.dashClock(l,b.offset(R));
        for(var c:EXTERIORS)LowryCoach.build(l,b.offset(c),LowryCoach.Variant.EXTERIOR);
    }

    /** The final review of part 6: the field of snow past the cut's end carved in a copy built before 0.4.795, whose drift is still solid
     * there. Solid snow holds nobody, so it is carved only where nobody can be. */
    public static void field(ServerLevel l,BlockPos b){
        var w=WHITE;boolean solid=false;
        for(var at:new BlockPos[]{new BlockPos(w.minX(),w.minY(),w.minZ()),new BlockPos(w.maxX(),w.maxY(),w.maxZ()),new BlockPos((w.minX()+w.maxX())/2,1,(w.minZ()+w.maxZ())/2)}){
            if(!l.getBlockState(b.offset(at)).isAir())solid=true;
        }
        if(solid)fill(l,b,w,Blocks.AIR);
    }

    /** The waiting room: brick walls, the bay doors, the front leaves, the high windows, the board and clock, the machines, the phones,
     * the ticket window and the four camps of bolted chairs (the lights go up once the rooms are built: LIGHTS). */
    private static void terminal(ServerLevel l,BlockPos b){
        fill(l,b,-16,-1,-180,16,4,-155,Blocks.BRICKS);
        fill(l,b,-15,-1,-179,15,-1,-156,Blocks.SMOOTH_STONE);
        fill(l,b,-15,0,-179,15,4,-156,Blocks.AIR);
        fill(l,b,-16,5,-180,16,5,-155,Blocks.WHITE_TERRACOTTA);
        for(var d:BAY_DOORS)for(int x=0;x<3;x++){set(l,b,d.offset(x,0,0),Blocks.AIR.defaultBlockState());set(l,b,d.offset(x,1,0),fit(Kind.BAY_DOOR,Direction.NORTH));}
        for(var leaf:new BlockPos[]{FRONT_LEAF.west(),FRONT_LEAF}){set(l,b,leaf,fit(Kind.FRONT_LEAF,Direction.SOUTH));set(l,b,leaf.above(),fit(Kind.FRONT_LEAF_TOP,Direction.SOUTH));}
        for(var d:BAY_DOORS)LabyrinthBuilder.sill(l,b.offset(d),b.offset(d.east(2)),Direction.NORTH);
        LabyrinthBuilder.sill(l,b.offset(FRONT_LEAF.west()),b.offset(FRONT_LEAF),Direction.SOUTH);
        for(int y=2;y<=3;y++){
            set(l,b,-16,y,-158,fit(Kind.DRIFTED_GLASS,Direction.EAST));
            set(l,b,16,y,-177,fit(Kind.DRIFTED_GLASS,Direction.WEST));
            for(int x:new int[]{-14,-10,-6,6,10,14})set(l,b,x,y,-180,fit(Kind.DRIFTED_GLASS,Direction.SOUTH));
        }
        for(int x=-4;x<=4;x++)for(int y=3;y<=4;y++){var at=new BlockPos(x,y,-179);set(l,b,at,fit(at.equals(BOARD_DAY)?Kind.BOARD_DAY_A:Kind.BOARD,Direction.SOUTH));}
        set(l,b,CLOCK,fit(Kind.CLOCK,Direction.SOUTH));
        for(int i=0;i<MACHINES.size();i++){var m=MACHINES.get(i);set(l,b,m,fit(Kind.MACHINE,MACHINE_FACING.get(i)));set(l,b,m.above(),fit(Kind.MACHINE_TOP,MACHINE_FACING.get(i)));}
        for(int i=0;i<PHONES.size();i++)set(l,b,PHONES.get(i),LowryBlock.of(Kind.PHONE,Direction.WEST,i));
        set(l,b,SHUTTER,fit(Kind.SHUTTER,Direction.WEST));
        set(l,b,ENDING,fit(Kind.KIOSK_COUNTER,Direction.WEST));set(l,b,BELL.below(),fit(Kind.KIOSK_COUNTER,Direction.WEST));
        set(l,b,BELL,fit(Kind.BELL,Direction.WEST));
        // Four camps of chairs, each by its own wall, clear of the band inside the bay doors and of the aisle up the middle to the front.
        for(int z=-171;z<=-163;z++)for(int x:new int[]{-14,-12})set(l,b,x,0,z,fit(Kind.CHAIR_ROW,Direction.EAST));
        for(int z=-167;z<=-162;z++)for(int x:new int[]{11,13})set(l,b,x,0,z,fit(Kind.CHAIR_ROW,Direction.WEST));
        for(int x=3;x<=10;x++)for(int z:new int[]{-174,-176})set(l,b,x,0,z,fit(Kind.CHAIR_ROW,Direction.SOUTH));
        for(int x=-10;x<=-4;x++)for(int z:new int[]{-161,-163})set(l,b,x,0,z,fit(Kind.CHAIR_ROW,Direction.NORTH));
    }

    /** The rooms off the waiting room: the break room and the office west of it, behind the staff door; the washrooms and the ticket
     * office east of it. */
    private static void rooms(ServerLevel l,BlockPos b){
        fill(l,b,-27,-1,-180,-17,4,-161,Blocks.BRICKS);
        room(l,b,BREAK_ROOM,Blocks.SMOOTH_STONE);room(l,b,OFFICE,Blocks.SMOOTH_STONE);
        NovelRooms.door(l,b.offset(STAFF_DOOR),Direction.EAST,Blocks.IRON_DOOR,false);LabyrinthBuilder.sill(l,b.offset(STAFF_DOOR),Direction.EAST);
        NovelRooms.door(l,b.offset(-22,0,-171),Direction.SOUTH,Blocks.OAK_DOOR,false);LabyrinthBuilder.sill(l,b.offset(-22,0,-171),Direction.SOUTH);
        for(int z=-168;z<=-166;z++)for(int y=0;y<=1;y++)set(l,b,-26,y,z,fit(Kind.LOCKERS,Direction.EAST));
        for(int x=-20;x<=-19;x++)set(l,b,x,0,-162,fit(Kind.COUCH,Direction.NORTH));
        for(int x=-25;x<=-24;x++)set(l,b,x,0,-170,fit(Kind.PAPERBACKS,Direction.SOUTH));
        set(l,b,-18,0,-170,fit(Kind.KETTLE,Direction.SOUTH));
        set(l,b,-26,1,-177,fit(Kind.ROUTE_MAP,Direction.EAST));
        set(l,b,SOURCE,fit(Kind.PAPERS,Direction.SOUTH));set(l,b,SOURCE.east(),fit(Kind.MIC,Direction.SOUTH));
        fill(l,b,17,-1,-173,24,4,-156,Blocks.BRICKS);
        for(int z:new int[]{-157,-162}){
            room(l,b,new BoundingBox(17,0,z-3,23,3,z),Blocks.WHITE_CONCRETE);
            NovelRooms.door(l,b.offset(16,0,z-1),Direction.WEST,Blocks.BIRCH_DOOR,false);LabyrinthBuilder.sill(l,b.offset(16,0,z-1),Direction.WEST);
            set(l,b,23,0,z-1,Blocks.CAULDRON.defaultBlockState());
        }
        room(l,b,TICKET_OFFICE,Blocks.SMOOTH_STONE);
    }

    /** The platform under its canopy, LOWRY TRANSFER standing on it, and the banks that close the bay. */
    private static void bay(ServerLevel l,BlockPos b){
        fill(l,b,-18,-1,-154,17,-1,-151,Blocks.SMOOTH_STONE);
        fill(l,b,-18,-1,-150,17,-1,-150,Blocks.YELLOW_CONCRETE);
        for(int x=-18;x<=17;x++)for(int z=-154;z<=-150;z++)set(l,b,x,5,z,fit(Kind.CANOPY,Direction.NORTH));
        for(int x=-18;x<=17;x+=9)fill(l,b,x,0,-150,x,5,-150,Blocks.POLISHED_BLACKSTONE_WALL);
        BoardSigns.centred(l,b.offset(SIGN),BoardSigns.Sign.LOWRY,Direction.SOUTH);
        fill(l,b,-19,-1,-154,-19,1,-131,Blocks.SNOW_BLOCK);
        fill(l,b,18,-1,-154,18,1,-131,Blocks.SNOW_BLOCK);
        fill(l,b,-19,-1,-131,18,1,-131,Blocks.SNOW_BLOCK);
    }

    /** The kiosk: a hut whose west wall is the counter, a pane over it, the lit sign on the wall above, and banks round the lot. */
    private static void kiosk(ServerLevel l,BlockPos b){
        var lot=KIOSK_LOT;
        fill(l,b,lot.minX()-1,-1,lot.minZ()-1,lot.maxX()+1,0,lot.minZ()-1,Blocks.SNOW_BLOCK);
        fill(l,b,lot.minX()-1,-1,lot.maxZ()+1,lot.maxX()+1,0,lot.maxZ()+1,Blocks.SNOW_BLOCK);
        fill(l,b,lot.minX()-1,-1,lot.minZ()-1,lot.minX()-1,0,lot.maxZ()+1,Blocks.SNOW_BLOCK);
        fill(l,b,lot.maxX()+1,-1,lot.minZ()-1,lot.maxX()+1,0,lot.maxZ()+1,Blocks.SNOW_BLOCK);
        fill(l,b,-33,-2,-57,-29,1,-51,Blocks.SPRUCE_PLANKS);
        fill(l,b,-32,-1,-56,-30,1,-52,Blocks.AIR);
        fill(l,b,-33,2,-57,-29,2,-51,Blocks.DARK_OAK_PLANKS);
        set(l,b,KIOSK_COFFEE,fit(Kind.KIOSK_COFFEE,Direction.WEST));
        set(l,b,KIOSK_REGISTER,fit(Kind.KIOSK_REGISTER,Direction.WEST));
        set(l,b,KIOSK_CANDY,fit(Kind.KIOSK_CANDY,Direction.WEST));
        var pane=Blocks.GLASS_PANE.defaultBlockState().setValue(IronBarsBlock.NORTH,true).setValue(IronBarsBlock.SOUTH,true);
        for(int z=KIOSK_COFFEE.getZ();z<=KIOSK_CANDY.getZ();z++)set(l,b,-33,0,z,pane);
        set(l,b,KIOSK_SIGN,fit(Kind.KIOSK_SIGN,Direction.WEST));
        set(l,b,-31,1,-54,fit(Kind.CEILING_LIGHT,Direction.NORTH));
    }
}

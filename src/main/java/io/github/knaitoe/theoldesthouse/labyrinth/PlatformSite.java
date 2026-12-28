package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * 0.4.808, The Other Platform (OtherPlatform, docs/OTHER_PLATFORM_0_4_808.md): an underground station of two platforms with the line
 * between them, in a tiled tunnel. The tracks run east and west. The near platform (south) is where the House's door comes in; the far
 * platform (north) is shorter, under a broken light, with the exit stairs behind a gate. Beyond the far platform's ends, between where a
 * train stands and the tunnel wall, there is only the track bed in the dark. The track bed is two blocks below the platforms: a reader
 * cannot climb onto either platform from it, except up the ladders at the near platform's two ends.
 * <p>
 * The train is five carriages of blocks, laid when it comes in and taken up when the station is put back. Each carriage has a door on the
 * near side, two on the far side and an end door through to the next; the doors slide, opened and shut by the station only.
 */
public final class PlatformSite {
    private PlatformSite(){}
    private static final int F=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE;
    public static final int WEST=-24,EAST=24,NORTH=-26,BOTTOM=-4,TOP=9,SOUTH=0;
    /** The platforms' surface (standing height 0), the track bed's (standing height -2), the tunnel's ceiling. */
    public static final int TRACK=-2,CEILING=5;
    /** The near platform: x -22 to 22, z -5 to -1. The far platform: x -9 to 9, z -15 to -11. */
    public static final int NEAR_Z0=-5,NEAR_Z1=-1,NEAR_X=22,FAR_Z0=-15,FAR_Z1=-11,FAR_X=9;
    /** The train: near wall z -6, its aisle z -7 to -9, far wall z -10; floor at -1, roof at 3; x -20 to 20 with caps at either end. */
    public static final int TRAIN_NEAR=-6,TRAIN_FAR=-10,AISLE=-8,TRAIN_X=20,CARS=5,CAR=8;
    /** The strip of track bed beyond the far platform's ends, between the train and the tunnel wall. */
    public static final int STRIP_Z0=-12,STRIP_Z1=-11;

    /** The notice on the near platform (the paper); the notice by the exit gate (the account); the one on the near side for a reader who
     * came down to the far platform and crossed the other way. Each hangs flush on its platform's back wall, since 0.4.839 at the height of the eye ({@link #raise}). */
    public static final BlockPos SOURCE=new BlockPos(2,1,-1),ENDING=new BlockPos(3,1,-15),NEAR_ENDING=new BlockPos(-3,1,-1);
    /** The timetable on the far platform's back wall, its bench, and the broken light over them. */
    public static final BlockPos TIMETABLE=new BlockPos(-4,1,-15),BENCH=new BlockPos(-6,0,-15),BROKEN_LIGHT=new BlockPos(-3,CEILING-1,-13);
    /** The exit stairs: their gate in the far platform's back wall, their foot, and the onward door at the top. */
    public static final BlockPos GATE=new BlockPos(0,0,-16),EXIT_FOOT=new BlockPos(0,0,-15),ONWARD=new BlockPos(0,6,-25);
    /** The steps of the barred stair, climbing north from the far platform's back wall. */
    public static final int BARRED_STEPS=6;
    /** Where a second reader is brought down onto the far platform, under the broken light, by the other stair. */
    public static final BlockPos FAR_ARRIVAL=new BlockPos(-7,0,-14);
    /** The ladders up from the track bed at the near platform's ends. */
    public static final List<BlockPos> LADDERS=List.of(new BlockPos(-22,TRACK,-6),new BlockPos(22,TRACK,-6));

    /** Carriage {@code i}'s first and last x. */
    public static int x0(int car){return -19+CAR*car;}
    public static int x1(int car){return x0(car)+6;}
    /** Which carriage an x is in, or -1 between them or beyond the train. */
    public static int car(double x){for(int i=0;i<CARS;i++)if(x>=x0(i)&&x<x1(i)+1)return i;return -1;}
    /** The near door of each carriage. */
    public static BlockPos nearDoor(int car){return new BlockPos(x0(car)+3,0,TRAIN_NEAR);}
    /** The far doors: west ({@code side} 0) and east (1). */
    public static BlockPos farDoor(int car,int side){return new BlockPos(x0(car)+(side==0?1:5),0,TRAIN_FAR);}
    /** The end door between carriage {@code i} and {@code i+1}. */
    public static BlockPos endDoor(int gap){return new BlockPos(x1(gap)+1,0,AISLE);}
    /** Whether a far door opens onto the far platform (else onto the track, in the dark). */
    public static boolean ontoPlatform(BlockPos farDoor){return Math.abs(farDoor.getX())<=FAR_X;}
    /** Every door of the train, in a fixed order: the near doors, then the far doors west and east by carriage, then the end doors. */
    public static List<BlockPos> doors(){
        var out=new ArrayList<BlockPos>();for(int i=0;i<CARS;i++)out.add(nearDoor(i));
        for(int i=0;i<CARS;i++){out.add(farDoor(i,0));out.add(farDoor(i,1));}
        for(int i=0;i<CARS-1;i++)out.add(endDoor(i));return out;
    }
    /** The two lamps in each carriage's roof. */
    public static List<BlockPos> lamps(int car){return List.of(new BlockPos(x0(car)+1,3,AISLE),new BlockPos(x0(car)+5,3,AISLE));}

    // ------------------------------------------------------------------------------------------------ where a reader is
    public static final int NEAR=0,ON_TRAIN=1,FAR=2,ON_TRACK=3,ELSEWHERE=4;
    /** Which part of the station a point (relative to the base) is in. */
    public static int side(Vec3 r){
        if(r.y<-1.2&&r.y>-3)return ON_TRACK;
        if(r.y<-1.2||r.y>4)return ELSEWHERE;
        if(r.z>NEAR_Z0-.01&&r.z<NEAR_Z1+1&&Math.abs(r.x)<=NEAR_X+1)return NEAR;
        if(r.z<TRAIN_NEAR+1&&r.z>TRAIN_FAR&&Math.abs(r.x)<=TRAIN_X+1)return ON_TRAIN;
        if(r.z<FAR_Z1+1&&r.z>FAR_Z0-1.01&&Math.abs(r.x)<=FAR_X+1)return FAR;
        return ELSEWHERE;
    }

    // ------------------------------------------------------------------------------------------------ building
    private static final BlockState AIR=Blocks.AIR.defaultBlockState();
    /** The station's own materials (PlatformRegistry, drawn by tools/draw_other_platform.py), each varied by position. */
    public static BlockState mat(String name){return PlatformRegistry.material(name).defaultBlockState();}
    static BlockState fit(PlatformBlock.Kind kind,Direction facing){return PlatformBlock.of(kind,facing,0);}
    static BlockState fit(PlatformBlock.Kind kind,Direction facing,int stage){return PlatformBlock.of(kind,facing,stage);}
    private static BlockState tread(){return PlatformRegistry.STAIR_TREAD.get().defaultBlockState().setValue(StairBlock.FACING,Direction.NORTH);}
    private static void set(ServerLevel l,BlockPos b,int x,int y,int z,BlockState s){BuildBlocks.set(l,b.offset(x,y,z),s,F);}
    private static void set(ServerLevel l,BlockPos b,BlockPos at,BlockState s){BuildBlocks.set(l,b.offset(at),s,F);}
    private static void box(ServerLevel l,BlockPos b,int x0,int y0,int z0,int x1,int y1,int z1,BlockState s){NovelRooms.box(l,b,x0,y0,z0,x1,y1,z1,s);}

    /** The station with no train in it. */
    public static void build(ServerLevel l,BlockPos b){
        var tile=mat("wall_tile");var band=mat("band_tile");var floor=mat("floor");var edge=mat("edge");var ceiling=mat("ceiling");var concrete=mat("stair_concrete");
        box(l,b,WEST,BOTTOM,NORTH,EAST,TOP,SOUTH,mat("tunnel_wall"));
        // The tunnel: the ceiling over everything, the track bed the length of it with its sleepers under the rails.
        box(l,b,-23,TRACK,-12,23,CEILING-1,-6,AIR);box(l,b,-23,TRACK-1,-12,23,TRACK-1,-6,mat("ballast"));box(l,b,-23,TRACK-1,-9,23,TRACK-1,-7,mat("ballast_ties"));
        box(l,b,-23,CEILING,-16,23,CEILING,-1,ceiling);box(l,b,-22,CEILING,-3,22,CEILING,-3,mat("ceiling_conduit"));box(l,b,-FAR_X,CEILING,-13,FAR_X,CEILING,-13,mat("ceiling_conduit"));
        for(int x=-23;x<=23;x++){set(l,b,x,TRACK,-7,fit(PlatformBlock.Kind.RAIL,Direction.NORTH));set(l,b,x,TRACK,-9,fit(PlatformBlock.Kind.RAIL,Direction.NORTH,1));}
        // The tunnel's mouths at either end, the dark beyond them; the cable run along its far wall.
        for(int s:new int[]{-1,1}){box(l,b,s*23,TRACK,-12,s*23,CEILING-1,-6,mat("tunnel_portal"));box(l,b,s*23,TRACK,TRAIN_FAR,s*23,3,TRAIN_NEAR,AIR);
            // 0.4.839: as wide and as high as the train that comes out of them; they had been three blocks by three.
            box(l,b,s*24,TRACK,TRAIN_FAR,s*24,3,TRAIN_NEAR,mat("tunnel_mouth"));set(l,b,s*23,TRACK,-7,fit(PlatformBlock.Kind.RAIL,Direction.NORTH));set(l,b,s*23,TRACK,-9,fit(PlatformBlock.Kind.RAIL,Direction.NORTH,1));
            box(l,b,s>0?FAR_X+2:-22,2,-13,s>0?22:-FAR_X-2,2,-13,mat("tunnel_cables"));}
        // The near platform, tiled walls behind it with a band, the safety edge.
        box(l,b,-NEAR_X,0,NEAR_Z0,NEAR_X,CEILING-1,NEAR_Z1,AIR);box(l,b,-NEAR_X,-1,NEAR_Z0,NEAR_X,-1,NEAR_Z1,floor);box(l,b,-NEAR_X,TRACK,NEAR_Z0,NEAR_X,-2,NEAR_Z0,tile);
        box(l,b,-NEAR_X,-1,NEAR_Z0,NEAR_X,-1,NEAR_Z0,edge);
        box(l,b,-NEAR_X-1,0,0,NEAR_X+1,CEILING-1,0,tile);box(l,b,-NEAR_X-1,2,0,NEAR_X+1,2,0,band);
        for(int s:new int[]{-1,1})box(l,b,s*(NEAR_X+1),0,NEAR_Z0,s*(NEAR_X+1),CEILING-1,0,tile);
        // The far platform, shorter, its own walls; past its ends the strip of track bed by the tunnel wall.
        box(l,b,-FAR_X,0,FAR_Z0,FAR_X,CEILING-1,FAR_Z1,AIR);box(l,b,-FAR_X,-1,FAR_Z0,FAR_X,-1,FAR_Z1,floor);box(l,b,-FAR_X,TRACK,FAR_Z0,FAR_X,-2,FAR_Z1,tile);
        box(l,b,-FAR_X,-1,FAR_Z1,FAR_X,-1,FAR_Z1,edge);
        box(l,b,-FAR_X-1,0,FAR_Z0-1,FAR_X+1,CEILING-1,FAR_Z0-1,tile);box(l,b,-FAR_X-1,2,FAR_Z0-1,FAR_X+1,2,FAR_Z0-1,band);
        for(int s:new int[]{-1,1})box(l,b,s*(FAR_X+1),TRACK,FAR_Z0-1,s*(FAR_X+1),CEILING-1,FAR_Z1,tile);
        // The platforms' tubes: the near row lit its length, the far one lit but for the broken light.
        for(int x=-20;x<=20;x+=5)set(l,b,x,CEILING-1,-3,fit(PlatformBlock.Kind.TUBE_LIGHT,Direction.NORTH));
        for(int x:new int[]{-7,2,7})set(l,b,x,CEILING-1,-13,fit(PlatformBlock.Kind.TUBE_LIGHT,Direction.SOUTH));
        brokenLight(l,b,false);
        // The ladders up from the track bed at the near platform's ends.
        for(var at:LADDERS){set(l,b,at.offset(0,0,1),tile);for(int y=0;y<=1;y++)set(l,b,at.offset(0,y,0),fit(PlatformBlock.Kind.LADDER,Direction.NORTH));}
        // The exit stairs behind their gate, tiled, up to the onward door; the other stair, barred, that a second reader comes down.
        box(l,b,-2,0,-25,3,CEILING+3,-17,tile);box(l,b,-2,CEILING+4,-25,3,CEILING+4,-16,ceiling);
        box(l,b,0,0,-22,1,CEILING+3,-16,AIR);
        for(int n=0;n<6;n++)for(int x=0;x<=1;x++){set(l,b,x,n,-17-n,tread());box(l,b,x,-1,-17-n,x,n-1,-17-n,concrete);}
        box(l,b,0,5,-23,1,5,-22,concrete);box(l,b,-1,6,-24,2,CEILING+3,-22,AIR);box(l,b,-1,5,-24,2,5,-22,concrete);
        // 0.4.836: the sixth tread again, which the landing's concrete had covered: the last step had been a whole block high.
        for(int x=0;x<=1;x++)set(l,b,x,5,-22,tread());
        set(l,b,0,CEILING+3,-22,fit(PlatformBlock.Kind.TUBE_LIGHT,Direction.NORTH));
        gate(l,b,false);
        // It climbs on out of sight behind its chained grille, as far up as the exit stairs.
        box(l,b,-9,0,-23,-6,CEILING+3,-17,tile);box(l,b,-8,-1,-23,-7,CEILING+3,-17,concrete);box(l,b,-9,CEILING+4,-23,-6,CEILING+4,-16,ceiling);
        box(l,b,-8,0,-16,-7,3,-16,AIR);LabyrinthBuilder.sill(l,b.offset(-8,0,-16),b.offset(-7,0,-16),Direction.SOUTH);
        for(int n=0;n<BARRED_STEPS;n++){box(l,b,-8,n,-17-n,-7,n+3,-17-n,AIR);for(int x=-8;x<=-7;x++)set(l,b,x,n,-17-n,tread());}
        for(int x=-8;x<=-7;x++)for(int y=2;y<=4;y++)set(l,b,x,y,-18,fit(PlatformBlock.Kind.GRILLE,Direction.SOUTH,y==2?2:0));
        // The notices and the timetable flush on the back walls, the name plates on the bands, the benches.
        boards(l,b);
        for(int i=0;i<3;i++){set(l,b,1-i,2,NEAR_Z1,fit(PlatformBlock.Kind.NAME_SIGN,Direction.NORTH,i));set(l,b,5+i,2,FAR_Z0,fit(PlatformBlock.Kind.NAME_SIGN,Direction.SOUTH,i));}
        for(int x=0;x<=1;x++)set(l,b,BENCH.offset(x,0,0),fit(PlatformBlock.Kind.BENCH,Direction.SOUTH));
        for(int x=-12;x<=12;x+=8)set(l,b,x,0,-1,fit(PlatformBlock.Kind.BENCH,Direction.NORTH));
    }
    private static void boards(ServerLevel l,BlockPos b){
        set(l,b,SOURCE,fit(PlatformBlock.Kind.NOTICE,Direction.NORTH,0));
        set(l,b,NEAR_ENDING,fit(PlatformBlock.Kind.NOTICE,Direction.NORTH,1));
        set(l,b,ENDING,fit(PlatformBlock.Kind.NOTICE,Direction.SOUTH,1));
        set(l,b,TIMETABLE,fit(PlatformBlock.Kind.TIMETABLE,Direction.SOUTH));
    }
    /** A station built before 0.4.839 has the three notices and the timetable standing on its floors: they are hung up where a hand is answered now. One left with its grille folded before 0.4.851 has it laid to the two walls. */
    static void raise(ServerLevel l,BlockPos b){
        var west=b.offset(GATE);
        if(io.github.knaitoe.theoldesthouse.house.Chunks.here(l,west)&&io.github.knaitoe.theoldesthouse.house.Chunks.here(l,west.east())&&gateOpen(l.getBlockState(west))&&l.getBlockState(west).getValue(PlatformBlock.FACING)==Direction.SOUTH)gate(l,b,true);
        var all=java.util.List.of(SOURCE,NEAR_ENDING,ENDING,TIMETABLE);
        if(all.stream().anyMatch(at->!io.github.knaitoe.theoldesthouse.house.Chunks.here(l,b.offset(at)))||!PlatformBlock.is(l.getBlockState(b.offset(SOURCE).below()),PlatformBlock.Kind.NOTICE))return;
        for(var at:all)set(l,b,at.below(),AIR);
        boards(l,b);
    }
    /** The grille across the exit stairs, shut or folded back, its halves to the two walls (0.4.851: both had folded the same way, and the west one had stood in the middle of the stairs). */
    public static void gate(ServerLevel l,BlockPos b,boolean open){for(int x=0;x<=1;x++)set(l,b,GATE.offset(x,0,0),fit(PlatformBlock.Kind.GRILLE,open&&x==0?Direction.NORTH:Direction.SOUTH,open?1:0));}
    /** Whether a block is the exit's grille, and whether it is folded back. */
    public static boolean gate(BlockState s){return PlatformBlock.is(s,PlatformBlock.Kind.GRILLE);}
    public static boolean gateOpen(BlockState s){return gate(s)&&s.getValue(PlatformBlock.STAGE)==1;}

    /** The space a carriage takes up, from below its floor to its roof (and its end wall), in world terms; past the last, the whole
     *  train with its two end caps, as the train is finished. */
    public static net.minecraft.world.phys.AABB footprint(BlockPos b,int i){
        int x0=i>=CARS?-TRAIN_X:x0(i),x1=i>=CARS?TRAIN_X:x1(i)+1;
        return new net.minecraft.world.phys.AABB(b.getX()+x0,b.getY()+TRACK,b.getZ()+TRAIN_FAR,b.getX()+x1+1,b.getY()+4,b.getZ()+TRAIN_NEAR+1);
    }
    /** The train in, its doors as the timetable's first turn has them. */
    public static void train(ServerLevel l,BlockPos b){for(int i=0;i<CARS;i++)car(l,b,i);caps(l,b);}
    /** One carriage of the train: its floor, its fluted walls with windows and a stripe, its roof with two lamps, its doors shut, its seats. */
    public static void car(ServerLevel l,BlockPos b,int i){
        int x0=x0(i),x1=x1(i);var body=mat("car_body");var glass=PlatformRegistry.CAR_WINDOW.get().defaultBlockState();
        box(l,b,x0,-1,TRAIN_FAR,x1,-1,TRAIN_NEAR,mat("car_floor"));box(l,b,x0,3,TRAIN_FAR,x1,3,TRAIN_NEAR,mat("car_roof"));box(l,b,x0,0,TRAIN_FAR+1,x1,2,TRAIN_NEAR-1,AIR);
        for(int z:new int[]{TRAIN_NEAR,TRAIN_FAR}){box(l,b,x0,0,z,x1,2,z,body);box(l,b,x0,0,z,x1,0,z,mat("car_stripe"));box(l,b,x0+1,1,z,x1-1,1,z,glass);}
        for(var at:lamps(i))lamp(l,b,at,true);
        under(l,b,x0,i<CARS-1?x1+1:x1,true);for(int z:new int[]{TRAIN_NEAR,TRAIN_FAR})for(int x:new int[]{x0+1,x1-1})set(l,b,x,TRACK,z,mat("car_wheels"));
        if(i<CARS-1){box(l,b,x1+1,-1,TRAIN_FAR,x1+1,3,TRAIN_NEAR,body);door(l,b,endDoor(i),Direction.EAST,false);}
        door(l,b,nearDoor(i),Direction.SOUTH,false);door(l,b,farDoor(i,0),Direction.NORTH,false);door(l,b,farDoor(i,1),Direction.NORTH,false);
        for(int z:new int[]{TRAIN_NEAR-1,TRAIN_FAR+1})for(int x:new int[]{x0,x1})set(l,b,x,0,z,fit(PlatformBlock.Kind.SEAT,z==TRAIN_NEAR-1?Direction.NORTH:Direction.SOUTH));
    }
    /** What is under the train's floor, clear of the rails: its frame down either side and the gear between (0.4.836: one had looked right through). */
    private static void under(ServerLevel l,BlockPos b,int x0,int x1,boolean there){for(int z=TRAIN_NEAR;z>=TRAIN_FAR;z-=2)box(l,b,x0,TRACK,z,x1,TRACK,z,there?mat("car_frame"):AIR);}
    /** The cab ends of the train, each with its window. */
    private static void caps(ServerLevel l,BlockPos b){for(int x:new int[]{-TRAIN_X,TRAIN_X}){under(l,b,x,x,true);box(l,b,x,-1,TRAIN_FAR,x,3,TRAIN_NEAR,mat("car_body"));set(l,b,x,1,AISLE,PlatformRegistry.CAR_WINDOW.get().defaultBlockState());}}
    /** The train taken up, the track bed and its rails as they were under it. */
    public static void clearTrain(ServerLevel l,BlockPos b){
        box(l,b,-TRAIN_X,-1,TRAIN_FAR,TRAIN_X,3,TRAIN_NEAR,AIR);under(l,b,-TRAIN_X,TRAIN_X,false);
    }
    /** A sliding door of the train in a wall, open (slid back into the wall) or shut. */
    public static void door(ServerLevel l,BlockPos b,BlockPos at,Direction facing,boolean open){
        set(l,b,at,fit(PlatformBlock.Kind.DOOR,facing,open?2:0));set(l,b,at.above(),fit(PlatformBlock.Kind.DOOR,facing,open?3:1));
    }
    /** Whether a block is part of a door of the train, its upper half, and slid open. */
    public static boolean isDoor(BlockState s){return PlatformBlock.is(s,PlatformBlock.Kind.DOOR);}
    public static boolean upper(BlockState s){return isDoor(s)&&s.getValue(PlatformBlock.STAGE)%2==1;}
    public static boolean isOpen(BlockState s){return isDoor(s)&&s.getValue(PlatformBlock.STAGE)>=2;}
    /** The facing a door of the train is laid with. */
    public static Direction facing(BlockPos door){return door.getZ()==TRAIN_NEAR?Direction.SOUTH:door.getZ()==TRAIN_FAR?Direction.NORTH:Direction.EAST;}
    public static void lamp(ServerLevel l,BlockPos b,BlockPos at,boolean lit){set(l,b,at,fit(PlatformBlock.Kind.CAR_LAMP,Direction.NORTH,lit?0:1));}
    /** Whether a lamp of the train, or a tube of the station, is lit. */
    public static boolean lit(BlockState s){return (PlatformBlock.is(s,PlatformBlock.Kind.CAR_LAMP)||PlatformBlock.is(s,PlatformBlock.Kind.TUBE_LIGHT))&&s.getValue(PlatformBlock.STAGE)==0;}
    public static void brokenLight(ServerLevel l,BlockPos b,boolean on){set(l,b,BROKEN_LIGHT,fit(PlatformBlock.Kind.TUBE_LIGHT,Direction.SOUTH,on?0:1));}
}

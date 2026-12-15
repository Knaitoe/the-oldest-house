package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.VignetteDetailBlock;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.phys.Vec3;

/**
 * 0.4.808, The Other Platform (OtherPlatform, docs/OTHER_PLATFORM_0_4_808.md): an underground station of two platforms with the line
 * between them, in a tiled tunnel. The tracks run east and west. The near platform (south) is where the House's door comes in; the far
 * platform (north) is shorter, under a broken light, with the exit stairs behind a gate. Beyond the far platform's ends, between where a
 * train stands and the tunnel wall, there is only the track bed in the dark. The track bed is two blocks below the platforms: a reader
 * cannot climb onto either platform from it, except up the ladders at the near platform's two ends.
 * <p>
 * The train is five carriages of blocks, laid when it comes in and taken up when the station is put back. Each carriage has a door on the
 * near side, two on the far side and an end door through to the next; the doors are iron, opened and shut by the station only.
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
     * came down to the far platform and crossed the other way. */
    public static final BlockPos SOURCE=new BlockPos(2,0,-2),ENDING=new BlockPos(3,0,-14),NEAR_ENDING=new BlockPos(-3,0,-2);
    /** The timetable on the far platform's back wall, its bench, and the broken light over them. */
    public static final BlockPos TIMETABLE=new BlockPos(-4,0,-15),BENCH=new BlockPos(-6,0,-15),BROKEN_LIGHT=new BlockPos(-3,CEILING-1,-13);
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
    private static final BlockState AIR=Blocks.AIR.defaultBlockState(),ROCK=Blocks.DEEPSLATE.defaultBlockState(),TILE=Blocks.WHITE_TERRACOTTA.defaultBlockState(),
        BAND=Blocks.GREEN_TERRACOTTA.defaultBlockState(),FLOOR=Blocks.POLISHED_ANDESITE.defaultBlockState(),EDGE=Blocks.YELLOW_CONCRETE.defaultBlockState(),
        BED=Blocks.GRAVEL.defaultBlockState(),VAULT=Blocks.DEEPSLATE_TILES.defaultBlockState(),LAMP=Blocks.SEA_LANTERN.defaultBlockState(),
        DARK=Blocks.TINTED_GLASS.defaultBlockState(),BODY=Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState(),STRIPE=Blocks.RED_CONCRETE.defaultBlockState(),
        GLASS=Blocks.GLASS_PANE.defaultBlockState(),CAR_FLOOR=Blocks.SMOOTH_STONE.defaultBlockState(),CAR_ROOF=Blocks.GRAY_CONCRETE.defaultBlockState();
    private static void set(ServerLevel l,BlockPos b,int x,int y,int z,BlockState s){BuildBlocks.set(l,b.offset(x,y,z),s,F);}
    private static void set(ServerLevel l,BlockPos b,BlockPos at,BlockState s){BuildBlocks.set(l,b.offset(at),s,F);}
    private static void box(ServerLevel l,BlockPos b,int x0,int y0,int z0,int x1,int y1,int z1,BlockState s){NovelRooms.box(l,b,x0,y0,z0,x1,y1,z1,s);}

    /** The station with no train in it. */
    public static void build(ServerLevel l,BlockPos b){
        box(l,b,WEST,BOTTOM,NORTH,EAST,TOP,SOUTH,ROCK);
        // The tunnel: the vault over everything, the track bed the length of it.
        box(l,b,-23,TRACK,-12,23,CEILING-1,-6,AIR);box(l,b,-23,TRACK-1,-12,23,TRACK-1,-6,BED);box(l,b,-23,CEILING,-16,23,CEILING,-1,VAULT);
        for(int x=-23;x<=23;x++){set(l,b,x,TRACK,-7,Blocks.RAIL.defaultBlockState().setValue(net.minecraft.world.level.block.RailBlock.SHAPE,RailShape.EAST_WEST));
            set(l,b,x,TRACK,-9,Blocks.RAIL.defaultBlockState().setValue(net.minecraft.world.level.block.RailBlock.SHAPE,RailShape.EAST_WEST));}
        // The near platform, tiled walls behind it with a band, a strip at its edge.
        box(l,b,-NEAR_X,0,NEAR_Z0,NEAR_X,CEILING-1,NEAR_Z1,AIR);box(l,b,-NEAR_X,-1,NEAR_Z0,NEAR_X,-1,NEAR_Z1,FLOOR);box(l,b,-NEAR_X,TRACK,NEAR_Z0,NEAR_X,-2,NEAR_Z0,TILE);
        box(l,b,-NEAR_X,-1,NEAR_Z0,NEAR_X,-1,NEAR_Z0,EDGE);
        box(l,b,-NEAR_X-1,0,0,NEAR_X+1,CEILING-1,0,TILE);box(l,b,-NEAR_X-1,2,0,NEAR_X+1,2,0,BAND);
        for(int s:new int[]{-1,1})box(l,b,s*(NEAR_X+1),0,NEAR_Z0,s*(NEAR_X+1),CEILING-1,0,TILE);
        // The far platform, shorter, its own walls; past its ends the strip of track bed by the tunnel wall.
        box(l,b,-FAR_X,0,FAR_Z0,FAR_X,CEILING-1,FAR_Z1,AIR);box(l,b,-FAR_X,-1,FAR_Z0,FAR_X,-1,FAR_Z1,FLOOR);box(l,b,-FAR_X,TRACK,FAR_Z0,FAR_X,-2,FAR_Z1,TILE);
        box(l,b,-FAR_X,-1,FAR_Z1,FAR_X,-1,FAR_Z1,EDGE);
        box(l,b,-FAR_X-1,0,FAR_Z0-1,FAR_X+1,CEILING-1,FAR_Z0-1,TILE);box(l,b,-FAR_X-1,2,FAR_Z0-1,FAR_X+1,2,FAR_Z0-1,BAND);
        for(int s:new int[]{-1,1})box(l,b,s*(FAR_X+1),TRACK,FAR_Z0-1,s*(FAR_X+1),CEILING-1,FAR_Z1,TILE);
        // The platforms' lamps: the near one lit its length, the far one lit but for the broken light.
        for(int x=-20;x<=20;x+=5)set(l,b,x,CEILING,-3,LAMP);
        for(int x=-7;x<=7;x+=5)set(l,b,x,CEILING,-13,LAMP);
        set(l,b,BROKEN_LIGHT,DARK);
        // The ladders up from the track bed at the near platform's ends.
        for(var at:LADDERS)for(int y=0;y<=1;y++)set(l,b,at.offset(0,y,0),Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING,Direction.NORTH));
        for(var at:LADDERS)set(l,b,at.offset(0,0,1),TILE);
        // The exit stairs behind their gate, up to the onward door; the other stair, barred, that a second reader comes down.
        box(l,b,0,0,-22,1,CEILING+3,-16,AIR);
        for(int n=0;n<6;n++)for(int x=0;x<=1;x++){set(l,b,x,n,-17-n,Blocks.STONE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING,Direction.NORTH));box(l,b,x,-1,-17-n,x,n-1,-17-n,Blocks.STONE_BRICKS.defaultBlockState());}
        box(l,b,0,5,-23,1,5,-22,Blocks.STONE_BRICKS.defaultBlockState());box(l,b,-1,6,-24,2,CEILING+3,-22,AIR);box(l,b,-1,5,-24,2,5,-22,Blocks.STONE_BRICKS.defaultBlockState());
        set(l,b,0,8,-22,LAMP);
        for(int x=0;x<=1;x++)set(l,b,x,0,GATE.getZ(),Blocks.OAK_FENCE_GATE.defaultBlockState().setValue(FenceGateBlock.FACING,Direction.SOUTH).setValue(FenceGateBlock.OPEN,false));
        // It climbs on out of sight behind its bars, as far up as the exit stairs, on rock.
        box(l,b,-8,0,-16,-7,3,-16,AIR);
        for(int n=0;n<BARRED_STEPS;n++){box(l,b,-8,n,-17-n,-7,n+3,-17-n,AIR);for(int x=-8;x<=-7;x++)set(l,b,x,n,-17-n,Blocks.STONE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING,Direction.NORTH));}
        for(int x=-8;x<=-7;x++)for(int y=2;y<=4;y++)set(l,b,x,y,-18,Blocks.IRON_BARS.defaultBlockState().setValue(net.minecraft.world.level.block.IronBarsBlock.EAST,true).setValue(net.minecraft.world.level.block.IronBarsBlock.WEST,true));
        // The notices, the timetable, the benches.
        set(l,b,SOURCE,VignetteDetailBlock.state(VignetteDetailBlock.Kind.NOTICE_BOARD,Direction.NORTH));
        set(l,b,NEAR_ENDING,VignetteDetailBlock.state(VignetteDetailBlock.Kind.NOTICE_BOARD,Direction.NORTH));
        set(l,b,ENDING,VignetteDetailBlock.state(VignetteDetailBlock.Kind.NOTICE_BOARD,Direction.SOUTH));
        set(l,b,TIMETABLE,VignetteDetailBlock.state(VignetteDetailBlock.Kind.MAP_BOARD,Direction.SOUTH));
        for(int x=0;x<=1;x++)set(l,b,BENCH.offset(x,0,0),Blocks.SPRUCE_STAIRS.defaultBlockState().setValue(StairBlock.FACING,Direction.NORTH));
        for(int x=-12;x<=12;x+=8)set(l,b,x,0,-1,Blocks.SPRUCE_STAIRS.defaultBlockState().setValue(StairBlock.FACING,Direction.SOUTH));
    }

    /** The train in, its doors as the timetable's first turn has them. */
    /** The space a carriage takes up, from below its floor to its roof (and its end wall), in world terms; past the last, the whole
     *  train with its two end caps, as the train is finished. */
    public static net.minecraft.world.phys.AABB footprint(BlockPos b,int i){
        int x0=i>=CARS?-TRAIN_X:x0(i),x1=i>=CARS?TRAIN_X:x1(i)+1;
        return new net.minecraft.world.phys.AABB(b.getX()+x0,b.getY()-1,b.getZ()+TRAIN_FAR,b.getX()+x1+1,b.getY()+4,b.getZ()+TRAIN_NEAR+1);
    }
    public static void train(ServerLevel l,BlockPos b){for(int i=0;i<CARS;i++)car(l,b,i);caps(l,b);}
    /** One carriage of the train: its floor, its walls with windows and a stripe, its roof with two lamps, its doors shut, its seats. */
    public static void car(ServerLevel l,BlockPos b,int i){
        int x0=x0(i),x1=x1(i);
        box(l,b,x0,-1,TRAIN_FAR,x1,-1,TRAIN_NEAR,CAR_FLOOR);box(l,b,x0,3,TRAIN_FAR,x1,3,TRAIN_NEAR,CAR_ROOF);box(l,b,x0,0,TRAIN_FAR+1,x1,2,TRAIN_NEAR-1,AIR);
        for(int z:new int[]{TRAIN_NEAR,TRAIN_FAR}){box(l,b,x0,0,z,x1,2,z,BODY);box(l,b,x0,0,z,x1,0,z,STRIPE);box(l,b,x0+1,1,z,x1-1,1,z,GLASS);}
        for(var at:lamps(i))set(l,b,at,LAMP);
        if(i<CARS-1){box(l,b,x1+1,-1,TRAIN_FAR,x1+1,3,TRAIN_NEAR,BODY);box(l,b,x1+1,0,TRAIN_FAR+1,x1+1,2,TRAIN_NEAR-1,BODY);door(l,b,endDoor(i),Direction.EAST,false);}
        door(l,b,nearDoor(i),Direction.SOUTH,false);door(l,b,farDoor(i,0),Direction.NORTH,false);door(l,b,farDoor(i,1),Direction.NORTH,false);
        for(int z:new int[]{TRAIN_NEAR-1,TRAIN_FAR+1}){set(l,b,x0,0,z,Blocks.SPRUCE_STAIRS.defaultBlockState().setValue(StairBlock.FACING,Direction.WEST));set(l,b,x1,0,z,Blocks.SPRUCE_STAIRS.defaultBlockState().setValue(StairBlock.FACING,Direction.EAST));}
    }
    /** The cab ends of the train, each with its window. */
    private static void caps(ServerLevel l,BlockPos b){for(int x:new int[]{-TRAIN_X,TRAIN_X}){box(l,b,x,-1,TRAIN_FAR,x,3,TRAIN_NEAR,BODY);set(l,b,x,1,AISLE,GLASS);}}
    /** The train taken up, the track bed and its rails as they were under it. */
    public static void clearTrain(ServerLevel l,BlockPos b){
        box(l,b,-TRAIN_X,-1,TRAIN_FAR,TRAIN_X,3,TRAIN_NEAR,AIR);
    }
    /** An iron door of the train in a wall, open or shut. */
    public static void door(ServerLevel l,BlockPos b,BlockPos at,Direction facing,boolean open){
        var s=Blocks.IRON_DOOR.defaultBlockState().setValue(DoorBlock.FACING,facing).setValue(DoorBlock.HINGE,DoorHingeSide.LEFT).setValue(DoorBlock.OPEN,open);
        set(l,b,at,s.setValue(DoorBlock.HALF,DoubleBlockHalf.LOWER));set(l,b,at.above(),s.setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER));
    }
    /** The facing a door of the train is laid with. */
    public static Direction facing(BlockPos door){return door.getZ()==TRAIN_NEAR?Direction.SOUTH:door.getZ()==TRAIN_FAR?Direction.NORTH:Direction.EAST;}
    public static void lamp(ServerLevel l,BlockPos b,BlockPos at,boolean lit){set(l,b,at,lit?LAMP:DARK);}
    public static void brokenLight(ServerLevel l,BlockPos b,boolean on){set(l,b,BROKEN_LIGHT,on?LAMP:DARK);}
}

package io.github.knaitoe.theoldesthouse.labyrinth;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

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
    /** The onward door: the service door in the office's west wall, facing east into it. */
    public static final BlockPos ONWARD=new BlockPos(-27,0,-175);
    /** The source: the passenger list on the office desk. The ending: the counter under the ticket window, on the waiting room side. */
    public static final BlockPos SOURCE=new BlockPos(-21,0,-178),ENDING=new BlockPos(15,0,-169);

    public static void build(ServerLevel l,BlockPos b){
        NovelRooms.box(l,b,WEST,-1,NORTH,EAST,TOP,SOUTH,Blocks.AIR.defaultBlockState());
        NovelRooms.box(l,b,WEST,BOTTOM,NORTH,EAST,-3,SOUTH,Blocks.DIRT.defaultBlockState());
        NovelRooms.box(l,b,WEST,-2,NORTH,EAST,-2,SOUTH,Blocks.SNOW_BLOCK.defaultBlockState());
        for(var c:new BlockPos[]{R,K,B})floor(l,b,c);
    }
    /** A coach's floor, one block up from the ground, under the aisle and seats and the step at the rear door. */
    private static void floor(ServerLevel l,BlockPos b,BlockPos c){
        BlockState s=Blocks.SMOOTH_STONE.defaultBlockState();
        NovelRooms.box(l,b,c.getX()-2,-1,c.getZ()-15,c.getX()+2,-1,c.getZ()+1,s);
    }
}

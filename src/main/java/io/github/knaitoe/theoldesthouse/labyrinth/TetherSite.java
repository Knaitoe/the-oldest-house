package io.github.knaitoe.theoldesthouse.labyrinth;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;

/**
 * 0.4.779, Tether (docs/TETHER_0_4_779.md): the station, in the void of the House's outside dimension. The House's door is in the
 * module's south wall at (0, 0, +1); the module runs north from it to the airlock, and the hull runs north from the airlock's outer
 * hatch to the far hatch, 120 blocks of it, with the handrail along its west edge. Nothing is under it or around it.
 */
public final class TetherSite {
    private TetherSite(){}
    /** The place's extent, as LabyrinthPlace gives it. */
    public static final int WEST=-24,EAST=24,NORTH=-150,BOTTOM=-24,TOP=16,SOUTH=2;
    /** The module's room, inside its walls. */
    public static final int MODULE_WEST=-2,MODULE_EAST=2,MODULE_FLOOR=0,MODULE_TOP=3,MODULE_SOUTH=0,MODULE_NORTH=-8;
    /** The checklist on the module's west wall, by the airlock: the story's paper. */
    public static final BlockPos CHECKLIST=new BlockPos(-2,1,-7);
    /** The viewport in the module's east wall: two blocks wide, two high. */
    public static final BlockPos VIEWPORT_LOW=new BlockPos(3,1,-3),VIEWPORT_HIGH=new BlockPos(3,2,-2);
    /** The airlock: its inner hatch in the module's north wall, its chamber, and its outer hatch. */
    public static final BlockPos INNER_HATCH=new BlockPos(0,0,-9),OUTER_HATCH=new BlockPos(0,0,-13);
    public static final int CHAMBER_NORTH=-12,CHAMBER_SOUTH=-10;
    /** The hull plates (y -1, x -1..1) and the handrail along their west edge (x -2, y 0), from the outer hatch to the far hatch. */
    public static final int HULL_SOUTH=-14,HULL_NORTH=-134,RAIL_X=-2;
    /** The hatch at the hull's far end, in a bulkhead, and the other clip on the rail beside it. */
    public static final BlockPos FAR_HATCH=new BlockPos(0,0,-135),SECOND_CLIP=new BlockPos(-2,0,-134);
    /** The story's end: the far hatch, where part 2's second tether is. */
    public static final BlockPos ENDING=FAR_HATCH;

    /** Part 1, Task 1: the void and the module's floor; the station is built whole by Task 2. */
    public static void build(ServerLevel l,BlockPos b){
        NovelRooms.box(l,b,WEST,BOTTOM,NORTH,EAST,TOP,SOUTH-1,Blocks.AIR.defaultBlockState());
        NovelRooms.box(l,b,MODULE_WEST,-1,MODULE_NORTH,MODULE_EAST,-1,MODULE_SOUTH,Blocks.SMOOTH_STONE.defaultBlockState());
    }
}

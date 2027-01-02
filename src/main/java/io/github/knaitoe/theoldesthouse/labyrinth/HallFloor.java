package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.Chunks;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Fallable;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/**
 * 0.4.855 (docs/LAID_THE_RIGHT_WAY_0_4_855.md): the floor of a hall that is laid behind a door somewhere else (LabyrinthDoors). Nothing is laid of it that lies farther down. Where the hall has a well, a ditch or an edge there, whatever had
 * been laid before was left: squares of the floors of other halls, now and then with a step or a post of theirs. It gets a floor of its own there. And gravel and sand get something to lie on: behind the way in to many places out of
 * doors there is nothing under that floor, and it fell away with whoever had come by it.
 */
final class HallFloor {
    /** As far down as somebody sees what lies at the bottom. */
    private static final int DEEP = 8;
    private final ServerLevel level;
    /** What that hall's floor is made of, by the cell at the height of the door's foot that it lies in, or farther down under. */
    private final Map<BlockPos, BlockState> floor = new LinkedHashMap<>();

    HallFloor(ServerLevel level, LabyrinthData.Door door) {
        this.level = level;
        BoundingBox hall = LabyrinthPlaces.localVestibule();
        Direction side = door.facing.getClockWise();
        Map<BlockPos, BlockState> before = new LinkedHashMap<>(), down = new LinkedHashMap<>();
        int open = 0;
        for (int k = 0; k <= hall.maxZ() - hall.minZ(); k++) {
            for (int s = hall.minX(); s <= hall.maxX(); s++) {
                BlockPos at = door.lower.relative(door.facing, k).relative(side, s).below();
                if (!Chunks.here(level, at)) continue;
                boolean closed = LabyrinthDoors.carries(level, at, level.getBlockState(at));
                if (!closed) open++;
                BlockState ground = ground(at);
                if (ground != null) (closed ? before : down).put(at, ground);
            }
        }
        made(before, before.size());
        made(down, open);
        if (floor.isEmpty()) made(down, 0);
    }

    /** A line on a road, the border of a rug, a row of lamps or the foot of a stair only run along a floor: it is made of what there is more of. */
    private void made(Map<BlockPos, BlockState> cells, int all) {
        Map<BlockState, Integer> count = new HashMap<>();
        cells.values().forEach(state -> count.merge(state, 1, Integer::sum));
        cells.forEach((at, state) -> {
            if (count.get(state) * 8 >= all) floor.put(at, state);
        });
    }

    /** What one stands on there, with no more on it than a rug, or what lies at the bottom of what is open; null where that is no floor. */
    @Nullable
    private BlockState ground(BlockPos at) {
        for (int down = 0; down <= DEEP; down++) {
            BlockPos cell = at.below(down);
            BlockState state = level.getBlockState(cell);
            if (!LabyrinthDoors.carries(level, cell, state)) continue;
            return state.canOcclude() && state.isCollisionShapeFullBlock(level, cell) && !state.is(LabyrinthBuilder.SOLID.getBlock()) && level.getBlockEntity(cell) == null
                    && level.getBlockState(cell.above()).getCollisionShape(level, cell.above()).max(Direction.Axis.Y) < 0.13D ? state : null;
        }
        return null;
    }

    /** What is laid in a cell in which that hall has nothing to stand on: what lies at the bottom there, or else the nearest of its floor. */
    BlockState under(BlockPos cell) {
        BlockState own = floor.get(cell);
        return own != null ? own : floor.entrySet().stream().min(Comparator.comparingDouble(one -> one.getKey().distSqr(cell))).map(Map.Entry::getValue).orElse(Blocks.DARK_OAK_PLANKS.defaultBlockState());
    }

    /** Before something is laid in a floor that falls where nothing is under it. */
    static void bed(ServerLevel level, BlockPos at, BlockState state, int flags) {
        if (state.getBlock() instanceof Fallable && FallingBlock.isFree(level.getBlockState(at.below()))) level.setBlock(at.below(), Blocks.STONE.defaultBlockState(), flags);
    }
}

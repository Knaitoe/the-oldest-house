package io.github.knaitoe.theoldesthouse.labyrinth;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/**
 * 0.4.839: the deep snow past the holy rabbit's tree, and the trench the father's leg has plowed through it: "too deep for a child to climb
 * out of, so his trail is the only path". It had been a square white tunnel eighty-five blocks long laid on flat ground, its lid on, with
 * the woods standing open to either side of it. The drifts lie four blocks deep and more now, the trees stand in them, the trench winds a
 * little and is open to the sky, and the snow draws back round the place where it comes out.
 */
final class RabbitTrail {
    /** The first row of the deep snow, the last one of the trench, and the row the way on stands in, at the far side of the clearing. */
    private static final int FRONT = -33, LAST = -118, DOOR = -125;
    private static final int F = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

    private RabbitTrail() { }

    /** The middle of the trench in a row: it bears off to the right, comes back, and bears off to the left before its end. */
    static int middle(int z) { return z > -45 ? 0 : z > -51 ? 1 : z > -59 ? 2 : z > -67 ? 1 : z > -89 ? 0 : z > -93 ? -1 : z > -105 ? -2 : z > -111 ? -1 : 0; }

    /** How many blocks of snow lie on the ground in a column, the trench left out of it: none before the drifts begin, nor on the clearing. */
    static int deep(int x, int z) {
        int out = Math.abs(x), in, beside = out - 5 - (int) (3.5 * LakeHouseShore.drift(Math.min(z, LAST - 1), 7, 4, 8554));
        if (z < DOOR) in = 2;
        else if (z < LAST) in = beside;
        else in = Math.min(FRONT - z - (int) (5 * Math.min(1, Math.max(0, out - 3) / 6.0) * LakeHouseShore.drift(x, 0, 5, 8552)), Math.max(z - LAST, beside));
        if (z == DOOR && out > 1) in = Math.max(in, 1);
        if (in < 0) return 0;
        // In from the field and round the clearing a face is two blocks high, and then the whole of it: nothing a child gets up.
        if (in < 2) return 2;
        int high = 4 + (int) Math.max(0, 5 * (LakeHouseShore.drift(x, z, 9, 8550) - .42));
        return Math.min(high, 3 + Math.max(0, 34 - out) / 2);
    }

    static void lay(ServerLevel l, BlockPos b) {
        var r = LabyrinthPlace.HOLY_RABBIT.room();
        for (int x = r.minX(); x <= r.maxX(); x++) for (int z = r.minZ(); z <= FRONT; z++) {
            int top = deep(x, z), side = Math.abs(x - middle(z));
            for (int y = 0; y < top; y++) {
                // The sides stand sheer for two blocks and lean back over that, here and there.
                if (z >= LAST && (side <= 1 || side == 2 && y >= 2 && LakeHouseShore.drift(x, z, 4, 8556) > .5)) continue;
                // A step of room behind the way on.
                if (z == DOOR - 1 && x == 0 && y < 2) continue;
                var at = b.offset(x, y, z);
                // Under the boughs of the great tree it lies as deep as they let it.
                if (y >= 2 && z >= -35 && Math.abs(x) <= 10 && BuildBlocks.state(l, at).is(BlockTags.LEAVES)) continue;
                BuildBlocks.set(l, at, Blocks.SNOW_BLOCK.defaultBlockState(), F);
            }
        }
        // His way out from under the tree, and the furrow down the middle of the trench.
        for (int z = -36; z <= -30; z++) for (int x = -1; x <= 1; x++) for (int y = 0; y <= 2; y++) BuildBlocks.set(l, b.offset(x, y, z), Blocks.AIR.defaultBlockState(), F);
        for (int z = LAST; z <= -30; z++) {
            int x = middle(z), on = z > LAST ? middle(z - 1) : x;
            if (on == x) { furrow(l, b, x, z, DragSnowBlock.Way.STRAIGHT); continue; }
            furrow(l, b, x, z, on > x ? DragSnowBlock.Way.TO_EAST : DragSnowBlock.Way.TO_WEST);
            furrow(l, b, on, z, on > x ? DragSnowBlock.Way.FROM_WEST : DragSnowBlock.Way.FROM_EAST);
        }
    }

    private static void furrow(ServerLevel l, BlockPos b, int x, int z, DragSnowBlock.Way way) {
        BuildBlocks.set(l, b.offset(x, -1, z), LiteraryRegistry.DRAG_SNOW.get().defaultBlockState().setValue(DragSnowBlock.WAY, way), F);
    }
}

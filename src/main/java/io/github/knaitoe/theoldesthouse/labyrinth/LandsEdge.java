package io.github.knaitoe.theoldesthouse.labyrinth;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 0.4.836: what closes an outdoor place where its land ends. A field or a wood that simply stopped showed a ruler-straight edge with open
 * sky under it, in plain view from the door. Growth too thick to see through stands along it: from one block deep to a few, taller toward
 * the edge, its line and its top never straight, and only where nothing else stands and there is ground to stand on.
 */
final class LandsEdge {
    private static final int F = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS;

    private LandsEdge() {}

    /** What grows there: two kinds of leaves, each in patches of its own; how far in it may come; how high it stands at the least; whether snow lies on it. */
    record Growth(Block one, Block other, double deep, int tall, boolean snow) {}

    /**
     * Growth along the edge from (x0, z0) to (x1, z1), which runs along one axis, and inward from it. {@code foot} is the height over level
     * ground there; where the ground stands higher it grows from that.
     */
    static void grow(ServerLevel l, BlockPos b, int x0, int z0, int x1, int z1, Direction inward, int foot, Growth g) {
        for (int x = Math.min(x0, x1); x <= Math.max(x0, x1); x++) for (int z = Math.min(z0, z1); z <= Math.max(z0, z1); z++) {
            double deep = 1 + g.deep() * LakeHouseShore.drift(x, z, 5, 211);
            for (int in = 0; in < deep; in++) column(l, b, x + inward.getStepX() * in, z + inward.getStepZ() * in, foot, in / deep, g);
        }
    }

    private static void column(ServerLevel l, BlockPos b, int x, int z, int foot, double in, Growth g) {
        int low = foot;
        while (low < foot + 8 && !free(l, b, x, low, z)) low++;
        BlockPos under = b.offset(x, low - 1, z);
        if (!BuildBlocks.state(l, under).isFaceSturdy(l, under, Direction.UP)) return;
        int top = low + g.tall() + (int) Math.round(2.6 * LakeHouseShore.drift(x, z, 4, 212) - 1.8 * in);
        BlockState leaves = (LakeHouseShore.drift(x, z, 9, 213) < .5 ? g.one() : g.other()).defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
        for (int y = low; y < top; y++) if (free(l, b, x, y, z)) BuildBlocks.set(l, b.offset(x, y, z), leaves, F);
        if (g.snow() && free(l, b, x, top, z) && Block.isFaceFull(BuildBlocks.state(l, b.offset(x, top - 1, z)).getCollisionShape(l, b.offset(x, top - 1, z)), Direction.UP)) BuildBlocks.set(l, b.offset(x, top, z), Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, 1 + LakeHouseShore.hash(x, z, 214) % 3), F);
    }

    private static boolean free(ServerLevel l, BlockPos b, int x, int y, int z) {
        BlockState s = BuildBlocks.state(l, b.offset(x, y, z));
        return s.isAir() || s.canBeReplaced() && s.getFluidState().isEmpty();
    }
}

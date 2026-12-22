package io.github.knaitoe.theoldesthouse.house;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.phys.AABB;

/**
 * 0.4.826: whether the ground at a position is there to be read (docs/PROJECT_REVIEW_2026_12_22.md).
 * <p>
 * The game's own questions, isLoaded, hasChunkAt and hasChunk, answer yes from the moment a chunk is asked for, while it is still
 * being read from disk or made. A block read in it then stops the whole server until it is done. The House asks for its ground long
 * before it stands anything on it, so the handlers that look in on a place every tick were stopping the server for up to seconds at a
 * time while the House built ahead of its readers. Code that runs on the server's clock asks here instead, and looks again on a later
 * tick when the answer is no.
 */
public final class Chunks {
    private Chunks() {}

    /** Whether the block at a position can be read now: the position is inside the world's height and its chunk is there. */
    public static boolean here(LevelReader level, BlockPos pos) {
        return !level.isOutsideBuildHeight(pos) && column(level, pos);
    }

    /** Whether the chunk a position stands in is there, whatever its height. */
    public static boolean column(LevelReader level, BlockPos pos) {
        return chunk(level, SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()));
    }

    /** Whether every chunk a box stands on is there. */
    public static boolean all(LevelReader level, AABB box) {
        for (int x = Mth.floor(box.minX) >> 4; x <= Mth.floor(box.maxX) >> 4; x++)
            for (int z = Mth.floor(box.minZ) >> 4; z <= Mth.floor(box.maxZ) >> 4; z++) if (!chunk(level, x, z)) return false;
        return true;
    }

    /** Whether a chunk is there: made or read in full, and not only asked for. Off the server's own thread, the game's own answer. */
    public static boolean chunk(LevelReader level, int x, int z) {
        if (level instanceof ServerLevel server && server.getServer().isSameThread()) return server.getChunkSource().getChunkNow(x, z) != null;
        return level.hasChunk(x, z);
    }
}

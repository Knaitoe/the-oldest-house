package io.github.knaitoe.theoldesthouse.house;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.lighting.LevelLightEngine;

/**
 * 0.4.833. A block a client is told of while light it was sent before still waits to be taken in.
 *
 * <p>A client puts the blocks of a chunk in place at once, and its light a little later, so many chunks a frame. A block
 * that changes meanwhile is lit when it changes; then the light that waited, which knows nothing of it, is laid over that.
 * A stair set behind a door as a reader came in kept the light of the open sky, and the lamp at its foot gave none, for as
 * long as they stayed. The server's second look ({@link LightSync}) is over by then.
 *
 * <p>So whatever changed while light was waiting is looked at once more, when nothing waits any longer and what had been
 * waiting is in its place. That is one frame after the last of it was taken: the light goes over the changed blocks
 * first and puts what it was given in place after that.
 */
public final class LateLight {
    private final LongSet told = new LongOpenHashSet();
    private boolean taken;

    /** A block has changed on this client, and light it was sent is waiting or is not. */
    public void told(BlockPos at, boolean waiting) {
        if (waiting) told.add(at.asLong());
    }

    /** Once a frame, after some of the waiting light was taken and before the light is worked out. */
    public void frame(LevelLightEngine light, boolean waiting) {
        if (told.isEmpty()) return;
        if (waiting || !taken) {
            taken = !waiting;
            return;
        }
        for (long at : told) light.checkBlock(BlockPos.of(at));
        told.clear();
        taken = false;
    }
}

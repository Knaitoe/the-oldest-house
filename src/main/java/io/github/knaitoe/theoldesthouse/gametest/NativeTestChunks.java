package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.AABB;

/** Fixture lifetime lease; unlike PORTAL, it cannot expire during a paced append. */
final class NativeTestChunks implements AutoCloseable {
    private static final TicketType<Long> TICKET = TicketType.create(
            TheOldestHouse.MOD_ID + "_fixture", Long::compare);
    private static long nextKey;
    private record Held(ServerLevel level, ChunkPos chunk) {}
    private final long key = ++nextKey;
    private final List<Held> held = new ArrayList<>();

    void hold(ServerLevel level, AABB bounds) {
        lease(level, bounds, true);
    }

    /**
     * Tickets only, for a host with connected clients: the chunks load on the native workers while the server keeps
     * ticking, and {@link #ready()} waits for them. A synchronous load there can hold a tick past a client's timeout.
     */
    void request(ServerLevel level, AABB bounds) {
        lease(level, bounds, false);
    }

    private void lease(ServerLevel level, AABB bounds, boolean now) {
        for (int x = ((int)Math.floor(bounds.minX) - 1) >> 4;
                x <= ((int)Math.ceil(bounds.maxX) + 1) >> 4; x++) {
            for (int z = ((int)Math.floor(bounds.minZ) - 1) >> 4;
                    z <= ((int)Math.ceil(bounds.maxZ) + 1) >> 4; z++) {
                var chunk = new ChunkPos(x, z);
                var lease = new Held(level, chunk);
                if (held.contains(lease)) continue;
                level.getChunkSource().addRegionTicket(TICKET, chunk, 3, key);
                // Immediate loading is explicit fixture setup, never production pacing.
                if (now) level.getChunk(x, z);
                held.add(lease);
            }
        }
    }

    /** Full block chunks can arrive before their native entity sections. */
    boolean ready() {
        for (var lease : held)
            if (!lease.level.hasChunk(lease.chunk.x, lease.chunk.z) || !lease.level.areEntitiesLoaded(lease.chunk.toLong())) {
                // GameTest can consume 1,200 ticks in under a second. Give the native disk
                // worker time to return entity sections before exhausting a fixture's clock.
                // This is test-host pacing only; loaded-section checks remain mandatory.
                java.util.concurrent.locks.LockSupport.parkNanos(5_000_000L);
                return false;
            }
        return true;
    }

    /**
     * Whether the chunks are ready and every given position ticks entities. The promotion to entity ticking follows loading by
     * a ticket-level update, so this is paced like {@link #ready()}: a bare check can spend a fixture's whole clock in a burst
     * of fast ticks before the promotion lands (run 1370).
     */
    boolean entityTicking(ServerLevel level, net.minecraft.core.BlockPos... at) {
        if (!ready()) return false;
        for (var p : at) if (!level.isPositionEntityTicking(p)) { java.util.concurrent.locks.LockSupport.parkNanos(5_000_000L); return false; }
        return true;
    }

    /**
     * Something in flight, set down as far along its way as nobody holds the ground: there it neither ticks nor is found any more. How far
     * it would fly by itself before that depends on how much of the ground round a case has come in by then, which differs from run to
     * run (in run 2337 the ground 38 blocks off was there after all).
     */
    static void flownAway(net.minecraft.world.entity.Entity flying) {
        var way = flying.getDeltaMovement().multiply(1, 0, 1).normalize().scale(600);
        flying.setPos(flying.position().add(way));
    }

    /**
     * The block light at a place, for a case that waits for it to reach {@code want}. The game works light out on a thread of
     * its own, behind the blocks, and a test server can spend a case's whole clock in a few seconds. In run 1927 the lantern
     * of The list's party had no light yet when the case's 4,000 ticks were gone, 4.6 seconds after it began; measured here,
     * a town's lights coming on take that thread about two and a half seconds, which was 2,193 ticks of a bare check
     * (and 1,358 before 0.4.767 made a tick cheaper).
     * While the light is short, this waits for the light thread to finish what has been asked of it for that chunk, for at
     * most a quarter of a second a look, as the game waits for a chunk it needs, and then looks again. With it the same wait
     * is 11 ticks. This is pacing for the test host only.
     */
    static int blockLight(ServerLevel level, net.minecraft.core.BlockPos at, int want) {
        int lit = level.getBrightness(net.minecraft.world.level.LightLayer.BLOCK, at);
        if (lit >= want) return lit;
        return settledLight(level, net.minecraft.world.level.LightLayer.BLOCK, at);
    }

    /**
     * The light at a place once the light thread has done what has been asked of it there, for a case that reads a light
     * just changed, on or off, in a wait-until. A light taken away is still read where it was until that thread has run, and
     * a fixed wait of ticks can be gone in a few milliseconds: in run 2293 the flashlight put away four ticks before was
     * still read where it had pointed. This waits as {@link #blockLight} does, for at most a quarter of a second a look, and
     * the case looks again on the next tick if the thread is slower than that. This is pacing for the test host only.
     */
    static int settledLight(ServerLevel level, net.minecraft.world.level.LightLayer layer, net.minecraft.core.BlockPos at) {
        var chunks = level.getChunkSource();
        var done = chunks.getLightEngine().waitForPendingTasks(at.getX() >> 4, at.getZ() >> 4);
        long until = System.nanoTime() + 250_000_000L;
        // The chunk source's own tasks are what ask the light thread to run; a bare wait here would wait for nothing.
        while (!done.isDone() && System.nanoTime() < until)
            if (!chunks.pollTask()) java.util.concurrent.locks.LockSupport.parkNanos(200_000L);
        return level.getBrightness(layer, at);
    }

    /** Whether every leased chunk has been promoted to ticking: generated, post-processed and its scheduled fluids settled in. */
    boolean ticking() {
        for (var lease : held)
            if (!lease.level.getChunkSource().isPositionTicking(lease.chunk.toLong())) return false;
        return true;
    }

    @Override public void close() {
        for (var lease : held)
            lease.level.getChunkSource().removeRegionTicket(TICKET, lease.chunk, 3, key);
        held.clear();
    }
}

package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.concurrent.locks.LockSupport;
import net.minecraft.gametest.framework.GameTestServer;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.fml.util.ObfuscationReflectionHelper;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 0.4.826: a GameTest server goes through its ticks as fast as it can, a thousand and more a second while little happens, and a case's
 * limit is counted in ticks. The ground a case asks for, and what stands on it, comes in from other threads, and that takes time, not
 * ticks: on a busy machine a limit was spent before the ground was there. While some of it is still coming in, a tick here takes a fifth
 * of a real one at the least. With all of it in, the server goes as fast as before.
 *
 * Once a minute of ticks it says how many of them waited, and for how long in all.
 *
 * Does nothing outside the GameTest server.
 */
public final class SuitePace {
    private static final long FLOOR = 10_000_000L;
    private static final int LOOK_EVERY = 4, SAY_EVERY = 1200;
    private static long ended, waited;
    private static int held;
    private static boolean coming, byHand;

    private SuitePace() {
    }

    public static void onServerTick(ServerTickEvent.Post event) {
        if (byHand || !(event.getServer() instanceof GameTestServer server)) {
            return;
        }
        if (server.getTickCount() % LOOK_EVERY == 0) {
            coming = comingIn(server);
        }
        long now = System.nanoTime();
        long left = FLOOR - (now - ended);
        if (coming && left > 0) {
            LockSupport.parkNanos(left);
            held++;
            waited += System.nanoTime() - now;
        }
        ended = System.nanoTime();
        if (server.getTickCount() % SAY_EVERY == 0 && held > 0) {
            TheOldestHouse.LOGGER.info("OTH suite pace at tick {}: {} of the last {} ticks waited for ground, {} ms in all",
                    server.getTickCount(), held, SAY_EVERY, waited / 1_000_000L);
            held = 0;
            waited = 0;
        }
    }

    /**
     * Work that sends the server's tick round by hand, many at once and with ground on its way on purpose: those are no ticks of the
     * server's, and waiting in each made one case take half an hour (run 2320).
     */
    static void byHand(Runnable work) {
        byHand = true;
        try {
            work.run();
        } finally {
            byHand = false;
        }
    }

    /** Whether ground that has been asked for is not all there: a chunk still being made or read, or without what stands on it, or that does not yet tick though it is to. */
    private static boolean comingIn(GameTestServer server) {
        for (ServerLevel level : server.getAllLevels()) {
            for (ChunkHolder chunk : Held.chunks(level)) {
                FullChunkStatus due = chunk.getFullStatus();
                if (due.isOrAfter(FullChunkStatus.FULL) && (!chunk.getFullChunkFuture().isDone()
                        || due == FullChunkStatus.ENTITY_TICKING && !chunk.getEntityTickingChunkFuture().isDone()
                        || !level.areEntitiesLoaded(chunk.getPos().toLong()))) {
                    return true;
                }
            }
        }
        return false;
    }

    /** The chunks a level holds. A class of its own, so that a game with no cases to run never looks for the way in. */
    private static final class Held {
        private static final Method CHUNKS = ObfuscationReflectionHelper.findMethod(ChunkMap.class, "getChunks");

        @SuppressWarnings("unchecked")
        static Iterable<ChunkHolder> chunks(ServerLevel level) {
            try {
                return (Iterable<ChunkHolder>) CHUNKS.invoke(level.getChunkSource().chunkMap);
            } catch (IllegalAccessException | InvocationTargetException e) {
                throw new IllegalStateException(e);
            }
        }
    }
}

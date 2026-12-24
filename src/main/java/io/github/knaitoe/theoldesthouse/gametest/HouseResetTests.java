package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.house.HouseLayout;
import io.github.knaitoe.theoldesthouse.house.HouseProxyEntityEvacuation;
import io.github.knaitoe.theoldesthouse.house.HouseSavedData;
import io.github.knaitoe.theoldesthouse.house.HouseTransitionEvents;
import io.github.knaitoe.theoldesthouse.labyrinth.LabyrinthBuilder;
import io.github.knaitoe.theoldesthouse.labyrinth.LabyrinthData;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.AfterBatch;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * 0.4.830: /ghosthouse reset and the readers it finds in the House. (That the House comes back, and where, is in {@link MorningTests}.)
 */
@GameTestHolder(TheOldestHouse.MOD_ID)
@PrefixGameTestTemplate(false)
public final class HouseResetTests {
    private static LiteraryTests.Fixture active;
    private static final List<ServerPlayer> READERS = new ArrayList<>();

    private HouseResetTests() {
    }

    @AfterBatch(batch = "house_reset_inside")
    public static void insideDone(ServerLevel level) {
        READERS.forEach(NativeTestPlayers::remove);
        READERS.clear();
        HouseTransitionEvents.clearAll();
        if (active != null) {
            active.close();
            active = null;
        }
    }

    /** The command itself, as an operator gives it. */
    static void reset(MinecraftServer server) {
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withPermission(4).withSuppressedOutput(), "ghosthouse reset");
    }

    private static ServerPlayer reader(GameTestHelper h, String name) {
        ServerPlayer p = NativeTestPlayers.survival(h, name);
        READERS.add(p);
        return p;
    }

    /** The House's own look at each of them, for as long as a crossing takes. */
    private static void ticks(GameTestHelper h, int from, List<ServerPlayer> of) {
        for (int i = 1; i <= 40; i++) {
            h.runAfterDelay(from + i, () -> of.forEach(p -> HouseTransitionEvents.onPlayerTick(new PlayerTickEvent.Post(p))));
        }
    }

    private static String where(ServerPlayer p) {
        return p.getGameProfile().getName() + " in " + p.serverLevel().dimension().location() + " at " + p.blockPosition().toShortString();
    }

    /**
     * Nobody is left standing in a House that has been reset, where no door opens any more: not whoever is in a hall when it is, nor a reader
     * who logged out in a story and comes back, nor one whose bed was in it and who dies outside. They stand before its front door. Whoever
     * goes in again once it stands again stays in it.
     */
    @GameTest(template = "empty", batch = "house_reset_inside", timeoutTicks = 400)
    public static void nobodyIsLeftInAHouseThatHasBeenReset(GameTestHelper h) {
        active = new LiteraryTests.Fixture(h);
        BlockPos origin = active.origin;
        ServerLevel inside = active.in;
        MinecraftServer server = inside.getServer();
        ServerLevel outside = server.overworld();
        LabyrinthData.get(server).setBuilt(LabyrinthBuilder.VERSION, origin);
        BlockPos doorstep = origin.offset(HouseLayout.FRONT_DOOR.x(), HouseLayout.FRONT_DOOR.y() - 1, HouseLayout.FRONT_DOOR.z() - 2);
        outside.getChunkAt(doorstep);
        for (BlockPos ground : BlockPos.betweenClosed(doorstep.offset(-3, 0, -3), doorstep.offset(3, 0, 0))) {
            outside.setBlock(ground, Blocks.STONE.defaultBlockState(), 3);
        }
        h.assertTrue(HouseProxyEntityEvacuation.frontDoorExit(outside, origin) != null, "there is ground to stand on before the front door");
        BlockPos bed = origin.offset(15, 1, 10);
        inside.getChunkAt(bed);
        for (BlockPos floor : BlockPos.betweenClosed(bed.offset(-1, -1, -2), bed.offset(1, -1, 2))) {
            inside.setBlock(floor, Blocks.STONE.defaultBlockState(), 3);
        }
        BlockState red = Blocks.RED_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.NORTH);
        inside.setBlock(bed, red.setValue(BedBlock.PART, BedPart.HEAD), 2 | 16);
        inside.setBlock(bed.south(), red.setValue(BedBlock.PART, BedPart.FOOT), 2 | 16);

        ServerPlayer hall = reader(h, "reset_hall");
        ServerPlayer story = reader(h, "reset_story");
        ServerPlayer slept = reader(h, "reset_bed");
        hall.setNoGravity(true);
        hall.teleportTo(inside, bed.getX() + 1.5D, bed.getY(), bed.getZ() + 0.5D, 0.0F, 0.0F);
        story.setNoGravity(true);
        story.teleportTo(active.out, origin.getX() + 0.5D, origin.getY(), origin.getZ() + 0.5D, 0.0F, 0.0F);
        slept.teleportTo(outside, doorstep.getX() + 0.5D, doorstep.getY() + 1, doorstep.getZ() + 0.5D, 0.0F, 0.0F);
        slept.setRespawnPosition(HouseDimensions.INTERIOR, bed, 0.0F, false, false);
        READERS.remove(story);
        NativeTestPlayers.remove(story);

        reset(server);

        List<ServerPlayer> back = new ArrayList<>(List.of(hall));
        ServerPlayer again = NativeTestPlayers.survival(h, "reset_story", story.getUUID());
        READERS.add(again);
        back.add(again);
        slept.setHealth(0.0F);
        slept.die(slept.damageSources().genericKill());
        READERS.remove(slept);
        ServerPlayer woken = server.getPlayerList().respawn(slept, false, Entity.RemovalReason.KILLED);
        woken.connection.player = woken;
        READERS.add(woken);
        back.add(woken);
        for (ServerPlayer p : back) {
            h.assertTrue(HouseDimensions.isHouseDimension(p.serverLevel().dimension()), "each of them is in the House when it has just been reset: " + where(p));
        }
        ticks(h, 0, back);
        h.runAfterDelay(45, () -> {
            List<String> left = back.stream().filter(p -> p.serverLevel() != outside).map(HouseResetTests::where).toList();
            h.assertTrue(left.isEmpty(), "nobody is left in a House that has been reset: " + left);
            for (ServerPlayer p : back) {
                h.assertTrue(p.isAlive() && p.distanceToSqr(Vec3.atCenterOf(doorstep)) < 64.0D, "they stand before its front door: " + where(p));
            }
            h.assertTrue(woken.getRespawnPosition() == null || !HouseDimensions.isHouseDimension(woken.getRespawnDimension()),
                    "and no bed in it calls anybody back: " + woken.getRespawnPosition());

            HouseSavedData.get(server).markSpawned(origin);
            hall.setNoGravity(true);
            hall.teleportTo(inside, bed.getX() + 1.5D, bed.getY(), bed.getZ() + 0.5D, 0.0F, 0.0F);
        });
        ticks(h, 46, List.of(hall));
        h.runAfterDelay(95, () -> {
            h.assertTrue(hall.serverLevel() == inside, "it stands again, and whoever goes in stays in: " + where(hall));
            h.succeed();
        });
    }
}

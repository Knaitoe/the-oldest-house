package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseSavedData;
import io.github.knaitoe.theoldesthouse.labyrinth.MotherCollection;
import io.github.knaitoe.theoldesthouse.labyrinth.NovelRooms;
import io.github.knaitoe.theoldesthouse.opening.DeliveredItemEntity;
import io.github.knaitoe.theoldesthouse.opening.Hillary;
import io.github.knaitoe.theoldesthouse.opening.NavidsonPhoto;
import io.github.knaitoe.theoldesthouse.opening.OpeningPlayerState;
import io.github.knaitoe.theoldesthouse.opening.OpeningSequence;
import io.github.knaitoe.theoldesthouse.opening.OpeningStage;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.AfterBatch;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * 0.4.826: what the opening's mornings bring a reader who is at home, and what they do not (docs/OPENING.md). Hillary, killed before her
 * reader has been inside, is on the doorstep again the next morning; and nothing is sent for a House that has come down.
 */
@GameTestHolder(TheOldestHouse.MOD_ID)
@PrefixGameTestTemplate(false)
public final class MorningTests {
    private static final BlockPos BED = new BlockPos(4, 1, 6), DOOR = new BlockPos(8, 1, 4);
    private static LiteraryTests.Fixture active;
    private static AABB plot;

    private MorningTests() {
    }

    @AfterBatch(batch = "morning_hillary")
    public static void hillaryDone(ServerLevel level) {
        close(level);
    }

    @AfterBatch(batch = "morning_collapsed")
    public static void collapsedDone(ServerLevel level) {
        close(level);
    }

    private static void close(ServerLevel level) {
        NavidsonPhoto.clear();
        if (plot != null) {
            level.getEntitiesOfClass(Entity.class, plot, e -> e instanceof Wolf || e instanceof DeliveredItemEntity).forEach(Entity::discard);
            plot = null;
        }
        if (active != null) {
            active.close();
            active = null;
        }
    }

    /** A reader at home: a bed of their own on a stone floor, and a door before it. A morning is only handled where the ground ticks, so a case waits for that. */
    private static ServerPlayer atHome(GameTestHelper h, String name) {
        active = new LiteraryTests.Fixture(h);
        ServerLevel level = h.getLevel();
        plot = new AABB(h.absolutePos(BlockPos.ZERO)).expandTowards(16, 8, 16).inflate(4);
        active.chunks.hold(level, plot);
        for (int x = 0; x < 14; x++) {
            for (int z = 0; z < 14; z++) {
                h.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
            }
        }
        NovelRooms.bed(level, h.absolutePos(BED), Blocks.WHITE_BED, Direction.NORTH);
        NovelRooms.door(level, h.absolutePos(DOOR), Direction.SOUTH, Blocks.OAK_DOOR, false);
        ServerPlayer p = NativeTestPlayers.survival(h, name);
        active.players.add(p);
        BlockPos head = h.absolutePos(BED).north();
        p.teleportTo(level, head.getX() + 1.5D, head.getY(), head.getZ() + 0.5D, 0.0F, 0.0F);
        p.setRespawnPosition(level.dimension(), head, 0.0F, true, false);
        return p;
    }

    /** The morning of {@code day}, as the first tick of it gives it to a reader who is home. */
    private static void morning(ServerPlayer p, long day) {
        ServerLevel level = p.server.overworld();
        long now = level.getDayTime();
        level.setDayTime(Math.floorDiv(now, 24000L) * 24000L + 20L);
        try {
            OpeningSequence.checkMorning(p, OpeningSequence.state(p), day);
        } finally {
            level.setDayTime(now);
        }
    }

    private static List<Wolf> hillarys(ServerPlayer p) {
        return p.server.overworld().getEntitiesOfClass(Wolf.class, plot,
                w -> w.isAlive() && Hillary.tagOf(w) != null && Hillary.tagOf(w).recipient().equals(p.getUUID()));
    }

    @GameTest(template = "empty", batch = "morning_hillary", timeoutTicks = 2400)
    public static void hillaryIsOnTheDoorstepAgainIfSheDiesBeforeHerReaderHasBeenInside(GameTestHelper h) {
        ServerPlayer p = atHome(h, "morning_reader");
        SceneReady.whenTicking(h, h.getLevel(), plot, 2000, () -> {
            OpeningPlayerState state = OpeningSequence.state(p);
            long day = OpeningSequence.currentDay(p.server);
            state.setStageForTesting(OpeningStage.LETTER_DELIVERED, day - 1);
            morning(p, day);
            UUID first = state.hillaryUuid();
            h.assertTrue(state.stage() == OpeningStage.HILLARY_ARRIVED && first != null && hillarys(p).size() == 1, "she comes the morning after the letter: " + state.stage());
            morning(p, day + 1);
            h.assertTrue(first.equals(state.hillaryUuid()) && hillarys(p).size() == 1, "alive, she is the only one: " + hillarys(p).size());

            hillarys(p).getFirst().kill();
            h.assertTrue(hillarys(p).isEmpty(), "something killed her in the night");
            morning(p, day + 2);
            h.assertTrue(hillarys(p).size() == 1 && !first.equals(state.hillaryUuid()) && hillarys(p).getFirst().getUUID().equals(state.hillaryUuid()),
                    "the next morning she is on the doorstep, and it is her they are to follow: " + hillarys(p).size() + ", " + state.hillaryUuid());

            // Tame, she goes to the Mother when she dies, who keeps what nobody comes back for. There is only one of her.
            hillarys(p).getFirst().tame(p);
            hillarys(p).getFirst().kill();
            MotherCollection mother = MotherCollection.get(p.server);
            h.assertTrue(mother.all().size() == 1 && mother.all().getFirst().pet, "the Mother has her: " + mother.all().size());
            morning(p, day + 3);
            h.assertTrue(hillarys(p).size() == 1 && mother.all().isEmpty(), "and has her no longer when she is back on the doorstep: " + hillarys(p).size() + ", " + mother.all().size());

            // Once they have been inside she is theirs like any other dog, and dead is dead.
            state.markEntered();
            hillarys(p).getFirst().kill();
            morning(p, day + 4);
            h.assertTrue(hillarys(p).isEmpty(), "a reader who has been inside is not sent another");
            h.succeed();
        });
    }

    @GameTest(template = "empty", batch = "morning_collapsed", timeoutTicks = 2400)
    public static void nothingIsSentForAHouseThatHasComeDown(GameTestHelper h) {
        ServerPlayer p = atHome(h, "late_neighbor");
        SceneReady.whenTicking(h, h.getLevel(), plot, 2000, () -> {
            OpeningPlayerState state = OpeningSequence.state(p);
            long day = OpeningSequence.currentDay(p.server);
            HouseSavedData.get(p.server).collapse();

            state.setStageForTesting(OpeningStage.ELIGIBLE, day - 1);
            morning(p, day);
            h.assertTrue(!NavidsonPhoto.isRunning(p.getUUID()) && state.stage() == OpeningStage.ELIGIBLE
                            && p.server.overworld().getEntitiesOfClass(DeliveredItemEntity.class, plot).isEmpty(),
                    "nobody lives next door: no photograph is taken and no letter left");

            state.setStageForTesting(OpeningStage.LETTER_DELIVERED, day - 1);
            morning(p, day + 1);
            h.assertTrue(hillarys(p).isEmpty() && state.stage() == OpeningStage.LETTER_DELIVERED, "and no dog is sent to lead them to it");
            h.succeed();
        });
    }
}

package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseBuilder;
import io.github.knaitoe.theoldesthouse.house.HouseLayout;
import io.github.knaitoe.theoldesthouse.house.HouseSavedData;
import io.github.knaitoe.theoldesthouse.labyrinth.LabyrinthBuilder;
import io.github.knaitoe.theoldesthouse.labyrinth.LabyrinthData;
import io.github.knaitoe.theoldesthouse.labyrinth.MotherCollection;
import io.github.knaitoe.theoldesthouse.labyrinth.NovelRooms;
import io.github.knaitoe.theoldesthouse.opening.DeliveredItemEntity;
import io.github.knaitoe.theoldesthouse.opening.Hillary;
import io.github.knaitoe.theoldesthouse.opening.NavidsonPhoto;
import io.github.knaitoe.theoldesthouse.opening.OpeningPlayerState;
import io.github.knaitoe.theoldesthouse.opening.OpeningSequence;
import io.github.knaitoe.theoldesthouse.opening.OpeningStage;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * 0.4.826: what the opening's mornings bring a reader who is at home, and what they do not (docs/OPENING.md). Hillary, killed before her
 * reader has been inside, is on the doorstep again the next morning; and nothing is sent for a House that has come down. 0.4.830: and the
 * House itself, after a reset.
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

    @AfterBatch(batch = "morning_reset")
    public static void resetDone(ServerLevel level) {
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

    /** A morning no one has handled yet: where the world stands in one of its own while a case waits for its ground, the game sees to today's by itself. */
    private static long nextDay(ServerPlayer p) {
        return OpeningSequence.currentDay(p.server) + 1L;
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
            long day = nextDay(p);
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
            long day = nextDay(p);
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

    /**
     * 0.4.830: a House that has been reset comes back the next morning, for a reader who had been inside as well, and where it stood: its
     * halls and stories are carved round that ground, and on any other it had stories with nobody in them. Where somebody has put
     * something of their own since, it does not come, and the opening's status says where and why. After the end it comes back the same way.
     */
    @GameTest(template = "empty", batch = "morning_reset", timeoutTicks = 2400)
    public static void aHouseThatHasBeenResetComesBackWhereItStood(GameTestHelper h) {
        ServerPlayer p = atHome(h, "reset_neighbor");
        SceneReady.whenTicking(h, h.getLevel(), plot, 2000, () -> {
            HouseSavedData house = HouseSavedData.get(p.server);
            ServerLevel world = p.server.overworld();
            BlockPos lot = new BlockPos(1_322_000, 80, 1_322_000);
            BlockPos door = lot.offset(HouseLayout.FRONT_DOOR.x(), HouseLayout.FRONT_DOOR.y(), HouseLayout.FRONT_DOOR.z());
            List<ServerLevel> both = List.of(world, HouseTestLevel.get(p.server));
            HouseLayout.Box site = HouseLayout.SITE;
            // Water before the front door: there it has a jetty, and must find the water again under its own planks.
            both.forEach(level -> {
                for (BlockPos at : BlockPos.betweenClosed(lot.offset(site.x0(), -5, site.z0() - 1), lot.offset(site.x1(), -2, -1))) {
                    level.setBlock(at, (at.getY() - lot.getY() == -5 ? Blocks.STONE : Blocks.WATER).defaultBlockState(), 2 | 16);
                }
                HouseBuilder.build(level, lot);
            });
            BlockPos low = lot.offset(site.x0() - 2, HouseLayout.LOWEST_SUPPORT_Y - 2, site.z0() - 2), high = lot.offset(site.x1() + 2, site.y1() + 2, site.z1() + 2);
            Map<BlockPos, BlockState> first = new HashMap<>();
            BlockPos.betweenClosed(low, high).forEach(at -> first.put(at.immutable(), world.getBlockState(at)));
            h.assertTrue(first.values().stream().anyMatch(state -> state.is(Blocks.LADDER)), "it has its jetty, with a ladder down to the water");
            house.markSpawned(lot);
            LabyrinthData.get(p.server).setBuilt(LabyrinthBuilder.VERSION, lot);
            OpeningPlayerState state = OpeningSequence.state(p);
            long day = OpeningSequence.currentDay(p.server);
            state.setStageForTesting(OpeningStage.LETTER_DELIVERED, day - 2);
            state.setStageForTesting(OpeningStage.HILLARY_ARRIVED, day);
            state.markEntered();

            HouseResetTests.reset(p.server);
            h.assertTrue(!house.isSpawned(), "the reset forgets that it stands");
            world.removeBlock(door.above(4), false);
            morning(p, day + 1);
            h.assertTrue(lot.equals(house.houseOrigin()), "the next morning it stands where it stood: " + house.housePosition());
            List<String> other = first.entrySet().stream().filter(e -> world.getBlockState(e.getKey()) != e.getValue())
                    .map(e -> e.getKey().subtract(lot).toShortString() + " was " + e.getValue() + ", is " + world.getBlockState(e.getKey())).toList();
            h.assertTrue(other.isEmpty(), "whole again, the House it was on its first day: " + other.size() + " blocks are not: " + other.stream().limit(4).toList());

            HouseResetTests.reset(p.server);
            BlockPos chest = lot.offset(15, 1, 10);
            world.setBlock(chest, Blocks.CHEST.defaultBlockState(), 3);
            ((ChestBlockEntity) world.getBlockEntity(chest)).setItem(0, new ItemStack(Items.DIAMOND, 3));
            morning(p, day + 2);
            h.assertTrue(!house.isSpawned() && world.getBlockEntity(chest) instanceof ChestBlockEntity kept && kept.getItem(0).getCount() == 3,
                    "with somebody's things in the old building it does not come over them: " + house.housePosition());
            String told = OpeningSequence.describeProgress(p);
            h.assertTrue(told.contains("1322000"), "and the status says where, and why: " + told);
            ((ChestBlockEntity) world.getBlockEntity(chest)).clearContent();
            world.removeBlock(chest, false);
            morning(p, day + 3);
            h.assertTrue(lot.equals(house.houseOrigin()), "their things taken away, it is back: " + OpeningSequence.describeProgress(p));

            // The end: the lot is cleared, in here and out there, as FinaleController's demolition clears it.
            house.collapse();
            for (BlockPos at : BlockPos.betweenClosed(lot.offset(site.x0(), site.y0(), site.z0()), lot.offset(site.x1(), site.y1(), site.z1()))) {
                int up = at.getY() - lot.getY();
                world.setBlock(at, (up < 0 ? Blocks.DIRT : up == 0 ? Blocks.GRASS_BLOCK : Blocks.AIR).defaultBlockState(), 2 | 16);
                both.getLast().setBlock(at, Blocks.AIR.defaultBlockState(), 2 | 16);
            }
            HouseResetTests.reset(p.server);
            Iterable<BlockPos> hut = BlockPos.betweenClosed(lot.offset(2, 1, 2), lot.offset(6, 4, 2));
            hut.forEach(at -> world.setBlock(at, Blocks.OAK_PLANKS.defaultBlockState(), 2 | 16));
            morning(p, day + 4);
            h.assertTrue(!house.isSpawned() && OpeningSequence.houseSearchSummary().contains("built there"),
                    "nor does it come where somebody has built a house of their own since: " + OpeningSequence.houseSearchSummary());
            hut.forEach(at -> world.setBlock(at, Blocks.AIR.defaultBlockState(), 2 | 16));
            world.setBlock(lot.offset(2, 1, 2), Blocks.TORCH.defaultBlockState(), 2 | 16);
            ServerPlayer q = NativeTestPlayers.survival(h, "reset_sleeper");
            active.players.add(q);
            q.setRespawnPosition(world.dimension(), lot.offset(3, 1, 3), 0.0F, true, false);
            morning(p, day + 5);
            h.assertTrue(!house.isSpawned() && OpeningSequence.houseSearchSummary().contains("sleeps"),
                    "nor over somebody's bed: " + OpeningSequence.houseSearchSummary());
            q.setRespawnPosition(world.dimension(), null, 0.0F, false, false);
            morning(p, day + 6);
            h.assertTrue(lot.equals(house.houseOrigin()) && world.getBlockState(door).getBlock() instanceof DoorBlock,
                    "and from an empty lot it comes back too: " + OpeningSequence.describeProgress(p));
            BlockPos lawn = lot.offset(HouseLayout.AXIS_X, 0, site.z0() + 1);
            h.assertTrue(world.getBlockState(lawn).isAir() && world.getBlockState(lawn.below()).is(Blocks.GRASS_BLOCK) && !world.getBlockState(lot.offset(HouseLayout.AXIS_X, 0, -1)).isAir(),
                    "with its step up from the lawn before it, not down from it: " + world.getBlockState(lawn) + " over " + world.getBlockState(lawn.below()));
            h.succeed();
        });
    }
}

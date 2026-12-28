package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseBetweenRoom;
import io.github.knaitoe.theoldesthouse.house.HouseBuilder;
import io.github.knaitoe.theoldesthouse.house.HouseCalendar;
import io.github.knaitoe.theoldesthouse.house.HouseConfig;
import io.github.knaitoe.theoldesthouse.house.HouseDimensionMirror;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.house.HouseImpossibleHallway;
import io.github.knaitoe.theoldesthouse.house.HouseLabyrinth;
import io.github.knaitoe.theoldesthouse.house.HouseLayout;
import io.github.knaitoe.theoldesthouse.house.HouseMemory;
import io.github.knaitoe.theoldesthouse.house.HouseShiftEffects;
import io.github.knaitoe.theoldesthouse.house.HouseShifts;
import java.util.Map;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.decoration.Painting;
import net.minecraft.world.entity.decoration.PaintingVariants;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.AbstractCandleBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.ChiseledBookShelfBlockEntity;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.Half;
import io.github.knaitoe.theoldesthouse.house.HouseProgression;
import io.github.knaitoe.theoldesthouse.house.HouseRugs;
import io.github.knaitoe.theoldesthouse.house.HouseSavedData;
import io.github.knaitoe.theoldesthouse.house.HouseSoundBridge;
import io.github.knaitoe.theoldesthouse.house.HouseStageManager;
import io.github.knaitoe.theoldesthouse.house.HouseholdFurnitureBlock;
import io.github.knaitoe.theoldesthouse.labyrinth.LabyrinthPlace;
import io.github.knaitoe.theoldesthouse.labyrinth.LabyrinthPlaces;
import io.github.knaitoe.theoldesthouse.labyrinth.WovenRugBlock;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.storage.loot.LootTable;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The House after the first visit: the mod's day count, the rugs, the room
 * between rooms and when the hallway follows.
 */
@GameTestHolder(TheOldestHouse.MOD_ID)
@PrefixGameTestTemplate(false)
public final class HouseProgressionTests {
    private HouseProgressionTests() {
    }

    // ------------------------------------------------------------------
    // Days

    @GameTest(template = "empty")
    public static void calendarCountsDawnsWhateverTheClockDoes(GameTestHelper helper) {
        helper.assertTrue(HouseCalendar.dawnsBetween(13000L, 24000L) == 1L, "sleeping through the night is one dawn");
        helper.assertTrue(HouseCalendar.dawnsBetween(1000L, 13000L) == 0L, "/time set night is not a dawn");
        helper.assertTrue(HouseCalendar.dawnsBetween(13000L, 1000L) == 1L, "/time set day after dark is a dawn");
        helper.assertTrue(HouseCalendar.dawnsBetween(50000L, 13000L) == 0L,
                "setting the clock back to an evening is not a dawn (and never counts days backwards)");
        helper.assertTrue(HouseCalendar.dawnsBetween(0L, 240000L) == 10L, "/time add counts every day it skips");
        helper.assertTrue(HouseCalendar.dawnsBetween(23990L, 24010L) == 1L, "the ordinary passing of midnight into day");
        helper.succeed();
    }

    // ------------------------------------------------------------------
    // Domestic sound continuity

    @GameTest(template = "empty")
    public static void soundBridgeStopsAtTheImpossibleBoundary(GameTestHelper helper) {
        BlockPos origin = new BlockPos(100_000, 64, 100_000);

        BlockPos domestic = origin.offset(
                HouseLayout.AXIS_X,
                2,
                HouseLayout.FRONT_DOOR_Z + 5
        );
        helper.assertTrue(
                HouseSoundBridge.isAudibleDomesticPosition(origin, domestic),
                "ordinary domestic sounds should be audible from outside"
        );

        BlockPos impossibleHall = origin.offset(
                HouseLayout.AXIS_X,
                2,
                HouseImpossibleHallway.START_Z_OFFSET + 8
        );
        helper.assertTrue(
                !HouseSoundBridge.isAudibleDomesticPosition(origin, impossibleHall),
                "the impossible hallway must not leak sound into the Overworld"
        );

        BlockPos exterior = origin.offset(
                HouseLayout.AXIS_X,
                2,
                HouseLayout.FRONT_DOOR_Z - 8
        );
        helper.assertTrue(
                HouseSoundBridge.isAudibleOverworldPosition(origin, exterior),
                "nearby exterior sounds should be audible from inside"
        );

        BlockPos distant = origin.offset(
                HouseLayout.MAX_X + HouseDimensionMirror.VIEW_RADIUS + 20,
                2,
                HouseLayout.CENTER_Z
        );
        helper.assertTrue(
                !HouseSoundBridge.isAudibleOverworldPosition(origin, distant),
                "distant Overworld sounds should not be bridged"
        );

        helper.assertTrue(HouseSoundBridge.bridgedCategory(SoundSource.BLOCKS),
                "ordinary block sounds should bridge");
        helper.assertTrue(HouseSoundBridge.bridgedCategory(SoundSource.NEUTRAL),
                "animal sounds should bridge");
        helper.assertTrue(HouseSoundBridge.bridgedCategory(SoundSource.PLAYERS),
                "nearby player sounds should bridge");
        helper.assertTrue(HouseSoundBridge.bridgedCategory(SoundSource.HOSTILE),
                "hostile mob sounds should bridge");
        helper.assertTrue(!HouseSoundBridge.bridgedCategory(SoundSource.MUSIC),
                "music must remain local presentation");
        helper.assertTrue(!HouseSoundBridge.bridgedCategory(SoundSource.RECORDS),
                "records must not bleed through dimensions");
        helper.assertTrue(!HouseSoundBridge.bridgedCategory(SoundSource.AMBIENT),
                "ambient/cave sound must not expose impossible space");
        helper.succeed();
    }

    /**
     * Neither the room between rooms nor the labyrinth may be heard from the
     * Overworld, nor hear it: the pocket and the stack stand at coordinates
     * the Overworld also has (in its sky, or deep underground), so a sound
     * there must never cross the seam in either direction. Checked for a
     * manor low enough that its stack is above it, and one so high that the
     * stack goes below.
     */
    @GameTest(template = "empty")
    public static void soundBridgeNeverReachesTheRoomOrTheLabyrinth(GameTestHelper helper) {
        for (BlockPos origin : new BlockPos[]{new BlockPos(100_000, 64, 100_000), new BlockPos(100_000, 250, 100_000)}) {
            BlockPos pocket = HouseBetweenRoom.pocketOrigin(origin);
            BlockPos room = pocket.offset(9, 2, 20);
            BlockPos copiedHall = pocket.offset(16, 2, 20);
            BlockPos stackBase = LabyrinthPlaces.base(origin, LabyrinthPlace.JUNCTION);
            helper.assertTrue(stackBase != null, "the labyrinth's first place fits somewhere for a manor at y=" + origin.getY());
            BlockPos stack = stackBase.offset(0, 2, 4);
            helper.assertTrue(LabyrinthPlaces.isInStack(origin, stack), "the sample position is in the stack");
            if (origin.getY() > 200) {
                helper.assertTrue(stack.getY() < origin.getY(), "a manor this high has its labyrinth below it");
            }
            for (BlockPos sealed : new BlockPos[]{room, copiedHall, stack}) {
                helper.assertTrue(!HouseSoundBridge.isAudibleDomesticPosition(origin, sealed),
                        "nothing at " + sealed.subtract(origin) + " from the manor may be heard outside it");
                helper.assertTrue(!HouseSoundBridge.isAudibleOverworldPosition(origin, sealed),
                        "no Overworld sound at " + sealed.subtract(origin) + " from the manor may be heard inside it");
            }
        }
        helper.succeed();
    }

    // ------------------------------------------------------------------
    // The rugs

    @GameTest(template = "empty")
    public static void rugsTradeColoursButPlayerCarpetStays(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        // Well away from other tests' blocks.
        BlockPos origin = helper.absolutePos(BlockPos.ZERO).offset(160, 4, 0);
        for (HouseRugs.Rug rug : HouseRugs.SHIFTING) {
            for (int x = rug.x0(); x <= rug.x1(); x++) {
                for (int z = rug.z0(); z <= rug.z1(); z++) {
                    // Carpet needs something under it, or its neighbours' updates pop it off.
                    level.setBlock(origin.offset(x, rug.y() - 1, z), Blocks.OAK_PLANKS.defaultBlockState(), Block.UPDATE_CLIENTS);
                    level.setBlock(origin.offset(x, rug.y(), z), rug.authoredBlock().defaultBlockState(), Block.UPDATE_CLIENTS);
                }
            }
        }
        HouseRugs.Rug bedroom = HouseRugs.PRINCIPAL_BEDROOM;
        BlockPos players = origin.offset(bedroom.x0(), bedroom.y(), bedroom.z0());
        level.setBlock(players, Blocks.YELLOW_CARPET.defaultBlockState(), Block.UPDATE_CLIENTS);

        int changed = HouseRugs.shift(level, origin);

        helper.assertTrue(level.getBlockState(players).is(Blocks.YELLOW_CARPET), "a player's carpet should stay as it is");
        for (HouseRugs.Rug rug : HouseRugs.SHIFTING) {
            helper.assertTrue(rug.authoredBlock() != rug.shiftedBlock(), rug.room() + " should change colour");
            BlockPos far = origin.offset(rug.x1(), rug.y(), rug.z1());
            helper.assertTrue(level.getBlockState(far).is(rug.shiftedBlock()),
                    rug.room() + " should now be " + rug.shiftedBlock() + ", was " + level.getBlockState(far));
        }
        helper.assertTrue(HouseRugs.GREAT_ROOM.shiftedBlock() != HouseRugs.GREAT_ROOM.authoredBlock()
                        && HouseRugs.PRINCIPAL_BEDROOM.shiftedBlock() != HouseRugs.PRINCIPAL_BEDROOM.authoredBlock(),
                "each rug keeps its pattern but changes to its paired palette");
        helper.assertTrue(changed > 0, "some carpet should have changed");
        helper.succeed();
    }

    /** 0.4.827: the great room has one rug with a border round it, not twelve small ones, and it is still one rug in its other colors. */
    @GameTest(template = "empty", timeoutTicks = 2400)
    public static void theGreatRoomsRugIsOneRug(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        // In a column of its own: a manor beside the one HouseStructureTests builds puts its cellar in that one's yard, or not, as the cases' places fall out.
        BlockPos origin = helper.absolutePos(BlockPos.ZERO).offset(300, 8, 148);
        HouseBuilder.build(level, origin);
        bordered(helper, level, origin, HouseRugs.GREAT_ROOM, false);
        HouseRugs.shift(level, origin);
        bordered(helper, level, origin, HouseRugs.GREAT_ROOM, true);
        helper.succeed();
    }

    /** 0.4.850: so are the study's and the bedrooms', and the study's carries on under the armchair and the barrel that stand on it. */
    @GameTest(template = "empty", timeoutTicks = 2400)
    public static void theRugsOfTheStudyAndTheBedroomsAreOneRugEach(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos origin = helper.absolutePos(BlockPos.ZERO).offset(420, 8, 148);
        HouseBuilder.build(level, origin);
        for (HouseRugs.Rug rug : HouseRugs.SHIFTING) {
            bordered(helper, level, origin, rug, false);
        }
        HouseRugs.shift(level, origin);
        for (HouseRugs.Rug rug : HouseRugs.SHIFTING) {
            bordered(helper, level, origin, rug, true);
        }
        helper.succeed();
    }

    /**
     * 0.4.850: a House set down with older rugs gets the woven ones when its world is next opened, once, in whichever colors they lie by
     * then. What a player has laid or taken up there stays as they left it, and so does a carpet on the lawn behind the hall.
     */
    @GameTest(template = "empty", timeoutTicks = 2400)
    public static void aHouseFromBeforeIsGivenItsRugs(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos origin = helper.absolutePos(BlockPos.ZERO).offset(540, 8, 148);
        int keep = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
        HouseBuilder.build(level, origin);
        HouseBuilder.revealImpossibleDoor(level, origin);
        HouseImpossibleHallway.build(level, origin);

        // As it was set down before: wool for the runners, and rugs of middle pieces over bare boards.
        for (HouseRugs.Runner runner : HouseRugs.RUNNERS) {
            for (int x = runner.x0(); x <= runner.x1(); x++) {
                for (int z = runner.z0(); z <= runner.z1(); z++) {
                    level.setBlock(origin.offset(x, runner.y(), z), runner.before().defaultBlockState(), keep);
                }
            }
        }
        int axis = HouseLayout.AXIS_X;
        for (int z = HouseImpossibleHallway.START_Z_OFFSET; z < HouseImpossibleHallway.END_Z_OFFSET; z++) {
            level.setBlock(origin.offset(axis, 1, z), Blocks.RED_CARPET.defaultBlockState(), keep);
        }
        for (HouseRugs.Rug rug : HouseRugs.SHIFTING) {
            // The bedroom's has traded its colors since.
            Block lies = rug == HouseRugs.PRINCIPAL_BEDROOM ? rug.shiftedBlock() : rug.authoredBlock();
            for (int x = rug.x0(); x <= rug.x1(); x++) {
                for (int z = rug.z0(); z <= rug.z1(); z++) {
                    BlockPos at = origin.offset(x, rug.y(), z);
                    if (level.getBlockState(at).is(rug.authoredBlock())) {
                        level.setBlock(at, lies.defaultBlockState(), keep);
                    } else if (rug == HouseRugs.STUDY) {
                        level.setBlock(at.below(), Blocks.OAK_PLANKS.defaultBlockState(), keep);
                    }
                }
            }
        }
        BlockPos laid = origin.offset(axis, 7, 9);
        BlockPos taken = origin.offset(axis, 7, 12);
        level.setBlock(laid, Blocks.YELLOW_CARPET.defaultBlockState(), keep);
        level.setBlock(taken, Blocks.AIR.defaultBlockState(), keep);

        var registries = level.registryAccess();
        HouseSavedData set = new HouseSavedData();
        set.markSpawned(origin);
        set.markInteriorInitialized();
        set.markImpossibleDoorRevealed();
        CompoundTag tag = set.save(new CompoundTag(), registries);
        tag.remove("RugLayout");

        // In the Overworld there is a yard behind the hall, and what lies on it is nobody's but whoever laid it there.
        HouseRugs.renewOnce(HouseSavedData.load(tag, registries), null, level);
        renewed(helper, level, origin, laid, taken);
        helper.assertTrue(level.getBlockState(origin.offset(axis, 1, HouseLayout.THRESHOLD_Z + 4)).is(Blocks.RED_CARPET),
                "a red carpet on the lawn stays, was " + level.getBlockState(origin.offset(axis, 1, HouseLayout.THRESHOLD_Z + 4)));

        // In the House dimension the hallway is behind it.
        HouseSavedData data = HouseSavedData.load(tag, registries);
        HouseRugs.renewOnce(data, level, level);
        renewed(helper, level, origin, laid, taken);
        for (int z = HouseImpossibleHallway.START_Z_OFFSET; z < HouseImpossibleHallway.END_Z_OFFSET; z++) {
            helper.assertTrue(level.getBlockState(origin.offset(axis, 1, z)) == HouseRugs.goingOn(),
                    "the hallway's runner at z " + z + " is the hall's, was " + level.getBlockState(origin.offset(axis, 1, z)));
        }

        // Once: a strip of red wool somebody lays down there afterward is theirs, and so it is in a House set down with these rugs.
        level.setBlock(laid, Blocks.RED_CARPET.defaultBlockState(), keep);
        HouseRugs.renewOnce(HouseSavedData.load(data.save(new CompoundTag(), registries), registries), level, level);
        HouseRugs.renewOnce(set, level, level);
        helper.assertTrue(level.getBlockState(laid).is(Blocks.RED_CARPET), "a House is given its rugs once, but " + level.getBlockState(laid) + " has taken a player's place");
        helper.succeed();
    }

    /**
     * 0.4.850: the study's rug runs on under the House's own armchair and barrel. What a player has set on the boards since, where they took a
     * piece of the rug up, goes on standing on boards. The first Houses had stairs of dark oak for the armchair.
     */
    @GameTest(template = "empty")
    public static void theStudysRugRunsOnUnderTheHousesOwnThingsOnly(GameTestHelper helper) {
        BlockPos origin = helper.absolutePos(BlockPos.ZERO).offset(700, 8, 148);
        theHousesOwnThingsOnly(helper, origin, HouseholdFurnitureBlock.state(HouseholdFurnitureBlock.Kind.GREEN_ARMCHAIR, Direction.SOUTH));
        theHousesOwnThingsOnly(helper, origin.south(40), Blocks.DARK_OAK_STAIRS.defaultBlockState());
        helper.succeed();
    }

    private static void theHousesOwnThingsOnly(GameTestHelper helper, BlockPos origin, BlockState armchair) {
        ServerLevel level = helper.getLevel();
        HouseRugs.Rug rug = HouseRugs.STUDY;
        int keep = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
        for (int x = rug.x0(); x <= rug.x1(); x++) {
            for (int z = rug.z0(); z <= rug.z1(); z++) {
                level.setBlock(origin.offset(x, rug.y() - 1, z), Blocks.OAK_PLANKS.defaultBlockState(), keep);
                level.setBlock(origin.offset(x, rug.y(), z), rug.authoredBlock().defaultBlockState(), keep);
            }
        }
        Map<BlockPos, BlockState> own = Map.of(new BlockPos(6, 1, 22), armchair, new BlockPos(8, 1, 22), Blocks.BARREL.defaultBlockState());
        Map<BlockPos, BlockState> players = Map.of(new BlockPos(5, 1, 21), Blocks.FLOWER_POT.defaultBlockState(), new BlockPos(7, 1, 23), armchair,
                new BlockPos(8, 1, 21), Blocks.BARREL.defaultBlockState());
        own.forEach((at, state) -> level.setBlock(origin.offset(at), state, keep));
        players.forEach((at, state) -> level.setBlock(origin.offset(at), state, keep));

        var registries = level.registryAccess();
        HouseSavedData set = new HouseSavedData();
        set.markSpawned(origin);
        CompoundTag tag = set.save(new CompoundTag(), registries);
        tag.remove("RugLayout");
        HouseRugs.renewOnce(HouseSavedData.load(tag, registries), null, level);

        own.forEach((at, state) -> helper.assertTrue(level.getBlockState(origin.offset(at)) == state && level.getBlockState(origin.offset(at).below()) == rug.under(false, at.getX(), at.getZ()),
                "the rug runs on under the House's own " + state + ", there is " + level.getBlockState(origin.offset(at).below())));
        players.forEach((at, state) -> helper.assertTrue(level.getBlockState(origin.offset(at)) == state && level.getBlockState(origin.offset(at).below()).is(Blocks.OAK_PLANKS),
                "a player's " + state + " at " + at.toShortString() + " stands on the boards it was set on, there is " + level.getBlockState(origin.offset(at).below())));
    }

    /** All of a House's rugs lie as they are set down now, but for the two places a player has had their hands on. */
    private static void renewed(GameTestHelper helper, ServerLevel level, BlockPos origin, BlockPos laid, BlockPos taken) {
        for (HouseRugs.Runner runner : HouseRugs.RUNNERS) {
            for (int x = runner.x0(); x <= runner.x1(); x++) {
                for (int z = runner.z0(); z <= runner.z1(); z++) {
                    BlockPos at = origin.offset(x, runner.y(), z);
                    helper.assertTrue(at.equals(laid) || at.equals(taken) || level.getBlockState(at) == runner.laid(x, z),
                            "the " + runner.room() + "'s rug is woven at " + x + "," + z + ", was " + level.getBlockState(at));
                }
            }
        }
        helper.assertTrue(level.getBlockState(laid).is(Blocks.YELLOW_CARPET), "a player's own carpet stays, was " + level.getBlockState(laid));
        helper.assertTrue(level.getBlockState(taken).isAir(), "what a player took up stays up, was " + level.getBlockState(taken));
        for (HouseRugs.Rug rug : HouseRugs.SHIFTING) {
            bordered(helper, level, origin, rug, rug == HouseRugs.PRINCIPAL_BEDROOM);
        }
    }

    /** 0.4.850: the hallway goes on with the runner of the hall, bound along its sides, without an end anywhere on the way. */
    @GameTest(template = "empty")
    public static void theHallwayGoesOnWithTheHallsRunner(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos origin = helper.absolutePos(BlockPos.ZERO).offset(660, 8, 148);
        HouseImpossibleHallway.build(level, origin);
        BlockState last = HouseRugs.HALL.laid(HouseLayout.AXIS_X, HouseLayout.THRESHOLD_Z - 1);
        helper.assertTrue(last == HouseRugs.goingOn(), "the runner of the hall has no end at the wall: " + last);
        for (int z = HouseImpossibleHallway.START_Z_OFFSET; z < HouseImpossibleHallway.END_Z_OFFSET; z++) {
            BlockState state = level.getBlockState(origin.offset(HouseLayout.AXIS_X, 1, z));
            helper.assertTrue(state == last, "the runner at z " + z + " of the hallway is the hall's, was " + state);
        }
        helper.succeed();
    }

    private static void bordered(GameTestHelper helper, ServerLevel level, BlockPos origin, HouseRugs.Rug rug, boolean changed) {
        Block carpet = changed ? rug.shiftedBlock() : rug.authoredBlock();
        int laid = 0;
        for (int x = rug.x0(); x <= rug.x1(); x++) {
            for (int z = rug.z0(); z <= rug.z1(); z++) {
                BlockState state = level.getBlockState(origin.offset(x, rug.y(), z));
                helper.assertTrue(!state.isAir(), "The rug of the " + rug.room() + " has a hole at " + x + "," + z);
                if (!state.is(carpet)) {
                    // Something stands there. The study's rug carries on under it.
                    BlockState under = level.getBlockState(origin.offset(x, rug.y() - 1, z));
                    helper.assertTrue(rug.under(changed, x, z) == null || under == rug.under(changed, x, z),
                            "The rug of the " + rug.room() + " carries on under " + state + " at " + x + "," + z + ", but there is " + under);
                    continue;
                }
                laid++;
                String side = z == rug.z0() ? "north" : z == rug.z1() ? "south" : "";
                String end = x == rug.x0() ? "west" : x == rug.x1() ? "east" : "";
                String meant = side.isEmpty() && end.isEmpty() ? "center" : side + (side.isEmpty() || end.isEmpty() ? "" : "_") + end;
                String rim = state.getProperties().stream().filter(p -> p.getName().equals("rim")).map(p -> state.getValue(p).toString().toLowerCase(java.util.Locale.ROOT)).findFirst().orElse("no border at all");
                helper.assertTrue(rim.equals(meant), "The " + rug.room() + "'s rug: the piece at " + x + "," + z + " is its " + meant + ", and is laid with " + rim);
            }
        }
        helper.assertTrue(laid >= 6, "The rug of the " + rug.room() + " is laid: " + laid + " pieces of " + carpet);
    }

    // ------------------------------------------------------------------
    // Outdated layouts

    @GameTest(template = "empty")
    public static void anOutdatedLayoutStandsTheHouseDown(GameTestHelper helper) {
        BlockPos origin = new BlockPos(100_000, 64, 100_000);
        HouseSavedData current = new HouseSavedData();
        current.markSpawned(origin);
        helper.assertTrue(!current.isOutdated() && origin.equals(current.houseOrigin()),
                "a House in this build's layout is live");

        CompoundTag tag = current.save(new CompoundTag(), helper.getLevel().registryAccess());
        tag.putInt("LayoutVersion", HouseLayout.LAYOUT_VERSION - 1);
        HouseSavedData old = HouseSavedData.load(tag, helper.getLevel().registryAccess());
        helper.assertTrue(old.isOutdated(), "a House saved with an older layout is outdated");
        helper.assertTrue(old.houseOrigin() == null,
                "every mechanism starts from houseOrigin(), so an outdated House must have none");
        helper.assertTrue(old.housePosition().filter(origin::equals).isPresent(),
                "status and reset still know where it stands");

        MinecraftServer server = helper.getLevel().getServer();
        helper.assertTrue(!HouseBetweenRoom.arm(server, old), "the room between rooms cannot be armed in it");
        HouseStageManager.revealHallway(server, old);
        helper.assertTrue(!old.isImpossibleDoorRevealed(), "the hallway cannot open in it");

        helper.assertTrue(!new HouseSavedData().isOutdated(), "a House that has not spawned is not outdated");
        helper.succeed();
    }

    // ------------------------------------------------------------------
    // Timing

    @GameTest(template = "empty")
    public static void roomChanceRisesAndTheHallwayFollows(GameTestHelper helper) {
        HouseSavedData data = new HouseSavedData();
        data.markSpawned(new BlockPos(100_000, 64, 100_000));

        helper.assertTrue(HouseProgression.roomChance(data, 5) == -1, "no room before anyone has visited");
        helper.assertTrue(!HouseProgression.isRugShiftDue(data), "no rugs before anyone has visited");

        data.incrementVisitCount();
        data.setHouseAge(100);
        helper.assertTrue(!HouseProgression.isRugShiftDue(data),
                "the rugs must never change merely because enough mornings passed");
        data.setHouseAge(1);
        data.markSleptInManor();
        helper.assertTrue(HouseProgression.isRugShiftDue(data), "a night in the manor shifts the rugs");
        helper.assertTrue(HouseProgression.roomChance(data, 5) == -1, "no room before the rugs");

        data.markRugsShifted();
        int first = Math.max(
                HouseConfig.ROOM_FIRST_AGE.getAsInt(),
                data.rugsShiftedAge() + HouseConfig.ROOM_MIN_MORNINGS_AFTER_RUGS.getAsInt()
        );
        helper.assertTrue(HouseConfig.ROOM_MIN_MORNINGS_AFTER_RUGS.getAsInt() >= 2,
                "the first impossible room needs at least two quiet House mornings after the rugs");
        int base = HouseConfig.ROOM_BASE_CHANCE.getAsInt();
        int step = HouseConfig.ROOM_CHANCE_STEP.getAsInt();
        helper.assertTrue(HouseProgression.roomChance(data, first - 1) == -1, "the room waits for House morning " + first);
        helper.assertTrue(HouseProgression.roomChance(data, first) == Math.min(100, base),
                "first eligible morning: the first chance");
        data.noteRoomMissedMorning();
        helper.assertTrue(HouseProgression.roomChance(data, first + 1) == Math.min(100, base + step),
                "each missed morning raises the chance");
        data.noteRoomMissedMorning();
        helper.assertTrue(HouseProgression.roomChance(data, first + 2) == 100 || base + 2 * step < 100,
                "by default the third eligible morning is certain");

        data.setHouseAge(3);
        data.markRoomArmed();
        helper.assertTrue(HouseProgression.roomChance(data, 4) == -1, "only one room");
        helper.assertTrue(!data.isRoomRevealed(), "armed, it waits for nobody to be looking");

        int shiftBase = HouseConfig.SHIFT_BASE_CHANCE.getAsInt();
        int shiftStep = HouseConfig.SHIFT_CHANCE_STEP.getAsInt();
        helper.assertTrue(HouseShifts.chance(data) == Math.min(100, shiftBase), "subtle changes start after the rugs");
        data.noteShiftDryMorning();
        helper.assertTrue(HouseShifts.chance(data) == Math.min(100, shiftBase + shiftStep), "quiet mornings raise the chance");

        int needed = HouseConfig.SHIFTS_BEFORE_HALLWAY.getAsInt();
        for (int i = 0; i < needed; i++) {
            helper.assertTrue(HouseProgression.hallwayChance(data) == -1, "the hallway waits for subtle changes (" + i + " so far)");
            data.recordShift("candles");
        }
        data.markRoomRevealed();
        helper.assertTrue(HouseProgression.hallwayChance(data) == -1, "and for someone to go through the room");
        data.markRoomTraversed();
        helper.assertTrue(HouseShifts.chance(data) == Math.min(100, shiftBase), "a change resets the quiet mornings");
        int hallBase = HouseConfig.HALLWAY_BASE_CHANCE.getAsInt();
        int hallStep = HouseConfig.HALLWAY_CHANCE_STEP.getAsInt();
        helper.assertTrue(HouseProgression.hallwayChance(data) == Math.min(100, hallBase),
                "after enough changes, the hallway's heavier roll begins");
        data.noteHallwayMissedMorning();
        helper.assertTrue(HouseProgression.hallwayChance(data) == Math.min(100, hallBase + hallStep),
                "and rises each morning it stays shut");

        data.markImpossibleDoorRevealed();
        helper.assertTrue(HouseProgression.hallwayChance(data) == -1, "only one hallway");
        helper.assertTrue(HouseShifts.chance(data) == Math.min(100, HouseConfig.SHIFT_BASE_CHANCE_AFTER_HALLWAY.getAsInt()),
                "changes carry on after the hallway, at their own rate");

        data.recordShift(HouseShifts.Shift.DEEPER_HALL.id());
        helper.assertTrue(!HouseShifts.weightedOrder(data, RandomSource.create(7)).contains(HouseShifts.Shift.DEEPER_HALL),
                "the hall only deepens once");
        helper.assertTrue(HouseShifts.weightedOrder(data, RandomSource.create(7)).contains(HouseShifts.Shift.CANDLES),
                "candles can happen again");
        helper.succeed();
    }

    // ------------------------------------------------------------------
    // Subtle changes, on hand-built furniture at the right house positions

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void subtleChangesRearrangeWhatNobodyIsWatching(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        // Far from every other test: the effects search the whole house envelope.
        BlockPos origin = helper.absolutePos(BlockPos.ZERO).offset(420, 4, 420);
        HouseSavedData data = new HouseSavedData();
        data.markSpawned(origin);
        HouseShiftEffects.Context ctx = new HouseShiftEffects.Context(null, data, level, level, origin, RandomSource.create(42));
        int keep = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

        // Candles.
        level.setBlock(origin.offset(5, 1, 5), Blocks.STONE.defaultBlockState(), keep);
        level.setBlock(origin.offset(5, 2, 5), Blocks.CANDLE.defaultBlockState(), keep);
        helper.assertTrue(HouseShiftEffects.candles(ctx) != null, "a candle should light");
        helper.assertTrue(level.getBlockState(origin.offset(5, 2, 5)).getValue(AbstractCandleBlock.LIT), "the candle is lit");

        // A chair at the great-room table turns towards the front door.
        level.setBlock(origin.offset(4, 1, 5), Blocks.DARK_OAK_STAIRS.defaultBlockState()
                .setValue(StairBlock.FACING, Direction.NORTH).setValue(StairBlock.HALF, Half.BOTTOM), keep);
        helper.assertTrue(HouseShiftEffects.chairs(ctx) != null, "a chair should turn");
        helper.assertTrue(level.getBlockState(origin.offset(4, 1, 5)).getValue(StairBlock.FACING) == Direction.WEST,
                "it turns its back on the front door, to face it");

        // A door changes hinge.
        level.setBlock(origin.offset(13, 0, 20), Blocks.STONE.defaultBlockState(), keep);
        BlockState door = Blocks.SPRUCE_DOOR.defaultBlockState()
                .setValue(DoorBlock.FACING, Direction.EAST).setValue(DoorBlock.HINGE, DoorHingeSide.LEFT);
        level.setBlock(origin.offset(13, 1, 20), door.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER), keep);
        level.setBlock(origin.offset(13, 2, 20), door.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER), keep);
        helper.assertTrue(HouseShiftEffects.doors(ctx) != null, "a door should change");
        helper.assertTrue(level.getBlockState(origin.offset(13, 1, 20)).getValue(DoorBlock.HINGE) == DoorHingeSide.RIGHT
                        && level.getBlockState(origin.offset(13, 2, 20)).getValue(DoorBlock.HINGE) == DoorHingeSide.RIGHT,
                "both halves hang from the other side");

        // A note on the literary bedroom's shelf.
        level.setBlock(origin.offset(1, 7, 13), Blocks.CHISELED_BOOKSHELF.defaultBlockState(), keep);
        helper.assertTrue(HouseShiftEffects.notes(ctx) != null, "a note should appear");
        helper.assertTrue(level.getBlockEntity(origin.offset(1, 7, 13)) instanceof ChiseledBookShelfBlockEntity shelf
                && shelf.getItem(0).is(Items.WRITTEN_BOOK), "the note is on the shelf");
        helper.assertTrue(data.isNoteWritten(0), "the first note is used up");

        // The guest bed in the loft changes colour.
        level.setBlock(origin.offset(24, 6, 10), Blocks.STONE.defaultBlockState(), keep);
        level.setBlock(origin.offset(25, 6, 10), Blocks.STONE.defaultBlockState(), keep);
        BlockState bed = Blocks.RED_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.EAST);
        level.setBlock(origin.offset(24, 7, 10), bed.setValue(BedBlock.PART, BedPart.FOOT), keep);
        level.setBlock(origin.offset(25, 7, 10), bed.setValue(BedBlock.PART, BedPart.HEAD), keep);
        helper.assertTrue(HouseShiftEffects.guestBed(ctx) != null, "a bed should change colour");
        helper.assertTrue(level.getBlockState(origin.offset(24, 7, 10)).is(Blocks.BROWN_BED)
                        && level.getBlockState(origin.offset(25, 7, 10)).is(Blocks.BROWN_BED),
                "both halves of the red bed are now brown");

        // The end of the hall moves back a block.
        int z = HouseLayout.THRESHOLD_Z;
        for (int x = HouseLayout.HALL_MIN_X - 1; x <= HouseLayout.HALL_MAX_X + 1; x++) {
            for (int y = 0; y <= 6; y++) {
                level.setBlock(origin.offset(x, y, z), Blocks.WHITE_TERRACOTTA.defaultBlockState(), keep);
            }
        }
        for (int x = HouseLayout.HALL_MIN_X; x <= HouseLayout.HALL_MAX_X; x++) {
            level.setBlock(origin.offset(x, 0, z - 1), Blocks.SPRUCE_PLANKS.defaultBlockState(), keep);
        }
        level.setBlock(origin.offset(HouseLayout.AXIS_X, 1, z - 1), Blocks.RED_CARPET.defaultBlockState(), keep);
        helper.assertTrue(HouseShiftEffects.deeperHall(ctx) != null, "the hall should deepen");
        helper.assertTrue(level.getBlockState(origin.offset(HouseLayout.AXIS_X, 2, z + 1)).is(Blocks.WHITE_TERRACOTTA),
                "the end wall is a block further back");
        helper.assertTrue(level.getBlockState(origin.offset(HouseLayout.AXIS_X, 1, z)).is(Blocks.RED_CARPET)
                        && level.getBlockState(origin.offset(HouseLayout.AXIS_X, 2, z)).isAir(),
                "and the runner carries on into the extra block");
        helper.assertTrue(HouseShiftEffects.deeperHall(ctx) == null, "only once");

        // Two paintings of a size trade walls, or one moves along.
        level.setBlock(origin.offset(2, 2, 3), Blocks.STONE.defaultBlockState(), keep);
        level.setBlock(origin.offset(6, 2, 3), Blocks.STONE.defaultBlockState(), keep);
        for (int x = 1; x <= 8; x++) {
            level.setBlock(origin.offset(x, 3, 2), Blocks.STONE.defaultBlockState(), keep);
        }
        var variants = level.registryAccess().registryOrThrow(Registries.PAINTING_VARIANT);
        level.addFreshEntity(new Painting(level, origin.offset(3, 3, 3), Direction.SOUTH, variants.getHolderOrThrow(PaintingVariants.KEBAB)));
        level.addFreshEntity(new Painting(level, origin.offset(6, 3, 3), Direction.SOUTH, variants.getHolderOrThrow(PaintingVariants.PLANT)));
        helper.assertTrue(HouseShiftEffects.paintings(ctx) != null, "a painting should change");

        // An upper window lit from outside.
        helper.assertTrue(HouseShiftEffects.window(ctx) != null, "a window should be lit");
        BlockPos light = data.windowLight();
        helper.assertTrue(light != null && level.getBlockState(light).is(Blocks.LIGHT), "an invisible light sits behind it");
        HouseShifts.refreshCache(HouseSavedData.get(level.getServer()));

        // An echo waits for someone across the house.
        helper.assertTrue(HouseShiftEffects.echoes(ctx) != null && data.isEchoPending(), "an echo is pending");
        helper.assertTrue(HouseShiftEffects.echoes(ctx) == null, "one at a time");

        // The house puts back one common thing that was taken, never a tool.
        BlockPos chestPos = origin.offset(10, 1, 9);
        level.setBlock(chestPos, Blocks.CHEST.defaultBlockState(), keep);
        if (!(level.getBlockEntity(chestPos) instanceof ChestBlockEntity chest)) {
            helper.fail("no chest block entity");
            return;
        }
        chest.setItem(0, new ItemStack(Items.BREAD, 3));
        chest.setItem(1, new ItemStack(Items.IRON_SWORD));
        HouseMemory memory = new HouseMemory();
        memory.remember(chestPos, chest);
        chest.setItem(0, ItemStack.EMPTY);
        chest.setItem(1, ItemStack.EMPTY);
        helper.assertTrue(chestPos.equals(memory.restoreOne(level, RandomSource.create(3))), "something comes back");
        helper.assertTrue(chest.getItem(0).is(Items.BREAD) && chest.getItem(0).getCount() == 3, "the bread is back");
        helper.assertTrue(chest.getItem(1).isEmpty(), "the sword is not");
        helper.assertTrue(memory.restoreOne(level, RandomSource.create(3)) == null, "and never the same slot twice");
        helper.succeed();
    }

    // ------------------------------------------------------------------
    // The room between rooms

    /** The room lies between two copies of the study door, seven blocks apart, the study's copy beyond the far one. */
    @GameTest(template = "empty")
    public static void roomBetweenRoomsHasTheStudyDoorAtEachEnd(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pocket = helper.absolutePos(BlockPos.ZERO).offset(160, -2, 40);
        HouseBetweenRoom.buildRoom(level, pocket);
        BlockPos hallSide = pocket.offset(HouseBetweenRoom.REAL_DOOR);
        BlockPos studySide = hallSide.offset(HouseBetweenRoom.STUDY_SHIFT, 0, 0);
        for (BlockPos door : new BlockPos[]{hallSide, studySide}) {
            BlockState lower = level.getBlockState(door);
            BlockState upper = level.getBlockState(door.above());
            helper.assertTrue(lower.getBlock() instanceof DoorBlock && lower.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER
                    && !lower.getValue(DoorBlock.OPEN) && lower.getValue(DoorBlock.FACING) == Direction.EAST,
                    "a shut copy of the study door at " + door);
            helper.assertTrue(upper.getBlock() instanceof DoorBlock && upper.getValue(DoorBlock.HALF) == DoubleBlockHalf.UPPER,
                    "and its upper half");
        }
        helper.assertTrue(level.getBlockState(pocket.offset(9, 0, 20)).isSolid(), "a floor");
        helper.assertTrue(level.getBlockState(pocket.offset(9, 6, 20)).isSolid(), "a ceiling");
        helper.assertTrue(level.getBlockState(pocket.offset(9, 2, 16)).isSolid(), "a north wall");
        helper.assertTrue(level.getBlockState(pocket.offset(9, 2, 24)).isSolid(), "a south wall");
        helper.assertTrue(level.getBlockState(pocket.offset(8, 2, 20)).isAir() && level.getBlockState(pocket.offset(12, 2, 20)).isAir(),
                "a clear way from one door to the other");
        for (int x = 8; x <= 11; x++) {
            for (int z = 19; z <= 21; z++) {
                BlockState rug = level.getBlockState(pocket.offset(x, 1, z));
                helper.assertTrue(rug == WovenRugBlock.piece(WovenRugBlock.Weave.MANOR_HALL, x, z, 8, 19, 11, 21), "a red rug, whole, with a border: " + rug + " at " + x + "," + z);
            }
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void everyRoomLootTableLoads(GameTestHelper helper) {
        for (String name : new String[]{"kitchen", "scullery", "parlour", "study", "basement", "bedroom", "literary", "workshop", "attic"}) {
            ResourceKey<LootTable> key = ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID, "chests/" + name));
            helper.assertTrue(helper.getLevel().getServer().reloadableRegistries().getLootTable(key) != LootTable.EMPTY,
                    "loot table chests/" + name + " should load");
        }
        helper.succeed();
    }

    /** The room is the House's first impossibility, not the labyrinth: beds and every other rule still apply there. */
    @GameTest(template = "empty")
    public static void theRoomIsNotYetTheLabyrinth(GameTestHelper helper) {
        BlockPos origin = new BlockPos(100_000, 64, 100_000);
        BlockPos inRoom = HouseBetweenRoom.pocketOrigin(origin).offset(9, 1, 20);
        helper.assertTrue(HouseBetweenRoom.isInPocket(origin, inRoom.getX() + 0.5D, inRoom.getY(), inRoom.getZ() + 0.5D),
                "the room is in the pocket");
        helper.assertTrue(!HouseLabyrinth.isBeyondThreshold(origin, inRoom), "but not past the labyrinth threshold");
        helper.assertTrue(HouseBetweenRoom.studyDoor(origin).equals(HouseBetweenRoom.hallDoor(origin).offset(HouseBetweenRoom.STUDY_SHIFT, 0, 0)),
                "its far door is the study's copy of the same door");
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "hall_paintings", timeoutTicks = 2400)
    public static void copyingTheHallNeverDoublesItsPaintings(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        // The copied hall extends beyond the empty template. Hold its actual
        // entity sections and keep its walls clear of neighboring test resets.
        BlockPos origin = new BlockPos(608_000, 64, 608_000);
        int dy = HouseBetweenRoom.pocketDy(origin);
        NativeTestChunks chunks = new NativeTestChunks();
        chunks.hold(level, new AABB(origin.offset(-1, -2, -2).getCenter(), origin.offset(30, dy + 9, 16).getCenter()));
        helper.runAfterDelay(399, chunks::close);
        var variants = level.registryAccess().registryOrThrow(Registries.PAINTING_VARIANT);
        AABB pocket = new AABB(origin.offset(13, dy, 5).getCenter(), origin.offset(18, dy + 5, 14).getCenter()).inflate(1.0D);
        long[] start = {-1};
        Painting[] source = {null};

        // Copy again every tick, as if someone kept going through the door,
        // and wait long enough for any doubled painting to pop off its wall.
        helper.succeedWhen(() -> {
            helper.assertTrue(chunks.ready(), "the hall and its copy need loaded native entity sections");
            if (start[0] < 0) {
                level.setBlock(origin.offset(17, 2, 10), Blocks.STONE.defaultBlockState(), Block.UPDATE_CLIENTS);
                level.setBlock(origin.offset(17, 2 + dy, 10), Blocks.STONE.defaultBlockState(), Block.UPDATE_CLIENTS);
                source[0] = new Painting(level, origin.offset(16, 2, 10), Direction.WEST, variants.getHolderOrThrow(PaintingVariants.KEBAB));
                helper.assertTrue(source[0].survives(), "the source painting must have native wall support");
                helper.assertTrue(level.addFreshEntity(source[0]), "the loaded source painting must enter the level");
                start[0] = level.getGameTime();
            }
            helper.assertTrue(source[0].isAlive(), "the real hallway painting must remain attached");
            HouseBetweenRoom.copyPaintings(level, origin);
            int copies = level.getEntitiesOfClass(Painting.class, pocket).size();
            helper.assertTrue(copies == 1, "the copy should hang exactly one painting, had " + copies);
            helper.assertTrue(level.getEntitiesOfClass(ItemEntity.class, pocket.inflate(4.0D)).isEmpty(),
                    "nothing should have dropped off the copied walls");
            helper.assertTrue(level.getGameTime() - start[0] >= 120, "still watching for drops");
            source[0].discard();
            level.getEntitiesOfClass(Painting.class, pocket).forEach(Painting::discard);
            level.setBlock(origin.offset(17, 2, 10), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
            level.setBlock(origin.offset(17, 2 + dy, 10), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
            chunks.close();
        });
    }
}

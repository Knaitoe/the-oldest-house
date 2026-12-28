package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseBetweenRoom;
import io.github.knaitoe.theoldesthouse.house.HouseBetweenRoom.Side;
import io.github.knaitoe.theoldesthouse.house.HouseBuilder;
import io.github.knaitoe.theoldesthouse.house.HouseSavedData;
import io.github.knaitoe.theoldesthouse.house.HouseTransitionEvents;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.AfterBatch;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Several real players at once. Fake players are never ticked and cannot
 * change dimension, so the concurrency cases (two people at one door, one
 * backing out while another is inside, a disconnect mid-crossing) need real
 * ServerPlayers: GameTest mock players, on a connection that goes nowhere.
 * They run in a batch of their own, and every mock player is removed again,
 * after its test and, whatever happened, after the batch.
 *
 * The House's own dimensions do not exist on the test server, so crossings
 * go to the Nether (the transition machinery does not care where it goes),
 * and the room between rooms is built at an out-of-the-way spot in the test
 * level with its own House data, never the shared House.
 *
 * What a mock player is, as probed on this NeoForge: it is in the player list
 * and its level, and the server ticks it as an entity, but it never fires
 * PlayerTickEvent (that comes from the connection's tick, which a mock
 * connection does not get), so tests fire the mod's player tick themselves.
 * Its connection never negotiated the mod's channel, so any payload sent to
 * it straight through PacketDistributor throws; everything goes through
 * HousePackets, which skips it.
 */
@GameTestHolder(TheOldestHouse.MOD_ID)
@PrefixGameTestTemplate(false)
public final class MultiplayerTests {
    private static final String BATCH = "multiplayer";
    private static final List<ServerPlayer> MOCKS = new ArrayList<>();
    private static final NativeTestChunks HELD = new NativeTestChunks();

    private MultiplayerTests() {
    }

    private static ServerPlayer mock(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        MOCKS.add(player);
        return player;
    }

    private static void remove(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server != null && server.getPlayerList().getPlayers().contains(player)) {
            server.getPlayerList().remove(player);
        }
        MOCKS.remove(player);
    }

    @AfterBatch(batch = BATCH)
    public static void removeMockPlayers(ServerLevel level) {
        for (ServerPlayer player : new ArrayList<>(MOCKS)) {
            remove(player);
        }
        for (ServerPlayer player : new ArrayList<>(level.getServer().getPlayerList().getPlayers())) {
            if (player.getGameProfile().getName().equals("GoesInLater")) {
                NativeTestPlayers.remove(player);
            }
        }
        HELD.close();
    }

    /** One of the mod's player ticks, as the server would fire it. */
    private static void tick(ServerPlayer player) {
        HouseTransitionEvents.onPlayerTick(new PlayerTickEvent.Post(player));
    }

    private static boolean near(Vec3 at, double x, double y, double z) {
        return at.distanceToSqr(x, y, z) < 1.0E-4D;
    }

    // ------------------------------------------------------------------
    // Crossings

    @GameTest(template = "empty", batch = BATCH)
    public static void twoPlayersCrossAtTheSameTime(GameTestHelper helper) {
        ServerLevel overworld = helper.getLevel();
        ServerLevel nether = overworld.getServer().getLevel(Level.NETHER);
        ServerPlayer a = mock(helper);
        ServerPlayer b = mock(helper);
        AtomicInteger aHooks = new AtomicInteger();
        AtomicInteger bHooks = new AtomicInteger();
        Vec3 aThere = new Vec3(0.5D, 100.0D, 0.5D);
        Vec3 bThere = new Vec3(4.5D, 100.0D, 0.5D);

        helper.assertTrue(HouseTransitionEvents.beginDoorTransition(a, Level.NETHER, p -> aHooks.incrementAndGet(),
                p -> aHooks.incrementAndGet(), aThere, 0.0F), "a's crossing should be accepted");
        helper.assertTrue(HouseTransitionEvents.beginDoorTransition(b, Level.NETHER, p -> bHooks.incrementAndGet(),
                p -> bHooks.incrementAndGet(), bThere, 90.0F), "b's crossing, in the same tick, should be accepted too");
        tick(a);
        tick(b);
        helper.assertTrue(a.serverLevel() == nether && b.serverLevel() == nether, "both should have crossed");
        helper.assertTrue(!HouseTransitionEvents.isPending(a) && !HouseTransitionEvents.isPending(b), "both crossings are over");
        helper.assertTrue(aHooks.get() == 2 && bHooks.get() == 2, "each crossing ran its own hooks, once each: a=" + aHooks + " b=" + bHooks);
        helper.assertTrue(near(a.position(), aThere.x, aThere.y, aThere.z) && near(b.position(), bThere.x, bThere.y, bThere.z),
                "each arrived at its own place: a=" + a.position() + " b=" + b.position());

        // And back, both at once, ticked the other way round.
        Vec3 home = Vec3.atBottomCenterOf(helper.absolutePos(BlockPos.ZERO).offset(700, 2, 0));
        HouseTransitionEvents.beginDoorTransition(a, Level.OVERWORLD, null, null, home, 0.0F);
        HouseTransitionEvents.beginDoorTransition(b, Level.OVERWORLD, null, null, home.add(2.0D, 0.0D, 0.0D), 0.0F);
        tick(b);
        tick(a);
        helper.assertTrue(a.serverLevel() == overworld && b.serverLevel() == overworld, "both should be back");
        remove(a);
        remove(b);
        helper.succeed();
    }

    @GameTest(template = "empty", batch = BATCH)
    public static void aDisconnectMidCrossingLeavesTheOtherAlone(GameTestHelper helper) {
        ServerLevel overworld = helper.getLevel();
        ServerLevel nether = overworld.getServer().getLevel(Level.NETHER);
        ServerPlayer gone = mock(helper);
        ServerPlayer stays = mock(helper);
        AtomicInteger goneHooks = new AtomicInteger();
        HouseTransitionEvents.beginDoorTransition(gone, Level.NETHER, p -> goneHooks.incrementAndGet(),
                p -> goneHooks.incrementAndGet(), new Vec3(8.5D, 100.0D, 0.5D), 0.0F);
        HouseTransitionEvents.beginDoorTransition(stays, Level.NETHER, null, null, new Vec3(12.5D, 100.0D, 0.5D), 0.0F);

        // Gone before the crossing's tick: the connection drops.
        remove(gone);
        boolean forgottenAtLogout = !HouseTransitionEvents.isPending(gone);
        tick(gone);
        tick(stays);
        helper.assertTrue(!HouseTransitionEvents.isPending(gone), "a departed player's crossing is forgotten (at logout: " + forgottenAtLogout + ")");
        helper.assertTrue(goneHooks.get() == 0, "and none of its hooks ran");
        helper.assertTrue(gone.serverLevel() == overworld, "and they were not moved");
        helper.assertTrue(stays.serverLevel() == nether && !HouseTransitionEvents.isPending(stays), "the other player crossed regardless");
        remove(stays);
        helper.succeed();
    }

    // ------------------------------------------------------------------
    // The room between rooms, with two people in it

    @GameTest(template = "empty", batch = BATCH, timeoutTicks = 200)
    public static void backingOutNeverShutsTheRoomOnSomeoneElse(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos origin = helper.absolutePos(BlockPos.ZERO).offset(700, 2, -400);
        HouseSavedData data = new HouseSavedData();
        data.markSpawned(origin);
        data.markRoomArmed();
        BlockPos pocket = HouseBetweenRoom.pocketOrigin(origin);
        int dy = HouseBetweenRoom.pocketDy(origin);
        double floor = origin.getY() + HouseBetweenRoom.REAL_DOOR.getY();
        double doorZ = origin.getZ() + HouseBetweenRoom.REAL_DOOR.getZ() + 0.5D;

        ServerPlayer inside = mock(helper);
        ServerPlayer backsOut = mock(helper);
        // Both in the real hall, just east of the study door.
        inside.teleportTo(origin.getX() + 14.5D, floor, doorZ - 0.3D);
        backsOut.teleportTo(origin.getX() + 14.6D, floor, doorZ + 0.3D);

        HouseBetweenRoom.enter(inside, level, data, origin, Side.HALL);
        helper.assertTrue(Math.abs(inside.getY() - (floor + dy)) < 1.0E-4D, "entering shifts them up into the pocket");
        inside.teleportTo(pocket.getX() + 10.5D, inside.getY(), doorZ);
        helper.assertTrue(HouseBetweenRoom.tickPocket(inside, data, origin), "they are in the room");

        HouseBetweenRoom.enter(backsOut, level, data, origin, Side.HALL);
        backsOut.teleportTo(pocket.getX() + 15.5D, backsOut.getY(), backsOut.getZ());
        HouseBetweenRoom.tickPocket(backsOut, data, origin);
        helper.assertTrue(Math.abs(backsOut.getY() - floor) < 1.0E-4D && Math.abs(backsOut.getX() - (origin.getX() + 15.5D)) < 1.0E-4D,
                "the one who stepped back is in the real hall, where they stepped back to: " + backsOut.position());
        helper.assertTrue(level.getBlockState(HouseBetweenRoom.hallDoor(origin)).getValue(DoorBlock.OPEN),
                "stepping back out must not shut the hall door on the one still in the room");

        inside.teleportTo(pocket.getX() + 6.5D, inside.getY(), doorZ);
        HouseBetweenRoom.tickPocket(inside, data, origin);
        helper.assertTrue(Math.abs(inside.getY() - (floor + dy)) < 1.0E-4D, "in the far doorway they are still in the pocket");
        inside.teleportTo(pocket.getX() + 5.4D, inside.getY(), doorZ);
        HouseBetweenRoom.tickPocket(inside, data, origin);
        helper.assertTrue(Math.abs(inside.getY() - floor) < 1.0E-4D
                        && Math.abs(inside.getX() - (origin.getX() + 5.4D - HouseBetweenRoom.STUDY_SHIFT)) < 1.0E-4D,
                "out the far side they are in the real study, just inside its door: " + inside.position());
        helper.assertTrue(data.isRoomTraversed(), "and that was the room walked through");
        helper.assertTrue(!level.getBlockState(HouseBetweenRoom.hallDoor(origin)).getValue(DoorBlock.OPEN)
                        && !level.getBlockState(HouseBetweenRoom.studyDoor(origin)).getValue(DoorBlock.OPEN),
                "the last one out leaves both of the room's doors shut");
        remove(inside);
        remove(backsOut);
        helper.succeed();
    }

    /**
     * 0.4.850: whoever goes in at the study door is shown the hall and the study as they are at that moment, not as they were on the
     * morning the room was built, and is shown them so before they are moved. A chest set down since stands there too, but only to look
     * at. Nothing is set down in a place where somebody stands, and the room's own doors stay as whoever is in the room needs them.
     */
    @GameTest(template = "empty", batch = BATCH, timeoutTicks = 2400)
    public static void theHallBehindTheStudyDoorIsTheHallAsItIsNow(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos origin = helper.absolutePos(BlockPos.ZERO).offset(1100, 2, -400);
        BlockPos pocket = HouseBetweenRoom.pocketOrigin(origin);
        HELD.hold(level, new AABB(origin.offset(-27, 0, -20).getCenter(), origin.offset(47, 0, 34).getCenter()));
        int quiet = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
        HouseSavedData data = new HouseSavedData();
        ServerPlayer[] who = new ServerPlayer[2];
        helper.startSequence().thenWaitUntil(() -> helper.assertTrue(HELD.ready(), "the House's ground is there")).thenExecute(() -> {
            HouseBuilder.build(level, origin);
            HouseBuilder.revealImpossibleDoor(level, origin);
            data.markSpawned(origin);
            data.markRoomArmed();
            // The first to go in, by whom the room is built. They stay in the hall's copy.
            who[0] = mock(helper);
            who[0].teleportTo(origin.getX() + 16.5D, origin.getY() + 1.0D, origin.getZ() + 12.5D);
            HouseBetweenRoom.enter(who[0], level, data, origin, Side.HALL);

            // Meanwhile, in the manor.
            level.setBlock(origin.offset(14, 1, 15), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.EAST), quiet);
            ((ChestBlockEntity) level.getBlockEntity(origin.offset(14, 1, 15))).setItem(0, new ItemStack(Items.BREAD));
            level.setBlock(origin.offset(16, 2, 15), Blocks.OAK_WALL_SIGN.defaultBlockState().setValue(WallSignBlock.FACING, Direction.WEST), quiet);
            ((SignBlockEntity) level.getBlockEntity(origin.offset(16, 2, 15))).setText(new SignText().setMessage(0, Component.literal("GONE UPSTAIRS")), true);
            level.setBlock(origin.offset(15, 5, 14), Blocks.AIR.defaultBlockState(), quiet);
            level.setBlock(origin.offset(9, 1, 24), Blocks.HAY_BLOCK.defaultBlockState(), quiet);
            level.setBlock(origin.offset(16, 1, 12), Blocks.CRAFTING_TABLE.defaultBlockState(), quiet);
            for (int half = 1; half <= 2; half++) {
                BlockPos end = origin.offset(15, half, 26);
                level.setBlock(end, level.getBlockState(end).setValue(DoorBlock.OPEN, true), quiet);
                BlockPos study = origin.offset(13, half, 20);
                level.setBlock(study, level.getBlockState(study).setValue(DoorBlock.HINGE, DoorHingeSide.RIGHT), quiet);
            }

            who[1] = NativeTestPlayers.survival(helper, "GoesInLater");
            who[1].teleportTo(origin.getX() + 14.6D, origin.getY() + 1.0D, origin.getZ() + 20.8D);
            NativeTestPlayers.flush(who[1]);
            NativeTestPlayers.packets(who[1]);
            HouseBetweenRoom.enter(who[1], level, data, origin, Side.HALL);

            helper.assertTrue(level.getBlockState(pocket.offset(14, 1, 15)).is(Blocks.CHEST), "the chest stands in the hall they are shown: " + level.getBlockState(pocket.offset(14, 1, 15)));
            helper.assertTrue(level.getBlockEntity(pocket.offset(14, 1, 15)) instanceof ChestBlockEntity chest && chest.isEmpty(), "and is only shown: there is nothing in it");
            helper.assertTrue(level.getBlockEntity(pocket.offset(16, 2, 15)) instanceof SignBlockEntity sign && sign.getFrontText().getMessage(0, false).getString().equals("GONE UPSTAIRS"),
                    "the sign says what it says in the hall");
            helper.assertTrue(level.getBlockState(pocket.offset(15, 5, 14)).isAir(), "the lantern somebody took down hangs nowhere: " + level.getBlockState(pocket.offset(15, 5, 14)));
            helper.assertTrue(level.getBlockState(pocket.offset(9 + HouseBetweenRoom.STUDY_SHIFT, 1, 24)).is(Blocks.HAY_BLOCK), "the study they are shown is the study as it is: "
                    + level.getBlockState(pocket.offset(9 + HouseBetweenRoom.STUDY_SHIFT, 1, 24)));
            helper.assertTrue(level.getBlockState(pocket.offset(16, 1, 12)).isAir(), "nothing is set down where the other one stands: " + level.getBlockState(pocket.offset(16, 1, 12)));
            helper.assertTrue(!level.getBlockState(pocket.offset(15, 1, 26)).getValue(DoorBlock.OPEN), "the door at the end of the hall is shut here: nothing is behind it");
            helper.assertTrue(level.getBlockState(HouseBetweenRoom.hallDoor(origin)).getValue(DoorBlock.OPEN)
                    && level.getBlockState(HouseBetweenRoom.hallDoor(origin)).getValue(DoorBlock.HINGE) == DoorHingeSide.LEFT, "with somebody else in there the room's door hangs as it hung");

            // What has changed is told before they are moved.
            NativeTestPlayers.flush(who[1]);
            int told = -1;
            int moved = -1;
            var packets = NativeTestPlayers.packets(who[1]);
            for (int i = 0; i < packets.size(); i++) {
                if (packets.get(i) instanceof ClientboundBlockUpdatePacket update && update.getPos().equals(pocket.offset(14, 1, 15)) && update.getBlockState().is(Blocks.CHEST)) {
                    told = i;
                }
                if (packets.get(i) instanceof ClientboundPlayerPositionPacket) {
                    moved = i;
                }
            }
            helper.assertTrue(told >= 0 && moved > told, "they are told of the chest before they are moved: " + told + ", " + moved);

            // With nobody else in there, the door they come to is hung like the one they clicked.
            remove(who[0]);
            who[1].teleportTo(origin.getX() + 14.6D, origin.getY() + 1.0D, origin.getZ() + 20.8D);
            HouseBetweenRoom.enter(who[1], level, data, origin, Side.HALL);
            helper.assertTrue(level.getBlockState(HouseBetweenRoom.hallDoor(origin)).getValue(DoorBlock.OPEN)
                    && !level.getBlockState(HouseBetweenRoom.studyDoor(origin)).getValue(DoorBlock.OPEN), "the near door opens, and the far one is shut");
            for (BlockPos door : new BlockPos[]{HouseBetweenRoom.hallDoor(origin), HouseBetweenRoom.studyDoor(origin)}) {
                helper.assertTrue(level.getBlockState(door).getValue(DoorBlock.HINGE) == DoorHingeSide.RIGHT && level.getBlockState(door.above()).getValue(DoorBlock.HINGE) == DoorHingeSide.RIGHT,
                        "both of the room's doors hang from the side the study door hangs from: " + level.getBlockState(door));
            }
            helper.assertTrue(level.getBlockState(pocket.offset(16, 1, 12)).is(Blocks.CRAFTING_TABLE), "and with the place free, what stands in the hall stands there: " + level.getBlockState(pocket.offset(16, 1, 12)));
        }).thenSucceed();
    }

    /**
     * 0.4.850: the copies hang in the air over the House, and there is no ground in them. The sand a House stands on, an anvil on its lawn and
     * a pond beside it are only shown up there. None of it falls or runs down on the House, however often somebody goes through.
     */
    @GameTest(template = "empty", batch = BATCH, timeoutTicks = 2400)
    public static void nothingComesDownOutOfTheRoomBetweenTheRooms(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos origin = helper.absolutePos(BlockPos.ZERO).offset(1300, 2, -400);
        BlockPos pocket = HouseBetweenRoom.pocketOrigin(origin);
        HELD.hold(level, new AABB(origin.offset(-27, 0, -20).getCenter(), origin.offset(47, 0, 34).getCenter()));
        int quiet = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
        HouseSavedData data = new HouseSavedData();
        // The ground under the great room, the lawn before the kitchen, and a pond farther out.
        Map<BlockPos, BlockState> loose = Map.of(
                new BlockPos(5, -1, 5), Blocks.SAND.defaultBlockState(),
                new BlockPos(20, 0, -2), Blocks.DRAGON_EGG.defaultBlockState(),
                new BlockPos(22, 0, -5), Blocks.GRAVEL.defaultBlockState(),
                new BlockPos(24, 0, -10), Blocks.WATER.defaultBlockState());
        helper.startSequence().thenWaitUntil(() -> helper.assertTrue(HELD.entityTicking(level, origin.offset(-26, 0, -19), origin.offset(46, 0, 33), origin.offset(20, 0, -5)), "the House's ground is there"))
                .thenExecute(() -> {
                    HouseBuilder.build(level, origin);
                    data.markSpawned(origin);
                    data.markRoomArmed();
                    ServerPlayer first = mock(helper);
                    first.teleportTo(origin.getX() + 14.6D, origin.getY() + 1.0D, origin.getZ() + 20.8D);
                    // The room is built with sand under the House already, and shown the rest at the next time through.
                    level.setBlock(origin.offset(6, -1, 5), Blocks.SAND.defaultBlockState(), quiet);
                    HouseBetweenRoom.enter(first, level, data, origin, Side.HALL);
                    for (var thing : loose.entrySet()) {
                        BlockPos at = origin.offset(thing.getKey());
                        // In the manor each has ground to stand on.
                        level.setBlock(at.below(), Blocks.STONE.defaultBlockState(), quiet);
                        for (Direction side : Direction.Plane.HORIZONTAL) {
                            if (thing.getValue().is(Blocks.WATER)) {
                                level.setBlock(at.relative(side), Blocks.STONE.defaultBlockState(), quiet);
                            }
                        }
                        level.setBlock(at, thing.getValue(), quiet);
                    }
                    first.teleportTo(origin.getX() + 14.6D, origin.getY() + 1.0D, origin.getZ() + 20.8D);
                    HouseBetweenRoom.enter(first, level, data, origin, Side.HALL);
                    remove(first);
                })
                .thenIdle(60)
                .thenExecute(() -> {
                    List<String> down = new ArrayList<>();
                    for (FallingBlockEntity falling : level.getEntitiesOfClass(FallingBlockEntity.class, new AABB(origin).inflate(60, 200, 60))) {
                        down.add(falling.getBlockState().getBlock().getName().getString() + " in the air at " + falling.blockPosition().subtract(origin).toShortString());
                    }
                    for (var thing : loose.entrySet()) {
                        BlockState shown = level.getBlockState(pocket.offset(thing.getKey()));
                        if (shown != thing.getValue()) {
                            down.add("where " + thing.getValue().getBlock().getName().getString() + " is shown there is " + shown);
                        }
                        BlockState under = level.getBlockState(pocket.offset(thing.getKey()).below());
                        if (!under.isAir()) {
                            down.add("under it, " + under);
                        }
                    }
                    if (!level.getBlockState(pocket.offset(6, -1, 5)).is(Blocks.SAND)) {
                        down.add("the sand the room was built with has gone");
                    }
                    helper.assertTrue(down.isEmpty(), "it all stays where it is shown: " + down);
                }).thenSucceed();
    }
}

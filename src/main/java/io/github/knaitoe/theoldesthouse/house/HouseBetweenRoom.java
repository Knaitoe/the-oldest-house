package io.github.knaitoe.theoldesthouse.house;

import io.github.knaitoe.theoldesthouse.network.HousePackets;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.LiteraryCopies;
import io.github.knaitoe.theoldesthouse.labyrinth.WovenRugBlock;
import io.github.knaitoe.theoldesthouse.network.HouseRoomDoorPayload;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.decoration.Painting;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.level.PistonEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * The room between rooms: the first space the manor has no room for.
 *
 * The door between the hall and the study is a door everyone knows. One
 * morning it quietly begins to lead somewhere else first: open it from the
 * hall and there is a small sitting room inside the thickness of a one-block
 * wall, and on its far side another door, and through that the study,
 * exactly where it always was. The same the other way. Nothing is added to
 * the manor; the door itself never changes.
 *
 * The room stands in "the pocket", high above the manor in the House
 * dimension ({@link #pocketDy}). Its east door is the hall-to-study door,
 * directly over the real one, with a copy of the hall in front of it. Its
 * west door stands {@link #STUDY_SHIFT} blocks further west, with a copy of
 * the study, shifted by the same amount, behind it. So:
 *
 * <ul>
 *   <li>Clicking the real door from the hall shifts the player straight up
 *   into the copied hall; the pocket's east door swings open onto the room.</li>
 *   <li>Walking out through the west door into the copied study shifts them
 *   down and back east, into the real study just inside its door.</li>
 *   <li>From the study it is the same in reverse.</li>
 * </ul>
 *
 * The copies are brought up to what the hall and the study look like each time
 * somebody goes in (0.4.850): blocks, signs and paintings, with every cupboard
 * empty. Whoever put a chest beside the door finds it beside the door.
 *
 * Every shift is a relative move within loaded chunks, so position, facing,
 * pitch and momentum carry over and nothing reloads. The real door never
 * opens. Coming out on the other side from the one you went in by counts as
 * having found the room (see {@link HouseSavedData#isRoomTraversed()}).
 *
 * The room is the House's first impossibility, not yet the labyrinth: beds
 * and every other ordinary rule still apply in it.
 *
 * The morning roll only arms the room ({@link #arm}); it is built out of
 * sight then, and starts routing ({@link #activate}) the first time nobody is
 * in or looking at the doorway.
 */
public final class HouseBetweenRoom {
    /** The hall-to-study door's lower half, relative to the manor's origin. */
    public static final BlockPos REAL_DOOR = new BlockPos(13, 1, 20);
    /** How far west the study's copy (and the room's far door) stands from the real study. */
    public static final int STUDY_SHIFT = -7;
    /** The room's inside, relative to the pocket's origin: between the two doors. */
    public static final int ROOM_MIN_X = 7;
    public static final int ROOM_MAX_X = 12;
    public static final int ROOM_MIN_Z = 17;
    public static final int ROOM_MAX_Z = 23;
    public static final int ROOM_MIN_Y = 1;
    public static final int ROOM_MAX_Y = 5;
    /** Layout of the pocket this code builds. An older room is built anew when its world is next opened; the first stood behind a bedroom's door. */
    public static final int LAYOUT = 3;

    /** Walls and floors placed together, with no shape updates to break anything half-built. */
    private static final int BUILD_FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
    private static final int DOOR_CHECK_INTERVAL = 20;
    /** Whoever goes in is told of this many changes in the copies before they are moved. More come with the tick's own updates. */
    private static final int TOLD_AT_ONCE = 512;
    /** How far from its door someone can wander in a copy without going in before being put back. */
    public static final double APPROACH_RADIUS = 6.0D;
    /**
     * How far someone must step back from the door, measured along its
     * normal (the x axis), from the closest they came to it, to count as
     * backing away. Sidestepping along the wall never counts.
     */
    public static final double BACK_OUT_MARGIN = 0.75D;
    /**
     * The planes, in pocket coordinates, that decide everything. The room's
     * inside runs from {@link #STUDY_ROOM_PLANE} to {@link #HALL_ROOM_PLANE}
     * (the room-side faces of the two door blocks). Beyond
     * {@link #HALL_EXIT_PLANE} or {@link #STUDY_EXIT_PLANE} a player is far
     * enough out of a doorway that, put back in the manor, they stand clear
     * of the real door's shut panel (on the study side of its block, x
     * 13.0 to 13.19): 14.0 lands them with their box from 13.7, 5.6 with it
     * up to 12.9.
     */
    public static final double HALL_ROOM_PLANE = REAL_DOOR.getX();
    public static final double STUDY_ROOM_PLANE = REAL_DOOR.getX() + STUDY_SHIFT + 1.0D;
    public static final double HALL_EXIT_PLANE = REAL_DOOR.getX() + 1.0D;
    public static final double STUDY_EXIT_PLANE = REAL_DOOR.getX() + STUDY_SHIFT - 0.4D;
    /** Nobody closer than this to the doorway when it starts routing. */
    private static final double CLEAR_RADIUS = 4.0D;

    /** The pocket's extent, relative to its origin: everything copied or built there. */
    private static final int POCKET_MIN_X = -26;
    private static final int POCKET_MAX_X = 46;
    private static final int POCKET_MIN_Y = -1;
    private static final int POCKET_MAX_Y = 25;
    private static final int POCKET_MIN_Z = -19;
    private static final int POCKET_MAX_Z = 33;

    /** A box of the manor (real, relative to origin) and where its copy goes. {x0, y0, z0, x1, y1, z1, dx}. */
    private static final int[][] COPIES = {
            // What can be seen outside through the windows on the hall side.
            {-3, 0, -18, 30, 24, -2, 0},
            {-18, 0, -2, -1, 24, 13, 0},
            {29, 0, -2, 45, 24, 32, 0},
            // The ground floor on the hall side: the great room, the hall, the kitchen,
            // the stair tower and the scullery, whatever an open doorway shows.
            {0, -1, -1, 28, 7, 14, 0},
            {13, -1, 15, 28, 7, 28, 0},
            // What can be seen through the study's windows, shifted with the study.
            {-18, 0, 13, 0, 24, 32, STUDY_SHIFT},
            // The study itself, with its east wall and the real door in it.
            {0, -1, 15, 13, 7, 27, STUDY_SHIFT},
    };

    public enum Side { HALL, STUDY }

    /** Each player in the pocket, and how they are getting on. */
    private static final Map<UUID, Crossing> CROSSINGS = new HashMap<>();

    private HouseBetweenRoom() {
    }

    // ------------------------------------------------------------------
    // Where the pocket is

    /**
     * How far above the manor the pocket stands: 100 blocks, or less if the
     * House is so high the pocket would not fit under the build limit (the
     * House dimension's is 320).
     */
    public static int pocketDy(BlockPos origin) {
        return Math.max(40, Math.min(100, 320 - 32 - origin.getY()));
    }

    /** The pocket's own origin: the manor's, shifted up. */
    public static BlockPos pocketOrigin(BlockPos origin) {
        return origin.above(pocketDy(origin));
    }

    /** Whether a position (in the House dimension) is anywhere in the pocket: the room or its copies. */
    public static boolean isInPocket(BlockPos origin, double x, double y, double z) {
        BlockPos pocket = pocketOrigin(origin);
        double relX = x - pocket.getX();
        double relY = y - pocket.getY();
        double relZ = z - pocket.getZ();
        return relX >= POCKET_MIN_X && relX < POCKET_MAX_X + 1
                && relY >= POCKET_MIN_Y && relY < POCKET_MAX_Y + 1
                && relZ >= POCKET_MIN_Z && relZ < POCKET_MAX_Z + 1;
    }

    public static BlockPos realDoor(BlockPos origin) {
        return origin.offset(REAL_DOOR);
    }

    /** The pocket's door on the hall side, directly above the real one. */
    public static BlockPos hallDoor(BlockPos origin) {
        return realDoor(origin).above(pocketDy(origin));
    }

    /** The pocket's door on the study side. */
    public static BlockPos studyDoor(BlockPos origin) {
        return hallDoor(origin).offset(STUDY_SHIFT, 0, 0);
    }

    // ------------------------------------------------------------------
    // Appearing

    /**
     * The morning roll: builds the pocket out of sight and arms the door. It
     * starts routing once nobody is looking ({@link #activate}).
     *
     * @return false if the House dimension is missing
     */
    public static boolean arm(MinecraftServer server, HouseSavedData data) {
        BlockPos origin = data.houseOrigin();
        if (!data.isSpawned() || origin == null) {
            return false;
        }
        ServerLevel interior = HouseInteriorInitializer.ensureInitialized(server, data);
        if (interior == null) {
            return false;
        }
        buildPocket(interior, data, origin);
        data.markRoomArmed();
        TheOldestHouse.LOGGER.info("The room between rooms is ready behind the study door (perceived age {}); it opens once nobody is looking.",
                data.houseAge());
        return true;
    }

    /**
     * The door starts leading through the room. It is shut first, quietly,
     * if someone left it open; nothing else in the manor changes.
     */
    public static boolean activate(MinecraftServer server, HouseSavedData data) {
        BlockPos origin = data.houseOrigin();
        ServerLevel interior = server.getLevel(HouseDimensions.INTERIOR);
        if (origin == null || interior == null || !data.isRoomArmed()) {
            return false;
        }
        if (data.roomLayout() < LAYOUT) {
            buildPocket(interior, data, origin);
        }
        for (ServerLevel level : new ServerLevel[]{interior, server.overworld()}) {
            if (Chunks.here(level, realDoor(origin))) {
                setDoorOpen(level, realDoor(origin), false);
            }
        }
        data.markRoomRevealed();
        HousePackets.sendToAll(server, doorPayload(data));
        TheOldestHouse.LOGGER.info("The study door of the house now leads through the room between rooms (perceived age {}).",
                data.houseAge());
        return true;
    }

    /** Whether the doorway can change now: nobody in it, near it, or looking at it. */
    public static boolean isUnwitnessed(ServerLevel interior, BlockPos origin) {
        BlockPos lower = realDoor(origin);
        Vec3 centre = Vec3.atCenterOf(lower);
        for (ServerPlayer player : interior.players()) {
            if (!player.isSpectator() && player.position().distanceTo(centre) < CLEAR_RADIUS) {
                return false;
            }
        }
        return !HouseWatchers.isWatched(interior, lower) && !HouseWatchers.isWatched(interior, lower.above());
    }

    /**
     * On server start: a pocket from an older version is taken down and built
     * anew. The first one's door was a bedroom's, upstairs.
     */
    public static void ensurePocket(MinecraftServer server) {
        HouseSavedData data = HouseSavedData.get(server);
        BlockPos origin = data.houseOrigin();
        ServerLevel interior = server.getLevel(HouseDimensions.INTERIOR);
        if (origin == null || interior == null || !data.isRoomArmed() || data.roomLayout() >= LAYOUT) {
            return;
        }
        int oldDoorX = data.roomDoorX();
        if (oldDoorX >= 0) {
            // The bedroom partition goes back to plain plaster.
            BlockPos oldDoor = origin.offset(oldDoorX, 7, 9);
            interior.setBlock(oldDoor, HouseShell.PLASTER, BUILD_FLAGS);
            interior.setBlock(oldDoor.above(), HouseShell.PLASTER, BUILD_FLAGS);
            HouseDimensionMirror.reconcileAuthoritativeDomestic(interior, server.overworld(), origin);
            data.clearRoomDoorX();
            TheOldestHouse.LOGGER.info("Moved the room between rooms behind the study door.");
        }
        buildPocket(interior, data, origin);
        HousePackets.sendToAll(server, doorPayload(data));
    }

    private static void buildPocket(ServerLevel interior, HouseSavedData data, BlockPos origin) {
        BlockPos pocket = pocketOrigin(origin);
        int dy = pocketDy(origin);
        clearPocket(interior, pocket);
        copyManor(interior, origin, List.of());
        buildRoom(interior, pocket);
        hangDoors(interior, origin);
        copyPaintings(interior, origin);
        data.setRoomLayout(LAYOUT);
        TheOldestHouse.LOGGER.info("Built the room between rooms {} blocks above the manor.", dy);
    }

    /** Clears whatever an older pocket (or the terrain that high up) left. */
    private static void clearPocket(ServerLevel level, BlockPos pocket) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        BlockState air = Blocks.AIR.defaultBlockState();
        for (int x = POCKET_MIN_X; x <= POCKET_MAX_X; x++) {
            for (int z = POCKET_MIN_Z; z <= POCKET_MAX_Z; z++) {
                for (int y = POCKET_MIN_Y; y <= POCKET_MAX_Y; y++) {
                    pos.set(pocket.getX() + x, pocket.getY() + y, pocket.getZ() + z);
                    if (!level.isOutsideBuildHeight(pos) && !level.getBlockState(pos).isAir()) {
                        level.setBlock(pos, air, BUILD_FLAGS);
                    }
                }
            }
        }
        level.getEntitiesOfClass(Painting.class, pocketBox(pocket)).forEach(Painting::discard);
    }

    private static AABB pocketBox(BlockPos pocket) {
        return new AABB(pocket.offset(POCKET_MIN_X, POCKET_MIN_Y, POCKET_MIN_Z).getCenter(),
                pocket.offset(POCKET_MAX_X, POCKET_MAX_Y, POCKET_MAX_Z).getCenter());
    }

    /**
     * Everything the copies show, as it is in the manor now. The room's own two doors are left as they hang. There is no ground up here,
     * so what would fall or run without it (the sand a House stands on, an anvil on the lawn, a pond) is only shown, and does neither.
     *
     * @param taken where people stand in the pocket: nothing solid is set down there
     * @return where anything changed
     */
    private static List<BlockPos> copyManor(ServerLevel level, BlockPos origin, List<AABB> taken) {
        List<BlockPos> changed = new ArrayList<>();
        int dy = pocketDy(origin);
        BlockPos.MutableBlockPos from = new BlockPos.MutableBlockPos();
        BlockPos.MutableBlockPos to = new BlockPos.MutableBlockPos();
        for (int i = 0; i < COPIES.length; i++) {
            int[] box = COPIES[i];
            for (int x = box[0]; x <= box[3]; x++) {
                for (int z = box[2]; z <= box[5]; z++) {
                    from.set(origin.getX() + x, origin.getY(), origin.getZ() + z);
                    to.set(from.getX() + box[6], origin.getY(), from.getZ());
                    LevelChunk source = level.getChunkAt(from);
                    LevelChunk target = level.getChunkAt(to);
                    for (int y = box[1]; y <= box[4]; y++) {
                        from.setY(origin.getY() + y);
                        to.setY(from.getY() + dy);
                        if (level.isOutsideBuildHeight(to) || isRoomsDoor(x + box[6], y, z) || isCopiedLater(i, x + box[6], y, z)) {
                            continue;
                        }
                        BlockState state = shownInCopy(source.getBlockState(from), z);
                        if (state.is(Blocks.MOVING_PISTON)) {
                            continue; // On its way, and no more than that piston's own.
                        }
                        boolean differs = target.getBlockState(to) != state;
                        if (differs && isTaken(level, to, state, taken)) {
                            continue;
                        }
                        if (differs) {
                            level.setBlock(to.immutable(), state, BUILD_FLAGS);
                        }
                        if (differs | (state.hasBlockEntity() && copyBlockEntity(level, from, to))) {
                            changed.add(to.immutable());
                        }
                    }
                }
            }
        }
        LiteraryCopies.still(level, pocketBox(pocketOrigin(origin)));
        return changed;
    }

    /** Whether a place in the pocket is filled again by a later one of the {@link #COPIES}, which has the last word on it. */
    private static boolean isCopiedLater(int box, int x, int y, int z) {
        for (int i = box + 1; i < COPIES.length; i++) {
            int[] later = COPIES[i];
            if (x >= later[0] + later[6] && x <= later[3] + later[6] && y >= later[1] && y <= later[4] && z >= later[2] && z <= later[5]) {
                return true;
            }
        }
        return false;
    }

    /** Either half of either of the room's own doors, in the pocket's coordinates. */
    private static boolean isRoomsDoor(int x, int y, int z) {
        return z == REAL_DOOR.getZ() && (y == REAL_DOOR.getY() || y == REAL_DOOR.getY() + 1)
                && (x == REAL_DOOR.getX() || x == REAL_DOOR.getX() + STUDY_SHIFT);
    }

    /**
     * A block as its copy shows it. A fire would burn on up there, so there is none; and the door in the far wall of the hall is always
     * shut, because nothing is behind the one in the copy.
     */
    private static BlockState shownInCopy(BlockState state, int z) {
        if (state.getBlock() instanceof BaseFireBlock) {
            return Blocks.AIR.defaultBlockState();
        }
        return z == HouseLayout.THRESHOLD_Z && state.getBlock() instanceof DoorBlock ? state.setValue(DoorBlock.OPEN, false) : state;
    }

    /** Whether somebody would find themself inside a block that is to be set down. */
    private static boolean isTaken(ServerLevel level, BlockPos pos, BlockState state, List<AABB> taken) {
        if (taken.isEmpty()) {
            return false;
        }
        VoxelShape shape = state.getCollisionShape(level, pos);
        return !shape.isEmpty() && taken.stream().anyMatch(shape.bounds().move(pos)::intersects);
    }

    /** What a sign or a banner says goes into the copy with it. What is in a cupboard never does. */
    private static boolean copyBlockEntity(ServerLevel level, BlockPos from, BlockPos to) {
        BlockEntity source = level.getBlockEntity(from);
        BlockEntity target = level.getBlockEntity(to);
        if (source == null || target == null || source.getType() != target.getType()
                || HouseDimensionMirror.isInventoryBearing(level, source)
                || !HouseDimensionMirror.copyShown(source, target, level.registryAccess())) {
            return false;
        }
        BlockState state = target.getBlockState();
        level.sendBlockUpdated(target.getBlockPos(), state, state, Block.UPDATE_CLIENTS);
        return true;
    }

    /**
     * Before somebody is moved up: the copies are the hall and the study as those are now, and the one going in is told of what has
     * changed before they are moved, so that they never see it change. Ground that is not there is not waited for. They are shown the
     * copies as those are then.
     */
    private static void refreshCopies(ServerPlayer player, ServerLevel level, BlockPos origin) {
        if (!Chunks.all(level, new AABB(origin.offset(POCKET_MIN_X, 0, POCKET_MIN_Z).getCenter(), origin.offset(POCKET_MAX_X, 0, POCKET_MAX_Z).getCenter()))) {
            return;
        }
        List<AABB> taken = new ArrayList<>();
        for (ServerPlayer other : level.players()) {
            if (isInPocket(origin, other.getX(), other.getY(), other.getZ())) {
                taken.add(other.getBoundingBox());
            }
        }
        List<BlockPos> changed = copyManor(level, origin, taken);
        if (changed.size() > TOLD_AT_ONCE) {
            return;
        }
        for (BlockPos pos : changed) {
            player.connection.send(new ClientboundBlockUpdatePacket(level, pos));
            BlockEntity shown = level.getBlockEntity(pos);
            Packet<?> says = shown == null ? null : shown.getUpdatePacket();
            if (says != null) {
                player.connection.send(says);
            }
        }
    }

    /**
     * The room itself, built of the manor's own materials between the two
     * copied doors: oak boards, plaster, a dark ceiling, no windows. A rug
     * woven like the hall's runner, shelves, an armchair facing the hall door, a candle still burning.
     * Its east and west walls are the copied partition, so from either side
     * the wall is the wall everyone knows.
     */
    public static void buildRoom(ServerLevel level, BlockPos pocket) {
        for (int x = ROOM_MIN_X; x <= ROOM_MAX_X; x++) {
            for (int z = ROOM_MIN_Z - 1; z <= ROOM_MAX_Z + 1; z++) {
                for (int y = ROOM_MIN_Y - 1; y <= ROOM_MAX_Y + 1; y++) {
                    BlockState state;
                    if (y == ROOM_MIN_Y - 1) {
                        state = HouseShell.OAK_FLOOR;
                    } else if (y == ROOM_MAX_Y + 1) {
                        state = HouseShell.CEILING;
                    } else if (z < ROOM_MIN_Z || z > ROOM_MAX_Z) {
                        state = HouseShell.PLASTER;
                    } else {
                        state = Blocks.AIR.defaultBlockState();
                    }
                    level.setBlock(pocket.offset(x, y, z), state, BUILD_FLAGS);
                }
            }
        }
        // The two doors, each a copy of the real one, shut.
        placeDoor(level, pocket.offset(REAL_DOOR), DoorHingeSide.LEFT);
        placeDoor(level, pocket.offset(REAL_DOOR).offset(STUDY_SHIFT, 0, 0), DoorHingeSide.LEFT);

        // A beam across the ceiling, as in the hall.
        for (int z = ROOM_MIN_Z; z <= ROOM_MAX_Z; z++) {
            level.setBlock(pocket.offset(10, ROOM_MAX_Y, z),
                    Blocks.DARK_OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z), BUILD_FLAGS);
        }
        int y = ROOM_MIN_Y;
        for (int x = 8; x <= 11; x++) {
            for (int z = 19; z <= 21; z++) {
                level.setBlock(pocket.offset(x, y, z), WovenRugBlock.piece(WovenRugBlock.Weave.MANOR_HALL, x, z, 8, 19, 11, 21), BUILD_FLAGS);
            }
        }
        for (int x = 8; x <= 11; x++) {
            for (int dy = 0; dy <= 1; dy++) {
                level.setBlock(pocket.offset(x, y + dy, ROOM_MIN_Z), Blocks.BOOKSHELF.defaultBlockState(), BUILD_FLAGS);
            }
        }
        // The armchair has its back to the far corner: it faces the hall door.
        level.setBlock(pocket.offset(ROOM_MIN_X, y, ROOM_MAX_Z),
                Blocks.DARK_OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.WEST), BUILD_FLAGS);
        level.setBlock(pocket.offset(ROOM_MIN_X, y, ROOM_MAX_Z - 1),
                Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP), BUILD_FLAGS);
        level.setBlock(pocket.offset(ROOM_MIN_X, y + 1, ROOM_MAX_Z - 1),
                Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 2).setValue(CandleBlock.LIT, true), BUILD_FLAGS);
        level.setBlock(pocket.offset(ROOM_MAX_X, y, ROOM_MAX_Z), Blocks.POTTED_FERN.defaultBlockState(), BUILD_FLAGS);
        level.setBlock(pocket.offset(9, ROOM_MAX_Y, 18), HouseInteriors.lantern(true), BUILD_FLAGS);
        level.setBlock(pocket.offset(9, ROOM_MAX_Y, 22), HouseInteriors.lantern(true), BUILD_FLAGS);
    }

    /** Both of the room's doors shut, and hung from the side the real one hangs from: the House turns its doors overnight, that one too before it leads here. */
    private static void hangDoors(ServerLevel level, BlockPos origin) {
        BlockState real = level.getBlockState(realDoor(origin));
        DoorHingeSide hinge = real.getBlock() instanceof DoorBlock ? real.getValue(DoorBlock.HINGE) : DoorHingeSide.LEFT;
        placeDoor(level, hallDoor(origin), hinge);
        placeDoor(level, studyDoor(origin), hinge);
    }

    /** The hall-to-study door as the manor has it: spruce, facing the hall, shut. */
    private static void placeDoor(ServerLevel level, BlockPos lower, DoorHingeSide hinge) {
        BlockState door = Blocks.SPRUCE_DOOR.defaultBlockState()
                .setValue(DoorBlock.FACING, Direction.EAST)
                .setValue(DoorBlock.HINGE, hinge)
                .setValue(DoorBlock.OPEN, false);
        level.setBlock(lower, door.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER), BUILD_FLAGS);
        level.setBlock(lower.above(), door.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER), BUILD_FLAGS);
    }

    /**
     * Hangs copies of the hall's and the study's paintings in the pocket,
     * matched one for one with any already there, never on top of them: two
     * paintings in one place pop off the wall and drop as items.
     */
    public static void copyPaintings(ServerLevel level, BlockPos origin) {
        int dy = pocketDy(origin);
        for (int[] box : COPIES) {
            AABB real = new AABB(origin.getX() + box[0], origin.getY() + box[1], origin.getZ() + box[2],
                    origin.getX() + box[3] + 1, origin.getY() + box[4] + 1, origin.getZ() + box[5] + 1);
            AABB copy = real.move(box[6], dy, 0);
            if (!entitiesLoaded(level, real) || !entitiesLoaded(level, copy)) {
                continue; // Not now: better no paintings than two.
            }
            List<Painting> copies = new ArrayList<>(level.getEntitiesOfClass(Painting.class, copy));
            for (Painting painting : level.getEntitiesOfClass(Painting.class, real)) {
                BlockPos at = painting.getPos().offset(box[6], dy, 0);
                Painting match = null;
                for (Painting candidate : copies) {
                    if (candidate.getPos().equals(at) && candidate.getDirection() == painting.getDirection()) {
                        match = candidate;
                        break;
                    }
                }
                if (match != null) {
                    copies.remove(match);
                    if (match.getVariant().equals(painting.getVariant())) {
                        continue;
                    }
                    match.discard();
                }
                level.addFreshEntity(new Painting(level, at, painting.getDirection(), painting.getVariant()));
            }
            copies.forEach(Painting::discard);
        }
    }

    private static boolean entitiesLoaded(ServerLevel level, AABB box) {
        for (int cx = ((int) Math.floor(box.minX)) >> 4; cx <= ((int) Math.floor(box.maxX)) >> 4; cx++) {
            for (int cz = ((int) Math.floor(box.minZ)) >> 4; cz <= ((int) Math.floor(box.maxZ)) >> 4; cz++) {
                if (!level.areEntitiesLoaded(ChunkPos.asLong(cx, cz))) {
                    return false;
                }
            }
        }
        return true;
    }

    /** What clients need to know to leave the door shut when it is clicked. */
    public static HouseRoomDoorPayload doorPayload(HouseSavedData data) {
        BlockPos origin = data.houseOrigin();
        if (origin == null || !data.isRoomRevealed()) {
            return new HouseRoomDoorPayload(BlockPos.ZERO, false);
        }
        return new HouseRoomDoorPayload(realDoor(origin), true);
    }

    // ------------------------------------------------------------------
    // Going through

    /**
     * Clicking the study door in the manor, from either side: it stays shut
     * there (the client is told where it is, so it never shows it opening).
     * The player is shifted into the copy on their own side, where the same
     * door swings open onto the room.
     */
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        if (level.isClientSide()
                || !(level.dimension().equals(HouseDimensions.INTERIOR) || level.dimension().equals(Level.OVERWORLD))
                || level.getServer() == null) {
            return;
        }
        HouseSavedData data = HouseSavedData.get(level.getServer());
        BlockPos origin = data.houseOrigin();
        if (origin == null || !data.isRoomRevealed() || !isRealDoorCell(origin, event.getPos())) {
            return;
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (event.getEntity() instanceof ServerPlayer player
                && level instanceof ServerLevel interior
                && level.dimension().equals(HouseDimensions.INTERIOR)
                && event.getHand() == InteractionHand.MAIN_HAND) {
            Side side = player.getX() >= realDoor(origin).getX() + 0.5D ? Side.HALL : Side.STUDY;
            enter(player, interior, data, origin, side);
        }
    }

    /**
     * Sends a player into the pocket from one side, as clicking the real door
     * from that side does: the copy on their side swings open and they are
     * shifted up in front of it.
     */
    public static void enter(ServerPlayer player, ServerLevel interior, HouseSavedData data, BlockPos origin, Side side) {
        if (data.roomLayout() < LAYOUT) {
            buildPocket(interior, data, origin);
        } else {
            refreshCopies(player, interior, origin);
        }
        copyPaintings(interior, origin);
        if (!anyoneElseInPocket(interior, origin, player)) {
            hangDoors(interior, origin);
        }
        BlockPos door = side == Side.HALL ? hallDoor(origin) : studyDoor(origin);
        double relX = player.getX() - origin.getX() + (side == Side.STUDY ? STUDY_SHIFT : 0);
        CROSSINGS.put(player.getUUID(), new Crossing(side, relX));

        // Open the destination copy before moving the player. Sending the
        // relative teleport first lets the client render one frame of the
        // still-shut copied doorway / plaster wall before its block update
        // arrives, which gives the trick away.
        setDoorOpen(interior, door, true);
        // This player may have been shown the copies' doors shut, on their
        // own screen only, when they last left with someone still inside
        // (see returnToManor). Nothing has corrected that since, so they are
        // told the doors' true state now.
        for (BlockPos copy : new BlockPos[]{hallDoor(origin), studyDoor(origin)}) {
            player.connection.send(new ClientboundBlockUpdatePacket(interior, copy));
            player.connection.send(new ClientboundBlockUpdatePacket(interior, copy.above()));
        }
        shift(player, side == Side.HALL ? 0 : STUDY_SHIFT, pocketDy(origin));
        interior.playSound(null, door, SoundEvents.WOODEN_DOOR_OPEN, SoundSource.BLOCKS, 1.0F,
                0.9F + interior.getRandom().nextFloat() * 0.1F);
    }

    /**
     * Each tick for a player in the House dimension. Returns true when they
     * are in the pocket (so the manor's own bounds do not apply), after
     * returning them to the manor once they come out of the room on either
     * side, or back away or wander off from a door without going in.
     */
    public static boolean tickPocket(ServerPlayer player, HouseSavedData data, BlockPos origin) {
        UUID id = player.getUUID();
        if (!data.isRoomArmed() || !isInPocket(origin, player.getX(), player.getY(), player.getZ())) {
            CROSSINGS.remove(id);
            return false;
        }
        BlockPos pocket = pocketOrigin(origin);
        double relX = player.getX() - pocket.getX();
        double relY = player.getY() - pocket.getY();
        double relZ = player.getZ() - pocket.getZ();
        // Someone found here with no record (a restart, a login) came in by
        // whichever side they are on.
        Crossing crossing = CROSSINGS.computeIfAbsent(id,
                k -> new Crossing(relX >= (HALL_ROOM_PLANE + STUDY_ROOM_PLANE) / 2.0D ? Side.HALL : Side.STUDY, relX));
        Side out = crossing.step(relX, relY, relZ);
        if (out != null) {
            io.github.knaitoe.theoldesthouse.labyrinth.HouseAdvancements.earn(player, "room_between");
            returnToManor(player, data, origin, out, crossing);
        }
        return true;
    }

    /**
     * One player's way through the pocket, decided by which planes they
     * cross along the door's normal (the x axis) rather than by guessing
     * intent from distances. Every tick the segment from last tick's x to
     * this tick's is tested against the planes, so a fast or knocked-back
     * player cannot skip one.
     *
     * <ul>
     *   <li>Crossing into the room's inside, between the two door blocks'
     *   room-side faces, marks them as having been in.</li>
     *   <li>Having been in, crossing either exit plane puts them back in the
     *   manor on that side; out the other side from the one they came in by
     *   is a traversal.</li>
     *   <li>Not having been in, they are put back on their own side once past
     *   its exit plane and either {@link #BACK_OUT_MARGIN} further from the
     *   door along its normal than the closest they came, or more than
     *   {@link #APPROACH_RADIUS} from it at all, or off the floor.</li>
     *   <li>Anywhere in a doorway (between an exit plane and the room) nothing
     *   happens: putting them back there would stand them in the real door.</li>
     * </ul>
     */
    public static final class Crossing {
        private final Side cameFrom;
        private boolean inside;
        private double lastX;
        /** The closest they have come to their own door, along its normal, while outside it. */
        private double closest;

        public Crossing(Side cameFrom, double relX) {
            this.cameFrom = cameFrom;
            this.lastX = relX;
            this.closest = outward(cameFrom, relX);
        }

        public Side cameFrom() {
            return cameFrom;
        }

        public boolean hasBeenInside() {
            return inside;
        }

        /** Distance out from a side's door, along its normal: positive away from the room. */
        private static double outward(Side side, double relX) {
            return side == Side.HALL ? relX - HALL_ROOM_PLANE : STUDY_ROOM_PLANE - relX;
        }

        /**
         * Advances to this tick's position (pocket coordinates).
         *
         * @return the side to put them back on, or null to leave them be
         */
        @Nullable
        public Side step(double relX, double relY, double relZ) {
            double from = Math.min(lastX, relX);
            double to = Math.max(lastX, relX);
            lastX = relX;
            if (to >= STUDY_ROOM_PLANE && from < HALL_ROOM_PLANE) {
                inside = true;
            }

            Side side = relX >= HALL_EXIT_PLANE ? Side.HALL : relX <= STUDY_EXIT_PLANE ? Side.STUDY : null;
            if (side == null) {
                return null; // In the room or a doorway.
            }
            if (inside) {
                return side;
            }

            double out = outward(side, relX);
            if (side == cameFrom) {
                closest = Math.min(closest, out);
            }
            double dz = relZ - (REAL_DOOR.getZ() + 0.5D);
            boolean backedOut = side == cameFrom && out >= closest + BACK_OUT_MARGIN;
            boolean wandered = out * out + dz * dz > APPROACH_RADIUS * APPROACH_RADIUS
                    || relY < ROOM_MIN_Y - 0.5D
                    || relY > ROOM_MAX_Y + 1;
            return backedOut || wandered ? side : null;
        }
    }

    private static void returnToManor(ServerPlayer player, HouseSavedData data, BlockPos origin, Side side, Crossing crossing) {
        CROSSINGS.remove(player.getUUID());
        ServerLevel level = player.serverLevel();

        // Block updates are sent before the teleport packet on this connection:
        // close the visible copied threshold first so a player backing through
        // it sees an ordinary door panel, never the 100-block vertical move.
        // With someone else still in the pocket the doors really stay as they
        // are (shutting one on them would give the whole thing away); the
        // leaver alone is shown them shut.
        if (anyoneElseInPocket(level, origin, player)) {
            showDoorShut(player, level, side == Side.HALL ? hallDoor(origin) : studyDoor(origin));
            showDoorShut(player, level, side == Side.HALL ? studyDoor(origin) : hallDoor(origin));
        } else {
            setDoorOpen(level, side == Side.HALL ? hallDoor(origin) : studyDoor(origin), false);
            setDoorOpen(level, side == Side.HALL ? studyDoor(origin) : hallDoor(origin), false);
        }
        shift(player, side == Side.HALL ? 0 : -STUDY_SHIFT, -pocketDy(origin));

        // The real partition is always shut. Its close sound belongs at the
        // player's actual destination, whether they traversed or backed out.
        BlockPos real = realDoor(origin);
        player.connection.send(new ClientboundSoundPacket(
                BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.WOODEN_DOOR_CLOSE), SoundSource.BLOCKS,
                real.getX() + 0.5D, real.getY() + 0.5D, real.getZ() + 0.5D, 1.0F,
                0.9F + player.getRandom().nextFloat() * 0.1F, player.getRandom().nextLong()));

        if (crossing.hasBeenInside() && crossing.cameFrom() != side && !data.isRoomTraversed()) {
            data.markRoomTraversed();
            TheOldestHouse.LOGGER.info("{} went through the room between rooms, from the {} to the {}.",
                    player.getGameProfile().getName(), crossing.cameFrom() == Side.HALL ? "hall" : "study",
                    side == Side.HALL ? "hall" : "study");
        }
    }

    /**
     * By {@code (dx, dy, 0)} using the shared seamless-House teleporter.
     */
    private static void shift(ServerPlayer player, int dx, int dy) {
        HouseInternalTeleport.translate(player, dx, dy, 0.0D);
    }

    /** Players left in the old separate dimension by an earlier version are brought back to the hall. */
    static void rescueFromBetween(ServerPlayer player, HouseSavedData data, BlockPos origin) {
        if (HouseTransitionEvents.isPending(player)) {
            return;
        }
        Vec3 target = Vec3.atBottomCenterOf(realDoor(origin).east());
        HouseTransitionEvents.beginDoorTransition(player, HouseDimensions.INTERIOR, null, null, target, 90.0F);
    }

    private static boolean anyoneElseInPocket(ServerLevel level, BlockPos origin, ServerPlayer player) {
        for (ServerPlayer other : level.players()) {
            if (other != player && !other.isSpectator() && isInPocket(origin, other.getX(), other.getY(), other.getZ())) {
                return true;
            }
        }
        return false;
    }

    /** One player's view of a copied door, shut, whatever it really is. */
    private static void showDoorShut(ServerPlayer player, ServerLevel level, BlockPos lower) {
        for (BlockPos half : new BlockPos[]{lower, lower.above()}) {
            BlockState state = level.getBlockState(half);
            if (state.getBlock() instanceof DoorBlock) {
                player.connection.send(new ClientboundBlockUpdatePacket(half, state.setValue(DoorBlock.OPEN, false)));
            }
        }
    }

    private static void setDoorOpen(ServerLevel level, BlockPos lower, boolean open) {
        for (BlockPos half : new BlockPos[]{lower, lower.above()}) {
            BlockState state = level.getBlockState(half);
            if (state.getBlock() instanceof DoorBlock && state.getValue(DoorBlock.OPEN) != open) {
                level.setBlock(half, state.setValue(DoorBlock.OPEN, open), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
        }
    }

    /**
     * Starts routing an armed door once nobody is looking, and keeps the
     * manor's side of the door shut afterwards, whatever opens it.
     */
    public static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (server.getTickCount() % DOOR_CHECK_INTERVAL != 0) {
            return;
        }
        HouseSavedData data = HouseSavedData.get(server);
        BlockPos origin = data.houseOrigin();
        ServerLevel interior = server.getLevel(HouseDimensions.INTERIOR);
        if (origin == null || interior == null || !data.isRoomArmed()) {
            return;
        }
        BlockPos lower = realDoor(origin);
        if (!data.isRoomRevealed()) {
            if (Chunks.here(interior, lower) && isUnwitnessed(interior, origin)) {
                activate(server, data);
            }
            return;
        }
        for (ServerLevel level : new ServerLevel[]{interior, server.overworld()}) {
            if (Chunks.here(level, lower)) {
                setDoorOpen(level, lower, false);
            }
        }
    }

    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            HousePackets.send(player, doorPayload(HouseSavedData.get(player.server)));
        }
    }

    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        CROSSINGS.remove(event.getEntity().getUUID());
    }

    public static void clearAll() {
        CROSSINGS.clear();
    }

    // ------------------------------------------------------------------
    // Protection

    private static boolean isRealDoorCell(BlockPos origin, BlockPos pos) {
        BlockPos rel = pos.subtract(origin);
        return rel.getX() == REAL_DOOR.getX() && rel.getZ() == REAL_DOOR.getZ()
                && (rel.getY() == REAL_DOOR.getY() || rel.getY() == REAL_DOOR.getY() + 1);
    }

    /**
     * In the manor (and its Overworld proxy): once the room is armed, the
     * study door and the partition around it cannot be broken, pushed or
     * blown up, so it always stays the door the copies were made of.
     */
    public static boolean isProtectedHousePosition(HouseSavedData data, BlockPos origin, BlockPos pos) {
        if (!data.isRoomArmed()) {
            return false;
        }
        BlockPos rel = pos.subtract(origin);
        return rel.getX() == REAL_DOOR.getX()
                && rel.getZ() >= REAL_DOOR.getZ() - 1 && rel.getZ() <= REAL_DOOR.getZ() + 1
                && rel.getY() >= REAL_DOOR.getY() - 1 && rel.getY() <= REAL_DOOR.getY() + 2;
    }

    /** The manor's origin, if {@code level} is the House dimension and the room is armed. */
    private static BlockPos pocketHouse(Level level) {
        if (!level.dimension().equals(HouseDimensions.INTERIOR) || level.getServer() == null) {
            return null;
        }
        HouseSavedData data = HouseSavedData.get(level.getServer());
        return data.isRoomArmed() ? data.houseOrigin() : null;
    }

    /** Everything in the pocket, copies and room alike, stays as built. */
    public static boolean isProtectedInPocket(Level level, BlockPos pos) {
        BlockPos origin = pocketHouse(level);
        return origin != null && isInPocket(origin, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D);
    }

    public static void onBreak(BlockEvent.BreakEvent event) {
        if (event.getLevel() instanceof Level level && isProtectedInPocket(level, event.getPos())) {
            event.setCanceled(true);
        }
    }

    public static void onPlace(BlockEvent.EntityPlaceEvent event) {
        if (event.getLevel() instanceof Level level && isProtectedInPocket(level, event.getPos())) {
            event.setCanceled(true);
        }
    }

    public static void onExplosion(ExplosionEvent.Detonate event) {
        Level level = event.getLevel();
        if (pocketHouse(level) != null) {
            event.getAffectedBlocks().removeIf(pos -> isProtectedInPocket(level, pos));
        }
    }

    public static void onPiston(PistonEvent.Pre event) {
        if (event.getLevel() instanceof Level level && isProtectedInPocket(level, event.getPos())) {
            event.setCanceled(true);
        }
    }

    /** Nothing in the pocket can be used but its two doors. */
    public static void onRightClickInPocket(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        BlockPos origin = pocketHouse(level);
        if (origin == null || level.isClientSide() || !isProtectedInPocket(level, event.getPos())) {
            return;
        }
        BlockPos pos = event.getPos();
        for (BlockPos door : new BlockPos[]{hallDoor(origin), studyDoor(origin)}) {
            if (pos.equals(door) || pos.equals(door.above())) {
                return;
            }
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.FAIL);
    }
}

package io.github.knaitoe.theoldesthouse.house;

import io.github.knaitoe.theoldesthouse.network.HousePackets;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.FinaleController;
import io.github.knaitoe.theoldesthouse.labyrinth.LabyrinthDoors;
import io.github.knaitoe.theoldesthouse.labyrinth.LabyrinthPlaces;
import io.github.knaitoe.theoldesthouse.labyrinth.SphinxDream;
import io.github.knaitoe.theoldesthouse.network.HouseDoorHandlePayload;
import io.github.knaitoe.theoldesthouse.network.HouseDoorSwingPayload;
import io.github.knaitoe.theoldesthouse.network.HouseTransitionCancelPayload;
import io.github.knaitoe.theoldesthouse.network.HouseTransitionContextPayload;
import io.github.knaitoe.theoldesthouse.opening.OpeningSequence;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

public final class HouseTransitionEvents {

    private static int nextToken = 1;
    private static final Map<UUID, PendingTransition> PENDING = new HashMap<>();
    private static final Map<UUID, PendingDoorClose> PENDING_DOOR_CLOSE = new HashMap<>();

    private HouseTransitionEvents() {
    }

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        if (io.github.knaitoe.theoldesthouse.labyrinth.StaircaseLeaks.guardTick(player)) return;
        if (FinaleController.enforceExclusion(player)) return;
        tickPendingDoorClose(player);

        PendingTransition pending = PENDING.get(player.getUUID());
        if (pending != null) {
            tickPendingTransition(player, pending);
            return;
        }

        HouseSavedData data = HouseSavedData.get(player.getServer());
        if (HouseDimensions.isHouseDimension(player.serverLevel().dimension())
                && (data.isOutdated() || data.isCollapsed() || OpeningSequence.state(player).houseResets() < data.resets())
                && !SphinxDream.dreaming(player) && !SphinxDream.inSite(player)) {
            leaveLostHouse(player, data);
            return;
        }
        BlockPos origin = data.houseOrigin();
        if (!data.isSpawned() || origin == null) {
            return;
        }

        double relX = player.getX() - origin.getX();
        double relY = player.getY() - origin.getY();
        double relZ = player.getZ() - origin.getZ();
        ResourceKey<Level> dimension = player.serverLevel().dimension();

        if (dimension.equals(Level.OVERWORLD)) {
            // The doorstep itself is crossed by the door's handle, not the wall.
            if (HouseLayout.isInsideDomesticVolume(relX, relY, relZ)
                    && !nearExteriorDoor(origin, player.getX(), player.getY(), player.getZ())
                    && !justCrossed(player)) {
                scheduleEntry(player, data, relX, relY, relZ);
            }
            return;
        }

        if (dimension.equals(HouseDimensions.BETWEEN)) {
            HouseBetweenRoom.rescueFromBetween(player, data, origin);
            return;
        }

        if (dimension.equals(HouseDimensions.INTERIOR)
                && (io.github.knaitoe.theoldesthouse.labyrinth.FinaleController.tickPlayer(player, origin) || HouseBetweenRoom.tickPocket(player, data, origin) || LabyrinthDoors.tickPlayer(player, origin))) {
            return;
        }
        if(dimension.equals(HouseDimensions.OUTSIDE)&&LabyrinthDoors.tickPlayer(player,origin))return;

        if (dimension.equals(HouseDimensions.INTERIOR) && !isValidHouseInteriorSpace(data, origin, player, relX, relY, relZ)) {
            HouseLayout.ExteriorDoor door = HouseLayout.doorAt(relX, relY, relZ);
            if (door == null) door = exteriorDoorNear(origin, player.getX(), player.getY(), player.getZ(), DOOR_GRACE + 1.5D);
            HouseTransitionKind kind = door != null ? HouseTransitionKind.DOOR : classify(relX, relY, relZ);
            if (kind == HouseTransitionKind.BREACH) {
                // A single tick outside every valid volume is not yet leaving
                // through a wall: a same-level shift or another player's
                // geometry change can settle on the next tick.
                int strikes = BREACH_STRIKES.merge(player.getUUID(), 1, Integer::sum);
                if (strikes < BREACH_CONFIRM_TICKS) return;
                logBreach(player, data, origin, relX, relY, relZ);
            }
            BREACH_STRIKES.remove(player.getUUID());
            beginPendingTransition(player, kind, Level.OVERWORLD, door, null, null);
            return;
        }
        BREACH_STRIKES.remove(player.getUUID());
    }

    /** Consecutive ticks a player has spent outside every valid House volume. */
    private static final Map<UUID, Integer> BREACH_STRIKES = new HashMap<>();
    private static final int BREACH_CONFIRM_TICKS = 3;

    /** Says exactly where a breach happened and which House volumes rejected it. */
    private static void logBreach(ServerPlayer player, HouseSavedData data, BlockPos origin, double relX, double relY, double relZ) {
        StringBuilder company = new StringBuilder();
        for (ServerPlayer other : player.serverLevel().players()) {
            if (other != player && other.distanceToSqr(player) < 256.0D) {
                company.append(other.getGameProfile().getName()).append(String.format(Locale.ROOT, " (%.1f blocks)", other.distanceTo(player))).append(' ');
            }
        }
        TheOldestHouse.LOGGER.warn("The house breach for {}: rel=({}, {}, {}), domestic={}, nearDoor={}, deepHall={}, stack={}, finale={}, hallwayRevealed={}, hallway={}, place={}, nearby=[{}]",
                player.getGameProfile().getName(),
                String.format(Locale.ROOT, "%.2f", relX), String.format(Locale.ROOT, "%.2f", relY), String.format(Locale.ROOT, "%.2f", relZ),
                HouseLayout.isInsideDomesticVolume(relX, relY, relZ),
                nearExteriorDoor(origin, player.getX(), player.getY(), player.getZ()),
                HouseShifts.isInDeepenedHall(origin, player.getX(), player.getY(), player.getZ()),
                LabyrinthPlaces.isInStack(origin, player.getX(), player.getY(), player.getZ()),
                io.github.knaitoe.theoldesthouse.labyrinth.FinaleArchitecture.contains(origin, player.blockPosition()),
                data.isImpossibleDoorRevealed(),
                HouseImpossibleHallway.isInsideWalkableVolume(origin, player.getX(), player.getY(), player.getZ()),
                LabyrinthPlaces.placeAt(origin, player.blockPosition()),
                company.toString().trim());
    }

    /** The exterior door whose centre is within {@code radius} of a position, at its height. */
    @Nullable
    private static HouseLayout.ExteriorDoor exteriorDoorNear(BlockPos origin, double x, double y, double z, double radius) {
        for (HouseLayout.ExteriorDoor door : HouseLayout.EXTERIOR_DOORS) {
            Vec3 c = doorCentre(origin, door);
            double dx = x - c.x;
            double dz = z - c.z;
            if (dx * dx + dz * dz <= radius * radius && y >= c.y - 2.0D && y <= c.y + 3.0D) {
                return door;
            }
        }
        return null;
    }

    /**
     * Moves a pending transition on. A transition goes
     * PREPARED -> SYNCING -> MOVING -> COMPLETE within one tick when all is
     * well; it waits in PREPARED while a door's handle turns
     * ({@link #HANDLE_TICKS}) and (up to {@link #RESOLVE_ATTEMPTS} ticks) if
     * the destination level is not available yet, and ends FAILED, with the
     * player left where they are and the client told, if it cannot finish.
     * It is only forgotten once it has completed or failed.
     *
     * <p>The context payload was sent when the transition was prepared, and
     * packets on one connection are ordered, so the client has it before the
     * respawn packet the move sends. Nothing waits on the client.
     */
    private static void tickPendingTransition(ServerPlayer player, PendingTransition pending) {
        if (player != pending.source || player.isRemoved() || player.isDeadOrDying()) {
            fail(player, pending, "the player is no longer there to move");
            return;
        }
        if (!player.serverLevel().dimension().equals(pending.from)) {
            // Something else moved them first (death and respawn, a command,
            // another mod). Their crossing is moot.
            fail(player, pending, "the player left " + pending.from.location() + " by another way");
            return;
        }

        if (pending.wait > 0) {
            // The handle is still turning: the player's view is on its way to the shut door.
            pending.wait--;
            return;
        }

        ServerLevel destination = player.getServer().getLevel(pending.destination);
        if (destination == null) {
            if (++pending.attempts >= RESOLVE_ATTEMPTS) {
                fail(player, pending, "destination " + pending.destination.location() + " never became available");
            }
            return;
        }

        try {
            long started = System.nanoTime();
            pending.phase = Phase.SYNCING;
            HouseSavedData data = HouseSavedData.get(player.getServer());
            BlockPos origin = data.houseOrigin();
            syncBeforeMove(player, pending, destination, data, origin);
            long synced = System.nanoTime();

            pending.phase = Phase.MOVING;
            move(player, pending, destination);
            pending.phase = Phase.COMPLETE;
            PENDING.remove(player.getUUID());

            settle(player, pending, origin);
            TheOldestHouse.LOGGER.info("Completed House transition {} for {} ({} -> {}): sync={} ms, move={} ms",
                    pending.token, player.getGameProfile().getName(), pending.from.location(),
                    pending.destination.location(), (synced - started) / 1_000_000L,
                    (System.nanoTime() - synced) / 1_000_000L);
        } catch (RuntimeException e) {
            TheOldestHouse.LOGGER.error("The house transition {} for {} threw during {}",
                    pending.token, player.getGameProfile().getName(), pending.phase, e);
            if (pending.arrived) {
                // The move itself happened; only what follows it went wrong.
                pending.phase = Phase.COMPLETE;
                PENDING.remove(player.getUUID());
            } else {
                fail(player, pending, "it threw during " + pending.phase);
            }
        }
    }

    /** Brings both sides of the seam up to date before the player crosses it. */
    private static void syncBeforeMove(
            ServerPlayer player,
            PendingTransition pending,
            ServerLevel destination,
            HouseSavedData data,
            @Nullable BlockPos origin
    ) {
        if (origin == null) {
            return;
        }
        if (pending.isLeaving() && data.isInteriorInitialized()) {
            // The Overworld proxy is only reconciled while someone there could
            // see it; bring it up to date before this player arrives.
            ServerLevel interior = player.getServer().getLevel(HouseDimensions.INTERIOR);
            if (interior != null) {
                HouseDimensionMirror.reconcileAuthoritativeDomestic(interior, destination, origin);

                // Seed the reverse visual layer before arrival so domestic
                // House NPCs are already visible through the Overworld shell
                // on the player's first frame outside.
                HouseExteriorEntityMirror.syncDomesticToOverworldNow(
                        interior,
                        destination,
                        origin
                );
            }
        }

        if (pending.isEntering()) {
            // The proxy shell is not a playable interior. Clear any pets,
            // villagers or other mobs before the player disappears across the
            // dimension seam so nothing is visibly stranded in an inaccessible
            // duplicate of the room.
            ServerLevel overworld = player.getServer().overworld();
            HouseProxyEntityEvacuation.evacuateAll(overworld, origin);

            // Seed the visual exterior-entity layer before the player changes
            // dimensions. Their first frame inside can therefore still show
            // Hillary, villagers, mobs, etc. outside at matching coordinates.
            HouseExteriorEntityMirror.syncNow(overworld, destination, origin);
        }
    }

    private static void move(ServerPlayer player, PendingTransition pending, ServerLevel destination) {
        var companions = io.github.knaitoe.theoldesthouse.opening.CompanionOrders.followingAll(player);
        if (pending.before != null) {
            pending.before.accept(player);
        }

        if (pending.target != null) {
            player.stopRiding();
            player.teleportTo(destination, pending.target.x, pending.target.y, pending.target.z, pending.targetYaw, player.getXRot());
            player.setDeltaMovement(Vec3.ZERO);
        } else {
            teleportMatchingCoordinates(player, destination);
        }
        if (!player.serverLevel().dimension().equals(pending.destination)) {
            throw new IllegalStateException("the teleport did not arrive in " + pending.destination.location());
        }
        pending.arrived = true;
        for (var companion : companions) io.github.knaitoe.theoldesthouse.opening.CompanionOrders.followAcross(companion, player);

        if (pending.after != null) {
            pending.after.accept(player);
        }
    }

    /**
     * What follows a completed crossing: the door shutting behind, the opening's first entry. A crossing by the handle
     * arrives at a door still shut; it opens once the player's held frame has lifted (see {@link #frameLifted}).
     */
    private static void settle(ServerPlayer player, PendingTransition pending, @Nullable BlockPos origin) {
        if (pending.door != null && origin != null) {
            // The door shuts once they are a block past it on the far side.
            PENDING_DOOR_CLOSE.put(player.getUUID(), new PendingDoorClose(origin, pending.door, pending.isEntering() ? -1.0D : 1.0D,
                    pending.token, pending.byHandle));
            DOOR_IDLE.remove(pending.door.name());
        }
        if (pending.isEntering()) {
            OpeningSequence.onEnteredHouse(player);
        }
    }

    /** Ends a transition that will not happen: logged, forgotten, and the client's held context released. */
    private static void fail(ServerPlayer player, PendingTransition pending, String reason) {
        pending.phase = Phase.FAILED;
        PENDING.remove(player.getUUID());
        TheOldestHouse.LOGGER.warn("The house transition {} for {} ({} -> {}) failed: {}",
                pending.token, player.getGameProfile().getName(),
                pending.from.location(), pending.destination.location(), reason);
        if (!player.hasDisconnected()) {
            HousePackets.send(player, new HouseTransitionCancelPayload(pending.token));
        }
    }

    /**
     * 0.4.830: whoever comes into the House is in this one, and is not sent out for a reset it had before ({@link #leaveLostHouse}). A bed
     * they had in it then is not theirs any more.
     */
    public static void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !HouseDimensions.isHouseDimension(event.getTo())
                || HouseDimensions.isHouseDimension(event.getFrom())) {
            return;
        }
        int resets = HouseSavedData.get(player.server).resets();
        if (OpeningSequence.state(player).houseResets() < resets) {
            OpeningSequence.state(player).setHouseResets(resets);
            forgetBedInside(player);
        }
    }

    private static void forgetBedInside(ServerPlayer player) {
        if (HouseDimensions.isHouseDimension(player.getRespawnDimension())) {
            player.setRespawnPosition(Level.OVERWORLD, null, 0.0F, false, false);
        }
    }

    /**
     * Someone inside a House that is not there any more. Either its layout is one this build no longer understands (see
     * {@link HouseSavedData#houseOrigin()}): nothing in there works, and nowhere in it can be trusted to match the Overworld, so they
     * are taken back to the Overworld's spawn, on the ground. Or it has come down (0.4.826): one reader's escape takes it from everybody,
     * and those who were logged out in a hall or a story then, or whose bed was in it, stand on the lot like the rest, and no bed in it
     * calls them back. Or it has been reset since they were let in (0.4.830), and no door in there opens: they stand before its front door.
     */
    private static void leaveLostHouse(ServerPlayer player, HouseSavedData data) {
        if (PENDING.containsKey(player.getUUID())) {
            return;
        }
        ServerLevel overworld = player.getServer().overworld();
        boolean gone = data.isCollapsed();
        boolean outdated = data.isOutdated();
        if (!outdated) {
            forgetBedInside(player);
        }
        Vec3 lot = null;
        BlockPos origin = outdated ? null : data.housePosition().orElse(data.lot());
        if (origin != null) {
            BlockPos door = origin.offset(HouseLayout.FRONT_DOOR.x(), HouseLayout.FRONT_DOOR.y(), HouseLayout.FRONT_DOOR.z());
            overworld.getChunkAt(door);
            lot = HouseProxyEntityEvacuation.frontDoorExit(overworld, origin);
        }
        if (lot == null) {
            overworld.getChunkAt(overworld.getSharedSpawnPos());
            lot = Vec3.atBottomCenterOf(overworld.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, overworld.getSharedSpawnPos()));
        }
        TheOldestHouse.LOGGER.warn("{} was inside the house, which {}; returning them to {}.", player.getGameProfile().getName(),
                gone ? "has come down" : outdated ? "has an outdated layout" : "has been reset", BlockPos.containing(lot).toShortString());
        beginDoorTransition(player, Level.OVERWORLD, null,
                gone ? p -> FinaleController.words(p, p.blockPosition().above(2), "An empty lot. The House is gone.") : null,
                lot, player.getYRot());
    }

    /**
     * A door inside the House that leads to another House dimension at the
     * same coordinates. {@code before} runs just ahead of the move (with the
     * player still where they were) and {@code after} once they have arrived.
     *
     * @return false if the player is already on their way somewhere
     */
    public static boolean beginDoorTransition(
            ServerPlayer player,
            ResourceKey<Level> destination,
            @Nullable Consumer<ServerPlayer> before,
            @Nullable Consumer<ServerPlayer> after
    ) {
        if (PENDING.containsKey(player.getUUID())) {
            return false;
        }
        beginPendingTransition(player, HouseTransitionKind.DOOR, destination, null, before, after);
        return true;
    }

    /**
     * A door to another dimension that arrives at a set place rather than at
     * the same coordinates (the labyrinth's doors).
     */
    public static boolean beginDoorTransition(
            ServerPlayer player,
            ResourceKey<Level> destination,
            @Nullable Consumer<ServerPlayer> before,
            @Nullable Consumer<ServerPlayer> after,
            Vec3 target,
            float yaw
    ) {
        if (!beginDoorTransition(player, destination, before, after)) {
            return false;
        }
        PendingTransition pending = PENDING.get(player.getUUID());
        pending.target = target;
        pending.targetYaw = yaw;
        holdGround(player.getServer().getLevel(destination), BlockPos.containing(target));
        return true;
    }

    /**
     * 0.4.837: from here on the ground on the far side is held as the game's own portals hold it, until the player's view does. A road or a
     * room built for one reader is let go once they are through, and for a second or two there could be nothing under them.
     */
    private static void holdGround(@Nullable ServerLevel destination, BlockPos target) {
        if (destination != null) {
            destination.getChunkSource().addRegionTicket(TicketType.PORTAL, new ChunkPos(target), 3, target);
        }
    }

    /** 0.4.854: where somebody who is on their way is set down after all, looked at in the moment they go ({@code before}). */
    public static void aim(ServerPlayer player, Vec3 target) {
        PendingTransition pending = PENDING.get(player.getUUID());
        if (pending != null) {
            pending.target = target;
        }
    }

    /** Whether the player is part-way through a transition. */
    public static boolean isPending(ServerPlayer player) {
        return PENDING.containsKey(player.getUUID());
    }

    /** The phase the player's pending transition is in, or null if there is none. For tests and diagnostics. */
    @Nullable
    public static Phase pendingPhase(ServerPlayer player) {
        PendingTransition pending = PENDING.get(player.getUUID());
        return pending == null ? null : pending.phase;
    }

    /** Abandons the player's pending transition, if any, as a failure. */
    public static void cancelPending(ServerPlayer player, String reason) {
        PendingTransition pending = PENDING.get(player.getUUID());
        if (pending != null) {
            fail(player, pending, reason);
        }
    }

    /** Drops per-player state for a player who has left. */
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        UUID id = event.getEntity().getUUID();
        PENDING.remove(id);
        PENDING_DOOR_CLOSE.remove(id);
        BREACH_STRIKES.remove(id);
    }

    /** Drops all per-player state (server stop, world reset). */
    public static void clearAll() {
        PENDING.clear();
        PENDING_DOOR_CLOSE.clear();
        DOOR_IDLE.clear();
        BREACH_STRIKES.clear();
    }

    private static boolean isValidHouseInteriorSpace(
            HouseSavedData data,
            BlockPos origin,
            ServerPlayer player,
            double relX,
            double relY,
            double relZ
    ) {
        if (HouseLayout.isInsideDomesticVolume(relX, relY, relZ)) {
            return true;
        }
        if (nearExteriorDoor(origin, player.getX(), player.getY(), player.getZ()) || justCrossed(player)) {
            // Just crossed at the door and not yet through it.
            return true;
        }

        if (HouseShifts.isInDeepenedHall(origin, player.getX(), player.getY(), player.getZ())
                || LabyrinthPlaces.isInStack(origin, player.getX(), player.getY(), player.getZ())
                || io.github.knaitoe.theoldesthouse.labyrinth.FinaleArchitecture.contains(origin, player.blockPosition())) {
            return true;
        }
        return data.isImpossibleDoorRevealed()
                && HouseImpossibleHallway.isInsideWalkableVolume(origin, player.getX(), player.getY(), player.getZ());
    }

    /**
     * A player who crossed by a door's handle arrives where they clicked from,
     * which may be anywhere within reach of it; until they have passed the door
     * or walked off, that spot is part of the House they arrived in.
     */
    private static boolean justCrossed(ServerPlayer player) {
        PendingDoorClose pass = PENDING_DOOR_CLOSE.get(player.getUUID());
        return pass != null && player.distanceToSqr(doorCentre(pass.origin, pass.door)) <= 36.0D;
    }

    private static HouseTransitionKind classify(double relX, double relY, double relZ) {
        if (HouseLayout.doorAt(relX, relY, relZ) != null) {
            return HouseTransitionKind.DOOR;
        }
        if (HouseLayout.isAtWindow(relX, relY, relZ)) {
            return HouseTransitionKind.WINDOW;
        }
        return HouseTransitionKind.BREACH;
    }

    private static void scheduleEntry(ServerPlayer player, HouseSavedData data, double relX, double relY, double relZ) {
        ServerLevel interior = HouseInteriorInitializer.ensureInitialized(player.getServer(), data);
        if (interior == null) {
            return;
        }

        HouseLayout.ExteriorDoor door = HouseLayout.doorAt(relX, relY, relZ);
        BlockPos origin = data.houseOrigin();
        if (door == null && origin != null) door = exteriorDoorNear(origin, player.getX(), player.getY(), player.getZ(), DOOR_GRACE + 1.5D);
        beginPendingTransition(
                player,
                door != null ? HouseTransitionKind.DOOR : classify(relX, relY, relZ),
                HouseDimensions.INTERIOR,
                door,
                null,
                null
        );
    }

    private static void beginPendingTransition(
            ServerPlayer player,
            HouseTransitionKind kind,
            ResourceKey<Level> destination,
            @Nullable HouseLayout.ExteriorDoor door,
            @Nullable Consumer<ServerPlayer> before,
            @Nullable Consumer<ServerPlayer> after
    ) {
        int token = nextToken;
        nextToken = nextToken == Integer.MAX_VALUE ? 1 : nextToken + 1;

        TheOldestHouse.LOGGER.info(
                "Prepared the house transition for {}: kind={}, token={}, from={}, to={}, pos=({}, {}, {})",
                player.getGameProfile().getName(),
                kind,
                token,
                player.serverLevel().dimension().location(),
                destination.location(),
                String.format(Locale.ROOT, "%.2f", player.getX()),
                String.format(Locale.ROOT, "%.2f", player.getY()),
                String.format(Locale.ROOT, "%.2f", player.getZ())
        );

        PENDING.put(player.getUUID(), new PendingTransition(player, player.serverLevel().dimension(), destination, token, door, before, after));
        HousePackets.send(player, new HouseTransitionContextPayload(kind, token));
    }

    private static void tickPendingDoorClose(ServerPlayer player) {
        PendingDoorClose pending = PENDING_DOOR_CLOSE.get(player.getUUID());
        if (pending == null) {
            return;
        }
        ResourceKey<Level> dimension = player.serverLevel().dimension();
        if (!dimension.equals(HouseDimensions.INTERIOR) && !dimension.equals(Level.OVERWORLD)) {
            PENDING_DOOR_CLOSE.remove(player.getUUID());
            return;
        }

        if (pending.awaitingOpen) {
            if (player.distanceToSqr(doorCentre(pending.origin, pending.door)) > 36.0D) {
                // Walked off before the door gave: it stays shut.
                PENDING_DOOR_CLOSE.remove(player.getUUID());
            } else if (++pending.waitedToOpen >= DOOR_OPEN_FALLBACK_TICKS) {
                // No word from the client (a lost message, a client without the held frame): open anyway.
                openBehindCrossing(player, pending);
            }
            return;
        }

        double d = outwardDistance(pending.origin, pending.door, player.getX(), player.getZ());
        boolean through = Math.signum(d) == pending.doneSide && Math.abs(d) >= 1.0D;
        boolean gone = player.distanceToSqr(doorCentre(pending.origin, pending.door)) > 36.0D
                || ++pending.ticks > DOOR_PASS_TIMEOUT_TICKS;
        if (!through && !gone) {
            return;
        }
        PENDING_DOOR_CLOSE.remove(player.getUUID());
        // Someone else following through the open door keeps it open; the
        // idle closer shuts it once nobody is at it.
        Vec3 centre = doorCentre(pending.origin, pending.door);
        MinecraftServer server = player.getServer();
        ServerLevel interior = server.getLevel(HouseDimensions.INTERIOR);
        if (othersWithin(server.overworld(), centre, 3.0D, player) || interior != null && othersWithin(interior, centre, 3.0D, player)) {
            DOOR_IDLE.remove(pending.door.name());
            return;
        }
        setExteriorDoor(server, pending.origin, pending.door, false, player.serverLevel());
    }

    private static boolean othersWithin(ServerLevel level, Vec3 point, double radius, ServerPlayer self) {
        for (ServerPlayer other : level.players()) {
            if (other != self && !other.isSpectator() && other.distanceToSqr(point) <= radius * radius) {
                return true;
            }
        }
        return false;
    }

    // ------------------------------------------------------------------
    // The front and back doors: crossing by the handle

    /**
     * How close to an exterior door a player may stand on the wrong side of the
     * wall, having just crossed at it: the native 4.5-block interaction reach
     * from the eyes, plus the door's half width.
     */
    private static final double DOOR_GRACE = 5.25D;
    private static final int DOOR_PASS_TIMEOUT_TICKS = 200;
    private static final int DOOR_IDLE_CLOSE_TICKS = 40;
    private static final int DOOR_IDLE_INTERVAL = 10;
    private static final Map<String, Integer> DOOR_IDLE = new HashMap<>();
    /** Ticks between the click on the handle and the crossing: the latch, and the view turning to the door. */
    public static final int HANDLE_TICKS = 6;
    /**
     * How long a door crossed by the handle waits, shut, for the client's word that its held frame has lifted. A held frame
     * lasts up to a second and a half, after a first short one, and a slow client's word comes a frame or two later still.
     */
    public static final int DOOR_OPEN_FALLBACK_TICKS = 60;
    /** How near a door a player is told of its swing, in either dimension. */
    private static final double SWING_HEARD = 64.0D;
    private static final SoundEvent LATCH = SoundEvents.LEVER_CLICK;

    /**
     * Clicking a shut front or back door, from either side, crosses at it. The latch clicks and the crossing waits
     * {@link #HANDLE_TICKS} while the player's view turns to the door (client.HouseDoorHandleClient); the switch is made
     * with the door still shut, so the held frame is a shut door close up, and the same door swings open on the other side
     * once that frame has lifted. An open door works as any door does; walking through one crosses at the wall instead.
     */
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        if (level.isClientSide()
                || !(event.getEntity() instanceof ServerPlayer player)
                || event.getHand() != InteractionHand.MAIN_HAND) {
            return;
        }
        ResourceKey<Level> dimension = level.dimension();
        boolean fromOverworld = dimension.equals(Level.OVERWORLD);
        if (!fromOverworld && !dimension.equals(HouseDimensions.INTERIOR)) {
            return;
        }
        HouseSavedData data = HouseSavedData.get(player.getServer());
        BlockPos origin = data.houseOrigin();
        if (!data.isSpawned() || origin == null) {
            return;
        }
        HouseLayout.ExteriorDoor door = exteriorDoorAt(origin, event.getPos());
        if (door == null) {
            return;
        }
        BlockState state = level.getBlockState(event.getPos());
        if (!(state.getBlock() instanceof DoorBlock) || state.getValue(DoorBlock.OPEN)) {
            return;
        }

        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (PENDING.containsKey(player.getUUID())) {
            return;
        }
        if (fromOverworld && HouseInteriorInitializer.ensureInitialized(player.getServer(), data) == null) {
            return;
        }
        beginPendingTransition(
                player,
                HouseTransitionKind.DOOR,
                fromOverworld ? HouseDimensions.INTERIOR : Level.OVERWORLD,
                door,
                null,
                null
        );
        PendingTransition pending = PENDING.get(player.getUUID());
        pending.wait = HANDLE_TICKS;
        pending.byHandle = true;
        BlockPos lower = origin.offset(door.x(), door.y(), door.z());
        // Played on the clicking player's side; the House's sound bridge (HouseSoundBridge) carries it to the other.
        level.playSound(null, lower, LATCH, SoundSource.BLOCKS, 0.3F, level.getRandom().nextFloat() * 0.1F + 0.75F);
        HousePackets.send(player, new HouseDoorHandlePayload(pending.token, lower));
    }

    /** The latch's click as the handle turns. For tests. */
    public static boolean isLatch(SoundEvent sound) {
        return sound == LATCH;
    }

    /**
     * The client's held frame for the crossing with this token has lifted (network.HouseTransitionLiftedPayload): the
     * player is looking at the shut door from the far side, and it opens now. Any other word is ignored.
     */
    public static void frameLifted(ServerPlayer player, int token) {
        PendingDoorClose pass = PENDING_DOOR_CLOSE.get(player.getUUID());
        if (pass != null && pass.awaitingOpen && pass.token == token) {
            openBehindCrossing(player, pass);
        }
    }

    private static void openBehindCrossing(ServerPlayer player, PendingDoorClose pass) {
        pass.awaitingOpen = false;
        setExteriorDoor(player.getServer(), pass.origin, pass.door, true, player.serverLevel());
    }

    /** Doors left open with nobody at them swing shut, so the next crossing is by the handle. */
    public static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (server.getTickCount() % DOOR_IDLE_INTERVAL != 0) {
            return;
        }
        BlockPos origin = HouseSavedData.get(server).houseOrigin();
        ServerLevel interior = server.getLevel(HouseDimensions.INTERIOR);
        if (origin == null || interior == null) {
            DOOR_IDLE.clear();
            return;
        }
        for (HouseLayout.ExteriorDoor door : HouseLayout.EXTERIOR_DOORS) {
            // A player can click from almost three blocks away. Do not let the
            // two-block idle radius close the door during their actual passage.
            if (PENDING_DOOR_CLOSE.values().stream().anyMatch(pass ->
                    pass.origin.equals(origin) && pass.door.equals(door))) {
                DOOR_IDLE.remove(door.name());
                continue;
            }
            BlockPos lower = origin.offset(door.x(), door.y(), door.z());
            if (!Chunks.here(interior, lower)) {
                continue;
            }
            BlockState state = interior.getBlockState(lower);
            Vec3 centre = doorCentre(origin, door);
            if (!(state.getBlock() instanceof DoorBlock) || !state.getValue(DoorBlock.OPEN)
                    || anyoneWithin(server.overworld(), centre, 2.0D) || anyoneWithin(interior, centre, 2.0D)) {
                DOOR_IDLE.remove(door.name());
                continue;
            }
            if (DOOR_IDLE.merge(door.name(), DOOR_IDLE_INTERVAL, Integer::sum) >= DOOR_IDLE_CLOSE_TICKS) {
                DOOR_IDLE.remove(door.name());
                setExteriorDoor(server, origin, door, false, null);
            }
        }
    }

    private static boolean anyoneWithin(ServerLevel level, Vec3 point, double radius) {
        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(point) <= radius * radius) {
                return true;
            }
        }
        return false;
    }

    @Nullable
    private static HouseLayout.ExteriorDoor exteriorDoorAt(BlockPos origin, BlockPos pos) {
        for (HouseLayout.ExteriorDoor door : HouseLayout.EXTERIOR_DOORS) {
            BlockPos lower = origin.offset(door.x(), door.y(), door.z());
            if (pos.equals(lower) || pos.equals(lower.above())) {
                return door;
            }
        }
        return null;
    }

    private static Vec3 doorCentre(BlockPos origin, HouseLayout.ExteriorDoor door) {
        return Vec3.atCenterOf(origin.offset(door.x(), door.y(), door.z()));
    }

    /** Signed distance from the door's plane: positive outside the house. */
    private static double outwardDistance(BlockPos origin, HouseLayout.ExteriorDoor door, double x, double z) {
        Vec3 c = doorCentre(origin, door);
        return switch (door.face()) {
            case NORTH -> c.z - z;
            case SOUTH -> z - c.z;
            case EAST -> x - c.x;
            case WEST -> c.x - x;
        };
    }

    private static boolean nearExteriorDoor(BlockPos origin, double x, double y, double z) {
        for (HouseLayout.ExteriorDoor door : HouseLayout.EXTERIOR_DOORS) {
            Vec3 c = doorCentre(origin, door);
            double dx = x - c.x;
            double dz = z - c.z;
            if (dx * dx + dz * dz <= DOOR_GRACE * DOOR_GRACE && y >= c.y - 2.0D && y <= c.y + 3.0D) {
                return true;
            }
        }
        return false;
    }

    /**
     * Opens or shuts an exterior door on the authoritative (House) side and
     * mirrors it, with an ordinary door's sound in {@code soundLevel} (both
     * dimensions if null). Everyone near the door in either dimension is told
     * first, so their client draws it swinging rather than jumping.
     */
    private static void setExteriorDoor(
            MinecraftServer server,
            BlockPos origin,
            HouseLayout.ExteriorDoor door,
            boolean open,
            @Nullable ServerLevel soundLevel
    ) {
        ServerLevel interior = server.getLevel(HouseDimensions.INTERIOR);
        ServerLevel overworld = server.overworld();
        if (interior == null) {
            return;
        }
        BlockPos lower = origin.offset(door.x(), door.y(), door.z());
        boolean changed = false;
        for (BlockPos half : new BlockPos[]{lower, lower.above()}) {
            BlockState state = interior.getBlockState(half);
            changed |= state.getBlock() instanceof DoorBlock && state.getValue(DoorBlock.OPEN) != open;
        }
        if (changed) {
            // Ahead of the block change, which goes out with the chunk's other changes at the end of the tick.
            HouseDoorSwingPayload swing = new HouseDoorSwingPayload(lower, open);
            Vec3 middle = doorCentre(origin, door);
            for (ServerLevel level : new ServerLevel[]{interior, overworld}) {
                for (ServerPlayer player : level.players()) {
                    if (player.distanceToSqr(middle) <= SWING_HEARD * SWING_HEARD) {
                        HousePackets.send(player, swing);
                    }
                }
            }
        }
        for (BlockPos half : new BlockPos[]{lower, lower.above()}) {
            BlockState state = interior.getBlockState(half);
            if (state.getBlock() instanceof DoorBlock && state.getValue(DoorBlock.OPEN) != open) {
                interior.setBlock(half, state.setValue(DoorBlock.OPEN, open), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
            HouseDimensionMirror.copyStateAndBlockEntity(interior, overworld, half);
        }
        if (!changed) {
            return;
        }
        for (ServerLevel level : soundLevel != null ? new ServerLevel[]{soundLevel} : new ServerLevel[]{interior, overworld}) {
            level.playSound(null, lower, open ? SoundEvents.WOODEN_DOOR_OPEN : SoundEvents.WOODEN_DOOR_CLOSE,
                    SoundSource.BLOCKS, 1.0F, level.getRandom().nextFloat() * 0.1F + 0.9F);
        }
    }

    private static void teleportMatchingCoordinates(ServerPlayer player, ServerLevel destination) {
        Vec3 movement = player.getDeltaMovement();
        float yaw = player.getYRot();
        float pitch = player.getXRot();

        player.stopRiding();
        player.teleportTo(destination, player.getX(), player.getY(), player.getZ(), yaw, pitch);
        player.setDeltaMovement(movement);
    }

    /** Where a transition has got to. PREPARED is the only phase that outlasts a tick. */
    public enum Phase {
        /** Context sent to the client; waiting for the next tick (or the handle), and for the destination to exist. */
        PREPARED,
        /** Mirrors and proxies on both sides of the seam being brought up to date. */
        SYNCING,
        /** The before hook, the teleport and the after hook. */
        MOVING,
        COMPLETE,
        FAILED
    }

    /** How many ticks a transition waits for its destination level before giving up. */
    private static final int RESOLVE_ATTEMPTS = 20;

    /** Mutable: updated in place every tick rather than re-allocated. */
    private static final class PendingTransition {
        final ServerPlayer source;
        final ResourceKey<Level> from;
        final ResourceKey<Level> destination;
        final int token;
        @Nullable
        final HouseLayout.ExteriorDoor door;
        @Nullable
        final Consumer<ServerPlayer> before;
        @Nullable
        final Consumer<ServerPlayer> after;
        @Nullable
        Vec3 target;
        float targetYaw;
        Phase phase = Phase.PREPARED;
        int attempts;
        /** Ticks still to wait before the crossing is tried: the handle turning. */
        int wait;
        /** Begun by a click on the handle of a shut front or back door. */
        boolean byHandle;
        /** The teleport itself has happened; anything that fails after it cannot undo the crossing. */
        boolean arrived;

        PendingTransition(
                ServerPlayer source,
                ResourceKey<Level> from,
                ResourceKey<Level> destination,
                int token,
                @Nullable HouseLayout.ExteriorDoor door,
                @Nullable Consumer<ServerPlayer> before,
                @Nullable Consumer<ServerPlayer> after
        ) {
            this.source = source;
            this.from = from;
            this.destination = destination;
            this.token = token;
            this.door = door;
            this.before = before;
            this.after = after;
        }

        /** Crossing the manor's own boundary inwards, as opposed to a door within the House. */
        boolean isEntering() {
            return destination.equals(HouseDimensions.INTERIOR) && from.equals(Level.OVERWORLD);
        }

        boolean isLeaving() {
            return destination.equals(Level.OVERWORLD) && from.equals(HouseDimensions.INTERIOR);
        }
    }

    private static final class PendingDoorClose {
        final BlockPos origin;
        final HouseLayout.ExteriorDoor door;
        /** Which side of the door's plane counts as through: +1 outside, -1 inside. */
        final double doneSide;
        /** The crossing this passage follows, as the client names it. */
        final int token;
        /** The door is still shut behind a crossing by the handle, waiting for the held frame to lift. */
        boolean awaitingOpen;
        int waitedToOpen;
        int ticks;

        PendingDoorClose(BlockPos origin, HouseLayout.ExteriorDoor door, double doneSide, int token, boolean awaitingOpen) {
            this.origin = origin;
            this.door = door;
            this.doneSide = doneSide;
            this.token = token;
            this.awaitingOpen = awaitingOpen;
        }
    }
}

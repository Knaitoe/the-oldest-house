package io.github.knaitoe.theoldesthouse.opening;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseCalendar;
import io.github.knaitoe.theoldesthouse.house.HouseDays;
import io.github.knaitoe.theoldesthouse.house.HouseLayout;
import io.github.knaitoe.theoldesthouse.house.HouseSavedData;
import io.github.knaitoe.theoldesthouse.house.HouseSpawnManager;
import io.github.knaitoe.theoldesthouse.labyrinth.MotherCollection;
import java.util.Optional;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.entity.player.PlayerWakeUpEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * The opening sequence, per player: settle in, receive Navidson's letter,
 * meet Hillary, and let her lead the player to the Navidsons' manor.
 *
 * Mornings are the Overworld day time crossing into dawn (the first 1000
 * ticks of a day). Each player's morning is handled once, while they are in
 * the Overworld with their home bed loaded, so a player who is away or offline
 * receives the next step on the first morning they are home. A player with no
 * home of their own ({@link HomeBed}) waits: the House never comes to a bed
 * somebody was given.
 */
public final class OpeningSequence {
    /** The last tick of the morning (inclusive, so {@code /time set day} is still morning). */
    public static final long MORNING_END = 1000L;

    private static final int PLAYER_CHECK_INTERVAL = 20;

    private OpeningSequence() {
    }

    public static void register(IEventBus bus) {
        bus.addListener(OpeningSequence::onServerTick);
        bus.addListener(OpeningSequence::onPlayerLoggedIn);
        bus.addListener(OpeningSequence::onPlayerWakeUp);
        // Last, and not for a cancelled event: a click something else refused never reaches the door count.
        bus.addListener(EventPriority.LOWEST, OpeningSequence::onRightClickBlock);
        bus.addListener(OpeningSequence::onServerStopped);
        bus.addListener(Hillary::onEntityInteract);
        bus.addListener(EventPriority.LOWEST, Hillary::onDeath);
        bus.addListener(Hillary::onEntityTick);
    }

    public static OpeningPlayerState state(ServerPlayer player) {
        return player.getData(OpeningRegistry.PLAYER_STATE);
    }

    /** Today, as the mod counts days (see {@link HouseCalendar}). */
    public static long currentDay(MinecraftServer server) {
        return HouseCalendar.today(server);
    }

    // ------------------------------------------------------------------
    // Events

    private static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        // Keeps the day count in step with every change of the clock,
        // including ones made by commands between player checks.
        HouseCalendar.today(server);
        NavidsonPhoto.tick(server);

        int tick = server.getTickCount();
        if (tick % PLAYER_CHECK_INTERVAL == 0) {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                tickPlayer(player);
            }
        }
    }

    private static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            state(player).noteFirstJoin(currentDay(player.server));
        }
    }

    private static void onPlayerWakeUp(PlayerWakeUpEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && HouseDays.isMorningWake(player)) {
            morningWake(player, currentDay(player.server));
        }
    }

    /**
     * A completed sleep, once per day. Sleep anywhere ends the House's night, but the opening counts only a night in a home bed or in
     * the manor's: a reader who sleeps only where they were put never settles in. A morning in a home bed makes it the home the House
     * remembers.
     */
    public static void morningWake(ServerPlayer player, long day) {
        OpeningPlayerState state = state(player);
        BlockPos home = HomeBed.asleepAtHome(player);
        if (home != null) {
            state.wokeAtHome(home, day);
        }
        if (HomeBed.asleepAtHomeOrInManor(player)) {
            state.recordSleep(day);
        }
        checkMorning(player, state, day);
    }

    /** Counts uses of ordinary doors near the player's home. */
    private static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getLevel().isClientSide()
                || !(event.getEntity() instanceof ServerPlayer player)
                || !event.getLevel().dimension().equals(Level.OVERWORLD)) {
            return;
        }
        BlockState clicked = event.getLevel().getBlockState(event.getPos());
        if (!Doorsteps.isOrdinaryDoor(clicked)) {
            return;
        }
        BlockPos home = HomeBed.of(player).orElse(null);
        if (home == null) {
            return;
        }
        BlockPos lower = clicked.getValue(DoorBlock.HALF) == DoubleBlockHalf.UPPER
                ? event.getPos().below()
                : event.getPos();
        state(player).recordDoorUse(
                lower,
                home,
                OpeningConfig.DOORSTEP_SEARCH_RADIUS.getAsInt()
        );
    }

    private static void onServerStopped(ServerStoppedEvent event) {
        clearAll();
    }

    public static void clearAll() {
        NavidsonPhoto.clear();
        Hillary.clearAll();
    }

    // ------------------------------------------------------------------
    // Per-player progression

    private static void tickPlayer(ServerPlayer player) {
        OpeningPlayerState state = state(player);
        ServerLevel overworld = player.server.overworld();
        long day = currentDay(player.server);
        state.clampToToday(day);
        state.noteFirstJoin(day);

        if (player.serverLevel() != overworld) {
            return;
        }
        if (state.hillaryUuid() != null) {
            HouseSavedData house = HouseSavedData.get(player.server);
            Hillary.tickGuide(
                    overworld,
                    player,
                    state.hillaryUuid(),
                    // She guides only until the player has been inside;
                    // after that she is an ordinary companion again.
                    state.stage().isAtLeast(OpeningStage.HILLARY_ARRIVED) && !state.enteredHouse(),
                    house.houseOrigin()
            );
        }

        checkMorning(player, state, day);
    }

    /**
     * The once-a-day part of a player's opening: their morning step if it is
     * morning and they are home, then whether they have settled in. Runs
     * from the player tick and from {@code /ghosthouse day}.
     */
    public static void checkMorning(ServerPlayer player, OpeningPlayerState state, long day) {
        ServerLevel overworld = player.server.overworld();
        // 0.4.826: nothing is sent for a House that has come down: nobody lives next door.
        if (player.serverLevel() != overworld || HouseSavedData.get(player.server).isCollapsed()) {
            return;
        }
        Optional<BlockPos> bed = HomeBed.of(player);
        if (HouseCalendar.timeOfDay(player.server) <= MORNING_END
                && state.lastMorningDay() != day
                && bed.isPresent()
                && overworld.isPositionEntityTicking(bed.get())) {
            state.markMorningHandled(day);
            onMorning(player, state, bed.get(), day);
        }

        if (state.stage() == OpeningStage.NONE
                && bed.isPresent()
                && state.nightsSlept() >= OpeningConfig.MIN_NIGHTS_SLEPT.getAsInt()
                && state.firstJoinDay() >= 0L
                && day - state.firstJoinDay() >= OpeningConfig.MIN_DAYS_SINCE_JOIN.getAsInt()) {
            state.markEligible(day);
            TheOldestHouse.LOGGER.info("{} is settled in; Navidson's letter will arrive on the next morning.",
                    player.getGameProfile().getName());
        }
    }

    private static void onMorning(ServerPlayer player, OpeningPlayerState state, BlockPos bed, long day) {
        switch (state.stage()) {
            case ELIGIBLE -> {
                if (day > state.eligibleDay()) {
                    beginLetter(player, bed, day);
                }
            }
            case LETTER_DELIVERED -> {
                if (day > state.letterDay()) {
                    secondMorning(player, state, bed);
                }
            }
            default -> {
                if (!state.enteredHouse() && OpeningWorldData.get(player.server).isHillaryLost(player.getUUID(), state.hillaryUuid())) {
                    sendHillaryAgain(player, state);
                }
                // Saves from before the House waited for a site: the letter
                // and Hillary came, but the House never did. Keep trying.
                // 0.4.830: and one that was reset comes back, for a reader who has been inside it too.
                if (state.houseDue(day)) {
                    HouseSavedData house = HouseSavedData.get(player.server);
                    if (!house.isSpawned()) {
                        HouseSpawnManager.ensureSpawnedNear(player.server.overworld(), house, bed);
                    }
                }
            }
        }
    }

    // ------------------------------------------------------------------
    // Morning 1: the letter

    /**
     * Navidson photographs the player's home from outside, and the
     * letter is left with the photo once it is developed, a few seconds on.
     */
    private static boolean beginLetter(ServerPlayer player, BlockPos bed, long day) {
        MinecraftServer server = player.server;
        UUID id = player.getUUID();
        BlockPos porch = navidsonPorch(server, bed);
        boolean started = NavidsonPhoto.start(server, id, bed, porch, result -> {
            ServerPlayer recipient = server.getPlayerList().getPlayer(id);
            if (recipient == null || recipient.serverLevel() != server.overworld()) {
                return; // Away when it was ready: the next morning they are home, it comes again.
            }
            OpeningPlayerState state = state(recipient);
            if (state.stage() == OpeningStage.ELIGIBLE) {
                HomeBed.of(recipient).ifPresent(home -> deliverLetter(recipient, state, home, day, result.pixels()));
            }
        });
        if (!started && !NavidsonPhoto.isRunning(id)) {
            deliverLetter(player, state(player), bed, day, null);
        }
        return true;
    }

    /**
     * Photo viewpoint. Taking the letter's photo must never spawn the House.
     */
    @Nullable
    public static BlockPos navidsonPorch(MinecraftServer server, BlockPos bed) {
        HouseSavedData house = HouseSavedData.get(server);
        BlockPos origin = house.houseOrigin();
        return origin == null ? bed.offset(12, 1, 12)
                : origin.offset(HouseLayout.AXIS_X, 1, HouseLayout.FRONT_DOOR_Z - 2);
    }

    /**
     * Leaves the letter and snapshot on the doorstep. {@code photo} is the
     * developed photograph (null for the stock print). Returns whether they
     * were delivered.
     */
    public static boolean deliverLetter(ServerPlayer player, OpeningPlayerState state, BlockPos bed, long day, @Nullable byte[] photo) {
        ServerLevel level = player.server.overworld();
        Doorsteps.Delivery delivery = Doorsteps.resolve(level, state, bed, OpeningConfig.DOORSTEP_SEARCH_RADIUS.getAsInt());
        if (delivery == null) {
            TheOldestHouse.LOGGER.info("No doorstep found near {}'s bed at {}; the letter will try again tomorrow.",
                    player.getGameProfile().getName(), bed);
            return false;
        }

        Vec3 spot = Doorsteps.restingPoint(level, delivery.spot());
        level.addFreshEntity(DeliveredItemEntity.create(level, NavidsonLetter.createBook(), spot.add(-0.14D, 0.0D, 0.08D), player.getUUID()));
        level.addFreshEntity(DeliveredItemEntity.create(level, NavidsonLetter.createSnapshot(level, photo), spot.add(0.14D, 0.0D, -0.08D), player.getUUID()));
        // A second parcel, addressed in the reader's own hand: a blank journal they don't remember sending (JOURNAL_DESIGN.md).
        ItemStack journal = io.github.knaitoe.theoldesthouse.journal.Journals.get(player.server).parcel(player);
        if (!journal.isEmpty()) level.addFreshEntity(DeliveredItemEntity.create(level, journal, spot.add(0.0D, 0.0D, 0.18D), player.getUUID()));
        if (OpeningConfig.KNOCK_SOUND.getAsBoolean()) {
            knock(player, delivery.door() != null ? delivery.door() : delivery.spot());
        }
        state.markLetterDelivered(day);

        TheOldestHouse.LOGGER.info("Navidson's letter was left for {} at {}.", player.getGameProfile().getName(), delivery.spot());
        return true;
    }

    /** One soft knock, sent to the recipient only. */
    private static void knock(ServerPlayer player, BlockPos at) {
        player.connection.send(new ClientboundSoundPacket(
                BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.WOOD_HIT),
                SoundSource.BLOCKS,
                at.getX() + 0.5D,
                at.getY() + 1.0D,
                at.getZ() + 0.5D,
                1.0F,
                0.55F,
                player.getRandom().nextLong()
        ));
    }

    // ------------------------------------------------------------------
    // Morning 2: Hillary

    /**
     * Sets Hillary on the doorstep. There is deliberately no anomalous door
     * in the player's home: Hillary is the invitation and guides the player
     * across ordinary Overworld space to the Navidsons' manor.
     */
    public static void secondMorning(ServerPlayer player, OpeningPlayerState state, BlockPos bed) {
        ServerLevel level = player.server.overworld();
        if (state.hillaryUuid() == null) {
            Doorsteps.Delivery delivery = Doorsteps.resolve(level, state, bed, OpeningConfig.DOORSTEP_SEARCH_RADIUS.getAsInt());
            if (delivery != null) {
                Wolf hillary = Hillary.spawn(level, delivery.spot(), player.getUUID());
                if (hillary != null) {
                    state.setHillary(hillary.getUUID());
                    TheOldestHouse.LOGGER.info("Hillary is waiting on {}'s doorstep at {}.", player.getGameProfile().getName(), delivery.spot());
                }
            }
        }
        if (state.hillaryUuid() == null) {
            // No doorstep or no room for her: stay at LETTER_DELIVERED so the
            // next morning tries again instead of stalling without Hillary.
            TheOldestHouse.LOGGER.info("No place for Hillary near {}'s bed at {}; she will try again tomorrow.",
                    player.getGameProfile().getName(), bed);
            return;
        }
        state.markHillaryArrived(currentDay(player.server));
    }

    /** 0.4.826: she was killed before her reader had been inside. With no room for her on the doorstep, the next morning tries again. */
    private static void sendHillaryAgain(ServerPlayer player, OpeningPlayerState state) {
        UUID dead = state.hillaryUuid();
        BlockPos spot = respawnHillary(player);
        if (spot == null) {
            return;
        }
        OpeningWorldData.get(player.server).forgetLostHillary(player.getUUID());
        // Tame when she died, she went to the Mother, who keeps what nobody comes back for. There is only one of her.
        MotherCollection.get(player.server).sentBack(dead);
        TheOldestHouse.LOGGER.info("Hillary is on {}'s doorstep again at {}: something killed her before they had been inside.",
                player.getGameProfile().getName(), spot);
    }

    // ------------------------------------------------------------------
    // Testing

    /**
     * Runs the player's next opening step now, exactly as the next morning
     * would. Returns a short description of what happened.
     */
    public static String advance(ServerPlayer player) {
        Optional<BlockPos> bed = HomeBed.of(player);
        if (bed.isEmpty()) {
            return "no home bed; sleep in a bed of their own, outside every district, first";
        }
        OpeningPlayerState state = state(player);
        long day = currentDay(player.server);
        if (HouseSavedData.get(player.server).isCollapsed()) {
            return "the House has come down; nothing more is sent from it";
        }
        switch (state.stage()) {
            case NONE, ELIGIBLE -> {
                if (NavidsonPhoto.isRunning(player.getUUID())) {
                    return "Navidson's photo is already being taken";
                }
                state.setStageForTesting(OpeningStage.ELIGIBLE, day - 1L);
                if (!beginLetter(player, bed.get(), day)) {
                    return "the House found no site near the bed (" + houseSearchSummary() + ")";
                }
                return "Navidson is photographing the house; the letter follows in a few seconds";
            }
            case LETTER_DELIVERED -> {
                state.setStageForTesting(OpeningStage.LETTER_DELIVERED, day - 1L);
                secondMorning(player, state, bed.get());
                return state.stage() == OpeningStage.LETTER_DELIVERED
                        ? (HouseSavedData.get(player.server).isSpawned()
                                ? "no doorstep with room for Hillary near the bed yet"
                                : "the House found no site near the bed (" + houseSearchSummary() + ")")
                        : "Hillary is at your home; the House appears next morning";
            }
            case HILLARY_ARRIVED -> {
                HouseSavedData house = HouseSavedData.get(player.server);
                if (!house.isSpawned()) {
                    boolean spawned = HouseSpawnManager.ensureSpawnedNear(player.server.overworld(), house, bed.get());
                    return spawned ? "the House has appeared; Hillary will lead you there"
                            : "the House found no site near the bed (" + houseSearchSummary() + ")";
                }
                return state.enteredHouse()
                        ? "you have already entered the manor"
                        : "follow Hillary to the Navidsons' manor and use its ordinary front door";
            }
            default -> {
                return "the opening sequence is complete";
            }
        }
    }

    private static boolean hillaryGreeted(ServerPlayer player, OpeningPlayerState state) {
        return state.hillaryUuid() != null
                && player.server.overworld().getEntity(state.hillaryUuid()) instanceof Wolf wolf
                && Hillary.isAcknowledged(wolf);
    }

    /** The last site search, in a line. */
    public static String houseSearchSummary() {
        HouseSpawnManager.Report report = HouseSpawnManager.lastReport();
        return report == null ? "no search since the server started" : report.describe();
    }

    /** Where a player is in the opening, and what the next step waits on. */
    public static String describeProgress(ServerPlayer player) {
        OpeningPlayerState state = state(player);
        String name = player.getGameProfile().getName() + "'s opening: ";
        if (HouseSavedData.get(player.server).isCollapsed() && !state.enteredHouse()) {
            return name + state.stage().name().toLowerCase(java.util.Locale.ROOT) + ". The House has come down; nothing more is sent from it.";
        }
        if (state.houseDue(currentDay(player.server)) && !HouseSavedData.get(player.server).isSpawned()) {
            return name + state.stage().name().toLowerCase(java.util.Locale.ROOT) + ", but the House has not appeared: "
                    + houseSearchSummary() + ". It tries again every morning; /ghosthouse opening house tries now.";
        }
        return switch (state.stage()) {
            case NONE -> {
                int nights = OpeningConfig.MIN_NIGHTS_SLEPT.getAsInt();
                int days = OpeningConfig.MIN_DAYS_SINCE_JOIN.getAsInt();
                long since = state.firstJoinDay() < 0L ? 0L : currentDay(player.server) - state.firstJoinDay();
                yield name + "settling in (home bed " + (HomeBed.of(player).isPresent() ? "set" : "not set")
                        + ", nights slept " + Math.min(state.nightsSlept(), nights) + "/" + nights
                        + ", days since joining " + Math.min(since, days) + "/" + days
                        + "). The letter comes the morning after all three are met.";
            }
            case ELIGIBLE -> name + "settled in; Navidson's letter arrives next morning.";
            case LETTER_DELIVERED -> name + "letter delivered; Hillary arrives on the doorstep next morning.";
            case HILLARY_ARRIVED -> state.enteredHouse()
                    ? name + "complete (entered the manor)."
                    : OpeningWorldData.get(player.server).isHillaryLost(player.getUUID(), state.hillaryUuid())
                    ? name + "Hillary is dead; she is on the doorstep again next morning."
                    : !HouseSavedData.get(player.server).isSpawned()
                    ? name + "Hillary is spending the day at your home; the House appears next morning."
                    : name + (hillaryGreeted(player, state)
                            ? "Hillary has been greeted and is leading the way to the manor's front door."
                            : "Hillary is waiting to be greeted (right-click her, give her the bone, or crouch facing her) before she leads the way.");
            case ENTERED -> name + "complete (entered the manor).";
        };
    }

    /** A new Hillary on the doorstep, replacing any earlier one. Returns where she is, or null. */
    @Nullable
    public static BlockPos respawnHillary(ServerPlayer player) {
        Optional<BlockPos> bed = HomeBed.of(player);
        if (bed.isEmpty()) {
            return null;
        }
        ServerLevel level = player.server.overworld();
        OpeningPlayerState state = state(player);
        if (state.hillaryUuid() != null && level.getEntity(state.hillaryUuid()) instanceof Wolf old) {
            old.discard();
        }
        Doorsteps.Delivery delivery = Doorsteps.resolve(level, state, bed.get(), OpeningConfig.DOORSTEP_SEARCH_RADIUS.getAsInt());
        if (delivery == null) {
            return null;
        }
        Wolf hillary = Hillary.spawn(level, delivery.spot(), player.getUUID());
        if (hillary == null) {
            return null;
        }
        state.setHillary(hillary.getUUID());
        return delivery.spot();
    }

    // ------------------------------------------------------------------
    // First manor entry

    /** Records an ordinary entry into the manor; the first one unlocks aging. */
    public static void onEnteredHouse(ServerPlayer player) {
        OpeningPlayerState state = state(player);
        HouseSavedData.get(player.server).incrementVisitCount();
        if (!state.enteredHouse()) {
            TheOldestHouse.LOGGER.info("{} has entered the House for the first time.", player.getGameProfile().getName());
        }
        // 0.4.671: the House keeps the day and the hour it first took each reader in (Last Seen's own folder reads it).
        state.markEntered(currentDay(player.server), (int) (player.server.overworld().getDayTime() % HouseCalendar.TICKS_PER_DAY));
        io.github.knaitoe.theoldesthouse.journal.Journals.arrived(player);
    }

}

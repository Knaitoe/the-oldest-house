package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.network.HousePackets;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.Chunks;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.house.HouseInternalTeleport;
import io.github.knaitoe.theoldesthouse.house.HouseImpossibleHallway;
import io.github.knaitoe.theoldesthouse.house.HouseLayout;
import io.github.knaitoe.theoldesthouse.house.HouseSavedData;
import io.github.knaitoe.theoldesthouse.house.HouseTransitionEvents;
import io.github.knaitoe.theoldesthouse.network.HouseFadePayload;
import io.github.knaitoe.theoldesthouse.network.HouseSealedDoorsPayload;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Doors that lead somewhere else: the impossible hallway's far door, the
 * labyrinth's doors, and test doors placed by command.
 *
 * Going through one is a cut nobody can see. The door is shut when it is
 * clicked. Behind the place's entry door, the mod copies in the stretch of
 * wherever the player is standing (the wall around the door and sixteen
 * blocks of what lies behind them, turned to line up with the entry door),
 * then moves the player to the same spot in front of that door, turned the
 * same way, in the same tick. What they see does not change. Then the door
 * swings open, with an ordinary door's sound, onto the place.
 *
 * Every place stands in the House dimension over the manor (see
 * {@link LabyrinthPlaces}), so the move is a shift within loaded chunks with
 * nothing to wait for. Walking back out through the entry door shifts them
 * back the same way, to in front of the door they came through, which is
 * shut; the entry door shuts behind them once they are well inside.
 */
public final class LabyrinthDoors {
    private static final int LEAK_INTERVAL = 40;
    private static final double LEAK_RADIUS = 6.0D;
    /** Past the door cell's far face by this much counts as in the room; the same back counts as out. */
    private static final double THRESHOLD = 0.85D;
    /** Inside the room this far, the entry door shuts behind the player. */
    private static final double SHUT_BEHIND = 2.5D;
    /** Wandering this far back into the vestibule without entering sends the player back. */
    private static final double WANDER = 6.0D;
    /** 0.4.851: behind the doors of the yard where friends meet there are three blocks, and then boards. Whoever is back there after a lost connection, the door shut on them meanwhile, walks up to those and is home. */
    private static double wander(LabyrinthData.Door entry) { return YardReturns.fixedEntrance(entry) ? SHUT_BEHIND : WANDER; }
    private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

    private record Pending(ServerPlayer source, net.minecraft.resources.ResourceKey<Level> dimension,
                           LabyrinthData.Waypoint target, Consumer<ServerPlayer> arrived, int[] ticks) {
    }

    private static final Map<UUID, Pending> FADING = new HashMap<>();
    /** Players who have gone through an entry door into its room since arriving. */
    private static final Set<UUID> INSIDE = new HashSet<>();
    /** The entry door already shut behind each player on this crossing; it is not shut on them again until they return to it. */
    private static final Map<UUID, BlockPos> SHUT_FOR = new HashMap<>();
    private record DoorStep(LabyrinthPlace place, net.minecraft.resources.ResourceKey<Level> dimension, Vec3 pos) {}
    private static final Map<UUID, DoorStep> STEPS = new HashMap<>();
    /** Another player this close to an entry door is using it: it is neither shut nor rebuilt around them. */
    private static final double DOORWAY_COMPANY = 3.0D;

    private LabyrinthDoors() {
    }

    // ------------------------------------------------------------------
    // Using a door

    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        if (level.isClientSide() || level.getServer() == null) {
            return;
        }
        LabyrinthData.Door door = LabyrinthData.get(level.getServer()).doorAt(level.dimension(), event.getPos());
        if (door == null) {
            return;
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (event.getEntity() instanceof ServerPlayer player && event.getHand() == InteractionHand.MAIN_HAND) {
            use(player, door);
        }
    }

    public static boolean isBusy(ServerPlayer player) {
        return FADING.containsKey(player.getUUID()) || HouseTransitionEvents.isPending(player);
    }

    /** Where a door takes this player, and goes there. */
    public static void use(ServerPlayer player, LabyrinthData.Door door) {
        if (!player.isAlive() || isBusy(player)) {
            return;
        }
        // 0.4.826: a door from the testing panel is its maker's alone, whatever is behind it.
        if (!mayUse(player, door)) {
            locked(player);
            return;
        }
        // 0.4.229: whoever last used a door is who its shutting is heard for, on their far side.
        DoorSounds.used(player,door);
        if(HouseReadSites.door(player,door))return;
        // 0.4.820: Johnny standing in the doorway of a corridor's way on (HallWalkers).
        if(HallWalkers.blocks(player,door))return;
        if(!YardReturns.mayReturn(player,door)){setDoorOpen(player.serverLevel(),door.lower,false,player);return;}
        if(HazardVariety.blocksDoor(player,door))return;
        if(PuzzleRooms.holds(player,door))return;
        var hotelRoute=HotelVignette.route(player,door);if(hotelRoute!=null)door=hotelRoute;
        MinecraftServer server = player.server;
        LabyrinthData data = LabyrinthData.get(server);
        // A finished story's door is only a way between halls now (owner, October 28).
        if(VignetteGate.dormant(data,player.getUUID(),door)){var asleep=LabyrinthPlace.byId(VignetteGate.dormantPlace(data,player.getUUID(),door));if(asleep!=null&&LabyrinthDealer.finishedFor(data,player.getUUID(),asleep)&&passage(player,door))return;}
        if(VignetteGate.dormant(data,player.getUUID(),door)){if(reroute(player,door))return;setDoorOpen(player.serverLevel(),door.lower,false,player);quiet(player,VignetteGate.dormantPlace(data,player.getUUID(),door),door.lower);return;}
        if (OnwardDoors.isOnward(door) && Tether.farHatch(player, door.lower)) { setDoorOpen(player.serverLevel(), door.lower, false, player); return; }
        // 0.4.851: the gate by the state route is padlocked, and a hand on it is a hand on the padlock until that is off.
        if (OnwardDoors.isOnward(door) && StateRoute.padlocked(player, door)) return;
        if (OnwardDoors.isOnward(door) && OnwardDoors.locked(player, door)) {
            setDoorOpen(player.serverLevel(), door.lower, false, player);
            if(!DareInTheDark.refused(player,door))player.displayClientMessage(Component.literal("The door won't open yet."), true);
            return;
        }
        // A scene's way on leads into a hall, whatever its door was dealt before.
        if (OnwardDoors.isOnward(door)) LabyrinthDealer.dealOnward(data, player.getUUID(), door);
        if (HideAndClap.isLocked(player)) {
            player.displayClientMessage(Component.literal("The door won't open until the game is over."), true);
            io.github.knaitoe.theoldesthouse.house.PlaytestLog.refused(player, "door_clap_game",door.lower);
            return;
        }

        if (LabyrinthData.LOCKED.equals(door.destination)) {
            // Somebody's room. It rattles in its frame and stays shut.
            player.serverLevel().playSound(null, door.lower, SoundEvents.WOODEN_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.5F, 0.6F);
            player.displayClientMessage(Component.literal("The door is locked. Someone lives here."), true);
            // 0.4.543: if a cane was tapping behind it for this reader (PellAfterlife), it stops.
            PellAfterlife.tried(player,door);
            io.github.knaitoe.theoldesthouse.house.PlaytestLog.refused(player,"door_resident",door.lower);
            return;
        }
        if (LabyrinthData.RETURN.equals(door.destination) || LabyrinthData.HALLWAY_OR_RETURN.equals(door.destination) || Wedges.cameInBy(player, door)) {
            if(NovelVignettes.exitLocked(player,door)||VignetteGate.exitLocked(player,door)){setDoorOpen(player.serverLevel(),door.lower,false,player);VignetteGate.explain(player);return;}
            // An entry door, from inside: it just opens. Walking back out
            // through it is what takes the player back.
            setDoorOpen(player.serverLevel(), door.lower, true, player);
            return;
        }

        if (HouseSavedData.get(server).houseOrigin() == null) {
            locked(player);
            return;
        }
        if (!LabyrinthBuilder.ensureReachable(server)) {
            sticks(player,door);
            return;
        }

        // 0.4.146: friends crossing one door together go into the same vignette, or split where they cannot.
        GroupCrossings.before(player, door);
        // 0.4.394, R3: a fold takes whoever uses it, and the friends behind them, back to a hall already passed (Folds).
        if (Folds.use(player, door)) return;
        String finaleDestination = LabyrinthData.DEALT.equals(door.destination)
                ? (data.deal(player.getUUID(), door) == null ? "" : data.deal(player.getUUID(), door).place())
                : door.destination;
        if (FinaleArchitecture.ID.equals(finaleDestination) || ("place:" + FinaleArchitecture.ID).equals(finaleDestination)) {
            FinaleController.enter(player, door); return;
        }
        LabyrinthPlace place;
        if (LabyrinthData.DEALT.equals(door.destination)) {
            LabyrinthData.Deal dealt = data.deal(player.getUUID(), door);
            if (dealt == null || door.command) {
                LabyrinthDealer.deal(data, player.getUUID(), List.of(door), placeOf(server, door), player.getRandom());
                dealt = data.deal(player.getUUID(), door);
            }
            if (dealt != null && FinaleArchitecture.ID.equals(dealt.place())) { FinaleController.enter(player, door); return; }
            place = dealt == null ? null : LabyrinthPlace.byId(dealt.place());
        } else {
            place = door.destination.startsWith("place:") ? LabyrinthPlace.byId(door.destination.substring(6)) : null;
        }
        if(HouseReadSites.offer(player,door,place))return;
        if(place!=null&&LabyrinthDealer.finishedFor(data,player.getUUID(),place)&&passage(player,door))return;
        // 0.4.151: a private scene that stands once is one reader's at a time; it waits for this one. Scenes with copies choose below.
        if(!door.command&&!SceneInstances.copyable(place)&&SharedVignettes.occupant(server,place,player.getUUID())!=null){taken(player,place);if(!elsewhere(player,door))locked(player);return;}
        // Deeper places are built as explorers approach them; one still under construction holds its door.
        if (place != null && place != LabyrinthPlace.FAMILY_COPY && place != LabyrinthPlace.OLD_CABIN
                && !LabyrinthBuilder.isPlaceReady(server, place)) {
            if (reroute(player, door)) return;
            sticks(player,door);
            return;
        }
        if(place==LabyrinthPlace.BACKSEAT){if(!BackseatSites.enter(player,door))sticks(player,door);return;}
        if(place==LabyrinthPlace.SILO){if(!SiloSites.enter(player,door))sticks(player,door);return;}
        LabyrinthData.Door entry = place == null || place.slot() < 0 ? null : data.door(place.entryDoorId());
        // 0.4.153: a private scene with copies opens onto the copy this reader keeps, or one nobody keeps. An operator's test door keeps the original.
        if(SceneInstances.copyable(place)&&!door.command){
            var chosen=SceneInstances.enter(player,place);
            if(chosen.door()==null){
                if(chosen.waiting()){readying(player,place);return;}
                // 0.4.156: a partner's door stays shut until their diver is at the lake.
                if(chosen.waitsFor()!=null){LakeHousePairs.waits(player,chosen.waitsFor());return;}
                taken(player,place);if(!elsewhere(player,door))locked(player);return;
            }
            entry=chosen.door();
        }
        if(place==LabyrinthPlace.FAMILY_COPY||place==LabyrinthPlace.OLD_CABIN)entry=LiteraryCopies.prepareEntry(player,place);if(place==LabyrinthPlace.BORRASCA){entry=BorrascaSites.prepareEntry(player);if(entry==null){sticks(player,door);return;}}
        if(place!=null&&(LiteraryCabinChoices.closed(data,player.getUUID(),place)||LiteraryVignettes.gone(data,player.getUUID(),place))){if(reroute(player,door))return;locked(player);return;}
        if (entry == null || (place == LabyrinthPlace.RED_ROOM && !RedRoom.prepare(player))) {
            if(reroute(player,door))return;locked(player);
            return;
        }
        if (place == LabyrinthPlace.HIDE_AND_CLAP && !HideAndClap.canEnter(player)) {
            if(reroute(player,door))return;locked(player);
            return;
        }
        if (place == LabyrinthPlace.SHALLOWS && !IndianLakeProgress.canDealShallows(data, player.getUUID())) {
            if(reroute(player,door))return;locked(player);
            return;
        }
        if(place==LabyrinthPlace.PHONE_CANOE&&!PhoneCanoe.canDeal(data,player.getUUID())){if(reroute(player,door))return;locked(player);return;}
        // 0.4.552: the trailer this door opens onto, of the trailers there are (its entry door carries its number).
        if(place==LabyrinthPlace.GOATMAN&&!GoatmanVignette.canEnter(player,SceneInstances.copyOf(entry.id))){
            // 0.4.405: an evening the others are in that has gone too far to join says so, and this reader goes on elsewhere.
            var why=GoatmanVignette.underway(player,null,SceneInstances.copyOf(entry.id));
            if(why!=null){player.displayClientMessage(Component.literal(why),true);io.github.knaitoe.theoldesthouse.house.PlaytestLog.refused(player,"door_underway:"+place.id(),player.blockPosition());if(!elsewhere(player,door))locked(player);return;}
            if(reroute(player,door))return;locked(player);return;}
        if(place==LabyrinthPlace.TED_CAVER&&!CaverVignette.canDeal(data,player.getUUID())){if(reroute(player,door))return;locked(player);return;}
        GroupCrossings.crossed(player, door, place);
        if(OnwardDoors.isOnward(door)){DeerRoad.onward(player,door);StateRoute.onward(player,door);MarshSupper.onward(player,door);BikeNight.onward(player,door);}
        arrive(player, door, entry, place);
    }

    private static boolean rerouting;
    private static boolean passing;

    /** Re-deals a dealt door whose story this reader has finished to an ordinary way on, and takes them through it. */
    private static boolean passage(ServerPlayer player, LabyrinthData.Door door) {
        if (passing || door.command || !LabyrinthData.DEALT.equals(door.destination)) return false;
        LabyrinthPlace here = placeOf(player.server, door);
        if (here == null) return false;
        LabyrinthData data = LabyrinthData.get(player.server);
        VignetteGate.redealt(data, player.getUUID(), door);
        LabyrinthDealer.openWayOn(data, player.getUUID(), door, here, player.getRandom());
        passing = true;
        try {
            use(player, door);
        } finally {
            passing = false;
        }
        return true;
    }

    /**
     * A dealt door that cannot take this player anywhere (a quiet source, a
     * story closed to them, a place still being built) in a place with no other
     * way on opens onto an ordinary way on instead, so going deeper never
     * depends on luck. Returns true when it took them through. A story that is
     * still theirs is behind the door again when they come back (0.4.826).
     */
    private static boolean reroute(ServerPlayer player, LabyrinthData.Door door) {
        if (rerouting || !LabyrinthData.DEALT.equals(door.destination)) return false;
        LabyrinthData data = LabyrinthData.get(player.server);
        LabyrinthPlace here = placeOf(player.server, door);
        if (here == null || here == LabyrinthPlace.FAMILY_COPY || here == LabyrinthPlace.OLD_CABIN
                || LabyrinthDealer.hasWayOn(data, player.getUUID(), here, door)) return false;
        LabyrinthDealer.openWayRound(data, player.getUUID(), door, here, player.getRandom());
        rerouting = true;
        try {
            use(player, door);
        } finally {
            rerouting = false;
        }
        return true;
    }

    /**
     * 0.4.599 (owner, 9 November: "once a player fails a vignette that simply bounces them to the exit, if the vignette is retriable, it
     * should disappear and lead to a normal hallway."): the story that was behind this door failed this reader and put them out, and
     * is gone from it. The door is dealt an ordinary way on, remembered in the hall it stands in, so the same road finds the hall
     * there again; the story is the dealer's to put behind some other door. {@code held}: their way back still ends at this door
     * (they went on by the story's own way on), so the hall's place on their road is one crossing down. A door their own wedge holds
     * keeps what it holds.
     */
    static boolean gone(ServerPlayer player, LabyrinthData.Door door, boolean held) {
        if (door.command || !LabyrinthData.DEALT.equals(door.destination)) return false;
        LabyrinthPlace here = placeOf(player.server, door);
        LabyrinthData data = LabyrinthData.get(player.server);
        if (here == null || Wedges.pin(data, player.getUUID(), door.id) != null) return false;
        LabyrinthDealer.openWayOn(data, player.getUUID(), door, here, player.getRandom(),
                held ? data.nodeKeyBelow(player.getUUID(), here) : data.nodeKey(player.getUUID(), here));
        return true;
    }

    /** 0.4.826: a reader is back in the hall they took a door from. If it led them round a story, the story is behind it again. */
    private static void backIn(ServerPlayer player, LabyrinthData.Waypoint back) {
        LabyrinthData data = LabyrinthData.get(player.server);
        LabyrinthData.Door door = back.door() ? data.doorAt(back.dimension(), BlockPos.containing(back.pos())) : null;
        LabyrinthPlace here = door == null || door.command || !LabyrinthData.DEALT.equals(door.destination) ? null : placeOf(player.server, door);
        if (here != null) LabyrinthDealer.backFrom(data, player.getUUID(), door, here);
    }

    /** A private scene someone else is in: this reader's door opens onto an ordinary way on instead, and the scene waits behind it for them. */
    private static boolean elsewhere(ServerPlayer player, LabyrinthData.Door door) {
        if (rerouting || !LabyrinthData.DEALT.equals(door.destination)) return false;
        LabyrinthPlace here = placeOf(player.server, door);
        if (here == null) return false;
        LabyrinthDealer.openWayRound(LabyrinthData.get(player.server), player.getUUID(), door, here, player.getRandom());
        rerouting = true;
        try {
            use(player, door);
        } finally {
            rerouting = false;
        }
        return true;
    }
    /** Someone else is in the scene and its next copy is still being built: the door stays shut a moment longer. */
    private static void readying(ServerPlayer player, LabyrinthPlace place) {
        var story = WitnessAccount.Story.of(place.id());
        player.displayClientMessage(Component.literal("Someone is already in " + (story == null ? "the room behind this door" : story.title) + ". Another is being made ready for you. Try the door again in a moment."), true);
        io.github.knaitoe.theoldesthouse.house.PlaytestLog.refused(player, "door_readying:" + place.id(), player.blockPosition());
    }
    private static void taken(ServerPlayer player, LabyrinthPlace place) {
        var story = WitnessAccount.Story.of(place.id());
        player.displayClientMessage(Component.literal("Someone is already in " + (story == null ? "the room behind this door" : story.title) + ". It will wait for you."), true);
        io.github.knaitoe.theoldesthouse.house.PlaytestLog.refused(player, "door_taken:" + place.id(), player.blockPosition());
    }

    private static void locked(ServerPlayer player) {
        player.displayClientMessage(Component.literal("The door is locked."), true);
    }
    /** Repeated tries belong to one physical gate and one connection, measured in real time. */
    private record Stuck(String gate,java.util.ArrayDeque<Long> attempts){}
    private static final Map<UUID,Stuck> STUCK=new HashMap<>();
    /** Monotonic nanoseconds; retain all attempts in the rolling minute at this actual gate. */
    public static int constructionAttempts(UUID player,String gate,long now){
        Stuck run=STUCK.get(player);
        if(run==null||!gate.equals(run.gate)){run=new Stuck(gate,new java.util.ArrayDeque<>());STUCK.put(player,run);}
        while(!run.attempts.isEmpty()&&now-run.attempts.peekFirst()>60_000_000_000L)run.attempts.removeFirst();
        run.attempts.addLast(now);return run.attempts.size();
    }
    private static void sticks(ServerPlayer player,LabyrinthData.Door door){
        int attempts=constructionAttempts(player.getUUID(),door.dimension.location()+":"+door.id,System.nanoTime());
        player.displayClientMessage(Component.literal(attempts>=3
                ?"It will give. Try another door, or come back to this one in a minute."
                :"The door sticks. Something is still settling behind it."),true);
        io.github.knaitoe.theoldesthouse.house.PlaytestLog.refused(player,"door_sticks",door.lower);
    }
    /**
     * A story the player stepped back out of. It wakes again once they have been well away from the
     * door (VignetteGate), so say which room it is and what brings it back, without spoiling it.
     */
    private static void quiet(ServerPlayer player, String placeId,BlockPos at) {
        var story = WitnessAccount.Story.of(placeId);
        String room = story == null ? "The room" : story.title;
        player.displayClientMessage(Component.literal(room + " is quiet behind this door. Walk a little way off, then come back."), true);
        io.github.knaitoe.theoldesthouse.house.PlaytestLog.refused(player, "door_quiet:" + placeId,at);
    }

    @Nullable
    private static LabyrinthPlace placeOf(MinecraftServer server, LabyrinthData.Door door) {
        if(door.dimension.equals(HouseDimensions.OUTSIDE)&&SiloSites.protectedPosition(server,door.lower))return LabyrinthPlace.SILO;
        if(door.dimension.equals(HouseDimensions.OUTSIDE)&&BackseatSites.protectedPosition(server,door.lower))return LabyrinthPlace.BACKSEAT;
        if(door.dimension.equals(HouseDimensions.OUTSIDE)&&BorrascaSites.placeAt(server,door.lower)!=null)return LabyrinthPlace.BORRASCA;var copy=door.dimension.equals(HouseDimensions.OUTSIDE)?LiteraryCopies.placeAt(server,door.lower):null;if(copy!=null)return copy;
        BlockPos origin = HouseSavedData.get(server).houseOrigin();
        return origin == null || !io.github.knaitoe.theoldesthouse.house.HouseDimensions.isHouseDimension(door.dimension) ? null : LabyrinthPlaces.placeAt(origin, door.lower);
    }

    /**
     * Through {@code from} into {@code place}: its entry door gets a copy of
     * where the player stands, and the player is shifted to match.
     */
    static void continueFromRead(ServerPlayer player,LabyrinthData.Door from,LabyrinthPlace place) {
        if(HouseReadSites.inside(player)==null)return;
        var entry=LabyrinthData.get(player.server).door(place.entryDoorId());
        var reunion=YardReturns.entry(player,place);if(reunion!=null)entry=reunion;
        if(SceneInstances.copyable(place)){var chosen=SceneInstances.enter(player,place);if(chosen.door()==null){if(chosen.waiting())readying(player,place);else if(chosen.waitsFor()!=null)LakeHousePairs.waits(player,chosen.waitsFor());else taken(player,place);return;}entry=chosen.door();}
        if(entry!=null)arrive(player,from,entry,place,true);
    }
    private static void arrive(ServerPlayer player, LabyrinthData.Door from, LabyrinthData.Door suppliedEntry, LabyrinthPlace place) {arrive(player,from,suppliedEntry,place,false);}
    /**
     * Every scene's own welcome for a reader who has just come through its door, in the order a door has always run them.
     * 0.4.565: a method of its own, so the two-reader checks bring their readers into a scene exactly as a door does
     * (TogetherSceneTests).
     */
    public static void scenesArrived(ServerPlayer p, LabyrinthPlace place, LabyrinthData.Door entry) {
        RedRoom.prepareIfDealt(p, place);
        VignetteThreads.arrived(p, place);
        ModelHome.onArrive(p, place);
        HarriganVignette.onArrive(p, place);
        DrownedTown.onArrive(p, place);
        PreservedCave.onArrive(p, place);
        Shallows.onArrive(p, place);
        PhoneCanoe.onArrive(p,place);
        GoatmanVignette.onArrive(p,place);
        CaverVignette.onArrive(p,place);
        HollowayVignette.onArrive(p,place);
        NovelVignettes.onArrive(p,place);
        ClassicsVignettes.onArrive(p,place);
        HotelVignette.onArrive(p,place);
        LiteraryVignettes.onArrive(p,place);
        FeetUp.onArrive(p,place);
        TrialMarks.arrived(p);
        BlindStretch.onArrive(p,place);
        MotherOfStrays.onArrive(p, place);
        TallGrass.arrived(p, place);
        PellPages.arrived(p, place);
        WitnessAccount.onArrive(p, place);
        LabyrinthEncounters.onArrive(p, place);
        HallWalkers.onArrive(p, place);
        LabyrinthHazards.onArrive(p, place);
        HazardVariety.onArrive(p,place);
        LabyrinthLighting.onArrive(p, place);
        BikeNightHalls.arrived(p, place, entry);
    }

    private static void arrive(ServerPlayer player, LabyrinthData.Door from, LabyrinthData.Door suppliedEntry, LabyrinthPlace place,boolean fromRead) {
        // 0.4.231: a wedge holds this entry open on the hall it was set from; from anywhere else the door stops against it, except into
        // a room people meet in, which takes them in by another of its doors (0.4.239).
        final LabyrinthData.Door entry=Wedges.way(player,from,HotelVignette.destinationEntry(player,from,LakeHouse.destinationEntry(player,suppliedEntry,place),place),place);
        if(entry==null)return;
        // 0.4.559: a companion's scent that led here is spent once its holder goes through (Scents).
        if(place!=null)Scents.arrived(LabyrinthData.get(player.server),player.getUUID(),place);
        MinecraftServer server = player.server;
        ServerLevel fromLevel = fromRead?server.getLevel(from.dimension):player.serverLevel();
        ServerLevel toLevel = server.getLevel(entry.dimension);
        if (toLevel == null) {
            locked(player);
            return;
        }
        LabyrinthData data = LabyrinthData.get(server);
        DomesticDisturbances.prepare(player,toLevel,place,from);
        OnwardDoors.prepare(toLevel,place);
        Rotation turn = rotationFrom(from.facing, entry.facing);

        // Someone else may be standing in this entry's doorway: it stays open
        // for them, and the copied vestibule leaves the cells they occupy.
        if (!othersAtDoor(toLevel, entry.lower, player) && !Wedges.at(toLevel, entry.lower)) setDoorOpen(toLevel, entry.lower, false, null);
        int closed = layBehind(fromLevel, from, toLevel, entry, place, player);
        Vec3 own = shifted(player.position(), from.lower, entry.lower, turn);
        Vec3 target = fromRead?Vec3.atBottomCenterOf(entry.lower.relative(entry.facing.getOpposite(),3)):closed >= 0?OwnEntrance.within(own, entry):own;
        float yaw = fromRead?entry.facing.getOpposite().toYRot():player.getYRot() + angle(turn);

        var returnTo = new LabyrinthData.Waypoint(fromLevel.dimension(), Vec3.atBottomCenterOf(from.lower), from.facing.toYRot(), true);
        // Going on through a scene's way on is leaving that scene, as going back through its entry is. The scene and its
        // way on are one crossing: going back from the hall beyond returns to the door that led into the scene.
        LabyrinthPlace leaving = OnwardDoors.placeOf(from);
        LabyrinthData.Waypoint leftFrom = leaving == null ? null : data.peekReturn(player.getUUID());
        LabyrinthData.Door leavingEntry = leaving == null ? null : SceneInstances.entryOf(data, leaving, from);
        if (leaving != null) depart(player, leaving);
        boolean fromTruantLamp=TruantHospitality.farDoor(from);
        long truantRoute=fromTruantLamp?data.nodeKey(player.getUUID(),TruantPlaces.LAMP):0;
        Consumer<ServerPlayer> arrived = p -> {
            if(fromTruantLamp)TruantHospitality.departed(p,from,truantRoute);
            var current = LabyrinthData.get(p.server);
            if(fromRead)HouseReadSites.left(p);
            if(leftFrom!=null&&leavingEntry!=null)VignetteGate.departed(p,leftFrom,leavingEntry);
            if(leaving==null)current.pushReturn(p.getUUID(), returnTo);
            INSIDE.remove(p.getUUID());
            SHUT_FOR.remove(p.getUUID());
            STEPS.remove(p.getUUID());
            STUCK.remove(p.getUUID());
            setDoorOpen(toLevel, entry.lower, true, p);
            BlockPos manor = HouseSavedData.get(server).houseOrigin();
            ExpeditionRhythm.crossedHazard(p,from);
            if(p.gameMode.getGameModeForPlayer()!=net.minecraft.world.level.GameType.SPECTATOR){VignetteGate.begin(p,place);current.visit(p.getUUID(),place);io.github.knaitoe.theoldesthouse.house.HouseExperience.arrived(p,place);
                io.github.knaitoe.theoldesthouse.house.PlaytestLog.event(p,"arrive","place",place.id(),"kind",place.kind().name().toLowerCase(java.util.Locale.ROOT),"story",WitnessAccount.Story.of(place.id())!=null,"depth",current.returnDepth(p.getUUID()));}
            LabyrinthDealer.arriveAt(current, p.getUUID(), place, manor == null ? 0L : manor.asLong(),
                    p.gameMode.getGameModeForPlayer() != net.minecraft.world.level.GameType.SPECTATOR);
            YardReturns.arrived(p,place);YardCrossings.arrived(p,place);SpeakUp.arrived(p,place);SphinxDream.arrived(p,place);
            if(p.gameMode.getGameModeForPlayer()==net.minecraft.world.level.GameType.SPECTATOR){LabyrinthMaze.forget(p.getUUID());LabyrinthDoorLeaks.send(p);return;}
            scenesArrived(p, place, entry);
            HouseReadSites.prepareNext(p);
            LabyrinthMaze.forget(p.getUUID());
            LabyrinthDoorLeaks.send(p);
        };
        if (toLevel == player.serverLevel()) {
            shift(player, fromRead ? target : landing(player, toLevel, entry, target), yaw);
            arrived.accept(player);
        } else {
            // Looked at in the moment they go: a friend may have come since, or another hall have been laid there for one who opened their own door in the same tick.
            HouseTransitionEvents.beginDoorTransition(player, entry.dimension, fromRead ? null : p -> HouseTransitionEvents.aim(p, landing(p, toLevel, entry, target)), arrived, target, yaw);
        }
    }

    /**
     * Each tick for a player in the House dimension. Returns true when they
     * are in the labyrinth's stack (so the manor's own bounds do not
     * apply), after sending them back if they have come back out through
     * the entry door or wandered off from it.
     */
    public static boolean tickPlayer(ServerPlayer player, BlockPos origin) {
        if (HideAndClap.isLocked(player)) {
            HideAndClap.confineLockedPlayer(player);
            return true;
        }
        if(HouseReadSites.contains(player)){
            STEPS.remove(player.getUUID());
            return true;
        }
        LabyrinthPlace place = placeOf(player, origin);
        if (place == null) {
            STEPS.remove(player.getUUID());
            return false;
        }
        if (isBusy(player)) {
            STEPS.remove(player.getUUID());
            return true;
        }
        LabyrinthData data = LabyrinthData.get(player.server);
        LabyrinthData.Door entry = wayIn(player, place);
        if (entry == null) {
            return true;
        }
        UUID id = player.getUUID();
        DoorStep previous = STEPS.put(id, new DoorStep(place, player.level().dimension(), player.position()));
        LabyrinthData.Door gate = INSIDE.contains(id) ? crossedReturn(player, place, data, previous) : null;
        if (gate != null) {
            if (LiteraryVignettes.retreatLocked(player) || NovelVignettes.exitLocked(player, gate) || VignetteGate.exitLocked(player, gate)) {
                setDoorOpen(player.serverLevel(), gate.lower, false, player);
                shift(player, Vec3.atBottomCenterOf(gate.lower.relative(gate.facing.getOpposite(), 2)), player.getYRot());
                STEPS.remove(id);
                return true;
            }
            INSIDE.remove(id);
            depart(player, place);
            goBack(player, gate, data);
            return true;
        }
        double into = intoRoom(player, entry);
        if((LiteraryVignettes.retreatLocked(player)||NovelVignettes.exitLocked(player,entry)||VignetteGate.exitLocked(player,entry))&&INSIDE.contains(id)&&into<THRESHOLD) {
            setDoorOpen(player.serverLevel(),entry.lower,false,player);
            shift(player,Vec3.atBottomCenterOf(entry.lower.relative(entry.facing.getOpposite(),2)),player.getYRot());
            return true;
        }
        if (into < THRESHOLD) SHUT_FOR.remove(id);
        if (into >= THRESHOLD) {
            // 0.4.158: the room they stand in, the original or their copy, with its own game.
            if (place == LabyrinthPlace.HIDE_AND_CLAP && HideAndClap.arriving(player)) {
                if (HideAndClap.enter(player)) { INSIDE.add(id); VignetteGate.stepped(player,place); return true; }
                goBack(player, entry, data);
                return true;
            }
            INSIDE.add(id);
            VignetteGate.stepped(player,place);
            // Shut once per crossing, so a player who turns back can open it
            // from any reach, and never on another player still in the doorway.
            if (into >= SHUT_BEHIND && !entry.lower.equals(SHUT_FOR.get(id))
                    && !othersAtDoor(player.serverLevel(), entry.lower, player) && !Wedges.at(player.serverLevel(), entry.lower)) {
                SHUT_FOR.put(id, entry.lower);
                // 0.4.819: now and then, for a reader whose drawing from He Did It hangs at home, it is held open instead.
                if (!TheDrawing.holdsOpen(player, entry.lower)) setDoorOpen(player.serverLevel(), entry.lower, false, player);
            }
            if (LabyrinthLoops.isLoop(place)) {
                BlockPos base = LabyrinthPlaces.base(origin, place);
                if (base != null) {
                    LabyrinthLoops.tick(player, place, base);
                }
            }
            if (LabyrinthMaze.isMaze(place)) LabyrinthMaze.tick(player, place, LabyrinthPlaces.base(origin, place));
            return true;
        }
        if (into <= -THRESHOLD) {
            boolean through = INSIDE.remove(id);
            if (through || into <= -wander(entry)) {
                depart(player, place);
                goBack(player, entry, data);
            }
        }
        return true;
    }

    /** The door a reader came into the place they stand in by, their own copy's where it has copies. */
    static @Nullable LabyrinthData.Door wayIn(ServerPlayer player, LabyrinthPlace place) {
        LabyrinthData.Door entry = place==LabyrinthPlace.SILO?SiloSites.entry(player):place==LabyrinthPlace.BACKSEAT?BackseatSites.entry(player):place==LabyrinthPlace.BORRASCA?BorrascaSites.entry(player):place==LabyrinthPlace.FAMILY_COPY||place==LabyrinthPlace.OLD_CABIN?LiteraryCopies.entry(player,place):SceneInstances.entryAt(player,place);
        // 0.4.239: a reader who came in by another door, past a wedged entry, goes back out by that door.
        var reunion=YardReturns.entry(player,place);if(reunion!=null)entry=reunion;
        if (entry != null) entry = Wedges.entryFor(player, place, entry);
        return entry;
    }

    /** The place a player actually stands in, its private sites and copies included; null in the manor or outside every place. */
    public static @Nullable LabyrinthPlace placeOf(ServerPlayer player, BlockPos origin) {
        LabyrinthPlace place = SiloSites.inside(player)?LabyrinthPlace.SILO:BackseatSites.inside(player)?LabyrinthPlace.BACKSEAT:BorrascaSites.placeAt(player.server,player.blockPosition());if(place==null)place=LiteraryCopies.placeAt(player.server,player.blockPosition());
        if(place==null)place=LabyrinthPlaces.placeAt(origin, player.blockPosition());
        return place;
    }

    /**
     * 0.4.402: a reader the House did not move (a command, a respawn) starts from where they stand: no step remembered from before, no
     * entry door shut for them, and inside the room if they are past its doorway (TeleportAnchor).
     */
    public static void settle(ServerPlayer player, @Nullable LabyrinthPlace place) {
        UUID id = player.getUUID();
        STEPS.remove(id); SHUT_FOR.remove(id); INSIDE.remove(id); STUCK.remove(id);
        if (place == null) return;
        LabyrinthData.Door entry = SceneInstances.entryAt(player, place);
        if (entry != null && entry.dimension.equals(player.level().dimension()) && intoRoom(player, entry) >= THRESHOLD) INSIDE.add(id);
    }

    /** An authored forced cut still uses the native visit departure and exact saved return stack. */
    public static boolean finishTakeAndReturn(ServerPlayer player,LabyrinthPlace place){
        var origin=HouseSavedData.get(player.server).houseOrigin();if(origin==null||!player.isAlive()||player.isSpectator()||isBusy(player)||LabyrinthPlaces.placeAt(origin,player.blockPosition())!=place)return false;
        var data=LabyrinthData.get(player.server);var back=data.peekReturn(player.getUUID());if(back==null||player.server.getLevel(back.dimension())==null)return false;
        // A cut happens away from the doorway. Its inverse crossing transform would carry the upstairs offset home.
        depart(player,place);sendBack(player,4,10,24);return true;
    }
    private static void depart(ServerPlayer player, LabyrinthPlace place) {if(place==LabyrinthPlace.SILO)SiloSites.depart(player);if(place==LabyrinthPlace.BORRASCA)BorrascaStory.depart(player);
        if(place==LabyrinthPlace.MOTION_LIGHT)FoyerEncounter.stop(player);
        if(place==LabyrinthPlace.LAKE_HOUSE||place==LabyrinthPlace.LAKE_HOUSE_EMPTY)LakeHouseStory.depart(player);
        if (place == LabyrinthPlace.GHOSTS_SET) GhostsSet.depart(player);
        if (place == LabyrinthPlace.HARRIGAN) HarriganVignette.onDepart(player);
        if (place == LabyrinthPlace.HIDE_AND_CLAP) HideAndClap.departBeforeStarting(player);
        if (place == LabyrinthPlace.SHALLOWS) Shallows.onDepart(player);
        if (place == LabyrinthPlace.REPAIR_VISIT) RepairVisit.depart(player);
        if (place == LabyrinthPlace.PHONE_CANOE) PhoneCanoe.interrupt(player);
        if (place == LabyrinthPlace.GOATMAN) GoatmanVignette.depart(player);
        if (place == LabyrinthPlace.TED_CAVER) CaverVignette.depart(player);
        if (place == LabyrinthPlace.HOLLOWAY_CAMP) HollowayVignette.depart(player);
        if (place == LabyrinthPlace.MOTHER_DEN) MotherCollection.get(player.server).presence(player.getUUID(), false);
    }

    /** A real crossing of an open service doorway, not its infinite plane beside or above the room. */
    private static @Nullable LabyrinthData.Door crossedReturn(ServerPlayer player, LabyrinthPlace place, LabyrinthData data, @Nullable DoorStep previous) {
        if (previous == null || previous.place != place || !previous.dimension.equals(player.level().dimension())) return null;
        int copy = SceneInstances.copyable(place) ? Math.max(0, SceneInstances.at(player.server, place, player.level().dimension(), player.position())) : 0;
        for (var spec : place.doors()) {
            String name = SceneInstances.doorId(place, copy, spec.name());
            if (spec.name().equals("entry") || !LabyrinthData.RETURN.equals(spec.destination())) continue;
            var gate = data.door(name);
            if(gate!=null&&!YardReturns.mayReturn(player,gate))continue;
            if (gate == null || !gate.dimension.equals(player.level().dimension())) continue;
            var state = player.serverLevel().getBlockState(gate.lower);
            if (!(state.getBlock() instanceof DoorBlock) || !state.getValue(DoorBlock.OPEN)) continue;
            Direction inward = gate.facing.getOpposite(), across = inward.getClockWise();
            Vec3 center = Vec3.atBottomCenterOf(gate.lower), before = previous.pos.subtract(center), after = player.position().subtract(center);
            double a = before.x * inward.getStepX() + before.z * inward.getStepZ();
            double b = after.x * inward.getStepX() + after.z * inward.getStepZ();
            if (a <= -THRESHOLD || b > -THRESHOLD || a > 3 || b < -3) continue;
            Vec3 crossing = before.lerp(after, (a + THRESHOLD) / (a - b));
            if (Math.abs(crossing.x * across.getStepX() + crossing.z * across.getStepZ()) <= .8
                    && crossing.y >= -.5 && crossing.y < 2) return gate;
        }
        return null;
    }

    /**
     * 0.4.852: whether somebody stands behind an entry door, in the hall that was laid there for whoever came last, and has not walked in. 0.4.855: also up a stair or on an upper floor of that hall, as high as it is laid. Until then only
     * whoever was less than three blocks up counted, and the others kept the cells they touched and nothing more.
     */
    static boolean behind(Entity player, LabyrinthData.Door entry) {
        double into = intoRoom(player, entry), aside = entry.facing.getAxis() == Direction.Axis.Z ? player.getX() - entry.lower.getX() - .5 : player.getZ() - entry.lower.getZ() - .5;
        double up = player.getY() - entry.lower.getY();
        // Higher up there is no doorway to stand in: there it is the hall itself, or the place's own side of the wall.
        return entry.dimension.equals(player.level().dimension()) && into < (up < UPSTAIRS ? THRESHOLD : 0) && into > -LabyrinthPlaces.VESTIBULE_DEPTH - 1.5
                && Math.abs(aside) <= LabyrinthPlaces.VESTIBULE_HALF_WIDTH + 1 && up > -3 && up < LabyrinthPlaces.VESTIBULE_TOP + 1.5;
    }

    /** From how far over a door's foot one does not simply step down to it again. */
    private static final double UPSTAIRS = 3.0D;

    /** How far the player is past an entry door into its room (negative: out in the vestibule). */
    private static double intoRoom(Entity player, LabyrinthData.Door entry) {
        Direction toRoom = entry.facing.getOpposite();
        return (player.getX() - (entry.lower.getX() + 0.5D)) * toRoom.getStepX()
                + (player.getZ() - (entry.lower.getZ() + 0.5D)) * toRoom.getStepZ();
    }

    /** Back out through an entry door: to the same spot in front of the door they came through. */
    private static void goBack(ServerPlayer player, LabyrinthData.Door entry, LabyrinthData data) {
        UUID id = player.getUUID();
        STEPS.remove(id);
        SHUT_FOR.remove(id);
        LabyrinthData.Door through = YardReturns.through(player, entry);
        for (LabyrinthData.Door door : through == entry ? List.of(entry) : List.of(entry, through)) {
            if (!othersAtDoor(player.serverLevel(), door.lower, player) && !Wedges.at(player.serverLevel(), door.lower)) setDoorOpen(player.serverLevel(), door.lower, false, null);
        }
        LabyrinthData.Waypoint back = data.peekReturn(id);
        Consumer<ServerPlayer> caveDeparture=entry.id.equals(LabyrinthPlace.PRESERVED_CAVE.entryDoorId())?PreservedCave.departure(player):p->{};
        String correspondenceSource=io.github.knaitoe.theoldesthouse.house.HouseExperience.record(data,id).getString("CurrentPlace");
        Consumer<ServerPlayer> confirmedReturn=p->{
            if(!LabyrinthData.get(p.server).consumeReturn(p.getUUID(),back))return;
            Wedges.forgetWay(LabyrinthData.get(p.server),p.getUUID());
            UncannyDiner.returned(p,entry);
            FoyerEncounter.returned(p,entry);
            DeerRoad.returned(p,entry);
            BikeNight.returned(p,entry);
            StateRoute.returned(p,entry);
            MarshSupper.returned(p,entry);
            caveDeparture.accept(p);if(entry.id.equals("borrasca/"+p.getUUID()+"/entry"))BorrascaStory.returned(p);
            INSIDE.remove(p.getUUID());
            io.github.knaitoe.theoldesthouse.house.HouseExperience.returned(p);
            backIn(p,back);
            VignetteGate.departed(p,back,entry);
            io.github.knaitoe.theoldesthouse.house.HouseCorrespondence.returnedSafely(p,correspondenceSource);
        };
        if (back == null) {
            // A missing return stack must never strand the player in the gray
            // once the House has a real labyrinth entrance. The impossible
            // hallway is the stable root of the graph and is always a safer
            // recovery point than silently putting them back inside this room.
            LabyrinthData.Waypoint root = hallwayReturn(data);
            if (root != null) {
                // This is recovery, not a geometrically matched doorway. A
                // naked same-dimension shift is visible no matter how carefully
                // coordinates are chosen, so let the House turn the lights out
                // and make the relocation while the screen is black.
                fadeTo(player, root, 4, 10, 24);
                return;
            }

            // Before the hallway exists there is genuinely nowhere else to
            // recover to, so keep the old local fallback.
            Direction toRoom = entry.facing.getOpposite();
            Vec3 in = Vec3.atBottomCenterOf(entry.lower.relative(toRoom, 2));
            shift(player, in, toRoom.toYRot());
            INSIDE.add(id);
            return;
        }
        if (!back.door()) {
            // A plain spot (a bedside, or where a command took them from):
            // no door lines up with it, so the lights go out instead.
            fadeTo(player, back, 4, 10, 24,confirmedReturn);
            return;
        }
        BlockPos from = BlockPos.containing(back.pos());
        Direction fromFacing = Direction.fromYRot(back.yaw());
        Rotation turn = rotationFrom(fromFacing, entry.facing);
        Vec3 target = shifted(player.position(), through.lower, from, inverse(turn));
        float yaw = player.getYRot() - angle(turn);

        LabyrinthData.Door hallway = data.door("hallway_end");
        if (hallway != null
                && back.dimension().equals(hallway.dimension)
                && from.equals(hallway.lower)) {
            // The generic inverse transform can put a slow/diagonal crossing
            // only a few hundredths of a block past the impossible hallway's
            // valid-volume boundary. Clamp the root return comfortably onto
            // the hallway side while keeping the player's lateral offset and
            // view. Otherwise the next House tick may mistake the player for
            // having stepped outside and eject them to the Overworld.
            target = safeHallwaySide(target, hallway);
        }

        ServerLevel to = player.server.getLevel(back.dimension());
        if (to == null) {
            return;
        }
        target = safeLanding(player, to, target, from, fromFacing, hallway != null && from.equals(hallway.lower));
        if (to == player.serverLevel()) {
            shift(player, target, yaw);
            confirmedReturn.accept(player);
        } else {
            HouseTransitionEvents.beginDoorTransition(player, back.dimension(), null, confirmedReturn, target, yaw);
        }
        // The door they came through has shut behind them.
        playTo(player, SoundEvents.WOODEN_DOOR_CLOSE, Vec3.atCenterOf(from), 0.9F, 0.9F);
    }

    /**
     * The matched spot in front of the door a player returns through, unless it
     * would put them in a wall or (for the impossible hallway) outside the
     * hallway. An entry's vestibule is shared, so after another explorer
     * arrived through a different door it may be wider than this player's own
     * corridor; then they step out just in front of their door instead.
     */
    public static Vec3 safeLanding(ServerPlayer player, ServerLevel level, Vec3 target, BlockPos door, Direction facing, boolean hallway) {
        if (hallway) {
            // The hallway is three blocks wide: keep the step back along it, inside its walls.
            Direction across = facing.getClockWise();
            Vec3 centre = Vec3.atBottomCenterOf(door);
            double side = (target.x - centre.x) * across.getStepX() + (target.z - centre.z) * across.getStepZ();
            double clamped = Math.max(-1.2D, Math.min(1.2D, side));
            target = target.add(across.getStepX() * (clamped - side), 0.0D, across.getStepZ() * (clamped - side));
        }
        level.getChunkAt(BlockPos.containing(target));
        BlockPos origin = HouseSavedData.get(player.server).houseOrigin();
        boolean inside = !hallway || origin == null
                || io.github.knaitoe.theoldesthouse.house.HouseImpossibleHallway.isInsideWalkableVolume(origin, target.x, target.y, target.z);
        AABB body = player.getDimensions(player.getPose()).makeBoundingBox(target);
        // 0.4.854: nor over a drop. Behind the other door they had a floor under them wherever this hall has none.
        if (inside && level.noCollision(player, body.deflate(1.0E-4D)) && carried(player, level, body, target)) {
            return target;
        }
        Vec3 front = Vec3.atBottomCenterOf(door.relative(facing));
        if (!carried(player, level, player.getDimensions(player.getPose()).makeBoundingBox(front), front)) {
            // 0.4.855: nor there, where a platform had been before the door and has gone down since: then the nearest ground straight out from it.
            for (int k = 2; k <= LabyrinthPlaces.VESTIBULE_DEPTH; k++) {
                Vec3 at = upon(player, level, door.relative(facing, k));
                if (at == null) break;
                if (!carried(player, level, player.getDimensions(player.getPose()).makeBoundingBox(at), at)) continue;
                front = at;
                break;
            }
        }
        TheOldestHouse.LOGGER.info("Returning {} in front of {} instead of the blocked matched spot ({}, {}, {}).",
                player.getGameProfile().getName(), door.toShortString(),
                String.format(Locale.ROOT, "%.2f", target.x), String.format(Locale.ROOT, "%.2f", target.y), String.format(Locale.ROOT, "%.2f", target.z));
        return front;
    }

    /**
     * Stable recovery point for the labyrinth graph: safely inside the
     * impossible hallway, one and a half blocks in front of its far door.
     */
    @Nullable
    public static LabyrinthData.Waypoint hallwayReturn(LabyrinthData data) {
        LabyrinthData.Door hallway = data.door("hallway_end");
        if (hallway == null) {
            return null;
        }
        Vec3 centre = Vec3.atBottomCenterOf(hallway.lower);
        Vec3 safe = centre.add(
                hallway.facing.getStepX() * 1.5D,
                0.0D,
                hallway.facing.getStepZ() * 1.5D
        );
        return new LabyrinthData.Waypoint(
                hallway.dimension,
                safe,
                hallway.facing.toYRot(),
                false
        );
    }

    private static Vec3 safeHallwaySide(Vec3 target, LabyrinthData.Door hallway) {
        Vec3 centre = Vec3.atBottomCenterOf(hallway.lower);
        Vec3 delta = target.subtract(centre);
        double along = delta.x * hallway.facing.getStepX() + delta.z * hallway.facing.getStepZ();
        if (along >= 1.0D) {
            return target;
        }
        double push = 1.0D - along;
        return target.add(
                hallway.facing.getStepX() * push,
                0.0D,
                hallway.facing.getStepZ() * push
        );
    }

    /**
     * Back the way the player came, under a fade: the lights going out.
     * Used when a vignette throws them out.
     */
    public static void sendBack(ServerPlayer player, int fadeIn, int hold, int fadeOut) {
        sendBack(player,fadeIn,hold,fadeOut,p->{ });
    }

    /** Completion runs only after the native move succeeds and the original return is consumed. */
    public static boolean sendBack(ServerPlayer player, int fadeIn, int hold, int fadeOut,Consumer<ServerPlayer> arrived) {
        if (!player.isAlive() || isBusy(player)) {
            return false;
        }
        LabyrinthData data = LabyrinthData.get(player.server);
        LabyrinthData.Waypoint back = data.peekReturn(player.getUUID());
        LabyrinthData.Waypoint target;
        if (back == null) {
            LabyrinthData.Door junction = data.door(LabyrinthPlace.JUNCTION.entryDoorId());
            if (junction == null) {
                return false;
            }
            target = insideRoom(junction);
        } else if (back.door()) {
            BlockPos from = BlockPos.containing(back.pos());
            Direction fromFacing = Direction.fromYRot(back.yaw());
            target = new LabyrinthData.Waypoint(back.dimension(),
                    Vec3.atBottomCenterOf(from.relative(fromFacing)), fromFacing.getOpposite().toYRot(), false);
        } else {
            target = back;
        }
        VignetteGate.carriedOut(player);
        fadeTo(player, target, fadeIn, hold, fadeOut,p->{
            if(back!=null)LabyrinthData.get(p.server).consumeReturn(p.getUUID(),back);
            INSIDE.remove(p.getUUID());
            // 0.4.599: a story that failed them is gone from the door they took (VignetteGate.failed).
            VignetteGate.sentBack(p,back);
            arrived.accept(p);
        });
        return true;
    }

    /**
     * 0.4.394, R3 (Folds): through a fold, under the fade, out of the door this reader took {@code back} crossings ago, in front of it
     * and facing into its hall, as if they had just come back through it. It has shut behind them.
     */
    static boolean fold(ServerPlayer player, LabyrinthData.Door door, LabyrinthData.Waypoint landing, int back) {
        if (!player.isAlive() || isBusy(player) || player.server.getLevel(landing.dimension()) == null) return false;
        BlockPos left = BlockPos.containing(landing.pos());
        Direction into = Direction.fromYRot(landing.yaw());
        var target = new LabyrinthData.Waypoint(landing.dimension(), Vec3.atBottomCenterOf(left.relative(into)), into.toYRot(), false);
        setDoorOpen(player.serverLevel(), door.lower, false, player);
        fadeTo(player, target, 4, 10, 24, p -> {
            STEPS.remove(p.getUUID());
            INSIDE.add(p.getUUID());
            Folds.arrived(p, landing, back);
            playTo(p, SoundEvents.WOODEN_DOOR_CLOSE, Vec3.atCenterOf(left), 0.9F, 0.9F);
        });
        return true;
    }

    /** Fades out, moves the player while the screen is dark, and fades back in. */
    private static void fadeTo(ServerPlayer player, LabyrinthData.Waypoint target, int fadeIn, int hold, int fadeOut) {
        fadeTo(player,target,fadeIn,hold,fadeOut,p->{ });
    }
    private static void fadeTo(ServerPlayer player, LabyrinthData.Waypoint target, int fadeIn, int hold, int fadeOut,Consumer<ServerPlayer> arrived) {
        HousePackets.send(player, new HouseFadePayload(fadeIn, hold, fadeOut));
        FADING.put(player.getUUID(), new Pending(player, player.serverLevel().dimension(), target, arrived, new int[]{Math.max(1, fadeIn)}));
    }

    /**
     * Wakes a sleeper somewhere deeper: in a gray place they never walked
     * to, facing away from its door, with the way back leading first to the
     * bed they slept in.
     */
    public static void wakeDeeper(ServerPlayer player) {
        MinecraftServer server = player.server;
        player.stopSleepInBed(false, true);
        BlockPos origin = HouseSavedData.get(server).houseOrigin();
        if (origin == null || isBusy(player)) {
            return;
        }
        LabyrinthData data = LabyrinthData.get(server);
        LabyrinthPlace place = player.getRandom().nextBoolean() ? LabyrinthPlace.JUNCTION : LabyrinthPlace.GRAY_CORRIDOR;
        BlockPos base = LabyrinthPlaces.base(origin, place);
        LabyrinthData.Door entry = place==LabyrinthPlace.FAMILY_COPY||place==LabyrinthPlace.OLD_CABIN?LiteraryCopies.entry(player,place):data.door(place.entryDoorId());
        ServerLevel level = entry == null ? null : server.getLevel(entry.dimension);
        if (base == null || level == null) {
            return;
        }
        var back = new LabyrinthData.Waypoint(player.serverLevel().dimension(), player.position(), player.getYRot(), false);
        HousePackets.send(player, new HouseFadePayload(0, 40, 60));
        // 0.4.852: in the gray corridor a block farther on, where every one of its mazes is open; the block before is a wall in more than half of them.
        Vec3 to = Vec3.atBottomCenterOf(base.offset(0, 0, place == LabyrinthPlace.JUNCTION ? -9 : -22));
        travelAbsolute(player,new LabyrinthData.Waypoint(level.dimension(),to,Direction.NORTH.toYRot(),false),p->{
            var current=LabyrinthData.get(p.server);current.pushReturn(p.getUUID(),back);
            if(!othersAtDoor(level,entry.lower,p)&&!Wedges.at(level,entry.lower))setDoorOpen(level,entry.lower,false,null);
            if(p.gameMode.getGameModeForPlayer()!=net.minecraft.world.level.GameType.SPECTATOR)current.visit(p.getUUID(),place);
            LabyrinthDealer.dealPlace(current,p.getUUID(),place,p.getRandom());INSIDE.add(p.getUUID());
            RedRoom.prepareIfDealt(p,place);LabyrinthLighting.onArrive(p,place);
        });
    }

    /** Takes a player to the junction from wherever they are, remembering where that was. */
    public static boolean goToJunction(ServerPlayer player) {
        if (!LabyrinthBuilder.ensureReachable(player.server) || isBusy(player)) {
            return false;
        }
        LabyrinthData data = LabyrinthData.get(player.server);
        LabyrinthData.Door junction = data.door(LabyrinthPlace.JUNCTION.entryDoorId());
        if (junction == null) {
            return false;
        }
        var back = new LabyrinthData.Waypoint(player.serverLevel().dimension(), player.position(), player.getYRot(), false);
        return travelAbsolute(player, insideRoom(junction),p->{LabyrinthData.get(p.server).pushReturn(p.getUUID(),back);INSIDE.add(p.getUUID());});
    }

    /** 0.4.306: an operator's playtest shortcut: two blocks inside a place's entry door, the way back kept as for the junction. */
    public static boolean goToPlace(ServerPlayer player, LabyrinthPlace place) {
        if (isBusy(player)) return false;
        LabyrinthData.Door entry = LabyrinthData.get(player.server).door(place.entryDoorId());
        if (entry == null) return false;
        var back = new LabyrinthData.Waypoint(player.serverLevel().dimension(), player.position(), player.getYRot(), false);
        return travelAbsolute(player, insideRoom(entry),p->{LabyrinthData.get(p.server).pushReturn(p.getUUID(),back);INSIDE.add(p.getUUID());});
    }

    /** Two blocks inside a place from its entry door, facing into the room. */
    static LabyrinthData.Waypoint insideRoom(LabyrinthData.Door entry) {
        Direction toRoom = entry.facing.getOpposite();
        return new LabyrinthData.Waypoint(entry.dimension, Vec3.atBottomCenterOf(entry.lower.relative(toRoom, 2)), toRoom.toYRot(), false);
    }

    private static boolean travelAbsolute(ServerPlayer player, LabyrinthData.Waypoint target,Consumer<ServerPlayer> arrived) {
        ServerLevel to = player.server.getLevel(target.dimension());
        if (to == null || !player.isAlive()) {
            return false;
        }
        if (to == player.serverLevel()) {
            shift(player, target.pos(), target.yaw());
            arrived.accept(player);
            return true;
        } else {
            return HouseTransitionEvents.beginDoorTransition(player, target.dimension(), null, arrived, target.pos(), target.yaw());
        }
    }

    // ------------------------------------------------------------------
    // The shift, and the copy behind the door

    /**
     * Moves the player within their dimension through the shared seamless
     * House teleporter.
     */
    static void shift(ServerPlayer player, Vec3 to, float yaw) {
        HouseInternalTeleport.shift(player, to, yaw);
    }

    /** The turn that lines a door up with another: the one taking {@code from} to {@code to}. */
    public static Rotation rotationFrom(Direction from, Direction to) {
        for (Rotation rotation : Rotation.values()) {
            if (rotation.rotate(from) == to) {
                return rotation;
            }
        }
        return Rotation.NONE;
    }

    public static Rotation inverse(Rotation rotation) {
        return switch (rotation) {
            case CLOCKWISE_90 -> Rotation.COUNTERCLOCKWISE_90;
            case COUNTERCLOCKWISE_90 -> Rotation.CLOCKWISE_90;
            default -> rotation;
        };
    }

    /** Degrees of yaw a turn adds. */
    public static float angle(Rotation rotation) {
        return switch (rotation) {
            case NONE -> 0.0F;
            case CLOCKWISE_90 -> 90.0F;
            case CLOCKWISE_180 -> 180.0F;
            case COUNTERCLOCKWISE_90 -> -90.0F;
        };
    }

    public static Vec3 rotate(Vec3 v, Rotation rotation) {
        return switch (rotation) {
            case NONE -> v;
            case CLOCKWISE_90 -> new Vec3(-v.z, v.y, v.x);
            case CLOCKWISE_180 -> new Vec3(-v.x, v.y, -v.z);
            case COUNTERCLOCKWISE_90 -> new Vec3(v.z, v.y, -v.x);
        };
    }

    /** The same spot relative to {@code to} as {@code pos} is to {@code from}, turned by {@code turn}. */
    public static Vec3 shifted(Vec3 pos, BlockPos from, BlockPos to, Rotation turn) {
        Vec3 fromCentre = new Vec3(from.getX() + 0.5D, from.getY(), from.getZ() + 0.5D);
        Vec3 toCentre = new Vec3(to.getX() + 0.5D, to.getY(), to.getZ() + 0.5D);
        return toCentre.add(rotate(pos.subtract(fromCentre), turn));
    }

    /**
     * Lays the hall somebody leaves by {@code from} in behind the door they come out of, as far as {@code place} takes it. Returns how high the
     * place's own closed way in is, where it has one (OwnEntrance), and else -1.
     */
    public static int layBehind(ServerLevel fromLevel, LabyrinthData.Door from, ServerLevel toLevel, LabyrinthData.Door entry,
            @Nullable LabyrinthPlace place, @Nullable ServerPlayer arriving) {
        Rotation turn = rotationFrom(from.facing, entry.facing);
        // A door inside a standing room (the hotel's own 217) keeps the room as built: nothing is copied over its corridor.
        // 0.4.837: nor over a way in that is closed and of the place's own making; what can be seen through the open door is laid inside it (OwnEntrance).
        int closed = OwnEntrance.top(toLevel, place, entry);
        // 0.4.838: out of doors the hall lies inside a house of the place's own, which an arrival leaves standing round it (ArrivalHouses).
        HouseShape house = entry.dimension.equals(HouseDimensions.OUTSIDE) && entry.facing == Direction.SOUTH ? ArrivalHouses.of(place) : null;
        BoundingBox v = LabyrinthPlaces.localVestibule();
        if (Wedges.otherWay(entry)) copyVestibule(fromLevel, from, toLevel, entry, turn, arriving, Wedges.WAY_HALF_WIDTH, 1, Wedges.WAY_DEPTH, house);
        else if (closed >= 0) lay(fromLevel, from, toLevel, entry, turn, arriving, OwnEntrance.HALF_WIDTH, 1, OwnEntrance.DEPTH, closed, null);
        else if (!HotelVignette.withinRoom(entry)&&!YardReturns.fixedEntrance(entry))
            copyVestibule(fromLevel, from, toLevel, entry, turn, arriving, LabyrinthPlaces.VESTIBULE_HALF_WIDTH, 0, v.maxZ() - v.minZ(), house);
        // 0.4.851: the reunion's three doors stand in one house, and only one of them in its middle.
        if (house != null) ArrivalHouses.complete(toLevel, YardReturns.fixedEntrance(entry) ? YardReturns.foot(entry) : entry.lower.north(), house);
        return closed;
    }

    /**
     * Copies the wall around {@code from} and what lies in front of it (the
     * side the player is on) in behind {@code entry}, turned to line up.
     */
    static void copyVestibule(ServerLevel fromLevel, LabyrinthData.Door from, ServerLevel toLevel, LabyrinthData.Door entry, Rotation turn) {
        copyVestibule(fromLevel, from, toLevel, entry, turn, null);
    }

    /** As above, leaving every cell another player (not {@code arriving}) stands in or against untouched. */
    public static void copyVestibule(ServerLevel fromLevel, LabyrinthData.Door from, ServerLevel toLevel, LabyrinthData.Door entry, Rotation turn,
            @Nullable ServerPlayer arriving) {
        copyVestibule(fromLevel, from, toLevel, entry, turn, arriving, LabyrinthPlaces.VESTIBULE_HALF_WIDTH);
    }

    /** As above, copying only the columns within {@code halfWidth} of the door (a walled entry hall needs no more). */
    public static void copyVestibule(ServerLevel fromLevel, LabyrinthData.Door from, ServerLevel toLevel, LabyrinthData.Door entry, Rotation turn,
            @Nullable ServerPlayer arriving, int halfWidth) {
        BoundingBox v = LabyrinthPlaces.localVestibule();
        copyVestibule(fromLevel, from, toLevel, entry, turn, arriving, halfWidth, 0, v.maxZ() - v.minZ());
    }

    /** As above, copying only {@code kFrom} to {@code kTo} blocks out from the door (0.4.239: behind a room's own wall, a short stretch). */
    public static void copyVestibule(ServerLevel fromLevel, LabyrinthData.Door from, ServerLevel toLevel, LabyrinthData.Door entry, Rotation turn,
            @Nullable ServerPlayer arriving, int halfWidth, int kFrom, int kTo) {
        copyVestibule(fromLevel, from, toLevel, entry, turn, arriving, halfWidth, kFrom, kTo, null);
    }

    private static void copyVestibule(ServerLevel fromLevel, LabyrinthData.Door from, ServerLevel toLevel, LabyrinthData.Door entry, Rotation turn,
            @Nullable ServerPlayer arriving, int halfWidth, int kFrom, int kTo, @Nullable HouseShape house) {
        // 0.4.121: an arrival built into a scene's own shell (the yacht's deckhouse) takes the copy only as high as its doorway.
        int top = LabyrinthPlace.ELK_CARCASSES.entryDoorId().equals(entry.id) ? ElkCarcassMap.ARRIVAL_TOP : LabyrinthPlaces.localVestibule().maxY();
        lay(fromLevel, from, toLevel, entry, turn, arriving, halfWidth, kFrom, kTo, top, house);
        if(entry.dimension.equals(HouseDimensions.OUTSIDE))NovelRooms.safeApproach(toLevel,entry.lower.north(),house);
    }

    /** The copying itself, no higher than {@code top} over the door's foot, and nothing round it (0.4.837: a way in that is closed already has all it needs). */
    private static void lay(ServerLevel fromLevel, LabyrinthData.Door from, ServerLevel toLevel, LabyrinthData.Door entry, Rotation turn,
            @Nullable ServerPlayer arriving, int halfWidth, int kFrom, int kTo, int top, @Nullable HouseShape house) {
        // What touches somebody who is there stays as it is, and on their way to the door nothing is set into what is open; nor is the stair taken away that they have climbed.
        List<AABB> occupied = new ArrayList<>(), ways = new ArrayList<>();
        Map<BlockPos, Double> treads = new HashMap<>();
        for (LivingEntity other : company(toLevel, entry, arriving)) {
            occupied.add(other.getBoundingBox().inflate(0.75D, 0.5D, 0.75D));
            if (behind(other, entry)) wayToTheDoor(toLevel, entry, other, ways, treads);
        }
        // Where the one who comes will stand is open, whoever is beside it; and from there up to the door's own level, where they had opened theirs from farther down (landing).
        AABB comes = arriving == null ? null : arriving.getBoundingBox().move(shifted(arriving.position(), from.lower, entry.lower, turn).subtract(arriving.position()));
        if (comes != null) comes = comes.expandTowards(0.0D, Math.max(0.0D, entry.lower.getY() - comes.minY), 0.0D);
        Direction f = from.facing;
        Direction fSide = f.getClockWise();
        Direction g = entry.facing;
        Direction gSide = g.getClockWise();
        BoundingBox v = LabyrinthPlaces.localVestibule();
        BlockPos base = entry.lower.north();
        HallFloor floor = null;
        for (int s = Math.max(v.minX(), -halfWidth); s <= Math.min(v.maxX(), halfWidth); s++) {
            for (int y = v.minY(); y <= top; y++) {
                for (int k = Math.max(0, kFrom); k <= Math.min(kTo, v.maxZ() - v.minZ()); k++) {
                    BlockPos src = from.lower.relative(f, k).relative(fSide, s).above(y);
                    BlockPos dst = entry.lower.relative(g, k).relative(gSide, s).above(y);
                    if (toLevel.isOutsideBuildHeight(dst) || !Chunks.here(fromLevel, src)) {
                        continue;
                    }
                    if (house != null && house.keeps(dst.getX() - base.getX(), y, dst.getZ() - base.getZ())) continue;
                    BlockState state = house == null ? null : house.at(dst.getX() - base.getX(), y, dst.getZ() - base.getZ());
                    if (state == null) {
                        state = fromLevel.getBlockState(src).rotate(turn);
                        if (house == null && entry.dimension.equals(HouseDimensions.OUTSIDE)) state=ScenePlaytestRepairs.arrivalSkin(new BlockPos(s,y,k+v.minZ()),state);
                    }
                    // 0.4.854: nothing is laid farther down, so whatever carries nobody is a floor missing too: a ladder, or water with no bed under it here.
                    if(y==-1&&!carries(toLevel,dst,state)&&(state.getFluidState().isEmpty()||!carries(toLevel,dst.below(),toLevel.getBlockState(dst.below())))){
                        // 0.4.855: nor does the floor of whichever hall was laid there before show in it.
                        if(floor==null)floor=new HallFloor(fromLevel,from);
                        state=floor.under(src).rotate(turn);
                    }
                    AABB cell = new AABB(dst);
                    Double tread = y < 0 ? null : treads.get(dst);
                    boolean step = tread != null && !bears(toLevel, dst, state, tread);
                    if (step || occupied.stream().anyMatch(cell::intersects) || stays(toLevel, dst, state, y) && ways.stream().anyMatch(cell::intersects)) {
                        // A step is taken out from under whoever comes, and not from beside them.
                        if (y < 0 || comes == null || !comes.deflate(step ? 1.0E-4D : 0.0D).intersects(cell) || state.isCollisionShapeFullBlock(toLevel, dst)) continue;
                        // Something thin they stood against in their own hall is not set into somebody else's way.
                        if (!state.getCollisionShape(toLevel, dst).isEmpty()) state = Blocks.AIR.defaultBlockState();
                    }
                    if (y < 0) HallFloor.bed(toLevel, dst, state, FLAGS);
                    if (toLevel.getBlockState(dst) != state) {
                        toLevel.setBlock(dst, state, FLAGS);
                    }
                }
            }
        }
    }

    /** Everybody else who is near a door, and the animals that belong to somebody. */
    private static List<LivingEntity> company(ServerLevel level, LabyrinthData.Door entry, @Nullable ServerPlayer arriving) {
        List<LivingEntity> out = new ArrayList<>();
        for (ServerPlayer other : level.players()) {
            if (other != arriving && !other.isSpectator() && other.distanceToSqr(Vec3.atCenterOf(entry.lower)) < 144.0D) out.add(other);
        }
        out.addAll(level.getEntitiesOfClass(TamableAnimal.class, new AABB(entry.lower).inflate(11.0D), ComingBack::somebodys));
        return out;
    }

    /**
     * 0.4.854: what a body takes up on its way from where somebody stands behind a door to that door. The hall there is laid anew for each who comes, and whoever had gone a few steps to the side was left the cells they touched and no
     * more: a friend who came by a narrower hall walled them in. If one does not walk from where they are, it is all that lies between.
     * <p>
     * 0.4.855: for somebody upstairs it is also the way they have come up by, with what carries them on it ({@code treads}: each such cell, and the height one stands at on it). The shortest way down may be over an edge.
     */
    private static void wayToTheDoor(ServerLevel level, LabyrinthData.Door entry, LivingEntity other, List<AABB> ways, Map<BlockPos, Double> treads) {
        BlockPos front = entry.lower.relative(entry.facing);
        AABB body = other.getBoundingBox();
        BlockPos[] stands = BlockPos.betweenClosedStream(BlockPos.containing(body.minX + 0.01D, body.minY + 0.01D, body.minZ + 0.01D),
                BlockPos.containing(body.maxX - 0.01D, body.minY + 0.01D, body.maxZ - 0.01D)).map(BlockPos::immutable).toArray(BlockPos[]::new);
        List<OnFoot.Step> way = new ArrayList<>(OnFoot.way(level, hallBehind(entry), rightBefore(entry), stands));
        if (other.getY() - entry.lower.getY() >= UPSTAIRS) {
            way.addAll(OnFoot.way(level, hallBehind(entry), at -> Math.abs(at.y() - other.getY()) < 1.3D
                    && List.of(stands).stream().anyMatch(cell -> cell.getX() == at.x() && cell.getZ() == at.z()), front));
            for (OnFoot.Step step : way) {
                OnFoot.Spot spot = step.at();
                BlockPos foot = BlockPos.containing(spot.x(), spot.y() + 0.001D, spot.z());
                for (int down = 0; down <= 1; down++) {
                    BlockPos at = foot.below(down);
                    if (bears(level, at, level.getBlockState(at), spot.y())) treads.put(at, spot.y());
                }
            }
        } else if (way.isEmpty()) {
            ways.add(body.minmax(new AABB(front).expandTowards(0.0D, 0.8D, 0.0D)).inflate(0.1D, 0.5D, 0.1D));
        }
        for (OnFoot.Step step : way) {
            OnFoot.Spot spot = step.at();
            ways.add(new AABB(spot.x() + 0.2D, spot.y(), spot.z() + 0.2D, spot.x() + 0.8D, step.high() + 1.8D, spot.z() + 0.8D).inflate(0.75D, 0.5D, 0.75D));
        }
    }

    /** Whether somebody in the middle of its cell stands on a block at that height, or hangs on it there. */
    private static boolean bears(ServerLevel level, BlockPos at, BlockState state, double y) {
        return state.is(BlockTags.CLIMBABLE) && y >= at.getY() - 0.02D && y < at.getY() + 1.02D
                || state.getCollisionShape(level, at).toAabbs().stream().anyMatch(part -> Math.abs(at.getY() + part.maxY - y) < 0.02D
                        && part.maxX > 0.21D && part.minX < 0.79D && part.maxZ > 0.21D && part.minZ < 0.79D);
    }

    /** All that is laid behind a door. */
    private static BoundingBox hallBehind(LabyrinthData.Door entry) {
        Direction side = entry.facing.getClockWise();
        BlockPos front = entry.lower.relative(entry.facing);
        int wide = LabyrinthPlaces.VESTIBULE_HALF_WIDTH;
        return BoundingBox.fromCorners(front.relative(side, -wide).below(),
                front.relative(entry.facing, LabyrinthPlaces.VESTIBULE_DEPTH).relative(side, wide).above(LabyrinthPlaces.VESTIBULE_TOP));
    }

    /** Whether somebody stands right before a door. */
    private static Predicate<OnFoot.Spot> rightBefore(LabyrinthData.Door entry) {
        BlockPos front = entry.lower.relative(entry.facing);
        return at -> at.x() == front.getX() && at.z() == front.getZ() && Math.abs(at.y() - front.getY()) < 1.0D;
    }

    /**
     * 0.4.854: where somebody is set down behind the door they come out of: as they stood before the one they opened, wherever there is room for them, something under them and a way to the door. Of their hall nothing is laid that lies more
     * than a block under the door's foot, and whoever had opened theirs from farther down a stair was set into the floor there or under it. Out of doors nothing is under that floor. They stand on it; and where they cannot, right before the door.
     */
    public static Vec3 landing(ServerPlayer player, ServerLevel level, LabyrinthData.Door entry, Vec3 at) {
        if (player.isSpectator() || stands(player, level, entry, at)) return at;
        Vec3 floor = new Vec3(at.x, entry.lower.getY(), at.z);
        if (at.y < floor.y && stands(player, level, entry, floor)) return floor;
        BlockPos front = entry.lower.relative(entry.facing);
        Vec3 before = upon(player, level, front);
        if (before != null) return before;
        for (BlockPos cell : List.of(front, front.above())) level.setBlock(cell, Blocks.AIR.defaultBlockState(), FLAGS);
        return Vec3.atBottomCenterOf(front);
    }

    /** In the middle of a cell, or on top of what lies there and is no higher than a step (0.4.855: a square of carpet before a door was taken out for everybody); null where there is no room for them. */
    @Nullable
    private static Vec3 upon(ServerPlayer player, ServerLevel level, BlockPos cell) {
        Vec3 at = Vec3.atBottomCenterOf(cell);
        for (double up : new double[]{0.0D, Math.max(0.0D, level.getBlockState(cell).getCollisionShape(level, cell).max(Direction.Axis.Y))}) {
            if (up <= 0.6D && level.noCollision(player, player.getDimensions(player.getPose()).makeBoundingBox(at.add(0.0D, up, 0.0D)).deflate(1.0E-4D))) return at.add(0.0D, up, 0.0D);
        }
        return null;
    }

    private static boolean stands(ServerPlayer player, ServerLevel level, LabyrinthData.Door entry, Vec3 at) {
        AABB body = player.getDimensions(player.getPose()).makeBoundingBox(at);
        return level.noCollision(player, body.deflate(1.0E-4D)) && carried(player, level, body, at)
                && !OnFoot.shutIn(level, hallBehind(entry), rightBefore(entry), Integer.MAX_VALUE, BlockPos.containing(at.x, at.y + 0.2D, at.z));
    }

    /** Whether somebody set down there has something to hold on to, or something under them before a fall would hurt. */
    private static boolean carried(ServerPlayer player, ServerLevel level, AABB body, Vec3 at) {
        return player.getAbilities().flying || level.getBlockState(BlockPos.containing(at)).is(BlockTags.CLIMBABLE)
                || Entity.collideBoundingBox(player, new Vec3(0.0D, -3.0D, 0.0D), body, level, List.of()).y > -2.99D;
    }

    /** Whether somebody stands on it who stands in the middle of its cell. */
    static boolean carries(ServerLevel level, BlockPos at, BlockState state) {
        return state.getCollisionShape(level, at).max(Direction.Axis.Y, 0.5D, 0.5D) > 0.0D;
    }

    /** Whether a cell on somebody's way keeps what is in it: no floor is taken there, and nothing higher than a rug is set into what is open. */
    private static boolean stays(ServerLevel level, BlockPos at, BlockState next, int y) {
        if (y < 0) return !next.isCollisionShapeFullBlock(level, at);
        return next.getCollisionShape(level, at).max(Direction.Axis.Y) > 0.13D && !level.getBlockState(at).isCollisionShapeFullBlock(level, at);
    }

    /** Whether a player other than {@code self} is in or just either side of this door, and not on their way out through it in the same moment (0.4.851: two who went home side by side each left it open for the other). */
    static boolean othersAtDoor(ServerLevel level, BlockPos lower, @Nullable ServerPlayer self) {
        Vec3 centre = Vec3.atBottomCenterOf(lower);
        for (ServerPlayer other : level.players()) {
            if (other == self || other.isSpectator() || other.isRemoved() || HouseTransitionEvents.isPending(other)) continue;
            double dx = other.getX() - centre.x, dz = other.getZ() - centre.z, dy = other.getY() - centre.y;
            if (dx * dx + dz * dz <= DOORWAY_COMPANY * DOORWAY_COMPANY && dy > -2.5D && dy < 2.5D) return true;
        }
        return false;
    }

    static void setDoorOpen(ServerLevel level, BlockPos lower, boolean open, @Nullable ServerPlayer hearer) {
        // 0.4.231: shut hard on a wedge, the wedge skids loose.
        if (!open && Wedges.at(level, lower)) Wedges.knockLoose(level, lower);
        boolean changed = false;
        for (BlockPos half : new BlockPos[]{lower, lower.above()}) {
            BlockState state = level.getBlockState(half);
            if (state.getBlock() instanceof DoorBlock && state.getValue(DoorBlock.OPEN) != open) {
                level.setBlock(half, state.setValue(DoorBlock.OPEN, open), FLAGS);
                changed = true;
            }
        }
        if (changed) {
            level.playSound(null, lower, open ? SoundEvents.WOODEN_DOOR_OPEN : SoundEvents.WOODEN_DOOR_CLOSE,
                    SoundSource.BLOCKS, 1.0F, level.getRandom().nextFloat() * 0.1F + 0.9F);
            DoorSounds.changed(level, lower, open);
        }
    }

    // ------------------------------------------------------------------
    // Ticking: carving, fades, and leaks under doors

    public static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        LabyrinthBuilder.tick(server);

        if (!FADING.isEmpty()) {
            Iterator<Map.Entry<UUID, Pending>> it = FADING.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<UUID, Pending> entry = it.next();
                Pending pending = entry.getValue();
                if (--pending.ticks()[0] > 0) {
                    continue;
                }
                it.remove();
                ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
                ServerLevel level = server.getLevel(pending.target().dimension());
                if (player != pending.source() || !player.isAlive() || player.isRemoved() || level == null
                        || !player.serverLevel().dimension().equals(pending.dimension()) || HouseTransitionEvents.isPending(player)) {
                    continue;
                }
                // 0.4.852: the bed they slept in may stand in another reader's room by now, or in the wall around it.
                Vec3 pos = ComingBack.landing(player, level, pending.target().pos());
                var companions = io.github.knaitoe.theoldesthouse.opening.CompanionOrders.followingAll(player);
                player.stopRiding();
                player.teleportTo(level, pos.x, pos.y, pos.z, pending.target().yaw(), 0.0F);
                if(player.serverLevel()!=level || player.position().distanceToSqr(pos)>0.01D)continue;
                // A forced cut runs after the native listener's tick. The first acknowledged
                // packet must use the landing baseline, as the ordinary internal doors do.
                player.connection.resetPosition();
                player.setDeltaMovement(Vec3.ZERO);
                player.resetFallDistance();
                for(var companion:companions)io.github.knaitoe.theoldesthouse.opening.CompanionOrders.followAcross(companion,player);
                pending.arrived().accept(player);
            }
        }
        clearCommandDoors(server, null);
    }

    private static void playTo(ServerPlayer player, SoundEvent sound, Vec3 at, float volume, float pitch) {
        player.connection.send(new ClientboundSoundPacket(
                BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound), SoundSource.BLOCKS,
                at.x, at.y, at.z, volume, pitch, player.getRandom().nextLong()));
    }

    // ------------------------------------------------------------------
    // The impossible hallway's far door

    /** Sets a door into the hallway's far wall, leading into the labyrinth, once the hallway exists. */
    public static void ensureHallwayDoor(MinecraftServer server) {
        HouseSavedData house = HouseSavedData.get(server);
        BlockPos origin = house.houseOrigin();
        ServerLevel interior = server.getLevel(HouseDimensions.INTERIOR);
        if (origin == null || interior == null || !house.isImpossibleDoorRevealed()) {
            return;
        }
        BlockPos lower = origin.offset(HouseLayout.AXIS_X, 1, HouseImpossibleHallway.END_Z_OFFSET);
        if (!(interior.getBlockState(lower).getBlock() instanceof DoorBlock)) {
            LabyrinthBuilder.placeDoor(interior, lower, Direction.NORTH);
        }
        LabyrinthData data = LabyrinthData.get(server);
        LabyrinthData.Door existing = data.door("hallway_end");
        if (existing == null || !existing.lower.equals(lower)) {
            data.putDoor(new LabyrinthData.Door("hallway_end", HouseDimensions.INTERIOR, lower, Direction.NORTH,
                    LabyrinthData.toPlace(LabyrinthPlace.JUNCTION), false));
            syncSealedDoors(server);
            TheOldestHouse.LOGGER.info("The impossible hallway's far wall now has a door.");
        }
        LabyrinthBuilder.ensureReachable(server);
    }

    // ------------------------------------------------------------------
    // Test doors

    /**
     * Places a test door two blocks in front of the player, facing them,
     * leading to {@code destination} (a place id, or "dealt").
     *
     * @return an error, or null on success
     */
    @Nullable
    public static String placeCommandDoor(ServerPlayer player, String destination) {
        ServerLevel level = player.serverLevel();
        Direction ahead = player.getDirection();
        BlockPos lower = player.blockPosition().relative(ahead, 2);
        if (!level.getBlockState(lower).canBeReplaced() || !level.getBlockState(lower.above()).canBeReplaced()) {
            return "There is no room for a door two blocks in front of you.";
        }
        LabyrinthData data = LabyrinthData.get(player.server);
        if (data.doorAt(level.dimension(), lower) != null) {
            return "There is already a door there.";
        }
        Direction facing = ahead.getOpposite();
        LabyrinthBuilder.placeDoor(level, lower, facing);
        String dest = LabyrinthData.DEALT.equals(destination) ? LabyrinthData.DEALT : "place:" + destination;
        LabyrinthData.Door door = new LabyrinthData.Door(data.nextCommandDoorId(), level.dimension(), lower, facing, dest, true);
        LabyrinthPlace place = LabyrinthPlace.byId(destination);
        door.leak = place != null && (place.isVignette() || place == LabyrinthPlace.HOTEL_HALLWAY || place == LabyrinthPlace.FLOODED_PASSAGE);
        data.putDoor(door);
        CompoundTag made = new CompoundTag();
        made.putUUID("Maker", player.getUUID());
        data.setStateEntry(COMMAND_DOORS, door.id, made);
        syncSealedDoors(player.server);
        return null;
    }

    /** 0.4.826: who made each test door, whether they have gone through it, and whether they are done with it. */
    private static final String COMMAND_DOORS = "command_doors_0826";

    /** Whether a door opens for this reader at all: a test door only does for whoever made it, until they are done with it. */
    private static boolean mayUse(ServerPlayer player, LabyrinthData.Door door) {
        if (!door.command) return true;
        CompoundTag made = LabyrinthData.get(player.server).stateEntry(COMMAND_DOORS, door.id);
        return made.isEmpty() || !made.getBoolean("Done") && made.getUUID("Maker").equals(player.getUUID());
    }

    /**
     * 0.4.826: a test door is taken away once its maker has come back through it (it is on their way back no longer) or is gone from
     * the server: at once where its ground is there, and otherwise when it next is.
     */
    private static void clearCommandDoors(MinecraftServer server, @Nullable UUID leaving) {
        LabyrinthData data = LabyrinthData.get(server);
        boolean cleared = false;
        for (String id : data.stateKeys(COMMAND_DOORS)) {
            LabyrinthData.Door door = data.door(id);
            CompoundTag made = data.stateEntry(COMMAND_DOORS, id);
            if (door != null && !made.getBoolean("Done")) {
                UUID maker = made.getUUID("Maker");
                boolean there = !maker.equals(leaving) && server.getPlayerList().getPlayer(maker) != null;
                boolean wayBack = data.hasReturn(maker, back -> back.door() && back.dimension().equals(door.dimension) && BlockPos.containing(back.pos()).equals(door.lower));
                if (there && (wayBack || !made.getBoolean("Through"))) {
                    if (wayBack && !made.getBoolean("Through")) {
                        made.putBoolean("Through", true);
                        data.setStateEntry(COMMAND_DOORS, id, made);
                    }
                    continue;
                }
                made.putBoolean("Done", true);
                data.setStateEntry(COMMAND_DOORS, id, made);
            }
            if (door != null) {
                ServerLevel level = server.getLevel(door.dimension);
                if (level != null && !Chunks.here(level, door.lower)) continue;
                takeAway(server, door);
            } else data.setStateEntry(COMMAND_DOORS, id, new CompoundTag());
            cleared = true;
        }
        if (cleared) syncSealedDoors(server);
    }

    /** Takes a test door out of the world and off the record, and leaves alone whatever else has been stood where it was. */
    private static void takeAway(MinecraftServer server, LabyrinthData.Door door) {
        ServerLevel level = server.getLevel(door.dimension);
        if (level != null) for (BlockPos half : new BlockPos[]{door.lower.above(), door.lower})
            if (level.getBlockState(half).getBlock() instanceof DoorBlock) level.setBlock(half, Blocks.AIR.defaultBlockState(), FLAGS);
        LabyrinthData data = LabyrinthData.get(server);
        data.removeDoor(door.id);
        data.setStateEntry(COMMAND_DOORS, door.id, new CompoundTag());
    }

    /** Removes the nearest test door within eight blocks. Returns its id, or null. */
    @Nullable
    public static String removeCommandDoor(ServerPlayer player) {
        LabyrinthData data = LabyrinthData.get(player.server);
        LabyrinthData.Door nearest = null;
        double best = 64.0D;
        for (LabyrinthData.Door door : data.doors()) {
            if (door.command && door.dimension.equals(player.serverLevel().dimension())) {
                double distance = player.position().distanceToSqr(Vec3.atCenterOf(door.lower));
                if (distance < best) {
                    best = distance;
                    nearest = door;
                }
            }
        }
        if (nearest == null) {
            return null;
        }
        takeAway(player.server, nearest);
        syncSealedDoors(player.server);
        return nearest.id;
    }

    // ------------------------------------------------------------------
    // Keeping doors and the stack whole, and clients informed

    /** Whether a position belongs to the House's halls, stories or doors, or to a reader's own copy of one: nothing there is broken, built or used up. */
    static boolean isProtected(ServerLevel level, BlockPos pos) {
        MinecraftServer server = level.getServer();
        if(HouseDimensions.isHouseDimension(level.dimension())&&HouseReadSites.protectedPosition(server,pos,level.dimension().equals(HouseDimensions.OUTSIDE)))return true;
        if (LabyrinthData.get(server).doorAt(level.dimension(), pos) != null) {
            return true;
        }
        BlockPos origin = HouseSavedData.get(server).houseOrigin();
        if (origin == null) return false;
        if (level.dimension().equals(HouseDimensions.OUTSIDE)) {
            if(LiteraryCopies.protectedPosition(server,pos)||BorrascaSites.protectedPosition(server,pos)||BackseatSites.protectedPosition(server,pos)||SiloSites.protectedPosition(server,pos)||HouseReadSites.protectedPosition(server,pos,true))return true;
            for (LabyrinthPlace place : LabyrinthPlace.values()) if (NovelRooms.outside(place)) {
                // 0.4.153: and every copy of it.
                for (BlockPos base : SceneInstances.copyable(place) ? SceneInstances.bases(server, place) : java.util.Collections.singletonList(LabyrinthPlaces.base(origin, place)))
                    if (base!=null && IndianLakeRooms.bounds(base, place).contains(Vec3.atCenterOf(pos))) return true;
            }
            return false;
        }
        if (!level.dimension().equals(HouseDimensions.INTERIOR)) return false;
        return origin != null && (LabyrinthPlaces.isInStack(origin, pos) || FinaleArchitecture.contains(origin, pos));
    }

    public static void onBreak(BlockEvent.BreakEvent event) {
        if (event.getLevel() instanceof ServerLevel level && !mayBreak(level, event.getPos(), event.getPlayer())) event.setCanceled(true);
    }

    /** Whether whoever strikes this block may have it: anything where the ground is not the House's, and there only what a hall or a story gives up. */
    static boolean mayBreak(ServerLevel level, BlockPos pos, Player by) {
        return !isProtected(level, pos)
                || TellTaleFloorboards.isLooseBoard(level, pos)
                || DrownedTown.canBreak(level, pos)
                || HotelVignette.mayBreakTorch(level, pos, by)
                || PlacedLights.mayBreak(level, pos)
                || by instanceof ServerPlayer sp && (CaverVignette.mayBreak(sp, pos) || LiteraryVignettes.mayBreak(sp, pos));
    }

    public static void onPlace(BlockEvent.EntityPlaceEvent event) {
        if (event.getLevel() instanceof ServerLevel level && isProtected(level, event.getPos())
                && !maySet(event.getEntity(), level, event.getPos(), event.getPlacedBlock())) {
            event.setCanceled(true);
        }
    }

    /** Whether somebody may set such a block down there although the ground is the House's: a light in a hall, anything in the endless hallways, what a story gives. */
    static boolean maySet(@Nullable Entity by, ServerLevel level, BlockPos pos, BlockState placed) {
        return LabyrinthLoops.allowsPlacing(level, pos, placed)
                || LabyrinthHazards.allowsPlacing(level, pos, placed)
                || LabyrinthLighting.allowsPlacing(level, pos, placed)
                || DrownedTown.allowsPlacing(level, pos, placed)
                || HollowayVignette.allowsPlacing(level, pos, placed)
                || HotelVignette.allowsTorchPlacing(level, pos, placed)
                || by instanceof ServerPlayer p && (CaverVignette.allowsPlacing(p, pos, placed)
                        || LiteraryVignettes.mayPlace(p, pos) || standsWhereSet(p, placed) || OwnLight.allowsPlacing(p, pos, placed));
    }

    /**
     * 0.4.826: what a story gives its readers to set down stands where they set it, in that story and in no other. The game asks about
     * every block an item in the hand has written and takes it back when it is refused, and these five were refused: the thing was gone
     * from the floor the moment it was set, with the story told that it stood there. So nobody got the key at the chained gate, signed
     * the crew's roll, or left the cooler, the portable player or the triangle where it was wanted. Apollo's last flare, kept, burns on the
     * House's own ground as well.
     */
    static boolean standsWhereSet(ServerPlayer p, BlockState placed) {
        LabyrinthPlace story = LeftRightBlock.is(placed, LeftRightBlock.Kind.FLARE) ? LabyrinthPlace.LEFT_RIGHT
                : CrossingBlock.is(placed, CrossingBlock.Kind.PLATE_SET) ? LabyrinthPlace.LAST_CROSSING
                : PinehookBlock.is(placed, PinehookBlock.Kind.COOLER) || PinehookBlock.is(placed, PinehookBlock.Kind.RECORDER) ? LabyrinthPlace.PINEHOOK
                : DeerRoadBlock.is(placed, DeerRoadBlock.Kind.TRIANGLE) ? LabyrinthPlace.DEER_ROAD : null;
        return story != null && (LiteraryVignettes.current(p) == story || story == LabyrinthPlace.LEFT_RIGHT && HouseGround.stands(p));
    }

    /** Whether a block a reader is about to set down with something in their hand would be let stand there. */
    static boolean wouldStand(ServerPlayer p, BlockPos pos, BlockState placed) {
        return !isProtected(p.serverLevel(), pos) || standsWhereSet(p, placed);
    }

    public static void onExplosion(ExplosionEvent.Detonate event) {
        if (event.getLevel() instanceof ServerLevel level) {
            event.getAffectedBlocks().removeIf(pos -> isProtected(level, pos));
        }
    }

    public static void syncSealedDoors(MinecraftServer server) {
        HousePackets.sendToAll(server, sealedPayload(server));
    }

    private static HouseSealedDoorsPayload sealedPayload(MinecraftServer server) {
        List<GlobalPos> doors = new ArrayList<>();
        for (LabyrinthData.Door door : LabyrinthData.get(server).doors()) {
            doors.add(door.globalPos());
        }
        // The manor's own front and back doors: shut, a click crosses at them.
        BlockPos origin = HouseSavedData.get(server).houseOrigin();
        if (origin != null) {
            for (HouseLayout.ExteriorDoor door : HouseLayout.EXTERIOR_DOORS) {
                BlockPos lower = origin.offset(door.x(), door.y(), door.z());
                doors.add(GlobalPos.of(Level.OVERWORLD, lower));
                doors.add(GlobalPos.of(HouseDimensions.INTERIOR, lower));
            }
        }
        return new HouseSealedDoorsPayload(doors);
    }

    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            HousePackets.send(player, sealedPayload(player.server));
        }
    }

    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        STUCK.remove(event.getEntity().getUUID());
        FADING.remove(event.getEntity().getUUID());
        INSIDE.remove(event.getEntity().getUUID());
        SHUT_FOR.remove(event.getEntity().getUUID());
        STEPS.remove(event.getEntity().getUUID());
        LabyrinthLoops.forget(event.getEntity().getUUID());
        LabyrinthMaze.forget(event.getEntity().getUUID());
        LabyrinthLighting.clearPlayer(event.getEntity().getUUID());
        if (event.getEntity() instanceof ServerPlayer player) clearCommandDoors(player.server, player.getUUID());
    }

    public static void clearAll() {
        STUCK.clear();
        FADING.clear();
        INSIDE.clear();
        SHUT_FOR.clear();
        STEPS.clear();
        LabyrinthLoops.clearAll();
        LabyrinthMaze.clearAll();
        LabyrinthBuilder.clearAll();
    }

    // ------------------------------------------------------------------
    // Status

    public static List<String> describe(MinecraftServer server, @Nullable ServerPlayer viewer) {
        LabyrinthData data = LabyrinthData.get(server);
        BlockPos origin = HouseSavedData.get(server).houseOrigin();
        List<String> lines = new ArrayList<>();
        String where = origin == null ? "no manor yet"
                : LabyrinthBuilder.isBuilt(server) ? "carved around the manor (" + LabyrinthPlaces.slotsAbove(origin) + " slot(s) above it, the rest below)"
                : LabyrinthBuilder.isCarving() ? "being carved" : "not carved yet";
        lines.add("Labyrinth: " + where
                + "; hallway door " + (data.door("hallway_end") != null ? "in place" : "not yet (it comes with the hallway)")
                + "; finished vignettes: "
                + (data.completed().isEmpty() ? "none" : String.join(", ", data.completed())) + ".");
        if (viewer != null) {
            UUID id = viewer.getUUID();
            lines.add("Your next dealing has a " + LabyrinthDealer.vignetteChance(data, id)
                    + "% chance of a vignette door (" + data.dryDeals(id) + " dry dealing(s)); gray maze tier "
                    + LabyrinthDealer.mazeTier(data, id) + "/3."
                    + (data.hillaryScent(id) ? " Hillary has your scent: the next dealing that can will have a vignette door." : ""));
            List<String> deals = new ArrayList<>();
            for (LabyrinthData.Door door : data.doors()) {
                if (!LabyrinthData.DEALT.equals(door.destination)) {
                    continue;
                }
                LabyrinthData.Deal dealt = data.deal(id, door);
                if (dealt != null) {
                    deals.add(door.id + " -> " + dealt.place()
                            + (dealt.bark() ? " (Hillary barks behind it)" : dealt.leak() ? " (leaks)" : ""));
                }
            }
            if (!deals.isEmpty()) {
                lines.add("Your dealt doors: " + String.join(", ", deals) + ".");
            }
            lines.add("Your way back: " + data.returnDepth(id) + " door(s) deep.");
            String loop = LabyrinthLoops.describe(viewer.getUUID(), viewer.serverLevel().getGameTime());
            if (loop != null) {
                lines.add(loop);
            }
        }
        lines.addAll(RedRoom.describe(server, viewer));
        lines.addAll(ModelHome.describe(server));
        lines.addAll(HarriganVignette.describe(server, viewer));
        lines.addAll(DrownedTown.describe(server));
        lines.addAll(PreservedCave.describe(server));
        lines.addAll(Growl.describe(server, viewer));
        return lines;
    }
}

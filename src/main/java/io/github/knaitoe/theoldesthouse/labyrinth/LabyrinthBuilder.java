package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.house.HouseSavedData;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Comparator;
import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.util.Mth;
import net.minecraft.world.Clearable;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Carves the labyrinth's places into their slots above the manor and
 * registers their doors: one place per tick, each slot first filled solid.
 * Everything is authored here in code for now; structure files built in
 * creative can replace these later.
 */
public final class LabyrinthBuilder {
    /** Bump for a layout upgrade; start() chooses structural rebuilds or in-place decoration. */
    public static final int VERSION = 156;

    private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

    /** The solid the slots are made of, and the gray: plain, dim, nobody's. */
    static final BlockState SOLID = Blocks.WHITE_TERRACOTTA.defaultBlockState();
    private static final BlockState GRAY_WALL = Blocks.LIGHT_GRAY_TERRACOTTA.defaultBlockState();
    private static final BlockState GRAY_FLOOR = Blocks.SMOOTH_STONE.defaultBlockState();
    private static final BlockState GRAY_CEILING = Blocks.STONE.defaultBlockState();

    @Nullable
    private static Deque<LabyrinthPlace> pending;
    @Nullable
    private static BlockPos pendingOrigin;
    /**
     * Standing scenes the owner asked to have authored again (0.4.50: the elk carcasses' two stages).
     * Carved last, once nobody is in the old one or can see it; until then the old scene is not dealt.
     */
    private static boolean fixtureDrain;
    /** Places queued for construction (not upgrades of standing places), built on demand by depth. */
    private static final Set<LabyrinthPlace> structuralPending = new HashSet<>();
    /** Set when a caller needs every place (commands, rebuilds); ordinary play builds only what is near. */
    private static boolean demandAll;
    /** False while the queue waits for an explorer to go deeper. */
    private static boolean active = true;
    @Nullable private static Boolean gatingOverride;
    /** Whether the current construction is depth-gated (always in play; GameTests opt in). */
    private static boolean gatingActive;
    /** Whether the running queue extends an existing world rather than carving a new one. */
    /** Saved construction progress, so a restart never rebuilds a place that already stands. */
    public static final String PROGRESS = "labyrinth_carve_0440";
    /** Every place carved for this manor, kept across layout bumps so a saved layout gains only what it lacks. */
    public static final String CARVED = "labyrinth_places";
    /** Whether the carve on is adding to a layout saved by an earlier version. */
    private static boolean appending;
    /** Places are built this many crossings ahead of the deepest explorer. */
    public static final int LEAD = 3;
    public static final List<LabyrinthPlace> CORE = List.of(LabyrinthPlace.JUNCTION, LabyrinthPlace.GRAY_CORRIDOR,
            LabyrinthPlace.STRAIGHT_HALL, LabyrinthPlace.BENT_HALL, LabyrinthPlace.CROSS_HALL, LabyrinthPlace.QUIET_ROOM,
            LabyrinthPlace.STONE_GALLERY);
    /** What is still to be done at the place the queue stands at, from the tick its ground is ready ({@link #stages}). */
    @Nullable private static BuildBlocks.Stages geometry;
    /** How the House's records were before that place's building changed them ({@link LabyrinthData#noting}): kept with {@link #PROGRESS} until the place stands. */
    private static CompoundTag before = new CompoundTag();
    private static ServerLevel preparationLevel;
    private static final List<ChunkPos> preparationChunks = new ArrayList<>();
    private static final TicketType<ChunkPos> CARVE_TICKET = TicketType.create(
            TheOldestHouse.MOD_ID + "_carve", Comparator.comparingLong(ChunkPos::toLong));

    private LabyrinthBuilder() {
    }

    /** Whether every place stands, carved for this manor by this version. */
    public static boolean isBuilt(MinecraftServer server) {
        LabyrinthData data = LabyrinthData.get(server);
        BlockPos origin = HouseSavedData.get(server).houseOrigin();
        return origin != null && data.builtVersion() >= VERSION && origin.equals(data.builtOrigin());
    }

    /** 0.4.830: the manor the places are being carved for, or were: they stand round its origin and work round no other. Null before the first of them. */
    @Nullable
    public static BlockPos ground(MinecraftServer server) {
        LabyrinthData data = LabyrinthData.get(server);
        var progress = data.state(PROGRESS);
        return data.builtOrigin() != null ? data.builtOrigin() : progress.contains("Origin") ? BlockPos.of(progress.getLong("Origin")) : null;
    }

    /**
     * Starts carving if the places are not built for this manor yet. Returns
     * true once they all stand; while they are being carved (a place a
     * tick), false.
     */
    public static boolean ensureBuilt(MinecraftServer server) {
        if (isBuilt(server) && !halfDone(server)) {
            return true;
        }
        start(server, false);
        demandAll = true;
        return false;
    }

    /**
     * Starts carving if needed and returns true once the ordinary halls past the
     * hallway stand. Deeper places follow in the background as explorers approach them.
     */
    public static boolean ensureReachable(MinecraftServer server) {
        if (isBuilt(server)) {
            // Its doors work, but for the one place a stop may have left half done: that one is taken up again.
            if (halfDone(server)) start(server, false);
            return true;
        }
        start(server, false);
        if (!gatingActive) return false;
        LabyrinthData data = LabyrinthData.get(server);
        for (LabyrinthPlace place : CORE) {
            // In a saved layout the standing core is reachable already; a core room this layout adds
            // is carved in the queue without holding every existing door shut.
            if (appending && structuralPending.contains(place)) continue;
            if (!isPlaceReady(data, place)) return false;
        }
        return true;
    }

    public static boolean isPlaceReady(MinecraftServer server, LabyrinthPlace place) {
        return isPlaceReady(LabyrinthData.get(server), place);
    }

    /** A place can be dealt and entered unless it is still queued for construction. */
    public static boolean isPlaceReady(LabyrinthData data, LabyrinthPlace place) {
        return place.slot() < 0 || pending == null || !gatingActive || !structuralPending.contains(place);
    }

    /** The route depth at which explorers can first be dealt a place. */
    public static int requiredDepth(LabyrinthPlace place) {
        if(HallwayVariants.is(place))return HallwayVariants.firstDepth(place);
        if (CORE.contains(place)) return 0;
        if(HazardVariety.added(place))return HazardVariety.tier(place)==1?6:HazardVariety.tier(place)==2?10:14;
        // 0.4.390: the new ordinary halls stand with the other halls, ready before anyone can be offered them.
        if(OrdinaryHalls.is(place))return OrdinaryHalls.stone(place)?LabyrinthPacing.STONE_DEPTH:0;
        return switch (place) {
            case FOLDED_MAZE -> LabyrinthPacing.STRANGE_DEPTH;
            case SPIRAL_STAIR, FRACTURED_WALKWAY, LIGHT_SINK, BLIND_STRETCH, MOVING_THRESHOLD -> 10;
            case DEEP_MAZE, YARD_WINDBREAK, YARD_STORM_FIELD -> LabyrinthPacing.DEEP_DEPTH;
            case STONE_GALLERY, STONE_CROSSING, STONE_DESCENT, STONE_ARCADE, STONE_BEND, STONE_LANDING, STONE_DUST -> LabyrinthPacing.STONE_DEPTH;
            // 0.4.199: the early puzzle rooms stand with the halls, ready before anyone can be offered them (PuzzleRooms.weight paces them);
            // the deep ones are built ahead of the strange depths they are offered from.
            case ALCOVE_HALL, OFFSET_HALL, SERVICE_LANDING, JOGGED_HALL, FORKED_HALL, PILLAR_HALL, ZIGZAG_HALL, VAULTED_HALL, CRUMBLED_HALL, BORROWED_LIGHT, SERVICE_LIFT, TURNING_LANDING, DRAFT_ROOM, DUST_HALL, PROPPED_DOOR, FAMILIAR_KITCHEN, FOLDING_ROOM, WINDOW_CLEANER, NIGHT_OPERATOR, FUSE_ROOM, HEADER_TANK, TENSION_ROOM, RESONANT_PIPE, CLOCKWORK_ATTIC, COLD_PANTRY, SPHINX_VESTIBULE, YARD_TURNAROUND, YARD_REUNION, YARD_SURVEY, QUIET_READING, QUIET_BOOTROOM, QUIET_SUNROOM, QUIET_SPARE, SPEAK_UP -> 0;
            case LAMP_ROOMS, TWIN_LIFT, TURNING_STAIR, VENT_ROOMS, SPRUNG_ROOMS, AIRING_ROOMS, FOLDED_ROOMS, FUSE_ROOMS, HEADER_TANKS, TENSION_ROOMS, RESONANT_PIPES, SETTLING_FLOOR, CLOCKWORK_ATTICS, FEET_UP_LATER, WAY_OUT, YARD_STOCK, YARD_SURVEY_DEEP -> LabyrinthPacing.STRANGE_DEPTH;
            case HOTEL_HALLWAY, COMPRESSION_PASSAGE, GRAVITY_DRIFT, DUPLICATE_PASSAGE, HOTEL, HOTEL_GROUNDS -> 14;
            case ABYSS_MAZE -> LabyrinthPacing.ABYSS_DEPTH;
            case DARK_LONG, DARK_FORK, DARK_MAZE, DARK_SPIRAL, DARK_EDGE -> DarkHalls.DARK_DEPTH;
            default -> LabyrinthPacing.STORY_DEPTH;
        };
    }

    private static boolean gated(MinecraftServer server) {
        if (gatingOverride != null) return gatingOverride;
        return !(server instanceof net.minecraft.gametest.framework.GameTestServer);
    }

    private static int deepest(MinecraftServer server) {
        LabyrinthData data = LabyrinthData.get(server);
        int depth = 0;
        for (var player : server.getPlayerList().getPlayers()) depth = Math.max(depth, data.returnDepth(player.getUUID()));
        return depth;
    }

    private static boolean due(MinecraftServer server, LabyrinthPlace place) {
        if (!structuralPending.contains(place) || demandAll || !gated(server)) return true;
        return requiredDepth(place) <= deepest(server) + LEAD;
    }

    private static void recordBuilt(MinecraftServer server, LabyrinthPlace place) {
        if (!structuralPending.remove(place) || pendingOrigin == null) return;
        LabyrinthData data = LabyrinthData.get(server);
        var carved = data.state(CARVED);
        if (carved.getLong("Origin") != pendingOrigin.asLong()) { carved = new net.minecraft.nbt.CompoundTag(); carved.putLong("Origin", pendingOrigin.asLong()); }
        var places = carved.getList("Places", net.minecraft.nbt.Tag.TAG_STRING);
        if (places.stream().noneMatch(t -> t.getAsString().equals(place.id()))) { places.add(net.minecraft.nbt.StringTag.valueOf(place.id())); carved.put("Places", places); data.setState(CARVED, carved); }
        var progress = progress(data);
        var built = progress.getList("Built", net.minecraft.nbt.Tag.TAG_STRING);
        built.add(net.minecraft.nbt.StringTag.valueOf(place.id()));
        progress.put("Built", built);
        progress.remove("Begun");
        progress.remove("Before");
        data.setState(PROGRESS, progress);
    }

    /** The record of the construction round this manor, by this version. */
    private static net.minecraft.nbt.CompoundTag progress(LabyrinthData data) {
        var progress = data.state(PROGRESS);
        if (progress.getLong("Origin") != pendingOrigin.asLong() || progress.getInt("Version") > VERSION) {
            progress = new net.minecraft.nbt.CompoundTag();
            progress.putLong("Origin", pendingOrigin.asLong());
        }
        // Places built under an earlier layout still stand; their record carries into this one.
        progress.putInt("Version", VERSION);
        return progress;
    }

    /**
     * 0.4.835: a place goes up over many ticks, and the server may stop between two of them. Which one is being built is written down, and the next
     * start builds that one from the beginning. What its builder had hung and stood there by then goes first ({@link #sweep}): a frame, an animal or
     * a boat would be there twice. True once the place can be begun, with whoever is on its ground known: a chunk's people come some ticks after its blocks, and
     * what a story stands in its rooms, and its last dressing, are left for later as long as they have not.
     */
    private static boolean begun(MinecraftServer server, LabyrinthPlace place) {
        LabyrinthData data = LabyrinthData.get(server);
        var progress = progress(data);
        boolean again = progress.getString("Begun").equals(place.id());
        ServerLevel site = server.getLevel(NovelRooms.dimension(place));
        if (site != null && !fixtureDrain && (again || waited < PEOPLE_TICKS))
            for (ChunkPos chunk : preparationChunks) if (!site.areEntitiesLoaded(chunk.toLong())) { waited++; return false; }
        waited = 0;
        // One that has its doors stood already, and is carved again by an operator's wish: readers may have left things in it.
        if (again && site != null && !stood(server, place))
            sweep(site, LabyrinthPlaces.base(pendingOrigin, place), place, LabyrinthPlaces.slotBounds(pendingOrigin, place), progress.getCompound("Before"));
        before = new CompoundTag();
        progress.putString("Begun", place.id());
        progress.remove("Before");
        data.setState(PROGRESS, progress);
        return true;
    }

    /**
     * Before a place, or a copy of one, is gone through from the beginning again: what its building had written down by then is taken back, or its
     * story would take its people and what it lays in its drawers for given already. What had been hung and stood there goes, so that nothing is
     * there twice. What holds something is emptied, or it would spill it on the floor when its block is laid anew.
     */
    public static void sweep(ServerLevel site, BlockPos base, LabyrinthPlace place, BoundingBox slot, CompoundTag before) {
        LabyrinthData.get(site.getServer()).takeBack(before);
        for (AABB box : NovelRooms.outside(place) ? OutdoorRelocation.ground(base, place) : List.of(AABB.of(slot))) sweep(site, box);
    }

    /** The same for ground whose building writes nothing down: a reader's own Borrasca (BorrascaSites). */
    public static void sweep(ServerLevel site, AABB box) {
        site.getEntities((Entity) null, box, left -> !(left instanceof Player)).forEach(Entity::discard);
        for (int x = Mth.floor(box.minX) >> 4; x <= Mth.ceil(box.maxX) - 1 >> 4; x++)
            for (int z = Mth.floor(box.minZ) >> 4; z <= Mth.ceil(box.maxZ) - 1 >> 4; z++) {
                var chunk = site.getChunkSource().getChunkNow(x, z);
                if (chunk != null) for (var holder : List.copyOf(chunk.getBlockEntities().values()))
                    if (box.contains(Vec3.atCenterOf(holder.getBlockPos()))) Clearable.tryClear(holder);
            }
    }

    /** The ground of a place out of doors with nothing on it, as it is before the House builds there. An indoor one is filled solid first, or lays its own room out. */
    static void bare(ServerLevel site, BlockPos base, LabyrinthPlace place) {
        if (NovelRooms.outside(place)) for (AABB box : OutdoorRelocation.ground(base, place))
            BuildBlocks.box(site, BlockPos.containing(box.minX, box.minY, box.minZ), BlockPos.containing(box.maxX - 1, box.maxY - 1, box.maxZ - 1), Blocks.AIR.defaultBlockState(), FLAGS);
    }

    /** Whether one place of a House that stands is half done: it is being carved again by an operator's wish, or was when the server stopped. */
    private static boolean halfDone(MinecraftServer server) {
        return LabyrinthData.get(server).state(PROGRESS).contains("Begun");
    }

    /** Whether a place has stood here before: its doors are registered with its last stage. */
    private static boolean stood(MinecraftServer server, LabyrinthPlace place) {
        return dataFor(server).door(place.entryDoorId()) != null;
    }

    /** Carves every place again, from the beginning. */
    public static boolean rebuild(MinecraftServer server) {
        return start(server, true);
    }

    private static boolean start(MinecraftServer server, boolean force) {
        BlockPos origin = HouseSavedData.get(server).houseOrigin();
        if (origin == null || server.getLevel(HouseDimensions.INTERIOR) == null) {
            return false;
        }
        if (pending != null && origin.equals(pendingOrigin)) {
            return true;
        }
        pending = new ArrayDeque<>();
        releasePreparation();
        preparing = null;
        geometry = null;
        structuralPending.clear();
        active = true;
        gatingActive = gated(server);
        LabyrinthData data = LabyrinthData.get(server);
        RoomsInTheWell.leave(server);
        if (force) {
            data.setState(PROGRESS, new net.minecraft.nbt.CompoundTag());
            data.setState(CARVED, new net.minecraft.nbt.CompoundTag());
            demandAll = true;
        }
        var progress = data.state(PROGRESS);
        Set<String> alreadyBuilt = new HashSet<>();
        // A layout bump never discards the record of places already carved for this origin: they stand,
        // with their contents and player edits, and are not carved again.
        if (progress.getLong("Origin") == origin.asLong() && progress.getInt("Version") <= VERSION)
            for (var tag : progress.getList("Built", net.minecraft.nbt.Tag.TAG_STRING)) alreadyBuilt.add(tag.getAsString());
        // A layout saved by an earlier version is not upgraded in place: the mod ships new builds only. It gains
        // the places it lacks and nothing standing is carved or dressed again. Standing places are known from the
        // carve record and, for layouts saved before that record existed, from the entry door each one registered.
        var carved = data.state(CARVED);
        Set<String> standing = new HashSet<>();
        if (!force && carved.getLong("Origin") == origin.asLong())
            for (var tag : carved.getList("Places", net.minecraft.nbt.Tag.TAG_STRING)) standing.add(tag.getAsString());
        appending = !force && data.builtVersion() > 0 && origin.equals(data.builtOrigin());
        List<LabyrinthPlace> queue = new ArrayList<>();
        for (LabyrinthPlace place : LabyrinthPlace.values()) {
            if (place.slot() < 0 || alreadyBuilt.contains(place.id())) continue;
            boolean begun = !force && progress.getLong("Origin") == origin.asLong() && progress.getString("Begun").equals(place.id());
            if (appending && !begun && (standing.contains(place.id()) || data.door(place.entryDoorId()) != null)) continue;
            queue.add(place);
            structuralPending.add(place);
        }
        // Construction in the order explorers can reach it, the den first among equals.
        queue.sort(Comparator.comparingInt(LabyrinthBuilder::requiredDepth)
                .thenComparingInt(p -> p == LabyrinthPlace.MOTHER_DEN ? 0 : 1)
                .thenComparingInt(LabyrinthPlace::slot));
        pending.addAll(queue);
        pendingOrigin = origin;
        return true;
    }

    /** What construction is on and what it waits for, for diagnostics. */
    public static String describePending() {
        if (pending == null) return "nothing pending";
        return pending.size() + " pending, next " + pending.peek() + (geometry != null ? " (recorded)" : "") + (active ? "" : " (waiting)");
    }

    /** Whether a place is still waiting in the construction queue. */
    public static boolean isQueued(LabyrinthPlace place) {
        return pending != null && pending.contains(place);
    }

    /** How many places are still queued for construction (0 when nothing is pending). */
    public static int pendingCount() {
        return pending == null ? 0 : pending.size();
    }

    /** True while construction is actually working, not while it waits for explorers to go deeper. */
    public static boolean isCarving() {
        return pending != null && active;
    }

    /** One slice of one place per tick. */
    public static void tick(MinecraftServer server) {
        DomesticLives.tick(server);
        DomesticDisturbances.tick(server);
        DomesticContinuity.tick(server);
        HouseSets.settle(server);
        UncannyAnatomyUpgrade.tick(server);
        VignetteInteriors.tick(server);
        io.github.knaitoe.theoldesthouse.house.RoomNotes.tick(server);
        if (pending == null || pendingOrigin == null) {
            return;
        }
        ServerLevel interior = server.getLevel(HouseDimensions.INTERIOR);
        if (interior == null) {
            pending = null;
            return;
        }
        LabyrinthPlace place = pending.peek();
        if (place != null && geometry == null && !due(server, place)) {
            // 0.4.767: the slot's chunks were leased while it was due and kept when it stopped being so (the deepest reader
            // logged out part-way), so they stayed loaded with nobody online. They are let go here; chunksReady leases them
            // again when the slot is due once more, and the fill carries on from the column it had reached.
            releasePreparation();
            active = false;
            return;
        }
        active = true;
        if (place != null) {
            if (geometry == null) {
                if (!ownedByReaders(place) && !(prepared(server, place) && begun(server, place))) return;
                geometry = stages(server, pendingOrigin, place);
            }
            long started = System.nanoTime();
            boolean[] stands = {false};
            LabyrinthData data = LabyrinthData.get(server);
            if (data.noting(before, () -> stands[0] = geometry.tick())) {
                var progress = progress(data);
                progress.put("Before", before.copy());
                data.setState(PROGRESS, progress);
            }
            long millis = (System.nanoTime() - started) / 1_000_000L;
            if (millis > 100) TheOldestHouse.LOGGER.info("Carving {} took {} ms in one tick.", place.id(), millis);
            if (!stands[0]) return;
            recordBuilt(server, place);
            geometry = null;
            pending.poll();
        }
        releasePreparation();
        finishIfEmpty(server, interior);
    }

    /**
     * 0.4.835: everything that makes a place, one after another: its own builder, what goes over a scene ({@link #finishing}), and what the House adds
     * to a hall, with the doors. It had all come in one tick, or in the tick after the last slice of the builder's plan. An operator's one place and a
     * fixture's go through the same ({@link #buildOne}).
     */
    private static BuildBlocks.Stages stages(MinecraftServer server, BlockPos origin, LabyrinthPlace place) {
        ServerLevel site = server.getLevel(NovelRooms.dimension(place));
        BlockPos base = LabyrinthPlaces.base(origin, place);
        if (site == null || base == null || ownedByReaders(place)) return new BuildBlocks.Stages(List.of());
        List<Supplier<BuildBlocks.Plan>> all = new ArrayList<>();
        // What a building that a stop cut short has left there. Where nothing is yet there is nothing to do.
        if (!stood(server, place)) all.add(() -> BuildBlocks.record(site, () -> bare(site, base, place)));
        all.add(() -> shell(server, site, origin, place));
        all.addAll(finishing(site, origin, place, () -> OnwardDoors.install(site, base, place)));
        all.add(() -> BuildBlocks.record(site, () -> BuildBlocks.after(site, () -> {
            // 0.4.824, House hands: the hall's own pieces, once the place is dressed and polished (HouseSets).
            HouseSets.fresh(site, base, place);
            registerDoors(dataFor(server), place, base);
        })));
        return new BuildBlocks.Stages(all);
    }

    /** What goes over a scene once its own builder has run. A copy of it gets the same, under its own origin and with a way on of its own (SceneInstances). */
    static List<Supplier<BuildBlocks.Plan>> finishing(ServerLevel site, BlockPos origin, LabyrinthPlace place, Runnable wayOn) {
        return List.of(
                () -> BuildBlocks.record(site, () -> {
                    if (dressed(place)) {
                        VignetteArchitecture.decorateOnce(site, origin, place);
                        BuildBlocks.after(site, wayOn);
                    }
                    ScenePolish.polishOnce(site, origin, place);
                }),
                () -> SceneHuntReview.prepareFresh(site, origin, place),
                // 0.4.838: out of doors, what the House's own door stands in, over whatever the dressing left there (ArrivalHouses).
                () -> BuildBlocks.record(site, () -> ArrivalHouses.raise(site, LabyrinthPlaces.base(origin, place), place)),
                () -> BuildBlocks.record(site, () -> BuildBlocks.after(site, wayOn)));
    }

    /** Whether the older dressing goes over a place. 0.4.67: Proofrock is authored whole. */
    private static boolean dressed(LabyrinthPlace place) {
        return VignetteArchitecture.applies(place) && place != LabyrinthPlace.DROWNED_TOWN;
    }

    /** A room every reader has for themselves is built at that reader's own address (HouseReadSites), and nothing ever in its slot. */
    private static boolean ownedByReaders(LabyrinthPlace place) {
        return HouseReadSites.kind(place) != null;
    }

    /** A place as its own builder makes it. */
    private static BuildBlocks.Plan shell(MinecraftServer server, ServerLevel site, BlockPos origin, LabyrinthPlace place) {
        BlockPos base = LabyrinthPlaces.base(origin, place);
        if (!HallwayVariants.is(place) && !HazardVariety.added(place) && !OrdinaryHalls.is(place)) ScenePolish.forget(server, origin, place);
        if (dressed(place)) VignetteArchitecture.forget(site, origin, place);
        return BuildBlocks.record(site, () -> {
            if (refolds(server, place)) BuildBlocks.after(site, () -> refold(server, site, origin, place));
            else if (planned(place)) author(server, site, base, place);
            // A builder that writes to the level itself, for want of a plan: all of it in one step.
            else BuildBlocks.after(site, () -> buildScene(server, site, base, place));
            if (!planned(place) || LabyrinthMaze.isMaze(place))
                BuildBlocks.after(site, () -> io.github.knaitoe.theoldesthouse.house.HouseFurnishings.decorate(site, base, place));
        });
    }

    /** Whether a place is recorded as a plan and built from it a slice a tick, rather than its builder run in one go ({@link #buildScene}). */
    public static boolean planned(LabyrinthPlace place) {
        return HallwayVariants.is(place) || HazardVariety.added(place) || OrdinaryHalls.is(place) || HallVariations.added(place)
                || LabyrinthMaze.isMaze(place) || LiteraryRooms.isLiterary(place) || NovelVignettes.isNovel(place) || LakeLandscape.isLake(place) || yard(place)
                || switch (place) {
                    case LAKE_HOUSE_EMPTY, WAY_OUT, SEANCE, WALLPAPER_NURSERY, HARRIGAN, HIDE_AND_CLAP, GOATMAN, MOTHER_DEN,
                            QUIET_READING, QUIET_BOOTROOM, QUIET_SUNROOM, QUIET_SPARE, HOTEL, HOTEL_GROUNDS -> true;
                    default -> false;
                };
    }

    /** Whether a place is one of the House's own yards. */
    private static boolean yard(LabyrinthPlace place) {
        return TruantYard.is(place) || YardFields.is(place) || YardConnectors.is(place) || YardStock.is(place) || YardWind.is(place) || YardStorm.is(place) || YardCrossings.is(place)
                || place == LabyrinthPlace.YARD_TURNAROUND || place == LabyrinthPlace.YARD_REUNION || place == LabyrinthPlace.SPHINX_FIELD;
    }

    private static void buildYard(ServerLevel site, BlockPos base, LabyrinthPlace place) {
        if (TruantYard.is(place)) { TruantYard.build(site, base, place); return; }
        if (YardFields.is(place)) YardFields.build(site, base, place);
        else if (YardConnectors.is(place)) YardConnectors.build(site, base, place);
        else if (YardStock.is(place)) YardStock.build(site, base);
        else if (YardWind.is(place)) YardWind.build(site, base);
        else if (YardStorm.is(place)) YardStorm.build(site, base);
        else if (YardCrossings.is(place)) YardCrossings.build(site, base, place);
        else if (place == LabyrinthPlace.SPHINX_FIELD) SphinxField.build(site, base);
        else YardRooms.build(site, base, place);
        // Each bulb hangs from or stands on what is round it once all of the yard is there.
        BuildBlocks.after(site, () -> YardLights.mount(site, base, place));
    }

    /** What a {@link #planned} place's builder writes, block by block, before anything dresses it. Its copies are written by the same (SceneInstances). */
    public static void author(MinecraftServer server, ServerLevel site, BlockPos base, LabyrinthPlace place) {
        if (HallwayVariants.is(place)) HallwayVariants.build(site, base, place);
        else if (HazardVariety.added(place)) HazardMaps.build(site, base, place);
        else if (OrdinaryHalls.is(place)) OrdinaryHalls.build(site, base, place);
        else if (HallVariations.domestic(place)) LabyrinthHalls.build(site, base, place);
        else if (HallVariations.added(place)) StoneHalls.build(site, base, place);
        else if (LabyrinthMaze.isMaze(place)) LabyrinthMaze.build(site, base, place, LabyrinthMaze.layout(server, place));
        else if (NovelVignettes.isNovel(place)) NovelRooms.build(server, site, base, place);
        else if (yard(place)) buildYard(site, base, place);
        else switch (place) {
            case DROWNED_TOWN -> DrownedTown.build(server, site, base);
            case SHALLOWS, PHONE_CANOE -> {
                BuildBlocks.after(site, () -> LakeSettlement.forget(site, base, place));
                if (place == LabyrinthPlace.SHALLOWS) Shallows.build(server, site, base);
                else PhoneCanoe.build(server, site, base);
                LakeLandscape.dress(site, base, place);
                NovelRooms.safeApproach(site, base);
            }
            case LAKE_HOUSE_EMPTY -> LakeHouse.buildEmpty(site, base);
            case WAY_OUT -> WayOutRooms.site(site, base);
            case SEANCE, WALLPAPER_NURSERY -> ClassicsRooms.build(site, base, place);
            case HARRIGAN -> HarriganVignette.build(server, site, base);
            case HIDE_AND_CLAP -> HideAndClap.build(server, site, base);
            case GOATMAN -> GoatmanVignette.build(server, site, base);
            case MOTHER_DEN -> MotherOfStrays.build(server, site, base);
            // 0.4.261: the rest rooms, the quiet room's siblings (QuietRooms).
            case QUIET_READING -> QuietRooms.buildReading(site, base);
            case QUIET_BOOTROOM -> QuietRooms.buildBootRoom(site, base);
            case QUIET_SUNROOM -> QuietRooms.buildSunRoom(site, base);
            case QUIET_SPARE -> QuietRooms.buildSpare(site, base);
            case HOTEL, HOTEL_GROUNDS -> HotelRooms.build(site, base, place);
            default -> LiteraryRooms.build(site, base, place);
        }
    }

    private static void finishIfEmpty(MinecraftServer server, ServerLevel interior) {
        if (pending.isEmpty()) {
            BlockPos origin = pendingOrigin;
            LabyrinthData data = LabyrinthData.get(server);
            data.pruneDoors(server);
            data.setBuilt(VERSION, origin);
            data.setState(PROGRESS, new net.minecraft.nbt.CompoundTag());
            demandAll = false;
            active = true;
            structuralPending.clear();
            FinaleArchitecture.retirePreparationShield(interior,origin);
            // Finishing a carve must never rewrite the corridor around its waiting player.
            pending = null;
            pendingOrigin = null;
            LabyrinthDoors.syncSealedDoors(server);
            TheOldestHouse.LOGGER.info("Carved the labyrinth around the manor, {} slot(s) above it (version {}).",
                    LabyrinthPlaces.slotsAbove(origin), VERSION);
        }
    }

    // ------------------------------------------------------------------
    // Pacing. A fresh world has never generated the chunks a place stands in,
    // and the largest slots hold a few hundred thousand blocks. Loading those
    // chunks synchronously and filling a whole slot in one tick stalls the
    // server for tens of seconds, so each place first waits for its chunks to
    // load off the main thread, then fills its slot a slice per tick.

    /** Main-thread time one tick may spend filling a slot. */
    private static final long FILL_BUDGET_NANOS = 8_000_000L;
    @Nullable private static LabyrinthPlace preparing;
    private static int fillColumn;
    /** How long a place waits for the people of its ground (a server that is behind its clock has them come one chunk at a time), and has waited. */
    private static final int PEOPLE_TICKS = 200;
    private static int waited;

    private static boolean prepared(MinecraftServer server, LabyrinthPlace place) {
        if (preparing != place) {
            preparing = place;
            fillColumn = 0;
            waited = 0;
        }
        boolean synchronous = fixtureDrain;
        ServerLevel level = server.getLevel(NovelRooms.dimension(place));
        BlockPos base = LabyrinthPlaces.base(pendingOrigin, place);
        if (level == null || base == null) {
            return true;
        }
        if (!chunksReady(level, place)) {
            if (!synchronous) return false;
            for (ChunkPos chunk : preparationChunks) level.getChunk(chunk.x, chunk.z);
        }
        if (prefills(place) && !refolds(server, place)) {
            BoundingBox slot = LabyrinthPlaces.slotBounds(pendingOrigin, place);
            if (slot != null && !fillSlice(level, slot, synchronous)) {
                return false;
            }
        }
        return true;
    }

    /** Interior places whose build begins by filling their whole slot. */
    static boolean prefills(LabyrinthPlace place) {
        return !NovelRooms.outside(place) && !NovelVignettes.isNovel(place) && !ownedByReaders(place);
    }

    /** A maze that stands already is folded anew round whatever and whoever is in it, all in one step. Only an operator's rebuild comes to that. */
    private static boolean refolds(MinecraftServer server, LabyrinthPlace place) {
        return LabyrinthMaze.isMaze(place) && stood(server, place);
    }

    private static void refold(MinecraftServer server, ServerLevel site, BlockPos origin, LabyrinthPlace place) {
        BlockPos base = LabyrinthPlaces.base(origin, place);
        BoundingBox slot = LabyrinthPlaces.slotBounds(origin, place);
        LabyrinthMaze.Migration migration = LabyrinthMaze.capture(site, slot, base);
        fillSolid(site, slot);
        author(server, site, base, place);
        LabyrinthMaze.restoreMigration(site, base, place, migration);
    }

    /**
     * The ground a place is built on, as boxes of west, east, north and south: all of it is asked for, and has come, before a block of
     * it is written. An outdoor place's is {@link OutdoorRelocation#ground}, an indoor one's its slot.
     */
    public static java.util.List<int[]> ground(BlockPos origin, LabyrinthPlace place) {
        java.util.List<int[]> boxes = new java.util.ArrayList<>();
        if (NovelRooms.outside(place)) {
            for (AABB box : OutdoorRelocation.ground(LabyrinthPlaces.base(origin, place), place))
                boxes.add(new int[]{(int) Math.floor(box.minX), (int) Math.ceil(box.maxX), (int) Math.floor(box.minZ), (int) Math.ceil(box.maxZ)});
        } else {
            BoundingBox slot = LabyrinthPlaces.slotBounds(origin, place);
            if (slot != null) boxes.add(new int[]{slot.minX(), slot.maxX(), slot.minZ(), slot.maxZ()});
        }
        return boxes;
    }

    /**
     * Whether all of a place's ground has come, and the chunks beside it with it: a fence, a pane or a wall at its edge looks for its
     * neighbor there, and one that had not come yet would hold the whole server up until it had.
     */
    public static boolean groundHere(ServerLevel level, BlockPos origin, LabyrinthPlace place) {
        for (int[] box : ground(origin, place))
            for (int x = (box[0] >> 4) - 1; x <= (box[1] >> 4) + 1; x++)
                for (int z = (box[2] >> 4) - 1; z <= (box[3] >> 4) + 1; z++)
                    if (level.getChunkSource().getChunkNow(x, z) == null) return false;
        return true;
    }

    private static boolean chunksReady(ServerLevel level, LabyrinthPlace place) {
        if (preparationLevel == null) preparationLevel = level;
        for (int[] box : ground(pendingOrigin, place)) {
            for (int x = box[0] >> 4; x <= box[1] >> 4; x++) {
                for (int z = box[2] >> 4; z <= box[3] >> 4; z++) {
                    ChunkPos chunk = new ChunkPos(x, z);
                    if (!preparationChunks.contains(chunk)) {
                        level.getChunkSource().addRegionTicket(CARVE_TICKET, chunk, 1, chunk);
                        preparationChunks.add(chunk);
                    }
                }
            }
        }
        return groundHere(level, pendingOrigin, place);
    }

    /** Fills the next columns of a slot; true once the whole slot is solid. */
    private static boolean fillSlice(ServerLevel level, BoundingBox slot, boolean synchronous) {
        int width = slot.maxX() - slot.minX() + 1;
        int columns = width * (slot.maxZ() - slot.minZ() + 1);
        int minY = Math.max(slot.minY(), level.getMinBuildHeight());
        int maxY = Math.min(slot.maxY(), level.getMaxBuildHeight() - 1);
        long deadline = System.nanoTime() + FILL_BUDGET_NANOS;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        while (fillColumn < columns) {
            int x = slot.minX() + fillColumn % width;
            int z = slot.minZ() + fillColumn / width;
            for (int y = minY; y <= maxY; y++) {
                pos.set(x, y, z);
                if (level.getBlockState(pos) != SOLID) {
                    level.setBlock(pos, SOLID, FLAGS);
                }
            }
            fillColumn++;
            if (!synchronous && (fillColumn & 3) == 0 && System.nanoTime() > deadline) {
                return fillColumn >= columns;
            }
        }
        return true;
    }

    private static void releasePreparation() {
        if (preparationLevel != null) {
            for (ChunkPos chunk : preparationChunks)
                preparationLevel.getChunkSource().removeRegionTicket(CARVE_TICKET, chunk, 1, chunk);
        }
        preparationChunks.clear();
        preparationLevel = null;
    }

    /** Fixture-only drain; production never falls back to synchronous generation. */
    public static void finishGameTest(MinecraftServer server) {
        if (!(server instanceof net.minecraft.gametest.framework.GameTestServer))
            throw new IllegalStateException("Only native GameTest fixtures may drain construction");
        fixtureDrain = true;
        try { while (isCarving()) tick(server); } finally { fixtureDrain = false; }
    }

    /** Fixture-only: build whatever is due now, synchronously, and stop where construction would wait for depth. */
    public static void drainDueGameTest(MinecraftServer server) {
        if (!(server instanceof net.minecraft.gametest.framework.GameTestServer))
            throw new IllegalStateException("Only native GameTest fixtures may drain construction");
        fixtureDrain = true;
        try { while (pending != null) { tick(server); if (!active) break; } } finally { fixtureDrain = false; }
    }

    /** Fixture-only: exercise depth gating on the GameTest server, or restore its default (null). */
    public static void gateForGameTest(@Nullable Boolean gating) {
        gatingOverride = gating;
    }

    public static void clearAll() {
        gatingActive = false;
        structuralPending.clear();
        demandAll = false;
        active = true;
        releasePreparation();
        geometry = null;
        preparing = null;
        pending = null;
        pendingOrigin = null;
    }

    /**
     * 0.4.306: an operator's playtest shortcut builds one place now, as the full rebuild would. Returns false without a house.
     * 0.4.826: and by the same plan, run out at once. It used to build in one go what play builds from a plan, so the shortcut and every
     * fixture that uses it stood in rooms that play had never finished.
     */
    public static boolean buildOne(MinecraftServer server, LabyrinthPlace place) {
        BlockPos origin = io.github.knaitoe.theoldesthouse.house.HouseSavedData.get(server).houseOrigin();
        ServerLevel level = server.getLevel(HouseDimensions.INTERIOR);
        if (origin == null || level == null || LabyrinthPlaces.base(origin, place) == null) return false;
        ServerLevel site = server.getLevel(NovelRooms.dimension(place));
        BoundingBox slot = LabyrinthPlaces.slotBounds(origin, place);
        if (site == null || slot == null) return false;
        if (prefills(place) && !refolds(server, place)) fillSolid(site, slot);
        BuildBlocks.finish(stages(server, origin, place));
        return true;
    }

    /** Fixture-only: a place's slot made solid again, as it is before anything is carved out of it. */
    public static void prefillGameTest(ServerLevel site, BlockPos origin, LabyrinthPlace place) {
        if (prefills(place)) fillSolid(site, LabyrinthPlaces.slotBounds(origin, place));
    }

    /** The builders that write to the level themselves, each in one go. */
    private static void buildScene(MinecraftServer server, ServerLevel level, BlockPos base, LabyrinthPlace place) {
        switch (place) {
            case BACKSEAT -> BackseatRooms.build(level, base);
            case SILO -> SiloRooms.build(level, base);
            case NIGHTCLUB -> Nightclub.build(level, base);
            case JUNCTION -> {
                buildJunction(level, base);
                LabyrinthLighting.buildEarlyAid(server, level, base);
            }
            case STRAIGHT_HALL, BENT_HALL, CROSS_HALL, QUIET_ROOM, ALCOVE_HALL, OFFSET_HALL, SERVICE_LANDING, JOGGED_HALL, FORKED_HALL, PILLAR_HALL, ZIGZAG_HALL, VAULTED_HALL, CRUMBLED_HALL -> LabyrinthHalls.build(level, base, place);
            case BORROWED_LIGHT -> BorrowedLight.build(level, base);
            case SERVICE_LIFT -> ServiceLift.build(level, base);
            case DRAFT_ROOM -> DraftRooms.buildDrying(level, base);
            case VENT_ROOMS -> DraftRooms.buildVents(level, base);
            case DUST_HALL -> TraceRooms.buildDust(level, base);
            case PROPPED_DOOR -> TraceRooms.buildCloak(level, base);
            case SPRUNG_ROOMS -> TraceRooms.buildSprung(level, base);
            case AIRING_ROOMS -> DraftRooms.buildAiring(level, base);
            case FOLDING_ROOM -> FoldingRooms.buildEarly(level, base);
            case FOLDED_ROOMS -> FoldingRooms.buildDeep(level, base);
            case WINDOW_CLEANER -> WindowCleaner.build(level, base);
            case NIGHT_OPERATOR -> NightOperator.build(level, base);
            case FUSE_ROOM -> FuseRooms.buildEarly(level, base);
            case FUSE_ROOMS -> FuseRooms.buildDeep(level, base);
            case HEADER_TANK -> HeaderTanks.buildEarly(level, base);
            case HEADER_TANKS -> HeaderTanks.buildDeep(level, base);
            case RESONANT_PIPE -> ResonantPipes.buildEarly(level, base);
            case RESONANT_PIPES -> ResonantPipes.buildDeep(level, base);
            case SETTLING_FLOOR -> SettlingFloor.build(level, base);
            case CLOCKWORK_ATTIC -> Clockwork.buildEarly(level, base);
            case CLOCKWORK_ATTICS -> Clockwork.buildDeep(level, base);
            case COLD_PANTRY -> ColdPantry.build(level, base);
            // 0.4.383: Feet Up's house later (FeetUpRooms.buildLater), a deep puzzle room.
            case FEET_UP_LATER -> FeetUpRooms.buildLaterPlace(level, base);
            case TENSION_ROOM -> TensionRooms.build(level, base);
            case TENSION_ROOMS -> DeepTensionRooms.build(level, base);
            case SPHINX_VESTIBULE -> Sphinx.build(level, base);
            case SPHINX_STAIR -> SphinxStair.build(level, base);
            case SPHINX_SHELF -> SphinxShelf.build(level, base);
            case FAMILIAR_KITCHEN -> FamiliarRoom.build(level, base);
            case SPEAK_UP -> SpeakUp.build(level, base);
            // 0.4.264: Johnny Truant's places (TruantPlaces).
            case TRUANT_DOOR, TRUANT_LEDGE, TRUANT_LAMP, TRUANT_CHALK, TRUANT_KNOCK, TRUANT_LIFT, TRUANT_SENTENCE -> TruantPlaces.build(level, base, place);
            case STONE_DUST -> TraceRooms.buildStoneDust(level, base);
            case TURNING_LANDING -> TurningLandings.buildEarly(level, base);
            case LAMP_ROOMS -> LampRooms.build(level, base);
            case TWIN_LIFT -> TwinLift.build(level, base);
            case TURNING_STAIR -> TurningLandings.buildDeep(level, base);
            case FLOORBOARDS -> TellTaleFloorboards.build(level, base, !dataFor(server).isCompleted(place.id()));
            case RED_ROOM -> RedRoom.build(server, level, base);
            case LONG_HALLWAY, HOTEL_HALLWAY -> LabyrinthLoops.buildHallway(level, base, place);
            case SPIRAL_STAIR -> LabyrinthLoops.buildSpiral(level, base);
            case MODEL_HOME -> ModelHome.build(server, level, base);
            case PRESERVED_CAVE -> PreservedCave.build(server, level, base);
            case TED_CAVER -> CaverCave.build(server,level,base);
            case HOLLOWAY_CAMP -> HollowayCamp.build(level,base);
            case BLIND_STRETCH -> BlindStretch.build(level,base);
            case FLOODED_PASSAGE -> LabyrinthHazards.buildFloodedPassage(level, base);
            case FRACTURED_WALKWAY -> LabyrinthHazards.buildFracturedWalkway(level, base);
            case COMPRESSION_PASSAGE -> LabyrinthHazards.buildCompressionPassage(level, base);
            case FALSE_DISTANCE -> LabyrinthHazards.buildFalseDistance(level, base);
            case LIGHT_SINK -> LabyrinthHazards.buildLightSink(level, base);
            case MOVING_THRESHOLD -> LabyrinthHazards.buildMovingThreshold(level, base);
            case DUPLICATE_PASSAGE -> LabyrinthHazards.buildDuplicatePassage(level, base);
            case GRAVITY_DRIFT -> LabyrinthHazards.buildGravityDrift(level, base);
            case EXPLORER_CAMP -> LabyrinthCampsite.build(server, level, base);
            case STONE_GALLERY, STONE_CROSSING, STONE_DESCENT, STONE_ARCADE, STONE_BEND, STONE_LANDING -> StoneHalls.build(level, base, place);
            case DARK_LONG, DARK_FORK, DARK_MAZE, DARK_SPIRAL, DARK_EDGE -> DarkHalls.build(level, base, place);
            default -> {
            }
        }
    }

    private static LabyrinthData dataFor(MinecraftServer server){return LabyrinthData.get(server);}

    private static void fillSolid(ServerLevel level, BoundingBox slot) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int minY = Math.max(slot.minY(), level.getMinBuildHeight());
        int maxY = Math.min(slot.maxY(), level.getMaxBuildHeight() - 1);
        for (int x = slot.minX(); x <= slot.maxX(); x++) {
            for (int z = slot.minZ(); z <= slot.maxZ(); z++) {
                for (int y = minY; y <= maxY; y++) {
                    pos.set(x, y, z);
                    if (level.getBlockState(pos) != SOLID) {
                        level.setBlock(pos, SOLID, FLAGS);
                    }
                }
            }
        }
    }

    public static void registerDoors(LabyrinthData data, LabyrinthPlace place, BlockPos base) {
        for (LabyrinthPlace.DoorSpec spec : place.doors()) {
            // A fitted way on is registered by OnwardDoors only once its door stands.
            if (OnwardDoors.isOnward(spec)) continue;
            data.putDoor(new LabyrinthData.Door(
                    place.doorId(spec), NovelRooms.dimension(place), base.offset(spec.rel()), spec.facing(), spec.destination(), false));
        }
    }

    // ------------------------------------------------------------------
    // The gray

    /** A household landing, 9 by 12, with a door in each wall. */
    public static void buildJunction(ServerLevel level, BlockPos base) {
        room(level, base, -4, 4, 4, -12, -1, LabyrinthDomestic.WALL, LabyrinthDomestic.FLOOR, LabyrinthDomestic.CEILING);
        hangLantern(level, base.offset(0, 4, -3), false);
        hangLantern(level, base.offset(0, 4, -9), false);
        // A single bench against the west wall, facing nothing.
        BuildBlocks.set(level,base.offset(-4, 0, -9), stairs(Blocks.STONE_STAIRS, Direction.WEST), FLAGS);
        BuildBlocks.set(level,base.offset(-4, 0, -10), stairs(Blocks.STONE_STAIRS, Direction.WEST), FLAGS);
        entrance(level, base, LabyrinthDomestic.WALL, LabyrinthDomestic.FLOOR, LabyrinthDomestic.CEILING);
        LabyrinthDomestic.decorateJunction(level, base);
        HallFinish.crossing(level, base);
        doors(level, base, LabyrinthPlace.JUNCTION);
    }

    /** The ordinary gray corridor is now a real branching maze. */
    public static void buildCorridor(ServerLevel level, BlockPos base) {
        LabyrinthMaze.build(level, base, LabyrinthPlace.GRAY_CORRIDOR, LabyrinthMaze.layout(level.getServer(), LabyrinthPlace.GRAY_CORRIDOR));
    }

    // ------------------------------------------------------------------
    // Helpers, shared with the vignettes

    /**
     * Carves a room: interior x0..x1, 0..height, z0..z1 (relative to base),
     * wrapped in one block of wall, floor and ceiling. The slot around it is
     * solid already; this also works in an empty test world.
     */
    static void room(ServerLevel level, BlockPos base, int x0, int x1, int height, int z0, int z1,
                     BlockState wall, BlockState floor, BlockState ceiling) {
        for (int x = x0 - 1; x <= x1 + 1; x++) {
            for (int z = z0 - 1; z <= z1 + 1; z++) {
                for (int y = -1; y <= height + 1; y++) {
                    boolean inside = x >= x0 && x <= x1 && z >= z0 && z <= z1;
                    BlockState state;
                    if (!inside) {
                        state = wall;
                    } else if (y == -1) {
                        state = floor;
                    } else if (y == height + 1) {
                        state = ceiling;
                    } else {
                        state = Blocks.AIR.defaultBlockState();
                    }
                    BuildBlocks.set(level,base.offset(x, y, z), state, FLAGS);
                }
            }
        }
        AABB bounds = new AABB(base.offset(x0 - 1, -1, z0 - 1).getCenter(), base.offset(x1 + 1, height + 1, z1 + 1).getCenter()).inflate(1.0D);
        level.getEntitiesOfClass(ItemEntity.class, bounds).forEach(ItemEntity::discard);
    }

    /**
     * The way in, for a room whose entry door stands at (0, 0, +1): an
     * opening through the room's own south wall at z 0, a door wall row at
     * z +1 (part of the vestibule, and overwritten with wherever the player
     * came from on each arrival) and, behind it, a plain gray stub of
     * vestibule so the door has something to open onto before anyone has
     * arrived.
     */
    static void entrance(ServerLevel level, BlockPos base, BlockState wall, BlockState floor, BlockState ceiling) {
        entrance(level, base, wall, floor, ceiling, true);
    }

    /** As above; without {@code carveOpening} the room's own doorway at z 0 is left as it is. */
    static void entrance(ServerLevel level, BlockPos base, BlockState wall, BlockState floor, BlockState ceiling, boolean carveOpening) {
        if (carveOpening) {
            BuildBlocks.set(level,base.offset(0, 0, 0), Blocks.AIR.defaultBlockState(), FLAGS);
            BuildBlocks.set(level,base.offset(0, 1, 0), Blocks.AIR.defaultBlockState(), FLAGS);
        }
        BoundingBox vestibule = LabyrinthPlaces.localVestibule();
        for (int x = vestibule.minX(); x <= vestibule.maxX(); x++) {
            for (int y = vestibule.minY(); y <= vestibule.maxY(); y++) {
                for (int z = vestibule.minZ(); z <= vestibule.maxZ(); z++) {
                    boolean corridor = z >= 2 && x >= -1 && x <= 1 && y >= 0 && y <= 3;
                    boolean lining = z >= 2 && x >= -2 && x <= 2 && y >= -1 && y <= 4;
                    BlockState state = corridor ? Blocks.AIR.defaultBlockState()
                            : !lining ? SOLID
                            : y == -1 ? floor
                            : y == 4 ? ceiling
                            : wall;
                    if (z == 1) {
                        // Trodden earth is a little lower than a block and holds no door: the threshold is of the wall there.
                        state = x == 0 && y == -1 && floor.isFaceSturdy(level, base, Direction.UP) ? floor : wall;
                    }
                    if(level.dimension().equals(HouseDimensions.OUTSIDE))state=ScenePlaytestRepairs.arrivalSkin(new BlockPos(x,y,z),state);
                    BuildBlocks.set(level,base.offset(x, y, z), state, FLAGS);
                }
            }
        }
        for (int z = 6; z <= vestibule.maxZ(); z += 8) {
            hangLantern(level, base.offset(0, 3, z), !floor.equals(LabyrinthDomestic.FLOOR));
        }
        threshold(level, base);
    }

    /** The floor behind the entry door, from side to side where the opening in the room's own wall is wider than the door. */
    private static void threshold(ServerLevel level, BlockPos base) {
        int west = 0, east = 0;
        while (west < 4 && BuildBlocks.state(level, base.offset(-west - 1, 0, 0)).isAir()) west++;
        while (east < 4 && BuildBlocks.state(level, base.offset(east + 1, 0, 0)).isAir()) east++;
        BlockPos inside = base.north();
        boolean wider = BuildBlocks.state(level, inside.offset(-west - 1, 0, 0)).isAir() || BuildBlocks.state(level, inside.offset(east + 1, 0, 0)).isAir();
        if (west < 4 && east < 4 && wider) sill(level, base.offset(-west, 0, 0), base.offset(east, 0, 0), Direction.NORTH);
        else sill(level, base, Direction.NORTH);
    }

    /**
     * 0.4.836: a doorway is cut out of a wall, and the wall had stayed lying under it: nearly every door of the House was stepped
     * through over a block of wallpaper, plaster or siding. What lies there is the floor of the room it opens on.
     */
    static void sill(ServerLevel level, BlockPos doorway, Direction room) {
        BlockPos under = doorway.below();
        BlockState laid = BuildBlocks.state(level, under);
        boolean wall = false;
        for (Direction side : new Direction[]{room.getClockWise(), room.getCounterClockWise()}) for (int y = 0; y <= 2; y++)
            wall |= BuildBlocks.state(level, under.relative(side).above(y)).is(laid.getBlock());
        if (!wall) return;
        for (Direction way : new Direction[]{room, room.getOpposite()}) {
            BlockPos beside = under.relative(way);
            BlockState floor = BuildBlocks.state(level, beside);
            if (floor.is(laid.getBlock())) return;
            // A half step, water or the clay a place is cut from is no floor to go by: then the one on the other side.
            if (floor.is(SOLID.getBlock()) || floor.hasBlockEntity() || !floor.isCollisionShapeFullBlock(level, beside)) continue;
            BuildBlocks.set(level, under, floor, FLAGS);
            return;
        }
    }

    /** The same for an opening of more than one block, from one side of it to the other. */
    static void sill(ServerLevel level, BlockPos from, BlockPos to, Direction room) {
        for (BlockPos at : BlockPos.betweenClosed(from, to)) sill(level, at.immutable(), room);
    }

    static void doors(ServerLevel level, BlockPos base, LabyrinthPlace place) {
        Block block = place == LabyrinthPlace.TETHER ? TetherRegistry.ENTRY_HATCH.get() : Blocks.SPRUCE_DOOR; // 0.4.813: the station's own hatch
        for (LabyrinthPlace.DoorSpec spec : place.doors()) {
            if (OnwardDoors.isOnward(spec)) continue;
            placeDoor(level, base.offset(spec.rel()), spec.facing(), block);
            sill(level, base.offset(spec.rel()), spec.facing());
        }
    }

    /** An ordinary spruce door, shut, set into a wall, facing the side it is approached from. */
    public static void placeDoor(ServerLevel level, BlockPos lower, Direction facing) {
        placeDoor(level, lower, facing, Blocks.SPRUCE_DOOR);
    }

    /** The same with a door of a scene's own. */
    public static void placeDoor(ServerLevel level, BlockPos lower, Direction facing, Block block) {
        BlockState door = block.defaultBlockState()
                .setValue(DoorBlock.FACING, facing)
                .setValue(DoorBlock.HINGE, DoorHingeSide.LEFT)
                .setValue(DoorBlock.OPEN, false);
        BuildBlocks.set(level,lower, door.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER), FLAGS);
        BuildBlocks.set(level,lower.above(), door.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER), FLAGS);
    }

    static void hangLantern(ServerLevel level, BlockPos pos, boolean soul) {
        Block lantern = soul ? Blocks.SOUL_LANTERN : Blocks.LANTERN;
        BuildBlocks.set(level,pos, lantern.defaultBlockState().setValue(LanternBlock.HANGING, true), FLAGS);
    }

    static BlockState stairs(Block block, Direction back) {
        return block.defaultBlockState().setValue(StairBlock.FACING, back);
    }

    static void bed(ServerLevel level, BlockPos foot, Direction toHead, Block bed) {
        BlockState state = bed.defaultBlockState().setValue(BedBlock.FACING, toHead);
        BuildBlocks.set(level,foot, state.setValue(BedBlock.PART, BedPart.FOOT), FLAGS);
        BuildBlocks.set(level,foot.relative(toHead), state.setValue(BedBlock.PART, BedPart.HEAD), FLAGS);
    }

    static BlockState barrel(Direction facing) {
        return Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, facing);
    }

    static BlockState candle(int count, boolean lit) {
        return Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, count).setValue(CandleBlock.LIT, lit);
    }

    static int flags() {
        return FLAGS;
    }
}

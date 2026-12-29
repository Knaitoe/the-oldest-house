package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.Chunks;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.house.HouseSavedData;
import io.github.knaitoe.theoldesthouse.house.HouseWatchers;
import io.github.knaitoe.theoldesthouse.house.HouseWriting;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * The gray's relationship with light.
 *
 * Early on, somebody has tried to help. Deeper in, the fixtures themselves
 * thin out and unattended light sources stop being reliable landmarks. The House rearranges lights, rather than simply deleting them:
 * the exception is the authored Light Sink, whose entire point is consumption.
 */
public final class LabyrinthLighting {
    private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

    public static final BlockPos TOM_NOTE = new BlockPos(-3, 0, -3);
    public static final BlockPos TOM_CACHE = new BlockPos(3, 0, -9);

    private static final Map<UUID, Integer> DEPTH = new HashMap<>();
    private static final Map<UUID, Long> NEXT_SHIFT = new HashMap<>();
    /** Physical hall light state is shared: once the House darkens a hall, it does not brighten for the next visitor. */
    private static final Map<LabyrinthPlace, Integer> HALL_BAND = new HashMap<>();
    private static final Map<LabyrinthPlace, Integer> HALL_LAYOUT = new HashMap<>();

    private LabyrinthLighting() {
    }

    public static void buildEarlyAid(MinecraftServer server, ServerLevel level, BlockPos base) {
        level.setBlock(
                base.offset(TOM_NOTE),
                Blocks.LECTERN.defaultBlockState()
                        .setValue(LecternBlock.FACING, Direction.EAST)
                        .setValue(LecternBlock.HAS_BOOK, true),
                FLAGS
        );
        if (level.getBlockEntity(base.offset(TOM_NOTE)) instanceof LecternBlockEntity lectern) {
            lectern.setBook(tomsNote());
        }

        level.setBlock(base.offset(TOM_CACHE), Blocks.BARREL.defaultBlockState(), FLAGS);
        if (level.getBlockEntity(base.offset(TOM_CACHE)) instanceof Container cache) {
            boolean empty = true;
            for (int i = 0; i < cache.getContainerSize(); i++) {
                empty &= cache.getItem(i).isEmpty();
            }
            if (empty) {
                cache.setItem(0, new ItemStack(Items.TORCH, 14));
                cache.setItem(1, new ItemStack(Items.BREAD, 2));
                cache.setItem(2, new ItemStack(LabyrinthRegistry.CHALK.get()));
                cache.setItem(3, new ItemStack(LabyrinthRegistry.TRAIL_SPOOL.get()));
            }
        }
    }

    /** Move the actual aid book/page once; never restock it or touch an occupied room. */
    public static boolean moveAidLectern(ServerLevel level,BlockPos origin){
        var data=LabyrinthData.get(level.getServer());var done=data.state("junction_note_0127");String key=Long.toString(origin.asLong());
        if(done.getBoolean(key))return true;
        var base=LabyrinthPlaces.base(origin,LabyrinthPlace.JUNCTION);var from=base.offset(-3,0,-6);var to=base.offset(TOM_NOTE);
        if(!Chunks.column(level,from)||!Chunks.column(level,to)||!level.areEntitiesLoaded(net.minecraft.world.level.ChunkPos.asLong(from)))return false;
        if(level.players().stream().anyMatch(p->p.getCamera().distanceToSqr(from.getCenter())<16*16))return false;
        var state=level.getBlockState(from);
        if(state.is(Blocks.LECTERN)&&level.getBlockEntity(from) instanceof LecternBlockEntity original){
            if(!NavigationAids.isClear(level.getBlockState(to))||level.getBlockState(to.below()).getCollisionShape(level,to.below()).isEmpty())return false;
            var book=original.getBook();int page=original.getPage();
            original.setBook(ItemStack.EMPTY);level.setBlock(from,Blocks.AIR.defaultBlockState(),FLAGS|Block.UPDATE_SUPPRESS_DROPS);
            level.setBlock(to,state.setValue(LecternBlock.FACING,Direction.EAST),FLAGS);
            if(level.getBlockEntity(to) instanceof LecternBlockEntity moved){moved.setBook(book);var saved=moved.saveWithoutMetadata(level.registryAccess());saved.putInt("Page",page);moved.loadWithComponents(saved,level.registryAccess());moved.setChanged();}
        }
        done.putBoolean(key,true);data.setState("junction_note_0127",done);return true;
    }

    /** One finite upgrade of existing aid barrels; never replaces player contents. */
    public static void upgradeNavigationCache(ServerLevel level, BlockPos origin, LabyrinthPlace place) {
        if (place != LabyrinthPlace.JUNCTION && place != LabyrinthPlace.EXPLORER_CAMP) return;
        LabyrinthData data = LabyrinthData.get(level.getServer());
        var state = data.state("navigation_cache_048");
        if (state.getBoolean(place.id())) return;
        BlockPos base = LabyrinthPlaces.base(origin, place);
        if (base == null) return;
        BlockPos pos = base.offset(place == LabyrinthPlace.JUNCTION ? TOM_CACHE : LabyrinthCampsite.CACHE);
        if (!(level.getBlockEntity(pos) instanceof Container cache)) return;
        var supplies = new ArrayList<ItemStack>();
        supplies.add(new ItemStack(LabyrinthRegistry.CHALK.get()));
        supplies.add(new ItemStack(LabyrinthRegistry.TRAIL_SPOOL.get()));
        if (place == LabyrinthPlace.EXPLORER_CAMP) {
            supplies.add(new ItemStack(Items.BONE, 4));
            supplies.add(new ItemStack(Items.COD, 3));
        }
        boolean complete = true;
        for (int supplyIndex=0;supplyIndex<supplies.size();supplyIndex++) {
            ItemStack supply = supplies.get(supplyIndex);
            String supplied = place.id() + "_" + supplyIndex;
            if (state.getBoolean(supplied)) continue;
            boolean present = false;
            for (int i=0;i<cache.getContainerSize();i++) present |= cache.getItem(i).is(supply.getItem());
            if (present) { state.putBoolean(supplied, true); continue; }
            int empty = -1;
            for (int i=0;i<cache.getContainerSize();i++) if (cache.getItem(i).isEmpty()) { empty=i; break; }
            if (empty < 0) { complete=false; continue; }
            cache.setItem(empty, supply);
            state.putBoolean(supplied, true);
        }
        cache.setChanged();
        state.putBoolean(place.id(), complete);
        data.setState("navigation_cache_048", state);
    }

    public static ItemStack tomsNote() {
        return HouseWriting.book(
                "For anyone passing through",
                "Tom",
                HouseWriting.WritingStyle.PLAIN,
                List.of(
                        "I left some bread and spare lights in the barrel. Take what you need. "
                                + "Sit down for a bit before you go on.\n\nSomeone has swept this end of the passage. "
                                + "The cupboards further along are mostly empty.",
                        "There are chalk and string too. Mark the door you came through before choosing the next one.\n\n"
                                + "If you find a tap that works, fill your bottle. "
                                + "Please leave a little food for the next person.\n\n-Tom"
                )
        );
    }

    public static void onArrive(ServerPlayer player, LabyrinthPlace place) {
        if (place.kind() != LabyrinthPlace.Kind.GRAY) {
            DEPTH.remove(player.getUUID());
            NEXT_SHIFT.remove(player.getUUID());
            return;
        }
        int depth = LabyrinthData.get(player.server).returnDepth(player.getUUID());
        DEPTH.put(player.getUUID(), depth);
        NEXT_SHIFT.putIfAbsent(player.getUUID(), (long) player.server.getTickCount() + rearrangeInterval(depth));

        BlockPos origin = HouseSavedData.get(player.server).houseOrigin();
        if (origin != null) {
            upgradeNavigationCache(player.serverLevel(), origin, place);
            applyPhysicalDepth(player.serverLevel(), origin, place, depth);
        }
    }

    public static int darknessBand(int returnDepth) {
        if (returnDepth < LabyrinthPacing.STRANGE_DEPTH) {
            return 0;
        }
        if (returnDepth < LabyrinthPacing.DEEP_DEPTH) {
            return 1;
        }
        if (returnDepth < LabyrinthPacing.ABYSS_DEPTH) {
            return 2;
        }
        return 3;
    }

    public static int rearrangeInterval(int returnDepth) {
        return Math.max(90, 260 - Math.max(0, returnDepth - 2) * 24);
    }

    public static boolean isPortableLight(BlockState state) {
        return state.is(Blocks.TORCH)
                || state.is(Blocks.WALL_TORCH)
                || state.is(Blocks.SOUL_TORCH)
                || state.is(Blocks.SOUL_WALL_TORCH)
                || state.is(Blocks.LANTERN)
                || state.is(Blocks.SOUL_LANTERN);
    }

    /**
     * The Labyrinth normally rejects building. Light is the deliberate
     * exception in gray space: Tom's cache is meant to be usable, and those
     * player-made landmarks are what the House later learns to rearrange.
     */
    public static boolean allowsPlacing(Level level, BlockPos pos, BlockState placed) {
        if (!level.dimension().equals(HouseDimensions.INTERIOR)
                || level.getServer() == null
                || !isPortableLight(placed)) {
            return false;
        }
        BlockPos origin = HouseSavedData.get(level.getServer()).houseOrigin();
        if (origin != null && FinaleArchitecture.contains(origin, pos)) return true;
        LabyrinthPlace place = origin == null ? null : LabyrinthPlaces.placeAt(origin, pos);
        return place != null
                && place.kind() == LabyrinthPlace.Kind.GRAY
                && place != LabyrinthPlace.LIGHT_SINK
                && (!LabyrinthMaze.isMaze(place) || !LabyrinthMaze.nearFold(LabyrinthMaze.layout(level.getServer(), place),
                        pos.subtract(LabyrinthPlaces.base(origin, place))));
    }

    /** Pure rule for tests and callers that already know the place. */
    public static boolean allowsPortableLightIn(LabyrinthPlace place, BlockState placed) {
        return place != null
                && place.kind() == LabyrinthPlace.Kind.GRAY
                && place != LabyrinthPlace.LIGHT_SINK
                && isPortableLight(placed);
    }

    public static boolean mayRearrange(LabyrinthPlace place) {
        return switch (place) {
            case JUNCTION, GRAY_CORRIDOR, LONG_HALLWAY, HOTEL_HALLWAY,
                    FOLDED_MAZE, DEEP_MAZE, ABYSS_MAZE,
                    FALSE_DISTANCE, COMPRESSION_PASSAGE, MOVING_THRESHOLD, DUPLICATE_PASSAGE -> true;
            default -> false;
        };
    }

    public static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (server.getTickCount() % 10 != 0) {
            return;
        }
        ServerLevel level = server.getLevel(HouseDimensions.INTERIOR);
        BlockPos origin = HouseSavedData.get(server).houseOrigin();
        if (level == null || origin == null) {
            clearAll();
            return;
        }
        if(origin.equals(LabyrinthData.get(server).builtOrigin()))moveAidLectern(level,origin);

        long now = server.getTickCount();
        LabyrinthData data = LabyrinthData.get(server);
        for (ServerPlayer player : level.players()) {
            LabyrinthPlace place = LabyrinthPlaces.placeAt(origin, player.blockPosition());
            if (place == null || place.kind() != LabyrinthPlace.Kind.GRAY) {
                DEPTH.remove(player.getUUID());
                NEXT_SHIFT.remove(player.getUUID());
                continue;
            }

            int depth = data.returnDepth(player.getUUID());
            DEPTH.put(player.getUUID(), depth);
            applyPhysicalDepth(level, origin, place, depth);

            if (darknessBand(depth) == 0 || !mayRearrange(place)) {
                continue;
            }

            long next = NEXT_SHIFT.getOrDefault(player.getUUID(), now + rearrangeInterval(depth));
            if (now < next) {
                NEXT_SHIFT.putIfAbsent(player.getUUID(), next);
                continue;
            }
            NEXT_SHIFT.put(player.getUUID(), now + rearrangeInterval(depth));

            // "Sometimes" matters. A fixed clock becomes a mechanic the
            // player farms; one-in-three checks keeps it uncanny.
            if (player.getRandom().nextInt(3) != 0) {
                continue;
            }
            rearrangeOne(level, origin, place, player);
        }
    }

    private static boolean isPhysicalHall(LabyrinthPlace place) {
        return LabyrinthMaze.isMaze(place)
                || place == LabyrinthPlace.LONG_HALLWAY
                || place == LabyrinthPlace.HOTEL_HALLWAY;
    }

    private static int effectiveBand(LabyrinthPlace place, int returnDepth) {
        int band = darknessBand(returnDepth);
        // The hotel is only dealt at the deepest maze tier. Even if a short
        // return stack reaches it, it should never feel as well-lit as the
        // first gray corridors.
        if (LabyrinthMaze.isMaze(place)) band = Math.max(band, darknessBand(LabyrinthMaze.minimumDepth(place)));
        return place == LabyrinthPlace.HOTEL_HALLWAY ? Math.max(2, band) : band;
    }

    private static void applyPhysicalDepth(
            ServerLevel level,
            BlockPos origin,
            LabyrinthPlace place,
            int returnDepth
    ) {
        if (!isPhysicalHall(place)) {
            return;
        }
        int wanted = effectiveBand(place, returnDepth);
        int current = HALL_BAND.getOrDefault(place, 0);
        if (wanted <= current) {
            return;
        }
        HALL_BAND.put(place, wanted);
        BlockPos base = LabyrinthPlaces.base(origin, place);
        if (base == null) {
            return;
        }
        if (LabyrinthMaze.isMaze(place)) {
            LabyrinthMaze.refreshLights(level, base, place, wanted, HALL_LAYOUT.getOrDefault(place, 1));
        } else {
            LabyrinthLoops.refreshAuthoredLights(level, base, place);
        }
    }

    public static int authoredLightCount(LabyrinthPlace place, int returnDepth) {
        int band = effectiveBand(place, returnDepth);
        if (LabyrinthMaze.isMaze(place)) {
            return LabyrinthMaze.lightPositions(place, band, 1).size();
        }
        if (place == LabyrinthPlace.LONG_HALLWAY || place == LabyrinthPlace.HOTEL_HALLWAY) {
            return loopLightOffsets(place, band, 0).size();
        }
        return -1;
    }

    private static List<BlockPos> corridorLightPositions(int band, int layout) {
        int[][] patterns = {
                {-4, -13, -22},
                {-6, -15, -24},
                {-3, -11, -20},
                {-8, -17, -26}
        };
        int count = switch (Math.max(0, Math.min(3, band))) {
            case 0 -> 3;
            case 1 -> 2;
            case 2 -> 1;
            default -> 0;
        };
        int[] pattern = patterns[Math.floorMod(layout, patterns.length)];
        List<BlockPos> result = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            result.add(new BlockPos(0, 3, pattern[i]));
        }
        return result;
    }

    private static void refreshCorridorLights(ServerLevel level, BlockPos base, int band, int layout) {
        // Clear every authored ceiling anchor, but never floor/wall torches a
        // player spent. Those are allowed to become their own landmarks.
        for (int variant = 0; variant < 4; variant++) {
            for (BlockPos rel : corridorLightPositions(0, variant)) {
                BlockPos pos = base.offset(rel);
                if (level.getBlockState(pos).is(Blocks.SOUL_LANTERN)) {
                    level.setBlock(pos, Blocks.AIR.defaultBlockState(), FLAGS);
                }
            }
        }
        for (BlockPos rel : corridorLightPositions(band, layout)) {
            level.setBlock(
                    base.offset(rel),
                    Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true),
                    FLAGS
            );
        }
    }

    static List<Integer> loopLightOffsets(LabyrinthPlace place, int band, int layout) {
        int index = Math.floorMod(layout, 4);
        if (band >= 3) {
            return List.of();
        }
        if (place == LabyrinthPlace.LONG_HALLWAY) {
            if (band == 0) {
                return switch (index) {
                    case 0 -> List.of(-2, -5);
                    case 1 -> List.of(-3, -5);
                    case 2 -> List.of(-2, -4);
                    default -> List.of(-3, -4);
                };
            }
            return List.of(new int[] {-4, -5, -3, -2}[index]);
        }
        if (place == LabyrinthPlace.HOTEL_HALLWAY) {
            return List.of(new int[] {-4, -5, -3, -2}[index]);
        }
        return List.of();
    }

    @Nullable
    static BlockState loopLightState(LabyrinthPlace place, int localZ) {
        int band = HALL_BAND.getOrDefault(place, place == LabyrinthPlace.HOTEL_HALLWAY ? 2 : 0);
        int layout = HALL_LAYOUT.getOrDefault(place, 0);
        if (!loopLightOffsets(place, band, layout).contains(localZ)) {
            return null;
        }
        Block block = place == LabyrinthPlace.HOTEL_HALLWAY && band == 0 ? Blocks.LANTERN : Blocks.SOUL_LANTERN;
        return block.defaultBlockState().setValue(LanternBlock.HANGING, true);
    }

    public static boolean rearrangeOne(
            ServerLevel level,
            BlockPos origin,
            LabyrinthPlace place,
            ServerPlayer player
    ) {
        if (!mayRearrange(place)) {
            return false;
        }
        BlockPos base = LabyrinthPlaces.base(origin, place);
        if (base != null && (place == LabyrinthPlace.LONG_HALLWAY || place == LabyrinthPlace.HOTEL_HALLWAY)) {
            return rearrangeLoopHall(level, base, place);
        }
        BoundingBox room = place.room();
        if (base == null || room == null) {
            return false;
        }

        List<BlockPos> lights = new ArrayList<>();
        for (BlockPos cursor : BlockPos.betweenClosed(
                base.getX() + room.minX(), base.getY() + room.minY(), base.getZ() + room.minZ(),
                base.getX() + room.maxX(), base.getY() + room.maxY(), base.getZ() + room.maxZ())) {
            BlockState state = level.getBlockState(cursor);
            boolean authoredCorridorLamp = LabyrinthMaze.isMaze(place)
                    && cursor.getY() == base.getY() + 3
                    && state.is(Blocks.SOUL_LANTERN);
            if (!authoredCorridorLamp && isPortableLight(state) && !HouseWatchers.isWatched(level, cursor)) {
                lights.add(cursor.immutable());
            }
        }
        if (lights.isEmpty()) {
            return false;
        }

        // Prefer the lamp furthest from the entrance. Over repeated unseen
        // changes, illumination slowly retreats behind the player.
        lights.sort((a, b) -> Integer.compare(a.getZ(), b.getZ()));
        for (BlockPos source : lights) {
            BlockPos target = retreatTarget(level, base, room, place, source, player);
            if (target == null) {
                continue;
            }
            BlockState moved = standingVersion(level.getBlockState(source));
            level.setBlock(source, Blocks.AIR.defaultBlockState(), FLAGS);
            level.setBlock(target, moved, FLAGS);
            // 0.4.588: a light a reader set down is still theirs to take up where the House has put it.
            PlacedLights.moved(level.getServer(), source, target);
            return true;
        }
        return false;
    }

    private static boolean rearrangeLoopHall(ServerLevel level, BlockPos base, LabyrinthPlace place) {
        int oldLayout = HALL_LAYOUT.getOrDefault(place, 0);
        int nextLayout = Math.floorMod(oldLayout + 1, 4);

        List<BlockPos> watched = new ArrayList<>();
        watched.addAll(LabyrinthLoops.authoredLightPositions(base, place, oldLayout));
        watched.addAll(LabyrinthLoops.authoredLightPositions(base, place, nextLayout));
        for (BlockPos pos : watched) {
            if (HouseWatchers.isWatched(level, pos)) {
                return false;
            }
        }

        HALL_LAYOUT.put(place, nextLayout);
        LabyrinthLoops.refreshAuthoredLights(level, base, place);
        return true;
    }

    @Nullable
    private static BlockPos retreatTarget(
            ServerLevel level,
            BlockPos base,
            BoundingBox room,
            LabyrinthPlace place,
            BlockPos source,
            ServerPlayer player
    ) {
        int sourceRelZ = source.getZ() - base.getZ();
        int minZ = Math.max(sourceRelZ + 4, room.minZ() + 1);
        int maxZ = Math.min(-2, room.maxZ() - 1);
        if (minZ > maxZ) {
            return null;
        }

        for (int attempt = 0; attempt < 28; attempt++) {
            int x = room.minX() + 1 + player.getRandom().nextInt(Math.max(1, room.maxX() - room.minX() - 1));
            int z = minZ + player.getRandom().nextInt(maxZ - minZ + 1);
            BlockPos target = base.offset(x, 0, z);
            if (!level.getBlockState(target).isAir()
                    || !level.getBlockState(target.above()).isAir()
                    || !level.getBlockState(target.below()).isCollisionShapeFullBlock(level, target.below())
                    || HouseWatchers.isWatched(level, target)
                    || (LabyrinthMaze.isMaze(place) && LabyrinthMaze.nearFold(LabyrinthMaze.layout(level.getServer(), place), target.subtract(base)))
                    || nearDoor(place, base, target)) {
                continue;
            }
            return target;
        }
        return null;
    }

    private static boolean nearDoor(LabyrinthPlace place, BlockPos base, BlockPos target) {
        for (LabyrinthPlace.DoorSpec spec : place.doors()) {
            if (base.offset(spec.rel()).distManhattan(target) <= 2) {
                return true;
            }
        }
        return false;
    }

    private static BlockState standingVersion(BlockState state) {
        if (state.is(Blocks.WALL_TORCH)) {
            return Blocks.TORCH.defaultBlockState();
        }
        if (state.is(Blocks.SOUL_WALL_TORCH)) {
            return Blocks.SOUL_TORCH.defaultBlockState();
        }
        if ((state.is(Blocks.LANTERN) || state.is(Blocks.SOUL_LANTERN))
                && state.hasProperty(LanternBlock.HANGING)) {
            return state.setValue(LanternBlock.HANGING, false);
        }
        return state;
    }

    public static void clearPlayer(UUID player) {
        DEPTH.remove(player);
        NEXT_SHIFT.remove(player);
    }

    public static void clearAll() {
        DEPTH.clear();
        NEXT_SHIFT.clear();
        HALL_BAND.clear();
        HALL_LAYOUT.clear();
    }
}

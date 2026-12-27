package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.house.Chunks;
import io.github.knaitoe.theoldesthouse.house.HouseDimensions;
import io.github.knaitoe.theoldesthouse.house.HouseSavedData;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.DirtPathBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;

/**
 * One finishing pass per scene (0.4.42), after its construction and dressing:
 * lanterns hang from something, wall fittings face a wall, nothing that would
 * pop off on the next block update is left standing, trees are rooted, the
 * authored foliage does not decay, creatures are not buried, outdoor scenes
 * end in woods rather than at the void, and interiors that are not dark by
 * design are lit. It only changes blocks that are defective or empty space,
 * never story volumes, doors' approaches or block entities.
 */
public final class ScenePolish {
    public static final String STATE = "scene_polish_0442";
    private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
    /** Darkness is the point of these. */
    private static final Set<LabyrinthPlace> DARK_BY_DESIGN = EnumSet.of(LabyrinthPlace.LIGHT_SINK, LabyrinthPlace.BLIND_STRETCH,
            LabyrinthPlace.PRESERVED_CAVE,
            LabyrinthPlace.TED_CAVER, LabyrinthPlace.FLOODED_PASSAGE, LabyrinthPlace.HIDE_AND_CLAP,
            // The night vigil and the torch-marked hunt are played in the dark.
            LabyrinthPlace.GOATMAN, LabyrinthPlace.HOLLOWAY_CAMP);
    /** Floating fragments are the anomaly here. */
    private static final Set<LabyrinthPlace> FLOATING_BY_DESIGN = EnumSet.of(LabyrinthPlace.GRAVITY_DRIFT, LabyrinthPlace.FRACTURED_WALKWAY);
    /** Uneasy places stay dim: about half their floor may stay in shadow. */
    private static final Set<LabyrinthPlace> DIM = EnumSet.of(LabyrinthPlace.COMPRESSION_PASSAGE, LabyrinthPlace.FALSE_DISTANCE,
            LabyrinthPlace.MOVING_THRESHOLD, LabyrinthPlace.DUPLICATE_PASSAGE, LabyrinthPlace.GRAVITY_DRIFT, LabyrinthPlace.FRACTURED_WALKWAY,
            LabyrinthPlace.LONG_HALLWAY, LabyrinthPlace.HOTEL_HALLWAY, LabyrinthPlace.SPIRAL_STAIR, LabyrinthPlace.MOTHER_DEN,
            LabyrinthPlace.GOATMAN, LabyrinthPlace.SEANCE, LabyrinthPlace.CRIMSON_HALL, LabyrinthPlace.USHER, LabyrinthPlace.CHILD_ROOM,
            LabyrinthPlace.GHOSTS_SET, LabyrinthPlace.CONFESSION, LabyrinthPlace.GRAY_CORRIDOR, LabyrinthPlace.WHALE,
            LabyrinthPlace.STONE_GALLERY, LabyrinthPlace.STONE_CROSSING, LabyrinthPlace.STONE_DESCENT);
    /** The mazes keep most of their dark, with a lamp often enough to read the walls by. */
    private static final Set<LabyrinthPlace> SPARSE = EnumSet.of(LabyrinthPlace.FOLDED_MAZE, LabyrinthPlace.DEEP_MAZE, LabyrinthPlace.ABYSS_MAZE);
    static final int BORDER = 12;

    private ScenePolish() {}

    /**
     * Every room the House builds and then dresses ({@link LabyrinthPlace.Made#DRESSED}). A room built whole by its own builder is
     * never polished (0.4.226: one property in place of this method's list of exceptions, which a new room could be missing from).
     */
    public static boolean applies(LabyrinthPlace place) {
        return !place.authored() && place.room() != null && place.slot() >= 0;
    }

    private static String key(BlockPos origin, LabyrinthPlace place) {
        return origin.asLong() + ":" + place.id();
    }

    /**
     * Polishes a freshly built scene and records it, so the in-place pass leaves it alone,
     * then hands a polished scene on to its composition (0.4.46).
     * 0.4.835: while a plan is being written every pass is a step of it, and a pass over the whole of a scene a step for every few thousand
     * cells: they had all come in one tick, a fifth of a second and more in the larger scenes.
     */
    public static void polishOnce(ServerLevel level, BlockPos origin, LabyrinthPlace place) {
        polish(level, origin, place);
        BuildBlocks.part(level, () -> {
            if (applies(place) && LabyrinthData.get(level.getServer()).state(STATE).getBoolean(key(origin, place)))
                SceneCraft.craftOnce(level, origin, place);
        });
        BuildBlocks.after(level, () -> SceneSupportRepairs.repairOnce(level, origin, place));
        BuildBlocks.after(level, () -> SceneReview.fresh(level, origin, place));
        if (place == LabyrinthPlace.BARN_WELL) BuildBlocks.after(level, () -> Farmstead.fresh(level, origin));
        if (place == LabyrinthPlace.WHALE) BuildBlocks.after(level, () -> WhaleHospital.fresh(level, origin));
        BuildBlocks.after(level, () -> PlaytestScenes0488.fresh(level, LabyrinthPlaces.base(origin, place), place));
        BuildBlocks.after(level, () -> VignetteInteriors.fresh(level, origin, place));
        BuildBlocks.after(level, () -> PlaytestScenery130.fresh(level, origin, place));
    }

    private static void polish(ServerLevel level, BlockPos origin, LabyrinthPlace place) {
        if (!applies(place) || LabyrinthData.get(level.getServer()).state(STATE).getBoolean(key(origin, place))) return;
        BlockPos base = LabyrinthPlaces.base(origin, place);
        if (base == null) return;
        apply(level, base, place);
        BuildBlocks.after(level, () -> {
            LabyrinthData data = LabyrinthData.get(level.getServer());
            CompoundTag done = data.state(STATE);
            done.putBoolean(key(origin, place), true);
            data.setState(STATE, done);
        });
    }

    /** An explicit rebuild authors the room again, so it is polished (and composed) again. */
    public static void forget(MinecraftServer server, BlockPos origin, LabyrinthPlace place) {
        if(place==LabyrinthPlace.WHALE)WhaleHospital.forget(server,origin);
        SceneCraft.forget(server, origin, place);
        ScenePlaytestRepairs.forget(server, origin, place);
        SceneSupportRepairs.forget(server,origin,place);
        SceneReview.forget(server,origin,place);
        SceneHuntReview.forget(server,origin,place);
        PlaytestSceneReview.forget(server,origin,place);
        PlaytestScenes0488.forget(server,origin,place);
        if(place==LabyrinthPlace.BARN_WELL)Farmstead.forget(server,origin);
        var coverLevel=server.getLevel(io.github.knaitoe.theoldesthouse.house.HouseDimensions.OUTSIDE);
        if(coverLevel!=null&&StaceyCover.SITES.contains(place))StaceyCover.forget(coverLevel,LabyrinthPlaces.base(origin,place),place);
        LabyrinthData data = LabyrinthData.get(server);
        CompoundTag done = data.state(STATE);
        if (done.contains(key(origin, place))) {
            done.remove(key(origin, place));
            data.setState(STATE, done);
        }
    }




    /** Tickets let chunks load between ticks; a scene is never pulled in synchronously. The elk rebuild waits on the same test. */
    static boolean loaded(ServerLevel level, AABB area, BlockPos ticket) {
        boolean ready = true;
        for (int x = ((int) Math.floor(area.minX)) >> 4; x <= ((int) Math.ceil(area.maxX) - 1) >> 4; x++)
            for (int z = ((int) Math.floor(area.minZ)) >> 4; z <= ((int) Math.ceil(area.maxZ) - 1) >> 4; z++) {
                ChunkPos chunk = new ChunkPos(x, z);
                level.getChunkSource().addRegionTicket(TicketType.PORTAL, chunk, 3, ticket);
                ready &= Chunks.here(level, new BlockPos(x << 4, ticket.getY(), z << 4)) && level.areEntitiesLoaded(chunk.toLong());
            }
        return ready;
    }

    // ------------------------------------------------------------------

    /** Applies every rule to one scene, one after another. */
    public static void apply(ServerLevel level, BlockPos base, LabyrinthPlace place) {
        BoundingBox r = place.room();
        int wide = r.maxX() - r.minX() + 1, high = r.maxY() - r.minY() + 1;
        List<BlockPos> lamps = new ArrayList<>();
        BuildBlocks.after(level, () -> specifics(level, base, place));
        BuildBlocks.layers(level, r.minZ(), r.maxZ(), wide * high, z -> foliageAndFittings(level, base, place, z, lamps));
        BuildBlocks.after(level, () -> lanterns(level, base, place, lamps));
        if (!FLOATING_BY_DESIGN.contains(place)) floatingTrees(level, base, place);
        BuildBlocks.after(level, () -> unbury(level, base, place));
        if (NovelRooms.outside(place)) {
            SceneDressing.groundCover(level, base, place);
            // A row of it is a wood at its ends, and takes a step for itself.
            BuildBlocks.layers(level, r.minX() - BORDER, r.maxX() + BORDER, BuildBlocks.MAX_VISITS, x -> border(level, base, place, x));
        }
        else if (!DARK_BY_DESIGN.contains(place)) {
            SceneDressing.apply(level, base, place);
            if (!lit(place)) return;
            var lit = new Lighting(level, base, place);
            BuildBlocks.until(level, lit::read);
            BuildBlocks.after(level, () -> light(lit, darkAllowed(place)));
        }
    }

    // ------------------------------------------------------------------
    // Supports a few authored props were built without.

    private static boolean emptyOrWater(ServerLevel level, BlockPos at) {
        BlockState state = level.getBlockState(at);
        return state.isAir() || state.is(Blocks.WATER);
    }

    private static void support(ServerLevel level, BlockPos at, BlockState state) {
        if (emptyOrWater(level, at)) level.setBlock(at, state, FLAGS);
    }

    private static void specifics(ServerLevel level, BlockPos base, LabyrinthPlace place) {
        switch (place) {
            // The drowned bell tower gets the beam its bell hangs from.
            case PHONE_CANOE -> support(level, base.offset(0, -1, -37), Blocks.DEEPSLATE_BRICKS.defaultBlockState());
            // The last chamber's red light stands on a post.
            case MASQUE -> support(level, base.offset(0, 0, -77), Blocks.POLISHED_BLACKSTONE_BRICK_WALL.defaultBlockState());
            // The cabin television stands on a cabinet.
            case END_WORLD_CABIN -> {
                BlockPos under = base.offset(7, 0, -24);
                if (level.getBlockState(under).isAir()) {
                    level.setBlock(under, io.github.knaitoe.theoldesthouse.house.HouseBlocks.HOUSEHOLD_FURNITURE.get().defaultBlockState()
                            .setValue(io.github.knaitoe.theoldesthouse.house.HouseholdFurnitureBlock.KIND,
                                    io.github.knaitoe.theoldesthouse.house.HouseholdFurnitureBlock.Kind.CHEST_OF_DRAWERS)
                            .setValue(io.github.knaitoe.theoldesthouse.house.HouseholdFurnitureBlock.FACING, Direction.SOUTH), FLAGS);
                }
            }
            // The corridor's wall behind each nursery door is opened, or the nurseries are sealed.
            case HILL_NURSERY -> {
                for (int x : new int[]{-3, 3})
                    for (int y = 0; y <= 1; y++) {
                        BlockPos gap = base.offset(x, y, -16);
                        if (!level.getBlockState(gap).isAir() && !level.getBlockState(gap).hasBlockEntity()) set(level, gap, Blocks.AIR.defaultBlockState());
                    }
            }
            // The cell wall's gouged block reaches the floor.
            // The garden pool is a basin with walls, not water hanging over the space under the floor.
            case BLY_ROUTE -> {
                for (int y = -4; y <= -2; y++)
                    for (int x = -2; x <= 2; x++)
                        for (int z = -51; z <= -40; z++)
                            if (Math.abs(x) == 2 || z == -51 || z == -40) {
                                BlockPos at = base.offset(x, y, z);
                                if (level.getBlockState(at).isAir() || level.getBlockState(at).is(Blocks.WATER) && (Math.abs(x) == 2 || z == -51 || z == -40))
                                    set(level, at, Blocks.STONE_BRICKS.defaultBlockState());
                            }
            }
            default -> { }
        }
    }

    private static void set(ServerLevel level, BlockPos at, BlockState state) {
        level.setBlock(at, state, FLAGS);
    }

    private static boolean reserved(LabyrinthPlace place, int x, int y, int z) {
        for (var door : place.doors())
            if (Math.abs(x - door.rel().getX()) <= 1 && Math.abs(z - door.rel().getZ()) <= 2
                    && y >= door.rel().getY() - 1 && y <= door.rel().getY() + 2) return true;
        return VignetteInteriors.claimed(place, x, y, z) || VignetteArchitecture.storyReserved(place, x, y, z);
    }

    private static boolean vanilla(BlockState state) {
        return "minecraft".equals(BuiltInRegistries.BLOCK.getKey(state.getBlock()).getNamespace());
    }

    // ------------------------------------------------------------------
    // Fittings that cannot stay where they are, and foliage that would decay.

    /** One layer of the scene; the lanterns met on the way are noted for {@link #lanterns}. */
    private static void foliageAndFittings(ServerLevel level, BlockPos base, LabyrinthPlace place, int z, List<BlockPos> lamps) {
        BoundingBox r = place.room();
        for (BlockPos at : BlockPos.betweenClosed(base.offset(r.minX(), r.minY(), z), base.offset(r.maxX(), r.maxY(), z))) {
            BlockState state = level.getBlockState(at);
            if (state.isAir()) continue;
            if (state.getBlock() instanceof LanternBlock) lamps.add(at.immutable());
            if (state.getBlock() instanceof LeavesBlock && !state.getValue(LeavesBlock.PERSISTENT)) {
                level.setBlock(at, state.setValue(LeavesBlock.PERSISTENT, true), FLAGS);
                continue;
            }
            if (!vanilla(state) || state.canSurvive(level, at)) continue;
            BlockPos pos = at.immutable();
            BlockState turned = reorient(level, pos, state);
            if (turned != null) {
                level.setBlock(pos, turned, FLAGS);
                continue;
            }
            Block block = state.getBlock();
            if (block instanceof WallSignBlock) {
                sign(level, pos, state);
                continue;
            }
            if (state.hasBlockEntity()) continue;
            if (block instanceof DoorBlock) {
                if (state.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER && level.getBlockState(pos.below()).canBeReplaced()) {
                    level.setBlock(pos.below(), floorLike(level, pos.below()), FLAGS);
                }
            } else if (block instanceof DirtPathBlock) {
                level.setBlock(pos, Blocks.DIRT.defaultBlockState(), FLAGS);
            } else if (block instanceof LanternBlock) {
                // Handled with the chains below.
            } else if (block instanceof LeverBlock || block instanceof ButtonBlock) {
                // Working controls are kept where the story put them.
                TheOldestHouse.LOGGER.debug("Left an unsupported control in {} at {}", place.id(), pos);
            } else if (block instanceof SugarCaneBlock || block instanceof SnowLayerBlock || block instanceof DoublePlantBlock
                    || !state.isCollisionShapeFullBlock(level, pos)) {
                // What vanilla would drop on the next neighbour update: take it now, with no item.
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), FLAGS | Block.UPDATE_SUPPRESS_DROPS);
            }
        }
    }

    /**
     * A wall sign set into the wall line itself steps out onto the wall's face,
     * which is restored behind it; a free-standing one gets a post. Its words
     * are kept either way.
     */
    private static void sign(ServerLevel level, BlockPos pos, BlockState state) {
        Direction facing = state.getValue(WallSignBlock.FACING);
        BlockState left = level.getBlockState(pos.relative(facing.getClockWise())), right = level.getBlockState(pos.relative(facing.getCounterClockWise()));
        BlockPos front = pos.relative(facing);
        CompoundTag words = level.getBlockEntity(pos) == null ? null : level.getBlockEntity(pos).saveWithoutMetadata(level.registryAccess());
        if (left.is(right.getBlock()) && left.isCollisionShapeFullBlock(level, pos) && !left.hasBlockEntity() && level.getBlockState(front).isAir()) {
            level.setBlock(pos, left, FLAGS);
            level.setBlock(front, state, FLAGS);
            restore(level, front, words);
            return;
        }
        var key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        Block standing = BuiltInRegistries.BLOCK.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(key.getNamespace(),
                key.getPath().replace("_wall_sign", "_sign")));
        BlockPos ground = pos.below();
        while (ground.getY() > pos.getY() - 4 && level.getBlockState(ground).isAir()) ground = ground.below();
        if (!(standing instanceof StandingSignBlock) || !level.getBlockState(ground).isFaceSturdy(level, ground, Direction.UP)) return;
        for (BlockPos post = ground.above(); post.getY() < pos.getY(); post = post.above())
            level.setBlock(post, Blocks.SPRUCE_FENCE.defaultBlockState(), FLAGS);
        level.setBlock(pos, standing.defaultBlockState().setValue(StandingSignBlock.ROTATION, RotationSegment.convertToSegment(facing)), FLAGS);
        restore(level, pos, words);
    }

    private static void restore(ServerLevel level, BlockPos pos, CompoundTag words) {
        var entity = level.getBlockEntity(pos);
        if (entity == null || words == null) return;
        entity.loadWithComponents(words, level.registryAccess());
        entity.setChanged();
        level.sendBlockUpdated(pos, level.getBlockState(pos), level.getBlockState(pos), Block.UPDATE_CLIENTS);
    }

    /** The same fitting turned to the first way it can hang or stand, keeping everything else. */
    private static BlockState reorient(ServerLevel level, BlockPos pos, BlockState state) {
        List<Property<?>> turning = new ArrayList<>();
        for (Property<?> property : state.getProperties())
            if (property == BlockStateProperties.HORIZONTAL_FACING || property == BlockStateProperties.FACING
                    || property == BlockStateProperties.ATTACH_FACE || property == BlockStateProperties.BELL_ATTACHMENT
                    || property == BlockStateProperties.HANGING) turning.add(property);
        if (turning.isEmpty() || state.getBlock() instanceof DoorBlock) return null;
        for (BlockState candidate : state.getBlock().getStateDefinition().getPossibleStates()) {
            boolean same = true;
            for (Property<?> property : state.getProperties())
                if (!turning.contains(property) && !candidate.getValue(property).equals(state.getValue(property))) {
                    same = false;
                    break;
                }
            if (same && candidate != state && candidate.canSurvive(level, pos)) return candidate;
        }
        return null;
    }

    private static BlockState floorLike(ServerLevel level, BlockPos pos) {
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockState next = level.getBlockState(pos.relative(side));
            if (next.isCollisionShapeFullBlock(level, pos.relative(side)) && !next.hasBlockEntity()) return next;
        }
        return Blocks.SPRUCE_PLANKS.defaultBlockState();
    }

    // ------------------------------------------------------------------
    // Hanging lanterns hang from something.

    private static void lanterns(ServerLevel level, BlockPos base, LabyrinthPlace place, List<BlockPos> lamps) {
        int top = base.getY() + place.room().maxY() + 3;
        for (BlockPos lamp : lamps) {
            BlockState state = level.getBlockState(lamp);
            if (!(state.getBlock() instanceof LanternBlock)) continue; // taken down since it was noted
            if (FLOATING_BY_DESIGN.contains(place) && state.getValue(LanternBlock.HANGING)) continue;
            if (!state.getValue(LanternBlock.HANGING)) {
                if (state.canSurvive(level, lamp)) continue;
                level.setBlock(lamp, state.setValue(LanternBlock.HANGING, true), FLAGS);
                state = level.getBlockState(lamp);
            }
            BlockPos up = lamp.above();
            while (level.getBlockState(up).getBlock() instanceof ChainBlock && up.getY() < top) up = up.above();
            if (Block.canSupportCenter(level, up, Direction.DOWN)) continue;
            // Run the chain on up to the ceiling, if there is one close above.
            BlockPos ceiling = up;
            while (ceiling.getY() < top && level.getBlockState(ceiling).isAir()) ceiling = ceiling.above();
            if (ceiling.getY() < top && Block.canSupportCenter(level, ceiling, Direction.DOWN) && ceiling.getY() - lamp.getY() <= 12) {
                for (BlockPos c = up; c.getY() < ceiling.getY(); c = c.above()) level.setBlock(c, Blocks.CHAIN.defaultBlockState(), FLAGS);
                continue;
            }
            // Nothing overhead: a lamp post from the ground instead.
            for (BlockPos c = lamp.above(); c.getY() < up.getY(); c = c.above()) level.setBlock(c, Blocks.AIR.defaultBlockState(), FLAGS);
            BlockPos ground = lamp.below();
            while (ground.getY() > lamp.getY() - 8 && level.getBlockState(ground).getCollisionShape(level, ground).isEmpty()
                    && level.getFluidState(ground).isEmpty()) ground = ground.below();
            boolean sturdy = level.getBlockState(ground).isFaceSturdy(level, ground, Direction.UP);
            if (!sturdy) {
                level.setBlock(lamp, Blocks.AIR.defaultBlockState(), FLAGS);
                continue;
            }
            for (BlockPos c = ground.above(); c.getY() < lamp.getY(); c = c.above()) level.setBlock(c, Blocks.SPRUCE_FENCE.defaultBlockState(), FLAGS);
            level.setBlock(lamp, state.setValue(LanternBlock.HANGING, false), FLAGS);
        }
    }

    // ------------------------------------------------------------------
    // Trees that stand on nothing (planted before a lake was dug under them).

    private static boolean foliage(BlockState state) {
        return state.is(BlockTags.LOGS) || state.is(BlockTags.LEAVES) || state.is(Blocks.VINE);
    }

    private static void floatingTrees(ServerLevel level, BlockPos base, LabyrinthPlace place) {
        BoundingBox r = place.room();
        int sx = r.maxX() - r.minX() + 1, sy = r.maxY() - r.minY() + 1, sz = r.maxZ() - r.minZ() + 1;
        BitSet solid = new BitSet(sx * sy * sz), tree = new BitSet(sx * sy * sz), seen = new BitSet(sx * sy * sz);
        BuildBlocks.layers(level, 0, sx - 1, sy * sz, x -> {
            BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
            for (int y = 0; y < sy; y++) for (int z = 0; z < sz; z++) {
                at.set(base.getX() + r.minX() + x, base.getY() + r.minY() + y, base.getZ() + r.minZ() + z);
                BlockState state = level.getBlockState(at);
                if (state.isAir() || state.is(Blocks.LIGHT) || state.is(Blocks.BARRIER)) continue;
                if (!level.getFluidState(at).isEmpty() && state.getCollisionShape(level, at).isEmpty()) continue;
                int i = (x * sy + y) * sz + z;
                solid.set(i);
                if (foliage(state)) tree.set(i);
            }
        });
        // Then one tree a step, with whatever its crown touches.
        int[] from = {0};
        BuildBlocks.until(level, () -> {
            int first = tree.nextSetBit(from[0]);
            while (first >= 0 && seen.get(first)) first = tree.nextSetBit(first + 1);
            if (first < 0) return true;
            from[0] = first + 1;
            IntArrayList cells = new IntArrayList();
            cells.add(first);
            seen.set(first);
            boolean grounded = false;
            for (int head = 0; head < cells.size(); head++) {
                int c = cells.getInt(head);
                int z = c % sz, y = (c / sz) % sy, x = c / (sz * sy);
                if (x == 0 || y == 0 || z == 0 || x == sx - 1 || z == sz - 1) grounded = true; // may continue outside the scene
                int[][] n = {{x + 1, y, z}, {x - 1, y, z}, {x, y + 1, z}, {x, y - 1, z}, {x, y, z + 1}, {x, y, z - 1}};
                for (int[] p : n) {
                    if (p[0] < 0 || p[1] < 0 || p[2] < 0 || p[0] >= sx || p[1] >= sy || p[2] >= sz) continue;
                    int k = (p[0] * sy + p[1]) * sz + p[2];
                    if (!solid.get(k) || seen.get(k)) continue;
                    if (tree.get(k)) {
                        seen.set(k);
                        cells.add(k);
                    } else grounded = true; // rests on something that is not a tree
                }
            }
            if (grounded || cells.size() > 800) return false;
            for (int c : cells) {
                int z = c % sz, y = (c / sz) % sy, x = c / (sz * sy);
                if (!reserved(place, r.minX() + x, r.minY() + y, r.minZ() + z))
                    level.setBlock(base.offset(r.minX() + x, r.minY() + y, r.minZ() + z), Blocks.AIR.defaultBlockState(), FLAGS);
            }
            return false;
        });
    }

    // ------------------------------------------------------------------
    // Creatures placed inside blocks step out into the nearest open space.

    private static void unbury(ServerLevel level, BlockPos base, LabyrinthPlace place) {
        BoundingBox r = place.room();
        AABB box = new AABB(base.getX() + r.minX(), base.getY() + r.minY(), base.getZ() + r.minZ(),
                base.getX() + r.maxX() + 1, base.getY() + r.maxY() + 1, base.getZ() + r.maxZ() + 1);
        for (Mob mob : level.getEntitiesOfClass(Mob.class, box, Mob::isInWall)) {
            BlockPos from = mob.blockPosition();
            search:
            for (int d = 1; d <= 3; d++)
                for (BlockPos to : BlockPos.betweenClosed(from.offset(-d, -1, -d), from.offset(d, d, d))) {
                    AABB body = mob.getType().getDimensions().makeBoundingBox(to.getX() + 0.5D, to.getY(), to.getZ() + 0.5D);
                    if (level.noCollision(mob, body) && level.getBlockState(to.below()).isFaceSturdy(level, to.below(), Direction.UP)) {
                        mob.moveTo(to.getX() + 0.5D, to.getY(), to.getZ() + 0.5D, mob.getYRot(), mob.getXRot());
                        break search;
                    }
                }
        }
    }

    // ------------------------------------------------------------------
    // Outdoor scenes end in a wood, not at the edge of the world.

    private static boolean ground(BlockState state) {
        return state.is(BlockTags.DIRT) || state.is(Blocks.SAND) || state.is(Blocks.RED_SAND) || state.is(Blocks.SNOW_BLOCK)
                || state.is(Blocks.GRAVEL) || state.is(Blocks.SANDSTONE) || state.is(Blocks.STONE) || state.is(Blocks.CLAY);
    }

    private static void border(ServerLevel level, BlockPos base, LabyrinthPlace place, int x) {
        BoundingBox r = place.room();
        for (int z = r.minZ() - BORDER; z <= r.maxZ() + BORDER; z++) {
            if (x >= r.minX() && x <= r.maxX() && z >= r.minZ() && z <= r.maxZ()) continue;
            // The arrival vestibule behind the entry door stays exactly as the door copies it.
            if (Math.abs(x) <= 10 && z >= 0 && z <= 20) continue;
            // 0.4.836: nor is the ravine across the plain's far end filled in, or the ground beyond it closed off: the plain runs on there.
            if (place == LabyrinthPlace.PLAIN && Math.abs(x) <= Landscapes.PLAIN_HALF_WIDTH && z < Landscapes.PLAIN_FAR) continue;
            int cx = Math.max(r.minX(), Math.min(r.maxX(), x)), cz = Math.max(r.minZ(), Math.min(r.maxZ(), z));
            int surface = -1;
            BlockState top = Blocks.GRASS_BLOCK.defaultBlockState();
            boolean found = false;
            for (int y = Math.min(r.maxY(), 12); y >= Math.max(r.minY(), -12); y--) {
                BlockState s = level.getBlockState(base.offset(cx, y, cz));
                if (s.isAir() || !s.getFluidState().isEmpty() || s.canBeReplaced()) continue;
                if (ground(s)) {
                    surface = y;
                    top = s.is(BlockTags.DIRT) && !s.is(Blocks.PODZOL) && !s.is(Blocks.COARSE_DIRT) && !s.is(Blocks.MYCELIUM)
                            ? Blocks.GRASS_BLOCK.defaultBlockState() : s;
                    found = true;
                    break;
                }
            }
            if (!found) surface = -1;
            surface = Math.min(surface, 2);
            int distance = Math.max(Math.max(r.minX() - x, x - r.maxX()), Math.max(r.minZ() - z, z - r.maxZ()));
            // Already standing ground here (an earlier ring, or the scene's own skirt) is left alone.
            if (!level.getBlockState(base.offset(x, surface, z)).isAir()) continue;
            BlockState under = top.is(Blocks.RED_SAND) ? Blocks.RED_SANDSTONE.defaultBlockState() : top.is(Blocks.SAND) ? Blocks.SANDSTONE.defaultBlockState()
                    : top.is(Blocks.SNOW_BLOCK) ? Blocks.SNOW_BLOCK.defaultBlockState() : Blocks.DIRT.defaultBlockState();
            for (int y = surface - 4; y < surface; y++) level.setBlock(base.offset(x, y, z), under, FLAGS);
            level.setBlock(base.offset(x, surface, z), top, FLAGS);
            boolean snowy = top.is(Blocks.SNOW_BLOCK);
            BlockState leaves = Blocks.SPRUCE_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
            // 0.4.240 (owner, on the plain: "let's make trees more appropriate to plains"): the plain and any other dry ground
            // (sandstone, red sand; a lake's sand beach keeps its pine woods) grows flat-topped acacias and dead brush, and ends in
            // a dune ridge rather than a wall of spruce.
            boolean dry = place == LabyrinthPlace.PLAIN || top.is(Blocks.SANDSTONE) || top.is(Blocks.RED_SAND);
            // 0.4.284: Camp Blood stands in the Pine Barrens: its edge is pitch pine over a scrub-oak thicket, not spruce.
            boolean barrens = place == LabyrinthPlace.CAMP_BLOOD;
            int hash = Math.floorMod(x * 734287 + z * 912931 + place.ordinal() * 31, 97);
            if (distance >= BORDER - 1) {
                if (dry) {
                    // The far edge is a dune too high to see over, in steps.
                    int ridge = 6 + Math.floorMod(x + z, 3) + (distance >= BORDER ? 2 : 0);
                    for (int y = surface + 1; y <= surface + ridge; y++)
                        level.setBlock(base.offset(x, y, z), (place == LabyrinthPlace.PLAIN ? (y == surface + ridge ? Blocks.RED_SAND : Blocks.RED_SANDSTONE) : y == surface + ridge ? Blocks.SAND : Blocks.SANDSTONE).defaultBlockState(), FLAGS);
                    continue;
                }
                // The far edge is undergrowth too thick to see through.
                if (barrens) {
                    // Scrub oak to head height, the pines' needles over it, and a ragged top.
                    int wall = 8 + Math.floorMod(hash, 3);
                    BlockState scrub = Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
                    for (int y = surface + 1; y <= surface + wall; y++) level.setBlock(base.offset(x, y, z), y <= surface + 3 ? scrub : leaves, FLAGS);
                    continue;
                }
                for (int y = surface + 1; y <= surface + 9; y++) level.setBlock(base.offset(x, y, z), leaves, FLAGS);
                continue;
            }
            if (dry) {
                BlockPos root = base.offset(x, surface + 1, z);
                if (distance >= 2 && hash < 5) acacia(level, root, 4 + hash % 2, hash);
                else if (distance >= 1 && hash > 82 && level.getBlockState(root).isAir())
                    level.setBlock(root, Blocks.DEAD_BUSH.defaultBlockState(), FLAGS);
                continue;
            }
            if (barrens) {
                BlockPos root = base.offset(x, surface + 1, z);
                if (distance >= 2 && hash < 13) pitchPine(level, root, 8 + hash % 4, hash, leaves);
                else if (distance >= 1 && hash >= 13 && hash < 40 && level.getBlockState(root).isAir()) {
                    BlockState scrub = Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
                    level.setBlock(root, scrub, FLAGS);
                    if (hash % 3 != 0 && level.getBlockState(root.above()).isAir()) level.setBlock(root.above(), scrub, FLAGS);
                } else if (distance >= 1 && hash > 80 && level.getBlockState(root).isAir())
                    level.setBlock(root, (hash % 2 == 0 ? Blocks.FERN : Blocks.SHORT_GRASS).defaultBlockState(), FLAGS);
                continue;
            }
            if (distance >= 2 && hash < 11 && !top.is(Blocks.SAND)) spruce(level, base.offset(x, surface + 1, z), 6 + hash % 5, leaves);
            else if (distance >= 1 && hash > 80 && top.is(Blocks.GRASS_BLOCK))
                level.setBlock(base.offset(x, surface + 1, z), (hash % 2 == 0 ? Blocks.FERN : Blocks.SHORT_GRASS).defaultBlockState(), FLAGS);
            else if (snowy && level.getBlockState(base.offset(x, surface + 1, z)).isAir()) {
                int deep = Landscapes.snow(x, z, .3, 3, 8564);
                if (deep > 0) level.setBlock(base.offset(x, surface + 1, z), Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, deep), FLAGS);
            }
        }
    }

    /** 0.4.240: an acacia of the savanna shape: a trunk that leans one way partway up, under a flat crown and a smaller one over it. */
    private static void acacia(ServerLevel level, BlockPos root, int height, int hash) {
        Direction lean = Direction.from2DDataValue(hash % 4);
        int bend = 2;
        BlockPos top = root.relative(lean, height - bend).above(height);
        for (int y = 0; y <= height + 2; y++) if (!level.getBlockState(root.above(y)).canBeReplaced()) return;
        BlockState log = Blocks.ACACIA_LOG.defaultBlockState(), leaf = Blocks.ACACIA_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
        for (int y = 0; y < bend; y++) level.setBlock(root.above(y), log, FLAGS);
        for (int i = 1; i <= height - bend; i++) level.setBlock(root.relative(lean, i).above(bend - 1 + i), log, FLAGS);
        level.setBlock(top.below(), log, FLAGS);
        for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
            if (Math.abs(dx) + Math.abs(dz) > 4 || Math.abs(dx) == 3 && Math.abs(dz) == 3) continue;
            BlockPos at = top.offset(dx, 0, dz);
            if (level.getBlockState(at).isAir()) level.setBlock(at, leaf, FLAGS);
        }
        for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) {
            BlockPos at = top.offset(dx, 1, dz);
            if (level.getBlockState(at).isAir()) level.setBlock(at, leaf, FLAGS);
        }
    }

    /**
     * 0.4.284, a pitch pine at Camp Blood's edge: a bare trunk under an open, flat-topped crown, with a crooked arm or two below it
     * ending in a tuft of needles. Grows only into open air.
     */
    private static void pitchPine(ServerLevel level, BlockPos root, int height, int hash, BlockState needles) {
        for (int y = 0; y <= height + 1; y++) if (!level.getBlockState(root.above(y)).canBeReplaced()) return;
        for (int y = 0; y < height; y++) level.setBlock(root.above(y), Blocks.SPRUCE_LOG.defaultBlockState(), FLAGS);
        for (int y = height - 2; y <= height; y++) {
            int radius = y == height ? 1 : 2;
            for (int dx = -radius; dx <= radius; dx++) for (int dz = -radius; dz <= radius; dz++) {
                int d2 = dx * dx + dz * dz;
                if (d2 > radius * radius + (radius > 1 ? 1 : 0) || d2 >= radius * radius && Math.floorMod(hash + dx * 7 + dz * 13 + y * 5, 3) == 0) continue;
                BlockPos at = root.offset(dx, y, dz);
                if (level.getBlockState(at).isAir()) level.setBlock(at, needles, FLAGS);
            }
        }
        for (int i = 0; i < 1 + hash % 2; i++) {
            int y = height - 4 - i * 2;
            if (y < 4) break;
            Direction side = Direction.from2DDataValue(Math.floorMod(hash + i * 3, 4));
            BlockPos arm = root.relative(side).above(y), tuft = arm.relative(side);
            if (!level.getBlockState(arm).isAir() || !level.getBlockState(tuft).isAir()) continue;
            level.setBlock(arm, Blocks.SPRUCE_LOG.defaultBlockState().setValue(net.minecraft.world.level.block.RotatedPillarBlock.AXIS, side.getAxis()), FLAGS);
            level.setBlock(tuft, needles, FLAGS);
            if (level.getBlockState(tuft.above()).isAir()) level.setBlock(tuft.above(), needles, FLAGS);
        }
    }

    /** A spruce of the ordinary shape: a straight trunk in narrowing rings of needles. */
    private static void spruce(ServerLevel level, BlockPos root, int height, BlockState leaves) {
        for (int y = 0; y < height; y++) {
            BlockPos at = root.above(y);
            if (!level.getBlockState(at).canBeReplaced()) return;
        }
        for (int y = 0; y < height; y++) {
            level.setBlock(root.above(y), Blocks.SPRUCE_LOG.defaultBlockState(), FLAGS);
        }
        for (int y = 2; y <= height; y++) {
            int fromTop = height - y;
            int radius = y == height ? 0 : fromTop % 2 == 0 ? Math.min(3, 1 + fromTop / 3) : Math.max(1, fromTop / 3);
            for (int dx = -radius; dx <= radius; dx++) for (int dz = -radius; dz <= radius; dz++) {
                if (Math.abs(dx) + Math.abs(dz) > radius + (radius > 1 ? 1 : 0)) continue;
                BlockPos at = root.offset(dx, y, dz);
                if (level.getBlockState(at).isAir()) {
                    level.setBlock(at, leaves, FLAGS);
                }
            }
        }
        level.setBlock(root.above(height + 1), leaves, FLAGS);
    }

    // ------------------------------------------------------------------
    // Interiors get enough light to read the room, hung from the ceiling.

    /** Block light over a scene's walkable floor, propagated the way blocks pass it (sky ignored). */
    static final class Lighting {
        final ServerLevel level;
        final LabyrinthPlace place;
        final BoundingBox r;
        final int sx, sy, sz;
        final int[] light;
        final boolean[] opaque;
        final List<BlockPos> floor = new ArrayList<>(), lamps = new ArrayList<>();
        final ArrayDeque<int[]> queue = new ArrayDeque<>();
        final BlockPos base;
        /** How many things stand about in the room, which of its layers is to be read next, and how many lamps it had before this pass. */
        int detail, next, found;
        /** The folds of a maze; none elsewhere. */
        final MazeLayout folds;
        private java.util.Set<BlockPos> walked;

        Lighting(ServerLevel level, BlockPos base, LabyrinthPlace place) {
            this.level = level;
            this.base = base;
            this.place = place;
            r = place.room();
            sx = r.maxX() - r.minX() + 1;
            sy = r.maxY() - r.minY() + 1;
            sz = r.maxZ() - r.minZ() + 1;
            light = new int[sx * sy * sz];
            opaque = new boolean[sx * sy * sz];
            folds = LabyrinthMaze.isMaze(place) ? LabyrinthMaze.layout(level.getServer(), place) : null;
        }

        /** The room as it stands now, all of it at once. */
        static Lighting of(ServerLevel level, BlockPos base, LabyrinthPlace place) {
            var room = new Lighting(level, base, place);
            while (!room.read()) { }
            return room;
        }

        /** Reads the room a few thousand cells a call, and when it has them all finds what floor can be reached; true once that is done. */
        boolean read() {
            BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
            int from = next;
            next = Math.min(sx, from + Math.max(1, BuildBlocks.MAX_VISITS / (sy * sz)));
            for (int x = from; x < next; x++) for (int y = 0; y < sy; y++) for (int z = 0; z < sz; z++) {
                at.set(base.getX() + r.minX() + x, base.getY() + r.minY() + y, base.getZ() + r.minZ() + z);
                BlockState state = level.getBlockState(at);
                if (SceneDressing.thing(level, at, state)) detail++;
                int i = (x * sy + y) * sz + z;
                opaque[i] = state.getLightBlock(level, at) >= 15;
                int emitted = state.getLightEmission();
                if (emitted > 0) {
                    light[i] = emitted;
                    queue.add(new int[]{x, y, z});
                    if (emitted >= 10) lamps.add(at.immutable());
                }
                if (y + 2 < sy && state.isFaceSturdy(level, at, Direction.UP)) {
                    BlockPos up = at.above();
                    if (level.getBlockState(up).getCollisionShape(level, up).isEmpty()
                            && level.getBlockState(up.above()).getCollisionShape(level, up.above()).isEmpty()
                            && level.getFluidState(up).isEmpty()) floor.add(up.immutable());
                }
            }
            if (from < sx) return false;
            spread(queue, light, opaque, sx, sy, sz);
            // Only floor a visitor can actually reach from a doorway counts: not the sealed
            // space above a roof, nor the inside of a wall.
            BitSet reachable = reachable(level, base, place, r, sx, sy, sz);
            floor.removeIf(cell -> {
                int x = cell.getX() - base.getX() - r.minX(), y = cell.getY() - base.getY() - r.minY(), z = cell.getZ() - base.getZ() - r.minZ();
                return !reachable.get((x * sy + y) * sz + z);
            });
            return true;
        }

        int index(BlockPos cell) {
            int x = cell.getX() - base.getX() - r.minX(), y = cell.getY() - base.getY() - r.minY(), z = cell.getZ() - base.getZ() - r.minZ();
            return (x * sy + y) * sz + z;
        }

        int at(BlockPos cell) {
            return light[index(cell)];
        }

        void add(BlockPos lamp, int value) {
            int x = lamp.getX() - base.getX() - r.minX(), y = lamp.getY() - base.getY() - r.minY(), z = lamp.getZ() - base.getZ() - r.minZ();
            if (x < 0 || y < 0 || z < 0 || x >= sx || y >= sy || z >= sz) return;
            light[(x * sy + y) * sz + z] = value;
            queue.add(new int[]{x, y, z});
            lamps.add(lamp);
            spread(queue, light, opaque, sx, sy, sz);
        }

        /**
         * Of the spots a lamp can hang over, the dark one farthest from every lamp there is, among those with a good deal of dark floor
         * round them (three fifths of the most there is round any), and in the middle of a passage rather than along its wall; of two
         * alike, the one farther from the lamps this pass has hung. So they stand apart over the whole of a place, and not in its corners
         * or all to one side.
         */
        BlockPos farthest(java.util.Collection<BlockPos> hooks) {
            var levels = new java.util.HashMap<Integer, int[]>();
            for (BlockPos cell : darkFloor()) {
                int x = cell.getX() - base.getX() - r.minX(), z = cell.getZ() - base.getZ() - r.minZ();
                levels.computeIfAbsent(cell.getY(), y -> new int[(sx + 1) * (sz + 1)])[(x + 1) * (sz + 1) + z + 1] = 1;
            }
            for (int[] sum : levels.values()) for (int x = 1; x <= sx; x++) for (int z = 1; z <= sz; z++)
                sum[x * (sz + 1) + z] += sum[(x - 1) * (sz + 1) + z] + sum[x * (sz + 1) + z - 1] - sum[(x - 1) * (sz + 1) + z - 1];
            int most = 0;
            for (BlockPos cell : hooks) if (at(cell) <= 3) most = Math.max(most, round(levels, cell, 7));
            BlockPos best = null;
            int farthest = Integer.MIN_VALUE, apart = 0;
            for (BlockPos cell : hooks) {
                if (at(cell) > 3 || 5 * round(levels, cell, 7) < 3 * most) continue;
                int far = 64, own = 64;
                for (int i = 0; i < lamps.size(); i++) {
                    BlockPos lamp = lamps.get(i);
                    int way = Math.abs(lamp.getX() - cell.getX()) + Math.abs(lamp.getZ() - cell.getZ()) + 2 * Math.abs(lamp.getY() - cell.getY());
                    far = Math.min(far, way);
                    if (i >= found) own = Math.min(own, way);
                }
                far += round(levels, cell, 1) - 2 * aside(cell);
                if (far > farthest || far == farthest && own > apart) {
                    farthest = far;
                    apart = own;
                    best = cell;
                }
            }
            return best;
        }

        /** How far off the middle of a passage a spot lies. Where one wall is more than four blocks away it is a room, and one spot as good as another. */
        private int aside(BlockPos cell) {
            int off = 0;
            for (Direction to : new Direction[]{Direction.EAST, Direction.SOUTH}) {
                int one = steps(cell, to), other = steps(cell, to.getOpposite());
                if (one <= 4 && other <= 4) off += Math.abs(one - other);
            }
            return off;
        }

        /** How many steps of floor there are from a spot to one side of it, up to five. */
        private int steps(BlockPos cell, Direction to) {
            if (walked == null) walked = new java.util.HashSet<>(floor);
            int n = 0;
            while (n < 5 && walked.contains(cell.relative(to, n + 1))) n++;
            return n;
        }

        /** In a maze, the same spot in the other side of a fold. */
        BlockPos twin(BlockPos cell) {
            BlockPos other = folds == null ? null : folds.twin(cell.subtract(base));
            return other == null ? null : base.offset(other);
        }

        /**
         * Whether the light of a larger room is spread over the whole of it: no third of its floor, from west to east or from the far end to
         * the near one, much darker than all of it together, and neither end much darker than the other.
         */
        boolean even() {
            if (floor.size() < 200) return true;
            double whole = dark();
            for (boolean across : new boolean[]{true, false}) {
                int least = Integer.MAX_VALUE, most = Integer.MIN_VALUE;
                for (BlockPos cell : floor) {
                    int n = across ? cell.getX() : cell.getZ();
                    least = Math.min(least, n);
                    most = Math.max(most, n);
                }
                if (most - least < 17) continue;
                double[] cells = new double[3], black = new double[3];
                for (BlockPos cell : floor) {
                    int third = ((across ? cell.getX() : cell.getZ()) - least) * 3 / (most - least + 1);
                    cells[third]++;
                    if (at(cell) <= 3) black[third]++;
                }
                for (int i = 0; i < 3; i++) if (cells[i] >= 40 && black[i] / cells[i] > whole + .35) return false;
                if (cells[0] >= 40 && cells[2] >= 40 && Math.abs(black[0] / cells[0] - black[2] / cells[2]) > .5) return false;
            }
            return true;
        }

        /** How much dark floor lies within so many blocks of a spot, on its own level. */
        private int round(java.util.Map<Integer, int[]> levels, BlockPos cell, int reach) {
            int x = cell.getX() - base.getX() - r.minX(), z = cell.getZ() - base.getZ() - r.minZ(), w = sz + 1;
            int x0 = Math.max(0, x - reach), z0 = Math.max(0, z - reach), x1 = Math.min(sx, x + reach + 1), z1 = Math.min(sz, z + reach + 1);
            int[] sum = levels.get(cell.getY());
            return sum[x1 * w + z1] - sum[x0 * w + z1] - sum[x1 * w + z0] + sum[x0 * w + z0];
        }

        /** What light a lamp at any spot would leave at this one: fifteen, less the way between them through whatever lets light by. */
        int[] toward(BlockPos cell) {
            int[] left = new int[light.length], c = {cell.getX() - base.getX() - r.minX(), cell.getY() - base.getY() - r.minY(), cell.getZ() - base.getZ() - r.minZ()};
            left[(c[0] * sy + c[1]) * sz + c[2]] = 15;
            queue.add(c);
            spread(queue, left, opaque, sx, sy, sz);
            return left;
        }

        double dark() {
            return floor.isEmpty() ? 0 : darkFloor().size() / (double) floor.size();
        }

        List<BlockPos> darkFloor() {
            var dark = new ArrayList<BlockPos>();
            for (BlockPos cell : floor) if (at(cell) <= 3) dark.add(cell);
            return dark;
        }
    }

    private static boolean passable(ServerLevel level, BlockPos pos, BlockState state) {
        Block block = state.getBlock();
        return state.getCollisionShape(level, pos).isEmpty() || block instanceof DoorBlock
                || block instanceof net.minecraft.world.level.block.TrapDoorBlock || block instanceof net.minecraft.world.level.block.FenceGateBlock;
    }

    /** Open space connected to the scene's doorways, through open doors and gates. */
    private static BitSet reachable(ServerLevel level, BlockPos base, LabyrinthPlace place, BoundingBox r, int sx, int sy, int sz) {
        BitSet seen = new BitSet(sx * sy * sz);
        ArrayDeque<int[]> queue = new ArrayDeque<>();
        for (var door : place.doors())
            for (Direction side : new Direction[]{door.facing(), door.facing().getOpposite()})
                for (int up = 0; up <= 1; up++) {
                    BlockPos start = base.offset(door.rel()).relative(side).above(up);
                    int x = start.getX() - base.getX() - r.minX(), y = start.getY() - base.getY() - r.minY(), z = start.getZ() - base.getZ() - r.minZ();
                    if (x < 0 || y < 0 || z < 0 || x >= sx || y >= sy || z >= sz) continue;
                    int i = (x * sy + y) * sz + z;
                    if (!seen.get(i) && passable(level, start, level.getBlockState(start))) {
                        seen.set(i);
                        queue.add(new int[]{x, y, z});
                    }
                }
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        while (!queue.isEmpty()) {
            int[] c = queue.poll();
            int[][] n = {{c[0] + 1, c[1], c[2]}, {c[0] - 1, c[1], c[2]}, {c[0], c[1] + 1, c[2]}, {c[0], c[1] - 1, c[2]}, {c[0], c[1], c[2] + 1}, {c[0], c[1], c[2] - 1}};
            for (int[] p : n) {
                if (p[0] < 0 || p[1] < 0 || p[2] < 0 || p[0] >= sx || p[1] >= sy || p[2] >= sz) continue;
                int k = (p[0] * sy + p[1]) * sz + p[2];
                if (seen.get(k)) continue;
                at.set(base.getX() + r.minX() + p[0], base.getY() + r.minY() + p[1], base.getZ() + r.minZ() + p[2]);
                if (!passable(level, at, level.getBlockState(at))) continue;
                seen.set(k);
                queue.add(p);
            }
        }
        return seen;
    }

    /** Walkable floor a visitor can reach from the scene's doorways. */
    public static List<BlockPos> reachableFloor(ServerLevel level, BlockPos base, LabyrinthPlace place) {
        return Lighting.of(level, base, place).floor;
    }

    /** Whether this pass hangs lamps in a room that is too dark: not in a hall that goes round, whose own lamps come and go with whoever walks it. */
    public static boolean lit(LabyrinthPlace place) {
        return applies(place) && !NovelRooms.outside(place) && !DARK_BY_DESIGN.contains(place) && !LabyrinthLoops.isLoop(place);
    }

    /** What of that floor lies in darkness (block light three or less). */
    public static List<BlockPos> darkFloor(ServerLevel level, BlockPos base, LabyrinthPlace place) {
        return Lighting.of(level, base, place).darkFloor();
    }

    /** The share of a scene's walkable floor left in darkness. */
    public static double darkFraction(ServerLevel level, BlockPos base, LabyrinthPlace place) {
        return Lighting.of(level, base, place).dark();
    }

    /** The share of a scene's floor that may stay dark. */
    static double darkAllowed(LabyrinthPlace place) {
        return SPARSE.contains(place) ? 0.6D : DIM.contains(place) ? 0.45D : 0.2D;
    }

    static void light(ServerLevel level, BlockPos base, LabyrinthPlace place, double darkAllowed) {
        light(Lighting.of(level, base, place), darkAllowed);
    }

    private static void light(Lighting map, double darkAllowed) {
        ServerLevel level = map.level;
        BlockPos base = map.base;
        LabyrinthPlace place = map.place;
        var dark = new java.util.HashSet<>(map.darkFloor());
        var doors = place.doors().stream().map(door -> step(base, door)).filter(dark::contains).toList();
        if (doors.isEmpty() && map.dark() <= darkAllowed && map.even()) return;
        map.found = map.lamps.size();
        // Every spot of the dark floor a lamp can hang over, and how high its ceiling is.
        var hooks = new java.util.LinkedHashMap<BlockPos, Integer>();
        for (BlockPos cell : map.darkFloor()) {
            int rx = cell.getX() - base.getX(), ry = cell.getY() - base.getY(), rz = cell.getZ() - base.getZ();
            if (reserved(place, rx, ry, rz)) continue;
            // The ceiling directly above, low enough to hang from.
            int ceiling = -1;
            for (int h = 2; h <= 12; h++) {
                BlockState s = level.getBlockState(cell.above(h));
                if (s.isAir()) continue;
                if (Block.canSupportCenter(level, cell.above(h), Direction.DOWN)) ceiling = h;
                break;
            }
            if (ceiling < 3) continue;
            boolean clear = true;
            for (int h = 2; h < ceiling && clear; h++) clear = level.getBlockState(cell.above(h)).isAir() && !reserved(place, rx, ry + h, rz);
            if (clear) hooks.put(cell, ceiling);
        }
        // In a maze's fold only where its other side can have one too.
        hooks.keySet().removeIf(cell -> map.twin(cell) != null && !hooks.containsKey(map.twin(cell)));
        // 0.4.841: a lamp first for every door that stands in the dark, so near that the door can be seen by it, however bright the rest may
        // be: whoever comes in must see where they are, and that there is a way on.
        for (BlockPos step : doors) {
            if (map.at(step) > 3) continue;
            int[] left = map.toward(step);
            var near = new ArrayList<BlockPos>();
            for (int least = 6; least > 3 && near.isEmpty(); least--)
                for (var hook : hooks.entrySet()) if (left[map.index(hook.getKey().above(lampAt(hook.getValue())))] >= least) near.add(hook.getKey());
            BlockPos cell = map.farthest(near);
            if (cell != null) hang(map, cell, hooks);
        }
        // Then one after another, each where the dark is widest, until enough of the floor is lit and no side of it left behind. It had been
        // gone over from west to east until enough of the whole was lit, and so the east of the mazes and the landings had stayed black.
        for (int lamps = 0; lamps < 60 && (map.dark() > darkAllowed || !map.even()); lamps++) {
            BlockPos cell = map.farthest(hooks.keySet());
            if (cell == null) break;
            hang(map, cell, hooks);
        }
    }

    /** The floor one step into the room from a door. */
    public static BlockPos step(BlockPos base, LabyrinthPlace.DoorSpec door) {
        return base.offset(door.rel()).relative(door.name().equals("entry") ? Direction.NORTH : door.facing());
    }

    private static int lampAt(int ceiling) {
        return Math.min(3, ceiling - 1);
    }

    /** A lamp over a spot of the floor; in a maze's fold one over the same spot of its other side as well. */
    private static void hang(Lighting map, BlockPos cell, java.util.Map<BlockPos, Integer> hooks) {
        hang(map, cell, hooks.remove(cell));
        BlockPos twin = map.twin(cell);
        if (twin != null) hang(map, twin, hooks.remove(twin));
    }

    private static void hang(Lighting map, BlockPos cell, int ceiling) {
        int lampAt = lampAt(ceiling);
        for (int h = lampAt + 1; h < ceiling; h++) map.level.setBlock(cell.above(h), Blocks.CHAIN.defaultBlockState(), FLAGS);
        map.level.setBlock(cell.above(lampAt), Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true), FLAGS);
        map.add(cell.above(lampAt), 15);
    }

    private static void spread(ArrayDeque<int[]> queue, int[] light, boolean[] opaque, int sx, int sy, int sz) {
        while (!queue.isEmpty()) {
            int[] c = queue.poll();
            int value = light[(c[0] * sy + c[1]) * sz + c[2]] - 1;
            if (value <= 0) continue;
            int[][] n = {{c[0] + 1, c[1], c[2]}, {c[0] - 1, c[1], c[2]}, {c[0], c[1] + 1, c[2]}, {c[0], c[1] - 1, c[2]}, {c[0], c[1], c[2] + 1}, {c[0], c[1], c[2] - 1}};
            for (int[] p : n) {
                if (p[0] < 0 || p[1] < 0 || p[2] < 0 || p[0] >= sx || p[1] >= sy || p[2] >= sz) continue;
                int k = (p[0] * sy + p[1]) * sz + p[2];
                if (opaque[k] || light[k] >= value) continue;
                light[k] = value;
                queue.add(p);
            }
        }
    }
}

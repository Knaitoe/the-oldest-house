package io.github.knaitoe.theoldesthouse.house;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Clearable;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.capabilities.Capabilities;

/**
 * Keeps the Overworld shell of The Oldest House consistent with the
 * authoritative House dimension.
 *
 * Block states flow both ways (explicit Overworld edits in, authoritative
 * domestic state out). Container contents never cross: they live only in the
 * House dimension, and Overworld proxies stay empty and cannot be opened,
 * broken or blown up. Copying inventories between two live containers let
 * items be taken from one copy and restored from the other.
 */
public final class HouseDimensionMirror {
    public static final int VIEW_RADIUS = 48;
    public static final int VIEW_BELOW_FLOOR = 6;
    public static final int VIEW_ABOVE_FLOOR = 24;

    /** Client updates only: no neighbour cascades, no drops. */
    static final int MIRROR_FLAGS = Block.UPDATE_CLIENTS
            | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS;

    private HouseDimensionMirror() {
    }

    public static void syncAtmosphere(ServerLevel overworld, ServerLevel interior) {
        interior.setDayTime(overworld.getDayTime());
        interior.setWeatherParameters(
                0,
                6000,
                overworld.isRaining(),
                overworld.isThundering()
        );
    }

    /** True inside the mirrored view region around the house (both dimensions). */
    public static boolean isSharedPosition(BlockPos origin, BlockPos pos) {
        return isNearHouse(origin, pos, VIEW_RADIUS)
                && pos.getY() >= origin.getY() - VIEW_BELOW_FLOOR
                && pos.getY() <= origin.getY() + VIEW_ABOVE_FLOOR
                && !isUnmirrored(origin, pos);
    }

    /**
     * Positions the two dimensions deliberately disagree on: the impossible
     * hallway, and the subtle changes that must not show from outside (or,
     * for the lit window, from inside). See {@link HouseShifts#isUnmirrored}.
     */
    public static boolean isUnmirrored(BlockPos origin, BlockPos pos) {
        return HouseImpossibleHallway.isInteriorOnlyPosition(origin, pos) || HouseShifts.isUnmirrored(origin, pos);
    }

    /** Cheap horizontal bounds test against the house envelope plus a margin. */
    public static boolean isNearHouse(BlockPos origin, BlockPos pos, int margin) {
        int relX = pos.getX() - origin.getX();
        int relZ = pos.getZ() - origin.getZ();
        return relX >= HouseLayout.MIN_X - margin
                && relX <= HouseLayout.MAX_X + margin
                && relZ >= HouseLayout.MIN_Z - margin
                && relZ <= HouseLayout.MAX_Z + margin;
    }

    /** True inside the house's own generated envelope (the domestic footprint). */
    public static boolean isDomesticPosition(BlockPos origin, BlockPos pos) {
        int relY = pos.getY() - origin.getY();
        return isNearHouse(origin, pos, 0)
                && relY >= HouseLayout.MIN_Y
                && relY <= HouseLayout.MAX_Y;
    }

    /**
     * 0.4.826: true within the manor's walls, the walls themselves with them: where every box of its own stands. The rest of the lot is
     * the yard round it, and what stands there a reader has set down.
     */
    public static boolean isWithinWalls(BlockPos origin, BlockPos pos) {
        int x = pos.getX() - origin.getX();
        int y = pos.getY() - origin.getY();
        int z = pos.getZ() - origin.getZ();
        return HouseLayout.isWithinMass(x, y, z) || HouseLayout.isRoomInterior(x, y, z);
    }

    /**
     * Whether a block entity carries items. These never cross dimensions,
     * whether through a container interface, {@link Clearable} (lecterns,
     * jukeboxes, campfires) or an item-handler capability (modded storage).
     */
    public static boolean isInventoryBearing(Level level, BlockEntity blockEntity) {
        if (blockEntity instanceof Clearable) {
            return true;
        }
        return level.getCapability(Capabilities.ItemHandler.BLOCK, blockEntity.getBlockPos(), null) != null;
    }

    /**
     * 0.4.826: a block entity that keeps a reader's own thing and gives it back when it comes down (a mounted fuse, a hung drawing).
     * {@link #kept} is the saved field it is under. The block is copied with its wall; the thing stays where the reader put it.
     */
    public interface Keeps {
        String kept();
    }

    /** What of a block entity goes into a copy with its block: everything but a reader's own thing kept in it. */
    public static CompoundTag shown(BlockEntity blockEntity, HolderLookup.Provider registries) {
        CompoundTag data = blockEntity.saveWithoutMetadata(registries);
        if (blockEntity instanceof Keeps keeps) {
            data.remove(keeps.kept());
        }
        return data;
    }

    /**
     * Copies what is shown of one block entity to another of the same type, which goes on keeping what it keeps itself.
     *
     * @return whether anything changed
     */
    static boolean copyShown(BlockEntity source, BlockEntity target, HolderLookup.Provider registries) {
        CompoundTag data = shown(source, registries);
        if (data.equals(shown(target, registries))) {
            return false;
        }
        if (target instanceof Keeps keeps) {
            Tag own = target.saveWithoutMetadata(registries).get(keeps.kept());
            if (own != null) {
                data.put(keeps.kept(), own);
            }
        }
        target.loadWithComponents(data, registries);
        target.setChanged();
        return true;
    }

    /**
     * 0.4.826: a box in the yard that is not as the House has it only because it is in use (a furnace lit, a barrel open, a hung
     * drawing's hands full): the same block on both sides, outside the walls. What it holds never crosses, so this does not either.
     */
    static boolean isInUseInTheYard(ServerLevel overworld, BlockPos origin, BlockPos pos, BlockState insideState) {
        BlockState outsideState = overworld.getBlockState(pos);
        if (!outsideState.is(insideState.getBlock()) || isWithinWalls(origin, pos)) {
            return false;
        }
        // 0.4.847: a chest that has got its other half since, or has lost it, is another chest.
        if (outsideState.hasProperty(ChestBlock.TYPE) && outsideState.getValue(ChestBlock.TYPE) != insideState.getValue(ChestBlock.TYPE)) {
            return false;
        }
        BlockEntity blockEntity = overworld.getBlockEntity(pos);
        return blockEntity != null && (blockEntity instanceof Keeps || isInventoryBearing(overworld, blockEntity));
    }

    /** 0.4.834: a block that a piston has in its grip, for the few ticks it is on its way. It is no more than that piston's own, and is never copied. */
    static boolean isOnItsWay(Level level, BlockPos pos) {
        return level.getBlockState(pos).is(Blocks.MOVING_PISTON) && level.getBlockEntity(pos) != null;
    }

    /**
     * Copies the block state and any non-inventory block-entity data from one
     * dimension to the other at the same position.
     *
     * @return whether anything in the target changed
     */
    public static boolean copyStateAndBlockEntity(ServerLevel source, ServerLevel target, BlockPos pos) {
        BlockState sourceState = source.getBlockState(pos);
        boolean changed = false;

        // Native terrain in both dimensions already matches because the House
        // dimension uses the same Overworld generator and seed. Only overlay
        // actual differences.
        if (sourceState != target.getBlockState(pos)) {
            target.setBlock(pos, sourceState, MIRROR_FLAGS);
            changed = true;
        }

        return copyBlockEntityData(source, target, pos) || changed;
    }

    /**
     * Copies saved block-entity data (signs, banners, skulls...) but never
     * inventories. Metadata such as id/coordinates is not copied; the target
     * keeps its own identity and receives only custom/component data.
     */
    static boolean copyBlockEntityData(ServerLevel source, ServerLevel target, BlockPos pos) {
        BlockEntity sourceEntity = source.getBlockEntity(pos);
        if (sourceEntity == null) {
            return false;
        }
        BlockEntity targetEntity = target.getBlockEntity(pos);

        // A state replacement should already have created the correct target
        // block entity. Refuse to load data across different entity types
        // rather than risk corrupting a modded block.
        if (targetEntity == null || sourceEntity.getType() != targetEntity.getType()) {
            return false;
        }
        if (isInventoryBearing(source, sourceEntity) || isInventoryBearing(target, targetEntity)) {
            return false;
        }

        if (!copyShown(sourceEntity, targetEntity, target.registryAccess())) {
            return false;
        }

        BlockState state = target.getBlockState(pos);
        target.sendBlockUpdated(pos, state, state, Block.UPDATE_ALL);
        return true;
    }

    /**
     * Pushes the authoritative domestic footprint from the House dimension to
     * the Overworld proxy. Impossible-only geometry is excluded.
     *
     * Reads chunk storage directly (one chunk lookup per column rather than
     * per block) and only serialises non-inventory block entities, which are
     * few; containers were previously saved to NBT twice a second each.
     *
     * @return number of positions whose state or data changed
     */
    public static int reconcileAuthoritativeDomestic(ServerLevel interior, ServerLevel overworld, BlockPos origin) {
        int minX = origin.getX() + HouseLayout.MIN_X;
        int maxX = origin.getX() + HouseLayout.MAX_X;
        int minZ = origin.getZ() + HouseLayout.CLEAR_MIN_Z;
        int maxZ = origin.getZ() + HouseLayout.MAX_Z;
        int minY = Math.max(overworld.getMinBuildHeight(), origin.getY() + HouseLayout.MIN_Y);
        int maxY = Math.min(overworld.getMaxBuildHeight() - 1, origin.getY() + HouseLayout.MAX_Y);

        int changed = 0;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        for (int cx = minX >> 4; cx <= maxX >> 4; cx++) {
            for (int cz = minZ >> 4; cz <= maxZ >> 4; cz++) {
                LevelChunk source = interior.getChunkSource().getChunkNow(cx, cz);
                LevelChunk target = overworld.getChunkSource().getChunkNow(cx, cz);
                if (source == null || target == null) {
                    // Unloaded on either side: nothing observable to correct.
                    continue;
                }

                int x0 = Math.max(minX, cx << 4);
                int x1 = Math.min(maxX, (cx << 4) + 15);
                int z0 = Math.max(minZ, cz << 4);
                int z1 = Math.min(maxZ, (cz << 4) + 15);

                for (int x = x0; x <= x1; x++) {
                    for (int z = z0; z <= z1; z++) {
                        for (int y = minY; y <= maxY; y++) {
                            pos.set(x, y, z);
                            BlockState state = source.getBlockState(pos);
                            if (state.is(Blocks.MOVING_PISTON) && source.getBlockEntity(pos) == null) {
                                // What an older version copied of a block on its way: nothing moves it any more, and nobody can take it away.
                                state = Blocks.AIR.defaultBlockState();
                                interior.setBlock(pos.immutable(), state, MIRROR_FLAGS);
                            }
                            if (state == target.getBlockState(pos)
                                    || state.is(Blocks.MOVING_PISTON)
                                    || isOnItsWay(overworld, pos)
                                    || isUnmirrored(origin, pos)
                                    || isInUseInTheYard(overworld, origin, pos, state)) {
                                continue;
                            }
                            if (YardBoxes.standsFull(interior, overworld, origin, pos)) {
                                copyStateAndBlockEntity(overworld, interior, pos.immutable());
                                continue;
                            }
                            overworld.setBlock(pos.immutable(), state, MIRROR_FLAGS);
                            changed++;
                        }
                    }
                }

                for (BlockEntity blockEntity : java.util.List.copyOf(source.getBlockEntities().values())) {
                    BlockPos bePos = blockEntity.getBlockPos();
                    if (bePos.getX() < x0 || bePos.getX() > x1
                            || bePos.getZ() < z0 || bePos.getZ() > z1
                            || bePos.getY() < minY || bePos.getY() > maxY
                            || isUnmirrored(origin, bePos)
                            || isInventoryBearing(interior, blockEntity)) {
                        continue;
                    }
                    if (copyBlockEntityData(interior, overworld, bePos)) {
                        changed++;
                    }
                }
            }
        }

        return changed;
    }
}

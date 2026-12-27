package io.github.knaitoe.theoldesthouse.house;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.ChestType;

/**
 * 0.4.847: the boxes readers set down in the House's yard, a chest or a shulker box on the grass. What is in one stays on the side it was
 * put in ({@link HouseDimensionMirror}), so on the far side of the mirror the same box stands empty.
 * <p>
 * Whoever took the empty one up took the full one with it, and a shulker box went with everything in it. The empty one stands now for as
 * long as there is something in the full one. And when the House had come down, its lot was cleared of every box with the rest. What
 * somebody keeps in one is set down on the grass again where it stood, and what was put in one on the House's own side of the yard is
 * brought out first: nobody can go back for it.
 */
public final class YardBoxes {
    static final String FULL_INSIDE = "The same one stands inside the House, and there is something in it.";
    static final String FULL_OUTSIDE = "The same one stands outside, and there is something in it.";
    private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS;

    private YardBoxes() {
    }

    // ------------------------------------------------------------------
    // While the House stands
    // ------------------------------------------------------------------

    /** Whether somebody keeps something in the box that stands here, or in the other half of it where two chests are one. */
    static boolean keepsSomething(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (holds(level, pos, state)) {
            return true;
        }
        if (!(state.getBlock() instanceof ChestBlock) || state.getValue(ChestBlock.TYPE) == ChestType.SINGLE) {
            return false;
        }
        BlockPos half = pos.relative(ChestBlock.getConnectedDirection(state));
        BlockState other = level.getBlockState(half);
        return other.is(state.getBlock()) && holds(level, half, other);
    }

    private static boolean holds(ServerLevel level, BlockPos pos, BlockState state) {
        BlockEntity box = state.hasBlockEntity() ? level.getBlockEntity(pos) : null;
        return box != null && HouseDimensionMirror.isInventoryBearing(level, box) && HouseReturn.holdsSomething(level, box);
    }

    /** Whether this is the empty other of a box in the yard that somebody keeps something in, on the far side of the mirror. */
    static boolean isOtherOfAFullOne(ServerLevel level, BlockPos origin, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!state.hasBlockEntity() || !isInTheYard(origin, pos)) {
            return false;
        }
        ServerLevel other = level.dimension().equals(Level.OVERWORLD)
                ? level.getServer().getLevel(HouseDimensions.INTERIOR)
                : level.getServer().overworld();
        return other != null && other.getBlockState(pos).is(state.getBlock()) && keepsSomething(other, pos);
    }

    /** Whether the target has a box in the yard that somebody keeps something in, where the source has something else by now. It is the box that is right. */
    static boolean standsFull(ServerLevel source, ServerLevel target, BlockPos origin, BlockPos pos) {
        return isInTheYard(origin, pos) && !source.getBlockState(pos).is(target.getBlockState(pos).getBlock()) && keepsSomething(target, pos);
    }

    private static boolean isInTheYard(BlockPos origin, BlockPos pos) {
        return HouseDimensionMirror.isSharedPosition(origin, pos) && !HouseDimensionMirror.isWithinWalls(origin, pos);
    }

    // ------------------------------------------------------------------
    // Once it has come down
    // ------------------------------------------------------------------

    private static int firstChunk(int origin, int min) {
        return origin + min - HouseDimensionMirror.VIEW_RADIUS >> 4;
    }

    private static int lastChunk(int origin, int max) {
        return origin + max + HouseDimensionMirror.VIEW_RADIUS >> 4;
    }

    private static int across(BlockPos origin) {
        return lastChunk(origin.getX(), HouseLayout.MAX_X) - firstChunk(origin.getX(), HouseLayout.MIN_X) + 1;
    }

    /** Over how many chunks the House's own yard reaches. */
    public static int chunks(BlockPos origin) {
        return across(origin) * (lastChunk(origin.getZ(), HouseLayout.MAX_Z) - firstChunk(origin.getZ(), HouseLayout.MIN_Z) + 1);
    }

    /**
     * Brings what is kept in the House's own yard out of one chunk of it: into the same box out there, or, on the lot that is to be
     * cleared, along with what is taken up from it.
     */
    public static void bringOut(ServerLevel inside, ServerLevel outside, BlockPos origin, int index, ListTag taken) {
        int x = firstChunk(origin.getX(), HouseLayout.MIN_X) + index % across(origin);
        int z = firstChunk(origin.getZ(), HouseLayout.MIN_Z) + index / across(origin);
        for (BlockEntity box : List.copyOf(inside.getChunk(x, z).getBlockEntities().values())) {
            BlockPos pos = box.getBlockPos();
            if (!isInTheYard(origin, pos) || !holds(inside, pos, inside.getBlockState(pos))) {
                continue;
            }
            if (HouseLayout.SITE.contains(pos.getX() - origin.getX(), pos.getY() - origin.getY(), pos.getZ() - origin.getZ())) {
                takeUp(inside, pos, taken);
            } else {
                ListTag one = new ListTag();
                takeUp(inside, pos, one);
                set(outside, pos, one.getCompound(0));
            }
        }
    }

    /** Takes a box up with what is in it, if there is anything in it. */
    public static void takeUp(ServerLevel level, BlockPos pos, ListTag taken) {
        BlockState state = level.getBlockState(pos);
        if (!holds(level, pos, state)) {
            return;
        }
        CompoundTag one = new CompoundTag();
        one.putLong("At", pos.asLong());
        one.put("State", NbtUtils.writeBlockState(state.trySetValue(BlockStateProperties.WATERLOGGED, false)));
        one.put("Box", level.getBlockEntity(pos).saveWithoutMetadata(level.registryAccess()));
        taken.add(one);
        // Without its block entity the block goes without spilling what has just been taken along.
        level.removeBlockEntity(pos);
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), FLAGS);
    }

    /** Sets everything that was taken up from the lot down on its grass. */
    public static void setDown(ServerLevel outside, BlockPos origin, ListTag taken) {
        for (Tag one : taken) {
            BlockPos was = BlockPos.of(((CompoundTag) one).getLong("At"));
            set(outside, new BlockPos(was.getX(), origin.getY() + 1, was.getZ()), (CompoundTag) one);
        }
        // Two chests that were one are one again; a half that has lost the other is a chest by itself.
        for (Tag one : taken) {
            BlockPos was = BlockPos.of(((CompoundTag) one).getLong("At"));
            for (BlockPos pos = new BlockPos(was.getX(), origin.getY() + 1, was.getZ()); outside.getBlockState(pos).hasBlockEntity(); pos = pos.above()) {
                BlockState state = outside.getBlockState(pos);
                if (state.getBlock() instanceof ChestBlock && state.getValue(ChestBlock.TYPE) != ChestType.SINGLE) {
                    Direction to = ChestBlock.getConnectedDirection(state);
                    BlockState half = outside.getBlockState(pos.relative(to));
                    if (!half.is(state.getBlock()) || half.getValue(ChestBlock.TYPE) != state.getValue(ChestBlock.TYPE).getOpposite()
                            || half.getValue(ChestBlock.FACING) != state.getValue(ChestBlock.FACING)) {
                        outside.setBlock(pos, state.setValue(ChestBlock.TYPE, ChestType.SINGLE), FLAGS);
                    }
                }
            }
        }
    }

    /** Fills the empty box that stands here, if it is the same one, or sets this one in the first free cell from here up. */
    private static void set(ServerLevel level, BlockPos at, CompoundTag one) {
        BlockState state = NbtUtils.readBlockState(level.holderLookup(Registries.BLOCK), one.getCompound("State"));
        BlockPos pos = at;
        if (!level.getBlockState(pos).is(state.getBlock()) || holds(level, pos, level.getBlockState(pos))) {
            while (!level.getBlockState(pos).canBeReplaced() && pos.getY() < level.getMaxBuildHeight() - 1) {
                pos = pos.above();
            }
            level.setBlock(pos, state, FLAGS);
        }
        BlockEntity box = level.getBlockEntity(pos);
        if (box != null) {
            box.loadWithComponents(one.getCompound("Box"), level.registryAccess());
            box.setChanged();
        }
    }
}

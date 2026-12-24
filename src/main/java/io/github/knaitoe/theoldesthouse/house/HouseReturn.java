package io.github.knaitoe.theoldesthouse.house;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * 0.4.830: the House comes back to the lot it stood on. After a reset (/ghosthouse reset) it has forgotten itself, but its halls and stories
 * are still carved round that ground ({@link HouseSavedData#lot}): put up on any other, as the search next door put it, it had doors into
 * stories with nobody in them. What is left of the old building is taken down and the House built as on its first day; unless somebody has
 * moved into it since, or built there. Then it stays away, and the opening's status says what is in its way.
 */
final class HouseReturn {
    /** A few blocks set about the old building go down with it; more of them than this are a building of somebody's own. */
    private static final int STRAY = 16;

    private HouseReturn() {
    }

    /** What keeps the House from coming back to {@code lot}, or null when nothing does. */
    @Nullable
    static String inTheWay(ServerLevel level, BlockPos lot) {
        for (ServerPlayer reader : level.getServer().getPlayerList().getPlayers()) {
            BlockPos bed = reader.getRespawnPosition();
            if (bed != null && reader.getRespawnDimension() == level.dimension() && onTheLot(lot, bed)) {
                return "somebody sleeps there now, at " + at(bed);
            }
        }
        if (HouseSpawnManager.nearDistrict(level, lot)) {
            return "a neighbor's district has come up to it";
        }
        // The inner manor was the Overworld's to the block while the House stood, and nobody has been in it since: what stands out here and
        // not in there was built after the reset. One that nobody ever went into may have been reset before it was copied.
        ServerLevel inside = level.getServer().getLevel(HouseDimensions.INTERIOR);
        boolean copied = inside != null && (standsAt(inside, lot) || !standsAt(level, lot));
        int built = 0;
        BlockPos first = null;
        for (BlockPos pos : cells(lot)) {
            BlockState state = level.getBlockState(pos);
            if (HouseSpawnManager.naturalOnTheLot(level, lot, pos, state)) {
                continue;
            }
            BlockEntity box = state.hasBlockEntity() ? level.getBlockEntity(pos) : null;
            if (box != null && holdsSomething(level, box)) {
                return "somebody keeps something there, in the " + BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath() + " at " + at(pos);
            }
            if (copied && !HouseImpossibleHallway.isInteriorOnlyPosition(lot, pos) && HouseSpawnManager.isNaturalGround(inside.getBlockState(pos))
                    && built++ == 0) {
                first = pos.immutable();
            }
        }
        return built > STRAY ? "somebody has built there since, " + built + " blocks of it, the first at " + at(first) : null;
    }

    /** Takes down what is left of the old building, so that the House is built on the ground it was built on the first time. */
    static void takeDown(ServerLevel level, BlockPos lot) {
        boolean emptied = !standsAt(level, lot);
        for (BlockPos pos : cells(lot)) {
            if (!HouseSpawnManager.naturalOnTheLot(level, lot, pos, level.getBlockState(pos))) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), HouseCanvas.BUILD_FLAGS);
            }
        }
        if (!emptied) {
            return;
        }
        // The end leaves the lot turfed over a block above the ground it was built on (FinaleController's demolition).
        for (int x = HouseLayout.SITE.x0(); x <= HouseLayout.SITE.x1(); x++) {
            for (int z = HouseLayout.SITE.z0(); z <= HouseLayout.SITE.z1(); z++) {
                BlockPos turf = lot.offset(x, 0, z);
                if (level.getBlockState(turf).is(Blocks.GRASS_BLOCK) && level.getBlockState(turf.below()).is(Blocks.DIRT)) {
                    level.setBlock(turf, Blocks.AIR.defaultBlockState(), HouseCanvas.BUILD_FLAGS);
                    level.setBlock(turf.below(), Blocks.GRASS_BLOCK.defaultBlockState(), HouseCanvas.BUILD_FLAGS);
                }
            }
        }
    }

    static String at(BlockPos pos) {
        return pos.getX() + ", " + pos.getY() + ", " + pos.getZ();
    }

    private static Iterable<BlockPos> cells(BlockPos lot) {
        HouseLayout.Box site = HouseLayout.SITE;
        return BlockPos.betweenClosed(lot.offset(site.x0(), site.y0(), site.z0()), lot.offset(site.x1(), site.y1(), site.z1()));
    }

    private static boolean onTheLot(BlockPos lot, BlockPos pos) {
        return HouseLayout.SITE.contains(pos.getX() - lot.getX(), pos.getY() - lot.getY(), pos.getZ() - lot.getZ());
    }

    /** Whether the old building still stands: its front door is in its place. */
    private static boolean standsAt(ServerLevel level, BlockPos lot) {
        HouseLayout.ExteriorDoor door = HouseLayout.FRONT_DOOR;
        return level.getBlockState(lot.offset(door.x(), door.y(), door.z())).getBlock() instanceof DoorBlock;
    }

    private static boolean holdsSomething(ServerLevel level, BlockEntity box) {
        if (box instanceof Container container) {
            return !container.isEmpty();
        }
        if (box instanceof LecternBlockEntity lectern) {
            return lectern.hasBook();
        }
        if (box instanceof HouseDimensionMirror.Keeps keeps) {
            return box.saveWithoutMetadata(level.registryAccess()).contains(keeps.kept());
        }
        IItemHandler items = level.getCapability(Capabilities.ItemHandler.BLOCK, box.getBlockPos(), null);
        for (int slot = 0; items != null && slot < items.getSlots(); slot++) {
            if (!items.getStackInSlot(slot).isEmpty()) {
                return true;
            }
        }
        return false;
    }
}

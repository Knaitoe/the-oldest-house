package io.github.knaitoe.theoldesthouse.house;

import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.WovenRugBlock;
import java.util.List;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Authored rugs and the alternate palettes the House gives them overnight.
 * Each rug keeps its weave and pattern when its color changes. The runners
 * of its halls and the rugs on its landing, in its loft and in its gallery
 * keep their colors (0.4.850).
 */
public final class HouseRugs {
    /** The rugs a House is set down with. One set down with older ones is given these once, when its world is next opened. */
    static final int LAYOUT = 1;
    private static final int LAY_FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

    /**
     * @param authoredFloor the floor that carries the rug on under what stands on it, or null where nothing does
     * @param shiftedFloor  the same in the rug's other colors
     */
    public record Rug(String room, int x0, int y, int z0, int x1, int z1,
                      Supplier<? extends Block> authored, Supplier<? extends Block> shifted,
                      @Nullable RugFloorBlock.Tone authoredFloor, @Nullable RugFloorBlock.Tone shiftedFloor) {
        public boolean contains(int x, int y, int z) {
            return y == this.y && x >= x0 && x <= x1 && z >= z0 && z <= z1;
        }
        public Block authoredBlock() { return authored.get(); }
        public Block shiftedBlock() { return shifted.get(); }

        /** How a piece of this rug lies at a place: a bordered rug has its border on the outside. */
        public BlockState laid(Block block, int x, int z) {
            BlockState piece = block.defaultBlockState();
            return piece.hasProperty(RugFloorBlock.RIM)
                    ? piece.setValue(RugFloorBlock.RIM, RugFloorBlock.Rim.at(x, z, x0, z0, x1, z1)) : piece;
        }

        /** The floor at a place where something stands on this rug, or null if the room's own boards stay there. */
        @Nullable
        public BlockState under(boolean changed, int x, int z) {
            RugFloorBlock.Tone tone = changed ? shiftedFloor : authoredFloor;
            return tone == null ? null : HouseBlocks.RUG_FLOOR.get().defaultBlockState()
                    .setValue(RugFloorBlock.TONE, tone)
                    .setValue(RugFloorBlock.RIM, RugFloorBlock.Rim.at(x, z, x0, z0, x1, z1));
        }
    }

    public static final Rug GREAT_ROOM = new Rug("great_room", 4, 1, 6, 6, 9,
            HouseBlocks.GREAT_ROOM_RUG_AUTHORED, HouseBlocks.GREAT_ROOM_RUG_SHIFTED, null, null);
    public static final Rug STUDY = new Rug("study", 5, 1, 21, 8, 23,
            HouseBlocks.STUDY_RUG_AUTHORED, HouseBlocks.STUDY_RUG_SHIFTED, RugFloorBlock.Tone.STUDY_AUTHORED, RugFloorBlock.Tone.STUDY_SHIFTED);
    public static final Rug PRINCIPAL_BEDROOM = new Rug("principal_bedroom", 4, 7, 3, 9, 5,
            HouseBlocks.PRINCIPAL_RUG_AUTHORED, HouseBlocks.PRINCIPAL_RUG_SHIFTED, null, null);
    public static final Rug LITERARY_BEDROOM = new Rug("literary_bedroom", 4, 7, 11, 9, 12,
            HouseBlocks.LITERARY_RUG_AUTHORED, HouseBlocks.LITERARY_RUG_SHIFTED, null, null);

    public static final List<Rug> SHIFTING = List.of(GREAT_ROOM, STUDY, PRINCIPAL_BEDROOM, LITERARY_BEDROOM);

    /**
     * Whether what stands on the study's rug is the House's own: the armchair by the fire, which the first Houses have as stairs of dark
     * oak, or the barrel beside it.
     */
    private static boolean ownOnTheStudyRug(int x, int z, BlockState state) {
        boolean armchair = state.is(Blocks.DARK_OAK_STAIRS) || state.is(HouseBlocks.HOUSEHOLD_FURNITURE.get())
                && state.getValue(HouseholdFurnitureBlock.KIND) == HouseholdFurnitureBlock.Kind.GREEN_ARMCHAIR;
        return z == 22 && (x == 6 && armchair || x == 8 && state.is(Blocks.BARREL));
    }

    /**
     * A runner, or a rug that keeps its colors.
     *
     * @param before what lay there until 0.4.850: the game's wool
     * @param goesOn whether it runs on past its south end, so that it has no border there
     */
    public record Runner(String room, WovenRugBlock.Weave weave, Block before, int x0, int y, int z0, int x1, int z1, boolean goesOn) {
        public BlockState laid(int x, int z) {
            BlockState piece = WovenRugBlock.piece(weave, x, z, x0, z0, x1, z1);
            return goesOn ? piece.setValue(WovenRugBlock.SOUTH, false) : piece;
        }
    }

    /** The lower hall's runs into the wall at its end, and on along the hallway behind it ({@link #goingOn}). */
    public static final Runner HALL = new Runner("hall", WovenRugBlock.Weave.MANOR_HALL, Blocks.RED_CARPET,
            HouseLayout.AXIS_X, 1, HouseLayout.FRONT_DOOR_Z + 1, HouseLayout.AXIS_X, HouseLayout.THRESHOLD_Z - 1, true);
    public static final Runner LANDING = new Runner("stair_tower", WovenRugBlock.Weave.MANOR_LANDING, Blocks.GREEN_CARPET,
            18, 4, 18, 23, 18, false);
    public static final Runner UPPER_HALL = new Runner("upper_hall", WovenRugBlock.Weave.MANOR_HALL, Blocks.RED_CARPET,
            HouseLayout.AXIS_X, 7, 2, HouseLayout.AXIS_X, 25, false);
    public static final Runner LOFT = new Runner("maker_loft", WovenRugBlock.Weave.MANOR_LOFT, Blocks.GREEN_CARPET,
            21, 7, 5, 23, 7, false);
    public static final Runner GALLERY = new Runner("long_gallery", WovenRugBlock.Weave.MANOR_GALLERY, Blocks.GRAY_CARPET,
            3, 7, 20, 11, 21, false);

    public static final List<Runner> RUNNERS = List.of(HALL, LANDING, UPPER_HALL, LOFT, GALLERY);

    private HouseRugs() {}

    /** The lower hall's runner anywhere past the end of the hall: bound along its sides, with no end to it. */
    public static BlockState goingOn() {
        return WovenRugBlock.mat(HALL.weave()).setValue(WovenRugBlock.NORTH, false).setValue(WovenRugBlock.SOUTH, false);
    }

    public static int shift(ServerLevel level, BlockPos origin) {
        int changed = 0;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (Rug rug : SHIFTING) {
            for (int x = rug.x0(); x <= rug.x1(); x++) {
                for (int z = rug.z0(); z <= rug.z1(); z++) {
                    pos.set(origin.getX() + x, origin.getY() + rug.y(), origin.getZ() + z);
                    if (level.getBlockState(pos).is(rug.authoredBlock())) {
                        level.setBlock(pos, rug.laid(rug.shiftedBlock(), x, z), Block.UPDATE_CLIENTS);
                        changed++;
                    }
                    pos.setY(pos.getY() - 1);
                    if (rug.authoredFloor() != null && level.getBlockState(pos) == rug.under(false, x, z)) {
                        level.setBlock(pos, rug.under(true, x, z), LAY_FLAGS);
                    }
                }
            }
        }
        return changed;
    }

    /**
     * When a world opens: a House set down before 0.4.850 gets its woven rugs, once, in the House dimension and in the Overworld
     * alike. The Overworld has a yard where the hallway runs on.
     */
    public static void renewOnce(HouseSavedData data, @Nullable ServerLevel interior, ServerLevel overworld) {
        BlockPos origin = data.houseOrigin();
        if (origin == null || data.rugLayout() >= LAYOUT) {
            return;
        }
        int changed = renew(overworld, origin, HouseLayout.THRESHOLD_Z);
        if (interior != null && data.isInteriorInitialized()) {
            changed += renew(interior, origin, data.isImpossibleDoorRevealed() ? HouseImpossibleHallway.END_Z_OFFSET - 1 : HouseLayout.THRESHOLD_Z);
        }
        data.setRugLayout(LAYOUT);
        TheOldestHouse.LOGGER.info("The house has its woven rugs now ({} blocks).", changed);
    }

    /**
     * Lays the rugs of today where the House's older ones lie, whatever colors those have by now. What a player has laid or set down
     * there since stays, on the floor they set it on, and so does a gap where something was taken up.
     *
     * @param southmost how far south, relative to the origin, the lower hall's runner is the House's own
     * @return how many blocks changed
     */
    static int renew(ServerLevel level, BlockPos origin, int southmost) {
        int changed = 0;
        for (Runner runner : RUNNERS) {
            for (int x = runner.x0(); x <= runner.x1(); x++) {
                for (int z = runner.z0(); z <= runner.z1(); z++) {
                    BlockPos pos = origin.offset(x, runner.y(), z);
                    if (level.getBlockState(pos).is(runner.before())) {
                        changed += lay(level, pos, runner.laid(x, z));
                    }
                }
            }
        }
        for (int z = HALL.z1() + 1; z <= southmost; z++) {
            BlockPos pos = origin.offset(HALL.x0(), HALL.y(), z);
            if (level.getBlockState(pos).is(HALL.before())) {
                changed += lay(level, pos, goingOn());
            }
        }
        boolean studyShifted = false;
        for (Rug rug : SHIFTING) {
            for (int x = rug.x0(); x <= rug.x1(); x++) {
                for (int z = rug.z0(); z <= rug.z1(); z++) {
                    BlockPos pos = origin.offset(x, rug.y(), z);
                    BlockState state = level.getBlockState(pos);
                    studyShifted |= rug == STUDY && state.is(rug.shiftedBlock());
                    if (state.is(rug.authoredBlock()) || state.is(rug.shiftedBlock())) {
                        changed += lay(level, pos, rug.laid(state.getBlock(), x, z));
                    }
                }
            }
        }
        for (int x = STUDY.x0(); x <= STUDY.x1(); x++) {
            for (int z = STUDY.z0(); z <= STUDY.z1(); z++) {
                BlockPos pos = origin.offset(x, STUDY.y(), z);
                if (ownOnTheStudyRug(x, z, level.getBlockState(pos)) && level.getBlockState(pos.below()).is(Blocks.OAK_PLANKS)) {
                    changed += lay(level, pos.below(), STUDY.under(studyShifted, x, z));
                }
            }
        }
        return changed;
    }

    private static int lay(ServerLevel level, BlockPos pos, BlockState state) {
        if (level.getBlockState(pos) == state) {
            return 0;
        }
        level.setBlock(pos, state, LAY_FLAGS);
        return 1;
    }
}

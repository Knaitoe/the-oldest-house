package io.github.knaitoe.theoldesthouse.gametest;

import io.github.knaitoe.theoldesthouse.house.HouseDimensionMirror;
import io.github.knaitoe.theoldesthouse.house.HouseLayout;
import io.github.knaitoe.theoldesthouse.house.HouseLayout.Room;
import io.github.knaitoe.theoldesthouse.house.HouseLayout.Window;
import io.github.knaitoe.theoldesthouse.house.HouseRugs;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.decoration.Painting;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.WoolCarpetBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Architectural invariants of a generated House, checked against the real
 * blocks. Each check returns human-readable failures (empty when it passes).
 */
final class HouseStructureChecks {
    private final ServerLevel level;
    private final BlockPos origin;
    /** Every standing point found by the last walk (relative x, feet y, z). */
    private final List<double[]> points = new ArrayList<>();

    HouseStructureChecks(ServerLevel level, BlockPos origin) {
        this.level = level;
        this.origin = origin;
    }

    List<String> runAll() {
        List<String> failures = new ArrayList<>();
        failures.addAll(sightlineIsClear());
        failures.addAll(thresholdIsOrdinaryWall());
        failures.addAll(noRoofInsideRooms());
        failures.addAll(roofsAreContinuous());
        failures.addAll(roomsAreEnclosed());
        failures.addAll(windowsAreGlazed());
        failures.addAll(doorsAreComplete());
        failures.addAll(everyRoomIsLit());
        failures.addAll(roomsAreReachable());
        failures.addAll(interiorCountsAsInside());
        failures.addAll(hallKeepsItsFurniture());
        failures.addAll(boxesStandWithinTheWalls());
        failures.addAll(roofsAreLined());
        failures.addAll(roofsAreWhole());
        failures.addAll(openingsAreFree());
        failures.addAll(rugsAreWoven());
        failures.addAll(windowsLookOut());
        failures.addAll(firesBurnBeforeBrick());
        failures.addAll(lampsStandByThemselves());
        failures.addAll(timbersMeet());
        failures.addAll(noWoodBetweenTheTiles());
        failures.addAll(picturesHangOnOneWall());
        failures.addAll(cellarStairIsRailed());
        return failures;
    }

    /**
     * 0.4.704: the chest of drawers and the hall stand are still in the hall once the whole house is built, facing into it. The
     * builder clears the cells in front of every doorway last, so a piece set in front of one is gone from every new house. 0.4.778:
     * and the mailbox on the porch, facing the street. 0.4.794 (owner): and no pay phone on the hall's wall.
     */
    private List<String> hallKeepsItsFurniture() {
        List<String> failures = new ArrayList<>();
        var pieces = new Object[][]{{io.github.knaitoe.theoldesthouse.house.HouseKeeping.DRAWERS, io.github.knaitoe.theoldesthouse.house.HouseholdFurnitureBlock.Kind.CHEST_OF_DRAWERS, net.minecraft.core.Direction.EAST},
            {io.github.knaitoe.theoldesthouse.house.HouseKeeping.STAND, io.github.knaitoe.theoldesthouse.house.HouseholdFurnitureBlock.Kind.HALL_STAND, net.minecraft.core.Direction.EAST},
            {io.github.knaitoe.theoldesthouse.labyrinth.LowryKeepsakes.MAILBOX, io.github.knaitoe.theoldesthouse.house.HouseholdFurnitureBlock.Kind.MAILBOX, io.github.knaitoe.theoldesthouse.labyrinth.LowryKeepsakes.MAILBOX_FACING}};
        var phone = io.github.knaitoe.theoldesthouse.labyrinth.LowryKeepsakes.PHONE;
        BlockState wall = get(phone.getX(), phone.getY(), phone.getZ());
        if (wall.is(io.github.knaitoe.theoldesthouse.house.HouseBlocks.HOUSEHOLD_FURNITURE.get())
                && wall.getValue(io.github.knaitoe.theoldesthouse.house.HouseholdFurnitureBlock.KIND) == io.github.knaitoe.theoldesthouse.house.HouseholdFurnitureBlock.Kind.PAY_PHONE) {
            failures.add("a pay phone on the hall's wall at " + rel(phone.getX(), phone.getY(), phone.getZ()));
        }
        for (Object[] piece : pieces) {
            BlockPos at = (BlockPos) piece[0];
            BlockState state = get(at.getX(), at.getY(), at.getZ());
            if (!state.is(io.github.knaitoe.theoldesthouse.house.HouseBlocks.HOUSEHOLD_FURNITURE.get())
                    || state.getValue(io.github.knaitoe.theoldesthouse.house.HouseholdFurnitureBlock.KIND) != piece[1]
                    || state.getValue(io.github.knaitoe.theoldesthouse.house.HouseholdFurnitureBlock.FACING) != piece[2]) {
                failures.add("the hall's " + piece[1] + " is missing or turned at " + rel(at.getX(), at.getY(), at.getZ()) + ": " + state);
            }
        }
        return failures;
    }

    /** 0.4.826: a box in the yard is taken for a reader's and opens to a hand from outside (HouseDimensionMirror.isWithinWalls), so none of the manor's own stands there. */
    private List<String> boxesStandWithinTheWalls() {
        List<String> failures = new ArrayList<>();
        HouseLayout.Box lot = HouseLayout.SITE;
        for (int x = lot.x0(); x <= lot.x1(); x++) {
            for (int y = lot.y0(); y <= lot.y1(); y++) {
                for (int z = lot.z0(); z <= lot.z1(); z++) {
                    BlockPos pos = origin.offset(x, y, z);
                    var box = level.getBlockEntity(pos);
                    if (box != null && HouseDimensionMirror.isInventoryBearing(level, box) && !HouseDimensionMirror.isWithinWalls(origin, pos)) {
                        failures.add("a box of the manor's own stands outside its walls at " + rel(x, y, z) + ": " + level.getBlockState(pos));
                    }
                }
            }
        }
        return failures;
    }

    /**
     * 0.4.850: the tiles of a roof are for outside. Nobody in a room, or in an opening between two, sees any over them: the slopes are
     * boarded, and a ceiling closes whatever a roof runs over.
     */
    private List<String> roofsAreLined() {
        List<String> failures = new ArrayList<>();
        HouseLayout.Box lot = HouseLayout.SITE;
        for (int x = lot.x0(); x <= lot.x1(); x++) {
            for (int y = lot.y0(); y <= lot.y1(); y++) {
                for (int z = lot.z0(); z <= lot.z1(); z++) {
                    if (!HouseLayout.isRoomOrOpening(x, y, z)) {
                        continue;
                    }
                    for (Direction side : Direction.values()) {
                        if (isTile(get(x + side.getStepX(), y + side.getStepY(), z + side.getStepZ())) && !closes(x, y, z, side)) {
                            failures.add("the roof's tiles show " + side.getName() + " of " + rel(x, y, z) + ", where " + get(x, y, z) + " stands");
                        }
                    }
                }
            }
        }
        return limit(failures);
    }

    private static boolean isTile(BlockState state) {
        return state.is(Blocks.DEEPSLATE_TILES) || state.is(Blocks.DEEPSLATE_TILE_STAIRS) || state.is(Blocks.DEEPSLATE_TILE_SLAB);
    }

    /** 0.4.850: whatever a roof covers lies under its tiles. Only the chimneys and the tower's rod come through them, and no wall ends in a slope. */
    private List<String> roofsAreWhole() {
        List<String> failures = new ArrayList<>();
        HouseLayout.Box lot = HouseLayout.SITE;
        for (int x = lot.x0(); x <= lot.x1(); x++) {
            for (int z = lot.z0(); z <= lot.z1(); z++) {
                if (!isRoofed(x, z)) {
                    continue;
                }
                int y = lot.y1();
                while (y > lot.y0() && get(x, y, z).isAir()) {
                    y--;
                }
                BlockState top = get(x, y, z);
                if (!isTile(top) && !top.is(Blocks.BRICKS) && !top.is(Blocks.FLOWER_POT) && !top.is(Blocks.LIGHTNING_ROD)) {
                    failures.add("the roof lies open at " + rel(x, y, z) + ", where " + top + " comes through the tiles");
                }
            }
        }
        return limit(failures);
    }

    private static boolean isRoofed(int x, int z) {
        for (HouseLayout.Roof roof : HouseLayout.ROOFS) {
            if (roof.covers(x, z)) {
                return true;
            }
        }
        return false;
    }

    /** Whether what stands in a cell covers the whole of one of its sides, so that nobody sees through to the next. A spruce trapdoor has no holes in it. */
    private boolean closes(int x, int y, int z, Direction side) {
        BlockPos pos = origin.offset(x, y, z);
        BlockState state = level.getBlockState(pos);
        return (state.canOcclude() || state.is(Blocks.SPRUCE_TRAPDOOR)) && state.isFaceSturdy(level, pos, side);
    }

    /** 0.4.850: nothing stands in the wide openings between two rooms, and no roof or gable board comes through one. */
    private List<String> openingsAreFree() {
        List<String> failures = new ArrayList<>();
        for (HouseLayout.Box opening : HouseLayout.OPENINGS) {
            for (int x = opening.x0(); x <= opening.x1(); x++) {
                for (int y = opening.y0(); y <= opening.y1(); y++) {
                    for (int z = opening.z0(); z <= opening.z1(); z++) {
                        if (!get(x, y, z).isAir()) {
                            failures.add("in the opening at " + rel(x, y, z) + " stands " + get(x, y, z));
                        }
                    }
                }
            }
        }
        return failures;
    }

    /** 0.4.850: every rug and runner of the manor is woven, whole and bordered where it ends. None is a strip of the game's wool. */
    private List<String> rugsAreWoven() {
        List<String> failures = new ArrayList<>();
        HouseLayout.Box lot = HouseLayout.SITE;
        for (int x = lot.x0(); x <= lot.x1(); x++) {
            for (int y = lot.y0(); y <= lot.y1(); y++) {
                for (int z = lot.z0(); z <= lot.z1(); z++) {
                    if (get(x, y, z).getBlock() instanceof WoolCarpetBlock) {
                        failures.add("plain wool at " + rel(x, y, z) + ": " + get(x, y, z));
                    }
                }
            }
        }
        for (HouseRugs.Runner runner : HouseRugs.RUNNERS) {
            for (int x = runner.x0(); x <= runner.x1(); x++) {
                for (int z = runner.z0(); z <= runner.z1(); z++) {
                    if (get(x, runner.y(), z) != runner.laid(x, z)) {
                        failures.add("the " + runner.room() + "'s rug at " + rel(x, runner.y(), z) + " is " + get(x, runner.y(), z));
                    }
                }
            }
        }
        return limit(failures);
    }

    /** 0.4.850: no roof runs past the panes of a window. */
    private List<String> windowsLookOut() {
        List<String> failures = new ArrayList<>();
        for (Window window : HouseLayout.WINDOWS) {
            Direction outward = Direction.valueOf(window.face().name());
            for (int a = window.a0(); a <= window.a1(); a++) {
                for (int y = window.y0(); y <= window.y1(); y++) {
                    BlockState beyond = get(window.x(a) + outward.getStepX(), y, window.z(a) + outward.getStepZ());
                    if (isTile(beyond)) {
                        failures.add("a roof runs past the window at " + rel(window.x(a), y, window.z(a)) + ": " + beyond);
                    }
                }
            }
        }
        return failures;
    }

    /** 0.4.850: whatever stands around a fire is brick. None burns against the plaster of a wall. */
    private List<String> firesBurnBeforeBrick() {
        List<String> failures = new ArrayList<>();
        int fires = 0;
        HouseLayout.Box lot = HouseLayout.SITE;
        for (int x = lot.x0(); x <= lot.x1(); x++) {
            for (int y = lot.y0(); y <= lot.y1(); y++) {
                for (int z = lot.z0(); z <= lot.z1(); z++) {
                    if (!get(x, y, z).is(Blocks.CAMPFIRE)) {
                        continue;
                    }
                    fires++;
                    for (Direction side : Direction.Plane.HORIZONTAL) {
                        for (int up = 0; up <= 1; up++) {
                            BlockState around = get(x + side.getStepX(), y + up, z + side.getStepZ());
                            if (!around.isAir() && !around.is(Blocks.CAMPFIRE) && !around.is(Blocks.BRICKS)) {
                                failures.add("the fire at " + rel(x, y, z) + " burns against " + around);
                            }
                        }
                    }
                }
            }
        }
        if (fires != 6) {
            failures.add("the manor has " + fires + " fires laid and not six");
        }
        return failures;
    }

    /** 0.4.850: a post that carries a lantern reaches for no wall and no cupboard beside it. */
    private List<String> lampsStandByThemselves() {
        List<String> failures = new ArrayList<>();
        HouseLayout.Box lot = HouseLayout.SITE;
        for (int x = lot.x0(); x <= lot.x1(); x++) {
            for (int y = lot.y0(); y <= lot.y1(); y++) {
                for (int z = lot.z0(); z <= lot.z1(); z++) {
                    BlockState post = get(x, y, z);
                    if (get(x, y + 1, z).is(Blocks.LANTERN) && post.getBlock() instanceof FenceBlock && post != post.getBlock().defaultBlockState()) {
                        failures.add("the lamp at " + rel(x, y, z) + " stands on a fence that holds on to what is beside it: " + post);
                    }
                }
            }
        }
        return failures;
    }

    /**
     * 0.4.850: the timbers a room sees are whole. No post begins or ends on bare plaster where no rail meets it, no beam shows
     * its sawn end out of brickwork, and no bedpost stops short of what it carries.
     */
    private List<String> timbersMeet() {
        List<String> failures = new ArrayList<>();
        HouseLayout.Box lot = HouseLayout.SITE;
        for (int x = lot.x0(); x <= lot.x1(); x++) {
            for (int y = lot.y0(); y <= lot.y1(); y++) {
                for (int z = lot.z0(); z <= lot.z1(); z++) {
                    BlockState timber = get(x, y, z);
                    if (timber.getBlock() instanceof FenceBlock && get(x, y + 1, z).getBlock() instanceof SlabBlock
                            && get(x, y + 1, z).getValue(SlabBlock.TYPE) == SlabType.TOP) {
                        failures.add("the post at " + rel(x, y, z) + " stops half a block under " + get(x, y + 1, z));
                    }
                    if (!timber.is(BlockTags.LOGS) || !timber.hasProperty(RotatedPillarBlock.AXIS)) {
                        continue;
                    }
                    Direction.Axis axis = timber.getValue(RotatedPillarBlock.AXIS);
                    for (Direction.AxisDirection way : Direction.AxisDirection.values()) {
                        Direction end = Direction.fromAxisAndDirection(axis, way);
                        int ex = x + end.getStepX(), ey = y + end.getStepY(), ez = z + end.getStepZ();
                        if (axis == Direction.Axis.Y) {
                            if (get(ex, ey, ez).is(Blocks.WHITE_TERRACOTTA) && isSeen(x, y, z) && !meetsARail(x, y, z)) {
                                failures.add("the post at " + rel(x, y, z) + (end == Direction.UP ? " ends" : " stands") + " on bare plaster");
                            }
                        } else if (HouseLayout.isRoomInterior(ex, ey, ez) && collisionHeight(ex, ey, ez) < 1.0D
                                && get(x, y + 1, z).is(Blocks.BRICKS) && get(x, y - 1, z).is(Blocks.BRICKS)) {
                            failures.add("the beam at " + rel(x, y, z) + " shows its sawn end in the brick");
                        }
                    }
                }
            }
        }
        return limit(failures);
    }

    private boolean isSeen(int x, int y, int z) {
        for (Direction side : Direction.Plane.HORIZONTAL) {
            int sx = x + side.getStepX(), sz = z + side.getStepZ();
            if (HouseLayout.isRoomInterior(sx, y, sz) && collisionHeight(sx, y, sz) < 1.0D) {
                return true;
            }
        }
        return false;
    }

    private boolean meetsARail(int x, int y, int z) {
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockState rail = get(x + side.getStepX(), y, z + side.getStepZ());
            if (rail.is(BlockTags.LOGS) && rail.hasProperty(RotatedPillarBlock.AXIS) && rail.getValue(RotatedPillarBlock.AXIS) == side.getAxis()) {
                return true;
            }
        }
        return false;
    }

    /** 0.4.850: beside a thin course of tiles there is more tile. No beam, wall or lining looks out over it from under the next course. */
    private List<String> noWoodBetweenTheTiles() {
        List<String> failures = new ArrayList<>();
        HouseLayout.Box lot = HouseLayout.SITE;
        for (int x = lot.x0(); x <= lot.x1(); x++) {
            for (int y = HouseLayout.UPPER_FLOOR_Y; y < lot.y1(); y++) {
                for (int z = lot.z0(); z <= lot.z1(); z++) {
                    BlockState thin = get(x, y, z);
                    if (!thin.is(Blocks.DEEPSLATE_TILE_SLAB) || thin.getValue(SlabBlock.TYPE) != SlabType.BOTTOM) {
                        continue;
                    }
                    for (Direction side : Direction.Plane.HORIZONTAL) {
                        int sx = x + side.getStepX(), sz = z + side.getStepZ();
                        BlockState beside = get(sx, y, sz);
                        if ((beside.is(BlockTags.LOGS) || beside.is(Blocks.WHITE_TERRACOTTA) || beside.is(Blocks.SPRUCE_STAIRS)) && isTile(get(sx, y + 1, sz))) {
                            failures.add("the roof shows " + beside + " at " + rel(sx, y, sz) + " between two courses of tile");
                        }
                    }
                }
            }
        }
        return limit(failures);
    }

    /** 0.4.850: a picture hangs on plaster or on timber, not half on each, and not against the leaf of a door. */
    private List<String> picturesHangOnOneWall() {
        List<String> failures = new ArrayList<>();
        HouseLayout.Box lot = HouseLayout.SITE;
        List<Painting> pictures = level.getEntitiesOfClass(Painting.class, AABB.encapsulatingFullBlocks(origin.offset(lot.x0(), lot.y0(), lot.z0()), origin.offset(lot.x1(), lot.y1(), lot.z1())));
        if (pictures.size() < 16) {
            failures.add("only " + pictures.size() + " pictures hang in the manor");
        }
        for (Painting picture : pictures) {
            Direction toWall = picture.getDirection().getOpposite();
            AABB plate = picture.getBoundingBox().deflate(0.02D);
            Set<Boolean> timber = new HashSet<>();
            boolean door = false;
            for (BlockPos cell : BlockPos.betweenClosed(BlockPos.containing(plate.minX, plate.minY, plate.minZ), BlockPos.containing(plate.maxX, plate.maxY, plate.maxZ))) {
                BlockPos wall = cell.relative(toWall);
                timber.add(level.getBlockState(wall).is(BlockTags.LOGS));
                door |= level.getBlockState(wall.relative(toWall.getClockWise())).getBlock() instanceof DoorBlock
                        || level.getBlockState(wall.relative(toWall.getCounterClockWise())).getBlock() instanceof DoorBlock;
            }
            BlockPos at = picture.getPos().subtract(origin);
            if (timber.size() > 1) {
                failures.add("the picture at " + at.toShortString() + " hangs half across a post");
            }
            if (door) {
                failures.add("the picture at " + at.toShortString() + " hangs against the leaf of a door");
            }
        }
        return failures;
    }

    /** 0.4.850: the stair down to the cellar is open at its top and nowhere else. */
    private List<String> cellarStairIsRailed() {
        List<String> failures = new ArrayList<>();
        for (int x = 21; x <= 25; x++) {
            int z = 24;
            if (collisionHeight(x, 0, z) > 0.0D) {
                continue;
            }
            for (Direction side : new Direction[]{Direction.NORTH, Direction.EAST}) {
                int sx = x + side.getStepX(), sz = z + side.getStepZ();
                if (collisionHeight(sx, 0, sz) >= 1.0D && collisionHeight(sx, 1, sz) < 1.0D) {
                    failures.add("one can step off " + rel(sx, 1, sz) + " into the stair to the cellar");
                }
            }
        }
        return failures;
    }

    List<String> runAfterReveal() {
        List<String> failures = new ArrayList<>(sightlineIsClear());
        BlockState lower = get(HouseLayout.AXIS_X, 1, HouseLayout.THRESHOLD_Z);
        BlockState upper = get(HouseLayout.AXIS_X, 2, HouseLayout.THRESHOLD_Z);
        if (!(lower.getBlock() instanceof DoorBlock) || !(upper.getBlock() instanceof DoorBlock)) {
            failures.add("revealed threshold has no door: " + lower + " / " + upper);
        }
        // The Overworld keeps these cells, so the door must never show from the garden.
        int behind = HouseLayout.THRESHOLD_Z + 1;
        for (int x = HouseLayout.HALL_MIN_X; x <= HouseLayout.HALL_MAX_X; x++) {
            for (int y = 1; y <= 2; y++) {
                if (collisionHeight(x, y, behind) < 1.0D) {
                    failures.add("threshold door is visible from outside at " + rel(x, y, behind) + ": " + get(x, y, behind));
                }
            }
        }
        return failures;
    }

    // ------------------------------------------------------------------

    /** Nothing with real collision on the hall axis between the doors, at eye level or below. */
    List<String> sightlineIsClear() {
        List<String> failures = new ArrayList<>();
        for (int z = HouseLayout.FRONT_DOOR_Z + 1; z < HouseLayout.THRESHOLD_Z; z++) {
            for (int y = 1; y <= 3; y++) {
                if (collisionHeight(HouseLayout.AXIS_X, y, z) > 0.1D) {
                    failures.add("sightline blocked at " + rel(HouseLayout.AXIS_X, y, z) + " by " + get(HouseLayout.AXIS_X, y, z));
                }
            }
        }
        return failures;
    }

    List<String> thresholdIsOrdinaryWall() {
        List<String> failures = new ArrayList<>();
        for (int x = HouseLayout.HALL_MIN_X; x <= HouseLayout.HALL_MAX_X; x++) {
            for (int y = 1; y <= 5; y++) {
                if (!get(x, y, HouseLayout.THRESHOLD_Z).is(Blocks.WHITE_TERRACOTTA)) {
                    failures.add("threshold wall is not plain plaster at " + rel(x, y, HouseLayout.THRESHOLD_Z)
                            + ": " + get(x, y, HouseLayout.THRESHOLD_Z));
                }
            }
        }
        return failures;
    }

    List<String> noRoofInsideRooms() {
        List<String> failures = new ArrayList<>();
        for (Room room : HouseLayout.ROOMS) {
            HouseLayout.Box box = room.box();
            for (int x = box.x0(); x <= box.x1(); x++) {
                for (int y = box.y0(); y <= box.y1(); y++) {
                    for (int z = box.z0(); z <= box.z1(); z++) {
                        if (!room.contains(x, y, z)) {
                            continue;
                        }
                        BlockState state = get(x, y, z);
                        if (state.is(Blocks.DEEPSLATE_TILES)
                                || state.is(Blocks.DEEPSLATE_TILE_STAIRS)
                                || state.is(Blocks.DEEPSLATE_TILE_SLAB)) {
                            failures.add("roof block inside " + room.name() + " at " + rel(x, y, z));
                        }
                    }
                }
            }
        }
        return limit(failures);
    }

    /**
     * Every column under a roof must be capped at (or above) the highest roof
     * surface planned for it; anything lower is a visible hole in the roof.
     */
    List<String> roofsAreContinuous() {
        List<String> failures = new ArrayList<>();
        for (int x = HouseLayout.MIN_X; x <= HouseLayout.MAX_X; x++) {
            for (int z = HouseLayout.CLEAR_MIN_Z; z <= HouseLayout.MAX_Z; z++) {
                int highest = Integer.MIN_VALUE;
                for (HouseLayout.Roof roof : HouseLayout.ROOFS) {
                    if (roof.covers(x, z)) {
                        highest = Math.max(highest, roof.height(x, z));
                    }
                }
                if (highest == Integer.MIN_VALUE) {
                    continue;
                }

                int top = HouseLayout.MAX_Y;
                while (top > HouseLayout.MIN_Y && get(x, top, z).isAir()) {
                    top--;
                }
                if (top < highest) {
                    failures.add("roof hole at " + rel(x, highest, z) + " (column tops out at y=" + top + ")");
                }
            }
        }
        return limit(failures);
    }

    /**
     * Flood-fills air from every room. Reaching the edge of the envelope
     * means a hole to the outside (a gap in a roof, wall or floor).
     */
    List<String> roomsAreEnclosed() {
        List<String> failures = new ArrayList<>();
        Set<Long> visited = new HashSet<>();

        for (Room room : HouseLayout.ROOMS) {
            BlockPos seed = firstAir(room);
            if (seed == null) {
                failures.add("room " + room.name() + " has no air");
                continue;
            }
            if (visited.contains(seed.asLong())) {
                continue;
            }

            Deque<BlockPos> queue = new ArrayDeque<>();
            queue.add(seed);
            visited.add(seed.asLong());
            while (!queue.isEmpty()) {
                BlockPos cell = queue.poll();
                if (isOutsideEnvelope(cell)) {
                    failures.add("room " + room.name() + " leaks to the outside near " + cell);
                    break;
                }
                for (Direction direction : Direction.values()) {
                    BlockPos next = cell.relative(direction);
                    if (visited.add(next.asLong()) && get(next.getX(), next.getY(), next.getZ()).isAir()) {
                        queue.add(next);
                    }
                }
            }
        }
        return failures;
    }

    List<String> windowsAreGlazed() {
        List<String> failures = new ArrayList<>();
        for (Window window : HouseLayout.WINDOWS) {
            for (int a = window.a0(); a <= window.a1(); a++) {
                for (int y = window.y0(); y <= window.y1(); y++) {
                    BlockState state = get(window.x(a), y, window.z(a));
                    if (!state.is(Blocks.GLASS_PANE)) {
                        failures.add("window cell " + rel(window.x(a), y, window.z(a)) + " holds " + state);
                    }
                }
            }
        }
        return failures;
    }

    List<String> doorsAreComplete() {
        List<String> failures = new ArrayList<>();
        for (int x = HouseLayout.MIN_X; x <= HouseLayout.MAX_X; x++) {
            for (int z = HouseLayout.CLEAR_MIN_Z; z <= HouseLayout.MAX_Z; z++) {
                for (int y = HouseLayout.MIN_Y; y <= HouseLayout.MAX_Y; y++) {
                    BlockState state = get(x, y, z);
                    if (state.getBlock() instanceof DoorBlock && state.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER) {
                        BlockState upper = get(x, y + 1, z);
                        if (!(upper.getBlock() instanceof DoorBlock)) {
                            failures.add("door at " + rel(x, y, z) + " is missing its upper half");
                        }
                    }
                }
            }
        }
        return failures;
    }

    List<String> everyRoomIsLit() {
        List<String> failures = new ArrayList<>();
        for (Room room : HouseLayout.ROOMS) {
            HouseLayout.Box box = room.box();
            boolean lit = false;
            for (int x = box.x0(); x <= box.x1() && !lit; x++) {
                for (int y = box.y0(); y <= box.y1() && !lit; y++) {
                    for (int z = box.z0(); z <= box.z1() && !lit; z++) {
                        lit = get(x, y, z).getLightEmission() > 0;
                    }
                }
            }
            if (!lit) {
                failures.add("room " + room.name() + " has no light source");
            }
        }
        return failures;
    }

    /**
     * Walks the house as a player would (0.6 step height, 1.8 blocks of
     * headroom, doors passable) from the front porch, and requires every
     * room to be reachable. This is what catches stairs that end a full
     * block short of the floor they serve.
     */
    List<String> roomsAreReachable() {
        record Target(String name, int x, int feetY, int z) {
        }
        List<Target> targets = List.of(
                new Target("great_room", 9, 1, 8),
                new Target("great_bay", 6, 1, 0),
                new Target("hall_end", HouseLayout.AXIS_X, 1, HouseLayout.THRESHOLD_Z - 1),
                new Target("kitchen", 22, 1, 7),
                new Target("yard", 26, 1, 16),
                new Target("study", 9, 1, 19),
                new Target("stair_landing", 20, 4, 18),
                new Target("scullery", 20, 1, 23),
                new Target("cellar", 22, -4, 18),
                new Target("upper_hall", HouseLayout.AXIS_X, 7, 10),
                new Target("principal_bedroom", 7, 7, 6),
                new Target("literary_bedroom", 5, 7, 12),
                new Target("long_gallery", 7, 7, 22),
                new Target("maker_loft", 22, 7, 6),
                new Target("box_room", 22, 7, 23)
        );

        Set<Long> reachedCells = walk(HouseLayout.AXIS_X * 2 + 1, 2 * 2 + 1, 1.0D);

        List<String> failures = new ArrayList<>();
        for (Target target : targets) {
            if (!reachedCells.contains(BlockPos.asLong(target.x(), target.feetY(), target.z()))) {
                failures.add(target.name() + " is not reachable on foot from the front porch");
            }
        }
        return failures;
    }

    /**
     * Every point a player can stand on well inside the house, including
     * interior doorways between masses, must count as inside the domestic
     * volume; otherwise walking through it bounces the player between
     * dimensions. Cells next to the outside (exterior doors, porch) are
     * exempt, since crossing there is a real transition.
     */
    List<String> interiorCountsAsInside() {
        if (points.isEmpty()) {
            roomsAreReachable();
        }
        List<String> failures = new ArrayList<>();
        Set<Long> reported = new HashSet<>();
        for (double[] p : points) {
            int bx = (int) Math.floor(p[0]);
            int by = (int) Math.floor(p[1] + 1.0E-4D);
            int bz = (int) Math.floor(p[2]);
            if (!isEnclosedCell(bx, by, bz)) {
                continue;
            }
            if (!reported.add(BlockPos.asLong(bx, by, bz))) {
                continue;
            }
            // Sample the whole cell finely: a gap between two masses can be
            // far narrower than the walk's sample spacing.
            search:
            for (int i = 0; i <= 20; i++) {
                for (int k = 0; k <= 20; k++) {
                    double x = bx + i * 0.05D;
                    double z = bz + k * 0.05D;
                    if (!HouseLayout.isInsideDomesticVolume(x, p[1], z)) {
                        failures.add(String.format("standing at (%.2f, %.2f, %.2f) counts as outside the house", x, p[1], z));
                        break search;
                    }
                }
            }
        }
        return limit(failures);
    }

    /** A cell inside the building whose horizontal neighbours are all inside too. */
    private static boolean isEnclosedCell(int x, int y, int z) {
        if (!inside(x, y, z)) {
            return false;
        }
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (!inside(x + direction.getStepX(), y, z + direction.getStepZ())) {
                return false;
            }
        }
        return true;
    }

    private static boolean inside(int x, int y, int z) {
        return HouseLayout.isRoomInterior(x, y, z) || HouseLayout.isWithinMass(x, y, z);
    }

    /**
     * Breadth-first walk over half-block sample points. Returns the set of
     * block cells (relative, keyed by feet block Y) a player can stand in.
     */
    private Set<Long> walk(int startGx, int startGz, double startFeet) {
        Set<Long> visited = new HashSet<>();
        Set<Long> cells = new HashSet<>();
        points.clear();
        Deque<double[]> queue = new ArrayDeque<>();
        queue.add(new double[]{startGx, startGz, startFeet});
        visited.add(nodeKey(startGx, startGz, startFeet));

        int minG = HouseLayout.MIN_X * 2;
        int maxG = HouseLayout.MAX_X * 2 + 1;
        int minGz = HouseLayout.CLEAR_MIN_Z * 2;
        int maxGz = HouseLayout.MAX_Z * 2 + 1;

        while (!queue.isEmpty()) {
            double[] node = queue.poll();
            int gx = (int) node[0];
            int gz = (int) node[1];
            double feet = node[2];
            cells.add(BlockPos.asLong(Math.floorDiv(gx, 2), (int) Math.floor(feet + 1.0E-4D), Math.floorDiv(gz, 2)));
            points.add(new double[]{gx * 0.5D + 0.25D, feet, gz * 0.5D + 0.25D});

            for (Direction direction : Direction.Plane.HORIZONTAL) {
                int ngx = gx + direction.getStepX();
                int ngz = gz + direction.getStepZ();
                if (ngx < minG || ngx > maxG || ngz < minGz || ngz > maxGz) {
                    continue;
                }

                double px = ngx * 0.5D + 0.25D;
                double pz = ngz * 0.5D + 0.25D;
                double next = floorAt(px, pz, feet + 0.6D, feet - 3.5D);
                if (Double.isNaN(next)) {
                    continue;
                }

                double midX = (gx * 0.5D + 0.25D + px) / 2.0D;
                double midZ = (gz * 0.5D + 0.25D + pz) / 2.0D;
                if (!hasHeadroom(px, pz, next) || !hasHeadroom(midX, midZ, Math.max(feet, next))) {
                    continue;
                }

                if (visited.add(nodeKey(ngx, ngz, next))) {
                    queue.add(new double[]{ngx, ngz, next});
                }
            }
        }
        return cells;
    }

    private static long nodeKey(int gx, int gz, double feet) {
        return ((long) (gx + 1024) << 40) | ((long) (gz + 1024) << 20) | (long) Math.round((feet + 64.0D) * 16.0D);
    }

    /** Highest collision top at a point, within [minFeet, maxFeet]; NaN if none. */
    private double floorAt(double px, double pz, double maxFeet, double minFeet) {
        int bx = (int) Math.floor(px);
        int bz = (int) Math.floor(pz);
        double best = Double.NaN;
        for (int by = (int) Math.floor(maxFeet); by >= (int) Math.floor(minFeet) - 1; by--) {
            for (AABB box : collisionBoxes(bx, by, bz)) {
                if (px - bx < box.minX || px - bx > box.maxX || pz - bz < box.minZ || pz - bz > box.maxZ) {
                    continue;
                }
                double top = by + box.maxY;
                if (top <= maxFeet + 1.0E-6D && top >= minFeet && (Double.isNaN(best) || top > best)) {
                    best = top;
                }
            }
        }
        return best;
    }

    private boolean hasHeadroom(double px, double pz, double feet) {
        double half = 0.2D;
        AABB body = new AABB(px - half, feet + 0.01D, pz - half, px + half, feet + 1.79D, pz + half);
        for (int bx = (int) Math.floor(body.minX); bx <= (int) Math.floor(body.maxX); bx++) {
            for (int bz = (int) Math.floor(body.minZ); bz <= (int) Math.floor(body.maxZ); bz++) {
                for (int by = (int) Math.floor(body.minY); by <= (int) Math.floor(body.maxY); by++) {
                    for (AABB box : collisionBoxes(bx, by, bz)) {
                        if (box.move(bx, by, bz).intersects(body)) {
                            return false;
                        }
                    }
                }
            }
        }
        return true;
    }

    private List<AABB> collisionBoxes(int x, int y, int z) {
        BlockPos pos = origin.offset(x, y, z);
        BlockState state = level.getBlockState(pos);
        if (state.isAir() || state.getBlock() instanceof DoorBlock) {
            return List.of();
        }
        VoxelShape shape = state.getCollisionShape(level, pos);
        return shape.isEmpty() ? List.of() : shape.toAabbs();
    }

    // ------------------------------------------------------------------

    private BlockPos firstAir(Room room) {
        HouseLayout.Box box = room.box();
        for (int y = box.y0(); y <= box.y1(); y++) {
            for (int x = box.x0(); x <= box.x1(); x++) {
                for (int z = box.z0(); z <= box.z1(); z++) {
                    if (room.contains(x, y, z) && get(x, y, z).isAir()) {
                        return new BlockPos(x, y, z);
                    }
                }
            }
        }
        return null;
    }

    private static boolean isOutsideEnvelope(BlockPos rel) {
        return rel.getX() <= HouseLayout.MIN_X || rel.getX() >= HouseLayout.MAX_X
                || rel.getZ() <= HouseLayout.CLEAR_MIN_Z || rel.getZ() >= HouseLayout.MAX_Z
                || rel.getY() >= HouseLayout.MAX_Y || rel.getY() <= HouseLayout.MIN_Y - 2;
    }

    private double collisionHeight(int x, int y, int z) {
        BlockPos pos = origin.offset(x, y, z);
        VoxelShape shape = level.getBlockState(pos).getCollisionShape(level, pos);
        return shape.isEmpty() ? 0.0D : shape.max(Direction.Axis.Y);
    }

    private BlockState get(int x, int y, int z) {
        return level.getBlockState(origin.offset(x, y, z));
    }

    private static String rel(int x, int y, int z) {
        return "(" + x + ", " + y + ", " + z + ")";
    }

    private static List<String> limit(List<String> failures) {
        if (failures.size() <= 12) {
            return failures;
        }
        List<String> limited = new ArrayList<>(failures.subList(0, 12));
        limited.add("... and " + (failures.size() - 12) + " more");
        return limited;
    }
}

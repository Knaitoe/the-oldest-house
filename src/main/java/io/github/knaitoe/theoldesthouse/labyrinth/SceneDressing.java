package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.HouseBlocks;
import io.github.knaitoe.theoldesthouse.house.HouseholdFurnitureBlock;
import io.github.knaitoe.theoldesthouse.house.SceneDetailBlock;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/**
 * Furnishes rooms that were left bare: a rug on the open floor away from the
 * walls, furniture with small objects on it set against straight runs of wall,
 * pictures and clocks between, cobwebs in high corners of the older places, and
 * weathering in the labyrinth's stone. Everything stands on a real surface or
 * hangs on a real wall, nothing narrows a passage below two blocks, and story
 * positions and doorways are left exactly as they are.
 */
final class SceneDressing {
    private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
    private static final HouseholdFurnitureBlock.Kind DRAWERS = HouseholdFurnitureBlock.Kind.CHEST_OF_DRAWERS,
            BEDSIDE = HouseholdFurnitureBlock.Kind.BEDSIDE_TABLE, DESK = HouseholdFurnitureBlock.Kind.WALNUT_DESK,
            FORMICA = HouseholdFurnitureBlock.Kind.FORMICA_TABLE, CANE = HouseholdFurnitureBlock.Kind.CANE_CHAIR,
            GREEN = HouseholdFurnitureBlock.Kind.GREEN_ARMCHAIR, FLORAL = HouseholdFurnitureBlock.Kind.FLORAL_ARMCHAIR,
            STOOL = HouseholdFurnitureBlock.Kind.FOOTSTOOL, KITCHEN = HouseholdFurnitureBlock.Kind.KITCHEN_STOOL,
            RADIATOR = HouseholdFurnitureBlock.Kind.RADIATOR;
    private static final SceneDetailBlock.Kind BOOKS = SceneDetailBlock.Kind.BOOKS, VASE = SceneDetailBlock.Kind.VASE,
            LAMP = SceneDetailBlock.Kind.TABLE_LAMP, TEA = SceneDetailBlock.Kind.TEA_SET, TOYS = SceneDetailBlock.Kind.TOYS,
            INK = SceneDetailBlock.Kind.INK_PAPERS, BOTTLES = SceneDetailBlock.Kind.BOTTLES, TOOLS = SceneDetailBlock.Kind.TOOLS,
            FILES = SceneDetailBlock.Kind.FILE_TRAY, MEDICAL = SceneDetailBlock.Kind.MEDICAL_TRAY, TOWELS = SceneDetailBlock.Kind.TOWELS,
            CRATE = SceneDetailBlock.Kind.CRATE, FRAME = SceneDetailBlock.Kind.FRAME, CLOCK = SceneDetailBlock.Kind.CLOCK,
            COAT = SceneDetailBlock.Kind.COAT;

    record Theme(@Nullable Block rug, List<HouseholdFurnitureBlock.Kind> furniture, List<SceneDetailBlock.Kind> tops,
                 List<SceneDetailBlock.Kind> walls, boolean shelves, boolean cobwebs, boolean weathering) {
        boolean furnishes() {
            return !furniture.isEmpty();
        }
    }

    private SceneDressing() {}

    @Nullable
    static Theme theme(LabyrinthPlace place) {
        return switch (place) {
            case HILL_NURSERY -> new Theme(Blocks.LIGHT_BLUE_CARPET, List.of(DRAWERS, BEDSIDE, STOOL), List.of(TOYS, VASE, BOOKS, LAMP), List.of(FRAME, CLOCK), false, false, false);
            case MINIATURES -> new Theme(Blocks.BROWN_CARPET, List.of(DRAWERS, DESK), List.of(TOOLS, INK, BOTTLES), List.of(FRAME), true, false, false);
            case MASQUE -> new Theme(null, List.of(FLORAL, BEDSIDE), List.of(VASE, BOTTLES, TEA), List.of(), false, false, false);
            case USHER -> new Theme(Blocks.GRAY_CARPET, List.of(DRAWERS, BEDSIDE), List.of(BOOKS, BOTTLES, INK), List.of(FRAME, CLOCK), true, true, false);
            case CHILD_ROOM -> new Theme(Blocks.PINK_CARPET, List.of(DRAWERS, STOOL), List.of(TOYS, BOOKS), List.of(FRAME), false, false, false);
            case CRIMSON_HALL -> new Theme(null, List.of(FLORAL, BEDSIDE), List.of(VASE, TEA, BOTTLES), List.of(FRAME, CLOCK), true, true, false);
            case BLY_ROUTE -> new Theme(Blocks.GREEN_CARPET, List.of(DRAWERS, BEDSIDE, CANE), List.of(BOOKS, VASE, LAMP), List.of(FRAME, COAT), false, false, false);
            case CONFESSION -> new Theme(Blocks.RED_CARPET, List.of(DESK, GREEN), List.of(BOOKS, INK, LAMP), List.of(FRAME, CLOCK), true, true, false);
            case GHOSTS_SET -> new Theme(null, List.of(FORMICA, KITCHEN), List.of(FILES, CRATE, INK), List.of(), false, false, false);
            case HOSPITAL -> new Theme(null, List.of(BEDSIDE, RADIATOR, CANE), List.of(MEDICAL, TOWELS, VASE), List.of(CLOCK), false, false, false);
            case KAREN_ROOM -> new Theme(Blocks.LIGHT_GRAY_CARPET, List.of(DRAWERS, BEDSIDE), List.of(VASE, BOOKS, LAMP), List.of(FRAME), false, false, false);
            case FOLDED_MAZE, DEEP_MAZE, ABYSS_MAZE, GRAY_CORRIDOR -> new Theme(null, List.of(), List.of(), List.of(), false, true, true);
            case STONE_GALLERY, STONE_CROSSING, STONE_DESCENT -> new Theme(null, List.of(), List.of(), List.of(), false, true, false);
            default -> null;
        };
    }

    private static boolean wall(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.isCollisionShapeFullBlock(level, pos) && state.isFaceSturdy(level, pos, Direction.UP) && !state.hasBlockEntity();
    }

    private static boolean nearDoor(ServerLevel level, BlockPos pos) {
        // Doorways and their approaches stay entirely clear, rugs included.
        for (BlockPos at : BlockPos.betweenClosed(pos.offset(-4, -1, -4), pos.offset(4, 2, 4)))
            if (level.getBlockState(at).getBlock() instanceof DoorBlock) return true;
        return false;
    }

    /** Story objects, containers, readable things and anything a mechanism listens to or is worked by. */
    private static boolean interactive(BlockState state) {
        Block block = state.getBlock();
        String namespace = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(block).getNamespace();
        return state.hasBlockEntity() || block instanceof DoorBlock || block instanceof net.minecraft.world.level.block.BedBlock
                || block instanceof net.minecraft.world.level.block.LadderBlock || block instanceof net.minecraft.world.level.block.TrapDoorBlock
                || block instanceof net.minecraft.world.level.block.BasePressurePlateBlock || block instanceof net.minecraft.world.level.block.TripWireBlock
                || block instanceof net.minecraft.world.level.block.TripWireHookBlock || block instanceof net.minecraft.world.level.block.ButtonBlock
                || block instanceof net.minecraft.world.level.block.LeverBlock || block instanceof net.minecraft.world.level.block.SculkSensorBlock
                || block instanceof net.minecraft.world.level.block.CampfireBlock || block instanceof net.minecraft.world.level.block.CauldronBlock
                || block instanceof net.minecraft.world.level.block.PowderSnowBlock
                // The House's own props (not its wall, floor and panel materials, which are whole blocks).
                || ("the_oldest_house".equals(namespace) && !state.canOcclude()
                        && block != HouseBlocks.SCENE_DETAIL.get() && block != HouseBlocks.HOUSEHOLD_FURNITURE.get());
    }

    /** Whether anything a story or mechanism needs stands within two blocks. */
    private static boolean nearInteractive(ServerLevel level, BlockPos pos) {
        for (BlockPos at : BlockPos.betweenClosed(pos.offset(-2, -2, -2), pos.offset(2, 2, 2)))
            if (interactive(level.getBlockState(at))) return true;
        return false;
    }

    /** Carpet muffles footsteps: rooms that listen for them get no rugs. */
    private static boolean listens(ServerLevel level, BlockPos base, BoundingBox r) {
        for (BlockPos at : BlockPos.betweenClosed(base.offset(r.minX(), r.minY(), r.minZ()), base.offset(r.maxX(), r.maxY(), r.maxZ()))) {
            Block block = level.getBlockState(at).getBlock();
            if (block instanceof net.minecraft.world.level.block.SculkSensorBlock || block instanceof net.minecraft.world.level.block.TripWireBlock
                    || block instanceof net.minecraft.world.level.block.BasePressurePlateBlock) return true;
        }
        return false;
    }

    private static boolean storyKept(LabyrinthPlace place, BlockPos base, BlockPos pos) {
        int x = pos.getX() - base.getX(), y = pos.getY() - base.getY(), z = pos.getZ() - base.getZ();
        if (VignetteInteriors.claimed(place, x, y, z) || VignetteArchitecture.storyReserved(place, x, y, z)) return true;
        if (LiteraryRooms.isLiterary(place)) {
            for (BlockPos kept : List.of(LiteraryRooms.source(place), LiteraryRooms.ending(place)))
                if (Math.abs(kept.getX() - x) <= 2 && Math.abs(kept.getZ() - z) <= 2 && Math.abs(kept.getY() - y) <= 2) return true;
        }
        return false;
    }

    /** Whether this is a thing in a room and none of its walls. So many of them to a cell of its floor is the audit's measure of a bare room. */
    static boolean thing(ServerLevel level, BlockPos at, BlockState state) {
        return !state.isAir() && level.getFluidState(at).isEmpty() && (!state.isCollisionShapeFullBlock(level, at) || state.hasBlockEntity());
    }

    static void apply(ServerLevel level, BlockPos base, LabyrinthPlace place) {
        Theme theme = place.authored() ? null : theme(place); // 0.4.226: nothing is set in a room built whole.
        if (theme == null) return;
        BoundingBox r = place.room();
        List<BlockPos> floor = new ArrayList<>(), placed = new ArrayList<>();
        Set<BlockPos> open = new HashSet<>();
        var room = new ScenePolish.Lighting(level, base, place);
        BuildBlocks.until(level, room::read);
        BuildBlocks.after(level, () -> {
            if (theme.furnishes() && (room.floor.isEmpty() || room.detail / (double) room.floor.size() >= 0.10D)) return; // Somebody has furnished it: nothing of what follows finds a floor.
            floor.addAll(room.floor);
            open.addAll(room.floor);
        });
        if (theme.weathering()) BuildBlocks.after(level, () -> weather(level, base, place, floor));
        if (theme.cobwebs()) BuildBlocks.after(level, () -> cobwebs(level, base, place, floor));
        if (!theme.furnishes()) return;
        int[] next = {0}, index = {0};
        BuildBlocks.until(level, () -> {
            // A cell looks round itself for doors and for whatever a hand could want: a few of them a step.
            for (int end = Math.min(floor.size(), next[0] + 8); next[0] < end; next[0]++) furnish(level, base, place, theme, floor.get(next[0]), open, placed, index);
            return next[0] >= floor.size();
        });
        if (theme.rug() != null) BuildBlocks.after(level, () -> {
            if (!listens(level, base, r)) rugs(level, base, place, theme.rug(), floor, open);
        });
    }

    private static int hash(BlockPos pos, int salt) {
        return Math.floorMod(pos.getX() * 73428767 ^ pos.getZ() * 912931 ^ pos.getY() * 19349663 ^ salt * 83492791, 1000);
    }

    // ------------------------------------------------------------------

    /** One cell of the floor: something against its wall, if the wall is straight there and the floor before it open. {@code index} counts what has been set down. */
    private static void furnish(ServerLevel level, BlockPos base, LabyrinthPlace place, Theme theme, BlockPos cell, Set<BlockPos> open, List<BlockPos> placed, int[] index) {
        Direction toWall = null;
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (wall(level, cell.relative(side)) && wall(level, cell.relative(side).above())) {
                if (toWall != null) {
                    toWall = null;
                    break;
                }
                toWall = side;
            }
        }
        if (toWall == null) return;
        Direction out = toWall.getOpposite(), along = toWall.getClockWise();
        // A straight run of wall, open floor in front for at least two cells, and headroom.
        if (!open.contains(cell.relative(out)) || !open.contains(cell.relative(out, 2))) return;
        if (!open.contains(cell.relative(along)) || !open.contains(cell.relative(along.getOpposite()))) return;
        if (!wall(level, cell.relative(along).relative(toWall)) || !wall(level, cell.relative(along.getOpposite()).relative(toWall))) return;
        if (!level.getBlockState(cell).isAir() || !level.getBlockState(cell.above()).isAir() || !level.getBlockState(cell.above(2)).isAir()) return;
        int h = hash(cell, place.ordinal());
        if (h >= 450) return; // leave much of the wall plain
        for (BlockPos other : placed) if (other.distManhattan(cell) < 4) return;
        if (nearDoor(level, cell) || storyKept(place, base, cell) || nearInteractive(level, cell)) return;
        placed.add(cell);
        index[0]++;
        if (!theme.walls().isEmpty() && index[0] % 3 == 0) {
            if (cell.getY() < base.getY()) return; // 0.4.828: no clocks and framed pictures among the casks of a cellar
            SceneDetailBlock.Kind kind = theme.walls().get(h % theme.walls().size());
            level.setBlock(cell.above(), detail(kind, out), FLAGS);
            return;
        }
        if (theme.shelves() && index[0] % 4 == 1) {
            level.setBlock(cell, Blocks.BOOKSHELF.defaultBlockState(), FLAGS);
            level.setBlock(cell.above(), Blocks.BOOKSHELF.defaultBlockState(), FLAGS);
            return;
        }
        HouseholdFurnitureBlock.Kind kind = theme.furniture().get(h % theme.furniture().size());
        level.setBlock(cell, HouseBlocks.HOUSEHOLD_FURNITURE.get().defaultBlockState()
                .setValue(HouseholdFurnitureBlock.KIND, kind).setValue(HouseholdFurnitureBlock.FACING, out), FLAGS);
        if (!kind.seat && kind != RADIATOR && !theme.tops().isEmpty()) {
            BlockState top = detail(theme.tops().get((h / 7) % theme.tops().size()), out);
            if (SceneDetailBlock.supported(level, cell.above(), top)) {
                level.setBlock(cell.above(), top, FLAGS);
            }
        }
    }

    private static BlockState detail(SceneDetailBlock.Kind kind, Direction facing) {
        return HouseBlocks.SCENE_DETAIL.get().defaultBlockState().setValue(SceneDetailBlock.KIND, kind).setValue(SceneDetailBlock.FACING, facing);
    }

    /** Rugs cover open floor at least two cells in from any wall or furniture. */
    private static void rugs(ServerLevel level, BlockPos base, LabyrinthPlace place, Block rug, List<BlockPos> floor, Set<BlockPos> open) {
        for (BlockPos cell : floor) {
            boolean inner = true;
            for (int dx = -2; dx <= 2 && inner; dx++) for (int dz = -2; dz <= 2 && inner; dz++) {
                BlockPos near = cell.offset(dx, 0, dz);
                inner = open.contains(near) && level.getBlockState(near).isAir();
            }
            if (!inner || storyKept(place, base, cell) || nearDoor(level, cell) || nearInteractive(level, cell)) continue;
            if (!level.getBlockState(cell.below()).isFaceSturdy(level, cell.below(), Direction.UP)) continue;
            level.setBlock(cell, rug.defaultBlockState(), FLAGS);
        }
    }

    /** Cobwebs gather in the top corners, out of the way of anyone walking. */
    private static void cobwebs(ServerLevel level, BlockPos base, LabyrinthPlace place, List<BlockPos> floor) {
        for (BlockPos cell : floor) {
            BlockPos top = cell;
            while (top.getY() - cell.getY() < 8 && level.getBlockState(top.above()).isAir()) top = top.above();
            if (top.getY() - cell.getY() < 2 || !wall(level, top.above())) continue;
            int walls = 0;
            Direction first = null;
            for (Direction side : Direction.Plane.HORIZONTAL)
                if (wall(level, top.relative(side))) {
                    if (first != null && side.getAxis() != first.getAxis()) walls = 2;
                    if (first == null) first = side;
                }
            if (walls < 2 || hash(top, 17 + place.ordinal()) >= 400 || storyKept(place, base, top) || nearDoor(level, top) || nearInteractive(level, top)) continue;
            level.setBlock(top, Blocks.COBWEB.defaultBlockState(), FLAGS);
        }
    }

    /** Old stone walls are not one flat colour: a few weathered blocks in the runs that face the paths. */
    private static void weather(ServerLevel level, BlockPos base, LabyrinthPlace place, List<BlockPos> floor) {
        Set<BlockPos> seen = new HashSet<>();
        for (BlockPos cell : floor)
            for (Direction side : Direction.Plane.HORIZONTAL)
                for (int y = 0; y <= 2; y++) {
                    BlockPos at = cell.relative(side).above(y);
                    if (!seen.add(at) || !level.getBlockState(at).is(Blocks.STONE) || storyKept(place, base, at)) continue;
                    int h = hash(at, 41);
                    BlockState worn = h < 50 ? Blocks.COBBLESTONE.defaultBlockState() : h < 80 ? Blocks.ANDESITE.defaultBlockState()
                            : h < 95 ? Blocks.MOSSY_COBBLESTONE.defaultBlockState() : null;
                    if (worn == null) continue;
                    level.setBlock(at, worn, FLAGS);
                }
    }

    // ------------------------------------------------------------------
    // Outdoor ground that is only a flat colour gets what grows on it.

    static void groundCover(ServerLevel level, BlockPos base, LabyrinthPlace place) {
        BoundingBox r = place.room();
        List<BlockPos> tops = new ArrayList<>();
        int[] covered = {0}, next = {0};
        BuildBlocks.layers(level, r.minX(), r.maxX(), (r.maxZ() - r.minZ() + 1) * 8, x -> {
            for (int z = r.minZ(); z <= r.maxZ(); z++)
                for (int y = Math.min(r.maxY(), 12); y >= Math.max(r.minY(), -12); y--) {
                    BlockPos at = base.offset(x, y, z);
                    BlockState state = level.getBlockState(at);
                    if (state.isAir()) continue;
                    if (!state.getFluidState().isEmpty()) break;
                    if (state.canBeReplaced() || !state.isCollisionShapeFullBlock(level, at)) {
                        covered[0]++;
                        break;
                    }
                    if (level.getBlockState(at.above()).isAir()) tops.add(at.immutable());
                    break;
                }
        });
        BuildBlocks.until(level, () -> {
            if (tops.isEmpty() || covered[0] / (double) tops.size() >= 0.06D) return true;
            // Every spot looks round itself for doors and for whatever a hand could want: a few dozen of them a step.
            for (int end = Math.min(tops.size(), next[0] + 64); next[0] < end; next[0]++) cover(level, base, place, tops.get(next[0]));
            return next[0] >= tops.size();
        });
    }

    /** What grows on one spot of open ground, if anything does. */
    private static void cover(ServerLevel level, BlockPos base, LabyrinthPlace place, BlockPos ground) {
        BlockPos above = ground.above();
        if (storyKept(place, base, above) || nearDoor(level, above) || nearInteractive(level, above)) return;
        BlockState top = level.getBlockState(ground);
        int h = hash(ground, 101 + place.ordinal());
        BlockState plant = null;
        // 0.4.839: the plain is dry grassland: nothing on its bare earth but dead bushes, and no boulder or fallen trunk out of a wood.
        boolean dry = place == LabyrinthPlace.PLAIN;
        if (top.is(Blocks.GRASS_BLOCK)) plant = h < 160 ? Blocks.SHORT_GRASS.defaultBlockState() : h < 200 ? Blocks.FERN.defaultBlockState()
                : h < 206 ? Blocks.DANDELION.defaultBlockState() : h < 210 ? Blocks.AZURE_BLUET.defaultBlockState() : null;
        else if (top.is(Blocks.PODZOL) || top.is(Blocks.COARSE_DIRT)) plant = dry ? h < 60 ? Blocks.DEAD_BUSH.defaultBlockState() : null : h < 90 ? Blocks.FERN.defaultBlockState()
                : h < 105 ? Blocks.BROWN_MUSHROOM.defaultBlockState() : h < 112 ? Blocks.DEAD_BUSH.defaultBlockState() : null;
        else if (top.is(Blocks.SNOW_BLOCK)) {
            int deep = Landscapes.snow(ground.getX() - base.getX(), ground.getZ() - base.getZ(), .3, 3, 8564);
            plant = deep > 0 ? Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, deep) : null;
        }
        else if (top.is(Blocks.SAND)) plant = h < 15 ? Blocks.DEAD_BUSH.defaultBlockState() : null;
        if (!dry && h >= 995 && natural(top) && !wayIn(place, base, ground) && clearAround(level, ground)) feature(level, ground, h);
        else if (plant != null && plant.canSurvive(level, above)) level.setBlock(above, plant, FLAGS);
    }

    private static boolean natural(BlockState state) {
        return state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.PODZOL) || state.is(Blocks.SNOW_BLOCK) || state.is(Blocks.COARSE_DIRT);
    }

    /** 0.4.841: the way in from the door, three to either side of it and as far as one sees on coming in: a heap of stones had lain right across it. */
    private static boolean wayIn(LabyrinthPlace place, BlockPos base, BlockPos ground) {
        for (var door : place.doors()) if (door.name().equals("entry")) {
            int x = ground.getX() - base.getX() - door.rel().getX(), z = ground.getZ() - base.getZ() - door.rel().getZ();
            return Math.abs(x) <= 3 && z <= 0 && z >= -25;
        }
        return false;
    }

    /** A boulder or a fallen trunk needs open, natural ground around it, away from any path. */
    private static boolean clearAround(ServerLevel level, BlockPos ground) {
        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) {
            BlockPos at = ground.offset(dx, 0, dz);
            if (!natural(level.getBlockState(at)) || !level.getBlockState(at.above()).isAir() || !level.getBlockState(at.above(2)).isAir()) return false;
        }
        return true;
    }

    private static void feature(ServerLevel level, BlockPos ground, int h) {
        if (h % 2 == 0) {
            BlockState[] stone = {Blocks.MOSSY_COBBLESTONE.defaultBlockState(), Blocks.ANDESITE.defaultBlockState(), Blocks.STONE.defaultBlockState()};
            for (BlockPos at : List.of(ground.above(), ground.above().east(), ground.above().south(), ground.above(2))) {
                level.setBlock(at, stone[Math.floorMod(at.hashCode(), stone.length)], FLAGS);
            }
        } else {
            Direction along = h % 4 == 1 ? Direction.EAST : Direction.SOUTH;
            BlockState log = Blocks.SPRUCE_LOG.defaultBlockState().setValue(net.minecraft.world.level.block.RotatedPillarBlock.AXIS, along.getAxis());
            for (int i = -1; i <= 1; i++) {
                level.setBlock(ground.above().relative(along, i), log, FLAGS);
            }
            BlockState moss = Blocks.MOSS_CARPET.defaultBlockState();
            if (level.getBlockState(ground.above(2)).isAir()) level.setBlock(ground.above(2), moss, FLAGS);
        }
    }
}

package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * 0.4.838 (docs/ARRIVAL_HOUSES_0_4_838.md): what one of the House's doors stands in out of doors, drawn once a place and kept: a house, a bank of rock, a
 * thicket. Cells are counted from the place's base; the door is at (0, 0, 1) and lets its reader out toward the north.
 *
 * <p>Whoever comes out has the hall they left laid anew behind them at every arrival (LabyrinthDoors.layBehind), and most doors stand in the side of a
 * passage: looking back, one sees up to six blocks of it to either side of the door, six up and nine back. Those cells are the hall's. The front of the
 * house stands one block before them, at z 0, where no arrival writes; its sides, its back and its roof lie in the outermost of the cells the arrival does
 * write, and so does the air beside and above it. {@link #at} is what those hold, and it is the same after every arrival.
 */
final class HouseShape {
    /** The arrival's box goes seven blocks to either side of the door; six of them the hall may have, six up and nine back. */
    static final int SIDE = LabyrinthPlaces.VESTIBULE_HALF_WIDTH, HALL_SIDE = SIDE - 1, HALL_HIGH = 5, HALL_DEEP = 9;
    static final int DEEP = LabyrinthPlaces.VESTIBULE_DEPTH + 1, HIGH = LabyrinthPlaces.VESTIBULE_TOP;
    private static final BlockState AIR = Blocks.AIR.defaultBlockState();

    /** What a cell of the box is that the hall somebody came from is laid in, and what one is that no arrival touches (the place's own way on stands there). */
    private static final Object HALL = new Object(), KEPT = new Object();

    /** The house itself, which is closed below whatever is in it; and what only stands on it or beside it, a tree or a stone, which is not. */
    private final Map<BlockPos, BlockState> cells = new LinkedHashMap<>(), loose = new LinkedHashMap<>();
    private final Set<BlockPos> kept = new HashSet<>();
    /** The place has the house already: an arrival touches only the cells the hall is laid in, and those this gives a piece of its own. */
    private boolean standing;
    private final BlockState wall, ground;
    /** Every cell of the box as {@link #cell} has it, worked out once. */
    @Nullable private Object[] box;
    @Nullable private Map<BlockPos, BlockState> beyond;

    /** {@code wall} is also what fills the house wherever neither the hall nor a piece of its own is; {@code ground} what lies where it does not stand. */
    HouseShape(BlockState wall, BlockState ground) { this.wall = wall; this.ground = ground; }

    private static boolean inBox(int x, int y, int z) { return z >= 1 && z <= DEEP && Math.abs(x) <= SIDE && y >= -1 && y <= HIGH; }

    private static boolean ofTheHall(int x, int y, int z) { return Math.abs(x) <= HALL_SIDE && y >= -1 && y <= HALL_HIGH && z >= 1 && z <= HALL_DEEP; }

    /** What an arrival leaves in a cell of its box: null where the hall somebody came from is laid. */
    @Nullable BlockState at(int x, int y, int z) { return cell(x, y, z) instanceof BlockState s ? s : null; }

    /** Whether an arrival leaves a cell of its box just as it is. */
    boolean keeps(int x, int y, int z) { return cell(x, y, z) == KEPT; }

    private Object cell(int x, int y, int z) {
        if (box == null) {
            var all = new Object[(2 * SIDE + 1) * (HIGH + 2) * DEEP];
            for (int i = 0; i < all.length; i++) all[i] = drawn(i % (2 * SIDE + 1) - SIDE, i / (2 * SIDE + 1) % (HIGH + 2) - 1, i / (2 * SIDE + 1) / (HIGH + 2) + 1);
            box = all;
        }
        return box[((z - 1) * (HIGH + 2) + y + 1) * (2 * SIDE + 1) + x + SIDE];
    }

    private Object drawn(int x, int y, int z) {
        var at = new BlockPos(x, y, z);
        if (kept.contains(at)) return KEPT;
        BlockState own = cells.getOrDefault(at, loose.get(at));
        if (own != null) return own;
        if (standing) return ofTheHall(x, y, z) ? HALL : KEPT;
        for (int up = HIGH + 4; up > y; up--) {
            BlockState over = cells.get(new BlockPos(x, up, z));
            if (over != null && !over.isAir()) return ofTheHall(x, y, z) ? HALL : wall;
        }
        return y < 0 ? ground : AIR;
    }

    /** Every piece that lies outside the arrival's box: the front, what the roof reaches out over, and whatever goes higher than the box. */
    Map<BlockPos, BlockState> beyond() {
        if (beyond == null) {
            var out = new LinkedHashMap<BlockPos, BlockState>();
            for (var part : List.of(loose, cells)) part.forEach((at, s) -> { if (!inBox(at.getX(), at.getY(), at.getZ())) out.put(at, s); });
            beyond = out;
        }
        return beyond;
    }

    /** For a door inside something the place has built whole. */
    HouseShape standing() { standing = true; return this; }

    HouseShape set(int x, int y, int z, BlockState s) { cells.put(new BlockPos(x, y, z), s); return this; }

    HouseShape box(int x0, int y0, int z0, int x1, int y1, int z1, BlockState s) {
        for (int x = x0; x <= x1; x++) for (int y = y0; y <= y1; y++) for (int z = z0; z <= z1; z++) set(x, y, z, s);
        return this;
    }

    /** Only where the house has nothing of its own yet. */
    HouseShape add(int x, int y, int z, BlockState s) { cells.putIfAbsent(new BlockPos(x, y, z), s); return this; }

    /** Takes pieces out again: whatever the place has there stays. */
    HouseShape without(int x0, int y0, int z0, int x1, int y1, int z1) {
        for (int x = x0; x <= x1; x++) for (int y = y0; y <= y1; y++) for (int z = z0; z <= z1; z++) cells.remove(new BlockPos(x, y, z));
        return this;
    }

    /** How high a roof's upper side lies over a column, in blocks over the base and in halves. */
    interface Rise { double at(int x, int z); }

    /** The ridge runs from the front to the back, and the gable looks at whoever comes out; {@code eave} is the height over the side walls. */
    static Rise gable(double eave) { return (x, z) -> eave + .5 * (SIDE - Math.abs(x)); }

    /** The ridge runs from side to side: the slope looks at whoever comes out. */
    static Rise eaves(double eave, int back) { return (x, z) -> eave + .5 * Math.min(z, back - z); }

    static Rise hip(double eave, int back) { return (x, z) -> eave + .5 * Math.min(SIDE - Math.abs(x), Math.min(z, back - z)); }

    /** A roof of any section, the same from the front to the back: its height over x 0, 1, 2 … 7, and past the last of them half a block lower. */
    static Rise section(double... over) { return (x, z) -> Math.abs(x) < over.length ? over[Math.abs(x)] : over[over.length - 1] - .5 * (Math.abs(x) - over.length + 1); }

    /**
     * Four walls from the front at z 0 to {@code back}, a roof of slabs over them, and the walls carried up under it. {@code side} and {@code front} are how
     * far the roof reaches out past the walls at the sides and past the front and back. Every piece of the roof that lies half a block up is closed from
     * below over a wall, so that nothing of the hall is seen under it. {@code snow} lies on it, the thicker on every second step, so that the slope is smooth.
     */
    HouseShape house(int back, Rise rise, BlockState slab, int side, int front, boolean snow) {
        roofed(0, 0, SIDE, back, rise, slab, side, front, front, snow);
        return doorway();
    }

    /**
     * The house behind a front the place has of its own, {@code top} courses high at z 0: its other walls, {@code half} to either side, and its roof, which
     * begins right behind that front and is closed down to it. Nothing is laid in the front itself.
     */
    HouseShape behind(int top, int half, int back, Rise rise, BlockState slab, int side, boolean snow) {
        return roofed(1, top, half, back, rise, slab, side, 0, 1, snow);
    }

    private HouseShape roofed(int from, int top, int half, int back, Rise rise, BlockState slab, int side, int front, int behind, boolean snow) {
        for (int x = -half - side; x <= half + side; x++) for (int z = from - front; z <= back + behind; z++) {
            boolean within = Math.abs(x) <= half && z >= from && z <= back, wall = within && (Math.abs(x) == half || z == back), first = within && z == from;
            double hi = rise.at(x, Math.max(from, Math.min(back, z)));
            if (z < from || z > back) hi = Math.min(hi, rise.at(x, z));
            double lo = hi - .5;
            for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                int nx = x + d[0], nz = z + d[1];
                if (within && Math.abs(nx) <= half && nz >= from && nz <= back) lo = Math.min(lo, rise.at(nx, nz));
            }
            if (wall || first) {
                lo = Math.floor(lo);
                for (int y = wall ? 0 : top; y < lo; y++) add(x, y, z, this.wall);
            }
            slope(x, z, lo, hi, slab, snow);
        }
        return this;
    }

    private void slope(int x, int z, double lo, double hi, BlockState slab, boolean snow) {
        if (snow) { lo = Math.floor(lo); }
        int top = (int) Math.ceil(hi);
        for (int y = (int) Math.floor(lo); y < top; y++) {
            boolean low = snow || lo <= y && hi >= y + .5, high = snow || lo <= y + .5 && hi >= y + 1;
            if (low || high) add(x, y, z, slab.setValue(SlabBlock.TYPE, low && high ? SlabType.DOUBLE : low ? SlabType.BOTTOM : SlabType.TOP));
        }
        if (snow) add(x, top, z, Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, (hi == top ? 5 : 2) + LakeHouseShore.hash(x, z, 838) % 2));
    }

    /** Four walls up to {@code y}, and a flat roof in that course; the walls go on for {@code parapet} courses past it and are capped. */
    HouseShape flat(int back, int y, BlockState roof, int parapet, @Nullable BlockState cap) { return leveled(0, 0, SIDE, back, y, roof, parapet, cap).doorway(); }

    /** The same behind a front of the place's own, {@code top} courses high at z 0. */
    HouseShape flatBehind(int top, int half, int back, int y, BlockState roof) { return leveled(1, top, half, back, y, roof, 0, null); }

    private HouseShape leveled(int from, int top, int half, int back, int y, BlockState roof, int parapet, @Nullable BlockState cap) {
        for (int x = -half; x <= half; x++) for (int z = from; z <= back; z++) {
            boolean side = Math.abs(x) == half || z == back, first = z == from;
            if (!side && !first) { add(x, y, z, roof); continue; }
            for (int up = side ? 0 : top; up < y + parapet; up++) add(x, up, z, wall);
            if (parapet == 0) add(x, y, z, roof);
            else if (cap != null) add(x, y + parapet, z, cap);
        }
        return this;
    }

    /** What a cell of ground or rock is: {@code down} is how many cells lie over it. */
    interface Skin { BlockState at(int x, int y, int z, int down); }

    /** Rock or earth from x0 to x1 and z0 to z1, as high in each column as {@code rise} says, on three blocks of ground of its own. */
    HouseShape mass(int x0, int x1, int z0, int z1, Rise rise, Skin skin) {
        for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) {
            int top = (int) Math.round(rise.at(x, z));
            for (int y = -3; top > 0 && y < top; y++) if (!ofTheHall(x, y, z)) add(x, y, z, skin.at(x, y, z, top - 1 - y));
        }
        return doorway();
    }

    /** Weathered rock, in patches of two and three blocks and not a speckle of single ones, with moss where it stays damp. */
    static BlockState rock(int x, int y, int z) {
        double n = LakeHouseShore.drift(2 * x + z, 3 * y - 2 * z + x, 6, 838);
        return (n < .46 ? Blocks.STONE : n < .7 ? Blocks.ANDESITE : Blocks.MOSSY_COBBLESTONE).defaultBlockState();
    }

    /** Something that stands on the house's ground or leans on it: it closes nothing off below it, and gives way to the house. */
    HouseShape stand(int x, int y, int z, BlockState s) { loose.putIfAbsent(new BlockPos(x, y, z), s); return this; }

    /** A fir {@code height} high on the block below y, its lowest boughs two over the ground. */
    HouseShape fir(int x, int y, int z, int height, Block log, Block needles) {
        for (int k = 0; k < height - 1; k++) stand(x, y + k, z, log.defaultBlockState());
        var bough = needles.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
        for (int k = 2; k <= height; k++) {
            int r = k >= height - 1 ? 0 : Math.max(1, Math.min(3, (height - k + 1) / 3 - k % 2));
            for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++) if (dx * dx + dz * dz <= r * r + 1) stand(x + dx, y + k, z + dz, bough);
        }
        return this;
    }

    /** The way through the front to the House's own door, one behind it. */
    HouseShape doorway() { return opening(0); }

    HouseShape opening(int x) { return set(x, 0, 0, AIR).set(x, 1, 0, AIR); }

    /** A way through the front to the place's own way on, whose door stands one behind it as the House's does. No arrival takes that door away. */
    HouseShape wayOn(int x) {
        kept.add(new BlockPos(x, 0, 1));
        kept.add(new BlockPos(x, 1, 1));
        return opening(x);
    }

    /** What frames that way: a post at either side of it and a beam over them. */
    HouseShape frame(BlockState post, BlockState beam) { return frame(0, post, beam); }

    HouseShape frame(int x, BlockState post, BlockState beam) { return box(x - 1, 0, 0, x - 1, 1, 0, post).box(x + 1, 0, 0, x + 1, 1, 0, post).box(x - 1, 2, 0, x + 1, 2, 0, beam); }

    /** The corners of the walls, to the course below {@code high}. */
    HouseShape corners(int back, int high, BlockState post) {
        for (int x : new int[]{-SIDE, SIDE}) for (int z : new int[]{0, back}) box(x, 0, z, x, high - 1, z, post);
        return this;
    }

    HouseShape window(int x, int y, HouseFrontBlock.Kind low, HouseFrontBlock.Coat coat) {
        return set(x, y, 0, HouseFrontBlock.of(low, coat, Direction.NORTH)).set(x, y + 1, 0, HouseFrontBlock.of(HouseFrontBlock.above(low), coat, Direction.NORTH));
    }

    /** The same in both side walls. */
    HouseShape sideWindows(int y, HouseFrontBlock.Kind low, HouseFrontBlock.Coat coat, int... rows) {
        for (int z : rows) for (int s : new int[]{-1, 1}) for (int up = 0; up <= (HouseFrontBlock.above(low) == low ? 0 : 1); up++)
            set(s * SIDE, y + up, z, HouseFrontBlock.of(up == 0 ? low : HouseFrontBlock.above(low), coat, s < 0 ? Direction.WEST : Direction.EAST));
        return this;
    }

    HouseShape small(int x, int y, HouseFrontBlock.Kind kind, HouseFrontBlock.Coat coat) { return set(x, y, 0, HouseFrontBlock.of(kind, coat, Direction.NORTH)); }

    /** A big door of two leaves, four wide and three high, its westernmost cell at x. */
    HouseShape leaves(int x, int y, HouseFrontBlock.Coat coat) {
        var k = HouseFrontBlock.Kind.values();
        int left = HouseFrontBlock.Kind.LEAF_LEFT_A0.ordinal(), right = HouseFrontBlock.Kind.LEAF_RIGHT_A0.ordinal();
        // Whoever stands before it has the east at their left hand.
        for (int up = 0; up < 3; up++) for (int in = 0; in < 2; in++) {
            set(x + 3 - in, y + up, 0, HouseFrontBlock.of(k[left + in * 3 + up], coat, Direction.NORTH));
            set(x + in, y + up, 0, HouseFrontBlock.of(k[right + in * 3 + up], coat, Direction.NORTH));
        }
        return this;
    }

    /** A roof on posts before the door, {@code out} blocks deep and {@code half} to either side. */
    HouseShape porch(int half, int out, int y, BlockState post, BlockState slab) {
        box(-half, y, -out, half, y, -1, slab.setValue(SlabBlock.TYPE, SlabType.BOTTOM));
        for (int x : new int[]{-half, half}) box(x, 0, -out, x, y - 1, -out, post);
        return this;
    }
}

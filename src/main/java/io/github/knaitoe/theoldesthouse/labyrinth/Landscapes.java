package io.github.knaitoe.theoldesthouse.labyrinth;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.WallSide;

/**
 * 0.4.28 outdoor edges. The outside scenes are islands; their edges used to be
 * invisible walls or a flat curtain of leaves. Now the land itself closes
 * them: dunes stepped too steeply to climb, a ravine before the plain's
 * unapproachable figure, apartment facades around Zampano's courtyard, and a
 * mixed forest on the barn's bank. {@link OutdoorBounds} returns anyone who
 * gets past them anyway.
 */
public final class Landscapes {
    private static final int F = LabyrinthBuilder.flags();
    private static final BlockState AIR = Blocks.AIR.defaultBlockState();

    private Landscapes() {}

    static void apply(ServerLevel level, BlockPos base, LabyrinthPlace place) {
        switch (place) {
            case PLAIN -> plain(level, base);
            case BARN_WELL -> BuildBlocks.part(level, () -> barnForest(level, base));
            default -> {}
        }
    }

    /** Smooth, continuous terrain variation in roughly [-1, 1]; no grids or stripes. */
    static double noise(int x, int z, int seed) {
        return (Math.sin(x * 0.131 + seed) * 0.35 + Math.sin(z * 0.113 + seed * 1.7) * 0.35
                + Math.sin((x + z) * 0.071 + seed * 0.3) * 0.2 + Math.sin((x - z) * 0.193 + seed * 2.1) * 0.1);
    }

    /** Where moss creeps over the floor of a wood: patches of some five to a dozen squares. Scattered singly, as grass is, squares of it lie about like doormats. */
    static boolean moss(int x, int z, int seed) {
        for (int i = -1; i <= 1; i++) for (int k = -1; k <= 1; k++) {
            int cx = Math.floorDiv(x, 11) + i, cz = Math.floorDiv(z, 11) + k, h = hash(cx, cz, seed);
            if (h % 5 > 2) continue;
            int dx = x - cx * 11 - 2 - h / 5 % 7, dz = z - cz * 11 - 2 - h / 35 % 7;
            if (dx * dx * (1 + h / 245 % 2) + dz * dz * (1 + h / 490 % 2) + hash(x, z, seed + 1) % 3 <= 5) return true;
        }
        return false;
    }

    // What each threshold leaves in patches of the noise below, reckoned over some seventy thousand squares.
    private static final double[] SHARE = {.02, .05, .1, .15, .2, .25, .3, .4, .5}, OVER = {.865, .815, .76, .714, .672, .635, .6, .534, .472};

    /**
     * Whether a spot lies in one of the patches of another ground that take up about this share of it, a fiftieth to a half. 0.4.839: no patch is
     * smaller than two squares by two. In some fifteen places bare earth, needles, moss, clay or gravel had been chosen square by square, and lay
     * scattered over the rest in single squares like doormats. ({@code salt}: a number of its own for each ground of each place.)
     */
    static boolean patch(int x, int z, double share, int salt) {
        int k = 1;
        while (k < SHARE.length - 1 && share > SHARE[k]) k++;
        double over = OVER[k - 1] + (OVER[k] - OVER[k - 1]) * (share - SHARE[k - 1]) / (SHARE[k] - SHARE[k - 1]);
        for (int a = x - 1; a <= x; a++) for (int c = z - 1; c <= z; c++)
            if (worn(a, c, salt) > over && worn(a + 1, c, salt) > over && worn(a, c + 1, salt) > over && worn(a + 1, c + 1, salt) > over) return true;
        return false;
    }

    /** A block of a crown, into open air only. 0.4.839: crowns had taken blocks out of their neighbors' trunks and, on a slope, out of the ground beside them. */
    static void leaf(ServerLevel l, BlockPos at, BlockState leaves, int flags) {
        var there = BuildBlocks.state(l, at);
        if (there.isAir() || there.is(BlockTags.LEAVES) || there.canBeReplaced() && there.getFluidState().isEmpty()) BuildBlocks.set(l, at, leaves, flags);
    }

    /**
     * 0.4.839: how many layers of loose snow the wind has left on a square, none on most of them: in drifts that rise and thin out to
     * nothing again. (Laid by chance, a square at a time, it lay about like paving slabs.) The share is how much of the ground has any.
     */
    static int snow(int x, int z, double share, int most, int salt) {
        double deep = 0;
        for (int a = x - 1; a <= x; a++) for (int c = z - 1; c <= z; c++)
            deep = Math.max(deep, Math.min(Math.min(LakeHouseShore.drift(a, c, 6, salt), LakeHouseShore.drift(a + 1, c, 6, salt)),
                    Math.min(LakeHouseShore.drift(a, c + 1, 6, salt), LakeHouseShore.drift(a + 1, c + 1, 6, salt))));
        return (int) Math.max(0, Math.min(most, 1 + Math.floor((deep - .5 - (.497 - share) / 1.535) / .077)));
    }

    private static double worn(int x, int z, int salt) { return LakeHouseShore.drift(x, z, 4, salt) + .22 * (LakeHouseShore.chance(x, z, salt + 1) - .5); }

    private static int hash(int x, int z, int seed) {
        return Math.floorMod((x * 73856093) ^ (z * 19349663) ^ (seed * 83492791), 1 << 20);
    }

    private static void set(ServerLevel l, BlockPos b, int x, int y, int z, BlockState state) { BuildBlocks.set(l, b.offset(x, y, z), state, F); }
    private static BlockState get(ServerLevel l, BlockPos b, int x, int y, int z) { return BuildBlocks.state(l, b.offset(x, y, z)); }

    private static void removeBarriers(ServerLevel l, BlockPos b, int x0, int x1, int y0, int y1, int z0, int z1) {
        for (int x = x0; x <= x1; x++) for (int y = y0; y <= y1; y++) for (int z = z0; z <= z1; z++)
            if (get(l, b, x, y, z).is(Blocks.BARRIER)) set(l, b, x, y, z, AIR);
    }

    // ------------------------------------------------------------------
    // The plain

    /** The walkable core of the plain: everything past it is dune or ravine. */
    public static final int PLAIN_HALF_WIDTH = 22, PLAIN_FAR = -64;

    static void plain(ServerLevel l, BlockPos b) {
        BuildBlocks.part(l, () -> removeBarriers(l, b, -31, 31, 0, 17, -66, 1));
        BuildBlocks.parts(l, -46, 46, 3, x -> dunes(l, b, x));
        // 0.4.287: the Sahel's red qoz rather than the Sahara's pale sand, in the same shapes (docs/PLAIN_SAHEL_0_4_287.md).
        PlainSahel.dress(l, b);
    }

    /**
     * How far the dunes' foot reaches in over the edge of the plain's open ground here, none to three blocks (0.4.839: it had run along either side as straight
     * as a curb). Not at the entry nor by the way out's door, and not beside a mound, from which one could step up.
     */
    private static int toe(int side, int z) {
        int room = Math.min(-4 - z, z + 60);
        for (int[] m : PlainSahel.MOUNDS) if (m[0] * side > 16) room = Math.min(room, Math.abs(z - m[1]) - 4);
        return Math.max(0, Math.min(room, (int) (LakeHouseShore.drift(side * 40, z, 6, 8594) * 3.99)));
    }

    /** One row of the plain's land, from beyond the figure to behind the shed. */
    private static void dunes(ServerLevel l, BlockPos b, int x) {
        BlockState sand = Blocks.SAND.defaultBlockState(), stone = Blocks.SANDSTONE.defaultBlockState();
        for (int z = -180; z <= 16; z++) {
            int ax = Math.abs(x);
            // Past the ravine the open ground runs on beyond the haze, so the figure's horizon has no edge.
            if (ax <= PLAIN_HALF_WIDTH && z < -72) {
                for (int y = -3; y <= -1; y++) set(l, b, x, y, z, y == -1 ? sand : stone);
                for (int y = 0; y <= 3; y++) if (dune(get(l, b, x, y, z)) && !(ax <= 1 && z == -93)) set(l, b, x, y, z, AIR);
                continue;
            }
            boolean core = ax <= PLAIN_HALF_WIDTH && z >= PLAIN_FAR && z <= 0;
            boolean shed = ax <= 8 && z >= 1 && z <= 10;
            int toe = toe(x < 0 ? -1 : 1, z);
            if (core && ax > PLAIN_HALF_WIDTH - toe) {
                set(l, b, x, 0, z, stone);
                set(l, b, x, 1, z, sand);
            }
            if (core || shed) continue;
            // A ravine across the far end, before the figure's ground, as wide as the walkable core.
            if (ax <= PLAIN_HALF_WIDTH && z < PLAIN_FAR) {
                if (z >= -68) {
                    for (int y = -4; y <= 3; y++) set(l, b, x, y, z, AIR);
                    for (int y = -6; y <= -5; y++) set(l, b, x, y, z, y == -5 ? sand : stone);
                    if (hash(x, z, 5) % 9 == 0) set(l, b, x, -4, z, Blocks.DEAD_BUSH.defaultBlockState());
                } else {
                    for (int y = -6; y <= -1; y++) set(l, b, x, y, z, y == -1 ? sand : stone);
                    for (int y = 0; y <= 3; y++) if (dune(get(l, b, x, y, z))) set(l, b, x, y, z, AIR);
                }
                continue;
            }
            int d = Math.max(Math.max(ax - PLAIN_HALF_WIDTH, 0), ax <= 8 ? z - 10 : Math.max(z, 0));
            if (z < PLAIN_FAR) d = Math.max(d, 1);
            // Dunes climb to a crest and fall away again past it; every rise is two blocks or more.
            // 0.4.839: each terrace wanders in and out by itself. They had followed the edge in parallel, like the seats of an arena.
            double rise = Math.min(d, 46 - ax + 6) * 0.9 + 1.5 + noise(x, z, 11) * 1.6 + (LakeHouseShore.drift(x, z, 9, 8594) - .5) * 7 * Math.min(1, (d - 1) / 4.0);
            int h = Math.max(0, Math.min(12, (int) Math.round(rise)));
            h = (h / 2) * 2;
            if (d >= 2 || toe > 0) h = Math.max(h, 2);
            for (int y = -3; y < h; y++) set(l, b, x, y, z, y == h - 1 ? sand : stone);
            for (int y = Math.max(h, -1); y <= 8; y++) {
                var st = get(l, b, x, y, z);
                if (y < h) continue;
                if (dune(st)) set(l, b, x, y, z, AIR);
            }
            if (h > 0 && hash(x, z, 3) % 23 == 0 && get(l, b, x, h, z).isAir()) set(l, b, x, h, z, Blocks.DEAD_BUSH.defaultBlockState());
        }
    }

    private static boolean dune(BlockState st) {
        return st.is(Blocks.SANDSTONE) || st.is(Blocks.SAND) || st.is(Blocks.SANDSTONE_SLAB) || st.is(Blocks.DEAD_BUSH)
                || st.is(Blocks.SMOOTH_SANDSTONE) || st.is(Blocks.BARRIER)
                || st.is(Blocks.RED_SANDSTONE) || st.is(Blocks.RED_SAND) || st.is(Blocks.RED_SANDSTONE_SLAB) || st.is(Blocks.SMOOTH_RED_SANDSTONE);
    }

    // ------------------------------------------------------------------
    // The barn's bank

    /** How far into the barn's earth bank a column lies (0 or less inside the farm). */
    public static int barnEdge(int x, int z) { return Math.max(Math.abs(x) - 15, Math.max(-z - 37, z + 1)); }

    /** Replaces the old leaf curtain and the evenly spaced spruces with a mixed wood on the same bank. */
    static void barnForest(ServerLevel l, BlockPos b) { barnForest(l, b, true); }

    /** @param farmTrees whether the old farm's evenly spaced spruces inside it become trees; the farm built whole (0.4.164) plants none there. */
    static void barnForest(ServerLevel l, BlockPos b, boolean farmTrees) {
        for (int x = -23; x <= 23; x++) for (int z = -45; z <= 4; z++) {
            if (barnEdge(x, z) < 1 || (Math.abs(x) < 4 && z >= -1)) continue;
            for (int y = 0; y <= 12; y++) {
                var st = get(l, b, x, y, z);
                if (st.getBlock() instanceof LeavesBlock || st.is(Blocks.SPRUCE_LOG) || st.is(Blocks.OAK_LOG) || st.is(Blocks.BIRCH_LOG)
                        || st.is(Blocks.SHORT_GRASS) || st.is(Blocks.FERN)) set(l, b, x, y, z, AIR);
            }
        }
        // The well's cube-crowned spruces inside the farm become real trees where they stood.
        if (farmTrees) for (int z = -4; z >= -33; z -= 6) for (int column : new int[]{-13, 16}) {
            for (int x = column - 1; x <= column + 1; x++) for (int dz = -1; dz <= 1; dz++) for (int y = 0; y <= 8; y++) {
                var st = get(l, b, x, y, z + dz);
                if (st.getBlock() instanceof LeavesBlock || st.is(Blocks.SPRUCE_LOG)) set(l, b, x, y, z + dz, AIR);
            }
            int seed = hash(column, z, 23);
            tree(l, b, column, z, seed % 3, 5 + seed % 3, (seed >> 2) % 3 - 1, 0);
        }
        // Two loose rows: smaller trees at the foot of the bank, taller ones behind them.
        for (int side : new int[]{-1, 1}) {
            for (int z = 1; z > -44; ) {
                int seed = hash(z, side, 17);
                // 0.4.839: each tree's kind, its height and the step to the next come from different ends of the number. All three had gone by
                // its last two binary places, so every spruce was as tall as every other and the rows repeated.
                tree(l, b, side * (17 + seed % 3), z, (seed >> 7) % 4, 4 + (seed >> 10) % 4, (seed >> 3) % 3 - 1, 0);
                tree(l, b, side * (21 + (seed >> 2) % 2), z - 2, (seed >> 15) % 3, 7 + (seed >> 4) % 4, 0, (seed >> 6) % 3 - 1);
                z -= 4 + (seed >> 13) % 4;
            }
        }
        for (int x = -20; x <= 20; ) {
            int seed = hash(x, 0, 29);
            tree(l, b, x, -39 - seed % 2, (seed >> 7) % 4, 5 + (seed >> 10) % 4, (seed >> 3) % 3 - 1, 0);
            tree(l, b, x + 2, -43, (seed >> 15) % 3, 8 + (seed >> 4) % 3, 0, 0);
            x += 5 + (seed >> 13) % 4;
        }
        // Undergrowth on the bank's open ground.
        for (int x = -23; x <= 23; x++) for (int z = -45; z <= 4; z++) {
            if (barnEdge(x, z) < 1 || (Math.abs(x) < 4 && z >= -1) || hash(x, z, 41) % 5 != 0) continue;
            int ground = ground(l, b, x, z);
            if (ground == Integer.MIN_VALUE || !get(l, b, x, ground + 1, z).isAir()) continue;
            set(l, b, x, ground + 1, z, (hash(x, z, 43) % 3 == 0 ? Blocks.FERN : Blocks.SHORT_GRASS).defaultBlockState());
        }
    }

    private static int ground(ServerLevel l, BlockPos b, int x, int z) {
        for (int y = 10; y >= -3; y--) {
            var s = get(l, b, x, y, z);
            if (s.is(Blocks.PODZOL) || s.is(Blocks.DIRT) || s.is(Blocks.COARSE_DIRT) || s.is(Blocks.GRASS_BLOCK)) return y;
            if (!s.isAir()) return Integer.MIN_VALUE;
        }
        return Integer.MIN_VALUE;
    }

    /** One tree: spruce, oak, birch or a dead snag, with its own height and lean, into open air only. */
    static void tree(ServerLevel l, BlockPos b, int x, int z, int type, int height, int leanX, int leanZ) {
        int ground = ground(l, b, x, z);
        if (ground == Integer.MIN_VALUE) return;
        Block log = type == 2 ? Blocks.BIRCH_LOG : type == 1 ? Blocks.OAK_LOG : Blocks.SPRUCE_LOG;
        Block leaves = type == 2 ? Blocks.BIRCH_LEAVES : type == 1 ? Blocks.OAK_LEAVES : Blocks.SPRUCE_LEAVES;
        for (int y = 1; y <= height; y++) {
            int dx = y > height / 2 ? leanX : 0, dz = y > height / 2 ? leanZ : 0;
            if (get(l, b, x + dx, ground + y, z + dz).isAir()) set(l, b, x + dx, ground + y, z + dz, log.defaultBlockState());
        }
        if (type == 3) {
            // 0.4.827: the branch grows out of the trunk's leaning upper half and is joined to it; it had hung beside a leaning trunk.
            int bx = x + leanX + 1, bz = z + leanZ;
            if (get(l, b, bx, ground + height - 1, bz).isAir()) set(l, b, bx, ground + height - 1, bz, Blocks.SPRUCE_FENCE.defaultBlockState().setValue(FenceBlock.WEST, true));
            return;
        }
        int low = type == 0 ? height / 2 : height - 3;
        for (int y = low; y <= height + 1; y++) {
            int radius = type == 0 ? Math.max(0, (height + 1 - y) / 2) : y == height + 1 ? 1 : 2 + (type == 1 && y == height - 1 ? 1 : 0);
            for (int dx = -radius; dx <= radius; dx++) for (int dz = -radius; dz <= radius; dz++) {
                if (dx * dx + dz * dz > radius * radius + 1 || Math.floorMod(dx * 31 + dz * 17 + y * 7 + x, 11) == 0) continue;
                int px = x + leanX + dx, pz = z + leanZ + dz, py = ground + y;
                if (get(l, b, px, py, pz).isAir())
                    set(l, b, px, py, pz, leaves.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true));
            }
        }
    }
}

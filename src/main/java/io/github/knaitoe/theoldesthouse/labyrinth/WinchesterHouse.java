package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.HouseBlocks;
import io.github.knaitoe.theoldesthouse.house.HouseWriting;
import io.github.knaitoe.theoldesthouse.house.HouseholdFurnitureBlock;
import io.github.knaitoe.theoldesthouse.house.SceneDetailBlock;
import io.github.knaitoe.theoldesthouse.labyrinth.WinchesterFittingBlock.Kind;
import io.github.knaitoe.theoldesthouse.network.HouseFadePayload;
import io.github.knaitoe.theoldesthouse.network.HousePackets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import javax.annotation.Nullable;

/**
 * The Winchester house, rebuilt whole (0.4.201; the owner agreed every change in docs/OWNER_NOTES_0_4_201.md). A warren of
 * small rooms on two floors and mismatched levels: the entrance hall with the clock and the construction ledger, a raised
 * parlour whose chimney stops short of the ceiling, a dining room, a spine of doors that open onto walls, a narrow passage to
 * the Blue Room, and the upper ledger at the back of the house, over the carpenters' open court.
 *
 * <p>The night runs on the séance. In a robe, the bell on the Blue Room's table starts the hall clock striking thirteen, a
 * stroke every seven seconds, and gives the reader tonight's plan. The way up is through the house's own mistakes, and the
 * carpenters build each piece of it only where no one is looking, hammering where they will work next: the wall behind the
 * door with the brass 13 comes down; a stair of seven short flights doubles back on itself for half a block a turn and ends
 * in the ceiling, until a hatch is cut there; upstairs the room with its floor taken up is crossed on the joists and the
 * window in the floor; the door that opens on nothing opens over the court, and boards are laid out ahead to the last room.
 * What nobody needs any more they close again behind them. Whoever is not in the last room at the thirteenth stroke has a
 * room built round them and wakes by the front door. In the last room the upper ledger names a room for every kind of
 * creature the reader has killed in their own world, and the last line is the reader's name.
 */
public final class WinchesterHouse {
    private static final int F = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
    static final String STATE = "winchester_0201";
    static final LabyrinthPlace PLACE = LabyrinthPlace.WINCHESTER;
    /**
     * The hall clock, two blocks tall, back to the hall's east wall; the construction ledger on its console against the west
     * wall. 0.4.220 (owner: "pushed against the wall", "random small dresser"): the clock stood a block out from the wall, and
     * the ledger stood on a bedside table in the middle of the hall.
     */
    public static final BlockPos CLOCK = new BlockPos(6, 0, -7), SOURCE = new BlockPos(-6, 1, -9);
    /** The upper ledger on its desk in the last room, and where its reader stands to have reached it. */
    public static final BlockPos ENDING = new BlockPos(22, 8, -70);
    /** The door with the brass 13, in the spine's north wall; the Blue Room's door at the end of the passage. */
    public static final BlockPos DOOR13 = new BlockPos(-28, 0, -17), SEANCE_DOOR = new BlockPos(0, 0, -44);
    /** The séance table with its bell, and its one chair. */
    public static final BlockPos TABLE = new BlockPos(0, 0, -52), CHAIR = new BlockPos(0, 0, -54);
    /** The middle of the window in the floor of the room with its floor taken up. */
    public static final BlockPos FLOOR_WINDOW = new BlockPos(0, 6, -26);
    /** The door that opens on nothing, high in the court's west wall; the last room's door across the court. */
    public static final BlockPos NOTHING_DOOR = new BlockPos(14, 7, -26), LEDGER_DOOR = new BlockPos(22, 7, -59);
    /**
     * The stair's last steps go into the ceiling: the three cells over them, and the step in the floor above. 0.4.850: the first of the three had stayed shut, and nobody, upright or stooped, got past its edge: the last
     * room and its ledger could not be reached (docs/HATCHES_0_4_850.md).
     */
    public static final BlockPos HATCH_FOOT = new BlockPos(-16, 6, -32), HATCH_A = new BlockPos(-16, 6, -33), HATCH_B = new BlockPos(-16, 6, -34), TOP_STEP = new BlockPos(-16, 6, -35);
    /** Where a reader the carpenters closed in wakes. */
    public static final BlockPos WAKE = new BlockPos(0, 0, -3);
    public static final int STRIKES = 13, STRIKE_EVERY = 140, LANES = 7;
    /** 0.4.830: how many share the house, and its one night. */
    public static final int PARTY = 4;
    /** 0.4.830: in a reader's own record, the names of whoever was in the last room with them (CoopAccounts). */
    static final String WITH = "With0830";
    private static final String RUNG = "The bell rings once. Far off in the house, the clock begins to strike.";
    /** The pieces of the way up, in order. */
    public enum Stage { DOOR13, HATCH, BOARDS1, BOARDS2, BOARDS3 }
    private static final String[] ROOMS = {"The parlor", "The dining room", "The sewing room", "The storeroom", "The Blue Room",
            "The room above the stair", "The room with its floor up", "The carpenters' shop", "The hall", "The stair that ends",
            "The court", "The room with no door", "The thirteenth room"};

    private WinchesterHouse() {}

    // ------------------------------------------------------------------------------------------------ building
    private static void set(ServerLevel l, BlockPos b, int x, int y, int z, BlockState s) { BuildBlocks.set(l, b.offset(x, y, z), s, F); }
    private static void fill(ServerLevel l, BlockPos b, int x0, int y0, int z0, int x1, int y1, int z1, BlockState s) {
        for (int x = Math.min(x0, x1); x <= Math.max(x0, x1); x++) for (int y = Math.min(y0, y1); y <= Math.max(y0, y1); y++)
            for (int z = Math.min(z0, z1); z <= Math.max(z0, z1); z++) set(l, b, x, y, z, s);
    }
    private static void fit(ServerLevel l, BlockPos b, BlockPos at, Kind k, Direction f) { BuildBlocks.set(l, b.offset(at), WinchesterFittingBlock.of(k, f), F); }
    private static void furniture(ServerLevel l, BlockPos b, int x, int y, int z, HouseholdFurnitureBlock.Kind k, Direction f) { set(l, b, x, y, z, HouseholdFurnitureBlock.state(k, f)); }
    private static void detail(ServerLevel l, BlockPos b, int x, int y, int z, SceneDetailBlock.Kind k, Direction f) { set(l, b, x, y, z, SceneDetailBlock.state(k, f)); }
    private static void light(ServerLevel l, BlockPos b, int x, int y, int z, int level) { set(l, b, x, y, z, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, level)); }
    private static BlockState paper() { return LiteraryRegistry.WINCHESTER_WALLPAPER.get().defaultBlockState(); }
    private static BlockState parquet() { return LiteraryRegistry.WINCHESTER_PARQUET.get().defaultBlockState(); }
    private static BlockState boards() { return Blocks.DARK_OAK_PLANKS.defaultBlockState(); }
    /**
     * A room: air from y0 to y1 over a parquet floor at y0-1, under a coffered ceiling at y1+1. 0.4.220: the rooms were cut out
     * of a block of wallpaper, so every ceiling was papered. The ceiling goes only where the paper still is (a room cut later
     * through it, or a floor laid over it, keeps what it put there).
     */
    private static void room(ServerLevel l, BlockPos b, int x0, int x1, int z0, int z1, int y0, int y1) {
        fill(l, b, x0, y0, z0, x1, y1, z1, Blocks.AIR.defaultBlockState());fill(l, b, x0, y0 - 1, z0, x1, y0 - 1, z1, parquet());
        ceiling(l, b, x0, x1, z0, z1, y1 + 1);
    }
    private static void ceiling(ServerLevel l, BlockPos b, int x0, int x1, int z0, int z1, int y) {
        var ceiling = LiteraryRegistry.WINCHESTER_CEILING.get().defaultBlockState();
        for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++)
            if (BuildBlocks.state(l, b.offset(x, y, z)).is(LiteraryRegistry.WINCHESTER_WALLPAPER.get())) set(l, b, x, y, z, ceiling);
    }
    /** A Persian rug laid from (x0, z0) to (x1, z1): the field inside, the border round its edge. */
    private static void rug(ServerLevel l, BlockPos b, int x0, int x1, int z0, int z1, int y) {
        for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) {
            Kind k = x == x0 || x == x1 || z == z0 || z == z1 ? Kind.RUNNER_EDGE : Kind.RUG_PERSIAN;
            // The edge piece's border is on its west side when it faces north; turned, it lies along the rug's outside.
            Direction f = x == x0 ? Direction.NORTH : x == x1 ? Direction.SOUTH : z == z0 ? Direction.EAST : z == z1 ? Direction.WEST : Direction.NORTH;
            fit(l, b, new BlockPos(x, y, z), k, f);
        }
    }
    private static void door(ServerLevel l, BlockPos b, int x, int y, int z, Direction facing) { NovelRooms.door(l, b.offset(x, y, z), facing, Blocks.DARK_OAK_DOOR, false);LabyrinthBuilder.sill(l, b.offset(x, y, z), facing); }

    /** The lane of the switchback stair: its x, the block its slabs sit in, and whether they sit in the top half. */
    public static int laneX(int k) { return -28 + 2 * k; }
    public static int laneY(int k) { return k / 2; }
    public static boolean laneTop(int k) { return k % 2 == 1; }
    /** The height a reader stands at on a lane. */
    public static double laneFloor(int k) { return laneY(k) + (laneTop(k) ? 1 : .5); }
    private static BlockState slab(int k) { return Blocks.OAK_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, laneTop(k) ? SlabType.TOP : SlabType.BOTTOM); }

    public static void build(ServerLevel l, BlockPos b) {
        BlockState paper = paper(), blue = LiteraryRegistry.WINCHESTER_SEANCE_PAPER.get().defaultBlockState(), glass = LiteraryRegistry.WINCHESTER_LEADED_GLASS.get().defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState(), planks = boards();
        // Everything inside the walls begins as wall; the rooms are cut out of it.
        fill(l, b, -29, 0, -76, 29, 14, -1, paper);

        // ---- the ground floor
        room(l, b, -6, 6, -12, -1, 0, 5);                                   // the entrance hall
        room(l, b, -29, -8, -12, -1, 1, 5);                                 // the parlour, a step up
        // 0.4.202 (owner: "you've again placed stairs in a way players can't move past"): the half step stands in the hall,
        // before the door, and the door is hung at the parlour's height. A step just inside a doorway lifts the reader's head
        // into its lintel while they are still under it, so nobody could climb it.
        set(l, b, -6, 0, -6, Blocks.OAK_SLAB.defaultBlockState());          // the half step up to it
        room(l, b, 8, 29, -12, -1, 0, 5);                                   // the dining room
        room(l, b, -29, 29, -16, -14, 0, 4);                                // the spine
        room(l, b, -1, 1, -43, -18, 0, 5);                                  // the passage, open to the room above
        room(l, b, -13, -3, -35, -19, 1, 5);                                // the sewing room, a step up, open above
        room(l, b, 3, 13, -35, -19, 0, 5);                                  // the storeroom, open above
        room(l, b, -8, 8, -58, -45, 0, 5);                                  // the Blue Room
        room(l, b, 15, 29, -58, -18, 0, 11);                                // the carpenters' court, open to the roof
        fill(l, b, 15, -1, -58, 29, -1, -18, Blocks.HAY_BLOCK.defaultBlockState());
        door(l, b, 0, 0, -13, Direction.SOUTH);door(l, b, -7, 1, -6, Direction.EAST);door(l, b, 7, 0, -6, Direction.WEST);
        door(l, b, DOOR13.getX(), 0, DOOR13.getZ(), Direction.SOUTH);fit(l, b, new BlockPos(-27, 1, -16), Kind.PLAQUE, Direction.SOUTH);
        door(l, b, 0, 0, -17, Direction.SOUTH);door(l, b, 22, 0, -17, Direction.SOUTH);
        // Doors onto wall: one off the spine, one in the dining room's far wall.
        door(l, b, 14, 0, -17, Direction.SOUTH);door(l, b, 30, 0, -6, Direction.WEST);fill(l, b, 31, 0, -6, 31, 1, -6, paper);
        door(l, b, -2, 1, -27, Direction.EAST);set(l, b, -1, 0, -27, Blocks.OAK_SLAB.defaultBlockState());door(l, b, 2, 0, -27, Direction.WEST);
        door(l, b, SEANCE_DOOR.getX(), 0, SEANCE_DOOR.getZ(), Direction.SOUTH);

        // ---- the stair of seven short flights: one-wide lanes between walls, each half a block above the last at its turn
        for (int k = 0; k < LANES; k++) {
            int x = laneX(k);
            for (int z = -31; z <= -19; z++) { set(l, b, x, laneY(k), z, slab(k));fill(l, b, x, laneY(k) + 1, z, x, 5, z, air); }
        }
        for (int k = 0; k < LANES - 1; k++) {
            // Even lanes turn at the north end, odd lanes at the south end.
            int z = k % 2 == 0 ? -32 : -18, x = laneX(k);
            set(l, b, x, laneY(k), z, slab(k));fill(l, b, x, laneY(k) + 1, z, x, 5, z, air);
            for (int dx = 1; dx <= 2; dx++) { set(l, b, x + dx, laneY(k + 1), z, slab(k + 1));fill(l, b, x + dx, laneY(k + 1) + 1, z, x + dx, 5, z, air); }
        }
        // The last lane climbs on into the ceiling.
        BlockState up = Blocks.DARK_OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH);
        set(l, b, -16, 3, -32, up);fill(l, b, -16, 4, -32, -16, 5, -32, air);
        set(l, b, -16, 4, -33, up);set(l, b, -16, 5, -33, air);
        set(l, b, -16, 5, -34, up);
        light(l, b, -22, 4, -25, 7);light(l, b, -18, 4, -20, 7);

        // ---- upstairs: the room above the stair, the room with its floor up, and the last room
        room(l, b, -29, -15, -36, -18, 7, 11);
        door(l, b, -14, 7, -26, Direction.EAST);
        fill(l, b, -13, 6, -36, 13, 11, -18, air);ceiling(l, b, -13, 13, -36, -18, 12);
        for (int z = -36; z <= -18; z++) { set(l, b, -13, 6, z, planks);set(l, b, 13, 6, z, planks); }
        for (int x = -13; x <= 13; x++) { set(l, b, x, 6, -36, planks);set(l, b, x, 6, -18, planks); }
        for (int z : new int[]{-20, -23, -26, -29, -32, -35}) for (int x = -12; x <= 12; x++)
            set(l, b, x, 6, z, Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X));
        // The window in the floor, where the middle of the joist is missing.
        fill(l, b, -3, 6, -27, 3, 6, -25, glass);
        door(l, b, NOTHING_DOOR.getX(), NOTHING_DOOR.getY(), NOTHING_DOOR.getZ(), Direction.WEST);
        room(l, b, 15, 29, -76, -60, 7, 11);
        door(l, b, LEDGER_DOOR.getX(), LEDGER_DOOR.getY(), LEDGER_DOOR.getZ(), Direction.NORTH);
        // A glazed roof over the court, so the boards are seen against the light.
        fill(l, b, 16, 12, -57, 28, 12, -19, glass);

        // ---- the period rooms
        // The hall: the clock against the east wall, the ledger's console against the west, the hall stand by the front door with
        // a fern across from it, a Persian runner, sconces either side and the lantern overhead.
        fit(l, b, CLOCK, Kind.CLOCK, Direction.WEST);fit(l, b, CLOCK.above(), Kind.CLOCK_TOP, Direction.WEST);
        fit(l, b, SOURCE.below(), Kind.CONSOLE, Direction.EAST);
        fit(l, b, new BlockPos(-6, 0, -2), Kind.HALL_STAND, Direction.EAST);fit(l, b, new BlockPos(-6, 1, -2), Kind.HALL_STAND_TOP, Direction.EAST);
        fit(l, b, new BlockPos(6, 0, -2), Kind.FERN_STAND, Direction.WEST);
        fit(l, b, new BlockPos(-6, 2, -4), Kind.SCONCE, Direction.EAST);fit(l, b, new BlockPos(6, 2, -4), Kind.SCONCE, Direction.WEST);
        // The runner stops short of the doormat, where every reader comes in (and the walled wake).
        for (int z = -11; z <= -5; z++) { fit(l, b, new BlockPos(-1, 0, z), Kind.RUNNER_EDGE, Direction.NORTH);fit(l, b, new BlockPos(0, 0, z), Kind.RUNNER_MID, Direction.NORTH);fit(l, b, new BlockPos(1, 0, z), Kind.RUNNER_EDGE, Direction.SOUTH); }
        set(l, b, 0, 5, -6, Blocks.CHAIN.defaultBlockState());set(l, b, 0, 4, -6, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
        // The parlour: its chimney rises from the hearth and stops short of the ceiling; a spider-web window; a window onto wallpaper.
        fill(l, b, -19, 1, -12, -17, 4, -12, Blocks.BRICKS.defaultBlockState());set(l, b, -18, 1, -12, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, false));
        fill(l, b, -19, 4, -11, -17, 4, -11, Blocks.BRICK_SLAB.defaultBlockState());
        fit(l, b, new BlockPos(-29, 2, -6), Kind.SPIDER_WINDOW, Direction.EAST);fit(l, b, new BlockPos(-29, 3, -6), Kind.SPIDER_WINDOW, Direction.EAST);
        fill(l, b, -30, 2, -3, -30, 3, -2, glass);fill(l, b, -31, 2, -3, -31, 3, -2, paper);
        // 0.4.220 (owner: "review the furniture placement"): the parlour is sat round its hearth. A rug before it, the settee
        // facing it across the rug with a lamp table at its end, a wing chair either side; the upright piano against the south
        // wall with its chair; a reading corner under the spider-web window; ferns in the corners; sconces either side of the
        // chimney breast.
        rug(l, b, -20, -16, -11, -8, 1);
        fit(l, b, new BlockPos(-19, 1, -7), Kind.SETTEE_L, Direction.NORTH);fit(l, b, new BlockPos(-18, 1, -7), Kind.SETTEE_R, Direction.NORTH);
        fit(l, b, new BlockPos(-20, 1, -7), Kind.LAMP_TABLE, Direction.NORTH);
        fit(l, b, new BlockPos(-21, 1, -10), Kind.WING_CHAIR, Direction.EAST);fit(l, b, new BlockPos(-15, 1, -10), Kind.WING_CHAIR, Direction.WEST);
        fit(l, b, new BlockPos(-12, 1, -1), Kind.PIANO_L, Direction.NORTH);fit(l, b, new BlockPos(-11, 1, -1), Kind.PIANO_R, Direction.NORTH);
        fit(l, b, new BlockPos(-12, 1, -2), Kind.DINING_CHAIR, Direction.SOUTH);
        fit(l, b, new BlockPos(-27, 1, -6), Kind.WING_CHAIR, Direction.EAST);fit(l, b, new BlockPos(-27, 1, -7), Kind.LAMP_TABLE, Direction.EAST);
        fit(l, b, new BlockPos(-28, 1, -11), Kind.FERN_STAND, Direction.SOUTH);fit(l, b, new BlockPos(-9, 1, -11), Kind.FERN_STAND, Direction.SOUTH);
        fit(l, b, new BlockPos(-22, 3, -12), Kind.SCONCE, Direction.SOUTH);fit(l, b, new BlockPos(-14, 3, -12), Kind.SCONCE, Direction.SOUTH);
        light(l, b, -18, 5, -6, 10);
        // The dining room: one long table (two ends, its pedestal in the middle, a lace runner and two candelabra), ten chairs
        // set to it, and the mirrored buffet against the north wall between two sconces. 0.4.220: it was nine writing desks in a
        // row, cane chairs, and a chest of drawers by itself in the middle of the floor.
        fit(l, b, new BlockPos(14, 0, -6), Kind.TABLE_END, Direction.NORTH);fit(l, b, new BlockPos(22, 0, -6), Kind.TABLE_END, Direction.SOUTH);
        for (int x = 15; x <= 21; x++) fit(l, b, new BlockPos(x, 0, -6), x == 18 ? Kind.TABLE_PEDESTAL : Kind.TABLE_MID, Direction.NORTH);
        for (int x = 15; x <= 21; x += 2) { fit(l, b, new BlockPos(x, 0, -7), Kind.DINING_CHAIR, Direction.SOUTH);fit(l, b, new BlockPos(x, 0, -5), Kind.DINING_CHAIR, Direction.NORTH); }
        fit(l, b, new BlockPos(13, 0, -6), Kind.DINING_CHAIR, Direction.EAST);fit(l, b, new BlockPos(23, 0, -6), Kind.DINING_CHAIR, Direction.WEST);
        fit(l, b, new BlockPos(16, 1, -6), Kind.CANDELABRA, Direction.NORTH);fit(l, b, new BlockPos(20, 1, -6), Kind.CANDELABRA, Direction.NORTH);
        fit(l, b, new BlockPos(17, 0, -12), Kind.BUFFET_R, Direction.SOUTH);fit(l, b, new BlockPos(18, 0, -12), Kind.BUFFET_L, Direction.SOUTH);
        fit(l, b, new BlockPos(15, 2, -12), Kind.SCONCE, Direction.SOUTH);fit(l, b, new BlockPos(20, 2, -12), Kind.SCONCE, Direction.SOUTH);
        fit(l, b, new BlockPos(9, 0, -12), Kind.FERN_STAND, Direction.SOUTH);fit(l, b, new BlockPos(28, 0, -12), Kind.FERN_STAND, Direction.SOUTH);
        light(l, b, 18, 5, -6, 10);
        // The spine, the passage, the sewing room and the storeroom.
        // A narrow runner the length of the spine and down the passage, sconces along the spine between its doors.
        for (int x = -24; x <= 24; x += 12) light(l, b, x, 4, -15, 8);
        for (int x = -27; x <= 27; x++) fit(l, b, new BlockPos(x, 0, -15), Kind.RUNNER_NARROW, Direction.EAST);
        for (int x : new int[]{-18, -6, 6, 18}) fit(l, b, new BlockPos(x, 2, -16), Kind.SCONCE, Direction.SOUTH);
        for (int z = -42; z <= -18; z++) fit(l, b, new BlockPos(0, 0, z), Kind.RUNNER_NARROW, Direction.NORTH);
        light(l, b, 0, 4, -30, 6);
        // The sewing room: her writing desk and its chair, the treadle machine against the west wall with a chair at it, the dress
        // form beside it, a crate of cloth.
        furniture(l, b, -8, 1, -30, HouseholdFurnitureBlock.Kind.READING_DESK, Direction.SOUTH);fit(l, b, new BlockPos(-8, 1, -29), Kind.DINING_CHAIR, Direction.NORTH);
        fit(l, b, new BlockPos(-13, 1, -24), Kind.SEWING_MACHINE, Direction.EAST);fit(l, b, new BlockPos(-12, 1, -24), Kind.DINING_CHAIR, Direction.WEST);
        fit(l, b, new BlockPos(-13, 1, -21), Kind.DRESS_FORM, Direction.EAST);
        detail(l, b, -12, 1, -34, SceneDetailBlock.Kind.CRATE, Direction.SOUTH);detail(l, b, -11, 1, -34, SceneDetailBlock.Kind.BLANKET, Direction.SOUTH);light(l, b, -8, 4, -25, 7);
        // The storeroom keeps what she bought and never used: doors that open on nothing yet, leaning along one wall, and leaded
        // windows still in their crate slats along the other; a tidy row of crates; the lumber stacked under the far wall.
        for (int z : new int[]{-20, -21, -22, -24, -25}) fit(l, b, new BlockPos(13, 0, z), Kind.SPARE_DOOR, Direction.WEST);
        for (int z : new int[]{-21, -22, -23, -30, -31}) fit(l, b, new BlockPos(3, 0, z), Kind.SPARE_WINDOW, Direction.EAST);
        for (int x : new int[]{4, 5, 6, 10, 11}) detail(l, b, x, 0, -35, SceneDetailBlock.Kind.CRATE, Direction.SOUTH);
        for (int x = 7; x <= 9; x++) fit(l, b, new BlockPos(x, 0, -35), Kind.LUMBER, Direction.EAST);light(l, b, 8, 4, -27, 7);
        // The Blue Room: blue paper all round, the table with its bell, one chair, thirteen robes on their hooks, a dim light.
        for (int y = 0; y <= 5; y++) {
            for (int z = -59; z <= -44; z++) { set(l, b, -9, y, z, blue);set(l, b, 9, y, z, blue); }
            for (int x = -9; x <= 9; x++) { set(l, b, x, y, -59, blue);if (x != 0 || y > 1) set(l, b, x, y, -44, blue); }
        }
        // 0.4.845: blue on its own side only. The red passage had ended in the blue of the room behind its door.
        PartyWalls.paper(l, b, List.of(PartyWalls.room(-1, 0, -43, 1, 5, -18, paper), PartyWalls.room(-8, 0, -58, 8, 5, -45, blue)));
        fit(l, b, TABLE, Kind.SEANCE_TABLE, Direction.SOUTH);fit(l, b, CHAIR, Kind.SEANCE_CHAIR, Direction.SOUTH);
        for (int z : new int[]{-47, -49, -51, -53, -55}) { detail(l, b, -8, 2, z, SceneDetailBlock.Kind.COAT, Direction.EAST);detail(l, b, 8, 2, z, SceneDetailBlock.Kind.COAT, Direction.WEST); }
        for (int x : new int[]{-2, 0, 2}) detail(l, b, x, 2, -58, SceneDetailBlock.Kind.COAT, Direction.SOUTH);
        light(l, b, 0, 4, -52, 6);fit(l, b, new BlockPos(1, 1, -45), Kind.PLAQUE, Direction.NORTH);
        // The court: the carpenters' sawhorse, lumber and nails on the hay.
        // 0.4.202: the court reads as their yard. A partition going up across its back with no room on either side of it, the
        // bench against the west wall with its plane and saw, the sawhorse with a board half cut, the lumber stacked by the east
        // wall, the nail keg, and shavings round where they work. The straw under the boards stays clear for whoever falls.
        fit(l, b, new BlockPos(18, 0, -40), Kind.SAWHORSE, Direction.NORTH);fit(l, b, new BlockPos(18, 0, -46), Kind.NAIL_KEG, Direction.SOUTH);
        for (int z : new int[]{-35, -36}) fit(l, b, new BlockPos(15, 0, z), Kind.WORKBENCH, Direction.EAST);
        for (int z = -44; z >= -47; z--) fit(l, b, new BlockPos(28, 0, z), Kind.LUMBER, Direction.WEST);
        for (int x = 25; x <= 29; x++) fit(l, b, new BlockPos(x, 0, -52), Kind.STUDS, Direction.NORTH);
        for (int[] c : new int[][]{{16, -35}, {16, -36}, {16, -34}, {17, -39}, {17, -40}, {19, -40}, {18, -41}, {19, -41}, {17, -41}, {26, -51}, {27, -51}, {28, -51}, {27, -53}})
            fit(l, b, new BlockPos(c[0], 0, c[1]), Kind.SAWDUST, Direction.NORTH);
        light(l, b, 22, 10, -38, 11);
        // Upstairs: the room above the stair kept as a lumber room; the floored edges of the next; the last room's desk and shelves.
        for (int[] c : new int[][]{{-28, -19}, {-27, -19}, {-28, -20}, {-20, -36}, {-19, -36}}) detail(l, b, c[0], 7, c[1], SceneDetailBlock.Kind.CRATE, Direction.SOUTH);
        light(l, b, -22, 10, -27, 8);light(l, b, 0, 10, -27, 9);
        furniture(l, b, ENDING.getX(), ENDING.getY() - 1, ENDING.getZ(), HouseholdFurnitureBlock.Kind.WALNUT_DESK, Direction.SOUTH);
        fit(l, b, new BlockPos(ENDING.getX(), ENDING.getY() - 1, ENDING.getZ() + 1), Kind.DINING_CHAIR, Direction.NORTH);
        for (int x = 16; x <= 28; x++) if (Math.abs(x - 22) > 1) fill(l, b, x, 7, -76, x, 9, -76, Blocks.BOOKSHELF.defaultBlockState());
        light(l, b, 22, 10, -68, 10);

        for (var stage : Stage.values()) unbuild(l, b, stage);
    }

    // ------------------------------------------------------------------------------------------------ the way up
    /** The cells each piece of the way up takes. */
    static List<BlockPos> cells(Stage s) {
        var out = new ArrayList<BlockPos>();
        switch (s) {
            case DOOR13 -> { for (int y = 0; y <= 2; y++) out.add(new BlockPos(-28, y, -18)); }
            case HATCH -> { out.add(HATCH_FOOT);out.add(HATCH_A);out.add(HATCH_B);out.add(TOP_STEP); }
            case BOARDS1 -> { for (int x = 15; x <= 23; x++) for (int z = -27; z <= -26; z++) out.add(new BlockPos(x, 6, z)); }
            case BOARDS2 -> { for (int z = -42; z <= -28; z++) for (int x = 22; x <= 23; x++) out.add(new BlockPos(x, 6, z)); }
            case BOARDS3 -> { for (int z = -58; z <= -43; z++) for (int x = 22; x <= 23; x++) out.add(new BlockPos(x, 6, z)); }
        }
        return out;
    }
    public static void build(ServerLevel l, BlockPos b, Stage s) {
        switch (s) {
            // 0.4.850: level with the spine as far as the first lane. The stair had begun right against the doorway, and whoever took that step had the lintel over their head.
            case DOOR13 -> { for (var c : cells(s)) BuildBlocks.set(l, b.offset(c), Blocks.AIR.defaultBlockState(), F); }
            case HATCH -> { for (var c : List.of(HATCH_FOOT, HATCH_A, HATCH_B)) BuildBlocks.set(l, b.offset(c), Blocks.AIR.defaultBlockState(), F);
                BuildBlocks.set(l, b.offset(TOP_STEP), Blocks.DARK_OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH).setValue(StairBlock.HALF, Half.BOTTOM), F); }
            default -> { for (var c : cells(s)) BuildBlocks.set(l, b.offset(c), Blocks.SPRUCE_PLANKS.defaultBlockState(), F); }
        }
    }
    public static void unbuild(ServerLevel l, BlockPos b, Stage s) {
        switch (s) {
            case DOOR13 -> { for (var c : cells(s)) BuildBlocks.set(l, b.offset(c), paper(), F); }
            case HATCH -> { for (var c : cells(s)) BuildBlocks.set(l, b.offset(c), boards(), F); }
            default -> { for (var c : cells(s)) BuildBlocks.set(l, b.offset(c), Blocks.AIR.defaultBlockState(), F); }
        }
    }
    /** Whether a piece of the way up stands as it does when built. */
    public static boolean built(ServerLevel l, BlockPos b, Stage s) {
        return switch (s) {
            case DOOR13 -> cells(s).stream().allMatch(c -> NavigationAids.isClear(l.getBlockState(b.offset(c))));
            case HATCH -> Stream.of(HATCH_FOOT, HATCH_A, HATCH_B).allMatch(c -> NavigationAids.isClear(l.getBlockState(b.offset(c))));
            default -> !NavigationAids.isClear(l.getBlockState(b.offset(cells(s).getFirst())));
        };
    }
    /** Whether nothing of it is left. A piece that was up when its house was last left before 0.4.850 is neither: it is made whole where somebody needs it, and comes down where nobody does. */
    private static boolean down(ServerLevel l, BlockPos b, Stage s) {
        return switch (s) {
            case DOOR13, HATCH -> cells(s).stream().noneMatch(c -> NavigationAids.isClear(l.getBlockState(b.offset(c))));
            default -> !built(l, b, s);
        };
    }
    private static Vec3 centre(BlockPos b, BlockPos rel) { return Vec3.atCenterOf(b.offset(rel)); }
    /** Nobody, reader or camera, looks at any part of it. */
    static boolean unwatched(ServerLevel l, BlockPos b, Stage s) {
        var cells = cells(s);
        for (int i = 0; i < cells.size(); i += Math.max(1, cells.size() / 4)) if (LiteraryVignettes.watched(l, centre(b, cells.get(i)))) return false;
        return !LiteraryVignettes.watched(l, centre(b, cells.getLast()));
    }
    /** Nothing living stands in it or on it. */
    static boolean clear(ServerLevel l, BlockPos b, Stage s) {
        for (var c : cells(s)) if (!l.getEntitiesOfClass(LivingEntity.class, new AABB(b.offset(c)).expandTowards(0, 1.9, 0).inflate(.3), LivingEntity::isAlive).isEmpty()) return false;
        return true;
    }

    // ------------------------------------------------------------------------------------------------ where a reader is
    enum Zone { GROUND, STAIRS, UPSTAIRS, BOARDS, LEDGER, NONE }
    static Zone zone(ServerPlayer p, BlockPos b) {
        double x = p.getX() - b.getX(), y = p.getY() - b.getY(), z = p.getZ() - b.getZ();
        if (y >= 6.5 && x >= 15 && x < 30 && z < -59 && z >= -77) return Zone.LEDGER;
        if (y >= 6.5 && x >= 15 && z < -25 && z >= -59) return Zone.BOARDS;
        if (y >= 6.5 && x < 14 && z < -17 && z >= -37) return Zone.UPSTAIRS;
        if (y < 6.5 && x >= -29 && x < -14 && z < -17 && z >= -36) return Zone.STAIRS;
        if (y < 6.5) return Zone.GROUND;
        return Zone.NONE;
    }
    static boolean near(ServerPlayer p, BlockPos b, BlockPos rel, double r) { return p.position().distanceToSqr(Vec3.atBottomCenterOf(b.offset(rel))) <= r * r; }
    /** Whether a reader in the night needs this piece of the way up now. */
    static boolean wants(ServerPlayer p, BlockPos b, Stage s) {
        var zone = zone(p, b);double x = p.getX() - b.getX(), z = p.getZ() - b.getZ();
        return switch (s) {
            case DOOR13 -> zone == Zone.GROUND;
            case HATCH -> zone == Zone.STAIRS;
            case BOARDS1 -> zone == Zone.UPSTAIRS && near(p, b, NOTHING_DOOR, 5) && doorOpen(p.serverLevel(), b.offset(NOTHING_DOOR)) || zone == Zone.BOARDS && z >= -28;
            case BOARDS2 -> zone == Zone.BOARDS && (x >= 19 && z >= -28 || z < -28 && z >= -43);
            case BOARDS3 -> zone == Zone.BOARDS && z <= -36;
        };
    }
    static boolean doorOpen(ServerLevel l, BlockPos at) { var s = l.getBlockState(at);return s.getBlock() instanceof DoorBlock && s.getValue(DoorBlock.OPEN); }

    /** The readers in this house now (spectators watch; they are never started or built for). */
    static List<ServerPlayer> readers(ServerLevel l, BlockPos b) {
        var out = new ArrayList<ServerPlayer>();
        for (var o : l.players()) { var base = LiteraryVignettes.base(o, PLACE);if (base != null && base.equals(b) && LiteraryVignettes.participant(o) && LiteraryVignettes.inside(o, PLACE)) out.add(o); }
        return out;
    }
    /**
     * Whom the carpenters build for: a reader in the night, and (0.4.830) one who has been in the last room and come away from it with its ledger unread. It answers the ledger in the
     * hall and sends whoever has passed that one by down for it, and the boards were gone behind them and the bell quiet for good.
     */
    static boolean running(LabyrinthData d, ServerPlayer p) { var own = LiteraryVignettes.personal(d, p.getUUID(), PLACE);return own.getBoolean("InRun") || unread(own); }
    private static boolean unread(CompoundTag own) { return own.getBoolean("Ready") && !own.getBoolean("Completed"); }
    private static boolean aloft(Zone zone) { return zone == Zone.STAIRS || zone == Zone.UPSTAIRS || zone == Zone.BOARDS || zone == Zone.LEDGER; }

    /**
     * The carpenters, once a tick for the whole house: each piece somebody in the night needs goes up where nobody is looking;
     * each piece nobody needs any more comes down again, unseen and with nobody on it. 0.4.830: nobody is shut in on the stair: for
     * whoever is there in no night at all, the wall behind the brass 13 is opened too.
     */
    public static void work(ServerLevel l, BlockPos b) {
        var d = LabyrinthData.get(l.getServer());String key = Long.toString(b.asLong());var s = d.stateEntry(STATE, key);
        var all = readers(l, b);var runners = all.stream().filter(p -> running(d, p)).toList();
        boolean shutIn = all.stream().anyMatch(p -> zone(p, b) == Zone.STAIRS && !runners.contains(p));
        for (var stage : Stage.values()) {
            boolean needed = stage == Stage.DOOR13 && shutIn || runners.stream().anyMatch(p -> wants(p, b, stage));
            if ((needed ? built(l, b, stage) : down(l, b, stage)) || !unwatched(l, b, stage) || !clear(l, b, stage)) continue;
            if (needed) build(l, b, stage); else unbuild(l, b, stage);
            s.putInt(needed ? "Built" : "Taken", s.getInt(needed ? "Built" : "Taken") + 1);
        }
        d.setStateEntry(STATE, key, s);
    }

    // ------------------------------------------------------------------------------------------------ a reader
    public static void arrive(ServerPlayer p, BlockPos b, CompoundTag own) {
        own.putInt("Carpenter", 60 + p.getRandom().nextInt(80));
        // A night left unfinished is not waiting when they come back.
        if (own.getBoolean("InRun")) { own.putBoolean("InRun", false);own.putInt("Strikes", 0); }
    }

    /** Every five ticks for a reader inside: the strokes, the carpenters, the last room. */
    public static void reader(ServerPlayer p, BlockPos b, CompoundTag own) {
        var l = p.serverLevel();long now = l.getGameTime();
        // Once a tick for the house, however many readers are in it.
        var d = LabyrinthData.get(p.server);String key = Long.toString(b.asLong());var s = d.stateEntry(STATE, key);
        if (s.getLong("WorkAt") != now) { s.putLong("WorkAt", now);d.setStateEntry(STATE, key, s);work(l, b); }
        if (!own.getBoolean("InRun") && !own.getBoolean("Ready") && aloft(zone(p, b))) follow(p, b, own, d);
        if (!own.getBoolean("InRun")) {
            // Before the night, the carpenters are only heard, behind the nearest wall; for a reader who has to come up again, where they are to work next.
            int t = own.getInt("ThisVisitTicks");
            if (t >= own.getInt("Carpenter")) { carpenters(p, b, unread(own) ? next(p, b) : null);own.putInt("Carpenter", t + 100 + p.getRandom().nextInt(120)); }
            return;
        }
        int due = (int) Math.min(STRIKES, (now - own.getLong("RunAt")) / STRIKE_EVERY + 1), struck = own.getInt("Strikes");
        for (; struck < due; struck++) sound(p, Vec3.atCenterOf(b.offset(CLOCK.above())), LiteraryRegistry.WINCHESTER_CHIME.get(), 3F, 1F);
        own.putInt("Strikes", struck);
        if (zone(p, b) == Zone.LEDGER) { reached(p, b, own);return; }
        if (struck >= STRIKES && now - own.getLong("RunAt") >= (long) (STRIKES - 1) * STRIKE_EVERY + 40) { walled(p, b, own);return; }
        // Where they will work next for this reader, the hammering comes from there.
        if (now >= own.getLong("NextHammer")) {
            var next = next(p, b);if (next != null) carpenters(p, b, next);
            own.putLong("NextHammer", now + 18 + p.getRandom().nextInt(10));
        }
    }
    /** 0.4.830: whoever goes up behind a friend is in that friend's night, from the stroke it has come to. They had come into the last room with them, and there was nothing in it for them. */
    private static void follow(ServerPlayer p, BlockPos b, CompoundTag own, LabyrinthData d) {
        for (var o : readers(p.serverLevel(), b)) {
            var t = LiteraryVignettes.personal(d, o.getUUID(), PLACE);if (o == p || !t.getBoolean("InRun")) continue;
            start(own, t.getLong("RunAt"));own.putInt("Strikes", t.getInt("Strikes"));cue(p, "Far off in the house, the clock is already striking.");return;
        }
    }
    /** The piece of the way up this reader needs and has not got yet, if there is one. */
    private static @Nullable Stage next(ServerPlayer p, BlockPos b) {
        for (var stage : Stage.values()) if (wants(p, b, stage) && !built(p.serverLevel(), b, stage)) return stage;
        return null;
    }
    /** A hammer or a saw: at the piece they will build next, or before the night behind the nearer side wall. */
    static void carpenters(ServerPlayer p, BlockPos b, @Nullable Stage next) {
        var rng = p.getRandom();Vec3 at;
        if (next != null) { var cells = cells(next);at = centre(b, cells.get(rng.nextInt(cells.size()))); }
        else { double rx = p.getX() - b.getX(), rz = p.getZ() - b.getZ();at = Vec3.atLowerCornerOf(b).add(rx < 0 ? -30.5 : 30.5, Math.max(1, p.getY() - b.getY() + 1), Math.max(-76, Math.min(-2, rz + rng.nextInt(13) - 6))); }
        boolean saw = rng.nextInt(4) == 0;
        sound(p, at, saw ? LiteraryRegistry.WINCHESTER_SAW.get() : LiteraryRegistry.WINCHESTER_HAMMER.get(), .9F, .9F + rng.nextFloat() * .2F);
    }

    /** The reader's hand on a robe or on the bell. */
    public static boolean click(ServerPlayer p, BlockPos b, BlockPos rel, CompoundTag own) {
        var s = p.serverLevel().getBlockState(b.offset(rel));
        if (s.is(HouseBlocks.SCENE_DETAIL.get()) && s.getValue(SceneDetailBlock.KIND) == SceneDetailBlock.Kind.COAT && rel.getZ() <= -45 && rel.getZ() >= -58) {
            if (own.getBoolean("Robed")) cue(p, "You are already wearing one.");
            else { own.putBoolean("Robed", true);cue(p, "You take a robe down from its hook and put it on. It is cold.");p.serverLevel().playSound(null, b.offset(rel), SoundEvents.ARMOR_EQUIP_LEATHER.value(), SoundSource.PLAYERS, .6F, .8F); }
            return true;
        }
        if (!rel.equals(TABLE)) return false;
        if (own.getBoolean("Ready")) { cue(p, unread(own) ? "The bell is quiet. The hammering goes on." : "The bell is quiet. The plans are done.");return true; }
        if (!own.getBoolean("Robed")) { cue(p, "The bell will not sound. The robes hang on their hooks.");return true; }
        // 0.4.830: a friend whose night began with somebody else's hand on it has tonight's plan from it too.
        if (own.getBoolean("InRun")) { bell(p, b);plan(p, own);cue(p, "The bell rings. Far off, the clock is already striking.");return true; }
        ring(p, b, own);return true;
    }
    /** The bell: the clock begins to strike, for everyone in the house not done with it, and the ringer has the plan. */
    static void ring(ServerPlayer p, BlockPos b, CompoundTag own) {
        var l = p.serverLevel();long now = l.getGameTime();var d = LabyrinthData.get(p.server);
        bell(p, b);start(own, now);
        for (var o : readers(l, b)) {
            if (o == p) continue;var t = LiteraryVignettes.personal(d, o.getUUID(), PLACE);
            if (t.getBoolean("Ready") || t.getBoolean("InRun")) continue;
            start(t, now);LiteraryVignettes.save(d, o.getUUID(), PLACE, t);cue(o, inBlueRoom(o, b) ? RUNG : "Somewhere in the house a bell rings, and the clock begins to strike.");
        }
        plan(p, own);cue(p, RUNG);
    }
    private static void bell(ServerPlayer p, BlockPos b) { p.serverLevel().playSound(null, b.offset(TABLE), SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.BLOCKS, 1F, 1.2F); }
    private static boolean inBlueRoom(ServerPlayer p, BlockPos b) { double x = p.getX() - b.getX(), z = p.getZ() - b.getZ();return zone(p, b) == Zone.GROUND && x >= -8 && x < 9 && z >= -58 && z < -44; }
    /** Tonight's plan, once. */
    private static void plan(ServerPlayer p, CompoundTag own) {
        if (own.getBoolean("PlanGiven")) return;
        own.putBoolean("PlanGiven", true);var plan = plan();if (!p.getInventory().add(plan)) p.drop(plan, false);
    }
    static void start(CompoundTag own, long now) { own.putBoolean("InRun", true);own.putLong("RunAt", now);own.putInt("Strikes", 0);own.putInt("Nights", own.getInt("Nights") + 1); }

    /** In the last room before the thirteenth stroke: the ledger can be read, and the names in it are the reader's own. */
    static void reached(ServerPlayer p, BlockPos b, CompoundTag own) {
        own.putBoolean("InRun", false);own.putString("Ledger201", ledger(p));
        // 0.4.830: whoever is in there now, and has not read it out yet, was there with them.
        var d = LabyrinthData.get(p.server);own.remove(WITH);
        for (var o : readers(p.serverLevel(), b)) {
            if (o == p || zone(o, b) != Zone.LEDGER) continue;
            with(own, o);var t = LiteraryVignettes.personal(d, o.getUUID(), PLACE);
            if (unread(t)) { with(t, p);LiteraryVignettes.save(d, o.getUUID(), PLACE, t); }
        }
        LiteraryVignettes.ready(p, PLACE, own, own.getInt("Walled") > 0 ? "reached_the_upper_ledger_after_a_room_was_built_round_them" : "reached_the_upper_ledger_before_the_thirteenth_stroke");
    }
    private static void with(CompoundTag own, ServerPlayer friend) {
        var names = own.getList(WITH, Tag.TAG_STRING);var name = StringTag.valueOf(friend.getGameProfile().getName());if (!names.contains(name)) names.add(name);own.put(WITH, names);
    }
    /** 0.4.830: by the front door, each in a spot of their own. The bell was one for all of them, and so is the thirteenth stroke. */
    private static BlockPos wakes(ServerPlayer p, BlockPos b) {
        for (int i = 0; i <= PARTY; i++) {
            var at = b.offset(WAKE).offset((i + 1) / 2 * (i % 2 == 0 ? -1 : 1), 0, 0);
            if (readers(p.serverLevel(), b).stream().noneMatch(o -> o != p && o.position().distanceToSqr(Vec3.atBottomCenterOf(at)) < .81)) return at;
        }
        return b.offset(WAKE);
    }
    /** The thirteenth stroke: hammering close all round, the dark, and the front door. */
    static void walled(ServerPlayer p, BlockPos b, CompoundTag own) {
        VignetteGate.failed(p); // 0.4.599
        own.putBoolean("InRun", false);own.putInt("Walled", own.getInt("Walled") + 1);own.putInt("Strikes", 0);
        for (int i = 0; i < 6; i++) sound(p, p.position().add(Math.cos(i) * 1.5, 1 + (i % 2), Math.sin(i) * 1.5), LiteraryRegistry.WINCHESTER_HAMMER.get(), 1.2F, .8F + i * .07F);
        HousePackets.send(p, new HouseFadePayload(6, 30, 24));
        var at = wakes(p, b);p.teleportTo(p.serverLevel(), at.getX() + .5, at.getY(), at.getZ() + .5, 180, 0);p.setDeltaMovement(Vec3.ZERO);p.connection.resetPosition();
        cue(p, "The thirteenth stroke. Hammering all round you, close; then the front door, and the house quiet.");
    }

    private static void sound(ServerPlayer p, Vec3 at, SoundEvent sound, float volume, float pitch) {
        p.connection.send(new ClientboundSoundPacket(Holder.direct(sound), SoundSource.AMBIENT, at.x, at.y, at.z, volume, pitch, p.getRandom().nextLong()));
    }
    private static void cue(ServerPlayer p, String line) { p.displayClientMessage(Component.literal(line).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC), true); }

    // ------------------------------------------------------------------------------------------------ the papers
    /** Tonight's plan, given at the bell: the way up through the house's mistakes, and its one rule. */
    public static ItemStack plan() {
        return HouseWriting.book("Tonight's plan", "S. W.", HouseWriting.WritingStyle.WILL, List.of(
                "Thirteen strokes, and then the night's work is done, whoever is still inside it.\n\nThe door with the brass thirteen. The stair that goes into the ceiling. The room with its floor taken up: cross on the glass. The door that opens on nothing.",
                "The carpenters will not work while they are watched. Do not look at the work.\n\nThe ledger is in the last room. Be there before the thirteenth stroke, or they will build a room around you and write your name beside it."));
    }
    /** The rooms of the upper ledger: one for every kind of creature this reader has killed, most first. */
    static String ledger(ServerPlayer p) {
        var stats = p.getStats();var kills = new ArrayList<Map.Entry<String, Integer>>();
        for (var type : BuiltInRegistries.ENTITY_TYPE) {
            if (type == EntityType.PLAYER) continue;
            int n = stats.getValue(Stats.ENTITY_KILLED.get(type));
            if (n > 0) kills.add(Map.entry(type.getDescription().getString(), n));
        }
        kills.sort((a, c) -> c.getValue() - a.getValue());
        var lines = new ArrayList<String>();
        for (int i = 0; i < Math.min(ROOMS.length, kills.size()); i++) lines.add(ROOMS[i] + ": " + count(kills.get(i).getValue(), kills.get(i).getKey()) + ".");
        return String.join(" ", lines);
    }
    static String count(int n, String name) {
        String thing = name.toLowerCase(java.util.Locale.ROOT);
        if (n == 1) return ("aeiou".indexOf(thing.charAt(0)) >= 0 ? "an " : "a ") + thing;
        return words(n) + " " + plural(thing);
    }
    static String plural(String t) {
        if (t.endsWith("sheep") || t.endsWith("fish") || t.endsWith("cod") || t.endsWith("salmon") || t.endsWith("squid")) return t;
        if (t.endsWith("man")) return t.substring(0, t.length() - 3) + "men";
        if (t.endsWith("wolf")) return t.substring(0, t.length() - 1) + "ves";
        if (t.endsWith("ch") || t.endsWith("sh") || t.endsWith("x") || t.endsWith("s") || t.endsWith("z")) return t + "es";
        if (t.endsWith("y") && t.length() > 1 && "aeiou".indexOf(t.charAt(t.length() - 2)) < 0) return t.substring(0, t.length() - 1) + "ies";
        return t + "s";
    }
    private static final String[] SMALL = {"zero", "one", "two", "three", "four", "five", "six", "seven", "eight", "nine", "ten", "eleven", "twelve", "thirteen", "fourteen", "fifteen", "sixteen", "seventeen", "eighteen", "nineteen"};
    private static final String[] TENS = {"", "", "twenty", "thirty", "forty", "fifty", "sixty", "seventy", "eighty", "ninety"};
    static String words(int n) {
        if (n < 20) return SMALL[n];
        if (n < 100) return TENS[n / 10] + (n % 10 == 0 ? "" : "-" + SMALL[n % 10]);
        if (n < 1000) return SMALL[n / 100] + " hundred" + (n % 100 == 0 ? "" : " and " + words(n % 100));
        return String.format(java.util.Locale.ROOT, "%,d", n);
    }
    /** The account: the night, the strokes, the ledger's rooms and the last name. */
    public static String account(CompoundTag own) {
        boolean walled = own.getInt("Walled") > 0;String names = own.getString("Ledger201");
        return "The clock struck while I climbed, and the carpenters built only where I was not looking: the wall behind a door, a stair into the ceiling, boards over nothing."
                + (walled ? " Once the thirteenth stroke came first, and they built a room around me; I woke by the front door." : "")
                + " In the upper ledger every room had a name beside it. " + (names.isEmpty() ? "None of them were mine to answer for." : names + " Every one of them had died by my hand.")
                + " The last line was my name. " + (walled ? "Beside it was the room they had built around me." : "It had no room yet.");
    }

    /** The cells a generic test may treat as the house's own fittings. */
    public static boolean fitting(BlockState s) { return s.is(LiteraryRegistry.WINCHESTER_FITTING.get()) || s.is(HouseBlocks.SCENE_DETAIL.get()) || s.is(HouseBlocks.HOUSEHOLD_FURNITURE.get()); }
}

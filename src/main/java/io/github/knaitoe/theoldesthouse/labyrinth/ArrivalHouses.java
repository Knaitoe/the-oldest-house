package io.github.knaitoe.theoldesthouse.labyrinth;

import io.github.knaitoe.theoldesthouse.house.Chunks;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.AABB;

import static io.github.knaitoe.theoldesthouse.labyrinth.HouseFrontBlock.Coat.*;
import static io.github.knaitoe.theoldesthouse.labyrinth.HouseFrontBlock.Kind.*;

/**
 * 0.4.838 (docs/ARRIVAL_HOUSES_0_4_838.md): what each of the House's doors stands in out of doors. The hall somebody comes from is laid behind the door
 * they come out of, and out of doors that had stood in full view as a blank gray box fifteen blocks wide. Every place has a building there now that
 * belongs in it, or a bank, a rock or a thicket where none would: drawn here once, laid when the place is built, and kept by every arrival.
 */
final class ArrivalHouses {
    private static final int F = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS;
    private static final Map<LabyrinthPlace, Optional<HouseShape>> DRAWN = new ConcurrentHashMap<>();
    private static final Direction.Axis X = Direction.Axis.X, Z = Direction.Axis.Z;

    private ArrivalHouses() {}

    /** The house of this place's entry door, or null: indoors, where a place has a way in of its own making, and where the door is not known to belong to any. */
    @Nullable static HouseShape of(@Nullable LabyrinthPlace place) {
        return place == null ? null : DRAWN.computeIfAbsent(place, p -> Optional.ofNullable(drawn(p))).orElse(null);
    }

    /** Lays it with its place, over whatever the builder put there. */
    static void raise(ServerLevel l, BlockPos b, LabyrinthPlace place) {
        var house = of(place);
        if (house == null) return;
        for (int z = 1; z <= HouseShape.DEEP; z++) for (int x = -HouseShape.SIDE; x <= HouseShape.SIDE; x++) for (int y = -1; y <= HouseShape.HIGH; y++) {
            var s = house.at(x, y, z);
            if (s != null) BuildBlocks.set(l, b.offset(x, y, z), s, F);
        }
        house.beyond().forEach((rel, s) -> BuildBlocks.set(l, b.offset(rel), s, F));
        // Snow and flowers that lay on something the house has taken the place of go with it.
        house.beyond().forEach((rel, s) -> {
            var over = b.offset(rel).above();
            if (house.beyond().containsKey(rel.above())) return;
            var left = BuildBlocks.state(l, over).getBlock();
            if (left instanceof SnowLayerBlock || left instanceof BushBlock || left instanceof CarpetBlock) BuildBlocks.set(l, over, Blocks.AIR.defaultBlockState(), F);
        });
    }

    /** What a place built before had not: the front of its house and whatever stands out past the arrival's box, wherever nothing stands and nobody is. */
    static void complete(ServerLevel l, BlockPos b, HouseShape house) {
        house.beyond().forEach((rel, s) -> {
            var at = b.offset(rel);
            if (s.isAir() || !Chunks.here(l, at)) return;
            var there = l.getBlockState(at);
            if (there == s || !(there.isAir() || there.getBlock() instanceof BushBlock || there.canBeReplaced() && there.getFluidState().isEmpty())) return;
            if (l.getEntitiesOfClass(LivingEntity.class, new AABB(at)).isEmpty()) BuildBlocks.set(l, at, s, F);
        });
    }

    private static BlockState s(Block block) { return block.defaultBlockState(); }

    private static BlockState log(Block block, Direction.Axis along) { return block.defaultBlockState().setValue(RotatedPillarBlock.AXIS, along); }

    private static BlockState half(Block slab, SlabType type) { return slab.defaultBlockState().setValue(SlabBlock.TYPE, type); }

    @Nullable private static HouseShape drawn(LabyrinthPlace place) {
        return switch (place) {
            case CAMP_BLOOD -> campOffice();
            case COSTUME_NIGHT -> bathhouse();
            case MOVIE_NIGHT -> boathouse();
            case WINTER_LAKE -> warmingHut();
            case DEVILS_ROCK -> neighborsHouse();
            case ELK_LOT -> grainElevator();
            case LAST_CROSSING -> machineShed();
            case MAPPING_INTERIOR -> quonset();
            case WHISTLERS -> storehouse();
            case SECOND_WAITRESS -> closedShop();
            case PELL_HOUSE -> substation();
            case MARSH_SUPPER -> cornBarn();
            case NIGHT_COLLECTION -> warehouse();
            case CORNER_HOUSE -> blindWall();
            case GROWING_THINGS -> garage();
            case BIKE_NIGHT -> toolShed();
            case DEER_ROAD -> pumpHouse();
            case PINEHOOK -> store();
            case TALL_GRASS -> schoolhouse();
            case THE_DRAWING -> cartShed();
            case DROWNED_TOWN -> fireHall();
            case PHONE_CANOE -> canoeShed();
            case BARN_WELL -> granary();
            case PLACE_FOR_YOU -> gardenHouse();
            case HOLY_RABBIT -> crag();
            case SHALLOWS -> outcrop();
            case END_WORLD_CABIN -> woodedRock();
            case PLAIN -> butte();
            case BLACK_CITY -> cliff();
            case REPLACEMENT -> new HouseShape(ReplacementSite.mat("siding_a"), s(Blocks.GRASS_BLOCK)).sideWindows(1, BLIND_LOW, WHITE, 4, 9)
                    .behind(5, HouseShape.SIDE, 12, HouseShape.eaves(5.5, 12), s(Blocks.DARK_OAK_SLAB), 1, false);
            case POLAROID_TRAIL -> new HouseShape(s(PolaroidRegistry.material("siding")), s(Blocks.GRASS_BLOCK))
                    .window(-6, 1, BLIND_LOW, WHITE).window(-5, 1, BLIND_LOW, WHITE).window(5, 1, BLIND_LOW, WHITE).window(6, 1, BLIND_LOW, WHITE)
                    .behind(6, 9, 11, HouseShape.eaves(6.5, 11), s(Blocks.SPRUCE_SLAB), 1, false);
            case STATE_ROUTE -> pumpShed();
            case FALLOW -> new HouseShape(FallowSite.mat("siding"), FallowSite.mat("yard")).flatBehind(6, HouseShape.SIDE, 11, 6, FallowSite.mat("roof"));
            case LEFT_RIGHT -> new HouseShape(s(LeftRightRegistry.material("concrete")), s(Blocks.PODZOL)).flatBehind(5, HouseShape.SIDE, 11, 6, s(Blocks.SMOOTH_STONE_SLAB));
            case LAST_SEEN -> new HouseShape(LastSeenSite.mat("render"), s(Blocks.GRASS_BLOCK)).flatBehind(7, HouseShape.SIDE, 11, 6, s(Blocks.SMOOTH_STONE_SLAB));
            case SLEEPING_KING -> new HouseShape(KingSite.mat("chimney"), s(Blocks.GRASS_BLOCK)).flatBehind(7, HouseShape.SIDE, 11, 6, KingSite.mat("chimney"));
            case DEAD_AIR -> new HouseShape(s(DeadAirRegistry.material("studio")), s(Blocks.GRASS_BLOCK)).flatBehind(7, HouseShape.SIDE, 11, 6, s(DeadAirRegistry.material("studio")));
            case BACKSEAT -> tunnel();
            case BORRASCA -> stationUnderTheCliff();
            case LAKE_HOUSE, LAKE_HOUSE_EMPTY -> bankBehindTheBoathouse();
            case HOTEL_GROUNDS -> hotelBay();
            case ZAMPANO_COURTYARD -> archway();
            case GOOD_NIGHT_OUT -> behindTheLobby();
            // Built into something the place has whole: a terrace of houses, the block of flats, the hill over the cave, the shop's workshop.
            case SECOND_PERSON -> within(SecondPersonSite.mat("brick"));
            case LITTLE_LONGER -> within(LongerSite.mat("facade")).box(-7, -1, 0, -3, 7, 0, LongerSite.mat("facade")).box(3, -1, 0, 7, 7, 0, LongerSite.mat("facade")).box(-2, 5, 0, 2, 7, 0, LongerSite.mat("facade"));
            case PITT -> within(s(PittRegistry.material("limestone"))).frame(HouseFrontBlock.post(BROWN), HouseFrontBlock.beam(BROWN)).doorway();
            case THE_LIST -> within(s(Blocks.BLACK_CONCRETE));
            case ELK_CARCASSES -> new HouseShape(s(LiteraryRegistry.DARK_PANEL.get()), s(LiteraryRegistry.DARK_PANEL.get())).standing().box(-8, 0, 0, 8, 2, 0, s(LiteraryRegistry.DARK_PANEL.get())).doorway();
            case WAY_OUT -> tackRoom();
            case YARD_TURNAROUND, YARD_LONG_DRIVE, YARD_PORCH_TURN -> backOfTheHouse(9, 9, 5);
            case YARD_REUNION -> threeDoors();
            case YARD_JOISTS, SPHINX_FIELD -> backOfTheHouse(7, 8, 5);
            case YARD_CLOTHESLINE, YARD_DITCH, YARD_DITCH_FLOOD -> hedge(WHITE, 1, 5, 7);
            case YARD_STOCK -> stockShed();
            case YARD_FLOOD, YARD_SURVEY, YARD_SURVEY_DEEP -> hedge(GREEN, 1, 3, 7);
            case TRUANT_SHED, TRUANT_LANTERN, TRUANT_STOCK_GATE -> hedge(GREEN, 1, 3, 14);
            case YARD_STORM_FIELD, YARD_WINDBREAK -> hedge(GREEN, 1, 3, 4);
            case ORCHARD_ROWS, RAINWARD_FENCE -> hedge(GREEN, 1, 3, 3);
            case BEHIND_GARAGES, DOWNED_LINE -> hedge(GREEN, 2, 3, 3);
            default -> null;
        };
    }

    /** The camp's office, shut up for the night: the cabins' own boards, green shutters, a porch over the path. */
    private static HouseShape campOffice() {
        var post = log(Blocks.SPRUCE_LOG, Direction.Axis.Y);
        return new HouseShape(CampDecorBlock.of(CampDecorBlock.Kind.WALL, Direction.NORTH, 0), s(Blocks.PODZOL))
                .corners(12, 5, post).frame(post, log(Blocks.SPRUCE_LOG, X))
                .window(-4, 1, SHUT_LOW, GREEN).window(4, 1, CURTAIN_LOW, GREEN).small(0, 6, VENT, GREEN).sideWindows(1, SHUT_LOW, GREEN, 4, 9)
                .box(8, 0, 6, 8, 9, 7, s(Blocks.COBBLESTONE))
                .porch(3, 2, 3, post, s(Blocks.DARK_OAK_SLAB))
                .house(12, HouseShape.gable(5.5), s(Blocks.DARK_OAK_SLAB), 1, 1, false);
    }

    /** The town's bathhouse, shut for the season: high small windows, one of them boarded over. */
    private static HouseShape bathhouse() {
        return new HouseShape(s(ProofrockSurface.CLAPBOARD_PAINTED.get()), s(Blocks.SAND))
                .corners(14, 5, HouseFrontBlock.post(WHITE)).frame(HouseFrontBlock.post(WHITE), HouseFrontBlock.beam(WHITE))
                .window(-4, 1, BOARDED_LOW, WHITE).small(3, 3, SQUARE, WHITE).small(5, 3, SQUARE, WHITE).sideWindows(3, SQUARE, WHITE, 3, 5, 9, 11)
                .house(14, HouseShape.hip(5.5, 14), s(Blocks.SPRUCE_SLAB), 1, 1, false);
    }

    /** The boathouse the plank path comes from. */
    private static HouseShape boathouse() {
        return new HouseShape(MovieMaterialBlock.of(MovieMaterialBlock.Kind.SIDING), s(Blocks.SAND))
                .corners(12, 5, HouseFrontBlock.post(WHITE)).frame(HouseFrontBlock.post(WHITE), HouseFrontBlock.beam(WHITE))
                .leaves(3, 0, WHITE).window(-4, 1, BLIND_LOW, WHITE).small(0, 6, SQUARE, WHITE).sideWindows(1, SHUT_LOW, WHITE, 4, 8)
                .house(12, HouseShape.gable(5.5), s(Blocks.SPRUCE_SLAB), 1, 1, false);
    }

    /** A hut of logs for whoever skates, its stove long out, snow on its roof. */
    private static HouseShape warmingHut() {
        return new HouseShape(log(Blocks.SPRUCE_LOG, X), s(Blocks.SNOW_BLOCK))
                .corners(12, 5, log(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.Y)).frame(log(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.Y), log(Blocks.STRIPPED_SPRUCE_LOG, X))
                .window(-4, 1, SHUT_LOW, BROWN).window(4, 1, SHUT_LOW, BROWN).sideWindows(1, SHUT_LOW, BROWN, 6)
                .box(-7, 0, 1, -7, 4, 11, log(Blocks.SPRUCE_LOG, Z)).box(7, 0, 1, 7, 4, 11, log(Blocks.SPRUCE_LOG, Z)).sideWindows(1, SHUT_LOW, BROWN, 6)
                .box(4, 7, 8, 4, 10, 9, s(Blocks.COBBLESTONE)).box(5, 7, 8, 5, 10, 9, s(Blocks.COBBLESTONE))
                .house(12, HouseShape.eaves(5.5, 12), s(Blocks.SPRUCE_SLAB), 1, 1, true);
    }

    /** The house over the road from the Sandersons', nobody up in it. */
    private static HouseShape neighborsHouse() {
        return new HouseShape(YardRooms.mat("clapboard"), s(Blocks.GRASS_BLOCK))
                .corners(12, 5, HouseFrontBlock.post(WHITE)).frame(HouseFrontBlock.post(WHITE), HouseFrontBlock.beam(WHITE))
                .window(-4, 1, BLIND_LOW, WHITE).window(4, 1, BLIND_LOW, WHITE).window(0, 5, CURTAIN_LOW, WHITE).sideWindows(1, BLIND_LOW, WHITE, 3, 9)
                .box(8, 0, 6, 8, 10, 7, s(Blocks.BRICKS))
                .house(12, HouseShape.gable(5.5), s(Blocks.DEEPSLATE_TILE_SLAB), 1, 1, false);
    }

    /** An old grain elevator: its shed, and the head house over it that the leg ran up in. */
    private static HouseShape grainElevator() {
        var boards = RoadhouseBlock.of(RoadhouseBlock.Kind.BOARDS, Direction.NORTH, 0);
        var h = new HouseShape(boards, s(Blocks.GRASS_BLOCK))
                .frame(HouseFrontBlock.post(GRAY), HouseFrontBlock.beam(GRAY)).leaves(-6, 0, GRAY).window(4, 1, BOARDED_LOW, GRAY).small(0, 5, VENT, GRAY)
                .box(-2, 7, 4, 2, 13, 8, boards).set(0, 12, 4, HouseFrontBlock.of(SQUARE, GRAY, Direction.NORTH));
        var slab = LiteraryRegistry.FRONT_IRON_SLAB.get();
        for (int z = 3; z <= 9; z++) {
            h.set(-3, 13, z, half(slab, SlabType.TOP)).set(3, 13, z, half(slab, SlabType.TOP)).set(-2, 14, z, half(slab, SlabType.BOTTOM)).set(2, 14, z, half(slab, SlabType.BOTTOM));
            h.set(-1, 14, z, half(slab, SlabType.DOUBLE)).set(1, 14, z, half(slab, SlabType.DOUBLE)).set(0, 14, z, boards).set(0, 15, z, half(slab, SlabType.BOTTOM));
        }
        return h.house(14, HouseShape.gable(5.5), slab.defaultBlockState(), 1, 1, false);
    }

    /** The machine shed the farm road starts from. */
    private static HouseShape machineShed() {
        return new HouseShape(s(LiteraryRegistry.FRONT_IRON.get()), s(Blocks.GRASS_BLOCK))
                .corners(14, 5, HouseFrontBlock.post(BROWN)).frame(HouseFrontBlock.post(BROWN), HouseFrontBlock.beam(BROWN))
                .leaves(3, 0, BROWN).small(-3, 2, SQUARE, BROWN).small(-5, 2, SQUARE, BROWN).small(0, 6, VENT, BROWN).sideWindows(2, SQUARE, BROWN, 3, 7, 11)
                .house(14, HouseShape.gable(5.5), LiteraryRegistry.FRONT_IRON_SLAB.get().defaultBlockState(), 1, 1, false);
    }

    /** The neighbor's Quonset: a half round of iron, its big doors chained. */
    private static HouseShape quonset() {
        return new HouseShape(s(LiteraryRegistry.FRONT_IRON.get()), s(Blocks.GRASS_BLOCK))
                .frame(HouseFrontBlock.post(GRAY), HouseFrontBlock.beam(GRAY)).leaves(-5, 0, GRAY).small(4, 2, SQUARE, GRAY).small(0, 6, VENT, GRAY)
                .house(16, HouseShape.section(8.5, 8.5, 8.5, 8, 7.5, 7, 6.5, 5.5), LiteraryRegistry.FRONT_IRON_SLAB.get().defaultBlockState(), 0, 0, false);
    }

    /** The lookout's storehouse, at the foot of the trail. */
    private static HouseShape storehouse() {
        var timber = s(LookoutRegistry.material("timber"));
        return new HouseShape(s(LookoutRegistry.material("boards")), s(Blocks.SNOW_BLOCK))
                .corners(11, 5, timber).frame(timber, timber)
                .window(-4, 1, SHUT_LOW, GREEN).window(4, 1, SHUT_LOW, GREEN).small(0, 6, VENT, GREEN).sideWindows(1, SHUT_LOW, GREEN, 5)
                .house(11, HouseShape.gable(5.5), s(Blocks.SPRUCE_SLAB), 1, 1, true);
    }

    /** A shop on the other side of the road that closed before the diner did: its blinds are down and nobody has painted over the board. */
    private static HouseShape closedShop() {
        return new HouseShape(s(Blocks.BRICKS), s(Blocks.GRASS_BLOCK))
                .frame(HouseFrontBlock.post(GREEN), HouseFrontBlock.beam(GREEN))
                .window(-5, 1, BLIND_LOW, GREEN).window(-3, 1, BLIND_LOW, GREEN).window(3, 1, BLIND_LOW, GREEN).window(5, 1, BLIND_LOW, GREEN)
                .box(-6, 4, 0, 6, 4, 0, HouseFrontBlock.beam(GREEN)).sideWindows(1, BOARDED_LOW, GREEN, 4, 8)
                .flat(11, 6, s(Blocks.SMOOTH_STONE), 1, s(Blocks.STONE_BRICK_SLAB));
    }

    /** The brick substation across the street's mouth, louvers high in its walls. */
    private static HouseShape substation() {
        var h = new HouseShape(PellSite.mat("brick"), PellSite.mat("lawn")).box(-7, 0, 0, 7, 0, 0, PellSite.mat("brick_low"));
        for (int z = 1; z <= 11; z++) h.set(-7, 0, z, PellSite.mat("brick_low")).set(7, 0, z, PellSite.mat("brick_low"));
        return h.small(-3, 4, VENT, GRAY).small(3, 4, VENT, GRAY).small(5, 4, VENT, GRAY).small(-5, 4, VENT, GRAY).sideWindows(4, VENT, GRAY, 3, 6, 9)
                .wayOn(-6).flat(11, 7, PellSite.mat("concrete"), 1, PellSite.mat("fascia"));
    }

    /** The Marshes' corn barn, under a gambrel roof. */
    private static HouseShape cornBarn() {
        var trim = HouseFrontBlock.post(WHITE);
        return new HouseShape(s(MarshRegistry.material("boards")), s(Blocks.GRASS_BLOCK))
                .corners(14, 5, trim).frame(trim, HouseFrontBlock.beam(WHITE)).window(0, 5, SHUT_LOW, BROWN).small(-4, 2, SQUARE, WHITE).small(4, 2, SQUARE, WHITE)
                .sideWindows(2, SQUARE, WHITE, 3, 7, 11)
                .house(14, HouseShape.section(9.5, 9.5, 9, 8.5, 8, 7.5, 6.5, 5.5), s(Blocks.DARK_OAK_SLAB), 1, 1, false);
    }

    /** The back of the warehouse the yard belongs to: stock brick under a stone course, its windows boarded up. */
    private static HouseShape warehouse() {
        var band = CollectionSite.mat("stone_band");
        return new HouseShape(CollectionSite.mat("brick_stock"), s(Blocks.GRASS_BLOCK)).frame(band, band).box(-7, 6, 0, 7, 6, 0, band)
                .window(-5, 3, BOARDED_LOW, GRAY).window(-2, 3, BOARDED_LOW, GRAY).window(2, 3, BOARDED_LOW, GRAY).sideWindows(3, BOARDED_LOW, GRAY, 4, 8)
                .flat(12, 6, s(Blocks.SMOOTH_STONE), 1, s(Blocks.SMOOTH_STONE_SLAB));
    }

    /** The side of a house that closes the street off, as high as its neighbors, with nothing in it but two windows up under the roof. */
    private static HouseShape blindWall() {
        var stucco = CornerSite.mat("stucco");
        var h = new HouseShape(stucco, s(Blocks.GRASS_BLOCK)).box(-8, 0, 0, -8, 8, 0, stucco).box(8, 0, 0, 8, 8, 0, stucco)
                .box(-8, 9, 0, -8, 9, 0, s(Blocks.STONE_BRICK_WALL)).box(8, 9, 0, 8, 9, 0, s(Blocks.STONE_BRICK_WALL));
        for (int x : new int[]{-4, 4}) h.set(x, 6, 0, CornerBlock.of(CornerBlock.Kind.WINDOW, Direction.NORTH));
        return h.flat(12, 7, s(Blocks.SMOOTH_STONE), 2, s(Blocks.STONE_BRICK_WALL));
    }

    /** The garage at the end of somebody's yard, with a room over it. */
    private static HouseShape garage() {
        var post = HouseFrontBlock.post(WHITE);
        return new HouseShape(s(Blocks.BRICKS), s(Blocks.GRASS_BLOCK)).frame(post, HouseFrontBlock.beam(WHITE))
                .leaves(3, 0, GREEN).small(-4, 2, SQUARE, WHITE).window(0, 5, CURTAIN_LOW, WHITE).sideWindows(1, CURTAIN_LOW, WHITE, 6)
                .house(12, HouseShape.gable(5.5), s(Blocks.DARK_OAK_SLAB), 1, 1, false);
    }

    /** The wall behind the club's lobby and over it, in the club's own brick. */
    private static HouseShape behindTheLobby() {
        var h = new HouseShape(ClubSite.brick(new BlockPos(0, 1, 0), Direction.NORTH), s(Blocks.DIRT));
        for (int x = -7; x <= 7; x++) for (int y = Math.abs(x) >= 4 ? 0 : 5; y <= 7; y++) h.set(x, y, 0, ClubSite.brick(new BlockPos(x, y, 0), Direction.NORTH));
        return h.box(-7, 7, 1, 7, 7, 17, s(Blocks.SMOOTH_STONE));
    }

    /** The park's tool shed, two courses over the wall it stands in; the sheet about the bikes is taped up in a niche beside its door. */
    private static HouseShape toolShed() {
        var brick = BikeNightSite.mat("brick");
        return new HouseShape(brick, s(Blocks.GRASS_BLOCK)).frame(HouseFrontBlock.post(GREEN), HouseFrontBlock.beam(GREEN)).small(4, 4, VENT, GREEN).small(-2, 4, VENT, GREEN)
                .sideWindows(3, SQUARE, GREEN, 4, 8).flat(11, 7, BikeNightSite.mat("asphalt"), 1, BikeNightSite.mat("kerb"))
                .without(-4, 1, 0, -4, 2, 0).box(-4, 1, 1, -4, 2, 1, brick);
    }

    /** The county's pump house: stone, a flat roof that runs out over its lamp, louvers. */
    private static HouseShape pumpHouse() {
        var slab = s(Blocks.SMOOTH_STONE_SLAB);
        return new HouseShape(s(Blocks.STONE_BRICKS), s(Blocks.GRASS_BLOCK)).frame(HouseFrontBlock.post(GREEN), HouseFrontBlock.beam(GREEN))
                .small(-4, 3, VENT, GREEN).small(4, 3, VENT, GREEN).sideWindows(3, VENT, GREEN, 3, 6, 9).box(-7, 6, -1, 7, 6, -1, slab).flat(11, 6, slab, 0, null);
    }

    /** The bait store that is shut till spring, seen from behind, with the woodshed built on to it. */
    private static HouseShape store() {
        var post = log(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.Y);
        return new HouseShape(s(Blocks.SPRUCE_PLANKS), s(Blocks.GRASS_BLOCK)).corners(12, 5, post).frame(post, log(Blocks.STRIPPED_SPRUCE_LOG, X))
                .window(6, 1, SHUT_LOW, GREEN).window(-6, 1, SHUT_LOW, GREEN).window(0, 5, SHUT_LOW, GREEN).sideWindows(1, SHUT_LOW, GREEN, 4, 8)
                .house(12, HouseShape.gable(5.5), s(Blocks.DARK_OAK_SLAB), 1, 1, false);
    }

    /** A one-room schoolhouse of the hills' own limestone, long shut, on the far side of the road. */
    private static HouseShape schoolhouse() {
        return new HouseShape(s(Blocks.CUT_SANDSTONE), s(Blocks.GRASS_BLOCK)).frame(HouseFrontBlock.post(WHITE), HouseFrontBlock.beam(WHITE)).box(-7, 0, 0, 7, 0, 0, s(Blocks.SMOOTH_SANDSTONE))
                .window(-4, 1, BOARDED_LOW, WHITE).window(4, 1, BOARDED_LOW, WHITE).small(0, 6, VENT, WHITE).sideWindows(1, BOARDED_LOW, WHITE, 3, 6, 9)
                .house(12, HouseShape.gable(5.5), s(Blocks.DEEPSLATE_TILE_SLAB), 1, 1, false);
    }

    /** A cart shed at the end of the lane, weatherboarded over a brick foot. */
    private static HouseShape cartShed() {
        var brick = DrawingSite.mat("brick");
        return new HouseShape(DrawingSite.mat("weatherboard"), s(Blocks.GRASS_BLOCK)).box(-7, 0, 0, 7, 0, 0, brick).box(-7, 0, 1, -7, 0, 12, brick).box(7, 0, 1, 7, 0, 12, brick)
                .frame(HouseFrontBlock.post(GREEN), HouseFrontBlock.beam(GREEN)).leaves(3, 0, GREEN).small(-4, 2, SQUARE, GREEN).window(0, 5, SHUT_LOW, GREEN).sideWindows(2, SQUARE, GREEN, 4, 8)
                .house(12, HouseShape.gable(5.5), s(Blocks.DARK_OAK_SLAB), 1, 1, false);
    }

    /** The fire hall, where Main Street comes to an end: two doors for two engines. */
    private static HouseShape fireHall() {
        var post = HouseFrontBlock.post(WHITE);
        return new HouseShape(s(ProofrockSurface.CINDER_BLOCK.get()), s(Blocks.PODZOL)).frame(post, HouseFrontBlock.beam(WHITE)).leaves(-6, 0, GREEN).leaves(3, 0, GREEN)
                .small(-4, 4, SQUARE, WHITE).small(0, 4, SQUARE, WHITE).small(4, 4, SQUARE, WHITE).box(-7, 6, 0, 7, 6, 0, s(Blocks.STONE_BRICKS)).sideWindows(3, SQUARE, WHITE, 3, 7, 11)
                .flat(13, 6, s(Blocks.SMOOTH_STONE), 1, s(Blocks.STONE_BRICK_SLAB));
    }

    /** The shed the canoe is kept in, at the head of its jetty. */
    private static HouseShape canoeShed() {
        var post = HouseFrontBlock.post(BROWN);
        return new HouseShape(s(ProofrockSurface.CLAPBOARD_WEATHERED.get()), s(Blocks.GRASS_BLOCK)).corners(11, 5, post).frame(post, HouseFrontBlock.beam(BROWN))
                .leaves(3, 0, BROWN).window(-4, 1, SHUT_LOW, BROWN).small(0, 6, VENT, BROWN).sideWindows(1, SHUT_LOW, BROWN, 5)
                .house(11, HouseShape.gable(5.5), s(Blocks.SPRUCE_SLAB), 1, 1, false);
    }

    /** A granary on a stone footing, set back into the bank the way the barns are here. */
    private static HouseShape granary() {
        var stone = s(Blocks.COBBLESTONE);
        var trim = HouseFrontBlock.post(WHITE);
        return new HouseShape(FarmMaterialBlock.of(FarmMaterialBlock.Kind.SHED_BOARDS), s(Blocks.GRASS_BLOCK)).frame(trim, HouseFrontBlock.beam(WHITE)).box(-7, 0, 0, -2, 1, 0, stone).box(2, 0, 0, 7, 1, 0, stone)
                .box(-7, 0, 1, -7, 1, 11, stone).box(7, 0, 1, 7, 1, 11, stone).small(-4, 3, SQUARE, WHITE).small(4, 3, SQUARE, WHITE).window(0, 5, SHUT_LOW, WHITE).sideWindows(3, SQUARE, WHITE, 5)
                .house(11, HouseShape.gable(5.5), s(Blocks.DARK_OAK_SLAB), 1, 1, false);
    }

    /** An old stone building in the garden wall, of the wall's own stone. */
    private static HouseShape gardenHouse() {
        var stone = s(Blocks.MOSSY_STONE_BRICKS);
        return new HouseShape(stone, s(Blocks.GRASS_BLOCK)).small(-3, 4, SQUARE, GREEN).small(3, 4, SQUARE, GREEN).small(0, 6, VENT, GREEN)
                .house(11, HouseShape.gable(5.5), s(Blocks.DEEPSLATE_TILE_SLAB), 1, 1, false);
    }

    /** A shed behind the hedge, of which only the roof shows and the door at the end of the gap. */
    private static HouseShape pumpShed() {
        return new HouseShape(s(ProofrockSurface.CLAPBOARD_WEATHERED.get()), s(Blocks.GRASS_BLOCK)).frame(HouseFrontBlock.post(GREEN), HouseFrontBlock.beam(GREEN))
                .house(12, HouseShape.eaves(5.5, 12), s(Blocks.DARK_OAK_SLAB), 1, 0, false);
    }

    /** How high a rock is that has the hall inside it: broken along its face and its top, higher a few blocks in, and falling away to the sides and behind. */
    private static HouseShape.Rise rock(double high, double side, double back, int salt) {
        return (x, z) -> {
            double h = high + Math.min(2, z * .5) + 5 * (LakeHouseShore.drift(x, z, 4, salt) - .5) + 3 * (LakeHouseShore.drift(x, z, 2, salt + 1) - .5)
                    - side * Math.max(0, Math.abs(x) - 6) - back * Math.max(0, z - 10);
            // Never lower than what it has to cover.
            return Math.abs(x) <= HouseShape.SIDE && z <= HouseShape.HALL_DEEP + 1 ? Math.max(HouseShape.HALL_HIGH + (z == 0 ? 1 : 2), h) : Math.max(0, h);
        };
    }

    private static int top(HouseShape.Rise rise, int x, int z) { return (int) Math.round(rise.at(x, z)); }

    /** What has come down off a rock's face and lies at its foot, to either side of the way to the door, two and three blocks out. */
    private static HouseShape fallen(HouseShape h, int wide, int salt, HouseShape.Skin skin) {
        for (int x = -wide; x <= wide; x++) {
            int out = Math.abs(x);
            if (out < 2) continue;
            int first = Math.min(out == 2 ? 1 : 5, (int) Math.round(7 * LakeHouseShore.drift(x, 5, 3, salt) - 1.4));
            int second = out < 4 ? 0 : Math.min(first - 1, (int) Math.round(5 * LakeHouseShore.drift(x, 17, 2, salt) - 1.8));
            for (int y = 0; y < first; y++) h.set(x, y, -1, skin.at(x, y, -1, first - 1 - y));
            for (int y = 0; y < second; y++) h.set(x, y, -2, skin.at(x, y, -2, second - 1 - y));
        }
        return h;
    }

    /** A crag at the edge of the clearing, snow on its ledges. */
    private static HouseShape crag() {
        var rise = rock(8.4, 1.5, .8, 61);
        HouseShape.Skin skin = (x, y, z, down) -> down == 0 ? s(Blocks.SNOW_BLOCK) : HouseShape.rock(x, y, z);
        var h = fallen(new HouseShape(HouseShape.rock(0, 0, 0), s(Blocks.SNOW_BLOCK)).mass(-12, 12, 0, 18, rise, skin), 9, 62, skin);
        for (int[] t : new int[][]{{-5, 6, 8}, {4, 8, 9}, {-1, 12, 7}, {-9, 9, 8}, {9, 7, 7}, {6, 3, 6}}) h.fir(t[0], top(rise, t[0], t[1]), t[1], t[2], Blocks.SPRUCE_LOG, Blocks.SPRUCE_LEAVES);
        return h;
    }

    /** Granite coming out of the bank behind the beach, needles and moss on it. */
    private static HouseShape outcrop() {
        var rise = rock(7.6, 1.4, .7, 29);
        HouseShape.Skin skin = (x, y, z, down) -> down == 0 && y > 0 ? IdahoShore.floor(x, z) : HouseShape.rock(x, y, z);
        var h = fallen(new HouseShape(HouseShape.rock(0, 0, 0), s(Blocks.PODZOL)).mass(-11, 11, 0, 17, rise, skin), 8, 30, skin);
        for (int[] t : new int[][]{{-5, 5, 10}, {5, 7, 9}, {0, 12, 9}, {-9, 8, 9}, {9, 5, 8}}) h.fir(t[0], top(rise, t[0], t[1]), t[1], t[2], Blocks.SPRUCE_LOG, Blocks.SPRUCE_LEAVES);
        return h;
    }

    /** The ledge the shed is built against, in the trees. */
    private static HouseShape woodedRock() {
        var rise = rock(7.6, 1.5, .8, 17);
        var h = new HouseShape(HouseShape.rock(0, 0, 0), s(Blocks.GRASS_BLOCK)).mass(-11, 11, 0, 18, rise, (x, y, z, down) -> down == 0 ? s(LakeHouseShore.drift(x, z, 5, 71) < .5 ? Blocks.GRASS_BLOCK : Blocks.PODZOL) : HouseShape.rock(x, y, z))
                // The shed's walls run up to it and its ridge ends at it; it has a back wall now, up into the gable, and the last steps of its roof lie on the rock.
                .without(-3, 0, 0, 3, 5, 0).without(0, 6, 0, 0, 6, 0).box(-2, 0, 0, 2, 5, 0, s(Blocks.SPRUCE_PLANKS)).set(-3, 4, 0, s(Blocks.SPRUCE_PLANKS)).set(3, 4, 0, s(Blocks.SPRUCE_PLANKS));
        for (int x : new int[]{-3, 3}) h.set(x, 5, 0, HouseShape.rock(x, 5, 0));
        for (int[] t : new int[][]{{-6, 4, 9}, {5, 6, 10}, {-1, 11, 9}, {-9, 9, 8}, {9, 8, 9}}) h.fir(t[0], top(rise, t[0], t[1]), t[1], t[2], Blocks.SPRUCE_LOG, Blocks.SPRUCE_LEAVES);
        return h.doorway();
    }

    /** The mouth of a road tunnel in the end of a ridge, boarded up; the House's door is the one in the boards. */
    private static HouseShape tunnel() {
        HouseShape.Rise rise = (x, z) -> {
            int out = Math.abs(x);
            double rough = 4 * (LakeHouseShore.drift(x, z, 5, 43) - .5) + 2 * (LakeHouseShore.drift(x, z, 2, 44) - .5);
            double h = 10.5 + Math.min(1.5, z * .4) - .8 * Math.max(0, out - 8) - .6 * Math.max(0, z - 12) + rough;
            // Before the mouth the ridge's two feet come forward beside the road, no steeper than earth lies.
            if (z < 0) return out < 7 ? 0 : Math.max(0, Math.min(h + 2.2 * z, 1.9 * (out - 6) + rough * .4));
            return out <= HouseShape.SIDE && z <= HouseShape.HALL_DEEP + 1 ? Math.max(HouseShape.HALL_HIGH + 3, h) : Math.max(1, h);
        };
        var stone = s(Blocks.STONE_BRICKS);
        var h = new HouseShape(HouseShape.rock(0, 0, 0), s(Blocks.PODZOL))
                .box(-6, 0, -1, -5, 6, 0, stone).box(5, 0, -1, 6, 6, 0, stone).box(-4, 5, -1, 4, 6, 0, stone).box(-7, 7, -1, 7, 7, 0, s(Blocks.STONE_BRICK_SLAB))
                .set(-4, 4, -1, stair(Blocks.STONE_BRICK_STAIRS, Direction.WEST)).set(4, 4, -1, stair(Blocks.STONE_BRICK_STAIRS, Direction.EAST))
                .box(-4, 0, 0, 4, 4, 0, s(Blocks.DARK_OAK_PLANKS)).box(-4, 3, 0, 4, 3, 0, log(Blocks.STRIPPED_DARK_OAK_LOG, X)).frame(HouseFrontBlock.post(BROWN), HouseFrontBlock.beam(BROWN))
                .mass(-14, 14, -4, 18, rise, (x, y, z, down) -> down > 2 || z == 0 && down > 1 ? HouseShape.rock(x, y, z) : down > 0 ? s(Blocks.DIRT) : s(LakeHouseShore.drift(x, z, 5, 45) < .62 ? Blocks.PODZOL : Blocks.MOSS_BLOCK));
        for (int[] t : new int[][]{{-7, 4, 6}, {5, 6, 6}, {-2, 9, 6}, {11, 5, 7}, {-11, 8, 7}, {8, 12, 7}, {-5, 14, 7}, {1, 15, 7}}) h.fir(t[0], top(rise, t[0], t[1]), t[1], t[2], Blocks.SPRUCE_LOG, Blocks.SPRUCE_LEAVES);
        // The road runs in under the boards.
        return h.without(-4, -3, 0, 4, -1, 0).doorway();
    }

    /** Nothing but what the hall lies in: a block of the wall's own stuff, no part of which is seen. */
    private static HouseShape within(BlockState wall) { return new HouseShape(wall, wall).box(-7, 7, 1, 7, 7, 17, wall); }

    /** The rock the boathouse backs on to, in the trees. */
    private static HouseShape bankBehindTheBoathouse() {
        var rise = rock(7.4, 1.4, .8, 91);
        var h = new HouseShape(HouseShape.rock(0, 0, 0), s(Blocks.PODZOL)).mass(-11, 11, 1, 17, rise, (x, y, z, down) -> down == 0 ? IdahoShore.floor(x, z) : HouseShape.rock(x, y, z));
        for (int[] t : new int[][]{{-6, 4, 8}, {5, 5, 9}, {-1, 10, 9}, {-9, 8, 8}, {9, 7, 8}}) h.fir(t[0], top(rise, t[0], t[1]), t[1], t[2], Blocks.SPRUCE_LOG, Blocks.SPRUCE_LEAVES);
        // Where the boathouse's gable comes down lower than the hall behind it is high.
        for (int[] at : new int[][]{{6, 4}, {6, 5}, {5, 5}}) for (int x : new int[]{-at[0], at[0]}) h.set(x, at[1], 1, HouseShape.rock(x, at[1], 1));
        return h;
    }

    /**
     * The station at the end of Borrasca's street: a case of its own timber round the House's door in its back room, its end walls and its roof carried on
     * to the cliff, and the cliff itself closed over what lies behind.
     */
    private static HouseShape stationUnderTheCliff() {
        var timber = BorrascaFittingBlock.of(BorrascaFittingBlock.Kind.TIMBER, Direction.NORTH);
        var h = new HouseShape(timber, s(Blocks.STONE_BRICKS)).frame(log(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.Y), log(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.X))
                .box(-3, 3, 0, 3, 6, 0, timber).box(-3, 0, 0, -2, 2, 0, timber).box(2, 0, 0, 3, 2, 0, timber).box(-6, 0, 1, -4, 6, 1, timber).box(4, 0, 1, 6, 6, 1, timber);
        for (int x = -8; x <= 8; x++) for (int z = 1; z <= 3; z++) h.set(x, 8, z, half(Blocks.DARK_OAK_SLAB, SlabType.BOTTOM));
        return h.box(-7, 7, 10, 7, 7, 12, s(Blocks.STONE)).mass(-7, 7, 3, 9, BorrascaLand::south, (x, y, z, down) -> down < 2 ? BorrascaLand.rock(x, y, z) : s(Blocks.STONE));
    }

    /** The bay the hotel's back door is in: it stands a block out from the rear wall, under the same cornice, and has the wall's own windows. */
    private static HouseShape hotelBay() {
        var siding = StanleyBlock.of(StanleyBlock.Kind.SIDING, Direction.NORTH);
        var h = new HouseShape(siding, s(Blocks.STONE_BRICKS)).box(-7, 0, 0, 7, 9, 0, siding).box(-7, 5, 0, 7, 5, 0, StanleyBlock.of(StanleyBlock.Kind.EAVE, Direction.NORTH));
        for (int x : new int[]{-2, 2}) h.set(x, 1, 0, StanleyBlock.of(StanleyBlock.Kind.WINDOW_LOW, Direction.SOUTH)).set(x, 2, 0, StanleyBlock.of(StanleyBlock.Kind.WINDOW_HIGH, Direction.SOUTH));
        for (int x : new int[]{-5, 0, 5}) for (int y = 7; y <= 8; y++) h.set(x, y, 0, StanleyBlock.of(StanleyBlock.Kind.SHUTTERS, Direction.NORTH));
        return h.box(-7, 7, 1, 7, 7, 17, siding).doorway();
    }

    /** The courtyard's archway, closed down to one door; the lamp behind the lit window over it and the dark behind the others. */
    private static HouseShape archway() {
        var brick = s(Blocks.BRICKS);
        var h = new HouseShape(brick, brick).frame(HouseFrontBlock.post(BROWN), HouseFrontBlock.beam(BROWN)).box(-7, 7, 1, 7, 7, 17, brick);
        for (int y = 6; y <= 7; y++) h.set(-5, y, 1, s(Blocks.SHROOMLIGHT)).set(5, y, 1, s(Blocks.BLACK_CONCRETE));
        return h.doorway();
    }

    private static BlockState stair(Block block, Direction rises) { return s(block).setValue(StairBlock.FACING, rises).setValue(StairBlock.HALF, Half.TOP); }

    /** Inside the farm's barn: a boarded partition across it, and a hayloft over what is behind it. */
    private static HouseShape tackRoom() {
        var post = log(Blocks.DARK_OAK_LOG, Direction.Axis.Y);
        var h = new HouseShape(s(Blocks.SPRUCE_PLANKS), s(Blocks.SPRUCE_PLANKS)).box(-7, 0, 0, 7, 6, 0, s(Blocks.SPRUCE_PLANKS)).box(-7, 7, 0, 7, 7, 0, log(Blocks.DARK_OAK_LOG, X)).box(-7, 7, 1, 7, 7, 17, s(Blocks.SPRUCE_PLANKS))
                .frame(HouseFrontBlock.post(BROWN), HouseFrontBlock.beam(BROWN));
        for (int x : new int[]{-7, -2, 2, 7}) h.box(x, 0, 0, x, 6, 0, post);
        for (int[] at : new int[][]{{-5, 2}, {-4, 2}, {-5, 3}, {-4, 3}, {-6, 3}, {3, 1}, {4, 2}, {5, 2}, {5, 3}, {4, 3}}) h.stand(at[0], 8, at[1], log(Blocks.HAY_BLOCK, (at[0] + at[1]) % 2 == 0 ? X : Z));
        for (int[] at : new int[][]{{-5, 3}, {-4, 3}, {5, 3}}) h.stand(at[0], 9, at[1], log(Blocks.HAY_BLOCK, Direction.Axis.Y));
        return h.doorway();
    }

    /** The House's own back wall, as the yards have it: its white boards, two rows of dark windows, so far to either side of the door as {@code window} says. */
    private static HouseShape backOfTheHouse(int half, int high, int window) {
        var boards = YardRooms.mat("clapboard");
        var h = new HouseShape(boards, s(Blocks.GRASS_BLOCK)).box(-half, 0, 0, half, high - 1, 0, boards).box(-half - 1, high, 0, half + 1, high, 0, s(Blocks.DARK_OAK_SLAB))
                .frame(HouseFrontBlock.post(WHITE), HouseFrontBlock.beam(WHITE));
        for (int x : new int[]{-window, window}) { h.window(x, 1, CURTAIN_LOW, WHITE); h.window(x, 5, CURTAIN_LOW, WHITE); }
        return h.box(-7, 7, 1, 7, 7, 17, boards).doorway();
    }

    /** 0.4.851: the same with the reunion's other two doors in it (YardReturns), and its windows between the three. It had gone up over them, and nobody who came out by one could get back to it. */
    private static HouseShape threeDoors() {
        var h = backOfTheHouse(9, 9, 3);
        for (int x : new int[]{-6, 6}) h.frame(x, HouseFrontBlock.post(WHITE), HouseFrontBlock.beam(WHITE)).opening(x);
        return h;
    }

    /**
     * A door let into a tall hedge two blocks deep, in a frame of its own, and the hedge behind it. The first of the two is cut open before the door, {@code half}
     * to either side; from {@code low} to {@code high} it is closed again, and to a width of three below that: one of leaves alone can be seen through. The white
     * ones stand in a little boarded entry.
     */
    private static HouseShape hedge(HouseFrontBlock.Coat coat, int half, int low, int high) {
        var leaves = YardRooms.leaves();
        var h = new HouseShape(s(Blocks.MOSS_BLOCK), s(Blocks.GRASS_BLOCK)).frame(HouseFrontBlock.post(coat), HouseFrontBlock.beam(coat))
                .box(-1, 3, 0, 1, coat == WHITE ? 3 : high, 0, coat == WHITE ? YardRooms.mat("clapboard") : leaves).box(-7, 7, 1, 7, 7, 17, leaves);
        h.box(-half, low, -1, half, high, -1, leaves);
        if (half > 1) h.box(-half, 0, -1, -2, low - 1, -1, leaves).box(2, 0, -1, half, low - 1, -1, leaves);
        return h.doorway();
    }

    /** The shed at the head of the stockyard, standing in the hedge, which is one block deep there and no deeper: the stair to the loading platform begins right before it. */
    private static HouseShape stockShed() {
        var boards = s(Blocks.SPRUCE_PLANKS);
        var h = new HouseShape(boards, s(Blocks.GRASS_BLOCK)).frame(HouseFrontBlock.post(BROWN), HouseFrontBlock.beam(BROWN)).leaves(-6, 0, BROWN).small(4, 2, SQUARE, BROWN);
        for (int x = -7; x <= 7; x++) for (int y = 0; y <= 6; y++) h.add(x, y, 0, boards);
        return h.box(-7, 7, 0, 7, 7, 17, half(Blocks.DARK_OAK_SLAB, SlabType.DOUBLE)).doorway();
    }

    /** A stump of the old red rock, standing out of the dunes. */
    private static HouseShape butte() {
        HouseShape.Rise rise = (x, z) -> {
            int side = Math.max(0, Math.abs(x) - 7), back = Math.max(0, z - 10);
            double rock = 8 - 2 * side - 2 * ((back + 1) / 2);
            // The dunes to either side go on behind it, in steps of two (Landscapes.dunes).
            double dune = z <= 0 ? 0 : 2 * (int) Math.max(0, Math.min(6, (Math.min(Math.abs(x) > 8 ? z : z - 10, 52 - Math.abs(x)) * .9 + 1.5) / 2));
            return Math.max(rock, dune);
        };
        return new HouseShape(s(Blocks.RED_SANDSTONE), s(Blocks.RED_SAND)).box(-10, -1, 0, 10, -1, 0, s(Blocks.RED_SAND)).box(-10, -3, 0, 10, -2, 0, s(Blocks.RED_SANDSTONE)).mass(-10, 10, 0, 17, rise, (x, y, z, down) ->
                y < -1 ? s(Blocks.RED_SANDSTONE) : down == 0 ? s(Blocks.RED_SAND) : y == 4 || y == 1 && x * x > 9 ? s(Blocks.SMOOTH_RED_SANDSTONE) : s(Blocks.RED_SANDSTONE));
    }

    /** The mountain goes on behind the hut that was built against it. */
    private static HouseShape cliff() {
        HouseShape.Rise rise = (x, z) -> z == 0 ? (Math.abs(x) <= 6 ? 10 : 0) : Math.max(z <= 10 ? 8 : 0, 11.5 - .9 * Math.max(0, z - 2) + 2 * (LakeHouseShore.drift(x, z, 4, 5) - .5));
        var h = new HouseShape(s(Blocks.DEEPSLATE), CitySite.mat("snow")).mass(-9, 9, 0, 17, rise, (x, y, z, down) -> down == 0 ? CitySite.mat("snow") : CitySite.rock(x, y, z));
        // The hut keeps its roof; its back wall is boards.
        return h.without(-6, 4, 0, 6, 4, 0).without(-5, 0, 0, 5, 3, 0).box(-4, 0, 0, 4, 3, 0, CitySite.mat("boards")).doorway();
    }
}

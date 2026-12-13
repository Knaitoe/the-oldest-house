package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/**
 * The places doors lead to.
 *
 * Every place is laid out the same way, relative to its base: its entry door
 * stands at (0, 0, +1) facing south, the room lies north of it (z at most
 * 0), and south of the door (z from 2) is its vestibule, the stretch of
 * wherever the player came from that is copied in behind them each time
 * they arrive (see {@link LabyrinthDoors}). Where a place is carved is
 * decided by {@link LabyrinthPlaces}: in a slot above the manor, in the
 * House dimension, so nothing ever has to load.
 *
 * The impossible hallway's far end is a place too: its door is set into the
 * hallway's far wall when the hallway opens.
 */
public enum LabyrinthPlace {
    /** The gray: where the hallway's far door leads, with three doors the dealer deals. */
    JUNCTION("junction", Kind.GRAY, 0, new BoundingBox(-5, -1, -13, 5, 5, 0), List.of(
            new DoorSpec("entry", new BlockPos(0, 0, 1), Direction.SOUTH, LabyrinthData.RETURN),
            new DoorSpec("west", new BlockPos(-5, 0, -6), Direction.EAST, LabyrinthData.DEALT),
            new DoorSpec("east", new BlockPos(5, 0, -6), Direction.WEST, LabyrinthData.DEALT),
            new DoorSpec("north", new BlockPos(0, 0, -13), Direction.SOUTH, LabyrinthData.DEALT)
    ), Made.DRESSED),
    /** The first physical maze: branching halls, dead ends and a way onward. */
    GRAY_CORRIDOR("gray_corridor", Kind.GRAY, 1, new BoundingBox(-13, -1, -28, 13, 4, 0), List.of(
            new DoorSpec("entry", new BlockPos(0, 0, 1), Direction.SOUTH, LabyrinthData.RETURN),
            new DoorSpec("far", new BlockPos(0, 0, -28), Direction.SOUTH, LabyrinthData.DEALT)
    ), Made.DRESSED),
    /** The Tell-Tale Heart: a one-shot vignette. */
    FLOORBOARDS("floorboards", Kind.ONE_SHOT, 2, new BoundingBox(-6, -3, -10, 6, 4, 0), List.of(
            new DoorSpec("entry", new BlockPos(0, 0, 1), Direction.SOUTH, LabyrinthData.RETURN)
    ), Made.DRESSED),
    /**
     * Hill House's Red Room: a copy of the player's own room, recurring. Its
     * room box is the most a copy may take up (see {@link RedRoom}); the
     * copy's own doorway is at (0, 0, 0).
     */
    RED_ROOM("red_room", Kind.RECURRING, 3, new BoundingBox(-15, -3, -15, 15, 9, 0), List.of(
            new DoorSpec("entry", new BlockPos(0, 0, 1), Direction.SOUTH, LabyrinthData.RETURN)
    )),
    /** The Conjuring: hide-and-clap, a one-shot vignette. */
    HIDE_AND_CLAP("hide_and_clap", Kind.ONE_SHOT, 4, new BoundingBox(-6, -1, -13, 6, 4, 0), List.of(
            new DoorSpec("entry", new BlockPos(0, 0, 1), Direction.SOUTH, LabyrinthData.RETURN)
    ), Made.DRESSED),
    /** The long hallway: a testable seamless loop with a bounded occupied-time fallback (see {@link LabyrinthLoops}). */
    LONG_HALLWAY("long_hallway", Kind.GRAY, 5, new BoundingBox(-2, -1, -49, 14, 3, 0), List.of(
            new DoorSpec("entry", new BlockPos(0, 0, 1), Direction.SOUTH, LabyrinthData.RETURN),
            new DoorSpec("far", new BlockPos(12, 0, -45), Direction.SOUTH, LabyrinthData.DEALT)
    ), Made.DRESSED),
    /** The spiral staircase: longer to climb than to descend. */
    SPIRAL_STAIR("spiral_stair", Kind.GRAY, 6, new BoundingBox(-2, -1, -4, 2, 18, 0), List.of(
            new DoorSpec("entry", new BlockPos(0, 0, 1), Direction.SOUTH, LabyrinthData.RETURN),
            new DoorSpec("far", new BlockPos(0, 16, 0), Direction.NORTH, LabyrinthData.DEALT)
    ), Made.DRESSED),
    /** The hotel hallway: numbered doors, all locked, the numbers climbing and repeating. */
    HOTEL_HALLWAY("hotel_hallway", Kind.GRAY, 7, new BoundingBox(-2, -1, -49, 14, 3, 0), hotelDoors(), Made.DRESSED),
    /** Poltergeist: the model home, with the kid's-room window onto a yard (x -23..-9). See {@link ModelHome}. */
    MODEL_HOME("model_home", Kind.MULTI_VISIT, 8, new BoundingBox(-23, -1, -21, 9, 10, 0), List.of(
            new DoorSpec("entry", new BlockPos(0, 0, 1), Direction.SOUTH, LabyrinthData.RETURN)
    )),
    /** Mr Harrigan's Phone: reading, the funeral, then the artifact that follows the player home. */
    HARRIGAN("harrigan", Kind.MULTI_VISIT, 9, new BoundingBox(-8, -1, -25, 8, 7, 1), List.of(
            new DoorSpec("entry", new BlockPos(0, 0, 1), Direction.SOUTH, LabyrinthData.RETURN)
    ), Made.DRESSED),
    /** A submerged gray corridor with deliberately spaced air chimneys. */
    FLOODED_PASSAGE("flooded_passage", Kind.GRAY, 10, new BoundingBox(-8, -3, -28, 8, 6, 0), List.of(
            new DoorSpec("entry", new BlockPos(0, 0, 1), Direction.SOUTH, LabyrinthData.RETURN),
            new DoorSpec("far", new BlockPos(0, 0, -28), Direction.SOUTH, LabyrinthData.DEALT)
    ), Made.DRESSED),
    /** A raised broken route: missing the span hurts, but a lower recovery path remains. */
    FRACTURED_WALKWAY("fractured_walkway", Kind.GRAY, 11, new BoundingBox(-4, -1, -28, 4, 10, 0), List.of(
            new DoorSpec("entry", new BlockPos(0, 0, 1), Direction.SOUTH, LabyrinthData.RETURN),
            new DoorSpec("far", new BlockPos(0, 7, -28), Direction.SOUTH, LabyrinthData.DEALT)
    ), Made.DRESSED),
    /** A broad corridor that audibly presses inward until only its center line remains. */
    COMPRESSION_PASSAGE("compression_passage", Kind.GRAY, 12, new BoundingBox(-3, -1, -28, 3, 4, 0), List.of(
            new DoorSpec("entry", new BlockPos(0, 0, 1), Direction.SOUTH, LabyrinthData.RETURN),
            new DoorSpec("far", new BlockPos(0, 0, -28), Direction.SOUTH, LabyrinthData.DEALT)
    ), Made.DRESSED),
    /** A corridor whose far door refuses to become as close as it looks. */
    FALSE_DISTANCE("false_distance", Kind.GRAY, 13, new BoundingBox(-2, -1, -34, 2, 4, 0), List.of(
            new DoorSpec("entry", new BlockPos(0, 0, 1), Direction.SOUTH, LabyrinthData.RETURN),
            new DoorSpec("far", new BlockPos(0, 0, -34), Direction.SOUTH, LabyrinthData.DEALT)
    ), Made.DRESSED),
    /** A dim stretch that consumes the light sources brought into it. */
    LIGHT_SINK("light_sink", Kind.GRAY, 14, new BoundingBox(-3, -1, -28, 3, 4, 0), List.of(
            new DoorSpec("entry", new BlockPos(0, 0, 1), Direction.SOUTH, LabyrinthData.RETURN),
            new DoorSpec("far", new BlockPos(0, 0, -28), Direction.SOUTH, LabyrinthData.DEALT)
    ), Made.DRESSED),
    /** One exit, three possible walls; it moves only when nobody sees it. */
    MOVING_THRESHOLD("moving_threshold", Kind.GRAY, 15, new BoundingBox(-8, -1, -15, 8, 5, 0), List.of(
            new DoorSpec("entry", new BlockPos(0, 0, 1), Direction.SOUTH, LabyrinthData.RETURN),
            new DoorSpec("north", new BlockPos(0, 0, -15), Direction.SOUTH, LabyrinthData.DEALT),
            new DoorSpec("west", new BlockPos(-8, 0, -8), Direction.EAST, LabyrinthData.DEALT),
            new DoorSpec("east", new BlockPos(8, 0, -8), Direction.WEST, LabyrinthData.DEALT)
    ), Made.DRESSED),
    /** Three identical exits: two return to the same room, one actually advances. */
    DUPLICATE_PASSAGE("duplicate_passage", Kind.GRAY, 16, new BoundingBox(-8, -1, -15, 8, 5, 0), List.of(
            new DoorSpec("entry", new BlockPos(0, 0, 1), Direction.SOUTH, LabyrinthData.RETURN),
            new DoorSpec("north", new BlockPos(0, 0, -15), Direction.SOUTH, LabyrinthData.DEALT),
            new DoorSpec("west", new BlockPos(-8, 0, -8), Direction.EAST, LabyrinthData.DEALT),
            new DoorSpec("east", new BlockPos(8, 0, -8), Direction.WEST, LabyrinthData.DEALT)
    ), Made.DRESSED),
    /** Sideways gravity drags the player toward a shallow recovery trench. */
    GRAVITY_DRIFT("gravity_drift", Kind.GRAY, 17, new BoundingBox(-5, -6, -28, 4, 6, 0), List.of(
            new DoorSpec("entry", new BlockPos(0, 0, 1), Direction.SOUTH, LabyrinthData.RETURN),
            new DoorSpec("far", new BlockPos(0, 0, -28), Direction.SOUTH, LabyrinthData.DEALT)
    ), Made.DRESSED),
    /** An abandoned explorer camp: finite supplies and one real chance to recover. */
    EXPLORER_CAMP("explorer_camp", Kind.GRAY, 18, new BoundingBox(-6, -1, -15, 6, 5, 0), List.of(
            new DoorSpec("entry", new BlockPos(0, 0, 1), Direction.SOUTH, LabyrinthData.RETURN),
            new DoorSpec("far", new BlockPos(0, 0, -15), Direction.SOUTH, LabyrinthData.DEALT)
    ), Made.DRESSED),
    /** The Mother's den: a recurring anchor, never exhausted by completion. */
    MOTHER_DEN("mother_of_strays", Kind.RECURRING, 19, new BoundingBox(-10, -4, -25, 10, 13, 0), List.of(
            new DoorSpec("entry", new BlockPos(0, 0, 1), Direction.SOUTH, LabyrinthData.RETURN)
    ), Made.DRESSED),
    /** A larger maze, with one pair of distant, identical bends sewn together. */
    FOLDED_MAZE("folded_maze", Kind.GRAY, 20, new BoundingBox(-19, -1, -66, 19, 4, 0), List.of(
            new DoorSpec("entry", new BlockPos(0, 0, 1), Direction.SOUTH, LabyrinthData.RETURN),
            new DoorSpec("north", new BlockPos(0, 0, -66), Direction.SOUTH, LabyrinthData.DEALT),
            new DoorSpec("west", new BlockPos(-19, 0, -18), Direction.EAST, LabyrinthData.DEALT),
            new DoorSpec("east", new BlockPos(19, 0, -18), Direction.WEST, LabyrinthData.DEALT)
    ), Made.DRESSED),
    /** Two fold pairs rotate the player's route as well as changing adjacency. */
    DEEP_MAZE("deep_maze", Kind.GRAY, 21, new BoundingBox(-25, -1, -76, 25, 4, 0), List.of(
            new DoorSpec("entry", new BlockPos(0, 0, 1), Direction.SOUTH, LabyrinthData.RETURN),
            new DoorSpec("north", new BlockPos(0, 0, -76), Direction.SOUTH, LabyrinthData.DEALT),
            new DoorSpec("west", new BlockPos(-25, 0, -23), Direction.EAST, LabyrinthData.DEALT),
            new DoorSpec("east", new BlockPos(25, 0, -23), Direction.WEST, LabyrinthData.DEALT)
    ), Made.DRESSED),
    /** The widest maze: six hidden crossings, more cycles and longer backtracking. */
    ABYSS_MAZE("abyss_maze", Kind.GRAY, 22, new BoundingBox(-37, -1, -86, 37, 4, 0), List.of(
            new DoorSpec("entry", new BlockPos(0, 0, 1), Direction.SOUTH, LabyrinthData.RETURN),
            new DoorSpec("north", new BlockPos(0, 0, -86), Direction.SOUTH, LabyrinthData.DEALT),
            new DoorSpec("west", new BlockPos(-37, 0, -28), Direction.EAST, LabyrinthData.DEALT),
            new DoorSpec("east", new BlockPos(37, 0, -28), Direction.WEST, LabyrinthData.DEALT)
    ), Made.DRESSED),
    /** Ordinary connected hallways. Doorways belong at destinations, rather than filling every wall. */
    STRAIGHT_HALL("straight_hall", Kind.GRAY, 23, new BoundingBox(-7, -1, -36, 7, 4, 0), List.of(
            new DoorSpec("entry", new BlockPos(0, 0, 1), Direction.SOUTH, LabyrinthData.RETURN),
            new DoorSpec("far", new BlockPos(0, 0, -36), Direction.SOUTH, LabyrinthData.DEALT)
    ), Made.DRESSED),
    BENT_HALL("bent_hall", Kind.GRAY, 24, new BoundingBox(-17, -1, -33, 7, 4, 0), List.of(
            new DoorSpec("entry", new BlockPos(0, 0, 1), Direction.SOUTH, LabyrinthData.RETURN),
            new DoorSpec("far", new BlockPos(-15, 0, -33), Direction.SOUTH, LabyrinthData.DEALT)
    ), Made.DRESSED),
    CROSS_HALL("cross_hall", Kind.GRAY, 25, new BoundingBox(-15, -1, -32, 15, 5, 0), List.of(
            new DoorSpec("entry", new BlockPos(0, 0, 1), Direction.SOUTH, LabyrinthData.RETURN),
            new DoorSpec("west", new BlockPos(-15, 0, -15), Direction.EAST, LabyrinthData.DEALT),
            new DoorSpec("east", new BlockPos(15, 0, -15), Direction.WEST, LabyrinthData.DEALT),
            new DoorSpec("far", new BlockPos(0, 0, -32), Direction.SOUTH, LabyrinthData.DEALT)
    ), Made.DRESSED),
    /** A quiet waiting room, with chairs and a small finite cache. */
    QUIET_ROOM("quiet_room", Kind.GRAY, 26, new BoundingBox(-6, -1, -15, 6, 5, 0), List.of(
            new DoorSpec("entry", new BlockPos(0, 0, 1), Direction.SOUTH, LabyrinthData.RETURN),
            new DoorSpec("far", new BlockPos(0, 0, -15), Direction.SOUTH, LabyrinthData.DEALT)
    ), Made.DRESSED),
    /** Indian Lake: Proofrock on the bank, its high school's essays, then the drowned church (0.4.67: the whole town). */
    DROWNED_TOWN("drowned_town", Kind.MULTI_VISIT, 27, new BoundingBox(-64, -13, -128, 64, 8, 0), List.of(
            new DoorSpec("entry", new BlockPos(0, 0, 1), Direction.SOUTH, LabyrinthData.RETURN)
    ), Made.DRESSED),
    /** Indian Lake: a congregation kept fresh by the lake. */
    PRESERVED_CAVE("preserved_cave", Kind.MULTI_VISIT, 28, new BoundingBox(-15, -3, -47, 15, 10, 0), List.of(
            new DoorSpec("entry", new BlockPos(0, 0, 1), Direction.SOUTH, LabyrinthData.RETURN)
    ), Made.DRESSED),
    /** A personal recollection, available only after the shore hunt. */
    SHALLOWS("shallows", Kind.ONE_SHOT, 29, new BoundingBox(-18, -4, -36, 18, 10, 0), List.of(
            new DoorSpec("entry", new BlockPos(0, 0, 1), Direction.SOUTH, LabyrinthData.RETURN)
    ), Made.DRESSED),
    /** The recording that survives its recorder. Personal, like the Shallows recollection. */
    PHONE_CANOE("phone_canoe", Kind.ONE_SHOT, 30, new BoundingBox(-26,-4,-60,26,10,0), List.of(
            new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN)
    ), Made.DRESSED),
    /** Anansi's Goatman: the latecomer's path, one extra child, and a closed trailer door. */
    GOATMAN("goatman",Kind.ONE_SHOT,31,new BoundingBox(-23,-1,-82,23,13,0),List.of(
            new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN)
    ), Made.DRESSED),
    /** A worked opening, a tight squeeze, and the line that leads back. */
    TED_CAVER("ted_caver",Kind.MULTI_VISIT,32,new BoundingBox(-9,-4,-60,9,8,0),List.of(
            new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN)
    ), Made.DRESSED),
    ZAMPANO_COURTYARD("zampano_courtyard",Kind.RECURRING,33,new BoundingBox(-15,-1,-41,15,16,0),List.of(new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),new DoorSpec("apartment_west",new BlockPos(-12,0,-8),Direction.EAST,LabyrinthData.DEALT),new DoorSpec("apartment_east",new BlockPos(12,0,-8),Direction.WEST,LabyrinthData.DEALT))),
    WHALE("whale",Kind.MULTI_VISIT,34,new BoundingBox(-14,-1,-33,14,17,0),List.of(new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN)), Made.DRESSED),
    BARN_WELL("barn_well",Kind.ONE_SHOT,35,new BoundingBox(-17,-13,-39,17,8,0),List.of(new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN))),
    PLAIN("plain",Kind.ONE_SHOT,36,new BoundingBox(-30,-1,-65,30,16,0),List.of(new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN)), Made.DRESSED),
    HOSPITAL("hospital",Kind.MULTI_VISIT,37,new BoundingBox(-10,-1,-24,10,7,0),List.of(new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN))),
    KAREN_ROOM("karen_room",Kind.RECURRING,38,new BoundingBox(-10,-1,-19,10,7,0),List.of(new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN))),
    HOLLOWAY_CAMP("holloway_camp",Kind.MULTI_VISIT,39,new BoundingBox(-11,-1,-71,11,7,0),List.of(
            new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
            new DoorSpec("service",new BlockPos(-7,0,-70),Direction.NORTH,LabyrinthData.RETURN)), Made.DRESSED),
    SEANCE("seance",Kind.ONE_SHOT,40,new BoundingBox(-11,-1,-32,11,7,0),List.of(new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN)), Made.DRESSED),
    WALLPAPER_NURSERY("wallpaper_nursery",Kind.MULTI_VISIT,41,new BoundingBox(-10,-1,-28,10,7,0),List.of(new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN)), Made.DRESSED),
    BLIND_STRETCH("blind_stretch",Kind.GRAY,42,new BoundingBox(-13,-1,-42,13,4,0),List.of(new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),new DoorSpec("far",new BlockPos(0,0,-41),Direction.SOUTH,LabyrinthData.DEALT)), Made.DRESSED),
    /** The hotel (0.4.105): its guest corridor's end door into the numbered corridor, the back door, and the staff entrance out. */
    HOTEL("hotel",Kind.RECURRING,43,new BoundingBox(-29,-5,-68,29,14,0),List.of(new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),new DoorSpec("numbers",new BlockPos(-14,6,-45),Direction.SOUTH,"place:hotel_hallway"),new DoorSpec("grounds",new BlockPos(0,0,-67),Direction.SOUTH,"place:hotel_grounds"),new DoorSpec("service",new BlockPos(-10,0,-67),Direction.SOUTH,LabyrinthData.DEALT))),
    HOTEL_GROUNDS("hotel_grounds",Kind.GRAY,44,new BoundingBox(-28,-3,-68,28,14,0),List.of(new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN))),
    HILL_NURSERY("hill_nursery",Kind.ONE_SHOT,45,new BoundingBox(-15,-5,-44,15,12,0),literaryEntry(), Made.DRESSED),
    MINIATURES("miniatures",Kind.MULTI_VISIT,46,new BoundingBox(-15,-1,-31,15,9,0),literaryEntry(), Made.DRESSED),
    MASQUE("masque",Kind.ONE_SHOT,47,new BoundingBox(-12,-1,-78,12,11,0),literaryEntry()),
    USHER("usher",Kind.MULTI_VISIT,48,new BoundingBox(-18,-4,-42,18,13,0),literaryEntry()),
    WINCHESTER("winchester",Kind.ONE_SHOT,49,new BoundingBox(-31,-1,-78,31,17,0),literaryEntry()),
    CHILD_ROOM("child_room",Kind.ONE_SHOT,50,new BoundingBox(-12,-5,-25,12,8,0),literaryEntry()), // 0.4.74: down to the basement
    CRIMSON_HALL("crimson_hall",Kind.MULTI_VISIT,51,new BoundingBox(-19,-1,-44,19,15,0),literaryEntry(), Made.DRESSED),
    BLY_ROUTE("bly_route",Kind.RECURRING,52,new BoundingBox(-13,-5,-54,13,10,0),literaryEntry()),
    ELK_LOT("elk_lot",Kind.ONE_SHOT,53,new BoundingBox(-35,-3,-113,35,17,0),literaryEntry()),
    ELK_FAN("elk_fan",Kind.MULTI_VISIT,54,new BoundingBox(-12,-1,-29,12,11,0),literaryEntry(), Made.DRESSED),
    MAPPING_INTERIOR("mapping_interior",Kind.MULTI_VISIT,55,new BoundingBox(-22,-6,-79,22,15,0),literaryEntry()),
    HOLY_RABBIT("holy_rabbit",Kind.ONE_SHOT,56,new BoundingBox(-35,-5,-126,35,26,0),literaryEntry(), Made.DRESSED),
    CONFESSION("confession",Kind.MULTI_VISIT,57,new BoundingBox(-13,-1,-34,13,11,0),literaryEntry(), Made.DRESSED),
    /** Two stages (0.4.50): the yacht moored under the bluff, then the stream woods and the cave of carcasses; the crew's gate leads back. */
    ELK_CARCASSES("elk_carcasses",Kind.ONE_SHOT,58,new BoundingBox(-64,-9,-250,64,24,0),List.of(
            new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
            new DoorSpec("service",new BlockPos(44,11,-247),Direction.SOUTH,LabyrinthData.DEALT)), Made.DRESSED),
    COSTUME_NIGHT("costume_night",Kind.ONE_SHOT,59,new BoundingBox(-33,-6,-77,33,18,0),literaryEntry()),
    MOVIE_NIGHT("movie_night",Kind.ONE_SHOT,60,new BoundingBox(-35,-12,-93,35,18,0),literaryEntry()),
    WINTER_LAKE("winter_lake",Kind.ONE_SHOT,61,new BoundingBox(-35,-12,-87,35,18,0),literaryEntry()),
    CAMP_BLOOD("camp_blood",Kind.ONE_SHOT,62,new BoundingBox(-33,-3,-104,33,19,0),literaryEntry(), Made.DRESSED),
    DEVILS_ROCK("devils_rock",Kind.MULTI_VISIT,63,new BoundingBox(-34,-6,-124,34,18,0),literaryEntry()), // 0.4.201: the Sandersons' house and the park behind it
    WHEEL("wheel",Kind.MULTI_VISIT,64,new BoundingBox(-27,-1,-65,27,13,0),literaryEntry()),
    GHOSTS_SET("ghosts_set",Kind.MULTI_VISIT,65,new BoundingBox(-12,-5,-27,12,12,0),literaryEntry()),
    END_WORLD_CABIN("end_world_cabin",Kind.ONE_SHOT,66,new BoundingBox(-31,-9,-81,31,19,0),literaryEntry(), Made.DRESSED),
    FAMILY_COPY("family_copy",Kind.MULTI_VISIT,67,new BoundingBox(-34,-17,-71,34,33,0),literaryEntry()),
    OLD_CABIN("old_cabin",Kind.RECURRING,68,new BoundingBox(-12,-9,-29,12,17,0),literaryEntry()),
    /** The deep tier turns to stone: a long vaulted gallery with a side way. */
    STONE_GALLERY("stone_gallery", Kind.GRAY, 69, new BoundingBox(-5, -1, -42, 5, 7, 0), List.of(
            new DoorSpec("entry", new BlockPos(0, 0, 1), Direction.SOUTH, LabyrinthData.RETURN),
            new DoorSpec("side", new BlockPos(4, 0, -21), Direction.WEST, LabyrinthData.DEALT),
            new DoorSpec("far", new BlockPos(0, 0, -42), Direction.SOUTH, LabyrinthData.DEALT)
    ), Made.DRESSED),
    /** A pillared stone crossing around a dry fountain. */
    STONE_CROSSING("stone_crossing", Kind.GRAY, 70, new BoundingBox(-12, -1, -26, 12, 8, 0), List.of(
            new DoorSpec("entry", new BlockPos(0, 0, 1), Direction.SOUTH, LabyrinthData.RETURN),
            new DoorSpec("west", new BlockPos(-12, 0, -13), Direction.EAST, LabyrinthData.DEALT),
            new DoorSpec("east", new BlockPos(12, 0, -13), Direction.WEST, LabyrinthData.DEALT),
            new DoorSpec("far", new BlockPos(0, 0, -26), Direction.SOUTH, LabyrinthData.DEALT)
    ), Made.DRESSED),
    /** A stone stair that physically descends before the way goes on. */
    STONE_DESCENT("stone_descent", Kind.GRAY, 71, new BoundingBox(-4, -5, -34, 4, 6, 0), List.of(
            new DoorSpec("entry", new BlockPos(0, 0, 1), Direction.SOUTH, LabyrinthData.RETURN),
            new DoorSpec("far", new BlockPos(0, -4, -34), Direction.SOUTH, LabyrinthData.DEALT)
    ), Made.DRESSED),
    /** Familiar additions keep their own physical addresses; existing halls are never rebuilt. */
    ALCOVE_HALL("alcove_hall", Kind.GRAY, 72, new BoundingBox(-8,-1,-42,8,6,0), List.of(
            new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
            new DoorSpec("side",new BlockPos(-8,0,-17),Direction.EAST,LabyrinthData.DEALT),
            new DoorSpec("far",new BlockPos(0,0,-42),Direction.SOUTH,LabyrinthData.DEALT)), Made.DRESSED),
    OFFSET_HALL("offset_hall", Kind.GRAY, 73, new BoundingBox(-5,-1,-40,10,6,0), List.of(
            new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
            new DoorSpec("far",new BlockPos(4,0,-40),Direction.SOUTH,LabyrinthData.DEALT)), Made.DRESSED),
    SERVICE_LANDING("service_landing", Kind.GRAY, 74, new BoundingBox(-11,-1,-31,11,6,0), List.of(
            new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
            new DoorSpec("side",new BlockPos(-11,0,-16),Direction.EAST,LabyrinthData.DEALT),
            new DoorSpec("far",new BlockPos(0,0,-31),Direction.SOUTH,LabyrinthData.DEALT)), Made.DRESSED),
    STONE_ARCADE("stone_arcade", Kind.GRAY, 75, new BoundingBox(-6,-1,-40,6,8,0), List.of(
            new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
            new DoorSpec("far",new BlockPos(0,0,-40),Direction.SOUTH,LabyrinthData.DEALT)), Made.DRESSED),
    STONE_BEND("stone_bend", Kind.GRAY, 76, new BoundingBox(-12,-1,-36,6,7,0), List.of(
            new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
            new DoorSpec("far",new BlockPos(-9,0,-36),Direction.SOUTH,LabyrinthData.DEALT)), Made.DRESSED),
    STONE_LANDING("stone_landing", Kind.GRAY, 77, new BoundingBox(-12,-1,-28,12,8,0), List.of(
            new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
            new DoorSpec("side",new BlockPos(12,0,-16),Direction.WEST,LabyrinthData.DEALT),
            new DoorSpec("far",new BlockPos(0,0,-28),Direction.SOUTH,LabyrinthData.DEALT)), Made.DRESSED),
    /** 0.4.80: appended hazards; every older physical address remains exact. */
    COLD_STORE("cold_store",Kind.GRAY,78,new BoundingBox(-5,-2,-43,5,6,0),grayDoors(0,0,-43)),
    LISTING_HALL("listing_hall",Kind.GRAY,79,new BoundingBox(-5,-3,-43,5,5,0),grayDoors(0,0,-43)),
    QUIET_HALL("quiet_hall",Kind.GRAY,80,new BoundingBox(-5,-3,-43,5,7,0),grayDoors(0,0,-43)),
    UNWATCHED_MAZE("unwatched_maze",Kind.GRAY,81,new BoundingBox(-16,-1,-35,16,5,0),grayDoors(2,0,-35)),
    MIRROR_HALL("mirror_hall",Kind.GRAY,82,new BoundingBox(-25,-1,-42,8,5,0),threeDoors(-42,-4,0,4)),
    HEAVY_AND_LIGHT("heavy_and_light",Kind.GRAY,83,new BoundingBox(-7,-4,-44,7,7,0),grayDoors(0,0,-44)),
    NESTED_ROOMS("nested_rooms",Kind.GRAY,84,new BoundingBox(-7,-1,-43,7,7,0),grayDoors(0,0,-43)),
    COUNTING_STAIR("counting_stair",Kind.GRAY,85,new BoundingBox(-6,-1,-47,6,17,0),countingDoors()),
    BENT_CISTERN("bent_cistern",Kind.GRAY,86,new BoundingBox(-11,-4,-41,11,7,0),grayDoors(0,0,-41)),
    SPIRAL_WALKWAY("spiral_walkway",Kind.GRAY,87,new BoundingBox(-12,-4,-30,12,17,0),grayDoors(0,10,-30)),
    CORNER_PRESSURE("corner_pressure",Kind.GRAY,88,new BoundingBox(-19,-1,-18,4,5,0),List.of(new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),new DoorSpec("far",new BlockPos(-19,0,-14),Direction.EAST,LabyrinthData.DEALT))),
    RECEDING_HALL("receding_hall",Kind.GRAY,89,new BoundingBox(-3,-1,-66,3,5,0),grayDoors(0,0,-34)),
    LAST_SCONCE("last_sconce",Kind.GRAY,90,new BoundingBox(-9,-1,-35,9,5,0),grayDoors(0,0,-35)),
    WATCHED_THRESHOLD("watched_threshold",Kind.GRAY,91,new BoundingBox(-11,-1,-23,11,6,0),List.of(new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),new DoorSpec("north",new BlockPos(0,0,-23),Direction.SOUTH,LabyrinthData.DEALT),new DoorSpec("west",new BlockPos(-11,0,-12),Direction.EAST,LabyrinthData.DEALT),new DoorSpec("east",new BlockPos(11,0,-12),Direction.WEST,LabyrinthData.DEALT))),
    DUPLICATE_ROOMS("duplicate_rooms",Kind.GRAY,92,new BoundingBox(-7,-1,-43,7,6,0),List.of(new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),new DoorSpec("first",new BlockPos(7,0,-9),Direction.WEST,LabyrinthData.DEALT),new DoorSpec("second",new BlockPos(7,0,-23),Direction.WEST,LabyrinthData.DEALT),new DoorSpec("third",new BlockPos(7,0,-37),Direction.WEST,LabyrinthData.DEALT))),
    TURNING_GRAVITY("turning_gravity",Kind.GRAY,93,new BoundingBox(-13,-4,-29,13,6,0),grayDoors(0,0,-29)),
    /** Three Fingers (0.4.81): a cottage on the mill road, a soldier's withered paw and three wishes. Interior, multi-visit. */
    THREE_FINGERS("three_fingers",Kind.MULTI_VISIT,94,new BoundingBox(-14,-1,-34,14,10,0),literaryEntry()),
    /** An endless recurring dance room, without an authored Witness resolution. */
    NIGHTCLUB("nightclub",Kind.RECURRING,95,new BoundingBox(-16,-1,-49,16,9,0),literaryEntry()),
    /** The house at the bottom of the lake: a boathouse, a culvert and a house standing on a lake's bed. Outdoor, multi-visit. */
    LAKE_HOUSE("lake_house",Kind.MULTI_VISIT,96,new BoundingBox(LakeHouse.MIN_X,LakeHouse.MIN_Y,LakeHouse.MIN_Z,LakeHouse.MAX_X,LakeHouse.MAX_Y,0),literaryEntry()),
    /** A shared empty-lake aftermath; internal, never offered as another story. */
    LAKE_HOUSE_EMPTY("lake_house_empty",Kind.HALLWAY,97,new BoundingBox(LakeHouse.MIN_X,LakeHouse.MIN_Y,LakeHouse.MIN_Z,LakeHouse.MAX_X,LakeHouse.MAX_Y,0),literaryEntry()),
    /** Borrasca: one reader's four returns to the same town, never another reader's later town. */
    BORRASCA("borrasca",Kind.MULTI_VISIT,98,new BoundingBox(-44,-5,-460,44,52,0),literaryEntry()),
    /** Six original uncanny rooms (0.4.113); every earlier address remains unchanged. */
    PAINTED_INTERIOR("painted_interior",Kind.ONE_SHOT,99,new BoundingBox(-15,-3,-39,15,11,0),literaryEntry()),
    SECOND_WAITRESS("second_waitress",Kind.ONE_SHOT,100,new BoundingBox(-28,-4,-57,28,12,0),List.of(new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),new DoorSpec("till_exit",new BlockPos(-10,0,-6),Direction.WEST,LabyrinthData.RETURN))),
    TUNNEL_PERIPHERY("tunnel_periphery",Kind.ONE_SHOT,101,new BoundingBox(-5,-2,-147,5,8,0),literaryEntry()),
    MISSING_SLEEP("missing_sleep",Kind.ONE_SHOT,102,new BoundingBox(-11,-2,-31,11,12,0),literaryEntry()),
    LAYERED_MAN("layered_man",Kind.ONE_SHOT,103,new BoundingBox(-9,-7,-32,9,6,0),literaryEntry()),
    MOTION_LIGHT("motion_light",Kind.ONE_SHOT,104,new BoundingBox(-9,-2,-27,10,9,0),List.of(new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),new DoorSpec("service_exit",new BlockPos(8,0,-5),Direction.EAST,LabyrinthData.RETURN))),
    BACKSEAT("backseat",Kind.ONE_SHOT,105,new BoundingBox(-14,-3,-58,14,18,4),literaryEntry()),
    SILO("silo",Kind.ONE_SHOT,106,new BoundingBox(-12,-3,-12,12,69,16),List.of(new DoorSpec("entry",new BlockPos(0,0,13),Direction.SOUTH,LabyrinthData.RETURN))),
    READ_COATROOM("hall_coatrack",Kind.INTERLUDE,107,new BoundingBox(-8,-2,-16,8,6,4),List.of()),
    READ_PORCH("screen_door",Kind.INTERLUDE,108,new BoundingBox(-25,-4,-48,25,18,16),List.of()),
    READ_WAITING("waiting_chair",Kind.INTERLUDE,109,new BoundingBox(-11,-3,-19,11,7,5),List.of()),
    READ_BATHROOM("night_sink",Kind.INTERLUDE,110,new BoundingBox(-8,-3,-16,8,7,5),List.of()),
    READ_SHELTER("jukebox_shelter",Kind.INTERLUDE,111,new BoundingBox(-24,-6,-30,24,10,8),List.of()),
    /** 0.4.168: the kitchen table, the first quiet room. */
    READ_KITCHEN("kitchen_table",Kind.INTERLUDE,112,new BoundingBox(-7,-3,-17,8,6,5),List.of()),
    /** 0.4.782: Further Down, the knock hall, the seventh quiet room, met after the shelter and before the porch. */
    READ_FURTHER_DOWN("knock_hall",Kind.INTERLUDE,263,new BoundingBox(-4,-3,-45,4,6,5),List.of()),
    /** 0.4.173: the owner's Bloody Mary vignette, "Third Floor Girls'": a school hallway and the girls' bathroom off it. */
    DARE_IN_THE_DARK("dare_in_the_dark",Kind.ONE_SHOT,113,new BoundingBox(-4,-2,-29,14,5,0),literaryEntry()),
    /**
     * 0.4.197 (owner: "Design more hallways that are just hallways."): four plain plaster halls with nothing bled into them, built
     * by {@link HallVariations}. A hall with one jog and a side niche door; a hall that forks into two; a broad hall down a row
     * of pillars with a door off its side; and a hall that zigzags twice.
     */
    JOGGED_HALL("jogged_hall", Kind.GRAY, 114, new BoundingBox(-3,-1,-56,4,6,0), List.of(
            new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
            new DoorSpec("side",new BlockPos(-3,0,-14),Direction.EAST,LabyrinthData.DEALT),
            new DoorSpec("far",new BlockPos(2,0,-56),Direction.SOUTH,LabyrinthData.DEALT)), Made.DRESSED),
    FORKED_HALL("forked_hall", Kind.GRAY, 115, new BoundingBox(-12,-1,-31,12,6,0), List.of(
            new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
            new DoorSpec("left",new BlockPos(-10,0,-31),Direction.SOUTH,LabyrinthData.DEALT),
            new DoorSpec("right",new BlockPos(10,0,-31),Direction.SOUTH,LabyrinthData.DEALT)), Made.DRESSED),
    PILLAR_HALL("pillar_hall", Kind.GRAY, 116, new BoundingBox(-3,-1,-46,3,6,0), List.of(
            new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
            new DoorSpec("side",new BlockPos(3,0,-24),Direction.WEST,LabyrinthData.DEALT),
            new DoorSpec("far",new BlockPos(0,0,-46),Direction.SOUTH,LabyrinthData.DEALT)), Made.DRESSED),
    ZIGZAG_HALL("zigzag_hall", Kind.GRAY, 117, new BoundingBox(-2,-1,-44,10,6,0), List.of(
            new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
            new DoorSpec("far",new BlockPos(0,0,-44),Direction.SOUTH,LabyrinthData.DEALT)), Made.DRESSED),
    /**
     * 0.4.199 (owner: "You can add further variant hallways too - say, one with a massive ceiling and one with a crumbled floor
     * players have to 'parkour' across"). A plaster hall whose ceiling is fifteen blocks up, lamps hung on long chains below a
     * dark coffered ceiling; and a hall whose floor has fallen into a shallow cellar, crossed on what is left of the boards.
     */
    VAULTED_HALL("vaulted_hall", Kind.GRAY, 118, new BoundingBox(-4,-1,-42,4,17,0), List.of(
            new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
            new DoorSpec("side",new BlockPos(-4,0,-21),Direction.EAST,LabyrinthData.DEALT),
            new DoorSpec("far",new BlockPos(0,0,-42),Direction.SOUTH,LabyrinthData.DEALT)), Made.DRESSED),
    CRUMBLED_HALL("crumbled_hall", Kind.GRAY, 119, new BoundingBox(-3,-5,-39,3,6,0), List.of(
            new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
            new DoorSpec("far",new BlockPos(0,0,-39),Direction.SOUTH,LabyrinthData.DEALT)), Made.DRESSED),
    /**
     * 0.4.199, the first puzzle room (BorrowedLight): a dim dressing room whose far door has no handle until a lamp's beam,
     * turned by a dressing mirror on a scraped track, is laid on the brass sun beside it. It needs a sixteenth column.
     */
    BORROWED_LIGHT("borrowed_light", Kind.GRAY, 120, new BoundingBox(-7,-1,-22,7,6,0), List.of(
            new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
            new DoorSpec("far",new BlockPos(0,0,-22),Direction.SOUTH,LabyrinthData.DEALT))),
    /**
     * 0.4.199, the rest of the puzzle rooms (PuzzleRooms), each after Borrowed Light so no earlier address moves. The Service
     * Lift: a pantry whose dumbwaiter cage, raised by kitchen weights set in its counterweight pan, uncovers the way on.
     */
    SERVICE_LIFT("service_lift", Kind.GRAY, 121, new BoundingBox(-6,-1,-21,6,8,0), List.of(
            new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
            new DoorSpec("far",new BlockPos(0,0,-21),Direction.SOUTH,LabyrinthData.DEALT))),
    /** The Turning Landing: a square landing in a stairwell, turned a quarter at a time by a heavy handle, between the stairs and a door above. */
    TURNING_LANDING("turning_landing", Kind.GRAY, 122, new BoundingBox(-5,-4,-18,5,12,0), List.of(
            new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
            new DoorSpec("far",new BlockPos(0,4,-18),Direction.SOUTH,LabyrinthData.DEALT))),
    /** The lamp rooms, Borrowed Light's deep room: one beam through three rooms, seen through interior windows, reached the long way round. */
    LAMP_ROOMS("lamp_rooms", Kind.GRAY, 123, new BoundingBox(-12,-1,-29,12,6,0), List.of(
            new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
            new DoorSpec("far",new BlockPos(8,0,-29),Direction.SOUTH,LabyrinthData.DEALT))),
    /** The twin lifts, the Service Lift's deep room: two goods lifts on one counterweight, three floors, the door seen from the start. */
    TWIN_LIFT("twin_lift", Kind.GRAY, 124, new BoundingBox(-10,-3,-15,10,14,0), List.of(
            new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
            new DoorSpec("far",new BlockPos(0,10,-15),Direction.SOUTH,LabyrinthData.DEALT))),
    /** The turning stair, the Turning Landing's deep room: two landings in a tall stairwell, geared together. */
    TURNING_STAIR("turning_stair", Kind.GRAY, 125, new BoundingBox(-10,-4,-22,10,15,0), List.of(
            new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
            new DoorSpec("far",new BlockPos(3,10,-22),Direction.SOUTH,LabyrinthData.DEALT))),
    /** 0.4.199, the way out: a meadow outside that is not outside (WayOut). Dealt once to each reader; no Witness source. */
    WAY_OUT("way_out",Kind.ONE_SHOT,126,new BoundingBox(-60,-8,-116,60,24,0),List.of(new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN))),
    /** 0.4.200, Feet Up: the family house where the floor is lava, played from the big chair to the attic (FeetUp). Survival. */
    FEET_UP("feet_up",Kind.ONE_SHOT,127,new BoundingBox(-11,-1,-27,11,14,0),literaryEntry()),
    /** 0.4.202, the Whistlers in the Pines: a fire lookout over a snowbound clearing, and the forest of towers far to its north (LookoutTower, LookoutNight). Survival, four visits. */
    WHISTLERS("whistlers",Kind.MULTI_VISIT,128,new BoundingBox(-40,-8,-280,40,30,0),literaryEntry()),
    /** 0.4.203, Work print: a closed video rental shop, a tape with no label in its returns bin, and behind the back room the edit bay and the set of the film it holds (WorkPrintShop, WorkPrint). Survival, over seven House days. */
    WORK_PRINT("work_print",Kind.MULTI_VISIT,129,new BoundingBox(-18,-2,-42,12,7,0),literaryEntry()),
    /** 0.4.204, the Polaroid Trail: a back yard, the crawlspace next door, a neighbourhood cinema and a pine wood, each place a visit, every one photographed from where something stood and watched (PolaroidSite, PolaroidTrail). Understanding, four visits. */
    POLAROID_TRAIL("polaroid_trail",Kind.MULTI_VISIT,130,new BoundingBox(-26,-5,-152,26,18,0),literaryEntry()),
    /** 0.4.205, the Left-Right Game: the road past the Bristol Ferry toll, forking and forking; left, then right, never twice, and the salt for a wrong turn (LeftRightRoad, LeftRightGame). Survival, four visits. */
    LEFT_RIGHT("left_right",Kind.MULTI_VISIT,131,new BoundingBox(-16,-5,-60,47,9,0),literaryEntry()),
    /** 0.4.206, the Dead Air Broadcast: a 1983 basement standing as a set in a black studio, a hallway that is whatever the receiver is tuned to, the salt marsh relay and the master booth (DeadAirSet, DeadAirGame). Understanding, four visits. */
    DEAD_AIR("dead_air",Kind.MULTI_VISIT,132,new BoundingBox(-26,-5,-70,26,26,0),literaryEntry()),
    /** 0.4.207, the God of the Pitt: Ted the Caver's deeper passages, dealt only after the squeeze is retraced; four visits, no Witness story of its own (PittCave, PittGame). Stands at its own height (PittCave.BASE_Y). */
    PITT("god_of_the_pitt",Kind.MULTI_VISIT,133,new BoundingBox(-24,-38,-64,24,16,0),literaryEntry()),
    /** 0.4.208, the dark halls (DarkHalls): the third series of ordinary halls, from depth sixteen, the only ones from twenty-one. The long hall. */
    DARK_LONG("dark_long",Kind.GRAY,134,new BoundingBox(-3,-1,-106,3,9,0),grayDoors(0,0,-105)),
    /** The forking hall: three branches, one through. */
    DARK_FORK("dark_fork",Kind.GRAY,135,new BoundingBox(-19,-1,-60,19,8,0),grayDoors(16,0,-59)),
    /** The ash maze: a small labyrinth with two ways out. */
    DARK_MAZE("dark_maze",Kind.GRAY,136,new BoundingBox(-13,-1,-27,13,6,0),List.of(new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
            new DoorSpec("far_west",new BlockPos(-10,0,-26),Direction.SOUTH,LabyrinthData.DEALT),new DoorSpec("far_east",new BlockPos(10,0,-26),Direction.SOUTH,LabyrinthData.DEALT))),
    /** The spiral that goes down round itself and comes out under where it started. */
    DARK_SPIRAL("dark_spiral",Kind.GRAY,137,new BoundingBox(-5,-12,-17,5,5,0),grayDoors(0,-10,-16)),
    /** The edge of a great dark room: a walkway along a drop nobody can see the bottom of. */
    DARK_EDGE("dark_edge",Kind.GRAY,138,new BoundingBox(-3,-13,-66,21,9,0),grayDoors(0,0,-65)),
    /** 0.4.209, the closing hall, the first of the dark halls' horrors (ClosingHall, ClosingHallSite): Chad and Daisy at the end of a hall that closes. Survival, dealt only from depth sixteen. */
    CLOSING_HALL("closing_hall",Kind.ONE_SHOT,139,new BoundingBox(-19,-1,-48,5,7,0),literaryEntry()),
    /** 0.4.210, the storeroom, the second of the dark halls' horrors (Storeroom, StoreroomSite): Johnny's storeroom, the list in the reader's own hand, and don't turn round. Survival, dealt only from depth sixteen. */
    STOREROOM("storeroom",Kind.ONE_SHOT,140,new BoundingBox(-4,-1,-35,4,5,0),literaryEntry()),
    /** 0.4.211, the stillness, the third of the dark halls' horrors (Stillness, StillnessSite): the growl made flesh in a wide, low hall; it hunts by sound and stands over the still. Survival, dealt only from depth sixteen. */
    STILLNESS("stillness",Kind.ONE_SHOT,141,new BoundingBox(-7,-1,-51,7,4,0),literaryEntry()),
    /** 0.4.212, the line, the fourth of the dark halls' horrors (Line, LineSite): a line in a space with no walls, and something that takes hold of it behind the reader. Survival, dealt only from depth sixteen. */
    LINE("line",Kind.ONE_SHOT,142,new BoundingBox(-25,-1,-90,25,6,0),literaryEntry()),
    /** 0.4.213, your own light, the last of the dark halls' horrors (OwnLight, OwnLightSite): twin branches, and someone walking the other one with your walk and your light. Understanding, dealt only from depth sixteen. */
    OWN_LIGHT("own_light",Kind.ONE_SHOT,143,new BoundingBox(-5,-1,-50,5,4,0),literaryEntry()),
    /** 0.4.217, Polybius (Polybius, PolybiusSite): an arcade with three real games, their tables kept for the whole server, and a black cabinet with no maker's name. Survival, over as many evenings as it takes. */
    POLYBIUS("polybius",Kind.MULTI_VISIT,144,new BoundingBox(-10,-1,-24,10,6,0),literaryEntry()),
    /** 0.4.218, the replacement (Replacement, ReplacementSite): a street of boarded houses, dealt only to a reader with a companion following them, and something at their heels in its place. Understanding, outside, over as many visits as it takes. */
    REPLACEMENT("replacement",Kind.MULTI_VISIT,145,new BoundingBox(-18,-2,-64,18,12,0),literaryEntry()),
    /** 0.4.227, the last swimmer (LastSwimmer, SwimmerSite): a small municipal pool at closing time, the cover pulled across a lane at a time over someone still swimming, and the fire door held open. Understanding, one visit. */
    LAST_SWIMMER("last_swimmer",Kind.ONE_SHOT,146,new BoundingBox(-15,-7,-46,15,10,0),literaryEntry()),
    /** 0.4.228, Vacant Possession (VacantPossession, VacantSite): a first-floor flat on moving day, every piece carried down to the van, the tenant fading with each, and one chair left at the end. Understanding, one visit. */
    VACANT_POSSESSION("vacant_possession",Kind.ONE_SHOT,147,new BoundingBox(-7,-7,-19,18,8,0),literaryEntry()),
    /** 0.4.230, drafts and pressure (DraftRooms): the drying room, a laundry and its scullery, where the air from a vent opens the far door once it has no other way out. An early puzzle room, family AIR. */
    DRAFT_ROOM("draft_room", Kind.GRAY, 148, new BoundingBox(-7,-1,-20,7,6,0), List.of(
            new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
            new DoorSpec("far",new BlockPos(0,0,-20),Direction.SOUTH,LabyrinthData.DEALT))),
    /** The vent rooms, the drying room's deep room: one draft through three rooms, and a door in plain plaster found only by what the air does at it. */
    VENT_ROOMS("vent_rooms", Kind.GRAY, 149, new BoundingBox(-12,-1,-28,12,6,0), List.of(
            new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
            new DoorSpec("far",new BlockPos(11,0,-28),Direction.SOUTH,LabyrinthData.DEALT))),
    /** 0.4.231, traces (TraceRooms): the shut-up rooms, an ordinary hall under dust, whose floor keeps footprints and whose one loose chair stays where it is dragged. */
    DUST_HALL("dust_hall", Kind.GRAY, 150, new BoundingBox(-4,-1,-36,4,6,0), List.of(
            new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
            new DoorSpec("side",new BlockPos(4,0,-21),Direction.WEST,LabyrinthData.DEALT),
            new DoorSpec("far",new BlockPos(0,0,-36),Direction.SOUTH,LabyrinthData.DEALT))),
    /** 0.4.231, the door wedge (TraceRooms): a cloakroom whose inner door shuts itself, a long passage, and a far door that gives only while the way behind stands open. An early puzzle room, family HOLD; the wedge is on a hook by the door. */
    PROPPED_DOOR("propped_door", Kind.GRAY, 151, new BoundingBox(-6,-1,-22,6,6,0), List.of(
            new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
            new DoorSpec("far",new BlockPos(4,0,-22),Direction.SOUTH,LabyrinthData.DEALT))),
    /** The cloakroom's deep room: three rooms under dust and two doors that shut themselves, held by the wedge and a chair dragged into a doorway. */
    SPRUNG_ROOMS("sprung_rooms", Kind.GRAY, 152, new BoundingBox(-8,-1,-30,8,6,0), List.of(
            new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
            new DoorSpec("far",new BlockPos(0,0,-30),Direction.SOUTH,LabyrinthData.DEALT))),
    /** 0.4.232, the familiar room (FamiliarRoom): one kitchen, the same for everyone, dealt like a hall through whatever door; it keeps what is left in it, its clock is heard through its doors, and its window looks down on a yard laid out like the halls each reader last walked. */
    FAMILIAR_KITCHEN("familiar_kitchen", Kind.GRAY, 153, new BoundingBox(-31,-5,-15,6,6,0), List.of(
            new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
            new DoorSpec("side",new BlockPos(6,0,-6),Direction.WEST,LabyrinthData.DEALT),
            new DoorSpec("far",new BlockPos(3,0,-15),Direction.SOUTH,LabyrinthData.DEALT))),
    /** 0.4.234, traces in the stone (TraceRooms): a disused stone gallery whose vault sheds grit, which keeps footprints as the shut-up rooms' dust does; an ordinary stone hall. */
    STONE_DUST("stone_dust", Kind.GRAY, 154, new BoundingBox(-4,-1,-40,4,7,0), List.of(
            new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
            new DoorSpec("side",new BlockPos(4,0,-20),Direction.WEST,LabyrinthData.DEALT),
            new DoorSpec("far",new BlockPos(0,0,-40),Direction.SOUTH,LabyrinthData.DEALT))),
    /**
     * 0.4.245, the airing rooms (DraftRooms, TraceRooms): the vent rooms' draft, through two doors on closers under dust. A wedge or a
     * chair dragged into a doorway holds each door, and the air goes where they let it, to a panel in plain plaster. A deep puzzle room
     * offered only once the vent rooms and the sprung rooms are solved.
     */
    AIRING_ROOMS("airing_rooms", Kind.GRAY, 155, new BoundingBox(-12,-1,-28,12,6,0), List.of(
            new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
            new DoorSpec("far",new BlockPos(11,0,-28),Direction.SOUTH,LabyrinthData.DEALT))),
    /**
     * 0.4.250, the Folding Rooms (FoldingRooms, docs/FOLDING_ROOMS_0_4_250.md): a dining room cut in two by a partition of hinged panels on
     * floor and ceiling tracks, standing in front of the far door, with the pantry round the side. An early puzzle room, family FOLD.
     */
    FOLDING_ROOM("folding_room", Kind.GRAY, 156, new BoundingBox(-9,-1,-17,4,5,0), List.of(
            new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
            new DoorSpec("far",new BlockPos(4,0,-13),Direction.WEST,LabyrinthData.DEALT))),
    /** The folding room's deep room: a long dining room in three by two partitions, a recess where the sideboard stands, and a morning room off it. */
    FOLDED_ROOMS("folded_rooms", Kind.GRAY, 157, new BoundingBox(-9,-1,-26,3,5,0), List.of(
            new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
            new DoorSpec("far",new BlockPos(0,0,-26),Direction.SOUTH,LabyrinthData.DEALT))),
    /**
     * 0.4.251, the Window Cleaner (WindowCleaner, docs/WINDOW_CLEANER_0_4_251.md): a corridor, a stair up four storeys, and a plant room
     * over a light well where a cleaner is stranded in a cradle; let down past lit windows to the corridor the reader came in by, the
     * cleaner comes back round and leaves by the staff door. A puzzle room, family WINCH, early only.
     */
    WINDOW_CLEANER("window_cleaner", Kind.GRAY, 158, new BoundingBox(-2,-1,-14,17,18,0), List.of(
            new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
            new DoorSpec("far",new BlockPos(17,11,-6),Direction.WEST,LabyrinthData.DEALT))),
    /**
     * 0.4.252, the Night Operator (NightOperator, docs/NIGHT_OPERATOR_0_4_252.md): a switchroom at night, where the reader listens on the
     * jacks for the room a lost caller describes and puts them through, until their footsteps cross the room to the far door. A puzzle
     * room, family LINE, early only.
     */
    NIGHT_OPERATOR("night_operator", Kind.GRAY, 159, new BoundingBox(-6,-1,-12,6,4,0), List.of(
            new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
            new DoorSpec("far",new BlockPos(0,0,-12),Direction.SOUTH,LabyrinthData.DEALT))),
    /**
     * 0.4.254, the Fuse Board (FuseRooms, docs/FUSE_BOARD_0_4_254.md): a basement workshop, dark but for a fuse board's pilot lamp and the
     * light under a steel shutter; one fuse, a work light and the shutter, and a catch that can only be found in light. An early puzzle
     * room, family POWER.
     */
    FUSE_ROOM("fuse_room", Kind.GRAY, 161, new BoundingBox(-6,-1,-16,6,5,0), List.of(
            new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
            new DoorSpec("far",new BlockPos(0,0,-15),Direction.SOUTH,LabyrinthData.DEALT))),
    /** The fuse room's deep room: three rooms in a row with windows between, two fuses, four circuits, a latched door that can be wedged, a hoist over a hatch, and a shutter. */
    FUSE_ROOMS("fuse_rooms", Kind.GRAY, 162, new BoundingBox(-6,-6,-30,6,5,0), List.of(
            new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
            new DoorSpec("far",new BlockPos(0,0,-29),Direction.SOUTH,LabyrinthData.DEALT))),
    /**
     * 0.4.256, the Header Tank (HeaderTanks, docs/HEADER_TANK_0_4_256.md): a utility room with a flooded pit under an attic tank, a
     * platform floating on the water, a valve and a pump; level with the gallery, the platform carries the reader to the doorway. An
     * early puzzle room, family WATER.
     */
    HEADER_TANK("header_tank", Kind.GRAY, 163, new BoundingBox(-6,-7,-11,6,12,0), List.of(
            new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
            new DoorSpec("far",new BlockPos(0,0,-10),Direction.SOUTH,LabyrinthData.DEALT))),
    /** The header tank's deep rooms: two pits in a row with a landing between, the far one deeper, the transfer valve on the landing. */
    HEADER_TANKS("header_tanks", Kind.GRAY, 164, new BoundingBox(-6,-9,-17,6,12,0), List.of(
            new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
            new DoorSpec("far",new BlockPos(0,0,-16),Direction.SOUTH,LabyrinthData.DEALT))),
    /** 0.4.253, After the People Lights Have Gone Off (PeopleLights, PeopleLightsSite): a guest for one evening and night in the narrow, tall house Stan built, after the title story of Stephen Graham Jones's collection. Understanding, one visit. */
    PEOPLE_LIGHTS("people_lights",Kind.ONE_SHOT,160,new BoundingBox(-16,-3,-31,17,15,0),literaryEntry()),
    /** 0.4.257, A Place for You, the first slice (PlaceForYou, PlaceForYouSite): a private evening in Mara's house, which has prepared for the reader's return; the owner's own proposal. Understanding, one visit, built whole. */
    PLACE_FOR_YOU("place_for_you",Kind.ONE_SHOT,165,new BoundingBox(-18,-3,-34,18,18,0),literaryEntry()),
    /** 0.4.261, the rest rooms (QuietRooms, docs/REST_ROOMS_0_4_261.md): the quiet room's siblings, each built whole. The reading room, round a cold hearth. */
    QUIET_READING("quiet_reading", Kind.GRAY, 166, new BoundingBox(-6,-1,-16,6,6,0), List.of(
            new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
            new DoorSpec("far",new BlockPos(0,0,-16),Direction.SOUTH,LabyrinthData.DEALT))),
    /** The boot room: long and low, coats on the hooks, the sink and the machine. */
    QUIET_BOOTROOM("quiet_bootroom", Kind.GRAY, 167, new BoundingBox(-4,-1,-20,4,5,0), List.of(
            new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
            new DoorSpec("far",new BlockPos(-2,0,-20),Direction.SOUTH,LabyrinthData.DEALT))),
    /** The garden room: frosted panes and plants on the sill, cane chairs round a table; the way on in its west wall. */
    QUIET_SUNROOM("quiet_sunroom", Kind.GRAY, 168, new BoundingBox(-8,-1,-13,8,7,0), List.of(
            new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
            new DoorSpec("far",new BlockPos(-8,0,-6),Direction.EAST,LabyrinthData.DEALT))),
    /** The spare room under the eaves, the bed made up. */
    QUIET_SPARE("quiet_spare", Kind.GRAY, 169, new BoundingBox(-5,-1,-12,5,6,0), List.of(
            new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
            new DoorSpec("far",new BlockPos(3,0,-11),Direction.SOUTH,LabyrinthData.DEALT))),
    /** 0.4.264, Johnny Truant's places (TruantPlaces, docs/TRUANT_0_4_264.md), each built whole. The held door: a service passage, a heavy door on a closer. */
    TRUANT_DOOR("truant_door", Kind.GRAY, 170, new BoundingBox(-3,-1,-24,3,4,0), List.of(
            new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
            new DoorSpec("far",new BlockPos(0,0,-24),Direction.SOUTH,LabyrinthData.DEALT))),
    /** The crossing: a ledge along a shaft wall, no rail. */
    TRUANT_LEDGE("truant_ledge", Kind.GRAY, 171, new BoundingBox(-5,-9,-16,5,4,0), List.of(
            new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
            new DoorSpec("far",new BlockPos(0,0,-16),Direction.SOUTH,LabyrinthData.DEALT))),
    /** The lamp: a low corridor round a corner to his alcove. */
    TRUANT_LAMP("truant_lamp", Kind.GRAY, 172, new BoundingBox(-12,-1,-16,2,3,0), List.of(
            new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
            new DoorSpec("far",new BlockPos(-10,0,-16),Direction.SOUTH,LabyrinthData.DEALT))),
    /**
     * 0.4.274, Second Person, the first slice (SecondPerson, SecondPersonSite, docs/SECOND_PERSON_0_4_274.md): a street and the flat above a
     * closed launderette, where somebody moves in who cannot see the reader. Late summer, autumn and a last morning. Understanding, one
     * story over several visits, built whole, a copy for each reader.
     */
    SECOND_PERSON("second_person",Kind.ONE_SHOT,173,new BoundingBox(-17,-3,-31,17,12,0),literaryEntry()),
    RETURN_AIR("return_air",Kind.GRAY,179,new BoundingBox(-6,-1,-33,6,4,0),grayDoors(0,0,-33)),
    SETTLING_CELLAR("settling_cellar",Kind.GRAY,180,new BoundingBox(-6,-5,-36,6,4,0),grayDoors(0,0,-36)),
    /**
     * 0.4.306, the Tension Room (TensionRooms, docs/TENSION_ROOM_0_4_306.md): a low utility loft, one cable from an entry wheel over a
     * counterweight's shaft, through a cleat, to a far wheel and the pin that holds a platform down in front of the far door. An early
     * puzzle room, family TENSION.
     */
    TENSION_ROOM("tension_room",Kind.GRAY,181,new BoundingBox(-6,-5,-16,6,5,0),grayDoors(0,0,-15)),
    /** 0.4.306, the Sphinx's first crossing (Sphinx, docs/SPHINX_0_4_306.md): a tiled vestibule and a hall of three latched doors; a rare detour, the way onward always open past the hall. */
    SPHINX_VESTIBULE("sphinx_vestibule",Kind.GRAY,182,new BoundingBox(-12,-1,-22,12,22,0),grayDoors(10,0,-21)),
    /** 0.4.307, Johnny Truant's service halls (TruantService, docs/TRUANT_SERVICE_0_4_307.md): the chalk junction, the steam elbow and the service lift, from the stone halls. */
    TRUANT_CHALK("truant_chalk",Kind.GRAY,183,new BoundingBox(-8,-5,-20,8,4,0),grayDoors(-5,0,-19)),
    TRUANT_KNOCK("truant_knock",Kind.GRAY,184,new BoundingBox(-9,-2,-22,3,4,0),grayDoors(-6,0,-21)),
    TRUANT_LIFT("truant_lift",Kind.GRAY,185,new BoundingBox(-6,-1,-17,6,13,0),grayDoors(0,0,-16)),
    /** 0.4.309, the House's yard, first connector (YardRooms, docs/YARD_TURNAROUND_0_4_309.md): the gravel turn-around behind the back door, outside. */
    YARD_TURNAROUND("yard_turnaround",Kind.GRAY,186,new BoundingBox(-20,-4,-40,48,14,4),grayDoors(-7,0,-34)),
    /** 0.4.310, A Deer in the Road (DeerRoad, docs/DEER_ROAD_0_4_310.md): a county road at night, a doe, and the bent-neck woman twice. Outside, shared, after the tunnel. */
    DEER_ROAD("deer_road",Kind.ONE_SHOT,187,new BoundingBox(-24,-5,-94,14,15,0),literaryEntry()),
    TENSION_ROOMS("tension_rooms",Kind.GRAY,188,new BoundingBox(-6,-5,-40,6,5,0),grayDoors(0,0,-39)),
    YARD_DITCH("yard_ditch",Kind.GRAY,189,new BoundingBox(-7,-2,-36,7,10,0),grayDoors(0,0,-35)),
    YARD_CLOTHESLINE("yard_clothesline",Kind.GRAY,190,new BoundingBox(-7,-2,-36,7,10,0),grayDoors(0,0,-35)),
    YARD_SURVEY("yard_survey",Kind.GRAY,191,new BoundingBox(-16,-3,-43,16,10,0),grayDoors(8,0,-42)),
    YARD_FLOOD("yard_flood",Kind.GRAY,192,new BoundingBox(-8,-3,-39,8,10,0),grayDoors(0,0,-38)),
    YARD_REUNION("yard_reunion",Kind.GRAY,193,new BoundingBox(-20,-4,-40,48,14,4),List.of(
        new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
        new DoorSpec("arrival_left",new BlockPos(-6,0,1),Direction.SOUTH,LabyrinthData.RETURN),
        new DoorSpec("arrival_right",new BlockPos(6,0,1),Direction.SOUTH,LabyrinthData.RETURN),
        new DoorSpec("exit",new BlockPos(-7,0,-34),Direction.SOUTH,LabyrinthData.DEALT))),
    /** The far end of the impossible hallway, in the manor itself. */
    HALLWAY_END("hallway_end", Kind.HALLWAY, -1, null, List.of()),
    TRUANT_SHED("truant_shed",Kind.GRAY,194,new BoundingBox(-10,-3,-35,10,12,0),grayDoors(0,0,-34)),
    TRUANT_LANTERN("truant_lantern",Kind.GRAY,195,new BoundingBox(-10,-4,-38,12,14,0),grayDoors(0,0,-37)),
    TRUANT_STOCK_GATE("truant_stock_gate",Kind.GRAY,196,new BoundingBox(-10,-3,-39,10,12,0),grayDoors(0,0,-38)),
    /** 0.4.322, the yard's exceptional crossings (YardCrossings, docs/YARD_CROSSINGS_0_4_322.md): the long drive round the property and back to the wagon, the turn that puts the porch ahead, and the joists over the state route. Outside; each once to a reader. */
    YARD_LONG_DRIVE("yard_long_drive",Kind.GRAY,197,new BoundingBox(-20,-4,-72,64,14,4),grayDoors(-11,0,-22)),
    YARD_PORCH_TURN("yard_porch_turn",Kind.GRAY,198,new BoundingBox(-12,-4,-36,36,14,4),List.of(
        new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
        new DoorSpec("far",new BlockPos(24,0,1),Direction.NORTH,LabyrinthData.DEALT))),
    YARD_JOISTS("yard_joists",Kind.GRAY,199,new BoundingBox(-16,-4,-48,16,18,0),grayDoors(0,0,-45)),
    /** 0.4.327, Speak Up (SpeakUp, docs/SPEAK_UP_0_4_327.md): a dining room where everyone answers for the reader until one of them says "You can answer." Once to each reader, after the quiet rooms. */
    SPEAK_UP("speak_up",Kind.GRAY,200,new BoundingBox(-6,-1,-13,6,6,0),grayDoors(1,0,-12)),
    /** 0.4.333, State Route 9 (StateRoute, docs/STATE_ROUTE_0_4_333.md): a four-lane highway at night, a key in a mailbox across it, a padlocked gate on this side. Outside, shared, after the yard. */
    STATE_ROUTE("state_route",Kind.ONE_SHOT,201,new BoundingBox(-58,-5,-29,58,14,0),literaryEntry()),
    /** 0.4.335, the Sphinx's second crossing (SphinxStair, docs/SPHINX_0_4_335.md): a gallery at the head of a shaft, three flights down, a grated landing overhead. A rare detour in the middle stone halls. Floor 14 into its slot, for the shaft. */
    SPHINX_STAIR("sphinx_stair",Kind.GRAY,202,new BoundingBox(-12,-14,-24,13,9,0),grayDoors(11,0,-23)),
    /** 0.4.338, the Sphinx's third crossing (SphinxShelf, docs/SPHINX_0_4_338.md): a ledge under an overhang, three shelves across a cavern, a ladder to each. A rare detour in the dark halls and on the staircase approach. Floor 14 into its slot. */
    SPHINX_SHELF("sphinx_shelf",Kind.GRAY,203,new BoundingBox(-12,-14,-24,12,9,0),grayDoors(11,0,-23)),
    /** 0.4.339, the Sphinx's fourth crossing (SphinxField, docs/SPHINX_0_4_339.md): a ditch and a clearing at the edge of the corn, three gated paths in, the old road under one. Outside, at dusk; a rare detour after the yard. */
    SPHINX_FIELD("sphinx_field",Kind.GRAY,204,new BoundingBox(-17,-4,-47,17,14,0),grayDoors(15,0,-46)),
    /** 0.4.345, the Stock Gate (YardStock, docs/YARD_STOCK_0_4_345.md): a loading platform over a stockyard's chutes, swing gates and a herd in its pen. Outside; the yard's middle puzzle, after Survey Stakes. */
    YARD_STOCK("yard_stock",Kind.GRAY,205,new BoundingBox(-12,-3,-39,12,12,0),grayDoors(0,0,-38)),
    /** 0.4.345, the Windbreak (YardWind, docs/YARD_STOCK_0_4_345.md): an open field under a west wind, a line of shelter, ruts, and a lean-to coming apart. Outside; the yard's deep hazard. */
    YARD_WINDBREAK("yard_windbreak",Kind.GRAY,206,new BoundingBox(-14,-3,-46,14,14,0),grayDoors(0,0,-45)),
    /** 0.4.346, the drainage ditch in flood (YardFlash, docs/YARD_DITCH_FLOOD_0_4_346.md): the quiet ditch with rain, a rising stream, a surge through the culvert and two cuts up the bank. Outside; a hazard. */
    YARD_DITCH_FLOOD("yard_ditch_flood",Kind.GRAY,207,new BoundingBox(-7,-2,-36,7,10,0),grayDoors(0,0,-35)),
    /** 0.4.347, the storm field (YardStorm, docs/YARD_STORM_0_4_347.md): a rise, corn over the head, a ditch that fills, an open edge under a power line, a dry shed midway, the farmhouse's back door. Outside; a hazard. */
    YARD_STORM_FIELD("yard_storm_field",Kind.GRAY,208,new BoundingBox(-22,-4,-72,22,18,0),grayDoors(0,0,-62)),
    /** 0.4.348, The Supper (MarshSupper, docs/MARSH_SUPPER_0_4_348.md): the Marsh farm at dusk at the end of a corn maze, the oak across the only
     * drive, the supper and the guest whose chair is gone; dealt once each after the House's yard, its way on the gate onto the county road. */
    MARSH_SUPPER("marsh_supper",Kind.ONE_SHOT,209,new BoundingBox(-32,-5,-86,32,18,0),literaryEntry()),
    /** 0.4.349, In the Tall Grass (TallGrass, docs/TALL_GRASS_0_4_349.md): a county road in the late afternoon, the House's wagon on the shoulder with
     * its hazards on, and grass higher than a head that moves whoever goes into it; the next car pulls over at the end. */
    TALL_GRASS("tall_grass",Kind.ONE_SHOT,210,new BoundingBox(-56,-5,-112,56,16,1),literaryEntry()),
    /** 0.4.350, Growing Things (GrowingThings, docs/GROWING_THINGS_0_4_350.md): the Barretts' back yard and house on a Saturday, years before
     * the filming; the chores, the father who goes out to clear the back step, the kitchen floor lifting, and supper carried upstairs. */
    GROWING_THINGS("growing_things",Kind.ONE_SHOT,211,new BoundingBox(-30,-5,-60,30,16,1),literaryEntry()),
    /** 0.4.351, The Last Crossing (LastCrossing, docs/LAST_CROSSING_0_4_351.md): the flood station where the keeper is trying to get the
     * last cable ferry across, for a crew of four to six; built in slices, the first the road, the station, the roll and Day One. */
    LAST_CROSSING("last_crossing",Kind.ONE_SHOT,212,new BoundingBox(-24,-13,-112,60,14,1),literaryEntry()),
    /** 0.4.358, the Survey Stakes' deeper variant (YardFields.surveyDeep, docs/YARD_FINISHING_0_4_358.md): a fence with no gate, and a way through it that shows only on the stakes' bearing. Outside; the yard's survey, deep. */
    YARD_SURVEY_DEEP("yard_survey_deep",Kind.GRAY,213,new BoundingBox(-18,-3,-50,18,10,0),grayDoors(0,0,-49)),
    /** 0.4.359, Johnny Truant's copying room (TruantSentence, docs/TRUANT_SENTENCE_0_4_359.md), the missing sentence, from the deep halls. */
    TRUANT_SENTENCE("truant_sentence",Kind.GRAY,214,new BoundingBox(-7,-1,-22,7,5,0),grayDoors(4,0,-21)),
    /** 0.4.360, the Resonant Pipes (ResonantPipes, docs/RESONANT_PIPES_0_4_360.md): a service corridor of singing pipes and a reed latch. */
    RESONANT_PIPE("resonant_pipe",Kind.GRAY,215,new BoundingBox(-4,-1,-22,4,5,0),grayDoors(2,0,-21)),
    /** Its deep rooms: three rooms sharing the pipework, three reeds on the last door. */
    RESONANT_PIPES("resonant_pipes",Kind.GRAY,216,new BoundingBox(-7,-1,-34,7,6,0),grayDoors(5,0,-33)),
    /** 0.4.361, the Settling Floor (SettlingFloor, docs/SETTLING_FLOOR_0_4_361.md): a long gallery whose boards settle under weight, and a panel in its far wall. */
    SETTLING_FLOOR("settling_floor",Kind.GRAY,217,new BoundingBox(-5,-3,-33,5,5,0),grayDoors(0,0,-32)),
    /** 0.4.362, the Clockwork Attic (Clockwork, docs/CLOCKWORK_ATTIC_0_4_362.md): one long gear train from a master clock to the lever that lets the loft's ladder down. */
    CLOCKWORK_ATTIC("clockwork_attic",Kind.GRAY,218,new BoundingBox(-5,-1,-26,5,8,0),grayDoors(0,5,-25)),
    /** Its deep attics: three bays and three trains that need running in the right order. */
    CLOCKWORK_ATTICS("clockwork_attics",Kind.GRAY,219,new BoundingBox(-9,-1,-32,9,8,0),grayDoors(2,5,-31)),
    /** 0.4.363, the Cold Pantry (ColdPantry, docs/COLD_PANTRY_0_4_363.md): a larder kept cold by an ice-box and warmed by shutters, its cold store and its frozen far door. */
    COLD_PANTRY("cold_pantry",Kind.GRAY,220,new BoundingBox(-6,-1,-20,6,5,0),grayDoors(3,0,-13)),
    /** 0.4.364, Last Weekend at Pinehook (Pinehook, docs/PINEHOOK_0_4_364.md): the cabin in the pines by the lake, a weekend with friends, a host with a plan and a prank that goes wrong. */
    PINEHOOK("pinehook",Kind.ONE_SHOT,221,new BoundingBox(-36,-5,-96,36,18,1),literaryEntry()),
    /** 0.4.383, Feet Up's house later (FeetUpRooms.buildLater, docs/FEET_UP_LATER_0_4_383.md): the same house with no floors, the furniture hanging over the dark; a deep puzzle room, offered only to readers who reached the first house's attic. Not a story. */
    FEET_UP_LATER("feet_up_later",Kind.GRAY,222,new BoundingBox(-11,-5,-27,11,14,0),grayDoors(0,11,-27)),
    /** 0.4.385, the still light (TrialRooms, docs/STILL_LIGHT_0_4_385.md): a dark board floor whose lamps come up only while someone stands still; off the worn way the boards give in the dark. */
    STILL_LIGHT("still_light",Kind.GRAY,223,new BoundingBox(-5,-4,-44,5,4,0),grayDoors(0,0,-44)),
    /** 0.4.386, the soft floor (TrialRooms, docs/SOFT_FLOOR_0_4_386.md): sodden squares that sink under a reader and give way after two seconds' standing. */
    SOFT_FLOOR("soft_floor",Kind.GRAY,224,new BoundingBox(-4,-4,-42,4,4,0),grayDoors(0,0,-42)),
    /** 0.4.387, the rising stair (TrialRooms, docs/RISING_STAIR_0_4_387.md): a shaft climbed round its walls while the water rises behind, with an undertow and two pockets of air. */
    RISING_STAIR("rising_stair",Kind.GRAY,225,new BoundingBox(-7,-1,-13,7,22,0),grayDoors(1,19,-13)),
    /** 0.4.388, the hall of many lengths (TrialRooms, docs/MANY_LENGTHS_0_4_388.md): five identical lengths with the long hallway's bends; whoever hurries through a middle length walks it again. */
    MANY_LENGTHS("many_lengths",Kind.GRAY,226,new BoundingBox(-2,-1,-63,20,3,0),grayDoors(18,0,-63)),
    /** 0.4.389, the door that follows (TrialRooms, docs/FOLLOWING_DOOR_0_4_389.md): nine doors in three walls, all shut but the one nobody is looking at; a passage behind them to the far door. */
    FOLLOWING_DOOR("following_door",Kind.GRAY,227,new BoundingBox(-8,-1,-14,8,4,0),grayDoors(0,0,-14)),
    /** 0.4.390, the laundry corridor (OrdinaryHalls, docs/LAUNDRY_CORRIDOR_0_4_390.md): an ordinary hall hung with washing across its width, swinging behind whoever parts it; two of its ways on are behind the sheets. */
    LAUNDRY_HALL("laundry_hall",Kind.GRAY,228,new BoundingBox(-4,-1,-42,4,4,0),List.of(
            new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
            new DoorSpec("west",new BlockPos(-3,0,-15),Direction.EAST,LabyrinthData.DEALT),
            new DoorSpec("east",new BlockPos(3,0,-28),Direction.WEST,LabyrinthData.DEALT),
            new DoorSpec("far",new BlockPos(0,0,-42),Direction.SOUTH,LabyrinthData.DEALT))),
    /** 0.4.391, the long bedroom hall (OrdinaryHalls, docs/FOUR_HALLS_0_4_391.md): a corridor of identical bedroom doors, all but two painted onto the wall. */
    BEDROOM_HALL("bedroom_hall",Kind.GRAY,229,new BoundingBox(-3,-1,-42,3,4,0),List.of(
            new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
            new DoorSpec("west",new BlockPos(-2,0,-16),Direction.EAST,LabyrinthData.DEALT),
            new DoorSpec("east",new BlockPos(2,0,-28),Direction.WEST,LabyrinthData.DEALT))),
    /** 0.4.391, the atrium: two storeys round a well, one door on the floor and one on the balcony, up a stair by the well. */
    ATRIUM_HALL("atrium_hall",Kind.GRAY,230,new BoundingBox(-8,-1,-15,8,10,0),List.of(
            new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
            new DoorSpec("floor",new BlockPos(0,0,-14),Direction.SOUTH,LabyrinthData.DEALT),
            new DoorSpec("balcony",new BlockPos(7,5,-7),Direction.WEST,LabyrinthData.DEALT))),
    /** 0.4.391, the cistern walk: a stone causeway over still water, between columns, under a vault that drips. Nothing is in the water. */
    CISTERN_HALL("cistern_hall",Kind.GRAY,231,new BoundingBox(-8,-6,-42,8,8,0),List.of(
            new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
            new DoorSpec("east",new BlockPos(8,0,-21),Direction.WEST,LabyrinthData.DEALT),
            new DoorSpec("far",new BlockPos(0,0,-42),Direction.SOUTH,LabyrinthData.DEALT))),
    /** 0.4.391, the library stacks: a small maze of shelves too tall to see over, two ways out, and books that will not come out. */
    STACKS_HALL("stacks_hall",Kind.GRAY,232,new BoundingBox(-11,-1,-23,11,5,0),List.of(
            new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
            new DoorSpec("west",new BlockPos(-10,0,-15),Direction.EAST,LabyrinthData.DEALT),
            new DoorSpec("north",new BlockPos(5,0,-22),Direction.SOUTH,LabyrinthData.DEALT))),
    /** 0.4.407, The Drawing (Drawing, docs/THE_DRAWING_0_4_407.md): a village square on a bright summer morning, a black box on a stool,
     * the households read from a list and the readers at the end of it; held on every visit, each visit a year. Its way on is the
     * meeting hall's door. */
    THE_DRAWING("the_drawing",Kind.RECURRING,233,new BoundingBox(-30,-4,-72,30,16,0),literaryEntry()),
    /** 0.4.408, The House on the Corner (Corner, docs/THE_HOUSE_ON_THE_CORNER_0_4_408.md): a city street at siesta, an empty house on the
     * corner behind a tall fence, three children on the kerb, and a corridor longer than the house; held on every visit, the dare, the
     * corridor and the last room, then the street at night. Its way on is a door across the cross street. */
    CORNER_HOUSE("the_house_on_the_corner",Kind.RECURRING,234,new BoundingBox(-36,-4,-122,44,16,0),literaryEntry()),
    /** 0.4.409, the city on the ice (BlackCity, docs/THE_BLACK_CITY_0_4_409.md): an expedition's empty camp, a pass between peaks too regular
     * to be peaks, and a city of dark stone with a ramp turning down past twelve carvings to a tunnel and a warm shore. Its base stands at
     * CitySite.BASE_Y so the pit has room under it. Its way on is the mess hut's door. */
    BLACK_CITY("the_black_city",Kind.RECURRING,235,new BoundingBox(-64,-46,-192,64,60,0),literaryEntry()),
    /** 0.4.410, the Kept (Kept, docs/THE_KEPT_0_4_410.md): the inside of a machine and four people it has kept, a walk through a corridor of
     * cabinets, a cave of ice and a thicket of wire to a hall of a hundred chairs, a crate of tins, and four cells whose doors open onto glare.
     * Its way on is a door in the hall's north wall. */
    KEPT("the_kept",Kind.RECURRING,236,new BoundingBox(-22,-2,-98,22,10,0),literaryEntry()),
    /** 0.4.416, Last orders (LastOrders, docs/LAST_ORDERS_0_4_416.md): a saloon bar long after midnight, a pale man in booth four who
     * plays pool or darts for everything on his table, three regulars at the board, the next booth's talk, and a window onto a street in
     * whatever season the glasses have brought. Its way on is the street door by the front. */
    LAST_ORDERS("last_orders",Kind.RECURRING,237,new BoundingBox(-14,-2,-34,16,8,0),literaryEntry()),
    /** 0.4.464, Bike night (BikeNight, docs/BIKE_NIGHT_PROPOSAL.md): Calder Falls on the last night of October. The park: the tool
     * shed's door in the back wall, the path to the chained gate, the playground's sand, and six bikes in the rack. 0.4.481, the
     * town north of it (CalderTown), as far as the cemetery's railings. 0.4.489, the cemetery on its rise behind them
     * (CalderGraves), as far as its back railings. 0.4.492: it stands at its own height (BikeNightSite.BASE_Y) with room far over
     * and under it, for the Hollow. Not dealt until the night can be finished; its room grows north as what lies past the graveyard
     * is built. */
    BIKE_NIGHT("bike_night",Kind.ONE_SHOT,238,new BoundingBox(-64,-48,-1502,64,72,1),literaryEntry()), // 0.4.521: to the lane past the Hollow, on the cemetery fold's far side (BikeNightFold)
    /** 0.4.518, the Pell house (PellHouse, docs/PELL_HOUSE_PROPOSAL.md): Wren Close at the end of summer, and June Pell's bungalow at
     * its head (PellSite). Three stays. This slice, the street and the lot: the ground, the walls and the doors. Not dealt until the
     * house can be finished. */
    PELL_HOUSE("pell_house",Kind.MULTI_VISIT,239,new BoundingBox(-31,-8,-102,31,14,1),literaryEntry()),
    /** 0.4.549, The Ones Already Inside (LodgingHouse, docs/THE_ONES_ALREADY_INSIDE_PLAN.md): a lodging house over a cellar, with
     * passages behind its walls (LodgingSite). One night, a party's story. This slice, the house: its walls, floors, stairs, doors,
     * hatches, frames and the support under them. Not dealt until the story can be finished. */
    ONES_INSIDE("ones_already_inside",Kind.ONE_SHOT,240,new BoundingBox(-17,-5,-32,17,10,0),literaryEntry()),
    /** 0.4.621, A Little Longer (Longer, docs/A_LITTLE_LONGER_PLAN.md): Rowan's radio repair shop, the flat above it, the roof landing and
     * a short stretch of the House's corridor (LongerSite), at night, in the rain. Seven chapters, each a visit. This slice, the place.
     * Not dealt until its evening can be played. */
    LITTLE_LONGER("a_little_longer",Kind.MULTI_VISIT,241,new BoundingBox(-16,-2,-30,16,30,0),literaryEntry()),
    /** 0.4.641, A sort of thing (King, docs/SLEEPING_KING_PLAN.md): a drawing-room, the same room behind its glass, and a country laid
     * out in squares where an old man sleeps under a tree (KingSite). One long visit. This part, the place. Not dealt until part 3. */
    SLEEPING_KING("a_sort_of_thing",Kind.ONE_SHOT,242,new BoundingBox(-64,-4,-185,64,32,0),literaryEntry()),
    /** 0.4.663, Not Yet (NotYet, docs/NOT_YET_0_4_663.md): deeper in the Kept's machine, a ward where it mends what it breaks: a passage
     * over a hatch, cots under lamps on jointed arms, a painted window, a counter of years, the mending table under its arms, and a long
     * room of three it has mended too often (NotYetSite). This part, the place. Not dealt until part 3. */
    NOT_YET("not_yet",Kind.RECURRING,243,new BoundingBox(-20,-12,-67,12,8,0),literaryEntry()),
    /** 0.4.667, Last Seen (LastSeen, docs/LAST_SEEN_0_4_667.md): a municipal office at the edge of a city park, its counter and its poster
     * wall, its archive of folders on steel shelves, and the park in the morning with the avenue past its railing (LastSeenSite). This
     * part, the place. Not dealt until part 2. */
    LAST_SEEN("last_seen",Kind.RECURRING,244,new BoundingBox(-42,-4,-110,26,16,0),literaryEntry()),
    /** 0.4.672, Fallow (Fallow, docs/FALLOW_0_4_672.md): a gas station and grocery on a two-lane road through wheat to the edge of sight,
     * its garage with a car up on the lift, the keeper's trailer and storm cellar behind it, a farmhouse across the road and two fenced pads
     * out in the field (FallowSite). This part, the place. Not dealt until part 2. */
    FALLOW("fallow",Kind.RECURRING,245,new BoundingBox(-56,-6,-136,56,16,0),literaryEntry()),
    /** 0.4.699, The list (TheList, docs/THE_LIST_0_4_699.md), after Stephen Graham Jones's I Was a Teenage Slasher: the middle of Lamesa at
     * night through the back door of the reader's own house, the streets, Main Street, the gin, the seed house, the water tower and the
     * playa (TheListSite); the back yards run south of the door behind the House's own hall. This part, the place. Not dealt until night
     * one. */
    THE_LIST("the_list",Kind.RECURRING,246,new BoundingBox(TheListSite.WEST,-6,TheListSite.NORTH,TheListSite.EAST,40,TheListSite.SOUTH),literaryEntry()),
    /** 0.4.685 (docs/HALLWAY_VARIANTS_0_4_685.md, the owner): twelve hallway variants; slots 247 to 258 here, after The list (0.4.712). */
    PARALLEL_PASSAGE("parallel_passage",Kind.GRAY,247,new BoundingBox(-5,-1,-34,5,5,0),List.of(
        new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
        new DoorSpec("west",new BlockPos(-5,0,-18),Direction.EAST,LabyrinthData.DEALT),
        new DoorSpec("east",new BlockPos(5,0,-8),Direction.WEST,LabyrinthData.DEALT))),
    BACK_STAIR("back_stair",Kind.GRAY,248,new BoundingBox(-7,-1,-24,7,10,0),List.of(
        new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
        new DoorSpec("landing",new BlockPos(-7,4,-14),Direction.EAST,LabyrinthData.DEALT),
        new DoorSpec("under",new BlockPos(7,4,-22),Direction.WEST,LabyrinthData.DEALT))),
    FALLING_PLASTER("falling_plaster",Kind.GRAY,249,new BoundingBox(-4,-1,-34,4,5,0),grayDoors(0,0,-34)),
    CROSSED_GALLERIES("crossed_galleries",Kind.GRAY,250,new BoundingBox(-10,-5,-30,10,8,0),List.of(
        new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
        new DoorSpec("upper",new BlockPos(0,0,-30),Direction.SOUTH,LabyrinthData.DEALT),
        new DoorSpec("lower",new BlockPos(10,-4,-15),Direction.WEST,LabyrinthData.DEALT))),
    THREE_VAULTS("three_vaults",Kind.GRAY,251,new BoundingBox(-8,-1,-44,8,9,0),List.of(
        new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
        new DoorSpec("middle",new BlockPos(-8,0,-21),Direction.EAST,LabyrinthData.DEALT),
        new DoorSpec("far",new BlockPos(0,0,-44),Direction.SOUTH,LabyrinthData.DEALT))),
    STEAM_WALK("steam_walk",Kind.GRAY,252,new BoundingBox(-4,-1,-36,4,6,0),grayDoors(0,0,-36)),
    BEHIND_GARAGES("behind_garages",Kind.GRAY,253,new BoundingBox(-14,-3,-40,14,12,0),List.of(
        new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
        new DoorSpec("gate",new BlockPos(-14,0,-28),Direction.EAST,LabyrinthData.DEALT),
        new DoorSpec("drive",new BlockPos(0,0,-40),Direction.SOUTH,LabyrinthData.DEALT))),
    ORCHARD_ROWS("orchard_rows",Kind.GRAY,254,new BoundingBox(-17,-3,-44,17,13,0),List.of(
        new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
        new DoorSpec("gate",new BlockPos(0,0,-44),Direction.SOUTH,LabyrinthData.DEALT),
        new DoorSpec("side",new BlockPos(17,0,-22),Direction.WEST,LabyrinthData.DEALT))),
    DOWNED_LINE("downed_line",Kind.GRAY,255,new BoundingBox(-10,-3,-36,10,12,0),grayDoors(0,0,-36)),
    DIVIDING_WALL("dividing_wall",Kind.GRAY,256,new BoundingBox(-11,-1,-42,11,16,0),grayDoors(0,0,-42)),
    LOW_LINTELS("low_lintels",Kind.GRAY,257,new BoundingBox(-8,-1,-48,8,15,0),grayDoors(0,0,-48)),
    OPENING_SEAMS("opening_seams",Kind.GRAY,258,new BoundingBox(-4,-6,-38,5,12,0),grayDoors(0,0,-38)),
    /** 0.4.801 (docs/superpowers/specs/2026-12-07-new-halls-and-hazards-design.md, the owner's list of December 7): the Delivery Passage. */
    DELIVERY_PASSAGE("delivery_passage",Kind.GRAY,264,new BoundingBox(-7,-1,-36,7,4,0),List.of(
        new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),
        new DoorSpec("west",new BlockPos(-7,0,-10),Direction.EAST,LabyrinthData.DEALT),
        new DoorSpec("east",new BlockPos(7,0,-18),Direction.WEST,LabyrinthData.DEALT),
        new DoorSpec("far",new BlockPos(0,0,-36),Direction.SOUTH,LabyrinthData.DEALT))),
    /** 0.4.802: the Soft Landing, carpet over missing boards (SoftLanding). */
    SOFT_LANDING("soft_landing",Kind.GRAY,265,new BoundingBox(-5,-6,-34,5,4,0),grayDoors(0,0,-34)),
    /** 0.4.803: the Room Above, a low corridor under an occupied room (RoomAbove). */
    ROOM_ABOVE("room_above",Kind.GRAY,266,new BoundingBox(-8,-1,-36,5,7,0),grayDoors(1,0,-36)),
    /** 0.4.804, the closing fire doors (FireDoors). */
    FIRE_DOORS("fire_doors",Kind.GRAY,267,new BoundingBox(-4,-1,-54,3,4,0),grayDoors(0,0,-54)),
    /** 0.4.805, the Rainward Fence (RainwardFence). */
    RAINWARD_FENCE("rainward_fence",Kind.GRAY,268,new BoundingBox(-12,-3,-47,12,12,0),grayDoors(0,0,-47)),
    /** 0.4.806, the submerged doorway (SubmergedDoorway). */
    SUBMERGED_DOORWAY("submerged_doorway",Kind.GRAY,269,new BoundingBox(-8,-7,-27,8,5,0),grayDoors(0,-2,-27)),
    /** 0.4.749, the waxworks (Waxworks, docs/WAXWORKS_0_4_749.md): Merriman's Wax Museum after closing, the staff corridor, the security
     * office under its six monitors, the ring corridor and five dark galleries of figures (WaxSite). This part, the place. Not dealt until part 2. */
    WAXWORKS("waxworks",Kind.RECURRING,259,new BoundingBox(WaxSite.WEST,WaxSite.BOTTOM,WaxSite.NORTH,WaxSite.EAST,WaxSite.TOP,0),literaryEntry()),
    /** 0.4.754, the cold room (ColdRoom, docs/COLD_ROOM_0_4_754.md): a rented house on a steep street in winter, its hall, kitchen, stair,
     * landing and back bedroom, and the long steps outside (ColdSite). This part, the place. Not dealt until part 4. */
    COLD_ROOM("cold_room",Kind.RECURRING,260,new BoundingBox(ColdSite.WEST,ColdSite.BOTTOM,ColdSite.NORTH,ColdSite.EAST,ColdSite.TOP,0),literaryEntry()),
    /** 0.4.770, Until Evening (UntilEvening, docs/UNTIL_EVENING_0_4_770.md): Lowry Transfer, a bus terminal on a prairie highway in a
     * blizzard, reached by the night coach (LowrySite). This part, the place, the ride in and the step down at the bay. Not dealt until the story can be finished. */
    UNTIL_EVENING("until_evening",Kind.ONE_SHOT,261,new BoundingBox(-48,-5,-200,24,18,1),literaryEntry()),
    /** 0.4.779, Tether (Tether, docs/TETHER_0_4_779.md): a station above the Earth in the void, its module, airlock and hull (TetherSite).
     * This part, the place, coming in and the airlock. Each reader has a copy of their own. Not dealt until the story can be finished. */
    TETHER("tether",Kind.ONE_SHOT,262,new BoundingBox(TetherSite.WEST,TetherSite.BOTTOM,TetherSite.NORTH,TetherSite.EAST,TetherSite.TOP,TetherSite.SOUTH),literaryEntry()),
    /** 0.4.807, the Repair Visit (RepairVisit, docs/REPAIR_VISIT_0_4_807.md): a row house with water through the kitchen ceiling, its
     * rooms up and down, its yard and the crawl space under it (RepairSite). Dealt from depth 4. */
    REPAIR_VISIT("repair_visit",Kind.ONE_SHOT,270,new BoundingBox(RepairSite.WEST,RepairSite.BOTTOM,RepairSite.NORTH,RepairSite.EAST,RepairSite.TOP,RepairSite.SOUTH),literaryEntry()),
    /** 0.4.808, The Other Platform (OtherPlatform, docs/OTHER_PLATFORM_0_4_808.md): two platforms with the line between them in a tiled
     * tunnel, the train laid when it comes in, the exit stairs behind a gate (PlatformSite). Dealt from depth 16. */
    OTHER_PLATFORM("other_platform",Kind.ONE_SHOT,271,new BoundingBox(PlatformSite.WEST,PlatformSite.BOTTOM,PlatformSite.NORTH,PlatformSite.EAST,PlatformSite.TOP,PlatformSite.SOUTH),literaryEntry()),
    /** 0.4.809, The Night Collection (NightCollection, docs/NIGHT_COLLECTION_0_4_809.md): one side of a residential street at night, seven
     * houses long, a refuse truck working its way down it, the alley out past number 7 (CollectionSite). Outside; dealt from depth 6 after the yard. */
    NIGHT_COLLECTION("night_collection",Kind.ONE_SHOT,272,new BoundingBox(CollectionSite.WEST,CollectionSite.BOTTOM,CollectionSite.NORTH,CollectionSite.EAST,CollectionSite.TOP,CollectionSite.SOUTH),literaryEntry()),
    /** 0.4.810, A Good Night Out (GoodNightOut, docs/GOOD_NIGHT_OUT_0_4_810.md): a social club late on a dance night, its hall and bar and
     * kitchen, the back lot behind it and the woods past the fence (ClubSite). Dealt from depth 5. */
    GOOD_NIGHT_OUT("good_night_out",Kind.ONE_SHOT,273,new BoundingBox(ClubSite.WEST,ClubSite.BOTTOM,ClubSite.NORTH,ClubSite.EAST,ClubSite.TOP,ClubSite.SOUTH),literaryEntry()),
    /** 0.4.812, Starward (Starward, docs/STARWARD_0_4_812.md): a course through the void in the suit's weight, against the clock;
     * dealt once a reader has finished Tether, and again after. One course, shared by everyone who comes through its door. */
    STARWARD("starward",Kind.RECURRING,274,new BoundingBox(StarwardCourse.WEST,StarwardCourse.BOTTOM,StarwardCourse.NORTH,StarwardCourse.EAST,StarwardCourse.TOP,StarwardCourse.SOUTH),literaryEntry()),
    /** 0.4.814, Off Season (OffSeason, docs/OFF_SEASON_0_4_814.md): a guesthouse by the sea out of season, its hall and corridor and two
     * rooms with two beds each (GuestSite). Dealt from return depth 6; two readers to a house. */
    OFF_SEASON("off_season",Kind.ONE_SHOT,275,new BoundingBox(GuestSite.WEST,GuestSite.BOTTOM,GuestSite.NORTH,GuestSite.EAST,GuestSite.TOP,GuestSite.SOUTH),literaryEntry()),
    /** 0.4.819, He Did It (HeDidIt, docs/HE_DID_IT_0_4_819.md): a family's house on three floors, for an evening minding their
     * daughter (SitterSite). Dealt from return depth 5; four sitters to a house. */
    HE_DID_IT("he_did_it",Kind.ONE_SHOT,276,new BoundingBox(SitterSite.WEST,SitterSite.BOTTOM,SitterSite.NORTH,SitterSite.EAST,SitterSite.TOP,SitterSite.SOUTH),literaryEntry());

    /** What a place is to the dealer. */
    public enum Kind {
        /** Connective: dealt freely, never counted as a vignette. */
        GRAY,
        /** Private ordinary moments; never a story, source or random gray deal. */
        INTERLUDE,
        /** A vignette that is finished once and never dealt again. */
        ONE_SHOT,
        /** A vignette that keeps being dealt. */
        RECURRING,
        /**
         * A vignette played one beat per visit, resuming where it was left,
         * until its last beat finishes it. Its saved state keeps the visit
         * it is on under {@code "Visit"} (0 before the first).
         */
        MULTI_VISIT,
        /** Not a carved place at all. */
        HALLWAY
    }

    private static List<DoorSpec> grayDoors(int x,int y,int z){return List.of(new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN),new DoorSpec("far",new BlockPos(x,y,z),Direction.SOUTH,LabyrinthData.DEALT));}
    private static List<DoorSpec> threeDoors(int z,int... xs){var doors=new java.util.ArrayList<DoorSpec>();doors.add(new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN));for(int i=0;i<xs.length;i++)doors.add(new DoorSpec("door_"+i,new BlockPos(xs[i],0,z),Direction.SOUTH,LabyrinthData.DEALT));return List.copyOf(doors);}
    private static List<DoorSpec> countingDoors(){var doors=new java.util.ArrayList<DoorSpec>();doors.add(new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN));for(int i=1;i<=7;i++)doors.add(new DoorSpec("landing_"+i,new BlockPos(6,i*2,-3-i*6),Direction.WEST,LabyrinthData.DEALT));return List.copyOf(doors);}

    private static List<DoorSpec> literaryEntry(){return List.of(new DoorSpec("entry",new BlockPos(0,0,1),Direction.SOUTH,LabyrinthData.RETURN));}

    /**
     * A door built into a place. {@code rel} is its lower half relative to
     * the place's base; {@code facing} is the way it faces: towards the side
     * it is approached from.
     */
    public record DoorSpec(String name, BlockPos rel, Direction facing, String destination) {
    }

    /**
     * How a place is made (0.4.226). The one property every generic pass reads: polish and its dressing, composition
     * ({@link SceneCraft}), the scene reviews, the playtest repairs, the vignette architecture and its shells and exteriors. Each
     * of those used to keep its own list of rooms to leave alone, and a room missing from one list was altered by that pass.
     */
    public enum Made {
        /**
         * Built whole by its own builder: walls, floors, furniture, lights, grounds and papers. No generic pass touches it. A
         * place that does not say otherwise is made this way, so a new room is protected unless it asks for the passes.
         */
        WHOLE,
        /** Built, then dressed by the generic passes: the older halls, hazards and scenes that rely on them for their lights and furniture. */
        DRESSED
    }

    private final String id;
    private final Kind kind;
    private final int slot;
    @Nullable
    private final BoundingBox room;
    private final List<DoorSpec> doors;
    private final Made made;

    LabyrinthPlace(String id, Kind kind, int slot, @Nullable BoundingBox room, List<DoorSpec> doors) {
        this(id, kind, slot, room, doors, Made.WHOLE);
    }

    LabyrinthPlace(String id, Kind kind, int slot, @Nullable BoundingBox room, List<DoorSpec> doors, Made made) {
        this.id = id;
        this.kind = kind;
        this.slot = slot;
        this.room = room;
        this.doors = doors;
        this.made = made;
    }

    /** How the place is made: whole by its own builder, or dressed by the generic passes afterwards. */
    public Made made() {
        return made;
    }

    /**
     * Built whole by its own builder ({@link Made#WHOLE}): no generic furnishing, lighting, shell, composition, review or repair
     * pass may change it. Every such pass asks this, and nothing else, before touching a room.
     */
    public boolean authored() {
        return made == Made.WHOLE;
    }

    public String id() {
        return id;
    }

    public Kind kind() {
        return kind;
    }

    public boolean isVignette() {
        return kind == Kind.ONE_SHOT || kind == Kind.RECURRING || kind == Kind.MULTI_VISIT;
    }

    public boolean isOneShot() {
        return kind == Kind.ONE_SHOT;
    }

    public boolean isMultiVisit() {
        return kind == Kind.MULTI_VISIT;
    }

    /** A vignette that is finished at some point and then never dealt again: a one-shot or a multi-visit. */
    public boolean isFinishable() {
        return kind == Kind.ONE_SHOT || kind == Kind.MULTI_VISIT;
    }

    /**
     * Whether the place has to be made from something first (the Red Room,
     * from a room of the player's), and so is only dealt once it is ready.
     */
    public boolean needsMaking() {
        return this == RED_ROOM;
    }

    /** Which slot above the manor holds the place, or -1 for the hallway's end. */
    public int slot() {
        return slot;
    }

    /** The room with its walls, floor and ceiling, relative to the base; null for the hallway's end. */
    @Nullable
    public BoundingBox room() {
        return room;
    }

    private List<DoorSpec> withOnward;

    /** The authored doors, and the scene's fitted way on into the halls when it has one ({@link OnwardDoors}). */
    public List<DoorSpec> doors() {
        if (withOnward == null) {
            DoorSpec onward = OnwardDoors.doorSpec(this);
            if (onward == null) {
                withOnward = doors;
            } else {
                List<DoorSpec> all = new java.util.ArrayList<>(doors);
                all.add(onward);
                withOnward = List.copyOf(all);
            }
        }
        return withOnward;
    }

    public String doorId(DoorSpec spec) {
        return id + "/" + spec.name();
    }

    public String entryDoorId() {
        return id + "/entry";
    }

    /** Every authored return, including a service exit, belongs to this visit. */
    public boolean isReturnDoor(String doorId) {
        String plain = SceneInstances.plain(doorId);
        return doors.stream().anyMatch(d -> (id + "/" + d.name()).equals(plain)
                && LabyrinthData.RETURN.equals(d.destination()));
    }

    /** How often the dealer picks this gray place relative to the others: the plain gray most, the loops less. */
    public int grayWeight() {
        if (this == JUNCTION || this == GRAY_CORRIDOR) {
            return 3;
        }
        // The camp should feel found, not scheduled.
        return this == EXPLORER_CAMP ? 1 : 1;
    }

    /** The hotel's entry door, and a locked room door either side of each of its four straights. */
    private static List<DoorSpec> hotelDoors() {
        List<DoorSpec> doors = new java.util.ArrayList<>();
        doors.add(new DoorSpec("entry", new BlockPos(0, 0, 1), Direction.SOUTH, LabyrinthData.RETURN));
        for (int k = 0; k <= 3; k++) {
            int x = 3 + 3 * k;
            int z = -3 - 12 * k - 4;
            doors.add(new DoorSpec("room_" + k + "_west", new BlockPos(x - 2, 0, z), Direction.EAST, LabyrinthData.LOCKED));
            doors.add(new DoorSpec("room_" + k + "_east", new BlockPos(x + 2, 0, z), Direction.WEST, LabyrinthData.LOCKED));
        }
        return List.copyOf(doors);
    }

    /** Places the dealer can send a door to without it being a vignette: the gray. */
    public boolean isGray() {
        return kind == Kind.GRAY;
    }

    @Nullable
    public static LabyrinthPlace byId(String id) {
        if ("mother".equals(id) || "mother_of_lost_things".equals(id)) return MOTHER_DEN;
        for (LabyrinthPlace place : values()) {
            if (place.id.equals(id)) {
                return place;
            }
        }
        return null;
    }
}

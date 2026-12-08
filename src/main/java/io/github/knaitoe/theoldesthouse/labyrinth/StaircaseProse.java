package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.*;
import java.util.regex.*;

/**
 * The words of one explorer's five staircase leaves, kept free of game classes. Every
 * sentence states a recorded fact handed in by {@link StaircaseAccount}; what varies is who
 * seems to be writing, which facts the leaves choose, how each is put and the order they come in.
 */
public final class StaircaseProse {
    private StaircaseProse() {}

    /** Four narrators, each with its own hand and its own way of laying out a leaf. */
    public enum Voice {
        WITNESS("WILL"), LETTER("PELAFINA"), SURVEY("ZAMPANO"), LEDGER("PLAIN");
        public final String hand;
        Voice(String hand) { this.hand = hand; }
    }

    /** A written account: its narrator, the title leaf that stays in the binding, and five loose leaves. */
    public record Story(Voice voice, String front, List<String> leaves) {}
    /** One recorded fact: a kind from the table below, its native count, and any name it carries. */
    public record Fact(Kind kind, long count, String value) {}

    public record Kind(String id, String group, double base, double typical, String ledger, String... lines) {}
    /**
     * What the five quiet rooms saw the reader do (0.4.159), as observations only: the first routine item ({@code -1} for none),
     * the coat, the hall glass, who they stood by in the shelter, the porch door, the way out, and HOME for the last leaf.
     */
    public record Read(int routine, String coat, String mirror, String shelter, boolean song, boolean older, String door, String out, String home, boolean drewHands, String drawn, boolean drewHair) {
        public static final Read NONE = new Read(-1, "", "", "", false, false, "", "", "");
        /** Before the kitchen table (0.4.168): nothing drawn. */
        public Read(int routine, String coat, String mirror, String shelter, boolean song, boolean older, String door, String out, String home) { this(routine, coat, mirror, shelter, song, older, door, out, home, false, ""); }
        /** Before the pencil (0.4.196): no face or body drawn. */
        public Read(int routine, String coat, String mirror, String shelter, boolean song, boolean older, String door, String out, String home, boolean drewHands) { this(routine, coat, mirror, shelter, song, older, door, out, home, drewHands, ""); }
        public Read(int routine, String coat, String mirror, String shelter, boolean song, boolean older, String door, String out, String home, boolean drewHands, String drawn) { this(routine, coat, mirror, shelter, song, older, door, out, home, drewHands, drawn, false); }
    }

    // ---------------------------------------------------------------- facts

    private static final List<Kind> KINDS = List.of(
        new Kind("walked","move",1.1,5000,"Walked: {n|metre|metres}",
            "You have walked {n|metre|metres}, all told. The count came down these stairs with you.",
            "{n|metre|metres} on foot. Somewhere along them, going on became a habit.",
            "Your feet kept a count you never asked for: {n|metre|metres}."),
        new Kind("sprinted","move",1.0,3000,"Ran: {n|metre|metres}",
            "You ran {n|metre|metres}. Hurry is written into you.",
            "{n|metre|metres} at a run. The House has noticed how quickly you can leave.",
            "You sprinted {n|metre|metres}. On these stairs, running is how people fall."),
        new Kind("swum","move",1.2,500,"Swam: {n|metre|metres}",
            "You swam {n|metre|metres}. Water held you up and asked for nothing back.",
            "{n|metre|metres} through water. You know how to keep your head above it.",
            "You swam {n|metre|metres}: a long way to trust something you cannot stand on."),
        new Kind("boated","move",1.4,1000,"Rowed: {n|metre|metres}",
            "You rowed {n|metre|metres}. A boat is a thin floor over deep water. You are used to that.",
            "{n|metre|metres} by boat, with a few planks between you and the dark water.",
            "You crossed {n|metre|metres} of water by boat. The oars learned your hands."),
        new Kind("rode","move",1.5,1000,"Rode: {n|metre|metres}",
            "You rode {n|metre|metres}. Something carried you, and you let it.",
            "{n|metre|metres} on horseback. You have trusted another heartbeat with your weight.",
            "You covered {n|metre|metres} in the saddle. Down here there are only your own legs."),
        new Kind("flew","move",2.0,2000,"Flew: {n|metre|metres}",
            "You flew {n|metre|metres}. These stairs only go one way, and it is not up.",
            "{n|metre|metres} on wings. Down here the air has nothing to hold you with.",
            "You glided {n|metre|metres} once the ground let go of you. Remember how that felt."),
        new Kind("fell","move",1.0,200,"Fell: {n|metre|metres}",
            "You fell {n|metre|metres}, all told. The ground was always there to meet you.",
            "{n|metre|metres} of falling, counted a little at a time. Keep to the rail.",
            "You have fallen {n|metre|metres}. The rail is there for a reason."),
        new Kind("climbed","move",1.0,100,"Climbed: {n|metre|metres}",
            "You climbed {n|metre|metres}, hand over hand. These stairs ask that only on the way back.",
            "{n|metre|metres} climbed. You know how to go up when the way down is wrong.",
            "Rung by rung, {n|metre|metres} of climbing. Up is a direction you remember."),
        new Kind("deaths","loss",2.2,5,"Died: {times}",
            "You died {times}. Each time, the world gave you back.",
            "Death had you {times}, and let go {times}.",
            "You have died {times}. The House is not the first place to keep you a while."),
        new Kind("kills","harm",1.5,200,"Killed: {n|creature|creatures}",
            "You killed {n|creature|creatures}. The count is kept. The reasons are not.",
            "{n|creature|creatures}, killed by your hand. The fire will not ask which you regret.",
            "Your hands have ended {n|life|lives}. Down here, that number is very quiet."),
        new Kind("broke","harm",1.8,1,"Last broken: {x}",
            "Your last break in the Overworld: {x}. Something stood there. Now a space does.",
            "{X}, broken: the last block you broke in the Overworld.",
            "The Overworld kept a record of what you broke. The latest entry is {x}."),
        new Kind("built","make",2.0,1,"Last placed: {x}",
            "Your last block in the Overworld: {x}. Up there, it may still stand.",
            "{X}, placed by your hand: your latest placement in the Overworld.",
            "You build. The last proof of it in the Overworld is {x}."),
        new Kind("bread","make",1.3,30,"Bread: {n|loaf|loaves}",
            "You made {n|loaf|loaves} of bread. Your hands know work that keeps a person alive.",
            "{n|loaf|loaves} of bread, made by you. Nothing down here will feed you like that.",
            "You baked bread {times}. On these stairs, no one is baking any for you."),
        new Kind("enchanted","make",1.5,10,"Enchanted: {n|thing|things}",
            "You enchanted {n|thing|things}. You have bargained with strange light before.",
            "{n|enchantment|enchantments}, laid down by your hand. Some words cost more than ink.",
            "You have enchanted {times}. The fire below is the plainest magic you will meet."),
        new Kind("bred","care",1.6,20,"Bred: {times}",
            "You bred animals {times}. There are lives in the world that began with you.",
            "Animals were born {times} because you fed their parents. Care is in your record.",
            "You coaxed animals into families {times}. That kind of patience is rare."),
        new Kind("cared","care",3.0,1,"Touched: {x}",
            "You put your hand on {x}. The ink keeps the touch, not where it led.",
            "{X} let you close. The House remembers who you were gentle with.",
            "Of everything in the House, you stopped for {x}."),
        new Kind("fish","care",1.8,20,"Fish: {n}",
            "You caught {n|fish|fish}. Patience is in your record, the kind that waits at water.",
            "{n|fish|fish}, drawn up out of the dark. You know how to wait for what lies below.",
            "You have fished {times}. The dark down here is deeper, and nothing bites."),
        new Kind("cake","play",1.6,7,"Cake: {n|slice|slices}",
            "You ate {n|slice|slices} of cake. Once, there was reason to celebrate.",
            "{n|slice|slices} of cake. Not every page of you is dark.",
            "Cake, {times}. The House has never been invited to a party."),
        new Kind("flowers","play",1.6,5,"Potted: {n|flower|flowers}",
            "You potted {n|flower|flowers}. You make small things grow in small places.",
            "{n|flower|flowers} in pots because of you. Nothing grows on these stairs.",
            "You gave flowers a pot {times}. Small kindnesses count too."),
        new Kind("music","play",1.6,20,"Music: {times}",
            "You played music {times}. The stairwell would like to hear it.",
            "You set music playing {times}. Down here only the fires make a sound.",
            "You made sound for its own sake {times}. That is a kind of company."),
        new Kind("bells","play",1.5,5,"Bells: {n}",
            "You rang a bell {times}. Someone, somewhere, was meant to hear.",
            "{n|bell|bells} rung by you. The House does not answer bells.",
            "You have rung bells {times}. Listen. Nothing rings down here."),
        new Kind("traded","trade",1.4,30,"Trades: {n}",
            "You traded with villagers {times}. For a while, things had an agreed value.",
            "{n|bargain|bargains} struck with villagers. You know how to give to get.",
            "You have traded {times}. The fire takes paper and gives light. That is a trade too."),
        new Kind("slept","rest",1.2,20,"Nights in a bed: {n}",
            "You slept in a bed {times}. Not every darkness needed a fire.",
            "{n|night|nights} in a bed. Every one of them ended in waking.",
            "You have lain down and let the night pass {times}. There is no night down here."),
        new Kind("hours","rest",0.9,20,"Hours: {n}",
            "You have spent {n|hour|hours} in this world. A few minutes of it are on these pages.",
            "{n|hour|hours} of play, all told. The stairs keep their own clock.",
            "Your record holds {n|hour|hours} of you. Five leaves cannot hold much of that."),
        new Kind("retreat","house",2.6,1,"Left unfinished: {x}",
            "You turned back from {x} with its story unfinished. The door let you go.",
            "In {x} you chose to leave before the end. That is written here too.",
            "You walked out of {x} and left it open."),
        new Kind("lost","house",3.0,1,"With the Mother: {x}",
            "Something of yours is still in the Mother's keeping: {x}.",
            "{X} is in the den, and not with you. The House still counts it as yours.",
            "The Mother of Strays has {x}, which was yours. She keeps what she takes."),
        new Kind("manor","house",1.8,3,"Slept in the manor: {times}",
            "You slept inside the manor {times}. The House has held you still, not only moved you.",
            "You closed your eyes in the manor {times}, and the House let you wake.",
            "{Times} you slept under the House's roof. It watched the whole night."),
        new Kind("letters","house",1.6,5,"Letters read: {n}",
            "You read {n|letter|letters} here. For a moment, the House had a reader.",
            "{n|letter|letters}, opened and read by you. Someone was writing to be read.",
            "You have read {n|letter|letters} in the House. This page is not a letter. It is closer."),
        new Kind("deepest","house",1.5,12,"Doors deep: {n}",
            "You went {n|door|doors} deep before these stairs. Each one closed behind you.",
            "{n|door|doors} down. The House remembers every threshold you crossed.",
            "You opened your way {n|door|doors} into the House. These stairs are the deepest door."),
        // 0.4.194: what the rooms did afterwards (the owner: "Ensure you're updating literature too").
        new Kind("ghosts_lore","house",2.3,3,"At the Barretts: {x}",
            "You remember {x} from the Barretts' house.",
            "In the Barretts' house, you found {x}.",
            "What you found at the Barretts': {x}."),
        new Kind("followed","house",2.8,1,"Followed home: {x}",
            "{X} followed you home. Out there, in your own world, it still knows where you are.",
            "Something came home with you from the House: {x}.",
            "You brought {x} home without meaning to. It has not gone back."),
        new Kind("remembered","house",2.2,2,"Kept in the manor: {n|room|rooms}",
            "The manor kept {n|room|rooms} for you. Nobody else could see what it kept.",
            "In the manor you saw {x}. Nobody else did.",
            "{n|room|rooms} came back to the manor with you, small enough to keep."),
        // 0.4.201: the Winchester's upper ledger, which kept a room for every kind of creature the reader had killed.
        new Kind("ledger","house",2.4,4,"Rooms in the ledger: {n|room|rooms}",
            "The upper ledger kept {n|room|rooms} for what you had killed. Your name was written under them.",
            "{n|room|rooms} in a house that is never finished, one for each kind of thing you killed.",
            "The carpenters built {n|room|rooms} for your dead, and left a line for your name."),
        new Kind("unwound","house",2.0,1,"Line taken back: {times}",
            "{Times} the line paid out through your fingers, back toward the cave.",
            "The cave pulled your line back {times}. Each time you let it go.",
            "You laid a line through the halls, and {times} something at the far end took it back."),
        // 0.4.649: the King's country (docs/SLEEPING_KING_0_4_649.md); the first line is the proposal's, turned to the reader.
        new Kind("ruled","house",2.4,1,"The King: {x}",
            "In a country ruled into squares you were a thing while you kept its rules, and a line when you did not.",
            "An old man was dreaming a country in squares. On it you were as much of a thing as his dream made of you.",
            "You crossed a country of squares, a thing on some and a line on others, and left the King {x}."),
        // 0.4.698: the house that expected the reader (docs/A_PLACE_FOR_YOU_0_4_698.md), by how the reader left it.
        new Kind("expected","house",2.3,1,"Mara's house: {x}",
            "A house you had never lived in laid a place for you. You left it {x}.",
            "Your name was on a card at somebody's table. You left that house {x}.",
            "They kept an evening for you in a house across the road. You left it {x}."),
        // 0.4.734: the list (docs/THE_LIST_0_4_734.md), by how the reader's four nights left it.
        new Kind("listed","house",2.3,1,"Lamesa: {x}",
            "A town kept a list five names long. You left it {x}.",
            "In a town on the high plains there was a list of five names. You left it {x}.",
            "Four nights running it was ten o'clock in Lamesa. You left the list {x}."));

    private static final String[] QUIET = {
        "This leaf is nearly blank. Whatever you did before the House, you did quietly.",
        "The ink thins here. Some of a life is not the kind that gets counted.",
        "A clean page, creased once down the middle, as if folded around something small.",
        "Only a few words survive the damp: you were here, and you kept going.",
        "The page was written on and scraped clean. The pen dug in anyway.",
        "Here the writing stops mid-word, as if whoever held the pen heard you coming."};

    private static final Map<String,String[]> TITLES = Map.of(
        "move",new String[]{"The road","Distance","Feet"}, "loss",new String[]{"Returns","The count"},
        "harm",new String[]{"Hands","What fell"}, "make",new String[]{"Work","What you made"},
        "care",new String[]{"Gentleness","What you kept"}, "play",new String[]{"Small joys","Noise"},
        "trade",new String[]{"Exchange","Bargains"}, "rest",new String[]{"Rest","Nights"},
        "house",new String[]{"The House","Thresholds"}, "quiet",new String[]{"Blank","Margin"});

    private static final String[] WITNESS_CLOSE = {"The stairs went on listening.","Somewhere below, a fire is waiting for this.",
        "The ink dried before you could argue.","That is the page. The rest stayed with you.","Read it once more. Then it is fuel.",
        "It is less than you were. It is what was written."};
    private static final String[] WITNESS_END = {"All of you that fits on five leaves.\n\nYou may still go back.",
        "When this burns, the stairs open.\n\nYou may still go back."};
    private static final String[] LETTER_OPEN = {"Dear {name},","My dear {name},","{name},","Dearest,","Again, {name},"};
    private static final String[] LETTER_CLOSE = {"Go carefully.","Keep the fire small.","Burn this when you must.","I am still counting.",
        "Yours, in the walls","Write back, if stairs allow."};
    private static final String[] LETTER_END = {"There is no more paper. Go on, or go home. I would forgive either.",
        "My last leaf. What is below, you meet with your own hands."};
    private static final String[] SURVEY_NOTE = {"[Figure exact. Meaning disputed.]","[Cf. the stairs, which no tape has measured.]",
        "[Margin scorched.]","[Underlined twice in another hand.]","[The rest of the line is illegible.]","[See the next landing.]"};
    private static final String[] SURVEY_END = {"[End of survey. Depth below unmeasured.]","[Final leaf. The staircase defies the tape.]"};
    private static final String[] LEDGER_NOTE = {"Carried forward.","Balance unknown.","Checked twice.","No receipt given.","Entered in the dark.",
        "Payable on the next landing."};
    private static final String[] LEDGER_END = {"Account closed. You may still go back.","Nothing further owed. What remains is not on paper."};
    private static final String[] ROMAN = {"I","II","III","IV","V"};

    // ---------------------------------------------------------------- places and names

    private static final Map<String,String> PLACES = new HashMap<>();
    static { PLACES.put("backseat","the car among the pines"); }
    static { PLACES.put("dare_in_the_dark","the girls' bathroom on the third floor"); }
    static { PLACES.put("feet_up","the house where the floor was lava"); }
    static { PLACES.put("whistlers","the fire lookout"); }
    static { PLACES.put("work_print","the video shop"); }
    static { PLACES.put("polaroid_trail","the back yard"); }
    static { PLACES.put("left_right","the road past the toll"); }
    static { PLACES.put("dead_air","the basement studio"); }
    static { PLACES.put("god_of_the_pitt","the passages under the cave"); }
    static { PLACES.put("closing_hall","the hall that closed"); }
    static { PLACES.put("storeroom","the storeroom behind the spring door"); }
    static { PLACES.put("stillness","the low hall where it breathed on me"); }
    static { PLACES.put("line","the dark with the line through it"); }
    static { PLACES.put("own_light","the fork where my light went on without me"); }
    static { PLACES.put("polybius","the arcade where the black machine was"); }
    static { PLACES.put("replacement","the street where one house stood open"); }
    static { PLACES.put("last_swimmer","the pool at closing time"); }
    static { PLACES.put("vacant_possession","the flat on moving day"); }
    static { PLACES.put("people_lights","the house Stan built"); }
    static { PLACES.put("place_for_you","Mara's house"); }
    static { PLACES.put("second_person","the flat above the launderette"); }
    static { PLACES.put("deer_road","the county road"); }
    static { PLACES.put("state_route","the state route"); }
    static { PLACES.put("marsh_supper","the Marsh farm"); }
    static { PLACES.put("tall_grass","the grass by the county road"); }
    static { PLACES.put("growing_things","the Barretts' back yard"); }
    static { PLACES.put("last_crossing","the flood station"); }
    static { PLACES.put("pinehook","the cabin at Pinehook"); }
    static { PLACES.put("the_drawing","the village square"); }
    static { PLACES.put("the_house_on_the_corner","the house on the corner"); }
    static { PLACES.put("the_black_city","the city on the ice"); }
    static { PLACES.put("the_kept","the machine"); }
    static { PLACES.put("last_orders","the bar"); }
    static { PLACES.put("bike_night","Calder Falls"); }
    static { PLACES.put("pell_house","Wren Close"); }
    static { PLACES.put("ones_already_inside","the lodging house"); }
    static { PLACES.put("a_sort_of_thing","the ruled country"); }
    static { PLACES.put("not_yet","the machine's ward"); }
    static { PLACES.put("waxworks","the waxworks"); }
    static { PLACES.put("cold_room","the cold room"); }
    static { PLACES.put("until_evening","the night coach to Lowry"); }
    static { PLACES.put("tether","the station above the Earth"); }
    static { PLACES.put("starward","the course among the stars"); }
    static { PLACES.put("last_seen","the park by the archive"); }
    static { PLACES.put("fallow","the station in the wheat"); }
    static { PLACES.put("the_list","Lamesa at night"); }
    static { PLACES.put("a_little_longer","the radio shop"); }
    static { PLACES.put("household","the landing where the household camped"); }
    static {
        String[][] names = {
            {"junction","the junction"},{"gray_corridor","the gray corridor"},{"floorboards","the room of loose boards"},
            {"red_room","the red room"},{"hide_and_clap","the hide-and-clap room"},{"long_hallway","the long hallway"},
            {"spiral_stair","the spiral stair"},{"hotel_hallway","the hotel corridor"},{"model_home","the model home"},
            {"harrigan","Mr. Harrigan's study"},{"flooded_passage","the flooded passage"},{"fractured_walkway","the broken walkway"},
            {"compression_passage","the narrowing passage"},{"false_distance","the corridor that lied"},{"light_sink","the room that ate light"},
            {"moving_threshold","the moving doorway"},{"duplicate_passage","the doubled passage"},{"gravity_drift","the leaning passage"},
            {"explorer_camp","the explorers' camp"},{"mother_of_strays","the Mother's den"},{"folded_maze","the folded maze"},
            {"deep_maze","the deep maze"},{"abyss_maze","the lowest maze"},{"straight_hall","a straight hall"},{"bent_hall","a bent hall"},
            {"alcove_hall","a hall with alcoves"},{"offset_hall","a hall that steps aside"},{"service_landing","a service landing"},
            {"jogged_hall","a hall with a jog in it"},{"forked_hall","a hall that forks"},{"pillar_hall","a hall of pillars"},{"zigzag_hall","a hall that zigzags"},{"vaulted_hall","a hall with a ceiling far too high"},{"crumbled_hall","a hall whose floor had fallen in"},{"borrowed_light","a dressing room with a lamp and a mirror"},{"service_lift","a pantry with a dumbwaiter"},{"turning_landing","a stairwell with a landing that turned"},{"lamp_rooms","four dim rooms and one beam of light"},{"twin_lift","a lift hall with two lifts on one weight"},{"turning_stair","a tall stairwell of turning landings"},
            {"cross_hall","a crossing hall"},{"laundry_hall","a hall hung with washing"},{"bedroom_hall","a hall of bedroom doors"},{"atrium_hall","a well with a balcony round it"},{"cistern_hall","a walk over still water"},{"stacks_hall","the stacks"},{"quiet_room","the quiet room"},{"drowned_town","the drowned town"},
            {"preserved_cave","the cave under the lake"},{"shallows","the shallows"},{"phone_canoe","the canoe"},
            {"goatman","the door in the woods"},{"ted_caver","the narrow cave"},{"zampano_courtyard","the blind man's courtyard"},
            {"whale","the institute post room"},{"barn_well","the well by the barn"},{"plain","the open plain"},{"hospital","the night ward"},
            {"karen_room","Karen's room"},{"holloway_camp","Holloway's camp"},{"seance","the seance parlour"},
            {"wallpaper_nursery","the yellow nursery"},{"blind_stretch","the blind stretch"},{"hotel","the hotel"},
            {"hotel_grounds","the hotel grounds"},{"hill_nursery","the Hill House nursery"},{"miniatures","the miniatures workshop"},
            {"masque","the seven rooms"},{"usher","the Usher vault"},{"winchester","the Winchester wing"},{"child_room","the child's room"},
            {"crimson_hall","the crimson hall"},{"bly_route","the Lady's route"},{"elk_lot","the roadside lot"},
            {"elk_fan","the room with the fan"},{"mapping_interior","the crawlspace house"},{"holy_rabbit","the rabbit's house"},
            {"confession","the confession"},{"elk_carcasses","the cut under the ridge"},{"costume_night","costume night"},
            {"movie_night","movie night"},{"winter_lake","the frozen lake"},{"camp_blood","Camp Blood"},
            {"devils_rock","the diary room"},{"wheel","the wheel of rooms"},{"ghosts_set","the haunted set"},
            {"end_world_cabin","the cabin at the end"},{"family_copy","your family's copied home"},{"old_cabin","the old man's cabin"},
            {"stone_gallery","a stone gallery"},{"stone_crossing","a stone crossing"},{"stone_descent","a stone stair"},
            {"hallway_end","the impossible hallway"},{"three_fingers","the cottage on the mill road"},{"lake_house","the house under the lake"},
            {"borrasca","Drisking"}};
        for (String[] n : names) PLACES.put(n[0], n[1]);
    }
    /** A room's name as prose, never its internal identifier. */
    public static String place(String id) {
        String clean = id.contains(":") ? id.substring(id.indexOf(':') + 1) : id;
        return PLACES.getOrDefault(clean, "a room the House has not named");
    }
    /** 0.4.199: the page after a leaf that quotes a line the reader wrote in their journal in a place (journal/Quotes). */
    public static final String QUOTE_MARK = " you wrote:\n\n\"";
    /** In a straight hall you wrote: "it is longer than it was" */
    public static String quoted(String placeId, String line) { return "In " + place(placeId) + QUOTE_MARK + line + "\""; }
    /** Whether the House has a name for this room. */
    public static boolean named(String id) { return !id.isEmpty() && PLACES.containsKey(id.contains(":") ? id.substring(id.indexOf(':') + 1) : id); }
    public static int longestPlace() { return PLACES.values().stream().mapToInt(String::length).max().orElse(0); }
    /** A fact of a known kind, or nothing when the record holds none of it. */
    public static Optional<Fact> fact(String id, long count, String value) {
        if (count <= 0 && value.isBlank()) return Optional.empty();
        return KINDS.stream().filter(k -> k.id.equals(id)).findFirst().map(k -> new Fact(k, Math.max(1, count), shortName(value)));
    }
    static String shortName(String text) {
        String clean = text.replaceAll("[\\p{Cntrl}]", "").trim();
        int end = clean.offsetByCodePoints(0, Math.min(24, clean.codePointCount(0, clean.length())));
        return clean.substring(0, end);
    }

    /** Five linked chapters. Counts choose memories; the prose does not reproduce a statistics screen. */
    public static Story compose(String name, List<Fact> facts, long seed) { return compose(name, facts, seed, Read.NONE); }
    public static Story compose(String name, List<Fact> facts, long seed, Read read) { return compose(name, facts, seed, read, ""); }
    /**
     * 0.4.373: with the reader's AGE read known (tentative is enough), the voice follows it: the ledger for ANALOG, the letter for
     * TRANSITIONAL, the witness or the survey for DIGITAL (whichever of the two the seed leans to). Without it the voice is drawn as
     * before, so a book with no read is exactly today's.
     */
    public static Story compose(String name, List<Fact> facts, long seed, Read read, String age) {
        var rng=new Random(mix(seed));Voice voice=voice(Voice.values()[rng.nextInt(Voice.values().length)],age);
        var remaining=new ArrayList<>(facts);
        remaining.sort(Comparator.comparingDouble((Fact f)->f.kind.base*(1+Math.min(1,f.count/f.kind.typical))).reversed());
        String[][] groups={{"move"},{"make","care","play","trade"},{"loss","harm","rest"},{"house"}};
        String[] titles={"I. Outside","II. The hands","III. What happened","IV. The door","V. Below"};
        String[] opening={"The first sheet catches on the cover.","The corner you folded is still warm.","There is a thumbprint beside the next line.","The writing reaches the fold.","A line continues onto the back of the sheet."};
        String[] quiet={"No place has been written beside your name. The stairs have room for it.",
            "Here the writer leaves a space for what your hands have done. It has not been filled.",
            "This part has been left unwritten. I cannot give you a grief because I need one.",
            "You are here now. The page has caught up with the person carrying it."};
        String[] close={"You lift the caught corner and go on.","You flatten it with the same hand.","You turn the sheet without covering the print.","The next word is underneath your thumb."};
        var leaves=new ArrayList<String>();
        for(int i=0;i<4;i++){
            final int chapter=i;
            Fact chosen=remaining.stream().filter(f->List.of(groups[chapter]).contains(f.kind.group)).findFirst().orElse(null);
            if(chosen==null&&i<3)chosen=remaining.stream().filter(f->!f.kind.group.equals("house")).findFirst().orElse(null);
            String memory=chosen==null?quiet[i]:memory(chosen);if(chosen!=null)remaining.remove(chosen);
            // The read's own leaves: the hands, what happened under the eaves, and the door.
            String own=i==1?hands(read):i==2?eaves(read):i==3?door(read):"";if(!own.isEmpty())memory=own;
            String line=switch(voice){case WITNESS->opening[i];case LETTER->i==0?"Dear "+name+",":opening[i];case SURVEY->i==0?"The name on the cover is "+name+".":opening[i];case LEDGER->i==0?"I entered your name: "+name+".":opening[i];};
            leaves.add(titles[i]+"\n\n"+line+" "+memory+"\n\n"+close[i]);
        }
        String ending=ending(voice,read.home);
        leaves.add(titles[4]+"\n\n"+ending);
        return new Story(voice,front(voice,name),List.copyOf(leaves));
    }
    /** The voice the seed drew, turned by the reader's AGE read when there is one. */
    static Voice voice(Voice drawn, String age) {
        return switch (age) {
            case "ANALOG" -> Voice.LEDGER;
            case "TRANSITIONAL" -> Voice.LETTER;
            case "DIGITAL" -> drawn == Voice.WITNESS || drawn == Voice.SURVEY ? drawn : drawn == Voice.LETTER ? Voice.WITNESS : Voice.SURVEY;
            default -> drawn;
        };
    }
    /** The last leaf. With HOME known the letter writer knows where home is; the other three each change one sentence. */
    static String ending(Voice voice, String home) {
        return switch(voice){
            case WITNESS->"The lower corner is gone. You turn the paper and find the thumbprint coming through. You have carried it down with you. "+switch(home){case "HAVEN"->"The last word was under it: supper.";case "DANGER"->"The last word was under it, written small enough not to be heard: return.";case "RUNAWAY"->"The last word was under it: road.";default->"The last word was under it: return.";};
            case LETTER->switch(home){
                case "HAVEN"->"I nearly wrote come home, and this time I know where that is: the porch light, the plate kept warm. The corner has burned through; your thumb shows behind the paper. Go up the steps.";
                case "DANGER"->"I nearly wrote come home. I know what that word does to you, so here is which door to use: the side gate. The corner has burned through; your thumb shows behind the paper.";
                case "RUNAWAY"->"I nearly wrote come home. You were already down the gravel, so I will not ask. The road goes on past the mailbox. The corner has burned through; your thumb shows behind the paper.";
                default->"I nearly wrote come home. I do not know where that is for you. The corner has burned through; your thumb shows behind the paper. Come back to whoever is holding it.";};
            case SURVEY->"The fold has opened. On its other side the writer drew a hand, then rubbed it out. Your own hand fills the space. "+switch(home){case "HAVEN"->"Above you, a light is left on at the top of the stairs.";case "DANGER"->"Above you, the staircase has a way back, and a second beside it.";case "RUNAWAY"->"Below you, the stairs go on like a road.";default->"Above you, the staircase still has a way back.";};
            case LEDGER->"I left room for a final entry. The paper split along the fold before I could make it. Through the slit I can see your hand. "+switch(home){case "HAVEN"->"Carried forward: a plate, kept warm.";case "DANGER"->"Entered: which door to use.";case "RUNAWAY"->"Balance: the road.";default->"You are still carrying the book.";};};
    }
    private static final String[] ROUTINE = {"the silk wrap","the curl cream","the wide-tooth pick","the scalp oil","the rat-tail comb","the hair ties","the paddle brush","the dry shampoo","the claw clip","the pocket comb","the tin of pomade","the washcloth on the tap",
        "the satin bonnet","the edge brush","the hot rollers","the wave brush"};
    private static String coatName(String coat) { return HouseReadWardrobe.the(coat); }
    private static String figure(String who, boolean older) { return who.equals("man") ? older ? "the man" : "the boy" : older ? "the woman" : "the girl"; }
    /** II. The hands: the routine before bed and the coat in the cold hall. */
    public static String hands(Read r) {
        String item = r.routine >= 0 && r.routine < ROUTINE.length ? ROUTINE[r.routine] : "", coat = coatName(r.coat); boolean turned = r.mirror.startsWith("turned") || r.mirror.startsWith("covered");
        if (!item.isEmpty() && !coat.isEmpty()) return "Before bed your hands went to " + item + " first; in the cold hall, to " + coat + ".";
        if (!item.isEmpty()) return "Before bed your hands went to " + item + " first. The writer drew it in the margin.";
        if (!coat.isEmpty()) return turned ? "In the cold hall your hands found " + coat + ", and turned the glass to the wall." : "In the cold hall your hands went through the hangers to " + coat + ".";
        // 0.4.168: the kitchen table, when nothing else fills the leaf; 0.4.196: with the face and the body the pencil drew.
        if (r.drewHands || r.drewHair) return "You drew yourself once at a kitchen table" + (r.drawn.isEmpty() ? "" : ", " + r.drawn) + (r.drewHands ? ", and pressed hard on the hands" : "") + (r.drewHair ? (r.drewHands ? " and filled in the hair" : ", and filled in the hair") : "") + ".";
        if (!r.drawn.isEmpty()) return "You drew yourself once at a kitchen table, " + r.drawn + ".";
        return "";
    }
    /** III. What happened: who the reader stood by under the eaves, or that they went out to the lantern alone. */
    static String eaves(Read r) {
        return switch (r.shelter) {
            case "man", "woman" -> r.song ? "Under the eaves you stood beside " + figure(r.shelter, r.older) + " until the song ran out." : "Under the eaves you stood a while beside " + figure(r.shelter, r.older) + ".";
            case "middle" -> "Under the eaves you stood in the middle of the floorboards, between the two of them" + (r.song ? ", until the song ran out." : ".");
            case "lantern" -> "Under the eaves you walked past them both and out to the lantern on the dock, alone" + (r.song ? ", until the song ran out." : ".");
            case "looked_man", "looked_woman" -> "Under the eaves your eyes kept going back to " + figure(r.shelter.substring(7), r.older) + ".";
            case "looked_both" -> "Under the eaves you looked from one stranger to the other.";
            // 0.4.172: a dance ends the song.
            case "danced_man", "danced_woman" -> "Under the eaves you took " + figure(r.shelter.substring(7), r.older) + "'s hand and danced, and the jukebox clicked off.";
            case "danced_middle" -> "Under the eaves you danced with the two of them, and the jukebox clicked off.";
            default -> "";
        };
    }
    /** IV. The door: what the reader did when the supper whistle blew, and the way they left. */
    static String door(Read r) {
        String did = switch (r.door) {
            case "in" -> "When the whistle blew you went up the steps and through the screen door.";
            case "lattice" -> "When the whistle blew you went under the porch, behind the lattice.";
            case "window" -> "When the whistle blew you looked in at the lit window and stayed on the lawn.";
            case "road" -> "When the whistle blew you walked down the gravel to the road.";
            default -> "";
        };
        String left = switch (r.out) { case "kitchen" -> "You left through the front hall."; case "gate" -> "You left by the side gate."; case "road" -> "You left by the dirt road through the trees."; default -> ""; };
        return did.isEmpty() ? left.isEmpty() ? "" : left.replace("You left", "You left that yard") : left.isEmpty() ? did : did + " " + left;
    }
    private static String memory(Fact f){
        String value=f.value;
        return switch(f.kind.id){
            case "walked"->"You have travelled on foot. Here your boots bring you round the same open shaft.";
            case "sprinted"->"You have run. Here the rail bends ahead of you, and the next landing stays below.";
            case "swum"->"You have swum. The page has no water on it, but your fingers hesitate at the dark edge.";
            case "boated"->"You have travelled by boat. You turn the paper sideways, as if its narrow fold might hold a seat.";
            case "rode"->"You have ridden a horse. Here you have to carry your own weight down every tread.";
            case "flew"->"You have flown. There is enough empty air here to make that a difficult thing to remember.";
            case "fell"->"You have fallen. Your hand settles over the split in the paper.";
            case "climbed"->"You have climbed. You look up at the way you came; the rail runs out of sight.";
            case "deaths"->f.count==1?"You died, and returned. The writer crossed out the word final.":"You have died and returned. The writer keeps crossing out the word final.";
            case "kills"->"You have killed. A blot obscures what was written after that. You hold the page to the light.";
            case "broke"->"The last Overworld block you broke was "+value+". The writer has shaded its empty square.";
            case "built"->"You placed "+value+" in the Overworld. The writer drew its edges before drawing this staircase.";
            case "bread"->"You have made bread. Beside the line is a small oval, cut down the middle.";
            case "enchanted"->"You have laid an enchantment on something. Here you keep the written side away from the flame.";
            case "bred"->"You have bred animals. The writer began a second name beneath the first, and stopped.";
            case "cared"->"You stopped for "+value+". That name is written carefully. There is no blot beside it.";
            case "fish"->"You have caught fish. A curved stroke hangs from the margin like a hook.";
            case "cake"->"You have eaten cake. The writer drew a plate and left a piece on it.";
            case "flowers"->"You have potted flowers. There is a pot in the margin; the stem runs into the next line.";
            case "music"->"You have played music. Here you pause over a line of notes with no instrument named.";
            case "bells"->"You have rung a bell. The writer pressed so hard on that word that you can feel it on the back.";
            case "traded"->"You have traded with villagers. Two hands meet at the fold. Neither has been drawn empty.";
            case "slept"->"You have slept in a bed. The writer left the blanket open on one side.";
            case "hours"->"You have spent time in this world. It takes you less than a minute to turn this page.";
            case "lost"->"The Mother still holds "+value+". The name runs off the page. You unfold the corner to read it.";
            case "retreat"->"You returned safely from "+value+". The line that led there has been drawn back toward you.";
            case "manor"->"You have slept in the manor. The bed in the margin has a door beside it, standing open.";
            case "letters"->"You have read the House's letters. A sentence on this page has been copied in a different hand.";
            case "deepest"->"You have gone farther into the House. The writer has run out of room and turned the paper.";
            case "followed"->"Something followed you home: "+value+". The writer has left the door in the margin unlatched.";
            case "remembered"->"The manor kept "+value+" for you. In the margin, a room has been drawn very small.";
            case "unwound"->"The cave took your line back. A thread runs off the edge of the page.";
            case "ruled"->"You crossed the King's country. The writer has drawn you twice in the margin, once filled in and once in outline.";
            case "expected"->"A house expected you. In the margin, a folded card with nothing written on it.";
            case "listed"->"You were in a town with a list in it. In the margin, five short lines, some of them struck through.";
            case "ledger"->"The upper ledger kept a room for everything you killed. The plan of a house is drawn in the margin, its last room empty.";
            default->"The page has room for a memory that has not been written.";};
    }

    private static String frame(Voice voice, int leaf, String group, String body, String close, String opener, String name, Random rng) {
        return switch (voice) {
            case WITNESS -> ROMAN[leaf] + ". " + pick(TITLES.get(group), rng) + "\n\n" + body + "\n\n" + close;
            case LETTER -> opener.replace("{name}", name) + "\n\n" + body + "\n\n" + close;
            case SURVEY -> "Leaf " + (leaf + 1) + ".\n\n" + body + "\n\n" + close;
            case LEDGER -> "Leaf " + (leaf + 1) + " of 5\n\n" + body + "\n\n" + close;
        };
    }
    private static String front(Voice voice, String name) {
        return "HOUSE OF LEAVES\n\n"+name+"\n\nA strip of paper remains in the stitching. On its scorched edge someone wrote: I kept the cover.";
    }
    /**
     * The title leaf for an account saved before its title was stored. Those books have always shown
     * these exact words; a saved original keeps them, whatever new books now say.
     */
    public static String legacyFront(String name) {
        return "HOUSE OF LEAVES\n\nas found by " + name + "\n\nIts five leaves are loose on the stairs below, one to a flight. Bind each here, then give it to the next fire.";
    }

    private static List<Fact> diverse(List<Fact> sorted, int wanted) {
        var picked = new ArrayList<Fact>(); var groups = new HashSet<String>();
        for (var f : sorted) if (picked.size() < wanted && groups.add(f.kind.group)) picked.add(f);
        for (var f : sorted) if (picked.size() < wanted && !picked.contains(f)) picked.add(f);
        return picked;
    }
    private static String sentence(Fact f, long seed, String name) {
        int variant = Math.floorMod(new Random(seed ^ f.kind.id.hashCode() * 0x9E3779B97F4A7C15L).nextInt(), f.kind.lines.length);
        return fill(f.kind.lines[variant], f, name);
    }
    private static final Pattern PLURAL = Pattern.compile("\\{n\\|([^|}]*)\\|([^}]*)\\}");
    private static String fill(String template, Fact f, String name) {
        Matcher m = PLURAL.matcher(template); var out = new StringBuilder();
        while (m.find()) m.appendReplacement(out, Matcher.quoteReplacement(number(f.count) + " " + (f.count == 1 ? m.group(1) : m.group(2))));
        m.appendTail(out);
        String text = out.toString().replace("{n}", number(f.count)).replace("{Times}", capital(times(f.count))).replace("{times}", times(f.count))
            .replace("{X}", capital(f.value)).replace("{x}", f.value).replace("{name}", name);
        return capital(text);
    }
    /** Spreads nearby seeds apart; java.util.Random's first draws follow small seeds too closely. */
    private static long mix(long z) {
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L; z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL; return z ^ (z >>> 31);
    }
    private static String number(long n) { return String.format(Locale.ROOT, "%,d", n); }
    private static String times(long n) { return n == 1 ? "once" : n == 2 ? "twice" : number(n) + " times"; }
    private static String capital(String s) { return s.isEmpty() ? s : s.substring(0, s.offsetByCodePoints(0, 1)).toUpperCase(Locale.ROOT) + s.substring(s.offsetByCodePoints(0, 1)); }
    private static <T> T pick(T[] options, Random rng) { return options[rng.nextInt(options.length)]; }
    private static List<String> shuffled(String[] options, Random rng) { var list = new ArrayList<>(List.of(options)); Collections.shuffle(list, rng); return list; }

    public static List<List<String>> specimens() {
        String name = "W".repeat(16), wide = "W".repeat(24), longPlace = PLACES.values().stream().max(Comparator.comparingInt(String::length)).orElseThrow();
        long max = Integer.MAX_VALUE;
        var books = new ArrayList<List<String>>();
        for (Voice voice : Voice.values()) {
            var pages = new ArrayList<String>(); pages.add(front(voice, name));
            String[] closes = switch (voice) { case WITNESS -> WITNESS_CLOSE; case LETTER -> LETTER_CLOSE; case SURVEY -> SURVEY_NOTE; case LEDGER -> LEDGER_NOTE; };
            String[] ends = switch (voice) { case WITNESS -> WITNESS_END; case LETTER -> LETTER_END; case SURVEY -> SURVEY_END; case LEDGER -> LEDGER_END; };
            String longestClose = Arrays.stream(closes).max(Comparator.comparingInt(String::length)).orElseThrow();
            String longestTitle = TITLES.values().stream().flatMap(Arrays::stream).max(Comparator.comparingInt(String::length)).orElseThrow();
            String opener = Arrays.stream(LETTER_OPEN).max(Comparator.comparingInt(s -> s.replace("{name}", name).length())).orElseThrow();
            var rng = new Random(0) { @Override public int nextInt(int bound) { return 0; } };
            for (Kind kind : KINDS) {
                Fact f = new Fact(kind, max, kind.id.equals("retreat") ? longPlace : wide);
                if (voice == Voice.LEDGER) {
                    String two = fill(kind.ledger, f, name) + "\n" + fill(KINDS.getFirst().ledger, new Fact(KINDS.getFirst(), max, wide), name);
                    for (String close : closes) pages.add("Leaf 4 of 5\n\n" + two + "\n\n" + close);
                    if (kind.group.equals("house")) for (String end : ends) pages.add("Leaf 5 of 5\n\n" + fill(kind.ledger, f, name) + "\n\n" + end);
                    continue;
                }
                for (String line : kind.lines) {
                    String body = fill(line, f, name);
                    pages.add(voice == Voice.WITNESS ? "IV. " + longestTitle + "\n\n" + body + "\n\n" + longestClose
                        : voice == Voice.LETTER ? opener.replace("{name}", name) + "\n\n" + body + "\n\n" + longestClose
                        : "Leaf 4.\n\n" + body + "\n\n" + longestClose);
                    // Only the House's own facts close an account; other kinds never reach the fifth leaf.
                    if (kind.group.equals("house")) for (String end : ends) pages.add(frame(voice, 4, "house", body, end, opener, name, rng));
                }
            }
            for (String q : QUIET) for (String end : ends) pages.add(frame(voice, 4, "quiet", q, end, opener, name, rng));
            books.add(pages);
        }
        // New accounts, including every factual branch, use the same native book-width proof.
        for(Voice voice:Voice.values()){
            var pages=books.get(voice.ordinal());
            for(Kind kind:KINDS){var f=new Fact(kind,max,kind.id.equals("retreat")?longPlace:wide);
                pages.add("IV. The door\n\nThe writing reaches the fold. "+memory(f)+"\n\nThe next word is underneath your thumb.");}
            for(long seed=0;seed<24;seed++){var account=compose(name,List.of(),seed);if(account.voice==voice){pages.add(account.front);pages.addAll(account.leaves);break;}}
            // 0.4.159: every read leaf and HOME ending, at its widest.
            // 0.4.169: every coat in the wardrobe (0.4.172: and every outfit), each with the longest routine name and on its own.
            var coats=new ArrayList<String>(List.of(""));HouseReadWardrobe.chest().forEach(g->coats.add(g.id()));
            var reads=new ArrayList<Read>();for(int item=0;item<ROUTINE.length;item++)for(String coat:new String[]{"","wool","trench","barn","collared_coat"})for(String mirror:new String[]{"","turned_after"})reads.add(new Read(item,coat,mirror,"",false,false,"","",""));
            for(String coat:coats)for(String mirror:new String[]{"","turned_after","turned_before"})reads.add(new Read(-1,coat,mirror,"",false,true,"","",""));
            for(String shelter:new String[]{"man","woman","middle","lantern","looked_man","looked_woman","looked_both","danced_man","danced_woman","danced_middle"})for(boolean song:new boolean[]{false,true})for(boolean older:new boolean[]{false,true})reads.add(new Read(-1,"","",shelter,song,older,"","",""));
            for(String door:new String[]{"","in","lattice","window","road"})for(String out:new String[]{"","kitchen","gate","road"})reads.add(new Read(-1,"","","",false,false,door,out,""));
            // 0.4.196: every face and body the kitchen pencil draws, with and without the pressed hands.
            for(int mood=0;mood<=HouseReadKitchen.FACES.size();mood++)for(int body=0;body<=HouseReadKitchen.BODIES.size();body++)for(boolean hands:new boolean[]{false,true}){
                var t=new net.minecraft.nbt.CompoundTag();t.putInt("Mood",mood);t.putInt("Body",body);reads.add(new Read(-1,"","","",false,false,"","","",hands,HouseReadProse.drawn(t)));}
            for(var read:reads)for(int leaf=1;leaf<4;leaf++){String own=leaf==1?hands(read):leaf==2?eaves(read):door(read);if(!own.isEmpty())pages.add(new String[]{"II. The hands","III. What happened","IV. The door"}[leaf-1]+"\n\nThere is a thumbprint beside the next line. "+own+"\n\nYou turn the sheet without covering the print.");}
            for(String home:new String[]{"HAVEN","DANGER","RUNAWAY"})pages.add("V. Below\n\n"+ending(voice,home));
            // 0.4.199: the page quoting the reader's own journal line, with the longest place name and the longest line quoted.
            pages.add(quoted(PLACES.entrySet().stream().max(Comparator.comparingInt(e->e.getValue().length())).orElseThrow().getKey(),"WWWW ".repeat(19)+"W"));
        }
        return books;
    }
}

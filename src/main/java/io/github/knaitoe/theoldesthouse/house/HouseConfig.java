package io.github.knaitoe.theoldesthouse.house;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Server (per-world) settings for how the House changes after the player's
 * first visit. Mornings here are the House's perceived age: one per dawn
 * after somebody has entered the manor.
 */
@net.neoforged.fml.common.EventBusSubscriber(modid=io.github.knaitoe.theoldesthouse.TheOldestHouse.MOD_ID,bus=net.neoforged.fml.common.EventBusSubscriber.Bus.MOD)
public final class HouseConfig {
    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.IntValue ROOM_FIRST_AGE;
    public static final ModConfigSpec.IntValue ROOM_MIN_MORNINGS_AFTER_RUGS;
    public static final ModConfigSpec.IntValue ROOM_BASE_CHANCE;
    public static final ModConfigSpec.IntValue ROOM_CHANCE_STEP;
    public static final ModConfigSpec.IntValue SHIFTS_BEFORE_HALLWAY;
    public static final ModConfigSpec.IntValue HALLWAY_BASE_CHANCE;
    public static final ModConfigSpec.IntValue HALLWAY_CHANCE_STEP;
    public static final ModConfigSpec.IntValue SHIFT_BASE_CHANCE;
    public static final ModConfigSpec.IntValue SHIFT_CHANCE_STEP;
    public static final ModConfigSpec.IntValue SHIFT_BASE_CHANCE_AFTER_HALLWAY;
    public static final ModConfigSpec.IntValue SHIFT_CHANCE_STEP_AFTER_HALLWAY;
    public static final ModConfigSpec.BooleanValue HARRIGAN_PLAYER_TARGETS;
    public static final ModConfigSpec.IntValue STORY_EARLY_CHANCE, STORY_BASE_CHANCE, STORY_CHANCE_STEP;
    public static final ModConfigSpec.IntValue STORY_SPACING, STORY_DRY_GUARANTEE;
    public static final ModConfigSpec.IntValue HAZARD_EARLY_CHANCE, HAZARD_MIDDLE_CHANCE, HAZARD_DEEP_CHANCE, HAZARD_SPACING;
    /** 0.4.153: how many copies of each private scene the House may build for readers who find it taken. */
    public static final ModConfigSpec.IntValue SCENE_COPIES;
    /** The encounter preset this file has been reviewed against, so an old preset is upgraded once only. */
    public static final ModConfigSpec.IntValue PRESET_VERSION;
    /** Playtesting: a local, opt-in event log of the journey (PlaytestLog). Off by default. */
    public static final ModConfigSpec.BooleanValue PLAYTEST_LOG, PLAYTEST_LOG_HASH_IDS;
    /** TEMPORARY, for testing: build every vignette and hall when the world loads, not as explorers go deeper (VignettePreload). */
    public static final ModConfigSpec.BooleanValue PRELOAD_VIGNETTES;
    /** 0.4.159: whether the quiet rooms' habits become categories at all, and whether who a reader is drawn to is read. */
    public static final ModConfigSpec.BooleanValue READ_READERS, READ_DRAWN_TO, HOUSE_BODIES;
    /** 0.4.473: how long words stay up, as a percentage of the usual time (labyrinth.Dialogue). */
    public static final ModConfigSpec.IntValue READING_TIME;
    private static final int CURRENT_PRESET = 62;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        READING_TIME = builder
                .comment("How long spoken lines and other words stay on screen, as a percentage of their usual time.",
                        "A line stays up longer the longer it is. 100 is the usual time; 150 is half as long again; 50 is half.")
                .defineInRange("readingTimePercent", 100, 25, 400);
        ROOM_FIRST_AGE = builder
                .comment("The first House morning on which the room between rooms can be rolled for.")
                .defineInRange("roomFirstAge", 3, 1, 1000);
        ROOM_MIN_MORNINGS_AFTER_RUGS = builder
                .comment("Mornings after the rugs change before the room between rooms can appear.")
                .defineInRange("roomMinMorningsAfterRugs", 2, 0, 1000);
        ROOM_BASE_CHANCE = builder
                .comment("Percent chance the room is armed on its first eligible morning (it then opens once",
                        "nobody is looking at the study door).")
                .defineInRange("roomFirstChance", 50, 0, 100);
        ROOM_CHANCE_STEP = builder
                .comment("Percent added to that chance for every eligible morning it did not appear.")
                .defineInRange("roomChanceStep", 25, 0, 100);
        SHIFTS_BEFORE_HALLWAY = builder
                .comment("Subtle changes (paintings, candles, a door's hinge...) that must happen, once someone has",
                        "gone through the room between rooms, before the impossible hallway can open.")
                .defineInRange("shiftsBeforeHallway", 2, 0, 100);
        HALLWAY_BASE_CHANCE = builder
                .comment("Percent chance the hallway opens on its first eligible morning. It is rolled before any",
                        "subtle change, so it outweighs them.")
                .defineInRange("hallwayBaseChance", 50, 0, 100);
        HALLWAY_CHANCE_STEP = builder
                .comment("Percent added to the hallway's chance for every eligible morning it stays shut.")
                .defineInRange("hallwayChanceStep", 25, 0, 100);
        SHIFT_BASE_CHANCE = builder
                .comment("Percent chance of a subtle change on a morning when nothing larger happens, before the hallway.")
                .defineInRange("shiftBaseChance", 45, 0, 100);
        SHIFT_CHANCE_STEP = builder
                .comment("Percent added to that chance for every quiet morning in a row.")
                .defineInRange("shiftChanceStep", 20, 0, 100);
        SHIFT_BASE_CHANCE_AFTER_HALLWAY = builder
                .comment("The same chance once the hallway is open: the house keeps changing, less often.")
                .defineInRange("shiftBaseChanceAfterHallway", 25, 0, 100);
        SHIFT_CHANCE_STEP_AFTER_HALLWAY = builder
                .comment("Percent added per quiet morning in a row once the hallway is open.")
                .defineInRange("shiftChanceStepAfterHallway", 15, 0, 100);
        HARRIGAN_PLAYER_TARGETS = builder
                .comment("Allow Mr Harrigan's phone to accept another player's name.",
                        "Off by default: enabling it permits a phone owner to send Harrigan after another player.",
                        "A player name consumes that day's call, but does not add a friendly-mob strike.")
                .define("harriganPlayerTargets", false);
        builder.push("exploration");
        STORY_EARLY_CHANCE = builder.comment("Chance of offering a story on a new route at depths 6-9. Remembered routes never reroll.").defineInRange("storyEarlyChance", 28, 0, 100);
        STORY_BASE_CHANCE = builder.comment("Story chance on a new route at depth 10 or more.").defineInRange("storyBaseChance", 44, 0, 100);
        STORY_CHANCE_STEP = builder.comment("Added chance per eligible new route without a story; backtracking adds nothing.").defineInRange("storyChanceStep", 12, 0, 100);
        STORY_SPACING = builder.comment("Ordinary visits between stories. Deliberate scent and a living-pet rescue bypass this interval.").defineInRange("storySpacing", 2, 0, 8);
        STORY_DRY_GUARANTEE = builder.comment("Guarantee a story after this many eligible dry deals, once the spacing is satisfied.").defineInRange("storyDryGuarantee", 4, 1, 100);
        HAZARD_EARLY_CHANCE = builder.comment("Physical-hazard chance at depths 6-9, only when this arrival offers no story or anomaly.").defineInRange("hazardEarlyChance", 28, 0, 100);
        HAZARD_MIDDLE_CHANCE = builder.comment("Physical-hazard chance at depths 10-15.").defineInRange("hazardMiddleChance", 42, 0, 100);
        HAZARD_DEEP_CHANCE = builder.comment("Physical-hazard chance at depth 16 or more.").defineInRange("hazardDeepChance", 54, 0, 100);
        HAZARD_SPACING = builder.comment("Visits separating physical hazards.").defineInRange("hazardSpacing", 2, 0, 8);
        SCENE_COPIES = builder.comment("Copies of each private scene the House may build for readers who find it taken by someone else.",
                        "Each copy stays with its reader until they finish its story. 0 keeps one reader at a time.").defineInRange("sceneCopies", 8, 0, 64);
        PRESET_VERSION = builder.comment("Bookkeeping: the encounter preset version this file was last checked against. Leave it as it is.")
                .defineInRange("presetVersion", 0, 0, 10_000);
        builder.pop();
        builder.push("read");
        READ_READERS = builder.comment("Let the House read each reader's habits in the five quiet rooms into categories (age, hair routine,",
                        "presentation, who they are drawn to, and what home was), which later rooms, their account and their House of",
                        "Leaves are written with. Kept only in this world's save, never sent to other players. Off keeps every reader unread.")
                .define("readReaders", true);
        READ_DRAWN_TO = builder.comment("Read who a reader is drawn to in the shelter (the lake house partner follows it). Off leaves that one trait unread.")
                .define("readDrawnTo", true);
        HOUSE_BODIES = builder.comment("Give every reader the House's body while inside the House, chosen from the read (age, clothes and hair)",
                        "and coloured as they drew themselves at the kitchen table, seen by every player there. Their own skin returns",
                        "in the manor and outside. Off keeps every reader's own skin everywhere.")
                .define("houseBodies", true);
        builder.pop();
        builder.push("playtest");
        PLAYTEST_LOG = builder.comment("Write a local playtest log of the journey (arrivals, stories, retreats, deaths, refused doors)",
                        "to <world>/the_oldest_house/playtest-log.jsonl. Nothing is sent anywhere. Off by default.")
                .define("playtestLog", false);
        PLAYTEST_LOG_HASH_IDS = builder.comment("Replace player UUIDs in the playtest log with short one-way hashes, so a log can be shared.")
                .define("playtestLogHashIds", true);
        PRELOAD_VIGNETTES = builder.comment("TEMPORARY testing aid: build every vignette and hall as soon as the world loads (once the House",
                        "exists), instead of a few at a time as explorers go deeper. Progress shows in chat; when it is done, every vignette is",
                        "listed and clicking one puts a test door to it in front of you. Slower first load; turn off for ordinary play.")
                .define("preloadVignettes", true);
        builder.pop();
        SPEC = builder.build();
    }

    /**
     * Upgrade only the complete previous default preset, and only once: the file then records that it was
     * checked, so an operator who later chooses the old values on purpose keeps them. Deliberate server
     * tuning stays exact.
     */
    @net.neoforged.bus.api.SubscribeEvent
    public static void loaded(net.neoforged.fml.event.config.ModConfigEvent.Loading event) {
        if(event.getConfig().getSpec()!=SPEC||PRESET_VERSION.get()>=CURRENT_PRESET)return;
        var values=java.util.List.of(STORY_EARLY_CHANCE,STORY_BASE_CHANCE,STORY_CHANCE_STEP,STORY_SPACING,STORY_DRY_GUARANTEE,
                HAZARD_EARLY_CHANCE,HAZARD_MIDDLE_CHANCE,HAZARD_DEEP_CHANCE,HAZARD_SPACING);
        int[][] presets={{8,16,7,3,12,10,16,22,3},{22,38,12,2,6,24,36,48,2}};
        boolean old=false;
        for(var before:presets){boolean matches=true;for(int i=0;i<values.size();i++)if(values.get(i).get()!=before[i])matches=false;old|=matches;}
        if(old)for(var value:values)value.set(value.getDefault());
        PRESET_VERSION.set(CURRENT_PRESET);
        SPEC.save();
    }

    private HouseConfig() {
    }

    public static boolean houseBodies(){return !SPEC.isLoaded()||HOUSE_BODIES.get();}

    public static boolean readEnabled(boolean drawnTo){
        if(!SPEC.isLoaded())return true;return READ_READERS.get()&&(!drawnTo||READ_DRAWN_TO.get());
    }

    /** Native fixtures can query pacing before a server configuration is attached. */
    public static int setting(ModConfigSpec.IntValue value) {
        return SPEC.isLoaded() ? value.get() : value.getDefault();
    }
}

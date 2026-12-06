# Further Down, part 1: the hall, its doors and the kid — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Further Down is a seventh quiet room, after the shelter and before the porch. It is an apartment hall of seven doors that
teaches knocking. Part 1 makes it playable from end to end:

- its place in the chain, with the late rules;
- the private copy;
- the lines on black, including the added closing line;
- the locked way back, which answers a knock, and the idle nudge;
- the seven doors with their listening;
- the kid's door with the dad;
- doors 2 to 5 with their answers (the dog's tag blank);
- the silent door's answer, and its opening to a second knock.

**Architecture:** The room is built as the kitchen is: `Room.FURTHER_DOWN` routes to its own classes wherever the quiet rooms
dispatch by room.

- `HouseReadHall` holds the geometry, the build, the tick, the fitting use, the way in and the silent door.
- `HouseReadHallDoors` holds the answers of doors 1 to 5 and what each carries to a listener.
- Every apartment door is a registered `LabyrinthData.Door`. The House's existing knocking (`DoorSounds.knock`) and listening
  (`DoorSounds.listen`) reach them, and each method gains one hook that hands this room's doors to `HouseReadHall`.
- Every beat is timed off the room's own `Age`, in the visit record, so it pauses when the reader is away and resumes when they come
  back.

**Tech Stack:** NeoForge 1.21.1, Java 21, GameTest, Python generators in `tools/` (`--check`ed in CI).

**Spec:** `docs/superpowers/specs/2026-12-06-further-down-design.md` (Where it sits, The lines on black, The room, What the House
remembers, Sounds and pictures, How it would be built, part 1).

## Global Constraints

- **Version, wire and layout:**
  - this part is 0.4.782 (`gradle.properties` `mod_version`);
  - protocol `HouseNetwork` `registrar("219")`, since it adds parts and sounds;
  - `HouseReadSites.LAYOUT=782`.
- **Commits:** only with `git -c user.name=Knaitoe -c user.email=91229993+Knaitoe@users.noreply.github.com commit ...`. No
  Co-Authored-By, session or "Generated with" lines. Never mention Claude, Anthropic, AI, agents or models anywhere.
- **Style** in docs, comments and game text: American spelling; they/them for anyone unnamed; never say how the reader feels; plain
  words.
- **Builds:**
  - one gradle run at a time;
  - do not edit sources while a gametest run compiles;
  - prefix commands with `cd /home/user/the-oldest-house &&`;
  - `S=/tmp/claude-0/-home-user/22b1ef0a-4cc7-5154-910c-d303b14400a6/scratchpad`.
- **No voices.** Nothing in the hall is heard speaking, laughing or crying.
  - The dad's "Cut that out." is written, through `HouseReadSites.called`.
  - Every new sound is Foley.
- **No prompt to knock.** The locked doors' line is exactly "The door won't open. Somebody down the hall is expecting you."
- **The House's reading:**
  - Further Down never writes to `HouseRead.seen` (no `HouseRead.first`, no `HouseReadSites.act` from this room);
  - it never sets the record's `"Ready"` and never calls `LiteraryVignettes.ready`;
  - its only remembered choice is the visit's `"KnockedCrying"`, which part 2 sets.
- **Nobody is let out without knocking.** Nothing unlatches the silent door except two knocks.
- **Door order,** from the door the reader came in by: kid, music, dog, television, water, old woman, silent.

## Review Focus

1. **A reader who logs out or leaves mid-answer** (during the dad's beat, or with the water rising) comes back to the beat
   resumed, not doubled or lost. → `aReaderAwayMidAnswerFindsItWhereTheyLeftIt`, Task 4.
2. **Using a hall door by hand** (a right-click), before or after the silent door has opened: an apartment door never lets the
   reader out and never counts as a knock. → `theApartmentDoorsNeverOpenByHand`, Task 3.
3. **A second knock on the silent door before its answer has sounded** does not open it. Only a knock after the two slow knocks
   counts. → `theSilentDoorOpensOnlyToAKnockAfterItsAnswer`, Task 3.
4. **Knocks the rate limit swallows** (`KNOCK_GAP`) are not counted by the kid, and every knock after the dad goes unanswered.
   → `theKidAnswersOnlyKnocksThatSounded`, Task 4.
5. **A reader already past the porch when this version arrives** meets the hall once, late: no ending at its close, and their depth
   kept. A reader inside the porch at that moment still gets the ending there. → `aReaderPastThePorchMeetsTheHallLate` and
   `thePorchStillEndsForAReaderInsideIt`, Task 1.

---

### Task 1: The room in the chain, its copy and its lines on black

**Files:**

- Create:
  - `labyrinth/HouseReadHall.java`;
  - `gametest/FurtherDownTests.java` (`@GameTestHolder(TheOldestHouse.MOD_ID+"_house_read")`).
- Modify:
  - `labyrinth/HouseReadSites.java`: `Room`, `CHAIN`, `LAYOUT`, `enter`, `door`, `leave`, `registerDoors`, the tick dispatch;
  - `labyrinth/HouseReadStory.java`;
  - `labyrinth/LabyrinthPlace.java`;
  - `labyrinth/HouseReadRooms.java`, `HouseReadRemainingRooms.java`, `HouseReadMoments.java`, `HouseReadTexts.java`,
    `HouseReadExport.java`, `HouseReadLineProof.java`;
  - `client/HouseReadClient.java`;
  - `labyrinth/HouseReadProse.java` and the second-person walk, wherever `CHAIN` is indexed;
  - `HouseNetwork` (219), `gradle.properties` (0.4.782);
  - `gametest/HouseReadTests.java`, which makes its fixture helpers package-private (`fixture`, `player`, `source`, `seed`, `ready`,
    `transition`, `stand`, `visit`, `packets`, `said`, `close`) for `FurtherDownTests`;
  - `gametest/EntrancePlaytestTests.java`.

**Interfaces:** Produces:

- `HouseReadSites.Room.FURTHER_DOWN`, appended after `KITCHEN`:
  - `(LabyrinthPlace.READ_FURTHER_DOWN,524288)`, key `"further_down"`;
  - dimension `INTERIOR`.
- `LabyrinthPlace.READ_FURTHER_DOWN("knock_hall",Kind.INTERLUDE,263,new BoundingBox(-4,-3,-45,4,6,5),List.of())`.
- `HouseReadSites.CHAIN=List.of(KITCHEN,WAITING,BATHROOM,COATROOM,SHELTER,FURTHER_DOWN,PORCH)`.
- `HouseReadHall`:
  - `HALF=3`, `END=-40`;
  - `EXIT=new BlockPos(0,0,-40)`, the silent door;
  - `enum Flat {KID,MUSIC,DOG,TELEVISION,WATER,WOMAN}`, each with `BlockPos door`: KID `(-3,0,-1)`, MUSIC `(3,0,-7)`, DOG
    `(-3,0,-13)`, TELEVISION `(3,0,-19)`, WATER `(-3,0,-25)`, WOMAN `(3,0,-31)`;
  - `Flat.facing()`: EAST for the west wall, WEST for the east wall;
  - `Flat.foot()`: the hall-side cell in front of the door;
  - `bounds(BlockPos b): AABB`, which is `b` −4..+5 x, −3..+7 y, −45..+6 z;
  - `build(ServerLevel l,BlockPos b)`;
  - `tick(ServerPlayer p,BlockPos b,CompoundTag visit,int age)`;
  - `@Nullable Flat flat(LabyrinthData.Door door)`.
- `HouseReadStory`:
  - `LIVED`, `ERRAND`, `STILL_CRYING="Back down the hall, the old woman was still crying."`;
  - `closing(ServerPlayer,Room): String`.
- Door ids (`HouseReadSites.doorId`):
  - `entry` and `on` (the silent door), as every room has;
  - `apartment_<flat>` (`apartment_kid` ... `apartment_woman`), with destination `"house_read:apartment"`.

- [ ] **Step 1: Write the failing tests** in `FurtherDownTests`. Each builds the reader's copy with `ready(p,FURTHER_DOWN)`, as the
  kitchen test does.
  - `theHallComesAfterTheShelter`:
    - a reader with kitchen to shelter `Entered` gets `next()==FURTHER_DOWN`;
    - with the hall entered too, `next()==PORCH`.
  - `theHallIsBuiltWithSevenDoors`:
    - the six apartment doors and the silent door are closed `DoorBlock`s at their positions;
    - each is registered with its id and destination;
    - the entry door is at `COAT_ENTRY`;
    - the vestibule beyond the silent door is air;
    - `HouseReadAudit.check` passes.
  - `theHallsLinesOnBlack`:
    - the opening is `LIVED+PAGE+ERRAND`, both pages exactly the spec's words;
    - the closing is the spec's closing;
    - with the visit's `"KnockedCrying"` set, it is the closing plus `" "+STILL_CRYING`;
    - `cut` is `"minecraft:block.wooden_door.close"`;
    - `waiting` is "The door won't open. Somebody down the hall is expecting you.";
    - `ready` is false until the visit's `"Unlatched"`.
  - `aReaderPastThePorchMeetsTheHallLate`:
    - a reader with all six old rooms `Entered` enters the hall;
    - its visit is `Late`;
    - `holdReturns` did not run (their returns are unchanged);
    - its closing card has one page and no `WARNING`.
  - `thePorchStillEndsForAReaderInsideIt`: a reader active in the porch with the hall not entered gets a porch closing whose last
    page is `WARNING`.
- [ ] **Step 2: Run them and watch them fail.**
  - Run: `HEAP=3500m bash $S/ue_one.sh "FurtherDownTests#theHallComesAfterTheShelter,..."`.
  - Expected: a compile failure naming `FURTHER_DOWN`.
- [ ] **Step 3: Implement the room.**
  - **The room's rules:**
    - `enter`: `late=room==Room.KITCHEN||room==Room.FURTHER_DOWN`.
    - `leave`: `last=room==Room.PORCH||next(...)==null&&!Late`.
    - `door`: an `apartment_` door shows `HouseReadStory.waiting` (the room's locked line) with the locked sound until the room is
      ready, and "The door is locked." after. It never calls `leave`.
  - **The build:** `HouseReadHall.build` uses `HouseReadRemainingRooms.shell(l,b,HALF,END,...)` with the waiting room's door block
    and House materials the builder picks. It then:
    - places the seven doors in the walls, with `HouseReadRooms.door`;
    - carves a dark vestibule beyond the silent door, 3 wide, 3 deep and 3 high, walled.
  - **`registerDoors`** registers `entry`, `on` at `EXIT`, and the six `apartment_` doors.
  - **The story switches:**
    - `opening(FURTHER_DOWN)` is `LIVED+PAGE+ERRAND`;
    - `close` uses `closing(p,room)`.
  - **Routing:** route every exhaustive switch and room ternary the compiler or the tests name to `HouseReadHall`. Further Down has
    no written note:
    - `HouseReadRooms.note` points at an empty cell;
    - `HouseReadTexts.text` and `title` are `""`;
    - tests that walk every room's note skip it.
  - **The prose and the second-person walk** skip `FURTHER_DOWN` where they index `CHAIN`.
  - **The proof export** gains the hall as its seventh room.
  - **Versions:** `LAYOUT=782`, version 0.4.782, protocol 219.
  - **`HouseReadTests`:**
    - the opening test allows two pages for `FURTHER_DOWN` only, each page 40 to 200 ticks;
    - the chain, the "all done" and the entrance-door tests in it and `EntrancePlaytestTests` count seven rooms.
- [ ] **Step 4: Run the new tests and the whole `the_oldest_house_house_read` namespace.**
  - Run: `HEAP=3500m bash $S/ue_one.sh "<every FurtherDownTests, HouseReadTests, HouseReadReaderTests and EntrancePlaytestTests method>"`.
  - Expected: `All N required tests passed`.
- [ ] **Step 5: Commit** "Further Down: the hall in the chain, its doors and its lines on black (0.4.782)".

### Task 2: The hall's fittings and their pictures

**Files:**

- Create: `tools/house_read_hall_art.py`, with `PARTS`, `TURNED`, `WRITTEN`, `tiles(out)` and `models(model,cube,faced)`, as
  `tools/house_read_porch_art.py` has them.
- Modify:
  - `tools/draw_house_read.py`: import it, and add it beside `porch` at the tiles, models, parts and suffix lines;
  - `labyrinth/HouseReadPropBlock.java`: `Part`, `getCollisionShape`, `light()`;
  - the generated `labyrinth/HouseReadGeometry.java` and blockstate;
  - `labyrinth/HouseReadAudit.java`;
  - `labyrinth/HouseReadHall.java` (build);
  - `gametest/FurtherDownTests.java`.

**Interfaces:** Consumes Task 1. Produces these `Part`s, appended:

| Part | Placed at | `TURNED` | `LIFTED` | Class, collision, light |
|---|---|---|---|---|
| `UNDER_LIGHT` | a door's `foot()`, y 0 | the light out | 0 a whole warm strip; 1 and 2 broken by pairs of feet; 3 blocked end to end | FREE, empty, 7 unless turned |
| `UNDER_BLUE` | the television's foot | off | (none) | FREE, empty, 5 unless turned; an animated flicker |
| `UNDER_WATER` | the water door's foot | (none) | 0 a dry dark gap; 1 a seep; 2 spreading; 3 a wide puddle with the door's face bowed | FREE, empty, 0 |
| `PEEPHOLE` | a door's `foot()`, y 1, against the door | black | 0 dry; 1 wet streaks; 2 water pouring; 3 pouring, the face bowed | WALL, empty, 2 unless turned |
| `CARVING` | the kid's foot, y 0: "hit me", low and uneven | (none) | (none) | WALL, empty, 0 |
| `HALL_LAMP` | above each door's foot, y 3 | off | (none) | HANGING, 13 unless turned |
| `INVITATION` | one cell in from the music door's foot | (none) | (none) | FREE, empty, 0 |
| `COLLAR_TAG` | one cell in from the dog door's foot | (none) | (none) | FREE, empty, 0 |
| `RUBBER_BALL` | rolls out to the hall's center line | (none) | (none) | FREE, empty, 0 |

- [ ] **Step 1: Write the failing test.** `theHallsFittingsStartAsTheSpecSays`. In a fresh copy:
  - every door but the silent one has a lit `PEEPHOLE`; the silent door's is black;
  - every door has a lit `HALL_LAMP` above it;
  - music and dog have a whole `UNDER_LIGHT`, the television a lit `UNDER_BLUE`, and the water door an `UNDER_WATER` at 0;
  - the kid's door has its `CARVING`;
  - the kid, old woman and silent doors have no light under them;
  - no `INVITATION`, `COLLAR_TAG` or `RUBBER_BALL` is in the hall;
  - `HouseReadAudit.check` passes.
- [ ] **Step 2: Run it and watch it fail.**
  - Run: `HEAP=3500m bash $S/ue_one.sh "FurtherDownTests#theHallsFittingsStartAsTheSpecSays"`.
  - Expected: a compile failure on `Part.UNDER_LIGHT`.
- [ ] **Step 3: Draw and register the parts, then place them in `build`.**
  - Draw the tiles and models in `house_read_hall_art.py` (original pixel art, in the style of the porch's parts).
  - Run `python3 tools/draw_house_read.py`.
  - Classify each part in `HouseReadAudit` as the table says, and give `getCollisionShape` and `light()` their rows.
- [ ] **Step 4: Run the test and the generator's check.**
  - Run: `python3 tools/draw_house_read.py --check && HEAP=3500m bash $S/ue_one.sh "FurtherDownTests#theHallsFittingsStartAsTheSpecSays,FurtherDownTests#theHallIsBuiltWithSevenDoors"`.
  - Expected: the check exits 0, then `All 2 required tests passed`.
- [ ] **Step 5: Commit** "Further Down: the hall's lamps, peepholes and the light under its doors".

### Task 3: Knocking and listening in the hall, the way back and the silent door

**Files:**

- Create:
  - `tools/generate_further_down_audio.py` (manifest `art/further_down_audio782.json`, `--check`), writing
    `sounds/house_read/<name>.ogg` and its `sounds.json` entries;
  - `labyrinth/HouseReadHallDoors.java`.
- Modify:
  - `labyrinth/DoorSounds.java`: two hooks, three `Carry` constants, and `note` made package-private;
  - `tools/generate_door_sound_audio.py`;
  - `labyrinth/HouseReadRegistry.java`: the sounds and `sounds()`;
  - `labyrinth/HouseReadHall.java`;
  - `.github/workflows/build.yml`: `generate_further_down_audio.py --check` after `generate_house_read_moments_audio.py --check`.

**Interfaces:** Consumes Tasks 1 and 2. Produces:

- `DoorSounds.Carry`:
  - `BALL("door.through_ball",30,"Through the door: a ball, thumping against the other side.")`;
  - `DOG("door.through_dog",40,"Through the door: claws on a hard floor, and a tail thumping.")`;
  - `TELEVISION("door.through_television",40,"Through the door: a television, on a channel with nothing on it.")`.
- `HouseReadRegistry`: `SMALL_KNOCK`, `SCRATCH`, `WATER_RISE`, `TAP_OFF`, `DRIP`, `HEAVY_STEPS`, `HIT`, `BALL_ROLL`, `TV_OFF`. All
  are listed in `sounds()`.
- `HouseReadHall.knocked(ServerPlayer p,LabyrinthData.Door door)`: called from `DoorSounds.knock` after the rate limit and the
  knock's own sound and note, for every door whose id starts with `"house_read/"`. It then returns true. It acts only for a door in
  the knocker's own `further_down` copy.
- `HouseReadHall.through(ServerPlayer p,LabyrinthData.Door door): @Nullable DoorSounds.Carry`: called from `DoorSounds.listen` in
  place of `farPlace` for `"house_read/"` doors, at volume 1. Null carries nothing.
- `HouseReadHallDoors.knocked(ServerPlayer,BlockPos b,CompoundTag visit,int age,Flat)`.
- `HouseReadHallDoors.through(CompoundTag visit,Flat): @Nullable Carry`.
- `HouseReadHallDoors.tick(ServerPlayer,BlockPos b,CompoundTag visit,int age)`.
- Test notes in `DoorSounds.heard()`, all `"hall_"`-prefixed:
  - `hall_entry_reply`, `hall_idle_knock`, `hall_silent_reply`, `hall_unlatched`;
  - for Tasks 4 and 5: `hall_kid_knock`, `hall_dad`, `hall_hit`, `hall_ball`, `hall_music_stop`, `hall_feet`, `hall_invitation`,
    `hall_bark`, `hall_scratch`, `hall_whine`, `hall_tag`, `hall_tv_off`, `hall_water_rise`, `hall_tap_off`, `hall_drip`.

- [ ] **Step 1: Write the failing tests.**
  - `listeningAtTheHallsDoorsTellsWhatIsBehindThem`:
    - standing within `LISTEN` of each door, `DoorSounds.listen` notes, in turn:
      - `through_ball` at the kid's door;
      - `through_music` at the music door;
      - `through_dog` at the dog's;
      - `through_television` at the television's;
      - `through_water` at the water door;
    - it notes nothing at the old woman's door, the silent door or the entry;
    - each kind's first-time line is cued once.
  - `theWayBackAnswersAKnock`:
    - a knock on the entry door is followed, 24 ticks later, by `hall_entry_reply` at that door;
    - the reader is cued "From the other side, someone knocks back.";
    - a second knock within 60 ticks gets no second reply;
    - the door stays shut and the room stays locked.
  - `standingStillTheSilentDoorKnocksOnce`:
    - a reader still for 600 ticks hears one `hall_idle_knock` at `EXIT`;
    - none more while they stay still;
    - after they move and stand still another 600 ticks, one more;
    - none once the door is unlatched.
  - `theSilentDoorOpensOnlyToAKnockAfterItsAnswer`:
    - the first knock gets `hall_silent_reply` 24 ticks later, with the resident's cue "From behind the door, someone knocks back.
      Twice, slowly.";
    - a second knock made before that reply does not unlatch;
    - a knock after the reply notes `hall_unlatched` 20 ticks later;
    - the door block is then `OPEN`, and `ready` is true.
  - `steppingThroughTheSilentDoorLeaves`: with the door open, a reader standing past the door's plane, inside the vestibule, is
    shown the hall's closing card (a forward leave).
  - `theApartmentDoorsNeverOpenByHand`:
    - a right-click on each apartment door, before and after `Unlatched`, leaves the reader in the room;
    - it shows the locked line before and "The door is locked." after;
    - it notes no knock.
- [ ] **Step 2: Run them and watch them fail.**
  - Run: `HEAP=3500m bash $S/ue_one.sh "FurtherDownTests#listeningAtTheHallsDoorsTellsWhatIsBehindThem,..."`.
  - Expected: a compile failure on `Carry.BALL`.
- [ ] **Step 3: Implement the hooks, the sounds, the way back and the silent door.**
  - **The sounds:**
    - Generate the three carries in `generate_door_sound_audio.py`, and the nine room sounds in the new generator.
    - All are original Foley: no voices, and no music but the existing carry.
    - Every room sound is played to the reader alone (`HouseReadSites.sound`).
  - **The entry door's reply:** `KNOCK_FAR` at pitch .9, 24 ticks after a knock, at most one per 60 ticks.
  - **The idle knock:**
    - The reader is still while their feet stay within half a block of where they stood.
    - At 600 still ticks: `KNOCK_FAR` at `EXIT`, pitch .8, volume 3, and the cue "Far down the hall, someone knocks once."
    - Then nothing more until they move.
  - **The silent door:**
    - The first knock sets `"SilentAnsweredAt"=age+24`. At that age: `KNOCK_FAR` pitch .8 and the resident's cue.
    - A knock at or after that age sets `"UnlatchAt"=age+20`. At that age: `SoundEvents.WOODEN_DOOR_OPEN`, the door set open, and
      `"Unlatched"`.
    - The tick leaves (`HouseReadSites.leave(p,true)`) once the reader's z is past the door's plane by 0.3.
  - All of these times live in the visit and are compared with `Age`.
- [ ] **Step 4: Run the Task 3 tests, then every `FurtherDownTests` method and `DoorSounds`' own tests.**
  - Run: `python3 tools/generate_door_sound_audio.py --check && python3 tools/generate_further_down_audio.py --check && HEAP=3500m bash $S/ue_one.sh "<those methods>"`.
  - Expected: both checks exit 0, then `All N required tests passed`.
- [ ] **Step 5: Commit** "Further Down: the hall's doors take a knock, the way back answers, and the silent door opens to two".

### Task 4: The kid's door, and the dad

**Files:**

- Modify:
  - `labyrinth/HouseReadHallDoors.java`;
  - `labyrinth/HouseReadHall.java`, adding `HouseReadSites.use` routing for `RUBBER_BALL`;
  - `gametest/FurtherDownTests.java`.

**Interfaces:** Consumes Task 3. Produces:

- `HouseReadHallDoors.ROUND=20`, the ticks between knocks that still make one round, and after a round's last knock before it
  ends.
- `HouseReadHallDoors.answer(int[] gaps): int[]`, the kid's gaps in ticks for the reader's. It returns the reader's gaps (at most 7)
  unchanged, except that a shave and a haircut is answered with two knocks one quarter apart.
- `HouseReadHallDoors.haircut(int[] gaps): boolean`: five knocks whose middle two gaps are each at most three quarters of the
  shorter of the outer two.
- Visit keys:
  - `"KidKnocks"` (an int list of the ages of this round's knocks);
  - `"KidRounds"`;
  - `"DadAt"` (the age the dad's beat began);
  - `"KidDone"`.

- [ ] **Step 1: Write the failing tests.**
  - `theKidKnocksBackAsMuchAsTheReaderDid`:
    - three knocks 8 ticks apart get, after the round ends, three `hall_kid_knock` notes 8 ticks apart, low on the kid's door;
    - the ball's carry stops while the kid answers.
  - `aShaveAndAHaircutIsAnsweredWithTwo`:
    - `answer` on the gaps `{12,6,6,12}` is two knocks 12 apart;
    - `haircut` is false for `{9,9,9,9}` and for four knocks;
    - in the room, the knocks give two `hall_kid_knock`.
  - `onTheThirdRoundTheDadComes`. After the third round's answer, in order:
    - `hall_dad` (heavy steps);
    - the written line "Cut that out." on the action bar, quoted, grey italic;
    - `hall_hit`;
    - the peephole black;
    - the ball's carry silent for good;
    - `hall_ball`, with a `RUBBER_BALL` at the hall's center line opposite the door.
  - `theKidAnswersOnlyKnocksThatSounded`:
    - knocks 2 ticks apart (inside `KNOCK_GAP`) count once;
    - every knock after `KidDone` gets no `hall_kid_knock`.
  - `aReaderAwayMidAnswerFindsItWhereTheyLeftIt`:
    - a reader taken out of the room (`HouseReadSites.left`) between `hall_dad` and `hall_hit` comes back;
    - `hall_hit` then comes once, at the same number of room ticks after `hall_dad` as without the break;
    - no beat repeats.
- [ ] **Step 2: Run them and watch them fail.**
  - Run: `HEAP=3500m bash $S/ue_one.sh "FurtherDownTests#theKidKnocksBackAsMuchAsTheReaderDid,..."`.
  - Expected: the assertions fail; nothing knocks back.
- [ ] **Step 3: Implement the kid.**
  - **The kid's answer:** a round ends `ROUND` ticks after its last knock. The kid's knocks start 12 ticks later, spaced by
    `answer`, as `SMALL_KNOCK` at the door's foot.
  - **The dad's beat**, from the end of the third answer, in ticks:
    - +20: `HEAVY_STEPS` inside;
    - +60: `HouseReadSites.called(p,"Cut that out.")`;
    - +80: `HIT`, the peephole turned black, and `"KidDone"`;
    - +120: `BALL_ROLL` and a `RUBBER_BALL` placed one cell in from the foot;
    - +126: moved to the center line.
  - **The ball in the hall:** a right-click on it shows "A small rubber ball, scuffed." It stays.
  - **Before the dad**, `through` gives `BALL` while no round is open or being answered.
- [ ] **Step 4: Run every `FurtherDownTests` method.**
  - Run: `HEAP=3500m bash $S/ue_one.sh "<every FurtherDownTests method>"`.
  - Expected: `All N required tests passed`.
- [ ] **Step 5: Commit** "Further Down: the kid knocks back, until the dad comes".

### Task 5: Doors 2 to 5 answer

**Files:**

- Modify:
  - `labyrinth/HouseReadHallDoors.java`;
  - `labyrinth/HouseReadHall.java`, adding `use` for `INVITATION` and `COLLAR_TAG`;
  - `gametest/FurtherDownTests.java`.

**Interfaces:** Consumes Tasks 2 to 4. Produces the visit keys `"<Flat>KnockedAt"` (the age of the first knock on each of doors 2
to 5) and `"DogBarkAt"`. Each door answers its first knock only. Later knocks sound, and nothing answers.

- [ ] **Step 1: Write the failing tests.** Each knocks once and runs the room's tick.
  - `theMusicStopsAndFeetComeToTheDoor`:
    - `hall_music_stop` at the knock, and the carry gone;
    - `UNDER_LIGHT` `LIFTED` 1, 2 and 3 at +20, +40 and +60, each with `hall_feet`;
    - `hall_invitation` and an `INVITATION` at +80;
    - a right-click on it shows "The card says: You're not invited.".
  - `theDogBarksScratchesAndWhines`:
    - a reader coming within 5 blocks of the dog door hears `hall_bark` (the wolf's bark), again each 100 ticks while near and
      unknocked;
    - after a knock: `hall_scratch` at y 0, 1 and 2 of the door at +10, +35 and +60;
    - `hall_whine` at +90;
    - `UNDER_LIGHT` turned at +100;
    - `hall_tag` and a `COLLAR_TAG` at +130;
    - a right-click on the tag shows "A collar tag. The name has been scratched off.";
    - no more barking.
  - `theTelevisionClicksOff`: `hall_tv_off` and `UNDER_BLUE` turned at +10; the carry gone.
  - `theWaterRisesAndIsTurnedOff`:
    - `hall_water_rise` at +10;
    - `PEEPHOLE` `LIFTED` 2 and `UNDER_WATER` 1 at +30, `UNDER_WATER` 2 at +50, and both at 3 at +70;
    - `hall_tap_off` at +110;
    - `PEEPHOLE` 1 and `UNDER_WATER` 2 at +130, `UNDER_WATER` 1 at +170;
    - then `hall_drip` every 40 ticks while the reader is within 8 blocks;
    - the water carry gone from +110.
  - `aKnockedDoorsPeepholeGoesBlack`: the peephole of each of doors 2 to 5 is black from its knock on.
  - `eachDoorAnswersOnce`: a second knock on each of doors 2 to 5 adds none of its notes.
- [ ] **Step 2: Run them and watch them fail.**
  - Run: `HEAP=3500m bash $S/ue_one.sh "FurtherDownTests#theMusicStopsAndFeetComeToTheDoor,..."`.
  - Expected: the assertions fail; the doors don't answer.
- [ ] **Step 3: Implement the four answers** on the timings the tests pin, with these sounds:
  - the existing `house_read.step` for the feet;
  - `SoundEvents.BOOK_PAGE_TURN` for the card sliding out;
  - `SoundEvents.WOLF_AMBIENT` and `WOLF_WHINE`;
  - `SoundEvents.CHAIN_STEP` for the tag;
  - the new sounds for the rest.
  - **A stopped carry** is cut at once with a `ClientboundStopSoundPacket` for that carry's sound.
- [ ] **Step 4: Run every `FurtherDownTests` method.**
  - Run: `HEAP=3500m bash $S/ue_one.sh "<every FurtherDownTests method>"`.
  - Expected: `All N required tests passed`.
- [ ] **Step 5: Commit** "Further Down: the music, the dog, the television and the tap answer a knock".

### Task 6: Docs, the build's counts and the whole gate

**Files:**

- Create: `docs/FURTHER_DOWN_0_4_782.md`, which:
  - says what part 1 does;
  - names its calls (below);
  - gives the content note: a child is hit, out of sight.
- Modify:
  - `README.md`, line 5: the version entry, with the content note;
  - `docs/DESIGN_DOCUMENT.md` (lines 7–13) and `docs/VIGNETTE_RELEASE_CHECKLIST.md` (lines 21–27);
  - `.github/workflows/build.yml` (the house-read-rooms job):
    - add `FurtherDownTests.java` to the counted files;
    - proof exports `==7`;
    - name the new step's checks.
  - `client/SceneVisualProof`: the expected room count is 7.

- [ ] **Step 1: Update the docs and CI as listed.**
  - The feature doc's calls are:
    - the silent door opening in part 1 (so part 1 can be played through);
    - no written note in the hall;
    - the ball one cell in;
    - the idle time of 600 ticks;
    - the kid's rounds of 20 ticks.
- [ ] **Step 2: Run the gates.**
  - Run: `bash $S/quick_main.sh`.
    - Expected: `quick gate: N passed, 0 failed`.
  - Run every generator check the job names.
    - Expected: each exits 0.
  - Run: `HEAP=3500m bash $S/ue_one.sh "<the house_read namespace's methods>"`.
    - Expected: `All N required tests passed`.
  - Run the architecture case at `HEAP=6g`.
    - Expected: it passes.
- [ ] **Step 3: Commit** "Further Down: the docs and the build's counts for part 1", then push to `claude/awesome-euler-cbl1r2`.

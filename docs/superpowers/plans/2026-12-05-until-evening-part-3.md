# Until Evening, part 3: days and sleep, the board, the loudspeaker — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Days pass at Lowry Transfer. A reader lies down across their camp's chairs and the day ends once every reader in the copy
has. If they don't, the lights' hum drops after six minutes, the camp beds down round them, and the day ends on its own two minutes
later. In the dark the board turns to the next of its days (1, 2, 4, 7, 10, 14, 17, 19), the people go where that day puts them, and
the reader's own camp grows thinner by stages. Each reader wakes on their own chair. Once a day the loudspeaker chimes and gives the
storm's length, wrong each time and by more each time.

**Architecture:** `LowryBlock`'s chair row becomes a bed to the game, as Pell's camp bed and Not Yet's cots are. A sleeper lies
along the row, and the game never counts them toward skipping the night. `UntilEvening.Run` gains:

- a day clock that runs only while someone is in the copy (`dayT`, saved);
- when each reader lay down this day;
- the night: the dark between days;
- the day the loudspeaker last spoke.

`LowryPeople.State` gains `evening`: the people doze in their spots. The Ashby six gain a look by stage, carried in the actor's
`MARKS` and drawn from 12 new sheets. `LowryRidePayload` gains the day, the evening and when the loudspeaker spoke, so the client
drops the hum, plays the chime and the voice, and captions the announcement as a bodiless voice (`SpeechCaptions.Voice`).

**Tech Stack:** NeoForge 21.1.251, Minecraft 1.21.1, Java 21; `tools/paint_character_skins.py`,
`tools/character_art_catalog.py`, `tools/generate_lowry_audio.py`; NeoForge game tests.

**Spec:** `docs/UNTIL_EVENING_PROPOSAL.md`, sections "Days and sleep", "Builder's calls" ("Logging out in company") and "How it
would be built" part 3. Parts 1 and 2: `docs/UNTIL_EVENING_0_4_770.md`, `docs/UNTIL_EVENING_0_4_771.md`.

`J/` = `src/main/java/io/github/knaitoe/theoldesthouse/`, `A/` = `src/main/resources/assets/the_oldest_house/`.

## Global Constraints

- Version 0.4.772 (`gradle.properties`). No layout change.
- Protocol 208 → 209 (`HouseNetwork` registrar), because the payload grows and two sounds are added.
- Still not dealt, and no Witness source until part 8.
- Board days, by index: `{1,2,4,7,10,14,17,19}` (`UntilEvening.BOARD`). Index 7 (day 19) is part 7's: in this part it has no
  evening and no end, and lying down on it is not offered.
- A waking day is 7200 ticks of occupied time (`DAY_LENGTH`). The evening is 2400 ticks more (`EVENING`).
- The loudspeaker speaks once a day, on indexes 0 to 4: by evening; by tomorrow evening; a few days; a few days more; ten or twelve
  days. It says nothing on 14 and 17. The last announcement is part 7's.
- Player-facing text: American spelling, plain words, never says how the reader feels, they/them for anyone unnamed.
- Commits as Knaitoe with no trailers. Never mention Claude, Anthropic, AI, agents or models. Branch `claude/awesome-euler-cbl1r2`.

## Review Focus

1. **A party of two to six:**
   - one reader lying down does not end the day;
   - one who gets up is not counted;
   - a reader who logs out does not hold the day up;
   - every reader wakes on a different chair.
   (Tasks 2, 6)
2. **The night never fires twice, and never fires on day 19:**
   - the board moves one day at a time;
   - a reader still lying from the night before doesn't count until they lie down again.
   (Task 2)
3. **The clock stops while the copy is empty.** A stay let go from memory and brought back keeps how far into the day it was.
   (Task 2)
4. **Nobody is seen to move except at night,** when every reader in the copy is in the dark. Thinner looks change only then, or
   unwatched. (Tasks 2, 5)
5. **The loudspeaker:**
   - each reader in the building hears it once, and it is kept in their journal under that day;
   - a reader out in the cut or aboard a coach does not get it.
   (Task 4)

---

## Fixed values

**The readers' own chairs.** By order on the copy's roll (`OWN`), as head cells (x, z) on the Ashby wall's rows (facing EAST); the
body lies toward +z:

```
OWN = {(-14,-171),(-14,-169),(-14,-167),(-14,-165),(-12,-171),(-12,-164)}
```

On day 2 and after, the Ashby six move off those rows. `LowryPeople.DAY2` changes to WALT `{-12,-168,0}` and BENNY `{-12,-168,1}`;
the other four keep their seats.

**Lying along a row.** `getBedDirection` for CHAIR_ROW:

- if the cell clockwise of FACING holds a CHAIR_ROW of the same facing, return `FACING.getCounterClockWise()` (the body lies
  clockwise);
- otherwise return `FACING.getClockWise()`.

It reads blocks only, so client and server agree. The body cell is `head.relative(dir.getOpposite())`.

**Times:**

| Constant | Ticks | What it is |
|---|---|---|
| `SETTLE` | 40 | how long a reader lies before they count |
| `NIGHT` | 80 | the dark between days |
| `SPEAK_AT` | `{900,600,1200,400,1500}` | when, into each day, the loudspeaker speaks (indexes 0 to 4) |
| `CHIME` | 40 | the chime |
| `SPEAKING` | 200 | how long the caption stays up |

**Thinner (`LowryPeople.thin(day)`):** stage 0 for indexes 0 to 2; stage 1 for indexes 3 and 4; stage 2 for indexes 5 to 7. Only the
Ashby six get it. `MARKS & 3` holds the stage.

**Lines (`LowryTexts`):**

- `SPEAKER`:
  - "Attention, please. All departures are held for the weather. We expect the road to open by this evening. Please stay inside the terminal."
  - "Attention, please. The road is expected to open by tomorrow evening. Please stay inside the terminal."
  - "Attention, please. The road will be closed a few days. Please stay inside the terminal."
  - "Attention, please. It will be a few days more. Please stay inside the terminal."
  - "Attention, please. The road is now expected to be closed ten or twelve days. Please stay inside the terminal."
- `SPEAKER_WHO`: "The loudspeaker".
- `NOT_YOURS`: "Those chairs are " + camp name + "'s." The camp names are "Corliss", "Sumner Falls" and "Gannett".
- `TAKEN`: "Somebody is there."

---

### Task 1: Lying down across the chairs

**Files:**
- Modify:
  - `J/labyrinth/LowryBlock.java`: `isBed`, `setBedOccupied` (no-op) and `getBedDirection` for CHAIR_ROW;
    `static BlockPos body(LevelReader,BlockPos head,BlockState)`.
  - `J/labyrinth/UntilEvening.java`: `use` routes CHAIR_ROW to `lieDown`;
    `public static boolean lieDown(ServerPlayer,BlockPos base,BlockPos at)`;
    `public static boolean onChairs(Player)`;
    a `CanContinueSleepingEvent` keep;
    `Run.laid` (`Map<UUID,Long>`).
  - `J/mixin/NotYetSleepMixin.java`: also false when `UntilEvening.onChairs`.
  - `J/labyrinth/LowryPeople.java`: `static Camp chairsOf(int x,int z)`, mapping the four camps' rows by `rowFacing`.
  - `J/labyrinth/LowryTexts.java`: `NOT_YOURS(Camp)`, `TAKEN`.
- Test: `J/gametest/UntilEveningDaysTests.java` (new, namespace `the_oldest_house_until_evening`, one `@AfterBatch` per batch calling
  `UntilEveningTests.close()`).

**Interfaces:**
- Produces: `UntilEvening.lieDown`, `UntilEvening.onChairs`, `LowryBlock.body`, `Run.laid`, `LowryPeople.chairsOf`. Tasks 2 and 6
  use them.
- Consumes: `UntilEveningPeopleTests.inside` and `insideAll` (make them package-visible if needed).

`lieDown` refuses (returns false; the action bar says why where a line is given) when:

- the stay has not begun (`!r.bayDown`), it is night, or it is day 19;
- the reader is already asleep or riding;
- from day 2, the row belongs to another camp (NOT_YOURS);
- an entity other than the reader stands in the head or body cell (TAKEN).

Otherwise the reader is put to sleep at `at`, set down onto the seat (y + .4375), `laid` takes the time, and the House's fade comes
in (30 in, 12000 held, 30 out).

- [ ] **Step 1: Failing tests:**
  - `aReaderLiesAcrossTheChairs`: a stepped-down reader with the doors down uses a free west-row chair. They are asleep at that cell.
    `getBedOrientation()` lies along the row. After 120 ticks they are still asleep and `!isSleepingLongEnough()`.
  - `notAnotherCampsChairs`: on day index 1, a hand on an east-wall chair leaves the reader awake. On day index 0, the same chair
    lies them down.
  - `notWhereSomebodySits`: on day index 1, a hand on Ro's chair cell (-12,-169) leaves the reader awake.
- [ ] **Step 2:** Run `ue_one.sh UntilEveningDaysTests#…`. Expected: FAIL, because the chairs are not beds.
- [ ] **Step 3:** Implement as above. `onChairs(p)`: `p.getSleepingPos()` holds a CHAIR_ROW.
- [ ] **Step 4:** Run `ue_one.sh` on the three tests. Expected: PASS.
- [ ] **Step 5:** Commit "Until Evening 3: lying down across the chairs (0.4.772)".

### Task 2: The day ends when everyone is asleep

**Files:**
- Modify `J/labyrinth/UntilEvening.java`:
  - Run gains `long nightAt=-1`.
  - The day clock: `dayStart` is set when the bay doors come down (in `bay` and `settle`). While the copy is empty, `dayStart` and
    `roomAt` move on a tick with the clock.
  - Save and restore `DayT` (`now-dayStart`) in place of `DayStart`. Restore sets `dayStart=now-DayT`.
  - `public static int dayTime(BlockPos)`.
  - `night(…)` and `dawn(…)`.
  - `static BlockPos own(Run,UUID)`: OWN by roll order, modulo 6.
  - `public static BlockPos ownChair(BlockPos base,UUID)`.
- Modify `J/labyrinth/LowryPeople.java`: DAY2 for WALT and BENNY.

**Interfaces:**
- Produces: `UntilEvening.dayTime`, `UntilEvening.ownChair`, `UntilEvening.night(BlockPos)` (true while dark), and
  `UntilEvening.NIGHT/SETTLE/OWN`. Tasks 3 and 6 consume them.

The tick:

- **Asleep.** A reader counts as asleep when they are in `laid` and sleeping, and `now-laid ≥ SETTLE`.
- **Got up.** A reader in `laid` who is no longer asleep is removed and gets fade-out `(1,0,30)`.
- **Night falls** (`nightAt=now`) when every living, non-spectator reader in the copy counts as asleep, there is at least one, it is
  not day 19 and it is not already night. Readers in the copy who are not lying get fade `(30,NIGHT+40,30)`.
- **Dawn**, at `now ≥ nightAt+NIGHT`:
  1. If leaving index 1, `walked=true` and the walker is let go.
  2. `toDay(day+1)`, then `LowryPeople.settle` (everyone at once).
  3. `laid` is cleared.
  4. Each reader in the copy is woken on their own chair: stop sleeping, teleport to OWN, sleep there (as in `lieDown`'s seating,
     but not entered in `laid`), fade-out `(1,0,30)`.
  5. `nightAt=-1`, save, send.

Day 19 never gets a night.

- [ ] **Step 1: Failing tests:**
  - `theDayEndsWhenEveryoneLiesDown` (two readers):
    - reader A lies down; after 100 ticks the day is still index 0;
    - reader B lies down; within `SETTLE+NIGHT+40` the day is index 1;
    - the board shows stage 1;
    - each reader is asleep at their own OWN head, and the two heads differ.
  - `getUpAndItDoesNotCount`: A lies down and gets up (`stopSleepInBed`), B lies down. After 200 ticks it is still index 0.
  - `aWokenReaderMustLieDownAgain`: after the first night, with both still lying from it, 200 ticks pass and the day is still
    index 1.
  - `theClockStopsWhileNobodyIsThere`: `dayTime` is read, the only reader leaves (removed as in `aStayIsKeptWhenEveryoneLeaves`),
    and 100 ticks later `dayTime` has not grown by more than 2.
  - `dayNineteenHasNoNight`: at `toDay(7)`, `lieDown` returns false.
- [ ] **Step 2:** Run them. Expected: FAIL.
- [ ] **Step 3:** Implement.
- [ ] **Step 4:** Run the Task 1 and 2 tests and `UntilEveningPeopleTests#dayTwoTheCampsForm,aStayIsKeptWhenEveryoneLeaves`.
  Expected: PASS.
- [ ] **Step 5:** Commit "Until Evening 3: the day ends when everyone is asleep (0.4.772)".

### Task 3: The evening, and a day that ends on its own

**Files:**
- Modify:
  - `J/labyrinth/UntilEvening.java`: `DAY_LENGTH=7200`, `EVENING=2400`, `public static boolean evening(BlockPos)`, the forced
    night at `DAY_LENGTH+EVENING`, `state(r)` passing evening, `send` when the evening begins.
  - `J/labyrinth/LowryPeople.java`: `State` gains `boolean evening` as its last component (update every constructor call); `spot`
    gives `DOZE` to everyone seated in the waiting room when `evening`.
  - `J/network/LowryRidePayload.java`: gains `int day,boolean evening,long spokeAt`, with `spokeAt` -1 until Task 4.
  - `J/network/HouseNetwork.java`: protocol "209".
  - `J/client/LowryRideClient.java`: the hum in the evening, volume .14 and pitch .82.

**Interfaces:**
- Produces: `UntilEvening.evening(BlockPos)` and the payload's new fields. Task 4 uses `spokeAt`.

- [ ] **Step 1: Failing tests:**
  - `theHumDropsAndTheCampBedsDown`: `skip(DAY_LENGTH)`. Within 40 ticks `evening(b)` is true and every seated person in the
    waiting room (Ashby and the other camps) has gesture `DOZE`.
  - `theDayEndsOnItsOwn`: with a reader awake and standing, `skip(DAY_LENGTH+EVENING)`. Within `NIGHT+40` the day is index 1, the
    reader is asleep at their OWN head, and `evening(b)` is false.
- [ ] **Step 2:** Run them. Expected: FAIL.
- [ ] **Step 3:** Implement. The evening is `!night && day<7 && dayT ≥ DAY_LENGTH`. The forced night uses the same `night(…)` as
  Task 2.
- [ ] **Step 4:** Run the Task 1 to 3 tests. Expected: PASS.
- [ ] **Step 5:** Commit "Until Evening 3: the evening, and a day that ends on its own (0.4.772)".

### Task 4: The loudspeaker

**Files:**
- Modify:
  - `tools/generate_lowry_audio.py`: rows `'chime': ('Loudspeaker chimes', 48)` and `'speaker': ('A voice on the loudspeaker', 48)`.
    The chime is two struck tones, high then low, on a horn's band. The voice is about 7 s of syllable bursts: a buzzy source
    through two moving formants, band-passed 300–3400 Hz and clipped softly, a speaker in a ceiling. Run it; `--check`.
  - `J/labyrinth/LowryRegistry.java`: `CHIME` and `SPEAKER` sounds.
  - `J/labyrinth/LowryTexts.java`: `SPEAKER[]`, `SPEAKER_WHO`, `static @Nullable String speaker(int day)` (null past index 4).
  - `J/labyrinth/LowrySite.java`: `static boolean building(Vec3 local)`: the waiting room, the break room, the office, the ticket
    office or a washroom.
  - `J/labyrinth/UntilEvening.java`: Run `int spoke=-1; long spokeAt=-1`, saved as `Spoke`. At `dayT ≥ SPEAK_AT[day]`, with no
    night, `spoke<day` and a line for the day:
    - set `spoke` and `spokeAt`;
    - for each reader in the copy inside `building`, journal it with
      `TalkHistory.heard(p,"said/"+where+"/"+TalkHistory.day(p),SPEAKER_WHO,SPEAKER_WHO,where,line)`;
    - save and send.
    `TalkHistory.heard`'s six-argument form becomes package-visible if it isn't.
  - `J/client/LowryRideClient.java`: on a new `spokeAt`, play CHIME, then SPEAKER `CHIME` ticks later, both at the listener and only
    inside `building`. Register a `SpeechCaptions.voices` source that gives `Voice(eye+(0,2,0),SPEAKER_WHO,line)` from
    `spokeAt+CHIME` for `SPEAKING` ticks while inside `building`.
  - `A/sounds.json` and `A/lang/en_us.json`: the generator writes them.

**Interfaces:**
- Produces: `LowryTexts.speaker(int)` and `UntilEvening.SPEAK_AT`. Task 7's docs list them.

- [ ] **Step 1: Failing tests:**
  - `theLoudspeakerSpeaksOncePerDay` (two readers in the waiting room): `skip(SPEAK_AT[0])`. Within 40 ticks both journals hold
    `speaker(0)` under "Lowry Transfer, day 1", exactly once each. After another 400 ticks there is still one each.
  - `notInTheCut`: one reader in the waiting room, one out in the cut past the leaves. At `SPEAK_AT[0]` only the first has it.
  - `silentOnFourteen`: `toDay(5)`, then `skip(SPEAK_AT[4]+100)`. No loudspeaker line is kept under "Lowry Transfer, day 14".
- [ ] **Step 2:** Run them. Expected: FAIL.
- [ ] **Step 3:** Implement.
- [ ] **Step 4:** Run the tests and `python3 tools/generate_lowry_audio.py --check`. Expected: PASS.
- [ ] **Step 5:** Commit "Until Evening 3: the loudspeaker (0.4.772)".

### Task 5: The camp grows thinner

**Files:**
- Modify:
  - `tools/paint_character_skins.py`: 12 rows, `literary_lowry_{walt,odile,benny,ro,tran,daniel}_{thinner,thin}`. Each copies its
    person's Look with `jaw='hollow'`. The skin is a little paler and grayer: thinner by mixing the skin 10% toward `#a8a4a0`, thin by
    20%. Build `'slight'` for thinner and `'thin'` for thin. Daniel keeps `face_style='child'`.
  - `tools/character_art_catalog.py` and `A/character_art.json`, as part 2 did.
  - `A/cast_builds.json` and the 12 PNGs, from the painter.
  - `J/labyrinth/LowryPeople.java`:
    - `static int thin(int day)`;
    - `public static @Nullable String dressed(int phase,int marks)` gives `skin(phase)+"_thinner"` or `+"_thin"` for the Ashby six,
      by `marks&3`;
    - `create`, `place` and `settle` set `marks(thin(s.day()))` for the Ashby six;
    - `ensure` corrects the marks of someone on their spot only while they are unwatched.
  - `J/client/LiteraryRenderers.java`: `LowryPeople.dressed` joins the `getTextureLocation` chain.

**Interfaces:**
- Produces: `LowryPeople.thin` and `LowryPeople.dressed`.

- [ ] **Step 1: Failing test** `theirCampGrowsThinner`:
  - at `toDay(3)`, within 60 ticks, each Ashby person loaded has `marks()&3 == 1` and `dressed(...)` ends in "_thinner";
  - at `toDay(5)`, the marks are 2;
  - Rudd's marks are 0;
  - each of the 12 textures exists in the resource manager.
- [ ] **Step 2:** Run it. Expected: FAIL.
- [ ] **Step 3:** Paint, catalog and wire.
- [ ] **Step 4:** Run `paint_character_skins.py --check`, `verify_character_art.py`, `verify_textures.py` and the test. Expected:
  PASS.
- [ ] **Step 5:** Commit "Until Evening 3: the reader's camp grows thinner (0.4.772)".

### Task 6: A reader who comes back wakes on their own chair

**Files:**
- Modify `J/labyrinth/UntilEvening.java`:
  - `placeCommitted`: once the bay doors are down, a reader who was aboard a coach or on the bay, or whose saved `LowryDay` differs
    from the stay's day, is woken on their own chair (as at dawn).
  - Each reader's own `LowryDay` is written at arrival and at dawn.

- [ ] **Step 1: Failing test** `aReaderWhoComesBackWakesOnTheirOwnChair` (two readers):
  1. Reader A leaves (removed, as in `aStayIsKeptWhenEveryoneLeaves`).
  2. B lies down, and the day moves to index 1.
  3. A is added back and arrives.
  4. A is asleep at their own OWN head on day index 1.

  Also: a reader who comes back on the same day stays where they stood.
- [ ] **Step 2:** Run it. Expected: FAIL; A is left where they logged out.
- [ ] **Step 3:** Implement.
- [ ] **Step 4:** Run the test and `UntilEveningPeopleTests#aStayIsKeptWhenEveryoneLeaves`. Expected: PASS.
- [ ] **Step 5:** Commit "Until Evening 3: a reader who comes back wakes on their own chair (0.4.772)".

### Task 7: The sweeps, the docs and the version

**Files:**
- Modify:
  - `gradle.properties` (0.4.772);
  - `README.md`: a 0.4.772 entry; 0.4.771 becomes "Previous" and 0.4.770 "Earlier";
  - `docs/UNTIL_EVENING_PROPOSAL.md`: part 3 marked built;
  - `docs/MULTIPLAYER_AUDIT.md`: a 0.4.772 entry.
- Create: `docs/UNTIL_EVENING_0_4_772.md`, in plain words: the days, sleep, the evening, the night, the board, the loudspeaker,
  thinner looks, own chairs, protocol 209, and how it is proved.

- [ ] **Step 1:** Run `t9_gate.sh` (quick gate, the Until Evening namespace and the two architecture checks). Then run
  `CastConductTests#untilEvening` and `TogetherConductTests#untilEvening`. Expected: all pass.
- [ ] **Step 2:** Commit "Until Evening, part 3: days and sleep, the board, the loudspeaker (0.4.772)", and push.

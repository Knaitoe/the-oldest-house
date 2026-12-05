# Until Evening, part 2: the people, day 1 and day 2, the camps form — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Lowry Transfer has its people. The reader's busmates ride in with them and the driver is at the wheel; a clerk keeps the
kiosk; the terminal holds four busloads seated where they like on day 1, and on day 2 they sit by their bus's wall, one man walks out
down the cut, Rudd offers a candy bar, and Ada warns the reader. Every named person talks, by day, and the room talks among itself.

**Architecture:** Every person is a `LiteraryActor` (role STRANGER, phases 317..341) placed by a new `LowryPeople`, built the way
`TheListPeople` is: a table of spots by state (`spot(state,who)`), `find` with duplicates discarded, and `ensure` that creates, moves
and removes people only where nobody is watching (`LiteraryVignettes.watched`), except at a change of coach in the white and on a
reader's arrival, where the coach's passengers are set at once. `UntilEvening.Run` gains the stay's day (index into the board's
days), saved with the ride. Once the bay doors are down the copy is kept for its party until the story ends; an empty copy is only
released from memory. Lines live in `LowryTexts`; overheard talk by day follows `FallowBuried.people`.

**Tech Stack:** NeoForge 21.1.251, Minecraft 1.21.1, Java 21; `tools/paint_character_skins.py` (shared cast painter),
`tools/character_art_catalog.py`; NeoForge game tests.

**Spec:** `docs/UNTIL_EVENING_PROPOSAL.md` ("The people", "Days and sleep" rows 1 and 2, "Builder's calls", "Decisions"; "How it
would be built", part 2). Part 1: `docs/UNTIL_EVENING_0_4_770.md`. Research notes (not in the repo) informed the pointers below.

`J/` = `src/main/java/io/github/knaitoe/theoldesthouse/`, `A/` = `src/main/resources/assets/the_oldest_house/`.

## Global Constraints

- Version 0.4.771 (`gradle.properties` `mod_version`); no layout change (no blocks change); protocol unchanged unless a payload or
  registry entry is added (none planned).
- Still not dealt (`UntilEvening.dealable` false) and no Witness source until part 8.
- Names: the four camps are named for the city each bus left from: **Ashby** (the readers' coach, B), **Corliss** (Rudd's),
  **Sumner Falls** (the Pruetts'), **Gannett** (Ada's). Invented; nothing from the story.
- Player-facing text: American spelling; plain words; never says how the reader feels; they/them for anyone unnamed.
- No mention of Claude, Anthropic, AI, agents or models anywhere. Commits as Knaitoe, no trailers. Branch
  `claude/awesome-euler-cbl1r2`.
- Readers who came through the door together are the same camp (Ashby); readers do not choose a camp.
- Daniel is a small child (scale .68). Lyle is fifteen (scale .92). Nothing in part 2 harms anyone.

## Review Focus

1. **People never seen to pop in or move** except at a coach change in the white and on arrival: every other create, move and
   removal waits until neither the old nor the new spot is watched. (Task 2, cast sweep in Task 7)
2. **No person doubled** after a restart, a reused copy, or two `ensure` passes: `find` discards duplicates. (Task 2)
3. **Passengers never trapped in coach B** behind the bay doors: the doors wait until the busmates have gone in, and any left are
   moved in unseen afterwards. (Task 3)
4. **A copy whose stay has begun is never handed to another party**, and a returning reader finds the same day and the same people.
   (Task 4)
5. **A party of six**: each reader's talk counts and Rudd's offer are their own; overheard lines are said once for the room, not
   once per reader. (Tasks 5, 7)

---

## The people (phases FIRST+who, FIRST=317)

| who | name | camp | notes |
|---|---|---|---|
| 0 WALT | Walt Mercer | Ashby | retired millwright, sick; writes a letter (holds paper) |
| 1 ODILE | Odile | Ashby | student nurse |
| 2 BENNY | Benny Aldana | Ashby | draws a ridge (holds paper) |
| 3 RO | Ro | Ashby | cards for peanut shells |
| 4 TRAN | Mrs. Tran | Ashby | mother |
| 5 DANIEL | Daniel | Ashby | small boy, scale .68 |
| 6 RUDD | Hollis Rudd | Corliss | team sweatshirt, canvas sack never put down |
| 7 DENA | Dena | Corliss | |
| 8 COPE | Cope | Corliss | the big man (build broad) |
| 9 GIL | Gil Pruett | Sumner Falls | |
| 10 MARNIE | Marnie | Sumner Falls | his grown daughter |
| 11 LYLE | Lyle | Sumner Falls | fifteen, scale .92 |
| 12 ADA | Ada Voss | Gannett | |
| 13 DRIVER | the driver | — | at the wheel on the ride; asleep at B's wheel on day 1; gone on day 2 |
| 14 CLERK | the kiosk clerk | — | behind the kiosk counter |
| 15-17 | crowd | Corliss | winter coats |
| 18-19 | crowd | Sumner Falls | |
| 20 WALKER | crowd | Gannett | walks out down the cut on day 2 |
| 21-24 | crowd | Gannett | |

CAST=25. Ruling: every named person and the crowd are rows in the shared painter; "eleven painted people" in the proposal is
superseded by the thirteen it names (plus driver and clerk); the crowd differ by the painter's variety pass.

## Spots (local to the copy's base)

A seat is `(chair cell, side)`: chair rows hold two seats per block, side 0/1 at ∓0.234 along the row (z for EAST/WEST rows, x for
NORTH/SOUTH rows); feet at the chair cell's floor, yaw the row's facing. Coach seats are one per block (`LowryCoach` SEAT at x
-2,-1,1,2, z -2..-13, facing NORTH; SEAT_DRIVER (-2,0,-15)).

- **Ride (legs TO_KIOSK, AT_KIOSK, TO_LOWRY; and AT_BAY until B's door opens):** in the coach of the leg: WALT (-2,-5), ODILE
  (1,-6), BENNY (2,-8), RO (-1,-9), TRAN (1,-10), DANIEL (2,-10); DRIVER at SEAT_DRIVER. At AT_BAY the driver dozes at B's wheel and
  stays there through day 1.
- **CLERK:** standing at kiosk (-32,-1,-54), facing WEST, always.
- **Day 1 (day index 0), where they like:** WALT (-4,-163,1), ODILE (-5,-163,0), BENNY (-6,-161,1), RO (11,-162,0), TRAN (-4,-161,0),
  DANIEL (-4,-161,1); RUDD (-12,-170,0), DENA (-12,-170,1), COPE (-14,-170,0), 15 (5,-174,1), 16 (-9,-161,0), 17 (13,-166,1); GIL
  (8,-176,0), MARNIE (8,-176,1), LYLE (10,-174,0), 18 (-14,-164,0), 19 (13,-164,0); ADA (3,-174,0), WALKER (11,-167,1), 21
  (-12,-166,0), 22 (6,-174,0), 23 (-10,-163,0), 24 (13,-162,1). The Ashby six take these once B's door is open.
- **Day 2 (day index 1), by bus:** Ashby (west wall): WALT (-14,-167,1), ODILE (-12,-167,0), BENNY (-14,-169,0), RO (-12,-169,1),
  TRAN (-12,-165,0), DANIEL (-12,-165,1). Corliss (east): RUDD (11,-165,0), DENA (11,-165,1), COPE (13,-165,0), 15 (11,-163,0), 16
  (13,-163,1), 17 (13,-167,0). Sumner Falls (front): GIL (6,-174,0), MARNIE (6,-174,1), LYLE (7,-174,0), 18 (9,-176,0), 19 (4,-176,1).
  Gannett (back): ADA (-7,-161,0), WALKER (-5,-163,0) until he goes, 21 (-7,-161,1), 22 (-9,-163,1), 23 (-8,-161,0), 24 (-5,-161,1).
  DRIVER: none.

---

### Task 1: How they look

**Files:**
- Modify: `tools/paint_character_skins.py` (25 `literary_lowry_*` rows in `LOOKS`), `tools/character_art_catalog.py` (exclude the
  `literary_lowry_` prefix from the plain rows; explicit rows on phases 317..341), `A/character_art.json` (regenerated to equal
  `entries()`), `A/cast_builds.json` and `A/textures/entity/literary_lowry_*.png` (painted)
- Modify: `J/client/LiteraryRenderers.java` (skin chain, size, a seated-coat rule and held paper for Walt and Benny),
  `J/labyrinth/LiteraryActor.java` (size chain for Daniel .68 and Lyle .92; `ownGestures` includes the Lowry cast),
  `J/labyrinth/ActorSeat.java` (CHAIR_ROW seat 6, coach SEAT and SEAT_DRIVER seat 7, facing the block's FACING)
- Create: `J/labyrinth/LowryPeople.java` (constants only in this task: `FIRST=317`, `CAST=25`, the who indices, `SKINS[]`,
  `NAMES[]`, `CAMP[]`, `cast(int phase)`, `skin(int phase)`, `is(LiteraryActor)`, `who(LiteraryActor)`, `size(int phase)`)

**Interfaces:** Produces `LowryPeople.FIRST/CAST/who constants/NAMES/CAMP/cast/skin/is/who/size`; `ActorSeat.of` seats a Lowry
person on a chair row or coach seat.

- [ ] **Step 1: Failing test** `UntilEveningTests.everyoneOfLowryHasAFaceAndASeat`: for every who, `LowryPeople.skin(FIRST+who)`
  names a texture that exists in the resource manager (`textures/entity/literary_<skin>.png`); an actor of phase FIRST+who placed at
  a CHAIR_ROW cell in the built site has `ActorSeat.of(a)` with seat height 6 and the row's facing; at a coach SEAT, height 7.
- [ ] **Step 2:** Run `ue_tests.sh` → FAIL (no LowryPeople).
- [ ] **Step 3:** Paint: 25 rows, all `style='coat'`, named people as the table describes (Rudd `print`/`jersey` team sweatshirt
  under an open coat, Cope `build='broad'`, Walt `age=2`, Daniel `face_style='child'`, Lyle `face_style='young_teen'`, the driver in a
  dark uniform coat and cap, the clerk in a plain coat), about half the crowd `mark='winter'` with `scarf=`. Run
  `python3 tools/paint_character_skins.py`; add catalog rows; regenerate `character_art.json`; wire the Java.
- [ ] **Step 4:** `paint_character_skins.py --check`, `verify_character_art.py`, `verify_textures.py`, compile, `ue_tests.sh` → PASS.
- [ ] **Step 5:** Commit "Until Evening 2: the people's faces and seats (0.4.771)".

### Task 2: Where they are

**Files:**
- Modify: `J/labyrinth/LowryPeople.java` (`record Seat(BlockPos chair,int side)`, `@Nullable Vec3 spot(State s,int who)`,
  `@Nullable LiteraryActor find(ServerLevel,BlockPos base,int who)`, `void ensure(ServerLevel,BlockPos base,State s,boolean force)`,
  `void ride(ServerLevel,BlockPos base,State s)` (sets the coach's passengers at once), `void clear(ServerLevel,BlockPos base)`)
- Modify: `J/labyrinth/UntilEvening.java` (Run → `LowryPeople.State`; `arrive` sets the passengers at once; `swap` re-sets them in
  the new coach; `tick` calls `ensure` every 20 ticks; `reset`/`tidy` call `clear`)

**Interfaces:** `record State(LowryRide.Leg leg,boolean bayOpen,int day,boolean walked)` (built by `UntilEvening.state(Run)`);
Produces `LowryPeople.find/ensure/clear/spot`, used by Tasks 3-7.

- [ ] **Step 1: Failing tests** (each its own batch):
  - `theBusmatesRideWithThem`: on arrival the six Ashby people sit at their coach R seats and the driver at R's wheel; after
    `skip` to AT_KIOSK they are in K, after TO_LOWRY in R, at AT_BAY in B; the clerk stands at the kiosk throughout.
  - `theRoomIsFullOnDayOne`: with the reader settled in the waiting room facing a wall (nobody watching the seats), after 40 ticks
    every Corliss, Sumner Falls and Gannett person sits at their day-1 seat.
  - `nobodyIsDoubled`: one extra actor of phase FIRST+RUDD added at a day-1 seat; after an `ensure` pass exactly one RUDD remains.
  - `aLetGoCopyHasNoPeople`: `resetNow` during the ride leaves no Lowry actor loaded in the copy's bounds.
  - `nobodyMovesWhileWatched`: a person off their spot, watched by a reader looking at them, is still there after an `ensure`;
    once the reader turns away they are at their spot.
- [ ] **Step 2:** Run → FAIL.
- [ ] **Step 3:** Implement. `ensure` makes one entity query over the place's bounds, indexes by who, discards duplicates and
  anyone with a null spot (unwatched), creates the missing (chunk loaded and the spot unwatched, or `force`), and moves anyone more
  than .1 off their spot or yaw only when both points are unwatched; placing = `setNoGravity`, `moveTo`, body and head yaw, gesture.
  Never re-place someone already on their spot (it would undo head turns). The driver at B dozes (a Lowry own gesture DOZE).
- [ ] **Step 4:** Run → PASS; the 27 part-1 tests still pass.
- [ ] **Step 5:** Commit "Until Evening 2: where the people are, by leg and day (0.4.771)".

### Task 3: Off the coach

**Files:** Modify `J/labyrinth/LowryPeople.java`, `J/labyrinth/UntilEvening.java` (`bay`: the bay doors also wait until no Ashby
person is aboard B; a person still aboard when the doors are down goes in unseen on the next pass).

- [ ] **Step 1: Failing test** `theBusmatesGoInAtTheBay`: at AT_BAY after B's door opens, with the reader on the bay looking at the
  bay doors' backs (B's seats unwatched), within 200 ticks all six Ashby people sit at their day-1 seats and none is aboard B; the
  driver stays dozing at B's wheel. A second case `theBayDoorsWaitForTheBusmates`: a busmate kept aboard (watched) holds the doors
  up; once unwatched and in, the doors come down.
- [ ] **Step 2-4:** FAIL → implement → PASS (plus the part-1 step-down tests).
- [ ] **Step 5:** Commit "Until Evening 2: the busmates go in ahead of the reader (0.4.771)".

### Task 4: The day, and a stay that is kept

**Files:** Modify `J/labyrinth/UntilEvening.java` (Run `int day` and `long dayStart`; saved as "Day"/"DayStart"; `public static int
day(BlockPos)`; test hook `public static void toDay(ServerLevel,BlockPos,int)`; `BOARD={1,2,4,7,10,14,17,19}`; the board's day cell
set by `board(ServerLevel,Run)`; once `bayDown`, an empty copy is released from memory after EMPTY_RESET but not reset, its saved
ride kept; `restore` resumes it for a reader on the roll), `J/labyrinth/SceneInstances.java` only if needed so a copy with a saved
stay is held for its roll (`UntilEvening.places(b)` reads the saved roll when the run is not in memory).

- [ ] **Step 1: Failing tests:**
  - `dayTwoTheCampsForm`: `toDay(..,1)` with nobody watching → every person at their day-2 seat, the driver gone, the board's day
    cell at BOARD_DAY_A stage 1.
  - `aStayIsKeptWhenEveryoneLeaves`: after the bay doors are down and `toDay(..,1)`, the only reader leaves the copy for
    EMPTY_RESET+20 ticks (sent home); the saved ride still holds Day 1 and BayDown; when they come back they are placed in the
    waiting room, the doors are still down, `day(b)==1`, and the people are where day 2 puts them.
  - `aKeptStayIsNotAnotherPartys`: a second player sent to Until Evening while the first party's stay is saved gets another copy.
- [ ] **Step 2-4:** FAIL → implement → PASS.
- [ ] **Step 5:** Commit "Until Evening 2: the day, and a stay that waits for its party (0.4.771)".

### Task 5: What they say

**Files:**
- Modify: `J/labyrinth/LowryTexts.java` (`NAMES`, `said(int day,int who,int heard)`, `CROWD[day][]`, `ROOM[day][][]` of
  `{speaker,text,condition}`, the driver's kiosk call, the clerk's lines, Rudd's offer and its two answers, Ada's warning)
- Modify: `J/labyrinth/LowryPeople.java` (`talk(ServerPlayer,LiteraryActor,CompoundTag own)`; `room(ServerLevel,Run,List<ServerPlayer>)`
  steps through `ROOM[day]` every TALK_GAP=300 ticks, one line for the room; the driver's call when K's door opens)
- Modify: `J/labyrinth/LiteraryVignettes.java` (`talk` branch for UNTIL_EVENING), `J/labyrinth/TalkHistory.java` (`where`: "Lowry
  Transfer, day N" with N the board's day)

The lines: as in the cast notes for this part (each named person one to three lines a day, cycling on `own` "Heard<who>D<day>";
crowd from a pool by day; the driver at the wheel: "Sit down, please, while we're moving."; asleep: nothing, and the reader is told
"He's asleep." on the action bar; the clerk: two lines). Rudd on day 2, first time a reader comes to him: he holds out a bar from
his camp's machine, "Go on. Ours had a whole row of these." — `Talk.act("Take it")` lends a candy bar (`LowryThings.lend`, lent like
everything at Lowry) and records own "RuddDay2"="took"; `Talk.act("No, thanks")` records "left"; after either, his day-2 lines.
Ada on day 2, first time: the warning (after the walker has gone: "Don't go walking. A man went down that cut this morning..."; before:
"Keep your things close. That man with the sack has been to every wall.").

- [ ] **Step 1: Failing tests:** `eachOfThemHasTheirOwnWords` (each named person's first line on day 1 and on day 2, through
  `LiteraryVignettes.talk`, matches `LowryTexts.said`), `ruddOffersACandyBarOnDayTwo` (take → one lent candy bar and "took"; a second
  reader who refuses → none and "left"; a third visit gives his plain line), `adaWarnsOnDayTwo`, `theRoomTalksOncePerLine` (two
  readers in the room: a `ROOM` line is said once, by its speaker, and lands in both readers' journals), `theDriverCallsTheLastStop`.
- [ ] **Step 2-4:** FAIL → implement → PASS.
- [ ] **Step 5:** Commit "Until Evening 2: what the people say on day 1 and day 2 (0.4.771)".

### Task 6: The man who walks out

**Files:** Modify `J/labyrinth/LowryPeople.java` (`walker(ServerLevel,Run)`: thirty seconds into day 2 the WALKER stands and walks,
by `SceneFootpaths.walk`, from his seat to the aisle, up it to the front leaf, which opens (`FRONT_LEAF` stage 1), out down the cut
and round its bend; the leaf shuts behind him; past the bend he is removed once unwatched and Run `walked` is set and saved; he is
never placed again), `J/labyrinth/UntilEvening.java` (save "Walked").

- [ ] **Step 1: Failing test** `somebodyWalksOutDownTheCut`: on day 2 after 30 s + walking time, the walker has passed through the
  leaf (seen at z < -181 at some tick), the leaf is shut again, he is gone, `walked` is saved; `ensure` on later ticks never brings
  him back; the cast conduct checks (no jump, no step, no wall) hold during his walk (run a `CastConduct` over the test).
- [ ] **Step 2-4:** FAIL → implement → PASS.
- [ ] **Step 5:** Commit "Until Evening 2: a man walks out down the cut (0.4.771)".

### Task 7: The sweeps, the doc, the release

**Files:**
- Modify: `J/labyrinth/UntilEvening.java` (public test hook `settle(ServerLevel,BlockPos,ServerPlayer)`: roll, commit, leg AT_BAY,
  busmates in, bay doors down, the reader set inside the bay door)
- Modify: `J/gametest/CastConductTests.java` (`untilEvening`, arrival via `settle`, `reachable` excludes the driver once B's door is
  shut and the clerk), `J/gametest/TogetherConductTests.java` (`untilEvening`, each reader settled in turn), `tools/structure_groups.py`
  only if a new namespace or batch needs it
- Create: `docs/UNTIL_EVENING_0_4_771.md`; Modify: `README.md` (entry), `gradle.properties` (0.4.771), `docs/UNTIL_EVENING_PROPOSAL.md`
  (part 2 marked built), `docs/MULTIPLAYER_AUDIT.md` (row), `docs/UNTIL_EVENING_0_4_770.md` (the part-1 doc errors: the route map is in
  the office)

- [ ] **Step 1:** Add the two sweep cases; run the cast namespace (selected method) and together case → PASS (fix what they find).
- [ ] **Step 2:** Quick gate, `ue_tests.sh GroupSweepTests#untilEvening,ArchitectureTests#nativeEverySceneHasSupportedDetailAndPreservesOriginalsOnUpgrade`, the
  literary namespace → all PASS.
- [ ] **Step 3:** Commit "Until Evening, part 2: the people of Lowry Transfer (0.4.771)"; push.

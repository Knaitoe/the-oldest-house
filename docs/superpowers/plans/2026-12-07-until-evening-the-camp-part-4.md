# Until Evening, the camp, part 4: theft and punishment Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** The reader's camp steals and punishes by its stage, the reader can rob anyone, and the other camps' two scripted beatings
are shown in the day.

**Architecture:** A new beating scene (`LowryBeat`) sits beside part 2's carry scenes on the run: queued, played beat by beat when a
reader can see it and otherwise done at once, finished at night, saved with the stay. `LowryTheft` decides the six's thefts and queues
their punishment, and punishes a reader caught by one of the six. `LowryPockets` is what each person carries, and the reader robbing
anyone, the dead included. Gil's beating moves from the watch night to first light on day 4, as a `LowryBeat`.

**Tech Stack:** Java 21, NeoForge 1.21.1, GameTest.

**Spec:** `docs/superpowers/specs/2026-12-07-until-evening-the-camp-design.md` ("How the camp's people are": Steal, Punish; "What the
reader can do"; "The other camps, scripted", days 4 and 7; "Agency": Robbing; "More than one reader": Scenes, Readers and each other;
builder's calls 1, 4, 7, 10 and 11).

## Global Constraints

- Release 0.4.793. Protocol stays 228: no new gestures (`DOWN`, `STRIKE`, `REACH`, `FLOOR`, `STAND` are drawn already).
- Multiplayer: one beating plays once for the camp; any reader can stand or join; stands by several readers count together (builder's
  call 11: the highest regard among those standing, plus one for each other reader standing).
- Daniel never steals, is never punished, never strikes. Walt and Odile never strike. Benny cannot die (builder's call 1); Walt cannot die
  before the night after day 17.
- The other camps' named people are never killed by a beating here.
- American spelling; plain words; never say how the reader feels; all lines new and original.
- No commit trailers; commits as the owner's name only.

## Review Focus

1. A beating and a carry wanting the same person at once: neither may start while the other holds one of its people.
2. A stay saved mid-beating and brought back: the beating's outcome happens at once, as with carry scenes.
3. Two readers standing at once: counted together, each beaten down if it fails, the stop recorded for both if it holds.
4. A reader robbing a person who is dozing, then the same person again: once a stay per person.
5. A theft on a day the box and every lap are empty: no theft, no scene.

---

### Task 1: The beating scene

**Files:**
- Create: `labyrinth/LowryBeat.java`
- Modify: `labyrinth/UntilEvening.java` (`Run.beatings`, `Run.among`, `Run.downed`, `Run.fell`; tick, night, save, restore, `days()`
  waits for beatings as for scenes), `labyrinth/LowryPeople.java` (`spot`: the six down or fallen on the floor in front of their seat;
  `ensure`/`up` leave a beaten person and the strikers alone while busy; `talk`: a hand on a beating's people goes to `LowryBeat.hand`
  first), `labyrinth/LowryScenes.java` (a carry does not begin while one of its people is in a beating), `labyrinth/LowryDeaths.java`
  (cause `BEATEN=6`; the downed rise at the dawn), `labyrinth/LowryTexts.java` (lines)
- Test: `gametest/UntilEveningBeatTests.java`

**Interfaces:**
- Produces:
  - `public enum LowryBeat.Policy{STOPS,REGARD,NEVER}`: a stand always stops it (Gil's), stops it by the camp's regard (the six's), or
    never does (the other camps' new scenes).
  - `static boolean LowryBeat.queue(Run r,int victim,int[] by,int[] near,Vec3 at,float yaw,boolean kill,int blows,Policy p)`; false if
    the victim or a striker is dead, or the victim is already in one.
  - `public static boolean LowryBeat.beat(BlockPos b,int victim,int[] by,boolean kill)`: for tests and Task 2, the six's beating at
    `fellAt(victim)` with `BLOWS`/`KILL_BLOWS` blows and `Policy.REGARD`.
  - `public static LowryPeople.Spot LowryBeat.fellAt(int who)`: one of the six's place on the floor in front of their seat:
    `x=-9.5`, the seat's z, facing west.
  - `public static int beatings(BlockPos)`, `public static int[] beating(BlockPos,int i)` = {victim, beat, blows fallen, stopped 0/1};
    `public static boolean downed(BlockPos,int who)`; `public static boolean fell(BlockPos,int who)`.
  - `static boolean busy(Run,int who)`, `static boolean underWay(Run)`, `static void tick(ServerLevel,Run)`,
    `static void finish(ServerLevel,Run)`, `static boolean hand(ServerPlayer,LiteraryActor,Run,CompoundTag)`.
  - `public static int LowryBeat.among(BlockPos,int from,int to)` and `static void among(Run,int from,int to,int delta)`: the six's regard
    for each other, -10 to 10, saved as `Among`.
  - Values: `BLOW_EVERY=15`, `BLOWS=8`, `KILL_BLOWS=14`, `HURT=3`, `STAND_AT=4`, `BEATEN_DOWN=2` (food a stander loses).

- [ ] **Step 1: Write the failing tests** in `UntilEveningBeatTests` (batches `until_evening_beat_*`), on day 7 with the six strong
  (`UntilEveningCarryTests.day7`, `allStrong`):
  - `aBeatingWatched`: `LowryBeat.beat(b,RO,{BENNY,TRAN},false)`; wait until `beating(b,0)[1]>=BLOWS beat` (the blows falling); assert
    Ro's actor gesture `DOWN` and within .3 of `fellAt(RO)`, Benny's `STRIKE` within 2 of it; wait until `beatings(b)==0`; assert
    `downed(b,RO)`, Ro still `DOWN` at `fellAt`, `need(RO)==18-HURT`, Benny back in his seat.
  - `aBeatingUnwatched`: the reader faces away (`UntilEveningSceneTests`'s look-away helper); `beat(...)`; next tick `beatings(b)==0`
    and `downed(b,RO)`.
  - `downUntilTheDawn`: after a beating, `UntilEvening.dawnNow`; assert `!downed(b,RO)` and Ro in his seat.
  - `aKillingBeating`: Ro weak (`strong(b,RO,4)`), `beat(b,RO,{BENNY,TRAN},true)` unwatched; assert `LowryDeaths.gone(b,RO)`,
    `LowryDeaths.cause(b,RO)==LowryDeaths.BEATEN`, `fell(b,RO)`, Ro's actor `FLOOR` at `fellAt(RO)`; the next morning's carry lifts him
    from there (`UntilEveningCarryTests.out` or `back` by stage, after `toDay` 4 and the carry).
  - `aStandThatHolds`: every one of the six thinks 6 of the reader (`LowryRegard`'s test setter, add one: `LowryRegard.set(b,id,who,v)`);
    watched beating; `UntilEveningPeopleTests.talkTo(f,p,BENNY)` while blows fall; assert `beating(b,0)[3]==1`, own `Stood==1`,
    `!downed(b,RO)` once done, `need(RO)<18` only if a blow fell.
  - `aStandThatFails`: regard 0; stand; assert the reader's food bar fell by `BEATEN_DOWN`, own `Stood==1`, the beating goes on to
    `downed(b,RO)`.
  - `twoStandTogether`: two readers, regard 3 for one and 0 for the other: each alone fails (3 < 4), together 3+1=4 holds.
  - `joining`: a hand on Ro while blows fall: one more blow (`beating(b,0)[2]` up by one at once), own `Joined==1`,
    `LowryRegard.of(b,id,RO)` fell by 3.
  - `aBeatingWaitsForACarry`: a carry queued with Benny as a bearer, then a beating with Benny striking: the beating has not begun
    (`beating(b,0)[1]==-1`) while the carry is under way, and begins after.
  - `theNightFinishesABeating`: a watched beating, then `UntilEvening.nightNow`; assert no beating left, `downed(b,RO)`.
  - `aBeatingSavedAndBack`: queue, save, `UntilEvening.forget`/restore (as `UntilEveningCarryTests.anOldStayCarriesOn` does); assert the
    outcome at once.
- [ ] **Step 2: Run them to see them fail** (`ue_one.sh` with the class's methods). Expected: compile errors for `LowryBeat`.
- [ ] **Step 3: Implement `LowryBeat`** with beats `GATHER` (the victim pulled down at `at`; strikers walk to their marks: the first a
  step east of the victim facing west, the second a step north facing south, the third a step south facing north; `near` stand two
  steps off, facing it), `BLOWS` (a blow every `BLOW_EVERY` ticks: the sound at the victim, the striking strikers in `STRIKE`; lines
  from `LowryTexts.BEAT_*` at the first and last blow), `BACK` (strikers and near home, as `LowryScenes`'s `BACK`), `DONE`. Outcome:
  a victim of the six killed (`LowryDeaths.fall(r,w,BEATEN)`, `r.fell` bit) or down (`r.downed` bit, `need-=HURT`, floor at the dawn
  cleared); one of the other camps' people goes home. The stand and join rules are as the Interfaces say; a failed stand plays three
  blows on that reader, knocks them back and lowers their food bar by `BEATEN_DOWN` (never below 1), with `LowryTexts.BEATEN`. Seen as
  `LowryScenes.seen` does (any reader who could see a striker, the victim or `at`).
- [ ] **Step 4: Run them to see them pass.**
- [ ] **Step 5: Commit** `"Until Evening, the camp: a beating"`.

### Task 2: The camp steals and punishes

**Files:**
- Create: `labyrinth/LowryTheft.java`
- Modify: `labyrinth/UntilEvening.java` (`days()` calls `LowryTheft.tick` after the ration), `labyrinth/LowryBox.java` (`takeFrom` and
  `closed` at Ashby's box hand a sight by one of the six to `LowryTheft.caught`), `labyrinth/LowryTexts.java`
- Test: `gametest/UntilEveningStealTests.java`

**Interfaces:**
- Consumes: `LowryBeat.queue`, `LowryBeat.fellAt`, `LowryBeat.among`.
- Produces:
  - `public static final int THEFT_AT=1800` (after the ration at a sixth of the day, before the meal at `LowryBox.EAT_AT`).
  - `static int thief(Run)`: Mrs. Tran, able, while Daniel lives and is hungry or worse; else Ro, able and hungry or worse; else -1.
  - `static void tick(ServerLevel,Run)`: once a waking day from day index 3 to `LAST-1`, at stage 2 or more, at `THEFT_AT`: the thief
    takes one thing, from the box if it holds any, else from the fullest lap of the six other than their own and Daniel's; Ro eats it,
    Mrs. Tran sets it in Daniel's lap. Seen or not (below). Seen: each able witness thinks 3 less of the thief (`among`), the one robbed
    3 more less; the witness names the thief aloud; the two strongest able of Benny, Ro and Mrs. Tran other than the thief beat them
    (`kill` at stage 3 or more if the thief was weak or worse); with one, one beats; with none, only the words.
  - `public static void next(BlockPos,int thief,boolean seen)`: for tests, the next theft's thief and sight.
  - `static boolean seen(Run,int thief)`: never without an able witness (one of the six other than the thief, Walt and the boy);
    otherwise `Math.floorMod(Long.hashCode(r.id*31+r.day*7+thief),4)` below 1 for Ro (good at not being seen), below 3 for Mrs. Tran.
  - `static void caught(ServerPlayer,Run,int saw,CompoundTag own)`: a reader's theft seen by one of the six, by the stage: 0, the words
    already said and no more; 1, a shove (knocked back from the one who saw, named aloud with `LowryTexts.named(who,reader)`), own
    `Shoved`; 2 and over, beaten down as `LowryBox.caught` does (held down to the dawn, not on day 19), food bar `-HURT`, own `Punished`;
    at stage 4 also own `CaughtDay` = the day index (part 5 reads it). Never killed. The one who saw thinks 2 less of the reader.
  - Readers who could see the thief as it happens keep own `SawTheft`.
- [ ] **Step 1: Write the failing tests** (`until_evening_steal_*`), day 10 with stage held at 2 (`LowryHours.stage(b,2)`):
  - `whoSteals`: with Daniel hungry Tran is the thief; with Daniel fed and Ro hungry, Ro; with both fed, nobody (`LowryTheft.thief`
    through a test getter `thief(BlockPos)`).
  - `noTheftBelowStageTwo`: stage 1, past `THEFT_AT`: the box keeps its count.
  - `roStealsUnseen`: `next(b,RO,false)`; past `THEFT_AT`: the box one less, Ro's food up, no beating queued.
  - `roSeenIsBeaten`: `next(b,RO,true)`: a beating of Ro by Benny and Mrs. Tran; `among(b,ODILE,RO)<=-3`.
  - `aWeakThiefKilledAtStageThree`: stage 3, Ro weak, seen: Ro gone `BEATEN` once the beating is done.
  - `traFeedsTheBoy`: Tran unseen: Daniel's lap one more.
  - `fromALapWhenTheBoxIsEmpty`: the box emptied, Walt's lap with two: Walt's lap one less.
  - `nothingToTake`: box and laps empty: nothing happens.
  - `aReaderShovedAtStageOne`, `aReaderBeatenAtStageTwo`, `aReaderMarkedAtStageFour`: a reader takes from Walt's lap with Odile facing
    them (as `UntilEveningTheftTests` sets a sight up): stage 1, own `Shoved==1` and not down; stage 2, `LowryBox.down(b,id)` and own
    `Punished==1`; stage 4, own `CaughtDay==the day index`.
- [ ] **Step 2: Run them to see them fail.**
- [ ] **Step 3: Implement `LowryTheft`** as the Interfaces say.
- [ ] **Step 4: Run them, and `UntilEveningTheftTests` and `UntilEveningBoxTests`, to see them pass.**
- [ ] **Step 5: Commit** `"Until Evening, the camp: stealing and its punishment"`.

### Task 3: Robbing anyone

**Files:**
- Create: `labyrinth/LowryPockets.java`
- Modify: `labyrinth/LowryPeople.java` (`talk`: a stoop to a body or a person goes to `LowryPockets.rob` after the lap), `labyrinth/LowryCamp.java`
  (`warm` with a coat: away from a lit fire warmth falls by half), `labyrinth/LowryHours.java` (passes the coat), `UntilEvening.java`
  (`Run.robbed`, `Run.coats`, `Run.stripped`, saved as `Robbed`, `Coats`, `Stripped`)
- Test: `gametest/UntilEveningRobTests.java`

**Interfaces:**
- Produces:
  - `public static ItemStack LowryPockets.pocket(int who)`: what a person carries, once a stay: Walt a coat; Odile two quarters; Benny
    cigarettes; Ro cigarettes; Mrs. Tran three quarters; Daniel nothing; Rudd cigarettes; Dena two quarters; Cope four quarters; Gil a
    quarter; Marnie a coat; Lyle cigarettes; Ada a paperback; each of the crowd a quarter; the driver and clerk nothing.
  - `static boolean rob(ServerPlayer,LiteraryActor,Run,CompoundTag)`: a stoop (shift) on a living person whose lap is empty: unseen
    (the person dozing, and nobody else, by `LowryPeople.seenBy`), the thing is lent to the reader, own `Robbed` by who, and the person
    is robbed for the stay; seen (the person awake, or another who sees), nothing is taken: one of the six seeing, or one of the six
    robbed, is `LowryTheft.caught`; another camp's person seeing, or robbed, is `LowryBox.caught` for that camp. The robbed of the six
    think `LowryCamp.ROBBED` of the reader.
  - On a body of the six, still in the waiting room or the back room: their coat, once (`Stripped`), unseen or not (taking from the dead
    is not a theft); "You take <name>'s coat."
  - `static boolean dress(ServerPlayer,LiteraryActor,Run,CompoundTag)`: a reader holding a lent coat, a hand on one of the six living:
    the coat is theirs (`Coats`), the hand empty, regard `+GIVEN`, own `CoatGiven`.
  - `public static int LowryCamp.warm(int warmth,boolean power,boolean lit,boolean coat)`.
- [ ] **Step 1: Write the failing tests** (`until_evening_rob_*`):
  - `pocketsByPerson`: the table above, item and count.
  - `robbingADozingMan`: Walt dozing (`LowryPeople.pose(... DOZE)` hold), nobody facing: stoop on Walt: the reader carries a lent coat,
    own `Robbed` has Walt; a second stoop takes nothing.
  - `robbingSomeoneAwake`: Ro awake: stoop: nothing taken, punished by the stage (stage 2: `LowryBox.down`).
  - `robbingAnotherCamp`: Rudd awake: stoop: `LowryBox.down` and own `Caught==1`.
  - `aCoatFromTheDead`: Odile dead in her seat: stoop: a coat; again: nothing.
  - `aCoatOnTheLiving`: the coat given to Daniel: own `CoatGiven`, after a cold quarter away from the fire his warmth fell by 2, not 4.
  - `warmWithACoat`: `LowryCamp.warm(10,false,false,true)==8`, `warm(10,false,false,false)==6`, lit or power as before.
- [ ] **Step 2: Run them to see them fail.**
- [ ] **Step 3: Implement.**
- [ ] **Step 4: Run them, and `UntilEveningBoxTests`, `UntilEveningCampTests`, `UntilEveningHungerTests`, to see them pass.**
- [ ] **Step 5: Commit** `"Until Evening, the camp: robbing anyone"`.

### Task 4: The other camps' beatings shown

**Files:**
- Modify: `labyrinth/LowryWatch.java` (no beating by night; Ro's hand in the box from the night after day 4: `RO_FROM=2`),
  `labyrinth/LowryBeat.java` (the two scripted beatings), `labyrinth/UntilEvening.java` (the day's tick), `labyrinth/LowryTexts.java`
- Test: `gametest/UntilEveningWatchTests.java` (the beating's tests move to the morning), `gametest/UntilEveningBeatTests.java`

**Interfaces:**
- Produces:
  - `public static final int GIL_AT=200`: day index 2, ticks into the day: Cope beats Gil at Corliss's machine (Gil `DOWN` at
    `LowryWatch.GIL_AT` facing west; Cope striking; Rudd and Dena near; Marnie near, `REACH`), `Policy.STOPS`, blows from
    `LowryWatch.FIRST_BLOW` to `LAST_BLOW`, the lines `BEAT_GIL`, `BEAT_FRIENDS`, `BEAT_MARNIE`, `BEAT_ENOUGH` at the same marks as the
    night had them. `gilHurt` as before: 1 at the first blow, 2 if a reader stood. Own `Beating`: 1 joined, 2 stood, 3 a reader who saw
    a blow and did neither.
  - `public static final int SUMNER_AT=2000`: day index 3: a man of Sumner Falls (`SUMNER_A`) down in front of Gannett's front row at
    (-5.5, -165.5) facing north, beaten by two of Gannett (`GANNETT_C`, `GANNETT_D`), `GANNETT_A` near; `Policy.NEVER`; the candy bar
    back in her hand (said).
- [ ] **Step 1: Rewrite the watch's beating tests for the morning** (`theBeatingOnDayFour`, `joiningIn`, `nightsNobodyWatches`) and add
  `roOnTheNightAfterDayFour`, `theSumnerManBeaten` (watched: `SUMNER_A` `DOWN`, the two striking; a stand beats the reader down and the
  beating goes on), `theSumnerManUnwatched`.
- [ ] **Step 2: Run them to see them fail.**
- [ ] **Step 3: Implement.**
- [ ] **Step 4: Run `UntilEveningWatchTests`, `UntilEveningBeatTests`, `UntilEveningDeathTests`, `UntilEveningPeopleTests`.**
- [ ] **Step 5: Commit** `"Until Evening, the camp: Gil at first light, and the man from Sumner Falls"`.

### Task 5: Release 0.4.793

**Files:**
- Create: `docs/UNTIL_EVENING_0_4_793.md`
- Modify: `README.md`, `gradle.properties`, `docs/DESIGN_DOCUMENT.md`, `docs/VIGNETTE_RELEASE_CHECKLIST.md`

- [ ] **Step 1: Write the release note** (what a reader sees; values; calls for part 5; rulings; proofs) and rotate the README.
- [ ] **Step 2: Run the quick gate and the whole Until Evening namespace.** Expected: all pass.
- [ ] **Step 3: Commit** `"Until Evening, the camp, part 4 (0.4.793)"` **and push.**

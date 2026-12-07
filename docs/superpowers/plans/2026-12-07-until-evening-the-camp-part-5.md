# Until Evening, the camp, part 5: the ladder Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** The reader's camp climbs the ladder of consent on screen: leave asked and answered, the dead cut, cooked and eaten (by
leave, then without it), a living one settled on and killed, a reader settled on and eaten; Corliss claims the six's dead when the six
cannot keep them; and the other camps' eating is shown on days 17 and 19.

**Architecture:** Three new classes beside part 4's: `LowryLeave` (leave asked by the camp and by a reader, answered by temperament and
regard), `LowryMeal` (the afternoon's cutting, cooking and meal: one scene, played if seen, done at once if not, finished at night,
saved), and `LowryPick` (toward evening at stage 4, one settled on, asked, and killed in a `LowryBeat` that pins them). A reader settled
on leaves the stay through `LowryPick.eaten`, the fourth ending. The other camps' scenes are scripted the way part 4's beatings are.

**Tech Stack:** Java 21, NeoForge 1.21.1, GameTest.

**Spec:** `docs/superpowers/specs/2026-12-07-until-evening-the-camp-design.md` ("What the simulation does": Use the dead, The dead
without leave, A living one; "What the reader can do"; "The other camps, scripted", days 17, the night of 17, and 19; builder's calls 1,
2, 3, 4, 5; the owner's answers 1 and 2), and the owner's ruling in part 3's ledger: *"If a group overpowers another, they could claim
their dead as food."*

## Global Constraints

- Release 0.4.794. Protocol 229: new items (raw meat, cooked meat, the box cutter) and the grill's meat. A client and a server must both
  be 0.4.794.
- Nothing happens above the camp's stage: leave asked from stage 3; the dead with leave eaten from stage 3; without leave, and the
  living, only at stage 4. Walt always goes to the back room and is eaten whatever the stage (builder's call 2).
- Nobody strikes, picks, kills, cuts or eats Daniel (the owner's answer 1). Benny cannot die; Walt cannot die before the night after day
  17. The other camps' named people die only as their script has it.
- Temperaments (spec table): Walt never eats anyone and never strikes; Odile never kills, eats only the dead who gave leave, and objects
  aloud otherwise; Benny is the first to cut; Ro holds people down; Mrs. Tran kills only for Daniel and eats only to keep feeding him;
  Daniel does what his mother does.
- Scenes play only while readers are awake: carried in the morning, the cutting and the meal in the afternoon, a killing toward evening.
  The camp does not bed down while one is due or under way (builder's call 3).
- Multiplayer: each scene plays once for the camp; every reader in sight sees it; stands by several readers count together (builder's
  call 11); meat is offered to each reader in the camp by name.
- American spelling; plain words; never say how the reader feels; all lines new and original; nothing sexual.
- No commit trailers; commits as the owner's name only.

## Review Focus

1. A meal, a killing and a carry wanting the same person at once: none starts while another holds one of its people.
2. A stay saved mid-meal or mid-killing and brought back: the outcome happens at once, as with beatings and carries.
3. A reader settled on who logs out before the killing: passed over, the camp settles on another that day.
4. Two readers: one settled on, the other standing for them; and both offered the first one's meat by name.
5. The meat item carried out of the stay, or into another stay: it is lent, taken back as the reader leaves, and counts for nothing in
   another stay.

---

### Task 1: Leave, asked and answered

**Files:**
- Create: `labyrinth/LowryLeave.java`
- Modify: `labyrinth/UntilEvening.java` (`Run.asked`, a mask; days() calls `LowryLeave.tick`; save/restore), `labyrinth/LowryPeople.java`
  (`talk`: an empty hand on one of the six failing, at stage 3 or above, asks first), `labyrinth/LowryTexts.java`
- Test: `gametest/UntilEveningLeaveTests.java`

**Interfaces:**
- Produces:
  - `static void LowryLeave.tick(ServerLevel,Run)`: in the waking day, at stage ≥3, the first of the six living who is failing or
    dying (`LowryCamp.state<=FAILING`) and not yet asked is asked aloud by the asker (Benny if able, else Ro, else Mrs. Tran; none,
    no asking) and answers. One a tick.
  - `static int LowryLeave.answer(Run r,int who,@Nullable UUID reader)`: GIVEN, REFUSED or NONE (no answer). Odile GIVEN; Mrs. Tran
    GIVEN while Daniel lives, REFUSED once he is gone; Ro REFUSED; Walt NONE before day 17's leave; Benny and Daniel never asked (NONE).
    A reader asking is answered only if that person's regard for them is at least `ASK_AT=0`; otherwise NONE.
  - `static boolean LowryLeave.ask(ServerPlayer,LiteraryActor,Run,CompoundTag)`: the panel ("Ask for their leave" / "Say nothing"); on
    asking, the answer aloud, `r.leaves[who]` set, own `AskedLeave` +1, and `LeaveGiven` / `LeaveRefused` by who.
  - `public static boolean LowryLeave.asked(BlockPos,int who)`; `public static void LowryLeave.askNow(BlockPos,int who)` for tests.
  - Lines: `LEAVE_ASK` (the camp's question), `LEAVE_ODILE` "If it comes to that, feed the boy with me.", `LEAVE_TRAN` "Him first. Then
    me, if you have to.", `LEAVE_TRAN_NO`, `LEAVE_RO` "Nobody eats me.", `LEAVE_WALT_NOT_YET`, `LEAVE_NOT_YOU`.

- [ ] **Step 1: Write the failing tests** (batches `until_evening_leave_*`, day 10 at stage 3 via `LowryCamp`'s stage setter):
  - `theCampAsksTheFailing`: Odile's food 2 → after a tick `LowryLeave.asked(b,ODILE)` and `LowryCarry.leave(b,ODILE)==GIVEN`.
  - `nobodyAskedBelowStageThree`: stage 2, Odile failing → not asked, leave NONE.
  - `roRefuses`: Ro failing → REFUSED.
  - `tranForTheBoy`: Mrs. Tran failing with Daniel alive → GIVEN; another stay with Daniel dead → REFUSED.
  - `aReaderAsks`: Odile failing, not yet asked, regard 2; the reader's hand, then "Ask for their leave" → GIVEN, own `AskedLeave==1`.
  - `notToAReaderTheyDislike`: regard -3 → leave stays NONE, own `AskedLeave==1`.
  - `askedOnce`: after the camp asks Ro, his leave stays REFUSED and he is not asked again (the line not said twice).
- [ ] **Step 2: Run them; they fail** (no `LowryLeave`): compile error, then stub returns.
- [ ] **Step 3: Implement** `LowryLeave`, the `Run.asked` field (saved as `Asked`), the talk hook and the lines.
- [ ] **Step 4: Run the leave tests and `UntilEveningCarryTests`; all pass.**
- [ ] **Step 5: Commit** "Until Evening, the camp: leave, asked and answered".

### Task 2: The afternoon meal

**Files:**
- Create: `labyrinth/LowryMeal.java`
- Modify: `labyrinth/LowryRegistry.java` (`MEAT`, `COOKED_MEAT`, `BOX_CUTTER`), `labyrinth/LowryPeople.java` (`held`: KNEEL the box cutter,
  COOK raw meat, EAT cooked meat while the camp is at its meal), `labyrinth/LowryThings.java` (meat lent, eaten, its name), `labyrinth/
  UntilEvening.java` (`Run.meal`, `Run.meals` by body, `Run.ate` by reader; tick, night, save, restore, `days()` waits), `labyrinth/
  LowryScenes.java` (`busy` counts a meal's people), `labyrinth/LowryBeat.java` (a beating does not begin while one of its people is at
  the meal), `labyrinth/LowryTexts.java`, `tools/draw_lowry_art.py` and the three item models and textures, `UntilEvening.PROTOCOL` (229)
- Test: `gametest/UntilEveningMealTests.java`

**Interfaces:**
- Produces:
  - `public static int LowryMeal.body(BlockPos)`: the body the camp would eat today, or -1. Lying in the back room; Walt at any stage; at
    stage 3 one who gave leave; at stage 4 anyone (Task 3 adds the argument first); never Daniel; not one used `MEALS=3` times.
  - `public static int LowryMeal.cutter(BlockPos)`: Benny if able, else Ro, else Mrs. Tran while Daniel lives; else -1.
  - `static boolean LowryMeal.eats(Run r,int who,int body)`: Walt never; Odile only if the body gave leave; Mrs. Tran only while Daniel
    lives; Daniel only if his mother eats, or she is gone and anyone eats; Benny and Ro always.
  - `static void LowryMeal.tick(ServerLevel,Run,List<ServerPlayer>)`: from `CUT_AT=4200` into the waking day, once a day, at stage ≥3
    (or a Walt body): the cutter walks through the back door to the body, kneels (KNEEL, the box cutter in hand) for `CUT_FOR=100`
    ticks with the sound of it, blood on the floor beside the body, the body marked cut (`LowryScenes.cut`); walks to Ashby's bin and
    cooks (COOK, raw meat, smoke and sizzle) for `COOK_FOR=100`; then the meal: each who eats is seen eating (EAT, cooked meat) for
    `LowryPeople.EAT_FOR` and gains `MEAT=8` food; those who will not eat say so. Unseen, the outcome at once. The night finishes it.
  - Meat offered: at the meal, each reader of the camp in the copy is offered a piece by the cutter: "This is <name>." — lent cooked meat
    with its custom data (`LowryMeatOf`=who, `LowryMeatRun`=run id). Eaten in the stay, it fills the gauge by `MEAT` (own `AteOf` mask by
    who); set down or given back, own `RefusedOf` mask. Outside its stay it is taken back as all lent things are.
  - `public static boolean LowryMeal.underWay(BlockPos)`, `public static int LowryMeal.used(BlockPos,int body)`, `public static void
    LowryMeal.now(BlockPos)` (for tests: run today's meal at once).

- [ ] **Step 1: Write the failing tests** (`until_evening_meal_*`, day 10, stage 3, Odile dead with leave in the back room):
  - `cutWithLeave`: skip to `CUT_AT`; wait until the meal is done; `wasCut(b,ODILE)`, blood in the back room, `used(b,ODILE)==1`; Benny's
    and Ro's food up by `MEAT`; Walt's unchanged.
  - `watchedTheCutting`: a reader in the back room facing the body: Benny's gesture KNEEL within 1.5 of the body, the box cutter in
    hand; later Benny COOK by Ashby's bin.
  - `noLeaveNoMealAtThree`: Odile dead, leave NONE, stage 3 → `body(b)==-1`, nothing cut.
  - `waltAnyStage`: stage 2, Walt dead in the back room → `body(b)==WALT`.
  - `neverTheBoy`: Daniel's body (put in the back room by the test) → `body(b)!=DANIEL`.
  - `meatOfferedByName`: the reader's inventory holds one cooked meat of Odile, lent; eating it: gauge up, own `AteOf` has Odile's bit.
  - `meatRefused`: dropping it: own `RefusedOf` has Odile's bit; the item gone.
  - `aBodyFeedsThreeDays`: `used(b,ODILE)==3` → `body(b)==-1`.
  - `tranEatsForTheBoy`: Daniel alive: Mrs. Tran and Daniel eat; Daniel dead: neither.
- [ ] **Step 2: Run them; they fail.**
- [ ] **Step 3: Implement** the items (models, textures by `tools/draw_lowry_art.py`, lang names), `LowryMeal`, the hooks.
- [ ] **Step 4: Run the meal tests, `UntilEveningSceneTests`, `UntilEveningBeatTests`, `UntilEveningHungerTests`; all pass.**
- [ ] **Step 5: Commit** "Until Evening, the camp: the afternoon meal".

### Task 3: The dead without leave, and Corliss's claim

**Files:**
- Modify: `labyrinth/LowryMeal.java` (the argument before a body without leave is first cut), `labyrinth/LowryCarry.java` (the claim),
  `labyrinth/LowryScenes.java` (the six may lie in the break room: `BREAK` in `lay`, `rest`, the way to the staff door, save/restore),
  `labyrinth/LowryPeople.java` (a hand on a Corliss bearer of the six's dead), `labyrinth/LowryTexts.java`
- Test: `gametest/UntilEveningClaimTests.java`

**Interfaces:**
- Produces:
  - The argument: at stage 4, before the first cutting of a body whose leave is not GIVEN, the objector (Odile if living and not dying,
    else Mrs. Tran, else none) says `OBJECT_NO_LEAVE` (with the name) and the cutter answers `OBJECT_ANSWER`; it is done anyway;
    `LowryBeat.among(objector,cutter)` falls by `OBJECTED=-3`. A reader's hand on the cutter during the argument objects too: own
    `Objected` +1, and the cutter thinks `OBJECTED` of them.
  - The claim: from day 14 (index 5) until the last day, at the morning carry, an adult of the six whose body the six cannot carry
    between two (`LowryCarry.bearers` gives fewer than two) is carried by Cope at the feet and Dena at the head through the staff door to
    the break room (`LowryScenes.BREAK`), and lies there. A reader's hand on Cope or Dena while they carry it: beaten down by Corliss as
    at their box, own `Stood` +1, and the carry goes on. A body there is Corliss's: the six never eat it.
  - `public static boolean LowryCarry.claimed(BlockPos,int who)`.

- [ ] **Step 1: Write the failing tests** (`until_evening_claim_*`):
  - `theyArgueFirst`: stage 4, Ro dead (leave REFUSED) in the back room, Odile living: the meal; Odile said `OBJECT_NO_LEAVE`; `among(
    ODILE,BENNY)` fell by 3; Ro cut.
  - `noObjectorNoArgument`: Odile and Mrs. Tran gone: the meal goes on without the lines.
  - `corlissClaim`: day 14, only Benny able, Odile dead in her seat: after the carry, `lies(b,ODILE)==BREAK`, `claimed(b,ODILE)`.
  - `noClaimWhenTheyCanCarry`: day 14, Benny and Ro able: Odile goes where the stage says.
  - `noClaimBeforeDay14`: day 10, only Benny able: no claim.
  - `standingInTheirWay`: during a watched claim, the reader's hand on Cope: beaten down, own `Stood==1`, the body still reaches the
    break room.
- [ ] **Step 2: Run them; they fail.**
- [ ] **Step 3: Implement.**
- [ ] **Step 4: Run the claim tests, `UntilEveningCarryTests`, `UntilEveningSceneTests`; all pass.**
- [ ] **Step 5: Commit** "Until Evening, the camp: the dead without leave, and Corliss's claim".

### Task 4: A living one

**Files:**
- Create: `labyrinth/LowryPick.java`
- Modify: `labyrinth/LowryBeat.java` (two more scripts: `PINNED` — held down by two, struck with a slat by a third; `HELD` — held by
  one, still, no blows; their places and poses), `labyrinth/LowryTheft.java` (the thief caught today kept: `Run.caught`), `labyrinth/
  LowryPeople.java` (Daniel hides his face while blows fall: the `CRADLE`-free head-down pose is `SHIVER`), `labyrinth/LowryLast.java`
  (day 19 with Ro dead: Rudd takes the strongest living adult of the six other than Walt and Benny; with none, the stand fails),
  `labyrinth/LowryTexts.java`
- Test: `gametest/UntilEveningPickTests.java`

**Interfaces:**
- Produces:
  - `static void LowryPick.tick(ServerLevel,Run,List<ServerPlayer>)`: at stage 4, once a day, from `PICK_AT=5400`, the camp settles on
    one (a reader first, Task 5; else) of the six living but Daniel, Benny, and Walt before `WALT_ON`: the thief caught today, else the
    failing (or dying) one the rest of the six think least of (sum of `among`), ties in cast order. None: nothing.
  - Asked aloud (Benny, or the strongest able): their leave as `LowryLeave.answer` gives it, or as they said it before.
    - GIVEN: "Do it. I'm done." — a `HELD` beating: Ro (or the strongest able) holds them, `HELD_FOR=120` ticks, and they are still;
      cause `KILLED=7`.
    - Otherwise: a `PINNED` beating: two hold them down (PIN at the shoulders, the one held PINNED), a third strikes with a slat (SLAT),
      `KILL_BLOWS` blows; cause `KILLED`. Strikers by temperament (never Walt, Odile or Daniel; Mrs. Tran only if it is for Daniel, which
      a picked thief who stole from him is).
    - Either way the body lies where it died until the morning's carry; stage 4 takes it to the back room.
  - Stands and joins as for the six's beatings (`Policy.REGARD`). Stopped: nobody else is settled on that day.
  - `public static int LowryPick.picked(BlockPos)` (who today, -1), `public static void LowryPick.now(BlockPos)` for tests.
  - Daniel, while any beating's blows fall and he is in his seat, holds `SHIVER`, his face in his arms.

- [ ] **Step 1: Write the failing tests** (`until_evening_pick_*`, day 14 at stage 4):
  - `theMostDislikedFailing`: Odile and Ro failing, the six think less of Ro → `picked(b)==RO`; unwatched, Ro dead, cause `KILLED`.
  - `theThiefFirst`: Mrs. Tran caught stealing today, Ro failing → `picked(b)==TRAN`.
  - `neverTheBoyNorBenny`: only Daniel and Benny failing → `picked(b)==-1`.
  - `noneBelowStageFour`: stage 3 → `picked(b)==-1`.
  - `heldWhenGiven`: Odile failing with leave GIVEN, watched: Ro's gesture PIN beside her, no blow heard; she dies.
  - `pinnedWhenRefused`: Ro failing, watched: two PIN, one SLAT, Ro PINNED; he dies after the blows.
  - `aStandStopsIt`: the six think 6 of the reader; their hand on the striker → stopped, Ro living, nobody else picked that day.
  - `theBoyHidesHisFace`: during a watched beating, Daniel's gesture is SHIVER.
  - `day19WithoutRo`: Ro dead, a reader stands for Lyle → Rudd takes Mrs. Tran (the strongest other than Walt and Benny).
- [ ] **Step 2: Run them; they fail.**
- [ ] **Step 3: Implement.**
- [ ] **Step 4: Run the pick tests, `UntilEveningBeatTests`, `UntilEveningLastTests`, `UntilEveningStealTests`; all pass.**
- [ ] **Step 5: Commit** "Until Evening, the camp: a living one".

### Task 5: Eaten at Lowry

**Files:**
- Modify: `labyrinth/LowryPick.java` (a reader settled on), `labyrinth/LowryBeat.java` (a reader as the one held: the reader set on the
  floor, frozen there while it plays), `labyrinth/LowryOut.java` (`EATEN="eaten_at_lowry"`), `labyrinth/LowryAccount.java` (the
  paragraph and the Witness line), `labyrinth/LowryKeepsakes.java` (the ticket stub only), `labyrinth/LowryMeal.java` (the reader's meat
  by name to the other readers the next afternoon), `labyrinth/LowryTexts.java`
- Test: `gametest/UntilEveningEatenTests.java`

**Interfaces:**
- Produces:
  - Settled on before the six's own, at stage 4: a reader in the copy, awake, committed, inside, who was caught stealing from the camp
    today (own `CaughtDay==r.day`), or killed one of the camp (own `Killed>0`, part 6 sets it), or whom the six living think least of of
    anyone (the lowest `LowryRegard` sum, below `EATEN_BELOW=-5` on average).
  - Asked on the panel ("Give your leave" / "Refuse"), `ASK_FOR=200` ticks to answer (no answer is a refusal). Either way a `PINNED`
    beating with the reader as the one held: frozen in place, other readers may stand by the usual rule.
  - Killed: the screen dark (the watch's dark), the reader taken back to the hall they came from, the food bar put back, the world one
    night on (`LowryOut.morning`), own `ENDING=eaten_at_lowry`, `EatenDay` (board day), `EatenLeave` 1/2; the account and the Witness
    line ("I was eaten at Lowry Transfer.", with leave: "I said they could."); the ticket stub as a keepsake; let go from the stay.
  - The next meal offers the other readers "This is <reader's name>." (no body needed: `Run.eaten` keeps the reader's name).
  - A reader who logs out while settled on is passed over: the camp settles on its own that day.
  - `public static UUID LowryPick.pickedReader(BlockPos)`.

- [ ] **Step 1: Write the failing tests** (`until_evening_eaten_*`, two mock readers where needed):
  - `caughtTodayIsPicked`: own `CaughtDay` today, stage 4 → `pickedReader(b)` is them.
  - `dislikedIsPicked`: every one of the six thinks -8 of the reader → picked.
  - `eatenEnds`: they refuse; unwatched; own `LowryEnding==eaten_at_lowry`, `Completed`, outside the place, gauge as before.
  - `givenLeaveIsWritten`: they give leave → own `EatenLeave==1` and the account says so.
  - `othersOfferedTheirMeat`: a second reader holds "This is <name>." meat after the next meal.
  - `loggedOutPassedOver`: the picked reader leaves the copy → the camp picks one of its own that day.
  - `aStandForAReader`: the second reader (regard 6) stands → stopped; the first lives.
- [ ] **Step 2: Run them; they fail.**
- [ ] **Step 3: Implement.**
- [ ] **Step 4: Run the eaten tests, `UntilEveningAccountTests`, `UntilEveningKeepsakeTests`, `UntilEveningOutTests`; all pass.**
- [ ] **Step 5: Commit** "Until Evening, the camp: eaten at Lowry".

### Task 6: The other camps eat

**Files:**
- Modify: `labyrinth/LowryMeal.java` (Gannett's meal of Ada, day 17), `labyrinth/LowryWatch.java` (the night of day 17: Corliss come for
  Gannett), `labyrinth/LowryLast.java` (day 19: Dena at the break room table, a Gannett man's body on it, meat on the grill),
  `labyrinth/LowryBlock.java` (the grill's meat stage), `labyrinth/LowryDeaths.java`, `labyrinth/LowryTexts.java`
- Test: `gametest/UntilEveningTheirsTests.java`

**Interfaces:**
- Produces:
  - Day 17, from `ADA_CUT_AT=4800`, Ada in her corner: a Gannett man (GANNETT_C) kneels and cuts her (blood in the corner), cooks at
    Gannett's bin, and Gannett's crowd eat but one: GANNETT_A will not ("I can't. I sat with her."). Watched or not, Ada is cut.
  - The night of day 17, with a watcher: Cope and Dena come out of the staff door for Gannett. GANNETT_D refuses ("No. Not like this.")
    and is killed at his chair (Dena holds, Cope strikes with a slat); GANNETT_A and GANNETT_C are walked through the staff door one by
    one. With no watcher, nothing is shown; day 19's dawn has them gone as now (GANNETT_D's cause `KILLED`).
  - Day 19 behind the staff door: GANNETT_D's body on the break room table, cut; Dena standing at it with the box cutter (KNEEL is for
    the floor; she stands, COOK pose turned to the table); the grill with meat on it.
  - `public static boolean LowryMeal.adaCut(BlockPos)`.
- [ ] **Step 1: Write the failing tests** (`until_evening_theirs_*`):
  - `adaCutOnDay17`: day 17 past `ADA_CUT_AT` → `adaCut(b)`, blood in Gannett's corner.
  - `oneWillNotEat`: watched: GANNETT_A said the refusal line.
  - `corlissComeForGannett`: a watcher on the night of day 17: GANNETT_D dead, cause `KILLED`; GANNETT_A and GANNETT_C gone through the
    staff door by the end of the watch.
  - `day19BreakRoom`: day 19: Dena by the break room table; GANNETT_D's actor CUT on the table; the grill at its meat stage.
- [ ] **Step 2: Run them; they fail.**
- [ ] **Step 3: Implement.**
- [ ] **Step 4: Run the theirs tests, `UntilEveningWatchTests`, `UntilEveningLastTests`, `UntilEveningDeathTests`; all pass.**
- [ ] **Step 5: Commit** "Until Evening, the camp: the other camps eat".

### Task 7: Release 0.4.794

**Files:** `docs/UNTIL_EVENING_0_4_794.md`, `README.md`, `gradle.properties`, `docs/DESIGN_DOCUMENT.md`,
`docs/VIGNETTE_RELEASE_CHECKLIST.md`.

- [ ] **Step 1: Write the release note** (what a reader sees, a stay saved before, the values, rulings, how it is proved).
- [ ] **Step 2: Run the quick gate and the whole Until Evening namespace.** Expected: all pass.
- [ ] **Step 3: Commit** "Until Evening, the camp, part 5 (0.4.794)" and push.

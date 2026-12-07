# Until Evening, the camp, part 10: the account, more than one reader, and the docs — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** The account says everything the spec keeps for it. The camp works the same with one reader or several, readers can rob
each other, and the camp's ten parts are written up.

**Architecture:** `LowryAccount` is still the one writer. It reads the reader's own record, and `facts` copies into the record what
only the stay knows. The new stay facts live on the `Run` and are saved with it:
- who carried each of the six, recorded where a scene is queued;
- the queue of readers to be eaten.

The new per-reader facts are record keys, added to `UntilEvening.STAY`:
- the stands;
- the readers robbed;
- what was read;
- the cards.

One new class, `LowryReaders`, holds robbing between readers.

**Tech Stack:** Java 21, NeoForge 21.1 (Minecraft 1.21.1), GameTest.

**Spec:** `docs/superpowers/specs/2026-12-07-until-evening-the-camp-design.md`. The sections this plan works from:
- "Endings" ("Kept for the account");
- "More than one reader";
- builder's calls 10 and 11;
- "How it would be built", part 10.

## Global Constraints

- The story is in copyright: its shape only, no sentence of it. Every line is new. Nothing sexual.
- Plain words, American spelling, the house style. The account draws no conclusion and never says how the reader felt.
- Version 0.4.799; protocol stays 231 (no new payload).
- Multiplayer: everything works with one reader or several, with readers logging out and coming back.
- New per-stay record keys go into `UntilEvening.STAY`.
- A stay saved before 0.4.799 loads. Its account prints what it has, with no blank names, no "null", and no line it cannot back.

## Review Focus

1. **A reader robbed by two readers the same night, or robbed again by the same one.** One theft per robber, per reader, per
   waking day. Task 5's `oncePerDay` pins it.
2. **The reader Walt asked logs out before answering, or says "I can't".** Walt can ask another reader. A late answer from the
   first, after someone else said yes, does nothing. Task 5's `waltAsksAnother` pins it.
3. **Two readers eaten on days in a row, before the first one's meal.** Both meals come, in the order they died. Each is offered
   by name. Task 2's `twoReadersEatenBothMeals` pins it.
4. **A stay saved before 0.4.799.** Its record has no `CarriedBy`, `Stands`, `EatenGave` or `StoodLyle`. The account still prints
   cleanly. An old `Stood` no longer prints the Lyle line; see the ruling in Task 3. Task 1's `anOldRecordStillReads` pins it.
5. **A death in the days the board skips, carried with nobody watching.** The account still names who carried the body, and
   where. Task 1's `carriedUnwatched` pins it.

---

### Task 1: The dead: how, who carried them, and where

**Files:**
- Modify:
  - `labyrinth/UntilEvening.java`: `Run.carriedBy`, saved as "CarriedBy";
  - `labyrinth/LowryScenes.java`: `queue` records the bearers;
  - `labyrinth/LowryAccount.java`: `camp`, `day19`, and a new `others`.
- Test: `gametest/UntilEveningAccountTests.java`.

**Interfaces:**
- Produces:
  - `Run.carriedBy`: `Map<Integer,int[]>`, keyed by body, holding `{kind ordinal, a, b}` with -1 for none. It is set by
    `LowryScenes.queue(Run,Scene)` for `CARRY`, `DRAG` and `CRADLE`.
  - `LowryAccount.camp(Run)`: each gone person's array grows to `{day, cause, stilled, where}`. `where` is `r.lies[w]&3` for the
    six, and `LowryScenes.placeOf` for the others. It also writes `"<w>Bearers"`, an int array `{kind, a, b}`, when carried.
  - `LowryAccount.OTHERS`: `{GANNETT_B, GIL, ADA}`, written into "Camp" the same way.

- [ ] **Step 1: Write the failing tests** in `UntilEveningAccountTests`:
  - `whoCarriedThem` (pure): a record where Odile starved on day index 5, at `OUT`, with bearers `CARRY` Benny and Ro. The account
    says "Benny and Ro carried Odile out to the cut."
    - `DRAG` by Ro: "Ro dragged Odile out to the cut."
    - `WASHROOM`: "to the back room".
    - `BREAK`: "through the staff door".
    - `SEAT`, never carried: "Nobody moved Odile."
  - `carriedUnwatched`:
    - Set-up: a stay with no reader in sight; Odile dies; `LowryCarry.morning` queues her carry; the scene plays unwatched.
    - `LowryAccount.camp(base)` has `"<ODILE>Bearers"`, and its kind is `CARRY`.
  - `theOtherCampsDead` (pure): Gil, gone on day index 6 of `BEATEN`. The account says "Gil" and "through the staff door".
    Ruth, gone, says "out to the cut".
  - `anOldRecordStillReads` (pure): a Camp tag with three-int arrays only, no bearers. The account has the death line, no
    "null", and no "carried".
- [ ] **Step 2: Run them.** Expected: compile errors, then failures.
- [ ] **Step 3: Implement.**
  - `queue` records the bearers.
  - `camp` copies the place and the bearers.
  - `day19` adds a carry sentence after each death of the six. The sentence comes from the scene's kind, the bearers' names and
    the place:
    - `OUT`: "out to the cut";
    - `WASHROOM`: "to the back room";
    - `BREAK`: "through the staff door";
    - `SEAT`: "Nobody moved <n>."
    - None is written for `TAKEN`. None is written for Walt when the reader had the plate (the plate's line says it).
  - A new `others` paragraph, after day 19's, gives each of the other camps' named dead. It uses the same cause words and
    `placeOf`'s place, carried "by their people".
- [ ] **Step 4: Run** the account tests, `UntilEveningCarryTests` and `UntilEveningScenesTests` (or whichever classes test
  `LowryCarry` and `LowryScenes`; find them with grep). Expected: all pass.
- [ ] **Step 5: Commit** "Until Evening, the camp: the account says who carried the dead, and where".

### Task 2: The eaten, and by whose leave

**Files:**
- Modify:
  - `labyrinth/UntilEvening.java`: `Run.eatenQueue` replaces `eatenName`, `eatenOn` and `eatenGave`.
  - `labyrinth/LowryPick.java`:
    - queues the reader eaten;
    - writes others' `EatenGave`;
    - saves "EatenQueue";
    - reads the old "EatenName".
  - `labyrinth/LowryMeal.java`:
    - the meal takes the queue's head;
    - `ate` and `refused` keep `AteReaders` and `RefusedReaders` by name.
  - `labyrinth/LowryAccount.java`: `facts`, `day19` and the readers' lines.
- Test:
  - `gametest/UntilEveningAccountTests.java`;
  - `gametest/UntilEveningEatenTests.java`.

**Interfaces:**
- Produces:
  - `record LowryPick.Eaten(String name,int on,boolean gave)`;
  - `Run.eatenQueue`: an `ArrayDeque<Eaten>`;
  - `LowryPick.queueEaten(BlockPos,String,int,boolean)`, for tests;
  - `LowryMeal.nextReader(BlockPos) -> @Nullable String`: the name whose meal comes next;
  - the record keys `EatenGave` (name → 1 gave, 2 refused), `AteReaders` (name → 1) and `RefusedReaders` (name → 1);
  - in "Camp", `"<w>Leave"` (`r.leaves[w]`) and `"<w>Used"` (`r.used[w]`) for the six.

- [ ] **Step 1: Write the failing tests:**
  - `eatenByLeave` (pure): Odile is gone and used, with leave `GIVEN`, and the record has `AteOf` with Odile's bit.
    - The account says "The camp cut Odile in the back room and ate." and "Odile had given leave." and "I ate of Odile."
    - With `REFUSED`: "Odile had refused."
    - With `NONE`: "Odile had never said."
    - With `RefusedOf`: "I would not eat of Odile."
  - `readersEatenByName` (pure): `Eaten` holds Ann on day 15 and Bo on day 16. `EatenGave` has Ann 1 and Bo 2. `AteReaders`
    has Ann.
    - The account says "Ann had given leave." and "Bo had refused."
    - It says "I ate of Ann." and nothing of eating Bo.
    - An old record with only `AteReader` 1 still says "I ate mine."
  - `twoReadersEatenBothMeals` (`UntilEveningEatenTests`):
    - `queueEaten(base,"Ann",day,true)`, then the next day `queueEaten(base,"Bo",day+1,false)`.
    - `nextReader` is Ann. After her meal it is Bo.
    - A save and a load keep the queue.
- [ ] **Step 2: Run them.** Expected: compile errors, then failures.
- [ ] **Step 3: Implement.**
  - Replace the three singletons with the queue. `LowryMeal.gave(r,READER)` reads the meal's own reader leave (`Meal.readerSaidNo`).
  - `LowryPick.eaten` writes every other reader's `EatenGave`.
  - In the account:
    - after each of the six's death line with `Used>0`, it says where they were cut, their leave, and the reader's part;
    - Walt is left to the plate's line;
    - the readers' line gives each reader's leave, and whether this reader ate of them, by name.
- [ ] **Step 4: Run** the account, eaten and meal tests (`UntilEveningMealTests` or wherever `LowryMeal` is tested). Expected: all
  pass.
- [ ] **Step 5: Commit** "Until Evening, the camp: the account says who was eaten, and by whose leave".

### Task 3: The stands and the joinings

**Files:**
- Modify:
  - `labyrinth/LowryBeat.java`: `hand` writes `Stands`, once per beating per reader;
  - `labyrinth/LowryLast.java`: `decide` writes `StoodLyle`, not `Stood`;
  - `labyrinth/LowryLeave.java`: `AskedOf`;
  - `labyrinth/LowryAccount.java`;
  - `labyrinth/UntilEvening.java`: STAY.
- Test: `gametest/UntilEveningAccountTests.java`, `gametest/UntilEveningBeatTests.java` (or the class that tests `LowryBeat.hand`).

**Interfaces:**
- Produces:
  - `Stands`: a list of `{Day (board), Who (name), Did (1 joined, 2 stood), Kill (0/1), Held (0/1), Script (0, SUMNER)}`. Gil's
    beating (script `GIL`) is not written; `Beating` already tells it.
  - `StoodLyle`: 1.
  - `AskedOf`: a mask of the six.
  - `Beating.recorded`: a transient `Set<UUID>`, so a reader joining with several blows is written once.

- [ ] **Step 1: Write the failing tests:**
  - `aStandForGilIsNotTheLylesLine` (pure): `Stood` 1, `StandBy` 2, no `StoodLyle`. The account does not say "When Rudd came out
    for Lyle, I stood". With `StoodLyle` 1 and `StandBy` 1, it does.
  - `standsAndJoinings` (pure). `Stands` holds three entries; the account says each, in order:
    - day 9, Ro, joined: "On day 9 the camp set on Ro, and I joined in."
    - day 11, Mrs. Tran, stood, held: "I stood in front of them, and they stopped."
    - day 12, kill, stood, not held: "to kill", then "They beat me down and went on."
  - `oneJoinOneEntry` (`LowryBeat`): a reader's three blows on one beating leave one `Stands` entry.
  - `theOtherStands` (pure):
    - `StoodCorliss` 1: "When Corliss's people came for our dead, I stood in front of them, and was knocked down."
    - `Objected` 1: "I spoke against it."
    - `AskedOf` with Odile's bit: "I asked Odile for leave."
- [ ] **Step 2: Run them.** Expected: failures.
- [ ] **Step 3: Implement.** Ruling, to ledger: a stay saved before 0.4.799 and still running between the stand on day 19 and the
  bus out loses its Lyle line. That window is a minute or two of one day, and the old key cannot tell Gil's stand from Lyle's.
- [ ] **Step 4: Run** the account tests and the beating, last-day and leave tests. Expected: all pass.
- [ ] **Step 5: Commit** "Until Evening, the camp: the account gives the stands and the joinings".

### Task 4: The letter, what was read, and the cards

**Files:**
- Modify: `labyrinth/LowryAccount.java` (`facts`: `LetterOut`; new paragraphs).
- Test: `gametest/UntilEveningAccountTests.java`.

**Interfaces:**
- Consumes:
  - `LowryReading.TITLES`, and the bits `LETTER`, `LIST`, `COUNT` and `book(t)`;
  - from `LowryCards`, the `Hands` entries `{Who, Day, Kind, Out}`, and `PackFrom`, `CalledRo`, `RoRefused` and `RuddBox`.
- Produces: `LetterOut`: 1 when a letter of this stay is in the reader's inventory at their exit.

- [ ] **Step 1: Write the failing tests** (all pure):
  - `theLetterAsItWent`:
    - `Letter` 1 with `LetterOut`: "and I said I would see it got to her."
    - `Letter` 1 without it, not burned: "I did not have it when I left."
    - `Letter` 2: "While Walt slept I took the letter from his lap." Nothing says he gave it.
  - `whatIRead`: `Read` = `LETTER|LIST|book(0)`. The account says "I read" with "Walt's letter", "the passenger list" and
    "Dust at Little Bend". With `Read` 0, there is no "I read".
  - `theCards`:
    - `Hands` holds Ro WIN, Ro LOSE with `COAT`, and Rudd POST with `QUARTER`. The account says "with Ro", "with Rudd", "won one",
      "lost two", "a coat" and "a quarter".
    - `PackFrom` "Ro": "Ro's pack of cards".
    - `CalledRo` 3 with `RoRefused` 3: "I called Ro on his dealing" and "He hit me."
    - `RuddBox` 1: "gave it up". `RuddBox` 2: "would not give it up". `RuddBox` 3: "still owed it".
- [ ] **Step 2: Run them.** Expected: failures.
- [ ] **Step 3: Implement**, in the house style.
- [ ] **Step 4: Run** the account tests, `UntilEveningCardsTests` and `UntilEveningReadingTests`. Expected: all pass.
- [ ] **Step 5: Commit** "Until Evening, the camp: the account gives the letter, what was read, and the cards".

### Task 5: More than one reader

**Files:**
- Create: `labyrinth/LowryReaders.java`, for robbing between readers.
- Modify:
  - `labyrinth/LowryLetter.java`: Walt asks another;
  - `labyrinth/LowryTexts.java`: the line the camp says to the reader robbed;
  - `labyrinth/LowryAccount.java`;
  - `labyrinth/UntilEvening.java`: STAY.
- Test: `gametest/UntilEveningReadersTests.java`, new, in the namespace `_until_evening`, with `@PrefixGameTestTemplate(false)`.

**Interfaces:**
- Produces:
  - `LowryReaders.ours(ItemStack,long run) -> boolean`: Lowry's own things, which are the only things one reader can take from
    another (builder's call 10):
    - the letter, the count, the plate, the meat and a paperback;
    - a quarter, the cigarettes, and a coat carried (not worn);
    - the terminal's food, and anything lent in this run.
  - `LowryReaders.dozing(UntilEvening.Run,ServerPlayer) -> boolean`: asleep, or down from blows (`r.readerDown`).
  - `LowryReaders.rob(ServerPlayer p,ServerPlayer q,UntilEvening.Run r) -> boolean`. It is driven by a crouching empty-handed
    use on q (`PlayerInteractEvent.EntityInteract`, server side, main hand).
    - Both readers must be committed to the same stay, and q dozing.
    - Seen by nobody, p takes one of the first thing in this order: letter, count, plate, meat, paperback, quarter, cigarettes,
      coat, food. p's own `RobbedReaders` gets `{Day, Name, Thing}`. A letter makes p `r.letter`, and p's `Letter` becomes 3 if it
      was 0.
    - Seen, the branches are those of `LowryLetter.fromLap`, and nothing is taken. Seen by one of the six, that person says
      `LowryTexts.SAW_POCKETS` to q, and q's own `RobbedBy` gets `{Day, Name, Seer}`.
    - Once per robber, per reader, per waking day: a second try that day does nothing.
  - `LowryLetter.ask`: the lock on `r.letterTo` holds only while that reader is online, inside, and on Walt's panel. A reader who
    said "I can't" is in the transient `r.letterNo`, and Walt does not ask them again.

- [ ] **Step 1: Write the failing tests:**
  - `robbingADozingReader`: two mock readers in one stay, q asleep and nobody else near, q carrying a quarter and a book brought
    in.
    - `rob` takes the quarter; the book stays.
    - p's `RobbedReaders` has q's name.
    - q gets no message.
  - `onlyLowrysThings`: q carries only a written book brought in. Nothing is taken.
  - `awakeIsNotRobbed`: q awake. Nothing is taken.
  - `seenByTheCamp`: Ro awake and facing p. p is caught (`Caught`), nothing is taken, and q's `RobbedBy` names p.
  - `oncePerDay`: a second `rob` the same day takes nothing. The next day it takes again.
  - `theLetterChangesHands`: q holds Walt's letter. p robs it; `r.letter` is p, and p's `Letter` is 3.
  - `waltAsksAnother`: reader A is asked on day 17 and answers "I can't"; reader B's hand on Walt is asked. A third case: A is
    asked and removed from the player list without answering; B is asked.
  - `robbedLines` (pure):
    - `RobbedReaders` gives "I went through Bo's pockets while they slept, and took a quarter."
    - `RobbedBy` gives "Ro told me Ann had been in my pockets while I slept."
- [ ] **Step 2: Run them.** Expected: compile errors, then failures.
- [ ] **Step 3: Implement.**
- [ ] **Step 4: Run** the new class, `UntilEveningRobTests`, `UntilEveningLetterTests` (or wherever `LowryLetter.ask` is tested),
  and the account tests. Expected: all pass.
- [ ] **Step 5: Commit** "Until Evening, the camp: readers rob each other, and Walt asks another".

### Task 6: Witness, keepsakes, the docs, and release 0.4.799

**Files:**
- Modify:
  - `labyrinth/WitnessAccount.java`: the stale comment that "walking the cut resolves nothing";
  - `gradle.properties`;
  - `README.md`;
  - `docs/DESIGN_DOCUMENT.md`;
  - `docs/VIGNETTE_RELEASE_CHECKLIST.md`.
- Create: `docs/UNTIL_EVENING_0_4_799.md`.
- Test: `gametest/UntilEveningReadingTests.java`.

- [ ] **Step 1: Write the failing test:** `theLetterOpensAtHome`. A finished letter made in a stay and used in the House opens a
  lectern menu, and records nothing. It passes already if part 9 holds; it pins the spec's "The keepsake can be read back in the
  House".
- [ ] **Step 2: The release note,** in the house's form, with the final review of part 9. It closes with "The camp, all ten
  parts": each of the owner's asks for Whitefall in their own words, and where in the camp it is met.
  - Version 0.4.799; protocol 231.
  - Put the README, DESIGN_DOCUMENT and checklist entries above 0.4.798's.
- [ ] **Step 3: Run the release gate.** Expected: `GATE-OK`.
- [ ] **Step 4: Commit** "Until Evening, the camp, part 10 (0.4.799)" and push.

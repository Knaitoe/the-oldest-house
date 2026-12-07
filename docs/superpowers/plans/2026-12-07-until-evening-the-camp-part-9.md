# Until Evening, the camp, part 9: reading — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Walt's letter, the paperbacks, the passenger list and the camp's count can be read, each in the House's book view.

**Architecture:** One new class, `LowryReading`, holds every paper's words and builds its pages. Papers a reader holds are items
with `WRITTEN_BOOK_CONTENT`, opened in hand with `NativeItemReader` (the lectern view the House already uses for held papers). The
passenger list is a fixture: the vignette's first paper, opened by `LiteraryVignettes.open` as now, but written fresh each time it is
opened while a stay runs, so the dead are crossed off as they go. What a reader read in a stay is kept in their record for part 10's
account.

**Tech Stack:** Java 21, NeoForge 21.1 (Minecraft 1.21.1), GameTest.

**Spec:** `docs/superpowers/specs/2026-12-07-until-evening-the-camp-design.md`, "Reading" and "More than one reader" ("Every paper
... is one real item, read by whoever holds it. The passenger list on the office desk is a fixture, read by any reader who uses it.").

## Global Constraints

- The story is in copyright: its shape only, no sentence of it. Every paper's words are new. Nothing sexual.
- Plain words, American spelling, the house style. A title is at most 32 characters (the vanilla book limit).
- Version 0.4.798; protocol stays 231 (no new payload).
- Multiplayer: every paper is one item read by whoever holds it; the list is read by any reader who uses it.
- New per-stay record keys go into `UntilEvening.STAY`.

## Review Focus

1. **A paper read outside the stay** (the letter in the House, a paperback after the bus out). It opens as it was; nothing is recorded
   to a stay that is not running. Task 1's `readOutsideRecordsNothing` pins it.
2. **The list opened by two readers, a death between.** Each sees the dead of the moment, not the copy cached at their first look.
   Task 3's `theListIsWrittenFresh` pins it.
3. **The letter taken, then day 17.** Walt does not ask for a letter he no longer has; the one who took it holds what he had written by
   then. Task 2's `takenFromHisLap` pins it.
4. **A paperback burned.** Gone, as any fuel; nothing else refers to it. Covered by the fire's own tests; no new test.
5. **A stay saved before 0.4.798.** Nobody has read anything; the shelf's paperbacks are dealt from the first title. Task 1's
   `anOldStayHasReadNothing` pins it.

---

### Task 1: The paperbacks, and reading in hand

**Files:**
- Create: `labyrinth/LowryReading.java`, `labyrinth/LowryPaper.java` (the item class for every held paper: paperbacks and the letter)
- Modify: `labyrinth/LowryRegistry.java` (PAPERBACK and LETTER become `LowryPaper`), `labyrinth/LowryStaff.java` (the shelf deals the
  titles in order), `labyrinth/LowryPockets.java` (Ada, Benny and the first of Corliss's crowd carry paperbacks), `labyrinth/LowryTrade.java`
  (Lyle's paperback is the western), `labyrinth/LowryCount.java` (opens with `NativeItemReader`), `labyrinth/UntilEvening.java` (STAY)
- Test: `gametest/UntilEveningReadingTests.java` (namespace `_until_evening`), `gametest/UntilEveningRobTests.java` (pockets)

**Interfaces:**
- Produces: `LowryReading.paperback(int title, String inside) -> ItemStack`; `LowryReading.TITLES` (six: WESTERN, NURSE, SPY, BIRDS,
  CROSSWORDS, HYMNS, in that order); `LowryReading.title(ItemStack) -> int` (-1 for none); `LowryReading.read(ServerPlayer, int bit)`
  (records own `Read` |= bit while the reader is inside the stay); bits `LETTER=1`, `LIST=2`, `COUNT=4`, `BOOK=8<<title`.
- `LowryPaper.use` opens any held paper with `NativeItemReader.open` and calls `LowryReading.read` with its bit.

- [ ] **Step 1: Write the failing tests** in `UntilEveningReadingTests`:
  - `sixOnTheShelf`: six hands on the break room's shelf give six paperbacks, titles 0 to 5 in order, each with a name inside its cover
    (the first page names an owner); a seventh says the shelf is empty.
  - `oneInEachCamp`: `LowryPockets.pocket(ADA)` is the hymns, "Ada" inside; `pocket(BENNY)` the crosswords, half done; `pocket(CORLISS_A)`
    the nurse romance; Lyle's traded paperback the western.
  - `aPaperbackReads`: a reader inside the stay uses a paperback: a lectern menu opens on it, and own `Read` has its title's bit.
  - `theCountOpens`: `LowryCount.read` opens a lectern menu on the count (today `openItemGui` does nothing for it).
  - `readOutsideRecordsNothing`: a paperback used in the House opens and leaves the stay's record alone.
  - `anOldStayHasReadNothing`: `UntilEvening.stays("Read")` is true.
  - `thePapersAreShortAndNew`: every title is 32 characters or fewer, every page is 256 characters or fewer, and no page says
    "always lives".
  - In `UntilEveningRobTests.whatEachCarries`: Benny's pocket and the first of Corliss's crowd now paperbacks; Ada's the hymns.
- [ ] **Step 2: Run them.** Expected: compile errors for `LowryReading`, then failures once stubs exist.
- [ ] **Step 3: Implement.** The six books, a few pages each, in the house style:
  - a western;
  - a nurse romance, chaste;
  - a spy story;
  - a field guide to birds;
  - a book of crosswords, half done in pen (clues, some answered in capitals);
  - a book of hymns, verses of its own.

  Each has a name written inside its cover: on the shelf, people who left them; in the camps, Ada, Benny, and a Corliss passenger.
  `LowryThings.keep(PAPERBACK)` stays the plain one for old code paths; the shelf and pockets use `paperback`.
- [ ] **Step 4: Run** the new tests and `UntilEveningRobTests`, `UntilEveningTradeTests`, `UntilEveningCampTests`. Expected: all pass.
- [ ] **Step 5: Commit** "Until Evening, the camp: the paperbacks, and reading in hand".

### Task 2: Walt's letter

**Files:**
- Modify: `labyrinth/LowryReading.java` (the letter's parts), `labyrinth/LowryLetter.java` (the letter carries its pages),
  `labyrinth/LowryPockets.java` (the letter from his lap)
- Test: `gametest/UntilEveningReadingTests.java`, `gametest/UntilEveningRobTests.java` (`robbingADozingMan` takes the letter first)

**Interfaces:**
- Produces: `LowryReading.letter(int day, boolean finished, boolean boyGone) -> List<String>` (one part per waking board day up to
  `day`; at day 17 the last part, his leave and what he wants her told; unfinished, that part breaks off); `LowryLetter.letter(Run)`
  sets `WRITTEN_BOOK_CONTENT` from it, title "Letter", author "Walt".

- [ ] **Step 1: Write the failing tests:**
  - `theLetterByDay` (pure): day index 2 gives three parts; day 6 finished gives seven, the last with his leave; unfinished, the last
    part ends mid-line; with the boy gone, nothing in it asks anyone to feed him.
  - `waltGivesAReadableLetter`: on day 17, "I will" gives a letter with pages, opened in hand.
  - `takenFromHisLap`: day 10, Walt dozing and nobody looking, a stoop takes the letter (not lent: theirs), own `Letter` is 2, the pages
    run to day 10; on day 17 he does not ask; a second stoop takes his coat.
  - `robbingADozingMan` updated: the first stoop takes the letter, the second the coat.
- [ ] **Step 2: Run them.** Expected: fail (no pages; the stoop takes the coat).
- [ ] **Step 3: Implement.** Walt writes to his daughter a part a waking day: the bus, the snow, the others, the boy, what is said in the
  room as plainly as he would put it to her. The letter is in his lap while he holds it: a stoop on him dozing and unseen takes it, not
  lent; seen or awake, the stoop is caught as any theft. Once taken, `r.letter` is the taker.
- [ ] **Step 4: Run** the reading and rob tests and the letter's own (`UntilEveningLetterTests` or wherever `LowryLetter` is tested).
- [ ] **Step 5: Commit** "Until Evening, the camp: Walt's letter".

### Task 3: The passenger list

**Files:**
- Modify: `labyrinth/LowryReading.java` (the list), `labyrinth/LiteraryVignettes.java` (Until Evening's source opens fresh while a stay
  runs)
- Test: `gametest/UntilEveningReadingTests.java`

**Interfaces:**
- Produces: `LowryReading.list(MinecraftServer, UntilEvening.Run) -> ItemStack`: the dispatcher's pages as now, then each coach's
  passengers by camp, every name, the crowd named here only, the readers on Ashby's; the dead struck through; Lonnie "set down".

- [ ] **Step 1: Write the failing tests:**
  - `theListNamesEveryone`: the list holds each named person and the reader's own name.
  - `theDeadAreCrossedOff`: after Walt dies, his name is struck through and Odile's is not.
  - `theListIsWrittenFresh`: a hand on the office desk, Walt's death, a second hand: the second view shows him crossed off.
- [ ] **Step 2: Run them.** Expected: fail (the list has no names).
- [ ] **Step 3: Implement.** In `LiteraryVignettes.click`, for Until Evening with a stay running, drop the reader's cached
  `Original_Source` before opening, and open `LowryReading.list`. Outside a stay the cached first paper opens as now.
- [ ] **Step 4: Run** the reading tests and the source's (`UntilEveningTests` source and account tests).
- [ ] **Step 5: Commit** "Until Evening, the camp: the passenger list".

### Task 4: Release 0.4.798

**Files:** `gradle.properties`, `README.md`, `docs/DESIGN_DOCUMENT.md`, `docs/VIGNETTE_RELEASE_CHECKLIST.md`, `docs/UNTIL_EVENING_0_4_798.md`.

- [ ] **Step 1:** The release note in the house's form, with part 8's final review fixes. Version 0.4.798; protocol 231.
- [ ] **Step 2: Run the release gate.** Expected: `GATE-OK`.
- [ ] **Step 3: Commit** "Until Evening, the camp, part 9 (0.4.798)" and push.

# Hallway notes: The Solitary Hand and six short stories, implementation plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** The owner's new hallway notes: The Solitary Hand, seven pages found on the papers of an ordinary hall's side rooms, one per
hall, owed per reader with a rising chance. Six short stories among the hall papers, by form. Ten new hands.

**Architecture:** The new notes are a third list after the 125 originals and the 45 novel papers (`HallNotes`, `hall_notes.json`).
`HouseCorrespondence` gives the six stories a share of the ordinary choosing, and binds a Solitary page only when `SolitaryHand` has
dealt it to the reader in the hall they are in. `CorrespondenceTexts.pages` gains mixed hands and the Solitary column.
The hands come from `tools/generate_writing_fonts.py`.

**Tech Stack:** NeoForge 1.21.1 (Java 21), gametests; Python (PIL) asset tools.

**Spec:** `docs/superpowers/specs/2026-12-07-hallway-notes-design.md` (the owner's two documents of December 6, with the owner's four
answers).

## Global Constraints

- The texts are the owner's drafts, used word for word: lowercase throughout in the Solitary Hand, no page eight.
- No named hand (Will, Karen, Zampanò, Pelafina, Johnny) on a new note.
- Saved cursors keep their meaning: the 125 original positions and the 45 novel positions do not move.
- A note with no hand marker lays out exactly as before.
- No Witness credit and no gameplay effect from any new note.
- Multiplayer: everything is per reader; one paper can serve several readers.
- Protocol 226, for the new hands' fonts (no new block). Release 0.4.790.
- American spelling; they/them; plain words; never say how the reader feels.

## Review Focus

(Rewritten with Task 4, after the owner's change: the pages are on the side rooms' papers, not on a sheet of their own.)

1. **Two readers, one paper.** Each reads their own page, or their own ordinary note, and one reader's reading does not advance the
   other. Test: `twoReadersReadTheirOwnPages`.
2. **A page missed.** It waits for a later hall, and the count goes on rising. Test: `aMissedPageWaits`.
3. **The chain's end.** After page seven, nothing more is dealt, and the papers go back to their ordinary notes.
   Test: `pageSevenIsTheLast`.
4. **An older save.** A reader with cursors in the old catalogue still gets the same originals and novel papers.
   Test: `theOldPositionsKeepTheirMeaning`.
5. **The same hall twice.** A page is never dealt in the hall where the reader read the last. Test: `notInTheHallOfTheLastPage`.

---

### Task 1: The ten hands

**Files:**
- Modify: `tools/generate_writing_fonts.py`, `tools/verify_writing_fonts.py`, `tools/generate_correspondence.py`
- Create (generated): `assets/the_oldest_house/font/{solitary,formal,redpen,clerk,signature,reply1..reply5}.json` and
  `textures/font/*.png`; `data/the_oldest_house/correspondence/advances.json` (regenerated: the five old tables unchanged, ten new)
- Modify: `house/HouseWriting.java`
- Test: `gametest/HallNotesTests.java` (new)

**Interfaces:**
- Produces: `HouseWriting.WritingStyle.{SOLITARY,FORMAL,REDPEN,CLERK,SIGNATURE,REPLY1,REPLY2,REPLY3,REPLY4,REPLY5}`, each with its font
  `the_oldest_house:<name>`; `WritingStyle.color()` (`@Nullable Integer`, REDPEN `0xB3261E`); `HouseWriting.page` sets the color.

- [ ] **Step 1: Write the failing test** `everyNewHandIsMeasured`: for each of the ten styles, `CorrespondenceTexts.advance(style,'a')`
  is under 8 (a measured table, not the conservative bound) and `font()` names `the_oldest_house:<lowercase name>`;
  `advance(SOLITARY,' ')==7`, `advance(FORMAL,' ')==4`; `advance(SOLITARY,'o')==6` (the plain glyph's 5, set one pixel apart);
  `HouseWriting.page(REDPEN,"x")`'s style has color `0xB3261E`.
- [ ] **Step 2:** Run it: it fails to compile (no such styles).
- [ ] **Step 3: The hands.** In `make(name)`, each new hand gets its slant by row (half pixels), as the others do:
  `formal` 2 for rows 0–1 and 1 for rows 2–4; `redpen` 2 for rows 0–2; `clerk` 1 for rows 3–4; `signature` 3 for rows 0–1,
  2 for rows 2–3, 1 for row 4; `reply1` 1 for row 0; `reply2` 1 for rows 5–6; `reply3` 1 for rows 2–4; `reply4` 1 for even rows;
  `reply5` 2 for rows 0–3. `solitary` has no slant and every glyph is set two atlas pixels right (one pixel apart). Each hand gets a
  letter of its own: `formal` the looped `l` (`10/10/10/10/10/10/11`) and the round `a`; `redpen` and `reply2` the round `a`;
  `reply1` and `reply4` the closed `e` (`0000/0000/0110/1001/1110/1000/0110`); `clerk` and `reply3` the plain `l`. The space provider is
  `{' ':7.0}` for `solitary`, 4 for the rest. The verifier takes the ten new names and the per-hand space. `generate_correspondence.py`
  measures the ten new fonts too (space 7 for SOLITARY) and leaves `letters.json` byte for byte as it was.
- [ ] **Step 4:** Add the ten styles to `WritingStyle` with their fonts and `color()`; `page()` adds `withColor` when set.
- [ ] **Step 5:** Run `python3 tools/generate_writing_fonts.py && python3 tools/generate_correspondence.py && python3
  tools/verify_writing_fonts.py && git diff --stat -- src/main/resources/data/the_oldest_house/correspondence/letters.json`.
  Expected: PASS, and no change to `letters.json`. Render the specimen sheet (`--preview`) with the new hands and check it by eye.
- [ ] **Step 6:** Run `HallNotesTests#everyNewHandIsMeasured`. Expected: PASS.
- [ ] **Step 7: Commit** "Hallway notes: ten new hands".

### Task 2: Mixed hands and the Solitary column

**Files:** Modify `house/CorrespondenceTexts.java`. Test: `HallNotesTests`.

**Interfaces:**
- Consumes: Task 1's styles.
- Produces: in a note's text, `[[NAME]]` (a `WritingStyle` name) switches the hand until the next marker. The note's own style is the
  hand at the start, and sets the column: `CorrespondenceTexts.column(style)` is 72 for SOLITARY and 100 otherwise; `indent(style)`
  is three spaces for SOLITARY and none otherwise.

- [ ] **Step 1: Failing tests.**
  - `aPageMixesItsHands`: the book of a test note `"[[CHILD]]my house[[REDPEN]]See me.[[PLAIN]]Case: open."` (style CHILD) has, in its
    page's flattened runs, `my house` in the child font, `See me.` in the redpen font with color `0xB3261E`, and `Case: open.` with no
    font; no `[[` is left in the text.
  - `theSolitaryColumnIsNarrow`: a 400-character lowercase SOLITARY text gives lines that each begin with three spaces, and whose
    measured width without them is at most 72. A blank line between two steps survives.
  - `anUnmarkedNoteIsUnchanged`: for every original and novel note, the page text joined is the note's text with spaces and line
    breaks only moved (`replaceAll("\\s+"," ")` equal both ways), and no line is wider than 100.
- [ ] **Step 2:** Run them: the first two fail (the markers are printed; no indent).
- [ ] **Step 3:** In `pages(style,text,source)`, each glyph carries its hand; a marker sets the hand and prints nothing; widths use
  `advance(glyph.hand,cp)` and the space `advance(hand,' ')`; the line limit is `column(style)`; each row starts with `indent(style)`
  in the note's style; runs split where the hand or the erasure changes.
- [ ] **Step 4:** Run the three tests and the existing correspondence classes (`CorrespondenceTests`, `CollectedCorrespondenceTests`,
  `NovelCorrespondenceTests`). Expected: all PASS.
- [ ] **Step 5: Commit** "Hallway notes: a page in several hands, and the narrow column".

### Task 3: The six stories among the hall papers

**Files:**
- Create: `house/HallNotes.java`, `data/the_oldest_house/correspondence/hall_notes.json` (23 notes: the six stories' 16 and the
  Solitary Hand's 7)
- Modify: `house/HouseCorrespondence.java`, `house/CorrespondenceTexts.java` (`all()` adds `HallNotes.all()`)
- Test: `HallNotesTests`

**Interfaces:**
- Produces: `HallNotes.all()` (23, in the json's order), `HallNotes.stories()` (16), `HallNotes.solitary()` (7, installment order),
  `HallNotes.SOLITARY="HN_SOLITARY"`, `HallNotes.contains(id)` (`id.startsWith("HN_")`).
- `HouseCorrespondence`: `ORIGINAL_COUNT` is `originals().size()+` the legacy chapters (125), not computed from the end; the catalogue
  appends `HallNotes.all()` after the novel papers. `choose()` gives the stories reading 1 of every 4 (`ReadCount%4==1`), and puts
  them after the originals and before the novel papers when no original is eligible. They use their own cursor `HallCursor`.
  `eligible()` spaces a hall-note chain by 1 crossing, and never offers a Solitary page there.

- [ ] **Step 1: Failing tests.**
  - `theNoticesComeInOrderOnePerHall`: a reader at depth 0 with `ReadCount` 1 and every original read (the test marks them `Read`) opens
    a paper: `HN_N14`. They read it to the end, open again without crossing: not `HN_N15`. After one `crossed`: `HN_N15`.
  - `theLettersAreSignedInInk`: `HN_C1`'s book has "Dear Sir," in plain and "for the Claims Department" in the signature font.
  - `theWholesAreFoundWhole`: `HN_BOOK` is one book whose first page is the tag ("EVIDENCE"), and holds all four pieces, red on
    the first three pieces and not on the fourth. `HN_CARD`'s pages carry five reply fonts and end on the second "FOUND." in claw.
  - `theSolitaryPagesAreNeverOnAPaper`: with every other note read, opening papers never binds an `HN_SOL` note.
  - `theOldPositionsKeepTheirMeaning`: the catalogue's first 125 ids and the novel papers' 45 are where they were (the test keeps the
    list of the first and last ids of each run: `CorrespondenceTexts.originals().get(0)`, the legacy `R_poems_4` at 124, the first
    novel id at 125), and a reader with `Cursor` 7 is offered the original at index 7.
- [ ] **Step 2:** Run them: they fail (no `HallNotes`).
- [ ] **Step 3:** Write `hall_notes.json` from the owner's texts, as the spec's tables give them: ids, titles, authors, styles,
  chains, installments, depths and surfaces. Write `HallNotes`, which checks for exactly 23 distinct `HN_` ids, the chains' installments
  `0..n-1`, and no named style.
- [ ] **Step 4:** Change `HouseCorrespondence` as the Interfaces say; `finish()` moves `HallCursor` for a story and no cursor for a
  Solitary page.
- [ ] **Step 5:** Run `HallNotesTests` and the correspondence classes. Expected: PASS.
- [ ] **Step 6: Commit** "Hallway notes: the six short stories among the hall papers".

### Task 4: The Solitary Hand, on the side rooms' papers

The owner, while this task was being built: *"these should have just spawned in the side rooms"*, then, asked: **on the paper**. The
pinned sheet (its block, drawing, bare-wall search, take-down and protocol 226) was dropped before it was committed.

**Files:**
- Create: `house/SolitaryHand.java`
- Modify: `house/HouseCorrespondence.java` (`choose` returns a dealt page first; `finish` restarts the count and keeps the place;
  `save` package-private), `house/HouseExperience.java` (`arrived` calls `SolitaryHand.arrived`), `gametest/WritingTests.java` (the
  corpus counts take the hall notes)
- Test: `HallNotesTests`

**Interfaces:**
- `SolitaryHand.CERTAIN=4`; `static boolean ordinary(LabyrinthPlace)`; `static boolean owed(CompoundTag own)`;
  `static boolean due(CompoundTag own)`; `static Note page(CompoundTag own)`; `static void arrived(ServerPlayer,LabyrinthPlace)`.
- Saved per reader: `SolitaryWaited`, `SolitaryDue` (the crossing a page was dealt in), `SolitaryPlace`.

- [x] **Step 1: Failing tests:** `aPageIsDealtByTheFourthHall`, `aMissedPageWaits`, `twoReadersReadTheirOwnPages`,
  `aPageCanBeTaken`, `pageSevenIsTheLast`, `notInTheHallOfTheLastPage`; `theSolitaryPagesAreNeverOnAPaper` becomes
  `theSolitaryPagesComeOnlyWhenDealt`.
- [x] **Step 2:** Run them: they fail.
- [x] **Step 3:** `SolitaryHand` and the hooks.
- [x] **Step 4:** Run `HallNotesTests`, the correspondence classes, `MarginaliaTests` and `WritingTests`. Expected: PASS.
- [x] **Step 5: Commit** "Hallway notes: The Solitary Hand, on the side rooms' papers".

### Task 5: Release 0.4.790

**Files:** `docs/HALLWAY_NOTES_0_4_790.md` (new), `README.md`, `DESIGN_DOCUMENT.md`, `gradle.properties`.

- [ ] **Step 1:** The release note: what a reader finds, the hands, the rules, the saved keys, the values, the rulings, how it is
  proved. README's paragraph ("Previous: 0.4.789 was…"), DESIGN_DOCUMENT's entry, `mod_version=0.4.790`.
- [ ] **Step 2:** Run the quick gate (`quick_main.sh`), `HallNotesTests` and the correspondence and marginalia classes, and the font
  tools. Expected: all PASS.
- [ ] **Step 3: Commit** "Hallway notes (0.4.790)" and push. Protocol 226, for the new hands' fonts.

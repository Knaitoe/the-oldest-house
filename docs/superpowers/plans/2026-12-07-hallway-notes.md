# Hallway notes: The Solitary Hand and six short stories, implementation plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** The owner's new hallway notes: The Solitary Hand, seven pages on a sheet pinned to a bare hall wall, one per hall, owed per
reader with a rising chance. Six short stories among the hall papers, by form. Ten new hands.

**Architecture:** The new notes are a third list after the 125 originals and the 45 novel papers (`HallNotes`, `hall_notes.json`).
`HouseCorrespondence` gives the six stories a share of the ordinary choosing, and binds the Solitary pages only through the new sheet
(`PinnedPageBlock`, put up and taken down by `SolitaryHand`). `CorrespondenceTexts.pages` gains mixed hands and the Solitary column.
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
- Multiplayer: everything is per reader; one sheet can serve several readers.
- Protocol 226 (a new block). Release 0.4.790.
- American spelling; they/them; plain words; never say how the reader feels.

## Review Focus

1. **A sheet put up in view, or taken down in view.** A reader looking at a spot or a sheet must not see it appear or vanish. Tests:
   `aWatchedSpotIsPassedOver`, `aSheetComesDownUnseen`.
2. **Two readers, one sheet.** Each reads their own page off it, and one reader's reading does not advance the other.
   Test: `twoReadersReadTheirOwnPages`.
3. **The chain's end.** After page seven, nothing more is owed: no sheet goes up, and a sheet another reader finds shows page seven
   again. Test: `pageSevenIsTheLast`.
4. **An older save.** A reader with cursors in the old catalogue still gets the same originals and novel papers.
   Test: `theOldPositionsKeepTheirMeaning`.
5. **A hall with no bare wall.** No sheet goes up, nothing breaks, and the count keeps rising. Test: `aHallWithNoBareWallPutsNothingUp`.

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

### Task 4: The Solitary Hand, on a sheet of its own

**Files:**
- Create: `house/PinnedPageBlock.java`, `house/SolitaryHand.java`; `tools/draw_pinned_page.py` (texture, model, blockstate);
  `assets/.../blockstates/pinned_page.json`, `models/block/pinned_page.json`, `models/item/pinned_page.json`,
  `textures/block/pinned_page.png`
- Modify: `house/HouseBlocks.java` (block, codec, item), `lang/en_us.json` ("A Pinned Page"), `house/HouseMarginalia.java`
  (`NotebookMenu.solitary(id, reader, pos)`, right-click on the sheet), `house/HouseCorrespondence.java` (`bindSolitary`;
  `crossed` lets go of a reader's sheets; `finish` restarts the count), `house/HouseExperience.java` (`arrived` calls
  `SolitaryHand.arrived`), `TheOldestHouse.java` (the tick), the network protocol `"226"`
- Test: `HallNotesTests`

**Interfaces:**
- `PinnedPageBlock`: `HorizontalDirectionalBlock`, `FACING` out from the wall; shape a 10×10 sheet one pixel deep against the wall,
  4 to 14 pixels up; no collision; survives only against a sturdy wall face.
- `SolitaryHand.CERTAIN=4`; `static @Nullable BlockPos spot(ServerLevel,BlockPos base,LabyrinthPlace)` (the spec's bare-wall rule,
  picked by `place.id().hashCode()`); `static boolean owed(CompoundTag own)`; `static void arrived(ServerPlayer,LabyrinthPlace)`;
  `static void tick(MinecraftServer)` (every 20 ticks); `static void release(ServerPlayer)`, called from `crossed`.
- `HouseCorrespondence.bindSolitary(ServerPlayer,BlockPos)` → `Encounter`, keyed `solitary:<pos>:<step>`.

- [ ] **Step 1: Failing tests** (a hall built with `LabyrinthHalls.build` in the House level, `STRAIGHT_HALL`):
  - `pageOneIsPutUpByTheFourthHall`: four arrivals in a row; by the fourth there is one sheet in the hall, at `spot()`, facing out from
    a whole wall, its cell the second up from the floor, nothing within two blocks along the wall or out from it.
  - `theSheetReadsTheReadersNextPage`: reading it binds `HN_SOL1`; read to the end, `Next` is 1, and opening it again in the same
    crossing shows `HN_SOL1`; after one more arrival (in another hall), page two is owed and the roll starts again at one in four.
  - `aMissedPageWaits`: not read, the next arrival still owes `HN_SOL1`, and the count goes on (certain by the fourth hall).
  - `twoReadersReadTheirOwnPages`: reader A owed page three and reader B owed page one share the sheet; A reads `HN_SOL3`, B reads
    `HN_SOL1`; neither one's reading moves the other's `Next`.
  - `aPageCanBeTaken`: button 3 gives the reader the book; it is `Taken`, and the sheet stays on the wall.
  - `pageSevenIsTheLast`: a reader with `Next` 7 is owed nothing; arrivals put nothing up for them; a sheet put up for another reader
    shows them `HN_SOL7` again; the text of `HN_SOL7` ends "you can stop looking for the next one.".
  - `aWatchedSpotIsPassedOver`: a second reader looking at the spot: nothing is put up there that arrival.
  - `aSheetComesDownUnseen`: after the reader's next crossing, with a reader looking at the sheet it stays; looked away from, it is
    gone within 40 ticks and the House's list is empty.
  - `aHallWithNoBareWallPutsNothingUp`: a hall whose walls are lined with furniture: `spot()` is null, arrivals put nothing up, and
    `SolitaryWaited` rises.
- [ ] **Step 2:** Run them: they fail (no block).
- [ ] **Step 3:** The block, its drawing (a pinned sheet, a narrow column of lines, broad margins), registration, lang, protocol 226.
- [ ] **Step 4:** `SolitaryHand` and `bindSolitary` as the spec says, with the House's list `house_solitary_pages` in
  `LabyrinthData` state; the right-click opens `NotebookMenu.solitary`, whose surface check is the sheet.
- [ ] **Step 5:** Run `HallNotesTests`, the correspondence classes, `MarginaliaTests`, `ReviewIntegrationTests` and `RoomNotes`'
  tests (`NotesRepairTests`). Expected: PASS.
- [ ] **Step 6: Commit** "Hallway notes: The Solitary Hand, pinned to a bare wall".

### Task 5: Release 0.4.790

**Files:** `docs/HALLWAY_NOTES_0_4_790.md` (new), `README.md`, `DESIGN_DOCUMENT.md`, `gradle.properties`.

- [ ] **Step 1:** The release note: what a reader finds, the hands, the rules, the saved keys, the values, the rulings, how it is
  proved. README's paragraph ("Previous: 0.4.789 was…"), DESIGN_DOCUMENT's entry, `mod_version=0.4.790`.
- [ ] **Step 2:** Run the quick gate (`quick_main.sh`), `HallNotesTests` and the correspondence and marginalia classes, and the font
  tools. Expected: all PASS.
- [ ] **Step 3: Commit** "Hallway notes (0.4.790)" and push.

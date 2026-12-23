# Hallway notes: The Solitary Hand and six short stories (design)

The owner sent two design documents on December 7, "The Solitary Hand: hallway notes design" and "Hallway notes: six short stories"
(both dated December 6), with: *"I've got a few more hallway notes to integrate too."* The owner settled the four open calls:

- **Page eight:** "Drop it". The chain is seven pages and ends at step 28, "you can stop looking for the next one."
- **Taking pages:** "Can be taken", like the other hall notes.
- **First page:** "From the first ordinary hall".
- **The six stories:** "By form". The notices and the letters come one per hall, in order, as separate papers. The paper, the myth,
  the exercise book with its police tag, and the found card are each found whole.

The texts are the owner's drafts and go in as written. This document records how they are built into the House's existing notes.

## What exists

- **Hall papers** (`NoteSurfaceBlock`) lie on furniture in the halls, about one reading to a room (`RoomNotes`). Reading one opens
  "Loose writing" (`HouseMarginalia.NotebookMenu`). The note shown is chosen per reader (`HouseCorrespondence.bind`/`choose`) and
  kept for that paper until the reader's next crossing (`Step`, counted on each arrival and return). So two readers at one paper read
  two different notes.
- **The catalogue:** 108 original notes (`letters.json`), then 17 legacy marginalia, then 45 source papers from the novel
  (`novel_sources.json`). Saved cursors index into it, so new notes go after all of these.
- **Chains** advance by `Next`, two crossings apart (`ChainStep`). A note can be taken, which keeps the book in the inventory, and its
  original stays readable (`OriginalMenu`).
- **Hands:** a bitmap font per `WritingStyle`, made from one set of small glyphs in `tools/generate_writing_fonts.py`. Each hand has
  its own slant and a few letters of its own, and is checked by `tools/verify_writing_fonts.py`. Page layout
  (`CorrespondenceTexts.pages`) measures glyphs from `advances.json`.

## Approaches

1. **Everything as ordinary hall papers.** The Solitary Hand would be a chain like the others, read off whatever paper a hall holds.
   This is cheap, but it breaks the design's placement: "pinned at eye height in the middle of a bare stretch of wall, with no
   furniture beside it." It also does not give the rising chance.
2. **The Solitary Hand on a sheet of its own, the six stories as hall papers (picked).** A new pinned sheet is put up on a bare wall of
   an ordinary hall for a reader who is owed a page, with a chance that rises hall by hall. The six stories join the ordinary papers'
   choosing, as their forms ask. *Changed by the owner while it was built:* the pages come on the side rooms' papers, with the rising
   chance kept (see The Solitary Hand below).
3. **Every new note on a pinned sheet.** The notices would read well on a wall. But the letters, the exercise book and the card are
   things that lie about, and a second kind of wall paper would blur the Solitary Hand's one rule, that it is always by itself.

## The hands

The named hands (Will, Karen, Zampanò, Pelafina, Johnny) are not used: a named hand would tell the reader who wrote the note. Ten new
hands are made like the others, from the shared glyphs, each with its own slant and a letter or two of its own:

| Hand | Used for | How it looks |
| --- | --- | --- |
| `solitary` | The Solitary Hand | Upright, no slant, each letter set a pixel apart, a wide word gap (7) |
| `formal` | The myth | An older, formal hand: an even lean, steepest at the top |
| `redpen` | The teacher | A quick lean in the upper half, in red ink |
| `clerk` | The police tag's fields | A small kink in the middle rows |
| `signature` | The insurer's signature | A steep, hurried lean |
| `reply1` to `reply5` | The five replies on the found card | Five different leans and letters; the fifth leans hardest |

Plain print stays the game's own font (`PLAIN`). The pupil writes in `child`, and the card's capitals are in `claw`.

## How the pages are laid out

- **Mixed hands.** A note's text may switch hands with a marker, `[[REDPEN]]`, naming a `WritingStyle`. The marker lasts until the next
  one. Each glyph is measured in its own hand, and each run is drawn in its own font and color. A note with no marker lays out exactly
  as before.
- **The narrow column.** The Solitary Hand's lines wrap at 72 pixels, not 100. Each line is set in by three of its wide spaces, so the
  column runs down the middle of the page with broad margins on both sides. Each step stays a block of its own, with a blank line
  between steps.
- **A hand's space.** The space is measured per hand: 4 everywhere, 7 in `solitary`.

## The six stories

They are hall papers, chosen among the ordinary notes:

| Story | Form | Ids | Hands | Depth | Surface |
| --- | --- | --- | --- | --- | --- |
| The notices | 8 papers, in order, one per hall | `HN_N14`…`HN_N23` (chain `HN_NOTICES`) | Plain | 0 | Housekeeping |
| The letters | 4 papers, in order, one per hall | `HN_C1`…`HN_C4` (chain `HN_CLAIMS`) | Plain, signed in `signature` | 0 | Calls |
| The paper | Found whole | `HN_PAPER` | Plain | 0 | Room |
| The exercise book | Found whole: the tag, then the four pieces | `HN_BOOK` | Plain and `clerk` (tag), `child`, `redpen` | 6 | Room |
| The myth | Found whole | `HN_MYTH` | `formal` | 8 | Poems |
| The found card | Found whole | `HN_CARD` | `claw`, `reply1`…`reply5` | 12 | Calls |

- **One per hall.** A chain of the six stories is spaced by one crossing, not two: the next notice can be on the next hall's paper.
- **Their share.** As the novel's source papers have every fourth reading, the six stories have the reading one after it. When no
  original note is left for a reader, they come before the source papers. A reader is never shown filler.
- **What the doc describes, not the page.** "*In red:*", "*There is no red on this page.*", "*First hand:*" and the like describe the
  page and are not written on it. The fourth piece simply has no red. The tag is stapled inside the front cover, so it is the book's
  first page.
- **Builder's lines.** Each letter ends "Yours faithfully," over a signature reading "for the Claims Department". Each notice is
  headed "NOTICE TO RESIDENTS" and signed "The Management".

## The Solitary Hand

The owner, while it was being built (December 7): *"these should have just spawned in the side rooms"*, and, asked whether on the
side room's paper or on a pinned sheet of their own: **on the paper**. So the pages come on the ordinary papers in an ordinary hall's
side rooms, and approach 2's pinned sheet, bare-wall search and taking-down are dropped.

- **The chain.** Seven pages, `HN_SOL1`…`HN_SOL7` (chain `HN_SOLITARY`), in `solitary`, titled "a page", signed "Unsigned". Each page
  holds four numbered steps and its closing line. Pages one to five end "more when i have checked.", page six ends "i have checked.",
  and page seven has no closing line. There is no page eight.
- **Never a paper's own choice.** The pages are left out of the ordinary choosing; a page comes only when it is dealt.
- **When.** On a reader's arrival in an ordinary hall (`LabyrinthHalls.isHall`, not the quiet room), while a page is owed: the next
  page, from page one, at least one crossing after the last was read. The halls arrived in since the last page was read (or since the
  start) are counted. The first has a one in four chance, the second two in four, the third three in four, and from the fourth it is
  certain. The roll is fixed by the reader and the crossing. A page is never dealt in the hall where the reader read the last.
- **Reading it.** Once dealt, the page is on the papers that reader opens in that hall (the side rooms' papers), until they read it
  or cross. A page missed waits for a later hall, and the count goes on rising. A reader reads one page per crossing at most. A page
  can be taken. Reading a page restarts the count.
- **Several readers.** Each reader has their own place in the chain, and the papers already bind a note per reader: two readers at one
  paper each read their own page, or their own ordinary note.
- **No effect.** No Witness credit, no item, and nothing else changes.

## Saved, and multiplayer

- **Per reader**, in the correspondence record: `SolitaryWaited` (halls since the last page), `SolitaryDue` (the crossing a page was
  dealt in) and `SolitaryPlace` (where they read the last page). The chain's own `Next`, `ChainStep`, `Read`, `Taken` and `Books` work
  as for any chain.
- **No new block.** The protocol moves to 226 all the same: the ten new hands are fonts a 0.4.789 client does not have, and it would
  draw the new notes as empty boxes.

## Left to the builder

- The hands' exact slants and letters are checked by eye on a specimen sheet. The checker (`verify_writing_fonts.py`) allows
  `solitary`'s wider space.
- A hall whose side rooms hold no paper shows no page; the count goes on rising, and the page waits.

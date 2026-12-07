# Hallway notes: The Solitary Hand and six short stories (0.4.790)

The owner sent two design documents on December 7, "The Solitary Hand: hallway notes design" and "Hallway notes: six short stories",
with: *"I've got a few more hallway notes to integrate too."* The texts are the owner's drafts, used word for word. The design is
`docs/superpowers/specs/2026-12-07-hallway-notes-design.md`, and the plan is `docs/superpowers/plans/2026-12-07-hallway-notes.md`.

The owner settled four calls first: page eight, **"Drop it"**; taking pages, **"Can be taken"**; the first page, **"From the first
ordinary hall"**; the six stories, **"By form"**. While the Solitary Hand was being built, the owner added: *"these should have just
spawned in the side rooms"*. Asked whether the pages go on the side room's paper or on a pinned sheet of their own, the owner chose
**on the paper**.

Protocol 226: the ten new hands are fonts, and a 0.4.789 client does not have them. A client and a server must both be 0.4.790.

## What a reader finds

- **The six stories**, among the papers in the halls' side rooms:
  - **The notices.** Eight papers, each headed "NOTICE TO RESIDENTS" and signed "The Management", one to a hall, in order.
  - **The letters from the Claims Department.** Four papers, one to a hall, in order. Each ends "Yours faithfully," over a signature
    in ink.
  - **The paper**, found whole.
  - **The exercise book**: the police tag stapled inside the cover, then the four pieces in the pupil's hand, with the teacher's red
    pen where the owner's text puts it. Found whole.
  - **The myth**, in an older, formal hand. Found whole.
  - **The found card**: its capitals, then five replies in five hands. Found whole.
- **The Solitary Hand.** Seven pages, each titled "a page" and signed "Unsigned", in an upright, spaced print that runs as a narrow
  column down the middle of the page. They come one at a time, from the first ordinary hall on. The last page ends *"you can stop
  looking for the next one."* There is no page eight.

None of the new notes is in a named hand (Will, Karen, Zampanò, Pelafina, Johnny). None gives Witness credit, an item or any other
effect, apart from the book a reader takes.

## How the six stories are chosen

- They take a share of the ordinary choosing, as the novel's source papers do. The source papers have every fourth reading, and the
  six stories have the reading after it. When no original note is left for a reader, the stories come before the source papers.
- The notices and the letters are chains spaced by one crossing, not two, so the next notice can be on the next hall's paper.
- The descriptions in the owner's documents ("*In red:*", "*First hand:*", "*There is no red on this page.*" and the like) say how the
  page looks. They are not written on it.

## How The Solitary Hand is dealt

- **Owed.** A page is owed from page one until page seven is read, and only from the crossing after the last page was read.
- **The rising chance.** Each arrival in an ordinary hall (a corridor, not the junction and not the quiet room) adds one to the count
  of halls. The roll is out of four and fixed by the reader and the crossing. The page is dealt when the roll is under the count: one
  in four in the first hall, two in four in the second, three in four in the third, and certain from the fourth. It is never dealt in
  the hall where the reader read the last page.
- **On the papers.** Once dealt, the page is on the papers that reader opens in that hall's side rooms, until they read it or cross.
  The papers are never chosen for a page otherwise.
- **Missed.** A page dealt and not read waits for a later hall. The count goes on rising, so it comes again by the fourth hall counted.
- **Read.** Reading it restarts the count, and the next page waits at least one crossing. A reader reads one page per crossing at most.
  A page can be taken like any hall note.
- **Several readers.** Each reader has their own place in the chain. The papers already keep a note per reader, so two readers at one
  paper each read their own page, or their own ordinary note.
- **No paper.** A hall whose side rooms hold no paper shows no page. The count goes on rising, and the page waits.

## The hands

Ten new hands are made from the shared glyphs in `tools/generate_writing_fonts.py`, each with its own lean and a few letters of its own:

| Hand | Used for | How it looks |
| --- | --- | --- |
| `solitary` | The Solitary Hand | Upright, each letter set a pixel apart, a wide word gap (7) |
| `formal` | The myth | An even lean, steepest at the top |
| `redpen` | The teacher | A quick lean in the upper half, in red ink |
| `clerk` | The police tag's fields | A small kink in the middle rows |
| `signature` | The insurer's signature | A steep, hurried lean |
| `reply1` to `reply5` | The found card's replies | Five different leans and letters; the fifth leans hardest |

## How the pages are laid out

- **Mixed hands.** A note's text switches hands with a marker such as `[[REDPEN]]`, which lasts until the next marker. Each glyph is
  measured in its own hand, and each run is drawn in its own font and color. A `[[...]]` that names no hand is printed as written.
  A note with no marker lays out exactly as before.
- **A fresh page.** A form feed in a note's text starts a new book page. The exercise book's tag takes the first pages, and each piece
  starts its own page.
- **The narrow column.** The Solitary Hand's lines wrap at 72 pixels instead of 100, and each line is set in by three of its wide
  spaces. Each step stays a block of its own, with a blank line between steps.
- **Plain print in the new notes** is measured at the game font's own widths, rounded up where in doubt, so long words like
  "Non-Conservation" are not broken. The older notes keep the old 8-pixel bound, and their pages are unchanged.
- **A reader's own words.** `[[` in a name a reader gave an item is printed as one bracket, so a name cannot change the hand.

## Saved

- **The catalogue** keeps its order: the 108 original notes, the 17 legacy marginalia and the 45 source papers stay where they were,
  and the 23 new notes come after them. A saved cursor keeps its meaning.
- **Per reader**, in the correspondence record: `SolitaryWaited` (halls counted since the last page), `SolitaryDue` (the crossing a
  page was dealt in) and `SolitaryPlace` (the hall where the last page was read). The chains use `Next`, `ChainStep`, `Read`, `Taken`
  and `Books` as any chain does.

## The values

- 23 new notes: the notices `HN_N14`…`HN_N23` (eight, chain `HN_NOTICES`, numbered as the owner numbered them: 14 to 17, 19, 20, 22
  and 23), the letters `HN_C1`…`HN_C4` (chain `HN_CLAIMS`),
  `HN_PAPER`, `HN_BOOK`, `HN_MYTH`, `HN_CARD`, and `HN_SOL1`…`HN_SOL7` (chain `HN_SOLITARY`).
- Depths: the notices, the letters and the paper 0; the exercise book 6; the myth 8; the card 12.
- `SolitaryHand.CERTAIN` 4. The Solitary column is 72 px wide, and the `solitary` space is 7 px.

## Rulings

- Titles and authors the documents left open: the notices "Notice to Residents, No. N" by The Management; the letters "From the
  Claims Department" by The Claims Department; the paper by "The authors"; the exercise book "An exercise book" by "A pupil"; the
  myth, the card ("A found card") and the Solitary pages by "Unsigned".
- The owner's change to the Solitary Hand dropped the pinned sheet before it was released: its block, drawing, bare-wall search and
  taking-down are not in this version. If wrong, the design's bare wall is lost, by the owner's choice.
- The Solitary column keeps its 72 px on the ordinary paper, so a page reads narrower than the papers around it.
- A blank row between the Solitary steps gets no indent, so it stays blank.
- `reply1` leans backhand, so the five replies read apart on the specimen sheet.
- New hands need a new client, so the protocol moves to 226. If wrong, a 0.4.789 client is refused where it would only have shown
  empty boxes.

## How it is proved

`HallNotesTests` (16 tests): every new hand is measured; a page mixes its hands; the Solitary column is narrow; a name is never a hand;
an unmarked note is unchanged (a fingerprint of every older note's pages, taken before the change); the notices come in order, one per
hall; the letters are signed in ink; the wholes are found whole; the Solitary pages come only when dealt; the old positions keep their
meaning; and, for the Solitary Hand, a page dealt by the fourth hall, a missed page waiting, two readers reading their own pages, a page
taken, page seven the last, and never in the hall of the last page. `CorrespondenceTests` reads the whole pool through: every story
paper is reached, the notices and letters stay in order, and no Solitary page is reached without being dealt. The correspondence,
novel, collected and marginalia classes still pass, and `WritingTests` counts the new notes in the corpus the client wraps. The hands
were checked by eye on the specimen sheet (`tools/generate_writing_fonts.py --preview`) and by `tools/verify_writing_fonts.py`.

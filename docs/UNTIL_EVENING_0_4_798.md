# Until Evening, the camp, part 9 (0.4.798)

The ninth of the ten parts of the camp (`docs/superpowers/specs/2026-12-07-until-evening-the-camp-design.md`, under "How it would be
built"):

> *"Reading."*

The owner, December 7: *"Also let the player read the books and letter in the Whitefall vignette."* The plan is
`docs/superpowers/plans/2026-12-07-until-evening-the-camp-part-9.md`. With it, cards after the stay can be played for emeralds, and the
final review of part 8 is fixed.

No new payload; protocol 231. A client and a server must both be 0.4.798.

## What a reader sees now

### The paperbacks

- **Six on the break room's shelf**, one of each, taken in order: *Dust at Little Bend*, a western; *Night Ward*, a nurse's romance, chaste;
  *The Lisbon Courier*, a spy story; *Birds of the Plains States*, a field guide; *Crosswords for the Road*, half done in pen; *Hymns for
  Travelers*, verses of its own. A seventh hand finds the shelf empty.
- **One in each other camp.** Ada carries the hymns, Benny the crosswords, one of Corliss's crowd the romance, and Lyle trades the western.
- **A name inside each cover.** On the shelf, the travelers who left them; in the camps, whose they are.
- **Read in hand**, anywhere, on the House's lectern view. A paperback burned is gone, as any fuel.

### Walt's letter

- **To his daughter, Annie**, a part for each waking day: the bus, the snow, the others, the boy, what is said in the room, as plainly as
  he would put it to her. On day 17 the last part is his leave, and what he wants her told; unfinished, it breaks off mid-line.
- **Given** on day 17 to a reader who says "I will", and read in hand.
- **Taken from his lap.** While he holds it, the letter is what a stoop on him finds first, dozing and unseen: it is the reader's then, not
  lent, and runs to the day it was taken. Walt does not ask for a letter he no longer has. Seen or awake, the stoop is caught as any theft.

### The passenger list

- **On the office desk**: the dispatcher's pages, then every name off the four coaches, by camp. The crowd is named here only, and the
  readers stand on Ashby's. The man put off the bus is "set down at the kiosk"; the one who walked out, "walked out".
- **The dead are crossed off** as they go. The list is written fresh each time it is opened while a stay runs, so two readers each see the
  dead of the moment.

### The count

- The camp's count opens on the lectern view, as the other papers do.

### What was read

- Read inside the stay, each paper is kept in the reader's record (`Read`), for the account in part 10. Read outside it, nothing is kept.

### Cards after the stay: for fun or for emeralds

The owner, December 7: *"Let players barter emeralds outside of the vignette. An option to play for stakes or play for fun"*.

- **The choice.** Use the pack in the air: "For emeralds. Use the pack on someone to deal them in." Again: "For fun." The lid says
  "Dealt for emeralds." under what is signed there while it is set so.
- **For fun** is the game as it was: twenty shells each.
- **For emeralds.** The game is "Ro's pack, for emeralds", and one asked is told so: "Ada deals you in, for emeralds." Each seat stakes
  from the emeralds they carry, 1, 2, 5 or all, as with shells; one each in whenever the pot is empty. The seats' line counts emeralds. A
  holder with none is told "You have no emeralds."; one asked with none cannot sit.
- **The pot is the table's.** When the game ends, under two seats, under two with any emeralds, or the server stopping, the pot is shared
  out among those still sitting and the one whose getting up ended it, the odd ones to the first. Of three or four, one who gets up leaves
  their part in the pot. The dead and the gone have no share. With nobody left, the pot is set down where the game was played.
- **A game keeps its stakes.** A holder dealing more players in with the pack set the other way is told the game they are dealing is for
  fun, or for emeralds.
- **No asking again at once.** After "No thanks", the same holder waits ten seconds to ask the same player again.

### Also: the final review of part 8

- **A pass** turns no hand of the dealer's. A reader left with none of what they staked plays against no hand of his either.
- **Calling Ro from beside the table**: what he took goes back to the reader he took it from, and he deals that reader fair.
- **The pack** is given however a dealer's game ends: "Suit yourself", Ro called, the dealer gone. Called at stage 2, Ro throws it: "Take
  the deck and get away from me." A reader who dies at the table is given none.
- **Put down at the table** (by another reader's blows, held down, beaten), the reader is got up from it.
- **Rudd's prompt left** without an answer is a no: the box goes, and Cope comes.
- **A stake gone** before the card is turned (spent, eaten, given) is not played.
- **Rudd's box hand** is shown as the table closes. A loss forced where no card is outside the two is the post.
- **Ro's shells** are shown at his table.
- **What a dealer pays**, in words: "pushes two quarters and a candy bar across."
- **A reader who comes to watch** is told who is playing without the seat's own line being written over.

### Corrections to 0.4.797's note

- The snow starts thirty seconds or so into a game, not ten.
- The pack is lost on death like anything else carried.

## A stay saved before 0.4.798

Nobody has read anything; the shelf's paperbacks are dealt from the first title. A paperback or letter saved before 0.4.798 has no pages
and does nothing in hand, as before. A pack saved before 0.4.798 deals for fun.

## The values

| What | Where | Value |
| --- | --- | --- |
| The paperbacks | `LowryReading.TITLES` | 6, one of each title on the shelf |
| What was read | `LowryReading.LETTER`, `LIST`, `COUNT`, `book(title)` | bits 1, 2, 4, then 8 shifted by the title |
| A page | `LowryReading.PAGE` | 150 characters at most |
| Asking again after a no | `CardTables.ASK_AGAIN` | 200 ticks (ten seconds) |
| Rudd's box owed | `LowryCards.OWED` | `RuddBox` 3, until brought (1) or refused (2) |

## Rulings

Calls made while building, each with what it costs if wrong:

- The pack used in the air turns between for fun and for emeralds, said in the action bar and on the lid; there is no screen or payload
  change. A player may not think to use it in the air; the message says how.
- For emeralds, the pot is the table's until the game ends, then shared among those still sitting and the one whose getting up ended it.
  Of three or four, one who gets up leaves their part. The last two share what a third lost.
- The dead and the gone have no share; with nobody left, the pot is set down where the game was played. A player who logs out mid-game
  loses their share.
- A game keeps the stakes it was dealt for. A holder must deal a new game to switch.
- Ro called at stage 2 by the reader at his table still gives them his pack, thrown. A reader may find the gift odd after the blow.
- A dealer whose stay is over gives no pack as the table closes. A reader who walks out mid-hand leaves without one.
- Rudd's box owed is settled as a no once the reader is in the stay and not on his prompt. A reader who leaves the stay owing keeps the
  box with Ashby.
- Every paper a reader holds is one item, opened on the lectern view the House uses for held papers; the list is a fixture read by anyone
  who uses it.

## How it is proved

- `UntilEveningReadingTests`: six on the shelf; one in each camp; a paperback read; the count opened; reading outside recording nothing;
  an old stay that has read nothing; every title and page short and new; the letter by day; Walt's letter readable; the letter taken from
  his lap; the list naming everyone; the dead crossed off; the list written fresh.
- `UntilEveningRobTests`: what each carries, and robbing a dozing man taking the letter first.
- `CardTableTests`: a loss that cannot come falls to the post; no asking again at once; the pack's choice; a game for emeralds; no
  emeralds, no game; one who gets up leaving their part; the dead without a share; the pot left where it was played; for fun nothing
  moves; the server stopping shares the pot.
- `UntilEveningCardsTests`: a pass dealing no hand; a watcher's call; no pack for the dead; put down, got up; Rudd's prompt left; a stake
  gone; the box hand shown; Ro's shells shown; a watcher's arrival; what a dealer pays, in words.
- The whole `until_evening` namespace passes.

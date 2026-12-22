# Until Evening, the camp, part 8 (0.4.797)

The eighth of the ten parts of the camp (`docs/superpowers/specs/2026-12-07-until-evening-the-camp-design.md`, under "How it would be
built"):

> *"Cards."*

The owner, December 7: *"allow the player to play cards with some of the npcs."* Then: *"Ensure that players who play cards are given a
pack of cards they can use to play with other players after the vignette. Should be a small chance of snow settling in as an overlay during
some games"*, *"The pack could be signed by the npc who gave it to them too as further emotional weight?"* and *"Can you ensure the
players play cards on whatever surface is underneath them? You can draft an outline for the layout but it should render what's under them.
Playing at a table is optional"*. The plan is `docs/superpowers/plans/2026-12-07-until-evening-the-camp-part-8.md`.

Two new payloads, a table's view and what a seat did; protocol 231. A client and a server must both be 0.4.797.

## What a reader sees now

### In-Between

- **The game.** Two cards are turned up, with room between them. The reader stakes, or passes. The third card is turned: between the two,
  they win the stake; outside them, they lose it; on either one, the post, they pay double. The ace is high.
- **Where it is played.** On whatever is under the players: the screen shows that block's own top from above, across the whole screen,
  darker toward the edges, with the layout drafted on it in chalk. Stone, a floor, a rug, the snow. Over a seat, the floor under it. No
  table is needed.
- **The snow.** One game in eight, ten seconds or so in, snow starts to fall over the game, behind the cards and the buttons, and gathers
  along the foot of the screen and on the tops of the cards, deepening for five minutes. Everyone at one table sees the one snow.

### Lowry's dealers

- **Ro** deals on the bus in, and in the bay while he has his cards out, to day 17: sitting with them, or by day lying weak across his
  chair or shivering in it. Spoken to, after his line, he offers: "Deal me in" or "Not now". His cut stays beside it.
- **The stakes by the day.** On the bus and on days 1 and 2, peanut shells: ten from Ro to start, worth exactly what you think. From day
  4, something to eat, a quarter, the cigarettes, the coat. A dealer answers in kind if he has it, or with its worth from his camp's box,
  then his quarters. Ro eats what he wins.
- **His own hand.** After each of the reader's, the dealer deals himself two and stakes them if there is room.
- **Ro cheats when he is weak.** Weak or worse, he deals himself a wide spread and the card between. A reader who has seen three of
  those hands, at his table or near it, may call it. Early on he laughs ("Can't blame a man for trying."), gives back what he last won,
  and deals fair. From stage 2 he hits them, the six think less of them, and he deals to them no more that day.
- **Rudd**, days 4 to 14, lets a reader win his first two hands on food or a quarter. Then he asks for the camp's box against a chair at
  his table. The hand is lost. Brought, the box goes to Corliss and there is no chair. Refused, Cope beats them down and takes it all the
  same. Passed, "Suit yourself."
- **Lyle**, on day 7, by Sumner Falls's chairs. He is not very good.
- **A second reader watches.** Told who is playing, and they may call Ro too.
- **Walking off** more than six blocks, or dying, or leaving: the table closes; a hand not yet turned is void.

### The pack

- **Given once.** The first dealer a reader finishes a game with gives them his pack as they get up, said aloud. It is theirs, not lent,
  and leaves with them however the stay ends.
- **Signed inside the lid.** Ro: "Cut first. Then deal. Ro". Rudd: "Practice up. Rudd". Lyle: "Better luck than mine. Lyle".
- **After the stay.** Used on another player within four blocks who has nothing open, out of any story, it deals them in: "Sit in" or
  "No thanks". Up to four seats, twenty shells each, one in the pot each to start and again whenever the pot is empty. Turns go round.
  Getting up, or going more than six blocks off, leaves; under two, the table closes. The game is "Ro's pack" (or Rudd's, or Lyle's).

### Also: the final reviews of parts 6 and 7

- **Fights between readers.** While a stay runs, blows between two players anywhere else on the server are their own again, not the
  stay's.
- **Down after a scene.** One of the six struck past down while in a scene goes down once the scene is over; the next blow kills.
- **The count of the killed** counts only Lowry's own, not another camp's crowd.
- **The snow.** One out in the snow is not waited for by the bus, picked by the camp, followed by Cope or put aboard.
- **An old copy of Lowry** built before 0.4.795 gets its field of snow.
- **A beating is seen** by the camp once, however it ends: played out, done out of the reader's sight, or cut short.
- **Whose death is seen.** The six speak of their own camp's dead. Another camp's dead, or one who walked down the cut, are not theirs to
  speak of; one of them a reader strikes dead was killed, and so was one the camp held down, but one who gave their leave has died.
- **The room** names someone who can die only while they live (or only once they are dead), as the pools do.
- **Rudd and Lyle on the road out.** What Rudd wants of the boy is his silence about the back room.
- **Benny** no longer says the story's rule aloud.

## A stay saved before 0.4.797

Nobody has played. The cards and the pack are forgotten with the stay on a new ride; a pack already given is the reader's.

## The values

| What | Where | Value |
| --- | --- | --- |
| The snow | `CardTables.SNOW_CHANCE`, `SNOW_AFTER`, `SNOW_FULL` | one game in 8; from 600 ticks; deepest at 6000 |
| A seat's reach | `CardTables.REACH` | 6 blocks from where they sat |
| Players' tables | `CardTables.SEATS`, `SHELLS` | 4 seats; 20 shells each |
| A dealer stakes his own hand | `LowryCards.FAIR`, `LYLE_LEAST` | 7 or more between; Lyle 2 |
| Ro weak | `LowryCards.SPREAD`, `SEEN_TO_CALL` | 9 or more between; 3 seen to call |
| Rudd lets them win | `LowryCards.RUDD_LETS` | 2 hands |
| Ro's shells | `LowryCards.SHELLS_FROM_RO` | 10 |
| The pack | `lowry_cards` | stacks to 1 |

## Rulings

Calls made while building, each with what it costs if wrong:

- The cards are played on whatever is under the players, the screen drawing that block's top with the layout in chalk; there is no felt
  and no table. If a felt is wanted, it is a change to the screen only.
- A stake is answered in kind, else by its worth from the dealer's camp's box, else his quarters; a stake he cannot answer is not offered.
  A stake may be missing where a reader expects it.
- A pass hides the third card: a hand not staked is not turned.
- The dealers' lines live with the game, not with the room's other lines.
- "In a story", where the pack will not deal, is the outside or the between, or any vignette's own place. The house itself is not a story,
  so the pack deals there.

## How it is proved

- `CardTableTests`: the rules, a seeded deck, a forced card, the snow's chance, the block under the players; two players dealt in and
  playing round, "No thanks", no table in a story, one snow for everyone at a table.
- `UntilEveningCardsTests`: Ro dealing on the bus, the stakes by the day, a win paid in kind, walking off voiding a hand, a stake gone not
  taken, Ro's spread when weak, calling him at stage 1 and at stage 2, a second reader watching, Lyle on day 7, Rudd letting a reader win
  then asking, the box paid and refused, an old stay that has not played, the first game giving the pack, and the pack kept past the snow.
- `UntilEveningBlowsTests`, `UntilEveningSnowTests` and `UntilEveningWordsTests` hold the final reviews of parts 6 and 7; the whole
  `until_evening` namespace passes.

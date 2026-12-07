# Until Evening, the camp, part 8: cards Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** In-Between is a real game with stakes at Lowry, dealt by Ro (from the bus in), Rudd (days 4 to 14) and Lyle (day 7), on a
screen with the cards drawn. The first of them a reader finishes a game with gives them a pack of cards, signed inside the lid, which is
theirs: after the stay, used on another player anywhere, it deals them in to a game among players. Now and then snow settles over a game.

**Architecture:** The rules are pure (`InBetween`: a seeded deck, the spread, between, outside and the post, a dealer's own staking, and a
third card chosen for a wanted outcome). A server-side table (`CardTables`) seats a reader against a dealer of Lowry or players against
each other, deals, settles, and sends each seat its view (`CardTablePayload`); the screen (`CardTableScreen`) draws the felt, the cards
and the buttons, and answers with `CardActionPayload`. `LowryCards` is Lowry's side: who deals and when, the stakes by day and what
moves when a hand is won or lost, Ro's dealing when he is weak, calling it, Lyle's staking, Rudd's big stake and the box, the pack. The
pack is an item, `lowry_cards`, whose use on a player opens a players' table.

**Tech Stack:** Java 21, NeoForge 1.21.1, GameTest; `tools/draw_lowry_art.py` for the pack's item art.

**Spec:** `docs/superpowers/specs/2026-12-07-until-evening-the-camp-design.md` ("Cards"; "More than one reader": cards are played one
reader at a time at a table, a second waits or watches, and watching counts toward calling Ro; builder's call 8, Rudd's big stake). The
owner, December 7: *"allow the player to play cards with some of the npcs"*; *"Ensure that players who play cards are given a pack of cards
they can use to play with other players after the vignette. Should be a small chance of snow settling in as an overlay during some
games"*; *"The pack could be signed by the npc who gave it to them too as further emotional weight"*; *"Can you ensure the players play
cards on whatever surface is underneath them? You can draft an outline for the layout but it should render what's under them. Playing at
a table is optional"*.

## Global Constraints

- Release 0.4.797. Protocol 231: `card_table` (to a client) and `card_action` (to the server) are new.
- In-Between: ace high, 2 to 14, four suits, one deck shuffled per table, reshuffled when fewer than ten cards are left. Two cards face up;
  equal or next to each other, they are dealt again with no choice. The player stakes or passes; the third card strictly between wins the
  stake, outside loses it, equal to either (the post) loses twice the stake if they have it, else the stake.
- Stakes at Lowry: peanut shells on the bus and on days 1 and 2 (a count in the reader's own record, ten from Ro the first time); from
  day 4, one of: a thing of the terminal's food, a quarter, the cigarettes, the coat. Only what both sides can put up is offered.
- One reader at a dealer at a time. Each reader's view, stakes and record are their own.
- No table is needed. The cards are played on whatever is under the players, and the screen shows that block, not felt.
- All words new: American spelling, plain, never how the reader feels, nothing sexual.
- No commit trailers; commits as the owner's name only.

## Review Focus

1. **A reader who logs out, dies, is put down or walks off mid-hand.** The hand is void, the stake stays where it was, the dealer is free.
   Task 2's `walkingOffVoidsTheHand` pins it.
2. **Two readers at one dealer.** The second is told who is at the table and may watch; watching counts for calling Ro. Task 3's
   `aSecondReaderWatches` pins it.
3. **A stake that is gone by the reveal** (eaten, given away, taken from them). The hand settles on what is there: nothing more is taken.
   Task 2's `aStakeGoneIsNotTaken` pins it.
4. **The pack used on someone already at a table, or far off, or in a story.** Nothing opens for them; the holder is told. Task 5's
   `notWhereTheyCannotSit` pins it.
5. **A stay saved before 0.4.797.** Nobody has played, nobody has a pack, Rudd has not asked. Task 3's `anOldStayHasNotPlayed` pins it.

---

### Task 1: The rules, the table and the screen

**Files:**
- Create: `labyrinth/InBetween.java` (pure), `labyrinth/CardTables.java`, `network/CardTablePayload.java`, `network/CardActionPayload.java`,
  `client/CardTableScreen.java`
- Modify: `network/HouseNetwork.java` (registrar "231"; the two payloads)
- Test: `gametest/CardTableTests.java`

**Interfaces:**
- Produces:
  - `InBetween.card(int rank,int suit)` packed as `rank*4+suit`; `rank(int)`, `suit(int)`; `final class Deck(long seed)` with
    `int draw()`, `int left()`; `static boolean between(int a,int b,int c)`; `static boolean post(int a,int b,int c)`;
    `static boolean spread(int a,int b)` (a third can fall between); `static int gap(int a,int b)` (ranks strictly between);
    `static boolean stakes(int a,int b,int least)` (a dealer's own: stakes when `gap>=least`); `static int pick(Deck d,int a,int b,int want)`
    (draws until a card of outcome `WIN`, `LOSE` or `POST` comes, the rest put back under; any card if none can).
  - `CardTables.Table`: `id`, `dealer` (an int who of Lowry, or -1 for players), `List<UUID> seats`, `turn`, `int a,b,c` (c = -1 until shown),
    `phase` (`STAKE`, `SHOWN`), `Deck deck`, `long snowSeed` (0 none), `int pot` and `Map<UUID,Integer> shells` for players' tables.
  - `CardTablePayload(int table,String title,String dealer,int a,int b,int c,List<String> stakes,int phase,boolean mine,String said,
    boolean canCall,int shells,int pot,long snowSeed,int snowSince)`; `CardActionPayload(int table,int action,int arg)` with actions
    `STAKE=0` (arg: the stake's index), `PASS=1`, `AGAIN=2`, `CALL=3`, `LEAVE=4`, `SIT=5`.
  - `CardTables.open(ServerPlayer p,Table t)`, `act(ServerPlayer p,CardActionPayload a)`, `close(Table t,String why)`, a server tick that
    gets up a seat who is more than 6 blocks from where they sat, dead, a spectator, or logged out.
  - `CardTables.SNOW_CHANCE=8` (one game in eight); `SNOW_AFTER=600` ticks into the game; `SNOW_FULL=6000` ticks to its deepest.
- `CardTablePayload` also carries `int surface`: the block state id of what the cards are played on (`CardTables.surface(level, seats)`:
  under the middle of the seats, the first block with a top to it, passing over a seat; carpet and snow layers count).
- The screen: the surface's top texture tiled across the whole screen, tinted as the world tints it, darker toward the edges, with a chalk
  outline drafting where the cards lie (no felt, no rim); the two cards drawn as cards (white face, rank and suit in black or red, a back for one not shown); the
  stake buttons (one per stake), Pass, then Again and Get up; Call it when offered; the dealer's last line under the cards; for players,
  the pot and each seat's shells. With `snowSeed` set: flakes drift down after `SNOW_AFTER` and gather along the screen's foot and on
  the top edges of the cards, deepening toward `SNOW_FULL`, never over a card's face or a button.

- [ ] **Step 1: Write the failing tests** (pure, batch `card_pure`): `theRules` (spread 5,9 true, 5,6 false, 7,7 false; between 5,9,7
  true; post 5,9,9 true; outside 5,9,12 lose); `aSeededDeck` (two decks of one seed draw alike; 52 distinct; reshuffle under ten);
  `pickGivesTheOutcome` (for 4,10: `pick(WIN)` is between, `pick(LOSE)` outside, `pick(POST)` a 4 or a 10); `theSnowIsRare`
  (`CardTables.snows(seed)` true for about one seed in eight over 8000 seeds, 700 to 1300); `whatIsUnderThem` (a player standing on
  stone, the surface is stone; sitting above a carpet on planks, the carpet; on a snow layer, the snow).
- [ ] **Step 2: Run them to see them fail.** Expected: compile errors.
- [ ] **Step 3: Implement.**
- [ ] **Step 4: Run.** Expected: pass.
- [ ] **Step 5: Commit** "Cards: In-Between, the table and the screen".

### Task 2: Ro, and the stakes

**Files:**
- Create: `labyrinth/LowryCards.java`
- Modify: `labyrinth/LowryPeople.java` (talk: Ro offers "Deal me in" after his line, on the coach on the ride in and in the bay while he holds
  his cards, days 1 to 17), `labyrinth/LowryTrade.java` (the old cut stays, beside the game), `labyrinth/UntilEvening.java` (STAY gains
  `Shells|Hands|PackFrom|CalledRo|RuddAsked|RuddBox`), `labyrinth/LowryTexts.java` (the dealers' lines)
- Test: `gametest/UntilEveningCardsTests.java`

**Interfaces:**
- Produces: `LowryCards.deal(ServerPlayer p,LiteraryActor a,UntilEvening.Run r,CompoundTag own)` (true when a table opened);
  `static List<Stake> stakes(UntilEvening.Run r,ServerPlayer p,int dealer)`; `record Stake(String label,int kind)`, kinds `SHELL`, `FOOD`,
  `QUARTER`, `CIGARETTES`, `COAT`, `BOX`; `static void settle(UntilEvening.Run r,ServerPlayer p,int dealer,Stake s,int outcome)`.
- What moves: shells are a count in own `Shells`. Food: the reader's one thing of the terminal's food to the dealer, who eats it (as the
  cut does: their need up by its nutrition), or one from the dealer's camp stock lent to the reader. A quarter, the cigarettes, the coat:
  the lent thing from one to the other (`LowryThings.spend`/`lend`); the dealer's side is what their camp has. Ro's purse: food while
  his camp's stock has any, three quarters. Each hand dealt is kept in own `Hands` (dealer, day, stake kind, outcome) for the account.
- The dealer plays a hand of their own after each of the reader's, staking the same kind when `gap>=7` (Ro fair, Rudd), `gap>=2` (Lyle);
  the reader's stake is matched against it.

- [ ] **Step 1: Write the failing tests:** `roDealsOnTheBus` (on the ride to the kiosk, Ro spoken to offers a table; staking shells
  moves the count both ways by a forced outcome); `stakesByTheDay` (day 4: food, a quarter, the coat if worn or carried, cigarettes if
  carried; never shells); `aWinPaysInKind` (a forced win on a quarter: the reader has one more); `walkingOffVoidsTheHand` (staked, the
  reader walks 7 blocks: the table closes, nothing moved); `aStakeGoneIsNotTaken` (the quarter spent before the reveal, a lose: nothing
  more is taken).
- [ ] **Step 2: Run to see them fail.**
- [ ] **Step 3: Implement.**
- [ ] **Step 4: Run** the cards tests and `UntilEveningTradeTests`. Expected: pass.
- [ ] **Step 5: Commit** "Until Evening, the camp: cards with Ro".

### Task 3: Ro's dealing, calling it, Lyle and Rudd

**Files:** `labyrinth/LowryCards.java`, `labyrinth/LowryTexts.java`, `labyrinth/LowryStaff.java` (the box to Corliss, with no seat),
`labyrinth/LowryBeat.java` (Cope's answer for a reader who will not pay), test `gametest/UntilEveningCardsTests.java`

**Interfaces:**
- Ro weak or worse (`LowryCamp.state(need,warmth)<=WEAK`) deals himself a spread on his own hands: `gap>=9`, the third between. A reader
  who has seen three such hands (their own table, or within 6 blocks of it: own `SawRoDeal`) is offered Call it. Called at stage 0 or 1, he
  laughs ("Can't blame a man for trying."), gives back the last stake he won, and deals on fair. At stage 2 or more it comes to blows: he
  hits the reader (LowryBlows's hit back), each of the six thinks one less of the reader, the table closes, he deals to them no more
  that day.
- Lyle on day 7 only, by Sumner Falls's chairs, staking what Sumner Falls has (the cigarettes, a quarter, the coat while they have it);
  his own hands staked at `gap>=2`.
- Rudd from day 4 to day 14: his first two hands with a reader at a stake of food or a quarter are won by the reader (`pick(WIN)`);
  then he asks for the big stake: the camp's box against a seat at his table. Taken, the hand is lost (`pick(LOSE)`, or `POST`). Paid:
  the box's food goes to Corliss as at his table, but the reader has no seat. Refused: Cope beats the reader down, and the box goes all
  the same. Declined before the hand: "Suit yourself." and no more today. Once a stay.

- [ ] **Step 1: Write the failing tests:** `roDealsHimselfASpreadWhenWeak`, `callingRoAtStageOne`, `callingRoAtStageTwo`,
  `aSecondReaderWatches` (the second is told who is playing, and three hands watched within 6 blocks let them call),
  `lyleOnDaySeven`, `ruddLetsThemWinThenAsks`, `payingRuddLosesTheBox`, `refusingRuddBringsCope`, `anOldStayHasNotPlayed`.
- [ ] **Step 2: Run to see them fail.**
- [ ] **Step 3: Implement.**
- [ ] **Step 4: Run** the cards, staff and blows tests. Expected: pass.
- [ ] **Step 5: Commit** "Until Evening, the camp: Ro's dealing, Lyle and Rudd".

### Task 4: The pack

**Files:** `labyrinth/LowryRegistry.java` (item `lowry_cards`, stacks to 1), `labyrinth/LowryCards.java`, `labyrinth/LowryTexts.java`,
`tools/draw_lowry_art.py` (the pack's art, `--check`), lang, test `gametest/UntilEveningCardsTests.java`

**Interfaces:**
- When a reader gets up from a dealer after one hand or more, and has no pack from this stay (own `PackFrom`), the dealer gives them
  one: said aloud, and the pack into their inventory, or at their feet. It is the reader's own, not lent: it leaves with them however
  the stay ends. Custom data: `Signer` (Ro, Rudd, Lyle) and `Inscription`; its lore: "Signed inside the lid:" and the inscription.
  Inscriptions, one each, new:
  - Ro: "Cut first. Then deal. Ro"
  - Rudd: "Practice up. Rudd"
  - Lyle: "Better luck than mine. Lyle"
  The table's title for a pack's game reads "<Signer>'s pack".
- The account (own `PackFrom`) keeps who gave it; part 10 writes it.

- [ ] **Step 1: Write the failing tests:** `theFirstGameGivesThePack` (Ro, one hand, getting up: a pack signed "Ro" with his
  inscription; a second game gives none), `thePackIsTheirs` (not lent: it is still theirs after the walk into the snow).
- [ ] **Step 2: Run to see them fail.**
- [ ] **Step 3: Implement.**
- [ ] **Step 4: Run.** Expected: pass, and `python3 tools/draw_lowry_art.py --check` clean.
- [ ] **Step 5: Commit** "Until Evening, the camp: the pack".

### Task 5: Cards among players

**Files:** `labyrinth/PackOfCards.java` (the use), `labyrinth/CardTables.java`, `gametest/CardTableTests.java`

**Interfaces:**
- The pack used on another player (right click) within 4 blocks, neither at a table nor in a story's copy: the holder sits, and the
  other sees "<holder> deals you in." with Sit in and No thanks. Up to four: anyone the holder deals in while seats are free. Each seat
  starts with 20 shells and puts one in the pot; on their turn, two cards up, they stake 1 to the pot or their shells (a stake row: 1, 2,
  5, all) or pass; a win takes from the pot, a loss and the post pay in; an empty pot is ante'd again. Turns go round. Getting up, or
  going more than 6 blocks off, leaves; under two seats, the table closes. The snow, one game in eight, as at Lowry.
- Used on nobody, the pack says "Nobody to deal to."

- [ ] **Step 1: Write the failing tests:** `twoPlayersPlay` (dealt in, sat, a forced win moves the pot to the winner, the turn passes),
  `noThanks` (declined, no table), `notWhereTheyCannotSit` (a target at another table, or far off: nothing, the holder told),
  `theSnowIsShared` (both seats' views carry the one seed).
- [ ] **Step 2: Run to see them fail.**
- [ ] **Step 3: Implement.**
- [ ] **Step 4: Run** the cards tests.
- [ ] **Step 5: Commit** "Cards among players".

### Task 6: Release 0.4.797

**Files:** `gradle.properties`, `README.md`, `docs/DESIGN_DOCUMENT.md`, `docs/VIGNETTE_RELEASE_CHECKLIST.md`, `docs/UNTIL_EVENING_0_4_797.md`.

- [ ] **Step 1:** The release note in the house's form. Version 0.4.797; protocol 231.
- [ ] **Step 2: Run the release gate.** Expected: `GATE-OK`.
- [ ] **Step 3: Commit** "Until Evening, the camp, part 8 (0.4.797)" and push.

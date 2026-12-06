# Until Evening, part 5: the phones and quarters, trade, the watch, theft — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** At Lowry Transfer, the reader's quarters are worth something:

- a call home a day, at a rising price, to a voice the reader never places;
- or a thing from a machine while the machines still take them;
- or a trade with the poor camp, a bad bargain or a good one;
- and Ro will cut them for a share, and win.

On day 1 a roll of quarters waits under the ticket window's shutter for whoever looks.

From day 4 each camp keeps its own box, and any camp's box can be opened by a reader nobody is watching. A reader who is caught is
beaten down, wakes the next day on their own chairs, and their camp goes without that morning's share.

A reader can keep the watch on the end chair when the camp beds down, and sit a short night with the lights low. Each night has one
thing in it:

- on day 4, the beating, which the reader can join or stand against;
- from day 7, Ro's hand in the box.

Each act is recorded.

**Architecture:**

- `LowryQuarters` (new) holds:
  - the ticket window's drawer;
  - the machines' sales, out of each machine's own stock (`Run.stock`), so what is bought before day 4 is missing from that
    camp's box;
  - the phones, through the talk panel (`Talk`).
- `LowryTrade` (new) holds the poor camp's trades and Ro's cards, routed from `LowryPeople.talk`.
- `LowryBox` gains a box for each of the other three camps (`Run.others`), their daily eating, the open-or-caught rule, and the
  morning's share owed after a catch.
- `LowryWatch` (new) holds the end chair, the long night, and its two beats, staged with two new gestures (`DOWN`, `STRIKE`).
- `LowryPeople.seenBy` learns the night: only the people in a night's beat and readers on watch see then.

**Tech Stack:** NeoForge 21.1.251, Minecraft 1.21.1, Java 21; `tools/draw_lowry_art.py`, `tools/generate_lowry_audio.py`; NeoForge game tests.

**Spec:** `docs/UNTIL_EVENING_PROPOSAL.md`:

- sections "The terminal" (ticket window, phones), "Hunger", "What the reader does" (call home, stand a watch, trade, steal),
  "The people" (Ro, the poor camp, the fed camp), "More than one reader";
- "Builder's calls" (the watch is played);
- "Decisions" 6 (each catch costs a day's share; nothing harsher) and 9 (the voice);
- "How it would be built" part 5.

Parts 1 to 4: `docs/UNTIL_EVENING_0_4_770.md` to `_774.md`.

`J/` = `src/main/java/io/github/knaitoe/theoldesthouse/`, `A/` = `src/main/resources/assets/the_oldest_house/`.

## Global Constraints

- Version 0.4.775 (`gradle.properties`). No layout change.
- Protocol 211 → 212 (`HouseNetwork` registrar): the ride's payload gains the watch.
- Still not dealt, and no Witness source until part 8.
- Quarters are never made or lost: every quarter spent is a lent quarter of this run, taken out of the reader's inventory.
- One box to each camp, filled from that camp's machine; the reader's camp's box is still the forty things less what was bought from
  its machine.
- Player-facing text: American spelling, plain words, never says how the reader feels, they/them for anyone unnamed.
- Commits as Knaitoe with no trailers. Never mention Claude, Anthropic, AI, agents or models. Branch `claude/awesome-euler-cbl1r2`.

## Review Focus

1. **Quarters are never made or lost:**
   - buying, calling and trading each spend exactly what they say, and refuse without charging when the reader is short;
   - the drawer gives its roll once to a copy, on day 1 only.
   (Tasks 1, 2, 3)
2. **What is bought from a machine before day 4 is gone from that camp's box,** and the stock is kept with the stay. (Task 1)
3. **Caught or not:**
   - another camp's box is caught only when someone sees;
   - each catch costs one morning's share, nothing harsher, and a second catch does not end the stay;
   - a caught reader stays down until the dawn even if they get up or log out and back in.
   (Task 4)
4. **The watch night always ends:**
   - when the last watcher lies down, logs out or dies, and never later than two minutes;
   - nobody is left in the dark after the dawn;
   - the people in a beat are back in their seats by morning, and a night nobody watched still happens.
   (Task 5)
5. **Two readers:**
   - one on watch and one asleep;
   - one caught: the camp's penalty takes the other's share that morning too.
   (Tasks 4, 5)

---

## Fixed values

**The ticket window** (`LowrySite.SHUTTER`, `BELL`):

- A hand on the shutter on day 1, once the bay doors are down: the first reader finds a roll of 40 quarters, lent. The line is
  `DRAWER="Under the shutter the cash drawer stands open. There is a roll of quarters in it."`
- Later that day, for anyone: `DRAWER_EMPTY="The cash drawer is empty."`. From day 2: `DRAWER_SHUT="The cash drawer is locked."`
- A hand on the bell rings it (the kiosk's bell sound). Nobody comes.

**The machines** (`LowrySite.MACHINES`; their camps by index: 0 Gannett, 1 Corliss, 2 Ashby, 3 Sumner Falls):

- Each starts with `LowryBox.STOCK` (12, 12, 6, 10), kept in `Run.stock[machine][kind]` and saved.
- On days 1 and 2 (indexes 0 and 1), a hand on a whole machine or its top opens the talk panel, titled "The machine": the line
  `MACHINE="Fifty cents."` and a reply for each kind still in it ("Crackers", "Peanuts", "Candy bar", "Soda"), then "Nothing".
- A kind chosen costs 2 lent quarters. The thing is lent to the reader and comes out of that machine's stock, with the sound
  `lowry.vend`. With fewer than 2 quarters the line is `MACHINE_SHORT="You haven't the quarters."` and nothing is spent.
- From day 4, broken open: `MACHINE_EMPTY="It has been broken open and emptied."`
- At the dawn into day 4, each camp's box is filled from its own machine's stock (the reader's camp's from machine 2).

**The phones** (`LowrySite.PHONES`, the working one first):

- The dead one: `DEAD_PHONE="Nothing. Not even a tone."`
- The working one takes a call a day per reader, on days 1 to 17 (indexes 0 to 6), once the bay doors are down.
- A call costs `CALL={1,2,3,4,4,4,4}` lent quarters, by day index. Short: `"It takes N quarters now."`, nothing spent. Already
  called today: `CALLED="You've called today."`
- A call drops the coins (`lowry.coin`) and plays the line's static, `lowry.line_1` to `_4`, by day index `{1,1,2,3,3,4,4}`.
- The talk panel is titled `VOICE_WHO="On the line"`. The voice's lines go by how many calls the reader has made this stay; each
  call has one reply:

| Call | The voice | The reader | The voice |
|---|---|---|---|
| 1 | "Hello?" / "Oh, it's you. Where are you? It's the middle of the night." | "A bus station. Lowry." | "Lowry? I don't know it. Well, as long as you're inside somewhere. Call again when you're on the road." |
| 2 | "Hello? ...It's you again. You called an hour ago." | "It's been longer than that." | "An hour. I looked at the clock. Get some sleep, and call in the morning." |
| 3 | "—llo? ...can hardly hear — ...called an hour — ...still there?" | "I'm still here." | "— ...home. We'll wait — — —" |
| 4 on | "— — ...you? — —" | "Hello?" | "— —" |

- Own `"Calls"` counts the calls; own `"CalledD<day>"` marks the day.

**Trade** (`LowryTrade`; a hand on a person, after the part 4 routes, from day 2 while they are in the place, once each):

| Who | Offers (lent item) | Line | Bad bargain | Good one |
|---|---|---|---|---|
| Gil | Coat (`lowry_coat`) | "It's wool. Warmer than it looks. Something to eat for it, if you've got it." | 1 thing to eat | 3 |
| Marnie | Cigarettes (`lowry_cigarettes`) | "Half a pack. I quit. Something to eat?" | 1 thing to eat | 2 |
| Lyle | Paperback (`lowry_paperback`) | "It's a good one. I read it twice. Have you got quarters? For the phone." | 1 quarter | 4 |

- Replies: "Give one thing" (or "Give a quarter"), "Give three things" / "Give two things" / "Give four quarters", "Not now".
- A thing to eat is the terminal's food of this run, taken from the reader's inventory. Short: `TRADE_SHORT="You haven't that much."`
- Their answers (bad / good): Gil "That's fair." / "That's more than fair. Thank you."; Marnie "Okay." / "Thanks. Really."; Lyle
  "Okay. Thanks." / "Four? Thanks!"
- Own `"Traded"` compound, key `who`: 1 bad, 2 good. Food given counts in own `"Fed"` and `Run.given[who]`.

**Ro's cards:** from day 2, while Ro holds his cards (gesture `CARDS`), once a day, when the reader has the terminal's food on them.

- Ro says his day's line, then the panel: `CARDS="Cut you for it. High card takes your share."`, replies "Cut" and "Not now".
- Cut: one thing to eat goes to Ro (his gauge rises by it), and Ro says `CARDS_WON="Queen. ...Seven. Mine."` Ro always wins.
- Own `"LostAtCards"` += 1; own `"CardsD<day>"`.

**The camps' boxes** (`LowrySite.BOXES`, by camp):

| Camp | Box | Facing |
|---|---|---|
| Ashby | (-14,0,-172) (part 4's) | EAST |
| Corliss | (13,0,-168) | WEST |
| Sumner Falls | (2,0,-176) | SOUTH |
| Gannett | (-3,0,-161) | NORTH |

- Each other camp eats from its own box at each dawn after the one that filled it: a share (2 things, 1 from day 10) for each of its
  people (Corliss 6, Sumner Falls 5, Gannett 4), from the kind there is most of.
- A hand on another camp's box: if `seenBy` is not -1, the reader is caught. Otherwise the box opens like the reader's own, titled
  for its camp (`"Corliss's box"`, `"Sumner Falls's box"`, `"Gannett's box"`).
- Closing another camp's box: what the reader has on them is counted against the open, as in part 4. A rise is stolen: own `"Stole"`
  compound, key the camp's name, += the rise. Then if seen, they are caught, and the rise goes back into that box.

**Caught:**

- The reader is beaten down. The sound is `lowry.blow`, three times. They are told `BEATEN="They catch you at it, and beat you down."`
- They are laid across their own chair, in the dark until the dawn. Getting up lays them down again, and logging back in that night
  does too.
- Own `"Caught"` += 1. Whoever saw says their SAW line, as in part 4.
- `Run.owed` gains the camp. At the next dawn the reader's camp sets out no shares. Instead, a day's ration for the camp (a share for
  each of the six and each woken reader) goes from the reader's camp's box to the owed camp's box, as far as there is.
- That day each of the six says one line to each reader, once, in place of their day's line:

| Who | Line |
|---|---|
| Walt | "We'll manage. We've managed before." |
| Odile | "There's nothing this morning. It went to them, for what you did." |
| Benny | "Nice going." |
| Ro | "That's a day. Hope it was worth it." |
| Mrs. Tran | "He asked me why there was nothing. I told him." |
| Daniel | "Mom says we can't eat today." |

**The watch** (`LowryWatch`):

- The end chair is `LowrySite.END_CHAIR=(-14,0,-163)`, the south end of the Ashby west row.
- A hand on it in the evening (the hum low), from day 2 to day 17, puts the reader on watch: they are set on the chair, told
  `WATCH="You take the end chair, to keep the watch."`, and kept on it till the night. Walking more than 3 blocks off ends it.
- At nothing (gauge 0) they cannot. They are told `WATCH_FAINT="Your eyes close."` and lie down there instead.
- Watchers count as settled for the night's coming: it comes when every reader is lying down or on watch, or at the evening's end.
- **The watch night:**
  - Watchers get a short dark (10 in, 10 held, 20 out), and the lights go low on their screens (the payload's `watch`).
  - Everyone else gets the dark held to the dawn.
  - It lasts until every watcher has lain down (a hand on any chair then lies them down) or left, at least the part 3 night, and
    never more than `WATCH_LIMIT=2400` ticks.
  - With no watcher the night is part 3's.
- Ticks below are from the night's start.
- **The night after day 4: the beating.**
  - Gil is down on the floor by the Corliss box, at (12.5,0,-170.5), with gesture `DOWN`. Cope stands over him at
    (11.5,0,-170.5), with gesture `STRIKE`. Rudd stands at (13.5,0,-171.8), Dena at (13.5,0,-169.2).
  - A blow (`lowry.blow`) every 15 ticks, from 30 to 630.
  - Lines: Gil at 40, "I didn't take anything—"; Rudd at 160, "Let's all stay friends."; Marnie at 330, from her seat,
    "Stop it! Stop—". At the end Rudd says "That's enough."
  - A hand on Cope, Rudd or Dena is standing against it. The blows stop. The reader is knocked back. Rudd says "All right. All
    right. Let's all stay friends." Own `"Beating"`=2.
  - A hand on Gil is joining in: one more blow, and Gil says "Please." Own `"Beating"`=1.
  - A watcher who did neither: own `"Beating"`=3 at the dawn.
  - `Run.gilHurt`: 1 if beaten, 2 if stopped by a reader. Unwatched, it is 1, set at the dawn. Part 6 reads it.
- **Nights from day 7: Ro's hand in the box.**
  - At 40 Ro stands and walks to the box's east side, at (-12.5,0,-171.5). There he takes one thing (`LowryBox.take`); his gauge
    rises by it. After 40 ticks he walks back and dozes.
  - A watcher who can see him at the take (within 16 blocks, within 70 degrees of where they look, a clear line): own
    `"SawRoAtBox"` += 1.
  - A hand on Ro then: Ro says `RO_NIGHT="Go back to sleep."`
  - Unwatched, the box still loses one thing to Ro at the dawn.
- Everyone in a beat is left alone by `LowryPeople.ensure` until the dawn, which settles them as always.
- Benny at the staff door, from day 10, comes with the staff door in part 6. Until then the nights from day 10 hold Ro's hand in the
  box.

**Seen, at night:** in the dark nobody sees, except:

- the people in that night's beat who are up (not `DOZE`);
- readers on watch, by the reader rule.

---

### Task 1: Quarters, the drawer and the machines

**Files:**
- Create: `J/labyrinth/LowryQuarters.java`
- Modify: `J/labyrinth/UntilEvening.java`: `Run.stock`, `Run.drawer`, saved; `use` routes the shutter, bell and machines.
- Modify: `J/labyrinth/LowryBox.java`: `breakOpen` fills the Ashby box from `stock[2]`.
- Modify: `J/labyrinth/LowryThings.java`:
  - `static int count(ServerPlayer p,Item item,long run)`;
  - `static boolean spend(ServerPlayer p,Item item,long run,int n)`, which removes n or nothing.
- Modify: `J/labyrinth/LowryTexts.java`; `A/sounds.json`, `A/lang/en_us.json`, `A/sounds/lowry/vend.ogg` via
  `tools/generate_lowry_audio.py`.
- Test: `J/gametest/UntilEveningQuartersTests.java` (new)

**Interfaces:**
- Produces:
  - `LowryQuarters.ROLL=40`, `PRICE=2`;
  - `public static int stock(BlockPos b,int machine,LowryThings.Food kind)`;
  - `static boolean shutter(ServerPlayer p,Run r)`, `bell`;
  - `static boolean machine(ServerPlayer p,Run r,int machine)`;
  - `LowryThings.count`, `spend`.

- [ ] **Step 1: Write the failing tests** (batches `until_evening_quarters_*`):
  - `aRollOfQuartersOnDayOne`: two readers. A's hand on the shutter gives A 40 more lent quarters and the DRAWER line. B's then gets
    DRAWER_EMPTY and nothing. After `toDay(1)`, B's gets DRAWER_SHUT.
  - `theMachineSellsForTwoQuarters`: a reader with 8 quarters chooses Soda at the camp's machine. They have 6 quarters and one lent
    soda, and `stock(b,2,SODA)==9`.
  - `noQuartersNoSoda`: 1 quarter. Choosing Soda leaves 1 quarter, no soda, stock 10, and the MACHINE_SHORT line.
  - `whatWasBoughtIsNotInTheBox`: two sodas bought from machine 2 on day 1, then `toDayFour`. The box, the laps and the reader's
    hands, less the two bought, hold 38.
  - `brokenMachinesSellNothing`: on day 4, a hand on the machine opens no panel; the reader is told MACHINE_EMPTY.
- [ ] **Step 2: Run; FAIL.**
- [ ] **Step 3: Implement.**
- [ ] **Step 4: Run, PASS; then the namespace.**
- [ ] **Step 5: Commit** — "Until Evening 5: the drawer's quarters and the machines (0.4.775)".

### Task 2: The phones

**Files:**
- Modify: `J/labyrinth/LowryQuarters.java` (`phone`)
- Modify: `J/labyrinth/UntilEvening.java` (`use` routes the phones)
- Modify: `J/labyrinth/LowryTexts.java`; sounds `lowry.coin`, `lowry.line_1` to `_4` (generator, `sounds.json`, lang)
- Test: `UntilEveningQuartersTests`

**Interfaces:**
- Produces:
  - `LowryQuarters.CALL`, `DEPTH`;
  - `static boolean phone(ServerPlayer p,Run r,int which)`;
  - `LowryTexts.VOICE[call][part]` and `REPLY[call]`.

- [ ] **Step 1: Write the failing tests:**
  - `aCallCostsAQuarterOnDayOne`: 8 quarters. A hand on the working phone leaves 7. The panel shows the call-1 lines and the reply
    "A bus station. Lowry." Choosing it shows the voice's answer and ends the panel. Own `Calls`==1.
  - `oneCallADay`: a second hand that day spends nothing and gives CALLED.
  - `anHourAgo`: call on day 1, `toDay(1)`, call again. It costs 2, and the voice says "Hello? ...It's you again. You called an hour
    ago."
  - `aDollarByDaySeven`: on day index 3 a call costs 4. With 3 quarters, nothing is spent, and the reader is told "It takes 4 quarters
    now."
  - `theDeadPhone`: a hand on the second phone gives DEAD_PHONE and spends nothing.
- [ ] **Step 2: Run; FAIL.** **Step 3: Implement.** **Step 4: Run; PASS.**
- [ ] **Step 5: Commit** — "Until Evening 5: a call home a day (0.4.775)".

### Task 3: Trade, and Ro's cards

**Files:**
- Create: `J/labyrinth/LowryTrade.java`
- Modify:
  - `J/labyrinth/LowryRegistry.java`: `COAT`, `CIGARETTES`, `PAPERBACK`, each stacking to 1;
  - `J/labyrinth/LowryThings.java`: `Keep` enum and `keep(Keep)`, named like the kiosk's things;
  - `tools/draw_lowry_art.py`: the three items' textures and models; `A/lang/en_us.json`;
  - `J/labyrinth/LowryPeople.java`: `talk` routes trade and cards after giving;
  - `J/labyrinth/UntilEvening.java`: `Run.given[CAST]`, saved; part 4's give to anyone else also counts here.
- Test: `J/gametest/UntilEveningTradeTests.java` (new)

**Interfaces:**
- Produces:
  - `static boolean trade(ServerPlayer p,LiteraryActor a,Run r,CompoundTag own)`;
  - `static boolean cards(ServerPlayer p,LiteraryActor a,Run r,CompoundTag own)`, which returns true if it opened the panel after the
    line;
  - `public static int given(BlockPos b,int who)`.

- [ ] **Step 1: Write the failing tests:**
  - `aBadBargainForGil`: day index 1, 3 lent crackers. Gil's panel offers the coat. "Give one thing" leaves 2 crackers and a lent
    coat; own `Traded` key 9 is 1; Gil said "That's fair."; `given(b,GIL)==1`.
  - `aGoodOneForLyle`: 6 quarters, "Give four quarters": 2 quarters, a paperback, `Traded` key 11 is 2.
  - `onlyOnce`: a second hand on Gil opens no trade panel and is talk as before.
  - `shortOfIt`: 0 food, "Give one thing": TRADE_SHORT, no coat.
  - `roAlwaysWins`: day index 1, Ro at cards, the reader with 1 lent candy. After Ro's line, "Cut": no candy, Ro's need +2,
    `LostAtCards`==1, Ro said CARDS_WON. Talked to again that day, Ro offers no cards.
- [ ] **Step 2: Run; FAIL.** **Step 3: Implement.** **Step 4: Run; PASS; the namespace (part 2's talk tests must still pass).**
- [ ] **Step 5: Commit** — "Until Evening 5: trading with the poor camp, and Ro's cards (0.4.775)".

### Task 4: Every camp's box, and being caught

**Files:**
- Modify:
  - `J/labyrinth/LowrySite.java` (`BOXES`);
  - `J/labyrinth/LowryBox.java`:
    - other camps' stocks, filled in `breakOpen`, and their blocks;
    - `eatOthers` at dawn;
    - `open` takes the box's camp;
    - the menu records `Stole` and catches at close;
    - `caught`;
    - the owed morning in `ration`;
  - `J/labyrinth/UntilEvening.java`:
    - `Run.others[4]`, `owed`, `down`, `hungry`, saved;
    - `use` passes the box's camp;
    - `days()` keeps the down readers down;
    - `dawn` clears `down`;
    - `placeCommitted` keeps a down reader down;
  - `J/labyrinth/LowryPeople.java` (the GONE lines in `talk`); `J/labyrinth/LowryTexts.java`; sound `lowry.blow`.
- Test: `J/gametest/UntilEveningTheftTests.java` (new)

**Interfaces:**
- Produces:
  - `public static @Nullable Container box(BlockPos b,LowryPeople.Camp c)`;
  - `static void caught(ServerPlayer p,Run r,LowryPeople.Camp c)`;
  - `public static boolean down(BlockPos b,UUID id)`.

- [ ] **Step 1: Write the failing tests:**
  - `everyCampHasABoxOnDayFour`: after `toDayFour`, each other camp's box stands in its cell, holding its machine's stock (40).
    Before it, their cells are empty.
  - `stealingUnseen`: everyone turned away. The reader opens Corliss's box, takes 2 and closes it. Own `Stole.CORLISS`==2, no
    `Caught`, and the reader is up.
  - `caughtAtTheBox`: Rudd faces the reader. A hand on Corliss's box opens nothing. Own `Caught`==1, and the reader is sleeping
    (down). After `dawnNow`:
    - no lap holds anything, and the reader holds no share;
    - Corliss's box has grown by 14 less what Corliss ate that morning;
    - Odile, talked to, says her GONE line.
  - `downUntilMorning`: a caught reader who stops sleeping is lying down again within 5 ticks.
  - `aSecondCatchIsAnotherMorning`: caught twice in a day. Two mornings go without shares, and the stay runs on to a third with
    shares.
  - `theOtherCampsEat`: after one more dawn, Corliss's box holds 40-12.
- [ ] **Step 2: Run; FAIL.** **Step 3: Implement.** **Step 4: Run; PASS; the namespace.**
- [ ] **Step 5: Commit** — "Until Evening 5: every camp's box, and being caught (0.4.775)".

### Task 5: The watch

**Files:**
- Create: `J/labyrinth/LowryWatch.java`
- Modify:
  - `J/labyrinth/UntilEvening.java`:
    - `Run.watch`, `watchers`, beat state, `gilHurt` (saved);
    - `lieDown` routes the end chair, and lets a watcher lie down by night;
    - `days()` counts watchers settled and ends the watch night;
    - `night` and `dawn`;
    - the payload per reader;
  - `J/labyrinth/LowryPeople.java`: `DOWN=6`, `STRIKE=7`; `seenBy` at night; `talk` routes hands during a beat;
  - `J/network/LowryRidePayload.java` (`watch`); `J/network/HouseNetwork.java` ("212");
  - `J/client/LowryRideClient.java` (the lights low); `J/client/LiteraryRenderers.java` (`DOWN` lies on the floor, `STRIKE`
    swings);
  - `J/labyrinth/LowrySite.java` (`END_CHAIR`); `J/labyrinth/LowryTexts.java`.
- Test: `J/gametest/UntilEveningWatchTests.java` (new)

**Interfaces:**
- Produces:
  - `LowryWatch.WATCH_LIMIT=2400`;
  - `static boolean take(ServerPlayer p,Run r)`;
  - `static void begin(ServerLevel l,Run r)`, `tick`, `end`;
  - `static boolean busy(Run r,int who)`;
  - `static boolean hand(ServerPlayer p,LiteraryActor a,Run r,CompoundTag own)`;
  - `public static boolean watching(BlockPos b,UUID id)`.

- [ ] **Step 1: Write the failing tests:**
  - `takingTheWatch`: one reader, day index 1, the evening (`skip` `DAY_LENGTH`).
    - A hand on the end chair puts them on watch, and the night comes.
    - Past the part 3 night (NIGHT+20 ticks) it is still night.
    - A hand on their own chair lies them down, and the dawn comes within NIGHT+5 ticks.
  - `theWatchEndsAtTwoMinutes`: the watcher never lies down; the dawn comes at `WATCH_LIMIT`.
  - `theBeatingOnDayFour`: day index 2, on watch.
    - At 40 ticks in, Gil's gesture is `DOWN` and Cope's `STRIKE`.
    - A hand on Cope: own `Beating`==2, Rudd said his stop line, and no blow follows (blows counted by a listener on `lowry.blow`
      for 60 ticks).
    - After the dawn Gil is in his seat and `gilHurt`==2.
  - `joiningIn`: a hand on Gil: own `Beating`==1.
  - `roAtTheBox`: day index 3, on watch, facing the box. Within 400 ticks the box has one thing fewer and own `SawRoAtBox`==1.
  - `nightsNobodyWatches`: no watcher, day index 3. After `dawnNow` the box holds one fewer than the ration left. At index 2, `gilHurt`
    is 1 after the dawn.
  - `noWatchAtNothing`: gauge 0. A hand on the end chair lies them down, with WATCH_FAINT.
  - `seenByAWatcher`: two readers, B on watch by night facing A. `seenBy(A)` is -2. With B asleep instead, it is -1.
- [ ] **Step 2: Run; FAIL.** **Step 3: Implement.** **Step 4: Run; PASS; the namespace.**
- [ ] **Step 5: Commit** — "Until Evening 5: the watch, the beating and Ro's hand in the box (0.4.775)".

### Task 6: Release

**Files:**
- `gradle.properties` (0.4.775);
- `README.md` (entry; 0.4.774 → Previous, 0.4.773 → Earlier);
- `docs/UNTIL_EVENING_0_4_775.md` (new);
- `docs/UNTIL_EVENING_PROPOSAL.md` (part 5 built);
- `docs/MULTIPLAYER_AUDIT.md` (entry).

- [ ] **Step 1:** Write the doc and the entries.
- [ ] **Step 2:** Run the full gate (`rel_gate.sh`): the quick gate, the namespace, the three sweeps, and the architecture check
  alone.
- [ ] **Step 3: Commit** — "Until Evening, part 5: the phones and quarters, trade, the watch, theft (0.4.775)". Push.

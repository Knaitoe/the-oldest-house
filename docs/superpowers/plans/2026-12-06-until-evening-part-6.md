# Until Evening, part 6: day 10 to day 17 — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** The stay's long middle at Lowry Transfer:

- the people have words of their own for every day, not only days 1 and 2;
- from day 10 people die: the reader's camp by its hunger and the cold, the other camps as their fortunes go, and Walt in the
  night after day 17 whatever the reader does;
- the staff door opens by its key until day 14, when it is broken in and the fed camp takes the rooms behind it; from day 10,
  Benny goes to it after dark and is let in;
- on day 14 Rudd makes his one offer to a reader who has taken more than their share;
- the power goes the night after day 14, and on day 17 the camps keep bin fires, fed with what will burn, journal pages and Walt's
  letter included;
- pages written at Lowry are headed with the board's days, and pages burned are gone for good;
- on day 17 Walt asks a reader to see his letter home and gives the camp his leave, and Ada asks her own people to use her.

Each act is recorded for part 8's account.

**Architecture:**

- `LowryTexts` grows the day lines to every day index 0 to 6, with the room's talk and the lines about the dead.
- `LowryDeaths` (new) keeps who is gone (`Run.gone`), decides the deaths at each dawn, and is read by `LowryPeople.spot` through
  a new `State.gone` mask, by the shares (`LowryBox`), and by the other camps' eating.
- `LowryStaff` (new) holds the key, the staff door, the rooms' fittings, the fed camp's move and Rudd's table.
- `LowryWatch` gains the third night: Benny at the staff door.
- `LowryFire` (new) holds the power, the bins and burning; the journal package gains `TornPages.burn`, and `Journals.where/day`
  learn Lowry.
- `LowryLetter` (new) holds Walt's letter, his leave and Ada's.

**Tech Stack:** NeoForge 21.1.251, Minecraft 1.21.1, Java 21; `tools/draw_lowry_art.py`, `tools/generate_lowry_audio.py`; NeoForge
game tests.

**Spec:** `docs/UNTIL_EVENING_PROPOSAL.md`:

- "Days and sleep" (the table's days 10, 14 and 17), "Hunger" (the cold), "What the reader does" (burn, the staff door), "The
  people" (all), "Endings" (Rudd's table), "More than one reader";
- "Builder's calls" (Walt is always the plate; who feeding can save; Daniel carried out; the watch's third night; Rudd's table is
  moving in);
- "Decisions" 4 (journal pages really lost), 5 (Rudd's table), 8 (the boy);
- "How it would be built" part 6.

Parts 1 to 5: `docs/UNTIL_EVENING_0_4_770.md` to `_775.md`. `J/` = `src/main/java/io/github/knaitoe/theoldesthouse/`,
`A/` = `src/main/resources/assets/the_oldest_house/`.

## Global Constraints

- Version 0.4.776 (`gradle.properties`). Layout unchanged.
- Protocol 212 → 213 (`HouseNetwork`): the ceiling light gains an unlit stage, three items, two sounds.
- Still not dealt, and no Witness source until part 8.
- Nothing of a body is drawn, and no death is shown: the dead are gone at a dawn, and someone says so.
- Lowry's lent things never leave with a reader; Walt's letter is not lent (part 8 keeps it).
- Copy: American spelling; plain words; they/them for anyone unnamed; never say how the reader feels.

## Review Focus

1. **Who lives:**
   - Ro and Benny always reach day 19; Walt always reaches day 17's night and never after;
   - Odile, Mrs. Tran and Daniel die only by their gauges, never before day 10;
   - a dead person is never seen again, never fed a share, never counted in a camp's eating.
   (Tasks 2, 5)
2. **The staff door is never a trap:**
   - a reader inside the rooms can always get out, with or without the key;
   - it never shuts on anyone;
   - from day 14 it stays open.
   (Task 3)
3. **Rudd's table:**
   - offered once, only to a reader who took more than their share;
   - the box moves whole and once;
   - a reader at the table is fed and no longer counted by the camp, in company too.
   (Task 4)
4. **Burning:**
   - only what the bin takes burns, one thing a hand;
   - a burned journal page is gone from the journal for good, and nothing else of the journal changes;
   - the letter burns once.
   (Tasks 5, 6)
5. **Saved and logged back in:**
   - who is gone, the power, the bins' fuel, the shelf, the map, the key, the letter and the table survive a save and a reload;
   - a reader logging back in wakes where the stay puts them.
   (all)

---

## Fixed values

**Day lines** (`LowryTexts.SAID`, `DAYS=7`): each of the thirteen named has at least two lines for each day index 2 to 6, in
turn, the last said again, never the same as an earlier day's. What they turn on:

| Who | 4 | 7 | 10 | 14 | 17 |
|---|---|---|---|---|---|
| Walt | the letter's page count | his daughter's age when he left | the cold in his chest | writing smaller to make the paper last | asks no one anything (his request is LowryLetter's) |
| Odile | the count, and the beating | rationing the boy first | half shares | her own share given | the cold, the boy |
| Benny | the ridge | Marisol | the staff door is warm | Marisol (a different story from day 1's) | Marisol, changed again: there is no one at the station |
| Ro | the beating | his cards | the box is lighter | the fed camp | who is left |
| Mrs. Tran | the boy sleeping | the boy asking | the boy quiet | the boy | the boy |
| Daniel | is it evening | a dream of food | is it still night | nothing at all ("") is not allowed: one short line | one short line |
| Rudd | every bus for itself | trade is good | the staff room | his table | "Let's all stay friends." |
| Dena | Hollis | Hollis | warm in there | warm in there | Hollis |
| Cope | one word | one word | one word | one word | one word |
| Gil | by `gilHurt`: 1 his ribs; 2 somebody stood up for him (days 7 on); day 4: his brother | | | | |
| Marnie | her father | the cigarettes | the cut | the cut | |
| Lyle | the outlet | the paperback | the phone | the fed camp's door | |
| Ada | the beating | offers to pool ("We could put the two boxes together.") | Ruth, carried out | the staff door | her own people (her request is LowryLetter's) |

Gil's lines for days 7 to 17 come in two sets, `GIL_HURT` and `GIL_STOPPED`, chosen by `Run.gilHurt` (2 stopped, otherwise hurt).

**Room talk** (`LowryTexts.ROOM`, days 2 to 6): four to six lines a day, by the named or the crowd, the same "here"/"gone" rule.
Day 10's include Ruth carried out; day 14's the staff door broken in; day 17's the power, and a camp raided for its books.

**Deaths** (`LowryDeaths`; at each dawn, after the fall and before the shares; `Run.gone`: who → `{day index, cause}`, saved
"Gone"; causes `HUNGER=1`, `COLD=2`, `SICK=3`, `CUT=4`):

- From the dawn into day index 4: Odile, Mrs. Tran and Daniel each die at gauge 0 (`Run.need`), cause HUNGER, or COLD when the
  cold took them there (below).
- Walt dies at the dawn into index 7, cause SICK, always; never before.
- Ro and Benny never die: their gauges never fall below 1.
- Ruth (`GANNETT_B`) dies at the dawn into index 4, cause COLD, always.
- Gil dies at the dawn into index 5, cause HUNGER, if `gilHurt` is 1 and `given[GIL]` is 0.
- Marnie walks down the cut at the dawn into index 6, cause CUT, if `given[MARNIE]` is 0 and no reader traded with her.
- Lyle, Rudd, Dena, Cope, Ada and the crowd do not die in this part (part 7 has day 19).
- A dead person's `spot` is null; they get no share; Odile dead, Walt gets one share only; the other camps eat for their living.
- The day after a death, its line is the day's first room line, once, said by the first living of its speakers:

| Who died | Said by | Line |
|---|---|---|
| Odile | Walt, else Ro | "Odile's gone. Every morning she gave me hers. Every morning." |
| Mrs. Tran | Odile, else Walt | "Mrs. Tran went in the night. Somebody has to tell the boy." |
| Daniel | Mrs. Tran, else Odile, else Walt | "I carried him out. He didn't weigh anything." |
| Ruth | Ada | "We carried Ruth out to the cut. The cold, in the night." |
| Gil | Lyle, else Marnie | "Dad didn't wake up. It was his ribs, I think. Or it wasn't." |
| Marnie | Lyle | "Marnie went down the cut. She said she'd send somebody." |
| Walt | (part 7) | |

**The staff door and its rooms** (`LowryStaff`):

- The key: from day 1 to day 10 (indexes 0 to 4), once the bay doors are down, a hand on the shutter when the drawer has nothing
  for that hand (its roll taken, or a day after day 1) finds the key, once a copy: lent `lowry_key`, `KEY="On a hook inside the
  window hangs a key on a tag: STAFF."` After: as before.
- The staff door (the iron door at `LowrySite.STAFF_DOOR`, routed by a block-use event):
  - before day 14, from the waiting room: with a lent key of this run it opens; without, `LOCKED="It's locked."`;
  - from inside the break room or office it always opens;
  - it shuts 60 ticks after it last opened, but never while anyone is in its doorway (rechecked every 20 ticks);
  - from the dawn into index 5 it is broken in: open for good, and a hand does nothing.
- The rooms' fittings (`Run.shelf=6`, `Run.map`, saved):

| Fitting | A hand |
|---|---|
| PAPERBACKS | lends one `lowry_paperback` (the trade's item) while the shelf has any: `SHELF="A paperback from the shelf."`; empty: `SHELF_EMPTY="The shelf is bare."`. At the dawn into index 6 the shelf is raided bare. |
| ROUTE_MAP | once a copy, lends `lowry_route_map`: `MAP="A route map of the state, in a frame. Lowry isn't on it."`; after: `MAP_GONE="Only the frame's mark on the wall."` |
| PAPERS | `LISTS="Passenger lists for four buses. Your name is on one, typed."` |
| MIC | `MIC="The microphone stands on the desk, its light on. Nobody is at it."`; without power, "…its light off." |
| KETTLE | `KETTLE="The kettle is still warm."`; without power, `"The kettle is cold."` |
| LOCKERS | `LOCKERS="The lockers are shut. One has a name tape: DISPATCH."` |

- The fed camp: from day index 5, Corliss's six are in the break room (their chairs empty): Rudd at the kettle, Cope by the door,
  Dena and the three of the crowd on the couch and the floor (positions in Task 3).

**Benny at the staff door** (`LowryWatch`, nights after day index 4 and later; the night after day 7 stays Ro's):

- At 40 Benny stands and walks round the north end of the Ashby rows and down the west aisle to the door's waiting-room side,
  `(-14.5,0,-166.5)`; the knock (`lowry.knock`); 30 ticks on the door opens, he goes in to `(-17.5,0,-166.5)`, and it shuts behind
  him (before day 14). 300 ticks later it opens, he comes back the same way, it shuts, and he dozes in his chair.
- A watcher who can see him as the door opens: own `"SawBennyLetIn"` += 1. A hand on him while he is up: `BENNY_NIGHT="Go back
  to sleep."`
- He is fed inside: his gauge +8 that night, watched or not.
- Ro still takes his one thing from the box every night from day 7, unseen at the dawn when the night is not his.

**Rudd's table** (`LowryStaff`; day index 5):

- A reader who has ever taken more than their share (own `TookMore`>0, or any `TookFrom`, or any `Stole`), with a hand on Rudd,
  once a stay: `TABLE="There's room inside. It's warm, and there's something hot every night. All it costs is your camp's box."`,
  replies "Bring the box" and "No".
- Bring the box: everything in the reader's camp's box goes into Corliss's box; own `"Table"`=the day index; `Run.table` gains
  them (saved). Rudd: `"Welcome in. Let's all stay friends."` No: Rudd: `"Suit yourself."`, own `"TableRefused"`.
- At the table: at each dawn they wake standing in the break room at `(-23.5,0,-164.5)`, their gauge filled to 20, told
  `FED="Cope sets a plate down in front of you. It's hot."`, own `"AteAtTable"` += 1; the camp sets out no share for them; they lie
  down on any chair as before.

**The power and the fires** (`LowryFire`):

- The power goes at the night's start after day index 5 (or at the next dawn if missed): every `CEILING_LIGHT` in the copy turns
  to stage 1 (unlit, light 0), the sound `lowry.power`, `Run.power=false` (saved). The client's hum stops while the payload's day
  is 6. Broken machines (stage 1) give no light.
- At the dawn into index 6 a bin (`BIN`, stage 1, light 14) stands at each camp: Ashby `(-12,0,-173)`, Corliss `(12,0,-161)`,
  Sumner Falls `(1,0,-174)`, Gannett `(-11,0,-162)`, each placed only on air.
- The reader's camp's bin has `Run.fuel=5` (the camp's slats). A hand on it holding something that burns burns one of it,
  `fuel`+=1, with the campfire crackle and a flame. What burns: `lowry_paperback`, `lowry_route_map`, `lowry_coat`,
  `lowry_cigarettes`, a torn journal page, Walt's letter. Anything else: `BIN_NO="That won't burn."`
- Own `"Burned"` compound by kind ("paperback", "map", "coat", "cigarettes", "page", "letter"), += 1 each.
- At the dawn into index 7, before the deaths: with `fuel` < 8 the cold takes 4 more from each of the six still alive (Ro and Benny
  not below 1); the bins go cold (stage 0).

**The journal:**

- `Journals.where(p)` reads `"Lowry Transfer"` and `Journals.day(p)` the board's day while the reader is in a stay past the bay
  doors (`UntilEvening.journalDay(p)` > 0).
- `TornPages.burn(MinecraftServer,Ref)`: the torn page is removed from the book for good (not put back in its stub); the stub
  stays torn; the item is used up. True if it was a live page.

**The letter and the leave** (`LowryLetter`; day index 6):

- A hand on Walt, once a copy, to the first reader: `LETTER_ASK="It's to my daughter. Her address is on it. Will you see that it
  gets to her?"`, replies "I will" and "I can't". "I will": the letter (`lowry_letter`, not lent, stacks to 1, custom data the run
  and `Finished`, true if anyone ever gave Walt something to eat), own `"Letter"`=1, `Run.letter`=the reader. Walt: `"Thank
  you."` "I can't": Walt: `"All right."`, and he asks no one else that day but this reader again.
- Walt's leave, at day time 1800: aloud from his seat, `LEAVE="Listen, all of you. When I go, and I'm going, use me. I mean it.
  Feed the boy."` Each reader in earshot (24 blocks) and not asleep: own `"HeardLeave"`=1.
- Ada's, at day time 2400: `ADA_USE="If I go before you, use me. I'm telling you now so you'll know I meant it."` In earshot: own
  `"HeardAda"`=1.
- The letter burns in a bin like anything else: own `"Burned"."letter"`, and `Run.letter` is kept (who was given it).

---

### Task 1: The people's words for days 4 to 17

**Files:** `J/labyrinth/LowryTexts.java` (`DAYS=7`, `SAID`, `ROOM`, `GIL_HURT`, `GIL_STOPPED`); `J/labyrinth/LowryPeople.java`
(`talk` picks Gil's set). Test: `J/gametest/UntilEveningPeopleTests.java`.

**Interfaces:** Produces `LowryTexts.said(int day,int who,int heard)` over indexes 0 to 6; `LowryTexts.gil(boolean stopped,int
day,int heard)`.

- [ ] **Step 1: Failing tests:**
  - `everyDayHasItsOwnWords`: for each named person and each day index 2 to 6, `said(day,who,0)` is non-empty and differs from
    every earlier day's lines (pure, no world).
  - `gilRemembers`: day index 3, `gilHurt` set to 2 through the test hook `LowryWatch.gilHurt(b,2)`: a hand on Gil (after his
    trade offer is declined) hears a `GIL_STOPPED` line; with 1, a `GIL_HURT` line.
- [ ] **Step 2: Run; FAIL. Step 3: Implement. Step 4: Run; PASS; the namespace.**
- [ ] **Step 5: Commit** — "Until Evening 6: the people's words for every day (0.4.776)".

### Task 2: The dead

**Files:** Create `J/labyrinth/LowryDeaths.java`. Modify `UntilEvening.java` (`Run.gone`, save/restore "Gone", `state`, `dawn`),
`LowryPeople.java` (`State.gone`, `spot`), `LowryBox.java` (`ration`, `eat`, `eatOthers`, the six's floor). Test:
`J/gametest/UntilEveningDeathTests.java` (new).

**Interfaces:**
- Produces: `public static boolean gone(BlockPos b,int who)`; `public static int diedOn(BlockPos b,int who)` (day index, -1);
  `public static int cause(BlockPos b,int who)`; `static void dawn(ServerLevel l,Run r)` (after the fall, before the shares);
  `static String said(Run r)` (the day's death line, or null).
- `LowryPeople.State` gains `long gone` (bit `who`).

- [ ] **Step 1: Failing tests:**
  - `odileGoesFirstIfNobodyFeedsHer`: to day index 4 by dawns; Odile is gone (`gone`, `find` null, `diedOn`==4, cause HUNGER);
    Walt's death line is the day's first room line.
  - `feedingKeepsHer`: three things given to Odile on each of days 4 and 7; she is alive on day 10.
  - `theBoyCanDie`: Daniel's gauge set to 0 before the dawn into index 5; after it he is gone, and Mrs. Tran says "I carried him
    out. He didn't weigh anything."
  - `roAndBennyLive`: their gauges set to 0; after three dawns both are in their seats.
  - `waltDiesAfterSeventeen`: alive through the dawn into index 6 at gauge 0; gone at the dawn into index 7, cause SICK.
  - `theDeadHaveNoShare`: Odile gone; the next morning's shares leave her lap empty and Walt has one share.
  - `ruthAndGil`: at index 4 Ruth is gone; with `gilHurt` 1 and nothing given, Gil is gone at index 5; with one thing given, he is
    not.
- [ ] **Step 2: Run; FAIL. Step 3: Implement. Step 4: Run; PASS; the namespace.**
- [ ] **Step 5: Commit** — "Until Evening 6: the dead (0.4.776)".

### Task 3: The staff door, its key and its rooms

**Files:** Create `J/labyrinth/LowryStaff.java`. Modify `UntilEvening.java` (`use` routes the room fittings; `Run.key`, `shelf`,
`map`, `doorOpenAt`, saved; the door's tick; dawn into index 5), `LowryQuarters.java` (`shutter` gives the key),
`LowryPeople.java` (Corliss in the break room from index 5), `LowryRegistry.java` (`KEY`, `ROUTE_MAP`), `LowryTexts.java`,
`tools/draw_lowry_art.py` + item models, textures and lang. Test: `J/gametest/UntilEveningStaffTests.java` (new).

**Interfaces:** Produces `static boolean door(ServerPlayer p,Run r)` (true when the hand was taken), `static boolean fitting(...)`,
`static boolean open(ServerLevel l,Run r)` (whether the door stands open), `static void tick(ServerLevel l,Run r)`, `static void
brokenIn(ServerLevel l,Run r)`; positions `STAFF_SPOTS` by who.

Fed camp positions (from the base; yaw; gesture): Rudd `(-18.5,0,-168.5)`, 90, STAND; Cope `(-17.5,0,-165.5)`, -90, STAND; Dena
`(-21.5,0,-164.5)`, 0, SIT; `CORLISS_A` `(-19.5,0,-161.6)`, 180, SIT; `CORLISS_B` `(-18.5,0,-161.6)`, 180, DOZE; `CORLISS_C`
`(-24.5,0,-166.5)`, -90, STAND.

- [ ] **Step 1: Failing tests:**
  - `theKeyOnTheHook`: day index 1, a hand on the shutter lends the key with `KEY`; a second hand does not lend another.
  - `lockedWithoutIt`: day index 2, a hand on the staff door without the key: `LOCKED`, the door shut; with it: open.
  - `itShutsBehindYou`: opened, the reader steps into the break room; 80 ticks later the door is shut, and a hand from inside
    opens it without the key.
  - `neverOnAnyone`: a reader standing in the doorway; 200 ticks on, the door is still open.
  - `theRooms`: shelf, map (twice), lists, microphone, kettle and lockers give their lines and lent things.
  - `brokenInOnFourteen`: to index 5 by a dawn: the door open, a hand does nothing; Rudd at his spot in the break room.
- [ ] **Step 2: Run; FAIL. Step 3: Implement. Step 4: Run; PASS; the namespace (part 1's door-shut tests still pass).**
- [ ] **Step 5: Commit** — "Until Evening 6: the staff door, its key and the rooms behind it (0.4.776)".

### Task 4: Benny at the door, and Rudd's table

**Files:** Modify `LowryWatch.java` (the night from index 4), `LowryStaff.java` (the table), `UntilEvening.java` (`Run.table`,
saved; `dawn` wakes table readers in the break room; shares skip them), `LowryBox.java` (`ration` skips table readers),
`LowryPeople.java` (`talk` routes Rudd's offer), `LowryRegistry.java` + `tools/generate_lowry_audio.py` (`lowry.knock`). Test:
`J/gametest/UntilEveningWatchTests.java` (two more), `J/gametest/UntilEveningStaffTests.java` (three more).

**Interfaces:** Produces `public static boolean atTable(BlockPos b,UUID id)`.

- [ ] **Step 1: Failing tests:**
  - `bennyLetIn` (watch): day index 4, on watch facing the door; Benny reaches the door, it opens, own `SawBennyLetIn`==1; he is
    back in his seat before the night's end.
  - `bennyFedUnwatched` (watch): his gauge set to 1 at index 4; after the dawn it is above 1.
  - `noTableForTheHonest`: day index 5, a reader who never took more: a hand on Rudd is his day's line.
  - `theTable`: a reader with own `TookMore`=1; a hand on Rudd, "Bring the box": the camp's box is empty, Corliss's box holds
    what it held, own `Table`==5; after the dawn they are in the break room, gauge 20, with `FED`, and they had no share set out.
  - `onlyOnce`: "No", then a hand on Rudd again: no offer.
- [ ] **Step 2: Run; FAIL. Step 3: Implement. Step 4: Run; PASS; the namespace.**
- [ ] **Step 5: Commit** — "Until Evening 6: Benny at the staff door, and Rudd's table (0.4.776)".

### Task 5: The power, the bins and burning

**Files:** Create `J/labyrinth/LowryFire.java`. Modify `LowryBlock.java` (`CEILING_LIGHT` two stages; `light` by stage for
`CEILING_LIGHT`, `BIN` and `MACHINE`; the bin's flame and crackle on the client), `UntilEvening.java` (`Run.power`, `fuel`, saved;
`night`, `dawn`; `use` routes `BIN`), `J/journal/TornPages.java` (`burn`), `J/client/LowryRideClient.java` (no hum on day 6),
`LowryRegistry.java` + `tools/generate_lowry_audio.py` (`lowry.power`), blockstates and art. Test:
`J/gametest/UntilEveningFireTests.java` (new); `J/gametest/JournalTests.java` (`burnedPagesAreGone`).

**Interfaces:** Produces `public static boolean power(BlockPos b)`, `public static int fuel(BlockPos b)`, `static boolean burn(ServerPlayer
p,Run r,BlockPos at)`, `public static boolean TornPages.burn(MinecraftServer s,TornPages.Ref ref)`.

- [ ] **Step 1: Failing tests:**
  - `thePowerGoes`: the night after index 5: every ceiling light in the waiting room unlit (light 0); `power` false.
  - `binsOnSeventeen`: at index 6 four bins stand lit; the reader's has fuel 5.
  - `whatBurns`: a paperback burns (fuel 6, own `Burned.paperback`==1); a cracker does not (`BIN_NO`).
  - `aPageBurnsForGood` (fire): a torn journal page burned: `TornPages.where` null, the journal's page blank, the stub torn, own
    `Burned.page`==1.
  - `theCold`: fuel left at 5; the six's gauges set to 4; after the dawn into index 7 Daniel, Mrs. Tran and Odile are gone (cause
    COLD), Ro and Benny alive at 1.
  - `burnedPagesAreGone` (journal): `TornPages.burn` on a live page returns true; on a copy, false; the page is not reclaimable.
- [ ] **Step 2: Run; FAIL. Step 3: Implement. Step 4: Run; PASS; the namespace and `JournalTests`.**
- [ ] **Step 5: Commit** — "Until Evening 6: the power goes, and the bins burn what is given them (0.4.776)".

### Task 6: The journal's days, Walt's letter, and the leave

**Files:** Create `J/labyrinth/LowryLetter.java`. Modify `J/journal/Journals.java` (`where`, `day`), `UntilEvening.java`
(`journalDay`, `Run.letter`, saved; `days()` calls `LowryLetter.tick`), `LowryPeople.java` (`talk` routes Walt's request),
`LowryRegistry.java` (`LETTER`), art, lang. Test: `J/gametest/UntilEveningLetterTests.java` (new).

**Interfaces:** Produces `public static int UntilEvening.journalDay(ServerPlayer p)` (the board's day, or 0), `public static
@Nullable UUID LowryLetter.holder(BlockPos b)`.

- [ ] **Step 1: Failing tests:**
  - `headedWithTheBoardsDay`: at index 3, a page written through `OwnHand.write` is begun at "Lowry Transfer", day 7.
  - `waltsLetter`: index 6, a hand on Walt: "I will"; the reader holds a letter that is not lent; own `Letter`==1; a second reader
    is not asked.
  - `finishedIfFed`: a thing given to Walt on day 4; the letter's `Finished` is true; unfed, false.
  - `theLeave`: at day time 1800 a reader near Walt has own `HeardLeave`==1; a reader lying down does not.
  - `adaAsks`: at 2400 a reader near Ada has own `HeardAda`==1.
  - `theLetterBurns`: the letter burned in the bin: gone from the reader, own `Burned.letter`==1.
- [ ] **Step 2: Run; FAIL. Step 3: Implement. Step 4: Run; PASS; the namespace.**
- [ ] **Step 5: Commit** — "Until Evening 6: the journal's days, Walt's letter and the leave (0.4.776)".

### Task 7: Release

**Files:** `gradle.properties` (0.4.776); `README.md` (entry; 0.4.775 → Previous, 0.4.774 → Earlier); `docs/UNTIL_EVENING_0_4_776.md`
(new); `docs/UNTIL_EVENING_PROPOSAL.md` (part 6 built); `docs/MULTIPLAYER_AUDIT.md` (entry).

- [ ] **Step 1:** Write the doc and the entries.
- [ ] **Step 2:** Run the full gate (`rel_gate.sh`).
- [ ] **Step 3: Commit** — "Until Evening, part 6: day 10 to day 17 (0.4.776)". Push.

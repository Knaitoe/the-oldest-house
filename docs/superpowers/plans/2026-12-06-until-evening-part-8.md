# Until Evening, part 8: the account, Witness, keepsakes, more than one reader, the content note — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Finish Until Evening:

- the account, *"The account: Lowry Transfer"*, written from the recorded facts and put in the reader's hands as the coach's door
  opens on the hall;
- Until Evening as a Witness source (survival), resolved by riding out (`ate_at_lowry`, `went_out_hungry`); walking the cut
  resolves nothing;
- the House deals it, once; the finished door is a plain passage;
- the content note, on the door, before the bus;
- the keepsakes: the stub (part 7), a quarter, and Walt's letter, with a pay phone in the manor's hall that takes the quarter and
  rings four times, and a mailbox on the porch that takes the letter, gone the next morning;
- afterwards, once: the loudspeaker's chime, far off, on a rare night in a House bed;
- more than one reader: the camp speaks of a reader who walked the cut, the account names them, and the Witness line names who rode
  out together.

**Architecture:**

- `LowryAccount` (new, `J/labyrinth`): the facts kept at the bus out, the account's lines, the Witness line, and the ending given
  (book, Witness, Completed). `LowryTexts.account` builds its book from `LowryAccount.lines`.
- `LowryKeepsakes` (new, `J/labyrinth`): the quarter kept at the bus out; the manor's pay phone and mailbox (their hands, the
  rings, the post), and fitting them into a manor built before 0.4.778. `HouseholdFurnitureBlock.Kind` gains `PAY_PHONE` and
  `MAILBOX`; `HouseInteriors` places them in new manors.
- `LowryAfter` (new, `J/labyrinth`): the chime.
- `UntilEvening` gains the content note's hold on the first leg; `LowryOut.out` calls the account; `LowryOut.walked` tells the
  others; `LowryPeople` speaks of it; `CoopAccounts` registers the coda.

**Tech Stack:** NeoForge 21.1.251, Minecraft 1.21.1, Java 21; NeoForge game tests.

**Spec:** `docs/UNTIL_EVENING_PROPOSAL.md`: "Endings", "The bus out, and one night", "The account, Witness and what is kept",
"More than one reader", "Content", "Decisions" 7, 9, 10 and the ending; "How it would be built" part 8. Parts 1 to 7:
`docs/UNTIL_EVENING_0_4_770.md` to `_777.md`. `J/` = `src/main/java/io/github/knaitoe/theoldesthouse/`, `A/` =
`src/main/resources/assets/the_oldest_house/`.

## Global Constraints

- Version 0.4.778 (`gradle.properties`). Layout unchanged (`LabyrinthPlace` bounds, `HouseLayout.LAYOUT_VERSION` 2).
- Protocol 214 → 215 (`J/network/HouseNetwork.java`): two new block states of `household_furniture`.
- Witness pool 97 → 98, required stays 33 (capped), literary places 73 → 74 (`J/gametest/WitnessPool.java`, with a history line).
- Until Evening stays `ONE_SHOT`: dealt until Completed, never after. Walking the cut sets no Ready, no Outcome, no Completed.
- The account draws no conclusion: it gives the board's count and the receipt's date side by side and says nothing about them.
  Nothing of a body is named; the meat at Rudd's table is never named.
- Lowry's lent things never leave with a reader. The account book, the kept quarter, the stub, the receipt, the plate, Rudd's bar
  and Walt's letter are not lent.
- Copy: American spelling; plain words; they/them for anyone unnamed; readers named by player name; never say how the reader feels.

## Review Focus

1. **A full inventory at the bus out.** The reader goes home through the House's fade; a book dropped at their feet would be left in
   the copy. Expected: the account is owed and given at the hall once there is room. Test: `theAccountWaitsForRoom` (Task 1).
2. **The bus out handling a reader twice.** `LowryOut.out` returns early while the House is busy and runs again next tick.
   Expected: one book, one Witness resolution, one kept quarter. Test: `oneAccountOnly` (Task 1), `oneQuarterOnly` (Task 3).
3. **A reader who walked the cut and is dealt the story again.** Expected: dealt, a new ride, their account from the new stay only;
   after riding out, never dealt again. Test: `theCutResolvesNothing` (Task 1).
4. **A reader joining a ride already moving, who has not read the note.** Expected: the note opens for them and the first leg's
   clock stands for everyone in the copy until they have read it; a reader who has read it once never sees it again. Test:
   `aNoteBeforeTheBus`, `readOnce` (Task 2).
5. **A manor built before 0.4.778, or one whose hall has been changed.** Expected: the pay phone and the mailbox are fitted once,
   only into empty cells of a manor whose hall stand is where the builder put it, in both the inside and the outside copy, and
   never again. Test: `oldManorsAreFittedOnce` (Task 3).

---

### Task 1: The account, given on the bus out; Witness; dealt

**Files:**
- Create: `J/labyrinth/LowryAccount.java`
- Modify: `J/labyrinth/LowryTexts.java` (`account`), `J/labyrinth/LowryOut.java` (`out`), `J/labyrinth/UntilEvening.java`
  (`dealable`, `STAY`), `J/labyrinth/WitnessAccount.java` (`Story.UNTIL_EVENING`, its line in the account),
  `J/gametest/LiteraryTests.java` (l.710-711), `J/gametest/WitnessPool.java`
- Test: `J/gametest/UntilEveningAccountTests.java` (new, holder `MOD_ID+"_until_evening"`, `@AfterBatch` → `UntilEveningTests.close()`)

**Interfaces:**
- Consumes: `LowryOut.ending(own)`, `LowryDeaths.gone/diedOn/cause` (run form), `UntilEvening.BOARD`, `Run.stand`, `Run.rideDay`,
  `LowryLast.ours(s,run)`, `LowryThings.date(day)`, `LiteraryTexts.ending`, `WitnessAccount.resolve`.
- Produces:
  - `static void facts(UntilEvening.Run r,ServerPlayer p,CompoundTag own)`: own `"Camp"` (compound, `Integer.toString(who)` →
    int array `{dayIndex,cause}` for each of the Ashby six and Lyle gone), `"StandBy"` (`r.stand`), `"ReceiptDay"` (the custom
    `"Day"` of the reader's receipt of this run, absent with no receipt), `"PlateOut"` (1 when carrying this stay's plate).
  - `public static List<String> lines(CompoundTag own)`: the account's paragraphs.
  - `static void complete(ServerPlayer p,CompoundTag own)`: idempotent on `"Completed"`; sets `"Ready"`, `"Outcome"` (=
    `own.getString(LowryOut.ENDING)`), gives the book or sets `"AccountOwed"`, resolves Witness, sets `"Completed"` and
    `setCompleted`.
  - `public static String witness(CompoundTag own,String text)`.
  - `LowryOut.out`: `facts` → `ending` → `complete`, before the House takes them.

- [ ] **Step 1: Write the failing tests**

```java
/** Out to the hall: the account in their hands, opening "One night at Lowry Transfer."; Witness resolved; the story finished. */
theAccountInTheirHands: ridingOut(1 reader, plate eaten) → home →
  book titled "The account: Lowry Transfer" not lent; first page starts "One night at Lowry Transfer.";
  own Completed && Outcome=="ate_at_lowry"; WitnessAccount.has(d,id,Story.UNTIL_EVENING); !LiteraryVignettes.canDeal(d,p,P)
/** With no room in their inventory, the account waits and is in their hands at the hall once there is room. */
theAccountWaitsForRoom: inventory filled with unlent stone before the doors → home → no book; own AccountOwed;
  clear a slot → within 20 ticks the book, AccountOwed gone
/** out() twice for one reader: one book, one resolution. */
oneAccountOnly: LowryAccount.complete(p,own) twice → books==1
/** The account's lines from the record (no ride): */
theAccountSaysWhom: own {Committed, Kiosk COFFEE, Plate 1, AtePlate 1, LowryEnding ate_at_lowry, TookCandy 1, ReceiptDay 40}
  → lines contain "Benny brought me a plate from the fire. He said it was Walt, and that Walt said yes. I ate it."
  and "The board over the bay said 19." and "My receipt from the last stop says 02/10, 11:52 PM."
  and the last line ends "I took it."
theTableIsNeverNamed: own {Table 14, AteAtTable 1} → a line "On day 14 Rudd gave me a chair at his table in the staff room, and I ate
  there. Nobody said what it was."; no line names meat
fedEverybody (Decision 10): own {LowryEnding went_out_hungry, Fed {0..5:1}} → contains
  "Each of the six I sat with had food from my hands at least once. I went out hungry."; with Fed missing "5" → "I went out hungry."
/** Walking the cut: no Witness, not finished, still dealt. */
theCutResolvesNothing: walkedTheCut's path → !Completed && !Ready && Story not resolved && UntilEvening.dealable && canDeal
```

LiteraryTests l.710: replace the 0.4.770 assertion with `WitnessAccount.Story.of("until_evening")==Story.UNTIL_EVENING&&kind
"survival"&&UntilEvening.dealable(data,player)`, comment "0.4.778: Until Evening has its account, and is a source of the survival
kind."; drop `place!=UNTIL_EVENING` from the loop. WitnessPool: `SOURCES=98,REQUIRED=33,LITERARY=74`, history
` * 0.4.778, Until Evening: 98 / 33 / 74.`

- [ ] **Step 2: Run them to watch them fail** — `ue_one.sh` with the seven. Expected: compile errors for `LowryAccount`, then FAIL
  (no book, Story null).

- [ ] **Step 3: Implement.**
  - `Story.UNTIL_EVENING("until_evening","Until evening","survival","I rode a night coach into a snowstorm and stepped down at a
    terminal where the road had closed. The board counted nineteen days. My receipt was dated the night I rode in.")`, after the
    last entry; the account's per-story line: `story==Story.UNTIL_EVENING?LowryAccount.witness(personal(UNTIL_EVENING),story.text)`
    → text + `" I ate there."` (ate_at_lowry) / `" I went out hungry."` (went_out_hungry).
  - `UntilEvening.dealable` → `true`. `STAY` gains `|StandBy|Camp|ReceiptDay|PlateOut`.
  - `complete`: book = `LiteraryTexts.ending(name,PLACE,own)`; `p.getInventory().add` or `"AccountOwed"`. A `ServerTickEvent`
    every 10 ticks gives the owed book to a reader outside the place with a free slot.
  - `lines(own)`, in order (each a paragraph; a clause only when its fact is there):
    1. "One night at Lowry Transfer."
    2. the ride and the kiosk: part 1's two sentences, unchanged.
    3. "At Lowry Transfer I stepped down onto the bay, and the coach door shut behind me. The road was closed. I sat with the people
       off the Ashby coach: Walt, Odile, Benny, Ro, Mrs. Tran and Daniel." (not committed: part 1's "I went back up the aisle…", and
       stop.)
    4. food: "I gave food to {names of Fed}." / "I gave nobody food."; TookMore → "I took more than my share from our box.";
       Stole → "I took from the {camp} box." per camp; Caught → "I was caught at it {once|twice|N times}."; Traded → "I made a
       bargain with {names}."; LostAtCards → "I lost at cards."; Table → the table line; TableRefused → "Rudd offered me a chair at
       his table, and I said no."
    5. the watch: Beating 1 "The night they beat Gil, I joined in." / 2 "The night they beat Gil, I stood against it, and was
       knocked down." / 3 "The night they beat Gil, I kept watch and did nothing."
    6. calls: 1 → "I called out once from the pay phone. Somebody answered. I never placed the voice." / n → "I called out from the
       pay phone {n} times. Somebody answered each time, fainter each time. I never placed the voice."
    7. the fire: "I put {list} on our fire." from Burned: paperback "the paperback", map "the route map", coat "a coat", cigarettes
       "the cigarettes", page "{a page|n pages} of my journal", letter "Walt's letter", plate "the plate".
    8. the letter (Letter, not burned): "Walt gave me a letter for his daughter, and I said I would see it got to her."; HeardLeave
       → "On day 17 I heard Walt give his leave."
    9. day 19: each of the Camp in cast order — HUNGER "{n} died of hunger on day {d}." / COLD "{n} died in the cold on day {d}." /
       SICK "{n} died sick on day {d}." / TAKEN "{n} went through the staff door with Rudd on day {d}." (d = BOARD[dayIndex]); then
       the stand: Stood → "When Rudd came out for Lyle, I stood in front of him, and Ro stood up beside me. They beat us down. Rudd
       took Ro instead, and Lyle rode out." / StandBy 1 → "When Rudd came out for Lyle, one of us stood in front of him, and Ro stood
       up beside them. Rudd took Ro instead, and Lyle rode out." / StandBy 2 → "When Rudd came out for Lyle, nobody stood in front of
       him."; then "Of the six I sat with, {names} rode out with me." / "None of the six I sat with rode out."
    10. the plate: Plate → "Benny brought me a plate from the fire. He said it was Walt, and that Walt said yes." + AtePlate "I ate
        it." / PlateGiven "I gave it to {name}, who ate it." / Burned.plate "I put it on the fire." / PlateOut "I carried it out
        with me." / PlateDown "I set it down and left it."
    11. hungry: went_out_hungry → Decision 10's line when AtePlate, AteAtTable are 0 and Fed holds all six, else "I went out
        hungry."
    12. the bus out: "When the bay doors went up, a coach was running in the bay with the first night's driver at the wheel. He tore
        my ticket. The board over the bay said 19." + ReceiptDay → "My receipt from the last stop says {date}, 11:52 PM." + "The
        clock on the dash said 10:52 AM."
    13. last: "On the road out Rudd turned round in his seat and held a candy bar out to me from his sack. The sack was half full of
        them." + TookCandy 1 "I took it." / 2 "I left his hand out there." / 0 "I did not answer him."
  - `LowryTexts.account`: `HouseWriting.book(LiteraryTexts.accountTitle(PLACE) == "The account: Lowry Transfer", name, pages(...))`.

- [ ] **Step 4: Run them to see them pass**, then the namespace. Expected: 7 PASS; namespace all pass.
- [ ] **Step 5: Commit** "Until Evening 8: the account (0.4.778)".

### Task 2: The content note, before the bus

**Files:**
- Modify: `J/labyrinth/LowryTexts.java` (`contentNote()`), `J/labyrinth/UntilEvening.java` (`arrive`, `tick`, `use`),
  `J/labyrinth/LiteraryTexts.java` (`specimens`), `J/gametest/UntilEveningTests.java` (`riding`, l.78, l.441: `noted(f,p)`)
- Test: `J/gametest/UntilEveningAccountTests.java`

**Interfaces:**
- Produces: `public static ItemStack contentNote()`; `UntilEvening.noted(ServerPlayer)` (read: own `"Read_ContentNote"`);
  `static void noted(LiteraryTests.Fixture,ServerPlayer)` in the tests (marks it read, closes the menu).

- [ ] **Step 1: Write the failing tests**

```java
/** A reader who has never read it: the note opens as they come aboard, and the first leg's clock stands until it is read. */
aNoteBeforeTheBus: riding without noted → p.containerMenu instanceof LiteraryVignettes.Pages with key "ContentNote";
  legTicks after 100 ticks == legTicks at start (±1); own Read_ContentNote=true → after 40 ticks legTicks advanced
/** Read once, never shown again: a second arrival opens nothing. */
readOnce: Read_ContentNote set → UntilEvening.arrive again → p.containerMenu==p.inventoryMenu
```

- [ ] **Step 2: Watch them fail.**
- [ ] **Step 3: Implement.** `contentNote()` = `book("A note on the door","The House", NOTE_1, NOTE_2)`:
  - NOTE_1: "CONTENT NOTE\n\nStarvation and death by cold, of adults and of children. People eating their dead: it is said and
    never shown, and you can take part knowingly. A beating you can join or stand against. Nothing sexual. No killing or butchery
    is shown."
  - NOTE_2: "One sitting of forty-five minutes to an hour, kept if you log out. Until you step down at the terminal you can leave
    by the coach's rear door. After that the ways out are the bus out and the cut."
  - `arrive`: after `send`, `if(!own.getBoolean("Read_ContentNote"))LiteraryVignettes.open(p,PLACE,own,"ContentNote",
    LowryTexts.contentNote(),p.blockPosition())`.
  - `tick`: on `TO_KIOSK`, while any reader in the copy has not read it, `r.legStart++` (the clock stands, as for an empty copy).
  - `use`: a reader who has not read it gets the note again, and the click is taken.
- [ ] **Step 4: Run them**, then the namespace.
- [ ] **Step 5: Commit** "Until Evening 8: the content note (0.4.778)".

### Task 3: The quarter, the manor's pay phone and mailbox, the letter posted

**Files:**
- Create: `J/labyrinth/LowryKeepsakes.java`
- Modify: `J/house/HouseholdFurnitureBlock.java` (`Kind.PAY_PHONE`, `Kind.MAILBOX`, shapes), `J/house/HouseInteriors.java`
  (place them), `A/blockstates/household_furniture.json` (8 variants), `J/labyrinth/LowryOut.java` (`out`),
  `J/labyrinth/UntilEvening.java` (`STAY` += `Quarter`), `J/gametest/HouseStructureChecks.java` (`hallKeepsItsFurniture`),
  `J/network/HouseNetwork.java` (215)
- Test: `J/gametest/UntilEveningKeepsakeTests.java` (new)

**Interfaces:**
- Produces:
  - `public static final BlockPos PHONE=new BlockPos(16,2,11)` (facing WEST) and `MAILBOX=new BlockPos(16,1,0)` (facing NORTH),
    relative to the house origin.
  - `static void keepQuarter(ServerPlayer p,long run,CompoundTag own)`: once a stay (own `"Quarter"`), one lent quarter of the run
    becomes the reader's own, named "Quarter".
  - `public static boolean phone(ServerPlayer p,BlockPos at)` and `public static boolean mailbox(ServerPlayer p,BlockPos at)`: the
    hands; `public static int rang(ServerPlayer p)` for tests.
  - `static void fit(ServerLevel l,BlockPos origin)`: once a world (state `"lowry_fittings_0778"`, key per level).
- Models: `PAY_PHONE` → `the_oldest_house:block/lowry/phone_0`; `MAILBOX` → `the_oldest_house:block/read_mailbox`; y 0/90/180/270
  for north/east/south/west. Shapes (north): pay phone `{4,1,11,12,15,16}`, mailbox `{5,0,2,11,16,15}`.

- [ ] **Step 1: Write the failing tests**

```java
/** Three quarters left at the bus out: one goes home, theirs; none left, none. */
aQuarterGoesHome: ridingOut with 3 lent quarters → home → count(QUARTER, own)==1, lent 0
oneQuarterOnly: keepQuarter twice → 1
/** The pay phone takes the quarter and rings four times; nobody picks up. */
thePhoneRingsFourTimes: phone block at a test cell; own quarter in hand → phone(p,at) → quarter gone; after 4*RING_EVERY+40 ticks
  rang(p)==4 and the last line told is "Nobody picks up."; with no quarter → "A pay phone. It takes quarters."
/** Walt's letter posted: in the box, flag up, until the next House day; then gone. */
theLetterIsPosted: letter (not lent) in hand → mailbox → letter gone, told "You put the letter in the box and put the flag up.";
  again → "The letter is in the box, and the flag is up."; overworld day time +24000 → "The box is empty, and the flag is down."
/** A manor built before: fitted once, only into empty cells, in both copies, and never again. */
oldManorsAreFittedOnce: built house; set PHONE and MAILBOX cells to air; clear the flag → fit → both placed, facing right;
  set PHONE to air again → fit → still air
```
HouseStructureChecks: pieces += `{LowryKeepsakes.PHONE, PAY_PHONE, WEST}`, `{LowryKeepsakes.MAILBOX, MAILBOX, NORTH}` (the facing
column added to the table).

- [ ] **Step 2: Watch them fail.**
- [ ] **Step 3: Implement.**
  - Phone: an own quarter (`QUARTER`, not lent) in the main hand is taken, `LowryRegistry.COIN` at the phone; then
    `PhoneSounds.RINGBACK` to that reader alone at the phone, `RINGS=4`, `RING_EVERY=60`, the first 20 ticks after the coin; 40
    ticks after the fourth, "Nobody picks up." While it rings a hand does nothing. No quarter: "A pay phone. It takes quarters."
  - Mailbox: Walt's letter (`LETTER`, not lent) in the main hand is taken and kept per reader (`LabyrinthData` state
    `"lowry_post"`, `"Posted"` = `HouseCalendar.today`). Told: as above; nothing posted: "An empty mailbox."
  - `fit`: for the Overworld and `HouseDimensions.INTERIOR`, once each, when the chunk at the origin is loaded and the hall stand is
    at `origin.offset(HouseKeeping.STAND)`: each fitting placed if its cell is air; the flag set either way.
  - `out`: `LowryKeepsakes.keepQuarter(p,r.id,own)` before the House takes them.
- [ ] **Step 4: Run them**, `HouseStructureTests`, then the namespace.
- [ ] **Step 5: Commit** "Until Evening 8: the quarter, the letter, the phone and the mailbox (0.4.778)".

### Task 4: Afterwards, the chime

**Files:**
- Create: `J/labyrinth/LowryAfter.java`
- Modify: `J/labyrinth/LowryAccount.java` (`complete` keeps own `"OutDay"` = `HouseCalendar.today`)
- Test: `J/gametest/UntilEveningKeepsakeTests.java`

**Interfaces:**
- Produces: `static boolean rare(UUID id,long day)` (= `floorMod(day*31+id.hashCode(),7)==0`); `public static boolean chime(ServerPlayer
  p,long day)`; `@SubscribeEvent woke(PlayerWakeUpEvent)` with Artifacts.woke's guards (`!wakeImmediately`, `!updateLevel`,
  `HomeBed.asleepAtHomeOrInManor`).

- [ ] **Step 1: Write the failing test**

```java
/** Once only, on a rare night at least three days after: the chime, far off; then never again. */
theChimeOnce: not Completed → chime(p,rareDay)==false; Completed, OutDay 0 → chime(p,first rare day < 3)==false;
  chime(p,first rare day >= 3)==true and own Chimed; chime(p,next rare day)==false; chime(p,a day not rare)==false before Chimed
```
- [ ] **Step 2: Watch it fail.**
- [ ] **Step 3: Implement.** `LowryRegistry.CHIME` to the reader alone at their own position, volume 0.2, pitch 1; own `"Chimed"`.
- [ ] **Step 4: Run it**, then the namespace.
- [ ] **Step 5: Commit** "Until Evening 8: the chime, once (0.4.778)".

### Task 5: More than one reader

**Files:**
- Modify: `J/labyrinth/LowryOut.java` (`walked`), `J/labyrinth/LowryPeople.java` (talk), `J/labyrinth/LowryTexts.java`
  (`wentDown(name)`), `J/labyrinth/LowryAccount.java` (`lines`), `J/labyrinth/CoopAccounts.java`, `J/labyrinth/UntilEvening.java`
  (`STAY` += `WentDown|ToldWent`)
- Test: `J/gametest/UntilEveningOutTests.java`, `J/gametest/UntilEveningAccountTests.java`

**Interfaces:**
- Produces: own `"WentDown"` (compound, player name → board day) on each other reader on the roll when one walks the cut; own
  `"ToldWent"` (names told); `LowryTexts.wentDown(String name)` = name + " went down the cut. Nobody's come back up it.".

- [ ] **Step 1: Write the failing tests**

```java
/** One walks the cut: a hand on any of the six living, by the other, says so, once. */
theCampSpeaksOfThem: walkedTheCut's party → c[1] talkTo BENNY → told wentDown(c[0] name); talkTo BENNY again → not again;
  f.own(c[1]).getCompound("WentDown").getInt(c[0] name)==2
/** The account names them. */
theAccountNamesThem: own {WentDown {"Ana":10}} → a line "Ana walked down the cut on day 10, and did not come back."
/** The Witness line names who rode out together. */
rodeOutTogether: SharedVignettes.together(UNTIL_EVENING).coda("ate_at_lowry",List.of("Ana"),List.of("Ben"))
  == "Ana and Ben rode out on the coach with me."
```
- [ ] **Step 2: Watch them fail.**
- [ ] **Step 3: Implement.** `walked` writes `WentDown` before `letGo`, to each other reader on the roll, saved whether or not they
  are online. In `LowryPeople`'s talk, after the hungry day's line and before the ordinary lines: one of the Ashby six, living, a
  name in `WentDown` not in `ToldWent`. `CoopAccounts.register`: `together(UNTIL_EVENING,with("%s rode out on the coach with
  me."))`. The account's line goes after day 19's.
- [ ] **Step 4: Run them**, then the namespace.
- [ ] **Step 5: Commit** "Until Evening 8: more than one reader (0.4.778)".

### Task 6: Release 0.4.778

**Files:**
- Create: `docs/UNTIL_EVENING_0_4_778.md`
- Modify: `gradle.properties`, `README.md` (new entry; 0.4.777 to Previous, 0.4.776 to Earlier), `docs/UNTIL_EVENING_PROPOSAL.md`
  (part 8 built), `docs/MULTIPLAYER_AUDIT.md`, `docs/UNTIL_EVENING_0_4_777.md` ("The story is still not dealt…" now points at part 8)

- [ ] **Step 1:** Write the docs in the parts' manner: what part 8 adds, the account's lines, the keepsakes, the chime, more than one
  reader, the content note, "What is recorded", "How it is proved".
- [ ] **Step 2:** `rel_gate.sh`. Expected: GATE-OK.
- [ ] **Step 3: Commit** "Until Evening, part 8: the account, Witness and what is kept (0.4.778)", push.

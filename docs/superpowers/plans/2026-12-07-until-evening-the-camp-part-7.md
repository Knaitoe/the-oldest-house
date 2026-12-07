# Until Evening, the camp, part 7: words Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Every named person at Lowry (the thirteen, the driver and the clerk) is a character with a pool of lines for each stretch of
days, given in turn without repeats. For the reader's six, the line fits the moment first: what they have just seen, how they are, how
they stand with the reader. The waiting room talks more, and talks about what has happened. On the bus in the six talk among
themselves, and on the bus out the living do.

**Architecture:** The lines move out of `LowryTexts`'s day tables into one JSON file per person under
`src/main/resources/the_oldest_house/lowry_words/`, read once from the classpath. A new class, `LowryWords`, holds the pools and
chooses a line: the stretch from the board day and the leg; the moment from the camp's latest event, the person's state and their regard
for the reader; then the next unspent line of the right pool, as a bitmask kept per reader in their own record. `LowryPeople`'s talk asks
`LowryWords` where it now asks `LowryTexts.said`, `gil` and `TRAN_ALONE`. A room file grows each day's room talk, adds talk after an
event, the six's exchanges on the bus in and the living's on the bus out, and the crowd's day 19.

**Tech Stack:** Java 21, NeoForge 1.21.1, Gson, GameTest.

**Spec:** `docs/superpowers/specs/2026-12-07-until-evening-the-camp-design.md` (Words; builder's calls 1 and 9; the owner's answer 1).

## Global Constraints

- Release 0.4.796. No new payload; the protocol stays 230.
- Stretches: **Arrival** the bus in and days 1 and 2; **Counting** days 4 and 7; **Hunger** days 10 and 14; **The end** days 17 and 19;
  **The road out** the bus out.
- Each person gives a line from their pool when spoken to, in turn and without repeats until the pool is spent.
- The six: about ten general lines a stretch, plus two or three for each state (hungry, cold, weak, failing), standing (grateful, wary,
  afraid) and event (a death, a beating, a meal, a killing). The other named seven: about eight a stretch. The crowd keeps its five a day.
- All new and original; nothing from the story. American spelling; plain words; never say how the reader feels; nothing sexual.
- Each reader is held apart: one reader's turn through a pool does not move another's.
- No commit trailers; commits as the owner's name only.

## Review Focus

1. **A line that names the dead.** A general line said after the one it names has died ("Odile counts it out") reads as a bug. Every
   line naming one who can be dead by its stretch carries a tag; `Task 2`'s `noUntaggedNameOfTheMortal` pins it.
2. **The same line twice in a row.** A spent pool refills; its first line must not follow its last. `Task 1`'s `aSpentPoolComesRound`
   pins that the refill skips the line just said.
3. **Moment lines crowding out the rest.** A failing person who only ever says failing lines is a loop. `Task 1`'s
   `momentsAlternate` pins that a state or standing line follows only a general one.
4. **Two readers.** One reader's talk moves only their own turn. `Task 1`'s `eachReaderTheirOwnTurn` pins it.
5. **A stay saved before 0.4.796.** The old `Heard<who>D<day>` counts are left alone and unread; the camp's event is none. `Task 1`'s
   `anOldStayHasNoEvent` pins it.

---

### Task 1: The pools and the choosing

**Files:**
- Create: `src/main/java/io/github/knaitoe/theoldesthouse/labyrinth/LowryWords.java`
- Create: `src/main/resources/the_oldest_house/lowry_words/*.json` (one per person, as stubs that Task 2 fills; each must load)
- Modify: `labyrinth/LowryPeople.java` (the talk: `LowryWords.say` in place of `LowryTexts.said`, `gil`, `TRAN_ALONE`)
- Modify: `labyrinth/UntilEvening.java` (Run: `event`, `eventN`, `eventDay`; saved as `Event`, `EventN`, `EventDay`)
- Modify: `labyrinth/LowryDeaths.java` (`die` calls `LowryWords.saw`), `labyrinth/LowryBeat.java` (`end`), `labyrinth/LowryMeal.java`
  (`finish`)
- Modify: `labyrinth/LowryTexts.java` (remove `SAID`, `GIL_HURT`, `GIL_STOPPED`, `TRAN_ALONE`, `said`, `gil`; `named` stays)
- Test: `gametest/UntilEveningWordsTests.java`; migrate `UntilEveningCampTests.aBodyDoesNotAnswer` and the day-line check in
  `UntilEveningDeathTests` to the pools.

**Interfaces:**
- Produces:
  - `public enum Stretch{ARRIVAL,COUNTING,HUNGER,END,ROAD}`; `public static Stretch stretch(LowryRide.Leg leg,int day)`: `ROAD` on
    `Leg.OUT`; otherwise by board index: 0–1 `ARRIVAL` (and every leg before the bay), 2–3 `COUNTING`, 4–5 `HUNGER`, 6–7 `END`.
  - Pool keys, in this order: `general, hungry, cold, weak, failing, grateful, wary, afraid, death, beating, meal, killing, alone,
    stopped`. `alone` is Mrs. Tran's once Daniel is gone, in place of `general`; `stopped` is Gil's when a reader stopped his beating,
    in place of `general`.
  - `public static @Nullable String state(int food,int warmth)`: by `LowryCamp.state`: `WELL` null; `HUNGRY` `"cold"` if warmth is
    below food, else `"hungry"`; `WEAK` `"weak"`; `FAILING` and `DYING` `"failing"`.
  - `public static @Nullable String standing(int regard,boolean killedOne)`: `"afraid"` if `killedOne` or regard ≤ -6; `"wary"` if
    regard ≤ -2; `"grateful"` if regard ≥ 4; else null. `killedOne`: the reader killed one of the six (their `KilledList` holds one).
  - Events: `DEATH=0, BEATING=1, MEAL=2, KILLING=3`; `static void saw(UntilEvening.Run r,int kind)` sets `r.event=kind`,
    `r.eventDay=r.day`, `r.eventN++`. `LowryDeaths.die` calls it with `KILLING` for `KILLED` and `STRUCK`, else `DEATH`;
    `LowryBeat.end` with `BEATING`; `LowryMeal.finish` with `MEAL`.
  - Tags: a line may begin with one or more of `[+Name]` (said only while Name lives) and `[-Name]` (only once Name is dead); names
    are `NAMES` as given, with `Mrs. Tran` written `Tran` and Gannett's Ruth `Ruth`. The tags are stripped before the line is said.
  - `public static String pick(String[] pool,int mask,int last,Predicate<String> holds)` is pure: the first line, in order, whose bit
    is clear in `mask` and whose tags hold; none such, the mask is cleared and the search runs again skipping index `last` and, for a
    general pool, index 0 (the stretch's opener); returns `""` when no line's tags hold. A companion `public static int index(...)`
    returns the chosen index for the caller to set its bit.
  - `public static String say(UntilEvening.Run r,LowryPeople.State s,int who,ServerPlayer p,CompoundTag own)` chooses and records:
    1. an event line, if `r.eventDay==r.day`, `r.eventN` is above the reader's last answered for `who`, and the pool has one;
    2. else, if the reader's last line from `who` was general: the state pool, then the standing pool, if either has an unspent line;
    3. else the general pool (or `alone` / `stopped`).
    The record is `own.getCompound("Words")`: `M<who>.<stretch>.<pool>` the spent mask, `L<who>` the last pool said (`g` or `m`),
    `I<who>.<stretch>.<pool>` the last index, `E<who>` the last event number answered.
  - For tests: `public static String[] pool(int who,Stretch st,String key)` (tags kept), `public static int lines(int who)`.

- [ ] **Step 1: Write the failing tests** in `UntilEveningWordsTests` (batch `until_evening_words`, pure unless noted):
  - `theStretches`: `stretch(TO_KIOSK,0)==ARRIVAL`, `stretch(AT_BAY,1)==ARRIVAL`, `(AT_BAY,2)==COUNTING`, `(AT_BAY,5)==HUNGER`,
    `(AT_BAY,7)==END`, `(OUT,7)==ROAD`.
  - `stateAndStanding`: `state(20,20)==null`, `state(10,12)=="hungry"`, `state(12,10)=="cold"`, `state(5,5)=="weak"`,
    `state(1,9)=="failing"`; `standing(0,false)==null`, `standing(4,false)=="grateful"`, `standing(-2,false)=="wary"`,
    `standing(-6,false)=="afraid"`, `standing(9,true)=="afraid"`.
  - `inTurnWithoutRepeats`: a pool of three, picked three times from mask 0, gives 0, 1, 2 in order.
  - `aSpentPoolComesRound`: with all three spent and `last==2`, the general pool gives index 1 (not 0, the opener, nor 2, the last).
  - `tagsHold`: `"[+Odile] She counts."` is skipped when Odile is dead and said, stripped, while she lives; `"[-Odile] x"` the reverse.
  - `momentsAlternate` (world): Walt hungry, a reader speaks to him four times: general, hungry, general, hungry.
  - `theEventFirst` (world): a death is seen; the next line from Odile to the reader is from her `death` pool, and the one after is not.
  - `eachReaderTheirOwnTurn` (world, two readers): the first reader hears Ro twice; the second's first line from Ro is his first.
  - `anOldStayHasNoEvent`: a run restored from a tag without `EventN` has `eventN==0` and `event==-1`.
- [ ] **Step 2: Run them to see them fail.** `HEAP=2500m TMO=1500 bash $S/ue_one.sh "UntilEveningWordsTests#..."` — Expected: compile
  errors for `LowryWords` (RED by compile).
- [ ] **Step 3: Implement `LowryWords`, the Run fields, the hooks and the talk.** Load with Gson from
  `/the_oldest_house/lowry_words/<key>.json` (keys `walt odile benny ro tran daniel rudd dena cope gil marnie lyle ada driver clerk`),
  each `{stretch:{pool:[lines]}}` with stretch keys `arrival counting hunger end road`; a missing stretch or pool is empty. Keep the
  existing special lines (the theft day's `GONE`, `WentDown`, Rudd's offer, Ada's day 2, the driver's Lonnie, ticket and kiosk lines,
  the clerk's menu) ahead of the pools; the driver's moving line becomes the arrival pool's opener. Migrate the two tests.
- [ ] **Step 4: Run** the words tests, `UntilEveningPeopleTests`, `UntilEveningCampTests`, `UntilEveningDeathTests`,
  `UntilEveningBusTests`. Expected: all pass.
- [ ] **Step 5: Commit** with Task 2.

### Task 2: The words

**Files:**
- Fill: `src/main/resources/the_oldest_house/lowry_words/{walt,odile,benny,ro,tran,daniel,rudd,dena,cope,gil,marnie,lyle,ada,driver,clerk}.json`
- Test: `gametest/UntilEveningWordsTests.java`

The writing follows the people as they are in the code and the spec. Each line is speech: one or two short sentences, at most 140
characters, straight quotes, no dashes, no semicolons. The day's existing lines are kept, each in its stretch's pool.

Who is present when (by board index; `LowryDeaths`): Walt to day 17 (no road); Ruth (Gannett) dies from day 10; Gil, if beaten and never
fed, on day 14; Marnie, if never fed, goes down the cut on day 17; Ada dies on day 17; at day 19 the quiet ones of the other camps are
gone, Gil taken, Marnie gone. Rudd and Lyle ride out. Dena and Cope stay. The driver drives in and out, dozes on day 1 and is at the
doors on day 19. The clerk is at the kiosk only.

- [ ] **Step 1: Write the failing test** `everyPoolIsFull`: for each of the six and each stretch they live in, `general` ≥ 10 and
  `grateful`, `wary`, `afraid` ≥ 2; Arrival `death`, `beating`, `killing` ≥ 2; Counting, Hunger, The end: each state and each event
  ≥ 2; the road: each state ≥ 2. Mrs. Tran `alone` ≥ 6 from Counting; Gil `stopped` ≥ 6 in Counting, Hunger, The end. Rudd, Dena, Cope,
  Gil, Marnie, Lyle, Ada ≥ 8 `general` in each stretch they are present in (Rudd and Lyle on the road); the driver ≥ 8 in Arrival and the
  road; the clerk ≥ 8 in Arrival. And `noLineTwice` (no line, stripped, appears twice anywhere), `shortAndPlain` (≤ 140 characters, no
  `—`, `–`, `;`), `tagsAreNames` (every tag names one of the cast), and `noUntaggedNameOfTheMortal` (from Counting on, a line that names
  Odile, Ro, Tran (as "Mrs. Tran"), Daniel, Gil, Marnie, Lyle, Ada or Ruth carries a tag for them; Walt's name likewise in The end).
- [ ] **Step 2: Run it to see it fail.** Expected: the stub pools are empty.
- [ ] **Step 3: Write the pools.**
- [ ] **Step 4: Run** the words tests. Expected: all pass.
- [ ] **Step 5: Commit** Tasks 1 and 2: "Until Evening, the camp: words".

### Task 3: The room, the bus in and the bus out

**Files:**
- Create: `src/main/resources/the_oldest_house/lowry_words/room.json`:
  `{"days":[[{"who":"<key>","text":"...","when":""}],…8], "after":{"<stretch>":{"<event>":[{"who":"<key>","text":"..."}]}},
  "bus_in":[[{"who","text"},…],…], "bus_out":[[…],…], "crowd_last":["…"×5]}`
- Modify: `labyrinth/LowryPeople.java` (`lines`: the day's room talk, then `room.json`'s for the day; day 19 gets room talk),
  `labyrinth/LowryBusTalk.java` (the exchanges), `labyrinth/LowryTexts.java` (`crowd` reads `crowd_last` on day 19)
- Test: `gametest/UntilEveningWordsTests.java`

**Interfaces:**
- Consumes: `LowryWords.stretch`, tags, `LowryWords.saw`.
- Produces: `static LowryTexts.Room[] LowryWords.room(int day)` (the extra lines, tags kept); `static @Nullable LowryTexts.Room
  LowryWords.after(UntilEvening.Run r)` (one line for the camp's latest event, by its first speaker living and up, once per event:
  `r.roomEvent`); `static List<LowryTexts.Room> LowryWords.exchange(boolean out,int n)`.
- Room lines: each day's room talk grows to about ten; day 19 gets six. Room lines and exchanges carry tags like the pools.
- `after`: for Counting, Hunger and The end, for each event, three or more lines, each by one of the six.
- The bus in: four or more exchanges of two to four lines among the six, said aloud on the coach on the ride to the kiosk and from it,
  one exchange every 600 ticks after the first 200, each line 60 ticks after the last, by whoever is on the coach and awake; a reader in
  earshot hears it. The bus out: four or more exchanges among the living (every speaker must live, else the exchange is skipped), plus
  each living one's `road` pool when spoken to.

- [ ] **Step 1: Write the failing tests**: `theRoomGrows` (each day 0–6 ≥ 10 room lines with the old; day 7 ≥ 6); `afterAnEvent`
  (world: a beating ends; within the talk gap one of the six living says a line from `after.<stretch>.beating`, once);
  `theSixTalkOnTheBus` (world: on the ride to the kiosk, within 900 ticks, a reader sat in the coach hears a line of an exchange from
  someone who is not beside them); `theLivingTalkOnTheWayOut` (an exchange whose speaker is dead is skipped).
- [ ] **Step 2: Run to see them fail.**
- [ ] **Step 3: Implement and write `room.json`.**
- [ ] **Step 4: Run** the words, days, bus and death tests. Expected: all pass.
- [ ] **Step 5: Commit** "Until Evening, the camp: the room and the buses".

### Task 4: Release 0.4.796

**Files:** `gradle.properties`, `README.md`, `docs/DESIGN_DOCUMENT.md`, `docs/VIGNETTE_RELEASE_CHECKLIST.md`,
`docs/UNTIL_EVENING_0_4_796.md`.

- [ ] **Step 1:** The release note in the house's form (what a reader sees now; a stay saved before; the values; rulings; how it is
  proved). Version 0.4.796.
- [ ] **Step 2: Run the release gate.** `HEAP=3500m TMO=4200 bash $S/rel_gate.sh`. Expected: `GATE-OK`.
- [ ] **Step 3: Commit** "Until Evening, the camp, part 7 (0.4.796)" and push.

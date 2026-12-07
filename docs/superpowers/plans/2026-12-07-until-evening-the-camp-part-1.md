# Until Evening, the camp, part 1: the camp's state and the keeper (implementation plan)

**Goal:** The reader's camp of six is simulated through the day. Each person's food and warmth move by the quarter-day, and how each
person is shows in their painting. The fire burns down. People die at any hour and their bodies stay where they fall. Odile hands the
reader the count, and the reader sets the morning's ration.

**Architecture:** A plain-arithmetic class (`LowryCamp`) holds every rule of the simulation and is tested outside the world, as
`client.TetherHands` is. The server side (`LowryHours`) steps the saved run (`UntilEvening.Run`) by quarter-days: through the waking day
as its clock passes each quarter, and at each dawn for the rest of the day left and every day the board skips. The count
(`LowryCount`) and the ration panel (`LowryRation`, `client.LowryRationScreen`, two new payloads) are the keeper's tools.

**Tech Stack:** NeoForge 1.21.1, Java 21, NeoForge gametests (`@GameTestHolder(TheOldestHouse.MOD_ID+"_until_evening")`), the Lowry
art script `tools/draw_lowry_art.py` (Pillow).

**Spec:** `docs/superpowers/specs/2026-12-07-until-evening-the-camp-design.md` (approved by the owner December 7). This plan builds
"How it would be built", part 1, and the parts of "The reader's camp, simulated" and "The keeper" it needs.

## Global Constraints

- Commit only as `git -c user.name=Knaitoe -c user.email=91229993+Knaitoe@users.noreply.github.com commit ...`, with no trailer lines.
- Never name the tools that wrote the code in commits, docs, comments or file names.
- House writing style: American spelling, plain words, they/them for the reader, never say how the reader feels.
- "Multiplayer compatible" (the owner): one simulation for the camp, kept on the saved run. Any reader can set the ration, feed the fire
  or read the count; regard is kept for each reader apart.
- People change, move and vanish only while unwatched, except a scene played in view on purpose (here: the dying's last words).
- Every new behavior has a gametest. The arithmetic is plain code with no Minecraft types.
- Protocol: `HouseNetwork` `event.registrar("223")` becomes `"224"` (two new payloads).
- Version: `gradle.properties` `mod_version=0.4.788`; the release note is `docs/UNTIL_EVENING_0_4_788.md`.
- One gradle run at a time. Never set "Ready" or call `LiteraryVignettes.ready`.
- Values pinned by this plan: a day's fall `DAY_FALL=2`; four quarters a day; a quarter is `DAY_LENGTH/4` = 1800 ticks; warmth rises
  `WARM_UP=4` a quarter by a lit fire and falls `COLD_FALL=4` a quarter away from one; each thing burned is `HEAT_PER=2` quarters of
  fire; the ration falls back to Odile at `DAY_LENGTH/6` = 1200 ticks; the count is handed over 600 ticks into day 2; last words to
  stillness, 60 ticks.

## Review Focus

1. **A stay saved before 0.4.788 and loaded now.** Its run has no camp keys. Expected: warmth full, the fire unlit (`heat` -1), no
   bodies, and no second ration on a day whose shares the old dawn already set. Test in Task 2 (`aStaySavedBeforeKeepsItsMorning`).
2. **Two readers set the ration at once, or one sends a stale panel** (yesterday's, or after Odile's fallback). Expected: the first
   applies and every later one is refused with a word, nothing taken from the box twice. Test in Task 6 (`onlyTheFirstSetsIt`).
3. **A panel that asks for more than the box holds, or a negative share** (a modified client). Expected: refused whole, nothing taken.
   Test in Task 6 (`aRationTheBoxCannotFillIsRefused`).
4. **The copy forgotten from memory mid-day and brought back** (everyone logged out). Expected: the quarter reached, warmth, fire, the
   dying, the bodies, regard, and whether the ration and the count are done all come back as they were. Test in Task 2
   (`theCampIsKeptWhenTheCopyIsForgotten`).
5. **Day 19.** Expected: no quarters run on it, the camp's bin burns whatever its fuel (Benny's fire), and nobody dies on it of food or
   cold. Test in Task 3 (`dayNineteenRunsNoHours`).

## Calls this plan makes

The spec leaves these to the builder. Each is settled here and goes into the release note.

1. **The day's fall is 2.** It was 4 at each board dawn. With the skipped days now counted, 2 a day keeps the story's shape: left
   unfed, Odile dies on day 8 and is found on day 10, and the boy and his mother about day 12. The readers' own bars keep their fall of 4
   a board day.
2. **Temperaments wait for the parts that use them** (stealing in part 4, the ladder in part 5). In part 1, regard is kept only toward
   the readers. Regard among the six starts in part 4.
3. **Ro keeps his floor of 1** until part 4 lets him steal for himself. Benny's and Walt's floors are the spec's.
4. **A body slumps in its seat** until part 3 carries it. It doesn't lie across the chairs, so it never overlaps the living beside it.
5. **The count is read as the camp is when it is opened.** It isn't a copy kept from the last dawn. A lost count is not replaced.
6. **The camp lights its bin as the power goes,** with its five slats. Nobody fetches more until the scenes of part 2. The fire is the
   readers' to feed.
7. **Day 19 runs no hours.** Its fire is Benny's and always lit, and nobody dies of food or cold on it.
8. **Odile's share still goes in Walt's lap,** whoever sets the ration, as now. Part 2's scene of giving shows it.

---

## File structure

| File | Responsibility |
| --- | --- |
| `labyrinth/LowryCamp.java` (new) | The rules as arithmetic: the fall by quarter, states, words, paintings, warmth, stage, regard, judging a ration. |
| `labyrinth/LowryHours.java` (new) | Steps the run by quarter-days; the dying, deaths at any hour, bodies; the fire's heat; the stage; saving the camp's keys. |
| `labyrinth/LowryRegard.java` (new) | Each of the six's regard for each reader: change, read, save. |
| `labyrinth/LowryCount.java` (new) | The count: the item, Odile's handover, reading it. |
| `labyrinth/LowryRation.java` (new) | The morning ration: due, the panel, setting it, the fallback. |
| `network/LowryRationPayload.java`, `network/LowryRationSetPayload.java` (new) | The panel out to the client and the shares back. |
| `client/LowryRationScreen.java` (new) | The panel. |
| `gametest/UntilEveningCampTests.java` (new) | The arithmetic, the hours, the count and the ration. |
| `labyrinth/UntilEvening.java` | Run fields; the day loop and the dawn call the hours and the ration; save and restore call theirs. |
| `labyrinth/LowryPeople.java` | `State` carries bodies and paintings; a body's spot; the `DEAD` gesture; talking to a body. |
| `labyrinth/LowryDeaths.java`, `LowryFire.java`, `LowryBox.java`, `LowryBlock.java`, `LowryTexts.java`, `LowryRegistry.java` | As each task says. |
| `client/LiteraryRenderers.java` | The `DEAD` pose. |
| `tools/draw_lowry_art.py` | The bin's embers (stage 2) and the count's item art and name. |

---

### Task 1: The camp's arithmetic

**Files:**
- Create: `src/main/java/io/github/knaitoe/theoldesthouse/labyrinth/LowryCamp.java`
- Create: `src/main/java/io/github/knaitoe/theoldesthouse/gametest/UntilEveningCampTests.java`

**Interfaces:**
- Produces (all `public static`, in `LowryCamp`):
  - `int MAX=20, DAY_FALL=2, QUARTERS=4, WARM_UP=4, COLD_FALL=4, HEAT_PER=2`
  - `int DYING=0, FAILING=1, WEAK=2, HUNGRY=3, WELL=4`
  - `int fall(int quarter)`: quarter 1 to 4 of a day; `DAY_FALL*q/4 - DAY_FALL*(q-1)/4` (so 0, 1, 0, 1).
  - `int state(int food,int warmth)`: from the lower of the two: above 12 `WELL`, 7 to 12 `HUNGRY`, 3 to 6 `WEAK`, 1 to 2 `FAILING`, 0 `DYING`.
  - `int thin(int state)`: `WELL` 0, `HUNGRY` 1, anything lower 2 (the marks' low two bits: own sheet, `_thinner`, `_thin`).
  - `String word(int food,int warmth)`: the count's word: `"fine"`, `"hungry"`, `"cold"` (hungry band and warmth the lower),
    `"weak"`, `"bad"` (failing or dying).
  - `int warm(int warmth,boolean power,boolean lit)`: power on, `MAX`; lit, `min(MAX, warmth+WARM_UP)`; else `max(0, warmth-COLD_FALL)`.
  - `int[] CAP={0,0,1,2,3,4,4,4}` (the highest stage by day index) and `int stage(int day,int box,int[] lows)`, where `lows` is the
    lower of food and warmth for each living one of the six. The pressure is 0 above an average of 12, 1 above 9, 2 above 6, 3 above
    3, else 4; one less (not below 0) while the box holds at least one thing for each of them; then held between `max(0,CAP[day]-2)`
    and `CAP[day]`. With nobody living, `CAP[day]`.
  - `int REGARD=10, GIVEN=2, WARMED=1, ROBBED=-3, SHORT=-1, MORE=1` and `int regard(int now,int delta)` (held to -10..10).
  - `int[] judge(int[] shares)`: for each share, `SHORT` if at least one below the mean, `MORE` if at least one above, else 0.
  - `int[] even(int box,int people,int each)`: `each` for each person in turn while the box lasts (the panel's starting shares).

- [ ] **Step 1: Write the failing tests** in `UntilEveningCampTests` (class header as `UntilEveningFireTests`: `@GameTestHolder(TheOldestHouse.MOD_ID+"_until_evening") @PrefixGameTestTemplate(false)`; these need no fixture: `template="empty"`, one batch `until_evening_camp_sums`, each ends `h.succeed()`):

```java
@GameTest(template="empty",batch="until_evening_camp_sums")
public static void aDaysFallComesByTheQuarter(GameTestHelper h){
    int sum=0;for(int q=1;q<=LowryCamp.QUARTERS;q++){h.assertTrue(LowryCamp.fall(q)>=0,"never rises: "+q);sum+=LowryCamp.fall(q);}
    h.assertTrue(sum==LowryCamp.DAY_FALL,"a day's fall in all: "+sum);
    h.assertTrue(LowryCamp.fall(1)==0&&LowryCamp.fall(2)==1&&LowryCamp.fall(3)==0&&LowryCamp.fall(4)==1,"half at midday, half by night");
    h.succeed();
}
@GameTest(template="empty",batch="until_evening_camp_sums")
public static void howTheyAreIsTheLowerOfFoodAndWarmth(GameTestHelper h){
    h.assertTrue(LowryCamp.state(13,20)==LowryCamp.WELL&&LowryCamp.state(12,20)==LowryCamp.HUNGRY,"well above twelve");
    h.assertTrue(LowryCamp.state(20,7)==LowryCamp.HUNGRY&&LowryCamp.state(20,6)==LowryCamp.WEAK,"the cold counts the same");
    h.assertTrue(LowryCamp.state(3,9)==LowryCamp.WEAK&&LowryCamp.state(2,9)==LowryCamp.FAILING&&LowryCamp.state(9,0)==LowryCamp.DYING,"failing, dying");
    h.assertTrue(LowryCamp.word(10,20).equals("hungry")&&LowryCamp.word(20,10).equals("cold")&&LowryCamp.word(4,20).equals("weak")&&LowryCamp.word(1,20).equals("bad")&&LowryCamp.word(16,20).equals("fine"),"the count's words");
    h.assertTrue(LowryCamp.thin(LowryCamp.WELL)==0&&LowryCamp.thin(LowryCamp.HUNGRY)==1&&LowryCamp.thin(LowryCamp.WEAK)==2&&LowryCamp.thin(LowryCamp.DYING)==2,"the paintings");
    h.succeed();
}
@GameTest(template="empty",batch="until_evening_camp_sums")
public static void warmthHoldsUntilThePowerGoes(GameTestHelper h){
    h.assertTrue(LowryCamp.warm(5,true,false)==LowryCamp.MAX,"full while the power is on");
    h.assertTrue(LowryCamp.warm(10,false,true)==14&&LowryCamp.warm(19,false,true)==LowryCamp.MAX,"up by a lit fire");
    h.assertTrue(LowryCamp.warm(10,false,false)==6&&LowryCamp.warm(3,false,false)==0,"down away from one");
    h.succeed();
}
@GameTest(template="empty",batch="until_evening_camp_sums")
public static void theStageIsHeldByTheDay(GameTestHelper h){
    h.assertTrue(LowryCamp.stage(0,0,new int[]{0,0,0})==0,"nothing above waiting on day 1, however starved");
    h.assertTrue(LowryCamp.stage(5,40,new int[]{20,20,20,20,20,20})==2,"a fed camp on day 14 stays two down");
    h.assertTrue(LowryCamp.stage(5,0,new int[]{2,1,3})==4,"a starved one is past it on day 14");
    h.assertTrue(LowryCamp.stage(3,0,new int[]{8,8})==2&&LowryCamp.stage(3,2,new int[]{8,8})==1,"food in the box holds it one lower");
    h.assertTrue(LowryCamp.stage(4,0,new int[0])==3,"nobody living: the day's");
    h.succeed();
}
@GameTest(template="empty",batch="until_evening_camp_sums")
public static void regardAndAFairRation(GameTestHelper h){
    h.assertTrue(LowryCamp.regard(9,LowryCamp.GIVEN)==10&&LowryCamp.regard(-8,LowryCamp.ROBBED)==-10,"held to ten either way");
    var j=LowryCamp.judge(new int[]{2,2,0,4});
    h.assertTrue(j[0]==0&&j[1]==0&&j[2]==LowryCamp.SHORT&&j[3]==LowryCamp.MORE,"short and more against the mean: "+java.util.Arrays.toString(j));
    h.assertTrue(java.util.Arrays.equals(LowryCamp.even(5,4,2),new int[]{2,2,1,0}),"even shares while the box lasts");
    h.succeed();
}
```

- [ ] **Step 2: Run them to see them fail**

Run: `HEAP=3500m bash $S/ue_one.sh "UntilEveningCampTests#aDaysFallComesByTheQuarter,UntilEveningCampTests#howTheyAreIsTheLowerOfFoodAndWarmth,UntilEveningCampTests#warmthHoldsUntilThePowerGoes,UntilEveningCampTests#theStageIsHeldByTheDay,UntilEveningCampTests#regardAndAFairRation"` in the background, then read `$S/ue_one.log`.
Expected: compile failure, `cannot find symbol ... LowryCamp`.

- [ ] **Step 3: Write `LowryCamp`** with the signatures and values above: a final class, private constructor, no Minecraft imports, a
class comment quoting the owner's request and naming the spec.

- [ ] **Step 4: Run them to see them pass.** Same command. Expected: `All 5 required tests passed`.

- [ ] **Step 5: Commit**

```bash
git add src/main/java/io/github/knaitoe/theoldesthouse/labyrinth/LowryCamp.java src/main/java/io/github/knaitoe/theoldesthouse/gametest/UntilEveningCampTests.java
git commit -m "Until Evening, the camp: its rules as plain arithmetic"
```

---

### Task 2: The hours: food through the day, the skipped days, deaths at any hour, bodies

**Files:**
- Create: `labyrinth/LowryHours.java`
- Modify: `labyrinth/UntilEvening.java` (Run fields, `days`, `dawn`, `state`, `save`, `restore`, `STAY` unchanged)
- Modify: `labyrinth/LowryDeaths.java` (gauge deaths leave; bodies), `labyrinth/LowryPeople.java` (`State`, `spot`, `DEAD`, talk to a body)
- Modify: `labyrinth/LowryTexts.java` (last words, a body's word), `client/LiteraryRenderers.java` (the `DEAD` pose)
- Test: `gametest/UntilEveningCampTests.java`; update `UntilEveningDeathTests`, `UntilEveningBoxTests`, `UntilEveningPeopleTests`

**Interfaces:**
- Consumes: `LowryCamp.fall/state/warm` (Task 1).
- Produces:
  - Run fields: `final int[] warmth` (filled `LowryCamp.MAX`), `int quarter` (quarters of this day passed, 0 to 4), `int heat=-1`
    (quarters of fire left; -1 before the power goes), `int stage`, `final Map<Integer,Long> dying=new TreeMap<>()` (who, when they go
    still), `final Set<Integer> bodies=new TreeSet<>()` (the dead whose body lies where they fell).
  - `LowryHours.QUARTER` (= `UntilEvening.DAY_LENGTH/LowryCamp.QUARTERS`), `LowryHours.STILL=60`.
  - `static void LowryHours.tick(ServerLevel l,UntilEvening.Run r)`: in the day loop, after the midday meal and before the day-19
    branch. Not on day 19 (`r.day>=UntilEvening.LAST`). Runs each quarter whose time has come (`r.dayT()>=(r.quarter+1)*QUARTER`) as a
    live step. Then each of the dying whose time has passed dies, with a body.
  - `static void LowryHours.finish(ServerLevel l,UntilEvening.Run r)`: first in `UntilEvening.night`, before `LowryFire.night` cuts
    the power. Runs the quarters left of the day as steps not live. Anyone who reaches nothing is dying from that moment and dies at
    the dawn. So a day ended early is the same day as one played out, and its last quarters are burned before the power goes.
  - `static void LowryHours.dawn(ServerLevel l,UntilEvening.Run r,int from)`: in `dawn`, right after `toDay`. The dying die (with
    bodies). Then four quarters for each day the board skipped (`BOARD[r.day]-BOARD[from]-1`) run as steps not live, and anyone who
    reaches nothing in them dies at once. Then `r.quarter=0`. Every death here is recorded on the new day, so the morning's death line
    finds it.
  - `static void LowryHours.step(ServerLevel l,UntilEvening.Run r,int quarter,boolean live)`: for each of the six living and not dying,
    food falls `LowryCamp.fall(quarter)` and warmth moves by `LowryCamp.warm(...)` (Task 3 fills in the fire). Then the floors: Benny,
    Ro and Walt are never below 1 in either. Benny never dies (the spec). Walt's death is the script's. Ro's floor stays until part 4
    lets him steal. Anyone at `DYING` either says their last words and is still `STILL` ticks on (`live`), or dies at once.
  - `public static int LowryHours.warmth(BlockPos b,int who)`, `public static int LowryHours.stage(BlockPos b)`,
    `public static boolean LowryHours.body(BlockPos b,int who)`, `public static boolean LowryHours.dying(BlockPos b,int who)`: for tests.
  - `public static void LowryHours.warmth(BlockPos b,int who,int n)`: for tests, held to 0..20.
  - `static void LowryHours.save(UntilEvening.Run r,CompoundTag t)` / `restore(UntilEvening.Run r,CompoundTag t)`: keys `Warmth`
    (int array), `Quarter`, `Heat`, `Stage`, `Dying` (compound, who to long), `Bodies` (int array). On a save without `Warmth` (one
    before 0.4.788): warmth full, `heat` -1, nothing else.
  - `LowryDeaths.fall(UntilEvening.Run r,int who,int cause)`: a death that leaves a body (`die` and `r.bodies.add(who)`).
    `LowryDeaths.bodies(UntilEvening.Run r)` gives the mask. `LowryDeaths.dawn(UntilEvening.Run r)` loses its `cold` argument and its
    `STARVE` line; Ro's and Benny's floors move to `LowryHours.step`.
  - `LowryPeople.State` gains `long bodies` and `int thin` (Task 4 fills in `thin`; pass 0 here):
    `State(LowryRide.Leg leg,boolean off,int day,boolean walked,boolean evening,long gone,boolean doors,long bodies,int thin)`.
  - `LowryPeople.DEAD=8`. `spot` for one of the gone with a body gives their seat (`DAY1`/`DAY2`, as the living) with `DEAD`, while
    the leg is `AT_BAY`. For one gone without a body it gives null, as now.
  - `LowryTexts.LAST_WORDS` (by who; null for Walt and Benny) and `LowryTexts.still(int who)`: the word to a reader who goes to a body.

- [ ] **Step 1: Write the failing tests** in `UntilEveningCampTests` (each with its own `@AfterBatch` calling `UntilEveningTests.close()`, fixture and reader as `UntilEveningPeopleTests.inside`):
  - `foodFallsThroughTheDay`: on day 4 (two `dawnNow`), Odile's food is `16-3*LowryCamp.DAY_FALL` (days 1 and 2 and the skipped day 3). Her lap is empty, as she gives her share to Walt, so the midday meal leaves her alone. After `UntilEvening.skip(l,b,2*LowryHours.QUARTER)` and a wait, it is one less. After two quarters more, one less again.
  - `theSkippedDaysPassAtDawn`: `LowryBox.need(b,w,20)` for all six on day 7 (`toDay(...,3)`), then `dawnNow`. Each living one's food is `20-3*LowryCamp.DAY_FALL` (day 7's four quarters, and days 8 and 9), less what they ate at dawn.
  - `deathComesAtAnyHourAndLeavesABody`: on day 10, `LowryBox.need(b,LowryPeople.ODILE,1)` and skip two quarters. She is dying (`LowryHours.dying`) and has said `LowryTexts.LAST_WORDS[ODILE]` within 100 ticks. After `LowryHours.STILL` she is gone (`LowryDeaths.gone`), `LowryHours.body` is true, and her actor is still loaded with gesture `LowryPeople.DEAD` at her seat.
  - `aDeathInTheNightIsFoundInTheMorning`: Tran's food at 1 on day 10, `dawnNow`. She is gone with a body, `diedOn` is the new day index, and the morning's death line is said (`LowryTexts.died(TRAN)` by Odile or Walt).
  - `aBodyDoesNotAnswer`: after a body is made, a reader using it is told `LowryTexts.still(who)`; it never says a day's line.
  - `bennyRoAndWaltNeverFallToNothing`: food 0 and warmth 0 for those three, two dawns. Each is above 0 and none is gone.
  - `aStaySavedBeforeKeepsItsMorning` (review focus 1): on day 4 after the shares are out, remove `Warmth`, `Heat`, `Rationed` and `Quarter` from the saved compound (`LabyrinthData.get(...).state("until_evening_ride")`), `UntilEvening.forget`, then step a reader back in. Warmth reads 20 for each of the six, and `LowryRation.due` is false for the day (Task 6 adds the field; until then, assert only warmth and heat).
  - `theCampIsKeptWhenTheCopyIsForgotten` (review focus 4): on day 10 mid-day, set Odile dying, a body for Tran, warmth 9 for Ro. `forget`, bring back, and read all three back the same, with the same `quarter`.
- [ ] **Step 2: Update the tests this changes, before the code:**
  - `UntilEveningBoxTests.theyEatAtMidday`, `takingHisShare`: `16-2*LowryHunger.FALL` becomes `16-3*LowryCamp.DAY_FALL`.
  - `UntilEveningDeathTests.odileGoesFirstIfNobodyFeedsHer`: also asserts `LowryHours.body(b,ODILE)`.
  - `UntilEveningDeathTests.theBoyCanDie`: as is. It still holds, because a death in the skipped days is said that morning.
  - `UntilEveningPeopleTests` line 99/101 `new LowryPeople.State(...)` gains `,0L,0`.
- [ ] **Step 3: Run the new and updated tests to see the new ones fail.** Run them with `ue_one.sh` (the eight new, the four updated). Expected: compile failure on `LowryHours`.
- [ ] **Step 4: Write `LowryHours`, the Run fields, the `days`/`dawn` calls, `LowryDeaths.fall/bodies`, `State` and `spot`, the
  `DEAD` gesture and its talk word, `LAST_WORDS`, and save/restore.**
  - The new night: `LowryHours.finish` first. The new dawn order: what is left in the laps is eaten; `toDay`;
    `LowryHours.dawn(l,r,from)`; `LowryDeaths.dawn(r)`; then the rest as now. `LowryHunger.FALL` stays the readers' own fall.
  - The `DEAD` pose in `LiteraryRenderers.lowry`: slumped in the chair, the head down and fallen to one side (`head.xRot=.95F,
    head.zRot=.35F`, `hat.copyFrom(head)`), the arms hanging (`xRot` about -0.1, `zRot` ±0.08), `body.xRot=.3F`, and no motion.
  - The last words (house style; said once, where they sit): Odile "Give it to the boy. Whatever I had."; Ro "Don't let them have my
    coat."; Mrs. Tran "Daniel. Daniel, come here."; Daniel "I'm cold, Mama."
  - `still(who)`: `NAMES[who]+" doesn't move."`
- [ ] **Step 5: Run the twelve tests to see them pass.** Expected: `All 12 required tests passed`.
- [ ] **Step 6: Commit** `"Until Evening, the camp: the hours, deaths at any hour, and the bodies"` (the files above).

---

### Task 3: Warmth and the fire burning down

**Files:**
- Modify: `labyrinth/LowryHours.java` (warmth with the fire), `labyrinth/LowryFire.java`, `labyrinth/LowryBlock.java`
- Modify: `tools/draw_lowry_art.py` (`bin_top` with embers; stage 2 uses `bin_2`)
- Test: `gametest/UntilEveningCampTests.java`; rewrite `UntilEveningFireTests.theCold`

**Interfaces:**
- Consumes: `LowryHours.step` (Task 2), `LowryCamp.warm/HEAT_PER` (Task 1).
- Produces:
  - At the cut (`LowryFire.cut`), `r.heat=LowryFire.SLATS*LowryCamp.HEAT_PER` (the camp lights its bin as the power goes).
  - In `LowryHours.step`, after warmth: `if(!r.power&&r.heat>0)r.heat--`. Warmth uses `lit=r.heat>0`.
  - `LowryFire.keep`: the camp's bin's stage by heat: 1 while `heat>LowryCamp.HEAT_PER`, 2 (embers) while it is above 0, 0 at
    nothing. On day 19 it is 1 whatever (Benny's fire). The other camps' bins are as now.
  - `LowryFire.burn` takes the camp's bin lit, in embers or out, once the bins stand: `r.heat=max(0,r.heat)+LowryCamp.HEAT_PER`,
    `r.fuel` counted as now, and the bin set by `keep`. Putting something in the cold bin lights it again.
  - `LowryFire.cold(...)`, `WARM` and `COLD` are removed. The cold is now warmth.
  - `LowryBlock`: a bin at stage 2 gives light 6, a little smoke and the odd small flame, and no crackle.
  - `public static int LowryFire.heat(BlockPos b)`: for tests.

- [ ] **Step 1: Write the failing tests:**
  - `theFireBurnsDown`: day 14 (`toDay(...,5)`), then `dawnNow` (into day 17). The night finishes day 14 with the power on, the cut lights the bin with `5*HEAT_PER`, and days 15 and 16 burn eight quarters, so `LowryFire.heat` is 2 and the camp's bin is at stage 2 (embers). Burn one paperback: heat 4, stage 1. Skip two quarters: heat 2, stage 2. Two more: heat 0, stage 0 (out). Burn one: heat 2, stage 2 (lit again).
  - `theColdComesAwayFromTheFire`: day 17 with heat 0 and warmth 20 for all. Skip one quarter: warmth 16. Burn one thing, skip one quarter: warmth 20 again and heat `HEAT_PER-1`.
  - `theColdCanKill`: day 17, heat 0, Mrs. Tran's warmth 4 and food 20. Skip one quarter. She is dying, and after `STILL` she is gone of `LowryDeaths.COLD` with a body.
  - `dayNineteenRunsNoHours` (review focus 5): on day 19, set heat 0, and give Odile and Mrs. Tran food 1 and warmth 1. Skip `3*QUARTER`. Nobody's food or warmth moves and nobody is dying. The camp's bin is at stage 1.
  - Rewrite `UntilEveningFireTests.theCold`: on day 17 with nothing burned, the dawn into day 19 finds Odile, Mrs. Tran and Daniel gone of `LowryDeaths.COLD` with bodies (day 17 ends at 12 warmth, and day 18 takes 16), and Ro and Benny at 1. With three things burned on day 17, the six's warmth is 20.
  - Update `UntilEveningFireTests.binsOnSeventeen`: on the morning of day 17 the camp's bin is at stage 2 (embers) and the other three at 1.
- [ ] **Step 2: Run them to see them fail.** Expected: `LowryFire.heat` not found.
- [ ] **Step 3: Write it,** and draw the embers in `tools/draw_lowry_art.py`: `bin_top(stage)`, with stage 2 a few dull red and
  orange dots on the black. Add a `bin_2` model and point the blockstate's stage 2 at it. Run
  `python3 tools/draw_lowry_art.py`, then `python3 tools/draw_lowry_art.py --check`.
- [ ] **Step 4: Run them to see them pass,** with `UntilEveningFireTests` whole (6) and `UntilEveningLastTests#theBinsOnNineteen` (the
  bin assertions at lines 54-55). Expected: all pass.
- [ ] **Step 5: Commit** `"Until Evening, the camp: warmth, and the fire burning down"`.

---

### Task 4: How they are, shown; the camp's stage; regard

**Files:**
- Modify: `labyrinth/UntilEvening.java` (`state` packs the paintings), `labyrinth/LowryPeople.java` (`marks` by state; `thin(int day)` goes)
- Create: `labyrinth/LowryRegard.java`
- Modify: `labyrinth/LowryHours.java` (the stage at dawn and at the midday meal), `labyrinth/LowryBox.java` (`give`, `takeFrom`), `labyrinth/LowryFire.java` (`burn`)
- Test: `gametest/UntilEveningCampTests.java`, `UntilEveningPeopleTests` (any `thin(` use)

**Interfaces:**
- Consumes: `LowryCamp.state/thin/stage/regard`, `GIVEN/WARMED/ROBBED` (Task 1); Run `warmth` (Task 2).
- Produces:
  - `State.thin`: two bits for each of the six, `who*2`. `LowryPeople.marks(State s,int who)` gives `ashby(who)?(s.thin()>>>(2*who))&3:0`.
  - `r.stage` worked out by `LowryHours.stage(UntilEvening.Run r)` at each dawn (after the deaths) and at the midday meal.
  - Run field `final Map<UUID,int[]> regard=new HashMap<>()`. `LowryRegard.change(UntilEvening.Run r,UUID reader,int who,int delta)`
    (who 0..5, `LowryCamp.regard`), `public static int LowryRegard.of(BlockPos b,UUID reader,int who)`, and `save`/`restore` (key
    `Regard`, a compound from reader to int array).
  - Hooks: `LowryBox.give` gives `GIVEN` from the one fed. `LowryBox.takeFrom` gives `ROBBED` from the lap's owner. `LowryFire.burn`
    gives `WARMED` from each living one of the six.

- [ ] **Step 1: Write the failing tests:**
  - `thePaintingFollowsHowTheyAre`: on day 10, Daniel's food 20 and Walt's 5. Take the reader out to the bay, out of sight, and wait 40 ticks (`ensure` changes a painting only unwatched). Daniel's actor's `marks()&3` is 0 and Walt's is 2. On day 4 with Daniel at 8 it is 1.
  - `aFedCampIsLowerThanAStarvedOne`: day 14 with the six at 20 and the box full gives `LowryHours.stage(b)==2`. The six at 2 and the box empty gives 4.
  - `regardForEachReaderApart` (two readers): one reader gives Daniel a cracker, and Daniel's regard for them is `GIVEN` and for the other 0. The other takes Benny's share from his lap, and Benny's regard for them is `ROBBED`.
- [ ] **Step 2: Run them to see them fail.**
- [ ] **Step 3: Write it.** Every use of the removed `LowryPeople.thin(int)` goes to the state.
- [ ] **Step 4: Run them to see them pass,** with `UntilEveningPeopleTests` whole. Expected: all pass.
- [ ] **Step 5: Commit** `"Until Evening, the camp: how they are shown, the stage, and regard"`.

---

### Task 5: The count

**Files:**
- Create: `labyrinth/LowryCount.java`
- Modify: `labyrinth/LowryRegistry.java` (`COUNT`), `labyrinth/UntilEvening.java` (the handover in `days`; Run `counted`; save key `Counted`), `labyrinth/LowryTexts.java` (the line, the page), `tools/draw_lowry_art.py` (`item_count`, name "The count")
- Test: `gametest/UntilEveningCampTests.java`

**Interfaces:**
- Consumes: `LowryCamp.word` (Task 1); `r.need`, `r.warmth`, `r.gone` (Task 2); `LowryThings.lend(ServerPlayer,ItemStack,long,CompoundTag)`.
- Produces:
  - `LowryRegistry.COUNT`, a `LowryCount` (extends `Item`, stacks to 1). Using it on the server builds the page and opens it:
    `WRITTEN_BOOK_CONTENT` is set on the stack in hand from `LowryTexts.count(...)`, then `p.inventoryMenu.broadcastChanges()` and
    `p.openItemGui(stack,hand)`.
  - `LowryCount.AT=600` and `static void LowryCount.hand(ServerLevel l,UntilEvening.Run r,List<ServerPlayer> in)`: on day 2 (index 1),
    from `AT` into the day, once (`r.counted`), Odile, living, says `LowryTexts.COUNT_HANDED` to the committed reader in the
    building nearest her and the count is lent to them. With no such reader there, it waits.
  - `LowryTexts.COUNT_HANDED="I can't keep it. I'll give it all to the boy, I know I will. You do it."`
  - `static ItemStack LowryTexts.count(String hand,int day,List<String> lines,int box)`: a written book titled "The count". The first
    line is whose hand it is in: "In Odile's hand." while she lives, else "In Odile's hand to day N. In yours after." Then a line for
    each of the six in cast order (`Walt - weak`; the dead `Odile - gone, day 10`). Then each reader on the roll by name, with the word
    for their own gauge (`LowryHunger.gauge` read from their record, and warmth taken as full). Then `In the box: 26.` (`None in the
    box.` before day 4 or once it is empty).
  - `public static boolean LowryCount.handed(BlockPos b)`: for tests.

- [ ] **Step 1: Write the failing tests:**
  - `odileHandsOverTheCount` (two readers, one near Odile and one at the far wall): on day 2 after `skip(AT)` and a wait, exactly one count is lent, to the nearer reader. Odile said `COUNT_HANDED` within 100 ticks. `handed` is true, and a second wait gives no second count.
  - `theCountSaysHowTheyAre`: on day 10 with Walt's food 5 and Odile gone, the count's page text holds `Walt - weak`, `Odile - gone, day 10` and `In the box:`. Read the stack's `WRITTEN_BOOK_CONTENT` after `LowryCount.use`.
  - `anyReaderCanReadIt`: the count dropped and picked up by the second reader opens for them, with the same lines.
- [ ] **Step 2: Run them to see them fail.**
- [ ] **Step 3: Write it,** and draw the count's item art (a folded sheet: the map's colors faint on one side, pencil lines on the other) in `tools/draw_lowry_art.py`. Run the script and `--check`.
- [ ] **Step 4: Run them to see them pass.**
- [ ] **Step 5: Commit** `"Until Evening, the camp: the count, from Odile's hand"`.

---

### Task 6: The ration, set by the reader

**Files:**
- Create: `labyrinth/LowryRation.java`, `network/LowryRationPayload.java`, `network/LowryRationSetPayload.java`, `client/LowryRationScreen.java`
- Modify: `network/HouseNetwork.java` (register both; `"224"`), `labyrinth/LowryBox.java` (`open` for Ashby: the panel first while due;
  `ration` without its dawn caller; `hungriest`), `labyrinth/UntilEvening.java` (Run `rationed`, the dawn no longer rations but tells the
  readers, `days` calls `LowryRation.keep`, save key `Rationed` with the old-save rule), `labyrinth/LowryTexts.java`
- Test: `gametest/UntilEveningCampTests.java`; update the shares tests in `UntilEveningBoxTests`, `UntilEveningDeathTests`,
  `UntilEveningTheftTests`, `UntilEveningWatchTests`, `UntilEveningStaffTests`, `UntilEveningLetterTests`, `UntilEveningLastTests`
  wherever they read laps or held shares right after a dawn

**Interfaces:**
- Consumes: `LowryCamp.even/judge` (Task 1); `LowryRegard.change` (Task 4); `LowryCount`'s words (`LowryCamp.word`).
- Produces:
  - Run field `int rationed=-1`: the day index the morning's ration was set out on. On a restore without the key, it is `r.day` once
    the box exists, because the old dawn set it.
  - `LowryRation.BY=UntilEvening.DAY_LENGTH/6` (1200).
  - `public static boolean LowryRation.due(BlockPos b)` / `static boolean due(UntilEvening.Run r)`: the box exists, `2<=r.day<LAST`,
    and `r.rationed<r.day`.
  - `static boolean LowryRation.open(ServerPlayer p,UntilEvening.Run r)`: while due, for a committed reader not at Rudd's table, sends
    `LowryRationPayload`; true when sent. Called first in `LowryBox.open(p,r)` (Ashby's).
  - `record LowryRationPayload(int day,List<String> names,List<String> words,int[] ids,int[] shares,int box)` to the client. The rows are
    the six living in cast order (ids `0..5`), then each reader in the copy, committed, alive and not at the table, in roll order (ids
    `100+` their roll index). The starting shares are `LowryCamp.even(box,rows,n)`, n being 2 on days 4 and 7 and 1 after.
  - `record LowryRationSetPayload(int day,int[] ids,int[] shares)` to the server, which calls
    `public static void LowryRation.set(ServerPlayer p,int day,int[] ids,int[] shares)`. It is refused whole, with
    `LowryTexts.RATION_SET` ("The shares are already out.") or `RATION_WRONG` ("That isn't what's in the box."), unless: the ration is due,
    `day==r.day`, the ids are each a living one of the six or a present reader as in the panel, no share is negative, and the shares
    add to no more than the box holds. Else: each of the six's share into their lap (Odile's into Walt's while she lives, as now); each
    reader's lent into their hands with `LowryTexts.SHARE`; each of the six's regard for the setter moved by `LowryCamp.judge` over all
    rows; `r.rationed=r.day`; laps shown; saved.
  - `static void LowryRation.keep(ServerLevel l,UntilEvening.Run r,List<ServerPlayer> in)`: in `days`, after the hours. While due and
    `r.dayT()>=BY`: Odile living, `LowryBox.ration(l,r,woken)` as now (its readers' shares lent here, with `SHARE`). Without her,
    `LowryBox.hungriest(r,n)`: the living six by least food, one thing each in turn, n rounds, and none for the readers. Either way
    `r.rationed=r.day`.
  - The dawn: the owed-theft morning is still handled at dawn (`ration`'s owed branch), and sets `r.rationed=r.day`. On a day the ration
    is due, each reader is told `LowryTexts.RATION_DUE` ("The box is to be shared out. Odile will do it if nobody does.").
  - `public static void LowryRation.setOut(ServerLevel l,BlockPos b)`: for tests, the fallback now.
  - `client.LowryRationScreen`: a row for each person (name, the word, `-` count `+`); "In the box: X. Set out: Y."; "Set it out"
    (sends the set payload) and "Not now" (closes). Y can't go over X.

- [ ] **Step 1: Write the failing tests:**
  - `theBoxOpensThePanelInTheMorning`: on day 4, the reader using the camp's box is sent the panel, and no container opens: `LowryRation.open` is true, and `c[0].containerMenu` is the inventory menu. After the ration is set, using the box opens the container as before.
  - `theReaderSetsTheRation`: `LowryRation.set(p,4's index,{DANIEL,TRAN,100},{3,1,2})`. Daniel's lap holds 3, Mrs. Tran's 1 and the reader's hands 2, and the box is 6 down. Daniel's regard for the reader is `MORE`, and Walt's (none) is `SHORT`.
  - `odileSetsItIfNobodyDoes`: on day 4, skip `BY` and wait. The shares are as `odileSetsOutTheShares` asserts now, and `due` is false.
  - `withoutOdileTheHungriestTake`: Odile's food 0 on day 2, then `dawnNow`, so she is gone on day 4. Food Daniel 3, Ro 9 and the rest 12, and the box taken down to 3. After `BY`, Daniel, Ro and Walt (the first of the rest in cast order) have one each, and the reader has none.
  - `onlyTheFirstSetsIt` (review focus 2, two readers): both send a set. The second is told `RATION_SET`, and the box is down only by the first. A set with yesterday's day index is refused.
  - `aRationTheBoxCannotFillIsRefused` (review focus 3): shares adding to one more than the box, and a share of -1, are each refused with `RATION_WRONG`, and nothing is taken.
  - `aReaderAtTheTableHasNoRow`: a reader at Rudd's table (`r.table`) is not among the panel's ids, and a set naming them is refused.
- [ ] **Step 2: Update the tests that read shares right after a dawn,** so that they call `LowryRation.setOut(l,b)` after the dawn
  (in `UntilEveningBoxTests.toDayFour`, `UntilEveningDeathTests.dawns`, and inline elsewhere). Keep their assertions as they are.
- [ ] **Step 3: Run them to see the new ones fail.**
- [ ] **Step 4: Write it:** the two payloads (codecs as `LowryRidePayload`; `ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list())`
  for the lists and `VAR_INT` arrays), their registration, the screen (vanilla `Button`s, drawn text, closes on Escape), and the server.
- [ ] **Step 5: Run the new tests and every Until Evening class touched** (Box, Death, Theft, Watch, Staff, Letter, Last). Expected: all pass.
- [ ] **Step 6: Commit** `"Until Evening, the camp: the reader sets the morning's ration"`.

---

### Task 7: The release: docs, version, gates

**Files:**
- Create: `docs/UNTIL_EVENING_0_4_788.md`
- Modify: `gradle.properties` (`mod_version=0.4.788`), `README.md`, `docs/DESIGN_DOCUMENT.md`, `docs/VIGNETTE_RELEASE_CHECKLIST.md`
  (the lines the 0.4.787 release touched, in the same places)

- [ ] **Step 1: Write the release note:** what the reader sees, by section (the hours, the bodies, the fire, the paintings, the count,
  the ration), the values pinned, protocol 224, what waits for later parts (the poses, carrying, theft by the camp, the ladder), and
  each ruling from the ledger.
- [ ] **Step 2: Run the quick gate.** Run: `bash $S/quick_main.sh`. Expected: every check passes.
- [ ] **Step 3: Run the whole Until Evening namespace** once, in the background: `HEAP=3500m bash $S/ue_one.sh` with every
  `UntilEveningCampTests` case and every class touched. Expected: all pass.
- [ ] **Step 4: Commit** `"Until Evening, the camp, part 1 (0.4.788)"`, then push to `claude/awesome-euler-cbl1r2` and read CI when
  it is done.

# Until Evening, part 4: hunger, the box, rations, giving, taking — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** At Lowry Transfer the reader goes hungry. Their own food bar is the gauge:

- it falls a set amount each day;
- it rises only by what the terminal holds;
- it never kills;
- it is put back exactly as it was when they leave.

On day 4 the machines are broken open, and the camp's share goes into a box under its chairs, about forty things with real counts.
Each morning Odile sets out a share for everyone. The camp feeds the boy first, and Odile gives her own away to Walt. Anyone in
the camp can open the box and take more, and whoever is awake and looking sees it. A reader can give food to anyone, or take a
person's share before they eat it. Each act is recorded.

**Architecture:** A new class, `LowryHunger`, holds the gauge:

- the snapshot taken on boarding, restored on leaving;
- the stay's value, kept in the reader's own record and pressed onto the food bar every tick;
- the fall at each dawn, and eating what the terminal holds;
- the floor: no starving damage, a slow walk at nothing, and a vignette on the client.

A second new class, `LowryBox`, holds the camp's stock and its shares:

- the box (a new `LowryBlock` kind, `BOX`), opened as a shared chest;
- the morning ration, and each person's share shown in their lap (item displays);
- eating at midday;
- giving and taking.

`UntilEvening.Run` keeps the box, the shares and each Ashby person's own gauge (`need`), and saves them. `LowryPeople.talk` routes
food in hand to giving, and a sneaking hand to taking. A new seen rule, `LowryPeople.seenBy`, is reused by part 5.

**Tech Stack:** NeoForge 21.1.251, Minecraft 1.21.1, Java 21; `tools/draw_lowry_art.py`; NeoForge game tests.

**Spec:** `docs/UNTIL_EVENING_PROPOSAL.md`, sections "Hunger", "What the reader does" (eat, give), "The people" (Odile, Walt,
Daniel) and "How it would be built" part 4. Parts 1 to 3: `docs/UNTIL_EVENING_0_4_770.md`, `_771.md`, `_772.md`; the door swing, `docs/HOUSE_DOOR_SWING.md` (0.4.773).

`J/` = `src/main/java/io/github/knaitoe/theoldesthouse/`, `A/` = `src/main/resources/assets/the_oldest_house/`.

## Global Constraints

- Version 0.4.774 (`gradle.properties`). No layout change.
- Protocol 210 → 211 (`HouseNetwork` registrar; the door swing in 0.4.773 took 210): the fitting gains a kind, so its block states change.
- Still not dealt, and no Witness source until part 8.
- The gauge is the reader's real food bar, put back exactly (level, saturation, exhaustion) when they leave the place.
- The gauge never kills, and food from outside does nothing in the terminal.
- One box for the reader's camp, the same forty things however many readers there are.
- Player-facing text: American spelling, plain words, never says how the reader feels, they/them for anyone unnamed.
- Commits as Knaitoe with no trailers. Never mention Claude, Anthropic, AI, agents or models. Branch `claude/awesome-euler-cbl1r2`.

## Review Focus

1. **Leaving by any way puts the bar back:**
   - walking out, dying and respawning in the House, logging in after the copy was let go;
   - a reader who never stepped down (left from the coach) is put back too;
   - a second ride starts from a fresh snapshot.
   (Task 1)
2. **Nothing is lost or made in the box:**
   - two readers in it at once see the same counts;
   - the morning ration takes exactly what it sets out;
   - the box takes nothing but the terminal's own food of this run.
   (Tasks 3, 4)
3. **A reader logs out and back in:**
   - their gauge stands where it was, and falls by the days they missed;
   - their share for a day they missed is not set out twice.
   (Tasks 1, 4)
4. **Seen, or not:**
   - taking from the box or from a person is seen only by someone awake and facing the reader within sight, or another reader
     watching;
   - nobody sees anything at night.
   (Task 5)
5. **Nobody is fed twice or not at all by the ration:**
   - Odile's share goes to Walt every morning;
   - the boy's share is filled first when the box runs short;
   - shares eaten at midday raise that person's gauge once.
   (Task 4)

---

## Fixed values

**The gauge** (`LowryHunger`):

| | |
|---|---|
| Snapshot | on arrival in a new ride (`own.getLong("LowryRun")!=r.id`), the food data's save tag into own `"LowryFood"` |
| Takes over | at commitment: own `"LowryGauge"` = the food level then; own `"LowryCharged"` = the stay's day |
| Daily fall | `FALL=4` per day, charged when a reader wakes (`dawn` and `wake`) for every day since `LowryCharged` |
| Eating | terminal food (`LowryThings.lent` from this run, and one of the four foods or the coffee): gauge += nutrition, at most 20 |
| Outside food | eaten, does nothing: the next tick presses the gauge back on |
| Pressed every tick | for a committed reader inside with the bay down: food level = gauge, saturation 0, exhaustion 0 |
| The floor | at 0: no `DamageTypes.STARVE` damage (the event is cancelled); a movement-speed modifier `-0.35 ADD_MULTIPLIED_TOTAL`, id `the_oldest_house:lowry_faint`; the client draws a closing vignette |
| Put back | when a living reader with `"LowryFood"` is not inside the place: food data read back from it, `"LowryFood"`, `"LowryGauge"`, `"LowryCharged"` removed, the modifier taken off, and a health packet sent |

**The terminal's food** (`LowryRegistry`, drawn by `tools/draw_lowry_art.py`; each named like the kiosk's, with no italics):

| Item id | Name | Nutrition | Stacks |
|---|---|---|---|
| `lowry_crackers` | Crackers | 2 | 16 |
| `lowry_nuts` | Peanuts | 1 | 16 |
| `lowry_candy` (exists) | Candy bar | 2 | 16, up from 1 |
| `lowry_soda` | Soda | 1, drunk (`UseAnim.DRINK`) | 16 |

**The box** (`LowryBox`), from the dawn into day 4 (index 2):

- It stands at `BOX=(-14,0,-172)`, facing EAST, at the north end of the Ashby camp's west row. It is a new `LowryBlock.Kind.BOX`,
  a cardboard carton, shape `(2,0,2)-(14,7,14)`.
- It starts with 12 crackers, 12 peanuts, 6 candy bars and 10 sodas (`STOCK`), each lent in the run.
- The camp's snack machine (`LowrySite.MACHINES.get(2)`, at (-15,0,-174)) and the other three are set to stage 1, broken open, at
  that dawn.
- It opens as a 3-row chest (`ChestMenu.threeRows`) over the run's one container, titled "The box". Only terminal food lent in
  this run can be put in it.
- Before day 4 a hand on the box cell does nothing: no block stands there until that dawn.

**The ration**, at each dawn into indexes 2 to 6:

- A share is 2 things on indexes 2 and 3, and 1 from index 4 (day 10, half rations).
- Shares are filled in order: Daniel, Tran, Walt, the readers woken that dawn (by roll), Benny, Ro, and Odile last.
- Each thing is taken from the kind with the most left (ties in the order crackers, peanuts, candy, soda).
- Odile's share is set in Walt's lap, so Walt has two shares and Odile none.
- A reader's share is lent into their hands as they wake, with the line: `"Odile has left your share beside you."`
- A share left unfilled because the box is empty is simply missing.

**The people's own gauge** (`Run.need`, the Ashby six by index `who`):

- Each starts at 16 and falls by `FALL` at each dawn, floored at 0.
- A person's share is eaten at `EAT_AT=2400` ticks into the day, unwatched or not: their gauge rises by its nutrition, at most
  20, and the share is gone.
- Food given to an Ashby person is eaten at once, by the same rule.
- Food given to anyone else is recorded only; their gauge is part 6's.

**Giving and taking** (a hand on a person, `LowryPeople.talk`):

| Hand | What happens |
|---|---|
| Holding terminal food | Give one: the item is gone from the hand; an Ashby person eats it; own `"Fed"` compound key `who` += 1; they say their `THANKS` line. |
| Sneaking, with the person's share still in their lap | Take it: the share is lent into the reader's hands; own `"TookFrom"` key `who` += 1; seen check (Task 5). |
| Otherwise | Talk, as before. |

**Taking from the box:**

- Counted as the lent terminal food in the reader's inventory and carried stack when the box opens, against the same count when it
  closes.
- A rise is taken: own `"TookMore"` += the rise. A fall is put back, and is not recorded.
- Then the seen check: own `"SeenTaking"` += 1 if seen.

**Seen** (`LowryPeople.seenBy(ServerLevel l,BlockPos base,ServerPlayer p)` returns `int`: a cast index, `-2` for another reader,
`-1` for nobody). Nobody sees at night. Otherwise the first, in cast order, of:

- a loaded person of Lowry, not dozing, within 12 blocks of the reader's eyes, who faces within 60° of the reader and has a clear
  line of sight to them;
- another living reader in the copy, not sleeping, within 16 blocks, with the reader inside their 70° view and a clear line.

When seen by a person, that person says their `SAW` line to the reader.

**Lines** (`LowryTexts`, by Ashby index; `THANKS_ANYONE` and `SAW_ANYONE` for everyone else):

| Who | THANKS | SAW |
|---|---|---|
| Walt | "That's kind of you. Thank you." | "I saw that." |
| Odile | "You need it more than I do. ...Thank you." | "That's from the count. I count it every morning." |
| Benny | "Thanks. I owe you." | "Hey. Hey, that's ours." |
| Ro | "Well. Look at you." | "Hungry?" |
| Mrs. Tran | "For him. Thank you." | "Put it back." |
| Daniel | "Thank you." | (nothing said) |
| anyone else | "Thank you." | "I saw that." |

`SHARE="Odile has left your share beside you."`, `BOX_TITLE="The box"`.

---

### Task 1: The gauge

**Files:**
- Create: `J/labyrinth/LowryHunger.java`
- Modify: `J/labyrinth/UntilEvening.java` (arrive: snapshot; commit: take over; dawn and wake: charge the fall)
- Modify: `J/client/LowryRideClient.java` (the vignette at nothing)
- Test: `J/gametest/UntilEveningHungerTests.java` (new, Until Evening namespace)

**Interfaces:**
- Produces:
  - `LowryHunger.FALL=4`;
  - `static void snapshot(ServerPlayer p,CompoundTag own)`;
  - `static void takeOver(ServerPlayer p,CompoundTag own,int day)`;
  - `static void charge(CompoundTag own,int day)`;
  - `public static int gauge(ServerPlayer p)` (-1 if none);
  - `public static boolean terminalFood(ItemStack s,long run)`;
  - `static void ate(ServerPlayer p,ItemStack s)`;
  - `static void putBack(ServerPlayer p,CompoundTag own)`;
  - `public static boolean faint(ServerPlayer p)`.
- Event handlers:
  - `LivingEntityUseItemEvent.Finish`: eating;
  - `LivingIncomingDamageEvent`: STARVE inside;
  - `ServerTickEvent.Post`: press, every tick; put back, every 20 ticks;
  - `PlayerEvent.PlayerChangedDimensionEvent`, `PlayerRespawnEvent`: put back.

- [ ] **Step 1: Write the failing tests** (batches `until_evening_hunger_*`):
  - `theBarIsTakenOverAtTheBay`: reader with food 17, saturation 5 before arriving. After the bay is committed, `gauge(p)==17`
    and the food bar reads 17 with saturation 0.
  - `outsideFoodDoesNothing`: committed reader, gauge 12; give a vanilla bread and `p.eat(level,bread)`. After 2 ticks, food level
    is 12.
  - `terminalFoodFeeds`: gauge 12; a lent crackers (`LowryThings.lend`) eaten via the Finish path (`LowryHunger.ate`). Gauge is 14
    and the bar is 14.
  - `theBarFallsEachDay`: gauge 12 on day 0; `toDay(1)` then the dawn path (`UntilEvening.dawnNow(l,b)`, a test hook that runs
    `dawn`). Gauge is 8. Two more days, gauge 0, never below.
  - `itNeverKills`: gauge 0 at hard difficulty; `p.hurt(damageSources().starve(),2)`. Health is unchanged, and `faint(p)` is true
    (the modifier is on).
  - `leavingPutsTheBarBack`: snapshot at food 17, saturation 5, exhaustion 1.5; commit, gauge falls to 9. Teleport the reader to
    the overworld. Within 40 ticks: food 17, saturation 5, exhaustion 1.5, no `"LowryFood"` in own, `faint(p)` false.

- [ ] **Step 2: Run; expect FAIL** — compile fails (no `LowryHunger`); after RED stubs, the assertions fail.

- [ ] **Step 3: Implement `LowryHunger`** per Fixed values. Wiring in `UntilEvening`:
  - `arrive`, new ride: `LowryHunger.snapshot(p,own)` (overwrites any old snapshot only if the old one was already put back: if
    `"LowryFood"` is still present from a prior ride, keep it, since the bar was never restored).
  - `commit`: `takeOver(p,own,r.day)`.
  - `wake(l,r,p,roll)`: `charge(own,r.day)` and save, before the share (Task 4).
  - The press runs from `LowryHunger`'s own tick over `UntilEvening.readers` of each running copy with `bayDown`, for readers
    in `committed`.
  - Add the test hook `UntilEvening.dawnNow(ServerLevel,BlockPos)`, which runs `night` then `dawn` at once.
  - Client: in `LowryRideClient`'s overlay hook (or a `RenderGuiLayerEvent.Post` on `VanillaGuiLayers.CAMERA_OVERLAYS` while a
    ride is known), when `mc.player.getFoodData().getFoodLevel()==0`, draw the vanilla vignette texture
    (`textures/misc/vignette.png`) at alpha .85, black, full screen.

- [ ] **Step 4: Run** `ue_one.sh` with the six methods; expect PASS.

- [ ] **Step 5: Commit** — "Until Evening 4: the reader's own bar is the gauge (0.4.774)".

### Task 2: The terminal's food

**Files:**
- Modify: `J/labyrinth/LowryRegistry.java` (three items; candy stacks 16; `Soda` class with `UseAnim.DRINK`)
- Modify: `J/labyrinth/LowryThings.java` (`food(Food kind,int n)` maker: named, no italics)
- Modify: `tools/draw_lowry_art.py` (three item textures, `ITEMS` entries)
- Test: `UntilEveningHungerTests`

**Interfaces:**
- Produces:
  - `LowryThings.Food{CRACKERS,NUTS,CANDY,SODA}`, each with `item()` and `name()`;
  - `static ItemStack food(Food f,int n)`.

- [ ] **Step 1: Write the failing test** `theTerminalsFood`:
  - each of the four makes a stack named as in Fixed values, with nutrition 2/1/2/1;
  - candy stacks to 16;
  - soda's use animation is DRINK;
  - each texture exists (`getResource("/assets/the_oldest_house/textures/item/lowry_"+id+".png")`).
- [ ] **Step 2: Run; FAIL.**
- [ ] **Step 3: Implement**, then run `python3 tools/draw_lowry_art.py` and `--check`.
- [ ] **Step 4: Run; PASS.**
- [ ] **Step 5: Commit** — "Until Evening 4: crackers, peanuts and soda (0.4.774)".

### Task 3: The box

**Files:**
- Create: `J/labyrinth/LowryBox.java`
- Modify: `J/labyrinth/LowryBlock.java` (`Kind.BOX`, appended last; its shape)
- Modify: `J/labyrinth/LowrySite.java` (`BOX`)
- Modify: `J/labyrinth/UntilEvening.java`:
  - `Run.box` (a `LowryBox.Stock`, a `SimpleContainer(27)` subclass);
  - save and restore the box as an item list;
  - at the dawn into index 2: place the box block, fill `STOCK`, set the machines to stage 1;
  - `use`: BOX → `LowryBox.open`.
- Modify: `tools/draw_lowry_art.py` (`'box'` kind, `box_0` model, `cardboard` texture)
- Modify: `J/network/HouseNetwork.java` ("211")
- Test: `J/gametest/UntilEveningBoxTests.java` (new)

**Interfaces:**
- Produces:
  - `LowryBox.STOCK`;
  - `LowryBox.count(Container c,Food f)`;
  - `LowryBox.take(Container c,long run)`, which removes one thing from the fullest kind and returns it, or EMPTY;
  - `static boolean open(ServerPlayer p,Run r)`;
  - `public static @Nullable Container box(BlockPos b)` (a test view);
  - `Stock.canPlaceItem`, which accepts only `LowryHunger.terminalFood(s,run)`.

- [ ] **Step 1: Write the failing tests** (batches `until_evening_box_*`):
  - `noBoxBeforeDayFour`: day 1, no BOX block at `BOX`, `box(b)==null`.
  - `theMachinesAreBrokenOpenOnDayFour`: `toDay(1)` then `dawnNow`, which brings index 2. A BOX block is at `BOX`; counts are
    12/12/6/10; all four machines are at stage 1.
  - `twoReadersSeeTheSameBox`: reader A opens and moves one cracker to their inventory (a slot click on the menu); reader B's open
    menu shows 11 crackers.
  - `onlyTheTerminalsFoodGoesIn`: `canPlaceItem` refuses bread and a lent cracker from another run, and takes a lent cracker from
    this run.
  - `theBoxIsKept`: take two candy bars; `resetNow` the run, as if let go from memory; `arrive` again. The box holds 4 candy bars.
- [ ] **Step 2: Run; FAIL.**
- [ ] **Step 3: Implement.** Then `python3 tools/draw_lowry_art.py`, `--check`, `python3 tools/verify_textures.py`.
- [ ] **Step 4: Run; PASS.**
- [ ] **Step 5: Commit** — "Until Evening 4: the machines broken open, and the camp's box (0.4.774)".

### Task 4: The ration, and eating at midday

**Files:**
- Modify: `J/labyrinth/LowryBox.java`:
  - `ration(ServerLevel l,Run r,List<ServerPlayer> woken)`;
  - `shares(ServerLevel l,Run r)`, which keeps the lap displays matching `r.share`;
  - `eat(Run r,int who)`.
- Modify: `J/labyrinth/UntilEvening.java`:
  - `Run.need[6]`, starting at 16;
  - `Run.share[6]`, a list of stacks;
  - `Run.ate`, the last day index the midday meal ran on;
  - saved and restored;
  - `dawn`: falls, then the ration, from index 2;
  - `days()`: at `dayT>=EAT_AT` and `ate<day`, everyone eats.
- Modify: `J/labyrinth/LowryTexts.java` (`SHARE`)
- Test: `UntilEveningBoxTests`

**Interfaces:**
- Produces:
  - `LowryBox.EAT_AT=2400`;
  - `public static int need(BlockPos b,int who)`;
  - `public static List<ItemStack> share(BlockPos b,int who)` (test views);
  - `LowryBox.SHARE_TAG="LowryShare"` on the displays.

- [ ] **Step 1: Write the failing tests:**
  - `odileSetsOutTheShares`: one reader; dawn into index 2. Each of Daniel, Tran, Benny and Ro has 2 things; Walt has 4; Odile has
    0; the reader holds 2 lent things and was told `SHARE`. The box holds 40-14=26. There are 5 `LowryShare` displays.
  - `theBoyFirst`: the box emptied down to 3 things before the dawn. Daniel has 2 and Tran 1; nobody else has any.
  - `halfFromDayTen`: dawn into index 4 with a full box. Every share is 1 (Walt 2).
  - `theyEatAtMidday`: after the index-2 dawn, skip `EAT_AT`. Daniel's need is 16-4·2+nutrition of his share, every share is
    empty, and there are no displays.
  - `aReaderWhoMissedTheMorning`: reader logged out across the index-2 dawn and comes back. They wake with no share, and their
    gauge is charged for both days.
- [ ] **Step 2: Run; FAIL.**
- [ ] **Step 3: Implement.**
- [ ] **Step 4: Run; PASS.**
- [ ] **Step 5: Commit** — "Until Evening 4: the morning ration, the boy first, and Odile's share to Walt (0.4.774)".

### Task 5: Giving, taking, and who sees

**Files:**
- Modify: `J/labyrinth/LowryPeople.java` (`seenBy`; routing at the top of `talk`)
- Modify: `J/labyrinth/LowryBox.java`:
  - `give(ServerPlayer p,LiteraryActor a,Run r)`;
  - `takeFrom(ServerPlayer p,LiteraryActor a,Run r)`;
  - the box count on open and close (a `ChestMenu` subclass with `removed`).
- Modify: `J/labyrinth/LowryTexts.java` (`THANKS`, `SAW`, `THANKS_ANYONE`, `SAW_ANYONE`, `BOX_TITLE`)
- Test: `UntilEveningBoxTests`

- [ ] **Step 1: Write the failing tests:**
  - `aGiftToOdile`: reader holds a lent cracker, uses it on Odile (`LowryPeople.talk`). The cracker is gone, Odile's need rose 2,
    own `Fed` has Odile's key at 1, and the reader heard `THANKS[ODILE]`.
  - `takingHisShare`: after the ration, a sneaking reader uses Daniel. Daniel's share is empty, the reader holds 2 more lent things,
    own `TookFrom` has Daniel's key at 1, and at midday Daniel's need rose by nothing.
  - `takingMoreFromTheBoxUnseen`: night-time-free; every person turned away (yaw set so they face away), and the reader opens the
    box, takes 3, closes. Own `TookMore`=3, `SeenTaking` absent, no SAW line.
  - `takingMoreFromTheBoxSeen`: Ro faces the reader at 4 blocks; take 1. `TookMore`=1, `SeenTaking`=1, and the reader heard
    `SAW[RO]`.
  - `puttingBackIsNotTaking`: the reader puts their own lent share into the box. `TookMore` absent.
  - `nobodySeesInTheDark`: during the night, `seenBy` is -1 with Ro facing the reader.
- [ ] **Step 2: Run; FAIL.**
- [ ] **Step 3: Implement.**
- [ ] **Step 4: Run; PASS.**
- [ ] **Step 5: Commit** — "Until Evening 4: giving, taking, and who sees it (0.4.774)".

### Task 6: Release

**Files:** `gradle.properties` (0.4.774), `README.md` (entry; 0.4.773 → Previous, 0.4.772 → Earlier),
`docs/UNTIL_EVENING_0_4_774.md` (new), `docs/UNTIL_EVENING_PROPOSAL.md` (part 4 built), `docs/MULTIPLAYER_AUDIT.md` (entry),
`CastConductTests`/`TogetherConductTests` if their sweep cases need the new kinds.

- [ ] **Step 1:** Write the doc and the entries.
- [ ] **Step 2:** Quick gate, the namespace, the `untilEvening` group sweep, and the architecture check, each in its own run.
- [ ] **Step 3: Commit** — "Until Evening, part 4: hunger, the box, rations, giving and taking (0.4.774)". Push.

# Until Evening, part 7: day 19, the plate, the doors, the bus out — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** The stay's last day and the way out of Lowry Transfer:

- day 19's room: the quiet camp gone, the poor camp down to Lyle, the staff door shut with smoke under it;
- Rudd comes for Lyle, and a reader can stand in front of him; the stand saves Lyle and costs the camp Ro;
- Benny brings each reader a plate from the bin fire and says it is Walt, and that Walt said yes; the plate can be eaten, set down,
  handed on or burned;
- two minutes later the loudspeaker says the bay doors are open: every light comes on, the bay doors go up, the staff door opens
  on what is behind it, and a coach is running in the bay with the day-1 driver at the wheel;
- the bus out: the driver tears the ticket; the survivors ride; Rudd offers each reader a candy bar from his sack; the receipt,
  the dashboard clock, the world's clock and the food bar all say it was one night; the coach's door opens on the hall;
- the reader who walks the cut leaves as somebody who left.

The ending is recorded for part 8's account. The story is still not dealt and adds no Witness source.

**Architecture:**

- `LowryLast` (new) holds day 19: the room at its dawn, Rudd and the stand, Benny's plate, the doors.
- `LowryOut` (new) holds the bus out: boarding, the ride, Rudd's candy bar, the proofs and the way to the hall; and the cut.
- `LowryDeaths` gains the dawn into day 19's goings; `LowryRide.Leg` gains `OUT`; `LowryCoach` gains the dashboard clock;
  `LowryBlock` gains the break room's day-19 fittings.

**Tech Stack:** NeoForge 21.1.251, Minecraft 1.21.1, Java 21; `tools/draw_lowry_art.py`, `tools/generate_lowry_audio.py`; NeoForge
game tests.

**Spec:** `docs/UNTIL_EVENING_PROPOSAL.md`: "Day 19", "Endings", "The bus out, and one night", "Builder's calls" (Walt is always
the plate; Rudd's table is moving in; behind the staff door on day 19; the clock outside; logging out in company), "Decisions" 8,
10, 11 and the ending; "How it would be built" part 7. Parts 1 to 6: `docs/UNTIL_EVENING_0_4_770.md` to `_776.md`.
`J/` = `src/main/java/io/github/knaitoe/theoldesthouse/`, `A/` = `src/main/resources/assets/the_oldest_house/`.

## Global Constraints

- Version 0.4.777 (`gradle.properties`). Layout unchanged.
- Protocol 213 → 214 (`HouseNetwork`): items (plate, ticket stub, Rudd's candy bar), fittings (grill, stockpot, coat pile, made-up
  couch, dashboard clock), the ride's `OUT` leg and the payload's `doors` flag.
- Still not dealt, and no Witness source until part 8. Part 7 records the ending; it does not write the account.
- Nothing of a body is drawn, and no death is shown. The meat is never named.
- Lowry's lent things never leave with a reader. The plate, the stub, Rudd's candy bar and Walt's letter are not lent. On the bus
  out the reader's receipt of this run stops being lent: it leaves with them.
- Copy: American spelling; plain words; they/them for anyone unnamed; never say how the reader feels.

## Review Focus

1. **Nobody is stranded:** a reader who logs out on day 19, at the doors or on the bus out comes back where the stay puts them and
   can still leave; the coach never leaves a living committed reader in the copy behind; a reader alone always reaches the hall.
2. **The stand:** one stand is enough in company; a reader at Rudd's table can stand; the stand costs Ro once; Lyle goes through
   the door only without one; a reader standing who logs out mid-stand neither saves nor strands Lyle.
3. **The plate:** one a reader, never to a reader at the table; each of its four uses happens once and is recorded once; it never
   duplicates by dropping, logging out or dying.
4. **The proofs:** the receipt keeps its day and hour; the world's clock moves to the next morning only for a reader alone and never
   goes back; the food bar is put back exactly.
5. **Leaving:** every reader who rides out or walks the cut keeps exactly the not-lent things and none of the lent ones, and their
   ending is recorded once.

---

## Fixed values

**The dawn into day 19** (`LowryDeaths`, day index 7; a new cause `TAKEN=5`):

- Walt is gone, SICK (as before).
- The quiet camp: Ada and Gannett's crowd (`GANNETT_A`, `_C`, `_D`) still living are gone, TAKEN.
- The poor camp: Gil, if living, is gone, TAKEN; Marnie, if living, walks down the cut, CUT. Lyle is left.
- Odile, Mrs. Tran and Daniel by their gauges, as before. Ro, Benny, Lyle and Corliss live.
- No room line is said for these: Benny's plate is how the camp hears of Walt.

**Day 19's room** (`LowryLast`, from the dawn into index 7):

- The bins: Ashby's lit (Benny's fire), the other three cold.
- The staff door is shut. From the waiting room before the doors: `SHUT_FAST="It's shut fast from the other side."`; from inside it
  always opens. Smoke rises at its foot on the waiting room side (server `SMOKE` particles, every 10 ticks).
- The break room holds new fittings (`LowryBlock.Kind`): `GRILL` on the counter by the kettle, `STOCKPOT` on it, `COAT_PILE` in
  the corner by the lockers; the couch at stage 1, made up as a bed. A hand on each:
  - `GRILL="A camp grill on the counter, still warm."`
  - `STOCKPOT="A stockpot with its lid on."`
  - `COAT_PILE="Coats and shoes in a pile, more than the room's own people would have worn."`
  - the couch at stage 1: `COUCH_BED="The couch is made up as a bed, with coats for blankets."`

**Rudd and Lyle** (`LowryLast`; `Run.stand`: 0 not yet, 1 stood, 2 not; saved "Stand"; `Run.ruddAt`, saved):

- At day time `RUDD_OUT=600` the staff door opens from inside; Rudd, Cope and Dena come out and walk to Lyle's seat (`DAY2[LYLE]`,
  the front rows), Rudd ahead. Rudd, aloud: `RUDD_LYLE="Lyle. Come on, son. There's room inside."`
- From Rudd's coming out until `STAND_WAIT=100` ticks after he reaches Lyle, a living reader standing up (not lying down, not on the
  bus) within `STAND_REACH=2.5` blocks of Lyle stands in front of him: own `"Stood"`=1. One is enough.
- With a stand (`stand`=1): Ro walks over and stands beside them; each reader who stood is beaten down (the blow, laid across their
  own chair, as a catch lays them; they can get up); Ro is beaten down where he stands. Rudd: `RUDD_RO="Suit yourself. He'll do."`
  Cope and Dena take Ro back through the staff door with Rudd; Ro is gone, TAKEN. Lyle sits back down.
- Without one (`stand`=2): Lyle gets up and goes with them through the staff door; Lyle is gone, TAKEN.
- The door shuts behind them.

**Benny's plate** (`LowryLast`; item `lowry_plate`, stacks to 1, food; custom data the run):

- `PLATE_AT=400` ticks after the stand is settled, Benny walks from his seat to Ashby's bin and stands by it, facing the rows.
- A hand on him there, by a committed reader with no plate yet this stay and not at Rudd's table: `PLATE="It's Walt. He said yes.
  He said you'd know he meant it."`; the plate goes into the reader's inventory (dropped at their feet if full); own `"Plate"`=1.
  At the table: `PLATE_TABLE="You've eaten."`; with one already: `PLATE_HAD="That one's yours."`
- Its uses, each recorded once:
  - eaten (held use, like food): the gauge filled to 20; own `"AtePlate"`=1; used up.
  - set down: tossed from the inventory; own `"PlateDown"`=1 (picked up again, it is the same plate).
  - handed on: a hand holding it on a living person of the terminal: they take it and eat; own `"PlateGiven"`=who+1; used up.
  - burned: on the reader's camp's bin, as any burnable (`LowryFire.burns` → `"plate"`), own `Burned.plate`.

**The doors** (`LowryLast`; `Run.doorsAt`, -1 until then, saved "DoorsAt"):

- `DOORS_AFTER=2400` ticks after Benny reaches the bin: the chime and the voice, `DOORS="Attention. The bay doors are open. Lowry
  Transfer thanks you for your patience."`
- Every `CEILING_LIGHT` in the copy lit (stage 0); the microphone's and kettle's lines as with power.
- All four bay doors up, with their sound.
- The staff door open for good; a hand on it does nothing.
- Coach B's front door open, its engine running (the client's idle loop while the payload's `doors` is true and the reader is in
  the bay or the waiting room), exhaust at its rear (server `CAMPFIRE_COSY_SMOKE`, every 10 ticks).
- The driver at B's wheel (`DRIVE`), from the doors. A hand on him: `DRIVER_TICKET="Ticket."`

**Boarding and the bus out** (`LowryOut`; `Run.boarded`, saved "Boarded"; `LowryRide.Leg.OUT`, coach R):

- A reader stepping aboard B after the doors is boarded once: the driver: `"Ticket."`; their ticket of this run becomes a stub
  (`lowry_stub`, not lent: `"Ticket stub"`, lore `"ONE WAY"`, their name, `"TORN"`); their receipt of this run stops being lent.
  Without a ticket: `DRIVER_ON="Get on."`
- B's door shuts 100 ticks after every living committed reader in the copy is aboard B, and never before; the white-out and the
  move to R follow, as at the kiosk; the leg becomes `OUT`.
- `OUT`: R pulls away over 200 ticks and runs at cruise for `OUT_TICKS=1200`, by day: the road's poles and banks, no headlights.
- Aboard R: the Ashby still living in their coach seats; Rudd two rows ahead of the readers' front seat, his sack beside him; Lyle,
  if he was saved, across the aisle from Rudd; the driver at the wheel.
- The dashboard clock (`LowryBlock.Kind.DASH_CLOCK`, on R's dash): a hand on it during `OUT`: `DASH_OUT="The clock on the dash
  says 10:52 AM."`; on the way in: `DASH_IN="The clock on the dash says 11:40 PM."`
- Rudd's candy bar: at `OUT` time `CANDY_AT=300` Rudd turns in his seat and, to each reader in turn (`CANDY_EVERY=60` apart), opens
  the sack: the panel line `SACK="He opens the sack. It is half full of candy bars, of a make the machines never sold."`, then Rudd:
  `"Let's all stay friends."`, replies `TAKE_IT="Take it"` and `LEAVE_IT="Leave it"`. Take it: `lowry_rudd_candy` (not lent, food,
  `"Starlite bar"`), own `"TookCandy"`=1. Leave it: own `"TookCandy"`=2.
- `CANDY_WAIT=400` ticks after the last reader's offer, or once every reader has answered, the coach's door opens on the hall: for
  each reader aboard, in order: the ending is recorded; the clock outside is set; the reader is sent back to the hall they came
  from (`LabyrinthDoors.sendBack`), and leaving puts their food bar back and takes back what is lent, as any leaving does.

**The ending** (own `"LowryEnding"`, not part of the stay's forgetting):

- `"ate_at_lowry"`: own `AtePlate` or `AteAtTable` > 0.
- `"went_out_hungry"`: otherwise, on the bus out.
- `"walked_the_cut"`: below.

**The clock outside:** on the bus out, when the server has one player: the world's day time is set to the morning after the night
the reader rode in (`(rideDay+1)*24000+1000`, `rideDay` the overworld day of the receipt, `Run.rideDay`, saved), and never earlier
than it already is.

**The cut** (`LowryOut`): from day index 1, a living committed reader past the cut's bend (x < -18 and z < -192 from the base):
white over 40 ticks, then sent back to the hall they came from as somebody who left. Own `"LowryEnding"`=`"walked_the_cut"`, own
`"WalkedCut"`+=1 (not forgotten); they leave the stay's roll, and their stay record is forgotten as a new ride forgets it. The rest of
the party's stay goes on.

---

### Task 1: The dawn into day 19, and its room

**Files:** Create `J/labyrinth/LowryLast.java`. Modify `LowryDeaths.java` (dawn index 7, `TAKEN`), `LowryFire.java` (day 19 bins),
`LowryStaff.java` (the door shut on day 19, `SHUT_FAST`), `LowryBlock.java` (kinds, couch stage), `LowrySite.java` (the fittings
placed at the dawn), `LowryTexts.java`, art (`tools/draw_lowry_art.py`), lang. Test: `J/gametest/UntilEveningLastTests.java` (new).

**Interfaces:** Produces `static void LowryLast.dawn(ServerLevel l,UntilEvening.Run r)` (from `UntilEvening.dawn` at index 7),
`static void LowryLast.tick(ServerLevel l,UntilEvening.Run r,List<ServerPlayer> in)` (from `days()` on index 7, before its return),
`public static final int LowryDeaths.TAKEN=5`.

- [ ] **Step 1: Failing tests:**
  - `theQuietCampIsGone`: at the dawn into day 19, Ada and the three of Gannett's crowd are gone, TAKEN, and Gannett's bin is cold
    while Ashby's is lit.
  - `thePoorCampIsLyle`: Gil and Marnie living at day 17's end are gone at the dawn into 19 (TAKEN, CUT); Lyle is in his seat.
  - `theDoorShutAndSmoking`: on day 19 the staff door is shut, a hand from the waiting room gets `SHUT_FAST`, from inside it opens.
  - `behindTheDoor`: the break room's grill, stockpot, coat pile and made-up couch, each with its line.
- [ ] **Step 2: Run; FAIL. Step 3: Implement. Step 4: Run; PASS; the namespace.**
- [ ] **Step 5: Commit** — "Until Evening 7: day 19's room (0.4.777)".

### Task 2: Rudd comes for Lyle

**Files:** `LowryLast.java`, `UntilEvening.java` (`Run.stand`, `ruddAt`, saved; STAY gains `Stood`), `LowryPeople.java` (Rudd, Cope,
Dena, Lyle and Ro spots while it happens), `LowryTexts.java`. Test: `UntilEveningLastTests`.

**Interfaces:** Produces `public static int LowryLast.stand(BlockPos b)` (0, 1 or 2).

- [ ] **Step 1: Failing tests:**
  - `lyleTakenWithoutAStand`: nobody near Lyle; at `RUDD_OUT` Rudd comes out, and Lyle is gone, TAKEN; `stand`==2; Ro lives.
  - `theStandCostsRo`: a reader beside Lyle as Rudd reaches him: own `Stood`==1, the reader laid down, Ro gone TAKEN, Lyle in his
    seat, `stand`==1.
  - `oneStandIsEnough`: two readers, one standing: Lyle saved; the other's own `Stood`==0 and not laid down.
  - `theTableCanStand`: a reader at Rudd's table, out of the break room, stands and saves Lyle.
- [ ] **Step 2: Run; FAIL. Step 3: Implement. Step 4: Run; PASS; the namespace.**
- [ ] **Step 5: Commit** — "Until Evening 7: Rudd comes for Lyle, and the stand (0.4.777)".

### Task 3: Benny's plate

**Files:** `LowryLast.java`, `LowryRegistry.java` (`PLATE`, food), `LowryPeople.java` (`talk` routes the plate and the plate given),
`LowryThings.java` (the toss), `LowryFire.java` (`"plate"`), `UntilEvening.java` (STAY gains `Plate|AtePlate|PlateDown|PlateGiven`),
`LowryTexts.java`, art, lang. Test: `UntilEveningLastTests`.

**Interfaces:** Produces `public static boolean LowryLast.plate(ItemStack s)`.

- [ ] **Step 1: Failing tests:**
  - `bennyBringsThePlate`: after the stand, Benny by Ashby's bin; a hand on him gives one plate, not lent, own `Plate`==1, his line;
    a second hand gives none.
  - `noPlateAtTheTable`: a reader at the table hears `PLATE_TABLE` and gets nothing.
  - `eatingThePlate`: eaten: gauge 20, own `AtePlate`==1, gone.
  - `handingItOn`: held on Odile: gone from the reader, own `PlateGiven`==ODILE+1.
  - `burningThePlate`: on Ashby's bin: own `Burned.plate`==1.
  - `settingItDown`: tossed: own `PlateDown`==1; picked up, no second record.
- [ ] **Step 2: Run; FAIL. Step 3: Implement. Step 4: Run; PASS; the namespace.**
- [ ] **Step 5: Commit** — "Until Evening 7: Benny's plate (0.4.777)".

### Task 4: The doors

**Files:** `LowryLast.java`, `LowryFire.java` (lights on at the doors), `LowrySite.java` (`bayDoors`), `LowryStaff.java` (open for
good), `LowryCoach.java` (B's door), `LowryPeople.java` (the driver), `UntilEvening.java` (`Run.doorsAt`, saved; payload `doors`),
`J/network/LowryRidePayload.java`, `J/network/HouseNetwork.java` (214), `J/client/LowryRideClient.java` (idle loop), `LowryTexts.java`.
Test: `UntilEveningLastTests`.

**Interfaces:** Produces `public static boolean LowryLast.doorsOpen(BlockPos b)`.

- [ ] **Step 1: Failing tests:**
  - `theDoorsOpen`: `DOORS_AFTER` after Benny reaches the bin: the voice said, all four bay doors up, every ceiling light lit, the
    staff door open and a hand on it does nothing.
  - `theCoachIsRunning`: B's front door open, the driver at B's wheel, his line `"Ticket."`; the payload's `doors` true.
- [ ] **Step 2: Run; FAIL. Step 3: Implement. Step 4: Run; PASS; the namespace.**
- [ ] **Step 5: Commit** — "Until Evening 7: the doors (0.4.777)".

### Task 5: The bus out, and the proofs

**Files:** Create `J/labyrinth/LowryOut.java`. Modify `LowryRide.java` (`Leg.OUT`), `LowryCoach.java` (dash clock), `LowryBlock.java`
(`DASH_CLOCK`), `LowryRegistry.java` (`STUB`, `RUDD_CANDY`), `LowryThings.java` (stub; receipt made own), `UntilEvening.java`
(`Run.boarded`, `rideDay`, saved; leg `OUT`; STAY gains `TookCandy`), `LowryPeople.java` (R's riders on `OUT`),
`J/client/LowryRideClient.java` (the road by day), `LowryTexts.java`, art, lang. Test: `J/gametest/UntilEveningOutTests.java` (new).

**Interfaces:** Produces `public static String LowryOut.ending(CompoundTag own)`.

- [ ] **Step 1: Failing tests:**
  - `boardingTearsTheTicket`: aboard B after the doors: the ticket is a stub, not lent; the receipt is no longer lent.
  - `itWaitsForEveryone`: two readers, one aboard: B's door stays open; both aboard: it shuts and the leg becomes `OUT`.
  - `whoRidesOut`: aboard R on `OUT`: Rudd, the living Ashby, Lyle only if saved, the driver.
  - `ruddsCandyBar`: at `CANDY_AT` the panel opens: "Take it" gives the bar, not lent, own `TookCandy`==1; a second reader's
    "Leave it", own `TookCandy`==2.
  - `theDashClock`: on `OUT`, `DASH_OUT`.
  - `outToTheHall`: after the offer, the reader is out of the place, holds the stub, the receipt and the bar and no lent thing,
    food bar as before; own `LowryEnding`=="went_out_hungry"; with `AtePlate`, "ate_at_lowry".
  - `theClockOutside`: alone, the world's day time is the morning after the ride's day; set later than that, unchanged.
- [ ] **Step 2: Run; FAIL. Step 3: Implement. Step 4: Run; PASS; the namespace.**
- [ ] **Step 5: Commit** — "Until Evening 7: the bus out, and one night (0.4.777)".

### Task 6: The cut

**Files:** `LowryOut.java`, `UntilEvening.java` (the roll, the forgetting). Test: `UntilEveningOutTests`.

- [ ] **Step 1: Failing tests:**
  - `walkedTheCut`: day 2, a reader past the bend: out of the place, own `LowryEnding`=="walked_the_cut", `WalkedCut`==1, no lent
    thing kept, the stay's record forgotten; a second reader's stay goes on.
  - `notOnDayOne`: on day 1 the leaves are shut and nobody reaches the bend (as before).
- [ ] **Step 2: Run; FAIL. Step 3: Implement. Step 4: Run; PASS; the namespace.**
- [ ] **Step 5: Commit** — "Until Evening 7: the cut (0.4.777)".

### Task 7: Release

**Files:** `gradle.properties` (0.4.777); `README.md` (entry; 0.4.776 → Previous, 0.4.775 → Earlier); `docs/UNTIL_EVENING_0_4_777.md`
(new); `docs/UNTIL_EVENING_PROPOSAL.md` (part 7 built); `docs/MULTIPLAYER_AUDIT.md` (entry).

- [ ] **Step 1:** Write the doc and the entries.
- [ ] **Step 2:** Run the full gate (`rel_gate.sh`).
- [ ] **Step 3: Commit** — "Until Evening, part 7: day 19 and the bus out (0.4.777)". Push.

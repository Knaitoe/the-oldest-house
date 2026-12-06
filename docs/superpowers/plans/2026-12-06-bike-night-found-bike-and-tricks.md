# Bike Night: a bike for every reader, and tricks — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Every reader whose night reaches the graveyard leaves with a bike (their own if they rode out on it, else a plain one), and
Bike Night's bikes do three tricks (wheelie, stoppie, no hands) on a new key, with Gus noticing; as 0.4.785.

**Architecture:** The plain bike is the existing keepsake item with model data 6, ridden as a `NightBike` with a synced plain flag
(`Stats.PLAIN`, the Hare's geometry, its own look); `BikeNight.leave` hands it to whoever has no bike to keep. Tricks live in
`RiddenBike` behind `tricks()` (true for `NightBike` only): a held trick key (third field of `BikeKeysPayload`) and the pedals, brake
and air drive a synced nose angle and hands-off amount; the client draws them.

**Tech Stack:** NeoForge 1.21.1, Java 21, GameTest (`the_oldest_house_bike_night`), Python art tool.

**Spec:** `docs/superpowers/specs/2026-12-06-bike-night-found-bike-and-tricks-design.md`

## Global Constraints

- Only a reader who rode out by the back gate on their own bike keeps a special make. Out readers get nothing new.
- The plain bike: `kept_bike` with CUSTOM_MODEL_DATA 6 (`KeptBikeItem.PLAIN`), named `Bike`, keepsake key `Bike`, once per reader.
- Account lines, verbatim: park `In the rack by the gate there was a bike nobody had come back for. I took it.`; lane `Against the wall
  by the door there was a bike nobody had come back for. I took it.` A taken reader's cue: `In the rack by the gate there is a bike
  nobody came back for. You take it.` / `Against the wall by the door there is a bike nobody came back for. You take it.`
- Trick key: `key.the_oldest_house.bike_trick`, default R, "Bike trick". Protocol `"222"`.
- Off the back: `It comes up and over, and you go off the back.` Hint: `<trick key> with the pedals: a wheelie  ·  with the brake: a
  stoppie  ·  in the air: no hands`.
- Gus's lines verbatim from the spec; once a night each; within 16 blocks.
- Tricks never on Borrasca's bikes or PackBikes. Nothing about tricks in the account or records.
- American spelling, plain words, they/them; never say how the reader feels. Never set "Ready" or call `LiteraryVignettes.ready`.

## Review Focus

1. A reader holding the trick key while just riding (no push, no brake) or while stopped: nothing happens. (Task 3:
   `theTrickKeyAloneDoesNothing`.)
2. A reader taken in the Hollow who leaves twice, or leaves and then the night resets: one plain bike, never two. (Task 1:
   `aTakenReaderFindsTheBikeWhenTheyLeave`.)
3. A reader with a plain bike on someone's Hopper pegs, or a second reader trying to board a plain bike: no pegs on it. (Task 1:
   `thePlainBikeRidesWithNoPerk`.)
4. Letting go of the key mid-trick always brings the wheel down without throwing the reader. (Task 3:
   `lettingGoBringsTheWheelDown`.)
5. A trick done where Gus is not (a kept bike at home): no line, no error. (Task 4: `gusSeesEachTrickOnce`.)

---

### Task 1: The bike every reader finds

**Files:** Modify `labyrinth/KeptBikeItem.java`, `labyrinth/NightBike.java`, `labyrinth/BikeNight.java` (`leave`),
`labyrinth/BikeNightTexts.java`, `gametest/BikeNightTests.java`.

**Interfaces — produces:** `KeptBikeItem.PLAIN=6`; `KeptBikeItem.plain(): ItemStack`; `KeptBikeItem.isPlain(ItemStack): boolean`;
`NightBike.plain(): boolean`; `NightBike.setUpPlain(ServerPlayer,float)`; record key `FoundBike`; `BikeNightTexts.FOUND_PARK`,
`FOUND_LANE`, `FOUND_PARK_NOW`, `FOUND_LANE_NOW`.

- [ ] **Step 1: Failing tests.**
  - `whoeverHasNoBikeToKeepFindsAPlainOne`: three readers as the kept-bike case (rode, pegs, foot), plus a fourth caught in town
    (`Caught` true) and carried out on pegs; all leave by the lane: the rider has the Hopper; the other three each have exactly one
    `kept_bike` with model data 6, named `Bike`, theirs (`Keepsakes.mine`), and `FoundBike` true; their accounts end with the lane line;
    the rider's has no found line. Leaving again gives nothing more.
  - `aTakenReaderFindsTheBikeWhenTheyLeave`: `Taken` true, not Through: leave by the park: one plain bike, the park cue, no account,
    not Completed; leaving again, nothing more.
  - `anOutReaderFindsNothing`: `Out` true: leave: no bike, no account.
  - `thePlainBikeRidesWithNoPerk`: ride a plain stack in the reader's own world: a `NightBike` with `plain()`, `stats()` equal to
    `Stats.PLAIN`'s numbers (top, turn, popHigh), no second rider can board, no beam after riding at speed, no card burst with sprint;
    off it, it is in the hand again.
  - The existing kept-bike case: the carried and walking readers now hold one plain bike each (not none).
- [ ] **Step 2: Run them; they fail.**
- [ ] **Step 3: Implement.** `KeptBikeItem.plain()` sets model data `PLAIN` and name `Bike`; `make()` still returns only the six;
  `ride` takes a plain stack (spawns a `NightBike` with `setUpPlain`, make HARE for its geometry, `keep()`). `NightBike`: synced
  `PLAIN`; `stats()` is `Stats.PLAIN` when plain; `canAddPassenger`, `isPickable`, `interact` treat it as no Hopper; `ridden` runs no
  lamp or card. `leave`: a reader who is Through and not keeping a make gets `FoundBike` and the plain bike after the account; the found
  line is the account's last; a Taken reader without `FoundBike` gets it, the cue, and nothing else; Out readers unchanged.
- [ ] **Step 4: Run every `BikeNightTests` method; all pass.**
- [ ] **Step 5: Commit** "Bike Night: every reader who reaches the graveyard finds a bike".

### Task 2: How the plain bike looks

**Files:** Modify `tools/draw_bike_night_art.py`, `client/BikeLook.java`, `client/BikeRenderer.java`; generated assets.

**Interfaces — consumes:** Task 1's `NightBike.plain()`, `KeptBikeItem.PLAIN`. **Produces:** `BikeLook.PLAIN`.

- [ ] **Step 1:** The tool draws `plain` on the Hare's geometry (hubs, axle, radii, saddle) with upright bars, mudguards and a
  kickstand, paint card `plain` (`#6e2b2b` frame, `#2a2522` trim, `#1d1b1a` saddle, `#1d1b1a` grips); models `plain_frame`,
  `plain_wheel`, `plain_0`, `plain_1`; the item override for model data 6 to `kept_bike_plain`. Its `--check` covers them.
- [ ] **Step 2:** `BikeLook.PLAIN` (registered with the others); `BikeLook.of(RiddenBike)` and `BikeRenderer` draw a plain `NightBike`
  with it.
- [ ] **Step 3:** Run the tool, its `--check`, `compileJava`, and the quick gate.
- [ ] **Step 4: Commit** "Bike Night: the plain bike's look".

### Task 3: Tricks

**Files:** Modify `labyrinth/RiddenBike.java`, `labyrinth/NightBike.java`, `labyrinth/NightBikes.java`, `network/BikeKeysPayload.java`,
`network/HouseNetwork.java` (protocol 222), `gametest/BikeNightTests.java`.

**Interfaces — produces:** `RiddenBike.keys(boolean jump,boolean turbo,boolean trick)`; `protected boolean tricks()`; synced
`nose()` (radians, + front up) and `hands()` (0..1); `shownNose(partial)`, `shownHands(partial)`; `Off.BACK`; `noseNow()`,
`handsNow()` for tests; constants `WHEELIE_POP`, `WHEELIE_PULL`, `BALANCE`, `DRIFT`, `LOOP`, `STOPPIE_FROM`, `STOPPIE_LIFT`,
`OVER_FRONT`, `HANDS_RATE`; `NightBikes.BACK`; `BikeKeysPayload(jump,turbo,trick)`.

- [ ] **Step 1: Failing tests** (on a `Strip`, a reader on a Wasp at a steady pace, keys set through `bike.keys`):
  - `aWheelieRisesWithThePedalsAndSinksWithout`: trick held, a push: nose at least `WHEELIE_POP`; pushes every 10 ticks for 3 s
    keep it between .2 and `LOOP`; no pushes: back to 0 within 40 ticks, the reader still on.
  - `pushingTooHardGoesOffTheBack`: trick held, a push every 2 ticks: off, `Off.BACK`, told `NightBikes.BACK`.
  - `theBrakeBringsTheFrontDown`: in a wheelie, the brake held: nose falls faster than without.
  - `aStoppieFromASteadyPaceIsSafe` and `aStoppieFromFlatOutGoesOverTheBars`: trick and brake from `STEADY`: nose below -.1 at some
    tick, back to 0 stopped, still on; from the bike's top: off, `Off.OVER`.
  - `noHandsInTheAirAndBackBeforeLanding` and `landingWithNoHandsThrowsTheRider`: a full hop; trick held in the air: hands reach 1;
    let go in time: lands on; held through landing: off, `Off.LANDING`.
  - `theTrickKeyAloneDoesNothing`: trick held riding with no push or brake for 2 s, and stopped: nose and hands stay 0.
  - `lettingGoBringsTheWheelDown`: in a wheelie at the balance point, trick let go: nose 0 within 10 ticks, still on.
  - `onlyBikeNightsBikesDoTricks`: a `BorrascaBike` with trick held and pushes: nose stays 0.
- [ ] **Step 2: Run them; they fail.**
- [ ] **Step 3: Implement** in `RiddenBike.ride` and `pedal`, gated by `tricks()` and the pedaller's held key: on the ground, moving,
  key held: a push adds `WHEELIE_POP` from level or `WHEELIE_PULL` above it; each tick `nose+=(nose-BALANCE)*DRIFT` while up, the
  brake takes `.04`; past `LOOP`, off the back. Key and brake held at or above `STOPPIE_FROM`: `nose-=STOPPIE_LIFT*speed/TOP` and
  settles `.02` back; below `-OVER_FRONT`, over the bars. Key let go, stopped, or the trick's condition gone: the wheel comes down
  at `.15` a tick, with `touched` when it lands from above `.2`. In the air: hands move toward the key by `HANDS_RATE`; a landing
  with hands above .5 is `Off.LANDING`; the nose eases to 0. A wheelie turns at .6 of its rate. `NightBike.tricks()` is true.
  Protocol 222.
- [ ] **Step 4: Run every `BikeNightTests` method; all pass.**
- [ ] **Step 5: Commit** "Bike Night: wheelies, stoppies and no hands".

### Task 4: The trick key, the drawing and Gus

**Files:** Modify `client/BikeClient.java` (the key, sending it, the rider's pitch, the view, the arms), `client/BikeRenderer.java`
(pitch plus nose), `client/mixin/PlayerPatMixin.java` (`BikeClient.pose`), `labyrinth/NightBikes.java` (hint),
`labyrinth/BikeNightGus.java` or `BikeNight.java` (Gus), `labyrinth/BikeNightTexts.java`, `assets/.../lang/en_us.json`,
`gametest/BikeNightTests.java`.

**Interfaces — consumes:** Task 3's `nose`, `hands`, `shownNose`, `shownHands`, trick events. **Produces:** `BikeClient.TRICK`;
`NightBikes.TRICK_KEY` bit; `BikeNightTexts.GUS_WHEELIE`, `GUS_STOPPIE`, `GUS_NO_HANDS`, `TRICK_HINT`.

- [ ] **Step 1: Failing tests:** `gusSeesEachTrickOnce` (in a night, Gus within 16: a wheelie held 20 ticks queues `GUS_WHEELIE`
  once; a second does not; a stoppie and a clean no-hands landing queue theirs; with Gus kept home, nothing); `theTrickKeyIsNamedOnce`
  (first mount after the change: the hint line with the trick key; a second mount: not again).
- [ ] **Step 2: Run them; they fail.**
- [ ] **Step 3: Implement** the key mapping (registered on the mod bus, the mod's key category), sent in `BikeClient.keys`; the rider
  pitched about the wheel's foot by the nose in `lean`; the view's pitch tipped by half the nose times `Comfort.effects()`; arms up
  and out by `shownHands` in `pose`; `BikeRenderer` draws pitch plus nose; the hint; Gus's lines through `saw` and `cheer`.
- [ ] **Step 4: Run every `BikeNightTests` method, `compileJava`, the quick gate.**
- [ ] **Step 5: Commit** "Bike Night: the trick key, how tricks look, and Gus".

### Task 5: Docs and version

**Files:** Create `docs/BIKE_NIGHT_TRICKS_0_4_785.md`; modify `README.md` (0.4.785 candidate, 0.4.784 previous, 0.4.783 earlier),
`docs/DESIGN_DOCUMENT.md`, `docs/VIGNETTE_RELEASE_CHECKLIST.md`, `gradle.properties` (`0.4.785`).

- [ ] **Step 1:** The doc (who finds which bike, the plain bike, the three tricks and their keys, Gus, the calls, testing) and entries.
- [ ] **Step 2:** The quick gate, every `BikeNightTests` method, the architecture case at 6g; all pass.
- [ ] **Step 3: Commit** "Bike Night: the docs for the found bike and tricks" and push.

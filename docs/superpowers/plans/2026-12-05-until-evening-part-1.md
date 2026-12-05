# Until Evening, part 1: Lowry Transfer, the coach in, the commitment — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** A reader sent to Until Evening by the operator's test door rides a night coach through a blizzard, stops at a lit kiosk
(eight quarters, one purchase, a receipt), pulls in at the Lowry Transfer bay, steps down (and cannot go back), and walks into an
empty terminal built whole.

**Architecture:** One new outdoor ONE_SHOT place, `UNTIL_EVENING` (slot 261), wired like Pinehook and copied per group by
`SceneInstances`. The coach never moves: three identical coach interiors stand on the site (R on the open road at the entry, K at
the kiosk, B at the bay). The ride is drawn by the client (passing poles and snowbanks, headlight beams, snow, fog) from a shared,
pure timeline, and the server moves every reader aboard from one coach to the next by the same relative offset while the fog is a
white-out. Everything a reader is handed is a lent item taken back when they leave.

**Tech Stack:** NeoForge 21.1.251, Minecraft 1.21.1, Java 21, Gradle 8.14.3; Python 3 art and audio generators in `tools/`;
NeoForge game tests.

**Spec:** `docs/UNTIL_EVENING_PROPOSAL.md` (sections "Where and how the reader comes in", "The terminal", "Builder's calls",
"Decisions"; "How it would be built", part 1).

Paths below are relative to the repo root; `J/` means `src/main/java/io/github/knaitoe/theoldesthouse/`, `A/` means
`src/main/resources/assets/the_oldest_house/`.

## Global Constraints

- Version 0.4.770 (`gradle.properties` `mod_version`), layout `LabyrinthBuilder.VERSION` 146 → 147 ("layout 147 appends slot
  261"), protocol `HouseNetwork` registrar "207" → "208".
- The place is not dealt and adds no Witness source in part 1 (`docs/VIGNETTE_RELEASE_CHECKLIST.md`, 0.4.754): `dealable()` returns
  false; the operator's test door (`/ghosthouse test vignette until_evening`) reaches it. The group, cast and two-reader sweeps take
  it now.
- Names: place id `until_evening`; the terminal is **Lowry Transfer**; title *Until Evening*. No sentence, name or place from the
  story is used.
- Player-facing text: American spelling; plain words; never says how the reader feels; they/them for anyone unnamed.
- No mention of Claude, Anthropic, AI, agents or models in code, comments, docs, file names or commits.
- Commits: `git -c user.name=Knaitoe -c user.email=91229993+Knaitoe@users.noreply.github.com commit`, no trailers of any kind. Branch
  `claude/awesome-euler-cbl1r2`.
- Every screen effect that shakes or flashes follows Distortion Effects (`client/Comfort`); fog and snow are weather, not effects.
- Part 1 has no people. The driver, the kiosk clerk and the passengers are part 2.

## Review Focus

1. **A reader who logs out mid-ride and back in after a swap** is put aboard the coach the ride is in now, at the same place in
   the aisle, never left in an empty coach R or K. (Task 5)
2. **A reader whose inventory is full** when the ticket, quarters or receipt are handed over is owed them and gets them when room
   appears; nothing is dropped on the ground. (Task 6)
3. **A reader who steps off at the kiosk and walks away** keeps the coach waiting; they cannot walk out of the scene (snowbanks
   bound the kiosk lot, fog hides the edge), and the coach door never shuts on anyone outside. (Task 5)
4. **Two readers at the bay, one stepped down and one still aboard:** the one down cannot leave by the rear door, the one aboard
   can, and the coach door stays open until the second steps down or leaves. (Task 7)
5. **A reader who throws away or dies holding a lent thing** gets it back; it never lies in the world for someone else, and every
   lent thing is taken back when they leave before the commitment. (Task 6)

---

## Layout (fixed numbers; local to the copy's base, x east, z south, the reader's walking level at the entry is y 0)

| Thing | Where |
| --- | --- |
| Place box | `new BoundingBox(-48,-5,-200,24,18,1)` |
| Open ground (the road, the bay's lanes, the kiosk lot) | snow walkable at y -1 (top blocks at y -2), packed snow fill to y -5 |
| Coach R (the ride) | origin (0,0,0): rear wall z +1 holds the House's entry door at (0,0,1) (`LabyrinthBuilder.doors`) |
| Coach K (the kiosk) | origin (-40,0,-40) |
| Coach B (the bay) | origin (4,0,-133); its step-out cell is (8,-1,-147) |
| Other bay coaches (exterior only) | origins (-14,0,-133), (-5,0,-133), (13,0,-133) |
| Kiosk | a hut, interior x -32..-30, z -56..-52, roof y 2; its counter is the west face x -33: coffee (-33,-1,-55), register (-33,-1,-54), candy (-33,-1,-53), lit sign above at (-33,1,-54); the lot round K and the hut bounded by snowbanks two high along x -47, x -28, z -62 and z -30 |
| Bay lanes | road level between the coaches, z -133..-149 |
| Platform | one step up from the lanes: walkable at y 0, z -150..-154, x -18..17, under a canopy roofed at y 5 with posts every 9 blocks along z -150 |
| Terminal floor | walkable at y 0 throughout (the waiting room, the rooms off it, the cut) |
| Waiting room | interior x -15..15, y 0..4, z -179..-156; walls x ±16, z -155 (platform side), z -180 (front side); roof y 5 |
| Bay doors | four roll-down doors 3 wide x 2 high in wall z -155, centred on x -14, -5, 4, 13 |
| Front doors | wall z -180, leaves at x -1 (drifted shut) and x 0 (opens) |
| The cut | from (0,0,-181) north to z -196, then west to x -24; one wide, snow walls to y 4; ends in a drift at (-25,0,-196) (part 7 makes it the walk) |
| Staff door | vanilla iron door in wall x -16 at z -167 |
| Break room | interior x -26..-17, z -170..-162; office interior x -26..-17, z -179..-172; a wooden door between at (-22,0,-171) |
| Way on (OnwardPlacements) | `LowrySite.ONWARD=(-27,0,-175)` in the office's west wall, facing east, `OnwardRegistry.SERVICE` (as Waxworks' staff way out) |
| Washrooms | two, interior x 17..23 at z -160..-157 and z -165..-162, doors in wall x 16 at z -158 and z -163 |
| Ticket window | wall x 16 at z -169 (shutter, bell beside at z -170), ticket office interior x 17..23, z -172..-167, no way in |
| Phones | wall x 16 at z -175 (working) and z -176 (dead) |
| Machines | one per wall: (-1,0,-156) facing north; (15,0,-172) facing west; (-15,0,-174) facing east; (-8,0,-179) facing south |
| Board | on wall z -180 (fittings at z -179), x -4..4, y 3..4; the day cell is the lower row's last, (4,3,-179), and reads 1; the clock at (-6,4,-179) |
| Chairs | four camps of bolted rows, each by its own wall, leaving a three-wide path from every bay door to the front doors |
| Windows | high windows y 2..3 every 4 blocks on walls x ±16 and z -180, drifted glass, snow packed outside to y 4 |

## Coach geometry (one builder for all four; origin = the rear-centre cell at walking level)

Interior x -2..2, y 0..2, z 0..-15. Shell: walls x ±3, floor y -1, roof y 3, front wall z -16, rear wall z +1. Aisle x 0.
Seat pairs (facing -z) at x -2,-1 and x 1,2 on rows z -2..-13 (48 seats). Stairwell x 1..2, z -14..-15. Driver's seat (-2,0,-15),
dash along z -16 at y 0, windshield z -16 y 1..2. Side windows y 1..2 on rows z -2..-13. Front door: wall x +3, z -14, two high,
opening on the ground at (4,-1,-14), one step down. Rear door: R has the House's spruce door; K and B have a `REAR_DOOR` fitting
drawn with the vanilla spruce door's models (hinge left) so the three look the same. Ceiling lights at y 2 every 3 rows.

## File Structure

- Create `J/labyrinth/UntilEvening.java`: the place's server logic (dealable, arrive, running, tick, use, locked, leave, clearAll,
  copy state).
- Create `J/labyrinth/LowryRide.java`: pure timeline (legs, durations, speed, distance, white-out), shared by server and client.
- Create `J/labyrinth/LowrySite.java`: builds the site (ground, terminal, rooms, bay, kiosk, cut) and holds the layout constants.
- Create `J/labyrinth/LowryCoach.java`: builds one coach (`Variant.INTERIOR`, `Variant.EXTERIOR`).
- Create `J/labyrinth/LowryThings.java`: ticket, quarters, receipt, coffee, candy bar; lending, owing, reclaiming.
- Create `J/labyrinth/LowryBlock.java`, `J/labyrinth/LowryRegistry.java`: the fitting family, items, sounds.
- Create `J/network/LowryRidePayload.java`; register in `J/network/HouseNetwork.java`.
- Create `J/client/LowryRideClient.java`: fog, white-out, snow, passing scenery, headlights, coach sounds.
- Create `tools/draw_lowry_art.py` (with `--check`) and `tools/generate_lowry_audio.py` (with `--check`).
- Create `J/gametest/UntilEveningTests.java` (namespace `the_oldest_house_until_evening`).
- Create `docs/UNTIL_EVENING_0_4_770.md`.
- Modify the integration points listed in Task 1.

---

### Task 1: The place, wired in, with nothing built yet but the ground

**Files:**
- Create: `J/labyrinth/UntilEvening.java`, `J/gametest/UntilEveningTests.java`
- Modify: `J/labyrinth/LabyrinthPlace.java` (append after `COLD_ROOM`, :772), `J/labyrinth/LabyrinthBuilder.java:44`,
  `J/labyrinth/LiteraryRooms.java:22,23,24,27,51`, `J/labyrinth/LiteraryVignettes.java` (:125 canDeal, :216 onArrive, :514-532
  retreatLocked, :556 clearAll, :576 running), `J/labyrinth/SceneInstances.java` (:50 COPYABLE, :72 PARTIES, :88 roll),
  `J/labyrinth/SceneClock.java:54`, `J/labyrinth/OnwardPlacements.java:61`, `J/labyrinth/DoorBleed.java:114`,
  `J/labyrinth/StaircaseProse.java:260`, `J/labyrinth/MiniatureNotes.java:195`, `J/gametest/ArchitectureTests.java:55`,
  `J/gametest/CastConductTests.java:191`, `J/gametest/GroupSweepTests.java:487`, `J/gametest/TogetherConductTests.java:129`,
  `build.gradle:240`, `tools/structure_groups.py` (REST), `.github/workflows/build.yml` (copy the pinehook-gameplay job,
  :2973-3007), `tools/generate_door_bleed_audio.py` (:99, :679)

**Interfaces:**
- Produces: `LabyrinthPlace.UNTIL_EVENING`; `UntilEvening.PLACE`, `MIN_PARTY=1`, `MAX_PARTY=6`,
  `static boolean dealable(LabyrinthData d, UUID reader)` (false), `static void arrive(ServerPlayer p, BlockPos base, CompoundTag own)`,
  `static boolean running(BlockPos base)`, `static boolean locked(ServerPlayer p)` (false for now), `static void clearAll()`,
  `static Set<UUID> places(BlockPos base)` (SceneInstances' roll, same contract as `Pinehook.places`: the readers the copy keeps a
  place for: those inside and, from Task 7, those committed and away), `static void build(ServerLevel l, BlockPos b)`
  (ground only in this task; Tasks 3 and 4 fill it).

- [ ] **Step 1: Write the failing tests** in `UntilEveningTests` (copy `PinehookTests`' fixture, `parts()` and `@AfterBatch` shape;
  batch `until_evening`, timeout 8000):
  - `placeIsWiredAndNotDealt`: `LabyrinthPlace.byId("until_evening")==UNTIL_EVENING`, slot 261, `outside`, `isLiterary`,
    COPYABLE with party 1..6, `!UntilEvening.dealable(d,reader)` for a reader at depth 30, SceneClock mode gives 18000.
  - `aReaderArrivesInsideThePlace`: the fixture's `player(...,UNTIL_EVENING)` stands inside `IndianLakeRooms.bounds(base,place)`
    and on solid ground at (0,-1,-3) or higher.
- [ ] **Step 2: Run them to see them fail.** `gradle runGameTestServer -PgameTestNamespaces=the_oldest_house_until_evening`
  Expected: compile failure (no `UNTIL_EVENING`).
- [ ] **Step 3: Add the enum entry, wiring and ground.** `UNTIL_EVENING("until_evening",Kind.ONE_SHOT,261,new BoundingBox(-48,-5,-200,24,18,1),literaryEntry())`
  with a javadoc line naming the version and doc. SceneClock: midnight (a mode that gives 18000). DoorBleed:
  `UNTIL_EVENING(new Spec().drawn(1).light(0xBFD4FF,Rhythm.STEADY).glow(.4F).sound("bleed.until_evening"))`, subtitle
  `"An engine idles and wind drives snow, behind a door"`, audio row from existing clips (engine-like low clip plus wind).
  StaircaseProse: `"the night coach to Lowry"`. Onward door: `LowrySite.ONWARD` (Layout table; Task 4 builds the wall it stands
  in). Sweeps: one
  `cast_until_evening`, `group_until_evening`, `together_until_evening` test each, as for Pinehook. Layout 147. build.gradle and
  structure_groups.py: namespace in the default list and in REST. CI: an `until-evening-gameplay` job copied from
  `pinehook-gameplay` with `-PgameTestNamespaces=the_oldest_house_until_evening` and N equal to the class's `@GameTest` count.
- [ ] **Step 4: Run the tests to see them pass**, then `python3 tools/structure_groups.py --check` and
  `python3 tools/generate_door_bleed_audio.py --check`. Expected: all pass.
- [ ] **Step 5: Commit** ("Until Evening: the place, not yet dealt (0.4.770)").

### Task 2: The fitting family and its art

**Files:**
- Create: `J/labyrinth/LowryBlock.java`, `J/labyrinth/LowryRegistry.java`, `tools/draw_lowry_art.py`, generated
  `A/blockstates/lowry_fitting.json`, `A/models/block/lowry/*.json`, `A/textures/block/lowry/*.png`, item models and textures,
  lang keys
- Modify: `J/TheOldestHouse.java:130` (register), `.github/workflows/build.yml:180` (quick gate `--check`), `UntilEveningTests`

**Interfaces:**
- Produces: `LowryBlock` (`HorizontalDirectionalBlock`, `KIND` enum property, `STAGE` 0..3, `FACING`; `static BlockState of(Kind,Direction,int stage)`,
  `static boolean is(BlockState,Kind)`, `static int stage(BlockState)`; `useWithoutItem` → `UntilEvening.use(ServerPlayer,BlockPos,BlockState)`),
  `LowryRegistry.FITTING`, items `TICKET`, `QUARTER`, `RECEIPT`, `COFFEE`, `CANDY`, sounds `ENGINE`, `IDLE`, `WIND`, `COACH_DOOR`,
  `REGISTER`, `KIOSK_BELL`, `HUM`.
- Kinds (stages in brackets where more than one): coach `SEAT`, `SEAT_DRIVER`, `DASH`, `PANEL` (inside wall), `WINDOW` (side, dark
  glass, snow streaks outside), `WINDSHIELD`, `ROOF_LIGHT`, `STAIRWELL`, `FRONT_DOOR` [0 shut, 1 open; lower and upper by `KIND`
  `FRONT_DOOR_TOP`], `REAR_DOOR` / `REAR_DOOR_TOP` (vanilla spruce door models, hinge left, shut), exterior `SHELL`, `SHELL_WINDOW`,
  `SHELL_FRONT`, `SHELL_WHEEL`, `SHELL_ROOF`; terminal `CHAIR_ROW` (bolted, two seats to a block), `MACHINE` / `MACHINE_TOP`
  [0 whole, 1 broken, 2 emptied], `BOARD` (blank bay flaps), `BOARD_DAY_A` [days 1,2,4,7], `BOARD_DAY_B` [10,14,17,19], `CLOCK`,
  `PHONE` [0 working, 1 dead], `SHUTTER`, `BELL`, `BIN` [0 cold, 1 lit], `BAY_DOOR` [0 up, 1 down], `DRIFTED_GLASS`, `FRONT_LEAF`
  [0 shut, 1 open] / `FRONT_LEAF_TOP`, `CEILING_LIGHT`, `LOCKERS`, `COUCH`, `PAPERBACKS`, `KETTLE`, `ROUTE_MAP`, `PAPERS`, `MIC`,
  `CANOPY`; kiosk `KIOSK_COUNTER`, `KIOSK_COFFEE`, `KIOSK_CANDY`, `KIOSK_REGISTER`, `KIOSK_SIGN`; road `SNOW_POLE` (a red-tipped
  plow marker with a reflector, used by the client's passing scenery).
- Light: `ROOF_LIGHT` 9, `CEILING_LIGHT` 13, `KIOSK_SIGN` 15, `CLOCK` 4, machines 7; all others 0. Collision for seats, chairs,
  machines, counter, lockers, couch, doors when shut, shell kinds; none for papers, map, mic, kettle, bell, sign, pole.

- [ ] **Step 1: Write the failing test** `everyFittingHasItsShapeAndLight`: for every `Kind` and stage, `of(...)` places, has a
  model resource (`A/models/block/lowry/<kind>_<stage>.json` exists via the resource manager or the generated list), the light
  levels above, and collision only for the kinds above.
- [ ] **Step 2: Run it to see it fail** (missing classes).
- [ ] **Step 3: Write `LowryBlock`, `LowryRegistry`** (pattern: `PinehookBlock`, `PinehookRegistry`; unbreakable `fixed(...)`, no loot)
  **and `tools/draw_lowry_art.py`** (pattern: `draw_pinehook_art.py`; 16×16 pixel art, `files()` writes models/blockstates/items,
  `NAMES` into lang, `main()` with `--check`). Palette: brick red-brown, hospital-green enamel for the terminal's fittings, chrome,
  amber machine light, the coach's cream body with a maroon stripe, the night outside a near-black blue. Items: ticket (a stiff
  card, "ONE WAY"), quarter, receipt (a curled slip), coffee (a paper cup with a lid), candy bar (small, brown wrapper with an
  orange band: the machines' bar).
- [ ] **Step 4: Run** the test, `python3 tools/draw_lowry_art.py --check`, and `gradle compileJava`. Expected: pass.
- [ ] **Step 5: Commit** ("Until Evening: the terminal's and the coach's fittings").

### Task 3: The coach

**Files:**
- Create: `J/labyrinth/LowryCoach.java`
- Modify: `J/labyrinth/UntilEvening.java` (`build` places R, K, B and the three exteriors), `UntilEveningTests`

**Interfaces:**
- Produces: `LowryCoach.build(ServerLevel l, BlockPos origin, Variant v)`; `enum Variant{INTERIOR,EXTERIOR}`;
  `static final BlockPos FRONT_DOOR=new BlockPos(3,0,-14)`, `STEP_OUT=new BlockPos(4,-1,-14)`, `REAR=new BlockPos(0,0,1)` (relative
  to a coach origin); `static boolean aboard(BlockPos origin, Vec3 pos)` (inside the interior box); `static void setFrontDoor(ServerLevel l, BlockPos origin, boolean open)`
  (plays `COACH_DOOR`).
- Consumes: `LowryBlock.of`, `LowryRegistry.FITTING` (Task 2).

- [ ] **Step 1: Write the failing tests:**
  - `theCoachIsWalkableAndShut`: in each of R, K, B: the aisle x 0 from z 0 to z -14 is two high and clear; 48 `SEAT` blocks
    facing north; the front door shut; every wall cell of the shell solid (no gap a body passes
    through: test each cell of walls x ±3, z -16, z +1, y 0..2 except the rear door and front door, and the roof).
  - `theRearDoorsLookTheSame`: R's (0,0,1) is the House's spruce door, K's and B's are `REAR_DOOR`/`REAR_DOOR_TOP`; the fitting's
    model JSON parents `minecraft:block/spruce_door_bottom_left` and `..._top_left`.
  - `theBayCoachesAreShellsOnly`: the three exterior coaches have no interior cell a player could enter (their doors are `SHELL`).
- [ ] **Step 2: Run to see them fail.**
- [ ] **Step 3: Write `LowryCoach.build`** per "Coach geometry" above; `UntilEvening.build` calls it for R (INTERIOR, then
  `LabyrinthBuilder.doors(l,b,PLACE)` so the House's door sits in R's rear wall), K, B (INTERIOR) and the three EXTERIOR origins.
- [ ] **Step 4: Run to see them pass.**
- [ ] **Step 5: Commit** ("Until Evening: the night coach").

### Task 4: Lowry Transfer and the kiosk, built whole

**Files:**
- Create: `J/labyrinth/LowrySite.java`
- Modify: `J/labyrinth/UntilEvening.java` (`build`), `J/labyrinth/LiteraryRooms.java` (source and ending), `J/labyrinth/BoardSigns.java`
  (append `LOWRY` after `GRAVE_14`), `tools/draw_board_signs.py`, `UntilEveningTests`

**Interfaces:**
- Produces: `LowrySite.build(ServerLevel l, BlockPos b)`; constants (all relative to base, as in the Layout table)
  `R`, `K`, `B` (coach origins), `KIOSK_COFFEE`, `KIOSK_CANDY`, `KIOSK_REGISTER`, `BAY_DOORS` (list of 4 lower-left cells),
  `READERS_BAY_DOOR` (the one in front of B), `FRONT_LEAF`, `CUT_END`, `STAFF_DOOR`, `BOARD_DAY`, `PHONES` (2), `MACHINES` (4),
  `WAITING_ROOM` (an `AABB` relative box), `BAY` (an `AABB` relative box: the lanes and the platform, x -18..17, y -1..2,
  z -154..-133, less the coach shells), `ONWARD`; `SOURCE` = the office's passenger list on the desk (a lectern-height prop, per
  ArchitectureTests:327), `ENDING` = the ticket window's counter.
- Sign: `LOWRY(…,"LOWRY TRANSFER, white capitals on a green enamel board over the bay")`, placed centred over the canopy facing
  south.

- [ ] **Step 1: Write the failing tests:**
  - `theTerminalIsBuiltWhole`: every Layout row's fitting is where the table puts it (four whole machines, the board with day 1,
    two phones (stage 0 and 1), shutter and bell, the staff door an iron door and shut, lockers/couch/paperbacks/kettle in the break
    room, route map/papers/mic in the office, four bay doors up, both front leaves shut, the LOWRY sign).
  - `everyWayThroughIsOpenAndEveryOtherShut`: a path search over walkable cells (feet air, head air, solid below) finds B's
    `STEP_OUT` → `READERS_BAY_DOOR` → front leaf (once opened) → `CUT_END`; finds no path from the waiting room into the break room
    with the iron door shut; none into the ticket office; none from the kiosk lot past its snowbanks; none from the bay to coach R
    or K.
  - `theWindowsAreDrifted`: outside every `DRIFTED_GLASS` cell, the cells out to two blocks are snow up to y 3.
  - `boundsReachEverything`: `IndianLakeRooms.bounds` and `LabyrinthPlaces.placeBounds` contain the cut's end, the office's far
    corner, the kiosk lot's corners and coach R's rear door.
- [ ] **Step 2: Run to see them fail.**
- [ ] **Step 3: Write `LowrySite.build`** from the Layout table. Ground first, then terminal shell (bricks, `CHAIR_ROW`s, fittings),
  rooms, canopy, the cut, drifts, kiosk lot; coaches last (Task 3's builder). Lights: `CEILING_LIGHT` every 5 blocks in the
  waiting room. Everything is laid out from these constants, never read back from the world (checklist 0.4.749).
- [ ] **Step 4: Run to see them pass,** plus `python3 tools/draw_board_signs.py --check` and the `ArchitectureTests` source check.
- [ ] **Step 5: Commit** ("Until Evening: Lowry Transfer and the last stop, built whole").

### Task 5: The ride

**Files:**
- Create: `J/labyrinth/LowryRide.java`, `J/network/LowryRidePayload.java`
- Modify: `J/labyrinth/UntilEvening.java`, `J/network/HouseNetwork.java` (registrar "208", register the payload),
  `UntilEveningTests`

**Interfaces:**
- Produces (pure, no Minecraft state): `LowryRide`:
  - `enum Leg{TO_KIOSK,AT_KIOSK,TO_LOWRY,AT_BAY}` with `coach()` → `'R','K','R','B'`.
  - `static final int TO_KIOSK_TICKS=2400, TO_LOWRY_TICKS=1200, WHITEOUT_TICKS=60, CLEAR_TICKS=80, KIOSK_MIN_TICKS=400,
    DOOR_OPENS_AT=100, LEAVE_AFTER_DOOR_SHUT=40;`
  - `static final double CRUISE=0.6;` blocks per tick.
  - `static double speed(Leg leg, int t)`: TO_KIOSK: CRUISE until `TO_KIOSK_TICKS-200`, then smoothstep down to 0 at the end;
    TO_LOWRY: smoothstep up over the first 200 ticks, CRUISE, smoothstep down over the last 200; AT_* : 0.
  - `static double distance(Leg leg, int t)`: the integral of `speed` from 0 to t (closed form or summed per tick; must equal the
    sum of `speed(leg,i)` for i < t to within 1e-6).
  - `static double whiteout(Leg leg, int t, int sinceDoorShut)`: 0..1. Rises linearly to 1 over the last `WHITEOUT_TICKS` of
    TO_KIOSK and TO_LOWRY; falls from 1 to 0 over the first `CLEAR_TICKS` of AT_KIOSK and AT_BAY, and of TO_LOWRY; at AT_KIOSK it
    rises again over `WHITEOUT_TICKS` starting `LEAVE_AFTER_DOOR_SHUT` ticks after the door shuts (`sinceDoorShut<0` means not shut).
  - `static boolean ends(Leg leg, int t, int sinceDoorShut)`: TO_KIOSK at `TO_KIOSK_TICKS`, TO_LOWRY at `TO_LOWRY_TICKS`, AT_KIOSK
    when `sinceDoorShut >= LEAVE_AFTER_DOOR_SHUT+WHITEOUT_TICKS`; AT_BAY never.
- `LowryRidePayload(BlockPos coachOrigin, int leg, long legStart, long doorShutAt)` (`doorShutAt` -1 when open or not relevant):
  sent to every reader in the copy at each leg change, at arrival and at login.
- `UntilEvening` copy state (one per copy base, saved in the place's world tag the way `HotelVignette.world/saveWorld` does, keyed
  by base): `long run`, `Leg leg`, `long legStart`, `long doorShutAt`, `Set<UUID> readers`.
  - `static void swap(ServerLevel l, BlockPos base, char from, char to)`: every reader inside `from`'s interior is moved by the
    offset between the two origins, keeping yaw, pitch and velocity (`teleportTo` same level, relative rotation).
  - At AT_KIOSK, `DOOR_OPENS_AT` ticks in, K's front door opens. It shuts when `KIOSK_MIN_TICKS` have passed and every living
    reader of the copy is aboard K; `doorShutAt` is set then.
  - At AT_BAY, B's front door opens `DOOR_OPENS_AT` ticks in.
  - `arrive`: a new run starts (leg TO_KIOSK, legStart now) if the copy has none; a reader arriving into a running copy, or logging
    back in to one, is put aboard the coach `leg.coach()` names, at the same offset from its origin as from R's (their saved offset
    from the last time they were aboard, else (0.5,0,-3)).
  - A copy with no reader inside and no committed reader away for 200 ticks is reset (Task 7 adds the committed set).

- [ ] **Step 1: Write the failing tests:**
  - `theRideTimelineHolds` (pure): `speed(TO_KIOSK,0)==CRUISE`; `speed(TO_KIOSK,2399)<0.01`; `speed(TO_LOWRY,0)==0`;
    `distance(TO_KIOSK,2400)` equals the per-tick sum; `whiteout(TO_KIOSK,2340,-1)==0`, `whiteout(TO_KIOSK,2400,-1)==1`;
    `whiteout(AT_KIOSK,0,-1)==1`, `whiteout(AT_KIOSK,80,-1)==0`; `ends(AT_KIOSK,9999,99)` true, `ends(AT_KIOSK,9999,-1)` false.
  - `theCoachStopsAtTheKioskAndGoesOnToLowry`: a reader arrives; `skip` to the end of TO_KIOSK: they are now aboard K at the same
    offset and yaw (±0.01); K's door opens at 100; the reader stays aboard; after `KIOSK_MIN_TICKS` the door shuts; 100 ticks later
    they are aboard R in TO_LOWRY; at its end aboard B; B's door opens.
  - `theCoachWaitsForAReaderAtTheKiosk`: two readers; one steps out to the kiosk lot; the door does not shut while they are out,
    however long; it shuts within 2 ticks of them stepping back aboard (and `KIOSK_MIN_TICKS` passed); neither is left outside.
  - `aReaderWhoLogsOutIsPutBackAboard`: a reader logs out in TO_KIOSK at (1.5,0,-6) of R; the ride swaps to K; they log back in
    and stand at (1.5,0,-6) of K. (Use the fixture's logout/login helpers as `PinehookTests` does for `pinehook_dropped`.)
  - `aLateReaderBoardsTheCoachTheRideIsIn`: a second reader arriving during AT_KIOSK stands in K, not R.
- [ ] **Step 2: Run to see them fail.**
- [ ] **Step 3: Write `LowryRide`, the payload, and the copy logic in `UntilEvening`** (tick from LiteraryVignettes' per-reader tick
  switch, :597, de-duplicated per copy per tick). Add `skip(ServerLevel,BlockPos base,int ticks)` and `resetNow` test hooks like
  Pinehook's.
- [ ] **Step 4: Run to see them pass.**
- [ ] **Step 5: Commit** ("Until Evening: the ride in, the last stop and the bay").

### Task 6: The ticket, the kiosk and what is lent

**Files:**
- Create: `J/labyrinth/LowryThings.java`
- Modify: `J/labyrinth/UntilEvening.java` (`use` for the kiosk kinds, arrival hands the ticket), `UntilEveningTests`

**Interfaces:**
- Produces: `LowryThings`:
  - `static ItemStack ticket(ServerPlayer p)`: name "Ticket", lore `"ONE WAY"`, `"<the reader's name>"`, `"TO: "` followed by a
    rubbed-out blank (`"TO: ░░░░░░░"`).
  - `static ItemStack quarters(int n)`: `QUARTER` ×n, name "Quarter".
  - `static ItemStack receipt(Purchase what, long overworldDay)`: name "Receipt", lore `"LAST STOP"`, `"<MM/DD>  11:52 PM"`,
    `"COFFEE        .50"` | `"CANDY BAR     .50"` | `"NO SALE"`, `"THANK YOU"`; custom data `Day` (overworld day) and `At` (game
    time) for part 7. `MM/DD` from `day % 365` on a non-leap calendar (day 0 = 01/01).
  - `enum Purchase{COFFEE,CANDY,NOTHING}`; `static void lend(ServerPlayer p, ItemStack s, long run)`: tags custom data
    `Lowry` = run, gives to the main hand if empty (ticket only) else the inventory, else records it as owed in `own`.
  - `static void tick(ServerPlayer p)` (every 10 ticks): gives what is owed when there is room; reclaims every lent item when the
    reader is not inside the place.
  - `@SubscribeEvent` toss: a tossed lent item is cancelled and given back; death drops: lent items removed from drops and
    re-lent on respawn inside the place.
  - Coffee: drinkable (paper cup back after), nutrition 2; candy bar: nutrition 2, eaten quickly. (Part 4 decides how the
    terminal's food bar treats them.)
- Kiosk: a reader who has not bought (own `Kiosk` unset) and uses `KIOSK_COFFEE`, `KIOSK_CANDY` or `KIOSK_REGISTER` gets that thing
  (or nothing), six quarters if they bought and eight if not, and the receipt; `REGISTER` sound; own `Kiosk` = the purchase. A
  second use says on the action bar "The register drawer is shut." and gives nothing.

- [ ] **Step 1: Write the failing tests:**
  - `aReaderHoldsTheirOwnTicket`: on arrival the main hand (if empty) holds the ticket with their name and ONE WAY.
  - `theLastStopSellsOneThing`: coffee → 1 coffee, 6 quarters, receipt with "COFFEE        .50" and `Day` = the overworld day; a
    second use of the candy rack gives nothing; another reader using the register gets 8 quarters and "NO SALE".
  - `aFullInventoryIsOwedNotDropped` (Review Focus 2): fill all 36 slots and the offhand; arrive and buy candy; no `ItemEntity`
    within 8 blocks; free a slot; within 20 ticks the owed things are in the inventory.
  - `lentThingsComeBack` (Review Focus 5): tossing the receipt leaves no `ItemEntity` and the receipt is back; killing the reader
    drops none of the lent things; walking out through R's rear door into the House leaves none of them in the inventory.
- [ ] **Step 2: Run to see them fail.**
- [ ] **Step 3: Write `LowryThings` and the kiosk `use` branch** (pattern: `WaxNight` lend/reclaim, :51, :75-102, :139).
- [ ] **Step 4: Run to see them pass.**
- [ ] **Step 5: Commit** ("Until Evening: the ticket, the quarters and the receipt").

### Task 7: The rear door, the step down and the bay doors

**Files:**
- Modify: `J/labyrinth/UntilEvening.java` (`locked`, rear-door `use`, commitment, bay doors), `J/labyrinth/LiteraryVignettes.java`
  (`retreatLocked` already calls `locked`), `UntilEveningTests`

**Interfaces:**
- Produces: `static boolean locked(ServerPlayer p)`: inside the place and own `Committed` equals the copy's run. Commitment: a
  reader whose feet are inside `LowrySite.BAY` (outside B) during AT_BAY gets own `Committed` = run and is added to the copy's
  committed set.
- Rear doors: using a `REAR_DOOR`/`REAR_DOOR_TOP` in K or B sends an uncommitted reader back the way R's real door does
  (`LabyrinthDoors.sendBack(player, …)` with the same fades R's door uses); for a committed reader it does nothing but rattle (a
  door-locked sound) and the action bar says "It does not open from this side.". R's real door is held shut for a committed reader
  by `retreatLocked` as for every story.
- B's front door shuts when every living reader of the copy is committed or gone. Each bay door is up until every committed
  reader of the copy is inside `WAITING_ROOM`; then all four roll down (`BAY_DOOR` stage 1, a long rattle) and stay down.

- [ ] **Step 1: Write the failing tests:**
  - `steppingDownIsForGood`: at AT_BAY a reader steps to `STEP_OUT`; `locked` is true; using B's rear door leaves them where they
    are with "It does not open from this side."; B's front door shuts.
  - `oneDownOneAboard` (Review Focus 4): two readers; A steps down, B stays aboard; A is locked, B is not; B's front door is open;
    B uses the rear door and is back in the House with no lent things; then B's front door shuts.
  - `leavingBeforeTheBayIsAllowed`: in AT_KIOSK, using K's rear door returns the reader to the House; the copy resets after 200
    empty ticks, and the next arrival starts a new run at TO_KIOSK.
  - `theBayDoorsComeDownBehindThem`: the committed reader walks into the waiting room; all four bay doors read stage 1 and the
    doorways are solid.
- [ ] **Step 2: Run to see them fail.**
- [ ] **Step 3: Write the commitment, rear doors, front door and bay doors.**
- [ ] **Step 4: Run the whole namespace to see it pass.**
- [ ] **Step 5: Commit** ("Until Evening: the step down onto the bay").

### Task 8: What the ride looks and sounds like (client)

**Files:**
- Create: `J/client/LowryRideClient.java`, `tools/generate_lowry_audio.py`, generated `A/sounds/lowry/*.ogg`, `A/sounds.json`
  entries, subtitles in lang
- Modify: `J/network/HouseNetwork.java` (client handler stores the payload), `.github/workflows/build.yml:180` (audio `--check`)

**Interfaces:**
- Consumes: `LowryRidePayload`, `LowryRide.speed/distance/whiteout`, `LowryBlock.Kind.SNOW_POLE`.
- Behaviour (all local to the payload's coach origin, cleared on leaving the place or logging out):
  - Fog (`ViewportEvent.RenderFog`/`ComputeFogColor`, pattern `BackseatClient:81-82`): outdoors at Lowry, start 0, end 14,
    colour (0.16,0.18,0.22); while riding, end 20; mixed toward end 1.5 and colour (0.82,0.84,0.88) by `whiteout`. Under a roof
    (`!level.canSeeSky(eye)`) and more than 2 blocks from an open doorway: no added fog.
  - Passing scenery while riding (`RenderLevelStageEvent` after cutout blocks): a `SNOW_POLE` every 16 blocks at x origin+6 and
    snowbanks (vanilla snow layers 4..8) every 7 blocks at x origin−6 and origin+7, z offset by `distance` modulo spacing, drawn from
    z origin−60 to origin+30, so they come out of the fog ahead and pass the windows.
  - Headlights: two additive beams from the windshield's foot forward 18 blocks (pattern `StateRouteRenderer.flat`, :230), always.
  - Snow: client `SNOWFLAKE` particles, about 40 a tick within 10 blocks outdoors, drifting down and, while riding, carried toward +z
    at `speed`, thicker inside the beams.
  - Sounds (looping `TickableSoundInstance`s, pattern `BackseatClient`): `ENGINE` while speed > 0.05 (pitch 0.8 + speed/2),
    `IDLE` when stopped aboard, `WIND` aboard and outdoors, `HUM` inside the waiting room. All subtitled.
- `generate_lowry_audio.py` (pattern `generate_pinehook_audio.py`, helpers from `generate_movie_night_audio`): engine (low
  harmonic rumble, 4 s loop), idle (lower, rougher, 3 s loop), wind (band-passed noise with gusts, 6 s loop), coach door (pneumatic
  hiss and fold, 1.2 s), register (keys and a drawer, 1 s), kiosk bell (one ring), hum (60 Hz fluorescent hum, 4 s loop). Subtitles:
  "Coach engine runs", "Coach engine idles", "Wind drives snow", "Coach door hisses", "Register rings up", "Bell rings", "Lights
  hum".

- [ ] **Step 1: Write the generator, run it, and run `--check`.** Expected: files written; `--check` passes.
- [ ] **Step 2: Write `LowryRideClient`**; `gradle compileJava`. Expected: success.
- [ ] **Step 3: See it.** If this machine can run a client (`gradle runClient` with a virtual display), ride once and take
  screenshots of: the aisle with poles passing, the white-out, the kiosk through the door, the bay on arrival, the waiting room.
  If it cannot, say so in the version doc (checklist 0.4.752: "Has it been seen in a client frame, and if not, does the doc say so?").
- [ ] **Step 4: Commit** ("Until Evening: the ride drawn: snow, fog, poles and the engine").

### Task 9: The version and its doc

**Files:**
- Create: `docs/UNTIL_EVENING_0_4_770.md` (pattern `docs/PINEHOOK_0_4_364.md`: what is built, layout/protocol bumps, names, box,
  clock, the three coaches and why the coach never moves, tests, what part 2 adds, what was and was not seen in a client frame)
- Modify: `gradle.properties` (0.4.770), `README.md` (a 0.4.770 paragraph), `docs/VIGNETTE_RELEASE_CHECKLIST.md` (a 0.4.770
  candidate line: "a ride made of three still coaches: is every reader aboard moved together, in the white-out only, and is
  nobody left in a coach the ride has left?"), `docs/UNTIL_EVENING_PROPOSAL.md` (part 1 marked built)

- [ ] **Step 1: Run** the quick gate (every line of the quick checks list), `the_oldest_house_until_evening`, and the sweeps'
  Until Evening tests (`the_oldest_house_selected` with `-PgameTestMethods=CastConductTests#untilEvening,GroupSweepTests#untilEvening,TogetherConductTests#untilEvening,ArchitectureTests#…`).
  Expected: all pass.
- [ ] **Step 2: Write the doc, README and version.**
- [ ] **Step 3: Commit and push** ("Until Evening, part 1: the night coach to Lowry Transfer (0.4.770)").

# Tether, part 1: the door, the station and the window — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Tether's place, built whole, with beat 1 playable: a reader comes in through a hallway door into a station module in the
suit (visor, silence, their own breathing, low gravity), sees Earth through the viewport, and commits through the airlock. Not dealt yet.

**Architecture:** A new one-shot literary place `TETHER` in the House's outside dimension, privately copied per reader
(`SceneInstances.COPYABLE`, not in the party table). Server: `Tether` (arrival, beats, commitment, gravity, the tether's hold),
`TetherSite` (the station's blocks), `TetherBlock`/`TetherRegistry` (fittings, sound). Pure, testable geometry and rules in common
classes `TetherSky` and `TetherSound`; the client (`TetherClient`) draws the sky, the visor and the breath and filters sound from them.

**Tech Stack:** NeoForge 1.21.1, Java 21, GameTest; Python 3 generators (numpy, Pillow, soundfile) for art and sound.

**Spec:** `docs/superpowers/specs/2026-12-06-tether-design.md` (the owner said to begin development, December 6).

## Global Constraints

- Version: this part is 0.4.779 (`gradle.properties` `mod_version`).
- Commit only with `git -c user.name=Knaitoe -c user.email=91229993+Knaitoe@users.noreply.github.com commit ...`; no
  Co-Authored-By, session or "Generated with" lines. Never mention Claude, Anthropic, AI, agents or models anywhere.
- Commit locally; do not push until CI's `build` job on 9e01f07a8 has finished (the owner: integrate after the build has run).
- Style in docs, comments and game text: American spelling; they/them for anyone unnamed; never say how the reader feels; plain words.
- One gradle run at a time in the checkout; do not edit sources while a gametest run compiles. Prefix commands with
  `cd /home/user/the-oldest-house &&`.
- Nobody speaks in Tether; no other people in part 1.
- Every new texture and sound comes from a generator in `tools/` with a `--check` mode, added to the quick-check list.
- Comfort: the visor does not scale with the comfort settings (what the scene needs the reader to see, as the diving
  helmet's porthole); anything felt rather than needed (a tumble) scales with `Comfort.effects()`.

## Review Focus

1. A reader who logs out in the module or the airlock comes back where they were, in their own copy, still in low gravity and
   still in silence (the gravity modifiers are transient and must be put back each tick). — `Tether#rejoinKeepsTheBeat` in Task 3.
2. A reader who leaves by any route (the hallway door, the House sending them back, dying) loses the low gravity at once and is
   never left floating in the halls. — `Tether#gravityOnlyInside` in Task 3.
3. Two readers dealt Tether at the same time get two copies, and neither is in the other's. — `Tether#twoReadersTwoCopies` in Task 3.
4. Jumping in low gravity, in the module or out of the airlock's open hatch, never carries a reader off into the void below the
   station; the tether draws them back. — `Tether#theTetherHolds` in Task 3.
5. The silence is only in Tether: the filter keys on the place, so no sound is dropped in the halls after leaving.
   — `TetherSound` is pure and the client gates it on `TetherClient.here()`; `Tether#silenceIsKeyedToThePlace` in Task 4 checks
   the gate's server-side twin `Tether.inside(p)` turns false on leaving.

---

## Shapes and values (shared by every task)

Positions are relative to the place's base `b` (the House door's lower half sits at `b+(0,0,1)`, facing south; negative z runs into the
scene), in a new class `TetherSite`:


| Name | Value | What |
|---|---|---|
| `MODULE` | x −2..2, y 0..3, z 0..−8 (inside) | the module's room; walls one block thick around it |
| `VIEWPORT` | x 3, y 1..2, z −2..−3 | a 2×2 window in the east wall |
| `CHECKLIST` | (−2,1,−7) | the laminated checklist on the west wall: `LiteraryRooms.source(TETHER)` |
| `INNER_HATCH` | (0,0,−9) | the airlock's inner hatch, in the module's north wall |
| `CHAMBER` | x −1..1, y 0..2, z −10..−12 | the airlock |
| `OUTER_HATCH` | (0,0,−13) | the airlock's outer hatch |
| `HULL` | x −1..1, y −1, z −14..−134 | hull plates, 120 blocks |
| `RAIL` | x −2, y 0, z −14..−134 | the handrail the line runs on |
| `FAR_HATCH` | (0,0,−135) | the hatch at the hull's end, in a bulkhead; the scene's onward door |
| `SECOND_CLIP` | (−2,0,−134) | the other clip on the rail, beside the far hatch |
| `ENDING` | `FAR_HATCH` | `LiteraryRooms.ending(TETHER)` |

`LabyrinthPlace.TETHER("tether",Kind.ONE_SHOT,262,new BoundingBox(-24,-24,-150,24,16,2),literaryEntry())`.

In `Tether`:

- `DEPTH=8`; `GRAVITY=-0.8` and `JUMP=-0.5` (`AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL` on `Attributes.GRAVITY` and
  `Attributes.JUMP_STRENGTH`, ids `the_oldest_house:tether_gravity`, `tether_jump`); `REACH=3.0` (blocks from the rail line, or
  from the module's floor centre line, before the tether draws a reader back); `OUTER_OPENS=40` ticks after the inner hatch shuts.
- Personal record keys (`LiteraryVignettes.personal(d,id,TETHER)`): `"Beat"` (1 the window, 2 the walk; later parts 3, 4),
  `"Committed"` (true from the airlock), `"Completed"` (part 2).

In `TetherSky` (common package `labyrinth`, no client classes):

- `EARTH` = unit vector `(0.70,-0.20,0.68)` normalized: south-east and a little below.
- `float earthDegrees(float along)`: Earth's angular width; `9.0` at `along=0`, falling smoothly to `0.25` (a star) at `along=1`.
- `float along(BlockPos base, Vec3 at)`: `0` at the hull's near end (z −14) or anywhere in the module, `1` at the far hatch (z −134),
  clamped.
- `GAP` = unit vector `(0,0.15,-1)` normalized: ahead, a little up; the door-shaped gap is `GAP_WIDTH=5` by `GAP_HEIGHT=10` degrees,
  its bottom edge flat, centred on `GAP`. `boolean inGap(float x,float y,float z)` for a unit direction.

In `TetherSound` (common): `boolean kept(ResourceLocation id)`: true for `the_oldest_house:tether.breath`, the three growls
(`the_oldest_house:growl.far`, `growl.below`, `growl.near`) and any `minecraft:ui.*`; false for everything else.

---

### Task 1: The place, not yet dealt

**Files:**
- Modify: `src/main/java/io/github/knaitoe/theoldesthouse/labyrinth/LabyrinthPlace.java` (after `UNTIL_EVENING`)
- Modify: `labyrinth/LiteraryRooms.java` (`isLiterary`, `outside`, `source`, `ending`, `build`), `labyrinth/LiteraryTexts.java`
  (`source`, the hint switch), `labyrinth/LiteraryVignettes.java` (`canDeal`, `onArrive`, the lock list, `clearAll`),
  `labyrinth/SceneInstances.java` (`COPYABLE`), `labyrinth/DoorBleed.java`, `labyrinth/MiniatureNotes.java`,
  `labyrinth/OnwardPlacements.java`, `labyrinth/SceneClock.java`, `labyrinth/StaircaseProse.java`,
  `labyrinth/LabyrinthBuilder.java` (`VERSION` 147→148), `gametest/ArchitectureTests.java` and `gametest/GroupSweepTests.java` (where
  `UNTIL_EVENING` is listed), `build.gradle` (the default namespace list gains `_tether`), lang, `tools/draw_door_bleeds.py`,
  `tools/generate_door_bleed_audio.py`
- Create: `labyrinth/Tether.java`, `labyrinth/TetherSite.java` (constants only in this task), `labyrinth/TetherTexts.java`
- Test: `gametest/TetherTests.java` (`@GameTestHolder(TheOldestHouse.MOD_ID+"_tether")`)

Model every touch on commit 91d6e21e5 ("Until Evening: the place, not yet dealt"), which made the same set of changes for
`UNTIL_EVENING`.

**Interfaces:**
- Produces: `LabyrinthPlace.TETHER`; `Tether.PLACE`, `Tether.DEPTH`; `static boolean Tether.dealable(LabyrinthData d,UUID reader)`
  (false in part 1; from part 2, return depth 8 or more and `GrowlData.heard(reader)>0`); `static void Tether.arrive(ServerPlayer p,BlockPos b,CompoundTag own)`; `static boolean Tether.locked(ServerPlayer p)`;
  `static void Tether.clearAll()`; `TetherTexts.source()` (the checklist as a written page), `TetherTexts.HINT`.

- [ ] **Step 1: Write the failing test** `TetherTests#placeIsWiredAndNotDealt`:

```java
var place=LabyrinthPlace.TETHER;
h.assertTrue(LiteraryRooms.isLiterary(place)&&LiteraryRooms.outside(place)&&place.kind()==LabyrinthPlace.Kind.ONE_SHOT,"a one-shot story outside");
h.assertTrue(SceneInstances.copyable(place)&&SceneInstances.party(place)==0,"each reader their own copy");
h.assertTrue(LiteraryRooms.source(place).equals(TetherSite.CHECKLIST)&&LiteraryRooms.ending(place).equals(TetherSite.ENDING),"its paper and its end");
var d=new LabyrinthData();var id=UUID.randomUUID();for(int i=0;i<12;i++)d.pushReturn(id,new LabyrinthData.Waypoint(HouseDimensions.INTERIOR,new Vec3(i,64,0),0F,true));
h.assertFalse(Tether.dealable(d,id)||LiteraryVignettes.canDeal(d,id,place),"not dealt in part 1, at any depth");
h.assertTrue(DoorBleed.of(place)!=null&&MiniatureNotes.note(place)!=null&&StaircaseProse.name(place)!=null,"its door, its miniature, its name on the stair");
```

(Use the real accessor names for `SceneInstances.copyable`, `DoorBleed.of`, `MiniatureNotes.note` and `StaircaseProse.name`; add a
small public accessor where one is missing.)

- [ ] **Step 2: Run it and watch it fail.** `bash $S/ue_one.sh "TetherTests#placeIsWiredAndNotDealt"` — Expected: compile error, no `TETHER`.
- [ ] **Step 3: Implement.** The enum entry and every table above, mirroring 91d6e21e5. Values: door bleed — no sound, a faint
  white-blue light (`0xDCE8FF`, `Rhythm.STEADY`, `glow(.25F)`), cold air if the spec has such an air, else none; scene clock mode 9
  (midnight); miniature: "A tin can the size of a thimble on black felt, one pinprick window, and a white thread running off the
  edge of the table."; stair name "the station above the Earth"; hint: builder's line, nothing that names space; onward door: the far
  hatch (`FAR_HATCH`, facing north), as the scene's own far door if `OnwardDoors` allows one, else `OnwardRegistry.PANEL` there;
  `LiteraryRooms.build` calls `Tether.build(l,b)` (empty until Task 2) then `LabyrinthBuilder.doors(l,b,p)`.
  The checklist text, eight lines: "EVA. Clip on. Check the line. Check the seal. Open the outer hatch. Hand over hand. Do not
  unclip. Come back the way you went."
- [ ] **Step 4: Run it and see it pass**, then `python3 tools/structure_groups.py --check` and the two generators' `--check`.
- [ ] **Step 5: Commit** "Tether: the place, not yet dealt (0.4.779)".

### Task 2: The station, built whole

**Files:**
- Create: `labyrinth/TetherBlock.java` (one fitting block with a `Kind` property, like `LowryBlock`), `labyrinth/TetherRegistry.java`
  (the block, its item-less registration, the breath sound in Task 4), `tools/draw_tether_art.py`
- Modify: `labyrinth/TetherSite.java` (`build(ServerLevel l,BlockPos b)`), `TheOldestHouse.java` (register `TetherRegistry`),
  the quick-check list (`$S/quick_checks.txt`) gains `python3 tools/draw_tether_art.py --check`
- Test: `gametest/TetherTests.java`

**Interfaces:**
- Produces: `TetherBlock.Kind` { `PLATE, PANEL, RACK, HANDHOLD, VIEWPORT, CHECKLIST, HATCH, HATCH_OPEN, RAIL, BULKHEAD, CLIP, LAMP` };
  `static boolean TetherBlock.is(BlockState s,Kind k)`; `static void TetherSite.build(ServerLevel l,BlockPos b)`;
  `static void TetherSite.hatch(ServerLevel l,BlockPos at,boolean open)`.

- [ ] **Step 1: Write the failing tests** `TetherTests#theStationIsBuiltWhole` and `#theStationStandsInTheVoid`:
  - every cell of `VIEWPORT` is `VIEWPORT`; `INNER_HATCH`, `OUTER_HATCH` and `FAR_HATCH` are `HATCH` (shut); `CHECKLIST` is
    `CHECKLIST`; `HULL` at z −14 and −134 is `PLATE`; `RAIL` at z −14, −74 and −134 is `RAIL`; `SECOND_CLIP` is `CLIP`; the House door
    stands at `b+(0,0,1)`;
  - the module is closed: every block of its shell but the door, the viewport and the inner hatch is solid;
  - below the hull (y −2 down to the box's floor) and beside it beyond x ±3 is air the whole length.
- [ ] **Step 2: Run, watch fail** (no blocks).
- [ ] **Step 3: Implement** the site and the art. The module lit by `LAMP` panels (light 10) so it is never dark; the hull lit
  faintly (a `LAMP` every 12 blocks along the rail, light 7). Textures (16×16, small palettes, fixed seeds, as `draw_lowry_art.py`):
  plate, panel, rack, handhold, viewport (frame, clear centre), checklist, hatch, hatch open, rail, bulkhead, clip, lamp.
- [ ] **Step 4: Run, see pass;** `python3 tools/draw_tether_art.py --check`.
- [ ] **Step 5: Commit** "Tether: the station, built whole (0.4.779)".

### Task 3: Coming in, the suit's weight, and the airlock

**Files:**
- Modify: `labyrinth/Tether.java`, `labyrinth/LiteraryVignettes.java` (already wired in Task 1)
- Test: `gametest/TetherTests.java`

**Interfaces:**
- Consumes: Task 2's `TetherSite.hatch`, `TetherBlock.is`.
- Produces: `static boolean Tether.inside(ServerPlayer p)` (in their Tether copy, by `LiteraryVignettes.current/inside`);
  `static int Tether.beat(ServerPlayer p)`; `static boolean Tether.useHatch(ServerPlayer p,BlockPos pos)` (true when consumed).

Behavior, from the spec: on arrival `Beat` 1 if unset; while `inside`, every tick the two attribute modifiers are present (put
back if missing) and every incoming damage is cancelled; when not inside they are removed. A hand on `INNER_HATCH` while `Beat`
is 1: the reader is set in the chamber centre facing north, the inner hatch shuts, `Committed` and `Beat` 2 are saved, and
`OUTER_OPENS` ticks later the outer hatch opens. From then `locked(p)` is true (the hallway door no longer takes them back). The
tether: a reader farther than `REACH` from the station's line (the module's floor centre line z 0..−12, then the rail z −13..−134)
is drawn back toward its nearest point each tick (velocity toward it, no teleport), before beat 4. A hand on the far hatch does
nothing.

- [ ] **Step 1: Write the failing tests:**
  - `comingInPutsTheReaderInTheModule`: after `f.arrive(p,TETHER)`: `Tether.beat(p)==1`, the reader stands inside `MODULE`, the
    gravity modifier `tether_gravity` is on them with `-0.8`.
  - `gravityOnlyInside`: after `f.leave(p)` and two ticks, neither modifier is on them; back in, two ticks later both are.
  - `nothingHurts`: `p.hurt(p.damageSources().fall(),40)` while inside leaves health unchanged; outside it does not.
  - `theAirlockCommits`: `Tether.useHatch(p,b.offset(INNER_HATCH))` → reader in `CHAMBER`, inner hatch `HATCH`, `Committed`,
    `beat==2`, `Tether.locked(p)`; at `OUTER_OPENS+2` ticks the outer hatch is `HATCH_OPEN`. A second use of the inner hatch does nothing.
  - `goingBackBeforeTheAirlockFinishesNothing`: arrive, `f.leave(p)`: not `Completed`, not `Committed`, `locked` false.
  - `theTetherHolds`: committed reader moved 8 blocks east of the rail at z −40 is within `REACH+0.5` of the rail 60 ticks later
    and never below y −3.
  - `rejoinKeepsTheBeat`: committed reader, record saved and reloaded (`f.reload()`), modifiers removed by hand: after two ticks
    both modifiers are back and `beat==2`.
  - `twoReadersTwoCopies`: two readers arrive; `LiteraryVignettes.base(a,TETHER)` ≠ `base(b,TETHER)`; neither is within the other's
    `IndianLakeRooms.bounds`.
- [ ] **Step 2: Run, watch each fail for the missing behavior.**
- [ ] **Step 3: Implement** in `Tether` (server tick handler, the hatch use through the place's block-use path as
  `UntilEvening.use` is reached, the damage event).
- [ ] **Step 4: Run** `bash $S/ue_one.sh "TetherTests#..."` with every Task 1–3 test — all pass.
- [ ] **Step 5: Commit** "Tether: coming in, the suit's weight, and the airlock (0.4.779)".

### Task 4: Inside the suit: the silence, the breath and the visor

**Files:**
- Create: `labyrinth/TetherSound.java`, `client/TetherClient.java`, `tools/generate_tether_audio.py`
- Modify: `labyrinth/TetherRegistry.java` (`BREATH` = sound `tether.breath`), `sounds.json`, lang (subtitle "Your breathing"),
  `tools/draw_tether_art.py` (the visor overlay `textures/gui/tether_visor.png`, 256×256: dark rounded rim, clear centre), the
  quick-check list gains `python3 tools/generate_tether_audio.py --check`
- Test: `gametest/TetherTests.java`

**Interfaces:**
- Produces: `TetherSound.kept(ResourceLocation id)`; `TetherClient.here()` (camera in `TETHER`'s place in the outside dimension, by
  `LabyrinthPlaces.placeAt(HouseSightlineState.origin(),at)`, as `YardSky.here()` does).

Client behavior: on becoming `here()`, stop every playing sound and the music; while `here()`, a `PlaySoundEvent` handler drops
every sound `TetherSound.kept` refuses; a looping breath (`relative`, `Attenuation.NONE`, `SoundSource.PLAYERS`, as
`WellBreathing.Breath`) plays steady; in first person the visor overlay is drawn below the HUD, full screen, at full strength
whatever the comfort settings (the scene needs it).

- [ ] **Step 1: Write the failing tests:** `theSilenceKeepsOnlyBreathAndGrowl` (`kept` true for the breath, `growl.near` and
  `minecraft:ui.button.click`; false for `minecraft:block.stone.step`, `minecraft:ambient.cave`, `the_oldest_house:lowry.hum`);
  `silenceIsKeyedToThePlace` (`Tether.inside(p)` true after arrive, false after leave); `theBreathIsRegistered`
  (`TetherRegistry.BREATH.get()` resolves and its location is `the_oldest_house:tether.breath`).
- [ ] **Step 2: Run, watch fail.**
- [ ] **Step 3: Implement** `TetherSound`, the registry entry, the generator (a slow, close breath through a helmet: in 1.6 s, out
  2.2 s, a faint valve click at the turn, 9 s loop, numpy-synthesized like `generate_well_audio.py`), and `TetherClient`.
- [ ] **Step 4: Run, see pass;** both generators' `--check`; `gradle compileJava` clean of warnings in the new files.
- [ ] **Step 5: Commit** "Tether: the silence, the breath and the visor (0.4.779)".

### Task 5: The sky: black, the stars, the gap and Earth

**Files:**
- Create: `labyrinth/TetherSky.java`
- Modify: `client/HouseOutsideEffects.java` (`renderSky`: when `TetherClient.here()`, draw Tether's sky and return), `client/TetherClient.java`
  (`drawSky(Matrix4f view,Vec3 camera)`), `tools/draw_tether_art.py` (`textures/environment/tether_earth.png`, 64×64, a lit disc:
  blue sea, white cloud bands, a dark limb)
- Test: `gametest/TetherTests.java`

**Interfaces:**
- Produces: `TetherSky.EARTH`, `TetherSky.GAP`, `TetherSky.earthDegrees(float)`, `TetherSky.along(BlockPos,Vec3)`,
  `TetherSky.inGap(float,float,float)`.

Client behavior: pure black sky (no gradient, no moon, no fog tint; push the fog far enough that the hull's far end is sharp); the
yard's stars (`YardSky.quads()`) drawn white, leaving out every star whose centre `inGap`; Earth a textured quad in direction `EARTH`
at `earthDegrees(along(base,camera))` wide.

- [ ] **Step 1: Write the failing tests:** `earthShrinksAlongTheHull` (`earthDegrees(0)>=8`, strictly falling over 11 samples,
  `earthDegrees(1)<=0.3`; `along` is 0 in the module, 0.5 at z −74, 1 at the far hatch); `theGapIsADoorAhead` (`inGap` at `GAP`;
  not at `EARTH`; not 8° to either side of `GAP`; the line from `SECOND_CLIP` toward `GAP` stays in the gap's direction).
- [ ] **Step 2: Run, watch fail.**
- [ ] **Step 3: Implement** `TetherSky` and the client sky.
- [ ] **Step 4: Run, see pass; look at it once in a real client** if one can be run here (a frame from the module toward the
  viewport, and one from the open outer hatch); if it cannot, ledger that the sky and visor were not seen.
- [ ] **Step 5: Commit** "Tether: the sky, the stars, the gap and Earth (0.4.779)".

### Task 6: Docs, version, and the gate

**Files:**
- Create: `docs/TETHER_0_4_779.md` (what part 1 is, in the manner of `docs/UNTIL_EVENING_0_4_770.md`)
- Modify: `gradle.properties` (`mod_version=0.4.779`), `README.md` (0.4.779 entry), the design doc's "How it would be built"
  (part 1 built in 0.4.779), `docs/DESIGN_DOCUMENT.md` (a 0.4.779 paragraph), `.github/workflows/build.yml` if any pin counts
  places or namespaces

- [ ] **Step 1:** Write the docs and bump the version.
- [ ] **Step 2:** Run the quick checks (`$S/quick_checks.txt`), then the Tether namespace and the architecture scene check:
  `bash $S/ue_one.sh "<every TetherTests method>"`, then `HEAP=4500m bash $S/ue_one.sh "ArchitectureTests#nativeEverySceneHasSupportedDetailAndPreserves"`.
  Expected: all pass.
- [ ] **Step 3: Commit** "Tether, part 1: the door, the station and the window (0.4.779)". Push only after CI's build on
  9e01f07a8 has finished.

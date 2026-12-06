# Further Down, part 2 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** The old woman's door, the television door opening behind the reader, the hall darkening behind them, and the silent door's
ending (its peephole lighting, the slam behind the reader, many hands knocking), as 0.4.783.

**Architecture:** Every beat stays on the room's own age in the reader's visit (`HouseReadHall.tick` → `HouseReadHallDoors.tick`),
as part 1's are. The old woman is a `LiteraryActor` (SILHOUETTE, her own phases) owned by the reader, kept by UUID in the visit as the
porch keeps its people. Her apartment and the television's room are built behind their doors by `HouseReadHall.build`, a barrier in
each doorway. The client adds her skin, two faces on the Pell face sheets, her poses, a small shift for a door in its frame, and the
hallway picture on the television (`HallwayPainting` in the hall's own materials, the reader's skin drawn into it from behind).

**Tech Stack:** NeoForge 1.21.1, Java 21, GameTest (`the_oldest_house_house_read`), Python 3 generators with `--check` in the build.

**Spec:** `docs/superpowers/specs/2026-12-06-further-down-design.md` (sections "The old woman", "How the hallway changes", "The
ending", "What the House remembers", "Sounds and pictures"). Part 1 is in `docs/FURTHER_DOWN_0_4_782.md`.

## Global Constraints

- No voices: every new sound is synthesized in `tools/generate_further_down_audio.py`, none a voice; her line and the crying are
  written.
- Her line is exactly `Danny? You've got your key, love.`, shown with `HouseReadSites.called` (quoted, gray, italic). The crying line is
  exactly `Behind the door, she is crying.`, shown with `DoorSounds.cue`.
- The added closing sentence comes only for a knock made after the reader has been shown she is crying (the second knock after the
  slam or later), through part 1's `KnockedCrying` visit key.
- The hall never writes to `HouseRead.seen` (no `HouseRead.first`, no `act`). Reading the reader's tone is allowed.
- She never wears the reader's House body or skin; her skin is plainly unlike the reader's.
- The old woman's door is never the door that opens behind the reader; the television door is.
- American spelling, plain words, they/them for the reader, never say how the reader feels.
- Never mention the tools that wrote this in code, comments, docs or commits. Commit as the owner's identity only.
- Never set "Ready" or call `LiteraryVignettes.ready`.

## Review Focus

1. A reader who walks away from her door (more than five blocks) before the lean: she leans out at most 2.5 blocks from her door,
   the slam still comes, and nothing is left standing in the hall. (Task 1 test: `herLeanReachesNoFurtherThanTheHall`.)
2. A reader standing in an open doorway when its slam is due: the slam waits until they are out of the door's cell, so nobody is
   shut inside a door. (Task 4 test: `theTelevisionDoorWaitsForTheDoorwayToClear`.)
3. A reader who leaves or logs out while she is in her doorway: on return she is there once (no second figure), and the beats go on
   from where they were. (Task 1 test: `aReaderAwayWhileSheStandsThereFindsHerOnce`.)
4. Knocks on her door during her beats, or on the television door after it slammed, start nothing new. (Task 2 test:
   `knocksWhileSheIsAnsweringStartNothing`; Task 4 test: `afterTheSlamTheStaticGoesOnAndAnswersNothing`.)
5. A reader past the far end whose hall is darkened, walking back up it: lamps and peepholes stay dark, the television door does not
   open again. (Task 5 test: `whatHasGoneDarkStaysDark`.)

---

### Task 1: The old woman opens her door

**Files:**
- Modify: `labyrinth/HouseReadHall.java` (build her apartment; `WOMAN_FAIR=11`, `WOMAN_DARK=12`, `woman(int phase)`, her gestures),
  `labyrinth/HouseReadHallDoors.java` (her beats), `labyrinth/HouseReadPropBlock.java` (parts `NEWSPAPERS`, `CHILD_COAT`,
  `UNDER_SHADOW`; no collision for the last two), `labyrinth/HouseReadRegistry.java` (sounds `DOOR_CHAIN`, `SLAM`),
  `network/HouseNetwork.java` (protocol `"220"`), `tools/generate_further_down_audio.py` (rows `door_chain`, `slam`),
  `tools/house_read_hall_art.py` (the three parts), `gametest/FurtherDownTests.java`.

**Interfaces:**
- Produces: `HouseReadHall.WOMAN_FAIR=11`, `WOMAN_DARK=12`, `static boolean woman(int phase)` (11 or 12); gestures `HOPEFUL=0`,
  `SPEAKING=1`, `SCOWL=2`, `LEAN=3`; `HouseReadHallDoors.womanSkin(int tone): int` (the phase); beats in ticks from `WomanKnockedAt`:
  `W_LIGHT=10, W_CHAIN=25, W_OPEN=35, W_LINE=45, W_SEES=85, W_LEAN=105, W_SLAM=125`; visit keys `WomanKnockedAt`, `WomanBeat`
  (0..7), `Woman` (UUID), `WomanSlammed`. Positions (relative to the hall's base): `HOARD_DOORWAY=(4,0,-31)`, she stands at
  `(4.5,0,-30.5)` facing west; `HOARD_COAT=(4,0,-30)`, `HOARD_SHOES=(4,0,-32)`, `HOARD_LIGHT=(6,2,-31)`.

- [ ] **Step 1: Write the failing tests.**
  - `theOldWomanOpensToAKnockAndShutsItInTheirFace`: knock `WOMAN` from its foot; by room age +10 an `UNDER_LIGHT` at her foot and
    the hoard's `PENDANT` lit; `hall_chain` at +25; at +35 her door open and one `LiteraryActor` with `role SILHOUETTE`,
    `woman(phase)`, owned by the reader, at her doorway; the action bar carries `“Danny? You've got your key, love.”` gray italic at
    +45; gesture `SCOWL` at +85; at +105..+111 her head within 1.2 blocks of the reader's eyes; at +125 `hall_slam`, the door shut, no
    actor, the peephole turned.
  - `herSkinIsPlainlyUnlikeTheReaders`: `womanSkin(0xF1D3C2)==WOMAN_DARK`, `womanSkin(0x5A3A2A)==WOMAN_FAIR`, `womanSkin(-1)==WOMAN_FAIR`.
  - `theHoardIsBehindHerDoor`: after the build, `NEWSPAPERS` fill the apartment but the path `(4..7,0..2,-31)` and the cells by the
    door; `CHILD_COAT` at `HOARD_COAT`, `SHOES` at `HOARD_SHOES`, a glass pane in the far wall; `Blocks.BARRIER` at
    `HOARD_DOORWAY` and above it.
  - `herLeanReachesNoFurtherThanTheHall`: a reader who knocks, then stands at `(-2,0,-24)`: at +111 her feet within 2.5 blocks of her
    door; the slam still comes at +125.
  - `aReaderAwayWhileSheStandsThereFindsHerOnce`: knock; at +50 take the reader out (`HouseReadTests.stand` out, `HouseReadSites.left`)
    for 100 ticks; back in, exactly one owned actor with `woman(phase)` in the hall's bounds, and `hall_slam` at the same room age
    after the knock as without the break.
- [ ] **Step 2: Run them; they fail** (nothing answers her knock). Run: `HEAP=3500m bash $S/ue_one.sh "<the five>"`.
- [ ] **Step 3: Implement.** Her beats on a `WomanBeat` counter (as `DadBeat`): light (`UNDER_LIGHT` put at her foot, the hoard's
  pendant `TURNED` false), chain (`DOOR_CHAIN`), open (`DoorBlock.setOpen` true, spawn her as the porch's `ensure` does, phase from
  `womanSkin(HouseReadKitchen.tone(...))`), line, sees (gesture `SCOWL`), lean (over six ticks to the point 0.7 blocks short of the
  reader's eyes along the line from the doorway, her feet kept within 2.5 blocks of the door; facing the reader), slam (`SLAM` sound,
  door shut, actor discarded, peephole turned, `WomanSlammed`). While `WomanBeat` is between open and slam, her actor is ensured by
  UUID (respawned at her current spot if missing). Build the apartment (x 4..8, y 0..2, z -33..-29, walls x 4..9, y -1..3, z -34..-28;
  newspapers with `LIFTED` by `(x+z)&3`; bags and boxes from `CalderTownBlock.of(BAGS|BOXES,...)` on the floor beside the path; a glass
  pane at `(9,1,-31)` and `(9,2,-31)` with stacks against its lower half; the pendant off). `womanSkin`: the variant whose painted skin
  (`#e9cdb9` fair, `#5b3b2b` dark) is farther in RGB from the tone; unknown tone gives `WOMAN_FAIR`. Sounds and parts' art, with
  `--check` rows.
- [ ] **Step 4: Run every `FurtherDownTests` method; all pass.**
- [ ] **Step 5: Commit** "Further Down: the old woman opens her door".

### Task 2: She is crying

**Files:** Modify `labyrinth/HouseReadHallDoors.java`, `network/HouseDoorShiftPayload.java` (new), `network/HouseNetwork.java`,
`client/HouseDoorSwingClient.java` (`shift`), `gametest/FurtherDownTests.java`.

**Interfaces:**
- Consumes: Task 1's `WomanSlammed`.
- Produces: `HouseDoorShiftPayload(BlockPos door)`; `HouseDoorSwingClient.shift(BlockPos door)` (an existing swing is left alone;
  otherwise the door is drawn opening `SHIFT=.06` of the way and back over `HouseDoorSwing.SWING_MILLIS`, its block never changed);
  visit keys `CryingShown`, `KnockedCrying` (part 1's).
- [ ] **Step 1: Write the failing tests.**
  - `everyKnockAfterTheSlamFindsHerCrying`: after the slam, a knock gives the cue `Behind the door, she is crying.`, an `UNDER_SHADOW`
    at her foot, a `HouseDoorShiftPayload` for her door in the reader's packets, and no `KnockedCrying`; a second knock (after
    `KNOCK_GAP`) gives the cue again and `KnockedCrying`; `HouseReadStory.closing(server,id,Room.FURTHER_DOWN)` then ends with `Back
    down the hall, the old woman was still crying.`; her door stays shut throughout.
  - `knocksWhileSheIsAnsweringStartNothing`: knocks at +5, +20 and +60 do not move any beat (the slam is still at +125) and give no
    crying cue.
- [ ] **Step 2: Run them; they fail.**
- [ ] **Step 3: Implement.** In `HouseReadHallDoors.knocked` for `WOMAN`: before her first knock, start her beats; during them,
  nothing; after `WomanSlammed`, the cue, the shadow (`UNDER_SHADOW` replacing `UNDER_LIGHT`), the shift payload, a door rattle
  (`WOODEN_DOOR_CLOSE` at pitch 1.6, volume .4), and `KnockedCrying` if `CryingShown`, else `CryingShown`. Register the payload
  (play to client) and its client handler.
- [ ] **Step 4: Run every `FurtherDownTests` method; all pass.** Then `compileJava` to cover the client class.
- [ ] **Step 5: Commit** "Further Down: behind the door, she is crying".

### Task 3: Her look, and the hoard drawn

**Files:** Modify `tools/paint_house_read_cast.py` (looks `old_woman_fair`, `old_woman_dark`), `tools/draw_pell_faces.py` (people
`old_woman_fair`, `old_woman_dark`, looks `hopeful`, `scowl`), `client/PellFaces.java`, `client/LiteraryRenderers.java` (skin, poses,
face hook), `labyrinth/LiteraryActor.java` (`ownGestures`), `client/HouseReadMomentsProof.java` (pages `hall_woman`, `hall_hoard`),
`.github/workflows/build.yml` (art count), `gametest/FurtherDownTests.java`.

**Interfaces:**
- Consumes: Task 1's phases and gestures.
- Produces: textures `literary_read_old_woman_fair.png`, `literary_read_old_woman_dark.png`, sheets `pell_faces_old_woman_fair.png`,
  `pell_faces_old_woman_dark.png`; `PellFaces.hall(CastModel m,LiteraryActor a,float age)`; `PellFaces.LOOKS` gains `{"hopeful","scowl"}`
  twice.
- [ ] **Step 1: Write the failing test** `herGesturesAreHerOwn`: an actor with `appearance(SILHOUETTE,WOMAN_FAIR)` has
  `ownGestures()` true; with phase 10 (the porch's neighbor) the porch's own rule still holds.
- [ ] **Step 2: Run it; it fails.**
- [ ] **Step 3: Implement.** Skins: an old woman, hair in a bun (`#e8e4dc` on the fair, `#9a948c` on the dark), a cardigan over a
  housedress, `age=2`, the variety pass's own face (not the reader's). Faces: `hopeful` (brows up, eyes wide, a soft smile, speech
  up), `scowl` (brows down hard, eyes narrow, mouth pressed, speech down). `PellFaces.hall`: who 5 or 6 by phase, `hopeful` for
  gestures `HOPEFUL` and `SPEAKING`, else `scowl`; the mouth speaks while `SPEAKING`; she blinks. Poses: `LEAN` pitches the body
  forward .45 and the head back .3 with both hands on the frame; `SCOWL` arms down, head a little forward. `skin()` checks her before
  every other silhouette branch. Proof pages: both skins hopeful and scowling, one leaning; the hoard's parts. Art PNGs 24 → 26.
- [ ] **Step 4: Run the test, every `FurtherDownTests` method, the face and cast `--check`s, and `compileJava`; all pass.**
- [ ] **Step 5: Commit** "Further Down: the old woman's skin, her two faces, the hoard drawn".

### Task 4: The television door behind

**Files:** Modify `labyrinth/HouseReadHall.java` (the television's room), `labyrinth/HouseReadHallDoors.java` (its beats, `through`),
`labyrinth/HouseReadRegistry.java` (sounds `DOOR_CREAK`, `TV_STATIC`), `client/HallwayPainting.java` (an overload in given materials),
`client/HouseReadHallTelevision.java` (new), `client/HouseReadMirror.java` (draws it), `client/HouseReadMomentsProof.java` (page
`hall_television`), `tools/generate_further_down_audio.py`, `.github/workflows/build.yml`, `gametest/FurtherDownTests.java`.

**Interfaces:**
- Produces: `HouseReadHall.MIDDLE=-22` (the reader's z past which it opens), `TV_AT=(6,0,-19)` (a `CRT` facing west),
  `TV_DOORWAY=(4,0,-19)`; beats from `TvTurnedAt`: `T_PICTURE=20, T_STATIC=60, T_SLAM=80`; visit keys `TvOpenAt`, `TvTurnedAt`,
  `TvBeat`, `TvSlammed`; `HouseReadHallDoors.facing(ServerPlayer p,Vec3 at): boolean` (within 35 degrees of the reader's look, within
  16 blocks); the picture: `CRT` with `TURNED` true; `HallwayPainting.paint(..., BlockState wall,BlockState floor,BlockState ceiling,
  BlockState runner,BlockState lamp)`.
- [ ] **Step 1: Write the failing tests.**
  - `theTelevisionDoorOpensBehindAReaderPastTheMiddle`: at z -15 nothing; at z -23 facing north, `hall_creak`, its door open, the
    `CRT` at `LIFTED 0`, and nothing more while they face away; turned to face it, `LIFTED 3` and `hall_static`; `TURNED` at +20;
    `LIFTED 3`, not turned, at +60; at +80 `hall_tv_slam`, the door shut.
  - `theTelevisionDoorWaitsForTheDoorwayToClear`: standing in its door cell at +80, no slam; stepped out, the slam.
  - `afterTheSlamTheStaticGoesOnAndAnswersNothing`: after the slam `through` gives `TELEVISION`, the `UNDER_BLUE` lit; a knock on it
    plays no `hall_tv_off` and leaves the static on; the door never opens again.
  - `theTelevisionRoomIsBehindItsDoor`: the `CRT` at `TV_AT`, a barrier at `TV_DOORWAY` and above.
- [ ] **Step 2: Run them; they fail.**
- [ ] **Step 3: Implement.** Opening: `TvOpenAt`, door open, `DOOR_CREAK`, the television's carry stopped and its `UNDER_BLUE`
  turned. Turning: `facing(p, the CRT's screen)`, then the beats, `TV_STATIC` from the set. The slam (`SLAM`) waits while the reader's
  block is the door's cell. After it, `through(TELEVISION)` gives `TELEVISION` and knocks on it are ignored; `UNDER_BLUE` lit. The
  picture: `HouseReadHallTelevision.draw` paints this hall (panels, carpet, ceiling tile, no runner, the hall lamp) on the screen,
  full bright, and the local player's skin standing in it, back turned, a third of the screen's height, by `HouseReadMirror.reflect`
  pressed flat.
- [ ] **Step 4: Run every `FurtherDownTests` method and `compileJava`; all pass.**
- [ ] **Step 5: Commit** "Further Down: the television door opens behind the reader".

### Task 5: The hall darkens behind the reader

**Files:** Modify `labyrinth/HouseReadHall.java` (`knocked` marks `<Flat>Struck`), `labyrinth/HouseReadHallDoors.java` (`darken`),
`gametest/FurtherDownTests.java`.

**Interfaces:** visit keys `<Flat>Struck`, `<Flat>LampOut`, `PeepsDark`; `FAR=-33` (the reader's z past which every peephole is black).
- [ ] **Step 1: Write the failing tests.**
  - `theLampOverAKnockedDoorGoesOutBehindTheReader`: knock `MUSIC`; its lamp lit while the reader is at its foot; at z -10 its lamp
    turned; the dog's lamp (not knocked) still lit.
  - `byTheFarEndEveryPeepholeBehindIsBlack`: at z -34 every flat's peephole turned; the silent door's not changed by it.
  - `whatHasGoneDarkStaysDark`: back at z -2 the lamps and peepholes stay turned; the television door stays shut.
- [ ] **Step 2: Run them; they fail.**
- [ ] **Step 3: Implement** `darken(p,b,visit)` from `HouseReadHallDoors.tick`: each struck flat's lamp turned once the reader's z is
  2 past its door; at `FAR`, every flat's peephole turned, once.
- [ ] **Step 4: Run every `FurtherDownTests` method; all pass.**
- [ ] **Step 5: Commit** "Further Down: the hall goes dark behind the reader".

### Task 6: The silent door's ending

**Files:** Modify `labyrinth/HouseReadHall.java` (the answer lights its peephole; the step through slams it; many hands; then leave),
`labyrinth/HouseReadRegistry.java` (`MANY_HANDS`), `tools/generate_further_down_audio.py`, `gametest/FurtherDownTests.java` (part 1's
leaving test follows the new ending).

**Interfaces:** visit key `ThroughAt`; `HANDS=10`, `OUT=70` (ticks after the step through).
- [ ] **Step 1: Write the failing tests.**
  - `theSilentDoorsPeepholeLightsWhenItAnswers`: at its answer the peephole at `EXIT.south().above()` is not turned.
  - `throughTheSilentDoorItSlamsAndManyHandsKnock`: unlatched, the reader steps to z `END-1.5`: the door shut and `hall_silent_slam`;
    `hall_many_hands` at +10 at `EXIT.south()`; still in the hall's copy until +70; then left, the closing on black shown.
- [ ] **Step 2: Run them; they fail.**
- [ ] **Step 3: Implement** in `HouseReadHall.tick`: at `SilentAnswered` the peephole lit (`hall_silent_lit`); on the step through,
  `ThroughAt`, the door shut, `SLAM`; at +`HANDS` `MANY_HANDS` from the hall side; at +`OUT` `leave(p,true)`.
- [ ] **Step 4: Run every `FurtherDownTests` method and the quiet rooms' methods; all pass.**
- [ ] **Step 5: Commit** "Further Down: through the silent door, and the hands on it".

### Task 7: The docs and the build's counts

**Files:** Create `docs/FURTHER_DOWN_0_4_783.md`; modify `README.md` (0.4.783 candidate, 0.4.782 previous, 0.4.781 earlier),
`docs/DESIGN_DOCUMENT.md`, `docs/VIGNETTE_RELEASE_CHECKLIST.md`, `gradle.properties` (`0.4.783`), `.github/workflows/build.yml` if any
count is left, `client/SceneVisualProof.java` only if the views change.
- [ ] **Step 1:** Write the doc (what part 2 adds, its calls, its testing) and the entries.
- [ ] **Step 2:** Run the generators' `--check`s, `structure_groups.py --check`, every `FurtherDownTests` and quiet-room method, the
  architecture case at 6g, and the quick gate; all pass.
- [ ] **Step 3: Commit** "Further Down: the docs for part 2" and push.

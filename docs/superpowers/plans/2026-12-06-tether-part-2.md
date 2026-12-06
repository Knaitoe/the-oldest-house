# Tether, part 2: the walk, the second tether and the reel — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Beats 2 to 4 of Tether, playable to the end, and the House dealing it: the reader goes hand over hand along the hull to the
far hatch, puts a hand on the second line, and lives through the reel (the suit on the line with a dead player's face, the growl, the
tether parting, the drift and the dark), waking in the hallway with the Tether Clip. The clip's saves are part 3.

**Architecture:** The server keeps the story (`Tether`: beats, the walk's end, the second line, the reel's stages, the suit actor, the
parting, the waking) in the reader's own record, with one pure timeline class (`TetherReel`) that the server and the client read alike.
The client (`TetherClient`, `TetherSuitRenderer`) does what only a client can: hand over hand, the arms, the lines, the breath's
course, the growl cue, the drift and its tumble, and the suit's look; it learns the reader's beat and the reel's start from one
payload (`TetherPayload`). The clip is a keepsake item (`TetherClipItem`) with two looks.

**Tech Stack:** NeoForge 1.21.1, Java 21, GameTest; Python 3 generators (numpy, Pillow, soundfile).

**Spec:** `docs/superpowers/specs/2026-12-06-tether-design.md` (beats 2–4, The Tether Clip's look, What is recorded, Calls made in
drafting). Part 1: `docs/TETHER_0_4_779.md`.

## Global Constraints

- Version: this part is 0.4.780 (`gradle.properties` `mod_version`); protocol `HouseNetwork` `registrar("217")`; layout unchanged.
- Commit only with `git -c user.name=Knaitoe -c user.email=91229993+Knaitoe@users.noreply.github.com commit ...`; no
  Co-Authored-By, session or "Generated with" lines. Never mention Claude, Anthropic, AI, agents or models anywhere.
- Style in docs, comments and game text: American spelling; they/them for anyone unnamed; never say how the reader feels; plain words.
- One gradle run at a time; do not edit sources while a gametest run compiles. Prefix commands with `cd /home/user/the-oldest-house &&`.
- Nobody speaks in Tether. No Witness account, line or advancement.
- The growl is the existing `growl.near`, played to the reader alone, not placed in the world, and never through `Growl.growl`
  (which counts a hearing and can change the halls).
- Comfort: the tumble scales with `Comfort.effects()`; the visor and the darkening do not.
- Every new texture and sound comes from `tools/draw_tether_art.py` or `tools/generate_tether_audio.py`, both `--check`ed in CI.
- Never set the record's `"Ready"` (it would light the ending book at the far hatch); never call `LiteraryVignettes.ready`.

## Review Focus

1. A reader who logs out mid-reel and comes back sees the reel from its start: one suit, not finished, not floating, by the second
   clip. — `aReaderBackInTheGameMidReelSeesItFromTheStart`, Task 3.
2. A reader taken out mid-drift (a kill, an operator, the finale) is never left without gravity in the halls, and nothing is
   finished. — `aReaderTakenOutMidDriftIsNotLeftFloating`, Task 3.
3. The drift never carries the reader out of the place's box before the dark is full, so the suit, the silence and the visor hold
   to the end. — `theReelRunsAboutTwentyFiveSeconds` (the drift's end inside the box), Task 3.
4. A committed reader who comes back through the House's door finds their beat: the airlock on beat 2, beside the far hatch on
   beat 3, the reel from its start on beat 4. — `aCommittedReaderComesBackWhereTheirBeatIs`, Task 1; the beat 4 case in Task 3.
5. A second reader is never given the copy of a committed reader who is away in the halls (part 1's review, minor 3).
   — `aCommittedReadersCopyIsKeptForThemWhileAway`, Task 1.

---

## Shapes and values (shared by every task)

In `TetherSite` (relative to the base): `HOLD_AT = (-1, 0, -133)`, where a reader stands with a hand on the second line, beside
`SECOND_CLIP (-2,0,-134)`. `WALK_ENDS_Z = -132`: a committed reader on beat 2 whose feet are at or north of it has reached the far hatch.

Record keys (`LiteraryVignettes.personal(d,id,TETHER)`): `"Beat"` 1 the window, 2 the walk, 3 the second tether, 4 the reel;
`"Committed"`; `"OpenAt"`; `"ReelAt"` (game time the line went slack); `"Suit"` (an encoded `PortraitProfile`); `"Parted"`;
`"Completed"`. In memory only: `Tether.REELS` (reader → the reel's start this session), cleared on logout.

`TetherReel` (common, pure; ticks from the slack):

| Name | Ticks | What |
|---|---|---|
| `SLACK` | 0 | a hand on the line: it goes slack |
| `REEL` | 40 | it reels in, fast; the breath stops |
| `STILL` | 100 | the suit stops at arm's length; the hallway takes its visor |
| `GROWL` | 180 | the growl, inside the helmet |
| `PART` | 240 | the reader's tether parts; the drift begins |
| `DARK` | 300 | the screen begins to darken (`LabyrinthDoors.sendBack(p, DARKEN=140, HOLD=40, FADE_OUT=40, wake)`) |
| `WAKE` | 480 | in the hallway (sendBack's move), with the clip |

`FAR = 40` (the suit's distance out along the line before the reel), `ARM = 1.6` (arm's length from the reader's eyes),
`DRIFT_SPEED = 0.06` blocks a tick along `DRIFT` (the gap's direction, `TetherSky.GAP`, levelled a little).
`static double suitDistance(int t)`: `FAR` to `REEL`, eased in and out to `ARM` at `STILL`, then `ARM`.
`enum Breath { STEADY, QUICK, NONE }` and `static Breath breath(int beat, int t)`: steady on beats 1–2, quick on beat 3 and on beat 4
before `REEL`, none from `REEL`.

`LiteraryActor.TETHER_SUIT = 51` (private, no gravity, no physics). `TetherPayload(int beat, boolean committed, int reelTicks,
String suit)`: play to client; `reelTicks` is −1 when no reel is running.

---

### Task 1: The deal, the walk to the far hatch, and coming back to one's beat

**Files:** Modify `labyrinth/Tether.java`, `labyrinth/TetherSite.java`; Test `gametest/TetherTests.java`.

**Interfaces:** Produces `Tether.dealable(int depth,int heard)`, `Tether.dealable(LabyrinthData,UUID)` (true from depth 8 for a
reader who has heard the growl and is not Completed; the hearing from `Growl.GrowlData.get(ServerLifecycleHooks.getCurrentServer())`,
none without a server), `TetherSite.HOLD_AT`, `TetherSite.WALK_ENDS_Z`, `Tether.place(ServerPlayer,BlockPos,CompoundTag)` (puts a
committed reader where their beat is).

- [ ] **Step 1: Write the failing tests.**
  - `placeIsWiredAndDealtFromDepthEightAfterTheGrowl` (replaces `placeIsWiredAndNotDealt`; same wiring asserts):
    `!dealable(7,1)`, `!dealable(8,0)`, `dealable(8,1)`; with 12 waypoints pushed and no hearing, `!canDeal`; after
    `GrowlData.noteHeard(id)`, `canDeal`; with `"Completed"` set, `!canDeal`.
  - `reachingTheFarHatchEndsTheWalk`: committed, outer hatch open, `f.at(p,P,.5,0,-70)` → after 2 ticks still beat 2;
    `f.at(p,P,.5,0,-132.5)` → beat 3; the far hatch is still a shut door and `OnwardDoors.locked(p, far)`.
  - `aCommittedReaderComesBackWhereTheirBeatIs`: beat 3 reader, `f.leave`, `f.arrive` → within 2 blocks of `HOLD_AT`, beat 3, held.
  - `aCommittedReadersCopyIsKeptForThemWhileAway`: A commits, `f.leave(A)`; B through `SceneInstances.enter` is given another copy.
  - `theLinePullsBackFromJustBeyondReach`: committed reader at `(4.5, 0, -40)` → after one tick `getDeltaMovement().x < 0`; a reader
    set beside the airlock's outside wall at `(-3.5, 0, -11)` is pulled or set back too (the line is off only inside the module and
    the airlock); a reader carried far off at the hull's south end is set down at z ≤ −13.5, never in the airlock's wall.
- [ ] **Step 2: Run them; watch each fail** (no `dealable(int,int)`; beat stays 2; arrives in the module; same copy; no pull).
- [ ] **Step 3: Implement.** The deal; in the tick, beat 2 → 3 at `WALK_ENDS_Z`; `arrive` for a committed reader calls `place`
  (beat 2: the airlock, outer hatch opening `OUTER_OPENS` later, as part 1's fix; beat 3: at `HOLD_AT` facing north; beat 4: Task 3);
  `hold`'s free zone shrinks to the module's and the airlock's insides, and its set-back clamps z ≤ −13.5. Copy keeping follows
  from `dealable` (check `SceneInstances.keptByAnother`; rule if it needs more).
- [ ] **Step 4: Run every TetherTests case; all pass.**
- [ ] **Step 5: Commit** "Tether: the deal, the walk to the far hatch, and coming back to one's beat (0.4.780)".

### Task 2: The Tether Clip, and waking with it

**Files:** Create `labyrinth/TetherClipItem.java`; Modify `labyrinth/TetherRegistry.java` (ITEMS: `tether_clip`),
`labyrinth/Keepsakes.java` (its line), `labyrinth/Tether.java` (`wake`), `tools/draw_tether_art.py` (two item textures, model with
override `the_oldest_house:spent`), lang; `client/TetherClient.java` registers the item property; Test `gametest/TetherTests.java`.

**Interfaces:** Produces `TetherRegistry.CLIP`, `TetherClipItem.spent(ItemStack)`, `TetherClipItem.spend(ItemStack,boolean)`
(part 3 writes it), `Tether.wake(ServerPlayer)`: gives the marked clip into the selected slot if empty, else the inventory, else at
their feet (`LiteraryVignettes.give`); sets `"Completed"` in the record and `LabyrinthData.setCompleted("tether",true)`; clears the
reel; saves. Idempotent: a second call gives nothing.

- [ ] **Step 1: Write the failing tests.**
  - `wakingGivesTheClipInTheReadersHand`: a reader in the halls with an empty hand, `Tether.wake(p)` → main hand holds one
    `CLIP`, `Keepsakes.mine(stack,p,P,"Clip")`, not `spent`; Completed (own and global); `!canDeal` at any depth; a second `wake`
    gives no second clip.
  - `withNoRoomTheClipLiesAtTheReadersFeet`: a full inventory → an `ItemEntity` of the clip within 2 blocks, targeted at them.
  - `theClipIsTheReadersOwnAndShowsWhenSpent`: `mine` false for another reader; `spend(stack,true)` → `spent` true; the item model
    has the `spent` override (resource check via the art's `--check`).
- [ ] **Step 2: Run; watch fail** (no item).
- [ ] **Step 3: Implement.** The clip's inscription (Keepsakes line, in the vignette's words, saying it catches a long fall once a day
  and is spent until the next); its two looks: wound (line coiled, gate shut, bright) and spent (line paid out, gate open, dull).
- [ ] **Step 4: Run; all TetherTests pass; `python3 tools/draw_tether_art.py --check`.**
- [ ] **Step 5: Commit** "Tether: the Tether Clip, and waking with it (0.4.780)".

### Task 3: The second line and the reel

**Files:** Create `labyrinth/TetherReel.java`, `labyrinth/TetherSuit.java`; Modify `labyrinth/Tether.java`, `labyrinth/TetherBlock.java`
(use on `CLIP`), `labyrinth/LiteraryActor.java` (`TETHER_SUIT`); Test `gametest/TetherTests.java`.

**Interfaces:** Consumes `Tether.wake`, `TetherSite.HOLD_AT`. Produces `TetherReel` (above), `TetherSuit.pick(MinecraftServer,
ServerPlayer,RandomSource)`: a `PortraitProfile` of one of the players whose first death the House keeps (`HouseDeathPortraits`,
`FirstDeath` only), at random, else `PortraitProfile.of(reader.getGameProfile())`; `Tether.useLine(ServerPlayer,BlockPos)`;
`Tether.forget(ServerPlayer)` (the logout handler); `Tether.suit(ServerPlayer)` (the reader's suit actor or null).

- [ ] **Step 1: Write the failing tests.**
  - `theReelRunsAboutTwentyFiveSeconds` (pure): stages strictly ordered as tabled; `WAKE+FADE_OUT` between 460 and 540 ticks;
    `suitDistance(0)==FAR`, `suitDistance(STILL)==ARM`, never rising over 0..STILL; `breath` steady/quick/none as tabled; from
    `HOLD_AT` at eye height, `DRIFT*DRIFT_SPEED*(WAKE-PART)` ends inside the place's box with 4 blocks to spare.
  - `aHandOnTheLineStartsTheReel`: on beat 2 a hand on the clip does nothing; on beat 3 it is answered: beat 4, `ReelAt` now,
    `"Suit"` set, the reader at `HOLD_AT`; a second hand does nothing.
  - `theSuitComesInOnTheLineToArmsLength`: at `STILL+4`, `Tether.suit(p)` is role `TETHER_SUIT`, owned by the reader, seen by them
    and not by a second reader, within .3 of eye + line × `ARM`, facing the reader; at tick 10 it is farther than 30 out.
  - `theSuitWearsAPlayerWhoDiedInTheHouseOrTheReadersOwn`: no records → the reader's own profile; two first deaths and one preview →
    always one of the two, each picked under some seed, never the preview.
  - `theLinePartsAndTheReaderWakesInTheHallwayWithTheClip`: at `PART+2` `"Parted"`, no gravity, the line no longer holds; after
    `WAKE+10` the reader is out of Tether, holding the clip, Completed, gravity back, the suit gone.
  - `aReaderBackInTheGameMidReelSeesItFromTheStart`: at tick 120, `Tether.forget(p)` and `f.reload()` → next tick `ReelAt` is now,
    the reader at `HOLD_AT`, one suit actor at `FAR`, not Completed.
  - `aReaderTakenOutMidDriftIsNotLeftFloating`: at `PART+5`, `f.leave(p)` → 2 ticks later gravity is back, not Completed, no wake.
- [ ] **Step 2: Run; watch each fail.**
- [ ] **Step 3: Implement.** The tick runs the reel from `ReelAt` (restarting it when the reader is not in `REELS`); the actor is
  made once through `LiteraryVignettes.actor(p,P,"Suit",TETHER_SUIT,…,true)` and moved each tick; at `PART`, no gravity and the line
  off; at `DARK`, `sendBack` with `wake` on arrival (with no way back, wake where they are and give gravity back); leaving clears
  no-gravity and stops the reel without finishing anything. Beat 4 in `place` restarts the reel.
- [ ] **Step 4: Run; all TetherTests pass.**
- [ ] **Step 5: Commit** "Tether: the second line and the reel (0.4.780)".

### Task 4: What the reader sees, hears and does

**Files:** Create `network/TetherPayload.java`, `client/TetherSuitRenderer.java`, `client/HallwayPainting.java`; Modify
`network/HouseNetwork.java` (217), `client/TetherClient.java`, `client/LiteraryRenderers.java` (the suit's branch),
`labyrinth/Tether.java` (send on change and on the first tick after a login), `labyrinth/TetherRegistry.java` and
`labyrinth/TetherSound.java` (`tether.breath_quick`), `tools/generate_tether_audio.py`, `tools/draw_tether_art.py`
(`textures/entity/tether_suit.png`, `tether_helmet.png`), sounds.json, lang; Test `gametest/TetherTests.java`.

**Interfaces:** Consumes `TetherReel`, `TetherSky.GAP`, the record. Produces the client's state from `TetherPayload`.

- [ ] **Step 1: Write the failing tests.** `theStatePayloadRoundTrips` (codec); `theQuickBreathIsRegisteredAndKept`
  (`TetherRegistry.BREATH_QUICK`, `TetherSound.kept`); the generators' `--check` list the new cue and textures.
- [ ] **Step 2: Run; watch fail.**
- [ ] **Step 3: Implement.**
  - **Hand over hand:** on the hull (committed, feet north of the outer hatch, beat 2 or 3), the movement keys are taken
    (`MovementInputUpdateEvent`, as `ShallowsClient`); held forward or back makes a reach of 1.5 blocks along the hull over 8 ticks,
    the way the reader faces, one hand and then the other; jumping is kept. First-person arms (`RenderHandEvent`, as
    `CanoePushClient`): the reaching hand goes forward to the rail on the left, closes, and draws back as the body comes on.
  - **The lines:** the second line from the clip out along `GAP` into the gap, taut, from beat 1; slack and sagging from `SLACK`;
    from `REEL` running from the clip to the suit. The reader's own line from their waist to the rail beside them; from `PART` its
    end trails free.
  - **The breath:** `TetherReel.breath` picks the loop; the quick loop is a new cue (in 0.9 s, out 1.1 s, shallower, its own
    subtitle "Your breathing quickens"); none from `REEL`.
  - **The growl:** at `GROWL`, `growl.near` relative and unattenuated, the same in both ears.
  - **The drift:** from `PART` the client carries the reader along `DRIFT` at `DRIFT_SPEED` with its movement taken, and rolls the
    camera slowly (a slow roll and a little pitch, times `Comfort.effects()`). The darkening is the House's fade from `sendBack`.
  - **The suit** (`TetherSuitRenderer`): a player model, wide or slim, in the picked skin (from `TetherPayload.suit`, through the
    skin manager as `DeathPortraitClient` does, falling back to the default skin); the suit layer over it with the hands bare; a
    helmet whose visor is clear glass before `STILL` and from then the painted hallway (`HallwayPainting`, the doorway's
    perspective of the hallway's own textures, after `HouseSightlineRenderer`); a name tape on the chest with the player's name.
- [ ] **Step 4: Run all TetherTests; the generators' `--check`; compile clean.**
- [ ] **Step 5: Commit** "Tether: what the reader sees, hears and does (0.4.780)".

### Task 5: Docs, version, and the gate

**Files:** Create `docs/TETHER_0_4_780.md`; Modify README.md, docs/DESIGN_DOCUMENT.md, the spec's build list ("Built in 0.4.780"),
`docs/VIGNETTE_RELEASE_CHECKLIST.md` (a 0.4.780 line), `gradle.properties` (0.4.780), the quick-check list.

- [ ] **Step 1:** Write the docs (what is built, the rulings for the owner, "Seen and not seen") and bump the version.
- [ ] **Step 2:** Quick checks; every TetherTests case; the literary registry case; the scene check at 6g.
- [ ] **Step 3: Commit** "Tether, part 2: the walk, the second tether and the reel (0.4.780)", then push.

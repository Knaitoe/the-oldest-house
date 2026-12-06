# Tether, part 3: the Tether Clip's saves — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** The Tether Clip does what its keepsake text says. Once a House day, a fall that would kill its owner is caught. Outside the
House the line pulls them back to the last solid block they stood on. In the halls the House returns them to the last door they came
through. Each save is a blink of dark under their breathing, and about one save in four outside leaves the line taut for two
seconds, pointing at nothing. Logging out mid-beat is pinned by tests. The docs finish the story.

**Architecture:** One server class, `TetherClip`, does all of it:

- where the clip acts (`acts`);
- the last solid block, kept in memory as the reader moves (`track`, `stood`);
- the day, kept in the reader's own Tether record (`"ClipDay"`);
- the save itself (`save`), from a fall's lethal damage (`LivingDamageEvent.Pre` at `LOW`, ahead of the Strip's `LOWEST`) or from
  passing below the world's floor (the server tick).

The client learns of a save from one payload (`TetherClipPayload`). It then cuts every sound to the breathing for a second, blinks
dark, and draws the taut line. The clip's look follows the day through `TetherClipItem.inventoryTick`.

**Tech Stack:** NeoForge 1.21.1, Java 21, GameTest.

**Spec:** `docs/superpowers/specs/2026-12-06-tether-design.md` (The Tether Clip, What is recorded, Calls made in drafting). Parts 1
and 2: `docs/TETHER_0_4_779.md`, `docs/TETHER_0_4_780.md`.

## Global Constraints

- **Version and wire:** this part is 0.4.781 (`gradle.properties` `mod_version`); protocol `HouseNetwork` `registrar("218")`; the
  layout is unchanged.
- **Commits:** only with `git -c user.name=Knaitoe -c user.email=91229993+Knaitoe@users.noreply.github.com commit ...`. No
  Co-Authored-By, session or "Generated with" lines. Never mention Claude, Anthropic, AI, agents or models anywhere.
- **Style** in docs, comments and game text: American spelling; they/them for anyone unnamed; never say how the reader feels; plain
  words.
- **Builds:** one gradle run at a time. Do not edit sources while a gametest run compiles. Prefix commands with
  `cd /home/user/the-oldest-house &&`.
- **The clip's rules:**
  - lethal falls only (fall damage, flying into a wall), and passing below the world's floor;
  - ordinary drops never spend it;
  - one cooldown inside and outside, on `HouseCalendar.today`;
  - back at most 64 blocks unless there is no ground below;
  - the pull is a cut under the breathing, not a flight;
  - it is the owner's own (`Keepsakes.mine`), and in anyone else's hands it does nothing.
- **Inside the House it does not act:**
  - within a story;
  - where a scene already catches falls (the dark halls' edge, the Sphinx stair) or caps them (the hazard rooms);
  - in the finale.
  - It acts in the halls and on the great staircase.
- **The taut line:** about one save in four, outside the House only, about two seconds, up and away. It does nothing.
- **Never** set the record's `"Ready"` or call `LiteraryVignettes.ready`. Nobody speaks in Tether.

## Review Focus

1. A reader who carries both the clip and the Strip (`Keepsakes.getUp`, `LOWEST`), or a totem, and takes a lethal fall: the clip
   catches it, and the Strip's day and the totem are left for other deaths. — `theClipCatchesBeforeTheStrip`, Task 2.
2. A lethal fall in a hazard room, whose falls are capped and cannot kill, never spends the clip. — `theClipKeepsOutOfRoomsThatCatchFalls`, Task 1.
3. A reader saved into another dimension (they fell into the void after a portal trip) lands standing in that dimension, unhurt.
   — `belowTheFloorTheLineTakesThemBackWherever`, Task 2.
4. A creative or spectator player, or a reader with the clip in a chest, never spends it. — `onlyTheOwnerCarryingItIsCaught`, Task 2.
5. A reader who logs out in beat 2 or 3 comes back where they stood, on their beat, with the line holding them.
   — `loggingOutOnTheHullKeepsTheirPlace`, Task 5.

---

### Task 1: Where the clip acts, and the last solid block

**Files:** Create `labyrinth/TetherClip.java`; Test `gametest/TetherTests.java`.

**Interfaces:** Produces:

- `TetherClip.acts(ServerPlayer): boolean`
- `TetherClip.catchesFalls(@Nullable LabyrinthPlace): boolean`
- `TetherClip.track(ServerPlayer)`
- `TetherClip.stood(ServerPlayer): @Nullable TetherClip.Stood`, where `record Stood(ResourceKey<Level> level, BlockPos pos)`
- `TetherClip.forget(ServerPlayer)`

- [ ] **Step 1: Write the failing tests.**
  - `theLastSolidBlockIsGroundNotWaterLadderOrAir`:
    - a mock player set on stone (`setOnGround(true)`), then `track`, records the stone's position;
    - one in water, one on a ladder (`onClimbable`) and one in mid-air (`setOnGround(false)`) leave the record as it was;
    - `forget` clears it.
  - `theClipActsOutsideAndInTheHalls`: a player in the test level (the overworld) acts; a player in the halls acts; a player inside
    Tether's own copy does not (a story).
  - `theClipKeepsOutOfRoomsThatCatchFalls`:
    - `catchesFalls` is true for `DARK_EDGE`, `SPHINX_STAIR` and every place where `HazardVariety.added` holds;
    - it is false for `null` (the halls).
- [ ] **Step 2: Run them and watch them fail.**
- [ ] **Step 3: Implement `TetherClip`'s two checks and its tracker.**
  - `acts` is true for a living, non-spectator, non-creative player who is either:
    - **outside the House** (`!HouseDimensions.isHouseDimension`); or
    - **in the House's interior and in the halls.** All of these must hold:
      - `LiteraryVignettes.current`, `NovelVignettes.current`, `HotelVignette.current` and `ClassicsVignettes.current` are all null;
      - the place at their feet (`LabyrinthPlaces.placeAt`) is not `isVignette()`;
      - `LiteraryCopies.placeAt` is null;
      - `!catchesFalls(place)`;
      - `!FinaleProgress.committed(phase)`.
  - `track` runs every server tick for every player, from `TetherClip`'s own tick. It records the block under them
    (`p.getOnPos()`) when all of these hold:
    - they are on the ground;
    - they are not in water and not on a climbable block;
    - they are not riding anything;
    - that block's top face is sturdy (`isFaceSturdy(level,pos,Direction.UP)`).
  - The record lives in a memory map, and is forgotten on logout and when the server stops.
- [ ] **Step 4: Run all TetherTests; they pass.**
- [ ] **Step 5: Commit** "Tether: where the clip acts, and the last solid block (0.4.781)".

### Task 2: The save outside, and below the floor

**Files:** Modify `labyrinth/TetherClip.java`; Test `gametest/TetherTests.java`.

**Interfaces:** Consumes Task 1. Produces:

- `TetherClip.spentToday(ServerPlayer): boolean`
- `TetherClip.save(ServerPlayer, boolean void): boolean`
- `TetherClip.REACH=64`

- [ ] **Step 1: Write the failing tests.** Each gives a mock player their own clip (`LiteraryVignettes.mark` with key `"Clip"`),
  makes them hurtable (spawn protection off, as `TetherTests` already does), and stands them on a block so that `track` has run.
  - `aFallThatWouldKillIsCaught`:
    - moved 10 blocks off, then `hurt(fall(), 40)`;
    - they are alive, at full health, standing on the recorded block (bottom center of the block above it), with no fall distance;
    - `spentToday` is true.
  - `aFallThatWouldNotKillIsNotCaught`: `hurt(fall(), 4)` lowers their health, and `spentToday` stays false.
  - `onceAHouseDay`:
    - a second lethal fall the same day is not caught (their health reaches 0);
    - after the House's calendar turns a day (set the world's day time a day on), the next one is caught.
  - `onlyTheOwnerCarryingItIsCaught`: no save in any of these cases:
    - another player's clip;
    - the clip in no inventory;
    - a creative player.
  - `farFromTheLastBlockTheyAreSetDownBelow`: the recorded block more than 64 blocks away; after a lethal fall they stand on the
    topmost solid block of their own column.
  - `belowTheFloorTheLineTakesThemBackWherever`:
    - a player below the level's minimum build height, with a recorded block 200 blocks away in another dimension, is saved by the
      tick, into that dimension, onto that block;
    - with nothing recorded, onto their respawn point.
  - `theClipCatchesBeforeTheStrip`: a player carrying their clip and their Strip takes a lethal fall. The clip's day is spent, the
    Strip's (`"StripDay"`) is not, and their health is full.
- [ ] **Step 2: Run them and watch them fail.**
- [ ] **Step 3: Implement the save.**
  - **The fall:** `@SubscribeEvent(priority=LOW) fall(LivingDamageEvent.Pre)`. For a `ServerPlayer` whose damage is `FALL` or
    `FLY_INTO_WALL` and `getNewDamage() >= getHealth()`, when `acts`, carrying their own clip, and not `spentToday`:
    - set the new damage to 0;
    - `save(p,false)`.
  - **Below the floor:** from the tick, a player below `getMinBuildHeight()` who `acts`, carries their clip and has not spent it is
    saved with `save(p,true)`.
  - **`save` outside the House:**
    - spend the day (`"ClipDay"` = today, in the reader's Tether record);
    - zero their fall distance and movement, and stop gliding;
    - choose where they go:
      1. the last solid block, if it is in this level and within `REACH`;
      2. else the topmost solid block of their column (`MOTION_BLOCKING_NO_LEAVES` heightmap), unless it is a void save or the column
         has none;
      3. else the last solid block wherever it is;
      4. else their respawn point (`getRespawnPosition` in `getRespawnDimension`, else the overworld's shared spawn);
    - set them on top of it, facing as they were.
  - **`save` inside the House** is Task 3's.
- [ ] **Step 4: Run all TetherTests; they pass.**
- [ ] **Step 5: Commit** "Tether: the clip's save outside, and below the floor (0.4.781)".

### Task 3: The save inside the House

**Files:** Modify `labyrinth/TetherClip.java`; Test `gametest/TetherTests.java`.

- [ ] **Step 1: Write the failing tests.**
  - `inTheHallsTheHouseReturnsThemToTheirDoor`: in the halls, with a return waypoint pushed (`LabyrinthData.pushReturn`), a lethal
    fall leaves them alive and unhurt, with `LabyrinthDoors.isBusy` true and `spentToday` true.
  - `oneDayForBoth`: a save outside spends the day inside too; the next lethal fall in the halls the same day is not caught.
  - `withNoWayBackTheyStayWhereTheyFell`: in the halls with no waypoint and no junction door, the fall is still caught. They stay
    where they landed, unhurt, and the day is spent.
- [ ] **Step 2: Run them and watch them fail.**
- [ ] **Step 3: Implement.** In the House, `save` spends the day and zeroes the fall, then calls
  `LabyrinthDoors.sendBack(p,6,4,12,q->{})`. When that is refused they stay where they are, unhurt. Below the floor of a House level
  with no way back, they go to the last solid block.
- [ ] **Step 4: Run all TetherTests; they pass.**
- [ ] **Step 5: Commit** "Tether: the clip's save inside the House (0.4.781)".

### Task 4: The pull, the taut line and the clip's look

**Files:**

- Create `network/TetherClipPayload.java`.
- Modify `network/HouseNetwork.java` (218), `labyrinth/TetherClip.java` (send), `labyrinth/TetherClipItem.java` (`inventoryTick`)
  and `client/TetherClient.java`.
- Test `gametest/TetherTests.java`.

- [ ] **Step 1: Write the failing tests.**
  - `theSavePayloadRoundTrips`: `(true,true)` and `(false,false)` survive the codec.
  - `aboutOneSaveInFourLeavesTheLineTaut`: `TetherClip.taut(RandomSource.create(5))` over 400 draws is true 70 to 130 times.
  - `theClipShowsTodaysSave`: their own clip ticked in their inventory turns spent after a save and wound again the next day. A clip
    in another player's inventory keeps its look.
- [ ] **Step 2: Run them and watch them fail.**
- [ ] **Step 3: Implement.**
  - **The payload:** `TetherClipPayload(boolean taut, boolean blink)` is sent to the reader alone on every save. `taut` is
    `taut(random)` outside the House and false inside. `blink` is true outside; inside, the House's own fade is the dark.
  - **The client, on a save:**
    - every playing sound and the music stop;
    - for 20 ticks every new sound is dropped but the breathing, and the steady breathing plays;
    - with `blink`, a black overlay comes in over 4 ticks, holds for 6 and goes over 10;
    - with `taut`, for 40 ticks a cord runs straight from the reader's waist 12 blocks up and away (their facing, flattened, raised
      to 50 degrees), drawn by `TetherClient`'s cord.
  - **The look:** `TetherClipItem.inventoryTick`, on the server, once a second, sets the owner's stack's spent flag to
    `spentToday`.
- [ ] **Step 4: Run all TetherTests; they pass.**
- [ ] **Step 5: Commit** "Tether: the clip's pull, its taut line, and its look by the day (0.4.781)".

### Task 5: Logging out mid-beat

**Files:** Test `gametest/TetherTests.java` (and `labyrinth/Tether.java` only if a case fails).

- [ ] **Step 1: Write the tests.**
  - `loggingOutOnTheHullKeepsTheirPlace`: a committed reader on beat 2, halfway along the hull, logs out
    (`PlayerLoggedOutEvent` through `NativeTestPlayers.remove`) and comes back. Then:
    - they stand where they were, on beat 2, committed;
    - the suit's weight is on them;
    - the line holds them;
    - the client is told their state again (`Tether.SENT` has no entry for them before their first tick back).
  - `loggingOutAtTheSecondClipKeepsTheirPlace`: the same on beat 3, beside the second clip.
- [ ] **Step 2: Run them.** They may pass at once: parts 1 and 2 built this. If so, ledger a ruling that they pin it.
- [ ] **Step 3: Fix anything a case shows.**
- [ ] **Step 4: Run all TetherTests; they pass.**
- [ ] **Step 5: Commit** "Tether: logging out mid-beat (0.4.781)".

### Task 6: Docs, version, and the gate

**Files:**

- Create `docs/TETHER_0_4_781.md`.
- Modify `README.md`, `docs/DESIGN_DOCUMENT.md`, the spec's build list ("Built in 0.4.781"), `docs/VIGNETTE_RELEASE_CHECKLIST.md`
  (a 0.4.781 line) and `gradle.properties` (0.4.781).

- [ ] **Step 1:** Write the docs: what is built, the rulings for the owner, and "Seen and not seen". Bump the version.
- [ ] **Step 2:** Run the quick checks, every TetherTests case, the literary source case and the scene check at 6g.
- [ ] **Step 3: Commit** "Tether, part 3: the Tether Clip (0.4.781)", then push.

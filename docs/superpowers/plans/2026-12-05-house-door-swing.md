# The House's front and back doors swing: implementation plan

Design: `docs/superpowers/specs/2026-12-05-house-door-swing-design.md` (approach A). Each server step is built test first
in `SeamDoorTests` (namespace `the_oldest_house_seam`, which already has a real front-door fixture in both dimensions).

## 1. The hinge (common, pure)

`house/HouseDoorSwing.java`

- `record Hinge(double x, double z, float degrees)`: the axis in block-local coordinates (0 to 1) and the turn about +Y
  (the PoseStack's `Axis.YP` sense) that carries the shut door onto the open one.
- `static Hinge hinge(Direction facing, DoorHingeSide side)`: the corner on the sides `facing.getOpposite()` and the hinge
  side (`facing.getCounterClockWise()` for LEFT, `getClockWise()` for RIGHT), at the middle of the 3/16 square the shut
  and open door share; +90 for LEFT, -90 for RIGHT.
- `static AABB turn(AABB box, Hinge hinge, double fraction)`: a block-local box turned about the hinge by
  `fraction * degrees` (its corners' bounds; exact at quarter turns).
- `static float ease(double t)`: 0.5 - 0.5 cos(pi t), clamped.
- Constants: `SWING_MILLIS = 500`.

Test `everyHingeTurnsTheShutDoorOntoTheOpenOne`: for each horizontal facing and both hinge sides, the shut door's real
shape (`DoorBlock` state's shape) turned a full quarter lands on the open door's real shape, and the open one turned back
lands on the shut one.

## 2. The crossing's new order (server)

`house/HouseTransitionEvents.java`

- Click on a shut exterior door: latch sound at the door in that level, `beginPendingTransition(...)` as before but with
  no after-hook, `pending.wait = HANDLE_TICKS (6)`, `pending.byHandle = true`, and `HouseDoorHandlePayload(token, lower)`
  to the clicking player.
- `tickPendingTransition`: after the checks that make a crossing moot, a crossing still waiting counts down and returns.
- `settle`: a crossing by the handle leaves the door shut and its `PendingDoorClose` waiting to open (`token`,
  `awaitingOpen`); `tickPendingDoorClose` opens it after `DOOR_OPEN_FALLBACK_TICKS (40)` ticks, or drops it if the player
  walked off; it does not judge "through" until the door is open.
- `public static void frameLifted(ServerPlayer player, int token)`: the client's held frame has lifted; opens that
  crossing's door now if it is still waiting.
- `setExteriorDoor`: when it changes the door, sends `HouseDoorSwingPayload(lower, open)` to every player within
  `SWING_HEARD (64)` blocks of the door in the House interior and the Overworld.

`network/`: `HouseDoorHandlePayload(int token, BlockPos door)` (to client), `HouseDoorSwingPayload(BlockPos door,
boolean open)` (to client), `HouseTransitionLiftedPayload(int token)` (to server). `HouseNetwork`: register the three,
protocol 208 -> 209.

Tests (`SeamDoorTests`):

- `aHandleClickWaitsShutThenOpensWhenTheFrameLifts`: the click queues the crossing, plays the latch, sends the handle
  message; six player ticks later the player is still inside; on the seventh they are outside with both halves still
  shut in both dimensions; a wrong token opens nothing; the right token opens both halves and tells an Overworld watcher
  (swing, open); a block past, it shuts and the watcher is told (swing, shut).
- `withoutTheClientsWordTheFarDoorOpensAfterTwoSeconds`: no message; shut 30 ticks after arrival, open by 45.
- Existing `realExit...`, `aDoorClickedFromFullReach...`, `aDoorStaysOpenForTheNextPlayer...`: the extra 6 ticks, and the
  open after the frame (fallback, or `frameLifted`).

## 3. The client

- `client/HouseDoorHandleClient.java`: `begin(token, door)` turns the real camera over 0.25 s (eased, scaled by
  Distortion Effects, none at 0) to the middle of the shut leaf at handle height (lower y + 0.9), by setting the player's
  rotation in `RenderFrameEvent.Pre` (after the mouse has turned it, so mouse look is held only for the turn).
  `holding(token, openedAt)` (from the held frame's tick) plays `CHEST_LOCKED` once, sound only, if the hold of a handle
  crossing passes 0.6 s.
- `client/HouseTransitionClient.java`: the held frame calls `holding`, and on release sends
  `HouseTransitionLiftedPayload(token)`.
- `client/HouseDoorSwingClient.java`: per door, a swing from the current openness to the new one. `AFTER_SKY` (before the
  frame's section compile): leave the two halves out of the drawn world (`HIDDEN`), rebuild their sections at once
  (`rebuildSectionSync`, uploaded in the same frame's compile), and note each section's compiled mesh; `AFTER_ENTITIES`:
  draw the shut door model turned about `HouseDoorSwing.hinge` by `degrees * openness`, light and shade blended between
  the two ends' vanilla values, only once the rebuilt mesh without the halves is in; after 0.5 s and once the real block
  agrees, put the halves back, rebuild again, and stop drawing the moment that mesh is in. A rebuild that never lands is
  given up after 0.25 s.
- `client/mixin/HouseDoorSwingMixin.java` (SectionCompiler.compile: a hidden position reads as air),
  `client/mixin/LevelRendererAccess.java` (viewArea), `client/mixin/ViewAreaAccess.java` (getRenderSectionAt); listed
  in `the_oldest_house.mixins.json`.

Checked by compiling, and by a client run under a virtual display if one can be had (`tools/run_door_swing_proof.py`,
`-PdoorSwingSocketSmoke`: a dedicated server, one client clicks the front door, frames saved before, during and after the
swing; pixel checks for two doors or none at the swing's ends).

## 4. Release note

`docs/HOUSE_DOOR_SWING.md`, with "Seen and not seen".

## Runs

Compile; `the_oldest_house_seam` after each server step; at the end `the_oldest_house_seam`, `the_oldest_house`,
`the_oldest_house_house_read`, `the_oldest_house_multiplayer`, `the_oldest_house_multiplayer_story`; the quick gate.

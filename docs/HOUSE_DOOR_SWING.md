# The front and back doors swing

The owner's design (`docs/superpowers/specs/2026-12-05-house-door-swing-design.md`, approach A, agreed on December 5) and the
plan it was built from (`docs/superpowers/plans/2026-12-05-house-door-swing.md`).

Going in or out by the House's front or back door changes dimension. Until now the view froze on the shut door while the other
side loaded (up to a second and a half). Then the door jumped open, the reader walked through, and it jumped shut behind them.
Now:

- the click turns the handle, and the reader's view turns to the door;
- the switch is made with the door still shut, so the held frame is a shut door, close up;
- on the far side the same door, still shut, swings open once the held frame has lifted;
- the reader walks through on their own, and it swings shut behind them.

Everyone near the door, on either side, sees the same swing. The mod version is unchanged (0.4.770).

- **Protocol:** 209 (was 208), with three new messages.
- **Layout:** unchanged.
- **Doors affected:** the House's front and back doors only. The door to the room between rooms and every other door are as they
  were.

## The handle (server)

`HouseTransitionEvents.onRightClickBlock`. A click on one of the two doors while it is shut still starts the crossing, but the
reader is not moved on the next tick:

- **The wait:** the crossing waits six ticks (`HANDLE_TICKS`, 0.3 seconds), and the reader moves on the seventh.
- **The latch:** it clicks at the door (the game's lever click, quiet and low) on the clicking reader's side. The House's sound
  bridge (`HouseSoundBridge`) carries it to the other, so anyone near either side hears it, once.
- **The reader's client** is told which door to turn to (`HouseDoorHandlePayload`, with the crossing's token).
- **A second click** while the handle turns does nothing.
- **The switch** is made with the door shut on both sides.

## The door gives (server)

On the far side the door stays shut when the reader arrives:

- **It opens when the reader's client says its held frame has lifted** (`HouseTransitionLiftedPayload`, matched to the crossing
  by its token; any other token, or a second message, does nothing).
- **The fallback:** if that message never comes (a lost message, or a player with no client, such as a test player), the door
  opens three seconds after the switch (`DOOR_OPEN_FALLBACK_TICKS`, 60 ticks). The design said two. The client run showed why
  that is too short: a held frame can last its full second and a half, after a first short one, and a slow client's word comes
  a frame or two after that. In one run the two seconds ran out first, and the reader who had crossed saw the swing open only
  from three quarters of the way.
- **Walking off:** a reader who walks more than six blocks from the door before it opens leaves it shut.
- **After it opens,** the House's door bookkeeping is unchanged: it shuts once the reader is a block past it, and the idle closer
  shuts it after two seconds with nobody near.

## The swing (server and client)

Whenever the server opens or shuts one of these doors (after a crossing, behind the reader, or idle with nobody near), it tells
every player within 64 blocks of the door, in both dimensions (`HouseDoorSwingPayload`). The message goes out ahead of the block
change.

Each client then draws the door itself turning about its hinge, eased over half a second (`HouseDoorSwingClient`):

- **The real door stays.** The level keeps the block as the server set it, so walking into the doorway still meets the real door.
  Only the drawing changes.
- **The halves are left out of the drawn world** while the door swings. Where the game builds a section's blocks into its mesh,
  the two halves are read as air (`HouseDoorSwingMixin`).
- **No frame shows two doors or none.** The section holding the door is rebuilt at once, just before the frame's own section
  pass, which puts the new mesh in place in that same frame. The drawn door appears only from the frame the mesh without it is in.
  At the end the halves go back, the section is rebuilt again, and the drawn door stops the frame that mesh is in.
- **A swing waits for the door.** A client that hears of a swing before the door's chunk has reached it (the reader who has just
  crossed) waits up to two seconds for it. The swing's half second starts once the door is there to draw.
- **The swing ends on the real block.** It waits until the block has changed to match (at most another 1.5 seconds), draws one
  frame exactly at the end, and only then puts the halves back. A rebuild that never lands is given up after a quarter second,
  and the game's own rebuild takes over.
- **A swing reversed part way** turns back from where it had got to.
- **Leaving the level** drops every swing and puts every half back.

**The hinge** (`HouseDoorSwing.hinge`) is the corner the shut and open door share: the middle of the three-sixteenths square on
the door's back edge and its hinge side. The shut door turned a quarter about it lands exactly on the open door, for every facing
and hinge side, and back again; a case checks all eight against the game's own shapes. Left-hinged doors turn one way,
right-hinged doors the other.

**What is drawn** is the game's own door model, both halves, turned about the hinge: up to half way the shut model turned open,
past half way the open model turned back. So at either end it is the real door exactly. The two models agree on the big faces.
On the thin edges the game mirrors the open model's texture, and that change comes at half way, mid-swing. Light and shade are
the game's own at each end (light from the next block when a face lies flush on the block's side, as the game does for a door),
blended between the two as the door turns.

## The turn and the rattle (client)

`HouseDoorHandleClient`:

- **The turn:** the clicking reader's view turns over a quarter second, eased, to face the middle of the shut door at about
  handle height (0.9 blocks above the lower half). It is the real camera, so the HUD stays where it is.
- **Distortion Effects** scales the turn. At 0 there is none.
- **Mouse look** is held only during that quarter second. The movement keys work throughout.
- **The rattle:** if the reader is still held 0.6 seconds after the crossing's first held frame was taken, the handle rattles
  once (the game's locked chest sound, for that reader alone). It is a sound only: the frame does not change.
- **The lifted message:** one crossing can show two held frames, one as the level is switched and one as the reader arrives
  (the first lifts after a fifth of a second or so, the second when the far side is drawn). The client tells the server the
  frame has lifted only once neither is showing, for every crossing with a token. Telling it at the first had the door swing
  open behind the second, unseen.

## New and changed

- **New:**
  - `house/HouseDoorSwing`: the hinge, the turn and the easing, shared by the case and the client;
  - `network/HouseDoorHandlePayload`, `HouseDoorSwingPayload` and `HouseTransitionLiftedPayload`;
  - `client/HouseDoorHandleClient` and `client/HouseDoorSwingClient`;
  - `client/mixin/HouseDoorSwingMixin`, `LevelRendererAccess` and `ViewAreaAccess`.
- **Changed:** `HouseTransitionEvents` (the wait, the latch, the door that waits shut, the swing message), `HouseTransitionClient`
  (tells `HouseDoorHandleClient` when a held frame goes and while one is up), `HouseNetwork` (protocol 209).
- **The client proof:** `gametest/DoorSwingSocketProof`, `client/DoorSwingSocketClient` and `tools/run_door_swing_proof.py`
  (`-PdoorSwingSocketSmoke`), below.

## Tests

`the_oldest_house_seam`, 7 cases, all passed:

- **New `aHandleClickWaitsShutThenOpensWhenTheFrameLifts`:**
  - the handle queues the crossing, and the reader is told which door to turn to;
  - the latch is heard once each by the reader, by a watcher in the hall and by a listener in the yard;
  - a second click changes nothing;
  - no move for six ticks, and the seventh crosses with the door shut;
  - the wrong token does nothing; the right one opens the door, and both the reader and the watcher are told it swings open;
  - a second message swings nothing;
  - a block past it, the door shuts, and both are told it swings shut.
- **New `withoutTheClientsWordTheFarDoorOpensAfterThreeSeconds`:** still shut two and a half seconds after the switch, open at
  three and a quarter.
- **New `everyHingeTurnsTheShutDoorOntoTheOpenOne`:** every facing and hinge side, against the game's own door shapes.
- **Given the extra six ticks:** the exit with a waiting reader (who now finds the door shut on arrival and open once the
  fallback has passed), the click from full reach, and the door held open for the next reader (who now sends the lifted message).
- **Unchanged:** mirrored door halves survive an incomplete copy.

With the other namespaces the change reaches (`the_oldest_house`, `the_oldest_house_house_read`,
`the_oldest_house_multiplayer` and `the_oldest_house_multiplayer_story`), in one run: 526 required tests, all passed.

## The client proof

`tools/run_door_swing_proof.py` runs a server and two real game clients on this machine. They run under a virtual display with
software drawing (`xvfb-run`, Mesa's llvmpipe), with `-PdoorSwingSocketSmoke`. The server (`gametest/DoorSwingSocketProof`)
marks a House as standing far from spawn. It builds the same stretch of it in the Overworld and the interior: a floor with lights
let into it, a stone brick wall with a doorway, and a spruce door in it, shut. Reader A stands in the yard, a little to one side,
looking past the door. Reader B stands in the hall, looking at it.

- **Phase 1:** each client draws the shut door.
- **Phase 2:**
  - A's client clicks the door;
  - it notes the view in the last frame before the held frame;
  - both clients read back every frame of the swing open from the screen.
- **Phase 3:** a second and a half later, once both clients are watching, the server puts A a little way into the hall, past the
  door, looking back at it. The door swings shut behind A, and both clients read back every frame again.

In each swing a client compares two pairs of frames inside the door's box on the screen. One pair is the last frame of the real
door and the first drawn by the swing. The other is the last drawn by the swing and the first of the real door again. Each pair
should be the same picture. A pixel counts as changed when one of its channels moves by more than 24 of 255. The client also
keeps the frame drawn nearest half open, which should differ.

The run reported here passed, on the code as committed:

- **The turn:** A's view turned 44.8 degrees, from looking past the door to 0.36 degrees off the middle of the leaf at handle
  height. Seven frames were drawn in the turn, and the last before the held frame came 268 ms into it, so the turn was done.
- **The held frames:** the first lasted 158 ms and the second 1,503 ms (its limit is 1,500).
- **The door opened** 51 ticks after the crossing, on A's client's word (the fallback is 60). The server here ran behind and
  caught up, so its ticks came faster than 20 a second: by the logs' clocks the door opened about two seconds after the crossing.
- **The swing open:**
  - A: 0.0000 of the door box changed at the start (at 0.000 open) and 0.0001 at the end (at 1.000). The frame at 0.642 open
    differs from the first by 0.3080. Eight frames were drawn by the swing, 509 ms from first to last, and the real open door
    took over 50 ms later.
  - B: 0.0000 at the start and 0.0007 at the end. Four frames, 578 ms; at 0.400 open, 0.3748.
- **The swing shut:**
  - B: 0.1007 at the start and 0.0000 at the end. Seven frames; at 0.631 open, 0.3747. The start figure is A, moving through
    the door's box in that frame; the door is the same in both.
  - A: 0.0000 at the end. Nine frames; at 0.596 open, 0.0845. A's start figure (0.5508) spans A's own move: the door shuts the
    tick after A is a block past it, and no frame was drawn between. An earlier run, on the same swing code, caught a frame
    between and measured 0.0000.
- **Sounds:** the latch reached each client once, and the rattle reached A alone. These are the client's own sound events; no
  sound was heard, since the virtual display has no audio device.

Frames on this machine come every 40 to 250 ms, so a half-second swing is four to nine frames.

**What the client runs found.** Seven runs, the last reported above. The first six found five faults, each fixed before the
next:

- A big face was drawn black at the open end: its light was read from inside the wall.
- The reader who had just crossed never saw the swing open. The swing came before the door's chunk, and the lifted message
  went at the first of two held frames, so the swing ran behind the second.
- Each end had a seam. The swing ended a frame early, and the thin edges' texture differed from the game's open model.
- The latch clicked twice for everyone near, once from its own side and once more across the sound bridge.
- On a slow client the two-second fallback ran out first (now three seconds).

## Seen and not seen

Seen, in real client frames on this machine. The frames were looked at, not only measured:

- **The held frame:** a shut door, close up, near the middle of the screen.
- **The far side:** the shut door, then the drawn door turning open, then the real open door, with no frame showing two doors
  or none. A saw it from just through the door, B from the hall.
- **The swing shut behind A:** B saw it whole. A saw it at the edge of the view: A stands close to the wall, so only the door's
  edge and part of its face are in A's frames.
- **No seam at either end of any swing** where the frames span no one's move: at most 0.0007 of the door box changed.

Not seen:

- **The back door.** It runs the same code; no client has drawn it.
- **The idle closer's swing,** with nobody near. It sends the same message, but no test or client run covers it.
- **Distortion Effects below full.** The turn was drawn at full scale only; at 0 there should be no turn.
- **Mouse look held during the turn.** The client run moves no mouse.
- **A real graphics card at full frame rate.** Every frame here came from software drawing, with the server and both clients
  sharing four cores. The switch does not wait for the turn: in two earlier runs the held frame came with the turn two thirds
  and five sixths done, 15 and 7 degrees off the door.
- **The fallback in a client run.** It is tested on the server only.

## Choices made in building it

- **The latch** is the game's lever click at a third of full volume and a low pitch. **The rattle** is the locked chest sound.
  No new sounds.
- **Near** is 64 blocks from the door, in either dimension.
- **Handle height** is 0.9 blocks above the lower half.
- **A reader who walks more than six blocks off** before the door opens leaves it shut, rather than opening it for nobody.
- **Light and shade** are blended between the two ends, not worked out afresh for each turned face part way.
- **The model changes from shut to open at half way,** where the thin edges' texture flips.
- **A swing waits up to two seconds** for its door's chunk.
- **The lifted message waits** until no held frame is showing.
- **The fallback is three seconds,** not the design's two.
- **The latch plays on one side only,** and the sound bridge carries it.
- **The client proof runs the server and both clients at once,** as the other socket proofs do.

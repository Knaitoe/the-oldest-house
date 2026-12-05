# The House's front and back doors: a swing that covers the switch

December 5. A short design: what was agreed in conversation, written down.

## Why

Going in or out by the House's front or back door changes dimension (Overworld and the House's interior). Today the view
freezes on the shut door while the other side loads (up to 1.5 seconds), then the door jumps open, the player walks through,
and it jumps shut behind them. The freeze shows, and a door that jumps instead of swinging calls attention to the moment.
The owner asked for a door opening and shutting that hides the load.

## Goals

- The load happens while the player is looking at a shut door, close up, so the held frame is a door that has not opened yet.
- After the switch the door swings open in the world, the player walks through on their own, and it swings shut behind them.
- If loading runs long, it reads as a stuck door: a door that has not given yet.
- Other players at either door see the same smooth swing.

## Non-goals

- The door to the room between rooms (it never opens on the manor's side), and every other door in the House: unchanged.
- No change to when or why a crossing happens, or to the House's read.

## Anti-goals (a failure even if it works)

- Anything that reads as a loading screen: full-screen door art, a darkened or moved held frame. Both were tried and turned
  down (docs/DESIGN.md).
- Taking the player's control for more than a moment. They use this door dozens of times.
- A frame with two doors, no door, or the far side showing through before the switch.

## Approaches

- **A. The player keeps control (chosen).** The click turns the handle, the view holds on the shut door while the other side
  loads, then the door swings open and the player walks in themselves; it swings shut behind them. Gets in the way least on a
  door used this often.
- **B. A short walk-through the player doesn't steer (about 1.5 seconds).** The camera steps up, the hand pushes the door,
  it swings, and the camera carries them a step inside. Hides the load best but takes over every time.

The owner picked A, with a quarter-second turn to face the door squarely added, so the held moment is always a close look at
the door.

## The design

1. **The handle.** A click on a shut exterior door no longer starts the crossing on the next tick: it waits 6 ticks (0.3 s).
   In that time the latch clicks at the door (heard by anyone near), and the clicking player's view turns over 0.25 s to face
   the door squarely, aimed at the middle of the door at about handle height. The turn is the real camera, so the HUD stays
   where it is. It is scaled by Distortion Effects; at 0 there is no turn. Mouse look is held only for that quarter second;
   movement keys work throughout. The arm's own swing on the click shows the hand at the handle.
2. **The hold.** The switch happens with the door still shut, so the held frame (unchanged code) is the shut door, close up.
   If the hold runs past about 0.6 s the handle rattles once (sound only), so a slow load reads as a door that sticks.
3. **The door gives.** On the far side the door stays shut on arrival. It opens when the client says its held frame has
   lifted (a small message from client to server, matched to the crossing), or after 2 seconds if that message never comes.
   The player first sees the same shut door from where they stood, then it swings open.
4. **The swing.** Whenever the server opens or shuts one of these two doors (the open after a crossing, the shut behind,
   the idle shut when nobody is at it), it tells every player near that door, in both dimensions. Their client keeps the
   real block as the server set it (so walking into the doorway still meets the real door) but leaves the two halves out of
   the drawn world while it draws the door itself turning about its hinge, eased over half a second, from where it was to
   where it now is. The hinge is the corner the shut and open door share, so the swing ends exactly on the real block. The
   door's sound is the ordinary one, as now.

## Constraints

- NeoForge 1.21.1. The held-frame screen and its 1.5 s limit stay as they are; this only changes what the frame shows and
  what happens either side of it.
- The client already never predicts these doors opening on a click (they are in the sealed-door list), so nothing to change there.
- The House's door bookkeeping (shut once a block past, idle shut after two seconds with nobody near) stays; only the timing of
  the first open and the look of every open and shut change.

## Tests

- A case for the crossing's new order: no move for the 6 ticks after the click; the door on the far side still shut on
  arrival; open after the client's message (or the 2-second fallback); shut once the player is a block past it, as before.
- A case for the swing's hinge: for every facing and hinge side, the shut door turned about the chosen corner lands on the
  open door's shape, and back.
- Existing cases that walk a player in by the front door are given the extra 6 ticks.
- The turn, the hold and the swing are on the client, where the game tests cannot see them; they are checked in a client run
  where this machine can show one, and said plainly where it cannot.

## Left to the builder

How the two halves are left out of the drawn world while the door swings (a small client-side hook where the game builds a
section's blocks, with the section rebuilt at the start and end of the swing so no frame shows two doors or none); the exact
latch and rattle sounds (vanilla ones, no new assets); how near counts as near for who is told about a swing.

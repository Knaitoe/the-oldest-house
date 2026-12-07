# Until Evening, the camp, part 2 (0.4.789)

The second of the ten parts of the camp (`docs/superpowers/specs/2026-12-07-until-evening-the-camp-design.md`, under "How it would be
built"):

> *"Poses and the scene player. Carry (two bearers and a body), drag, pin, strike with a slat, kneel and cut, cook, eat, shiver, lie
> dead. A body that stays, and a cut body. Blood on the tiles. The north washroom as the back room."*

The owner, December 7: *"show the npcs dying, starving, and being carried - either outside or to a back room by other npcs."* This
part draws the camp's bodies and moves them. Part 3 decides when the camp carries its dead and where; until then a body stays in its
seat, as in 0.4.788. The plan is `docs/superpowers/plans/2026-12-07-until-evening-the-camp-part-2.md`.

Protocol 225: the fittings gain blood, so a client and a server must both be 0.4.789.

## What a reader sees now

- **How they sit.** In the waiting room by day, one of the six who is weak lies across their seats, knees drawn up, in their own chair.
  One who is failing or dying sits hunched with their arms wrapped round them and shakes, and their breath shows in the cold, a small
  cloud every two seconds. In the evening and the night the rest doze as before, but the failing keep shivering, and are awake to a
  reader who speaks to them.
- **Eating.** At the midday meal, each of the six with something in their lap eats it with it in hand, a candy bar or crackers, for
  five seconds, then sits as before with empty hands. One who gave their share away, or had none set out, does not. A weak one stays
  lying across and is not seen to eat.
- **The dead.** One dead in their seat is still slumped there. What is new is drawn for part 3 and after.

## What part 2 adds for later parts

### The poses

Fifteen new gestures of `LowryPeople`, each its own and drawn on the cast's own model:

| Gesture | What it is |
| --- | --- |
| `EAT` | Seated, a hand at the mouth with what they were given |
| `SHIVER` | Seated, arms wrapped round themselves, shaking |
| `ACROSS` | Lying on the side across two seats, knees drawn up |
| `FLOOR` | Dead on the floor, on the back |
| `BEAR_FEET` | At a body's feet, ahead and walking on, a little bent, the hands back at the hips round the ankles |
| `BEAR_HEAD` | At a body's head, behind it, stooped, both arms under its shoulders |
| `BORNE` | Carried between two, on the back, the head fallen back and the arms hanging |
| `DRAG` | Dragging a body by the wrists, walking backward, stooped low |
| `DRAGGED` | Dragged on the back, the arms up over the head |
| `PIN` | Holding someone down, kneeling on them, both arms straight down |
| `PINNED` | Held down on the back, the arms out, a slow struggle in them and the legs |
| `SLAT` | Striking with a slat in both hands, up over the head and down, a blow every eighteen ticks |
| `KNEEL` | Kneeling at a body to cut it, the right hand working, the left holding, the head bent |
| `COOK` | Standing at the fire, both arms out at the waist |
| `CUT` | A cut body on the back, a coat laid over it to the chin |

The floor poses lie on the back, face up. The food eaten and the slat are drawn in the hand. A client proof,
`-PlowryPoseSmoke` (`client/LowryPoseProof`), draws every pose with the body it goes with, at the distances the server keeps them,
from the front, the side and above, and saves them to `build/font-smoke`.

### Where a body lies

`LowryScenes` keeps where each of the six's bodies lies: in their seat (slumped, `DEAD`), in the back room, or out in the cut. The back
room is the north washroom. It has eight places: four at the far end, then four nearer the door, all heads to the east wall. The cut
through the drift outside the front leaf has eight: seven up the cut from three steps out, two apart, and the eighth round the bend.
Each body takes the lowest free place. A body may also be cut, and is then drawn `CUT` wherever it lies on a floor; in its seat it
stays slumped. Saved with the stay as `Lies` and `Cut`.

### The scene player

Two of the six carry a body between them, or one drags it along the floor. The scenes wait in a queue on the run, and one starts once
none of its people is in an earlier one. If any reader in the copy can see one of its people or its way, it is played out:

1. the bearers walk to the body;
2. they lift it, eased up from where it lay;
3. they carry it, the feet bearer ahead and the head bearer behind, the body held up between them; a drag goes backward with the
   body on the floor;
4. a door is opened as they reach it (the back room's door, or the front leaves), and they wait at it a moment;
5. they set it down in its place;
6. they walk back to a step in front of their seats, and sit.

A door opened for a scene is shut behind it once nobody stands in its doorway and no bearer is still beyond it. Unseen, the scene's
outcome simply happens: the body is in its place, the bearers in their seats. The night finishes every scene at once, and so does a
copy brought back from memory. A leg of the way that runs too long (a bearer boxed in) is set at its end, and its doors opened.

A scene is refused if a bearer is dead or dying, if the same person is named twice, or if the body has already been laid in the back
room or the cut (a body is moved once, from its seat). A bearer who dies while carrying ends the scene at once: the body is laid where
it was going and the bearers are set in their places. While a scene is under way the doors it opened are its own: nothing else shuts
them until the body is set down. Anyone left holding a scene's pose after a scene finished unloaded is set right at once, seen or not.
Queued scenes and the doors still owed shut are saved with the stay (`Scenes`, `Shut`).

### Blood on the tiles

A new fitting, blood on the floor, a sixteenth high and walked through: dark and wet when it is set, dried brown-black by the next
dawn. It is set only on an empty cell with a floor under it, and is taken up when the copy is put back for the next party. Saved with
the stay as `Blood`. Part 5 sets it where a body is cut.

## A stay saved before 0.4.789

A stay saved before this version has none of these keys. Its bodies come back in their seats, none cut, with no scenes, no doors owed
and no blood. Nobody is eating.

## The values

| What | Where | Value |
| --- | --- | --- |
| Eating, after the midday meal | `LowryPeople.EAT_FOR` | 100 ticks |
| A shivering breath | `LiteraryActor` | every 40 ticks |
| The bearers apart | `LowryPeople.SPAN` | 2.2 |
| A body held up | `LowryPeople.BORNE_Y` | .62 |
| A dragger from the body | `LowryPeople.DRAG_GAP` | 1.45 |
| Places in the back room, in the cut | `LowryScenes.SLOTS` | 8, 8 |
| The lift | `LowryScenes.LIFT_FOR` | 20 ticks |
| At a door | `LowryScenes.DOOR_FOR` | 10 ticks |
| A carry's pace, a drag's | `LowryScenes.CARRY_PACE`, `DRAG_PACE` | .09, .06 a tick |
| A leg's longest | `LowryScenes.LEG_LONGEST` | 400 ticks |
| Blood | `LowryBlock.Kind.BLOOD` | fresh (0), dried (1) |

## Calls for part 3 and after

- `LowryScenes.carry(base, body, head, feet, to)` and `drag(base, body, by, to)`, with `to` either `WASHROOM` or `OUT`; each returns
  whether the scene was queued.
- `LowryScenes.lay(base, who, where)` and `cut(base, who)` place or cut a body at once; `lies(base, who)` and `wasCut(base, who)` read
  them.
- `LowryScenes.blood(level, base, at)`, with `at` relative to the base.
- `LowryScenes.scenes(base)`, `beat(base)` and `started(base)` for tests.

## Rulings

Calls made while building, each with what it costs if wrong:

- The floor poses lie on the back, face up, not face down as the plan had it: a cut body's face must show, and the dead are laid on
  their backs. If wrong, five poses turn over.
- The bearers walk 2.2 apart and hold the body at .62, and the dragger keeps 1.45 from it, measured on the pose sheet so the hands
  meet a full-grown body. If wrong, numbers to tune.
- The body is carried feet first: the feet bearer walks ahead and leads, the head bearer stoops behind. If wrong, two poses swap and
  the lead changes.
- The pose sheet (`-PlowryPoseSmoke`) was added to check every pose by eye; the plan did not ask for it.
- Anyone of Lowry in a floor or carrying pose over a chair row is drawn unseated, so a body carried over a row is not drawn sitting;
  standing is not dropped into a seat either.
- The hand layer draws what Lowry's people hold, and the coat's skirt is hidden when stooped or kneeling.
- A slat burns as "slat"; the account does not name it yet.
- Eating shows over shivering, in the same seat, but not over lying across, which would move them in view. If wrong, a weak one is not
  seen eating their share.
- Lying across keeps to the cell's middle, facing as the row faces; the pose lays the body along the row.
- The dead read as well for how they sit (their bodies are placed apart), and the dying as dying.
- After eating, Walt goes back to his own gesture, not to plain sitting.
- The meal's time is saved as the ticks since it, as the dying are, since the copy's clock stands while it is empty.
- The failing shiver through the night instead of dozing, so they answer a reader.
- The back room's places and the cut's are laid out as above; a body takes the lowest free place, so one moved away leaves a gap the
  next fills.
- A cut body is drawn cut on any floor, out in the cut too; in its seat it stays slumped.
- The lift is two steps out from the seat, so the bearer at the head stands clear of the chairs, and the body is eased up to it. If
  wrong, a body is seen to glide a step.
- Each stretch between doors is a leg with its own limit; the pace is .09 a tick carrying and .06 dragging, as .07 overran the long
  carry out. If wrong, a carry is a touch brisk.
- A leg set at its end opens every door left on the way, so no body is left behind a shut door.
- A door waits to be shut until its doorway is clear and no bearer is beyond it, and the debt is kept after the scene and across a
  save. If wrong, a door stays open while someone stands in it.
- A scene with a dying bearer, the same person twice, or a body already laid is refused, and a queued scene whose people can no longer
  do it is dropped; one under way is ended with its outcome. If wrong, a scene never plays.
- Blood is set only on an empty cell with a floor under it, and fresh blood on dried makes it fresh again. If wrong, no blood where a
  body lies across a fitting.
- Each pool is turned by its cell, so two side by side differ.
- Blood is taken up when the copy is reset, from the stay's list; a cell not loaded then keeps its blood, as the bins and the box do.
  If wrong, a stray pool in a copy reset while unloaded.
- Test hooks: `LowryDeaths.fall(base, who, cause)` (one of the six dead where they sit), `UntilEvening.nightNow(level, base)` and
  `UntilEvening.walkedOut(level, base)` (the passenger who walks out gone, as after day 2).

## How it is proved

`UntilEveningSceneTests` (30 tests): every new pose is its own; how they sit by how they are (lying across, shivering by day and in the
evening, eating with it in hand and then empty-handed, nobody eating with an empty lap); where a body lies (the back room, the cut,
every body its own place, kept across a save); the scene player (a body carried to the back room and out to the cut, the door opened as
they reach it and shut behind them, an unwatched scene simply happening, two scenes never sharing a person, the night finishing a
scene, a forgotten copy finishing one, a stuck leg set at its end, a door waiting for its doorway, a dragged body staying on the floor,
the leaves held open through a carry out in a stay as played, the night seating bearers on their way back, a bearer who dies ending the
scene, a body left in the air laid at once, a laid body not moved again, the dead seeing nothing); and the blood (lying on the tiles
and walked through, not set over the cauldron, dried by the morning across a forgotten copy, and taken up with the copy).
`UntilEveningTests.everyFittingHasItsShapeAndLight` checks blood's two stages, their drawing, and that a body walks through. The pose
sheet was checked by eye.
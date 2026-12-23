# New halls and hazards: design

The owner's list of December 7 has six smaller places: four halls and hazards in a table, and two more hazards. The owner's words are
kept in `docs/OWNER_IDEAS_2026_12_07.md`. Later the same day the owner added: *"When you start on the next list, please remember to
focus on interactivity."*

This design covers the six. The three vignettes on the same list are in `2026-12-07-three-vignettes-design.md`.

## Intent

Each place is something the reader does, not something that happens to them. Each has one thing to handle with their hands, and one
thing to read, so they know when to act. Nothing kills outright. Each place is a different problem from the halls that already exist.

## What every place shares

- Each is a `LabyrinthPlace` of `Kind.GRAY` in a new slot from 264. The entry door is at (0,0,+1), facing south, and the room lies at
  z ≤ 0. Each is built by `HallwayVariants`, with the same entrance, doors and lamps as the existing twelve. Its depth and weight come
  from `HallwayVariants.firstDepth` and `HallwayVariants.weight`.
- A hazard is `LabyrinthPacing.physicalTrial`, and it is ticked by `HallwayHazards` for the readers inside it, like the existing
  four. Its state is kept in the `hallway_hazards` entry for its base.
- Multiplayer: every moving thing is a block or a server entity, so every reader sees the same state. A thing that follows a reader
  follows the nearest one. Nothing gives one reader's progress to another.
- Every hall puts itself right when it is rebuilt (`fresh`).
- `LabyrinthBuilder.VERSION` is bumped so halls built before the change are rebuilt.
- The new blocks and sounds use the existing registries (`HallwayFittingBlock`, `TrialBlock`, `PuzzleRegistry`). A new network
  payload, if one is needed, bumps `HouseNetwork`'s protocol.

## 1. The Delivery Passage (early hall)

*The owner: "A narrow service corridor crowded with parcels on wheeled cages. Moving one cage opens the route but blocks a different
doorway. Behind the last cage is a room already furnished with the objects pictured on the boxes."*

- **Where.** An ordinary hall with `firstDepth` 0. It is dealt like the parallel passage, with weight 12 below depth 9 and none after.
- **The place.** A service corridor two cages wide and about thirty long, painted block and a strip of lights, plywood on the floor.
  Doorways open off its sides: one to the west (`door_0`) and one to the east (`door_1`). At the north end is the room (`door_2`
  beyond it).
- **The cages.** A roll cage is a two-high block, `ROLL_CAGE`, stacked with taped boxes. Each box has a printed picture on its side:
  a lamp, an armchair, a clock, a kettle, a rug, a standard lamp. The cages stand in pairs across the corridor, so each pair closes
  it.
  - Right-clicking a cage pushes it one block away from the reader, along the corridor or across it.
  - Right-clicking while crouching pulls it one block towards the reader.
  - A cage moves only into an empty space with a floor under it. Both halves move together, with a rattle of wheels.
  - A cage never moves into a reader.
- **The puzzle.** A cage pushed out of a pair opens that pair's way. It goes on to stand in front of a doorway further along, and
  shuts it. Every door can be reached from the start, and every arrangement can be undone by pulling.
  - A test searches the arrangements and proves that each door can be reached.
- **The room.** Behind the last pair is a small sitting room, already laid out with the things pictured on the boxes, set as if
  somebody lives there: the armchair turned to the clock, the lamp on, the kettle on a tray, the rug. There is no note and no person.
- **Reset.** The cages go back to where they started when the hall is rebuilt. They also go back once nobody has been in the hall for
  a minute.

## 2. The Soft Landing (mid hazard)

*The owner: "A corridor carpeted over missing floorboards. Carpet depresses underfoot; loose edges reveal the gap. Players test
footing with dropped objects and cross using the surviving joists. A fall leads into a cramped maintenance route rather than an
automatic death."*

- **Where.** A hazard with `firstDepth` 10 and weight 7. It must differ from the existing `SOFT_FLOOR` trial room: this is a corridor
  with something to read, and a fall leads onward instead of back.
- **The place.** A corridor three wide and about twenty-four long, carpeted wall to wall, under a low ceiling with a bare bulb.
  - Under the carpet, the boards are gone in a band across the middle third. Only some joists remain: three lines, running along the
    corridor, that bend left and right as they go, so no single straight line is safe.
- **The carpet.** `LOOSE_CARPET` is a carpet block. Over a joist it is solid. Over a gap it holds for a moment, then gives way.
  - A reader who steps on it over a gap sees it sink a sixteenth, with a soft sound. Half a second later it tears, and they drop.
  - A reader who sprints over it falls at once.
- **Reading it.**
  - *Dropping things.* An item dropped or thrown onto the carpet lands on it. Over a joist it lies still. Over a gap it sinks and the
    carpet dimples there for good: the dimpled state is visibly lower and darker. It does not tear for an item. The reader picks the
    item up and tries the next square.
  - *Loose edges.* Along both walls the carpet's edge can be lifted. Right-clicking it turns back a strip one block wide. For five
    seconds the turned-back strip shows what is beneath that row, joist or nothing, then it lies flat again.
- **A fall.** A fall drops the reader three blocks into a maintenance crawlway: two high, lit by one caged lamp, with cables and a
  pipe run. It costs at most two hearts and never the last one.
  - The crawlway runs north under the corridor, to a ladder up through a hatch beside the far door. It takes longer than crossing the
    joists, and it is dark and tight.
  - It never ends in death, and it never sends the reader back.
- **Torn carpet** stays torn until the hall is rebuilt, so the next reader sees where someone went through.
- **The trial.** The trial is marked as passed when the reader reaches the far door, by either route. The joists route is marked
  *crossed*; the crawlway is marked *fell through*.

## 3. The Rainward Fence (yard hazard)

*The owner: "Wind drives rain through a line of fences. Something heavy moves through the vegetation whenever the gusts rise. Players
advance between solid windbreaks, using flattened grass and rattling wire to judge its approach. The shelter ahead must remain
visible."*

- **Where.** A yard hazard with `firstDepth` 6 and weight 7, outside like the yard stretch. It must differ from the existing windbreak,
  storm field and tall grass: here the danger is a heavy thing, and its approach can be read.
- **The place.** An open field about forty long, crossed by five lines of wire fence. Long grass stands between the lines.
  - Each line has two or three solid windbreaks: board panels two high and three wide, standing at different points along it.
  - At the far end is the shelter, a lit lean-to with the onward door in its back wall. It is visible from the gate, and it is
    never hidden by grass or fence.
  - It rains throughout, and the rain is driven sideways.
- **The gusts.** Calm and gust alternate, irregularly: a gust comes every eight to fourteen seconds and lasts about four.
  - It is announced a second and a half ahead by the wind's rising sound and the fence wire starting to sing.
  - During a gust, a reader in the open is pushed back. A reader in the lee of a windbreak is not.
- **The heavy thing.** It is never seen. When a gust rises, it moves through the long grass along a path that curves towards the
  nearest reader in the open.
  - Grass on its path flattens and stays flat until the next calm.
  - Fence wire it brushes rattles, with a sound and a shower of drops.
  - It goes back into the grass at calm.
  - If it reaches a reader in the open, it knocks them down and back to the last windbreak they stood behind, for two hearts, never
    the last one. A reader behind a windbreak is never reached.
- **Reading it.**
  - The flattened grass shows where it went last time, and which way it is heading.
  - The rattling wire shows which line it is on now.
  - A reader can also shake a fence line (right-click it): the line rattles, and at the next gust the heavy thing goes to that line
    first. This lets one reader draw it away from another.
- **The trial.** The trial is passed at the shelter.

## 4. The Room Above (deep hall)

*The owner: "A low corridor beneath an occupied room. Chair legs scrape overhead, footsteps cross, and plaster falls where someone
stands. Later, the ceiling opens enough to reveal the underside of furniture resting directly on it. No occupant appears."*

- **Where.** A deep hall with `firstDepth` 16 and weight 14, built from dark materials. Its ceiling is old lath and plaster.
- **The place.** A low corridor, two high, that dog-legs twice over about thirty blocks. The floor above is a real room, built but
  unreachable, laid out to match the sounds.
- **The occupant.** The occupant is a position overhead, never a body, and it keeps a little ahead of the nearest reader.
  - Footsteps cross the ceiling, and a chair scrapes when it stops.
  - Where it stands, plaster dust falls in a small shower. The ceiling block under it cracks and stays cracked.
- **Interacting.**
  - *Knocking.* Right-clicking the ceiling knocks on it. The steps stop. After a pause they come straight to stand over the reader,
    plaster falls on them, and the steps stay there until the reader moves on.
  - *Standing still.* A reader who stands still for ten seconds hears the chair drawn up right over their head.
  - *Being quiet.* A crouching reader is not followed. The steps wander, and the dust falls elsewhere.
- **The opening.** In the last stretch the ceiling has come down in places. Through the holes the reader sees the underside of
  furniture resting directly on the plaster: a bed's legs and slats, the four feet of a chair, a table's foot, the edge of a rug.
  These are real blocks in the room above.
  - Nobody is ever there. A reader who gets up into the room above, by any means, finds it empty: the chair pulled out, a cup still
    warm (it steams).
- **Multiplayer.** There is one occupant per reader. Each follows its own reader, and two readers hear two sets of steps.

## 5. The closing fire doors (mid hazard)

*The owner: "A long institutional hall divided by heavy doors on closers. Opening each door gives you a clear view of the next
stretch. When the door behind shuts, the next one begins closing too. You can wedge them with nearby objects, but carrying wedges
takes time and leaves you exposed. Establish the mechanism safely before introducing anything approaching from behind."*

- **Where.** A hazard with `firstDepth` 9 and weight 7, built from institutional materials: painted block, a vinyl floor, wired-glass
  vision panels in the doors.
- **The doors.** Six fire doors stand across a hall about fifty long, eight blocks apart. Each is a heavy double-width door,
  `FIRE_DOOR`, on a closer.
  - Opened, a door swings and starts to close on its own over three seconds, with the closer's hiss and a bang at the end.
  - When a door bangs shut, the next door ahead, if it is open, starts closing too.
  - A shut door opens with a right-click, but slowly: it takes a second to swing.
- **Wedges.** Each stretch has wedges in a side bay: rubber door wedges in a box, a fire extinguisher, a chair.
  - A reader carries a wedge as an item, and puts it under a door with a right-click while holding it. A wedged door stays open.
  - A wedge can be kicked loose with a right-click on the door. The door then shuts at once, and the wedge drops.
  - Carrying is slow: a reader holding a chair walks at half pace.
- **What comes behind.** The first two stretches are safe, so the reader learns the mechanism.
  - Once the reader has passed the third door, something starts coming from behind. It is never seen. Doors behind bang open one
    after another, getting closer, and its steps are heavy on the vinyl.
  - A door that is shut and not wedged holds it for four seconds.
  - If it reaches the reader, they are thrown forward through the next door, for three hearts, never the last one, and the doors
    behind them all bang shut.
- **The trial.** The trial is passed at the last door. It is marked *held* if the reader wedged a door ahead, and *ran* if not.

## 6. The submerged doorway (mid hazard)

*The owner: "A flooded passage with a visible air pocket beyond a low doorway. Floating furniture gradually obstructs the opening as
the water moves. Players can secure furniture before swimming through or move it underwater at greater risk. Give them a retreat and
unmistakable signs of the current."*

- **Where.** A hazard with `firstDepth` 10 and weight 7. Nothing in the house floats yet, so this is new. It must differ from the
  rising stair and the flooded passage.
- **The place.** A room flooded to the ceiling but for a ledge at the near end, which is the retreat: dry, with air and a step up.
  - Across the room is a low doorway, one block high, under the water. Through it, the reader can see the air pocket and a lit landing
    with the onward door.
- **The current.** It runs across the room, west to east and back, turning every twenty seconds. Its signs are unmistakable:
  - bubbles streaming sideways;
  - a ribbon of weed tied to a pipe, streaming the current's way;
  - silt drifting;
  - a hanging lamp swinging;
  - the reader drifting with it.
- **The furniture.** Four floating pieces drift with the current: an armchair, a door, a crate and a mattress. They are server
  entities, `FLOATING_FURNITURE`.
  - As the current turns, they drift towards the low doorway and lodge in it, one more each turn, until it is shut.
  - **Securing.** Hooks and rope are on the ledge. A reader can tie a piece to a ring on the wall with a right-click while holding
    rope. A tied piece stays put.
  - **Moving.** A reader can push a piece underwater with a right-click. That costs breath, and they must stay close to it.
  - A piece lodged in the doorway can be pulled clear. Each piece takes two pulls, and each pull costs air.
- **Air.** The reader's air drains as it does under water. The ledge refills it.
  - A reader who runs out is washed back to the ledge, for two hearts, never the last one.
- **The trial.** The trial is passed on the far landing. It is marked *secured* if the reader tied something first, and *pushed* if
  not.

## Order of building

1. The Delivery Passage
2. The Soft Landing
3. The Room Above
4. The closing fire doors
5. The Rainward Fence
6. The submerged doorway

Each place is a task with its own tests.

## Approaches

- **New hall code in `HallwayVariants` and `HallwayHazards` (chosen).** It matches the twelve halls, the dealer and the tests already
  there.
- **Each as its own subsystem class**, like `TraceRooms`. This is used where a place has its own block or entity behavior (cages,
  carpet, fire doors, floating furniture). Each gets a small class, and `HallwayVariants` dispatches to it.
- **As trial rooms** (`TrialRooms`). Rejected: trial rooms are one-off rooms with a single test. These are halls on the walk.

## Left to the builder

The exact coordinates, the textures, and the pitch and volume of sounds. Tests cover the rules: what moves, when it moves, what is
reachable, the damage limits, the trial marks, and multiplayer separation.

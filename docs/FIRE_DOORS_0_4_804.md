# The Closing Fire Doors (0.4.804)

The first of the two further hazards on the owner's list of December 7 (`docs/OWNER_IDEAS_2026_12_07.md`). The owner's words: *"A
long institutional hall divided by heavy doors on closers. Opening each door gives you a clear view of the next stretch. When the door
behind shuts, the next one begins closing too. You can wedge them with nearby objects, but carrying wedges takes time and leaves you
exposed. Establish the mechanism safely before introducing anything approaching from behind."* The design is
`docs/superpowers/specs/2026-12-07-new-halls-and-hazards-design.md`.

## What a reader finds

The fire doors are a mid hazard, dealt from depth 9. The hall is painted block with a linoleum floor and a tiled ceiling. It is five
wide and about fifty long. Six heavy double doors stand across it, eight blocks apart. Each door has a wired-glass panel in each leaf.

**The doors.**
- A shut door opens with a right-click, but slowly: it takes a second to swing.
- An open door stands open while a reader is by it.
- Once nobody is by it, its closer hisses and takes it shut over three seconds, and it bangs.
- When a door bangs, the next door ahead starts closing too, even if a reader is standing by it.
- A door never shuts on a reader in the doorway. It waits until they are through.

**Holding them.** Before each door is a side bay. It holds a box of two wedges, a fire extinguisher on a bracket, and a stacking chair.
- A right-click on a bay takes one.
- Any of them holds an open door: right-click the door while holding it. A held door stays open, and what holds it is there to see.
- A right-click on a held door kicks it loose. The door bangs at once, and what held it drops beside it.
- A reader carrying a chair walks at half pace, whether it is in hand or put away. Wedges and the extinguisher cost nothing to carry,
  so a chair holds a door best but is the slowest thing to bring to it.

**What comes behind.** The first two stretches are safe.
- Once a reader has gone through the third door from the near side, something starts from the way in. It is never seen. With anybody
  standing near the way in, it starts a stretch beyond them.
- Its steps are heavy on the floor, a step every third of a second.
- A door in its way that is shut holds it for four seconds. It hammers on it, then the door bangs open.
- An open door, held or not, does not hold it.
- If it reaches such a reader, they are thrown through the next door ahead, for three hearts and never the last. Every door behind them
  bangs shut, and anything holding those doors drops. Then it starts again from the way in.
- It goes by anybody else: a reader still in the first two stretches, or one who has come back in by the far door.
- Past the last door it does not follow, and a reader who walks back from there has nothing behind them.

**The far end.** Past the last door, a line says what is behind the reader:
- "a door you held still stands open", for a reader who held a door;
- "the doors are banging shut, one after another", for a reader who did not.

The trial's mark is the same either way.

**Put back.** Once the hall has been empty for ten seconds, it is put back: every door is shut and unheld, every bay is full, and
nothing is coming.

## More than one reader

The doors are shared. One reader can hold a door for another, and a door stays open while any reader is by it. What comes behind is
shared too: it starts once any reader has gone through the third door, and throws any reader it reaches who has. It goes by a friend who
has only just come in, and starts again for them once they are through the third door themselves. Whether a reader held a door is each
reader's own.

## Code

- `FireDoors`: the doors' states, the closers and the chain, holding and kicking loose, the bays, what comes behind, the throw, and
  putting the hall back. It is ticked from `HallwayHazards`.
- `FireDoorBlock`: column, half, open, and what holds it.
- `WedgeStoreBlock`: box, extinguisher or chair, and how many are left.
- Items:
  - the existing `door_wedge`;
  - new `fire_extinguisher` and `stacking_chair`.
- The place `FIRE_DOORS` (slot 267). `LabyrinthBuilder.VERSION` is 152.
- Textures and models are drawn by `tools/draw_december_halls.py`.

## Tests

`FireDoorsTests` has three tests:
- the closers, the chain, and the doorway;
- the bays, holding a door, kicking a hold loose, and a chair carried slowly, in hand or put away, and wedges carried freely;
- what comes behind: when it starts, its steps, a shut door holding it, the throw, never the last heart, and nothing past the last door.

Each test was seen to fail with its behavior switched off.

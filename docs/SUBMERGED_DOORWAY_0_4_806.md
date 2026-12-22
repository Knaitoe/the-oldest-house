# The Submerged Doorway (0.4.806)

The second of the two further hazards on the owner's list of December 7 (`docs/OWNER_IDEAS_2026_12_07.md`), and the last of its halls
and hazards. The owner's words: *"A flooded passage with a visible air pocket beyond a low doorway. Floating furniture gradually
obstructs the opening as the water moves. Players can secure furniture before swimming through or move it underwater at greater risk.
Give them a retreat and unmistakable signs of the current."* The design is
`docs/superpowers/specs/2026-12-07-new-halls-and-hazards-design.md`.

## What a reader finds

The submerged doorway is a mid hazard, dealt from depth 10.

**The ledge** is the retreat. It is dry and lit. Three lengths of rope hang on hooks on its west wall, and its edge is a step down into
the water.

**The room** beyond the ledge is flooded to its ceiling. Across it, low in the far wall, is a doorway one block high and three wide,
under the water. Through it the reader can see the channel beyond, where the water ends in air, and a lit landing with the onward door.

**The current** runs across the room and turns every twenty seconds. Its signs:
- bubbles stream sideways the way it runs;
- silt drifts along the floor;
- a ribbon of weed tied to a chain in the middle of the room streams its way;
- a hanging lamp swings toward it;
- a swimmer drifts with it.

**The furniture.** Four pieces float under the ceiling: an armchair, a door, a crate and a mattress. Free pieces drift with the
current. At each turn of the current one more free piece makes for the doorway and lodges in a cell of it. After three turns the
doorway is shut.
- *Tying.* Take a rope from a hook and right-click a piece while holding it. The piece is tied to the nearest free ring on the wall, and the rope
  hauls it there through the water over a few seconds, creaking. It counts as tied at once and never lodges on the way.
  It stays there and never lodges.
- *The hall's ropes.* A reader with no hand free leaves the rope on its hook ("Your hands are full."). The ropes are the hall's: going
  out of the hall, the ones a reader still has are hung back on the bare hooks, and a reader's own leads go with them. A rope dropped in
  the room is gathered up when the room is put right, so the hooks never come back with more than three and the hall gives no leads.
- *Pushing.* Right-click a free piece to push it the way you face. It costs breath.
- *Each piece handles as what it is.* The mattress is light: the current takes it furthest and a push sends it two blocks. The crate is
  waterlogged and heavy: the current barely moves it and a push moves it one. The door is broad and flat: it catches the current but
  is awkward to shove. The armchair is in between. None of this changes tying or pulling, so every way the doorway can be blocked
  still has a way clear.
- *Pulling.* Right-click a lodged piece to pull it. Each pull costs breath, and two pulls bring it clear of the doorway.

**Air.** Air drains under the water as usual. The ledge gives it back. A swimmer whose air runs out is washed back to the ledge, for
two hearts, never the last.

**The landing.** The trial is passed through the far door. The landing has a line saying what is behind the reader:
- "what you tied still hangs at its ring", for a reader who tied something;
- "the furniture turns in the current", for a reader who did not.

The trial's mark is the same either way.

**Put back.** Once the room has been empty for ten seconds, it is put back: every piece afloat where it started, the doorway open,
and the ropes on their hooks.

## More than one reader

The room, the current and the furniture are shared. One reader can tie or pull while another swims. Each reader has their own air, and
each reader's own landing line.

## Code

- `SubmergedDoorway`:
  - the room;
  - the current and its signs;
  - the furniture: drifting, heading for the doorway, lodging, tying, pushing and pulling;
  - rope from the hooks, air and the wash back to the ledge;
  - putting the room back.
- It is ticked from `HallwayHazards`.
- Each piece is shown by a vanilla block display and right-clicked through a vanilla interaction box, so there is no new entity type.
- The current reaches a swimmer through the short lease the rising stair's undertow uses (`HazardViewPayload`, `HazardClient`): their own
  client adds it to their own swimming, and the server sends them no motion.
- A lodged piece stands in its cell of the doorway as a waterlogged barrier.
- The place `SUBMERGED_DOORWAY` (slot 269). `LabyrinthBuilder.VERSION` is 154.

## Tests

`SubmergedDoorwayTests` has four tests:
- the room: ledge, rope, flooded room, doorway, landing, and the pieces shown once each where they are;
- the current: it carries pieces, is sent to a swimmer's own client, turns, lodges one piece more each turn until the doorway is shut, and
  then no more;
- the handling: a tied piece is hauled to its ring tick by tick and never lodges on the way, and the mattress goes further than the
  crate in the current and under a push;
- the hands: a tied piece stays at its ring through turn after turn, a pull costs air and two bring a piece clear, and a push moves a
  piece the way the reader faces;
- air: a swimmer out of air is washed back to the ledge for two hearts and never the last.

Each test was seen to fail with its behavior switched off.

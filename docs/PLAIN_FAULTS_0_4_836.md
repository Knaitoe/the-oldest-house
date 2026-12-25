# Mistakes in the building (0.4.836)

The pictures of the December review had shown mistakes in the building itself: a stair laid backward, a wall that stopped short of its ceiling, a block of
wallpaper for a floor. Each kind was then looked for in all 273 places and in the rooms every reader has to themselves, mended wherever it stood, and is
looked for by the tests from now on.

## What was wrong

- **Thresholds.** A doorway is cut out of a wall, and the wall had stayed lying under it. In 188 places a reader stepped over a block of
  wallpaper, plaster or siding from one floor to the next, and in fourteen the same lay in openings two to five blocks wide or in doorways lined with
  something finer than the wall behind: raw brick in the wax museum and under the bus station's bay doors, steel in the ward, hull between the
  yacht's cabins. The floor of the room lies there now.
- **Stairs.** The two flights of the Fractured Walkway were laid backward. The hotel's boiler stair, the truant lift, both turning rooms and the other
  platform ended in a step a whole block high.
- **Walls that stopped short of the ceiling**, so that rooms with one doorway between them ran together over the top of it: Heavy and Light, the Nested
  and the Duplicate Rooms, the last sconce, the settling cellar, the hall of vents. The receding hall's end was a row too low. The unwatched maze stood
  free in its hollow and could be walked round from the way in to the way out.
- **Land that ended in open sky.** Pell House has its fence on every side, Growing Things garages across its alley and a house across each end of its
  street, the last crossing a hedge, the lookout's clearing young spruce, the beach at Movie Night dunes and pines, the corner house the blank walls of
  the houses next door. The ravine across the plain is open from end to end.
- **Filling that showed.** The ground a room is cut from is filled with plain clay first, and nobody is to see it. The wall behind a way in is fifteen
  blocks wide and nine high, and five rooms that are larger than that showed the clay round it: the hall of the two lifts, both turning rooms, the
  lamp rooms and the vent rooms. It lined the trench in the leaning hall and the wells of the flooded passage, closed the head of the spiral stair, and
  was the back of four niches and cupboards. The crossing where every way begins, and the kitchens off two of the first halls, had stood in it from top
  to bottom; they wear the halls' plaster now, with its baseboard and picture rail.
- **Paneling and rails that broke off.** In the crimson hall, the miniatures, the floorboards room and Hide and Clap the paneling ended a block short of the
  door. The lofts of both clockwork attics had a post at every other block and no rail between them.
- **Things put together wrong.** The bathtub in the flat of Second Person was two halves back to back. The books of Barn Well, Blind Stretch, Holloway's
  camp, Ted the Caver and the elk carcasses lay on lecterns that stood with their backs to whoever came in.
- **Things in the wrong place.** The train at the other platform had nothing under its floor, and has a frame and wheels. Lamps, chains and an order
  rack hung on after their ceiling or wall was gone (Dead Air, A Good Night Out). A stair by the guesthouse's door went nowhere; a linen press and a
  chair stand there. Three pipes were balanced on a fence of netting, a chimney began a block above the ground, a poster hung across a window, a notice
  had its back to the road, a balloon was tied to nothing, a door was cut through a window. A piece of lobby had no ceiling, the Hill nursery's
  corridor ended on the top of the cellar's wall, and in the dark spiral, which goes under itself, one walked on ceilings nearly all the way down. The frame of the King's
  looking-glass was put together the wrong way round.

## What looks for them

`gametest/PlainFaults`, asked by `BuiltPlacesTests` about every place as it is built, and about every room of a reader's own.

Of all of them it asks: Is the floor of a doorway a block of the wall it is cut in, or, where the opening is wider or its jambs are lined, what the wall
beside it stands on? Do stairs rise the way they face, and end level with where they lead? Does a lectern with a book on it turn its back to whoever
comes in? Are the two halves of a bathtub put together at their open ends? And does one get in from the door at all? It walks through a place from its
door, and again from its way on, its papers and its other doors: from the door alone nobody comes to what a story opens only later.

The rule of 0.4.827 that looks for filling had passed over every place whose builder writes straight into the world: the crossing and the first halls,
the puzzle rooms, the older hazards. It looks at all of them now.

The last of the questions above found that no rule had ever looked at the lake house and its empty twin: they stand at a height of their own, outside the box a place is
looked up in. They are looked at now, and nothing was wrong with them.

What only one place has wrong is asked of that place alone (`look`). What is meant is named with its reason (`MEANT`, `STEPS`): a plank before a gate, a
stone under the door of a stone house, a jump on the way over the furniture.

## For whoever builds the next place

- `LabyrinthBuilder.entrance` and `doors` see to the threshold of the House's own doors. A doorway cut by hand wants `LabyrinthBuilder.sill(level, doorway,
  room)` once both floors are laid, one more than a block wide `sill(level, from, to, room)`; in a place built in parts, in a `BuildBlocks.then`.
- No door stands on a dirt path, which is a little lower than a block.
- `LandsEdge.grow` closes the end of a piece of land with a hedge, a bank or young trees, after everything they must leave alone.
- A puzzle room that is wider than fifteen blocks or higher than eight gets the rest of its door's wall from `PuzzleRooms.front`.
- `NovelRooms.stand()` is a lectern turned toward the door. One that is read from elsewhere says so.

## In old worlds

New builds only, as with everything that is built. What the stories lay anew each time comes in old worlds too: what is under the train, the lamps of Dead
Air, the order rack and the night over A Good Night Out.

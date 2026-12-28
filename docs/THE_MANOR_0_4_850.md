# The manor in pictures (0.4.850)

The [review](PROJECT_REVIEW_2026_12_22.md) had photographed every story, and [0.4.841](HALLS_0_4_841.md) the halls, but not the manor they are all behind. The building
rules go through a list of places, and the manor is not on it. These are its first photographs, and what they showed.

## Rugs

The runners of both halls were strips of the game's plain red wool, those on the stair landing and in the maker's loft plain green, and the one in the long gallery plain
gray. Each is a woven rug with a border now: dark red with a gold line in both halls, green on the landing and in the loft, gray and blue in the gallery. The rugs of the
study and of the two bedrooms were one square laid over and over, with nothing to say where they end. They are one rug each, in the colors they had, before the House changes
them and after. The study's goes on under what stands on it.

The hallway behind the wall at the end of the hall goes on with the hall's runner, and so does the picture of that hallway one sees from outside through the open front
door. In the picture it had been a strip of plain red wool, and narrower than the real one. The small room behind the study door has a rug woven like the runner.

## Roofs, ceilings and openings

- In the bay of the great room, in the maker's loft and in its dormer one looked up at the backs of roof tiles. There are boards there now.
- Stairs of roof tile and a gable's board stood in the opening from the upper hall to the stairs. The openings between the manor's rooms are written down now
  (`HouseLayout.OPENINGS`), and no roof is laid into one.
- The box room's lantern hung in the roof itself. It hangs from a beam.
- From outside, a strip of bare timber five blocks long lay among the tiles at the back of the House, with one more block at its end and another in the valley beside the
  hall's gable. These were the tops of walls that reach just into the slope. The tiles run on over them now.
- The window high over the stairs had the back of a roof before three of its four panes. It is a tall slit beside the corner now, where the wall is free.

## Fires and lamps

Behind the three hearths of the House stood the bare plaster of its walls, and in the bedroom, where no fire is lit, one looked straight at it. There is brick behind them
now. A lamp in the corner of the great room and one beside the stand in the smaller bedroom stood on fence posts that reached out for the wall. Each stands on a small table.

The beam over each hearth was a block longer than the fire at either end, and showed its two sawn ends in the brickwork. It is as wide as the fire.

## Timbers

The walls are one block thick, so the timbers one sees outside are the ones the rooms see. They had been set only where a wall looks outdoors, and stopped where the roof
next to it begins. In the rooms, posts began or ended on bare plaster in the middle of a wall: in the stair tower, and beside the high windows of the loft and the box
room. Beams run under the tower's posts now, on the three sides that rise out of other roofs, and the frames of both windows go up to a beam or to the tiles.

The end of the upper flight, beside the paneling, was floorboards. It is paneled too. The two posts at the foot of the great bed stopped half a block short of its canopy.
One picture in the gallery hung half across a post, and one in the great bedroom against the leaf of the open door; each hangs a block farther along. In the scullery one could
step off the wrong end of the stair to the cellar. Two barrels close it.

Outside, the lowest course of the tower's roof was half as thick as the rest, with the wall's timber showing all along under the next one, and the ridges of the kitchen's
roof and of its dormer ran half a block thin into the slopes they end at. All of that is whole tile.

## Behind the study door

Whoever goes through the study door on the way to the room that should not be there walks a few steps in a copy of the hall, and out through a copy of the study. The copies
were made once, with the room, and only their pictures were brought up to date. What had been set down in the hall since was not there on the way through, and a hall that
had grown deeper overnight was not deep. Both are brought up to what they look like each time somebody goes in, with whatever is written on their signs, and with every
cupboard empty. The doors hang from the side the real one hangs from. Item frames, animals and people are not shown there.

There is no ground under the copies. Where a House stood on sand, the sand under its floors had come down out of them onto the manor when the room was built, and a pond on
the lawn ran out of them. They are only looked at: nothing in them falls or runs now.

## The dream

Whoever has no bedroom the last dream could copy wakes in a small one. Its three window panes were posts of glass with a gap on either side, and the table by the bed was a
trapdoor hanging in the air. There are whole panes now, and a table.

## Older worlds

A House that stands already gets its new rugs once, when its world is next opened, and the hallway behind it as well if that has been found. What somebody has laid or set
down there stays, on the floor they set it on, and so does a gap where somebody has taken a piece up. The room behind the study door is built anew at the same time. The ceilings, the opening by the
stairs, the box room's beam, the mended roof, the window over the stairs, the brick behind the fires, the two small tables, the timbers and what goes with them come with a
House that is built from now on, and the small bedroom's windows with a dream that is.

## How it was tested

- `HouseStructureTests#houseStructure` builds the manor and goes over all of it. It asks eleven new things: that no roof shows its tiles into a room, that nothing but the
  chimneys and the tower's rod comes through a roof, that the openings between rooms are free, that none of its rugs is the game's wool, that no roof runs past a window,
  that every fire has brick around it, that no lamp stands on a post that holds on to what is beside it, that no post a room sees begins or ends on bare plaster and no beam
  shows a sawn end in brick, that no wood looks out between two courses of tile, that no picture hangs half across a post or against a door, and that nobody can step off into the
  stair to the cellar.
- `HouseProgressionTests`: `theRugsOfTheStudyAndTheBedroomsAreOneRugEach`, `theHallwayGoesOnWithTheHallsRunner`, `aHouseFromBeforeIsGivenItsRugs`,
  `theStudysRugRunsOnUnderTheHousesOwnThingsOnly` and `roomBetweenRoomsHasTheStudyDoorAtEachEnd`.
- `MultiplayerTests#theHallBehindTheStudyDoorIsTheHallAsItIsNow` sets a chest down in the hall, goes through the study door, and looks for the chest.
  `nothingComesDownOutOfTheRoomBetweenTheRooms` has sand under the great room and a dragon egg, gravel and water on the lawn.
- `SphinxDreamTests#theDreamComesToThoseWhoMetHerOnceTheHouseIsClosed` lets one of its dreamers lie down where there is no room to copy.
- `tools/draw_manor_rugs.py` and `tools/draw_woven_rugs.py` draw the rugs, and say with `--check` whether what ships is what they draw.

All of these cases failed on the old code.

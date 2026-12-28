# What the House's doors stand in out of doors (0.4.838)

Whoever goes through one of the House's doors finds the hall they left laid out behind them, so that looking back shows it. Indoors a wall hides the
rest of it. Out of doors nothing did: a blank gray box fifteen blocks wide, eight high and seventeen deep stood at the edge of nearly every field, street,
beach and yard, in full view, for as long as the place did.

Each of these doors now stands in something that belongs where it is, and the hall lies inside that.

## What stands there

| Place | What the door is in |
| --- | --- |
| Camp Blood | the camp's office, shut up for the night |
| Costume Night | the town's bathhouse |
| Movie Night | the boathouse the plank path comes from |
| Winter Lake | a log hut for whoever skates |
| Devil's Rock | the house over the road |
| Elk Lot | an old grain elevator |
| Last Crossing | a machine shed |
| Mapping the Interior | the neighbor's Quonset; the gravel drive leads to its big doors |
| Whistlers | the lookout's storehouse |
| The Second Waitress | a shop that closed before the diner did |
| Pell House | a brick substation across the street's mouth |
| Marsh Supper | the corn barn |
| Night Collection | the back of the warehouse |
| Corner House | the blind side of a house that closes the street off |
| Growing Things | a garage with a room over it |
| Bike Night | the park's tool shed |
| Deer Road | the county's pump house |
| Pinehook | the bait store, seen from behind, with its woodshed |
| Tall Grass | a one-room limestone schoolhouse |
| The Drawing | a cart shed |
| Drowned Town | the fire hall |
| Phone Canoe | the shed the canoe is kept in |
| Barn Well | a granary set back into the bank |
| A Place for You | an old stone building in the garden wall |
| State Route | a shed behind the hedge |
| Borrasca | the station, whose end walls and roof run on to the cliff; the cliff is closed behind it |
| The Backseat | the boarded mouth of a road tunnel in the end of a ridge |
| The Way Out | a boarded partition across the barn, with a hayloft over it |
| Holy Rabbit, The Shallows, the end of the world cabin, the Lake House | rock coming out of the ground, with trees on it |
| The Plain | a stump of red rock among the dunes |
| Black City | the mountain behind the hut |
| the hotel's grounds | a bay of the hotel's rear wall |
| Zampanò's courtyard | the archway, closed down to one door |
| the yards, Truant's three among them | the House's own white back wall, a framed door in the hedge, or the stockyard's shed (in the yard friends meet in, the wall has three doorways since 0.4.851) |

Where a front stood already (Replacement, Polaroid Trail, Fallow, Left/Right, Last Seen, the Sleeping King, Dead Air, A Good Night Out) it has the rest of
its building now, and where the door is built into something the place has whole (The List, the Second Person, A Little Longer, the Pitt, the yacht) what
showed of the hall is covered. Starward has a closed passage behind its dock, as the station and the night coach have had since 0.4.837.

None of the new windows is lit. A light would promise that somebody is in.

## How it works

`labyrinth/HouseShape.java` is what they are drawn on, `labyrinth/ArrivalHouses.java` is all of them, one method each.

Most of the House's doors stand in the side of a passage: of 133 that can lead out of doors, 96 have open floor seven blocks to one side. So whoever looks
back may see up to six blocks of the hall to either side of the door, five up and nine back, and those cells stay the hall's. The front of the building
stands one block before them, where no arrival writes. Its sides, its back and its roof lie in the outermost of the cells an arrival does write; those
come from the drawing, the same at every arrival, and so does the air beside and above the roof. Eaves, porches, chimneys and trees that reach further out
are laid with the place.

A few of the pieces are new: `house_front` (windows with the blind down, curtains drawn, shutters shut or boards over them; a small square window, a vent,
a big door of two leaves, painted boards) and corrugated iron. `tools/draw_house_fronts.py` draws them.

## What moved for them

- Deer Road's lamp, Pinehook's paddle and the porch bulb of the yards hang a block further out, on the new front.
- Bike Night's sheet of rules hangs on the front of the shed.
- Two barrels in Growing Things stand clear of the garage.
- Mapping the Interior's wire fence ends at the Quonset's corners. It had run across the door.
- The bare ground beside the doors has the place's own surface: snow, sand, needles, red sand on the Plain where a strip of the old pale desert was left.

## Where the land ended

In six places the ground stopped in a straight line with open sky under it, in plain view from the door. Brush and young trees grow along those edges now
(`LandsEdge`, as in seven other places since 0.4.836): to either side of Costume Night's bathhouse and Winter Lake's hut, round the lawns at Devil's Rock,
along the edge of Pinehook's woods and round the yard on the Polaroid Trail. At the Second Waitress's diner the road runs under trees at both ends, into the
dark. Devil's Rock has a gate across the end of its drive, and the Sleeping King's hedge goes round the fourth side of his country.

The banks of the lakes (Costume Night, Movie Night, Winter Lake, The Shallows, Phone Canoe, Drowned Town) looked like a mosaic: the stone, the ground and the
shore had been drawn anew for every single block. They lie in patches now, and the boulders that break the water sit on the bed. Undergrowth no longer
stands in rows there, and the snow on Winter Lake has no stripes in it. Behind the beach at Phone Canoe and The Shallows the ground had risen in four
straight steps of turf, like a grandstand. It wanders as the other banks do.

## Nobody is left behind them

A few of the buildings can be climbed, from a bank or from the brush beside them, and behind them the land lies lower. Whoever drops down there, past the
edge of the land, and cannot get out again is put back where they last stood, as whoever leaves a place altogether has been since the outdoor scenes were
built (`OutdoorBounds`). The same goes for the gaps between the boughs of a thicket, two and three blocks deep, that a few older places have. Whoever
drops somewhere they can walk back from is left alone, and nobody is lifted out of any other hole: it can be the story's.

## Mended on the way

- The field in Mapping the Interior, the ledge the Pitt starts from and the Sphinx's lawn were striped and spotted by counting; they have patches now.
- The Backseat's road had cut edges along both sides and at its far end. Brush grows there.
- In the halls' kitchens a shelf hung before the window. It hangs over the stove.

## Where it shows

The next arrival at a place brings its building to an older world too: the walls, the back and the roof at once, the front and whatever stands out past the
box wherever nothing stands and nobody is. The closed passage in Starward, the Backseat's tunnel, the things that moved, the land's
edges and banks and what was mended on the way come with a new building of the place.

## What the tests look for

`HallBehind` (in `BuiltPlacesTests`, for every place out of doors) lays a hall of gold behind the place's door, as wide as any there is. It then goes
through all the air round it, half a block at a time, from the four sides and from above. No gold may be reached except through the door. It also asks that
whoever looks back sees the hall in its whole width, that a way on beside the door is still there, and that one can walk out. On the code before this, 69 of
the 71 places it could ask failed. `OwnEntranceTests` has the dock, and a place built by an older version: its house stands once somebody comes out, but not
through whoever is where the front will be.

`WayBack` (there too) walks every place out of doors on foot from its door. A player takes each step that cannot be taken back, and the place has to put
them back.

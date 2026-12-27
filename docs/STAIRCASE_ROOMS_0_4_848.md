# The rooms off the great staircase (0.4.848)

[0.4.847](HOUSEHOLD_THINGS_0_4_847.md) drew the things of Ruth, Jonah, Mara and Bell anew. The thirteen places those things stand in are built anew here. What is done in
them, and what is said, is as it was.

## What had been there

The scenes had been put together from the game's own blocks: counters of planks, ceilings of birch boards, rugs of flat wool, a car of light blue terracotta and black glass
that stood on the grass.

- **It was dark.** In the yard on a gray day, and on the last landing, there was no spot to stand with a light level of 6 or more. In the lay-by 104 of 145 spots were darker
  than that, and the sky over both was black in the middle of the day. In the kitchen before sunrise a single spot of 58 reached 4.
- **Nothing went by on the way home.** The light of the street lamps passed the car from the back to the front, and there were no lamps. The wrong turning was a line about a
  field gate, with three sheep and no gate, and home looked like the road before it.
- **Outside** ten of the thirteen scenes the same three shirts hung on a line that was tied to nothing.
- The cabinet with the drawer that sticks had its back to the room, and Bell's window stood crosswise in the car.

## One house

The rooms are parts of one house now, in a row of brick houses. They share a cream paper with faded roses, a baseboard and a molding, painted doors with a brass knob, and sash
windows with curtains. Through the door one sees a piece of the passage, downstairs with the coats on their pegs, upstairs with a sampler on the wall. The windows at the back
look on the yard with its washing line and rows of beans, the lane behind it, and the backs of the next street. Those at the front look on the street itself, with its iron
lamps and front doors and a lit window here and there. Far things pale into the air of the hour: dark at night, blue before sunrise, gray on a wet day.

- **The kitchen**, after the last plate and again before bed: painted units under a tiled wall, a stove with four burners, a larder, shelves with jars and books, a checkered
  linoleum floor, and Ruth's apron over the chair at the small table.
- **The bedroom with Saturday's washing** and **the back bedroom** upstairs: a rag rug, a wardrobe, a wicker bin. In the back bedroom the airing cupboard is built into the corner,
  in painted boards from the floor to the ceiling.
- **The front room** with a tiled hearth and a fire in it, two armchairs across a hearth rug, and the clock on the mantel. Mara's car stands outside with its passenger door
  open.
- **Mending day**, by the standing lamp and the hearth, with Ruth's armchair between two small tables and the coat laid out beside it.
- **Sunday lunch** in a paneled dining room with a green rug under the table. The serving hatch opens on the kitchen, where the stove is lit. The window looks on the way along
  the side of the house.
- **First light**: the kitchen on one side of a wall that stops short, the settee with whoever sleeps on it on the other, and a paler sky just over the roofs.
- **The yard**, on a gray day: brick walls on both sides, a board fence, two iron posts with the line between them, a dustbin, a coal bunker, a mop in its bucket, a path of
  flags down the middle. Through the window beside the back door one sees the household's own kitchen.
- **The lay-by**: gravel beside a country road with a white line, hedges, a field gate, four oaks in the drizzle, a parking sign and a bin. The car has pulled in with its
  passenger door open. The three tractors are red, with a cab and wheels, and come out of the haze at one end of the road and go into it at the other.
- **The last landing** is in the staircase's own stone, as before. It can be made out now, and the washing line hangs from two brackets.

## Mara's car

It is a small pale blue station wagon with doors, wheels, a dashboard, a back seat and a yellow number plate, and one can see out of it on all sides. It stands in the street, in
the lay-by and outside the front room, and it is the car one rides home in.

On the way home the street lamps come up out of the dark ahead, pass on both sides and fall behind, and the light in the car passes with them. The wrong turning goes dark for
a moment and stops at a hedge with a field gate in it, with the sheep behind. After it, or after a look at the map, the car stands in the household's own street.

## Older worlds

A scene is laid as it is now before the next visit to it, also where an older version had already set the room aside for a reader. What a reader has done there, and what the
household remembers of it, stays.

## How it was tested

- `StaircaseLeakTests#everySceneIsClosedInAndLitWhereItsReaderCanStand` stands in each of the thirteen scenes and asks whether anything of what lies beyond it can be seen, and
  how light every spot is that a reader can stand on. On the old rooms it named eleven of the thirteen.
- `StaircaseLeakTests#theRoadGoesByFromTheFrontToTheBackAndBothWaysLeadHomeToTheStreet` rides home twice at once, by the map and by the wrong turning.
- `StaircaseLeakTests#aRoomAllottedByAnOlderVersionIsLaidAnewBeforeTheNextVisit` failed before the change with 5,063 cells of the older room still standing.
- The rules every other place in the House is held to (nothing hangs in the air, furniture stands with its back to something, rails join) are asked of these rooms as well. They
  found 32 things in the old ones.
- The cases about the scenes on the staircase, the written sheets and the way down the stairs were run whole.
- The live proof, in which two real clients play the repair room together, had gone on clicking the cell where the drawer stood before. It looks for the drawer itself now.

No change of protocol, and the Witness pool is as it was.

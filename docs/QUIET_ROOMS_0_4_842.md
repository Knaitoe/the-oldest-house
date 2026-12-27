# The quiet rooms, finished to their ends (0.4.842)

Every reader has seven quiet rooms of their own: a kitchen, a waiting room, a bathroom, a coatroom, a boat shelter, a long hall further down, and a porch at supper
time. [0.4.841](HALLS_0_4_841.md) went through the halls. Here it is the turn of these seven. Three of them, the shelter, the porch and the bathroom, had been left
half built, and are built anew. What happens in them, who comes, and where one has to stand for it, has not changed.

## The boat shelter

The design asks for a wooden pavilion on a lake, at night, in a warm summer rain: string lights in wet rafters, a jukebox glowing against the back wall, and rain on
dark water past the roof. What stood there was a bare deck in a square tank of water with a rim of stone. Behind a low dark wall rose the hills that lie round all
the inner rooms of the House, in broad view. The only rain was a few drops off the eaves, and the jukebox was a wooden box with a gray square on it.

- **The lake** has a shore that wanders, with sand in some stretches and mud in others, long grass, ferns, and lily pads in the quiet water near the land. Woods of
  spruce, birch and oak stand round it, and the night goes all the way round and over them in one color.
- **It rains.** The rain falls past the roof on every side, pale where a lamp shines on it and dim over the lake. Rings widen on the water where drops land, small
  crowns jump on the dock and on the earth, and it runs off the eaves in lines. In one spot it comes through the roof, into a pail one can hear.
- **The roof** is an open one, with tie beams and king posts, boards below and shakes above. The boards at the edge of the deck, where the rain gets in, are dark
  with it.
- **The jukebox** is as tall as a reader's chest, with an arch that glows over its song strips. It answers a hand on either half.
- **What a boat shelter has in it:** two long tables with benches, pushed to the lake end so that the middle is free to dance in, and a bench on either side of the
  wall one comes in by. All of the benches can be sat on. Oars, rods, life vests, a life ring, a board with notices, an ice chest, a crate, a barrel, a coil of
  rope, a candle.
- Bulbs hang along both sides and over the back wall too, besides the one string there was, and the lanterns are brighter.
- **The two strangers** find their way round all of that, and down the steps to the dock. They hold a hand out across a table if they can come no nearer than that,
  and whoever takes it sitting down gets up for the dance.

## The porch

The yard lies in an empty world, and its land had ended in the open on one side and in a bank of earth like a battlement on the others, with six trees like boxes on
sticks. The two end walls of the house were outside boards on the inside as well, its one long room was bare but for a table and what the evening needs, and its
front door opened on a drop.

- **Woods** begin at the edge of the yard on every side. The ground rises into them by degrees, and they are so deep that nobody sees through them. The road goes on
  between the trees with a strip of grass down its middle, to the door in the leaves at its end.
- **One picket fence** goes along the west side, with the gate in it. A clipped hedge closes the yard at the bottom, where one comes in.
- **The house** is papered inside on all four walls and has a kitchen along the road's side: a counter, a sink, a refrigerator, a clock, and a lamp of its own.
  There are a radio on a table, where the news had always been heard from, a rug, a fern, a stitched sampler, and a cluster of family photographs too small and too
  brown for a face. It has windows on its sides now and more of them upstairs, and three steps before its front door.
- **The swing** hangs in a frame of its own: red pipes that lean together at either end, and a bar across. It had hung between two square white posts with a beam
  over them, like a gate.
- **Next door's house** is papered inside too, and has a lamp on a table where its light is seen to come from.
- The mailbox opens toward the drive; it had turned its back to it. The clock in the kitchen stands at twenty-five past six, the hour of the evening out there.

## The bathroom

Nine blocks by eleven of bare checkered floor lay between the door and the mirror, and the window over the tub looked out on whatever the House's own rock has
there.

- **The floor** is tiled now, pale squares with small green ones at their corners.
- **The tub** has a tiled wall at its end with a shower on it, a curtain on a rod, and the night outside its window. A low tiled wall stands before the toilet, with
  the paper on it.
- Along the sides stand a linen press, a hamper, a stool with towels, a scale, a basket of rolled towels and a fern, and a robe hangs on its hook. One rag rug lies
  inside the door. The middle of the floor is free all the way to the mirror.
- **A third lamp** hangs just inside the door, and the switch turns it off with the other two.
- **The bedroom** one goes on into has a ceiling, a rug, and a window. The bathroom's tiles had come through the wall the door is in.

## The long hall

- **The flat the old woman comes to the door of** has its stacks of newspapers on the floor or on one another. Four of them had hung over the bags and boxes in
  between. The window at the end of the path is one of these rooms' own, with the night behind it; behind the old one a second pane had stood edge on.

## In all seven

- **Lamps glow.** Only those in the long hall had. Everywhere else shades, bulbs and panels were no lighter than the wall behind them.
- What reaches well past its own block is lit evenly from end to end, the coats on their hooks among it. The mat by the tub had been black at one end.
- The kitchen's window shows the afternoon up to the ceiling. Over its top there had been a slit one block high, onto whatever lies round the room.

## In a world that has them already

A room that was built ahead and that nobody has been in yet is built anew. A room somebody has been in stays as they left it, and gets what needs no building: the
rain, the color of the lake, the glow of the lamps, and the arch of the jukebox. It has a tight roof, so nothing drips in it.

## For whoever works on it

`HouseReadLakeside` builds the shelter and `HouseReadYard` the porch; `HouseReadPorch` still has all that happens there, and `HouseReadShelter` the two strangers
and the dance. The bathroom's new things are in `HouseReadRemainingRooms.furnish`. `client/HouseReadRain` draws the rain, in this one room only: a table of what
lies highest in every column, read anew a few rows a tick, tells it where to end. `HouseWaters.inside` gives the lake its color.

`tools/draw_read_bath.py` and `tools/draw_read_deck.py` draw the new fittings, `HouseReadBathBlock` with 23 kinds and `HouseReadDeckBlock` with 19. The older parts
still come from `tools/draw_house_read.py`. It names in a model only the pictures the model shows; until now each of them named every one there is.

`gametest/RoomEnds.java` asks three things of the readers' own rooms. From the door of a room, and from either side of every other door in it that ever opens, nothing
may be open to what lies round it, through a window, a gap or a missing roof: that was so in the shelter, the kitchen and the bathroom. In the yard nobody may get
to the last of the land, or see past it from anywhere they can walk to: there had been 2,254 such spots. And the rain on the lake comes down on something that is
there to be seen. The rules about what stands in the places of the House are asked of these rooms too; the four that go by a place's address among the others are not.

# The small props (0.4.850)

The floors, the halls and the furniture were drawn again in [0.4.840](TILES_0_4_840.md) to [0.4.848](STAIRCASE_ROOMS_0_4_848.md), sixteen pixels to a block. Small things
had been left over: a film projector, the toys in the child's room, the register at the last stop, what lies along the trail in Borrasca's woods. Most of them were little boxes with a
whole picture on every side, however small the side was. Their pixels were up to eight times finer than those of the floor they stood on, and finer still along their thin edges, and
they looked as if they had come out of another game.

Some had the opposite fault. The bodies of the toys had their colors from a card, a few pixels of it drawn out over each side, and so had a stool, a table, a lamp, a cap and a tray at
the last stop: a pixel of the stool's foot was as large as four of the floor's. The oil tanks in The List, the old hay in its ring there and the mushroom in The Sleeping King are two or
three blocks across and had one block's picture drawn out over all of it.

A hundred and five models are drawn anew, a pixel of the picture to a pixel of the model. Each of them stands where it stood and does what it did.

## What is drawn anew

- **Costume Night and Movie Night.** The pail of candy with its face, the radio with its dial lit or dark, the string of bulbs. The projector with its two reels, the speaker, the film
  cans, the tubes the fireworks go up from, and the popcorn, upright or spilled.
- **The child's room.** Every toy: the rocking horse, the doll, the bear, the jack in its box and out of it, the ball, the top, the train, the music box, the night light, the drawings on
  the wall, the letter blocks on their strings, the paper dolls, the moon and stars over the bed, and the dollhouse. The letters can be read, and the jack and the bear have faces. In the
  open dollhouse one sees the bed that has been pushed aside and the gap in the floor beneath it, as the line on the screen says; its roof had hidden the bed.
- **Borrasca.** The knapsack left on the trail, the padlock, the ridge lamp, the four markers with their numbers, the hazard tape, the boot prints that lead uphill and the name patch.
  In the depot's yard, the band from a wrist.
- **Elk Carcasses.** The hide where it lies folded. On the building site the loader, the portable toilet and three pieces of the truck.
- **The last stop.** The stools, whose ring for the feet is a ring now and not a plate; the tables of the booths; the lamp over the pool table; the tray, the tumblers and the can on the
  cabinets behind the counter; and the cap that lies by the broken post out in the field. The cash register, with keys in front and none on its back, and the tops of the narrow bottles on
  the shelves.
- **The List and The Sleeping King.** The two oil tanks inside their berm and the separator beside them, with welded plates, and rust run down from the welds; the hay ring in the pasture;
  the mushroom's cap and its gills.
- **One or two things each:** the toys at the chalk circle and the birthday tape in the Pell house;
  the dresser and the toys on the floor in Mapping the Interior; the duffel bag at Pinehook; the flare in Left/Right; the sea lavender in Off Season; the rails of The Other
  Platform; the marker post on Deer Road; the three bicycles of Bike Night when they lie on their side; the skylight of the lake house; the small wet cap in the tall grass; the burnt fuse
  one can keep.
- **The halls.** The wedge under a fire door and the box the wedges come from, the stool, the small table, and the lamp in the hall with the still light.

Two things were wrong in another way. The picnic blankets at Movie Night had their fringe drawn into every square of them, so that it ran through the middle of each blanket too; the plaid
runs on without it now. And the poster boards at the two parties and the bars nailed across a sealed window had a whole plank squeezed onto their narrow edges.

The photographs of Movie Night showed a third thing: brown squares lying by themselves in the grass. The floor of the woods by the lake and in the towns near it is laid in patches of moss,
needles, earth and grass, and something added for every square by itself had strewn single ones along their edges, 252 in a piece of two hundred by two hundred. The edges wander now, and
hardly a square lies alone (`LakeHouseTests#theFloorOfTheWoodsLiesInPatches`).

## What stays finer or coarser, and why

What one reads has to be read: signs, notices, cards, a menu, a photograph, the face of a clock, the words on a screen or on a moving box, two words a child has cut into a door. The
dartboard has the pixels its rings and numbers need ([its page](DARTS_0_4_415.md)). The parts of the refuse truck on The Night Collection's street are drawn as blocks and stretched to
their size where they are shown. Three chessboards have one pixel to a square, and their squares are half as large again as a pixel of the table.

## A rule for it

`tools/verify_prop_scale.py` asks every side of every block model that is at least two pixels wide and two high, 108,212 sides of 13,297 models, how large its picture is shown, whether the
picture is the project's or the game's. More than twenty-four pixels to a block is too fine. On a side of four pixels by four or more, fewer than eleven both ways is too coarse. A patch of
one tone passes, since nothing in it could look finer or coarser, and so does what the script names, with its reason; a name that nothing needs anymore is an error too. On the version
before this one it finds thirty-five pictures shown too fine and seven too coarse.

## Older worlds

All of it shows in every world at once, but for the floor of the woods: that comes with a place that is built from now on.

## How it was tested

- `tools/verify_prop_scale.py` failed on the older pictures and passes on these. It runs with every check of the project.
- Every drawing tool that can check its files agrees with them (`tools/check_all.py`), and the package check knows every picture it names.
- Every one of the models was looked at by itself, and thirty-three of them were photographed where they stand.

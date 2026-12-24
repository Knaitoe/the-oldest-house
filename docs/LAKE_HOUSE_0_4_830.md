# The Lake House, played through (0.4.830)

This story had been read, tested and photographed from the shore, and never played. Played now with real keys, by one player and by two on
a server of their own, it turned out that nobody could finish it, that the canoe and the front door fought whoever used them, and that the
house at the bottom was a store of tables standing in the dark.

## It could not be finished

Since October 13 the stair to the upper floor filled the hall in front of the only openings into the study and the kitchen. Behind them lay
the wardrobe, the hidden stair, the pool and the cedar room, and every ending needs the cedar room. The cases set their readers down in the
rooms and never asked how one gets there.

The rooms are laid out anew. On both floors the front and the back room of a side open into each other, and upstairs the back rooms open
off the landing as well. The wardrobe in the study stands before the space under the stair, and from there a second flight goes down the
other way, thirty half steps under the hall, to a passage, the cedar room's door and the pool under the back of the house.

`LakeHouseTests#everyRoomOfTheDrownedHouseCanBeSwumTo` lets a swimmer's body go at the front door and asks that it finds every room, and
the pool and the cedar room only once the wardrobe is out of the way.

## The way there

- **The tunnel** took 37 seconds. The server gave the canoe back the speed it had before each push, so it stopped after every stroke. It
  takes nine now, hand over hand, with the hands on the walls. The duck ends with the roof.
- **The dock and the raft:** the canoe lies within reach, all of it can be clicked, and whoever gets out beside the raft stands on it.
- **The front door** is a block wide between two handrails, and draws whoever swims for it to its middle.
- **The pool's pull and the hose's** are part of the diver's own movement (`client/LakePulls.java`). The server had set both speeds four
  times a second in place of the diver's own.
- **Tess** comes down with her reader, waits beside the step, finds her way to every room (`labyrinth/LakeHouseWays.java`), goes up when the
  lamps come on, wakes beside them and rides home. She had stopped in the hall.
- **The flashlight** lights what is round the swimmer. It still dies in the lounge; shaken out in the air, it comes back on.
- **A friend in Tess's place** is drawn as they stand or swim.

## The water

The game brightens its water the longer one is under it, to a blue brighter than anything down here. The third lake is a murky green under
the surface and all but black at the bottom, and closes in little by little on the way down. The pool under the house has a dim, warm water
of its own, and there is steam in the cedar room. With every lamp on, the rooms are clear from end to end (`client/LakeWater.java`). From
above, the first lake is clear over its sand and the third brown and green, and the one turns into the other in the dark under the drive
(`client/HouseWaters.java`).

## The shore

The banks were steps cut with a ruler, the boathouse was a bare shed and the raft a square of planks. The land rises and falls, with stones,
ferns and reeds along the water and woods thick enough to close it off (`labyrinth/LakeHouseShore.java`). The boathouse is a place that rents
canoes: a counter with the rental log beside it and the account on it, paddles, vests, a workbench, a canoe up on trestles. The House's way on
is the door in its side wall, past the counter; that bay of the wall has no window, or there would be nowhere for the door to go. The raft
floats on drums under a lantern, with a rope ladder down and a bedroll (`labyrinth/LakeHouseLanding.java`).

The house has a roof to be seen from above: shingles, thicker with silt toward the ridge, and windows in both slopes. The lamps show through
them once they are on, and that is what whoever leaves the lights on wakes to.

## The rooms

Every room is furnished as the room it is, with furniture drawn for it (`tools/draw_lake_house_rooms.py`): papered walls over a dark wainscot,
plaster ceilings, one rug to a room, and curtains that hang as they would in air.

- **Below:** a hall with its clock at three and a runner that goes on up the stair; a dining table laid for one more than came; a study with
  a desk before the window and books along one wall; a lounge with a racked pool table, a sofa and a fire; a kitchen with a range, a sink and
  two marble islands.
- **Above:** a dressing room of wardrobes, two bedrooms and a child's room.
- **In the eaves:** what a family carries up and forgets.
- **Behind the wardrobe:** chalk marks down the wall, one to a tread, each lower than the last. The line about them had always been there.

The chimney the raft is tied to comes up from the fire in the lounge. It was a floor and a room away from it.

A hand on any part of the pool table moves the ball, and both halves of a wardrobe open together. Everything in the house has a line of its
own; most pieces had shared one. A dry chair no longer stands in the dark as a block of blue glass: small beads of air on it are what tells.

## Tess's looks

Her swimsuit is one suit from every side. It had been a two-piece on her front alone, painted over a body that was a dark shirt from the
side and from behind, with dark shoulders on bare arms and a notch in the neckline to one side of the middle. Now the top has a round
neckline with one unbroken pale edge, its band and the bottoms go on round her, and her shoulders are as bare as her arms.

At the owner's wish she has a navel (a dark point with a softer one beside it), her freckles are even, two to a cheek, and her
collarbones show, faintly. It stays a plain swimsuit on somebody who is eighteen: nothing in this story is adapted for more than a first
date's nerves ([HOUSE_AT_THE_BOTTOM_OF_A_LAKE_DESIGN.md](HOUSE_AT_THE_BOTTOM_OF_A_LAKE_DESIGN.md)).

The same painter dresses the swimmer still in the pool (The Last Swimmer) and June Pell at the water, so their necklines are mended with
hers, and the swimmer's two pieces go all the way round as well. `tools/verify_character_art.py` refuses a swimsuit that is not the same
suit from every side. The record of Tess's sheet is `art/inventory/lake_tess_04830.json`.

## How it ends

"Every lamp comes on", says the line in the cedar room, and for the one who had waited there none did. The story began its count again at one,
and the lamps are shown whenever the count is a multiple of forty: it never was again. They come on now, down the passage, in every room and in
the windows of the roof (`LakeHouseCompletionTests#everyLampComesOnForWhoeverWaitedInTheCedarRoom`).

Whoever wakes on the raft is turned to what they are told of: the lit house below at dusk, or the east before the sun is up. Both had been a
bright midday.

## In worlds that stand already

The inside of the house, its roof and its lamps are laid again once nobody is within its walls. The dining table tells whether that has been
done (`LakeHouseInterior.renew`). Everything about how the canoe, the diver, Tess, the light and the water behave holds there at once. The
shore, the boathouse, the dock and the raft show in new worlds; in an old boathouse the account is still read on the floor where it lies.

The pieces of this story that can be cut at a stonecutter have grown from twenty-two fittings to ninety-seven, with the boathouse's gear beside
them, the rugs in three colors and the papered wall. The old ones are all still there.

## The cases

`LakeHouseTests` (31), `LakeHouseCompletionTests` (23) and `LakeHouseRoomsTests` (11). The last asks of every piece in the house that what is
made of two halves or of ends is whole, that a chair stands to its table, that what belongs against a wall has one behind it, that every
window has its curtains and every wall its paper, and that the flue goes up to the chimney. It also builds with the pieces at home: three
rugs in a row are one rug there too, and a wall has its wainscot below and its cornice under the ceiling. And it walks up to the way on.
And it asks for the water's color before a House is known to stand anywhere, which is what a client is told where none does.

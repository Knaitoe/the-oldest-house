# The old man's cabin (0.4.832)

The old man lives in a copy of the first room a reader ever slept in: sixteen blocks square and twenty-four high, taken round the bed on that
first night ([the design](DESIGN_DOCUMENT.md)). Until now it was laid as it had been cut out of the world, he was set down at one fixed spot
beside the bed, and his lamp at another. For a cottage on a meadow that came out right. For a room dug into a hill, a bedroom upstairs, a hut on a
beach, it did not: nobody could get in to him, or he stood inside a chest, his lamp hung in the rock or in the air, and round all of it was the
open sky.

## What a reader finds now

- **A way in, whatever they built.** From the porch there is always a way to him on foot, and out again. Where the home has a door on that side,
  they come in by it, and nothing of the home is touched. Where there is none, the way of least work is opened: through a wall sooner than a
  window, through a window sooner than anything that holds something or frames a portal, and never through a bed or a door. Where the home
  stands higher or lower than the porch there are boards to walk on, with a fence where one could fall.
- **Nowhere to be lost.** Whoever falls off an upper floor or into a pit there finds a ladder in it. A hole no ladder can stand in is boarded over.
- **He stands on a floor**, the one nearest the bed from which its pillow is seen, and out of the way of whoever comes in through a wall.
- **His lamp** is in the nearest wall that is seen from beside him; in the open it stands on a post. It spells his name for whoever can read it, as
  before.
- **The wood has only this shape**, as his letter says: the copy stands in a cabin of spruce planks and posts, shut all round and dark. A field
  with a bed in it lies under a roof now. While its ground is still coming in, a reader's own screen shows the dark there and not the sky.
- **The porch is his.** It has sides and a roof, a lantern at the end where the home begins, his chair, and beside it a stool with his letter on it
  and a tin cup, where the game's own lectern had stood; his coat and his shoes are over against them, and a rag rug lies between.
- **What was still that night stands still.** Sand, gravel and water had nothing under them where the copy ends, and a beach ran out into the void
  within a minute. A fire on a hearth burns on, and no other fire in a copied home catches anything.

## What he says

He has another name on every visit. He says it once a reader is near enough to be spoken to, and the visit counts from then on. Before this he was
asked for his name in the moment the reader arrived, when he was not there yet: from the second visit on he said nothing and kept the first name,
the visit never counted, and so the third part of his story could not be heard by anybody. What is typed to him stands in the chat before he
answers it.

## Worlds that have one already

A cabin laid by an earlier version is laid again once, as soon as its ground is there and nobody is in it. What he has told a reader stays told.

## In the code

`WayIn` finds the way of least work for a body between two cells and opens it. `OldMansRoom` builds the cabin and the porch, one piece a tick, and
puts him, his lamp, the ladders and the fences where they belong. `OnFoot` tells where somebody can get to on their own feet and from where they
get back; it is written for any place, not for this one alone. `LiteraryCopies` lays the copy, keeps it still and lays an older one again.

## The Mother's record

Going through every place for papers that can be carried off turned up one more end that was closed for good. The Mother leaves the House when
somebody brings her the record from the stand in her den, *Things kept*, with their head bowed. There was one of it. Whoever took it first and lost
it, or never came back, had closed that end for everybody. "Take Book" gives each reader a copy of their own now, one at a time; the record stays on
its stand, and a stand that has lost it has it again ([the Mother](MOTHER.md)).

## Two pictures drawn out into streaks

The tops of the four rugs in Bly's manor showed a single row of their picture, drawn out from edge to edge. That was a slip of 0.4.827, which had
given them their borders. They show their pattern again, and so does the rug on the old man's porch. The top of the tall refrigerator at Devil's Rock
had the same fault. `tools/verify_textures.py` looks for it now on every side of every model.

## A world that would not close

Laying sixty of these homes at once for a test brought up something in the game itself. Closing a world, it goes round until no chunk has work
left, and gives each round a millisecond from its beginning. It first looks at every chunk that is to go; the ones still being made get on only in
what is left of that millisecond. With some twenty thousand of them the looking alone took longer, so nothing got on, and it went round for good
with "Saving world" on the screen. A slow machine gets there with fewer, and the House builds ahead of its readers, so there is often land in the
making when somebody leaves. What is being made has as long in each round now as the looking took (`TimeToCloseMixin`). The same server that had
stood still for as long as it was watched is closed in two seconds. `UnloadOnceMixin` had mended the other half of this in 0.4.826.

## Tests

`OldCabinTests` (literary): six kinds of homes and twenty-four built of whatever came to hand are laid, and in each somebody can walk in to him, see
him and his lamp, and walk out again; a cottage is come into by its own door and is otherwise as it was; no window is broken where there is wall
beside it, and no boards are laid over the floor of a home as high as the porch; sand, water and gravel stay where they were; whoever falls climbs
out, and does so on a ladder there; nothing burns but the hearth; one looks out nowhere; he has another name on each of three visits and says it;
he answers what has been said; an earlier version's cabin is laid again, and not while somebody is in it. `OpenBooksTests` has the Mother's record.

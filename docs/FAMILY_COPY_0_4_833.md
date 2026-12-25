# The family in the reader's home (0.4.833)

*We Used to Live Here* is told in a copy of the reader's own home ([the design](DESIGN_DOCUMENT.md)). On the first night they sleep at home after
they have been in the House, sixty-four blocks each way and forty-eight in height are taken round their bed; weeks later a door leads into that
copy, and a family lives in it who say that they always have. There are eight visits.

Until now the copy was laid the way it stood in the world, to the north of a gray walk that opened toward the south, and everything that happens in
it was measured off from the bed and the front door by fixed steps. Most homes do not stand like that. A reader came out behind their house or
before a hillside; the father stood on the roof or in a wall, the mother in the cellar's rock; the door nobody built was out in the fields. For
this version twenty-three homes were built to try it in at first, thirteen of different kinds and ten of whatever came to hand, and there was not
one of them in which all eight visits could be had on foot. Now there is none in which they cannot, nor among forty more.

## What a reader finds now

- **It is their own front door they come up to.** The home is turned so that one goes out by its front door toward the hall, and stands about ten
  steps before whoever comes in. The front door is the one the reader has gone through most. What lies behind them is left out; round the rest
  stand high gray walls that are lost in the haze, under a flat gray sky without sun or moon. It is always noon there.
- **Every room can be reached.** Homes have holes dug under them, ladders behind trapdoors, bedrooms one falls into. Where nobody gets to the bed,
  the kitchen or the front door on their own feet, the way of least work is opened or laid, with a rail where one could fall. Whoever falls into a
  pit finds a ladder in it. Everything else stands block for block as it was that night, and stands still: sand, water, redstone, animals.
- **The family is at home.** The father stands inside the front door, the mother by the crafting table or the furnace, the youngest by the bed, each
  on a floor and never on the furniture, and where whoever steps up to the thing sees them. They look at whoever comes near, and go back to their
  own things once they are gone. They change their places only while nobody looks. They are there as soon as the ground under them is, however long
  a busy server takes over the rest of it (0.4.834).
- **The photograph** of three people in front of a house hangs by the bed. It is that house.

## The eight visits

1. *The knock.* The front door is locked. The father answers through it, "What do you want? This is our house.", and lets the reader in for a quick
   look if they ask. The other doors are locked until then.
2. *The tour.* Each of them has something to show, the youngest the bedroom, the mother the kitchen, the father the front door, in whatever order
   the reader comes to them. What they are proud of is what the reader has changed at home since (below). A home nobody ever cooked in has its own
   line.
3. *The extra door.* There is a door in one of the walls indoors that the reader never built. It is locked. If they knock, it knocks back. From
   outside there is something gray against the house at that place, shut on every side.
4. *Dinner.* They eat round the crafting table. The reader is asked to eat with them. Whoever would rather not is shown out: it grows dark, and they
   stand before their own shut front door.
5. *The youngest goes missing.* The other two are at the table still. Her giggling leads to the extra door, which stands open now, and down the gray
   stair behind it. She is on the landing. The door at the foot of it does not open.
6. *A different family.* They have other faces and one child more, and so has the photograph. "Can we help you? We have lived here a long time."
7. *The heirloom.* A copy of the weapon the reader has used most hangs in a frame by the table, the one thing there that comes off the wall.
8. *Asked to leave.* They look at the reader from across the room. After a while the father asks them to go, and asks again. Whoever stays is
   thanked for minding the place, the light goes, and they are in the gray hall.

The paper that opens the story lies in a mailbox beside the hall's mouth now, where a lectern had stood.

## What they are proud of (0.4.834)

The copy is weeks old by the time a reader comes to it, and at home things have moved on. On the second visit each of the three looks round the
room they stand in, as it was that night and as it is now in the reader's own world, and shows them what is not there any more. "We are proud of
that window. We would never take it out." They stand turned to it before the reader comes up to them, and look over at it as they tell of it.

- What they look for, and in this order: a window that was taken out, a wall that was opened or had a window put in it, a door, a thing that stood
  there (a bed, a chest, a table, a shelf), and last a place that had nothing in it and has something now. The father names his own front door before
  all of that if there is another in its place.
- Only what one sees from where they stand, and what none of the others stands nearer to. Two of them never show the same.
- A carpet, a hole one block high in a wall, a hill or a tree out in the open are not worth a word.
- Where nothing has changed they say so: "We are proud of the old kitchen. We have not changed it."
- Whoever leaves in the middle of the tour and comes again is shown the rest, as it is at home by then.

The reader's own world is only looked at, from a few chunks round the three rooms, once a visit (`FamilyPride`).

## The light behind the door

In some homes the gray stair was lit as by day, and in others the lamp at its foot gave no light, for as long as a reader stayed. A client puts the
blocks of a chunk in place at once and their light a little later, so much of it a frame. What is built meanwhile is lit when it is built, and
then the light that had been waiting, which knows nothing of it, is laid over that. In the House's own dimensions a client now looks once more at
whatever changed while light was waiting (`LateLight`), in this story and in every other in which something is laid as a reader comes in.

## Worlds that have one already

A copy laid by an earlier version is swept away and laid again once, as soon as its ground is there and nobody is in it. What a reader has been
through there stays as it was. What lay about in it lies in the hall, and whoever left the game inside it comes back in the hall.

## In the code

`FamilyPlan` works the whole copy out on `Paper` before a block of it is laid, on a thread of its own: which door is the front door (`FrontDoor`),
how the home is turned, the walls round it and the hall, the ways to its rooms (`WayIn`), ladders and rails (`Footing`), where the family stands,
where the photograph and the weapon hang, and where the extra door goes. What the visits need to know of it is kept with the copy (`FamilyHouse`).
`LiteraryCopies` lays it, keeps it still and lays an older one again. `FamilyVisits` is what happens there. The gray sky and the haze are in
`FamilyHouseClient`. `WayIn`, `Footing` and `OnFoot` came from the old man's cabin ([0.4.832](OLD_CABIN_0_4_832.md)) and serve both. The mailbox is a
kind of `ReadingStandBlock` (`tools/draw_reading_stands.py`), the two photographs are drawn by `tools/draw_family_photographs.py`.

The extra door is put where the home loses least by the stair behind it: in a wall indoors, behind a door of theirs if they have one, with earth
behind it if there is any, not toward whoever comes in, and never through what holds something or what somebody works at.

## Tests

`FamilyCopyTests` (literary) lays fourteen kinds of homes, a cottage, a bedroom upstairs, a front door at the back, a mine, an island, a tower, a room
with nothing in it, a long house, two wings, a bed in a meadow, a house up a flight of steps, one on a cliff, one full of chests and one with a porch
against a hill, and twenty-seven built by chance. The front door is what one comes up to; the family is where one meets them; whoever comes near is
looked at; all eight visits are had on foot; the copy is the home block for block, whichever way it faced; whoever falls climbs out; what stood still
stands still; the extra door is where there was only wall, indoors, and nobody walks round it; what they are proud of is what has changed at home, in
eleven homes laid in a reader's own world with something else done to each; it is always noon; an earlier version's copy is laid
again, and whoever had left the game in it comes back in the hall; and nobody waits for the far corners of their ground. `LateLightTests` has the light of a chunk wait while a pit in it is covered and a
lamp hung there.

# To the top of the stair (0.4.850)

[The last version](ON_FOOT_0_4_849.md) asked whether a body that walks, jumps and climbs can come to what a story needs. It left out what a story only builds while it is
being played, it took a ladder at its word for where it leads, it began a step or two inside the door, and nobody had asked whether a hand gets to the people one is meant to
speak to. Something was wrong in all four.

## The Winchester house

Nobody could finish [the Winchester house](OWNER_NOTES_0_4_201.md) since it was rebuilt in 0.4.201. The upper ledger is in its last room, and the way there is a stair of
seven flights that runs into the ceiling, until the carpenters cut a hatch over it. They cut it over the second and the third of its last steps. The first stayed covered,
and there everybody stopped with their head against the edge of the floor above, upright, jumping or stooped. The opening reaches over all three now.

At the foot of the same stair the first step stood right behind the doorway with the brass thirteen, half a block up, with the lintel close over it. One got in stooped and
not upright. The stair begins a step farther in now.

The tests had known every tread of that stair, and had stood a body on each. How one gets from one to the next had not been asked.

## The cave of the preserved dead

Nobody had come into [the cave](CAVE_AND_SHALLOWS_0_4_12.md) by its door since it was made in 0.4.12. The rock of its front wall ran on across the opening, so the door
opened on stone, and all one could do was go back. The canoe at its far end, the phone that Phone in the Canoe leaves in it, and what comes of opening Drowned Town's church
roof were behind that stone. The tests had always set their readers down on the causeway, and so does the command that takes somebody straight to a place.

The rule that asks of every place whether a body gets in from its door had been blind to it. It began its walk before the door, but on the first two cells inside as well.
It begins at the door alone now, and the cave is the only place it found shut.

## Ladders

- **The elk's yacht.** The two ladders up from its lower deck ended a block under the deck they lead up to. They go on through the opening now.
- **Borrasca, the last night.** An open trapdoor is climbed like the ladder under it, but only where both hang on the same side, and the hatch under the depot hung on the
  other. It hangs on the ladder's side now.

One did get out of all three: at the top, turn to the wall the ladder hangs on, get both feet on its edge, and jump. But nothing says so, and aboard the yacht there is
somebody coming up behind. Now whoever holds on forward comes out at the top, whichever way they turn there.

The ladder on the low iron tank in the depot's yard looks too short as well. It is not: whoever climbs it steps out on the lid.

## The clerk behind her window

The night coach in [Until Evening](UNTIL_EVENING_0_4_792.md) stops once, at a kiosk. The clerk stands there behind a whole pane of glass, and the game takes a hand held out
toward her for one on the pane. The goods on the counter could be bought. What she answers about Lowry, the road and the buses nobody had heard. A hand on the glass speaks
to her now, and it is she who turns her head for it.

## The Cat in its tree

In [The Sleeping King](SLEEPING_KING_0_4_646.md) the court of cards holds a reader in its dock, and one of the three ways out is to ask the Cat to go and be looked at
instead. In 0.4.685 a check had found the Cat's head hanging beside its tree on nothing, and it was given a place at the edge of the leaves, more than seven blocks over the
lawn. There nobody could reach it. The way of the bottle and the way of the cards were open all the while. The head is at the tip of a low bough now, where it is seen from
the road and spoken to from the grass.

## A body that climbs and swims as a player does

The walking body of the building rules (`labyrinth/OnFoot`) had stood up over the last rung of a ladder as if there were another, and had come out of water and off a rope
over an edge a whole block up. It gets as far as the game lets a player get now: out of still water over three quarters of a block and not over a whole one, off a rope over
an eighth, and off a ladder's end as described above.

## Older worlds

The carpenters open the wall behind the brass thirteen and cut the hatch anew every night, and both faults lay there, so the Winchester house is right at once, and so is the
clerk's window. A yacht that stands already is given its two rungs while somebody is aboard, and the hatch under a depot that stands is turned on the last night, neither of
them while anybody is in the way. In a country that stands, the Cat's tree is given the bough while somebody is there, and the Cat comes down to it.
A cave that stands is opened as somebody comes to it.

## How it was tested

- `WinchesterTests#theWayUpIsWalkedUprightBeforeTheThirteenthStroke` rings the bell and goes the whole way to the last room with a body that moves as a player's does, while
  the carpenters build ahead of it, and is there before the thirteenth stroke.
- `IndianLakeLinkedTests#aReaderWalksInAtTheCavesDoorAndBackOut` lets the House build the cave, goes through a hall's door to it, walks in along the causeway and back out.
  `aCaveThatStandsIsOpenedForWhoeverComes` does the same with a cave from before.
- `HatchTests`: `bothOfTheYachtsLaddersLeadOutOnItsDeck`, `aYachtFromBeforeThenIsGivenItsTopRungs`, and `BorrascaTests#whoeverGoesDownUnderTheDepotGetsUpAgain`, which climbs
  the tank as well. The game itself moves the player up these ladders, with forward held and nothing else.
- `HatchTests#outOfWaterAndUpARopeOrALadderTheWalkingBodyComesAsFarAsTheGames` lets the game move a player at 48 edges and asks the walking body about each of them. It had
  been wrong about 25.
- `UntilEveningBusTests#theClerkIsSpokenToThroughTheGlass` stands before each of the three things on the counter, looks the clerk in the eye, and lets the game say what is
  pointed at. `nobodyElseTurnsForTheClerksLine` has the driver standing by.
- `KingTests#theCatInItsTreeCanBeSpokenTo` walks from the road to the tree, asks from how many spots there the Cat's face can be pointed at within a player's reach, and speaks
  to it from one. `aCountryBuiltBeforeHasItsCatBroughtDown` counts them in a country from before.

Each of these failed before the mend it is for.

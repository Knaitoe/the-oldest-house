# To the top of the stair (0.4.850)

[The last version](ON_FOOT_0_4_849.md) asked whether a body that walks, jumps and climbs can come to what a story needs. It left out what a story only builds while it is
being played, and it took a ladder at its word for where it leads. Something was wrong in both.

## The Winchester house

Nobody could finish [the Winchester house](OWNER_NOTES_0_4_201.md) since it was rebuilt in 0.4.201. The upper ledger is in its last room, and the way there is a stair of
seven flights that runs into the ceiling, until the carpenters cut a hatch over it. They cut it over the second and the third of its last steps. The first stayed covered,
and there everybody stopped with their head against the edge of the floor above, upright, jumping or stooped. The opening reaches over all three now.

At the foot of the same stair the first step stood right behind the doorway with the brass thirteen, half a block up, with the lintel close over it. One got in stooped and
not upright. The stair begins a step farther in now.

The tests had known every tread of that stair, and had stood a body on each. How one gets from one to the next had not been asked.

## Ladders

- **The elk's yacht.** Both of its ladders ended a block under the deck they lead up to. They go on through the opening now.
- **Borrasca, the last night.** An open trapdoor is climbed like the ladder under it, but only where both hang on the same side, and the hatch under the depot hung on the
  other. It hangs on the ladder's side now.
- **The tank in the depot's yard.** Its ladder ended half a block below the lid. There is a neck on the lid now, and the ladder goes up to it.

One did get off all of these: at the top, turn to the wall the ladder hangs on, get both feet on its edge, and jump. But nothing says so, and aboard the yacht there is
somebody coming up behind. Now whoever holds on forward comes out at the top, whichever way they turn there.

## The clerk behind her window

The night coach in [Until Evening](UNTIL_EVENING_0_4_792.md) stops once, at a kiosk. The clerk stands there behind a whole pane of glass, and the game takes a hand held out
toward her for one on the pane. The goods on the counter could be bought. What she answers about Lowry, the road and the buses nobody had heard. A hand on the glass speaks
to her now.

## A body that climbs and swims as a player does

The walking body of the building rules (`labyrinth/OnFoot`) had stood up over the last rung of a ladder as if there were another, and had come out of water and off a rope
over an edge a whole block up. It gets as far as the game lets a player get now: out of still water over three quarters of a block and not over a whole one, off a rope over
an eighth, and off a ladder's end as described above.

## Older worlds

The carpenters build the stair anew every night, so the Winchester house is right at once, and so is the clerk's window. A yacht that stands already is given its two rungs while somebody is aboard, and
the hatch under a depot that stands is turned on the last night, neither of them while anybody is in the way. The tank's neck comes with a Borrasca that is built from now on.

## How it was tested

- `WinchesterTests#theWayUpIsWalkedUprightBeforeTheThirteenthStroke` rings the bell and goes the whole way to the last room with a body that moves as a player's does, while
  the carpenters build ahead of it, and is there before the thirteenth stroke.
- `HatchTests`: `bothOfTheYachtsLaddersLeadOutOnItsDeck`, `aYachtFromBeforeThenIsGivenItsTopRungs`, and `BorrascaTests#whoeverGoesDownUnderTheDepotGetsUpAgain`. The game itself
  moves the player up these ladders, with forward held and nothing else.
- `HatchTests#outOfWaterAndUpARopeOrALadderTheWalkingBodyComesAsFarAsTheGames` lets the game move a player at 48 edges and asks the walking body about each of them. It had
  been wrong about 25.
- `UntilEveningBusTests#theClerkIsSpokenToThroughTheGlass` stands before each of the three things on the counter, looks the clerk in the eye, and lets the game say what is
  pointed at.

All six failed on the old code.

# Nobody left behind (0.4.852)

[The version before](FAR_DOORS_0_4_851.md) found halls whose pull or whose walls could hold somebody who had done nothing wrong. This one asks the same of the stories. What pushes, carries or
shuts there was gone through with a body that moves as a player's does, alone and with a friend. And one more thing was asked everywhere: somebody quits the game in the middle of a story, and
comes back to the very spot where they stood, while the story has gone on or begun anew.

## State Route 9

Once the flag is down [the cars crawl](STATE_ROUTE_0_4_333.md), and a bumper nudges whoever is before it along the lane. At its end the lanes leave through an arch in the hedge, and
there is no shoulder beside them there. Somebody nudged that far stood in the arch, and every car after that pushed them back into it: they were still there after six minutes of trying to walk out. The cars let go
of a reader a block before the hedge now.

## Adela's House

[The last door](THE_HOUSE_ON_THE_CORNER_0_4_408.md) shuts behind her, and it opens again only for whoever puts a hand on it from the corridor, on their own screen alone. Somebody close at her heels
as it shut was in the small room behind it, with no way out. They stand in front of it now, as everybody else does. And once the three days are over the door at the back of the front room stays shut.
Whoever had quit the game in the corridor and came back in the night of a later visit was behind that. They are in the front room now.

## The Last Swimmer

The attendant's card says never to put the cover on with anyone in the water, and [the pool's page](LAST_SWIMMER_0_4_227.md) says that nothing in it can hurt. With a friend in the pool it could.
The cover is hauled from the deck, and whoever was swimming when the last of it went on was under it from wall to wall, with no air. Friends have closed one pool together only since 0.4.830; until then
everybody had a pool of their own. The last haul waits now while a reader is in the water. The attendant asks them out, and whoever pulls is told who is still in there. It does not wait for good:
after ten seconds the cover goes on, and whoever is under it comes up at its edge.

## The List

On the first night [the door of the seed house](THE_LIST_0_4_706.md) shuts on the one Deek picked, and on nobody else: with a friend in there as well it stays open, and he says one at a time. He looked only
before it began to roll, though. A friend who slipped in as it began to roll was shut in with the other. The night takes the one it is for away from there, and nothing else in town ever opens that door again.
The doorway counts as inside now, and whoever is behind the shut door without being picked is set out in front of it. A friend who would not come out could also keep the night from going on for everybody.
He waits for them for ten seconds now, and then the door shuts all the same.

## The Last Crossing

Whoever goes into [the river](LAST_CROSSING_0_4_351.md) is carried along the wall and set down on the station's landing. On the last morning, with everybody across, that is the wrong side: the station is empty, the
ferry stays where it is, and the way on is on the far bank. From then on the current carries them in under the far bank. Nobody was caught, for one could swim across, but nothing said so.

## Feet Up

In [the house where the floor counts](FEET_UP_0_4_200.md) a reader may sit down on the chair they stand on. Getting up set them on the floor beside it, as everywhere else, and here that is a touch. All
57 seats along the way did that, in both houses. Whoever gets up while the game is on stands on the seat now.

## A mark on the wall, a string on the floor

Chalk and string [go with a reader everywhere](EXPLORATION_0_4_8.md), into the stories as well, and neither is meant to be in anybody's way. But nobody can take up a string, and a chalk mark only comes off
under the hand of whoever drew it. One on the tissue in *The Unbuttoned Basement* kept everybody else's cleaver off it. One on the loose floorboard in *The Tell-Tale Heart*, or a string run over it, kept the axe
off the board. A hand on a string, or on somebody else's mark, is a hand on what is under it now. So is a blow, and from anything that can be cut or broken the first one takes the mark off. Once the board is up,
nothing that was drawn on it or strung over it is left in the air.

## Looked at and left

- **The upper pass of [the Black City](THE_BLACK_CITY_0_4_409.md)** pushes readers back down for half of every five seconds, and somebody who only holds the forward key takes over a minute to get across, or more than two.
  That is what its page wants. Stooping halves the push, and from nook to nook it took 40 seconds.
- **The wind along the Rainward Fence, the draft in the hall of the Line, the ditch in flood, the storm field, the windbreak and Truant's lantern yard** carry nobody to where they cannot get back from.

## Older worlds

All of it goes by the new rules at once, in places that were already standing as well. Nothing is built or laid anew.

## How it was tested

Every case below failed on the code before it.

- `StateRouteTests#theCrawlLetsGoOfWhoeverItBringsToTheHedge` lets the crawl push a reader along a lane to the hedge and has them walk out of it, on both sides of the road.
- `CornerTests#whoeverFollowsHerInIsInFrontOfTheLastDoorWhenItShuts` follows her through the last door, and `#whoeverComesBackIntoTheGameInTheCorridorAtNightCanLeave` quits in the corridor and comes back in the night.
- `LastSwimmerTests#theLastHaulWaitsForWhoeverIsInTheWater` closes the pool over a friend who stays in it.
- `TheListTests#theSeedHousesDoorShutsNobodyInBehindTheOneItIsFor` slips a friend in at the last moment, and then has one stay in there.
- `LastCrossingTests#aReaderOnTheirOwnTakesTheFerry` goes into the river once the crossing is over.
- `FeetUpTests#whoeverGetsUpWhileTheGameIsOnStandsOnTheSeat` sits down on every seat along the way and gets up again.
- `StringAndChalkTests` has one reader draw on the loose board, or run a string over it, and another come with the axe. `UncannyTests#aMarkOnTheTissueComesOffUnderTheBlade` does it with the tissue and the cleaver.

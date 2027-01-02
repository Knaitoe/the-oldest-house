# Once it has come down (0.4.853)

Whoever gets out of the House alive [brings it down behind them](NOVEL_AND_COLLAPSE_0_4_23.md), for everybody in that world and for good. An operator who resets it takes it away as well, until the next
morning. This version asks what goes on then: with friends who are still somewhere in it, with whoever had quit the game there, and with the ground it stood on. And since the way out was gone through for
it, the last door on that way has been looked at too.

## A reader in a quiet room

[The quiet rooms](QUIET_ROOMS_ONE_AT_A_TIME_0_4_160.md) are found by where the House stands. With the House gone there was nothing left to find them by, and for a reader in the kitchen, the waiting room, the
bathroom or the porch that stopped the server at the moment when a friend got away. For whoever had quit the game in one of these it stopped each time they came back. They come out like everybody else now.
What the room had lent them goes back to its place first. A room they had not finished is theirs to go through again, should the House ever stand again.

## The Sphinx's dream

[It comes](SPHINX_DREAM_0_4_342.md) only to somebody the House is closed to, and the House's coming down is one way for it to be closed. But the place the dream is dreamed in was reckoned from the House as
well, and with the House gone there was no such place. Whoever had escaped never had the dream, and nobody else in that world had it from then on. Its place is reckoned now from where the House stood last.
Whoever is dreaming when the House goes dreams on, and wakes in their own bed.

## The blindfold

Whoever had the blindfold of [the clapping game](CLAP_AND_SEEK.md) on when the House went could not take it off anymore, not even after quitting and coming back. The round ends with the House now, and the
cloth comes off.

## The last rooms

- **The gate.** Opening the cell shuts [the gate](CHARGE_CELL_LAPS_FIRES_0_4_84.md) behind everybody who is in the chamber. If the reader whose fight it is quits the game, the fight rests until they are back, and
  nobody else can go on with it. A friend who was in there with them had no way out for all that time. While the fight rests, the gate gives now to whoever leans on it from inside.
- **The last door, for everybody else.** The wall that one reader's fight has broken stays broken, and others can come down through it. The last door opened under any hand like an ordinary door. It holds now
  while somebody is on the way to it. When nobody is, it lets whoever is there back to the hall they came from, and it ends nothing for them.
- **The floor of the dark.** Nobody climbs up again from the floor far below the last walkways. Somebody who came to lie there alive, and was not escaping, stayed there. They are back in the hall they came from now.
- **The last door's wall.** The door stood free in the dark between two pieces of plaster wall, with a block of nothing on either side of it, and one could walk around it. It stands in a wall now, with its casing, a
  piece of a room like those that come down overhead, and the light is before it and not over it.
- **The way down and the dark.** The House's places are carved out of real ground, and the last way out stood open to it. The dark had walls and a floor but nothing over it, the fall went down through bare rock, and
  the passage behind the broken wall had hardly any sides. Laid at sixteen places in ground like that of a player's world, the passage stood in the open country at thirteen of them, and at fifteen a cave, a lake or
  lava lay open over the dark. At one, water ran across the last walkway. All of it is shut on every side now, and what had run in is gone. The fallen lintel hangs between two posts that are left of its doorway; it
  had hung on nothing.

## The ground outside

When the House has come down, its lot is filled up to a level lawn. Whoever stood lower than that lawn on the grass outside, a friend who waited there or a dog, was buried in it and smothered. They come up
with the ground now. And whoever had quit the game down there, or on the open ground before the House was ever set down on it, came back inside the earth or inside a wall. For the first fifteen seconds after
somebody comes back [the House looks whether they stand in a wall](LEFT_BEHIND_0_4_852.md), and it does so on its lot as well now.

## Looked at and left

- In every story and every hall, 272 places, a reader quit the game, the House was taken away, and they came back, once while the server ran on and once after it had stopped. They come out in the open, and nothing
  else stops the server.
- Whoever escapes is set down on the House's front step, which is as high as the new lawn. They were never in its way.

## Older worlds

All of it goes by the new rules at once. Somebody who escaped long ago, and has met the Sphinx, can still have the dream. Where the way down to the last door was already laid, it is shut against the ground and
the door's wall goes up while somebody escapes, and not into whoever stands in its place.

## How it was tested

Every case below failed on the code before it.

- `HouseReadTests#everyQuietRoomLetsItsReaderGoWhenTheHouseGoes` takes the House away from a reader in each of the seven rooms, and from one who has quit there.
- `HouseReadTests#aRoomTheHouseWasTakenFromUnderIsLaidAnewForItsReader` sets the House down again and has them go back in.
- `SphinxDreamTests#theDreamStillComesOnceTheHouseHasComeDown` has one reader with the survey beside their bed before an escape, and another who finds it in a pocket afterward. `#whoeverDreamsGoesOnDreamingWhenAnotherBringsTheHouseDown`, `#whoeverDreamsGoesOnDreamingWhenAnOperatorResetsTheHouse`
  and `#whoeverDreamsGoesOnDreamingWithAHouseFromAnOlderLayout` take the House away in the middle of it.
- `PetsAndClapTests#theClothComesOffWhenTheHouseIsGone` does so in the middle of a round.
- `CollapseTests#whoeverIsShutInWithAFightThatRestsLeavesByTheGate` has the one whose fight it is quit, and a friend in the chamber lean on the gate.
- `CollapseTests#theLastDoorLetsOutWhoeverIsNotEscaping` has a friend at the last door before the one who escapes, and again after that one has fallen; and a third under the walkways.
- `CollapseTests#theLastDoorStandsInAWall` tries to walk around it on both sides, in a new House and in an older one.
- `CollapseTests#nothingOfTheGroundComesIntoTheLastWayOut` looks for every opening in it, in a new House and in an older one with a lake over the dark and a spring beside the fall.
  `#theLastWayOutIsShutWhateverSomebodysViewReaches` asks the same where nobody has come yet.
- `CollapseTests#nobodyIsBuriedWhereTheLotIsFilled` has readers, a dog, and some who have quit stand in the hollows of the lot while it is filled.
- A reader whom a case has just made does not count as one who has come back into the game anymore (`NativeTestPlayers`). Now and then the House had taken one out of the very spot the case was about.

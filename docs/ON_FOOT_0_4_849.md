# Every way on foot (0.4.849)

A test of a story puts its reader down where the next thing is to be done. Whether anybody gets there had only been asked where somebody had thought of it. Now it has
been asked of what the tests click on in 97 of the 111 stories: can a body that walks, steps up, jumps and climbs come to it from the door? For 83 spots the answer was no. Read one by one,
59 of them are as they should be: one crawls there, or rides, or the story opens the wall or carries its reader over, or a rope keeps people away on purpose. To 24, in
four stories, nobody could come at all. Reading the places around them turned up the rest of this page.

## Two stories that ended early, and repairs nobody could make

- **[The God of the Pitt](GOD_OF_THE_PITT_0_4_207.md)** ended at its second visit for whoever had come alone. On that visit a hand on the stone's track brings the round
  room down, and the reader has to be back on the ledge ahead of the collapse. The way back leads through the wind tunnel, which is a crouch high, to the hole they had
  crept in by, and on that side of the hole nobody was laid down on hands and knees again. The last two visits, which nobody can have come to on their own, were shut as
  well. On the third the chimney has three ropes: two of them hung too high to be reached from below, the first ended a block under the rim of its hole, nobody could
  creep from a rope into the squeeze beside its head, and in the last hole nothing hung at all. On the fourth the hatch to the moor opened, and the ladder ended under the
  open lid.
- **[The Polaroid Trail](POLAROID_TRAIL_0_4_204.md)** ended after its first visit. The scramble behind the grate goes up in steps two blocks high, but from each step to
  the next only one block is open. The reader was laid down from the second step on, and nobody got onto the first. The house next door, the cinema and the pines lay
  behind it. In the pines the last photograph is taken of somebody who stands in a trench two blocks deep and sheer on every side; it has a step out now.
- **[The Repair Visit](REPAIR_VISIT_0_4_807.md)** could be ended at the stopcock under the front step, and only there: nobody could make any of its four repairs, so
  nobody could keep mending. The plaster over the hall reached over the foot of the stair, a block and a half above the second tread, and nobody got upstairs. The first
  of the repairs is there, and the others wait for it.

## On hands and knees

Nine stories lay their reader down in the same way where something is too low to walk under. That happened in the world, but a player's own game stands them up again at
the end of every tick unless it is told otherwise, and only two of the nine told it. In the other seven, getting in under something was luck: whoever pressed against the
gap in the very tick the word came, got in. The seven are The God of the Pitt, The Polaroid Trail, [Mapping the Interior](MAPPING_INTERIOR_REWORK.md), [the child's
room](CHILD_ROOM_0_4_74.md), [the Dead Air Broadcast](DEAD_AIR_0_4_206.md), [the closing hall](CLOSING_HALL_0_4_209.md) and [the Kept](THE_KEPT_0_4_410.md). All nine tell
it now. Whoever is let go where there is no room to stand stays down until there is.

A player's own game does as it is told now, so a story must not say too much either. Three did, and would have had their reader flat in the open: in the room past the
closing hall's squeeze, all the way to the next door; on the grass beside the house next door on the trail; and on top of the child's bed, not only under it. One stands
there.

## Smaller things

- **Last Seen.** The first shelf of the A's stands in a corner of the archive behind the first shelf of the next wall, and Abril's folder was filed there. It is on the
  second one now, where one can stand before it, and that is where she is led at the end. A folder may go back on either shelf of its letter; the L's have two as well.
- **The List.** The rail of the water tower's catwalk stood on the tank's side of the walk, a block above the grating. The edge was open behind whoever went there, and at
  each corner the rail lay across the way, so that nobody could walk around the tank to Stace. The catwalk has its rail on the outside now, on all four sides and around
  the corners, and arms under it that carry it from the tank. Whoever is to jump off, which is what one of the tests in the den asks for, goes over it.
- **The Polaroid Trail.** The grate at the end of the pipe folds back against the wall. Its three leaves had each swung open in their own place, and two of them stood in
  the middle of the way.
- **The Whistlers in the Pines.** On the fourth night the reader came to inside the fire finder. They come to in front of it.
- **The Painted Interior.** The parlor's side wall had a hole at its foot, with bare earth behind it.

## Older worlds

A place that already stands is put right as soon as somebody is in it and the ground there is loaded: the ropes, the steps in the trenches, the grate, the Repair Visit's
stair, the parlor's wall and the catwalk. That holds as well for whoever saved the game in one of them and comes back to it there.

## How it was tested

`gametest/Afoot` moves a reader's body the way a player's game moves it, against the real shapes of the blocks: walking, stepping up, jumping, climbing, stooping,
falling, and flat only where the story lays it down or nothing else fits. It opens the doors a hand opens. It also notes the first place where a story has a reader flat
and does not tell their own game, or lets one up without room to stand; and in five of these stories every spot is asked whether the story lays its reader down in the
open. These cases failed on the old code:

- `PittTests`: `aReaderGetsOutAheadOfTheCollapseOnTheirOwnHandsAndKnees`, `theThirdVisitGoesDownBradsRopesAndHomeUpThem`, `whoeverLooksIntoTheFirstChimneyComesUpAgain`,
  `theFourthVisitGoesOverTheBridgesUpTheLadderAndOutOntoTheMoor`.
- `PolaroidTrailTests`: `theScrambleIsClimbedToTheCrawlspaceAndDownAgain`, `theWholeTrailIsGoneOnFootFromThePorchToTheAlbum`.
- `RepairVisitTests#everyRepairIsComeToOnFoot`.
- `LowWaysTests`: the ways under the house in Mapping the Interior, under the bed and up by the hatch in the child's room, under the tall one's arms in the Dead Air
  Broadcast, and under the wire in the Kept; and `ClosingHallTests#theChildrenGoFirstThroughTheSqueezeAndTheReaderAfterThem`, which goes through the squeeze now.
- `LastSeenTests`: `everyChildsShelfCanBeStoodBefore`, `theArchiveAndTheFirstOne`.
- `TheListTests`: `upTheTowerAndAroundItsTankInsideTheRail`, `lamesaAtMidnight`.
- `LookoutTests#theFourthNightLockingTheNorthTowerOpensTheHatchToTheFireLog`, `UncannyTests#theParlorsWallsHaveNoHoleInThem`.

The walking body of the building rules (`labyrinth/OnFoot`) climbs an open trapdoor over every ladder that allows it, not only over the game's own
(`LowWaysTests#aLadderOfAStorysOwnGoesOnThroughAnOpenTrapdoor`); in a home that is only planned yet, which is no world to be asked, over the game's own as before
(`aLadderInAPlannedHomeGoesOnThroughAnOpenTrapdoor`).

One thing beside it: the scripts that start a server and one or two games read the server's log, and the game begins a new log at midnight. A run that had passed was
called failed for it. They read what the server printed instead, from the first line on, and `tools/verify_live_logs.py` holds them to it.

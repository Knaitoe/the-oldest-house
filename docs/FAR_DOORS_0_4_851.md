# To the door at the far end (0.4.851)

[The last two versions](HATCHES_0_4_850.md) asked whether a body that moves as a player's does gets in at the door and to what a story needs. They left out the door at the
other end of a hall. The halls' own tests had set their readers down before it, or had pressed what stands in the way from a side one cannot come to. And they had gone
through once: nobody had asked what somebody finds who comes second, or who turns around halfway.

So every far door that is not joined to its entry as the hall is built was looked at again. Wherever there was a doubt it was gone to on foot, with a hand that presses only
what its owner is looking at.

## The Sphinx's shelf

[The way onward](SPHINX_0_4_338.md) lies along a corridor off the east end of the ledge, so that nobody has to answer her. The corridor is as high as a door, and a lantern
hung in the middle of it, in the upper of its two blocks. Whoever did not answer her could only go back. The lantern hangs in a notch in the corridor's roof now.

The low passage the shelf is entered by ends at a sill half a block high, and its roof ran on over the block before the sill. There is no stepping up without room
overhead, so one got in stooped and not upright. The roof ends a block earlier now, and the ledge's own lantern hangs farther in, where it is before nobody's face.

## The clockwork attics

The trains of both [attics](CLOCKWORK_ATTIC_0_4_362.md) let a ladder down from a loft with the far door in it, and a loft is two blocks high. Across the deep one, from
wall to wall between the hatch and the door, lay the last of the roof's beams, a block over the floor, with a lantern hung in the middle of it: whoever had run all three
trains climbed up and stood before a bar at the height of their eyes. The beams end where the loft begins now, as they do in the early attic. In both, the lantern hangs
beside the door and no longer in the way to it.

## The airing rooms

[The loose chair](AIRING_ROOMS_0_4_245.md) comes toward whoever pulls at it, and it does not go through a doorway. Somebody going back who drew it after them to the first
door left it standing on the far side of that doorway. From there it could only be drawn nearer, and nearer was the door, so the rooms were shut to everybody who came by
the way in after them, for good. Whoever stands in a doorway with the chair before them shoves it off now instead. In the second doorway it holds the door as before.

## Second Person

Iris's sleeve can be laid on the arm of [the resident's armchair](SECOND_PERSON_0_4_369.md), and taken back until they have found it. An empty hand on the armchair sits
down in it, and that was the hand the story was waiting for. It takes the sleeve from a hand on the sleeve itself now. And a thing of theirs set down on another no longer
stands on the air a block above it.

## Older worlds

What is done by hand is right at once: the chair, wherever it has been left, and the sleeve. In a shelf or an attic that stands, the roof is cut back, the beam goes and the
lanterns are hung where they hang now as soon as somebody is there, but none of them where somebody has their head. A lantern that a reader has hung in one of those places
themselves stays where it is.

## How it was tested

- `SphinxShelfTests#whoeverDoesNotAnswerHerWalksOnToTheFarDoorAndBack` and `whoeverAnswersHerWalksInOverTheSillAndRoundToTheFarDoor` go both ways through the shelf on foot
  and upright. `aShelfFromBeforeIsPutRightForWhoeverComesIn` does it in one from before, with a torch hung on the rock that goes.
- `ClockworkTests#whoeverClimbsToTheDeepAtticsLoftWalksStraightOnToItsDoor` and `whoeverClimbsToTheAtticsLoftWalksStraightOnToItsDoor` climb the ladder and walk on.
  `loftsFromBeforeAreClearedButNotIntoAnybodysFace` stands somebody where the lantern is to hang.
- `aLanternAReaderHangsWhereTheLedgeHadItsOwnStays` and `aLanternAReaderHangsWhereTheLoftsHadTheirsStays`, in the same two classes, hang one there by hand.
- `DraftRoomTests#aChairDrawnToTheFirstDoorIsShovedOffByWhoeverComesInAfter` has one reader draw the chair after them and go, and another come in by the door.
  `whoeverIsBeyondTheSecondDoorShovesTheChairOffAndComesBack` asks the same of the other door.
- `SecondPersonTests#irissSleeveIsTakenBackOffTheArmByAnEmptyHand` and `nothingOfTheirsIsSetDownOnTheAirOverAnother`.

Each of these failed before the mend it is for, the two about a reader's own lantern on a first form of it.

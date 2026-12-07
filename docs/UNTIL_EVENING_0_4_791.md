# Until Evening, the camp, part 3 (0.4.791)

The third of the ten parts of the camp (`docs/superpowers/specs/2026-12-07-until-evening-the-camp-design.md`, under "How it would be
built"):

> *"The dead. Carrying in the reader's camp by stage and leave. The other camps' deaths and carrying as scripted."*

The owner, December 7: *"show the npcs dying, starving, and being carried - either outside or to a back room by other npcs."* Part 2
drew the bodies and built the scene player that moves them. This part decides when the camp carries its dead, where to, and who does
it, and gives the other camps' dead the story keeps (Ruth, Gil and Ada) bodies of their own. The plan is
`docs/superpowers/plans/2026-12-07-until-evening-the-camp-part-3.md`.

Protocol 227: two new gestures, so a client and a server must both be 0.4.791.

## What a reader sees now

- **The morning carry.** Once a waking day, from day 2 to day 17, a quarter of a minute into the day, the camp carries its dead. Each
  of the six who lies dead in their seat is carried, the oldest death first. One who dies after the morning's carry stays slumped in
  their seat through that day and the evening, and is carried the next morning. Watched, the carry plays out; unwatched, it is simply
  done.
- **Where they go.** The boy always goes out to the cut. Walt always goes to the back room: he asked them to feed the boy with him. At
  stage 4 anyone goes to the back room. At stage 3, anyone who gave their leave goes there. Everyone else goes out to the cut.
- **Who carries.** The two strongest of the six who can, by the lower of their food and their warmth. The stronger is at the feet and
  leads. Anyone weak or better can carry. The dying cannot, and neither can Walt (he is sick) or the boy. One alone drags the body. With
  nobody able, the body stays in its seat, and the camp tries again the next morning.
- **The boy in his mother's arms.** Daniel is carried in Mrs. Tran's arms, held across them. If she is gone, Odile carries him; if both
  are gone, the strongest of the six who can.
- **A bearer who falls.** If a bearer begins to die during a carry, the carry ends at once: the body is in its place and the bearers are
  where they belong.
- **The night waits.** The camp does not bed down while a carry is under way or still owed that day. The evening's limit still ends the
  day.
- **Walt.** At the dawn into day 19 Walt has died in the night, and his body lies on the back room's floor.
- **Ruth.** At the dawn into day 10 Ruth is slumped dead in her seat among Gannett's. That morning a Gannett man takes her feet and Ada
  her head, and they carry her out through the front leaves and round the bend of the cut, past the six's last place. She lies there
  to the end, day 19 too.
- **Gil.** If Gil was beaten and nobody fed him, he is slumped dead in his seat at the dawn into day 14. That morning Cope and Dena of
  Corliss carry him round the end of Ashby's rows, down the wall and through the staff door, and lay him on the break room's floor by
  the lockers. Marnie and Lyle go after him with their arms out, as far as the doorway and no further. Then they go back to their
  seats.
- **Ada.** On day 17 Ada dies in the afternoon, sick, and sits slumped in her chair. Later Gannett's men carry her to the corner behind
  their rows. If the night comes first, she dies as it comes and lies in the corner by the dawn. Day 19 shows neither Gil nor Ada.
- **Anyone may carry anyone's dead.** The owner's word: a camp that overpowers another can claim its dead as food. Part 5 has Corliss
  do it.

## What part 3 adds for later parts

### Leave

`LowryCarry` keeps each of the six's leave: never said, given or refused. Walt gives his on day 17 as he says it. The asking is part 5's.
Saved with the stay as `Leaves`.

### Two new poses

| Gesture | What it is |
| --- | --- |
| `CRADLE` | Carrying a child across both arms, close in front, walking |
| `REACH` | Standing, both arms out after someone being taken |

The pose sheet (`-PlowryPoseSmoke`) draws both.

### The places of the other camps' dead

`LowryScenes` has two places only the other camps' dead go to: `BREAK`, the break room's floor, and `CORNER`, Gannett's corner. Ruth
lies at (-5.5, 0, -195.5) facing east, in the cut; Gil at (-23.5, 0, -167.5) facing east, by the lockers; Ada at (-13.5, 0, -159.5)
facing east, her head to the west wall. Each is slumped in their seat from their death until they are moved, then on the floor at their
place. Who has been moved is saved as `Moved`.

### Followers

A scene can have up to two followers, who walk after the body, reaching, a step apart behind its last bearer. Once the body's place is
nearer than their stop, they stand at their stop, reaching after it, and when the scene is done they go home with the bearers. Only Gil
has stops: two, short of the staff door.

## A stay saved before 0.4.791

A stay saved before this version has no `Leaves`, `CarriedDay` or `Moved`. Nobody has given leave, except Walt if he had said it. The
morning's carry is still to come, and none of the other camps' dead has been moved, except Ruth on day 19, which has no morning carry. A
body already laid stays where it is. A stay that never passed the night of day 17 has Ada dead, of sickness, on day 17.

## The values

| What | Where | Value |
| --- | --- | --- |
| The morning carry | `LowryCarry.CARRY_AT` | 300 ticks into the day |
| Ada dies | `LowryDeaths.ADA_DIES_AT` | 3600 ticks into day 17 |
| Ada carried | `LowryCarry.ADA_CARRY_AT` | 4200 ticks into day 17 |
| The boy held up | `LowryPeople.CRADLE_Y` | .75 |
| The boy in front of the one holding him | `LowryPeople.CRADLE_OUT` | .35 |
| Gil's followers' stops | `LowryScenes.stopsOf` | (-14.5, -168.2), (-14.5, -169.4) |

## Calls for part 4 and after

- `LowryCarry.where(who, stage, leave)` says where one of the six's bodies goes; `leave(base, who, value)` sets their leave.
- `LowryScenes.queue(run, kind, body, head, feet, to, followers)` queues any scene, with followers; `LowryScenes.cradle(base, body, by,
  to)` carries the boy in someone's arms.
- `LowryScenes.restOf(who)`, `moved(base, who)` and `scene(base, i)` for tests; `LowryHours.stage(base, n)` holds a stage until the
  next meal or dawn, and `LowryHours.dyingNow(base, who)` sets one of the six dying.

## Rulings

Calls made while building, each with what it costs if wrong:

- Release 0.4.791, not 0.4.790 as the plan had it: 0.4.790 is the hallway notes.
- Protocol 227: the baseline was already 226, and `CRADLE` and `REACH` are gestures a 0.4.790 client cannot draw. If wrong, an older
  client is refused.
- Only the boy is carried in someone's arms; an adult held so would not read.
- `where(base, who)` reads the stage as last worked out, without working it out again, so a test or a later part can set it. If wrong,
  a stage a quarter stale.
- The owner, overriding part 2: anyone able may carry anyone's dead. Part 2's guard that only the six carry the six is gone.
- Gil's way goes round the north end of Ashby's rows: the chairs stand between the room and the staff door. If wrong, a longer walk.
- Ruth's and Ada's seats are in Gannett's back row, two steps behind the front row, so they are lifted one step ahead, into the gap.
- "A Gannett man" who carries Ruth is the third of Gannett's crowd; the first is a woman in the passenger list's draft.
- Two bodies with the same two bearers are carried one after the other; with no bearer in common both carries run at once.
- A body whose carry is dropped (its bearers no longer able before it began) waits for the next morning.
- Ada is said to have died in the waking day, so the next morning's talk does not announce her death as if found.
- Task 3's code was written before its tests, after a break in the work; each test asserts what the plan names and ran green.

## How it is proved

`UntilEveningCarryTests` (21 tests): where a body goes by stage and leave; the strongest carry, the weak still count, the dying never;
the boy by his mother, then Odile, then the strongest; Walt's leave given and kept; the dead carried in the morning, unwatched, out to
the cut; a death in the day waiting for the next morning; stage 4 to the back room; the boy in his mother's arms; one alone dragging;
nobody to carry, then carried once someone is able; two bodies one morning, one after the other; a bearer dying ending the carry; the
night waiting for a carry; Walt on the back room's floor at day 19; Ruth carried out, watched and unwatched, and still there on day 14;
the other camps' places clear; an old stay carrying on; Gil through the staff door with Marnie and Lyle reaching after him and stopping
short; Ada dying in the afternoon and carried to the corner; Ada before the night. `UntilEveningSceneTests.everyPoseIsItsOwn` covers the
two new poses, and `aChildIsCarriedInArms` the cradle.

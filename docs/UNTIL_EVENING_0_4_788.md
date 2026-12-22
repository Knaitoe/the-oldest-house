# Until Evening, the camp, part 1 (0.4.788)

The first of the ten parts of the camp (`docs/superpowers/specs/2026-12-07-until-evening-the-camp-design.md`, under "How it would be
built"):

> *"The camp's state and the keeper: food and warmth through the day; how they are, and the paintings by state; the fire burning down;
> the count, and the ration set by the reader; deaths at any hour, with the body left where it falls."*

The owner, December 7: *"make sure the player realizes it's their responsibility to keep their 'tribe' warm and fed."* The reader's
camp of six (Walt, Odile, Benny, Ro, Mrs. Tran and Daniel) is now simulated through the day, not only at the dawn. From day 4 the
morning's ration is the reader's to set. The plan is `docs/superpowers/plans/2026-12-07-until-evening-the-camp-part-1.md`.

Protocol 224 adds two messages: the ration panel to the reader (`lowry_ration`) and the shares they set back to the server
(`lowry_ration_set`). A client and a server must both be 0.4.788.

## The hours

The day is cut in four quarters of 1,800 ticks (`LowryHours`). Food, 0 to 20, falls two a day, a quarter of the fall each quarter,
rounded so the quarters add to the day: one at the second quarter and one at the fourth. The days the board skips (3, 5, 6, 8, 9,
11 to 13, 15, 16 and 18) are passed over at the dawn, each quarter of each of them stepped in turn. The six eat at midday from their
laps, as before; what was set out and not eaten is eaten at the dawn.

How each of them is comes from the lower of food and warmth (`LowryCamp.state`):

| How | The lower of the two |
| --- | --- |
| well | above 12 |
| hungry, or cold | 7 to 12 |
| weak | 3 to 6 |
| failing | 1 to 2 |
| dying | 0 |

Benny and Walt are held at 1, at every step and every dawn: Benny never dies, and Walt's death is the story's. Ro was held there with
them until 0.4.826; he can starve or freeze like the rest now.

## The bodies

Death comes at any hour, not only at the dawn. One of the six who reaches nothing says their last words where they sit, and 60 ticks
on they are still, of whichever gave out first, hunger or cold, whatever reaches them in those ticks; past eating, they take nothing
from their lap. One still in their last words when the night comes is still as it comes, on the day they spoke:

- Odile: *"Give it to the boy. Whatever I had."*
- Ro: *"Don't let them have my coat."*
- Mrs. Tran: *"Daniel. Daniel, come here."*
- Daniel: *"I'm cold, Mama."*

Walt and Benny have none. The body stays where it fell, slumped in its seat, until part 3 carries it.
A reader who talks to it is told *"Name doesn't move."* A death the room heard in the waking day is not said again the next morning.
Daniel's morning line is now *"Daniel went in the night. He's still in his chair."*

## The fire

Warmth, 0 to 20, is full until the power goes, the night after day 14. Then the camp's bin is lit with the slats, five slats of two
quarters each. Each quarter with the power off the fire burns down a quarter: lit (light 14) while it has more than two quarters
left, embers (light 6, smoke, now and then a small flame) at one or two, and out at none. Each thing burned in it adds two quarters
and lights it again. Each quarter, the six's warmth rises four by a lit fire and falls four away from one. Each thing burned also
warms each of the living six's regard for the reader by one.

The other camps' bins are lit from day 17 until day 19, as before. The old cold at the dawn of day 19 is gone: the cold is now the
fire going out.

## The paintings

The six's paintings follow how they are, not the day. Well, they are drawn as themselves; hungry or cold, thinner; weak or worse,
thin. A fed camp on day 17 looks better than a starved one on day 10.

## The camp's stage

At the midday meal and at each dawn the camp's stage is worked out, 0 to 4 (`LowryCamp.stage`): how hungry and cold the living are on
average (0 above 12, 1 above 9, 2 above 6, 3 above 3, else 4), one lower while the box holds a thing for each of them, and held
between two below the day's highest and the day's highest (0 on days 1 and 2, 1 on day 4, 2 on day 7, 3 on day 10, 4 from day 14).
Nothing acts on it yet; parts 4 and 5 do.

## Regard

Each of the six holds each reader apart, -10 to 10 (`LowryRegard`): +2 for food given into their hand, +1 for each thing burned, -3
for food taken from their lap, and in a ration -1 left short (one below the even share, or nothing while others are given
something) or +1 given more (one above). Nothing acts on it yet; later parts do.

## The count

From day 2, 600 ticks into any waking day, Odile gives the count to the reader in the waiting room nearest her, if she is living and
awake, once (a day 2 the readers sleep through is not the end of it):

> *"I can't keep it. I'll give it all to the boy, I know I will. You do it."*

The count is a sheet off the back of the route map, folded once. Opened, it reads as things stand in the copy the reader is in:
whose hand it is in (*"In Odile's hand."*, or *"In Odile's hand to day 10. In yours after."* once she is gone), a line for each of
the six with a word (fine, hungry, cold, weak, bad) or *"gone, day N"*, a line for each reader on the roll by their own hunger, and
*"In the box: N."* It is lent like everything of the terminal's, but it alone can be set down and picked up by another reader. A
lost count is not replaced.

## The ration

From day 4 to day 17 the box is not shared out at the dawn. Each reader there to be fed is told *"The box is to be shared out. Odile
will do it if nobody does."* (once Odile is gone, *"The box is to be shared out. If nobody does it, the hungriest will help
themselves."*).

While the morning's ration is still to be set, a hand on the camp's box opens the ration instead of the box: a sheet with a row for
each of the living six, in cast order, and each reader there to be fed, each with how they are, a minus, their share and a
plus. The shares start even, two things each on days 4 and 7 and one after, while the box lasts. Under them: *"In the box: X. Set
out: Y."*, and Y cannot go over X. *"Set it out"* sets it; *"Not now"* or Escape closes it, and the box shows it again until somebody
sets it.

Set, each of the six's share is put in their lap (Odile's in Walt's while she lives, as she would have it) and each reader's in their
hands (*"Your share has been left beside you."*). Each of the six takes it as it was given. The first reader to set it sets it; any
later set, or one for a day gone, is told *"The shares are already out."* A set the box or the room cannot match (more than the box
holds, a share below nothing, one person twice, someone not there or at Rudd's table) is refused whole: *"That isn't what's in the
box."*

If nobody has set it a sixth of the way into the day (1,200 ticks), or by the night if that comes first, Odile sets it out as she
always has: Daniel, Mrs. Tran, Walt, the readers, Benny, Ro, and her own in Walt's lap (*"Odile has left your share beside you."*).
Without her, the hungriest of the six take what there is, one thing each in turn, hungriest first, and the readers get nothing. A
morning owed for a theft at another camp's box still goes at the dawn, and nothing is set out.

A reader at Rudd's table has no row and no share, as before.

## A stay saved before 0.4.788

A stay saved before this version has none of the camp's keys. It comes back with the six's warmth full, no fire lit, no bodies, its
day counted as stepped, and no second ration on a morning the old dawn already set out.

## The values

| What | Where | Value |
| --- | --- | --- |
| Food and warmth | `LowryCamp.MAX` | 0 to 20 |
| A day's fall of food | `LowryCamp.DAY_FALL` | 2 |
| Quarters of a day | `LowryCamp.QUARTERS`, `LowryHours.QUARTER` | 4, of 1,800 ticks |
| Warmth by a lit fire, away from one | `LowryCamp.WARM_UP`, `COLD_FALL` | +4, -4 a quarter |
| A thing burned | `LowryCamp.HEAT_PER` | 2 quarters |
| The slats the bin is lit with | `LowryFire.SLATS` | 5 |
| Last words to still | `LowryHours.STILL` | 60 ticks |
| Regard | `LowryCamp.REGARD`, `GIVEN`, `WARMED`, `ROBBED`, `SHORT`, `MORE` | -10 to 10; +2, +1, -3, -1, +1 |
| The count handed over | `LowryCount.AT` | day 2, 600 ticks in |
| The ration waits for a reader | `LowryRation.BY` | 1,200 ticks |

## What waits for later parts

- Part 2: the poses and the scene player (carry, kneel, shiver, lie dead) and the north washroom as the back room.
- Part 3: the dead carried out or to the back room; until then a body stays in its seat.
- Part 4: the camp stealing, and punishing by its stage.
- Part 5: leave, the dead without it, the living who refuse, and the cutting, cooking and eating.
- Part 6: hitting, breaking chairs for slats, and the snow.
- Part 7: the people coming to the reader as they get hungry and cold, and their words by how they are.
- Parts 8 to 10: cards, reading, the account and the rest.

## Rulings

Calls made while building, each with what it costs if wrong:

- A death in the waking day is left out of the next morning's line; the room heard it. If wrong, a death goes unremarked the next
  morning.
- A stay saved before 0.4.788 counts its day as stepped, since the old dawn charged the day's fall. If wrong, one day's fall is skipped
  on an old save.
- Daniel's morning line is now *"Daniel went in the night. He's still in his chair."*, as his body stays until part 3. If wrong, a
  line to change back.
- Moving the day (as a test does) starts the new day's quarters from the first.
- Benny, Walt and Ro are held at 1 at every dawn as well as at each step, since day 19's dawn steps nothing.
- The bin has three stages (cold, lit, embers).
- The old cold at day 19's dawn is removed; the cold is the fire going out.
- The test hook for the camp's stage works it out as it reads it.
- The count alone of the terminal's lent things can be set down and picked up by another reader. If wrong, a reader can leave it
  lying about, and it is not replaced.
- In a ration, a share of nothing while others are given something is left short, even when the even share is under one. If wrong, the
  six given nothing in a lean ration think worse of the setter.
- A ration nobody set is set out as the night comes as well as at a sixth of the day, so readers who lie down early do not take the
  six's day from them.
- The ration is set out before the midday meal, so a day passed over in a test sets out and then eats.
- A reader's share set by a reader is told without Odile's name, and so is the morning's word once she is gone.
- A spectating reader has no row and no share. Before, a spectating reader had a share.
- The panel's title has no day number, so the client does not load the server's stay.

## After the review

A review of the whole part found these, each fixed and proved by a test that failed first:

- A night that came before midday stepped the day's hours without the meal, so one of the six fed in their lap could starve before
  the dawn ate it. The night now steps the hours with the meal in its place among them, before the second quarter's fall.
- One fed in their last words died of cold, since the cause was read as they went still. It is now what gave out first, kept from
  the moment they reached nothing (saved with the stay), and the dying no longer eat.
- One in their last words as the night came was found in the morning, dated to the next day. They are now still as the night comes.
- The count was given only on day 2, so a day 2 slept through lost it. Odile now gives it on any waking day from day 2.
- A stay saved before 0.4.788, after the power went, came back with a cold bin. Its fire now comes back lit, full.
- The account said every death of the six was in the night. One in the waking day is now on its day: *"Odile starved on day 10."*;
  one found in the morning is still *"in the night before day N"*.
- A ration that set out nothing at all, from a box with something in it, left none of the six short. Each of them is now.

## How it is proved

`UntilEveningCampTests` (37 tests): the rules as plain arithmetic; the hours, the skipped days and deaths at any hour; the floors; an
old save and a forgotten copy; the fire burning down, the cold and the cold that kills; the paintings by how they are; the stage;
regard for each reader apart; the count handed over, what it says, and passing it from hand to hand; and the ration: the panel in
the morning, a reader's set, Odile's, the hungriest's, only the first set kept, a set the box cannot fill, and a reader at the table.
The tests that read the shares after a dawn now set the morning out first, as Odile would (`LowryRation.setOut`). Seven more prove the
review's fixes below, and the old-save test now takes the camp's keys out after the copy is let go, not before (letting it go saves
it).

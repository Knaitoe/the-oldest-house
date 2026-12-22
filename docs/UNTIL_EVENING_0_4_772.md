# Until Evening, part 3 (0.4.772)

The third of the eight parts of Until Evening (`docs/UNTIL_EVENING_PROPOSAL.md`, under "How it would be built"):

> *"Days and sleep; the board; the loudspeaker."*

Part 2 (`docs/UNTIL_EVENING_0_4_771.md`) gave Lowry Transfer its people on day 1 and day 2. In this part the days pass:

- the reader lies down across their camp's chairs, and the day ends once every reader in the copy has;
- if they don't lie down, the lights' hum drops, the room beds down, and the day ends on its own;
- in the dark the board turns to the next of its days, and the people go where that day puts them;
- the reader's own camp grows thinner;
- each reader wakes on their own chair;
- once a day the loudspeaker gives the storm's length, wrong each time and by more.

Hunger, the box and rations are part 4's. The story is still not dealt and adds no Witness source.

Layout is unchanged. Protocol 209 adds:

- three fields on the ride's payload (`LowryRidePayload`): the day, the evening, and when the loudspeaker spoke;
- two sounds, the loudspeaker's chime and the voice on it.

## The days

The board numbers the stay's days 1, 2, 4, 7, 10, 14, 17 and 19. The reader does not choose the jumps.

**A day's length.** A day is six minutes of somebody being in the copy (`UntilEvening.DAY_LENGTH`). Its clock starts when the bay doors
come down, and it stands still while the copy is empty. A stay let go from memory and brought back keeps how far into the day it was.

**Lying down.** A hand on the chairs lies the reader down across them, along the row, and the dark comes in.

- On day 1 anyone sits where they like, so any chair will do. From day 2 a reader lies only on their own camp's chairs. Anywhere
  else they are told whose chairs those are.
- Nobody lies down across somebody who is there.
- Lying across the chairs never counts toward passing the night for the whole world, and nothing wakes the reader but the stay or
  getting up.

**The day's end.** Once every reader in the copy has been lying down a moment, the night comes. A reader who gets up again is let
out of the dark and no longer counted. A reader who has logged out doesn't hold the day up; the camp goes on without them.

**The evening.** If the readers don't all lie down, the evening comes:

1. after six minutes, the lights' hum drops, quieter and lower;
2. everyone seated in the waiting room dozes in their chair;
3. two minutes later the day ends on its own, and whoever is still up is taken by the dark where they stand.

## The night, and the morning

The dark between days lasts four seconds (`UntilEvening.NIGHT`). Everything that changes between days changes then:

- the board turns to the next day;
- the people go where the new day puts them, all at once, while no reader can see;
- the reader's own camp grows thinner;
- the passenger who walks out on day 2 is gone by morning, if they had not gone yet.

Each reader then wakes across their own chair on the Ashby wall, one chair each by their place in the party. From day 2 nobody else
sits there. Lying there on waking is not lying down: to end the next day, a reader gets up and lies down again by hand.

From day 4 the room says nothing among itself yet, and Rudd's offer and Ada's warning are not made again: the later days' talk is
part 6's. Lying across the chairs, the House's own fade is the dark; the game's sleep overlay is not drawn, so the morning is light.

**Day 19** is part 7's. It has no evening and no night, and nobody lies down on it.

**A reader who comes back** after the camp has slept wakes across their own chair on the day the camp has reached, as if they had
slept through it. So does one who logs back in aboard a coach or on the bay while the bay doors are shut.

## Thinner

The six of the reader's own camp are drawn in three paintings each:

| Days | Look |
|---|---|
| 1 to 4 | as they came |
| 7 and 10 | thinner |
| 14 to 19 | thin |

The two new paintings come from each person's own face and cut. The skin is a little grayer, the jaw hollowed (Daniel's stays a
child's), and the build slighter and then thin (`tools/paint_character_skins.py`, `literary_lowry_*_thinner` and `*_thin`). A look
changes only at night or while nobody watches. Nobody else's look changes in this part. Part 4 may tie it to what each person is
given.

## The loudspeaker

Once a day, at a time of its own, the loudspeaker chimes and a voice comes through it. The words are lost in the horn; the reader
reads them as a caption from overhead, "The loudspeaker":

| Day | It says |
|---|---|
| 1 | "Attention, please. All departures are held for the weather. We expect the road to open by this evening. Please stay inside the terminal." |
| 2 | "Attention, please. The road is expected to open by tomorrow evening. Please stay inside the terminal." |
| 4 | "Attention, please. The road will be closed a few days. Please stay inside the terminal." |
| 7 | "Attention, please. It will be a few days more. Please stay inside the terminal." |
| 10 | "Attention, please. The road is now expected to be closed ten or twelve days. Please stay inside the terminal." |
| 14, 17 | nothing |

The last announcement, on day 19, is part 7's.

- It is heard in the building: the waiting room and the rooms off it, the office with the microphone among them. A reader out in the
  cut or aboard a coach does not hear it.
- Each reader who hears it keeps it in their journal under "Lowry Transfer, day N".
- With several readers it is said once for the copy, and each reader in the building hears it once.

## How it is proved

The tests are in `UntilEveningDaysTests`, in the Until Evening namespace:

- a reader lies across the chairs;
- not on another camp's chairs from day 2, and not across somebody sitting there;
- the day ends when everyone lies down;
- a reader who gets up is not counted;
- a woken reader must lie down again;
- the clock stops while nobody is there;
- day 19 has no night;
- the hum drops and the camp beds down;
- the day ends on its own;
- the loudspeaker speaks once a day, not in the cut, and not on day 14;
- their camp grows thinner;
- a reader who comes back wakes on their own chair.

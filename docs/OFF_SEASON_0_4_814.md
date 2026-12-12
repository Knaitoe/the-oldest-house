# Off Season (0.4.814)

The owner's note: "A haunting that results in the player sometimes watching themselves sleep from above." And: "it's just a few
seconds of the player watching themselves sleep." The sources are Maupassant's "The Horla" (something drinks the milk and water by the
bed at night, and feeds on the sleeper) and the spare bed in M. R. James's "Oh, Whistle, and I'll Come to You, My Lad" (a whistle found
by the sea calls something that makes use of the other bed's linen). The design is
docs/superpowers/specs/2026-12-12-off-season-design.md.

## What it is

- **The guesthouse.** A hallway door opens into the hall of a guesthouse by the sea, out of season (`GuestSite`, `OffSeason`). Mrs.
  Penrose stands in the hall. A diary is on one hall table: the source, kept by the last guest, Mr. Hollis. The bill goes on the other
  table at the end. A corridor leads to two guest rooms, A on the west and B on the east. Each room has:
  - the guest's bed under the window, and a spare bed beside it;
  - a nightstand with a lamp, and at first a glass of milk;
  - a chest of drawers with a bronze whistle under the drawer's paper lining;
  - a washstand;
  - a window over the sand and the sea.
- **When it is dealt.** From return depth 6 (`OffSeason.dealable`). It is a one-shot story.
- **More than one.** Two readers to a house, with a room each. Each reader has their own nights, glass, spare bed and whistle.

## A night

A reader who has been up for five seconds can lie down in their own bed. The dark comes in, and three seconds in, the night is
decided (`OffSeason.night`), in this order:

1. If the whistle has been blown in the house since the last night, it feeds.
2. Else, if the whistle is in the sea, it is a quiet night.
3. Else, if the spare bed is stripped, it is a quiet night: it has nowhere to lie.
4. Else, if a full glass of milk is on the nightstand, it drinks the milk instead. The reader wakes to an empty glass they did not
   drink.
5. Else it feeds.

- **The first feeding.** The reader wakes heavy: two hearts short until they leave the house. The spare bed's sheet is on the floor.
- **The second feeding.** The view from above. For five seconds the reader looks straight down from the ceiling at their own body
  asleep in the bed, with the thing in the crumpled linen kneeling on their chest. No interface is drawn. Then they are put out of the
  story (`VignetteGate.failed`) and carried back to the House. Their stay starts again from the beginning next time.
- **Called.** Blowing the whistle in the house calls it. While the reader is awake in their room, it sits on the edge of the spare
  bed. When they look straight at it for a moment, nobody is there.
- **The milk.** There is a glass on the first night. On later evenings, ask Mrs. Penrose (talk to her twice).
- **The spare bed.** Stripping it is one right click. It is made up again each morning: while the reader is out of the room, or, if
  they never leave, in the dark before the night is decided. A reader who strips an already-bare bed keeps it bare.
- **Waking someone.** A hand (right click) on a sleeping reader wakes them. Before their night is decided, it becomes a quiet night.
  In the view from above, it spares them: they wake in their bed, and that feeding is not counted.

## The end

The bill is left on the hall table, and it is the account:

- on the first morning after a quiet night with the whistle in the sea (`threw_the_whistle_into_the_sea`);
- otherwise on the third morning: `never_let_it_feed` if it never fed, or `saw_the_season_out`.

## Multiplayer

- The house is copied for every party of two (`SceneInstances` COPYABLE and PARTIES).
- Each reader has their own room and own record. The bill is shared once anyone in the house is finished.
- The view from above is sent only to the reader who is watching (`OffSeasonWatchPayload`). The other reader sees the sleeper and the
  thing on them, and can wake them.
- The guest beds never count towards passing a level's night (`NotYetSleepMixin`), so another sleeper cannot cut a night short.

## Tests

`OffSeasonTests`: the wiring and the night's order; the house built and a room to each reader; the milk; the first feeding and the view
from above; the whistle into the sea; the whistle blown; the spare bed stripped and remade; one reader waking the other; the third
morning. Also the shared sweeps (`GroupSweepTests`, `CastConductTests`, `TogetherConductTests`). The group sweep's party check now
counts only readers who fit in the first copy, since this is the first house for two.

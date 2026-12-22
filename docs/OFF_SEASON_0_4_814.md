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

## The evening

The owner, on a first build that ran three nights: "I'd shorten off season to a single night. Make the second presence obvious as the
user explores the room. Doors creaking behind them, footsteps, subtle things." And: "I'd keep the milk still."

While the reader is up in their room or the corridor, someone else is with them, always just behind (`OffSeason.haunt`). The first sign
comes three seconds after they come in, then one every seven seconds. Each waits until its source is behind the reader, so nothing ever
happens where they are looking. In this order, and round again:

1. Footsteps: three slow footfalls from the doorway towards the spare bed, or out into the corridor after them.
2. The glass of milk on the nightstand is knocked over: a knock, and the milk dripping off the edge onto the floor. This happens once.
3. The room's door swings shut behind them, or open again. It is a real door.
4. The spare bed creaks, as if someone had sat down on it.
5. Somebody is sitting on the edge of the spare bed. Turn round and nobody is there. It stays for five seconds at most.
6. Then footsteps, the door and the creak again, and round.

Only the reader whose room it is hears it. The door is that room's own.

## The night

There is one night. A reader who has been in the house for five seconds can lie down in their own bed. The dark comes in, and three
seconds in, the night is decided (`OffSeason.night`), in this order:

1. If the whistle from the drawer has been blown in the house, it feeds.
2. Else, if the whistle is in the sea, it is a quiet night.
3. Else, if the spare bed is stripped, it is a quiet night: it has nowhere to lie.
4. Else, if the glass of milk is still full on the nightstand, it drinks the milk instead. The reader wakes to an empty glass they did
   not drink.
5. Else it feeds.

- **The milk.** Mrs. Penrose puts a glass by every guest's bed, and something knocks it over: during the evening behind the reader's back,
  or, if they get into bed before that, in the dark as they lie down. The owner: "have something knock the glass over", so that a reader
  who does nothing watches themselves sleep. The milk only keeps it off if the reader notices and asks her for another (talk to her
  twice): "Knocked it over? Never mind, dear, it happens in that room." The second glass is not knocked over.
- **If it feeds.** The view from above. For five seconds the reader looks straight down from the ceiling at their own body asleep in
  the bed, with the thing in the crumpled linen kneeling on its chest. No interface is drawn. Then they are put out of the story
  (`VignetteGate.failed`) and carried back to the House. Their stay starts again from the beginning next time.
- **Called.** Blowing the whistle in the house calls it. While the reader is awake in their room, it sits on the edge of the spare bed.
  When they look straight at it for a moment, nobody is there. That night it feeds, whatever is on the nightstand.
- **Waking someone.** A hand on a sleeping reader wakes them, and so does a blow, on them or on the thing on their chest (0.4.826). Before
  their night is decided, it only drops the night. In the view from above, it spares them: they wake in their bed with the spare bed's
  sheet on the floor.

## The end

A quiet night ends it. In the morning the bill is on the hall table, and it is the account:

- `threw_the_whistle_into_the_sea` if the whistle is in the sea;
- `woken_in_time` if another reader shook them out of the view from above;
- `never_let_it_feed` otherwise.

## Multiplayer

- The house is copied for every party of two (`SceneInstances` COPYABLE and PARTIES).
- Each reader has their own room and own record. The bill is shared once anyone in the house is finished.
- The view from above is sent only to the reader who is watching (`HeldViewPayload`, shared with The Other Platform since 0.4.815). The other reader sees the sleeper and the
  thing on them, and can wake them.
- The guest beds never count towards passing a level's night (`NotYetSleepMixin`), so another sleeper cannot cut a night short.

## Tests

`OffSeasonTests`: the wiring and the night's order; the house built, with a door and a room to each reader; someone else in the room,
always behind; the milk; the view from above; the whistle into the sea; the whistle blown; the spare bed stripped; one reader waking
the other. Also the shared sweeps (`GroupSweepTests`, `CastConductTests`, `TogetherConductTests`). The group sweep's party check now
counts only readers who fit in the first copy, since this is the first house for two.

## 2026-12-15: review fixes

- A hand on a fitting or window with the whistle held no longer also blows it (the client falls through to item use).
- The room is chosen again on every arrival, so a room kept from an earlier stay never makes two readers share one.
- A shake before the night is decided now only drops the night (the reader is awake again and can lie down later). Only a shake in the
  view from above gives `woken_in_time`, and that outcome now ranks above the whistle in the sea.
- A sleeper can also be woken with a hand on the bed they lie in, or on the thing astride them. The other reader hears the bed creak while
  the view from above lasts, and gets a line if they are not in the room to see it.
- A reader can lie down after twenty seconds up in their own room (not five seconds anywhere in the house).
- A night in progress is dropped when the reader comes back in or logs back on.
- The morning lights the window; a stripped spare bed is found made up again. The hall's front wall is the house's own paper and boards.
  A little light along the water's edge.

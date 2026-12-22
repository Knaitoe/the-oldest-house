# The Other Platform (0.4.808)

The second of the three vignettes from the owner's list of December 7 (design:
[superpowers/specs/2026-12-07-three-vignettes-design.md](superpowers/specs/2026-12-07-three-vignettes-design.md)). The reader comes down
onto an empty underground platform. Across the line, under a broken light, somebody stands very still. The only way across is through the
train, and the train's doors keep changing.

It is dealt from return depth 16. It is a Witness source of the survival kind: pool 100, quota 33, three endings.

## The station (`PlatformSite`)

- A near platform, the line, and a shorter far platform, with tiled walls, a green band, yellow edges and lamps. One lamp over the far
  platform is broken and flickers.
- The notice on the near platform is the source: there is no way across except through the train, and the exit is on the far platform.
- The exit is a gate at the back of the far platform, up a stair to the onward door. A second stair beside it is barred.
- The track bed is two blocks below the platforms. Its rails are dead. A ladder at each end of the near platform is the only way
  up. The far platform's edge is too high to climb.
- The account is on a stand by the exit gate. A reader who started on the far platform has theirs on the near platform.
- The station is one shared copy. After two minutes with nobody in it, the train is taken away and it starts again.

## The train (`OtherPlatform`)

- Eight seconds (0.4.815; it was twenty) after a reader stands on a platform, air pushes out of the tunnel and the train comes in, built a carriage at a time from
  the west end. It does not come while anybody is on the line.
- Five carriages, each with a door on the near side, two on the far side and a door at each end into the next carriage.
- Every eight seconds the lights in one more carriage go out, and the doors change by a timetable of five turns. After the fifth, every
  light comes back on and the timetable starts again.
- In every turn, one far-side door opens onto the far platform and one opens past its end onto the track. One end door is locked.
- Stepping out of a door onto the track costs two hearts, never the last. The reader walks round in the dark to a ladder.

## The figure

- Before the train comes, it moves about the far platform on its own: under the broken light, at the timetable, on the bench, at the edge.
- Once the train is in, it is a carriage or two along from the reader, walking the aisle or sitting. It is never in the reader's own
  carriage, and anyone who comes within four blocks finds nobody there.
- After ten seconds (0.4.815; it was twenty) on the train, or after a fall, it is holding a door open in the reader's carriage: the far door that opens onto the
  platform, held open whatever the timetable says. It stands half in the doorway with one arm on the door, facing the platform, not the
  reader. No door of the end carriages opens onto the far platform: a reader in one is offered it when they are in a carriage that has it
  (0.4.826).
- It is the reader's own shape. Each reader sees it in their own skin.
- It is out of sight whenever anybody stands on the far platform.

## The endings

- **Let it hold the door.** The reader goes out through the door it is holding. They are at the foot of the exit stairs, and it is not
  anywhere.
- **Went the long way.** The reader crosses by any other door. If it had offered, the door it held is shut when they look back.
- **Held it for someone.** One reader holds a door for another, who goes through past them.
- Which door a reader came through is where their way crossed the train's side between one tick and the next, so a stumble or a
  knock out through a door still counts as that door. Climbing up off the track is through no door, whoever is holding one nearby.
  Being moved further than four blocks in a tick (carried or sent) is no crossing at all.
- The figure holds a door only while the reader it holds it for is in the station, alive and still crossing. If they go, die or log
  off, it lets the door go, another reader can be offered it, and the one who went can be offered it again once they have been back on
  the train long enough.
- The timetable is checked as turns: from every carriage, platform and turn, a reader on foot reaches the platform they are crossing to
  within two rounds of the timetable, without the figure or anyone holding a door.

## The account (`PlatformTexts.account`)

- Which platform the reader came down onto, and who stood across the line.
- The train, and its lights going out a carriage at a time.
- Each fall to the track.
- Whether they let it hold the door, let a friend hold it, held it for a friend, went out past it while it held the door for somebody
  else, or found their own way.
- Which platform they came out on.

## More than one reader

- The station, the train and the timetable are shared.
- The first reader comes down onto the near platform and the second onto the far platform; after that they alternate. A reader who
  started on the far platform crosses to the near one. One who gets down off it before the train comes and climbs the ladder to the near
  platform has crossed nothing: their exit is over the line then, as it is for a reader who came down on the near side (0.4.826).
- While anyone stands on the far platform, there is no figure. The other reader is the one standing across the line.
- A reader can hold any open door of the train by using it. It stays open, whatever the timetable says, while they stay within reach of
  it. A shut door has no handle on that side, and a locked end door stays locked.
  Going through a door a friend holds is let it hold the door, with the friend named. The holder's ending, held it for someone, is set
  at the same moment.
- One figure, not one each (repair plan OP-06, optional, decided against). There is a single figure, standing in one place that every
  reader sees, each in their own skin. It holds one door at a time, for the first reader it offers itself to, and once a reader has
  gone through that door it is gone for everyone. A second reader in another carriage sees it holding a door that is not theirs, and
  is never offered one. Giving each reader a double of their own would mean figures hidden from some readers and shown to others, and
  doors that are open for one reader and shut for another. The shared figure keeps the doors, the timetable and the endings the same
  for every reader, which the plan's acceptance asks for.

## Wiring

Witness line, advancement (`account/other_platform`, a rail), the stair figure ("the one who held the door"), Pell's forged line, the
door bleed (a tunnel's hum and a flickering tube light), the miniature note, the together line ("%s was on the other side of the line."),
and the onward door at the top of the exit stairs.

## Tests

`OtherPlatformTests`: the wiring and depth, the station built whole and empty, the train coming after twenty seconds and waiting for the
line, the lights failing a carriage at a time and coming round, a fall costing two hearts and never the last, the figure holding the door
and the reader letting it, the long way, and two readers split across the platforms with one holding the door for the other. Each was
seen to fail with its behavior switched off. The group, cast and together sweeps have an Other Platform case. The cast sweep first
caught the figure being removed in front of a reader. It now goes from sight instead.

## 0.4.815: tighter, and the figure is plainly you

The owner's notes of December 12 asked for the station to be punchier. Six changes:

- **Less waiting.** The train comes eight seconds after a reader stands on a platform, not twenty. The figure holds a door after ten
  seconds on the train, not twenty.
- **It stands where you stand.** Before the train, with a reader on the near platform, the figure stands across the line from the
  nearest of them, where they stand, and moves when they move. While nobody is looking at it, it comes a little nearer the far platform's
  edge, up to three blocks, and never while it is looked at. The first time a reader looks at it doing this, they are told.
- **Each carriage that goes dark is nearer.** The carriage going dark in a turn is three carriages from the nearest reader's, then two,
  then one, then one again, never theirs, and the figure stands in its aisle, turned to them. When the lights come back on it walks a
  carriage or two away again. With no reader on the train or the platforms, the old order (2, 0, 3, 1, 4) is kept.
- **It turns round if you wait.** While it holds the door, if the reader it holds it for stands still within five blocks for a second
  and a half, it turns round, slowly, to look at them, and stays turned while it holds the door.
- **The look back.** Going through the door it held, for a second and a half the reader's view is back in the carriage, looking out
  through that door at themselves, before the door shuts. Then they are at the foot of the exit stairs. It is the same held view as Off
  Season's view from above (network.HeldViewPayload, client.HeldViewClient), sent to that reader only. The figure is gone.
- **The long way leaves a mark.** A reader it offered the door to who crosses by another door finds it standing where they came down,
  turned to them, for thirty seconds while they are in the station, and the account says so. It stands there only once nobody else is
  still crossing, so no other reader loses it from where they need it.

More than one reader is as before: one shared figure, no figure while anyone stands on the far platform (except the parting figure
above, once everyone is across), and readers holding doors for each other. Each reader still sees it in their own skin. The mirror
follows the nearest near-platform reader; the turn and the look back are for the reader it holds the door for.

Tests: OtherPlatformTests adds acrossTheLineItStandsWhereTheReaderStands, eachCarriageThatGoesDarkIsNearer and
goneTheLongWayItWatchesThemGoFromWhereTheyCameDown, and theFigureHoldsTheDoorAndTheReaderLetsIt now checks the turn, the look back
and the door shutting after. Each was seen to fail with its behavior switched off.

## Review fixes (2026-12-15)

- The track doors of turns 0 and 3 opened into the far platform's end wall. They are now car 1's west door and car 5's west door.
- Once a reader goes through the door it held, it offers no door to anyone again, and does not come back to watch anyone go.
- A reader who is across no longer counts as "on the far platform", so they do not hide the figure from someone still crossing.
- A reader coming up to a door a friend holds is told it is held; the friend is told when they go through. Holding a door no longer
  ends the holder's crossing: their ending, held it for someone, comes once they are across themselves.
- The figure holds the door from inside the doorway, beside the open leaf, not from inside the train's wall.
- The timetable opens as a book: each turn's door to the exit, each turn's door onto the track, and a pencil correction that is wrong.
- The two account boards answer before their reader is across, and the other reader's says so.
- The barred stair climbs on out of sight behind its bars. The figure no longer walks through the account's stand or the timetable.
- A stale offer keeps the reader's falls in their account.
- Player text uses car, around and "Watch the gap."
- The station and the train are laid in their own materials (PlatformRegistry, tools/draw_other_platform.py): subway tile with its band,
  terrazzo paving and the safety edge, the tunnel's lining with its cables and a mouth at each end, tube lights, ballast with sleepers and
  rails, concrete stairs with treads, the train's fluted steel, stripe, windows, rubber floor and roof lamps. The train's doors slide
  (PlatformBlock DOOR, stage 2/3 open). The exit's grille folds back under a hand; the barred stair is chained. The notices hang flush on
  the back walls, so the source and the near account moved to z -1 and the far account to z -15. The station's name plate says ASHFORD.

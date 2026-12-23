# Until Evening, part 1 (0.4.770)

The owner's story at Lowry Transfer (`docs/UNTIL_EVENING_PROPOSAL.md`, read and answered on December 5), built in the eight parts the
proposal lists. This is the first:

> *"The site and the terminal, empty, with the bus in and the commitment."*

It covers:

- the site, built whole: the terminal, its back rooms, the bay with four coaches under the canopy, the snow cut and the kiosk up the
  road;
- the night coach ride in, with one stop at the kiosk;
- the ticket, the quarters, one purchase and the receipt;
- the step down at the bay, and the bay doors rolling down behind the party.

There are no people yet, no days and no hunger. Once the bay doors are down the place holds where it is; part 2 begins there. The
story is not dealt and adds no Witness source until it can be finished (checklist 0.4.754). Until then only an operator's playtest
shortcut (`LabyrinthDoors.goToPlace`) reaches it.

Layout 147 appends slot 261. Protocol 208 adds:

- the coach's ride, sent to each reader (`LowryRidePayload`);
- the fittings, one block with 47 kinds;
- six carried things: the ticket, quarters, the receipt, coffee, its paper cup and a candy bar;
- eight sounds.

Nothing standing is rebuilt.

- **Names:** `UNTIL_EVENING`, `UntilEvening`.
- **Kind of place:** a literary place outside, built whole by `LowrySite`, one copy for each party of one to six.
- **Box:** x -48..24, y -5..18, z -200..1.
- **Clock:** midnight (scene clock 9).
- **Story id:** `until_evening`.
- **Place name** (in staircase prose): "the night coach to Lowry".

## The place

All of it is on packed snow, with nothing else on the site.

- **Coach R** stands at the place's door: the House's door is its rear door. This is the coach the reader rides on the road.
- **The kiosk** (x -46..-29, z -61..-31) is a spruce hut on a plowed lot banked with snow, its sign lit. Coach K is drawn up beside
  it. The counter sells coffee and candy bars, and the register rings up whatever was chosen.
- **The bay** runs from the terminal's back wall to a bank at z -131. Coach B, the readers' coach, noses in beside three parked
  coaches that are only shells. A canopy on posts covers the bay, and a green enamel sign over it reads LOWRY TRANSFER.
- **The terminal** (x -16..16, z -155..-180):
  - **The waiting room:** four roll-down bay doors in the back wall, bolted rows of chairs in four camps, a vending machine to each
    wall, the clock, the flap board with the day on its last row, two pay phones, the ticket window with its shutter and bell, and
    high windows drifted over with snow.
  - **Behind the steel staff door** (x -27..-17): the break room (lockers, a couch, paperbacks, a kettle) and the office, with
    the route map on its wall, the passenger list on the desk (the source) and the loudspeaker's microphone beside it.
  - **East of the waiting room** (x 17..24): two washrooms and the ticket office.
  - **The front leaves** open onto the snow cut, which runs out to x -24, z -196. They are shut in this part.

The fittings are one block, `lowry_fitting` (47 kinds, a facing, four stages), drawn with 76 textures, and the six carried things
with six more, by `tools/draw_lowry_art.py`. The bay's sign is a BoardSign, painted by `tools/draw_board_signs.py`.

## The three coaches, and why the coach never moves

A moving coach would mean moving every block of it, and every reader in it, every tick, across a hundred blocks of snow. Instead
there are three still coaches, R on the road, K at the kiosk and B in the bay, all built alike (`LowryCoach`: twelve rows of seat
pairs, the driver's seat, the step down to the front door, the rear door). The road goes by on each reader's screen, and when the
snow is white the readers aboard one coach are moved into the next, each standing where they stood, facing the way they faced and
moving as they moved. The rear doors of K and B are drawn from the game's spruce door, to look like R's real one.

## The ride

The timeline is `LowryRide`, shared by the server, which moves the readers, and the client, which draws the road. Each copy keeps
its leg, when the leg began and when K's door shut, in memory and in the House's saved state.

| Leg | Coach | How long | What happens |
|---|---|---|---|
| To the kiosk | R | 2 minutes | At speed, slowing over the last ten seconds. The snow closes in white over the last three seconds. |
| At the kiosk | K | at least 20 seconds | The door opens five seconds in. It shuts once the stop has gone on twenty seconds and every reader is aboard. Five seconds later the snow is white and the coach goes on. |
| To Lowry | R | 1 minute | Pulling away and slowing over ten seconds at each end, white over the last three. |
| At the bay | B | for good | The door opens five seconds in. |

- **Nobody aboard:** the legs go on, so a reader who logs out finds the ride where it would be. A copy nobody is in is let go after
  ten seconds.
- **Logging back in:** a reader who logs back in to a copy still running is put aboard the coach the ride is in, where they stood. A
  copy that was let go starts a new ride from the beginning, and nothing of the old ride is theirs on it: not what they carried, not
  what they bought or were owed, and not their step down. After a restart, a saved ride resumes only for the readers who were on it.
- **The kiosk waits:** K's door never shuts on a reader who is outside. The lot is banked in and the fog hides its edge.

## The ticket, the kiosk and the receipt

- **The ticket:** each reader is handed a ticket on arrival, with their own name, ONE WAY, and a destination line rubbed away.
- **The register:** using the coffee, the candy rack or the register sells the reader that thing, or nothing. They get their change
  in quarters (six, or eight if they bought nothing) and a receipt with the day and the hour, 11:52 PM. After that the drawer is
  shut to them.
- **Lent, not given:** all of it is lent and stays in the place. A reader cannot throw it away or drop it when they die, and it is
  taken back when they leave. A reader whose hands and pockets are full is owed it, and gets it once there is room. A reader who dies
  in the place is owed all of it, and handed it back when they stand in the place again on the same ride.
- **The coffee** is drunk from a paper cup, which stays in their hand.

## The step down

- **Before the bay:** the way back is open. K's and B's rear doors take a reader home the way R's real door does, under the House's
  fade, and their lent things are taken back.
- **Stepping down:** a reader whose feet are on the bay, clear of B and its doorway, has stepped down. They are committed to the run:
  R's door is held shut for them as for every committed beat, and the rear doors only rattle: "It does not open from this side."
- **B's door** stays open while anyone aboard has yet to choose, or anyone is in B at all, so a reader who stepped down and climbed
  back in is never shut in. It shuts once every reader in the copy has stepped down or gone, and is out of B.
- **The bay doors** roll down, all four, with a long rattle, once every reader in the copy has stepped down and is in the waiting
  room. A reader who is gone, logged out or back in the House, does not hold them up: the camp goes on without them. Once the doors
  are down, B's door stays shut, and the stay is theirs who had stepped down. A reader who had not keeps no place in it: if they come
  back they are sent back the way they came, and the next time they have a coach of their own.
- **Coming back:** a reader who stepped down and comes back is never put aboard. They are set down on the bay at B's step, or inside
  the waiting room once the doors are down.

## What it looks and sounds like (client)

`LowryRideClient` draws the ride from the payload's coach:

- **Fog:** outdoors at Lowry it closes in to 14 blocks, a dark blue-gray. Aboard, it is 20 blocks, out of the windows. Over the
  change of coach it goes white, to a block and a half. Indoors in the terminal there is none, unless an open doorway is within two
  blocks.
- **The road:** on the two drives, a snow pole every sixteen blocks and snowbanks every seven come out of the fog ahead and go by the
  windows.
- **The headlights:** two beams on the snow from the foot of the windshield, eighteen blocks on.
- **Snow:** about forty flakes a tick within ten blocks wherever the sky is open, more in the headlights. On the road they are
  carried past.
- **Sounds,** each subtitled, and each started only once it is to be heard:
  - the engine while the coach moves, its pitch rising with speed;
  - the engine idling while it stands with the reader aboard;
  - the wind, aboard and out in it, louder in the white;
  - the lights' hum in the waiting room.

The cues are made by `tools/generate_lowry_audio.py` (engine, idle, wind, coach door, register, kiosk bell, the lights' hum and the
bay doors; the loops wrap without a seam). Its `--check` is in the build.

### Seen and not seen

The server side is tested in the game. The client side, meaning the fog, the white-out, the passing poles and banks, the headlights,
the snow and the loops, **has not been seen in a client frame**. The client starts on this machine (the font smoke passes under a
virtual display), but no proof stages a live ride, and writing one (a server staging Lowry and a client taking frames, as
`SceneReviewSocketProof` does) is work of its own. A misplaced pole or beam, or a wrong fog distance, will show in play first.

*0.4.827:* one was misplaced. The poles, the banks and the beams stood in front of the reader whichever window they looked out of. They
have been seen in a client frame since, on the drive to the kiosk, and stand along the road
([why](DECOR_0_4_827.md#four-things-that-were-drawn-on-the-readers-screen)). The white-out and the loops are still unseen.

## More than one reader

- **One copy for the party,** one to six readers, with one ride: everyone aboard is moved together, in the white only.
- **Each reader's own:** their ticket, their purchase, their quarters, their receipt and their commitment are their own record.
- **Waiting for each other:** the coach waits at the kiosk for anyone outside, and B's door waits for anyone aboard.
- **Gone readers:** a reader who leaves by a rear door is dropped from the party. One who is logged out keeps their place, but does
  not hold the bay doors up; once those are down, only a reader who had stepped down has a place to keep.

## Tests

`the_oldest_house_until_evening`, 27 tests:

- **The place:**
  - it is wired and not dealt;
  - a reader arrives inside it;
  - every fitting has its shape and light;
  - the coach is walkable and shut;
  - the rear doors look the same;
  - the bay coaches are shells;
  - the terminal is built whole;
  - every way through is open and every other is shut;
  - the windows are drifted;
  - the bounds reach everything.
- **The ride:**
  - the timeline holds;
  - the coach stops at the kiosk and goes on to Lowry;
  - it waits for a reader at the kiosk;
  - a reader who logs out is put back aboard;
  - a late reader boards the coach the ride is in.
- **The lent things:**
  - each reader holds their own ticket;
  - the last stop sells one thing;
  - a full inventory is owed, not dropped;
  - lent things come back;
  - a reader who dies is owed their things.
- **The step down:**
  - stepping down is for good;
  - one down and one aboard;
  - leaving before the bay is allowed;
  - the bay doors come down behind them;
  - a committed reader is never put back aboard;
  - a committed reader is not shut in B;
  - the bay doors do not wait for a reader who is gone.

The group sweep (`GroupSweepTests#untilEvening`) takes the place. The cast and two-reader sweeps come with the people in part 2.

## What part 2 adds

Part 2 brings the people, seated and talking on day 1 and day 2, and the camps forming. It also restores the cast and two-reader
sweeps, and decides how long a copy with committed readers is kept. In this part, a lone reader who stepped down and is away for ten
seconds rides in again from the start.

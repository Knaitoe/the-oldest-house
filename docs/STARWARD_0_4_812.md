# Starward (0.4.812)

The owner's note: "Design a space parkour map that becomes available to the player after completing tether". The owner chose "a
playful reward", and added: "shooting stars should trigger in the sky sometimes too".

## What it is

- **A course through the void, against the clock.** A hallway door opens into a small dock in the station's style. The course runs
  north out of its open hatch to a finish deck, about 170 blocks away. It is built from the station's own parts (`StarwardCourse`).
- **When it is dealt.** Only to a reader who has finished Tether. After that it keeps being dealt (`Kind.RECURRING`,
  `Starward.dealable`).
- **The suit.** The same weight as Tether: a fifth of the world's gravity and a jump half as strong. Each jump drifts long and
  lifts a little over a block (`Starward.GRAVITY`, `Starward.JUMP`). Nothing hurts on the course.
- **The course, in order:**
  - the ledge;
  - four stepping plates;
  - checkpoint 1;
  - a bent girder, one block wide;
  - checkpoint 2;
  - three pads of drifting wreckage, which slide side to side with the world clock and carry anyone standing on them;
  - checkpoint 3;
  - five solar panels, each a block higher;
  - checkpoint 4;
  - three long leaps;
  - the finish deck.

  The last leap needs a running jump. Every gap is checked against the suit's jump (`StarwardCourse.reach`).
- **The clock.** It starts when a reader goes off the ledge's far edge. It shows in their action bar in tenths of a second, with
  the checkpoint they are on. It stops on the finish deck.
- **Checkpoints.** Each lit checkpoint has a clip. Clip on (right click) to keep your place. A reader who falls off the course is
  reeled back to their last clip, and their clock keeps running. Running past a checkpoint without clipping on is allowed: it is
  faster, but a fall costs more. A ranked run must visit all four checkpoint decks in order; flight, elytra, riding and spectator runs are practice only. The clock measures world ticks, intentionally matching the course's moving pads.
- **The finish.** The finish deck gives the time, the reader's best, and their place on the board, with a burst of sparks. The
  clip on the deck takes the reader back to the ledge for another run. The onward door is in the bulkhead.
- **The course card** on the dock's wall gives the rules, the reader's best time and number of runs, and the board: the five best
  times anyone has set, one per reader.
- **The record in the stars.** The owner asked: "maybe have the highest score player name written in the stars? so players can share
  that competition". The record holder's name is written in stars high in the sky ahead of the course, with their time in smaller
  stars under it, so everyone running can see who to beat. Each letter is five stars wide and seven high (`StarFont`), and each star
  twinkles on its own. A long name is spaced closer so it still fits across the sky (`StarwardSky.writing`). The server tells each
  reader on the course who holds the record when it changes and when they arrive (`network.StarwardPayload`, `Starward.tell`).
  The network protocol is now 232.
- **The sky.** Black, with the station's stars. Earth is large off the course's east side. Shooting stars cross it: each six-second
  window has one about one time in four (`StarwardSky`).

## More than one reader

There is one course, shared by everyone who comes through its door. Each reader has their own clock, checkpoint and best time.
Everyone on the course is told when someone finishes. The board is shared. The wreckage moves on the server, so everyone sees it
in the same place. The shooting stars come from the world clock alone, so every reader sees the same star at the same moment.

## Calls made without the owner

- The name "Starward".
- The drifting wreckage stands in for the slowly turning truss offered in the first sketch. Moving block pads carry riders
  reliably; a turning structure would not.
- Clipping on is by hand, so skipping a checkpoint is a risk a reader can choose to take.
- The board keeps five names.

## Tests

`StarwardTests` (namespace `the_oldest_house_starward`), eight cases:

- the place is wired and dealt only after Tether;
- every jump is within reach;
- the course is built whole;
- a run from the ledge to the deck: the clock, a clip, a fall, the finish, the board, and another run;
- the wreckage drifts;
- two readers run one course;
- the shooting stars;
- the record in the stars.

## Review fixes (December 15)

- A click on the course card opens its book and also shows the reader's best and the board.
- The card and the dock's handholds stand a block in from the walls, so the walls are whole.
- A clip on the ledge starts a run over.
- A clip's line and a fall's line stay in the action bar for two seconds before the clock comes back.
- A fall is caught five blocks below the last pad stood on. After a finish, a fall puts the reader back on the deck.
- The finish shows the time in the middle of the screen. A drifting pad puffs off its trailing edge, so its direction shows.
- A reader who leaves the game mid-run loses the run, so time away never counts.
- The course speaks of a reel at each checkpoint, and the clock reads "from the ledge" before the first.

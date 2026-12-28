# In one place together (0.4.830)

Six stories had been written for friends and could not be played with them. The rest of this version is about what happens to a story when
nobody is looking after it: when the server stops, when its last reader goes, when somebody pours a bucket of water over it. The Lake House
and the film shop have pages of their own ([the Lake House](LAKE_HOUSE_0_4_830.md), [the film shop](WORK_PRINT_0_4_203.md)).

## Six stories for up to four

The House's door gave each reader a copy of their own, so that nobody was ever there to take the other end of the cover. Up to four share the
place now, and a fifth goes to the next one (`SceneInstances.PARTIES`).

- **People Lights** is one evening. One reader is Mark, and his friends in the house can see who stands behind his chair. A friend can walk in
  on any day of it until the last night, and everybody has a place of their own to lie down.
- **The Last Swimmer:** hauls in turn, one place kept for whoever steps out of the pool, and nobody new once the cover is on.
- **Whistlers:** one watch for all of them. After a whistle there is a second and a half to look away or to get off the stair; whoever happened
  to look that way had drawn it in before the sound was out. A crank or a tarp a friend goes off with comes back.
- **The Polaroid Trail:** each has their own photograph first. A friend who looks into the flash does not take it away, and no way is shut
  behind somebody who went through it.
- **Work Print:** a suit for each who needs one, a camera that comes back to its tripod, a phone that rings until everybody it is for has
  answered.
- **Winchester:** one bell for everybody in the house. A reader who came to the last room without having read the ledger in the hall could
  never go up again to finish, alone or with friends. The way is opened for them. (Nobody came to the last room at all before [0.4.850](HATCHES_0_4_850.md).)

A door held open for friends says so when it is too late to follow. The accounts name who was there, and no line written for two says "both" to
four.

## What a stop leaves behind

- *People* were saved with the world, and whose they were was not. Pinehook, Last Seen, The List and the Waxworks each had a second set of them
  after a stop in the middle of a night. Every story sweeps its own ground before it makes anybody new.
- *Lights* held in a hand burned on in the air for good when whoever held them left at the wrong moment. They go out by themselves now
  (`HeldLightBlock`).
- *Rooms* that put themselves back when they are empty remember over a stop what they have standing (Dead Air, Left/Right, the Storeroom, the
  Stillness, the pit).
- *Clocks.* The server counts its ticks from nothing at every start, and `/time set day` takes the world's days back to none. What waited for
  either waited for as long as the world had lived. Everything goes by the House's own calendar or the world's own time now, and
  `tools/verify_clocks.py` keeps it so. Food a reader carries stands still while they are logged out.
- *In a second world* opened in the same session the wheels turn, cars pass the yard, and no tape goes on playing from the first.

`/ghosthouse reset` had forgotten where the House stood and left its halls and its readers where they were. Whoever is inside comes out before
the front door now, and the House comes back on its own lot the next morning, as on its first day.

## What a hand can spoil

Nothing could be broken or built on the House's ground, but nobody had asked it about a bucket, a bare hand or an arrow. One bucket washed a
story's papers away for whoever came after. Water, lava, candles, flower pots, jars, painted shelves, fields and icicles stay as they are
found now, unless the story itself has a use for them (`Unspoiled`). A lit portal beside a reader's bed is copied cold.

In the long hallway and the hotel's, a lap takes only what the walker threw down themselves. It had taken a friend's things, and the pack of
whoever had died there.

## What there is to read

- The game's book screen draws fourteen lines of a page and drops the rest without a sign. Twenty-two pages ran longer, and some of them had
  lost who had signed them. `BookPages` measures a page letter by letter in the hand it is written in and carries what is too long overleaf.
  Lists and small maps keep their lines.
- Whoever was seated by a story was told how to get up again a tick later, over what the story had just said. The game's line waits now. With a
  full chat the House's line moves up over it.

## While the repository is private

A push then runs the short check alone, and the long jobs are started by hand from the Actions page (`.github/workflows/build.yml`). Nothing
changes while it is public.

## In a world that stands already

Everything above works in it. The Lake House's drowned rooms and the film shop are furnished anew the next time nobody is in them, and the
shore, the boathouse and the raft show in new worlds. Papers a reader already carries keep the pages they were saved with.

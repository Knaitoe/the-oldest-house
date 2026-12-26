# Built a little at a time (0.4.835)

While the House builds itself, ahead of its readers or all at once at the start of a world, the server stood still again and again: for half a second
at a time while ground was let go, and for as long as five seconds over The Way Out. Nothing in the building of any place takes the server's time for
itself any more.

## What a player notices

The whole House, all 272 places one after another, built at the game's own pace on the same machine:

| | 0.4.834 | 0.4.835 |
| --- | --- | --- |
| time it takes | 367 s | 311 s |
| what it writes to disk | 363 MB | 106 MB |
| ticks of 100 ms and more | 184 | 31 |
| ticks of a quarter of a second and more | 39 | none |
| the longest | 0.95 s | 0.16 s |

On an ordinary server, in ordinary country, with nobody in it (measured after the release):

| | the version of December 22 | 0.4.835 |
| --- | --- | --- |
| time it takes | 9 min 16 s | 6 min 45 s |
| ticks of 100 ms and more | 298 | 17 |
| ticks of a quarter of a second and more | 74 | none |
| the longest | more than 2 s | 0.23 s, the game saving the world |

A tick has 50 ms. (0.4.826 had found The Way Out taking 4.9 s in one tick, on a server of its own.) Of everything the mod itself does while it builds,
three steps still take more than 50 ms, each of them once in a session: the first maze, the first room of the Sphinx and the first look at the four
children's games in Borrasca, when their code is read for the first time.

## Why it stood still

- **Empty ground was written to disk.** To build one room the game begins some seven hundred chunks round it, each more than four thousand blocks tall
  and with nothing in it yet but its name. It wrote every one of them down when the ground was let go, two hundred to a tick. They are left out now:
  the game begins such a chunk anew in no time at all. (`BegunGroundMixin`; in the House's own dimensions only, and only for a chunk that holds
  neither ground nor the beginning of a structure.)
- **The big places were worked out in one go**, even where they were laid in slices: The Way Out, Borrasca's valley, both lake houses, the woods of
  the elk, The List's town, Calder, the King's country, the drowned town, the winter lake.
- **Whatever came after a place's own builder came all in one tick**: the furniture, the ground cover, the lamps, the woods round it, the last looks
  over it.

## How a place is built now

A builder writes a list of what is to be laid, and the server works it off for some six thousandths of a second a tick (`BuildBlocks`). That much is old.
New is that

- every place whose building took longer than a moment goes this way: the mazes, the yards, the quiet rooms, the hotel and its grounds, the Mother's
  den, The Way Out and the drowned house's empty twin among them;
- a big place comes in **parts**, each worked out when its turn comes and all before it stands: a row of hills, a house, a street (`BuildBlocks.part`,
  `parts`; `then` for what goes by what the parts have laid);
- everything that goes over a place afterward (`ScenePolish`, `SceneCraft`, `SceneDressing`, `VignetteArchitecture` and the rest) is in such lists too,
  a row or a lamp a step;
- a story's further copies are built by the same code as their originals, step for step (`LabyrinthBuilder.finishing`).

## A stop in the middle

When the server stops while a place is half built, the next start clears it and begins it again from the beginning, and nothing is in it twice or
missing. Two things had to be learned for that.

- Many a story makes its people once and writes down that it has. With that note left standing, nine places would have stood empty of them for good.
  So what a building writes down is noted with it and saved with it, and taken back before it begins again (`LabyrinthData.noting`, `takeBack`).
- A story's further copy whose last block was laid, and what goes over it not yet, had been given out as it was: with a bare lectern in place of
  the story's own reading stand. That is so in every version before this one.

A reader's own rooms, their silo and their road go on where they stopped, as before; a reader's Borrasca, which comes in parts now, is cleared and
gone through again.

## The ground under whoever arrives (0.4.837)

A road, a silo, a quiet room and a valley are built for one reader, and the House lets go of their ground once that reader is through the door. The game
holds the ground round a player itself, but it may take a moment to begin with it. On a busy server the road could be put away under its reader and
fetched again, and for a second or two there was nothing there. The ground behind every door that leads to another dimension is held now from the click on
it for fifteen seconds, as the game's own portals hold theirs (`HouseTransitionEvents.holdGround`; `GroundAskedForTests`).

## What was mended on the way

A new rule asks of every block of every place whether it stays where it was laid, and every place is now built twice over in the tests, to see that
nothing differs. They found

- **three lakes without a bottom.** In Elk Carcasses, round the cabin at the end of the world and at Pinehook, stretches of gravel and sand had nothing
  under them. They fell into the void under the story as soon as the water beside them moved, the lake ran out after them, and whoever dived there could
  fall out of the bottom of the world;
- the cistern hall, which stood full to its ceiling at both ends and ran out over the floor to its doors: there is a pool in the floor at either end now,
  and the vault between them is full, as it was meant to be. The slot along the wall behind its door, which led nowhere, is closed;
- gravel hanging in the air outside the refinery's gate in Borrasca, and the heart of the broken stump in the clearing, which hung two blocks over it;
- water out of place in the two turning rooms, at the shelter's dock and on Usher's tarn, and ladders and posts that stood dry in the water;
- the drowned house's chimney, which a renewed house of an older world had lost where it goes through the roof;
- fences, panes and walls that had stood as single posts: Karen's room, Zampano's courtyard, the hotel's banister and its grounds, The Way Out;
- the note on the drowned town's post, which fell out when the post was laid again.

## Worlds that have a House already

What stands stays as it stands: the lakes, the cistern and the joined fences come with a House built by this version. The chimney comes back wherever
a drowned house is renewed. Empty ground is no longer written in any world; what lies on disk already stays there and does no harm.

## For whoever writes a place

- Write through `BuildBlocks` (`set`, `box`, or `exact` for what is drawn arm by arm) and read through `BuildBlocks.state`. What is written to the level
  itself is laid before the plan runs, and is gone when it does.
- Whatever holds something, hangs or lives, and whatever is written into a record, belongs in a `BuildBlocks.after`.
- A place that takes more than a few hundredths of a second to work out comes in `parts`; what reads what they laid, or draws on the same chances after
  them, comes behind `then`.
- A block of the mod that keeps something in it and drops it when it is broken is `Clearable`.
- `BuiltPlacesTests` asks all of this of every place: that its plan and its builder agree to the block, that it stays as it was laid, that it comes out
  the same when it is built again, its people and the things in its drawers with it.

## Left

- The older single rooms, and what stands somebody up or fills their drawers, are laid in one step each: a few hundredths of a second.
- What a renewed lake house of an older world gets is still laid in one tick, once for each house.
- The great staircase works its own way down (`FinaleArchitecture`), not by this.

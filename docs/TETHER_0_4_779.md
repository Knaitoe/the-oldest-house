# Tether, part 1 (0.4.779)

The owner's story in space (`docs/superpowers/specs/2026-12-06-tether-design.md`, from the owner's design, begun December 6), built
in the three parts the design lists. This is the first:

> *"The door, the copy and beat 1: the deal from depth 8, the module and airlock, the visor, the silence and the breathing, low
> gravity, the sky with Earth through the viewport."*

It covers:

- the station, built whole in the dimension outside the House: the module, the airlock, the hull with its rail, and the far
  bulkhead;
- coming in through a hallway door into the module, in the suit: lighter on the feet, nothing that hurts, only there;
- the airlock, which commits the reader, and the outer hatch opening on the hull;
- the line, which keeps a reader on the hull within reach of it;
- inside the suit: the silence, the breathing and the visor;
- the sky: black, the yard's stars with a patch missing in the shape of a door, and Earth.

There is no walk along the hull yet beyond walking it, no second line and nothing in the gap. The story is not dealt and adds no
Witness source until it can be finished (checklist 0.4.754). From part 2 the House deals it from depth 8, and only to a reader who
has heard the Minotaur's growl in the halls at least once (`GrowlData.heard`). Until then only an operator's playtest shortcut
(`LabyrinthDoors.goToPlace`) reaches it.

Layout 148 appends slot 262. Protocol 216 adds:

- the station's two blocks: its hull (`tether_station`, eight solid kinds) and its fittings (`tether_fitting`, seven kinds);
- two sounds: the station's sound behind a door (air hissing through a seal) and the breathing.

Nothing standing is rebuilt.

- **Names:** `TETHER`, `Tether`.
- **Kind of place:** a literary place outside, built whole by `TetherSite`, one copy for each reader.
- **Box:** x -24..24, y -24..16, z -150..2.
- **Clock:** day (scene clock 18), so the hull is in sunlight.
- **Story id:** `tether`.
- **Place name** (in staircase prose): "the station above the Earth".
- **Paper:** the laminated checklist by the airlock, eight lines of procedure and nothing about what will happen.

## The place

All of it hangs in the void, with nothing under it.

- **The module,** five blocks wide inside and nine long: panels on the walls, deck and ceiling, racks three high and three wide on
  the east wall, three handholds, two lamps, the checklist on the west wall by the airlock, and one viewport, two blocks square, on the east wall.
- **The airlock,** three blocks long, between the inner hatch at the module's north end and the outer hatch, with a lamp of its own.
- **The hull,** plates five wide running north from the outer hatch for 121 blocks, with a rail along the west edge and a clip on it
  at the far end. (0.4.787 adds a rail along the east edge and lays the plates two blocks by two; see
  [PLAYTEST_FIXES_0_4_787.md](PLAYTEST_FIXES_0_4_787.md).)
- **The far bulkhead,** across the end of the hull, with the far hatch in it. The far hatch is the place's way on (a service door).
  It is held shut whenever the way back is, so a committed reader finds it shut.
- **Lighting:** the module's and the airlock's lamps and the racks' small lights. The hull has no lamps.

## Coming in

- **The door:** the House's door is the module's south end. A reader through it stands in the module, on beat 1.
- **The suit:** from the first step they are in the suit. Gravity is a fifth of the world's and a jump's push half of it, by two
  modifiers of the suit's own that come off the moment the reader is out of the station and go back on when they come in.
- **Nothing hurts** in the station. Only a kill command reaches a reader there.
- **Going back** through the House's door before the airlock finishes nothing; the next time Tether starts again in the module.

## The airlock

- **Threshold:** a hand on the inner hatch. The reader is in the airlock and the inner hatch is shut behind them. They are
  committed, on beat 2, and the way back is held.
- Two seconds later the outer hatch opens on the hull.
- The inner hatch does nothing a second time.

## The line

Past the airlock, the line keeps the reader on the hull:

- farther than three blocks from the middle of the hull, they are drawn back toward it;
- farther than five and a half (a jump off the side in low gravity, or anything that moves them), they are set back on the hull at
  once.

The module and the airlock are outside its reach: their walls hold the reader.

## Coming back

A reader who logs out and in finds the beat they left, committed or not, where they stood, and the line still holds them. A committed
reader who went some other way than the ending (a kill, an operator, the finale) and comes back through the House's door is put in the
airlock on the beat they were on, and the outer hatch opens on the hull again: the inner hatch would not take them a second time.

## What it looks and sounds like (client)

`TetherClient` draws the suit and the sky for the reader whose camera is in the station:

- **The silence:** every sound that is playing stops at the door, and the music with it. Every new sound is dropped but the
  breathing, the Minotaur's near growl (for beat 4, in part 2) and the menu's clicks, which are not of the world
  (`TetherSound.kept`).
- **The breathing:** close and slow, inside a helmet: in for 1.6 seconds and out for 2.2, a faint click of the valve at each turn,
  two breaths to a nine-second loop. It is heard by the reader alone and subtitled "Your breathing". It is steady in part 1.
- **The visor:** in first person, a dark rounded rim over the whole screen, beneath the HUD. It is drawn at full strength whatever
  the comfort settings: the scene needs it seen.
- **The sky:** black all round. The yard's fixed stars (`YardSky`) are drawn white and steady, with Tether's own faint stars behind
  them: five thousand all round and a faint band of eight thousand rising through the gap along the door's height
  (`TetherSky.field`). None are drawn in the gap, a patch seven degrees wide and fourteen high, ahead along the hull and up on the
  rail's side (`TetherSky.GAP`): a dark slot in the band with stars thick on every side. The yard's field alone is too thin (about one of
  its stars falls in the gap), and a door cut from it would be no different from the sky's own empty patches. The stars are built once. Earth is a lit disc, behind
  and to the right of a reader going along the hull; from the middle of the module it is in the viewport. It is 8.5 degrees wide from
  the module and smaller by the same share with every step, to 0.28 degrees at the far hatch, one star among the rest.
- **The fog** is black and kept back to the edge of what the client draws, so the hull's far end is sharp.

The breathing is made by `tools/generate_tether_audio.py`; the station's textures, models, the visor and Earth by
`tools/draw_tether_art.py`. Both `--check`s are in the build.

### Seen and not seen

The server side is tested in the game. The client side, meaning the silence, the breathing, the visor, the sky, the gap and Earth,
**has not been seen in a client frame**. No proof stages a live Tether, and writing one (a server staging the station and a client
taking frames, as `SceneReviewSocketProof` does) is work of its own. The sky is drawn as the yard's is and the visor as the diving
helmet's porthole is, both of which are seen in play. A wrong size or place for Earth, or a visor too heavy, will show in play first.

## More than one reader

Each reader has their own station. Nobody else ever sees their suit, their line or their gap in the stars. Two readers who come in
one after the other are in two copies, neither standing in the other.

## Tests

`the_oldest_house_tether`, 18 tests, each in its own batch:

- **The place:**
  - it is wired and not dealt;
  - the station is built whole;
  - it stands in the void.
- **Coming in and the airlock:**
  - coming in puts the reader in the module, in the suit;
  - the low gravity is only inside;
  - nothing hurts inside, and a fall hurts in the halls;
  - the airlock commits, and the outer hatch opens;
  - going back before the airlock finishes nothing;
  - the line holds;
  - coming back keeps the beat;
  - a committed reader comes back into the airlock;
  - two readers, two copies.
- **The suit:**
  - the silence keeps only the breathing, the growl and the menu;
  - the silence is the place's;
  - the breathing is registered.
- **The sky:**
  - Earth is in the viewport and shrinks along the hull;
  - the gap is a door ahead, where the line from the second clip runs;
  - the gap is seen against the stars: it takes away more than sixty, and there are as many round its edge.

## What part 2 adds

Beats 2 to 4: moving hand over hand along the rail, Earth shrinking as the reader goes, the second line at the far hatch running into
the gap, the reel, the suit that comes in on it with its skin and visor, the growl, the fall and waking with the clip. The breathing
quickens in beat 3 and stops as the line reels in. Then the House deals the story.

# Tether, part 2 (0.4.780)

The owner's story in space (`docs/superpowers/specs/2026-12-06-tether-design.md`, from the owner's design, begun December 6), built
in the three parts the design lists. Part 1 is `docs/TETHER_0_4_779.md`. This is the second:

> *"Beats 2 to 4: the hull and moving hand over hand, Earth shrinking, the second tether and the gap, the reel, the suit with its
> skin and visor, the growl, the fall and waking with the clip."*

It covers:

- the deal: from depth 8, once the reader has heard the Minotaur's growl in the halls;
- the walk along the hull, hand over hand on the rail, to the far hatch;
- the second tether: a hand on the clip by the far hatch;
- the reel: the suit that comes in on the line, the growl, the reader's own line parting, the drift, and the dark;
- waking on the hallway floor with the Tether Clip;
- what the reader's client draws and plays for all of it.

The Tether Clip is given, and its keepsake text says what it does, but its saves come in part 3. In 0.4.780 it is a keepsake only.

Protocol 217 adds:

- the reader's own state for their client (`tether_state`: the beat, whether they are committed, how long the reel has run, and who
  wears the suit);
- a sound, the quick breathing (`tether.breath_quick`);
- an item, the Tether Clip (`tether_clip`).

The layout is unchanged. Nothing standing is rebuilt.

## The deal

The House deals Tether from return depth 8, and only to a reader who has heard the growl in the halls at least once
(`Tether.dealable`, `Growl.GrowlData`). A committed reader who has not finished it is dealt it wherever they are, at any depth and
whether or not they have heard the growl, so they can come back to the beat they left after going some other way. Their copy is kept
for them while they are away. Once finished, it is never dealt to them again.

Nobody speaks in Tether. It has its paper (the checklist) and no account, so it is no Witness source.

## The walk

Past the outer hatch the reader is on the hull, on beat 2, and the line keeps them within reach of it, as in part 1. The line is off
only inside the module (with its doorway) and the airlock (to its outer hatch), whose walls hold the reader. A reader set back on the
hull is put down north of the outer hatch, clear of the airlock's outside wall, never beside it.

On the hull the movement keys pull the reader along the rail hand over hand instead of walking (client):

- forward or back makes one reach of a block and a half along the hull, over eight ticks, the way they face, one hand and then the other;
- the keys to the sides do nothing (from 0.4.787 they take the reader over to the rail on that side; see
  [PLAYTEST_FIXES_0_4_787.md](PLAYTEST_FIXES_0_4_787.md));
- jumping is theirs still.

Earth grows smaller along the hull, as in part 1. Two blocks short of the far hatch they are on beat 3, the second tether's beat.

## The second tether

On beat 3, a hand on the clip on the rail beside the far hatch (the second clip) begins the reel. The far hatch stays shut. The
reader is set on the rail beside the clip, a block south of it, facing out along the line toward the gap in the stars: from there the
line runs clear of the bulkhead.

## The reel

The reel runs on its own; the reader does not steer it. From the hand on the clip:

| When | What happens |
|---|---|
| 0 s | The second line goes slack. The suit is at the line's far end, 18 blocks out, black in the black. |
| 2 s | The line reels in, bringing the suit with it. About halfway in, it comes into the light. |
| 5 s | The suit is at arm's length (1.6 blocks), still, facing the reader. Its visor shows the hallway. |
| 9 s | The growl, close, the same in both ears. |
| 12 s | The reader's own line parts. They have no weight at all and drift out along the line toward the gap, about a block a second. The suit goes with them, at arm's length. |
| 15 s | The House darkens, over seven seconds, and holds dark for two. |
| 24 s | The reader wakes on the hallway floor, at the door they came through, with the clip. |

Until their line parts the reader is held beside the second clip. If they are moved, they are set back.

**Who wears the suit:** one of the players whose first death was in the House, from the House's death portraits, chosen at random.
With none, the suit wears the reader. Only that reader sees it. It is made fresh for each reel, and it is gone the moment the reel
stops for any reason.

**Waking:** Tether is finished, for the reader and for the House. The Tether Clip goes into their hand if it is empty, else into
their inventory, else at their feet. This happens once only: a second waking gives nothing. With no way back to a door, they wake
where they are.

**Stopping partway:**

- A reader who logs out mid-reel finds it forgotten. When they are back in the game they stand at the clip, and the reel runs again
  from its start.
- A reader taken out of the station mid-drift (by a kill or an operator) has their weight back the moment they are out. They are
  not left floating.

## The Tether Clip

A keepsake, one to a stack, marked as the reader's own. It has two looks, both drawn by `tools/draw_tether_art.py`:

- **Wound:** bright steel, its gate shut, the line on its reel.
- **Spent:** dull, its gate open, the reel bare and the line trailing. The model turns to this look while the clip waits for the
  next day.

Its keepsake text: *"Clip on. Once a day, when a fall would kill you, the line goes taut and takes you back to where you last stood;
in the House, to the last door you came through. Then it waits for the next day."* Part 3 makes it do so.

## What it looks and sounds like (client)

The server sends each reader their own state (`TetherPayload`) when it changes, the first tick after they come back into the game,
and once as none when they leave the station. The client counts the reel on from the server's last word by the world's own clock.

- **The breathing** is steady until the walk's end, then quick and shallow until the reel's first pull, then gone. The quick
  breathing is in for 0.9 seconds and out for 1.1, four breaths to a nine-second loop, subtitled "Your breathing quickens"
  (`TetherReel.breath`).
- **The growl** (`growl.near`) is played by the client at its moment, relative and unattenuated, never by the halls' growl.
- **The hands:** on the hull, in first person, both bare hands. The reaching hand goes out ahead and over to the rail, closes, and
  draws back as the body comes on. (From 0.4.787 each hand holds the rail where it closes while the body comes on past it, and they
  go over each other; see [PLAYTEST_FIXES_0_4_787.md](PLAYTEST_FIXES_0_4_787.md).)
- **The lines** are thin cords facing the camera:
  - the second line runs out from its clip 18 blocks toward the gap before the reel;
  - it sags slack from the reel's start, and runs from its clip to the suit, drawing taut as the suit comes in;
  - the reader's own line runs from their waist to the rail beside them;
  - from the moment it parts, its end trails behind them.
  - The second line and the suit on it are lit by how near they are to the camera: fully within 6 blocks, black beyond 15
    (`TetherReel.lit`). The line runs out into the black, and the suit comes in out of it.
- **On the reel** nothing the reader presses moves them. Once their line has parted they are carried out along the line, and the
  view turns slowly over: a roll of about two and a half degrees a second and a little pitch, scaled by the comfort settings.
- **The suit** (`TetherSuitRenderer`):
  - a player's body, wide or slim, in the wearer's skin, resolved through the game's own skin manager, with the default skin until
    it comes;
  - the suit on the skin's outer layer, the hands bare;
  - a helmet whose visor is clear glass while the suit comes in, and from the moment it is still shows the hallway, as the House's
    doorway shows it from outside (`HallwayPainting`);
  - a name tape on the chest with the wearer's name;
  - black far out on the line, coming into the light as it comes in.
- **Pictures and sound:** the suit's pictures are drawn by `tools/draw_tether_art.py` and the quick breathing is made by
  `tools/generate_tether_audio.py`. Both `--check`s are in the build.

### Seen and not seen

The server side is tested in the game.

**The suit has been seen.** `gradle runClient -PtetherSmoke` draws it with its production renderer and writes
`build/tether-smoke/tether-suit.png`: from the front with clear glass, from the front at arm's length with the hallway on the visor,
from the side, from behind, and the visor close. The first picture showed the body drawn at a child's size, with the helmet a head
above it, and the name tape facing backward. Both were fixed before the commit.

**The rest of the client has not been seen in a client frame of a live Tether.** (0.4.787: the hands on the hull have since been
seen, by `tools/run_arms_proof.py`; see [PLAYTEST_FIXES_0_4_787.md](PLAYTEST_FIXES_0_4_787.md).) That is the breathing changing, the growl's moment,
the hands, the lines, the suit coming in out of the dark, being carried and the view turning. No proof stages a live Tether. If any of these is wrong, it will show in
play first:

- the hands' pose;
- how thick the cords look;
- where the second line leaves its clip.

## More than one reader

Each reader has their own station, their own suit and their own lines. Nobody else sees them. Each client finds the station in
whichever copy its camera is in (`TetherSite.baseAt`), so the lines, the hands and Earth's size are right in every copy, not only the
first.

## Tests

`the_oldest_house_tether`, 39 tests, each in its own batch. Part 2 adds:

- **The deal:** it is dealt from depth 8 after the growl; a committed reader is dealt it to come back to their beat, and their copy
  is kept for them while away.
- **The walk:**
  - the line pulls back from just beyond reach, never beside the airlock;
  - reaching the far hatch ends the walk;
  - a committed reader comes back where their beat is.
- **The clip:**
  - waking puts the clip in the reader's hand;
  - with no room, it lies at their feet;
  - it is the reader's own, and shows when spent.
- **The reel:**
  - it runs about twenty-five seconds;
  - a hand on the line starts it;
  - the suit comes in on the line to arm's length, by a way clear of blocks;
  - the suit wears a player who died in the House, or the reader;
  - the line parts and the reader wakes in the hallway with the clip;
  - a reader back in the game mid-reel sees it from its start;
  - a reader back in the game mid-drift is held beside the clip again, with the suit's weight on them;
  - out of the station mid-drift and back through the House's door, the reel runs from its start;
  - a reader taken out mid-drift is not left floating;
  - a finished reader is not taken by the inner hatch again;
  - the suit comes in out of the dark.
- **The client's state:** the state crosses the network whole; the quick breathing is registered and kept through the silence; the client
  finds the station in every copy.

## Rulings for the owner

Each of these was decided while building and can be changed:

1. **Coming back to one's beat:** a committed reader who has not finished is dealt Tether at any depth and without the growl, so
   they can come back to it. The cost is a door to Tether in a shallow hall for such a reader.
2. **The second tether's beat, come back to:** a committed reader through the House's door on beat 3 is set beside the second clip
   with the outer hatch open. They do not walk the hull again.
3. **Where the line is off:** only in the module and the airlock. A reader set back is put down on the hull, not beside the airlock's
   outside wall.
4. **Where the reader stands for the reel:** one block west of the first plan, so the line toward the gap clears the bulkhead's corner.
5. **How far out the suit starts:** 18 blocks, not 40. At 40 it would have been about fifteen blocks outside the station's own
   ground.
6. **The suit is the reader's own actor:** it is not shared, and it removes itself when its reader is gone, finished or off the
   reel. This means a relog or a restart never leaves two suits, or none.
7. **Held, then carried:** the reader is held beside the clip until their line parts. The suit goes with them as they drift.
8. **The rail's side:** the reaching hand goes to the rail's side as the reader faces it. That is the left walking out and the right
   coming back. (Superseded in 0.4.787: there is a rail on each side, and both hands hold the rail the reader keeps to.)
9. **The suit comes in out of the dark:** the second line and the suit on it are black far out and lit near the reader (fully
   within 6 blocks, black beyond 15). Before this, the suit hung in plain view 18 blocks out from the moment the line went slack,
   and the drawn line jumped from 48 blocks to 18. The cost: far out, the suit is a black shape against the stars.

## What part 3 adds

- The Tether Clip's saves, outside the House and inside it: the taut line that takes a reader back from a fall that would kill them,
  once a day.
- Logging out mid-beat.
- The docs that finish the story.

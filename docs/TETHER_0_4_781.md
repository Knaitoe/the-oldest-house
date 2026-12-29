# Tether, part 3 (0.4.781)

The owner's story in space (`docs/design/specs/2026-12-06-tether-design.md`, from the owner's design, begun December 6), built
in the three parts the design lists. Part 1 is `docs/TETHER_0_4_779.md` and part 2 is `docs/TETHER_0_4_780.md`. This is the third:

> *"The Tether Clip's saves outside and inside, the taut line, logging out mid-beat, and the docs."*

It covers:

- where the Tether Clip acts, and the last solid block it remembers;
- the save out in the world, and below the world's floor;
- the save inside the House;
- what the reader's client does with a save: the cut to their breathing, the blink, the taut line;
- the clip's look by the day;
- logging out on the hull or at the second clip.

Protocol 218 adds one payload, the save for the reader's client (`tether_clip`: whether the line is left taut, and whether the dark
blinks). The layout is unchanged. Nothing standing is rebuilt.

## Where the clip acts

The clip catches falls for its owner only:

- out in the world, in any dimension that is not the House's;
- in the House's halls and on its great staircase.

It never acts:

- within a story, or in a story's own copy;
- in a room that catches its own falls (the dark halls' edge, the Sphinx stair) or caps them (the hazard rooms, and since 0.4.851 the
  House's first eight halls of that kind), so a capped fall never spends it;
- in the finale;
- for a player in creative or watching as a spectator.

It does not act in the House's other dimensions either. The stories outside stand there, and so do the outside grounds' ordinary
halls. Those halls are flat yards whose edges already catch falls, so for now the clip keeps out of them too (ruling 13).

## The last solid block

The clip remembers the last solid block each player stood on where it acts (`TetherClip.track`). A solid block is one whose top
will bear weight. Water, lava, a ladder or vine, riding something, and the air do not count.

This is kept in memory only. It is forgotten when the player leaves the game, and after a restart. The first step on solid ground
sets it again.

## The save

A fall that would kill the clip's owner is caught, once a House day:

- **What counts:** falling damage, or flying into a wall, that is at least the reader's health and golden hearts together.
- **Not a pearl:** an ender pearl's landing hurts as a fall does, but it is a throw. The clip leaves it alone and spends nothing.
- **Carrying it:** their own clip anywhere in their inventory. Another player's clip does nothing for them.
- **Once a day:** one save a House day, inside and outside alike (`"ClipDay"` in the reader's Tether record). A fall after it on the
  same day hurts as it would.
- **First:** the clip is asked before the Strip and before a totem, so it catches the fall and leaves them for other deaths.
- **Below the floor:** a reader passing below the world's floor is caught there, before the void can hurt them.

The fall is gone: the reader is unhurt, their falling speed is gone, and a glide is stopped. They face as they were.

### Out in the world

The line sets the reader down, in this order:

1. on the last solid block they stood on, if it is in the same dimension and within 64 blocks across the ground, however far they
   fell;
2. else on the first ground below them in their own column, found going down from where they are (not when they are below the
   world's floor). It is never the top of the column, which in the Nether would be the roof;
3. else on the last solid block they stood on, wherever it is;
4. else where they would wake if they died. No respawn anchor's charge is spent.

Every block in steps 1 to 3 must still bear them: its top bears weight, there is no water or lava where they would stand, and there
is room for them over it. A last block that has been dug out or built over is passed over for the next step.

### Inside the House

In the halls, the House takes the reader back to the last door they came through, with its own fade (`LabyrinthDoors.sendBack`).
With no way back, they stay where they landed, unhurt, and the day's save is spent.

## What the reader's client does

The server sends the saved reader one payload (`TetherClipPayload`) before it moves them. Their client then:

- stops every playing sound and the music;
- for one second (20 ticks), drops every new sound but their own breathing, and plays the steady breathing, close, fading over the
  second's last quarter;
- out in the world, blinks dark over the pull: in over 4 ticks, held for 6, out over 10;
- about one save in four out in the world, shows their line taut for two seconds: a cord straight from their waist, 12 blocks up and
  away the way they faced, raised to 50 degrees (`TetherClip.tautLine`).

Inside the House there is no blink and no taut line. The House's own fade is the dark.

The breathing inside Tether's helmet now stops when the reader dies, so it is not heard on the death screen.

## The clip's look

Once a second, on the server, the owner's own clip takes its look from the day: spent once today's save is spent, wound again the
next day. A clip of theirs in another player's inventory keeps the look it had.

## Logging out mid-beat

A committed reader who logs out on the hull (beat 2) or beside the second clip (beat 3) comes back where they stood, on their beat,
in the suit's weight, with the line holding them. Their client is told their state again on their first tick back. Parts 1 and 2
built this; part 3 pins it with two cases.

### Seen and not seen

The server side is tested in the game.

**The client's side of a save has not been seen in a client frame.** That is the cut to the breathing, the blink and the taut line.
No proof stages a save. If any of these is wrong, it will show in play first:

- whether the blink covers the move, since the move and the blink arrive together;
- how the taut line looks in the dark, since it is drawn at full brightness;
- how loud the breathing is out in the world.

## Tests

`the_oldest_house_tether`, 63 tests, each in its own batch. Part 3 adds 24:

- **Where it acts:**
  - the last solid block is ground, not water, a ladder or the air;
  - the clip acts outside and in the halls, not within a story, and not for a creative player or a spectator;
  - it keeps out of rooms that catch or cap falls.
- **The save outside:**
  - a fall that would kill is caught;
  - a fall that would not kill is not;
  - once a House day;
  - only the owner carrying it is caught;
  - far from the last block, they are set down on the first ground below them;
  - under a ceiling, they are not set on the roof;
  - a last block gone or built over is passed over;
  - below the floor, the line takes them back wherever their last block is, or to where they would wake;
  - the clip catches before the Strip;
  - an ender pearl's landing is not a fall;
  - golden hearts are counted.
- **The save inside:**
  - in the halls the House returns them to their door;
  - one day for both;
  - with no way back, they stay where they fell.
- **The client and the look:**
  - the save crosses the network whole;
  - about one save in four leaves the line taut;
  - the clip shows today's save;
  - the blink and the taut line have their shape;
  - the breath stops when the reader dies.
- **Logging out:** on the hull, and at the second clip, they keep their place.

## Rulings for the owner

Each of these was decided while building and can be changed:

1. **Where it acts in the House:** the halls and the great staircase only. Never within a story or its copy, never in a room that
   catches or caps its own falls, never in the finale.
2. **What it remembers:** the last solid block only where it acts, so a save can never set a reader down inside a story they are not
   in. The cost: a reader who last stood in a story and then falls in the world is set down on the ground below them instead.
3. **How far back:** 64 blocks, measured across the ground, however far they fell. The 64 is about how far a reader has gone. The
   cost: a reader who glides a long way down a slope is taken back up it.
4. **Flying into a wall** counts as a fall, so a glide that would kill is caught too.
5. **Ahead of the Strip and a totem:** the clip goes first. The Strip's day and the totem are left for other deaths.
6. **With no way back in the halls:** the fall is still caught and the day spent; the reader stays where they landed.
7. **Every save is marked on the client,** the one in the halls included: a second of nothing but their breathing.
8. **In the second's cut,** the menu's clicks are dropped too, and the breathing fades over its last quarter rather than stopping.
9. **The taut line** is drawn at full brightness, as Tether's lines are, not lit by the world around it.
10. **The breath on the death screen:** it stops when the reader dies. This was a deferred note from part 1.
11. **A pearl's landing is not a fall,** so a reader who pearls away at low health is not pulled back to where they threw from. The
    cost: a pearl's landing that kills is not caught.
12. **Golden hearts count** with health, so the day's save is not spent on a fall they would live through.
13. **The outside grounds:** the clip keeps out of the House's other dimensions, their ordinary halls included. Those halls are flat
    yards whose edges already catch falls. The cost: a lethal fall in an outside hall is not caught.

## Review fixes (December 15)

- The checklist's checks are done by hand in the airlock: a second hand on the ring tugs the line, a hand on a hatch finds the seal
  holding. The clip-on click is gone, since the helmet lets nothing in but the breathing.
- Half way along the hull something small comes loose and drifts off the side, once.
- At the far hatch the reader is told of "someone else's line", not told to take it, and the line waits until they have looked out
  along it to the door-shaped gap for a second.
- A closed node stands behind the far bulkhead. The hull has single plates down its middle, so both its edges are framed. The east
  rail by the far hatch is a plain rail now, and a hand on it still takes the line.
- The growl plays on the breathing's slider (players), not on hostile creatures.
- Tether is a door for one: friends at it are told so rather than led in.

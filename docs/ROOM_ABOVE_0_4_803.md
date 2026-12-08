# The Room Above (0.4.803)

The third hall from the owner's list of December 7 (`docs/OWNER_IDEAS_2026_12_07.md`). The owner's words: *"A low corridor beneath an
occupied room. Chair legs scrape overhead, footsteps cross, and plaster falls where someone stands. Later, the ceiling opens enough to
reveal the underside of furniture resting directly on it. No occupant appears."* The design is
`docs/superpowers/specs/2026-12-07-new-halls-and-hazards-design.md`.

## What a reader finds

The Room Above is a deep hall, dealt from depth 16 as often as any other deep hall. It is a dark corridor two blocks high that
dog-legs twice over about thirty-five blocks. Its ceiling is old lath and plaster. Over it is a real room, built and furnished but out
of reach.

**The steps.** Each reader has someone overhead. It is never a body, only a place on the corridor's line.
- It keeps about three cells ahead of the reader. Each cell it crosses is a footstep, with a little dust through the lath.
- When it stops, a chair scrapes. Where it stands, plaster dust falls now and then.
- If it stands in one place long enough, the ceiling under it cracks and stays cracked.

**Knocking.** Right-clicking the ceiling knocks on it.
- The steps stop. Nothing answers for a second and a half.
- Then they come faster, straight to stand over the reader. A chair is drawn up, and plaster falls on the reader.
- They stay over the reader while the reader shuffles about. Once the reader moves on, they go back to keeping ahead.

**Standing still.** A reader who stands still for ten seconds hears the steps come back and the chair drawn up right over their head.

**Being quiet.** A crouching reader is not followed. The steps wander off and never stop over the reader.

**The opening.** In the last stretch the ceiling has come down in five places. Through each hole is the underside of real furniture
resting on the floor above: a bed, a chair, a table, a rug.

**Nobody there.** A reader who gets up into the room above, by any means, finds it empty. A chair is pulled out, and the cup on the
table still steams.

## More than one reader

Each reader has their own occupant, which follows only them. Two readers hear two sets of steps. Steps together in one place in the same moment are heard as one, and no more than two steps or scrapes sound overhead at once
however many readers are below (`RoomAbove.LOUDEST`).

Each occupant keeps its own distance ahead, a step nearer or further than three, and now and then stops a moment before going on.
The knock, standing still and crouching work the same for all of them.

## Code

- `RoomAbove`:
  - the corridor's line, the holes, the occupant's rules (`step`), and what each tick sounds and looks like (`act`);
  - knocking, cracking, the steaming cup and the build.
- `LathCeilingBlock` (lath and plaster, `cracked`).
- The place `ROOM_ABOVE` (slot 266). `LabyrinthBuilder.VERSION` is 151.
- Textures and models are drawn by `tools/draw_december_halls.py`.

## Tests

`RoomAboveTests` has four tests:
- the steps keep ahead, with a step for each cell and a scrape when they stop;
- a knock brings them;
- standing still brings them, and crouching keeps them away;
- in the world: lath over the corridor, furniture over each hole, an occupant for each reader, a knock, a crack and the steaming cup.

Each test was seen to fail with its behavior switched off.

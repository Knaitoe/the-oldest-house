# The Delivery Passage (0.4.801)

The first of the six halls and hazards on the owner's list of December 7 (`docs/OWNER_IDEAS_2026_12_07.md`). The owner's words:
*"A narrow service corridor crowded with parcels on wheeled cages. Moving one cage opens the route but blocks a different doorway.
Behind the last cage is a room already furnished with the objects pictured on the boxes."* The owner also asked that the list focus
on interactivity. The design is `docs/superpowers/specs/2026-12-07-new-halls-and-hazards-design.md`.

## What a reader finds

- An ordinary hall, dealt from the first crossings until the halls turn to stone (depth 9), as often as the parallel passage.
- A service corridor two cages wide, with plywood underfoot and a strip of lights. Roll cages stand across it in rows, each stacked
  with taped boxes. The top box on each cage has a printed picture of what is inside: a lamp, an armchair, a clock, a kettle, a rug
  or a standard lamp.
- **Moving a cage.**
  - Right-click a cage to push it a block away.
  - Right-click it while crouching to pull it a block towards you.
  - A cage moves only along the corridor, into the side passages, or into the room's first row. It never moves into another cage, a
    wall or a person. If it won't go, the reader is told "It won't go." If they stand where it would come, they are told "Step back to
    pull it."
  - A moved cage stands in its new cell at once, so everyone bumps into it in the same place. It is seen rolling there from the
    cell it left over a quarter of a second, its wheels rattling. Pushed again before it arrives, it moves on from where it stands
    and is never doubled. If the server stops mid-roll, the cage is drawn again within a second.
- **The ways out.**
  - A side passage to the west door, and one to the east door.
  - At the end, past the last row, a small sitting room with the far door in its back wall.
  - A cage pushed out of its row to open the way goes on to stand in front of a side passage, and that door is shut off until the
    cage is moved again. Every way out can be reached from the start, and any arrangement can be undone by pulling.
- **The room** is laid out with what the boxes say, as if somebody lives there: an armchair on a rug, a lamp lit on a side table, a
  standard lamp, a kettle on a table, a clock on the wall. Nobody is there, and there is no note.
  It is already lived in: a book lies face down on the armchair's seat, a throw hangs over its back, both in the light of the lamp
  beside it, and the clock is going, a quiet tick each second heard only in the room. The book and throw are only seen, not stood on
  or picked up, so the room's floor and the route through it are unchanged.
- **Shared.** The cages are blocks, so every reader sees and moves the same ones. They go back where they started when the hall is
  rebuilt, and once nobody has been in the hall for a minute.

## Changes

- New block `delivery_cage` (`DeliveryCageBlock`), drawn by `tools/draw_december_halls.py`.
- New place `DELIVERY_PASSAGE` in slot 264, built and run by `DeliveryPassage`.
- `LabyrinthBuilder.VERSION` is 149.

## Tests

`DeliveryPassageTests`:

- `everyWayOutCanBeReached`: searches every arrangement of the cages.
- `cagesArePushedAndPulled`
- `theRoomHasWhatTheBoxesSay`: also the book and the throw on the armchair, once each after a rebuild
- `anEmptyHallPutsItsCagesBack`
- `aCageIsSeenToRollIntoPlace`: the cage stands in its new cell at once and is drawn rolling there; a second push before it arrives
  is not doubled; once there, nothing is left of the roll.

All four were seen to fail with the behavior switched off.

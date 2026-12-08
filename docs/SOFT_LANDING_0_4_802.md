# The Soft Landing (0.4.802)

The second hall from the owner's list of December 7 (`docs/OWNER_IDEAS_2026_12_07.md`). The owner's words: *"A corridor carpeted over
missing floorboards. Carpet depresses underfoot; loose edges reveal the gap. Players test footing with dropped objects and cross using
the surviving joists. A fall leads into a cramped maintenance route rather than an automatic death."* The design is
`docs/superpowers/specs/2026-12-07-new-halls-and-hazards-design.md`.

## What a reader finds

The Soft Landing is a mid hazard, dealt from depth 10 as often as the steam walk. It is a stone corridor five wide, carpeted wall to
wall, under a plank ceiling and bare bulbs.

**The floor.** Over the middle sixteen rows the boards are gone. Only joists are left under the carpet:

- two lines that bend left and right as they go, one of which stops short;
- a few ends that lead nowhere.

No straight line along the corridor is all joist.

**The carpet.**
- Over a joist, it holds.
- Over nothing, it sinks under a reader with a soft sound and a creak, dust comes up through the weave, and their feet slow as it
  gives; half a second later it tears. None of it carries far, so the carpet has to be read where a reader stands.
- A reader who runs onto it goes through at once.
- Torn carpet stays torn until the hall is rebuilt, so the next reader sees where someone went through.

**Reading it.**
- *Dropping things.* Anything dropped on the carpet over nothing sinks and leaves a dark dimple for good. It does not tear the carpet.
  Over a joist, it lies flat.
- *Loose edges.* The carpet's edge along either wall lifts with a right-click. The whole row turns back for five seconds, showing
  joist or nothing underneath.

**A fall.**
- A fall drops the reader four blocks into a crawlway under the corridor: two high, with a chain run along the wall and one caged lamp.
  It costs half a heart at most, and never the last. The cap is the hall's own (`SoftLanding.fall`, on every fall that ends under the
  corridor), so a run, a jump or a long drop costs no more than a step.
- The crawlway runs north to a ladder up through an open hatch beside the far door. It is longer and darker than the joists, and it
  never sends the reader back.

**The mark.** The trial's mark is "the carpet over nothing", earned at the far door by either route.

## Changes

- New block `soft_carpet` (`SoftCarpetBlock`).
- New place `SOFT_LANDING` in slot 265, built and run by `SoftLanding`. It is ticked by `HallwayHazards`.
- `tools/draw_delivery_passage.py` is now `tools/draw_december_halls.py`, for every hall on this list.
- `LabyrinthBuilder.VERSION` is 150.

## Calls made without the owner

- The design asked for two marks, *crossed* and *fell through*. There is one mark, as for every other trial. Each reader's own route is
  kept beside it (`SoftLanding.route`, "crossed" or "fell", and how often each), and the mark is the same either way.

## Tests

`SoftLandingTests`:

- `theJoistsBendAcross`
- `theCarpetGivesOverNothing`
- `droppedThingsShowTheGaps`
- `theEdgeLiftsItsRow`
- `aFallLandsInTheCrawlway`

Each was seen to fail with the behavior switched off.

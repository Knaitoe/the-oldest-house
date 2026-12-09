# December follow-up: release verification

Base: a0581f425d534c93223f02e8ca235db7b28deb92. Code changes require a green CI run before merge.

## Implemented
- Good Night Out: UUID per evening (legacy jackets no longer qualify), safe crate/table placement, line-of-sight at charge and pounce contact.
- Fire Doors: use the same safe closure for reset as for ordinary play.
- Delivery Passage: search by cage arrangement and reachable component, settle orphaned display copies; preserve rapid pushes by replacing the prior rolling display, never duplicating it.
- Night Collection: collect surviving display parts before rebuilding the truck.
- Moving Day: discard stale breadcrumbs rather than teleport a stuck piece through the flat.
- Shared resets: short-lived chunk tickets on active return while pending; no permanent force-loaded chunks.
- Starward: require checkpoint deck traversal in sequence for ranking, with clipping still optional; reject flight/elytra/riding/spectator ranking, collision-check moving pads; keep tick-based clocks; reduce star frequency.

## Native verification still required
- At low server view distance, unload a damaged shared scene, wait for reset, re-enter; verify each chunk and its entities loads, reset finishes, and new play starts. Repeat on server restart.
- Keep an actual jacket through two natural reset cycles, compare old/new; test a player behind a solid partition during charge/pounce; try occupying each crate destination and a table's new collision shape.
- Occupy a fire doorway at reset; test a companion, two players and eventual closure. Simultaneously push cages on both sides, reconnect mid-roll and restart mid-roll.
- Remove one truck display, reload the street, count surviving parts; check parking and panel interactions with multiple readers.
- Drag every furniture type through doorways and stair landings with one, two and three players; verify no clipping and that reversing frees a snag.
- Complete Starward without clipping but visiting the pads; skip a deck, fly, and attempt direct finish; verify only valid routes rank. Jump at platform movement, block destinations, reconnect with two competitors. This is route validation, not protection against privileged commands or all modded movement.
- Uninterrupted single-player and multiplayer playthroughs of December halls and all three stories; listen for cue intelligibility and validate personal accounts.
- Good Night Out native visual proof and full playthrough: human coat removal and glass catch, feet/hand grounding, stalking, lope, pounce telegraph, lateral hop, Ruth reach and escape, destruction/audio timing.
- Pinehook: television footage, sound cue sync, faces and boat. Tether: tether connection at extreme look angles and in third person. Until Evening: group sleep and daily event order.

Do not mark visual or live-play acceptance as passed from static inspection or successful compilation alone.

## Additional follow-up
- Added an unaccelerated Good Night Out phase-sequence GameTest, real reset-and-return jacket test, native line-of-sight contact regression, parked truck display recovery regression, and a missing-chunk ticket integration test. These are automated tests, not human visual judgments; CI must verify them.
- Daniel now maintains his whimper for its intended duration, hops aside only in response to an actual look, and records visible recognition rather than merely nearby recognition. Club music stops for a departing reader.
- Cages refuse to move into boats or minecarts as well as living bodies; parked trucks check their display assembly each tick.

- Added a native crate-destination occupancy case, a blocked moving-pad case, and a three-player leaderboard regression. Starward reads actual saved platforms rather than a stale cache, and skips unloaded lanes. Existing rapid cage-push behavior is preserved for compatibility.

- Daniel's prodrome now explicitly releases him from the chair and walks him to the dance floor following the seated heightened-senses/glass-catching sequence, before resuming the partner dance. Added a regression requiring observed upright aisle movement, floor arrival before dialogue, and the coat left on the chair.

## CI repair after 7fa391c
The two runs compiled but reported late floor arrival, a furniture fixture that teleported through a partition, a rules-card text mismatch and native font overflow, and a skipped Lowry killing. The personal-client job separately failed to download Gson (Maven HTTP 429). The follow-up gives Daniel a collision-checked central aisle route and holds dance dialogue briefly for arrival; shortens the rules card without removing ranked traversal; runs the furniture test along actual door/stair geometry and improves breadcrumb recovery; and prioritizes owed Lowry events rather than losing them to an expired nominal hour. All corrections require new CI verification.

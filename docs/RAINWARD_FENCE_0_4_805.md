# The Rainward Fence (0.4.805)

The yard hazard from the owner's list of December 7 (`docs/OWNER_IDEAS_2026_12_07.md`). The owner's words: *"Wind drives rain through a
line of fences. Something heavy moves through the vegetation whenever the gusts rise. Players advance between solid windbreaks, using
flattened grass and rattling wire to judge its approach. The shelter ahead must remain visible."* The design is
`docs/design/specs/2026-12-07-new-halls-and-hazards-design.md`.

## What a reader finds

The Rainward Fence is a yard hazard, dealt from depth 6, outside like the other yard stretches. Through a gate in a hedge lies a field
about forty long. It is crossed by five lines of barbed wire on posts, with long grass between them.
- Each line has two or three windbreaks: board panels two high and three wide. Each has a gap laid open in the wire beside it.
- A crouching reader can also get through the wire anywhere.
- At the far end is a lean-to of boards with the onward door in its back wall. It is lit, and its lamp stands high on a post. None of
  the windbreaks stand across the middle of the field, so the lamp is seen from the gate.
- It rains throughout.

**The gusts.** Calm and gust alternate.
- A calm lasts eight to fourteen seconds, never the same twice.
- Then the wind rises and the wire starts to sing. A second and a half later the gust comes, and it lasts four seconds.
- During a gust a reader in the open is pushed back toward the gate. A reader in the lee of a windbreak, just behind its boards, is not.

**Telling them apart.** Each phase looks and sounds different, and in the wind, being out in it differs from being behind boards.
- Calm: light rain and nothing else.
- Rising wind: heavier rain. Bits of grass lift and go downwind toward the gate, more of them in the open. The wire sings louder and
  higher as the warning runs on.
- Gust, in the open: sheeting rain, leaves and torn grass going past at head height, and the full roar of the wind.
- Gust, behind boards or under the lean-to: lighter rain, leaves going over the top, a muffled roar and the boards knocking.
- The shelter's lamp stays lit through all of it.

**The heavy thing.** It is never seen. During a gust it moves through the grass, a step every three ticks, curving toward the nearest
reader in the open.
- The grass it goes through is laid flat. That track stays through the next calm, so it shows where it went and which way it was
  heading. The track stands up again when the gust after that one ends.
- Wire it brushes rattles and sheds water.
- At calm it stays down where it is, and it starts from there at the next gust.
- If it reaches a reader in the open, it knocks them down, back to the last windbreak they stood behind, for two hearts and never the
  last. A reader behind a windbreak is never reached.

**Shaking a line.** A right-click on the wire shakes the line, and it rattles along its length. At the next gust the heavy thing goes
to that line first. Once there, it turns toward the nearest reader in the open. One reader can use this to draw it away from another.

**Put back.** Once the field has been empty for ten seconds, it is put back: the grass stands, the heavy thing is back where it
starts, and it is calm.

## More than one reader

The field, the gusts and the heavy thing are shared. It goes for the nearest reader in the open. A shaken line draws it for everyone.
Each reader's last windbreak is their own. Each reader is sent their own rain, debris and wind for where they stand, so two readers
side by side, one in the open and one behind boards, see and hear different weather.

## Code

- The gust is sent as every wind of the House is ([winds and currents](WINDS_AND_CURRENTS_0_4_836.md), 0.4.836): a player's own steps stay their own.
- `RainwardFence`:
  - the field and the shelter;
  - the gusts, the push, the heavy thing's steps, the flattened track, the rattling, the knockdown and the lure;
  - putting the field back.
- It is ticked from `HallwayHazards`.
- Shaking a line is a right-click on the wire, which is the pasture's `TheListBlock`.
- The grass is the yard's own `YardBlock` grass.
- The place `RAINWARD_FENCE` (slot 268). `LabyrinthBuilder.VERSION` is 153.

## Tests

`RainwardFenceTests` has these tests:
- telling the weather apart: calm, the rising wind and the gust each give a different cue, in the open and in the lee, and the lamp stays lit;
- the field: boards, wire, gaps, grass, and the lit shelter seen from the gate;
- the gusts: calm, then warning, then a gust that pushes only the reader in the open, then calm;
- the heavy thing: it comes toward the open reader, the grass is laid flat, the knockdown is back to the last windbreak for two hearts,
  the track stays through the calm and then stands up, a reader in the lee is never reached, and it never takes the last heart;
- a shaken line draws it first, then lets it go.

Each test was seen to fail with its behavior switched off.

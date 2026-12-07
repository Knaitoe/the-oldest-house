# Playtest fixes (0.4.787): the arms, and Tether's rail and walls

The owner's notes of December 7, on the reader's own arms in first person and on Tether's walk. A Tether station built before this
version keeps its one rail and its one-block plates until it is built again; nothing standing is rebuilt.

Protocol 223: Tether's solid blocks carry which piece of a plate they show (`TetherBlock.PIECE`), and the bulkhead has a new part,
its foot. A client and a server must both be 0.4.787.

## The arms

> "I really need you to find a way to improve the first person arm animations, for both the dance in the personhood vignette and
> the moonwalk in tether."

Both are now drawn the same way (`client.DanceClient.drawArm`, `DanceClient.Reach.toward`). The player model's own arm is drawn
at its own size. Its hand's tip is set on a point in the world, and the arm runs back from it toward an elbow in front of the
reader, stretched to fit if it must be. The arm always comes up into the view from below, never in from the side, and it is kept
where the world puts it while the view turns.

### Tether: hand over hand on the rail

Before, the reaching hand went out ahead and over to the rail, closed, and drew back toward the reader as the body came on, as if
it were pulling at the air. Now each hand closes on the rail's bar at a point along it and stays there, held in the world, while
the body comes on past it (`client.TetherHands`). So the hands go over each other along the rail:

- In a reach, the hand furthest behind lets go. It comes up off the bar, in over the walkway and forward. It closes on the bar
  again 0.7 blocks past where the body ends the reach. The other hand holds where it is all the while.
- Turned round, the hand that led is now the one behind, and it moves first.
- Standing still beside the rail, both hands take hold of it: the near hand 0.2 blocks ahead and the other 0.7.
- A hand left more than 1.9 blocks behind lets go and takes hold again beside the body.
- More than 1.15 blocks across from the rail, the hands let go of it and hang at the reader's sides.

How far the hand lifts at the top of a reach, and how far in, are `TetherHands.LIFT` (0.65 blocks) and `TetherHands.IN` (0.35).
The hand comes in over the walkway so it is never seen out over the drop.

### The dance: the reader's arms on the partner's shoulders

The hold at the shelter's dance was the reader's hands at the partner's waist. At arm's length the partner's waist is below the
view, so a reader looking at their partner saw none of their own arms. They saw only the partner's arms, raised toward them.

**My call:** the two have changed holds. The reader's hands rest on the partner's shoulders, and the forearms come up from the foot
of the view either side of the partner's face. The partner's hands are at the reader's waist (`client.LiteraryRenderers`, the
`DANCE` gesture). Seen from outside, the reader's own arms are raised all but straight ahead (`DanceClient.pose`). The hands still
follow the partner as they sway.

## Tether: a rail on the right

> "there's also not a railing to the right?"

The walkway now has a handrail along its east edge as well as its west (`TetherSite.RAIL_EAST_X`), from the outer hatch to the far
hatch. The second clip stays on the west rail, and the reel is unchanged.

On the hull the keys to the sides now do something (`client.TetherClient`):

- Left or right takes the reader over to the rail on that side as they face. Walking out, right is the east rail; coming back, it
  is the west one.
- Until either key is pressed, the reader keeps to the nearer rail. Standing as near to both, they keep to the west one, the
  line's.
- The reader keeps 0.6 blocks in from the rail they hold, and is drawn back to that while moving along it.
- Going across, the hands let go of the old rail first. They take hold of the new one once it is in reach.
- On a station built before 0.4.787, which has no east rail, the reader keeps to the west rail whatever they press.

## Tether: the walls

> "the repeated textures for the walls in tether also look poor."

Every block of the hull showed the same plate, framed and riveted round its own edges. So a long run of them read as a grid of
tiles, and the bulkhead's warning stripes ran across every block of it. Now:

- the hull and the module's inside walls are laid in plates two blocks by two, so the seams and rivets come every two blocks;
- each plate is drawn whole and cut into four pieces, and each block shows the piece for where it stands (`TetherBlock.PIECE`,
  `TetherSite.piece`, `TetherSite.shellPiece`);
- the hull's plates are laid from the west edge and the far end, and the inside walls are laid to match the hull outside them;
- the plates are plain between their seams;
- the inside panels have a recessed field, fasteners at their corners and a stenciled label too small to read;
- the bulkhead at the far end has its stripes only along the foot of its row at the hull's height (`TetherBlock.Kind.BULKHEAD_FOOT`).

The one-block plate is kept for the column over the far hatch and for blocks laid before. The art is drawn by
`tools/draw_tether_art.py`.

## Seen in a live client

`tools/run_arms_proof.py` runs a server and one real client under a virtual display (`gradle -ParmsSocketSmoke`;
`gametest.ArmsSocketProof` on the server, `client.ArmsSocketClient` on the client). The frames are written to
`build/arms-live-proof`.

On Tether's hull the client walks in these windows, with the reach's tick and where each hand holds written beside every frame:

1. standing still;
2. along the west rail, looking ahead;
3. along the west rail, looking down at it;
4. stopped;
5. over to the east rail with the right key;
6. along the east rail;
7. back the way it came.

On a lit floor with a dance partner from the shelter, it looks at the partner's face, a little down, down at their waist, and off
to one side.

What the frames showed, and what was changed before the commit:

- The hands were missing at first. Hiding the interface for clean frames also hid the hands, so the proof now hides only the
  game's own HUD.
- The arms came in from the left edge of the view; they now come up from below.
- A hand far ahead was cut off at the bottom of the view; it now closes nearer, after going out high and ahead.
- At the top of a reach the hand hung out over the drop; it now comes in over the walkway.
- The dance arms were too large and passed close by the eye. The elbows are now lower and further forward, and the hands a little
  further apart, clear of the partner's head.

Still to watch in play:

- Looking well down at the partner's waist, the reader's own upper arms fill the top corners of the view as large dark shapes. That
  is where they would be. They are large because they are close.
- How the hands look with a slim skin. The proof's reader has the wide one.

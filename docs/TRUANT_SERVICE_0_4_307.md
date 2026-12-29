# Johnny Truant's service halls (0.4.307)

The owner's "Johnny Truant · Encounter Pairs" asks for three places in each part of the labyrinth where a reader can be glad to see
him and later dread him using the same object. The early domestic pairs are already built: bread, thermos and held door
(0.4.264-0.4.301). This release adds the **middle stone and service halls'** three. The deep "missing sentence" pair and the three
outside pairs (toolshed, barn lantern, stock gate) are still to come.

## Dealing

- `TRUANT_CHALK` (slot 183), `TRUANT_KNOCK` (184) and `TRUANT_LIFT` (185) join `TruantPlaces.PLACES`, so they share the one Johnny, his record, the five-crossing weighting and the short gap between his halls.
- `TruantPlaces.dealt(depth)` offers them only from the stone halls (`STONE_DEPTH`). The domestic three are offered from the story depth, as before.
- Layout 94. `LabyrinthPlaces.MAX_COLUMNS` goes to 24 because slot 185 needs a twenty-fourth column at the lowest manor heights. Earlier slots never move.

## The turns

`Truant.Turn` gains ARROW, KNOCK and BRAKE, each place's hostile turn. They are chosen exactly as his others (`Truant.choose`):
- only for a reader past twenty passes with a history with him;
- never while anyone under twenty passes is in the place (the turn becomes a claim);
- each harm recorded (`Harm`, `HarmAt` and a count), so later meetings can answer for it, and he can still help afterward.

## The chalk arrow

A service junction:
- a corridor north;
- a cross passage;
- the west branch: the pipes run down it, an iron gutter drains into it, and it steps down a yard in;
- the east branch: dry, no pipes, narrowing to one wide and two high, then the floor ends over a sump (a four-block drop, with a ladder and a nook back to the passage).

**Help:** as a reader comes to the junction he chalks an arrow on the north wall toward the west branch: "That way. Where the pipes go. The other one drops." `HELP_CHALK`.

**Turned (ARROW):** he rubs it out and draws it toward the drop: "Not that way, not tonight. This way. Quick." The pipes, the gutter and the step still give the true way away. A fall into the sump is kept against him (`Arrowed`).

## The pipe knock

A corridor north, a blind elbow west, a branch north to the way on. A cast-iron steam main runs the whole way and repeats an eight-second cycle:
- 1.5 s shivering: the whole pipe blurs, rattles and smokes, visible all the way back up the corridor;
- 1.5 s venting across the corner: steam that scalds anyone in it, 1.5 hearts every half second;
- then quiet.

**Help:** from round the corner, out of sight, he knocks three on the main just after it goes quiet. A reader can knock back on the pipe and he answers when it is clear. `HELP_KNOCK`.

**Turned (KNOCK):** the same three knocks just as the shiver starts. A scald in that meeting is kept against him (`Scalded`). A reader who waits at the elbow and watches one cycle sees the lie.

## The lift brake

A stair climbs from the door to a landing eight blocks up. A three-by-three shaft drops to the passage on, beside a ledge cut into the shaft wall at the sill.

**Help:** he holds the brake. Once everyone who is up there is aboard he says "Everyone in? Going down." and lets the car down a block at a time, carrying them. Empty, it goes to whoever waits for it, on the landing or at the foot, and with somebody at both ends to and fro between them, five seconds at each. `HELP_BRAKE`.

**Up again** (0.4.851): whoever steps onto it at the foot is taken up. It does not set out to take anybody back where they have just come from: as long as whoever has come with it stays on it, it stays there with them, and only takes them along once somebody else steps on. Whoever comes back into the game on it is left there at the foot, and let down from the landing. Before 0.4.851 the car had left the foot only empty, for somebody on the landing, so that nobody came back up with it; and one reader at the foot had kept it at the landing with all the others.

**In the shaft** (0.4.851): it comes down onto nobody. With somebody in the pit it hangs over them, high enough for them to climb out under it, and comes the rest of the way once they are out. If they are still there after five seconds it goes up again, with whoever is aboard, or empty to whoever is on the landing, waits there with them until the pit is clear, and comes down again. Nor does it set out empty from somebody on the landing while somebody else is in the pit, who hears what keeps it up there. Somebody who has quit the game in the pit may come back to it with the car down on top of them, where they can only lie flat: it goes up off them, to where it hangs. A torch that a reader has left on the car or in its way comes off and lies on its floor for them to pick up, and an arrow chalked on the car goes with it. So does a dog or a cat that has been told to stay there; one in the pit is on the car's floor once it is down. And a ride that a stop of the world cuts off goes on the way it was going.

**Back in the game** (0.4.851): whoever quits on the car at the landing is over the open shaft if it has gone down by the time they come back. They are set onto the landing, and so is whoever comes back in the ledge without the car in front of it. Before 0.4.851 they had fallen the eight blocks. Whoever walks or hops into the open shaft still does.

**Without him** (0.4.851): the lift goes by his clock, and he is in one of his halls at a time. While somebody keeps him in another it stays where it is. But nobody has to wait for him in the shaft: it goes up off whoever comes back into the game under it, and on with whoever comes back on it between its ends.

**Turned (BRAKE):** as the one he wants crosses the sill he lets go: "Mind the gap."
- as long as they are up there and have not crossed it he keeps the car at the landing: whoever is on it waits there with it, and nobody at the foot is fetched;
- if they are on the car already, because they did not wait for it to be all the way up or have come back into the game on it, he lets go after three seconds (0.4.851). Whoever he has only just brought up from the foot he helps like anybody, until they step off;
- the car lurches (half a second, enough to step back or onto the ledge), then drops;
- whoever is aboard rides it down unhurt;
- the one at the sill is not carried and falls after it, which is kept against him (`Dropped`);
- the brake on the car itself, thrown by anyone aboard, stops it where it is.

**The car's own brake** (0.4.851): set by anyone aboard, it holds the car wherever it is, in the shaft and at either end, until a hand eases it off. Then the car goes on the way it was going, gently. Only off somebody in the pit does it go up with its brake set; whoever is aboard hears why, and the brake holds it there. It holds only as long as somebody is aboard: whoever waits at the other end cannot get at it, and a brake that somebody has left set keeps the lift from nobody. Before 0.4.851 it had stopped only the drop, and a car stopped like that stayed in the shaft with whoever was on it.

## Assets

- `tools/draw_truant_service_fittings.py` draws the `truant_fitting` block in vanilla's manner: chalk arrow (bare, left, right with a smudge), steam main (still, shivering, venting), landing brake and car brake (off, on), car platform.
- `tools/generate_truant_service_audio.py` makes six subtitled cues: chalk, knock, rattle, hiss, brake, lurch.
- Both are checked in CI.

## Tests

`TruantServiceTests` (exploration):
- the arrow drawn for help, kept as a claim with an early reader present, turned when alone, and the sump fall recorded;
- the knock in the quiet, the shiver on the corridor's pipe, the scald as the hall's own in a helpful meeting, and as his when turned;
- the lift held and let down with two readers, returning for the landing, let go at the sill with the friend riding it, the target's fall recorded, and the car's brake stopping a second drop;
- since 0.4.851, on foot: down, off, back on and up again to the entry; the car coming down empty for whoever is at the foot; a car stopped in the shaft, and a ride cut off there, going on, down and up; the car hanging over somebody in the pit, going back to whoever is on the landing, and going up off somebody who comes back into the game under it; its own brake set at both ends, as he lets go, and left behind on an empty car; a hop from the ledge onto it; riders in the corner by the chains, half in the ledge's opening, and in the middle of a jump under the ceiling; torches in the pit, on the wall and on the car; an arrow chalked on its floor; and two readers going to and fro, one always at the end where the car is not;
- and also since 0.4.851, whoever quits and comes back: under the car with its brake set, over the open shaft, in the ledge, in the air under the car, with its floor around their feet, on it at either end, and under it and on it in the shaft while he is in another of his halls; the one he wants on the car before it is up; whoever stands where the car comes down and hears why it does not; whoever goes into the open shaft themselves and is not set back; and a dog told to stay, on the car and in the pit.

Test players do not simulate their own gravity, so the target's fall down the empty shaft is applied as vanilla fall damage. All 105 exploration cases pass locally.

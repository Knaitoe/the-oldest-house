# Playtest notes, December 8 (0.4.811)

The owner's third list of notes, with what was done about each.

## Waxworks

- "the modeler and his partner in waxwork are dropped into the witch pose. Why?" Each scene that poses its own cast numbers its
  gestures from one, and the renderer keeps a list of those scenes so that a number is not read as one of the shared poses. The
  waxworks was not on it. The workshop pair's WORKING pose is five, which is also Costume Night's crawl (the Lake Witch on all
  fours), so the crawl was drawn over their pose. The waxworks is on the list now. Test: `theMuseumItsGalleriesAndItsFigures`
  checks that every figure keeps its own pose and is neither crawling nor reaching.
- "Informational plaques need to face player/guests in waxworks vignette". The plate leaned the wrong way, its engraving tilted
  toward the floor, and it stood a hand high. Each plaque is now a reading stand at the height of a visitor's hand, its plate tilted
  back so the engraving looks up at whoever stands in front of it.

## Pinehook

- "Not able to use oars with oarboat?" A fitting's own right click ran before the thing in the hand and answered every click. The
  rowboat said "No oars in it." and the oars were never offered, and the same went for the key or the boat hook on the safe and the
  paddle in the boat. The tests called the oars' use directly and missed it. A thing in the hand is now offered to the fitting
  first. The tests now click the way a player does (`theBoathouseAndTheBoat`, `theNightTurnsCasey`).
- "water sucking the boat in lol". The rowboat's cells were dry holes in the lake, the water drawn round them like a glass box, and
  the hull sat below the waterline. The boat's cells now hold the lake's water, and the hull floats with its gunwales above the
  surface. Water still never flows into or out of a fitting.
- "Randomly discolored wall?" The inside walls ran into the outside ones, leaving a birch stripe down the spruce at each end of the
  living room's back wall and in the back wall. They stop at the outside walls now. Test: `theWeekendOpensAndThePrankGoesWrong`.
- "Make sure scene is actually set to night when casey's plan goes into action." The lake's sky was fixed at dusk for the whole
  weekend, through midnight and first light. Pinehook now keeps its own hour (scene clock 23, sent to each reader as
  `PinehookTimePayload`): late afternoon as they arrive, dusk through the evening, full dark from the moment the lights go out for
  Casey's scare through the night and its crisis, and first light at dawn. The sky draws in over about a minute rather than cutting.
  Test: `theWeekendOpensAndThePrankGoesWrong`.
- "Poor textures from pinehook". The floodlights floated over their posts. They now stand on a stem and yoke, with a ribbed
  reflector and a steel housing in place of the flat black box. The lawn's square patches of dirt, one cell in seven, are down to a
  worn patch here and there, and the open grass has tufts and ferns. Evidence, the tape player and the torchlight still go down
  where a tuft is (a tuft gives way).

## Tether

- "Tether doesn't seem to complete properly." The walk had no clear end: at the far hatch nothing said what to do, and the second
  line could only be taken from one rail. The far hatch now says it is sealed and that the second line is clipped to the rail beside
  it; there is a clip on both rails there, and using the far hatch itself takes the line too. The checklist on the airlock wall says
  the same in its last two lines.
  Tests: `theEndOfTheWalkIsFound`, `theReaderClipsOnByHand`.
- "ensure it's actually connected to the player. ensure the player can actually manually connect it at the start". The reader now
  clips on by hand: a ring on the post beside the airlock's outer hatch, and the hatch will not cycle until their line is fast. From
  then on their line is drawn from a ring at the front of their waist: to the post in the airlock, then to the nearer rail on the
  hull. Other readers out on the hull have their lines drawn too.
- "The tether itself does not look good during the vignette." The line was a flat, two-sided ribbon. It is now a round strap,
  shaded by the station's sun, pale webbing with a safety-orange tracer every half block, and it hangs in a smooth curve.
  The proof (`gradle runClient -PtetherSmoke`) has a panel for it.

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
- "Pinehook npcs should use facial/speaking animation system that's already wired elsewhere". Casey, Jude, Nina and Len now
  have the painted faces the Pell house's people have: each blinks on their own clock, their mouth goes while a line of theirs is up,
  and each has three looks (Casey grins, turns cagey, is afraid; Jude is easy, wary, in pain when cut; Nina is quiet, set with the
  knife, afraid; Len is smug, sour, afraid). The masked figure and the one in the coverall show no face.
- "Try to animate actual short flicks there, similar to how the jaws parody worked?" The television plays each film as a short
  looping clip on a tape: Casey's wedding film (the groom trips into the cake, the bride doubles up laughing, confetti) and the
  rented slasher (a girl on the shore at night, the masked figure behind her, the knife, the scream, black). It is a
  clip of 48 frames drawn over the screen from the world's clock, a frame every four ticks, so every reader at the set sees the same
  frame. Each film has sound cues on its beats, through a small speaker: an organ, the trip, the cake, the laugh; crickets, a
  drone as the figure comes, the knife, the scream. Each cue has an "On the television:" subtitle. The proof
  (`-PpinehookSmoke`) shows the four faces in each look, speaking and blinking, and frames of both films with the cue frames
  marked.
- The boat's model parts were being raised twice where the bow and stern share them, which put them outside the allowed bounds,
  and the boat failed to load. Each part is now raised once, and the draw tool checks that every part is in bounds.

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

## Moving Day

- "Furniture in moving day should be able to be physically dragged through the house. A second or third player should be able to
  help the first player. I'm not sure why it shrinks like this in the truck." A lifted piece no longer goes into the hand as a small
  item (that was the shrink: the item drawn close to the camera looked big, then the real piece in the van looked small). It is out
  in the world at its own size, pulled along the floor just ahead of whoever lifted it, turning as they turn. It catches on walls
  and door frames, follows the carrier's own steps round a corner, goes up and down the stair, and comes free if it is truly stuck.
  Another reader takes hold by using the piece (or the carrier, as before), and it travels between everyone holding it; up to two
  helpers share the weight. The carrier sets it down by using it in the van, or where it stood.
  Test: `aPieceIsDraggedThroughTheFlatAndHelped`.

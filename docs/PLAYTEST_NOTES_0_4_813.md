# Playtest notes, December 8 (0.4.813)

The owner's notes after A Good Night Out and Tether, with what was done about each.

## A Good Night Out

- "daniel's animations are still fucked once he takes his coat off". With the jacket over his chair he spends the rest of the
  turn bent over with his back gone (the BACK act), and that pose held his right arm straight out in front of him while he leaned
  over it, which read as broken. He now stands bent at the hips with his knees soft, one hand pressed to the small of his back
  and the other on his thigh. When he catches the falling glass he brings it in and looks at it before he sits; before, the arm
  stayed out. The proof has a page for him in his shirt (`daniel-shirt.png`).
- "the beast's walking animations suck too... he should be fast, agile. he should stalk and pounce, jump around."
  - **Grounding.** Every beast pose is now set on the floor: the hips sit where the longer leg reaches it and the feet are flat.
    Before, the stalk and the wind-up lifted his hips while bending his knees, so he floated. If a hand would go through the
    floor, its elbow bends until the claws rest on it.
  - **Walking.** He walks low, with the weight forward, the shoulders rolling against the hips and the head level. Standing, he
    is never quite still: the fingers work and the head ticks round at small sounds.
  - **Stalking.** While he can see someone, he creeps toward them low with his head dead still, to spring or to charge. When he
    can't see them, he lopes to them on all fours (a new act, LOPE), faster.
  - **The pounce.** Between three and eight and a half blocks from someone he can see, he gathers himself on his haunches and
    springs (a new mind and act, POUNCE). The world's own physics carries the leap, so every reader sees the same one, and
    whoever he passes through is struck.
  - **The hop.** Watched as he comes on, he hops aside out of the line someone is looking along, then comes on again (HOP).
  - **Faster and nimbler.** His speed is up a fifth, he steps up over a block, and he is back on his feet sooner after a lunge.
  - The proof's new page is `daniel-moving.png`. Test: `itPouncesOnAReaderNearby`.
- "Daniel should be able to break the bar itself too". The bar is now four breakable runs, each with the glasses standing on
  it. Someone behind the bar is not safe there: he comes at the bar and tears up the run nearest them, the glasses breaking with
  it, rather than going round to the gap. His charges and his frustration break it as they break the rest. What is left lies low
  (`bar_1_v0` to `bar_1_v3`, drawn by `tools/draw_good_night_out.py`), and the bar is put back whole with the room. The runs come
  last in the club's list of groups, so a room saved before this keeps its other groups' places. Test:
  `itTearsUpTheBarToGetAtSomeoneBehindIt`.

## Every story

- "ensure vanilla minecraft music can't play during the vignette". The game's own music manager is told to pick nothing anywhere
  in a story, inside or out (`LiteraryRooms.quietsMusic`, `client/VignetteQuiet`), and a track already playing when a reader steps
  in is stopped. The stories' own scores, tapes and radios are sounds of their own and play on. Test:
  `theGamesMusicIsKeptOutOfEveryStory`.

## Tether

- "the tethers still not connected to the player". In a reader's own eyes no body is drawn, so a line ending at the harness ring
  at their waist seemed to stop in the air in front of them. In first person their line now comes up from just under them, from
  below the bottom of the view, the way a held lead does, so it runs out of sight into them wherever they look. Seen from behind,
  or by anyone else, it still runs from the ring.
- "it also shouldnt hop from railing to railing based on the player's proximity". Every line is clipped to the west rail and
  stays there, its clip sliding along with its reader, whichever side of the walkway they cross to. The east rail is for hands.

## Until Evening (Lowry)

- "maybe have whatever the day's event is trigger when a player tries to sleep? then if all events are ran for the 'day,' then
  they can sleep?" Lying down across the chairs with one of the waking day's events still to come (the loudspeaker, the midday
  meal, the carrying, the count, the day's beating or theft, day 17's leaves and cutting) no longer sleeps through it. The day goes
  on to that event's hour at once, for everyone in the copy, and the reader stays up for it. Once nothing is left to come that
  day, lying down sleeps as before (`LowryDay`). Test: `lyingDownBringsOnTheDaysNextEvent`.

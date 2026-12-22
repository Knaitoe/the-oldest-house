# The Night Collection (0.4.809)

The last of the three vignettes from the owner's list of December 7 (design:
[superpowers/specs/2026-12-07-three-vignettes-design.md](superpowers/specs/2026-12-07-three-vignettes-design.md)). The reader comes out
onto one side of a residential street at night. Something is put out by every porch, and a refuse truck is working its way down. The
collectors are careful with every bin and every gate. Each time the hopper shuts, something inside the truck answers the house.

It is dealt from return depth 6 to a reader who has crossed the yard at least once. It is a Witness source of the understanding kind:
pool 101, quota 33, three endings.

## The street (`CollectionSite`)

- The reader comes in through a gap in a brick wall at the east end. The street runs west.
- Seven terraced houses stand on the north side. Each has a low garden wall with a shut gate, a tiled path, a porch light, a little porch
  roof on two posts and an iron door. Some windows are lit.
- By every porch is a wheeled bin. Beside it is the house's thing put out: a black bag, a broken microwave, a rolled carpet, a standard
  lamp, a child's car seat, a box of plates, a fan heater.
- South of the road are a low wall, railings and a railway embankment. Sodium lamps stand along the kerb. The council's notice is
  cable-tied to the first one: collections on this street now take place at night.
- Past number 7 is the end terrace's blank wall, and beside it the alley north to the onward door. The account is on the alley wall. West
  of that, the road goes under a railway arch into the dark.
- The street is one shared copy. After two minutes with nobody in it, everything is put back.

## The truck and the collectors (`NightCollection`)

- The truck is made of block displays: a cab, a body, a hopper with its lift, and two access panels on the kerb side. It drives slowly
  from the east end and stops at each house in turn. While it is stopped it is solid, and its two panels are real blocks. With somebody
  in the place it stands, it is open from them out to the road, and solid there once they are out (0.4.826).
- Two collectors work it, in hi-vis jackets. At every stop:
  - the first opens the gate, wheels the bin down the path, and hooks it on the lift; the lift whines and tips it;
  - the second goes up the path for the thing put out, carries it down, and throws it in;
  - the hopper shuts, and something inside the truck answers the house; the porch light goes out with the answer. At number 1 the
    answer comes at once. After that each stop keeps its own pause, from a tenth of a second to a second and a half;
  - at numbers 1 to 4 the first wheels the empty bin back up the path to the porch. At 5, 6 and 7 he leaves it at the kerb;
  - the second goes back up the path and looks at the porch for a moment;
  - when both are out, the first shuts the gate carefully with both hands and tries the latch. Every time.
- What answers each house: a cough; a dog scratching to be let in, behind the second panel; "Is my porch light still on?"; a kettle
  clicking off; a child asking "Is it morning?"; a cat crying at a door; "Thank you." Anyone within eight blocks hears it, from the
  hopper or whichever panel is nearer.
- A reader standing in a walking collector's way is told "Mind your back," once. After that he waits for them to move, and the whole
  stop waits with him, for ten seconds at most (`NightCollection.PATIENCE`). Then he goes round them, a step to the side, and the stop
  goes on to its end; nobody is pushed.
- Past number 7 the truck drives under the arch into the dark and the collectors go with it.

## Number 4

- The first reader along number 4's pavement is asked from the upstairs window: would they bring the bins back in when that lot's been?
  "They leave them out every week. I'm up at five." The reader can say all right, ask which ones (five, six and seven), or walk on. The
  window shuts. Nobody else is asked.
- Any reader can wheel a bin from the kerb back up its path and set it down by its porch. When numbers 5, 6 and 7 are all back, the light
  upstairs at number 4 goes on, and off again.

## The panels

- A panel is latched while either collector is on the pavement. While both are up a path, it opens on the dark, and the house's answer
  comes from inside. At number 1 it comes at once; at later stops the dark comes first, and the answer follows after a pause of its
  own, with a soft knock from inside that is different at each stop. It is told only to the reader who opened that panel, and only
  if the panel is still open. Nothing of what is inside is shown.
- Reaching in, there is something there: a hand, or a collar, or a sleeve. The reader can pull or let go.
- Pulling: something goes out past them into the dark of the street, the house's porch light comes back on, and the reader is left
  holding something small (a slipper, a dog's lead, a mug, a child's mitten). Each panel gives once at each stop.
- A collector coming back down the path shuts an open panel and looks at the nearest reader for a full second. The next stop goes at half
  pace.
- After anything has been pulled out, the truck does not move on at the end of that stop. The collectors stand by the cab, not looking,
  and the engine runs. The favor may then be out of reach.

## The endings

Each reader's ending is set when they walk into the alley.

- **Let something out.** They pulled something out of a panel.
- **Done the favor.** Otherwise, if numbers 5, 6 and 7's bins are all back by their porches.
- **Walked away.** Otherwise.

## The account (`CollectionTexts.account`)

- The street, and the truck working its way down it.
- What they said to number 4's window, if they were asked, or that somebody had asked.
- The collectors putting each bin back and closing each gate with both hands. Every time.
- How many bins they wheeled back.
- That something inside the truck answered each house, if they heard it.
- The panel they opened, and the collector who came back and looked at them.
- Their ending: the three bins back and number 4's light; or what they pulled out, the porch lights that came back on, and the truck that
  did not move on, with the collectors turning around if they stayed to see it; or leaving by the alley. What the truck was doing as they
  went (still working, gone, or stopped for good) is told as it was (0.4.826).

## More than one reader

- The street, the truck, the bins and the gates are shared. Any reader can wheel any bin back, and the favor is done when the three are
  back, whoever brought them.
- Number 4 asks only the first reader along its pavement.
- Each reader hears the answers within eight blocks of them, and their record keeps what they heard, opened, pulled and carried.
- Anyone pulling something out stops the truck for everyone. Each reader's ending is still their own.
- Each panel keeps who opened it. The collector who comes back to an open panel looks at whoever opened the panel on his side (or the
  other one, if his side is shut), if they are still on the street, and otherwise at the nearest reader. With both panels open by two
  readers, only the one he looks at has it in their account; the other's says they opened a panel. A reader looked at who never opened it has an account that says somebody else left it open.
- Two readers can reach into the same open panel. Only the first to pull brings anything out; the other is told nothing comes to their
  hand.
- A bin a reader is wheeling goes back to its kerb if the reader leaves the street.

## Wiring

Witness line, advancement (`account/night_collection`, a composter), the stair figure ("a collector from the night round"), Pell's
forged line, the door bleed (a truck idling, a lift's whine and a lid falling shut), the miniature note, the together line ("%s was out
on the street with me."), and the onward door at the end of the alley. `tools/draw_night_collection.py` draws the street's things (bin,
the seven things put out, porch light, window, panel) and checks them with `--check`. The two collectors' skins are painted by
`tools/paint_character_skins.py`, with a new reflective-band mark for the hi-vis jackets.

The street's slot (272) was past the last column at the lowest manor heights, so `LabyrinthPlaces.MAX_COLUMNS` is now 38. No earlier
slot moves.

## Tests

`NightCollectionTests`: the wiring and the depth and yard it is dealt from; the street built with everything put out; a stop's round
putting the bin back and shutting the gate, with the porch light going out when it answers; the last three bins left at the kerb; number
4's window asking only the first reader; the three bins brought back and the alley giving done the favor; "Mind your back" holding the
round; a panel opened while both collectors are up the path, the pull, the stare, and the truck stopped for good; and walking away
being each reader's own; and with two readers at one panel, the collector looking at the one who opened it and only the first pull bringing
anything out; and each stop keeping its own time, for the hopper's answer and for a panel's. Each was seen to fail with its behavior switched off. The tests caught two faults before release: the window's
question and the panel's choice never opened a conversation, so no choices appeared, and the panel count was overwritten by the record
the hand's handler saved after it. The group, cast and together sweeps have a Night Collection case.

## 2026-12-15: review fixes

- The street is always midnight (`SceneClock`, mode 9), whatever the world's hour.
- The corner past number 1 is a garage court behind a brick wall along the pavement, grassed over; the site's north, west and east
  edges are shut with barriers, and the east end wall is brick, not black.
- A look down the alley no longer settles the ending: until the account has been opened, stepping back into the alley gives the
  ending of what the reader has done since. A reader who walks away hears one gate click shut behind them.
- Something let out before the hopper shuts keeps its porch light on, and nothing inside answers for that house.
- The answer behind a panel is told as what is heard, not in quotation marks, and the hopper does not tell it to that reader again.
- The truck waits short of anyone on the road ahead of it or where it will stand, for the collectors' patience, then goes on and parks
  round them, with a way left open to the road. The drives on to numbers 3 and 4 go at twice the pace. The latch check grows a beat longer at each house; at number 6
  he tries it twice. A truck stopped for good lights every porch on the street after fifteen seconds, and the collectors turn to the
  nearest reader together.
- A collector going round a reader steps only where there is room.
- Number 6's keepsake is a cat's collar. A full bin, each thing put out, and the front doors answer a hand; a shut panel while a
  collector is coming back down the path says so.
- The account tells the round only as far as the reader saw it end, with the bins left at the curb from number 5; a reader asked at
  number 4 who never answered says so, and other readers say somebody had asked.

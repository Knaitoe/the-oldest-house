# Faults the pictures showed (0.4.837)

Every place was photographed for the December review. The mistakes in the building itself were mended in 0.4.836
([mistakes in the building](PLAIN_FAULTS_0_4_836.md)); these are the ones that had to be drawn again or stood in the wrong spot. Each was
photographed before and after, in the game.

## The ways into the station and the night coach

Whoever goes through one of the House's doors finds the hall they left laid out behind them, so that looking back shows it. For that a box fifteen
blocks wide, nine high and seventeen long is laid behind the door, in house siding and dark oak, and a space station and a coach on a night road had
nothing to hide it behind.

- **Tether.** The station has a dock now: a second length of hull behind its entry hatch.
- **Until Evening.** The night coach has a back: its own panels, floor and roof go on for seven blocks behind the door one comes in by, and the snow of
  the road goes on past it.

Both are closed all round before anybody arrives. The hall is laid inside them, five blocks wide and six deep and no higher than their roofs, and nothing
is laid round them. Whoever stood further to the side or further back in the hall they came from is set down inside.
(`labyrinth/OwnEntrance.java`; `TetherSite`, `LowryCoach.back`; the laying itself in `LabyrinthDoors.lay`.)

## What was drawn wrong

- **Tether, Starward.** An airlock's open hatch had a thick bar across it at waist height: both halves showed the frame of a whole one.
- **State Route.** The log truck went by in two pieces, the cab ahead of its trailer. It has a frame from one end to the other.
- **The Sleeping King.** Every tall window showed the same strip of country twice, one over the other. The upper half shows the sky. The wheels of the
  railway carriage stand against its walls instead of beside them, with iron hubs.
- **Repair Visit.** The front window's sill and head had a notch where its two halves met, and its nets were a black checkerboard. They are cloth one
  can see through.
- **Not Yet.** The curtain rails in the ward were rows of black dashes.
- **Replacement.** The cat and the dog that do not move had their faces inside their own bodies. Both are drawn again, curled up asleep, and the cat
  lies on the sofa instead of half a block over it.
- **The child's room.** The drawer of the desk hung in the air under the desk.
- **Fallow.** The washing line stopped short of its posts at both ends.

## What stood in the wrong spot

- **Not Yet.** Three of the ward's curtains ended halfway down, because a grille stood in the place of their lower half. The grilles are a block further
  along the wall.
- **Whistlers.** The towers of the fourth night stand far out in the dark beyond the trees, and with a view of eleven chunks or more they could be seen
  on the first. A haze ends between the clearing and them (`client/LookoutHaze.java`).

## Where it shows

What is drawn again, the log truck, the haze and an open hatch in Tether show in every world. The station's dock, the coach's back, the wheels, the
posts, the grilles, the cat on the sofa and Starward's hatch come with a new building of the place; a station or a coach built by an older version is still
come into the old way.

## What the tests look for

`OwnEntranceTests` sends three readers through a real door out of a hall of gold into each of the two, from far to one side, far to the other and far
back: each is set down free, no gold lies outside the way in, and a step back takes them to the hall. `PlainFaults` asks for the wheels, the washing line's
posts, the cat, the hatch and the curtains.

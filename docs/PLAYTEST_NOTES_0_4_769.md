# Playtest notes, 0.4.769

The owner's notes of December 5 ("some notes", eight of them), and what they asked for after them. Each heading is a note; under
it, what was wrong and what was done. The House's read is unchanged throughout: nothing here adds or moves a signal.

## The kitchen

### "This needs to be turned into an actual rug."

The rug under the kitchen table was a row of runner fittings, each a small mat with its own border, so it read as tiles. It is
now one rug, set into the floor under the table and all four chairs: nine blocks east to west by five north to south, each block
showing its own share of the one rug on top and the kitchen's linoleum on every other face, so it lies flush under every leg
(`HouseReadRug`, drawn by `tools/house_read_rug_art.py`).

### "Try to copy the user's actual picture onto the held item?"

The picture lent to the hand was a fixed drawing. It now carries the drawing as it is on the sheet, and the client draws it in the
hand with the same code that draws it on the table and the fridge door. Put back down and picked up again, it still carries it.

### "the texture of the oven can be improved."

The range has new faces: an oven door with its window and handle under the cooktop's chrome lip, enamel sides lit toward the front,
a control panel on the backsplash with its clock, and four coil burners on chrome drip pans (`tools/draw_tract_house.py`).

## The shelter dance

### "The positioning/dimensions of the players hands still needs to be manipulated to look appropriate, relative to their dancing partners."

Three faults. The first-person hands were fixed points on the screen, so they stayed put wherever the reader looked and never
touched the partner; the dance pose turned the arm again on top of that; and they were drawn at the hands' own field of view of 70
whatever the world's was, so beside a wider world they came out too big. Each hand now rests on the partner's waist, at their side,
where the partner is drawn that frame. The arm is drawn at the player model's size and the world's field of view, runs back
toward the reader's elbow below the view, and is only as long as it needs to be to leave the view. A partner swung well round, or
too far off, lets the hands down to the reader's sides. With two partners, each hand holds the one on its side. In third person the
arms reach to the partner's sides to match (`DanceClient`).

## The porch

### The window's shape, and the line that came back

"The new text appears briefly but is overtaken by the looping original line." The call in from the kitchen came again every time
an unanswered whistle was blown again, every fifteen seconds, and took the action bar from whatever had just been said. It is now
said once, after the first whistle, and each line stays up for three and a half seconds before the next takes its place; a line
that comes sooner waits its turn.

### "the armchair figure should be the solo parent ... you could have the figure outside - still a silhouette - could be a fellow child, relationship ambiguous to the player"

There is one parent. The one who cooked and the one in the front-room chair were two shapes; they are one person, drawn as a
person (brown hair tied back, a faded shirt with the sleeves rolled, an apron, `tools/draw_porch_parent.py`). Before the whistle
they chop at the counter behind the kitchen window; after it they sit in the chair by the front window, facing the yard, and get
up once to put a hand on the glass and once to carry the plate to the table. When the reader comes in, they bring the milk.

Next door, the shape on the porch is a child, still only a silhouette, sat on the edge of their porch toward the fence. At the
fence they get up and lift a hand. Next door is a house now, not a wall: clapboard under a gabled roof, a window beside the front
door and one toward the yard, a back door, and a lamp lit inside. The truck is theirs. Its lights come down the road and swing
across behind this house to theirs; a truck door, steps on the grass and their back door, all out of sight; the child gets up
and goes in at the front, and the door shuts behind them. From this house: "Look who's home."

### "the solo parent should sort of hover near the player after feeding them, observe theem eating"

Once the milk is down, the parent stays near the reader wherever they are in the house: a couple of steps off, never at their
side, drifting a little one way and back, and looking at them. They go back to the chair a while (twelve seconds) after the plate
is clean.

### "actual edible food at the table"

The plate kept warm is a supper: meatloaf with its glaze, mashed potatoes with a pat of butter, peas, and a fork. Each right-click
is a bite (a short pause between bites), with the sound and crumbs of eating, and feeds the reader. After two bites half of it is
gone; after four the plate is clean, with its smears and the fork laid across. "ate some of the supper" and "ate everything on the
plate" are kept beside the read.

### The bath mats under the porch

The den was two bath mats on the dirt. It is an old wool blanket folded into a bed with its edge rolled up round three sides, and
the dog's water bowl beside it. The dog lies on the blanket.

### The dog "trapped" under the porch: "play fetch, give a ball in the yard"

After the whistle the dog went under the porch and stayed there for good, and on the way in and out it walked straight through the
lattice. It now goes round by the openings at both sides, and its ball lies on the grass in the yard. Picked up, the ball is lent to
the reader's hand, and the dog comes out from wherever it is, the den included, to stay at their heels. Thrown (right-click with it
in hand), the dog runs after it, takes it up in its mouth and brings it back to the reader's hand. If the reader has gone up on the
porch or into the house, the dog leaves it at the foot of the steps. A ball that lands where the dog will not go (on the porch roof,
next door) can be picked up by the reader; if it is lost altogether it is back on the grass. On leaving, the reader's own item is
back in their hand and the ball is back on the grass. "played fetch with the dog" is kept beside the read.

## The lake

### "hide the phone/ui when the player is recording? An animation of the player bringing the phone to their face would be really cool."

When the recording starts, the phone comes up from the hand to the face over half a second, turns its screen square to the reader
and over on its side for the wide frame, and grows as it nears the eye; as it fills the view it gives way to the viewfinder. Only
then are the hand and the HUD gone: no hotbar, health, food, armor, air, experience, held item's name, effect icons or crosshair.
The action bar, chat, titles and subtitles stay. A recording that ends in the canoe lowers the phone the same way. Distortion
Effects scale the motion; at 0 only the fade is left.

### "can we improe the texture of the steeple? in all relevant maps? make it more obviously a church?"

The drowned steeple was a plain column in the Shallows, a ring of blocks under the phone canoe and a barred tower over Proofrock's
church. All three are now one church steeple, built by one builder (`DrownedSteeple`): a deepslate brick tower; a belfry of brick
piers with a pointed arch on each face, louvers in the lower row and the arch heads lit from inside; slate eaves, an open course
with the bell hanging in it, a slate cap, and a pale stone cross on top, lit. Where the nave shows, it has a slate roof and a lit
window in its gable. The louvers close the tower, as the bars did, so nobody swims in over the church without its key.

- **Proofrock:** nine rows stand above the water, the cross on the room's top row. The nave's six windows are pointed. The
  door, the roof hatch, the bell, the hymn and the preacher are where they were.
- **The Shallows:** the same steeple, the nave's ridge under the water. The bank keeps two blocks of open water round the tower
  and nave, so no boulder or reed is a step onto it, and the girl's run is clear of it.
- **The phone canoe:** the belfry starts at the waterline; the spire and the cross break the surface. The nave's ridge is under
  the boat, so the canoe still passes over it. The filming distance, the drop and the camera are unchanged. The lines say "Row
  out to the steeple in the dark water ahead." and "Row closer to the drowned steeple.", the image's label is "The drowned
  steeple, its cross above the water.", and the playback's picture of it is redrawn to match.

A lake already built in a world keeps its old steeple; the new one is built wherever the lake is built next.

## The rest of the House

### The back stair: "stair rails should be fixed"

The back stair (the hallway variant with a stair up to a gallery and on up again) had its first flight's rail a block off its
treads, standing in the air over the floor, and no rail at all on the open sides of the gallery and the landing. The flights now
have a balustrade that climbs with the treads, its handrail sloping and its balusters standing on each tread, with a newel post at
the foot; the gallery and the landing have rails along their open edges and a corner post where they turn
(`OrdinaryHallBlock` RAKE kinds, drawn by `tools/draw_ordinary_hall_art.py`).

### The spare room's "floating artifact"

The towels on the spare room's dresser were a fitting in the block above it, two pixels clear of its top and out past its edge.
They are now folded on the dresser's own top, part of its model.

## Cases

- `HouseReadReaderTests.thePorchDogFetchesItsBallAndTheSupperIsEatenWhileTheParentWatches`: the den, bowl, ball and supper are in
  place and no bath mat is left; at the whistle the dog goes in through the lattice and lies on its blanket; the ball picked up
  brings it out to the reader; thrown, it is fetched and brought back to the hand; the supper is eaten one bite at a time, half and
  then clean, and feeds the reader; with the milk down the parent stands a couple of steps off and watches, and goes back to the
  chair a while after.
- `HallwayVariantsTests.backStairRailsStandOnTheirTreads`: every rail in the back stair stands on a tread, a floor or a step, the
  flights' rails climb with their treads, and nothing hangs in the air beside the first flight.
- `QuietRoomsTests`: the spare room's dresser carries its towels, with nothing above it.
- `HouseReadTests`: the kitchen's rug is one rug under the table and chairs; the picture in hand carries the reader's drawing.
- `PhoneCanoeTests`, `IndianLakeLinkedTests`, and `GroupSweepTests` for the three lakes: every cell of the steeple from the belfry
  to the cross is there, its louvers stand open, the cross is out of the water and nothing blocks the canoe over the nave; in
  Proofrock the bell is in place, with air inside the steeple above the water and water below it.

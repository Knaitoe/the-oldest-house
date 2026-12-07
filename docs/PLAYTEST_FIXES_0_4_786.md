# Playtest fixes (0.4.786)

The owner's playtest notes of December 6 and 7, each fixed as asked. Places already built in a world keep how they were built
(a Parallel Passage hall already standing keeps its glass; a Fallow farm already dealt keeps its tree) until they are built again.

## The waiting room

> "please get rid of the silhouette in the waiting room. the idea is that it's supposed to be an empty waiting room"

Nobody sits at the receptionist's desk behind the frosted glass any more (`HouseReadMoments`). A shape seated there before this
version is taken away once the desk's entities load. The sign-in sheet, the low voices behind the office door and the call through
it are unchanged.

## Parallel Passage: the glass by the doors

> "glass is slightly broken on both sides of this hallway."

A glass pane joins on to a door only while the door is shut; once the door swings, the pane lets go of it and stops half a pane
short, which read as broken glass. Each door in the glass now stands in a frame of plaster, a jamb either side and a head over it
(`HallwayVariants`), so no pane ever touches a door.

## Further Down: the water door

> "particles are slightly messed up for the water door"

The water running down the face of the door from its peephole was drawn with the dark brown texture of wet wood, so on the cream
doors it read as two brown sticks. It is now drawn as water (`hall_trickle`: pale and thin, with light along it), and it runs on
down the lower half of the door into the seep and the pool at its foot. When the face bows out, the wet paint round it is the
door's own cream, darkened and streaked (`hall_wet`). Drawn by `tools/house_read_hall_art.py`.

## Further Down: the old woman

> "give the old woman a brief pause and a "you're not danny," before she lunges and retreats"

After she sees who it is and her face falls, she holds a moment and says, scowling, *"You're not Danny."*, then leans out and
slams the door. Her beats, in ticks from the knock (`HouseReadHallDoors`):

| Beat | Tick |
|---|---|
| the light under the door | 10 |
| the chain | 25 |
| the door opens on her | 35 |
| *"Danny? You've got your key, love."* | 45 |
| she sees who it is (the scowl) | 85 |
| *"You're not Danny."* (`W_NOT`) | 115 |
| the lean | 135 |
| the slam, once the reader is out of her doorway | 155 |

Her face as she says it is a new look, the scowl speaking (`HouseReadHall.SCOWL_SPEAKING`): her mouth moves, as it does on her
first line.

## Further Down: the silent door's peephole

> "peephole remains after door has opened."

When the silent door at the end of the hall unlatches and swings open, its peephole goes with it, as it already did at her door and
the television's (`HouseReadHall`).

## The porch: the parent

> "the sitting person in the kitchen/porch vignette was supposed to be a silhouette, carrying something that might be a weapon or
> something more mundane. did you forget this?"

The parent, drawn as a person since 0.4.769, is a shape again, the dark of the other silhouettes (`LiteraryRenderers`, skin
`read_cook`). In their right hand they hold a long thin thing, a handle and a flat length beyond it, that could be a kitchen knife,
a spatula or something else. It is held point down at their side as they stand and walk, out over the board as they chop, and
across the knee in the chair. Their hand is empty only when it is on the window glass, raised, or carrying the plate.

> "and make sure they're not walking through the table while they loiter around the player lol..."

Their ways about the house go round what stands in it (`HouseReadPorch.toward`). They go straight to a spot when their body clears
everything on the way; otherwise they go over the open floor a cell at a time, heading for the furthest cell of the way they can
reach in a straight line. Their own armchair is never in the way. While they keep a couple of steps from the reader, the spot they
keep to is the nearest one round from their side that they can stand in and get to; with none, they stay where they are.

## Fallow: the tree in the track

> "single tree in fallow is misplaced"

A tree of the windbreak behind the farm stood in the near pad's track, which had been grassed over when the farmhouse was built
again. The track now runs across the yard from the pad to the farm (`FallowSite.track`), and the windbreak has a gap where it goes
through, cleared to the treetops, as it does where the drive goes through.

## Until Evening: no content note

> "also please remove the content warning at the start of the vignette; there's already a universal one at the beginning of the
> mod"

The note on the coach's door (0.4.778) is gone. Nothing opens as a reader comes aboard, the coach no longer waits for anyone to read
anything, and talking to someone or touching anything aboard opens nothing. The mod's own warning at its start covers it. Borrasca's
note is left as it is; it was not asked about.

## Until Evening: where people sit

> "two npcs positioned oddly in whitefall vignette." and "more oddly seated npcs"

Two people sitting in one chair cell sat 0.47 blocks apart, inside each other, and two in neighboring cells could sit as close as
0.53. The terminal's seats are dealt again (`LowryPeople` `DAY1` and `DAY2`): one person to a chair cell, and never the far seat of
one cell beside the near seat of the next. Everyone sits at least a block from everyone else, on the bus in, on day one and on every
day after. The chairs the readers lie down across on days one and two, and Ro's chair on day two, are kept free as before.

Dena, in the break room from day 14, sat where there is no seat; she now stands by the couch, which holds two (`LowryStaff`).

## Until Evening: the coat

> "let the player actually wear the coat too"

Gil's coat, bought from him for something to eat, is worn: used from the hand, it goes on in the chest slot, swapping with what was
there, as armor does. It is drawn on the reader as a long brown wool coat to the knee, buttoned, with a collar and worn pockets
(`textures/entity/lowry/coat.png`, drawn by `tools/draw_lowry_art.py`). It gives no armor. It is still lent, like everything else
from the terminal: worn, it is counted, burned, traded and taken back exactly as when carried.

## Testing

- `HouseReadTests`: the waiting room has nobody behind the glass, and one seated there before is taken away.
- `HallwayVariantsTests`: every door in Parallel Passage's glass stands in plaster, a jamb either side and a head.
- `FurtherDownTests` (52 cases): the woman's beats, with a pause, her second line at +115 said scowling from her doorway, and the
  lean and the slam after it; the silent door's peephole gone once it opens. The water door's art was checked by eye.
- `HouseReadReaderTests`: from the milk on, the parent's body never stands in the table, a chair or anything else solid but their
  own armchair.
- `FallowTests`: the near pad's track runs clear from the shoulder to the pad and on through the windbreak to the farm.
- `UntilEveningAccountTests` (12 cases): `noNoteBeforeTheBus` replaces the two cases of the note: nothing opens on boarding, the
  coach's clock runs, nobody is told about a note, talking opens nothing, and arriving again opens nothing.
- `UntilEveningPeopleTests` (26 cases): `nobodySitsInsideAnother`, everyone at least 0.9 apart on the bus in and on every day,
  evening or not, walked or not.
- `UntilEveningTradeTests`: Gil's coat, once bought, goes on in the chest slot and is still counted as carried.

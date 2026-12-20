# House verbs, piece A, from the content side: what is there to touch

Design for the House's own hand verbs, written from one angle: density is mostly content. It says what stands in each
family of House place after this work, what is inside what opens, how it gets into worlds that already exist, and where
that stops. Read against the tree at `e56393ec2` (two commits landed while this was written: `a73fdf0c9` added
`labyrinth/HouseGround.java`, `e56393ec2` added `labyrinth/HouseAbilities.java`; this design builds on both).
Paths are under `src/main/java/io/github/knaitoe/theoldesthouse/` unless they start with `docs/`, `tools/` or `.github/`.
Nothing was built or run for this document; every fact it leans on is cited from a file I read.

## 1. The idea in ten lines

1. The verbs already exist; what is missing is things. Thirty-three of the House's connective halls hold nothing a hand
   can use, and the case goods that do stand in the hub, the first halls and the rest rooms are dead blocks
   (`house/HouseholdFurnitureBlock.java:25-32` has no use method at all).
2. First wake what stands: about twenty existing pieces (the hub's sideboard and desks, the fragments' bedside tables, the
   rest rooms' chests, dresser and wardrobe, every loose chair and every dining table) become things for hands. No art, no
   block change, felt from the first door.
3. Then add a small set of new pieces, each with its own art and its own job for hands: five for a home's hall, four for
   the stone halls, two for themed halls. Eleven blocks. Never more than one of a kind in a hall, never a room's furniture
   standing in a corridor.
4. Every family keeps its own nature. Domestic halls get what a hall of a home holds. Stone halls get what the stone has
   and what people carried in and left. Themed halls only deepen what they already answer. Dark halls get nothing to see:
   their walls are the furniture, found by hand. Loops, hazards, scripted halls, puzzles and yards get nothing.
5. Drawers hold things, not writing. Papers are for what people wrote (193 notes already lie on tops); drawers are for
   what people kept. Three layers: fixed lines on authored pieces, pooled lines dealt per world so every reader finds the
   same thing in the same drawer, and a few drawers that know one reader from what that reader did in the House itself.
6. Eleven things can be taken, each a new item with its own picture, each in exactly one drawer in the world. A take is the
   reader's; the room keeps its copy for the next reader ("The House keeps a copy for everyone who looks.",
   `labyrinth/DomesticSearch.java:86`).
7. Verbs are made to need each other by what is placed: a shelf too high without the bench dragged under it, a find taped
   under a table that only someone lying there can reach, a drawer that sticks and must be yanked (heard) or eased.
8. The line is the one already in the tree, `HouseGround`, plus one table this design adds, `HouseHands.FAMILY`, that says
   which of the House's own places hold hand furniture. Every verb asks both. A test walks all 273 places.
9. Room is left for piece B on purpose: a table never hides anyone in A, a door never holds against anything in A, heavy
   pieces never move for two in A, and no drawer knows anything a story did.
10. Where the angle stops: content cannot make the loops, hazards, scripted halls, puzzle rooms or yards denser without
    breaking the scripts that own their cells, and it cannot make hiding or door-holding matter. Those belong to the
    designs about threats and doors, and to B.

## 2. The line

### 2.1 Two cuts, both by name

**First cut (exists): is this the House's own ground?** `labyrinth/HouseGround.java`, committed in `a73fdf0c9`.

| Predicate | Meaning | Lines |
|---|---|---|
| `HouseGround.own(place)` | `Kind.GRAY`, not one of `ANNEXES` (HOTEL_GROUNDS, HOTEL_HALLWAY, FEET_UP_LATER, SPEAK_UP), not `SceneInstances.copyable`, carved (`slot() >= 0`, `room() != null`) | `:34-41` |
| `HouseGround.at(level, pos)` | the own place at a position, by position and dimension together (`LabyrinthPlaces.placeAt` has no dimension argument and falls through to `SceneInstances.placeAt` for copies, `labyrinth/LabyrinthPlaces.java:252-263`) | `:43-50` |
| `HouseGround.vestibule(level, place, pos)` | the strip south of a place's door, copied over on every arrival | `:52-61` |
| `HouseGround.manor(level, pos)` | inside the manor (`HouseLayout.isInsideDomesticVolume`) | `:63-68` |
| `HouseGround.hall(p)`, `HouseGround.stands(p)` | the reader's own place; alive, not watching, on own ground or in the manor, not taken by the finale | `:70-82` |

`own` is true for 149 places (153 gray less the four annexes) and is already proven place by place by
`gametest/HouseGroundTests.java` (`noStoryIsTheHousesOwnGroundPlaceByPlace`, `aPositionIsTheHousesOnlyInsideOneOfItsOwnPlaces`).

**Second cut (new): does this own place hold hand furniture?** `own` is the right question for "may a House verb exist
here at all". It is the wrong question for furniture, because 101 own places are scripts that own their cells: hazards
that rewrite the floor, loops that restore every lap, puzzles built round one chair, Johnny's rooms. So this design adds
one table, in a new class `labyrinth/HouseHands.java`:

```java
public enum Family { HUB, FIRST, DOMESTIC, STONE, THEMED, VARIANT, DARK, MAZE, REST, OWN_VERB, MANOR }
public enum Shut   { SCRIPTED_HALL, HALL_HAZARD, LOOP, HAZARD, TRIAL, PUZZLE, TRUANT, SPHINX, YARD, OUTDOOR }
static final EnumMap<LabyrinthPlace,Family> FAMILY;   // 48 entries
static final EnumMap<LabyrinthPlace,Shut>   SHUT;     // 101 entries
public static @Nullable Family family(@Nullable LabyrinthPlace place);   // null unless HouseGround.own(place)
```

| Family | Places | Count |
|---|---|---|
| HUB | JUNCTION | 1 |
| FIRST | STRAIGHT_HALL, BENT_HALL, CROSS_HALL | 3 |
| DOMESTIC | ALCOVE_HALL, OFFSET_HALL, SERVICE_LANDING, JOGGED_HALL, FORKED_HALL, PILLAR_HALL, ZIGZAG_HALL, VAULTED_HALL, CRUMBLED_HALL | 9 |
| STONE | STONE_GALLERY, STONE_CROSSING, STONE_DESCENT, STONE_ARCADE, STONE_BEND, STONE_LANDING | 6 |
| THEMED | LAUNDRY_HALL, BEDROOM_HALL, ATRIUM_HALL, CISTERN_HALL, STACKS_HALL | 5 |
| VARIANT | PARALLEL_PASSAGE, BACK_STAIR, CROSSED_GALLERIES, THREE_VAULTS, DIVIDING_WALL, LOW_LINTELS | 6 |
| DARK | DARK_LONG, DARK_FORK, DARK_MAZE, DARK_SPIRAL, DARK_EDGE | 5 |
| MAZE | GRAY_CORRIDOR, FOLDED_MAZE, DEEP_MAZE, ABYSS_MAZE (inside their household fragments only) | 4 |
| REST | QUIET_ROOM, QUIET_READING, QUIET_BOOTROOM, QUIET_SUNROOM, QUIET_SPARE | 5 |
| OWN_VERB | DUST_HALL, STONE_DUST, FAMILIAR_KITCHEN, EXPLORER_CAMP: they keep the verbs they have (`TraceRooms.chair`, the kitchen's visitors) and get nothing generic | 4 |
| MANOR | not a `LabyrinthPlace`; `HouseGround.manor` | - |

`SHUT` holds the other 101 own places with the reason: the six scripted halls (DELIVERY_PASSAGE, ROOM_ABOVE,
SOFT_LANDING, FIRE_DOORS, RAINWARD_FENCE, SUBMERGED_DOORWAY), the four hall hazards, LONG_HALLWAY and SPIRAL_STAIR
(`LabyrinthLoops.restore` rewrites them every lap), the nine first hazards, the twenty-three hazard, service and trial
rooms, the twenty-seven puzzle rooms, Johnny's ten places, the Sphinx's four, the fourteen yard places, and the two
outdoor hall variants (BEHIND_GARAGES, ORCHARD_ROWS). Doors, listening and knocking go on working in all of them
exactly as today; nothing in this design touches a door.

### 2.2 How code decides: one gate, called first by every verb

```java
public record Spot(Family family, @Nullable LabyrinthPlace place, BlockPos base) {}
/** The reader and the thing under their hand, both on the same piece of the House's own ground that holds hand furniture. */
public static @Nullable Spot spot(ServerPlayer p, BlockPos thing);
```

`spot` returns null unless all of these hold, in this order:

1. `HouseGround.stands(p)`.
2. Manor: `HouseGround.manor(level, thing)` and `HouseGround.manor(level, p.blockPosition())` give `Spot(MANOR, null, origin)`.
3. Otherwise `place = HouseGround.at(level, thing)` is not null and equals `HouseGround.hall(p)`: hand and feet in the same place.
4. `family(place)` is not null and not `OWN_VERB`.
5. Neither the thing nor the reader is in the strip: `!HouseGround.vestibule(level, place, thing)` and the same for the
   reader. The strip is nobody's ground for hands, in the House too. This is what makes the copy of a chair in a story's
   strip inert (`LabyrinthDoors.copyVestibule`, `labyrinth/LabyrinthDoors.java:1036-1077`, copies furniture within 16 blocks
   of the door a reader left), stops a copy being dragged out of a hall's own strip and kept, and keeps anything from being
   left where the next arrival erases it.
6. The thing is inside the carved room: `place.room().isInside(thing - base)`, not the slot's padding.
7. MAZE only: the thing is inside one of `LabyrinthDomestic.mazeFragments(place, layout)`.
8. The level is `HouseDimensions.INTERIOR`. (`HouseGround.at` also answers for yard halls outside; they are `Shut.OUTDOOR` here.)

Block type is never the gate. `HouseholdFurnitureBlock` and the formica table are what about twenty stories are furnished
with, and `VacantBlock`, Moving Day's block, stands in QUIET_SPARE.

### 2.3 Why a story cannot be entered with a working House verb

- **The verbs live in the floor, not in the reader.** No verb here is a state a reader carries. A click is judged where it
  lands, at the moment it lands. There is no "hidden" flag, no held door, no carried piece to bring through a door.
- **The things taken are only things.** The eleven items do nothing when used; a story cannot be changed by one.
- **The one carried House object that acts, the wedge, already refuses**: `Wedges.holdsIn(place)`, `labyrinth/Wedges.java:77-79`.
- **What a story does leave on a reader (B)** asks the same first cut before it is spent: `HouseAbilities.ready` is
  `holds(p, a) && HouseGround.stands(p)` (`labyrinth/HouseAbilities.java:129`).
- **The new blocks cannot be placed by a story.** `HallFurnitureBlock.state(...)` is called from `HouseSets` only; a source
  check in the quick gate keeps it so (section 8, test 20).
- Sitting stays as it is. It is the mod's universal verb, not one of the House's hand verbs, and stories rely on it
  (`house/HouseSitting.java:38-56`).

### 2.4 How the line is proven for all 273 places and the private rooms

1. `HouseHandsTests.everyPlaceIsOnOneSideOfTheLineOnPurpose` walks `LabyrinthPlace.values()`: `FAMILY` and `SHUT` are
   disjoint, their union is exactly the places where `HouseGround.own` is true, and the counts are pinned (48 and 101;
   with the 4 annexes and the 120 places that are stories, private rooms, LAKE_HOUSE_EMPTY and HALLWAY_END that makes 273).
   A place added later fails this test until somebody puts it on one side.
2. `HouseHandsTests.noHandVerbAnswersAnywhereThatIsNotOnTheTable` goes through every place that has no hand family (225 of
   them), a per-reader scene copy (`SceneInstances.base(server, place, 1)`), a Read room (`HouseReadSites.base`), the manor's
   impossible hallway and a reader's own world. In each it sets down a cane chair, a chest of drawers, a formica table and one
   new hall piece on a scratch floor, puts a reader beside them, and drives real clicks (`p.gameMode.useItemOn`), standing
   and crouched, on every face. It asserts: no block changed, the reader's pose did not change, nothing was written to the
   three new stores, no walker was told of a noise. `spot` is geometry over `placeAt`, so the places need not be built.
3. `HouseHandsTests.theDoorStripIsNobodysGround`: for every place, the strip's cells give no `Spot`; a chair copied into
   a story's strip cannot be pulled; a pull in a House hall cannot end in the hall's own strip.

## 3. The verbs, one by one

One grammar for every piece, so it can be learned by hand and never has to be told: **the front opens, the ends move, the
top sits, crouched hands are careful hands.** All verbs: right click, main hand, empty hand, within 4 blocks, as today
(`house/HouseSitting.java:137-153`, `labyrinth/DomesticChairs.java:38-39`).

### 3.1 Move furniture (drag, push, turn)

- **Gesture**: exactly the homes' mapping, not a new one. Standing, hand above the seat or on an end: pull one cell toward
  you. Crouched, low grip (below 7/16): push one cell away. Crouched, higher grip: turn a quarter. Standing hand on a seat
  sits (`labyrinth/DomesticChairs.java:41-45, 75-77`).
- **What moves**: light: cane chair, kitchen stool, footstool (new to the list), the laundry hall's own stool
  (`OrdinaryHallBlock.Kind.STOOL`, `labyrinth/OrdinaryHalls.java:124,142`), UMBRELLA_STAND, PACK_FRAME, LIBRARY_STEPS.
  Heavy: the two armchairs, SHOE_BENCH, SUPPLY_CRATE. Nothing else. Tables stay where they are outside the students' home
  (the homes' rule and its tests are untouched). Case goods, the cabinet, the hall table, the slab never move: "It does not
  move for one pair of hands." That sentence is the door left open for B (a two-reader carry, as in Moving Day).
- **Rules** (the homes' rules, `labyrinth/DomesticChairs.java:72-81`, with the home box replaced by the place):
  source free (nobody seated, nobody in its cell or standing on it, air above); destination in the same `Spot`, air with
  air above and a sturdy floor, nobody in it; not a reserved cell (section 4.4); every clear cell that could be walked to
  before can still be walked to after (the flood fill of `DomesticChairs.route`, `:117-140`, bounded to the place's floor).
  Refusals keep today's two lines: "Something's in the way." and "There's no room to move it that way."
- **Told**: the first time a reader's hand lands on a piece that moves, anywhere, one line: "It is light enough to drag."
  (the first sentence of today's hint, `labyrinth/DomesticChairs.java:17`), or for a heavy piece "It is heavy, but it moves."
  A reader already told in a home is not told again. The rest is found by hand.
- **Two readers**: one shared piece; last move wins; a piece with someone on it, in it or under it does not move; nothing
  is pushed into anyone; nobody can be shut in (the flood fill). Sliding is shown to everyone near (`FurnitureSlidePayload`).
- **Noise**: every move scrapes (`HouseCarry.scrape`, `labyrinth/HouseCarry.java:22-32`); section 5.

### 3.2 Open and search

- **Gesture**: stand, click the front of a piece. Which drawer is decided by where the hand lands (upper half or lower
  half, as `labyrinth/DomesticSearch.java:76`). A line answers on the action bar, in the homes' gray italic
  (`PuzzleRooms.say`). Crouch and click the same front to take what it holds, if it holds something that can be taken.
- **Slots by piece**: chest of drawers 2; bedside table 2 (drawer, shelf); desk 2, both below the desktop (the desktop
  stays the place where hallway papers are laid, `house/ExpeditionInquiry.java:65-71`: the top is for papers, the drawers
  are for things); reading desk 1; dresser 1; wardrobe 2 and its top; HALL_TABLE 1 and its underside; SHOE_BENCH 1 (the
  lid's lip, on the front); UMBRELLA_STAND 1 (the top face: reach in); COAT_HOOKS 2 (pockets; the hat shelf); HALL_CABINET
  3 (lower doors, upper doors, top); LOOSE_STONE 1; SUPPLY_CRATE 1 (top face); PACK_FRAME 2 (flap, side pocket); SLAB 1
  (underside); CISTERN_CHAIN 3 pulls in turn.
- **High slots** (cabinet top, hat shelf, wardrobe top, the stacks' upper shelves, the far pocket on the laundry line):
  the reader must stand on something, at least 0.42 above the floor, the homes' wardrobe rule made general
  (`labyrinth/DomesticSearch.java:77-79`). From the floor: "Your fingers reach the edge and no farther. You need something
  to stand on." Every high slot is placed two to six cells from a piece that can be dragged under it, never next to one.
- **Underside slots** (hall table, slab, the sunroom's and the fragments' dining tables): answered only to a reader lying
  under that piece who clicks up at it.
- **Stuck drawers**: about one upper drawer in five, never in a rest room. Standing: "It sticks. A hard pull would open
  it, and be heard." A second standing pull within three seconds opens it with a bang (a noise, section 5). A crouched hand
  eases it open quietly and reads the line; a second crouched click takes. The House's own unused scrap already says so:
  "The left drawer sticks. Lift it a little before pulling." (`house/MarginaliaTexts.java:128`).
- **What blocks it**: the manor hall's own chest and stand (`HouseKeeping.use`, by position, untouched); a mailbox
  (`LowryKeepsakes.use`); the rest rooms' note cells and caches (`labyrinth/QuietRooms.java:61-64, 121-126`); a paper lying
  on top is still read by clicking the paper.
- **Told**: nothing about searching. When a drawer first shows something that can be taken, the homes' own words are
  added to its line: " Nobody would miss it. Crouch, and it is yours." (`labyrinth/DomesticSearch.java:91-97`).
- **Two readers**: section 4.6. Both read; each may take; neither changes what the other finds.

### 3.3 Get under or behind

- **Under, gesture**: crouch at the side of a table or slab, from the open cell beside it, and click below the top: the
  homes' crawl, unchanged (`labyrinth/DomesticChairs.java:52-63`): one pose, one move, and the game's own "does not fit"
  rule keeps the reader down. No forced pose, no packet, nothing saved.
- **Under, where**: every formica table on hand ground (the dining fragments of BENT_HALL and CROSS_HALL, the mazes'
  dining fragments, QUIET_SUNROOM), and the two new pieces built to the same clearances: HALL_TABLE and SLAB.
- **Under, what A gives**: a find on the underside (3.2), and an ear to the floor: while a reader lies on House ground,
  the steps of whoever walks that corridor are carried to them through walls the way other readers' steps already are
  (`HouseCarry.tick`, `labyrinth/HouseCarry.java:37-78`). **It hides nobody.** A table does not break eye to eye sight from
  more than about 1.2 blocks away, and Holloway's test is exactly that ray (`labyrinth/HollowayHalls.java:38`). A test pins
  that he still sees a reader under a table (section 8, test 17), so that `HouseAbilities.Ability.HID_UNDER` has something
  real to give, once.
- **Behind**: plain geometry, no new state. HALL_CABINET stands two cells high; pillars and pilasters already stand in
  PILLAR_HALL, STONE_CROSSING and STONE_GALLERY. A reader behind one has not been seen. He never forgets a reader he has
  seen (`w.seen`, `:38-40`), so cover only counts before the first sight.
- **Told**: the first time a hand lands on a table that can be got under: "There is room under a table for someone
  crouched at its edge." (first sentence of `HINT_TABLE`, `labyrinth/DomesticChairs.java:18`).
- **Two readers**: one body to a table (`Occupancy.anyone`); a table or slab with someone under it cannot be moved or
  searched from above by a hand that would have to reach through them.

### 3.4 Doors: listen, look through, hold, block

Nothing is added, and this is where the content angle honestly stops. Doors already carry more verbs than any other
thing in the House, in every place: go through, the way back, listening standing and aimed ("Crouch against the wood and
you would hear more."), steps and voices heard across, knocking and the knock heard on the far side, the thud, the light
and air that come under a door (`DoorSounds`, `HouseCarry`, `LabyrinthDoorLeaks`), and the wedge wherever
`Wedges.holdsIn`. A dealt door is a per-reader way elsewhere and "never opens where it stands"; nothing of the House's ever
comes through one. So:

- **Look through**: not added. What is behind a door is already told by what leaks under it, and a crouched reader aiming
  at the wood is already listening. A keyhole line would be a third telling of the same thing.
- **Hold**: the wedge, as today. Holding a door against something is B's (`HELD_DOOR`), and only matters where something
  comes; A does not pretend otherwise.
- **Block**: furniture may never stand in front of a door (section 4.4), because a returning reader is set down in the
  cell in front of a door with no collision test (`LabyrinthDoors.safeLanding`, `labyrinth/LabyrinthDoors.java:769-773`).
  What furniture can block is the corridor, not the door (section 5).
- One small tie to noise, if the doors design wants it: a knock is heard by whoever walks that corridor, like a scrape.

### 3.5 Make or avoid noise

- **Make**: a drag (heavy reaches 24 blocks, light 14, `labyrinth/HallWalkers.java:120-127`); a stuck drawer yanked (light);
  both go to `HallWalkers.heard`. A piece dragged at one end of a hall and left is a decoy.
- **Avoid**: crouched hands ease a stuck drawer; a turn is not a scrape; crouched steps are already not carried to other
  readers (`labyrinth/HouseCarry.java:44`). In the rest rooms nothing sticks and nobody comes: "Nothing here can hurt"
  (`labyrinth/QuietRooms.java:50`).
- **Told**: nothing. Holloway says it himself, once: "Furniture. Nobody lives in there to move it."
  (`labyrinth/HollowayHallTexts.java:17`).

### 3.6 Added: find by feel (dark halls only)

- **Gesture**: in a dark hall, click a wall with an empty hand at one of a few places where the wall has a gap. The first
  time a reader walks against such a place (`p.horizontalCollision` beside it): "Your shoulder finds a gap in the wall."
- **Rules**: no block is changed, nothing is lit, nothing can be seen. The lines are touch only. One niche holds a thing.
- **Two readers**: as drawers.

## 4. Where it is felt

### 4.1 Three rules that keep a family itself and not a showroom

1. **A hall holds hall things.** No bed, sofa, dining table or armchair is added to a corridor. Room furniture stays in
   the rooms that were cut off with it (the fragments, the homes, the rest rooms).
2. **One of a kind to a hall, four floor pieces and two wall pieces at most**, standing together as one or two small
   groups that read as "somebody's arrangement", with at least ten clear cells between groups.
3. **A new thing is a new picture.** No existing block is reused to stand for something else. The manor's hall stand, the
   homes' pieces, the stories' pieces stay where they are. Each new piece below has its own silhouette at 16 pixels.

### 4.2 What stands where, by family

"Woken" pieces exist today and gain hands with no change to the world. "Added" pieces are new art (4.3).

| Family | Woken (existing blocks) | Added | Why it is this family's |
|---|---|---|---|
| HUB (JUNCTION) | bedside table (-3,0,-12), chest of drawers (-2,0,-12), desk (-1,0,-12), desk (4,0,-3) (`house/HouseFurnishings.java:52-62`): 8 drawers | HALL_CABINET (4,0..1,-12) facing south; SHOE_BENCH (4,0,-10) facing west, under the sealed window | Every reader passes here first and again. It is the room that teaches by standing there: the first chest a reader tries answers. The bench is one push from the cabinet whose top it reaches. Tom's lectern (-3,0,-3) and barrel (3,0,-9), the sofas and the papers are not touched |
| FIRST (three halls) | fragment pieces: STRAIGHT_HALL kitchen bedside table; BENT_HALL dining bedside table, bedroom chest of drawers, dining table, cane chair and stool; CROSS_HALL kitchen and dining bedside tables, dining table, chair and stool (`labyrinth/LabyrinthDomestic.java:24-36`, `house/HouseFurnishings.java:64-81, 97-104`); the homes, unchanged | one HALL_TABLE in STRAIGHT_HALL's wide bay (2,0,-22); COAT_HOOKS at BENT_HALL's bend; UMBRELLA_STAND at a corner of CROSS_HALL's crossing | They are rooms cut off mid-life; their own pieces are enough. One hall thing each so the corridor itself has a hand |
| DOMESTIC (nine halls) | pillars (PILLAR_HALL), stair benches (SERVICE_LANDING) | the domestic set, two to five pieces a hall (4.5) | What a hall of a home holds: where coats, shoes, umbrellas and the things from pockets are put down on the way in |
| STONE (six halls) | benches (STONE_GALLERY), the dry fountain (STONE_CROSSING: its basin answers a hand, no new block), pillars | the stone set (4.5) | "Below twelve doors the house stops pretending to be a home" (`labyrinth/StoneHalls.java:14`). Nothing domestic. Only what the stone has (a loose stone, a slab) and one cache of what somebody carried in and left |
| THEMED (five halls) | LAUNDRY_HALL: the stool "kept to reach the lines" becomes draggable, the washing on the lines gets pockets (the far ones need the stool), the baskets gain a bottom for a crouched hand; STACKS_HALL: the upper shelves answer from the steps; BEDROOM_HALL and ATRIUM_HALL: nothing, their painted doors and their well are what they are | CISTERN_CHAIN on the cistern walk's curb; LIBRARY_STEPS in the stacks' clearing | These halls already answer a hand, and their rule is that nothing comes away ("a line in turn, and nothing comes away", `labyrinth/OrdinaryHalls.java:80`; the book "cannot be lifted", `:86`). So: text only here, no takes. Each is deepened along its own theme |
| VARIANT (six halls) | - | one group each: the domestic set where `!HallwayVariants.deep(place)`, the stone set where deep; BACK_STAIR and LOW_LINTELS wall pieces only | Same halls, other shapes |
| DARK (five halls) | - | no block at all: one or two niches each, at real dead ends (DARK_FORK: the ends of its two dead branches, x -16 z -44 and x 0 z -50) | "smooth ash-grey walls, no fixtures, no light" (`labyrinth/DarkHalls.java:35`). Nothing to see is the place. Hands are the only sense left besides hearing, so the walls are the furniture |
| MAZE (four) | the dining fragments' table, chair and stool: crawl and drag inside the fragment; no drawers (none stand there) | - | A room the maze swallowed |
| REST (five rooms) | QUIET_ROOM desk and chest; QUIET_READING reading desk, armchairs, footstool, cane chair; QUIET_BOOTROOM chest, wall cabinets, stools; QUIET_SUNROOM table (under), three cane chairs; QUIET_SPARE bedside table, dresser, wardrobe and its top, cane chair (`labyrinth/QuietRooms.java:203-309`) | nothing | They are finished rooms, built whole. They get fixed lines, three keepsakes, no noise, no stuck drawers. Note and cache cells stay as they are |
| OWN_VERB (four) | their loose chairs stay with `TraceRooms.chair` | nothing | Dust must stay readable; the kitchen is the visitors' |
| MANOR | the eight household seats set by `decorateManor` (`house/HouseFurnishings.java:118-126`) can be dragged and turned | nothing | It is the one real home and already the reader's: they can break and place there, and its sixty-odd barrels and chests are real inventories with their own memory (`house/HouseMemory.java`). A House line inside the reader's own storage would be the House talking in their things. Not in A (open question 2) |

### 4.3 The new pieces (all new art; one block `HallFurnitureBlock` with a `KIND` and a `FACING`)

| Piece | Size (pixels of one cell unless said) | Moves | For hands |
|---|---|---|---|
| HALL_TABLE | full cell; top 14 to 16, four legs one pixel thick at 2-3 and 13-14 (the formica table's clearances, `house/HouseholdFurnitureBlock.java:58-59`), an apron with one drawer | no | open (1), get under, underside find. It is the table `HID_UNDER` will need in a hall |
| SHOE_BENCH | 16 wide, 10 deep against the wall, 8 high, a lid | heavy | sit, stand on (0.5), open (1), drag |
| UMBRELLA_STAND | 6 by 6, 12 high, against the wall | light | reach in (1), drag |
| COAT_HOOKS | wall fitting in the cell above the floor cell: a rail, three coats, a shelf over them; 3 deep | no | pockets (1), hat shelf (1, high) |
| HALL_CABINET | two cells: 16 wide, 10 deep, 28 high in all | no | lower doors, upper doors, top (high); the one new thing tall enough to stand behind |
| LOOSE_STONE | a full wall block: the hall's own stone with a hairline joint and one edge worn by fingers; it replaces one wall cell at chest height | no | pull it out a hand's width (1) |
| SLAB | full cell; a stone top 14 to 16 on two uprights two pixels thick at the ends | no | get under, underside find |
| SUPPLY_CRATE | 14 cube, rope handles, a stenciled lid | heavy | stand on (0.875), open (1), drag, the loud one |
| PACK_FRAME | 10 by 8, 14 high, leaned on the wall | light | flap (1), side pocket (1), drag |
| CISTERN_CHAIN | an iron ring on the curb and a chain over the edge into the water | no | pull, three times |
| LIBRARY_STEPS | two treads at 6 and 12 | light | stand on, drag |

Textures at 16 pixels under `textures/block/hall/`, drawn by a new `tools/draw_hall_furniture.py` with `--check`, in the
manner of `tools/draw_december_halls.py` (it writes textures, the block JSON through `flicker.dumps`, the blockstates and
the names) and added to the hand-kept list in `.github/workflows/build.yml` (the quick job runs only tools listed there).

### 4.4 How pieces are placed so no door, route or script is harmed

The plan is authored, not rolled: `HouseSets.plan(place)` returns a fixed list per place, like `DomesticLives.plan(home)`.
A test holds every planned piece, and every later drag, to the same reserved cells:

1. Inside `place.room()`, on the builder's own floor set (`HallVariations.floor`, `LabyrinthHalls.floor`), against a wall,
   facing away from it. Never in the door strip.
2. At least four cells (Manhattan) from every door of the place, the rule the halls' own dressing uses
   (`HallVariations.nearDoor`, `labyrinth/HallVariations.java:262-265`); never a door's front cell or the cell beside it,
   where a walker stands (`HallWalkers.front`, `beside`, `labyrinth/HallWalkers.java:188-196`).
3. Never on the entry's axis, cells (0,0,0) to (0,0,-3), or beside it: arrivals are set down there without a collision
   test (`labyrinth/LabyrinthDoors.java:453, 700-702, 769-773`).
4. Never two pieces in one cross-section of a passage three wide, nor in neighboring cross-sections: two clear cells stay
   across every passage as built. (Readers may narrow it further by dragging; they may never close it.)
5. Never a cell another system owns: `HallChanges.position` (ALCOVE_HALL's picture, STONE_ARCADE's lamp, STONE_LANDING's
   rug), `DomesticDisturbances.candidates`, the quiet rooms' note and cache cells, a loose trace chair, a lantern or window
   column, a paper's surface, the homes' boxes and openings.
6. Every high slot has a piece to stand on two to six cells away. Every piece that can be got under has an open cell
   beside it.

Two places worked through from the code's own numbers (the validator decides the rest):

- **JUNCTION** (room x -5..5, z -13..0; doors west (-5,0,-6), east (5,0,-6), north (0,0,-13)): cabinet at (4,0,-12) is 5
  from the north door and 7 from the east; bench at (4,0,-10) is 5 from the east door, clear of Tom's barrel at (3,0,-9),
  reached from (3,0,-10). One crouched push north puts it under the cabinet's top.
- **ALCOVE_HALL** (corridor x -1..1; wide part x -4..4, z -21..-13; second widening x -3..3, z -33..-29; side door
  (-8,0,-17), far door (0,0,-42)): COAT_HOOKS (4,1,-17) west-facing, SHOE_BENCH (4,0,-19), UMBRELLA_STAND (4,0,-14),
  HALL_TABLE (-3,0,-31). The alcove itself stays empty: it is the approach to the side door, and its picture at (-6,1,-16)
  is `HallChanges`'. Two pushes bring the bench under the hat shelf.

### 4.5 The groups, and which hall gets which

| Group | Pieces | Halls (bay) |
|---|---|---|
| Arrivals | COAT_HOOKS, SHOE_BENCH, UMBRELLA_STAND | ALCOVE_HALL (wide part, east wall), VAULTED_HALL (east wall, z -30 to -33), SERVICE_LANDING (landing, east wall, z -18 to -20) |
| The table | HALL_TABLE, sometimes UMBRELLA_STAND | ALCOVE_HALL (second widening), PILLAR_HALL (-2,0,-12, between the pillar rows), OFFSET_HALL, JOGGED_HALL, ZIGZAG_HALL, CRUMBLED_HALL (the outside corner of a turn), VAULTED_HALL (-3,0,-34), STRAIGHT_HALL |
| The cabinet | HALL_CABINET, with a bench or stool in reach | JUNCTION, SERVICE_LANDING (-8,0..1,-11), VAULTED_HALL (3,0..1,-12) |
| Pockets only | COAT_HOOKS without its high slot | FORKED_HALL (0,1,-19): the coats face a reader arriving at the fork; BENT_HALL |
| The cache | SUPPLY_CRATE, PACK_FRAME, side by side | STONE_LANDING (corner 9..10,0,-9), STONE_ARCADE (two bays), STONE_GALLERY (pack alone, (3,0,-31)), STONE_CROSSING (crate alone, beside a pillar), STONE_BEND (crate, outside of the bend) |
| The stone's own | LOOSE_STONE one or two, SLAB one | every stone hall; STONE_DESCENT loose stones only (it is all stair) |

### 4.6 What is in the drawers

**The scheme, a mix of three layers** (`HouseDrawers.find(spot, home, slot, reader)`):

1. **Authored.** A fixed line, and sometimes a thing, for each slot of each authored piece: the hub, the fragments, the
   rest rooms, and every slot that holds a keepsake. Keyed by place, kind and slot (not by cell: QUIET_ROOM is written by
   two passes and which piece ends where is not certain).
2. **Pooled.** Every other slot draws from its family's pool for that kind of slot (table drawer, pocket, loose stone...).
   The draw is fixed per world: the pool is shuffled by a hash of the house origin and the place, and dealt to the place's
   slots in cell order, so a place never repeats a line, every reader finds the same thing in the same drawer, and nothing
   is stored.
3. **Known.** About one pooled slot in six is marked "known". Its line is chosen for the reader who opens it, from what
   that reader has done in the House itself and nothing else: doors behind them (`LabyrinthData.returnDepth`), rests taken
   (`QuietRooms.rests`), things they took from drawers, pieces they dragged, whether they opened this drawer on an earlier
   visit. The line is pinned for that reader the first time, so the drawer does not change its story. Two readers at one
   drawer read different lines, as two readers in one rest room read different notes (`labyrinth/QuietRooms.java:48-50`).
   **Nothing a story did is known here.** That is B's to bleed, and the manor's (`house/HouseRemembers.java`).

Why not the House's 193 papers in the drawers: they have their own surfaces and their own per-reader binding
(`NoteSurfaceBlock`, `HouseCorrespondence`). A paper on top and a thing inside is the pair. Two of the House's unused
household scraps already point from one to the other ("The left drawer sticks...", "the spare bulb is in the drawer",
`house/MarginaliaTexts.java:128, 133`); when one of those is dealt onto a piece, that piece's drawer is the one that sticks,
or the one with the bulb.

**A take is the reader's; the room stays shared.**

- Taking changes no block. The drawer still shows the thing to everyone who has not taken it.
- Per reader, in the reader's own record (`house_hands` store, section 6): the slots they have emptied. For them the
  drawer then reads "You have already emptied this one." (the homes' line).
- Each keepsake lies in exactly one slot in the world, so there are eleven to find and none can be farmed. One take per
  reader, for good, also after a rebuild of the room, also if the thing is lost.
- A piece that moves keeps its contents: slots are keyed by the cell the piece was planned in, not where it stands.
- The thing goes into the pack, never into the selected hand if another slot is free (a full hand is read by Holloway,
  section 5). No room: "Your hands are full."

**The eleven things** (each a new item, `found_<id>`, one to a stack, its own 16 pixel picture drawn by a new
`tools/draw_house_finds.py` in the manner of `tools/draw_domestic_keepsakes.py`; they are the mod's own items, so the
front hall lets them out and in, `docs/HALL_DRAWERS_0_4_255.md`):

| Item | Where, exactly one | Picture |
|---|---|---|
| Loose Door Number | JUNCTION, chest of drawers, upper | a metal numeral, worn so it could be two numbers, two screws |
| Dented Thimble | PILLAR_HALL, hall table drawer | a thimble, one flat dent in the crown |
| Shoehorn | SERVICE_LANDING, shoe bench | a long curved horn, thinned at the thumb |
| Lamp Pull | ALCOVE_HALL, hat shelf (high) | a turned wooden drop on four links of chain |
| Flattened Piton | STONE_DESCENT, loose stone | a steel peg with an eye, one side beaten flat |
| Stopped Pedometer | STONE_CROSSING, supply crate | a round case, a small window of digits, a belt clip |
| Lens Cap | STONE_GALLERY, pack, side pocket | a disc with a pinch grip and a snapped cord |
| Knotted Cord | DARK_FORK, the niche at the end of the west branch | a hank of cord, knots at even spaces |
| Empty Eyeglass Case | QUIET_READING, reading desk | a hinged case, open, a cloth and nothing else |
| Boot Brush | QUIET_BOOTROOM, chest of drawers, lower | a wooden back, bristles worn to a slope |
| Blanket Pin | QUIET_SPARE, dresser | a long pin with a coiled spring, bent and straightened |

### 4.7 The lines (finished; second person, plain, no gender, no color, no age; text in quotation marks is shipped as is)

**Hub (JUNCTION), authored**

1. Bedside table, drawer: "A flashlight with no batteries. A spare bulb is taped to its side. The spare has burned out too."
2. Bedside table, shelf: "Doormats, a stack of them, each worn through in the same place."
3. Chest, upper: "A number off a door, with its two screws. It is not a number you have passed." (Loose Door Number)
4. Chest, lower: "Gloves, all for the same hand."
5. Desk by the north door, drawer: "Luggage tags on loops of string. The address side of each has been cut away."
6. Desk by the north door, kneehole: "Keys laid out flat on a board. The hooks are labeled by room. No two keys are different."
7. Desk by the entry, drawer: "A bell from a counter. Its button has been pushed down so often it stays down."
8. Desk by the entry, kneehole: "A box of lost things: one earring, a watch strap, a single cuff link. Nobody has come back for any of it."
9. Cabinet, lower: "Folding chairs, more than this room could seat."
10. Cabinet, upper: "Blankets for guests. They have been refolded along different lines each time."
11. Cabinet, top: "Up here, where nobody looks: a level, the kind with a bubble. On this shelf the bubble will not settle."
12. Bench, under the lid: "Under the lid, boots. Every size, one of each, all for the left foot."

**Domestic halls, pooled** (and the first halls' fragments, 24 to 26)

13. Table drawer: "Takeout menus for places that would not deliver here."
14. Table drawer: "Rubber bands, a dead battery, and a key that has been filed smooth."
15. Table drawer: "A thimble with a dent in its crown. Someone pushed hard on something that would not give." (Dented Thimble)
16. Table drawer: "Cake candles, burned down a quarter inch and saved."
17. Table drawer: "A phone book with the middle cut out to hold a second, smaller phone book."
18. Table drawer: "Spare buttons in an envelope. The envelope is sealed and has been felt through many times."
19. Under the table: "Taped up under the table, where a hand would have to know to look: a house key. The tape has been pressed down again and again."
20. Under the table: "Gum under the table, a row of it, each piece pressed with the same thumb."
21. Under the table: "From under here you can see the bottom of the drawer. Someone wrote on it, and then sanded most of it away."
22. Bench: "Shoes, every pair tied to its partner by the laces."
23. Bench: "A shoehorn, worn thin where a thumb goes." (Shoehorn)
24. Bench: "Rain boots, still wet inside. There is no weather in this hall."
25. Umbrella stand: "Your hand goes down among the handles. One of them is a cane. One of them is warm."
26. Umbrella stand: "An umbrella, and under it a yardstick with the first foot sawn off."
27. Umbrella stand: "At the bottom, water. An inch of it, and no way for it to have come in."
28. Coat pocket: "A pocket full of ticket halves. Each one admits one."
29. Coat pocket: "In the pocket, a glove. In the glove, a smaller glove."
30. Coat pocket: "Sunflower seed shells, and a house key on a paper clip. The key is still sharp from the cutting."
31. Hat shelf: "On the shelf above the hooks: a lamp pull on a length of chain, cut. No lamp in this hall has a chain." (Lamp Pull)
32. Hat shelf: "A hat box. Inside, tissue paper pressed into the shape of a hat, and no hat."
33. Cabinet, lower: "Table leaves for a table that is not here. Nine of them."
34. Cabinet, upper: "Light bulbs in their sleeves. You shake one. It has burned out. They all have."
35. Cabinet, top: "Dust up here, and a clean square in it the size of a shoebox. Whatever stood here was taken down not long ago."
36. Fragment, bedroom chest: "Pillowcases, ironed flat, and between two of them a pressed moth."
37. Fragment, kitchen bedside table: "A glass of water with a saucer over it. The water is still cold."
38. Fragment, dining bedside table: "Place cards, blank, and a pen with the cap chewed."

**Stone halls, pooled**

39. Loose stone: "The stone comes out a hand's width. Behind it, a piton, beaten flat on one side. Somebody meant to come back up." (Flattened Piton)
40. Loose stone: "Behind the stone, a space the size of a fist, packed with candle ends. None was ever lit."
41. Loose stone: "The stone moves. Behind it is another stone, and that one is warm."
42. Loose stone: "A gap behind the stone, and in it a coil of fishing line. One end is tied to nothing. The other goes back into the wall, and it is taut."
43. Crate: "Ration tins, opened from the bottom and put back upright."
44. Crate: "A pedometer, stopped. The number in its window is larger than these halls can account for." (Stopped Pedometer)
45. Crate: "Batteries, sorted into two bags. Both bags are labeled dead."
46. Pack, flap: "A sleeping bag, rolled tight and tied. It has never been unrolled. The ties are worn through from being carried."
47. Pack, side pocket: "A lens cap. The lens went on without it." (Lens Cap)
48. Pack, side pocket: "A notebook swollen with damp. The pencil tied to it has been sharpened down to the length of a tooth."
49. Under the slab: "Under the slab, cut into the stone where only someone lying here would find them: a row of marks. You fit your fingers to them. They fit."
50. Under the slab: "The underside of the slab is smooth in one place, the size of a shoulder."
51. The dry fountain: "Dry. In the dust at the bottom, the marks of fingers that felt around in here before yours."

**Themed halls, authored (nothing comes away)**

52. Laundry, a basket to the bottom: "Under the sheets, at the bottom: one sock, and inside it a second sock, and inside that something small and hard. You leave it."
53. Laundry, a pocket on the line: "A pocket, still damp. A clothespin, split along the grain. It went through the wash holding nothing."
54. Laundry, the far pocket, from the stool: "From up here you can reach the far pocket. A tissue, washed into one hard pellet, and a coin with no face left on it."
55. Cistern, first pull: "The chain comes up an arm's length and stops. Something below is holding its end."
56. Cistern, second pull: "It comes easier now. Wet links, then dry ones. The dry ones should not be dry."
57. Cistern, third pull: "The end of the chain. A lead weight for finding how deep. The cord on it is knotted at every arm's length, and the knots run out before the cord does."
58. Stacks, upper shelf: "Up here the books are shelved spine in. You pull one. It is carved from a single block of wood, pages and all."
59. Stacks, upper shelf: "Behind the top row, lying flat: a dome of glass for reading small print. Under it the grain of the shelf is very large."
60. Stacks, a gap: "A gap the width of one book. Your hand fits. At the back there is another hand's width of shelf, and then more."

**Dark halls, authored (touch only)**

61. "Your hand finds a ledge at shoulder height. On it, a cord with knots along it, one to a hand's width. Someone was counting." (Knotted Cord)
62. "A gap in the wall, low down. Inside, cloth. A sleeve. There is the weight of an arm in it until you let go, and then there is not."
63. "A shelf cut into the wall. Matches, a full box by the rattle. Each one you try has been struck before."
64. "Your fingers find scratches in the wall, four and a stroke, four and a stroke. They go on farther than you can reach."
65. "A hollow in the wall the size of a head. The air inside it is warmer than the hall, and it moves."
66. The first niche again, for a reader who took the cord: "The ledge is bare. You count the knots on the cord by feel. There is one more than there was."

**Rest rooms, authored**

67. QUIET_READING, reading desk: "An eyeglass case, empty, sprung so many times the hinge has gone soft." (Empty Eyeglass Case)
68. QUIET_BOOTROOM, chest, upper: "Boot laces in pairs, waxed. One pair has been left out. It is the right length for yours."
69. QUIET_BOOTROOM, chest, lower: "A boot brush with the bristles worn to a slope. Whoever used it leaned to one side." (Boot Brush)
70. QUIET_BOOTROOM, wall cabinet: "Cups, one for everybody who has rested here. You do not count them."
71. QUIET_SPARE, bedside table: "A night's worth of things: earplugs, a glass, a pill sorter with every lid open."
72. QUIET_SPARE, dresser: "Under the towels, a blanket pin as long as your hand. It has been straightened at least once." (Blanket Pin)
73. QUIET_SPARE, wardrobe: "Hangers, and one coat in a bag. The bag has been opened along the seam and sewn shut again."
74. QUIET_SPARE, wardrobe top: "On top, a suitcase. It is packed. The tag on its handle has been filled in and gone over until the card tore."
75. QUIET_ROOM, chest, upper: "Spare blankets. The one on top was folded while it was still warm."
76. QUIET_ROOM, chest, lower: "A sewing kit in a candy tin. The needle is threaded."
77. QUIET_ROOM, desk: "Writing paper, a full box, and a pen that ran dry on the first sheet without leaving a word."
78. QUIET_SUNROOM, under the table: "Under the table the wood is unfinished. Somebody has drawn on it in pencil, lying where you are: a house, and a door, and more doors."

**Known to one reader** (pinned the first time; only from what the reader did in the House)

79. Doors behind them: "Pencil marks on the floor of the drawer, in fives. You count them. It is the number of doors behind you."
80. After a take: "A drawer lined with felt, cut to hold small things. One of the shapes is the thimble. You have the thimble." (the thing named is one they took)
81. After a dozen drags: "Felt pads for chair legs, a full sheet, none used. Somebody would like you quieter."
82. After three rests, in a rest room: "A pillowcase with a crease pressed in. It has been slept on as many times as you have rested."
83. The same drawer on a later visit: "The same drawer. Everything in it has been moved a little to the left."

**The few plain lines** (new ones only; the others are the homes' and are kept word for word)

84. "Your fingers reach the edge and no farther. You need something to stand on."
85. "It sticks. A hard pull would open it, and be heard."
86. "Your shoulder finds a gap in the wall."
87. "It does not move for one pair of hands."
88. "It is heavy, but it moves."

### 4.8 How it reaches worlds that already exist

A place is carved once and never dressed again on a load or an update; only an operator's rebuild carves it fresh. So:

- **Woken pieces need nothing.** They are the blocks already standing. This is the first slice for that reason.
- **New builds**: `HouseSets.fresh(level, base, place)` runs at the builder's tail, right after
  `HouseFurnishings.decorate` (`labyrinth/LabyrinthBuilder.java:676`), then replays recorded moves.
- **Standing worlds**: `HouseSets.settle(level, origin, data)`, one background pass shaped like the two the tree already
  trusts (`HallChanges.advance`, `labyrinth/HallChanges.java:27-41`; `DomesticContinuity.tick`): one place a tick at most;
  only a place that is built (`LabyrinthBuilder.isPlaceReady`), vacant and unseen (`SceneVacancy.ready(level, area, 48)`);
  a floor piece goes only into air with air above, a sturdy floor below and no block entity; a LOOSE_STONE replaces a wall
  cell only if it is still exactly the builder's wall; the two halves of a cabinet go in together or not at all. Each
  piece is tried once and marked, placed or not: "No deferred retry can put a prop back over a later player edit"
  (`:37`). Not on a test server, not while the builder is carving. Nobody ever sees a piece arrive.
- **Dark halls** need no arrival: no block changes. **Rest rooms, fragments, the manor**: nothing is added.
- **An operator's rebuild** of one place: the plan is set fresh, recorded moves are replayed where the cell is free, takes
  and pinned lines are the readers' and stay.

## 5. What makes it matter

Only what the code does today, plus four small changes named as such.

| Verb | What answers it today | Reference |
|---|---|---|
| A drag | Holloway on patrol leaves his doors and walks to the sound; Johnny, following, goes to it. Only if they could not see the mover. For 200 ticks. He says "Furniture. Nobody lives in there to move it." once | `labyrinth/HouseCarry.java:22-32`; `labyrinth/HallWalkers.java:120-127`; `labyrinth/HollowayHalls.java:65-71` |
| The same drag, used | a decoy: the sound is where the piece stopped, not where the reader went. Walkers are only in ordinary corridors (`LabyrinthPacing.ordinary`, `labyrinth/LabyrinthPacing.java:23-29`), which is exactly HUB, FIRST, DOMESTIC, STONE, THEMED, VARIANT, DARK and the mazes: the families furnished here | |
| A piece in the way | walkers do not find paths; they step straight, then along one axis, and stop at what collides (`Truant.walkClear`, `labyrinth/Truant.java:257-265`). A dragged crate holds him where a wall would. Holloway gives a door up after 400 ticks | `labyrinth/HollowayHalls.java:72-78` |
| Standing behind the cabinet or a pillar | Holloway sees a reader within 12 blocks only eye to eye. Unseen, he walks his doors and goes; the reader never has to show him their hands | `labyrinth/HollowayHalls.java:38-40` |
| Carrying what was taken | he reads both hands (`empty(p)`, `:61`): empty hands, kept so, earn his warning about the reader's own doors; a thing in the hand earns his aim and "keep back". What comes out of a drawer should go in the pack | `:45-57` |
| A back turned to the hall | the House changes only what nobody watches (`house/HouseWatchers.java`, a view cone of about 75 degrees): a walker is put in where no one can see (`HallWalkers.hidden`, `labyrinth/HallWalkers.java:203`), a piece is tipped, a light is taken. More drawers put more backs to more corridors. Nothing new is needed for this to be true | |
| A hand in the dark | in the dark halls lights are taken; a niche needs none | `labyrinth/DarkHalls.java` |

The four changes:

1. **A yanked drawer is a noise**: `HallWalkers.heard(level, reader, at, false)` from `HouseDrawers` (reach 14).
2. **`HallWalkers.heard` is kept to its own floor and place** (`labyrinth/HallWalkers.java:120-127` has no such test, and the
   walkers have no gravity): a noise more than 3 blocks above or below, or in another place, is not heard. With furniture in
   every hall this stops being a corner case.
3. **Ear to the floor**: `HouseCarry.tick` also carries the corridor walker's steps to a reader who is lying down in his place.
4. **He does not stay stuck** (optional, last slice): a walker who has made no ground for 40 ticks against a piece that
   moves puts it one cell aside, with the scrape. A barricade buys seconds and is heard being undone.

What does not answer, and is not pretended: the Mother reads where a reader is and nothing here hides from her; no
threat comes through a dealt door; the closed halls (FIRE_DOORS, ROOM_ABOVE, RAINWARD_FENCE) keep their own rules.

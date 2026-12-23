# House hands, the lean cut: the least that works, and what must not break

Design for work A (the House's own verbs made dense in the House). Angle: the smallest set of changes after which the
mechanics are no longer sparse, the order to ship them in, and for every piece kept, what it can break and the guard.
Existing worlds are the main case throughout.

Read-only work. Nothing was built, run or tested. Facts are cited `file:line`; paths are under
`src/main/java/io/github/knaitoe/theoldesthouse/` (`L/` = `labyrinth/`, `H/` = `house/`, `G/` = `gametest/`).
Line numbers are those of the working tree at commit `e56393ec2`. Two commits landed while this was being written and the
design is built on them, not beside them: `a73fdf0c9` added `L/HouseGround.java` (the line) and `G/HouseGroundTests.java`;
`e56393ec2` added `L/HouseAbilities.java` (the record work B spends from). Where a statement is my inference it says so.

Words: **reader** = player. **Own place** = `HouseGround.own(place)`. **Plain place** = one of the 42 places named in
section 2. **Strip** = the 16 blocks south of a place's entry door that are copied over on every arrival.

---

## 1. The idea in ten lines

1. Nothing new is invented. The House already has every verb the owner listed; each one answers in one flat per world, or
   one hall. The work is to make the same hands answer wherever the House's plain rooms already hold something to answer.
2. **Move.** Every light piece of the House's furniture (chair, stool, armchair, footstool, a table standing free) drags,
   pushes and turns with exactly the gesture the four homes use today, in 42 plain places and in the manor.
3. **Under.** Every such table can be got under, the same way. No new state: the body is simply down there.
4. **Search.** Every chest of drawers, bedside table and desk that stands in a plain place opens, each with its own line.
5. **Doors.** Listening, knocking, the wedge and a friend holding a door stay exactly as they are. Two things are added
   at a plain hall's doors: a knock is now a noise the man walking that hall comes to, and a crouched hand on the latch
   gives a crack that says only whether someone is standing in the next hall.
6. **Noise.** A dragged piece, a pulled drawer and a knock are heard by the hall's walker, in that hall only. Turning a
   piece, the crack, and crouching are quiet. That is the whole noise model and it is the code's own, made true everywhere.
7. **Bare halls get something to put a hand on.** Seventeen halls gain one small arrangement each (two or three existing
   pieces). In a world that already exists they are set at the door, in the same tick a reader next arrives, into air only.
8. It will feel dense because the count changes where readers actually walk: today a chair answers in 1 home of 4, sealed
   until ten passes (`L/DomesticLives.java:24-35`); after this, in the hub, the three first halls, the nine plain halls,
   six hallway variants, five rest rooms and the manor, from the first minute.
9. It stops dead at every story: one predicate, already in the tree (`HouseGround`), asked first by every new handler, and
   a test that clicks a chair, a table, a drawer and a door in every one of the 273 places and in the private rooms.
10. Baseline stays under what work B grants: a table does not hide anyone from Holloway and no door can be held shut.
    Those two remain exactly what `HouseAbilities.HID_UNDER` and `HELD_DOOR` (`L/HouseAbilities.java:49-54`) are for.

What is deliberately small: no new block, no new art, no new packet, no client code, no new entity, no new sound, no
change to how a door is crossed, no concealment state, no new listener, and no pass that runs on a clock.

---

## 2. The line

### 2.1 Two questions, asked in this order

| # | Question | Asked with | Status |
|---|---|---|---|
| 1 | Is this the House's own ground at all, and never a story? | `HouseGround.at(level,pos)` (`L/HouseGround.java:43-50`), `HouseGround.manor(level,pos)` (`:64-68`), `HouseGround.vestibule(level,place,pos)` (`:57-61`), `HouseGround.stands(p)` (`:79-83`) | exists at HEAD |
| 2 | Is this one of the own places where a loose hand breaks nothing? | `HouseHands.plain(level,pos)` (new, below) | to add |

Question 1 is the owner's line and is already kept in one class. `HouseGround.own` (`:37-40`) is `kind()==GRAY`, not one
of `ANNEXES` (HOTEL_GROUNDS, HOTEL_HALLWAY, FEET_UP_LATER, SPEAK_UP, `:33-34`), not `SceneInstances.copyable`, carved
(`slot()>=0 && room()!=null`). `at` pairs the position with the level's dimension
(`dimension.equals(NovelRooms.dimension(place))`, `:49`), because `LabyrinthPlaces.placeAt(origin,pos)` has no dimension
argument (`L/LabyrinthPlaces.java:252-262`) and the two House dimensions share slot numbers. It returns null in the manor,
in the seven READ rooms and in every private site, because none of those is a slot `placeAt` finds; the manor has its own
predicate. That is 149 own places (153 gray less four annexes; counted by `G/HouseGroundTests.java`
`noStoryIsTheHousesOwnGroundPlaceByPlace`).

Question 2 is this design's. The 149 own places include loops whose cells are rewritten every lap, hazard halls with their
own controllers, puzzle rooms where a wedge or a dragged chair **is** the puzzle, Johnny's ten places, the Sphinx's, and the
yard. A generic hand there breaks a tuned room. So the new verbs answer in a named subset, and the subset is a literal list.

### 2.2 `HouseHands.PLAIN`: the 42 places, by name

```java
// L/HouseHands.java (new, public final, beside HouseGround)
public static final Set<LabyrinthPlace> PLAIN = Collections.unmodifiableSet(EnumSet.of(
    // the hub and the three first halls (4)
    JUNCTION, STRAIGHT_HALL, BENT_HALL, CROSS_HALL,
    // the plain domestic halls (9) = HallVariations.domestic, L/HallVariations.java:17-22
    ALCOVE_HALL, OFFSET_HALL, SERVICE_LANDING, JOGGED_HALL, FORKED_HALL, PILLAR_HALL, ZIGZAG_HALL, VAULTED_HALL, CRUMBLED_HALL,
    // the stone halls (6), L/StoneHalls.java:22-26 less STONE_DUST and the two below
    STONE_GALLERY, STONE_CROSSING, STONE_DESCENT, STONE_ARCADE, STONE_BEND, STONE_LANDING,
    // the themed ordinary halls (5) = OrdinaryHalls.HALLS, L/OrdinaryHalls.java:31
    LAUNDRY_HALL, BEDROOM_HALL, ATRIUM_HALL, CISTERN_HALL, STACKS_HALL,
    // the plain hallway variants that stand in the interior (6)
    PARALLEL_PASSAGE, BACK_STAIR, CROSSED_GALLERIES, THREE_VAULTS, DIVIDING_WALL, LOW_LINTELS,
    // the dark halls (5), L/DarkHalls.java:62
    DARK_LONG, DARK_FORK, DARK_MAZE, DARK_SPIRAL, DARK_EDGE,
    // the rest rooms (5) = QuietRooms.FAMILY, L/QuietRooms.java:55
    QUIET_ROOM, QUIET_READING, QUIET_BOOTROOM, QUIET_SUNROOM, QUIET_SPARE,
    // the two trace halls (2)
    DUST_HALL, STONE_DUST));

/** The plain place a block is in: own ground, interior, inside the room, north of the door. Null anywhere else. */
public static @Nullable LabyrinthPlace plain(ServerLevel level, BlockPos pos) {
    if (!level.dimension().equals(HouseDimensions.INTERIOR)) return null;
    var place = HouseGround.at(level, pos);
    if (place == null || !PLAIN.contains(place) || HouseGround.vestibule(level, place, pos)) return null;
    var origin = HouseSavedData.get(level.getServer()).houseOrigin();
    var rel = pos.subtract(LabyrinthPlaces.base(origin, place));
    return rel.getZ() <= 0 && place.room().isInside(rel) ? place : null;   // homes pass their own wider test, 3.1
}
/** A hand's own: the reader stands on the House's ground and the block is on plain ground or in the manor. */
public static boolean works(ServerPlayer p, BlockPos pos) {
    return HouseGround.stands(p) && (plain(p.serverLevel(), pos) != null || HouseGround.manor(p.serverLevel(), pos));
}
```

Every new handler starts with `HouseHands.works(p,pos)` (or `plain` where the manor is not meant) and returns false
before reading anything else. `HouseGround.stands` (`:79-83`) is what refuses a spectator, a dead reader and one the finale
has taken (`FinaleProgress.committed`).

### 2.3 Why each other own place is left out (107 places)

| Left out | Count | What a loose hand would break there | Evidence |
|---|---|---|---|
| Loops: LONG_HALLWAY, SPIRAL_STAIR | 2 (+HOTEL_HALLWAY, already an annex) | `LabyrinthLoops.restore` rewrites every open cell each lap: a moved piece is erased or doubled | `L/LabyrinthBuilder.java:646`; taxonomy.md family H |
| Mazes: GRAY_CORRIDOR, FOLDED_MAZE, DEEP_MAZE, ABYSS_MAZE | 4 | fold planes swap cells; `LabyrinthMaze.restoreMigration` restores them on a rebuild | `L/LabyrinthMaze.java:28-30`; `L/LabyrinthBuilder.java:679` |
| Scripted halls: DELIVERY_PASSAGE, ROOM_ABOVE, SOFT_LANDING, FIRE_DOORS, RAINWARD_FENCE, SUBMERGED_DOORWAY | 6 | each has its own controller and its own furniture verb with the opposite input mapping; `DeliveryPassage.canReset` is blocked by anything on a start cell | furniture.md 9, 10, 11 |
| Hazard halls and hazard maps, trial rooms | 36 | cells rewritten by the hazard; tuned positional catches (`L/FireDoors.java:308`) | `L/HallwayVariants.java` `hazard`; `LabyrinthPacing.physicalTrial`, `anomaly` |
| Puzzle rooms | 27 | the wedge and the dragged chair are the solutions (PROPPED_DOOR, SPRUNG_ROOMS, AIRING_ROOMS, SETTLING_FLOOR, FOLDING rooms) | `L/TraceRooms.java:248, 269-306`; furniture.md 5, 7, 8 |
| Johnny's ten places, the Sphinx's four | 14 | one scene clock in the world; actors sit by standing in a seat block's cell (`L/ActorSeat.java`) | threats.md 4.3 |
| The yard and the two outdoor hallway variants | 16 | other dimension; no furniture; the yard has its own leased crawl (`L/YardCrawl.java`) | crawl.md 3.4 |
| FAMILIAR_KITCHEN, EXPLORER_CAMP | 2 | the kitchen's chairs are `TraceBlock`s with a per-reader record and visitors who sit (`L/FamiliarRoom.java:268-300`, `L/KitchenVisitors.java:437-443`); the camp was not read | furniture.md 5 |

The counts by family are the taxonomy map's and sum to 107 with it; the test in 8.1 does not depend on them, only on the
literal list above.

Nothing in this table loses anything it has today. Listening, knocking, the wedge, sitting and each room's own verbs stay
as they are everywhere. Only the five **new** answers (move outside a home, under outside a home, search outside a home,
the crack, the lure) are confined to `PLAIN` and the manor.

### 2.4 The places that are not own at all

| Kind | Places | How code refuses |
|---|---|---|
| Stories | 111 (`isVignette()`, `L/LabyrinthPlace.java:910-912`) | `HouseGround.own` false, so `at` null |
| Story annexes dealt as gray | 4 | `HouseGround.ANNEXES` |
| Per-reader copies of a story | every `SceneInstances.copyable` place, west of the stack | `placeAt` resolves a copy to its story (`L/SceneInstances.java:219-228`), which is not own |
| READ rooms (INTERLUDE) and LAKE_HOUSE_EMPTY, HALLWAY_END | 7 + 2 | kind is not GRAY; the READ rooms are not slots, so `at` is null there |
| Private sites: `LiteraryCopies`, `BorrascaSites`, `BackseatSites`, `SiloSites` | n | all stand in OUTSIDE (`L/LabyrinthDoors.java:1247-1248`); `plain` is interior only, and none is a slot |
| The finale | 1 | `HouseGround.stands` refuses a committed reader |
| A story's strip (dressed as the hall the reader left, furniture copies included) | every story | the strip is inside the story's slot, so `at` is null (`G/HouseGroundTests.java`, "nor is the strip on the story's side of its door") |
| A plain place's own strip | 42 | `HouseGround.vestibule` true, so `plain` is null |

The last two rows are the ones a block-type gate would have got wrong. `copyVestibule` (`L/LabyrinthDoors.java:1036-1077`)
copies block states from 16 deep and 7 either side of the door a reader leaves by into the strip of wherever they arrive,
so a chair standing near a hall door stands a second time in the next place's strip, a story's included. A copy must never
answer: in a story because it is the story's ground, and in a plain place because the copy is erased at the next arrival
and, dragged north through the door, would be a chair made from nothing each time. `plain` refuses both.

### 2.5 "Impossible to enter with a working House verb"

- No new verb keeps state on the reader. Getting under a table is one `setPose` and a teleport; vanilla holds the body
  down only while it does not fit (`L/DomesticChairs.java:52-63`; crawl.md 2). There is no lease, no flag, no forced pose
  to carry through a door. (This is the reason the design does not add a forced-pose hide: crawl.md risk 4.)
- The only per-reader memory added is "told once" and the promised walker of 3.4; the first is asked only under
  `HouseGround.stands`, the second is dropped on every arrival.
- Hints are the House's too: `HouseHands.tell` returns without speaking unless `HouseGround.stands(p)`.
- Proven by test 8.2, which makes the clicks in every place, not only asks the predicate.


# Furniture: every mechanic that lets a reader move furniture, and what generalizing the House's one takes

Research map for the "House verbs" work (assignment key: `furniture`). Read-only research, begun at HEAD `fc84619de`.
While it was being written two commits landed (`a73fdf0c9`, `e56393ec2`; HEAD at the end `e56393ec2`). They add
`L/HouseGround.java`, `L/HouseAbilities.java` and two test classes and touch `AccountAfterwards` and `WitnessAccount`; no
file cited below changed in them, so the line numbers hold at the new HEAD. Section 16.8 covers `HouseGround`. One cited
file had uncommitted edits by another job at the end: `G/HallWalkerTests.java` (two lines added after `:43`, and the hearing
test moved to a batch of its own); line numbers given for that file are the committed ones.
Nothing was built, run or tested; every statement below comes from reading source. Where something was not read or could
not be settled it says so (section 20).

## 0. Conventions and one correction

Paths are relative to the repository root, shortened like this:

| prefix | stands for |
|---|---|
| `L/` | `src/main/java/io/github/knaitoe/theoldesthouse/labyrinth/` |
| `H/` | `src/main/java/io/github/knaitoe/theoldesthouse/house/` |
| `N/` | `src/main/java/io/github/knaitoe/theoldesthouse/network/` |
| `C/` | `src/main/java/io/github/knaitoe/theoldesthouse/client/` |
| `G/` | `src/main/java/io/github/knaitoe/theoldesthouse/gametest/` |

**Correction to the assignment text:** `HouseholdFurnitureBlock` is `H/HouseholdFurnitureBlock.java` (package `house`), not
`labyrinth/`. `home.local()` is **not** used by `DomesticChairs`; it has its own stricter `inside(h,r)` (`L/DomesticChairs.java:25-27`).
`Home.local()` is used only by `DomesticSearch.handle` (`L/DomesticSearch.java:65`) and `DomesticLives.join` (`L/DomesticLives.java:192`).

Sibling maps in the same folder cover neighbouring ground and are referred to, not repeated: `taxonomy.md` (how places are
built and rebuilt, the passes that touch a standing place, the manor), `census.md` (what stands where). Claims taken from them
without my own re-reading are marked "(sibling map, not re-read)".

"Reader" = player. "GRAY place" = `LabyrinthPlace.Kind.GRAY` (`L/LabyrinthPlace.java:820-837`, `isGray()` `:1001`).

## 1. The short version

1. There are **nine** separate player-facing furniture movers in the mod and they share almost no code. Eight live in GRAY
   places today: `DomesticChairs` (the four homes), the `TraceRooms` loose chair (five rooms), the `DomesticSearch` bookcase
   (one home, once), `FoldingRooms` (partitions and a sideboard), `SettlingFloor` (a cabinet), `DeliveryPassage` (roll cages),
   `FireDoors` (a stacking chair carried as an item) and `SubmergedDoorway` (floating pieces). The one free-carry mechanic,
   "Moving Day", is the vignette `VACANT_POSSESSION` (`VacantPossession` + the `VacantPiece` entity).
2. Their **input mappings disagree**: `DomesticChairs` and the trace chair pull on a plain click; the cages, the cabinet and the
   partitions push on a plain click; crouch means push (chairs, low grip), turn (chairs, high grip; trace chair; sideboard),
   pull (cages) or crawl under (tables). Section 18 has the table.
3. `DomesticChairs.handle` is tied to the homes in eight places (section 15): the `HOMES` loop and its bases, the strict
   home box `inside`, the home's built/sealed flags, the `:chairs` edit compound inside the one big `domestic_lives_0128` tag,
   the per-reader hint flag in that same tag, the students-only table rule, and `route()`, which knows the home's two entrance
   squares, `DomesticDuct.mouth` and `DomesticSearch.reserved`. The replay half, `restored()`, is called only from
   `DomesticLives.fresh` and only for **plan cells of a home**.
4. Only `DomesticChairs` (a) animates the move on clients (`FurnitureSlidePayload`), (b) makes the noise that hostile mobs and
   the hall walkers hear (`HouseCarry.scrape` -> `HallWalkers.heard`), (c) saves an edit record that a rebuild replays, and
   (d) checks walking routes. The trace chair does none of the four.
5. A place-agnostic version needs, at least: a place gate that is not the block type (household furniture is also what
   vignettes are furnished with, and furniture is **copied into every destination's vestibule** by `copyVestibule`); an edit
   store keyed by place id and base; a replay hook at four distinct builder tails; reserved cells for doors, scripted seats
   and walkers; a walkability test that is not "is air"; and a client animation that accepts the blocks it will move.
   The place gate itself was committed while this map was being written, as `L/HouseGround.java` (section 16.8); nothing
   in the furniture code calls it yet, and it draws the line at "the House's own ground", which is wider than "safe for
   furniture".
6. The sharpest ways it can go wrong are listed in section 17. The three I would not have guessed before reading:
   `copyVestibule` duplicates any chair left within 16 blocks in front of a door into the next place's vestibule, including a
   vignette's; `LabyrinthDoors.safeLanding` falls back to the cell in front of a door **without a collision test**, so a chair
   parked there receives the returning reader inside it; and `HallWalkers.heard` has no place test and the walker then moves in
   3D toward the noise with no gravity, so a noise on another level of the same place (a stair, a gallery) pulls him off his floor or to a wall; a slot directly
   above or below is at the very edge of the heavy reach.

## 2. Inventory: one row per mechanic

| # | mechanic | code | place(s), kind | what moves | block or entity | saved and replayed? | animated on clients? | noise to walkers? |
|---|---|---|---|---|---|---|---|---|
| A | drag / push / turn, crawl under table | `L/DomesticChairs.java` | the four homes in STRAIGHT_HALL, BENT_HALL, CROSS_HALL (GRAY) | 5 kinds of `HouseholdFurnitureBlock` | block | yes (`domestic_lives_0128` `:chairs`, replay in `DomesticLives.fresh`) | yes (`FurnitureSlidePayload`) | yes (`HouseCarry.scrape`) |
| B | pull / turn the loose chair | `L/TraceRooms.java:209-236`, `L/TraceBlock.java:98-104` | DUST_HALL, STONE_DUST, SPRUNG_ROOMS, AIRING_ROOMS, FAMILIAR_KITCHEN (all GRAY) | `TraceBlock` CHAIR | block | world block only; a per-reader "where I left it" note; no replay | no | no |
| C | slide the bookcase | `L/DomesticSearch.java:68-73, 106-125` | students' home, BENT_HALL (GRAY), once | `UncannyFurnitureBlock` BOOKCASE | block | yes (`:passage` flag, `DomesticSearch.restored`) | yes | yes (heavy) |
| D | push partitions; pull / turn the sideboard | `L/FoldingRooms.java:187-221` | FOLDING_ROOM, FOLDED_ROOMS (GRAY puzzles) | `FoldBlock` partition rows; `FoldBlock` SIDEBOARD | block | world block only | no | no |
| E | lean on the cabinet | `L/SettlingFloor.java:226-240` | SETTLING_FLOOR (GRAY puzzle) | `SettlingBlock` CABINET | block | world block only | no | no |
| F | push / pull roll cages | `L/DeliveryPassage.java:186-205` | DELIVERY_PASSAGE (GRAY hall) | `DeliveryCageBlock` (two high) | block + 5-tick `BlockDisplay` | world block; reset to start after 1200 empty ticks | yes, server-side displays | no |
| G | carry a stacking chair, bar or prop a door | `L/FireDoors.java:142-233` | FIRE_DOORS (GRAY hazard) | `OrdinaryHallRegistry.CHAIR` item | item + room tag | hazard room tag; returned to the bay on leaving | n/a | no |
| H | tie, push, pull floating furniture | `L/SubmergedDoorway.java:166-182` | SUBMERGED_DOORWAY (GRAY hazard) | four pieces as block displays | displays + room tag | hazard room tag | n/a | no |
| I | lift, drag, co-op carry ("Moving Day") | `L/VacantPossession.java`, `L/VacantPiece.java` | VACANT_POSSESSION (ONE_SHOT vignette) | the flat's pieces | entity + item + blocks | in memory per flat; per-reader vignette record | entity sync | no |

Scripted, one-off moves inside vignettes (not general mechanics) are in section 13.

`git grep -l 'FurnitureSlide'` returns six files only: `C/FurnitureSlideClient.java`, `C/HouseDoorSwingClient.java`,
`L/DomesticChairs.java`, `L/DomesticSearch.java`, `N/FurnitureSlidePayload.java`, `N/HouseNetwork.java`. Callers of
`HouseCarry.scrape`: `L/DomesticChairs.java:88` and `L/DomesticSearch.java:71`, nothing else.

## 3. Mechanic A: `DomesticChairs` (the House's own furniture verb)

File: `L/DomesticChairs.java` (141 lines). Class doc, `:13`: "Ordinary furniture inside the four unoccupied homes. Scene seats
stay under their scripts." History: commits `70a107cca` (pull and turn, routes, remembered positions), `322e6c1f1` (push by the
legs; the students' table), `8924362f7` (animation, search, the bookcase passage), `424bd8cc5` (0.4.824: the hint, the noise the
hall walkers hear). No file under `docs/` names `DomesticChairs`, `FurnitureSlide` or `HouseCarry` (`git grep` over `docs`).

### 3.1 Where it works

- Dimension `HouseDimensions.INTERIOR` only (`:38`, compared with `!=`).
- Only inside one of `DomesticLives.HOMES` (`L/DomesticLives.java:24-28`): `family` (STRAIGHT_HALL, x -20..-7, z -26..-14,
  opening (-7,0,-20)), `students` (BENT_HALL, x 7..20, z -18..-7, opening (7,0,-14)), `drinker` (BENT_HALL, x -8..1,
  z -36..-24, opening (-8,0,-29)), `grandmother` (CROSS_HALL, x -19..-8, z -8..3, opening (-10,0,-8)). A world selects one
  home, with a one-in-four chance of a second from another hall (`selection`, `:30-35`).
- Inside means `inside(h,r)` (`:25-27`): `r.y == 0` and strictly inside the box (`x0 < x < x1`, `z0 < z < z1`). The home's
  wall ring, the passage to the hall, the hall itself and every other level are outside.
- The home must be built and not sealed: `tag.getBoolean(key)` and no `key+":join"` (`:51`); otherwise the click is not handled.
- Pieces (`movable`, `:19-24`): `HouseholdFurnitureBlock` of kind CANE_CHAIR, KITCHEN_STOOL, GREEN_ARMCHAIR, FLORAL_ARMCHAIR,
  FORMICA_TABLE. BLUE_SOFA, FOOTSTOOL and the case goods are not movable. A table moves only in the students' home and only
  when it touches no other table (`:71`; comment `:69-70`: "the grandmother's table must remain under its original recipe on a
  rebuild").
- Where those pieces stand in the plans (`L/DomesticLives.java:101-139`): family, two joined tables at (-11,0,-22) and
  (-10,0,-22), cane chairs at (-11,0,-21), (-10,0,-21), (-9,0,-22), stools at (-11,0,-23), (-10,0,-23); students, table
  (10,0,-14), cane chair (9,0,-14), stool (10,0,-13); drinker, green armchair (-1,0,-26); grandmother, floral armchair
  (-18,0,0), green armchair (-16,0,0), table (-11,0,-2), cane chair (-12,0,-2), stool (-11,0,-1).

### 3.2 How the click gets there

`HouseSitting.onRightClick` (`H/HouseSitting.java:137-153`), a plain listener on `PlayerInteractEvent.RightClickBlock`
(registered `TheOldestHouse.java:156`): server side, `MAIN_HAND`, **empty item stack**, a `ServerPlayer`. It tries, in order,
`ServiceCut.handle`, `DomesticSearch.handle`, `DomesticChairs.handle` (`:141-142`); the first that returns true cancels the event
with `SUCCESS`. If none does: a crouching reader gets nothing more (`:147`), a `TraceBlock` chair is left to its own block use
(`:148`), anything else goes to `HouseSitting.sit` (`:149`). `Wedges.click` runs earlier on the same event at
`EventPriority.HIGH` (`L/Wedges.java:82`) but only for door blocks. `HouseMirrorSyncEvents.onRightClick` also listens
(`TheOldestHouse.java:312`), and queues the clicked cell and its six neighbours for the manor mirror (`H/HouseMirrorSyncEvents.java:179-198, 342-356`);
being registered later at the same priority, it is skipped for a click a verb has cancelled (section 16.1, item 5).

### 3.3 Input mapping

Guards first (`:38-39`): a movable piece, reader alive, not spectator, not a passenger, within 4 blocks of the block's centre
(`distanceToSqr <= 16`), **main hand empty**.

| reader | piece | where the hand lands | result | code |
|---|---|---|---|---|
| standing | chair, armchair | at or below the seat (`hitY - y <= 9/16 + .03`, `TraceBlock.onSeat`, `L/TraceBlock.java:106-107`) | not handled: the reader sits down (`HouseSitting.sit`) | `:45` |
| standing | chair, armchair | above the seat (back, arms) | **pull** one cell toward the reader | `:45, :77` |
| standing | stool | the top face | not handled: sits | `:44-45` |
| standing | stool | any side face ("pulled by its edge", `:35`) | **pull** | `:45, :77` |
| standing | table | anywhere | **pull** (students' free table only; any other table: not handled) | `:71, :77` |
| crouched | chair, stool, armchair | low grip, `hitY - y < 7/16` (the legs) | **push** one cell away | `:42` |
| crouched | chair, stool, armchair | anything higher | **turn** 90 degrees clockwise, same cell | `:43, :82` |
| crouched | table | below .88 of a block, reader on the ground, no forced pose | **crawl under**: see below. Always consumes the click | `:52-63` |
| crouched | table | the top (>= .88), or reader in the air | **push** (students' free table only) | `:42, :71` |

Direction (`:75-77`): the dominant axis of (reader - block centre), ties to x. Pull moves the piece into the cell between it and
the reader; push moves it the opposite way; turn keeps the cell. Because the destination must hold no living body (below), a
reader pulling must stand at least one clear cell back, and a reader whose box overlaps the destination cell stops the move.

Crawl under a table (`:52-63`): the clicked face must be horizontal and the reader's block position must be exactly the cell
on that side of the table; nobody alive in the table's cell (`Occupancy.anyone`); a sturdy floor under it; a .6 x .6 x .6 box at
the cell's centre free of collision. Then `p.setPose(Pose.SWIMMING)` and a teleport to the cell centre; the comment says vanilla
keeps the reader low until they crawl clear. The table's legs are thinned for exactly this (`H/HouseholdFurnitureBlock.java:58-59`).
This branch does not check `h.id()` or `joinedExcept`: every home's tables can be crawled under. No state is saved.

The hint (`:64-68`): the first time a reader's hand lands on a movable piece in a home (after the crawl branch, before the
table rule), `chairs_told:<uuid>` is set in the shared `domestic_lives_0128` tag and one gray italic chat line is shown:
`HINT` "It is light enough to drag. A hand on it brings it toward you. Crouched, a low grip pushes it away and a grip on the
back turns it." or, on a table, `HINT_TABLE` "There is room under a table for someone crouched at its edge. The furniture round
it can be dragged." (`:17-18`). A reader whose first touch is the family's joined table is told `HINT_TABLE` and then nothing
happens (`:71` returns false).

### 3.4 Rules: what stops a move

| # | rule | message | code |
|---|---|---|---|
| 1 | Source: nobody seated on it (`TraceRooms.seated`: a `SeatEntity` in the cell), nobody alive in its cell (`Occupancy.anyone`), air above it | "Something's in the way." | `:72-74` |
| 2 | Sturdy floor under the source | "There's no room to move it that way." | `:78` |
| 3 | Destination strictly inside the same home at y 0 | same | `:78` |
| 4 | Destination `clear` (`:113-116`): chunk loaded, **air** in the cell and above it, sturdy floor below | same | `:78` |
| 5 | Nobody seated at, nobody alive in, the destination (the mover counts) | same | `:78-79` |
| 6 | A table may not end beside another table (other than the cell it left) | same | `:79` |
| 7 | `route()` (`:117-140`) | same | `:79` |
| 8 | Either `setBlock` failing: the first is undone | none | `:84-87` |

`route(l,b,h,from,to)` in full:

- refuses the duct mouth `DomesticDuct.mouth(h, to-b)` (the cell inside the home in front of the crawl hatch,
  `L/DomesticDuct.java:24-26`; routes: family (-7,0,-24) EAST, drinker (-4,0,-24) SOUTH, `:17-23`) and
  `DomesticSearch.reserved(h, to-b)` (students only: the bookcase cell, the cell it slides to, the panel behind it and the two
  cells a reader needs to reach it, `L/DomesticSearch.java:20-23`) (`:120`);
- refuses any destination within Manhattan distance 1 of the home's entrance square `b.offset(h.opening())` or of the second
  entrance square next to it (WEST for the grandmother, NORTH for the others) (`:121-122`);
- then a flood fill (`:123-139`): every clear cell beside the destination (other than the cell the piece leaves) must still be
  reachable from the cell the piece leaves, walking only on `clear` cells strictly inside the home, with the destination treated
  as blocked. If the destination has no such neighbour at all the move is refused (`:127`), so a piece cannot be pushed into a
  dead-end pocket whose only open side is where it came from.

Things the rules do **not** look at: other readers' wishes (no ownership), whether an NPC means to sit there later, anything
outside the home box, carpets (a carpet is not air, so a carpeted cell is "not clear" both as a destination and as a walkable
cell in the flood fill).

### 3.5 What a move does

`:82-96`, in order: set the destination state (turned clockwise for a turn), set the source to air (flags
`UPDATE_CLIENTS|UPDATE_KNOWN_SHAPE`), `HouseCarry.scrape(p, to, heavy)` for moves only (heavy = a table or a kind whose name
ends in `ARMCHAIR`), `FurnitureSlidePayload.moved(l, at, to)` (also for turns, with from == to), save the edit, play the sounds.

### 3.6 Persistence and replay

- The world's block states are the first record: the piece simply stands in its new cell.
- The edit record (`:90-94`; comment: "Save only edited cells. A freshly rebuilt hall can replay these without replacing a note
  or appliance."): in `LabyrinthData` state `domestic_lives_0128` (`DomesticLives.STATE`, `L/DomesticLives.java:19`), under
  `key + ":chairs"` where `key = h.id + ":" + base.asLong()` (`DomesticLives.key`, `:57`), a compound mapping
  `Long.toString(rel.asLong())` (home-hall-relative cell) to either `"empty"` (the cell a piece left) or `"KIND/facing"` (the
  cell it now stands in). A turn writes only the second. Entries are never pruned.
- The write is `data.setState(STATE, tag)` on a **copy of the whole tag** (`LabyrinthData.state` returns a copy,
  `L/LabyrinthData.java:555-558`; `setState` `:623`). The same tag holds every home's flags, cursors, the passage flag, every
  reader's drawer takes (`key:drawer:<cell>:<upper>:<uuid>`, `L/DomesticSearch.java:87`) and every reader's `chairs_told:` flag.
- Replay: `DomesticChairs.restored(edits, edit)` (`:101-112`), called only from `DomesticLives.fresh`
  (`L/DomesticLives.java:179-184`), itself called only from `LabyrinthHalls.build` (`L/LabyrinthHalls.java:115`) when the hall is
  built or rebuilt. For each plan cell of the home (not in the still-sealed `join` set): if `y != 0`, or the plan's own state
  there is neither air nor a movable piece, or there are no edits, the plan state is used; `"empty"` gives air; `"KIND/facing"`
  gives that state if it is a movable kind; anything unparsable gives the plan state.
- Not replayed by the two background paths: `DomesticLives.step` (old saves, sliced; writes only cells that are still "fabric"
  and have no block entity, `:222-234`) and `bleed` (opens only the `join` cells, `:213-221`). Both run only when no camera is
  within 16 blocks and nothing living is in the area, so neither meets a reader's moved chair in practice.
- Edge that follows from the code: an edit whose destination cell is, in the plan, something other than air or a movable piece
  is ignored on replay while its `"empty"` half is honoured. That can only arise if the plan's block in that cell had been
  removed before the move (the move itself requires air). Not seen in any test.

### 3.7 Sync to clients

- Ordinary block updates.
- `FurnitureSlidePayload(from, to)` (`N/FurnitureSlidePayload.java`, type `furniture_slide`; doc: "A move of one square, or a
  clockwise turn when the two positions coincide."): `moved(l, from, to)` sends it to every player in that level within 32 blocks
  of `to` (`:17-20`). Registered play-to-client in `N/HouseNetwork.java:230-233`, handled by `HouseDoorSwingClient.slide`
  (`C/HouseDoorSwingClient.java:131-133`) -> `FurnitureSlideClient.begin`.
- `C/FurnitureSlideClient.java` (122 lines; doc: "The world owns the final block throughout. Hide just its baked copy until the
  slide ends."): `begin` (`:45-56`) ignores a move whose cells are not loaded or are more than one apart; `frame` (`:57-113`)
  waits up to 600 ms for the client world to show the result, **requires the destination block to be a
  `HouseholdFurnitureBlock` or an `UncannyFurnitureBlock` BOOKCASE** (`:70-71`), hides the baked block (the section compiler
  asks `HouseDoorSwingClient.hidden`, `:127-129`), and draws the block interpolated from the old cell to the new, or rotating
  a quarter turn. Durations (`:114-121`): turn 240 ms, bookcase 680 ms, cane chair and stool 310 ms, the rest 460 ms; that
  method reads `HouseholdFurnitureBlock.KIND` from every non-Uncanny block. State is cleared on logout
  (`C/HouseDoorSwingClient.java:490-493`). A client that never gets the payload just sees the block change cells.

### 3.8 Sounds

All `playSound(null, ...)`, so everyone near hears them.

| when | sound | volume / pitch | at | code |
|---|---|---|---|---|
| move | `WOOD_STEP` | table 1.0 / .5, else .75 / .6 | the cell it left | `:95` |
| move | `WOOD_PLACE` | .5 / .65 | the new cell | `:96` |
| move | `WOODEN_TRAPDOOR_CLOSE` | heavy .95 / .52, light .48 / .75 | the new cell | `L/HouseCarry.java:31` |
| turn | `WOOD_HIT` | table 1.0 / .5, else .75 / .6 | the cell | `:95` |

### 3.9 Multiplayer

- A home is one shared set of blocks per hall base; every reader sees and can move the same pieces; the edit record is shared.
  Nothing is per reader except the hint flag.
- Two bodies: a move is refused out of or into a cell that any living entity's box touches (`Occupancy.anyone`,
  `L/Occupancy.java:18-22`: alive, not spectator, not an armour stand), and out of or into a cell with a `SeatEntity` in it.
  A seated reader's chair therefore cannot be pulled from under them. `Occupancy` counts **every** living entity on the server
  side, including actors that are shown to one reader only (`LiteraryActor.broadcastToPlayer`, `L/LiteraryActor.java:441-452`).
- No ownership and no lock: two readers can drag the same piece alternately; the last move wins and overwrites the record.
- If a seat block does vanish from under a sitter some other way, `SeatEntity` ejects them and discards itself when its support
  is no longer a seat (`H/SeatEntity.java:239-243`).

### 3.10 Game tests

- `G/DomesticLivesTests.java` (holder `the_oldest_house_interior_review`),
  `nativeUseSelectsIndividualCupsBottlesTonearmAndTunerAndInertSceneryStaysInert` (`:143-194`, batch
  `domestic_lives_handling`), driving real `p.gameMode.useItemOn`: "no pull into the other reader" (`:154`), "pull the original
  one square toward its reader" (`:157`), the hint told to the mover only (`:158-159`), "a crouched hand turns the same chair"
  (`:164`), `f.reload(); DomesticLives.fresh(...)` then "the family room remembers both cells after reload and rebuild"
  (`:165-166`), "a low push puts the turned chair back at the table" (`:170`).
- Related, same file: `fourSelectedFragmentsHaveRealWalkableEmptyHomesAndNativeViews` (`:49`; the bookcase at `:107`),
  `everyHouseholdStateKeepsCollisionInsideItsOwnNativeCell` (`:272`),
  `slicedOldHallAppendWaitsForBodiesAndCamerasAndPreservesFiniteOriginalsEditsAndRemoval` (`:255`),
  `olderHomeRepairClearsTheRealSnippetRouteWithoutReplacingOriginalsOrEdits` (`:304`).
- **Not covered by any test** (greps over `G/` for `HINT_TABLE`, "no room to move", "Something's in the way", `FurnitureSlide`,
  `HouseCarry` return nothing): the crawl under a table, every `route()` refusal, the table rule, the slide payload, and the
  call from a chair move into `HouseCarry.scrape`. `HallWalkers.heard` is tested by calling it directly (section 4).

## 4. The noise a move makes: `HouseCarry.scrape` and `HallWalkers.heard`

`HouseCarry` is package-private in `L/HouseCarry.java` (79 lines); most of it is the "carried sound" system (footsteps heard
through walls and doors, `tick`, `:37-78`). `scrape` (`:22-32`):

```java
static void scrape(ServerPlayer mover,BlockPos pos,boolean heavy){
    var l=mover.serverLevel();
    // Only a hostile already hunting this reader can investigate. Never wake a dormant scene.
    for(var mob:l.getEntitiesOfClass(Mob.class,new AABB(pos).inflate(heavy?10:6),
            m->m instanceof Enemy&&m.getTarget()==mover&&!m.isNoAi()&&!m.hasLineOfSight(mover))){
        if(mob.getNavigation().isDone())mob.getNavigation().moveTo(pos.getX()+.5,pos.getY(),pos.getZ()+.5,.9);
    }
    // 0.4.824: the House's own people in the corridor hear it too, and come to see.
    HallWalkers.heard(l,mover,pos,heavy);
    l.playSound(null,pos,SoundEvents.WOODEN_TRAPDOOR_CLOSE,SoundSource.BLOCKS,heavy?.95F:.48F,heavy?.52F:.75F);
}
```

Three effects: (1) any `Mob` that is an `Enemy`, **already targets this mover**, has its goals running, cannot see the mover, is within 6
blocks (10 if heavy) of the new cell and has no path in progress is sent to that cell at speed .9; (2) the hall walkers are told;
(3) the scrape sound. There is **no place test**: it applies wherever it is called from, to any vanilla-style hostile hunting
the mover.

`HallWalkers.heard` (`L/HallWalkers.java:116-127`; `NOISE_FOR = 200`, `:115`):

```java
public static boolean heard(ServerLevel l,ServerPlayer mover,BlockPos at,boolean heavy){
    boolean any=false;double reach=heavy?24:14;
    for(var w:WALKS.values()){
        if(w.leaving||!(l.getEntity(w.body) instanceof LiteraryActor a)||!a.isAlive()||a.distanceToSqr(Vec3.atBottomCenterOf(at))>reach*reach||a.hasLineOfSight(mover))continue;
        w.noise=Vec3.atBottomCenterOf(at);w.noiseAt=l.getGameTime();any=true;
    }
    return any;
}
```

- It loops over **every** walk in `WALKS` (an `EnumMap<LabyrinthPlace,Walk>`, one walker per place, shared by all readers),
  not only the mover's place. The only filters are: not leaving, the body alive in this level, within 14 blocks (24 if heavy) in
  straight 3D distance, and the walker **cannot** see the mover. A slot is 24 blocks tall (`LabyrinthPlaces.SLOT_HEIGHT`,
  `L/LabyrinthPlaces.java:25`), the same number as the heavy reach.
- `listening(w, now)` (`:129`) forgets the noise 200 ticks after it was made.
- Who acts on it: only two modes. Johnny Truant in `follow` (`:361-375`): if he is not being looked at and has no corner to lurk
  behind, `Truant.walkClear(a, w.noise, WALK*1.1)` and he faces it (`:372`). Holloway in `patrol`
  (`L/HollowayHalls.java:65-71`): he drops the door he was counting, `walkClear(a, w.noise, WALK*1.2)`, faces it, and once per
  walk says `HollowayHallTexts.SCRAPE` = "Furniture. Nobody lives in there to move it." (`L/HollowayHallTexts.java:17`;
  `noiseSaid` is never reset). Johnny's `help`, `opens`, `doorway`, `cover` and `lurk` modes never read `w.noise`.
- `Truant.walkClear` (`L/Truant.java:257-265`) is not pathfinding: it tries the straight step toward the target **including its
  y component**, then the x part alone, then the z part alone, and takes the first that `noCollision` allows. The walkers have
  `setNoGravity(true)` (`L/HallWalkers.java:151`). So he comes "as near the sound as the corridor lets him" (comment,
  `L/HollowayHalls.java:67`) and stops against the first wall or piece of furniture.
- Walkers exist only in `LabyrinthPacing.ordinary(place)` corridors of the interior (`onArrive`, `:134-144`;
  `ordinary`, `L/LabyrinthPacing.java:23-29`: JUNCTION, GRAY_CORRIDOR, the three first halls, ALCOVE/OFFSET hall,
  SERVICE_LANDING, the plain hall variations, the stone halls, the dark halls, DUST_HALL, the themed ordinary halls, and every
  `HallwayVariants` place that is not a hazard).

Test: `G/HallWalkerTests.java` (holder `the_oldest_house_hall_walkers`),
`hollowayLeavesHisDoorsForFurnitureDraggedOutOfSight` (`:128-153`): in plain view `heard` returns false and no noise is set;
with the reader boxed in stone it returns true, and after 30 ticks he is nearer the sound or within 30 degrees of facing it; a
sound 60 blocks off is not heard. It calls `HallWalkers.heard` directly; no test goes through `DomesticChairs` to `scrape`.

## 5. Mechanic B: the loose chair (`TraceRooms.chair`, `TraceBlock`)

The older chair mechanic (0.4.231, sitting added 0.4.239). `TraceBlock` (`L/TraceBlock.java`, 110 lines) is one fitting block
(`trace_fitting`, strength -1, `L/TraceRegistry.java`) with KIND {DUST, CHAIR, TABLE, SHEET, HOOK, CLOSER, GRIT} and STAGE
0..4. For a CHAIR, STAGE is the floor under it (0 bare, 1 dust, 2 grit). Its collision is the seat box only (`:89`).

| aspect | fact |
|---|---|
| Where | Wherever the block is; `chair()` has **no place test**. Built at `DUST_CHAIR` (1,0,-12) in DUST_HALL, `STONE_CHAIR` (1,0,-13) in STONE_DUST, `SPRUNG_CHAIR` (5,0,-4) in SPRUNG_ROOMS (`L/TraceRooms.java:63, 68, 77`), `AIRING_CHAIR` (-4,0,-16) in AIRING_ROOMS (`L/DraftRooms.java:71, 161`), and one chair at the table plus the spare chairs in FAMILIAR_KITCHEN (`L/FamiliarRoom.java:110-111`). All five are GRAY. |
| Dispatch | The block's own `useWithoutItem` (`L/TraceBlock.java:98-104`), reached because `HouseSitting.onRightClick` steps aside for a loose chair (`H/HouseSitting.java:148`). No empty-hand requirement of its own. |
| Input | Standing, hand at or below the seat (`onSeat`, `:106-107`): sit (`TraceRooms.sitOn`, `:240-244`). Standing, hand above the seat: **pull** one cell toward the reader. Crouching, anywhere: **turn** clockwise. There is no push. |
| Rules | Someone seated in it (a `SeatEntity`): "Someone is sitting in it." (`:211`). Destination must be air or dust/grit, with a sturdy floor and air above: else "It won't go that way." (`:219-220`). Any `LivingEntity` in the destination cell (box shrunk by .05): "There is no room to pull it to." (`:221`). **No check for a living body in the source cell, no route check, no door or seat reservation.** |
| What a move does | The cell it leaves becomes DRAGGED dust or grit if it stood on dust or grit, else air; the chair takes the STAGE of the floor it arrives on (`:222-224`). |
| Persistence | The world block. Plus a per-reader note: `traces_0231` -> `<reader uuid>` -> `Chairs` -> `<place id>` = {`At`, optional `Table`, `When`} (`:227-234`), the last cell this reader left a chair in for that place. A turn is not recorded. **Nothing replays it on a rebuild.** |
| Who reads the note | `dependable` / `departed` / `second` (`:343-395`): a reader who keeps leaving the chair in one place may, rarely and unseen, find a second chair set across the table (once per reader per place; `MANY = 6`, `CHANCE = 4`, `:57`). `FamiliarRoom.lay` (`L/FamiliarRoom.java:268-300`) lays the kitchen table for the chair drawn up to it last, reading every reader's note. |
| Sync | Plain block updates. No slide animation (and `FurnitureSlideClient` would refuse a `TraceBlock`, section 3.7). |
| Sounds | Pull: `WOOD_STEP` 1.0/.55 and `WOOD_PLACE` .5/.6 at the new cell, plus `GRAVEL_STEP` .8/.7 off grit (`:225-226`). Turn: `WOOD_HIT` .7/.8 (`:214`). **No `HouseCarry.scrape`**: hostiles and hall walkers do not hear it, though DUST_HALL is an `ordinary` corridor where walkers appear. |
| Multiplayer | Shared block; anyone can pull it. A seated reader protects their chair. An NPC standing in the chair's cell does **not** (source cell not checked): `KitchenVisitors.stepOut`'s doc (`L/KitchenVisitors.java:418-419`) anticipates "A chair gone from where it was", and `sit` returns early if the block is no longer a chair (`:437-443`). The per-reader note makes one reader's habit matter only to that reader's second chair, but the kitchen table is laid from whoever drew a chair up last. |
| Other roles | A loose chair in the cell either side of a spring door holds it open (`chairIn`, `:248`; `held`, `:278-282`), which is how SPRUNG_ROOMS and AIRING_ROOMS are solved (`springs`, `:289-306`). Only a `TraceBlock` chair counts. |

Tests (holder `the_oldest_house_exploration`): `G/TraceRoomTests.java`
`theShutUpRoomsKeepPrintsAndTheChairWhereItWasDragged` (`:48`), `theSprungRoomsNeedBothDoorsHeldTheWedgeAndTheChair` (`:125`),
`theGritGalleryKeepsPrintsBelowTheTurnToStone` (`:191`); `G/DraftRoomTests.java`
`theWedgeAndADraggedChairLetTheAirThroughToThePlaster` (`:108`); `G/FamiliarRoomTests.java`
`theKitchenIsOneRoomForEveryoneAndKeepsWhatIsLeftInIt` (`:34`), `theKitchenIsForUseAndNothingFrightensAnyoneInIt` (`:182`, seat
hand versus back hand, nobody pulls it from under a sitter), `theTableIsLaidForTheChairDrawnUpToIt` (`:250`);
`G/KitchenTests.java` `visitorsComeInSitDownAndAnswerWhatTheyAreGiven` (`:106`),
`johnnyAtHomeWithOneReaderGetsUpFromTheKitchenTableOfAnother` (`:168`). Design note: `docs/AIRING_ROOMS_0_4_245.md:47`.

## 6. Mechanic C: the students' bookcase (`DomesticSearch`)

`L/DomesticSearch.java` (126 lines) is mostly the drawer search; one branch slides one bookcase once.

| aspect | fact |
|---|---|
| Where | The students' home only, the `UncannyFurnitureBlock` BOOKCASE at `CASE` (19,0,-14) relative to BENT_HALL's base (`:17, :69`). The home must be built and not sealed (`:67`). Uses `home.local().isInside(r)` and `r.y == 0` (`:65`). |
| Input | Plain right-click, empty main hand, within 4 blocks, same guards as the chairs (`:57-58`). No crouch variant. |
| Rules (`open`, `:106-125`) | The four panel cells behind it must still be the home's wallpaper with no block entity; the cell it slides to (one north), the cell west of it and one more approach cell must be air with air above and a sturdy floor; air above the bookcase; nobody alive in its cell, the destination or the cell above the destination. Otherwise "The bookcase catches on something." (`:70`). |
| Effect | Bookcase one cell north, the panel cells to air (a passage to the bedroom), `FurnitureSlidePayload.moved`, `HouseCarry.scrape(p, at, true)` (`:71`). |
| Persistence | `key + ":passage"` in `domestic_lives_0128` (`:72`). Replay: `DomesticLives.fresh` applies `DomesticSearch.restored` (`:24-28`) over the plan when the flag is set (`L/DomesticLives.java:180-183`). One way: it never slides back. |
| Sounds | `WOOD_STEP` 1.0/.5 at the old cell (`:123`) plus the heavy scrape. |
| Multiplayer | Shared, once per world. `DomesticChairs.route` keeps chairs off its cells (`reserved`, `:20-23`). |
| Tests | `G/DomesticLivesTests.java` `fourSelectedFragmentsHaveRealWalkableEmptyHomesAndNativeViews` (`:49`, assertion at `:107`). |

## 7. Mechanic D: the folding rooms (`FoldingRooms`)

`L/FoldingRooms.java`, FOLDING_ROOM and FOLDED_ROOMS (GRAY puzzle rooms, `docs/FOLDING_ROOMS_0_4_250.md`).

- **Partitions** (`push`, `:187-201`): a hand on a partition pushes it one row along its track, **away** from the reader; from
  beside the track (a recess, a doorway) it goes the way the reader faces. `blocked` (`:171-182`): end of the track; any
  non-air block in the row ("It runs up against the sideboard and stops.", "It runs up against the table and chairs and stops.",
  otherwise "Something stops it."); anything in the hanger cells above; anyone alive in the row ("Someone is in its way.",
  `occupied`, `:166-169`). Sounds: `PISTON_CONTRACT` .45/.5 and `WOODEN_TRAPDOOR_CLOSE` .6/.6; a refused push `WOOD_HIT` .8/.6.
  A per-reader "Told" line once.
- **The sideboard** (`sideboard`, `:206-221`; doc: "Pulled a block toward the reader like the dust rooms' chair, never onto
  anyone; crouching, turned."): standing, pull one cell toward the reader; crouching, turn clockwise (`WOOD_HIT` .7/.7).
  Destination must be air with air above and a sturdy floor ("It won't go that way."), no living entity in it ("There is no room
  to pull it to."). Sounds `WOOD_STEP` 1.0/.5 and `WOOD_PLACE` .6/.55; a line when it settles back on its worn marks.
- Persistence: world blocks only. Sync: block updates. Multiplayer: shared; bodies block. No noise to walkers.
- The room also holds `HouseholdFurnitureBlock` pieces that nothing moves today: armchairs at (-8,0,-13) and (-8,0,-15), a
  footstool at (-7,0,-14) and a reading desk at (-6,0,-17) (`:128-129`).
- Tests (`G/FoldingRoomTests.java`): `theFoldingRoomsPartitionClearsTheDoorWhenPushedFromThePantrysSide` (`:34`),
  `theFoldedRoomsAreCrossedByStandingOffTheTrackAndLeftLaidForDinner` (`:76`; the sideboard at `:89-91`).

## 8. Mechanic E: the settling floor's cabinet (`SettlingFloor.push`)

`L/SettlingFloor.java:226-240`, SETTLING_FLOOR (GRAY, paced as a puzzle, `docs/SETTLING_FLOOR_0_4_361.md`). Doc: "The cabinet
goes one cell away from whoever leans on it".

- Input: any right-click on the `SettlingBlock` CABINET; it goes one cell **away** from the reader (dominant axis). No pull, no
  turn, no crouch variant.
- Rules: the destination must be inside the gallery (x -3..3, z -25..-2, y 0), on a board or the stone runner, air, and hold
  no living non-spectator entity; else "The cabinet won't go that way."
- Effect: the cabinet takes the STAGE (sunk depth) of the boards it lands on; it weighs as two readers for settling (class
  doc). Sound: the room's own `PuzzleRegistry.SETTLING_SCRAPE` .8, pitch .9 to 1.1. Line: "You lean into the cabinet. It grinds a
  foot along the boards. It is very heavy."
- Persistence: world block. Shared. No noise to walkers.
- Test: `G/SettlingTests.java` `theBoardsSettleUnderWeightUntilTheFarPanelShifts` (`:37`; the push at `:78-82`).

## 9. Mechanic F: the delivery passage's cages (`DeliveryPassage`)

`L/DeliveryPassage.java` (332 lines), DELIVERY_PASSAGE (GRAY, a `HallwayVariants` hall that is not a hazard, so an `ordinary`
corridor; `docs/DELIVERY_PASSAGE_0_4_801.md`). Class doc: "The cages are blocks, so every reader sees the same arrangement and
anyone can move them. They go back where they started when the hall is rebuilt, and once nobody has been in it for a minute."

| aspect | fact |
|---|---|
| Dispatch | `DeliveryCageBlock` use -> `DeliveryPassage.handle` (`L/DeliveryCageBlock.java:62`, `L/DeliveryPassage.java:186-205`). |
| Input | Plain click: **push** one cell away. Crouch: **pull** one cell toward the reader. (The reverse of `DomesticChairs`.) |
| Rules | The cage and its destination must be on the `track` (`:69-73`); destination two cells high must be air and hold no living entity, boat or minecart (`free`, `occupied`, `:208-216`). Refused: "It won't go." or, pulling into oneself, "Step back to pull it."; sound `CHAIN_HIT` .6/.6. |
| Effect | The cage is two blocks high; both halves move. |
| Animation | Server side: the cage is set at the destination with `ROLLING` true (undrawn), and two `BlockDisplay` entities tagged `the_oldest_house.cage_roll` slide from the old cell over `ROLL = 5` ticks, then the block is drawn and the displays removed after `OVERLAP = 4` more ticks (`startRoll`, `roll`, `shown`, `:219-249`). `settle` repairs a cage left undrawn (`:251-256`). |
| Sounds | `CHAIN_PLACE` .8 / .55 to .65, `MINECART_RIDING` .25/1.4, `CHAIN_STEP` while rolling. |
| Persistence | World blocks. `delivery_passage` state entry per base counts empty time; after `AWAY = 1200` ticks with nobody in the hall, if the cages are not where they started and `canReset` allows, `reset` puts them back (`:151-164, :266-281`). `canReset` refuses while any start cell holds a non-cage block or any entity. |
| Multiplayer | Shared. Bodies block. `G/DeliveryPassageTests.java` `everyArrangementTwoReadersCanMakeLeavesAWayOut` (`:206`) searches arrangements for a soft lock. |
| Tests | `everyWayOutCanBeReached` (`:44`), `cagesArePushedAndPulled` (`:59`), `theRoomHasWhatTheBoxesSay` (`:91`), `aCageIsSeenToRollIntoPlace` (`:135`), `anEmptyHallPutsItsCagesBack` (`:161`), `theResetWaitsForWhatIsLeftInTheWay` (`:181`), `everyArrangementTwoReadersCanMakeLeavesAWayOut` (`:206`). |

The sitting room at its end has fixed furniture the reader "goes round" (`FURNITURE`, `:80-91`), including one
`HouseholdFurnitureBlock` FLORAL_ARMCHAIR at cell (-3,-31); `floor(c)` treats those cells as not walkable (`:75-78`).

## 10. Mechanic G: the fire doors' stacking chair (`FireDoors`)

`L/FireDoors.java` (331 lines), FIRE_DOORS (GRAY, a hazard hall; `docs/FIRE_DOORS_0_4_804.md`). The only **carried** furniture in
a GRAY place, and it is an item, not a block.

- Take (`take`, `:214-223`): right-click a bay's `WedgeStoreBlock`; one item marked `FireDoorsHall` (`hallItem`, `:64-66`):
  a wedge, an extinguisher or `OrdinaryHallRegistry.CHAIR`. Line for the chair: "A chair under the bar would hold a door open.
  From the far side, it would hold one shut." Sound `METAL_HIT` (wedge box: `WOOD_HIT`).
- Carry cost (`:231-233`, "FD-04"): while a chair is anywhere in the inventory the reader has `MOVEMENT_SLOWDOWN` amplifier 2.
- Use (`act`, `:143-186`): on a **shut** door from the far side (`p.getZ() < door z + .5`) the chair bars it ("The chair catches
  under the bar.", `METAL_PLACE` .8/.65, `:150-157`); under an **open** door any of the three holds it (`:172-176`), owner
  recorded as `O<i>`; a click on a held door kicks the prop loose as a dropped item and the door shuts when clear
  (`:177-180`); a click on a barred door unbars it (`:146-148`).
- Leaving the hall at either end puts hall-marked items back in the bay (`leaveBehind`, `:68-76`); the hall resets after
  `AWAY` ticks unseen (`reset`, `:94-103`, `:229`).
- State: the hazard's shared room tag `HallwayHazards.STATE` keyed by base (`save`, `:104`). Shared by everyone in the hall;
  "a held door is theirs only while it is held".
- Tests (`G/FireDoorsTests.java`): `wedgesHoldTheDoors` (`:85`, takes the chair and checks the slow carry at `:91-100`),
  `theDoorsCloseAndTheNextOneFollows` (`:48`), `somethingComesFromBehind` (`:122`), `noDoorShutsOnAnyoneInIt` (`:166`),
  `aHeldDoorIsTheirsOnlyWhileItIsHeld` (`:198`). Lines 240-331 of `FireDoors` (the door clock) were not re-read for this map.

## 11. Mechanic H: the submerged doorway's floating furniture (`SubmergedDoorway`)

`L/SubmergedDoorway.java`, SUBMERGED_DOORWAY (GRAY hazard). Class doc (`:46-60`): four pieces of furniture float as block
displays, each right-clicked through an interaction box; at each turn of the current one more free piece lodges in the low
doorway. A piece can be **tied** to a wall ring with rope from the ledge, **pushed** the way the reader faces at a cost in air
(`push`, `:166-173`, sound `PLAYER_SWIM`), or, lodged, **pulled** clear in two pulls (`pull`, `:175-182`, `WOOD_HIT`, "It gives a
little." / "It comes free of the doorway."). State is the hazard's shared room tag. The pieces are not blocks, so none of the
block-moving code applies. It uses `Occupancy` once (lodging round a swimmer). Tests (`G/SubmergedDoorwayTests.java`):
`eachPieceHandlesAsWhatItIs` (`:103`), `tyingPushingAndPulling` (`:133`), `furnitureDoesNotLodgeRoundASwimmer` (`:176`), and
five more (`:53, :79, :160, :196, :221`). Only its header and those two methods were read.

## 12. Mechanic I: "Moving Day" = Vacant Possession (`VacantPossession`, `VacantPiece`)

`git grep -il 'moving day\|MovingDay'` leads to the vignette `LabyrinthPlace.VACANT_POSSESSION` (ONE_SHOT,
`L/LabyrinthPlace.java:425`): `L/VacantPossession.java` (522 lines, read), `L/VacantPiece.java` (142 lines, read). Not read:
`VacantSite`, `VacantBlock`, `VacantRegistry`, `VacantTexts`, `C/VacantPieceRenderer.java`, `docs/VACANT_POSSESSION_0_4_228.md`,
`docs/PLAYTEST_NOTES_0_4_811.md`. `docs/HISTORY.md:79` quotes the owner asking for dragging or carrying with approximate weight.

| aspect | fact |
|---|---|
| Lift | Right-click a piece's block (`click`, `:283-321`; `lift`, `:322-337`): its blocks are removed, `flat.carried.put(kind, uuid)`, a `VacantRegistry.PIECE` item goes into the selected hotbar slot (the previous stack is kept in the reader's own record, `:155-159`), and a `VacantPiece` entity is spawned. Sound `WOOD_HIT` .9/.6. |
| The dragged body | `VacantPiece` (0.4.811): never saved, follows a hold point 1.35 blocks ahead of the carrier (1.9 for the bed and rug) at .42 per tick, moves with `move(MoverType.SELF, ...)` so it **catches on walls and door frames**, step height 1.05, follows a breadcrumb trail of the carrier's last 48 steps when stuck, eases its yaw 12 degrees a tick. |
| Co-op | `help(helper, carrier)` (`:204-223`): right-click the carrier (`interact`, `:244-248`) or the piece (`used`, `:228-238`) with an empty main hand; up to `MAX_HELPERS = 2`, within `HELP_REACH = 4` blocks (released beyond it, `:260-261`); not for LIGHT pieces. With helpers the hold point is the average of carrier and helpers (`L/VacantPiece.java:84-90`). A second click lets go. |
| Weight (0.4.260) | LIGHT (-.1 speed, 0 jump), MEDIUM (-.25, -.2), HEAVY (-.45, -.45) (`:167-171`), shared 1, 1/3, 1/6 by helpers (`:173`), as transient attribute modifiers; a heavy piece carried alone cancels sprint and scrapes (`WOOD_HIT` .5 every 8 ticks, `:270-273`). |
| Set down | Into a free slot in the van with nobody in it ("There's someone in the way.", `WOOD_PLACE` 1.0/.7, `:338-364`), or back where it stood (`:365-375`, `WOOD_PLACE` .9/.8). Elsewhere: "Bring X to the van, or back where it stood." |
| Persistence | Flat state in memory (`FLATS` by base, `:83`), reset after 100 empty ticks; the reader's own record in `LiteraryVignettes.personal`; a dropped piece or one that leaves the flat is put back (`:456-467, :494-495, :504-506`). |
| Multiplayer | Readers who come in together share one flat and empty it together; a lone reader has a private copy (`SceneInstances`). |
| Tests | `G/VacantPossessionTests.java` (holder `the_oldest_house_literary`): `theLastChairCarriedDownLeavesTheFlatDark` (`:89`), `theLastChairPutBackKeepsTheLightOn` (`:106`), `aFinishedFlatComesBackEmptyOrLitAsItWasLeft` (`:129`), `aHeavyPieceIsSharedWithASecondPairOfHands` (`:175`), `aPieceIsDraggedThroughTheFlatAndHelped` (`:217`). |

This is a vignette's own mechanic. Under the owner's rule it may **bleed out** (an earned ability in the House), but the House's
verb must not be what moves these pieces inside the vignette, and today it is not (different blocks, different code).

## 13. Scripted furniture moves inside scenes (not general mechanics)

Found by `git grep` for carry / drag / push / lift / move; each was skimmed at the cited lines only.

| code | place | what happens | reader-driven? |
|---|---|---|---|
| `SpeakUp.moveChair` (`L/SpeakUp.java:267-270`) | SPEAK_UP (**GRAY**) | Dell's `HouseholdFurnitureBlock` chair goes from `DELL_CHAIR` to `DELL_MOVED` when the reader answers "I'd like to leave."; `arrived` puts it back for a newcomer (`:128`) | by a dialogue choice |
| `StaircaseHouseholdChores.moveChair` (`L/StaircaseHouseholdChores.java:541-544`; callers `:493, :565, :574`) | the staircase household (finale) | dining chairs pushed back and drawn up around the reader's seat | scripted |
| `ChildRoom.moveBedAside` (`L/ChildRoom.java:339-...`) | a nursery vignette | both halves of the bed one cell west, once per world ("Something is in the way of the bed."), to uncover a hatch | one click, once |
| `GrowingThings.moveTable` (`L/GrowingThings.java:255-268`) | a vignette | the table lifted by the readers holding its ends ("You lift together and walk it away from the window."), or by John alone | co-op hold, scripted result |
| `HeDidIt.moveThings` (`L/HeDidIt.java:712-...`) | a vignette | the sitter puts things on his chair, lamps out | NPC |
| `FeetUp` helpers (`L/FeetUp.java:360-361, 444-448`) | FEET_UP (vignette) and FEET_UP_LATER (**GRAY** puzzle) | an armchair and a cane chair (`HouseholdFurnitureBlock`) come one cell nearer when unseen, and go back when the house is empty | the house does it |
| `PeopleLightsChair` (`L/PeopleLightsChair.java`) | People Lights (vignette) | a wheelchair entity the reader rides; `push` and `haulBack` at the stair lip | scripted |
| `BorrascaSupper.carrying` (`L/BorrascaSupper.java:129`) | Borrasca (vignette) | folding tables carried as items from a truck to marked spots | item carry |
| `RepairVisit.moveDinner`, `carry`, `slide` (`L/RepairVisit.java:209, 235, 469`) | a vignette | not read | not determined |
| `Storeroom.shove` (`L/Storeroom.java:223-226`) | a vignette | shelves close in; the **reader** is moved | the room does it |
| `LowryCarry`, `LowryScenes` | Until Evening (vignette) | carrying the dead; not furniture | not read |
| `SecondPerson.lift` (`:937`), `HouseReadKitchen.lift` (`:270`), `LastCrossing.lift` (`:531`), `TheListAmber.brace` (`:57`), `PlaceForYouBack.wedge` (`:204`), `FuseRooms.wedgeHand` (`:282`) | various | found by name only | not read |

Not furniture moved by a reader, despite the names: `DraftRooms.pull` (a sheet bellying in the air, `L/DraftRooms.java:237`),
`HallSheetBlock.push` (cloth pushed by a body, `L/HallSheetBlock.java:74`), `StaircaseFire.moveShelf` and
`LabyrinthLighting.moveAidLectern` (one-time relocations of a lectern by the mod, `L/StaircaseFire.java:49`,
`L/LabyrinthLighting.java:81`).

## 14. Sitting, seats and who counts as "seated"

- `HouseSitting.isSeat(state)` (`H/HouseSitting.java:38-56`): any bottom-half stair, any carpet, a `HouseholdFurnitureBlock`
  whose kind has `seat` (cane chair, stool, both armchairs, sofa, footstool; `H/HouseholdFurnitureBlock.java:25-37`), the loose
  chair, and many scenes' own seat blocks.
- `HouseSitting.sit(player, pos)` (`:57-136`): refuses a passenger, a spectator, more than 4 blocks, a chair Harrigan occupies,
  or a cell that already has a `SeatEntity` (`:59-62`). Several scenes' seats also refuse while a `LiteraryActor` stands in the
  cell (roadhouse `:63`, and the Winchester, Pell, Lodging, Longer and coach seats further down). **Household furniture seats
  have no such check**: a reader can sit "in" an NPC on a household chair. Then it spawns a `SeatEntity` (an invisible anchor
  that records its support cell), seats the reader, and turns them to the chair's facing.
- `SeatEntity` ejects its rider and removes itself when its support is no longer a seat (`H/SeatEntity.java:239-243`).
- NPCs do not use `SeatEntity`. An actor is seated because it **stands in a seat block's cell**: `ActorSeat.of(actor)`
  (`L/ActorSeat.java`, 81 lines) reads the block at the actor's block position and returns a seat height and facing: household
  furniture with a seat kind (`:23`), the loose chair (`:39`), and a long list of scene seats, some only for particular actors
  or gestures. The renderer and pose code use that. So moving the block from under an actor leaves it standing in an empty cell,
  and moving a seat block into an actor's cell would seat it.
- Who is protected by what today:

| sitter | `TraceRooms.seated` (SeatEntity in the cell) | `Occupancy.anyone` (living body in the cell) | used by |
|---|---|---|---|
| a seated reader | yes | yes (the reader's box is in the cell) | chairs: both; loose chair: `seated` only |
| an NPC on a chair | no | yes | chairs only; the loose chair's source cell is unprotected |
| an NPC that will sit there later | no | no | nothing |

## 15. Precisely: what ties `DomesticChairs.handle` to the four homes

`L/DomesticChairs.java`, 141 lines. Line numbers are that file's unless another is named.

### 15.1 The eight ties

| # | lines | the code | what it assumes about the place |
|---|---|---|---|
| 1 | `:46-49` | `origin = HouseSavedData...houseOrigin()`; `for (var h : DomesticLives.HOMES)`; `b = LabyrinthPlaces.base(origin, h.hall())`; `if (b == null \|\| !inside(h, at.subtract(b))) continue;` and, after the loop, `return false` (`:99`) | **This loop is the only place test.** A clicked piece that is in none of the four home boxes is not handled at all. `HOMES` (`L/DomesticLives.java:24-28`) is four records: family in STRAIGHT_HALL, students and drinker in BENT_HALL, grandmother in CROSS_HALL. Nothing asks `placeAt`, the place's kind, or whether it is a vignette. |
| 2 | `:25-27`, used at `:49, :78, :125, :134` | `inside(h, r)`: `r.y == 0 && r.x > h.x0 && r.x < h.x1 && r.z > h.z0 && r.z < h.z1` | One floor at the base's own level, one rectangle, walls excluded. Source, destination, the "exits" and every cell of the route search are held to it, so a piece can never leave the home, not even into the hall outside its opening. (`Home.local()`, `L/DomesticLives.java:21`, is a looser box, y -1..4 and walls included; `DomesticChairs` does not use it.) |
| 3 | `:50-51` | `tag = data.state(DomesticLives.STATE)`; `key = DomesticLives.key(b, h)` = `h.id + ":" + base.asLong()` (`L/DomesticLives.java:57`); `if (!tag.getBoolean(key) \|\| tag.contains(key + ":join")) return false;` | The home must have been opened (`key` true) and no longer be sealed behind its fragment (`key:join` absent). Both flags belong to the homes' reveal (`DomesticLives.fresh`, `join`, `bleed`, `step`). |
| 4 | `:64-68` | `if (!tag.getBoolean(TOLD + uuid)) { tag.putBoolean(TOLD + uuid, true); data.setState(DomesticLives.STATE, tag); ...HINT or HINT_TABLE... }` | The per-reader "told once" flag (`chairs_told:<uuid>`, `:16`) lives in the homes' **shared** tag, and one flag covers both hints: whichever piece a reader touches first decides which of the two sentences they ever see. |
| 5 | `:69-71` | comment: "Only the students' table stands alone. The family has a joined table and the grandmother's table must remain under its original recipe on a rebuild."; `if (table && (!h.id().equals("students") \|\| joinedExcept(l, at, at))) return false;` | A home's **id** decides whether a table may be dragged. The second half (`joinedExcept`, `:31-34`: a table with another table cell beside it) is general. Note the crawl under a table (`:52-63`) comes before this line, so it works under a table in any of the four homes. |
| 6 | `:78-81` with `route(l, b, h, at, to)` `:117-140` | (a) `:120` `DomesticDuct.mouth(h, to - b)` and `DomesticSearch.reserved(h, to - b)` refuse the destination; (b) `:121-122` `entrance = b.offset(h.opening())` and its neighbour `entrance.relative(grandmother ? WEST : NORTH)`; a destination within Manhattan distance 1 of either is refused; (c) `:123-127` the "exits" are the clear, inside neighbours of the destination other than the source; none means refuse; (d) `:128-139` a breadth-first walk from the source over clear inside cells, the destination counted as blocked, must reach every exit | Three pieces of home knowledge: the duct mouths of the family's and the drinker's homes (`L/DomesticDuct.java:17-26`), the students' bookcase cells (`L/DomesticSearch.java:20-23`), and the home's two-cell opening (hard-coded direction by home id). The search itself is bounded by `inside(h, ...)`, and "clear" (`:113-116`) means loaded, air, air above and a sturdy floor. |
| 7 | `:90-94` | `edits = tag.getCompound(key + ":chairs")`; `edits.putString(Long.toString(at.subtract(b).asLong()), "empty")` unless turning; `edits.putString(Long.toString(to.subtract(b).asLong()), KIND.name() + "/" + FACING.getName())`; `tag.put(key + ":chairs", edits)`; `data.setState(DomesticLives.STATE, tag)` | The edit record is a compound **inside the homes' tag**, under the home's key, with cells relative to the hall's base. Every move copies and rewrites the whole `domestic_lives_0128` tag (section 3.6). |
| 8 | `:101-112` `restored(edits, edit)`, called only at `L/DomesticLives.java:182` inside `fresh` (`:174-189`) | For one **plan cell** (`DomesticLives.Edit`, `:49`; the plan is `DomesticLives.plan(h)`, `:83-164`): returns the plan state if `y != 0`, or the plan state is neither air nor a movable piece, or there are no edits; else air for `"empty"`, the recorded piece for `"KIND/facing"` | Replay exists only where a per-home plan exists, runs only when `LabyrinthHalls.build` runs (`L/LabyrinthHalls.java:115`), and can only place a piece on a cell the plan lists. It interleaves with the bookcase passage (`DomesticSearch.restored`, `L/DomesticLives.java:180-183`). |

### 15.2 Assumptions that are not ties to the homes, but would not survive a wider use unchanged

| lines | code | note |
|---|---|---|
| `:38` | `l.dimension() != HouseDimensions.INTERIOR` -> not handled | Right for the interior stack and the interior manor. The yard's GRAY places stand in another dimension (sibling map `taxonomy.md` 5.2, not re-read). |
| `:19-24, :38` | `movable(s)`: a `HouseholdFurnitureBlock` whose kind is CANE_CHAIR, KITCHEN_STOOL, GREEN_ARMCHAIR, FLORAL_ARMCHAIR or FORMICA_TABLE | The same block furnishes vignettes, so the block is not a gate. Sofa, footstool, desks, bedside, chest and reading desk are not movable. The manor's chairs are vanilla stairs (sibling map). The loose chair (`TraceBlock`) is not covered. |
| `:38-39` | spectator, passenger, dead, more than 4 blocks (`distanceToSqr > 16`), or a non-empty **main hand** -> not handled | `HouseSitting.onRightClick` already requires an empty stack (`H/HouseSitting.java:137-153`). A reader carrying anything in the hand cannot drag. |
| `:41-45` | the hand-height mapping: push below 7/16, seat at or below 9/16 + .03 (`TraceBlock.onSeat`, `L/TraceBlock.java:106-107`), a stool's top face | Tuned to the five shapes in `H/HouseholdFurnitureBlock.java:42-57`. |
| `:72` | `TraceRooms.seated(l, at) \|\| Occupancy.anyone(l, at) \|\| !l.isEmptyBlock(at.above())` -> "Something's in the way." | General. |
| `:78` | the floor under the **source** must be sturdy | The block under the piece must have a sturdy top face, and so must the block under the destination (`clear`, `:113-116`). A piece with nothing solid under it cannot be moved: FEET_UP_LATER's furniture "hanging over the dark" would be immovable by this rule alone. |
| `:84-87` | set destination, set source to air, roll back if the second set fails; flags `UPDATE_CLIENTS \| UPDATE_KNOWN_SHAPE` | General. No block entity is handled (the five kinds have none). |
| `:88` | `HouseCarry.scrape(p, to, table \|\| armchair)` unless turning | General; no place test anywhere down that call (section 4). |
| `:89` | `FurnitureSlidePayload.moved(l, at, to)` | General on the server; the client accepts only household furniture or the uncanny bookcase at the destination (`C/FurnitureSlideClient.java:70-71`). |
| `:73, :80` | refusals go through `PuzzleRooms.say` (gray italic action bar, `L/PuzzleRooms.java:176`) | General. |

## 16. What a place-agnostic version needs

This is a list of requirements read off the code, not a design. Where I suggest a shape it is marked "suggestion".

### 16.1 A gate that is a place test

1. **Resolve the place of the block, not only of the reader.** `LabyrinthPlaces.placeAt(origin, pos)`
   (`L/LabyrinthPlaces.java:252-263`) answers for a block; it takes no dimension, so it must be paired with a dimension test.
   The box it tests is the whole slot: room, vestibule and padding (`slotBounds`, `:199-211`). The source cell, the
   destination cell and the reader should all resolve to the same allowed place. `LabyrinthDoors.placeOf(player, origin)` is
   the canonical answer for a reader (sibling map `taxonomy.md` 5.1, not re-read).
2. **An allow-list, not a kind test.** The precedent is `Wedges.holdsIn(place)` (`L/Wedges.java:77-79`):
   `!place.isVignette() && !SceneInstances.copyable(place) && (LabyrinthPacing.ordinary(place) || LabyrinthPacing.quiet(place) || PuzzleRooms.is(place) || place == FAMILIAR_KITCHEN)`.
   `isGray()` alone admits rooms that cannot take the verb as it stands: SPEAK_UP (GRAY, `L/LabyrinthPlace.java:594`, a scripted supper
   with a reader-private cast), FEET_UP_LATER (GRAY puzzle, `:642`, whose furniture is the route), NIGHT_OPERATOR (the
   operator's stool), and the story annexes the sibling map lists in its section 9. A scripted check of the 47 places in
   `SceneInstances.COPYABLE` (`L/SceneInstances.java:50-54`) found only vignette kinds (31 ONE_SHOT, 12 MULTI_VISIT,
   4 RECURRING), so no GRAY place is ever a private copy; the copies need no furniture replay.
3. **Never the vestibule.** Cells with relative z >= 1 (`localVestibule`, `L/LabyrinthPlaces.java:177-179`) are rewritten on
   every arrival by `copyVestibule` (`L/LabyrinthDoors.java:1036-1077`, called at `:451-452`). A piece moved there is erased,
   and the pieces standing there are copies of another place's furniture (section 17, item 5).
4. **Never the two looping hallways** (LONG_HALLWAY and HOTEL_HALLWAY, both kind GRAY, `L/LabyrinthPlace.java:53, :63`):
   `LabyrinthLoops.restore` (`L/LabyrinthLoops.java:221-237`) rewrites every open cell. (`LabyrinthLoops.is`, `:120`, also names
   SPIRAL_STAIR; whether anything rewrites that one was not checked.)
5. **The manor is a separate case.** `placeAt` is null there. The test is the block's position in the domestic volume in the
   INTERIOR dimension (`HouseDays.isInManor`, `H/HouseDays.java:34-45`, does it for a player). A null place in INTERIOR is
   **not** the manor: the Read rooms are also null (sibling map 5.2). The manor needs its own key (no place id), its floor is
   at y = 1 over the origin (`HouseFurnishings.decorateManor`, `H/HouseFurnishings.java:121-133`), and only seven of its
   pieces are movable kinds today (two green armchairs, a floral armchair, two cane chairs, two stools; the sofa is not);
   its other chairs are vanilla stairs. The mirror: a click a verb takes is cancelled by `HouseSitting.onRightClick`, and
   `HouseMirrorSyncEvents.onRightClick` (`H/HouseMirrorSyncEvents.java:179-198`) is a plain listener registered after it at
   the same priority (`TheOldestHouse.java:156, :312`), so it never sees the click and never queues the two cells. The
   move still reaches the Overworld shell through the periodic interior-to-Overworld reconcile
   (`H/HouseMirrorSyncEvents.java:250`; sibling map section 6, body not re-read). The verb should therefore stay
   INTERIOR-only, as `:38` already makes it, or queue the cells itself.
6. **Stopping at a vignette's door falls out of item 1**: a reader who has stepped through into a vignette's vestibule is
   inside the vignette's slot box, so both the reader and the copied chairs round them resolve to the vignette and the verb
   refuses. Gating on the reader alone, or on the block type alone, would not give this.

### 16.2 A per-place edit store keyed by place and base

| need | today | what the code offers |
|---|---|---|
| its own state name | edits sit in `domestic_lives_0128` under `<homeId>:<base>:chairs` | any new `LabyrinthData` state name |
| one entry per place and base, read and written alone | `data.state(STATE)` copies the whole tag and `setState` writes it back on every move (`L/LabyrinthData.java:555-558, :623`) | `stateEntry(name, key)` / `setStateEntry(name, key, tag)` (`:561, :587`), as `DeliveryPassage.idle` does with `Long.toString(b.asLong())` (`L/DeliveryPassage.java:276-280`) |
| key | `h.id + ":" + base.asLong()` | suggestion: `place.id() + ":" + base.asLong()`; `"manor:" + origin.asLong()` for the manor. The base in the key keeps edits from being replayed into a different slot after an origin change. |
| cell | `Long.toString(rel.asLong())`, rel to the hall's base, y always 0 | the same encoding carries any y; rooms with furniture off the base level exist (WINDOW_CLEANER's table and stool at y = 8, `L/WindowCleaner.java:118`; the manor at y = 1) |
| value | `"empty"` or `"KIND/facing"` | to replay without a plan the entry must also say **what was expected** in the cell before the edit (section 16.3), and must name the block if more than `HouseholdFurnitureBlock` is moved |
| pruning | never; moving a piece away and back leaves two entries that equal the plan | prune when a cell returns to its expected state |
| per-reader data | the hint flag `chairs_told:<uuid>` in the shared tag | a per-reader entry elsewhere (`TraceRooms` keeps per-reader data under `traces_0231` -> uuid, `L/TraceRooms.java:227-234`) |
| the four homes' existing records | `domestic_lives_0128` `:chairs` | must still be read, or a rebuild of an old world's home forgets its moves (the standing blocks are unaffected) |

Furniture is world blocks, so the arrangement is shared by everyone in a shared place by nature; that part needs no
per-reader state. The only personal data are the hint and, for the loose chair, the "where I leave it" note.

### 16.3 A replay step for each kind of builder and rebuild

`restored()` works from a plan cell. Outside the homes there is no plan; the builder simply writes the room. A general replay
therefore has to run **after** the builder, over the stored edits, and check the world before each change: clear a source
cell only if it holds exactly the piece the entry expected, place at a destination only if it is air. Every existing pass
that touches fixed furniture already compares against the exact expected state first (`HouseFurnishings.replace`,
`H/HouseFurnishings.java:19-25`; `DomesticDisturbances.select`, `L/DomesticDisturbances.java:56-75`).

| # | builder or rebuild path | where | what it does to a moved piece today | hook |
|---|---|---|---|---|
| 1 | `LabyrinthBuilder.buildScene`, main branch | `L/LabyrinthBuilder.java:548-680`: `fillSolid` (`:684-700`), the place's builder, `registerDoors` `:675`, `HouseFurnishings.decorate` `:676`, `VignetteArchitecture` `:677-678`, maze `restoreMigration` `:679` | wipes the slot and rebuilds it as authored | after `:676`: the hall fragments' table, cane chair and stool exist only once `decorate` has swapped them in (`dressFragment`, `H/HouseFurnishings.java:105-120`) |
| 2 | `buildScene`, the early-return branches | same method: hallway variants, yards, literary, novel, lake, `HazardVariety.added`, `OrdinaryHalls.is` return before `:676` | the same wipe; `HouseFurnishings.decorate` is never called for them (its only callers are `:676`, four vignettes in `L/SceneInstances.java:547-550` and the manor, `H/HouseInteriors.java:99`) | one call per branch, or one shared tail |
| 3 | paced builders finishing in `LabyrinthBuilder.tick` | `:281-373`; completion `:307-320` (`ScenePolish.polishOnce`, `SceneHuntReview.prepareFresh`, `OnwardDoors.install`, `registerDoors`, `recordBuilt`) | the same wipe, spread over ticks | at completion, before the place is recorded built |
| 4 | the homes | `DomesticLives.fresh` (`L/DomesticLives.java:174-189`) from `LabyrinthHalls.build` (`L/LabyrinthHalls.java:115`), followed by `DomesticContinuity.freshSmall`, `DomesticDisturbances.apply`, `HallFinish.first` | replays `:chairs` and the bookcase passage | exists; with a general hook at path 1 the homes would be replayed twice unless one of the two steps aside |

Who triggers a rebuild: a first build, and the operator commands `rebuild` and `buildOne`
(`src/main/java/io/github/knaitoe/theoldesthouse/command/LabyrinthCommands.java:80, :94`). A layout bump does not
(`L/LabyrinthBuilder.java:231-232`: "they stand, with their contents and player edits, and are not carved again").

Not builders, but controllers that put their own room back; each must be excluded by the gate or taught about edits:

| controller | where | effect on dragged furniture |
|---|---|---|
| `copyVestibule` | `L/LabyrinthDoors.java:1036-1077` | every arrival overwrites the destination's vestibule and copies the source hall's furniture into it |
| `SpeakUp.arrived` | `L/SpeakUp.java:121-130` | sets `DELL_MOVED` to air and `DELL_CHAIR` to a chair for a newcomer when nobody else is at the table (`:128`) |
| `DeliveryPassage.reset`, `canReset` | `L/DeliveryPassage.java:151-164` | removes only cage blocks; any block on a cage's start cell stops the reset for good |
| `FeetUp.reset` and helpers | `L/FeetUp.java:360-361, :444-452` | puts helper chairs back by exact state; skips a cell that no longer matches |
| `FireDoors.reset`, other hazard resets | `L/FireDoors.java:94-103`; the rest per sibling map 4.4, not re-read | hazard-owned cells are rewritten |
| `LabyrinthLoops.restore` | `L/LabyrinthLoops.java:221-237` | everything in the loop's open cells is gone |
| `DomesticLives.step`, `bleed` | `L/DomesticLives.java:213-234` | write only unseen "fabric" or still-sealed cells; do not meet a moved piece in practice |

### 16.4 Protection of scripted seats

| what | how it is recognised today | gap |
|---|---|---|
| a reader sitting | `TraceRooms.seated(l, at)`: a `SeatEntity` in the cell (`L/TraceRooms.java:238`); also `Occupancy.anyone` | none; the seat also ejects its rider if its block stops being a seat (`H/SeatEntity.java:239-243`) |
| an NPC sitting now | `Occupancy.anyone(l, at)` (`L/Occupancy.java:18-22`): any living, non-spectator entity but an armour stand. An NPC "sits" by standing in the seat's cell (`ActorSeat.of`, `L/ActorSeat.java:23, :39`) | the loose chair does not test its source cell at all (section 5). A reader-private actor (`LiteraryActor.bind(place, owner)`, hidden from others by `broadcastToPlayer`, `L/LiteraryActor.java:139, :441-452`) blocks a move for a reader who cannot see it, with the line "Something's in the way." |
| a seat an NPC will take later | nothing | no registry of scripted seats exists. Cells found: NIGHT_OPERATOR `STOOL` (-4,0,-2), where the operator is spawned standing (`L/NightOperator.java:98, :160-165`); SPEAK_UP's six chair cells (`L/SpeakUp.java:53-55`); the stools in Johnny Truant's places (`L/TruantPlaces.java:105`, `L/TruantSentence.java:143`; who sits there was not re-read); FAMILIAR_KITCHEN's chairs, which visitors pick dynamically and tolerate missing (`L/KitchenVisitors.java:407-427, :437-443`) |
| seats an ambient pass expects | exact-state compares | `HallAtmosphere.turnQuietChair` (`L/HallAtmosphere.java:99-117`), `DomesticDisturbances`, the `FeetUp` helpers: each silently stops acting once its piece has moved or turned |
| `HouseSitting` seats | `isSeat(state)` anywhere (`H/HouseSitting.java:38-56`) | a moved chair stays a seat wherever it stands; household seats have no "an actor is in it" refusal in `sit` (`:57-136`) |

Suggestion: a per-place `reserved(place, rel)` in the manner of `DomesticSearch.reserved` and `DomesticDuct.mouth`, fed by
each scripted room, plus leaving scripted rooms off the allow-list until they have one.

### 16.5 Protection of door squares

For every door of the place (`place.doors()`, `L/LabyrinthPlace.java:949`; saved as `LabyrinthData.Door` with `lower` and
`facing`, `L/LabyrinthData.java:62, :172, :178`) these cells are used by other code and are unprotected outside the homes:

| cell | used by |
|---|---|
| `door.lower.relative(door.facing)` (the corridor side) and the opposite side | `HallWalkers.front` (`L/HallWalkers.java:188-191`), `atDoor` (`:309-314`), Johnny's `doorway` (`:316-323`), `blocks` (`:332-345`); the return landing fallback `LabyrinthDoors.safeLanding` (`L/LabyrinthDoors.java:753-774`, caller `:735`) |
| the two cells beside that front cell | `HallWalkers.beside` (`:192-196`), `standAside` (`:324-327`) |
| the entry door's axis, 2 and 3 cells into the room (relative (0,0,-1) and (0,0,-2)) | fixed landing spots used without a collision test: arriving from a Read room (`L/LabyrinthDoors.java:453`), and a last-resort recovery (`:700-702`) |
| relative (0,0,0), the one cell inside the entry door | the only way into the room from a one-wide door |
| doorway cells of interior openings | air, so `clear` allows them; the homes forbid theirs through `route()` (`:121-122`) |
| the 16 blocks in front of every door, 7 to each side | copied into the next place's vestibule (`copyVestibule`) |

The homes' rule (Manhattan distance 1 round the two opening cells) is the model; a general rule needs the place's door list.

### 16.6 Protection of walk routes

- `route()` generalises if `inside(h, ...)` becomes "inside the place's room box, at this floor level" and the home-specific
  refusals move to the `reserved` hook. Its guarantee is local: every free neighbour of the destination stays reachable from
  the source cell. It does not prove that every door of the room still reaches every other; with whole rooms open to
  rearrangement by several readers that stronger check (door fronts mutually reachable) is the one that prevents a lock-in.
  `G/DeliveryPassageTests.java` `everyArrangementTwoReadersCanMakeLeavesAWayOut` (`:206`) is the existing model for testing it.
- `clear()` (`:113-116`) calls a cell walkable only if it is **air** with air above. Rooms outside the homes have dust and
  grit (`TraceBlock`), carpets, cloth, plates and open doors in walkable cells; "is air" would refuse most moves there, and
  would wrongly treat such cells as walls in the search. `HallWalkers.clear` (`L/HallWalkers.java:197-201`) and
  `KitchenVisitors.nearestFree` (`L/KitchenVisitors.java:412`) test the collision shape instead. The loose chair accepts air or
  dust/grit explicitly (`L/TraceRooms.java:219-220`).
- A route check for readers does not protect walkers: hall walkers do not path-find (section 4; `Truant.walkClear`,
  `L/Truant.java:257-265`), and kitchen visitors walk a fixed list of points with `moveTo` and no collision test
  (`L/KitchenVisitors.java:428-435`).

### 16.7 The rest

- **Client animation.** `FurnitureSlideClient` accepts a destination that is household furniture or the uncanny bookcase
  (`C/FurnitureSlideClient.java:70-71`) and takes its duration from `HouseholdFurnitureBlock.KIND` (`:114-121`). Any other
  block the verb moves (the loose chair, a manor stair) needs that widened. The payload goes to everyone within 32 blocks in
  the level (`N/FurnitureSlidePayload.java:17-20`); nothing in it is personal.
- **Noise.** `HouseCarry.scrape` and `HallWalkers.heard` take no place (section 4). A wider verb makes them fire in every
  corridor; `heard` should then know the mover's place and floor.
- **The click.** `HouseSitting.onRightClick` runs before the clicked block's own `useWithoutItem` and cancels the event when a
  verb takes it (sibling map 5.4). It steps aside for the loose chair (`H/HouseSitting.java:148`); a widened verb must keep
  stepping aside for every block that answers for itself (cages, partitions, the sideboard, the cabinet).
- **Which blocks.** Deciding whether the loose chair joins the general verb is a design choice with a cost: it would gain a
  push, which the spring-door rooms were not built for (section 17, item 34).
- **Multiplayer.** Moves are serial on the server thread, each reads the store fresh, and a move is refused into any body, so
  two readers cannot corrupt the record or put a chair in each other. What is new with whole places open is one reader
  rearranging a hall while another is beyond one of its doors (section 17, items 1 and 5).

### 16.8 The gate that was committed while this map was being written: `HouseGround`

Commit `a73fdf0c9` ("The House's own ground: one line between the House and every story") added `L/HouseGround.java`
(84 lines) and `G/HouseGroundTests.java`; commit `e56393ec2` added `L/HouseAbilities.java`. Neither touches a file cited
elsewhere in this map. What `HouseGround` gives, set against the items of 16.1:

| 16.1 item | `HouseGround` | still open for furniture |
|---|---|---|
| 1, the place of the block, with its dimension | `at(level, pos)` (`:43-50`): a House dimension, `placeAt`, `own(place)`, and `dimension.equals(NovelRooms.dimension(place))`; `hall(p)` (`:71-73`) for a reader | the verb has to ask it for the source cell, the destination cell and the reader. Nothing calls it yet but `HouseAbilities` (`L/HouseAbilities.java:129, :137`) and tests; `DomesticChairs` is unchanged |
| 2, not a kind test | `own(place)` (`:37-40`): kind GRAY, not in `ANNEXES` (`:33-34`: HOTEL_GROUNDS, HOTEL_HALLWAY, FEET_UP_LATER, SPEAK_UP), not copyable, has a slot and a room | it is GRAY less a deny-list of four, so every hazard hall, puzzle room, maze, yard, Johnny's places, NIGHT_OPERATOR, LONG_HALLWAY and SPIRAL_STAIR are the House's own. Items B to G of section 17 all happen on "own" ground: furniture needs reserved cells or a narrower list on top of this |
| 3, never the vestibule | `vestibule(level, place, pos)` (`:57-61`); its doc: "nothing a reader does there is kept, and furniture near the door they left stands in it a second time" | `at` still returns the place for a vestibule cell (asserted at `G/HouseGroundTests.java:63`), so each verb must ask `vestibule` as well |
| 4, the loops | HOTEL_HALLWAY is an annex | LONG_HALLWAY is own ground and `LabyrinthLoops.restore` rewrites it |
| 5, the manor | `manor(level, pos)` (`:64-68`), INTERIOR only | the key, the floor level, stairs as chairs and the mirror (16.1, item 5) |
| 6, stopping at a vignette's door | `at` is null inside a story and in the strip on a story's side of its door (asserted at `G/HouseGroundTests.java:60-61`) | none |
| not in 16.1 | `stands(p)` (`:79-83`) also refuses a reader taken by the finale (`FinaleProgress.committed`) | none |

Tests: `G/HouseGroundTests.java` `noStoryIsTheHousesOwnGroundPlaceByPlace` (`:27`) and
`aPositionIsTheHousesOnlyInsideOneOfItsOwnPlaces` (`:54`).

`HouseAbilities` (the bleed-out half of the work) so far defines HELD_DOOR (Goatman) and HID_UNDER (the elk carcasses; its
doc: "One table in the House's halls hides them as the hides did", `L/HouseAbilities.java:47-53`). `spend` (`:132-146`) is not
yet called by any mechanic, so the table crawl of section 3.3 is not yet tied to it. A table that a reader may drag is also a
table a reader may hide under; the two verbs meet on the same block. Both classes' docs point to
`docs/HOUSE_HANDS_0_4_824.md`, which was not in `docs/` when checked.

## 17. Every way a moved chair or table could break a GRAY place

Each item follows from code that was read; none was reproduced in a running game. "Chair" means any piece with a collision
box. Two facts sit under most of them: a chair's seat is 9/16 high with back posts to the full block
(`H/HouseholdFurnitureBlock.java:42-57`), so a chair standing in a two-high opening leaves less than a player's height above
it and closes the opening to walking; and a table's top is a full-height surface.

### A. Doors and their approach

1. **The cell in front of a door.** Going back through an entry door, the reader is put at the spot in the old hall that
   matches where they stand (`shifted(...)`, `L/LabyrinthDoors.java:715`); if that spot collides, `safeLanding`
   (`:753-774`) returns the centre of `door.relative(facing)` **with no collision test** and logs "Returning ... in front of
   ... instead of the blocked matched spot". The vestibule a reader walks back through is a copy taken when they left, so the
   matched spot is blocked only by a piece put there **after** they went through: by another reader, or by the reader's
   own hand if they drew a chair up behind them from the doorway. A chair in the front cell then receives the reader inside
   its box. Where exactly the crossing is triggered was not re-read, and what the game does with a player placed inside a
   chair's collision was not tested.
2. **The cell inside an entry door**, relative (0,0,0), and a chair behind it: the arriving reader stands in the door cell
   with the way in closed. One chair can be pushed on (crouch, low grip) if the cell beyond is clear; a pull is refused because
   the destination would be the reader's own cell (`Occupancy.anyone(l, to)` counts the mover, `L/DomesticChairs.java:78-79`).
   Two chairs in a row, or a reader who has not learned the push, is a lock-in.
3. **Fixed landing cells.** Arriving from a Read room puts the reader three cells inside on the door's axis
   (`L/LabyrinthDoors.java:453`), and the last-resort recovery two cells inside (`:700-702`); neither tests for collision.
4. **Interior openings.** Doorway cells of doorless openings are air, so nothing but the homes' own rule keeps a chair out of
   them. One chair closes a one-wide opening.
5. **`copyVestibule` (`L/LabyrinthDoors.java:1036-1077`).** On every arrival the 15-wide, 17-deep, 9-high block of the
   source hall in front of the source door is copied, rotated, into the destination's vestibule. So (a) a chair dragged to
   within 16 blocks of a door, 7 to either side, appears again in the next place's vestibule: **in a vignette's too**, which
   puts a House object, in a state the reader made, inside a vignette's box; (b) in a GRAY destination that copy is a real
   block in an allowed place, so a verb that accepts vestibule cells lets a reader drag the copy into the room and keep it:
   furniture multiplies; (c) anything moved inside a vestibule is erased by the next arrival. Whether a home's pieces
   already fall inside some door's copy box today was not checked.
6. **Doors that test their own cells.** Door cells hold door blocks, so a chair cannot be moved into one. `LabyrinthDoors.use`
   (`:122` on) asks `HallWalkers.blocks`, `HazardVariety.blocksDoor` and `PuzzleRooms.holds`; none looks at furniture.

### B. Hall walkers (`L/HallWalkers.java`, `L/HollowayHalls.java`)

Walkers appear only in `LabyrinthPacing.ordinary` places (`onArrive`, `L/HallWalkers.java:134-144`), which is also where a
widened verb would be busiest.

7. **Stand spots.** `front(door)` (`:188-191`) wants the corridor-side cell, then the far side; `clear` (`:197-201`) fails on
   any collision shape. A chair on the corridor side sends the walker to the far side of the door, or leaves him no spot:
   Holloway's `patrol` skips a door whose `front` is null and gives up on one he cannot reach after 400 ticks
   (`L/HollowayHalls.java:65-79`); Johnny's `help` holds "from where he is" after 600 ticks (`L/HallWalkers.java:275-286`).
8. **Johnny in the doorway.** `doorway` (`:316-323`) walks until within .2 of his stand and has no timeout; `blocks(p, door)`
   (`:332-345`) is true only while he is within .5 of it. A chair on his line means he never arrives, never says his line and
   never bars the door: the beat for a reader past depth twenty fails silently (test for the working case:
   `G/HallWalkerTests.java` `johnnyStandsInTheDoorwayForAReaderPastTwenty`, `:109`).
9. **Walking.** `Truant.walkClear` (`L/Truant.java:257-265`) tries the straight step, then x alone, then z alone, each only if
   the box is free. There is no path-finding, so a chair or table on the line stalls him, and a reader can pen a walker in a
   corner with two pieces.
10. **Standing aside.** `standAside` (`:324-327`) moves him to `beside(door)`, which falls back to the front cell itself when
    both side cells are blocked (`:192-196`), so he then stands where the reader must pass.
11. **The noise.** Every move calls `HouseCarry.scrape` (`L/HouseCarry.java:22-32`), which calls
    `HallWalkers.heard(mover, at, heavy)` (`L/HallWalkers.java:120-127`): every walk on the server is considered, reach 24
    for a heavy piece and 14 for a light one, unheard if the walker has a line of sight to the mover. There is **no place
    test**, 24 is exactly `SLOT_HEIGHT` (`L/LabyrinthPlaces.java:25`), walkers have no gravity (`:151`) and `walkClear`'s first
    try includes the vertical part of the step, so a noise on another level can draw a walker off his floor until something
    solid stops him. Holloway then leaves his doors for 200 ticks (`NOISE_FOR`, `:115`) and says the furniture line once per
    walk (`noiseSaid` is set at `L/HollowayHalls.java:69` and never cleared). With the verb everywhere, a reader can call him
    off any door at will, and "Furniture. Nobody lives in there to move it." (`L/HollowayHallTexts.java:17`) is spoken in
    halls where the furniture is the reader's own business. The same `scrape` also sends any hostile mob that already hunts
    the mover, cannot see them and is within 6 blocks (10 for a heavy piece) to the cell the piece arrived in.

### C. Hazards

12. **Cells a hazard owns.** Controllers that rewrite cells on a clock or a reset (the fire doors, `L/FireDoors.java:94-103`;
    the others per sibling map `taxonomy.md` 4.4, not re-read) will overwrite a parked piece or be stopped by it. Read for
    this map: a cage cannot roll into any non-air cell ("It won't go.", `L/DeliveryPassage.java:208-212`), and a block on a
    cage's start cell makes `canReset` false for good (`:151-157`), so the passage never puts itself back.
13. **Escape routes and pursuers.** A chair is a barricade. Anything that chases with collision-tested steps stops at it, and
    a timed run is lost or won by one piece in the corridor. No hazard was verified one by one.
14. **Height.** A chair (9/16) is a step and a table (16/16) a platform: stool, then table, then a jump clears a barrier a
    reader was meant to go round. Relevant wherever a hazard or trial room relies on a low wall or a pit.

### D. Rebuilds and resets overwriting it

15. **Operator rebuild** (`rebuild`, `buildOne`): `fillSolid` and the builder restore the room as authored. Outside the four
    homes nothing is replayed (section 16.3).
16. **`SpeakUp.arrived`** (`L/SpeakUp.java:121-130`; moot if the verb asks `HouseGround.at`, since SPEAK_UP is an annex,
    section 16.8): for a reader who has not yet spoken, and with nobody else in the
    room, it deletes whatever stands in `DELL_MOVED` (0,0,-9) and sets a fresh cane chair at `DELL_CHAIR` (1,0,-9) (`:128`), which
    duplicates the chair if the original was dragged elsewhere.
17. **`DeliveryPassage`**: item 12.
18. **`FeetUp.reset`** (`L/FeetUp.java:444-452`; FEET_UP_LATER is also an annex in `HouseGround`): helper chairs are put back only where the exact expected state stands, so a
    moved helper is left where the reader put it and the house's own nudge (`:360-361`) stops. In FEET_UP_LATER the furniture
    is the way across; today's rule that the source and the destination need a sturdy floor (`L/DomesticChairs.java:78, :113-116`)
    would keep pieces over the dark immovable, but pieces on the room's solid parts would move.
19. **`LabyrinthLoops.restore`** and **`copyVestibule`**: sections 16.1 and item 5.
20. **Additive migrations.** `HouseFurnishings.add` places a piece only into air (`H/HouseFurnishings.java:48-51`); a chair
    parked on that cell makes a later addition silently not happen. `replace` (`:19-25`) and the playtest scenery pass
    (sibling map) skip a cell that no longer matches.

### E. `DomesticDisturbances` and the ambient passes

21. **Tipping.** `select` (`L/DomesticDisturbances.java:56-75`) tips a candidate only if its cell holds exactly the authored
    state, so a piece that was moved **or merely turned** is never tipped again, and its empty original cell stays on the
    candidate list to be skipped. In rooms readers have rearranged, the rare overturned-furniture beat goes quiet.
22. **A tipped piece is a different block** (`DomesticFittingBlock` TOPPLED_CHAIR / TOPPLED_TABLE), not `movable`: a reader
    cannot right it or drag it, and `select` puts it back upright only while the tipped block still stands. A rebuild of a
    home ignores the disturbance record (`fresh` writes the plan or the edits).
23. **The quiet room's chair.** `HallAtmosphere.turnQuietChair` (`L/HallAtmosphere.java:99-117`) acts only on the green
    armchair facing east at (-4,0,-8); moved or turned, it never happens ("honor player edits", `:113`).
24. **Sitting.** A moved chair is a seat wherever it stands (`H/HouseSitting.java:38-56`), including directly in front of a
    door or under a hazard.

### F. An NPC's seat

25. **NIGHT_OPERATOR.** The operator is spawned standing in `STOOL` (-4,0,-2) (`L/NightOperator.java:160-165`) and is seated
    because a stool is in his cell (`L/ActorSeat.java:23`). While he is there the stool cannot be moved (`Occupancy`). If it
    was moved before he came, he stands in an empty cell; if another seat was parked there, he sits on that.
26. **SPEAK_UP** (an annex in `HouseGround`, so only reachable by a verb that does not ask it). The four diners are bound to one reader and unseen by others (`L/SpeakUp.java:161`). For another reader
    their chairs refuse with "Something's in the way." and nothing visible in the way. Once the cast is gone the chairs are
    free; the next cast is placed on fixed cells whatever stands there. The table is six joined cells, which `joinedExcept`
    would keep in place.
27. **Johnny's rooms.** Stools at `L/TruantPlaces.java:105` and `L/TruantSentence.java:143`; whether he sits on them was not
    re-read.
28. **The kitchen's visitors** pick the nearest free loose chair and cope with one that has gone
    (`L/KitchenVisitors.java:407-427, :437-443`); a household chair would not count as a seat for them.
29. **Seats nobody is in.** There is no record of which seats a script will use, so every scripted room is exposed in the
    gap between a script's beats.

### G. A puzzle (`L/PuzzleRooms.java`)

30. **The spring doors** (CLOAK_DOOR, SPRUNG_ROOMS, AIRING_ROOMS): a door is held only by a wedge, a **loose** chair in the
    cell either side, or a reader in the doorway (`L/TraceRooms.java:248, :278-282`). A household chair beside the door holds
    nothing. Two chairs that look alike would then behave differently, and the rooms teach the wrong thing.
31. **If the loose chair joined the general verb** it would gain a push. Those rooms were built round a chair that only comes
    toward the reader (`L/TraceRooms.java:209-236`); with a push it can be sent through a doorway ahead of the reader. The
    effect on each room's solution was not worked out.
32. **The folding rooms.** A partition stops at any non-air block in its row ("Something stops it.",
    `L/FoldingRooms.java:171-181`). The room has two armchairs, a footstool and a reading desk (`:128-129`); an armchair left
    on a track row stops a partition there, and with it whatever that partition was meant to open.
33. **The settling floor.** A chair has no weight in the room's count; it only takes up a cell, which the cabinet then
    cannot enter ("The cabinet won't go that way.", `L/SettlingFloor.java:226-240`).
34. **Rooms not checked one by one**: the light, lift, tank, fuse, tension, clockwork, pipe, pantry and yard puzzles and the
    Sphinx's crossings (section 20). `PuzzleRooms.holds` (`:155-158`) itself does not look at furniture.

### H. Sharing the click, and the data

35. **The click.** A verb widened inside `HouseSitting.onRightClick` runs before the clicked block's own handler and cancels
    it (sibling map 5.4). The loose chairs are stepped round today (`H/HouseSitting.java:148`); the cages, partitions,
    sideboard and cabinet are other blocks, safe only as long as `movable` stays narrow.
36. **The store.** Each move copies and rewrites the whole `domestic_lives_0128` tag, which also carries every reader's
    drawer takes and hint flags (section 3.6). Spread over many places that tag only grows; entries are never pruned.
37. **The hint.** One flag for two sentences, kept in the homes' tag (section 15.1, tie 4).

### I. The owner's rule

38. Household furniture stands in vignettes too; only the home boxes keep today's verb out of them. Any widening without the
    gate of section 16.1 lets a House verb work inside a vignette.
39. The vestibule copies (item 5) carry the House's furniture, as the reader left it, into a vignette's box. They are scenery
    there today. They should stay scenery: the verb must refuse them.

## 18. Input mappings side by side

| mechanic | plain right-click | crouch + right-click | what part of the piece matters | hand |
|---|---|---|---|---|
| A `DomesticChairs` chair | on the seat: sit; anywhere else: **pull** one cell toward the reader | grip below 7/16: **push** away; higher: **turn** clockwise | height of the hit; a stool's top face is its seat | main hand empty |
| A `DomesticChairs` table | **pull** (students' single table only) | from the cell beside it, on the ground, hit below .88: **crawl under**; otherwise **push** | the face clicked gives the side crawled from | main hand empty |
| B loose chair | on the seat: sit; above it: **pull** | **turn** clockwise | height of the hit | not tested in its own code |
| C bookcase | **slide** once, one fixed way | (no separate case) | none | main hand empty |
| D partition | **push** away; from beside the track, the way the reader faces | (same) | where the reader stands | (not recorded) |
| D sideboard | **pull** | **turn** clockwise | none | (not recorded) |
| E cabinet | **push** away | (same) | none | (not recorded) |
| F cage | **push** away | **pull** toward | none | (not recorded) |
| G stacking chair | take from the bay; use on a door to hold or bar it | (crouch belongs to the door's peek) | which side of the door | the chair is the held item |
| H floating piece | **push** the way the reader faces; a lodged piece: **pull** | (not recorded) | free or lodged; rope in hand ties it | (not recorded) |
| I Vacant Possession | **lift**; click the van or the old spot to set down; click a carrier or the piece to **help** | (not recorded) | none | helper's main hand empty |

The direction of a pull or push is, in A, B, the sideboard, the cabinet and the cages, the dominant axis of the reader's
offset from the piece. The conflicts a single House verb has to settle: a plain click pulls in A and B and pushes in D, E
and F; crouch is push-or-turn in A, turn in B and the sideboard, pull in F, crawl at a table, and a peek at a fire door.

## 19. Game tests, by file

Nothing was run. Names were read from the sources.

| file (holder) | methods | covers |
|---|---|---|
| `G/DomesticLivesTests.java` (`the_oldest_house_interior_review`) | `nativeUseSelectsIndividualCupsBottlesTonearmAndTunerAndInertSceneryStaysInert` (`:143-194`; chairs at `:147-170`) | no pull into another reader (`:154`); pull one cell toward the reader (`:157`); the hint goes to the mover only (`:158-159`); a crouched high hand turns (`:164`); both cells remembered through a reload and `DomesticLives.fresh` (`:165-166`); a low push puts it back (`:170`) |
| same | `fourSelectedFragmentsHaveRealWalkableEmptyHomesAndNativeViews` (`:49`) | the bookcase slide (`:107`) |
| same | `aNewHomeStaysBehindItsFragmentUntilTheHallsHaveBeenWalkedAndBleedsInUnwatched` (`:203`), `slicedOldHallAppendWaitsForBodiesAndCamerasAndPreservesFiniteOriginalsEditsAndRemoval` (`:255`), `olderHomeRepairClearsTheRealSnippetRouteWithoutReplacingOriginalsOrEdits` (`:304`) | the home's reveal and repair passes leave edits alone |
| same | `everyHouseholdStateKeepsCollisionInsideItsOwnNativeCell` (`:272`) | furniture shapes |
| same | `overturnedFurnitureIsRareInShallowRoutesAndRisesWithDepthWithoutRerolling` (`:323`), `anActualNormalChairCanRarelyFallAndKeepsItsMaterialsEditsAndSavedDiscovery` (`:328`) | `DomesticDisturbances` |
| `G/HallWalkerTests.java` (`the_oldest_house_hall_walkers`) | `hollowayLeavesHisDoorsForFurnitureDraggedOutOfSight` (`:128-153`) | `HallWalkers.heard` called directly: not in plain view, yes when out of sight, he comes nearer, not from 60 blocks |
| same | `johnnyLightsTheWayAndStandsByTheDoor` (`:80`), `johnnyStandsInTheDoorwayForAReaderPastTwenty` (`:109`), `johnnyOpensTheDoorForWhoeverComesUpToIt` (`:192`), `johnnyPeeksRoundACornerAndDucksBackWhenLookedAt` (`:211`), `hollowayWantsHandsAndWarnsOfTheReadersOwnDangerousDoors` (`:156`), `whoIsMetFromWhichDepthAndWhatIsWarnedOf` (`:64`) | the stand spots and beats a parked chair would disturb |
| `G/TraceRoomTests.java` (`the_oldest_house_exploration`) | `theShutUpRoomsKeepPrintsAndTheChairWhereItWasDragged` (`:48`), `theSprungRoomsNeedBothDoorsHeldTheWedgeAndTheChair` (`:125`), `theCloakroomsFarDoorGivesOnlyWhileTheDoorBehindIsHeld` (`:89`), `aWedgeHoldsTheDoorAReaderCameInByAndTheHallBehindIt` (`:155`), `theGritGalleryKeepsPrintsBelowTheTurnToStone` (`:191`) | the loose chair, the spring doors |
| `G/DraftRoomTests.java` | `theWedgeAndADraggedChairLetTheAirThroughToThePlaster` (`:108`) | a dragged chair holding a door |
| `G/FamiliarRoomTests.java` (`the_oldest_house_exploration`) | `theKitchenIsForUseAndNothingFrightensAnyoneInIt` (`:182`), `theTableIsLaidForTheChairDrawnUpToIt` (`:250`), `theKitchenIsOneRoomForEveryoneAndKeepsWhatIsLeftInIt` (`:34`) | seat hand against back hand; nobody pulls a chair from under a sitter; the laid place |
| `G/KitchenTests.java` | `visitorsComeInSitDownAndAnswerWhatTheyAreGiven` (`:106`), `johnnyAtHomeWithOneReaderGetsUpFromTheKitchenTableOfAnother` (`:168`) | NPCs choosing and leaving chairs |
| `G/FoldingRoomTests.java` | `theFoldingRoomsPartitionClearsTheDoorWhenPushedFromThePantrysSide` (`:34`), `theFoldedRoomsAreCrossedByStandingOffTheTrackAndLeftLaidForDinner` (`:76`) | partitions, the sideboard (`:89-91`) |
| `G/SettlingTests.java` | `theBoardsSettleUnderWeightUntilTheFarPanelShifts` (`:37`) | the cabinet (`:78-82`) |
| `G/DeliveryPassageTests.java` | `cagesArePushedAndPulled` (`:59`), `aCageIsSeenToRollIntoPlace` (`:135`), `anEmptyHallPutsItsCagesBack` (`:161`), `theResetWaitsForWhatIsLeftInTheWay` (`:181`), `everyArrangementTwoReadersCanMakeLeavesAWayOut` (`:206`), `everyWayOutCanBeReached` (`:44`), `theRoomHasWhatTheBoxesSay` (`:91`) | cages; the only soft-lock search in the suite |
| `G/FireDoorsTests.java` | `wedgesHoldTheDoors` (`:85`; the chair at `:91-100`), `aHeldDoorIsTheirsOnlyWhileItIsHeld` (`:198`), `noDoorShutsOnAnyoneInIt` (`:166`), `theDoorsCloseAndTheNextOneFollows` (`:48`), `somethingComesFromBehind` (`:122`) | the stacking chair and its cost |
| `G/SubmergedDoorwayTests.java` | `tyingPushingAndPulling` (`:133`), `eachPieceHandlesAsWhatItIs` (`:103`), `furnitureDoesNotLodgeRoundASwimmer` (`:176`) and five more (`:53, :79, :160, :196, :221`) | floating pieces |
| `G/VacantPossessionTests.java` (`the_oldest_house_literary`) | `aPieceIsDraggedThroughTheFlatAndHelped` (`:217`), `aHeavyPieceIsSharedWithASecondPairOfHands` (`:175`), `theLastChairCarriedDownLeavesTheFlatDark` (`:89`), `theLastChairPutBackKeepsTheLightOn` (`:106`), `aFinishedFlatComesBackEmptyOrLitAsItWasLeft` (`:129`) | Moving Day |
| `G/HouseGroundTests.java` | `noStoryIsTheHousesOwnGroundPlaceByPlace` (`:27`), `aPositionIsTheHousesOnlyInsideOneOfItsOwnPlaces` (`:54`) | the new place gate (section 16.8): own ground, annexes, the dimension, the vestibule strip, a reader in a story |
| `G/ExplorationPassTests.java` | `unseenChairWaitsForSpectatorsAndLivingStayPetsWithoutTouchingTheCache` (`:1232`) | `turnQuietChair` |
| `G/FeetUpTests.java` | assertions at `:66-67, :124-131` (method names not recorded) | the helper chair that comes closer unseen and goes back |

**Not covered by any test** (greps over `G/` for `HINT_TABLE`, "no room to move", "Something's in the way", `FurnitureSlide`
and `HouseCarry` found nothing, and `DomesticChairs` is named only at `G/DomesticLivesTests.java:159`): crawling under a
table; every refusal of `route()` (the duct mouth, the bookcase cells, the opening squares, the cut-off check); the
students-only table rule and a table drag at all; the slide payload and the client animation; the call from a chair move
into `HouseCarry.scrape` (the walker test calls `heard` itself); a move refused by an NPC's body; anything about furniture
near a labyrinth door, in a vestibule, or after an operator rebuild outside the homes.

## 20. Not determined

- **Room by room, most puzzle rooms and hazards.** Read for this map: the trace and draft rooms' spring doors, the folding
  rooms, the settling floor, the delivery passage, the fire doors (`L/FireDoors.java:1-234` only), the submerged doorway
  (header, `push`, `pull` only), the night operator's stool, Speak Up, Feet Up's helper chairs. **Not** read: the borrowed
  light and lamp rooms, the lifts, turning landings and stairs, header tanks, fuse rooms, tension rooms, resonant pipes,
  clockwork attics, cold pantry, window cleaner (beyond its furniture cells), the yard puzzles, the Sphinx's crossings, and
  the hazard controllers (`HallwayHazards`, `OpeningSeams`, `FallingPlaster`, `LabyrinthHazards`, `HazardVariety`,
  `HazardMaps`, `SoftLanding`, `RoomAbove`). What a parked chair does to each is unknown; section 17 says only what holds for
  any of them.
- **Which GRAY places hold movable household furniture at all**, cell by cell. Cells are given here for the homes, the hall
  fragments, the quiet room, the folding rooms, the delivery passage, the night operator, Speak Up, the window cleaner and
  Johnny's two stools; `QuietRooms`, `UncannyRooms` and others were noted by line only. The sibling map `census.md` may list
  more; it was not read for this map.
- **Whether any existing home piece already lies inside a door's vestibule copy box** (section 17, item 5).
- **What happens to a player placed inside a chair's collision box** by `safeLanding` or the fixed landing cells.
- **How far apart two slots' walkers and movers can be for `heard`'s reach to cross between places.** Columns stand 96 blocks
  apart (`COLUMN_SPACING`, `L/LabyrinthPlaces.java:37`), further than either reach; layers in one column are 24 apart
  (`SLOT_HEIGHT`), which is the heavy reach exactly. The horizontal offsets of rooms within a slot were not worked out, so
  whether a real pair of rooms comes within 24 blocks is not settled.
- **Whether Johnny sits on the stools in his own rooms**, and how his rooms use them.
- **Vacant Possession's other files** (`VacantSite`, `VacantBlock`, `VacantRegistry`, `VacantTexts`,
  `C/VacantPieceRenderer.java`) and its docs were not read; nor `RepairVisit`'s `moveDinner`, `carry`, `slide`, `LowryCarry`,
  `SecondPerson.lift`, `HouseReadKitchen.lift`, `LastCrossing.lift`, `TheListAmber.brace`, `PlaceForYouBack.wedge`,
  `FuseRooms.wedgeHand`, or the Goatman trailer's door brace. They are listed in section 13 by name only.
- **The docs** named in sections 5 to 12 exist (`docs/AIRING_ROOMS_0_4_245.md`, `docs/DELIVERY_PASSAGE_0_4_801.md`,
  `docs/FIRE_DOORS_0_4_804.md`, `docs/FOLDING_ROOMS_0_4_250.md`, `docs/SETTLING_FLOOR_0_4_361.md`,
  `docs/HALL_WALKERS_0_4_820.md`, `docs/SECOND_CHAIR_0_4_659.md`, `docs/EMPTY_DOMESTIC_HOMES_0_4_128.md`,
  `docs/HOUSEHOLD_FURNITURE_0_4_453.md`, `docs/TRACES_0_4_231.md`, `docs/VACANT_POSSESSION_0_4_228.md`,
  `docs/PLAYTEST_NOTES_0_4_811.md`) but were not read, apart from single lines found by grep. No doc names
  `DomesticChairs`, `FurnitureSlide` or `HouseCarry`.
- **The body of the manor's periodic reconcile** and of `ScenePolish`, `PlaytestScenery130` and `HallChanges`: taken from
  the sibling map.
- **The spec.** `docs/HOUSE_HANDS_0_4_824.md` is named by `HouseGround` and `HouseAbilities` but was not in `docs/` when
  checked, so what it decides about furniture is unknown to this map.
- **The kinds of the copyable places** were read by a script that takes the first `Kind.` within nine lines of each
  constant's opening line in `L/LabyrinthPlace.java`; none came out GRAY.

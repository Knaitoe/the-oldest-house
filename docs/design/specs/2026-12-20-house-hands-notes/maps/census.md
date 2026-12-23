# Census: hand-reachable furniture and fittings in the House's own places

Scope: the 153 `Kind.GRAY` places of `LabyrinthPlace` and the 14 manor rooms. Vignettes (Kind ONE_SHOT 59, MULTI_VISIT 32,
RECURRING 20) are excluded. Read-only research; nothing was built or run, so every
statement is from reading source.

Path shorthand: `L/` = `src/main/java/io/github/knaitoe/theoldesthouse/labyrinth/`, `H/` =
`src/main/java/io/github/knaitoe/theoldesthouse/house/`. Coordinates are (x, y, z) relative to the place's base (z runs
negative into the room, y 0 is the standing level); manor coordinates are relative to the house origin.

Confidence marks used below:
- [R] builder read line by line.
- [T] token scan only (grep of the builder for furniture, door, gate, trapdoor and vent block names; the builder was not read
  in full, so slab tables, displays or oddly named fittings could be missed).
- [S] several passes touch the same cells and disagree; the end state is inferred from reading, not observed.

Block shorthand: HHF = `HouseholdFurnitureBlock` (H/HouseholdFurnitureBlock.java:26-32), UF = `UncannyFurnitureBlock`
(L/UncannyFurnitureBlock.java:21-29), DF = `DomesticFittingBlock` (L/DomesticFittingBlock.java:23-28), TB = `TraceBlock`
(L/TraceBlock.java).

---------------------------------------------------------------------------------------------------------------------------

## 0. What to know before reading the table

1. Place to builder. `LabyrinthBuilder.build` (L/LabyrinthBuilder.java:540-546) calls `buildScene` (548-680), then
   `OnwardDoors.install` and `ScenePolish.polishOnce`. Places handled before the switch (`HallwayVariants`, `OrdinaryHalls`,
   yards, `HazardMaps`, `HotelRooms` for HOTEL_GROUNDS) return early and never get `HouseFurnishings.decorate`.
2. No GRAY place is copied per reader. `SceneInstances.COPYABLE` (L/SceneInstances.java:50) holds 30 places, all vignettes;
   its intersection with the 153 GRAY names is empty (checked by script). So every block a hand moves in a GRAY place or the
   manor is moved for every reader. Anything personal must be stored per reader on top of that.
3. `Made`. 37 GRAY places are `Made.DRESSED`; the other 116 are `Made.WHOLE` ("authored": no generic pass may set anything in
   them). The generic dressing passes all gate on `!place.authored()`.
4. The labyrinth's own doors are the `DoorSpec` doors, placed as spruce doors by `LabyrinthBuilder.doors/placeDoor`
   (L/LabyrinthBuilder.java:806-827) and registered in `LabyrinthData` (702-710). Everything in section 4 is a door, trapdoor
   or gate that is not one of those.
5. The verbs of work A exist today only inside the four DomesticLives homes (section 6). `HouseSitting.isSeat`
   (H/HouseSitting.java:38-58) already makes every bottom-half stair block, every carpet, every seat-kind HHF, UF seat and
   TB CHAIR sittable anywhere, so "sit" is already dense; drag, search, crawl and wedge are not.
6. HHF is the block the existing drag verb recognises (`DomesticChairs` moves CANE_CHAIR, KITCHEN_STOOL, GREEN_ARMCHAIR,
   FLORAL_ARMCHAIR, FORMICA_TABLE: L/DomesticChairs.java:19-24). UF BEDSIDE / DESK / BOOKCASE / WARDROBE are what the search
   verb recognises (L/DomesticSearch.java:56-78). Most GRAY furniture is neither: it is vanilla stairs, barrels and slabs, or
   one of about twenty per-room fitting blocks (TB, FoldBlock, VacantBlock, HouseReadPropBlock, TractHouseBlock,
   OrdinaryHallBlock, ExchangeBlock, PantryBlock, ...).

### Generic passes: which GRAY places each touches, and how it chooses

| Pass | Touches (GRAY) | How it chooses | Ref |
|---|---|---|---|
| `HouseFurnishings.decorate` | JUNCTION; the halls of `LabyrinthHalls.isHall` that have fragments (STRAIGHT_HALL, BENT_HALL, CROSS_HALL) and QUIET_ROOM; the four mazes (GRAY_CORRIDOR, FOLDED_MAZE, DEEP_MAZE, ABYSS_MAZE) | Fixed cells; swaps an expected vanilla block with no block entity for an exact HHF state, adds a second piece in a fragment's rear corner; papers kept on about 1 cell in 3 by hash (`keepPaper`) | H/HouseFurnishings.java:19-25 (replace), 33-43, 52-62 (junction), 63-89 (halls, quiet room), 90-94 (mazes), 96-119 (dressFragment) |
| `HouseFurnishings.decorateManor` | manor only | 10 fixed cells: vanilla stairs become BLUE_SOFA x4, FLORAL/GREEN_ARMCHAIR, CANE_CHAIR x2, KITCHEN_STOOL x2 | H/HouseFurnishings.java:121-133 |
| `LabyrinthDomestic` fragments | STRAIGHT_HALL, BENT_HALL, CROSS_HALL (two fixed fragments each); the four mazes (up to two each) | Halls: fixed boxes. Mazes: dead ends chosen from the world seed (`MazeSeed`), room type = `Room.values()[(slot+index)%4]` | L/LabyrinthDomestic.java:24-37, 166-193, 197-219, 222-243; L/LabyrinthMaze.java:40-50 |
| `DomesticLives` (homes) | STRAIGHT_HALL (family), BENT_HALL (students, drinker), CROSS_HALL (grandmother) | Authored fixed plans; but only one home (25%: two) exists per world, from the seed; sealed until 10 hall passes, then bleeds in while nobody is near | L/DomesticLives.java:22-26, 28-33, 83-160, 173, 205-213 |
| `DomesticContinuity.freshSmall` | STRAIGHT_HALL, CROSS_HALL | Fixed: one openable UF FRIDGE each | L/DomesticContinuity.java:23-24 |
| `DomesticDisturbances` | the homes, the DINING fragment, QUIET_ROOM's four seats | Rare, per route: one candidate toppled (probability min(.14, .02 + depth*.0045)); only if the cell still equals its normal state with nothing above; restored when the route changes | L/DomesticDisturbances.java:24-36, 54-73 |
| `HallAtmosphere` | all `isHall` halls, the stone halls, EXPLORER_CAMP (sound only); QUIET_ROOM (one chair) | Sound cues; after 3 returns, in a vacant unseen room, the chair at (-4,0,-8) is turned once, only if still as built ("honor player edits") | L/HallAtmosphere.java:31-32, 76-85, 99-116 |
| `HallChanges` | ALCOVE_HALL, STONE_ARCADE, STONE_LANDING | One prop staged after a visit, changed once two visits later (PICTURE turned, LAMP off, RUG folded); never restaged over an edit | L/HallChanges.java:14-42 |
| `HallFinish` | ordinary halls | Surfaces only (plaster, skirting, boards, sash windows); no furniture, no shape change | L/HallFinish.java:1-40 (class comment) |
| `ScenePolish` -> `SceneDressing` | DRESSED places only. GRAY themes: the four mazes (cobwebs + weathering) and STONE_GALLERY, STONE_CROSSING, STONE_DESCENT (cobwebs) | `theme(place)`; furniture themes exist only for vignettes, so it sets no furniture in any GRAY place; cells chosen by coordinate hash | L/SceneDressing.java:53-72, 139-152, 160-215; L/ScenePolish.java:82, 93-104, 168-172 |
| `SceneCraft.craftOnce` | EXPLORER_CAMP only (the only GRAY name in its ROOMS/GROUNDS sets) | `!authored && (ROOMS or GROUNDS)`; `camp()` re-faces rock and adds spruce frames; skipped while anyone is inside | L/SceneCraft.java:86-93, 104-116, 1076 |
| `VignetteArchitecture.decorateOnce` | EXPLORER_CAMP only | `!authored && !literary && (vignette or EXPLORER_CAMP)` | L/VignetteArchitecture.java:23-24, 48 |
| `PlaytestScenery130.fresh` | QUIET_ROOM only (other member END_WORLD_CABIN is a vignette) | Fixed edit list, each applied only where the cell is exactly as expected, has no block entity and nobody stands in it | L/PlaytestScenery130.java:20, 48-62, 65-78; L/ScenePolish.java:103 |
| `ScenePlaytestRepairs` | FLOODED_PASSAGE only | `!authored && (vignette or outside or FLOODED_PASSAGE)`; a repair, no furniture found | L/ScenePlaytestRepairs.java:36, 107 |
| `DomesticHallUpgrade` | STRAIGHT_HALL, BENT_HALL, CROSS_HALL | Corridor fabric; removes eight retired side doors and walls them up | L/DomesticHallUpgrade.java (62 lines) |

---------------------------------------------------------------------------------------------------------------------------

## 1. Table: place -> furniture and fittings -> builder

All positions are fixed (the same every build) unless the row says otherwise. "BE" = block entity.

### 1a. The hub, the domestic halls and the mazes

| Place (Made) | Furniture and fittings | Builder refs | Fixed / random | Block entity or script attached |
|---|---|---|---|---|
| JUNCTION (DRESSED) [R] | 2 BLUE_SOFA facing E at (-4,0,-9) and (-4,0,-10) (were a spruce-stair bench); WALNUT_DESK at (4,0,-3) (was the oak-stair shoe rack) with a paper always kept at (4,1,-3); BEDSIDE_TABLE (-3,0,-12), CHEST_OF_DRAWERS (-2,0,-12), WALNUT_DESK (-1,0,-12), papers on some; 3 barrels in a wall row (-3..-1,0,-13); lectern (-3,0,-3); barrel (3,0,-9) | L/LabyrinthBuilder.java:715-726; L/LabyrinthDomestic.java:64-85; L/LabyrinthLighting.java:41-42, 53-78; H/HouseFurnishings.java:52-62 | Fixed; papers by hash | Lectern holds Tom's note; the (3,0,-9) barrel is Tom's cache (14 torches, 2 bread, chalk, trail spool); barrels are containers |
| STRAIGHT_HALL (DRESSED) [R] | KITCHEN fragment (x -6..-3, z -20..-17): cauldron, furnace, barrel, oak top slab, BEDSIDE_TABLE in the rear corner; LAUNDRY fragment (x 3..6, z -30..-27): water cauldron, barrel + white wool, WASHING_MACHINE (was an oak slab), RADIATOR in the rear corner; UF FRIDGE at (-3,0,-20). Home "family" if this world has it (x -20..-7, z -26..-14, opening (-7,0,-20)): 5 beds, 2 UF WARDROBE, TOY_CUPBOARD, CLOSET (DF, opens), PACKED_CLOTHES, 2 UF BEDSIDE (photo, desk lamp), 5 larder units + sink, FRIDGE_FAMILY + top, BREAKFAST, 2 joined FORMICA_TABLE, 3 CANE_CHAIR, 2 KITCHEN_STOOL, sofa pair, COFFEE_TABLE, window, 3 lanterns | L/LabyrinthHalls.java:61-118; L/LabyrinthDomestic.java:24-37, 166-193; H/HouseFurnishings.java:63-81, 96-119; L/DomesticContinuity.java:23-24; L/DomesticLives.java:22-26, 83-160 | Fragments fixed. Home: exists in 1 (sometimes 2) of 4 per world; fixed plan | Drag / push / turn / crawl under table, search, duct (route inside (-7,0,-24) E, length 6): see section 6. `DomesticRecordBlock` BEs (rota at (-11,1,-22) on a table). Fridges and closets answer a hand (DF stages in the chunk). Barrels, furnace are containers |
| BENT_HALL (DRESSED) [R] | DINING fragment (x 3..6, z -14..-11): FORMICA_TABLE, CANE_CHAIR, KITCHEN_STOOL, BEDSIDE_TABLE corner; BEDROOM fragment (x -12..-9, z -29..-25): white bed, barrel + flower pot, CHEST_OF_DRAWERS corner. Home "students" (x 7..20, z -18..-7): 3 beds, 2 UF DESK, 2 UF BOOKCASE (the one at (19,0,-14) slides), BOOK_BOX, PACKED_CLOTHES, CLOSET, RECORD_PLAYER, 3 cupboards + sink, FRIDGE_STUDENTS, FORMICA_TABLE (10,0,-14) + CANE_CHAIR + KITCHEN_STOOL, sofa pair, COFFEE_TABLE, EMPTY_BOTTLES. Home "drinker" (x -8..1, z -36..-24): white bed, UF WARDROBE, 2 UF BEDSIDE, cupboards + sink, DIRTY_DISHES, FRIDGE_DRINKER, GREEN_ARMCHAIR, COFFEE_TABLE, EMPTY_BOTTLES, BOTTLE_RETURNS | as above | as above | as above; the students' table is the only table `DomesticChairs` will move (L/DomesticChairs.java:69); drinker's duct inside (-4,0,-24) S, length 4 |
| CROSS_HALL (DRESSED) [R] | KITCHEN fragment (x -10..-7, z -12..-9); DINING fragment (x 6..9, z -21..-18): FORMICA_TABLE, CANE_CHAIR, KITCHEN_STOOL; UF FRIDGE at (-10,0,-9). Home "grandmother" (x -19..-8, z -8..3): pink bed, UF WARDROBE, 2 UF BEDSIDE, FLORAL_ARMCHAIR, GREEN_ARMCHAIR, 2 counters + RADIO, SIDEBOARD + cup, SEWING_BASKET, larders + sink, FRIDGE_GRANDMOTHER, FORMICA_TABLE + CANE_CHAIR + KITCHEN_STOOL | as above | as above | as above; recipe note at (-11,1,-2) on her table |
| QUIET_ROOM (DRESSED) [S] | By reading, after all passes: UF ARMCHAIR at (-4,0,-9) and (-4,0,-11), UF COFFEE_TABLE (-4,0,-10), (-4,0,-8) empty; WALNUT_DESK (-3,0,-12) (+ paper); CHEST_OF_DRAWERS (2,0,-13) (+ paper); UF BOOKCASE 2 high at (-5,0..1,-13) if that cell is air; UF COUNTER x3 at (4,0,-8..-10), SHELF x2, CUP; water cauldron (4,0,-7); cache barrel (4,0,-11); lectern (4,0,-13). See "could not determine" 1 | L/LabyrinthHalls.java:42, 86-92; H/HouseFurnishings.java:82-89; L/PlaytestScenery130.java:48-62; L/HallAtmosphere.java:99-116 | Fixed | Cache barrel stocked once (bread, apple, paper); lectern = the reader's own rest note (L/QuietRooms.java:60-64, 121-135); chair turn after 3 returns; DomesticDisturbances may topple a seat |
| GRAY_CORRIDOR, FOLDED_MAZE, DEEP_MAZE, ABYSS_MAZE (DRESSED) [R] | Up to 2 fragments each in dead ends: GRAY_CORRIDOR laundry + bedroom; FOLDED_MAZE kitchen + laundry; DEEP_MAZE laundry + bedroom; ABYSS_MAZE bedroom + dining (same pieces as the hall fragments, upgraded by `dressFragment`). One maintenance panel each: CUT_COPPER + CHISELED_COPPER latch, two POLISHED_ANDESITE back cells. Cobwebs and weathering | L/LabyrinthMaze.java:40-50; L/LabyrinthDomestic.java:197-219, 222-243; H/HouseFurnishings.java:90-94; L/ServiceCut.java:47-107; L/SceneDressing.java:68 | Random per world (seeded), fixed after | ServiceCut panel opens by hand from the latch side; state "ServiceOpen"/"ServiceLatch" per place, shared |
| SERVICE_LANDING (DRESSED) [R] | Bench: 4 SPRUCE_STAIRS at (7,0,-12..-15) | L/HallVariations.java:186-191 | Fixed | Seats (stairs) |
| STONE_LANDING (DRESSED) [R] | Bench: 4 STONE_BRICK_STAIRS at (-9,0,-12..-15); later a HallChangeBlock RUG at (-7,0,-19) | L/HallVariations.java:186-191; L/HallChanges.java:16-19 | Fixed; rug staged after a visit | Rug folds once, unseen |
| ALCOVE_HALL, STONE_ARCADE (DRESSED) [R] | Nothing built; later one HallChangeBlock: PICTURE at (-6,1,-16), LAMP at (-4,2,-26) | L/HallChanges.java:16-19 | Staged after a visit | Changes once, unseen |
| CRUMBLED_HALL (DRESSED) [R] | A ladder and fence posts only | L/HallVariations.java:117-131 | Fixed | none |

### 1b. Rest rooms and the shared kitchen (all Made.WHOLE)

| Place | Furniture and fittings | Builder refs | Fixed / random | Block entity or script attached |
|---|---|---|---|---|
| QUIET_READING [R] | Bookshelves 4 high down both long walls (x -5 and 5, z -14..-2, posts at -14/-8/-2: 80 BOOKSHELF blocks); ladder (-4,0..3,-5); cold hearth (unlit campfire) with mantel, candles, wall clock; GREEN_ARMCHAIR (-4,0,-11), FLORAL_ARMCHAIR (-2,0,-11), FOOTSTOOL (-3,0,-12) on a 3x4 carpet; standing lamp (-1,0,-12); READING_DESK (3,0,-15) + CANE_CHAIR (3,0,-14); lectern (4,0,-4); sideboard barrel (5,0,-11) | L/QuietRooms.java:183-217 | Fixed | Lectern = per-reader note; barrel stocked once (2 bread, 3 paper, candle), never restocked; clock BE |
| QUIET_BOOTROOM [R] | 5 coats on hooks (-3,0,-3..-7), 2 pairs of boots, KITCHEN_STOOL x2 at (-3,0,-9) and (-3,0,-10), postcard (-3,1,-13); counter + sink + counter (3,0,-6..-8), 2 WALL_CABINET (3,2,-7/-8), WASHING_MACHINE (3,0,-10), hamper barrel (3,0,-11), radiator (3,0,-14), runner down the middle, umbrella (3,0,-2), CHEST_OF_DRAWERS (2,0,-19) with a potted fern on it | L/QuietRooms.java:223-247 | Fixed | Postcard = per-reader note; barrel stocked once |
| QUIET_SUNROOM [R] | Daybed 2 BLUE_SOFA (-7,0,-2/-3); FORMICA_TABLE (2,0,-6) with the note lying on it at (2,1,-6); 3 CANE_CHAIR at (1,0,-6), (3,0,-6), (2,0,-5); plant bench 15 top slabs along z -11 with pots; hamper barrel (7,0,-2) | L/QuietRooms.java:254-279 | Fixed | Note on the table = per-reader note (so the table has a block above it); barrel stocked once |
| QUIET_SPARE [R] | VacantBlock BED 2 cells (-3,0,-9) and (-3,0,-8), the note is the pillow cell (-3,0,-9); BEDSIDE_TABLE (-2,0,-10) + lit candle; blanket-chest barrel (-3,0,-7); VacantBlock WARDROBE 2 high (3,0..1,-8); DRESSER with towels (3,0,-5); CANE_CHAIR (1,0,-9); rug 3x3; BOXES (3,0,-2) | L/QuietRooms.java:287-317 | Fixed | Bed head = per-reader note; barrel stocked once |
| FAMILIAR_KITCHEN [R] | Pantry barrel (-5,0,-3); 7 TractHouse COUNTER; COUNTER_SINK (-5,0,-7); STOVE (-5,0,-11); FRIDGE 2 high (-5,0..1,-12); 4 WALL_CABINET at (-5,3,-3/-4/-10/-11); TB TABLE (1,0,-8) laid for one; 4 loose TB CHAIR (one at the table, three at (5,0,-13), (5,0,-2), (-2,0,-14)); pendant; clock in an item frame | L/FamiliarRoom.java:51, 59, 72-112; L/KitchenFittings.java:42-76 | Fixed; built once and never rebuilt (L/FamiliarRoom.java:74) | All four chairs already pull / turn / sit (`TraceRooms.chair`); pantry is a real shared container; sink, stove, fridge, cupboards, table and book are scripted (KitchenFittings); table is laid for the last chair drawn up; `Wedges.holdsIn` names this room |

### 1c. Trace rooms and draft rooms (Made.WHOLE, puzzle rooms)

| Place | Furniture and fittings | Builder refs | Fixed / random | Block entity or script attached |
|---|---|---|---|---|
| DUST_HALL [R] | TB TABLE (-1,0,-24); loose TB CHAIR (1,0,-12); 9 TB SHEET cells (furniture under dust sheets); dust floor | L/TraceRooms.java:61-63, 107-117 | Fixed | Chair pulled a block toward the reader, turned when crouching, sat in (L/TraceRooms.java:209-245); prints and chair place remembered per reader (state `traces_0231`) |
| STONE_DUST [R] | TB TABLE (-2,0,-26); loose TB CHAIR (1,0,-13); lantern on the floor (-3,0,-25); 3 fallen rib slabs; grit floor | L/TraceRooms.java:66-67, 123-153 | Fixed | as DUST_HALL |
| PROPPED_DOOR [R] | TB HOOK (-5,1,-3) with the wedge; hat shelf 4 top slabs; bench 4 SPRUCE_STAIRS (5,0,-3..-6); decorated pot (5,0,-8); spring door (-3,0,-9) with TB CLOSER | L/TraceRooms.java:74, 154-172 | Fixed | Hook gives one wedge per reader, ever (L/TraceRooms.java:252-259); spring door shuts after 30 ticks unless held or wedged |
| SPRUNG_ROOMS [R] | TB HOOK (-7,1,-3); 6 TB SHEET; TB TABLE (3,0,-24); loose TB CHAIR (5,0,-4); spring doors (0,0,-9) and (-4,0,-19) | L/TraceRooms.java:78, 173-187 | Fixed | Chair dragged into a doorway holds a spring door (`chairIn`, L/TraceRooms.java:248); wedge holds the other |
| DRAFT_ROOM [R] | DraftBlock VENT with grille (-7,1,-5); SASH window (7,1,-15); inner spruce door (-3,0,-10); washing line + 4 SHEET; 2 CURTAIN; cauldron (5,0,-2), barrel (5,0,-3), stair seat (-5,0,-2), composter (-6,0,-8); stone sink (cauldron (-5,0,-18)); shelf 4 top slabs | L/DraftRooms.java:50, 86-113 | Fixed | Vent, sash and door are the air puzzle (opened and shut by hand) |
| VENT_ROOMS [R] | Ceiling GRATE (0,5,-4); wall LOUVRE (-12,1,-14); 2 inner spruce doors (0,0,-9) and (6,0,-19); line + 2 SHEET; 3 CURTAIN; benches 10 SPRUCE_STAIRS at x -6 and 6, z -12..-16; stair seat (3,0,-26); SEAM panel 2 high at (10,0..1,-24) | L/DraftRooms.java:56-58, 114-140 | Fixed | Doors and louvre are the puzzle; the seam gives when pressed while the air is at it |
| AIRING_ROOMS [R] | GRATE, LOUVRE as above; TB HOOK (-4,1,-3); loose TB CHAIR (-4,0,-16); 4 TB SHEET; two lines of sheets; spring doors at (0,0,-9) and (6,0,-19); SEAM panel; curtain | L/DraftRooms.java:67-68, 142-173 | Fixed | Chair and wedge hold the spring doors (`TraceRooms.springs`, L/TraceRooms.java:269) |

### 1d. Other puzzle rooms (Made.WHOLE)

| Place | Furniture and fittings | Builder refs | Fixed / random | Block entity or script attached |
|---|---|---|---|---|
| FOLDING_ROOM [R] | Dining: FoldBlock TABLE x3 at (-1..1,0,-8), FoldBlock CHAIR x4 at (-1,0,-7), (1,0,-7), (-1,0,-9), (1,0,-9). Pantry: 3 barrels (-8,0,-14..-16), 16 shut SPRUCE_TRAPDOORs as cupboard fronts at (-8,1,z) and (-8,3,z), z -5..-12, cauldron, serving HATCH (-4,1,-12). One folding partition on a track | L/FoldingRooms.java:64, 99-120 | Fixed | The partition is pushed a panel-length by hand and "stops at furniture and at anyone in its way" (class comment, L/FoldingRooms.java:34-37) |
| FOLDED_ROOMS [R] | Morning room: GREEN_ARMCHAIR (-8,0,-13), FLORAL_ARMCHAIR (-8,0,-15), READING_DESK (-6,0,-17), FOOTSTOOL (-7,0,-14); FoldBlock SIDEBOARD in the recess (-3,0,-6); two folding partitions; table and chairs laid when solved | L/FoldingRooms.java:69, 121-142 | Fixed | as FOLDING_ROOM; a recess and a doorway are the places to stand off the track |
| SETTLING_FLOOR [R] | One free-standing SettlingBlock CABINET at (0,0,-8); line + 2 dust sheets; wall PANEL 2 high at (0,0..1,-28); skirting | L/SettlingFloor.java:49-50, 107-131 | Fixed | Cabinet is pushed by hand (L/SettlingFloor.java:222) and weighs as two readers on the boards; panel gives once 12 steps have settled |
| COLD_PANTRY [R] | 3 barrels at (-5,0,-3/-6/-9) under slate shelves of pots; scrubbed table 3 top slabs (-1..1,0,-6); PantryBlock ICEBOX, TUB, SHUTTERs, THERMO, pipes; cold-store STORE_DOOR 2 high; CAKE under its bell | L/ColdPantry.java:87-122 | Fixed | Icebox, shutters and store door are the warmth puzzle; state shared ("Temp", "Cake") |
| WINDOW_CLEANER [R] | Corridor: RADIATOR (-1,0,-9), side table (top slab + lantern) (-1,0,-3), runner, CASEMENT 2 high (2,0..1,-6). Plant room: spruce door (13,11,-10), winch DRUM and BRAKE, barrel (13,11,-3), iron inner door (14,11,-6). The landing, kitchen (FORMICA_TABLE, KITCHEN_STOOL, smoker, cauldron) and bedroom (red bed, BEDSIDE_TABLE, CHEST_OF_DRAWERS) over the corridor have no door: seen through windows, not reachable | L/WindowCleaner.java:60-63, 96-161 | Fixed | A cleaner actor rides the cradle; casement, drum and brake are the puzzle |
| NIGHT_OPERATOR [R] | KITCHEN_STOOL (-4,0,-2) at the switchboard; CANE_CHAIR (5,0,-2); RADIATOR (5,0,-8); switchboard (ExchangeBlock DESK / JACK / PANEL, CALLER, HOOK); 2 NOTES; carpet | L/NightOperator.java:98, 117-140 | Fixed | The operator actor is placed on the stool cell (L/NightOperator.java:162): a seat an actor uses |
| SPEAK_UP [R] | 6 FORMICA_TABLE cells (x 0..1, z -8..-6); 6 CANE_CHAIR: guest (-1,0,-7), empty (-1,0,-8), Joan (-1,0,-6), Pat (2,0,-6), Ruth (2,0,-7), Dell (1,0,-9); 5 meals and a jar on the table; sideboard 2 cells (-4,0,-7/-6), counter (-4,0,-8) + jug; pendant | L/SpeakUp.java:53-55, 85-106 | Fixed | Four chairs seat the reader's own four diners; Dell's chair is moved by script to (0,0,-9) and put back (L/SpeakUp.java:128, 267-269). Once per reader |
| FEET_UP_LATER [R] | A whole house of HHF hanging over a pit (the floors are gone): about 55 pieces. Ground: hall BEDSIDE_TABLE, 4 KITCHEN_STOOL, 2 FORMICA_TABLE; front room GREEN_ARMCHAIR, FOOTSTOOL, 2 BLUE_SOFA, FLORAL_ARMCHAIR, BEDSIDE_TABLE, 2 bookshelves; parlour 2 armchairs + table; dining 5 FORMICA_TABLE + 11 CANE_CHAIR, 2 CHEST_OF_DRAWERS, RADIATOR; kitchen 4 FORMICA_TABLE, counters, STOVE, FRIDGE. First floor: 3 CHEST_OF_DRAWERS, 4 FOOTSTOOL, 2 BEDSIDE_TABLE, 2 CANE_CHAIR, 2 WALNUT_DESK, mattresses, 2 PRESS, BATH, WINDOW_SEAT. Attic: 2 CHEST_OF_DRAWERS, FOOTSTOOL, BEDSIDE_TABLE, CANE_CHAIR. Parlour DARK_OAK_DOOR (open), OAK_TRAPDOOR attic hatch, dumbwaiter cage | L/FeetUpRooms.java:143-148, 150-200 (ground), 202-243 (first), 246-262 (attic), 274-304 (later), 306-310 | Fixed | The furniture is the route: the reader crosses by standing on it (`ROUTE`, `LONG_WAY`; kept boards at L/FeetUpRooms.java:279-284). Offered only to readers who finished FEET_UP (L/PuzzleRooms.java:92, 132) |
| TENSION_ROOM [R] | Barrel (4,0,-2), chest (4,0,-5), carpet (4,0,-8), barrel (4,0,-10); wheels, cleat, cable; ladder | L/TensionRooms.java:50, 86-87, 105 | Fixed | Chest and barrels are containers |
| TENSION_ROOMS [T] | Iron door GATE (0,0,-25); ladder in the pit | L/DeepTensionRooms.java:33-34, 96, 99-101 | Fixed | Gate released by the cable puzzle |
| FUSE_ROOM [R] | Smithing table (4,0,-3), grindstone (4,0,-4), barrels (4,0,-6), (4,0,-7), (-3,0,-14), (3,0,-11); fuse board; roller shutter wall | L/FuseRooms.java:74, 131-150 | Fixed | Fuses and shutter are the puzzle |
| FUSE_ROOMS [R] | Iron doors (2,0,-8) (latched) and (0,0,-16); PowerBlock WEDGE (3,0,-7); floor HATCHes (-2,-1,-12) and (-2,-1,-18) with ladders and a passage under the wall between them; hoist and CRATE; barrels (3,0,-22), (3,0,-21), (4,0,-14), (3,0,-14); smithing table (4,0,-2) | L/FuseRooms.java:83, 87, 152-192, 193-196 | Fixed | Latch, wedge, hoist and hatch are the puzzle |
| HEADER_TANK / HEADER_TANKS [T] | Early: barrels (-4,0,-1), (-4,0,-7), water cauldron (-4,0,-2); ladder into the pit. Deep: barrel (4,0,-1), water cauldron (-4,0,-10) | L/HeaderTanks.java:119, 160-161, 183 | Fixed | Valves, pump, gauge are the puzzle |
| RESONANT_PIPE / RESONANT_PIPES [T] | Early: barrel (-3,0,-8). Deep: barrels (-6,0,-3), (6,0,-14) | L/ResonantPipes.java:151, 169 | Fixed | none found |
| CLOCKWORK_ATTIC / CLOCKWORK_ATTICS [T] | Early: barrels (-4,0,-6), (-4,0,-12), (-4,1,-12); loft ladder that appears when solved. Deep: bars across the doorway into C's bay (ClockworkBlock GATE), loft ladder | L/Clockwork.java:123-139, 140-160, 258-259 | Fixed | Gear trains are the puzzle |
| BORROWED_LIGHT, SERVICE_LIFT, TURNING_LANDING, TURNING_STAIR, TWIN_LIFT [T] | No furniture found. BORROWED_LIGHT has panes that open (BorrowedLightBlock OPEN); SERVICE_LIFT a decorated pot; the others ladders and lift fittings (PuzzleFittingBlock) | L/BorrowedLight.java:150; L/ServiceLift.java; L/TurningLandings.java:161, 217; L/TwinLift.java:89, 122-123 | Fixed | puzzle fittings |

### 1e. The Sphinx's and Truant's places (Made.WHOLE)

| Place | Furniture and fittings | Builder refs | Fixed / random | Block entity or script attached |
|---|---|---|---|---|
| SPHINX_VESTIBULE [R] | 3 chamber spruce doors at (-6,0,-14), (0,0,-14), (6,0,-14), each with a FLAP at (x-1,0,-14) and a LATCH at (x+1,1,-13); GRILLE (-1,1,-7); STAND on marked tiles; stair seat (-2,0,-5) and one in each chamber; lantern on a fence post | L/Sphinx.java:63-66, 75, 93-94, 127-175, 177-181 | Fixed; which chamber is live is state | Peeking through a flap and latching a door are the Sphinx's own verbs (`peek(i)`, L/Sphinx.java:171); a sealed chamber's door is replaced by wall |
| SPHINX_STAIR [T] | GRILLE; grate landing 19 cells wide; TRAY (gives a chip); LATCH releases | L/SphinxStair.java:98, 108, 126, 130, 132, 235 | Fixed | Sphinx puzzle |
| SPHINX_SHELF [T] | GRILLE; SHELF blocks that come out of the wall in stages | L/SphinxShelf.java:87, 94, 127-130 | Fixed | Sphinx puzzle |
| SPHINX_FIELD [T] | SPRUCE_FENCE_GATE (gate row z -16); culvert GRILLE (-2,-1,-7); BOX (14,0,-4) | L/SphinxField.java:62, 65, 82, 105, 123, 143 | Fixed | Sphinx puzzle |
| TRUANT_DOOR [R] | Heavy DARK_OAK_DOOR across the passage; recess with a crate barrel (2,0,-14) + his lamp and a KITCHEN_STOOL (2,0,-15) | L/TruantPlaces.java:94-107 | Fixed | The heavy door on a closer is the encounter; the stool is Truant's |
| TRUANT_LAMP [T] | Barrel (-6,0,-10) + lantern | L/TruantPlaces.java:139-149 | Fixed | not read |
| TRUANT_SENTENCE [R] | Desk of 5 dark-oak planks (-2..2,0,-15) with PAGE, BLOTTER, lantern, candle; 44 PIGEONHOLES cells down both walls; KITCHEN_STOOL (-2,0,-17) | L/TruantSentence.java:131-146, 169-170 | Fixed | Page is read by hand; pigeonholes answer with a line |
| TRUANT_SHED [R] | Shed spruce door (0,0,-15) built open; HASP; WEDGE; SPLIT; HATCH (4,0,-21) (a low feed opening, a second way out); shelf slabs + flower pot | L/TruantYard.java:31-34, 62-70 | Fixed | Hasp, wedge and hatch are the encounter's fittings (L/TruantYard.java:114) |
| TRUANT_STOCK_GATE [R] | OAK_FENCE_GATE (0,0,-18) built open + STOCK_CHAIN; oak fence pens | L/TruantYard.java:81-90, 97 | Fixed | Gate and chain are the encounter |
| TRUANT_CHALK, TRUANT_KNOCK [T] | CHALK: 6 IRON_TRAPDOORs (-5..0,-1,-9) as a floor grating over a sump, ladder. KNOCK: barrel (-7,0,-15) | L/TruantService.java:87-107, 118-126 | Fixed | not read |
| TRUANT_LEDGE [T] | Ladder only | L/TruantPlaces.java:115-127 | Fixed | none |

### 1f. Hallway variants, ordinary halls and hazards

| Place (Made) | Furniture and fittings | Builder refs | Fixed / random | Block entity or script attached |
|---|---|---|---|---|
| PARALLEL_PASSAGE (WHOLE) [R] | 2 spruce doors at (0,0,-11) and (0,0,-27) in the glass partition between its two lanes | L/HallwayVariants.java:132-155 (doors 142-151) | Fixed | Plain vanilla doors; not DoorSpecs (L/LabyrinthPlace.java:739-742) |
| DELIVERY_PASSAGE (WHOLE) [R] | 10 wheeled cages (DeliveryCageBlock, 2 high) in the corridor; sitting room at the end: FLORAL_ARMCHAIR (-3,0,-31), 2 side tables (-4,0,-33) and (3,0,-29), floor lamp (3,0..1,-33), lamp, kettle, wall clock, a 4x4 rug; a book and a throw on the armchair as displays | L/DeliveryPassage.java:60-66, 82-93, 96-125, 128 | Fixed start; cages reset after a minute empty | Cages are pushed and pulled by hand (`handle`, L/DeliveryPassage.java:186); shared blocks; the room's furniture cells are excluded from the walkable floor (75-80) |
| SOFT_LANDING (WHOLE) [R] | SPRUCE_TRAPDOOR (2,-1,-29), top half, built open, over a ladder from the crawlway under the floor; carpet over missing boards | L/SoftLanding.java:48, 74-82 | Fixed | Carpet edge lifts on right-click; a fall leads into the two-high crawlway |
| ROOM_ABOVE (WHOLE) [R] | A furnished room over the lath ceiling: VacantBlock BED x2, 2 CANE_CHAIR, TABLE + cups, RUG, LAMP, DRESSER. Out of reach: only seen from below through five holes | L/RoomAbove.java:28-37, 49, 211-220 | Fixed | Knock on the ceiling (right-click); an unseen occupant per reader |
| FIRE_DOORS (WHOLE) [R] | 6 FireDoorBlock double doors (3 wide, 2 high) at z -8, -16, -24, -32, -40, -48; before each, a side bay at x -3 with WedgeStoreBlock BOX, EXTINGUISHER, CHAIR (18 stores) | L/FireDoors.java:44-45, 93-105, 107-116 | Fixed; hall resets when empty | Peek (crouch at a door), open slowly, wedge, kick loose, carry chair; all state is the hall's shared room tag (HallwayHazards) |
| SUBMERGED_DOORWAY (WHOLE) [R] | 4 floating pieces shown as block displays, not blocks: armchair, door, crate, mattress; 3 rope hooks; 4 wall rings | L/SubmergedDoorway.java:68-91, 113-134 | Fixed start | Pieces are tied, pushed and pulled by hand through an interaction box; shared room tag |
| RAINWARD_FENCE (WHOLE) [R] | Barrel (-3,0,-45) in the lean-to; fence posts | L/RainwardFence.java:100-114 | Fixed | none on the barrel |
| ORCHARD_ROWS (WHOLE) [R] | One barrel (-10,0,-40) in the open equipment shelter ("storage that can be opened"); spruce fence row | L/HallwayVariants.java:277-305 (barrel 296) | Fixed | Container |
| STEAM_WALK (WHOLE) [R] | TankBlock PIPE along the wall, OUTLETs at z -9, -19, -29 | L/HallwayVariants.java:231-240 | Fixed | Steam hazard |
| LAUNDRY_HALL (WHOLE) [R] | 3 OrdinaryHallBlock BASKETs at (2,0,-3), (-2,0,-21), (2,0,-39); STOOL (-2,0,-34); washing on 6 lines across and one along the wall (HallSheetBlock) | L/OrdinaryHalls.java:118-126, 130-144 | Fixed | Baskets answer a hand with a line (81-85); sheets part and swing |
| BEDROOM_HALL (WHOLE) [R] | 19 door frames (9 down each wall and one at the far end); all but two are painted on (HallFaceBlock PAINTED_DOOR) | L/OrdinaryHalls.java:153-170, 55-61 | Fixed | Painted doors answer a hand ("It is painted on."); the two real ones are DoorSpecs redrawn to match |
| STACKS_HALL (WHOLE) [R] | A fixed maze of shelves 4 high (HallFaceBlock SHELF / SHELF_B); reading TABLE (0,0,-12) | L/OrdinaryHalls.java:245-290 | Fixed (seed 3910) | Shelves: "The books will not come out."; the table's open book is read by hand (87-91) |
| BLIND_STRETCH (DRESSED) [T] | Lectern (-2,0,-2) | L/BlindStretch.java:30 | Fixed | Lectern holds a book |
| COLD_STORE (WHOLE) [T] | HazardBlock LOCKER_WALL walls; 10 FROSTED_CRATE stacks 2 high at x -3 and 3; hooks | L/HazardMaps.java:41-42 | Fixed | Cold hazard |
| RETURN_AIR (WHOLE) [R] | Return grilles: 3x3 panels of IRON_BARS at x -5 or 5 on alternating walls, black concrete behind | L/ServiceHazards.java:40-52 | Fixed | The hazard draws and blows through them |
| LONG_HALLWAY, HOTEL_HALLWAY (DRESSED) [T] | Rows of locked room doors with plaques | L/LabyrinthPlace.java:988-995; L/LabyrinthLoops.java:259 | Fixed | The doors are DoorSpecs (LabyrinthData.LOCKED), so labyrinth doors |

### 1g. Yards, the hotel grounds and the camp

| Place (Made) | Furniture and fittings | Builder refs | Fixed / random | Block entity or script attached |
|---|---|---|---|---|
| EXPLORER_CAMP (DRESSED) [R] | Lit campfire; 6 carpet bedrolls at (-3..-1,0,-10) and (1..3,0,-6); crafting table (-4,0,-7); cauldron (4,0,-7); cache barrel | L/LabyrinthCampsite.java:61-82; L/SceneCraft.java:1076; L/VignetteArchitecture.java:48 | Fixed | Cache is shared and finite (6 bread and more), not refilled on revisits |
| HOTEL_GROUNDS (WHOLE) [R] | Groundskeeper's open shed: WALNUT_DESK (-23,0,-23) with tools on it, rope coil (-19,0,-19); terrace benches 6 SPRUCE_STAIRS (x -9..-7 and 7..9, z -5); staff spruce door in the facade; pet-cemetery SPRUCE_FENCE_GATE (0,0,-57); hedge maze | L/HotelRooms.java:461-495, 511, 538 | Fixed | not read (the maze holds the Hotel's master key: comment at 457-458) |
| YARD_SURVEY, YARD_FLOOD, YARD_SURVEY_DEEP (WHOLE) [T] | OAK_FENCE_GATE at (gate,0,-25) with a YardBlock GATE_LATCH beside it; FLOOD_GRATE (-2,1,-7) | L/YardFields.java:29, 111-112, 142, 173-176 | Fixed | The latch opens the gate by hand |
| YARD_STOCK (WHOLE) [T] | Stock gates with posts (`GATES`), pen gates at (-6,0,-20) and (-6,0,-24) | L/YardStock.java:78-87 | Fixed | Gates are the yard's puzzle; block type not read |
| YARD_STORM_FIELD (WHOLE) [T] | Shed barrel and cauldron; GATE_LATCH used as a switch | L/YardStorm.java:116, 151 | Fixed | not read |
| YARD_LONG_DRIVE, YARD_PORCH_TURN, YARD_JOISTS (WHOLE) [T] | A garage door at (-8,0,-19) that goes up; a porch back door that somebody shuts; one cauldron | L/YardCrossings.java:25-35, 105, 186 | Fixed | Scripted crossings |
| YARD_DITCH, YARD_CLOTHESLINE, YARD_DITCH_FLOOD (WHOLE) [T] | Two concrete PIPE_LIP fittings | L/YardConnectors.java:61-67 | Fixed | not read |
| YARD_WINDBREAK (WHOLE) [T] | A loose ROOF_SHEET; Truant fittings | L/YardWind.java:129-134 | Fixed | not read |
| YARD_TURNAROUND, YARD_REUNION (WHOLE) [T] | Dark-oak doors drawn at the DoorSpec positions | L/YardRooms.java:170 | Fixed | Labyrinth doors |

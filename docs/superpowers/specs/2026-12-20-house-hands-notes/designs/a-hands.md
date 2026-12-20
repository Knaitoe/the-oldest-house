# House Hands (A), designed from the reader's hands

Design for piece A of the House verbs work: the House's own hand mechanics made ordinary across the House's own halls and
rooms, and stopped dead at every story's door. Angle of this design: what a reader does and feels, minute to minute.
Read-only work against the repository at commit `e56393ec2` (two commits landed while this was written, see section 10);
nothing was built or run. Paths: `L/` = `src/main/java/io/github/knaitoe/theoldesthouse/labyrinth/`, `H/` = `.../house/`,
`C/` = `.../client/`, `G/` = `.../gametest/`. Evidence marks: **[read]** = I read that code myself; **[map]** = taken from
one of the research maps and not re-read. Words: "reader" = player; "story" = vignette; "strip" = the sixteen blocks behind a
place's entry door that every arrival overwrites.

---

## 1. The idea in ten lines

1. **The House answers an empty hand.** One rule for every verb, already half true (the dispatcher takes only an empty main
   hand, `H/HouseSitting.java:137-139` [read]; Holloway asks for empty hands, `L/HollowayHalls.java:61` [read]).
2. After this a reader's hands can do six things in the House's own halls, the manor and the calm rooms: **drag, push, turn and
   set upright** what is loose; **open** drawers, lids and cupboards and take or read what is in them; **get under** a table;
   **get into or behind** a cupboard, a hooded chair, a niche or a low run; work a **door** (listen, knock, a crack, a hand
   that holds it, a piece that props it); and be **loud or quiet** on purpose.
3. One grammar for all of it: a plain hand does the obvious thing (pull, open, sit); a crouched hand does the careful thing
   (push low, turn high, crawl under, take, crack). Nothing new to learn per hall.
4. **Dense is a number.** In every furnished hall kind, a reader walking from the door they came in by to any way on passes
   within four blocks of something that moves and something that opens or takes a body. Plain domestic halls carry 4 to 7
   hand things, stone halls 3 or 4, dark halls none on purpose. A test counts them (section 8).
5. It feels dense because the same verbs work in **44 places and the manor** instead of four homes behind three halls (one
   home a world, sealed for ten passes [map]), and because the first of them work in the first room a reader ever stands in.
6. **Everything a hand touches becomes a witness.** A dragged chair, an open drawer, a propped door are shared, lasting
   marks. The House's existing unwatched changes are taught to answer them: it puts one thing back, shuts one drawer, tips
   the chair you propped a door with. That is what a second try is for.
7. **Noise is the price of hands.** Every loud verb goes to one record per place; the two men who walk the corridors hear it,
   and so do friends through a wall. Crouching is how a hand is quiet.
8. **Cover is physical.** A shut cupboard door and the hood of a porter's chair truly block the line a corridor walker sees
   along; a table does not, and A never pretends it does. That leaves B's "one table hides you, once" as something more.
9. **The line** is two questions asked at every click and every tick: is this the House's own ground (`HouseGround`, landed in
   `a73fdf0c9`), and does this hall's ruling list name this verb (`HouseHands.ruling`, new). Neither is ever true inside a
   story, a story's strip, a copy or a private room.
10. No tutorial place and almost no text: four once-only lines in the whole feature, each said at the first hand that earns
    it; everything else is taught by a found state (a chair left pulled out, a drawer left open, a cupboard ajar) and by the
    House answering.

---

## 2. The line

### 2.1 The outer line (exists) and the inner line (new)

The outer line landed while this was being written and this design builds on it, not beside it:

| Call | Meaning | Where |
|---|---|---|
| `HouseGround.own(place)` | `Kind.GRAY`, not one of `ANNEXES` (HOTEL_GROUNDS, HOTEL_HALLWAY, FEET_UP_LATER, SPEAK_UP), not `SceneInstances.copyable`, carved (`slot()>=0`, `room()!=null`) | `L/HouseGround.java:33-40` [read] |
| `HouseGround.at(level,pos)` | the House's own place at a position **in this dimension**, else null (stories, copies, private rooms, the manor, anywhere else) | `:43-50` [read] |
| `HouseGround.vestibule(level,place,pos)` | inside the strip behind this place's door (`LabyrinthPlaces.localVestibule()`, local x -7..7, y -1..7, z 1..17) | `:57-61` [read] |
| `HouseGround.manor(level,pos)` | inside the manor's domestic volume, interior dimension only | `:64-68` [read] |
| `HouseGround.stands(p)` | alive, not a spectator, on own ground or in the manor, not taken by the finale | `:79-83` [read] |

`own` is right for "is this the House's" and too wide for hands: it holds 149 places (153 gray less the four annexes),
among them puzzle rooms whose puzzle *is* a dragged chair or a wedge, loops that put every block back each lap, hazard maps
and Johnny's own places. So A adds one table inside it.

```java
// L/HouseHands.java (new)
public enum Verb { MOVE, OPEN, UNDER, COVER, CRAWL, DOOR, NOISE }

/** Which of the House's hand verbs each of its own places takes. A place not named here takes none. */
static final Map<LabyrinthPlace, EnumSet<Verb>> RULING;   // built once from the eight lists below
public static EnumSet<Verb> ruling(@Nullable LabyrinthPlace place);   // empty for null and for anything unlisted
static final EnumSet<Verb> MANOR = EnumSet.of(Verb.MOVE, Verb.DOOR, Verb.NOISE);

/** The one question every verb asks, at every click and on every tick that keeps a verb alive. */
public static boolean may(ServerPlayer p, BlockPos target, Verb v) {
    if (!HouseGround.stands(p) || LabyrinthDoors.isBusy(p)) return false;
    var level = p.serverLevel();
    var here = HouseGround.at(level, p.blockPosition());
    var there = HouseGround.at(level, target);
    if (here != there) return false;                                   // a hand never reaches across a line, either way
    if (here == null)                                                  // not a place: the manor or nothing
        return MANOR.contains(v) && HouseGround.manor(level, p.blockPosition()) && HouseGround.manor(level, target);
    return ruling(here).contains(v)
        && !HouseGround.vestibule(level, here, target)                 // a copy the next arrival overwrites
        && !HouseGround.vestibule(level, here, p.blockPosition());
}
```

The eight lists are explicit, one constant per family of taxonomy.md section 7, never `isGray()` and never
`!isVignette()` (both are the wrong question, as `HouseGround`'s own comment says):

| List | Places | Verbs |
|---|---|---|
| `FIRST` (A) | JUNCTION, STRAIGHT_HALL, BENT_HALL, CROSS_HALL | all seven |
| `PLAIN` (B) | ALCOVE_HALL, OFFSET_HALL, SERVICE_LANDING, JOGGED_HALL, FORKED_HALL, PILLAR_HALL, ZIGZAG_HALL, VAULTED_HALL, CRUMBLED_HALL | all seven |
| `STONE` (C) | STONE_GALLERY, STONE_CROSSING, STONE_DESCENT, STONE_ARCADE, STONE_BEND, STONE_LANDING | MOVE, OPEN, COVER, CRAWL, DOOR, NOISE |
| `THEMED` (D) | LAUNDRY_HALL, STACKS_HALL: MOVE, OPEN, DOOR, NOISE. BEDROOM_HALL, ATRIUM_HALL, CISTERN_HALL: DOOR, NOISE | as given |
| `VARIANT` (E1, indoors) | PARALLEL_PASSAGE: MOVE, DOOR, NOISE. BACK_STAIR: OPEN, COVER, DOOR, NOISE. DIVIDING_WALL: CRAWL, DOOR, NOISE. CROSSED_GALLERIES, THREE_VAULTS, LOW_LINTELS: OPEN, COVER, DOOR, NOISE | as given |
| `DARK` (F) | the five places `DarkHalls.isDark` names | DOOR, NOISE |
| `CALM` (K) | QUIET_ROOM, QUIET_READING, QUIET_BOOTROOM, QUIET_SUNROOM, QUIET_SPARE, EXPLORER_CAMP, FAMILIAR_KITCHEN | MOVE, OPEN, DOOR, NOISE |
| `TRACE` (L) | DUST_HALL, STONE_DUST | MOVE, DOOR, NOISE |

That is 44 places and the manor. Everything else on the House's own ground (mazes, loops, the six scripted halls, every
hazard and trial, the 27 puzzle rooms, Johnny's ten places, the Sphinx's four, the yard) keeps an empty ruling and its own
controller. The two outdoor hallway variants (BEHIND_GARAGES, ORCHARD_ROWS) are own ground and unlisted.

### 2.2 Why a story cannot be entered with a working House verb

- **The door is a cut, and the cut happens at the click.** The reader is shifted into the destination's slot in the same tick
  they click, before they step in (`L/LabyrinthDoors.java:428-495` [read]). From that tick `HouseGround.at` answers for the
  destination. A story's strip is the story's ("dressed as the hall the reader left, and it is still the story's",
  `L/HouseGround.java:27-28`; asserted at `G/HouseGroundTests.java:61` [read]).
- **Every verb re-asks.** No verb caches a yes. Click verbs call `may` in the click. The three verbs that last longer than a
  click (a crack held open, a body in cover, a prop being read by the Growl) call `may` on each of their ticks and end the
  moment it is false. A reader who walks through a door with a cupboard crack "held" behind them has let go of it by rule.
- **No state crosses.** The only per-reader state A keeps in memory is cover (`HandCover`) and held cracks (`HandDoors`);
  both are dropped when `HouseGround.stands(p)` turns false, on death, logout and dimension change. A uses no forced pose
  at all (tables, runs and cupboards are entered by the vanilla "does not fit" rule, as the table and the duct are today,
  `L/DomesticChairs.java:52-63`, `L/DomesticDuct.java:74-83` [read]), so nothing of the House's is live on a body at a
  story's door (the risk named in crawl.md section 11, item 4).
- **The strip is dead to hands in every place**, House or story. The cut copies whatever stands within sixteen blocks of the
  door a reader leaves by into the next place's strip (`copyVestibule`, `L/LabyrinthDoors.java:1036-1077` [read]), so a
  chair dragged near a door stands a second time in a story's strip. That copy is a picture: `may` is false on it whichever
  side it is on. The reverse is also closed: a hall's strip can be dressed as the last sixteen blocks of a *story* a reader
  just left, so story furniture can stand in a House strip, and no House verb touches it there either.
- **Block type is never the gate.** `HouseholdFurnitureBlock` pieces stand in about twenty stories [map]; a verb keyed on the
  block would leak into all of them. The new pieces are a House-only block as hygiene (section 4.3), but the gate is ground.
- **Nothing reaches in by sound or sight.** `HouseNoise.make` records only for the maker's own place and only that place's
  walker hears it (this also repairs the unscoped `HallWalkers.heard`, `L/HallWalkers.java:120-127` [read], which today can
  turn a walker toward a noise twenty-four blocks under his feet in the next slot [map]). Cover is asked only by the
  corridor walkers, who exist only in ordinary corridors (`L/HallWalkers.java:134-144` [read]).

### 2.3 How the line is proven for all 273 places and the private rooms

1. **Exists:** `noStoryIsTheHousesOwnGroundPlaceByPlace` walks every `LabyrinthPlace` and holds that own ground is never a
   story, a copy, an annex or an uncarved place (`G/HouseGroundTests.java:26-48` [read]).
2. **New, by table:** `everyPlaceHasAHandRulingAndOnlyTheHousesHallsHaveOne` walks all 273 values and compares
   `HouseHands.ruling(place)` with a table frozen in the test source, one row per place. It fails on a place with no row, so
   a place added later cannot get verbs, or miss them, by accident. It also asserts, for every non-empty ruling:
   `HouseGround.own(place)`, not `PuzzleRooms.is`, not `LabyrinthPacing.physicalTrial/anomaly/loop`, not
   `HallwayVariants.hazard`, interior dimension. Count asserted: 44.
3. **New, by hand:** `noHandWorksAnywhereOffTheRuling` puts the same kit (a cane chair, a formica table, a drawer piece, a
   hall cupboard, a hinged door) five blocks inside the base of every place, in the dimension the place stands in, stands a
   reader beside it and drives every gesture of section 3 through the server's own click path
   (`p.gameMode.useItemOn`, as `G/DomesticLivesTests.java:78-79` does [map]). For the 229 places with an empty ruling it
   asserts that no block changed, no saved state changed, no message was sent and no noise was recorded. The gate is by
   position, so the places need not be carved for this.
4. **New, the strip:** `noHandWorksInTheStripBehindAnyDoor` repeats that with the kit at local (0,0,3) of every place,
   House or story.
5. **New, the rest:** `noHandWorksInAPrivateRoomACopyOrBetween` does the same in each of the seven Read rooms (found through
   `HouseReadSites`), in a per-reader scene copy (`SceneInstances.bases`), in the room between rooms and in the manor's
   impossible hallway.
6. **New, end to end:** `aChairDraggedToAStorysDoorIsOnlyAPictureBeyondIt` drags a chair to a door dealt to GOATMAN, goes
   through with `LabyrinthDoors.use`, and holds that in the strip the copy does not answer, the reader has no cover record
   and no crack, and `HouseNoise.last` is null for the story.

---

## 3. The verbs, one by one

Rules common to all: empty main hand; within four blocks (`distanceToSqr<=16`, as `L/DomesticChairs.java:38-39` [read]);
`HouseHands.may` true; nobody is ever moved or shut in to make room (`Occupancy`, [map]). A refused gesture costs nothing
and says one short line on the action bar in the House's ordinary voice (`PuzzleRooms.say`, `L/PuzzleRooms.java:179`).

For each verb: would a reader try it untold, does the House answer, is the answer worth a second try.

### 3.1 Move furniture: pull, push, turn, set upright

| Reader | Hand lands | Result |
|---|---|---|
| standing | on a seat, at or below the seat | sits (unchanged, `HouseSitting.sit`) |
| standing | above the seat, or any side of a piece with no seat | **pull** one cell toward the reader |
| crouched | low (below 7/16 of the block) | **push** one cell away |
| crouched | higher | **turn** a quarter clockwise, same cell |
| either | on a piece lying on its side | **set it upright** in its cell |

This is `DomesticChairs`' mapping exactly (`L/DomesticChairs.java:36-100` [read]), kept because it is already the House's,
and extended to the loose chair of the trace rooms, which today has no push (`TraceRooms.chair`, `L/TraceRooms.java:209-236`).

- **What is loose** (`HandFurniture.loose(state)`): cane chair, kitchen stool, the two armchairs and the free formica table
  (today's five kinds); the trace rooms' chair; the laundry hall's stool and the stacks' library step (`OrdinaryHallBlock`
  STOOL and STEP, `L/OrdinaryHallBlock.java:30-31` [read]); the new hall chair, step stool, blanket chest, gateleg table and
  porter's chair; the stone drum. **Heavy**: tables, armchairs, chest, porter's chair, drum.
- **Rules that stop a move** (the home rules, made place-wide): nobody seated on it, nobody alive in its cell or the cell it
  goes to, air above, a sturdy floor, the destination clear. New: the destination is inside the place's room, outside the
  strip, not a reserved cell (the cell in front of a cupboard door, the mouth of a low run, a scripted seat such as the
  kitchen's visitors' chairs), and `HandFurniture.keepsWays` holds.
- **`keepsWays`** replaces the home-only `route` (`L/DomesticChairs.java:117-140`): after the move, every door front of the
  place and every reader standing in the place must still be joined to one another over walkable cells two high, with every
  loose piece counted as a wall. One bounded flood fill over the room's floor, run only for a move that passed everything
  else. No arrangement two readers can make closes a way (the delivery passage's test of the same promise is the pattern,
  `everyArrangementTwoReadersCanMakeLeavesAWayOut` [map]).
- **One exception on purpose:** the cell directly in front of a door is a legal destination (that is a prop, 3.4), as long
  as the cell behind it stays reachable so someone can always pull the piece away again.
- **Set upright.** `DomesticDisturbances` tips one piece on some arrivals and leaves a `DomesticFittingBlock`
  TOPPLED_CHAIR or TOPPLED_TABLE that answers nothing (`usable()` does not list them, `L/DomesticFittingBlock.java:28`
  [read]). A hand on it now stands it back up as the piece it was. This is the cheapest "the House did something, your hand
  can answer" in the whole design.
- **Told:** the first time a reader's hand moves a piece, once, for good: *"It drags. Crouch, and a low hand pushes it; a
  hand on its back turns it."* (replaces the three-sentence `HINT`, `L/DomesticChairs.java:17`). Refusals as today:
  "Something's in the way." / "There's no room to move it that way."; new: "Someone needs that way out."
- **Seen and heard:** the slide the homes already draw (`FurnitureSlidePayload`), with `C/FurnitureSlideClient.java:70-71`
  [map] widened to the new blocks; wood on wood as today; stone on stone for the drum. Pull and push make noise (3.5). A
  turn makes none. A crouched push of a light piece is soft.
- **Two readers:** the piece is one shared block. Clicks are taken in order; a body in the way stops a move, the mover's own
  body included; a sitter's chair cannot be pulled from under them; nobody owns a piece, the last move stands. A six-tick
  rest per piece keeps two hands in one tick from skipping it two cells under one drawn slide.
- **Try it untold?** Yes: the first contact is a miss. A reader goes to sit, catches the back, and the chair comes to them
  with a scrape. **Answer?** At once, in motion and sound. **Second try?** Yes, because of what moving is *for*: reach a
  high shelf (3.2), prop a door (3.4), make cover (3.3), make a noise somewhere on purpose (3.5), and find it changed later
  (section 5).

### 3.2 Open and search

| Reader | Hand lands | Result |
|---|---|---|
| standing or crouched | a shut drawer, lid or cupboard door | it opens, and stays open for everyone |
| standing | an open one | it shuts |
| crouched | an open one with something in it | the reader takes or reads their own copy |
| any | the top of a tall piece, standing less than .42 above its floor | "Your fingers brush the paper on top. You need something to stand on." (today's line, `L/DomesticSearch.java` [read]) |

- **What opens:** the drawer pieces that stand in the House today and answer nothing: `HouseholdFurnitureBlock`
  CHEST_OF_DRAWERS, BEDSIDE_TABLE, WALNUT_DESK, READING_DESK (no use method, no open state, [map]: JUNCTION alone has four,
  at (4,0,-3), (-3,0,-12), (-2,0,-12), (-1,0,-12)); the new console, blanket chest and linen cupboard; a stone hall's loose
  flag. The homes' pieces keep `DomesticSearch` unchanged (their own table of contents and their own store).
- **Which drawer:** by the height of the hit, upper or lower half, as `DomesticSearch` and the Zampano cabinet already do.
- **Open is a shared, visible state** (a block state: the drawer stands out, the lid stands up). **What is in it is each
  reader's own.** This is the pattern the code already has twice ("which drawer stands open is the one thing the readers
  share; each reader pulls their own copy", `L/ZampanoDrawers.java:24-30` [map]; "the House keeps a copy for everyone who
  looks", `L/DomesticSearch.java:86` [read]).
- **What is found, without a new corpus:** about one drawer in three holds paper, bound per reader from the House's existing
  correspondence catalogue with the drawer as its surface (`HouseCorrespondence.bind` [map]) and from the eight unused
  household scraps of `MarginaliaTexts.interlude`, two of which are about drawers [map]. An empty drawer says nothing: it is
  seen to be empty. Hall furniture holds no keepsakes; those stay the homes' (section 10, question 2).
- **Stepping aside:** the pieces that already answer a hand keep doing so first: the manor's luggage drawer and hall stand
  (`HouseKeeping.use`), a desk for a reader carrying hallway papers (`ExpeditionInquiry.use`), mailboxes, quiet-room caches,
  the laundry baskets and the stacks' table (`OrdinaryHallBlock`, `:61-67` [read]). Vanilla barrels and chests stay vanilla.
- **Told:** nothing for opening. On the first thing found, today's line: "Nobody would miss it. Crouch, and it is yours."
- **Noise:** a drawer is soft; a chest lid or a cupboard door opened standing is light; opened crouched, soft.
- **Two readers:** one opens, the other sees it open; each takes their own; either can shut it. Nothing is ever used up by
  the first reader through.
- **Untold?** Yes; a drawer is the first thing anyone clicks. **Answer?** Today, nothing at all on 4 pieces in the hub;
  after this, a drawer that visibly opens. **Second try?** One in three pays in the House's own writing, the high shelf
  needs a stool dragged to it (two verbs in one small problem), and an open drawer is a mark the House may shut.

### 3.3 Get under, in or behind

**Under a table (UNDER).** Crouched, hand on the table below its top, standing in the cell beside that edge: the reader is
put under it lying down, and vanilla keeps them low until they crawl clear (today's rule, `L/DomesticChairs.java:52-63`
[read], with its checks: on the ground, the cell free of bodies, a sturdy floor, the box fits). Tables that take a body:
the formica table and the new gateleg table. The chess table, the desks and the coffee table do not (legs or height, [map]).
A table with someone under it cannot be moved. One body to a table.
- What it gives in A: a way through where a table stands in a gap, a floor's-eye view of a hall, one find in some halls
  (paper taped under the top, read from below), and feet that carry no sound.
- **What it does not give: concealment.** A corridor walker sees eye to eye, and the tabletop stops that line only inside
  about 1.3 blocks [map, derived]. A makes no rule to pretend otherwise. This is the seam for B's `HID_UNDER`
  (`L/HouseAbilities.java`, ability "One table in the House's halls hides them as the hides did" [read]): section 6.5.
- Told once, the first time a crouched hand lands on such a table: *"There is room under it for someone crouched at its
  edge."*

**Into a cupboard (COVER).** A linen cupboard is a real space one cell wide and two high, cut into the hall wall, with a
House-only door. It works like any door, so nobody needs telling: a plain hand opens it, the reader steps in, a plain hand
pulls it to. From inside, crouched and facing the door, a hand holds it a crack open to look out (3.4).
- Shut, the door is a full panel: a walker's line of sight is truly blocked, by the game's own ray. No hidden flag.
- One body to a cupboard. The door never shuts on a body in the doorway (`Occupancy.traps`), has no lock, and the cell in
  front of it can never take a piece (reserved), so nobody is shut in.
- A friend can open it on you. Holloway can too, under one rule (section 5).

**Behind a hood (COVER).** A porter's chair is a hall chair with a hood, built to keep a draft off whoever sat by the door.
It is two high and closed at the back and sides. Sit in it, or stand behind it: from behind and beside, nobody sees in.
It is heavy and it turns (crouched, high hand), so a reader chooses which way it hides.

**In a niche (COVER, stone).** A recess one cell deep in a stone wall, no door. Out of every line along the hall; in plain
sight of anyone who walks past it.

**Through a low run (CRAWL).** The duct of two homes (`L/DomesticDuct.java` [read]) made a hall fitting: a hatch low in a
wall, a run one block high through the fabric behind it, a hatch at the far end. First hand opens the hatch; crouched hand
on the lip, standing in the cell outside it, puts the reader in. In stone the same thing is a culvert with an iron grate.
No walker fits (they do not path, and stop at the first collision, `Truant.walkClear` [map]).

- **Two readers:** one body per table, per cupboard and per entry cell of a run; two readers meeting inside a run pass
  through one another as players do. Cover is the reader's own: a friend standing in view never gives away a reader in a
  cupboard, and a friend who opens the cupboard does.
- **Untold?** The cupboard yes (it is a door). The table, once shown by a found state or the line. **Answer?** The body goes
  down, the view changes, the door shuts with you inside. **Second try?** Yes where there is someone to be unseen by
  (section 5), and for the run as a way round.

### 3.4 Doors: listen, look through, hold, block

The House has two kinds of door and the hand has to respect the difference.

**Dealt doors** (every way on and back). The hall-side block is never opened; behind it is the House's fabric, and the
door that swings is the far one after the cut (`docs/HALL_WALKERS_0_4_820.md` [read]).
- **Listen and knock: as they are** (`L/DoorSounds.java` [read]). New: a knock made on House ground is a light noise (3.5).
- **Look through: not offered, on purpose.** There is nothing behind the block to see, the far place is somewhere else, and
  before a reader arrives it is empty of anything worth seeing because walkers and visits are rolled on arrival [map]. What
  a shut door can honestly tell is already told: the light, floor and sound that come under a story's door
  (`L/LabyrinthDoorLeaks.java:37-49` [read], `docs/DOOR_BLEEDS_0_4_576.md`), and listening. See section 10.
- **Hold: already done by the House.** A door leads where its first reader went for as long as they are beyond it
  (`GroupCrossings.held`, `L/GroupCrossings.java:160-175` [read]). No hand verb is added; holding a door for a friend
  should not be a chore.
- **Block: a piece in front of it.** A loose piece standing in the cell in front of a dealt door **props** it. A propped
  door does not open from the hall ("The chair is in the way."), and its route cannot be changed by the Growl; when the
  Growl tries, the prop is found on its side and the route has held that once (section 5). Pull the piece away and it is a
  door again. This is a second, weaker, visible wedge; the one real wedge each reader ever gets is unchanged
  (`L/Wedges.java` [read]).

**Real doors** (space on both sides): the manor's five ordinary interior doors (`H/HouseInteriors.java:573-578` [read]; the
study door is left alone because it becomes the way to the room between rooms, and the front and back doors because they
are crossings [map]), the two doors of PARALLEL_PASSAGE's partition, and every hall cupboard.
- **A crack:** crouched, within about 1.8 blocks, facing it, empty hand: the door stands a crack open for as long as the
  reader stays so, and shuts softly when they stop. This is the fire doors' peek, gesture for gesture
  (`FireDoors.facing`, `L/FireDoors.java:116-122` [read]). The door's collision stays shut. On a cupboard door the crack is
  a block state (AJAR, as `FireDoorBlock` has); on a vanilla manor door it is drawn turned a few degrees by the swing
  renderer the front and back doors already use (`docs/HOUSE_DOOR_SWING.md` [read]) while the block stays shut.
- **Hold:** the hand that makes the crack is the hold. A plain click by anyone opens the door fully and ends it: "a held
  door is theirs only while it is held", the fire doors' rule.
- **Prop:** a loose piece in the cell on either side of a real door keeps it as it stands, open or shut, against the House
  (the manor's unwatched door shift, section 5). It never holds a door against a reader's hand.
- **Told** once, the first time a reader stands two seconds within reach of a shut real door: *"Crouch close to a shut door
  with an empty hand, and it gives you a crack."* And once, the first time a piece comes to rest against any door: *"It
  will hold the door as it is."*
- **Two readers:** a crack has one holder; a second reader crouching at the same door from the other side sees it already
  ajar and holds nothing. A prop is a block: anyone can pull it away.
- **Untold?** Listening, knocking and opening, yes. The crack, after the listening line has taught crouching at doors
  ("Crouch against the wood and you would hear more.", today). **Answer?** The door moves. **Second try?** From inside a
  cupboard with someone in the hall, every time.

### 3.5 Make or avoid noise

Not a gesture: a cost on the others, so that hands have weight.

| Loudness | Reach | Made by |
|---|---|---|
| HEAVY | 24 | pulling or pushing a heavy piece; a chest lid dropped; a hatch or grate opened |
| LIGHT | 14 | pulling or pushing a light piece standing; a knock on a door; a cupboard door worked standing; setting a piece upright |
| SOFT | 6 | a crouched push of a light piece; a drawer; a cupboard door worked crouched |
| none | | a turn; a crack; getting under a table; sitting |

- Reaches 24 and 14 are today's (`L/HallWalkers.java:120-127` [read]). SOFT is new.
- **Quiet is crouching**, which the House already means: a crouched reader's steps are not carried to friends through
  walls (`L/HouseCarry.java:42` [read]), and a crouched reader is not followed in ROOM_ABOVE [map]. A adds: a body lying
  under a table or in a run is as quiet as a crouched one (today it is not, because the test asks the water flag, [map]).
- **Told:** nothing, ever. Holloway teaches it in his own words the first time he comes to a scrape: "Furniture. Nobody
  lives in there to move it." (`L/HollowayHallTexts.java:17` [map]).
- **Two readers:** the record keeps who made the noise. A friend's scrape is carried to readers behind a wall or door the
  way footsteps are. A walker who can see the maker does not count it as a noise (today's rule), whoever else is in view.
- **Untold?** It is not tried; it is found out. **Second try?** Yes: it is the one verb that lets a reader, or two readers
  working together, put a walker where they want him.

### 3.6 What was cut as a chore

Carrying furniture between halls; a "hide" key; searching every book; locks and keys; a hand verb to hold a way on for a
friend; barricades against walkers (they do not path, so a barricade is theatre); a peek through dealt doors.

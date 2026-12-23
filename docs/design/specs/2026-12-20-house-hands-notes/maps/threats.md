# Threats in the House's own places (Kind.GRAY places and the manor)

Research map for the "House verbs" work (A: the hand verbs made dense across the House; B: vignettes bleeding out as mechanics).
Scope of this map: everything that can come at, follow, watch or harm a reader in the House's own places, that is `Kind.GRAY`
places and the manor. What happens inside vignettes is out of scope, except where something from a vignette follows a reader
back into the House (a bleed-out) or where House code can reach into a vignette (a possible bleed-in, section 8).

**Status of the evidence.** Read-only source reading. No build, test or game was run (another job owns the build), so nothing
below is an observed runtime behaviour: every statement is what the code or its own comment says. Where I infer instead of
read, the sentence says "inferred". What I did not read is listed in section 9.

**The tree was moving.** Another job was editing the repository while this was written. Line numbers are as the files stood
at about 15:30 UTC on 2026-12-20: at 15:27 I compared about three hundred of the line references below against the files
(a string expected at each cited line) and corrected the few that had moved. The only Java files modified after 14:30 UTC
are the ones listed in section 2.6; the threat controllers themselves (`HallWalkers`, `HollowayHalls`, `HouseCarry`,
`DomesticChairs`, `FireDoors`, `Truant`, `MotherOfStrays`) were last modified at 13:54 UTC or earlier.

**Path convention.** Every Java path is relative to `src/main/java/io/github/knaitoe/theoldesthouse/`
(so `labyrinth/HallWalkers.java:120` means `src/main/java/io/github/knaitoe/theoldesthouse/labyrinth/HallWalkers.java`, line 120).
Docs are `docs/...` from the repository root. 20 ticks are one second.

**Hook letters** used in every section:
(a) a noise such as dragged furniture; (b) a reader hidden under or behind furniture; (c) a door held or wedged shut;
(d) a door opened a crack to look through.

---

## 1. Orientation in one screen

- The House has **no vanilla monsters** and almost no pathfinding enemies. Its threats are scripted people (Johnny "the Truant",
  Holloway), one debt collector (the Mother of Strays), three "something unseen moves through this room" hazards
  (FIRE_DOORS, RAINWARD_FENCE, QUIET_HALL), one overhead listener (ROOM_ABOVE), the Sphinx, timed environmental hazards, and a
  large amount of pure atmosphere (sounds, glimpses, things changed while nobody looks).
- **Perception today is almost only "distance + vanilla line of sight to the reader's eyes"**, and several chasers do not use
  perception at all: they read the reader's position directly (the Mother's lurk ring, Johnny's COVER and FOLLOW, the fire
  doors' pursuer, the quiet hall's sweep). So hiding cannot matter until those reads are replaced; the exact lines are in section 6.
- **Hearing exists in exactly one chain**, added in 0.4.824: `DomesticChairs`/`DomesticSearch` -> `HouseCarry.scrape` ->
  `HallWalkers.heard` -> Holloway on patrol and Johnny in plain FOLLOW walk toward the sound and stand facing it (section 3).
  It ends there: nobody searches, nothing happens on arrival.
- **Doors**: a dealt door is a per-reader portal, and no threat ever goes through one. Leaving a place always ends a corridor
  meeting; only the Mother's follower "follows", by being re-placed near the reader. A door already works **against a
  threat** in one place only, FIRE_DOORS (peek, hold, wedge, chair barricade against the pursuer). Elsewhere it is Johnny who
  uses doors against the reader: his hand in a doorway, his heavy door, the shed he locks (section 2.4).
- Three existing precedents are close to the planned verbs and should be the models: ROOM_ABOVE (crouching and knocking change
  an unseen listener), RAINWARD_FENCE (a shaken line lures the thing, the lee of a windbreak is safe), FIRE_DOORS (crack,
  hold, wedge, barricade). Section 7 lists them with lines.

---

## 2. Ground rules every threat shares

### 2.1 What cannot be in the House

| Fact | Where |
|---|---|
| Vanilla non-MISC mobs joining inside the labyrinth stack or the finale architecture in the interior dimension are cancelled unless tagged `ALLOWED_TAG` | `labyrinth/LabyrinthSpawnRules.java:32-55`, `shouldBlock` `:74-89` |
| Vanilla monsters are also cancelled inside the manor's domestic volume and the impossible hallway | `labyrinth/LabyrinthSpawnRules.java:62-68` (`insideTheHouse`) |
| The only users of `ALLOWED_TAG` are the Undertow of The Last Crossing, a vignette | `labyrinth/LastCrossingDay.java:286`, `labyrinth/LastCrossingNight.java:304`, `labyrinth/LastCrossingNightTwo.java:525`, `labyrinth/LastCrossingNightThree.java:283` |
| The interior dimension type sets `monster_spawn_light_level: 0` and `monster_spawn_block_light_limit: 0` | `src/main/resources/data/the_oldest_house/dimension_type/house_interior.json` |
| The only class in `labyrinth/` or `house/` that matches `implements Enemy`, `extends Zombie` or `extends Monster` is `Undertow` (vignette). `LabyrinthSpawnRules.allowInLabyrinth` (`:103-106`) has no caller in `labyrinth/` or `house/` that I found | `labyrinth/Undertow.java` (by grep) |

Consequence: the first half of `HouseCarry.scrape` ("a hostile already hunting this reader can investigate",
`labyrinth/HouseCarry.java:25-28`, an `Enemy` with `getTarget()==mover` and real `getNavigation().moveTo`) has nothing to act on
in the House as shipped. It is the only piece of "an enemy pathfinds to a noise" code in the project, and it is dead here.

### 2.2 How anything perceives a reader today

| Primitive | What it is | Used by (examples) |
|---|---|---|
| Vanilla `LivingEntity.hasLineOfSight` | eye to eye, blocked by block collision shapes, no cone, no light, no crouch | `labyrinth/HallWalkers.java:123` (heard), `:241` (Johnny "met"), `labyrinth/HollowayHalls.java:38` (Holloway sees), `labyrinth/Truant.java:203` |
| `HallWalkers.sight(level, from, to)` | point to point clip, `ClipContext.Block.COLLIDER` | `labyrinth/HallWalkers.java:428-430`; corners `:415-418`, caught `:392` |
| `HouseWatchers.isWatched` / `sees` | "is any reader looking at this point": range 48, about a 75 degree cone, anything nearer than 1.5 blocks counts, `ClipContext.Block.VISUAL`; spectators and sleepers ignored | `house/HouseWatchers.java:21-64`; every "only where nobody is looking" rule (`labyrinth/HallWalkers.java:212`, `labyrinth/MotherOfStrays.java:956-960`, `:1009-1011`, `labyrinth/GrowlChanges.java:135`) |
| Plain distance, or one coordinate | no sight at all | Mother's reclaim (`labyrinth/MotherOfStrays.java:783`), fire doors' pursuer (`labyrinth/FireDoors.java:308`, z only), quiet hall sweep (`labyrinth/HazardVariety.java:171`, z only), Johnny's COVER (`labyrinth/HallWalkers.java:349-350`) and FOLLOW (`:373`) |
| Reader's own state | crouch, stillness, hands, what they look at | `labyrinth/RoomAbove.java:93-98` and `:142` (crouch, stillness), `labyrinth/HollowayHalls.java:61` (empty hands), `labyrinth/Truant.java:735-736` (looking back stops the shove), `labyrinth/HouseCarry.java:42` (a crouched reader's steps are not carried to other readers) |
| Light | only the Mother: her lurk spot needs block light at most 4 (2 at high corruption) | `labyrinth/MotherOfStrays.java:1007` |
| Sound | `HallWalkers.heard` (new); QUIET_HALL's sculk sensors; RAINWARD_FENCE's shaken line; ROOM_ABOVE's knock | section 3 and section 7 |

There is **no stored "hidden" state anywhere**. Crawling under a table sets the vanilla pose once
(`labyrinth/DomesticChairs.java:52-63`: `p.setPose(Pose.SWIMMING)` and a teleport into the table's cell; comment `:53`
"Vanilla keeps the reader low until they crawl clear"). Nothing reads that pose for perception.

**Does lying under the table hide a reader from line of sight as coded? Mostly not (inferred from geometry, not tested).**
The formica table's shape is a slab from 14/16 to 16/16 of the block plus four thin legs
(`house/HouseholdFurnitureBlock.java:59`; `getShape` `:80`, and I found no separate collision shape). `hasLineOfSight` goes
eye to eye. A lying player's eye is 0.4 above the floor in vanilla; a standing body's is about 1.6. From a standing eye d
blocks away horizontally, the ray crosses the slab's edge (0.5 from the centre) at height 0.4 + 1.22 * 0.5 / d, which is under
the slab's underside (0.875) as soon as d is more than about 1.3 blocks. So only somebody standing right at the table is
blocked by the top; from across the room the "hidden" reader is in plain line of sight. A hide verb therefore needs its own
predicate; it cannot lean on `hasLineOfSight`. (The armchairs' and other pieces' shapes were not read.)

### 2.3 How anything moves

| Mover | How | Where |
|---|---|---|
| `LiteraryActor` bodies (Johnny, Holloway, kitchen visitors, glimpsed occupants, stair company, the quiet hall's silhouette) | scripted: `Truant.walk` is a straight `moveTo` step; `Truant.walkClear` tries the straight step, then the x part, then the z part, and refuses any step whose bounding box collides. **Not pathfinding.** He stops against a wall or a piece of furniture and stands there. Where nobody watches he is simply placed (`a.moveTo`) | `labyrinth/Truant.java:246-251`, `:257-265`; placed unseen `labyrinth/HallWalkers.java:384` |
| Corridor walkers | `setNoGravity(true)`, `setInvulnerable(true)`; one body per man | `labyrinth/HallWalkers.java:151` |
| `MotherEntity` | a `PathfinderMob`, speed .14, only goal `LookAtPlayerGoal` 48; teleported between lurk spots; **real navigation only for the reclaim approach** | `labyrinth/MotherEntity.java:48-50`; `labyrinth/MotherOfStrays.java:928-933`, `:952` |
| FIRE_DOORS pursuer | no body: an integer z in the room tag, one block every 7 ticks | `labyrinth/FireDoors.java:294-309` |
| RAINWARD_FENCE thing | no body: a cell that moves during gusts, breadth-first round boards | `labyrinth/RainwardFence.java:221-254` |
| QUIET_HALL sweep | a `noPhysics` silhouette moving .1 block per tick along z | `labyrinth/HazardVariety.java:167-169` |
| `MinotaurEntity` | `registerGoals(){}` is empty; scripted charge in the finale fight, scripted shy walk when loose | `labyrinth/MinotaurEntity.java:56`; `labyrinth/MinotaurLoose.java:56-106` |

**Furniture cannot be used as a barricade today.** Movable pieces stay inside their home's rectangle and a move is refused if
it would close either entrance square or disconnect walkable squares (`labyrinth/DomesticChairs.java:78-80`, `route` `:117-140`:
"Removing a walkable square must leave all its neighbors connected ... keep its two entrance squares clear"). Because
`walkClear` refuses collisions, a walker would be stopped by a chair in a one-wide passage, but the route guard prevents
building that.

### 2.4 Doors: three different things

| Kind of door | Behaviour | Where | What it means for (c) and (d) |
|---|---|---|---|
| **Dealt doors** (every place's ways on and back) | a per-reader portal: `LabyrinthDoors.use` takes each reader to their own dealt place. No NPC ever uses one. Checks on the way: `DoorSounds.used` `:127`, `HouseReadSites.door` `:128`, `HallWalkers.blocks` `:130`, `YardReturns.mayReturn` `:131`, `HazardVariety.blocksDoor` `:132`, `PuzzleRooms.holds` `:133`, `HideAndClap.isLocked` `:148` | `labyrinth/LabyrinthDoors.java:101-115` (`onRightClickBlock`), `:122-...` (`use`) | Going through one always escapes a corridor walker (he is discarded once no reader is left and nobody watches, `labyrinth/HallWalkers.java:233`). Holding one shut against a threat means nothing until some threat can come through one. A crack cannot show "what is beyond" by geometry: beyond is another place, dealt per reader |
| **Real swing doors inside one place** | FIRE_DOORS' six double doors; Johnny's heavy door on a closer in TRUANT_DOOR; the shed door in TRUANT_SHED; the manor's doors | `labyrinth/FireDoors.java:44`; `labyrinth/Truant.java:297-339`; `labyrinth/TruantYard.java:142-152`; `house/HouseDoorSwing.java` (doc only read) | The only doors a threat and a reader are on two sides of. FIRE_DOORS already has crack, hold, wedge, barricade |
| **Residents' locked doors** | never open; knocking gets a reply after 24 ticks; Pell's cane taps behind one | `labyrinth/DoorSounds.java:179-199`, `:188`, `:230-232`; `labyrinth/PellAfterlife.java:89-101` | atmosphere; knock and try are already verbs here |

The four homes in the plain halls have **an opening, not a door** (`labyrinth/DomesticLives.java:20` `Home(... BlockPos opening ...)`,
two cells wide `:159`, `:200`; I found no `DoorBlock` in `DomesticLives.java`). So between a walker in the corridor and a reader in
a home there is no door to hold today.

`Wedges` holds a door **open** (it pins a route), never shut: one wedge per reader, only in non-vignette plain, quiet and puzzle
places and the kitchen (`labyrinth/Wedges.java:77-79` `holdsIn`), and its only "shut" effect is on **other readers**, who cannot
come in by a wedged entry ("The door gives an inch and stops against something on the other side.", `labyrinth/Wedges.java:165-182`).
A wedged route also survives the Growl's unwitnessed route changes (`labyrinth/GrowlChanges.java:119`).

### 2.5 Depth, gates and scope words

- Return depth per reader: `LabyrinthData.returnDepth(uuid)`. Named depths: STORY 6, STRANGE 8, STONE 9, DEEP 12, ABYSS 16,
  TRIAL_ONLY 20, STAIRCASE 24 (`labyrinth/LabyrinthPacing.java:9-20`).
- "Ordinary" corridor = `LabyrinthPacing.ordinary(place)` (`labyrinth/LabyrinthPacing.java:23-29`): the plain hallway kinds,
  stone halls, dark halls, the dust hall and `OrdinaryHalls`. "Quiet" = quiet rooms and the explorer camp (`:30-32`).
  "Physical trial" = the hazard halls (`:43`).
- Johnny's multiplayer gate: nothing hostile while anyone under twenty passes is in the place with him
  (`labyrinth/Truant.java:632` `gated`; `veteran` `:626`).
- Scope words used below: **per reader** (state keyed by uuid, private effects), **shared room** (one state for whoever is in
  the place, usually the hazard room tag `HallwayHazards.STATE` keyed by the place's base), **one in the world** (one body or one
  clock for the whole server).

### 2.6 What the parallel work had already put in the tree (seen at 15:30 UTC, not there when I started)

| New or changed | What it is | Bearing on this map |
|---|---|---|
| `labyrinth/HouseGround.java` (84 lines, new) | "the one line that rule is kept on": `own(place)` = `Kind.GRAY`, not one of four **annexes** the dealer calls gray that belong to a story (HOTEL_GROUNDS, HOTEL_HALLWAY, FEET_UP_LATER, SPEAK_UP, `:33-34`), not a reader's private copy, carved (`:37-40`); `at(level,pos)` by position **and dimension** (`:43-50`); `manor` (`:64-68`); `hall(p)` (`:71-73`); `stands(p)` = alive, not watching, on own ground or in the manor, not taken by the finale (`:79-83`). Its comment: "'Is not a vignette' and 'is gray' are both the wrong question" (`:23`) | "Kind.GRAY" in this map's title is therefore slightly too wide: those four places are a story's. None of the threats mapped here lives in them, and none of them is an `ordinary` corridor (`labyrinth/LabyrinthPacing.java:23-29`), so the walkers cannot be dealt there. **No threat controller calls `HouseGround` yet** (its only callers are its tests and `HouseAbilities`) |
| `labyrinth/HouseAbilities.java` (171 lines, new) | abilities earned by a deed in a story and spent once in the House: `HELD_DOOR` (Goatman: "One door in the House held the same way", "... I held a door the same way against what was coming up behind me. It stopped.", `:48-50`) and `HID_UNDER` (the elk carcasses: "One table in the House's halls hides them as the hides did", "... got under a table ..., and was not found there either.", `:51-53`). `ready` = holds and `HouseGround.stands` (`:129`); `spend` (`:132-146`) | **Nothing spends them yet**: outside tests the only callers are `labyrinth/WitnessAccount.java:281` (`ended`) and `labyrinth/AccountAfterwards.java:36` (`coda`). Where they would bite, by this map: HELD_DOOR on the one thing that comes up behind a reader through doors, the FIRE_DOORS pursuer (`labyrinth/FireDoors.java:276-285` grip, `:302-305` hold); HID_UNDER needs something that finds, and today only the lines in section 6(b) read where a reader is |
| `docs/HOUSE_HANDS_0_4_824.md` | named in both class comments | did not exist when I looked |
| `gametest/HallWalkerTests.java` | changed at 15:28 UTC: the hearing test gained a comment and its own batch | test line numbers in section 3 are the new ones |
| `labyrinth/GoatmanStalking.java`, `gametest/GoatmanTests.java` | changed at 14:54 and 14:49 UTC | inside the Goatman vignette (the trailer circuit); out of scope, not re-read beyond its first 150 lines |

---

## 3. Hearing as it works today (0.4.824), and what else ought to hear

### 3.1 The chain

1. **A hand moves furniture.** `house/HouseSitting.java:137-153` (`onRightClick`; main hand must be empty `:138-139`) dispatches
   `ServiceCut.handle || DomesticSearch.handle || DomesticChairs.handle` (`:140-142`).
   - `labyrinth/DomesticChairs.java:88`: `if(!turn)HouseCarry.scrape(p,to,table||...endsWith("ARMCHAIR"))`. Dragging or pushing a
     chair, stool, armchair or the students' table scrapes; **turning a chair does not**. Tables and armchairs are "heavy".
   - `labyrinth/DomesticSearch.java:71`: pushing the students' bookcase aside calls `HouseCarry.scrape(p,at,true)` (heavy).
   - These are the only two callers of `scrape`.
2. **`HouseCarry.scrape(mover,pos,heavy)`** (`labyrinth/HouseCarry.java:22-32`): the dead `Enemy` branch (`:25-28`, radius 10 heavy
   / 6 light), then `HallWalkers.heard(l,mover,pos,heavy);` (`:30`), then the scrape sound for everybody nearby (`:31`).
3. **`HallWalkers.heard(level, mover, pos, heavy)`** (`labyrinth/HallWalkers.java:120-127`):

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

   Every corridor walk (`WALKS`, at most one Johnny and one Holloway in the world, `:71`, `:90-93`) that is not leaving, is
   within 14 blocks (24 if heavy) of the furniture, and **cannot see the mover**, records the spot and the time on its `Walk`
   (`noise`, `noiseAt`, `noiseSaid`, `:82`). A chair moved in his sight is not a noise (test:
   `gametest/HallWalkerTests.java:139`). `listening(w,now)` forgets it after `NOISE_FOR=200` ticks (`:115`, `:129`).
   `noise(place)` exposes it (`:128`).
4. **Holloway on patrol** (`labyrinth/HollowayHalls.java:65-71`): while he has seen nobody (`:41`), a live noise replaces his
   door-to-door round:

   ```java
   if(HallWalkers.listening(w,now)){
       // He leaves the door he was counting and comes as near the sound as the corridor lets him, and stands facing it.
       a.gesture(0);Truant.walkClear(a,w.noise,HallWalkers.WALK*1.2);Truant.face(a,w.noise.add(0,1,0));
       if(!w.noiseSaid){w.noiseSaid=true;a.say(HollowayHallTexts.SCRAPE);}
       return;
   }
   ```

   He says once "Furniture. Nobody lives in there to move it." (`labyrinth/HollowayHallTexts.java:17`). Speed .108 block per tick.
5. **Johnny in FOLLOW** (`labyrinth/HallWalkers.java:361-375`), only when the corridor gave him no corner to lurk behind:
   `if(listening(w,now)){Truant.walkClear(a,w.noise,WALK*1.1);Truant.face(a,w.noise);return;}` (`:372`). Otherwise he keeps
   within 7 blocks of the reader (`:373`).
6. Tests: `gametest/HallWalkerTests.java:129-155` (`hollowayLeavesHisDoorsForFurnitureDraggedOutOfSight`, batch
   `hall_walkers_hearing`: seen = not heard `:139`; boxed in behind stone = heard `:146`; he comes toward it or faces it
   `:149-150`; 60 blocks away is not heard `:151`). These numbers are as of 15:28 UTC; the file was being edited (section 2.6).

### 3.2 What it does not do (gaps, each with its line)

| # | Gap | Where |
|---|---|---|
| 1 | Nothing happens when he gets there. He "comes as near the sound as the corridor lets him, and stands facing it" for 200 ticks, then goes back to what he was doing. No search, no reaction to a reader under the table | `labyrinth/HollowayHalls.java:67-70`; `labyrinth/HallWalkers.java:372` |
| 2 | He usually cannot get into the room the noise came from: `walkClear` is a greedy straight step with an axis slide, and the home is behind the hall wall with one two-wide opening | `labyrinth/Truant.java:257-265`; `labyrinth/DomesticLives.java:20`, `:159`. The data to route him exists: `DomesticLives.approach(home)` (hall-side square, `:41-44`) and `Home.opening` (`:25-28`) |
| 3 | Johnny with a corner ignores noise: `lurk` returns before the noise check | `labyrinth/HallWalkers.java:365` (return) vs `:372` |
| 4 | Johnny in HELP, DOORWAY and COVER never looks at `w.noise` | `labyrinth/HallWalkers.java:275-286`, `:316-323`, `:347-359` |
| 5 | Holloway ignores noise once he has seen anyone in that corridor (`watching!=null`) | `labyrinth/HollowayHalls.java:41` |
| 6 | "Cannot see the mover" is the only filter. A second reader standing in his sight does not make him ignore a chair moved by a hidden first reader, and the walker's own `lead` is not considered | `labyrinth/HallWalkers.java:123` |
| 7 | One noise per walk, last wins, no owner: `w.noise` does not remember who made it | `labyrinth/HallWalkers.java:82`, `:124` |
| 8 | Not scoped to a place: every walk in the world is tested by 3D distance only. Slots are 24 apart vertically (`labyrinth/LabyrinthPlaces.java:25`), which equals the heavy reach, so a walker standing exactly above or below a dragged table in the next slot of the same column passes the `>` test and would turn to a point 24 blocks under his feet (inferred; the columns are 96 apart, `:37`, so horizontal neighbours are out of reach) | `labyrinth/HallWalkers.java:122-123` |
| 9 | Sources exist only inside the four domestic homes, of which a world gets one, and a second one in another hall one time in four | `labyrinth/DomesticLives.java:24-35`; movable kinds `labyrinth/DomesticChairs.java:19-24`; only in `DomesticLives.HOMES` `:47-49` |
| 10 | Other loud things do not call `scrape` or `heard`: a drawer (`labyrinth/DomesticSearch.java:100`), the delivery passage's cages (`labyrinth/DeliveryPassage.java:204-205`), a fire door banging (`labyrinth/FireDoors.java:181-185`), a knock on a door (`labyrinth/DoorSounds.java:171-199`), a knock on the ceiling (`labyrinth/RoomAbove.java:188-195`), opening the duct hatch (`labyrinth/DomesticDuct.java:71`), a reader's own footsteps (`labyrinth/HouseCarry.java:37-46`, which only carries them to other readers) | as cited |
| 11 | The only listeners are the two corridor walkers. Nothing else in the House has an ear | section 3.3 |

### 3.3 What else in the House ought to hear, and where it would be wired

Ordered by how much it would change play. "Wire at" is the line where the listener decides what to do next, so a noise can be
consulted there. None of these exists today.

| Listener | Why it should hear | Wire at |
|---|---|---|
| **Johnny behind a corner** (corridor FOLLOW with `lurk`) | he is the one actually watching a reader; a noise elsewhere is the obvious way to pull him off his corner or bring his head out | `labyrinth/HallWalkers.java:365` (before the `lurk` return) and `lurk` `:380-401` (the "caught" test `:392`) |
| **Johnny in COVER and DOORWAY** | COVER walks at `lead.position()` whatever he can see (`:349`); a noise could be where he goes instead when he has lost sight. DOORWAY stands still at the door (`:319-321`) | `labyrinth/HallWalkers.java:347-359`, `:316-323` |
| **Holloway after he has seen someone** | a thief ("Looted") is held at aim (`:45-47`); a scrape behind him should turn the crossbow | `labyrinth/HollowayHalls.java:41-59` |
| **Johnny in his own ten places** | he has a full scene clock there and already moves only when unobserved; nothing in `Truant.tick` consults sound | `labyrinth/Truant.java:172-220` (tick; unobserved move `:176`; place switch `:210-215`), `lamp` `:415-474` (peek `:422-428`), `shove` case 0 `:722-728` (waiting behind the reader) |
| **The Mother's follower** | she is the House's one real stalker and she chooses where to stand every 50 to 200 ticks from the reader's exact position | `labyrinth/MotherOfStrays.java:939-953` (lurk choice; `NEXT_LURK` could be shortened by a noise), `lurkSpot` `:992-1022` (ring is centred on `player.position()` `:998`), approach `:928-933` |
| **The Mother's ambient visit** | she stands unseen for 900 ticks and is taken home; a noise could turn her head or end the visit | `labyrinth/LabyrinthEncounters.java:88-90` (placed for 900 ticks), `:140-156` (taken home) |
| **FIRE_DOORS' pursuer** | already a "from behind" chaser with doors; a bang or scrape could make it pause to listen or hurry | `labyrinth/FireDoors.java:299-307` (pace and hold) |
| **QUIET_HALL** | the hall whose whole mechanic is noise: at six counted noises the sweep starts. House verbs used there should count | `labyrinth/HazardVariety.java:165-166` (`noise>=6`) |
| **ROOM_ABOVE's occupant** | it already answers a knock on the ceiling and follows an upright reader | `labyrinth/RoomAbove.java:188-195` (`knock`, the existing API a noise can call), `step` `:89-110` |
| **RAINWARD_FENCE's thing** | already lured by a shaken line | `labyrinth/RainwardFence.java:132-134` (`shake` sets the `Lure`), `target` `:213-219` |
| **Glimpsed occupants of the homes** | the per-reader figure with its back to the hall stands in the very rooms where furniture is dragged | `labyrinth/DomesticGlimpses.java:77-84` (its end conditions), `actorTick` `:95-100` |
| **People at the kitchen table** | benign, but they are people in a room: they should look up | `labyrinth/KitchenVisitors.java:248` (`tick`) |
| **A reader listening at a door** | `DoorSounds` only carries room ambience kinds (`:48-70`, `:79-117`); there is no carry for a walker, the Mother or dragged furniture beyond a door | `labyrinth/DoorSounds.java:119-122` (`heard`), `listen` `:260-279` |
| **Other readers through walls and doors** | their footsteps already carry (`labyrinth/HouseCarry.java:37-78`, within 8 blocks, crouching is silent `:42`); a scrape only plays as a world sound at its position (`:31`) | `labyrinth/HouseCarry.java:33-36` (`send`), `:37-78` |
| **The Minotaur loose** | it shies from a reader within 7 blocks; a noise could make it shy too. Harmless either way | `labyrinth/MinotaurLoose.java:89-94` |
| **The dark halls' echo** | footsteps behind the reader and a late door slam, per reader; an answer to the reader's own noise fits | `labyrinth/DarkHalls.java:232-239` (`echo`) |
| **The manor** | no bodies, but two "the House answers" paths exist: the answering knock (`house/HomeKnocking.java:88-103`) and the queued unwitnessed change (`labyrinth/GrowlChanges.java:59-64` `request(player)`, an existing public entry that queues one change for that reader's current place or the manor) | as cited |

Two structural points for whoever generalises `heard`:

- The noise lives on the `Walk` (`labyrinth/HallWalkers.java:82`), so it exists only while a corridor walker exists. The Mother,
  the fire doors, the quiet hall and a peeking reader would need a **per-place "last noise" record** that outlives any one
  listener (who made it, where, when, how loud). `HallWalkers.noise(place)` (`:128`) is the nearest existing read API.
- `heard` should be scoped to the mover's place (gap 8) before more listeners are added; `LabyrinthPlaces.placeAt(origin,pos)`
  (`labyrinth/LabyrinthPlaces.java:252`) is how every other controller does it (for example `labyrinth/HallWalkers.java:215`).

---

## 4. Threat by threat

Each entry: where, when, how it perceives, how it moves, what it does, what the reader can already do, scope, and hooks (a)-(d).

### 4.1 Johnny (the Truant) walking a plain corridor

Source: `labyrinth/HallWalkers.java` (463 lines), `docs/HALL_WALKERS_0_4_820.md`, tests `gametest/HallWalkerTests.java`.

| | |
|---|---|
| **Where** | any `LabyrinthPacing.ordinary` corridor in the interior dimension (`labyrinth/HallWalkers.java:135`). Put in at the farthest clear cell at least 8 blocks from the reader that nobody is looking at (`hidden` `:203-211`, `SPAWN_FAR=8` `:65`) |
| **When** | return depth 3 or more (`TRUANT_FROM` `:62`). About one arrival in five and never on the arrival straight after a walker (`CHANCE=5,GAP=1` `:64`, roll `:139`). Only if that corridor has no walker (`:137`) and he is free: not walking another corridor, not with somebody in one of his own places, not at the kitchen table (`free` `:92-95`). Lives at most 2400 ticks (`LIFE` `:64`, `:232`); discarded as soon as no reader is in the place and nobody watches him (`:233`) |
| **Which turn** | `truantTurn` `:172-179`: HELP unless the arriving reader is "collecting" (twenty passes noted at an earlier meeting, `labyrinth/Truant.java:628`) and nobody under twenty is in the corridor (`:175`). After he has harmed them: 70% HELP, 30% FOLLOW (`:177`). Otherwise 40% HELP, 30% FOLLOW, 15% DOORWAY, 15% COVER (`:178`). HELP and DOORWAY fall back to FOLLOW when the reader has no way-on door (`:162-164`) |
| **Perceives** | "Met" when a reader within 12 blocks has line of sight to him (`:241`). FOLLOW: stops when the lead reader looks at him (`HouseWatchers.sees`, `:365`). Lurk: counts ticks the reader looks at his leaned-out head (`:390`); "caught" when the reader is within 3 blocks of his corner or has a clear line to the corner cell (`:392`). **COVER and plain FOLLOW use no perception: they walk at `lead.position()`** (`:349`, `:373`). Noise: section 3 |
| **Moves** | `Truant.walkClear` at .09 (HELP, DOORWAY), .108 (COVER), .099 (FOLLOW), .117 to a corner while watched (`:385`); simply placed when neither he nor the spot is watched (`:384`) |
| **Does** | **HELP** (`:275-286`): walks to the reader's way on, holds his lamp up, and opens the door for whoever comes right up to it facing it (`opens` `:292-307`, `LabyrinthDoors.use(p,w.door)` `:300`). **DOORWAY** (`:316-323`, `blocks` `:332-345`): stands in the doorway of the way on, "Not yet."; the first try of that door throws the reader back (horizontal .7, up .25, `:339-340`) and records a harm (`:338`); the second try he gives way (`:337`); answering one of his questions makes him stand aside (`:322`). **COVER** (`:347-359`): walks up to the lead; within 2.2 blocks BLINDNESS for 80 ticks and SLOWNESS amplifier 3 for 40 ticks, harm recorded (`:350-353`; constants `labyrinth/Truant.java:61-92`), then he goes (`:358`); gives up after 900 ticks (`:354`). **FOLLOW** (`:361-375`): keeps within 7 blocks behind; looked at, he freezes in a peek, speaks after 30 looked ticks, leaves after 90 (`:366-368`) or after 1800 ticks (`:374`). **Lurk** (`:380-401`): leans out from up to three corners in turn, leering (`:387-398`). **No damage in any mode** |
| **Reader can already** | look at him (ends FOLLOW and each peek); walk up on his corner (`:392-394`); try the door a second time (`:336-337`); answer him (`:322`); hit him (`labyrinth/Truant.java:604-620` flinch and `WITHDRAW=200`, then `HallWalkers.struck` `:432` and he leaves); leave by any door (`:233`); come with a reader under twenty passes (`:175`) |
| **Scope** | one body in the world (`walking` `:90`), seen by every reader in that corridor; aimed at the `lead`, the reader whose arrival rolled him (`Walk.lead` `:74`, `lead()` `:257`); per-reader `pushes` and `seen` (`:77`); harm goes into the target's own record (`labyrinth/Truant.java:670`) |

Hooks:
- (a) `heard` `:120-127`; FOLLOW `:372` (live); lurk `:365` and `:380-401`; COVER `:349`; DOORWAY `:319-321`; HELP `:279`.
- (b) "met" `:241`; COVER's target `:349-350` and FOLLOW's `:373` (both read the reader's true position: the two lines to change
  if a hidden reader is to be lost); lurk "caught" `:392`; `corner` `:407-423` (it tests the reader's eye against two heights of
  the cell with `sight`, so furniture collision shapes already count as cover **for him**); `heard`'s "cannot see the mover" `:123`.
- (c) `blocks` `:332-345`, called from `labyrinth/LabyrinthDoors.java:130`, is his only door rule (he holds a door against the
  reader, not the other way round). `opens` `:292-307` is where a wedged or held door would meet him opening it for someone.
  `step` `:233` is where he could instead be made to "come through after" a reader; nothing does that now.
- (d) He does not exist until a reader arrives (`onArrive` `:134-144`, `come` `:146-170`). A crack opened from the place before
  would show an empty corridor unless the roll is made at the peek and kept for that reader's arrival. Where he is, once he
  exists, is readable: `corner(place)` `:112`, `poke(place)` `:426`, `noise(place)` `:128`, and `walker(level,place)` as the tests
  use it (`gametest/HallWalkerTests.java:136`).

### 4.2 Holloway walking a plain corridor

Source: `labyrinth/HollowayHalls.java` (150 lines); body and roll in `labyrinth/HallWalkers.java`.

| | |
|---|---|
| **Where / when** | the same corridors and the same one-in-five roll; return depth 12 or more (`HOLLOWAY_FROM=DEEP_DEPTH`, `labyrinth/HallWalkers.java:62`). Free only if he was not killed at his camp (`"ActorDead"`), is not at the kitchen table, and no reader is inside his camp vignette (`:96-98`; rechecked every tick, `stillFree` `:252-256`, `:232`). A stranger body in kitchen clothes with a crossbow (`:59`, `:153`), mode PATROL (`:158`) |
| **Perceives** | a reader within 12 blocks who has line of sight to him is "seen" (`labyrinth/HollowayHalls.java:38`; `HOLLOWAY_SEES=12`, `labyrinth/HallWalkers.java:68`), and from then he faces the nearest seen reader (`:43`). Hands: both empty (`empty` `:61`). Distance 4 (`TOO_CLOSE`). Noise: only while he has seen nobody (`:41`, `:66-71`) |
| **Moves** | `walkClear` from door to door at .09, looks each door over for 50 ticks and counts aloud every 160 (`patrol` `:72-78`, `CHECK`, `COUNT_EVERY` `:30`); backs out without turning his back (`labyrinth/HallWalkers.java:261`, `:235`) |
| **Does** | greets once (`:39`, `greet` `:87-94`). A reader who looted his camp: he aims and leaves if they come within 4 blocks (`:45-47`). Empty hands shown for 40 ticks (`HANDS`): he tells them what is beyond their doors (`warn` `:96-105`; `warnings` `:107-119` reads `HallWalkers.danger` of the reader's dealt places `:110`, and says they are followed if they owe the Mother `:113`). Full hands within 4 blocks: "keep back" once, and he leaves 40 ticks later (`:52-54`). Everyone told: he backs out (`:58-59`). Struck: `struck` `:136-139`, and his `bolt` (`:141-149`) has `setBaseDamage(0)` and is aimed 1.4 wide. **He never damages anyone** |
| **Reader can already** | empty both hands, keep four blocks off, talk (`talk` `:128-134`), leave |
| **Scope** | one body in the world, shared by the readers in that corridor; per-reader `seen`, `warned`, `greeted`, `hands`, `pushes` (`labyrinth/HallWalkers.java:77`). How he treats a reader comes from that reader's own camp record (flags "Looted", "Run", "Escaped", "Honest0505" set in the HOLLOWAY_CAMP vignette, Kind MULTI_VISIT `labyrinth/LabyrinthPlace.java:196`): a bleed-out that already exists |

Hooks: (a) `patrol` `:66-71` (live), and `:41-59` for after he has seen someone. (b) `:38` (seen), `:61` (hands), `:49-55`.
(c) `doors(l,w)` `:80-82` and `patrol` `:72-77`: he walks the corridor's dealt doors and "looks each over"; a door a reader has
wedged or is holding is something he could remark on there, and nothing reads it now. (d) as Johnny: made on arrival;
`HallWalkers.front(l,door)` (`labyrinth/HallWalkers.java:188-191`) is the cell he stands in at a door, the natural thing to
see through a crack.

### 4.3 Johnny in his own ten places

Sources: `labyrinth/Truant.java` (1003 lines), `TruantPlaces.java`, `TruantService.java`, `TruantYard.java`,
`TruantHospitality.java`, `TruantSentence.java` (class doc only), `TruantBody.java`. `TruantTexts.java` was not read (lines only).

All ten are `Kind.GRAY` (`labyrinth/LabyrinthPlace.java`: TRUANT_DOOR `:537`, TRUANT_LEDGE `:541`, TRUANT_LAMP `:545`, TRUANT_CHALK
`:565`, TRUANT_KNOCK `:566`, TRUANT_LIFT `:567`, TRUANT_SHED `:584`, TRUANT_LANTERN `:585`, TRUANT_STOCK_GATE `:586`,
TRUANT_SENTENCE `:626`). Dealt from depth 6: under 9 only DOOR, LEDGE, LAMP, SHED, LANTERN, STOCK_GATE; under 12 all but
SENTENCE; then all (`labyrinth/TruantPlaces.java:31`; weights `:65-75`).

**When he turns.** One scene in the world. `choose` (`labyrinth/Truant.java:646-668`) runs as the place is come into. The target
is the reader past twenty passes with the longest history with him (`:649`). First such meeting: DOORWAY if it is the door
place, otherwise a CLAIM (`:655`). After he has harmed them: 70% HELP, 30% CLAIM (`:656`). Otherwise 40% HELP, 30% CLAIM,
30% the place's hostile form (`:657`, forms `:652`). The shove additionally needs `shoveDue` (`:636`, `:658`): someone he once
steadied on the crossing, after collection began, never within five meetings of the last. Hostile forms become a CLAIM when
anyone under twenty is present or the yard cannot collect (`:662`). A **CLAIM** is talk, not harm: "his papers first ...; then what he
claims ...; then the collector's question about a place they already told him of. They can correct him, tell him something new,
tell it again, say they already have, or set a limit." (`:885-890`, `claim` `:891`). On the ledge his HELP form is the opposite of the
shove: "while his hand is there a slip off the edge is caught" (`:349-352`).

| Place | Hostile form | What it does | What stops it | Code |
|---|---|---|---|---|
| TRUANT_DOOR | DOORWAY | hand in the doorway; the first struggle puts the target back and records a harm, the second he gives way. The heavy door shuts on its closer unless he holds it; a reader in the doorway is moved back | push twice; strike him | `labyrinth/Truant.java:678-700` (`:691-697`), `closer` `:297-314` (`:307-313`), `door` `:318-339` |
| TRUANT_LEDGE | SHOVE | waits out of the way; once the target is out on the ledge he walks up behind (stone steps every 12 ticks, one breath within 3 blocks) and pushes with both hands (`setDeltaMovement(-.8,.32,0)`) | look at him for 4 ticks (`TURN_BACK`), step off the ledge, a friend within 1.6 blocks of him, a reader under twenty | `:716-766` (start `:725`, stops `:731-736`, sounds `:742-743`), `push` `:774-781`; what the fall costs is the crossing's own (`ledge` `:353`, not read in detail) |
| TRUANT_LAMP | COVER | peeks from a corner until looked at for 20 ticks or approached within 2.5; with the target within 2.6 at the lamp he darkens it: BLINDNESS 80 ticks, SLOWNESS amplifier 6 for 40 ticks | strike him; not being at the lamp | `lamp` `:415-474` (`:422-428`, `:463`), `cover` `:789-811` (`:796`, `:804-805`), `release` `:818-824` |
| TRUANT_CHALK | ARROW | a chalk arrow turned to point at the sump | not following it | `labyrinth/TruantService.java:215` (`chalk`) |
| TRUANT_KNOCK | KNOCK | pipes knock and the vent scalds: 3 `hotFloor` damage every 10 ticks in the vent zone, for anyone standing in it | the reader can knock a pipe too | `labyrinth/TruantService.java:245` (`knock`), `:267-277` (`steam`), `use` `:177`, `:182-186`; cycle `:49` |
| TRUANT_LIFT | BRAKE | the car drops | throw the car brake | `labyrinth/TruantService.java:280` (`lift`), `use` `:188-192` |
| TRUANT_SHED (outside) | SHED | locks the target in the shed | the hatch, a crawl, is the second way out | `labyrinth/TruantYard.java:142`, `:148-152`; `YardCrawl.start` `:108` |
| TRUANT_LANTERN (outside) | SIGNAL | gives a false wind signal with the lantern | knowing the wind | `labyrinth/TruantYard.java:161-170` |
| TRUANT_STOCK_GATE (outside) | HERD | opens the gate on five inert cows that push readers | getting clear | `labyrinth/TruantYard.java:171-193` |
| TRUANT_SENTENCE | SENTENCE | the copying room; only when something is due in the reader's account (`labyrinth/Truant.java:660`) | anyone can read the page aloud | `labyrinth/TruantSentence.java` (class doc only) |
| (his coffee) | GRIP | reaches and holds: SLOWNESS amplifier 5 for 30 ticks | standing in his way stops the bread walk | `labyrinth/TruantHospitality.java:27-28`, `:177-184`, `:202-215` (`:211`), `:223`, `:232`. It is offered from inside the claim talk (`labyrinth/Truant.java:895`, `TruantHospitality.offer`) |

| | |
|---|---|
| **Perceives** | "saw him": a reader within 8 blocks with line of sight (`labyrinth/Truant.java:203`); `observed` (`:221-227`) gates his unseen moves (`:176`); `looking` = view dot at least .97 within 18 blocks, visual clip (`:404-409`); `lookingAt` = dot over .8 within 12 (`:709`) |
| **Moves** | scripted `walk`/`place`; changes place only when unobserved (`:176`, `:210-215`) |
| **Harm** | none directly except the vent steam; the rest are shoves, blindness, slowness, a locked door, pushed by cattle, a dropped car |
| **Reader can already** | strike him: `struck` `:604-620` flinches him, withdraws him for 200 ticks and cancels doorway, cover, shove and sentence; look at him; bring a friend; the place's own counter above |
| **Scope** | one in the world; one target per scene (`:664`); everybody in the place sees the same body; turns and harms are kept in the target's own record (`:665-667`, `:670`) |

Hooks: (a) `tick` `:172-220`; `lamp` `:418-429` and `:444-451`; `shove` case 0 `:722-728` (he waits out of sight: a noise is how
he could be drawn off, or how his steps `:742` could be given meaning); sound is already a verb in the service places
(`labyrinth/TruantService.java:177-192`). (b) `:203`, `:221-227`, `:404-409`, cover's "within 2.6 at the lamp" `:463`, shove's start
`:725` (position on the ledge only), turn back `:735-736`. (c) the heavy door, `closer` `:297-314` and `door` `:318-339`; the
doorway `:678-700`; the shed lock `labyrinth/TruantYard.java:142-152` (a door held shut **against the reader**: the reverse
case, already built). (d) the heavy door `:318-339`; the lamp corner `:422-428` is already "he looks round a corner at you".

### 4.4 The Mother of Strays

Sources: `labyrinth/MotherOfStrays.java` (1047 lines), `MotherCollection.java` (657), `MotherEntity.java` (124),
`LabyrinthEncounters.java` (157). Her den `MOTHER_DEN` is `Kind.RECURRING` (`labyrinth/LabyrinthPlace.java:122`), a vignette, so
**the debt follower is a bleed-out that already exists**, and the most dangerous thing a reader can meet in a plain corridor.

**(i) The debt follower**

| | |
|---|---|
| **When** | the reader holds a debt: they claimed an item in the den (`labyrinth/MotherCollection.java:377-398`, `debts.put` `:393`) and have not returned it (`:400-415`), traded (`:418-430`), traded a life (`:472-490`) or been reclaimed from (`:325-344`). Active while: debt, not in the den, not salved, not banished (`labyrinth/MotherOfStrays.java:776`), in the interior level, not a spectator (`:917`). **No depth condition and no place-kind condition** |
| **Clock** | **one shared `hungerTicks` for the server** (`labyrinth/MotherCollection.java:76`): it rises while any debtor is in the interior level (`labyrinth/MotherOfStrays.java:760-761`, `:765`; `advance` `labyrinth/MotherCollection.java:264-276`), falls when nobody owes (`:270`). Corruption = max(ransom, hungerTicks/3600, dogThreatTicks/900), 0 if salved or banished (`:256-261`) |
| **Stages** | lurking from the first second; at 3600 ticks a spoken warning, "I will not leave it lost. Bring it back while I can still ask." (`labyrinth/MotherOfStrays.java:778-781`); at 4200 and within 26 blocks she leaves cover and pathfinds to the reader (`:928-933`); at 4200 and within 5 blocks, **by distance alone, no line of sight**, `brutalReclamation` (`:783-785`) |
| **Perceives** | she does not. `lurkSpot` (`:992-1022`) samples rings round `player.position()` (`:998`) at distances that shrink with corruption (`lurkDistances` `:966-971`: 35/32/38/40, then 28/24/32, 20/16/24, 12/8/16). A spot must be in some labyrinth place (`:1000-1001`), have three air cells over a full block (`:1004-1006`), **block light at most 4, or 2 at corruption .66 and over** (`:1007`), be unwatched by every reader (`:1009-1011`); it scores higher with cover round it (`coverScore` `:974-984`) and when the reader's eye has no clear line to it (`:1012-1016`). While anyone watches her body she stands and looks back (`:934-938`, `watchedBody` `:956-960`) |
| **Moves** | teleported from spot to spot every 200 down to 50 ticks (`lurkInterval` `:962-964`, `:939-941`, `:952`); real navigation at speed 1.0 only for the reclaim approach (`:930`; her movement attribute is .14, `labyrinth/MotherEntity.java`). The approach branch (`:928`) comes before the watched check (`:934`), so at 4200 she walks even while watched |
| **Does** | `brutalReclamation` (`:810-845`): takes the claimed item, or another "meaningful" unclaimed item if the reader is not carrying it (`:821`); damage min(6, health - 1) (`:835-836`); food exhaustion 3 (`:837`); corruption back to 0; "There. That was kinder." |
| **Reader can already** | return or trade (ends the debt); salve; keep lights about (readers may place portable lights in GRAY places, `labyrinth/LabyrinthHazards.java:297-304`; she needs dark); look at her while she lurks; keep more than 26 blocks from her body. "A short room cannot fit her distance. She waits for space." (`:943`) |
| **In the manor** | inferred, not tested: she is never placed there, because a lurk spot must lie in a labyrinth place and the manor is not a slot (`placeAt`, `labyrinth/LabyrinthPlaces.java:252-262`). The clock still runs there, the manor being in the same interior level (`labyrinth/MotherOfStrays.java:760-761`) |
| **Scope** | one `MotherEntity` per debtor (`FOLLOWERS`, `:909-915`, `:947`), a real entity any reader can see, and any reader's look freezes her; the hunger clock and corruption are one for everybody |

Hooks: (a) the lurk choice `:939-953` and `lurkSpot` `:992-1022`. (b) reclaim by distance `:783`; navigation straight to the
reader `:928-933`; the ring centred on the reader `:998`; and `:1012-1016`, where she already prefers to be where the reader
cannot see, the mirror image of hiding. (c) nothing reads doors: `lurkSpot` takes any dark covered cell near the reader, on
either side of anything. Whether her navigation opens doors was not read. (d) `watchedBody` `:956-960`: a look through a crack
would be a look like any other, and freezes her.

**(ii) The ambient visit** (`labyrinth/LabyrinthEncounters.java:55-93`): return depth 8 or more, in `eligible` places only
(ordinary, quiet, and the three mazes, `:40-43`, all GRAY); 1 in 300 per arrival, 1 in 100 in a quiet room, 1 in 30 in an
ordinary corridor from depth 16, with gaps of 24000 and 6000 ticks (`:44-52`); never while anybody owes her (`:76`), is
in the den (`:79`), or she is banished or salved. The den's own keeper is put at a spot at least 8 blocks away that nobody
sees (`hiddenSpot` `:124-139`), stands for 900 ticks (`:88-90`), and is taken home unseen (`:140-156`). No harm. One in the
world. **Atmosphere.**

**(iii) Strays** (a cat or a wolf) from depth 4 (`:58`, `:63-73`), which can be fed (`feedStray` `:101-115`). Benign.

### 4.5 FIRE_DOORS: what comes from behind

Source: `labyrinth/FireDoors.java` (331 lines; class doc `:24-39`). `FIRE_DOORS` is `Kind.GRAY` (`labyrinth/LabyrinthPlace.java:780`).
This is the one place in the House where the planned door verbs already exist and already matter.

| | |
|---|---|
| **Where / when** | a long hall of six double doors at z -8, -16, -24, -32, -40, -48 (`DOORS` `:44`). The pursuer starts once any reader is through the third door (`:296`, `FIRST=2` `:48`). The hall is put back after 200 ticks empty (`AWAY`, `:229`). Creative and spectator readers are exempt from all hazard halls (`labyrinth/HallwayHazards.java:48`) |
| **Perceives** | nothing. It is a number: its z in the room tag (`FZ`) |
| **Moves** | one block toward the far end every 7 ticks (`PACE`, `:299`), with a heavy step sound each block (`:307`); it stops short of the last door (`:301`). **A door in its way that is not open holds it 80 ticks (`HOLD`), 160 with a chair against it (`CHAIR_HOLD`), pounding, and then it bangs the door open** (`:302-305`) |
| **Does** | reaches any reader whose z is at, or one block beyond, its own (`:308`; **x is not looked at**): `thrown` (`:311-327`) for min(6, health - 1) (`THROW`, `:314`; "three hearts and never the last"), carried through the next door ahead, every unbarricaded door behind shut and its wedge knocked out (`:318-323`) |
| **Reader can already** | open a door (20 ticks, `:167`); keep it open by standing by it; **wedge** it open with a wedge, an extinguisher or a stacking chair from the side bay (`:172-176`), kick a wedge loose (`:177-180`), bang it shut by hand (`:181-185`); **hold** a closing door with a grip budget of 60 ticks (`BRACE`, `:276-285`); **barricade** a shut door with a chair from the far side (`:150-157`); **peek**: crouched, empty-handed, facing a shut door opens it ajar for as long as the reader keeps facing it (`:158-161`, `facing` `:116-122`, `crack` `:112-115`, `:262-269`). A carried chair slows the reader (SLOWNESS amplifier 2, `:232-233`) |
| **Scope** | shared room: "All the hall's state is the hazard's room tag ..., shared by every reader in it" (`:37-38`) |

Hooks: (a) pace and hold `:299-307` (nothing listens; its own steps `:307` and pounding `:303` are the only sound in the loop).
(b) `:308`: because x is ignored, a reader standing in a side bay (`BAY_X=-3`, `:43`) is thrown exactly like one in the middle of
the hall. This is the line to change if a reader pressed into a bay, or behind an open door leaf, is to be passed by.
(c) exists: `:302-305`, `:150-157`, `:172-185`, `:276-285`. (d) exists: `:158-161`, `:262-269`; it shows the next stretch of hall,
and since the pursuer has no body there is nothing of it to see.

### 4.6 RAINWARD_FENCE: the heavy thing in the grass

Source: `labyrinth/RainwardFence.java` (285 lines; class doc `:31-45`). `Kind.GRAY` (`labyrinth/LabyrinthPlace.java:782`).

| | |
|---|---|
| **When** | weather cycles: calm 160 to 280 ticks, a 30 tick warning, an 80 tick gust (`:55`, `weather` `:186-208`) |
| **Perceives** | `target` (`:213-219`): **a shaken line first** (the `Lure`), otherwise the nearest reader standing in the open; nobody in the open, no target. `open` (`:70-73`) and `lee` (`:64-68`) decide who is sheltered |
| **Moves** | during a gust only, one cell every 3 ticks (`STEP`), breadth-first round the boards (`round` `:221-232`, `move` `:234-254`); it flattens grass, makes sounds and rattles any wire it brushes. No body |
| **Does** | within 1.3 blocks of a reader in the open, once per gust (`reach` `:256-264`): `knocked` (`:265-278`), min(4, health - 1) damage, the reader is put back at the last windbreak, SLOWNESS amplifier 3 for 40 ticks, "Something heavy comes out of the grass and you are down." The gust also pushes readers (`:151`) |
| **Reader can already** | stay in the lee of a windbreak (never reached); move only in the calms; **right-click a wire line to shake it** (`shaken` `:122-130`, `shake` `:132-134`), which sends the thing there first |
| **Scope** | shared room tag; reset after 200 ticks empty (`reset` `:280-284`) |

Hooks: (a) exists as `shake` `:132-134`: the model for "a noise draws it somewhere else". (b) exists as `lee`/`open` `:64-73`,
consulted in `target` `:213-219` and `reach` `:256-264`: the model for "hidden behind something, it does not find you".
(c), (d): no doors in the place.

### 4.7 QUIET_HALL: the sweep

Source: `labyrinth/HazardVariety.java:165-173` (`quiet`), `back` `:237`. `Kind.GRAY` (`labyrinth/LabyrinthPlace.java:275`).

| | |
|---|---|
| **When** | each vanilla sculk sensor of the hall that newly becomes ACTIVE counts one noise (`:165`); at six, the lamps go dark, a shriek sounds and a sweep starts (`:166`) |
| **Perceives** | sound only, through the vanilla sensors (so, by vanilla rules, not a sneaking reader's steps; inferred). The sweep itself tests only `z` (`:171`) |
| **Moves** | a `noPhysics`, invulnerable silhouette (scale .85) moved from z -41 toward the entry at .1 block per tick (`:167-169`), warden steps every 18 ticks (`:170`) |
| **Does** | any reader at or behind its z + 1 is put back at the start of the hall, once per sweep (`:171`, `back` `:237`); no damage. Ends at z -2 and the count resets (`:172`) |
| **Reader can already** | be quiet (the count resets after each sweep). Once a sweep starts it passes the whole hall from the far end to the entry and sends back each reader as it reaches them; nothing a reader does inside the hall stops it |
| **Scope** | shared room (noise count, sweep), per reader only for "already swept this time" (`:171`) |

Hooks: (a) `:165`: a House verb used here raises the count only if it emits a vanilla vibration near a sensor; `setBlock` with
client flags and `playSound`, which is what `DomesticChairs` does (`labyrinth/DomesticChairs.java:83-96`), do not (inferred from
vanilla, not tested). (b) `:171`: x and cover are ignored, like the fire doors. (c), (d): none.

### 4.8 ROOM_ABOVE: somebody overhead

Source: `labyrinth/RoomAbove.java` (224 lines). `Kind.GRAY` (`labyrinth/LabyrinthPlace.java:778`).

| | |
|---|---|
| **What** | an unseen occupant in the room above, **one per reader** (`OCCUPANTS` `:116`), only ever sounds and dust (`act` `:168-182`) and a crack in the ceiling after 40 ticks over the reader (`:177`, `:183-186`). Never a body, never damage |
| **Perceives** | the reader's position below, **whether they crouch** and whether they have stood still for 200 ticks (`update` `:128-145`, `p.isCrouching()` `:142`) |
| **Moves** | `step` (`:89-110`): follows an upright reader a few cells behind (`LEAD=3`, walk every 8 ticks, hurry every 4, `:43`); **a crouching reader is not followed and its steps wander** (`:93-98`); standing still draws it directly overhead (`:94`); a **knock** on the lath ceiling makes it pause 30 ticks and then come to the knock (`knock` `:188-195`, from `labyrinth/LathCeilingBlock.java:30`) |
| **Scope** | per reader |

Hooks: this is the existing model for (a) and (b). (a) `knock` `:188-195` is a ready entry for any noise made in the room.
(b) `step` `:93-98`, `update` `:142`. (c), (d): none.

### 4.9 The Sphinx

Source: `labyrinth/Sphinx.java` (469 lines; class doc `:31-49`). Her crossings are `Kind.GRAY` (SPHINX_VESTIBULE `:563`,
SPHINX_STAIR `:598`, SPHINX_SHELF `:600`, SPHINX_FIELD `:602` in `labyrinth/LabyrinthPlace.java`). "She never hurts anyone" (`:43`).
She acts only when a reader pulls a pin (`:238`): readers in the hall within 6 blocks are warned (`:395-396`), then swept back to
the corridor sill (`:397-403`), and she withdraws after 50 empty ticks (`:406`). Shared. Reader-provoked, harmless. A letter
flap low in the wall (`:162`, `:228`) is an existing look-through. No hooks worth adding for (a)-(d).

### 4.10 The Minotaur: a voice in the House, a body only at the foot of the stair

- **Which maze? None.** `MinotaurEntity` is not in FOLDED_MAZE, DEEP_MAZE, ABYSS_MAZE, UNWATCHED_MAZE or DARK_MAZE
  (`labyrinth/LabyrinthPlace.java:126`, `:133`, `:140`, `:276`, `:402`, all GRAY, none with a body in it). It is caged in the finale
  architecture at the foot of the Great Staircase. `registerGoals(){}` is empty (`labyrinth/MinotaurEntity.java:56`). It wakes
  only for the reader whose finale phase is FIGHT (`:120`, `:144`); its charge kills (`:157`) unless a raised shield faces it
  (`:156`, shield wear `:187-219`). That is the finale, not the House at large.
- **Loose** (`labyrinth/MinotaurLoose.java:56-106`): once out it "harms nobody"; it shies away from a reader within 7 blocks
  (`:89-94`, `SHY=7` `:35-36`). Atmosphere. Hook (a) would be `:89-94`.
- **The Growl** (`labyrinth/Growl.java`, class doc `:38-56`): its voice, per reader, only in the labyrinth, never in a vignette,
  not in calm places, from depth 8 (`:152-153`); also a wake in the manor's cellar (`:237`, `:252`, `:265`). Sound only.
- **Growl changes** (`labyrinth/GrowlChanges.java`): 30% of growls queue one unwitnessed change for that reader (`:17`, `:50-57`),
  in a GRAY non-quiet place or the manor (`placeFor` `:32-41`): one of that place's doors that led to an ordinary corridor re-dealt to another ordinary
  place (`changeRoute` `:108-129`; only a shut door nobody watches or stands within 4 blocks of, `:130-138`; **a wedged route
  holds**, `:119`), a light moved, a navigation mark changed (`:99-105`), or in the manor one of five house shifts (`:19-20`,
  `:89-94`). Per reader. Atmosphere, but note the door rule: a wedge already protects a route from it.

### 4.11 The dark halls, and the handprint from the Closing Hall

- `labyrinth/DarkHalls.java` (253 lines): DARK_LONG, DARK_FORK, DARK_MAZE, DARK_SPIRAL, DARK_EDGE are `Kind.GRAY`
  (`labyrinth/LabyrinthPlace.java:398-407`), dealt from depth 16 (`weight` `:65-73`). Per reader: one of the reader's own placed
  lights is taken (one time in three after two arrivals; it must be 10 or more blocks away and faced by nobody, and the
  reader must have at least two; `arrived` `:190-196`, `takeTorch` `:198-208`); footsteps five blocks behind while the reader
  moves, or a late door slam, heard by that reader only (`echo` `:232-239`); at the edge the reader is put back at the start,
  unhurt (`edge` `:241-246`). **Nothing is there. Atmosphere.** Hooks: (a) `echo` `:232-239`; (b), (c), (d) none.
- **`ClosingHall` is a vignette** (`CLOSING_HALL` is `Kind.ONE_SHOT`, `labyrinth/LabyrinthPlace.java:409`; STOREROOM, STILLNESS,
  LINE, OWN_LIGHT likewise, `:409-417`). Its one presence in the House is a bleed-out: `firstDarkDoor`
  (`labyrinth/ClosingHall.java:390`, called from `labyrinth/DarkHalls.java:215`) shows a client-only handprint block to a reader
  who left someone there (`:387`, `:392-394`). Per reader. Atmosphere.

### 4.12 The hazard halls: what `HallWalkers.Danger` names, and each one's controller

`HallWalkers.danger(place)` (`labyrinth/HallWalkers.java:437-453`, enum `:435`) is only a label: Holloway uses it to warn a reader
about their own doors (`labyrinth/HollowayHalls.java:110`) and Johnny to pick a safe way on (`labyrinth/HallWalkers.java:183`).
It returns null unless the place is dark or a `physicalTrial`.

| Danger | Places | Controller | Harm |
|---|---|---|---|
| WATER | FLOODED_PASSAGE | `labyrinth/LabyrinthHazards.java:256-266` | food exhaustion |
| WATER | SUBMERGED_DOORWAY | `labyrinth/SubmergedDoorway.java` (doc `:46-61`) | out of air: washed back for min(BLOW, health - 1) (`:303`) |
| WATER | YARD_FLOOD, YARD_DITCH_FLOOD | `labyrinth/YardFields.java:203`, `labyrinth/YardFlash.java:104` | a current that pushes; air is refilled; no damage call found |
| FLOOR | FRACTURED_WALKWAY | `labyrinth/LabyrinthHazards.java` (branch not read) | not determined |
| FLOOR | SOFT_LANDING | `labyrinth/SoftLanding.java` (doc `:29-44`) | a four-block fall into a crawlway, half a heart and never the last; SLOWNESS (`:110`) |
| FLOOR | OPENING_SEAMS | `labyrinth/HallwayHazards.java:127-139` | the floor opens on a cycle; it will not close on anybody |
| CEILING | FALLING_PLASTER | `labyrinth/HallwayHazards.java:74-99` | falls 41 ticks after a reader comes under it: min(2, health - 1) (`:96-97`) |
| STEAM | STEAM_WALK | `labyrinth/HallwayHazards.java:100-111` | jets on a cycle with a warning sound: 2 `hotFloor` |
| DARK | LIGHT_SINK; every dark hall | `labyrinth/LabyrinthHazards.java:310-359`; `labyrinth/DarkHalls.java` | LIGHT_SINK: portable lights removed after 240 ticks, DARKNESS unless near a light. Dark halls: section 4.11 |
| FIRE | FIRE_DOORS | `labyrinth/FireDoors.java` | section 4.5 |
| LINE | DOWNED_LINE | `labyrinth/HallwayHazards.java:112-121` | a work lamp shows when the wire is live: 2 lightning damage |
| WEATHER | RAINWARD_FENCE | `labyrinth/RainwardFence.java` | section 4.6 |
| WEATHER | YARD_STORM_FIELD | `labyrinth/YardStorm.java` (doc `:34-52`) | "Nothing hurts"; in the shed a reader "hears someone splashing up the ditch, out of sight" (sound only) |
| WEATHER | YARD_WINDBREAK | `labyrinth/YardWind.java` (doc `:29-41`) | a flying sheet: min(4, health - 6) (`:53`, `:162`); a reader can crouch in the tractor ruts |
| COUNT | every other physical trial | `labyrinth/LabyrinthHazards.java`, `HazardVariety.java`, `TrialRooms.java`, `ServiceHazards.java`, `RoomAbove.java`, `DeliveryPassage.java` | see below |

Other controllers that fall under COUNT:

| Place(s) | What | Where |
|---|---|---|
| COMPRESSION_PASSAGE, CORNER_PRESSURE | walls close: 1 `inWall` damage per 20 ticks | `labyrinth/LabyrinthHazards.java:513-517`; `labyrinth/HazardVariety.java:213-214` |
| COLD_STORE | freeze, 1 damage per 40 ticks, only above three hearts | `labyrinth/HazardVariety.java:138` |
| FALSE_DISTANCE, MOVING_THRESHOLD, GRAVITY_DRIFT, LISTING_HALL, MIRROR_HALL, BENT_CISTERN, LAST_SCONCE, WATCHED_THRESHOLD, UNWATCHED_MAZE | laps, a door that moves only unwatched, pushes, private reflections, food exhaustion, a sconce, a moving threshold, a maze whose cells change every 80 ticks | `labyrinth/LabyrinthHazards.java:268-295`, `:367-400`, `:411-421`; `labyrinth/HazardVariety.java:105-108`, `:160`, `:174`, `:187-188`, `:225`, `:235` |
| STILL_LIGHT, SOFT_FLOOR, RISING_STAIR, MANY_LENGTHS, FOLLOWING_DOOR | environmental trials; no `hurt(` call found | `labyrinth/TrialRooms.java` (doc `:30-52`; `following` `:529`, not read further) |
| RETURN_AIR, SETTLING_CELLAR | no `hurt(` call found | `labyrinth/ServiceHazards.java` |
| DELIVERY_PASSAGE | a cage-pushing puzzle, no threat; its cages make chain and cart sounds and do not call `scrape` | `labyrinth/DeliveryPassage.java:186-206` (`:204-205`) |
| BLIND_STRETCH | per-reader bells at the next turn, with a lying subtitle from the third turn on | `labyrinth/BlindStretch.java:35-46` |

All of these are timers and positions. The class says so itself: "None is designed as an instant execution"
(`labyrinth/LabyrinthHazards.java:33-39`), and the hazard clocks are "Occupied, saved room clocks. Everyone sees the same"
(`labyrinth/HallwayHazards.java:25`). **None perceives a reader**, so (a)-(d) have no hook in them, with the exceptions already
given their own sections (FIRE_DOORS, RAINWARD_FENCE, QUIET_HALL, ROOM_ABOVE). Readers may place only portable lights in GRAY
places (`labyrinth/LabyrinthHazards.java:297-304`).

### 4.13 The people of the plain halls: glimpses, disturbances, the kitchen

- **`DomesticGlimpses`** (`labyrinth/DomesticGlimpses.java`, 148 lines): one visit in eight (`CHANCE` `:42`, rolled when the
  reader's place changes, `:53-58`) to a hall with a free fragment, a per-reader, invulnerable, silent occupant standing with
  their back to the hall, put in only where that reader is not looking, at least 7 blocks from their eye, **and only into a
  fragment with no living thing in it** (`:70-71`), so a reader already inside the room keeps it empty. Gone once looked at
  for a second and then looked away from, or walked up to (within 4.5 blocks the lamp blinks, `:79-82`), or after 1200 ticks
  unseen (`:83`). Atmosphere. Hooks: (a) `:77-84` (it could turn, or be gone, at a noise in its own room); (b) `:70-71` and
  `:79-82`; (d) it is exactly the kind of thing a crack should show.
- **`DomesticDisturbances`** (`labyrinth/DomesticDisturbances.java`, 90 lines): rarely (probability .02 to .14 by depth, `:23`) a
  chair or table is found toppled on arrival, only where no camera sees (`:45`, `:61`; `select` `:56-75`). Shared per room.
  Atmosphere; it is "the House moved the furniture", the reverse of the reader's verb.
- **`KitchenVisitors`** (`labyrinth/KitchenVisitors.java`, 604 lines): FAMILIAR_KITCHEN is `Kind.GRAY`
  (`labyrinth/LabyrinthPlace.java:448`) and calm. Johnny, Holloway, a tenant and a traveller sit, talk and eat; "Nothing here
  frightens anyone" (`:60`). Not a threat. While either man is at the table he is not free to walk a corridor
  (`labyrinth/HallWalkers.java:95-96`).

### 4.14 Things that follow a reader back from a vignette (bleed-outs that already exist)

| What | From | In the House | Scope | Real? |
|---|---|---|---|---|
| The Mother's follower | MOTHER_DEN (RECURRING) | section 4.4 | body per debtor, shared clock | **real** |
| Holloway's stance | HOLLOWAY_CAMP (MULTI_VISIT) | section 4.2 (flags "Looted", "Run", "Escaped", "Honest0505") | per reader | reactive, harmless |
| `GoatmanHaunt` | GOATMAN (ONE_SHOT, `labyrinth/LabyrinthPlace.java:183`) | a haunted reader loses one food item a day (`labyrinth/GoatmanHaunt.java:169-173`), sees a figure 10 to 14 blocks off to one side that is gone when looked at (`glimpse` `:192-210`, `figure` `:149-164`), and, **only in the Overworld at night**, hears a knock and "Let me in. Stop playing." at the nearest shut door within 3 blocks (`:180-185`, `door` `:211-216`). It never harms | per reader | atmosphere (and a slow food drain) |
| `PellAfterlife` | the Pell house | a cane tapping behind a resident's locked door within 10 blocks, one chance in 40 each second the failed reader is in a hall, once a House day (`labyrinth/PellAfterlife.java:45-47`, `:75-77`, `:84-86`, `door` `:89-101`, `step` `:114-131`). **Trying or knocking the door stops it** (`tried` `:148-152`). Correctly limited to GRAY places with no vignette current (`inHall` `:79-83`) | per reader | atmosphere |
| The handprint | CLOSING_HALL (ONE_SHOT) | section 4.11 | per reader | atmosphere |
| `HouseRemembers` | several vignettes | section 4.16 | per reader | atmosphere |

Hooks on the Goatman's figure: (b) and (d) `figure` `:160-163` (it ends on a direct look with line of sight); (c) the door knock
`:180-185` and `door` `:211-216` already pick "the nearest closed non-iron door": if that knock is ever wanted inside the
House, this is the line, and a held door is the natural answer to it.

### 4.15 The Great Staircase: the reader's echo and the company

- **`StaircaseReaderEcho`** (`labyrinth/StaircaseReaderEcho.java`, 31 lines): "The waiting reader's visible body on the tread"
  (`:13`), an inert stand-in for a reader who is away in a staircase leak. Hurting it brings the owner back and hurts them
  (`hurt` `:23-27`). Not a threat to anyone but its owner, through other readers.
- **`StairCompany`** (`labyrinth/StairCompany.java`, 506 lines): only on the Great Staircase in the finale phases (`here`
  `:474-480`). Per-reader figures, `noPhysics`, invulnerable, silent (`:268-277`). On the way down one shape waits ahead and
  fades when the reader comes within 6 (`down` `:329-354`). On the way home people follow three abreast, move only while
  unseen, and each look back brings them one nearer (`home` `:396-456`; gap = max(3, 10 - looks), `:405`, `:454`). No harm.
  Atmosphere, and out of the range of the verbs (no furniture, no doors).

### 4.16 The manor

Nothing in the manor has a body or deals damage. What there is:

| What | Behaviour | Where | Scope |
|---|---|---|---|
| `HouseRemembers` | the manor's private echoes of what a reader did in vignettes, sent as packets to that reader only (`present` `:128-132`). Example: the pounding on the wall, which the reader answers by left-clicking the wall the same number of times (`hill` `:477-511`, `knock` `:513-517`, `knocked` `:518-523`) | `house/HouseRemembers.java` (627 lines, partly read) | per reader |
| `HomeKnocking` | "A finite personal sound in the actual manor. Nothing is behind the wall." Three knocks; if the reader crouches within 3.5 blocks of the wall they have "Listened" and get one answering knock | `house/HomeKnocking.java:16`, `:67-109` (`:88-103`) | per reader |
| `HouseShifts`, `HouseShiftEffects`, and the Growl's manor changes | small changes (paintings, doors, candles, chairs, the guest bed) only where nobody is looking | `house/HouseShifts.java` (doc only); `labyrinth/GrowlChanges.java:19-20`, `:89-94` | shared house, queued per reader |
| The Growl's cellar wake | sound | `labyrinth/Growl.java:237`, `:252`, `:265` | per reader |
| `HouseKeeping` | not a pursuer: at the crossing from the manor to beyond, the hall drawers keep whatever is not allowed through (allowed: House-made items, food and drink, torches, lanterns, candles; a favourite weapon passes) | `house/HouseKeeping.java:153-162`, `:299-313` | per reader |
| `HouseWatchers` | the "is anyone looking" primitive, not a watcher of readers | `house/HouseWatchers.java:21-64` | n/a |
| The Goatman's figure and food | section 4.14 (the knock needs the Overworld) | `labyrinth/GoatmanHaunt.java` | per reader |
| Vanilla monsters | cancelled | `labyrinth/LabyrinthSpawnRules.java:62-68` | n/a |
| The Mother's follower | not placed in the manor (inferred, section 4.4), though her clock runs there | `labyrinth/MotherOfStrays.java:1000-1001`, `:760-761` | n/a |

So in the manor the verbs can only meet atmosphere. The two existing "the House answers the reader" loops there are both
knocks (`HouseRemembers` `:513-523`, `HomeKnocking` `:88-103`), and `GrowlChanges.request` (`labyrinth/GrowlChanges.java:59-64`)
is a ready way to make the House change something unseen in reply to a noise.
`house/HouseImpossibleHallway.java` (239 lines) was only skimmed for doc comments, which describe building and mending the
hallway; I found no entity or damage in the lines matched.

### 4.17 Other readers

- Footsteps of other readers are carried through walls (within 8 blocks) and doors (`labyrinth/HouseCarry.java:37-78`, called
  from `labyrinth/DoorSounds.java:235`). A reader who is **crouching**, riding, silent, swimming or busy with a door is not
  carried (`:42-43`). So crouching already means "quiet" between readers.
- A wedged entry stops other readers coming in by it (`labyrinth/Wedges.java:165-182`).
- **A knock already goes through a dealt door to another reader.** Left-clicking a shut door plays the knock, and if the door
  leads somewhere loaded it plays a far knock at the door on the other side and tells every other reader within 6 blocks of
  it "Someone knocks, on the other side of the door." (`labyrinth/DoorSounds.java:179-199`, `:189-197`; a wedged entry redirects
  it, `:191-192`). This is the only sound in the House that crosses a dealt door, and it is reader to reader only.
- Spectators see the private cast of the reader they watch (`SpectatorWatch`, not read further).

---

## 5. At a glance

| Threat | Places | From | Perceives by | Moves by | Worst it does | Scope |
|---|---|---|---|---|---|---|
| Johnny, corridor | ordinary corridors | depth 3; 1 arrival in 5; hostile only after twenty passes and with no newer reader present | reader sees him within 12; position (COVER, FOLLOW); noise (plain FOLLOW only) | scripted greedy walk; placed when unseen | a shove back from a door; 80 ticks blind and 40 slow; being watched | one in the world, shared corridor, one lead |
| Holloway, corridor | ordinary corridors | depth 12; same roll | reader sees him within 12; hands; 4 blocks; noise (before he has seen anyone) | scripted door-to-door | words; a bolt that cannot hurt | one in the world, shared corridor |
| Johnny, his places | ten GRAY places | depth 6; hostile only after twenty passes, 30% of meetings | reader within 8 with sight; where the reader looks; position on the ledge | scripted | a push off the ledge; blind and slow; steam 3 per 10 ticks; locked in; herded; a dropped car | one in the world, one target |
| The Mother's follower | any labyrinth place | whenever in debt to her | nothing: the reader's position; she needs the dark and stops while watched | teleport lurk; pathfinding at 4200 ticks | an item taken and up to 6 damage, never the last point | a body per debtor; one clock for all |
| The Mother, ambient | ordinary, quiet, mazes | depth 8; 1 in 300 (1 in 30 deep) | nothing | placed, stands | nothing | one in the world |
| FIRE_DOORS pursuer | FIRE_DOORS | once through the third door | nothing: z only | a block per 7 ticks; shut doors hold it 80 or 160 | up to 6 damage and thrown forward | shared room |
| RAINWARD_FENCE thing | RAINWARD_FENCE | every gust | a shaken line, else the nearest reader in the open | cell by cell in gusts | up to 4 damage, knocked back | shared room |
| QUIET_HALL sweep | QUIET_HALL | six counted noises | vanilla sculk sensors | straight line | sent back to the start | shared room |
| ROOM_ABOVE occupant | ROOM_ABOVE | always | position, crouch, stillness, knock | steps overhead | dust and a crack | per reader |
| The Sphinx | four crossings | a pin pulled | n/a | n/a | swept back to the sill | shared |
| The Minotaur | finale cell; loose after | finale phase | n/a; loose: reader within 7 | scripted | kills in the cell unless shielded; loose: nothing | finale |
| Hazard halls | section 4.12 | timers | nothing | n/a | 1 to 4 damage, mostly never the last point | shared room |
| Everything else | sections 4.10 to 4.16 | various | "is anyone looking" | n/a | nothing | mostly per reader |

---

## 6. Hook index by verb

### (a) A noise

**Sources wired today:** `labyrinth/DomesticChairs.java:88`, `labyrinth/DomesticSearch.java:71` -> `labyrinth/HouseCarry.java:22-32` ->
`labyrinth/HallWalkers.java:120-127`.

**Listeners wired today:** `labyrinth/HollowayHalls.java:66-71`; `labyrinth/HallWalkers.java:372`.

**Loud things not wired** (section 3.2, gap 10): `labyrinth/DomesticSearch.java:100` (drawer), `labyrinth/DomesticDuct.java:71`
(hatch), `labyrinth/DeliveryPassage.java:204-205` (cages), `labyrinth/FireDoors.java:181-185` and `:303` (bangs, pounding),
`labyrinth/DoorSounds.java:171-199` (a knock on a door), `labyrinth/RoomAbove.java:188-195` (a knock on the ceiling),
`labyrinth/HouseCarry.java:37-46` (footsteps).

**Listeners to wire, by line:** Johnny `labyrinth/HallWalkers.java:365`, `:380-401`, `:347-359`, `:316-323`, `:275-286`; Holloway
`labyrinth/HollowayHalls.java:41-59`; Johnny at home `labyrinth/Truant.java:172-220`, `:418-429`, `:444-451`, `:722-728`; the Mother
`labyrinth/MotherOfStrays.java:939-953`, `:992-1022`, `labyrinth/LabyrinthEncounters.java:88-90`, `:140-156`; the fire doors
`labyrinth/FireDoors.java:299-307`; the quiet hall `labyrinth/HazardVariety.java:165-166`; the room above
`labyrinth/RoomAbove.java:188-195`; the fence `labyrinth/RainwardFence.java:132-134`; glimpses `labyrinth/DomesticGlimpses.java:77-84`;
the kitchen `labyrinth/KitchenVisitors.java:248`; door listening `labyrinth/DoorSounds.java:119-122`, `:260-279`; other readers
`labyrinth/HouseCarry.java:33-36`; the Minotaur loose `labyrinth/MinotaurLoose.java:89-94`; the dark echo
`labyrinth/DarkHalls.java:232-239`; the manor `house/HomeKnocking.java:88-103`, `labyrinth/GrowlChanges.java:59-64`.

### (b) A reader hidden under or behind furniture

**State that exists:** the vanilla pose set once at `labyrinth/DomesticChairs.java:58-61` (under the table) and
`labyrinth/DomesticDuct.java:81-82` (in the duct); crouching (`labyrinth/RoomAbove.java:142`, `labyrinth/HouseCarry.java:42`).
`Occupancy.anyone(level, cell)` (`labyrinth/Occupancy.java:18-22`) is the "somebody is in this cell" primitive, and it is why a
table with a reader under it cannot be dragged (`labyrinth/DomesticChairs.java:72`). **There is no "hidden" predicate.**

**Lines that read the reader's true position with no perception at all** (these must change first, or hiding changes nothing):

| Line | What it does |
|---|---|
| `labyrinth/HallWalkers.java:349` | COVER walks at `lead.position()` |
| `labyrinth/HallWalkers.java:373` | FOLLOW closes to within 7 blocks of `lead.position()` |
| `labyrinth/MotherOfStrays.java:998` | the lurk ring is centred on `player.position()` |
| `labyrinth/MotherOfStrays.java:930` | the reclaim approach navigates to the player |
| `labyrinth/MotherOfStrays.java:783` | reclaim fires within 5 blocks, sight or not |
| `labyrinth/FireDoors.java:308` | reach is z only |
| `labyrinth/HazardVariety.java:171` | the sweep is z only |
| `labyrinth/Truant.java:725` | the shove starts on the target's position on the ledge |

**Lines where perception is line of sight or distance** (where a "hidden" test would be added):
`labyrinth/HallWalkers.java:123` (is the mover seen), `:241` (met), `:392` (caught at his corner);
`labyrinth/HollowayHalls.java:38`; `labyrinth/Truant.java:203`, `:463`; `labyrinth/DomesticGlimpses.java:79-82`;
`labyrinth/RainwardFence.java:213-219` (already has `open` and `lee`, `:64-73`).

**Code that already scores cover, reusable in mirror image:** `labyrinth/HallWalkers.java:407-423` (`corner`: "a clear cell ...
that they cannot see any of him in"), `labyrinth/MotherOfStrays.java:974-984` (`coverScore`) and `:1012-1016` (obscured from the
reader's eye).

**Geometry warning:** by the table's shape a reader lying under it is in line of sight from anywhere more than about 1.3
blocks away (section 2.2, inferred), so "under the table" has to be a rule, not a ray.

### (c) A door held or wedged shut

**Exists:** FIRE_DOORS `labyrinth/FireDoors.java:150-157` (chair barricade), `:172-185` (wedge, kick loose, bang shut), `:276-285`
(hold), `:302-305` (how long each holds the pursuer). Johnny's heavy door `labyrinth/Truant.java:297-339` and doorway `:678-700`;
his corridor doorway `labyrinth/HallWalkers.java:332-345` through `labyrinth/LabyrinthDoors.java:130`. The shed lock
`labyrinth/TruantYard.java:142-152`. `Wedges` (open only) `labyrinth/Wedges.java:77-79`, `:101-123`, `:165-182`.

**The choke point for every dealt door:** `labyrinth/LabyrinthDoors.java:122-133` (`use`), with `HideAndClap.isLocked` `:148` as
the existing example of "this door will not open just now"; arrival hooks `:400-425`; `Wedges.way` `:431`; a wedge knocked
loose when a door shuts `:1092`; `DoorSounds.changed` `:1104`.

**Why it does not matter against threats yet:** no threat uses a dealt door. A corridor walker is discarded when its corridor
is empty and unwatched (`labyrinth/HallWalkers.java:233`), and the Mother is placed without regard to doors
(`labyrinth/MotherOfStrays.java:992-1022`). To give a shut door stakes, something must be able to come through: the two places
to write that are `labyrinth/HallWalkers.java:233` with `onArrive` `:134-144` (Johnny "coming through after" a reader he was
following), and the Mother's `lurkSpot`.

**Already true:** a wedged route is not re-dealt by a growl (`labyrinth/GrowlChanges.java:119`), and a door is only re-dealt
when shut, unwatched and with no reader within 4 blocks (`:130-138`), so a reader standing at a door already protects it.

### (d) A door opened a crack to look through

**Exists:** FIRE_DOORS `labyrinth/FireDoors.java:112-122`, `:158-161`, `:262-269` (crouch, empty hand, facing a shut door: ajar
while faced). Listening at a door: `labyrinth/DoorSounds.java:260-279` (within 1.75 blocks, or crouched and aiming at it,
`focusedDoor` `:244-258`, `nearestClosed` `:281-291`). The Sphinx's letter flap `labyrinth/Sphinx.java:162`, `:228`.

**Where a crack on a dealt door would be wired:** `labyrinth/LabyrinthDoors.java:101-115` (`onRightClickBlock`), before `use`
`:122`. What is beyond is per reader: `data.deal(uuid, door)`, as read at `labyrinth/HallWalkers.java:183-186`.

**What there would be to see, per threat:** a corridor walker (accessors in section 4.1); the Mother's body, a real entity
(`labyrinth/MotherOfStrays.java:944-952`), for whom being looked at is being watched (`:956-960`); a glimpsed occupant
(`labyrinth/DomesticGlimpses.java:70-74`); the quiet hall's silhouette during a sweep (`labyrinth/HazardVariety.java:167-169`);
nothing for the fire doors (no body).

**The catch:** corridor walkers and the Mother's ambient visit are rolled **when the reader arrives**
(`labyrinth/LabyrinthDoors.java:420-421`; `labyrinth/HallWalkers.java:134-144`; `labyrinth/LabyrinthEncounters.java:55-93`), and a
glimpsed occupant when that reader's own tick first finds them in the hall (`labyrinth/DomesticGlimpses.java:47-58`). So
before arrival the place beyond is empty unless another reader is in it. A peek that is to show anything must make that
roll itself and keep the result for the arrival. How the client would draw another place through a crack was not looked at.

---

## 7. Precedents already in the code (reuse these shapes)

| Precedent | Reader's act | Effect | Where |
|---|---|---|---|
| Crouch so it does not follow | crouch | the occupant overhead stops following and wanders | `labyrinth/RoomAbove.java:93-98`, `:142` |
| Knock to call it | right-click the lath ceiling | it pauses 30 ticks, then comes to the knock | `labyrinth/RoomAbove.java:188-195`; `labyrinth/LathCeilingBlock.java:30` |
| Standing still draws it | stand 200 ticks | it stops overhead; the ceiling cracks | `labyrinth/RoomAbove.java:94`, `:177` |
| Noise budget | make six noises | the sweep | `labyrinth/HazardVariety.java:165-166` |
| Lure | shake a wire line | the thing goes there first | `labyrinth/RainwardFence.java:122-134`, `:213-219` |
| Shelter | stand in the lee of a windbreak | never reached | `labyrinth/RainwardFence.java:64-73` |
| Crack | crouch, empty hand, face a shut fire door | ajar while faced | `labyrinth/FireDoors.java:158-161`, `:262-269` |
| Hold | stand in a closing fire door | held for up to 60 ticks | `labyrinth/FireDoors.java:276-285` |
| Wedge and barricade | wedge, extinguisher, chair | door stays open; a chaired shut door holds the pursuer twice as long | `labyrinth/FireDoors.java:150-157`, `:172-176`, `:302-305` |
| Route wedge | one wedge per reader | the route stays; other readers are stopped at it; a growl cannot re-deal it | `labyrinth/Wedges.java:101-123`, `:165-182`; `labyrinth/GrowlChanges.java:119` |
| Knock on a door | left-click a shut door | a resident's locked door answers after 24 ticks ("From behind the door, someone knocks back. Twice, slowly."); a door that leads somewhere carries the knock to readers on the far side | `labyrinth/DoorSounds.java:74`, `:171-199`, `:230-232` |
| Listen at a door | stand within 1.75 or crouch aiming at it | hear what kind of place is beyond | `labyrinth/DoorSounds.java:244-279` |
| Listen at a wall | crouch within 3.5 blocks | one answering knock | `house/HomeKnocking.java:88-103` |
| Answer a knock | left-click the wall the same count | the pounding is answered | `house/HouseRemembers.java:513-523` |
| Try the door | try or knock the locked door | the cane stops | `labyrinth/PellAfterlife.java:148-152` |
| Look back | look at Johnny for 4 ticks | the shove is called off | `labyrinth/Truant.java:735-736` |
| A friend close by | stand within 1.6 blocks of him | the shove is called off | `labyrinth/Truant.java:733-734` |
| Strike him | hit Johnny | flinch, 200 ticks withdrawn, the turn cancelled | `labyrinth/Truant.java:604-620`; `labyrinth/HallWalkers.java:432` |
| Empty hands | show both hands empty for 40 ticks | Holloway tells what is beyond the doors | `labyrinth/HollowayHalls.java:50`, `:61`, `:96-119` |
| Watch her | look at the Mother | she stands still (until 4200 ticks) | `labyrinth/MotherOfStrays.java:934-938` |
| Light | place a light | she cannot stand in block light over 4 (2 when far gone) | `labyrinth/MotherOfStrays.java:1007`; `labyrinth/LabyrinthHazards.java:297-304` |
| Crawl | crouch-click a table edge; the duct; the shed hatch; the soft landing's crawlway; the yard's ruts | a low place only the reader fits | `labyrinth/DomesticChairs.java:52-63`; `labyrinth/DomesticDuct.java:74-83`; `labyrinth/TruantYard.java:108`; `labyrinth/SoftLanding.java:29-44`; `labyrinth/YardWind.java:29-41` |
| Quiet feet | crouch | other readers do not hear your steps through walls | `labyrinth/HouseCarry.java:42` |
| A slot to look through | the letter flap | a low opening in a wall | `labyrinth/Sphinx.java:162`, `:228` |

---

## 8. Rule check: "things can bleed out, but never in"

Places where code that belongs to the House, or to one vignette, can act inside another vignette. None was run; these are
readings of the guards.

1. **The Mother's follower has no place-kind guard.** `owed` is debt, not in the den, not salved, not banished
   (`labyrinth/MotherOfStrays.java:776`); `follow` adds only "same level, not a spectator" (`:917`); `lurkSpot` accepts any
   labyrinth place (`:1000-1001`), and `placeAt` also answers for private scene copies (`labyrinth/LabyrinthPlaces.java:261-262`).
   So a debtor inside any vignette that stands in the interior level can be lurked at, walked up to, robbed of an item and
   hurt for up to 6 (`:783-785`, `:810-845`), and the shared clock keeps running while they are in there (`:760-761`).
   Under the owner's rule this is one vignette's consequence working inside another.
2. **`GoatmanHaunt.hauntsHere` excludes only the Goatman's own vignette** (`labyrinth/GoatmanHaunt.java:145-147`). The figure
   and the eaten food can therefore happen inside other vignettes.
3. **`HouseCarry.scrape`'s first branch** (`labyrinth/HouseCarry.java:25-28`) sends any `Enemy` already targeting the mover to
   the noise. The only such mobs are a vignette's (the Undertow). Today the two callers are inside GRAY homes, so it cannot
   fire; if the verbs are ever callable near a vignette's monster, this line is a House verb steering a vignette's creature.
4. **`HallWalkers.heard` is not scoped to a place** (`labyrinth/HallWalkers.java:122-123`). It can only reach corridor walkers,
   which exist only in ordinary corridors, so it is not a bleed-in today; it becomes one the moment vignette actors are
   added as listeners without a place test.

**The canonical guard now exists**: `HouseGround.stands(p)`, `HouseGround.hall(p)`, `HouseGround.at(level,pos)`
(`labyrinth/HouseGround.java:43-50`, `:71-83`; section 2.6). None of the four cases above uses it, and neither does any other
threat controller.

Older guards, for comparison: `labyrinth/PellAfterlife.java:79-83` (`place.isGray()` and no vignette current),
`labyrinth/GrowlChanges.java:32-41` and `:97` (`isGray()` and not quiet) and `labyrinth/Growl.java:152-153` keep things out of
vignettes but, being "is gray" tests, still let them into the four story annexes (HOTEL_GROUNDS, HOTEL_HALLWAY,
FEET_UP_LATER, SPEAK_UP), which `HouseGround` says are a story's. `labyrinth/Wedges.java:77-79`
(`!place.isVignette() && !SceneInstances.copyable(place)` and plain, quiet or puzzle), `labyrinth/LabyrinthEncounters.java:40-43`
and `labyrinth/HallWalkers.java:135` (ordinary corridors) and `labyrinth/DomesticChairs.java:47-49` (homes only) are narrow
enough that the annexes are excluded anyway.

---

## 9. Not determined

- `labyrinth/TruantTexts.java`, the body of `TruantSentence.java`, what the fall from Johnny's ledge costs (`labyrinth/Truant.java:353`
  and the shaft, `:346`), and the detail of his claim talk beyond its comment.
- The FRACTURED_WALKWAY branch of `LabyrinthHazards`; the bodies of `TrialRooms`, `ServiceHazards`, `YardStorm`, `YardWind`,
  `SubmergedDoorway`, `SoftLanding` beyond their class comments and the lines cited.
- `LabyrinthLoops` and `LabyrinthMaze` beyond their class comments (which describe geometry, not a pursuer).
- The depths and weights at which the hazard halls are dealt (`LabyrinthDealer`), including FIRE_DOORS, RAINWARD_FENCE,
  QUIET_HALL and ROOM_ABOVE.
- Whether `MotherEntity`'s navigation opens doors, and whether her reclaim approach can carry her out of a labyrinth place.
  That she is never placed in the manor is inferred from `lurkSpot` and `placeAt`, not tested.
- The shapes of the armchairs and other furniture (so "behind an armchair" is not assessed), and the eye height of a
  `LiteraryActor` in its stranger role (I used about 1.6).
- Whether `DomesticSearch` can be used outside the four homes.
- `house/HouseImpossibleHallway.java` (skimmed), `SpectatorWatch`, `StaircaseLeaks`, `HideAndClap` (its class comment,
  `labyrinth/HideAndClap.java:71-80`, says it is a one-shot vignette; only its door lock is used by the House).
- How a client would show another place through a cracked dealt door.
- Statements about vanilla (what `hasLineOfSight` clips, a lying player's eye height, what makes a sculk sensor fire) are
  from knowledge of vanilla 1.21.1, not from this repository.
- Sibling maps in the same folder (among them `doors.md`, `crawl.md`, `furniture.md`, `search.md`, `bleed.md`, `infra.md`) were
  not used as evidence here; where this map says "not read", one of them may have it.
- Whether the Pell cane or a growl's change has actually been seen in one of the four annexes: the guards allow it by reading
  (section 8); not tested.

---

## 10. The short list

### Real: they find or reach the reader and something happens (hiding, noise and doors would matter)

1. **The Mother's debt follower.** The only thing in a plain corridor that takes something and hurts. She reads the reader's
   position directly, so hiding does nothing until `labyrinth/MotherOfStrays.java:783`, `:930` and `:998` change.
2. **FIRE_DOORS' pursuer.** Doors already matter (crack, hold, wedge, barricade). Noise and hiding do not (`labyrinth/FireDoors.java:299-308`).
3. **RAINWARD_FENCE's thing.** A lure and a shelter already exist (`labyrinth/RainwardFence.java:132-134`, `:64-73`).
4. **Johnny's hostile turns**, after twenty passes only: in a corridor the doorway shove and the hand over the eyes
   (`labyrinth/HallWalkers.java:332-359`); in his own places the shove off the ledge, the darkened lamp, the steam, the shed, the
   herd, the dropped car (`labyrinth/Truant.java:652`). No damage except the steam, but he does things to the reader.
5. **QUIET_HALL's sweep.** Noise-triggered already; no damage, a reset (`labyrinth/HazardVariety.java:165-173`).

### Reactive but harmless: they notice the reader, so the verbs would be felt, but nothing is at stake

6. **Holloway in a corridor** (the only one who hears today, with Johnny): `labyrinth/HollowayHalls.java:34-79`.
7. **Johnny helping, following or lurking**: `labyrinth/HallWalkers.java:275-307`, `:361-401`.
8. **ROOM_ABOVE's occupant**: `labyrinth/RoomAbove.java:89-110`.
9. **The Sphinx**: `labyrinth/Sphinx.java:395-406`.
10. **The Minotaur loose**: `labyrinth/MinotaurLoose.java:89-94`.

### Real harm, but blind: timers and positions (the verbs have nothing to act on)

11. Plaster, steam, live wire, opening seams, soft landing, the submerged doorway, the flying sheet, closing walls, cold,
    the service vent's steam (section 4.12; `labyrinth/TruantService.java:267-277`).

### Finale only

12. The Minotaur in its cell (`labyrinth/MinotaurEntity.java:120-157`).

### Only atmosphere

The dark halls' stolen light, footsteps and slam (`labyrinth/DarkHalls.java`); the handprint (`labyrinth/ClosingHall.java:390`);
the Growl and what it changes unseen (`labyrinth/Growl.java`, `labyrinth/GrowlChanges.java`); the Goatman's figure and the eaten
food (`labyrinth/GoatmanHaunt.java`); Pell's cane (`labyrinth/PellAfterlife.java`); the Mother's ambient visit and the strays
(`labyrinth/LabyrinthEncounters.java`); glimpsed occupants and toppled furniture (`labyrinth/DomesticGlimpses.java`,
`labyrinth/DomesticDisturbances.java`); the kitchen's visitors (`labyrinth/KitchenVisitors.java`); the stair's company and the
reader's echo (`labyrinth/StairCompany.java`, `labyrinth/StaircaseReaderEcho.java`); the yard storm's splashing
(`labyrinth/YardStorm.java`); and everything in the manor (`house/HouseRemembers.java`, `house/HomeKnocking.java`,
`house/HouseShifts.java`, `house/HouseKeeping.java`).

### What follows from the list (for the design, not a design)

- A reader under twenty passes who owes the Mother nothing can meet **nothing in a plain corridor that does anything to
  them**: Johnny only helps (`labyrinth/HallWalkers.java:175`), Holloway only talks, the rest is atmosphere. Hiding, noise and
  doors have stakes there only if a threat is added or an existing one is let out earlier.
- The dense places for the verbs, as the code stands, are the four homes (one or two per world,
  `labyrinth/DomesticLives.java:30-35`). The two men who can hear walk the same three hall kinds the homes are in
  (STRAIGHT_HALL, BENT_HALL, CROSS_HALL, `labyrinth/DomesticLives.java:24-28`), which is why the new hearing works at all.
- Of the five real threats, three ignore sight entirely. The cheapest way to make hiding real is to change the eight lines in
  the first table of section 6(b); the cheapest way to make noise real is to give places a noise record and wire the rows
  of section 3.3.
- Nothing follows through a door. Until something does, a door held shut is only theatre outside FIRE_DOORS and Johnny's door.

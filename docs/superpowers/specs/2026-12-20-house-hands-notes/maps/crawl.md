# Crawling, squeezing and hiding in the House's own places (assignment "crawl")

Read-only research map. Paths are relative to the repository root `/home/user/the-oldest-house`; Java sources are under
`src/main/java/io/github/knaitoe/theoldesthouse/` and are written below as `labyrinth/X.java`, `house/X.java`, `client/X.java`,
`network/X.java`, `gametest/X.java`. Line numbers are those of the working tree as read on 2026-12-20.

Conventions used in this map:

- **[code]** = read directly in the repository, quoted or paraphrased with file:line.
- **[vanilla]** = read in decompiled Minecraft 1.21.1 / NeoForge sources that were already present in the session scratchpad
  (not in the repository): `scratchpad/mcsrc/patched/net/minecraft/world/entity/player/Player.java` and
  `scratchpad/mc-src/net/minecraft/...`. Line numbers there are of those decompiled files.
- **[derived]** = my own arithmetic or reasoning from shapes and code. Nothing was run: no build, no test, no game.
  Every [derived] statement is untested.
- **Not determined** = I could not establish it by reading; said plainly where it matters.

---

## 1. The short version

1. The House has **three working crawls**, built two different ways:
   - **Table crawl** (`labyrinth/DomesticChairs.java:52-63`) and **duct crawl** (`labyrinth/DomesticDuct.java:59-86`): the server
     sets the pose once and teleports the reader into a space too low to crouch in. **No forced pose, no packet, no stored
     state.** Vanilla's own "does not fit" rule keeps the body down on server and client until the reader crawls clear.
   - **Yard crawl** (`labyrinth/YardCrawl.java`, GRAY places YARD_DITCH, YARD_DITCH_FLOOD, TRUANT_SHED in the OUTSIDE
     dimension): a **leased forced pose** (`setForcedPose(Pose.SWIMMING)`), with a payload to the owning client re-sent every
     10 ticks and a per-UUID lease that restores the previous pose.
2. The four GRAY places named in the assignment (**LOW_LINTELS, VENT_ROOMS, RETURN_AIR, COMPRESSION_PASSAGE**) contain **no
   crawl and no pose code at all**. Their names are thematic (section 4).
3. **Nothing in the House treats a reader as hidden.** No House code asks "is this reader under furniture / in a wardrobe /
   behind something / in the dark". Crouching and stillness matter in exactly a handful of places (section 6), none of them a
   concealment rule.
4. The House's threats do not use a common sight test. Holloway uses a 12-block mutual eye-to-eye raycast and never forgets;
   Truant in a corridor and the Mother when owed simply know where the reader is; what comes down the fire-door corridor
   catches by `z` coordinate alone (section 7).
5. A raycast cannot be the hiding rule: **a formica table does not block eye-to-eye line of sight** from more than about
   1.2 to 1.3 blocks away [derived, section 8.1]. Concealment has to be an explicit, per-reader state, as every good vignette
   model already does it (`CarcassHunt.concealed`, `CampBedCrawl.under`, `ElkHunt.hidden`).
6. The table and the wardrobe are **blocks shared with vignettes** (`FORMICA_TABLE` is placed by about twenty other
   builders, most of them vignette sites; the `WARDROBE` kind by about ten). Today the House's verbs stop at the vignette door only
   because `DomesticChairs`/`DomesticDuct` test the four homes' coordinates. A dense, House-wide version needs a real
   "is this the House?" gate (section 8.3).
7. **There is very little to crawl under today.** The table and the duct exist only in the four homes, and
   `DomesticLives.selection` gives a world one home, sometimes two (section 3.8). The manor proper has no crawlable piece
   that I could find (section 12).

---

## 2. What vanilla does, and what "forced" means

All of this is [vanilla], read in the decompiled sources.

| Fact | Where |
|---|---|
| `Player.updatePlayerPose()` runs at the end of every `Player.tick()`, on the server and on the owning client. | patched `Player.java:328`, `411-443` |
| If `forcedPose != null` it does `setPose(forcedPose); return;` and skips everything else. | patched `Player.java:411-415` |
| Otherwise, only if the SWIMMING box fits, it picks the wanted pose (FALL_FLYING, SLEEPING, SWIMMING if the swim flag is set, SPIN_ATTACK, CROUCHING if shift is down and not flying, else STANDING). If the wanted pose fits (or spectator / passenger) it is used; else CROUCHING if that fits; **else SWIMMING**. | patched `Player.java:416-443` |
| "Fits" = `level().noCollision(this, getDimensions(pose).makeBoundingBox(position()).deflate(1.0E-7))`. Other players are not collidable for this test. | patched `Player.java:445` |
| Sizes: standing 0.6 x 1.8 (eye 1.62), crouching 0.6 x 1.5 (eye 1.27), swimming/crawling 0.6 x 0.6 (eye 0.4). | vanilla `Player` pose table |
| NeoForge `setForcedPose`: "If set, the vanilla pose determination and clearance check is skipped. Make sure the pose is clear yourself ... This has to be set just once, do not set it every tick. Make sure to clear (null) the pose if not required anymore". It is a plain field: **not synced, not saved**. | patched `Player.java:2303-2310` |
| `RemotePlayer.updatePlayerPose()` is overridden empty: other clients draw whatever pose the server's entity data says. | `RemotePlayer.java:98-100` |
| A pose change on the server marks `DATA_POSE` dirty; `ServerEntity.sendDirtyEntityData` sends it to every tracker **and to the player themself** (`broadcastAndSend`). | `ServerEntity.java:330`, `343-348` |
| The owning client (`LocalPlayer`) has no override: it recomputes its own pose every tick with the same rule. | `LocalPlayer.java` (no `updatePlayerPose` override found) |
| `LocalPlayer.isMovingSlowly()` = `isCrouching() \|\| isVisuallyCrawling()`; crawling uses the `SNEAKING_SPEED` attribute. `isVisuallyCrawling()` = pose SWIMMING and not in water. `isSwimming()` is the swim flag (water), not the pose. | `LocalPlayer.java:682-683`, `Entity.java:2351-2391` |
| `LivingEntity.hasLineOfSight(e)`: same level, eye to eye, at most 128 blocks, `ClipContext.Block.COLLIDER`, must MISS. | `LivingEntity.java` (mc-src) |
| `BlockBehaviour.getVisualShape` defaults to `getCollisionShape`, which defaults to `getShape` when the block has collision. So for the furniture blocks here VISUAL and COLLIDER raycasts hit the same thin boxes. | `BlockBehaviour.java:365-379` |

Consequences that matter for the plan:

- **Onlookers never need a custom packet.** Whatever pose the server holds reaches other clients through vanilla entity data.
- **The owning client does need agreement.** If the server holds SWIMMING where standing would fit, the local player's own
  tick computes STANDING: body and camera pop up client-side and the collision boxes disagree. That is why every forced crawl
  in this codebase sends a payload to the owner. Where standing and crouching genuinely do not fit, server and client reach
  SWIMMING independently and no payload is needed. That is the whole trick of the table and the duct.

---

## 3. The House's crawls, one by one

### 3.1 The two families

| | "Vanilla-fit" crawl | "Leased forced-pose" crawl |
|---|---|---|
| Used by (House) | table (`DomesticChairs`), duct (`DomesticDuct`) | yard culvert and Truant's shed hatch (`YardCrawl`) |
| Used by (not House) | none found | `CampBedCrawl`, `StelaPassage` (own world only), `CaverVignette`, `LiteraryVignettes`, `EndingKeepsakes`, `PeopleLights`, others (section 3.7) |
| Server entry | `p.setPose(Pose.SWIMMING); p.teleportTo(...)` into a cell 1 block (or 0.875) high | `ACTIVE.put(uuid, Lease(p, p.getForcedPose(), p.getPose())); p.setForcedPose(SWIMMING); p.setPose(SWIMMING); p.refreshDimensions(); send payload(true)` |
| What holds the body down | vanilla: standing and crouching do not fit, so `updatePlayerPose` falls through to SWIMMING | the forced pose, on server and (via payload) on the owning client |
| Client code | none | `client/YardCrawlClient.java`, `client/CampBedClient.java` etc.: set forced pose on `mc.player`, 30-tick lease, restore on expiry |
| Release | none written: the first tick the reader is somewhere standing (or crouching) fits, vanilla stands them up | server tick: outside the zone **and** a standing box has `noCollision` -> restore lease, payload(false); also death, logout, server stop |
| State kept | none | per-reader lease map |
| Works where there is headroom | no | yes |

### 3.2 The table crawl

`labyrinth/DomesticChairs.java` ("Ordinary furniture inside the four unoccupied homes").

Guard before anything (`:38-39`) [code]:

```java
if(!movable(s)||p.isSpectator()||p.isPassenger()||!p.isAlive()||l.dimension()!=HouseDimensions.INTERIOR
    ||p.distanceToSqr(at.getCenter())>16||!p.getMainHandItem().isEmpty())return false;
```

Then it loops over `DomesticLives.HOMES` only and requires the click to be inside one home's footprint at `y==0`, the home's
state key true and no `:join` (`:47-51`). **That coordinate test is the only thing that keeps this verb out of vignettes.**

The crawl itself (`:52-63`) [code]:

```java
if(table&&p.isShiftKeyDown()&&hit.getLocation().y-at.getY()<.88&&p.onGround()&&p.getForcedPose()==null){
    // Enter from an adjacent open square. Vanilla keeps the reader low until they crawl clear.
    var step=hit.getDirection();
    if(!step.getAxis().isHorizontal()||!p.blockPosition().equals(at.relative(step))
            ||Occupancy.anyone(l,at)||!l.getBlockState(at.below()).isFaceSturdy(l,at.below(),Direction.UP))return true;
    var center=Vec3.atBottomCenterOf(at);
    var body=net.minecraft.world.entity.Pose.SWIMMING;
    if(!l.noCollision(p,new AABB(center.x-.3,center.y,center.z-.3,center.x+.3,center.y+.6,center.z+.3)))return true;
    p.setPose(body);
    p.teleportTo(l,center.x,center.y,center.z,p.getYRot(),0);
    return true;
}
```

Put into words:

| Step | Condition / action | Vanilla or House |
|---|---|---|
| Ask | Crouch (shift), empty main hand, right-click a `FORMICA_TABLE` below its top (`hit.y - at.y < .88`), standing on the ground, no forced pose already active | House |
| From where | the reader's block must be exactly the cell the clicked side face looks at (`at.relative(step)`, horizontal face only) | House |
| Room | nobody alive in the table's cell (`Occupancy.anyone(l,at)`), a sturdy floor under it, and a 0.6 x 0.6 x 0.6 box at the cell centre collides with nothing | House |
| Put in | `p.setPose(SWIMMING)`, then `teleportTo` the cell centre, keeping yaw, pitch 0 | House sets it once |
| Stay down | tabletop underside is at 14/16 = 0.875; crouch needs 1.5; so `updatePlayerPose` returns SWIMMING every tick, on the server and in the owner's client | **vanilla** |
| Seen by others | `DATA_POSE` entity data | **vanilla** |
| Out | crawl out between the legs; the first tick the body is where crouching or standing fits, vanilla raises it | **vanilla** |

Why the body fits [code + derived]: `house/HouseholdFurnitureBlock.java:58-59` overrides the formica table's boxes with the
comment "Leave just over a player's width between the inner edges of the four legs": top `{0,14,0,16,16,16}`, four legs one
pixel thick at 2-3 and 13-14. Clear width between legs is 10/16 = 0.625 against a 0.6 body; clear height is 0.875 against a
0.6 crawling body. `CHESS_TABLE` keeps the old 2-pixel legs (`:49`, gap 8/16 = 0.5): **a reader cannot pass between a chess
table's legs** [derived]. `WALNUT_DESK`/`READING_DESK` have a pedestal (`:48`): no crawl space.

What is **not** there:

- No record that the reader is under a table. No flag, no map entry, nothing a threat could ask.
- No hint or sound on entering; the only text is the one-off `HINT_TABLE` (`:17-18`) "There is room under a table for someone
  crouched at its edge. The furniture round it can be dragged.", told once per reader (`TOLD+p.getUUID()`, `:65-68`).
- No gametest found for entering the crawl: `gametest/DomesticLivesTests.java` contains no pose assertion (grep for
  `getPose`, `SWIMMING`, `crawl` in that file finds nothing), only the hint test at `:159`.

Interlocks with dragging [code]: a table with someone under it cannot be moved ("Something's in the way.":
`TraceRooms.seated(l,at)||Occupancy.anyone(l,at)||!l.isEmptyBlock(at.above())`, `:72-74`); nothing can be pushed onto an
occupied cell (`Occupancy.anyone(l,to)`, `:79`); only the students' free-standing table moves at all, never joined tables
(`:71`). `labyrinth/DomesticDisturbances.java:45` will not topple a piece with any living entity within 0.15 of its cell.

### 3.3 The duct crawl

`labyrinth/DomesticDuct.java` (87 lines; "A low hatch on the inside of two homes. Real cells through the existing solid hall
wall.").

- Two of the four homes have one [code `:17-23`]: `family` -> `Route((-7,0,-24), EAST, 6)`, `drinker` ->
  `Route((-4,0,-24), SOUTH, 4)`. `students` and `grandmother` have none.
- `prepare` (`:28-36`) shows a `WAXED_CHISELED_COPPER` hatch in the home's wall once the home has "bled in"
  (`DomesticLives.java:188,243` call it).
- First click on the hatch from inside (`:68-73`) opens it: `open` (`:37-58`) clears `length` cells to air, **one block
  high**, and puts a `WAXED_CUT_COPPER` lip over the first and last cell. Message: "The copper lip is low. Crouch, and you
  could crawl through." A refused opening says "Something's blocking the vent." State `key+":duct"` is saved, shared by all
  readers.
- Entering (`:75-83`) [code]:

```java
int end=at.equals(b.offset(route.at(0)).above())?0:at.equals(b.offset(route.at(route.length()-1)).above())?route.length()-1:-1;
if(end<0)continue;
if(!p.isShiftKeyDown()){PuzzleRooms.say(p,"The copper lip is low. Crouch, and you could crawl through.");return true;}
var entry=at.below();
if(!p.blockPosition().equals(b.offset(route.at(end==0?-1:route.length())))||p.getForcedPose()!=null||p.isPassenger()
        ||!p.onGround()||!l.isEmptyBlock(entry)||Occupancy.anyone(l,entry))return true;
p.setPose(Pose.SWIMMING);
p.teleportTo(l,entry.getX()+.5,entry.getY(),entry.getZ()+.5,p.getYRot(),0);
```

  So: crouch, click the **lip above either end**, while standing exactly in the cell outside that end, on the ground, with no
  forced pose, and with the entry cell empty of blocks and bodies. Same mechanism as the table: one `setPose`, one teleport,
  then vanilla.
- Release: none written. The reader crawls the 6 or 4 cells and stands up by vanilla rule in the hall or the home.
- It is reached through `labyrinth/ServiceCut.java:87` (`if(DomesticDuct.use(p,hit))return true;`), which is first in the
  right-click chain (section 3.6). `ServiceCut` itself (the maze's maintenance cut) is a two-block-high passage, not a crawl.
- Tested only as far as the opening: `gametest/DomesticLivesTests.java:84-95` clicks the hatch and asserts the low passage
  exists and "comes out in the real hall". **No test enters it.**

### 3.4 The yard crawl (the House's own leased crawl)

`labyrinth/YardCrawl.java` (65 lines; "A voluntary crawl at a real one-block culvert. Normal movement does the crossing.").
Places [code `:25`]: `YARD_DITCH`, `YARD_DITCH_FLOOD`, `TruantYard.SHED` (= `TRUANT_SHED`), all `Kind.GRAY`
(`labyrinth/LabyrinthPlace.java:573, 608, 584`), only in `HouseDimensions.OUTSIDE`.

| Step | Code |
|---|---|
| Lease record | `private record Lease(ServerPlayer player,Pose forced,Pose pose){}` in `Map<UUID,Lease> ACTIVE` (`:23-24`) |
| Take | `:32-36`: store the previous forced pose and pose (once), then `p.setForcedPose(Pose.SWIMMING);p.setPose(Pose.SWIMMING);p.refreshDimensions();HousePackets.send(p,new YardCrawlPayload(true))` |
| Who takes | a hand on the pipe lip (`labyrinth/YardBlock.java:105`, "You get down onto the dry concrete lip."), Truant's hatch (`labyrinth/TruantYard.java:108`), the flood carrying a reader in (`labyrinth/YardFlash.java:106`), and automatically each tick: inside the pipe, or `p.isShiftKeyDown()&&atMouth(p,b)` (`:51-52`) |
| Hold | server: forced pose. Owning client: `client/YardCrawlClient.java:17-23` sets the same forced pose on `mc.player`, with a 30-tick lease that the server refreshes every 10 ticks (`:60`) |
| Release | `:57-59`: not in the zone **and** a standing box (0.6 x 1.8 from `y+.01`) has `noCollision` -> `clear(p)`: restore `old.forced()` / `old.pose()`, `refreshDimensions`, payload(false) (`:38-42`) |
| Clean-up | dead or replaced player object (`:45`), logout (`:63`), server stop (`:64`), `YardConnectors.java:111` (`clearAll`) |
| Tests | `gametest/YardConnectorTests.java:47-61` (take, lost lease reacquired inside the pipe, restore at both mouths), `gametest/TruantYardTests.java:73-76`, `gametest/YardFlashTests.java:60` |

There is no occupancy rule in the culvert: two readers can be leased at once and nothing stops them being in the pipe
together.

### 3.5 Contrast: crawls that are not the House's

| Crawl | Where it works | Gate | Note |
|---|---|---|---|
| `labyrinth/CampBedCrawl.java` (under a bunk) | vignette CAMP_BLOOD | `LiteraryVignettes.participant(p)` and `LiteraryVignettes.inside(p,LabyrinthPlace.CAMP_BLOOD)` (`:26-27`) | Lease in a `WeakHashMap<ServerPlayer,Lease>`; `under(p)` (`:20-25`) is a pure geometry test; cleared on death, logout, dimension change (`:36-38`); client `client/CampBedClient.java` also checks the OUTSIDE dimension. Started by clicking the bed (`labyrinth/CampDecorBlock.java:49-50`). |
| `labyrinth/ElkHunt.java:213-220` (`crawl`) | vignette ELK_CARCASSES | map zones `ElkCarcassMap.crawlZone / inHollow / nearPorthole` | crouch in front of the pile to get down |
| `labyrinth/StelaPassage.java:243-276` | **the reader's own world only**: `if(!HouseDimensions.ownWorld(l)){line(p,"Nothing here gives to it.");...}` (`:123`) | passage cells of an opened stela passage | reuses `YardCrawlPayload`; a bleed-out to the overworld, not to the House |
| `CaverVignette.java:282-292`, `LiteraryVignettes.java:573-580`, `PortholeCrawl.java`, `EndingKeepsakes.java:121-129`, `PeopleLights.java:266,396,427,759-764,950`, `TheListBody.java:173,191,452,458`, `LowryBeat.java:206`, `LowryBlows.java:245-261`, `LowrySnow.java:135,153,206`, `LowryPick.java:205`, `CabinBargain.java:369,386`, `CanoeRiderPose.java:20-22` | vignettes (and the ending) | each its own | several set and clear a forced pose with **no lease** (they write `setForcedPose(null)` on release) |

`house/` contains no `setForcedPose` at all (full grep, 2026-12-20).

### 3.6 How a click gets there

`house/HouseSitting.java:137-153` [code]: a server-side `RightClickBlock` handler, main hand, **empty item stack**, a
`ServerPlayer`. It tries, in order, `ServiceCut.handle` (which tries `DomesticDuct.use` first), `DomesticSearch.handle`,
`DomesticChairs.handle`; the first to return true cancels the click with SUCCESS. After that: `if (player.isShiftKeyDown())
return;`, then sitting (`sit(player,pos)`, one `SeatEntity` per block).

The handler is global: it runs for every such click anywhere on the server. Each verb gates itself: INTERIOR dimension plus
the homes' coordinates. **None of them asks `LabyrinthPlace.Kind`.**

### 3.7 Two readers at once

| Situation | What the code does | Where |
|---|---|---|
| Two readers want the same table cell | second is refused silently (`Occupancy.anyone(l,at)` -> `return true`, the click is consumed) | `DomesticChairs.java:55-56` |
| A reader is under the table, another drags it | refused, "Something's in the way." | `DomesticChairs.java:72-74` |
| Another reader pushes a chair onto the cell | refused (`Occupancy.anyone(l,to)`) | `DomesticChairs.java:79` |
| Two readers enter the duct from the same end | second refused while the first is still in the entry cell; allowed as soon as the first has moved one cell on | `DomesticDuct.java:79-80` |
| Two readers enter the duct from opposite ends | **nothing handles it.** Vanilla players do not block one another (soft pushing only), so they can pass through each other in a one-wide duct. Not tested by me; no test in the repo | - |
| Who sees the crawl | everyone tracking the reader, by vanilla entity data. No per-viewer state | section 2 |
| Yard pipe | leases are per UUID; payload goes only to its own reader; no exclusivity | `YardCrawl.java:23-36` |
| Hints | told once per reader (`TOLD+p.getUUID()` in the shared tag) | `DomesticChairs.java:65-68`; test `DomesticLivesTests.java:159` |
| Duct opened / table moved | shared world state for everyone (`key+":duct"`, `key+":chairs"`) | `DomesticDuct.java:70`, `DomesticChairs.java:91-94` |

`labyrinth/Occupancy.java` (33 lines) is the shared rule ("nobody is ever moved or shut in to make room"):
`anyone(ServerLevel,AABB)` = any alive, non-spectator `LivingEntity` that is not an armour stand (`:18-20`), with overloads
for one cell (`:22`) and many cells (`:24`); `traps(l,at,state)` (`:26-30`) tests a new collision shape against bodies;
`set(...)` (`:32`). Sixteen call sites.

### 3.8 How much crawling one world actually has

The table and duct exist only inside the four homes, and a world does not get all four [code]:

| Home | Hall (all `Kind.GRAY`, `labyrinth/LabyrinthPlace.java:147, 151, 155`) | Formica table | Duct |
|---|---|---|---|
| family | STRAIGHT_HALL | two cells side by side (`labyrinth/DomesticLives.java:101`), joined, not movable | yes, 6 cells (`labyrinth/DomesticDuct.java:19`) |
| students | BENT_HALL | one, the only movable table (`DomesticLives.java:116`) | no |
| drinker | BENT_HALL | none found (the only literal placements are `:101, 116, 139`) | yes, 4 cells (`DomesticDuct.java:20`) |
| grandmother | CROSS_HALL | one (`DomesticLives.java:139`) | no |

`DomesticLives.selection(seed)` (`labyrinth/DomesticLives.java:31-36`) fixes **one** home per world, and with a one in four
chance a second one in a different hall ("A fixed discovery for this world, rather than extending most ordinary snippets").
Both verbs also require that home's state key to be set and not joined (`DomesticChairs.java:51`, `DomesticDuct.java:67`).
So in most worlds the whole House offers one table cell or pair to get under, or one duct, and nothing else. The yard
culvert and Truant's shed hatch are the only other low spaces. "Dense" starts from very little.

---

## 4. The four GRAY places with crawl-sounding names

| Place | Declared | Built / run by | What it really is | Any pose or crawl code |
|---|---|---|---|---|
| LOW_LINTELS | `labyrinth/LabyrinthPlace.java:767` (`Kind.GRAY`) | `labyrinth/HallwayVariants.java:329-335` (`lintels`), passage helper `:72-77` | four 14-high chambers joined by openings 3 wide and **2 blocks high**. Gametest `lowLintelsFitAStandingBody` (`gametest/HallwayVariantsTests.java:169`) asserts a standing body passes | none. No controller, no hazard. It counts as an `ordinary` corridor (`LabyrinthPacing.java:23-24`), so hall walkers can appear in it |
| VENT_ROOMS | `LabyrinthPlace.java:431` | `labyrinth/DraftRooms.java:114+` (`buildVents`) | an air and draught puzzle: grate, louvre, seam door | none (no `crawl`, `Pose`, or crouch test in `DraftRooms`) |
| RETURN_AIR | `LabyrinthPlace.java:554` | `labyrinth/ServiceHazards.java:55-78` (`returnAir`) | vents shove readers sideways unless they crouch: `if (reader.isShiftKeyDown() \|\| !reader.getBoundingBox().intersects(draft)) continue;` (`:71`) | crouch is a brace, not a crawl |
| COMPRESSION_PASSAGE | `LabyrinthPlace.java:83` | `labyrinth/LabyrinthHazards.java:144-150` (build), `:433-478` (`tickCompression`), `:480-522` (`closeLayer`, `pressure`) | walls close in two layers from the sides; a cell with a reader in it is skipped and the reader is hurt and pushed to the centre | none. A sideways squeeze only. Variant CORNER_PRESSURE (`LabyrinthPlace.java:283`) is handled in `HazardVariety` |

So "squeezing" in the House today means: being pushed by air (RETURN_AIR), being pressed by walls (COMPRESSION_PASSAGE),
and three real low spaces (table, duct, yard pipe).

---

## 5. Reverse sight: `house/HouseWatchers.java`

This class answers "does a **reader** see this point?". The House changes only what nobody watches. It is not a threat's
eyes. 65 lines, read in full [code]:

- `RANGE = 48`, `VIEW_CONE_COS = 0.26` (about 75 degrees off the look direction).
- `sees(player, point, target)` (`:43-64`): false for a spectator or a sleeper; false beyond 48; **true inside 1.5 blocks
  whatever the facing** ("Close enough to notice without looking."); false if `getLookAngle().dot(dir) < 0.26`; then a
  `ClipContext.Block.VISUAL` raycast from the reader's eye: true on MISS, or when the block hit is within Manhattan distance
  1 of the target.
- `isWatched(level, pos | point)` (`:28-41`): any player in that level sees it.
- No light term. The reader's pose matters only because it moves the eye (0.4 when crawling).

Users on the House side (all "act only when unwatched"): walker spawn and leave (`labyrinth/HallWalkers.java:203-212`), the
Mother's body and lurk spots (`labyrinth/MotherOfStrays.java:919, 956-960, 1009-1011`), ambient encounters
(`labyrinth/LabyrinthEncounters.java`), home disturbances (`labyrinth/DomesticDisturbances.java:45`), home glimpses
(`labyrinth/DomesticGlimpses.java:70, 77`), the moving threshold (`labyrinth/LabyrinthHazards.java:386, 393`), lights taken
(`labyrinth/LabyrinthLighting.java:430, 464, 497`), traces (`labyrinth/TraceRooms.java:380, 390`), navigation aids
(`labyrinth/NavigationAids.java:182-183`), the manor's shifts (`house/HouseShiftEffects.java:125`,
`house/HouseBetweenRoom.java:260`).

Why this matters for hiding [derived]: a reader who hides also changes what they watch. Under a table the eye is at 0.4 and
still sees most of the room. Inside a shut wardrobe the VISUAL raycast would stop at the door, so the House would treat that
reader as watching nothing: walkers may be put in, furniture may topple, the Mother may move. That is probably wanted, but
it is a consequence the design should choose, not discover.

---

## 6. Hiding in the House today

**Finding: there is no concealment rule on the House side.** Nothing in GRAY places or in `house/` asks whether a reader is
under furniture, inside a wardrobe, behind something, or in the dark. What does exist is listed here in full, so the design
can see what it would be extending.

### 6.1 Every House-side place where posture, stillness or cover changes an outcome

| Where | Place | Exact condition | What it changes | Concealment? |
|---|---|---|---|---|
| `labyrinth/RoomAbove.java:89-98`, `:133-143` | GRAY ROOM_ABOVE (`LabyrinthPlace.java:778`) | `p.isCrouching()`; "still" = moved less than 0.05 blocks in a tick (`last.distanceToSqr(p.position())<.0025`) counted in `STILL_FOR`; `STILL=200` (`:43`) | "Crouching keeps them off however long the reader keeps still; only a knock brings them over a crouching reader." (`:93`). Standing still 200 ticks draws the chair up overhead. Per-reader `Occupant` (`OCCUPANTS` map, `:116`) | **The nearest thing to it.** Crouch = not followed |
| `labyrinth/YardWind.java:102-108` (`sheltered`) | GRAY YARD_WINDBREAK (`LabyrinthPlace.java:606`) | crouched in a rut (`p.isCrouching()&&r.y<-.4&&...`), **or** a COLLIDER raycast 4 blocks upwind from the reader's eye hits a block that is not spruce leaves | the wind does not take them (`:124`) | The House's one "behind something" test: directional, by a short ray from the reader |
| `labyrinth/ServiceHazards.java:71` | GRAY RETURN_AIR | `reader.isShiftKeyDown()` | not pushed by the draught | brace |
| `labyrinth/HazardVariety.java:148` | GRAY hazard variants | `r.player.isShiftKeyDown()\|\|grip` | holding on | brace |
| `labyrinth/HouseCarry.java:42-45` | whole INTERIOR dimension | a reader makes footsteps for **other readers** unless `!p.onGround()\|\|p.isShiftKeyDown()\|\|p.isPassenger()\|\|p.isSilent()\|\|p.isSwimming()\|\|LabyrinthDoors.isBusy(p)`; moved `d>.16&&d<16` (squared) in 10 ticks | crouched movement is silent to peers through walls | noise between readers. Note `isSwimming()` is the water flag: **a crawler not holding shift still counts as a walker** [derived from vanilla] |
| `labyrinth/HouseCarry.java:22-32` (`scrape`) | wherever furniture is dragged (`DomesticChairs.java:88`, `DomesticSearch.java:71`) | heavy / light piece | vanilla hostiles **already targeting the mover** and without line of sight within 10 / 6 blocks walk to the spot; `HallWalkers.heard` (reach 24 / 14) | the only "noise brings them" hook |
| `labyrinth/HollowayHalls.java:61`, `HallWalkers.java:67` | corridors | both hands empty for `HANDS=40` ticks | he gives his warning | "show your hands", the opposite of hiding |
| `labyrinth/DoorSounds.java:243-245` | doors | crouch and aim at the wood | listen at a door | verb |
| `labyrinth/FireDoors.java:116-122` (`facing`) | GRAY FIRE_DOORS | crouch, empty hand, within 1.8 x 2.1, facing the door | peek / hold | verb |
| `house/HomeKnocking.java:88` | manor | `player.isCrouching()` within 3.5 blocks of the wall | "Listened" | verb |
| `house/ExpeditionInquiry.java:72`, `labyrinth/NavigationAids.java:105`, `labyrinth/TraceRooms.java:212`, `labyrinth/DeliveryPassage.java:194`, `labyrinth/DomesticSearch.java:91` | House | shift held | modifies an interaction | no |

### 6.2 Things that look like hiding but are not

- `HallWalkers.hidden(...)` (`labyrinth/HallWalkers.java:203-211`) and `DomesticDisturbances.hidden(l,at)`
  (`labyrinth/DomesticDisturbances.java:45`) both mean **hidden from the readers** (a spot nobody watches). A new
  reader-is-hidden predicate should not reuse the name.
- Darkness is the House's tool, not the reader's cover. No threat reads the light at the reader. `MotherOfStrays.lurkSpot`
  reads block light at **her own** candidate spot (`labyrinth/MotherOfStrays.java:1007, 1016`). `DarkHalls.takeTorch`
  (`labyrinth/DarkHalls.java:198-204`) and `LabyrinthLighting` (`:430-497`) remove the reader's lights when nobody faces them.
- Wardrobes open and shut (`labyrinth/UncannyFurnitureBlock.java:59-71`) and their tops can be searched
  (`labyrinth/DomesticSearch.java:60, 77-79`), but there is no way to get inside one.
- `house/WardrobeBlock.java` (38 lines) is only the visual state of the Hide and Clap wardrobe (`house/HouseBlocks.java:104`),
  placed by `labyrinth/HideAndClap.java:461-465`. HIDE_AND_CLAP is `Kind.ONE_SHOT` (`labyrinth/LabyrinthPlace.java:49`), a
  vignette, and its header says the reader is the blindfolded seeker ("verb: following claps blindfolded"), not the one
  hiding. It is not a House verb and not a reader-hiding mechanic.
- `house/ForestCoverBlock.java` ("Low foliage with 1.75 blocks of clearance: crouching fits, standing does not.") is the
  cover block of the Carcass hunt, a vignette.

---

## 7. How each House threat decides whether it can see or reach a reader

| Threat | Where | Who counts as a reader | How it sees / finds | Distance | Line of sight | Facing | Light | Pose | Harm |
|---|---|---|---|---|---|---|---|---|---|
| **Holloway in a corridor** (`labyrinth/HollowayHalls.java`) | `LabyrinthPacing.ordinary` corridors from deep halls, INTERIOR (`HallWalkers.java:135`) | `HallWalkers.readers` (`HallWalkers.java:213-217`): alive, not spectator, INTERIOR, `placeAt==place` | `:38` | 12 (`HOLLOWAY_SEES`) | reader's eye to his eye, COLLIDER (`p.hasLineOfSight(a)`) | none | none | only through eye height | none: his bolt has `setBaseDamage(0)` (`:147`) |
| **Truant in a corridor** (`labyrinth/HallWalkers.java`) | same corridors from depth 3 | same | a "meeting" needs sight (`:241`); his turns do not | 12 for a meeting | `p.hasLineOfSight(a)` for the meeting only | follow turn stops when the reader looks (`HouseWatchers.sees`, `:365`) | none | none | COVER turn: BLINDNESS (`Truant.COVER_DARK`) and MOVEMENT_SLOWDOWN 3 (`Truant.WRIST_HOLD`) at 2.2 blocks (`:349-353`) |
| **Truant in his own places** (`labyrinth/Truant.java`) | GRAY TRUANT_DOOR / LEDGE / LAMP and satellites | everyone alive and not spectator in the place (`:155-158`) | no targeting sight test | - | `sawTruant` at 8 blocks with LOS (`:203`) | being looked at stops him (`lookingAt`, `:709`; `TURN_BACK`, `:735-736`) | none | none | the shove on the ledge (`:716-766`) |
| **The Mother, owed** (`labyrinth/MotherOfStrays.java`) | anywhere in the INTERIOR level where `placeAt != null` | the debtor (`owed`, `:776`) | she knows where the debtor is | leaves cover within 26 (`:928`), reclaims within 5 (`:783`) | none for finding. Reverse sight for her own movement | she freezes while watched (`:934-938`) | at her own spot only | none | `Math.min(6, health-1)` and items taken (`:835-836`) |
| **What comes down the fire-door corridor** (`labyrinth/FireDoors.java`) | GRAY FIRE_DOORS | readers in the room | not an entity | by `z` only (`:308`) | none | none | none | none | `thrown` (`:311`), `Math.min(THROW, health-1)` at `:314` |
| **The room above** (`labyrinth/RoomAbove.java`) | GRAY ROOM_ABOVE | readers on the path | follows position | - | none | none | none | **crouch** and stillness (section 6.1) | atmosphere only (not determined beyond what was read) |
| **Dark halls** (`labyrinth/DarkHalls.java`) | GRAY DARK_* | - | no body that sees | - | - | lights taken only outside every reader's view cone (`:202`) | - | - | none found |
| **Ambient Mother and strays** (`labyrinth/LabyrinthEncounters.java`) | eligible places | - | placed where unwatched (`:85-87`) | - | - | - | - | - | none |
| **Vanilla hostiles** | wherever they exist | vanilla targeting | vanilla | vanilla | vanilla | vanilla | vanilla | vanilla crouch rules; `Artifacts.seen` halves visibility for a crouched carrier of the hunter's tag (`labyrinth/Artifacts.java:216-218`) | vanilla |
| **The manor** (`house/`) | - | - | no hunter. `house/` has no `hasLineOfSight` and no `.hurt(` call (grep) | | | | | | |

`labyrinth/MotherCollection.java` holds her ledger (debt, corruption, hunger ticks). A grep for sight, pose or light
conditions in it found none.

### 7.1 The exact lines

Holloway (`labyrinth/HollowayHalls.java:36-41`):

```java
// Who he has seen: anyone close enough who can see him and whom he can see.
ServerPlayer watching=null;
for(var p:readers){boolean sees=p.distanceToSqr(a)<=HallWalkers.HOLLOWAY_SEES*HallWalkers.HOLLOWAY_SEES&&p.hasLineOfSight(a);
    if(sees&&w.seen.add(p.getUUID()))greet(a,w,p,data);
    if(w.seen.contains(p.getUUID())&&(watching==null||p.distanceToSqr(a)<watching.distanceToSqr(a)))watching=p;}
if(watching==null){patrol(l,a,w,now);return;}
```

`w.seen` is never emptied while the walk lasts: **once seen, always tracked**, and he "faces them from now on" (`:42-43`).
A reader who took from his camp gets the aimed crossbow, and he leaves if they come within `TOO_CLOSE=4` (`:45-47`). When
nobody is seen he patrols doors, and a noise takes priority (`:65-71`):

```java
if(HallWalkers.listening(w,now)){
    // He leaves the door he was counting and comes as near the sound as the corridor lets him, and stands facing it.
    a.gesture(0);Truant.walkClear(a,w.noise,HallWalkers.WALK*1.2);Truant.face(a,w.noise.add(0,1,0));
    if(!w.noiseSaid){w.noiseSaid=true;a.say(HollowayHallTexts.SCRAPE);}
    return;
}
```

Hearing (`labyrinth/HallWalkers.java:120-127`; `NOISE_FOR=200`, `:115`; `listening`, `:129`):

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

The only caller is `HouseCarry.scrape` (`labyrinth/HouseCarry.java:30`), so today **only dragged furniture makes a noise a
walker hears**. Footsteps, doors, drawers and the duct hatch do not.

Truant's corridor meeting (`labyrinth/HallWalkers.java:241`):

```java
for(var p:readers)if(p.hasLineOfSight(a)&&p.distanceToSqr(a)<=144){Truant.met(p,a,now);if(w.seen.add(p.getUUID()))LabyrinthData.get(p.server).sawTruant(p.getUUID());}
```

His cover turn (`:347-354`), which uses position and distance only:

```java
if(w.stage==0){Truant.walkClear(a,lead.position(),WALK*1.2);Truant.face(a,lead.getEyePosition());
    if(lead.distanceToSqr(a)<=2.2*2.2){w.stage=1;w.stageAt=now;Truant.gesture(a,Truant.REACH);Truant.say(a,TruantTexts.WRIST);
        lead.addEffect(new MobEffectInstance(MobEffects.BLINDNESS,Truant.COVER_DARK,0,false,false));
        lead.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,Truant.WRIST_HOLD,3,false,false));
        Truant.harm(lead,"cover","Covered");}
```

His follow turn (`:361-375`): he stops while `HouseWatchers.sees(lead,a.getEyePosition())`; otherwise
`if(listening(w,now)){Truant.walkClear(a,w.noise,WALK*1.1);...}` (`:372`) and
`if(lead.distanceToSqr(a)>7*7){Truant.walkClear(a,lead.position(),WALK*1.1);...}` (`:373`). His corner (`:380-423`) is chosen
where the **reader's** eye has no COLLIDER sight of the cell at +1.6 and +0.9 (`:415`), and he ducks back when
`lead.distanceToSqr(w.corner)<3*3||sight(l,lead.getEyePosition(),w.corner.add(0,.9,0))` (`:392`).

How walkers move (`labyrinth/Truant.java:257-265`, `walkClear`): no pathfinding. One straight step toward the target, then
x only, then z only, each taken only if his standing box does not collide. Consequences [derived]:

- A walker can never enter a table's cell or a one-high duct; he stops against furniture and walls.
- The cover turn's `2.2`-block test has no wall test. A reader lying in the duct, which runs through the hall wall, or under
  a table by a partition, can be "reached" through the wall if he gets within 2.2 blocks on the other side. Untested.

The Mother (`labyrinth/MotherOfStrays.java`): `owed = collection.debt(uuid) != null && !here && !collection.salved() &&
!collection.banished()` (`:776`). `follow` stops only when not owed, not in the house level, or spectator (`:917-923`).
At `hungerTicks() >= 4200` and within 26 blocks: `mother.getNavigation().moveTo(player, 1.0D)` ("Only after a spoken warning
and three and a half active minutes does she leave cover to reclaim.", `:928-932`). Reclaim when
`follower.distanceToSqr(player) < 25.0D` (`:783-785`). Her lurk spot needs `LabyrinthPlaces.placeAt(origin, feet) != null`
(`:1000-1001`), block light at most 4 (2 when corrupted) (`:1007`), not watched at three heights (`:1009-1011`), and is
scored for cover and for being out of the debtor's sight (`:1012-1016`). **There is no place-kind test**: she follows a
debtor into any labyrinth place in the INTERIOR level. `labyrinth/MotherEntity.java:49` has one goal,
`LookAtPlayerGoal(this, Player.class, 48.0F)`.

Fire doors (`labyrinth/FireDoors.java:308`):

```java
for(var p:readers){int rz=z(b,p);if(rz<=next&&next-rz<=1)thrown(l,b,room,p);}
```

`z` only. The side bay gives no cover today.

---

## 8. What a general "hidden" rule would need

Facts first, then the shape they point to. The shape is a suggestion; the facts are what constrain it.

### 8.1 Geometry facts [derived unless marked]

| Question | Answer | Basis |
|---|---|---|
| Does a table hide a reader from a raycast? | **No.** With the viewer's eye at height E and the reader's eye at 0.4 in the cell centre, the ray passes under the 0.875 tabletop edge when the viewer is farther than (E - 0.4) / 0.95 blocks: about 1.19 for a walker (E about 1.53) and 1.28 for a player (1.62). Only a viewer standing right at the table loses sight | table boxes `house/HouseholdFurnitureBlock.java:59`; actor size `.sized(.6F,1.8F)` at `labyrinth/LiteraryRegistry.java:119` (default eye 0.85 x height; role overrides exist at `labyrinth/LiteraryActor.java:364`) |
| So what does Holloway do today with a reader under a table 6 blocks away? | sees them (`HollowayHalls.java:38`), greets, faces them for good | above |
| Which tables can be crawled under? | `FORMICA_TABLE` only (0.625 between legs). `CHESS_TABLE` 0.5: no. Desks have a pedestal: no. `UncannyFurnitureBlock.Kind.TABLE` is a centre pedestal (`labyrinth/UncannyFurnitureShapes.java`, `case TABLE`): no. `COFFEE_TABLE` top at 9/16: no | shapes |
| Can a body be inside the home wardrobe? | Interior 0.75 x 0.75. A shelf at 0.4375 to 0.5 spans it. Headroom above the shelf 1.4375 (rail at 1.6875). Crouching needs 1.5: **only a crawling body fits, lying on the shelf.** Standing (1.8) would fit floor to top (1.875) only if the shelf had no collision | `labyrinth/UncannyFurnitureShapes.java`, `case WARDROBE` |
| Can the door be shut on someone inside, and opened from inside? | The closed door box is at z 2 to 3 pixels and does not overlap a body centred in the interior. The toggle refuses only when the **added** collision would hit a living entity (`labyrinth/UncannyFurnitureBlock.java:63-67`). So yes on paper. The open door swings into the next cell, so anyone standing there blocks the opening | code + shapes |
| How would a reader get in? | Not by walking: vanilla never lowers a player to enter a low space. It needs the table's trick (set pose once, teleport), a forced pose, or a seat (`house/HouseSitting.java` uses `SeatEntity`) | section 2 |
| Is "behind a dragged piece" a raycast fact? | Rarely. Movable kinds are `CANE_CHAIR, KITCHEN_STOOL, GREEN_ARMCHAIR, FLORAL_ARMCHAIR, FORMICA_TABLE` (`labyrinth/DomesticChairs.java:19-24`), none taller than one block. They cannot break eye-to-eye sight to a standing (1.62) or crouching (1.27) reader | shapes |
| What does a reader's cover do to reverse sight? | Under a table the eye still sees out. In a shut wardrobe the VISUAL ray stops at the door: the House counts that reader as not watching (except inside 1.5 blocks, `house/HouseWatchers.java:54`) | section 5 |

**Conclusion: concealment must be an explicit state, decided by geometry and posture around the reader, not by a ray from
the threat.** Every vignette model that works does it that way (section 9).

### 8.2 What the state has to hold (per reader)

| Piece | Why | Existing pattern to copy |
|---|---|---|
| Cover kind: under a table, inside a wardrobe with the door shut, in a duct, low behind a piece, none | the threat needs a yes/no it cannot get from a ray | geometry test like `CampBedCrawl.under` (`labyrinth/CampBedCrawl.java:20-25`): pose SWIMMING, `getBbHeight() <= .7`, body box under the piece's roof box and overlapping it in x and z |
| Stillness counter | "under a bunk only stillness hides a reader" | `RoomAbove` `LAST` / `STILL_FOR` maps (`labyrinth/RoomAbove.java:139-141`) |
| Movement this tick, noise tier | hearing | `Stillness.noise` tiers (section 9) |
| Seen going in ("betrayed") | hiding in plain view of the hunter must not work | `ElkHunt` `ElkBetrayed` (section 9) |
| Last known point per threat | replaces "he knows where you are" | `CarcassHunt.remember` (section 9) |
| Entered-at tick | feedback, hints, tests | - |

A per-viewer question on top of it: `canSee(threat, reader)` = not concealed, or within touch distance, or betrayed, or
moving close by; then the threat's present test (distance, raycast), optionally with a shorter range when crouched.

### 8.3 Where it would live, and the gate

- **Package and style.** Next to its neighbours in `labyrinth/`: `Occupancy` (public final, static), `HouseCarry`,
  `DomesticDuct` (package-private `final class`). The House's verbs and the corridor walkers are all in `labyrinth/`;
  `house/` holds the manor, `HouseWatchers` and the click dispatch. A class beside `Occupancy` is the natural home, with the
  manor calling into it the way `house/HouseSitting.java:140-142` already calls `labyrinth` handlers.
- **The gate has to be about place, not block.** `FORMICA_TABLE` is placed by the hall fragments' dresser (`house/HouseFurnishings.java:97-102`, `dressFragment`: in package `house`, but it dresses `LabyrinthDomestic` fragments in halls, not the manor's rooms),
  the homes (`labyrinth/DomesticLives.java:101, 116, 139`), two more room builders whose exact place I did not check (`labyrinth/QuietRooms.java:270`,
  `labyrinth/UncannyRooms.java:273`), and by about twenty other builders, most of them vignette sites by name, not each checked (`BorrascaHomes`, `DevilsRockHouse`,
  `FeetUpRooms`, `LiteraryRooms`, `WhaleInstitute`, ...). The wardrobe kind likewise (`LodgingSite`, `PellHouse`,
  `LakeHouseStory`, `SitterSite`, `GuestSite`, `ChildRoom`, `WheelHouse`, ...).
- **What a correct gate looks like** [code facts]:
  - `LabyrinthPlaces.placeAt(origin,pos)` (`labyrinth/LabyrinthPlaces.java:252-262`) is by position only and also resolves
    private scene copies (`SceneInstances.placeAt`, `:261-262`).
  - The dimension must be checked separately, as `Truant.placeOf` does: `TruantPlaces.is(place) &&
    p.level().dimension().equals(NovelRooms.dimension(place))` (`labyrinth/Truant.java:155-157`); `NovelRooms.dimension`
    is at `labyrinth/NovelRooms.java:24`.
  - `LabyrinthPlace.isGray()` (`labyrinth/LabyrinthPlace.java:1001-1003`) and `isVignette()` (`:910-912`). The two HALLWAY
    places and seven INTERLUDE places are **neither**: the gate must name its choice for them.
  - The manor is where `placeAt` returns null. Helpers that exist: `HouseLayout.isInsideDomesticVolume`
    (`house/HouseLayout.java:365`), `HouseLabyrinth.isBeyondThreshold` (`house/HouseLabyrinth.java:42`). Which exact
    predicate means "in the manor" was not determined here.
- **Direction of calls.** The rule may be consulted by House threats only. No vignette may call it, and it may call no
  vignette predicate. The vignette code in section 9 is to be imitated, not linked.
- **A second gate at the door.** Any per-reader House state (a lease, a hidden flag, a "betrayed" mark) has to be dropped
  when the reader's place stops being a House place, on dimension change, death and logout, so nothing of it is live inside
  a vignette. `YardCrawl` clears on leaving its places (`labyrinth/YardCrawl.java:56`), logout and stop (`:63-64`);
  `CampBedCrawl` on dimension change and death as well (`labyrinth/CampBedCrawl.java:36-38`).

### 8.4 Which threats would have to consult it

| Consult point | Today | With a hidden rule |
|---|---|---|
| `labyrinth/HollowayHalls.java:38` | 12 blocks and mutual line of sight | add "and not concealed from him" |
| `labyrinth/HollowayHalls.java:39-40` | `w.seen` never forgets | decide whether a concealed reader drops out of `watching` after a while, else hiding after being seen does nothing |
| `labyrinth/HollowayHalls.java:65-71` | walks to a noise and stands | already the right behaviour for "he heard something"; a search of nearby cover would be new |
| `labyrinth/HallWalkers.java:241` | a meeting is counted on sight | a reader under a table 10 blocks away is "met" today |
| `labyrinth/HallWalkers.java:349-350` | walks to `lead.position()`, acts at 2.2 blocks, through walls | use a last known point; require that he can actually reach or see |
| `labyrinth/HallWalkers.java:372-373` | follows `lead.position()` beyond 7 blocks | same |
| `labyrinth/HallWalkers.java:392`, `:415` | corner logic by the reader's sight of him | unchanged, but a concealed reader's eye is at 0.4 |
| `labyrinth/HallWalkers.java:120-127` | hears only dragged furniture; skipped if he has line of sight to the mover | more noise sources (steps, drawers, hatch, door) if hiding is to have a cost |
| choice of `lead` in `HallWalkers.step` | not re-read line by line for this map | a concealed reader probably should not be chosen as `lead` |
| `labyrinth/MotherOfStrays.java:928-932`, `:783-785` | navigates to the debtor, reclaims at 5 blocks | the one House threat with real cost; decide whether cover delays her |
| `labyrinth/FireDoors.java:308` | caught by `z` | decide whether the bay or a held door is cover; this hazard is tuned and documented (`docs/FIRE_DOORS_0_4_804.md`) |
| `labyrinth/RoomAbove.java:142` | crouch and stillness already | fold into the same stillness counter, or leave alone |
| `labyrinth/HouseCarry.java:42-43` | crawler counts as a walker unless shift is held | use the crawling pose as well |
| vanilla hostiles | vanilla | `LivingEvent.LivingVisibilityEvent` is the existing hook (`labyrinth/Artifacts.java:216-218`): a House-gated handler could lower visibility for a concealed reader without touching any mob |
| `labyrinth/Truant.java` own places | everyone in the place | not obviously a hiding situation |

### 8.5 Multiplayer

- State is per reader, keyed by UUID, in a static map with the usual clean-up (patterns: `labyrinth/YardCrawl.java:23-24,
  45, 63-64`; `labyrinth/RoomAbove.java:116` and its `LAST` / `STILL_FOR` maps).
- The walker is shared: one `Walk` per place in the static `WALKS` map (`labyrinth/HallWalkers.java:71`), and
  `docs/HALL_WALKERS_0_4_820.md:21` says "Everyone in the corridor sees the same man." Sight therefore has to be answered
  per reader against that one man. A visible friend must not put a concealed reader into `w.seen`, and a concealed reader's
  cover must not be given away because a friend stands beside it: `CarcassHunt.occupiedPeerCover`
  (`labyrinth/CarcassHunt.java:100-103`) is that rule in a vignette.
- One body per cover cell is already the table's rule (`Occupancy.anyone`). Wardrobes need the same.
- Clients: the vanilla-fit kind needs no packet. Any forced-pose kind needs the owner payload and lease
  (`network/YardCrawlPayload.java`, registered at `network/HouseNetwork.java:50`).
- Hints once per reader (`TOLD+p.getUUID()`, `labyrinth/DomesticChairs.java:65-68`); shared world changes (a moved table, an
  opened duct) stay shared.

### 8.6 Interlocks already in place that the rule must keep

| Interlock | Where |
|---|---|
| A piece with a body in its cell is not moved, and nothing is pushed onto a body | `labyrinth/DomesticChairs.java:72-74, 79` |
| A door or lid is not closed onto a body | `labyrinth/UncannyFurnitureBlock.java:63-67`, `labyrinth/Occupancy.java:26-30` |
| The House does not topple a piece with a body at it | `labyrinth/DomesticDisturbances.java:45` |
| No crawl is started while another forced pose is active, while riding, or in the air | `labyrinth/DomesticChairs.java:38, 52`, `labyrinth/DomesticDuct.java:79-80` |
| `Occupancy`'s promise: "nobody is ever moved or shut in to make room" | `labyrinth/Occupancy.java` class comment |

---

## 9. Concealment code inside vignettes: models to imitate, never to call

All of the following belongs to vignettes (CAMP_BLOOD and ELK_CARCASSES are `Kind.ONE_SHOT`, `LabyrinthPlace.java:225, 219`;
GOOD_NIGHT_OUT `Kind.ONE_SHOT`, `:808`; STILLNESS `Kind.ONE_SHOT`, `:413`; THE_LIST `Kind.RECURRING`, `:737`; WORK_PRINT and
DEAD_AIR `Kind.MULTI_VISIT`, `:388, 394`). Under the owner's rule the House may copy the idea and must not link to the code.

| Model | Where | What it does | Worth copying for the House |
|---|---|---|---|
| **`CarcassHunt.concealed`** | `labyrinth/CarcassHunt.java:29-34` | explicit state, no ray: in the pit by coordinates, or `p.isShiftKeyDown()` and pose CROUCHING with a foliage block one or two cells above the head | cover = posture + a named block around the reader. The House equivalent: pose SWIMMING + a table / wardrobe cell |
| **`CarcassHunt.sees`** | `:36-42` | under a bunk: never seen. Concealed: not seen beyond 3 blocks (`a.distanceToSqr(p)>9&&concealed(p,base)`). Otherwise 42 blocks and a COLLIDER ray from his eye to the reader's | the order: cover first, then the ray. And the "touch distance" exception |
| **Carcass hunt hearing** | `:156-158` | "Under a bunk only stillness hides a reader: the boards tell on anyone moving close by." `heard = moved>.004 && (under ? within 6 : (sprinting or not crouched) && within 32 sprinting / 12 walking)` | hiding costs stillness. A crawler who shifts about under the table is heard close by |
| **Last known point** | header `:17` ("Sight and real footsteps leave a last known point, never a hidden live target."), `remember` `:62-67` (`Reader`, `Point`, `Memory=220`), use `:162` | the hunter walks to where he last saw or heard, then searches | replaces `lead.position()` in `HallWalkers.cover` / `follow` and in the Mother's approach |
| **Attack needs sight, or hearing under the bunk** | `:186-187` | `a.distanceToSqr(found)<3.5 && AttackDelay==0 && (sees(a,found) \|\| byEar && CampBedCrawl.under(found))` | being found in cover is a separate event from being seen |
| **`occupiedPeerCover`** | `:100-103`, used `:141` | the hunter does not clear foliage that another reader is hiding in | multiplayer: one reader's exposure must not strip a friend's cover |
| **`CampBedCrawl.under`** | `labyrinth/CampBedCrawl.java:20-25` | pure geometry: pose SWIMMING, height at most 0.7, within the 3 x 3 cells round a bed, body below the bed's roof box (y+0.75 to y+1) and overlapping it | the exact "is this body under that piece" test a table needs |
| **`CampSession.boots`** | `labyrinth/CampSession.java:95-103` | feedback to the hidden reader: boot steps every 8 ticks within 5 blocks, and "His boots go past the edge of the blanket. Keep still." every 80 ticks | hiding needs to be felt: sound and one line, per reader |
| **`ElkHunt.hidden`** | `labyrinth/ElkHunt.java:208-210` | `ElkCarcassMap.inHollow(rel(p, b)) && p.getPose() == Pose.SWIMMING` | zone + pose, two terms |
| **`ElkHunt.sees`** | `:486-497` | not seen if hidden or concealed beyond 3 blocks; range `p.isShiftKeyDown() ? (cover(p) ? 5 : 12) : 28`, cut to 9 while he is busy; a facing cone beyond 5 blocks (`dot < .2`, `.55` when busy); then `killer.hasLineOfSight(p)` | range tiers by posture and cover, a facing cone, attention (busy) |
| **`ElkHunt.cover`** | `:499-503` | the reader's own block is non-air and not full, or leaves above | "standing in something low" as partial cover |
| **Seen going in** | `:535-536` | at the first count of being hidden, if he saw them within the last 60 ticks and is within 12 blocks: `ElkBetrayed` ("he saw where they went") | the rule that stops hiding in front of the hunter |
| **Stillness matures the hide** | `:533`, `:537` | moving resets `ElkHidden`; at 60 he gives up the chase and searches | a reader is not "lost" the instant they duck |
| **Found in cover** | `:513-530` | he crouches at the gap and reaches in, 3 damage per `ATTACK_DELAY`, until the reader gets out | what "found" looks like without pulling anyone out ("nobody is ever moved") |
| **`GoodNightBeast.sees`** | `labyrinth/GoodNightBeast.java:202-213`, constants `:45` | `SIGHT=20`, `QUIET_SIGHT=9` when crouched; needs line of sight; always inside 1.6; a forward cone of 65 degrees; at the edge of the eye (to 110 degrees) only within 7 (3 crouched) or if sprinting; nothing behind | the best directional sight in the codebase. "Someone can get behind it while it is looking the other way." |
| **`GoodNightBeast.listen`** | `:347-360`, constants `:39, 45` | sprinting heard at 14; walking at 7 on hard floors, 3 on wool or moss carpet (by `SoundType`); crouched: nothing; a thrown item landing: 18 | surface-aware footsteps; thrown things as a decoy |
| **Listen, then search cover** | `:376-394` | goes to the sound, stands turning its head for `LISTEN_LEN=40`, then walks round the two nearest pieces of cover (tables, partitions) within 7 blocks and looks behind each | what Holloway could do after `HollowayHallTexts.SCRAPE` |
| **Scent** | `:362-374` | a bleeding reader leaves marks every 10 ticks that last 600 | probably not for the House |
| **`Stillness.noise`** | `labyrinth/Stillness.java:60`, `:102-112` | tiers: `CROUCH=3, WALK=10, JUMP=14, RUN=24, LOUD=48`; zero when not moving | one number per reader per tick that every listener can compare with its distance |
| **The List** | `labyrinth/TheListHunt.java:667`, `labyrinth/TheListSearch.java:129-134`, `labyrinth/TheListDeputy.java:116-121` | range, head-yaw cone, then `hasLineOfSight` | compact facing test |
| **Light** | `labyrinth/TheListBody.java:414` (`lit`: block light at the eye at least 10, or caught in a beam), `labyrinth/TheListRules.java:40` (`holdsLight`) | whether the reader is lit, and whether they carry a light | the only "in the dark" predicates about the reader. Needed if darkness is to count in DARK_* halls, which `LabyrinthPacing.ordinary` includes (`LabyrinthPacing.java:28`), so walkers can appear there (`HallWalkers.java:135`) |
| **`WorkPrint.unseen`** | `labyrinth/WorkPrint.java:471-476` | "while its wearer stands still, nothing that hunts by sight takes them for prey" (40 ticks still) | a stillness gate. **But see section 10**: it is called from another vignette |

A pattern worth keeping from all of them: the predicate is small, static, takes the reader (and a base), and is called from
exactly one `sees` function per hunter. The House has no such single `sees`: section 8.4 lists five separate places.

---

## 10. Things that already cross the vignette door in this area

| Thing | Earned in | Effect | Gate in code | Comment |
|---|---|---|---|---|
| Hunter's tag (`Artifacts.Kind.TAG`) | ELK_CARCASSES | "Low and still, you are twice as hard to notice." Crouched, vanilla `Enemy` lookers see the carrier at half visibility | `labyrinth/Artifacts.java:216-218`: `p.isCrouching() && e.getLookingEntity() instanceof Enemy && carries(p,Kind.TAG)`. **No place or world test** | works wherever a vanilla hostile targets by vanilla rules. It does nothing against `LiteraryActor` walkers. It is the existing "bleed-out as a hiding ability" |
| Initial stone (`Artifacts.Kind.STONE`) | BARN_WELL | "Low gaps are easier going": +0.3 `SNEAKING_SPEED` while pose SWIMMING and not in water | `labyrinth/Artifacts.java:187`. **No `world&&` term**, unlike its neighbours on `:186, 188, 189` | so it speeds the table, duct and yard crawls in the House (a bleed-out), and equally every crawl inside vignettes (Camp Blood bunk, Elk hollow, Caver), if the item is in the inventory there |
| Stela passage | the stela piece | a one-high passage with a leased crawl | own world only: `labyrinth/StelaPassage.java:123` | not the House. Shares `YardCrawlPayload` and the client lease with `YardCrawl` |
| `Keepsakes.unnoticed` | USHER | the undead pass over the carrier | `ownWorld(p)` (`labyrinth/Keepsakes.java:328-330`) | own world only |
| `WorkPrint.unseen` / `DeadAirGame.quiet` | WORK_PRINT, DEAD_AIR | not taken for prey while still / while the breaker is thrown | called from `labyrinth/ElkHunt.java:487` | **one vignette's reward read inside another vignette's hunter.** By the owner's rule that is a bleed in. Outside this assignment; noted for the bleed map |

Whether a reader's inventory (and so these items) is kept on entering a vignette was **not determined** here.

---

## 11. Risks for the planned work

1. **A raycast will not hide anyone under a table.** `HollowayHalls.java:38` and `HallWalkers.java:241` use eye-to-eye
   rays; the tabletop is a 2-pixel slab (`house/HouseholdFurnitureBlock.java:59`). If the hidden rule is "add a ray", the
   feature will appear not to work from more than about a block away [derived].
2. **Shared blocks.** `FORMICA_TABLE` and the `WARDROBE` kind are placed in vignettes as well as the House (section 8.3).
   A verb keyed on the block leaks into every vignette that has one. A shape change made for the House (as
   `HouseholdFurnitureBlock.java:58-59` already did for the table legs) changes collision in those vignettes too.
3. **The present gate is coordinates of four homes**, not a notion of "House" (`DomesticChairs.java:47-51`,
   `DomesticDuct.java:63-67`). Making the verbs dense means replacing it; the replacement must check the dimension as well
   as `placeAt` (`Truant.java:155-157`), and must decide HALLWAY and INTERLUDE places, which are neither gray nor vignette.
4. **Forced poses do not nest.** Leases save and restore "the previous forced pose" (`YardCrawl.java:34, 40`), but several
   vignette users simply write `setForcedPose(null)` on release (`labyrinth/LowryPick.java:205`,
   `labyrinth/LowrySnow.java:206`, `labyrinth/TheListBody.java:458`, `labyrinth/PeopleLights.java:764`,
   `labyrinth/EndingKeepsakes.java:121`). A House lease still live at a vignette's door would be overwritten or wiped
   there, and the House's own guards (`p.getForcedPose()!=null`, `DomesticChairs.java:52`, `DomesticDuct.java:79`) would
   refuse a House crawl while any stale forced pose remains. A forced-pose hide must be released at every place change.
5. **Owner-client desync.** A forced pose is not synced (section 2). Forcing a crawl or crouch on the server where standing
   fits, without the payload and lease, leaves the reader's own client standing. The reverse also holds: the client lease
   lasts 30 ticks after the server stops sending (`client/YardCrawlClient.java:22, 28`).
6. **The vanilla-fit crawl depends on exact geometry and has no test.** Any change to the table's height or legs, the duct's
   one-block height or its copper lips silently turns the crawl into a reader stuck in a block or standing up. No gametest
   enters the table or the duct (section 3.2, 3.3).
7. **Holloway never forgets** (`HollowayHalls.java:39-40`). Adding concealment only to the first sight test changes
   nothing for a reader he has already seen.
8. **One walker, many readers.** `WALKS` holds one `Walk` per place (`HallWalkers.java:71`), with one `lead` for Truant's
   turns. Per-reader concealment against a shared actor needs explicit rules for who he goes to and whom he has "seen";
   `gametest/HallWalkerTests.java` pins the present behaviour (`johnnyOpensTheDoorForWhoeverComesUpToIt`,
   `johnnyPeeksRoundACornerAndDucksBackWhenLookedAt`, both present in that file and named at `docs/HALL_WALKERS_0_4_820.md:79`).
9. **Truant's record.** "Seeing him in a corridor is a meeting" (`docs/HALL_WALKERS_0_4_820.md:25`; `Truant.met` at
   `HallWalkers.java:241`). His counts drive later turns. Changing who "sees" him changes his ledger.
10. **Reach through walls.** The cover turn acts on distance alone (`HallWalkers.java:350`), and walkers step in straight
    lines (`Truant.java:257-265`). A reader in the duct or behind a partition can be "covered" from the far side of a wall
    [derived]. Hiding places that sit against corridor walls will expose this.
11. **Hiding blinds the reader, and the House moves when unwatched** (section 5). A wardrobe hide lets walkers spawn at 8
    blocks (`HallWalkers.java:203-212`), furniture topple (`DomesticDisturbances.java:45`) and the Mother relocate
    (`MotherOfStrays.java:1009-1011`).
12. **"Nobody is ever shut in."** A wardrobe's open door needs the cell in front free of living bodies
    (`UncannyFurnitureBlock.java:63-67`). An actor or another reader standing there keeps the door from opening, and a
    reader lying inside cannot leave any other way [derived]. `Occupancy`'s promise (`labyrinth/Occupancy.java`) needs an
    exit that cannot be blocked.
13. **Name collision.** `HallWalkers.hidden` and `DomesticDisturbances.hidden` mean the opposite direction of sight.
14. **The Mother is not gated by place kind** (`MotherOfStrays.java:917-923, 1000-1001`). She lurks and reclaims in any
    labyrinth place of the INTERIOR level, vignettes included. If hiding is House-only, a debtor inside a vignette is
    followed by a House threat with no House defence. Whether that is intended was not determined.
15. **Crawling is not quiet to other readers** unless shift is held (`HouseCarry.java:42-43`; `isSwimming()` is the water
    flag). A reader moving under a table makes ordinary footsteps for peers.
16. **Fire doors is a tuned positional hazard** (`FireDoors.java:300-308`, `docs/FIRE_DOORS_0_4_804.md`). Letting cover
    change who is caught alters a documented, tested place.
17. **Artifacts that already act in this area are ungated** (`Artifacts.java:187, 216-218`). A new registry of earned
    abilities should not copy that; the two existing ones may need the same gate.

---

## 12. Not determined, and open questions

Not determined by reading (nothing was run):

- In-game behaviour of everything marked [derived]: sight under a table, a body on the wardrobe shelf, shutting and opening
  the wardrobe from inside, two readers meeting head-on in the duct, the cover turn through a wall.
- The exact predicate for "in the manor" as opposed to a labyrinth place (helpers named in section 8.3).
- What furniture the manor's own rooms hold that a reader could get under or into. The only literal `FORMICA_TABLE`
  placement in `house/` is the hall-fragment dresser (`house/HouseFurnishings.java:102`); no wardrobe kind is placed from
  `house/` (grep). The manor may have nothing crawlable today.
- Whether a reader's inventory, and so the hunter's tag and the initial stone, comes into vignettes.
- Whether vanilla hostile mobs can be present in GRAY places or the manor at all.
- How `HallWalkers.step` picks `lead` (not re-read line by line for this map).
- What `RoomAbove` does to a reader beyond sound and the chair (read to `:200` of 224 lines).
- `FireDoors` peek and hold beyond the `facing` test (`:116-122`); `labyrinth/Wedges.java` and `labyrinth/DoorSounds.java`
  were only skimmed: they are another assignment's subject.
- `labyrinth/HideAndClap.java` (1269 lines) was not read beyond its header and its wardrobe placement.

Questions the design has to answer:

1. **What does hiding buy?** In corridors Holloway does no harm and Truant's worst is 80 ticks of blindness and a slow. The
   one House threat with a real cost is the owed Mother. Is hiding about avoiding attention (meetings, being followed, the
   thief's crossbow), about the Mother, or about new threats?
2. **Does a concealed reader still count as a watcher** for reverse sight?
3. **Wardrobe posture:** lying on the shelf (works with today's shape), standing (needs the shelf's collision gone, a shared
   block), or seated out of sight (a `SeatEntity`)?
4. **Can a seen reader become hidden again**, and after how long? (Holloway's `w.seen`; the Elk hunt's 60 ticks.)
5. **Is "behind a dragged piece" a per-viewer rule** (a short ray from the reader toward the viewer, as `YardWind.sheltered`
   does toward the wind), or dropped in favour of under / inside only?
6. **Is darkness cover** in the DARK_* halls, and does a carried light cancel it?
7. **Which noises reach a walker** besides dragged furniture: steps, drawers, the duct hatch, a wardrobe door?
8. **HALLWAY and INTERLUDE places:** House or not, for these verbs?
9. **Should the Mother stop at a vignette's door?**
10. **Should the two homes without a duct, and other GRAY places, get low runs,** and should LOW_LINTELS, VENT_ROOMS or
    RETURN_AIR gain a real crawl to match their names?

---

## 13. File index

| File | Lines | Role in this map |
|---|---|---|
| `labyrinth/DomesticDuct.java` | 87 | duct: routes, open, crawl entry (`:59-86`) |
| `labyrinth/DomesticChairs.java` | 141 | furniture drag; table crawl (`:52-63`) |
| `labyrinth/DomesticSearch.java` | 126 | drawers, wardrobe top, sliding bookcase |
| `labyrinth/DomesticLives.java` | 250 | the four homes (`HOMES`, `:24-28`), in STRAIGHT_HALL / BENT_HALL / CROSS_HALL, all `Kind.GRAY` and all `ordinary` corridors |
| `labyrinth/DomesticDisturbances.java` | 90 | things moved when unwatched; `hidden` (`:45`) |
| `labyrinth/DomesticGlimpses.java` | 148 | someone seen in a home fragment; per-reader, reverse sight |
| `labyrinth/Occupancy.java` | 33 | the shared "is a body here" rule |
| `labyrinth/ServiceCut.java` | 108 | maze cut; calls `DomesticDuct.use` (`:87`) |
| `house/HouseSitting.java` | 154 | right-click dispatch (`:137-153`) |
| `house/HouseholdFurnitureBlock.java` | 84 | furniture shapes; table legs (`:58-59`) |
| `labyrinth/UncannyFurnitureBlock.java`, `labyrinth/UncannyFurnitureShapes.java` | 73, 56 | wardrobe: open / shut rule (`:59-71`), boxes |
| `labyrinth/YardCrawl.java`, `client/YardCrawlClient.java`, `network/YardCrawlPayload.java` | 65, 30 | the House's leased crawl |
| `labyrinth/CampBedCrawl.java`, `client/CampBedClient.java`, `network/CampBedPayload.java` | 39, 23 | vignette leased crawl and `under` |
| `labyrinth/StelaPassage.java` | 283 | own-world passage crawl (`:243-276`) |
| `house/HouseWatchers.java` | 65 | reverse sight |
| `labyrinth/HallWalkers.java` | 463 | corridor walkers, hearing, Truant's turns |
| `labyrinth/HollowayHalls.java` | 150 | Holloway in a corridor |
| `labyrinth/Truant.java` | 1003 | Truant; `walkClear` (`:257-265`), `placeOf` (`:155-157`) |
| `labyrinth/MotherOfStrays.java`, `labyrinth/MotherEntity.java`, `labyrinth/MotherCollection.java` | 1047, 124, 657 | the Mother's follow, lurk, reclaim; her ledger |
| `labyrinth/DarkHalls.java` | 253 | dark halls: lights taken, no seer |
| `labyrinth/FireDoors.java` | 331 | pursuer by `z` (`:308`), `thrown` (`:311`) |
| `labyrinth/RoomAbove.java` | 224 | crouch and stillness |
| `labyrinth/HouseCarry.java` | 79 | scrape noise; footsteps between readers |
| `labyrinth/YardWind.java` | - | `sheltered` (`:102-108`) |
| `labyrinth/HallwayVariants.java`, `labyrinth/DraftRooms.java`, `labyrinth/ServiceHazards.java`, `labyrinth/LabyrinthHazards.java` | - | LOW_LINTELS, VENT_ROOMS, RETURN_AIR, COMPRESSION_PASSAGE |
| `labyrinth/LabyrinthPlace.java`, `labyrinth/LabyrinthPlaces.java`, `labyrinth/LabyrinthPacing.java`, `labyrinth/NovelRooms.java` | - | kinds, `placeAt`, `ordinary`, `dimension` |
| `labyrinth/Artifacts.java` | 430 | hunter's tag, initial stone |
| `labyrinth/CarcassHunt.java`, `labyrinth/ElkHunt.java`, `labyrinth/CampSession.java`, `labyrinth/GoodNightBeast.java`, `labyrinth/Stillness.java`, `labyrinth/TheListHunt.java`, `labyrinth/TheListSearch.java`, `labyrinth/TheListDeputy.java`, `labyrinth/TheListBody.java`, `labyrinth/TheListRules.java`, `labyrinth/WorkPrint.java` | - | vignette models (section 9) |
| `docs/HALL_WALKERS_0_4_820.md` | 79 | the walkers' intended behaviour |
| `gametest/DomesticLivesTests.java`, `gametest/YardConnectorTests.java`, `gametest/TruantYardTests.java`, `gametest/SlasherTests.java`, `gametest/CampBedSocketProof.java` | - | what is and is not tested |

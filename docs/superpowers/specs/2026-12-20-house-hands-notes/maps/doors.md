# Doors in the House's own places (assignment "doors")

Read-only research of `/home/user/the-oldest-house` at HEAD `fc84619de` (2026-12-20). Nothing in the repository was
changed, nothing was built, tested or run. Every line number below was read from the working tree in this research; where a
statement is my inference and not something the code or a doc says, it is marked **(inference)**. Where I could not
determine something it is listed in section 7.

## 0. Conventions

Path shorthand (all relative to the repository root):

| Short | Stands for |
|---|---|
| `L/` | `src/main/java/io/github/knaitoe/theoldesthouse/labyrinth/` |
| `H/` | `src/main/java/io/github/knaitoe/theoldesthouse/house/` |
| `C/` | `src/main/java/io/github/knaitoe/theoldesthouse/client/` |
| `G/` | `src/main/java/io/github/knaitoe/theoldesthouse/gametest/` |
| `T` | `src/main/java/io/github/knaitoe/theoldesthouse/TheOldestHouse.java` |
| `docs/` | `docs/` |

Words used here:

- **Registered door** (the code's "labyrinth door", "House door", "sealed door"): a door block whose position is in the saved
  `LabyrinthData` door index. A right-click on it never swings it by vanilla rules; it is routed to `LabyrinthDoors.use`.
- **Unregistered door**: any other `DoorBlock` (vanilla spruce, dark oak, iron), fence gate or trapdoor standing in a place. It
  behaves as vanilla unless that place's own controller cancels or drives it.
- **The House**: the manor (package `house`) plus the 153 places of `Kind.GRAY`. **Vignette**: `Kind.ONE_SHOT`,
  `MULTI_VISIT`, `RECURRING` (111 places; `LabyrinthPlace.isVignette()`, `L/LabyrinthPlace.java:910-912`). There are also 7
  `INTERLUDE` places (the quiet rooms `READ_*`, `L/LabyrinthPlace.java:308-316`) and 2 `HALLWAY` places. `isGray()` is
  `kind == Kind.GRAY` only (`L/LabyrinthPlace.java:1001-1003`). The Kind enum is at `L/LabyrinthPlace.java:820-837`.
- The mod has three dimensions of its own: `INTERIOR` (the manor's authoritative interior and the stack of places over it),
  `OUTSIDE` (places that need a sky) and `BETWEEN` (the room between rooms) (`H/HouseDimensions.java:10-40`).

## 1. How a reader opens a labyrinth door, and what happens

### 1.1 What a labyrinth door physically is

- An ordinary vanilla door block, shut, set into a wall: `LabyrinthBuilder.placeDoor` (`L/LabyrinthBuilder.java:815-828`),
  spruce by default; `LabyrinthBuilder.doors` places one for every `DoorSpec` of a place except the fitted onward door
  (`L/LabyrinthBuilder.java:803-809`; Tether uses its own hatch block, line 804).
- Its record is `LabyrinthData.Door` (`L/LabyrinthData.java:62-95`): id `"<place>/<name>"`, dimension, lower position, facing
  and a destination. Destination constants: `dealt`, `return`, `hallway_or_return`, `locked`
  (`L/LabyrinthData.java:52-56`), or a fixed `place:<id>` string (parsed at `L/LabyrinthDoors.java:200` and
  `L/DoorSounds.java:146`). Doors are registered when a place is built: `LabyrinthBuilder.registerDoors`
  (`L/LabyrinthBuilder.java:702-709`).
- Lookup is by position only: `LabyrinthData.doorAt` (`L/LabyrinthData.java:176-185`) tries the position, then the block
  below it. It does not look at the block state. (So in MOVING_THRESHOLD and WATCHED_THRESHOLD a registered position can be
  wall at the moment; see 3.6.)
- Every place has an entry door `DoorSpec("entry", (0,0,1), SOUTH, RETURN)`; a plain gray hall has entry + "far"
  (`grayDoors`, `L/LabyrinthPlace.java:839`); `LabyrinthPlace.doors()` appends a vignette's fitted onward door
  (`L/LabyrinthPlace.java:949-959`).
- Blocks other than the spruce door that are also registered doors: BEDROOM_HALL's two real doors re-skinned as
  `HallDoorBlock` (`L/OrdinaryHalls.java:56-60`, `L/HallDoorBlock.java`); puzzle rooms' far doors turned to iron
  (`PuzzleRooms.ironDoor`, `L/PuzzleRooms.java:162`); the yard rooms' dark oak doors (`L/YardRooms.java:170`); each
  vignette's onward door (`OnwardDoors.install`, `L/OnwardDoors.java:83-85`, name `"onward"` line 26); the manor's
  "impossible door" at the end of its hall, registered as `hallway_end` and leading to the junction
  (`H/HouseBuilder.java:176-187`, `LabyrinthDoors.ensureHallwayDoor` `L/LabyrinthDoors.java:1157`).

### 1.2 The click

Server side, `LabyrinthDoors.onRightClickBlock` (`L/LabyrinthDoors.java:101-115`, registered at default priority at
`T:206`):

1. If the clicked position is a registered door, the event is cancelled with `SUCCESS` (vanilla never toggles the block).
2. For a `ServerPlayer` and the main hand only, `use(player, door)` runs.

There is no test of crouching and no test of what the hand holds: a crouched click and a click holding an item both go to
`use`. The only handlers that take the click first are at higher priority: `Wedges.click` (`@SubscribeEvent(priority=HIGH)`,
`L/Wedges.java:81-93`: a wedged door, or a reader holding the wedge at a door it can hold) and, for the manor's front and
back doors, `HouseTransitionEvents.onRightClickBlock` (`T:173`, HIGH). `HouseSitting.onRightClick` (`T:156`; empty main
hand; `ServiceCut`, `DomesticSearch`, `DomesticChairs`, then sitting; `H/HouseSitting.java:137-153`) is registered before
`LabyrinthDoors` at the same priority. I did not verify the bus's ordering rule for equal priorities; none of those three
handlers is written for door blocks.

Client side, `HouseRoomDoorClient` (`C/HouseRoomDoorClient.java:42-58`) cancels the client's own prediction of the click on
every *shut* registered door ("Every labyrinth and test door: they lead elsewhere and never open where they stand", line 36;
"Shut, it is the server's to open (elsewhere, or after a switch); open, it shuts like any door", lines 48-49). The list of
sealed doors is every registered door plus the manor's front and back doors, sent to all clients
(`LabyrinthDoors.syncSealedDoors`/`sealedPayload`, `L/LabyrinthDoors.java:1294-1313`).

`LabyrinthDoors.isBusy` (`L/LabyrinthDoors.java:117-119`) is
`FADING.containsKey(uuid) || HouseTransitionEvents.isPending(player)`: the reader is in a fade (being sent back or carried
out) or in a pending dimension crossing (`H/HouseTransitionEvents.java:382`). `use` returns at once for a dead or busy
reader (`L/LabyrinthDoors.java:123`), and `DoorSounds` does not let a busy reader listen (`L/DoorSounds.java:237`).

### 1.3 `LabyrinthDoors.use`: the gates, in order

All line numbers in `L/LabyrinthDoors.java`.

| Line | Gate | Outcome |
|---|---|---|
| 123 | dead or `isBusy` | nothing |
| 127 | `DoorSounds.used` | records who last used this door (for the far-side thud) |
| 128 | `HouseReadSites.door` | the quiet rooms' own doors handle themselves |
| 130 | `HallWalkers.blocks` | Johnny in the doorway: pushed back, "Not yet." |
| 131 | `YardReturns.mayReturn` | else door set shut |
| 132 | `HazardVariety.blocksDoor` | hazard rooms: wrong door, compressor shut, wrong threshold (`L/HazardVariety.java:239-245`) |
| 133 | `PuzzleRooms.holds` | a puzzle's far door refuses until solved (`L/PuzzleRooms.java:156`) |
| 134 | `HotelVignette.route` | a Hotel Hallway room door counted as 217 is swapped for the Hotel's route (`L/HotelVignette.java:117`) |
| 138-139 | `VignetteGate.dormant` | a story the reader stepped back out of: a passage if finished, else rerouted or "quiet" |
| 140-145 | onward-door locks | "The door won't open yet." |
| 147 | `LabyrinthDealer.dealOnward` | a scene's way on always leads into a hall |
| 148-152 | `HideAndClap.isLocked` | "The door won't open until the game is over." |
| 154-162 | `LOCKED` destination | rattle, "The door is locked. Someone lives here.", `PellAfterlife.tried` |
| 163-169 | `RETURN`, `HALLWAY_OR_RETURN`, or `Wedges.cameInBy` | "An entry door, from inside: it just opens. Walking back out through it is what takes the player back." `setDoorOpen(..., true)` only (unless `NovelVignettes.exitLocked`/`VignetteGate.exitLocked`) |
| 171-178 | no House origin / `ensureReachable` fails | "The door is locked." / "The door sticks..." |
| 181 | `GroupCrossings.before` | a follower's deal may be overwritten with the leader's place |
| 183 | `Folds.use` | a fold door takes the reader back to an earlier hall |
| 184-189 | finale destination | `FinaleController.enter` |
| 191-196 | dealing at use | only `if (dealt == null \|\| door.command)` is `LabyrinthDealer.deal` called here |
| 202 | `HouseReadSites.offer` | a quiet room may be offered instead |
| 203 | finished story | `passage` |
| 205 | one-at-a-time private scene occupied | `taken`, then `elsewhere` or locked |
| 207-212 | `!LabyrinthBuilder.isPlaceReady` | `reroute`, else `sticks` |
| 213-214 | BACKSEAT / SILO sites | own entry |
| 215-226 | `SceneInstances.enter` | a per-reader copy of a private scene is chosen, or waiting/taken |
| 227-248 | per-place `canEnter`/`canDeal`/`prepareEntry` | reroute or locked |
| 249 | `GroupCrossings.crossed` | opens the 600-tick follow window |
| 251 | `arrive(player, door, entry, place)` | the crossing |

Refusal lines: `locked` "The door is locked." (340-341); `sticks` "The door sticks. Something is still settling behind
it." and, after repeated tries, "It will give. Try another door, or come back to this one in a minute." (353-357).

### 1.4 Dealing (where a door leads)

- A door's destination for a reader is a `Deal(place, leak, bark)` (`L/LabyrinthData.java:119`) kept per reader
  (`PlayerDealer`, `L/LabyrinthData.java:127-136`; `deal(UUID, Door)` line 242).
- Doors are normally dealt **on arrival in the hall they stand in**, not at the click: `LabyrinthDealer.arriveAt`
  (`L/LabyrinthDealer.java:403-468`) deals the arrived place's doors for that reader, reuses a shared record for ordinary
  halls (`shared_halls_0448`, lines 421, 439, 451) and keeps a wedged route (`Wedges.pin`, line 455). `use` deals only a door
  that has no deal yet or an operator's test door (`L/LabyrinthDoors.java:193-196`).
- `LabyrinthDealer.deal` (`L/LabyrinthDealer.java:769-908`) chooses a vignette or a gray place; a door dealt to a vignette
  always leaks (`leak = true`, line 614), a gray door leaks with `LYING_LEAK_CHANCE = 15` percent (lines 33-34, 620).
- So `DoorSounds.leadsTo` ("The place a door is dealt to for this reader, without dealing it", `L/DoorSounds.java:144-148`)
  is a pure lookup that usually has an answer for any hall door the reader can reach. The test
  `G/DoorSoundTests.java:33` holds that an undealt door "leads nowhere yet", and line 79 that listening at an undealt
  door "neither deals it nor borrows the pool behind us".
- What `use` actually delivers can differ from `leadsTo`: a dormant door (138-139), a fold (183), a follower's overwritten
  deal (181), an occupied private scene (205), a place not built yet (207-212), a private scene's copies (215-226), a
  per-place refusal (227-248), the Hotel's route (134).
- A reader who steps back out of a story of their own accord leaves the door they took **dormant** for themselves until they
  have been more than 12 blocks away and come back within 6; then it is dealt afresh (`VignetteGate.departed`,
  `L/VignetteGate.java:70-81`; tick lines 83-93). "Ordinary unfinished visits allow retreat" (`L/VignetteGate.java:61-62`).
- Friends: for 600 ticks after the first reader goes through a dealt door, whoever follows through the same door comes out
  in the same place where the rules allow (`GroupCrossings.WINDOW`, `L/GroupCrossings.java:40`; `before` 56-88; `wayOn`
  183; `docs/HELD_DOORS_0_4_400.md`).

### 1.5 Building (does the destination exist yet)

- Every place is carved into its own slot of solid white terracotta (`SOLID`, `L/LabyrinthBuilder.java:49`), stacked over
  the manor in `INTERIOR` "so a player in the manor already has every place loaded and a door can shift them there with
  nothing to wait for. Each slot is filled solid, so a tunnel out of any room only finds more wall"
  (`L/LabyrinthPlaces.java:9-23`; `SLOT_HEIGHT = 24` line 25, `COLUMN_SPACING = 96` line 37). Later columns "are not over
  the manor's chunks, which a door's shift loads before it moves anyone". Places that need a sky stand in `OUTSIDE`
  (`OUTDOOR_SPACING = 4096`, line 38).
- Places are built `LEAD = 3` crossings ahead of the deepest explorer (`L/LabyrinthBuilder.java:79-80`). A destination that
  is not ready holds its door: `isPlaceReady` (`L/LabyrinthBuilder.java:134-141`), then reroute or "The door sticks"
  (`L/LabyrinthDoors.java:207-212`). `docs/HELD_DOORS_0_4_400.md` ("A door turned elsewhere opens onto a hall that stands")
  describes `LabyrinthDealer.openWayOn` (`L/LabyrinthDealer.java:509-532`) preferring a hall that is already standing.

### 1.6 Travel

`arrive` (`L/LabyrinthDoors.java:428-495`):

1. The entry to come in by is chosen: `Wedges.way(...)` (line 431) may substitute the kitchen's side door or refuse.
2. The destination's entry door is shut if nobody else is at it and it is not wedged (line 449).
3. **The vestibule copy.** `copyVestibule` (lines 451-452; body 1036-1077) copies the block states of the wall around the
   source door and of what lies in front of it (16 blocks deep, 7 either side, from the floor below to 7 up:
   `VESTIBULE_DEPTH`, `VESTIBULE_HALF_WIDTH`, `VESTIBULE_TOP`, `L/LabyrinthPlaces.java:27-29`, `localVestibule` 177-179)
   in behind the destination's entry door, rotated to line up. It copies block states only (no entities, no block
   entities), skips unloaded source cells (line 1056) and skips every cell another player's inflated body touches within
   12 blocks (lines 1038-1043, 1059-1062).
4. The reader is moved by the same offset (`shifted`, line 453; 1008-1012). In the same dimension this is a same-tick
   shift; across dimensions it is `HouseTransitionEvents.beginDoorTransition` (lines 489-494).
5. On landing: a return waypoint is pushed (line 470; `pushReturn` `L/LabyrinthData.java:434`), the **entry door of the
   destination is set open** (line 475) and `LabyrinthDealer.arriveAt` deals the new hall's doors (line 480).

So what the reader sees is: they click a shut door; they are now standing in a copy of the stretch of hall they were in,
behind the destination's entry door, which swings open onto the destination. The source door never moved.

Afterwards, `tickPlayer` (`L/LabyrinthDoors.java:503-585`; constants lines 74-93): once the reader is 2.5 blocks in
(`SHUT_BEHIND`) the entry door is shut behind them, once per crossing, unless another player is within 3 blocks of the door
(`othersAtDoor`, 1080-1088), the door is wedged, or the reader's Drawing holds it (`TheDrawing.holdsOpen`, lines 562-566).
Walking back out 0.85 blocks through the entry door (`THRESHOLD`), or 6 blocks back without ever having stepped in
(`WANDER`), is `depart` + `goBack` (lines 577-582; `goBack` 660-744), which returns the reader to their own waypoint.

### 1.7 Does the far side physically exist before the door opens?

- **Behind a hall-side door there is nothing.** The door is set into the room's wall and behind it is the slot's solid
  fill. The hall-side block is never opened: the client is told so (`C/HouseRoomDoorClient.java:36`) and
  `docs/HALL_WALKERS_0_4_820.md` (section "0.4.821: doors and corners") says it outright: "The corridor's own door block is
  never swung open, because behind it is only the House's fabric: the door opens on the far side, as every door does."
- **The destination is a place standing somewhere else**, in the same `INTERIOR` stack or in `OUTSIDE`. It may not be built
  yet (1.5). If it is built, its entry door is shut and behind it is either the builder's "plain gray stub of vestibule so
  the door has something to open onto before anyone has arrived" (`LabyrinthBuilder.entrance`,
  `L/LabyrinthBuilder.java:768-801`: a corridor 3 wide and 4 high) or whatever the last arrival copied there.
- **Behind an entry door, from inside, there is real space**: that vestibule. It is shared and physical, and it shows the
  hall of whoever arrived last, not necessarily the hall this reader will walk back into
  (`docs/SHARED_DOORS_0_4_41.md`: "The vestibule is shared, and another explorer's arrival had rebuilt it as their own").
- I found no code that draws one place's interior through a doorway from another position (no portal or second camera).
  `C/DoorSwingSocketClient.java` is a test harness for the front and back doors' swing, not a view through a door.

### 1.8 Shared or per reader

| Thing | Scope | Where |
|---|---|---|
| The door block, open or shut | shared, physical | `setDoorOpen`, `L/LabyrinthDoors.java:1090-1106` |
| Where a `dealt` door leads | per reader | `L/LabyrinthData.java:119-136`, 242 |
| Ordinary halls reached by the same route | shared record | `L/LabyrinthDealer.java:421-451` |
| Following a friend through a door | 600 ticks, in memory | `L/GroupCrossings.java:40, 56-95` |
| Where an entry door leads back to | per reader (return stack) | `peekReturn`, `L/LabyrinthData.java:450`; `DoorSounds.far` `L/DoorSounds.java:133-142` |
| The vestibule behind an entry door | shared, last arrival wins, occupied cells skipped | `L/LabyrinthDoors.java:1036-1077` |
| Dormant story doors | per reader | `L/VignetteGate.java:66-93` |
| Private scenes | one reader at a time, or a copy per reader | `L/LabyrinthDoors.java:205, 215-226`; `SceneInstances.copyable` `L/SceneInstances.java:118` |
| A wedge in an entry door | saved, shared, owned by one reader | `wedges_0231`, `L/Wedges.java:58` |
| Light and sound under a shut door | per reader | `L/LabyrinthDoorLeaks.java:37-75` |
| What is heard through a door | per reader | `L/DoorSounds.java:260-279` |

## 2. Every existing door verb

"Where" says where the verb works today. "State" says what it keeps and whether that is shared or per reader. Nothing in
this table deals a door.

### 2.1 Verbs on registered doors (anywhere a registered door stands)

| Verb | Gesture | Where | What it does | State | Refs |
|---|---|---|---|---|---|
| Go through | right-click, main hand | every registered door in `INTERIOR`, `OUTSIDE`, `BETWEEN` | section 1 | per-reader deal; shared block | `L/LabyrinthDoors.java:101-252` |
| Open the way back | right-click an entry door from inside | every place | the door opens in place onto the vestibule; walking out through it goes back. The server cancels every click and only ever sets it open, so a hand cannot push an entry door shut | per-reader return stack; `SHUT_FOR` per reader in memory | `L/LabyrinthDoors.java:163-169, 556-582` |
| Try a resident's door | right-click a `LOCKED` door | HOTEL_HALLWAY's eight room doors (`hotelDoors`, `L/LabyrinthPlace.java:988-998`; GRAY, line 63) | rattle; "The door is locked. Someone lives here."; stops Pell's cane | none | `L/LabyrinthDoors.java:154-162` |
| Listen, standing | stand within 1.75 blocks of a closed registered door, either side | all three House dimensions, every 10 ticks, not while busy | if the far place "carries", its sound is sent to this reader only at 0.55 volume; the first time each kind is heard a line names it, with "Crouch against the wood and you would hear more." | in memory: `LISTENING` (reader+door), `NOTICED` (reader+kind) | `L/DoorSounds.java:228-241, 260-279, 281-291`; `LISTEN` line 76 |
| Listen, aimed | crouch and aim at the wood within 1.75 blocks | same | picks that one door in a tight landing; 0.95 volume. "The first block hit must be the door itself. Never look past a wall or ask the dealer to choose a room." | same | `L/DoorSounds.java:242-257` |
| Hear across a door | none (standing at the nearest closed door) | `INTERIOR` only; far side in the same dimension, chunk loaded, at least 16 blocks away; not `house_read/` doors | footsteps of other players within 5 blocks of the far side are played at the door; named `Voiced` actors within 5 blocks of the far side give faint voices every 60 ticks | in memory (`LAST`, `VOICES`, weak maps) | `L/HouseCarry.java:15, 37-78` (lines 57-60, 65, 73) |
| Knock | left-click (start of a strike) a closed registered door | all three House dimensions | the knock sounds at the door; if the door leads somewhere for the knocker and that far door is loaded, a fainter knock sounds there and players within 6 blocks of it read "Someone knocks, on the other side of the door." One knock per 6 ticks | in memory `LAST_KNOCK` | `L/DoorSounds.java:171-199`; `KNOCK_GAP` line 74 |
| Knock on a resident's door | the same, on a `LOCKED` door | HOTEL_HALLWAY | once per reader per door, 24 ticks later: "From behind the door, someone knocks back. Twice, slowly." Where Pell's cane was tapping for this reader it stops and nobody answers | in memory `REPLIED`, `REPLIES` | `L/DoorSounds.java:186-188, 229-232`; `L/PellAfterlife.java:148` |
| A door shutting, heard | none | any registered door shut by `setDoorOpen` | a dull thud at the far side of whoever last used it, unless that side has just moved itself or the user is standing there | in memory `LAST_USER`, `CHANGED` | `L/DoorSounds.java:206-221`; `L/LabyrinthDoors.java:1101-1105` |
| Read what comes under a door | none; within 12 blocks of a shut leaking door | every dimension the reader is in | per-reader light, floor strip, air and a sound (within 6 blocks) chosen by the destination: "A bleed is a sense of the room and never its name" (`L/DoorBleed.java`, `own` 228, `forDestination` 234). A vignette door always leaks; 15% of gray doors leak "anyway" and borrow some room's bleed | per reader, computed each second; nothing saved | `L/LabyrinthDoorLeaks.java:37-75`; `L/LabyrinthDealer.java:33-34, 614, 620`; `docs/DOOR_BLEEDS_0_4_576.md` |
| Wedge an entry door | right-click with the `door_wedge` in either hand | `INTERIOR`; only the entry door of the room the reader stands in, and only where `Wedges.holdsIn(place)`: not a vignette, not a per-reader copy, and an ordinary hall, a quiet room, a puzzle room or FAMILIAR_KITCHEN | opens the door and keeps it open; it is not shut behind anyone; the owner's route to this room is pinned; nobody else comes in by that door from another hall ("The door gives an inch and stops against something on the other side."), except the kitchen, which lets them in by its side or far door. Elsewhere: "The wedge won't hold this door." | saved `wedges_0231` keyed by dimension and position (owner, door, place, deal, from); `wedge_ways_0239` per reader. One wedge per reader, ever (`docs/TRACES_0_4_231.md`) | `L/Wedges.java:58, 65-70, 77-79, 81-123, 181, 191-231`; `L/LabyrinthDealer.java:455` |

### 2.2 Verbs that exist in one place only

| Verb | Gesture | Place (Kind) | What it does | State | Refs |
|---|---|---|---|---|---|
| Peek | crouch, empty hand, close and facing, right-click a shut fire door | FIRE_DOORS (GRAY, `L/LabyrinthPlace.java:780`) | the middle leaf shows a crack (`AJAR`): it can be seen through, but its collision is still a shut door. It stays cracked only while the same reader keeps facing it, crouched and empty-handed. Right-click an ajar door and it opens (half the usual swing) | shared room tag: `S<i>=AJAR`, `Peek<i>=uuid` | `L/FireDoors.java:116-122, 158-162, 169, 262-270`; `L/FireDoorBlock.java:45, 62-79` ("The sightline is real for picking and vision. Keep the original slab for body collision, so nobody (including a small pet) can be caught in the slit when the closer returns.") |
| Catch a closing door | crouch, empty hand, facing a door that is closing | FIRE_DOORS | holds it for at most 60 ticks ("You catch the door." / "The bar slips out of your hand."). "One budget per closing cycle. Handing off to a second reader never resets it." | shared `Grip<i>` | `L/FireDoors.java:50, 273-288` |
| Slam by hand | crouch, empty hand, facing an open door nobody is holding | FIRE_DOORS | bangs it shut if the doorway is clear, else "Someone is in the doorway." | shared | `L/FireDoors.java:181-185, 248-252` |
| Hold a door open with an object | right-click an open fire door holding a wedge, an extinguisher or a chair from the hall's bays | FIRE_DOORS | the door stays open; right-click again kicks it loose | shared `W<i>`, owner `O<i>`, `Held` list | `L/FireDoors.java:171-180, 214-223`; `L/WedgeStoreBlock.java` |
| Hold a door shut with a chair | right-click a shut fire door holding the chair, standing on the far side from the entrance | FIRE_DOORS | "The chair catches under the bar." What follows the readers is held 80 ticks longer at that door | shared `Chair<i>`, `Paid<i>`, `Bay<i>` | `L/FireDoors.java:150-157, 304`; hint line 219 |
| Keep a closer's door open | wedge under it, a loose chair dragged into the cell on either side, or a body in the doorway | PROPPED_DOOR, SPRUNG_ROOMS, AIRING_ROOMS (GRAY puzzle rooms) | the door shuts itself 30 ticks after it is opened unless held; the far door gives only while the way behind stands open | wedge record; the chair is a block where it was left; `OPENED` in memory | `L/TraceRooms.java:55, 73-87, 248, 269-306`; `L/DraftRooms.java:57, 75-79` |
| Kick a fixed wedge under a door | right-click the wedge fitting | FUSE_ROOMS (GRAY) | "You kick the wedge under the open door. It'll stay open now, latch or no latch." | block stage, shared | `L/FuseRooms.java:83, 217, 282-286` |
| Set or lift a hasp | right-click the hasp from outside | TRUANT_SHED (GRAY, `OUTSIDE`) | locks or unlocks the shed door; from inside: "The hasp is on the other side of the door." | shared `ShedLocked` | `L/TruantYard.java:34, 104-105, 119-121` |
| Lift a latch | right-click the latch | SPHINX_VESTIBULE (GRAY) | "The latch lifts clean. The door swings in on the vestibule." or "The latch is bent up against the frame. Something is leaning on the door." | shared room state | `L/Sphinx.java:248-263` |
| Look through a letter flap | right-click the flap, then crouch | SPHINX_VESTIBULE | "You lift the letter flap. Crouch to look through." A low opening onto a real, built chamber | block stage | `L/Sphinx.java:36, 231` |
| Try a painted door | right-click | BEDROOM_HALL (GRAY) | "It is painted on." and three more lines | none | `L/OrdinaryHalls.java:65, 74-80, 154-168` |
| Knock on a pipe | right-click the pipe | TRUANT_KNOCK (GRAY) | "You knock three times on the pipe."; an answer 12 ticks later. Not a door | in memory `KNOCK_PENDING` | `L/TruantService.java:182-185` |
| Knock along a hall of flats | left-click a door or its fittings | READ_FURTHER_DOWN (INTERLUDE, `L/LabyrinthPlace.java:316`) | each `house_read/` door answers for itself; "the seventh quiet room, an apartment hall of seven doors that teaches knocking" | the quiet room's own | `L/DoorSounds.java:183-184, 265-266`; `L/HouseReadHall.java:17-21, 47-54` |

### 2.3 Doors worked for the reader, or against them, by someone else

| What | Place | Behaviour | Refs |
|---|---|---|---|
| Johnny (the Truant) opens the way on | plain gray corridors only (`LabyrinthPacing.ordinary`, `INTERIOR`) | in his help turn, whoever comes right up to the door facing it has it opened: his hand goes to it and `LabyrinthDoors.use(p, w.door)` takes them through "each to their own door beyond". The hall-side block is not swung | `L/HallWalkers.java:135, 275-314` (call at line 300); `docs/HALL_WALKERS_0_4_820.md` |
| Johnny stands in the doorway | the same corridors | the first try is pushed back ("Not yet.", `Truant.harm(p,"doorway","Struggled")`); the second gets by | `L/HallWalkers.java:316-345` (line 338); gate at `L/LabyrinthDoors.java:130` |
| Johnny holds the heavy door | TRUANT_DOOR | see 3.6 | `L/Truant.java:297-338` |
| Johnny shuts the reader in the shed | TRUANT_SHED | turned against the reader he pulls the wedge, sets the hasp and says "I kept it open for you. Wait a minute. I'm still talking." (`Truant.harm(p,"shed","ShedTraps")`); helping, he wedges it open | `L/TruantYard.java:144-153` |
| Kitchen visitors use the kitchen's own door | FAMILIAR_KITCHEN | a visitor "is made in the passage behind the shut door", the entry door opens for them and is shut behind them; "A door a reader left open, or wedged, stays as the reader left it." | `L/KitchenVisitors.java:283, 310, 333-358` |
| The window cleaner swings his doors | WINDOW_CLEANER | his room door and staff door open and shut on his round | `L/WindowCleaner.java:254-278` |
| The Sphinx leans on a door | SPHINX_VESTIBULE | a provoked door cannot be unlatched | `L/Sphinx.java:250` |
| The Drawing holds a door | every entry door, for a reader whose drawing from He Did It hangs in their own world | one time in four by a hash of reader, door and day, the door the House would shut behind them stays open: "The door stays open behind you." This is an existing **bleed-out** onto House doors | `L/TheDrawing.java:65-66, 126-131`; `L/LabyrinthDoors.java:565-566` |
| Pell's cane behind a resident's door | an ordinary hall's `LOCKED` door, after a failed Pell House, for that reader only | tapping, once a House day; trying the door or knocking stops it. Also a bleed-out | `L/PellAfterlife.java:95, 148` |
| The House shuts the manor's doors | the manor | see 3.1 | `H/HouseShiftEffects.java:71-75, 305-337` |

## 3. Doors in the House that are NOT labyrinth doors

None of the doors in 3.1 to 3.4 is in the `LabyrinthData` index, so `DoorSounds` (knock, listen), `HouseCarry`, door bleeds
and `Wedges.takes` do nothing at them: each of those starts from `data.doorAt(...)`.

### 3.1 The manor

Positions are manor-relative. The manor's interior is in `INTERIOR`; its shell is mirrored in the Overworld
(`H/HouseDimensionMirror.java:14-23`).

| Door | Position, facing | Block | Behaviour | Refs |
|---|---|---|---|---|
| Front door | `FRONT_DOOR` (axis x, 1, 4), north | oak | the seam between the Overworld shell and `INTERIOR`. Shut, a click turns the handle and the reader crosses after 6 ticks (`HANDLE_TICKS`); the door swings on both sides; an idle closer shuts it after 40 ticks with nobody near; it is not shut on a second player in the doorway | `H/HouseInteriors.java:571`; `H/HouseLayout.java:301`; `H/HouseTransitionEvents.java:569-573, 589-638`; `H/HouseDoorSwing.java:8-14`; `docs/HOUSE_DOOR_SWING.md`; `docs/SHARED_DOORS_0_4_41.md` |
| Back door | `BACK_DOOR` (26, 1, 12), south | oak | the same | `H/HouseInteriors.java:572`; `H/HouseLayout.java:302` |
| Study door (`REAL_DOOR`) | (13, 1, 20), east | spruce | an ordinary door until the room between rooms is revealed. Then a click from either side is cancelled and the reader is shifted into a pocket in `BETWEEN` where a copy of the same door swings open: "The manor's side of the door to the room between rooms never opens" | `H/HouseInteriors.java:573`; `H/HouseBetweenRoom.java:86, 489-510`; `C/HouseRoomDoorClient.java:18-23, 59-69` |
| Hall to scullery **(inference from room boxes)** | (17, 1, 23), west | spruce | vanilla hand swing | `H/HouseInteriors.java:574`; rooms `H/HouseLayout.java:246-261` |
| Upper hall to principal bedroom (`BEDROOM_DOOR`) | (13, 7, 4), east | spruce | vanilla hand swing; also the source of a per-player "echo": a door sound scheduled at this door for a player elsewhere in the manor | `H/HouseInteriors.java:575`; `H/HouseShifts.java:66, 276-304` |
| Upper hall to literary bedroom **(inference)** | (13, 7, 12), east | spruce | vanilla hand swing | `H/HouseInteriors.java:576` |
| Upper hall to maker loft **(inference)** | (17, 7, 7), west | spruce | vanilla hand swing | `H/HouseInteriors.java:577` |
| Upper hall to box room **(inference)** | (17, 7, 22), west | spruce | vanilla hand swing | `H/HouseInteriors.java:578` |
| The impossible door | (axis x, 1, 26) at the end of the hall | spruce | **registered** (`hallway_end`, leads to the junction): this one is a labyrinth door | `H/HouseBuilder.java:176-187` |

- **The House shuts them.** `HouseShiftEffects.doors` (`H/HouseShiftEffects.java:302-338`; list `INTERIOR_DOORS` lines
  70-75): any of the six interior doors that stands open and is not watched is shut, and one unwatched door is rehung from
  its other side. The study door is exempt once the room is armed (line 337). `GrowlChanges` can ask for the same change
  (`HouseShifts.Shift.DOORS`, `L/GrowlChanges.java:18-19`).
- **Other manor fixtures.** Open doorways with no door block (`DOORWAYS`, `H/HouseInteriors.java:582-596`); trapdoor blocks
  used as fittings (`H/HouseInteriors.java:147-148` dark oak, line 263 spruce; I did not read what they dress); a spruce fence
  gate outside (`H/HouseShell.java:709`); a per-reader, client-only spruce door on the study's west wall that "opens onto
  plaster" (`H/HouseRemembers.java:73, 296, 322`).
- In the `house` package only seven files touch `DoorBlock` at all: `HouseBetweenRoom`, `HouseBuilder`, `HouseCanvas`,
  `HouseInteriors`, `HouseRemembers`, `HouseShiftEffects`, `HouseTransitionEvents` (`git grep -l DoorBlock`). No manor door
  has a listen, peek, hold or wedge verb today.

### 3.2 GRAY places: hinged doors that are not registered

| Place | Door(s), place-relative | Block | Controller and behaviour | Refs |
|---|---|---|---|---|
| PROPPED_DOOR | `CLOAK_DOOR` (-3,0,-9) | spruce, on a closer | 3.6 | `L/TraceRooms.java:73, 83-87, 168` |
| SPRUNG_ROOMS | `SPRUNG_A` (0,0,-9), `SPRUNG_B` (-4,0,-19) | spruce, on closers | the same controller | `L/TraceRooms.java:77, 181, 269` |
| AIRING_ROOMS | `AB` (0,0,-9), `BC` (6,0,-19) | spruce, on closers | the same controller (`springs(place)`) | `L/DraftRooms.java:57, 75-79`; `L/TraceRooms.java:269` |
| TRUANT_DOOR | `HEAVY_DOOR` (0,0,-11) | dark oak, on a closer | 3.6 | `L/TruantPlaces.java:40, 100-101`; `L/Truant.java:297-338` |
| PARALLEL_PASSAGE | two doors in the glazed partition, (0,0,-11) and (0,0,-27), facing east | spruce | no controller found; plain doors between the two lanes **(inference: vanilla hand swing)** | `L/HallwayVariants.java:132-157` (doors 142-145) |
| SPHINX_VESTIBULE | three doors at x -6, 0, 6, z -14 | spruce | opened by their latches; sealed ones are replaced with a "seam" wall block | `L/Sphinx.java:75, 160, 179, 248-263, 354` |
| FUSE_ROOMS | `DOOR` (2,0,-8), `BACK_DOOR` (0,0,-16) | iron | a powered latch; hands on them go through `FuseRooms` (lines 304-318); a fixed wedge fitting; "Nobody can be shut in by a fuse" | `L/FuseRooms.java:47, 83, 159, 195, 304-318, 362` |
| TENSION_ROOMS | `GATE` (0,0,-25) | iron | driven by the puzzle | `L/DeepTensionRooms.java:34, 99-101` |
| WINDOW_CLEANER | `ROOM_DOOR` (13,11,-10) spruce; `INNER_DOOR` (14,11,-6) iron, "no handle on this side"; `CASEMENT` (2,0,-6), a window on a winch | spruce / iron / custom | swung by the cleaner on his round | `L/WindowCleaner.java:60-63, 144, 152, 169, 180-184, 254-278` |
| FEET_UP_LATER | `PARLOUR_DOOR` (-3,0,-12), built standing open | dark oak | no controller found **(inference: vanilla)** | `L/FeetUpRooms.java:56, 274, 297, 306-307`; place `L/LabyrinthPlace.java:642` |
| HOTEL_GROUNDS (`OUTSIDE`) | `STAFF_DOOR_OUTSIDE` (-10,0,1) | spruce | "The staff door is bolted from inside." | `L/HotelRooms.java:38, 498-511`; `L/HotelVignette.java:294` |
| TRUANT_SHED (`OUTSIDE`) | `SHED_DOOR` (0,0,-15), built open | spruce | hasp outside, timber wedge, Johnny (2.2, 2.3) | `L/TruantYard.java:34, 64, 104-105, 119-121, 144-153` |

### 3.3 GRAY places: gates, hatches, trapdoors

| Place | Fixture | Refs |
|---|---|---|
| TRUANT_STOCK_GATE (`OUTSIDE`) | `STOCK_GATE` (0,0,-18), an oak fence gate built open, with a chain fitting | `L/TruantYard.java:34, 85, 97` |
| TRUANT_SHED | `HATCH_AT` (4,0,-21), a fitting that opens (and starts `YardCrawl`) | `L/TruantYard.java:108` |
| the yard fields (YARD_SURVEY, YARD_FLOOD, YARD_REUNION, YARD_SURVEY_DEEP) | oak fence gates at z -25, each with a `GATE_LATCH` fitting that toggles it | `L/YardFields.java:111-112, 173-176` |
| SPHINX_FIELD | spruce fence gates driven by the Sphinx | `L/SphinxField.java:82, 132, 229, 403, 430` |
| HOTEL_GROUNDS | the cemetery's spruce fence gate at (0,0,-57) | `L/HotelRooms.java:535-538` |
| SOFT_LANDING | an open spruce trapdoor at the crawlway's hatch | `L/SoftLanding.java:81` |
| TRUANT_CHALK / TRUANT_KNOCK / TRUANT_LIFT (`TruantService`) | iron trapdoors as a floor grating | `L/TruantService.java:99` |
| FEET_UP house | the attic hatch, an oak trapdoor (`HATCH` (2,10,-2)). I did not confirm that the later, gray copy of the house keeps it operable | `L/FeetUpRooms.java:73, 138` |
| FOLDING_ROOM / FOLDED_ROOMS | a serving hatch (a `FoldBlock`); shut spruce trapdoors as pantry shelving; the partitions are `FoldBlock`s, not doors | `L/FoldingRooms.java:64, 106-109` |
| SUBMERGED_DOORWAY | a trapdoor block state used only as the look of a floating door piece | `L/SubmergedDoorway.java:89` (first pass) |

### 3.4 Custom blocks that look or act like doors

- **FIRE_DOORS**: six three-wide double doors of `FireDoorBlock` at z -8 to -48 (`L/FireDoors.java:44`,
  `L/FireDoorBlock.java`). Not `DoorBlock`s; all verbs in 2.2.
- **FOLLOWING_DOOR**: nine `TrialBlock.Kind.FOLLOW_PANEL` doorways (3.6).
- **BEDROOM_HALL**: nineteen painted doors (`HallFaceBlock.Kind.PAINTED_DOOR`), eighteen on the side walls and one on the
  far wall (`L/OrdinaryHalls.java:154-168`). The hall's two doors that open are registered.
- **LAUNDRY_HALL**: hanging sheets (`HallSheetBlock`) hide its two registered doors (`L/OrdinaryHalls.java:120`).
- Puzzle fixtures that gate a way without being hinged doors (from my first pass, not re-read): FUSE_ROOMS' roller shutter
  (`L/FuseRooms.java:121`), the clockwork attics' bars (CLOCKWORK_ATTIC, CLOCKWORK_ATTICS; `L/Clockwork.java:71, 170, 230, 316`), SphinxStair's gates
  (`L/SphinxStair.java:60-70`), SETTLING_FLOOR's panel and cabinet (`L/SettlingFloor.java:49-50, 124-127`), COLD_PANTRY's
  shutters (`L/ColdPantry.java:57, 103, 188`), BORROWED_LIGHT's shutter (`L/BorrowedLight.java:46, 70`), the service lift's
  cage (`L/ServiceLift.java:88, 127`), the yard stock gates (`L/YardStock.java:82, 136-175`), a quiet room's wardrobe
  (`L/QuietRooms.java:305`), the domestic duct hatch (`L/DomesticDuct.java:11, 32-34, 71`), the service cut latch
  (`L/ServiceCut.java:11, 105`) and the domestic wardrobe (`L/DomesticSearch.java:60, 100`).

### 3.5 Registered doors with behaviour of their own (for completeness)

- **Puzzle far doors**: iron, no handle; `PuzzleRooms.holds` refuses them until the room is solved
  (`L/PuzzleRooms.java:43-78, 156-162`).
- **COLD_STORE**: the far door at (0,0,-43) is physically opened and shut on a compressor cycle (open for 200 of every 600
  ticks of occupied time, `compressorOpen` `L/HazardVariety.java:133`; `cold` line 135); a click while shut is refused
  (line 240).
- **RECEDING_HALL**: the far door is moved along the hall and its record re-registered at the new position
  (`L/HazardVariety.java:218-222`).
- **DUPLICATE_ROOMS, MIRROR_HALL, COUNTING_STAIR**: the wrong door puts the reader back at the start of the same room.
  "Loop doors stay within this physical room and never mutate the reader's route or return stack."
  (`L/HazardVariety.java:238, 243-244`).
- **HOTEL_HALLWAY**: eight `LOCKED` doors (`L/LabyrinthPlace.java:63, 988-998`).
- **FAMILIAR_KITCHEN**: entry, side and far; the side and far doors are other ways in when the entry is wedged
  (`L/Wedges.java:191`; `docs/KITCHEN_AND_DOORS_0_4_239.md`).
- **WATCHED_THRESHOLD, MOVING_THRESHOLD**: 3.6.

### 3.6 The six controllers named in the assignment

**PROPPED_DOOR** ("the cloakroom", `L/LabyrinthPlace.java:440-442`; `docs/TRACES_0_4_231.md`). A puzzle room of family
`HOLD` (`L/PuzzleRooms.java:53`). It has the hook that gives each reader their one wedge (`TraceRooms.hook`,
`L/TraceRooms.java:252-260`). Its inner door `CLOAK_DOOR` is an unregistered spruce door on a closer. `TraceRooms.springs`
(`L/TraceRooms.java:289-306`) shuts every spring door 30 ticks (`SPRING_TICKS`, line 55) after it is found open unless it is
`held` (lines 278-282): wedged, a loose chair block in the cell on either side (`chairIn`, line 248), or a player in the
doorway. The registered far door is iron with no handle ("It gives only while the way behind you stands open."). When
every spring door of the room stands open the room is solved, for good and for everyone: "The far door gives. Behind you,
the way you came is still standing open." (line 302).

**FOLLOWING_DOOR** (`L/LabyrinthPlace.java:651-652`; `docs/FOLLOWING_DOOR_0_4_389.md`). "The registered far door never
moves. What moves is the way into the passage." Nine panelled doorways in three walls (`DOORWAYS`,
`L/TrialRooms.java:492-493`; built 504-520); exactly one stands open (two air cells) and it is always one no camera in the
room can see. `following` (`L/TrialRooms.java:529-544`): watchers are every camera in the room, spectators included, but
nobody already in the passage; if the open doorway is about to be seen (`doorwaySeen`, 546-553: within a wide cone with a
clear line) and nobody stands in it, it shuts with a sound and the doorway most behind the watchers opens. After a reader
has watched six shut: "It is always the one behind you." State: `FollowOpen` in the trial's shared room tag; the count of
doors seen shutting is per reader, in memory.

**WATCHED_THRESHOLD** (`L/LabyrinthPlace.java:286`). One physical door and three registered positions (north, west,
east). It is built with the entry and the north door only (`L/HazardMaps.java:35`). On every 70th tick of the room's
occupied clock (`L/HazardVariety.java:108`) `threshold` (line 235) tries to move the door to the next position:
`moveThreshold` (lines 231-234) requires both pairs of cells to be loaded, empty of entities and block entities and not
watched (`vacant(..., true)`, line 212), puts painted wall where the door was, places a door at the new position, saves
`DoorIndex` in the shared room tag and plays a door sound there. A click at a registered position that is not the
current one is refused (`blocksDoor`, line 242).

**MOVING_THRESHOLD** (`L/LabyrinthPlace.java:97-103`: "One exit, three possible walls; it moves only when nobody sees
it."). The older form of the same idea. `tickMovingThreshold` (`L/LabyrinthHazards.java:367-400`) keeps
`movingDoorIndex` in memory (line 59): with nobody in the place the door goes back to the north wall; with someone there,
every 70 ticks, if the current door is not watched (`HouseWatchers.isWatched`) it moves to the next position that is not
watched (`moveThreshold`, lines 402-409: wall where it was, a spruce door where it goes). All three positions stay
registered. I found no guard on a click at a position where the door is not standing (see section 7).

**TRUANT_DOOR** (`L/LabyrinthPlace.java:537-539`). A corridor crossed by a heavy dark oak door (`HEAVY_DOOR`,
`L/TruantPlaces.java:40, 100-101`), unregistered. `Truant.closer` (`L/Truant.java:297-314`): the door shuts `CLOSER = 14`
ticks (line 69) after anyone opens it, whether or not Johnny is there, unless he is holding it; a reader caught in the
doorway is put back on the side they came from with a shove: "The door swings shut on you and shoves you back."
`Truant.door` (lines 318-338): when he is there and helping, he holds it open while anyone near it on the near side or in
the doorway has yet to go through, lets it shut after `LET_GO = 30` idle ticks (line 71), and the help is counted on his
record (`HELP_DOOR`). His hostile turn in this place is to stand in the doorway (`Turn.DOORWAY`, lines 211, 652). The
closer does not consult `TraceRooms.held`: no wedge, chair or second body holds this door today.

**TRUANT_KNOCK** (`L/LabyrinthPlace.java:566`). Not a door mechanic. The reader knocks on a pipe fitting
(`TruantService.use`, `L/TruantService.java:182-185`: "You knock three times on the pipe."; an answer is scheduled 12
ticks later) and Johnny's turns there are his own (`knock`, lines 208, 264; `Turn.KNOCK`, `L/Truant.java:652`). Its doors
are the ordinary registered entry and far door (`grayDoors(-6,0,-21)`).

## 4. Offering the verbs on every House door: what it would take, and what it would mean

### 4.0 The kinds of door there are in the House

Any "every House door" verb has to say what it does at each of these.

| Class | What it is | What is physically behind it | Count and examples |
|---|---|---|---|
| A | a hall-side registered door (`dealt` or `place:`) | nothing: the slot's solid fill. Its far side is another place's entry door, somewhere else, possibly not built | most doors in the 153 gray places |
| B | an entry door seen from inside (`return`) | a real, shared stretch of copied hall (or the gray stub) | one per place |
| C | a resident's door (`locked`) | nothing; never opens | eight in HOTEL_HALLWAY |
| D | an unregistered hinged door | real space, the next room | six in the manor; 3.2 |
| E | a custom door | real space | FIRE_DOORS, the following door's panels |
| F | a seam | another dimension at the same place | the manor's front and back doors; the study door once the room is revealed |
| G | a gate, hatch, shutter, panel | real space | 3.3, 3.4 |

### 4.1 Hard constraints already written into the code and docs

1. **Never deal, never load.** `L/HouseCarry.java:15`: "One hop, evaluated from the listener's side. Never deal a new
   destination or load a remote chunk." `L/DoorSounds.java:242-243`: "Never look past a wall or ask the dealer to choose a
   room." `leadsTo` is "without dealing it" (`L/DoorSounds.java:144`). Tests hold it (`G/DoorSoundTests.java:33, 79, 86`).
   The two commits that added the newest door verbs say the same in their titles: `48246ef9a` "Let readers crack, catch
   and barricade the six fire doors without changing routes"; `78734f174` "Let crouching listeners pick a closed House
   door without changing a saved route" (`git log`).
2. **Never change a dealt door or fold** from a hand mechanic (`L/ServiceCut.java:11`, from my first pass).
3. **A labyrinth door never opens where it stands** (1.7). Anything that swings a class A door block open shows the
   House's fabric.
4. **Nobody is moved or shut in to make room.** `Occupancy.traps` (`L/Occupancy.java:26-32`); `FireDoors.blocked`
   (`L/FireDoors.java:248-252`); `othersAtDoor` (`L/LabyrinthDoors.java:1080-1088`); the vestibule copy skips occupied
   cells (`L/LabyrinthDoors.java:1038-1043, 1059-1062`); "Nobody can be shut in by a fuse" (`L/FuseRooms.java:47`); a
   dragged chair goes "never into anyone" (`L/TraceRooms.java:221`). The one door that does push a body is TRUANT_DOOR's
   closer, and it pushes it out of the doorway, not into a wall (`L/Truant.java:306-313`).
5. **Things change only unseen** (`HouseWatchers.isWatched`, `H/HouseWatchers.java:28-43`; the thresholds; the manor's
   doors).
6. **A noise wakes nothing.** `L/HouseCarry.java:24`: "Only a hostile already hunting this reader can investigate. Never
   wake a dormant scene."
7. **The kitchen frightens nobody** (`docs/KITCHEN_AND_DOORS_0_4_239.md`: "nothing in the kitchen frightens anyone"), and
   quiet rooms are each reader's own (`docs/HELD_DOORS_0_4_400.md`; `GrowlChanges.placeFor` leaves them out,
   `L/GrowlChanges.java:41`).
8. **Refusals come first.** A puzzle's far door, a hazard's wrong door, a locked onward door and a resident's door refuse
   before anything else in `use` (`L/LabyrinthDoors.java:132-162`). A new verb must not get round them or show what is
   behind them.
9. **Harm is capped.** The fire doors throw for at most three hearts "and never the last" (`L/FireDoors.java:36-37, 314`).
10. **One wedge to a reader, ever**, and a wedge "never a story, never a room copied for each reader"
    (`docs/TRACES_0_4_231.md`; `Wedges.holdsIn`, `L/Wedges.java:77-79`).
11. **The owner's rule**: nothing of the House works inside a vignette; a vignette may bleed out.

### 4.2 Where the House stops: the tests the code already has, and three leaks

Tests in use today:

| Test | Meaning | Used by |
|---|---|---|
| `place.isVignette()` | a story | `L/LabyrinthPlace.java:910-912` |
| `!place.isVignette() && !PuzzleRooms.is(place)` at the reader's position | "ordinary halls" for drafts | `L/DraftRooms.java:299` |
| `Wedges.holdsIn(place)` | not a vignette, not a per-reader copy, and ordinary, quiet, puzzle or the kitchen | `L/Wedges.java:77-79` |
| `LabyrinthPacing.ordinary(place)` in `INTERIOR` | plain gray corridors | `L/HallWalkers.java:135`; `L/LabyrinthPacing.java:23-36` |
| `here.isGray() && !LabyrinthPacing.quiet(here)`, or the manor's own footprint | the House, manor included | `GrowlChanges.placeFor`, `L/GrowlChanges.java:33-43` |

`LabyrinthPlaces.placeAt(origin, pos)` (`L/LabyrinthPlaces.java:251-263`) answers by slot (`slotBounds` and `reach`, lines
201-227), and a slot is the room **and its vestibule** (`placeBounds`, lines 181-197). So a reader standing in the copied
stretch of gray hall behind a vignette's entry door is, to `placeAt`, in the vignette; and a reader in a gray hall's
vestibule that was copied from a vignette's last room is in the gray hall.

A vignette has two doors of its own, both registered: its entry (`return`) and its fitted onward door
(`L/OnwardDoors.java:26, 48-49, 83-85`: "Every vignette has a way on into the ordinary halls"). Seen from the hall, the
way in is a class A door of a gray place. These are where the rule is tested.

**Leaks I found (the House's verbs working inside a vignette today):**

1. **Knocking from inside.** `DoorSounds.strike` (`L/DoorSounds.java:171-177`) tests only that the dimension is one of the
   House's and that the struck block is a shut registered door. A reader inside a vignette who left-clicks its entry door or
   its onward door knocks, the knock is carried to the far side for them, and players there are told.
2. **Listening from inside.** `DoorSounds.tick` (`L/DoorSounds.java:228-241`) runs `listen` for every living player in a
   House dimension. Inside a vignette, at its entry door, `farPlace` (lines 150-155) resolves the reader's own way back to
   the hall they came from, and if that hall carries they hear it. In practice only FLOODED_PASSAGE, BENT_CISTERN and
   FAMILIAR_KITCHEN carry among gray places (`L/DoorSounds.java:79-87`; Kinds checked against `L/LabyrinthPlace.java`
   lines 73, 281, 448), so it is rarely heard, but the verb is live.
3. **Footsteps across the door.** `HouseCarry.tick` (`L/HouseCarry.java:37-78`) has no place test either: in `INTERIOR`, a
   reader inside a vignette at its shut entry door hears other players walking near the far side.

In the other direction, a knock or a door's thud started in the hall **lands inside the vignette**: the far knock is
played at the vignette's entry door and readers within 6 blocks of it are told "Someone knocks, on the other side of the
door." (`L/DoorSounds.java:194-197`; the thud, lines 208-221). That is one reader signalling another ("sound follows the
House's actual connections, so readers can find each other", `docs/DOOR_SOUNDS_0_4_229.md`), but it is a House verb with
an effect inside a story, so it needs a ruling (section 8).

What already stops at the door: the wedge (`holdsIn`), the drafts, Johnny's corridor walks, and the fire doors' own
objects, which "belong to the hall" and are taken back from whoever carries them out of it (`leaveBehind`,
`L/FireDoors.java:63-75`, called at line 236).

A caution for whoever writes the stop: READ_FURTHER_DOWN is an INTERLUDE whose whole lesson is the knock, and it runs
through the same `strike` (`L/DoorSounds.java:183-184`). A test written as "gray only" would break it; "not a vignette"
would not.

### 4.3 Listening

**Is it already general?** For registered doors, yes in mechanism and no in content.

- It works at every shut registered door, from either side, in all three dimensions, per reader, without dealing
  (`L/DoorSounds.java:228-291`).
- It is silent unless the far place "carries" (`CARRIES`/`SOURCES`, `L/DoorSounds.java:79-117`). Of 153 gray places three
  carry. From a hall, a silent door is equally an undealt door, a resident's door, or a door to any ordinary gray room.
- It does nothing at class D, E, F and G doors (3.1 to 3.4), because both resolvers return `data.doorAt(...)`
  (`L/DoorSounds.java:257, 285`).
- `HouseCarry` adds live footsteps and voices only in `INTERIOR`, only when the far side is loaded, in the same dimension
  and at least 16 blocks off (`L/HouseCarry.java:60`).

**What it would take.**

1. *More rooms that carry.* A `Source` is `(server, data, listener, base) -> Through(carry, volume)`
   (`L/DoorSounds.java:96-117`); adding a gray place is one map entry plus, for a new kind of sound, a `Carry` constant
   (sound id, repeat interval, the line shown the first time, `L/DoorSounds.java:48-70`) and its audio
   (`tools/generate_door_sound_audio.py`, named at `L/DoorSounds.java:45`). The standing rule is `L/DoorSounds.java:91-95`:
   "a room sounds through its door as it is now ... Ordinary sounds are to be trusted, so that the ones that cannot be are
   felt." Note that `Carry.EMPTY` ("nothing: the hollow sound of a room with nothing moving in it", line 54) already
   means something specific (a flat emptied, a family driven out); giving it to every plain hall would spend that.
2. *Doors that are not registered.* A second resolver beside `doorAt` in `focusedDoor` and `nearestClosed`: any shut
   `DoorBlock` in a gray place or the manor, whose far side is simply the cell beyond it in the same level. That needs no
   dealing and no remote chunk. What is worth hearing there is whoever the place puts behind the door (the Sphinx, Johnny
   beyond the heavy door, the cleaner, a kitchen visitor in the passage): each is a hook into that place's controller.
3. *The manor.* Its six interior doors lead to real rooms; its front and back doors lead to the other dimension at the same
   coordinates. `docs/HOUSE_DOOR_SWING.md` names a `HouseSoundBridge` that carries the latch's click across; I did not read
   it.
4. *The stop.* A place test on the listener in `strike`, `tick`/`listen` and `HouseCarry.tick` (4.2).

**In play.** Listening becomes the House's standing sense. The cost is that the reader learns to sort doors by ear before
opening them; the dealer today lets only leaks do that, and makes 15% of gray leaks lie on purpose
(`L/LabyrinthDealer.java:33-34`).

### 4.4 Peeking (a crack, without travelling or dealing)

**What exists.** One place: the fire doors (2.2). The crack is a real block state everyone sees; the hold on it belongs to
one reader's uuid and lasts while they keep crouched, empty-handed and facing; body collision stays shut. And two
fixtures: the Sphinx's letter flaps, and the way an entry door "just opens" from inside.

**Class A is the hard case.** Nothing stands behind the block. The only way the House ever shows the far room is `arrive`:
copy the hall in behind the far entry, move the reader into the copy, open the far entry (1.6). That is travelling, and it
carries everything a crossing carries: the next hall's doors are dealt (`arriveAt`, `L/LabyrinthDoors.java:480`), a return
waypoint is pushed (line 470), the 600-tick follow window opens (line 249), a private scene's copy is claimed (lines
215-226), a story visit begins (`VignetteGate.begin`, `L/VignetteGate.java:20`), and the reader's body is inside the
destination's slot, where every controller that asks `placeAt` will count them present (for example
`L/LabyrinthHazards.java:372-373`). Splitting `arrive` into "look" and "commit" would put a House reader inside a
vignette's slot before the story has begun for them, which is the leak the rule forbids. And today a reader who does
cross, looks and steps back out pays for it: the story is dormant behind that door until they have been away
(`L/VignetteGate.java:70-81`).

So for class A a peek can only be one of:

- **A sense, not a view.** What already comes under the door: the bleed (`L/LabyrinthDoorLeaks.java:37-49`), the room's
  sound, steps at the far side. A crouch at the foot of the door could gather these into one deliberate act. It would
  have to respect what the dealer hides: a door that does not leak shows nothing, and a lying leak still lies.
  `leadsTo` may also differ from where `use` delivers (1.4).
- **A per-reader illusion.** Precedents: a door opened for one reader by a block-update packet ("the door opens for them
  alone", `L/Corner.java:385-387`) and the manor's "It opens onto plaster." (`H/HouseRemembers.java:322`). On a hall door
  this shows the fabric, every time, and the door is still shut on the server.
- **Nothing**, said well: the door has no gap to look through.

**Class B is easy and nearly there.** A click already opens it. A crouched "crack" would need either a per-reader packet
(the door is a vanilla block with only open and shut) or a custom block with an `ajar` state like `FireDoorBlock`
(`L/FireDoorBlock.java:45`); the second changes what block every entry door is and so the layout. What the reader sees is
the shared vestibule: a block copy with nobody in it, possibly of someone else's hall (1.7). It is not a live view of the
hall behind them. Kitchen visitors are the one thing that is ever put there (`L/KitchenVisitors.java:333-340`).

**Class D is a real peek.** The next room is there. The same two techniques apply. Watch for: the House rehanging and
shutting manor doors unseen (`H/HouseShiftEffects.java:302-338`; a door a reader is peeking through is "watched" only if
they look at it); the study door, which must never show the manor's bookshelves behind it once the room is revealed
(`C/HouseRoomDoorClient.java:18-23`); doors on closers, where a peek is also a hold (TRUANT_DOOR shuts in 14 ticks, the
spring doors in 30); latched and iron doors, which are puzzles' locks.

**The gesture.** `LabyrinthDoors.onRightClickBlock` cancels and calls `use` for every click, crouched or not
(`L/LabyrinthDoors.java:101-115`). A peek on a registered door needs a branch before `use`, and the Goatman trailer shows
the rule to copy: a crouched use that is "just out of reach" must tell the reader so and stop. "A missed grip must never
turn into opening the latch." (`L/GoatmanVignette.java:1377-1380`). Crouch with an empty hand is already taken at the
same doors by aimed listening (`L/DoorSounds.java:244-245`), which is passive, so the two can coexist: listening needs no
click.

**In play.** A peek that is honest at class A doors is a sense, and the House already has that sense. A peek that is a
view works only where a real room is next door, which is the manor and the handful of rooms in 3.2. That is a real verb
for the manor and for fleeing (look before you go through), and close to nothing in the 150 halls unless it is the
illusion.

### 4.5 Holding a door shut against something on the other side

**What exists.** The fire doors only: what follows the readers is not an entity but a position (`FZ`) that steps every 7
ticks; a shut door holds it 80 ticks, a chair under the bar 80 more (`L/FireDoors.java:294-309`); a reader can also hold a
*closing* door open for 60 ticks (lines 273-288). Sampling is per tick through `facing` (lines 116-122), so turning,
leaving or logging out lets go; the budget is per door per cycle and does not stack or reset between readers.

**What comes through House doors today.** I found only these actors that work a door in gray places: the fire doors'
follower; Johnny (opens the way on for a reader, stands in a doorway, holds or abandons the heavy door, sets the shed's
hasp); kitchen visitors (benign by rule); the window cleaner (his own doors); the Sphinx (leans on her doors). The Mother
of Strays' controller does not touch doors (`git grep` for door in `L/LabyrinthEncounters.java` finds nothing). In the
manor the House itself shuts doors unseen. Nothing hostile comes through a registered door at a reader today. (Mapping the
House's threats is another assignment; this is only what I saw from the doors' side.)

**What it would take.**

- *Something to hold against.* At a class A door nothing can physically arrive, so the pressure is authored, like the
  fire doors' follower or Pell's cane (`L/PellAfterlife.java`): sound and a rattling leaf. Because class A doors lead
  somewhere different for each reader, a presence "behind" one is per reader, while the leaf is one shared block; what one
  reader hears at a door another reader need not. At a class B door the presence can be real and shared: an actor made in
  the vestibule, as kitchen visitors are.
- *The hold.* Vanilla doors need none against hands (the server cancels every click on a registered door), so "held"
  is a fact the threat's controller asks for: who is crouched, empty-handed, close and facing, sampled when the blow
  lands. `FireDoors.facing` and `GoatmanStalking.bracing` are the two existing tests and they agree on the shape.
- *State.* Follow the fire doors: shared per door (a budget, the holder's uuid for the line they are shown), saved with the
  room, cleared when the hall is empty (`AWAY = 200`, `L/FireDoors.java:48, 229-230`).
- *A way out.* An entry door cannot be pushed shut by hand at all today (2.1): the hold would first have to shut it, and
  must respect `othersAtDoor`, a wedge, and the Drawing (`L/LabyrinthDoors.java:562-566`). And a held entry door is the
  reader's only way back.

**In play.** Without a threat that uses doors, holding shut is an empty gesture on 150 halls. With one, it is the fire
doors' idea made general: a door buys time, a chair buys more, and letting go has a price.

### 4.6 Wedging a door with a dragged chair

**What exists.**

- The loose chair of the dust rooms and the kitchen (`TraceBlock.Kind.CHAIR`): a right-click pulls it one block toward the
  reader, crouching turns it; it goes onto bare floor or dust with headroom and "never into anyone"; it stays where it is
  left (`L/TraceRooms.java:209-236`; `docs/TRACES_0_4_231.md`; `docs/KITCHEN_AND_DOORS_0_4_239.md`). In a cell on either
  side of a **spring door** it holds that door (`chairIn`, line 248; `held`, lines 278-282). Nothing else asks about it.
- The household furniture of the four homes (`HouseholdFurnitureBlock`) moves only inside its home, and its route must
  "keep its two entrance squares clear" (`L/DomesticChairs.java:118-119`).
- The fire doors' chair is an item from a bay, set into the door's own block state (2.2).
- The wedge item (2.1).

**What it would take, by class.**

- *Class B (entry doors).* The door is shut in four places, all of which already ask `Wedges.at`:
  `L/LabyrinthDoors.java:449` (arriving), `562-566` (shut behind), `664` (going back), `909` (`wakeDeeper`). A chair test would sit beside
  each. But a wedge does three more things than hold the leaf, and a chair would have to do them or deliberately not:
  it pins the owner's route (`Wedges.pin`, `L/Wedges.java:67-70`; `L/LabyrinthDealer.java:455`), it keeps growls from
  re-dealing that door (`docs/TRACES_0_4_231.md`), and it stops anyone coming in by that door from another hall
  (`L/Wedges.java:48-49, 181, 199-231`), because an open entry door shows one particular copied hall and the next arrival
  would overwrite it in plain sight. A chair that holds an entry door without that record breaks the picture the first
  time a friend arrives. A chair that carries the record is a second wedge, against "one to a reader, ever", and it would
  undo the sprung rooms' puzzle, whose point is that "One wedge holds one door. The other is held by the room's loose
  chair" (`docs/TRACES_0_4_231.md`).
- *Where the chair stands.* Of the two cells beside an entry door, the one outside is vestibule: the next arrival's copy
  overwrites it (unless a player stands there) and `copyVestibule` copies any block state it finds in front of the source
  door, a chair included (`L/LabyrinthDoors.java:1036-1077`). The one inside is the room's only doorway.
- *Class D on closers.* TRUANT_DOOR's closer would need the same `held` test the spring doors have; but there the held
  door is Johnny's help and is counted on his record (3.6).
- *Class A.* The leaf never opens here, so there is nothing to wedge open. Wedging it shut is 4.5.
- *The manor.* A chair in a doorway could exempt that door from `HouseShiftEffects.doors` (which already skips watched
  doors). The manor's chairs are the furniture assignment's.

**In play.** On closers' doors and in the manor a chair in the doorway reads at once and costs little. On entry doors it
is the wedge's verb again, with the wedge's multiplayer consequences.

### 4.7 Multiplayer checklist for any of the four

- What a door leads to is per reader; anything shown or heard "behind" a class A door must be sent to one reader
  (`ClientboundSoundPacket` to the listener, `L/DoorSounds.java:271`; block-update packets, `L/Corner.java:385-387`).
- The leaf is shared: a state on it (ajar, held, wedged) is seen by all and needs an owner uuid for anything personal
  (`Peek<i>`, `O<i>` in the fire doors; `Owner` in `wedges_0231`).
- Followers within 600 ticks take the leader's destination (`L/GroupCrossings.java:40, 56-88`): what a reader sensed at a
  door can change the moment a friend goes through it.
- Doors are not shut on a second player (`othersAtDoor`), and a copied vestibule skips occupied cells.
- In-memory maps (`DoorSounds`, `HouseCarry`, `GroupCrossings`, the Truant's scene, `movingDoorIndex`) are lost on restart;
  anything a reader would notice missing must be saved in `LabyrinthData` state, as the fire doors and wedges are.
- A registered position is not always a door (the thresholds): test the block, as `DoorSounds` does
  (`L/DoorSounds.java:175, 255, 286`).


---

## 5. The three "shoulder against a door" mechanics inside vignettes

All three are vignette code, on doors that are **not** registered labyrinth doors, and none of them calls or is called by
`FireDoors`, `Wedges`, `DoorSounds` or `TraceRooms`. They are described here so that a House verb can be told apart from
them, in gesture and in words, and so that nobody "unifies" them.

### 5.1 Goatman (GOATMAN, ONE_SHOT, `L/LabyrinthPlace.java:183`): a weight sampled on each blow

During the night's vigil a reader who **crouches, empty-handed, indoors, close to the inside face of the trailer door and
facing it** is "bracing" (`L/GoatmanStalking.java:363-371`; the reader must also be an active, unfailed member of the
night's cohort, line 370). Nothing is stored while they stand there. The test is run **once per blow**, inside `impact`
(`L/GoatmanStalking.java:372-393`): for a blow of force 2 or 3 on the shut door (line 380), every reader bracing at that
instant has `HeldDoor0824` raised by one in their cohort entry (lines 383-386; the constant is line 362), the cousin at
the latch says so once for the room (`HeldSaid0824`, line 387), and the frame takes one step less shock
(`int shock=held?force-1:force`, line 389: a quieter sound, fewer splinters, a smaller jolt on the door's block entity,
lines 390-393). The comment at line 378 is the design: "Keep the knock pattern, voice timing and window route intact.
Only the frame's response changes." So bracing changes how the blow feels and what is remembered, never what the night
does. The javadoc says why it is sampled: "Sample on each blow, so a reader who turns, leaves or disconnects cannot keep
holding the door, and two hands never stack." (`L/GoatmanStalking.java:359-360`). The click is only a courtesy: a
crouched use on the shut door during the vigil answers "You put your shoulder against the door." or "You are not near
enough to put your weight on it. Face it, empty-handed." and is swallowed, because "A missed grip must never turn into
opening the latch." (`L/GoatmanVignette.java:1376-1382`); an uncrouched use is the latch, which is how the night is lost.
It bleeds **out** in words only: the count is copied to the reader's own record at morning
(`L/GoatmanVignette.java:1175`) and the account then says "I put my shoulder to it and felt every blow come through."
(`L/GoatmanVignette.java:1137-1140`). State: the room's saved run record (per-reader cohort entries), then the reader's
personal record. Added in 0.4.824 (the comments at `L/GoatmanStalking.java:381` and `L/GoatmanVignette.java:1137`).

### 5.2 The List (THE_LIST, RECURRING, `L/LabyrinthPlace.java:737`): a click that enlists the reader on a door

In a hunt, a reader "on Amber's side" (a participant who is not wearing the slasher's body, `side`,
`L/TheListAmber.java:44-47`) **right-clicks a shut door** within 4 blocks that the slasher could strike, and is from
then on one of that door's bracers (`brace`, `L/TheListAmber.java:56-71`; no crouch, no empty-hand test, nothing to keep
pressed). The door keeps a set of at most two bracers in memory, keyed by where its lower half stands
(`BRACED`, `L/TheListAmber.java:39-40`; `MOST=2`, line 37). The effect is arithmetic on the slasher's blows: a door needs
its usual number **plus three for each bracer who is still alive and within reach when the blow lands** (`extra`,
`L/TheListAmber.java:48-53`; `BRACE=3`, `REACH=4`, lines 37-38; `need=base+TheListAmber.extra(l,at)`,
`L/TheListBody.java:504`). The opponent is another reader, in the slasher's body, who is told when it is working:
"The door jumps in its frame. Somebody on this side is holding it." (`BRACE_HOLDS`, `L/TheListTexts.java:137`, chosen at
`L/TheListBody.java:505`). The bracer's own lines are "You get your shoulder against the door and your feet set.",
"You're already holding it." and "There's no room on the door for anyone else." (`L/TheListTexts.java:136-137`). The set
is dropped when the door gives (`unbrace`, line 73, called at `L/TheListBody.java:511, 521`), when the hunt ends in that
town (`clear`, line 75, called at `L/TheListHunt.java:327`) and when the server stops (lines 107-108). The two call sites
are `L/TheList.java:58` (a bolted steel door: strike, else brace, else "bolted") and `L/TheList.java:67`, which excludes
the scene's ONWARD door by name; the slasher's strike excludes it too (`L/TheListBody.java:495`). Each brace is counted
on the reader's record (`own.Braced`, line 69). State: an in-memory map per door, plus a per-reader count.

### 5.3 Pinehook (PINEHOOK, ONE_SHOT, `L/LabyrinthPlace.java:640`): a bar dropped across a door from outside

There is no shoulder here. A timber leans beside the boathouse door (`BRACE_LEANING`, `L/PinehookSite.java:99, 329`); a
click drops it into brackets across the door (`BRACE_ACROSS`), sets the run's shared flag `braced` and marks the reader
"BracedDoor"; a click on the bar lifts it back (`L/Pinehook.java:1480-1483`; the flag is `L/Pinehook.java:146`, reset at
424 and 428). The reader is told "You drop the timber into the brackets across the door. Nobody's opening it now, from
either side." (`L/PinehookTexts.java:167`). What it holds in is a person: Len, inside, asks "Is something against the
door? Who's done that? I can't get the door open." and the reader answers "It's to keep her out." or "So you stay where
you are." (`L/Pinehook.java:1348-1352`; `L/PinehookTexts.java:168-170`), which is recorded as "BracedForLen" or
"BracedAgainstLen". When the killer comes in by the slip, Len gets out and runs only if the door is not barred
(`if(!r.braced){lenFlees(l,r);toSafe(l,r);return;}`, `L/Pinehook.java:861`; `lenFlees`, lines 894-897; also line 1025);
barred in, he is attacked and dies when the clock runs out (lines 862-864), unless a reader lifts the bar during the
attack ("LetLenOut", line 1482). State: one flag for the whole run, shared by everyone in it, and marks on each
reader's own record. It is a choice the scene judges, not a hold.

### 5.4 A fourth neighbour: `KillerDoors` (the Elk scenes' killer at an ordinary door)

Not a reader's verb, but the same picture from the other side. The killer of the Elk scenes (ELK_LOT, ELK_FAN,
ELK_CARCASSES, `L/LabyrinthPlace.java:213, 214, 219`; callers `L/KillerNavigation.java:74-75`, `L/CarcassHunt.java:95`,
`L/ElkHunt.java:372`) stops at a shut wooden door across his path, waits 200 ticks, shows cracks for the last 60 and
then destroys the door (`WAIT_TICKS`, `CRACK_TICKS`, `L/KillerDoors.java:20`; `work`, lines 61-88). "Opening or changing
the original door cancels demolition" (line 60). `breakable` refuses any door with a block entity and any **registered**
door (`LabyrinthData...doorAt(...)==null`, line 33) and obeys the mob-griefing game rule (line 27). The reader has no
verb against it. It matters to this work because it acts on exactly the kind of door (a plain unregistered wooden door,
class D of 4.0) that House verbs would newly give state to.

### 5.5 Side by side

| | Gesture | Is it held? | Where the state lives | What it changes | Who is on the other side |
|---|---|---|---|---|---|
| Goatman | crouch, empty hand, stand at the door facing it | yes, and sampled per blow; nothing persists between blows | room run record (per-reader count), then personal record | the feel of each blow and the morning's account; not the outcome | a scripted actor |
| The List | one right-click on a shut door | no; it counts while the reader stays within 4 blocks, alive | in-memory set per door (max 2), per-reader count | 3 more blows per bracer before the door gives | another reader |
| Pinehook | click a timber block; click again to lift | no; a block state | one shared run flag, per-reader marks | whether a person inside can leave | a person the reader has just talked to |
| Fire doors (House, for contrast) | crouch close, empty hand: a door "will open a crack for you, or wait while you hold it" (`L/FireDoors.java:165`) | yes, with a grip that runs out ("You catch the door." / "The bar slips out of your hand.", lines 280-281) | the room's shared hazard tag, with an owner per door | a closing door stays open, or a slam is taken | the House's own closer |

What follows for House verbs:

- **Words.** "Shoulder" is already the word of two vignettes ("You put your shoulder against the door.", "You get your
  shoulder against the door and your feet set."). The House's own door so far speaks of catching and of the bar. A House
  hold that says "shoulder" will read as the Goatman's or The List's verb leaking home. That is only acceptable as a
  deliberate bleed-out (part B), earned in that vignette.
- **Gesture.** The House's existing gesture and the Goatman's are the same (crouch, empty hand, at the door). That is a
  consistency worth keeping, and it is safe as long as each is tested by place first: the Goatman's test never leaves
  its trailer (it checks `GoatmanWoods.indoors` and the room's phase), and a House test must never pass inside a
  vignette's slot.
- **Sampling.** The Goatman's rule ("sample on each blow") is the multiplayer-safe pattern for a House hold too: no
  "is holding" flag to go stale when a reader disconnects, turns away or is moved by a crossing. The fire doors already
  work this way with a per-tick grip (`L/FireDoors.java:273-288`).
- **Separation in code.** The List's brace is a plain right-click on a shut door, with no crouch. A House-wide
  right-click door handler that runs first and cancels would take that click away inside THE_LIST. Any House door
  handler must decide by place before it touches the event (4.2), and must not key state by block position in a way
  another system reads (`KillerDoors` matches on the door's block state: an AJAR or re-hung House door block under an
  Elk killer would cancel or confuse its demolition; this cannot happen while House verbs stop at the vignette's door,
  which is the point).
- **Outcome.** None of the three vignette mechanics lets the reader win by holding. The Goatman's changes nothing, The
  List's buys time, Pinehook's is judged. If the House's hold is to be consistent with them it should buy time or change
  what is remembered, and should not be a way to defeat a hall's threat outright. That is a design call for the owner
  (section 8).

---

## 6. Risks: how the planned work could break something

Ordered by how likely I think each is to bite. Every one is a thing the code does today, not a guess about new code.

1. **A House door handler that cancels a click before it knows where it is.** Vignette clicks sit at the back of the
   queue: the literary vignettes' dispatcher is `@SubscribeEvent(priority=EventPriority.LOWEST)` and returns at once
   `if(e.isCanceled()...)` (`L/LiteraryVignettes.java:289`); The List's brace is reached from it
   (`L/LiteraryVignettes.java:365` to `L/TheList.java:53, 58, 67`); Pinehook's timber is a block's own use
   (`L/PinehookBlock.java:118` to `L/Pinehook.java:1398, 1480-1483`), which a cancelled event never reaches, and its
   door knock is a default-priority listener (`L/Pinehook.java:1378`). A new handler for "any door in the House" that
   cancels a right-click on a plain `DoorBlock` at default or higher priority, without first testing the place, turns
   those off. This is the most direct way for the House to bleed **in**. Same for left-click: `DoorSounds.strike` already
   takes left-clicks on registered doors inside vignettes (4.2, leak 1).
2. **"Gray only" written where "not a vignette" is meant.** READ_FURTHER_DOWN is `Kind.INTERLUDE`
   (`L/LabyrinthPlace.java:316`) and teaches the knock through the same `strike` (`L/HouseReadHall.java:47-54`;
   `L/DoorSounds.java:183-184`). The two hallways are `Kind.HALLWAY`. The kitchen is GRAY but must frighten nobody
   (`docs/KITCHEN_AND_DOORS_0_4_239.md`). Quiet rooms are GRAY but each reader's own (`docs/HELD_DOORS_0_4_400.md`). A
   single predicate will be wrong for at least one of these; the five tests in 4.2 differ for a reason.
3. **`placeAt` counts the vestibule as the place** (`L/LabyrinthPlaces.java:181-197, 251-263`). A verb gated on "the
   reader is in a gray place" stops working in the 16 blocks of copied hall behind a vignette's entry door (correct by the
   owner's rule, but it looks like hall), and keeps working in a gray hall's vestibule that was copied from a vignette's
   last room (it looks like the vignette). Chairs, wedges and anything dragged can be standing in either.
4. **A gesture branch in front of `LabyrinthDoors.use` gets round its refusals.** `onRightClickBlock` cancels and calls
   `use` for every main-hand click on a registered position, crouched or not (`L/LabyrinthDoors.java:101-115`), and `use`
   refuses in a fixed order before it does anything else: a walker in the doorway (130), a hazard's wrong door (132), a
   puzzle's held door (133), a dormant story door (138-139), a locked onward door (140-145), a resident's door (154-162).
   A crouch-to-peek or crouch-to-hold test added before `use` (or in `HouseSitting.onRightClick`, whose order against
   `LabyrinthDoors` at equal priority I could not determine, section 7) would answer at doors that are meant to refuse,
   and could show what is behind a puzzle's or a hazard's door.
5. **Dealing or building for a look.** Dealing happens on arrival in a hall (`L/LabyrinthDealer.java:403-468`) and at use
   only when undealt (`L/LabyrinthDoors.java:191-196`). `G/DoorSoundTests.java:79` asserts that listening at an undealt
   door neither deals it nor borrows; `L/HouseCarry.java:15` and `L/DoorSounds.java:242-243` state it. A peek that calls
   `deal`, `ensureReachable` (`L/LabyrinthDoors.java:171-178`) or the builder for a place nobody then enters would change
   the dealer's rhythm for that reader (the dealer reads and writes per-reader pacing and scent, e.g.
   `L/LabyrinthDealer.java:459, 783-791`). And a deal is not stable to look at: a friend who follows within 600 ticks
   takes the leader's destination, not their own (`L/GroupCrossings.java:40, 56-88`), so what a peek showed one reader can
   stop being true for that same door a moment later.
6. **Showing the far side by building it early puts the reader's eyes in a vignette.** The only place the far side
   exists is the destination's own slot, behind its entry door, after `copyVestibule` (`L/LabyrinthDoors.java:451-452,
   1036-1077`). There is no portal or second-camera code in the mod (I searched `client/`; `C/DoorSwingSocketClient.java`
   is a test harness). A true view therefore needs either a new client renderer or moving the camera into another slot,
   and the second is entering the vignette as far as `placeAt`, `Occupancy` and each scene's "inside" tests are concerned.
7. **The hall-side leaf never opens, by design.** "The corridor's own door block is never swung open, because behind it is
   only the House's fabric: the door opens on the far side, as every door does." (`docs/HALL_WALKERS_0_4_820.md`, the
   0.4.821 entry). The client also refuses to predict a swing on a shut registered door
   (`C/HouseRoomDoorClient.java:42-69`; the list is sent by `L/LabyrinthDoors.java:1294-1313`). An AJAR state on a class A
   door shows white terracotta (`SOLID`, `L/LabyrinthBuilder.java:49`) unless something is drawn there for that one reader.
8. **A chair or hold on an entry door fights four pieces of code.** The entry door is shut by `arrive`
   (`L/LabyrinthDoors.java:449`), by shut-behind (562-566), by `goBack` (664) and by `wakeDeeper` (909). Each of the four
   skips a door that has company or a wedge (`!othersAtDoor(...) && !Wedges.at(...)`); any other shut knocks the wedge out
   ("shut hard on a wedge, the wedge skids loose", 1091-1092). A chair would need the same test in all four and a rule
   for the hard shut. `copyVestibule` rewrites the cells on the outside of that door on every arrival and copies whatever
   block stands in front of the source door, a chair included (1036-1077). Without the wedge's record (`Wedges.pin`,
   `L/LabyrinthDealer.java:455`; `Wedges.way`, `L/LabyrinthDoors.java:431`) a held entry door breaks the first time a second
   reader arrives; with it, it is a second wedge, against "one to a reader, ever" (`docs/TRACES_0_4_231.md`).
9. **Shutting a reader in or out.** The entry door is the only way back (`L/LabyrinthDoors.java:163-169, 660-744`). Every
   existing mechanic refuses to shut a door on someone or to trap them (4.1, item 4). A hold or a chair that keeps an
   entry door shut "against something" can keep a second reader on the wrong side of it; `othersAtDoor`
   (`L/LabyrinthDoors.java:1080-1088`) only looks three blocks.
10. **Registered positions that are wall.** `doorAt` answers by position and never looks at the block
    (`L/LabyrinthData.java:176-185`). WATCHED_THRESHOLD and MOVING_THRESHOLD move or remove the door block while the
    registration stays (`L/HazardVariety.java:231-235`; `L/LabyrinthHazards.java:367-409`). A verb that trusts `doorAt`
    peeks, holds or wedges a wall. `DoorSounds` tests the block (`L/DoorSounds.java:175, 255, 286`); `LabyrinthDoors.use`
    relies on each hazard's own check.
11. **State kept only in memory.** `DoorSounds`, `HouseCarry`, `GroupCrossings`, the Truant's scene, the moving door's
    index and The List's `BRACED` are plain maps, gone on restart (`L/TheListAmber.java:107-108` clears on stop). The fire
    doors and the wedge are saved (`L/FireDoors.java` room tag; `wedges_0231`). A held or chair-wedged door kept in memory
    is silently free after a restart while the chair block still stands in the doorway.
12. **One leaf, many readers.** A door's block state is shared; where it leads is each reader's own. Any open, ajar,
    held or wedged state on a class A or B door is seen by everybody, and needs an owner for anything personal, as the
    fire doors keep (`Peek<i>`, `O<i>`; "One budget per closing cycle. Handing off to a second reader never resets it.",
    `L/FireDoors.java:275`).
13. **Manor doors are moved by the House when unseen.** `HouseShiftEffects` swings the six interior doors only when
    nobody watches and exempts the study door (`H/HouseShiftEffects.java:70-75, 302-338`); the front and back doors are
    seams handled at `EventPriority.HIGH` (`T:173`; `H/HouseTransitionEvents.java:569-573, 589-638`); the study door is a
    seam to the room between rooms (`H/HouseBetweenRoom.java:86, 489-510`). A chair-wedged or held manor door needs a
    rule for each of the three, or the House will swing a door "through" a chair or a seam will stop answering.
14. **The closers do not all know about chairs.** The spring doors of SPRUNG_ROOMS and AIRING_ROOMS test `held`
    (`L/TraceRooms.java:269-306`); the Truant's closer on TRUANT_DOOR does not (`L/Truant.java:297-338`), and there a
    held door is Johnny's help and is counted for him (3.6). Making the chair general changes his scene.
15. **Listening without content teaches that the verb is empty.** Only three GRAY places carry sound today (4.3). A
    listen offered at every House door will answer "nothing: the hollow sound of a room with nothing moving in it"
    (`L/DoorSounds.java:54`) almost everywhere, unless each place's controller reports what is in it now, which is new
    work per place ("a room sounds as it is now", `docs/KITCHEN_AND_DOORS_0_4_239.md`).
16. **The leak economy.** A story's door always leaks and 15 in 100 gray doors lie (`L/LabyrinthDealer.java:33-34, 614,
    620`; `L/LabyrinthDoorLeaks.java:37-75`). A truthful peek cancels the lie; a peek that repeats the leak adds nothing.
17. **House state on plain doors, and the Elk killer.** `KillerDoors` acts on unregistered wooden doors and cancels if the
    door's block state changes (`L/KillerDoors.java:26-34, 60-66`). It only runs in vignettes. If a House door verb ever
    reached a plain door inside a vignette's slot it would interfere with it. This is the same stop as risk 1, seen from
    the block's side.
18. **The fire doors are a controller, not a block.** `FireDoorBlock` only carries shape and the wedge look
    (`L/FireDoorBlock.java:45, 62-79`); the crack, the catch, the slam, the grip and the chair are all in
    `FireDoors.tick` and its room tag, written for six doors in one corridor, and its objects are taken back at the
    hall's ends (`L/FireDoors.java:63-75, 236`). Placing the block elsewhere gives an inert door. Generalising means
    lifting the controller, with its "not while someone is in the doorway" and harm cap (`L/FireDoors.java:36-37,
    248-252, 314`).
19. **Layout and protocol versions.** New door states, new blocks in built places or new client payloads touch
    `LabyrinthBuilder.VERSION` (155, `L/LabyrinthBuilder.java:44`) and the protocol number (`docs/HELD_DOORS_0_4_400.md`
    records "Protocol: 163. Layout: 130." for its own change). I did not read how a bump is applied to saved worlds
    (section 7).

### 6.1 Tests that pin today's door behaviour

I read `G/DoorSoundTests.java` in full. For the other four files I read only the test method names (they say what is
pinned). Nothing was run.

| File | Tests (line) |
|---|---|
| `G/DoorSoundTests.java` | `aDoorLeadsWhereItIsDealtForEachReaderAndFromInsideBackTheWayTheyCame` (28); `aKnockCarriesThroughAResidentKnocksBackAndARoomIsHeardThroughItsDoor` (54), which includes the undealt-door assertion at line 79; `aRoomSoundsThroughItsDoorAsItIsNow` (105) |
| `G/FireDoorsTests.java` | `theDoorsCloseAndTheNextOneFollows` (48); `wedgesHoldTheDoors` (85); `somethingComesFromBehind` (122); `noDoorShutsOnAnyoneInIt` (166); `aHeldDoorIsTheirsOnlyWhileItIsHeld` (198) |
| `G/SharedDoorTests.java` | `entryDoorsShutOncePerCrossingAndNeverOnAnotherExplorer` (47); `aReaderPutInASecondPlaceStepsOnFromThere` (145) |
| `G/TraceRoomTests.java` | `theShutUpRoomsKeepPrintsAndTheChairWhereItWasDragged` (48); `theCloakroomsFarDoorGivesOnlyWhileTheDoorBehindIsHeld` (89); `theSprungRoomsNeedBothDoorsHeldTheWedgeAndTheChair` (125); `aWedgeHoldsTheDoorAReaderCameInByAndTheHallBehindIt` (155) |
| `G/SeamDoorTests.java` | the manor's front and back doors: `realExitOpensBothDoorHalvesUntilTheWaitingPlayerPasses` (109); `aDoorClickedFromFullReachIsNotUndoneOnArrival` (134); `aDoorStaysOpenForTheNextPlayerAndShutsOnceNobodyIsAtIt` (156); `aHandleClickWaitsShutThenOpensWhenTheFrameLifts` (194); `withoutTheClientsWordTheFarDoorOpensAfterThreeSeconds` (253); `everyHingeTurnsTheShutDoorOntoTheOpenOne` (266) |

Also present and not read: `G/HallWalkerTests.java`, `G/FamiliarRoomTests.java`, `G/CoopTests.java`,
`G/SubmergedDoorwayTests.java`, `G/TruantTests.java`, `G/TruantYardTests.java`, `G/TruantServiceTests.java`.

---

## 7. Not determined

Things I looked for and could not settle by reading, or did not read. None of these is a guess dressed as a fact
elsewhere in this map; where an earlier section leans on one it says so.

1. **A click on bare wall at a registered MOVING_THRESHOLD position.** By reading, it would cross: the place registers
   three `dealt` positions (`L/LabyrinthPlace.java:98-103`); its controller keeps the door block at one of them and wall at
   the other two (`L/LabyrinthHazards.java:61-65, 402-409`); `doorAt` goes by position (`L/LabyrinthData.java:176-185`);
   neither `onRightClickBlock` nor `use` tests the block (`L/LabyrinthDoors.java:101-115`, and no `DoorBlock` or
   `getBlockState` test anywhere in lines 121-252); `HazardVariety.blocksDoor` refuses the wrong index for
   WATCHED_THRESHOLD only (`L/HazardVariety.java:242`); `LabyrinthDoors.java` never names MOVING_THRESHOLD. I could not
   run the game, and the two mentions in tests are a tier list (`G/LabyrinthTests.java:600`) and a build that asserts
   "the moving-threshold room exposes exactly one exit at a time" (lines 633-641), not a click on the wall. If it is
   real it is an existing hole, and the same hole any new verb keyed on `doorAt` would inherit.
2. **Listener order at equal priority.** `HouseSitting.onRightClick` (`T:156`) and `LabyrinthDoors.onRightClickBlock`
   (`T:206`) are both default priority; `HouseSitting.onRightClick` does not test `isCanceled`
   (`H/HouseSitting.java:137-153`). I did not read the event bus library to confirm that equal-priority listeners run in
   registration order. It matters to anyone adding a door gesture to `HouseSitting`. The safe model is the wedge's own
   handler, which is `@SubscribeEvent(priority=EventPriority.HIGH)` and tests dimension, block and place before it cancels
   (`L/Wedges.java:82-97`: it cancels at line 90, only after `takes` has asked `holdsIn`; "with the wedge in hand every
   other door is used as ever", line 89).
3. **Whether a loose chair physically blocks a one-wide doorway.** I read how it is dragged and where it may stand
   (`L/TraceRooms.java:209-236, 248`) but not `TraceBlock`'s collision shape.
4. **At which moment a story is spent for a reader**, at the deal or on entry. Availability is each story's own
   `canDeal` (`L/LabyrinthDealer.java:78-92`); I did not trace where each record is written. It decides how costly a
   dealt-but-never-entered door is.
5. **Whether a click on the Sphinx's doors themselves is cancelled**, as opposed to her latch and flap (`L/Sphinx.java`).
6. **What the manor's trapdoor fittings dress, and whether any is meant to open** (`H/HouseInteriors.java:147-148, 263`).
7. **Whether FEET_UP_LATER keeps its attic hatch operable** (3.3).
8. **Room names for four of the manor's interior doors** (3.1): scullery, literary bedroom, maker's loft and box room are
   my inference from the room boxes in `H/HouseLayout.java:246-261`, not labels in the door list.
9. **How a layout or protocol version bump is applied to a saved world** (`L/LabyrinthBuilder.java:44`).
10. **Whether any test or story depends on `DoorSounds` or `HouseCarry` working from inside a vignette** (the three leaks
    of 4.2). I found none in `G/DoorSoundTests.java`; I did not search every story's code for a reliance on being heard
    through its own entry door.
11. **Files named in this map and not read:** `HouseSoundBridge` (named by `docs/HOUSE_DOOR_SWING.md`; registered at
    `T:182-183`), `HollowayHalls`, the gametests listed in 6.1 as not read. Docs not read in full:
    `docs/DOOR_BLEEDS_0_4_576.md`, `docs/ONWARD_DOORS_0_4_144.md`, the three `docs/FURTHER_DOWN_0_4_78x.md`,
    `docs/FOUR_HALLS_0_4_391.md`, `docs/SUBMERGED_DOORWAY_0_4_806.md`.
12. **Items in 3.3 and 3.4 marked "first pass"** were found by `git grep` and not each re-read line by line.
13. **The House's threats** (what could plausibly be on the other side of a door) are another assignment's map; 4.5 lists
    only the actors I met while reading the doors.

---

## 8. Open questions for the owner

1. **Is a knock heard inside a story a bleed-in?** Today a reader in the hall can knock on a story's door and readers
   inside, within 6 blocks of its entry door, are told "Someone knocks, on the other side of the door."
   (`L/DoorSounds.java:194-197`); a door's thud lands there too (lines 208-221). It is one reader reaching another, and
   `docs/DOOR_SOUNDS_0_4_229.md` wants readers to find each other this way. By the rule as written it is the House working
   inside a story.
2. **And the other way: may a reader inside a story knock on, listen at, or hear footsteps through its own doors?** Today
   they can (4.2, leaks 1 to 3). Stopping it is one place test in each of `DoorSounds.strike`, `DoorSounds.tick` and
   `HouseCarry.tick`. Is the story's side of its entry door the story's, or the House's?
3. **Where exactly is the door?** The 16 blocks of copied hall behind a story's entry door look like the hall and count as
   the story (`L/LabyrinthPlaces.java:181-197`). Do House verbs work there? (By `placeAt`, no. To a reader's eye, they
   are still in the hall they just left, until the door shuts behind them.)
4. **Are interludes and quiet rooms "the House"?** READ_FURTHER_DOWN is an interlude that teaches the knock; the kitchen
   is gray but must frighten nobody; quiet rooms are each reader's own. Which of the four verbs run in them?
5. **Should a peek at an ordinary hall door exist at all?** Nothing is behind the leaf (1.7). The honest options are a
   sense (sound, air, light under the door, as the leaks already give), a picture drawn for one reader, or nothing. A true
   look means dealing and building for a look, which the code forbids in three places (4.1, item 1), and it would undo
   the lying doors. Is the peek meant for class A doors, or only for doors with a real room behind them (entry doors
   from inside, interior doors, the manor)?
6. **What is on the other side?** Holding a door shut needs something that comes to doors. Today only the fire doors'
   follower does. Is the hold meant to answer existing things (the walker in the corridor, whatever the threats map
   lists), or does part A add a presence at doors? If the latter, is it per reader (as a door's destination is) or one
   thing every reader at that door feels?
7. **May a hold win?** The three story mechanics never let holding decide the outcome (5.5). Should the House's hold buy
   time only, as the fire doors do, with a grip that runs out?
8. **Is a dragged chair a second wedge?** On an entry door a chair either carries the wedge's record (and then "one to a
   reader, ever" no longer means much, and the sprung rooms' two-doors puzzle changes) or it does not (and the next
   arrival's vestibule copy overwrites or duplicates it). Which, or are chairs kept to interior doors and closers?
9. **Johnny's door.** Should TRUANT_DOOR's closer respect a chair? Today holding that door is his to do, and is counted.
10. **Manor doors.** May a reader hold or chair a manor door against the House's own unseen swinging
    (`H/HouseShiftEffects.java:302-338`)? The study door is a seam and is already exempt (line 337).
11. **The word "shoulder".** Keep it for the two stories that use it and give the House its own words ("catch", "the
    bar"), or make "put your shoulder to it" a bleed-out earned in the Goatman's night?
12. **Residents' doors.** The eight locked doors of HOTEL_HALLWAY knock back (`L/DoorSounds.java:186-188, 229-232`). Are
    they House doors for listening and peeking (a keyhole), or left as they are?
13. **The moving threshold** (section 7, item 1): if a click on its bare wall does cross, is that wanted (the door is
    "there" whether or not it is seen) or a hole to close before door verbs are added on top of `doorAt`?

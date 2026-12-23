# Vignettes 1: what the reader's body does, what records it, and what it could earn in the House

Slice: 37 places, FLOORBOARDS to COSTUME_NIGHT, in `LabyrinthPlace` order.

This is read-only research. Nothing in the repository was changed and nothing was built or run. Every statement about behaviour comes from reading the source and the docs in the working tree; none of it was seen in a running game. Where something could not be determined, it says so.

**Path shorthand.** `L/` is `src/main/java/io/github/knaitoe/theoldesthouse/labyrinth/`. `H/` is `src/main/java/io/github/knaitoe/theoldesthouse/house/`. `C/` is `src/main/java/io/github/knaitoe/theoldesthouse/client/`. Docs are given in full (`docs/...`). `File.java:NN` is a line in the tree as read. A bare `:NN` after a file has been named means the same file.

Result in one line: 19 proposals (7 at fit 5, 7 at fit 4, 5 at fit 3) and 18 "none fits".

---

## 1. The rule the proposals are held to

The owner's rule, from the task: every vignette is its own isolated world. Nothing from the House may work inside a vignette. What a reader did or took in a vignette may show up afterward in the House. "Things can bleed out, but never in."

So every proposal below has this shape:

- **Earned** by reading a per-reader record the vignette already writes for its own purposes. The vignette's code does not change, except where a section says the record is thin and names the line where one could be written.
- **Spent** by House code, in one of the House's own halls (`Kind.GRAY`), once. The House never runs inside the vignette.
- **The same bodily verb**: the thing the reader's hands or body did there, done again here against something that is really in the House.
- **Small and physical.**

The two examples the task calls approved are GOATMAN (vignette 11 in section 8) and ELK_CARCASSES (vignette 36 in section 8).

## 2. Where per-reader records live, and which survive

All of these are inside the `LabyrinthData` saved data unless noted. "Survives" means it is still there after the reader leaves the vignette, after a restart, and while the reader is offline.

| Store | Accessor | Survives |
|---|---|---|
| Witness account, one outcome string per story | `WitnessAccount.record` = `data.stateEntry("witness_0410", uuid)`, `L/WitnessAccount.java:26, :188`; written by `resolve`, :241-267 | yes |
| Literary rooms, one record per reader per place | `LiteraryVignettes.personal(d, uuid, place)` = entry `"literary_0436_" + place.id()`, `L/LiteraryVignettes.java:48, :52`. `ready()` (:246) writes `Ready` and `Outcome` there; the Witness outcome is written from it at :281 | yes |
| Literary rooms, the room's own record | `LiteraryVignettes.shared`, :76, :86, :93 | yes, but it is the room's, not a reader's |
| House of Leaves sites | `NovelVignettes.personal` = `data.stateEntry("novel_0423", uuid)`, `L/NovelVignettes.java:38, :53-54`; the shared root is `data.state("novel_0423")` | personal yes; root is the world's |
| The Others, The Yellow Wallpaper | `data.stateEntry("classics_0434", uuid)`, `L/ClassicsVignettes.java:33, :63` | yes |
| The hotel | `data.stateEntry("hotel_0435", uuid)`, `L/HotelVignette.java:45, :56`; the hotel's own record is `hotel_world_0437`, :46 | personal yes |
| Goatman | `data.state("goatman").Players[uuid]`, `L/GoatmanVignette.java:200, :202`. The night's `Run` and its `Cohort` are wiped (`forgetRun`, :204) | personal yes; run no |
| Ted the Caver | `data.state("ted_caver").Players[uuid]`, `L/CaverVignette.java:75-76` | yes |
| Holloway's camp | `data.state("holloway_camp").Players[uuid]`, `L/HollowayVignette.java:39-40` | yes |
| Mr. Harrigan | `HarriganVignette.playerState` / `savePlayerState`, `L/HarriganVignette.java:1581-1592` | yes |
| The phone in the canoe | `data.stateEntry("phone_canoe", uuid)`, `L/PhoneCanoe.java:34-35` | yes |
| Indian Lake | `data.state("drowned_town").Hunted[uuid]` and `data.state("indian_lake").Boys[uuid]`, `L/IndianLakeProgress.java:10-50` | yes |
| The Mother | `MotherCollection`, its own saved data; per-reader sets, `L/MotherCollection.java:66-72, :639-641` | yes |
| Contest trades | `data.stateEntry("contest_trades_0191", uuid)`, `L/ContestTrades.java:50` | yes |

Things that look like records and are not safe to earn on, because they are in memory, shared, or wiped:

- Tell-Tale's `heat` is one process-wide `static double` (`L/TellTaleFloorboards.java:81`).
- The Goatman's per-blow count lives in the night's cohort entry until dawn (`L/GoatmanStalking.java:385`).
- Costume Night's sightings are removed on every arrival (`L/CostumeNight.java:243`).
- The Preserved Cave's `Voices` and `Reached` are the room's and are reset on every arrival (`L/PreservedCave.java:40-41`).
- Running counters that reset when the act breaks: `ElkHidden`, `Aim`, `Lean0477`, `Numb201`, `Hold201`, `FanTicks`, `TrailTicks`.
- House-side, also in memory only: `FALSE_DISTANCE_LAPS` (`L/LabyrinthHazards.java:278`), the Still Light's `MOTION` map (`L/TrialRooms.java:157`).

**Earn on the acting outcome, never on "aftermath".** A reader who arrives after a shared room is finished can record "aftermath" (`L/WitnessAccount.java:460-463`; the dealer still offers them the room, `L/LabyrinthDealer.java:95-97`). They saw the place; they did not do the thing.

## 3. Owner rulings already written down that bear on this

- **The Mother is not to be changed.** docs/KEEPSAKES_0_4_198.md:18 and docs/ARTIFACTS_0_4_199.md:69 ("the owner has asked that the Mother not be changed"); the hall walkers' class note repeats it ("she is not changed", `L/HallWalkers.java:35-36`). No proposal here touches her.
- **"Their darkness is the House's."** The elk fan's bulb "will not light" in the halls (docs/KEEPSAKES_0_4_192.md:10). Against that, 0.4.819 lets a vignette's artifact change a House hall's dark: Light Sink lamps do not go out near a reader carrying Bed by Eight (`L/LabyrinthHazards.java:332-333, :361-363`; `L/Artifacts.java:116`). The two pull in different directions; BARN_WELL (vignette 15 in section 8) needs the owner's word.
- **"The House's creatures are its own."** docs/ARTIFACTS_0_4_199.md:21, written about artifacts acting only on the game's own monsters. The approved ELK_CARCASSES example acts on Holloway, so the owner has already made an exception for an earned bodily verb. HOLLOWAY_CAMP (vignette 19 in section 8) leans on the same exception.
- **"Their world" means outside the House.** docs/ARTIFACTS_0_4_199.md:20: "An effect that is only for their world never touches the House's own dark, hunters or rooms." Most of this slice's artifacts are world-only (blindfold, invitation, key tag, bracelet, number card, essay page). The proposals are not those items; they are what the body learned.
- **Contest trades** "never touch a House original, an artifact, an owner-bound item or anything the Mother keeps" (docs/CONTEST_TRADES_0_4_191.md:3-6).
- "Held doors" in docs/HELD_DOORS_0_4_400.md means a dealt destination kept for a group for 600 ticks. It is not a body holding a door.

## 4. What is really in the House to spend against

Each was checked to be a `Kind.GRAY` place or a House-wide rule.

| Target | What it does today | Anchor |
|---|---|---|
| Closing fire doors | Six doors on closers; something unseen comes from behind, is held by each shut unwedged door for `HOLD=80` (plus `CHAIR_HOLD=80` if barricaded), and throws any reader it reaches. Side bays hold wedges, an extinguisher, a chair. State is the hall's, shared. | `L/LabyrinthPlace.java:779-780`; `L/FireDoors.java:24-39` (note), :43-50, :275-285 ("You catch the door."), :294-309 (`follow`; hold test :304; throw :308) |
| Hall walkers | Truant and Holloway in plain corridors. Holloway sees a reader within 12 blocks with a line of sight; walkers hear only dragged furniture and walk to it. | `L/HallWalkers.java:27-52` (note), :56-68, :120-129 (`heard`, `listening`), :134-144 (`onArrive`, "ordinary" corridors); `L/HollowayHalls.java:38` (sight), :44-47 (`Looted`), :66-70 (goes to a noise); `L/HouseCarry.java:22-32` |
| Lights a reader sets down | Building is refused in the labyrinth, but "light is the deliberate exception in gray space": a torch, soul torch or lantern can be set in any gray hall except the Light Sink and the folds of a maze. The House records who set each one. | `L/LabyrinthLighting.java:184, :194-212`; `L/PlacedLights.java:23, :56, :74`; the veto itself `L/LabyrinthDoors.java:1274-1285` |
| Holloway's warnings | Told to a reader with empty hands: which of their own doors here hides a danger. | `L/HollowayHalls.java:107-113`; `HallWalkers.danger`, `L/HallWalkers.java:435-451`; `dealt`, :186 |
| Knocking on a House door | A left-click on a closed door knocks; it sounds faintly where the door leads; "A resident behind a locked door knocks back, once". | `L/DoorSounds.java:171-198` |
| Hall tables | A reader can go under a home's formica table, crouched at its edge, while that home answers a hand (:51). Homes are off STRAIGHT_HALL, BENT_HALL and CROSS_HALL. | `L/DomesticChairs.java:18, :29, :51-63`; `L/DomesticLives.java:24-28`; corridors a walker may be in: `L/LabyrinthPacing.java:23-28` |
| Blind Stretch | Black screen; a caption arrow points to a bell and lies from the third turn. | `L/LabyrinthPlace.java:201`; `L/BlindStretch.java:37, :43-44`; `C/HotelAtmosphere.java:20-29` |
| Compression Passage | Walls close to the centre line; a caught reader is hurt 1 a second and pushed to the centre. | `L/LabyrinthPlace.java:82-83`; `L/LabyrinthHazards.java:512-522` |
| False Distance | At z-24 the reader is put back to z-8.5, up to three times. | `L/LabyrinthPlace.java:87-88`; `L/LabyrinthHazards.java:268-295` |
| Light Sink | Carried lights go out after 240 ticks; DARKNESS on a reader more than 5 blocks from a light. | `L/LabyrinthPlace.java:92-93`; `L/LabyrinthHazards.java:310-359` (effect :353-357) |
| Moving Threshold | "One exit, three possible walls; it moves only when nobody sees it." One door for the room. | `L/LabyrinthPlace.java:97-98`; `L/LabyrinthHazards.java:367-400` (watch test :386, :393) |
| Fractured Walkway | "A raised broken route: missing the span hurts, but a lower recovery path remains." | `L/LabyrinthPlace.java:77-78`; `L/LabyrinthHazards.java:109-141` |
| Soft Landing | Carpet over missing boards; two bending lines of joists hold. | `L/LabyrinthPlace.java:775-776`; `L/SoftLanding.java:49-61` |
| Still Light | Lamps come up only while someone stands still; off the worn way a dusty board gives in the dark after two ticks. | `L/LabyrinthPlace.java:643-644`; `L/TrialRooms.java:88-90, :160-180, :187` |
| Steam Walk | Three bays hiss a warning, then jet; a reader in the jet is scalded. | `L/LabyrinthPlace.java:756`; `L/HallwayHazards.java:29, :100-111`; outlets `L/HallwayVariants.java:239` |
| Falling Plaster | A span sags when walked under and comes down about two seconds later on whoever is beneath. | `L/LabyrinthPlace.java:747`; `L/HallwayHazards.java:74-98` |
| Rainward Fence | Gusts push everyone in the open; what moves in the gust knocks a reader back to their last windbreak. | `L/LabyrinthPlace.java:781-782`; `L/RainwardFence.java:55, :151, :255-274` |
| Submerged Doorway | Under water, a push or a pull costs `COST=60` air. | `L/LabyrinthPlace.java:783-784`; `L/SubmergedDoorway.java:78, :171, :177` |
| Food goes off | Inside the House food spoils; spoiled food cannot be eaten. | `H/FoodGoesOff.java:41, :50, :53, :61, :79-80` |
| Room Above | An occupant overhead follows each reader's steps. "A crouching reader is not followed." | `L/LabyrinthPlace.java:777-778`; `L/RoomAbove.java:30-37` |

Every hall or trial "stands once for everyone" (docs/HELD_DOORS_0_4_400.md), so readers in the same hall share its hazard state. Each proposal says whether it touches that shared state.

## 5. What already bleeds out of this slice (so nothing is proposed twice)

- **Contest trades** (docs/CONTEST_TRADES_0_4_191.md:14-20): Ted the Caver's winners lose air under water three quarters as fast "everywhere and for good" and the cave unwinds their trail spool; the elk carcasses' winners carry the hides' smell (`L/ContestTrades.java:95`); Tell-Tale's failures carry `Unease` (:143-147) back into that room; a blow in the shallows sends the boys home.
- **Artifacts** (`L/Artifacts.java:90-116`; docs/ARTIFACTS_0_4_199.md): Flora's doll (Bly, :91), hunter's tag (elk carcasses, :92), number card (Costume Night, :93), essay page (Drowned Town, :97), the old man's watch (floorboards, :101), folded blindfold (clap, :102), invitation (masque, :103), sitting record (séance, :104), key tag (hotel, :105), stone with initials (barn well, :107), patient's bracelet (hospital, :108).
- **Keepsakes** (docs/KEEPSAKES_0_4_192.md:9-17; docs/KEEPSAKES_0_4_198.md:9-10): the elk's tooth and the bulb (elk fan), Father's knife and the rabbit's foot (Holy Rabbit), the brother's photograph (mapping), the wax cylinders (Crimson Hall), the leaf of the vault register (Usher, failed), the cap from the broken post (elk lot), Zampanò's leaves (mark the way back in a plain hall, `L/Keepsakes.java:338`), the plain's photograph (`holdingStill`, :410).
- **Things that follow a reader home**, all outside the House: the Lady (`L/BlyFollows.java`; "It never happens in the House", docs/BLY_FOLLOWS_0_4_189.md:19), the elk (`L/ElkFollows.java`), the Goatman's haunting (`L/GoatmanHaunt.java`).
- **At the House's side of a vignette's door**: a clock ticking through the door of WINCHESTER, MASQUE, HARRIGAN, CONFESSION, USHER, WHALE and KAREN_ROOM (`L/DoorSounds.java:81`), and a reader who stopped the Masque's clock no longer hears it (:108, reading their personal `ClockStopped0506`); flies at the elk carcasses' door (`L/DoorBleed.java:62`).
- **Holloway in the halls reads his camp's record** (`Looted`, `L/HollowayHalls.java:44-47`).

## 6. Where House and vignette already touch (for whoever polices "never in")

- The courtyard's cat is fed through the House's own stray feeding (`LabyrinthEncounters.feedStray`, called at `L/NovelVignettes.java:102`). That is a House mechanic working inside a vignette, by code reuse.
- The hotel's personal record is written from the gray HOTEL_HALLWAY (`HotelVignette.reverse`, `L/HotelVignette.java:109`: `AgainstNumbers`, `HallExit`).
- While the child's room is shut round an unfinished reader, the House's own door back to it is shown to that reader as wall (`L/ChildRoom.java:212-216`).
- The Red Room wakes a sleeper deeper in the House (`L/RedRoom.java:536`; `L/LabyrinthDoors.java:889`).
- Johnny standing in a corridor doorway blocks the House's door (`HallWalkers.blocks`, `L/HallWalkers.java:332`, used at `L/LabyrinthDoors.java:130`).
- The House's food clock runs by dimension, so it runs inside every vignette that stands in a House dimension (`H/FoodGoesOff.java:89` with `H/HouseDimensions.java:39`). The owner's document says so on purpose: "Vanilla food a scene hands out goes off like any other" (docs/FOOD_GOES_OFF_0_4_818.md:30). It is named here only because it is a House rule at work inside vignettes.

## 7. The whole slice at a glance

| # | Place | Source | Body's verb | Per-reader record that survives | Proposed bleed-out | Fit |
|---|---|---|---|---|---|---|
| 1 | FLOORBOARDS | The Tell-Tale Heart | crouch-walk softly; pry the loose board | Witness "pried" (one reader per world) | Still Light: one dusty board bears a crouched step | 3 |
| 2 | RED_ROOM | Hill House: the Red Room | sleep in the bed | none | none fits | 0 |
| 3 | HIDE_AND_CLAP | The Conjuring | walk blind toward claps | Witness "completed_game" | Blind Stretch: the arrow does not lie for one crossing | 5 |
| 4 | MODEL_HOME | Poltergeist | turn around; watch | Witness "saw_tree" | none fits | 0 |
| 5 | HARRIGAN | Mr. Harrigan's Phone | read aloud; put the phone in the casket | `Contact` / `KeptHarriganPhone` | none fits | 0 |
| 6 | MOTHER_DEN | The Mother of Strays | hand her things; take from her shelves | `kindToHer`, `tookShelves`, debts | none fits | 0 |
| 7 | DROWNED_TOWN | Indian Lake: Drowned Town | dive on one breath; let a breath go under the hatch | Witness "released_hymn" (opener) | Submerged Doorway: first push or pull costs no air | 3 |
| 8 | PRESERVED_CAVE | Indian Lake: the preserved dead | move quietly | Witness outcome only | none fits | 0 |
| 9 | SHALLOWS | Indian Lake: the shallows | throw | `Boys[uuid]` | none fits | 0 |
| 10 | PHONE_CANOE | Indian Lake: the phone in the canoe | row out; film | `Dropped`, `Finished` | none fits | 0 |
| 11 | GOATMAN | Anansi's Goatman | brace the door with a shoulder | `HeldDoor0824` | Fire doors: one shut door held against what comes (approved) | 5 |
| 12 | TED_CAVER | Ted the Caver | crawl the squeeze | `Squeezed`, `Escaped` | Compression Passage: the closing wall does not hurt, one crossing | 5 |
| 13 | ZAMPANO_COURTYARD | House of Leaves: Zampanò's courtyard | catch a fish bare-handed; feed the cat; pull leaves | `CourtyardFish0477`, `ZampanoLeaves0178` | none fits | 0 |
| 14 | WHALE | House of Leaves: the Whalestoe letters | read; send letters | `Whale0466.Sent` | none fits | 0 |
| 15 | BARN_WELL | House of Leaves: the barn and the well | wait in the dark under the cover | `WellReturned` | Light Sink: the dark lifts after standing still in it | 4 |
| 16 | PLAIN | House of Leaves: the plain | hold a far figure in frame | `Photo` | False Distance: the far door held in view stays put | 4 |
| 17 | HOSPITAL | House of Leaves: the hospital | answer the calls all night | `WardCalls`, `WardFinished` | none fits | 0 |
| 18 | KAREN_ROOM | House of Leaves: Karen's room | sleep and wake; run the projector | `Wakes`, `Projection` | none fits | 0 |
| 19 | HOLLOWAY_CAMP | House of Leaves: Holloway's camp | run; set a torch to draw him; pull the latch | `Torch`, `Escaped`, `Looted` | A torch set down draws Holloway in a corridor | 3 |
| 20 | SEANCE | The Others | lean through a shut door | `WalkedThrough0477` | Fire doors: lean through one shut door | 5 |
| 21 | WALLPAPER_NURSERY | The Yellow Wallpaper | peel the paper with an axe | `Found` | none fits | 0 |
| 22 | HOTEL | The Shining: the hotel | vent the boiler at its valve | `Maintained` | Steam Walk: a hand on an outlet bleeds one bay off | 4 |
| 23 | HILL_NURSERY | Hill House: the nursery | knock and be answered | `Knocks`, `Echoes`, outcome | A knock on a House door is answered when danger is behind it | 5 |
| 24 | MINIATURES | Hereditary | look at the models | `ModelsExamined` | none fits | 0 |
| 25 | MASQUE | The Masque of the Red Death | stand still while the clock strikes | `ClockStopped0506`, `MovedAtChime` | Rainward Fence: standing still through a gust, not put back | 4 |
| 26 | USHER | The Fall of the House of Usher | close the lid; run out as the house falls | outcome "fled_as_the_house_fell" | Falling Plaster: the first span misses them | 3 |
| 27 | WINCHESTER | The Winchester House | look away so the carpenters can build | outcome | Fractured Walkway: a board laid across while unwatched | 3 |
| 28 | CHILD_ROOM | Skinamarink | crawl under the bed and through | `Crawled0474`, `StoodUp0474` | none fits | 0 |
| 29 | CRIMSON_HALL | Crimson Peak | dig snow by hand; play the cylinders | `ClearedSnow`, `HeardCylinders` | none fits | 0 |
| 30 | BLY_ROUTE | The Haunting of Bly Manor | shut yourself in a press and wait | `WaitedInCloset`, outcome | Fire doors: still in a side bay, what comes passes by | 4 |
| 31 | ELK_LOT | The Only Good Indians: the parking lot | walk to the men or into the field | `EndingSide0492` | none fits | 0 |
| 32 | ELK_FAN | The Only Good Indians: the elk | screw in the bulb; stand under the blades | `BladeStrike` | none fits | 0 |
| 33 | MAPPING_INTERIOR | Mapping the Interior | deadfoot | `Deadfooted201` | Soft Landing: deadfooting shows the joists | 5 |
| 34 | HOLY_RABBIT | Father, Son, Holy Rabbit | eat what is handed over; follow the trail | `Meals`, outcome | One spoiled thing can be eaten in the House | 4 |
| 35 | CONFESSION | The Buffalo Hunter Hunter | listen; write | `Chapter`, `Journal` | none fits | 0 |
| 36 | ELK_CARCASSES | Indian Lake: the elk carcasses | lie flat under the hides | `PassedSearch`, outcome | Under one hall table Holloway does not see them (approved) | 5 |
| 37 | COSTUME_NIGHT | Indian Lake: costume night | cross with her kept in sight | outcome | Moving Threshold: the exit holds through one look away | 4 |

---

## 8. The vignettes, one by one

Each entry gives: the source and the controller; what the reader's hands and body do; what records it (key, where it is set, which store, whether it survives); what already bleeds out; then one proposal, or "none fits" and why. "Survives" always means what section 2 says: still there after the reader has left, after a restart, and while they are offline. A proposal's "earned by" is always a record that is already written today unless the entry says otherwise.

Line numbers inside an entry: a bare `:NN` means the entry's controller, the first source file named after the kind. Directly after another file has been named in the same bullet, it means that file. It never means the title's line in `VignetteSources`.

### Vignette 1. FLOORBOARDS: "The Tell-Tale Heart" (Edgar Allan Poe)

- **Kind and controller.** ONE_SHOT (`L/LabyrinthPlace.java:37`). `L/TellTaleFloorboards.java` (471 lines). Title at `L/VignetteSources.java:19`. The class note names the verb: "One-shot; verb: sneaking" (:53).
- **What the body does.** Crouch-walks, so that the sculk under the boards hears nothing: every vibration a sculk sensor would hear speeds the heart (`isSilent`, :187-190). Takes the hatchet off the chopping block and pries the one loose board up with it, a left-click with an axe (`onLeftClickBlock`, :300-307, into `pry`, :309-337). If the heart races to the top the lights go out and everyone in the room is sent back (:250-257).
- **What records it.**
  - Quiet walking: **none recorded.** The heart's `heat` is one `private static double` for the whole server (:81), set to zero on the pry (:324). A record could be written at :334, but nothing there knows who was quiet, because the heat is shared.
  - Prying the board: Witness `FLOORBOARDS` = "pried", set at :334, store `witness_0410`, **survives**. Only the reader whose axe lifted the board gets it. The room is completed for the world on the same stroke (:330) and `pry` refuses after that (:317). One earner per world.
  - Failing: `Unease`, through `ContestTrades.unsettle` at :255, store `contest_trades_0191`, survives.
- **Already bleeds out.** The old man's watch (artifact, works in both places): carried, "their footsteps make no vibration; sculk does not hear them walk" (docs/ARTIFACTS_0_4_199.md, the table; `L/Artifacts.java:101`). Failing carries `Unease` back into this same room only (docs/CONTEST_TRADES_0_4_191.md:19).
- **Proposal, fit 3.** *In the Still Light, the first dusty board this reader puts a crouched foot on in the dark bears them.*
  - Earned by: Witness `FLOORBOARDS` = "pried".
  - Spent: once, in STILL_LIGHT (`L/LabyrinthPlace.java:643-644`). There a dusty board off the worn way gives after two ticks in the dark (`GIVE=2`, `L/TrialRooms.java:90`; counted and given at :175-176). For this reader, crouched, the first board that would give does not, and the ability is used up.
  - Shared state: none changes. The board simply is not given. Other readers' boards still go.
  - Why only 3: one earner per world, and the watch already carries "quiet feet" out of this room. The board that holds is small and it is the same foot, but it rewards whoever happened to hold the axe.
  - Rejected: "the first chair this reader drags is not heard by a walker" (`HallWalkers.heard`, `L/HallWalkers.java:120`). Dragging furniture is not this room's verb.

### Vignette 2. RED_ROOM: "The Haunting of Hill House: the Red Room" (the series, after Shirley Jackson)

- **Kind and controller.** RECURRING (`L/LabyrinthPlace.java:45`). `L/RedRoom.java` (631). Title at `L/VignetteSources.java:22`. Class note: "Recurring temptation; verb: recognizing your room" (:54).
- **What the body does.** Walks into a copy of their own room at home and opens its empty containers. Sleeps in its bed: "Its bed works, one of the exceptions past the labyrinth threshold" (:63-64); `isUsable` (:568-569) lets doors, beds, containers and crafting tables answer a hand and nothing else. Sleeping costs a day or two and food, and they wake deeper in the House (`wakeSleepers`, :524-540; `loseTime`, :546-558; `LabyrinthDoors.wakeDeeper` at :536).
- **What records it.** Sleeping there: **none recorded** per reader; there is only a log line (:537). The Witness account has no story for this room (the `Story` enum in `L/WitnessAccount.java` has no entry for `red_room`; a count found none). A record could be written at :535-536.
- **Already bleeds out.** The sleep itself: the reader wakes deeper in the House's own halls (:536; `L/LabyrinthDoors.java:889`).
- **None fits (0).** The only bodily act is lying down; the room already answers it in the halls; nothing records it. The rest is walking and looking.

### Vignette 3. HIDE_AND_CLAP: "The Conjuring" (film)

- **Kind and controller.** ONE_SHOT (`L/LabyrinthPlace.java:49`). `L/HideAndClap.java` (1269). Title at `L/VignetteSources.java:25`. Class note: "One-shot; verb: following claps blindfolded" (:72). Since 0.4.158 each reader plays in a room of their own and "every reader can win it once" (:94-96).
- **What the body does.** Takes the blindfold off its hook and puts it on. Stands while a child counts to ten. Walks blind toward each clap; within a block or two of one, the next sounds somewhere else. With the cloth still on, opens the wardrobe the house has put two blocks behind them (:74-84). A minute after the cloth goes on, an unfinished game ends in a death (:86-89).
- **What records it.**
  - Winning: Witness `CLAP` = "completed_game", set at :1058, store `witness_0410`, **survives**. The round's own state is cleared with it (:1059-1061).
  - Dying in the game: `FailedPlayers[uuid]` in `data.state("hide_and_clap")`, set at :1141, read at :827-829, and taken off again at respawn (:1198). It does not last.
- **Already bleeds out.** The folded blindfold (artifact, "their world" only): in the off hand, blindness and darkness do not take them (`L/Artifacts.java:102`). By the artifacts' own rule it does nothing in the House.
- **Proposal, fit 5.** *In the Blind Stretch, the arrow does not lie to this reader, for one crossing.*
  - Earned by: Witness `CLAP` = "completed_game".
  - Spent: once, in BLIND_STRETCH (`L/LabyrinthPlace.java:201`, a gray hall). The screen is black there. Once a second each reader is sent a bell from the next turn and a caption arrow, and from the third turn the arrow lies (`lies(stage){return stage>=2;}`, `L/BlindStretch.java:37`; the payload at :43, the bell at :44; drawn by `C/HotelAtmosphere.java:29`). For this reader's first crossing the payload says "no lie" at every turn.
  - Shared state: none. The turn count and the payload are already one per reader (`L/BlindStretch.java:35, :41-43`).
  - Why 5: the same body doing the same thing, walking blind toward a sound. It is spent against a hazard hall and touches nobody else.
  - Note: the hall is gray but wears the hotel's fittings (its lectern book is `HotelTexts.blind()`, `L/BlindStretch.java:30`; its payload and bell are the hotel's). It is a hall, not a vignette.

### Vignette 4. MODEL_HOME: "Poltergeist" (film)

- **Kind and controller.** MULTI_VISIT (`L/LabyrinthPlace.java:65`). `L/ModelHome.java` (1064). Title at `L/VignetteSources.java:26`. Class note: "Multi-visit; verb: turning around" (:58).
- **What the body does.** Mostly walking and looking. First visit: looks at the set table, turns away for a second, turns back to the kitchen chairs stacked on it. Second: stands and watches the television's static for a few seconds. Third: walks into the child's room and sees the tree's limb come in through the window (:66-76). The salesman's binder can be picked up on any visit (:62-63).
- **What records it.** The beats are the room's, not a reader's (`BeatDone` in `data.state(ID)`, read in `beat()`, :857-859; set at :944). Per reader there is only Witness `MODEL_HOME` = "saw_tree" (:947, on the test at :942), which **survives**. Turning away from the table: **none recorded** per reader; it could be written in `beat()` where the stack is seen.
- **Already bleeds out.** Nothing found.
- **None fits (0).** The reader's part is turning their head; the house does the rest. Rejected: "turn your back on a hall home's table and its chairs are stacked". That is the House performing for the reader, not the reader's body doing something to the House, and it would be decoration.

### Vignette 5. HARRIGAN: "Mr. Harrigan's Phone" (Stephen King)

- **Kind and controller.** MULTI_VISIT (`L/LabyrinthPlace.java:69`). `L/HarriganVignette.java` (1811). Title at `L/VignetteSources.java:35`. Class note (`L/HarriganVignette.java:68-74`): three visits, and "Everything the phone does after the funeral happens outside the House dimension, and targeting while the caller is inside the House is rejected as dead air."
- **What the body does.** Reads aloud to him (first visit). Takes his phone from the table (second). At the funeral, tucks the phone beside his hand in the casket, or walks out with it (third).
- **What records it.** All personal (`playerState` / `savePlayerState`, :1581-1592) and all **survive**: `Contact` = true and `KeptHarriganPhone` = false on tucking it in (:775-776), with Witness "buried_phone" (:779); `KeptHarriganPhone` = true on leaving with it (:279), with Witness "kept_phone" (:277).
- **Already bleeds out.** The phone itself, which by its own class note works only outside the House.
- **None fits (0).** The hands read a book and put a phone down. The story's aftermath is written to stay out of the House (:72-74), and nothing in the halls is a call or a casket.

### Vignette 6. MOTHER_DEN: "The Mother of Strays" (original to the House)

- **Kind and controller.** RECURRING (`L/LabyrinthPlace.java:122`, id `mother_of_strays`). `L/MotherOfStrays.java` (1047) and `L/MotherCollection.java` (657). Title at `L/VignetteSources.java:93`.
- **What the body does.** Hands her things: gives back what was taken, ransoms one thing with another, gives without asking (:484-496). Takes things off her shelves. Brings the little dog out (:642-650).
- **What records it.** In `MotherCollection`, its own saved data; all **survive**: `kindToHer` (`L/MotherCollection.java:310, :411, :426, :505, :531`), `tookShelves` (:384), `offeredPlayers` (:481), `debts` (:393). Witness `MOTHER` = "salved" or "aftermath" (`L/MotherOfStrays.java:497-498`), "saved_dog" (:650).
- **Already bleeds out.** She is the House's own, so there is nothing to bleed. What a reader owes her already follows them through the halls (Holloway warns of it, `L/HollowayHalls.java:113`).
- **None fits (0).** She is original to the House, so nothing here is a vignette, and the owner has asked that she not be changed (section 3).

### Vignette 7. DROWNED_TOWN: "Indian Lake: Drowned Town" (Stephen Graham Jones)

- **Kind and controller.** MULTI_VISIT (`L/LabyrinthPlace.java:167`). `L/DrownedTown.java` (349). Title at `L/VignetteSources.java:49`. Class note: "Indian Lake, verb: breath" (:38). It stands in the OUTSIDE dimension (:197).
- **What the body does.** Dries three school essays at the beach furnace. Comes back for the key. Swims down through the lake to the drowned church on what air they have, setting doors or soul sand under water for air if they brought some (`allowsPlacing`, :247-254). Unlocks the church. Puts a hand to the roof hatch from inside (`onRightClick` into `openRoof`, :195-208). The written account calls that last act letting "a breath go beneath the roof hatch" (:126). A swimmer may be hunted by the Lake Witch.
- **What records it.**
  - Drying the essays: `DryMask` (:161). The town's, shared.
  - Unlocking: `ChurchUnlocked` (:193). Shared.
  - Opening the roof: `RoofOpened` (:202), shared; and Witness `DROWNED_TOWN` = "released_hymn" for the one reader whose hand opened it (:206), which **survives**.
  - Being there when it opened: a witness's or a late joiner's account, through `SharedVignettes` (the lines at :126-127). Where those roles are assigned was not traced.
  - Air set under water: `PlacedAirTools` (:257-260). Shared, kept by position, not by reader.
  - Being hunted: `Hunted[uuid]` in `data.state("drowned_town")` (`L/IndianLakeProgress.java:14-19`, called at `L/LakeWitchEntity.java:458`), survives.
  - The dive, the breath held: **none recorded.** It could be written at :202-206, for whoever is under water in the church at that moment.
- **Already bleeds out.** A page of a student essay (artifact, "their world" only: the drowned let them pass and they swim a third faster; `L/Artifacts.java:97`). Ted the Caver's trade already slows the loss of air under water everywhere (docs/CONTEST_TRADES_0_4_191.md:14).
- **Proposal, fit 3.** *In the Submerged Doorway, this reader's first push or pull under water costs no air.*
  - Earned by: Witness `DROWNED_TOWN` = "released_hymn", the acting outcome. Widening it to those who were under the roof with the opener needs the record named above.
  - Spent: once, in SUBMERGED_DOORWAY (`L/LabyrinthPlace.java:783-784`). A push or a pull on the floating furniture costs `COST=60` air (`L/SubmergedDoorway.java:78`; `breathe(p,COST)` at :171 and :177). The first one this reader makes is not charged.
  - Shared state: the furniture is the hall's, as now. Only the charge to this reader's air changes.
  - Why only 3: the verb is right (work done under water on one breath), but the record is thin (one opener per world unless a record is added) and the caver's trade already covers air under water.

### Vignette 8. PRESERVED_CAVE: "Indian Lake: the preserved dead" (Stephen Graham Jones)

- **Kind and controller.** MULTI_VISIT (`L/LabyrinthPlace.java:171`). `L/PreservedCave.java` (217). Title at `L/VignetteSources.java:50`. Class note: "Verb: moving quietly. Native player vibrations build a saved, eight-voice congregation" (:20).
- **What the body does.** Walks the length of a cave between the seated dead, as quietly as it can: every vibration the reader makes adds to a count of voices (the same silence test as the floorboards, :63), and the dead rise row by row as it climbs (:75-77). Puts a hand on the canoe at the far end (`examine`, :130-141).
- **What records it.**
  - How quiet they were: `Voices` (:73). The room's, shared, and set back to zero on the next arrival into an empty cave (:38-40). **Nothing per reader.**
  - Reaching the canoe: `Reached[uuid]` (:135). Inside the room's record and wiped with it (:41).
  - The outcome: Witness `PRESERVED_CAVE` = "crossed_congregation" or "empty_pews" at departure (:151), or "aftermath" (:137). **Survives**, but it is the same whether they crept or stamped: the test is only that they reached the canoe (:148).
  - A per-reader mark of a quiet crossing could be written at :151, from `Voices` as it stands then.
- **Already bleeds out.** Nothing from this room. (The phone lost in the canoe vignette is found here, :136; that is vignette to vignette, inside Indian Lake's own story.)
- **None fits (0).** Nothing in the House listens for footsteps. The walkers hear only dragged furniture (`L/HallWalkers.java:116-127`), and the Room Above already leaves any crouching reader alone (`L/RoomAbove.java:30-37`). There is no hall where quiet feet could be spent, and no record of who was quiet. If the House ever gains hearing for footsteps, this is the vignette that should earn "one stretch walked unheard".

### Vignette 9. SHALLOWS: "Indian Lake: the shallows" (Stephen Graham Jones)

- **Kind and controller.** ONE_SHOT (`L/LabyrinthPlace.java:175`). `L/Shallows.java` (787). Title at `L/VignetteSources.java:51`. Class note: "Verb: throwing" (:31).
- **What the body does.** Takes her wrists while a boy holds her feet, and swings her out over the water with the reader's own strafe keys on a count of three (:33-36). With friends there, a second reader takes her feet and the two swing together, "a stroke only when both swing the same way"; the rest stand on the bank (:38-42).
- **What records it.** All **survive**.
  - The role each reader had (wrists, feet, bank): the `THROW` entry in the Shallows' own per-reader record (:505-508; accessor at :166).
  - Having been one of the boys: `Boys[uuid]` in `data.state("indian_lake")` (`L/IndianLakeProgress.java:32-50`; called at `L/Shallows.java:511` and :516).
  - Witness `SHALLOWS` = "threw_her" (:512), "held_her_feet" or "watched_from_the_bank" (:517).
- **Already bleeds out.** A blow before the throw sends the boys home for that visit (docs/CONTEST_TRADES_0_4_191.md:20). Costume Night reads whether this reader threw her (`L/CostumeNight.java:244`); that is vignette to vignette.
- **None fits (0).** The verb is throwing a girl into a lake. Nothing in the House's halls is thrown by a reader, and an ability to throw something would have to be invented for it. The act is also not one to hand back as a reward.

### Vignette 10. PHONE_CANOE: "Indian Lake: the phone in the canoe" (Stephen Graham Jones)

- **Kind and controller.** ONE_SHOT (`L/LabyrinthPlace.java:179`). `L/PhoneCanoe.java` (215). Title at `L/VignetteSources.java:52`. Class note: "Verb: filming. Each explorer loses one original recording; the cave keeps that exact item" (:22).
- **What the body does.** Rows a canoe out toward the drowned steeple. Raises a phone and films for nine seconds (`FILM_TICKS=180`, :25) from within eight blocks (:26-30). The phone goes into the water. The reader comes to on the jetty with empty hands (:158).
- **What records it.** Personal (`data.stateEntry("phone_canoe", uuid)`, :34-35), all **survive**: `Dropped` (:140), `Finished` (:154), Witness `PHONE_CANOE` = "lost_recording" (:158).
- **Already bleeds out.** The dropped phone turns up in the Preserved Cave (`PreservedCave.rememberDroppedPhone`, :140). That is vignette to vignette, inside Indian Lake's own story.
- **None fits (0).** The hands hold a camera steady and then lose it. Holding a far thing in frame is the plain's verb and is proposed there (vignette 16). Nothing in the halls is filmed, and this story ends by taking the item away.

### Vignette 11. GOATMAN: "Anansi's Goatman" (web story)

- **Kind and controller.** ONE_SHOT (`L/LabyrinthPlace.java:183`). `L/GoatmanVignette.java` (1435) and `L/GoatmanStalking.java` (396). Title at `L/VignetteSources.java:75`.
- **What the body does.** Sits out a night in a trailer in the woods with cousins, counting heads. When the door is struck, a reader can put a shoulder to it: crouched, main hand empty, standing at the inside face of the trailer door and facing it (`bracing`, `L/GoatmanStalking.java:363-372`). It is sampled at every blow, "so a reader who turns, leaves or disconnects cannot keep holding the door, and two hands never stack" (:359-360). A held blow lands one step softer (:389). In the morning the reader says how many there were.
- **What records it.**
  - Blows taken on the shoulder: `HeldDoor0824` (`HELD`, `L/GoatmanStalking.java:362`). It is counted in the night's cohort entry at each blow (:385), and that entry is wiped with the run (`forgetRun`, `L/GoatmanVignette.java:204`). At dawn it is copied into the reader's own record, only for a reader who counted right and sat the whole vigil (`L/GoatmanVignette.java:1172-1175`). Store: `data.state("goatman").Players[uuid]` (:200, :202). **Survives once copied.**
  - The count: Witness `GOATMAN` = "counted_right" (:1187), and the tally counter item (:1185).
  - Today `HeldDoor0824` is read only for the Witness line (`L/GoatmanVignette.java:1138`). Nothing in the House reads it yet (searched `src/main/java`).
- **Already bleeds out.** The Goatman's haunting follows a reader who failed, outside the House (`L/GoatmanHaunt.java`).
- **Proposal (the approved example), fit 5.** *One shut fire door, held with a shoulder against what comes from behind, once.*
  - Earned by: `HeldDoor0824` above zero in the reader's own Goatman record. A reader who braced but miscounted, or left, has nothing: the cohort count is thrown away. That is the vignette's own rule and needs no change, but it means holding the door is not enough by itself; they must also have finished the night right.
  - Spent: once, in FIRE_DOORS (`L/LabyrinthPlace.java:779-780`). What comes from behind is held by each shut, unwedged door for `HOLD=80` ticks, and for `CHAIR_HOLD=80` more if a chair is against it (`L/FireDoors.java:46, :50`; the test at :304). A reader with the record, crouched and empty-handed at a shut door and facing it while it is being struck, counts as the chair does: the door holds the extra time. When it gives, the ability is used up.
  - The hall already has a hand on a door: "You catch the door." (`L/FireDoors.java:280`), a grip of `BRACE=60` ticks on a door that is closing. This is the other side of the same door.
  - Shared state: yes. The hold counter `FH` is the hall's (`L/FireDoors.java:302-305`), so everyone ahead of that door gains the time. Sample the brace at each step of what comes (`PACE=7`, :48, used at :299), as the trailer samples it at each blow, so a reader who turns away or disconnects stops holding.
  - Why 5: it is the approved example, and the bodies match exactly: crouched, empty-handed, shoulder to a door that is being struck.

### Vignette 12. TED_CAVER: "Ted the Caver" (web story)

- **Kind and controller.** MULTI_VISIT (`L/LabyrinthPlace.java:187`). `L/CaverVignette.java` (561). Title at `L/VignetteSources.java:76`. Class note (`L/CaverVignette.java:40-45`): "the work earns a passage, and the passage earns a return"; "the low chamber is crouch-high and the wait in it is long".
- **What the body does.** Works the packed rubble out of the crack, stroke by stroke (:175, :213). Ties a line off at the ladder (:261). Crawls in through the squeeze (the crawl is counted to `CRAWL_TICKS=40`, :50; `Squeezed` at :377). Waits crouched in the low chamber while it gets louder behind (:381). Crawls back out with something following, up to the rope (:394-399). Sets torches (`allowsPlacing`, :91).
- **What records it.** Personal (`data.state("ted_caver").Players[uuid]`, :75-76), all **survive**: `Worked` (:175, :213), `LineTied` (:261), `Squeezed` (:377), `DeepTicks` (:381), `TurnedBack` (:123), `Escaped` (:398), Witness `TED_CAVER` = "retraced_the_squeeze" (:399).
- **Already bleeds out.** The cave's breath (they lose air under water three quarters as fast, everywhere and for good) and the cave's hand on their trail spool (docs/CONTEST_TRADES_0_4_191.md:14-15).
- **Proposal, fit 5.** *In the Compression Passage, the closing wall presses this reader to the middle but does not hurt them, for one crossing.*
  - Earned by: `Escaped` (or the Witness outcome "retraced_the_squeeze"): the reader who went in through the squeeze and came back out.
  - Spent: once, in COMPRESSION_PASSAGE (`L/LabyrinthPlace.java:82-83`). A reader caught by the closing wall is hurt one point a second and pushed toward the centre line (`pressure`, `L/LabyrinthHazards.java:512-522`; the hurt at :515, the push at :521). For the first crossing in which the wall catches this reader, the push stays and the hurt is left out.
  - Shared state: none. The hurt is timed per reader (`L/LabyrinthHazards.java:513-517`). The walls move for everyone as they do now.
  - Why 5: the body learnt to be squeezed by stone and keep going. This is stone squeezing it again.
  - Flag: these readers already carry two things out of the cave. This would be a third for the same win; the owner may want the count kept down.

### Vignette 13. ZAMPANO_COURTYARD: "House of Leaves: Zampanò's courtyard" (Mark Z. Danielewski)

- **Kind and controller.** RECURRING (`L/LabyrinthPlace.java:190`). `L/NovelVignettes.java` (378), `L/CourtyardFountain.java` (141), `L/ZampanoDrawers.java` (108). Title at `L/VignetteSources.java:37`.
- **What the body does.** Closes a bare hand on the one fish in the fountain's basin (`grab`, `L/CourtyardFountain.java:110-123`: "A bare hand takes the fish; a bucket does not"). Holds meat out to the cat sitting on the mat; an empty hand gets "The cat watches your empty hand." (`feed`, `L/NovelVignettes.java:96-105`; the line at :100). Takes the key from under the mat, unlocks the archive and reads. Pulls leaves out of the filing drawers (`pull`, `L/ZampanoDrawers.java:75-81`).
- **What records it.**
  - The fish: `CourtyardFish0477`, set at `L/CourtyardFountain.java:121`, the reader's `novel_0423` record, **survives**.
  - The cat: `CatCoaxed`, set at `L/NovelVignettes.java:103`, in the shared root of `novel_0423`. It is the world's, not a reader's. Who fed it: **none recorded**; it could be written at :103.
  - The archive: `ArchiveOpen` (:113). Shared.
  - The leaves: `ZampanoLeaves0178`, one bit for each leaf, set at `L/ZampanoDrawers.java:81`, the reader's literary record for this place, **survives**.
  - The ending: Witness "read_the_final_page" (`L/NovelVignettes.java:307`), survives.
- **Already bleeds out.** A leaf held in a plain hall shows the way back toward the manor (`Keepsakes.leafWay`, `L/Keepsakes.java:338`; docs/KEEPSAKES_0_4_198.md:9). The collar is given at the ending (`L/NovelVignettes.java:309`).
- **None fits (0).** Considered and dropped: "a stray in the halls comes to this reader's open hand, once". Three things are against it. Only one reader in a world coaxes the cat, and the record does not say who. The courtyard itself teaches that an empty hand is not enough. And strays are rare in the halls. The fish and the leaves are things taken, not things done, and the leaves already have their use in the halls.
- **Note.** The cat is fed by calling the House's own stray-feeding (section 6).

### Vignette 14. WHALE: "House of Leaves: the Whalestoe letters" (Mark Z. Danielewski)

- **Kind and controller.** MULTI_VISIT (`L/LabyrinthPlace.java:191`). `L/WhaleInstitute.java` (326), called from `L/NovelVignettes.java`. Title at `L/VignetteSources.java:38`. Class note (`L/WhaleInstitute.java:31-35`): "A letter posted is answered before it arrives".
- **What the body does.** Writes a letter, signs it, and posts it through the slot (`post`, :251-259; the slot takes only a signed letter in the reader's own name, :254-257). Reads each reply. After the third, reads what was sent, in her room.
- **What records it.** `Whale0466` inside the reader's `novel_0423` record (:39): `Sent` (:259), `Posted`, `Blanks`, `Returned`. All **survive**. Witness "returned_to_sender" (`L/NovelVignettes.java:307`).
- **Already bleeds out.** The self-addressed envelope given at the end (`L/NovelVignettes.java:310`).
- **None fits (0).** Writing and reading. The halls have nothing that takes a letter.

### Vignette 15. BARN_WELL: "House of Leaves: the barn and the well" (Mark Z. Danielewski)

- **Kind and controller.** ONE_SHOT (`L/LabyrinthPlace.java:192`). `L/NovelVignettes.java`, with `L/WellSequence.java`. Title at `L/VignetteSources.java:39`.
- **What the body does.** The reader is made child-sized for the barn (`scale(p,true)`, :149). Climbs down the well shaft (`WellEntered` once below, :151). Stays down there for a minute (`WELL_WAIT=1200`, :39) while a hand drags the cover over and voices talk above. The dark comes in from tick 220 (`DARK_END`, `L/WellSequence.java:13`; the effect at `L/NovelVignettes.java:153`). At the end of the wait the darkness is taken off, with the line "The waiting loosens. Climb toward the cover." (:156). Climbs out (:157). Can find the initials cut in the stone (:126) and take the ribbon afterwards (:127).
- **What records it.** Personal (`novel_0423`), all **survive**: `WellEntered` (:151), `WellTicks` (:152), `WellReturned` with Witness `BARN_WELL` = "waited_and_climbed_out" (:157), `Initials` (:126).
- **Already bleeds out.** A stone with initials (artifact, both places): carried, they crawl through one-high gaps at twice the pace (`L/Artifacts.java:107`).
- **Proposal, fit 4.** *In the Light Sink, the dark lifts off this reader once they have stood still in it for ten seconds, for that crossing.*
  - Earned by: `WellReturned` (or the Witness outcome).
  - Spent: once, in LIGHT_SINK (`L/LabyrinthPlace.java:92-93`). A reader more than five blocks from a light there is given the DARKNESS effect on every pass of the hazard (`L/LabyrinthHazards.java:353-357`). For this reader, after ten seconds standing still in it, the effect is taken off and not put back until they leave the hall.
  - Shared state: none. The effect is one reader's. The lamps still go out as they do (`L/LabyrinthHazards.java:333`).
  - Why 4: it is the well exactly. Wait in the dark, do nothing, and "the waiting loosens". The vignette itself ends by removing this same effect (:156).
  - **Needs the owner's word.** The elk fan's bulb is refused in the halls because "their darkness is the House's" (docs/KEEPSAKES_0_4_192.md:10), while Bed by Eight (0.4.819) already keeps this very hall's lamps lit (`L/LabyrinthHazards.java:333, :362`). This proposal lights nothing; it changes what the dark does to one body that waited. Whether that falls under the bulb's ruling is the owner's to say.

### Vignette 16. PLAIN: "House of Leaves: the plain" (Mark Z. Danielewski)

- **Kind and controller.** ONE_SHOT (`L/LabyrinthPlace.java:193`). `L/NovelVignettes.java`. Title at `L/VignetteSources.java:40`.
- **What the body does.** Takes the camera (:130). Stands on an open plain and holds a far-off figure in the middle of the frame, with the camera or a spyglass raised, for two seconds (`tickPlain`, :213-228; the aim test at :220, more than twenty blocks off and inside a narrow cone; counted in `Aim`, :221). The picture is made and handed over: "The frame is in your hand. The distance has not changed." (`capturePlainFrame`, :237-248).
- **What records it.** Personal (`novel_0423`). `Aim` (:221) runs only while aiming and falls to zero when the aim breaks. `Photo` and `PhotoDay` (:246) **survive**. Witness `PLAIN` = "held_the_distant_frame" (:247) survives.
- **Already bleeds out.** The photograph: held while standing still, a monster more than six blocks away cannot fix on its keeper (`Keepsakes.holdingStill`, `L/Keepsakes.java:410`; docs/KEEPSAKES_0_4_198.md:10).
- **Proposal, fit 4.** *In False Distance, the far door this reader holds in the middle of their view for two seconds stays where it is: they are not put back.*
  - Earned by: `Photo` present (or the Witness outcome).
  - Spent: once, in FALSE_DISTANCE (`L/LabyrinthPlace.java:87-88`). A reader who gets 24 blocks in is put back to 8.5, up to three times (`tickFalseDistance`, `L/LabyrinthHazards.java:268-295`; the laps at :278-283). For a reader with the record who has stood and held the far door centred for two seconds, the put-back is left out for that crossing.
  - Shared state: none. Laps are counted per reader, in memory.
  - Why 4: the same act (hold a far thing steady in view) against the House's own form of the same lie (a distance that does not change). Not 5, because the plain's distance never gives and here it would.

### Vignette 17. HOSPITAL: "House of Leaves: the hospital" (Mark Z. Danielewski)

- **Kind and controller.** MULTI_VISIT (`L/LabyrinthPlace.java:194`). `L/NovelVignettes.java`, with `L/NightWardNight.java`. Title at `L/VignetteSources.java:41`.
- **What the body does.** Sits out a night on a ward (`WARD_NIGHT=3600`, three minutes, :39). Each time the monitor calls, goes to the button beside the incubator and presses it (:131-132). From the second quarter, puts a hand on whichever bed is calling, and pulls back curtains the night has drawn (`NightWardNight.click`, `L/NightWardNight.java:110`; its class note, :27-31). Reads the chart at dawn.
- **What records it.** Personal (`novel_0423`), all **survive**: `WardCalls` (:132), `WardTicks` (:161), `WardFinished` (:165), `WardDawnCalled` and `WardDawnAnswered` (:167), `WardBedsAnswered` (`L/NightWardNight.java:115`).
- **Already bleeds out.** The patient's bracelet (artifact, "their world" only).
- **None fits (0).** The verb is answering a call, over and over. Nothing in the halls calls for a hand in that way.

### Vignette 18. KAREN_ROOM: "House of Leaves: Karen's room" (Mark Z. Danielewski)

- **Kind and controller.** RECURRING (`L/LabyrinthPlace.java:195`). `L/NovelVignettes.java`. Title at `L/VignetteSources.java:42`.
- **What the body does.** Sleeps in Karen's bed and wakes in it. Each wake changes the pot by the wall, and every third a double of the reader stands by the bed for a few seconds (:326-330). Runs the projector (:135).
- **What records it.** Personal (`novel_0423`), **survive**: `Wakes` (:328), `Projection` (:135). The Witness account has no story for this room (no `karen_room` entry in the `Story` enum; a count found none).
- **Already bleeds out.** Nothing found.
- **None fits (0).** Lying down and looking. There is no outcome to earn on.

### Vignette 19. HOLLOWAY_CAMP: "House of Leaves: Holloway's camp" (Mark Z. Danielewski)

- **Kind and controller.** MULTI_VISIT (`L/LabyrinthPlace.java:196`). `L/HollowayVignette.java` (249). Title at `L/VignetteSources.java:43`. Class note: "Shared native pursuit, personal theft/visits/escape" (:31).
- **What the body does.** Takes something out of his barrel (`looted`, :77-81), or leaves it all alone visit after visit. On a later visit, runs from him through three rooms, staying in each long enough (`ARENA_TICKS=80`, :35; :110-115). While he cannot see the reader, he goes to the torch that reader set down and not to the reader (`hunt`, :155-156; "Only the pursued explorer's actual, still-present native torch is a search marker", :167). At the end, crouches and pulls the service latch (:178-192).
- **What records it.** Personal (`data.state("holloway_camp").Players[uuid]`, :39-40), all **survive**: `Visits` (:63), `Looted` and `LootVisit` (:79), `KilledHolloway` (:140), `Torch`, the place their torch stands (:176), `Arena` and `ArenaTicks` (:115), `Escaped` (:187), Witness `HOLLOWAY` = "three_rooms_and_service_latch" or "aftermath" (:190). Whether a torch ever drew him: **none recorded**; it could be written at :156.
- **Already bleeds out.** Holloway in the halls reads this record: a reader who `Looted` is aimed at and not warned (`L/HollowayHalls.java:45, :90, :131`). The shield and the wrong map are given at the latch (`L/HollowayVignette.java:188-189`).
- **Proposal, fit 3.** *A torch this reader sets down in a corridor draws Holloway to it, once, if he has not seen them.*
  - Earned by: `Escaped` with a `Torch` on record, on the outcome "three_rooms_and_service_latch" and not "aftermath".
  - Spent: once, in any plain corridor he is walking. A reader may already set a torch in a gray hall (`L/LabyrinthLighting.java:198-212`), and the House already records who set it (`L/PlacedLights.java:74`). The walkers already turn toward one thing whose cause they cannot see, a dragged chair (`HallWalkers.heard`, `L/HallWalkers.java:120-127`; he walks to it at `L/HollowayHalls.java:66-70`). The torch would be given to him the same way, as a place to go and look.
  - Shared state: a little. He is one man in the corridor, so every reader there sees him walk off to the torch.
  - Why only 3: the trick is right (it is literally what the torch does in his camp), but he is the House's own man and the same man as in the camp, so this is continuity as much as bleed-out. The approved table example already acts on him, so the door is open. His line on going to a sound is about a scrape (`L/HollowayHalls.java:69`); a torch would need its own line, or none.

### Vignette 20. SEANCE: "The Others" (film)

- **Kind and controller.** ONE_SHOT (`L/LabyrinthPlace.java:199`). `L/ClassicsVignettes.java` (269). Title at `L/VignetteSources.java:27`. Class note: "Native shared rooms, finite personal originals, present time and personally examined endings." (:30).
- **What the body does.** The reader is the ghost at a sitting. Opens and shuts the cupboard (:129) and puts out lit candles with an empty hand (:130); each is a disturbance, and three drive the family out (`disturb`, :144-147). Striking one of the sitters ends it the same way (:148). Or sits and hears the medium out ("heard_the_medium", :257). Then, once the sitting is over ("0.4.77: what a ghost can do", :206): leans into the shut iron door, facing it, for thirty ticks, and is on its other side. "Either way through; the door stays shut and locked to the living" (`lean`, :207-225; at ten ticks the reader is told "The iron is cold. Then it is hardly there.", :219).
- **What records it.** Personal (`classics_0434`), **survive**: `Disturbances` (:144), `SeanceFinished` and `SeanceOutcome` (:149), `WalkedThrough0477` (:221). `Lean0477` is a running count, removed whenever the lean breaks (:213, :217, :221). The room's `SittingEnded` (:149) is shared. Witness `SEANCE` = the reader's own outcome, or "examined_the_empty_sitting" for one who came after (:114).
- **Already bleeds out.** Both endings already give something: the sitting record for driving the family out ("Read aloud, it drives back what crowds you", `L/Artifacts.java:104`), and the planchette, which "wakes" for a reader who heard the medium out (docs/ARTIFACTS_0_4_199.md:53). Leaning through the door gives nothing yet.
- **Proposal, fit 5.** *One shut fire door can be leaned through without opening it.*
  - Earned by: `WalkedThrough0477`. It is written only by the act itself, so it is safe to earn on whichever way the sitting ended and whoever ended it.
  - Spent: once, in the closing fire doors hall (`L/LabyrinthPlace.java:780`). Leaning into a shut door, facing it, for the same thirty ticks puts this reader on its far side. Today a shut door "opens with a right-click, slowly" (`SWING=20`, `L/FireDoors.java:30, :46`), stands open while a reader is by it, and an open door does not hold what comes from behind (the hold applies only to a door that is not open, :302, for `HOLD=80`, :304). A reader who leans through leaves the door shut behind them, so it holds what comes for its whole count, and no bang starts the next door closing. It costs ten ticks more than opening it.
  - Shared state: none. The door's own state is not touched; only this reader is moved. Companions still have to open it, which is what "locked to the living" means in the sitting.
  - Why 5: the same act on the same object (a shut door between the body and where it is going), in a hall whose whole grammar is which doors are shut.
  - Why the fire doors and not a House door: the House's doors between halls lead to a dealt place, so there is no "other side" to put a body on without dealing. The fire doors are real doors inside one hall.
  - Needs the owner's word: it says the reader is, once, a ghost in the House. In the film the people at the table are the living. It is also the third proposal in this one hall (with GOATMAN and BLY_ROUTE).

### Vignette 21. WALLPAPER_NURSERY: "The Yellow Wallpaper" (Charlotte Perkins Gilman)

- **Kind and controller.** MULTI_VISIT (`L/LabyrinthPlace.java:200`). `L/ClassicsVignettes.java`. Title at `L/VignetteSources.java:32`.
- **What the body does.** At night, sees the figure behind the paper in one of four panels (:264). With an axe in hand, strikes that seam and peels the paper back (`strip`, :135; `peel`, :136-142; a seam not yet seen answers "Only old paste under this seam.", :138). Reads what is behind it (`readPanel`, :143). One more panel is open to them each visit (`NurseryLimit`, :72).
- **What records it.** Personal (`classics_0434`), all **survive**: `Seen` (:264), `Found` (:143), `NurseryLimit` and `NurseryVisits` (:72). Witness `WALLPAPER` = "kept_the_hidden_pages" once all four are found (:115). The peeled panel itself is the room's block (:140), shared.
- **Already bleeds out.** The folio (:115).
- **None fits (0).** Peeling needs something behind the paper. A search of the main source for peeling found it only here; the hall homes are papered (`L/DomesticLives.java:24-28`) but nothing is behind that paper, and the one hidden way through a home's wall is a copper hatch any reader can already see and use (`L/DomesticDuct.java:11, :59`). Giving the House a thing behind its paper would be building a new House mechanic for this vignette's sake.

### Vignette 22. HOTEL: "The Shining: the hotel" (Stephen King)

- **Kind and controller.** RECURRING (`L/LabyrinthPlace.java:203`). `L/HotelVignette.java` (422), rooms in `L/HotelRooms.java`. Title at `L/VignetteSources.java:34`. Class note (`L/HotelVignette.java:35-41`): three nights; dinner, the bar, the ballroom, Room 217; on the third night the account is settled, signed, or left by the staff door with the master key.
- **What the body does.** Eats dinner (:328), drinks at the bar (:199), rests in the room (:221), finds the master key (:292), signs the register (:168) or settles at the desk (:269), opens the service door with the key (:312). Down the service stair, in the plant room, puts a hand to the boiler's valve or its restart switch (:313). The pressure climbs a step a game day (`pressure`, :237); left unvented for `BOILER_LIMIT=72000` ticks (:48) it blows, and burns whoever is standing in the plant room (`plantTick`, :239-241).
- **What records it.** Personal (`hotel_0435`), all **survive**: `Dinner`, `Drank`, `Rested`, `MasterKey`, `Signed`, `Settled`, and `Maintained` (:238), set when that reader vents or restarts the boiler. `Maintained` is read by nothing else in the main source (one test reads it). The venting itself, `VentedAt` (:238), is the hotel's (`hotel_world_0437`), shared.
- **Already bleeds out.** The key tag (artifact, "their world" only). The hotel's record is also written from the gray hotel hallway (`reverse`, :109; listed in section 6).
- **Proposal, fit 4.** *A hand on a hissing outlet in the Steam Walk bleeds that bay off, once.*
  - Earned by: `Maintained`.
  - Spent: once, in the Steam Walk (`L/LabyrinthPlace.java:756`). Each of the three bays (`STEAM_BAYS`, z -9, -19, -29, `L/HallwayVariants.java:23`) has an outlet on the west wall (`TankBlock.Kind.OUTLET` at x -2, y 1, :239). A bay hisses for forty ticks (`WARNING=120` to `ACTIVE=160`, `L/HallwayHazards.java:29, :40`), then jets for forty and scalds any reader in it (:105-109). A right-click on the outlet while it hisses would skip that bay's jet for that cycle. To reach the outlet the reader has to stand where the jet is about to be, which is the hotel's own bargain: go down to the thing while the needle climbs.
  - Shared state: yes. The bay is the hall's, on the hall's clock (`L/HallwayHazards.java:56`), so one stored value in the room tag ("this bay is bled for cycle N") lets everyone through that bay that cycle. That matches the hotel, where one reader's venting is the whole hotel's. The per-reader form (only this reader is not scalded, at `L/HallwayHazards.java:109`) is possible but reads as immunity, since the steam still shows.
  - Why 4: the same hand on the same kind of thing (a pipe under pressure that says when it is about to go), with the same result. Not 5: in the hotel it is upkeep over days, here two seconds; and the outlet is a pipe mouth, not a valve wheel. Whether its model reads as something a hand can shut was not looked at.

### Vignette 23. HILL_NURSERY: "The Haunting of Hill House: the nursery" (the series, after Shirley Jackson)

- **Kind and controller.** ONE_SHOT (`L/LabyrinthPlace.java:205`). `L/LiteraryVignettes.java` (`hill`, :648-655; `knock`, :394-398). Title at `L/VignetteSources.java:23`.
- **What the body does.** Stands at the cold door until the cold takes hold (:648). Reads the name on the wall (:649). Knocks: a left-click on the cellar's knock block (:395), or on the wall where the pounding last came, within five seconds of it (:396-398). The pounding comes to the wall nearest the reader every eighty ticks, "then waits" (:650-651; "The pounding stops, as if it is listening.", :652). Each knock is answered, knock for knock (:653).
- **What records it.** Personal literary record, all **survive**: `ColdDoor` (:648), `NameSeen` (:649), `Knocks` (:395, :398), `Echoes` (:653), and the outcome "heard_each_cellar_knock_return" (:654), which needs three knocks or more, every one answered. Witness is written from the outcome at the end.
- **Already bleeds out.** Nothing found.
- **Proposal, fit 5.** *A knock on one of the House's closed doors is answered, once, if what is behind it for this reader is a danger.*
  - Earned by: the outcome "heard_each_cellar_knock_return".
  - Spent: once, at any closed door in the halls. A left-click on a closed House door already knocks (`strike`, `L/DoorSounds.java:171-177`; `knock`, :179-198), and the House already has one case of an answer: "A resident behind a locked door knocks back, once" (:178, :188, due `REPLY_AFTER=24` ticks later, :74). For this reader the same answer would come from a door whose place, as dealt to them, is a danger: `HallWalkers.danger(HallWalkers.dealt(data, uuid, door))` (`L/HallWalkers.java:186, :435-451`), the test Holloway's spoken warnings already use (`L/HollowayHalls.java:110`).
  - Shared state: none. It is a sound. Nothing about the door or what is dealt behind it changes: the lookup only reads this reader's own deal for that door (`L/LabyrinthData.java:240-250`). A door with nothing dealt to them yet has no answer to give.
  - Why 5: the same hand on the same thing (a knock on a wall or door, and a wait for what knocks back), and the House already knocks back in one case.
  - Needs a decision: when it is spent. If only an answer spends it, every unanswered knock before that is itself information (this door is safe), and the gift is far more than one use. The tighter form is that the first knock on a dealt door after it is earned spends it, answered or not.
  - Overlap: Holloway tells an empty-handed reader the same fact in words. This is the reader finding it out with their own knuckles, once, without him.

### Vignette 24. MINIATURES: "Hereditary" (film)

- **Kind and controller.** MULTI_VISIT (`L/LabyrinthPlace.java:206`). `L/LiteraryVignettes.java` (`miniatures`, :656-664). Title at `L/VignetteSources.java:28`.
- **What the body does.** Stands within five blocks of the model table and looks at it for three seconds a visit (:656, :663). The models are small copies of rooms this reader has been in (:657-658).
- **What records it.** Personal literary record, **survive**: `ModelVisit` (:660), `ExamineTicks` and `ModelsExamined` (:663), outcome "examined_three_personal_model_arrangements" (:663).
- **Already bleeds out.** Nothing found.
- **None fits (0).** It is looking. The hands do nothing.

### Vignette 25. MASQUE: "The Masque of the Red Death" (Edgar Allan Poe)

- **Kind and controller.** ONE_SHOT (`L/LabyrinthPlace.java:207`). `L/LiteraryVignettes.java` (`masque`, :667-687). Title at `L/VignetteSources.java:20`.
- **What the body does.** Walks seven rooms in a line. The clock strikes for three seconds in every twenty (:667). The dancers stop while it strikes (:673). "A second after the first stroke, a reader still moving is put back a room" (:679-685; "You moved while the clock spoke. You are a room further back.", :685). With all seven rooms crossed, puts a hand on the seventh room's clock and stops it (:326).
- **What records it.** Personal literary record, **survive**: `Rooms` (:667), `MovedAtChime` (:682; written once a reader is caught, never cleared, and read by nothing but tests), `ClockStopped0506` and the outcome "stopped_the_seventh_room_clock" (:326). `CaughtChime0505` (:682) only stops a second catch in the same chime.
- **Already bleeds out.** The invitation (artifact, "their world" only). A reader who stopped the clock no longer hears it tick through the door from the House's side (`L/DoorSounds.java:108`).
- **Proposal, fit 4.** *Standing quite still in the open through one gust of the Rainward Fence, this reader is neither pushed back nor knocked down.*
  - Earned by: the outcome "stopped_the_seventh_room_clock". A stricter form: only a reader with no `MovedAtChime`, who was never once caught moving.
  - Spent: once, in the Rainward Fence (`L/LabyrinthPlace.java:782`). There, "the wind rises and the wire sings" thirty ticks ahead (`WARN=30`, `L/RainwardFence.java:38-39, :55`), then a gust of eighty ticks pushes any reader in the open back toward the gate (`PUSH=.06`, :56, :151), and what moves in the grass knocks down a reader it reaches, "back to the last windbreak they stood behind" (:42-43; `reach`, :256-264; `knocked`, :265). For one gust, a reader who is in the open and has not moved since the wire began to sing is skipped at :151 and at :260, for as long as they stay still.
  - Shared state: the exemption is this reader's. The heavy thing's position is the hall's and is not changed: it should still come toward them as it does toward anyone in the open, so companions are no worse off.
  - Why 4: the Masque's rule is "be still while it sounds, or be put back", and the fence is the House's "be put back while it blows", with the same warning before it. Not 5: this hall teaches moving from windbreak to windbreak, and standing still in the open is an answer it does not otherwise have.
  - Rejected: the Still Light. Every reader already gets light there by standing still, so nothing would be earned.

### Vignette 26. USHER: "The Fall of the House of Usher" (Edgar Allan Poe)

- **Kind and controller.** MULTI_VISIT (`L/LabyrinthPlace.java:208`). `L/UsherStory.java` (620; class note :18-29) with `L/LiteraryVignettes.java` (`usher`, :688-703; `chooseLid`, :422-432). Title at `L/VignetteSources.java:21`.
- **What the body does.** Puts a hand on the coffin lid. A first hand is told what the lid asks; a second closes it for good; walking out of the house leaves it open (`L/LiteraryVignettes.java:425-429`). On the storm night, with the lid closed, picks up the book and reads to Roderick (class note, `L/UsherStory.java:23-24`). When the house falls, runs back over the causeway to the bank inside `FLIGHT=400` ticks (`L/UsherStory.java:43, :232-233`). Too slow, and the house comes down on them and the tarn gives them back on the bank (`buried`, :245). With the lid left open, the other ending is seeing her standing in the wing (`L/LiteraryVignettes.java:702`).
- **What records it.** Personal literary record, **survive**: `LidAsked0587` (`L/LiteraryVignettes.java:425`), `LidChosen` and `LidClosed` (:430), `Fell0507` and `FellAt0507` (`L/UsherStory.java:449-450`), `Buried0507` and `BuriedOnce0507` (:249-250), and the outcome: "fled_as_the_house_fell" (:232) or "found_her_outside_the_open_coffin" (`L/LiteraryVignettes.java:702`). The lid itself is the room's (`LidClosed` in the shared record, :429).
- **Already bleeds out.** A leaf of the vault register, for a reader the house fell on (keepsake; docs/KEEPSAKES_0_4_192.md). For a reader who fled: "There is no door to that house any more." (`L/UsherStory.java:300`).
- **Proposal, fit 3.** *The first span of plaster that comes down on this reader does not strike them.*
  - Earned by: the outcome "fled_as_the_house_fell" only.
  - Spent: once, in the Falling Plaster hall (`L/LabyrinthPlace.java:747`). A span sags when a reader comes near it and comes down forty ticks later on whoever is under it, for one heart and never the last (`plaster`, `L/HallwayHazards.java:74-98`; the blow at :96-97; spans at z -8, -17, -26, `L/HallwayVariants.java:23`). The first time this reader would be struck, the loop at `L/HallwayHazards.java:96` skips them.
  - Shared state: none. The span still falls and the rubble still lies there for everyone.
  - Why only 3: the act is right (out from under a house coming down), but the gift is thin. By the numbers in the code, a reader who simply keeps walking is already at or past the far edge of a span when it falls (it starts when they are seven blocks short of it, `L/HallwayHazards.java:79`, and falls two seconds later). This was worked out from the numbers and not tried in a game. So the gift only matters to a reader who stops or is held up.
  - Needs the owner's word: the note on the failure says "Nothing follows them home: in Poe nothing follows the narrator out" (`L/UsherStory.java:242-243`). That is written about the reader the house fell on, but it may be how the owner wants the whole story to end.

### Vignette 27. WINCHESTER: "The Winchester House" (the house in San Jose)

- **Kind and controller.** ONE_SHOT (`L/LabyrinthPlace.java:209`). `L/WinchesterHouse.java` (525; class note :38-51). Title at `L/VignetteSources.java:33`.
- **What the body does.** Takes a robe down from its hook and puts it on (:429). Rings the bell on the Blue Room's table, which starts the hall clock striking thirteen, "a stroke every seven seconds" (:43-44, :448-451). Then turns away, again and again: "the carpenters build each piece of it only where no one is looking, hammering where they will work next" (:44-45). Crosses a floorless room on its joists, goes out of the door that opens on nothing over boards "laid out ahead" (:47-48). Reaches the last room before the thirteenth stroke (:455-456), or has "a room built round them" and wakes by the front door (:49-50; `walled`, :459-461).
- **What records it.** Personal literary record, **survive**: `Robed` (:429), `PlanGiven` (:448), `Nights` (:451), `Walled` (:461), `Ledger201` (:455), and the outcome "reached_the_upper_ledger_before_the_thirteenth_stroke" or "..._after_a_room_was_built_round_them" (:456). Looking away is **not recorded per reader**: `work` counts `Built` and `Taken` for the house (:373-380). A per-reader record could be written at :378-380, for whoever is in the house when a piece is built unwatched.
- **Already bleeds out.** A clock is heard through this room's door from the House's side (`L/DoorSounds.java:81`).
- **Proposal, fit 3.** *Boards are laid across the gap in the Fractured Walkway while this reader has their back to it and nobody is looking.*
  - Earned by: either "reached_the_upper_ledger" outcome (both need the looking away); or only the one before the thirteenth stroke.
  - Spent: once, in the Fractured Walkway (`L/LabyrinthPlace.java:77-78`). The raised walk stands at z -9 to -11 and again from z -15, with three blocks missing between (`L/LabyrinthHazards.java:121-130`). When this reader has stood at the broken end and then turned so that no reader has the gap in view (`HouseWatchers.isWatched`, the test the Moving Threshold already uses, :386), hammering is heard, and a row of boards lies across it when they look back.
  - Shared state: yes. The boards are real blocks, so anyone there can cross on them. They would have to be taken up again when the hall is empty.
  - Why only 3: the act is exact (turn your back so the way on can be built), and it is against a real broken span. But nothing ticks this hall today (a search of `L/LabyrinthHazards.java` found only its builder), so it needs a new tick, a watch test and a way to put the hall back. That is more machinery than any other proposal here, for a gap that a running jump may already clear (three blocks; not tried).

### Vignette 28. CHILD_ROOM: "Skinamarink" (film)

- **Kind and controller.** ONE_SHOT (`L/LabyrinthPlace.java:210`). `L/ChildRoom.java` (403; class note :31-43), called from `L/LiteraryVignettes.java:707`. Title at `L/VignetteSources.java:29`.
- **What the body does.** Reads the bedtime card. The room's two windows and two doors then go, "one at a time and only while nobody is looking at them" (:34). Looks at each sealed exit until it has been seen (:196-198; "Every way out of the room is wall now.", :201). Goes under the bed into the crawlspace ("Dust, and the underside of the floor.", :203), through it, and down into the basement ("You can stand up here.", :207).
- **What records it.** Personal literary record, all **survive**: `ExitSeen0474` (:198), `AllSeen0474` (:201), `UnderFloor0474` (:203), `Crawled0474` (:204), `StoodUp0474` (:207), `ExitsAtArrival0474` (:175), and the outcome (:209). "Each still looks and crawls for themselves, and nobody is credited for another's crawl" (:41-42).
- **Already bleeds out.** Nothing found. While the room is shut round an unfinished reader, the House's own door back to it is shown to them as wall (:212-216; listed in section 6).
- **None fits (0).** Going under furniture to get away is what ELK_CARCASSES already carries out (vignette 36). A low crawl through a wall is already open to every reader in the House, with a hint that says so ("The copper lip is low. Crouch, and you could crawl through.", `L/DomesticDuct.java:72, :77`). Nothing is left for this room to add.

### Vignette 29. CRIMSON_HALL: "Crimson Peak" (film)

- **Kind and controller.** MULTI_VISIT (`L/LabyrinthPlace.java:211`). `L/LiteraryVignettes.java` (`crimson`, :708-712). Title at `L/VignetteSources.java:30`.
- **What the body does.** Digs the snow off the hall floor, with a shovel or bare hands ("Dig the snow away with a shovel, or with your bare hands.", :401; `mayBreak`, :403-404). The snow lies a layer deeper each visit (:708). Puts each of three wax cylinders in the machine and stays within earshot until it has played out (:709-710).
- **What records it.** Personal literary record, **survive**: `ClearedSnow` (:411), `HeardCylinders` (:710), outcome "heard_all_three_cylinders_and_exposed_red_floor" (:711). The snow's depth is the room's (:708).
- **Already bleeds out.** The wax cylinders (keepsake; docs/KEEPSAKES_0_4_192.md).
- **None fits (0).** The hands dig. Nothing in the halls is dug: breaking a block is refused in the labyrinth except for a few named cases, each a vignette's own or a reader's own light (`L/LabyrinthDoors.java:1261-1270`), and a search for snow blocks found them only in vignette sites, in no gray hall's builder.

### Vignette 30. BLY_ROUTE: "The Haunting of Bly Manor" (the series, after Henry James)

- **Kind and controller.** RECURRING (`L/LabyrinthPlace.java:212`). `L/LiteraryVignettes.java` (`bly`, :715-725), with `L/BlyManor.java`. Title at `L/VignetteSources.java:24`.
- **What the body does.** The Lady walks one route down the corridor to the water, over and over (a 900-tick round, :715). The reader steps into one of six presses off the corridor (`cupboardDoor`, `L/BlyManor.java:31, :36-38`), shuts its door on themselves, and waits there ten seconds or more (`L/LiteraryVignettes.java:721-722`). A reader standing in her way, within about a block of the corridor's middle line, is held to her face while the room goes dark and comes up in the water (:716-719, :722-723; "She took you down to the water with her. The cupboard you waited in does not count now.", :719). When she has gone down, the reader comes out and walks on (:724).
- **What records it.** Personal literary record, **survive**: `RefugeTicks` and `WaitedInCloset` (:722; both put back to nothing if she takes them, :719), `Dragged` (:722), and the outcome "waited_in_a_shut_closet_until_the_lake" (:724). `HeldUntil0506` is removed when the hold ends (:718).
- **Already bleeds out.** Flora's doll (artifact, both worlds). The Lady follows a reader she dragged, outside the House only ("It never happens in the House", docs/BLY_FOLLOWS_0_4_189.md:19), and stops once they have waited her out (`L/LiteraryVignettes.java:724`).
- **Proposal, fit 4.** *Standing still in a side bay of the fire doors hall, this reader is passed by, once, by what comes from behind.*
  - Earned by: the outcome "waited_in_a_shut_closet_until_the_lake".
  - Spent: once, in the closing fire doors hall. What comes from behind throws any reader at or one block ahead of it, and the test looks only at how far down the hall they are, not at which side (`L/FireDoors.java:308`). Each stretch has a side bay one block off the corridor (`BAY_X=-3`, :43; three cells long, :88). The first time it reaches this reader while they stand still in a bay, the throw skips them. After that it is ahead of them, and it never throws a reader behind it; it stops at the last door (:301).
  - Shared state: none. The throw is per reader. The thing's place in the hall is the hall's and moves on exactly as it would.
  - Why 4: the same act against the same kind of threat, something that walks a set way down a corridor and takes whoever is standing in it. The Lady already has the manners this would lend the House's thing: she takes only a reader in the middle of the corridor (`L/LiteraryVignettes.java:722`). Not 5: a bay has no door to shut, and this hall would then carry three earned abilities.
  - Can a body stand in a bay: by the stores' shapes (`L/WedgeStoreBlock.java:34`), yes on the wedge box's cell (the box is six sixteenths high) or in any cell whose store has been emptied, and not in the chair's cell while the chair is there (`L/FireDoors.java:98-100`). This was read from the shapes and not tried in a game.

### Vignette 31. ELK_LOT: "The Only Good Indians: the parking lot" (Stephen Graham Jones)

- **Kind and controller.** ONE_SHOT (`L/LabyrinthPlace.java:213`). `L/ElkLotNight.java` (442; class note :49-55) and `L/ElkLotEnding.java` (113; "Two physical approaches, two witnessed captures, one personal source. Nothing advances off-line.", :20). Worlds built before the rework still run the old `lot()` (`L/LiteraryVignettes.java:639, :726-732`). Title at `L/VignetteSources.java:58`.
- **What the body does.** Drinks at the bar on a tab (:398) and throws darts (:435). Watches the elk come over the fence and hit the truck. Then walks one of two ways: back to the lights and the men, or out past the voices into the field (`L/ElkLotEnding.java:63-68`). Either way hands or shoulders close round them for four seconds (`CAPTURE_TICKS=80`, :24; :87-94) and they wake on the porch (:95-96). In the field the ground loops under them (`L/ElkLotNight.java:333-344`).
- **What records it.** Personal literary record, **survive**: `Drinks` (:398), `ElkSeen` (:330), `FieldTicks` and `FieldLoops` (:333, :344), `EndingSide0492` (`L/ElkLotEnding.java:63-68`), `CaptureWitness0492` (:87), and the outcome, "taken_by_the_bar_men" or "taken_by_the_elk_herd" (:23, :99). A reader who struck the elk has `ElkWounded` (`L/LiteraryVignettes.java:433`).
- **Already bleeds out.** The cap from the broken post (keepsake). The elk follows a reader who struck her, outside the House (`L/ElkFollows.java`).
- **None fits (0).** The body walks toward one crowd or the other and is taken either way. There is no act here that got the reader anything, so there is nothing to do again.

### Vignette 32. ELK_FAN: "The Only Good Indians: the elk" (Stephen Graham Jones)

- **Kind and controller.** MULTI_VISIT (`L/LabyrinthPlace.java:214`). `L/ElkFanSequence.java` (77; "Finite real bulb repair and a five-second present platform ending", :22), with `L/LiteraryVignettes.java` (`mayPlace`, :408; `finishFan`, :735-738). Title at `L/VignetteSources.java:59`.
- **What the body does.** Takes the replacement bulb from the tool tray (:32). Gets up to the fan, by building up under it with blocks of their own inside a small marked space (`mayPlace`, `L/LiteraryVignettes.java:408`). Screws the bulb in (`L/ElkFanSequence.java:41`). Stands on the platform under the blades for five seconds, looking through them (:55-57), and is struck and thrown out of the room (:58).
- **What records it.** Personal literary record, **survive**: `Repaired` and `BuiltReach` (:41), `ElkThroughFan` (:57), `BladeStrike` (:58), and the outcome "held_the_fan_platform_and_was_thrown_out" (`L/LiteraryVignettes.java:737`) or, on a later visit, "returned_to_the_deer_outline" (`L/ElkFanSequence.java:61`). `FanTicks` goes back to nothing off the platform (:55). `BulbFixed0488` is the room's (:42).
- **Already bleeds out.** The elk's tooth and the bulb (keepsakes). The bulb is the one the owner ruled "will not light" in the halls (docs/KEEPSAKES_0_4_192.md:10).
- **None fits (0).** The two acts are mending a light and standing where the blow will land. The owner has already ruled on the first ("their darkness is the House's"). The second is taking a hit on purpose, and no hall rewards that.

### Vignette 33. MAPPING_INTERIOR: "Mapping the Interior" (Stephen Graham Jones)

- **Kind and controller.** MULTI_VISIT (`L/LabyrinthPlace.java:215`). `L/MappingNights.java` (302; class note :31-36). Title at `L/VignetteSources.java:60`.
- **What the body does.** Deadfoots: crouches quite still indoors for four seconds (`NUMB=80`, :43) until the feet go to sleep ("Your feet have gone to sleep. You walk on them anyway.", :254), then walks on them, slowed, for fifteen seconds (`DEADFOOT=300`, :43, :253). While they are asleep, the father's steps show on the carpet and the seam of a hatch shows in the utility room floor ("Where he walked, the carpet keeps his steps.", :246-247). Kneels by Dino for two seconds in his seizure and turns him on his side (:237-238). On the fourth night, crouches on the father in the water under the house until he is still (`HOLD=160`, :41; :175-188), then drops the bead in after him or keeps it (:193-197).
- **What records it.** Personal literary record, **survive**: `Deadfooted201` (:252), `DinoHelped` (:238), `Drowned201` (:188), `LetGo201` (:197), and one of four outcomes (:222). Running counts that go back to nothing when the act breaks: `Numb201` (:250), `Kneel201` (:237), `Hold201` (:185). `Deadfoot201` is the tick the numbness ends (:252).
- **Already bleeds out.** The brother's photograph (keepsake).
- **Proposal, fit 5.** *Deadfooting once in the Soft Landing shows this reader where the joists run under the carpet.*
  - Earned by: `Deadfooted201`.
  - Spent: once, in the Soft Landing (`L/LabyrinthPlace.java:776`). The corridor is "carpeted wall to wall", and over the middle stretch only the joists are left under it; off a joist the carpet sinks and, ten ticks later, tears (`L/SoftLanding.java:34-37`; `GIVE=10`, :49; `JOISTS`, :51-58; `held`, :61). A reader who crouches still for the same four seconds on the sound boards before the band gets the same line, the same slowness, and for a short while particles, sent to them alone, along the carpet where a joist is under it.
  - Shared state: none. The hall's own two reads stay as they are: a dropped object leaves a dimple for everyone, and the carpet's edge lifts to show one row for `LIFT=100` ticks (`L/SoftLanding.java:39-40`). This would be a third read, private, once.
  - Why 5: the same posture for the same count, on the same kind of surface, giving the same kind of answer: where steps can go on a carpet. The slowness fits too, since "a reader running onto it goes through at once" (`L/SoftLanding.java:37`).

### Vignette 34. HOLY_RABBIT: "Father, Son, Holy Rabbit" (Stephen Graham Jones)

- **Kind and controller.** ONE_SHOT (`L/LabyrinthPlace.java:216`). `L/HolyRabbit.java` (253; `reader`, :169), with `LiteraryVignettes.ate` (`L/LiteraryVignettes.java:434-435`). Title at `L/VignetteSources.java:61`.
- **What the body does.** Each night Father hands over a meal and the reader eats it (`ate`, `L/LiteraryVignettes.java:435`). Stays awake beside him; a reader who drowses is nipped awake ("Stay with me.", `L/HolyRabbit.java:185`). Sees the rabbit each morning (:188) and, from the third night, the wound in his leg (:186). When he is gone, follows his drag trail out through the cold, which bites a reader who is out too long (:223-224), to the end of it (:226-228).
- **What records it.** Personal literary record, **survive**: `Meals` and `AteNight` (`L/LiteraryVignettes.java:435`), `RabbitMornings` (`L/HolyRabbit.java:188`), `WoundSeen0488` (:186), `Rescue0490` (:227), and the outcome "ate_and_followed_the_fathers_drag_trail" (:228), which needs two meals eaten and two mornings seen (:226). `Drowse` and `TrailTicks` are running counts (:175, :223, :232).
- **Already bleeds out.** Father's knife and the rabbit's foot (keepsakes).
- **Proposal, fit 4.** *One spoiled thing can be eaten in the House's halls, and feeds as the food it was.*
  - Earned by: the outcome "ate_and_followed_the_fathers_drag_trail".
  - Spent: once. Food a reader carries goes off after twenty minutes inside the House and becomes "Spoiled Bread", "Spoiled Cooked Beef" (`H/FoodGoesOff.java:41, :50, :53, :79`); today that item is "fit for nothing but the composter" (`H/SpoiledFoodItem.java:8`). For this reader, once, eating one piece feeds them as what it was (`FoodGoesOff.was`, `H/FoodGoesOff.java:63`).
  - Shared state: none.
  - It must be refused unless the reader is standing in a gray hall. The food clock runs in every House dimension, vignettes included (`H/FoodGoesOff.java:89`; section 6), so without that test this would be an earned House ability at work inside a vignette.
  - Why 4: the same act (eat what should not be eaten, because there is nothing else) against a real House pressure, the clock that stops a reader staying in for good. Not 5: in the story he is fed; here he feeds himself.
  - Needs the owner's word: the owner's own document says spoiled food "cannot be eaten, cooked, smelted or crafted, so nothing brings it back" (docs/FOOD_GOES_OFF_0_4_818.md:20-21). One meal, once, does not undo what the rule is for, but it is an exception to a rule written two weeks ago.

### Vignette 35. CONFESSION: "The Buffalo Hunter Hunter" (Stephen Graham Jones)

- **Kind and controller.** MULTI_VISIT (`L/LabyrinthPlace.java:217`). `L/LiteraryVignettes.java` (`confession`, :744-771). Title at `L/VignetteSources.java:62`.
- **What the body does.** Brings a blank book and quill, or lays one on the table between them (:748-751). Sits in sight of the visitor while he speaks a chapter a visit, and the book fills with his words (:765-766). At the end of each he asks the one holding the pen a question and waits for their own words (:767-768). On a later visit reads the sealed journal, signed with their own name (:745).
- **What records it.** Personal literary record, **survive**: `Journal` (:761), `JournalText` (:766), `Chapter` (:769), and the outcome "read_the_sealed_journal_signed_with_own_name" (:745).
- **Already bleeds out.** A clock is heard through this room's door from the House's side (`L/DoorSounds.java:81`).
- **None fits (0).** Listening and writing. The hands hold a pen.

### Vignette 36. ELK_CARCASSES: "Indian Lake: the elk carcasses" (Stephen Graham Jones)

- **Kind and controller.** ONE_SHOT (`L/LabyrinthPlace.java:219`). `L/ElkHunt.java` (804; class note :19-30), with `L/CarcassHunt.java`, `L/PortholeCrawl.java` and `L/YachtRailVault.java`. Title at `L/VignetteSources.java:53`.
- **What the body does.** Goes over the yacht's rail into the lake and swims ashore (:160, :270). Loses him behind trees. Crawls into the hollow under the carcasses and lies flat (`hidden`, :208-209: in the hollow, in the swimming pose). Lies still while he comes into the cave: "he passes the gap twice, crouches at the pile, and leaves. Moving while he is near gives them away" (:25-26; "He heard you.", :756). Watches his boots go by (:771). Then walks out to the crew's gate (:288-289).
- **What records it.** Personal literary record, **survive**: `EscapedYacht` (:160, :270), `BootsSeen` (:771), `PassedSearch` (:787), and the outcome "held_still_beneath_the_hides_and_left_by_service_path" (:289; :194 for a companion). `ElkHidden` is a running count and goes back to nothing on a move (:533, :754). "Each reader has to witness the search for themselves" (:30).
- **Already bleeds out.** The hunter's tag (artifact, both worlds: "Crouched: monsters notice them at half the distance"). Winners carry the hides' smell (`L/ContestTrades.java:95`). Flies at this room's door from the House's side (`L/DoorBleed.java:62`).
- **Proposal, fit 5 (the task calls this one approved).** *Under one hall table, Holloway does not see this reader.*
  - Earned by: the outcome "held_still_beneath_the_hides_and_left_by_service_path", which needs both `PassedSearch` and `BootsSeen`.
  - Spent: once. A reader can already go under a home's formica table, crouched at its edge, and lies there in the swimming pose (`L/DomesticChairs.java:18, :52-63`), the same pose the hollow asks for. Holloway sees a reader within twelve blocks who has a line of sight to him (`L/HollowayHalls.java:38`). While this reader lies under the table that test passes over them: he does not greet, face, aim at or warn them. It is spent when he has been within that range of them and gone on, or when they come out.
  - Shared state: none. He keeps a set of the readers he has seen, by reader (`L/HollowayHalls.java:39`), so everyone else is seen as usual.
  - Why 5: the same pose under the same kind of cover while the same kind of man walks past, and the House already has both the table and the man.
  - Not determined: whether his line of sight ever reaches a table. The tables are inside the homes off STRAIGHT_HALL, BENT_HALL and CROSS_HALL (`L/DomesticLives.java:24-28`), and he walks the corridor from door to door. If he never sees into a home, the gift never has anything to do, and the table would have to be one he can see.
  - If hiding under furniture becomes something every reader can do in the halls, this stops being earned. That is a design choice outside this map.

### Vignette 37. COSTUME_NIGHT: "Indian Lake: costume night" (Stephen Graham Jones)

- **Kind and controller.** ONE_SHOT (`L/LabyrinthPlace.java:222`). `L/CostumeNight.java` (417; class note :31-39). Title at `L/VignetteSources.java:54`.
- **What the body does.** Before the lights go: bobs for an apple (:284-285), takes one candy from the bowl (:286-287), watches the contest. The thirteenth witch "moves only while no living reader can see her" (:33-34). After the lights go, crosses the sand to the park's grass "with her in sight" (:35-36, :257-260). A reader who was already on the grass is sent back to cross properly (:264).
- **What records it.** The sightings are **wiped on every arrival**: `Noticed0503`, `SeenHer0503` and `Crossing0503` are removed at :243. What **survives** in the personal literary record: `Apple0503` (:285), `Candy0503` (:287), `Struck0503` (:297), `Shallows0503` (:244), and the outcome "reached_living_grass_beyond_the_costumes" (:260). Earn on the outcome only.
- **Already bleeds out.** The number card (artifact, "their world" only).
- **Proposal, fit 4.** *In the Moving Threshold, the exit holds still the first time this reader's eyes leave it.*
  - Earned by: the outcome "reached_living_grass_beyond_the_costumes".
  - Spent: once, in the Moving Threshold (`L/LabyrinthPlace.java:97-98`: "One exit, three possible walls; it moves only when nobody sees it."). Today the exit moves whenever the wall it is in is unwatched and another unwatched wall is free (`L/LabyrinthHazards.java:386, :393`), no sooner than seventy ticks after its last move (:395). For this reader, the first time they have had it in view and then look away, it stays where it is until they look back.
  - Shared state: yes. The exit's place is one value for the hall (`movingDoorIndex`, a static field, `L/LabyrinthHazards.java:59`), so everyone in the room gets the benefit of the hold.
  - Why 4: her rule and the exit's rule are the same sentence, and the act is the same: keep it in sight while walking to it. Not 5: every reader already gets that act in this hall. What is earned is one forgiven lapse, which rewards looking away where the vignette rewarded looking.

---

## 9. Notes for whoever builds it

**Three proposals share one hall.** GOATMAN (hold a shut door), SEANCE (lean through a shut door) and BLY_ROUTE (stand aside in a bay) are all spent in the closing fire doors. Each is a different act, and each fits. But a reader who has earned all three has that hall nearly solved. The panel may want to keep one or two.

**Which proposals touch a hall's shared state.** Every hall "stands once for everyone", so this matters with two readers in it.

| Proposal | What is shared |
|---|---|
| GOATMAN | The count that holds what comes at a door (`FH`, `L/FireDoors.java:303-304`) is the hall's. Holding the door holds it for everyone. |
| HOTEL | The bay's cycle. Bleeding a bay off lets everyone through it that cycle. |
| WINCHESTER | Real boards across the gap. Anyone can cross. |
| COSTUME_NIGHT | The exit's place. Everyone gets the hold. |
| HOLLOWAY_CAMP | He is one man. Everyone there sees him walk off to the torch. |
| All others | Nothing. They change what happens to one reader, or what one reader sees or hears. |

**Records that are thin.** These proposals earn on a record that says less than the act, or that only one reader in a world can have. Each entry names a line where a fuller record could be written.

- FLOORBOARDS: the Witness "pried" outcome goes to one reader per world (`L/TellTaleFloorboards.java:334`).
- DROWNED_TOWN: "released_hymn" goes to the reader who opened the hatch (`L/DrownedTown.java:202-206`). Where companions' Witness roles are set was not found.
- HOLLOWAY_CAMP: whether a torch ever drew him is not recorded (`L/HollowayVignette.java:156`).
- WINCHESTER: looking away is counted for the house, not per reader (`L/WinchesterHouse.java:378-380`).
- For the "none fits" entries where a record is missing altogether: RED_ROOM (`L/RedRoom.java:535-536`), MODEL_HOME (`beat()`, `L/ModelHome.java:857`), PRESERVED_CAVE (`L/PreservedCave.java:151`), ZAMPANO_COURTYARD's cat (`L/NovelVignettes.java:103`).

**Do not earn on anything in section 2's second list.** Counters that reset when the act breaks, values wiped on arrival, values held in memory, and anything in a run or cohort entry will be gone, or will be someone else's, by the time the House looks.

**Where "spent" should be kept.** No registry of earned abilities exists in the main source yet (a search found none; `HeldDoor0824` is read only by the Witness line and by tests). The mechanism the mod already uses for per-reader facts that must outlive a visit is a `LabyrinthData` `stateEntry` keyed by the reader's id (`witness_0410`, `contest_trades_0191`). One boolean per ability there is enough. Two rules keep it safe with several readers:

- Look it up only for a reader who is in the hall at that tick. The hazard halls already work this way: they tick only for living, non-spectating readers standing in them (`L/HallwayHazards.java:47-51`). A reader who is offline is then never touched, and nothing is spent on their behalf.
- Spend only where the reader stands in a `Kind.GRAY` place. That one test is what keeps every one of these out of the vignettes. HOLY_RABBIT needs it most, since spoiled food exists inside vignettes too.

**Decisions that are the owner's.**

- BARN_WELL: the House's dark. "Their darkness is the House's" against the newer Bed by Eight (section 3).
- SEANCE: whether a living reader may do a dead one's trick in the House.
- HOLLOWAY_CAMP: he is the House's own man, and the same man as in his camp.
- TED_CAVER: this would be a third thing the cave gives its winners, after the slower air and the spool.
- USHER: "Nothing follows them home."
- HOLY_RABBIT: "nothing brings it back."
- HILL_NURSERY: whether an unanswered knock spends it.
- The Mother is left alone throughout, as asked.

**What was not determined.**

- Nothing here was seen in a running game. No build, test or game was run, and nothing in the repository was changed.
- Whether a body fits in a fire door bay was read from block shapes (vignette 30).
- Whether a walking reader always clears a falling span was worked out from numbers (vignette 26).
- Whether the Fractured Walkway's gap can be jumped (vignette 27).
- Whether Holloway's sight ever reaches a table inside a home (vignette 36).
- Where Drowned Town sets its companions' Witness roles (vignette 7).
- How often each target hall is dealt to a reader. A gift for a hall a reader rarely meets may never be spent.
- What the Steam Walk's outlet looks like (vignette 22).

One thing that was open and is now settled: a reader can set a torch, soul torch or lantern in any gray hall except the Light Sink and a maze's folds (`L/LabyrinthLighting.java:184, :194-212`), and the House records who set each one (`L/PlacedLights.java:23, :56, :74`). HOLLOWAY_CAMP relies on that.

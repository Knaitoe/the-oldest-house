# Bleed: what leaves a vignette and shows up later in the House, and how to ask what a reader did

Research map for the assignment "bleed". Read-only research of `/home/user/the-oldest-house` at commit `81b5290c1`
("Comments: the right version on this pass's notes"). Nothing in the repository was changed. Nothing was built, tested or run:
every statement about behaviour below is from reading the source, not from watching it run.

## 0. Conventions

- `J/` stands for `src/main/java/io/github/knaitoe/theoldesthouse/`. So `J/labyrinth/GoatmanVignette.java:1175` is
  `src/main/java/io/github/knaitoe/theoldesthouse/labyrinth/GoatmanVignette.java`, line 1175.
- `R/` stands for `src/main/resources/data/the_oldest_house/`.
- "The House" = every `LabyrinthPlace` of `Kind.GRAY` plus the manor. "Vignette" = `ONE_SHOT`, `MULTI_VISIT`, `RECURRING`.
  A player is a "reader".
- "per reader" means the record is keyed by the reader's UUID. "world" means one record for the whole save.
- "entry copy" = `LabyrinthData.stateEntry(state, uuid)`, which copies one reader's record. "whole-state copy" =
  `LabyrinthData.state(id)...copy()`, which copies every reader's record of that vignette on each call.
- Marks: **[E]** = read earlier in this research and not opened again at the end, so the line number is as first read;
  **[N]** = not determined. Unmarked line numbers were read or re-read with `sed`/`grep -n` during the research.

## 1. The short answers

1. **Where it all lives.** One world-saved store, `LabyrinthData` (`J/labyrinth/LabyrinthData.java:48`, saved on the overworld's
   data storage `:160-162`), holds a map `states: name -> CompoundTag` (`:147`). Each vignette and each House system has a named
   state; a reader's own record is a sub-compound keyed by `uuid.toString()`. It is server-side and saved with the world, so a
   record exists, and can be read and written, whether the reader is online or not.
2. **"Has this reader finished vignette X?"** `WitnessAccount.has(data, uuid, WitnessAccount.Story.X)`
   (`J/labyrinth/WitnessAccount.java:199`) for the 103 of 111 vignettes that have a Witness story. The other eight
   (`red_room`, `karen_room`, `old_cabin`, `nightclub`, `way_out`, `god_of_the_pitt`, `tether`, `starward`) have no story: ask
   their personal flag (Tether: `LiteraryVignettes.personal(d, uuid, TETHER).getBoolean("Completed")`, as
   `J/labyrinth/Starward.java:62` does). `LabyrinthData.isCompleted(id)` (`J/labyrinth/LabyrinthData.java:529-537`) is
   **world-level**, not per reader. `LabyrinthDealer.finishedFor(data, player, place)` (`J/labyrinth/LabyrinthDealer.java:70-75`)
   answers the dealer's question "done and no longer dealt".
3. **"Did they do Y in it?"** Read the vignette's own personal record. For the "literary" scenes (most vignettes):
   `LiteraryVignettes.personal(d, uuid, place)` (`J/labyrinth/LiteraryVignettes.java:52`), an entry copy. For Goatman and
   Holloway: `GoatmanVignette.personal(d, uuid)` (`J/labyrinth/GoatmanVignette.java:200`) and `HollowayVignette.personal(d, uuid)`
   (`J/labyrinth/HollowayVignette.java:39`), both whole-state copies. The ending a reader reached is the string
   `WitnessAccount.record(data, uuid).getCompound("Stories").getString(storyId)` (written at
   `J/labyrinth/WitnessAccount.java:241-251`).
4. **The model of a vignette changing a House response** is `J/labyrinth/HollowayHalls.java`: Holloway in a gray corridor reads
   `HollowayVignette.personal` and aims at a thief (`Looted`), puts a bolt in the wall for one who ran (`Escaped`), and speaks
   differently to an honest visitor (`Honest0505`) (`:44-47`, `:87-94`).
5. **There is no registry of earned abilities today.** What exists is (a) facts read straight out of vignette records by House
   code, (b) items that carry their owner's UUID, (c) a few small per-reader side stores with counters and day stamps
   (`ContestTrades`, `Keepsakes`, `Artifacts`, `TheDrawing`, `SelfAddressedEnvelopeItem`, `TetherClip`). The closest things to
   "earned in a vignette, spent in the House, per reader, limited" are `TetherClip` (one caught fall a House day, halls yes,
   stories never), `SelfAddressedEnvelopeItem` (one recall a day, halls only), `ContestTrades.unwind` (three uses ever, at most
   one a House day), and `TheDrawing.holdsOpen` (a hall door held open behind the reader, for about one door-and-day in four).
6. **The first approved example is not yet readable by the House in the way the plan assumes.** The held-door count
   (`GoatmanStalking.HELD = "HeldDoor0824"`, `J/labyrinth/GoatmanStalking.java:362`) is kept in the run's cohort entry and is
   copied to the reader's own record only at a dawn the reader finished right and whole (`J/labyrinth/GoatmanVignette.java:1171-1175`).
   A reader who held the door and then failed, was taken, logged out, or counted wrong has no `HeldDoor0824` in their own record;
   the cohort that holds it is replaced when the trailer's next evening starts (`:284-285`). No House code reads it yet (section 7.1).
7. **The second example is simpler than it looks.** Elk Carcasses has exactly one ending,
   `"held_still_beneath_the_hides_and_left_by_service_path"` (`J/labyrinth/ElkHunt.java:194`, `:289`), so
   `WitnessAccount.has(data, uuid, Story.ELK_CARCASSES)` already means "this reader hid under the hides" (section 7.2).
8. **Proposed home for the registry** (section 8): a new class in `J/labyrinth/` modelled on `ContestTrades` (store shape, bounded
   uses, House-day stamp, account coda), with the place gate of `Wedges.holdsIn` / `TetherClip.acts`, the once-ever grant of
   `Artifacts.give`, stored with `LabyrinthData.stateEntry("house_abilities_<version>", uuid)`, and a transient per-reader cache
   for asks made on a tick.

## 2. Place kinds: what counts as "the House"

`J/labyrinth/LabyrinthPlace.java` (1015 lines):

- `enum Kind` `:820-837`: `GRAY` (the House's own connective space), `ONE_SHOT`, `MULTI_VISIT`, `RECURRING` (the vignettes),
  `INTERLUDE`, `HALLWAY`.
- `isVignette()` `:910-912` is `ONE_SHOT || RECURRING || MULTI_VISIT`. `isFinishable()` `:923`. `isGray()` `:1001-1003`.
  `byId` `:1006`.
- Counted with a regular expression over the enum constants (273 ids parsed): GRAY 153, ONE_SHOT 59, MULTI_VISIT 32,
  RECURRING 20, INTERLUDE 7, HALLWAY 2. So 111 vignettes.
- Places named in this map and their kind: `LIGHT_SINK` GRAY `:93`; `MOTHER_DEN` ("mother_of_strays") RECURRING `:122`;
  `QUIET_ROOM` GRAY `:162`; `GOATMAN` ONE_SHOT `:183`; `ZAMPANO_COURTYARD` RECURRING `:190`; `HOLLOWAY_CAMP` MULTI_VISIT `:196`;
  `MINIATURES` MULTI_VISIT `:206`; `MASQUE` ONE_SHOT `:207`; `ELK_CARCASSES` ONE_SHOT `:219`; `WHEEL` MULTI_VISIT `:227`;
  `GHOSTS_SET` MULTI_VISIT `:228`; `WAY_OUT` ONE_SHOT `:382`; `VACANT_POSSESSION` ONE_SHOT `:425`; `FAMILIAR_KITCHEN` GRAY `:448`;
  `STATE_ROUTE` ONE_SHOT `:596`; `SPHINX_FIELD` GRAY `:602`; `YARD_WINDBREAK` GRAY `:606`; `YARD_STORM_FIELD` GRAY `:610`;
  `MARSH_SUPPER` ONE_SHOT `:613`; `TALL_GRASS` ONE_SHOT `:616`; `BIKE_NIGHT` ONE_SHOT `:705`; `UNTIL_EVENING` ONE_SHOT `:793`;
  `TETHER` ONE_SHOT `:796`; `STARWARD` RECURRING `:811`; `HE_DID_IT` ONE_SHOT `:817`.
- The seven "House read" quiet rooms (`READ_COATROOM`, `READ_PORCH`, `READ_WAITING`, `READ_BATHROOM`, `READ_SHELTER`,
  `READ_KITCHEN`, `FURTHER_DOWN`) are `Kind.INTERLUDE` (`:308-316`), not GRAY and not vignettes.
- **The great staircase is not a `LabyrinthPlace`.** It is part of the finale's architecture: code asks
  `FinaleArchitecture.contains(origin, pos)` and the reader's `FinaleProgress.Phase` (`STAIRCASE`, `UNSEEN`, `HOMEWARD`), e.g.
  `J/labyrinth/StairCompany.java:477-479`. It is reached only from depth 24 (`J/labyrinth/LabyrinthPacing.java:19`).
- Vignettes are not in a dimension of their own: they share the House's dimensions (`HouseDimensions.INTERIOR`, `OUTSIDE`,
  `BETWEEN`, `J/house/HouseDimensions.java:10-33`) with the gray halls. So a dimension test alone never separates the House
  from a vignette (section 6).

## 3. Storage and the asking APIs

### 3.1 `LabyrinthData` (`J/labyrinth/LabyrinthData.java`, 875 lines)

| What | Lines | Notes |
|---|---|---|
| `DATA_NAME = "the_oldest_house_labyrinth"` | `:48` | one `SavedData` for the world |
| `get(server)` | `:160-162` | `server.overworld().getDataStorage()` |
| `PlayerDealer` (deals, `visited`, `recent` last 8, `truantHallGap`, `dryDeals`, `hillaryScent`, nodes) | `:127-136` | per reader, the dealer's own memory |
| fields | `:141-153` | `completed` is a world-level `Set<String>` `:145`; `states` `:147` |
| `visit` / `recentVisit` / `recent` / `visited(uuid)` / `vignettesVisited` | `:374-381`, `:397-406`, `:409-412`, `:414-417`, `:420` | "has this reader ever been in place X" is `data.visited(uuid).contains(placeId)` |
| `isCompleted(id)` / `setCompleted` | `:529-537` | **world-level**: true once any reader finished it |
| `isReady` | `:544` | |
| `state(vignette)` | `:555-558` | returns a **copy of the whole tag** (every reader) |
| `stateEntry(vignette, key)` | `:561-563` | copy of one record; its comment: "A personal snapshot without copying every other explorer's saved record" |
| `stateEntryString(vignette, key, field)` | `:569-571` | reads one text field in place, **no copy**; written "for questions asked about every player on every tick". Only caller: `J/labyrinth/FinaleProgress.java:27`. There is no int or boolean equivalent. |
| `putStateEntry` | `:577-579` | writes one record, keeps an empty one. Callers: `J/labyrinth/NovelVignettes.java:54`, `J/labyrinth/PhoneCanoe.java:35` |
| `stateKeys(vignette)` | `:582-584` | every key (reader) of a state |
| `setStateEntry` | `:587-593` | writes one record; an empty record removes its key, an empty state is dropped |
| `setBoundedStateEntry` | `:596-614` | |
| `visitorsTo(place)` | `:617-621` | comment: "Includes offline explorers, whose unfinished visits must remain reachable" |
| `setState` | `:623-630` | writes the whole state |

### 3.2 The two storage shapes

**(a) Entry per reader** (`stateEntry` / `setStateEntry`): cheap to read, one small record copied. Used by
`LiteraryVignettes.personal` (`J/labyrinth/LiteraryVignettes.java:52`), `WitnessAccount.record` (`J/labyrinth/WitnessAccount.java:188`),
`NovelVignettes.personal` (`J/labyrinth/NovelVignettes.java:53`), `ClassicsVignettes.personal` (`J/labyrinth/ClassicsVignettes.java:63`),
`HotelVignette.personal` (`J/labyrinth/HotelVignette.java:56-60`), `PhoneCanoe.personal` (`J/labyrinth/PhoneCanoe.java:34`),
`Keepsakes.record` (`J/labyrinth/Keepsakes.java:465`), `ContestTrades.record` (`J/labyrinth/ContestTrades.java:50-51`),
`Artifacts.given` (`J/labyrinth/Artifacts.java:152`), `EndingKeepsakes`, `TheDrawing` (`J/labyrinth/TheDrawing.java:63`),
`LowryKeepsakes` (`"lowry_post"`), `HouseRead.record` (`J/labyrinth/HouseRead.java:30`), `HouseRemembers.record`
(`J/house/HouseRemembers.java:121-123`), `HouseCorrespondence.record` (`J/house/HouseCorrespondence.java:46`),
`FinaleProgress`, `BodyLoss.record` (`J/labyrinth/BodyLoss.java:47`), `FaceLoss.record` (`J/labyrinth/FaceLoss.java:30`),
`SpeakUp.record` (`J/labyrinth/SpeakUp.java:63`), and others (`TraceRooms.own`, `TrialMarks.own`, `PuzzleRooms.own`, `WayOut.own`,
`Scents.record`, `TalkHistory.own`, `StaircaseHousehold.own`, `StaircaseLeaks.own`, `YardReturns.own`, `ExpeditionInquiry.record`).

**(b) Whole-state copy** (`data.state(ID).getCompound("Players").getCompound(uuid).copy()`): every call copies the records of
every reader who ever entered. Used by `GoatmanVignette.personal` (`J/labyrinth/GoatmanVignette.java:200`),
`HollowayVignette.personal` (`J/labyrinth/HollowayVignette.java:39`), `CaverVignette.personal` (`J/labyrinth/CaverVignette.java:75`),
`Shallows.personal` (`J/labyrinth/Shallows.java:166`), `HarriganVignette.playerState` (`J/labyrinth/HarriganVignette.java:1581-1585`),
`Truant.record` (`J/labyrinth/Truant.java:101`), `HouseExperience.record` (`J/house/HouseExperience.java:31-32`),
`VignetteGate.own` (`J/labyrinth/VignetteGate.java:18-19`), `SelfAddressedEnvelopeItem.record`
(`J/labyrinth/SelfAddressedEnvelopeItem.java:126-127`), `HouseMarginalia.record`, `GrowlChanges.record`. Their writers
(`savePersonal`, `save`) rewrite the whole state.

Several of these are already called on hot paths: `GoatmanHaunt`'s tick calls `GoatmanVignette.personal` once per online
player per second (`J/labyrinth/GoatmanHaunt.java:129-140`, `:50`); `HollowayHalls.step` calls `HollowayVignette.personal` up to
three times per reader per step (`J/labyrinth/HollowayHalls.java:44`, `:49`, `:58`); `HouseExperience.tickPlayer` does a
whole-state read and write every 10 ticks per player (`J/house/HouseExperience.java:112-150`). A new mechanic should not copy
this habit.

### 3.3 The personal store of each vignette family

| Family | State id | Read / write | Shape | Where |
|---|---|---|---|---|
| Literary scenes (most vignettes: Elk Carcasses, Bike Night, Tether, Tall Grass, He Did It, Until Evening, ...) | `"literary_0436_" + place.id()` | `LiteraryVignettes.personal(d, uuid, place)` / `save(d, uuid, place, own)` | entry | `J/labyrinth/LiteraryVignettes.java:48`, `:52`, `:53` |
| the scene's shared world | same state, key `"World"` (or `"World@n"` for the per-copy scenes MOVIE_NIGHT, COSTUME_NIGHT, WINTER_LAKE, HE_DID_IT) | `shared(d, place)` / `shared(d, place, copy)` | entry | `:76`, `:84`, `:86-87` |
| Goatman | `"goatman"` -> `Players` -> uuid; the running night under `"goatman"` or `"goatman@k"` -> `Run` -> `Cohort` -> uuid | `personal(d, id)` / `savePersonal`; `run(d, k)` / `saveRun` | whole | `J/labyrinth/GoatmanVignette.java:47`, `:190`, `:191`, `:200-202` |
| Holloway | `"holloway_camp"` -> `Players` -> uuid | `personal` / `save` | whole | `J/labyrinth/HollowayVignette.java:34`, `:39`, `:40` |
| Ted the Caver | `"ted_caver"` | `CaverVignette.personal` | whole | `J/labyrinth/CaverVignette.java:48`, `:75` |
| Harrigan | `"harrigan"` | `HarriganVignette.playerState` | whole | `J/labyrinth/HarriganVignette.java:77`, `:1581` |
| Shallows | `"shallows"` | `Shallows.personal` | whole | `J/labyrinth/Shallows.java:50`, `:166` |
| Phone / canoe | `"phone_canoe"` | `PhoneCanoe.personal` | entry | `J/labyrinth/PhoneCanoe.java:24`, `:34` |
| Novel scenes | `"novel_0423"` | `NovelVignettes.personal` | entry | `J/labyrinth/NovelVignettes.java:38`, `:53` |
| Classics | `"classics_0434"` | `ClassicsVignettes.personal` | entry | `J/labyrinth/ClassicsVignettes.java:33`, `:63` |
| Hotel | `"hotel_0435"` | `HotelVignette.personal` (also trims its own history lists on read) | entry | `J/labyrinth/HotelVignette.java:45`, `:56-60` |
| Truant (the House's own person) | `"truant_0264"` -> `Readers` -> uuid | `Truant.record(s, id)` | whole | `J/labyrinth/Truant.java:59`, `:98`, `:101-102` |
| Mother of Strays | a separate `SavedData`, `the_oldest_house_mother` | `MotherCollection.get(server).debt(uuid)` | map lookup | `J/labyrinth/MotherCollection.java:66`, `:88-90`, `:240` |
| The account | `"witness_0410"` | `WitnessAccount.record` / `has` / `count` | entry | `J/labyrinth/WitnessAccount.java:26`, `:188`, `:199`, `:200-203` |
| Vignette thresholds | `"vignette_thresholds_0427"` | `VignetteGate.own` | whole | `J/labyrinth/VignetteGate.java:16`, `:18-19` |
| Finale | `"finale_049"` | `FinaleProgress.phase(server, uuid)` | in-place string | `J/labyrinth/FinaleProgress.java:9`, `:27` |

### 3.4 "Has this reader finished vignette X?"

- **Witness account, per reader**: `WitnessAccount.has(data, uuid, story)` (`J/labyrinth/WitnessAccount.java:199`);
  `count(data, uuid)` `:200-203`; `ready` (enough stories of at least two kinds) `:236-240`. `enum Story` `:29-180`: the story id
  equals the place id; `Story.of(id)` `:179`. Counted over the file: 104 stories (survival 40, understanding 39, memory 13,
  connection 7, release 5); 103 map to place ids (57 ONE_SHOT, 31 MULTI_VISIT, 15 RECURRING); one story id, `"household"`, has
  no place.
- **Eight vignettes have no Witness story**: `red_room`, `karen_room`, `old_cabin`, `nightclub` (RECURRING), `way_out`
  (ONE_SHOT), `god_of_the_pitt` (MULTI_VISIT), `tether` (ONE_SHOT), `starward` (RECURRING). For these, "finished" is a personal
  flag or the world-level `isCompleted`. Tether sets personal `Completed` at `J/labyrinth/Tether.java:344`.
- **Literary personal flags**: `Ready` and `Outcome` are set by `LiteraryVignettes.ready(p, place, own, outcome)`
  (`J/labyrinth/LiteraryVignettes.java:246`); the ending click at `:281` calls `WitnessAccount.resolve(reader, story,
  own.getString("Outcome"))`, sets `Completed = true` and `d.setCompleted`. `ended(d, uuid, place)` `:75` reads personal `Ended`.
- **Goatman**: personal `Finished` (`J/labyrinth/GoatmanVignette.java:1174`) and Witness `GOATMAN`.
- **Holloway**: personal `Escaped`, `Honest0505`, `Rewarded`, and Witness `HOLLOWAY` (`J/labyrinth/HollowayVignette.java:178-192`).
- **The dealer's view**: `LabyrinthDealer.finishedFor(data, player, place)` (`J/labyrinth/LabyrinthDealer.java:70-75`): for a
  place with a story, `WitnessAccount.has || LiteraryVignettes.ended`; otherwise `data.isCompleted`; and in both cases only if
  the place is no longer available to that reader.

### 3.5 "Did they do Y in it?"

- A fact the scene stored: read the personal record and test the key. Examples in use by House code:
  `HollowayVignette.personal(...).getBoolean("Looted")` (`J/labyrinth/HollowayHalls.java:45`),
  `LiteraryVignettes.personal(d, uuid, BikeNight.PLACE).getBoolean("Out")` (`J/labyrinth/BikeNightHalls.java:35-36`),
  `LiteraryVignettes.personal(d, reader, TETHER).getBoolean("Completed")` (`J/labyrinth/Starward.java:62`).
- The ending reached: `WitnessAccount.record(data, uuid).getCompound("Stories").getString(story.id)`; this is what
  `MiniatureNotes.facts` prints (`J/labyrinth/MiniatureNotes.java:82-83`). `Artifacts.earned(kind, p, outcome)`
  (`J/labyrinth/Artifacts.java:132-143`) is the existing example of branching on an outcome (`HeDidIt.GAVE_IN` gives The Drawing,
  `HeDidIt.HELD` gives Bed by Eight).
- Whether they ever went in at all: `data.visited(uuid).contains(placeId)` (`J/labyrinth/LabyrinthData.java:414-417`), or for
  Holloway `LabyrinthDealer.metHolloway(data, uuid)` (`J/labyrinth/LabyrinthDealer.java:548-550`), which is
  `personal.getInt("Visits") > 0 || !HollowayVignette.canDeal(...)`. Its callers: `J/labyrinth/LabyrinthDealer.java:541`, `:557`;
  `J/labyrinth/HollowayHalls.java:62`; `J/labyrinth/Truant.java:521`.
- Whether they still carry the thing they took: `Keepsakes.carries(p, place, key)` (`J/labyrinth/Keepsakes.java:110-114`) and
  `Artifacts.carries(p, kind)` (`J/labyrinth/Artifacts.java:161`). Both walk the inventory and compare the owner UUID stored in
  the item's custom data (`LiteraryVignettes.OWNER = "LiteraryReader"`, `KEY = "LiteraryOriginal"`, `PLACE = "LiteraryPlace"`,
  `J/labyrinth/LiteraryVignettes.java:40`; `Keepsakes.mine` `J/labyrinth/Keepsakes.java:102-108`).

### 3.6 What survives after the vignette ends

- The reader's personal record stays in `LabyrinthData` for good. No code was found that deletes a reader's personal record
  because a vignette ended. The only wipes of a personal record found (searching for saves of an empty tag) are a Lake House
  partner who goes down without their diver and "start[s] their own story" (`SceneInstances.unpair`,
  `J/labyrinth/SceneInstances.java:377-381`) and an operator command that resets the Shallows
  (`J/command/LabyrinthCommands.java:255` calling `Shallows.reset`, `J/labyrinth/Shallows.java:760`). That search was by
  pattern, not exhaustive.
- The Witness record (`Stories`, `Order`, `Begun`, `Roles`, `Company`, `ReadPlay`) stays (`J/labyrinth/WitnessAccount.java:241-251`).
- Items given at the ending are given once and flagged so they are never given twice: `LiteraryVignettes.reward` (`Yield_<key>`,
  `J/labyrinth/LiteraryVignettes.java:245`), `finishReward` (`:285`), `Artifacts.give` (flag `k.key` in the reader's
  `artifacts_0199` entry, `J/labyrinth/Artifacts.java:147-152`).
- What does **not** survive: the scene's blocks and actors (reset when the room is prepared again), transient maps
  (`LiteraryVignettes.clearAll`, `J/labyrinth/LiteraryVignettes.java:595`), and, for Goatman, the night's cohort (next item).

### 3.7 What is wiped when a vignette is dealt again

- **Literary scenes**: `LiteraryVignettes.onArrive` (`J/labyrinth/LiteraryVignettes.java:169-171`) increments `Visit` and resets
  only the transient keys `Here`, `Present`, `ThisVisitTicks`, `ExamineTicks`, `FanTicks`, `StillTicks`, `Betrayed`,
  `LastPosition`, `CameraLease`, `Interrupted`. Earned facts are kept. Elk Carcasses says the same in its own words:
  "A new crossing starts on the yacht again; facts the reader has already earned are kept" (`J/labyrinth/ElkHunt.java:54-70`).
- **One-shot literary scenes are not dealt again** once personal `Completed` is set; RECURRING ones always can be
  (`J/labyrinth/LiteraryVignettes.java:167-168`).
- **Goatman**: `enter` starts a fresh night with `r = newRun(p); cohort = new CompoundTag(); reset(l, b)`
  (`J/labyrinth/GoatmanVignette.java:284-285`) when the phase is 0, on a version mismatch with nobody else there, at DAWN with
  nobody else there, or when nobody else is present and the reader is arriving, not a member, failed or not active (`:278-306`).
  The cohort entries of the earlier night, including each reader's `HeldDoor0824` count, are gone at that point. The `Players`
  personal records are not touched. Goatman is not dealt again to a reader whose Witness has `GOATMAN` or whose personal
  `Respawn` is set (`:205`). `forgetRun` (`:204`) has no caller anywhere in `src`.
- **Holloway**: `depart` clears `Run` and `CampAnger` every time the reader leaves the camp (`J/labyrinth/HollowayVignette.java:82-85`);
  `Looted`, `LootVisit`, `Visits`, `Escaped`, `Honest0505` stay. The camp is not dealt again once `Escaped`, `Honest0505` or
  Witness `HOLLOWAY` (`:43`).
- **Tall Grass**: `reset(l, f)` resets the scene's blocks, actors and transient fields, not the readers' records
  (`J/labyrinth/TallGrass.java:516-525`).
- **Visit bookkeeping**: `VignetteGate.begin` rewrites `Place`, `Inside`, `Began` for the reader on each entry
  (`J/labyrinth/VignetteGate.java:20`); `departed` sets `Dormant`, `Away` (`:70-81`).

### 3.8 A reader who is offline

- Records are in world `SavedData` keyed by UUID. They persist and can be read and written for an offline reader:
  `WitnessAccount.resolve(data, uuid, story, outcome)` (`J/labyrinth/WitnessAccount.java:241-251`) and
  `LiteraryVignettes.save(d, uuid, place, own)` (`J/labyrinth/LiteraryVignettes.java:53`) take a UUID, not a player. (In
  main code the UUID form of `resolve` is called directly only by two operator fixtures, `J/command/PlaytestCommands.java:271`
  and `J/labyrinth/FinaleCommands.java:49`; every played ending goes through the `ServerPlayer` form, so in play an ending is
  only ever recorded for a reader who is present.)
  `LiteraryVignettes.keepers` (`:55-57`) returns "every reader with a record of their own for a place, here or not";
  `LabyrinthData.visitorsTo` (`J/labyrinth/LabyrinthData.java:617-621`) "Includes offline explorers".
- Every ticking effect found iterates **online players only**, so nothing advances for a reader who is away:
  `GoatmanHaunt` (`J/labyrinth/GoatmanHaunt.java:129-140`), `HouseRemembers` (`J/house/HouseRemembers.java:142-144`),
  `Keepsakes` (`J/labyrinth/Keepsakes.java:165-175`), `ContestTrades` (`J/labyrinth/ContestTrades.java:149-153`). The Mother's
  hunger says so outright: "Only active House visits advance a threat; logging out or going home never kills a pet off-screen"
  (`J/labyrinth/MotherCollection.java:264-276`), and her tick needs an online debtor in the House interior
  (`J/labyrinth/MotherOfStrays.java:760-761`).
- Things that need the player object cannot happen while they are away: item gifts (`Artifacts.give` takes a `ServerPlayer`,
  `J/labyrinth/Artifacts.java:147`), the Goatman dawn (`J/labyrinth/GoatmanVignette.java:1169` onward loops over online, enrolled
  readers), and anything stored on `p.getPersistentData()` (`DomesticGlimpses`, `J/labyrinth/DomesticGlimpses.java:40`, `:49`;
  the hall walkers' `SINCE` counter, `J/labyrinth/HallWalkers.java:60`, `:134-144`).
- Two existing patterns for "the owner is not here":
  - **Owe it by UUID and pay at login**: `CardTables` keeps emerald pots in `LabyrinthData` states `card_pots` / `card_owed` and
    pays a reader back in `back(p)` at login (`J/labyrinth/CardTables.java:472-498`).
  - **Undo it if the owner is away**: a door wedge whose owner "is not in the game" is knocked loose instead of blocking anyone
    (`J/labyrinth/Wedges.java:171-177`, line `:175`).
- Transient per-reader caches are cleared at logout and server stop (`HouseRemembers.VIEWS`, `J/house/HouseRemembers.java:145`;
  `TetherClip`, `J/labyrinth/TetherClip.java:174-175`; `Starward.forget`, `J/labyrinth/Starward.java:137-140`).

## 4. Inventory: every existing way something from a vignette shows up later

For each: what it is, where it is earned, where it shows up, where it is stored, whether it is per reader, and what gates it.

### 4.A The account, and things written from the records

**A1. `WitnessAccount`** (`J/labyrinth/WitnessAccount.java`, 465 lines).
- Store: state `"witness_0410"` (`:26`), one entry per reader (`record` `:188`, `save` `:189-191`). Keys: `Stories`
  (story id -> outcome string), `Order`, `Begun`, `Roles`, `Company`, `ReadPlay`. Per reader.
- `enum Story` `:29-180` (id == place id, title, kind, text). `REQUIRED` `:27`. `CAP = 33` and `requiredForPoolSize` `:186-187`.
- API: `has` `:199`; `count` `:200-203`; `company` `:193-196`; `begin` `:205-211`; `begun` `:212-217`; `ready` `:236-240`;
  `role` `:260-262`.
- `resolve(data, uuid, story, outcome)` `:241-251`: writes `Stories[story.id] = outcome`, appends to `Order`, calls
  `ExpeditionRhythm.request` and `PellEntries.resolved` (`:249`); returns false if the reader already had the story. It takes a
  UUID, so it works for an offline reader. A role variant `:253-258`.
- `resolve(ServerPlayer, ...)` `:263-265`, `resolveAs` `:267`, and the private `resolved(...)` `:268-287`: refuses spectators and
  a terminal finale; then `updateBook` `:275`, `CoAuthor.ended` `:276`, `Grounding.ended` `:277`,
  **`Artifacts.ended(player, story, outcome)` `:279`**, `HouseAdvancements.sync` `:283`, `StoryPieces.ended` `:285`.
  **This is the single per-ending hook that has the `ServerPlayer`, the story and the outcome in hand.**
- How the account text is assembled: `book(...)` `:306-401`. It opens with `HouseReadProse.opening` (`:309`); walks the reader's
  stories in the order they were resolved (`inOrder`, `:326`); adds aftermath texts (`:327-349`); for each story dispatches to
  that scene's own `witness(...)`, which reads the reader's personal record (`:350`; Goatman is
  `GoatmanVignette.witness(GoatmanVignette.personal(data, player), story.text)`); appends `AccountAfterwards.coda` (`:358`);
  and splits to pages with `BookPages.split` (`:365`). `updateBook` `:402-412`; `onArrive` `:417-426`; `inspect` `:442-464`.
- Shows up: in the Witness book, anywhere. Not a mechanic.

**A2. The held door is already in the account.** `GoatmanVignette.witness(personal, alone)`
(`J/labyrinth/GoatmanVignette.java:1135-1141`) adds "I put my shoulder to it and felt every blow come through. I kept it closed
until the knocking stopped." when `personal.getInt(GoatmanStalking.HELD) > 0`.

**A3. `AccountAfterwards`** (`J/labyrinth/AccountAfterwards.java`, 115 lines). Class doc `:7-11` (0.4.194: "written from what
the reader's records actually hold"). `coda` `:20-37` adds a closing line per story from the side stores: HARRIGAN, TED_CAVER
(`Unwound`), FLOORBOARDS (`Unease`), ELK_LOT, BLY_ROUTE, **ELK_CARCASSES -> `hides(contest trades)` `:27`**, SECOND_WAITRESS,
BORRASCA (`SewnCount`), FEET_UP (`ChalkKept`), THE_LIST (`GotUp` / `PageHeard`). `hides` `:92-95`. `manor(remembers, story)`
`:101-114` writes the `HouseRemembers` lines. This is where a spent ability would be written into the account.

**A4. `StaircaseAccount`** (`J/labyrinth/StaircaseAccount.java`, 126 lines): what the great staircase says back to the reader.
`read(d, id)` `:22-28` (House-read observations); `facts` `:78-99` (followers, remembered rooms, GHOSTS_SET lore `:84-85`,
`ContestTrades` `Unwound` `:86`, WINCHESTER `Ledger201` `:88`, SLEEPING_KING `:91`, PLACE_FOR_YOU `:94`, THE_LIST `:97`);
`followers` `:102-108` (ELK_LOT `ElkFollows.FOLLOWS`, BLY_ROUTE `BlyFollows.FOLLOWS`, Harrigan's calls). Per reader, read from
the same records.

**A5. `MiniatureNotes`** (`J/labyrinth/MiniatureNotes.java`, 334 lines). Class doc `:14-19` (0.4.121: the workshop's models
answer a touch; each card says "only from what the House recorded" what the reader did there). `click` `:30-47`; `card` `:63-76`
(uses `d.visited`); `facts` `:78-106` (`:82-83` Witness outcome; `:85` onward literary personal `Visit`, `Present`,
`Read_Source`, `Outcome`, `UncannyFailed`, `Completed`, `Ready`). Per reader. Note the direction: `MINIATURES` is itself a
MULTI_VISIT vignette (`J/labyrinth/LabyrinthPlace.java:206`), so this is one vignette reading the records of the others, not a
bleed into the House. It only prints text.

**A6. `PellEntries` / `PellPages`.** `PellEntries.resolved` is called from `WitnessAccount.resolve`
(`J/labyrinth/WitnessAccount.java:249`). `PellPages` (0.4.544) pins torn false pages in the next ordinary hall:
`arrived(p, place)` `J/labyrinth/PellPages.java:145-148` (tests `place.isGray()`), `tick` `:150`. Only the entry points were
read, not the bodies.

**A7. Counts of the account used as gates** (how many stories, not which deed): `J/labyrinth/TrialMarks.java:55`, `:66`, `:95`
(`WitnessAccount.count >= STORIES`); `J/labyrinth/PuzzleRooms.java:135`, `:142`; `J/labyrinth/WayOut.java:70`
(`count >= RESOLUTIONS`); `J/labyrinth/MinotaurEntity.java:68` (`WitnessAccount.ready` -> the Witness ending);
`J/house/MarginaliaTexts.java:118-119` ("You have set down N parts of your account").

### 4.B Items carried out of a vignette

**B1. `Keepsakes`** (`J/labyrinth/Keepsakes.java`, 540 lines). Class doc `:52-82`. Each keepsake is an ordinary item stamped
with its owner (`mine` `:102-108`, `carries` `:110-114`); counters live in state `"keepsakes_0198"` (`:95`), one entry per reader
(`record` `:465`, `save` `:466`). Ticks every 10 ticks over online players (`:165-175`). Per reader, and only while carried.

| Keepsake effect | Where | Gate |
|---|---|---|
| elk tooth, `tooth` | `:177-184` | no place gate |
| herd, `herd` | `:186-194` | own world (`ownWorld` `:159`) |
| the bulb (from ELK_FAN, `:203`), `bulb` | `:207-220` | **refuses inside a literary scene** (`:208`: `if (LiteraryVignettes.current(p) != null || ...) return false;`); needs own world or the manor (`:209`), else "It will not light here." |
| knife, `drops` | `:244` | body **[E]** `:244-250` |
| bead, `hurt` | `:256` | body **[E]** `:256-261` |
| wards | **[E]** `:267-294` | |
| diary (from DEVILS_ROCK, `:204`), `diary` | `:301` | body **[E]** `:301-315` |
| register leaf | **[E]** `:328-330` | |
| **Zampano's leaves** (0.4.198; `journal/ZampanoLeafItem`; where they are given was not checked **[N]**), `leafWay` / `leaves` | `:338-349`, `:350-353` | House interior and `LabyrinthPacing.ordinary(place)`: ash at the door back. **A vignette keepsake acting as a hall mechanic.** |
| **Tilly's cane tip** (from PELL_HOUSE, `:366`), `caneWay` / `caneTip` | `:365-376`, `:378-390` | two taps, private to the reader, at the onward door of an ordinary hall (transient `TAPPED`). **A vignette keepsake acting as a hall mechanic.** |
| photograph | **[E]** `:410-427` | |
| compass, `compass` | `:434-448` | in the House it points to `MOTHER_DEN` |
| the children's chalk (from Feet Up; 0.4.383, doc `:455-458`), `chalkFall` | `:460-464` | "carried anywhere in the House": a fall of up to 6 blocks costs nothing. Gate `HouseDimensions.isHouseDimension`, so it also works inside vignettes; counts `ChalkKept` |
| `sew` / `heard` / `gotUp` | `:472`, `:507`, `:525` | counters `SewnDay`, `SewnCount`, `Sewn`; `PageHeard`; `StripDay`, `GotUp` (bodies **[E]**) |
| lore lines, `line(place, key)` | `:119-147` | |

**B2. What the ending hands over**: `LiteraryVignettes.finishReward` (`J/labyrinth/LiteraryVignettes.java:285`):
ELK_CARCASSES -> `ContestTrades.hides(p)`; ELK_FAN tooth; WHEEL key; END_WORLD_CABIN jar / globe / cracked globe; USHER stone;
ELK_LOT cap and `payTab`; GHOSTS_SET film; HOLY_RABBIT knife and rabbit foot; POLYBIUS service key and `Polybius.teach(p)` (awards
a recipe, `J/labyrinth/Polybius.java:198`); LAST_ORDERS chalk, darts and `LastOrders.teach` (`J/labyrinth/LastOrders.java:73`);
PELL_HOUSE cane tip; THE_LIST strip / page. `reward` (`:245`) gives each yield once (`Yield_<key>`). The two `teach` calls are the
only cases found of a vignette granting something that is not an item or a record flag (a recipe).

**B3. `Artifacts`** (`J/labyrinth/Artifacts.java`, 430 lines). Class doc `:65-75` (0.4.199: one artifact per room, given once at
the recorded ending; most effects are for "their world"; "the House's own dark, hunters and rooms ... are never touched by an
effect that is only for their world"). State `"artifacts_0199"` (`:78`), one entry per reader holding the given-once flags and
the day stamps. `enum Kind` `:90-121`, including
`TAG("hunter_tag", Story.ELK_CARCASSES, "HunterTag", "Cut from the hide that hid you. Low and still, you are twice as hard to notice.")`
(`:92`), `DRAWING` (`:114`), `BED_BY_EIGHT` (`:116`). `earned(kind, p, outcome)` `:132-143`; **`ended` `:145`; `give` `:147-151`
(once ever); `given` `:152`**; `mine` `:157-160`; `carries` `:161`; `ownWorld` `:163`; tick `:178-194`.
- Hunter's tag: `seen` `:216-218`, a `LivingVisibilityEvent`: a crouched carrier is noticed at half the distance by vanilla
  `Enemy` lookers. **No place gate**, so it also acts inside vignettes; it does nothing to Holloway in the halls, whose sight is
  a distance and line-of-sight test of his own (`J/labyrinth/HollowayHalls.java:38`).
- Manor effects: `inManor` `:301-304`; `hearsTheSitting` `:306-308` and `sitting` `:310-315` (`SittingDay`, once a day);
  `familyWakes` `:325`, `wakeByFamily` `:332` (`WokenDay`).
- The 22 kinds and their stories (`:91-116`): DOLL (BLY_ROUTE), TAG (ELK_CARCASSES), CARD (COSTUME_NIGHT), STUB (MOVIE_NIGHT),
  NOTE (WINTER_LAKE), WHISTLE (CAMP_BLOOD), ESSAY (DROWNED_TOWN), SCRAWL (MOTION_LIGHT), BLADE (LAYERED_MAN), RECEIPT
  (SECOND_WAITRESS), WATCH (FLOORBOARDS), BLINDFOLD (CLAP), INVITATION (MASQUE), RECORD (SEANCE), KEY_TAG (HOTEL), PHOTO and
  DOOR_KEY (FAMILY_COPY, one per ending), STONE (BARN_WELL), BRACELET (HOSPITAL), CANDLE (DARE_IN_THE_DARK), VIAL (SILO), DRAWING
  and BED_BY_EIGHT (HE_DID_IT, one per ending).
- **How the existing artifacts limit their uses** (constants `:79-80`): the vial has three uses as item durability
  (`VIAL_USES = 3`; `dust` `:420-430` ends with `s.hurtAndBreak(1, ...)`); the candle has a wick of `CANDLE_SECONDS = 1200`
  kept on the item (`lit` `:397-398`); the whistle and the sitting record use item cooldowns (`WHISTLE_COOLDOWN = 1200`,
  `RECORD_COOLDOWN = 6000`). None of these counters is in `LabyrinthData`: they live on the item, so they go wherever the item
  goes.
- **They are kept off the House's own threats on purpose.** The class comment (`:71-74`): "'Their world' means outside the
  House ... the House's own dark, hunters and rooms, and a neighbour's Games, are never touched by an effect that is only for
  their world." The active ones act only on entities whose type is in the `minecraft` namespace (`vanilla(e)` `:165`; the vial
  `:424`, the record `:390`). Three passive ones have no world gate and so already act in the House: the tag (`:216-218`), the
  watch (`steps` `:229-231`: the carrier's footsteps raise no vanilla `STEP` game event, "Nothing listening in the ground hears
  you walk"), and the stone (`:187`: faster going while crawling, pose `SWIMMING` out of water, "Low gaps are easier going").
  The Light Sink's Bed by Eight is the one written for a House hazard. **The plan to let a vignette deed work on a House door or
  on Holloway is a change to this stated rule, not an extension of it**; the comment should be updated when it is made.

**B4. The Drawing** (`J/labyrinth/TheDrawing.java`, 198 lines; from He Did It, outcome `HeDidIt.GAVE_IN`). Class doc `:48-58`.
States `"he_did_it_drawings_0819"` (where each reader's drawings hang: a list `At` of `{Dim, Pos}`) and
`"he_did_it_pocket_0819"` (what he is holding for them: `Item`), both one entry per reader (`:63`). `HELD_ONE_IN = 4` (`:65`);
`hungRecord` `:69-70`; `hung` `:72`; `hang` / `unhang` `:73-81`.
- **The pocket** (`pocket` `:85-88`, `offer` `:92-102`, `pickup` `:103-105`, `giveBack` `:107-110`, tick `:111-113`): while the
  drawing hangs, an item the reader's full pack cannot take, walked over **in their own world** (`Artifacts.ownWorld(p)`, `:93`,
  `:108`), goes to him and comes back when there is room. The class doc: "The stack is kept on the reader's record, not in
  their pack, so it is not among what they lose when they die, and it waits for them." It does not act in the House.
- **Inside the House: `holdsOpen(p, door)` `:126-131`.** For a reader whose drawing hangs, a hall door that the House would shut
  behind them is now and then held open, decided by `Math.floorMod(Objects.hash(uuid, door.asLong(), day), HELD_ONE_IN) != 0`
  (`:129`, with `day = overworld day time / 24000`, `:128`); cue "The door stays open behind you." No counter is stored. It is
  consulted at `J/labyrinth/LabyrinthDoors.java:566`, inside the shut-behind block `:560-567`, next to `Wedges.at`.
  **This is the one existing case of a vignette outcome changing how a House door behaves**, and it is the precedent for the
  held-door ability: same hook, opposite sense.

**B5. Bed by Eight** (He Did It, outcome `HeDidIt.HELD`): in the GRAY Light Sink a carried light is not put out while the
artifact is near. `J/labyrinth/LabyrinthHazards.java:303` (`place.kind() == Kind.GRAY && isPortableLight`), `tickLightSink`
`:310-338` (the test at `:333`), `bedByEightNear` `:362-365`. **A vignette outcome softening a House hazard.**

**B6. `TallyCounterItem`** (`J/labyrinth/TallyCounterItem.java`, 151 lines; given at the Goatman dawn,
`J/labyrinth/GoatmanVignette.java:1185`). `NOT_HERE` `:49`; `forReader` `:53-55`; `ownedBy` `:56`; `carries` `:57-60`; `click`
`:68-82` (gate `isHouseDimension` `:71`: it counts who is present, also inside vignettes; `NOT_HERE` in a neighbour's world
`:77`); `watch` `:119-138` (`:121`). Owner UUID on the item; no counter in `LabyrinthData`.

**B7. `EndingKeepsakes`** (`J/labyrinth/EndingKeepsakes.java`, 136 lines). State `"ending_keepsakes_0816"` (`:39`); `Kind` `:47`
(fuse, spool, silver, by finale phase); `given` `:72`; `check` `:74-85` (given once, the first time the reader is outside the
House); `deadened` `:100-106`. These come from the finale and act in the reader's own world. Not a vignette-to-House flow.

**B8. `LowryKeepsakes`** (`J/labyrinth/LowryKeepsakes.java`, 108 lines; from Until Evening / Whitefall). `POST = "lowry_post"`,
`POSTED` `:39`; `FITTED` / `UNFITTED` `:40`; `keepQuarter` `:47-52` ("kept, and spent nowhere"); the **manor porch mailbox**: a
`RightClickBlock` handler `:55-63` and `mailbox(p, at)` `:69-77` (per reader `stateEntry("lowry_post", uuid)`, `Posted` = the House
day; Walt's letter is consumed); `fit` `:89-107`. **A vignette item spent at a place in the manor.**

**B9. `TetherClip`** (`J/labyrinth/TetherClip.java`, 176 lines; from Tether). Class doc `:35-42` (0.4.781): once a House day a
lethal fall is caught; it acts "out in the world, and in the House's halls and on its great staircase; never within a story".
`acts(p)` `:55-65` is the place gate (quoted in section 6). `own(p)` = the Tether personal record `:84`; `spentToday` `:86`
(`ClipDay == HouseCalendar.today`); `ready` `:88` (`acts && Keepsakes.carries(p, Tether.PLACE, "Clip") && !spentToday`); the
`LivingDamageEvent.Pre` handler `:92-97`; `save(p, below)` `:133-144` (writes `ClipDay`, and in the House sends the reader back
through `LabyrinthDoors.sendBack`); tick `:171-173`; caches cleared at logout / stop `:174-175`. Per reader; the "uses left" is
one a day, stored as a day stamp in the vignette's own personal record.

**B10. `SelfAddressedEnvelopeItem`** (`J/labyrinth/SelfAddressedEnvelopeItem.java`, 137 lines). Class doc `:24-30` (0.4.66):
"What the institute gives the reader whose letters came home ... Inside the House it returns its sender to the manor, once a
day, from any hall but never out of a room's story ... It works only for the reader it was addressed to." Which place "the
institute" is was not checked **[N]**. State
`"envelope_0466"` (`:34`); `forReader` `:37-40`; `ownedBy` `:41`; `use` `:44-55`; **`refusal(p)` `:59-69`** (the gate, quoted in
section 6, with a line of text for each reason it will not work); `recall` `:70-80` (writes `RecallDay`, `data.clearReturns`,
moves the reader to the manor); `day` `:81` (overworld day time / 24000); sealing in the reader's own world `:84-124`; `record` /
`save` `:126-127` (whole-state copy). Per reader.

**B11. Cards for emeralds outside the Whitefall vignette** (`J/labyrinth/PackOfCards.java`, 85 lines; `J/labyrinth/CardTables.java`,
502 lines). Class doc `:21-29` (0.4.797: a dealer at Lowry gives a signed pack to a reader who played; 0.4.798: "Let players
barter emeralds outside of the vignette"). The stake is custom data on the item (`emeralds(stack)` `:36-44`, `toggle` `:46`,
`signed` `:49-55`). **`inStory(p)` `:62-66`** refuses the emerald game in the OUTSIDE / BETWEEN dimensions and wherever any of the
four `current(p)` checks is non-null (`NOT_HERE`); `deal` `:69-72`. Pots are kept in `LabyrinthData` states `card_pots` /
`card_owed` and paid back at login (`J/labyrinth/CardTables.java:472-498`). `J/labyrinth/LowryCards.java:95`, `:118`, `:244`,
`:343` read the Until Evening personal record.

**B12. The cap** (from ELK_LOT's ending): section 4.F3.

**B13. Other item carry-overs seen only at their entry points:** `J/labyrinth/SnowGlobeItem.java:51`, `:74` (END_WORLD_CABIN
personal record); `J/labyrinth/ZampanoDrawers.java:73`, `:79`; `J/labyrinth/SourceMark.java:41`; `J/labyrinth/Scents.java`
(188 lines; class doc `:24-31`, 0.4.559: a story's item held out to a companion leads the dealing back toward that story);
`StateRoute.carriesReflector`, `MarshSupper.carriesClapper`, `GrowingThings.carriesSeed` lean the dealing
(`J/labyrinth/LabyrinthDealer.java:148`, `:150`).

**B14. A vignette item that works inside a different vignette:** `WorkPrint.unseen(p)` (`J/labyrinth/WorkPrint.java:471-476`,
"The costume's gift: while its wearer stands still, nothing that hunts by sight takes them for prey") is consulted by the Elk
Carcasses killer at `J/labyrinth/ElkHunt.java:487`. Whether other hunters consult it was not checked **[N]**.

### 4.C Things that follow the reader out

**C1. `GoatmanHaunt`** (`J/labyrinth/GoatmanHaunt.java`, 229 lines). Class doc `:30-35`. A reader whose night was counted wrong
is `Haunted` in their Goatman personal record.
- `haunted(d, id)` `:50` (= `GoatmanVignette.personal(d, id).getBoolean("Haunted")`, a whole-state copy); `haunt(p, skin, tells)`
  `:56-61`; `cure` `:63-66`; `taken` `:68`; `home` `:74`; `walkOut` `:82-87`; `walk` `:88`; `treeline` `:123`.
- Tick `:129-140`: every 20 ticks, for each online player, `if (hauntsHere(d, p)) haunt(p)`.
- **`hauntsHere` `:145-147`**: alive, not a spectator, haunted, `!GoatmanVignette.inside(p)`, not in a neighbour's world. So the
  haunting acts everywhere except the trailer itself: the reader's own world, the manor, the gray halls, **and other vignettes**.
- `haunt(p)` `:165-187`: eats one food a day (`:169-173`); a glimpse (`:175-177`, `glimpse` `:192`); a knock at a door, only in
  the overworld at night (`:180-185`). `vanish` `:220`. Transient `WALKS` `:43`, `FIGURES` `:45`.
- From the dawn: counted right and haunted -> `GoatmanHaunt.cure` and `walkOut(..., true)` (`J/labyrinth/GoatmanVignette.java:1188`),
  else `treeline` (`:1189`); counted wrong -> `GoatmanHaunt.haunt` and `walkOut(..., false)` (`:1191`).
- The dealer leans back to the trailer while haunted: `rememberedWeight` multiplies the trailer's weight by 24
  (`J/labyrinth/LabyrinthDealer.java:170`).
- Store: the Goatman state, `Players` -> uuid. Per reader. Offline: nothing happens.

**C2. The Mother of Strays' debt** (`J/labyrinth/MotherCollection.java`, 657 lines; `J/labyrinth/MotherOfStrays.java`).
- Store: its own `SavedData`, `the_oldest_house_mother`. Fields `:65-86`: `entries`, **`debts: Map<UUID claimant, UUID entry>`
  `:66`** (per reader), `inDen`, `usedVisit`, `rememberedPets`, `offeredPlayers`, `kindToHer`, `tookShelves`, and **one
  world-level `hungerTicks` `:76`** shared by every debtor. `get(server)` `:88-90`; `all()` `:238`; `debt(player)` `:240`;
  `anyDebt` `:254`; `corruption` `:256-261`; `advance` `:264-276`.
- Following: `MotherOfStrays.onServerTick` (`J/labyrinth/MotherOfStrays.java:753-808`) runs every 20 ticks. `activeDebt` is an
  online player in the House interior with a debt (`:760-761`). `owed = debt != null && !here && !salved && !banished` (`:776`);
  `follow(player, level, origin, owed)` (`:777`); a warning at hunger 3600 (`:778-781`); `brutalReclamation` at 4200 when she is
  within 5 blocks (`:783-785`), which takes the claimed item and does up to 6 damage, never the last health (`:810-845`).
  `follow` `:908-954`: one `MotherEntity` per debtor in a transient map, discarded when the reader is not owed, not in the
  interior, or a spectator and unwatched (`:917-923`).
- **Where she can stand**: `lurkSpot` `:992-1022` needs only `LabyrinthPlaces.placeAt(origin, feet) != null` (`:1000-1001`),
  any carved place of the interior, not only GRAY ones. So a debt follows a reader **into other vignettes** as well as down the
  halls. `inDen` `:1024-1028`.
- Other readers of a debt: Holloway's warning "what follows them" (`J/labyrinth/HollowayHalls.java:113`); the Mother's ambient
  hall visits are suppressed while anyone owes (`J/labyrinth/LabyrinthEncounters.java:76`; `eligible(place)` `:40-43`, `onArrive`
  `:55-93`); the letters about what was taken (`HouseCorrespondence.lost`, `J/house/HouseCorrespondence.java:204-208`, chain L and
  note P08); the dealer leans to her den when a rescue is needed (`J/labyrinth/LabyrinthDealer.java:168`, x96).

**C3. `BodyLoss` and `FaceLoss`.** `J/labyrinth/BodyLoss.java` (133 lines): class doc `:31-35` (the cabin's visitors took whole
hearts and the off-hand arm; "permanent: it survives death, every door and every login"); state `"cabin_body_0451"` `:38`;
`record(server, uuid)` `:47`. `J/labyrinth/FaceLoss.java` (55 lines): class doc `:17-22` (0.4.410: the Kept took the reader's
mouth; permanent; everyone sees it); state `"kept_face_0410"` `:25`; `record` `:30`. Per reader, entry shape. They apply
everywhere, other vignettes included.

**C4. `ContestTrades`** (`J/labyrinth/ContestTrades.java`, 154 lines). Class doc `:21-35` (0.4.191: "winning sometimes takes,
failing sometimes gives"). State `"contest_trades_0191"` (`:38`), one entry per reader (`record` / `save` `:50-51`).
- `UNWINDS = 3`, `UNWIND_CHANCE = 200` (`:40`). `caver(p)` = `WitnessAccount.has(TED_CAVER)` (`:58`).
- `breathe` `:61-67`: a little extra air for good, asked every fourth tick under water.
- **`laid(p, spool)` `:71-74` and `unwind` `:76-88`**: when the House's trail spool lays line (called from
  `J/labyrinth/NavigationAids.java:177`), a reader who finished Ted the Caver may find it unwound: `Unwound < UNWINDS` and
  `UnwoundDay != HouseCalendar.today` -> count + 1 and the day stored; the last one reads "as if something at the far end let
  go". **This is the existing pattern for "a bounded number of uses, at most one a House day, earned by a vignette, played out
  on a House tool".**
- **`hides(p)` `:95-99`** (the Elk Carcasses ending): sets `HideSmell`, "The smell of the hides has come out with you."
  `smells` `:100`; `smell` `:102-119` (every 20 ticks, **no place gate**; water sets `HideWashed`).
- `nausea` `:126`, `blackFrost` `:131`, `unsettle` `:143`, `startingHeat` `:147`; tick `:149-153`.

**C5. `ElkFollows`, `BlyFollows`** (followers that come home with the reader; `BlyFollows` is own-world only at
`J/labyrinth/BlyFollows.java:44`), `Aftermath`, `PellAftermath`, `VignetteThreads`, `VignetteYields`, `TraceRooms`, `TalkHistory`
(`J/labyrinth/TalkHistory.java:41`), `CoopAccounts`: known only from their class comments and call sites; bodies not read **[N]**.

### 4.D The House's people answering what the reader did

**D1. `HollowayHalls`** (`J/labyrinth/HollowayHalls.java`, 150 lines): **the model example.** Class doc `:16-25` (0.4.820).
- `step` `:34-60`. **Sight test `:38`**: `p.distanceToSqr(a) <= HOLLOWAY_SEES * HOLLOWAY_SEES && p.hasLineOfSight(a)`
  (`HOLLOWAY_SEES = 12`, `TOO_CLOSE = 4`, `J/labyrinth/HallWalkers.java:68`); the code's own comment (`:36`): "Who he has seen:
  anyone close enough who can see him and whom he can see." `if (sees && w.seen.add(uuid)) greet(...)` (`:39`). The `seen` set
  belongs to this one walk and is transient; once a reader is in it they stay in it for the walk, and the reader he watches is
  the nearest one in `seen`, **whether or not he can still see them** (`:40`). With nobody in `seen` he patrols the corridor's
  doors (`:41`, `:64-82`).
- `own = HollowayVignette.personal(data, watching.getUUID())` (`:44`). `Looted` -> he aims (`a.gesture(AIM)`) and leaves if the
  reader comes within `TOO_CLOSE` (`:45-47`). Empty hands counted -> `warn` (`:49-50`). Something in the hand -> "keep back" and
  he goes (`:52-54`). He backs out when done (`:58-59`).
- `greet` `:87-94`: `Looted` -> the thief line, and `if (own.getBoolean("Run") || own.getBoolean("Escaped")) bolt(a, p)` (`:91`);
  otherwise `Honest0505` picks the honest line over the hands line (`:93`).
- `warn` `:96-105` and `warnings` `:107-119`: the reader's own dealt doors that are dangerous (`:110`), the Mother's debt
  (`:113`), and the Truant's record (`HarmAt` / `Meetings`, `:114-116`).
- `who(data, p)` (`:62`) uses `LabyrinthDealer.metHolloway`.
- He only appears in gray corridors: `HallWalkers.onArrive` runs for `LabyrinthPacing.ordinary(place)` in the interior
  (`J/labyrinth/HallWalkers.java:134-144`), from depth `HOLLOWAY_FROM = LabyrinthPacing.DEEP_DEPTH` (`:62`). Class doc `:30-51`
  ("No Witness, no account, no ending"). `Who`, `Mode` `:56-57`; `CHANCE = 5, GAP = 1, LIFE = 2400` `:64`; `HANDS = 40` `:67`;
  transient `WALKS` per place `:71`; `truantTurn` `:172-179`; `wayOn` `:181-185`; `hidden` `:203-211` (the walker's own out-of-sight place to appear, never nearer than eight blocks;
  it is not about a reader hiding); `watched` `:212`; `readers(server, place)` `:213-217`.
- **What the vignette records** (`J/labyrinth/HollowayVignette.java`, 249 lines): `canDeal` `:43`; `HONEST_VISITS = 3` `:45`;
  `pursued` `:46`; `provoke` `:47-53`; `enter` `:55-75` (`Visits`++ `:63`; `Run = Looted && visit > LootVisit && !Escaped` `:64`;
  `Honest0505` `:68-69`); `looted` `:77-81` (`Looted`, `LootVisit`); **`depart` `:82-85` sets `Run = false`**; `finish` `:178-192`
  (`Escaped`, `Rewarded`, the shield and the wrong map, `WitnessAccount.resolve(p, HOLLOWAY, ...)` `:190`). World key `ActorDead`.
- Other House readers of the Holloway record: `J/house/HouseCorrespondence.java:158` (letter P03); the kitchen table,
  `J/labyrinth/KitchenVisitors.java:460` ("One of you has been in my barrel. I'll sit anyway."), `:516`, `:537` ("Not from
  you."); `J/labyrinth/LabyrinthDealer.java:162` (dealing weight); `J/labyrinth/VignetteGate.java:63-64` (the way out is locked
  while `Run && !Escaped`); `J/house/HouseExperience.java:102-103` (`traces`, which has no callers);
  `J/labyrinth/HouseHuman.java:67` (seen in a search, not read **[N]**).

**D2. The Truant** (`J/labyrinth/Truant.java`, 1003 lines; `J/labyrinth/TruantTexts.java`, 276 lines).
- Store: `"truant_0264"` (`:59`) -> `Readers` -> uuid; `state(s)` `:98`; **`record(s, id)` `:101`** (whole-state copy); writer
  `:102`. Record keys: `Meetings`, `MetIn`, `Help`, `Talked`, `Peeked`, `Harm` / `HarmAt`, `Shoved`, `Witnessed`, `Promise` /
  `Kept` / `Thanked`, `Told`, `Remarked` and others. `deepest` `:106`; `lastStory` `:108-110` (the newest entry of
  `data.recent(id)` that is a vignette and has a name in `StaircaseProse`).
- Reacting to key people: `open(p, a)` `:512-530`. Lines `:520-523` build the set `met` from `TruantTexts.PEOPLE.keySet()`, using
  `LabyrinthDealer.metHolloway` for `"holloway_camp"` and `data.visited(id).contains(k)` for the rest; then
  `TruantTexts.remark(mine, met, data.state(HollowayVignette.ID).getBoolean("ActorDead"), lastStory)`.
- `TruantTexts`: `heard(placeId)` `:71`; doc `:73-77` (0.4.800: "Truant should have special reactions to key npcs -- the mother,
  holloway, etc"); `Person(heard, follow, pages, remark, gone)` `:78`; `PEOPLE` `:79-121` = `holloway_camp`, `mother_of_strays`,
  `wheel`, `masque`; `remark` `:127-136` (once per person, kept in the reader's `Remarked` list; if Holloway is dead, the `gone`
  line).
- So his reactions key off **having been there** (`visited`), not off a deed. Other readers of his record: Holloway's warning
  (`J/labyrinth/HollowayHalls.java:114`), the kitchen table (`J/labyrinth/KitchenVisitors.java:516`), `HallWalkers.truantTurn`
  (`J/labyrinth/HallWalkers.java:174`).

**D3. `KitchenVisitors`** (`J/labyrinth/KitchenVisitors.java`, 604 lines; `FAMILIAR_KITCHEN` is GRAY). Class doc `:48-60`
(0.4.331; "Nothing here frightens anyone, and nothing is a story: no Witness, no account"). `movedOut(data, reader)` `:245`
(the Vacant Possession personal `Outcome`: a tenant who was not kept comes to the table); Holloway refuses a looter `:460`,
`:537`; `known` `:514-517`.

**D4. `StairCompany`** (`J/labyrinth/StairCompany.java`, 506 lines): figures on the great staircase. Class doc `:30-47`
(0.4.596, "Key NPCs haunt the player on their final exit"; private to the reader; nothing saved). `FIGURES` `:77-164` (the
cousin at `:161`: `chosen(... StairCompany::cousin, Story.GOATMAN)`); `lodger` `:170-173`; `ward` `:175`; `rowan` `:177`;
**`cousin` `:182-187`** reads `GoatmanVignette.personal(...)` for `EXTRA_FACE` (`"ExtraFace0655"`,
`J/labyrinth/GoatmanVignette.java:199`, saved at the dawn `:1177`), with a fallback chosen by UUID hash; `NOT_YET` `:193`;
`LEFT_OUT = EnumSet.of(Story.MOTHER)` `:195`; `NOBODY` `:197-199`; **`people(p)` `:202-207`**: only the people of stories the
reader has, in `WitnessAccount.inOrder`. Where: only on the finale's staircase (`:468`, `:477-479`). Per reader, computed from
records each time, nothing stored.

**D5. The Mother in the halls**: see C2 (`LabyrinthEncounters`).

### 4.E The House's rooms, papers, sounds and dealing answering

**E1. `HouseRemembers`** (`J/house/HouseRemembers.java`, 627 lines). Class doc `:64-84` (0.4.190): eight "experience" rooms
each leave one small change for the reader who finished them, **only in the manor**, shown by packets only, which "never
reaches their own world and never blocks a way". State `"house_remembers_0190"` (`:87`), one entry per reader (`record`
`:121-123`, `save` `:124-126`); transient `VIEWS` (`:97`).
- `present(p)` `:128-132` (`HouseExperience.inManor`); `days(p, own, story, today)` `:135-140` (gated on `WitnessAccount.has`;
  stores `Since_<story>`); tick `:142-144` (every tick, every online player); logout clears the view `:145`; `tickPlayer`
  `:147-181`, stories WALLPAPER, MODEL_HOME, WINCHESTER, CHILD_ROOM, PRESERVED_CAVE, MINIATURES, HILL_NURSERY, BACKSEAT
  (`:158-161`), saving only when something changed (`:180`). That is eight `WitnessAccount.has` record copies per tick for each
  reader in the manor.
- Two of them answer a hand: the Winchester door, a `RightClickBlock` handler `:311-319` that first looks the reader up in the
  transient `VIEWS` map and returns if there is nothing ("It opens onto plaster." **[E]**); the Hill House knocks, a
  `LeftClickBlock` handler `:513-517` with a state machine **[E]** `:477-511` (`HillDay`, `HillTries`, `HillAnswered`, `HillHint`).
- `AccountAfterwards.manor` writes these into the account (`J/labyrinth/AccountAfterwards.java:101-114`).

**E2. The correspondence letters** (`J/house/HouseCorrespondence.java`, 304 lines;
`R/correspondence/letters.json`). State `"house_correspondence_0431"` (`:26`); `record` `:46` (entry copy); `save` `:47`;
`crossed` `:49-53` (`Step`++); `bind` `:54-84` (called from `J/house/HouseMarginalia.java:77`); `remark` `:86-92`; `ate` `:94-101`;
`choose` `:102-128`; **`eligible` `:139-166`**; `returnedSafely` `:172-179` (gated on `WitnessAccount.has`, `:177`);
`retainedPhoto` `:192-203`; `lost` `:204-208`; `facts` `:209` onward.
- `letters.json` is a list of 108 notes: chains A to N of six each, and 24 unchained. The personal ones and what unlocks them
  (`eligible`): P01 "Care" (the `Care` record), P02 "Returning" (`ManorReturns >= 2`), **P03 "Taking"** ("You took something
  from Holloway's supplies...": `HollowayVignette.personal(...).getBoolean("Looted")`, `:158`), P04 leaving a trail (marks >= 2),
  P05 retreating (`SafeRetreat`), **P06 "Keeping a photograph"** (`NovelVignettes` personal `Photo`, not given away, still
  carried), P07 answering (`ReplySent`), **P08 "What was taken"** ("{possession} is still entered under your name...":
  `lost(p) != null`), and the Ledger chain L01 to L06 (`{possession}`, `{reader}`; needs `lost(p)`, `:153`). All are depth >= 6
  except L01 (0); surface ROOM.
- So three vignette facts reach the letters: looting Holloway, keeping the photograph, and what the Mother took.

**E3. `DoorSounds`** (`J/labyrinth/DoorSounds.java`, 292 lines). Class doc `:30-39`; `Carry` `:48` onward; `Source` `:101` (a
functional interface `(server, data, listener, base) -> Through`); `SOURCES` `:102-117`, an `EnumMap<LabyrinthPlace, Source>`
with VACANT_POSSESSION, LAST_SWIMMER, FAMILIAR_KITCHEN, **MASQUE `:108`** (`ClockStopped0506 ? null : CLOCK`), HARRIGAN `:110`,
**GHOSTS_SET `:112`** (`Completed ? EMPTY : VOICES`), THREE_FINGERS `:115`, SEANCE `:116`; `heard` `:119`. What a reader hears
through a shut door of a vignette depends on what **that listener** did in it. Per listener, read from the records on demand.

**E4. Dealing weights** (`J/labyrinth/LabyrinthDealer.java`): `dealWeight` `:143-152` (`:146` the House read HOME / RUNAWAY
doubles outside places; `:148`, `:150` carried items); `begunWeight` `:153-165` (`:158` a literary scene with `Visit > 0 &&
!Completed`; `:162` Holloway `Looted`); `rememberedWeight` `:167-176` (`:168` the Mother's den when a rescue is needed, x96;
`:170` the trailer while haunted, x24; `:175` `HouseExperience.weight`); `finaleOffered` `:539-542`; `HOLLOWAY_LEAD = 4` `:545`;
`hollowayOwed` `:556-559`. What a reader did changes which door they are dealt next.

**E5. Unlocks.**
- **The space parkour map after Tether**: `J/labyrinth/Starward.java` (267 lines), class doc `:37-46` (0.4.812, "a space parkour
  map that becomes available to the player after completing tether"). **`dealable(d, reader)` `:62`** =
  `LiteraryVignettes.personal(d, reader, TETHER).getBoolean("Completed")`, checked in `LiteraryVignettes.canDeal`
  (`J/labyrinth/LiteraryVignettes.java:151`). `own` / `save` `:64-65`; a shared score board stored under the pseudo-UUID
  `BOARD = new UUID(0L, 274L)` (`:55`, `:114-131`); `forget` at logout `:137-140`. This is vignette -> vignette, through the
  dealer.
- **`SpeakUp`** (`J/labyrinth/SpeakUp.java`, 279 lines; class doc `:32-37`, 0.4.327): a GRAY room where the reader's first
  spoken reply is given; "until they do, a reader who has been through the quiet rooms is not dealt a scene that asks them to
  speak". State `"speak_up_0327"` `:42`; `record` `:63`. The nearest existing thing to a per-reader capability flag, and it
  runs House -> vignette.
- **`TallGrass.dealable`** (`J/labyrinth/TallGrass.java:511-514`): Tall Grass is dealt only to a reader who has crossed the
  House's yard. Also House -> vignette.

**E6. `VignetteGate`** (`J/labyrinth/VignetteGate.java`, 95 lines): `begin` `:20`; `failed` `:29-35`; `failedVisit` `:49`;
`sentBack` `:51-56`; `stepped` `:57`; `exitLocked` `:59-65`; `departed` `:70-81`; respawn clears `:82`; tick `:83-93`.

**E7. `HouseExperience`** (`J/house/HouseExperience.java`, 151 lines). `ID = "house_experience_0427"` `:29`; `record` / `save`
(whole-state) `:31-32`; `inManor(p, pos)` `:33-36`; `arrived(p, place)` `:58-76`; **`returned(p)` `:77-87`**: counts `Returns`,
`LastReturn`, and for an unfinished vignette `Retreats[id]` and `LastRetreat` (`:82-85`); `weight` `:88-94`; `traces(p)` `:95-108`
(Holloway `Looted`, Witness MOTHER, the photograph), which **has no caller in `src/main/java`**.

### 4.F Things set down for the reader in a later hall

**F1. `BikeNightHalls`** (`J/labyrinth/BikeNightHalls.java`, 100 lines): **the closest existing analogue of "one thing, once, in
a later gray hall, for the reader who earned it".** `WAIT = 3, FROM = 6, TO = 16, ASIDE = 5` (`:29`). `arrived(p, place, entry)`
`:34-47`:

```java
var d=LabyrinthData.get(p.server);var own=LiteraryVignettes.personal(d,p.getUUID(),BikeNight.PLACE);
if(!own.getBoolean("Out")||own.getBoolean("ChainedSeen")||make(own)==null)return;
int crossed=own.getInt("OutCrossings")+1;own.putInt("OutCrossings",crossed);LiteraryVignettes.save(d,p.getUUID(),BikeNight.PLACE,own);
if(crossed<WAIT||place.kind()!=LabyrinthPlace.Kind.GRAY)return;
```

It then discards any earlier unseen bike of this owner, finds a `spot` (`:56-76`), and spawns a `ChainedBike` bound to the
reader (`bike.owner(uuid)`). `seen` `:87-93` sets `ChainedSeen` once; `hand` `:95-99`. It is the last hook in
`LabyrinthDoors.scenesArrived` (`J/labyrinth/LabyrinthDoors.java:425`). Store: the Bike Night personal record. Per reader.

**F2. `PellPages`**: see A6.

**F3. The cap in the fields** (`J/labyrinth/TallGrass.java`): transient `CAPS`, a `Set<UUID>` (`:486`); `carriesCap(UUID)` `:488`;
refreshed every 20 ticks from the inventories (`:489-492`; any cap item, the owner is not checked); `FIELDS_WITH_A_WAY` `:494`
(YARD_STORM_FIELD, YARD_WINDBREAK, SPHINX_FIELD are GRAY; MARSH_SUPPER and STATE_ROUTE are vignettes); `arrived` `:496-507` (once
per place, `CapTrue_<place>` in the Tall Grass personal record). `CAPS` is the existing model of a per-reader fact cached for
cheap asks on a tick.

**F4. `SolitaryHand`** (`J/house/SolitaryHand.java`, 44 lines): the House's own version of "owed until read, one ordinary hall
at a time". `CERTAIN = 4`; `owed` `:21-25`; `due` `:27`; `arrived` `:32-40` (keys `SolitaryWaited`, `SolitaryDue`, `Step`,
`SolitaryPlace` in the `HouseCorrespondence` record); a deterministic `roll(uuid, step)` `:41-43`. Not vignette-derived; useful
as the model for placing something with a rising chance and no stored random state.

### 4.G Asked about, but not carrying vignette state

**G1. Food going off inside the House** (`J/house/FoodGoesOff.java`, 150 lines). Class doc `:31-46` (0.4.818): food from
anywhere but the House keeps `LIFE = 24000` ticks once it is inside the House; the mod's own food is left alone. The state is on
the item (`goes_off_at`, `keeps_for`, `was`, `:51`). `tick` `:85-91`; the gate is `HouseDimensions.isHouseDimension(...)` (`:89`),
which is true inside vignettes too. No vignette state is read. See H2.

**G2. `DomesticGlimpses`** (`J/labyrinth/DomesticGlimpses.java`, 148 lines). Class doc `:28-37` (0.4.199): an unseen occupant in
a household fragment of an ordinary hall, private to one reader; "Nothing is said, given or counted". State on
`p.getPersistentData()` under `DomesticGlimpse199` (`:40`, `:49`); `CHANCE = 8` (`:42`). It uses the `DomesticLives` homes
(`"domestic_lives_0128"`, `J/labyrinth/DomesticLives.java:19`). Not vignette-derived.

**G3. Hallway notes** (`J/house/HallNotes.java`, 48 lines): 0.4.790; loads `R/correspondence/hall_notes.json` (23 `HN_` notes:
six stories in 16 papers, and The Solitary Hand's 7 pages). Authored text; no reader or vignette state. The same holds for
`HouseNotes`, `RoomNotes`, `QuietNotes`, `StaircaseNotes`, `CorrespondenceTexts` (its own comment: "No player state lives here"),
`NovelCorrespondence`, `HouseMarginalia`: a search of those files for `WitnessAccount`, `personal(`, `Truant`, `Mother`,
`HouseRead` found nothing.

**G4. `DoorBleed` / `LabyrinthDoorLeaks`** (`J/labyrinth/DoorBleed.java`, 239 lines; `J/labyrinth/LabyrinthDoorLeaks.java`,
89 lines): 0.4.576, "What one room lets out under its shut door into the hall". Fixed specifications per place (light, a strip
under the door, air, sound), shown to each reader for their own dealt doors. It is the room showing through before the reader
goes in; it carries no reader state. (`DoorSounds`, E3, is the part of this that does depend on the listener.)

**G5. The Domestic hand mechanics** (`DomesticChairs`, `DomesticSearch`, `DomesticDuct`) keep their state in the world-level
`"domestic_lives_0128"` state, read with a whole-state `data.state(DomesticLives.STATE)` on each use
(`J/labyrinth/DomesticChairs.java:50`, `J/labyrinth/DomesticDuct.java:30`, `:66`, `J/labyrinth/DomesticSearch.java:66`). They read
no vignette record. They are another map's subject; noted here only because they are not a model for a per-reader registry.

### 4.H Flows that already run the other way ("in")

The owner's rule is "Things can bleed out, but never in". These existing flows run into vignettes. They are listed so the
design can decide about them; none was changed.

**H1. The House's read of the reader** (`J/labyrinth/HouseRead.java`, 94 lines; the `HouseRead*` classes are in `J/labyrinth/`
and `J/client/`; there is no `J/house/HouseRead*.java`). State `"house_read"` (`:14`), one entry per reader (`record` `:30`).
`category` `:31-36`; `value` `:39`; `hair` `:40-42`; **`drawnTo(reader)` `:44-46`** (only when settled, else `""`); `address`
`:48-52`; `older` `:54`; `enabled` `:56`; `signal` `:62-67`; `seen` / `see` / `first` / `flag` `:86-92`. It is gathered in the
seven quiet rooms (Kind.INTERLUDE) and **consumed mostly inside vignettes**, to cast and tailor them: 39 non-test files call
`HouseRead.(drawnTo|value|category|hair|address|older|seen)(`. The five `drawnTo(` call sites:
`J/labyrinth/LakeHousePartner.java:33`, `J/labyrinth/LodgingSelf.java:36`, `J/labyrinth/LongerRowan.java:64`,
`J/labyrinth/PeopleLights.java:842`, `J/labyrinth/PlaceForYou.java:290`. House-side consumers include `HouseBodies`,
`StaircaseAccount`, `HouseReadProse`, `LabyrinthDealer` (`:146`), `SpeakUp`. This is who the reader is, not what they can do; it
is not a mechanic.

**H2. House mechanics that also run inside vignettes:** `FoodGoesOff` (G1, `J/house/FoodGoesOff.java:89`); the House's chalk and
trail (`NavigationAids.allowed(player)` is only `alive && !spectator`, `J/labyrinth/NavigationAids.java:37-39`; `layTrail`
`:153-179`).

**H3. Vignette-earned effects that also act inside other vignettes** (vignette -> vignette): the chalk stub
(`J/labyrinth/Keepsakes.java:460-464`); the tally counter (`J/labyrinth/TallyCounterItem.java:71`, `:121`); the elk tooth and
several other keepsakes with no place gate; the hunter's tag (`J/labyrinth/Artifacts.java:216-218`); the hide smell
(`J/labyrinth/ContestTrades.java:102-119`); the Goatman haunting (`J/labyrinth/GoatmanHaunt.java:145-147`); the Mother's follower
(`J/labyrinth/MotherOfStrays.java:1000-1001`); the cap's way in MARSH_SUPPER and STATE_ROUTE (`J/labyrinth/TallGrass.java:494`);
the costume's stillness in Elk Carcasses (`J/labyrinth/ElkHunt.java:487`); `BodyLoss` and `FaceLoss` everywhere.

## 5. At a glance

"Mechanic" = it changes what the reader can do or what happens to them. "Text" = it only changes words, sounds or looks.

| Thing | Earned in | Shows up in | Store | Per reader | Place gate | Kind |
|---|---|---|---|---|---|---|
| Witness account | every storied vignette | the book, anywhere | `witness_0410` entry | yes | none | text |
| Account coda / staircase account | records | the book; the great staircase | side stores | yes | none / finale | text |
| Miniature cards | other vignettes | the MINIATURES vignette | records | yes | that vignette | text |
| Zampano's leaves | Zampano (source not checked) | ordinary halls: ash at the door back | item + `keepsakes_0198` | yes, carried | interior + `ordinary(place)` | mechanic (a way-finder) |
| Tilly's cane tip | Pell House | ordinary halls: taps at the onward door | item | yes, carried | ordinary hall | mechanic (a way-finder) |
| The bulb | Elk Fan | manor / own world | item | yes, carried | refuses in literary scenes | mechanic |
| The children's chalk | Feet Up | any House dimension | item + `keepsakes_0198` | yes, carried | `isHouseDimension` (loose) | mechanic |
| Hunter's tag | Elk Carcasses | anywhere | item + `artifacts_0199` | yes, carried | none (loose) | mechanic |
| The Drawing | He Did It | hall doors stay open behind, 1 day in 4 | `he_did_it_drawings_0819` | yes | the shut-behind block | mechanic |
| Bed by Eight | He Did It | the GRAY Light Sink | item + `artifacts_0199` | yes, carried | `Kind.GRAY` | mechanic |
| Tally counter | Goatman | any House dimension | item | yes, carried | `isHouseDimension` (loose) | mechanic |
| Tether clip | Tether | halls, great staircase, own world | item + Tether record `ClipDay` | yes | `TetherClip.acts` (strict) | mechanic, 1 a House day |
| Self-addressed envelope | "the institute" (place not checked) | halls: back to the manor | item + `envelope_0466` | yes | `refusal` (strict) | mechanic, 1 a day |
| Walt's letter / quarter | Until Evening | the manor porch mailbox | item + `lowry_post` | yes | the mailbox block | mechanic |
| Pack of cards (emeralds) | Until Evening | outside any story | item; `card_pots`, `card_owed` | by seat UUID | `PackOfCards.inStory` (strict) | mechanic |
| The cap | Elk Lot | three GRAY fields (and two vignettes) | item; `CapTrue_<place>` | cache by UUID | field list | mechanic |
| Unwound spool | Ted the Caver | the House's trail spool, 3 times ever | `contest_trades_0191` | yes | where the trail is laid | mechanic, bounded |
| Hide smell | Elk Carcasses | anywhere until washed | `contest_trades_0191` | yes | none (loose) | mechanic (minor) |
| Goatman haunting | Goatman (counted wrong) | everywhere but the trailer | Goatman `Players` | yes | `hauntsHere` (loose) | mechanic |
| Mother's debt | Mother's den | the interior, any carved place | `the_oldest_house_mother` | debts yes; hunger world | interior (loose) | mechanic |
| Body / face loss | the cabin; the Kept | everywhere | `cabin_body_0451`, `kept_face_0410` | yes | none | mechanic |
| Holloway in the halls | Holloway's camp | gray corridors, deep | Holloway `Players` | yes | `ordinary(place)` | mechanic + text |
| Truant's remarks | four key places visited | wherever he talks | `truant_0264`, `visited` | yes | his own places / corridors | text |
| Kitchen table visitors | several vignettes | FAMILIAR_KITCHEN (GRAY) | records | yes | that room | text |
| Stair company | the reader's stories | the great staircase | records, nothing saved | yes | finale staircase | text / presence |
| House remembers | eight experience rooms | the manor only | `house_remembers_0190` | yes | `inManor` | looks; two answer a hand |
| Letters | Holloway loot, photograph, Mother's taking | notes in rooms, depth >= 6 | `house_correspondence_0431` | yes | where notes bind | text |
| Door sounds | Masque, Ghosts Set, ... | at that vignette's shut door, in the hall | records | per listener | the door | sound |
| Dealing weights | several | which door comes next | records | yes | the dealer | mechanic (hidden) |
| Starward | Tether completed | dealt as a new vignette | Tether record `Completed` | yes | the dealer | unlock |
| Chained bike | Bike Night (`Out`) | one later GRAY hall, once | Bike Night record | yes | `Kind.GRAY` | a thing set down |
| Pell's false pages | Pell entries | the next ordinary hall | (not read) | (not read) | `isGray()` | a thing set down |

## 6. The place gates in use, and which one to copy

There is no single "is this reader in the House proper" predicate. Each effect wrote its own, and they disagree.

| Predicate | Where | True in |
|---|---|---|
| `HouseDimensions.isHouseDimension(dim)` | `J/house/HouseDimensions.java:39-41` | INTERIOR, OUTSIDE, BETWEEN: halls **and vignettes** |
| `HouseDimensions.ownWorld(level)` | `J/house/HouseDimensions.java:47-49` | the reader's own world, not the House |
| `HouseExperience.inManor(p, pos)` | `J/house/HouseExperience.java:33-36` | the manor |
| `Artifacts.inManor(p)` | `J/labyrinth/Artifacts.java:301-304` | the manor (interior and `HouseLayout.isInsideDomesticVolume`) |
| `LabyrinthPacing.ordinary(place)` / `quiet` / `calm` | `J/labyrinth/LabyrinthPacing.java:23-29`, `:30-32`, `:34-36` | ordinary gray halls; quiet rooms |
| `place.isGray()` / `place.kind() == Kind.GRAY` | `J/labyrinth/LabyrinthPlace.java:1001-1003` | all 153 GRAY places (halls, puzzle rooms, hazard rooms, the kitchen, the fields) |
| `place.isVignette()` | `J/labyrinth/LabyrinthPlace.java:910-912` | the 111 vignettes |
| `LabyrinthPlaces.placeAt(origin, pos)` | used throughout | which carved place a position is in |
| `LiteraryVignettes.current(p)`, `NovelVignettes.current(p)`, `HotelVignette.current(p)`, `ClassicsVignettes.current(p)` | e.g. `J/labyrinth/LiteraryVignettes.java:102-106` | the scene the reader is in, by family |
| `LiteraryCopies.placeAt(server, pos)` | used by the two strict gates | a per-reader copy of a scene |
| `Wedges.holdsIn(place)` | `J/labyrinth/Wedges.java:77-79` | `!isVignette && !SceneInstances.copyable && (ordinary || quiet || PuzzleRooms.is || FAMILIAR_KITCHEN)` |
| `PackOfCards.inStory(p)` | `J/labyrinth/PackOfCards.java:62-66` | OUTSIDE / BETWEEN, or any `current(p)` |
| `FinaleProgress.committed(phase)` | `J/labyrinth/FinaleProgress.java:35` | the finale has taken the reader |
| `FinaleArchitecture.contains(origin, pos)` | e.g. `J/labyrinth/StairCompany.java:477` | the finale's structure, the great staircase included |

The two complete "halls yes, stories never" gates already written:

`TetherClip.acts` (`J/labyrinth/TetherClip.java:55-65`):

```java
public static boolean acts(ServerPlayer p){
    if(!p.isAlive()||p.isSpectator()||p.isCreative())return false;
    var dimension=p.level().dimension();
    if(!HouseDimensions.isHouseDimension(dimension))return true;
    if(!dimension.equals(HouseDimensions.INTERIOR))return false;
    if(LiteraryVignettes.current(p)!=null||NovelVignettes.current(p)!=null||HotelVignette.current(p)!=null||ClassicsVignettes.current(p)!=null)return false;
    if(LiteraryCopies.placeAt(p.server,p.blockPosition())!=null)return false;
    var origin=HouseSavedData.get(p.server).houseOrigin();var place=origin==null?null:LabyrinthPlaces.placeAt(origin,p.blockPosition());
    if(place!=null&&place.isVignette()||catchesFalls(place))return false;
    return !FinaleProgress.committed(FinaleProgress.phase(p.server,p.getUUID()));
}
```

`SelfAddressedEnvelopeItem.refusal` (`J/labyrinth/SelfAddressedEnvelopeItem.java:59-69`), which returns the line to show the
reader, or `null` when it may be used:

```java
static String refusal(ServerPlayer p){
    if(p.gameMode.getGameModeForPlayer()==GameType.SPECTATOR||!p.isAlive())return "Nothing happens.";
    var origin=HouseSavedData.get(p.server).houseOrigin();
    if(origin==null||!p.level().dimension().equals(HouseDimensions.INTERIOR))return "There is no return address here.";
    if(FinaleProgress.committed(FinaleProgress.phase(p.server,p.getUUID()))||FinaleArchitecture.contains(origin,p.blockPosition()))return "The envelope will not go anywhere from here.";
    if(LabyrinthDoors.isBusy(p)||LiteraryVignettes.retreatLocked(p)||StaircaseLeaks.active(p))return "Not now.";
    var place=LabyrinthPlaces.placeAt(origin,p.blockPosition());
    if(place!=null&&place.isVignette()||LiteraryCopies.placeAt(p.server,p.blockPosition())!=null||NovelVignettes.current(p)!=null)return "Not from inside a room. Find a hall.";
    var own=record(p);if(own.contains("RecallDay")&&own.getLong("RecallDay")>=day(p))return "It has already come back once today.";
    return null;
}
```

And for anything that acts on a House door, `Wedges` (`J/labyrinth/Wedges.java`, 244 lines; class doc `:36-53`) already says
which doors count: the wedge goes "only into the door a reader came in by, from inside an ordinary hall, a quiet room or a
puzzle room (never a story, and never a room copied for each reader)". `holdsIn(place)` `:77-79`; `takes(p, l, lower)` `:96-99`
(the door is `place.entryDoorId()` of the room the reader stands in); the right-click handler `click` `:82-94`, which tests the
dimension and the block before it touches any data; `wedge` `:101-123`; `lift` `:125-131`; `knockLoose` `:133`; `blocks`
`:165-169`; `held` `:171-177`. Its state `"wedges_0231"` (`:58`) is keyed by door (`dimension|pos`, `:60`), with `Owner`, `House`,
`Door`, `Place`, `Deal`, `From`.

## 7. The two approved examples, as the code stands

### 7.1 "Held the trailer door shut" (Goatman)

**The deed** (`J/labyrinth/GoatmanStalking.java:359-392`):

```java
/** How many blows a reader took on their shoulder, in their cohort entry and, after the morning, in their own record. */
public static final String HELD="HeldDoor0824";                                   // :362
static boolean bracing(ServerPlayer p,BlockPos b,CompoundTag r){                  // :363-371
    if(r.getInt("Phase")!=GoatmanVignette.VIGIL||!p.isAlive()||p.isSpectator()||p.isSleeping()
            ||!p.isShiftKeyDown()||!p.getMainHandItem().isEmpty())return false;
    var local=p.position().subtract(b.getX(),b.getY(),b.getZ());
    if(!GoatmanWoods.indoors(local)||Math.abs(local.x-.5)>.9||local.z<GoatmanWoods.DOOR.getZ()-1.6
            ||Math.abs(local.y-GoatmanWoods.DOOR.getY())>.75||p.getLookAngle().z<.55)return false;
    var own=r.getCompound("Cohort").getCompound(p.getStringUUID());
    return own.getBoolean("Active")&&!own.getBoolean("Failed")&&!own.getBoolean("BedsideEnded131");
}
```

So the gesture is: during the vigil, crouching, main hand empty, indoors, at the door, facing it. In `impact` (`:372-392`), for a
blow on the shut door with force above 1, every reader who is bracing gets `own.putInt(HELD, own.getInt(HELD) + 1)` in their
**cohort** entry (`:380-388`, the increment at `:385`), and the shock is one less (`:389`).

**When it reaches the reader's own record** (`J/labyrinth/GoatmanVignette.java`, `dawn` `:1163-1203`): for each reader who is
online, enrolled, `Active` and not `Failed`: `whole = Vigil >= vigilTicks && !Interrupted` (`:1171`); only if the count was right
and the night whole: `personal.putBoolean("Finished", true)` (`:1174`),
**`personal.putInt(GoatmanStalking.HELD, own.getInt(GoatmanStalking.HELD))` (`:1175`)**, `EXTRA_FACE` (`:1177`), other facts
(`:1179-1184`), the tally counter (`:1185`), `savePersonal` (`:1186`), and then
`WitnessAccount.resolve(p, Story.GOATMAN, "counted_right")` (`:1187`). The personal record is saved before the account is
resolved, so a hook at the ending can read it.

**Consequences for the plan:**
- The reader's own record has `HeldDoor0824 > 0` only for a reader who braced at least one blow **and** finished that same night
  right and whole. A reader who held the door and then failed, was carried off (`carriedOff` `:1227`), was offline at dawn, or
  counted wrong gets nothing: the count stays in the cohort, and the cohort is replaced by `cohort = new CompoundTag()` when the
  next evening starts (`:284-285`).
- The value is a count of blows, not a flag.
- A reader who finished right can never be dealt the trailer again (`canDeal` `:205`), so the grant is naturally once ever. A
  reader who counted wrong is haunted and leaned back to the trailer by the dealer (x24,
  `J/labyrinth/LabyrinthDealer.java:170`), and a later right night cures them (`:1188`) and would copy that night's count. What
  bars or allows a second night after a `Failed` or `Respawn` was not traced **[N]**.
- **No House code reads `HeldDoor0824` today.** Its only uses: `J/labyrinth/GoatmanStalking.java:362`, `:385`;
  `J/labyrinth/GoatmanVignette.java:1138` (the account sentence), `:1175` (the dawn copy);
  `src/main/java/io/github/knaitoe/theoldesthouse/gametest/GoatmanTests.java:1218-1222`.
- Reading it means `GoatmanVignette.personal`, a whole-state copy. Do that once, at grant time, not on a click or a tick.

**Where a held hall door would be asked about** (candidates; which threat the door is held against is a design decision this
research does not answer):
- The shut-behind block, `J/labyrinth/LabyrinthDoors.java:558-567`:

```java
INSIDE.add(id);
VignetteGate.stepped(player,place);
if (into >= SHUT_BEHIND && !entry.lower.equals(SHUT_FOR.get(id))
        && !othersAtDoor(player.serverLevel(), entry.lower, player) && !Wedges.at(player.serverLevel(), entry.lower)) {
    SHUT_FOR.put(id, entry.lower);
    // 0.4.819: now and then, for a reader whose drawing from He Did It hangs at home, it is held open instead.
    if (!TheDrawing.holdsOpen(player, entry.lower)) setDoorOpen(player.serverLevel(), entry.lower, false, player);
}
```

- The other places a wedge is consulted: `J/labyrinth/LabyrinthDoors.java:431` (`Wedges.way`), `:449`, `:664`, `:909`, `:1092`
  (`Wedges.knockLoose`); `J/labyrinth/TraceRooms.java:280`.
- The fire-door hall, where a shut and unwedged door already holds "what comes" for `HOLD` ticks before it bangs open
  (`J/labyrinth/FireDoors.java:24-38`, `held(room, reader)` `:60`, `use` `:137`, `tick` `:227`). Its state is the hazard room's
  tag, shared by everyone in the hall.
- The hall walkers: Holloway goes from door to door (`J/labyrinth/HollowayHalls.java:64-82`); the Truant "stands by the door"
  or "stands in that doorway" (`J/labyrinth/HallWalkers.java:30-51`).
- The Mother's follower (`J/labyrinth/MotherOfStrays.java:908-954`).
- The gesture already exists in the vignette (crouch, empty main hand, at the door, facing it): the House mechanic can test the
  same things.

### 7.2 "Hid under the hides" (Elk Carcasses)

**The deed** (`J/labyrinth/ElkHunt.java`, 804 lines). Class doc `:18-31`: "A reader who lies still in the hollow under the
carcasses brings him into the cave; he passes the gap twice, crouches at the pile, and leaves... Only a reader who held still
and watched his boots go by, then reached the crew's gate, has the account the ending ledger takes."
- `hidden(p, b)` `:208-210`: `ElkCarcassMap.inHollow(rel(p, b)) && p.getPose() == Pose.SWIMMING`. `crawl` `:213` (the reader gets
  down by crouching in front of the pile and stays down beneath it).
- The killer does not see a reader who is `WorkPrint.unseen(p) || hidden(p, b) || ... CarcassHunt.concealed(p, b)` (`:487`;
  `J/labyrinth/CarcassHunt.java:29`).
- Counters and facts in the reader's `"literary_0436_elk_carcasses"` record: `ElkHidden` (`:533-537`), `ElkFound` (`:513`, `:531`,
  `:753`), `BootsSeen` (`:771`), `PassedSearch` (`:787`), then `Ready`, `Outcome`, `Completed`.
- **There is one ending**: `LiteraryVignettes.ready(p, PLACE, own, "held_still_beneath_the_hides_and_left_by_service_path")` at
  `:194` (a co-op peer) and `:289` (the lead), each needing `PassedSearch && BootsSeen` and the reader near the ending. A peer
  gets those two flags only while `hidden(peer, b) && !moving` and having watched him pass (`:186-191`). So every reader whose
  account has ELK_CARCASSES did hide under the hides, in company or alone. The ask is `WitnessAccount.has(data, uuid, Story.ELK_CARCASSES)`, an entry copy.
- The account text (`J/labyrinth/LiteraryTexts.java:131`): "I held still beneath the hides. His boots passed the opening twice
  and did not slow...".

**What already comes out of it:** the hide smell (`ContestTrades.hides`, `J/labyrinth/ContestTrades.java:95-99`, called from
`finishReward`); the hunter's tag (`Artifacts.Kind.TAG`, `J/labyrinth/Artifacts.java:92`, "Cut from the hide that hid you");
the account coda (`J/labyrinth/AccountAfterwards.java:27`, `:92-95`); a line in `J/labyrinth/PellTexts.java:780` ("I lay under the
hides and let them find the other one."); a flavour line in `J/labyrinth/MiniatureNotes.java:165`.

**Where "hidden from Holloway" would be asked**: `J/labyrinth/HollowayHalls.java:38-40`, before `w.seen.add(uuid)`:

```java
for(var p:readers){boolean sees=p.distanceToSqr(a)<=HallWalkers.HOLLOWAY_SEES*HallWalkers.HOLLOWAY_SEES&&p.hasLineOfSight(a);
    if(sees&&w.seen.add(p.getUUID()))greet(a,w,p,data);
    if(w.seen.contains(p.getUUID())&&(watching==null||p.distanceToSqr(a)<watching.distanceToSqr(a)))watching=p;}
```

- `seen` is a set of UUIDs, so "hidden" is naturally per reader even though "Everyone in the corridor sees the same man"
  (`J/labyrinth/HallWalkers.java:30-51`).
- A reader hidden before he sees them never enters `seen` and he keeps patrolling. A reader who hides **after** he has seen them
  is still in `seen` and is still the one he watches (`:40`); the design has to say whether hiding then works, because the code
  as it stands would need a second change there.
- Holloway in the halls is not a chase. He checks doors, aims at a thief, and puts a bolt in the wall. What hiding from him is
  for (not being aimed at as a thief? not being counted?) is a design decision.
- Placing "one hall table" for one reader: the existing pattern is `BikeNightHalls.arrived` (4.F1), hooked last in
  `LabyrinthDoors.scenesArrived` (`J/labyrinth/LabyrinthDoors.java:397-426`, the hook at `:425`): count crossings, GRAY places
  only, find a spot, bind the thing to its owner, mark it seen once.

## 8. Proposal: the home for a small registry of earned House abilities

Reader UUID -> ability id -> uses left, plus where and when each was spent.

### 8.1 The class to model it on

**`ContestTrades`** (`J/labyrinth/ContestTrades.java`). It is already "what a vignette left on the reader, kept in a small
per-reader record, used up in the House": one `STATE` constant (`:38`), `record(p)` / `save(p, own)` over `stateEntry` /
`setStateEntry` (`:50-51`), a bounded counter with a House-day stamp (`unwind`, `:76-88`: `Unwound < UNWINDS`, `UnwoundDay !=
HouseCalendar.today`), a line to the reader on the last use, and a coda in the account (`J/labyrinth/AccountAfterwards.java:20-37`).

Borrow four things from its neighbours:

| What | From | Where |
|---|---|---|
| the once-ever grant, keyed to an ending and its outcome | `Artifacts.ended` / `earned` / `give` / `given` | `J/labyrinth/Artifacts.java:132-152`, called from `J/labyrinth/WitnessAccount.java:279` |
| the House-only gate, with a reason to show | `TetherClip.acts`, `SelfAddressedEnvelopeItem.refusal`, and for doors `Wedges.holdsIn` / `takes` | `J/labyrinth/TetherClip.java:55-65`; `J/labyrinth/SelfAddressedEnvelopeItem.java:59-69`; `J/labyrinth/Wedges.java:77-79`, `:96-99` |
| the per-reader cache for asks on a tick | `TallGrass.CAPS`, `TetherClip.STOOD`, `HouseRemembers.VIEWS` | `J/labyrinth/TallGrass.java:486-492`; `J/labyrinth/TetherClip.java:49`, `:174-175`; `J/house/HouseRemembers.java:97`, `:145` |
| undoing a world effect whose owner is away | `Wedges.held` | `J/labyrinth/Wedges.java:171-177` |

A new `final` class in `J/labyrinth/` (working name `HouseAbilities`), annotated `@EventBusSubscriber` like its neighbours.

### 8.2 The store

`LabyrinthData.stateEntry("house_abilities_<version>", uuid.toString())`, written with `setStateEntry`
(`J/labyrinth/LabyrinthData.java:561-563`, `:587-593`). One small compound per reader:

```
{
  "<abilityId>": {
      "Uses":    int,       // uses left
      "Granted": int,       // how many were ever granted, so a grant is idempotent
      "From":    "<placeId of the vignette>",
      "Earned":  long,      // HouseCalendar.today(server) at the grant
      "Spent":   [ { "Place": "<placeId>", "Dim": "<dimension id>", "Pos": long, "Day": long, "Tick": long }, ... ]   // capped
  },
  "Held": "held_door,hid_under"   // optional: ids with Uses > 0, for stateEntryString
}
```

Why this store:
- Every per-reader side store of this kind in the codebase uses it (section 3.2 (a)); it is saved with the world; it is
  reachable by UUID when the reader is offline; `setStateEntry` drops an empty record by itself.
- Not a second `SavedData` like `MotherCollection`: that exists because the Mother has her own world state; a registry does not.
- Not on the player (`p.getPersistentData()` or an attachment): the codebase uses that only for visit-scoped state
  (`DomesticGlimpses`, the hall walkers' `SINCE`), and it cannot be read or granted while the reader is away.
- Not inside each vignette's own record (as `TetherClip` keeps `ClipDay` in the Tether record): the Goatman record is a
  whole-state copy, each ability would grow its own gate (section 6 shows where that leads), and "where and when it was spent"
  would be scattered over a dozen states.
- Smallest alternative: add the keys to `ContestTrades`' own record. It works, but that record is flat
  (`Unwound`, `HideSmell`, ...) and its class comment is about passive trades; the uses-and-log shape is cleaner in its own state.

Use `HouseCalendar.today(server)` (`J/house/HouseCalendar.java:55`) for days, as `TetherClip` and `ContestTrades` do. The
envelope and The Drawing use a different clock (`overworld day time / 24000`, `J/labyrinth/SelfAddressedEnvelopeItem.java:81`,
`J/labyrinth/TheDrawing.java:128`); do not mix them in one record. The `{Dim, Pos}` shape of a "where" entry is the one The
Drawing already uses for where a drawing hangs (`holding`, `J/labyrinth/TheDrawing.java:115-122`).

### 8.3 Granting ("earned in the vignette")

- A UUID-keyed `earn(LabyrinthData d, UUID reader, Ability a, int uses, String from)` that is idempotent (it does nothing if
  `Granted` already covers this source). Because it takes a UUID and writes with `setStateEntry`, it is safe for a reader who is
  offline.
- Call it where the deed is known:
  1. **At the ending, generically**: a `HouseAbilities.ended(player, story, outcome)` next to
     `Artifacts.ended(player, story, outcome)` in `WitnessAccount.resolved` (`J/labyrinth/WitnessAccount.java:279`), with an
     `earned(ability, reader, outcome)` predicate shaped like `Artifacts.earned` (`J/labyrinth/Artifacts.java:132-143`). The
     vignette's personal record is already saved at that point (Goatman: `savePersonal` `:1186` before `resolve` `:1187`).
     - held door: `GoatmanVignette.personal(d, uuid).getInt(GoatmanStalking.HELD) > 0` (one whole-state copy, once);
     - hid under the hides: the story is ELK_CARCASSES (its only outcome is the hiding one).
  2. **Reconcile at login** (`PlayerLoggedInEvent`): for each ability, if the reader's records satisfy the predicate and nothing
     was granted, grant it. This is what covers **saves made before the registry existed**: the facts are still in the records
     (a right, whole Goatman night with a held blow; an Elk Carcasses story). It also covers the operator fixtures that call the
     UUID form of `WitnessAccount.resolve` and so skip `resolved`. `Artifacts` has no such catch-up: `Artifacts.ended` is called
     only from `J/labyrinth/WitnessAccount.java:279`, `Artifacts.give` only from `ended`, and `Artifacts.java` subscribes to no
     login event; so an artifact added after a reader finished its room is never given to them. A registry should not repeat
     that.
  3. If the owner wants the door ability for a reader who held the door but did not finish a right, whole night (section 7.1),
     the grant has to be made from `GoatmanStalking.impact` at the blow (`J/labyrinth/GoatmanStalking.java:385`), or the count
     copied to the personal record there. Writing out of a vignette into the registry is "out", so it does not break the rule.
- Grants never need the player object, so they cannot be lost to a logout. Do not make the ability an item: an item needs the
  player online to be given, can be dropped, lost or handed to someone else, and `Keepsakes.carries` walks the inventory on
  every ask. (If a token in the hand is wanted for the look of it, the owner-stamped item pattern is `Keepsakes.mine`,
  `J/labyrinth/Keepsakes.java:102-108`.)

### 8.4 Asking ("does this reader hold ability X") cheaply

- **On a right-click**: test the free things first (the dimension is `HouseDimensions.INTERIOR`, the block is the right kind,
  the hand), as `Wedges.click` does (`J/labyrinth/Wedges.java:83-94`) and as `HouseRemembers.use` does with its transient map
  (`J/house/HouseRemembers.java:311-319`). Then `holds(p, ability)` from the cache (a map lookup). Only then `refusal(p, ability)`,
  which costs one `placeAt` and one `stateEntry` copy of a record a few keys long.
- **On a tick**: the cache only. `Map<UUID, EnumSet<Ability>>` of abilities with uses left, filled at login, updated by `earn`
  and `spend`, cleared at logout and server stop. This is `TallGrass.CAPS` (`J/labyrinth/TallGrass.java:486-492`) with a better
  source: `CAPS` is rebuilt from inventories every 20 ticks, this one only changes when the record changes.
- **Without a cache**, for a caller that only has a UUID: keep the `Held` summary string in the record and read it with
  `LabyrinthData.stateEntryString` (`J/labyrinth/LabyrinthData.java:569-571`), which reads in place with no copy. That is what
  `FinaleProgress.phase` does for every player on every tick (`J/labyrinth/FinaleProgress.java:27`). An int or boolean twin of
  that accessor does not exist and would be a small addition beside it.
- Never ask through `GoatmanVignette.personal`, `HollowayVignette.personal` or `Truant.record` on these paths (section 3.2 (b)).

### 8.5 Spending ("spent in the House"), and where and when

- `refusal(p, ability)` returns a line or `null`, like the envelope's. One shared gate for every ability, so they cannot drift
  apart: alive, not a spectator; dimension is `INTERIOR`; `place = LabyrinthPlaces.placeAt(origin, pos)` is not null, is not a
  vignette, and is GRAY (or the position is in the manor, `HouseExperience.inManor`); none of the four `current(p)` is set;
  `LiteraryCopies.placeAt` is null; the finale has not taken the reader (`FinaleProgress.committed`). That is `TetherClip.acts`
  without its first branch (which lets the clip work out in the reader's own world). Door abilities add `Wedges.holdsIn(place)`.
- `spend(p, ability, at)`: on the server thread, decrement `Uses`, append `{Place, Dim, Pos, Day, Tick}` to `Spent` (cap the
  list; `HotelVignette.personal` trims its history lists the same way, `J/labyrinth/HotelVignette.java:56-60`), `setStateEntry`,
  update the cache, tell the reader with the line style the hand mechanics use (`PuzzleRooms.say`, e.g.
  `J/labyrinth/Wedges.java:121`).
- A spend that leaves something in the world (a door held, a table that hides) should follow the wedge's rule and be undone
  when its owner is not in the game (`J/labyrinth/Wedges.java:171-177`), and at logout.
- Afterwards it belongs in the account: a line in `AccountAfterwards.coda` (`J/labyrinth/AccountAfterwards.java:20-37`), written
  from `Spent`, as the unwound spool already is; and optionally in `StaircaseAccount.facts` (`J/labyrinth/StaircaseAccount.java:78-99`).

### 8.6 Multiplayer and offline, point by point

- Per reader: everything is keyed by UUID; nothing is world-level except the state name.
- Two readers in one corridor: Holloway's `seen` set and the wedge's `Owner` are already per UUID, so one reader's ability does
  not have to change what the other meets, unless the effect is on a shared object (a door). For a shared object, decide who it
  binds: the wedge binds everyone ("nobody can come in by that door from anywhere else", `J/labyrinth/Wedges.java:36-53`).
- Offline: grants work; nothing ticks; a spend needs the reader present; world effects are undone when the owner leaves.
- Death and respawn: the record is not on the player, so it survives (as `BodyLoss` says of its own, `J/labyrinth/BodyLoss.java:31-35`).
- Spectators and creative: refuse, as `TetherClip.acts` does (`:56`).

## 9. Side findings

1. **Likely bug, not run:** `J/labyrinth/GoatmanStalking.java:387` reads `"HeldSaid0824"` and writes `"HeldSaid0166"`:
   `if(!r.getBoolean("HeldSaid0824")){r.putBoolean("HeldSaid0166",true);GoatmanFear.queue(r,GoatmanFear.HELD);}`. A search for
   `HeldSaid` in `src` finds only this line. `GoatmanFear.queue` (`J/labyrinth/GoatmanFear.java:89-91`) appends to `FearQueue0472`
   without removing duplicates. So the cousin's "held" line would seem to be queued on every held blow, not once. The committed
   test (`J/gametest/GoatmanTests.java:1215-1221`) holds only one blow, so it would not catch this. **At the end of this
   research the working tree held an uncommitted two-line addition to that test file, not made by this research** (seen with
   `git diff`): after line 1221 it strikes a second held blow and asserts the count is 2 and "the cousin still says it only
   once". So another job appears to be on this already; `GoatmanStalking.java` itself was unchanged at that moment.
2. **`Run` is always false in a corridor.** `HollowayVignette.depart` clears it (`J/labyrinth/HollowayVignette.java:82-85`), and
   `depart` runs on death (`:88`), on the first tick the reader is found outside the camp while still marked `InRoom` (`:105`),
   and from `LabyrinthDoors` when the reader leaves the place (`J/labyrinth/LabyrinthDoors.java:624`). So
   in `if (own.getBoolean("Run") || own.getBoolean("Escaped")) bolt(a, p)` (`J/labyrinth/HollowayHalls.java:91`) only `Escaped` can
   be true. The class comment's "One who ran from his hunt as well gets a bolt" is then true only of a reader who got away.
3. **Dead code:** `GoatmanVignette.forgetRun` (`J/labyrinth/GoatmanVignette.java:204`) and `HouseExperience.traces`
   (`J/house/HouseExperience.java:95-108`) have no callers in `src/main/java`.
4. **Whole-state copies on hot paths** (section 3.2 (b)): `GoatmanHaunt`'s tick, `HollowayHalls.step`, `HouseExperience.tickPlayer`.
   Cost grows with the number of readers who ever entered that vignette, not with who is online.
5. **The Mother's hunger is one counter for the world** (`hungerTicks`, `J/labyrinth/MotherCollection.java:76`), while debts are
   per reader (`:66`). How that behaves with two debtors was not worked out **[N]**.
6. **`TallGrass.CAPS` does not check whose cap it is** (`J/labyrinth/TallGrass.java:489-492`): any carried cap item puts the
   carrier in the set. A registry would not have this property, which may or may not be wanted.

## 10. Not determined, or not verified at the end

- Which threat a held hall door is meant to stop, and what hiding from Holloway is meant to achieve. Section 7 lists where the
  code would be asked; the choice is the design's.
- Whether `INTERLUDE` quiet rooms, `HALLWAY` hazard halls and the great staircase count as "the House" for abilities. The
  owner's definition names GRAY places and the manor only.
- Whether other hunters than the Elk Carcasses killer consult `WorkPrint.unseen`.
- Where Zampano's leaves are given, and which place "the institute" of the self-addressed envelope is.
- Bodies not read, only entry points or class comments: `PellPages`, `PellEntries`, `Aftermath`, `PellAftermath`, `ElkFollows`,
  `BlyFollows`, `VignetteThreads`, `VignetteYields`, `TraceRooms`, `CoopAccounts`, `SnowGlobeItem`, `ZampanoDrawers`,
  `SourceMark`, `TalkHistory`, `HouseHuman.java:67`, `LabyrinthData.setBoundedStateEntry` (`:596-614`).
- Marked **[E]** above (read earlier, not re-opened): `Keepsakes` bodies at `:244-330`, `:410-427`, `:472-533`; the Hill House
  knock state machine `J/house/HouseRemembers.java:477-511` and the line "It opens onto plaster."
- Docs present and not read: `docs/ARTIFACTS_0_4_199.md`, `docs/BIKE_NIGHT_KEEPSAKE_0_4_517.md`, `docs/DOOR_BLEEDS_0_4_576.md`,
  `docs/ENDING_KEEPSAKES_0_4_816.md`, `docs/HALL_WALKERS_0_4_820.md`, `docs/HOUSE_REMEMBERS_0_4_190.md`,
  `docs/KEEPSAKES_0_4_192.md`, `docs/KEEPSAKES_0_4_198.md`, `docs/LAST_ORDERS_KEEPSAKES_0_4_417.md`.
- Nothing here was run. Every behaviour is read from source. The line numbers are for commit `81b5290c1`; another job is
  working in the same repository (one uncommitted change, to `gametest/GoatmanTests.java`, was present at the end), so they
  may move.

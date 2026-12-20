# vignettes-2: the bodily verbs of 37 vignettes, and what each could earn in the House

Read-only research. Paths are relative to the repository root `/home/user/the-oldest-house`.
`L/` below abbreviates `src/main/java/io/github/knaitoe/theoldesthouse/labyrinth/`.
Line numbers are as read on 2026-12-20.

## How to read this map

Each section gives: title and source; controllers; the reader's physical verbs; the record of each verb
(key, file:line, store, whether it outlives the vignette); at most one proposed House bleed-out with a fit
from 1 (forced) to 5 (obviously right), or "none fits" (0).

### The stores (applies to every section)

- **Personal store.** `LiteraryVignettes.personal(d, uuid, place)` is `d.stateEntry("literary_0436_"+place.id(), uuid)`
  (`L/LiteraryVignettes.java:48,52`), saved with `LiteraryVignettes.save` (`:53`). It lives in `LabyrinthData`
  (world saved data), is keyed by reader UUID, and is readable while the reader is offline. Nothing in
  `LiteraryVignettes` wipes it when a vignette ends: `canDeal` reads `"Completed"` from it for ever after
  (`L/LiteraryVignettes.java:167-168`). So a key written there **survives**, unless the vignette's own `arrive`
  removes it on the next arrival. I name those cases per section.
- **What `onArrive` resets for every place** (`L/LiteraryVignettes.java:169`): `Here`, `Present`, `ThisVisitTicks`,
  `ExamineTicks`, `FanTicks`, `StillTicks`, `Betrayed`, `LastPosition`, `CameraLease`, `Interrupted`. Do not build
  an earned ability on any of those.
- **Outcome.** `LiteraryVignettes.ready(p, place, own, outcome)` writes `Ready` and the string `Outcome`
  (`L/LiteraryVignettes.java:246`). Where an ending is itself a bodily choice (opened the door / stayed in the
  chair), `Outcome` is the durable per-reader record of it.
- **In-memory run records.** Several newer vignettes keep the live scene in a static `Map` (a `Run`, `Night`,
  `Day`...) that is dropped when the scene empties or the server stops. A verb recorded only there is **wiped**.
  I say so per section, and name the line where a durable copy could be written.
- **Shared ("World") records.** `LiteraryVignettes.shared(d, place)` (`:76`) is one record for everybody in the
  scene; lake nights keep one per copy (`:86`). Not per reader; often reset when the scene empties.
- **Thread records.** `VignetteThreads` (`L/VignetteThreads.java`) keeps one story per party of readers, with a
  `Holder`. Persistent, but per party, not per reader.

### House targets I checked exist (so proposals are spent on real things)

- Hall walkers: Johnny Truant (lamp held at a door, the doorway "Not yet.", the cover, following, corners) and
  Holloway (checks doors, "Stay where I can see your hands", warnings to a reader who shows both hands empty for
  two seconds, crossbow) — `docs/HALL_WALKERS_0_4_820.md`, `L/HallWalkers.java`, `L/HollowayHalls.java`
  (`empty(p)` is `L/HollowayHalls.java:61`).
- The Mother of Strays' stalk of a debtor (dark cover, 30-40 blocks closing to 8-16, a look stops her) —
  `docs/MOTHER.md`, `L/MotherCollection.java`.
- Fire doors and the unseen thing that hammers on a shut door for four seconds — `docs/FIRE_DOORS_0_4_804.md`,
  `L/FireDoors.java`.
- The Room Above (steps overhead that keep ahead, come to a knock, leave a crouching reader alone) —
  `docs/ROOM_ABOVE_0_4_803.md`.
- The Rainward Fence (a heavy unseen thing in the gusts; wire that can be shaken) — `docs/RAINWARD_FENCE_0_4_805.md`.
- Trial halls: the still light (lamps only while you stand still), the soft floor (never stop), the rising stair
  (water, two air pockets), the hall of many lengths (hurry is punished), the door that follows (open only where
  nobody looks; walk in backwards) — `docs/STILL_LIGHT_0_4_385.md`, `SOFT_FLOOR_0_4_386.md`, `RISING_STAIR_0_4_387.md`,
  `MANY_LENGTHS_0_4_388.md`, `FOLLOWING_DOOR_0_4_389.md`.
- Hazards of 0.4.80: cold store, listing hall, quiet hall (sculk hears footsteps; six activations send a walker),
  unwatched maze, mirror hall, counting stair, bent cistern (air pockets), last sconce, watched threshold,
  duplicate rooms — `docs/HAZARD_VARIETY_0_4_80.md`.
- Soft landing (carpet over missing boards; test footing with dropped objects), submerged doorway (rope, current),
  delivery passage (push/pull cages) — `docs/SOFT_LANDING_0_4_802.md`, `SUBMERGED_DOORWAY_0_4_806.md`,
  `DELIVERY_PASSAGE_0_4_801.md`.
- Dark halls (depth 16+): no light but the reader's; the House takes a set-down torch nobody is facing; footsteps
  behind that stop when the reader stops; the edge with a 13-block drop — `docs/DARK_HALLS_0_4_208.md`, `L/DarkHalls.java`.
- Traces: dust keeps footprints, a dragged chair stays, the wedge — `docs/TRACES_0_4_231.md`. Door knocks carry to the
  far side — `docs/DOOR_SOUNDS_0_4_229.md`, `L/DoorSounds.java`.

I did not read the House classes line by line (another assignment owns them); the targets above are taken from
their docs and class Javadocs. Where a proposal depends on a House detail I did not verify in code, I say so.

---

## 1. MOVIE_NIGHT — "Indian Lake: movie night" (Stephen Graham Jones)

- **Source:** `L/VignetteSources.java:55`. ONE_SHOT, slot 60 (`L/LabyrinthPlace.java:223`). Doc: `docs/MOVIE_NIGHT_0_4_102.md`.
- **Controllers:** `L/MovieNight.java` (`reader` at :128), `L/MovieNightCast.java`, the shared hunt
  `LiteraryVignettes.hunt` (`L/LiteraryVignettes.java:774-781`), `L/LakeWitchEntity.java`, `L/LakeSharkEntity.java`,
  `L/StaceyCover.java`.
- **What the body does:**
  - Takes a canoe at the dock and **rows** it across a lake at midnight to the far pier (thirty blocks at least).
  - **Looks for her in each firework burst**: she moves only in the dark, and seeing her lit, from out past the
    beach, is an "exposure"; two are needed.
  - Can put head and shoulders **in the projector's beam** and throw a shadow on the film.
  - Otherwise: watching a film, talking to the audience.
- **Records** (all personal store, MOVIE_NIGHT; `MovieNight.arrive` at `L/MovieNight.java:120-126` does not clear them):
  - rowed: `Rowed` (`L/MovieNight.java:132`), `RowDistance` double (`:133`) — survive.
  - saw her in a burst: `Flashes` int (`L/MovieNight.java:213`), bursts sat through `Bursts0502` (`:212`) — survive.
  - own shadow on the screen: `ShadowSeen0502` (`:147`); her shadow seen: `WitchShadow0502` (`:148`) — survive.
  - caught by her: `Struck0502` (`:162`); speakers cut out near her: `Quiet0502` (`:143`) — survive.
- **Proposed bleed-out:** none fits. Rowing has nothing to row on in the House's halls, and the other verb is
  looking. The light that held her was the fireworks', not the reader's, so "a light of yours pins a stalker"
  would not be the same verb.
- **Fit:** 0.

## 2. WINTER_LAKE — "Indian Lake: winter" (Stephen Graham Jones; this winter is the House's own, "The dare")

- **Source:** `L/VignetteSources.java:56`. ONE_SHOT, slot 61. Docs: `docs/WINTER_LAKE_0_4_104.md`, `docs/WINTER_LAKE_IDAHO_0_4_279.md`.
- **Controller:** `L/WinterLake.java` (`listen` :238, `stages` :255, snowball landing :310-322, `reader` :330, `giveBack` :370).
- **What the body does:**
  - **Walks soft** across ringing black ice: running is loud (3), walking is heard (1), crouching and standing still
    are silent; black ice x1.5, snow-covered ice x0.4 (`L/WinterLake.java:243`).
  - **Throws snowballs** onto the ice: the loudest thing on the lake, and she goes to where it landed.
  - Carries her ribbon out and **holds it out over the hole**; a hand takes it.
  - If she breaks through under them: **pulled under, swims for the light and climbs out**.
- **Records** (personal store, WINTER_LAKE). `WinterLake.arrive` (`L/WinterLake.java:325`) **removes all of these on
  every arrival**; as the place is ONE_SHOT they stand as the last visit left them once it is completed:
  - threw a snowball that drew her: `Lured0504` (`L/WinterLake.java:321`).
  - made enough noise over her that she knocked: `Knocked0504` (`:259`).
  - fell through / came up: `FellThrough0504` (`:277`), `CameUp0504` (`:340`).
  - gave the ribbon back: `GaveRibbon0504` (`:376`); took the dare: `TookDare0504` (`:355`); saw her through the ice: `SawHer0504` (`:339`).
  - **walked soft the whole way: none recorded.** It can be derived where the scene is readied
    (`L/WinterLake.java:344`): `GaveRibbon0504 && !Knocked0504 && !FellThrough0504`. A durable flag could be
    written on that line.
- **Proposed bleed-out:** *the thrown decoy.* A reader with `Lured0504` can, once, throw any small thing down the
  **Room Above**'s corridor and the steps overhead go to where it landed and stand there (chair drawn up, plaster
  falling on nobody) while the reader walks on under a quiet ceiling. Same verb (throw something onto the surface so
  the one on the other side of it goes to the sound), same shape of threat (someone the other side of a surface who
  comes to noise; under the ice there, over the lath here). The Room Above already answers a knock by coming
  (`docs/ROOM_ABOVE_0_4_803.md`, "Knocking"), so this is its own rule turned outward, once.
  Alternate for the same vignette: the derived "walked soft" flag buys one hurried step forgiven in the quiet hall
  or the hall of many lengths (weaker: fit 3).
- **Fit:** 4.

## 3. CAMP_BLOOD — "Indian Lake: Camp Blood" (Stephen Graham Jones; here "Camp Wanaki's last session")

- **Source:** `L/VignetteSources.java:57`. ONE_SHOT, slot 62. Docs: `docs/CAMP_BLOOD_BARRENS_0_4_284.md`, `docs/CAMP_COPIES_0_4_563.md`,
  `docs/STACY_AND_SLASHER_0_4_59.md`; class Javadoc of `L/CampSession.java`.
- **Controllers:** `L/CampSession.java` (the schedule, the bell, the boots), `L/CarcassHunt.java` (the hunter's sight and
  hearing, shared with Elk Carcasses), `L/CampBedCrawl.java` (the bunk), `L/CampDecorBlock.java:50` (right-click a bed to get
  under it), `LiteraryVignettes.hunt` (`L/LiteraryVignettes.java:775`).
- **What the body does:**
  - **Crawls under a bunk and keeps still while his boots go past.** Under a bunk he cannot see a reader
    (`L/CarcassHunt.java:37`), but any movement within six blocks is heard (`:157-158`) and he can strike by ear (`:186`).
  - **Rings the mess-hall bell**, which calls him there, once for each reader (`L/CampSession.java:144-158`).
  - Crouches under foliage to stay unseen (`L/CarcassHunt.java:31-33`); runs past the last cabins.
  - Reads the posted schedule to know where he walks.
- **Records** (personal store, CAMP_BLOOD; nothing clears them):
  - rang the bell: `RangBell` (`L/CampSession.java:150`) — survives.
  - read the schedule: `Schedule` (`:121`) — survives. Was seen or heard by him: `Pursued` (`L/CarcassHunt.java:66`) — survives.
  - **lay still under a bunk while he passed: none recorded.** `CampSession.boots` (`L/CampSession.java:96-103`) only
    plays steps and a line. A record could be written at `:99`, where a reader is under a bed within five blocks of
    him while he moves. The crawl itself is a `WeakHashMap` lease (`L/CampBedCrawl.java:18`), gone on logout.
- **Proposed bleed-out:** *the bell.* A reader with `RangBell` can, once, knock on a hall door (the House already
  carries knocks, `L/DoorSounds.java`) while **Holloway** is working a corridor, and he breaks off his round and
  goes to that door to check it, leaving the rest of the corridor to the reader for the length of his walk. Same
  verb: make the one loud sound that sends the man who walks a round to where you are not.
  Note: the stronger verb here, lying still under a bed while boots pass, is the same ability the owner already
  approved for Elk Carcasses (one hall table that hides from Holloway). If the planner wants two vignettes to earn
  that one ability, Camp Blood is the second, and it needs the new record at `L/CampSession.java:99`.
- **Fit:** 3.

## 4. DEVILS_ROCK — "Disappearance at Devil's Rock" (Paul Tremblay)

- **Source:** `L/VignetteSources.java:65`. MULTI_VISIT (three nights), slot 63. Doc: `docs/DEVILS_ROCK_REWORK.md`.
- **Controllers:** `L/DevilsRockNights.java` (`reader`, the shape :167-179, the chase `step` :217-271), `L/DevilsRockHouse.java`.
- **What the body does:**
  - Finds diary pages on the floors of rooms just walked through.
  - **Sees a crouched shape only at the edge of sight** (35 to 75 degrees off where they look).
  - On the last night **runs after the double, and is run after**: it flips when the reader nearly catches it or
    loses sight of it; **turning to face it and running straight at it** flips it back (`L/DevilsRockNights.java:237-242`).
  - **Swims to the island**; looked at straight, it is not there.
- **Records** (personal store, DEVILS_ROCK):
  - shape seen at the edge of sight: `ShapeSeen<visit>` (`L/DevilsRockNights.java:178`) — survives.
  - chases begun: `ChaseStarts0201` (`:214`); swaps in the finished chase: `ChaseFlips0201` (`:267`) — survive.
  - **turned on it and charged: none recorded on its own.** `r.turned` and `r.flips` live in the in-memory `Run`
    (`RUNS`, wiped when the chase ends or the server stops); `ChaseFlips0201` counts both kinds of swap. A flag could be
    written at `L/DevilsRockNights.java:242` (`if (r.turned >= 10) { flip(p, r, Mode.FLEE); ...`).
- **Proposed bleed-out:** *turn on it.* Once, a reader who turned on the double can turn and run straight at **the
  Mother while she is stalking them** (or at Johnny in his following turn), and it is she who gives ground: back
  out to her starting distance, and no nearer for the rest of that hall. Today a look only stops her
  (`docs/MOTHER.md`); this is the vignette's one move, facing the thing behind you and going at it, spent once.
- **Fit:** 4.

## 5. WHEEL — "A Haunted House Is a Wheel Upon Which Some Are Broken" (Paul Tremblay)

- **Source:** `L/VignetteSources.java:66`. MULTI_VISIT, slot 64. Class Javadoc of `L/WheelHouse.java` (no doc of its own).
- **Controller:** `L/WheelHouse.java` (`click` doors :288-330, `go` :335-347, `reader` :381).
- **What the body does:** mostly walking. Goes through numbered doors forward and **back the way they came**; is
  made **child-sized** in the first two rooms and in Mother's; reads one short text a room; walks out past Mother.
- **Records** (personal store, WHEEL; `WheelHouse.arrive`, `L/WheelHouse.java:282`, only sets `WheelRoom` to 0 and `Memory` to false):
  - went back through a door: `WentBack` (`L/WheelHouse.java:327`) — survives.
  - rooms seen: `WheelSeen` bitmask (`:343`); reached and left Mother: `ReachedMother` (`:346`), `LeftMother` (`:384`) — survive.
- **Proposed bleed-out:** none fits. Going back through a door is something every House hall already lets a
  reader do, and what it showed (the chair was smaller) is noticing, not a thing the hands did.
- **Fit:** 0.

## 6. GHOSTS_SET — "A Head Full of Ghosts" (Paul Tremblay)

- **Source:** `L/VignetteSources.java:67`. MULTI_VISIT (seven filming days), slot 65. Docs: `docs/HEAD_FULL_OF_GHOSTS_0_4_85.md`
  and the `docs/GHOSTS_*` set.
- **Controllers:** `L/GhostsSet.java` (`reader`, `capture` :421-428, `cameraCrawl` :386), `L/GhostsCrew.java`, `L/GhostsErrands.java`,
  `L/GhostsJump.java`, `L/GhostsSetInteractions.java`, `L/GhostsConversations.java`, `L/GhostsLights.java`, `L/CamcorderItem.java`.
- **What the body does:**
  - **Holds the camcorder up and keeps a subject centred** in a real first-person lens; the longest-held face makes the episode.
  - **Lowers the camera** for the sisters' private conversation on day 4.
  - **Sneaks under the dinner table** with the camera (a real low body; the top, legs and fittings block).
  - Follows the cast up the real stairs; small handling of lamps, the sink and props.
- **Records** (personal store, GHOSTS_SET; survive):
  - frames held on each subject: compound `FilmLog<day>`, int `Frames_<subject>` (`L/GhostsSet.java:426-428`). Subjects include
    `UnderTable` and `TableFittings` (`:633`), `DrawerMechanism` (`:656`), `PrivateConfession` (`:644`), `Playhouse` (`:463`).
  - put the camera down for the private talk: `RespectedPrivacy` (`L/GhostsSet.java:405`, `:644`).
  - days filmed: `FilmedDays` (`:158`, `:176`, `:677`). Lamp switches: `LampSwitches0488` (`L/GhostsSetInteractions.java:30`).
  - the crawl under the table has no flag of its own; `FilmLog2.Frames_TableFittings > 0` is the record that the
    reader got under it and looked up.
- **Proposed bleed-out:** *the underside.* A reader whose day-2 log holds `Frames_TableFittings` finds, the first
  time they crawl under a table in one of the House's own rooms, something fixed to its underside that nobody
  else finds there (the plan's drawer search, turned up under a tabletop). Same verb: get under the table and look
  up at what holds it together. Weak as a mechanic: it is a find, not an answer to a threat, and the table is
  already the Elk example's.
- **Fit:** 2.

## 7. END_WORLD_CABIN — "The Cabin at the End of the World" (Paul Tremblay)

- **Source:** `L/VignetteSources.java:68`. ONE_SHOT, slot 66. Doc: `docs/CABIN_BARGAIN_0_4_51.md`.
- **Controllers:** `L/CabinBargain.java` (`tick`, `giveHeart` :331, `refuse` :340, `giveArm` :349), `L/LiteraryCabinChoices.java`,
  `L/CabinScreen.java`, `L/BodyLoss.java`.
- **What the body does:**
  - Wakes in a bed; **answers three slow knocks by opening the front door**.
  - **Gives of the body**: a heart to Leonard, a heart to Adriane (two maximum health each, for good), then the
    **arm of the off hand** to Sabrina (no off hand, ever). Or refuses. The giving is chosen in a menu; the loss is real.
- **Records:**
  - personal store, END_WORLD_CABIN: `Answered` (set at `L/CabinBargain.java:261`; **put back to false on every arrival**, `:254-255`), `Met` (`:262`), `Given` 0..3 (`:333`, `:356`),
    `Refused` (`:343`), `Sacrificed` (`:356`) — survive.
  - **the body itself:** `BodyLoss`, state `cabin_body_0451`, per reader, keys `Hearts` and `Arm` ("LEFT"/"RIGHT")
    (`L/BodyLoss.java`, `record` and `takeHeart`); "permanent: it survives death, every door and every login"
    (class Javadoc). `BodyLoss.oneArmed(p)` (`L/BodyLoss.java:53`) is already read by the staircase fire
    (`L/StaircaseFire.java:183`) and the finale (`L/FinaleController.java:247`).
  - the given arm is sealed into the Mother's collection (`L/CabinBargain.java:355`, `collection.sealVignetteItem`).
  - So this vignette **already bleeds out as a mechanic**, and already touches the Mother.
- **Proposed bleed-out:** *one hand.* Holloway asks to see both hands empty for two seconds before he warns
  (`L/HollowayHalls.java:50`, `:61`). To a reader with `BodyLoss.oneArmed`, the first time, he looks at the one hand,
  lowers the crossbow without the wait, and says a line of his own for it. A changed response to what the reader's
  body gave, not a new ability; the verb is only loosely the same (a hand given there, a hand shown here).
- **Fit:** 3.

## 8. FAMILY_COPY — "We Used to Live Here: the visits" (Marcus Kliewer)

- **Source:** `L/VignetteSources.java:70`. MULTI_VISIT (eight visits), slot 67; a private copy of the reader's own home.
- **Controller:** `L/LiteraryCopies.java` (`knock` :227, `click` :228-229, `talk` :230-239, `sceneTick` :240-253, `frame` :256).
- **What the body does:**
  - **Knocks on the front door** of a house that is theirs and is told "This is our house"; asks to come in.
  - Walks a tour of bedroom, kitchen and front door; **opens a door they did not build and goes down the stair behind it**.
  - Takes dinner or refuses it; **lifts an heirloom weapon out of a frame**; leaves when asked, or will not.
- **Records** (personal store, FAMILY_COPY; survive):
  - knocked: `Knocked` (`L/LiteraryCopies.java:227`, `:228`); let in: `Admitted` (`:234`).
  - tour: `Tour` bitmask (`:244`); saw the extra door: `ExtraSeen` (`:246`); went down and found the child: `FoundChild` (`:229`, `:249`).
  - dinner: `DinnerGiven` (`:235`), `DinnerRefused` (`:236`); heirloom: `HeirloomTaken` (`:256`); asked to leave: `AskedToLeave` (`:253`); `Outcome`.
- **Proposed bleed-out:** *knock first.* When **Johnny stands in the doorway** of the reader's way on with his hand
  on the frame ("Not yet."; the first push is pushed back, `docs/HALL_WALKERS_0_4_820.md`), a reader with
  `Knocked` and `Admitted` who knocks on the frame instead of pushing is let by at once, with no struggle counted
  against either of them. Once. Same verb: knock at a door someone else is keeping, and be let in.
  Depends on a knock being readable at his doorway (`LabyrinthDoors.use` is his hook today; a left-click knock is
  `LiteraryVignettes.knock`, `L/LiteraryVignettes.java:394`, and the House's own is `L/DoorSounds.java`); not verified in code.
- **Fit:** 3.

## 9. OLD_CABIN — "We Used to Live Here: the old man's cabin" (Marcus Kliewer)

- **Source:** `L/VignetteSources.java:71`. RECURRING, slot 68.
- **Controller:** `L/LiteraryCopies.java` (`arrived` :225, the lamp in `sceneTick` :240, `talk` :230, `answer`/`nameSpoken` :267-270);
  the chat hook is `L/LiteraryVignettes.java:629`.
- **What the body does:** almost nothing. **Watches a signal lamp** flash a name in Morse and **types the whole
  name**; holds a weapon up for him to judge.
- **Records** (personal store, OLD_CABIN; survive): `Name` (`L/LiteraryCopies.java:225`), `MorseAnswered` (`:267`),
  `Told0506` and `AnsweredVisit0506` (`:269`).
- **Proposed bleed-out:** none fits. Reading and speaking, not hands.
- **Fit:** 0.

## 10. THREE_FINGERS — "The Monkey's Paw" (W. W. Jacobs)

- **Source:** `L/VignetteSources.java:72`; Javadoc `L/LabyrinthPlace.java:289`. MULTI_VISIT, slot 94. Docs: `docs/THREE_FINGERS_0_4_81.md`,
  `docs/SHARED_PAW_0_4_147.md`.
- **Controllers:** `L/ThreeFingers.java` (`click` :499, the fire :501-530, the front door :535-543, `end` :553-558), the paw item
  (`WitheredPawItem`), `L/VignetteThreads.java`.
- **What the body does:**
  - **Reaches into the fire and takes the paw out of the coals** (half a heart, never below one).
  - **Holds the paw up** to wish (the wish is a menu).
  - With fists hammering at the front door: **opens the door** onto an empty road, or keeps it shut and wishes it
    gone, or **puts the paw back in the fire**.
- **Records:**
  - who took the paw from the fire: the thread's `Holder` (`VignetteThreads.hold`, `L/ThreeFingers.java:521`; `L/VignetteThreads.java:126`).
    Thread store: persistent, per party. Survives.
  - the story's `Stage` and `Outcome`: thread compound `Story` (`L/ThreeFingers.java:554`). Survives.
  - per reader, for the one whose hand ended it: `Outcome` in the personal store through `LiteraryVignettes.ready`
    (`L/ThreeFingers.java:556`), one of `opened_the_door_onto_the_empty_road`, `made_the_last_wish_before_the_door`,
    `gave_the_paw_back_to_the_fire`; and `Wish1` (`:555`). Survives. A thread-mate who only watched has no such record.
- **Proposed bleed-out:** *open it.* In the **fire doors**, the unseen thing is held four seconds by a shut door and
  hammers on it (`docs/FIRE_DOORS_0_4_804.md`). A reader whose `Outcome` is `opened_the_door_onto_the_empty_road`
  can, once, open the door it is hammering on from their side: nobody is there, and it starts again from the way
  in. Same verb (open the door to the knocking), same answer (an empty step). It is the mirror of the Goatman's
  held door, so the two should be designed together.
- **Fit:** 4.

## 11. NIGHTCLUB — "The nightclub" (original to the House)

- **Source:** `L/VignetteSources.java:94`; Javadoc `L/LabyrinthPlace.java:291` ("an endless recurring dance room, without an
  authored Witness resolution"). RECURRING, slot 95. Doc: `docs/NIGHTCLUB_0_4_88.md`.
- **Controllers:** `L/Nightclub.java`, `L/NightclubBlock.java` (use handler :37-50), `NightclubActor`.
- **What the body does:** walking and watching, with a few touches: **turns the music low or off at the mixer**
  (the dancers' faces fall; `L/NightclubBlock.java:37`), **lays a hand on a speaker** (`:38`), **takes a glass, drinks,
  puts it back** (`:45-50`), sits on a bench or stool.
- **Records:** **none recorded per reader.** The club keeps only shared room state (`Silent0240_<pos>`,
  `L/Nightclub.java:90-96`). A per-reader record of silencing the room could be written at `L/NightclubBlock.java:37`.
- **Proposed bleed-out:** none fits.
- **Fit:** 0.

## 12. LAKE_HOUSE — "A House at the Bottom of a Lake" (Josh Malerman)

- **Source:** `L/VignetteSources.java:73`; Javadoc `L/LabyrinthPlace.java:293`. MULTI_VISIT, slot 96. Docs: `docs/LAKE_HOUSE_0_4_89.md`,
  `LAKE_HOUSE_PAIRS`, `LAKE_HOUSE_PARTNER`, `LAKE_HOUSE_INTEGRATION`, `HOUSE_AT_THE_BOTTOM_OF_A_LAKE_DESIGN.md`.
- **Controllers:** `L/LakeHouse.java` (`reader` :402-427), `L/LakeHouseStory.java`, `L/LakeHouseDive.java` (breath, hose, blackout),
  `L/LakeHouseCanoe.java`, `L/LakeHouseGear.java`, `L/LakeHouseTess.java`, `L/LakeHousePairs.java`, `L/LakeHousePartner.java`, `L/LakeHouseSeat.java`.
- **What the body does:**
  - **Paddles a canoe** across the clear lake and through a covered culvert.
  - **Dives on lent air and comes back up**: a hose helmet that needs a partner at the compressor, later tanks
    with a minute of air; out of air is a harmless blackout and waking on the raft.
  - Swims the rooms; opens the wardrobe to the spiral down.
  - At the end: **touches the lit wax figure**, or **swims out through the half door**, or **sits in the dry chair
    and stays** (`SeatWait` counts up while seated).
  - Tries to break a house object (the rule).
- **Records** (personal store, LAKE_HOUSE; `LakeHouseStory` arrive at `:45-50` resets `SaunaWait`, `SeatWait`, `TessLeaving`, `SoloGone`, `FlashlightOut`):
  - paddled to the third lake: `ReachedThird` (`L/LakeHouse.java:417`) — survives.
  - dived to the foyer / the back rooms and surfaced: `SawFoyer` (`:420`), `SawBack` (`:421`), `Beat` (`:425-426`);
    dresses, bedrooms, pool: `SawDresses`, `SawBedrooms`, `SawPool` (`L/LakeHouseStory.java:116-120`) — survive.
  - opened the wardrobe: `ClosetOpened` (`L/LakeHouseStory.java:176`) — survives.
  - the ending the body chose: `Outcome` (`L/LakeHouseStory.java:202`), from `complete` at `:140` (left by the half
    door), `:141` (stayed in the chair) and `:199` (touched the figure) — survives.
  - broke the rule: `RuleAttempts` (`:235`), `RuleBroken` (`:237`) — survive. Hose caught: `HoseSnag` (`L/LakeHouseDive.java:184`).
  - It already bleeds out as items with effects outside the House (flashlight, house light, gold helmet;
    `docs/LAKE_HOUSE_0_4_89.md`, "Choices and originals").
- **Proposed bleed-out:** *the last of the air.* A reader with `SawBack` (dived to the back rooms and came up) is
  given, once, the breath they would have run out of in one of the House's own flooded halls: in the **rising
  stair**, where running out of air puts a reader back on the landing at the foot ("The landing again, and the
  taste of the water", `docs/RISING_STAIR_0_4_387.md`), or the submerged doorway, their air holds a few seconds
  longer the first time it would have failed. Same verb: go down on counted air and come up.
- **Fit:** 4.

## 13. BORRASCA — "Borrasca" (C. K. Walker)

- **Source:** `L/VignetteSources.java:74`; Javadoc `L/LabyrinthPlace.java:297`. MULTI_VISIT (four returns), slot 98. Docs: the `docs/BORRASCA_*` set.
- **Controllers:** `L/BorrascaStory.java` and some forty `L/Borrasca*.java`; for the body: `L/BorrascaBike.java`, `L/BorrascaGames.java`,
  `L/BorrascaPlay.java`, `L/BorrascaSheriffFight.java`, `L/BorrascaFeeding.java`, `L/BorrascaDogs.java`.
- **What the body does** (the richest of the slice):
  - **Rides a child's bike, kept up by pushing the pedals in turn** (the strafe keys); the same pedal twice tips it.
  - **Hides while Kelly counts; counts at the big oak and seeks; plays tag.**
  - Climbs the ladder to the fort in the Triple Tree and picks a window.
  - **Cuts a name into the bark with a knife**, and years later puts a cut-out name back.
  - **Crouches past the Sheriff's flashlight** (or goes round by the gully); caught, is walked back to the tape.
  - Grown: **fights the Sheriff** with slow heavy blows and **steps out of his baton's swing**.
  - Can stop the machine's feeding.
- **Records** (personal store, BORRASCA; survive unless noted):
  - rode a bike: `BikeRode0` / `BikeRode1` (`L/BorrascaStory.java:1385`); came off it: `BikeFalls` int (`:1398`).
  - hid and was never found: `GroveHid` (`L/BorrascaGames.java:246`; the account reads it at `:397`); seen while hiding: `GamesCaught` (`:233`);
    found the others: `GroveFound` (`:275`); tagged: `GroveTagged` (`:305`, `:317`), `TaggedNell` (`L/BorrascaPlay.java:43`), `FoundNell` (`:66`).
  - carved the pact: `PactCarved` (`L/BorrascaStory.java:221`); put the name back: `RestoredName` (`:298`), `NameReturned` (`:1468`).
  - the Sheriff's light: `Suspicion` (`:1130`, running value), `Escorting` (`:1134`) — both reset; **slipped past him
    unseen: none recorded.**
  - stepped out of the baton: `SheriffMissed` (`L/BorrascaSheriffFight.java:161`) — **transient**, removed at `:101`, `:125`,
    `:168`; a durable copy could be written at `:161`. Beat him: `SheriffBeaten` (`L/BorrascaStory.java:1192`); killed him: `SheriffDead` (`:1204`).
  - saved Dana from the belt: `DanaSaved` (`L/BorrascaFeeding.java:110`, `:114`).
- **Proposed bleed-out:** *the cut name.* A reader with `PactCarved` and `RestoredName` can, once, cut a mark the
  House cannot take back: one mark of theirs on a hall wall or door frame that stays where the House's own tricks
  would move or lose it (the unwatched maze carries chalk away with its panels, `docs/HAZARD_VARIETY_0_4_80.md`;
  the dark halls take a set-down light). Same verb as the story's whole point: cut a name where someone wears
  names away, and have it stay.
  Alternates: `GroveHid` is a second earner for the Elk "hide" ability; `BikeRode*` with `BikeFalls == 0` could
  keep a reader's feet once in the listing hall without a rail (fit 2).
- **Fit:** 3.


## 14. PAINTED_INTERIOR — "The Boarded House" (the owner's story)

- **Source:** `L/VignetteSources.java:103`; enum `L/LabyrinthPlace.java:300` (Javadoc `:299`, "Six original uncanny rooms (0.4.113)"). ONE_SHOT, slot 99.
  Docs: `docs/UNCANNY_VIGNETTES_0_4_113.md` (table row at `:9`), `UNCANNY_TEXT_PASS_0_4_116.md`, `UNCANNY_BRANCHES_0_4_124.md`.
- **Controllers:** `L/UncannyStories.java` (`arrive` :58-81, `reader` :82-100, `boarded` :175-196, `click` :316-362), `L/UncannySenses.java`
  (what the reader's camera really sees), `L/UncannyRooms.java`.
- **What the body does:**
  - **Keeps the Propped family at the edge of their view.** Four figures only move while they are not looked at
    directly, to places just inside the edge of the screen (`:184-189`). A figure that touches the reader ends the
    visit (`:179`); so does being backed into a real corner with one close (`:195`).
  - **Pries a painted board, or the painted sun, off its frame with a bare hand** (right click, no tool): "Cold
    earth presses against the back of the paint." / "The painted sun comes away from the frame." (`:318-323`).
  - Walks out by the one unpainted side door.
- **Records** (personal store, PAINTED_INTERIOR; all survive):
  - saw a Propped figure at the edge of view: `EdgeSeen`, a bitmask of which of the four (`L/UncannyStories.java:183`).
  - pried the paint: `BoardOpened` (`:320`).
  - left by the real door: `Outcome` = `left_by_the_unpainted_door` (`:194`).
  - caught: `UncannyFailed` and `Failure` (`:164`), with `touched_by_the_family` (`:179`) or `backed_into_the_corners` (`:195`).
  - It already carries out an item with an effect: the Bone Ring (`finishReward` `:385`).
- **Proposed bleed-out:** *paint that comes away.* A reader with `BoardOpened` puts a bare hand to one of the
  painted-shut doors in the room of the door that follows ("All are painted shut but one",
  `docs/FOLLOWING_DOOR_0_4_389.md:10`) and, once, the paint gives: that door becomes the room's open door and stays
  open while they walk through facing it. Same verb (pry painted wood with the hand), spent in a trial hall.
  The room keeps one open door for everybody (`room.putInt("FollowOpen",…)`, `L/TrialRooms.java:529-545`), so in
  company the pried door is open for all of them; the earned flag is the reader's own.
  Weakness: in the story the pried board proves the exit false (earth behind it); here it would make one true.
  Alternate: make this a second earner of Motion Light's false-door test (section 19), which is the same lesson.
- **Fit:** 3.

## 15. SECOND_WAITRESS — "The Blue-Light Diner" (the owner's story)

- **Source:** `L/VignetteSources.java:104`; enum `L/LabyrinthPlace.java:301`. ONE_SHOT, slot 100. Docs: `docs/UNCANNY_VIGNETTES_0_4_113.md`, `UNCANNY_BRANCHES_0_4_124.md`.
- **Controllers:** `L/UncannyStories.java` (`diner` :208-243, `ate` :247-251), `L/UncannyDiner.java`, `L/DinerPlate.java` (`use` :43), `L/UncannyBreakfast.java`, `L/DinerWalk.java`.
- **What the body does:** mostly sitting and walking.
  - Sits in a booth and is waited on; a second waitress brings a plate (the scene's own meal, an item made for this
    reader at arrival and held until she serves it: `OriginalMeal`, `L/UncannyStories.java:64-65`, served at `:226`).
  - **Leaves the plate untouched, or takes a bite of it** (`DinerPlate.use`).
  - Does not answer "How's your meal?"; gets up and walks out by the front door, or by the staff door.
- **Records** (personal store, SECOND_WAITRESS; survive):
  - sat down: `DinerSeated127` (`L/UncannyDiner.java:112`); got up again: `DinerLeftTable133` (`:126`).
  - saw the second waitress: `SawSecond` (`L/UncannyStories.java:148`).
  - ate: `MealEaten127` and `MealPortions133` (`:250`); did not eat: `Refused` (`:242`, `L/UncannyDiner.java:63`).
  - how they left: `Outcome` = `left_before_the_plate` / `left_the_plate_and_walked_out` / `left_after_tasting_the_meal`
    (`L/UncannyStories.java:242`), or `left_by_the_staff_door` (`L/UncannyDiner.java:40`).
- **Proposed bleed-out:** none fits. The story's act is a refusal (do not eat, do not answer), and the House has
  nothing that asks a reader to eat. The nearest real House mechanic is food going off inside the House
  (`docs/FOOD_GOES_OFF_0_4_818.md`, `house/FoodGoesOff.java`); tying a left plate to "one thing of theirs keeps a day
  longer" would be the wrong way round and I would rate it 1.
- **Fit:** 0.

## 16. TUNNEL_PERIPHERY — "The Stooping Giant" (the owner's story)

- **Source:** `L/VignetteSources.java:105`; enum `L/LabyrinthPlace.java:302`. ONE_SHOT, slot 101. Docs: `docs/UNCANNY_VIGNETTES_0_4_113.md:11`, `LAYERED_MAN_AND_BENT_NECK_0_4_171.md`.
- **Controllers:** `L/UncannyStories.java` (`tunnel` :253-285, `reenter` :110-120), `L/TunnelStride.java`, `L/TunnelPassage.java`.
- **What the body does:** walking, to a signal.
  - **Walks forward only while the signal is green**; she is still on green and keeps pace with the reader on red.
    Sprinting only gives her something to pace.
  - May turn and look back at her.
- **Records** (personal store, TUNNEL_PERIPHERY):
  - ground gained on green: `GreenSteps` (`L/UncannyStories.java:256`); saw her: `StoopingSeen` (`:149`).
  - got through: `TunnelPassed130` and `Outcome` = `passed_the_last_green_signal` (`:261`); `TunnelExit130` (`:92`) — survive.
  - a failed walk (`paced_to_the_last_red_light`, `:283`) is cleared on coming back after sixty ticks away: `reenter`
    removes `UncannyFailed`, `Failure`, `Ready`, `GreenSteps`, `LastX`, `LastZ`, `TunnelStarted127`, `UncannyStage`,
    `TunnelOut272` (`:118`) unless the reader has completed or passed. So `GreenSteps` is **not** durable; `TunnelPassed130` is.
- **Proposed bleed-out:** none fits. The verb is "walk only when allowed, never hurry". The House's hall of many
  lengths already punishes hurry (`docs/MANY_LENGTHS_0_4_388.md`), but an earned "one hurried length forgiven"
  rewards the opposite of what the tunnel asked. I would rate that 2 and not build it.
- **Fit:** 0.

## 17. MISSING_SLEEP — "The Split-Feed Bedroom" (the owner's story)

- **Source:** `L/VignetteSources.java:106`; enum `L/LabyrinthPlace.java:303`. ONE_SHOT, slot 102. Docs: `docs/UNCANNY_VIGNETTES_0_4_113.md`, `UNCANNY_BRANCHES_0_4_124.md`.
- **Controllers:** `L/UncannyStories.java` (`bedroom` :286-301, `click` :326-347), `L/SplitFeedNight.java`, `L/UncannySenses.java`.
- **What the body does:**
  - **Lies down in their own bed**, once, and wakes at 06:00 "with dried mud on your feet" (`:328-337`).
  - Watches four camera feeds on a monitor.
  - **Shuts the parents' door on what is coming up the hall** (`:338-345`). It reaches for the knob, the knob rattles, and it folds away
    (class Javadoc at `L/SplitFeedNight.java:23-25`; the code is `:108-111`).
- **Records** (personal store, MISSING_SLEEP):
  - slept: `Sleeps` (`L/UncannyStories.java:332`) — survives.
  - shut the door: `BlockedDoor` (`:343`; put back to false on waking, `:336`) — a live value. The durable record is
    `Outcome` = `closed_the_door_on_the_other_feed` (`:299`, `:344`), given only when the door is shut after the
    marionette or their own face on the feed has been seen (`MarionetteSeen` `:298`, `OwnFaceSeen` `:295`).
  - feeds watched: `FeedsSeen` (`:293`); the doll gone: `DollGone201` (`L/SplitFeedNight.java:111`).
  - It already carries out an item with an effect: the Smoky Mirror (`finishReward` `:386`).
- **Proposed bleed-out:** *it only tries the handle.* In the hall of fire doors, a shut door holds the unseen
  thing four seconds, it hammers, and the door bangs open (`docs/FIRE_DOORS_0_4_804.md:31`; `HOLD=80`,
  `L/FireDoors.java:46`, checked at `:304`). For a reader with this `Outcome`, the first door they shut on it is
  only tried: the handle turns, nothing hammers, and it holds twice as long. Once.
  Same verb, and the right place for it. Two cautions: it sits next to the Goatman's held door (the owner's own
  example) and to THREE_FINGERS (section 10), so three vignettes would spend on fire doors; and I did not verify
  that the fire-door room records which reader shut a door (the hold counter `FH` at `:304` is the room's).
- **Fit:** 3.

## 18. LAYERED_MAN — "The Unbuttoned Basement" (the owner's story)

- **Source:** `L/VignetteSources.java:107`; enum `L/LabyrinthPlace.java:304`. ONE_SHOT, slot 103. Docs: `docs/LAYERED_MAN_AND_BENT_NECK_0_4_171.md`, `UNCANNY_VIGNETTES_0_4_113.md`.
- **Controllers:** `L/UncannyCellar.java` (the flesh closing in: `Engulfment` :127-132), `L/UncannyStories.java` (`click` :348-353, `peel` :363-370,
  `recordCut` :371-376), `L/CellarDialogue.java`, `L/UncannyFleshBlock.java`; breaking is allowed through `LiteraryVignettes.mayBreak` (`L/LiteraryVignettes.java:403`).
- **What the body does:**
  - **Takes the cleaver from the workbench** and **cuts away layers of flesh that grow back.**
  - Cuts the key out and carries it up; or leads the worker out; or **shuts the cellar door** on it.
- **Records** (personal store, LAYERED_MAN; survive):
  - took the cleaver: `CleaverTaken` (`L/UncannyStories.java:349`); the cleaver itself is kept as the reward.
  - cuts made: `Peeled` (`:372`).
  - shut the cellar: `SealedCellar`, with `Outcome` = `closed_the_cellar_after_the_blade_broke` (`:352`).
  - got the worker out: `WorkerRescued` and `Helped` (`L/UncannyCellar.java:178`); the key freed: `KeyReleased` (`:173`).
  - swallowed: `Failure` = `overtaken_by_the_cellar` (`L/UncannyCellar.java:132`).
- **Proposed bleed-out:** none fits. Cutting through something that grows back has no counterpart in the House:
  nothing in a hall regrows or needs cutting. The cleaver is already the thing carried out.
- **Fit:** 0.

## 19. MOTION_LIGHT — "The Buzzer Threshold" (the owner's story)

- **Source:** `L/VignetteSources.java:108`; enum `L/LabyrinthPlace.java:305`. ONE_SHOT, slot 104. Doc: `docs/MOTION_LIGHT_0_4_136.md`.
- **Controllers:** `L/FoyerEncounter.java` (`tick` :25, `returned` :117-127), `L/FoyerMotion.java` (`pull` :81-89), `L/FoyerPresence.java`,
  `L/UncannyStories.java` (`click` :354-360).
- **What the body does:**
  - **Pulls the lamp chain** so the lamp swings and the motion floodlight stays lit.
  - Stands through the dark while the visitor comes up to the glass.
  - **Tries door frames by hand**: "The frame has no hinge pins." (`L/UncannyStories.java:359`) — and finds the one
    hinged service door (`:358`).
  - Does **not** press the buzzer release or open the courtyard door (`:356-357`).
- **Records** (personal store, MOTION_LIGHT; survive unless noted):
  - chain pulls: `FoyerPulls131` (`L/FoyerMotion.java:86`).
  - tried a false door: `FalseExamined` (`L/UncannyStories.java:359`); found the hinged one: `HingeSeen` (`:358`).
  - stood through the dark: `DarkSeen` and `FoyerStill131` (`L/FoyerEncounter.java:41`; the still count is reset on a retry, `:29`).
  - saw the visitor: `VisitorSeen` (`L/UncannyStories.java:150`).
  - let it in: `FoyerAdmitted136` (`L/FoyerEncounter.java:90`, cleared on a retry `:29`), `FoyerLastFailure136` (`:90`), `FoyerFailures136` (`:115`).
  - got out: `Outcome` = `left_the_visitor_outside_and_used_the_hinged_exit` (`:126`).
- **Proposed bleed-out:** *no hinge pins.* In the duplicate rooms and on the counting stair, a wrong door sends
  the reader back to the start, and on the stair restarts their count (`HazardVariety.blocksDoor`,
  `L/HazardVariety.java:239`; `wrong` at `:243`, `back(p,b)` at `:244`). For a reader with `FalseExamined` and this
  `Outcome`, the first wrong door they put a hand to does not take them: "The frame has no hinge pins." and they
  are still standing there, count kept. Once. Same verb: a hand on the frame tells the false door from the true.
  `back` is per reader, so nothing shared changes.
  Alternate (fit 3): the chain pull. In the still light, where the lamps burn only while a reader stands still
  (`L/TrialRooms.java:160`), one lamp they pull keeps burning while it swings.
- **Fit:** 4.

## 20. BACKSEAT — "The Backseat" (the owner's story)

- **Source:** `L/VignetteSources.java:109`; enum `L/LabyrinthPlace.java:306`. ONE_SHOT, slot 105. Docs: `docs/BACKSEAT_CLIENT_0_4_132.md`, `STRUCTURAL_UNCANNY_0_4_132.md`.
- **Controllers:** `L/BackseatSites.java`, `L/BackseatCarBlock.java` (the car's own block entity: `Phase`, `LockYaw` and the rest, `:180`),
  `L/BackseatSeat.java`, `L/BackseatControls.java`, `L/BackseatNotebook.java`.
- **What the body does:** sitting and watching. Gets into the driver's seat, shuts the car door, looks in the
  rear-view mirror and at the seat behind, gets out among the pines.
- **Records:** this vignette keeps its own per-reader entries in `LabyrinthData` under the state
  `backseat_sites_04132` (`L/BackseatSites.java:22`), not in the literary personal store. They survive.
  - went in: `Entered` (`L/BackseatSites.java:55`); came back: `Resolved` (`:65`, with
    `WitnessAccount.resolve(…,"returned_from_the_car_among_the_pines")`).
  - the look in the mirror: **none recorded** per reader; only the car's `Phase` moves (`L/BackseatCarBlock.java:180`).
    A per-reader record could be written where the site resolves, `L/BackseatSites.java:65`.
- **Proposed bleed-out:** none fits. Nothing here is done with the hands or the body beyond sitting and looking.
- **Fit:** 0.

## 21. SILO — "The Silo" (the owner's story)

- **Source:** `L/VignetteSources.java:110`; enum `L/LabyrinthPlace.java:307`. ONE_SHOT, slot 106. Doc: `docs/SILO_0_4_135.md`.
- **Controllers:** `L/SiloSites.java` (tick :70-90), `L/SiloTimberBlock.java` (`Timber.tick` :49-62), `L/SiloHatchBlock.java`, `L/SiloControls.java`.
- **What the body does:**
  - **Climbs sixty-four blocks over rotten timber that groans, sags and gives way under a living weight**
    (`L/SiloTimberBlock.java:52-62`: the bodies on it `:52-55`, fatigue `:56`, the groan `:57`, the strain steps `:58-62`,
    splintering when the step reaches 4, `:61`). "Idle wood never heals" (`docs/SILO_0_4_135.md`).
  - Climbs the maintenance ladder; **opens the roof hatch** onto painted tin.
  - **Drops back into the corn**, which catches a real fall with no harm.
- **Records:** its own per-reader entries under the state `silo_sites_04135` (`L/SiloSites.java:24`, accessor `:33`). They survive.
  - how high: `Highest` (`L/SiloSites.java:73`); opened the hatch: `RoofOpened` (`:60`); saw the painted tin: `PaintedSeen` (`:82`).
  - finished: `Resolved` (`:89`, `opened_the_roof_and_returned_to_the_grain`). Also `Examined` (`:57`), `Sentences` (`:78`).
  - a timber failing under **this** reader: **none recorded.** The wood keeps `Fatigue` and `Rot` in its own block
    entity (`L/SiloTimberBlock.java:64-65`), not against a reader. It could be written at `L/SiloTimberBlock.java:61`
    (the splinter), for each body counted at `:52-55`.
- **Proposed bleed-out:** *it groans first.* On the House's soft landing, carpet over missing boards sags under a
  reader and tears half a second later (`GIVE=10`, `L/SoftLanding.java:49`; the sag and the scheduled tear at `:103`).
  For a reader with `Resolved`, the first carpet that would go under them groans as the silo's timber did and
  holds two seconds, long enough to step off. Once. Same act: put a living weight on wood that is about to fail and
  be off it in time. The carpet is a shared block, so anyone on it with them gets the same two seconds.
  I rate it below the best of the slice because what is earned is a warning, not a new use of the hands, and two
  other vignettes of the slice want a floor that forgives (PITT, FEET_UP).
- **Fit:** 3.

## 22. DARE_IN_THE_DARK — "Bloody Mary: Third Floor Girls'" (the owner's story)

- **Source:** `L/VignetteSources.java:111`; enum `L/LabyrinthPlace.java:318`. ONE_SHOT, slot 113. Doc: `docs/DARE_IN_THE_DARK_0_4_173.md`.
- **Controllers:** `L/DareInTheDark.java` (key names :46-47, `staring` :66, `arrive` :102-109, `reader` :120, `lose` :164-168, `handle` :177-182,
  `burst` :187, `crossing` :196-204), `L/DareMirrorBlock.java`, `L/DareDoorBlock.java`, `L/DareRooms.java`, client `DareReflection`.
- **What the body does:**
  - Takes the candle at the door; **shuts the heavy door until it latches** (`:134-138`).
  - **Stands on the mat with the candle and holds their own eyes in the mirror**, about half a minute in all
    (`FIRST=60,SECOND=320,THIRD=580` ticks, `:41`). A look away, a step off the mat, or the candle put down for more
    than half a second (`GRACE=10`, `:43`) starts the count again (`lose`).
  - **Tries the handle**, which someone is holding from the hall (`handle`), until the door bursts; walks back out.
- **Records** (personal store, DARE_IN_THE_DARK):
  - the stare itself: `Stare173`, `Count173`, `Grace173`, `Latched173`, `Holding173`, `OpenFor173` — all **reset on every
    arrival** until the dare is done (`arrive`, `:105`).
  - looked away after the first count: `Lost173`, a count of times (`:165`) — survives.
  - opened the door early: `OpenedEarly173` (`:166`) — survives.
  - tried the held handle: `Holding173` (`:181`, reset as above); the door burst: `Burst173` (`:193`, put back to false on an
    arrival before crossing, `:107`).
  - came out: `Crossed173` (`:203`) and `Outcome` = `said_it_three_times_and_came_back_out` (`:204`) — survive, and are
    the proof that the whole stare was held.
- **Proposed bleed-out:** *it looks back.* In the mirror hall each reader has their own late reflection, and it
  only goes to stand at their true door once they are almost at the doors (`mirrorAnswers`: `z-b.getZ()<-30`,
  `L/HazardVariety.java:186`; sent privately at `:187-188`). For a reader with `Crossed173`, the first time they stop
  and hold their reflection's eyes for three seconds, anywhere in the hall, it stops being late, turns, and walks to
  their door. Once. Same verb exactly: stand and hold your own eyes in a mirror until something answers. The
  reflection is already private to each reader, so nothing shared changes.
- **Fit:** 4.

## 23. WAY_OUT — "The way out" (original to the House)

- **Source:** `L/VignetteSources.java:95`; enum `L/LabyrinthPlace.java:382`. ONE_SHOT, slot 126. Doc: `docs/WAY_OUT_0_4_199.md`.
- **Controllers:** `L/WayOut.java` (`reader` :88, `begin` :122), `L/WayOutRooms.java`, client payload `WayOutPayload`.
- **What the body does:** walking and watching. Steps out of a shed into a copy of the ordinary world, crosses a
  meadow to a cottage door, while the animals turn to face them and their footsteps come back late.
- **Records:** its own per-reader entry under the state `way_out_0199` (`L/WayOut.java:39`, accessor `:66`). Survives.
  - has seen the card: `Seen` (`:98`); the end running: `Ending` (`:95`, `:124`), `Ticks` (`:106`, `:132`).
  - how it ended (reached the cottage, stayed too long, died): I found no separate key; `Ending` is a tick count
    that is put back to 0 on the way out (`:119`).
- **Proposed bleed-out:** none fits. There is no verb but walking.
- **Fit:** 0.

## 24. FEET_UP — "Feet Up" (original to the House)

- **Source:** `L/VignetteSources.java:96`; enum `L/LabyrinthPlace.java:384`. ONE_SHOT, slot 127. Docs: `docs/FEET_UP_0_4_200.md`, `FEET_UP_LATER_0_4_383.md`.
- **Controllers:** `L/FeetUp.java` (key names :64-68, `arrive` :124-126, `touch` :283, `finish` :301-309), `L/FeetUpRooms.java`.
- **What the body does** (all body, no talk):
  - **Keeps both feet off the floor**, jumping from chair to table to sideboard; a foot on the floor is counted,
    and the third puts them out.
  - **Sneaks along the top of the stair rail over the drop** (`docs/FEET_UP_0_4_200.md:20`), or goes the long way over loose boards.
  - **Keeps low under the ceiling fan** on the long table (`:37`).
  - **Pulls the dumbwaiter's rope** and rides it up (`:38`).
  - **Reaches the hatch catch from the top of the press**, climbs, and **pulls the ladder up after them** (`:39`, `:65`).
- **Records** (personal store, FEET_UP; `arrive` at `:126` resets the run's own counters `Started200`, `Base200`, `Touches200`,
  `Beat200`, `Moved200`, `OutAt200`, `LastBoard200`, `LastFoot200`; the keys below survive):
  - reached the attic: `Finished200` and `Runs200` (`L/FeetUp.java:303`); fewest touches `Best200`, never touched `Clean200` (`:304`).
  - walked the rail: `Rail200` (`:269`). Went through the loose boards: `FellBoards200` (`:285`).
  - opened the hatch: `OpenedHatch200` (`:141`). Pulled the ladder up: `PulledUp200` (`:308`); left it down for others: `LeftDown200` (`:307`).
  - kept low under the fan, pulled the rope: **none recorded** as their own keys (the whisper after a fail names
    them from `LastFoot200`, `:265`, which is reset). The fan could be recorded where the blade knocks a reader off;
    I did not locate that line.
  - It already bleeds out twice: the chalk stub (`Chalk383`, `:169`; a short fall in the House is free,
    `Keepsakes.chalkFall`, `L/Keepsakes.java:460`), and the gray room FEET_UP_LATER (`L/LabyrinthPlace.java:642`), offered to
    readers who reached the attic.
- **Proposed bleed-out:** *a foot on the lip.* A reader with `Rail200` keeps their feet, once, the first time the
  House would take them over an edge: at the dark edge, where going over puts a reader back at the start of the
  walkway on their knees (`L/DarkHalls.java:243`), they are left standing on the lip instead. Same verb: balance on a
  narrow thing over a drop. The spiral walkway's outward pull (`L/HazardVariety.java:210`) is a second place it could
  be spent. I rate it middling because the vignette has two flows out already, one of them a fall.
- **Fit:** 3.

## 25. WHISTLERS — "The Whistlers in the Pines" (the owner's story)

- **Source:** `L/VignetteSources.java:102`; enum `L/LabyrinthPlace.java:386`. MULTI_VISIT, slot 128. Doc: `docs/WHISTLERS_0_4_202.md`.
- **Controllers:** `L/LookoutNight.java` (`arrive` :114-116, `fail` :280-287, `shatter` :289-296, `blind` :468), `L/LookoutTower.java`.
- **What the body does:**
  - **Keeps their eyes on the boards when it whistles.** A look toward the wall it whistles from, with the blind
    up, brings it a tier nearer; at the glass, the glass goes. "Looking down is always safe, and every cord can be
    found with eyes on the boards" (`docs/WHISTLERS_0_4_202.md:23-24`).
  - **Pulls blind cords by feel.** **Cranks the diesel**, four turns close together (`:31-32`).
  - **Gets down behind the stair rail** while the landing lanterns burn cold (`:32-33`).
  - **Carries and lashes tarps** over torn frames, eyes down (`:34-35`). Sights flares along the alidade (`:30`).
- **Records** (personal store, WHISTLERS; `arrive` resets only `Alidade202` and `Steady202`, `:115`):
  - looked: `Looked202`, a count of times (`L/LookoutNight.java:281`); the glass went: `Broke202` (`:294`) — survive.
  - cranked the diesel: `Cranked202` (`:498`); checked in: `CheckedIn202` (`:452`); flares fixed: `Flares202` (`:381`);
    the nights done: `North202` (`:411`), `Returned202` (`:410`), `Watched202` (`:483`) — survive.
  - **kept their eyes down: no positive record.** It can only be read as a night finished with no look
    (`North202` with `Looked202` unchanged). A positive record could be written in `blind` (`:468`), when a cord is
    pulled while the reader is not looking at that wall. Down behind the rail: none recorded that I found.
  - The tier is the tower's, and "anyone's look raises the one tier" (`docs/WHISTLERS_0_4_202.md:45`), but `Looked202` is
    written only for the reader who looked (`:281`).
- **Proposed bleed-out:** *eyes on the boards.* In the room of the door that follows, the open door shuts
  whenever any reader's camera can see it, and "Looking at your feet doesn't help: close to it, the foot of the
  doorway is in view" (`docs/FOLLOWING_DOOR_0_4_389.md:25`; the watchers are gathered at `L/TrialRooms.java:531-532`).
  For a reader who finished a lookout night without a look, looking straight down does help, once: while their
  eyes are on the floor they do not count as a watcher, so they can walk forward into the open door.
  Same verb: do not look at it; look at the boards. Other readers in the room still hold the door with their eyes.
- **Fit:** 4.

## 26. WORK_PRINT — "Work Print: the cursed film" (original to the House)

- **Source:** `L/VignetteSources.java:97`; enum `L/LabyrinthPlace.java:388`. MULTI_VISIT, slot 129. Docs: `docs/WORK_PRINT_0_4_203.md`, `CURSED_FILM_PROPOSAL.md`.
- **Controllers:** `L/WorkPrint.java` (`finish` :205-210, `giveCostume` :211-217, `arrive` :221-222, the turn shot :444-455, `unseen` :472-475),
  `L/WorkPrintShop.java`, `L/WorkPrintCamera.java`, `L/WorkPrintCostume.java`.
- **What the body does:**
  - Plays a tape and watches it through; dubs a copy on two decks; hands the copy on.
  - **Puts on the costume, stands on the mark with their back to the camera, perfectly still for three seconds,
    then turns to face it** (`docs/WORK_PRINT_0_4_203.md:51-52`). Another reader can lift the camera and film it.
  - Splices the reel at the splicer; runs the flatbed and watches to the end.
- **Records** (personal store, WORK_PRINT; `arrive` resets `Ringing` and `Still203`, `:222`):
  - the turn filmed: `SceneShot` and `SceneFrame` (`L/WorkPrint.java:453`). **Given to the operator too** when another
    reader holds the camera (`:452`), so alone it does not prove whose body turned; `Partner` names the other (`:454`).
  - spliced: `Spliced` (`:269`). Tapes watched: `Viewings` (`:174`, `:183`); copies made: `Copies` (`:107`).
  - how it ended: `Outcome` = `passed_it_on` (`:202`) or `finished_the_film` (through `finish`, `:207`); the costume
    theirs: `CostumeKept` (`:216`). The count running or lapsed: `Haunted`, `Lapsed` (`:413`). Frames the House took of
    them: `Footage203` (`:147`). All survive.
  - stood still on the mark: only the live map `STILL_SINCE` and `Still203` (reset). The durable proof is `SceneShot`
    together with `Outcome` = `finished_the_film`.
- **What already crosses the boundary** (worth the owner's eye):
  - *Out:* a lapsed count takes the reader in one of the House's ordinary halls (`docs/WORK_PRINT_0_4_203.md`, "Failing").
  - *Out, as a mechanic:* "The costume's gift. While its wearer stands still for two seconds, nothing that hunts by
    sight takes them for prey" (`docs/WORK_PRINT_0_4_203.md:66-67`; `WorkPrint.unseen`, `L/WorkPrint.java:472-475`).
  - **But the only hunter that honours it is inside another vignette**: `L/ElkHunt.java:487` (the carcass ridge's
    killer). No House walker calls `WorkPrint.unseen` (I searched all of `src/main/java`; the other callers are
    tests). So today the gift works in a vignette and nowhere in the House, the reverse of the owner's rule.
- **Proposed bleed-out:** *taken for a prop.* Finish what the doc already promises, on the House's side only:
  a reader with `CostumeKept`, wearing it and still for two seconds, is not seen by the House's own watcher,
  Holloway. His hands check (`L/HollowayHalls.java:50`, `empty(p)` `:61`) passes over them as it passes over the
  furniture. And stop honouring it in `ElkHunt`. As written this is a standing gift tied to an item, not a
  single spend; if the owner wants it single, let it work the first time only. Same verb as the shot: stand
  perfectly still in the costume while something looks at you.
- **Fit:** 4.

## 27. POLAROID_TRAIL — "Penpal: the balloon trail" (Dathan Auerbach)

- **Source:** `L/VignetteSources.java:80`; enum `L/LabyrinthPlace.java:390`. MULTI_VISIT, slot 130. Doc: `docs/POLAROID_TRAIL_0_4_204.md`.
- **Controllers:** `L/PolaroidTrail.java` (`arrive` :134-140, `caught` :270-275, `aligned` :291-302, `crawling` :408), `L/PolaroidSite.java`.
- **What the body does:**
  - Wades the creek; **crawls the crawlspace on hands and knees**.
  - **Stands exactly where a photograph of them was taken, and looks back at where the man with the camera
    stood.** "A beam of dust runs down the sightline with the shutter's click, and what was shut opens"
    (`docs/POLAROID_TRAIL_0_4_204.md:40-41`).
  - **Looks away from the flash**; looking at it is how the haunting is armed (`:100`).
- **Records** (personal store, POLAROID_TRAIL):
  - a sightline found: `Gates204`, a bitmask of what it opened (`L/PolaroidTrail.java:298`, `:301`; also `:382`) — survives.
    It is the gate **owner's** record: another reader may stand on the spot and look back for them (`aligned(p, who, …)`,
    `:291`; `docs/POLAROID_TRAIL_0_4_204.md:93`), so it does not prove whose body turned.
  - photographs picked up: `Collected204` (`:182`) — survives.
  - looked at the flash and was taken: `Caught204` and `Haunted204` (`:273`) — survive.
  - crawling: `CrawlTicks204` (`:332`) — **reset on every arrival** (`:138`) and when caught (`:274`). Lit the lamp: `Lit204` (`:396`).
  - It already carries things out: Josh's walkie-talkie (`docs/POLAROID_TRAIL_0_4_204.md:66`), and, after a failure,
    photographs taken of the reader from behind in ordinary halls.
- **Proposed bleed-out:** *the look back.* The Mother of Strays stalks a debtor from dark cover, and a look
  stops her (`docs/MOTHER.md:9`; her own test note says "Look behind you", `:18`). For a reader with any bit of
  `Gates204`, the first time they stop and turn round while she is stalking them, dust hangs for a moment along the
  line from her eyes to theirs, as it did down the photographer's sightline, and they can see where she stands.
  Once. Same verb: stop where you are being watched and look back along the line. It only matters to a reader who
  owes her, which keeps it rare. I did not read her stalking code line by line (`L/MotherOfStrays.java`, around `:900-950`).
- **Fit:** 4.

## 28. LEFT_RIGHT — "The Left/Right Game" (the web serial)

- **Source:** `L/VignetteSources.java:78`; enum `L/LabyrinthPlace.java:392`. MULTI_VISIT, slot 131. Doc: `docs/LEFT_RIGHT_0_4_205.md`.
- **Controllers:** `L/LeftRightGame.java` (`arrive` :81-84, `backOut` :250-255, `lunge` :257-268), `L/LeftRightRoad.java`.
- **What the body does:**
  - Walks a road taking left, then right, then left.
  - On the salt: **keeps Marjorie in sight and walks backward until the salt lets them go.** "Next time keep your
    eyes on her and walk backward" (`L/LeftRightGame.java:264`). She is still while anyone holds her in sight, comes a step
    at a time while nobody quite does, and lunges the moment someone turns away or she is at arm's length
    (`docs/LEFT_RIGHT_0_4_205.md:43-46`).
  - **Strikes a flare on the divider** at a fork (`docs/LEFT_RIGHT_0_4_205.md:52`); looks down at the yellow line;
    takes the key from the glass phone box; lets down the tailgate.
- **Records** (personal store, LEFT_RIGHT; `arrive` resets `Gaze205` and `GazeHeld205`, `:83`):
  - backed out with her held: `Backed205`, a count (`:252`). **Credited to every reader in the group** (`for(var p:group)`),
    because "one reader can hold her in sight while another backs the party out" (`docs/LEFT_RIGHT_0_4_205.md:90`). So it
    does not prove whose eyes held her. A per-body record could be written in `backOut`, for the readers whose look
    held her that tick.
  - lunged at: `Lunged205` (`:268`), also for the whole group; taught once: `Taught205` (`:262`).
  - flares burned: `Burned205` (`:152`); the key: `Key205` (`:124`); the gate: `Gate205` (`:129`); the tailgate: `Tailgate205` (`:137`);
    also `Sacs205` (`:225`), `Locks205` (`:303`), `Taken205` (`:307`), and the turns of each night `Turns205_<n>` (`:213`). All survive.
  - It already carries out a light: Apollo's last flare (`docs/LEFT_RIGHT_0_4_205.md:71`).
- **Proposed bleed-out:** *walk backward till it lets you go.* The Mother's rule is Marjorie's: looked at, she
  does not move (`docs/MOTHER.md:9`). For a reader with `Backed205`, the first time they keep her in sight and back
  out through the door they came in by, she does not follow into the next hall: her stalk starts again from its
  far distance. Once. Same verb. I rate it 3, not 4, for two reasons: the flag is the group's, and this is the third
  vignette of the slice that wants to be spent on her stalk (DEVILS_ROCK, POLAROID_TRAIL).
- **Fit:** 3.

## 29. DEAD_AIR — "Candle Cove: the dead air broadcast" (after Kris Straub)

- **Source:** `L/VignetteSources.java:79`; enum `L/LabyrinthPlace.java:394`. MULTI_VISIT, slot 132. Doc: `docs/DEAD_AIR_0_4_206.md`.
- **Controllers:** `L/DeadAirGame.java` (`arrive` :77-81, `caught` :234-240, `crawling` :242-246, `quiet` :294, :300), `L/DeadAirSet.java`, `L/DeadAirBreakerItem.java`.
- **What the body does:**
  - Turns the set's dial; **throws a breaker to kill the air**, which freezes the tall one for eight seconds.
  - **Goes under its arms on hands and knees** while it stands frozen in the hallway, arms solid
    (`docs/DEAD_AIR_0_4_206.md:56-57`; `crawling`: beside it, crouched, `:245`).
  - Turns three dishes to their bearings; fits the tube from the chest.
- **Records** (personal store, DEAD_AIR; survive):
  - crawled under its arms: `Crawled206` (`L/DeadAirGame.java:245`). Touched by it: `Caught206`, a count (`:236`).
  - breakers thrown: `Breakers206` and `Lever206` (`:128`); dishes: `DishMask206` (`:137`); the tube: `GotTube206` (`:133`), `Fitted206` (`:111`).
  - `Script206` (`:142`), `Booth206` (`:149`), `Studio206` (`:81`).
  - It already carries out a mechanic: the dead-air breaker item (`L/DeadAirBreakerItem.java:18` → `DeadAirGame.quiet`),
    which feeds `WorkPrint.unseen` (`L/WorkPrint.java:472`) and so has the same fault as the costume (section 26):
    the only hunter that honours it is in a vignette.
- **Proposed bleed-out:** *under his arm.* The Truant stands in the reader's way on with "a hand on the frame:
  'Not yet.'" (`HallWalkers.doorway`, `L/HallWalkers.java:316-324`; the gesture is `Truant.FRAME`, `:321`). A reader who
  tries the door is shoved back the first time, which he counts as a struggle (`HallWalkers.blocks`, `:332-342`;
  `Truant.harm(p,"doorway","Struggled")`, `:337`), and let by the second. For a reader with `Crawled206`, crouching and
  going at the door takes them under his arm and through: no shove, nothing counted against them, and he does not
  stand aside. Once. Same verb exactly: go low under the arms of the tall thing that stands in the way.
  FAMILY_COPY (section 8) also proposes a way past this doorway; this one is the better of the two.
- **Fit:** 5.

## 30. PITT — "Ted the Caver: the God of the Pitt" (the web story)

- **Source:** `L/VignetteSources.java:77` (the place's id is `god_of_the_pitt`); enum `L/LabyrinthPlace.java:396`. MULTI_VISIT (four visits), slot 133.
  Doc: `docs/GOD_OF_THE_PITT_0_4_207.md`.
- **Controllers:** `L/PittGame.java` (`arrive` :115, `echo` :436-447, `crawling` :465), `L/PittCave.java`.
- **What the body does** (a body-heavy vignette):
  - **Crawls** the passages.
  - **Hammers the four seams, only while the draft blows**: six strokes to a stage; in still air a stroke brings the
    ceiling down (`docs/GOD_OF_THE_PITT_0_4_207.md:76-78`).
  - **Lies still in the dark when the air goes still**: moving, swinging, or holding a lit lamp steps the slab down
    onto them; at the sixth stage they are pinned (`:64-68`).
  - **Clips an orange line bolt by bolt**; kneels at the stone's grooves; **gets back to the ledge ahead of the
    collapse** (`:79-84`). **Holds the belay** for another reader, or is hauled.
  - **Walks out over bridges nobody can see, following their own footprints, which show two steps ahead**, hearing
    each footstep before they take it (`:90-93`). A fall puts them back on the landing, on their knees.
- **Records** (personal store, PITT; all survive, I found no reset in `arrive` `:115-117`):
  - hammer strokes: `Strokes207` (`L/PittGame.java:180`); seams cut: `Seams207` (`:184`).
  - bolts clipped: `Anchors207` (`:193`); knelt at the grooves: `Grooves207` (`:201`).
  - the belay: `Hauled207` (`:211`), `HeldBelay207` (`:216`), `HauledBy207` (`:224`), `BelayFor207` (`:238`).
  - pinned under the slab: `Pinned207` (`:310`); blacked out: `Blackouts207` (`:252`). **Lay still and was not pinned: no positive record.**
  - outran the collapse: `Escaped207` (`:422`).
  - the footprints: `Prints207`, the furthest print reached (`:446`); falls off the bridges: `Falls207` (`:331`).
  - `Landing207` (`:334`), `Hatch207` (`:230`, `:336`), `Surface207` (`:337`), `Eyes207` (`:391`), `Reached207` (`:394`).
  - climbed out at the end: `Outcome` = `climbed_out` (`:338`).
- **Proposed bleed-out:** *whose prints they were.* In the still light the lamps burn only while a reader stands
  still, and in the dark a dusty board gives under a reader who moves; one way across is worn pale and always holds
  (`docs/STILL_LIGHT_0_4_385.md:12-13`, `:21`; `TrialRooms.stillLight`, `L/TrialRooms.java:160`). For a reader with `Outcome` = `climbed_out` (so `Prints207`
  reached the far side), the first time the lamps go out on them there, their own footprints show two boards ahead
  along the worn way, to them alone, until the lamps next come on. Once. Same verb: walk in the dark over a drop by
  putting your feet where your prints already are. The prints in the Pitt are already sent to one reader only
  (`l.sendParticles(p, …)`, `L/PittGame.java:442-443`), so the same means would do.
- **Fit:** 4.

## 31. CLOSING_HALL — "House of Leaves: the closing hall" (Mark Z. Danielewski)

- **Source:** `L/VignetteSources.java:44`; enum `L/LabyrinthPlace.java:409`. ONE_SHOT, slot 139; dealt only in the dark band (`DarkHalls.horror`, `L/DarkHalls.java:61`).
  Doc: `docs/CLOSING_HALL_0_4_209.md`.
- **Controllers:** `L/ClosingHall.java` (`arrive` :111), `L/ClosingHallSite.java`.
- **What the body does:**
  - **Takes a child by the hand** (they keep at the reader's heel); **takes the second onto their back**, which
    slows them to a crawl's pace (`docs/CLOSING_HALL_0_4_209.md:53-54`).
  - **Sends a child into the squeeze first**; crawls it after them (`:59-61`).
  - **Goes back** into a hall one block wide and high for the last child, pushes the child through, and dies there (`:62-63`).
- **Records** (personal store, CLOSING_HALL; survive):
  - sent a child through: `Sent209` (`L/ClosingHall.java:180`, `:204`); held one: `Held209` (`:210`).
  - went back: `WentBack209` (`:195`), with `Outcome` = `went_back` (`:197`).
  - both through: `Settled209` (`:356`) and `Outcome` = `sent_them_through` (`:361`); runs: `Runs209` (`:129`).
  - a child left in the wall: `LeftBehind209` (`:358`).
  - It already bleeds out after a failure: on every later visit to the dark halls the first door the reader opens
    has a small handprint on its inside, for them alone (`docs/CLOSING_HALL_0_4_209.md:76-77`).
- **Proposed bleed-out:** none fits. The House's own closing place, the corner pressure hall, already waits for
  bodies and keeps a lane open (`docs/HAZARD_VARIETY_0_4_80.md`, slot 88), so there is nothing there to spend a
  reprieve on; and leading or carrying somebody has no counterpart in a hall. (The nearest is the Truant's wrist
  hold, `HallWalkers.cover`, `L/HallWalkers.java:347`; I would rate anything built on it 2.)
- **Fit:** 0.

## 32. STOREROOM — "House of Leaves: Johnny's storeroom" (Mark Z. Danielewski)

- **Source:** `L/VignetteSources.java:45`; enum `L/LabyrinthPlace.java:411`. ONE_SHOT, slot 140. Doc: `docs/STOREROOM_0_4_210.md`.
- **Controllers:** `L/Storeroom.java` (`arrive` :97-99, `backOut` :270-276), `L/StoreroomSite.java`.
- **What the body does:**
  - **Takes three things off the shelves** (the ink, the needles, a thing of their own) with their back to the door.
  - **Does not turn round**, while breathing comes up behind them. Each look round costs: the shelves come in a
    block; the third look shuts them (`docs/STOREROOM_0_4_210.md:62-76`).
  - **Backs the length of the room into the door, which opens behind them** (`backOut`).
- **Records** (personal store, STOREROOM; survive, `arrive` resets nothing):
  - the things taken: `Has210`, a bitmask (`L/Storeroom.java:147`, `:148`, `:160`); their own thing chosen: `Own210` (`:117`).
  - looks round: `Looks210`, a count (`:217`).
  - backed out without turning: `Outcome` = `did_not_turn_round` (`:275`).
  - the hand on the shoulder: `Knocked210` and `Gone210` (`:258`).
- **Proposed bleed-out:** *he was behind you.* In the House the same Johnny follows a reader: "He keeps seven
  blocks behind them, and stops when they look round" (`docs/HALL_WALKERS_0_4_820.md:36`; `HallWalkers.follow`,
  `L/HallWalkers.java:361-375`; the look is read at `:366`). Left unlooked-at he only trails them and goes after ninety
  seconds (`:374`). For a reader with `did_not_turn_round`, the first time he follows them and they walk on a quarter
  of a minute without once looking round, he stops trailing and does his help turn instead: he comes past with the
  lamp up and holds it at their way on (`HallWalkers.help`, `:275`). Once. Same verb, same man: do not turn round for
  what is behind you. It is a changed response, not a rescue; following costs a reader nothing today.
  STOREROOM is also the cleanest second earner for anything built on "back away without turning".
- **Fit:** 4.

## 33. STILLNESS — "House of Leaves: the growl" (Mark Z. Danielewski)

- **Source:** `L/VignetteSources.java:46`; enum `L/LabyrinthPlace.java:413`. ONE_SHOT, slot 141. Doc: `docs/STILLNESS_0_4_211.md`.
- **Controllers:** `L/Stillness.java` (`arrive` :94-97, the far door :141-143, `over` :215-248, `gore` :250-253), `L/StillnessSite.java`.
- **What the body does:**
  - Moves quietly down a low hall (noise carries; a jump is the loudest).
  - **Stands perfectly still while it stands over them and breathes**, counted breath by breath, **even when it
    pushes at them with its head** to see if they will move (`L/Stillness.java:236-240`). Moving under it is the horns (`:230-231`).
  - Can raise a shield, which takes the horns once (`gore`).
  - In company, one reader's noise can draw it off another (`:220-226`).
- **Records** (personal store, STILLNESS):
  - stood it out: `Stood211`, with how many breaths and shoves, `Breaths211`, `Pushes211` (`L/Stillness.java:245`; also `:222` when
    another reader's noise drew it off first, which also writes `Drawn211`, and `Drew211` on the other reader, `:223`).
    `Stood211`, `Drawn211` and `Drew211` are **not durable**: `arrive` removes them (`:96`) on every arrival except while the
    account is ready and unread (`:95` returns first), and being gored removes `Stood211` (`:253`). `Breaths211` and
    `Pushes211` are never removed.
  - the durable record: `Outcome` = `let_it_breathe` (`:143`), given at the far door to a reader with `Stood211`.
  - gored: `Gored211`, a count (`:253`) — survives.
  - "stood the whole of it" as against "was drawn off by a friend's noise" is told apart only by `Drawn211`, which
    is not durable. If the ability should go only to a reader who stood it out alone, write a lasting key at `:245`.
- **Proposed bleed-out:** *it walks past.* In the quiet hall, noise sends a tall walker down the hall, and "each
  reader it passes returns to the entrance" (`docs/HAZARD_VARIETY_0_4_80.md`, slot 80). The test is one line:
  `for(var r:here)if(r.own.getInt("Swept")!=w.getInt("Generation")&&r.player.getZ()-b.getZ()<=z+1){…back(r.player,b);}`
  (`L/HazardVariety.java:171`). For a reader with `Outcome` = `let_it_breathe`, standing perfectly still as it reaches
  them is enough, once: it walks through where they stand and goes on, and they keep their place in the hall.
  Same verb exactly, against the House's own thing that comes down a hall at a sound; per reader already (`Swept` is
  each reader's own); nothing to teach, since a reader who makes no noise never meets the walker at all.
- **Fit:** 5.

## 34. LINE — "House of Leaves: the line" (Mark Z. Danielewski)

- **Source:** `L/VignetteSources.java:47`; enum `L/LabyrinthPlace.java:415`. ONE_SHOT, slot 142. Doc: `docs/LINE_0_4_212.md`.
- **Controllers:** `L/Line.java` (`arrive` :87-88, `take` :107, `letGo` :108-110, the drag :164-169, `reach` :185-194, `reeled` :196-215), `L/LineSite.java`.
- **What the body does:**
  - **Takes hold of a thin taut line and follows it by hand through total dark** (taking it lifts the blindness,
    `:107`; letting go brings it back, `:110`).
  - **Holds on while something walking the line drags them back** across the floor (`:166-168`), or **lets go** to be rid of it.
  - Pulls on the line to warn whoever is out there (`:100`).
- **Records** (personal store, LINE):
  - holding: `Holding212` — a live value, put to false on arrival (`L/Line.java:88`).
  - let go: `LetGo212`, a count (`:109`) — survives. It came near: `Near212` (`:167`, removed when reeled, `:198`). Dragged: `Dragged212`, a count (`:168`) — survives.
  - held on to the end: `Outcome` = `held_on` (`:187`) and `Found212`, the day (`:188`) — survive.
  - reeled all the way: `Reeled212`, a count (`:198`); what was taken and tied to the line's end: `Tied212`, `Gone212` (`:205`; `Tied212` is removed when it is given back, `:190`).
  - It already bleeds out: a reeled reader comes to three doors shallower with the line wound round their arm, an
    item that will not come off until they sleep (`Wound212` on the item, `:209`; `docs/LINE_0_4_212.md:49-51`).
- **Proposed bleed-out:** *a line to hand.* The dark halls are the House's own total dark, and the forking hall
  has two branches that end (`docs/DARK_HALLS_0_4_208.md:30`). For a reader with `Outcome` = `held_on`, the first time
  they stand at that fork with no light burning (theirs spent, or taken), an empty hand on the wall finds the line:
  it draws taut for a few blocks along the branch that goes on, for them alone. Once. Same verb: in the dark, put
  out a hand and follow what it finds.
  Larger to build than the others (it needs the hall's true branch known to the code; I did not check how the fork
  records it), and it shares its moment, "no light in the dark hall", with OWN_LIGHT, which fits better.
- **Fit:** 4.

## 35. OWN_LIGHT — "House of Leaves: your own light" (Mark Z. Danielewski)

- **Source:** `L/VignetteSources.java:48`; enum `L/LabyrinthPlace.java:417`. ONE_SHOT, slot 143. Doc: `docs/OWN_LIGHT_0_4_213.md`.
- **Controllers:** `L/OwnLight.java` (`arrive` :76-79, `turn` :137-141, `followed` :164-172, `reach` :174-181, `home` :182, `allowsPlacing` :228), `L/OwnLightSite.java`.
- **What the body does:**
  - **Sets torches down along a branch** as they go, their own, from their own pack.
  - Walks level with a double beyond the wall that does what they do, then moves before they do (`:134`).
  - When it comes through behind them and **takes their torches down one by one on its way back** (`:155-161`),
    **goes on without following it.** Following it back loses every torch (`followed`).
  - Reaches the far room, where the torches are "every one, burning in the order you set them down" (`:180`).
- **Records** (personal store, OWN_LIGHT; `arrive` at `:79` removes `Run213`, `Torches213`, `Turned213`, `Followed213`, `TurnZ213`,
  `Taken213` and puts `Placed213` to 0, so those are live values of one visit):
  - torches set down: `Placed213` and the list `Torches213` (`L/OwnLight.java:92`) — reset.
  - it moved first: `Early213` (`:134`) — survives. It turned: `Turned213` (`:138`) — reset. It left: `Gone213` (`:151`) — survives.
  - torches it took: `Taken213` (`:159`, `:166`) — reset. Followed it back: `Followed213` (`:165`) — reset.
  - went on: `SetBack213`, how many torches were set back in the far wall (`:178`), and `Outcome` = `let_it_take_them` (`:179`) — **survive**.
  - It already bleeds out, into the reader's own world: it goes to their bed first (`Home213`, `Note213`, `:182`; `Left213`, `:190`;
    `docs/OWN_LIGHT_0_4_213.md:53-57`).
- **Proposed bleed-out:** *set back, burning.* In the dark halls the House takes one of a reader's set-down
  lights when it is far from them and nobody faces it: the block is simply removed, "no drop, a low rumble"
  (`DarkHalls.takeTorch`, `L/DarkHalls.java:198-208`; the removal is `:204`). For a reader with `Outcome` =
  `let_it_take_them` and `SetBack213` above 0, the first light the House takes from them afterwards is not lost: when
  they reach that hall's way on, it is there, set in the wall beside the door, burning. Once.
  Same verb and the same loss, with the story's own ending: let it take your light, do not go back for it, and
  find it ahead of you. Per reader already (`LIGHTS` and `PLAN` are keyed by reader, `:199`). Nothing is taught:
  the reader does nothing new, and the House answers differently.
- **Fit:** 5.

## 36. POLYBIUS — "Polybius" (the arcade legend)

- **Source:** `L/VignetteSources.java:81`; enum `L/LabyrinthPlace.java:419`. MULTI_VISIT, slot 144. Docs: `docs/POLYBIUS_0_4_217.md` and the other `docs/POLYBIUS_*` files.
- **Controllers:** `L/Polybius.java` (`arrive` :81-85), `L/PolybiusSite.java`, `L/PolybiusScores.java`, client `PolybiusScreen`.
- **What the body does:** stands at cabinets and plays screen games. The one bodily choice is to **walk away from
  the black cabinet without a fourth play.**
- **Records** (personal store, POLYBIUS; `arrive` clears `Lost217`, `Plays217`, `Call217` for a new night, `:85`):
  - games played: `Games217` (`L/Polybius.java:165`), `EverPlayed217` (`:151`), best scores `Best217_<game>` and `Rank217_<game>` (`:336`).
  - the fourth play: `Fourth217` (`:126`). Walked away: `Walked217` (`:337`) and `Outcome` = `walked_away` (`:338`) — survive.
  - taken by it: `Struck217`, `Taken217` (`:347`, `:368`).
  - Its prizes are items and already go out with the reader.
- **Proposed bleed-out:** none fits. The play is on a screen; walking away is a refusal, not a thing done with
  the body that a hall could ask for again.
- **Fit:** 0.

## 37. REPLACEMENT — "The replacement" (original to the House)

- **Source:** `L/VignetteSources.java:98`; enum `L/LabyrinthPlace.java:421`. MULTI_VISIT, slot 145. Doc: `docs/REPLACEMENT_0_4_218.md`.
- **Controllers:** `L/Replacement.java` (`hasCompanion` :84, `arrive` :92-93, `openCrate` :209-222, the walk home :250-255, `leftBehind` :269), `L/ReplacementSite.java`.
- **What the body does:**
  - Walks a boarded street with a thing at their heel that barks or meows in place of their own animal, and cannot be shaken off.
  - Crouches (it lies down); touches it.
  - **Opens the crate in the back bedroom and lets their own companion out** (`openCrate`): "comes out low and
    fast, and doesn't leave your side" (`:218`). **Walks it back down the street and home** (`:250-253`).
- **Records** (personal store, REPLACEMENT):
  - has a companion with them in the House: `Companion218`, noted every two seconds while in the House (`L/Replacement.java:88`;
    read by the dealer through `hasCompanion`, `:84`). This is the House telling the vignette something; see the closing notes.
  - crouched: `Crouched218` (`:177`). It lay down: `Lay218` (`:186`) — removed on arrival (`:93`).
  - opened the crate: `Freed218` (`:216`) — **removed on every arrival** (`:93`). The durable form is `Freed218Count`, how many
    animals were let out (`:216`, `:247`).
  - it stood up: `Stood218` (`:220`) — removed on arrival.
  - took their own home: `TookHome218` and `Outcome` = `took_it_home` (`:253`) — survive.
  - left without it: `TimesLeft218` (`:271`), `LeftBehind218` (`:295`) — survive.
- **Proposed bleed-out:** *open the cage.* The Mother of Strays keeps tamed animals that died, and gives one back
  only for a loved object or a story's offering (`canRecoverPet`, `L/MotherCollection.java:445-453`; `docs/MOTHER.md:7`). For
  a reader with `TookHome218`, one of their own kept animals comes away with an empty hand, once: they open what she
  keeps it in and it comes out to them. Same verb (open the cage and let your own animal out), spent on the one
  House figure who collects animals. The rule is already per owner (`player.equals(entry.owner)`, `:449`) and the flag is
  readable while the reader is offline.
  I rate it 3: it waives a price rather than putting the body to use, and one story's reward already serves as an
  offering there (`vignetteOffering`, `:452`).
- **Fit:** 3.

# infra: how features in the House's own places are tested, hinted, synced and drawn

Assignment "infra" for the House verbs / bleed-out planning. Read-only research; nothing in the repository was changed,
no gradle, no build, no test, no game was run.

All paths are relative to the repository root `/home/user/the-oldest-house`. Java paths are shortened: `gametest/X.java`
means `src/main/java/io/github/knaitoe/theoldesthouse/gametest/X.java`, likewise `labyrinth/`, `house/`, `client/`,
`network/`. "NeoForge sources" means `build/moddev/artifacts/neoforge-21.1.251-sources.jar` (the mod's own build
artifact, read with `unzip -p`; nothing extracted to disk).

## 0. State of the repository, and what was and was not checked

| Item | Value |
|---|---|
| Commit the line numbers were last verified at | `e56393ec2` (HEAD at 2026-12-20 15:20 UTC, clean working tree) |
| Commit the research began at | `fc84619de` |
| Commits that landed while this was researched (another job's work, not mine) | `a73fdf0c9` "The House's own ground: one line between the House and every story" (adds `labyrinth/HouseGround.java`, `gametest/HouseGroundTests.java`); `e56393ec2` "What a story leaves in a reader's hands..." (adds `labyrinth/HouseAbilities.java`, `gametest/HouseAbilityTests.java`; edits `labyrinth/AccountAfterwards.java` +7/-2 and `labyrinth/WitnessAccount.java` +2) |
| Effect on this map | None of the older files cited here was touched by those two commits (`git diff --stat fc84619de..HEAD`: six files, the four new ones and the two named). The four new files are described in 1.10, 2.4 and 5. The repository may move again after this was written. |
| Versions | Minecraft 1.21.1, NeoForge 21.1.251, `mod_id=the_oldest_house`, `mod_version=0.4.810` (`gradle.properties:10,12,15,19`). Docs go to 0.4.822 (`docs/PEOPLE_LIGHTS_0_4_822.md`); code comments already say 0.4.824. |

**Late note, 15:32 UTC.** When this map was finished the working tree held uncommitted edits by another job to two
files cited here: `gametest/HallWalkerTests.java` (+3/-1) and `gametest/HouseAbilityTests.java` (+77). The edit to
`HallWalkerTests` adds `@AfterBatch(batch="hall_walkers_hearing")` after line 43 with the comment "A batch of its own:
the cases of one batch run at once, and these all stand in the one hall with the one man", and moves the
furniture-noise case (line 128 at `e56393ec2`) into that batch. That is the fix for the shared batch described in 1.7.
Once it is committed, every `HallWalkerTests.java` line number after 43 in this map is two too low, `_hall_walkers`
has no batch with two cases, and risk 5's example and open question 7 are settled. All line numbers in this map are
for the committed `e56393ec2`.

Checks that were run (read-only) and their results:

- `python3 -B tools/structure_groups.py --check` at `e56393ec2`: exit 0, prints
  `main 1971 cases in 51 namespaces; rest 914 in 8; sweep 102; 2987 declared`.
  (At `fc84619de` it printed `main 1966 ...; 2982 declared`.)
- Batch statistics, per-namespace counts and line numbers: computed with in-memory read-only Python over committed sources.
- Framework behaviour: read from the NeoForge sources jar (file and line given where used).

Could not be determined from the repository (said again where it matters):

1. The current real duration of the build job's main half, of the exploration job, or of any other CI job. The only
   durations in the repository are old comments in `.github/workflows/build.yml` (quoted in 1.4).
2. Whether `gametest/HallWalkerTests.java`'s two cases that share one batch really leak a player (1.7); it follows from
   reading, it was not run.
3. Whether two `@GameTest` methods with the same name in different classes would collide. Test names are the bare
   lower-cased method name (NeoForge sources `net/minecraft/gametest/framework/GameTestRegistry.java:143`); the registry
   does not check uniqueness at registration. Not explored further; the project's long sentence-like method names make
   it unlikely.
4. `docs/HOUSE_HANDS_0_4_824.md` is named by `labyrinth/HouseGround.java:15` and `labyrinth/HouseAbilities.java:20` and
   does not exist yet.

---

## 1. Game tests

### 1.1 What the framework really does (verified in the NeoForge sources)

| Fact | Where it is in the NeoForge sources | Consequence here |
|---|---|---|
| The enabled namespaces come from the system property `neoforge.enabledGameTestNamespaces`. | `net/neoforged/neoforge/gametest/GameTestHooks.java:65-66` | Set by `build.gradle:271` from `-PgameTestNamespaces`, default = the long list in that line. |
| A case's namespace is `@GameTest(templateNamespace=...)` if set, else its class's `@GameTestHolder` value. | `GameTestHooks.java:85-92` | `tools/structure_groups.py:70-92` reads cases the same way (override at 85, holder at 88-89). |
| A `@GameTest` is registered only if its namespace is enabled. | `net/minecraft/gametest/framework/GameTestRegistry.java:54-60` | A job that runs one namespace runs only that namespace's cases. |
| `@BeforeBatch` / `@AfterBatch` methods are registered for every method of every `@GameTestHolder` class, whatever is enabled. | `GameTestRegistry.java:71-72` | |
| Two `@AfterBatch` (or two `@BeforeBatch`) methods with the same batch name throw `RuntimeException("Hey, there should only be one ... method per batch. Batch 'x' has more than one!")` at registration. | `GameTestRegistry.java:75-85` | An `@AfterBatch` batch name must be unique across the whole mod, or every test job fails at start-up, not only the one that runs the class. Today all 2,163 are distinct (computed). |
| Test name = method name lower-cased; with `@PrefixGameTestTemplate(false)` there is no class prefix. Structure = `<namespace>:<template>`. Batch name = the raw `batch` string. | `GameTestRegistry.java:138-145` | `template="empty"` needs `src/main/resources/data/<namespace>/structure/empty.nbt`. Batch names are global, not per class. |
| Cases are grouped by batch name (`Collectors.groupingBy`, so no source order), 50 at most per batch. | `net/minecraft/gametest/framework/GameTestBatchFactory.java:15-26` | Never depend on one batch running before another. |
| One batch at a time. All the cases of a batch are put on the ticker together; when every one is done (passed or failed) the after-batch function runs once, then the next batch starts. | `net/minecraft/gametest/framework/GameTestRunner.java:83-133` (log line 92, before 93, after 100, next 104, add 133) | **Cases of one batch run concurrently. Cases of different batches never overlap.** A failed or timed-out case still gets its `@AfterBatch`. |
| A case's method body runs, and its sequence then starts, in the same server tick. A sequence runs step after step in that tick until a step throws; `thenWaitUntil` is simply retried next tick. | `net/minecraft/gametest/framework/GameTestInfo.java:120-155`, `GameTestSequence.java:73-116` | Game time does not advance inside one `thenExecute`, and not between two `thenExecute` steps that follow each other either. |
| A case's clock is the test level's game time since it started (`tickCount = level.getGameTime() - startTick`), failed when it passes `timeoutTicks`. | `GameTestInfo.java:121,142-150` | The test server runs ticks as fast as it can ("about 910 ticks a second", `docs/REVIEW_REPAIRS_0_4_767.md:320`), so `timeoutTicks=1200` can be little more than a second of wall time. |
| `thenIdle(n)` = `thenExecuteAfter(n, nothing)`: waits until the case's tick is `n` past the last finished step. | `GameTestSequence.java:28-47` | The way to let real server ticks pass. |

### 1.2 Namespaces: `@GameTestHolder`, `build.gradle`, `empty.nbt`, `tools/structure_groups.py`

- Every test class is `@GameTestHolder(TheOldestHouse.MOD_ID+"_something") @PrefixGameTestTemplate(false)` and every case
  is `@GameTest(template="empty", batch="...", timeoutTicks=...)`.
- A namespace exists when three things are true:
  1. it is in the default list in `build.gradle:271`
     (`systemProperty 'neoforge.enabledGameTestNamespaces', providers.gradleProperty('gameTestNamespaces').getOrElse(project.mod_id + ',' + ... + project.mod_id + '_hall_walkers')`);
  2. `src/main/resources/data/<namespace>/structure/empty.nbt` exists (135 bytes, the same file in every namespace;
     61 namespaces have one);
  3. a class holds cases in it.
- `tools/structure_groups.py` (134 lines) splits the default list for CI:
  `REST = ['pinehook','bike_night','borrasca','lake_house','playtest492','pell','together','until_evening']`
  (`tools/structure_groups.py:32`), `SWEEP = ['group']` (`:35`); "The main half is the default list less REST, so a
  namespace added to that list is run without a second list to keep here" (`:11`). `--check` fails when a declared
  case sits in a namespace the default list never runs. It counts **committed** Java sources only
  (`git ls-files`, `tools/structure_groups.py:61-67`: "local probes that are never committed are not cases CI runs"),
  so a new test class is invisible to it until it is committed.
- Other gradle switches (`build.gradle`): `-PgameTestMethods` -> system property `the_oldest_house.selectedGameTests`
  (`:264`), `-PgameTestDirectory` (default `run`, `:266`), `-PgameTestHeap` (default `6g`, `:270`).
- `gametest/NativeCaseSelection.java:10-25` is the `the_oldest_house_selected` namespace: a `@GameTestGenerator` that
  runs the `Class#method` names given in `-PgameTestMethods`; each source namespace needs a byte-identical alias copy
  of its template at `data/the_oldest_house_selected/structure/<alias>.nbt`. 38 exist, among them `hall_walkers.nbt`,
  `exploration.nbt`, `interior_review.nbt` and `the_oldest_house.nbt` (listed), so a case in any of those four namespaces
  can be named in the quick job's `Class#method` list (`build.yml:277`) without adding a file.

Declared cases per namespace at `e56393ec2` (from `tools/structure_groups.py`'s own functions):

| Half | Cases | Namespaces (suffix after `the_oldest_house`, with cases) |
|---|---|---|
| main | 1,971 in 51 | (plain) 404, _architecture 6, _writing 6, _hotel 14, _literary 298, _fan488 3, _ghosts 42, _doors 6, _seam 7, _staircase 16, _multiplayer 87, _multiplayer_story 19, **_exploration 410**, _caver 14, _goatman 32, _charge 1, _mirrorcheck 1, _playtest488 12, _nightclub 2, _wake 14, _goatman_windows 6, _goatman_entry 7, _uncanny 60, _uncanny_environment 1, **_interior_review 19**, _handling 3, _backseat 5, _service 9, _silo 3, _foyer 5, _goatman_meal 3, _house_read 94, _tailoring 6, _coop 16, _second_person 12, _lodging 34, _longer 22, _cast 48, _king 15, _not_yet 8, _waxworks 6, _cold_room 6, _tether 75, _starward 18, _pieces 6, _last_seen 11, _fallow 13, _the_list 35, _food 3, _he_did_it 16, **_hall_walkers 12** |
| rest | 914 in 8 | _pinehook 14, _bike_night 126, _borrasca 51, _lake_house 21, _playtest492 11, _pell 68, _together 98, _until_evening 525 |
| sweep | 102 in 1 | _group 102 |

Batch statistics at `e56393ec2` (computed; cases are attributed to their class's holder, so the four
`templateNamespace` overrides are counted under the plain namespace here):

| | Cases | Named batches | Cases in the default batch | Batches with more than one case |
|---|---|---|---|---|
| whole suite | 2,987 | 2,488 | 499 | 44 |
| `_hall_walkers` | 12 | 11 | 0 | 1 (`hall_walkers_holloway`, 2 cases) |
| `_exploration` | 410 | 343 | 50 | 9 (`above_rules` 5, `kitchen_voice` 4, `hallway_loops` 3, `playtest_notes` 3, `exploration_hall_changes` 3, four of 2) |
| `_interior_review` | 19 | 19 | 0 | 0 |
| plain `the_oldest_house` | 408 by holder | 158 | 230 | 8 |

No batch name is used by more than one class. 2,163 `@AfterBatch` methods, all with distinct names; 327 named batches
have no `@AfterBatch` (mostly cases with no shared fixture).

### 1.3 The CI jobs (`.github/workflows/build.yml`, 3,671 lines)

Every job but `quick` has `needs: quick` (35 jobs). Two limits apply to a test run: the step's `timeout-minutes` and the
command's own `timeout ... Nm gradle runGameTestServer`.

| Job (start line) | What it runs | Limits (step / command) | How it counts success |
|---|---|---|---|
| `quick` (15) | `gradle jar` (44); branding check; the "Verify writing atlas structure" step 50-251 = Pillow install, five plain verifiers and about 195 `tools/*.py --check` lines, last one `python3 tools/structure_groups.py --check` (251); a unittest (254); "Native smoke" 256-271 (`_charge,_mirrorcheck`, expects 2 passed); "Native machinery, yard, drawing and hazard interactions" 273-284 (`the_oldest_house_selected` with a hand-written `Class#method` list at 277) | smoke 6 min / 5m (257, 265); interactions 10 min / 8m (274, 278) | passed == number of names |
| `build` (286) | small focused runs (907-927: `_playtest488,_nightclub` 4 min/3m; `_architecture` 13 min/12m), then **"Structure game tests" 936-989: the main half**, `-PgameTestNamespaces=$(python3 tools/structure_groups.py namespaces main)` (978), `JAVA_TOOL_OPTIONS: -Xmx6g` (947), view and simulation distance 3 (950) | **105 min / 100m** (945, 978) | no `OutOfMemoryError` in the log and `passed >= declared main` (983-987) |
| `structure-rest` (1271) | the rest half (`namespaces rest`) | 95 min / 90m (1294, 1327) | same shape |
| `group-sweep` (1376) | `_group` | 95 min / 90m (1399, 1432) | same shape |
| `exploration-pass` (1981) | `-PgameTestNamespaces=the_oldest_house_exploration` (2008), `-Xmx4g` (2003) | **16 min / 14m** (2001, 2008) | `passed == declared`, where declared = every class whose holder matches the `_exploration` regex (2012-2016: "Every class that holds exploration cases, not a hand-kept list (run 1392: the draft and trace rooms' cases were missed)") |
| `interior-gameplay` (3370) | 7 draw `--check`s (3395-3401); `_interior_review` (3407); `_service` (3424); `_handling` (3438); two xvfb client renders | **job 15 min** (3373) / 6m per run | `_interior_review`: `(\d+) GAME TESTS COMPLETE` == declared, where declared is summed over a **hand-kept class list** `('VignetteInteriorTests.java','DomesticLivesTests.java','PlaytestScenery130Tests.java','ArchiveReaderFilesTests.java')` (3412-3414); also needs `build/interior-environment-proof/*.json` |
| focused vignette jobs (1481-3327, 3505, 3610) | one or a few namespaces each: `_hotel` 13/12m, `_uncanny` 8/7m, `_literary` 27/26m, literary neighbours 31/30m, `_doors` 15/14m, `_staircase` 9/8m, `_multiplayer,_multiplayer_story` 15/14m, `_goatman...` 12/11m, `_bike_night` 19/18m, `_pell` 13/12m, `_lodging` 13/12m, `_longer` 13/12m, `_king` 13/12m, `_not_yet` 13/12m, `_last_seen` 27/26m, `_waxworks` 13/12m, `_cold_room` 13/12m, `_pieces` 8/7m, `_fallow` 31/30m, `_the_list` 31/30m, `_pinehook` 19/18m, `_until_evening` 19/18m, `_second_person` 19/18m, `_caver` 9/8m, `_house_read,_tailoring,_coop` job 15/7m | as listed | per job |

Namespaces with **no** focused job (not named anywhere in `build.yml`; they run only in the build job's main half):
`_hall_walkers`, `_food`, `_he_did_it`, `_tether`, `_starward`, `_cast`, `_writing` (grep counts of 0), and the plain
namespace has no job of its own either.

Nothing in CI, tests, docs or tools mentions `FurnitureSlide`, and no CI step runs `tools/run_door_swing_proof.py`:
the furniture payload and its client animation have no test and no doc (see 3).

### 1.4 Which namespace should new House-wide tests live in, and how much headroom does it have?

**Answer: `the_oldest_house_hall_walkers`.** It is where the two newest House-wide classes were put on 2026-12-20
(`gametest/HouseGroundTests.java:16`, `gametest/HouseAbilityTests.java:16`), next to `gametest/HallWalkerTests.java:30`.
It is in the default list (`build.gradle:271`), so it runs in the build job's main half with nothing else to edit: no
hand-kept class list, no focused job, no per-job count to keep in step. A new class there needs no change to
`build.gradle`, to `build.yml` or to `tools/structure_groups.py`.

If a separate namespace is wanted instead, the template is commit `80b12fc07` ("Truant and Holloway in the corridors
...", 0.4.820), which touched exactly: `build.gradle` (the default list), `data/the_oldest_house_hall_walkers/structure/empty.nbt`,
`gametest/HallWalkerTests.java`, `docs/HALL_WALKERS_0_4_820.md` (line 71 names the test class and namespace),
`docs/DESIGN_DOCUMENT.md`, `docs/VIGNETTE_RELEASE_CHECKLIST.md`. No `build.yml` change was needed.

Why not the other two places House-side tests live today:

| Namespace | Who is there | Problem for new House-wide tests |
|---|---|---|
| `_exploration` | `FireDoorsTests` (:20), `TraceRoomTests` (:28), `ExplorationPassTests` (:23), QuietRooms, Truant, HazardVariety, HallwayVariants, FamiliarRoom, Kitchen, HouseKeeping, Yard, Sphinx, Tension tests | Runs twice (main half and `exploration-pass`). The focused job stops the command at **14 minutes** with 410 cases already in it (`build.yml:2001,2008`); the limit was raised once before, "from eight minutes to fourteen" (`docs/INTEGRATION_0_4_712.md:14`). Its current duration is not in the repository. Counting is automatic there, so nothing else breaks. |
| `_interior_review` | `DomesticLivesTests` (:24) | The job has a 15-minute limit and a hand-kept class list (`build.yml:3373,3412`). A new class in this namespace that is not added to that list makes `completed == declared` false and fails the job. Adding cases to `DomesticLivesTests` itself is counted correctly. |
| plain `the_oldest_house` | `DoorSoundTests` (:23), `AdvancementTests` (:19) | Works (main half only), but 230 of its cases share the default batch and run concurrently (1.1); a fixture that swaps the world's saved data (1.5) must not be used in the default batch. |

Headroom of the main half, as far as the repository says:

| Evidence | Source |
|---|---|
| Limits: step 105 minutes, command 100 minutes | `build.yml:945,978` |
| "Run 1493: 819 batches ran in 75 minutes and about 90 never started, so the limit is 105." | `build.yml:939` |
| "Run 1576: the whole suite took 97m48s in run 1575 ... this job runs the main half (about 47 minutes in run 1575) and structure-rest runs the long vignettes (about 50)." | `build.yml:942-944` |
| Main-half size at the oldest revision that has `tools/structure_groups.py` (`e29a42129`, 2026-11-21): about 1,482 cases (computed from that revision, approximate). At `91d6e21e5` (2026-12-05): about 1,533. Today: 1,971. | computed |

So the only measured figure is about 47 minutes for roughly 1,480 cases, about 1.9 s a case. (Run 1493's 819 batches in
75 minutes, for the whole suite of that time, is about 5.5 s a batch.) Scaled linearly to 1,971 cases that is about 62 minutes, **an estimate of 35 to 40 minutes of headroom**
against the 100-minute command limit. This is arithmetic, not a measurement: the date of run 1575 is not in the
repository and neither is any later duration. At about 2 s a case, fifty new one-case batches would add under two
minutes. The pass rule is `passed >= declared main`, so a batch that never starts because the limit was hit fails the job.

### 1.5 Fixtures

There is no test world with the House in it. `gametest/HouseTestLevel.java:20-40` installs the two House dimensions on
the vanilla test server ("The vanilla GameTest server omits data-pack dimensions; install a native test House level"),
on a flat generator. Every fixture then stands a place up far from the test structure and swaps the world's saved data.

**`LiteraryTests.Fixture`** (`gametest/LiteraryTests.java:29-50`, package-private, named in 168 of the 310 test files,
including nearly all the House-side ones below) is the one to reuse:

| Member | Line | What it does |
|---|---|---|
| fields | 30 | `h`, `chunks` (a `NativeTestChunks`), `in` / `out` (the INTERIOR and OUTSIDE House levels), `origin`, the four old stores, `players`, `built`, `oldDay`, `extras` |
| `Fixture(h)` / `Fixture(h, originY)` | 31, 33 | origin `(57000, originY, 57000)`, default y 80. Replaces four saved-data stores with fresh ones (`the_oldest_house`, `the_oldest_house_labyrinth`, `the_oldest_house_mother`, `the_oldest_house_literary_copies`), marks the House spawned at the origin and its interior initialised, `data().setBuilt(LabyrinthBuilder.VERSION, origin)`, and sets the static `LiteraryTests.active` (28) |
| `data()` | 34 | `LabyrinthData.get(server)`: always the store installed **now**, not the one this fixture made |
| `level(place)` | 34 | `out` for outdoor places (`NovelRooms.outside`), else `in` |
| `base(place)` | 34 | `LabyrinthPlaces.base(origin, place)` (`labyrinth/LabyrinthPlaces.java:138`): the place's own slot origin |
| `build(place)` | 35 | `LiteraryRooms.build` + `registerDoors`. **Vignettes only.** A GRAY place is built by the test class (1.6) |
| `player(name, place)`, `arrive`, `leave` | 36, 37, 43 | a test player put inside a place / back at the origin |
| `click(p, place, rel)` | 45 | posts `PlayerInteractEvent.RightClickBlock` straight on `NeoForge.EVENT_BUS` (see 1.9) |
| `reload()` | 48 | writes `LabyrinthData` to NBT and reads it back into the store: "a restart" for persistence asserts |
| `close()` | 49 | clears vignette statics, removes every player in `players` (`NativeTestPlayers.remove`), discards `extras`, releases chunk tickets, restores day time, discards entities inside the room boxes of the places in `built`, puts the four old stores back. **It never removes blocks.** |

Origin heights in use with this fixture: 80 (the default; 132 test files construct it that way, among them
`HallWalkerTests`, `HouseGroundTests`, `HouseAbilityTests`, `ExplorationPassTests`), 144 (one file, `VignetteInteriorTests`),
192 (one, `DomesticLivesTests.java:28`), 240 (one, `VignetteHandlingTests`). Fixtures at the same origin are safe from each other only because batches never overlap
and each `close()` restores the stores; the blocks an earlier class built at that base are still there. Both hall
builders rewrite every cell of the place's room box (`labyrinth/LabyrinthHalls.java:65-75`,
`labyrinth/HallVariations.java:123-132`), so building the hall again resets it; anything a test put outside the room
box, or in a place it did not rebuild, stays for later classes.

Other fixture styles in the House-side tests:

| Style | Example | Notes |
|---|---|---|
| Static `LiteraryTests.Fixture` + one `@AfterBatch` per batch | `HallWalkerTests.java:35-43`, `HouseGroundTests.java:20-23`, `HouseAbilityTests.java:21-26`, `DomesticLivesTests.java:26-28` + `:139,:195`, `TraceRoomTests.java:34-38`, `ExplorationPassTests.java:287-288` | the pattern to copy |
| Own non-static fixture closed in `try/finally` inside the last `thenExecute` | `FireDoorsTests.java:24-43`: origin `(at, 80, at)` with a different `at` per case (150000...), swaps the house and labyrinth stores only, holds chunks in the constructor (33), `run(...)` (41) | no `@AfterBatch`; if the `thenWaitUntil` before it times out, `close()` never runs and the readers and stores stay |
| No fixture: blocks in the test structure, a private `new LabyrinthData()` | `DoorSoundTests.java` (default batch, `h.setBlock`, `h.makeMockServerPlayerInLevel()`), pure cases in `ExplorationPassTests` at `h.absolutePos(BlockPos.ZERO).offset(3700,8,500)` | safe in the default batch because nothing global is swapped |

### 1.6 How a GRAY place gets built in a test

Production builds a place through a **private** dispatcher: `labyrinth/LabyrinthBuilder.java:540-546` `build(server, level, origin, place)`
-> `buildScene` (548-600+), which picks the family (HallwayVariants, yards, `LiteraryRooms`, `HazardVariety`,
`OrdinaryHalls`), then `fillSolid(level, slot)` (590) and a `switch` (598: `STRAIGHT_HALL, BENT_HALL, CROSS_HALL,
QUIET_ROOM, ALCOVE_HALL, OFFSET_HALL, SERVICE_LANDING, JOGGED_HALL, FORKED_HALL, PILLAR_HALL, ZIGZAG_HALL, VAULTED_HALL,
CRUMBLED_HALL -> LabyrinthHalls.build`; stone halls -> `StoneHalls.build` at 670; dark halls -> `DarkHalls.build` at 671).
Tests cannot call it. They call the family builder directly and register the doors by hand:

```java
// gametest/HallWalkerTests.java:53-58 (the helper every case of that class goes through)
var b=f.base(HALL);var room=HALL.room();
then.apply(h.startSequence().thenExecute(()->f.chunks.hold(f.in,new AABB(b.getX()+room.minX()-2,b.getY()+room.minY(),b.getZ()+room.minZ()-2,b.getX()+room.maxX()+3,b.getY()+room.maxY()+1,b.getZ()+room.maxZ()+3)))
    .thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the hall is resident"))
    .thenExecute(()->{LabyrinthHalls.build(f.in,b,HALL);LabyrinthBuilder.registerDoors(f.data(),HALL,b);h.assertTrue(!doors(f).isEmpty(),"the hall has a dealt door");})).thenSucceed();
```

| Step | API | Line |
|---|---|---|
| Where the place stands | `f.base(place)` = `LabyrinthPlaces.base(origin, place)` | `LiteraryTests.java:34`, `LabyrinthPlaces.java:138` |
| Keep its chunks loaded | `f.chunks.hold(level, AABB)` (tickets and a synchronous load); boxes: the room box as above, `IndianLakeRooms.bounds(base, place)` (`labyrinth/IndianLakeRooms.java:19`, used at `DomesticLivesTests.java:145`), or the whole slot `LabyrinthPlaces.slotBounds(origin, place)` (`LabyrinthPlaces.java:201`, helper `holdSlot` at `ExplorationPassTests.java:419`) | `gametest/NativeTestChunks.java` |
| Wait until they are really there | `.thenWaitUntil(()->h.assertTrue(f.chunks.ready(), "..."))`; `ready()` parks 5 ms when not ready because "GameTest can consume 1,200 ticks in under a second"; `entityTicking(level, pos...)` when entities must tick (`FireDoorsTests.java:41`); `NativeTestChunks.blockLight(level, at, want)` for light | `NativeTestChunks.java:49-59, 66-70, 82-92` |
| Build | `LabyrinthHalls.build(level, base, place)` | `labyrinth/LabyrinthHalls.java:63` |
| Furnish, when the test needs the furniture | `LabyrinthDomestic.decorateHall(level, base, place)` (`labyrinth/LabyrinthDomestic.java:40`, used at `ExplorationPassTests.java:290-296`); for the four empty homes, mark the home selected in `DomesticLives.STATE` first (`DomesticLivesTests.java:29-33`, key from `DomesticLives.key(base, home)`, `labyrinth/DomesticLives.java:57`) | |
| Doors | `LabyrinthBuilder.registerDoors(data, place, base)` | `labyrinth/LabyrinthBuilder.java:702` |
| Make the door lead somewhere for one reader | `f.data().deal(uuid, door, placeId, false)`; depth by `f.data().pushReturn(uuid, new LabyrinthData.Waypoint(...))` | `HallWalkerTests.java:45-50` |

What a test-built hall is **not**: it is not carved out of solid (`fillSolid` is skipped, the hall stands in the flat
test level), its vestibule strip is not dressed, and nothing has "arrived" there (no `HouseExperience.arrived`, no
arrival hooks) unless the test calls them. A mechanic that reads the surroundings of the room box, or that depends on
arrival, needs its own setup.

Family builders tests call today (number of test call sites): `LabyrinthHalls.build` 21, `LiteraryRooms.build` 15,
`FamiliarRoom.build` 13, `TruantPlaces.build` 12, `HallwayVariants.build` 12, `OrdinaryHalls.build` 6, `StoneHalls.build` 5,
`TensionRooms.build` 3, `DarkHalls.build` 3, the yard builders 2 to 4 each.

Where the place is, by position: `LabyrinthPlaces.placeAt(origin, pos)` (`LabyrinthPlaces.java:252`); since `a73fdf0c9`
the question "is this the House's own ground" has one answer, `labyrinth/HouseGround.java` (2.4).

### 1.7 Players: made, never ticked, read, removed

**Made.** `NativeTestPlayers.survival(h, name)` (`gametest/NativeTestPlayers.java:22-33`): a real `ServerPlayer` on a
mock connection (`EmbeddedChannel`, `NetworkRegistry.configureMockConnection`), placed with `placeNewPlayer`, in
survival. It receives custom payloads and chat. Add it to the fixture so `close()` removes it:
`var p=NativeTestPlayers.survival(h,name);f.players.add(p);` (`HallWalkerTests.java:59`, `HouseAbilityTests.java:28`,
`DomesticLivesTests.java:34`). 433 uses in the test sources; `h.makeMockServerPlayerInLevel()` (56 uses, e.g.
`DoorSoundTests`) is the lighter vanilla mock.

**Never ticked.** The game does not tick these players ("Gravity for a test player, which the game never ticks",
`gametest/NotYetTests.java:179`; "A mock player is never ticked, so the game's grace after joining never runs out",
`NotYetTests.java:352`, `TetherTests.java:1204`). What follows:

| Consequence | What tests do | Example |
|---|---|---|
| No gravity, no movement, no pose updates | `p.setNoGravity(true)` and `teleportTo`; crouch with `p.setShiftKeyDown(true)` | `HallWalkerTests.java:52`, `DomesticLivesTests.java:160` |
| `PlayerTickEvent` handlers never run | post the event by hand, with `tickCount` lined up | `ExplorationPassTests.java:295-296`: `p.tickCount=p.tickCount/5*5+5;DomesticGlimpses.tick(new PlayerTickEvent.Post(p));` |
| `p.tickCount` stays 0, so a server-tick handler written as `if(p.tickCount%N==0)` runs for a test player on **every** server tick | know it; assert with `contains`, never with equality | `house/HouseExperience.java:109-111` |
| `ServerTickEvent` handlers do run for them | e.g. `labyrinth/DoorSounds.java:228-241` listens for every player in a House dimension; it can put lines on a test player's action bar that the case did not cause | |
| Spawn invulnerability never ends | clear it: `p.invulnerableTime=0` and the private `spawnInvulnerableTime` by reflection | `FireDoorsTests.java:36` |
| A mechanic's own tick must be called | loop it | `HallWalkerTests.java:60` (`HallWalkers.tickAll`), `FireDoorsTests.java:39` (`FireDoors.doors`) |

**Read.** `NativeTestPlayers.messages(p)` (`NativeTestPlayers.java:39-47`) drains the player's channel and returns the
text of every `ClientboundSystemChatPacket` (chat and action bar alike, they are the same packet) plus captions heard;
`sounds(p)` (60-68) and `packets(p)` (70-74) drain it too. Each call empties the channel, so the other kinds of packet
in it are gone: read one kind per step, or use `packets(p)` and sort them yourself. Payload example:
`gametest/HazardVarietyTests.java:197` (`for(var packet:NativeTestPlayers.packets(p))if(packet instanceof ClientboundCustomPayloadPacket custom&&custom.payload() instanceof HazardViewPayload view ...)`);
others at `GhostsLoreTests.java:36`, `FurtherDownTests.java:918,966`, `HouseReadReaderTests.java:47,56` (unwraps `BundlePacket`).

**Removed.** `NativeTestPlayers.remove(p)` (77-81), through `Fixture.close()`. The rule the assignment states is real
and has bitten twice:

- A class with a static fixture needs an `@AfterBatch(batch="...")` for **every** batch that uses it
  (`HallWalkerTests.java:38-43`, six batches, six methods). The after-batch function runs even when the case fails
  (1.1). Without it the fixture's players stay logged in and its swapped stores stay installed for every later batch.
- `docs/REVIEW_REPAIRS_0_4_767.md:293-306`: two readers left logged in (`drawers_let_go`, `drawers_dead`) made run 1926
  fail in a different class ("the real source world has no resident player to keep it active"). The repair: do the
  work, look, restore, "all inside one server tick", and log the reader out.
- `gametest/CityTests.java:103`: "Run 1728: in the camp's batch this case's fixture closed the pass case's player and
  cleared the city's sites in the same tick." Two cases in one batch with one static fixture.

**One case per batch when the class has a static fixture.** `HallWalkerTests.java:128` and `:155` both use batch
`hall_walkers_holloway` and both call `fixture(h)` (130, 157), which starts with `close()` (36). The two cases start
together (1.1). If the first one's `f.chunks.ready()` wait is not satisfied in its first tick, the second case's
`fixture(h)` closes the first fixture before the first case has made its reader; that reader (`hall_scrape`, 132, or
`hall_holloway` and `hall_thief`, 159) is then added to a closed fixture's list and is never removed, the first case's
chunk tickets are never released, and both cases write into one `LabyrinthData` at one base. Neither case removes its
readers itself (checked to the end of both, 151 and 187). Whether this happens in practice depends on that first-tick
wait and **was not verified by running** (an uncommitted edit seen at 15:32 UTC gives the first case its own batch,
`hall_walkers_hearing`; see the late note in section 0); the case at about line 220 already carries the comment "another test's
players may be about".

### 1.8 Time

- Inside one `thenExecute`, and across consecutive `thenExecute` steps, no server tick passes (1.1).
- To let ticks pass: `.thenIdle(n)` (1,874 uses), `.thenWaitUntil(...)` (4,748), `h.runAfterDelay(n, ...)` (383;
  nested in `DoorSoundTests.java:92-100` with `DoorSounds.KNOCK_GAP+1`), `.thenExecuteFor` (133), `.thenExecuteAfter` (58).
- To avoid needing ticks at all, which is what the House-side cases mostly do:
  - pass the time in: `DoorSounds.listen(p, data, 10_000)` (`DoorSoundTests.java:71`; `labyrinth/DoorSounds.java:260`);
  - call the mechanic's tick in a loop: `HallWalkerTests.java:60`, `FireDoorsTests.java:39`;
  - move a saved timestamp back: `LiteraryTests.java:40-41` ("the wait is skipped here by putting the first back in time").
- Real-time waits are different again: `labyrinth/LabyrinthDoors.java:343-352` counts door tries in nanoseconds and
  takes `now` as a parameter so the test can pass it (`ExplorationPassTests.java:118-131`).
- Waits on work other threads do (chunk loading, light) must use the paced helpers in `NativeTestChunks`, not a tick
  count: run 1927 lost a wait for light because 4,000 ticks went by in 4.6 seconds (`docs/REVIEW_REPAIRS_0_4_767.md:310-327`).

### 1.9 Simulating a right-click

| Way | Code | What it exercises |
|---|---|---|
| **The server's own path** (preferred for House verbs) | `p.gameMode.useItemOn(p, f.in, ItemStack.EMPTY, InteractionHand.MAIN_HAND, new BlockHitResult(point, face, pos, false));` - `DomesticLivesTests.java:78-79` (table pulled from its east edge: `Vec3.atBottomCenterOf(table).add(.49,.94,0), Direction.EAST`), `:152-153` (chair back), `:160-162` (crouched turn: `p.setShiftKeyDown(true)` round the call), `:168` (low push: hit y +.2), `:113-118` (drawer, then crouch-take) | `ServerPlayerGameMode.useItemOn` fires `CommonHooks.onRightClickBlock` and returns the cancellation result if a listener cancelled (NeoForge sources `net/minecraft/server/level/ServerPlayerGameMode.java:340-347`), else `blockstate.useItemOn` / `useWithoutItem` (366-378). So it goes through `house/HouseSitting.java:137-153` and through block classes such as `labyrinth/FireDoorBlock.java:81-90`. It does **not** include the packet handler's reach and distance checks (`ServerGamePacketListenerImpl.handleUseItemOn`, NeoForge sources `:1123-1165`), nor the arm swing that handler sends on success (1155-1156). |
| Post the event | `f.click(p, place, rel)` -> `NeoForge.EVENT_BUS.post(new PlayerInteractEvent.RightClickBlock(p, InteractionHand.MAIN_HAND, at, new BlockHitResult(at.getCenter(), Direction.SOUTH, at, false)))` (`LiteraryTests.java:45`) | only event listeners; no block `useWithoutItem`; fixed hit point (block centre, south face), so it cannot test "which part of the furniture was gripped" |
| Call the mechanic | `Wedges.wedge(p, l, lower)` (`TraceRoomTests.java:154-188`), `FireDoors.act(...)` (`FireDoorsTests`), `DoorSounds.listen(...)` | the logic only; skips the dispatcher's gates |

Things the dispatcher checks that a test must satisfy (`house/HouseSitting.java:138-139`): main hand, and the event's
item stack empty. The event's stack is the reader's real main-hand item, not the `ItemStack` argument of `useItemOn`,
so the hand must really be empty (`p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY)`, `DomesticLivesTests.java:147`).
The mechanics add their own gates: within 4 blocks (`labyrinth/DomesticChairs.java:39`, `distanceToSqr > 16`), so the
case teleports the reader next to the furniture first (`DomesticLivesTests.java:76,150`).

No existing test right-clicks a fire door through `useItemOn`, and none asserts the text of a hint that was sent
(1.10, 2.2).

### 1.10 The House-side test classes at a glance

| Class (lines) | Namespace | Fixture | Players | Right-click | What to take from it |
|---|---|---|---|---|---|
| `gametest/HallWalkerTests.java` (229) | `_hall_walkers` | static `LiteraryTests.Fixture` at y 80, `@AfterBatch` x6 (38-43) | `reader(h,f,name)` (59), two readers at 159 | none (calls `HallWalkers.*`) | the cleanest GRAY-hall skeleton: `built` (53-58), `reader` (59), `stand` (52), `ticks` (60), `deep`/`deal` (45-50). Case 128-153 is the furniture-noise case: `HallWalkers.heard(level, p, pos, heavy)` |
| `gametest/HouseGroundTests.java` (76, new) | `_hall_walkers` | same pattern (20-23); the every-place case needs no fixture and has no `@AfterBatch` | one reader (66) | none | walks every `LabyrinthPlace` through `HouseGround.own` (27-50) and positions through `HouseGround.at` in both dimensions and inside a story (54-75) |
| `gametest/HouseAbilityTests.java` (97, new) | `_hall_walkers` | same pattern (21-26), three batches | three readers in one case (35); helpers `reader` (28), `hall` (29), `story` (30) put a reader in a hall or inside a vignette's slot | none | the newest template for per-reader records with several readers, a reader moved between the House and a story, and `f.reload()` for a restart (62-63) |
| `gametest/DomesticLivesTests.java` (462) | `_interior_review` | static fixture at y 192 (26-28), `@AfterBatch` per batch | `player(f,name)` (34); two readers at 147, a second reader at 127 | **yes**, 16 `useItemOn` calls | the only tests of drag / push / turn / crawl-under / drawers / duct (74-133, 143-194); once-only hint flag assert at 158-159; persistence through `f.reload()` + `DomesticLives.fresh` (165) |
| `gametest/FireDoorsTests.java` (218) | `_exploration` | own fixture, `try/finally`, no `@AfterBatch` | `f.reader(name,x,z)` (35); two readers at 55 | none (calls `FireDoors.act/doors/follow/tick/take/thrown/reset`) | `ready(p)` (36) to clear invulnerability; `doors(ticks, by)` (39). Does not assert "DoorHint" |
| `gametest/TraceRoomTests.java` | `_exploration` | static fixture, `@AfterBatch` x5 (34-38) | readers p and q in the wedge case (154-188) | none (calls `Wedges.wedge/pin/blocks/lift`) | wedge with two readers |
| `gametest/DoorSoundTests.java` (121) | plain, default batch | none (test structure, private `LabyrinthData`) | `h.makeMockServerPlayerInLevel()` | none (`DoorSounds.listen` with explicit `now`) | crouch-aimed listening 78-86; does not test the listening hint text |
| `gametest/ExplorationPassTests.java` (1,467; 48 cases) | `_exploration` | mixed; several static fixtures each with its own `@AfterBatch` (287-288 and others) | two readers in a furnished `STRAIGHT_HALL` at 290-331 | none | `decorateHall` + manual `PlayerTickEvent` (295-296); `holdSlot` (419) |
| `gametest/AdvancementTests.java` (120) | plain | none | reader and peer (52-74) | none | `HouseAdvancements.sync(reader)` + `HouseAdvancements.has(...)` asserts |


---

## 2. Hints: every "tell the reader once" mechanism

### 2.1 The short answer

**There is no single per-reader "first time anywhere" store, and no hint registry.** Each feature keeps its own flag
in its own place. The existing ones differ in three ways that a reader will notice once the verbs are everywhere:
how long the "once" lasts, whether it is chat or action bar, and whether the line is styled.

### 2.2 Every mechanism found

| Mechanism | Code | Where the "told" lives | How long "once" lasts | Shown as | Per reader |
|---|---|---|---|---|---|
| Furniture: what a hand can do | `labyrinth/DomesticChairs.java:16-18` (`TOLD="chairs_told:"`, `HINT`, `HINT_TABLE`), `:64-68` | boolean `chairs_told:<uuid>` inside the whole `DomesticLives.STATE` compound (`labyrinth/DomesticLives.java:19`, `"domestic_lives_0128"`), read with `data.state(...)` (`DomesticChairs.java:50`, a copy of everything) and written with `data.setState(...)` (`:66`) | for good (saved with the world) | chat, gray italic (`displayClientMessage(..., false)`, `:67`) | yes |
| Fire doors: "These doors want to shut. Crouch close, empty-handed, and one will open a crack for you, or wait while you hold it." | `labyrinth/FireDoors.java:163-166` | UUID string list `DoorHint` in the hall's room tag (`has`/`add`, `:329-330`), saved under `HallwayHazards.STATE` keyed by the hall's base (`:104`) | **one stay in that hall**: `reset` removes every key of the room tag (`:94-95`) once the hall has gone unseen for `AWAY` = 200 ticks (`:48`, `:229`) | action bar, unstyled (`..., true`, `:165`) | yes |
| Fire doors: the far-end line ("Behind you the doors are banging shut...") | `FireDoors.java:237-240` | list `Told` in the same room tag | same | chat, gray italic | yes |
| Fire doors: the chair in the store | `FireDoors.java:219` | none | every time | action bar | - |
| Doors: what is heard through one, and "Crouch against the wood and you would hear more." | `labyrinth/DoorSounds.java:226` (`NOTICED`), `:273-277` | in-memory `HashSet<String>` of strings: the reader's UUID, a bar, then the kind of room heard; and the UUID, a bar, then `focus` | **one server session**: not saved; cleared by `DoorSounds.clearAll()` (`:162`), which `LiteraryVignettes.stopped()` calls (`labyrinth/LiteraryVignettes.java:588-590`) | action bar, gray italic (`cue`, `:227`) | yes |
| A stuck door: the third try in a real minute changes the line | `labyrinth/LabyrinthDoors.java:343-359` | in-memory `STUCK` map, rolling minute in nanoseconds | one session; cleared on logout (`:1321`) | action bar, unstyled | yes |
| Retreat: "You can still leave through the door behind you." | `labyrinth/ExpeditionRhythm.java:66-75` | `RetreatExplained` in the reader's own record, `data.stateEntry(STATE, uuid)` / `data.setStateEntry(...)` (`:71-73`) | for good | action bar (`:74`), plus `PlaytestLog.event(p,"retreat_guidance",...)` (`:75`) | yes |
| Tension rooms | `labyrinth/TensionRooms.java:173-177`: `own`, `save`, `private static boolean told(ServerLevel l, ServerPlayer p, String key, String line)` | flag `key` in the reader's record of that feature's state | for good | `PuzzleRooms.say` | yes |
| Trial marks | `labyrinth/TrialMarks.java:21` (`STATE="trial_marks_0384"`), `:83-84` | `Told` in the reader's record, `setStateEntry` | for good | - | yes |
| The hill: "The pounding stops, as if it is listening." | `house/HouseRemembers.java:121-126` (`record`/`save` with `stateEntry`/`setStateEntry`), `:490` | `HillHint` in the reader's record | for good | action bar | yes |
| The same idea in other rooms (all in `labyrinth/`) | per reader, `own`/`save` + `Told`: `FoldingRooms.java:199, 275-276`; `FuseRooms.java:241-242, 251`; `HeaderTanks.java:251-252, 266` and `ToldTransfer` at `281`. A flag on the reader's record: `StaircaseFire.java:241-244` (`StairFlameTold`). Counters: `FoyerEncounter.java:104` (`FoyerExitHint201`), `NightOperator.java:193`. | each feature's own state; these `save` helpers copy the whole state to write one record (`FoldingRooms.java:276`) | for good | `PuzzleRooms.say` | yes |
| Told once per room, not per reader | `WindowCleaner.java:319` (one `Told` in the room's state); `SubmergedDoorway.java:295` (a UUID list `Told` in a room tag, like the fire doors) | the room's state | as long as the room's state | `PuzzleRooms.say` (WindowCleaner) | no / per stay |
| Plain feedback, said every time | `labyrinth/PuzzleRooms.java:179` `say(p, line)`; drawers `labyrinth/DomesticSearch.java:99` (plain chat, includes " Nobody would miss it. Crouch, and it is yours."); duct `labyrinth/DomesticDuct.java:69, 72, 77`; wedges `labyrinth/Wedges.java:108, 121`; furniture "Something's in the way." `DomesticChairs.java:73` | none | - | action bar gray italic, except the drawers (chat, unstyled) | - |
| Advancements | `labyrinth/HouseAdvancements.java:29-44` (`earn` 37, `has` 38-41, `sync` 44), `labyrinth/HouseFacts.java:22-45` (`JOURNEY`), `tools/generate_advancements.py` (266 lines; `--check` at `build.yml:148`) | the player's advancement progress | for good | the advancement screen and toast; `announce_to_chat: False`, no reward | yes |
| The journal | `client/JournalScreen.java:303` ("Hold right-click to tear it out", a tooltip) | none | - | tooltip | - |

Tests of these: only the furniture hint is asserted, and by its flag, not its text
(`gametest/DomesticLivesTests.java:158-159`). `FireDoorsTests` does not assert `DoorHint`; `DoorSoundTests` does not
assert the listening hint.

### 2.3 Chat or action bar

- `PuzzleRooms.say` (`labyrinth/PuzzleRooms.java:179`):
  `p.displayClientMessage(Component.literal(line).withStyle(ChatFormatting.GRAY,ChatFormatting.ITALIC),true);` - the
  House's ordinary voice for a mechanic. Action bar; gone in seconds; a second line replaces the first.
- The client keeps action-bar lines readable: `client/mixin/ActionBarWrapMixin.java:35-38` stretches the overlay time
  to `labyrinth/Dialogue.noticed(text)` (`labyrinth/Dialogue.java:43-44`, reading time by length) and `:41-42` wraps a
  line wider than the screen. So a sentence-long hint on the action bar is supported.
- Chat (`..., false`) is what the furniture hint and the fire doors' far-end line use: it stays in the log, and
  everything else the House says at that moment does not overwrite it.
- For a test both arrive as `ClientboundSystemChatPacket`, so `NativeTestPlayers.messages(p)` returns them alike
  (`gametest/NativeTestPlayers.java:42`).
- `docs/ADVANCEMENTS_DESIGN.md:11`: "Written in the House's voice." The class comment of `HouseAdvancements` says
  "Nothing announces to chat or pays a reward. The quiet rooms and the House's read are never advancements."

### 2.4 Per-reader stores that already exist

| Store | Code | Shape | Notes |
|---|---|---|---|
| `LabyrinthData` named state (saved data `the_oldest_house_labyrinth`) | `labyrinth/LabyrinthData.java:555-630`; `FACTORY` 155, `get(server)` 160 | `state(name)` 555 (a **copy of the whole** compound), `stateEntry(name, key)` 561 (a copy of one record: "A personal snapshot without copying every other explorer's saved record"), `stateEntryString(name, key, field)` 569 (0.4.767, no copy, "for questions asked about every player on every tick"), `putStateEntry` 577 (keeps an empty record's key), `stateKeys` 582, `setStateEntry` 587 (drops an empty record), `setBoundedStateEntry` 596, `setState` 623 | The store everything below sits in. Per-reader records are keyed by `uuid.toString()`. Works for a reader who is offline, survives death and restart. |
| `HouseAbilities` (new, `e56393ec2`) | `labyrinth/HouseAbilities.java:42` (`STATE="house_abilities_0824"`), `record`/`save` 64-65, in-memory `HELD` cache 68-75, `holds` 77, `left` 79, `did` 88-96, `earn` 99-107, `reconcile` 110-118, `ended` 121-124, `ready` 129, `spend` 132-146, `times` 149, `coda` 152-162, login/logout/stopped 166-168, `clearAll` 170 | one record per reader; per ability `Uses`, `Granted`, `Earned`, `Times`, `Spent` (last 8 places) | The bleed-out record. `ready(p, a)` = `holds(p, a) && HouseGround.stands(p)`. Earned at a story's ending (`labyrinth/WitnessAccount.java:281` calls `ended`) and at every login; says nothing when earned; adds a sentence to the reader's account once spent (`labyrinth/AccountAfterwards.java:36`). Two abilities exist (`HELD_DOOR` from Goatman, `HID_UNDER` from the elk carcasses, 47-59) and **nothing spends them yet** (commit message; no caller of `spend` outside the tests). The cache pattern (read once, drop on every `save`, on login, logout and server stop) is the precedent for a per-reader fact asked on a tick. |
| `HouseGround` (new, `a73fdf0c9`) | `labyrinth/HouseGround.java:33-34` (`ANNEXES`), `own(place)` 37-40, `at(level, pos)` 43-50, `vestibule(level, place, pos)` 57-61, `manor(level, pos)` 64-68, `hall(p)` 71-73, `stands(p)` 79-83 | not a store: the gate | "Everything the House lets a reader's hands do in its own halls and rooms asks here first" (class comment, 15-18). `own` = `Kind.GRAY`, not one of four annexes (`HOTEL_GROUNDS`, `HOTEL_HALLWAY`, `FEET_UP_LATER`, `SPEAK_UP`), not copyable, carved. `at` needs the position **and** the dimension. `stands` also refuses a reader the finale has taken. At `e56393ec2` no hand mechanic calls it yet: the only callers are `HouseAbilities.ready`/`spend` and the two test classes. |
| `HouseExperience` | `house/HouseExperience.java:26-32` (`ID="house_experience_0427"`, `record`, `save`), hooks `arrived` 58, `returned` 77, `traces` 95, `tick` 109-111, `tickPlayer` 112 | one record per reader, "Personal facts acquired through native play" | Older pattern: `record` and `save` copy the whole state each time (31-32). Already reads vignette records to make text for the House afterwards (`traces`), i.e. an existing bleed-out of facts. |
| `HouseRemembers` | `house/HouseRemembers.java:121-126` | one record per reader via `stateEntry` / `setStateEntry` | holds `HillHint` (490) |
| `WitnessAccount` | `labyrinth/WitnessAccount.java` (not read in full) | `record(d, reader).getCompound("Stories")`: story id -> outcome string | what `HouseAbilities.did` reads (`HouseAbilities.java:88-95`) |
| Advancements | `HouseAdvancements.earn(p, id)` / `has(p, tab, id)` | per player, by the game | visible to the reader; spectators earn nothing (37) |

### 2.5 Where a shared once-only hint store would live

Not built yet. What the code suggests:

1. **Its own named state in `LabyrinthData`, one small record per reader**, read with `stateEntry` and written with
   `setStateEntry` (`ExpeditionRhythm.java:71-73` is the four-line shape; `TensionRooms.java:175-177` is the same
   wrapped as `told(level, p, key, line)` but private to that class). Not inside another feature's whole-state compound
   as the furniture hint is today: `DomesticChairs.java:50` copies all of `DomesticLives.STATE` on every hand on
   furniture, and the flag is lost to any other mechanic that wants to ask "has this reader been told".
2. **In `labyrinth/`, beside `HouseGround` and `HouseAbilities`**, which were added for this work and already hold the
   line and the per-reader record. A hint is the House's, so it should ask `HouseGround.stands(p)` first: then no
   House hint can ever be shown inside a story, which is the owner's rule for hints as well as for hands.
3. If a mechanic must ask on a tick whether a reader was told, copy `HouseAbilities`' cache (`HouseAbilities.java:68-75`,
   dropped in `save` at 65 and at 166-168) or read one field with `stateEntryString` (`LabyrinthData.java:569-571`);
   in-memory maps need clearing on server stop, either with their own `ServerStoppedEvent` subscriber
   (`HouseAbilities.java:168`) or in `LiteraryVignettes.stopped()` (`labyrinth/LiteraryVignettes.java:588-590`).
4. Advancements are the wrong store for a quiet hint (they are shown), and the journal is not a store at all
   (`docs/JOURNAL_DESIGN.md`; `journal/CoAuthor.java`: "Nothing tells the reader it happened").


---

## 3. Client sync for furniture and doors

### 3.1 The rule: the server decides, the client only draws

Nothing about furniture is predicted on the client. `house/HouseSitting.java:138` returns at once on the client side,
`house/HouseholdFurnitureBlock.java` (84 lines) has no `useWithoutItem` (only `getShape` at 80), so a right-click on
furniture is a plain use packet. The server moves the block (`labyrinth/DomesticChairs.java:36-100`), vanilla block
updates carry the new state to everyone, and one extra packet asks nearby clients to draw the move smoothly.

### 3.2 `FurnitureSlidePayload`, end to end

| Step | Code |
|---|---|
| The payload: `record FurnitureSlidePayload(BlockPos from, BlockPos to)`, id `the_oldest_house:furniture_slide`, "A move of one square, or a clockwise turn when the two positions coincide." | `network/FurnitureSlidePayload.java:11-16` |
| Sent by `moved(level, from, to)` to every player of that level within 32 blocks of `to` | `FurnitureSlidePayload.java:17-20` |
| ... through `HousePackets.send`, which checks `canReceive` = not a `FakePlayer`, has a connection, `connection.hasChannel(payload.type())` | `network/HousePackets.java:21-25, 33-37` |
| The two callers | `labyrinth/DomesticChairs.java:89` (after `HouseCarry.scrape` at 88), `labyrinth/DomesticSearch.java:122` (the sliding bookcase, `open` 106-125) |
| Registered `playToClient`, handler `client.HouseDoorSwingClient.slide(payload.from(), payload.to())` (no `enqueueWork`) | `network/HouseNetwork.java:230-233` |
| `slide` -> `FurnitureSlideClient.begin(from, to)` | `client/HouseDoorSwingClient.java:131-133`, `client/FurnitureSlideClient.java:45-56` |
| Drawn each frame from `HouseDoorSwingClient.stage(RenderLevelStageEvent)`, which calls `FurnitureSlideClient.frame(event)` first | `HouseDoorSwingClient.java:201-202`, `FurnitureSlideClient.java:57-113` |
| The moved cell is hidden from the chunk mesh while the block is drawn by hand: `hidden(pos)`, a `@Redirect` in `SectionCompiler.compile` that returns air for hidden positions | `FurnitureSlideClient.java:39`, `HouseDoorSwingClient.java:127-129`, `client/mixin/HouseDoorSwingMixin.java:18-25` |
| Cleared on a level change and on logging out | `FurnitureSlideClient.java:40-44`, `HouseDoorSwingClient.java:491-492` |

What `frame` does, because every limit of it is a limit on new verbs:

- `begin` ignores the move when the level is not loaded at `to` or when `from.distManhattan(to) > 1` (`:49`): **one
  cell, or a turn in place**. A drag of two cells, a diagonal, or a change of height is not animated.
- It waits up to 600 ms for the block to arrive at `to` (`:66`); for a move it also waits until `from` is air on the
  client (`:69`). If the server leaves anything at `from`, the animation never starts.
- **It animates only `HouseholdFurnitureBlock`, or an `UncannyFurnitureBlock` whose `KIND` is `BOOKCASE`** (`:70-71`).
  Any other block that is moved simply appears in its new cell.
- `duration` (`:114-121`): a turn 240 ms; an `UncannyFurnitureBlock` 680 ms; otherwise it reads
  `HouseholdFurnitureBlock.KIND` (cane chair and kitchen stool 310 ms, everything else 460 ms). A block class added to
  the test at 70-71 without a branch here would throw on `getValue(HouseholdFurnitureBlock.KIND)`.
- The pose slides in x and z only (`:104-105`) with a smoothstep; a turn rotates 90 degrees about the cell's centre
  (`:106-108`). One block per payload: furniture made of several blocks needs one payload each.
- The kinds of household furniture: `house/HouseholdFurnitureBlock.java:25-32` (cane chair, kitchen stool, two
  armchairs, blue sofa, footstool, walnut desk, formica table, bedside table, chest of drawers, radiator, washing
  machine, reading desk, chess table, hall stand, pay phone, mailbox).

Nothing tests this: no test, doc, tool or CI step names `FurnitureSlide`. The payload was added in commit `8924362f7`
(merged from `origin/codex/domestic-interactions` by `817510d61`).

### 3.3 How payloads are registered and sent

- `TheOldestHouse.java:60`: `modEventBus.addListener(HouseNetwork::registerPayloads);`
- `network/HouseNetwork.java:15-16`: `public static void registerPayloads(RegisterPayloadHandlersEvent event) { event.registrar("234")`
  then one chained `.playToClient(...)` / `.playToServer(...)` per payload, ending at line 253. **"234" is the protocol
  version**; the project bumps it when payloads change and records it in the docs ("The protocol version is now 233",
  `docs/ENDING_KEEPSAKES_0_4_816.md:66`; `docs/DESIGN_DOCUMENT.md` has a line per bump). It became 234 in commit
  `5e24875d5`. `FurnitureSlidePayload`, the fire door's `AJAR` state and the keepsake items were added after that
  without a bump.
- To client, on the client thread: `HouseNetwork.java:18`
  `.playToClient(VignettePanelPayload.TYPE,VignettePanelPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->...client.VignettePanelScreen.accept(payload)))`.
- To server: `HouseNetwork.java:23`
  `.playToServer(CardActionPayload.TYPE,CardActionPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->{if(context.player() instanceof net.minecraft.server.level.ServerPlayer p)...CardTables.act(p,payload);}))`.
- Client classes are named only inside the handler lambdas (`HouseNetwork.java:193, 232`).
- Sending: `HousePackets.send(player, payload)` (`network/HousePackets.java:21-25`), `sendToAll(server, payload)` (27-31).
  A test player's mock connection has the channels, so payloads reach `NativeTestPlayers.packets(p)` (1.7).

### 3.4 Doors

| Door | How its state reaches clients | Client behaviour |
|---|---|---|
| Fire doors (`labyrinth/FireDoorBlock.java`, 91 lines) | plain block states: `COLUMN`, `HALF`, `AJAR`, `OPEN`, `WEDGE` (43-47); shapes follow the state (`getVisualShape` 66-68, `getShape` 69-77, `getCollisionShape` 78-80). No payload, no animation. | `useItemOn` / `useWithoutItem` return `SUCCESS` on the client without changing anything (82, 87); the server calls `FireDoors.use(server, at, reader, stack)` (83, 88) |
| The manor's doors | `HouseDoorSwingPayload(lower, open)` to players within `SWING_HEARD` in the interior and the overworld, "Ahead of the block change" (`house/HouseTransitionEvents.java:771-778`); also `HouseDoorHandlePayload` (`:637`), `HouseDoorShiftPayload` (`labyrinth/HouseReadHallDoors.java:282`), `HouseRoomDoorPayload` (`house/HouseBetweenRoom.java:472-477`) | `client/HouseDoorSwingClient.java` (495 lines): `swing` 136, `shift` 179, the same hide-and-draw technique as furniture (`rebuild` 443, `landed` 463, `dirty` 472) |
| Every labyrinth door ("sealed") | `HouseSealedDoorsPayload`, the list of every `LabyrinthData` door plus the manor's exterior doors, sent by `LabyrinthDoors.syncSealedDoors` (`labyrinth/LabyrinthDoors.java:1294-1313`) and on login (`:1317`); registered at `HouseNetwork.java:190-194` | `client/HouseRoomDoorClient.java:37-56`: "Every labyrinth and test door: they lead elsewhere and never open where they stand." A right-click on a shut sealed door is cancelled on the client with `SUCCESS`, so the client never predicts it opening. The use packet is still sent: `MultiPlayerGameMode.useItemOn` builds `ServerboundUseItemOnPacket` from whatever `performUseItemOn` returned, and that returns the cancellation result early (NeoForge sources `net/minecraft/client/multiplayer/MultiPlayerGameMode.java:300-320`). |
| The wedge | server event handler `labyrinth/Wedges.java:82-94` (`@SubscribeEvent(priority=EventPriority.HIGH)`, interior only, a `DoorBlock`, wedge in either hand or a wedged door); `holdsIn(place)` 77-79 is the older "House places only" gate | none of its own |
| Listening at a door | server tick `labyrinth/DoorSounds.java:228-241`; `focusedDoor` 244-258 (crouch and aim); sounds and an action-bar line | none of its own |

So every door verb is a server-side handler on the use packet (an event listener, or the block's own `use...`), and
the client's only part is to swing the arm and not to predict.

### 3.5 Outlines and the crosshair

- The only `RenderHighlightEvent.Block` handler in the mod is `client/EndingBookClient.java:24`, for one vignette prop.
- Furniture has no outline or crosshair code. The outline is the vanilla one from `HouseholdFurnitureBlock.getShape`
  (`house/HouseholdFurnitureBlock.java:80`), per kind and facing.
- During a slide the block is already in its new cell (the animation starts only once it has arrived,
  `FurnitureSlideClient.java:64-72`), so the vanilla outline and the hit box are at the destination while the model
  is still drawn on its way there.
- Nothing tells the reader which part of a piece they are aiming at, although the part matters: a hand on it pulls,
  a low grip while crouched pushes, a grip on the back while crouched turns (`labyrinth/DomesticChairs.java:17`, and
  the hit heights used by the tests, `gametest/DomesticLivesTests.java:152, 161, 168`).

### 3.6 Who else hears furniture

`labyrinth/HouseCarry.java:22-32` `scrape(mover, pos, heavy)`: hostile mobs already hunting the mover investigate, and
"0.4.824: the House's own people in the corridor hear it too" (`HallWalkers.heard(l, mover, pos, heavy)`, `:30`).
Tested by `gametest/HallWalkerTests.java:128-153`. Wider furniture verbs widen this.

---

## 4. Procedural art

### 4.1 The convention

Every texture, model and blockstate is written by a Python tool in `tools/`, run from the repository root, and every
tool has a `--check` mode that redraws in memory and compares with what is committed. 353 Python tools are on disk,
312 of them named `draw_*` or `generate_*`. CI runs a **hand-kept** list of them in the quick job
(`.github/workflows/build.yml:50-251`, the step "Verify writing atlas structure": 200 `python3 tools/...` lines, 195
with `--check`). About 120 `draw_`/`generate_` tools are not in that list (some run in other jobs, many in none). A new
tool is checked by CI only if a line is added for it; commit `424bd8cc5` added `build.yml:120` for its tool.

House-side lines in the list: `draw_domestic_lives.py` 65, `draw_domestic_records.py` 66, `draw_ending_keepsakes.py` 119,
**`draw_domestic_keepsakes.py` 120**, `draw_household_furniture.py` 140, `generate_advancements.py` 148,
`draw_household_art.py` 155, `draw_december_halls.py` 201 (fire doors, the wedge store), `draw_trace_fittings.py` 218
(the door wedge item), `draw_hall_art.py` 221, `draw_ordinary_hall_art.py` 230, `draw_hallway_variants.py` 233.

General verifiers in the same step:

| Tool | Line in `build.yml` | What it checks |
|---|---|---|
| `tools/verify_textures.py` (37 lines) | 53 | every PNG under the textures decodes, with valid chunk CRCs and nothing after `IEND` |
| `tools/check_model_particles.py` (45 lines) | 57 | every block model resolves a particle texture; a vanilla parent not on its list fails |
| `tools/flicker.py --check` (1,112 lines) | 58 | no coplanar faces that flicker, no face mapped off its picture, no blank face. Tools that write models go through `flicker.dumps` / `flicker.settled` |
| `tools/verify_comfort.py` (30 lines) | 54 | comfort settings are read only through `client/Comfort` |
| `tools/verify_mod_branding.py --jar` (58 lines) | 47 (its own step, after `gradle jar`) | jar name and ids |
| `tools/structure_groups.py --check` | 251 | every test case is in a namespace CI runs (1.2) |

**No tool or test checks that every registered item or block has a name in `lang/en_us.json` or a model.** Each draw
tool checks its own names only.

### 4.2 The newest small example: `tools/draw_domestic_keepsakes.py` (237 lines)

| Part | Lines | Content |
|---|---|---|
| docstring | 2-9 | "Writes textures/item/<id>.png and its item model, and checks that the names are in the language file. No other file is touched." |
| `ROOT`, `NS` | 15-16 | `Path('src/main/resources/assets/the_oldest_house')`, `'the_oldest_house:'` |
| `NAMES` | 18-27 | item id -> display name (eight `domestic_*` ids) |
| `rgba(h)` | 30-32 | hex colour to RGBA |
| `ART` | 35-189 | per item: a small palette dict and sixteen 16-character rows, `.` is clear |
| `icon(palette, rows)` | 191-198 | asserts 16 by 16, paints a `PIL.Image` |
| `outputs()` | 201-206 | `textures/item/{name}.png` (image) and `models/item/{name}.json` = `{'parent': 'minecraft:item/generated', 'textures': {'layer0': NS + 'item/' + name}}` |
| `main()` | 209-233 | `--check`: text files compared as text, images pixel by pixel; otherwise written. **The language file is only checked, never written** (227-230): a missing name is reported and the tool exits 1 |

The Java side of the same commit: `labyrinth/DomesticRegistry.java:30-36` (a `DeferredRegister.Items`, a map filled by
`ITEMS.registerSimpleItem("domestic_"+name, new Item.Properties().stacksTo(1))`, `keepsake(name)`), `:39`
(`ITEMS.register(bus)` inside `register(bus)`), wired at `TheOldestHouse.java:149`. The names were added by hand at the
end of `src/main/resources/assets/the_oldest_house/lang/en_us.json` (lines 2616-2623). The mod has no creative tab.

### 4.3 Block art

| Tool | Lines | What to copy |
|---|---|---|
| `tools/draw_december_halls.py` (356) | `NAMES` 328-331; `main()` 334-352 | textures and a dict of models and blockstates (`fire_door`, `wedge_store`, two items); `--check` asserts image bytes, `json.loads(path.read_text()) == flicker.settled(obj)` and the names; write mode writes models with `flicker.dumps` and **writes the names into the language file** (`lang.update(NAMES)`, 351) |
| `tools/draw_household_furniture.py` (379) | | redraws the household furniture textures at 16 px under `textures/block/household/` and re-points the models |
| `tools/draw_trace_fittings.py` (421) | | the door wedge: item texture, item model, name |
| `tools/draw_domestic_lives.py` (289) | | the four homes' own blocks |
| `tools/generate_advancements.py` (266) | | advancement JSON under `data/the_oldest_house/advancement/{house,account}` and their `advancements.the_oldest_house.<tab>.<id>.title` and `.description` names, from tables; rules in `problems()` (no chat, no reward, endings hidden) |

So there are two habits for names: small item tools check the language file and leave the edit to a person; the
larger block tools write it. A new tool should say which it does in its docstring, as these do.


---

## 5. Templates to copy

The sketches below are assembled from the cited lines only. They were not compiled.

### 5.1 A new game test class for a GRAY-place mechanic with two players

Copy from:

| Piece | Source |
|---|---|
| holder, static fixture, `fixture(h)`, `close()`, one `@AfterBatch` per batch | `gametest/HallWalkerTests.java:30-43`; the smallest complete one is `gametest/HouseAbilityTests.java:16-26` |
| hold chunks, wait, build the hall, register its doors | `gametest/HallWalkerTests.java:53-58` |
| readers | `HallWalkerTests.java:59` with `stand` at 52; or `HouseAbilityTests.java:28-30` (`reader`, `hall`, and `story`, which puts a reader inside a vignette's slot) |
| a hand on furniture, crouched variants, two readers at one chair | `gametest/DomesticLivesTests.java:147-170` |
| the once-only hint, asserted for the one and not the other | `DomesticLivesTests.java:158-159` |
| a restart | `f.reload()`: `DomesticLivesTests.java:165`, `HouseAbilityTests.java:62` |
| what a reader was shown / sent | `NativeTestPlayers.messages(p)` (`gametest/NativeTestPlayers.java:39-47`), `packets(p)` (70-74), payload pattern `gametest/HazardVarietyTests.java:197` |
| a chair to put down | `StaircaseHouseholdRooms.chair(Direction facing)` (`labyrinth/StaircaseHouseholdRooms.java:33`), or `HouseBlocks.HOUSEHOLD_FURNITURE.get().defaultBlockState()` (`gametest/HomeExperienceTests.java:29`) |

```java
@GameTestHolder(TheOldestHouse.MOD_ID+"_hall_walkers")            // HallWalkerTests.java:30
@PrefixGameTestTemplate(false)
public final class HouseHandsTests {
    private HouseHandsTests(){}
    private static final LabyrinthPlace HALL=LabyrinthPlace.STRAIGHT_HALL;
    private static LiteraryTests.Fixture active;                    // HallWalkerTests.java:35-37
    private static LiteraryTests.Fixture fixture(GameTestHelper h){close();active=new LiteraryTests.Fixture(h);return active;}
    private static void close(){if(active!=null){active.close();active=null;}}
    @AfterBatch(batch="house_hands_chair") public static void done0(ServerLevel l){close();}   // one per batch, name unique in the whole mod

    private static void built(GameTestHelper h,LiteraryTests.Fixture f,java.util.function.UnaryOperator<GameTestSequence> then){
        var b=f.base(HALL);var room=HALL.room();                    // HallWalkerTests.java:53-58, unchanged
        then.apply(h.startSequence().thenExecute(()->f.chunks.hold(f.in,new AABB(b.getX()+room.minX()-2,b.getY()+room.minY(),b.getZ()+room.minZ()-2,b.getX()+room.maxX()+3,b.getY()+room.maxY()+1,b.getZ()+room.maxZ()+3)))
            .thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the hall is resident"))
            .thenExecute(()->{LabyrinthHalls.build(f.in,b,HALL);LabyrinthBuilder.registerDoors(f.data(),HALL,b);})).thenSucceed();
    }
    private static ServerPlayer reader(GameTestHelper h,LiteraryTests.Fixture f,String name){
        var p=NativeTestPlayers.survival(h,name);f.players.add(p);p.setNoGravity(true);
        p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);return p;
    }

    @GameTest(template="empty",batch="house_hands_chair",timeoutTicks=600)       // ONE case in this batch
    public static void twoReadersAndOneChairInAHall(GameTestHelper h){
        var f=fixture(h);
        built(h,f,s->s.thenExecute(()->{
            var b=f.base(HALL);var p=reader(h,f,"hands_a");var q=reader(h,f,"hands_b");
            var chair=b.offset(0,0,-6);var next=chair.south();
            f.in.setBlock(chair,StaircaseHouseholdRooms.chair(Direction.SOUTH),3);
            var original=f.in.getBlockState(chair);
            p.teleportTo(f.in,chair.getX()+.5,chair.getY(),chair.getZ()+2.5,180,0);          // within 4 blocks
            q.teleportTo(f.in,next.getX()+.5,next.getY(),next.getZ()+.5,180,0);              // standing where it would go
            var back=new BlockHitResult(Vec3.atBottomCenterOf(chair).add(0,.8,.35),Direction.SOUTH,chair,false);
            p.gameMode.useItemOn(p,f.in,ItemStack.EMPTY,InteractionHand.MAIN_HAND,back);
            h.assertTrue(f.in.getBlockState(chair)==original,"not pulled into the other reader");
            q.teleportTo(f.in,chair.getX()-2.5,chair.getY(),chair.getZ()+2.5,180,0);
            p.gameMode.useItemOn(p,f.in,ItemStack.EMPTY,InteractionHand.MAIN_HAND,back);
            h.assertTrue(f.in.isEmptyBlock(chair)&&f.in.getBlockState(next)==original,"pulled one square toward its reader");
            // what each was told; contains, never equals: server-tick handlers also speak to test players (1.7)
            h.assertTrue(NativeTestPlayers.messages(p).stream().anyMatch(l->l.contains("drag")),"the one whose hand it was is told");
            h.assertTrue(NativeTestPlayers.messages(q).stream().noneMatch(l->l.contains("drag")),"the other is not");
        }));
    }
}
```

Rules that go with it:

1. One case per batch (1.7). Give every batch its own `@AfterBatch`. Prefix batch names with the feature; they are
   global (1.1).
2. Build inside the sequence, after `f.chunks.ready()`.
3. A hall built this way has no home in it: `labyrinth/DomesticChairs.java:47-51` and `labyrinth/DomesticSearch.java`
   today act only inside one of `DomesticLives.HOMES` that is marked selected (`DomesticLivesTests.java:29-33` shows
   the marking). The sketch's two position asserts therefore hold only once the furniture verbs reach every hall,
   which is the planned change; until then use the home setup of `DomesticLivesTests`.
4. Prove "never in" in the same class: stand a reader inside a story's slot and assert the verb does nothing
   (`HouseAbilityTests.java:30, 46-47`; `HouseGroundTests.java:60-61, 69-70` use `f.base(LabyrinthPlace.GOATMAN)` and
   `f.level(LabyrinthPlace.GOATMAN)`; the slot does not have to be built for a position test).
5. A mechanic that runs on a player tick or a server tick has to be driven by hand (1.7, 1.8).
6. Login and logout hooks do run for these players: `placeNewPlayer` fires the logged-in event and `PlayerList.remove`
   the logged-out one (NeoForge sources `net/minecraft/server/players/PlayerList.java:275, 370`), so a per-reader
   cache that is filled at login (`labyrinth/HouseAbilities.java:166`) is filled the moment the reader is made.
   `NativeTestPlayers.survival(h, name)` gives each player a random UUID (`NativeTestPlayers.java:22-24`).
7. A class that keeps anything in memory per reader or per hall clears it in `fixture()` and `close()`
   (`HallWalkers.clearAll()` at `HallWalkerTests.java:36-37`; `HouseAbilities.clearAll()` at `HouseAbilityTests.java:22-23`).
8. Commit the class before reading `tools/structure_groups.py --check`: it counts committed sources only (1.2).

### 5.2 A per-reader once-only hint

Copy from `labyrinth/ExpeditionRhythm.java:71-75` (the whole shape in four lines), `labyrinth/TensionRooms.java:175-177`
(the same as a helper), `labyrinth/DomesticChairs.java:64-68` (the one House verb that has a hint today),
`labyrinth/PuzzleRooms.java:179` (how the House says a line), `labyrinth/HouseGround.java:79-83` (the gate), and for the
test `gametest/DomesticLivesTests.java:158-159`.

```java
// in labyrinth/, beside HouseGround and HouseAbilities
public static final String STATE="house_hints_0824";                  // its own name; HouseAbilities.java:42 is the model
/** Says a line to this reader the first time, anywhere in the House, and never again. */
public static boolean once(ServerPlayer p,String key,String line){
    if(!HouseGround.stands(p))return false;                             // never inside a story (HouseGround.java:79-83)
    var data=LabyrinthData.get(p.server);var own=data.stateEntry(STATE,p.getUUID().toString());   // LabyrinthData.java:561
    if(own.getBoolean(key))return false;
    own.putBoolean(key,true);data.setStateEntry(STATE,p.getUUID().toString(),own);                // LabyrinthData.java:587
    PuzzleRooms.say(p,line);                                            // action bar, gray italic (PuzzleRooms.java:179)
    return true;
}
```

- For a line that should stay readable, send chat instead, as the furniture hint does
  (`p.displayClientMessage(Component.literal(line).withStyle(ChatFormatting.GRAY,ChatFormatting.ITALIC),false)`,
  `DomesticChairs.java:67`).
- Test: after the first use `f.data().stateEntry(STATE, p.getUUID().toString()).getBoolean(key)` is true for the one
  and false for the other reader; `NativeTestPlayers.messages(p)` contains the line once and, after a second use and
  after `f.reload()`, not again.
- If the furniture hint moves into such a store, `DomesticLivesTests.java:158-159` pins the old key
  (`"chairs_told:"+uuid` inside `DomesticLives.STATE`) and must change with it; readers who were already told would be
  told once more unless the old flag is read too.

### 5.3 A new item with drawn art

The whole of it is commit `424bd8cc5` ("Homes: own keepsake items, a take for each reader, and hands that matter"):

| File | What |
|---|---|
| `tools/draw_domestic_keepsakes.py` | the tool: `NAMES` 18-27, `ART` 35-189, `icon` 191-198, `outputs` 201-206, `main` 209-233 (4.2) |
| `src/main/resources/assets/the_oldest_house/textures/item/domestic_*.png` (8) | written by the tool |
| `src/main/resources/assets/the_oldest_house/models/item/domestic_*.json` (8) | written by the tool: `{"parent": "minecraft:item/generated", "textures": {"layer0": "the_oldest_house:item/<id>"}}` |
| `src/main/resources/assets/the_oldest_house/lang/en_us.json:2616-2623` | `"item.the_oldest_house.domestic_<name>": "<Name>"`, added by hand; the tool's `--check` fails without them |
| `labyrinth/DomesticRegistry.java:30-36, 39` | `DeferredRegister.createItems(MOD_ID)`; `ITEMS.registerSimpleItem("domestic_"+name, new Item.Properties().stacksTo(1))`; `keepsake(name)`; `ITEMS.register(bus)` |
| `.github/workflows/build.yml:120` | `python3 tools/draw_domestic_keepsakes.py --check` in the quick job |
| `gametest/DomesticLivesTests.java:112-133` | a reader takes it, cannot take it twice, a second reader finds their own, both survive a reload |
| where it is given | `labyrinth/DomesticSearch.java:87-96`: a per-reader key `key+":drawer:"+r.asLong()+":"+upper+":"+p.getUUID()` (87), then `new ItemStack(DomesticRegistry.keepsake(...))` |

Steps for a new one: copy the tool under a new name and change `NAMES` and `ART`; run it from the repository root to
write the PNGs and models; add the names to `en_us.json`; register the items (in an existing registry class that
already calls `ITEMS.register(bus)`, or a new one wired in `TheOldestHouse.java` beside line 149); add the `--check`
line to `build.yml` next to line 120; test the giving per reader.

### 5.4 A new payload

Copy `network/FurnitureSlidePayload.java` whole (21 lines):

```java
/** A move of one square, or a clockwise turn when the two positions coincide. */
public record FurnitureSlidePayload(BlockPos from,BlockPos to) implements CustomPacketPayload {
    public static final Type<FurnitureSlidePayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(TheOldestHouse.MOD_ID,"furniture_slide"));
    public static final StreamCodec<FriendlyByteBuf,FurnitureSlidePayload> STREAM_CODEC=StreamCodec.composite(
        BlockPos.STREAM_CODEC,FurnitureSlidePayload::from,BlockPos.STREAM_CODEC,FurnitureSlidePayload::to,FurnitureSlidePayload::new);
    @Override public Type<FurnitureSlidePayload> type(){return TYPE;}
    public static void moved(ServerLevel l,BlockPos from,BlockPos to){
        var packet=new FurnitureSlidePayload(from.immutable(),to.immutable());
        for(var p:l.players())if(p.distanceToSqr(to.getCenter())<32*32)HousePackets.send(p,packet);
    }
}
```

| Step | Where |
|---|---|
| register it | add to the chain in `network/HouseNetwork.java` before line 253, in the shape of 230-233 (to client) or 23 (to server, with `context.enqueueWork` and `context.player() instanceof ServerPlayer`); use `context.enqueueWork` as line 18 does when the handler touches client state from the network thread |
| the client handler | a static method in a `client/` class, named only inside the lambda (`HouseNetwork.java:232`); the furniture one is `client/HouseDoorSwingClient.java:131-133` -> `client/FurnitureSlideClient.java:45-56` |
| send it | `HousePackets.send(player, payload)` (`network/HousePackets.java:21-25`), to the readers near the thing, as `moved` does; per reader when the fact is personal |
| the protocol | decide whether `event.registrar("234")` (`HouseNetwork.java:16`) becomes 235, and write it in the release's doc as earlier releases did (`docs/ENDING_KEEPSAKES_0_4_816.md:66`) |
| test it | read the reader's packets: `for(var packet:NativeTestPlayers.packets(p))if(packet instanceof ClientboundCustomPayloadPacket custom&&custom.payload() instanceof FurnitureSlidePayload slide) ...` (pattern at `gametest/HazardVarietyTests.java:197`); remember `packets` empties the channel |

A payload is the right tool only for what block states cannot carry (motion, a personal view). A door that is ajar is a
block state (`labyrinth/FireDoorBlock.java:45`), and needs none.

---

## 6. Risks: ways the planned work could break something

| # | Risk | Reference |
|---|---|---|
| 1 | A new test class put in `_interior_review` fails `interior-gameplay`: its class list is hand-kept and the count must be equal. The job has 15 minutes in all, 6 for that run. | `build.yml:3373, 3407, 3412-3414` |
| 2 | Many new cases in `_exploration` push the exploration job over its 14-minute command limit; it already holds 410 cases and its current duration is unknown. | `build.yml:2001, 2008`; `docs/INTEGRATION_0_4_712.md:14` |
| 3 | The main half has a 100-minute command limit and passes only if `passed >= declared main`; the headroom figure in 1.4 is an estimate from one old measurement. | `build.yml:942-945, 978, 983-987` |
| 4 | A second `@AfterBatch` with a batch name that already exists anywhere in the mod throws at registration, so **every** test job fails at start. A `@GameTest` that reuses another class's batch name silently joins that batch and runs concurrently with it. | NeoForge sources `GameTestRegistry.java:75-85`, `GameTestBatchFactory.java:17-18` |
| 5 | A static fixture with two cases in one batch, or with a batch that has no `@AfterBatch`, leaks players and leaves swapped saved data installed; the failure then shows in some other class. | `gametest/HallWalkerTests.java:128, 155`; `gametest/CityTests.java:103`; `docs/REVIEW_REPAIRS_0_4_767.md:293-306`; `gametest/LiteraryTests.java:33, 49` |
| 6 | Copying `FireDoorsTests`' fixture: it is closed in a `finally` inside the last step, so a timeout in the wait before it never closes it. | `gametest/FireDoorsTests.java:41-42` |
| 7 | Test players are never ticked. A verb implemented on `PlayerTickEvent` (holding a door, crawling, hiding under a table over time) silently does nothing in a test unless the event is posted by hand; a `tickCount % N` guard fires every tick for them; server-tick handlers put their own lines on test players' action bars. | `gametest/ExplorationPassTests.java:295-296`; `house/HouseExperience.java:109-111`; `labyrinth/DoorSounds.java:228-241` |
| 8 | Building over what earlier classes left: 132 test files use the fixture at the same origin, and `close()` never removes blocks. Rebuilding the hall resets its room box only. | `gametest/LiteraryTests.java:31-33, 49`; `labyrinth/LabyrinthHalls.java:65-75` |
| 9 | Hints have three lifetimes and two channels today. Unifying them changes what readers see (the fire door hint returns on every stay; the listening hint returns after every restart) and breaks the one test that pins a hint key. | `labyrinth/FireDoors.java:94-95, 163-166, 229`; `labyrinth/DoorSounds.java:226, 273-277`; `labyrinth/DomesticChairs.java:50, 64-68`; `gametest/DomesticLivesTests.java:158-159` |
| 10 | The furniture hint flag lives inside the whole `DomesticLives.STATE` compound, which is copied on every hand on furniture; with furniture verbs in every hall that copy happens far more often and grows with every reader and home. | `labyrinth/DomesticChairs.java:50, 66`; `labyrinth/LabyrinthData.java:555-558` |
| 11 | The existing verbs are not behind `HouseGround`. They gate on the INTERIOR dimension and on `DomesticLives.HOMES`. Widening them by dropping the homes check, without adding `HouseGround`, makes them work in every story that stands in the interior dimension: the owner's rule broken. `HouseGround.at` also counts yard halls in the outside dimension as the House's own, which the INTERIOR check would exclude. | `labyrinth/DomesticChairs.java:38, 47-51`; `labyrinth/HouseGround.java:37-50`; `gametest/HouseGroundTests.java:59` |
| 12 | `DoorSounds.tick` listens for every player in any House dimension, stories included, and `Wedges.holdsIn` is its own older gate. Door verbs brought under one line need both looked at; changing either changes behaviour that `DoorSoundTests` and `TraceRoomTests` pin. | `labyrinth/DoorSounds.java:228-241`; `labyrinth/Wedges.java:77-79, 96-99`; `gametest/TraceRoomTests.java:154-188` |
| 13 | The dispatcher's order decides who wins a click: `ServiceCut` (duct), then `DomesticSearch`, then `DomesticChairs`, then sitting; only main hand and an empty stack get that far. A new verb inserted here can swallow sitting or drawers. A plain click on a chair's seat sits, anywhere else pulls. | `house/HouseSitting.java:138-149`; `labyrinth/DomesticChairs.java:42-45` |
| 14 | Door clicks: `Wedges.click` runs at `HIGH` priority on every `DoorBlock` in the interior, and the client cancels clicks on shut sealed doors with `SUCCESS` (the arm swings whatever the server decides). A new door verb must fit both. | `labyrinth/Wedges.java:82-94`; `client/HouseRoomDoorClient.java:42-56` |
| 15 | `FurnitureSlideClient` animates one cell or a turn, two block classes, x and z only, and reads `HouseholdFurnitureBlock.KIND` for its timing. New furniture, a longer drag or a lift will pop instead of slide; widening the class test without the timing branch throws on the client. Nothing tests it. | `client/FurnitureSlideClient.java:49, 66-71, 104-105, 114-121` |
| 16 | Furniture near a door is in the vestibule strip, which the House copies over on every arrival: what a reader moved there is not kept and can stand twice. | `labyrinth/HouseGround.java:52-61` |
| 17 | Dragging is a noise: hostile mobs hunting the mover and the hall walkers hear it. Furniture verbs in every hall make this a constant. | `labyrinth/HouseCarry.java:22-32`; `gametest/HallWalkerTests.java:128-153` |
| 18 | A new payload without a protocol bump, or with one: the project's habit is to bump and document; three additions since 234 did not. `HousePackets.canReceive` silently skips a player without the channel. | `network/HouseNetwork.java:16`; `docs/ENDING_KEEPSAKES_0_4_816.md:66`; `network/HousePackets.java:33-37` |
| 19 | A new draw tool is not checked by CI until someone adds its line; small tools do not write names, and nothing checks that every registered item or block has a name and a model. A model that fails `check_model_particles.py` or `flicker.py --check` fails the quick gate, and every other job needs it. | `build.yml:50-251` (57, 58, 120); `tools/draw_domestic_keepsakes.py:227-230` |
| 20 | In-memory per-reader state added for the verbs (who is holding which door, who is under which table) must be cleared on logout and on server stop, and in tests when the fixture swaps the world. | `labyrinth/HouseAbilities.java:65, 166-170`; `labyrinth/LiteraryVignettes.java:588-590`; `labyrinth/LabyrinthDoors.java:1321-1323` |
| 21 | `tools/structure_groups.py --check` reads committed sources: it passes locally while a new, uncommitted class in a mistyped namespace is not seen, and fails the quick gate after the commit. | `tools/structure_groups.py:61-67`; `build.yml:251` |
| 22 | The repository moved twice while this was written (another job). Line numbers are for `e56393ec2`. | section 0 |

---

## 7. Open questions

1. How long do the main half and the exploration job take today? Only CI can say; the last figures in the repository
   are old (`build.yml:939-944`). Worth reading from the next run before adding many cases.
2. Should House-verb tests keep going into `_hall_walkers` (now `HallWalkerTests`, `HouseGroundTests`,
   `HouseAbilityTests`), or get a namespace and a focused job of their own so they can be run alone in CI? The
   namespace's name no longer says what it holds.
3. Hints: chat or action bar, and should "once" mean for good? If for good, do the fire doors' and the door-listening
   hints move to the shared store (and the test at `DomesticLivesTests.java:158-159` with the furniture one)?
4. Should the shared hint store be its own named state, or part of `HouseAbilities`' record (one record per reader
   for everything the House remembers about their hands)?
5. Is the protocol string bumped for this release (new payloads, new block states)?
6. Should `FurnitureSlideClient` be generalised (more block classes, longer moves, a vertical move for getting under or
   over something), and should it get a test? Today it has none.
7. Do the two `hall_walkers_holloway` cases need separate batches (1.7)? Not verified by running; an uncommitted edit
   in the working tree at 15:32 UTC already separates them.
8. Should there be a general check that every registered item and block has a name and a model? None exists.
9. `docs/HOUSE_HANDS_0_4_824.md` is cited by the two new classes and is not written yet; `gradle.properties:19` still
   says 0.4.810.

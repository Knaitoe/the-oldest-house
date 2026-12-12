# People Lights Rework Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Replace the houseguest evening of `LabyrinthPlace.PEOPLE_LIGHTS` with the story lived as Mark: an unfinished first night, the fall, two days and two nights in the finished house, and two endings (sold, stayed), with every small thing the reader did or did not do counted and said back.

**Architecture:** `PeopleLights` becomes a stage machine (0 to 9, then two resolving stages) over one `Evening` per house base, shared by every reader inside, with the first reader through the front door as Mark. `PeopleLightsSite` gains an unfinished pass over the same footprint, vehicles, the bedroom window and the blood streaks; `PeopleLightsTexts` holds every fixed line and builds the account from flags. A small ridden entity (`PeopleLightsChair`) is the spare wheelchair the reader steers by walking. Sleep, the forced crawl and per-reader hiding reuse the mod's existing mechanisms.

**Tech Stack:** Java 21, NeoForge 1.21.1, the mod's vignette machinery (`LiteraryVignettes`, `LabyrinthData`, `LiteraryActor`, `SceneFootpaths`, `LiteraryChoiceMenu`, `WitnessAccount`), gametests under `the_oldest_house_literary` selected through `the_oldest_house_selected`, Python tools for art, audio and advancements.

**Spec:** `docs/superpowers/specs/2026-12-12-people-lights-rework-design.md`

## Global Constraints

- Same slot (160), same place id, same Witness story key `people_lights` in pool `understanding`, same bounds `(-16,-3,-31,17,15,0)`. No new advancements; the existing one reworded through `tools/generate_advancements.py`.
- Speech in chat as `who: said` (grey name, white words); narration dark grey italic in chat; cues grey italic on the action bar. First person, past tense for narration. Every quoted line in the spec is used exactly once.
- American spelling, plain words, they/them. No mention of models or assistants anywhere, including commit messages and file names.
- The reader keeps their own skin and name; Kelly and Stan call them Mark.
- Nothing lethal: the bite does `2.0F` damage (one heart). Fall damage inside the house is cancelled.
- Only the walk in and the bucket gate the story. Every other beat times out between 1800 and 3600 ticks (90 s to 3 min).
- Copyable per reader (already in `SceneInstances.COPYABLE`); readers together share one Evening; reset after `EMPTY_RESET=100` ticks (5 s) empty.
- One gradle run at a time. Test command pattern: `rm -rf run/world; timeout 1500 gradle runGameTestServer -PgameTestNamespaces=the_oldest_house_selected -PgameTestMethods=PeopleLightsTests#<name> -PgameTestHeap=3500m --no-daemon --console=plain -Dorg.gradle.jvmargs=-Xmx1g > /tmp/claude-0/-home-user/22b1ef0a-4cc7-5154-910c-d303b14400a6/scratchpad/pl.log; grep -E "passed|failed|FAILED|required tests" /tmp/claude-0/-home-user/22b1ef0a-4cc7-5154-910c-d303b14400a6/scratchpad/pl.log | tail -5`. Compile check: `gradle compileJava --no-daemon --console=plain -Dorg.gradle.jvmargs=-Xmx1g 2>&1 | grep -E "error|BUILD"`.
- Commits: `git -c user.name=Knaitoe -c user.email=91229993+Knaitoe@users.noreply.github.com commit`, no trailers of any kind. Push to `claude/awesome-euler-cbl1r2`. Never a PR, never a force-push.
- Tools must keep passing: `python3 tools/draw_people_lights_art.py --check`, `python3 tools/generate_people_lights_audio.py --check`, `python3 tools/generate_advancements.py --check`.
- `ArchitectureTests` line 509 still holds on a fresh build: boards at `(4,-1,-8)`, large tile at `(0,-1,-8)`, NEWEL at `NEWEL`, RAILING at `(0,LOFT,-12)`, runner laid, mirror high, CASE at `CASE_AT`. So `LiteraryRooms.build` builds the **finished** house; the Evening unfinishes it at its first tick and finishes it again at stage 3 and on reset.
- The existing test helper `LiteraryTests.Fixture` (in `gametest/LiteraryTests.java`) is used as the old `PeopleLightsTests` used it: `fixture(h)`, `f.player(name,P)`, `f.base(P)`, `f.level(P)`, `f.own(p,P)`, `f.data()`, `f.chunks.hold`, `at(f,p,x,y,z,yaw,pitch)`, `click(f,p,rel)`, `choose(h,p,slot,what)`, `book(p,needle)`, `lot(b)`.

## Review Focus

1. A reader who falls off the open loft edge in the prologue while a companion is already down in the sawdust must land unharmed and be counted once, not every tick they stand in the foyer. Pinned in Task 4 (`WentOverTheEdge` asserted true once after a second fall).
2. A reader who rides the spare chair off the study floor by any route other than the lip (the storeroom doorway, the rail's end at `(-2,STUDY,-11)`) must be stopped the same way as at the lip. Pinned in Task 3 (the chair cannot leave the study floor plane).
3. A companion who touches Kelly during the night round is bitten and counted, and the bite never kills a reader at one heart. Pinned in Task 5 (health never below 1.0F after a bite at 1.5F).
4. A reader who logs out mid-sleep must not be left with a forced pose or a crawl pose on their next login. Pinned in Task 4 and Task 7 (logout clears SLEEPERS and CRAWLERS; forced pose null).
5. The phone clicked by a companion, or by Mark after lying down on the last night, must do nothing but cue. Pinned in Task 7.

---

## File map

- Modify `src/main/java/io/github/knaitoe/theoldesthouse/labyrinth/PeopleLightsRegistry.java`: materials `plywood`, `sawdust`; sounds; the chair entity type.
- Modify `src/main/java/io/github/knaitoe/theoldesthouse/labyrinth/PeopleLightsBlock.java`: kinds `BUCKET`, `CUP`, `STREAK`; `STAGE` 0..2; NEWEL stage 1 (no finial).
- Modify `tools/draw_people_lights_art.py`: the new materials, kinds, stages and the carried runner.
- Modify `tools/generate_people_lights_audio.py`: nine new rows and makers.
- Rewrite `src/main/java/io/github/knaitoe/theoldesthouse/labyrinth/PeopleLightsSite.java`: keep the finished build and the positions; add the unfinished pass, vehicles, window, streaks, bucket, cups, check.
- Create `src/main/java/io/github/knaitoe/theoldesthouse/labyrinth/PeopleLightsChair.java` and `src/main/java/io/github/knaitoe/theoldesthouse/client/PeopleLightsChairRenderer.java`.
- Rewrite `src/main/java/io/github/knaitoe/theoldesthouse/labyrinth/PeopleLightsTexts.java`.
- Rewrite `src/main/java/io/github/knaitoe/theoldesthouse/labyrinth/PeopleLights.java`.
- Rewrite `src/main/java/io/github/knaitoe/theoldesthouse/gametest/PeopleLightsTests.java`.
- Modify `WitnessAccount.java` (Story line and the witness clause), `CoopAccounts.java` line 116, `MiniatureNotes.java` line 193, `LiteraryRenderers.java` (entity renderer registration lives where `BackseatSeat`'s does: find it with `grep -rn "BackseatRegistry.SEAT" src/main/java/io/github/knaitoe/theoldesthouse/client`).
- Docs: create `docs/PEOPLE_LIGHTS_0_4_817.md`; one line at the top of `docs/PEOPLE_LIGHTS_0_4_253.md`; one line each in `docs/DESIGN_DOCUMENT.md` and `docs/VIGNETTE_RELEASE_CHECKLIST.md`.

The reader's record (`LiteraryVignettes.personal(data, uuid, PLACE)`) keys, all new, no suffix: booleans `DroppedStraws`, `SetTheBucket`, `WentOverTheEdge`, `LookedOverTheRail`, `SawFromTheRail`, `WentDownForTheFirstPull`, `RolledTheRunner`, `CameWhenCalled`, `LayThere`, `FollowedHer`, `RubbedTheBlood`, `WasBitten`, `SaidSleepwalking`, `LiedAtBreakfast`, `SatInHerChair`, `RockedAtTheLip`, `PushedPast`, `DidTheMaintenance`, `LookedUp`, `LickedTheDrop`, `SoldBeforeTheOffer`, `SoldBeforeThePull`, `SawTheOther`; int `GotUpAfter` (seconds, -1 until set); string `Role` (`mark` or `companion`), `Outcome` (`sold` or `stayed`), `OfferReply` (`generous`, `buy_her_back`, `take_care`); plus the framework's `Ready`, `Completed`, `Visit`, `Beat`.

---

### Task 1: Registry, block kinds, art and audio

**Files:**
- Modify: `src/main/java/io/github/knaitoe/theoldesthouse/labyrinth/PeopleLightsRegistry.java`
- Modify: `src/main/java/io/github/knaitoe/theoldesthouse/labyrinth/PeopleLightsBlock.java`
- Modify: `tools/draw_people_lights_art.py`
- Modify: `tools/generate_people_lights_audio.py`
- Test: the two tools' `--check`, and `PeopleLightsTests#theHouseHasItsNewThings` (Task 2 asserts the blocks exist; this task's checkable result is the tools and a compile).

**Interfaces:**
- Produces: `PeopleLightsRegistry.MATERIAL_NAMES` gains `"plywood"`, `"sawdust"`; `PeopleLightsRegistry.material("plywood")`, `material("sawdust")`.
- Produces: `DeferredHolder<SoundEvent,SoundEvent>` fields `STRAW_DROP` (`people.straw_drop`), `SPLASH` (`people.splash`), `SQUIRREL` (`people.squirrel`), `BUCKET` (`people.bucket`), `DROPS` (`people.drops`), `GIGGLE` (`people.giggle`), `LATCH` (`people.latch`), `CRASH` (`people.crash`), `DEER` (`people.deer`). Existing `WHEELS_*` and `PULLING` stay.
- Produces: `PeopleLightsBlock.Kind.BUCKET` (stage 0 standing on the floor, 1 standing at the edge, 2 on its side), `Kind.CUP` (a drink with a straw), `Kind.STREAK` (stage 0 a streak, 1 rubbed larger); `STAGE` becomes `IntegerProperty.create("stage",0,2)`; `Kind.NEWEL` stage 1 is the post without its finial. Shapes: BUCKET `Block.box(4,0,4,12,9,12)`, CUP `Block.box(5,0,5,11,7,11)`, STREAK `Block.box(1,0,1,15,.25,15)`; collision empty for CUP and STREAK, BUCKET keeps its shape.
- Produces: `CARRIED` item custom model data 3 is the rolled runner on a shoulder (`CARRIED` list in the tool gains `'runner'`).

- [ ] **Step 1: Run the tools' checks to see them pass before any change**

Run: `python3 tools/draw_people_lights_art.py --check && python3 tools/generate_people_lights_audio.py --check && echo OK`
Expected: `OK`

- [ ] **Step 2: Add the materials, kinds, stages and carried model to the art tool, then run `--check` and watch it fail**

In `tools/draw_people_lights_art.py`: `materials()` gains `plywood` (pale boards with knots, `boards()` recolored toward `#d9c08a`) and `sawdust` (a speckled pale yellow, `tiles(16, '#d8c68e', '#c8b47e', seed, spread=6)` without grout lines); `KINDS` gains `'bucket','cup','streak'`; `STAGES` gains `'bucket': 3, 'streak': 2, 'newel': 2`; `fitting_models()` draws the bucket (a red and white striped cylinder box 8 wide 9 tall, stage 2 lying: a 9 by 8 box on its side), the cup (a 6 by 7 clear box with a straw element 1 wide rising to 11), the streak (a flat 14 by 14 dark red element at `.25`, stage 1 the same at 16 by 16 with a second smeared element), and the newel's stage 1 model without its top sphere element; `CARRIED` gains `'runner'` using the existing `runner_roll` texture on a 4 by 14 by 4 box.

Run: `python3 tools/draw_people_lights_art.py --check; echo exit=$?`
Expected: non-zero exit (the new textures and models are missing).

- [ ] **Step 3: Generate the art and check**

Run: `python3 tools/draw_people_lights_art.py && python3 tools/draw_people_lights_art.py --check && echo OK`
Expected: `OK`, and `git status --short` lists new files under `src/main/resources/assets/the_oldest_house/textures/block/people/`, `.../models/block/people/`, `.../models/item/` and `blockstates/people_fitting.json` changed.

- [ ] **Step 4: Add the nine sound rows and makers to the audio tool, watch `--check` fail, generate, check**

`ROWS` gains, in this order with these subtitles and reaches: `straw_drop` ("A drop falls a long way", 10), `splash` ("Something small splashes into sawdust", 10), `squirrel` ("A squirrel chatters", 12), `bucket` ("A lighter rattles in a bucket", 8), `drops` ("Drops land in sawdust, one, then another", 10), `giggle` ("Someone giggles, up high", 10), `latch` ("A brass tongue snicks home", 6), `crash` ("Tires, metal, a long scrape, far off", 24), `deer` ("A deer screams", 24). `MAKERS` gains one synthesis function per row built from `generate_movie_night_audio`'s `seconds`, `band`, `envelope`, `adsr`, `place`, `normalized` (the exact synthesis is the builder's; each must be between 0.4 s and 3 s and non-silent).

Run: `python3 tools/generate_people_lights_audio.py --check; echo exit=$?` → non-zero. Then `python3 tools/generate_people_lights_audio.py && python3 tools/generate_people_lights_audio.py --check && echo OK` → `OK`.

- [ ] **Step 5: Add the registry fields, kinds and shapes in Java, compile**

In `PeopleLightsRegistry`: `MATERIAL_NAMES` becomes `List.of("tile_large","tile_small","boards","carpet","plaster","trim","siding","shingle","concrete","drive","plywood","sawdust")` (plywood copies `Blocks.OAK_PLANKS`, sawdust copies `Blocks.SAND` but fixed and unbreakable like the rest); the nine `sound(...)` fields. In `PeopleLightsBlock`: the kinds, `STAGE` to `0,2`, the shapes above, the collision additions, and the NEWEL stage. Update the registry's javadoc with one line on the new things.

Run: `gradle compileJava --no-daemon --console=plain -Dorg.gradle.jvmargs=-Xmx1g 2>&1 | grep -E "error|BUILD"`
Expected: `BUILD SUCCESSFUL`

- [ ] **Step 6: Commit**

```bash
git add tools/draw_people_lights_art.py tools/generate_people_lights_audio.py src/main/java/io/github/knaitoe/theoldesthouse/labyrinth/PeopleLightsRegistry.java src/main/java/io/github/knaitoe/theoldesthouse/labyrinth/PeopleLightsBlock.java src/main/resources/assets/the_oldest_house
git -c user.name=Knaitoe -c user.email=91229993+Knaitoe@users.noreply.github.com commit -m "People Lights: the bucket, the cups, the streaks, two materials and nine sounds"
```

---

### Task 2: The site: unfinished pass, vehicles, window, streaks

**Files:**
- Modify: `src/main/java/io/github/knaitoe/theoldesthouse/labyrinth/PeopleLightsSite.java`
- Test: `src/main/java/io/github/knaitoe/theoldesthouse/gametest/PeopleLightsTests.java` (rewritten from scratch in this task; the old four tests are deleted since the stages they drive no longer exist)

**Interfaces:**
- Consumes: Task 1's materials, kinds and stages.
- Produces, all `public static` in `PeopleLightsSite`:
  - `void build(ServerLevel l,BlockPos b)` unchanged in meaning: the finished house, as `LiteraryRooms.build` calls it.
  - `void unfinish(ServerLevel l,BlockPos b)`: the prologue state over the same footprint: every interior plaster wall listed in the finished build set to `material("plywood")`; the interior doors (bedroom `(-1,0,-20)`, bathroom `(3,0,-19)`, side door `(7,0,-16)`, study doors `(-2,STUDY,-18)` and `(4,STUDY,-18)`) set to air; the foyer floor `box(-2,-1,-11,1,-1,-5)` set to `material("sawdust")`; Kelly's bathroom wall `box(1,0,-25,1,3,-20)` set to air (the walless toilet); the loft `RAILING` row at `z -12` set to air; `NEWEL` set to stage 1; the runner cells, `SPARE_CHAIR`, `CASE_AT`, `PHONE_AT`, `OFFER_AT`, the hall `BEDSIDE_TABLE` at `ENDING.below()` and the bedroom window panes set to air; the stair's fence banister kept; `cups(l,b,3)`, `bucket(l,b,0)`, `mattress` kept; `car(l,b,true)`.
  - `void finish(ServerLevel l,BlockPos b)`: puts back everything `unfinish` changed (plaster, doors, tile, wall, RAILING, NEWEL stage 0, runner, spare chair, case, phone, table, window panes), removes cups and bucket, `car(l,b,false)`, and adds the two wheelchairs: `chair(l,b,CHAIR_BY_SOFA,WEST,true)` and the spare at `SPARE_CHAIR`. It does not call `build`.
  - `void reset(ServerLevel l,BlockPos b)`: `finish`, then `clearStreaks`, `check(l,b,false)`, `truck(l,b,false)`, `window(l,b,false)`, `lights(l,b,true)`, `runner(l,b,true)`, bedroom door open.
  - `BlockPos MATTRESS=new BlockPos(0,LOFT,-14)`, `BUCKET_AT=new BlockPos(-1,LOFT,-16)`, `BUCKET_EDGE=new BlockPos(0,LOFT,-12)`, `List<BlockPos> CUPS=List.of(new BlockPos(2,LOFT,-14),new BlockPos(2,LOFT,-15),new BlockPos(-2,LOFT,-15))`, `BlockPos WINDOW=new BlockPos(-7,0,-22)` (the opening is `x -7 and -8, y 0..2, z -22`), `BlockPos PORCH=new BlockPos(1,0,-2)`, `BlockPos DEER_AT=new BlockPos(15,YARD,-3)`, `BlockPos CAR_AT=new BlockPos(11,YARD,-6)` (the car and the truck both stand on the drive at `x 10..12, z -7..-4`, built from `Blocks.BLACK_CONCRETE` with `Blocks.GLASS` and two `Blocks.SEA_LANTERN` headlights at the south end for the car; the truck is `Blocks.BROWN_CONCRETE` with an open bed), `List<BlockPos> STREAKS=List.of(new BlockPos(-1,0,-9),new BlockPos(0,0,-7),new BlockPos(-1,0,-11))`, `List<BlockPos> MAINTENANCE=List.of(new BlockPos(1,0,-12),new BlockPos(14,YARD,-19),new BlockPos(2,0,-24))` (the hinge screws on the kitchen doorway, the sump float in the garage's corner, the flange behind her toilet).
  - `void car(ServerLevel l,BlockPos b,boolean there)`, `void truck(ServerLevel l,BlockPos b,boolean there)`, `void window(ServerLevel l,BlockPos b,boolean open)` (open: the six opening cells air; shut: `Blocks.GLASS_PANE` at `x -7` and siding at `x -8`), `boolean windowOpen(ServerLevel l,BlockPos b)`, `void bucket(ServerLevel l,BlockPos b,int stage)` (stage 0 at `BUCKET_AT`, 1 and 2 at `BUCKET_EDGE`, the other cell air), `int bucketStage(ServerLevel l,BlockPos b)` (-1 if none), `void cups(ServerLevel l,BlockPos b,int count)` (the first `count` of `CUPS` set, the rest air), `void streak(ServerLevel l,BlockPos b,BlockPos at,int stage)`, `int streakStage(ServerLevel l,BlockPos b,BlockPos at)` (-1 if none), `void clearStreaks(ServerLevel l,BlockPos b)`, `void check(ServerLevel l,BlockPos b,boolean there)` (the `OFFER` kind at `OFFER_AT`; this is Stan's check, the room's source), `boolean checkThere(ServerLevel l,BlockPos b)`.
  - Kept as they are: `GROUND, STUDY, LOFT, YARD`, every existing position constant, `Floor`, `floor`, `inside`, `inHouse`, `groundFloor`, `upstairs`, `onApron`, `underWell`, `lights`, `lamp`, `lampOn`, `chair`, `mirror`, `mirrorLowered`, `runner`, `runnerLaid`, `caseUpstairs`, `caseDownstairs`, `ROUND`, `RUNNER_CELLS`, `WAY_X`, `WAY_Z`, `FRONT_DOOR`. Delete `offer`, `cards`, `caseCarriedOut`.
  - New predicates: `boolean onLoft(Vec3 r)` (`inHouse(r) && r.y>=LOFT-1.5`), `boolean onStudy(Vec3 r)` (`inHouse(r) && r.y>=STUDY-1 && r.y<LOFT-1.5`), `boolean onStair(Vec3 r)` (`r.x>=-4.5 && r.x<-2.5 && r.z<=-5.5 && r.z>-11 && r.y>=0 && r.y<STUDY`), `boolean atLip(Vec3 r)` (`onStudy(r) && r.x>=-4.5 && r.x<-2.5 && r.z>-11.6 && r.z<=-10.5`), `boolean onPorch(Vec3 r)` (`r.x>=-2.5 && r.x<3 && r.z>-3.5 && r.z<-.5 && r.y>=-.5 && r.y<2`).

- [ ] **Step 1: Write the failing test**

Replace `PeopleLightsTests.java` with the holder, the helpers listed in Global Constraints, and this first test:

```java
@GameTest(template="empty",batch="people_site",timeoutTicks=1200)
public static void theHouseStandsFinishedAndCanBeUnfinishedAndFinishedAgain(GameTestHelper h){
    var f=fixture(h);var p=f.player("people_site",P);var b=f.base(P);var l=f.level(P);
    h.startSequence().thenExecute(()->f.chunks.hold(l,lot(b)))
        .thenWaitUntil(()->h.assertTrue(f.chunks.ready(),"the lot is resident"))
        .thenExecute(()->{
            h.assertTrue(l.getBlockState(b.offset(0,-1,-8)).is(PeopleLightsRegistry.material("tile_large"))&&PeopleLightsBlock.is(l.getBlockState(b.offset(0,PeopleLightsSite.LOFT,-12)),PeopleLightsBlock.Kind.RAILING)&&l.getBlockState(b.offset(PeopleLightsSite.NEWEL)).getValue(PeopleLightsBlock.STAGE)==0&&!PeopleLightsSite.windowOpen(l,b)&&!PeopleLightsSite.checkThere(l,b),"built finished: tile, rail, finial, window shut, no check");
            PeopleLightsSite.unfinish(l,b);
            h.assertTrue(l.getBlockState(b.offset(0,-1,-8)).is(PeopleLightsRegistry.material("sawdust"))&&l.getBlockState(b.offset(0,PeopleLightsSite.LOFT,-12)).isAir()&&l.getBlockState(b.offset(-3,1,-15)).is(PeopleLightsRegistry.material("plywood"))&&l.getBlockState(b.offset(PeopleLightsSite.BEDROOM_DOOR)).isAir()&&l.getBlockState(b.offset(1,1,-22)).isAir()&&l.getBlockState(b.offset(PeopleLightsSite.NEWEL)).getValue(PeopleLightsBlock.STAGE)==1&&PeopleLightsSite.bucketStage(l,b)==0&&PeopleLightsBlock.is(l.getBlockState(b.offset(PeopleLightsSite.CUPS.get(0))),PeopleLightsBlock.Kind.CUP)&&l.getBlockState(b.offset(PeopleLightsSite.CAR_AT)).is(Blocks.BLACK_CONCRETE),"unfinished: sawdust, no rail, plywood, no doors, walless toilet, no finial, the bucket and cups, the car");
            PeopleLightsSite.bucket(l,b,1);h.assertTrue(PeopleLightsSite.bucketStage(l,b)==1&&PeopleLightsBlock.is(l.getBlockState(b.offset(PeopleLightsSite.BUCKET_EDGE)),PeopleLightsBlock.Kind.BUCKET)&&l.getBlockState(b.offset(PeopleLightsSite.BUCKET_AT)).isAir(),"the bucket at the edge");
            PeopleLightsSite.finish(l,b);
            h.assertTrue(l.getBlockState(b.offset(0,-1,-8)).is(PeopleLightsRegistry.material("tile_large"))&&PeopleLightsBlock.is(l.getBlockState(b.offset(0,PeopleLightsSite.LOFT,-12)),PeopleLightsBlock.Kind.RAILING)&&PeopleLightsBlock.is(l.getBlockState(b.offset(PeopleLightsSite.CHAIR_BY_SOFA)),PeopleLightsBlock.Kind.CHAIR)&&PeopleLightsBlock.is(l.getBlockState(b.offset(PeopleLightsSite.SPARE_CHAIR)),PeopleLightsBlock.Kind.CHAIR)&&PeopleLightsSite.bucketStage(l,b)==-1&&!l.getBlockState(b.offset(PeopleLightsSite.CAR_AT)).is(Blocks.BLACK_CONCRETE)&&PeopleLightsBlock.is(l.getBlockState(b.offset(PeopleLightsSite.PHONE_AT)),PeopleLightsBlock.Kind.PHONE),"finished again: two wheelchairs, no bucket, no car, the phone");
            h.assertTrue(PeopleLightsSite.floor(l,b,new Vec3(-.5,0,-15.5))==PeopleLightsSite.Floor.RUNNER,"the runner laid is the quiet stretch");PeopleLightsSite.runner(l,b,false);h.assertTrue(PeopleLightsSite.floor(l,b,new Vec3(-.5,0,-15.5))==PeopleLightsSite.Floor.WOOD,"rolled up, the hall is boards");PeopleLightsSite.runner(l,b,true);
            PeopleLightsSite.streak(l,b,PeopleLightsSite.STREAKS.get(0),0);PeopleLightsSite.streak(l,b,PeopleLightsSite.STREAKS.get(0),1);h.assertTrue(PeopleLightsSite.streakStage(l,b,PeopleLightsSite.STREAKS.get(0))==1,"a streak, rubbed larger");
            PeopleLightsSite.clearStreaks(l,b);h.assertTrue(PeopleLightsSite.streakStage(l,b,PeopleLightsSite.STREAKS.get(0))==-1,"gone by morning");
            PeopleLightsSite.window(l,b,true);h.assertTrue(PeopleLightsSite.windowOpen(l,b)&&l.getBlockState(b.offset(-8,0,-22)).isAir(),"the window opened onto the yard");
            PeopleLightsSite.truck(l,b,true);PeopleLightsSite.check(l,b,true);h.assertTrue(PeopleLightsSite.checkThere(l,b)&&l.getBlockState(b.offset(PeopleLightsSite.CAR_AT)).is(Blocks.BROWN_CONCRETE),"Stan's truck and his check");
            PeopleLightsSite.reset(l,b);h.assertTrue(!PeopleLightsSite.checkThere(l,b)&&!PeopleLightsSite.windowOpen(l,b)&&l.getBlockState(b.offset(PeopleLightsSite.CAR_AT)).isAir(),"reset: finished, bare drive, no check");})
        .thenSucceed();
}
@AfterBatch(batch="people_site") public static void siteDone(ServerLevel l){close();}
```

- [ ] **Step 2: Compile to see it fail**

Run: compile check. Expected: errors naming `unfinish`, `windowOpen`, `checkThere`, `CUPS`, `CAR_AT`, `bucketStage`, `streak`.

- [ ] **Step 3: Implement the site changes**

Rewrite `PeopleLightsSite` as the Interfaces block says. Keep `build` as it is, but add the bedroom window panes to it (so the finished house has the window shut) and keep the javadoc, with a paragraph on the unfinished state and the window. `PeopleLights.java` will not compile until Task 4; to get this task green, stub the old controller: delete the body of `PeopleLights.java` down to the class with `PLACE`, the phase constants and predicates (`KELLY..KELLY_BED`, `kelly`, `inChair`, `onFloor`, `dragging`, `inBed`, `cast`), `clearAll()`, `arrive(ServerPlayer,BlockPos,CompoundTag)` (a cue only), `click(...)` returning false, `talk(...)` returning false, `complete(...)` doing nothing, and an empty `tick`. Task 4 rebuilds it.

- [ ] **Step 4: Run the test**

Run: the test command with `PeopleLightsTests#theHouseStandsFinishedAndCanBeUnfinishedAndFinishedAgain`.
Expected: `1 required tests passed` (or the framework's equivalent line with no failures).

- [ ] **Step 5: Commit**

```bash
git add src/main/java/io/github/knaitoe/theoldesthouse/labyrinth/PeopleLightsSite.java src/main/java/io/github/knaitoe/theoldesthouse/labyrinth/PeopleLights.java src/main/java/io/github/knaitoe/theoldesthouse/gametest/PeopleLightsTests.java
git -c user.name=Knaitoe -c user.email=91229993+Knaitoe@users.noreply.github.com commit -m "People Lights: the house unfinished and finished, the window, the streaks, the vehicles"
```

---

### Task 3: The spare chair the reader rides

**Files:**
- Create: `src/main/java/io/github/knaitoe/theoldesthouse/labyrinth/PeopleLightsChair.java`
- Create: `src/main/java/io/github/knaitoe/theoldesthouse/client/PeopleLightsChairRenderer.java`
- Modify: `PeopleLightsRegistry.java` (entity type), the client class that registers `BackseatRegistry.SEAT`'s renderer (same event, one more line)
- Test: `PeopleLightsTests#theSpareChairRollsWhereItsRiderWalksAndNeverOffTheStudy`

**Interfaces:**
- Produces: `PeopleLightsRegistry.CHAIR`: `DeferredHolder<EntityType<?>,EntityType<PeopleLightsChair>>`, id `people_chair`, `MobCategory.MISC`, `sized(.9F,1F)`, `clientTrackingRange(10)`, `updateInterval(1)`; the registry's `register(bus)` registers its `ENTITIES` register.
- Produces: `public final class PeopleLightsChair extends Entity` with `public void bind(BlockPos base)` (the house it belongs to), `public BlockPos base()`, `public static @Nullable PeopleLightsChair sit(ServerPlayer p,BlockPos b,BlockPos at,Direction facing)` (removes the CHAIR block at `b.offset(at)`, spawns the entity at its bottom center facing `facing`, `p.startRiding(chair,true)`; null and no change if the block there is not a CHAIR), `public void stand(ServerPlayer p)` (ejects, puts a CHAIR block at the entity's block position facing its yaw's nearest direction, discards), `public void push(double blocks)` (moves the entity `blocks` along its facing on the study plane, clamped as below), `public int pushes()` (how many pushes toward the lip since the last haul back), `public void haulBack()` (moves the entity one block north, resets pushes). Tick: with a rider, read `rider.zza` and `rider.xxa` (the input the client sends while riding), set yaw to the rider's `getYRot()`, move `0.08` blocks per tick along the input; every 10 ticks of movement play `PeopleLights.wheels(PeopleLightsSite.floor(...))`-equivalent for the study (the study floor is carpet: play `PeopleLightsRegistry.WHEELS_RUNNER` at `.25F`; on the ground floor the surface sound by `PeopleLightsSite.floor`); clamp: an entity whose `base` is set never moves to a position where `PeopleLightsSite.onStudy(rel)` is false while it was true, and never past `rel.z > -11.6` within `x -4.5..-2.5` (the lip) except through `push`, which may bring it to `rel.z = -10.9` at most; `getDismountLocationForPassenger` is the block north of the chair; `canAddPassenger` only when empty.
- Produces: `PeopleLightsChairRenderer extends EntityRenderer<PeopleLightsChair>` drawing `PeopleLightsBlock.of(Kind.CHAIR, facing)` with `Minecraft.getInstance().getBlockRenderer().renderSingleBlock` (as `LiteraryRenderers` line 2010 does for Kelly), rotated to the entity's yaw.

- [ ] **Step 1: Write the failing test**

```java
@GameTest(template="empty",batch="people_chair",timeoutTicks=1200)
public static void theSpareChairRollsWhereItsRiderWalksAndNeverOffTheStudy(GameTestHelper h){
    var f=fixture(h);var p=f.player("people_rider",P);var b=f.base(P);var l=f.level(P);
    h.startSequence().thenExecute(()->f.chunks.hold(l,lot(b)))
        .thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&f.chunks.entityTicking(l,b,b.offset(0,0,-13)),"the lot is resident"))
        .thenExecute(()->{at(f,p,-3.5,PeopleLightsSite.STUDY,-13.5,180,0);
            var chair=PeopleLightsChair.sit(p,b,PeopleLightsSite.SPARE_CHAIR,Direction.SOUTH);
            h.assertTrue(chair!=null&&p.getVehicle()==chair&&l.getBlockState(b.offset(PeopleLightsSite.SPARE_CHAIR)).isAir(),"the reader sits in the spare chair and the block is gone");
            p.zza=1F;p.setYRot(180);})
        .thenIdle(30)
        .thenExecute(()->{var chair=(PeopleLightsChair)p.getVehicle();var r=chair.position().subtract(b.getX(),b.getY(),b.getZ());
            h.assertTrue(r.z>-13.4&&r.z<=-11.6+1e-6&&r.y>=PeopleLightsSite.STUDY-.01,"rolled south toward the stair by walking, and stopped short of the lip: "+r);
            for(int i=0;i<3;i++)chair.push(.3);var lip=chair.position().subtract(b.getX(),b.getY(),b.getZ());
            h.assertTrue(chair.pushes()==3&&lip.z>-11.6&&lip.z<=-10.9+1e-6&&lip.y>=PeopleLightsSite.STUDY-.01,"three pushes bring it to the lip and no further: "+lip);
            chair.haulBack();var back=chair.position().subtract(b.getX(),b.getY(),b.getZ());h.assertTrue(chair.pushes()==0&&back.z<lip.z-.9,"hauled back a block");
            p.zza=0F;p.xxa=1F;p.setYRot(180);})
        .thenIdle(40)
        .thenExecute(()->{var chair=(PeopleLightsChair)p.getVehicle();var r=chair.position().subtract(b.getX(),b.getY(),b.getZ());
            h.assertTrue(PeopleLightsSite.onStudy(r),"strafing toward the rail's end never leaves the study floor: "+r);
            chair.stand(p);h.assertTrue(p.getVehicle()==null&&!chair.isAlive()&&PeopleLightsBlock.is(l.getBlockState(b.offset(BlockPos.containing(r.x,PeopleLightsSite.STUDY,r.z))),PeopleLightsBlock.Kind.CHAIR),"standing up leaves the chair where it stood");})
        .thenSucceed();
}
@AfterBatch(batch="people_chair") public static void chairDone(ServerLevel l){close();}
```

- [ ] **Step 2: Compile to see it fail** (errors on `PeopleLightsChair`).

- [ ] **Step 3: Implement the entity, the registration and the renderer** per Interfaces. The renderer registration goes beside `BackseatRegistry.SEAT`'s (`EntityRenderers.register(PeopleLightsRegistry.CHAIR.get(), PeopleLightsChairRenderer::new)`).

- [ ] **Step 4: Run the test** → passes.

- [ ] **Step 5: Commit**

```bash
git add src/main/java/io/github/knaitoe/theoldesthouse/labyrinth/PeopleLightsChair.java src/main/java/io/github/knaitoe/theoldesthouse/client/PeopleLightsChairRenderer.java src/main/java/io/github/knaitoe/theoldesthouse/labyrinth/PeopleLightsRegistry.java src/main/java/io/github/knaitoe/theoldesthouse/client src/main/java/io/github/knaitoe/theoldesthouse/gametest/PeopleLightsTests.java
git -c user.name=Knaitoe -c user.email=91229993+Knaitoe@users.noreply.github.com commit -m "People Lights: the spare wheelchair, ridden and steered by walking"
```

---

### Task 4: The texts, and the controller through the morning after (stages 0 to 2)

**Files:**
- Rewrite: `src/main/java/io/github/knaitoe/theoldesthouse/labyrinth/PeopleLightsTexts.java`
- Rewrite: `src/main/java/io/github/knaitoe/theoldesthouse/labyrinth/PeopleLights.java`
- Test: `PeopleLightsTests#thePrologueCountsTheSecondsToTheStair`

**Interfaces:**
- Produces in `PeopleLightsTexts` (all `public static final String` unless noted), the fixed lines, each used once by the controller:
  - `HINT` (the content note, one line written from the spec's Content note paragraph, beginning "This house holds"), `AFTER` ("The porch light is on. You know this house too well to knock."), `source()` returns Stan's check as a `HouseWriting.WritingStyle.WILL` book titled "Stan's check", author "Stan", two pages (a cashier's check made out to Mark and Kelly for "the fair price, and more than fair", and under it in his hand "For the house. Tomorrow. Dad"); the old offer pages are gone.
  - Narration: `N_WOKE_FALLING="My wife says she woke falling."`, `N_NOT_HOW="But that's not how any of it went."`, `N_NO_EXCUSE="Which is no excuse, I know."`, `N_TOWNHOUSE` (the builder's one sentence about the townhouse door's side of the bed, before `N_NO_EXCUSE`), `N_THREE_SECONDS="I'm thinking it took her between three and four seconds to reach the concrete."`, `N_WHERE_I_WAS="I was up in the loft, listening to a squirrel chatter."`, `N_WHY_UP_THERE` (Stan's line as narration: "\"Why way the hell up there?\" he said to me, in the hallway, and I shrugged."), `N_FINISHED="But the house, our house. It's finished, now. It's ours."`, `N_CAN_STAND="Can stand forever."`, `N_FEAR="for fear that she'd look over at me"` (used inside a sentence the builder writes), `N_NOT_FIRST="and probably not for the first time."`, `N_LEFT_SIDE="my left side of the bed, it's not jinxed now."`, `N_AWAIT="I turned my head to the kitchen, to await her return."`, `N_ADVANTAGE="taking advantage of her condition"`, `N_MISJUDGE="all it had to do was let me misjudge once."`, `N_MARBLE="its black marble eyes judging me."`, `N_DRAWN="something's being steadily drawn from them."`, `N_CLOSING=List.of("Of course.","My wife says she woke falling.","What she doesn't know, though, it's that I was already down here, waiting for her.","That I was going to catch her all along.","That one of these nights we're going to walk upstairs together, hand in hand.","That, in some houses, love really can last forever.")`, `N_NOT_COUNTRY="We aren't country people."`, `N_SOLD_LAST="Her foot never curled against the pillow. I never found out what the drop tastes like."`, `N_FAULT="It's my fault, what happened to Kelly."`, `N_TASTE` (the refusal to say what the drop tastes like, builder's sentence), `N_DREAM` (the yellow line, "Careful," her firm young thigh: three short sentences, builder's), `N_HIP` (the spot on the right hip, builder's sentence), `N_SURFACES` (names the four surfaces once, builder's sentence), `N_LEG="A side view of a leg on the foyer floor."`, `N_WHEELS_STOP="Her wheels stopped. Something else started: pull, pull, breathe."`.
  - Speech: `K_RAILING_FIRST="Railing first."`, `K_DIDNT_WAKE="I didn't want to wake you."`, `K_TREE="Go make like a tree."`, `K_WHAT_DOING="What are you doing?"`, `K_COLD="It's getting cold."`, `K_OUR_HOUSE="But this is our house. Our home."`, `K_HAPPY_BIRTHDAY="Happy birthday,"`, `K_ONE_MORE="Okay. My dad, the deal. The gift. Just one more night. We'll call him in the morning. Together."`, `K_ATHLETIC="You're just saying that because I'm so athletic."`, `K_WHATS_WITH_YOU="What's with you tonight?"`, `K_DIFFERENT="You're different."`, `K_DONT_SELL="I don't want to sell."`, `K_SCARED="You're scared."`, `K_FATHER="What was my dad doing here?"`, `K_ANTS` (her dad and the ants, builder's line), `M_I_KNOW="I know."`, `M_LOVE="I love you."`, `M_YOU="You."`, `M_UPSTAIRS="Should we go upstairs?"`, `M_SELL="Stan. Fair price. Tomorrow."`, `M_SELL_EARLY="Stan. Buy it back. Fair price."`, `M_NEED_ANYTHING="Need anything before I go up?"`, `M_LIE="Asking about your birthday."`, `M_TRUTH="He wants to buy the house."`, `M_NOT_AWAKE="She wasn't awake."`, `M_SLEEPWALKING="Sleepwalking."`, `M_GENEROUS="It's a generous offer."`, `M_BUY_BACK="You're trying to buy her back."`, `M_TAKE_CARE="I can take care of her."`, `S_WHY_CALL="Then why'd you call me?"`, `S_PANTYHOSE` (said to the road, builder's two sentences), `S_OFFER` (the offer, builder's two sentences ending with the fair price), `S_REPLY_GENEROUS`, `S_REPLY_BUY_BACK`, `S_REPLY_TAKE_CARE` (Stan's one-line answers, builder's).
  - Cues: `C_GO_IN="The car's lights are on. Go in."`, `C_BUCKET="The bucket. Set it at the edge."`, `C_OFF_TO_WORK="Off to work."`, `C_RUG="The rug."`, `C_FORWARD_BACK="Forward. Back."`, `C_THE_DOOR="The door."`, `C_CATCH_ONE="Catch one."`, `C_WINDOW="The window."`, `C_HIS_PHONE="It's his to pick up."`.
  - `public static String witness(String outcome)` and `public static String ended(String outcome)` and `public static String afterwards(String reader,CompoundTag own)` and `public static ItemStack account(String reader,CompoundTag own)`: Task 8 fills them; in this task `witness` and `ended` return the spec's lines (`witness`: the two pool lines from the spec's "The account and the Witness"; `ended`: `sold` → "Stan's truck, and the house behind you with the lights on and nobody in it.", `stayed` → "The garage's back door. You get there on your hands.") and `afterwards` returns `N_FAULT` only.
- Produces in `PeopleLights` (public unless noted):
  - Stages: `WALK_IN=0, PROLOGUE=1, MORNING_AFTER=2, FIRST_DAY=3, FIRST_NIGHT=4, STAN_MORNING=5, SECOND_DAY=6, LAST_EVENING=7, LAST_NIGHT=8, LAST_MORNING=9, SOLD_MORNING=10, OVER=11`; `EMPTY_RESET=100`.
  - Timings (ticks, `static final int`): `DARK=200` (each timed sleep), `STAN_COMES=1800` (after waking in stage 2), `BEAT=2400` (the default timeout of a beat), `LUNCH_WAIT=3600`, `FIRST_PULL_AFTER=600`, `ROUND_LENGTH=3400`, `LIP_PUSHES=3`, `NAUSEA=100`, `LOOKED_UP_SHOWN=20`, `DOOR_CUE_AFTER=400`, `CLOSING_GAP=40`, `BACKWARD_WALK=60`.
  - Phases kept: `KELLY=57,KELLY_CHAIR=58,KELLY_FLOOR=59,KELLY_DRAG=60,MARK=61,STAN=62,LIKENESS=63,KELLY_BED=64`, with `kelly`, `inChair`, `onFloor`, `dragging`, `inBed`, `cast` (the `MARK` phase stays in the catalog for `StairCompany` but is never spawned).
  - `static final class Evening`: `base, tick, since, stage, empty`; `UUID kelly, stan, likeness, deer, mark` (the reader who is Mark); `long wokeAt`; `boolean bucketSet, pulled, runnerRolled, lainDown, doorShut, sold`; `int pushes`; the path walker fields as before.
  - For tests: `int stage(BlockPos b)`, `@Nullable UUID mark(BlockPos b)`, `@Nullable LiteraryActor kellyActor(ServerLevel,BlockPos)`, `stanActor`, `likenessActor`, `void advance(ServerLevel l,BlockPos b,int to)` (calls `next` until `stage==to`, waking sleepers first), `void skip(BlockPos b,int ticks)` (adds to `since` and `tick` so timeouts fire), `boolean asleep(ServerPlayer p)`, `boolean crawling(ServerPlayer p)`, `void clearAll()`.
  - Speech helpers kept: `cue`, `line`, `stage(String)` renamed `narration(String)`, `say(l,e,who,said)`, `note(l,e,what)` (narration to every reader inside), `each`, `readers(l,b)`, `own`, `save`, `rel`, `at`, `v`, `spawn`, `actor`, `place`, `seat`, `clearActors`, `follow`, `stopWalking`, `wheels`, `wheelSound`, `closest`, `watched`. New: `mark(l,e)` returns the `ServerPlayer` who is Mark or null; `isMark(ServerPlayer,Evening)`; `flag(ServerPlayer p,String key)` sets a boolean in the reader's record and saves; `flagMark(l,e,key)`.
  - Sleep: `private static final Map<UUID,Long> SLEEPERS`; `static void sleepAll(ServerLevel l,Evening e,Vec3 at,int ticks,Runnable whenDark)`: every reader inside is teleported to `at` (spread by index along x), given `setForcedPose(Pose.SLEEPING)`, a movement hold (the `CabinBargain.hold` pattern: `MOVEMENT_SPEED` and `JUMP_STRENGTH` modifiers at -1 total), `HousePackets.send(p,new HouseFadePayload(20,ticks-40,40))`, and `SLEEPERS.put(uuid, now+ticks)`; `whenDark` runs once at `ticks/2` (the house is rebuilt while nobody can see). The tick wakes each sleeper at their time: forced pose null, hold off. Logout and `clearAll` clear the map and the pose. This replaces `startSleeping`: the loft has no bed and several readers share one bed, so the pose is forced instead (ruling recorded here).
  - Fall: `@SubscribeEvent static void fall(LivingFallEvent e)`: a `ServerPlayer` whose current place is `PLACE` and who is inside the house has the event cancelled; if the Evening's stage is `PROLOGUE` and they were on the loft within the last 40 ticks (track `lastLoftTick` per reader in a map), `note(N_NOT_HOW)`, `say Kelly K_RAILING_FIRST`, `flag(p,"WentOverTheEdge")`, once per fall (the map entry is cleared on landing).
  - Stage logic for 0 to 2, in `step(l,e)` and `reader(p,b,own,e)`:
    - `WALK_IN`: on the first tick spawn nothing yet; `PeopleLightsSite.unfinish` at `tick==0`, lights off except nothing (the house is dark: `lights(l,b,false)`), `car(l,b,true)` is part of `unfinish`. A reader stepping onto the walk (`r.z<-.5 && r.z>-3.5`) gets `note(N_WOKE_FALLING)` once (per Evening) and `cue(C_GO_IN)`. The first reader with `inHouse(r)` becomes `e.mark`, gets `Role=mark`; others entering get `Role=companion`; then `next(PROLOGUE)`.
    - `PROLOGUE`: on entry spawn Kelly `KELLY_BED` at `MATTRESS` west half (`v(.5,LOFT,-13.5)`, yaw 90) and play `GIGGLE` every 200 ticks from her; `cups(3)` and `bucket(0)` already placed. Clicks (in `clicked`): `CUP` → if the clicker is `onLoft` and within 2 blocks of `BUCKET_EDGE`'s row (`r.z>-13.5`), remove that cup, play `STRAW_DROP` at the loft edge and 20 ticks later `SPLASH` at `(0,0,-8)`, `say Kelly K_ANTS` the first time, `flag("DroppedStraws")`, and set the clicker's forced pose `SWIMMING` for 40 ticks (bellydown; a `BELLY` map released by the tick); else `cue("Closer to the edge.")`. `BUCKET` stage 0 → if the clicker is within 2.5 of `BUCKET_EDGE`: `bucket(1)`, play `BUCKET` once, `note` the one sentence on it rattling if nudged (builder's), `e.bucketSet=true`, `flag("SetTheBucket")` for every reader inside; else `cue(C_BUCKET)`. `MATTRESS` → if `!e.bucketSet`: `say Kelly K_RAILING_FIRST`; else `note(N_TOWNHOUSE)`, `note(N_NO_EXCUSE)`, `sleepAll(l,e,v(.5,LOFT,-14.5),DARK, ()->{})` and `next(MORNING_AFTER)` is scheduled for when the sleepers wake (`e.since` reset at wake; set `e.wokeAt=tick`). Every 600 ticks without the bucket set, `cue(C_BUCKET)` to every reader.
    - `MORNING_AFTER`: on wake: Kelly moved to `FELL` as `KELLY_FLOOR` face down (yaw 0), `bucket(2)`, the `SQUIRREL` sound from `FELL` every 60 ticks until Stan arrives; lights on. `GotUpAfter`: for each reader with `GotUpAfter==-1`, the first tick `onStair(r)` sets it to `(tick-wokeAt)/20` and `note(N_THREE_SECONDS)` to that reader. A reader within 2 blocks of `FELL` who is crouching gets the kneel narration once (builder's three sentences: the teeth, the blood from her ear, the sawdust on her open eyes). At `since>=STAN_COMES`: spawn Stan at `v(.5,0,-3.5)` yaw 0, walk to `v(-.5,0,-7.5)`; on arrival `note` the four Stan beats as one narration paragraph (spits, rubs, cough, head to chest; he does not look at Mark), and if Mark has `GotUpAfter==-1` set it to `STAN_COMES/20` and `note(N_WHERE_I_WAS)` to Mark. 100 ticks after Stan arrives: `note(N_WHY_UP_THERE)`, `note(N_FINISHED)`, then `sleepAll(l,e,v(.5,0,-6.5),DARK, ()->{clearActors; PeopleLightsSite.finish(l,b); lights(l,b,true);})` with `next(FIRST_DAY)` at wake, readers set down at `v(.5,0,-6.5)` by the front door.
  - `next(l,e,to)` resets `since`, stops walking, and does per-stage entry work; stages 3 and later are stubs in this task (entry does nothing).
  - `arrive(p,b,own)`: completed → `cue(AFTER)`; else `cue(HINT)` (the content note, shown not gated).
  - `complete(p,own)`: as before (book from `LiteraryTexts.ending`, `WitnessAccount.resolve(p,story,outcome)`, `Completed`, `setCompleted`, `cue(ended(outcome))`), plus release of any crawl or chair.
  - `click(p,b,rel,own)` keeps the save-then-fresh-read wrapper; `talk(p,actor)` dispatches to `kellyMenu`, `stanMenu`, and the other (`cue("Nobody is there.")` for Mark; for a companion `flag("SawTheOther")` and `cue("She is standing right there.")`).

- [ ] **Step 1: Write the failing test**

```java
/** The lot resident, every reader on the walk, then in through the front door; the first one in is Mark. */
private static GameTestSequence walkIn(GameTestHelper h,LiteraryTests.Fixture f,ServerPlayer... readers){
    var b=f.base(P);var l=f.level(P);
    return h.startSequence().thenExecute(()->f.chunks.hold(l,lot(b)))
        .thenWaitUntil(()->h.assertTrue(f.chunks.ready()&&f.chunks.entityTicking(l,b,b.offset(0,0,-20)),"the house is resident"))
        .thenExecute(()->{for(var r:readers)at(f,r,.5,0,-1.5,180,0);})
        .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.WALK_IN&&l.getBlockState(b.offset(0,-1,-8)).is(PeopleLightsRegistry.material("sawdust")),"the walk in, the house unfinished"))
        .thenExecute(()->{for(var r:readers)at(f,r,.5,0,-6.5,180,0);})
        .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.PROLOGUE&&readers[0].getUUID().equals(PeopleLights.mark(b)),"in through the door: the prologue, and the first one in is Mark"));
}

@GameTest(template="empty",batch="people_prologue",timeoutTicks=4000)
public static void thePrologueCountsTheSecondsToTheStair(GameTestHelper h){
    var f=fixture(h);var p=f.player("people_mark",P);var b=f.base(P);var l=f.level(P);
    walkIn(h,f,p)
        .thenExecute(()->{h.assertTrue("mark".equals(f.own(p,P).getString("Role")),"his record says so");
            at(f,p,.5,PeopleLightsSite.LOFT,-14.5,180,0);
            h.assertTrue(click(f,p,PeopleLightsSite.MATTRESS)&&PeopleLights.stage(b)==PeopleLights.PROLOGUE&&!PeopleLights.asleep(p),"no bed before the bucket: Railing first");
            h.assertTrue(click(f,p,PeopleLightsSite.CUPS.get(0))&&f.own(p,P).getBoolean("DroppedStraws")&&l.getBlockState(b.offset(PeopleLightsSite.CUPS.get(0))).isAir(),"a drop down three storeys");
            h.assertTrue(click(f,p,PeopleLightsSite.BUCKET_AT)&&PeopleLightsSite.bucketStage(l,b)==1&&f.own(p,P).getBoolean("SetTheBucket"),"the bucket at the edge");
            // Over the open edge: unharmed, counted once.
            float before=p.getHealth();at(f,p,.5,PeopleLightsSite.LOFT,-11.5,180,0);p.setNoGravity(false);p.setDeltaMovement(0,-.5,-.2);})
        .thenWaitUntil(()->h.assertTrue(p.onGround()&&p.position().subtract(b.getX(),b.getY(),b.getZ()).y<1,"landed in the sawdust"))
        .thenIdle(5)
        .thenExecute(()->{h.assertTrue(p.getHealth()>=20F-1e-3&&f.own(p,P).getBoolean("WentOverTheEdge"),"no harm, and counted");p.setNoGravity(true);
            at(f,p,.5,PeopleLightsSite.LOFT,-14.5,180,0);h.assertTrue(click(f,p,PeopleLightsSite.MATTRESS)&&PeopleLights.asleep(p),"bed, on the left, asleep");})
        .thenWaitUntil(()->h.assertTrue(!PeopleLights.asleep(p)&&PeopleLights.stage(b)==PeopleLights.MORNING_AFTER,"the morning after"))
        .thenExecute(()->{var k=PeopleLights.kellyActor(l,b);h.assertTrue(k!=null&&k.phase()==PeopleLights.KELLY_FLOOR&&PeopleLightsSite.bucketStage(l,b)==2&&f.own(p,P).getInt("GotUpAfter")==-1,"Kelly face down in the sawdust, the bucket on its side, the seconds not yet counted");})
        .thenIdle(60)
        .thenExecute(()->at(f,p,-3.5,3,-7.5,0,0))
        .thenWaitUntil(()->h.assertTrue(f.own(p,P).getInt("GotUpAfter")>=3,"the first step onto the stair counts the seconds: "+f.own(p,P).getInt("GotUpAfter")))
        .thenExecute(()->PeopleLights.skip(b,PeopleLights.STAN_COMES))
        .thenWaitUntil(()->h.assertTrue(PeopleLights.stanActor(l,b)!=null,"Stan comes through the front door"))
        .thenWaitUntil(()->h.assertTrue(PeopleLights.asleep(p),"the hospital is a dark"))
        .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.FIRST_DAY&&!PeopleLights.asleep(p)&&l.getBlockState(b.offset(0,-1,-8)).is(PeopleLightsRegistry.material("tile_large"))&&PeopleLightsBlock.is(l.getBlockState(b.offset(PeopleLightsSite.SPARE_CHAIR)),PeopleLightsBlock.Kind.CHAIR),"the house finished around them in the dark"))
        .thenSucceed();
}
@AfterBatch(batch="people_prologue") public static void prologueDone(ServerLevel l){close();}
```

- [ ] **Step 2: Compile to see it fail** (errors on `PeopleLights.mark`, `asleep`, `skip`, `WALK_IN`, `PROLOGUE`).

- [ ] **Step 3: Rewrite `PeopleLightsTexts` and `PeopleLights` through stage 2** per Interfaces. The class javadoc of `PeopleLights` describes the rework in the mod's voice and names the design doc and `docs/PEOPLE_LIGHTS_0_4_817.md`.

- [ ] **Step 4: Run the test** → passes. Also run `PeopleLightsTests#theHouseStandsFinishedAndCanBeUnfinishedAndFinishedAgain` again → passes.

- [ ] **Step 5: Commit**

```bash
git add src/main/java/io/github/knaitoe/theoldesthouse/labyrinth/PeopleLights.java src/main/java/io/github/knaitoe/theoldesthouse/labyrinth/PeopleLightsTexts.java src/main/java/io/github/knaitoe/theoldesthouse/gametest/PeopleLightsTests.java
git -c user.name=Knaitoe -c user.email=91229993+Knaitoe@users.noreply.github.com commit -m "People Lights: the reader is Mark; the walk in, the first night and the morning after"
```

---

### Task 5: The first day and the first night (stages 3 and 4), and the phone

**Files:**
- Modify: `PeopleLights.java`
- Test: `PeopleLightsTests#theFirstPullIsHeardAtTheDeskAndTheRecordSaysWhetherMarkWentDown`, `PeopleLightsTests#theNightRoundBitesAndTheBloodIsGoneByMorning`

**Interfaces:**
- Consumes: Task 4's Evening, helpers, texts; Task 2's site calls.
- Produces: stage entry and tick logic for `FIRST_DAY` and `FIRST_NIGHT`; `phone(p,b,own,e)` for the PHONE click (used from stage 3 through 7 by Mark only); `startSold(l,e)` entering `SOLD_MORNING` (Task 7 fills its sequence; this task only sets the flags and the stage).
  - `FIRST_DAY` entry: Kelly `KELLY_CHAIR` at `SOFA` west side `v(5.5,0,-8.5)` facing west, `chair(CHAIR_BY_SOFA,WEST,true)`; `note(N_CAN_STAND)` with the builder's one sentence before it on the house divided; `cue(C_OFF_TO_WORK)` to Mark. Beats, each timing out at `BEAT` unless listed: (a) **commute**: the fence block at `(-2,1,-7)` (the banister, any `DARK_OAK_FENCE` on the stair) clicked by Mark → `say Mark M_NEED_ANYTHING`, `say Kelly K_TREE`, `e.beat=1`; a reader on the stair whose view vector dotted toward `(1,0,-8)` (the well) exceeds `.6` while `r.y<STUDY-1` is flagged `LookedOverTheRail` with `note` (`N_FEAR` inside the builder's sentence). (b) **work**: `DESK_CHAIR` clicked by Mark on the study → seat him (teleport to its bottom center, no pose), `e.beat=2`, `since=0`; Kelly then wheels a route through the four surfaces (`follow` with the 0.4.253 household route list, speed `.11`, `wheelSound`) and `note(N_SURFACES)` once to readers upstairs; while Mark sits at the desk the other stands at the top of the ladder, `LIKENESS` at `(6,LOFT,-20)` facing west, hidden from Mark (Task 9's `hide`), discarded when he leaves the desk chair; at `since>=FIRST_PULL_AFTER` (or `BEAT` without the desk) → the **first pull**: Kelly `KELLY_DRAG` at `v(.5,0,-9.5)` crawling to `BATH_DOOR` at `.035`, `PULLING` every 40 ticks, `note(N_WHEELS_STOP)` to every reader, `e.pulled=true`, `e.beat=3`. During the pull: a reader `onStudy` within 2 of the rail row `z -12` looking down the well → `note(N_LEG)`, `flag("SawFromTheRail")` once; Mark on the ground floor within 3 blocks of Kelly → she stops for 40 ticks, `SceneFootpaths.face`, `say Kelly K_DIDNT_WAKE`, `flag("WentDownForTheFirstPull")` once. When she reaches `BATH_DOOR` or `BEAT` passes with nobody down: back to the couch (teleport, `KELLY_CHAIR` seated), and if `!WentDownForTheFirstPull` for Mark `note(N_NOT_FIRST)` with the builder's lead-in. Then `cue(C_RUG)` to Mark, `e.beat=4`. (c) **the runner**: any `RUNNER` cell clicked by any reader → `runner(l,b,false)`, give the clicker the `CARRIED` item model 3 (the old `take(p,3,"The rug")`), `say Kelly K_WHAT_DOING`, `e.runnerRolled=true`, `flag("RolledTheRunner")` for every reader; the item is released when the carrier is in the garage (`r.x>=9`), or on leaving the house, or at `BEAT`. (d) **lunch** begins at `e.beat>=4` or after `BEAT` since the pull: Kelly wheels to `FELL`, `say Kelly K_COLD` at once and again at 600 ticks (the first "call", the second the same words with "Mark." before them); Mark `groundFloor` within 4 of `FELL` → `flag("CameWhenCalled")` and `next(FIRST_NIGHT)`; at `LUNCH_WAIT` → `next(FIRST_NIGHT)` without the flag.
  - `FIRST_NIGHT` entry: lights off, bedroom door open, `note(N_LEFT_SIDE)` with the builder's wine sentence before it, Kelly `KELLY_BED` at `BED`, `chair(BED_CHAIR,NORTH,true)`; `sleepAll(l,e,v(-4.5,0,-21.5),DARK,()->{})`; at wake: Kelly `KELLY_DRAG` at `v(1.5,0,-16.5)` (the island), `PULLING` from her every 40 ticks, the round `PeopleLightsSite.ROUND` walked at `.035` for `ROUND_LENGTH` ticks, never stopping for anyone (no block check), then back to `BED` as `KELLY_BED` and `next(STAN_MORNING)` 100 ticks later. On the second pass of waypoint index 3 (the newel) and after: `streak(STREAKS.get(i),0)` for each streak position as she passes within 1.2 of it. Per reader: `LayThere` if Mark is still within 2 of `v(-4.5,0,-21.5)` and `isSleeping`-equivalent (has not moved more than 1 block) when the round ends; `FollowedHer` if a reader is within 4 of Kelly for 200 cumulative ticks while she crawls; `RubbedTheBlood` if a reader crouches on a streak cell (`streak(..,1)`, narration builder's); `WasBitten` if a reader right-clicks her (`talk` on Kelly in this stage): `p.hurt(l.damageSources().generic(),2.0F)` capped so health never drops below `1.0F`, `SceneFootpaths.face` for 20 ticks, `note(N_AWAIT)` to that reader, the bite is once per reader per night. Gauze: the record flag is enough (Task 6 narrates it).
  - **The phone** (`PHONE` click): if `e.stage<FIRST_DAY || e.stage>LAST_EVENING` → `cue` ("The kitchen phone, on the wall at a height someone sitting can reach."); if the clicker is not Mark → `cue(C_HIS_PHONE)`; else `say Mark` (`M_SELL_EARLY` if `e.stage<STAN_MORNING` else `M_SELL`), `say Kelly K_DONT_SELL`, `say Mark M_I_KNOW`, `flag("SoldBeforeTheOffer")` if `e.stage<STAN_MORNING`, `flag("SoldBeforeThePull")` if `!e.pulled`, `e.sold=true`, `startSold(l,e)`.

- [ ] **Step 1: Write the failing tests**

```java
@GameTest(template="empty",batch="people_day",timeoutTicks=6000)
public static void theFirstPullIsHeardAtTheDeskAndTheRecordSaysWhetherMarkWentDown(GameTestHelper h){
    var f=fixture(h);var p=f.player("people_desk",P);var b=f.base(P);var l=f.level(P);
    walkIn(h,f,p)
        .thenExecute(()->PeopleLights.advance(l,b,PeopleLights.FIRST_DAY))
        .thenWaitUntil(()->{var k=PeopleLights.kellyActor(l,b);h.assertTrue(PeopleLights.stage(b)==PeopleLights.FIRST_DAY&&k!=null&&k.phase()==PeopleLights.KELLY_CHAIR&&PeopleLightsSite.runnerLaid(l,b),"the first finished day: Kelly on the couch, the runner down");})
        .thenExecute(()->{at(f,p,-3.5,2,-7.5,0,-60);})
        .thenWaitUntil(()->h.assertTrue(f.own(p,P).getBoolean("LookedOverTheRail"),"looking down the well on the way up is counted"))
        .thenExecute(()->{at(f,p,2.5,PeopleLightsSite.STUDY,-14.5,0,0);h.assertTrue(click(f,p,PeopleLightsSite.DESK_CHAIR),"Mark sits down to work");})
        .thenWaitUntil(()->{var k=PeopleLights.kellyActor(l,b);h.assertTrue(k!=null&&k.phase()==PeopleLights.KELLY_DRAG,"her wheels stop; the pull starts");})
        .thenExecute(()->{at(f,p,-.5,0,-10.5,0,0);})
        .thenWaitUntil(()->h.assertTrue(f.own(p,P).getBoolean("WentDownForTheFirstPull"),"down for the first pull: I didn't want to wake you"))
        .thenWaitUntil(()->{var k=PeopleLights.kellyActor(l,b);h.assertTrue(k!=null&&k.phase()==PeopleLights.KELLY_CHAIR,"back on the couch");})
        .thenExecute(()->{h.assertTrue(click(f,p,PeopleLightsSite.RUNNER_CELLS.get(3))&&!PeopleLightsSite.runnerLaid(l,b)&&p.getMainHandItem().is(PeopleLightsRegistry.CARRIED.get())&&f.own(p,P).getBoolean("RolledTheRunner"),"the runner rolled and on his shoulder");
            at(f,p,11.5,PeopleLightsSite.YARD,-15.5,0,0);})
        .thenWaitUntil(()->h.assertTrue(!p.getMainHandItem().is(PeopleLightsRegistry.CARRIED.get()),"set down in the garage"))
        .thenExecute(()->{PeopleLights.skip(b,PeopleLights.BEAT);at(f,p,.5,0,-8.5,0,0);})
        .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.FIRST_NIGHT&&f.own(p,P).getBoolean("CameWhenCalled"),"lunch, when called"))
        .thenSucceed();
}
@AfterBatch(batch="people_day") public static void dayDone(ServerLevel l){close();}

@GameTest(template="empty",batch="people_night",timeoutTicks=6000)
public static void theNightRoundBitesAndTheBloodIsGoneByMorning(GameTestHelper h){
    var f=fixture(h);var p=f.player("people_night",P);var b=f.base(P);var l=f.level(P);
    walkIn(h,f,p)
        .thenExecute(()->PeopleLights.advance(l,b,PeopleLights.FIRST_NIGHT))
        .thenWaitUntil(()->h.assertTrue(PeopleLights.asleep(p),"wine; bed; dark"))
        .thenWaitUntil(()->{var k=PeopleLights.kellyActor(l,b);h.assertTrue(!PeopleLights.asleep(p)&&k!=null&&k.phase()==PeopleLights.KELLY_DRAG,"woken to her side empty and the pull from the kitchen");})
        .thenExecute(()->{var k=PeopleLights.kellyActor(l,b);at(f,p,k.getX()-b.getX()+.8,0,k.getZ()-b.getZ(),0,0);})
        .thenWaitUntil(()->h.assertTrue(f.own(p,P).getBoolean("FollowedHer"),"following her is counted"))
        .thenWaitUntil(()->h.assertTrue(PeopleLightsSite.streakStage(l,b,PeopleLightsSite.STREAKS.get(0))>=0,"on the second pass her thighs leave streaks"))
        .thenExecute(()->{var s=PeopleLightsSite.STREAKS.get(0);at(f,p,s.getX()+.5,0,s.getZ()+.5,0,0);p.setShiftKeyDown(true);})
        .thenWaitUntil(()->h.assertTrue(f.own(p,P).getBoolean("RubbedTheBlood")&&PeopleLightsSite.streakStage(l,b,PeopleLightsSite.STREAKS.get(0))==1,"sat by a streak: rubbed larger"))
        .thenExecute(()->{p.setShiftKeyDown(false);p.setHealth(1.5F);var k=PeopleLights.kellyActor(l,b);at(f,p,k.getX()-b.getX(),0,k.getZ()-b.getZ()+1,0,0);
            h.assertTrue(PeopleLights.talk(p,k)&&f.own(p,P).getBoolean("WasBitten")&&p.getHealth()>=1F&&p.isAlive(),"touched, she bites: one heart, never the last one");
            PeopleLights.skip(b,PeopleLights.ROUND_LENGTH);})
        .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.STAN_MORNING,"she pulls herself back into bed; morning"))
        .thenExecute(()->h.assertTrue(PeopleLightsSite.streakStage(l,b,PeopleLightsSite.STREAKS.get(0))==-1&&!f.own(p,P).getBoolean("LayThere"),"the tile is clean; he did not lie there"))
        .thenSucceed();
}
@AfterBatch(batch="people_night") public static void nightDone(ServerLevel l){close();}
```

- [ ] **Step 2: Run the first test to see it fail** (stage never leaves `FIRST_DAY`, or `advance` is undefined for stage 3).

- [ ] **Step 3: Implement stages 3 and 4 and the phone** per Interfaces.

- [ ] **Step 4: Run both tests** → pass.

- [ ] **Step 5: Commit**

```bash
git add src/main/java/io/github/knaitoe/theoldesthouse/labyrinth/PeopleLights.java src/main/java/io/github/knaitoe/theoldesthouse/gametest/PeopleLightsTests.java
git -c user.name=Knaitoe -c user.email=91229993+Knaitoe@users.noreply.github.com commit -m "People Lights: the first day, the first pull, the runner, the night round and the phone"
```

---

### Task 6: Stan's morning, the second day and the last evening (stages 5 to 7)

**Files:**
- Modify: `PeopleLights.java`
- Test: `PeopleLightsTests#theLipHaulsBackAndNeverLetsAReaderOver`

**Interfaces:**
- Consumes: `PeopleLightsChair.sit/stand/push/pushes/haulBack`; the menus `LiteraryChoiceMenu.open(p,title,icons,valid,choose)`; texts.
- Produces:
  - `STAN_MORNING` entry: `clearStreaks`, lights on, Kelly `KELLY_BED` at `BED`, Stan spawned at `PORCH` facing north (`truck(l,b,true)`), a `Goat` (`EntityType.GOAT`) spawned at `DEER_AT` with `setNoAi(true)`, `setSilent(true)`, `setPersistenceRequired`, stored in `e.deer`; `check(l,b,false)` still. `stanMenu` (right-click Stan, Mark only; others `cue("He's talking to Mark.")`): turn 1 icons `2: M_NOT_AWAKE`, `6: M_SLEEPWALKING` (choosing 6 flags `SaidSleepwalking`); then `say Stan S_OFFER`; turn 2 icons `1: M_GENEROUS`, `4: M_BUY_BACK`, `7: M_TAKE_CARE` → `OfferReply` string and Stan's matching reply; turn 3 automatic 40 ticks later: `say Stan S_WHY_CALL`, `say Stan S_PANTYHOSE`, then Kelly `KELLY_CHAIR` at `v(.5,0,-5.5)` facing south (the door opened: `door` block at `FRONT_DOOR` set open), `e.beat=1`. The **kiss**: Mark within 1.5 of Kelly while `e.beat==1` → `CRASH` then `DEER` from `(14,YARD,0)` at volume 1.2, the goat discarded, `note(N_ADVANTAGE)` inside the builder's foot-on-the-chair sentence, Kelly moved to `v(.5,0,-7.5)`, Stan `follow` to `v(.5,0,-6.5)` and `discard`, `truck(l,b,false)`, `e.beat=2`. Timeout `BEAT` on the porch: Stan says the three turns himself with Mark's lines unspoken (no flags) and the kiss beat runs when Mark comes in. **Breakfast** (`e.beat==2`): Kelly to `KELLY_PLACE` as `KELLY_CHAIR`, `say Kelly K_FATHER`; `kellyMenu` icons `2: M_LIE`, `6: M_TRUTH` → `LiedAtBreakfast` or `say Kelly K_OUR_HOUSE` then 200 ticks later `say Kelly K_HAPPY_BIRTHDAY`; either way `check(l,b,true)` (the source appears) and `next(SECOND_DAY)` 300 ticks later; a bitten Mark gets `note` on the gauze and her eyes (builder's). Timeout `BEAT`: `next(SECOND_DAY)` with neither flag.
  - `SECOND_DAY` entry: `note(N_HIP)`; while Mark stands still for 40 ticks anywhere, `cue("... thump. ... thump.")` every 30 ticks on the action bar (the heartbeat) until he moves. **The chair**: `CHAIR` block at `SPARE_CHAIR` clicked by any reader in stages 6 or 7 → `PeopleLightsChair.sit(p,b,SPARE_CHAIR,SOUTH)`, the sitter flagged `SatInHerChair` if Mark, `cue(C_FORWARD_BACK)`, `note` the fortune trashcan and the tax return (builder's two sentences) to Mark. **The lip**: while a reader rides the chair at `atLip(rel)` facing south (yaw within 45 of 180), a right-click on the chair entity (`PlayerInteractEvent.EntityInteract` subscribed in `PeopleLights`, or the entity's `interact`) → `chair.push(.3)`; at `pushes()==1` `note(N_MISJUDGE)` with the builder's deal sentence before it (Mark only); at `pushes()>LIP_PUSHES` → `chair.haulBack()`, `LATCH`-free: play `SoundEvents.LADDER_STEP` at `(6,STUDY,-21)` three times 10 ticks apart, `p.addEffect(new MobEffectInstance(MobEffects.CONFUSION,NAUSEA,0,false,false))`, Mark flagged `RockedAtTheLip` and `PushedPast` (a companion rider: nothing counted, same haul back). Any rocking (`pushes()>=1`) flags Mark `RockedAtTheLip`. While a rider is at the lip, the other stands behind the chair: `LIKENESS` at the chair's position plus one block north, hidden from Mark (Task 9's `hide`), visible to companions, discarded on the haul back or when the rider leaves the lip. **Late lunch** at `since>=BEAT*2` or after a haul back plus 200 ticks: `say Kelly K_ONE_MORE`, `say Mark M_LOVE`, `say Kelly K_ATHLETIC`, `next(LAST_EVENING)`; a rider is stood up first (`stand`).
  - `LAST_EVENING` entry: lights on, Kelly `KELLY_CHAIR` at `SOFA` as in stage 3, cues for maintenance: each of `MAINTENANCE` cells right-clicked by any reader → `flag("DidTheMaintenance")` for every reader inside, a one-line `cue` each (the hinge screws, the sump float, the flange), play `SoundEvents.IRON_TRAPDOOR_CLOSE` at `.4F`. **The couch**: `SOFA` or `SOFA_B` clicked by Mark → `cue("You sit by her. The show is on.")`, `e.beat=1`; every 400 ticks Kelly wheels to the kitchen and back (`follow`) and the TV block `(2,0,-8)` is set unlit while she is away, lit when back. **Looked up**: while `e.beat==1` and Mark is on the couch (`within 1.5 of SOFA`) and his view vector toward `LIKENESS_AT` plus `(0,1.6,0)` dots above `.9`: spawn `LIKENESS` at `LIKENESS_AT`, shown to Mark too for `LOOKED_UP_SHOWN` ticks, then discarded; `flag("LookedUp")`; once. **Bedtime** at `since>=BEAT*2` or 400 ticks after `LookedUp`: `say Kelly K_WHATS_WITH_YOU`; `kellyMenu` icons `2: M_YOU`, `6: M_UPSTAIRS` (6 gets `say Kelly K_DIFFERENT`), then `say Kelly K_DONT_SELL`, `say Mark M_I_KNOW`, `say Kelly K_SCARED`, `next(LAST_NIGHT)`; timeout `BEAT`: the same three lines, no menu.

- [ ] **Step 1: Write the failing test**

```java
@GameTest(template="empty",batch="people_lip",timeoutTicks=6000)
public static void theLipHaulsBackAndNeverLetsAReaderOver(GameTestHelper h){
    var f=fixture(h);var p=f.player("people_lip",P);var b=f.base(P);var l=f.level(P);
    walkIn(h,f,p)
        .thenExecute(()->PeopleLights.advance(l,b,PeopleLights.STAN_MORNING))
        .thenWaitUntil(()->h.assertTrue(PeopleLights.stanActor(l,b)!=null&&l.getBlockState(b.offset(PeopleLightsSite.CAR_AT)).is(Blocks.BROWN_CONCRETE),"Stan on the porch, his truck on the drive"))
        .thenExecute(()->{at(f,p,.5,0,-1.5,0,0);h.assertTrue(PeopleLights.talk(p,PeopleLights.stanActor(l,b)),"the porch");choose(h,p,6,"Sleepwalking");h.assertTrue(f.own(p,P).getBoolean("SaidSleepwalking"),"he can say the word");
            choose(h,p,4,"buy her back");h.assertTrue("buy_her_back".equals(f.own(p,P).getString("OfferReply")),"his reply to the offer is recorded");})
        .thenWaitUntil(()->{var k=PeopleLights.kellyActor(l,b);h.assertTrue(k!=null&&k.phase()==PeopleLights.KELLY_CHAIR&&k.position().subtract(b.getX(),b.getY(),b.getZ()).z>-6.5,"Kelly at the open door");})
        .thenExecute(()->{var k=PeopleLights.kellyActor(l,b);at(f,p,k.getX()-b.getX(),0,k.getZ()-b.getZ()+1,0,0);})
        .thenWaitUntil(()->h.assertTrue(PeopleLights.stanActor(l,b)==null&&!PeopleLightsSite.checkThere(l,b),"the deer is hit; Stan waves him in and goes"))
        .thenExecute(()->{at(f,p,3.5,0,-14.5,0,0);PeopleLights.talk(p,PeopleLights.kellyActor(l,b));choose(h,p,2,"the lie");h.assertTrue(f.own(p,P).getBoolean("LiedAtBreakfast")&&PeopleLightsSite.checkThere(l,b),"the lie, and Stan's check on the table");})
        .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.SECOND_DAY,"the second day"))
        .thenExecute(()->{at(f,p,-3.5,PeopleLightsSite.STUDY,-13.5,180,0);h.assertTrue(click(f,p,PeopleLightsSite.SPARE_CHAIR)&&p.getVehicle() instanceof PeopleLightsChair&&f.own(p,P).getBoolean("SatInHerChair"),"in her chair");
            var chair=(PeopleLightsChair)p.getVehicle();for(int i=0;i<2;i++)PeopleLights.rock(p,chair);h.assertTrue(f.own(p,P).getBoolean("RockedAtTheLip")&&!f.own(p,P).getBoolean("PushedPast"),"rocking is counted; not yet over");
            float y=(float)chair.getY();for(int i=0;i<3;i++)PeopleLights.rock(p,chair);
            h.assertTrue(f.own(p,P).getBoolean("PushedPast")&&chair.pushes()==0&&chair.getY()>=y-.01&&chair.position().subtract(b.getX(),b.getY(),b.getZ()).z<-11.6&&p.hasEffect(MobEffects.CONFUSION),"the push that would go over is hauled back; he throws up");
            PeopleLights.skip(b,PeopleLights.BEAT*2);})
        .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.LAST_EVENING&&p.getVehicle()==null,"late lunch: just one more night; out of the chair"))
        .thenExecute(()->{h.assertTrue(click(f,p,PeopleLightsSite.MAINTENANCE.get(0))&&f.own(p,P).getBoolean("DidTheMaintenance"),"the hinge screws");at(f,p,5.5,0,-8.5,0,0);click(f,p,PeopleLightsSite.SOFA);
            p.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES,Vec3.atBottomCenterOf(b.offset(PeopleLightsSite.LIKENESS_AT)).add(0,1.6,0));})
        .thenWaitUntil(()->h.assertTrue(f.own(p,P).getBoolean("LookedUp"),"up at the loft rail: the other, for one second"))
        .thenExecute(()->PeopleLights.skip(b,PeopleLights.BEAT*2))
        .thenWaitUntil(()->h.assertTrue(p.containerMenu instanceof LiteraryChoiceMenu||PeopleLights.stage(b)==PeopleLights.LAST_NIGHT,"bedtime"))
        .thenExecute(()->{if(p.containerMenu instanceof LiteraryChoiceMenu)choose(h,p,2,"You.");})
        .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.LAST_NIGHT,"the last night"))
        .thenSucceed();
}
@AfterBatch(batch="people_lip") public static void lipDone(ServerLevel l){close();}
```

`PeopleLights.rock(ServerPlayer p,PeopleLightsChair chair)` is the method the entity-interact handler calls; it is `public static` so the test can call it directly.

- [ ] **Step 2: Run to see it fail** (stage 5 entry is a stub).

- [ ] **Step 3: Implement stages 5 to 7** per Interfaces.

- [ ] **Step 4: Run the test** → passes.

- [ ] **Step 5: Commit**

```bash
git add src/main/java/io/github/knaitoe/theoldesthouse/labyrinth/PeopleLights.java src/main/java/io/github/knaitoe/theoldesthouse/gametest/PeopleLightsTests.java
git -c user.name=Knaitoe -c user.email=91229993+Knaitoe@users.noreply.github.com commit -m "People Lights: Stan on the porch, the deer, breakfast, the chair at the lip, the last evening"
```

---

### Task 7: The last night, the morning in the bed, and the sold morning (stages 8 to 10)

**Files:**
- Modify: `PeopleLights.java`
- Test: `PeopleLightsTests#stayedEndsInACrawlAndTheWindowOpens`, `PeopleLightsTests#thePhoneSellsFromTheFirstMorningAndNotAfterLyingDown`

**Interfaces:**
- Consumes: `EndingKeepsakePayload.CRAWL`, `HousePackets.send`, `Pose.SWIMMING`; Task 5's `phone` and `startSold`.
- Produces:
  - `LAST_NIGHT` entry: lights off, every reader inside teleported into the bedroom (`v(-4.5,0,-21.5)` spread), bedroom door open, Kelly `KELLY_BED` at `BED`, `e.lainDown=true` (the phone is now dead: `phone` checks `e.stage<=LAST_EVENING`). At `since==DOOR_CUE_AFTER`: `note` the change of mind about the one-more-night charade (builder's sentence), `cue(C_THE_DOOR)` to Mark. **Drops**: while `e.beat==0` and any reader is within 2 of `BEDROOM_DOOR`: `DROPS` from `(0,0,-8)` every 60 ticks, `GIGGLE` from `LIKENESS_AT` every 90, the tea and lemonade narration once (builder's), `cue(C_CATCH_ONE)`. **The drop**: a right-click by Mark on any block while within 2 of `BEDROOM_DOOR` and facing south (yaw within 60 of 180) and `e.beat==0` → `note(N_TASTE)`, `flag("LickedTheDrop")`, once. **The door**: `BEDROOM_DOOR` (either half) clicked by any reader in this stage → door set shut (`DoorBlock.setOpen(null,l,s,at,false)`), `LATCH` sound, `e.doorShut=true`, `e.beat=1`, the strip-of-light narration (builder's), then Mark is walked backward: for `BACKWARD_WALK` ticks the server moves Mark linearly from his position to `v(-4.5,0,-21.5)` with `p.lookAt(EYES, door center)` each tick (a `BACKWARD` map of start position and tick). On arrival: `note(N_MARBLE)` with the builder's shadow sentence before it, `SQUIRREL` from `(0,0,-19)` once, then `sleepAll(l,e,v(-4.5,0,-21.5),DARK*2,()->{})` with `note(N_DREAM)` at the dark; wake → `next(LAST_MORNING)`. Timeout `BEAT` with the door still open: the door shuts itself ("The door swung shut on its own weight." builder's) and the same walk and sleep follow.
  - `LAST_MORNING` entry: `p.lookAt(EYES, Kelly's eye position)` for Mark once; `note` the hickey, her pupils, the string of wet shadow (builder's two sentences); `crawl(mark)`: `setForcedPose(Pose.SWIMMING)`, `refreshDimensions`, `CRAWLERS.add(uuid)`, `HousePackets.send(p,new EndingKeepsakePayload(EndingKeepsakePayload.CRAWL,1_000_000))`; `note(N_DRAWN)` with the builder's legs sentence before it; Kelly's foot: `note("Beside me her left foot curled against the pillow.")`. Then `N_CLOSING` one line every `CLOSING_GAP` ticks to every reader inside. After the last line: `window(l,b,true)`, `cue(C_WINDOW)` to Mark, `readyAll(l,e,"stayed")` (every reader inside: `Ready`, `Outcome`, `Beat`, `complete`), `next(OVER)`. The crawl persists: `uncrawl(p)` (`setForcedPose(null)`, `refreshDimensions`, send `CRAWL` with value 1) runs when the reader is no longer inside the place (`inside` false in the tick), on logout, on `clearAll`. Companions keep their legs.
  - `SOLD_MORNING` (entered by `startSold`): if readers are asleep they are woken; `sleepAll(l,e,v(-4.5,0,-21.5),DARK,()->{lights(l,b,true);clearStreaks;truck(l,b,true);})`; at wake Kelly `KELLY_CHAIR` at `SIDE_DOOR` facing east, Stan spawned at `APRON` facing north, `note(N_NOT_COUNTRY)`; Kelly `follow`s `TO_GARAGE` then `GARAGE_OUT` then `APRON` at `.11` with `wheelSound`, Stan ahead of her by a block; when she reaches `APRON`: `note(N_SOLD_LAST)`, `readyAll(l,e,"sold")`, `next(OVER)`. Legs intact.
  - `OVER`: nothing ticks except the reset when empty.
  - `readyAll(l,e,outcome)`: as in 0.4.253 (`Ready`, `Outcome`, `Beat=Visit`, `complete`), plus `Role` written if missing (`companion`).

- [ ] **Step 1: Write the failing tests**

```java
@GameTest(template="empty",batch="people_stayed",timeoutTicks=6000)
public static void stayedEndsInACrawlAndTheWindowOpens(GameTestHelper h){
    var f=fixture(h);var p=f.player("people_stayed",P);var b=f.base(P);var l=f.level(P);
    walkIn(h,f,p)
        .thenExecute(()->PeopleLights.advance(l,b,PeopleLights.LAST_NIGHT))
        .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.LAST_NIGHT&&p.position().subtract(b.getX(),b.getY(),b.getZ()).z<-20,"lain down in the bedroom"))
        .thenExecute(()->{h.assertTrue(click(f,p,PeopleLightsSite.PHONE_AT)&&PeopleLights.stage(b)==PeopleLights.LAST_NIGHT,"the phone is dead once he has lain down");
            PeopleLights.skip(b,PeopleLights.DOOR_CUE_AFTER);at(f,p,-.5,0,-19.5,180,0);})
        .thenIdle(70)
        .thenExecute(()->{h.assertTrue(click(f,p,new BlockPos(-1,0,-18))&&f.own(p,P).getBoolean("LickedTheDrop"),"a drop caught and licked");
            h.assertTrue(click(f,p,PeopleLightsSite.BEDROOM_DOOR)&&!l.getBlockState(b.offset(PeopleLightsSite.BEDROOM_DOOR)).getValue(DoorBlock.OPEN),"the door shut and locked");})
        .thenWaitUntil(()->h.assertTrue(PeopleLights.asleep(p),"walked backward to the bed, and the dream"))
        .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.LAST_MORNING&&PeopleLights.crawling(p)&&p.getForcedPose()==Pose.SWIMMING,"the morning in the bed: his legs are gone"))
        .thenWaitUntil(()->h.assertTrue(f.own(p,P).getBoolean("Completed")&&"stayed".equals(f.own(p,P).getString("Outcome"))&&PeopleLightsSite.windowOpen(l,b),"of course; the window opened onto the yard"))
        .thenExecute(()->{h.assertTrue(PeopleLights.crawling(p)&&f.data().isCompleted(P.id()),"still on his hands inside the house");f.leave(p);})
        .thenIdle(5)
        .thenExecute(()->h.assertTrue(!PeopleLights.crawling(p)&&p.getForcedPose()==null,"out of the house, on his feet again"))
        .thenSucceed();
}
@AfterBatch(batch="people_stayed") public static void stayedDone(ServerLevel l){close();}

@GameTest(template="empty",batch="people_sold",timeoutTicks=6000)
public static void thePhoneSellsFromTheFirstMorningAndNotAfterLyingDown(GameTestHelper h){
    var f=fixture(h);var p=f.player("people_sold",P);var q=f.player("people_sold_friend",P);var b=f.base(P);var l=f.level(P);
    walkIn(h,f,p,q)
        .thenExecute(()->{PeopleLights.advance(l,b,PeopleLights.MORNING_AFTER);at(f,p,3.5,0,-14.5,0,0);h.assertTrue(click(f,p,PeopleLightsSite.PHONE_AT)&&PeopleLights.stage(b)==PeopleLights.MORNING_AFTER,"no phone before the finished house");
            PeopleLights.advance(l,b,PeopleLights.FIRST_DAY);})
        .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.FIRST_DAY&&!PeopleLights.asleep(p),"the first finished morning"))
        .thenExecute(()->{at(f,q,3.5,0,-13.5,0,0);h.assertTrue(click(f,q,PeopleLightsSite.PHONE_AT)&&PeopleLights.stage(b)==PeopleLights.FIRST_DAY,"a companion cannot sell");
            at(f,p,3.5,0,-14.5,0,0);h.assertTrue(click(f,p,PeopleLightsSite.PHONE_AT)&&PeopleLights.stage(b)==PeopleLights.SOLD_MORNING&&f.own(p,P).getBoolean("SoldBeforeTheOffer")&&f.own(p,P).getBoolean("SoldBeforeThePull"),"Mark rings Stan before the offer, before the pull");})
        .thenWaitUntil(()->h.assertTrue(f.own(p,P).getBoolean("Completed")&&f.own(q,P).getBoolean("Completed")&&"sold".equals(f.own(p,P).getString("Outcome"))&&"sold".equals(f.own(q,P).getString("Outcome")),"the three leave by the garage; both readers resolved"))
        .thenExecute(()->{h.assertTrue(!PeopleLights.crawling(p)&&p.getForcedPose()==null,"legs intact");
            var mine=book(p,"I sold before I'd heard anything");h.assertTrue(mine.contains("I don't know what I was afraid of")&&mine.contains("Her foot never curled"),"Mark's account of selling early: "+mine);
            var theirs=book(q,"I was in the house with him");h.assertTrue(!theirs.isEmpty()&&!theirs.contains("I sold"),"the companion's account is the companion's: "+theirs);})
        .thenSucceed();
}
@AfterBatch(batch="people_sold") public static void soldDone(ServerLevel l){close();}
```

The account assertions in the second test need Task 8; write them now and let the test stay red on those lines until Task 8 (run it again at Task 8's end). In this task, run it and confirm the only failing assertion is the account's.

- [ ] **Step 2: Run the first test to see it fail** (stage 8 entry is a stub).

- [ ] **Step 3: Implement stages 8 to 10, the crawl and its release** per Interfaces.

- [ ] **Step 4: Run both tests**: the first passes; the second fails only at "Mark's account of selling early".

- [ ] **Step 5: Commit**

```bash
git add src/main/java/io/github/knaitoe/theoldesthouse/labyrinth/PeopleLights.java src/main/java/io/github/knaitoe/theoldesthouse/gametest/PeopleLightsTests.java
git -c user.name=Knaitoe -c user.email=91229993+Knaitoe@users.noreply.github.com commit -m "People Lights: the last night, the drop, the door, the morning in the bed, and the sold morning"
```

---

### Task 8: The account, the Witness line, the advancement and the other lines

**Files:**
- Modify: `PeopleLightsTexts.java` (`afterwards`, `account`, `witness`, `ended`)
- Modify: `src/main/java/io/github/knaitoe/theoldesthouse/labyrinth/WitnessAccount.java` (the `PEOPLE_LIGHTS` Story row; the witness clause beside `story==Story.HOTEL?HotelTexts.witness(...)`)
- Modify: `src/main/java/io/github/knaitoe/theoldesthouse/labyrinth/CoopAccounts.java` line 116, `src/main/java/io/github/knaitoe/theoldesthouse/labyrinth/MiniatureNotes.java` line 193
- Generated: `src/main/resources/assets/the_oldest_house/lang/en_us.json` and the advancement json, by `python3 tools/generate_advancements.py`
- Test: `PeopleLightsTests#thePhoneSellsFromTheFirstMorningAndNotAfterLyingDown` (its account lines), `PeopleLightsTests#stayedEndsInACrawlAndTheWindowOpens` extended with one account assertion, and the generator's `--check`.

**Interfaces:**
- Produces: `PeopleLightsTexts.afterwards(String reader,CompoundTag own)`: for `Role=mark`: opens with `N_FAULT`; then one sentence per flag in story order, "never" where the spec needs it: `GotUpAfter` ("I lay there N seconds before I got up." or "I never got up until Stan was already on the floor with her." when it equals `STAN_COMES/20`), `DroppedStraws`, `SetTheBucket` ("I set a chicken bucket as a railing."), `WentOverTheEdge`, `LookedOverTheRail`, `SawFromTheRail`/`WentDownForTheFirstPull` (else "I stayed at the desk."), `RolledTheRunner` (else "I left the runner down."), `CameWhenCalled`, `LayThere`/`FollowedHer`, `RubbedTheBlood`, `WasBitten`, `SaidSleepwalking` (else "I couldn't say the word."), `OfferReply` (quotes Mark's line), `LiedAtBreakfast` (else "I told her the truth, and she said happy birthday."), `SatInHerChair` (else "I never sat in her chair."), `RockedAtTheLip`, `PushedPast`, `DidTheMaintenance`, `LookedUp`, `LickedTheDrop`; then by `Outcome`: `sold` → `SoldBeforeThePull` ? "I sold before I'd heard anything. I don't know what I was afraid of." : "The second time I heard her I got up, and in the morning I picked up the phone.", then `N_NOT_COUNTRY` and `N_SOLD_LAST`; `stayed` → the full confession's close: `N_CLOSING` joined with spaces. For a reader who did everything a husband does and sold (`WentDownForTheFirstPull && FollowedHer && !LiedAtBreakfast && sold`) the closing sentence is "I did everything a husband does. I still don't have a lighter in my car." For `Role=companion`: "I was in the house with him." then `SawTheOther` ? "She stood behind his chair the whole time he rocked it. I said so. He didn't turn round." : "I never saw what he was listening to.", then the outcome sentence ("He sold." / "He stayed. His legs went in the night, and I took the stairs.").
- Produces: `account(reader,own)` pages the text as before and ends with the attribution page `After "After the People Lights Have Gone Off," by Stephen Graham Jones.`; `witness(outcome)` returns the spec's two pool lines; `ended(outcome)` as in Task 4.
- Produces: `WitnessAccount.Story.PEOPLE_LIGHTS("people_lights","After the people lights","understanding","I was Mark. I slept through it. Then the house asked me what I'd do about the sound downstairs, every night, and I answered it.")` (the first sentence becomes the advancement description); the clause `story==Story.PEOPLE_LIGHTS?PeopleLightsTexts.witness(stories.getString(story.id)):` inserted before `story==Story.HOTEL?...`.
- Produces: `CoopAccounts` line: `together(PEOPLE_LIGHTS,with("%s {was} in the house with me those nights. They saw her standing behind the chair. I didn't turn round."));`; `MiniatureNotes` line: `"A doll's house three storeys high and one room wide, a tiny bucket at the top rail, and a pinhead figure on the sawdust below."`.

- [ ] **Step 1: Extend the stayed test with the account assertion** (add before `f.leave(p)`): `var text=book(p,"It's my fault");h.assertTrue(text.contains("I never sat in her chair")&&text.contains("love really can last forever")&&!text.contains("I sold"),"the confession, from the flags: "+text);`

- [ ] **Step 2: Run the sold test to see the account assertion fail**, and the stayed test to see its new line fail.

- [ ] **Step 3: Implement the texts, the Story row, the witness clause, the two lines; run the generator**

Run: `python3 tools/generate_advancements.py && python3 tools/generate_advancements.py --check && grep -n "account.people_lights" src/main/resources/assets/the_oldest_house/lang/en_us.json`
Expected: the check passes; the description line reads `"I was Mark. I slept through it."`.

- [ ] **Step 4: Run both tests** → pass.

- [ ] **Step 5: Commit**

```bash
git add src/main/java/io/github/knaitoe/theoldesthouse/labyrinth/PeopleLightsTexts.java src/main/java/io/github/knaitoe/theoldesthouse/labyrinth/WitnessAccount.java src/main/java/io/github/knaitoe/theoldesthouse/labyrinth/CoopAccounts.java src/main/java/io/github/knaitoe/theoldesthouse/labyrinth/MiniatureNotes.java src/main/java/io/github/knaitoe/theoldesthouse/gametest/PeopleLightsTests.java src/main/resources/assets/the_oldest_house/lang/en_us.json src/main/resources/data
git -c user.name=Knaitoe -c user.email=91229993+Knaitoe@users.noreply.github.com commit -m "People Lights: the account from the flags, the Witness line, the advancement reworded"
```

---

### Task 9: More than one reader

**Files:**
- Modify: `PeopleLights.java`
- Test: `PeopleLightsTests#twoReadersTheSecondSeesTheOtherAndIsNotAddressed`, `PeopleLightsTests#markPassesToTheNextReaderAndTheEveningResetsEmpty`

**Interfaces:**
- Consumes: `ClientboundRemoveEntitiesPacket` as `HouseRemembers` line 189 uses it.
- Produces: `static void hide(ServerPlayer from,LiteraryActor other)`: sends `new ClientboundRemoveEntitiesPacket(other.getId())` to `from`; called the tick the other is spawned and every 10 ticks while she stands, for Mark only, except during `LookedUp`'s `LOOKED_UP_SHOWN` ticks. `public static boolean seesTheOther(ServerPlayer p)` for tests: true when the other is alive in `p`'s house and `p` is not Mark (or the shown window is open). Every companion within 24 blocks with line of sight to the other while she stands is flagged `SawTheOther` once.
- Produces: Mark passing: in `tick`, if `e.mark` is set and that player is not among `readers(l,b)` for 100 consecutive ticks (left the house or the server), `e.mark` becomes the first reader inside (by join order: the `Evening` keeps a `List<UUID> order` of readers as they first came inside), that reader's `Role` set to `mark` (the old Mark's record keeps `mark` and its flags); a `cue("You're Mark now.")` is not sent: the house does not announce it; Kelly and Stan simply address the new Mark.
- Produces: menus (porch, breakfast, bedtime, phone) open only for Mark; a companion gets `cue("He's talking to Mark.")` for Stan or Kelly and `C_HIS_PHONE` for the phone. Physical acts (cups, bucket, runner, maintenance, the chair, the door, touching her) are anyone's, as Tasks 4 to 7 already allow.
- Produces: the empty reset: `EMPTY_RESET` ticks with no reader inside → `clearActors`, `discard` the deer and any `PeopleLightsChair` in the lot, `PeopleLightsSite.reset`, the Evening removed; this exists from Task 4 (keep it) and is pinned here.

- [ ] **Step 1: Write the failing tests**

```java
@GameTest(template="empty",batch="people_two",timeoutTicks=6000)
public static void twoReadersTheSecondSeesTheOtherAndIsNotAddressed(GameTestHelper h){
    var f=fixture(h);var p=f.player("people_two_mark",P);var q=f.player("people_two_friend",P);var b=f.base(P);var l=f.level(P);
    walkIn(h,f,p,q)
        .thenExecute(()->{h.assertTrue("companion".equals(f.own(q,P).getString("Role")),"the second one in is a companion");PeopleLights.advance(l,b,PeopleLights.SECOND_DAY);})
        .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.SECOND_DAY&&!PeopleLights.asleep(p)&&!PeopleLights.asleep(q),"the second day, both awake"))
        .thenExecute(()->{at(f,q,2.5,PeopleLightsSite.STUDY,-15.5,0,0);at(f,p,-3.5,PeopleLightsSite.STUDY,-13.5,180,0);h.assertTrue(click(f,p,PeopleLightsSite.SPARE_CHAIR),"Mark in the chair");var chair=(PeopleLightsChair)p.getVehicle();PeopleLights.rock(p,chair);})
        .thenWaitUntil(()->h.assertTrue(PeopleLights.likenessActor(l,b)!=null&&PeopleLights.seesTheOther(q)&&!PeopleLights.seesTheOther(p)&&f.own(q,P).getBoolean("SawTheOther"),"the other behind his chair: plain to the companion, not to Mark"))
        .thenExecute(()->{at(f,q,3.5,0,-14.5,0,0);h.assertTrue(click(f,q,PeopleLightsSite.PHONE_AT)&&PeopleLights.stage(b)==PeopleLights.SECOND_DAY,"the phone is his");
            var k=PeopleLights.kellyActor(l,b);h.assertTrue(PeopleLights.talk(q,k)&&!(q.containerMenu instanceof LiteraryChoiceMenu),"Kelly's menus are Mark's");})
        .thenSucceed();
}
@AfterBatch(batch="people_two") public static void twoDone(ServerLevel l){close();}

@GameTest(template="empty",batch="people_pass",timeoutTicks=4000)
public static void markPassesToTheNextReaderAndTheEveningResetsEmpty(GameTestHelper h){
    var f=fixture(h);var p=f.player("people_pass_mark",P);var q=f.player("people_pass_next",P);var b=f.base(P);var l=f.level(P);
    walkIn(h,f,p,q)
        .thenExecute(()->{PeopleLights.advance(l,b,PeopleLights.FIRST_DAY);})
        .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==PeopleLights.FIRST_DAY&&!PeopleLights.asleep(q),"the first day"))
        .thenExecute(()->f.leave(p))
        .thenWaitUntil(()->h.assertTrue(q.getUUID().equals(PeopleLights.mark(b))&&"mark".equals(f.own(q,P).getString("Role"))&&"mark".equals(f.own(p,P).getString("Role")),"Mark left; the next reader is Mark; the first keeps their record"))
        .thenExecute(()->f.leave(q))
        .thenWaitUntil(()->h.assertTrue(PeopleLights.stage(b)==-1&&PeopleLights.kellyActor(l,b)==null&&l.getBlockState(b.offset(0,-1,-8)).is(PeopleLightsRegistry.material("tile_large"))&&PeopleLightsSite.runnerLaid(l,b),"empty five seconds: the evening is gone and the house stands finished and whole"))
        .thenSucceed();
}
@AfterBatch(batch="people_pass") public static void passDone(ServerLevel l){close();}
```

- [ ] **Step 2: Run the first test to see it fail** (`seesTheOther` undefined, or the companion opens a menu).

- [ ] **Step 3: Implement hiding, Mark passing, the menu guards** per Interfaces.

- [ ] **Step 4: Run both tests** → pass.

- [ ] **Step 5: Commit**

```bash
git add src/main/java/io/github/knaitoe/theoldesthouse/labyrinth/PeopleLights.java src/main/java/io/github/knaitoe/theoldesthouse/gametest/PeopleLightsTests.java
git -c user.name=Knaitoe -c user.email=91229993+Knaitoe@users.noreply.github.com commit -m "People Lights: readers together share one Mark, and the others see what he cannot"
```

---

### Task 10: Docs, the whole set of tests, push

**Files:**
- Create: `docs/PEOPLE_LIGHTS_0_4_817.md`
- Modify: `docs/PEOPLE_LIGHTS_0_4_253.md` (one line under the title: "Superseded in 0.4.817 by the rework in docs/PEOPLE_LIGHTS_0_4_817.md, where the reader is Mark. Kept as the record of the first build."), `docs/DESIGN_DOCUMENT.md` (one entry in the dated list beside the 0.4.816 line), `docs/VIGNETTE_RELEASE_CHECKLIST.md` (one entry beside the 0.4.816 line, written as that file's entries are: a dated candidate line with the questions a playtester answers)
- Test: every `PeopleLightsTests` method in one selected run, then `ArchitectureTests`' literary house check and the three sweeps for this place.

- [ ] **Step 1: Write `docs/PEOPLE_LIGHTS_0_4_817.md`** in the mod's docs voice (as `docs/OFF_SEASON_0_4_814.md` is written): what it is, the house in its two states, the people, the days and nights stage by stage with what is counted, the two endings, more than one reader, the account and the Witness, the content note, the tests, and the code map. It names the design doc and says the deer is a vanilla goat standing still among the spruce.

- [ ] **Step 2: Run every People Lights test in one selected run**

Run: the test command with `-PgameTestMethods=PeopleLightsTests#theHouseStandsFinishedAndCanBeUnfinishedAndFinishedAgain,PeopleLightsTests#theSpareChairRollsWhereItsRiderWalksAndNeverOffTheStudy,PeopleLightsTests#thePrologueCountsTheSecondsToTheStair,PeopleLightsTests#theFirstPullIsHeardAtTheDeskAndTheRecordSaysWhetherMarkWentDown,PeopleLightsTests#theNightRoundBitesAndTheBloodIsGoneByMorning,PeopleLightsTests#theLipHaulsBackAndNeverLetsAReaderOver,PeopleLightsTests#stayedEndsInACrawlAndTheWindowOpens,PeopleLightsTests#thePhoneSellsFromTheFirstMorningAndNotAfterLyingDown,PeopleLightsTests#twoReadersTheSecondSeesTheOtherAndIsNotAddressed,PeopleLightsTests#markPassesToTheNextReaderAndTheEveningResetsEmpty`
Expected: all ten pass, none failed.

- [ ] **Step 3: Run the neighbors that touch this place**

Run: the test command with `-PgameTestMethods=CastConductTests#peopleLights,TogetherConductTests#peopleLights,GroupSweepTests#peopleLights,ArchitectureTests#<the method containing line 509; find it with grep -n "public static void" above that line>`
Expected: all pass.

- [ ] **Step 4: Run the three tools' checks once more** → all `OK`.

- [ ] **Step 5: Commit and push**

```bash
git add docs/PEOPLE_LIGHTS_0_4_817.md docs/PEOPLE_LIGHTS_0_4_253.md docs/DESIGN_DOCUMENT.md docs/VIGNETTE_RELEASE_CHECKLIST.md
git -c user.name=Knaitoe -c user.email=91229993+Knaitoe@users.noreply.github.com commit -m "After the People Lights Have Gone Off (0.4.817): the reader is Mark"
git push -u origin claude/awesome-euler-cbl1r2
```

Then watch CI on the pushed head (`gh api "repos/Knaitoe/the-oldest-house/commits/<sha>/check-runs?per_page=100"`), rerunning failed jobs once if a job fails on a registry rate limit, and fixing code failures by TDD.

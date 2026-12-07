# Until Evening, the camp, part 2: poses and the scene player (implementation plan)

**Goal:** The camp can be shown doing what later parts decide it does. Each person can be posed eating, shivering, lying across the
chairs, lying dead on the floor, carrying or carried, dragging or dragged, pinning or pinned, striking with a slat, kneeling at a body,
cooking, and lying cut under a coat. A scene player moves two bearers and a body along a way, through a door, and sets the body down
where it then stays. A body can lie in its seat, on the north washroom's floor or in the cut outside. Blood can lie on the tiles. How
each of the six is shows in how they sit: weak, across the chairs; failing, shivering, their breath hanging; at midday, eating what
they were given, the thing in hand.

**Architecture:** Poses are gestures of `LiteraryActor` (synced ints), drawn in `client.LiteraryRenderers` (`CastModel.lowry` and
`CastRenderer.setupRotations`). Where a person is stays a pure function of the saved run (`LowryPeople.spot(State, who)`), widened by how
each is and where each body lies. Scenes are a queue on the saved run (`LowryScenes`), stepped each tick of the waking day; a person in a
scene is left alone by `LowryPeople.ensure`, and a scene nobody sees simply happens. Part 3 decides who is carried where and by whom;
parts 4 and 5 use the strike, pin, kneel and cook poses. Part 2 builds the means, with test hooks to start them.

**Tech Stack:** NeoForge 1.21.1, Java 21, NeoForge gametests (`UntilEvening*Tests`), `tools/draw_lowry_art.py`,
`tools/paint_character_skins.py` (Pillow).

**Spec:** `docs/superpowers/specs/2026-12-07-until-evening-the-camp-design.md` (approved by the owner December 7), "How it would be
built", part 2, with "What the simulation does, and how it is shown" for what each pose is.

## Global Constraints

- Commit only as `git -c user.name=Knaitoe -c user.email=91229993+Knaitoe@users.noreply.github.com commit ...`, with no trailer lines.
- Never name the tools that wrote the code in commits, docs, comments or file names.
- House writing style: American spelling, plain words, they/them for the reader, never say how the reader feels.
- Multiplayer compatible: one camp on the saved run; a scene is seen by every reader who can see it; nothing is kept per reader here.
- People change, move and vanish only while unwatched, except a scene played in view on purpose.
- Every new behavior has a gametest. Drawing (poses, skins, block art) is checked by the asset checks and the release checklist.
- Protocol: `HouseNetwork` `event.registrar("224")` becomes `"225"` (a new `LowryBlock.Kind`, so new block states).
- Version: `mod_version=0.4.789`; the release note is `docs/UNTIL_EVENING_0_4_789.md`.
- One gradle run at a time. Never set "Ready" or call `LiteraryVignettes.ready`.
- Values pinned by this plan: eating lasts `EAT_FOR=100` ticks from the midday meal; a scene's leg is set at its end after
  `LEG_LONGEST=400` ticks; bearers walk at `LowryPeople.PACE`; the carried body is held `BORNE_Y=.72` above the floor, between the
  bearers; the bearers stand 1.7 blocks apart; blood dries at the next dawn.

## Review Focus

1. **A scene in view when the night comes, or when everyone logs out.** Expected: its outcome happens at once (the body where it was
   going, the bearers in their seats), never a body left floating between two places. Tests in Task 4 (`theNightFinishesAScene`,
   `aForgottenCopyFinishesItsScene`).
2. **Two scenes asking for one person.** Expected: the later waits until the earlier is done; nobody is in two places. Test in Task 4
   (`twoScenesNeverShareAPerson`).
3. **A bearer or the body not loaded, or stuck on a chair.** Expected: the leg is set at its end after `LEG_LONGEST`, and the scene goes
   on. Test in Task 4 (`aStuckLegIsSetAtItsEnd`).
4. **More bodies than the washroom's floor has places.** Expected: each still has a place (they lie close, along the walls), and none
   lies in a wall. Test in Task 3 (`theWashroomHoldsEveryBody`).
5. **A reader standing where a body is set down, or in the doorway.** Expected: the body is set down anyway and the door shuts only when
   the doorway is clear. Test in Task 4 (`theDoorWaitsForTheDoorway`).

## Calls this plan makes

1. **The north washroom** is the one at z -165 to -162 (`LowrySite.WASHROOMS.get(1)`), the further from the front.
2. **A body set down in the cut** lies along it, a few steps out from the front leaf, and stays there. It can be seen by a reader who
   walks out.
3. **A cut body** is the person's thin sheet with a coat laid over them to the chin and blood at the coat's edges (`_cut` sheets for the
   six). Who it is stays plain from the face.
4. **The slat** (`lowry_slat`), a chair's slat, is added now as the thing held to strike with. It burns as one thing in a bin.
5. **A scene in progress is not saved beat by beat.** A copy forgotten mid-scene comes back with the scene done.
6. **Eating is shown, not timed by the item.** At the midday meal each of the six who had something in their lap holds a packet of
   crackers (Daniel a candy bar) to their mouth for `EAT_FOR` ticks.

---

### Task 1: The poses, the slat and the cut sheets

**Files:**
- Modify: `labyrinth/LowryPeople.java` (gesture constants; `dressed(int phase,int gesture,int marks)`; `held(int who,int gesture)`)
- Modify: `client/LiteraryRenderers.java` (`CastModel.lowry` cases; `CastRenderer.setupRotations` for the lying and borne poses; the
  texture call passes the gesture)
- Modify: `labyrinth/LowryRegistry.java` (`SLAT`), `labyrinth/LowryFire.java` (the slat burns), `tools/draw_lowry_art.py` (`item_slat`),
  `tools/paint_character_skins.py` (the `_cut` sheets), lang
- Test: `gametest/UntilEveningSceneTests.java` (new class)

**Interfaces:**
- Produces: `LowryPeople.EAT=9, SHIVER=10, ACROSS=11, FLOOR=12, BEAR_HEAD=13, BEAR_FEET=14, BORNE=15, DRAG=16, DRAGGED=17, PIN=18,
  PINNED=19, SLAT=20, KNEEL=21, COOK=22, CUT=23`; `public static boolean lying(int gesture)` (FLOOR, DRAGGED, PINNED, CUT, DOWN);
  `public static ItemStack held(int who,int gesture)` (EAT: crackers, Daniel a candy bar; SLAT: a slat; else empty), set by
  `LowryPeople.place`; `public static @Nullable String dressed(int phase,int gesture,int marks)` (CUT: `skin+"_cut"` for the six);
  `LowryRegistry.SLAT`.

- [ ] **Step 1: Write the failing tests:** `everyPoseIsItsOwn` (the fifteen constants distinct, below 64, none equal to SIT..DEAD;
  `lying` true for exactly FLOOR, DRAGGED, PINNED, CUT, DOWN); `whatIsHeld` (`held(WALT,EAT)` is crackers, `held(DANIEL,EAT)` a candy
  bar, `held(RO,SLAT)` a slat, `held(RO,SIT)` empty); `theCutAreDrawnCut` (`dressed(FIRST+ODILE,CUT,0)` is `lowry_odile_cut`, and the
  texture `textures/entity/literary_lowry_odile_cut.png` is in the jar's resources for each of the six); `aSlatBurns` (burned in the
  camp's bin it adds `HEAT_PER`).
- [ ] **Step 2: Run them to see them fail.**
- [ ] **Step 3: Write it.** Poses (all relative to the model's rest; `seated` as now):
  - EAT: seated, right arm up to the mouth (`xRot -1.9`, `yRot -.35`), head bowed a little, a small chew in the arm.
  - SHIVER: seated, arms crossed over the chest (`xRot -1.2`, `yRot ±.7`), head down, a fast tremor (`sin(age*2.1)*.03`) in body and arms.
  - ACROSS: lying on the side across two seats: setupRotations turns them on their side (`ZP 90`), raised to the seat; knees drawn up.
  - FLOOR: on the back on the floor (`XP -90` as DOWN), arms at the sides, head turned a little.
  - BEAR_HEAD / BEAR_FEET: standing, bent (`body.xRot .35`), both arms down and forward (`xRot -.9`), hands together low.
  - BORNE: setupRotations as FLOOR, lifted; head fallen back, arms hanging (`xRot 0`, `zRot ±.2`).
  - DRAG: bent low (`body.xRot .55`), arms forward and down to the other's wrists. DRAGGED: as FLOOR with the arms up over the head.
  - PIN: kneeling (legs `xRot -1.4`, lowered .5), both arms straight down. PINNED: as FLOOR, arms out, a slow struggle in the arms.
  - SLAT: both hands overhead and down, every 18 ticks (`sin(age*TWO_PI/18)`), the slat in hand.
  - KNEEL: kneeling, the right arm working forward and back, the head bent to the floor.
  - COOK: standing, both arms out at waist height (`xRot -.8`), still.
  - CUT: as FLOOR; drawn from the `_cut` sheet.
  The `_cut` sheets: in `paint_character_skins.py`, after the thin sheets, for each of the six, the `_thin` painting with the body's and
  limbs' front faces under a coat (`#4a4038`, folds `#3a3230`) and `#5a1a18` at its edges; the head left bare.
  The slat: `lowry_slat`, stacks to 16, a pale broken slat with a split end (`item_slat`), named "Slat".
- [ ] **Step 4: Run them and the asset checks** (`python3 tools/paint_character_skins.py --check`, `python3 tools/draw_lowry_art.py
  --check`). Expected: all pass.
- [ ] **Step 5: Commit** `"Until Evening, the camp: the poses, the slat and the cut"`.

### Task 2: How they are, in how they sit; eating at midday

**Files:**
- Modify: `labyrinth/LowryPeople.java` (`State` gains `int how` and `long eating`; `spot` by them), `labyrinth/LowryHours.java`
  (`how(Run)`), `labyrinth/UntilEvening.java` (Run `long ateAt`, `long eating`; `state` passes them; the midday meal records who ate),
  `labyrinth/LiteraryActor.java` (the shivering's breath, client side)
- Test: `gametest/UntilEveningSceneTests.java`

**Interfaces:**
- Consumes: `LowryCamp.state(food,warmth)`; Task 1's gestures.
- Produces: `State(..., int thin, int how, long eating)`: `how` three bits each by who (`LowryCamp.state` of the six living);
  `eating` a mask of the six eating now. In the waiting room by day (not the evening): a living one of the six who is FAILING or DYING
  sits SHIVER; WEAK, ACROSS (the spot turned along the row, at the cell's middle); eating, EAT; else as now. Evening and night: DOZE as
  now, but the failing keep SHIVER. `LowryPeople.EAT_FOR=100`. Run `ateAt` (the game time of the last midday meal) and `eating` (who had
  something to eat), saved as `AteAt` and `Eating`.

- [ ] **Step 1: Write the failing tests:** `theWeakLieAcross` (day 7, Ro's food 5: Ro's spot gesture is ACROSS and his actor, once
  unwatched, is ACROSS); `theFailingShiver` (Mrs. Tran's warmth 2: SHIVER, and still SHIVER in the evening); `theyEatWithItInHand` (day 4,
  shares set out, skip to `EAT_AT`: Daniel is EAT with a candy bar in hand and Walt with crackers; after `EAT_FOR` more, both SIT with
  empty hands); `nobodyEatsWithAnEmptyLap` (Odile, who gave hers away, is not EAT).
- [ ] **Step 2: Run them to see them fail.**
- [ ] **Step 3: Write it.** The breath: on the client, a LiteraryActor of the six in SHIVER puts out one small `CLOUD` puff at the
  mouth every 40 ticks (offset by its id), drifting up slowly.
- [ ] **Step 4: Run them, and the classes that read gestures** (`UntilEveningPeopleTests`, `UntilEveningDaysTests`,
  `UntilEveningCampTests`). Expected: all pass.
- [ ] **Step 5: Commit** `"Until Evening, the camp: how they are, in how they sit"`.

### Task 3: Where a body lies

**Files:**
- Modify: `labyrinth/UntilEvening.java` (Run `int[] lies`, `long cut`; save `Lies`, `Cut`), `labyrinth/LowryPeople.java` (`State` gains
  `long lies` packed and `long cut`; `spot` of the gone), `labyrinth/LowryScenes.java` (new; the places and the test hooks)
- Test: `gametest/UntilEveningSceneTests.java`

**Interfaces:**
- Produces: `LowryScenes.SEAT=0, WASHROOM=1, OUT=2` (where a body lies; by who of the six, `Run.lies`); `public static void
  lay(BlockPos b,int who,int where)` and `public static void cut(BlockPos b,int who)` for tests and later parts; `static Spot
  rest(int where,int slot)`: the washroom's places (four along the floor, lying east to west, then four more close along the walls) and
  the cut's (along it, two blocks apart, from three steps out of the front leaf); a body's slot is its order among the bodies there.
  The gone body's spot: SEAT as now (DEAD in the seat); WASHROOM, its washroom place, FLOOR (CUT if cut); OUT, its place in the cut,
  FLOOR.

- [ ] **Step 1: Write the failing tests:** `aBodyInTheWashroomLiesOnItsFloor` (Odile dead and laid in the washroom: her actor, once
  unwatched, lies FLOOR inside `WASHROOMS.get(1)` and not in her seat); `aBodyOutLiesInTheCut`; `aCutBodyIsDrawnCut` (cut: gesture CUT);
  `theWashroomHoldsEveryBody` (review focus 4: all six laid there have six distinct places, each inside the room's floor and none in a
  wall); `whereTheyLieIsKept` (laid and cut, the copy forgotten and brought back: the same).
- [ ] **Step 2: Run them to see them fail.**
- [ ] **Step 3: Write it.**
- [ ] **Step 4: Run them and `UntilEveningDeathTests`, `UntilEveningCampTests`.** Expected: all pass.
- [ ] **Step 5: Commit** `"Until Evening, the camp: where the bodies lie"`.

### Task 4: The scene player: carrying and dragging

**Files:**
- Modify: `labyrinth/LowryScenes.java`, `labyrinth/UntilEvening.java` (Run `scenes`; `days` ticks them; `night` finishes them;
  `ensure`'s busy; save and restore), `labyrinth/LowrySite.java` (the washroom door, open and shut)
- Test: `gametest/UntilEveningSceneTests.java`

**Interfaces:**
- Consumes: Task 3's `lies` and places; `SceneFootpaths.walk`; `LowrySite.frontLeaves`.
- Produces: `enum LowryScenes.Kind{CARRY,DRAG}`; `public static boolean carry(BlockPos b,int body,int head,int feet,int to)` and
  `public static boolean drag(BlockPos b,int body,int by,int to)` (queue a scene; false if a named person is not of the six, the body is
  not dead, or a bearer is dead); `static boolean busy(Run r,int who)`; `static void tick(ServerLevel l,Run r)`; `static void
  finish(ServerLevel l,Run r)` (every scene's outcome at once); `public static int scenes(BlockPos b)` and `public static int beat(BlockPos
  b)` for tests. The beats of a carry: GATHER (each bearer walks to their end of the body: the head end and the feet end, 1.7 apart along
  the body), LIFT (bearers BEAR_HEAD and BEAR_FEET, the body BORNE at `BORNE_Y`, 20 ticks), CARRY (the head bearer walks the way, the feet
  bearer keeps 1.7 behind, the body between them, turned along them), DOOR (the leaf or the washroom door opened as they reach it), SET
  DOWN (the body to its place; `lies` set), BACK (the bearers walk to their seats, the door shut once the doorway is clear), DONE. A drag
  has one bearer, DRAG, walking backward, the body DRAGGED along the floor behind. A scene starts only when none of its people is in an
  earlier scene; it begins at once if any reader in the copy can see one of its people or its way, and otherwise its outcome simply
  happens. A leg running longer than `LEG_LONGEST` sets them at its end. Scenes are kept as a queue on the run; one in progress on restore
  is finished.

- [ ] **Step 1: Write the failing tests:** `theyCarryABodyToTheWashroom` (watched by a reader at the aisle: Benny and Ro gather at Odile's
  body, lift it, and while carrying the body is between them and raised; it ends on the washroom's floor, FLOOR, `lies` WASHROOM, the
  door shut, Benny and Ro back in their seats); `carriedOutToTheCut` (the leaves open as they reach them and shut after; the body in the
  cut); `unwatchedItSimplyHappens` (no reader can see: done the same tick); `twoScenesNeverShareAPerson` (review focus 2);
  `theNightFinishesAScene` (review focus 1); `aForgottenCopyFinishesItsScene` (review focus 1); `aStuckLegIsSetAtItsEnd` (review focus 3:
  a bearer boxed in by chairs); `theDoorWaitsForTheDoorway` (review focus 5); `aDraggedBodyStaysOnTheFloor`.
- [ ] **Step 2: Run them to see them fail.**
- [ ] **Step 3: Write it.**
- [ ] **Step 4: Run them and every Until Evening class that moves people** (People, Watch, Last, Out, Days). Expected: all pass.
- [ ] **Step 5: Commit** `"Until Evening, the camp: the scene player, carrying and dragging"`.

### Task 5: Blood on the tiles

**Files:**
- Modify: `labyrinth/LowryBlock.java` (`Kind.BLOOD`: two stages, fresh and dried; a sixteenth high; no collision), `labyrinth/LowryScenes.java`
  (`public static void blood(ServerLevel l,BlockPos b,BlockPos at)`; dries at the dawn), `labyrinth/LowryBox.java` or the site's tidy
  (cleared with the copy), `tools/draw_lowry_art.py` (`blood_0`, `blood_1`), `network/HouseNetwork.java` (`"225"`)
- Test: `gametest/UntilEveningSceneTests.java`; `UntilEveningTests.everyFittingHasItsShapeAndLight` gains BLOOD

**Interfaces:**
- Produces: `LowryBlock.Kind.BLOOD`; `LowryScenes.blood(l,b,at)` (part 5 calls it where a body is cut); the blood set in the copy is listed
  on the run (`Run.blood`, saved as `Blood`) so it dries at the dawn and is cleared with the copy.

- [ ] **Step 1: Write the failing tests:** `bloodLiesOnTheTiles` (set on the washroom's floor: a BLOOD block, stage 0, walked through);
  `itDriesByMorning` (after a dawn, stage 1); `theCopyClearsIt` (`UntilEvening.reset` leaves none).
- [ ] **Step 2: Run them to see them fail.**
- [ ] **Step 3: Write it.**
- [ ] **Step 4: Run them, `UntilEveningTests` and the art check.** Expected: all pass.
- [ ] **Step 5: Commit** `"Until Evening, the camp: blood on the tiles"`.

### Task 6: The release: docs, version, gates

**Files:**
- Create: `docs/UNTIL_EVENING_0_4_789.md`
- Modify: `gradle.properties` (`mod_version=0.4.789`), `README.md`, `docs/DESIGN_DOCUMENT.md`, `docs/VIGNETTE_RELEASE_CHECKLIST.md`

- [ ] **Step 1: Write the release note** (what the reader sees now: how they sit, eating, the breath; what part 2 adds for later parts:
  the poses, the scene player, where a body lies, the blood; the values; protocol 225; the calls and the ledger's rulings).
- [ ] **Step 2: Run the quick gate.** Expected: every check passes.
- [ ] **Step 3: Run the whole Until Evening namespace.** Expected: all pass.
- [ ] **Step 4: Commit** `"Until Evening, the camp, part 2 (0.4.789)"`, push, and read CI when it is done.

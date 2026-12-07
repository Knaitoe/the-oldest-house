# Until Evening, the camp, part 6: hitting and the snow Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Everyone at Lowry can be hit. A blow is a blow: the person cries out, staggers and answers by temperament; enough blows put
them down; more, while they are down, kill them. Another camp answers a blow on one of its own by beating the reader down. Readers'
fights with each other stop at down. And the cut goes on into the snow: walked in place, the terminal's light behind for about a
hundred blocks, no way back past it, and at about two hundred and fifty blocks the reader lies down: the ending *Walked into the snow*.

**Architecture:** Two new classes. `LowryBlows` takes every blow on one of Lowry's people (routed from `LiteraryActor.hurt` before the
House's courtesy warning, which no longer applies inside Lowry) and every blow between readers in the stay (a damage event, held at
down). Down and killed use part 4's machinery for the six (`r.downed`, `r.fell`, `LowryDeaths.fall`), and a new mask for the other
camps' people; the other camps answer through a `LowryBeat` beating whose one beaten is the reader, not killed. `LowrySnow` keeps each
reader past the bend on a carved field of snow west of the cut's end, moving them back across it as they near its edge and keeping the
offset, so that the distance walked and the light's place are true while the ground is not. A payload carries the offset, the distance
and whether the light is gone to the client, which closes the white in, draws the light, the reader's tracks and their breath, and hides
other readers once either of them is past the light.

**Tech Stack:** Java 21, NeoForge 1.21.1, GameTest.

**Spec:** `docs/superpowers/specs/2026-12-07-until-evening-the-camp-design.md` (Agency: Hitting, The snow; Endings; More than one
reader; builder's calls 1, 4, 6, 12, 13; the owner's answer 1).

## Global Constraints

- Release 0.4.795. Protocol 230: the snow's payload. A client and a server must both be 0.4.795.
- Nobody has a health bar. Inside Lowry no number of blows sends the reader back to the House (the friendly-strike count does not run
  there).
- Builder's call 1: the other camps' named people (Rudd, Dena, Cope, Gil, Marnie, Lyle, Ada, and Ruth, the driver, the clerk and
  Lonnie) go down and get up again; their unnamed people can be killed. Walt cannot die before the night after day 17 and Benny cannot
  die: both go down and get up. Everyone else in the reader's camp can die.
- The owner's answer 1: a reader's blows on Daniel do not hurt him: he cries out and runs to his mother.
- Builder's call 13: inside Lowry a reader's blows on another reader put them down and never kill them; the game's own damage between
  players is held at down.
- Builder's call 6 and 12: *Walked into the snow* finishes the story (`walked_into_the_snow`), gives the ticket stub and the quarter,
  and is never dealt again; two readers in the snow each walk their own white.
- American spelling; plain words; never say how the reader feels; every line new; nothing sexual.
- No commit trailers; commits as the owner's name only.

## Review Focus

1. A reader who logs out in the white and comes back: they are where they stood, and the snow goes on from its saved offset and
   distance, not from the bend. (Task 4: `comesBackToTheSnow`.)
2. The night and the dawn while a reader is in the white: they are not put across their chair, and the snow goes on. (Task 4:
   `theDawnLeavesThemInTheSnow`.)
3. A blow landing during a scene (a carry, the meal, a beating, Corliss's night): the scene's people are struck like anyone, but one in
   a scene is not walked off it (down and dead apply after, by the state). (Task 1: `aBlowDuringTheMeal`.)
4. Many blows in one swing's cooldown: one counts per half second per striker. (Task 1: `oneBlowAHalfSecond`.)
5. A reader beaten down by Cope who walks away while he comes: he catches them where they were. (Task 2: `copeCatchesThem`.)

---

### Task 1: Blows on the six

**Files:**
- Create: `labyrinth/LowryBlows.java`; `gametest/UntilEveningBlowsTests.java`
- Modify: `labyrinth/LiteraryActor.java` (hurt: Lowry's people go to `LowryBlows.struck` and nowhere else), `LowryDeaths.java`
  (cause `STRUCK=8`), `UntilEvening.java` (Run: `hits`, `hitAt`, `killedBy`, `hides`; save/restore `KilledBy`; dawn clears hits),
  `LowryPeople.java` (spot: Daniel by his mother while he hides), `LowryTexts.java` (lines), `LowryAccount.java` (who killed whom),
  `UntilEvening.STAY` (`Killed|KilledNames`).

**Interfaces:**
- Produces: `public static boolean LowryBlows.struck(ServerPlayer p,LiteraryActor a)`; `static final int DOWN_AT=4,WEAK_DOWN=2,
  KILL_AT=5,WEAK_KILL=3,GAP=10`; `public static int hits(BlockPos b,int who)`; `public static @Nullable String killer(BlockPos b,int who)`;
  `public static boolean hiding(BlockPos b)` (Daniel by his mother).
- Consumes: `LowryBeat.downed/fell` bits, `LowryDeaths.fall`, `LowryRegard.change`, `LowryCamp` how (weak and failing).

- [ ] **Step 1: Write the failing tests** in `UntilEveningBlowsTests`:
  - `blowsPutDownThenKill`: on day 7, Ro strong; `DOWN_AT` blows → `LowryBeat.downed(b,RO)`; `KILL_AT` more → `cause==STRUCK`,
    `killer(b,RO)` is the reader's name, own `Killed`==1; the reader still inside.
  - `weakGoesDownSooner`: Ro weak → down after `WEAK_DOWN`.
  - `bennyAndWaltGetUp`: twenty blows each on Benny and on Walt (day 7) → downed, not gone.
  - `danielRunsToHisMother`: a blow on Daniel → not downed, `hiding(b)`, his spot beside his mother.
  - `oneBlowAHalfSecond`: three calls in one tick count one.
  - `theyAnswer`: a blow on Ro → the reader's bar one lower and Ro says `HIT_BACK`; a blow on Walt → Walt says a plea.
  - `aBlowDuringTheMeal`: Odile struck while she is the meal's cutter → counted, the meal goes on.
- [ ] **Step 2: Run them; expect compile failure** (no `LowryBlows`).
- [ ] **Step 3: Implement.** A blow: `GAP` per striker; the hurt animation and `LowryRegistry.BLOW` at the person; a stagger (a small push
  away, unless in a scene); regard: the struck `-2`, each other living one of the six `-1`. Down at `DOWN_AT` (`WEAK_DOWN` if weak or
  worse): the six's `r.downed` bit. While down, `KILL_AT` more (`WEAK_KILL`) kill: `LowryDeaths.fall(r,w,STRUCK)`, `r.fell` bit,
  `r.killedBy` the reader's name, own `Killed` +1 and `KilledNames` (name → board day); Walt (before `WALT_ON`) and Benny stay down.
  Answers, once per blow, by temperament: Walt pleads, Odile backs away a step and pleads, Benny calls Ro, Ro and Mrs. Tran hit back
  (the reader knocked back, bar `-1`, `HIT_BACK`), Daniel cries and hides by his mother for `HIDE_FOR` (Mrs. Tran hits back for him).
- [ ] **Step 4: Run** `UntilEveningBlowsTests` → all pass.
- [ ] **Step 5: Commit** "Until Evening, the camp: blows".

### Task 2: The other camps answer

**Files:** `LowryBlows.java`, `LowryBeat.java` (a reader beaten down: `beatDown(Run,UUID,Vec3,int[] by)`, Policy NEVER, not killed;
over → released, bar `-BEATEN_DOWN`, told), `LowryPeople.java` (the other camps' people down: on the floor in front of their chair until
the dawn; their unnamed dead on the floor there until the dawn), `UntilEvening.java` (Run `struck` mask, saved), tests in
`UntilEveningBlowsTests`.

**Interfaces:**
- Produces: `static boolean LowryBeat.beatDown(UntilEvening.Run r,UUID id,Vec3 at,int[] by)`; `public static boolean LowryBlows.down(
  BlockPos b,int who)`.

- [ ] **Step 1: Failing tests:** `copeAnswersForTheirCamp` (a blow on Gil → a beating whose one beaten is the reader, by Cope; done →
  bar down by `BEATEN_DOWN`, no forced pose, Gil down and not gone); `theCrowdCanBeKilled` (Gannett's third struck to death → `STRUCK`,
  on the floor before his chair until the dawn, gone after); `copeCatchesThem` (the reader walks off while Cope comes → held where it
  was).
- [ ] **Step 2: Run; expect failure.**
- [ ] **Step 3: Implement.** Any blow on one not of the six queues Cope's answer (else the struck camp's first able striker); a blow on
  Cope, Dena or Rudd does not put them down. Named people go down and are up at the dawn; unnamed are killable (`LowryBeat.killable`).
- [ ] **Step 4: Run** → pass. **Step 5: Commit** "Until Evening, the camp: the other camps answer".

### Task 3: Readers' fights stop at down

**Files:** `LowryBlows.java` (a `LivingIncomingDamageEvent` handler), tests.

- [ ] **Step 1: Failing test** `readersFightToDownOnly`: two readers in the stay; one strikes the other ten times through the game's
  damage → health unchanged, down after `DOWN_AT` (lying, `READER_DOWN_FOR`), never dead; the six who see it think less of the striker.
- [ ] **Steps 2–5:** run (fail), implement (cancel the damage between two readers in the stay, count it as a blow, down: forced pose
  for `READER_DOWN_FOR`), run (pass), commit "Until Evening, the camp: readers' fights".

### Task 4: The snow

**Files:** Create `labyrinth/LowrySnow.java`, `network/LowrySnowPayload.java`, `client/LowrySnowClient.java`,
`gametest/UntilEveningSnowTests.java`. Modify `LowrySite.java` (the field), `LowryOut.java` (the cut hands the reader to the snow;
`walked_the_cut` retired), `UntilEvening.java` (Run `snow`, saved; the dawn leaves a reader in the snow where they are), `HouseNetwork`
(230), `LowryRideClient.java` (the white by distance), `LowryAccount.java`, `LowryTexts.java`, `UntilEveningOutTests` (the cut tests now
the snow's).

**Interfaces:**
- Produces: `static final int LIGHT_FOR=100,LIE_AT=250`; `public static double walked(BlockPos b,UUID id)`; `public static boolean
  lost(BlockPos b,UUID id)`; `public static final String ENDING="walked_into_the_snow"`; the field `LowrySite.WHITE` (x -47..-25, z
  -199..-186, y 0..4, open to the sky).

- [ ] **Step 1: Failing tests:** `theWhiteIsWalkedInPlace` (sixty steps west from the bend: still in the field, `walked`≈60);
  `turningBackFindsTheCut` (thirty west, then east: back in the cut, still on the roll, no ending); `pastTheLightNoWayBack` (a hundred
  and ten west → `lost`; a hundred and fifty east → still in the field); `lyingDownEndsIt` (two hundred and sixty west → home, ending
  `walked_into_the_snow`, story completed, the stub and the quarter, the account's snow line, the other reader keeps `WentDown`);
  `comesBackToTheSnow`; `theDawnLeavesThemInTheSnow`.
- [ ] **Step 2: Run; expect failure.**
- [ ] **Step 3: Implement.** Per committed, living reader past the bend: the walk counted from position deltas (each tick at most 1.5);
  near the field's west, north or south edge they are moved back across it (`SHIFT_X=16`, `SHIFT_Z=9`) and the offset kept; at its east
  edge only while the offset is not nothing or the light is gone; `lost` once a hundred from the cut's mouth; slowed by distance; at
  `LIE_AT` (and lost) they lie down, the white fades, and they go home with the ending. Lost readers are invisible to the others.
  The client: fog from 24 blocks at the bend to 3 at `LIE_AT`; the light drawn toward the cut's mouth through the white, fading by
  distance; their tracks for fifteen seconds; their breath.
- [ ] **Step 4: Run** the snow tests and the out tests → pass. **Step 5: Commit** "Until Evening, the camp: the snow".

### Task 5: Release 0.4.795

- [ ] Release note `docs/UNTIL_EVENING_0_4_795.md`; README, design document and checklist paragraphs; `mod_version=0.4.795`.
- [ ] The quick gate and the whole Until Evening namespace → all pass.
- [ ] Commit "Until Evening, the camp, part 6 (0.4.795)" and push.

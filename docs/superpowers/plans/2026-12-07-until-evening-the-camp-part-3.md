# Until Evening, the camp, part 3: the dead (implementation plan)

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** The camp carries its dead. Each morning the reader's camp carries the bodies left in their seats: out through the front leaf
into the cut, or across the waiting room into the back room, by the camp's stage and the dead's leave. The two strongest carry an
adult; one alone drags; a mother carries her child in her arms; with nobody able, the body stays. Walt lies in the back room from the
dawn he dies. The other camps carry their dead by the script: Ruth out to the cut on day 10, Gil through the staff door on day 14 while
Marnie and Lyle hold on to him, Ada to her camp's corner on day 17, the afternoon she dies.

**Architecture:** A new `LowryCarry` decides who is carried, where and by whom, and queues scenes on part 2's player (`LowryScenes`). The
player gains a third kind, carrying in the arms (`CRADLE`), followers who reach after a body (`REACH`), and bodies of the other camps
with fixed places of their own. Where everyone is stays a pure function of the saved run (`LowryPeople.spot`), widened by which of the
other camps' bodies have been moved.

**Tech Stack:** NeoForge 1.21.1, Java 21, NeoForge gametests (`UntilEvening*Tests`).

**Spec:** `docs/superpowers/specs/2026-12-07-until-evening-the-camp-design.md` (approved by the owner December 7): "How it would be
built", part 3; "What the simulation does, and how it is shown" (Carry); "The other camps, scripted" (days 10, 14, 17); builder's calls
1, 2, 3 and 5; the owner's answer 1 (Daniel).

## Global Constraints

- Commit only as `git -c user.name=Knaitoe -c user.email=91229993+Knaitoe@users.noreply.github.com commit ...`, with no trailer lines.
- Never name the tools that wrote the code in commits, docs, comments or file names.
- House writing style: American spelling, plain words, they/them for the reader, never say how the reader feels.
- Multiplayer compatible: one camp on the saved run; a scene is seen by every reader who can see it; nothing here is kept per reader.
- People change, move and vanish only while unwatched, except a scene played in view on purpose.
- Every new behavior has a gametest.
- Protocol stays 225 (no new block states or messages).
- Version: `mod_version=0.4.790`; the release note is `docs/UNTIL_EVENING_0_4_790.md`.
- One gradle run at a time. Never set "Ready" or call `LiteraryVignettes.ready`.
- Values pinned by this plan: the morning carry at `LowryCarry.CARRY_AT=300` ticks into the waking day; Ada dies at
  `ADA_DIES_AT=3600` and is carried at `ADA_CARRY_AT=4200` on day 17; a child is held `CRADLE_Y=.75` up and `CRADLE_OUT=.35` out.

## Review Focus

1. **A body with nobody able to carry it** (the rest weak or worse, dying, Walt, or the boy). Expected: it stays in its seat and is
   tried again the next morning; no scene has a dying bearer. Test in Task 3 (`nobodyToCarry`).
2. **A bearer who starts dying, or dies, while carrying.** Expected: the scene ends at once with the body in its place; nobody carries
   on while dying. Test in Task 3 (`aBearerFallingEndsTheScene`).
3. **Two bodies in one morning that need the same two people.** Expected: carried one after the other, never at once. Test in Task 3
   (`twoBodiesOneMorning`).
4. **Every reader lying down while a carry is under way.** Expected: the night waits until it is done, or until the evening's limit.
   Test in Task 3 (`theNightWaitsForACarry`).
5. **A stay saved by 0.4.789 restored under 0.4.790.** Expected: no leave but Walt's (if he said it), nothing moved, today's carry not
   yet done; a body already laid stays laid. Test in Task 4 (`anOldStayCarriesOn`).

## Calls this plan makes

1. **The dead are carried in the morning** (builder's call 3), at `CARRY_AT`, oldest death first. One who dies after it lies in their
   seat until the next morning.
2. **Who carries.** The able: of the six, living, not dying, weak or better, not Walt (he is sick), not the boy. The two strongest by the
   lower of food and warmth, ties in the order Benny, Ro, Mrs. Tran, Odile; the stronger takes the feet and leads.
3. **The boy** is carried in his mother's arms, or Odile's if she is gone, or the strongest able's if both are (the owner's answer 1).
4. **Where:** the boy always out; Walt always the back room; at stage 4 anyone to the back room; at stage 3 anyone who gave leave to the
   back room; everyone else out (spec, Carry).
5. **Leave** is kept on the run: none, given or refused. Walt gives his on day 17 as he says it. The asking (by the camp, and by a
   reader) is part 5; until then only Walt's is given.
6. **Walt** is laid in the back room as he dies at the dawn into day 19: Benny carried him in the night (builder's call 2). Part 5 cuts
   him.
7. **The other camps' bodies** have places of their own, apart from the six's slots: Ruth in the cut's west branch, Gil on the break
   room's floor, Ada in Gannett's corner. Ruth stays to the end; Gil and Ada are gone on day 19, taken with the rest.
8. **Ada dies on day 17,** not at the dawn into day 19: after her leave, in the afternoon, slumped in her chair. If the night comes
   first she dies as it comes, and is laid in the corner.
9. **Marnie and Lyle hold on to Gil** as followers: they reach after his body to the staff door, stop at its doorway, and go back to
   their seats. They do not stop the carry (the script does not branch, builder's call 4).

---

### Task 1: Carried in the arms, and reaching after

**Files:**
- Modify: `labyrinth/LowryPeople.java` (`CRADLE=24`, `REACH=25`, `CRADLE_Y=.75`, `CRADLE_OUT=.35`; both off-seat), `labyrinth/LowryScenes.java`
  (`Kind.CRADLE`; `public static boolean cradle(BlockPos b,int body,int by,int to)`), `client/LiteraryRenderers.java`,
  `client/LowryPoseProof.java` (cells "carried in arms" and "holding on")
- Test: `gametest/UntilEveningSceneTests.java`

**Interfaces:**
- Produces: `LowryScenes.cradle(b, body, by, to)`; `Kind.CRADLE` scenes (one bearer, `head`=by, `feet`=-1); the gestures `CRADLE` (standing,
  arms forward and bent under what is held, the head bent to it) and `REACH` (leaning forward, both arms out at the shoulders, hands open).

- [ ] **Step 1: Write the failing tests:** `everyPoseIsItsOwn` gains `CRADLE` and `REACH`; `aChildIsCarriedInArms` (day 7, Daniel dead,
  watched, `cradle(b,DANIEL,TRAN,OUT)`: while the beat is `CARRY`, Mrs. Tran is `CRADLE` and Daniel `BORNE`, his feet `CRADLE_Y` ± .15 above
  the floor and within `CRADLE_OUT` + .3 of her across the floor; done, he lies in the cut `FLOOR`, and she is back in her seat).
- [ ] **Step 2: Run them to see them fail.**
- [ ] **Step 3: Write it.** The bearer gathers at the lift (a step out from the seat), the body eased up into the arms over `LIFT_FOR`,
  then carried at `CARRY_PACE` held at the bearer's position + facing × `CRADLE_OUT`, `CRADLE_Y` up, turned a quarter (yaw + 90) so it lies
  across the arms. The pose sheet draws both with Mrs. Tran and Daniel, and Marnie reaching behind a carried body.
- [ ] **Step 4: Run them and the Scene class.** Expected: all pass. Check the pose sheet by eye.
- [ ] **Step 5: Commit** `"Until Evening, the camp: carried in the arms"`.

### Task 2: Leave, where, and who carries

**Files:**
- Create: `labyrinth/LowryCarry.java`
- Modify: `labyrinth/UntilEvening.java` (Run `final int[] leaves=new int[LowryBox.SIX]`, saved as `Leaves`), `labyrinth/LowryLetter.java`
  (Walt's leave given as he says it)
- Test: `gametest/UntilEveningCarryTests.java` (new)

**Interfaces:**
- Produces: `LowryCarry.NONE=0, GIVEN=1, REFUSED=2`; `static int where(int who,int stage,int leave)` (pure);
  `static int where(Run r,int who)`; `static int[] bearers(Run r,int body)` ({feet, head}, {by}, or {}); test hooks
  `public static void leave(BlockPos b,int who,int value)`, `public static int where(BlockPos b,int who)`,
  `public static int[] bearers(BlockPos b,int body)`. A stay with `Leave` bit 1 and no `Leaves` gives Walt `GIVEN`.

- [ ] **Step 1: Write the failing tests:** `whereByStageAndLeave` (pure: Daniel `OUT` at stages 0–4 with any leave; Walt `WASHROOM` at
  0–4; Odile `OUT` at 2 given, `WASHROOM` at 3 given, `OUT` at 3 none and refused, `WASHROOM` at 4 none and refused);
  `theStrongestCarry` (day 7, Odile dead; Benny food 15, Ro 10, Mrs. Tran 18 → {Tran, Benny}; Mrs. Tran at food 4 still counts; Ro at 0,
  dying, never; Daniel and Walt never); `hisMotherCarriesTheBoy` (Daniel dead → {Tran}; with her gone → {Odile}; both → the strongest);
  `waltGivesHisLeave` (day 17 past `LowryLetter.LEAVE_AT`: Walt `GIVEN`; kept across a forgotten copy).
- [ ] **Step 2: Run them to see them fail.**
- [ ] **Step 3: Write it.**
- [ ] **Step 4: Run them, and the Letter and Camp classes.** Expected: all pass.
- [ ] **Step 5: Commit** `"Until Evening, the camp: leave, and who carries"`.

### Task 3: The morning carry

**Files:**
- Modify: `labyrinth/LowryCarry.java` (`CARRY_AT=300`; `static void morning(ServerLevel l,Run r)`), `labyrinth/LowryScenes.java`
  (`static boolean underWay(Run r)`; a scene whose people are no longer able ends at once with its outcome), `labyrinth/UntilEvening.java`
  (Run `int carried`, saved `CarriedDay`; `days()` calls `LowryCarry.morning`; the night waits while a scene is under way),
  `labyrinth/LowryDeaths.java` (Walt's body laid in the back room as he dies)
- Test: `gametest/UntilEveningCarryTests.java`

**Interfaces:**
- Consumes: Task 1's `cradle`, Task 2's `where` and `bearers`, part 2's `carry`, `drag`.
- Produces: `LowryCarry.morning`, once a waking day from day index 1 to `LAST`-1 at `CARRY_AT`: for each of the six whose body lies in its
  seat and is in no queued scene, oldest death first, a cradle for the boy, a carry by two, a drag by one, or nothing.

- [ ] **Step 1: Write the failing tests:** `theDeadAreCarriedInTheMorning` (Odile dead in the night: in her seat at the dawn; past
  `CARRY_AT`, unwatched, she lies in the cut); `aDeathInTheDayWaitsForMorning` (dead past `CARRY_AT`: still in her seat at evening;
  carried the next morning); `atStageFourToTheBackRoom` (stage forced to 4 after the dawn: she lies in the back room);
  `theBoyInHisMothersArms` (Daniel dead: the scene queued is a cradle by Mrs. Tran); `oneAloneDrags`; `nobodyToCarry` (no scene; still in
  her seat the next day; carried once someone is able); `twoBodiesOneMorning` (both queued, the second begun only after the first is
  done); `aBearerFallingEndsTheScene` (watched carry; the head bearer set dying mid-carry: the body is at once in its place);
  `theNightWaitsForACarry` (a watched carry begun, the reader lies down: no night until it is done); `waltInTheBackRoom` (the dawn into
  day 19: Walt's body lies on the back room's floor).
- [ ] **Step 2: Run them to see them fail.**
- [ ] **Step 3: Write it.**
- [ ] **Step 4: Run them, and the Scene, Death, Last, Out and Days classes.** Expected: all pass.
- [ ] **Step 5: Commit** `"Until Evening, the camp: the dead carried in the morning"`.

### Task 4: The other camps' dead: their places, and Ruth

**Files:**
- Modify: `labyrinth/LowryScenes.java` (places `BREAK=3`, `CORNER=4`; scenes of any of the cast for a scripted body; `restOf(who)`;
  Run `long moved`, saved `Moved`), `labyrinth/LowryPeople.java` (`State` gains `long moved`; a scripted body's spot), `labyrinth/LowryCarry.java`
  (Ruth on day 10), `labyrinth/UntilEvening.java`
- Test: `gametest/UntilEveningCarryTests.java`

**Interfaces:**
- Produces: the scripted bodies `GANNETT_B` (Ruth: `OUT`, at (-5.5, 0, -195.5) facing east), `GIL` (`BREAK`, on the break room's floor),
  `ADA` (`CORNER`, in Gannett's corner); kept from their death day while their day is before `LAST`, Ruth to the end. Unmoved: slumped
  `DEAD` in their seat; moved: `FLOOR` at their place.

- [ ] **Step 1: Write the failing tests:** `ruthIsCarriedOut` (the dawn into day 10: Ruth `DEAD` in her seat; past `CARRY_AT`, watched,
  Ada and one of Gannett's men carry her out; she lies at her place in the cut, `FLOOR`, and still on day 14); `ruthUnwatched` (it simply
  happens); `theirPlacesAreClear` (each place's cell and the one above it are air, and none is one of the six's slots);
  `anOldStayCarriesOn` (a 0.4.789 stay restored: no leave but Walt's, nothing moved, the carry not yet done today; a body already laid stays).
- [ ] **Step 2: Run them to see them fail.**
- [ ] **Step 3: Write it.** Ways: out as the six's; the break room through the staff door (open from day 14, no door to work):
  (-14.5, -166.5), (-15.5, -166.5), (-17.5, -166.5), then the place; the corner straight to its place.
- [ ] **Step 4: Run them, and the Scene, People, Death and Staff classes.** Expected: all pass.
- [ ] **Step 5: Commit** `"Until Evening, the camp: the other camps' dead, and Ruth"`.

### Task 5: Gil through the staff door; Ada on day 17

**Files:**
- Modify: `labyrinth/LowryScenes.java` (`Scene.followers`), `labyrinth/LowryCarry.java` (Gil on day 14, Ada on day 17),
  `labyrinth/LowryDeaths.java` (`ADA_DIES_AT=3600`; Ada dies on day 17, at the night if it comes first; she is no longer among the
  quiet camp's day-19 deaths)
- Test: `gametest/UntilEveningCarryTests.java`

**Interfaces:**
- Produces: Gil's carry by Cope (feet) and Dena (head) with Marnie and Lyle following in `REACH` to the staff door's doorway, then home;
  Ada dead of `SICK` on day index 6 at `ADA_DIES_AT`, carried at `ADA_CARRY_AT` by Gannett's men to her corner.

- [ ] **Step 1: Write the failing tests:** `gilIsCarriedThroughTheStaffDoor` (beaten and unfed, the dawn into day 14: Gil `DEAD` in his
  seat; past `CARRY_AT`, watched, Cope and Dena carry him, Marnie and Lyle `REACH` behind; they stop short of the door; he lies on the
  break room's floor; Marnie and Lyle back in their seats); `adaDiesInTheAfternoon` (day 17 past `ADA_DIES_AT`: gone of `SICK` on day
  index 6, slumped in her chair; past `ADA_CARRY_AT` in her corner, `FLOOR`); `adaBeforeTheNight` (the night before `ADA_DIES_AT`: she
  is gone and in her corner by the dawn; not shown on day 19).
- [ ] **Step 2: Run them to see them fail.**
- [ ] **Step 3: Write it.**
- [ ] **Step 4: Run them, and the Letter, Last, Death and Account classes.** Expected: all pass.
- [ ] **Step 5: Commit** `"Until Evening, the camp: Gil and Ada"`.

### Task 6: The release: docs, version, gates

**Files:**
- Create: `docs/UNTIL_EVENING_0_4_790.md`
- Modify: `gradle.properties` (`mod_version=0.4.790`), `README.md`, `docs/DESIGN_DOCUMENT.md`, `docs/VIGNETTE_RELEASE_CHECKLIST.md`

- [ ] **Step 1: Write the release note** (what a reader sees: the morning carry, the boy in his mother's arms, Walt in the back room, Ruth,
  Gil and Ada; the values; the calls and the ledger's rulings).
- [ ] **Step 2: Run the quick gate.** Expected: every check passes.
- [ ] **Step 3: Run the whole Until Evening namespace.** Expected: all pass.
- [ ] **Step 4: Commit** `"Until Evening, the camp, part 3 (0.4.790)"`, push.

# The House's hands: where the work stands, and the design from here

December 20. **Paused part way, on the owner's word, then finished on the owner's answers (section 7).** This page is
the record: what was asked, what is built and pushed, what the reading found, the design that follows from it, the
owner's calls and what was built from them, and what is left. The reading notes and the unfinished design drafts are in
`2026-12-20-house-hands-notes/` beside this page (section 10).

## 0. In short

- **Asked for two things.** A: the House's own verbs (drag, search, crawl, peek, wedge, listen) made dense across the
  House's own halls and rooms, stopping at every story's door. B: something a reader's hands did in a story earns a
  one-off ability in the House afterwards.
- **Where it stands now.** Both are built and tested. The House's own ground; furniture, drawers and noise on all 42
  plain places (slices 1 to 4); the held door (6.2); Holloway's standing with each reader (7.2); the halls' own pieces,
  drawn new, in 26 places (7.3); cover for everyone by the game's own sight, and the hall table for the one who earned
  it (7.4). Both abilities can be spent. On the owner's answers of December 21 (7.5): stuck drawers, a folded sheet in
  some drawers, the laundry's overalls and stool, the stacks' gap, and walkers who put a piece aside. Not built, on the
  owner's word: a crack at dealt doors, more abilities, and lines that know one reader. Section 8's crossings into
  stories are reported, not changed. Released as 0.4.824: CI passed every job on the last push of the work, and main
  was moved forward to it (2.1). On the owner's later word that day, 0.4.825 adds the House's stores (7.6): a stub of
  chalk or a ball of string, drawn new, in some drawers and in the stone halls' crates, each reader's own to take once.
  Its own review found two faults (a crate dragged a cell held a new store; the ball wound a spool inside a story) and
  two smaller things, all fixed (7.6). CI passed every job on the last push of it, and main was moved forward to it
  (2.1). A review of the whole change found nine faults; each is
  fixed, with a test that failed first (section 9). So is each of the five small faults found in the December 21 work,
  four by its review and one while writing this page (9).
- **At the pause, built and pushed:** the one line between the House and every story (`HouseGround`), and the record of deeds earned
  in stories and spent once in the House (`HouseAbilities`: two abilities, earned, not yet spendable anywhere). Both
  with tests.
- **At the pause, not built:** all of A's spread. The verbs still answer only in the four homes. No ability can be spent yet, so
  nothing a player can feel has changed.
- **Read and written down:** eleven maps of the House as the code has it (about 9,200 lines) and three design drafts,
  each stopped part way. Not done: the reading of stories 75 to 111 for B, any judging between the drafts, a second
  check of the maps.
- **Since then:** the held fire door (6.2) is built and tested, so the owner's first example is real. Slices 1 and 2 of A
  are built and tested (`HouseHands`; furniture moved and got under on all 42 plain places and in the manor). Ruling for
  slice 2: no saved edits or replay outside the homes, because a plain place is rebuilt only by an operator's command;
  what the builder puts back stands. The manor's eight seats are vanilla stairs, not household furniture, so they do not
  move yet.
- **Slice 3** is built and tested: the case goods on the plain ground open (`HouseDrawers`): fixed lines for the hub, the
  first halls' corners and the rest rooms, a pool of eight for the rest, and four things a reader may take once each.
  Stuck drawers and the drawer as a noise go with slice 4 (stuck drawers built since, 7.5).
- **Slice 4** is built and tested: a noise carries only in its own place and on its own floor; a drawer yanked open and
  a knock on the House's own ground are light noises (10 blocks); a drawer eased open, crouched, is quiet (homes too);
  a reader lying on the floor hears the walker's strides through it. Not built then: stuck drawers, and the optional
  walker stuck against a piece that moves it aside (5.4). Both are built since, on the owner's answers (7.5).

## 1. What was asked, in the owner's words

- "My concern is that we're introducing too many "tutorial" vignettes which wouldn't be as much a problem if the
  mechanics weren't so sparse throughout the mod"
- "No, because then you're blurring the line between vignettes. Each vignette is its own isolated world. Things can
  bleed out, but never in"
- A and B below were then put to the owner, who answered: "Both sound good."
- **A.** Dragging furniture, searching drawers, crawling, peeking, wedging and listening work across the House's own
  halls and rooms and stop at every story's door.
- **B.** What a reader's hands did in a story earns a one-off ability or a changed answer in the House afterwards. The
  owner's examples: held the trailer door, so one hall door can be held the same way, once, where it matters; hid
  under the hides, so one hall table hides them from Holloway. Earned in the story, spent in the House. No story has to
  teach a House mechanic.

Standing rules that bind the build: keep it multiplayer compatible, in every piece; focus on interactivity; stories
may be short but punchy; no recycled textures or pieces; House writing is second person, plain words, never the
reader's gender, a color or an age (account lines: first person, past tense, same rules).

## 2. What is built

| Commit | What | Where |
|---|---|---|
| `424bd8cc5`, `f55d68fb9`, `629411579`, `81b5290c1`, `fc84619de` | The six review fixes that came before this work: the homes' own keepsake items, a take for each reader, hands that matter (noise heard by the men in the halls), the shared elk killer, the Goatman's held door counted and said once | `labyrinth/DomesticChairs`, `DomesticSearch`, `HouseCarry`, `HallWalkers`, `GoatmanStalking`, and others |
| `a73fdf0c9` | **The House's own ground.** One class answers "is this the House's own, and never a story". `own(place)`: gray, not one of four story annexes (HOTEL_GROUNDS, HOTEL_HALLWAY, FEET_UP_LATER, SPEAK_UP), not a copied scene, carved. `at(level,pos)`, `vestibule(level,place,pos)`, `manor(level,pos)`, `hall(player)`, `stands(player)` (alive, not a spectator, on own ground or in the manor, not taken by the finale) | `labyrinth/HouseGround.java`, `gametest/HouseGroundTests.java` |
| `e56393ec2` | **What a story leaves in a reader's hands.** A world record per reader (`house_abilities_0824`). `HELD_DOOR` (Goatman: blows counted on their shoulder, a night counted right) and `HID_UNDER` (the elk carcasses: the ending only the one who lay still can have). Earned by the deed as the reader's own records hold it, at the story's ending and again at every login (so old saves and absent readers get what they earned); granted once ever; spent once, only on the House's own ground (`ready`, `spend`); a sentence added to that story's line in the account afterwards (`coda`) | `labyrinth/HouseAbilities.java`, `gametest/HouseAbilityTests.java`, hooks in `WitnessAccount.resolved` and `AccountAfterwards.coda` |
| `740d7e232` | A test of the hearing in the halls given a batch of its own (2.1); this page and the notes | `gametest/HallWalkerTests.java`, `docs/` |
| `4ec973351` | **The held door** (6.2) | `labyrinth/FireDoors`, `gametest/HouseAbilityTests` |
| `2500b37c2` | **Slices 1 and 2:** the plain ground named; furniture moved and got under on all of it | `labyrinth/HouseHands`, `DomesticChairs`, `gametest/HouseHandsTests` |
| `3e5a55eb3` | **Slice 3:** the drawers of what stands there, and four things to take | `labyrinth/HouseDrawers`, `DomesticRegistry`, `gametest/HouseDrawersTests` |
| `95fec8017` | **Slice 4:** noise kept to its place and floor, drawers and knocks heard, an ear to the floor | `labyrinth/HallWalkers`, `DoorSounds`, `DomesticSearch`, `gametest/HouseNoiseTests` |
| `a78c27e03`, `f36e07894`, `14676f72d`, `dd009b6aa` | The review's two fixes, the candidate recorded, the checks owed in 2.1 run, and room in the hallway hazard cases' clocks for the wait for their ground to load (2.1) | `labyrinth/HouseDrawers`, `HallWalkers`, `docs/`, `gametest/HallwayVariantsTests` |
| `93d94f9ff` | The seven hall keepsakes drawn and registered; the owner's answers recorded | `tools/draw_house_finds.py`, `labyrinth/DomesticRegistry` |
| `30ea4cf81` | **Holloway's standing** (7.2) | `labyrinth/HollowayStanding`, `HollowayHalls`, `HollowayHallTexts`, `gametest/HollowayStandingTests` |
| `f4dfbe205`, `f2b608d8f`, `3bb465d0b`, `2c03c89f1` | **The halls' own pieces** (7.3): drawn, registered, placed by plan, under a hand | `tools/draw_hall_furniture.py`, `labyrinth/HallFurnitureBlock`, `CupboardDoorBlock`, `HouseSets`, `HouseDrawers`, `gametest/HouseSetsTests` |
| `e0b7506a7`, `9fb7dead3` | **Cover and the hall table** (7.4) | `labyrinth/HallWalkers`, `HollowayHalls`, `HouseHiding`, `HouseSets`, `HouseDrawers`, `gametest/HouseCoverTests` |
| `72b90ef75` | **The themed halls' hands** (7.3) | `labyrinth/HouseDrawers`, `OrdinaryHalls`, `gametest/HouseSetsTests` |
| `0273c072b` | This page, the feature page, the candidate's records | `docs/` |
| `0a6e8d9f5` | **The review's nine fixes** (section 9) | `labyrinth/HouseSets`, `HouseDrawers`, `HouseHands`, `DomesticChairs`, `CupboardDoorBlock`, `HollowayHalls`, `house/HouseSitting`, the three test classes |
| `81807106d` | This page and the feature page, for the fixes | `docs/` |
| `2a34421e0` | A hand from inside a shut cupboard opens it, tried through the game's own use path | the cover tests |
| `2040f7fcb` | **A crouched hand eases the cupboard whatever the reader holds** (the review's second pass) | `house/HouseSitting`, the cover tests |
| `085340bd3` | This page, the feature page, and `docs/NEVER_IN_AUDIT.md` | `docs/` |
| `634bf45bc` | **The second pass, the pieces:** a reader pressed against a piece still moves it, and a turn never swings into anybody; the porter's chair turns quietly; the umbrella stand's mouth and the pack's pocket answer where they are drawn; a basket's copy off the House's ground keeps to its old line | `labyrinth/DomesticChairs`, `HouseDrawers`, `OrdinaryHalls`, the hands, noise and sets tests |
| `506002cc6` | **The second pass, sight:** Johnny at his corner gives up a reader who hides, and holding a door he does not watch one he cannot see; Holloway takes in alike the readers he finds as he comes, comes to see about a noise made farther off than he can make out who made it, and keeps the crossbow on where he lost the reader he is still waiting on | `labyrinth/HallWalkers`, `HollowayHalls`, the cover, standing, noise and walker tests |
| `1bb49bc0f` | **The second pass, the coats:** in the four halls with nothing to stand on, the coats hang from a plain peg rail, drawn new, with no shelf | `tools/draw_hall_furniture.py`, `labyrinth/HallFurnitureBlock`, `HouseSets`, `HouseDrawers`, `DomesticChairs`, `gametest/HouseSetsTests` |
| `e3a7753cc`, `dbe48ac19` | This page, the feature page and the multiplayer audit, for the second pass | `docs/` |
| `6df273919` | **The wide run's one failure:** an older hearing case stood its reader beyond what Holloway makes out and called it plain view; the reader now walks within his sight for that step | `gametest/HallWalkerTests` |
| `e0c91acf8` | This page, for the wide run | `docs/` |
| `827a3763c` | **Stuck drawers and sheets in drawers** (7.5) | `labyrinth/HouseDrawers`, `house/HouseMarginalia`, `gametest/HouseDrawersTests`, `HouseNoiseTests` |
| `0cc553b23` | **No permanent barricades:** a walker held against a piece puts it aside (5.4, 7.5) | `labyrinth/HallWalkers`, `Truant`, `DomesticChairs`, `gametest/HallWalkerTests` |
| `fb99b9c45` | **The laundry's overalls and stool, and the stacks' gap** (7.5), drawn new | `tools/draw_ordinary_hall_art.py`, `labyrinth/OrdinaryHalls`, `HallSheetBlock`, `HallFaceBlock`, `DomesticChairs`, `gametest/HouseSetsTests`, `ExplorationPassTests` |
| `9ae9fe26e` | This page, the feature page, the audits, and the version, 0.4.824 | `docs/`, `gradle.properties` |
| `4a3c3690f` | **A table somebody stands up on stays under them:** no other reader's push or drag, and no walker's shove, takes it from under them (9) | `labyrinth/DomesticChairs`, `gametest/HouseHandsTests`, `HallWalkerTests` |
| `ee833146e` | **The review of the three (9):** the overalls' outline swings with them; the stool slides on every client | `labyrinth/HallSheetBlock`, `client/FurnitureSlideClient`, `tools/draw_ordinary_hall_art.py`, `gametest/HouseSetsTests` |
| `68e40b71c` | **The review, continued:** a sheet left open is never looked for outside the House; the overalls take every hand, as every client does | `house/HouseMarginalia`, `labyrinth/HallSheetBlock`, `gametest/HouseDrawersTests`, `HouseSetsTests` |
| `2a8b2b974` | This page, the feature page and the multiplayer audit, for the review | `docs/` |
| `12574e0ca` | This page: the record of CI set right and closed | `docs/` |
| `bb391ac4c` | The waxworks flashlight case and the pool's strap check wait for the game's light thread (2.1) | `gametest/NativeTestChunks`, `WaxworksTests`, `LastSwimmerTests` |
| `389908938` | This page, for run 2293 | `docs/` |
| `3caddea25` | The Johnny cases of the cast checks begin their round once he is in his place (2.1) | `gametest/CastConductTests` |
| `94da93607` | This page, for run 2295 | `docs/` |
| `82072d65a` | This page, for run 2296 and main | `docs/` |
| `68898c9aa` | **The Fallow strike cases start the strike once all five people are there** (2.1), and this page, for runs 2298 and 2299 | `gametest/FallowTests`, `labyrinth/FallowStrike`, `docs/` |
| `bb71e8de7` | **The House's stores** (7.6), the ball of string drawn new, this page, the feature page, the audits, and the version, 0.4.825 | `labyrinth/HouseDrawers`, `NavigationItems`, `LabyrinthRegistry`, `tools/draw_house_stores.py`, `gametest/HouseDrawersTests`, `docs/`, `gradle.properties` |
| `a9f34dcaa` | **The stores' review** (7.6): a hall piece's store goes by its planned cell, the ball winds nowhere in a story and answers the hand, and the docs | `labyrinth/HouseDrawers`, `NavigationItems`, `gametest/HouseDrawersTests`, `docs/` |
| `d577922a5` | This page: the ruling on a ball that cannot wind answering the hand | `docs/` |
| the commit after it | This page, for runs 2300 to 2304 and main | `docs/` |

### 2.1 Checks, as they really stand

- **CI.** One run of the work itself failed: run 2260, at `14676f72d`, where the hallway case
  `steamWarnsAndSharesItsCycleWithProtectedReaders` ran out of time before its sequence was done. `dd009b6aa` gave the
  hallway hazard cases room in their clocks for the wait for their ground to load. Every other run from `e56393ec2` on
  was cancelled by the next push with no job failed, but for two that finished: run 2283, at `e0c91acf8`, and run 2291,
  at `2a8b2b974`, the last push of the work. Each passed all 36 jobs, the whole suite among them. Main was moved forward
  to `2a8b2b974` on December 21, with no force. After the work, run 2293, at `12574e0ca` (this page only), failed one
  case outside it: the waxworks flashlight case read the light four ticks after the flashlight was put away, before the
  game's light thread had taken it away. `bb391ac4c` has that case, and the pool's strap check that read a lamp the same
  way, wait for that thread; holding the thread up for a few seconds failed both before the change and passed both
  after. Main's own run 2292, at `2a8b2b974`, lost its quick job to the package server turning requests away (429), and
  that job passed on a second try. Run 2295, at `389908938`, failed one case outside the work as well: the cast checks'
  herd case met Johnny made in front of its reader 130 ticks into its round. He is moved into a place only once the
  place he was last in has loaded and given up his body, and the test host ran those ticks faster than the chunks came
  off the disk. `3caddea25` has the Johnny cases begin their round once he is in his place; holding the last place's
  entities back until 150 ticks in failed the herd case before the change, on the same fault at the same spot, and
  passed it after. Run 2296, at `94da93607`, passed all 36 jobs, and main was moved forward to it on December 21, with
  no force. Run 2298, at `82072d65a` (this page only), passed all 36 jobs, and main was moved forward to it as well.
  Main's own run 2299, at the same commit, failed one case outside the work: in the Fallow four minutes case, Harlan
  never ran to the cellar doors. The strike sends all five people off at once, and nobody it has sent off is made
  again. The case started the strike once Opal and Faye were there, but the five stand in three chunks, and each chunk
  loads its people in its own time. Harlan's chunk, the one the readers stand in, loaded his after the call to the
  cellar, so he was never made. Run 2298 passed the same case at the same commit. The commit after `82072d65a`,
  `68898c9aa`, has every Fallow strike case start the strike only once all five are there. Holding back Harlan's
  chunk's people until 700 ticks in failed the case before the change, on the same check with the same state, and
  passed it after. That commit also corrects what the strike's test hook says: early in an afternoon, the tone comes
  300 ticks later, not on the next tick. Run 2300, at `68898c9aa`, passed all 36 jobs, and main was moved forward to
  it; main's own run 2301 there passed all 36 jobs as well. The stores (`bb71e8de7`, run 2302) and their review's
  fixes (`a9f34dcaa`, run 2303) were each cancelled by the next push, with no job failed. Run 2304, at `d577922a5`,
  passed all 36 jobs, and main was moved forward to it on December 21, with no force.
- **The review's fixes** (`0a6e8d9f5`). The nine cases written for them were run before the fixes: eight failed, each on
  the fault it was written for, and the ninth (the table got under by its apron, as a hand really lands) passed, as it
  should. After the fixes all nine passed, and so did the wide list of 47 cases with the six new ones.
- **The review's second pass** (`2040f7fcb`). It found one more fault: a crouched hand holding anything, in either hand,
  never reached the cupboard's door, so a reader who was not empty-handed could never ease it shut. The game skips a
  block's own use for a crouched player holding anything, on both sides. The two cupboard cases now work the door through
  the game's own use path, a stick in one hand; both failed on exactly that before the fix and passed after it. The guard
  that a hand from inside a shut cupboard opens it (`2a34421e0`) failed when the ground test was broken on purpose, and
  passes.
- **The rest of the second pass** (`634bf45bc`, `506002cc6`, `1bb49bc0f`). Each of the pass's other eleven findings
  (listed in 9) got a case written first and run before its fix, and each failed on the fault it was written for: a pressed reader's push
  refused, the porter's chair heard, the stand's mouth and the pack's pocket not answering where drawn, the basket's
  copy giving the real basket's line, Johnny keeping his corner on a hidden reader, a reader at his back as he came in
  counted as coming up behind him, a far noise taken for one he watched, his face on a reader he could not see, the
  crossbow on the wrong reader's last place, and coats drawn as high as a hat shelf where nothing stands to reach it.
  Two cases first failed on their own setup (the reader faced the hall, not the cupboard; two readers stood inside a
  wall) and were set right before they counted. After the fixes every case passed. The wide run of every class the
  fixes touch, 77 cases, passed but for one older case whose setup the sight fix overtook; its setup was set right and
  its class passed (see 9).
- **Local run at `e56393ec2`** of four test groups (hall walkers, Until Evening, The List, co-op): two failures, the
  rest passed, the five new cases of the two new classes among them.
  1. `HallWalkerTests#hollowayLeavesHisDoorsForFurnitureDraggedOutOfSight` shared a batch with another case. The cases
     of one batch run at once, and both take the class's one fixture, so one closed the other's hall. It had only ever
     passed alone. Fixed here by a batch of its own (`hall_walkers_hearing`). Run since with the whole walker group: it
     passes.
  2. `UntilEveningOutTests#theClockOutside` (the clock moves only for a reader alone in the server). Inferred, not
     shown: the collision above left a test player in the server's list. Run it again after the fix; if it still
     fails, it is a separate fault. Run at `f36e07894` with the whole walker group: all 23 passed, so no separate
     fault showed.
- **The owner's answers of December 21** (`827a3763c`, `0cc553b23`, `fb99b9c45`). Each case was written first and run
  before the code it tests. Stuck drawers and sheets: all four new cases failed, each because no drawer stuck or held a
  sheet. After the build one stayed red: the case read the reader's messages a tick after the tug, before the server had
  sent them. The case now sends them first, its assertion unchanged, and both tug cases then passed. The walker's shove
  failed first on the crate staying put; the first build put the crate aside from under a body standing on it, and the
  case caught that before anything was pushed; the build after it passed. The overalls, stool
  and gap case failed first on the towel still hanging where the overalls go; after the build it passed with the five
  older cases it shares ground with (the themed halls' hands, the laundry crossed through its washing, the stacks' maze,
  the walker's shove and a piece moved never put back).
- **The review of December 21's three commits** (`4a3c3690f`, `ee833146e`, `68e40b71c`). Each fix's case was written
  first and run before it. The table under a body standing on it: both cases failed on that fault, the table pushed out
  from under the body and the walker leaving air where it stood; after the fix both passed with the seven cases around
  them. The overalls' outline: the case failed with the swung hips missed, and passed after with the four laundry and
  sets cases around it. The sheet left open: the case failed with the outside world's ground loaded at the drawer's
  place. The overalls' copy: the case failed with the server answering a failure where every client takes the click.
  Both passed after with the five cases around them (the laundry crossed, the outline, the notebook's two, the return
  poem). The stool's slide is checked by compiling only: no case here runs a client. The wide run at `68e40b71c` took
  every case of the ten House hands classes, of the dark, stone and exploration halls and of the notebook: 134 cases,
  all passed.
- **Run since:** the account's tail in the plain and literary groups (`KeepsakeTests` two cases on what the accounts say
  afterwards, `FeetUpTests` two cases), against the change to `AccountAfterwards.coda`: all four passed in slice 4's
  wide run.

## 3. What the reading found

Only the facts the design leans on. Each map in the notes has the detail and the line numbers (as of `e56393ec2`).

**Places** (`taxonomy.md`, `census.md`). 273 places: 153 gray, 111 stories, 7 reading rooms, 2 hallway ends. 149 gray
places are the House's own. Thirteen are furnished and calm (the hub, the three first halls with the four homes, seven
rest rooms, two dust halls). Thirty-three connective halls hold nothing to move or open. The rest are mazes, loops,
hazards, puzzles, scripted scenes and yards, each with a controller that owns its cells. A standing place is never
dressed again; a world that already exists is reached only by a one-time pass made while nobody is there to see.

**Hands today** (`furniture.md`, `search.md`, `crawl.md`). One dispatcher (`HouseSitting.onRightClick`, empty main
hand) tries the service cut and duct, the drawers, the chairs, then sitting. Every one of those verbs is tied to the
four homes; a world gets one home, sometimes two, sealed until ten passes. So today: furniture drags in one flat, 16
drawers and 4 wardrobe tops open in the homes, and a body gets under a table or into a duct only there. Nine furniture
movers exist in all and share almost no code; their gestures disagree (a plain click pulls a chair but pushes a cage).
The chairs' code is tied to the homes in eight places (the homes loop, the home box, the built and sealed flags, the
hint flag, the students' table rule, the route check, the saved edits, the replay on a rebuild). The case goods that
stand in the hub, the first halls and the rest rooms are dead blocks. Other right-click handlers would race a general
drawer verb and must keep their pieces: the manor's hall stand and the reader's own chest of drawers, any desk for a
reader carrying hallway papers, every mailbox, note surfaces, the quiet rooms, home letters.

**Noise** (`threats.md` 3). Only dragging or pushing furniture and one sliding bookcase make a noise. Every corridor
walker within 14 blocks (24 if heavy) who cannot see the mover goes toward it for 200 ticks; nothing happens when he
arrives. The hearing is not kept to a place or a floor.

**Who is in the House** (`threats.md`). No vanilla monsters. Real threats: the Mother's follower for a reader in her
debt (owner's ruling: she is not to be changed), what comes behind in the fire-door hall, the thing at the rainward
fence, Johnny's hostile turns (only past twenty passes, never with a newer reader present), the quiet hall's sweep.
Holloway never harms; he wants empty hands and warns of the reader's own dangerous doors. Corridor walkers appear on
one arrival in five, Johnny from depth 3, Holloway from 12. A reader under twenty passes with no debt meets nothing
harmful in a plain corridor.

**Hiding** (`crawl.md`, `threats.md`). Nothing in the House treats a reader as hidden. Sight is distance plus the
game's eye-to-eye ray; several chasers read the reader's position with no sight at all. By arithmetic, not by test, a
table stops that ray only inside about 1.3 blocks. Holloway never forgets a reader he has seen. So hiding under a
table needs an explicit per-reader state that named lines consult, with clean-up when the reader leaves House ground,
changes dimension, dies or logs out. A shut door or a solid hood, by contrast, blocks sight for free.

**Doors** (`doors.md`). A dealt door is a per-reader crossing; nothing ever comes through one, and what is beyond it
is rolled on arrival, so there is nothing true to show through a crack. Listening (crouch, aim at the wood) already
works on every House door, and the wedge (one to a reader) in plain, quiet and puzzle places. The only doors with a reader on one side and something on the other are the fire
doors, Johnny's heavy door, the shed and the manor's. Arrivals are set down without a collision test, and leaving by a
door copies the 16 blocks before it into the next place's strip, chairs included: a copy must never answer a hand.

**Tests** (`infra.md`). Cases of one batch run at once; batches never overlap; an after-batch name must be unique
across the whole mod. One case per batch for any class with a static fixture. New House-wide tests belong in the
hall walkers group (CI's main half, about 35 to 40 minutes of headroom by estimate). A right-click in a test is
`p.gameMode.useItemOn(...)`, which runs the real path.

## 4. The line

Two questions, asked first by every new handler, in this order.

1. **Is this the House's own ground, and never a story?** `HouseGround` (built). It is false in all 111 stories, the
   four annexes, every per-reader copy, the reading rooms, the private sites, a story's strip, and for a reader the
   finale has taken.
2. **Is this one of the own places where a loose hand breaks nothing?** `HouseHands` (to build): a literal list by
   name, not a rule. The lean draft's list is the starting point, 42 places:
   - the hub and the three first halls: JUNCTION, STRAIGHT_HALL, BENT_HALL, CROSS_HALL
   - the plain domestic halls: ALCOVE_HALL, OFFSET_HALL, SERVICE_LANDING, JOGGED_HALL, FORKED_HALL, PILLAR_HALL,
     ZIGZAG_HALL, VAULTED_HALL, CRUMBLED_HALL
   - the stone halls: STONE_GALLERY, STONE_CROSSING, STONE_DESCENT, STONE_ARCADE, STONE_BEND, STONE_LANDING
   - the themed halls: LAUNDRY_HALL, BEDROOM_HALL, ATRIUM_HALL, CISTERN_HALL, STACKS_HALL
   - plain hallway variants: PARALLEL_PASSAGE, BACK_STAIR, CROSSED_GALLERIES, THREE_VAULTS, DIVIDING_WALL, LOW_LINTELS
   - the dark halls: DARK_LONG, DARK_FORK, DARK_MAZE, DARK_SPIRAL, DARK_EDGE
   - the rest rooms: QUIET_ROOM, QUIET_READING, QUIET_BOOTROOM, QUIET_SUNROOM, QUIET_SPARE
   - the two dust halls: DUST_HALL, STONE_DUST
   and the manor. A block counts only inside the room box, north of the entry door, never in the strip.

Left out on purpose (107 own places), because a loose hand there breaks a tuned room: loops and mazes (cells are
rewritten every lap or fold), scripted and hazard halls (their own controllers, and furniture verbs with the opposite
gesture), puzzle rooms (the wedge and the dragged chair are the answers), Johnny's ten places and the Sphinx's four
(one scene clock; actors sit by standing in a seat's cell), the yards, the familiar kitchen. They lose nothing they
have today.

**No verb keeps state on the reader that could be carried through a door.** Getting under a table is one pose and a
move; the game itself keeps the body down only while it does not fit. The only memory added is "told once".

**Proven by a test that clicks**, not one that asks the predicate: a chair, a table, a drawer and a door in every one
of the 273 places and in the private rooms; nothing answers off the list.

## 5. Design A: the House's own verbs, dense in the House

### 5.1 What all three drafts agree on

- Nothing new is invented for the hand. One grammar everywhere, the homes' own: a plain hand does the obvious thing
  (pull, open, sit); a crouched hand does the careful thing (push low, turn high, get under, take, crack a door).
- A leaves room for B. In A a table hides nobody and no door holds against anything.
- Noise is the price of hands: one record per place, heard only there.
- Almost no text. A few once-only lines, each said at the first hand that earns it; the rest is taught by found
  states (a chair left pulled out, a drawer left open) and by the House answering.

### 5.2 The verbs

| Verb | Gesture | Today | After A | Must not break |
|---|---|---|---|---|
| Move | plain hand above the seat pulls; crouched low pushes; crouched high turns | one home per world | every light piece on the listed ground, and the manor's eight seats | never in a strip; walking routes stay joined; door fronts, landing cells and scripted seats stay clear; edits saved by place and replayed when a place is rebuilt |
| Get under | crouched hand on a table's edge, from the cell beside it | the homes' tables | every table that takes a body, on the listed ground | one body to a table; a table with someone under it does not move; gives no cover in A |
| Search | plain hand opens and reads; crouched hand takes | 16 drawers, 4 wardrobe tops, in the homes | every chest, bedside table, desk, dresser and wardrobe top on the listed ground, then the new pieces | a take is the reader's and the room keeps its copy; never the reader's own chest or the manor's stand; pieces other handlers own go to them first |
| Listen, knock, wedge | as today | everywhere already | unchanged; a knock on House ground becomes a light noise | the one wedge each reader gets |
| Crack a door | crouched, empty hand, close, facing a shut door | the fire doors only | real doors only: the manor's five ordinary inside doors, the partition doors of PARALLEL_PASSAGE, hall cupboards if built | never a dealt door (5.6) |
| Noise | none: a cost on the others | a drag in a home, one bookcase | drag, a yanked drawer, a knock; turning, crouching and the crack are quiet | heard in that place and on that floor only |
| Cover (later) | step into a cupboard, stand behind a hooded chair or in a niche | none | physical: the game's own sight line is blocked; no hidden flag | one body to a cupboard; a door never shuts on a body; nobody can be shut in |

### 5.3 Things to put a hand on

The verbs exist; what is missing is things. Two steps, from the content draft.

1. **Wake what stands** (no art, no world change, felt from the first door): about twenty existing pieces. The hub's
   bedside table, chest and two desks; the fragments' bedside tables, chest, dining tables, chairs and stools in the
   first halls; the rest rooms' chests, desks, dresser, wardrobe, armchairs and footstool; the laundry hall's stool,
   lines and baskets; the stacks' upper shelves; the manor's eight seats.
2. **New pieces, each a new picture** (the owner's rule on recycled pieces; never an existing block standing in for
   something else). Eleven, on one new block: HALL_TABLE (a drawer; a body fits under; the table `HID_UNDER` needs),
   SHOE_BENCH, UMBRELLA_STAND, COAT_HOOKS (pockets, a high shelf), HALL_CABINET (two cells; tall enough to stand
   behind), for homes' halls; LOOSE_STONE, SLAB, SUPPLY_CRATE (the loud one), PACK_FRAME for the stone halls;
   CISTERN_CHAIN and LIBRARY_STEPS for two themed halls. Dark halls get no block: one or two niches at real dead ends,
   found by hand. Loops, hazards, scripted halls, puzzles and yards get nothing.

Rules of placement (the content draft, 4.4): authored per hall, not rolled; one of a kind to a hall, at most four
floor pieces and two wall pieces, standing as one or two small groups; inside the room box, against a wall; at least
four cells from every door and never a door's front cell or the cell beside it; never on the entry's axis; two clear
cells across every passage; never a cell another system owns; every high slot has something to stand on two to six
cells away; every table has an open cell beside it. A test holds every planned piece, and every later drag, to the
same reserved cells.

Verbs are made to need each other by what is placed: a shelf too high without the bench dragged under it, a find
taped under a table that only someone lying there can reach, a drawer that sticks and must be yanked (heard) or eased.

Drawers hold things people kept, not writing (193 notes already lie on tops). Three layers: fixed lines on authored
pieces; pooled lines dealt per world so every reader finds the same thing in the same drawer; a few drawers that know
one reader from what that reader did in the House itself. The House already owns pools to draw on (eight unused
household scraps, unused trace lines, the reader's own left-behind items). Draft lines are in the content draft, 4.6
and 4.7.

**Worlds that already exist.** Step 1 needs no pass. For step 2 the House's rule holds: nothing is set while anyone
can see. Two ways were drafted and one must be chosen when the slice is built: at the door, in the tick a reader next
arrives, into air only (the lean draft); or a one-time pass while the place is empty and unseen, as the homes and the
halls' own changes already do (the content draft, 4.8, unread here).

### 5.4 What makes it matter

Mostly what the code already does, made reachable everywhere:

- A drag is a decoy: the sound is where the piece stopped, not where the reader went.
- The men in the halls do not find paths; a dragged crate holds one where a wall would.
- Holloway sees only eye to eye within 12 blocks. Unseen behind a cabinet, a reader never has to show him their hands.
- He reads both hands: what comes out of a drawer should go in the pack before he comes.
- The House changes only what nobody watches. More drawers put more backs to more corridors.

Four small changes: a yanked drawer is a noise; hearing is kept to its own place and floor; a reader lying down hears
the walker's steps through the floor; and, last and optional, a walker stuck 40 ticks against a piece that moves puts
it one cell aside, so a barricade buys seconds and is heard being undone. All four are built; the last on the owner's
"No to permanent barricades" (7.5).

Not pretended: nothing here hides from the Mother, nothing comes through a dealt door, and the closed halls keep
their own rules.

### 5.5 Build order

Each slice ships alone, test first, one batch per case, multiplayer rules stated in the table above.

| # | Slice | Size | Needs |
|---|---|---|---|
| 1 | `HouseHands`: the list, `plain(level,pos)`, `works(player,pos)`, a told-once store; the all-places click test | small | nothing |
| 2 | Move and get under, for what stands: the chairs' code freed from the homes (place test on block, destination and reader; a store keyed by place that records the expected original; replay at the builders' tails; reserved cells; walkable by collision shape; wider client slide; a test for the slide payload) | large | 1 |
| 3 | Search, for what stands: the dead case goods open; per-reader takes; fixed and pooled lines | medium | 1 |
| 4 | Noise made true: place and floor; drawer and knock as sources; ear to the floor | small | 2, 3 |
| 5 | The eleven new pieces: art, block, authored plans, the reserved-cell test, the pass for old worlds | large | 1 to 3 |
| 6 | Cover and real doors: cupboards, the hooded chair, niches, the crack, a piece that props | medium to large | 5 |

### 5.6 Where the drafts disagree

- **Pieces for the bare halls.** The lean draft reuses existing pieces in seventeen halls (no art). The content draft
  adds eleven new pieces with new art. This page follows the content draft, because of the owner's rule on recycled
  pieces. It is the larger job.
- **A crack at a dealt door.** The lean draft gives one that says only whether someone stands in the next hall. The
  hands draft refuses it: the far place is empty until a reader arrives, so there is nothing true to show. This page
  refuses it too, unless the owner wants the next hall's walker rolled early and kept as promised.
- **Cover.** Only the hands draft has it (cupboards, a hooded chair, niches, a low run through the wall). Kept as the
  last slice.
- **How many places.** 42 (lean) or 44 (hands). Settled by the list in the code, place by place.

## 6. Design B: what a story leaves in the hands

### 6.1 The rules, as built

Earned by the deed, read from the reader's own records, never by having been in the room. Given at the story's
ending and looked for again at every login. Spent once, on the House's own ground only, by the House mechanic it
changes, at the moment it changes it. Nothing is said when it is earned. Afterwards it is a sentence in that story's
line of the account. Nothing here is ever asked from inside a story.

### 6.2 The held door (built, as below)

Where: the fire-door hall, the one House place where a shut door stands between a reader and something coming.

- **The gesture is the trailer's, and it is already the fire doors' own:** crouched, empty main hand, close to the
  door, facing it (`FireDoors.facing`), from the far side of it.
- While what comes is hitting a shut or cracked door and such a reader has `HELD_DOOR` ready: the door's own count
  (`FH`) stops; a held count (`FHeld`, with `FHolder`) rises by `PACE` at each blow; the blow sounds deadened, as at
  the trailer.
- At `GIVES_UP = 160` ticks held (a bare door stands 80): the ability is spent at that door
  (`HouseAbilities.spend`). What came goes back (`FBack`): one step each `PACE`, fainter each time, ten steps or to
  the entrance. Then it is gone (`FOn` false, `FGone` true) and does not come again until the hall is put back.
- Let go, and the door's count runs on from where it was and bursts as for anyone. Nothing is spent. The same holder
  may come back to their count before it bursts; another holder starts from nothing; two shoulders never add up. The
  held count is cleared whenever what comes moves on or throws someone.
- A reader without the ability changes nothing. Everyone in the hall is spared by one reader's hold.
- Words, provisional. Once per stay, to a holder standing in the stretch behind the door being hit: "Something is at
  the door behind you. You have held a door before. Crouch close against this one, empty-handed, and face it." First
  held blow: "You hold it the way you held the other door." Half way: "It hits again. The door stays where it is." At
  the end, to everyone in the hall: "The blows stop. Steps go back the way they came." In the account (in the code):
  "Afterwards, once, in a hall of the House, I held a door the same way against what was coming up behind me. It
  stopped."
- **The test is written** (`2026-12-20-house-hands-notes/held-door-test.diff`, four cases: anybody's shoulder holds
  nothing; the earned hold outlasts a bare door, is spent only at the end, and what comes stays gone; a second time it
  is a door like any other; let go half way, the door gives and the once is kept). Two corrections before it is used:
  the first case must run `HOLD + PACE` ticks and no more, because two steps later what comes throws the reader and
  bangs that door shut again; and it needs the `GIVES_UP` constant to compile, so add the constant alone first and
  watch it fail on the held door, not on the compiler.

### 6.3 Under the table (built, 7.4)

Facts first, as they stood before it was built: nothing is "hidden" in the House today; a table does not block sight; Holloway never forgets a reader he
has seen; Johnny's cover and follow read where the reader is; the Mother is not to be changed.

Proposed: one small House-only state, in memory, per reader: lying under a table on the listed ground with
`HID_UNDER` ready. While it holds, Holloway does not come to have seen them, and Johnny, covering or following, loses
them: he goes to where he last had them, stands, looks, and leaves. It is spent at the moment a walker passes within
six blocks and does not find them, so it is spent where it mattered and never on an empty hall. A reader he has
already seen is not hidden by it. It is dropped on leaving House ground, changing dimension, dying or logging out.

It needs a table in a hall. Today the only tables are in the homes, so build it after the HALL_TABLE (5.3).

### 6.4 More to earn: candidates, not decisions

From the reading of the first 37 stories (`vignettes-1.md` section 7 has all of them with their records; section 8
the detail). The strongest fits:

| Story | What the body did | What it could earn, once |
|---|---|---|
| HIDE_AND_CLAP | walked blind toward the claps | Blind Stretch: the arrow does not lie for one crossing |
| TED_CAVER | crawled the squeeze | Compression Passage: the closing wall does not hurt for one crossing |
| SEANCE | leaned through a shut door | Fire doors: lean through one shut door |
| HILL_NURSERY | knocked and was answered | a knock on a House door is answered when danger is behind it |
| MAPPING_INTERIOR | deadfooted | Soft Landing: deadfooting shows the joists |
| PLAIN | held a far figure in frame | False Distance: the far door held in view stays put |
| HOTEL | vented the boiler at its valve | Steam Walk: a hand on an outlet bleeds one bay off |
| MASQUE | stood still while the clock struck | Rainward Fence: standing still through a gust, not put back |
| BLY_ROUTE | shut in a press and waited | Fire doors: still in a side bay, what comes passes by |
| HOLY_RABBIT | ate what was handed over | one spoiled thing can be eaten in the House |
| COSTUME_NIGHT | crossed with her kept in sight | Moving Threshold: the exit holds through one look away |

Stories 38 to 74 are read one by one in `vignettes-2.md` (no table yet). Stories 75 to 111 are not read.

### 6.5 Rulings these touch

- The Mother is not to be changed: this rules out the proposal from DEVILS_ROCK.
- "Their darkness is the House's": BARN_WELL's proposal (the dark lifts in the Light Sink) needs the owner's yes.
- "The House's creatures are its own": the approved elk example is an exception to it, by the owner's word.

## 7. The owner's calls

1. **Bare halls: new pieces with new art (this page), or the lean cut with existing pieces?** The first is right by
   the rule on recycled pieces and is the largest slice.
2. **What does hiding from Holloway buy?** He harms nobody. As drafted it lets a reader keep what they took out of
   his sight, and escapes Johnny's cover. If that is too little, the table could instead be spent against what comes
   in the fire-door hall, or wait for a threat worth hiding from.
3. **A crack at dealt doors:** refused here for honesty. Yes or no.
4. **Hiding for everyone, or only earned?** This page: physical cover for everyone (a shut cupboard, a hood), the
   table only for the one who earned it.
5. **Which candidates in 6.4 to build**, and whether BARN_WELL's may touch the dark.
6. **The words** in 6.2 are provisional.

### 7.1 The answers (December 20, evening)

1. **New pieces with new art**, drawn as needed and each looked at for quality before it is pushed.
2. **Hiding buys standing with Holloway.** In the owner's words: he "should grow more paranoid the deeper the player
   ventures", keep "a unique relationship with each player, tracking their aggressions and perceived aggressions against
   him", and "being seen with a 'bad' player lowers the whole group's reputation". What it builds is 7.2.
3. **No crack at dealt doors.** Scrapped.
4. **Cover for everyone**: a shut cupboard, a hooded chair. The hall table hides only the one who earned it.
5. **No more abilities from 6.4**: "largely unnecessary convolutions". BARN_WELL's is not built.
6. The held door's words stand.

### 7.2 Holloway's standing (built from answer 2)

**The record.** `HollowayStanding`, a per-reader entry in `holloway_standing_0824`, counts what he holds against each
reader. Each kind is written at most once per walk, so it cannot be run up tick by tick.

| Kind | What happened | Weight |
|---|---|---|
| `Struck` | hit him | -4 |
| `Shot` | shot at him | -5 |
| `Close` | came within reach of him with something in hand | -1 |
| `Behind` | was first seen within reach + 2 behind him while he was busy with a door or with another reader | -1 |
| `Followed` | kept within 3 blocks of him, in his sight, a second or more after he began backing out | -1 |
| `Heard` | made a noise within 8 blocks of him while he could see them | -1 |
| `Refused` | asked again for their hands, kept them full | -1 |
| `Company` | seen with a bad reader | -1 |
| `Shown` | showed empty hands and was told | +1, at most +3 |

His camp's record counts too: `Honest0505` +2, `Looted` -6, `Run` or `Escaped` -2. Standing is the sum, held between
-12 and +6.

**Tiers.**
- Trusted (3 and over) is greeted as known and waited on for half the time.
- Plain (-1 to 2) is met as before.
- Wary (-6 to -2) is aimed at on sight and told the worst thing on their record ("I remember you. I count everything.
  You hit me."). He waits longer for their hands.
- Hostile (-7 and under) gets a bolt into the wall on sight and is never warned of anything.
- A reader at -4 or under is *bad*. Their camp thief is one, at -6, as before: aimed at, never warned, no bolt unless
  they also ran.

**Deeper, warier.** With t = (doors behind the reader - 12) / 12, held between 0 and 1:
- He sees 12 + 8t blocks, and 2 more for each tier below plain.
- He keeps a reader 4 + 2t blocks off.
- He wants hands shown for 40 + 60t ticks, 20 more a tier below plain, and 20 in all for the trusted.
- He goes after 40 - 20t ticks of a full hand too close.
- From 18 doors down he holds the crossbow up at anyone who has not yet shown their hands.
- From 24 doors down, a hostile reader who comes too close gets a bolt that hurts ("This far down I don't wait to find
  out."), and he goes.

**Seen together.** Readers he sees within 8 blocks of one another are one group. A bad reader in it costs every other
reader in it one `Company`, once per walk (not once per pair: two bad friends cost no more than one), and he says so
aloud, once a walk: "You walk with that one? Then you walk with what they did." While a bad reader is in his sight, he
warns nobody, and a bad reader who comes within his reach sends him off.

**Struck while he goes.** A blow or a shot while he is already backing out is not counted again and draws no second bolt.
A blow or a shot from a reader he cannot see is not counted at all and draws no bolt: he raises the crossbow and goes.
A bad reader who asks him for anything is told "Not from you. Keep walking.", as the camp thief was.

**Hiding.** Everything is written only against a reader he can see. A shut cupboard door, the porter's hood and the stone
stop his sight by the game's own ray. A reader under the hall table on `HID_UNDER` is not seen at all (section 7.4). A
reader who stays hidden while their friends are seen keeps out of his record and out of the group's.

**More than one reader.** Each record is the reader's own, on the server. Only `Company` crosses between readers. What he
says aloud everyone near hears; what he warns of stays private to each reader.

### 7.3 The halls' own pieces (built from answer 1)

**The pieces.** Fourteen, each drawn new for this (`tools/draw_hall_furniture.py`, 46 textures, every one looked at
before it was pushed): the hall table, the shoe bench, the umbrella stand, the coat hooks under a hat shelf, a plain peg
rail (slate paint, maple pegs, a canvas work coat and a knitted scarf, no shelf), the hall cabinet (two cells high), the stone slab, the supply crate, the pack frame, the cistern chain, the library steps, the
porter's chair (two cells high, hooded), the loose stone (one of the hall's own ashlar stones, drawn out a hand's width
and pushed home), all in `HallFurnitureBlock`, and the linen cupboard's door (`CupboardDoorBlock`).

**Where they stand** (`HouseSets`). A plan for 26 places, written out, not rolled, so a new world and an old one agree to
the cell:
- the hub and the three first halls, one or two each;
- the domestic halls, what a home's hall holds on the way in (coats, bench, stand) and a table, five of them a porter's
  chair;
- the stone halls, a crate, a pack, a loose stone and a slab; the stone descent, two loose stones at its foot;
- the cistern, its chain over the water; the stacks, their steps;
- the hallway variants by their walls: the plaster ones the domestic set, the ashlar ones the stone set, the back stair
  and the low lintels the coats alone, on the peg rail, pockets only.

The crumbled hall has none. A test holds every plan to the content design's rules (`HouseSets.problems`): on the walked
floor, against a wall, four cells from every door, off the entry's way in, clear of what other systems keep, room in
front, a high shelf only with something to stand on near it, and nothing cut off. In a new world each place gets its
pieces as the builder finishes it (`fresh`), and is marked done. A world built before this gets them by one quiet pass,
a place at a time, while nobody is near enough to see, each place tried once and marked (`settle`). The two share the
mark, so neither runs where the other has, and nothing a reader moved is ever put back or doubled.

**Their hands.** The drawers' rules:
- What is inside is shown to the hand that opened it.
- A high part (the hat shelf, the cabinet's top) answers only a reader standing on something.
- A part underneath (the table's and the slab's undersides) answers only a reader lying under it.
- A yank is heard down the hall (a light noise, 10 blocks) and an eased hand, crouched, is not; a crate's lid rings
  either way.
- The light pieces (stand, pack, steps) and the heavy ones (bench, crate) move as furniture does. The table, cabinet,
  coats, slab, chain, porter's chair and loose stone stay.
- A crouched reader gets under the hall table by a hand on its apron, from the square at any side, and under the slab
  from its open ends: a hand on an end at any height, or on its top from the square at an end. The first time, a reader
  is told there is room under it, on its own, whatever they were told first.
- None of them answers a hand off the House's own ground: a piece copied into a story's strip, with the vestibule it
  stands in, does not open, move or seat anyone there.
- The cistern's chain comes up a pull at a time for each reader (content lines 55 to 57).
- The loose stone stays out until a crouched hand pushes it home ("You push the stone back into its place.").

**The six things**, taken crouched, once by each reader, into the pack, each with a picture of its own
(`tools/draw_house_finds.py`): a dented thimble (the pillar hall's table drawer), a shoehorn (the service landing's bench
lid), a lamp pull (the alcove hall's hat shelf), a flattened piton (behind the stone descent's first loose stone), a
stopped pedometer (the stone crossing's crate) and a lens cap (the stone gallery's pack pocket). A seventh, the knotted
cord, is in the dark (7.4).

**The themed halls** (content lines 51, 52, 58 and 59; nothing comes away):
- The stone crossing's dry fountain answers a bare hand: "Dry. In the dust at the bottom, the marks of fingers that
  felt around in here before yours." After that: "Dry. Your own marks are among the others now."
- A crouched hand goes to the bottom of a laundry basket: the socks, and something small and hard in them.
- From the library steps, or anything stood on, the stacks' third and fourth rows give their two lines in turn. From
  the floor they are bound, as before.

**Rulings made in the build**, each one line of a plan or a list, so cheap to change:
- A drag keeps two cells from a door (`HouseHands.kept`), and a cut counts as a door. Placement keeps the stricter four.
- The crossed galleries and the three vaults get the stone set; the parallel passage and the dividing wall the
  domestic set; the back stair and the low lintels the coats alone.
- The cistern's chain is a wall piece. A hall's piece is never dragged into a home.
- The service landing's set stands along its west wall with its cabinet, so its one bench reaches both high shelves.
  The vaulted hall has no cabinet. The crumbled hall has no plan.
- A hat shelf stands only where something stands to reach it. Where nothing does (the bent and forked halls, the back
  stair, the low lintels) the coats hang from the peg rail, a piece of its own drawn without a shelf. They had been drawn
  with a shelf and a hat that nobody could reach or search (the review's second pass).
- A table's drawer is dealt from the pool the case goods share, after the fragments' own drawers.
- Not built at first: stuck drawers; the lines known to one reader (content 79 on); the laundry's pockets and stool
  (53, 54), because what hangs there is sheets, ticking and towels, with no pocket, and pockets would need new art; the
  gap in the stacks (60), which would need new art too. All but the lines known to one reader are built since (7.5).

### 7.4 Cover, and the hall table (built from answers 2 and 4)

**Sight is the game's own ray.** Holloway and Johnny see a reader only along `hasLineOfSight`, eye to eye
(`HallWalkers.sees`). Cover is a body in the way, not a rule:
- **A linen cupboard** in eight domestic halls: a cut one cell wide and two high in the hall's own wall, behind a door.
  It holds one reader standing. Shut, it hides them from anyone in the hall. It will not shut on two, or on a reader in
  its doorway. Eased shut, crouched, it is not heard; let go, it is a light noise. A crouched hand eases it whatever the
  reader holds: the game would skip a block's own use for a crouched player holding anything, so the door asks for the
  hand, on both sides.
- **A stone niche** in eight stone halls: one cell deep, two high, no door. It hides a reader from anyone two or more
  cells along the hall, never from anyone in front of it.
- **The porter's hood.** A reader sitting in a porter's chair is out of sight from either side, and in plain view from
  the front.
- **Five niches in the dark**, at real dead ends of the dark fork and the dark maze, for a hand only (content lines 61
  to 66). A reader who walks up against the wall there, facing it, is told once of a gap. (The server never sees a
  walker collide: the reader's own game stops them at the wall, so the sign is a body flush with it.) A hand in it finds
  what is there. The first
  holds the knotted cord, taken crouched, once by each reader; after that its ledge is bare. The long dark, the spiral
  and the edge have no dead ends, so none are there.

**What hiding does.**
- **Holloway** writes only what he sees (7.2). Every reader he has seen holds him until warned, bad, or out of his sight
  for 100 ticks (`LOST`); then he backs out. While a reader is lost to him he stands and waits, the crossbow on where he
  lost the reader he lost last of those he is not through with, one he holds a grudge against first (`lostAt`). A
  reader he never saw never holds him. Readers he takes in on one look are taken in alike: whether he was busy is settled
  before the look, so one at his back as he comes in has not come up behind him, whatever order the server lists them
  in. A noise is one he watched made only if he sees its maker as he sees anyone, within his sight for them; from
  farther off it is a noise he comes to see about. Struck by a reader he cannot see, he writes nothing against anyone and sends no
  bolt their way: the crossbow comes up, and he goes.
- **Johnny**, covering or following, keeps after a reader he has had in sight. Lose him and he walks to where he last
  had them (giving up the walk after 240 ticks, `GO`), looks about for 80 ticks (`LOOK`), and leaves. Before he has had
  a reader in sight he comes toward them as before; within 3 blocks (cover) or 7 (follow) of a reader he cannot see, he
  has lost them there. Leaning out from a corner, he loses a reader the same way: once they are gone from his sight he
  gives up the corner and looks for them. Holding a door (help), he looks to the door, not to a reader he cannot see,
  and tells them he is holding it only once he sees them by it; in a doorway he keeps looking the way he was.

**Under the table** (`HouseHiding`; answer 4, only for the one who earned it). A reader lying under a hall table on the
House's own ground with `HID_UNDER` ready is not seen at all, whatever the ray: never by Johnny, and by Holloway only if he
saw them before. It is spent when a walker passes within six blocks and does not find them, so it is spent where it
mattered, never on an empty hall. Up again, they are seen; under again, it is gone. It is held in memory per reader and
dropped on leaving the table, logging out, changing dimension, or the server stopping. Nobody else is hidden by a table.

**More than one reader.** A cupboard holds one, and it is a door like any other: anyone may open it on whoever is inside.
Sight is judged reader by reader. `HID_UNDER` is each reader's own. Each reader's turns at a niche, the fountain, a
basket and a shelf are their own and told to them alone.

**The line.** Every new hand asks `HouseHands.works` and `plain` first, so none of it answers in a story, a story's
annex or a place's strip. `HouseHiding` drops its state on any change of dimension. Nothing here adds a flow into a
story (section 8).

Tests: `gametest/HouseCoverTests` (nine cases, a batch each: the cupboard, the niche, the hood, Holloway backing out,
Johnny searching, Johnny at a corner, the table with and without the deed, the dark niches, a piece off the House's own
ground),
`gametest/HouseSetsTests` (every plan and cut held to the rules, the pieces under a hand, the slab, the pieces put in
once, the themed halls), `gametest/HollowayStandingTests` (eleven cases, among them a blow from a reader he cannot see,
the trusted far down, a group by chain, two readers taken in on his first look, and where he aims at readers lost on one
tick), `gametest/HouseNoiseTests` (among them a noise from farther off than he sees), `gametest/HallWalkerTests` (among
them Johnny holding a door for a reader he cannot see).

### 7.5 The answers of December 21, and what was built from them

Five things were left open. The owner's answers, and what came of each:

1. **Stuck drawers: "Yes, one is fine. Add notes in drawers too."** Built (`827a3763c`). About one drawer in five that
   is dealt from the pool sticks: never a chest's lower drawer, a shelf, a kneehole or a door, and none in the rest
   rooms, where nothing is made to be hard. Which drawers stick is cast once for the drawer where it stands, the same for
   every reader. A standing pull rattles it in its runners, heard as a yank is (10 blocks), and it stays shut; a second
   hard pull by the same reader within 60 ticks bangs it open, heard 14 blocks off, as far as a chair dragged; a crouched
   hand works it open quietly. About one drawer in four that is dealt from the pool holds a folded sheet of the House's
   writing (`HouseMarginalia`): a letter in a desk's or a table's drawer, household notes in a chest's or a bedside
   table's. Each reader finds their own note there, bound to that drawer as a note on a table is bound to its table, read
   and taken the same way, and read only while the drawer stands within reach. Once a reader has taken it, the drawer
   shows them its line alone. A drawer written for its place keeps its line, never sticks and holds no sheet.
2. **Lines that know one reader: "Sounds awful, honestly."** Not built. The owner's reason, on a line like a pillowcase
   slept on as many times as the reader has rested: "a brazen, unsubtle bit of dialogue conveying something nobody could
   discern naturally". Drawer lines keep to what a hand finds there.
3. **The laundry's pockets and stool, and the stacks' gap: "It doesn't need me."** Built (`fb99b9c45`), with new art,
   each picture looked at before it was pushed: the overalls' bib, back, front and seat, and the gap.
   - The overalls hang by their straps against the west wall on the fifth line (`OrdinaryHalls.OVERALLS`), where a towel
     hung; the full lines on either side stay full. They have a shape to aim a hand at and no body to bump into, and they
     swing as the washing does.
   - The pocket at the hips answers from either side: still damp, a split clothespin in it. The bib pocket faces away
     from the way in. From the front it is a plain reach from the floor; from the back it is over the line, and only a
     reader standing on something reaches it (the high slots' rule). Both ways find the same tissue washed into a pellet
     and a coin worn blank. Nothing comes away.
   - The stool moved from under the last line, which nothing high hangs on, to the bay before the overalls' line, four
     cells short of it (`STOOL`, (-2,0,-26)), so the far pocket keeps the placement rule: two to six cells from a piece
     that can be dragged under it, never next to one. A hand drags, pushes or turns the stool as the hall pieces move,
     and a walker puts it aside as he does them. A line is never crossed: a sheet's cell is not empty.
   - One shelf west of the stacks' clearing, level with the reading table and at a hand's height
     (`OrdinaryHalls.GAP`, (-4,1,-12)), faces the clearing with a gap a book left (`SHELF_GAP`). A hand on that face goes
     into it: two lines, the first told in full once to each reader, then shortly. Its other faces are shelf like the rest.

   Rulings, each with what it costs if wrong: the overalls hang on the fifth line and not the last, because the lines
   before the east door and before the far door must stay full curtains (the exploration pass holds them to it); if
   wrong, they hang one line nearer the way in than the content draft put them. The bib faces away from the way in, so a
   reader coming up the corridor meets the back and reaches over the line into the bib pocket only from something stood
   on; anyone may push through the washing to the front and reach it from the floor, as the washing has always let a
   reader through. If wrong, the stool matters less here than the content draft meant.
4. **Barricades: "No to permanent barricades."** Built (`0cc553b23`), as 5.4 drew it. Johnny or Holloway, held 40 of
   his ticks against a piece that moves, puts it a cell aside and goes on, heard as a drag is: to one side of the way he
   was going, else the other, else on ahead, by the rules a reader's hands keep (the same plain ground, never on the
   cells kept by a door, never into one of the four homes, never across the only way through). Never a piece somebody
   is on, in or under, and never onto anybody. A wall holds him as before.
5. **The release: "Use your judgement. Main needs to eventually be updated."** Released as 0.4.824, after a review of
   these three commits (section 9), with main moved up to it once the run on the release is green.

**More than one reader.** A stuck drawer sticks for everyone; each reader's tug is their own, held in memory and dropped
when they log out. Each reader's sheet is their own. The stool is shared like any piece, moved for everyone and never
from under anybody on it. Each reader's turns at the pockets and the gap are their own and told to them alone.

**Proposed after these answers:** rare supplies from the House's caches in drawers (a chalk stub, string for the trail
spool), felt pads that make a dragged piece quiet, and stranger drawer lines deeper down. The owner's answers are in 7.6.

### 7.6 The House's stores, and what still waits

**The stores: "Yes to house's stores."** Built as 0.4.825 (section 2). About one drawer in eight of those dealt from the
pool with no sheet in them keeps a store, and so does every crate the stone halls keep that is not written for its place
(the stone landing's, the arcade's, the bend's and the three vaults'; the crossing's holds its pedometer and no store): a
stub of chalk, the kind the House's caches hold, with sixteen of its sixty-four marks left in it, or a ball of string,
about as often as each other. None lies in a rest room, and a drawer written for its place keeps its own line and no
store. Which parts hold one, and which it is, is cast once for the part, the same for every reader, and goes with the
piece: a crate dragged or shoved keeps its store, as the halls' pieces keep everything in them, because a hall piece's
store is cast and recorded by the cell its place's plan gives it, not the cell it stands in (`HouseDrawers.store`,
`planned`).

The store is told after the part's own line, to the reader whose hand opened it: "Pushed to the back, a stub of chalk,
worn down to the length of a finger." or "Tucked in at the side, a ball of string, wound tight.", and then that nobody
would miss it. Crouched, the reader takes it, once: into the pack, else the hotbar, else the hand that opened the part,
which is always empty, so it always goes with them; after that the part shows them its own line alone.

The ball of string is a thing of its own, drawn new (`tools/draw_house_stores.py`), and a trail spool's to use. Used, it
winds sixty-four steps of trail back onto the first spool in the reader's pack that has run down, never past full, and is
used up (`NavigationItems.Ball`). With no spool, or only full ones, it is kept, and the reader is told why; the hand is
answered either way, so a spool in the other hand is not knotted or cut in its place. It winds in the reader's own world
and on the House's own ground, never in a story: there "The string will not stay on the spool here.", and the ball is
kept.

Rulings, each with what it costs if wrong:
- The string is a ball, not a card of thread or a coil: the House already has the blue thread on its card, the knotted
  cord's coil and the red twine's spool. If wrong, it is one picture to draw again.
- The chalk is the caches' chalk, worn, with no picture of its own, as the children's stub in the feet-up story is.
  If wrong, a found stub is told from a reader's own chalk only by its wear.
- A drawer holds a sheet or a store, never both, so neither crowds the other. If wrong, stores are a little rarer than one
  drawer in eight of all drawers (about three in thirty-two).
- Every crate that is not written for its place holds one, since the crates are what somebody carried in and left. If
  wrong, the stone halls give more than the rooms do.
- The ball winds only where the House's own verbs answer, or out in the reader's own world, never in a story, by the
  owner's rule that nothing goes in. The spool itself still lays line in stories until the owner rules on K1 in
  `docs/NEVER_IN_AUDIT.md`; the ball does not wait on that, since it is the House's own and new. If wrong, a reader whose
  spool runs down in a story winds it again once they are out.
- A ball that cannot wind still answers the hand, so nothing in the other hand is used for that click, food or a shield
  included, not only a spool. If wrong, a reader holding a ball who means to use the other hand's thing must put the
  ball away first.

Tests: `gametest/HouseDrawersTests` (`theHousesStoresKeepTheirRules`, `aStoreIsTakenOnceByEachReader`,
`aBallOfStringWindsOntoTheTrailSpool`), each watched failing first. The wide run after them took every case of the
drawers, sets, cover, noise and hands classes: 39 cases, all passed.

**Review.** A review of the stores in four parts (logic, more than one reader, tests, and text, art and docs), each
finding checked by a second reader, found two faults and two smaller things, all fixed. Each fix to the code has a case
that was watched failing first:
- A crate's store was cast and recorded by the cell the crate stood in, so a crate dragged or shoved a cell held a new
  store, and every reader could take one again, cell after cell. Now a hall piece's store goes by its planned cell
  (`aStoreIsTakenOnceByEachReader` drags the landing's crate and checks both readers find its line alone).
- The ball wound a spool inside a story. Now it winds only on the House's own ground or in the reader's own world
  (`aBallOfStringWindsOntoTheTrailSpool` stands the reader in a story, then in a hall).
- A ball that could not wind answered the hand with a fail, which passes the click to the other hand, so a full spool
  held there was knotted or cut. Now it answers the hand, and nothing else is used (the same case).
- Text: the full pack. A store goes into the pack, else the hotbar, else the hand that opened the part, which is always
  empty, so it is never left behind. This page said a full pack kept it in the drawer.
Two test notes were checked and set aside: the store case's chest and the noise case's stuck drawer are found by rolls
that are fixed at the tests' fixed origin, so they cannot fail until a roll's salt or the origin changes, and then they
fail plainly. The wide run after the fixes took the drawers, sets, cover, noise, hands and House-ground classes: 41
cases, all passed.

**More than one reader.** A store is each reader's own: taken once by each, kept in that reader's own record
(`house_hands_0824`, `Taken`, by the part's place, its cell, a hall piece's planned cell, and the part), and another
reader at the same part finds their own. Nothing one reader takes is taken from anyone else, and a crate moved by one
reader, or shoved by one of the House's own, is moved for everyone with its store still in it, taken by nobody new. The
ball winds onto the spools in its own reader's pack.

**Still waiting on the owner.** The felt pads had no answer, and are not built. For the stranger lines deeper down the
owner asked what they would be; eleven were put to them, for the loose stones, the crates, the packs' pockets, under the
slabs and the dark niches, each something a hand finds and the same for every reader, with a compass that points back at
the door the reader came in by offered as a thing to keep. None is built until the owner picks.

## 8. Found while reading, not changed

Flows that already run into stories, against "never in", were recorded here while reading, then traced through the
code, with a sweep for any nobody had recorded: `docs/NEVER_IN_AUDIT.md`. Of the eight recorded, four are real: the
House's chalk and trail spool; food going off by dimension; story-earned effects with no gate on other stories (the
hunter's tag, the tally counter, the hide smell, the Goatman's haunting, the Mother's follower, the chalk stub, body and
face loss); the courtyard cats fed through the House's stray feeding. Three are not crossings: Johnny bars only the
House's own doors from the House's side; the hotel's hallway is the hotel's own annex; the child's room masks only its
own doorway. The Red Room's bed moves its reader outward, which is allowed. The sweep confirmed 28 more (21 entries once
merged). None was changed: all of them predate this work, and five are stories written to speak to one another, which
needs the owner's word.

Side findings: Holloway's `Run` is always false in a corridor; `GoatmanVignette.forgetRun` and
`HouseExperience.traces` are dead code; whole-state copies on hot paths (Goatman, Holloway, Truant records); the
Mother's hunger is one clock for the whole world; `TallGrass.CAPS` does not check whose cap it is; arrivals are set
down with no collision test; leaving by a door copies chairs into the next place's strip; the hearing had no place
test (fixed in slice 4); a reader can sit in a seat a person of the House is standing in; a dead branch in `HouseCarry.scrape` (no
vanilla monsters exist in the House); the furniture slide and its client drawing have no test; `LowryKeepsakes.use`
takes every mailbox click with no place test.

## 9. Picking it up again

1. Done: the checks owed in 2.1, the held door, slices 1 to 4, the owner's calls and slices 5 and 6.
2. Done: the review of the whole change (correctness, the line at every story, multiplayer, rebuild and saved state,
   tests). Nine findings, each fixed with a test that failed first (`0a6e8d9f5`):
   - The builder's pass now marks a place done, so the pass for older worlds never puts a piece back beside one a
     reader moved (it did, in every new world, the first time nobody was near).
   - The dark niches' gap is told to a reader flush against the wall, facing it. It had waited on a collision the
     server never sees, so it was never told.
   - The room under a table or slab has its own once-told mark; a piece's weight, told first, had kept it unsaid.
   - The linen cupboard and the hall seats answer a hand only on the House's own ground. A cupboard copied into a story's
     strip with its vestibule (the straight and cross halls' far doors) had opened there.
   - The slab takes a crouched reader from its ends at any height and from its top at an end. Only a sliver of its end
     had worked.
   - The tests get under the table by its apron, where a crouched hand lands, not by a low hit no ray can make.
   - Holloway writes nothing against a reader he cannot see, a blow included.
   - From 18 doors down the crossbow is up at the trusted too, until they show their hands, as 7.2 says.
   - Readers within eight blocks of one another, by any chain, are one group, as 7.2 says.

   The review's second pass found twelve more, each confirmed on a second look and fixed the same way:
   - (`2040f7fcb`) A crouched hand holding anything never reached the cupboard's door.
   - (`634bf45bc`) A reader pressed against a piece could not move it, the piece's own body counted as being in the
     way; now only another body is. A turn could swing a piece into a reader; now it never does, and there is no room to
     turn it. The porter's chair turning was heard down the hall; turning is quiet, as the noise row of 5.2 says. The
     umbrella stand's mouth and the pack's pocket answered a hand away from where they are drawn; now the mouth answers
     high or from above, and the pocket low on the pack's right flank. A crouched hand on a laundry basket's copy off the
     House's own ground got the real basket's line; it gets the copy's old line.
   - (`506002cc6`) Johnny leaning at a corner never lost a reader who hid. Holding a door, he watched a reader he could
     not see. Holloway counted a reader at his back as coming up behind him when another reader came first in the
     server's list. A noise from a reader he could not make out, for distance, was taken as one he watched made. With
     two readers lost on one tick, the crossbow went to whichever the server listed last.
   - (`1bb49bc0f`) The coats in the four halls with nothing to stand on were drawn with a hat shelf and a hat.

   The wide run after them took every case of the ten House hands classes (domestic lives, hall walkers, Holloway's
   standing, cover, hands, noise, sets, drawers, abilities, ground) and of the dark, stone and exploration halls: 77
   cases. All passed but one. `HallWalkerTests#hollowayLeavesHisDoorsForFurnitureDraggedOutOfSight` stood its reader at
   the corridor's far end, beyond what Holloway makes out at that depth, and called it plain view; under the sight rule
   the noise was rightly one he came to see about. Its reader now walks within his sight for that step and back after
   (`6df273919`), the assertion unchanged, and the whole walker class with the far-noise case then passed, 9 of 9.

   Rulings on what the checks contested, each with what it costs if wrong:
   - Two of the nine were contested on a second look, and both fixes stand. The slab's ends: a sliver of each end could be
     hit after all, but a crawl that works from the whole end and the top at an end is what a reader expects; if wrong, the
     slab is a little easier to get under than intended. Groups by chain: 7.2's "within eight blocks of one another" was
     read as pairs only; the owner's "the whole group" reads as everyone who came together, so a bad reader in the middle
     of a line costs both ends; if wrong, Holloway is harder on spread-out groups than meant.
   - A cupboard copied off the House's own ground stays a picture rather than a plain door. No hand works a copy, and the
     strip's copy never writes a cell beside a reader, so a copy cannot shut on anyone; if wrong, a copy that somehow shut
     on a reader would hold them, and the fix is to let a copy open as any door does.
   - Left as it is: the under-table tests land the hand on the apron's face by hand rather than by a cast ray.
   - The second pass's rulings: a crouched high grip turns the umbrella stand only from 7/16 to 11/16 up its side, since
     above that is its mouth; if wrong, a reader reaching high on the stand to turn it reaches into it instead. The pack's
     plain front canvas, under the flap, moves the pack; if wrong, a reader meaning to open the pack low drags it. With
     nobody in sight Holloway aims first at the reader he lost last, then at one he holds a grudge against; if wrong, the
     crossbow is on the other's place for the hundred ticks he waits.
   - The wide run's hearing case: its setup was changed, not its assertion, since the sight rule is the design's; if
     wrong, a noise made by a reader he can see down the corridor but not make out would be one he holds against them
     rather than one he comes to see about.

   The review of December 21's three commits (`827a3763c`, `0cc553b23`, `fb99b9c45`) read them through four lenses: what
   the code does, more than one reader, the layout and the client, and the text and art. Each finding was checked a
   second time. Before it began, writing this page turned up one more fault:
   - (`4a3c3690f`) A full-height table (the Formica and the chess tables) with somebody standing up on it was pushed or
     dragged out from under them by another reader, and the walker's shove put it aside from under them. The check for
     a body in the way stopped at the top of the cell, where the feet of a body standing on the top are; it now reaches
     a hair above it.

   The review found four, all minor, each confirmed on the second look; the first lens found none. All four are fixed:
   - (`ee833146e`) The overalls' outline stayed where they hang at rest while the drawn cloth swung as far as 11 pixels
     off it, so a hand aimed at the swung cloth went through it. The outline now follows every stage of the swing as the
     model draws it.
   - (`ee833146e`) The stool, moved by a hand or put aside by a walker, jumped a cell on every client instead of
     sliding. It slides as a light piece does.
   - (`68e40b71c`) A drawer's sheet or a table's note left open by a reader taken out of the House was looked for at its
     place in the world they went to, every tick until it closed, which loads the ground there. The drawer is read last
     now, once the reader is known to be in the House and near it.
   - (`68e40b71c`) A hand on a copy of the overalls off the House's own ground was taken by every client and not by the
     server, which then used whatever the hand held. The server takes it too, as it does for the gap, the stool, the
     basket and the table.

   Rulings, each with what it costs if wrong:
   - The swung outline is cut off at the edge of its block. At the fullest push the cuffs are drawn a few pixels into the
     next cell, and have no outline there; if wrong, a hand aimed at the cuffs alone, over the next cell, finds nothing,
     as before the fix.
   - The stool's slide is checked by compiling only, since no case here runs a client; if wrong, the stool still jumps a
     cell, as before the fix.

   The wide run after these fixes, at `68e40b71c`, took every case of the ten House hands classes, of the dark, stone and
   exploration halls and of the notebook: 134 cases, all passed.

   Done: CI on the head. Run 2291, at `2a8b2b974`, passed all 36 jobs, and main was moved forward to it. Runs 2293 and
   2295 each failed one check that went on before the test host had finished its own work (the light, then loading a
   place from disk); both checks are fixed, and run 2296, at `94da93607`, passed all 36 jobs, and main was moved
   forward to it (2.1). Run 2298, at `82072d65a`, passed all 36 jobs, and main was moved forward to it; main's own run
   2299 there failed the Fallow four minutes case, whose strike started before Harlan's chunk had loaded him. That
   start is fixed in every Fallow strike case (`68898c9aa`, 2.1): run 2300 there passed all 36 jobs, main was moved
   forward to it, and main's own run 2301 passed all 36 as well. Run 2304, at `d577922a5`, with the stores and their
   review's fixes, passed all 36 jobs, and main was moved forward to it.
3. Done: the version. `mod_version` is 0.4.825: 0.4.824 released on the owner's word (7.5), and the stores since (7.6).
4. Open: nothing built waits on anything. The lines known to one reader are not wanted (7.5). The stranger lines deeper
   down wait on the owner's pick, and the felt pads on an answer (7.6). Reading stories 75 to 111 is needed only if more
   abilities are ever wanted.
5. Section 8 and `docs/NEVER_IN_AUDIT.md`: the crossings into stories are reported to the owner, not changed. None was
   added by this work.

Do not read the House again. The maps are current as of `e56393ec2`; line numbers will drift, the findings will not.
None of the three drafts was finished or checked against another, and no map was checked by a second reader: verify
any single claim against the code before leaning on it.

## 10. The notes

`docs/superpowers/specs/2026-12-20-house-hands-notes/`

| File | What it is | State |
|---|---|---|
| `maps/taxonomy.md` | all 273 places by kind and family | whole |
| `maps/census.md` | the own places counted by what stands in them | whole |
| `maps/furniture.md` | the nine furniture movers; what ties the chairs to the homes; risks; the gesture table | whole |
| `maps/search.md` | everything that opens, reads or takes; the saved state each uses | whole; its writer did not sign it off |
| `maps/crawl.md` | the three crawls; why hiding needs a state | whole |
| `maps/doors.md` | dealt doors, real doors, listening, wedges, what shows at a door | whole; its writer did not sign it off |
| `maps/threats.md` | who is in the House, how each perceives, who hears what | whole |
| `maps/infra.md` | tests, groups, hints, client, CI limits | whole |
| `maps/bleed.md` | what leaves a story today; where records live; the gates | whole |
| `maps/vignettes-1.md` | stories 1 to 37: the body's verb, the record, a proposal | whole; its writer did not sign it off |
| `maps/vignettes-2.md` | stories 38 to 74, one by one | all 37 written; no closing table |
| `designs/a-lean.md` | the least that works | sections 1 and 2 of 10 (the idea, the line and its list) |
| `designs/a-hands.md` | from the reader's hands | sections 1 to 3 of 10 (the idea, the line, each verb) |
| `designs/a-content.md` | what stands where | sections 1 to 5 of 10 (pieces, placement, drawers, lines, old worlds, stakes) |
| `held-door-test.diff` | the test for 6.2 | written, not yet compiled (6.2) |

Never written: a draft from the side of the code's systems, a draft from the side of stakes, stories 75 to 111, a
critique of B, and any judging between drafts.

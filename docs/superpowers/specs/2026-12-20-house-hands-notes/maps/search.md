# search: opening and searching furniture, and finding text and objects, in the House's own places

Assignment "search". Read-only research in `/home/user/the-oldest-house` on 2026-12-20.
Nothing in the repository was changed; no gradle, build, test or game was run; no mutating git command was run.

Path shorthand used throughout (all relative to the repo root):

- `house/X.java` = `src/main/java/io/github/knaitoe/theoldesthouse/house/X.java`
- `labyrinth/X.java`, `gametest/X.java`, `journal/X.java`, `client/X.java` likewise
- `TheOldestHouse.java` = `src/main/java/io/github/knaitoe/theoldesthouse/TheOldestHouse.java`
- `data/...` = `src/main/resources/data/the_oldest_house/...`

Line numbers were checked with `cat -n` / `grep -n` on the working tree on 2026-12-20. Lines in this code base are very long,
so one line number often covers a whole method.

**The tree moved while this job ran.** Two commits landed on 2026-12-20 after most of the reading was done:

- a73fdf0c9 (15:13 UTC) "The House's own ground: one line between the House and every story": new `labyrinth/HouseGround.java` (84 lines)
  and `gametest/HouseGroundTests.java`.
- e56393ec2 (15:19 UTC) "What a story leaves in a reader's hands: a record of deeds earned in stories and spent once in the House":
  new `labyrinth/HouseAbilities.java` (171 lines) and `gametest/HouseAbilityTests.java`, two lines added to
  `labyrinth/WitnessAccount.java` (:280-281) and a few to `labyrinth/AccountAfterwards.java` (:35-36).

Both are read and included here (sections 6.4 and 9). They touch no other file cited in this map, and every line number below is
for HEAD e56393ec2. At 15:33 UTC the working tree also held uncommitted edits by the other job, in
`gametest/HallWalkerTests.java` and `gametest/HouseAbilityTests.java` only. Both new classes cite `docs/HOUSE_HANDS_0_4_824.md`,
which does not exist in `docs/` yet.

Path correction to the brief: there is no `house/HouseRead*.java`. The House-read files are `labyrinth/HouseRead*.java`
(22 files, about 4,100 lines). `HouseRead.drawnTo` is at `labyrinth/HouseRead.java:44`.

---

## 0. What was read, and what was not

Read fully: `labyrinth/DomesticSearch.java` (126 lines), `labyrinth/UncannyFurnitureBlock.java` (73),
`labyrinth/DomesticRegistry.java` (40), `labyrinth/DomesticRecordBlock.java` (52), `labyrinth/DomesticRecordBlockEntity.java` (42),
`labyrinth/DomesticLives.java` (250), `labyrinth/DomesticFittingBlock.java` (130), `labyrinth/DomesticFridge.java` (50),
`labyrinth/VignetteInteriorBlock.java` (80), `house/HouseKeeping.java` (561), `house/HouseholdFurnitureBlock.java` (84),
`house/HouseFurnishings.java` (134), `house/HouseMarginalia.java` (108), `house/HouseCorrespondence.java` (304),
`house/CorrespondenceTexts.java` (149), `house/MarginaliaTexts.java` (139), `house/HallNotes.java`, `house/SolitaryHand.java`,
`house/HouseRemarks.java` (24), `house/HomeLetters.java` (86), `house/HomeBelongings.java` (289), `house/HouseNotes.java` (82),
`house/HouseExperience.java` (151), `house/ExpeditionInquiry.java` (160), `labyrinth/MiniatureNotes.java` (334),
`labyrinth/Keepsakes.java` (540), `labyrinth/Artifacts.java` (430), `labyrinth/QuietRooms.java` (323), `labyrinth/QuietNotes.java` (68),
`labyrinth/LowryKeepsakes.java` (108), `labyrinth/ZampanoCabinetBlock.java` (45), `labyrinth/ZampanoDrawers.java` (108),
`journal/ZampanoLeaves.java` (120), `journal/ZampanoLeafItem.java` (34), `labyrinth/TetherClip.java` (the `acts` gate),
`labyrinth/HouseRead.java` (94), `labyrinth/HouseReadProse.java` (132), `labyrinth/HouseReadTexts.java` (45),
`labyrinth/HouseReadWardrobe.java` (109), `docs/ZAMPANO_DRAWERS_0_4_178.md` (137), `docs/NOTES_AND_FURNITURE_0_4_21.md`,
`docs/superpowers/specs/2026-12-07-hallway-notes-design.md`, and the three catalogues under `data/correspondence/`
(`letters.json`, `hall_notes.json`, `novel_sources.json`, parsed with a script).

Read in part (the parts that place furniture, containers or text): `house/HouseInteriors.java` (733), `house/HouseBuilder.java`,
`house/HouseMemory.java`, `house/HouseShiftEffects.java:459-493`, `house/HouseRemembers.java` (header and API),
`labyrinth/MotherCollection.java` (API), `labyrinth/LabyrinthDomestic.java`, `labyrinth/LabyrinthLighting.java`,
`labyrinth/LabyrinthHalls.java`, `labyrinth/LabyrinthCampsite.java`, `labyrinth/PlaytestScenery130.java`,
`labyrinth/DomesticContinuity.java`, `labyrinth/FeetUpRooms.java`, `labyrinth/FoldingRooms.java`, `labyrinth/WindowCleaner.java`,
`labyrinth/FamiliarRoom.java`, `labyrinth/LabyrinthData.java` (state API), `labyrinth/LabyrinthPlace.java` (kinds), `labyrinth/DomesticChairs.java`,
`house/HouseSitting.java` (the dispatch).

Not determined (said again where it matters):

- Whether the bare vanilla barrels and chests in the other GRAY builders (list in section 5.3) are ever filled by code I did not read.
  In the lines I read they are placed empty.
- What `FoldBlock` (SIDEBOARD), `SettlingBlock` (CABINET), `HazardBlock` (LOCKER_WALL), `HouseReadPropBlock` (CABINET, VANITY) and
  `house/TractHouseBlock.java` (WALL_CABINET, counters) do when clicked. I did not read their use methods.
- Whether the staircase "leak rooms" (`labyrinth/StaircaseHouseholdRooms.java:13-17`) count as House or as vignette. They are not
  `LabyrinthPlace` entries.
- A complete per-place count of every furniture block in all 153 GRAY places. Section 5 covers the hall family, the quiet rooms,
  the mazes, the homes, the manor and the GRAY places a grep for drawer-bearing kinds turned up.

---

## 1. The short answer

1. There is exactly one "search a drawer" verb in the House today: `DomesticSearch.handle` (`labyrinth/DomesticSearch.java:55-104`).
   It works on 8 pieces of furniture (16 drawers) and 4 wardrobe tops, all inside the four "homes" of `DomesticLives`.
   A world builds one home (one chance in four of a second) and keeps it sealed until the halls have been passed ten times.
   So in most worlds the verb exists in one small flat, late.
2. Everything else in the House that looks like a drawer or cupboard is one of three things:
   - a look-only open/shut toggle on shared block state that gives nothing (`UncannyFurnitureBlock` doors, `VignetteInteriorBlock` cupboards,
     `DomesticFittingBlock` boxes and closets);
   - a real vanilla container standing in for a cupboard or drawer (barrels, chests; shared and finite);
   - inert `HouseholdFurnitureBlock` (CHEST_OF_DRAWERS, BEDSIDE_TABLE, WALNUT_DESK, READING_DESK): the block has no use method and no
     open state at all (`house/HouseholdFurnitureBlock.java:25-32`, no `useWithoutItem` in the file). Three event handlers give a few of them
     a use: the manor hall's one chest of drawers and hall stand (`HouseKeeping.use`), any desk for a reader with hallway papers
     (`ExpeditionInquiry.use`), any mailbox (`LowryKeepsakes.use`).
3. Text is found in the House on paper, not in furniture: `NoteSurfaceBlock` papers lying on cupboards, desks and tables (per reader,
   bound from a fixed catalogue of 193 notes), quiet-room notes (per reader), lecterns (shared), `DomesticRecordBlock` papers in the homes
   (shared finite originals), and the manor study's letters (per reader).
4. The House already owns enough text and objects to fill drawers without a new corpus. The strongest candidates, all per reader:
   the correspondence catalogue through `HouseCorrespondence.bind` (a drawer position can be a "surface"), the eight unused household
   scraps in `MarginaliaTexts.interlude` (two are about drawers), the unused second-person lines of `HouseExperience.traces`,
   the outcome phrases of `MiniatureNotes.PHRASES`, the reader's own left-behind items (`HomeBelongings`, `HouseKeeping`), and the
   owner-marked keepsakes and artifacts from vignettes. Section 6 has the table.
5. The code already has the multi-reader drawer pattern the plan needs, in two places: `ZampanoDrawers` ("which drawer stands open is
   the one thing the readers share; each reader pulls their own copy", `labyrinth/ZampanoDrawers.java:24-30`) and the 0.4.824 rule in
   `DomesticSearch` ("a keepsake is taken by one reader, not by the world. The House keeps a copy for everyone who looks.",
   `labyrinth/DomesticSearch.java:86`). Neither can simply be switched on elsewhere: the first lives inside a vignette and stays
   there under the owner's rule, the second is hard-wired to the homes (section 4).
6. The line between the House and every story now exists in code, as of today: `HouseGround` (`labyrinth/HouseGround.java:14-28`,
   "Everything the House lets a reader's hands do in its own halls and rooms asks here first"). So does the record for part B:
   `HouseAbilities` (`labyrinth/HouseAbilities.java:19-37`). **No furniture, drawer, paper or container mechanic calls either yet.**
   The only callers are `HouseAbilities` itself, `WitnessAccount` and `AccountAfterwards`. `DomesticSearch` still tests only
   "INTERIOR and inside a home footprint".

---

## 2. The right-click dispatch, and who else answers a click on furniture or paper

### 2.1 The dispatch

`house/HouseSitting.java:137-153`, registered by hand at `TheOldestHouse.java:156` (default priority). Package names are shortened
here and the last branch is abridged:

```java
public static void onRightClick(PlayerInteractEvent.RightClickBlock event) {
    if (event.getLevel().isClientSide() || event.getHand() != InteractionHand.MAIN_HAND
            || !event.getItemStack().isEmpty() || !(event.getEntity() instanceof ServerPlayer player)) return;
    if (ServiceCut.handle(player,event.getHitVec())
            || DomesticSearch.handle(player,event.getHitVec())
            || DomesticChairs.handle(player,event.getHitVec())) {
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        return;
    }
    if (player.isShiftKeyDown()) return;
    if (looseChair(event.getLevel().getBlockState(event.getPos()))) return;
    if (sit(player, event.getPos())) { ...cancel... }
}
```

Consequences for any new drawer verb hung on this dispatch:

- It only runs server side, for the main hand, with an **empty** hand (`!event.getItemStack().isEmpty()` returns, :139).
- Order matters: `ServiceCut` (a maze latch, `labyrinth/ServiceCut.java`), then `DomesticSearch`, then `DomesticChairs`, then sitting.
  Whatever returns `true` cancels the event, so the block's own `useWithoutItem` never runs.
- A crouched click that no handler takes does nothing further here (:147). `DomesticSearch` uses crouch for "take"
  (`labyrinth/DomesticSearch.java:91`), `DomesticChairs` uses crouch for push, turn and crawling under a table
  (`labyrinth/DomesticChairs.java:42-43,52`).
- The dispatch does not itself test `event.isCanceled()`. Several other handlers do (for example `ExpeditionInquiry.use`,
  `HomeLetters.interact`). Whether the event bus still delivers an already cancelled event to this listener was not checked, so
  the order between this dispatch and the other default-priority handlers in 2.2 is not established here.

### 2.2 Other RightClickBlock handlers that touch furniture, containers or paper in the House

| Handler | Where | Priority | Fires on | Gate | Ref |
|---|---|---|---|---|---|
| `HouseKeeping.use` | manor hall | default | `HOUSEHOLD_FURNITURE` at exactly `origin.offset(STAND)` of kind HALL_STAND, or exactly `origin.offset(DRAWERS)` of kind CHEST_OF_DRAWERS | INTERIOR, not spectator; any hand item (cancels both hands, acts on main hand) | `house/HouseKeeping.java:327-341` |
| `ExpeditionInquiry.use` | any WALNUT_DESK or READING_DESK | default | desk within 5 blocks when the reader's inquiry record has `Books` | INTERIOR; returns early if the event is already cancelled; no empty-hand check for the desk branch | `house/ExpeditionInquiry.java:36-39,65-71` |
| `LowryKeepsakes.use` | any HouseholdFurniture MAILBOX | default | every click on a mailbox (cancels) | no place or dimension gate | `labyrinth/LowryKeepsakes.java:55-63` |
| `HouseMarginalia.onRightClick` | any `NoteSurfaceBlock` | (registered by hand) | paper within 5 blocks | INTERIOR, alive, not spectator; no place gate | `house/HouseMarginalia.java:52-64` |
| `QuietRooms.click` | the five rest rooms' note positions | HIGH | the note block of that room | resolves the place from the position | `labyrinth/QuietRooms.java:121-126` |
| `HomeLetters.interact` | manor study lectern at `origin.offset(10,1,22)` | HIGH | only while the lectern holds no book; empty hand reads, a written book in hand replies | `HouseExperience.inManor` | `house/HomeLetters.java:28,34-43` |
| `HouseMemory.onRightClickBlock` | manor chests and barrels | (by hand, `TheOldestHouse.java:302`) | first opening of a container that still has its loot table | manor | `house/HouseMemory.java:30-39,144` |
| `Keepsakes.jukebox` | jukeboxes | LOWEST | | | `labyrinth/Keepsakes.java:271` |
| `LiteraryVignettes.click` | vignette interactions | LOWEST, skips cancelled | | vignette | `labyrinth/LiteraryVignettes.java:289` |
| `HotelVignette.click` | hotel | HIGHEST | | hotel | `labyrinth/HotelVignette.java:291` |
| `HouseTransitionEvents.onRightClickBlock`, `LabyrinthDoors.onRightClickBlock` | doors | HIGH / default | | | `TheOldestHouse.java:173,206` |

What this means for a drawer verb on `HouseholdFurnitureBlock`:

- WALNUT_DESK and READING_DESK already open "Your hallway papers" for a reader who holds hallway originals
  (`house/ExpeditionInquiry.java:67-70`, chat line "Lay your original hallway papers together here. You can take them back whenever you leave.").
  A desk drawer verb in the dispatch would race this handler; both are default priority and `ExpeditionInquiry.use` honours a prior cancel (:66).
- The chest of drawers by the manor's front door is the reader's own luggage drawer ("Kept for you", `house/HouseKeeping.java:406`).
  It must stay out of any general "search a chest of drawers" verb.
- A MAILBOX click is always swallowed (`labyrinth/LowryKeepsakes.java:60`).

---

## 3. Every existing mechanic, one by one

Summary table first; details follow in 3.1 to 3.14. "Shared" means world or block state that every reader sees and that one
reader's action changes for all. "Per reader" means saved under the reader's UUID.

| # | Mechanic | Where it works | Input | State | What the reader gets | Voice |
|---|---|---|---|---|---|---|
| 3.1 | `DomesticSearch` drawers and wardrobe tops | The four homes only (in STRAIGHT_HALL, BENT_HALL, CROSS_HALL), once built and unsealed | Empty main hand, right-click a BEDSIDE or DESK (upper or lower half of the face), or the top of a WARDROBE while standing on something; crouch to take | Text: none saved. Keepsake taken: per reader. Bookcase passage: shared, once | One line of text in chat; for 8 of the 20 spots a keepsake item; in the students' flat a bookcase slides and opens a way | The House describing what is there: a noun phrase and one telling detail; then two short second-person lines |
| 3.2 | `UncannyFurnitureBlock` doors | Wherever the block stands; no place gate | Right-click within 4 blocks | Shared `OPEN` block state | Nothing | None |
| 3.3 | `DomesticFittingBlock` boxes, closets, fridges | The homes | Right-click; the point touched picks the part | Shared `STAGE` block state | Fridge: real food, each shelf once for whoever is first. Others: nothing | Item names and one-line lore in the household's own hand |
| 3.4 | `VignetteInteriorBlock` cupboards | Wherever the block stands; in GRAY only the homes | Right-click | Shared `ACTIVE` block state | Nothing | None |
| 3.5 | `DomesticRecordBlock` papers | The homes | Right-click within 5 blocks; "Take Book" | Shared finite original in a block entity | A book to read; the first taker removes it for everyone | Residents' own first-person hands |
| 3.6 | `HouseKeeping` chest of drawers and hall stand | Manor front hall, two exact positions | Right-click | Per reader (`Map<UUID,Keep>` in its own SavedData) | The reader's own outside things back; one thing kept on the stand | The House, second person, grey italic on the action bar |
| 3.7 | `NoteSurfaceBlock` papers (the correspondence) | Papers on cupboards, desks and tables in the manor, JUNCTION, the halls, QUIET_ROOM, fragments, maze recesses | Right-click within 5 blocks; "Take Book" once | Per reader record; the paper itself is shared scenery | One note per paper per crossing, from a 193-note catalogue; may take their own copy once | Letters between fictional people; some address the reader as "you" |
| 3.8 | Quiet-room notes and caches | QUIET_ROOM and the four other rest rooms | Right-click the note; open the barrel | Note: per reader (rest counter). Cache: shared vanilla barrel, never restocked | A note (cannot be taken); a little food | Earlier travellers, first person, plain |
| 3.9 | Manor containers | The manor | Open a barrel, chest, lectern, chiseled bookshelf | Shared vanilla loot; `HouseMemory` remembers first contents by position | Vanilla household items; sometimes one common thing put back | None (items only) |
| 3.10 | `HouseNotes` in manor bookshelves | Manor chiseled bookshelves | Take the book from the shelf | Shared, gated by world state | One of 8 Navidson notes | Will's and Karen's hands |
| 3.11 | `HomeLetters` | Manor study lectern; reply goes into the study barrel | Empty hand reads; a written book in hand replies | Per reader keys in `house_experience_0427`; the reply barrel is shared | Six letters, one per stage; take each once | Karen Green to Will |
| 3.12 | `HomeBelongings` | EXPLORER_CAMP cache barrel, then the manor | Put a carried item in the camp cache | Per reader | The same item laid out in the manor after the next return | None |
| 3.13 | Lowry mailbox | Manor porch mailbox (any MAILBOX block) | Walt's letter in the main hand | Per reader | A flag that stays up for a House day | The House, second person, action bar |
| 3.14 | Other GRAY caches and lecterns | JUNCTION, EXPLORER_CAMP, FAMILIAR_KITCHEN, BLIND_STRETCH, QUIET_READING | Open / read | Shared | Food, torches, chalk; a note on a lectern | Tom; "An electrician" |

For contrast, three things that live inside vignettes and must not be mistaken for House mechanics: Zampanò's filing cabinets (3.15),
the courtyard archive's reader files (3.15), and the miniature cards (3.16).

### 3.1 `DomesticSearch` (the only search verb)

File `labyrinth/DomesticSearch.java`, 126 lines. Added in commit 8924362f7 ("Animate furniture moves, let players search eight pieces
of furniture and save the students' bedroom passage"), made per reader in commit 424bd8cc5 ("Homes: own keepsake items, a take for
each reader, and hands that matter"). No doc under `docs/` mentions `DomesticSearch` or 0.4.824 (git grep found nothing).

Gates, in order (`handle`, :55-104):

1. The block is an `UncannyFurnitureBlock`; the reader is alive, not a spectator, not riding; the level is exactly
   `HouseDimensions.INTERIOR`; within 4 blocks; **main hand empty** (:57-58).
2. Kind: a WARDROBE hit at 1.35 blocks or more above the block's base counts as "high" (the wardrobe top); otherwise the kind must be
   BOOKCASE, BEDSIDE or DESK (:59-61).
3. The House origin exists (:62).
4. The clicked cell, relative to the base of one of the four home halls, is on floor level (`r.getY()==0`) and inside that home's
   footprint (:63-65).
5. The home is built and not sealed: `tag.getBoolean(key)` and no `key+":join"` in the shared tag `domestic_lives_0128` (:66-67).
6. BOOKCASE branch (:68-73): only in the students' flat, only the bookcase at `CASE=(19,0,-14)` (:17), only once (`key+":passage"`,
   shared). `open` (:106-125) slides the bookcase one block north and removes four wall-paper blocks behind it. If something is in
   the way: "The bookcase catches on something." (:70).
7. The clicked cell must be a planned piece of that home, with the same block and kind (`DomesticLives.plan(home)`, :74-75).
8. Upper or lower drawer: hit height 0.5 or more above the base is "upper" (:76).
9. Wardrobe top needs height: if the reader is not on the ground, or their feet are less than 0.42 above the wardrobe's base:
   "Your fingers brush the paper on top. You need something to stand on." (:77-79). This is the one place where search depends on
   the drag verb (drag a chair over, stand on it).

Contents:

- `contents(r, upper)` (:33-54) is a `switch` on the relative X of the piece (and Z for the two desks at x=15).
- The wardrobe-top table (:80-85) is a `switch` on `home.id()`, with the family's two wardrobes told apart by `r.getX()==-18`.

| Home | Piece (relative cell) | Upper drawer | Lower drawer |
|---|---|---|---|
| family | BEDSIDE (-19,0,-19) | "A school envelope marked BEN. Something rattles in it." keepsake `first_tooth` (:35) | "Leah drew everybody on the inside of the drawer. You have to pull it all the way out to see Dad." (:36) |
| family | BEDSIDE (-16,0,-19) | "Two sets of shoelaces. The ends have been stiffened with nail polish." (:37) | "A pair of new shoes, split at both heels with a kitchen knife." (:38) |
| students | DESK (15,0,-14) | "A scrap in the runner reads, “Eli, shove the bookcase up against the red bed. I’ve locked myself out again. — M”" (:40) | "Four little brass wheels. One still has a twist of red carpet wound round it." (:41) |
| students | DESK (15,0,-8) | "A record shop punch card. One more stamp for a free single." keepsake `punch_card` (:42) | "Someone’s tried to cut a key out of a library card. The end snapped off." (:43) |
| drinker | BEDSIDE (-7,0,-34) | "A brass clapper from a bicycle bell." keepsake `bell_clapper` (:44) | "A roll of photographs. In every one Martin’s running alongside the bike." (:45) |
| drinker | BEDSIDE (-5,0,-25) | "A bus timetable folded down to the last run on Sunday." (:46) | "A little pair of gloves. Black grease across both palms." (:47) |
| grandmother | BEDSIDE (-17,0,-6) | "A paper twist of blue thread." keepsake `blue_thread` (:48) | "A tin of spare buttons. Each is sewn to a scrap of the coat it came from." (:49) |
| grandmother | BEDSIDE (-15,0,-3) | "An old hearing aid. The battery’s in a saucer beside it." (:50) | "Ada kept the worn cuffs. There’s enough good cloth on the inside to turn them." (:51) |

| Home | Wardrobe (relative cell) | On top |
|---|---|---|
| family | (-18,0,-21) | "A birthday card, addressed in pencil and never signed." keepsake `birthday_card` (:82) |
| family | (-15,0,-16) | "A school portrait with the proofs still attached." keepsake `school_portrait` (:83) |
| drinker | (-3,0,-35) | "A photograph of Kit with both hands off the handlebars." keepsake `kit_photograph` (:81) |
| grandmother | (-15,0,-7) | "A brown paper pattern for a child's winter coat." keepsake `coat_pattern` (:84) |

Totals: 8 searchable pieces with 16 drawers, 4 wardrobe tops, 8 keepsakes (4 in drawers, 4 on wardrobe tops). The students' flat has no
wardrobe (it has a `DomesticFittingBlock` closet), so it has one keepsake; the family has three; the drinker and the grandmother two each.

What the reader gets and how it is said (:86-101):

- A drawer with no keepsake: its line, in chat, plain (`p.displayClientMessage(Component.literal(line),false)`, :99). Nothing is saved,
  so it reads the same every time and for every reader.
- A drawer with a keepsake, not crouching: the line plus " Nobody would miss it. Crouch, and it is yours." (:97).
- Crouching: the item goes into the inventory, "You take it with you." (:95); if there is no room, "Your hands are full." (:96).
- Already taken by this reader: "You have already emptied this one." or, on a wardrobe, "You have already taken what was up here." (:89).
- Sound for everyone near: `WOODEN_TRAPDOOR_OPEN`, quiet, pitched higher for the upper drawer (:100).
- The two "you cannot yet" lines go through `PuzzleRooms.say`, which is grey italic on the action bar
  (`labyrinth/PuzzleRooms.java:179`); the findings go to chat. There is no drawer-open look: the block state does not change.

State:

- Per reader: `taken = key+":drawer:"+r.asLong()+":"+upper+":"+p.getUUID()`, a boolean inside the one shared tag `domestic_lives_0128`
  (:87, :94). The comment at :86 is the rule: "0.4.824: a keepsake is taken by one reader, not by the world. The House keeps a copy for
  everyone who looks."
- Shared: `key+":passage"` (the bookcase, :72), and the moved blocks themselves.
- The tag is read whole and written whole: `data.state(STATE)` returns a copy of the entire tag (`labyrinth/LabyrinthData.java:555`),
  `setState` writes it back (:623).

The keepsakes (`labyrinth/DomesticRegistry.java:29-36`): eight plain items `domestic_<name>`, `stacksTo(1)`, no owner mark, no lore,
no effect. Class doc (:13): "Ordinary household fabric and handled objects; no loot, quest or Witness source." Names
(`src/main/resources/assets/the_oldest_house/lang/en_us.json:2616-2623`): "Ben’s First Tooth", "Mara’s Punch Card",
"Kit’s Bell Clapper", "Ada’s Blue Thread", "Photograph of Kit", "Unsigned Birthday Card", "School Portrait", "Coat Pattern".
Being in the mod's namespace they count as House-made for the hall drawer (`house/HouseKeeping.java:140-146`).

Tests: `gametest/DomesticLivesTests.java:112-133` drive the desk at `flat.offset(15,0,-8)` through `gameMode.useItemOn` with an empty
hand: "inspection leaves the card in place", "a reader takes the punch card itself, not a renamed sheet of paper", "the same reader
cannot take it twice", "another reader still finds their own card after reload", "the first reader's take is remembered across the
reload". No test reads the drawer lines for forbidden words.

Related one-time instruction lines (`labyrinth/DomesticChairs.java:16-18`), told once per reader with the flag `chairs_told:<uuid>`
in the same tag, in grey italic chat: "It is light enough to drag. A hand on it brings it toward you. Crouched, a low grip pushes it
away and a grip on the back turns it." and "There is room under a table for someone crouched at its edge. The furniture round it can
be dragged."

### 3.2 `UncannyFurnitureBlock` doors

`labyrinth/UncannyFurnitureBlock.java`. Class doc (:17): "Fitted, native-scale furniture. Opening a door never creates food or changes an
account." Kinds at :21-25. `opens()` (:29) is CABINET, FRIDGE, SIDEBOARD, WARDROBE, MAILBOX; `switches()` (:30) is DESK_LAMP.
`useWithoutItem` (:59-72) cycles the shared `OPEN` property within 4 blocks, refuses to swing a door into a living body (:64-67), plays
a quiet iron-door sound, and gives nothing. No place gate, so it behaves the same in a vignette and in a hall.

DESK, BEDSIDE and BOOKCASE do not open; their drawer fronts are drawn in the shape only (`labyrinth/UncannyFurnitureShapes.java:32,37`).
A WARDROBE is one block with a two-block-tall shape (:36 there), which is why the wardrobe-top test in `DomesticSearch` is "hit height
at least 1.35 above the base".

Where it stands in GRAY places: the four homes (`labyrinth/DomesticLives.java:91-138`), one FRIDGE each in STRAIGHT_HALL at (-3,0,-20) and
CROSS_HALL at (-10,0,-9) (`labyrinth/DomesticContinuity.java:23-24`), and QUIET_ROOM, where none of the pieces open (ARMCHAIR x3,
COFFEE_TABLE, BOOKCASE x2, COUNTER x3, SHELF x2, CUP; `labyrinth/PlaytestScenery130.java:48-61`). Elsewhere it is vignette furniture
(`labyrinth/UncannyRooms.java`, `labyrinth/DinerDetails.java`).

### 3.3 `DomesticFittingBlock` and `DomesticFridge`

`labyrinth/DomesticFittingBlock.java`. Class doc (:20): "The point touched selects an actual cup, bottle, tonearm or knob. State lives in
the chunk." `useWithoutItem` (:59-117) works within 4 blocks, has no place gate, and changes the shared `STAGE` property:

- PACKED_CLOTHES, BOOK_BOX, BOTTLE_RETURNS open and shut (:74); CLOSET_LOWER / CLOSET_UPPER open and shut together (:75, :104-111);
  DESK_REMNANTS and the two photographs toggle (:76, :78). Nothing is found in any of them.
- The four fridges (:81-88): a shut fridge opens; in an open one "the food on the shelf touched is taken, once" (comment :79-80);
  the food goes to whoever clicked first, and a bit in `STAGE` records the empty shelf for everyone.

`labyrinth/DomesticFridge.java` doc (:13): "The food is real and there is only what is there: each shelf's is taken once, by whoever opens
the door first, and nothing is put back." `food(kind,shelf)` (:27-47) gives real vanilla food with a household name and one line of lore,
for example "Sandwiches" with "In cling film. A strip of tape: LEAH - NO EGG." (:30).

This is the House's existing hit-point-addressed furniture: `local(s,at,hit.getLocation())` (:63) turns the hit into a position on the
piece, the pattern a "which drawer" test needs.

### 3.4 `VignetteInteriorBlock` cupboards

`labyrinth/VignetteInteriorBlock.java`. Class doc (:19): "Ordinary usable furnishings. Native saved states; no extra narration, loot or
personal story gates." `usable()` (:34-38) lists the kinds that toggle the shared `ACTIVE` property (presses, cupboards, larders, file
drawers, sinks, lamps, a sewing basket). `interact` (:63-78) plays a barrel sound; no place gate; gives nothing. In GRAY places it is
only in the homes: HOLIDAY_LARDER and TRAILER_CUPBOARD kitchen runs, TOY_CUPBOARD, SEWING_BASKET
(`labyrinth/DomesticLives.java:94,99-100,114-115,124-125,135,137-138`).

### 3.5 `DomesticRecordBlock` papers

`labyrinth/DomesticRecordBlock.java`: class doc (:18) "A finite household paper, drawing, photograph or inscription. No personal quest
state." Kinds NOTE, DRAWING, PHOTO, AWARD, RECIPE, FAMILY_DRAWING, COUPLE (:21). `useWithoutItem` (:46-51) opens the paper within
5 blocks; no place gate.

`labyrinth/DomesticRecordBlockEntity.java`: class doc (:15) "The exact shared original lives in the chunk; taking it leaves an empty mount
permanently." `seed` (:21) puts the stock original in once; `PaperMenu` (:28-41) is a lectern-style menu whose "Take Book" button (:35-37)
calls `take()` (:25), which empties the block entity and sets `PRESENT=false`. **Shared and finite: the first reader to take it removes
it for everyone.**

`labyrinth/DomesticStories.java`: class doc (:10) "These lives can be pieced together in any order. Nothing is a solution or a compulsory
account." 15 papers (family 3, students 3, drinker 6, grandmother 3), seeded by `seed` (:46). Written in the residents' own hands; they
name colours and one age ("Leah, age 7", :20), which is a resident's writing, not the House's.

### 3.6 `HouseKeeping`: the manor hall's chest of drawers and hall stand

`house/HouseKeeping.java` (561 lines), SavedData `the_oldest_house_keeping` (:82). The class doc ends (:78) "Each reader sees only their
own thing on the stand."

- Positions: `DRAWERS=(HALL_MIN_X,1,FRONT_DOOR_Z+2)` (:85), `STAND=(HALL_MIN_X,1,FRONT_DOOR_Z+1)` (:88). Placed by
  `house/HouseInteriors.java:210-214`.
- `use` (:327-341) answers only those two blocks. The chest of drawers opens `Drawer`, a `ChestMenu` titled "Kept for you" (:404-414);
  `retrieve` (:436) hands things back: "Your things are back where you carried them." / "What would not fit is still in the drawer." (:457).
- State: `Map<UUID,Keep>` (:109, :122), one `Keep` per reader with `drawer`, `loose` and `carried` lists. The block holds nothing;
  each reader's view is their own (`View`, :473).
- What it holds: what the reader carried in from outside. `houseMade` (:140-146) and `allowed` (:155) decide what may go further.
- Lines (:90-97), spoken by `say` (:537) in grey italic on the action bar: "What you brought in goes no further than the end of the hall.
  The hall stand keeps one thing for you."; "Not past the hall: the House has put your own things away in the chest of drawers by the
  front door."; "The hall stand is empty. One thing left on it goes with you to the last door."; "You leave the %s on the hall stand.
  It will be in your hand at the last door."; also :268 "Your own things from the chest of drawers are with you again." and :532
  "The House takes it back to the chest of drawers in the front hall."

This is the House's own voice for furniture: second person, present tense, plain, short, no feeling named.

### 3.7 `NoteSurfaceBlock` papers: the correspondence (letters, the six stories, The Solitary Hand)

This is where almost all found text in the House's own places comes from.

**The block.** `house/NoteSurfaceBlock.java:21`: "Paper lying on an existing surface; its native book menu belongs to the individual
reader." It carries a `THREAD` property: HOUSEKEEPING, CALLS, ROOM or POEMS (`house/HouseMarginalia.java:27-28`).

**Where papers lie.** `HouseFurnishings.paper` (`house/HouseFurnishings.java:26-30`) puts one on a bare furniture top;
`keepPaper` (:32-41) keeps only some of them (JUNCTION keeps one at (4,1,-3); elsewhere about one in three by position hash);
`decorateManor` (:121-133) lays two in the manor (CALLS at origin+(7,2,14), POEMS at origin+(7,2,19)).
`house/RoomNotes.java:15`: "One incidental reading per physical room. Authored story documents are never removed."
`docs/NOTES_AND_FURNITURE_0_4_21.md:26`: "The furniture is distributed across the manor, landing, quiet room, cut-off
kitchen/laundry/bedroom/dining fragments and maze recesses. Native beds and containers remain functional. **Decorative drawer fronts
do not introduce new storage rewards.**"

**Input.** Right-click the paper within 5 blocks, in INTERIOR, alive, not a spectator (`house/HouseMarginalia.java:52-59`).
No place gate: a paper answers wherever the block stands. The handler tries `StaircaseWriting.open` (:60), then
`ExpeditionInquiry.paper` (:61), then opens `NotebookMenu`, titled "Loose writing" (:63); comment at :62: "The provider creates a
separate container and page counter for every reader." The menu's "Take Book" gives the reader's own copy, once.

**Which note a reader sees.** `HouseCorrespondence.bind(reader, surface, thread)` (`house/HouseCorrespondence.java:54`):

- Binding key: `surface.asLong()+":"+thread+":"+band(returnDepth)` (:56). A paper keeps its note for that reader until the reader's
  next crossing (`Step`, counted only by `crossed`, :48-53: "Called only by actual arrival/return callbacks, never by a tick or
  page click").
- `choose` (:102-128): a remark first if the reader has eaten in the House (:65); otherwise the catalogue entry nearest the reader's
  cursor, with a penalty of 14 for notes written for another kind of surface (:117); chains advance one installment at a time and are
  gated by depth; "Revisit an existing original when the next installments are not yet due. Never mint filler." (:123).
- `eligible` (:139-166) gates the eight personal notes on real play: P01 the reader cared for a pet, P02 two returns to the manor,
  **P03 `HollowayVignette.personal(...).getBoolean("Looted")` (:158)**, P04 two real chalk marks (`actualMarks`, :180-181, from the
  shared `navigation_marks` state), P05 a safe retreat, **P06 a kept photograph (`retainedPhoto`, :161, :192)**, P07 a reply sent
  from the study, P08 something lost to the Mother (`lost`, :204). P03 and P06 are existing cases of "what a reader did in a vignette
  shows up afterwards on House paper".
- `facts` (:209) fills `{reader}`, `{possession}`, `{companion}`, `{food}`; `CorrespondenceTexts.book` refuses to print a note with a
  placeholder left in it (`house/CorrespondenceTexts.java:46-49`).
- Taken copies are stamped `CorrespondenceReader` (the reader's UUID) and `CorrespondenceId` (:72); only the owner can read one
  (`readOriginal`, :259-263).

**State.** Per reader: `data.stateEntry("house_correspondence_0431", uuid)` (:26, :46), with keys Step, Bindings, Books, Read,
ReadCount, Taken, Cursor, NovelCursor, HallCursor, Next, ChainStep, Facts, LegacyUsed, Ate, AteStep, AteFood, Remarks, RemarkedAte,
RemarkStep, SafeRetreat, SolitaryWaited, SolitaryDue, SolitaryPlace. The paper block is shared scenery. The spec says it outright:
"So two readers at one paper read two different notes" (`docs/superpowers/specs/2026-12-07-hallway-notes-design.md:18`).

**The catalogue**, "in saved-cursor order" (`house/HouseCorrespondence.java:33-45`), 193 notes:

| Part | Count | Source | Hands | Voice |
|---|---|---|---|---|
| Letters | 108 | `data/correspondence/letters.json`, loaded by `CorrespondenceTexts.loadNotes` (`house/CorrespondenceTexts.java:28-38`; throws unless exactly 108 distinct ids, :37-38) | KAREN 38, WILL 26, ZAMPANO 23, PELAFINA 20, PLAIN 1 | 14 chains of six (A to N; authors Iris, Mae, Ansel, Ruth, Paula, June, "An unnamed host", "An admirer", "Ledger copy", "Review office", "A correspondent" and others), 8 personal notes P01-P08 ("Unsigned", PELAFINA, depth 6), 16 scraps S01-S16. Surfaces: ROOM 48, CALLS 24, HOUSEKEEPING 24, POEMS 12. Depth gates 0, 6, 8, 12, 16 |
| Legacy marginalia | 17 | built as `R_<thread>_<n>` placeholders (:38-40); text from `MarginaliaTexts.book` (`house/MarginaliaTexts.java:23-76`) | PLAIN and others | Four household serials: "Things to do" with the "You are useless" refrain, the "Do not come for me" letters, the linen inventory that picks up a carried item's name (`carried`, :106) and what the reader has done (`observed`, :114), five poems including "A poem in the drawer" (:68) |
| Novel papers | 45 | `data/correspondence/novel_sources.json` (46 entries, the panther kept out), `house/NovelCorrespondence.java:8,27` | PELAFINA, ZAMPANO and others | "Source transcriptions from the owner's scanned edition. These are historical papers, not replies to the player." (:8) |
| Hall notes | 23 | `data/correspondence/hall_notes.json`, `house/HallNotes.java:30-31` (throws unless exactly 23) | PLAIN, FORMAL, CLAW, SOLITARY | The six stories and The Solitary Hand, below |

The hall notes (task #49, "The Solitary Hand and the six stories"; `git grep -il 'solitary hand'` finds `house/SolitaryHand.java`,
`house/HallNotes.java`, the spec and `hall_notes.json`):

- Six stories: eight "Notice to Residents" notices signed "The Management" (HN_N14, 15, 16, 17, 19, 20, 22, 23; for example
  "No. 16. Flat 3 is available to let. Furnished. Enquiries to the office."); four letters "From the Claims Department" (HN_C1-C4:
  "We regret that we are unable to pay your claim for the loss of two bedrooms and a length of corridor. Your policy covers the
  property as measured from outside."); a mock paper (HN_PAPER, "On the Non-Conservation of Corridor Length in a Single-Family
  Dwelling", by "The authors"); "An exercise book" by "A pupil" (HN_BOOK); "The Man Who Counted" (HN_MYTH, FORMAL hand);
  "A found card" (HN_CARD, CLAW hand).
- The Solitary Hand: seven pages HN_SOL1-7, titled "a page", "Unsigned", SOLITARY hand, lower case, numbered steps, each ending
  "more when i have checked." (HN_SOL1: "1. my eyes do not see. they send."). It turns up only in an ordinary hall
  (`SolitaryHand.ordinary`, `house/SolitaryHand.java:19`: a hall that is not QUIET_ROOM), with a chance that rises with the wait
  (`CERTAIN=4`, :15; `arrived`, :32-38).
- The spec's promises: "The texts are the owner's drafts and go in as written." (:12); "No effect. No Witness credit, no item, and
  nothing else changes." (:107).

Samples of the letters' voice, for comparison with a drawer line:

- A01 "Another chance" (Iris): "Leon—You laughed through the part where I was trying to be impressive. I've been angry about it all
  afternoon. Come back tonight."
- S05 "Calendar margin" (Unsigned): "I have moved the appointment to Friday. It gives Wednesday something to be about: waiting for Friday."
- P03 "Taking" (Unsigned, to the reader): "You took something from Holloway's supplies. I expect you had a use for it. People who take
  things generally do."
- Four letters already mention drawers: E03 "The drawer" (Ruth: "I hated the way you left every drawer open. I have closed them all."),
  G03 ("There is a drawer full of things nobody has asked to divide."), A04 ("I caught the hem in the drawer and swore at you for
  being elsewhere."), J04 ("A whole drawer of people. You can shut it when you are tired. We will still be in there, wanting exactly
  what we wanted when you opened it.").

Other text that reaches a reader through the same papers:

- `house/HouseRemarks.java:12`: five notes titled "Under the door" by "From the other room" (KAREN hand), shown in order after the
  reader eats in the House, with `{food}` filled in.
- `house/ExpeditionInquiry.java:21`: "One optional investigation, based on actual crossings and finite personally kept originals."
  Per reader (`expedition_inquiry_0461`, :24), tied to LONG_HALLWAY (:34-35); `paper` (:89) binds its documents on the same papers;
  books stamped `InquiryReader` / `InquiryDocument` (:25).
- `labyrinth/StaircaseWriting.java:12`: "Finite personal loose pages, bound once from actual in-game losses and resolutions."
  Per reader (`staircase_pages_0427`, :14). On the finale staircase, which is not a GRAY place.

Two text sets exist in code but reach no reader today:

- `MarginaliaTexts.interlude(site, thread)` (`house/MarginaliaTexts.java:126-138`): eight texts titled "A household scrap", chosen by
  `Long.hashCode(site)+thread.ordinal()*3`. Called only from `gametest/MarginaliaTests.java:78`. The 0.4.21 doc describes them as live
  ("Further early scraps contain things such as a sticking drawer, soup, unlabelled photographs and a radiator that clicks",
  `docs/NOTES_AND_FURNITURE_0_4_21.md:16`). All eight:
  1. "The left drawer sticks. Lift it a little before pulling. / I keep forgetting you don't know that yet."
  2. "The radiator clicks three times when it cools. / It always did. I used to complain about it."
  3. "One blue sock. One grey sock. / I put them together because I was tired. Please don't make a thing of it."
  4. "There is soup in the small pot. / There are two bowls. You can use either. I washed them both."
  5. "FOR THE CHAIR" (a short rhyme about cloth and thread)
  6. "If the sitting-room lamp goes out, the spare bulb is in the drawer. / If the drawer has gone, leave it until morning."
  7. "I did not label the photographs. / I thought we would always know who they were."
  8. "Four plates, not six. We gave the others away. / I am writing it here so we stop setting them out."
- `house/ThresholdWriting.java`: four scraps, used only by `client/HomeDesignProof.java:38`.

### 3.8 The quiet rooms: a note each, and a cache

`labyrinth/QuietRooms.java` (323 lines), `labyrinth/QuietNotes.java` (68). `FAMILY` (:55) is QUIET_ROOM, QUIET_READING, QUIET_BOOTROOM,
QUIET_SUNROOM, QUIET_SPARE, all `Kind.GRAY` (`labyrinth/LabyrinthPlace.java:162,521,525,529,533`).

- Note: one position per room (:62). `click` (:121-126, priority HIGH) cancels the click and calls `read` (:128-133), which opens
  `NoteMenu` (:134) on the reader's own note. `noteIndex` (:92) is the reader's rest count minus one, modulo 16, from the per-reader
  state `quiet_notes_0261` (:87). The note cannot be taken. Three rooms add a grey italic action-bar line saying where the note is:
  "A card pinned up by the hooks." / "A folded note on the table." / "A note on the pillow." (:130).
- Class doc (:50): "two readers in one room read different notes. Nothing here can hurt, and nothing is res[tocked]."
- The 16 notes (`labyrinth/QuietNotes.java:16-60`) are by "No name", "R.", "M.", "J.", "D.", "S.": "A place to stop", "Bread", "Count",
  "Sleeping", "If you have an animal with you", "Going back", "List", "My coat", "The quiet", "What I'd tell myself", "The photograph",
  "To whoever asked", "Still asking", "The window", "Address", "Leaving". The doc (:10): "Nobody here knows the reader, so nothing here
  says who the reader is." "The photograph" (:45) is about a drawer: "There was a photograph in a drawer two rooms back. People round
  a table. I knew the table. I didn't know the people." / "I put it back face down. If you find it, put it back face down too."
- Cache: `stock` (:168) fills a vanilla barrel once: QUIET_ROOM `QUIET_CACHE` (4,0,-11) bread 2, apple 2, paper 3
  (`labyrinth/LabyrinthHalls.java:15,92-96`); QUIET_READING bread 2, paper 3, candle 1 (:209); QUIET_BOOTROOM bread 2, string 4,
  apple 1 (:236); QUIET_SUNROOM apple 2, cookie 3, bread 1 (:273); QUIET_SPARE (a blanket chest, barrel facing up) bread 2, apple 1 (:303).
  Shared, finite, never restocked.

### 3.9 Manor containers, and what the manor remembers of them

- `house/HouseBuilder.java:40-43`: the comment on `ROOM_LOOT` says barrels "double as" the manor's cupboards and bedside drawers.
  `applyInteriorContents` (:207-227) gives every empty container a room loot table (`ROOM_LOOT`, :44; `lootFor`, :278-285), puts an
  empty `WRITABLE_BOOK` on each lectern (:218) and scatters vanilla `BOOK`s into chiseled bookshelves (:223).
- Loot tables: `data/loot_table/chests/{attic,basement,bedroom,kitchen,literary,parlour,scullery,study,workshop}.json`. Vanilla items
  only (bread, paper, books, candles, string, a compass, a clock, name tags, a spyglass, music discs and the like). No mod item, no text.
- Counts from `house/HouseInteriors.java` (literal coordinates and loops expanded by hand, so treat as close, not exact): about
  60 barrels, 7 chests, 10 chiseled bookshelves, 3 lecterns. By room: great room 12 barrels (:126-128, :138-139, :162, :165);
  kitchen 8 (:251-261, :267-268); scullery 8 (:374-375, :379-384); study 2 barrels (:333, :339), 1 chest (:313), 4 shelves,
  2 lecterns (:328, :329); cellar 10 barrels (:399-401), 2 chests (:390, :404); stair tower 5 barrels (:351, :357), 1 shelf (:356);
  principal bedroom 7 barrels (:439, :441, :445, :455), 1 chest (:458); literary bedroom 4 shelves, 1 lectern (:478);
  box room 8 barrels (:555-559), 1 chest (:560), 1 shelf (:562); maker loft 1 chest (:519); long gallery 1 chest (:546).
- State: shared world containers with once-only vanilla loot.
- `house/HouseMemory.java:30-39` (SavedData `the_oldest_house_memory`, keyed by container position, shared): "What the manor's own
  chests and barrels held when they were first opened. ... Later, the house may put one thing back: only something common (bread,
  string, a candle, never a tool, a book or anything enchanted or named), only into a slot that is now empty, and never the same slot
  twice."
- `HouseExperience.opened` (`house/HouseExperience.java:54`) records, per reader, the last manor container that reader opened
  (key `Preparation`).

### 3.10 `HouseNotes`: Navidson notes that appear in the manor's bookshelves

`house/HouseNotes.java` (82 lines): eight notes, "Measurements" by Will Navidson (WILL hand) and "Notes" by Karen Green (KAREN hand)
(:18-50). `house/HouseShiftEffects.java:459-493` slips the next one, as a real book, into an empty slot of an unwatched chiseled bookshelf
when world state allows (`HouseSavedData.isNoteWritten`, rooms shifted or revealed). Shared: one copy in the world, first come.
One note names a colour in Karen's own writing: "The rug in the big bedroom was red. I am sure it was red. I picked it." (:35).

### 3.11 `HomeLetters`: the study desk, and a real drawer for the answer

`house/HomeLetters.java` (86 lines). Class doc (:23): "Six original domestic letters, with per-reader progress and replies in the original
study barrel."

- Input: an empty-handed click on the study lectern at `origin.offset(10,1,22)` (:28), only while the lectern holds no book and only
  in the manor (`HouseExperience.inManor`, :35-36), opens `LetterMenu` "Letters on the study desk" (:42).
- Which letter: `available(own)` (:29-33) counts stages from what the reader has done (sat, slept, opened a container, returned, cared
  for an animal, depth 12 and a reply sent). Letters are "At home, N" by "Karen Green" (:68), stamped `LetterTo` with the reader's UUID.
  Each can be taken once (`LetterTaken`, :80-81).
- Reply: a written book in the main hand goes into the study barrel at `origin.offset(8,1,22)` (`reply`, :44-50). That barrel is a real
  shared container. The first letter says where: "You can leave an answer in the drawer beside it."
- State: per-reader keys inside the reader's `house_experience_0427` record (LetterNext, LetterTaken, HomeLetters, ReplySent, ReplyTitle).

### 3.12 `HomeBelongings`: what a reader left in an earlier place turns up in the manor

`house/HomeBelongings.java` (289 lines). Class doc (:27): "Actual deposited possessions turn up in the manor. Saved descriptions never
become spare items." Per-reader state `home_belongings_04110` (:30). What a reader puts into the EXPLORER_CAMP cache barrel
(`cache(origin)`, :60; only things they actually carried) is taken out of the barrel after their next return to
the manor and laid out as `DeliveredItemEntity` owned by that reader (:241) at `places(origin)` (:64): origin+(4,7,12), (7,7,12), (9,7,12).
This is the one existing "left behind in a GRAY place, found later at home" mechanic, and it moves the real item.

### 3.13 The Lowry mailbox: a vignette object answered by manor furniture

`labyrinth/LowryKeepsakes.java` (108 lines). `MAILBOX=(HALL_MAX_X,1,0)` on the manor porch (:36), placed at
`house/HouseInteriors.java:217-219`. `use` (:55-63) answers any MAILBOX block. With Walt's letter from the vignette "Until Evening" in the
main hand the letter "goes in, and stays, the flag up, until the House's next day. Each reader's post is their own" (:67), saved as
`stateEntry("lowry_post", uuid)` key `Posted` (:39). Lines on the action bar (:41-42): "You put the letter in the box and put the flag
up." / "The letter is in the box, and the flag is up." / "The box is empty, and the flag is down." / "An empty mailbox."

This is the closest existing precedent for part B: something carried out of a vignette changes what a piece of House furniture does,
per reader.

### 3.14 Other GRAY caches and lecterns

| Place | What | Contents | State | Ref |
|---|---|---|---|---|
| JUNCTION | Tom's lectern at (-3,0,-3) | "For anyone passing through" by "Tom": "...The cupboards further along are mostly empty." / "Please leave a little food for the next person. -Tom" | Shared book | `labyrinth/LabyrinthLighting.java:41,134-145` |
| JUNCTION | Tom's barrel at (3,0,-9) | Torches, bread, chalk, a trail spool | Shared, finite | `labyrinth/LabyrinthLighting.java:42,65-66` |
| EXPLORER_CAMP | Cache barrel at (4,0,-9) | Bread 6, baked potato 5, cooked beef 3, apple 4, cooked cod 3, torch 8, chalk, spool, bone 4, cod 3. Comment: "Shared and finite." | Shared, finite; also the drop-off for `HomeBelongings` | `labyrinth/LabyrinthCampsite.java:43,75-91` |
| FAMILIAR_KITCHEN | Pantry barrel at (-5,0,-3) | Bread 3, apple 2, candle 1. "What the pantry holds when the kitchen is first built: a little, once. What is taken or left after that is the readers'." | Shared, finite | `labyrinth/FamiliarRoom.java:51,113-116` |
| BLIND_STRETCH | Lectern at (-2,0,-2) | "Before the unlit stretch" by "An electrician" | Shared book | `labyrinth/BlindStretch.java:30`, `labyrinth/HotelTexts.java:80` |
| QUIET_READING | Lectern at (4,0,-4) (the room's note) | The reader's quiet note | Per reader | `labyrinth/QuietRooms.java:62,208` |

Tom's note is the House telling the reader, in a traveller's voice, that most cupboards are empty. A drawer feature changes that fact.

### 3.15 In a vignette, for contrast: Zampanò's drawers and the archive files

`ZAMPANO_COURTYARD` is `Kind.RECURRING` (`labyrinth/LabyrinthPlace.java:190`), a vignette. It holds the most complete drawer mechanic in
the mod, described in `docs/ZAMPANO_DRAWERS_0_4_178.md`.

- `labyrinth/ZampanoCabinetBlock.java` (45 lines). Doc (:18-19): "three drawers, one of which may stand open. Which drawer shows open is
  shared; what a reader has pulled from it is their own (ZampanoDrawers), so the block holds nothing." Properties FACING, CABINET 0-2,
  DRAWER 0-3 (:24, :26). `drawerAt(hit,pos)` (:39) picks the drawer from the height of the hit on the front face: top third, middle,
  bottom. `useWithoutItem` (:40) answers the front face only.
- `labyrinth/ZampanoDrawers.java` (108 lines). Doc (:25-28): "A drawer opens onto a folder of two leaves drawn by the journal's renderer.
  Which drawer stands open is the one thing the readers share; each reader pulls their own copy of a leaf, once, and the folder still
  holds it for everyone else. The archive's finite originals ... are never touched."
  - `open` (:53-64): gated by `LiteraryVignettes.participant(p)`; records the reader's open drawer in memory and sends a payload that
    opens the folder on that reader's screen.
  - `pulled(p)` (:73): a bit mask `ZampanoLeaves0178` (:33) in `LiteraryVignettes.personal(data, uuid, ZAMPANO_COURTYARD)`.
  - `pull` (:75-84): gives `ZampanoLeafItem.of(leaf)` once per leaf per reader.
  - `settle` (:89-96): the block shows the newest open drawer among the readers at it, or shuts.
  - `sweep` (:100-102), every 10 ticks (:105): drops readers who left, died, changed level or walked more than 6 blocks away.
- `journal/ZampanoLeaves.java` (120 lines): 9 folders of 2 leaves. `journal/ZampanoLeafItem.java` (34 lines): the leaf is an item that opens
  its page when used.
- Doc promises in `docs/ZAMPANO_DRAWERS_0_4_178.md`: line 22 "A hand on a drawer front (the front face only) opens the drawer under
  it: the top, middle or foot third of the front."; line 23 "Which drawer shows open is the one thing readers share."; line 37 "The
  leaves are written for the courtyard in Zampanò's manner. Nothing is quoted from the book."; line 80 "Leaves are not a story. They
  confer no Witness credit, and nothing depends on holding one."; line 81 "The archive's finite originals are untouched."
- The archive's reader files: `labyrinth/ServiceFittingBlock.java:17,20,46` (`Kind.DRAWER`, "finite pull-out archive drawers", opens a
  block-entity container) and `labyrinth/ArchiveReaderFiles.java` (28 lines): seven readers' files in 21 drawers. Shared finite containers.

By the owner's rule this mechanic stays where it is. Its shape (shared look, per-reader contents, in-memory "who has it open", a sweep
that closes it) is the reusable part.

### 3.16 In a vignette, for contrast: the miniature cards

`MINIATURES` is `Kind.MULTI_VISIT` (`labyrinth/LabyrinthPlace.java:206`), a vignette. `labyrinth/MiniatureNotes.java` (334 lines). Doc (:15-17):
"Each model is a room the reader walked, and its card says, in the third person and only from what the House recorded, what the reader
did there: how often they came, how long they stayed, what they read and how it ended."

- `click` (:30-47; :36 "The board is bare. Nothing has been built on it yet."), `card` (:63), `facts` (:78): from
  `LabyrinthData.recentVisit`, `WitnessAccount.record(...).Stories` and `LiteraryVignettes.personal` flags.
- `HALLS` (:117): six generic lines for halls. `FLAVOUR` (:125): one line per story room. **`PHRASES` (:265-326): about 61 Witness
  outcome ids mapped to plain past-tense phrases** ("ate what she brought", "pressed the buzzer to let it in", "brought the cellar key
  up", "gave something to be kept sealed for good"). `phrase` (:258-259): "A recorded outcome in the reader's third person, with no
  pronoun."
- Tests forbid a guessed pronoun: `gametest/LiteraryTests.java:1904`.

The cards themselves stay in the vignette. The phrase table is House-owned text keyed by what a reader's hands did in a vignette,
which is exactly the key part B needs.

---

## 4. Exactly what ties `DomesticSearch.handle` to the four homes

Every item below must change, or be replaced, before the verb works anywhere else. All line numbers are in
`labyrinth/DomesticSearch.java` unless a file is named.

| # | Tie | Where | What it means |
|---|---|---|---|
| 1 | The block class | :57 `state.getBlock() instanceof UncannyFurnitureBlock` | Only uncanny furniture. The drawer-bearing `HouseholdFurnitureBlock` kinds (CHEST_OF_DRAWERS, BEDSIDE_TABLE, WALNUT_DESK, READING_DESK), which are what the manor, JUNCTION, the quiet rooms and the hall fragments actually have, never get past this line. Vanilla barrels do not either. |
| 2 | The kinds | :60-61 | BEDSIDE, DESK, BOOKCASE, and a WARDROBE hit at 1.35 or higher. SIDEBOARD, CABINET, COUNTER and FRIDGE are not searched. |
| 3 | The dimension | :58 `l.dimension()!=HouseDimensions.INTERIOR` | Halls only; fine for GRAY places and the manor if they are all in INTERIOR (the manor is: `HouseKeeping.use` uses the same test, `house/HouseKeeping.java:329`). |
| 4 | The loop over the homes | :63 `for(var home:DomesticLives.HOMES)`, :64 `LabyrinthPlaces.base(origin,home.hall())`, :65 `r.getY()!=0\|\|!home.local().isInside(r)` | The click must fall on floor level inside one of four fixed footprints: family in STRAIGHT_HALL (x -20..-7, z -26..-14), students in BENT_HALL (7..20, -18..-7), drinker in BENT_HALL (-8..1, -36..-24), grandmother in CROSS_HALL (-19..-8, -8..3) (`labyrinth/DomesticLives.java:24-28`). Anywhere else the loop ends and the method returns false (:103). |
| 5 | The built and unsealed flags | :66-67 `tag.getBoolean(key)` and no `key+":join"` in `domestic_lives_0128` | The home must have been built (`DomesticContinuity.complete`, `labyrinth/DomesticContinuity.java:25`) and bled in. A world selects one home, with one chance in four of a second in a different hall (`DomesticLives.selection`, `labyrinth/DomesticLives.java:30-35`); a home stays sealed until the halls have been passed 10 times and its hall seen twice (`PASSES=10,HALL_SEEN=2`, :173; `due`, :208; `bleed`, :213-220). |
| 6 | Plan membership | :74-75 `DomesticLives.plan(home).stream().noneMatch(e->e.at().equals(r)&&e.next().is(state.getBlock())&&e.next().getValue(KIND)==kind)` | The clicked cell must be a cell of that home's build plan (`labyrinth/DomesticLives.java:83`), holding the planned block and kind. Contents belong to cells, not to pieces. The searchable pieces cannot be dragged (`DomesticChairs.movable` allows only chairs, stools, armchairs and the Formica table, `labyrinth/DomesticChairs.java:19-24`), so the cell never changes. |
| 7 | The drawer table | :33-54 `contents(r,upper)` | A `switch` on the relative X of the cell (and Z for x=15). Hard-coded strings. No data file, no pool, no reader in the signature. |
| 8 | The wardrobe-top table | :80-85 | A `switch` on `home.id()`, with `r.getX()==-18` to tell the family's two wardrobes apart. |
| 9 | The keepsake items | :92 `DomesticRegistry.keepsake(drawer.keepsake())`; registry at `labyrinth/DomesticRegistry.java:31-36` | Eight items named for these four households. |
| 10 | The state key and the state tag | :66, :87, :94 | The per-reader "taken" flag is `home.id+":"+base.asLong()+":drawer:"+cell+":"+upper+":"+uuid`, stored in the homes' own shared tag (`DomesticLives.STATE`). `DomesticLives.key` is at `labyrinth/DomesticLives.java:57`. |
| 11 | The bookcase passage | :17-28, :68-73, :106-125 | Students' flat only; `reserved` is used by `DomesticChairs` to keep the cells clear (`labyrinth/DomesticChairs.java:120`) and `restored` by the home's rebuild (`labyrinth/DomesticLives.java:183`). |
| 12 | The dispatch | `house/HouseSitting.java:141` | The only caller. Empty main hand only. |

`DomesticChairs.handle` is bound to the homes the same way (the same loop over `DomesticLives.HOMES` and the same two flags,
`labyrinth/DomesticChairs.java:47-51`), so the wardrobe-top rule "you need something to stand on" is only satisfiable where chairs can
be dragged, which today is also only the homes.

What a general drawer verb needs that this method does not have:

- A way to recognise a drawer on `HouseholdFurnitureBlock` and, if wanted, on barrels; and a "which drawer" rule per kind
  (the hit height, as at :76 and in `ZampanoCabinetBlock.drawerAt`, `labyrinth/ZampanoCabinetBlock.java:39`).
- A place gate that says "the House's own place, not a vignette". `DomesticSearch` has none because the home footprints did that
  job. The gate now exists: `HouseGround.at(level, pos)` for a clicked block in a hall or room, `HouseGround.manor(level, pos)` for
  the manor, `HouseGround.vestibule(level, place, pos)` for the door strip that must be left out (section 9). Note that
  `DomesticSearch` insists on `HouseDimensions.INTERIOR` (:58), while `HouseGround` also counts the yard places in the OUTSIDE
  dimension as the House's own (`labyrinth/HouseGround.java:49`; `labyrinth/NovelRooms.java:23-24`).
- A content source keyed by something other than a hand-written cell table (section 6).
- A per-reader record of its own. The present flags ride in the homes' tag (section 8).
- Exclusions for the furniture that already answers a click (section 2.2).

---

## 5. Drawer-bearing and openable furniture in GRAY places and the manor

### 5.1 The kinds

| Block | Kinds with drawers or doors | Has an open state? | Has a use method? | Ref |
|---|---|---|---|---|
| `UncannyFurnitureBlock` | DESK (drawer front), BEDSIDE (drawer pull), BOOKCASE, WARDROBE, SIDEBOARD, CABINET, FRIDGE, MAILBOX, COUNTER, HAMPER, BIN | `OPEN` on every state; only CABINET, FRIDGE, SIDEBOARD, WARDROBE, MAILBOX use it | Yes: toggles `OPEN` | `labyrinth/UncannyFurnitureBlock.java:21-33,59-72`; shapes `labyrinth/UncannyFurnitureShapes.java` |
| `HouseholdFurnitureBlock` | CHEST_OF_DRAWERS, BEDSIDE_TABLE, WALNUT_DESK, READING_DESK, HALL_STAND, MAILBOX, WASHING_MACHINE | No | No. Only the event handlers in 2.2 | `house/HouseholdFurnitureBlock.java:25-32,83` |
| `VignetteInteriorBlock` | MEDICINE_PRESS, TOY_CUPBOARD, LINEN_PRESS, MODEL_DRAWERS, USHER_PRESS, DICTATION_FILES, WATCHROOM_DRAWER, TRAILER_CUPBOARD, HOLIDAY_LARDER, SLIDE_CABINET, SEWING_BASKET and others | `ACTIVE` | Yes: toggles `ACTIVE` | `labyrinth/VignetteInteriorBlock.java:19,34-38,61-78` |
| `DomesticFittingBlock` | CLOSET_LOWER / CLOSET_UPPER, PACKED_CLOTHES, BOOK_BOX, BOTTLE_RETURNS, DESK_REMNANTS, four fridges and FRIDGE_TOP | `STAGE` | Yes | `labyrinth/DomesticFittingBlock.java:23-28,59-117` |
| `VacantBlock` | DRESSER, WARDROBE, BOXES | a stage, look only | No use method in the file | `labyrinth/VacantBlock.java:22-23,49,52` |
| Vanilla | BARREL, CHEST, LECTERN, CHISELED_BOOKSHELF | vanilla | vanilla | |

`git grep -c "UncannyFurnitureBlock.of("` outside tests and client code: DinerDetails 1, DomesticContinuity 2, DomesticLives 1,
DomesticLives0128 1, DomesticLives0133 1, DomesticSearch 1, PlaytestScenery130 9, UncannyRooms 3. These count source lines, not
placed blocks: `DomesticLives` and `UncannyRooms` place through helpers (`fit`, `labyrinth/DomesticLives.java:59-60`).
`UncannyRooms` builds vignettes only.

`HouseholdFurnitureBlock` has no kind with a working drawer. A grep for `CHEST_OF_DRAWERS|BEDSIDE_TABLE|WALNUT_DESK|READING_DESK`
outside tests and client code finds 49 files; most are vignette scenes. The GRAY and manor ones are in the next table.

### 5.2 By place

Coordinates are relative to the place's base. "Fragment" means the cut-off kitchen, laundry, bedroom or dining recess
(`labyrinth/LabyrinthDomestic.java:20,24-34`).

| Place (Kind, `LabyrinthPlace.java` line) | Drawer-bearing or openable furniture | Containers, lecterns, papers | Ref |
|---|---|---|---|
| JUNCTION (GRAY, :25) | WALNUT_DESK (4,0,-3); BEDSIDE_TABLE (-3,0,-12); CHEST_OF_DRAWERS (-2,0,-12); WALNUT_DESK (-1,0,-12). Total 4. Code comment: "The old cupboard fronts are embedded in the wall. A shallow sideboard provides bare tops." | 3 barrels as "cupboard fronts" at (-3..-1,0,-13), behind the sideboard; Tom's lectern (-3,0,-3); Tom's barrel (3,0,-9); papers are asked for on all four pieces but `keepPaper` keeps only the one at (4,1,-3) | `house/HouseFurnishings.java:32-38,52-62`; `labyrinth/LabyrinthDomestic.java:82-84`; `labyrinth/LabyrinthLighting.java:41-42` |
| STRAIGHT_HALL (GRAY, :147) | Kitchen fragment: BEDSIDE_TABLE in the rear corner, uncanny FRIDGE (-3,0,-20). Laundry fragment: a RADIATOR in the corner, a WASHING_MACHINE, no drawers. Possibly the family home (5.4) | Kitchen barrel (a paper may lie on it); laundry barrel | `house/HouseFurnishings.java:63-81`; `labyrinth/LabyrinthDomestic.java:27-28,150-161`; `labyrinth/DomesticContinuity.java:23-24` |
| BENT_HALL (GRAY, :151) | Dining fragment: BEDSIDE_TABLE. Bedroom fragment: CHEST_OF_DRAWERS. Possibly the students' or the drinker's home | Bedroom barrel beside the bed, a flower pot on it; the code calls it the "drawer inventory" (`house/HouseFurnishings.java:113`) | `house/HouseFurnishings.java:75-77`; `labyrinth/LabyrinthDomestic.java:30-31,162-166` |
| CROSS_HALL (GRAY, :155) | Kitchen fragment: BEDSIDE_TABLE, uncanny FRIDGE (-10,0,-9). Dining fragment: BEDSIDE_TABLE. Possibly the grandmother's home | Kitchen barrel | `labyrinth/LabyrinthDomestic.java:33-34`; `labyrinth/DomesticContinuity.java:23-24` |
| QUIET_ROOM (GRAY, :162) | WALNUT_DESK (-3,0,-12); CHEST_OF_DRAWERS (2,0,-13); uncanny BOOKCASE x2 at (-5,0..1,-13), COUNTER x3, SHELF x2. Two passes write this room: `HouseFurnishings.decorate` at build (`labyrinth/LabyrinthBuilder.java:676`) and `PlaytestScenery130` later through `ScenePolish` (`labyrinth/ScenePolish.java:103`), each only where its expected old block is still there. Which piece ends up at (-3,0,-12) and (2,0,-13) in a current world is inferred from that order, not confirmed in a running game | `QUIET_CACHE` barrel (4,0,-11); the note at (4,0,-13) | `house/HouseFurnishings.java:82-90`; `labyrinth/PlaytestScenery130.java:48-61`; `labyrinth/LabyrinthHalls.java:15,92-96` |
| QUIET_READING (GRAY, :521) | READING_DESK (3,0,-15) | Lectern note (4,0,-4); cache barrel (5,0,-11); vanilla bookshelves | `labyrinth/QuietRooms.java:62-63,207-209` |
| QUIET_BOOTROOM (GRAY, :525) | CHEST_OF_DRAWERS (2,0,-19); WASHING_MACHINE (3,0,-10); TractHouse WALL_CABINET x2, counters | Cache barrel "hamper" (3,0,-11); note (-3,1,-13) | `labyrinth/QuietRooms.java:233-241` |
| QUIET_SUNROOM (GRAY, :529) | none found | Cache barrel (7,0,-2); note (2,1,-6) | `labyrinth/QuietRooms.java:62-63,273` |
| QUIET_SPARE (GRAY, :533) | BEDSIDE_TABLE (-2,0,-10); `VacantBlock` WARDROBE (3,0..1,-8); `VacantBlock` DRESSER with towels (3,0,-5) | Cache barrel "blanket chest" (-3,0,-7); note on the pillow (-3,0,-9) | `labyrinth/QuietRooms.java:301-308` |
| GRAY_CORRIDOR, FOLDED_MAZE, DEEP_MAZE, ABYSS_MAZE (GRAY, :32, :126, :133, :140) | Up to two fragments per maze (`mazeFragments`, at dead ends); dressed by `dressFragment`; no drawer kinds seen there | A barrel in each kitchen, laundry or bedroom recess | `labyrinth/LabyrinthDomestic.java:176-202`; `house/HouseFurnishings.java:97-120` |
| FEET_UP_LATER (GRAY, :642) | The vignette FEET_UP's house "later": BEDSIDE_TABLE x5, CHEST_OF_DRAWERS x7, WALNUT_DESK x2, hanging where the floors were | none found | `labyrinth/FeetUpRooms.java:156,171,184,211,213,229-231,237,252-255,274` |
| FOLDING_ROOM / FOLDED_ROOMS (GRAY, :469, :473) | READING_DESK (-6,0,-17); `FoldBlock` SIDEBOARD (part of the room's own puzzle) | 3 barrels at (-8,0,-14..-16) | `labyrinth/FoldingRooms.java:107,129,139-140` |
| WINDOW_CLEANER (GRAY, :481) | BEDSIDE_TABLE (-1,12,-7); CHEST_OF_DRAWERS (1,12,-8) | Barrel (13,11,-3) | `labyrinth/WindowCleaner.java:124-125,149` |
| FAMILIAR_KITCHEN (GRAY, :448) | Kitchen fittings (not inspected) | Pantry barrel (-5,0,-3) | `labyrinth/FamiliarRoom.java:51,92,113-116` |
| EXPLORER_CAMP (GRAY, :117) | none | Cache barrel (4,0,-9) | `labyrinth/LabyrinthCampsite.java:43` |
| BLIND_STRETCH (GRAY, :201) | none | Lectern (-2,0,-2) | `labyrinth/BlindStretch.java:30` |
| ORCHARD_ROWS (GRAY, :761) | none | One barrel in the equipment shelter, "storage that can be opened" | `labyrinth/HallwayVariants.java:109,293-296` |
| STACKS_HALL (GRAY, :675) | "books that will not come out" by the place's own description | not inspected | `labyrinth/LabyrinthPlace.java:674-675` |

### 5.3 GRAY builders with bare vanilla barrels or chests

Found by grep, not read through. In the lines I read the containers are set down with no contents and no loot table. I did not
establish whether other code fills them, or what Kind every one of these places has beyond the builder's name.

`labyrinth/Clockwork.java:134` (3 barrels), `labyrinth/ColdPantry.java:97` (COLD_PANTRY, GRAY, `LabyrinthPlace.java:638`),
`labyrinth/DraftRooms.java:101` (DRAFT_ROOM, GRAY, :427), `labyrinth/FuseRooms.java:143,145,185,188`,
`labyrinth/HeaderTanks.java:160-161,183`, `labyrinth/ResonantPipes.java:151,169`, `labyrinth/TensionRooms.java:86-87` (barrel, chest,
barrel), `labyrinth/TruantPlaces.java:104,149`, `labyrinth/TruantService.java:126`, `labyrinth/RainwardFence.java:114`,
`labyrinth/YardStorm.java:151`.

Not GRAY, listed so they are not mistaken for it: `labyrinth/WayOutRooms.java:197` (a chest in the cottage of WAY_OUT, which is
ONE_SHOT, `LabyrinthPlace.java:382`); `labyrinth/StaircaseHouseholdRooms.java` (BEDSIDE_TABLE and CHEST_OF_DRAWERS in the staircase's
leak-room pockets; "walking out of it ends the visit", :16).

### 5.4 The four homes (GRAY halls; one per world, sometimes two)

From `labyrinth/DomesticLives.java:91-138`. "Searchable" means `DomesticSearch` answers it today.

| Home (hall) | Searchable | Opens, gives nothing | Gives food once | Papers (`DomesticRecord`) |
|---|---|---|---|---|
| family (STRAIGHT_HALL) | BEDSIDE x2 (:97), WARDROBE tops x2 (:94, :97) | WARDROBE x2 doors, TOY_CUPBOARD (:94), HOLIDAY_LARDER x4 beside a sink (:99-100) | FRIDGE_FAMILY (:100) | 3 |
| students (BENT_HALL) | DESK x2 (:110, :112), the sliding BOOKCASE (:111) | closet (:113), BOOK_BOX (:111), PACKED_CLOTHES (:112), TRAILER_CUPBOARD x2 beside a sink (:114-115); a second BOOKCASE (:113) is inert | FRIDGE_STUDENTS (:115) | 3 |
| drinker (BENT_HALL) | BEDSIDE x2 (:123, :128), WARDROBE top (:122) | WARDROBE door, TRAILER_CUPBOARD x2 beside a sink (:124-125) | FRIDGE_DRINKER (:125) | 6 |
| grandmother (CROSS_HALL) | BEDSIDE x2 (:132, :136), WARDROBE top (:132) | WARDROBE door, SIDEBOARD (:135), HOLIDAY_LARDER x2 beside a sink (:137-138), SEWING_BASKET (:135) | FRIDGE_GRANDMOTHER (:138) | 3 |

The cupboard counts assume the sink placed after each cupboard run replaces the cupboard in its cell (the plan is a map keyed by cell,
`labyrinth/DomesticLives.java:58`).

### 5.5 The manor

- `HouseholdFurnitureBlock`: one CHEST_OF_DRAWERS (the reader's luggage drawer), one HALL_STAND, one MAILBOX
  (`house/HouseInteriors.java:210-219`). I found no other drawer-bearing household furniture kinds placed by `HouseInteriors`.
- Vanilla: about 60 barrels (cupboards, lamp tables, dressers and bedside drawers), 7 chests, 10 chiseled bookshelves, 3 lecterns;
  room list in 3.9. The study barrel at origin+(8,1,22) is the letters' reply drawer (`house/HomeLetters.java:50`).
- Two papers (`house/HouseFurnishings.java:121-133`).
- Rooms are named in `house/HouseLayout.java:246-263`; `HouseExperience.inManor(p,pos)` is the manor test (`house/HouseExperience.java:33`).

Net: outside the homes, the House's drawer-bearing furniture is `HouseholdFurnitureBlock` (inert, no open look) and vanilla barrels
(real shared inventories). A drawer verb for "GRAY places and the manor" is therefore mostly a verb for those two, not for
`UncannyFurnitureBlock`.

---

## 6. The pools a drawer could draw from, without a new corpus

"Keyed by" says what selects an entry today. "Per reader" says whether two readers at the same spot get different things.

### 6.1 Text

| # | Pool | Size | Defined at | Keyed by | Per reader? | Voice | What it would take to use it in a drawer |
|---|---|---|---|---|---|---|---|
| T1 | The correspondence catalogue | 193 notes (108 letters, 17 legacy, 45 novel papers, 23 hall notes) | `house/HouseCorrespondence.java:33-45` | (surface position, thread, depth band) binds a note id for one crossing; a per-reader cursor walks the catalogue | Yes: `stateEntry("house_correspondence_0431", uuid)` | Letters between fictional people; eight notes speak to the reader | A drawer position can be passed as the `surface` of `bind(reader, surface, thread)` (:54) and opened with the same `NotebookMenu`. No new text needed. Costs: it draws on each reader's finite originals; `choose` revisits an old one rather than "mint filler" (:123), so many drawers would show a note the reader has already read; counts are pinned (108 at `house/CorrespondenceTexts.java:37`, 23 at `house/HallNotes.java:30`) and saved cursors index the list, so nothing can be inserted |
| T2 | Household scraps | 8 | `house/MarginaliaTexts.java:126-138` | `Long.hashCode(site)+thread.ordinal()*3` | No: the same scrap for every reader at a site; nothing saved | A household member writing to another, plain, kind | Unused in production (only `gametest/MarginaliaTests.java:78`). Two are about drawers. One names two colours ("One blue sock. One grey sock.") |
| T3 | The reader's traces | up to 8 lines | `house/HouseExperience.java:95-108` | Keys in the reader's own record: Seat, Sleeps, LastRetreat, WaitingName, CaredName; Holloway `Looted`; Witness MOTHER; the novel photograph | Yes | Second person, about the reader's own past acts: "You once sat in that chair. Someone has measured the space beneath it." | No callers anywhere in the repo (`git grep "traces("` finds only the definition). Three of the lines are already "what you did in a vignette" (Holloway's supplies, the Mother's bargain, the photograph). Several say "the page" or "the ink", so they were written for paper |
| T4 | Quiet-room notes | 16 | `labyrinth/QuietNotes.java:16-60` | The reader's rest count | Yes | Earlier travellers, first person | Bound to the rest rooms' own note spots; "The photograph" points at a drawer two rooms back |
| T5 | Remarks after eating | 5 | `house/HouseRemarks.java:12` | Order, after a meal; `{food}` | Yes | "From the other room" | Delivered through T1 |
| T6 | Navidson notes | 8 | `house/HouseNotes.java:18-50` | World state | No (one shared book each) | Will, Karen | Manor bookshelves only |
| T7 | Study letters | 6 | `house/HomeLetters.java:55-68` | The reader's stage | Yes | Karen to Will | Manor study only |
| T8 | Home papers | 15 | `labyrinth/DomesticStories.java:10-46` | The home and the cell | No: shared finite originals | Residents' own hands | Already placed in the homes |
| T9 | The House's read: observations | per reader | `labyrinth/HouseRead.java:85-92` (`seen`, `see`, `first`, `flag`); clauses in `labyrinth/HouseReadProse.java:21,37,47,57` | The reader's `Seen` record, by quiet room | Yes: `stateEntry("house_read", uuid)` (:14, :30) | Second person, literal acts: "Only observations are recited, never categories, and the reader is always 'you'." (`labyrinth/HouseReadProse.java:8-9`) | Comes from the INTERLUDE rooms, not from vignettes. The trait categories (`Trait`, :15: AGE, HAIR, SELF, DRAWN_TO, HOME, TONE) must never be printed; `drawnTo` (:44) answers only when settled; a server option can switch the read off (`enabled`, :56) |
| T10 | The coatroom's garments | 12 coats, 6 boots, 3 outfits, each with a name, a history and a look | `labyrinth/HouseReadWardrobe.java:10-20` | What the reader put on | Yes | "No line genders the reader or names a colour or an age; the coat's own past may be anyone's." (:16-17) | A model for object lines that carry a past without describing the reader |
| T11 | Supplied prose of the read rooms | 9 texts | `labyrinth/HouseReadTexts.java:12` | The object | No | A narrator | "Supplied prose stays in its original object. There is no take/print button." Not to be moved |
| T12 | Outcome phrases | about 61 phrases, plus a flavour line per story room and 6 hall lines | `labyrinth/MiniatureNotes.java:117,125,258-326` | Witness outcome id; place | Yes, through `WitnessAccount.record(d,uuid)` (`labyrinth/WitnessAccount.java:188`) | Third person with no pronoun: "ate what she brought" | The one existing table from "what a reader's hands did in a vignette" to plain words. Written for a card that names the reader first |
| T13 | The drawer lines themselves | 20 | `labyrinth/DomesticSearch.java:33-54,80-85` | Home cell | No | The House describing what is there | The model for new lines |
| T14 | Fridge labels | a few per home | `labyrinth/DomesticFridge.java:27-47` | Fridge kind and shelf | No | The household's own hand on tape and stickers | |
| T15 | Single shared notes | 2 | `labyrinth/LabyrinthLighting.java:134-145`; `labyrinth/HotelTexts.java:80` | The lectern | No | Tom; an electrician | |
| T16 | Threshold scraps | 4 | `house/ThresholdWriting.java` | index | | | Used only by a client proof screen |
| T17 | Staircase pages; inquiry documents | per reader | `labyrinth/StaircaseWriting.java:12-14`; `house/ExpeditionInquiry.java:21-25` | Real losses and resolutions; real crossings | Yes | | Tied to the finale staircase and to LONG_HALLWAY |

### 6.2 Objects

| # | Pool | Defined at | Keyed by | Per reader? | Notes |
|---|---|---|---|---|---|
| O1 | Domestic keepsakes, 8 items | `labyrinth/DomesticRegistry.java:29-36` | Home cell; "taken" flag per reader | The take is per reader; the item carries no owner mark | "no loot, quest or Witness source" (:13). No effect anywhere. They are the newest objects that come out of a drawer, and they come out of a GRAY place, not a vignette |
| O2 | Vignette keepsakes | `labyrinth/Keepsakes.java:53-56,95-119` | Place and key in the item's custom data (`LiteraryVignettes.OWNER`, `KEY`, `PLACE`, `labyrinth/LiteraryVignettes.java:40`) | Yes: "Each works only for the reader it was left for" (:55-56); record `keepsakes_0198` | `mine` (:102), `carries(p,place,key)` (:110), `line(place,key)` (:119) |
| O3 | Artifacts, one per Witness story | `labyrinth/Artifacts.java:78,90-116` | `Kind`, earned by a Witness outcome (`earned`, :132; `ended`, :145) | Yes: given once per reader (`give`, :147); a stranger's use shows "It isn't yours." (:353) | `carries(p,kind)` (:161) |
| O4 | Vignette yields | `labyrinth/VignetteYields.java:11,16`; `LiteraryVignettes.mark`, `give`, `reward` (`labyrinth/LiteraryVignettes.java:243-245`) | Place id in custom data; `Yield_<key>` in the reader's personal record | Yes | "Every vignette yields one object" |
| O5 | The reader's own outside things | `house/HouseKeeping.java:109-122` | UUID | Yes | In the hall drawer already |
| O6 | The reader's camp deposits | `house/HomeBelongings.java:27-66` | UUID | Yes | Real items moved from the camp cache to the manor |
| O7 | What the Mother or a vignette took | `labyrinth/MotherCollection.java:25,123,147-149,377` | Entry id; owner UUID | Entries are owned | "A vignette taking leaves every original belonging, including ordinary supplies, on a real shelf." (:147) |
| O8 | Manor loot | `data/loot_table/chests/*.json`; `house/HouseBuilder.java:44,278-285` | Room | No | Vanilla items only; `HouseMemory` remembers first contents by position |
| O9 | Shared caches | 3.8, 3.14 | Position | No | Finite, never restocked |
| O10 | Taken originals | Books stamped `CorrespondenceReader`, `LetterTo`, `InquiryReader` | UUID in the item | Yes | Only the owner can read one |

### 6.3 Facts about a reader that can key a drawer (and part B)

| Fact | Call | Per reader |
|---|---|---|
| The last eight places, most recent first; how recently one was crossed; everywhere visited; depth | `LabyrinthData.recent(uuid)` (`labyrinth/LabyrinthData.java:409`), `recentVisit(uuid,place)` (:397), `visited(uuid)` (:414), `returnDepth(uuid)` (:491) | Yes |
| Sat, slept, opened a manor container, returns, care for an animal, deepest crossing, last retreat, names of animals | `HouseExperience.record(d,uuid)` (`house/HouseExperience.java:31`); writers at :37-77 | Yes |
| Which stories ended and how | `WitnessAccount.record(d,uuid)`, `has`, `count` (`labyrinth/WitnessAccount.java:188,199,200`) | Yes |
| What happened inside one vignette (visit, read, outcome, `Looted`, yields) | `LiteraryVignettes.personal(d,uuid,place)` (`labyrinth/LiteraryVignettes.java:52`), `ended` (:75) | Yes |
| What the reader carries from a vignette | `Keepsakes.carries` (`labyrinth/Keepsakes.java:110`), `Artifacts.carries` (`labyrinth/Artifacts.java:161`) | Yes |
| What the reader ate, read, took, replied | `HouseCorrespondence.record(d,uuid)` (`house/HouseCorrespondence.java:46`) | Yes |
| How often the reader rested | `QuietRooms` rests in `quiet_notes_0261` (`labyrinth/QuietRooms.java:87,92`) | Yes |
| What a room left behind in the manor | `HouseRemembers` (`house/HouseRemembers.java:65-87`) | Yes |
| Chalk marks made | shared state `navigation_marks` (`house/HouseCorrespondence.java:180-181`) | Shared list, counted per reader |

`labyrinth/LabyrinthData.java:561` documents `stateEntry` as "A personal snapshot without copying every other explorer's saved record".

### 6.4 Existing "bleed out" precedents (vignette to House), for part B

| What the reader did or took in a vignette | What changes in the House | Per reader | Gate on the House side | Ref |
|---|---|---|---|---|
| Kept Walt's letter (Until Evening) | The manor mailbox takes it and keeps its flag up for a House day | Yes | Any MAILBOX block | `labyrinth/LowryKeepsakes.java:36-42,55-67` |
| Resolved one of eight "experience rooms" | A subtle change in the manor, "seen or heard by that reader alone ... every block is a view sent to that reader's client and every figure exists only in packets" | Yes | `present(p)` (:128), the manor | `house/HouseRemembers.java:65-87` |
| Earned the Tether clip | One fatal fall a House day is caught, in the halls and outside, "never within a story" | Yes | `TetherClip.acts` | `labyrinth/TetherClip.java:36-41,55-65,85-88` |
| Earned Bed by Eight (He Did It) | "in the House the lamps do not go out on you": a hall light within reach of a carrier stays lit | The lamp stays lit for everyone near | In the hazard code | `labyrinth/Artifacts.java:116`; `labyrinth/LabyrinthHazards.java:333,362` |
| Earned the initial stone (Barn Well) | "Low gaps are easier going": faster crawling | Yes | None: works anywhere, vignettes included | `labyrinth/Artifacts.java:107,187` |
| Looted Holloway's camp; kept the photograph | A personal note becomes eligible on House paper | Yes | On paper | `house/HouseCorrespondence.java:158,161` |
| Left the leaf, cane tip and others | Effects in an ordinary hall | Yes | `LabyrinthPacing.ordinary(place)` | `labyrinth/Keepsakes.java:344,371` |
| Carried the bulb | A light, "in their own world or the manor, never in the halls"; "It will not light here." | Yes | Refuses elsewhere | `labyrinth/Keepsakes.java:59-60,210` |
| Heard the medium out (the seance) | Now and then in the manor, a few steps climbing somewhere behind them: "Theirs alone to hear." Once a House day | Yes | `inManor` | `labyrinth/Artifacts.java:184,301-315` |

The initial stone is already "an ability earned in a vignette that changes a House verb" (crawling). It is also the clearest case of
an effect that is not kept out of other vignettes.

**`HouseAbilities` (committed today, e56393ec2).** `labyrinth/HouseAbilities.java`, 171 lines. Doc (:20-24): "A keepsake is a thing
carried out of a story. This is the other kind of bleed: a thing the reader's body did there, which it can do once more in the House,
where the House's own rules would not have let it. It is earned in the story and spent in the House, and never the other way round".

- Record: `stateEntry("house_abilities_0824", uuid)` (:42, :64), per reader, with `Uses`, `Granted`, `Earned`, `Spent`, `Times` per
  ability; an in-memory set of what each online reader holds (`holds`, :77) "for mechanics that ask on a tick".
- Two abilities so far (:47-53): `HELD_DOOR` (Goatman: "One door in the House held the same way") and `HID_UNDER` (the elk carcasses:
  "One table in the House's halls hides them as the hides did"). Each has one use and a sentence for the account once spent
  ("Afterwards, once, in a hall of the House, I held a door the same way against what was coming up behind me. It stopped.").
- Earned by the deed as the reader's own records hold it (`did`, :88-96): a counter in the vignette's personal record
  (`GoatmanVignette.personal(d, reader).getInt(GoatmanStalking.HELD) > 0`) or an exact Witness outcome id
  (`"held_still_beneath_the_hides_and_left_by_service_path"`). Granted at the story's ending (`ended`, :121, called from
  `labyrinth/WitnessAccount.java:281`) and looked for again at every login (`reconcile`, :110; `login`, :166).
- Spent only on the House's own ground: `ready(p,a)` is `holds(p,a) && HouseGround.stands(p)` (:129); `spend(p,a,at)` (:132-146)
  records the place, dimension, position and House day. "Nothing is said when it is earned" (:32-33).
- The commit message says "nothing spends them yet", and no caller of `spend` exists outside the tests.

Neither ability concerns drawers. A drawer ability would be a third entry in `Ability`, keyed the same two ways: a flag or counter in
`LiteraryVignettes.personal(...)`, or a Witness outcome id. `MiniatureNotes.PHRASES` (T12) lists about 61 outcome ids with their plain
wording, which is the ready list of "what a reader's hands did" to choose from.

---

## 7. The writing rules visible in the existing texts

### 7.1 Stated

- `docs/FEET_UP_LATER_0_4_383.md:66`: "All House writing: never the reader's gender, never a colour, never an age, and nothing explained."
- `docs/BIKE_NIGHT_PROPOSAL.md:333`: "the House's writing never genders the reader, never names a colour or an age, never tells the
  reader how they feel;"
- `docs/CURSED_FILM_PROPOSAL.md:109`: "The House's writing rules apply to every line: it never genders the reader and never names a colour
  or an age."
- `docs/HOUSE_READ_DESIGN.md:549`: "The House's own writing never genders a reader. Accounts, miniature cards, Witness lines and the House
  of Leaves use the reader's name or 'you', whatever `SELF` says."
- `labyrinth/HouseReadWardrobe.java:16-17`: "No line genders the reader or names a colour or an age; the coat's own past may be anyone's."
  The owner, quoted there: "The text should be describing the clothing rather than the player".
- `labyrinth/HouseReadProse.java:8-9`: "Only observations are recited, never categories, and the reader is always 'you'."
- `labyrinth/QuietNotes.java:10`: "Nobody here knows the reader, so nothing here says who the reader is."
- `docs/NOTES_AND_FURNITURE_0_4_21.md:7`: "No chat announces the interpretation, identifies a writer as a monster or diagnoses the reader."
  Line 20: "Personal references use only the Minecraft profile and native in-game facts."
- The same rule is repeated across the release notes (`docs/FALLOW_0_4_672.md:112`, `docs/KITCHEN_TABLE_0_4_168.md:94`,
  `docs/PELL_HOUSE_THINGS_0_4_522.md:63`: "Each thing answers a hand with what is there ... None says what it means, and none names a
  colour or an age.").
- Two proposal documents say speech goes in the conversation panel and over heads and not in chat
  (`docs/PROJECT_REVIEW_2026_11_10.md:23`, `docs/THREE_VIGNETTES_PROPOSAL_2026_11_17.md:28`; read earlier in this job, not re-opened today).

### 7.2 Enforced by tests

- `gametest/ArtifactTests.java:71`: every artifact line is matched against a list of colour words and gendered pronouns.
- `gametest/HouseReadTests.java:229` ("the House's story never genders the ..."), :317 (garment histories may not contain "boy", "girl",
  "young", " old ", "white", "black", "brown").
- `gametest/LiteraryTests.java:1904`: "no pronoun is guessed for the reader".
- `gametest/BikeNightTests.java:841`: "the park's own lines name no colour, gender the reader never, and do not say how they feel".
- Nothing tests the `DomesticSearch` lines, the keepsake names, the chair hints or the `HouseKeeping` lines for these words.

### 7.3 Observed in the lines a hand on furniture gets today

- Second person, present tense, plain short sentences. No exclamation marks. No feeling named. Nothing explained.
- A found thing is a noun phrase and one telling detail: "A bus timetable folded down to the last run on Sunday."
- Absent people are named freely (BEN, Leah, Dad, Eli, M, Martin, Kit, Ada). The reader is never named or described.
- The two prompts are spare: "Nobody would miss it. Crouch, and it is yours." / "You take it with you." / "Your hands are full."
- An instruction is given once per reader and then never again (`labyrinth/DomesticChairs.java:16-18`).
- Where each kind of line appears: a finding goes to chat, plain (`labyrinth/DomesticSearch.java:99`); "not yet" lines and the hall
  drawer's lines go to the action bar in grey italic (`labyrinth/PuzzleRooms.java:179`, `house/HouseKeeping.java:537`,
  `labyrinth/QuietRooms.java:131`); found writing opens as a vanilla book in a named hand (`HouseWriting.WritingStyle`).
- The House itself says, through Tom, that "The cupboards further along are mostly empty." (`labyrinth/LabyrinthLighting.java:142`).

### 7.4 Tensions with the owner's rule in what already exists

- Colour words in the drawer lines: "the red bed" (`labyrinth/DomesticSearch.java:40`, inside a scrap signed M), "red carpet" (:41),
  "Black grease" (:47), "blue thread" (:48), "brown paper pattern" (:84); and the item name "Ada’s Blue Thread"
  (`src/main/resources/assets/the_oldest_house/lang/en_us.json:2619`).
- Colour and age in found writing by fictional people: "One blue sock. One grey sock." (`house/MarginaliaTexts.java:130`), "The rug in
  the big bedroom was red." (`house/HouseNotes.java:35`), "Leah, age 7" (`labyrinth/DomesticStories.java:20`).
- None of these genders the reader or gives the reader an age. Whether a colour in the description of someone else's thing breaks the
  rule is the owner's call (open question 7).

---

## 8. How the existing code keeps several readers apart

| Pattern | Where | Note |
|---|---|---|
| A UUID-suffixed flag inside one shared tag | `labyrinth/DomesticSearch.java:87,94`; `labyrinth/DomesticChairs.java:16` | The whole tag is copied on read and rewritten on write (`labyrinth/LabyrinthData.java:555,623`). It grows by one key per reader per take and is never trimmed |
| One record per reader in a named state | `stateEntry(ID, uuid)` / `setStateEntry` (`labyrinth/LabyrinthData.java:561,587`): `house/HomeBelongings.java:52-58`, `labyrinth/HouseRead.java:30`, `labyrinth/WitnessAccount.java:188`, `labyrinth/Keepsakes.java:465`, `labyrinth/LowryKeepsakes.java:39` | The cheaper pattern. `setBoundedStateEntry` (:596) caps a state's size |
| One record per reader per vignette | `LiteraryVignettes.personal(d,uuid,place)` (`labyrinth/LiteraryVignettes.java:52`) | Used by `ZampanoDrawers.pulled` |
| An own SavedData with a map by UUID | `house/HouseKeeping.java:82,122` | |
| An owner mark in the item | `LiteraryVignettes.OWNER` (`labyrinth/LiteraryVignettes.java:40`); `CorrespondenceReader` (`house/HouseCorrespondence.java:72`); `LetterTo` (`house/HomeLetters.java:68`); `InquiryReader` (`house/ExpeditionInquiry.java:25`) | The domestic keepsakes have none |
| A menu built per opening, per reader | `house/HouseMarginalia.java:62-65`; `labyrinth/DomesticRecordBlockEntity.java:28-41`; `labyrinth/QuietRooms.java:134`; `house/HouseKeeping.java:414,473` | "The provider creates a separate container and page counter for every reader." |
| A shared look with per-reader contents | `labyrinth/ZampanoDrawers.java:24-30,53-105` | In-memory map of who has which drawer open; `settle`; a sweep every 10 ticks |
| A view only one reader's client receives | `house/HouseRemembers.java:65-69,101` | Nothing saved in the world |
| Shared block state | `OPEN` (`labyrinth/UncannyFurnitureBlock.java:33`), `ACTIVE`, `STAGE`, `PRESENT` | Both door blocks refuse to swing into a living body (`labyrinth/UncannyFurnitureBlock.java:64-67`; `labyrinth/DomesticFittingBlock.java:100-102`) |
| Shared and finite | `labyrinth/DomesticRecordBlockEntity.java:15,25`; `labyrinth/DomesticFridge.java:13`; every vanilla container; `house/HouseNotes.java` | First come, first served |
| Text to the actor, sound to the room | `labyrinth/DomesticSearch.java:99-100` | `displayClientMessage` to one player; `playSound(null, ...)` to all near |
| A body in the way stops furniture | `Occupancy.anyone` (`labyrinth/DomesticSearch.java:115`) | |

---

## 9. Gates available for "the House's own place, never a vignette"

### 9.1 `HouseGround`, the gate written for this work (committed today, a73fdf0c9)

`labyrinth/HouseGround.java`, 84 lines. Doc (:15-18): "The owner: 'Each vignette is its own isolated world. Things can bleed out, but
never in'. This is the one line that rule is kept on. Everything the House lets a reader's hands do in its own halls and rooms asks
here first, and so does everything a story left on a reader to be used in the House afterwards. A story never has to teach one of the
House's mechanics, and none of them works inside a story." And (:23): "'Is not a vignette' and 'is gray' are both the wrong
question, which is why this class exists."

| Call | Answers | Ref |
|---|---|---|
| `own(place)` | The place is `Kind.GRAY`, not one of `ANNEXES`, not copied per reader (`SceneInstances.copyable`), and carved (`slot()>=0`, `room()!=null`) | :37-40 |
| `ANNEXES` | "Gray to the dealer and a story's all the same": HOTEL_GROUNDS, HOTEL_HALLWAY, FEET_UP_LATER, SPEAK_UP | :32-34 |
| `at(level, pos)` | The House's own place a **position** is in, in this level; null in a story, a copy, a private room, **the manor** or anywhere else. Position and dimension are checked together (`NovelRooms.dimension(place)`), because yard places are in the OUTSIDE dimension | :43-50 |
| `vestibule(level, place, pos)` | Whether a position is in the strip south of the place's door. "The House copies the hall an arriving reader left over that strip on every arrival, so nothing a reader does there is kept, and furniture near the door they left stands in it a second time." | :52-61; the strip is `LabyrinthPlaces.localVestibule()`, `labyrinth/LabyrinthPlaces.java:176-179` |
| `manor(level, pos)` | Whether a position is inside the manor, in INTERIOR | :63-68 |
| `hall(p)` | The House's own place a living, non-spectating reader stands in; null in the manor | :70-73 |
| `stands(p)` | Alive, not a spectator, in one of the House's own places or the manor, and not taken by the finale | :75-83 |

`gametest/HouseGroundTests.java` walks every place (:25-48: "the House's own ground is every gray place but the annexes", exactly four
annexes) and checks positions (:52-73: a hall is found only in its own dimension; a story's slot, "door strip included", is never
found; a yard hall is found outside).

What it settles for drawers:

- A drawer verb should ask `HouseGround.at(level, clickedPos) != null || HouseGround.manor(level, clickedPos)` about the **block**, and
  `HouseGround.stands(p)` about the reader. `at` returns null for the manor, so the manor needs its own branch.
- A drawer inside a door strip (`vestibule`) is a copy of furniture that stands in another hall, and nothing done there is kept.
  Any per-position, per-reader record must leave the strip out.
- INTERLUDE rooms ("never one of the private rooms"), story copies and the four annexes are out. That answers three questions this
  map would otherwise have left open.
- The four homes still count. `placeAt` (`labyrinth/LabyrinthPlaces.java:251-262`) looks a position up in each place's box from
  `reaches` (:274-286), which is `reach` (:219-227), which is `slotBounds` (:201-211), which starts from `placeBounds` (:183-196);
  and `placeBounds` widens a hall's room by every home that hangs off it (`DomesticLives.extend`, called at :189, defined at
  `labyrinth/DomesticLives.java:52-56`). So `HouseGround.at` names STRAIGHT_HALL, BENT_HALL or CROSS_HALL for a home's cells, and
  a search verb gated on `HouseGround.at(clicked position)` keeps the existing home drawers. The box is widened whether or not
  the world built that home. Read from the code, not run.

What it does not do yet: nothing but `HouseAbilities` calls it (`git grep "HouseGround\."` finds `labyrinth/HouseAbilities.java:129,137`
and the tests). `DomesticSearch`, `DomesticChairs`, the paper handler, the mailbox handler and every block-level use method are
unchanged.

### 9.2 Older and narrower gates

- Kinds (`labyrinth/LabyrinthPlace.java:820-836`): GRAY "Connective: dealt freely, never counted as a vignette."; INTERLUDE "Private
  ordinary moments; never a story, source or random gray deal."; ONE_SHOT, RECURRING, MULTI_VISIT (the vignettes); HALLWAY "Not a
  carved place at all." `isVignette()` (:910) is the three vignette kinds; `isGray()` (:1001) is GRAY alone.
- Where a position is: `LabyrinthPlaces.placeAt(origin,pos)` (`labyrinth/LabyrinthPlaces.java:252`), `base(origin,place)` (:138);
  the manor: `HouseExperience.inManor(p,pos)` (`house/HouseExperience.java:33`).
- Whether a reader is inside a running story: `LiteraryVignettes.current(p)` (`labyrinth/LiteraryVignettes.java:102`),
  `NovelVignettes.current` (`labyrinth/NovelVignettes.java:62`), `HotelVignette.current` (`labyrinth/HotelVignette.java:85`),
  `ClassicsVignettes.current` (`labyrinth/ClassicsVignettes.java:68`), `LiteraryCopies.placeAt` (`labyrinth/LiteraryCopies.java:67`).
- Before `HouseGround`, the fullest gate for this distinction was `TetherClip.acts` (`labyrinth/TetherClip.java:55-65`), still used by
  the Tether clip:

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

  Its doc (:39-40): "out in the world, and in the House's halls and on its great staircase; never within a story". It tests where the
  player stands, not where the clicked block is; it returns true outside the House; and it treats INTERLUDE rooms and the staircase as
  allowed. `HouseGround` differs on all three.
- Narrower sets: `LabyrinthHalls.isHall` (`labyrinth/LabyrinthHalls.java:17-20`: STRAIGHT_HALL, BENT_HALL, CROSS_HALL, QUIET_ROOM and the
  `HallVariations.domestic` halls, `labyrinth/HallVariations.java:16-23`); `LabyrinthMaze.isMaze` (`labyrinth/LabyrinthMaze.java:28`);
  `LabyrinthPacing.ordinary` (`labyrinth/LabyrinthPacing.java:23`); `SolitaryHand.ordinary` (`house/SolitaryHand.java:19`);
  `QuietRooms.is` (`labyrinth/QuietRooms.java:56`).
- GRAY is not the same as "the House's own" (this is what `HouseGround.ANNEXES` encodes):
  - HOTEL_GROUNDS (`labyrinth/LabyrinthPlace.java:204`) and HOTEL_HALLWAY (:63) are `Kind.GRAY`, but `HotelVignette.current`
    (`labyrinth/HotelVignette.java:85`) counts a reader in either of them as inside the hotel story.
  - FEET_UP_LATER (:642) is `Kind.GRAY` and is the vignette FEET_UP's house (:384) seen later, with 14 drawer-bearing pieces hanging
    where the floors were (`labyrinth/FeetUpRooms.java:274`).
  - SPEAK_UP (:594) is `Kind.GRAY` and is listed as an annex; I did not read why.
- None of the block-level use methods has any place gate (`UncannyFurnitureBlock`, `VignetteInteriorBlock`, `DomesticFittingBlock`,
  `DomesticRecordBlock`), and neither do `HouseMarginalia.onRightClick` or `LowryKeepsakes.use`. They work wherever the block stands.

---

## 10. Risks for the planned work

1. **The gate exists but nothing on furniture uses it.** `HouseGround` (section 9.1) draws the line, including the four GRAY places
   that belong to a story (HOTEL_GROUNDS, HOTEL_HALLWAY, FEET_UP_LATER with its 14 chests of drawers, bedside tables and desks,
   SPEAK_UP). But `DomesticSearch`, `DomesticChairs`, `HouseMarginalia.onRightClick`, `LowryKeepsakes.use`, `ExpeditionInquiry.use`
   and every block-level `useWithoutItem` still decide by block, dimension or footprint. A drawer verb written by copying
   `DomesticSearch` and widening its place test with `isGray()` or `!isVignette()` would get it wrong in exactly the places
   `HouseGround` was written for. Refs: `labyrinth/HouseGround.java:23,32-40`; `labyrinth/DomesticSearch.java:57-65`;
   `labyrinth/FeetUpRooms.java:274`.
2. **Existing keepsake and artifact effects are not all kept out of vignettes**, which already contradicts "never in": the initial
   stone's crawl speed (`labyrinth/Artifacts.java:187`), the rabbit's foot and the elk's tooth (`labyrinth/Keepsakes.java:165-184`), and
   the chalk's softened fall, gated only by `HouseDimensions.isHouseDimension` (`labyrinth/Keepsakes.java:460-464`). Part B will be read
   against these.
3. **Furniture that already answers a click.** Desks (`house/ExpeditionInquiry.java:36-39,65-71`), the hall chest of drawers and hall
   stand (`house/HouseKeeping.java:327-341`), mailboxes (`labyrinth/LowryKeepsakes.java:55-63`), the study lectern
   (`house/HomeLetters.java:34-43`), papers lying on top of drawers and barrels (`house/HouseMarginalia.java:52-64`;
   `house/HouseFurnishings.java:97-120`). A new drawer verb on the same blocks can swallow or be swallowed by them.
4. **`HouseholdFurnitureBlock` has no open state and no use method** (`house/HouseholdFurnitureBlock.java:25-32`). A drawer that visibly
   opens there needs a new block state and art; a text-only drawer (as in `DomesticSearch`) needs none. `UncannyFurnitureBlock`'s DESK
   and BEDSIDE likewise never show open (`labyrinth/UncannyFurnitureBlock.java:29`).
5. **Crouch already means three things on furniture**: take a keepsake (`labyrinth/DomesticSearch.java:91`), push or turn or crawl under
   (`labyrinth/DomesticChairs.java:42-43,52`), and "do not sit" (`house/HouseSitting.java:147`). The verbs only run with an empty main hand
   (`house/HouseSitting.java:139`), and a keepsake in hand makes the hand not empty.
6. **Per-reader flags in one shared tag.** Generalising `DomesticSearch`'s key scheme to every drawer in the House puts
   (drawers x readers) keys in `domestic_lives_0128`, copied and rewritten whole on every click
   (`labyrinth/DomesticSearch.java:66,87,94`; `labyrinth/LabyrinthData.java:555,623`). `stateEntry`/`setStateEntry` exist for this (:561, :587).
7. **The note catalogues are pinned.** Exactly 108 letters (`house/CorrespondenceTexts.java:37-38`) and exactly 23 hall notes
   (`house/HallNotes.java:30-31`); saved cursors index the combined list (`house/HouseCorrespondence.java:33-45`, "saved cursors and
   legacy IDs keep their meaning"). Drawer text cannot be added by appending to those files, and binding drawers to the catalogue
   spends each reader's finite originals faster (:123).
8. **Shared finite things break the 0.4.824 rule if drawers reuse them.** `DomesticRecord` originals
   (`labyrinth/DomesticRecordBlockEntity.java:15,25`), fridge food (`labyrinth/DomesticFridge.java:13`), every barrel and cache, manor loot.
   In a server with several readers the first one empties them.
9. **Barrels are real inventories.** The House's cupboards and bedside drawers in the manor and the hall fragments are vanilla
   barrels (`house/HouseBuilder.java:40-43`; `house/HouseFurnishings.java:113`). A search verb on a barrel competes with the vanilla
   container screen, with `HouseMemory` (`house/HouseMemory.java:30-39,144`), with `HouseExperience.opened`
   (`house/HouseExperience.java:54`) and with the test "the selected kitchen's original barrel is retained"
   (`gametest/DomesticLivesTests.java:134`).
10. **Stated promises that a drawer feature changes.** "Decorative drawer fronts do not introduce new storage rewards."
    (`docs/NOTES_AND_FURNITURE_0_4_21.md:26`); "Opening a door never creates food or changes an account."
    (`labyrinth/UncannyFurnitureBlock.java:17`); "no loot, quest or Witness source" (`labyrinth/DomesticRegistry.java:13`); "Decoration
    upgrades touch exact furniture states and clear paper surfaces, never containers or actors." (`house/HouseFurnishings.java:15`);
    "No extra narration, loot or personal story gates." (`labyrinth/VignetteInteriorBlock.java:19`); Tom's "The cupboards further along
    are mostly empty." (`labyrinth/LabyrinthLighting.java:142`).
11. **The House's read is sensitive.** Traits are private to the reader ("Nothing here is sent to another reader's client or written
    to the playtest log", `labyrinth/HouseRead.java:11`), can be switched off by the server (:56), and may only surface as observed acts
    (`labyrinth/HouseReadProse.java:8-9`). A drawer line that other readers can see in chat, or that states a category, breaks that.
12. **The domestic keepsakes can change hands.** They carry no owner mark (`labyrinth/DomesticRegistry.java:34`), unlike every vignette
    keepsake. An ability hung on carrying one would pass to whoever holds it.
13. **Words.** The existing drawer lines and one item name use colour words (7.4) and no test reads them. New lines written "in the
    same voice" would inherit the habit.
14. **The search verb depends on the drag verb.** A wardrobe top needs something to stand on (`labyrinth/DomesticSearch.java:77-79`), and
    dragging only works in the homes today (`labyrinth/DomesticChairs.java:47-51`). Spreading one without the other leaves a prompt
    that cannot be satisfied.
15. **The door strip.** Each place's slot includes a strip south of its door which the House overwrites with a copy of the hall the
    arriving reader left; "nothing a reader does there is kept, and furniture near the door they left stands in it a second time"
    (`labyrinth/HouseGround.java:52-61`). `HouseGround.at` still returns the place for a position in its own strip
    (`gametest/HouseGroundTests.java:63`), so a drawer verb must test `vestibule` itself or a reader can find the same drawer twice,
    or lose what a position-keyed record said.
16. **Dimension.** `DomesticSearch` and `DomesticChairs` require `HouseDimensions.INTERIOR` (`labyrinth/DomesticSearch.java:58`;
    `labyrinth/DomesticChairs.java:38`). Some of the House's own places are in the OUTSIDE dimension (the yards;
    `labyrinth/NovelRooms.java:23-24`; `gametest/HouseGroundTests.java:59`). A verb gated on INTERIOR silently does nothing there.
17. **Text in chat is seen by one reader, but sound and block changes by all.** The drawer sound plays for everyone near
    (`labyrinth/DomesticSearch.java:100`), and a shared open state (if one is added) is toggled by any reader. `ZampanoDrawers.settle` and
    `sweep` exist because of that (`labyrinth/ZampanoDrawers.java:89-105`).

---

## 11. Open questions

1. Answered in code today, to be confirmed as the owner's intent: the 7 INTERLUDE rooms are not the House's own ground
   (`HouseGround.own` requires `Kind.GRAY`, `labyrinth/HouseGround.java:38`; the doc says "never one of the private rooms"). The House's
   read of the reader is gathered in those rooms, so "what the House read of you turns up in a drawer" would be an INTERLUDE-to-House
   bleed, which the owner's rule as quoted does not name either way.
2. The great staircase and its leak rooms: `HouseGround.at` returns a place only for a position inside one of the House's own
   `LabyrinthPlace` rooms, and the leak rooms are not `LabyrinthPlace` entries (`labyrinth/StaircaseHouseholdRooms.java:13-17`), so
   they read as not the House's own. They hold bedside tables and chests of drawers. I did not run this and did not check where the
   staircase sits relative to any place's bounds.
3. Answered in code today: HOTEL_GROUNDS, HOTEL_HALLWAY, FEET_UP_LATER and SPEAK_UP are a story's annexes and get no House verbs
   (`labyrinth/HouseGround.java:32-34`).
4. Should the existing ungated keepsake and artifact effects be closed off inside vignettes as part of this work (risk 2)?
5. Should every drawer follow the 0.4.824 rule (each reader finds their own), while fridge food, home papers and barrels stay first
   come, first served? Or should those change too?
6. May drawers use the two unused text sets, `HouseExperience.traces` and `MarginaliaTexts.interlude`? Were they retired on purpose?
7. Are colour words acceptable when the House describes someone else's thing ("blue thread", "red carpet"), or must the existing
   drawer lines and "Ada’s Blue Thread" be rewritten?
8. Should the domestic keepsakes gain an owner mark or an effect? They are the natural hook for a "taken from a drawer" ability, but
   they come from a GRAY place, so they are not a bleed-out from a vignette.
9. Are the manor's barrels and the fragments' barrels to stay plain vanilla containers, or become searched drawers? The first keeps
   every existing promise; the second is where most of the House's "drawers" actually are.
10. Not determined in this job: whether bare barrels in other GRAY builders are filled elsewhere (5.3); the click behaviour of
    `FoldBlock`, `SettlingBlock`, `HazardBlock`, `HouseReadPropBlock` and `TractHouseBlock`; the exact final furniture of QUIET_ROOM
    at (-3,0,-12) and (2,0,-13); a full furniture census of all 153 GRAY places; whether a cancelled click still reaches the
    `HouseSitting` dispatch.

---

## 12. Quick reference: the saved state each mechanic uses

| State | Kind | Keyed by | Used by | Ref |
|---|---|---|---|---|
| `domestic_lives_0128` | one shared tag in `LabyrinthData` | home key; UUID-suffixed flags | homes built / sealed, drawer takes, bookcase passage, chair hints | `labyrinth/DomesticLives.java:19`; `labyrinth/DomesticSearch.java:66,87`; `labyrinth/DomesticChairs.java:16` |
| `house_correspondence_0431` | `LabyrinthData` state, entry per reader | UUID | papers: bindings, cursors, taken copies, remarks, the Solitary Hand's wait | `house/HouseCorrespondence.java:26,46` |
| `house_experience_0427` | `LabyrinthData` state, compound per reader | UUID | sat, slept, returns, care, study letters | `house/HouseExperience.java:29,31` |
| `home_belongings_04110` | entry per reader | UUID | camp deposits | `house/HomeBelongings.java:30,52-58` |
| `quiet_notes_0261` | per reader | UUID | rest count, which quiet note | `labyrinth/QuietRooms.java:87,92` |
| `house_read` | entry per reader | UUID | traits and `Seen` observations | `labyrinth/HouseRead.java:14,30` |
| `house_remembers_0190` | per reader | UUID | manor echoes of eight rooms | `house/HouseRemembers.java:87` |
| `keepsakes_0198` | entry per reader | UUID | keepsake effect timers | `labyrinth/Keepsakes.java:95,465` |
| `artifacts_0199` | entry per reader | UUID | artifacts given, the sitting's day | `labyrinth/Artifacts.java:78,307` |
| `house_abilities_0824` | entry per reader, plus an in-memory set of what each online reader holds | UUID | abilities earned in stories: uses left, granted, where spent | `labyrinth/HouseAbilities.java:42,64-77` |
| `expedition_inquiry_0461` | per reader | UUID | hallway papers | `house/ExpeditionInquiry.java:24` |
| `staircase_pages_0427` | per reader | UUID | staircase pages | `labyrinth/StaircaseWriting.java:14` |
| `lowry_post` | entry per reader | UUID | the mailbox | `labyrinth/LowryKeepsakes.java:39` |
| per-vignette personal state | entry per reader per place | UUID | every vignette's own flags; Zampanò's pulled leaves | `labyrinth/LiteraryVignettes.java:52`; `labyrinth/ZampanoDrawers.java:33,73` |
| Witness account | entry per reader | UUID | story outcomes | `labyrinth/WitnessAccount.java:188` |
| `navigation_marks` | one shared list | | chalk marks | `house/HouseCorrespondence.java:181` |
| `furnishings_0421` | state id of the decoration pass | | which rooms were dressed | `house/HouseFurnishings.java:17` |
| `the_oldest_house_keeping` | own SavedData | UUID | the hall drawer and stand | `house/HouseKeeping.java:82,122` |
| `the_oldest_house_memory` | own SavedData | container position | what manor containers first held | `house/HouseMemory.java:40` |
| `the_oldest_house_mother` | own SavedData | entry id, owner UUID | what the Mother or a vignette took | `labyrinth/MotherCollection.java:25` |
| block state `OPEN` / `ACTIVE` / `STAGE` / `PRESENT` | in the chunk | position | doors, cupboards, fittings, home papers | `labyrinth/UncannyFurnitureBlock.java:33`; `labyrinth/DomesticRecordBlock.java:25` |
| block entities | in the chunk | position | home papers' originals; every vanilla container | `labyrinth/DomesticRecordBlockEntity.java:17` |

State API: `LabyrinthData.state(id)` returns a copy of the whole tag (`labyrinth/LabyrinthData.java:555`); `stateEntry(id,key)` one
entry (:561); `putStateEntry` (:577); `stateKeys` (:582); `setStateEntry` (:587); `setBoundedStateEntry` (:596); `setState` (:623).


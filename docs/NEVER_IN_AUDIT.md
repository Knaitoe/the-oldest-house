# Never in: where things cross into a story

The owner's rule: "Each vignette is its own isolated world. Things can bleed out, but never in." This page lists every place
the code lets something from the House, or from another story, act inside a story. It was written after the House hands
work (candidate 0.4.824), which kept the rule for everything it added (`HouseGround`, `HouseHands`). Nothing listed here was
changed. All of it predates that work, and some of it is stories built on purpose to speak to one another, which only the
owner can rule on.

How it was checked:

- The eight crossings recorded while reading the House (design section 8, `docs/design/specs/2026-12-20-house-hands-design.md`)
  were each traced through the code. Four are real, three are not crossings, and one runs outward only.
- Then state, events and things were swept for crossings nobody had recorded. Thirty were found. A second reader tried to
  refute each one: 28 stood and 2 were already recorded. Duplicates are merged below, so there are 21 entries.
- Line numbers are as of commit `2040f7fcb`. They will drift, but the gates named here will not.

"The House into a story" means a House mechanic, House state or House thing acting inside a story. "Story into story" means
something earned or set in one story acting inside another. Both break the rule, because each story is its own world.

## The eight recorded, checked

| | Recorded as | Verdict |
|---|---|---|
| K1 | The House's chalk and trail spool | **Real** (the House into a story, high). `NavigationAids.allowed` (37) asks only "alive, not watching". In a story the chalk draws on walls, floors and even doors instead of opening them, and a string knotted in a hall lays line through the story. `NavigationAids.onRightClick` (registered at HIGHEST) takes every click while either is in hand, so the story's own doors and props never get it. The House's tampering with marks (`alterOne`, 198; `GrowlChanges.placeFor`, 39) tests `isGray()`, which takes in the four story annexes. `Playtest0488Tests` pins the crossing in Miniatures. The stubs of chalk the House's stores hold (0.4.825) are this same chalk; the ball of string that winds a spool does not answer in a story. |
| K2 | Food going off, by dimension | **Real** (the House into a story, medium). `FoodGoesOff.tick` (89) counts "inside" as any House dimension, so food a story hands out (Pinehook's burger, Costume Night's apple and candy) starts to go off there, and food carried in keeps going off. Usher and the Storeroom already strip the clock themselves. |
| K3 | Story-earned effects with no gate on other stories | **Real** (story into story, high). The hunter's tag (`Artifacts.seen`), the tally counter (`TallyCounterItem.click`, `watch`), the hide smell (`ContestTrades.smell`), the Goatman's haunting (`GoatmanHaunt.hauntsHere`), the Mother's follower (`MotherOfStrays` `owed`, `lurkSpot`), the chalk stub (`Keepsakes.chalkFall`), body and face loss (`BodyLoss`, documented as permanent through every door, so that one is the owner's call). Each tests at most "a House dimension", which every story is in. |
| K4 | The courtyard cats fed through the House's stray feeding | **Real** (the House into a story, medium). The courtyard's cats carry the House's stray flag. `LabyrinthEncounters.feedStray` (104) tests only the dimension, so one fish tames a courtyard cat with the House's advancement and the House's follow order. The same happens with Barn Well's dog and cat. |
| K5 | Johnny in a doorway blocking a House door at a story | **Not a crossing.** Johnny stands only in the House's own ordinary halls (`HallWalkers.onArrive`, 186) and bars only their own dealt doors (`wayOn`, `blocks`). He holds the House's side of the House's own door. |
| K6 | The hotel's record written from the gray hotel hallway | **Not a crossing.** The hallway is the hotel's own annex (`HouseGround.ANNEXES`). The hotel writes its own record, about its own corridor, read only by its own code. |
| K7 | The child's room hiding a House door | **Not a crossing.** The room masks its own doorway, inside its own room box, on its own reader's screen only. |
| K8 | The Red Room waking a sleeper deeper in the House | **Outward only, which is allowed.** The story's own bed moves its reader out into the House's first halls. |

## Found since: the House into a story

1. **The hotel's ledger of deaths and lost pets** (high). `HotelVignette.death` (337) files every player death and every tame
   pet's death, anywhere, in the hotel's record, with where it happened. Five stories read it: the hotel's scarred guest, the
   Cold Room's offer and voice, Three Fingers' wish for a lost pet, Kept's machine and Confession's "missing" question. A
   death in the House or in one story changes words and choices in the others. It is a story-into-story crossing as well.
2. **Kitchen dishes** (high). `KitchenCooking.eaten` (183) decides "inside the House" by dimension. A dish from the House's
   kitchens (the familiar kitchen's stove among them) carried into a story and eaten there gives the House's lift:
   Regeneration, Absorption, Haste, Speed, Resistance, Fire Resistance, and poison and hunger cleared.
3. **The House's systems in the story annexes** (medium). The hall darkness by depth and the moving lights
   (`LabyrinthLighting`, 224 and 248), the Minotaur's Growl (`Growl`, 152) and its "changes" (`GrowlChanges`) decide by
   "gray" or "not a story", so they act in the hotel's hallway and the other annexes, which `HouseGround` names a story's.
4. **The House's strays, and its companion orders** (medium). A stray tamed in the halls is set to follow
   (`CompanionOrders`, 170), and every door carries following companions in with the reader, no place asked
   (`HouseInternalTeleport.shift`). Inside the story the House's EXIT and DEEPER orders still guide, and the story's own
   scripts (Goatman, Ted the Caver, A Good Night Out) act on the House's animal.
5. **Confession** (medium). Its answers are built from what the House saw in its quiet rooms (`HouseRead`), from every
   conversation the reader had anywhere (`TalkHistory`), and from the hotel's ledger (`ConfessionMemory`, 32). When the House
   "knows better", its correction is written into the story's own pages.
6. **Kept and the Cold Room** (low). Kept's machine names the other stories a reader walked out of, from the House's record
   of returns (`HouseExperience.returned`, 84; `Kept`, 415). The Cold Room's voice quotes the reader's own House journal
   (`ColdNight`, 198), a fourth place the journal is quoted, inside a story.
7. **A knock on a House door, or the door shutting** (low). `DoorSounds.knock` (196) and `changed` play at the door's far side,
   inside the story behind it, and cue anyone within six blocks there.
8. **Torn journal pages** (low). `TornPageItem.useOn` (42) pins a page on any wall, a story's included, where it stays and
   counts toward the House's six (`TornPages`, 160 and 304).

## Found since: story into story

1. **Last Seen and the corner house** (high). In Last Seen's shared day, a reader who holds the corner house's ending brings
   in its girl and her grown brother (`LastSeen.corner`, 1328), in front of every reader there, whether or not they played it.
2. **The Indian Lake stories** (high). `IndianLakeProgress` exists to carry consequences between them: the Drowned Town's roof
   sets the dead on the Preserved Cave's shore for the whole world; the Shallows' record changes Winter Lake's and Movie
   Night's text; Costume Night and Movie Night read other endings; the Drowned Town's essay names every reader who threw her
   in, in the Shallows.
3. **The Plain's photograph** (high). Held still, it makes any Enemy hunting the reader from six to 48 blocks away lose them,
   and keeps it from looking again (`Keepsakes.photograph`, 173; `target`, 324). In the Last Crossing the Undertow drops the
   reader.
4. **The Painted Interior's bone ring and Missing Sleep's mirror** (high). `UncannySenses` (45) outlines every humanlike body
   within 14 blocks, through walls, in any place. Inside Elk Carcasses it shows the killer the story is built on hiding from;
   inside the Last Crossing, the Undertow.
5. **The Dead Air breaker** (medium). It does nothing in the House and works only inside Elk Carcasses: while it is quiet,
   the killer cannot see the reader (`DeadAirGame.quiet`, 150; `WorkPrint.unseen`, 472; `ElkHunt.sees`, 487).
6. **Other story rewards with no place test** (medium). Layered Man's blade slows whatever it strikes, story hunters too
   (`Artifacts`, 212). The Séance planchette points out unseen hunters in any story (183). Camp Blood's whistle pulls the
   reader's animals from 64 blocks around into the story they stand in (355). Movie Night's stub pushes boats and Barn Well's
   stone speeds a crawl anywhere. The Dare in the Dark candle shows the invisible in any story, and the Séance's sitting record
   and the Silo's vial can be used in any story. Ted the Caver's breath works under any story's water
   (`ContestTrades.breathe`, 151). The Holy Rabbit's foot and knife and the Mapping Interior's bead (`Keepsakes`, 169, 244,
   260), and the Elk Fan's tooth, work in every story.
7. **He Did It's drawing** (medium). `TheDrawing.holdsOpen` (126) keeps a door open behind the reader one day in four, and
   its only caller shuts story entry doors too, so it leaves other stories open to the hall and cues there.
8. **The Last Stop's elk** (medium). A reader she follows home who then kills a young animal in their own world sleeps
   nowhere until the next day (`ElkFollows.sleep`, 197), so the Red Room's, Karen's room's and the hotel's beds are refused
   too.
9. **The Mother of Strays, at a death** (medium). When a reader dies in any story, her handler takes their following pets
   into her collection and removes them from that story (`MotherOfStrays`, 353). She also keeps pets and items lost in
   stories.
10. **The Mother's released pets** (medium). Every time a reader changes dimension, every pet she gave back is pulled to their
    side, sitting or not (`onDimensionChanged`, 639), so the animals arrive inside whatever story the reader enters.
11. **The grounding static** (low). The static a dread story's ending leaves runs five minutes wherever the reader goes
    (`Grounding`, 45 and 86), so it carries into the next story.
12. **The Whale's envelope and Tether's clip** (low). Both stop at stories but not at the annexes `HouseGround` names a
    story's: the envelope ends a hotel, Feet Up or Speak Up visit from inside it, and the clip would catch a fall in two of them.
13. **The Line's wound line** (low). It cannot be dropped, and comes off on waking, in whatever story the reader is in
    (`Line`, 209 and 223).

## What closing them would take

- Most of these are a missing gate, and the code's own notes say the thing was meant for the House or for the reader's own
  world only: K1, K2, K3, K4, the kitchen dishes, the annex systems, the strays and orders, the knock, the torn pages, the
  photograph, the ring and mirror, the breaker, the other rewards, the drawing, the elk, the Mother's two, the static, the
  envelope and clip, the wound line. One test covers nearly all of them: the reader stands on the House's own ground
  (`HouseGround.stands`), or is in their own world, never in a story. Several story tests pin today's behavior and would
  change with it (`Playtest0488Tests`, `SceneReviewTests`, `FoodGoesOffTests`).
- Five are stories written to speak to one another, which the rule would forbid: the hotel's ledger, Confession, Kept and the
  Cold Room, Last Seen and the corner house, and the Indian Lake stories. These need the owner's word before anything changes.
- Two found in the sweep were already recorded and are left out above: the House's read of the reader casting stories, and the
  House's body worn in stories (both "who the reader is, not what they can do", house-hands notes, `maps/bleed.md`).

## Found by the review of December 22

Eight more, by reading the code at 0.4.826. Like the rest, none of them was changed: they wait for the same ruling.

1. **The Cabin's snow globe** (story into story, high). A reader who kept the whole globe is refused their death in any place, a story's
   own ending included: the horns in Stillness, the closing storeroom, the car on the state route (`SnowGlobeItem.caught`, 70). It
   works again every day. `CABIN_BARGAIN_0_4_51.md` lists where it never works and does not say anything about stories.
2. **The House's sealed envelope** (the House into a story, medium). Sealed in one place, it gives what was put in it back in another,
   so it carries an outside tool past the hall's drawers and into a story.
3. **Usher's stone** (story into story, low). Held to the ear in any story, it answers with a knock from the nearest hidden thing within
   32 blocks (`UsherStoneItem`, 34).
4. **The arcade's prizes and the diner's plate** (story into story, low). A rubber spider, a plush dog, a glow star or a plate can be set
   down in any story and stay there (`PolybiusPrize`, 77; `DinerPlate`, 82).
5. **Josh's walkie-talkie** (story into story, medium). In any story he says which way the way in is, and a beam of light points to it
   (`PolaroidTrail.walkie`, 229).
6. **The Grey Wolf and Drisking's coffee** (story into story, low). A minute of night vision, or twenty seconds of speed, in a story that
   rests on the dark or on a chase (`GoodNightOut`, 782; `BorrascaFood`, 36).
7. **The Pell house's line in the journal** (story into story, low). After it has failed a reader, a line in their own hand turns up in
   their journal while they stand in another story (`PellEntries.anywhere`).
8. **Three more systems in the annexes** (the House into a story, low). The Sphinx's survey, the Pell house's torn pages and June's cane
   ask whether a place is gray, and so act in the hotel's hallway and grounds, in Speak Up and in the later house of Feet Up
   (`SphinxDream`, 116; `PellPages`, 146; `PellAfterlife`, 82). `HouseGround.own` is the question to ask.

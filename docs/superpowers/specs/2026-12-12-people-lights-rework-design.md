# After the People Lights Have Gone Off, reworked: the reader is Mark

December 12, 2026. Design for the total rework of the People Lights vignette (0.4.253, `LabyrinthPlace.PEOPLE_LIGHTS`, slot 160),
after Stephen Graham Jones's story of that title. Replaces the houseguest evening in place: same slot, same Witness story key
(`people_lights`), same house build, new everything else. Candidate version 0.4.817.

## Intent

The current vignette puts the reader in a chair at the table while Mark, Kelly and Stan carry the night between them. The story is
Mark's, told from inside his head, and its force is complicity: he slept through her fall, mistook her scream for a squirrel, and
then, night after night, heard her and did not get up. The rework makes the reader Mark. Every small thing he does, the reader does,
and the house keeps count.

What a player should come out of it having felt: that they slept through it. That the sound they shrugged off was her. That they
rolled up the rug and rubbed the blood larger and sat down to wait for her to come round again. And that the door out was open the
whole time.

## Goals

- First person, forward in time, with the story's confession laid over it as narration.
- The reader's choices are Mark's choices, and all of them are small: whether to get up, whether to go down, whether to tell her,
  whether to roll the chair to the lip, whether to pick up the phone.
- The house keeps count of what the reader did and did not do, and the account says it back to them.
- Two endings. Selling is a real way out. Staying is the trade.
- Multiplayer baked in: readers alone get their own copy; readers together share one Mark, and the others see what he cannot.
- Short and punchy: about twelve to fifteen minutes for a reader who does everything.

## Non-goals

- No new house. The narrow, tall house of 0.4.253 is reused (`PeopleLightsSite`), with one new state: unfinished, for the prologue.
- No Kelly or Stan as a reader. Kelly, Stan and the other are actors.
- No keepsake item. The account is what the reader takes out.
- The story's sex is not played. The straws, the wine, the chicken and the air mattress are; the romps are narration.

## Anti-goals

- A choice that changes nothing and pretends to. Every choice below either changes what happens or is recorded and said back.
- A player who tried to leave and could not. The phone works from the first morning in the finished house.
- Jump scares. The house's horrors are a sound in the wrong place, a chair that is still there, a line of light that wavers.
- Anything the reader can die of. The bite costs a heart. Nothing else hurts.

## Constraints

- NeoForge 1.21.1, the mod's existing vignette machinery: `LiteraryVignettes`, `LabyrinthData` per-reader records, `LiteraryActor`
  stranger phases, `SceneInstances` copies, `WitnessAccount` stories and pools, `SceneFootpaths.walk`.
- American spelling, plain words, they/them. No mention of models or assistants anywhere.
- One gradle run at a time. Tests under `the_oldest_house_selected`, named `PeopleLightsTests#...`.
- Speech stays in chat as "who: said" (the owner's rule for this story). Narration is dark gray italic stage lines.
- The advancement generator and the art tools' `--check` modes must still pass; lang and advancements go through
  `tools/generate_advancements.py`.

## Approaches considered

1. **The reader is Mark, lived forward.** Prologue in the unfinished house, then the finished house as two days and two nights, in
   order, with the confession as narration. Chosen: complicity needs to be lived in order, and the door out needs to be walked past.
2. **The reader is Mark, told backward.** Start in the bed with the legs gone and thread back through the nights as rooms, the
   story's dream flashcards. Truer to the confession's shape, but the player knows the price before the bargaining, so the top of the
   stairs becomes a scene instead of a decision. Its one keeper, the voice, is folded into approach 1.
3. **Mark and Kelly, two readers.** Asymmetric co-op: one upstairs hearing and choosing, one downstairs whose body crawls the round
   at night with no say. Multiplayer as the design. Dropped: it stops being Mark's story, needs approach 1 as its solo fallback anyway,
   and is twice the build.
4. **Keep the guest and restructure the evening.** Dropped: the owner asked for a total rework, and the guest's arm's length is the
   gap.

Open decision, settled by the owner's delegation: selling is a real way out (see Endings).

## The voice

Three kinds of line, all in chat:

- **Narration**, dark gray italic, first person, past tense, Mark's confession: "It's my fault, what happened to Kelly." These lines
  are written in the story's register and never explain the game.
- **Speech**, "Kelly: ..." and "Stan: ...". The reader's own speech appears as "Mark: ..." once they have chosen it from a menu
  (the existing menu mechanism, right-click on the person or the thing).
- **Cues**, gray italic on the action bar, for what the reader can do here: "The bucket. Set it at the edge."

The reader keeps their own skin and name. Kelly and Stan call them Mark. The account is written as Mark's.

## The house

The 0.4.253 build, with these changes:

- **Unfinished state** for the prologue: plywood where the walls will be, no interior doors, sawdust on the concrete of the foyer, the
  one working toilet without walls, no rail at the loft's edge, no finial on the newel (the newel itself stands: "where the banister
  swirls up into a knob of wood"). The stained glass beside the front door is already in. The car sits on the drive with its
  headlights on. Built as a second build pass over the same footprint (`PeopleLightsSite.build(level, base, finished)`); the finished
  pass replaces it when the prologue ends.
- **Finished state** is the current build, plus the two wheelchairs (one at the foot of the stair, one at the top), the braces at the
  bottom and top of the banister, a phone on the kitchen wall at sitting height (it exists: `PHONE_AT`), the bedroom door (exists),
  and the loft's ladder in the storeroom (exists).
- The lot is not enlarged: the slot's bounds stay as they are, and there is no road. Stan's truck stands on the drive at the apron
  (`APRON`) whenever Stan is here (the prologue's morning, the first finished morning, the `sold` morning). The deer stands at the
  lot's edge by the truck, among the spruce, on the first finished morning, and the car that hits it is sound only, from beyond the
  trees to the south (a vanilla deer is not available; the mod's actor in a deer skin, or an existing deer-like entity if the mod has
  one, builder's call).
- The prologue's loft has no rail, and the edge is really open. A reader who goes over lands in the sawdust without harm (fall damage
  cancelled inside the house), the narration says "But that's not how any of it went," Kelly calls down "Railing first," and the
  reader walks back up by the stair and the storeroom ladder. Counted: `WentOverTheEdge`.

## The people

- **Kelly.** An actor in the existing KELLY phases (chair, floor, drag, bed). Wheelchair sound per surface as now. Asleep at night she
  crawls the round: couch, hall, foyer, hand on the newel, back by the island, just under three minutes, with the pull-pull-breathe
  sound (`PULLING`). She does not stop for anyone in her way. Touched while crawling, she bites.
- **Stan.** An actor in the STAN phase. Found at the foyer on the prologue's morning, and on the porch on the first finished morning,
  tool belt still on.
- **The other.** The LIKENESS phase: a standing Kelly, dark. She is never where Mark is looking. She stands behind his chair, at the
  loft rail when he is downstairs, at the top of the ladder when he is at the desk. Readers who are not Mark can see her plainly.
  Mark sees her only as the story allows: a hand on his shoulder at the lip of the stairs (knockback, no model), the ladder creaking,
  the drops from above.
- **The squirrel.** Not an entity. The sound on the prologue's morning (a chattering, placed at the foot of the stair, which is where
  Kelly is), and on the last night a shadow that wavers the line of light under the bedroom door, then the same chatter from outside.

## The days and nights

The evening belongs to the house (its base). Readers who come in together share it; a reader alone has a copy. Stages, in order,
with what the reader can do and what is counted. Every counted thing is a flag in the reader's own record.

**Nothing waits forever.** Only two things gate the story: the walk in through the front door, and the bucket. Every other beat
times out, between ninety seconds and three minutes (builder's exact numbers), and Kelly or the narration moves Mark on: she calls
him to bed, lunch goes cold, the night falls on him at the desk, bedtime comes to the couch. A beat the reader never took is counted
as not taken, and the account says "never" where the story needs the difference ("I never sat in her chair"), "didn't" where it
doesn't.

**The room's source.** Every literary room leaves its source where the reader can pick it up. This room's stays at the kitchen
table (`OFFER_AT`): Stan's check, written on the porch on the first finished morning and left on the table under the coffee pot,
as the written book the framework expects. It appears after the porch conversation (stage 5) and is there in both endings.

**Companions share the house's clock.** The three timed sleeps and their darks take every reader inside: each is put to sleep and
set down at the matching place (the loft's floor in the prologue, the bedroom in the finished house), and the finished house is
rebuilt around them all in the same dark. At bedtime on the last night every reader inside is put in the bedroom, and the door is
shut and locked on all of them. In the final morning only Mark's legs go and only Mark leaves by the window; companions keep their
legs and take the stairs to the garage.

### 0. The walk in

Arrival on the drive at night. Narration: "My wife says she woke falling." Then the car with its headlights on, and the cue to go in.
The house is unfinished.

### 1. The first night (prologue, about three minutes)

- Kelly is on the air mattress in the loft, giggling. The chicken bucket, the wine bottle and the drinks with straws are on the
  loft floor. The bucket has the car's lighter in it.
- **The straws.** Right-click a drink at the loft's edge: Mark lies bellydown, and the drop falls three storeys to the sawdust with
  a splash sound. Kelly laughs about her dad and the ants. Counted: `DroppedStraws`.
- **The bucket.** Cue: set it at the edge. Right-click the bucket with the edge in reach, and it stands at the edge as the railing,
  the lighter rattling in it once. Narration explains it will rattle if nudged. The night cannot start until the bucket is placed:
  Kelly says "Railing first." Counted: `SetTheBucket` (always true at the end; it is counted because the account says "I set a
  chicken bucket as a railing").
- **Bed.** Right-click the mattress: Mark lies on the left, because that was his assigned place; narration gives the townhouse door
  and "Which is no excuse, I know." No side choice is offered: a choice that the house would undo is worse than none. The reader is
  put to sleep (timed, as in the cabin's sleep); the night passes in ten seconds of dark.

### 2. The morning after (the wound)

- Mark wakes on the mattress with the sun in his eyes. The sound at the foot of the stair is a squirrel's chatter, from the
  moment he wakes, repeating. Kelly's side of the mattress is empty; the bucket is on its side at the edge.
- The reader may lie there (nothing stops them) or get up and go down. The house counts the seconds from waking to the first step
  onto the stair: `GotUpAfter` (seconds). Narration at the first step down: "I'm thinking it took her between three and four seconds
  to reach the concrete."
- At the foyer: Kelly face down in the sawdust, the chatter coming from her. If the reader reaches her first, they can kneel (crouch
  by her) and the narration gives the teeth, the blood from her ear, the sawdust on her open eyes. Stan arrives through the front door
  ninety seconds after waking regardless, and does what he does: spits into her eyes, rubs them wet, gets her to cough, pulls her
  head into his chest. He does not look at Mark. If the reader has not come down by then, the narration says where Mark was: "up in
  the loft, listening to a squirrel chatter."
- Fade: the hospital hallway is narration only. "Why way the hell up there?" Mark shrugs (automatic). Then: "But the house, our
  house. It's finished, now. It's ours." The house is rebuilt finished around the reader while dark, and they are standing at the
  bottom of the stairs by the front door in the morning.

### 3. The first day in the finished house

- Kelly on the couch, her chair cocked beside her. Narration: the house divided, "Can stand forever."
- **The commute.** Cue at the foot of the stair: "Off to work." Right-click the banister: Mark asks if she needs anything (Kelly:
  "Go make like a tree."), then the reader walks up. On the stair the reader's view is held level by nothing; the narration says he
  steels himself not to look to either side, and if the reader does look over the rail on the way up (looking down into the well),
  the narration gives "for fear that she'd look over at me", and that is counted: `LookedOverTheRail`.
- **Work.** Right-click the desk chair: Mark sits and works. Time runs. Below, Kelly moves about: her chair's sound on each surface,
  the foyer's big tiles, the living room's boards, the kitchen's small tiles, the near-silence of the runner. The reader can hear
  which room she is in. Narration names the surfaces once.
- **The first pull.** After a while her wheels stop and a new sound starts: pull, pull, breathe. The chair is still by the couch
  (visible from the rail). The reader can stay at the desk or go to the rail or go down.
  - At the rail: a side view of a leg on the foyer floor. Counted: `SawFromTheRail`.
  - Downstairs: Kelly is on her hands on the tile, going to her bathroom. If Mark comes within three blocks, she stops, looks at him,
    and says "I didn't want to wake you." Counted: `WentDownForTheFirstPull`.
  - Stayed: she pulls herself back up onto the couch, hauls each leg up, unpauses her show. Narration: "and probably not for the
    first time."
- **The runner.** Afterward, cue in the hall: the rug. Right-click it to roll it up; Mark carries it on his shoulder like a body to
  the garage. Kelly, from the kitchen: "What are you doing?" Mark says nothing (no menu). Counted: `RolledTheRunner`. If the runner
  stays, the hall is the silent stretch of every round after this.
- **Lunch.** Kelly wheels to the spot she fell and calls up that it is getting cold, twice. Coming down ends the day; so does waiting
  three minutes. Counted: `CameWhenCalled` (first call or second).
- **The phone works from this morning on.** Right-click the kitchen phone at any time from stage 3 until Mark lies down on the last
  night: Mark calls Stan and sells. See Endings. Selling before Stan has made his offer is still selling ("Stan. Buy it back. Fair
  price."); the account for a reader who sold before hearing the first pull says so: "I sold before I'd heard anything. I don't know
  what I was afraid of."

### 4. The first night

- Wine; bed. Mark lies on the left (automatic). Narration: "my left side of the bed, it's not jinxed now."
- The reader is put to sleep and woken after a short dark to the bedroom door open and Kelly's side empty. The chair's handles are
  visible over the bed. From the far side of the kitchen: pull, pull, breathe.
- The reader can lie there, or get up. Lying there, the round passes the bedroom door twice (the sound crossing the hall, the
  newel, back) and she climbs back into bed beside them, winding herself into the sheets, never waking. Counted: `LayThere`.
- Getting up: she is a black shape at the island, going down the hall. She does not slow for anyone. Her round: hall, foyer, a hand
  slapped onto the newel, around, back up the hall, the island, and again, for just under three minutes. On the second pass her thighs
  leave streaks on the tile (a stain block or a particle-and-overlay, builder's call; must be visible on the floor, and must be gone
  in the morning).
  - Follow: counted `FollowedHer`.
  - Sit by a streak (crouch on it): Mark rubs it larger. Counted: `RubbedTheBlood`.
  - Touch her (right-click): she snaps round and bites the hand. One heart. Counted: `WasBitten`. After the bite she goes on; Mark
    sits against the wall; the narration: "I turned my head to the kitchen, to await her return."
- Either way she ends the round by pulling herself back into bed. The night ends.

### 5. The first morning (Stan)

- Stan is on the porch with his tool belt on; the deer stands across the road by his truck. Kelly is asleep.
- The porch conversation is a menu with three turns, each a real choice of Mark's line:
  1. "She wasn't awake." / "Sleepwalking." (counted `SaidSleepwalking`: Mark can or cannot say the word; the one who can't is the
     story's).
  2. Stan's offer. "It's a generous offer." / "You're trying to buy her back." / "I can take care of her."
  3. Stan's "Then why'd you call me?" and the pantyhose, said to the road. No choice; the reader hears it.
- The deer is hit the instant Mark goes to kiss Kelly at the door (she has opened it; she is in her chair): tires, metal, the scrape.
  Mark's foot on her chair pushes her back inside (automatic, with the narration: "taking advantage of her condition"). Stan waves
  Mark in.
- **Breakfast.** Kelly, pouring coffee, asks what her father was doing here. Menu: "Asking about your birthday." (the lie; counted
  `LiedAtBreakfast`) or "He wants to buy the house." (the truth; Kelly: "But this is our house. Our home." and later "Happy
  birthday," just that). The tile floor is clean. No blood. The gauze is on Mark's hand if he was bitten, and Kelly's eyes stay on
  it.
- **Stan's check** is on the kitchen table from here (the room's source).

### 6. The second day (the trade)

- Narration in the shower: the spot on the right hip, coarse, hairless, where the thigh stops. The reader's hotbar shows nothing;
  the spot is narration, and a slow heartbeat on the action bar when they stand still.
- **The chair upstairs.** Right-click the spare wheelchair at the top of the stair: Mark sits in it (the reader rides it, steered by
  walking). Counted: `SatInHerChair`. The fortune trashcan and the tax return are narration while seated.
- **The lip.** Roll the chair to the top step. Cue: forward, back. Each push toward the edge is a right-click; the chair rocks; the
  narration makes the deal: "all it had to do was let me misjudge once." On the push that would go over, something hauls the chair
  back a block (knockback from behind, no model) and the ladder in the storeroom creaks with a body climbing it. Mark throws up
  (nausea for five seconds). Counted: `RockedAtTheLip`, and `PushedPast` if the reader took the last push.
- A companion reader who is in the study sees the other standing behind Mark's chair, hands on its handles, before the haul back.
- **Late lunch.** Kelly: "Okay. My dad, the deal. The gift. Just one more night. We'll call him in the morning. Together." Mark:
  "I love you." Kelly: "You're just saying that because I'm so athletic." Counted nothing; the night is the last.

### 7. The last evening

- Maintenance, as cues around the ground floor, each a right-click: the hinge screws on the door between the living room and the
  kitchen, the sump float, the flange behind her toilet. None is required; each is counted together as `DidTheMaintenance` (any).
- The couch: Mark sits by Kelly (right-click the couch). When she wheels off, the show pauses until she is back (automatic). Above,
  at the loft rail, the other, with deer eyes, for companions and for Mark if he looks up from the couch (this is the one time the
  story lets him know she is there without seeing her; the model is shown for one second and withdraws). Counted: `LookedUp`.
- Bedtime. Wine. Kelly: "What's with you tonight?" Mark: "You." / "Should we go upstairs?" (menu; "upstairs" gets "You're different."
  and the call and response). "I don't want to sell." "I know." "You're scared."

### 8. The last night

- Mark lies down. Twenty seconds later the narration changes its mind about the "one more night" charade, and the reader is cued:
  the door. Walking to the open bedroom door, the reader hears, from the foyer: drops into sawdust, one, then another. Tea, lemonade.
  Giggles from above (the loft).
- **The drop.** Cue: catch one. Right-click toward the foyer with the drops falling: Mark catches one and licks it from his palm. The
  narration refuses to say what it tastes like. Counted: `LickedTheDrop`.
- **The door.** Right-click the bedroom door: Mark shuts and locks it; the brass tongue snicks. The line of porch light under the door
  is a thin lit strip. Mark walks backward to the bed (automatic, the reader's view held on the door), and gets in.
- The line wavers: a shadow at the base of the door, and the squirrel's chatter from outside. The reader can only watch. Narration:
  "its black marble eyes judging me." Then sleep, timed; the dream (the yellow line, "Careful," her firm young thigh) is narration in
  the dark.

### 9. The morning in the bed (the trade goes through)

- Mark comes to slowly. The line of light is unbroken; the door is shut. Kelly is asleep with her mouth at his hip. The reader's view
  tilts to her; narration gives the hickey, her black pupils, the string of wet shadow from hip to mouth.
- **The reader's legs go.** `EndingKeepsakes.crawl`-style forced crawl, but permanent for the rest of the stay: Mark cannot stand.
  Narration: "something's being steadily drawn from them." Beside him her left foot curls against the pillow.
- The closing narration, line by line, two seconds apart: "Of course." "My wife says she woke falling." "What she doesn't know,
  though, it's that I was already down here, waiting for her." "That I was going to catch her all along." "That one of these nights
  we're going to walk upstairs together, hand in hand." "That, in some houses, love really can last forever."
- Outcome `stayed`. The reader crawls out: the way on is the bedroom window, opened for them onto the yard (a new way out, because a
  crawling Mark does not take the stairs), and from the yard the usual door in the garage's back wall. The crawl ends at the garage.

## Endings

- **`sold`.** The phone, any time from the first finished morning (stage 3) until the reader lies down on the last night (stage 8).
  Mark rings Stan ("Stan. Fair price. Tomorrow."). Kelly, from wherever she is: "I don't want to sell." Mark: "I know." Then the
  dark, and the morning: Stan's truck on the drive, Kelly at the side door in her chair, and the three leave by the garage ramp
  (the `TO_GARAGE` route for Kelly; Stan ahead). Narration: "We aren't country people." The last line, over the drive: "Her foot never
  curled against the pillow. I never found out what the drop tastes like." Legs intact. The reader walks out past the truck to the
  door in the garage's back wall.
- **`stayed`.** Stage 9.

Both resolve the story. The account for each is built from the counted flags. A reader who got up late, rolled the runner, lay
there on the first night, lied at breakfast, rocked at the lip, licked the drop and stayed gets the full confession back. One who got
up at once, went down for the first pull, followed her, told the truth and sold gets a shorter, stranger one: "I did everything a
husband does. I still don't have a lighter in my car."

## Multiplayer

- Alone: a copy (`SceneInstances`, already copyable for this place).
- Together: the house has one Mark, the first reader through the front door on the walk in. Kelly and Stan address only Mark; the
  menus at the porch, the breakfast, the bedtime and the phone are Mark's. Everything physical is anyone's: the straws, the bucket,
  the runner, following her at night, touching her (anyone can be bitten), the maintenance, the chair at the lip (any reader can sit;
  only Mark's rocking is counted as the trade; a companion at the lip is hauled back the same way).
- Companions see the other plainly whenever she is out: behind Mark's chair, at the loft rail, at the top of the ladder. They can tell
  him; the house does not. Their account is the companion's: "I was in the house with him. She stood behind his chair the whole time he
  rocked it. I said so. He didn't turn round."
- If Mark leaves the house or the server mid-stay, the next reader inside becomes Mark; the record of what Mark did stays with the
  reader who did it.
- Readers who were in the house get the outcome in their own record only if they were inside when it resolved, as now.
- The evening resets when nobody has been inside for five seconds, as now.

## The account and the Witness

- Witness story `people_lights`, pool `understanding`, kept. New account text per outcome and per role (Mark, companion), built
  from the flags; `PeopleLightsTexts.afterwards` rewritten. The `ended` line per outcome.
- The pool line for the Witness: "I was Mark. I slept through it. Then I was awake for it and still did nothing. The house offered
  me a trade and I called it love." (for `stayed`); "I was Mark. I slept through it. The second time I heard her I got up, and in the
  morning I picked up the phone." (for `sold`).
- Advancements: the existing People Lights advancement (title and description) reworded for the new role through the generator. No
  new advancements.

## Content note

The vignette includes a woman with a spinal injury crawling in her sleep, a bite, blood on a floor, a deer struck by a car (sound
only), vomiting, and a man's legs failing. It omits the story's sexual content beyond narration. The note is shown, not gated: it is
the entry hint for this place (`LiteraryTexts` hint), given on the walk in before the front door, in one line written from this
paragraph. No lectern, no per-reader gate; the content is milder than the rooms that gate.

## Code and assets (decided)

- `PeopleLights.java` rewritten around the stages above; `PeopleLightsSite` gains the unfinished build pass and the bedroom window;
  `PeopleLightsTexts` rewritten (narration, speech, cues, accounts). Registry: new sounds for the straw drop and splash, the
  squirrel's chatter, the bucket's rattle, the drops into sawdust and the giggle, the brass tongue, the car crash (tires, metal,
  scrape), the deer's scream; the wheel sounds and `PULLING` stay.
- The wheelchair the reader rides: a rideable entity or the existing chair block with a seat entity, builder's call; it must play the
  surface sounds like Kelly's and must steer by walking.
- The forced crawl reuses the pose mechanism of the ending keepsakes (server and client), not its countdown.
- The timed sleeps reuse the cabin's pattern (`startSleeping` plus a wake tick).
- Tests, selected namespace: the prologue counts seconds to the stair; the first pull is heard at the desk and the record says whether
  Mark went down; the runner's silence; the night round, the bite and the blood gone by morning; the phone sells from the first morning
  and not after lying down on the last night; the lip hauls back and never lets a reader over; stayed ends in a crawl and the window
  opens; two readers: the second sees the other and is not addressed; Mark passes to the next reader when the first leaves; the
  evening resets empty.
- Docs: `docs/PEOPLE_LIGHTS_0_4_817.md` (full write-up in the mod's docs voice), the 0.4.253 doc kept as history with a line at its
  top, `DESIGN_DOCUMENT.md` and the vignette release checklist lines, `AFTER_THE_PEOPLE_LIGHTS_PROPOSAL.md` untouched.

## Calls made after the builder check

Seven questions came back from the builder's read. None changed what the owner asked for; all are settled above and listed here so
they can be checked while reading:

1. Beats time out; only the walk in and the bucket gate. The account distinguishes "never" from "didn't" where it matters.
2. The room's source is kept: Stan's check on the kitchen table from the first finished morning.
3. No road and no bigger lot. The truck on the drive, the deer at the lot's edge, the crash as sound from beyond the trees.
4. Companions share the house's clock and its darks; only Mark loses his legs and leaves by the window.
5. The content note is the entry hint, shown and not gated.
6. The phone sells from stage 3, before the offer, with its own account line.
7. Going over the prologue's open ledge lands in the sawdust unharmed, is narrated, and is counted.

## Left to the builder

- Exact timings within the bands above (the first pull's delay, the round's length just under three minutes, the lunch wait).
- Camera handling on the walk backward to bed and the tilt in the final morning (the mod has view-holding precedents in Off Season
  and the collapse).
- How the blood streaks and the sawdust are shown.
- The deer's model.
- Menu wording beyond the lines quoted from the story, which are fixed.
- Where the narration lines fall within a stage, as long as every quoted line in this document is used once.

# The small passage, reworked — 0.4.71

Based on 0.4.69 head `f44ede1` (children and streetlights). The owner asked for a review of the Ted the Caver vignette's design and implementation, then approved implementing the review's suggestions. During the work the owner added two rules:

- the reader must be able to mine the cave's proper blocks despite the House's rule that nothing is broken;
- a reader may take back only the torches they placed themselves.

There is no new eligible source: 43 sources / 33 resolutions / two kinds / three endings. The resolution is unchanged: `ted_caver`, "retraced the squeeze", personal and earned once. Protocol 45. Layout 40 is unchanged, because saved caves are reshaped in place rather than carved again. 0.4.70 (the Whalestoe hospital) is a parallel branch that does not yet compile. This work is based on its common ancestor, and the two should merge without touching the same game code. Verified source `6f4c10d` (run 38082724316): all twelve jobs, 493 native cases and the 13 caver cases passed.

## What the review found

- **The hidden passage was not hidden.** The smooth stone stood inside the open bowl. A reader could walk round it to the passage behind and the low chamber. Only the story flag needed the stone.
- **The long dig had gone.** Since 0.4.51, one ordinary pickaxe break opened the crack, in under a second with an iron pickaxe.
- **The climax had almost no pressure.** The "low chamber" was five blocks tall. The stay lasted four seconds. The pursuit was a sound and a tiny tug every eight seconds. The two strings in the barrel did nothing.
- **Machine subtitles.** Vanilla sounds made the stone show "Piston retracts" and the scraping show "Block broken".
- **Smaller issues:** a pickaxe hint that pointed at an empty barrel, an epilogue that played 12 and 24 seconds after leaving, and per-tick reading of the whole saved record for every online player.

## The cave now

- **The crack.** It is five blocks of packed rubble deep (`cave_rubble`). Each block takes several seconds with an iron pickaxe and drops nothing.
  - **How it is worked.** Normal pickaxe mining works on the front block only. The first block can be mined from the mouth. The rest must be mined while crawling inside the opened squeeze, one block at a time.
  - **Strokes.** The timed right-click strokes remain: five strokes, 25 ticks apart, take out each block. That is 25 in total, where there were 24 before.
  - **Shared progress.** The work is shared and saved, and the opened run stays open for later readers.
  - **The hint.** Without a pickaxe, the reader is told so. The camp barrel is mentioned only while it still holds one. Since 0.4.826 it always does while the crack is closed, unless there is another in the cave.
- **The House's no-breaking rule.** It still protects everything else. Inside the cave a reader may break only two things: the front rubble block, with a pickaxe, and a torch they placed. A torch placed by someone else is refused with "That torch isn't yours to take." Torches placed before this version have no recorded owner, and anyone may take them.
- **The stone.** It is set into the bowl's back wall. Nothing behind it can be reached on foot or crouching until it moves. The passage behind it is two blocks high and leads to the low chamber.
- **The low chamber.** One block of air sits under a tuff-slab ceiling, so a reader must crouch to enter and stays crouched.

## The breath

- **One clock.** The cave breathes on a single clock shared by everyone inside, and the clock pauses while the cave is empty. Each cycle is five seconds out (toward the camp), one still, five seconds in, one still.
  - **Heard:** each breath is audible at the squeeze mouth and at the stone.
  - **Seen:** smoke-fine dust drifts out of the mouth and along the squeeze. Before the stone moves, the dust also drifts from the stone's seams, which is how a reader finds the loose stone. Afterwards it drifts from the passage behind the stone.
- **The draught.** A crawling reader feels it. The server sends the current push with the crawl pose, and the client adds it to its own movement.
  - **Before the long wait:** it is gentle both ways (out +0.008, in -0.006 per tick).
  - **On the way out:** the out-breath helps (+0.012) and the in-breath drags hard (-0.022). A reader who has tied a line is held: the drag drops to -0.006.
  - **Never stuck:** crawling always makes net progress over a breath, so no one is stranded.
- **The stone puzzle.** Reading the marks still comes first. After that, the stone gives only on the in-breath.
  - **On the out-breath:** "The stone is pressed hard into its seat. Air hisses round its edges."
  - **In the still moment:** "The stone will not move. The air around it has gone still."
  - **Hint:** the notebook's fifth page says air comes from behind the stone "out and then back in".
  - **Later readers:** once the stone has moved, a later reader examines the rolled stone themselves, at any breath.

## The line

- **Tying.** A reader holding string can tie a line off at the chain beside the ladder, or at the ladder itself. This spends one of their own strings: the barrel has two, and any string works. Each reader ties their own line, once.
- **Paying out.** The line records the reader's path past the shaft and is drawn as a pale cord along the floor. Only that reader sees it.
- **At the climax.** The cord draws tight with a creak and is drawn often for five seconds, showing the way back. It holds against the in-breath's drag.
- **After the escape.** The line stays tied: "It is wrong to leave the line there."

## The low chamber and the return

- **The wait.** It lasts 25 occupied seconds and counts only after the reader's own stone. Cues escalate:
  - grit sifts from the ceiling;
  - stone scrapes in the passage behind;
  - it scrapes closer, and a tied line twitches.
- **The pursuit.** Then the pursuit begins:
  - **with a tied line:** "Air moves past your face. Then the line draws tight toward the way you came."
  - **without one:** "Air moves past your face. Nothing holds you to the way back."
- **The return.** It is the same physical retracing of the squeeze and climb above the rope, with scraping behind the reader and the draught working against them.
- **The epilogue.** It comes on later trips through the House: a chisel heard behind a wall on the third and seventh later arrival, and the last undated page after the seventh.

## Sounds

Six original synthesized sounds, each with a subtitle (`tools/generate_caver_assets.py`):

| Sound | Subtitle |
|---|---|
| `caver.exhale` | Air breathes out of the stone |
| `caver.inhale` | Air draws back into the stone |
| `caver.scrape` | Stone scrapes behind you |
| `caver.line_taut` | Line pulls taut |
| `caver.stone_roll` | Heavy stone rolls inward |
| `caver.chisel` | A chisel taps behind a wall |

The only remaining vanilla sound is the stone break of the reader's own stroke.

## Saved caves

`CaverRedesign` reshapes an older cave once, in place, under checkpoint `caver_0471`.

**What changes:**

- the bowl closes behind the stone;
- the passage and chamber get their lower ceilings, and a faint light moves down into the chamber;
- an unopened crack becomes the packed run, keeping its saved strokes (every five strokes is one block already out);
- an already opened crack stays open, with its work counted complete.

**The guards:**

- it waits for loaded chunks and entity sections, and for no camera, including spectators, anywhere in the deep cave;
- nothing is changed while new rock or a slab would close through a living body;
- the whole change is applied at once, never half way.

**What is kept:**

- **Torches:** a torch standing where rock returns goes back into the camp barrel, or beside it if the barrel is full, and its owner record is cleared.
- **Unchanged:** the notebook, barrel contents, ladder, every reader's record and Witness evidence. Nothing is restocked.

**New worlds** build the new shape directly and mark the checkpoint.

## Notebook

The nine pages are unchanged except two lines:

- **page two:** rubble is taken out "a block at a time", and the line is tied off at the ladder;
- **page five:** air comes from behind the stone "out and then back in".

The notebook is a living record rebuilt from the reader's progress, so an owned copy picks up these lines at its next update.

## Tests

The caver namespace now has 13 native cases (`CaverTests` and `CaverInteractionTests`).

- **Walking route.** A reachability search over real block collision, with no teleporting, proves three things:
  - with the stone in its seat, no route from the bowl reaches the passage or chamber;
  - once it rolls aside, both are reachable;
  - the chamber has crouching room and no standing room, and the passage is exactly two high.
- **Rubble.** Timed strokes take out each of the five blocks in turn, cannot be spammed, and survive reload and rebuild without restocking. Normal mining works on the front block only, records the miner, and opens the squeeze after all five blocks.
- **Torches.** Each torch belongs to its placer. Neither of two players can take the other's.
- **The breath.** It does not advance while the cave is empty, and one clock serves everyone inside. The stone stays put on the out-breath and in the still moment, rolls on the in-breath, and credits only the hand that moved it. A later reader's own examination counts at any breath.
- **The line.** One reader's string ties only their line, and it pays out only behind the reader who walks. The draught values (gentle, dragging, held, and none after escape) are checked, and the line survives reload.
- **The full escape.** Tie the line, crawl in, read the marks, move the stone on the in-breath, wait the real 25 seconds, check the held drag, crawl back and climb. Only the explorer is credited. Six later arrivals add nothing, and the seventh adds the last page.
- **Saved-cave reshaping.** An actual older cave, which could be walked round its stone, waits for a reader in the deep cave and for a body in the chamber, then reshapes all at once. A torch goes back to the barrel. Twelve saved strokes keep two blocks out. The stone becomes the only way on. The checkpoint survives reload, and an already opened crack stays open.

## 0.4.72: the marks and the stone answer a torch-holding hand

A playtest found nothing in the bowl past the squeeze would respond. A reader exploring a dark cave holds a torch, and the cave's right-click handler stepped aside for anyone holding one so that torches could be set on the walls. The marks and the stone therefore never answered: the click set a torch instead, or did nothing. The playtester also read the dressed chiseled deepslate of the marks as a placed device ("a sculk sensor?") rather than cuts in the rock.

- **Props first.** The marks, the stone (and the cell it rolls into) and the front block of rubble now answer whatever the reader holds. Torches still go anywhere else in the cave.
- **No torch from the other hand.** After an empty main hand the client also tries the off hand; that try is refused on a prop, so no torch appears on the marks just read. The held stack is resynchronised so a ghost placement never costs a torch.
- **No silent second look.** Looking at the marks again says "Cuts under the crust. The smooth stone opposite does not match the wall."; the moved stone says "The passage behind the stone is low."
- **A nudge at the marks.** Trying to dig at them shows cracks that snap back, as everywhere in the House, and now says "The cuts are old. Look closer." The marked rock cannot be broken.
- **The marks are rock.** A new `cave_marks` block, "Marked rock": cave stone with old cuts in it, half under a pale mineral crust (`tools/generate_caver_assets.py marks`). New caves build it. Saved caves swap the dressed block once (checkpoint `caver_marks_0472`), only while the cave is loaded and no camera is in the deep cave; it is the same full block, so nothing else moves.

Protocol 46, layout 40. Still 43 sources / 33 resolutions / two kinds / three endings. Native coverage: a real use with a torch in the main hand reads the marks and moves nothing onto them; the following off-hand try is refused with the stack intact; the stone answers a torch-holding hand; digging at the marks leaves them whole; the saved swap waits for a camera, runs once and survives reload. Verified source `6cf0344` (run 38094381332): all twelve jobs passed.

## 0.4.73: bad air, and the long way through

The owner asked for the sequence to be longer and more claustrophobic, with the breath as an actual mechanic. As 0.4.71 built it the breath was mostly atmosphere: a draught that mattered only while crawling, and one timing check at the stone.

**Bad air.** In any crawl cell the reader's air drains while the cave breathes in (3.2 a tick: a full in-breath empties it just before it ends) and comes back at 5 a tick otherwise. Minecraft's own air bubbles show it. Air is personal; the breath stays one shared clock. Creative visitors and spectators are not drained.

- **Air bells.** Where the roof lifts three blocks, the air holds: no drain, and it comes back on any breath. Pale grit hangs and turns in each one, which is how a reader finds them. They are five to nine crawl cells apart, so crawling on the out-breath and waiting in a bell through the in-breath always works.
- **Blackout.** At no air the reader blacks out (two seconds of blindness), comes to where they last had air (the last bell, or the last ground outside the crawls) with half a breath, hears themselves gasp, and reads "You come to with your face against the rock. The air here still moves." No harm, no death, nothing lost but the time; every step of their progress is kept.
- **Feel.** While crawling the field of view narrows, more as the air goes; the edges of sight darken the way vanilla darkens them, only more; a strained breath rises under everything, and the heart once the air is nearly gone. All of it is the local reader's own.
- **The draught** now follows the crawl's real direction and stops in the bells. On the way out the bells become the choice: wait out the in-breath while the scraping comes closer, or push on into thinning air against the drag.

**The long way through.** Everything fits the cave's existing slot.

- **The first squeeze** runs 27 cells from the mouth instead of 12. After the five blocks of rubble it doglegs twice, so the bowl cannot be seen from the mouth; four bells. A walking or crouching body cannot enter it.
- **Behind the stone** the two-high passage now runs three blocks, then pinches into a second crawl of 22 cells that winds west and back into the low chamber from its west side; two bells. The chamber can be reached only by crawling. A body already crouched under the chamber's low roof starts the crawl at its mouth without the key.
- **The notebook** hints, not explains: page three now ends "When it draws back in, I back out."; page four says the squeeze "turns twice. Where the roof lifts, the air stays; I waited there each time it drew in."

**Saved caves.** `CaverRedesign` gains a third once-only stage (`caver_crawls_0473`) after the 0.4.71 reshaping and the 0.4.72 marks. Inside the two crawl areas it makes the cave match a new one exactly: it cuts the crawls and bells through the cave's own rock only, and brings rock back over the straight squeeze and the old passage only where nothing living stands. It waits for loaded chunks and entity sections and for no camera in the deep cave, applies all at once, returns any displaced torch to the camp barrel, and restocks nothing. New caves are built this way and mark the checkpoint.

Protocol 47, layout 40. Still 43 sources / 33 resolutions / two kinds / three endings. One new sound, `caver.gasp` ("You gasp for air"). Native coverage: two new caver cases (air: drain on the in-breath, a peer in a bell untouched, a creative visitor untouched, recovery on the out-breath, a blackout that wakes the reader in their last bell with no harm and every flag kept; crawls: an actual 0.4.71 cave that waits for a camera and a body, then matches the template cell for cell, refunds a torch and survives reload), the walking-route case now searched at crawling height (the squeeze takes at least 28 moves, nobody walks into it, the chamber is crawl-only, every bell lifts three blocks), and the full escape crawling the real winding squeeze both ways.

Run 38096307854 on `1772342` failed one case, the full escape, in both the default and caver suites: a reader who has crawled the whole squeeze stands up as soon as their feet leave its far mouth (z −34), but the case waited for z −34.1, and the chamber's "Squeezed" flag used the same stale −34.1. Both now use the mouth's real edge; the case moves on once the route is crawled and the crawl has ended. Every other case and job passed. Verified with 0.4.75 at `53d3e9a` (run 38103942680): all twelve jobs and 498 native cases passed.

## 0.4.75: choking before the blackout, and a gauge of its own

The owner asked for the air to have its own HUD, and for the blackout not to come the instant the air runs out: a few seconds of suffocation first, with the view shaking, darkness closing in and strangled, wheezing breaths.

- **Choking.** At no air a reader chokes for four seconds (80 ticks) where they are; nobody is moved. Air back in that time (a bell, the cave breathing out, or leaving the crawl) ends it with a ragged gasp and "Air. You drag it in, shaking." Only if it runs its course do they black out as before and come to where they last had air with half a breath and every step kept. Choking does no harm. Anyone near enough hears it; the reader hears their own loop.
- **Feel.** The view shakes harder as it goes on (scaled by Minecraft's screen-effects accessibility setting, down to none), the field of view narrows further, the heart pounds faster, the dark window closes in from the edges and goes black at the end, and lifts as the reader comes to. The HUD stays readable over it.
- **The gauge.** Minecraft's air bubbles no longer show in the crawls; the server keeps each reader's air itself and sends it with the crawl. A breath bar and a pair of lungs sit where the bubbles would be: the bar drains, the lungs pale when the air is low, and while choking the bar flashes red and the lungs shake. Hidden with the HUD and for anyone the air cannot touch.

One new subtitled sound, `caver.choke` ("Choking, wheezing breaths"), and one GUI texture. Protocol 49, layout 40. Still 43 sources / 33 resolutions / two kinds / three endings. The air case now covers the choking stage (the reader stays put, unharmed and unblinded), a peer who reaches a bell while choking and never blacks out, the later blackout and waking in the last bell with half a breath, and that Minecraft's air supply stays full. Verified source 53d3e9a (run 38103942680): all twelve jobs and 498 native cases passed.

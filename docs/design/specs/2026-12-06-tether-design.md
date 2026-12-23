# Tether: a space vignette

December 6. The owner's design (December 5) carried into this mod, with how it fits what the House already does. The owner's
words are kept where they decide something; where this document decides something they left to the builder, it says so.

## Why

A hallway door opens onto the void, and the reader lives through four short beats as a lone astronaut. The owner's order of the
beats is the design: immensity, then isolation, then dread, then horror. The first three beats hold no monster and no sound but
the reader's breathing, so the one sound in the fourth is the first thing that breaks the silence. The reader comes home with an
artifact, the Tether Clip, that is useful outside the House.

## Goals

- The reader is small and alone before anything threatens them.
- One horror hit, late, that the silence has set up.
- The reader goes home with an artifact that works outside the House.

## Non-goals

- A realistic space simulation. The station only has to be right for two minutes.
- Combat. Nothing in the vignette can be fought, and nothing in it can hurt the reader.
- A recreation of any one source story.
- A Witness account, a Witness line or an advancement. The owner's design asks for none; they can be added later.

## Anti-goals

- A monster visible in the first three beats.
- Any single unbroken stretch that runs for minutes.
- Crew, radio voices or any other person explaining what is happening. Nobody speaks in Tether.

## Constraints

- **Length:** about 30 seconds a beat. Each beat ends on a threshold the reader chooses to cross, so the reader sets the pace.
- **Protagonist:** the reader is the astronaut. No other people, except what arrives in beat 4.
- **Artifact:** it must help the reader outside the House; inside, its effect can differ.
- **Multiplayer:** each reader runs Tether alone. Players need not be online together.
- **Assets:** custom assets are in scope. The design is not scaled back to save on them.
- **Platform:** NeoForge on Minecraft 1.21.1.

The owner's design calls the Five and a Half Minute Hallway the mod's only opt-in exception to the length rule. In the code it is
not opt-in, and since 0.4.61 it ends after 90 seconds. That does not change Tether.

## Approaches

The owner weighed three ways to give immensity and isolation time while keeping beats short:

- **Strict 30 seconds:** one image does all the work (a door opening mid-spacewalk with the tether already cut). Hits hard,
  leaves little room for dread.
- **Chained beats (picked):** four beats of about 30 seconds, each ending on a threshold the reader chooses to cross. Dread
  builds across beats without breaking the length rule.
- **A second opt-in exception:** one unbroken drift of several minutes. Most immersive, but weakens the hallway as the only
  exception.

How the reader finds the door was the open question. The owner picked: **dealt like the other stories**, by a lucky hallway door,
never before depth 8. Depth 8 is where the Minotaur's growl is first heard in the halls (Growl), so a reader who reaches Tether
already knows the sound before it is inside their helmet. Depth alone does not promise that: the first growl at depth 8 comes
minutes into the halls, so the door is also held back until the reader has heard the growl at least once (`GrowlData.heard`).
Builder's call, for the owner to check. A dark-halls door from depth 16 was the other option, turned down: a
tighter fit with the void, but fewer readers would ever find it.

## Where and how the reader comes in

- **Kind:** a one-shot vignette (`LabyrinthPlace.Kind.ONE_SHOT`), dealt among the stories from return depth 8 to a reader who
  has heard the growl, finished on
  waking with the clip and never dealt again. It is a literary place like the others, so the dealer, the doors, copies and
  rejoining work as they do for every story.
- **Door line:** builder's call, a plain line in the manner of the others, nothing that names space.
- **Its own copy:** each reader is given their own copy of the station, as the House gives a story run alone; another reader is
  never in it.
- **Built where:** the House's outside dimension, so the station has a sky (`HouseOutsideEffects`), in a slot long enough for the
  hull (about 160 blocks).

## Throughout

- **The suit.** From the moment the reader steps through the door they are in the suit: a visor's edge is drawn over the screen
  in first person (in the manner of the diving helmet's porthole, `LakeHouseGearClient`), and their breathing is heard in the
  helmet.
- **Sound.** While the reader is in Tether every other sound is cut, by the same kind of client filter the staircase and the
  quiet rooms use (`StaircaseSoundscape`, `HouseReadClient`), widened to drop everything: anything already playing is stopped on
  entry, and every new sound but the breathing and beat 4's growl is dropped. Menu clicks are kept (they are not of the world).
- **Breathing.** A breathing loop of its own, close and inside a helmet, heard by the reader alone (as the well's breathing is,
  `WellBreathing`), subtitled "Your breathing". Builder's call on its course: steady in beats 1 and 2, quicker in beat 3, and it
  stops as the line reels in, so the growl comes into silence.
- **Gravity.** Low, in the module and outside alike: the gravity attribute turned well down (as the hazard rooms' heavy-and-light
  room does, `HazardVariety`), so a jump drifts.
- **Nothing hurts.** The reader takes no damage in Tether and cannot fall away from the station until beat 4 lets them.
- **Comfort.** The slow tumble of beat 4 scales with the reader's comfort settings (`Comfort`). The visor and the darkening at
  the end of beat 4 do not: they are what the scene needs the reader to see or not see, like the diving helmet's porthole and the
  House's fades, which the comfort settings leave alone.

## The four beats

### 1. The Window (immensity)

The hallway door opens into a cramped station module, a few blocks wide and about nine long: panels, a rack, handholds, a
laminated checklist by the airlock. One viewport on the side shows Earth, small and far off, against black and stars. The only way
on is the airlock at the far end.

- Until the reader goes through the airlock they can go back through the hallway door, as with every story before its commitment.
  Going back finishes nothing; the next deal of Tether starts again in the module.
- **Threshold:** the airlock's inner hatch. A hand on it and the reader is in the airlock; the inner hatch shuts behind them, the
  outer one opens on the hull, and the way back is gone.
- If the House's story frame needs a paper in every story, it is the laminated checklist: eight lines of procedure ("Clip on.
  Check the line. Hand over hand. Do not unclip."), nothing about what will happen.

### 2. The Walk (isolation)

Outside, the reader is clipped to a line on a handrail along the hull. The hull runs straight away from the module, about 120
blocks, far longer than the module could hold.

- **Moving:** hand over hand. Holding forward along the rail moves the reader on in reaches, one hand and then the other (the
  first-person arms reach in turn). The tether keeps them within a few blocks of the rail; a jump drifts and is drawn back.
- **Earth:** behind the reader, in the sky. Each time they look back it is smaller, by how far along the hull they are, until at
  the far end it is one star among the rest.
- **Threshold:** the hatch at the far end. Reaching it ends the beat. The hatch does not open.

### 3. The Second Tether (dread)

Beside the hatch is another clip on the rail, with a line running taut out into the black. Where it leads, a patch of stars is
missing, in the shape of a door.

- The gap is cut from the station's own starfield, which is the yard's fixed field (`YardSky`), so it is there to be seen from the
  first beat for a reader who looks; it is only at the hatch that the line points at it.
- **Threshold:** a hand on the line. It goes slack.

### 4. The Reel (horror)

About 25 seconds, and the reader does not steer it.

1. Two seconds after it goes slack, the line reels in fast, about three seconds.
2. A suit arrives at the end of it and stops at arm's length, facing the reader. It wears a player's skin: one of the players who
   have died in the House, picked at random among them, or, when the server has none on record, the reader's own. Its visor shows
   the House's hallway, not space.
3. A moment of stillness. Then the first outside sound of the vignette: the Minotaur's growl, close and the same in both ears,
   so it can only be coming from inside the reader's helmet.
4. The reader's own tether parts at the rail. They drift away from the hull toward the door-shaped dark, turning slowly, and the
   screen darkens.
5. They wake on the hallway floor in front of the door they came through, holding the Tether Clip.

- **The skin.** Players who have died in the House are those the House's death portraits keep (`HouseDeathPortraits`): each
  player's first death in the House, with their signed skin (`PortraitProfile`), so the skin shows when that player is offline.
  The reader's "own skin" is their real skin, not the House body others see them wearing in the halls. Builder's call.
- **How the reader knows whose it is (builder's call).** The suit's visor is clear while it comes in on the line, so the face is
  seen growing nearer; the hallway takes the visor as it stops at arm's length. The suit's chest carries a name tape with that
  player's name, as working suits do. The gloves are off, so the hands are the skin's own.
- **The visor.** A live view of the hallway cannot be drawn from the outside dimension (the mirror and camera renderers draw only
  the level the client has loaded). The visor shows the hallway as the Overworld doorway already paints it, a perspective tunnel
  of the hallway's own block textures (`HouseSightlineRenderer`).
- **The suit itself:** an actor of the place (`LiteraryActor`), seen by its reader alone, in a spacesuit drawn over the skin, its
  helmet's visor carrying the painted hallway.
- **The clip:** given on waking. With no room it lies at the reader's feet. Tether is then finished.

## The Tether Clip

The clip saves the reader from any great fall, once per in-game day. "The void" means any great distance, not only the literal
void.

| | Outside the House | Inside the House |
|---|---|---|
| Trigger | Any fall that would kill the reader: cliffs, ravines, a missed Elytra landing, the End's edge, the void | The same: any drop that would kill, such as the great staircase's well |
| Effect | The line snaps taut and pulls the reader back to the last solid block they stood on, with no damage | Returns the reader to the last door they came through (`LabyrinthDoors.sendBack`); that door may not open where it did before |
| Cooldown | One in-game day | One in-game day |

- **One clip, one cooldown.** A save outside spends the day inside too. The day is the House's calendar day (`HouseCalendar.today`),
  read from the world's clock, as the feed sack strip's once-a-day is.
- **Lethal only.** Ordinary drops do not spend it. A fall counts when its damage would kill (fall damage, or flying into a wall
  from an Elytra); a drop into the void counts as the reader passes below the world's floor, before the void hurts them.
- **Last solid block:** where the reader last stood on solid ground (not water, not a ladder, not mid-air), kept as they move.
- **How far back (builder's call).** Back to the last solid block when it is within 64 blocks. A long glide ends farther than
  that from where it began, so then the reader is set down instead on the ground below where the fall would have ended, the
  topmost solid block of that column; only with no ground there (over the void, off the End's edge) are they taken back to the
  last solid block wherever it is.
- **The pull:** the line snaps taut and draws them back, and for about a second every sound cuts to their breathing, as in the
  vignette. It is a cut, not a flight: a blink of dark under the breathing, and they are standing where the line took them.
- **Whose:** the reader's own, like every keepsake (`Keepsakes`); in anyone else's hands it does nothing. Its line in the tooltip
  says what it does in the vignette's words; its look shows whether today's save is spent.
- **Inside, where it does not act (builder's call):** within a story, where the story's own rules hold (its falls are its own, as
  the hazard rooms cap theirs); where a scene already catches falls (the dark halls' edge, the Sphinx stair's shaft); and during
  the finale's escape, where falling stays fatal. It acts in the halls and on the great staircase.
- **The taut line (kept, builder's call on how often):** about one save in four, outside the House only, the line stays taut for
  about two seconds after the save, pointing at nothing, up and away. It does nothing.

## More than one reader

Each reader runs Tether alone in their own copy. Nobody else ever sees their suit, their line or their gap in the stars. The
suit wears the skin of a player who has died in the House when the server has one on record, and the reader's own skin when it
does not. Readers who never find the door miss nothing the rest of the mod depends on.

## What is recorded

- Per reader, kept across stays: which beat they are on, and `"Completed"`. A reader who logs out in beats 1 to 3 comes back
  where they stood, as the game keeps every player's place, in the beat they were in; beat 4 is replayed from its start.
- Per reader, for the clip: the day of the last save, and the last solid block (not saved across restarts; after a restart it is
  set again by the first step on solid ground).

## What it needs

- **Site:** one station copy in the outside dimension: the module, the airlock, the hull with its handrail, the far hatch and the
  second clip. A station block family: hull plates, panels, rack, viewport frame, handholds, handrail, hatches (shut, open),
  checklist. About 20 textures, drawn by a `tools/draw_tether_art.py` in the manner of `tools/draw_lowry_art.py`.
- **Sky:** a place sky for Tether in `HouseOutsideEffects`: black, the yard's fixed starfield with a door-shaped patch left
  empty, and Earth as a sky quad whose size follows the reader's distance along the hull.
- **First person:** the visor's edge overlay; the arms reaching in turn on the rail; the slow tumble and darkening of beat 4.
- **Cast:** the suit, a spacesuit layer over a player model, gloves off, a name tape on the chest, its visor clear and then
  showing the painted hallway.
- **Item:** the Tether Clip, two looks (wound, spent).
- **Sound:** the helmet breathing loop, generated by a `tools/generate_tether_audio.py` in the manner of
  `tools/generate_well_audio.py`. The growl is the existing near growl (`growl.near`), played to the reader alone and not
  placed in the world.
- **Systems reused:** the story dealer and its depth gates; scene copies; the sound filters; the well's breathing playback; the
  yard sky; the diving helmet overlay; the hazard rooms' gravity; the death portraits' profiles; the doorway's painted hallway;
  keepsakes and the House calendar; `LabyrinthDoors.sendBack`.

## How it would be built

Three parts, each playable and checked before the next:

1. The door, the copy and beat 1: the deal from depth 8, the module and airlock, the visor, the silence and the breathing, low
   gravity, the sky with Earth through the viewport. Built in 0.4.779 (`docs/TETHER_0_4_779.md`), not yet dealt.
2. Beats 2 to 4: the hull and moving hand over hand, Earth shrinking, the second tether and the gap, the reel, the suit with its
   skin and visor, the growl, the fall and waking with the clip. Built in 0.4.780 (`docs/TETHER_0_4_780.md`); the House deals it.
3. The Tether Clip's saves outside and inside, the taut line, logging out mid-beat, and the docs. Built in 0.4.781
   (`docs/TETHER_0_4_781.md`).

## Left to the builder

- How low gravity and tethered movement are implemented, within what this document says the reader sees and can do.
- How the station, the starfield, Earth and the door-shaped gap are built and drawn.
- How "last solid block" and "last door" are tracked, within what this document says.
- Exact timings inside each beat, within about 30 seconds each.
- The door line, the checklist's lines and the clip's tooltip line.

## Calls made in drafting

The owner's, from their design, standing unless they veto them:

- The clip triggers on lethal falls only, so ordinary drops do not spend the cooldown.
- The cooldown is one in-game day.
- The reader receives the clip on waking in the hallway.
- When several players have died in the House, the suit's skin is picked at random among them.
- The working title is Tether.

Made here, for the owner to check:

- Dealt like the other stories, never before depth 8 (the owner agreed this on December 6), and only once the reader has heard
  the growl.
- The reader is in the suit, visor and breathing, from the first step through the door.
- Low gravity in the module as well as outside.
- The breathing quickens in beat 3 and stops as the line reels in.
- The suit's "own skin" is the reader's real skin, not their House body.
- The suit's face is seen through a clear visor as it comes in, then the hallway takes the visor; a name tape and bare hands.
- The clip takes a reader back at most 64 blocks unless there is no ground below; the pull is a cut under the breathing.
- The visor and beat 4's darkening do not scale with the comfort settings; the tumble does.
- One cooldown for the clip inside and outside, on the House's calendar day.
- Inside the House the clip does not act within a story, where a scene already catches falls, or in the finale's escape.
- The taut line is kept, about one save in four.
- A reader who logs out in beats 1 to 3 comes back where they stood; beat 4 replays from its start.
- No Witness account, line or advancement for now.

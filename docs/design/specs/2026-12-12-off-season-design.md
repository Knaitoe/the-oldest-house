# Off Season: design

December 12. The owner: "I'd also like to build a vignette I've only imagined a fail state for; A haunting that results in the player
sometimes watching themselves sleep from above." And: "Homie it's just a few seconds of the player watching themselves sleep." And,
on the sources proposed (Maupassant's "The Horla", with the spare bed of M. R. James's "Oh, Whistle, and I'll Come to You, My Lad"):
"Sounds great. Run with it."

## Intent

A short haunting in a seaside guesthouse out of season. The reader takes a room with two beds and stays a few nights. Something
feeds on them while they sleep. In the morning the milk by the bed is gone, and the other bed has been slept in. If they let it feed
too often, the night comes when they see the room from above: their own body asleep in the bed, and the thing sitting on it. That
lasts a few seconds. Then they are back in the House, failed, and can try again.

The fail state is the point the owner started from. Everything else exists so that a reader can reach it by not paying attention,
and can avoid it by paying attention.

## Goals

- The view from above: about five seconds, the camera over the reader's own bed, looking straight down at their own sleeping body,
  with the figure in crumpled linen sitting on their chest. No HUD, no hand, no sleep darkening.
- A reader who does nothing but sleep fails on the third night. A reader who reads, looks and acts can get through.
- Interactivity: everything the reader learns, they learn by handling things. They read the last lodger's diary, open the drawer,
  blow the whistle, strip the spare bed, leave out or drink the milk, throw the whistle out of the window, ask the landlady for
  milk, and wake a friend.
- Multiplayer: two readers share a guesthouse, each with their own room and their own nights. An awake reader can wake a sleeping
  one, and that saves them even in the middle of the view from above.

## Non-goals

- No combat, no chase. The figure never moves towards anybody who is awake.
- No day phase on a beach. The sea is only seen from the window.
- No new time-of-day system. The clock is fixed at dusk.

## Anti-goals

- The view from above must not read as a cutscene of somebody else. It is the reader's own skin, in the reader's own bed.
- Failing must not be a trap with no warning. Before it, the reader has been fed on once and told so plainly.
- Nobody else's night changes because one reader failed.

## Approaches considered

1. **One reader's room, nights by lying down (picked).** Each reader has a room and their own count of nights. Lying down in their
   bed runs one night behind a fade, which resolves at once into a quiet morning, a heavy morning, or the view from above. This
   is short to play, easy to test, and fits the shared-copy party system (two readers in one guesthouse).
2. A real night clock shared by everyone in the house, ending when all readers sleep. Rejected: one reader would hold up another,
   and the view from above could not be timed per reader.
3. A single shared room with two beds and two readers, with the thing taking whichever sleeper has no spare bed. Rejected: it reads
   as a puzzle about bed order rather than a haunting, and leaves nothing for a single reader.

## How it plays

**The place.** Gull House, a guesthouse on a sea front in October. The House's door opens into its front hall: the landlady,
Mrs. Penrose, a hall table with the last lodger's diary on it (the first paper), and the front door out (the onward door). A
corridor runs north to two guest rooms, A (west) and B (east). Each room has the reader's bed under the window, the spare bed
across from it, a nightstand between them, a chest of drawers and a washstand. The window looks north over a strip of sand to the
sea.

**Arrival.** The first reader in a copy gets room A; the second gets room B. On a reader's first evening the spare bed is made up,
and a glass of milk stands on the nightstand ("Mrs. Penrose leaves a glass of milk for every guest on their first night").

**The diary** (source, Horla-style dated entries by the last lodger, Mr. Hollis). It tells, without explaining, of waking with a
weight on his chest; the milk gone in the morning; the spare bed turned down and slept in; a whistle found in the drawer with
QUIS EST ISTE QUI VENIT cut on it, which he blew; the thought that if he could only be rid of the whistle; and a last entry that
stops halfway.

**Things to handle** (each answers with a short gray cue):

- The **chest of drawers**: the top drawer holds the whistle. Taking it gives the reader the whistle item (once).
- The **whistle**: using it in the house blows it. A thin, carrying note; the wind comes in at the window. That calls it: the next
  night it comes whatever else has been done. While called and awake, the reader sometimes sees it sitting on the edge of the spare
  bed. When they look straight at it, it is gone.
- The **window**: a hand on it with the whistle held throws the whistle out into the sea. It is gone for good, and the reader is
  told so.
- The **spare bed**: a hand on it strips it to the ticking. Mrs. Penrose makes it up again every morning. A stripped bed gives the
  thing nowhere to lie, so that night it does not feed (unless it was called).
- The **milk**: a glass on the nightstand. A hand on it drinks it. A glass left untouched overnight is drunk by the thing instead
  of the reader: that night it does not feed.
- **Mrs. Penrose**, in the hall: her lines change with the reader's night. Asking her (talking to her a second time in an evening)
  brings a glass of milk up to that reader's nightstand, once per evening.
- The reader's own **bed**: lying down starts the night.

**The night.** The screen goes to black. After about three seconds the night is decided, in this order:

1. If the whistle was blown since the last night: it feeds.
2. Else if the whistle has been thrown into the sea: a quiet night.
3. Else if the spare bed is stripped: a quiet night ("nowhere to lie").
4. Else if there is milk on the nightstand: the milk is drunk, and the night is quiet.
5. Else: it feeds.

A quiet night: the reader wakes in the morning, rested.

A night it feeds: the count of feedings goes up. On the first, the reader wakes heavy, two hearts short of their full health until
they leave (a transient max-health modifier), the spare bed's sheet is on the floor beside it, and the cue says so. On the second,
the view from above.

**The view from above.** The black lifts onto the room from above the reader's bed: their body asleep, and the figure in crumpled
linen sitting on their chest, bent over their face. Five seconds. Then they are failed and sent back to the House (retryable, as every
failure is). If another reader wakes them during those five seconds, they are spared: the feeding does not count, they wake
"with someone shaking them", and the night is quiet.

**The ending.** A reader is done (Ready) on the first morning that follows a quiet night with the whistle already in the sea, or on
the third morning in any case. The account lies on the hall table by the front door. The endings:

- `threw_the_whistle_into_the_sea`: the whistle went out of the window and the reader slept a quiet night after it.
- `never_let_it_feed`: three nights, and it fed on none of them.
- `saw_the_season_out`: three nights, and it fed on one.

A reader who does nothing (sleeps three times, milk untouched on the first night) is spared the first night by the milk, fed on the
second, and sees themselves from above on the third.

**More than one reader.** Party of two per copy (SceneInstances). Each reader has their own room, nights, milk, spare bed and whistle
(each drawer holds one whistle, for the reader whose room it is). A reader may walk into the other room, see the other asleep, and
see the figure sitting on them. A hand on a sleeping reader wakes them: if their night has not been decided yet, it is decided as
quiet; during the view from above, it spares them. The account notes who woke whom.

## Multiplayer rules (checked by the generic sweeps)

- All per-reader state lives in `LiteraryVignettes.personal`. The shared record holds only the room assignments and arrivals.
- A reader who leaves, dies or logs off mid-night is woken and their night is dropped: no feeding, no fail.
- A third reader goes into a second copy.

## The figure and the landlady

- The figure: a `LiteraryActor` STRANGER with its own phase (374) and skin: a body wrapped in crumpled, yellowed linen, the face a
  fold of linen with no features. It sits on the edge of the spare bed (when called), or on the sleeper's chest during the view from
  above. It never addresses anyone.
- Mrs. Penrose: STRANGER phase 373, a small woman in a gray cardigan and apron, her hair pinned. She stands in the hall.

## Built from

- `OffSeasonBlock` (a new fitting block, drawn by `tools/draw_off_season.py`, which reuses the cold room's drawing helpers): BED (made
  head and foot, stripped head and foot), NIGHTSTAND (lamp; lamp and full glass; lamp and empty glass), DRESSER (shut, drawer out),
  WASHSTAND, SHEET (a sheet heaped on the floor), HALL_TABLE (with the diary, with the account). Walls, floors and ceilings reuse
  the cold room's materials.
- The whistle: an item, `off_season_whistle`.
- The view from above: a client camera mixin (`OffSeasonCameraMixin`, since 0.4.815 `HeldViewCameraMixin`, after `Camera.setup`), started by a server payload with the
  bed's position and a length in ticks, which also hides the HUD and the sleep darkening for its length.

## Calls left to the builder

- Exact cue wording, landlady lines, diary text and account text (plain words, American spelling).
- Exact block layout of the guesthouse within the stated plan.
- Sounds: vanilla sounds are acceptable (the whistle as a high flute note, the sea as ambient water).
- Door bleed, miniature note, stair company line, witness line and co-op line, in the style of their neighbors.

## Calls I made (the owner said "run with it")

- Name: "Off Season", id `off_season`, slot 275, ONE_SHOT, dealt from return depth 6.
- Three nights; failure on the second feeding.
- Party of two; one room each.

## Amendment, December 12

The owner, after the first build: "I'd shorten off season to a single night. Make the second presence obvious as the user explores the
room. Doors creaking behind them, footsteps, subtle things." And: "I'd keep the milk still."

- One night. There is no first feeding with two hearts lost: if it feeds, it is the view from above at once.
- The milk stays on the nightstand by default, and Mrs. Penrose brings another on request.
- While the reader is up, the other one in the room shows itself, always behind them: footsteps, the room's own door swinging to or
  open, the spare bed creaking, a glimpse of somebody sitting on it.
- The spare bed is no longer remade; it stays as the reader leaves it.
- Outcomes: `threw_the_whistle_into_the_sea`, `woken_in_time`, `never_let_it_feed`.
- Then the owner: "have something knock the glass over". The glass is knocked over once, as the second sign of the evening or, at the
  latest, as the reader lies down. Only a second glass from Mrs. Penrose keeps it off, so a reader who does nothing is fed on.

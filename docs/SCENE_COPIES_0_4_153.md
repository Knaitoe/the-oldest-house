# Copies of private scenes — 0.4.153

The owner's October 28 direction, after asking what isolated instances would cost: build them for every private scene that can be occupied, with the bounds suggested:
- reuse a copy once nobody's story in it is unfinished;
- build the next copy ahead;
- cap the number of copies.

Since 0.4.151 a private scene that stands once was one reader's at a time, and a second reader's door opened onto an ordinary hall. Now the second reader gets a copy of the scene of their own.

## Which scenes

This release gives copies to the five private scenes that run through the literary scenes' controller:
- the confession;
- the Holy Rabbit;
- the Wheel house;
- the diner (the second waitress);
- the split-feed bedroom (missing sleep).

Harrigan, the Whale institute and the phone in the canoe run on systems of their own. The Whale institute and the phone canoe followed in 0.4.154 (below); Harrigan followed in 0.4.155 (below); hide-and-clap, made private, followed in 0.4.158 (below). The lake house uses the same copies for its pairs, two readers to a lake (0.4.156, `docs/LAKE_HOUSE_PAIRS_0_4_156.md`).

## 0.4.154: the Whale institute and the phone canoe

Both have copies now, on the same terms.
- **The Whale institute** runs under the novel scenes' controller, which now gives each writer the location of the copy they stand in or keep (`NovelVignettes.base`). Her letters, the pigeonholes, her room and the calendar follow it. A copy is built by the novel scenes' builder and dressed by the architecture pass as well as the finishing passes. It is fitted with the same signs and numbered plates (the playtest fixes and the mail plaque repair walk every copy).
- **The phone in the canoe** gives each filmer the copy of the lake they stand in or keep (`PhoneCanoe.base`, `PhoneCanoe.inside`). Each copy of the lake has its own canoe, a saved original made with the copy and found again by its own record. The lake's clock keeps each copy's canoe while someone is there. A copy is built by the lake's own builder, with its shore dressing and safe approach.
- A reader keeps their copy while the story can still be dealt to them, by each scene's own rule. Readers who had visited a scene before it had copies keep the original.

One native case joins the co-op cases (eight; the quiet-room job runs 25). With each original taken, a copy of each is made ready. The next writer's door opens onto their copy of the institute, where the controller places them. The next filmer's door opens onto their copy of the lake. Each lake has its own canoe, and a copy's canoe is the same canoe the next time it is looked for.

## 0.4.155: Harrigan

Mr. Harrigan's story was the world's: the visits, the reading, the ticket, which building stood in his slot (study or funeral home), his body, the props and the mourners were all kept once, and once one reader finished, the rest were dealt its aftermath. Now each copy of his room keeps that record for itself (`harrigan@<copy>`), and the original's stays the world's record, as before.
- **What each copy keeps.** The story told in it: visits, beat, reading, ticket, completion. Also his body, the props and the mourners, so the copy has its own Mr. Harrigan in his own chair.
- **What stays with the reader.** Their own record (their phone, its thread of messages and calls, the kept or buried phone) stays under the world's record, since the phone goes with them.
- **A copy passed to a new reader** starts its story again from the first visit: the record is cleared except his body, the building that stands, the mourners and any props still in their frames. A prop the last reader took is laid out again, and mourners who came for a funeral leave when the room is his study again.
- **The original keeps the story the world has already told.** Once it is finished, nobody is given the original again; new readers are given copies. Worlds where someone finished Harrigan before keep that ending, and their other readers now get a story of their own instead of its aftermath.
- Every way into his scene (arrival, a click, a talk, an attack, a closed container, the room's clock) works out which copy it is about from where the reader stands, or which room is meant. The room's clock runs once for the original and once for each copy that stands. Copies are built by his own builder with the House's furnishings, filled solid first like other interior rooms.

With Harrigan done, every private scene that can be taken has copies. The 0.4.151 rule (one reader at a time, the door opening onto a hall) now applies only once a scene's copies reach the server's cap, or when `sceneCopies` is 0.

One native case joins the co-op cases (nine; the quiet-room job runs 26):
- the first reader takes his study, and a second waits for a copy;
- the copy has its own first visit and its own Mr. Harrigan, sitting in the copy and not the original's body;
- each room counts its own visits;
- once the first reader's story ends, the original stays the world's and a new reader is given a copy;
- when the second reader finishes, the next reader to take their copy starts its story again, with the same Mr. Harrigan, and the original's story is untouched.

The 0.4.151 case now checks the one-reader rule with copies turned off (a fixture cap of 0).

## 0.4.158: hide-and-clap

The owner made the clapping game private (October 29) and asked that every private scene have copies. It was the one scene without them, and its game was the world's: one round, won once for everyone. Now each copy of the room plays its own round (`hide_and_clap@<copy>`), and every reader can win it once. A won original stays the world's, as Harrigan's does, and a copy passed to a new reader is put back as new: the wardrobe out, the blindfold back on the wall. Details in `docs/HIDE_AND_CLAP_COPIES_0_4_158.md`.

One native case joins the co-op cases (ten; the quiet-room job runs 27).

## 0.4.547: the Pell house

The Pell house has copies too, two readers to a house, as the lake house's are but with neither reader's story the other's: the first takes a house, the second joins them, a third and fourth have a second house, and so on. Pairs are saved both ways round, and a reader joins only a reader alone in a house of theirs (or through its door in the last ten seconds). Since this release a shared story's thread is joined only by readers in the same copy of a scene. Details in `docs/PELL_HOUSE_PAIRS_0_4_547.md`.

## How a reader finds their copy

- **A reader keeps the copy they first enter** until they finish its story (until it can no longer be dealt to them). They come back to it on every later visit, even when the original stands empty, so anything they changed there is still there. Then the copy is free for the next reader.
- **Readers already partway through before 0.4.153** keep the original, which holds what they did there.
- **A reader with no copy** takes the first that stands free: the original first, then copies in order. A copy is free when nobody is in it (spectators hold nothing) and nobody keeps it for an unfinished story.
- **When nothing stands free,** the next copy is built, and the door says so and stays shut: "Someone is already in <the story's title>. Another is being made ready for you. Try the door again in a moment."
- **When every copy the server allows exists and none is free,** the 0.4.151 rule applies: the door opens onto an ordinary hall, "Someone is already in <title>. It will wait for you."
- **Building ahead.** When a reader takes the last free copy and another player is on the server, the next copy is built at once, so the next reader rarely waits. A player alone on a server never causes a copy to be built.
- **An operator's test door** still opens onto the original.

## The cap

The server setting `sceneCopies` (in the House's configuration, beside the encounter settings) is the most copies of each scene the House may build. It defaults to 8 and may be set from 0 to 64. At 0, no copies are built and every private scene is one reader at a time.

## Where copies stand and how they are built

- **Place.** Copies stand a million blocks west of the House, in the same dimension and at the same height as their original. Each further copy of a scene is another 65,536 blocks west. Both distances are wider than the whole slot grid, so no copy can overlap another scene, and readers in different copies are far out of each other's sight.
- **Construction.** One copy is built at a time, in bounded slices, with chunk tickets held only while it is built. The copy is built the way the original was, by the same code, and one that a stop of the server cuts short is cleared and gone through again from the beginning, as an original is ([0.4.835](BUILT_A_LITTLE_AT_A_TIME_0_4_835.md)):
  - an interior copy's slot is filled solid first, a few columns a tick;
  - the scene's own builder carves it;
  - the original's finishing passes (polish, composition, review and dressing) dress it. They run against the House origin shifted by exactly the copy's offset, so each pass's once-only checkpoint is the copy's own and never touches the original's.
- **Doors.** The copy's doors are registered under the original's door ids with the copy's number appended (`confession/entry@2`). Everything that reads a door's scene from its id still reads it, and exact comparisons (return doors, the diner's till exit, the way on) compare the id without the number. Each copy has its own entry, its own return doors and its own fitted way on into the halls.
- **Recognised as the House.** The slot grid finds copies from position alone (their offset is fixed), so a reader in a copy is inside the House rather than out through a wall. The same holds for block protection, the scene's sky and view on the client, the outdoor scenes' physical edges, and the controller's current scene.
- **Each reader's scene is where they are.** The literary controller gives every reader the location of the copy they stand in, or the one they keep. The scenes' cast, papers, lights, the bedroom's camera feed and the diner's waitress follow it. A scene's shared cast (the confession's listener) is its own in each copy.

## What it costs

Measured in the native tests, a copy of the confession room was built in about five seconds of background work, without a stall. The larger outdoor Holy Rabbit takes longer, in the same bounded slices. On disk a copy is a few megabytes at most. A copy costs memory only while someone is in it, about what one player exploring a new area costs. Empty copies are not loaded.

## Tests

One native case joins the co-op cases (seven; the quiet-room job runs 24):
- the first reader comes into the original confession room though a spectator stands in it, and keeps it;
- with another reader on the server, the next copy is built ahead; while it is built, the second reader's door stays shut;
- once it stands, the second reader comes into a copy of their own, a million blocks west. The House knows it for the confession, each reader's scene is where they are, and the copy has its own entry and way on, built like the original;
- the reader in the copy is not thrown out through a wall;
- walking out through the copy's own entry takes them back to the hall they came from;
- they come back to the copy they keep, though the original stands empty;
- once the first reader has finished the story, a new reader takes the original; the spectator keeps nothing, and nobody is hurt.

The 0.4.151 private-scene case still passes for Harrigan, which has no copies yet.

No layout, protocol or Witness pool change: 54 / 41 / two kinds / three endings.

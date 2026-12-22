# The House's people in its corridors (0.4.820)

The owner, December 14: "Any way you can have the house's original NPCs - Truant, Holloway, The Mother of Strays - roam certain
corridors? Truant should appear in earlier segments and then throughout, Holloway should start to appear in middle segments, and the
Mother in later segments, if possible." Then: "Don't just throw them in willy nilly. Their behavior should be a continued extension
of their characters. Truant helping or harassing the player, asking for more. Holloway, sharp and paranoid." And: "Holloway should also
be able to warn the player of nearby dangers/hazard rooms."

## Where and when

- Only plain gray corridors (`LabyrinthPacing.ordinary`). A corridor's "segment" is the arriving reader's own depth.
- About one corridor in five, never two running for the same reader (`HallWalkers.CHANCE`, `GAP`).
- Johnny from the third hall on, and throughout. Holloway from the deep halls (depth 12).
- The Mother is not changed. Her own ambient visits are just likelier in the dark halls' corridors (depth 16 on): 1 in 30 instead of
  1 in 300, at most one every 6,000 ticks instead of 24,000 (`LabyrinthEncounters.motherDenominator(place,depth)`, `motherGap`).
- Each is one man. Johnny is not in a corridor while he is with somebody in a place of his own or at the kitchen table. His places are
  not dealt while he is out walking, and he goes when somebody comes into one of them. Holloway is not in a corridor while somebody is
  at his camp or at the table, nor ever once he is dead. Neither visits the kitchen while walking a corridor.
- Put in where nobody can see, at least eight blocks from the reader. Gone where nobody can see, or when nobody is left in the corridor.
  A walker never outlives two minutes, or a restart.
- Everyone in the corridor sees the same man.

## Johnny

He is himself, on his own record (`Truant`). Seeing him in a corridor is a meeting. Right-click is his own conversation: what he
remembers, his remarks about people, his question, the promise. A hungry reader is offered bread or coffee in any corridor. Struck,
he flinches, says "Don't.", withdraws, and goes. His turn, by his own rules:

- **The lamp (help).** He walks ahead to the reader's way on with his lamp up, and stands holding by its door: "Go on. I've got it."
  It is counted on his record as a held door, the same help the claims later call in.
- Past twenty passes, at a meeting after the twenty was noted, with nobody newer in the corridor:
  - **The doorway.** In the doorway of the reader's way on, hand on the frame: "Not yet." The first push is pushed back (counted
    as a struggle, as at his door). The second gets by ("All right. All right. Go on."). Telling him about a story stands him aside.
  - **The cover.** He comes up with his lamp, covers their light, and holds their wrist a moment: "You first. Then tell me." It is
    counted on his record, as at the lamp.
  - **Following.** He keeps seven blocks behind them, and stops when they look round. Looked at long enough: "You skipped something."
- After he has harmed them: help, or following.

## Holloway

- He checks the corridor's doors one by one, counting under his breath.
- Once he has seen a reader, he faces them from then on, and he leaves backing out.
- His first word to anyone he has not met: "Stay where I can see your hands." To a reader who visited his camp three times and took
  nothing, it starts "You. You left it all where it was."
- **Warnings.** A reader who shows him both hands empty for two seconds is told, in their own talk panel, which of their own doors
  here not to take and why:
  - water, a floor taken up, a ceiling coming down, steam, no light, doors that shut in the heat, a downed line, weather, or "works on
    a count";
  - by direction: ahead, behind, on their left or right;
  - what is keeping behind them, if the Mother is owed;
  - "the one with the lamp", if they have met Johnny (more sharply if he has hurt them).
  The doors are dealt per reader, so each is told about their own. Right-click asks for the warning straight away, hands permitting.
- **Hands not empty.** A reader who comes within four blocks holding something is told "Closer than that and I stop being polite."
  If they stay, he goes.
- **Thieves.** A reader who took from his camp gets the crossbow and "Put it back. You think I didn't see?", and no warnings. One
  who also ran from his hunt gets a harmless bolt into the wall beside them.
- **Struck.** He puts a bolt past whoever struck him and goes.

## Files

- `labyrinth/HallWalkers.java`: the controller and Johnny's turns.
- `labyrinth/HollowayHalls.java`, `labyrinth/HollowayHallTexts.java`: Holloway.
- Hooks:
  - `LabyrinthDoors.scenesArrived` (arrival);
  - `LabyrinthDoors.use` (the doorway);
  - `LiteraryActor` (tick, talk, being struck);
  - `Truant.talk`, `open`, `struck` (a corridor meeting, bread, a blow);
  - `KitchenVisitors.elsewhere` and `TruantPlaces.weight` (one man);
  - `LiteraryRenderers.skin` (Holloway's corridor body);
  - `LabyrinthEncounters` (the Mother).
- Tests: `gametest/HallWalkerTests.java`, namespace `the_oldest_house_hall_walkers`.

## 0.4.821: doors and corners

The owner: "I want to ensure that truant can interact with environments near him, though. Peaking or leering behind corners, opening doors for players."

- **Doors** (`HallWalkers.opens`, `atDoor`): in the help turn, and in the doorway turn once he has stood aside, whoever comes right up to the door's corridor side facing it has it opened for them. His hand goes to it, `LabyrinthDoors.use` takes them through as if they had opened it themselves, each to their own door beyond, and it sounds. A door that does not open for them is not heard: he tries it once each time they come up to it, and not again within two seconds (0.4.826). The first time he says "After you. Tell me what's in there, after." Once he has opened it and nobody is within four blocks of it for a second, it shuts and he goes. The corridor's own door block is never swung open, because behind it is only the House's fabric: the door opens on the far side, as every door does.
- **Corners** (`HallWalkers.corner`, `lurk`, `poke`): the follow turn first looks for a corner. That is a clear cell 5 to 16 blocks away where the reader can see none of him, with the corridor open 0.6 blocks to his left as he faces them, so the peek gesture leans his head out round the edge. Corners ahead of where the reader looks are preferred. He takes the leer face. He moves there unseen when nobody watches either end, and walks it otherwise. If the reader looks at his leaned-out head for 30 ticks he says "You skipped something." ("Still here." the next time). After 60 ticks, or when the reader comes within 3 blocks or can see his body, he ducks back ("Don't mind me. Keep going." if come up on) and is next round another corner. After three corners, or with none left, he goes. A corridor with no corner gets the old following.
- Tests: `johnnyOpensTheDoorForWhoeverComesUpToIt` (two readers at once), `johnnyPeeksRoundACornerAndDucksBackWhenLookedAt` (a stone pillar makes the corner).

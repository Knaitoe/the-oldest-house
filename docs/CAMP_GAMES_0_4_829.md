# Camp Blood's two games (0.4.829)

The owner, of the ping-pong table in Cabin One: "You've got to make that table tennis playable, and ensure the player has a means of
finding the crafting recipe and bringing it to/crafting it in the overworld. Should require/support two players and other players should be
able to spectate." And then: "Same with the archery targets."

Both are games for two now. The rest of a party can watch, or put a name down for the next one. Each has a sheet with its plan hanging next
to it. A reader who takes the sheet home can build the thing it shows, and plays there by the same rules.

## Table tennis

The table is in Cabin One. A paddle lies at each end, a red one and a black one.

- **Taking a paddle.** Use the table from the end you want to play. Whoever was there first serves.
- **Striking.** The crosshair on the far half of the table is where the ball is sent; a thin ring marks the spot. Use plays the ball over,
  attack drives it: faster, lower, and easier to put into the net. The ball may be struck once it has bounced. The right moment is the top of
  its bounce. Too soon sends it long and too late drops it short.
- **Reaching.** A ball farther than about a block and a half away cannot be struck, and one at full stretch goes wide. The players walk.
- **The score.** Eleven points and two clear. The serve changes every two points, and at every point from ten all. A serve that touches the
  net is played again. The counter by the net shows the points to everybody, and the score is called after each.
- **Rallies** get quicker the longer they last. Two who know the game lose a point after some ten strokes, two beginners after four or five.

## Archery

Three targets stand before the hay between Cabins One and Two, each with a red bow and a blue one hanging on it. Each target is a range of
its own, so three matches can be shot side by side.

- **Taking a bow.** Use the target, and go back to the line.
- **Shooting.** Hold use to draw, let go to loose. The aim settles as the string comes back, holds for about a second and then begins to
  shake. Crouching halves the wander. An arrow drops on its way, so aim a little high.
- **The score.** One arrow each in turn, three to an end, three ends. Gold counts 9, red 7, blue 5, black 3 and white 1, by the color of the
  very pixel the arrow stands in. A tie is settled by one arrow more each, nearest the middle.
- **The line** is wherever the first arrow of the match was loosed from, eight blocks from the target at the least. The other archer may not
  step over it.
- The arrows of an end stand in the straw until it is counted. They do no harm, and they fly by anybody who walks in front of them. One that
  is still on its way after four seconds is lost, and counts as wide.

One reader alone can serve, or shoot at the target for practice. A game of either kind takes two.

## Watching, and the next in turn

Everybody within 48 blocks sees the ball, the arrows and the score, and hears both. Whoever uses a table or a target that has two players
already puts their name down, and is called when that game is over: the winner stays on, and the loser makes way. Used a second time it takes
the name off again. A name that is called has twenty seconds to come, and then it is the turn of the one after.

A paddle or a bow belongs to its table or target. It goes back if it is dropped, if its player walks off, dies or leaves the game, or when
they crouch and use the table again. Two who have a place while others are waiting, and have not played for two minutes, lose it.

## The two plans

- **In the camp.** A sheet hangs by each game: by the cubbies in Cabin One, and on the board at the end of the archery line. Using it takes it
  off its nail and shows it, with the grid it is built from. There is another under it for the next reader.
- **Being told.** The posted schedule, at the flagpole and in every cabin, has a page for free time that names both games and says "One sheet
  to a camper, to build your own at home." Whoever takes a paddle or a bow in the camp is told where its sheet hangs, once, about ten
  seconds after they have been told how it is played.
- **Having missed them.** The camp is not dealt a second time. A reader who has finished it without a sheet, or finished it before there were
  any, finds both in the drawers of the House's plain ground, one after the other, under whatever is in there: "Under it all, a sheet from the
  camp's crafts binder, in pencil." Crouch to take it.

Either way the recipe goes into the reader's recipe book.

| Object | Made from | Pattern |
|---|---|---|
| Table Tennis Table | its sheet, three planks, two string, two iron ingots | planks across the top; string either side of the sheet; iron at the two lower corners |
| Archery Target | its sheet, three hay bales, two sticks | hay above the sheet and either side of it; sticks at the two lower corners |

The sheet comes back to the grid, as the house chalk and the tin of darts do (docs/LAST_ORDERS_KEEPSAKES_0_4_417.md), so a reader can build as
many as they like. Somebody else's sheet makes nothing.

At home the table is three blocks long and two wide, laid away from whoever sets it down, and the target is two blocks high. Broken, each
drops itself whole. Anyone may play, not only the reader who built it.

## What the camp's man makes of it

- **He hears every serve** from anywhere within 32 blocks, as he hears a reader who runs, and comes to see.
- **An arrow stops him.** It is blunt. He stands for two seconds, pulls it out and looks at it, and then he comes for whoever loosed it.
  Twenty seconds have to pass before another stops him.

Nothing else in the story changes. Neither game has to be played to get past the last cabin.

## How it is made

- **One ball for everybody.** A stroke is a few numbers: where the ball was struck, where it was sent and how far into the rally it is. The
  server and every client work the same flight out from them (`TableTennis.Flight`), so nothing is sent while the ball is in the air. A
  player's own stroke is played at once on their own side and sent with the moment it was made; the server checks that moment, the reach and
  whose turn it is, and refuses what could not have been (`TableTennisTables.stroke`). Two readers, one a tenth and the other a fifth of a
  second away from the server, play a game through with hardly a stroke refused.
- **One wander for the bow.** The sway is worked out from how long the bow has been drawn (`RangeBowItem.sway`), on the archer's own screen
  and on the server alike, so the arrow goes where the crosshair was.
- `PairGame` is what both share: two places, the names in turn, the calls. `LentThings` is the rule for what is lent and goes back.
  `CampGames` is the camp's side: where everything stands, the sheets, and what an older camp needs.
- The pictures come from `tools/draw_camp_games.py` and, for the two sheets on the wall, `tools/draw_camp_fittings.py`, sixteen pixels to a
  block. The sounds come from `tools/generate_camp_games_audio.py`.
- **Tests:** `TableTennisTests` (11), `ArcheryTests` (8), `CampGamesTests` (5) and
  `HouseDrawersTests#theSheetsLeftBehindAtTheCampTurnUpInTheHousesDrawers`. Both games were also played through once by two running games on a
  server of their own: eleven to nine in two and a half minutes, 97 strokes and none refused, and 79 to 77 in under a minute.

## Worlds that already have a camp

A camp built with 0.4.828 has the old table and targets, which were only to be looked at. They are changed for the new ones, with the sheets,
the next time a reader is there. A camp older than that has neither, and keeps to what it has; its readers find the sheets in the drawers.

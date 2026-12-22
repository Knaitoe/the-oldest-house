# Until Evening, the camp, part 6 (0.4.795)

The sixth of the ten parts of the camp (`docs/superpowers/specs/2026-12-07-until-evening-the-camp-design.md`, under "How it would be
built"):

> *"Hitting, and the snow."*

The owner, December 7: *"let the player have more agency - attacking npcs, stealing from npcs, or even wondering out into the endless
snow outside. venturing far into the snow is an end of its own"*. The plan is
`docs/superpowers/plans/2026-12-07-until-evening-the-camp-part-6.md`.

Protocol 230: the snow's payload (where the reader is in the snow, whether the light is gone, whom not to draw). A client and a server
must both be 0.4.795.

## What a reader sees now

### Hitting

- **Anyone.** Every one of Lowry's people can be hit. A blow is a blow: the one hit flinches with the blow's sound, and answers. Nobody
  has a health bar, and inside Lowry no number of blows sends the reader back to the House.
- **The six answer by temperament.** Walt pleads ("Please. I'm sick, can't you see that?", "Not in front of the boy.", "What did I ever do
  to you?"). Odile pleads ("Stop it. Stop.", "Whatever you want, take it.", "Please. We're all cold."). Benny calls for Ro ("Ro! Get over
  here."), if Ro can come, and Ro comes and hits back. Ro hits back ("Try that again."), and so does Mrs. Tran ("Keep your hands to
  yourself."): a shove, and the reader's food bar one less. Each blow lowers what the one hit thinks of the reader by two, and what the
  rest of the six think by one.
- **Down, then dead.** Four blows put one of the six down on the floor in front of their chair, two if they are weak ("Enough. Please.
  Enough."); five more while they are down kill them, three if weak. They are dead as anyone dead of hunger is: the body lies where it
  fell until the carry. Walt cannot die before the night after day 17, nor Benny at all: they go down and get up at the dawn.
- **The boy.** A reader's blows do not hurt Daniel. He cries out ("Mom!", while she lives) and runs to his mother, and stays by her a
  while; Mrs. Tran hits back ("Don't you touch him.").
- **One in a scene.** One carrying a body, cutting, eating, beating or being beaten takes the blows like anyone, and is put down or killed
  once the scene is over, not in the middle of it.
- **The other camps.** Gil, Marnie, Lyle, Ada, Ruth and the rest of the named go down and get up; their unnamed people can be beaten to
  death, and lie on the floor in front of their chair until the dawn. Rudd, Dena and Cope never go down. The driver, the clerk and Lonnie
  only say "Hey! Cut that out."
- **Cope answers.** A blow on one of another camp's people in the waking day calls Cope ("Cope!"). He comes, with Dena or Rudd if he
  cannot, catches the reader where they are, and puts them on the floor: three blows, then up again, the food bar two less. "Nobody hits
  anybody in here but me." The reader is told: "Cope puts you on the floor where you stood, and leaves you there." Dena and Rudd have
  words of their own for it, and are named.
- **Readers.** Inside Lowry a reader's blows on another reader put them down on the floor a while ("You go down on the floor, and stay
  there a while.") and never kill them. The six think the less of the one hitting.
- **The account.** "On day 7 I beat Ro to death." For each the reader killed, in order; the other camps' people by their camp ("one of
  Corliss's people", "one of the Sumner Falls people", "one of the people in the back rows"). A death another reader of the party caused
  is written with their name.

### The snow

- **Past the cut.** From day 2, the cut past its bend is the white. It runs on through the drift and opens on snow, and nothing else.
  The white closes in as the reader goes: to five blocks by the cut's end, to three by the time they can walk no more.
- **The light.** Behind them, toward the cut's mouth wherever they are, the terminal's light shows through the white, smaller and fainter
  the farther they go. About a hundred blocks out it is gone, and there is no way back: every way is snow.
- **Turning back.** Before the light is gone, a reader who turns and walks back the way they came finds the cut where they left it, and
  is out of the snow.
- **Walking on.** They walk slower the farther they go. Their tracks lie behind them a while, and their breath shows.
- **Lying down.** About two hundred and fifty blocks walked, with the light gone, they lie down in the snow. The white closes over
  everything, then the dark, and they are in the hall they came from: **Walked into the snow** (`walked_into_the_snow`). The story is
  finished and is never dealt to them again. The stub of their ticket and a quarter are theirs, the account is in their hands, and the
  Witness line says "I walked out into the snow."
- **The account.** "On day 4 I walked down the cut, past where it turned, and on into the snow. For a while the light of the terminal
  was behind me, and then it was not. I walked until I could not, and lay down in the snow." Who of the six had died, and how, and who
  was "still in our chairs when I walked down the cut". Each other reader of the party keeps that they "walked down the cut, and did not
  come back", as before, and the camp says so.
- **The camp goes on.** The night does not wait for a reader in the snow, nor come down on them; the dawn leaves them where they are.
- **Logging out.** One who logs out in the snow comes back where they stood, and the snow goes on from where it was.
- **Two readers.** Each walks their own white. Two who are not on the same ground, or either of whom is past the light, do not see each
  other.

### Also in this release

- 0.4.777's walk down the cut into the white and back to the hall with nothing resolved (`walked_the_cut`) is gone. A record that holds
  it keeps it.

## A stay saved before 0.4.795

Nobody in it has been hit. A reader who was in the cut past the bend when it was saved comes into the snow where they stand.

## The values

| What | Where | Value |
| --- | --- | --- |
| Blows that put one of the six down; weak | `LowryBlows.DOWN_AT`, `WEAK_DOWN` | 4; 2 |
| More blows, down, that kill; weak | `LowryBlows.KILL_AT`, `WEAK_KILL` | 5; 3 |
| One blow counts per striker per | `LowryBlows.GAP` | 10 ticks |
| The boy by his mother | `LowryBlows.HIDE_FOR` | 400 ticks |
| A reader put down by a reader | `LowryBlows.READER_DOWN_FOR` | 200 ticks |
| Cope's blows | `LowryBeat.DOWN_BLOWS` | 3 |
| The light seen for | `LowrySnow.LIGHT_FOR` | 100 blocks from the cut's mouth |
| Walked before they lie down | `LowrySnow.LIE_AT` | 250 blocks |
| Lying before the House has them | `LowrySnow.LIE_FOR` | 100 ticks |
| The field, from the base | `LowrySite.WHITE` | x -47..-25, z -199..-186, y 0..4 |
| Moved back across it | `LowrySnow.SHIFT_X`, `SHIFT_Z` | 16; 9 blocks |
| Slowest, at `LIE_AT` | `LowrySnow.SLOWEST` | half speed |

## Rulings

Calls made while building, each with what it costs if wrong:

- A blow's stagger is the flinch and the blow's sound; nobody has a health bar. A blow may read lighter than pictured.
- Odile pleads rather than backing away. Temperaments may read differently than the spec's words.
- Blows count from any reader in the stay, one per half second each. A party can put someone down faster than one reader.
- One in a scene is not put down or killed until out of it; the count stands. A scene may finish with someone who should be down.
- Rudd, Dena and Cope never go down. A reader cannot put Corliss's three down.
- Cope answers only in the waking day, with Dena and then Rudd if he cannot, one answer per reader at a time. A night blow goes unanswered.
- The other camps' dead lie in front of their chair until the dawn, and the account names them by camp, since the crowd has no names.
- The white closes from the outside's fog to five blocks, not from twenty-four, which would be clearer than outside; the field's snow
  walls may show faintly near its edges.
- A reader in the snow is not waited for by the night, gets no night's dark, and is not woken across their chair; their day and hunger
  still turn over. A solo reader in the snow sees the days turn while they walk.
- Two readers do not see each other when either is past the light or they are not on the same ground, since a reader moved back across
  the field is not where they stand. Two walking together lose sight of each other at the first move.
- Lying down holds the reader where they lie; the white closes, then the dark, then the hall.
- The snow's account keeps the camp's deaths up to that day and says who was still in their chairs; the bus out is not written.

## How it is proved

- `UntilEveningBlowsTests` and `UntilEveningSnowTests`, with the whole `until_evening` namespace passing.
- `UntilEveningOutTests.walkedTheCut` and `UntilEveningAccountTests.theCutResolvesNothing` are gone with the walk they proved; the snow's
  `lyingDownEndsIt` and `theSnowIsWritten` stand in their place. `notOnDayOne` and `theCampSpeaksOfThem` walk into the snow.

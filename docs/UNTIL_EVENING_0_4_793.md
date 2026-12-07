# Until Evening, the camp, part 4 (0.4.793)

The fourth of the ten parts of the camp (`docs/superpowers/specs/2026-12-07-until-evening-the-camp-design.md`, under "How it would be
built"):

> *"Theft and punishment: the camp stealing and punishing by stage; the reader robbing anyone; the other camps' scripted beatings
> shown."*

The owner, December 7: *"show the violent retribution when one npc is perceived as stealing from another npc"*, and *"let the player
have more agency - attacking npcs, stealing from npcs"*. The plan is `docs/superpowers/plans/2026-12-07-until-evening-the-camp-part-4.md`.

Protocol 228, as 0.4.792: no new gestures. A client and a server must both be 0.4.792 or later.

## What a reader sees now

### A beating

- **Played out where it can be seen.** A beating a reader can see (one of its people, or where it happens) is played out. The one
  beaten is pulled down on the floor where it happens. Those beating them come to stand over them, one in front and the others to
  either side, and anyone near stands a little behind. A blow falls every three quarters of a second, heard where it lands. Then they
  go back to their seats. A beating nobody sees simply happens.
- **What it leaves.** One of the six beaten down lies on the floor in front of their row until the dawn, a little hungrier. One beaten to
  death lies there until the morning's carry takes them, as any of the camp's dead are carried. Benny is never beaten to death, nor Walt
  before the night after day 17, nor the boy ever beaten at all.
- **Standing in front of it.** While the blows fall, a hand on one of those beating, or one standing by, stands in front of it. For the
  camp's own beatings it holds if the camp thinks well enough of the reader: the least that any of those beating thinks of them, and one
  more for every other reader standing with them, at least 4. A stand that holds stops it ("All right. For you. Not again."). One that
  fails gets the reader three blows, a shove back and their food bar down 2, and the beating goes on.
- **Joining in.** A hand on the one beaten is one more blow, at once. They ask the reader to stop, and one of the six beaten so thinks
  the less of them.
- **The day waits.** The camp does not bed down while a beating is under way. The night finishes any beating still going, and so does a
  stay brought back from memory.

### The camp steals

- **Who.** Once a day, from day 7 to day 17, a quarter of the way into the day (after the morning's ration, before the midday meal), if the camp is at stage 2 or worse: Mrs. Tran for the
  boy, while he lives and is hungry; else Ro, while he is hungry; else nobody.
- **What.** One thing from the box if it holds any; with the box empty, from the fullest lap of the six but the thief's own and the boy's.
  Ro eats his at once. Mrs. Tran sets hers in the boy's lap.
- **Seen.** Ro is seldom seen; Mrs. Tran mostly is. It needs someone of the six awake to see it, and never Walt or the boy. Each who saw
  thinks the less of the thief, and the one robbed less again. The first who saw names the thief to the room. Then the two strongest of
  Benny, Ro and Mrs. Tran, other than the thief, beat them where they sit. From stage 3, a thief who was already weak is beaten to death.
- **A reader who saw it.** Readers looking at the thief as it happens keep it (own `SawTheft`).

### A reader caught

- **By the camp's stage.** A reader seen by one of the six taking from a lap, or from the box, is dealt with as the camp now is. At stage
  0, the words, as before. At stage 1, their name said aloud to the room, and a shove. From stage 2, they are beaten down where they
  stand and held down in their chair until the dawn, as at another camp's box, their food bar down 3 (never below 1). At stage 4 the day
  is kept against them (own `CaughtDay`). A reader is never killed for it. The one who saw thinks the less of them.

### Robbing anyone

- **Pockets.** Everyone carries one thing: Walt and Marnie a coat; Odile and Dena two quarters; Benny, Ro, Rudd and Lyle a pack of
  cigarettes; Mrs. Tran three quarters; Cope four; Gil one; Ada a paperback; each of the other camps' crowd a quarter. The boy, the driver
  and the clerk carry nothing.
- **A stoop on a sleeper.** A stoop on someone dozing or asleep, with nobody else looking, takes what they carry, once a stay.
- **Caught at it.** Someone awake catches the reader at it themselves; someone asleep but seen by another, the one who saw does. Nothing
  is taken. One of the six catches as above; one of the other camps as at that camp's box. One of the six robbed, or reached for,
  thinks the less of the reader.
- **The dead.** A stoop on one of the six dead, anywhere but out in the snow, takes their coat, once. Taking from the dead is not theft.
- **A coat put on.** A reader holding a coat from Lowry, a hand on one of the six living who has none from a reader: it is theirs. They
  thank the reader and think the better of them. Away from the fire, with the power gone, they lose half as much warmth each quarter.

### The other camps' beatings, in the day

- **Gil, on the morning of day 4.** Ten seconds into day 4, Cope beats Gil on the floor by Corliss's machine, Rudd and Dena standing by and
  Marnie reaching for Cope. The lines are as the night had them: Gil's, Rudd's, Marnie's and "That's enough." Any stand stops it, with
  Rudd's "Let's all stay friends." Gil goes back to his seat after, hurt (hurt less if a reader stopped it). A reader who joins in, stands,
  or saw a blow and did neither is kept as before (own `Beating` 1, 2 or 3).
- **The man from Sumner Falls, on day 7.** A hundred seconds into day 7, two of Gannett's beat the first of Sumner Falls's on the floor in
  front of their front row; the woman whose candy bar he took stands behind and says so. No stand stops it: a reader who stands is
  beaten down and it goes on.
- **No beating by night.** The night after day 4 is quiet now; Ro's walk to the box begins that night instead of after day 7.

## A stay saved before 0.4.793

It has no beatings, nobody downed, nothing the six think of each other, no theft that day, nobody robbed and no coats. A stay saved during
day 4's morning, or day 7's, before the beating's time has it when it comes back; one saved later than that does not. A stay saved past
the night after day 4 keeps Gil's outcome as it was.

## The values

| What | Where | Value |
| --- | --- | --- |
| Between blows | `LowryBeat.BLOW_EVERY` | 15 ticks |
| Blows of a beating; of one that kills | `LowryBeat.BLOWS`, `KILL_BLOWS` | 8; 14 |
| Food lost beaten down | `LowryBeat.HURT` | 3 |
| Regard a stand needs | `LowryBeat.STAND_AT` | 4 |
| Food lost by a reader in a failed stand | `LowryBeat.BEATEN_DOWN` | 2 |
| The longest walk to a beating, or home | `LowryBeat.LEG_LONGEST` | 400 ticks |
| The day's theft | `LowryTheft.THEFT_AT` | 1800 ticks into the day |
| Less thought of a thief by each who saw; by the one robbed, again | `LowryTheft.SEEN`, `ROBBED` | -3; -3 |
| Less thought of a reader by one of the six who saw them take | `LowryTheft.SAW_READER` | -2 |
| A shove at stage 1 | `LowryTheft.SHOVE` | .9 |
| Gil's beating | `LowryBeat.GIL_AT` | 200 ticks into day 4 |
| Gil's blows | `LowryBeat.GIL_BLOWS` | 41 |
| The Sumner man's beating | `LowryBeat.SUMNER_AT` | 2000 ticks into day 7 |
| Ro's first night at the box | `LowryWatch.RO_FROM` | the night after day 4 |
| Warmth lost a cold quarter, with a coat | `LowryCamp.warm` | 2 (4 without) |

## Calls for part 5 and after

- Own `CaughtDay` is kept for part 5: the day a reader was caught at stage 4.
- Ro beaten to death would leave day 19 without him, which assumes him. Thefts kill only a weak thief at stage 3 or worse; part 5 should
  guard day 19, or let another take his part.
- Daniel does not yet hide his face during a beating.

## Rulings

Calls made while building, each with what it costs if wrong:

- Those beating stand in front of and to either side of the one beaten, by which way the one beaten faces. A crowded row may put one
  against a chair.
- A stand's regard is the least that any of the six beating thinks of the reader. One who likes the reader cannot save a stand alone.
- A stand that holds hurts the one beaten only if a blow had fallen.
- A beating saved, begun or not, is done as the stay comes back.
- A hand while they gather, or as they go back, does nothing.
- A failed stand is three blows, a shove and the food bar down 2, not held down: holding down is for a thief caught.
- The theft itself is not walked: a reader sees what it leaves (the box or a lap one less, the boy's lap one more), the naming and the
  beating.
- The day's theft is spent at the first look past its time, whether anyone stole or not. A camp that reaches stage 2 at the midday meal
  steals from the next day.
- Able to steal, see or strike means living, not dying, not lying beaten down and not in a beating.
- The first who saw, in cast order, names the thief. The one robbed thinks less again only for a lap; the box is nobody's.
- Someone awake catches a reader at their pockets themselves, before anyone else who sees.
- One of the six thinks less of a reader who reached for their pockets, caught or not.
- A coat can be put on one of the six asleep, one coat each from a reader. Walt robbed of his coat is no colder.
- The coat halves only the cold away from a fire.
- A body can be stripped wherever it lies but out in the snow.
- Gil's people stand where the night had them, and Marnie behind Gil; the Sumner man's along the floor in front of the row, north and
  south of him.
- Gil's and the Sumner man's beatings come only in the waking day before the evening. A day moved past, or let go straight into its
  evening, has neither; the night still keeps Gil beaten.

## How it is proved

`UntilEveningBeatTests` (11 tests): a beating watched and unwatched; one of the six down until the dawn; a beating to the death; a stand
that holds, one that fails, and two readers standing together; joining in; a beating waiting for a carry; the night finishing one; and
one saved and brought back. `UntilEveningStealTests` (12): who steals; nothing below stage 2; Ro unseen; Ro seen and beaten by Benny and
Mrs. Tran, Odile thinking less of him; a weak thief killed at stage 3; Mrs. Tran feeding the boy; from a lap with the box empty; nothing
to take; a reader shoved at stage 1, beaten down at stage 2 and marked at stage 4; and once a day. `UntilEveningRobTests` (7): what each
person carries; a dozing man robbed once; someone awake, and someone of another camp, catching the reader; a coat from the dead; a
coat on the boy and the cold it keeps off; and the warmth rule. `UntilEveningWatchTests` moves Gil's beating to the morning (a stand
stopping it, joining in, unwatched), adds Ro on the night after day 4, and the Sumner man watched and unwatched.
`UntilEveningBoxTests.theBoyFirst` leaves four things for the night after day 4, since Ro now takes one then. The whole Until Evening
namespace passes: 342 tests.

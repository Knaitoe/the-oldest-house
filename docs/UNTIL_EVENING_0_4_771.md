# Until Evening, part 2 (0.4.771)

The second of the eight parts of Until Evening (`docs/UNTIL_EVENING_PROPOSAL.md`, under "How it would be built"):

> *"The people, seated and talking, day 1 and day 2; camps form."*

Part 1 (`docs/UNTIL_EVENING_0_4_770.md`) built Lowry Transfer whole and empty and brought the reader in on the night coach. This part
fills it:

- the reader's busmates ride in with them, with the driver at the wheel;
- a clerk keeps the kiosk;
- the waiting room holds four busloads;
- on day 1 everyone sits where they like; on day 2 they sit by their own bus's wall;
- one passenger walks out down the cut;
- Rudd offers each reader a candy bar, and Ada warns them.

Days do not pass on their own yet. Part 3 brings sleep, the board turning and the loudspeaker. Here the stay is on day 1 until a test
or a later part moves it on. The story is still not dealt and adds no Witness source.

No blocks are added. Layout and protocol are unchanged. The people are 25 new painted sheets.

## The people

They are 25 people, on stranger phases 317 to 341 (`LowryPeople`), painted by the shared cast painter (`tools/paint_character_skins.py`,
rows `literary_lowry_*`).

The camps are named for the city each coach left from. The names are invented; nothing comes from the story.

| Camp | Who | Where on day 2 |
|---|---|---|
| **Ashby**, the readers' coach (B) | Walt Mercer, Odile, Benny Aldana, Ro, Mrs. Tran, Daniel | the west wall |
| **Corliss** | Hollis Rudd, Dena, Cope, and three more | the east wall |
| **Sumner Falls** | Gil Pruett, Marnie, Lyle, and two more | the front rows |
| **Gannett** | Ada Voss and five more, one of them the passenger who walks out | the back rows |

Three people belong to no camp:

- **The driver** is at the wheel on the road, asleep at it in the bay on day 1, and gone on day 2.
- **The kiosk's clerk** stands behind the counter.

Daniel is a small boy (drawn at .68 of a grown body) and Lyle is fifteen (.92). Nothing in this part harms anyone.

Readers who came through the door together are the Ashby camp. Readers do not choose a camp.

## Where they are

Each person has a spot for every state of the copy (`LowryPeople.spot`): the ride's leg, whether the busmates have gone in, the day,
and whether the passenger has walked out.

- **On the ride,** the six sit in their seats in whichever still coach the ride is in. When the readers are moved from one coach to
  the next in the white, the passengers are moved with them.
- **At the bay,** once B's door opens, the busmates go in to their seats in the waiting room. They wait until nobody is looking at
  them or at the seat they are going to.
- **The bay doors** wait for a busmate still aboard B for ten seconds. Then they come down anyway. A reader who keeps facing the chairs
  can't hold them up forever. Anyone left aboard goes in behind them, unseen.
- **On day 1** everyone sits where they like. On day 2 they sit by their bus's wall.

Every other appearance, move and removal waits until neither the old spot nor the new one is watched (`LiteraryVignettes.watched`).
A second copy of anyone, which a restart or a reused copy could leave, is let go.

## The day, and a stay that is kept

The stay has a day: an index into the board's days, 1, 2, 4, 7, 10, 14, 17 and 19. The board's day cell shows it. It is saved with
the ride, along with where the room's talk has got to and whether the passenger has walked out.

The bay doors coming down begins the stay. From then on the copy belongs to its party until the story ends:

- **When it stands empty,** it is let go from memory but not reset. Its saved stay keeps the day, the doors and the people.
- **A reader of the party who comes back** is put in the waiting room on the same day, with the same people where that day has them.
- **To anyone else** the copy is full (`SceneInstances.held`), and they are given another one.

## What they say

Lines are in `LowryTexts`:

- **Each named person** has one to three lines a day. They are said in turn to each reader who goes to them, and counted for that
  reader alone.
- **The crowd** say a line from the day's pool.
- **The driver** asks a reader to sit while the coach moves: "Sit down, please, while we're moving." As K's door opens the driver calls
  the last stop. While it is open the driver says the coach won't leave without them. Asleep, the driver says nothing, and the reader
  is told "Asleep."
- **The clerk** has two lines.
- **Rudd, on day 2,** holds out a bar from his bus's machine the first time a reader comes to him: "Go on. Ours had a whole row of
  these." Each reader takes it or leaves it for themselves. A bar taken is lent, like everything at Lowry. His own bar, distinct from
  the terminal's, is part 7's.
- **Ada, on day 2,** warns a reader the first time they come to her. Before the passenger has gone, she warns them about the man with the
  sack. After, she warns them about the cut.
- **The room** talks among itself. Every fifteen seconds the day's next line is said once, by its speaker, for everyone near enough
  to hear. A line is skipped when its speaker is away from the room or asleep, or when it is about a passenger who has or hasn't gone yet.

The journal keeps these lines under "the night coach to Lowry Transfer" until the coach is in the bay, and after that under "Lowry
Transfer, day N", where N is the board's day.

## The passenger who walks out

Half a minute into day 2, one of the Gannett bus stands up and walks out:

1. They go up the aisle to the front leaves, which open for them.
2. They go down the cut and round its bend.
3. Out of everyone's sight, they are gone, and the stay keeps that they went.

The leaves shut behind them, unless a reader is in the doorway or out in the cut. In that case they wait, and they shut once the
reader is back in. If they can't find the way out, they are let go unseen after two minutes anyway.

## How it is proved

The tests are in `UntilEveningPeopleTests`, in the Until Evening namespace:

- everyone has a face and a seat;
- the busmates ride in;
- the room is full on day 1;
- nobody is doubled;
- a copy that is let go is let go with its people;
- nobody moves while watched;
- the busmates go in at the bay, and the bay doors wait for them but not forever;
- the camps form on day 2;
- a stay is kept when everyone leaves, and is never another party's;
- each named person has their own words;
- Rudd's offer is each reader's own;
- Ada's warning;
- the room's talk is said once for everyone;
- the driver calls the last stop;
- the passenger walks out, and the leaves wait for a reader in the cut.

The cast and two-reader sweeps have Until Evening cases (`CastConductTests#untilEvening` and `TogetherConductTests#untilEvening`). Both
settle the readers into the waiting room as if they had ridden in (`UntilEvening.settle`).

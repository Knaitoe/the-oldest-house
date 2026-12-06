# Until Evening, part 4 (0.4.774)

The fourth of the eight parts of Until Evening (`docs/UNTIL_EVENING_PROPOSAL.md`, under "How it would be built"):

> *"Hunger, the box, rations, giving, taking."*

Part 3 (`docs/UNTIL_EVENING_0_4_772.md`) let the days pass at Lowry Transfer. In this part the stay goes hungry:

- the reader's own food bar is the stay's gauge, and it is put back exactly as it was when they leave;
- it falls a step for every day, and only the terminal's own food raises it;
- on day 4 the machines are broken open, and the reader's camp keeps its share in a box under its chairs;
- each morning Odile sets out a share for everyone, the boy first and her own to Walt, and at midday the camp eats;
- a reader can give a person something to eat, take a person's share, or take more from the box, and someone may see.

Each of these acts is recorded for the account in part 8. The story is still not dealt and adds no Witness source.

Layout is unchanged. Protocol 211 adds:

- a kind for Lowry's fitting, the box, so its block states change;
- three items, crackers, peanuts and soda. The candy bar now stacks to sixteen.

## The gauge

The reader's own food bar is the gauge at Lowry (`LowryHunger`).

**Kept.** As a reader boards a new ride, their bar is kept as it was: level, saturation and exhaustion, in their own record.

**Taken over.** When they step down onto the bay, the stay's gauge is their bar then. From the time the bay doors come down, the gauge is
pressed onto the bar every tick with nothing to spare: no saturation and no exhaustion. The bar moves only as the stay moves it.

**The fall.** Four points, two drumsticks, for every day the stay moves on, charged as the reader wakes. A reader away while the camp
slept is charged for each day they missed when they come back.

**Eating.** The terminal's own food, lent in this run, raises the gauge by its nourishment, to twenty. Anything from outside can be
eaten, and does nothing.

**At nothing.** The gauge never kills: nobody takes starving damage in the place. At nothing the reader walks slowly, and the edges of
their view close in.

**Put back.** However the reader leaves, their bar is put back exactly as it was when they boarded. That covers walking out, dying,
logging in after the copy was let go, and leaving from the coach without ever stepping down. The stay's gauge is kept with the stay: a
reader who goes back in finds it where it was, and a new ride starts again from their bar.

## The terminal's food

Each is drawn like the kiosk's things (`tools/draw_lowry_art.py`), and each is lent in the run, like everything at Lowry.

| Item | Nourishment | Stacks |
|---|---|---|
| Crackers | 2 | 16 |
| Peanuts | 1 | 16 |
| Candy bar (the kiosk's) | 2 | 16, up from 1 |
| Soda, drunk | 1 | 16 |
| Coffee (the kiosk's) | as before | as before |

## The box

At the dawn into day 4 all four snack machines are broken open and counted. The reader's camp's share goes into a cardboard carton at
the north end of the Ashby row: twelve crackers, twelve packets of peanuts, six candy bars and ten sodas, forty things.

- A hand on it opens it, as a chest of three rows titled "The box".
- Two readers in it at once see the same things.
- It takes nothing but the terminal's own food of this run.
- There is one box for the camp, with the same forty things however many readers there are.
- It is kept with the stay.

Before day 4 nothing stands there.

## The morning ration

At each dawn into days 4 to 17, Odile sets out a share for everyone of the camp:

- two things each on days 4 and 7, and one from day 10;
- filled in turn: Daniel, Mrs. Tran, Walt, the readers woken (by their place in the party), Benny, Ro, and Odile last;
- each thing from the kind there is most of;
- Odile's own share goes in Walt's lap, so Walt has two and she has none;
- a share the box can't fill is short, or missing. When the box runs short, the boy is fed first.

The people's shares sit in their laps, where a reader can see them. A reader's own share is put in their hands as they wake: "Odile
has left your share beside you." A reader away that morning has no share of it when they come back.

## Midday

Each of the Ashby six has a gauge of their own. It starts at sixteen and falls by four at each dawn. Two minutes into the day
(`LowryBox.EAT_AT`) everyone eats their share, watched or not, and their gauge rises by what it held, to twenty. A share not eaten by
night, because the readers lay down before midday, is eaten before the next morning's is set out.

The people's gauges change nothing that can be seen in this part. Their paintings still go by the day; the gauges are kept for the later
days, part 6's.

## Giving and taking

A hand on a person:

| Hand | What happens |
|---|---|
| Holding something of the terminal's | One is given. One of the Ashby six eats it at once; anyone else's is recorded only. They thank the reader. |
| Sneaking, at one of the Ashby six with a share in their lap | The share is taken into the reader's hands, even from someone dozing. |
| Otherwise | They talk, as before. |

What they say when given something:

| Who | They say |
|---|---|
| Walt | "That's kind of you. Thank you." |
| Odile | "You need it more than I do. ...Thank you." |
| Benny | "Thanks. I owe you." |
| Ro | "Well. Look at you." |
| Mrs. Tran | "For him. Thank you." |
| Daniel | "Thank you." |
| Anyone else | "Thank you." |

**Taking from the box.** While the box is open, what the reader's own hands move out of it and into it is counted. As it closes, more
out than in was taken. More in than out was put back, and that is not recorded. Whatever reaches their hands in another way while the
box is open, such as the morning's share, is not counted. Anyone who sees them at the moment they take something has seen it.

## Who sees

Taking a share or taking more from the box may be seen. Nobody sees anything in the dark between days. Otherwise the first of these who
can see the reader sees them:

- one of Lowry's people, not dozing, within 12 blocks, facing within 60 degrees of the reader, with nothing between;
- another reader in the copy, up and within 16 blocks, with the reader within 70 degrees of where they look, with nothing between.

One of the people who sees says so to the reader:

| Who | They say |
|---|---|
| Walt | "I saw that." |
| Odile | "That's from the count. I count it every morning." |
| Benny | "Hey. Hey, that's ours." |
| Ro | "Hungry?" |
| Mrs. Tran | "Put it back." |
| Daniel | nothing |
| Anyone else | "I saw that." |

## What is recorded

In each reader's own record for the place, for part 8's account:

| Key | Counts |
|---|---|
| `Fed` | things given, by whom they went to |
| `TookFrom` | shares taken, by whose they were |
| `TookMore` | things taken from the box beyond what was put back |
| `SeenTaking` | times the reader was seen taking |

## How it is proved

The tests are in the Until Evening namespace.

`UntilEveningHungerTests`:

- the bar is taken over at the bay;
- food from outside does nothing, and the terminal's food feeds;
- the bar falls each day;
- it never kills;
- leaving puts the bar back, and so do dying and logging back in before leaving;
- the terminal's food is what it should be.

`UntilEveningBoxTests`:

- no box before day 4, and the machines broken open on day 4, nothing lost or made by that morning's ration;
- two readers see the same box;
- only the terminal's food goes in;
- the box is kept;
- Odile sets out the shares, the boy first, and half from day 10;
- they eat at midday;
- a reader who missed the morning has no share and is charged for the days;
- a gift to Odile;
- taking Daniel's share;
- taking more from the box, unseen and seen;
- putting back is not taking;
- what reaches the reader's hands while the box is open is not taking;
- nobody sees in the dark.

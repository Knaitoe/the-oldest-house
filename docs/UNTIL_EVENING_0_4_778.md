# Until Evening, part 8 (0.4.778)

The last of the eight parts of Until Evening (`docs/UNTIL_EVENING_PROPOSAL.md`, under "How it would be built"):

> *"The account, Witness, keepsakes, more than one reader, the content note."*

Part 7 (`docs/UNTIL_EVENING_0_4_777.md`) built day 19 and the ways out of Lowry Transfer, and recorded how each reader left. This part
finishes the story:

- the account, *"The account: Lowry Transfer"*, written from what was recorded and in the reader's hands as the coach's door opens
  on the hall;
- Until Evening as a Witness source (survival), resolved by riding out; walking the cut resolves nothing;
- the House deals the story from depth 10 until it is finished, and never after;
- a content note on the coach's door, before the bus;
- what a reader keeps: one quarter, besides the stub and the receipt, and Walt's letter. A pay phone in the manor's hall takes the
  quarter and rings four times, and a mailbox on the porch takes the letter;
- afterwards, once: the loudspeaker's chime, far off, on a rare night in a House bed;
- more than one reader: the camp speaks of a reader who walked the cut, the account names them, and the Witness line names who
  rode out together.

Layout is unchanged. Protocol 215 adds two kinds of household furniture: the pay phone and the mailbox.

## The content note

Removed in 0.4.786: the mod's own warning at its start covers it (see [PLAYTEST_FIXES_0_4_786.md](PLAYTEST_FIXES_0_4_786.md)). As built in 0.4.778:

As a reader comes aboard the coach for the first time, a note opens on the door, *"A note on the door"*, from the House:

> CONTENT NOTE
>
> Starvation and death by cold, of adults and of children. People eating their dead: it is said and never shown, and you can take
> part knowingly. A beating you can join or stand against. Nothing sexual. No killing or butchery is shown.

> One sitting of forty-five minutes to an hour, kept if you log out. Until you step down at the terminal you can leave by the
> coach's rear door. After that the ways out are the bus out and the cut.

While anyone aboard has not read it to the end, the first leg's clock stands, for everyone in the copy, and every two seconds each
reader is told why: *"The coach waits until you have read the note on the door. A hand on anything aboard, or on anyone, opens it
again."*, or to the others, *"The coach waits until everyone aboard has read the note on the door."* A reader who puts it away unread
is given it again by a hand on anything aboard, or on anyone, before they step down; the rear door still takes them home. A reader
who has read it once, on any stay, never sees it again.

## The account

At the bus out, as the coach's door opens on the hall, each reader who rode out has the account in their hands. With no room in
their inventory it is owed, and given as soon as they are out of the story, alive, and have room. A reader gets one account,
however many times the bus out handles them.

It is written from what was recorded, in this order:

- the night coach, the ticket with no destination, and the kiosk (coffee, candy, or nothing);
- a reader who never stepped down: they went back up the aisle, and that is all;
- the people off the Ashby coach they sat with;
- food: whom they fed, a share taken more than once, what they stole and from which camp, being caught stealing by another camp, the
  trades, the cards lost, and Rudd's table (*"On day {d} Rudd gave me a chair at his table in the staff room, and I ate there.
  Nobody said what it was."*) or the table refused;
- the beating (joined, stood against, watched); the calls; what they put on the fire; Walt's letter, and his leave;
- day 19: who of the six was gone by then, and how; the stand; who rode out with them;
- the plate: eaten, handed on, burned, carried out, or set down;
- a reader who went out hungry having fed each of the six at least once has a line of its own (Decision 10);
- the bus out: the board over the bay said 19; the receipt from the last stop gives its date, 11:52 PM; the dash clock said
  10:52 AM. They are set side by side and nothing is said about them;
- last, Rudd's candy bar: taken, left in his hand, or not answered.

Nothing of a body is named, and what was eaten at Rudd's table is never named.

## Witness and dealing

Until Evening is one Witness source, kind survival: *"I rode a night coach into a snowstorm and stepped down at a terminal where the
road had closed. The board counted nineteen days. My receipt was dated the night I rode in."* Riding out resolves it, `ate_at_lowry`
or `went_out_hungry`, and the Witness line adds *"I ate there."* or *"I went out hungry."* It is dealt from depth 10, never before. A
reader who walked the cut resolves nothing, keeps no account, and is dealt the story again; a new ride forgets the old one. The pool
is 98 stories (33 required, capped) and 74 literary places. There is an advancement, *Until evening*, in the survival tab. On the
great staircase Walt stands among the reader's people, and a Pell reader's journal has its twisted line for the story: *"I held the
staff door for Rudd when he came for the boy."*

## What is kept

- **The stub and the receipt** (part 7).
- **A quarter.** One of the quarters lent at the terminal becomes the reader's own at the bus out, once a stay; the rest go back.
- **Walt's letter,** if they took it and did not burn it.

New manors have a pay phone on the hall's east wall, facing into the hall, and a mailbox at the porch's front corner, by the post,
facing the street. A manor built before 0.4.778 has both fitted once, in each of its copies, into empty cells only, and only while
its hall stand stands where the builder put it.

- **The pay phone.** A quarter of the reader's own goes in. The phone rings at the other end four times, three seconds apart, heard by
  the caller alone; then *"Nobody picks up."* While it rings a hand does nothing. Without a quarter: *"A pay phone. It takes
  quarters."*
- **The mailbox.** Walt's letter goes in: *"You put the letter in the box and put the flag up."* Until the House's next day:
  *"The letter is in the box, and the flag is up."* After it: *"The box is empty, and the flag is down."* Nothing more comes of it.

## Afterwards

Once only, on a rare night (one in seven, by the day and the reader) at least three of the House's days after riding out, a reader
waking in a House bed (a home bed in their own world, or one of the manor's) hears the loudspeaker's chime, far off, at their own
position and to them alone. Nothing follows it.

## More than one reader

- When a reader walks the cut, each other reader on the roll keeps their name and the board's day, online or not.
- One of the Ashby six, living, tells each of them once: *"{name} went down the cut. Nobody's come back up it."*
- Each of their accounts says *"{name} walked down the cut on day {d}, and did not come back."*
- The Witness line names who rode out together: *"{names} rode out on the coach with me."*

## What is recorded

Kept across stays: `"Read_ContentNote"`, `"LowryEnding"`, `"WalkedCut"`, `"Completed"`, `"OutDay"` (the House day they rode out),
`"RodeWith"` (who was on the coach out with them), `"Chimed"`, and `"AccountOwed"` until the account is in their hands. The post is kept
per reader (`lowry_post`), and each level's fitting once (`lowry_fittings_0778`).

The stay's own record, forgotten on a new ride, gains: `"StandBy"`, `"Camp"` (who of the six was gone, the day and how),
`"ReceiptDay"`, `"PlateOut"`, `"Quarter"`, `"WentDown"` (name to board day) and `"ToldWent"`.

## How it is proved

`UntilEveningAccountTests`:

- the account in their hands;
- the account waits for room;
- one account only;
- an owed account waits for the living;
- the cut resolves nothing;
- the account says whom;
- the table is never named;
- fed everybody;
- the account names them;
- rode out together;
- a note before the bus;
- read once.

`UntilEveningKeepsakeTests`:

- a quarter goes home;
- one quarter only;
- the phone rings four times;
- the letter is posted;
- old manors are fitted once;
- a manor bed is a House bed;
- the chime, once.

`UntilEveningOutTests`: the camp speaks of them. `HouseStructureTests`: the hall keeps its furniture, the pay phone and the mailbox
among it. `LiteraryTests`, `WitnessTests`, `AdvancementTests`, `CoopTests`, `PellHouseTests` and
`StaircaseAccessTests` count the new source, its coda, its forged line and its figure on the stair.

# Until Evening, the bus and the first night (0.4.792)

The owner, December 7: *"On day 1, an npc from the players party should eventually prompt the player to sleep. Other NPCs should also
sleep on the benches and on the floor as visual cues for what the player should do. The players should also be able to seat themselves
on the bus. NPCs seated next to them should speak as appropriate to their personalities - some keep to themselves, some ramble on and
on and on. Add some interaction to the small vendor at the last stop before Lowry. Maybe add the creep getting thrown off the bus, from
the original story."*

The plan is `docs/design/plans/2026-12-07-until-evening-the-bus-and-the-first-night.md`. Nothing in the camp's parts changes; this
release sits between the camp's third part (0.4.791) and its fourth.

Protocol 228: two new gestures, so a client and a server must both be 0.4.792.

## What a reader sees now

### On the coach

- **A seat of their own.** A hand on an empty seat of the night coach sits the reader in it, facing up the coach. A seat one of the
  passengers sits in is theirs and refuses. Sneaking stands them up.
- **Through each change of coach.** A reader sitting when the ride moves on to the next coach (the road, the kiosk, the road again, the
  bay) is sitting in the same seat of the next one.
- **The one beside them.** Whoever sits beside a sitting reader talks to them, unasked, in their own way. Beside is the other seat of the
  pair; on the aisle with that seat empty, it is whoever sits across the aisle. The first line comes a moment after the reader sits.
  - Walt, Ro and Mrs. Tran keep to themselves: one line, and no more. Mrs. Tran has the boy beside her, so a reader is across the aisle
    from her.
  - Odile says a little: three lines, spaced out.
  - Benny talks on and on: a line every seven seconds, the first once and the rest round again, as long as the reader stays.
  - Standing up stops it; sitting down again goes on from where it was. Each reader is talked to alone, and only on the ride in.
- **Lonnie.** A new passenger rides from the start, drunk, loud and in people's way. On the road to the kiosk he sits in the back row.
  Twenty-five seconds in he gets up and comes up the aisle, and sits down by a reader sitting alone, talking at them on and on as Benny
  does, or with nobody to sit by, across the aisle from Odile, at her; after his third line she tells him to leave her alone. A little
  over a minute in he is up again, standing over Mrs. Tran and the boy, reaching for what the boy has. Mrs. Tran tells him no, he answers
  her, and Benny stands up in the aisle and tells him to sit down. A reader who speaks to the driver once Lonnie is up out of the back
  row is told he sees him, and that Lonnie is off at the next stop; before that, and at the kiosk, the driver says what he always has.
  Nothing sexual is in any of it.
- **Put off at the kiosk.** Six seconds into the stop, once the coach's door is open, the driver gets up, walks back to Lonnie and tells him
  this is his stop. Lonnie argues; the driver tells him again. The driver goes up ahead and stands aside, and Lonnie goes up the aisle
  and out of the front door to the lot. Benny sits back down. From the lot Lonnie shouts at the coach until it goes. The door does not
  shut with him aboard, and a walk held up longer than twenty seconds is simply over: he is on the lot. On the road to Lowry he is
  nowhere.

### At the kiosk

- **The clerk.** Spoken to (since [0.4.850](HATCHES_0_4_850.md) by a hand on the glass before her), the clerk says her line, as before, and a panel opens. Until the reader has bought something it offers her
  three goods, *Coffee*, *A candy bar* and *Just change for the phone*: the same sale as the rack's, rung up at the register, and she says
  what it is. The rack and the clerk sell one thing to a reader a ride between them. Always it offers three questions, *What's at
  Lowry?*, *Will the road stay open?* and *Many buses through here?*, each answered as often as asked, and *Goodbye*.

### The first night

- **The room lies down.** Every evening, from the first, each of Lowry's people sleeps as they always do. Ten lie across their own
  chair's two seats on their side, the head down on an arm: Odile, Mrs. Tran and the boy; Rudd, Gil, Walker, two of Corliss's crowd and
  two of Gannett's. Eight lie on the floor in front of their row, on their side with their knees drawn up and an arm under their head:
  Benny, Dena, Cope, Marnie, Lyle, the third of Corliss's crowd, the second of Sumner Falls's and the third of Gannett's. Nobody on the
  floor has another beside them on it. The rest sleep sitting up: Walt, Ro, Ada, and the first of Sumner Falls's and of
  Gannett's. Of the reader's camp, the failing and the dying still shiver in their chairs and do not sleep. From day 14 the fed camp's
  watch in the break room stands, as before.
- **Seen lying down.** One sitting within a step of where they sleep lies down there even while a reader watches, one a second, so
  the room beds down a body at a time. At the dawn they sit up again the same way. Anyone further from their place goes there as before,
  once nobody is looking.
- **Asleep is asleep.** Those lying across their chairs or on the floor are asleep as those dozing in their chairs are: they do not
  answer, they do not see a reader take something, and they do not say the room's lines.
- **Odile sees the readers to bed.** On the board's day 1, ten seconds into the evening, Odile gets up from across her chairs and goes to
  the nearest reader in the waiting room who is not lying down. Near them she stops, turns to them and says *"Nobody's coming for us
  tonight. Find two chairs together and lie down. Sleep while it's quiet."* Then she goes to the next, and when there is nobody left to
  tell she goes back and lies down across her chairs again. A reader she cannot reach in twenty seconds she tells from where she is.
  Each reader is told once a stay. One lying down, on watch, or outside the waiting room is let be. If the night comes while she is up,
  she is lying across her chairs in the dark. Only the first evening: after it she stays where she sleeps.

## Two new poses

| Gesture | What it is |
| --- | --- |
| `SLEEP` | Asleep on the floor in front of the row, on the side, the knees drawn up, the lower arm up under the head |
| `BUNK` | Asleep across the two seats of a chair, as the weak lie by day, the head down on the lower arm |

`ACROSS` stays the weak lying awake by day. The pose sheet (`-PlowryPoseSmoke`) draws both new ones.

## A stay saved before 0.4.792

A stay saved on the road before this version has no `Lonnie`: he is in the back row, as at the start of the road, or at the kiosk over
the boy. A stay saved in the waiting room has nobody told to sleep; on the first evening Odile goes round as above. Nothing else is
saved anew. Odile's walk is not saved: a stay let go while she is up has her lying across her chairs when it comes back, and a reader
already told stays told.

## The values

| What | Where | Value |
| --- | --- | --- |
| First line after sitting | `LowryBusTalk.FIRST_AFTER` | 30 ticks |
| Between Odile's lines | `LowryBusTalk.LITTLE_EVERY` | 400 ticks |
| Between Benny's lines | `LowryBusTalk.RAMBLE_EVERY` | 140 ticks |
| Lonnie up the aisle | `LowryLonnie.UP_AT` | 500 ticks into the road |
| Lonnie over the boy | `LowryLonnie.TO_BOY` | 1300 ticks into the road |
| The driver gets up | `LowryLonnie.DRIVER_AT` | 120 ticks into the stop, once the door is open |
| The longest walk of theirs | `LowryLonnie.LONGEST` | 400 ticks |
| Odile gets up | `LowryBedtime.TELL_AT` | 200 ticks into the evening of day 1 |
| The longest walk of hers | `LowryBedtime.LEG_LONGEST` | 400 ticks |
| How near she comes | `LowryBedtime.NEAR` | 1.8 blocks |
| Lying down seen within | `LowryPeople.SETTLE_NEAR` | 1.6 blocks |
| How high one asleep on the floor lies | `client.LiteraryRenderers.SLEEP_UP` | .32 |

## Rulings

Calls made while building, each with what it costs if wrong:

- Beside is found from the seats themselves, not from a table of who sits by whom; Mrs. Tran has the boy beside her, so her reader is
  across the aisle. None.
- The clerk still says her old lines in turn as the panel opens; the third good is "Just change for the phone". None.
- Telling the driver about Lonnie is not recorded and changes nothing; he comes for Lonnie at the stop either way. He speaks of Lonnie only
  on the road once Lonnie is up out of the back row: before that a standing reader is still asked to sit, and at the kiosk he still says
  he is waiting, as the older tests have him. None.
- Lonnie is nobody's in the waiting room: the tests that count everyone on day 2 leave him out, as they leave out the driver.
- Lonnie's paint is made after everyone else's (the painter's `LATER`), so adding him repainted none of the camp's sheets.
- Short moves in the coach (a seat to the aisle and back, Benny up and down) are set at once; only the walks along the aisle and out of
  the door are walked. A one-block step on standing up.
- Those asleep across their chairs have their own gesture, `BUNK`, not `ACROSS`: by day `ACROSS` is the weak, who are awake. One more
  gesture number.
- `SLEEP` is not in `LowryPeople.lying()`, which is the set laid on the back or face down; it lies on its side by its own turn.
- The fed camp's watch in the break room stands through the night, as `LowryStaff` has it. Three people awake there.
- Lying down and getting up are seen within 1.6 blocks, one a second; further moves wait until nobody looks. A visible step.
- Odile's walk is not saved. After a reload she may go round again for a reader she had not told yet.
- After the watch, Ro and Benny are laid down as each sleeps, not dozing in a chair.
- A reader who logs out sitting on the coach is put aboard standing when they come back, as with any seat; no test of its own.
- Two older tests, the seatmates and the coach waiting at the kiosk for a reader, put Lonnie off at their start (`LowryLonnie.stage`, a
  hook for tests): on the road his time would have Benny up over the boy, and at the kiosk the door held for him. Lonnie's own tests
  have him whole. None.
- The day's lines for the room answer nothing for anyone the table has no row for (Lonnie, who came after it), so a test that asks
  everyone's line asks his safely. None.

## How it is proved

`UntilEveningBusTests` (10 tests): a reader sits on an empty coach seat facing the front and is refused a busmate's; sitting through
every change of coach, then standing; three readers beside Walt, Odile and Benny, each talked to in their own way, Benny's going on from
where it was after standing up and sitting again; the clerk's panel, each question answered, coffee bought from her as from the rack
and her goods gone after, a second reader buying a candy bar; the driver asking the reader to sit while Lonnie is in the back row; Lonnie
up the aisle to sit by the reader alone and talking at them, then over the boy with Benny up, and the driver saying he sees him; at the kiosk the door holding for him, the driver getting up and walking
him off to the lot, the door shutting after, and Lonnie nowhere on the road to Lowry; the room lying down on days 1, 2 and 14, at least
five across their chairs and five on the floor, each floor clear; Odile coming to the reader, telling them once, and lying down again;
only the reader standing told; and nothing on day 2. `UntilEveningPeopleTests.nobodySitsInsideAnother` covers Lonnie's places,
`UntilEveningSceneTests.everyPoseIsItsOwn` the two new gestures, and `UntilEveningDaysTests.theHumDropsAndTheCampBedsDown` the room
asleep. The whole Until Evening namespace, 309 tests, passes.

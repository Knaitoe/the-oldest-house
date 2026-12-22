# Until Evening, the camp, part 5 (0.4.794)

The fifth of the ten parts of the camp (`docs/superpowers/specs/2026-12-07-until-evening-the-camp-design.md`, under "How it would be
built"):

> *"The ladder: leave asked and answered; the dead cut, cooked and eaten, by leave and then without it; a living one settled on; a
> reader eaten; the other camps' eating shown."*

The owner, December 7: *"make the cannibalism less ambiguous. it wasn't ambiguous in the core story"*, and *"make sure the player
realizes it's their responsibility to keep their 'tribe' warm and fed"*. Later the same day: *"If a group overpowers another, they could
claim their dead as food"*. The plan is `docs/superpowers/plans/2026-12-07-until-evening-the-camp-part-5.md`.

Protocol 229: new gestures (held down, holding, the slat, kneeling, cooking, cut) and three new things (raw meat, cooked meat, the box
cutter). A client and a server must both be 0.4.794.

## What a reader sees now

### Leave

- **The camp asks.** From stage 3, in the waking day, each of the six who is failing or dying is asked once, aloud, by Benny, else Ro,
  else Mrs. Tran: "If it comes to it. If you go. Can we?" Odile gives it ("If it comes to that, feed the boy with me.", while he lives).
  Mrs. Tran gives it while the boy lives ("Him first. Then me, if you have to.") and refuses once he is gone. Ro refuses ("Nobody eats
  me."). Walt says not yet; his leave is day 17's letter. Benny and the boy are never asked.
- **A reader asks.** At stage 3 or above, a hand on one of them failing, with their leave never said, offers "Ask for their leave" or
  "Say nothing". They answer a reader they think at least 0 of as they would the camp; anyone else is told "Not you. Don't you ask me
  that." Own `AskedLeave`, `LeaveGiven`, `LeaveRefused`.

### The afternoon meal

- **Who is eaten.** Once a day, 4200 ticks into it: Walt's body at any stage; at stage 3 one who gave their leave; at stage 4 anyone.
  Never the boy. One body feeds three afternoons. Only a body lying in the back room.
- **Seen.** Benny (else Ro, else Mrs. Tran while the boy lives) walks through the back room's door, kneels at the body with the box
  cutter, and cuts. Blood on the floor where it lies and where he knelt; the body lies cut after. He comes out and cooks at the camp's
  bin (set down lit for it before day 17), smoke and the fire's crackle, and goes back to his seat. Then the camp eats in their seats,
  the meat in hand. Walt will not ("Not me. Keep it away from me."). Odile eats only of one who gave their leave. Mrs. Tran eats only
  while the boy lives, to keep feeding him. Unseen, it simply happens; the night finishes one under way.
- **The argument.** At stage 4, before the first cutting of a body that never gave its leave, Odile (else Mrs. Tran) argues against it,
  and thinks the less of the one cutting. The one cutting answers and goes anyway ("Then you can starve. Nobody's making you eat."). A
  reader's hand on them as they argue objects too: own `Objected`, and the one cutting thinks the less of the reader.
- **The reader's piece.** Each reader of the camp inside is handed a piece by the one who cut it, by name: "This is Odile." Eaten in the
  stay, it fills the food bar by 8 (own `AteOf`, by whom). Set down, it is gone (own `RefusedOf`). It is lent, as everything of Lowry is.
- **Walt.** Walt is cut in the night after day 17; the plates of day 19 are his.

### Corliss's claim

- From day 14, at the morning carry, one of the six dead whom the six cannot carry between two is taken by Cope and Dena through the
  staff door ("You can't lift it between you. We'll take it.") and laid in the break room. It is theirs; the six never eat it. A reader's
  hand on Cope or Dena while they carry it is put down hard: three blows, knocked back, the food bar down 2 (own `StoodCorliss`). The
  carry goes on.

### A living one

- **Settled on.** At stage 4, once a day, 5400 ticks in, the camp settles on one of its living: the thief caught that day, else the one
  failing whom the rest think least of. Never the boy or Benny, nor Walt before day 19. The one who asks turns to them: "It has to be
  somebody. It's going to be you."
- **Given.** "Do it. I'm done." Ro (else the strongest able) holds them still on the floor until it is over. No blow.
- **Refused.** "No. No. Get away from me." Two hold them down on the floor, and the third strikes with a slat until it is over.
- **What it leaves.** The body lies where it died until the morning's carry. The boy hides his face in his arms while the blows fall,
  for any beating of the six. A stand stops it as a stand stops any of the six's beatings, and nobody else is settled on that day.
- **Day 19 without Ro.** Rudd takes the stronger of Odile and Mrs. Tran, upright, in his place ("Suit yourself. That one'll do."). With
  nobody, the readers are beaten down and Lyle goes.

### A reader eaten

- **Settled on.** At stage 4 the camp may settle on a reader instead: one caught stealing that day, one who has killed, or one the six
  think least of (below -5 a head). They all stop and look: "They have all stopped what they were doing. They are looking at you." The
  reader is asked for their leave: "Give your leave" or "Refuse". Ten seconds without an answer is a refusal.
- **Given.** One of them holds the reader still on the floor in front of their chair until it is over. **Refused,** two hold them down
  and the third strikes with a slat. Another reader may stand for them, as for one of the six.
- **Gone.** A reader who logs out or leaves before it is done is passed over, and the camp settles again that day.
- **The fourth ending.** The reader comes to in the hall with the stub of their ticket. Their account says so, and whether they said the
  camp could; their Witness says "I was eaten at Lowry Transfer." The next afternoon the camp eats of them in their seats, and each
  other reader is handed a piece with the reader's name under it. Their accounts carry it ("I ate mine." if they did).

### The other camps eat

- **Ada, day 17.** Ada dies in the afternoon and is carried to the corner behind the back rows. At 4800 ticks into the day one of the
  men of her camp kneels at her side with a knife and cuts her (blood in the corner). He cooks at their bin and goes back to his seat,
  and they eat in their seats, all but one: "I can't. I sat with her." Seen, it is played out; unseen, it happens; the night does it if
  the day did not. A reader who saw it has it in their account (own `SawAdaEaten`).
- **The night of day 17.** With a reader on watch, Cope and Dena come out of the staff door in the dark, along behind the back rows, and
  wake the three men left there: "Up. The three of you. You're coming with us." The last of them stands up to answer: "No. Not like
  this." They pull him down on the floor at the end of his row; Dena holds him by the shoulders and Cope strikes with a slat until he is
  dead. Then Dena walks the first of the other two through the staff door ("You. Walk."), and Cope the second ("Now you."). The body is
  left on the floor for the night. A hand on Cope or Dena while they are at it: "This isn't yours. Go back to your chair." A watcher who
  saw it has it in their account (own `SawCorliss`). With nobody on watch, nothing is shown, and the dawn into day 19 finds them gone.
- **Day 19, behind the staff door.** A table stands in the break room, two counters long. The man who would not go lies on it, cut, and
  Dena stands at it, her hands at her work. The grill on the counter has meat on it ("A camp grill on the counter, still warm. There is
  meat on it.").

### Also in this release

- **The pay phone is gone from the house's hall.** It was the 0.4.778 keepsake's phone. A house built before has it taken out once. The
  quarter is kept, and spent nowhere.
- **The porch dog is patted by hand.** A right click on the dog under the porch pats it; the click's half that names a point on the dog
  was being answered without the pat.
- **A new ride forgets the stay.** A reader's record of what they took, were caught at, stood for, saw, were given and ate in a stay
  (parts 4 and 5's own keys: `Joined`, `Robbed`, `CaughtDay`, `CoatGiven`, `Punished`, `SawTheft`, `Shoved`, `Stripped`, and this part's)
  was kept into their next ride. It is forgotten now, as the rest of a stay is.

## A stay saved before 0.4.794

It has asked nobody, eaten nobody and settled on nobody; nobody has been claimed. A stay saved mid-meal, mid-killing or mid-carry is done
as it comes back: the body cut, the camp fed, nobody there to be handed theirs. A reader being killed when the stay was saved is let be. A
stay saved on day 19 has the last of Gannett's crowd taken rather than killed, though he lies on the break room's table as now; one
saved before the night of day 17 has it all as above.

## The values

| What | Where | Value |
| --- | --- | --- |
| The stage leave is asked from | `LowryLeave.FROM_STAGE` | 3 |
| The least regard a reader needs to be answered | `LowryLeave.ASK_AT` | 0 |
| The meal | `LowryMeal.CUT_AT` | 4200 ticks into the day |
| The cutting; the cooking | `LowryMeal.CUT_FOR`, `COOK_FOR` | 100; 100 ticks |
| A piece fills | `LowryMeal.MEAT` | 8 |
| Afternoons a body feeds the camp | `LowryMeal.MEALS` | 3 |
| Less thought of the one cutting by the one arguing | `LowryMeal.OBJECTED` | -3 |
| Corliss's claim from | `LowryCarry.CLAIM_FROM` | day 14 |
| The stage a living one is settled on from | `LowryPick.FROM_STAGE` | 4 |
| The day's settling | `LowryPick.PICK_AT` | 5400 ticks into the day |
| Held still | `LowryBeat.HELD_FOR` | 120 ticks |
| Blows of a killing | `LowryBeat.KILL_BLOWS` | 14 |
| A reader settled on for dislike | `LowryPick.EATEN_BELOW` | below -5 a head |
| The time a reader has to answer | `LowryPick.ASK_FOR` | 200 ticks |
| Ada cut | `LowryGannett.ADA_CUT_AT` | 4800 ticks into day 17 |
| Corliss out of the staff door | `LowryGannett.UP_AT` | 60 ticks into the night of day 17 |
| Blows at the end of the back rows | `LowryGannett.BLOWS`, `BLOW_EVERY` | 10, every 15 ticks |

## Calls for part 6 and after

- The reader's body is not shown after they are eaten; the camp eats of them in their seats the next afternoon.
- Ada's afternoon and the night of day 17 are not saved under way: a stay brought back starts Ada's over (she is uncut until it is done),
  and the night's is left to the dawn.

## Rulings

Calls made while building, each with what it costs if wrong:

- The reader's asking needs no empty hand: food and a coat in hand are given first, as before. A reader holding anything else may ask.
- Walt answers "Not yet" before day 17 and is marked asked; day 17's letter still gives his leave.
- The dying may still be asked, and answer. One line from someone at the edge of death.
- Before day 17 the bins do not stand, so the one cooking sets the camp's bin down lit for it and takes it up after.
- The one cutting kneels at the feet of a body in the back room's far row, and beside the head of one along the near walls (the door is
  behind their feet).
- The eaters' meat in hand is a tag on the person; one left by a crash shows meat until the next meal clears it.
- A meal the day was owed but never began (the readers slept early) is eaten unseen as the night comes, with nothing handed to sleepers.
- A reader out of earshot of the one who cut it is told by a chat line with the speaker's name.
- Standing in Corliss's way is three blows and a shove, not held down until the dawn; the carry goes on.
- Walt is never claimed. The claim needs Cope and Dena on their feet.
- Those who kill and hold are the able of Benny, Ro and Mrs. Tran other than the one settled on; Mrs. Tran only while the boy lives.
  With nobody able, nobody is settled on.
- A stand that stops a killing still uses up the day's settling.
- The boy hides his face for any beating of the six while blows fall, not only killings.
- A reader lying across their chair since the dawn is awake, and may be settled on.
- A reader being killed, and the meal of a reader owed, are not saved: a stay brought back lets that reader be.
- The reader is killed on the floor in front of their chair; their body is not shown after.
- The afternoon after a reader is eaten, they are the meal in place of a body from the back room, and it needs someone able to cut.
- A new class (`LowryGannett`) holds Ada's afternoon and the night of day 17; `LowryMeal.adaCut` answers for it.
- The last of Gannett's crowd is killed at the end of their gap, on open floor, not in it: the gap between the back rows is a block
  wide and closed at its west end by their bin, and the other two must walk out past him.
- His body is left on the floor for the night; on day 19 it is on the table. Nobody is seen carrying it there.
- A and C are gone the moment they are through the staff door; nobody sees what happens to them.
- Day 19's table is two of the kiosk's counters, 15/16 of a block high.
- Dena stands at the table on day 19 with the cooking pose turned to it; kneeling is for the floor.
- Walker eats with Gannett's crowd if he has not walked out (he always has, by day 17).

## How it is proved

- `UntilEveningLeaveTests`, `UntilEveningMealTests`, `UntilEveningClaimTests`, `UntilEveningPickTests`, `UntilEveningEatenTests` and
  `UntilEveningTheirsTests`, with the whole `until_evening` namespace passing.
- `UntilEveningLastTests.theQuietCampIsGone` now expects the last of Gannett's crowd killed at the dawn into day 19, not taken.

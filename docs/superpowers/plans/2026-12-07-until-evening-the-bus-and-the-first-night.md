# Until Evening: the bus and the first night Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** The owner, December 7: *"On day 1, an npc from the players party should eventually prompt the player to sleep. Other NPCs
should also sleep on the benches and on the floor as visual cues for what the player should do. The players should also be able to seat
themselves on the bus. NPCs seated next to them should speak as appropriate to their personalities - some keep to themselves, some ramble
on and on and on. Add some interaction to the small vendor at the last stop before Lowry. Maybe add the creep getting thrown off the bus,
from the original story."*

**Architecture:** Coach seats join the House's sitting (`HouseSitting`), and the coach swap keeps a seated reader in the same seat of
the next coach. `LowryBusTalk` gives the reader's seatmate their own way of talking. The clerk gets a talk panel (`LowryKiosk`). A new
passenger, Lonnie, rides to the kiosk and is walked off there by the driver (`LowryLonnie`). In the evening the room lies down across
its chairs and on the floor (a new gesture, `SLEEP`), and on day 1 Odile comes to each reader still up and tells them to lie down
(`LowryBedtime`).

**Tech Stack:** Java 21, NeoForge 1.21.1, GameTest.

**Spec:** the owner's message above; `docs/UNTIL_EVENING_PROPOSAL.md` (the ride, the kiosk; "Left behind": nothing sexual is in the
vignette at all).

## Global Constraints

- Release 0.4.792; protocol 228 (one new gesture, `SLEEP`).
- Lonnie is drunk, loud and in people's space, takes what is not his, and frightens the boy. Nothing sexual. No sentence of the story;
  every line new.
- Multiplayer: every reader can sit; each reader's seatmate talks to them alone; Odile tells each reader still up in turn; Lonnie is
  walked off once for the coach.
- American spelling, plain words, never say how the reader feels. Commits as the owner's name only, no trailers.

## Review Focus

1. A reader seated when the coach swaps, in a seat a busmate takes in the next coach: they are stood up beside it, not inside the busmate.
2. A reader who logs out seated and back in: put aboard standing where they were, as before.
3. Two readers seated by Benny at once (one each side is impossible; one by him, one across): only the one beside him is talked to.
4. The kiosk's door must not shut with Lonnie still aboard, nor wait on him past the stop's limit if he is stuck.
5. Odile's walk to a reader who keeps moving: she gives up after a while and says it from where she is.

---

### Task 1: Seats on the coach

**Files:** Modify `house/HouseSitting.java` (a coach seat is a seat, 7/16 high, never where one of Lowry's people sits);
`labyrinth/UntilEvening.java` (`swap`: a seated reader sits again in the same seat of the next coach). Test: `gametest/UntilEveningBusTests.java`.

- [ ] Tests: `aReaderSitsOnTheCoach` (a hand on an empty seat of R seats them: `p.getVehicle() instanceof SeatEntity`); `notInABusmatesSeat`
  (Walt's seat refuses); `seatedThroughTheSwap` (seated on R at the end of the road: seated on K at the same seat; then on R again);
  `seatedToTheBay` (seated on B at the bay; a sneak stands them up). Watch them fail; implement; watch them pass; commit
  `"Until Evening: sitting on the coach"`.

### Task 2: The seatmate

**Files:** Create `labyrinth/LowryBusTalk.java`; modify `UntilEvening.java` (tick on the coach legs), `LowryTexts.java` (the lines),
`LowryPeople.java` (the seat beside each of the six aboard: `beside(who)`). Test: `UntilEveningBusTests`.

- **Who talks how** (`LowryBusTalk.WAY`): Walt keeps to himself (one line, then nothing); Ro keeps to himself (one line, then nothing; he
  goes on with his cards); Mrs. Tran keeps to herself (one line) and has the boy beside her; Odile talks a little (three lines, spaced);
  Benny rambles on and on (a line every `RAMBLE_EVERY=140` ticks, his whole list and round again, as long as the reader sits there).
  Lonnie, sat down by a reader, talks at them the same way.
- The first line comes `FIRST_AFTER=30` ticks after the reader sits; leaving the seat stops it; sitting again goes on from where it was.
- [ ] Tests: `bennyRambles` (seated beside Benny: at least four of his lines within `5*RAMBLE_EVERY`); `waltKeepsToHimself` (one line,
  then none for `5*RAMBLE_EVERY`); `odileTalksALittle` (three, then none); `standingUpStopsIt`. Commit `"Until Evening: seatmates"`.

### Task 3: The clerk

**Files:** Create `labyrinth/LowryKiosk.java`; modify `LowryPeople.talk` (the clerk opens the panel), `UntilEvening.kiosk` (the sale
shared), `LowryTexts`. Test: `UntilEveningBusTests`.

- The clerk's panel: until the reader has bought, *Coffee*, *A candy bar*, *Just the change*: the sale as the rack makes it, the clerk
  saying it. Always: *What's at Lowry?*, *Will the road stay open?*, *Many buses through here?*, *Goodbye*: each answered in the panel.
- [ ] Tests: `buyFromTheClerk` (coffee: one coffee, six quarters, a receipt, own `Kiosk` COFFEE; the rack refuses after);
  `askTheClerk` (each question answered with its line). Commit `"Until Evening: the clerk"`.

### Task 4: Lonnie

**Files:** Create `labyrinth/LowryLonnie.java`; modify `LowryPeople.java` (`LONNIE=25`, `CAST=26`, his skin, his spot by
`State.lonnie`), `UntilEvening.java` (`Run.lonnie`, saved `Lonnie`; the kiosk's door holds for him), `LowryTexts.java`,
`tools/paint_character_skins.py` and his painted skin. Test: `UntilEveningBusTests`.

- On the road to the kiosk: in the back row; at `UP_AT=500` ticks up the aisle, sitting by a reader who sits alone (else across from
  Odile), talking at them; at `TO_BOY=1300` standing over Mrs. Tran and the boy, reaching for what the boy holds; Benny stands.
- At the kiosk, `DRIVER_AT=120` ticks into the stop: the driver gets up, walks back, says it, and walks him up the aisle and out of the
  front door to the lot, where he stays shouting until the coach goes. The door does not shut with him aboard (and not before he is
  off, unless `KIOSK_MIN_TICKS+LEG_LONGEST` has gone, when he is set off).
- A reader who speaks to the driver while Lonnie is aboard is told it will be seen to (`DRIVER_LONNIE`); own `ToldDriver`.
- [ ] Tests: `lonnieOnTheRoad` (aboard R, and in a reader's row by `UP_AT+200`); `walkedOffAtTheKiosk` (off the coach and on the lot
  before the door shuts; on the road to Lowry he is nowhere); `toldTheDriver`. Commit `"Until Evening: the man put off the bus"`.

### Task 5: The first night

**Files:** Modify `LowryPeople.java` (`SLEEP=26`, lying gestures; evening spots), `client/LiteraryRenderers.java` (`SLEEP` drawn: on
the side on the floor, knees drawn up, an arm under the head), `client/LowryPoseProof.java`, `network/HouseNetwork.java` (228);
create `labyrinth/LowryBedtime.java`; modify `UntilEvening.java` (tick), `LowryTexts.java`. Test: `UntilEveningBusTests`,
`UntilEveningPeopleTests.nobodySitsInsideAnother` still green.

- **The room at night:** in the evening each of Lowry's people rests as they always do: across their own chair's two seats (`ACROSS`),
  on the floor in front of their row (`SLEEP`), or asleep sitting (`DOZE`); the failing and dying still shiver. Lying down is seen: one
  within a few blocks of their evening place is set there even watched.
- **Day 1:** `TELL_AT=200` ticks into the evening, Odile gets up and goes to the first reader in the waiting room who is not lying
  down, says `ODILE_SLEEP` to them, and goes on to the next; then back, and lies down across her chairs. A reader she cannot reach in
  `LEG_LONGEST` she tells from where she is. Once a reader, once a stay (own `ToldSleep`).
- [ ] Tests: `theRoomLiesDown` (evening state: at least five `ACROSS` and five `SLEEP`); `odileTellsTheReader`; `notTheReaderLyingDown`;
  `onlyDayOne`. Commit `"Until Evening: the first night"`.

### Task 6: Release 0.4.792

- [ ] `docs/UNTIL_EVENING_0_4_792.md`, README, version, design document, checklist; the quick gate and the whole Until Evening namespace;
  commit `"Until Evening: the bus and the first night (0.4.792)"` and push.

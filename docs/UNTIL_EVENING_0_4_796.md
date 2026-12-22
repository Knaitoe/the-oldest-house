# Until Evening, the camp, part 7 (0.4.796)

The seventh of the ten parts of the camp (`docs/superpowers/specs/2026-12-07-until-evening-the-camp-design.md`, under "How it would be
built"):

> *"Words."*

The owner, December 7: *"add more dialogue to each npc in the whitefall vignette. make each npc a character with its own pool of lines for
each series of days."* The plan is `docs/superpowers/plans/2026-12-07-until-evening-the-camp-part-7.md`.

No new payload; protocol 230, as in 0.4.795. A client and a server must both be 0.4.796.

## What a reader sees now

### Each of them has words of their own

- **By the stretch.** Walt, Odile, Benny, Ro, Mrs. Tran, Daniel, Rudd, Dena, Cope, Gil, Marnie, Lyle, Ada, the driver and the clerk each
  speak from pools of their own for each stretch of the stay: **arrival** (the bus in, days 1 and 2), **counting** (days 4 and 7),
  **hunger** (days 10 and 14), **the end** (days 17 and 19) and **the road out**. About fourteen hundred lines in all, every one new.
- **In turn.** Spoken to, each gives the next line of the pool, without repeats, until it is spent; then it comes round again, never
  with the line just said and never with the stretch's first line, which is said once.
- **Each reader their own.** One reader's talk with someone moves only that reader's turn through the pool.
- **The six answer the moment.** First, once for each reader, what the camp has seen that day: a death, a beating, the afternoon's meal, a
  killing; not from the one it was done to, nor to them. Then, after a general line, one for how they are (hungry, cold, weak, failing) or
  how they stand with the reader (grateful, wary, afraid); then a general line again, so neither crowds out the other.
- **The dead are not spoken of as living.** A line that names someone who can die is said only while they live, or only once they are
  dead; the last words, the thanks and the cries that name the boy, or call his mother, have others for when they are gone. Mrs. Tran
  speaks from her own pool once the boy is gone, and Gil from his if a reader stopped his beating.
- **The driver and the clerk.** "Sit down, please, while we're moving." is still the driver's first; the clerk at the kiosk speaks from
  her pool before her panel.

### The room

- **It talks more.** Each day's talk among the waiting room grows to ten lines or more, and day 19 has its own.
- **About what happened.** After a death, a beating, a meal or a killing, one of the six who is up says aloud what is said after it, once,
  after the day's lines for its dead.
- **The crowd's day 19.** The unnamed have their own five lines on the last day.

### The buses

- **The ride in.** On the road to the kiosk and on from it, the six talk among themselves aloud: an exchange of two to four lines about
  ten seconds after the coach moves off, and one every half minute after, by whoever is aboard and awake. Whoever sits beside a reader
  still talks to them as before.
- **The road out.** The living talk on the way out, the driver, Rudd and Lyle among them. An exchange with anyone in it dead is passed
  over.

### Also in this release

- The final review of part 5 (0.4.794): lying down early no longer ends a day whose killing or afternoon meal is still due, which come on
  at once; one caught and held down for stealing is still settled on; there is no killing on day 19, and a reader eaten on day 17 is handed
  round on day 19's afternoon; Odile knows a reader refused their piece; and the account writes eating as it was.

## A stay saved before 0.4.796

The camp has seen nothing yet; the room's talk after it begins with the next thing seen. The old day-line counts in a reader's record are
left alone and not read: each reader starts every pool from its first line.

## The values

| What | Where | Value |
| --- | --- | --- |
| The stretches by board day | `LowryWords.stretch` | 1, 2: arrival; 4, 7: counting; 10, 14: hunger; 17, 19: the end; the bus out: the road |
| How one of the six is | `LowryWords.state` | by `LowryCamp.state`; hungry, or cold if warmth is the lower; weak; failing |
| How they stand with a reader | `LowryWords.standing` | grateful at 4 or more; wary at -2 or less; afraid at -6 or less, or of one who killed one of them |
| The pools | `lowry_words/<who>.json` | general, hungry, cold, weak, failing, grateful, wary, afraid, death, beating, meal, killing, alone, stopped |
| The room's talk | `LowryPeople.TALK_GAP` | a line every 300 ticks |
| The coach's first exchange; between; between lines | `LowryBusTalk.EXCHANGE_FIRST`, `EXCHANGE_EVERY`, `LINE_EVERY` | 200; 600; 60 ticks |

## Rulings

Calls made while building, each with what it costs if wrong:

- The meal is seen at the eating, not when the meal is over. A meal broken off before the eating is never spoken of.
- The clerk speaks from her pool at the kiosk too, her old lines only when the stay is not running.
- The room's line after a death waits until the day's line for that death is said. Talk after a death comes one turn of the room later.
- Day 1 and day 2 are one stretch, so a reader's second line on day 2 follows their first on day 1, not a fresh day's line.
- The coach's exchanges are said aloud to anyone near enough, not to one reader; a reader who sits through two rides hears the exchanges
  go on in turn.

## How it is proved

- `UntilEveningWordsTests`: the stretches, state and standing, turns without repeats, a spent pool coming round, tags, an old stay, the
  moments alternating, the event first, each reader their own turn, every pool full, no line twice, short and plain lines, tags that are
  names, no untagged name of one who can die, the room grown, the talk after an event, the six on the bus, the living on the road out.
- The old day-line tests in `UntilEveningPeopleTests`, `UntilEveningStaffTests`, `UntilEveningTradeTests`, `UntilEveningCampTests` and
  `UntilEveningDeathTests` read the pools; the whole `until_evening` namespace passes.

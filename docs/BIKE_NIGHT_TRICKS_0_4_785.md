# Bike Night: a bike for every reader, and tricks (0.4.785)

The owner, December 6: "the player should find a bike after their night in the graveyard regardless of whether theirs was stolen or
not. If it was stolen, they find a normal bike - no special stats, but still something to take with them. If they succeeded in
keeping their bike, they keep the special variant. I'd also like to add the ability for players to do tricks on their bikes?" Asked
who counts: "yes, all readers find a bike but only successful readers keep their special bikes". Asked how the bike is found and
which tricks: "Use your own judgment for bike night." The design is `docs/superpowers/specs/2026-12-06-bike-night-found-bike-and-tricks-design.md`.

It covers:

- who finds which bike;
- the plain bike;
- the three tricks, and how they look;
- the trick key and its hint;
- Gus;
- the calls this made.

Protocol 222: the keys message a rider's game sends (`BikeKeysPayload`) carries the trick key beside jump and sprint.

## Who finds a bike

Every reader whose night reached the graveyard leaves with a bike. It is handed over once, with the account, as the kept bike is
(the keepsake `Bike`), into the reader's inventory or at their feet.

- **Rode out by the back gate on their own bike:** they keep it, perk and all, as before (`KeptBike`).
- **Walked out, or came out on someone's pegs,** including a reader whose bike the three stole in town and who was carried on: they
  find the plain bike (`FoundBike`). The account says where:
  - leaving by the park: *"In the rack by the gate there was a bike nobody had come back for. I took it."*
  - leaving by the lane: *"Against the wall by the door there was a bike nobody had come back for. I took it."*
- **Taken in the Hollow, or Out** (their bike taken by the three in town, and left on foot): they get no account, as before, but find
  the plain bike when they leave by a door, told on the action bar: *"In the rack by the gate there is a bike nobody came back for.
  You take it."* (or *"Against the wall by the door there is a bike nobody came back for. You take it."*). An Out reader's own bike
  still turns up chained in a later hall.

## The plain bike

The same keepsake item as a kept bike, `kept_bike`, with model data 6 and the name *"Bike"*. It is ridden as a kept bike is: in the
reader's own world and the manor, theirs alone, back in the hand when they get off, and not in the House's halls.

Ridden, it is one of Bike Night's bikes marked plain (`NightBike.plain()`): the Hare's frame, so its saddle and wheels sit where a
bike's do, but none of the six's numbers or perks. No pegs, no lamp, no card, no light racer's push. It is drawn in its own paint by
`tools/draw_bike_night_art.py`: a dull maroon frame, black grips, upright bars, mudguards and a kickstand.

## Tricks

Any of Bike Night's bikes does three tricks: the six, kept or not, and the plain one. Borrasca's bikes and the bikes the cast ride do
none.

A new key, **Bike trick** (R unless rebound, in the mod's key category), is held. It does nothing by itself: held while just riding,
or stopped, nothing happens. It works with the keys the ride already uses.

| Trick | How | The skill | The way to fail |
|---|---|---|---|
| **Wheelie** | on the road and moving, hold the key and push the pedals | each push pulls the front up; between pushes it sinks; a steady two pushes a second hold it about half way up; the brake brings it down | pushed too fast it passes the balance point and keeps climbing: past the top the rider goes off the back, *"It comes up and over, and you go off the back."* |
| **Stoppie** | on the road at three quarters of a steady pace or more, hold the key and the brake | the back rises as the brake takes the way off, and settles as the bike stops | from most of the way to flat out it goes too far, and the rider goes over the bars, *"It goes over, and you go with it."* |
| **No hands** | in the air off a hop or a ramp, hold the key | the hands come off over three ticks, and go back over three when it is let go | coming down with them still off throws the rider, *"It comes down too hard. You go over the bars."* |

A key already held when the bike rolls off a ledge or a step takes nobody's hands off: only a hop or a ramp's throw does, or the
key let go and taken again in the air. Letting go of the key brings either wheel down at once, with the landing's sound, and never throws the rider. A wheelie turns more
slowly than a bike on both wheels. A bike that stops comes down off its wheelie.

The rates (`RiddenBike`): a push lifts a level front wheel to `WHEELIE_POP` (.45 radians) and one already up by `WHEELIE_PULL` (.25);
below `BALANCE` (.95) it sinks each tick by `WHEEL_SINK` (.01) and `WHEEL_SETTLE` (.035) of itself; past it, it climbs by `RISE`
(.08) of how far past and at least `CREEP` (.004) a tick; past `LOOP` (1.25) the rider is off the back. The brake takes
`WHEELIE_BRAKE` (.04) a tick. A stoppie starts from `STOPPIE_FROM` (three quarters of `STEADY`), rises `STOPPIE_LIFT` (3) radians
for each block a tick of way the brake takes off, settles `STOPPIE_SETTLE` (.02) a tick, and past `OVER_FRONT` (.6) the rider goes
over. From a steady pace it stands about a fifth of the way up; from flat out it goes over in under half a second. The hands move by
`HANDS_RATE` (a third) a tick, and above `HANDS_OFF` (a half) at landing the rider is thrown.

### How tricks look

The bike noses up about its back wheel for a wheelie and down about its front for a stoppie, and its riders tip with it. With no
hands, the rider's arms go up and out. In first person the view tips up or down by half the bike's nose, scaled by the Comfort
setting, as the lean is.

### The hint

The first time a reader rides one of Bike Night's bikes and is shown no other keys, the trick key is named once, in grey: *"R with
the pedals: a wheelie · with the brake: a stoppie · in the air: no hands"*. A reader riding for the first time ever sees the other
keys first and this on their next ride.

## Gus

Once a night for each trick, if he is within 16 blocks of the reader who does it, Gus says a line and cheers:

- a wheelie held a second: *"Wheelie! My brother can do that the whole length of Main Street. He says. I've never actually seen it."*
- a stoppie brought down with the rider still on: *"You stopped on the front wheel. On purpose? Don't tell me. I'm going to say it was on purpose."*
- no hands, landed: *"No hands! In the air! That's going in the plan for next year."*

Away from the park (a kept bike at home) nobody is watching, and nothing is said.

Nothing about tricks goes in the account or the House's records.

## Calls this made

- **The plain bike is one of Bike Night's bikes marked plain,** not a seventh make: the night counts six makes (one owner each, the
  rack, the party size).
- **A taken reader's bike comes when they leave by a door,** told on the action bar, since they get no account.
- **An Out reader finds one too.** The design first gave them nothing, since their night ended in town; but in a night played alone,
  a reader whose bike the three take is always Out, and the owner's words were "If it was stolen, they find a normal bike".
- **Holding the key off a ledge does nothing.** The hands come off only in a flight the rider made, so a reader holding it through a
  wheelie or a stoppie, or just riding, is never thrown by a step down.
- **A wheelie holds a height under a steady rhythm.** Below the balance point it sinks faster the higher it is, so pedalling evenly
  keeps it up and pedalling faster puts it past the point, where it climbs on its own. A real wheelie balances more finely; this
  one asks for rhythm and for the brake or letting go when it gets away.
- **A stoppie rises by how hard the bike is stopped,** so a soft brake (the Comet's) stands it up no further, and settles longer.
- **Letting go brings the wheel down in a few ticks** (a quarter of a radian a tick), quick enough to be "at once" and still seen.
- **The hint waits for a ride that shows nothing else,** so the action bar never writes one line over the other.
- **Tricks are done by whoever pedals,** with or without someone on the pegs.

## Testing

`gametest/BikeNightTests` (namespace `the_oldest_house_bike_night`, now 126 cases):

- the found bike: a pegs reader and a foot reader each find the plain bike and the account line; a taken reader and an Out reader each
  find it once at a door, with no account; the plain bike rides with plain numbers, no pegs, no lamp and no card.
- tricks, on a straight road: a wheelie rising with a push, held by two pushes a second for three seconds, and down again with none;
  pushing every other tick goes off the back; the brake brings a wheelie down faster; a stoppie from a steady pace comes up and down
  with the rider on, and from flat out puts them over; no hands taken back in time lands, and held through the landing throws; the
  key alone does nothing, and held off a ledge a block high takes no hands off; letting go brings the wheel down within half a second; Borrasca's bike does nothing.
- each trick seen through is reported once (a wheelie held, a stoppie down, no hands landed); the trick key named on the ride after
  the other keys and not again; Gus within 16 blocks says each trick's line once, and nothing far off or kept home.

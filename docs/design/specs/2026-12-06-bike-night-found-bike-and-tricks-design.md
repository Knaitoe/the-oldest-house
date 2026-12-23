# Bike Night: a bike for every reader, and tricks (design)

December 6. The owner: "the player should find a bike after their night in the graveyard regardless of whether theirs was stolen or
not. If it was stolen, they find a normal bike - no special stats, but still something to take with them. If they succeeded in
keeping their bike, they keep the special variant. I'd also like to add the ability for players to do tricks on their bikes?" Asked
who counts, the owner: "yes, all readers find a bike but only successful readers keep their special bikes". Asked how the plain bike
is found and which tricks: "Use your own judgment for bike night." Every call below marked *(call)* is that judgment.

## Intent

Nobody leaves the night empty-handed. A reader who rode out on their own bike keeps it, perk and all, as now. Everyone else whose
night reached the graveyard takes home an ordinary bike, so losing theirs still ends with something to ride. Separately, the bikes
should be fun to ride for their own sake: a few tricks that use the same feel as the ride (the pedals are the balance), and Gus
there to see them.

Goals: every reader who reaches the graveyard leaves with a bike; the plain bike rides with no perk; three tricks with a skill to
them and a way to fail; Gus notices. Non-goals: trick scoring, combos, new art for the six bikes, tricks on cast members' bikes.
Anti-goals: the plain bike as good as a kept one; tricks that throw a reader who did not ask for one; anything in the House's halls.

## 1. The bike every reader finds

**Who** *(call)*: every reader whose night reached the graveyard.

- Rode out by the back gate on their own bike: they keep it, as now (`KeptBike`).
- Walked out, or came out on someone's pegs, including a reader whose bike the three stole in town and who was carried on: they find
  the plain bike as the night ends (`FoundBike`).
- Taken in the Hollow: they find the plain bike when they leave by a door, the same as the others, with no account (they get none
  today).
- Out (caught in town and left on foot): their night ended before the graveyard, and their own bike turns up chained in a later hall.
  They find nothing new. *(call: the owner's words were "after their night in the graveyard")* **Changed after the final review:** in
  a night played alone a reader whose bike the three take is always Out, so this left the commonest stolen bike with nothing, against
  the owner's "If it was stolen, they find a normal bike". An Out reader finds the plain bike as a taken reader does.

**How it is found** *(call)*: handed over with the account as the reader leaves, as the kept bike is, into their inventory or at
their feet (`LiteraryVignettes.reward`, once, under the same keepsake key, `Bike`). Gus's plan already says it: "there are always
some in the rack that nobody comes back for." The account says where:

- leaving by the park: *"In the rack by the gate there was a bike nobody had come back for. I took it."*
- leaving by the lane: *"Against the wall by the door there was a bike nobody had come back for. I took it."*

A taken reader, who gets no account, is told on the action bar: *"In the rack by the gate there is a bike nobody came back for. You
take it."* (or *"Against the wall by the door ..."*).

**What it is** *(call)*: the same keepsake item, `kept_bike`, with the next model data after the six (6), named *"Bike"*. It is ridden
as a kept bike is: in the reader's own world and the manor, theirs alone, back in the hand when they get off. Ridden, it is a
`NightBike` marked plain: `Stats.PLAIN` (no perk), no pegs, no lamp, no card. It has the Hare's frame geometry so its saddle and
wheels sit where a bike's do, in its own plain paint: a dull maroon frame, black grips, a kickstand, upright bars, mudguards, no
racer's drop bars. It is drawn by `tools/draw_bike_night_art.py` as a frame, a wheel, a standing model and the item.

## 2. Tricks

Three tricks on any Bike Night bike (the six, kept or not, and the plain one) *(call)*. Borrasca's bikes and the cast's bikes do none:
Borrasca is another story, and the cast's bikes are not steered by keys.

A new key, **Bike trick** (default `R`, in the mod's key category, rebindable), is sent with jump and sprint (`BikeKeysPayload`,
protocol 222). Held, it is the rider pulling on the bars or letting go of them:

| Trick | How | The skill | The way to fail |
|---|---|---|---|
| **Wheelie** | on the ground and moving, hold the key and push the pedals | each push pulls the front up; it sinks between pushes below the balance point and climbs past it; the brake brings it down | pushed past the top, the rider goes off the back: *"It comes up and over, and you go off the back."* |
| **Stoppie** | on the ground, moving at least three quarters of a steady pace, hold the key and the brake | the back rises the harder the bike is going, and settles as it slows | too much way on (most of the way from flat out) puts the rider over the bars (the existing *"It goes over, and you go with it."*) |
| **No hands** | in the air (a hop or a ramp; not a key already held when the bike rolled off a ledge), hold the key | hands come off over three ticks and go back over three when it is let go | coming down with hands still off throws the rider (the existing *"It comes down too hard. You go over the bars."*) |

Letting go of the key on the ground brings either wheel down at once, with the landing's sound: a reader can always get out of a
trick. Nothing happens on the ground from the key alone, without a push or the brake.

**How it looks**: the bike noses up about its back wheel for a wheelie and down about its front for a stoppie (the drawing already
pitches about those points), and the rider tips with it. With no hands the rider's arms go up and out. In first person the view tips
up or down with half the bike's nose, scaled by the Comfort setting, as the lean already is.

**The keys hint**: the first time a reader is on a Bike Night bike after this change, a second hint line names the trick key: *"R
with the pedals: a wheelie · with the brake: a stoppie · in the air: no hands"*.

**Gus** *(call)*: once a night for each trick, if he is within 16 blocks of the reader, he says a line and cheers:

- a wheelie held a second: *"Wheelie! My brother can do that the whole length of Main Street. He says. I've never actually seen it."*
- a stoppie: *"You stopped on the front wheel. On purpose? Don't tell me. I'm going to say it was on purpose."*
- no hands, landed: *"No hands! In the air! That's going in the plan for next year."*

Nothing about tricks goes in the account or the House's records.

## Approaches considered

- **The plain bike: a seventh make** (`NightBike.Make.PLAIN`). Rejected: the night assumes six makes (one owner each, the rack, the
  party size, the rusted bikes' looks).
- **The plain bike: a new entity class** like Borrasca's bike. Workable, but it repeats the kept bike's rules (where it may be
  ridden, back to the hand) and needs a new entity type and renderer.
- **The plain bike: a `NightBike` marked plain** (chosen): one flag, the kept bike's rules for free, the Hare's geometry, a look of its
  own.
- **Tricks on existing keys** (looking up for a wheelie, sprint for tricks). Rejected: looking up happens by accident, and sprint is the
  Rattler's card.
- **A trick key** (chosen): one new, rebindable key, held, combined with the keys the ride already uses.

## Left to the builder

The exact rates (how much a push lifts, the balance point, how fast it sinks, the stoppie's lift), tuned so a wheelie can be held
with about two pushes a second, a stoppie from a steady pace is safe and one from flat out is not, and a high hop leaves time for
no hands.

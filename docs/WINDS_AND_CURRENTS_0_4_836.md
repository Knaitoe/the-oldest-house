# Winds and currents (0.4.836)

A dozen places push whoever is in them: the wind at the rainward fence, over the yard of turbines and through the Black City's passes, the air a storm
shoves ahead of it, the river at the crossing, floors that lean, a draft in a stairwell, a hand on a street corner. Until now every such push had taken
the player's own step away.

## What was wrong

A player walks on their own machine, and the server does not know the step they are making. A push went out as their whole motion, worked out on the
server from what the server knew: so for that moment the player was moved as somebody who is not walking at all.

- With a push every tick a walk had less than half its pace left, whichever way it went, across the wind too; with one every fifth tick, three quarters.
- A jump did not leave the ground.
- In the Black City the front makes 3.2 blocks a second, "slower than a walk". A walk with the front's own air at its back made 2.8. Whoever walked was
  caught.

## How it is now

The player is sent the push alone, and their own game adds it to the step they are making (`Carry`, `CarryPayload`, `CarryClient`). What they do across
it is left to them, and so is a jump.

Against a wind it is as hard as before: nobody gets on against it better than by the strength of their next step. With it at their back a player goes
faster than they walk, and it never drives anybody at more than twice the pace at which it drives somebody who stands in it.

| Fleeing down the valley, blocks a second | before | now |
| --- | --- | --- |
| standing still | 0.9 | 0.9 |
| walking | 2.8 | 5.2 |
| running | 3.4 | 6.5 |
| the front | 3.2 | 3.2 |

In the light room the draft still pulls whoever only walks off the edge down into the net; a jump at a run carries across.

The fence's field, the leaning hall, the light room and the valley were walked, run and jumped through with real keys in a real client.

A single shove, a fall and whatever hurts are sent as before. It works in old worlds.

## For whoever writes a push

- `Carry.wind(who, push, every)` for one that comes again every so many ticks; `Carry.by(who, push)` for a single one that leaves them all they do
  themselves; the long form for one with bounds of its own.
- Never `setDeltaMovement` and `hurtMarked` for a player who may be walking. `gametest/Carried` asks of a push whether it was added to their step.
- Before a push is written, work out what it does to somebody who walks against it, across it and with it.

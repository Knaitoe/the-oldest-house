# The finale's keepsakes (0.4.816)

Each of the finale's three endings now leaves its reader something to carry out into their own world. The endings' advancements are
renamed to match: **Severance** (was "Locked out"), **Surrender** (was "The wound") and **Seen** (was "The Witness"). The Witness
account and its story pool keep their name.

| Ending | Finale phase | Keepsake | Item id |
|---|---|---|---|
| Severance: thrown out after opening the cell, the door locked for good (including walking out of the cell) | `LOCKED_OUT` | Burnt Fuse | `breaker_plug` |
| Surrender: the creature wounded, out as the House comes down | `ESCAPED` | Spool of Floorboard Twine | `red_spool` |
| Seen: the Witness ending | `WITNESSED` | Lead-Lined Mirror Fragment | `pocket_silver` |

## Rules shared by all three

- Given once ever, the first time the reader stands alive in their own world after their ending is recorded (`EndingKeepsakes.check`,
  every second). Readers who reached an ending before this version get theirs on their next visit outside.
- Marked as that reader's own. A copy in anyone else's hands does nothing.
- Works only in the reader's own world: never inside the House, nor in a neighbour's world (`HouseDimensions.ownWorld`).
- Each carries its inscription under its name.

## Severance: the Burnt Fuse

- **Deadened.** Held in either hand, or mounted on a wall within 16 blocks, the fuse cancels every vibration its keeper causes. That
  covers steps, blocks broken and placed, doors and splashes: nothing for a sculk sensor, a shrieker or a warden to feel.
- **Unnoticed.** Monsters notice the keeper at a quarter of the distance, so one that sees at 16 blocks sees at 4.
- **Mounted.** Used on the side of a block, the fuse hangs there like a small switch. A mounted fuse deadens only its own keeper. It
  gives back the same fuse, mark and all, however it comes off the wall.
- **The cost.** While deadened, everything the keeper hears goes through a low-pass filter and is quieter, as if through plaster. They
  hear nothing from monsters or animals at all (no creeper hiss, no bowstring), and no other player's sounds unless that player is right
  on top of them. Only the keeper's own client is affected.

## Surrender: the Spool of Floorboard Twine

- **Tying.** Used on a chest, a barrel, an ender chest or any other container in the reader's own world, it ties an invisible line to
  it. Tying again moves the line.
- **Reeled in.** When the reader dies anywhere in their own world with the spool on them, or with the spool left in that container,
  everything they carried (armor, off hand, the spool itself) goes into the container in the order it was carried. A double chest
  counts as one. What will not fit stays where they fell. If the container is gone, the line goes slack and they are told.
- **The finder's fee.** One thing that can wear comes back worn by a tenth of its durability more, and its name is struck through in
  red. The first time the reader opens that container afterwards, their eyes are held at a crawl's height for three seconds.
- A finale death still goes to the Mother's collection, as before. The line has nothing to carry then.

## Seen: the Lead-Lined Mirror Fragment

- **The beam.** Held up like a spyglass, it throws a beam of noon 12 blocks along the keeper's look, pulsing every fourth tick:
  - Where it rests, it is as light as day. The light goes half a second after the beam leaves.
  - Crops, saplings, stems, sweet berries, cocoa, bamboo, cane, cactus and nether wart in the beam, or beside where it ends, grow as if
    in open noon sun. Each has one chance in three per pulse to grow a stage.
  - The game's own undead caught in it catch fire, drop their target and scramble back away from it. The House's creatures are not
    touched.
- **The cost.** While looking through it the keeper casts no shadow, on anyone's screen. On the keeper's own screen, other players and
  tame animals look back at a point a yard to their left.

## Multiplayer

Everything is per reader. Each reader gets their own ending's keepsake, the fuse deadens only its own keeper (held or mounted), the line
carries only its own reader's things, and the beam grows and burns only for its own reader. The deafness and the turned heads are drawn
only on the keeper's own screen. The missing shadow is seen by everyone.

## Code and assets

- `labyrinth/EndingKeepsakes` (giving, ownership, the fuse), `RedSpool`, `PocketSilver`, `BreakerPlugBlock`, `BreakerPlugBlockEntity`,
  `BreakerPlugItem`, `EndingKeepsakeRegistry`.
- Client: `client/EndingKeepsakeClient`, `client/mixin/DeadenedChannelMixin` (the low-pass on each sound channel), and `KingShadowMixin`
  (now also hides the shadow of a reader looking through the glass).
- Network: `EndingKeepsakePayload` (deadened on or off; the crawl). The protocol version is now 233.
- Art: `tools/draw_ending_keepsakes.py` (three item icons, the mounted fuse's texture, model and blockstate; checked in CI).
- Tests: `gametest/EndingKeepsakeTests` (giving per ending; the fuse held and mounted, for its keeper only; the line on death with the
  fee and the crawl; the beam growing wheat, burning a zombie and lighting where it rests, for its reader only).

# The House's hands (0.4.824)

Two things: the House's own verbs (A), and what a story leaves in a reader's hands (B). A's first four slices are built
(the ground, furniture, drawers, noise); the new pieces and cover for the bare halls (slices 5 and 6) and more abilities
wait on the owner's calls. The full record, the findings, the design and those calls are in
`docs/superpowers/specs/2026-12-20-house-hands-design.md` (section 7).

## The House's own ground

`labyrinth/HouseGround` is the one line between the House and every story. The owner: "Each vignette is its own isolated
world. Things can bleed out, but never in". A place is the House's own when it is gray, is not one of the four story
annexes (the hotel grounds, the hotel hallway, the later attic, the speaking room), is not a copied scene, and is
carved. `at` answers for a position, `vestibule` for the strip before a door, `manor` for the manor, and `stands` for a
reader: alive, not a spectator, on own ground or in the manor, not taken by the finale. Every House-wide verb asks it
first. Tests: `gametest/HouseGroundTests` (every place by name; positions, strips and the other dimension).

## The House's own verbs, on its plain ground

`labyrinth/HouseHands` names the 42 places where the House's verbs answer (`PLAIN`: the hub, the first halls, the plain,
stone, themed and dark halls, the rest rooms and the two dust halls) and answers three questions: `plain` (the place a
position is in, inside its room and never its strip), `works` (a reader standing on own ground puts a hand on plain
ground or in the manor) and `kept` (two steps from a door, the way in from a place's entry, and the cells by a door's
spec stay clear). Loops, mazes, hazard and scripted halls, puzzles, yards and every story keep their own verbs. It also
keeps what each reader has been told, once each, for good (`tell`, `mark`).

**Furniture moves everywhere it stands on that ground** (`DomesticChairs`). The homes' hands, unchanged: a plain hand
above the seat pulls a light piece one square closer, a low crouched grip pushes it, a high crouched grip turns it, and a
crouched hand low on a table's edge puts the reader under it. A piece never goes into somebody, never out from over
somebody, never where it would cut a way through (walking is judged by what a body bumps into, so a rug is floor), and
never onto kept cells. Any table standing on its own moves. A reader told in a home is not told again. Outside the homes
nothing is saved for a rebuild: places are rebuilt only by an operator's command, and then the pieces stand where the
builder puts them. Tests: `gametest/HouseHandsTests`.

**What stands there holds something** (`HouseDrawers`). On the same ground the House's case goods open to a bare hand on
a side, at the height of the part: a chest of drawers' upper and lower drawers, a bedside table's drawer and open shelf,
a desk's drawer and kneehole, a reading desk's and a dresser's one drawer, a wardrobe's doors, and the wardrobe's top,
which a hand reaches only from something stood on. What is inside is shown to the reader whose hand opened it and to
nobody else; anyone near hears the drawer. Most drawers hold a line and nothing more. Four things may be taken, crouched,
once by each reader, into the pack and not the hand: a loose door number (the hub's chest), an empty eyeglass case (the
reading room's desk), a boot brush (the boot room's chest) and a blanket pin (the spare room's dresser), each with a
picture of its own (`tools/draw_house_finds.py`). The room keeps its copy for every other reader; what a reader took is
remembered in the world's record (`house_hands_0824`, `Taken`). The hub's pieces, the first halls' corner pieces and the
rest rooms' have their own lines; any other drawer on the plain ground is dealt from a pool of eight, never the same
twice in one place. A home keeps its own search (`DomesticSearch`), a desk is left to the hallway papers of a reader who
keeps some in it (`ExpeditionInquiry`), and every top is left to what lies on it. Tests: `gametest/HouseDrawersTests`.

**What the halls hear** (`HallWalkers.heard`, `carries`). Whoever walks a corridor hears only what is made in that
place and on that floor (three blocks up or down), and only when they cannot see who made it. A drawer yanked open and
a knock on a door of the House's own carry 10 blocks; a chair dragged carries 14 and a heavy piece 24. A drawer eased
open, crouched, is not heard, so a thing taken crouched is taken quietly; the homes' drawers keep the same rule. A
reader lying on the floor (under a table, flat where there is no room to stand, or asleep) hears each stride of
whoever walks their place come up through it, out to 32 blocks, sent to them alone (`underfoot`, `strides`); standing,
they hear only what anyone hears. Tests: `gametest/HouseNoiseTests`.

## What a story leaves in a reader's hands

`labyrinth/HouseAbilities` keeps, per reader and in the world's own data, what their hands did in a story and may do
once more in the House.

| Ability | Earned by | To be spent |
|---|---|---|
| `HELD_DOOR` | Goatman: a blow taken on their shoulder at the trailer door, on a night counted right | the fire-door hall: crouched against a shut door's far face, empty-handed, facing it, as the trailer door was held. The door's own count stands still; after 160 ticks what comes gives it up, goes back and does not come again until the hall is put back. Let go, and the door gives as for anyone, and nothing is spent. One holder at a time. Built (`FireDoors.shouldered`) |
| `HID_UNDER` | the elk carcasses: lay still under the hides and left by the service path | one hall table under which the men in the halls do not find them (proposed, not built) |

Earned by the deed as the reader's own records hold it, at the story's ending and again at every login, once ever.
Spent once, on the House's own ground only. Nothing is said when it is earned; afterwards that story's line in the
account gains a sentence. Nothing is ever asked from inside a story. Tests: `gametest/HouseAbilityTests`.

`HID_UNDER` cannot be spent anywhere yet: it needs a table in a hall.

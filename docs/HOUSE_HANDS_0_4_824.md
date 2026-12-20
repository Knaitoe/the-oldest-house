# The House's hands (0.4.824, in progress)

Two things, both unfinished: the House's own verbs (A), and what a story leaves in a reader's hands (B). The full record, the findings and the design are in
`docs/superpowers/specs/2026-12-20-house-hands-design.md`.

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

# The House's hands (0.4.824, 0.4.825)

Two things: the House's own verbs (A), and what a story leaves in a reader's hands (B). All of it is built: the ground,
furniture, drawers and noise (slices 1 to 4), the halls' own pieces (slice 5), cover for everyone (slice 6), Holloway's
standing with each reader, and both abilities, each spendable once. On the owner's answers of December 21 it also has
stuck drawers, a folded sheet in some drawers, the laundry's overalls and stool, the gap in the stacks, and no barricade
that holds for good. 0.4.825 adds the House's stores: a stub of chalk or a ball of string in some drawers and in the
stone halls' crates. On the owner's word there is no crack at dealt doors, no ability beyond the two, and no line that
knows one reader. The full record, the findings, the design and the owner's calls are in
`docs/design/specs/2026-12-20-house-hands-design.md` (section 7).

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
somebody or from under somebody standing up on it, never where it would cut a way through (walking is judged by what a body bumps into, so a rug is floor), and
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

**Stuck drawers, and a sheet in some** (December 21). About one drawer in five that is dealt from the pool sticks (a
chest's lower drawer never does), the same drawers for everyone and none in the rest rooms. A standing pull rattles it, heard as a yank is, and it stays
shut; a second hard pull by the same reader within three seconds bangs it open, heard 14 blocks off; a crouched hand
works it open quietly. About one drawer in four that is dealt from the pool holds a folded sheet of the House's writing,
a letter in a desk's or a table's drawer and household notes in a chest's or a bedside table's. Each reader finds their
own note there, bound to that drawer, read as the papers on the House's tables are read and taken the same way; once a
reader has taken it, the drawer shows them its line alone. The sheet stays open only while its reader stands by the
drawer, in the House; a reader taken elsewhere loses it, and the drawer is never looked for where they went. A drawer
written for its place keeps its own line, never sticks and holds no sheet. Tests: `gametest/HouseDrawersTests`, `gametest/HouseNoiseTests`.

**The House's stores** (0.4.825, December 21). About one drawer in eight that is dealt from the pool and holds no sheet
keeps a store, and so does every stone hall's crate not written for its place: a stub of the caches' chalk with sixteen
of its sixty-four marks left, or a ball of string, about as often as each other, the same parts for everyone and none in
the rest rooms. A crate keeps its store wherever it is dragged or shoved, as it keeps everything else in it. The store is
told after the drawer's own line, to the reader whose hand opened it, and taken crouched once by each reader, into the
pack, else the hotbar, else the empty hand that opened it; another reader at the same drawer finds their own, and once a reader has taken
it the drawer shows them its line alone. The ball of string has a picture of its own (`tools/draw_house_stores.py`):
used, it winds sixty-four steps of trail back onto the first worn trail spool in the pack, never past full, and is used
up; with no spool, or only full ones, it is kept and the reader is told why (`NavigationItems.Ball`). It winds on the
House's own ground and in the reader's own world, never in a story, where the ball is kept. Tests:
`gametest/HouseDrawersTests`.

**The camp's two sheets** (0.4.829, December 23). A reader who has finished Camp Blood and came away without the plan for its
table or its target finds them in any drawer that has nothing else to take, one after the other, under what is always in
there ([the camp's games](CAMP_GAMES_0_4_829.md)).

**What the halls hear** (`HallWalkers.heard`, `carries`). Whoever walks a corridor hears only what is made in that
place and on that floor (three blocks up or down), and only when they cannot see who made it. A drawer yanked open and
a knock on a door of the House's own carry 10 blocks; a chair dragged carries 14 and a heavy piece 24. A drawer eased
open, crouched, is not heard, so a thing taken crouched is taken quietly; the homes' drawers keep the same rule. A
reader lying on the floor (under a table, flat where there is no room to stand, or asleep) hears each stride of
whoever walks their place come up through it, out to 32 blocks, sent to them alone (`underfoot`, `strides`); standing,
they hear only what anyone hears. Tests: `gametest/HouseNoiseTests`.

## The halls' own pieces

`labyrinth/HallFurnitureBlock` and `CupboardDoorBlock`: fourteen pieces, each drawn new (`tools/draw_hall_furniture.py`,
every picture looked at before it was pushed). The hall table, the shoe bench, the umbrella stand, the coat hooks under a
hat shelf, a plain peg rail with a work coat and a scarf on it, the hall cabinet, the stone slab, the supply crate, the
pack frame, the cistern chain, the library steps, the hooded porter's chair, the loose stone (one of the hall's own
stones) and the linen cupboard's door. Coats hang under a hat shelf only where there is something to stand on to reach
it; in the bent and forked halls, the back stair and the low lintels they hang from the peg rail, pockets only.

**Where** (`labyrinth/HouseSets`): a written plan for 26 places, the same in a new world and an old one. The domestic
halls hold what a home's hall holds on the way in, the stone halls what the stone has and a cache somebody left, the
cistern its chain and the stacks their steps. Every plan is held by a test to the content design's rules (on the walked
floor, against a wall, four cells from every door, off the way in, nothing cut off). A new world gets them as each place
is built, and the place is marked done; a world from before gets them one place at a time while nobody is near, each
place once. Either way a place gets them once, so nothing a reader moved is ever put back or doubled.

**Under a hand**, the drawers' rules: shown to the hand that opened it, a high part only from something stood on, an
underside only lying under it, a yank heard down the hall and an eased hand not. Benches, crates, stands, packs and
steps move as furniture does, and a reader pressed up against one still moves it; a turn never swings a piece into
anybody, and turning one is quiet. The chain comes up a pull at a time; the loose stone stays out until a crouched hand
pushes it home. A crouched reader gets under the hall table by a hand on its apron from any side, and under the slab
from its open ends, by a hand on an end at any height or on its top from the square at an end. A part answers where it
is drawn: the umbrella stand's mouth, high or from above, and the pack's pocket, low on its flank. None of the pieces
answers a hand off the House's own ground: one copied into a story's strip, with the vestibule it stands in, is only a
picture there. Six things lie in the pieces, taken crouched, once by each reader, each with its own picture: a dented
thimble, a shoehorn, a lamp pull, a flattened piton, a stopped pedometer and a lens cap. In the themed halls the stone
crossing's dry fountain, a laundry basket's bottom (crouched) and the stacks' upper rows (from the steps) each have
their own lines, and nothing comes away.

**The laundry and the stacks** (December 21). On the laundry's fifth line, against the west wall, a pair of work
overalls hangs by its straps where a towel hung, drawn new on both faces. A hand finds a pocket at the hips from either
side, still damp, with a split clothespin in it. The bib pocket faces away from the way in: from the front a hand reaches
it from the floor; from the back it is over the line, and only a reader standing on something reaches it. Both ways find
the same tissue washed into a pellet and a coin worn blank. A hand lands on the overalls where they are drawn, as they
swing too. A copy of them off the House's own ground takes a hand and has nothing in its pockets. The laundry's stool now
waits in the bay before that line, four cells short of it, and a hand drags, pushes or turns it as the hall pieces move,
sliding as they do, so the far pocket is a stool's drag away. In the stacks one shelf west of the clearing, level with the reading table, has a gap a book left, at a hand's
height and drawn new; a hand on that face goes into it and finds more shelf. Nothing comes away from either.
Tests: `gametest/HouseSetsTests`.

## Cover

Holloway and Johnny see a reader only along the game's own ray, eye to eye, so cover is a body in the way:
- a **linen cupboard** in eight domestic halls: one reader inside, the door shut, hidden from the hall. It will not shut
  on two or on a reader in its doorway; eased shut, crouched, it is not heard, whatever the reader holds.
- a **stone niche** in eight stone halls: hidden from anyone two or more cells along the hall.
- the **porter's hood** in five halls: a reader sitting in the chair is hidden from either side.
- five **niches in the dark**, for a hand only, at real dead ends; the first holds the knotted cord. A reader who walks up
  against the wall there, facing it, is told once of a gap in it.

**Holloway** writes only what he sees. A reader he has seen holds him until warned, bad, or out of sight for 100 ticks;
then he backs out. While he waits, the crossbow is on where he lost the reader he lost last of those he is not through
with. Struck by a reader he cannot see, he writes nothing against anyone and sends no bolt their way: the crossbow comes
up, and he goes. A noise from a reader farther off than he can make out is one he comes to see about. **Johnny**,
covering or following, walks to where he last had a reader he has lost, looks about, and leaves; leaning out from a
corner, he gives up a reader who hides the same way. Holding a door, he looks to the door, not to a reader he cannot
see. Tests: `gametest/HouseCoverTests`.

**No barricade holds** (December 21). Johnny or Holloway, held two seconds against a piece that moves, puts it a cell
aside and goes on, heard as a drag is: to one side of the way he was going, else the other, else on ahead, wherever a
reader's hands could have put it (the same plain ground, never by a door, never into one of the four homes, never across
the only way through). Never a piece somebody is on, in or under, and never onto anybody. A wall holds him as before.
Tests: `gametest/HallWalkerTests`.

## Holloway's standing

`labyrinth/HollowayStanding` keeps, per reader, what Holloway holds against them: hitting or shooting him, coming close
with full hands, being first seen behind him, following him out, making a noise in his sight, refusing to show hands,
and being seen with a bad reader, against hands shown. Readers he takes in on one look are taken in alike: one at his
back as he comes in has not come up behind him. His camp's record counts too. The sum is the reader's standing:
trusted, plain, wary or hostile. The deeper the reader, the farther he sees, the wider he keeps them, the longer he wants
hands shown and the sooner he goes; from 18 doors down he holds the crossbow up at anyone who has not shown their hands,
and from 24 a hostile reader who comes too close is shot. Readers he sees within eight blocks of one another, or of
anyone near them, are one group, and a bad reader in it costs each other reader in it, once a walk. Each record is the reader's own; only that cost crosses between readers. Tests: `gametest/HollowayStandingTests`.

## What a story leaves in a reader's hands

`labyrinth/HouseAbilities` keeps, per reader and in the world's own data, what their hands did in a story and may do
once more in the House.

| Ability | Earned by | To be spent |
|---|---|---|
| `HELD_DOOR` | Goatman: a blow taken on their shoulder at the trailer door, on a night counted right | the fire-door hall: crouched against a shut door's far face, empty-handed, facing it, as the trailer door was held. The door's own count stands still; after 160 ticks what comes gives it up, goes back and does not come again until the hall is put back. Let go, and the door gives as for anyone, and nothing is spent. One holder at a time. Built (`FireDoors.shouldered`) |
| `HID_UNDER` | the elk carcasses: lay still under the hides and left by the service path | lying under a hall table on the House's own ground, the reader is not seen at all: never by Johnny, and by Holloway only if he saw them before. Spent when one of them passes within six blocks and does not find them. Up again, they are seen; under again, it is gone. Nobody else is hidden by a table. Built (`HouseHiding`) |

Earned by the deed as the reader's own records hold it, at the story's ending and again at every login, once ever.
Spent once, on the House's own ground only. Nothing is said when it is earned; afterwards that story's line in the
account gains a sentence. Nothing is ever asked from inside a story. Tests: `gametest/HouseAbilityTests`.


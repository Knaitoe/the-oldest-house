# The Repair Visit (0.4.807)

The first of the three vignettes from the owner's list of December 7 (design:
[superpowers/specs/2026-12-07-three-vignettes-design.md](superpowers/specs/2026-12-07-three-vignettes-design.md)). The reader is
expected at a row house with water coming through the kitchen ceiling. The tenant takes them for the repair person. Every repair moves
the water somewhere else, and the tenant keeps moving dinner ahead of it. The real job is under the house.

It is dealt from return depth 4. It is a Witness source of the understanding kind: pool 99, quota 33, two endings.

## The house (`RepairSite`, `RepairBlock`)

- 31 Weir Terrace: a front room with a nook under the stairs, a kitchen at the back, a yard with brick walls and a back gate. Upstairs
  are a landing, the front bedroom, a bathroom and a box room. A crawl space runs under the whole ground floor, a block and a half high.
- The house's own fittings are one block (`repair_fitting`) in thirteen kinds, each with up to four stages. They are drawn by
  `tools/draw_repair_visit.py`: the bathroom tap, the papered bedroom wall and its skirting board, the front room ceiling, standing water,
  the board at the stair head, the stopcock, the kitchen table, the low table, a dinner tray, the broom, the hall stand and the doormat.
  Chairs, the stove, the sink, the beds and the hooks are the cold room's.
- The job sheet is on the doormat inside the front door (the source). The account is on the hall stand by the door (the end).
- The house is one shared copy. After two minutes with nobody in it, it is put back as it was.

## Coming in (`RepairVisit.arrive`)

- The tenant says "Oh, thank goodness. Come in, come in.", moves a chair out of the way, and puts a tea towel in the reader's hands.
  "Sorry about the mess."
- The first reader in is the repair person. Every later reader is the helper: "Oh, and you've brought your helper."
- Talking to the tenant gets a line about the evening, the neighbors or the weather. Never the water.

## The water

The water is a chain of leaks. It spreads a step every ten seconds where it is.

| Where the water is | What spreads | The repair that moves it on | Where it goes next |
|---|---|---|---|
| Kitchen ceiling | A drip into a pan on the table, a puddle across the kitchen floor | Turn off the bathroom tap | The front bedroom wall |
| Front bedroom wall | A stain up the paper | Pull off the skirting board, wrap the split pipe in the towel | The stairs, under the carpet |
| The stairs | Wet treads: slow, squelching, and a sprint slides you down | Lift the board at the stair head, then hit the seized valve | The front room ceiling |
| Front room ceiling | The ceiling bulges lower | Poke it with anything long (the broom from the kitchen, a stick, a rod, a hoe, a shovel) | The landing ceiling, and the front room floods ankle deep |
| Landing ceiling | Water across the landing | Nothing in the house | |

- From the stairs on, the doors have swollen. The first try at a shut door only moves it in its frame ("The door sticks in its
  frame."); a second try soon after opens it. Once the water is off at the main they open first time again. Nothing starts a leak
  again once it is off, a server restart included.
- A reader with no towel while the split still wants one can ask the tenant, who finds another ("Here. There's another."), one at a
  time, three at most for each reader. Any wool or carpet wraps the split as well. The stopcock never needs a towel.
- From the front room ceiling on, the landing's plaster has come down low enough to crouch under.
- The valve is hit (left click), not turned.

## Dinner

- Dinner starts on the kitchen table. Once the kitchen puddle covers six cells, or after the first repair, the tenant carries it to the
  low table in the front room. When the water reaches the front room ceiling, it goes on a tray on the landing. When the front room
  floods, it goes on the bed in the front bedroom.
- The tenant walks it there each time, and says "Sorry about all this." to everyone near. A shut door on the way is opened. Anyone in
  the way stops them ("Sorry, can I just get past?"); if the way is still blocked after ten seconds, they go round by the yard and
  dinner is set out all the same, once. They do not stand in a reader's place; they wait beside it until it is clear.
- Every thirty seconds or so, while nothing is being carried, the tenant has a moment with their own house. They say something
  ordinary about it to whoever is on their floor within seven blocks, and straighten the cloth and the knife and fork. The napkins
  being wet come up only once there is water still coming. Dinner going cold comes up only once it has been moved. Every third
  moment is about the house itself, such as the wallpaper lifting by the door. None of it explains the water or the House, and none
  of it waits on or changes a repair.

## The endings

- **The stopcock.** Down the coal hole in the yard, along the crawl space, to the stopcock under the front step. Four stiff turns, and the
  water stops everywhere at once. Every reader in the house has the ending `turned_it_off_at_the_main`. Then, overhead, through the
  floor, water patters into a bucket: someone wringing out a towel, twice, and then once more. The standing water dries a cell a second.
- **Kept mending.** A reader who has been further in than the front room, with a repair made, who goes out of the front door with the
  water still running has `kept_mending`. Until they have opened the account it can still change: one who turns back in and is there when
  the water goes off at the main has the stopcock's ending (0.4.826).

## The account (`RepairTexts.account`)

- Whether the tenant took the reader for the repair person or the helper.
- Each repair in its order, with who made it and where the water went next.
- Who went down the coal hole and turned it off, and the towel wrung overhead as far as the reader stayed in the house to hear it
  (once, twice, or twice and once more; a reader who left at once hears none of it); or "I left by the front door with the water
  still running." The ending comes with the last turn, so leaving straight away is as good an ending as staying.
- Where dinner was last served, and that a place was laid for the reader.

## More than one reader

- The house, the water, the tenant and dinner are shared. Any reader's repair moves the water on for everyone.
- The stopcock ends it for everyone inside, and each account names who turned it.
- The tenant's moments with the house are heard by the readers near them, each counted in that reader's own record; a reader
  upstairs does not hear one said in the kitchen.
- A reader's own record holds whether they were the helper, their towel, and what their account tells.

## Wiring

Witness line, advancement (`account/repair_visit`, a bucket), the stair figure ("the tenant from Weir Terrace"), Pell's forged line,
the door bleed (water dripping into a pan, behind a door), the miniature note, the together line ("%s was in the house with me."), and
the onward door in the yard.

## Tests

`RepairVisitTests`: the wiring and depth, the house built whole, the repair person and the helper, every repair moving the water on with
dinner ahead of it and the house put back, the swollen doors, the stopcock ending it for two readers with the towel wrung, kept
mending, and the tenant's moments with the house heard on their floor and holding up nothing. Each was seen to fail with its behavior switched off. The group, cast and together sweeps have a Repair Visit case.

## Changes, December 15

- Kept mending now comes only in the front doorway itself. Coming down the stair and crossing the hall is not leaving. "Further in"
  means the kitchen, upstairs, the yard or the crawl space; the front room no longer counts.
- A reader who comes in on their own after the main was turned finds the house put back, with the water running, and is the repair
  person, not a helper. One who comes in while others are still inside has their ending at the stopcock.
- The job sheet no longer names the stopcock. The tenant says the last one they sent "went straight out the back".
- The tenant holds dinner while carrying it and stoops under the landing's low plaster. Their ways go round the kitchen table, its
  chair and the low table, and up the stair tread by tread. A way blocked for ten seconds sets dinner out all the same; there is no
  way round by the yard.
- Once the water is off, the tenant waits downstairs in the front room. A hand on dinner where it was laid last sits the reader down
  to it ("There. Eat it while it's warm."), and the account says so.
- The sink, stove, dresser, beds, hooks and bin answer a hand. The hooks hold a spare towel, from the same three as the tenant's.
- Nothing tagged as the house's (the towel, the broom) leaves with a reader, by whatever way they go, and the broom is back in its corner
  once nobody in the house has it (0.4.826).
- The crawl space has joists every other row, faint drips, and a little light by the stopcock. The back wall is two thick, so the
  kitchen and box room are papered and the yard side is brick.

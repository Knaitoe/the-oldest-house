# The household's things, and boxes in the House's yard (0.4.847)

[0.4.846](LAST_DRAWINGS_0_4_846.md) had left one family over: the household on the great staircase. Its things are drawn anew here. The rooms they stand in come next.

## Ruth, Jonah, Mara and Bell

Off the great staircase lie thirteen small scenes of one family's days: cups to dry, a table to lay on Sunday, a coat to mend, the drive home, washing to get in before the
rain. The 136 things in them had been put together from the game's own wool, planks and stone, and nearly every side of them, however narrow, had a whole picture pressed
onto it. They have pictures of their own now, sixteen pixels to a block, and so have the six socks in the washing and the sheet in the hands of whoever stands reading on
the stair.

- **The kitchens.** Three mugs, each with its own glaze and an ear one can see through, on brass hooks. A stone basin with suds, then a tide line, then clean. A geranium
  on the cracked plate. A steel kettle over small flames, with a curl of steam at the spout once it has boiled.
- **Sunday lunch.** One white cloth over the whole table, with folds and a blue hem where the table ends. A plate, a fork on its left and a knife on its right; they had lain
  the other way around. The two odd forks have wooden handles. Six bowls come through the hatch for the six places. There had been nine.
- **The bedroom and the washing.** An iron bedstead with a striped mattress, made up in a gray-blue blanket. A wicker basket that empties. A sheet that is held up at one end, sags
  between two, and lies folded, with a crooked crease in it if it was folded alone. Shirts on the line, dry or dripping.
- **The airing cupboard** is open to the room. It had had a board across its only open side, so that nobody could see the sheets in it, nor that there were more of them
  afterward.
- **By the lamp.** The blue coat with its burst sleeve: turned inside out, sewn shut by mistake, sewn, and with a brass button in the gap. A tin of buttons, a sewing box whose
  thread runs from the needle's eye to a knot once it is through.
- **The settee.** A red blanket that rises and sinks over somebody. When they wake it is thrown back, and the hollow in the pillow is there.
- **The car and the lay-by.** Seats of ribbed cloth, a belt whose buckle has a red button, a handbrake that is drawn up, a road map with a lake on it, two egg and cress sandwiches, one of them
  with its crusts cut off.
- **The last landing.** Four enamel cups, counted into a tower, four spoons and the brass one, three tins with their lids bent back, a lamp that burns low, half a candle.

Nobody is seen in any of it, as before.

What they stand on, the counters, chairs, walls and streets, is still as it was. Some things look the wrong way in there: the cabinet with the sticking drawer has its back to
the room, and Bell's window stands across the car.

## Boxes in the House's yard

The House stands in the world and in itself at once, and the yard around it is the same yard on both sides. A box somebody sets down on the grass stands on both sides too, but
what is in it stays on the side where it was put in. So the other one is empty, and it had looked like any empty box. Whoever took it up took the full one along with it: a
chest spilled what it held, and a shulker box went with everything in it.

The empty one stands now for as long as there is something in the full one. Whoever tries is told that the same one stands inside the House, or outside, and that there is
something in it. Explosions, withers and pistons leave it alone as well. Once both are empty it can be taken up from either side.

When the House had come down, the ground it stood on was cleared of everything, and boxes on that ground went too: chests spilled, and shulker boxes lost what was in them. What
was kept in the House's own yard could not be reached anymore. Now whatever is kept in such boxes is taken up first and set down again on the new grass, where it had
stood, and what was put into them on the House's side of the yard is brought out. Where a House has already come down in an older world, that yard is gone through once, the
first time the world is opened with this version, and what is still kept there is brought out.

What is kept in the House's own cupboards, or in chests that were set up within its walls, goes with the House when it comes down, as before. Only the hall drawers and the hall
stand give back what was left in them.

One smaller thing came to light with it. A second chest set down beside the first some time later, on the House's side, had shown outside as half a chest. It is one chest on
both sides now.

## Older worlds

The things are drawn anew in every world at once. The boxes are looked after in every world at once.

## How it was tested

- `SeamDoorTests#theEmptyOtherOfAFullBoxOutsideTakesNothingWithIt` and `#theEmptyOtherOfAFullBoxInsideTakesNothingWithIt`: a shulker box and a double chest on each side in turn, by
  hand, by a wither, by an explosion, by a piston, by being taken away without anybody's hand and by something else set down in its place. Both failed before the change.
- `CollapseTests#whatSomebodyKeepsOnTheLawnOutlastsTheHouse`: boxes on the lot, one above another, and beyond it, on both sides, and chests of two halves with something in one or in both, through
  the House's whole end. It failed before the change.
- The cases about the scenes on the staircase, the written sheets, the story pieces, and the House's seam, its keeping, its making, its land and its end were run whole.

No change of protocol, and the Witness pool is as it was.

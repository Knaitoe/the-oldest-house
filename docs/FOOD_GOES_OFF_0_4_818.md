# Food goes off in the House (candidate 0.4.818)

The owner, December 13: "I think that food should decay while in the players inventory, only inside of the house. This means that a
player can't stack 9000 food and stay in perpetually."

The House takes almost everything a reader carries in (the hall drawers, 0.4.255), but it lets food through, so a reader could fill
their pack with food and never need to leave. Now food carried in keeps only so long once it is inside.

## How it plays

- **Twenty minutes inside.** Food from outside the House keeps twenty minutes, one of the game's days, once it is in the House. The
  clock starts the first time it is carried inside and runs only there. Outside the House it stops and keeps what was left; back
  inside, it runs on from there. It stands still as well while its reader is logged out (0.4.830).
- **Everywhere it is carried.** In the pack, the hotbar, the offhand, the crafting grid, held on the cursor, and packed in a shulker
  box or a bundle the reader carries. Food put down inside the House, in a chest or on the floor, goes on going off at the same pace,
  and is spoiled when it is picked up if its time ran out meanwhile.
- **How far gone it is.** The tooltip says "Fresh", then "A little old", then "Starting to turn" in gold. Out of the House it adds
  "Keeps while you're out of the House." When food starts to turn, the action bar says so once ("Your bread smells like it's starting
  to turn."). When it goes off, the action bar says so ("Your bread has gone off.") with a small wet sound.
- **Spoiled food.** Food that goes off becomes Spoiled Food, named for what it was: "Spoiled Bread", "Spoiled Cooked Beef". It cannot
  be eaten, cooked, smelted or crafted, so nothing brings it back. It can go in a composter (65% a layer). It stays spoiled
  outside the House.
- **Stacking.** Clocks are rounded to ten seconds, so food picked up together stacks. Food picked up inside the House joins the same
  kind the reader already carries, if that is still fresh, takes its clock, and goes off with it.

## What it leaves alone

- **The House's own food.** Everything this mod makes (the camp's crackers and candy, the dinners, the kitchen's dishes, the frank)
  carries no clock. The scenes that hand it out already ration it: the camp's hunger, the box and the rations count on it keeping as
  long as the story says. Vanilla food a scene hands out goes off like any other.
- **Creative and spectating readers.** Their food carries no clock.
- **The doors.** Food is still let past the House's doors, and the clock is one of the House's stamps (with a weapon's identity and
  the Mother's marks), so stamped bread is not "House-made" (HouseKeeping.STAMPS).

## Multiplayer

The clock is the game's own tick count, which every dimension and every reader share, so food handed from one reader to another, or
left in a chest for someone else, goes on at the same pace. Each reader's food is looked at once a second, readers spread across the
second.

## Known limits

- The ender chest is not the reader's pack and carries no clock. Food stored there and taken out inside the House starts its clock
  then.
- Backpacks from other mods are not looked into; only vanilla's shulker boxes and bundles are.

## Code

- `house/FoodGoesOff`: the clock (`goes_off_at` while inside, `keeps_for` while out, both in the stack's custom data), the sweep, the
  spoiled item `spoiled_food` (`house/SpoiledFoodItem`, named "Spoiled %s" from `was`), the messages.
- `client/FoodGoesOffClient`: the tooltip.
- `tools/draw_spoiled_food.py` (with `--check`): the texture, model, names and the composter entry
  (`data/neoforge/data_maps/item/compostables.json`).
- Tests, `FoodGoesOffTests` in the `food` namespace: food goes off only inside the House (its clock starts, runs into a box and the
  crafting grid, leaves the House's own crackers alone, spoils sixteen loaves into Spoiled Bread that composts, stops outside and runs
  on inside); food handed over keeps its clock and fresh food joins the older; a creative reader's food is left alone.

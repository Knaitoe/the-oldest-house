# The hall drawers (0.4.255)

The owner's rule of 2 November:

> I also think the house should remove all player items 1) not provided by the house 2) not consumable 3) that aren't torches or
> lights which can be manipulated by the house. This prevents players from bringing building blocks inside and cheating some puzzle
> instances. The items could be stored for them in a cupboard or Chester drawer or something similar in the Navidson's residence.

The House now takes from each reader what they carry in from outside, and keeps it for them in a chest of drawers in the Navidsons'
front hall. Code: `house/HouseKeeping`. There is no protocol, layout, Witness or source change; the drawers are part of the manor's
hall, so they stand only in new worlds.

## What the House lets in

- **The House's own things.** Every item of this mod.
- **Things the House made.** Any item carrying custom data. In ordinary play only the House makes those: letters, originals, the
  Floorboards hatchet and the rest. Since docs/NEIGHBOURS.md R7, the House's own stamps alone (a weapon's identity and the mark of a
  copy, the Mother's marks of who carried a thing and since when) do not count, since they are written on outside things too; the
  reader's favourite weapon, the one the finale would arm them with, passes as their own.
- **Food and drink.** Anything with food on it, potions you drink, milk, honey and ominous bottles. Chorus fruit is not let in,
  because eating it moves you.
- **Lights.** Torches, soul torches, lanterns, soul lanterns and candles.

Everything else is taken: blocks, tools, weapons, armour and shields, buckets, ender pearls, wind charges, splash potions, maps,
books written outside, shulker boxes. What the House gave a reader comes back in with them, as below.

## Where a reader is

- **Outside:** in none of the House's dimensions.
- **In the manor:** the Navidsons' own rooms, past the front door but not past the impossible door at the end of the hall. Since 0.4.826
  also the doorstep and the yard as they lie inside the House, the room between rooms, and the end of a hall that has grown a step
  longer: a reader crosses each for a moment on the way in, and used to have their things put away there.
- **Beyond:** the impossible hallway and everything after it, including the outdoor scenes.

The House acts only when a reader crosses from one to another, and speaks on the action bar. It has never seen some readers before, such as a new arrival or a test
fixture placed straight inside. Those it takes to be where they stand. Creative and spectating players are left alone.

## The four lists

The House never marks or changes an item: many rooms compare originals by their exact components. Instead it keeps four lists for
each reader, saved with the world.

- **The drawer.** What it took, exactly as it was.
- **Loose.** The reader's own things taken back out of the drawer and still in the manor, in hand or set down. Since 0.4.834 what is
  packed in a box or a bundle of theirs is on it by itself too, and so is what they make there of their own things, and what they take
  out of an ender chest there.
- **Given** (0.4.834). What the House gave them that is in the manor now, in hand or set down, so that it is not taken for a like
  thing of their own. The last 256 stacks.
- **Carried out.** Things the House gave the reader (anything it would not let in from outside) that the reader carried out into the
  world. It remembers the last 256 stacks.

Two stacks count as the same thing if they match in every component except wear, so a sword used a little is still the reader's
sword. Since docs/NEIGHBOURS.md R7 the House's later stamps do not count either: the Mother's marks of who carried a thing, and a
weapon's identity unless both stacks carry one (then it must be the same). Nor, since 0.4.826, does the clock on food
(docs/FOOD_GOES_OFF_0_4_818.md), loose or packed in a box or a bundle, or that what is packed there has gone off. The House looks for
an exact match first, identity and all, and only then for the same thing stamped since.

Since 0.4.834 it looks last for **the same kind of thing, whatever was done to it**. A sword that was renamed or enchanted at an anvil
in the manor, a helmet that was dyed, a bucket that was filled at the kitchen pump, a crossbow that was loaded or a box that was packed
anew matched nothing on the list any more, and went past the hall as if the House had given it. All buckets are one kind, full or
empty. A written book and a filled map are what stands in them, a House copy is never the thing it copies, and two weapons that both
carry an identity are one only if it is the same.

What is on both lists is told apart by likeness: first everything that is exactly like one on either list, then what has only been
stamped since, then what is of the same kind, and at each step the House's before the reader's own. Boxes and bundles come before
everything else, so that what is in them is not looked for twice.

## The crossings

- **In from outside.** Everything the House would not let in goes to the drawer, unless it is on the carried-out list: those come back
  in with the reader. The House checks:
  - the inventory, armour and off hand;
  - the two-by-two crafting grid;
  - whatever is on the cursor.

  "What you carried in from outside, the House has put away in the chest of drawers in the front hall."
- **From the manor beyond.** The reader's own things taken out of the drawer (the loose list) go back to it. Anything else they carry
  past the hall was found in the House and stays with them. "Not past the hall: the House has put your own things back in the chest of
  drawers."
- **Back from beyond** (0.4.834). What the reader carries that the House would not let in is the House's, and goes on the given list.
  The weapon that went along with them stays their own.
- **Out into the world.** The reader's own things go with them and come off the loose list. What else they carry that the House would
  not let in is the House's, so it goes on the carried-out list. If anything is still in the drawer, the House says so: "Your own
  things are still in the chest of drawers in the Navidsons' front hall."

## Other ways past the hall

Until 0.4.834 these were open.

- **Made in the manor.** Whatever a reader crafts there of anything of their own is theirs, and what it was made of comes off the list.
  Made of the House's things alone it is the House's. Whatever comes out of a furnace there is theirs: nobody can tell any more what
  went into it.
- **An ender chest set up in the manor.** What a reader takes out of it came from outside, and is theirs. What they lay in it has left
  the manor, as if they had carried it out at the front door.
- **What another reader brought in and left lying there.** It goes no further in anybody else's hands either. It is put in the drawer
  of whoever carried it to the end of the hall, as a thing thrown down there and picked up always was, and comes off the first one's
  list: "Not past the hall: somebody brought that in from outside. The House has put it away in the chest of drawers by the front
  door." Carried out at the front door it does not become the House's. What the first one still has on them does not count, and of
  somebody who is not in the game the House cannot tell.

A chest or a barrel of the reader's own in the yard is no way in: what is in it never crosses the mirror (`HouseDimensionMirror`).

**Left as it is.**
- A stonecutter, a smithing table or another mod's bench set up in the manor is not watched: what comes out of it is another item than
  what went in, and passes. There is no event for it. The same goes for stone set down in the manor and mined, which gives cobblestone.
  Whoever wants blocks can have the manor's own in any case, and those are the House's.
- The House's own raw iron, smelted in the manor, counts as the reader's.
- What the House gave, put on the hall stand and taken back, counts as the reader's own.
- What lies in the manor's own chests is on no list. It passes, unless the reader has a like thing of their own about in the manor: then
  one of the two goes in the drawer. Nothing is lost by it.
- In a world from before 0.4.834 the given list is empty until the reader comes back from beyond the hall the next time.

## The drawers

A chest of drawers stands against the west wall of the front hall, two blocks in from the front door, facing the hall.

**Opening.** A hand on it opens the reader's own drawer as a chest's six rows. Each reader sees only their own things. Since 0.4.267 a
drawer of more than six rows turns in pages, and a button takes everything back to the slots it came from
(docs/DRAWER_RETRIEVAL_0_4_267.md); before that, the rest stayed out of sight until room was made.

**Taking and putting back.** Anything can be taken out. Taken out, a thing the House would not let in goes on the loose list. Put
back, it comes off. Every change is written straight back, so nothing is lost or doubled if the server stops with the drawer open.

**Closing.** The drawer closes if the reader walks away or leaves the House.

**The two pieces stay.** Since 0.4.826 nothing breaks, moves or burns the chest of drawers or the hall stand beside it, on either side of
the mirror, and either is set back where it stood if a manor has lost it. With one gone, everything in it was out of reach for good.

**Set down in the manor.** A reader's own thing tossed in the manor is followed. Picked up again in the manor, it is loose in the
picker's hands. Picked up past the hall, it goes back to its owner's drawer: "The House takes it back to the chest of drawers in the
front hall." The reader's favourite weapon is followed too (docs/NEIGHBOURS.md R7): picked up past the hall by its own reader while it
is still their favourite, it stays with them; otherwise it is like their other things.

## Tests

`HouseKeepingTests` (exploration), `theHouseKeepsWhatAReaderCarriesInFromOutsideInTheHallDrawers`:
- A reader the House has not seen is taken to be where they stand.
- In from outside:
  - bread, a torch, a candle, a lantern, a drinking potion, a House item and a House-made stick stay;
  - cobblestone, an iron sword, a water bucket, ender pearls, chorus fruit, an iron chestplate, a shield and planks in the crafting
    grid are put away, exactly and all of them.
- The drawers open as six rows:
  - the sword taken out is loose in the manor;
  - the stone taken out and put back comes off the loose list.
- Past the hall the sword goes back to the drawer.
- A plain iron pickaxe found past the hall is noted going out and comes back in, while dirt dug outside is put away.
- Saved and loaded, the lists are as they were.

Since 0.4.834, in the same class:
- `aBoxRepackedInTheManorAndWhatCameOutOfItAreStillTheReaders`: a box and a bundle emptied, packed anew, put back in the drawer by hand
  and taken out again.
- `whateverIsDoneToAThingInTheManorItIsStillItsReaders`: renamed, enchanted, dyed, filled, loaded.
- `whatTheHouseGaveIsNotTakenForTheReadersOwn`: a pickaxe, a shovel and a sword of the House's beside the reader's own, also after the
  world was saved.
- `theWeaponThatWentAlongIsStillItsReaders`, `whatAReaderMakesInTheManorOfTheirOwnThingsIsTheirs`,
  `whatAnotherReaderLeftInTheManorGoesNoFurtherEither`, `whatComesOutOfAnEnderChestInTheManorIsTheReaders`.
- `aThingIsStillThatThingWhateverHasBeenDoneToIt`: what counts as the same kind, pair by pair.

`HouseMadeTests#whatTheHouseGaveAndAReaderLetFallIsNotTakenForTheirOwn`: tossed in the manor and picked up past the hall.
`FoodGoesOffTests#whatAReaderCarriedInGoesToTheDrawersWithItsClockRunning`: what the House allows is not listed out of a box.

The live Backseat socket proof's carried diamond is now a House original (custom data), since it is carried in from outside.

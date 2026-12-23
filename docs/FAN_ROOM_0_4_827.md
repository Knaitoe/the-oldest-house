# The living room of the elk and the fan, built again (0.4.827)

The owner sent a picture of the room and asked whether nobody had seen its misplaced decor. What was in it:

- curtains hung on a wall with no window in it, a block out from the wall, and facing it
- strips of wallpaper by themselves on bare siding
- a lantern on a post against the table lamp
- one chest of drawers out in the floor, and another in the way out
- a campfire on the floorboards, with no chimney
- sheets of 64 pixels to a block on the walls, the curtains and the floor, in a room of blocks at 16

None of it was one mistake. The room was a plain shell that three passes dressed one after another, in three versions, and none of
them looked at what the others had put there. The last of them (0.4.55) made the room smaller by standing new walls inside the old
ones, and hung its curtains and its paper on those.

## What it is now

The room is built whole in one place, `ElkFanRoom`, and no general pass touches it. The story, its places and its addresses are the
same: the fan, its ladder, the tools, the repair sheet, the tape, the notebook, the hearth the blade throws a reader on to, and the
way on.

- **The hall.** Three wide and six deep, papered to the rail, with the tenant's coats and shoes on one side and a lamp on the other.
- **The room.** Seventeen by seventeen and eight high, which the ladder needs. Baseboard, paper, a picture rail, plaster and a cornice.
  Two pairs of sash windows, in the north wall and the west, each with its curtains drawn back, a rod over them and radiators under.
- **The fire.** A chimney breast in the east wall with a firebox, a grate, a tiled hearth and a mantel. The sofa is drawn up to it, and
  the blade still throws a reader that way.
- **The tenant's things.** The notebook lies on a table by the west window with a stool to either side. Their chair is against the wall
  with a lamp at its arm and a bookcase behind it. The tape recorder is on the drawers between the north window and the way out.
- **Under the fan.** The ladder stands on the carpet, and the tools lie on a table brought up beside it.
- **The way on.** A short passage in the north wall, clear of everything.

The room is dark away from the fan, the fire and the lamps. That is the story: it is lit by the fan, and the fan flickers until it is
mended.

## How it is made

- `tools/draw_elk_fan_room.py` draws the room's own paper, plaster, boards, ceiling, baseboard, rail, cornice, brick, tile and carpet,
  and its window, curtain, rod, grate, mantel, casing and wall lamp, all at sixteen pixels to a block. Its `--check` runs in the quick
  gate.
- `ElkFanRegistry` and `ElkFanBlock` hold them. The paper, the boards and the brick have several faces each, so a wall does not repeat.
- The pieces the older room used (its curtain and its wallpaper panel among them) stay in the game for worlds that have them, and are
  drawn again too: see [the textures page](TEXTURES_0_4_827.md).

A world that already has its House keeps the room it has. The mod builds new rooms only.

## What looks for this now

`BuiltPlacesTests` builds every place the way play does and holds each to plain rules. It has these new ones, for all of them:

- a piece touches something that holds it, by way of other pieces if need be
- a curtain hangs at a window or an opening
- what is made to stand against a wall has something behind it
- what has feet of its own stands on a floor and not on a table
- a fire indoors is not laid on boards or carpet
- nothing stands in a doorway

It also waits for a place's people as well as its blocks. The last pass of dressing is left out until they are there, so the check had
been looking at some rooms before they were finished, and so had the pictures taken for the review.

`SceneReviewTests#inTheFanRoomEveryLightHasAPlaceOfItsOwn` keeps two lamps from standing against each other, and
`#theFanRoomsWayOnOpensOffTheRoomItself` walks to the way on.

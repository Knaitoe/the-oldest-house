# Pictures out of scale, drawn again (0.4.827)

The owner, with a picture of the elk fan room's old wallpaper, curtain and boards: "when you come across textures like this, where the
quality is out of whack with the rest of the mod/minecraft, please revise them." That is a standing rule from here on.

A block in Minecraft shows 16 pixels to its side, and so does nearly everything in the mod. Two things break that, and both read as
wrong at a glance:

- a picture with more pixels than the face it lies on has room for (32, 64, up to 512 to a block)
- a 16-pixel picture squeezed whole onto a small part, so that its pixels come out a quarter of the size of the rest

A scan of all 7,943 pictures that models use found about 800 of the first kind. This version redraws the worst families. The rest are
listed at the end.

## The story details

The things laid about in the stories' rooms by the later passes: `tools/draw_story_details.py` draws 21 pictures and the 21 models that
show them, all but the flashlight's under their old names. They had been 64 pixels to a block.

| Picture | What it is on |
|---|---|
| hunt_fan_wallpaper, hunt_curtain, hunt_fan_diagram | the fan room's paper, curtain and repair sheet in rooms built before this version |
| hunt_recorder, hunt_tools | the tape recorder and the tools |
| hunt_family_board, hunt_child_fabric, hunt_cushion | the board of photographs, the child's bedding, the cushion |
| hunt_hide, hunt_skull, hunt_hunter_canvas | the elk's hide and skull, the hunters' canvas |
| review_chess, review_doll, review_train, review_toy_blocks | the chess game, the doll, the wooden train, the blocks |
| review_child_wall, review_diary, review_lake_map, review_notice | the child's drawings, the diaries, the lake's map, the notice |
| review_flashlight (new) | the flashlight, which had borrowed another piece's sheet |
| costume_scarecrow | the scarecrow costume |

## The painted rooms

`tools/draw_painted_rooms.py`: 21 pictures, 16 models and states.

| Picture | Before | What it is on |
|---|---|---|
| harrigan_wallpaper0490, harrigan_carpet0490 | 256 | Mr. Harrigan's study |
| model_home_materials, model_home_static | 256, 32 | the model home's cloth and wood, its television |
| leak_wallpaper | 128 | the leaf paper in the staircase's leaks |
| institute_paint, with a cracked and a peeling one | 64 | the Whale's institute |
| whale_mail_slot, mail_plaque | 64, 128 | its mail desk |
| nightclub_floor, nightclub_wall, nightclub_speaker, nightclub_exit0490, nightclub_pieces | 512, 512, 512, 384 | the club's floor, wall, speakers, exit sign, glasses and light |
| great_room_rug_authored, great_room_rug_shifted, each with an edge and a corner | 32, 16 | the rug in the House's great room |

The great room's rug had been one square with a border, laid six times, so it read as six small rugs. It is one rug now, with a field, an
edge and a corner, and it is still a carpet in every other way. An old house shows the new weave without its border until the House
changes that room.

## Rooms and pieces with new drawings of their own

- **The elk fan room:** see [its page](FAN_ROOM_0_4_827.md).
- **Bly Manor's rugs:** field, edge and corner, as in the great room (`tools/generate_thin_rooms_assets.py`).
- **Road lamps** in Left/Right and on the State Route: a lamp on an arm, in place of a cube on a post.
- **Dead Air:** the masts are lattice towers with four uprights; the dishes, their backs and the plaid couch are new.
- **Last Seen's park:** the bandstand's roof and posts, the swing frame, the see-saw, the slide, the railing and the bus stop sign.
- **Second Person's terrace:** sash windows with nets, curtains, a blind or a dark room behind them, a fanlight, four painted front doors
  with a brass letterbox, and the bus stop's flag. The house fronts had been tinted glass with the sky behind it, and iron doors.
- **Devil's Rock's two cameras:** a camcorder on a tripod and a trail camera strapped to its trunk (`tools/draw_rock_cameras.py`). Both had
  been one gray box.
- **Long tables** in the kitchens, the silo, the pantry and the room above: legs at the ends only (`tools/draw_household_furniture.py` and
  the rooms' own tools). They had stood on four legs to every block.
- **A Little Longer's stair** has a handrail that rises with it; **the Barretts' yard and hall**, **the hill farm's windbreak** (boughs with
  twigs under the leaves), **Fallow's price sign**, **Pinehook's back floodlight**, **the Pitt's ropes**, **the tension rooms' cable** and
  **the resonant pipes' sleeves** are drawn to end on something.

## How it is made

- `tools/redrawn.py` holds what every redrawing tool needs: a face of a model takes exactly the pixels it has room for, a piece of a
  sheet can be turned for a reader who stands in front of it, and `finish` writes or checks the lot.
- A redrawn picture that the 0.4.100 inventory knows gets a record in `art/inventory/redrawn/`, with its old and its new checksum and
  the owner's words. `tools/verify_character_art.py` reads every record there. The two tools that painted the story props
  (`generate_review_assets.py`, `generate_hunt_review_assets.py`) now refuse to run and name the new one, and `build_novel_assets.py`
  leaves the institute's paint alone.
- Every tool's `--check` runs in the quick gate.

## Not done here

In this order:

1. the bottles behind the roadhouse bars, the yacht's portholes and life ring, the coarse vase, the hearthrugs still laid square by square
2. the film set's three sheets (128 pixels to a block)
3. items drawn at 32 by 32, where the game's own are 16 by 16
4. the hotel's, the wards' and the other flat but too fine sets
5. small print squeezed onto small faces, where it stands out

131 pictures (441 KB) and `textures/entity/borrasca_atlas.png` (3.1 MB) are used by nothing. They are left where they are.

# Staircase leak assets

Since 0.4.827 the leaf paper is drawn at 16 pixels to a block by `tools/draw_painted_rooms.py` ([the textures](TEXTURES_0_4_827.md)). What follows is how it was first made.

The faded wallpaper was generated with a paint program, then resized with nearest-neighbour sampling to a 128×128 native block texture. The request was a seamless cream pixel-art wallpaper with small muted sage leaf sprigs and clay-red dots, a quiet worn household pattern, flat lighting, no text or objects. Source asset: `src/main/resources/assets/the_oldest_house/textures/block/leak_wallpaper.png`.

Since 0.4.847 the things themselves, with those of [the household](STAIRCASE_HOUSEHOLD_0_4_214.md), are drawn by `tools/draw_staircase_kitchen.py`, `tools/draw_staircase_linen.py`, `tools/draw_staircase_rooms.py` and `tools/draw_staircase_road_and_camp.py`, with pictures of their own ([what they show](HOUSEHOLD_THINGS_0_4_847.md)). The generator keeps the cues, the block states and the names. Since 0.4.848 [the rooms](STAIRCASE_ROOMS_0_4_848.md) have materials of their own: `tools/draw_household_house.py` (paper, floors, windows, the houses across the street), `tools/draw_household_fittings.py`, `tools/draw_household_outside.py` and `tools/draw_household_car.py`; the wallpaper described above is no longer used.

`tools/generate_staircase_leak_assets.py` authors 35 measured block meshes, seven native item meshes and five quiet original synthesized mono Vorbis cues. Cups have handles and open rims; hung cups include hooks; the drawer reveals a button tin. Laundry sits at the native bed height. Lamps and towels meet their supports. Models use Minecraft materials and the custom wallpaper; the reading proxy carries a blank sheet without the reader’s personal text. No external recordings are included.

Meshes are under `models/block/leak/` and `models/item/leak_*`; cues are under `sounds/leak/`, within the mod’s asset directory. Run the generator to reproduce geometry and audio; it preserves the generated wallpaper.

# Ten found papers

The follow-up pack is [Twelve unsent letters](../unsent_letters/README.md).

Artwork for the ten notes proposed on December 7. Based on development commit
`b7fedf8c973f7f330b98e92c15870fb3218cabf1` (`claude/awesome-euler-cbl1r2`).

![Notes 1–5](review_01.png)
![Notes 6–10](review_02.png)

Each paper has a 256×256 transparent reading sheet and a 16×16 world texture.
The readable words are drawn from the project's packaged bitmap handwriting atlases;
the printed forms use its existing glyph definitions. Small paper textures reuse
`draw_horror_art.listing` and `log_page`. No external fonts or source images are needed.
Review sheets are nearest-neighbor enlargements of the actual assets, with captions
outside the paper. The lettering, paper colors, and positions are sourced in `notes.json`.

| File stem | Paper | Intended location |
| --- | --- | --- |
| `blue_dish` | Family message on a school menu's reverse | Domestic kitchen bleed |
| `return_visit` | Contractor service record | Repair Visit kitchen |
| `four_buckets` | Shopping list with a crossed-out entry and two hands | Repair Visit cupboard |
| `green_chair` | Collection request with a small chair sketch | Night Collection porch |
| `undelivered_table` | Delivery exception slip | Parcel cage |
| `good_timber` | Worker's message and joist sketch | Soft Landing maintenance cupboard |
| `dear_mum` | Unfinished folded letter | Early rest room |
| `grandads_glove` | Child's directions and glove drawing | Other Platform bench |
| `holding_the_door` | Torn notebook page | Deep doorway |
| `left_here` | Shared inventory in several hands | Later quiet room |

Texture paths, beneath `assets/the_oldest_house/`:

- `textures/gui/found_notes/<stem>.png`
- `textures/block/found_notes/<stem>.png`

## Reproduce and verify

```sh
python3 tools/draw_found_notes.py --preview
python3 tools/draw_found_notes.py --check --preview
```

Both commands need Pillow, as the existing drawing tools do. Run from any directory.
The checker compares decoded image pixels, dimensions, and modes, and the drawing
routine asserts supported glyphs and text bounds. Existing assets are read only.

This branch supplies artwork and editable text/layout data. It does not add the
proposed rooms, register new blocks/items, or alter the existing correspondence
catalogue. Placement and the choice of reading screen remain for later integration.
The high-resolution sheets have baked lettering; keep `notes.json` as the editable
source, and use live text when connecting them to an accessible reading screen.

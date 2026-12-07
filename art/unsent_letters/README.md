# Twelve unsent letters

Companion to [the ten found papers](../found_notes/README.md). Twelve melancholy
letters, each with a 256×256 transparent reading sheet and a 16×16 world texture.

![Letters 1–4](review_01.png)
![Letters 5–8](review_02.png)
![Letters 9–12](review_03.png)

| File stem | Paper |
| --- | --- |
| `coat_outside` | Folded letter with an unaddressed envelope |
| `visiting_hour` | Unsent-letter therapy exercise |
| `your_jacket` | Hotel stationery |
| `new_room` | Child's exercise-book page |
| `little_key` | Letter with a faint key imprint |
| `six_portions` | Gratitude worksheet with its heading crossed out |
| `seventeen` | Unsent birthday card with a rabbit |
| `another_photo` | Writing on a photograph's reverse |
| `nice_afternoon` | Small bordered letter addressed "For you" |
| `two_sandwiches` | Coat letter with a folded receipt |
| `ask_once_more` | Therapy letter headed "What I needed from you" |
| `saturday_at_seven` | Folded letter left open |

`letters.json` preserves the twelve proposed texts as the editable layout source.
The generator imports the previous pack's font reader and text wrapper. Handwriting
comes from the project's packaged bitmap atlases; print comes from its existing
glyph definitions. Small textures use the existing `draw_horror_art.listing` paper.
Paper details are drawn directly in native pixels. No external image or typeface
is used. Review sheets enlarge the real assets with nearest-neighbor sampling.

Paths below `assets/the_oldest_house/`:

- `textures/gui/unsent_letters/<stem>.png`
- `textures/block/unsent_letters/<stem>.png`

```sh
python3 tools/draw_unsent_letters.py --preview
python3 tools/draw_unsent_letters.py --check --preview
```

Pillow is required, as for the existing tools. Checks compare image pixels, dimensions,
and modes; drawing checks supported glyphs and text bounds. This is an art pack for
later integration, with no block/item registration or changes to note selection.
The reading sheets have baked lettering; use live text from `letters.json` when
connecting the artwork to an accessible reading screen.

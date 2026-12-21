#!/usr/bin/env python3
"""The House's stores (labyrinth/HouseDrawers.java, Store): what a reader may find tucked into a drawer or a stone hall's crate
besides its own contents. A stub of chalk is the House's own chalk, worn down, and needs no picture of its own; the ball of string
does: a ball of plain cotton string, wound in two crossing bands, with its loose end free. It is not the knotted cord's coil, the
blue thread on its card, the red twine's spool or the trail spool, and nothing of vanilla's.

The picture is drawn from a grid, one character a pixel: 'o' the outline, 'L' the lit string, 'b' the string, 'm' its half-shade,
's' its shade, 'w' the line between two turns of string on the lit side and 'W' on the shaded side, and '.' is clear. Run with
python3 from the repository root (--check compares instead of writing). Writes textures/item/ball_of_string.png and its item model,
and checks that the name is in the language file. No other file is touched.
"""
import json
import sys
from pathlib import Path
from PIL import Image

ROOT = Path('src/main/resources/assets/the_oldest_house')
NS = 'the_oldest_house:'
NAME = 'ball_of_string'
TEXT = 'Ball of String'

COLORS = {
    'o': '#4a4134',
    'L': '#fbf8ef',
    'b': '#e7e0cc',
    'm': '#d3cab3',
    's': '#a2967d',
    'w': '#b3a88e',
    'W': '#8e826a',
}

# Lit from the upper left. The turns run aslant across the upper half and level across the lower, the way a ball is wound in bands;
# the loose end comes away from the lower right and curls.
ROWS = [
    '......ooo.......',
    '....oobwboo.....',
    '...owLwLwbwo....',
    '..oLwLwLwbwmo...',
    '.oLwLwLLwbwwWo..',
    '.owLLwLwbbbmso..',
    '.owLwLwwwwwWWo..',
    '.obwbbwbbmmmso..',
    '.owwbwwbwwWWWo..',
    '.owbwbmmmmssso..',
    '..oWwwWmWWWWo...',
    '...ossssssssmo..',
    '....ooWsWoooobo.',
    '......ooo...omo.',
    '.............obo',
    '..............o.',
]


def rgba(h):
    h = h.lstrip('#')
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (255,)


def icon():
    assert len(ROWS) == 16 and all(len(r) == 16 for r in ROWS), [len(r) for r in ROWS]
    image = Image.new('RGBA', (16, 16))
    for y, row in enumerate(ROWS):
        for x, ch in enumerate(row):
            if ch != '.':
                image.putpixel((x, y), rgba(COLORS[ch]))
    return image


def outputs():
    return {
        ROOT / f'textures/item/{NAME}.png': icon(),
        ROOT / f'models/item/{NAME}.json': json.dumps({'parent': 'minecraft:item/generated', 'textures': {'layer0': NS + 'item/' + NAME}}, indent=2) + '\n',
    }


def main():
    check = '--check' in sys.argv
    bad = []
    for path, value in outputs().items():
        if isinstance(value, str):
            if check:
                if not path.exists() or path.read_text() != value:
                    bad.append(path)
            else:
                path.parent.mkdir(parents=True, exist_ok=True)
                path.write_text(value)
        else:
            if check:
                if not path.exists() or list(Image.open(path).convert('RGBA').getdata()) != list(value.getdata()):
                    bad.append(path)
            else:
                path.parent.mkdir(parents=True, exist_ok=True)
                value.save(path)
    lang = json.loads((ROOT / 'lang/en_us.json').read_text())
    if lang.get('item.the_oldest_house.' + NAME) != TEXT:
        bad.append(f'lang: item.the_oldest_house.{NAME} should be {TEXT!r}')
    if bad:
        print('\n'.join(map(str, bad)))
        sys.exit(1)


if __name__ == '__main__':
    main()

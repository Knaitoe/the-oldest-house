#!/usr/bin/env python3
"""The things a reader may take out of a drawer on the House's plain ground (labyrinth/HouseDrawers.java), 16x16, in vanilla's
item style: the hub's loose door number, the reading room's empty eyeglass case, the boot room's brush and the spare room's
blanket pin. Each is its own picture; none is a vanilla item or another of the mod's things renamed.

A shape is drawn from a grid, one character a pixel: '#' is the body, shaded light along its top and left edges and dark along
its bottom and right, any other letter is a fixed color from the icon's palette, and '.' is clear. Where an icon asks for it, a
dark outline is drawn round the whole shape. Run with python3 from the repository root (--check compares instead of writing).
Writes textures/item/<id>.png and its item model, and checks that the names are in the language file. No other file is touched.
"""
import json
import sys
from pathlib import Path
from PIL import Image

ROOT = Path('src/main/resources/assets/the_oldest_house')
NS = 'the_oldest_house:'

NAMES = {
    'found_door_number': 'Loose Door Number',
    'found_eyeglass_case': 'Empty Eyeglass Case',
    'found_boot_brush': 'Boot Brush',
    'found_blanket_pin': 'Blanket Pin',
}


def rgba(h):
    h = h.lstrip('#')
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (255,)


# Each: (body base, body light, body dark, outline or None, palette for the other letters, rows)
ART = {
    # A brass numeral off a door, a six worn at its tail until it might be a nought; a screw through the tail and one through the loop.
    'found_door_number': ('#c39a46', '#e7cd86', '#8f6b2c', '#3a2c17', {'w': '#d9cfb2', 'W': '#b8ab8a', 's': '#8a8781', 'S': '#3b3936'}, [
        '................',
        '.......wsSW.....',
        '.......wSs#.....',
        '.....##.........',
        '.....##.........',
        '...##...........',
        '...##...........',
        '...########.....',
        '...########.....',
        '...##......##...',
        '...##......##...',
        '...##......##...',
        '...##......##...',
        '.....###sS#.....',
        '.....###Ss#.....',
        '................',
    ]),
    # A hard spectacle case lying corner to corner, shut but not quite: the hinge at its far end has gone soft, so the lid rides up
    # at the near end and a line of worn felt shows along the seam, widest where it was opened most.
    'found_eyeglass_case': ('#3c4a60', '#5b6b84', '#232c3a', '#12161d', {'l': '#a8646a', 'L': '#5e3238', 'h': '#c3c8cf', 'H': '#737a84'}, [
        '................',
        '................',
        '..........###...',
        '.........####...',
        '........###h#...',
        '.......###H##...',
        '......###l##....',
        '.....###l##.....',
        '....###l##......',
        '...###l##.......',
        '..##Ll##........',
        '..#Ll##.........',
        '..#l##..........',
        '................',
        '................',
        '................',
    ]),
    # A boot brush on its side: a wooden back with the grain showing, and the bristles worn to a slope by a hand that leaned one
    # way, their tips black with old polish.
    'found_boot_brush': ('#8a5a32', '#b27c48', '#5c3b1f', '#24170c', {'n': '#6b4426', 'k': '#b39566', 'K': '#86704d', 't': '#3a3029'}, [
        '................',
        '................',
        '................',
        '................',
        '................',
        '..############..',
        '.##nnnnnn######.',
        '.#######nnnnn##.',
        '.##############.',
        '.kKkKkKkKkKkKtt.',
        '.kKkKkKkKkKtt...',
        '.kKkKkKkttt.....',
        '.kKkKttt........',
        '.tttt...........',
        '................',
        '................',
    ]),
    # A long blanket pin, the spring coiled at its foot and a brass guard at its head; the pin has been bent once and pressed
    # straight again, and the kink shows.
    'found_blanket_pin': (None, None, None, None, {'m': '#e3e6ea', 'M': '#8b929b', 'r': '#b5bcc5', 'h': '#c9a14d', 'H': '#8a6a2a', 'y': '#ecd28a'}, [
        '................',
        '................',
        '............yh..',
        '...........yhhH.',
        '..........mhhH..',
        '.........mM.rH..',
        '........mM.rM...',
        '.......mM.rM....',
        '......mmM.rM....',
        '.....mM..rM.....',
        '....mM..rM......',
        '...rmrrrM.......',
        '...r.Mr.........',
        '...rrrM.........',
        '................',
        '................',
    ]),
}


def icon(base, light, dark, outline, palette, rows):
    assert len(rows) == 16 and all(len(r) == 16 for r in rows), [len(r) for r in rows]
    body = {(x, y) for y, row in enumerate(rows) for x, ch in enumerate(row) if ch != '.'}
    image = Image.new('RGBA', (16, 16))
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch == '.':
                if outline and any((x + dx, y + dy) in body for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                    image.putpixel((x, y), rgba(outline))
                continue
            if ch == '#':
                if (x - 1, y) not in body or (x, y - 1) not in body:
                    color = light
                elif (x + 1, y) not in body or (x, y + 1) not in body:
                    color = dark
                else:
                    color = base
            else:
                color = palette[ch]
            image.putpixel((x, y), rgba(color))
    return image


def outputs():
    out = {}
    for name, (base, light, dark, outline, palette, rows) in ART.items():
        out[ROOT / f'textures/item/{name}.png'] = icon(base, light, dark, outline, palette, rows)
        out[ROOT / f'models/item/{name}.json'] = json.dumps({'parent': 'minecraft:item/generated', 'textures': {'layer0': NS + 'item/' + name}}, indent=2) + '\n'
    return out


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
    for name, text in NAMES.items():
        if lang.get('item.the_oldest_house.' + name) != text:
            bad.append(f'lang: item.the_oldest_house.{name} should be {text!r}')
    if bad:
        print('\n'.join(map(str, bad)))
        sys.exit(1)


if __name__ == '__main__':
    main()

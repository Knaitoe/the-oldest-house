#!/usr/bin/env python3
"""The finale's three keepsakes (labyrinth/EndingKeepsakes.java, docs/ENDING_KEEPSAKES_0_4_816.md), 16x16, in vanilla's item style:
the burnt fuse (Severance), the spool of floorboard twine (Surrender) and the lead-lined mirror fragment (Seen); and the fuse mounted
on a wall, a block.

Each icon is drawn pixel by pixel from a grid below, one character a pixel, with its own small palette; '.' is clear.
Run with python3 from the repository root (--check compares instead of writing). Writes textures/item/<id>.png and its item model,
textures/block/breaker_plug.png, and the mounted fuse's block model and blockstate. No other file is touched.
"""
import json
import sys
from pathlib import Path
from PIL import Image

ROOT = Path('src/main/resources/assets/the_oldest_house')


def rgba(h):
    h = h.lstrip('#')
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + ((int(h[6:8], 16),) if len(h) == 8 else (255,))


ART = {
    # The burnt fuse: an old ceramic plug fuse, glaze crazed, its brass contacts gone green, scorched at one end.
    'item/breaker_plug': ({'o': '#2b2622', 'c': '#d9d2c0', 'C': '#b9b09a', 'k': '#8f866f', 'g': '#5f8f78', 'G': '#3f6b58', 'b': '#a8874a', 's': '#3a3028', 'S': '#5a4a3a'}, [
        '................',
        '................',
        '.......oo.......',
        '......oggo......',
        '.....oGggGo.....',
        '.....obbbbo.....',
        '....occcccCo....',
        '....occkccCo....',
        '....occcckCo....',
        '....ocCccccCo....'[:16],
        '....occcckCo....',
        '....oSsSsSSo....',
        '.....osSsSo.....',
        '......oSSo......',
        '.......oo.......',
        '................']),
    # The spool of floorboard twine: a turned wooden spool wound thick with red cord greasy with chalk, a loose end.
    'item/red_spool': ({'o': '#2a1c14', 'w': '#9a7348', 'W': '#c09464', 'r': '#a3272a', 'R': '#c8423e', 'd': '#6e171b', 'p': '#e3d8d0'}, [
        '................',
        '................',
        '....oooooooo....',
        '...oWWWWWWWWo...',
        '....oooooooo....',
        '....orRrRrRo....',
        '....oRrdrRro....',
        '....orRrRpRo....',
        '....oRrRrRdo....',
        '....odrRrRro....',
        '....orRprRro.r..',
        '....oooooooo.r..',
        '...owwwwwwwwor..',
        '....oooooooo..r.',
        '..............r.',
        '................']),
    # The lead-lined mirror fragment: a sliver of antique glass, its silvering foxed, bound along one edge in dull lead.
    'item/pocket_silver': ({'o': '#24272b', 'l': '#5b6168', 'L': '#7d848c', 'm': '#c9d3d8', 'M': '#eef4f6', 'f': '#9aa49c', 'h': '#ffffff'}, [
        '................',
        '..........oo....',
        '.........oMlo...',
        '........omMLo...',
        '.......ommhlo...',
        '......ommMmLo...',
        '.....omMmfmlo...',
        '....ommMmmmLo...',
        '...omfmmMmmlo...',
        '...ommmmmMmLo...',
        '..ommMmfmmmlo...',
        '..omhmmmmMLo....',
        '..omMmmmmmlo....',
        '..oLlLlLlLo.....',
        '...oooooooo.....',
        '................']),
    # The mounted fuse's texture: glaze on the faces, the green contact and the scorch for the cap.
    'block/breaker_plug': ({'c': '#d9d2c0', 'C': '#c4bba6', 'k': '#9a917a', 'g': '#5f8f78', 'G': '#3f6b58', 's': '#3a3028', 'b': '#a8874a'}, [
        'ccCccCcccCccCccc',
        'cCcckcCccccCckcc',
        'ccCccccCckccCccC',
        'CccCcccccCcccccc',
        'ccccCckccccCcckc',
        'cCcccccCcccccCcc',
        'ccckcCcccCckcccC',
        'CcccccccCcccccCc',
        'ggGgGgggbbbbbbbb',
        'gGgggGgGbbbbbbbb',
        'ggGggggGbbbbbbbb',
        'GggGgGggbbbbbbbb',
        'sssSsssssSsssSss'.replace('S', 's'),
        'ssssssssssssssss',
        'ssssssssssssssss',
        'ssssssssssssssss']),
}

ITEMS = ['breaker_plug', 'red_spool', 'pocket_silver']



def cut(u, v, lo, hi, names):
    """The faces of a box from one place of the picture (u, v), each as large there as it is: a pixel to a unit."""
    x, y, z = (hi[i] - lo[i] for i in range(3))
    size = {'north': (x, y), 'south': (x, y), 'east': (z, y), 'west': (z, y), 'up': (x, z), 'down': (x, z)}
    return {'from': lo, 'to': hi, 'faces': {f: {'uv': [u, v, u + size[f][0], v + size[f][1]], 'texture': '#all'} for f in names}}


BLOCK_MODEL = {
    'parent': 'minecraft:block/block',
    'textures': {'particle': 'the_oldest_house:block/breaker_plug', 'all': 'the_oldest_house:block/breaker_plug'},
    'elements': [
        # The ceramic plate against the wall (the wall is to the south of a north-facing fuse).
        cut(0, 0, [5, 4, 15], [11, 12, 16], ('north', 'south', 'east', 'west', 'up', 'down')),
        # The plug body standing off it.
        cut(1, 1, [6, 5, 13], [10, 11, 15], ('north', 'east', 'west', 'up', 'down')),
        # The green contact at the top and the scorched cap.
        cut(0, 8, [7, 11, 13.5], [9, 12, 14.5], ('north', 'east', 'west', 'up', 'south')),
        cut(0, 12, [6.5, 6, 12], [9.5, 10, 13], ('north', 'east', 'west', 'up', 'down')),
    ],
}
BLOCKSTATE = {'variants': {f'facing={f}': ({'model': 'the_oldest_house:block/breaker_plug', 'y': y} if y else {'model': 'the_oldest_house:block/breaker_plug'})
                           for f, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270))}}


def image(palette, rows):
    assert len(rows) == 16 and all(len(r) == 16 for r in rows), [len(r) for r in rows]
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch != '.':
                img.putpixel((x, y), rgba(palette[ch]))
    return img


def outputs():
    out = {}
    for name, (palette, rows) in ART.items():
        out[ROOT / f'textures/{name}.png'] = image(palette, rows)
    for item in ITEMS:
        out[ROOT / f'models/item/{item}.json'] = json.dumps({'parent': 'minecraft:item/generated', 'textures': {'layer0': f'the_oldest_house:item/{item}'}}, indent=2) + '\n'
    out[ROOT / 'models/block/breaker_plug.json'] = json.dumps(BLOCK_MODEL, indent=2) + '\n'
    out[ROOT / 'blockstates/breaker_plug.json'] = json.dumps(BLOCKSTATE, indent=2) + '\n'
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
    if bad:
        print('\n'.join(map(str, bad)))
        sys.exit(1)


if __name__ == '__main__':
    main()

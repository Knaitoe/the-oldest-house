"""Floors, walls and ceilings as they lie side by side: two faults that no single block shows (0.4.840).

A tile is drawn once and laid a hundred times. Seventeen floors and ceilings had their joints along one or two of their four edges only and
were laid in two or four turns, so that some borders got no joint and others a double one; and rugs, dust and cupboards had one flat
shade a block, because a tool had turned the smooth light off for them, and lay there like a checkerboard. This looks at every block
state that lays one block in several turns, and at every model in the pack:

    turned    a tile laid in turns must have its joints on the same edges in each of them. Turning a block about its upright axis
              turns only its top and its bottom, so only those are looked at.
    light     what covers a floor from edge to edge and what fills its cell must take the smooth light (tools/flicker.py, lit).

    python3 tools/verify_laid_tiles.py            what there is to say about every tile
    python3 tools/verify_laid_tiles.py --check    the same, and fails if anything is wrong
"""
import json
import sys
from pathlib import Path

import flicker
from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / 'src/main/resources/assets/the_oldest_house'
MINE = 'the_oldest_house:'
# The edges of a picture in the order in which a quarter turn carries one to the next.
EDGES = ('top', 'right', 'bottom', 'left')
# An edge carries a joint when nearly all of it is one dark (or one pale) line: that much darker or paler than the middle of the picture, and that much
# of its length. Grain, gravel and grass come to about half of either; a picture with holes in it (rubble) is no tile.
DEEP, LONG = 9, .85
# The game's own shapes for a whole block, and which of their pictures lie on the top and on the bottom.
SHAPES = {'cube_all': ('all', 'all'), 'cube_mirrored_all': ('all', 'all'), 'cube_bottom_top': ('top', 'bottom'), 'cube_column': ('end', 'end'), 'cube_top': ('top', 'side'),
          'cube': ('up', 'down')}


def light(p):
    return .299 * p[0] + .587 * p[1] + .114 * p[2]


def joints(image):
    """The edges of a square picture along which a joint runs."""
    n = image.width
    at = [[light(image.getpixel((x, y))) for x in range(n)] for y in range(n)]
    middle = sorted(v for row in at for v in row)[n * n // 2]
    lines = {'top': at[0], 'bottom': at[-1], 'left': [row[0] for row in at], 'right': [row[-1] for row in at]}
    out = set()
    for edge, line in lines.items():
        for way in (1, -1):
            if sum(1 for v in line if way * (middle - v) >= DEEP) >= LONG * n:
                out.add(edge)
    return out


def turned(edges, turn):
    return {EDGES[(EDGES.index(e) + turn // 90) % 4] for e in edges}


def model(name, kept={}):
    if name not in kept:
        p = ASSETS / 'models' / f"{name.removeprefix(MINE)}.json"
        kept[name] = json.loads(p.read_text(encoding='utf-8')) if name.startswith(MINE) and p.exists() else None
    return kept[name]


def picture(name, textures):
    while name.startswith('#'):
        name = textures.get(name[1:], '')
    p = ASSETS / 'textures' / f'{name.removeprefix(MINE)}.png'
    if not name.startswith(MINE) or not p.exists():
        return None
    im = Image.open(p).convert('RGBA')
    im = im.crop((0, 0, im.width, im.width)) if im.height >= im.width else None
    return im if im and im.getextrema()[3][0] == 255 else None


def level(name):
    """The pictures that lie flat on a block from edge to edge, by the side they lie on: {'up': image, 'down': image}."""
    textures, parts, shape = {}, None, None
    while name:
        m = model(name)
        if m is None:
            shape = SHAPES.get(name.removeprefix('minecraft:').removeprefix('block/'))
            break
        textures = {**m.get('textures', {}), **textures}
        if parts is None:
            parts = m.get('elements')
        name = m.get('parent')
    if parts is None:
        return {} if shape is None else {k: im for k, t in zip(('up', 'down'), shape) if (im := picture('#' + t, textures))}
    if not flicker.tiled({**(m or {}), 'elements': parts}):
        return {}
    out = {}
    for e in parts:
        for k in ('up', 'down'):
            f = e.get('faces', {}).get(k)
            if f and not f.get('rotation') and f.get('uv', [0, 0, 16, 16]) == [0, 0, 16, 16] and any(w == k for w, _ in flicker.spans([e])) and (im := picture(f['texture'], textures)):
                out[k] = im
    return out


def laid():
    """Every tile that is laid in more than one turn: (block and variant, side, model, its turns, the edges with a joint)."""
    for path in sorted((ASSETS / 'blockstates').glob('*.json')):
        for key, ways in json.loads(path.read_text(encoding='utf-8')).get('variants', {}).items():
            if not isinstance(ways, list) or len(ways) < 2 or any(w.get('x') for w in ways):
                continue
            turns = {}
            for w in ways:
                turns.setdefault(w['model'], set()).add(w.get('y', 0))
            for name, ys in turns.items():
                for side, im in level(name).items() if len(ys) > 1 else ():
                    yield path.stem + (f'[{key}]' if key else ''), side, name.split('/')[-1], sorted(ys), joints(im)


def main():
    wrong, tiles = [], 0
    for block, side, name, turns, edges in laid():
        tiles += 1
        if len({tuple(sorted(turned(edges, t))) for t in turns}) > 1:
            wrong.append(f'{block}, the {"top" if side == "up" else "bottom"} of {name}: joints along {" and ".join(sorted(edges))}, and laid in turns of {turns}')
    models = 0
    for path in sorted((ASSETS / 'models').rglob('*.json')):
        m = json.loads(path.read_text(encoding='utf-8'))
        if isinstance(m.get('elements'), list) and m['elements']:
            models += 1
            if flicker.lit(m) is not m:
                wrong.append(f'{path.relative_to(ASSETS / "models").with_suffix("")}: laid in fields and lit in one flat shade a block')
    for w in wrong:
        print(w)
    print(f'{tiles} tiles laid in turns and {models} models looked at: {len(wrong) or "nothing"} wrong.')
    if '--check' in sys.argv and wrong:
        sys.exit(1)


if __name__ == '__main__':
    main()

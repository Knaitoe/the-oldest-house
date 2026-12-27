#!/usr/bin/env python3
"""0.4.846: two things that had been squares of the game's wool and were never rugs (docs/LAST_DRAWINGS_0_4_846.md).

The leaves that lie under the tree in Second Person's street in the autumn, and the paint on the road and the parking lot of The Second Waitress's diner. A
leaf lies flat on the pavement with the pavement showing between; three drawings, each laid in all four turns. A painted line is six pixels wide down the
middle of its block, on the diner's own asphalt (tools/draw_uncanny_environments.py), worn along its edges.
"""
import random

from PIL import Image

import redrawn
from redrawn import A, NS, mix
from draw_cold_room_art import rgb, shade

LEAVES = ('#8a5a2b', '#a8702f', '#6f4522', '#b98a3c', '#7d3f22', '#94622e', '#5f3d20')
# A leaf as it is seen from above: b its blade, v the vein down the middle, s the stem. Each is laid any way round.
SHAPES = ('.b..|bvb.|bvb.|.s..', '.bb.|bvb.|bvb.|.s..', 'b.b|bvb|.v.|.s.', '.b.|bvb|.v.|.s.', 'bb.|bvb|.bv|..s')


def turned(rows, k):
    for _ in range(k):
        rows = [''.join(r[i] for r in reversed(rows)) for i in range(len(rows[0]))]
    return rows


def leaves(seed, many):
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0)); rnd = random.Random(f'leaves {seed}'); taken = set(); laid = 0
    for _ in range(600):
        rows = turned(rnd.choice(SHAPES).split('|'), rnd.randrange(4)); x, y = rnd.randrange(17 - len(rows[0])), rnd.randrange(17 - len(rows))
        spots = {(x + dx, y + dy): c for dy, r in enumerate(rows) for dx, c in enumerate(r) if c != '.'}
        if laid == many or taken & {(px + dx, py + dy) for px, py in spots for dx, dy in ((0, 0), (1, 0), (-1, 0), (0, 1), (0, -1))}:
            continue
        color = rnd.choice(LEAVES); light = rnd.choice((-5, 0, 6))
        for at, c in spots.items():
            im.putpixel(at, shade(color, light + {'b': rnd.choice((-3, 0, 3)), 'v': -20, 's': -42}[c]))
        taken |= set(spots); laid += 1
    return im


def line(paint, seed):
    im = Image.open(A / 'textures/block/uncanny/asphalt.png').convert('RGBA'); rnd = random.Random(f'line {seed}')
    for y in range(16):
        for x in range(5, 11):
            under = im.getpixel((x, y))
            if rnd.random() < (.14 if x in (5, 10) else .015):
                continue
            im.putpixel((x, y), shade(mix(paint, under, rnd.choice((.08, .12, .2)) + (.12 if x in (5, 10) else 0)), rnd.randint(-4, 4)))
    return im


PAINT = {'white': '#c6c8c0', 'yellow': '#c79d35'}


def pictures():
    out = {f'block/ground_marks/leaves_{i}': leaves(i, many) for i, many in enumerate((8, 6, 9))}
    for color, paint in PAINT.items():
        for i in range(2):
            out[f'block/ground_marks/line_{color}_{i}'] = line(paint, f'{color} {i}')
    return out


def data():
    out = {}; turns = (0, 90, 180, 270)
    for i in range(3):
        out[f'models/block/ground_marks/leaves_{i}.json'] = {'parent': 'minecraft:block/block', 'render_type': 'minecraft:cutout',
            'textures': {'particle': f'{NS}block/ground_marks/leaves_{i}', 'leaves': f'{NS}block/ground_marks/leaves_{i}'},
            'elements': [{'from': [0, .25, 0], 'to': [16, .25, 16], 'faces': {'up': {'uv': [0, 0, 16, 16], 'texture': '#leaves'}}}]}
    out['blockstates/sp_leaves.json'] = {'variants': {'': [{'model': f'{NS}block/ground_marks/leaves_{i}', **({'y': y} if y else {})} for i in range(3) for y in turns]}}
    for color in PAINT:
        for i in range(2):
            out[f'models/block/ground_marks/line_{color}_{i}.json'] = {'parent': 'minecraft:block/cube_top',
                'textures': {'top': f'{NS}block/ground_marks/line_{color}_{i}', 'side': f'{NS}block/uncanny/asphalt'}}
        out[f'blockstates/uncanny_asphalt_{color}.json'] = {'variants': {'': [{'model': f'{NS}block/ground_marks/line_{color}_{i}', **({'y': y} if y else {})} for i in range(2) for y in (0, 180)]}}
    return out


if __name__ == '__main__':
    redrawn.finish(__doc__, 'ground_marks', pictures(), data(), 'leaves on the pavement and paint on the road', record=False)

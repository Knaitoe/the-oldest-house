#!/usr/bin/env python3
"""0.4.841: the rugs let into the floors, woven (docs/HALLS_0_4_841.md).

They had been the game's plain wool with a strip of darker wool along the edge: in a parlor, a flat field of bright red. Each tone is one rug
now, drawn whole and cut into its nine pieces, so that the bands of its border and the pattern of its field run on from block to block: a wine
red one with a border of flowers, a brown one in stripes, and two plain ones, gray and slate, with a pair of lines round them.

0.4.845: the slate one lies in Usher's studio too, over the vault, and there it has that house's black boards beneath it.

0.4.850: the rug of the manor's study, in either of its colorings, lies in the boards under the armchair and the barrel that stand on it. Its
pictures are drawn by tools/draw_manor_rugs.py.

0.4.855 (docs/LAID_THE_RIGHT_WAY_0_4_855.md): each of them lies any of the four ways. The brown one's ends are woven otherwise than its sides.
"""
import random

from PIL import Image

import redrawn
from redrawn import NS, mix, tone
from draw_cold_room_art import shade
from draw_manor_rugs import SIDES

TONES = ('gray', 'brown', 'red', 'slate')
# The picture of a rug three blocks by three: which column and row of it each piece is.
RIMS = {'north_west': (0, 0), 'north': (1, 0), 'north_east': (2, 0), 'west': (0, 1), 'center': (1, 1), 'east': (2, 1),
        'south_west': (0, 2), 'south': (1, 2), 'south_east': (2, 2)}
SIZE = 48
BOARDS = 'minecraft:block/spruce_planks'
# What a tone looks like, and what is under it.
LAID = {**{name: (name, BOARDS) for name in TONES}, 'studio': ('slate', f'{NS}block/usher/floor')}
STUDY = ('study_authored', 'study_shifted')
# A flower of the red rug's border, eight pixels from the next: its heart, its petals, the leaves between two.
FLOWER = ('...l....',
          '..p.p..l',
          '.p.h.p..',
          '..p.p..l',
          '...l....')


WAYS = ('north', 'east', 'south', 'west')


def come_to(part, quarters):
    """Where a piece of a rug is once the whole rug has been turned by so many quarters."""
    if part == 'center':
        return part
    sides = {WAYS[(WAYS.index(side) + quarters) % 4] for side in part.split('_')}
    return '_'.join(side for side in ('north', 'south', 'east', 'west') if side in sides)


def rim(x, y):
    """How far from the nearest edge, and how far along that edge."""
    a, b = min(x, SIZE - 1 - x), min(y, SIZE - 1 - y)
    return (a, y) if a < b else (b, x)


def lattice(x, y):
    """The lines of a net of diamonds, sixteen pixels across, and the knots in the middle of each."""
    u, v = abs(x % 16 - 7.5), abs(y % 16 - 7.5)
    return 'line' if u + v == 8 else 'knot' if u + v in (1, 15) else None


def red(x, y):
    d, along = rim(x, y); field, dark, gold = '#74302f', '#4a2126', '#a9834f'
    if d == 0:
        return '#2d171a'
    if d in (1, 9):
        return mix(dark, field, .4)
    if d in (2, 8):
        return gold
    if d < 8:
        return {'.': dark, 'h': '#c6a467', 'p': '#96503f', 'l': '#5f6143'}[FLOWER[d - 3][along % 8]]
    return {'line': '#642829', 'knot': '#8e5a41', None: field}[lattice(x, y)]


def brown(x, y):
    # Woven in stripes across, as such rugs are, with a dark edge all the way round.
    if rim(x, y)[0] == 0:
        return '#33241a'
    row = y if y < 16 else SIZE - 1 - y if y >= 32 else None
    if row is None or row > 12:
        # The field: two browns in rows of four, the same from block to block.
        return '#74563b' if y % 8 < 4 else '#6d5037'
    if row in (1, 2, 11, 12):
        return '#4c3425'
    if row in (3, 10):
        return '#b4925f'
    # A zigzag between the two light lines.
    peak = abs(x % 8 - 3.5) + .5
    return '#a5764a' if row in (3 + peak, 4 + peak) else '#5d402c'


def plain(x, y, field, line, edge):
    d, _ = rim(x, y)
    return edge if d == 0 else line if d in (3, 4, 7) else field


DRAWN = {'red': red, 'brown': brown,
         'gray': lambda x, y: plain(x, y, '#8b8781', '#6b6865', '#4b4a4b'),
         'slate': lambda x, y: plain(x, y, '#4b5460', '#69747f', '#262b32')}


def rug(name):
    """The whole rug, its weave a shade up and down from thread to thread."""
    rnd = random.Random('rug ' + name); im = Image.new('RGBA', (SIZE, SIZE)); weave = [[rnd.randint(-2, 2) for _ in range(16)] for _ in range(16)]
    for y in range(SIZE):
        for x in range(SIZE):
            im.putpixel((x, y), shade(tone(DRAWN[name](x, y), 0), weave[y % 16][x % 16] + (2 if (x + y) % 2 else -2)))
    return im


def pictures():
    out = {}
    for name in TONES:
        whole = rug(name)
        for part, (column, row) in RIMS.items():
            out[f'block/rug_floor/{name}_{part}'] = whole.crop((column * 16, row * 16, column * 16 + 16, row * 16 + 16))
    return out


def data():
    out = {}
    for name, (rug_of, boards) in LAID.items():
        for part in RIMS:
            out[f'models/block/rug_{name}_{part}.json'] = {'parent': 'minecraft:block/cube_bottom_top', 'textures': {
                'top': f'{NS}block/rug_floor/{rug_of}_{part}', 'side': boards, 'bottom': boards}}
    for name in STUDY:
        for part, sides in SIDES.items():
            out[f'models/block/rug_{name}_{part}.json'] = {'parent': f'{NS}block/woven_rug/floor_{sides}', 'textures': {
                'rug': f"{NS}block/{name.replace('study', 'study_rug')}", 'floor': 'minecraft:block/oak_planks'}}
    # 0.4.855: a rug turned with its hall is the same rug, each piece in the place it has come to and turned as the whole is.
    out['blockstates/rug_floor.json'] = {'variants': {
        f'laid={way},rim={come_to(part, i)},tone={name}': {'model': f'{NS}block/rug_{name}_{part}', **({'y': 90 * i} if i else {})} for name in (*LAID, *STUDY) for i, way in enumerate(WAYS) for part in
        ('center', 'north', 'south', 'east', 'west', 'north_east', 'north_west', 'south_east', 'south_west')}}
    return out


if __name__ == '__main__':
    redrawn.finish(__doc__, 'rug_floor', pictures(), data(), 'the rugs let into the floors', record=False)

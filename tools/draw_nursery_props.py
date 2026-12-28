#!/usr/bin/env python3
"""The small faces and cut-outs of the child's room (0.4.850): the doll, the rocking horse, the jack, the bear, the letter blocks, the
paper dolls and the moon and stars.

They had been drawn eight pixels to a face, or sixteen to a side, and squeezed onto faces of three to nine units, so that their pixels were
two or three times smaller than those of everything around them. Each is written out here a pixel to a unit. The three hanging letter blocks
are five units wide now instead of three, for a letter takes three pixels across and five up and needs bare wood on either side of it.

The rest of the room, and the plain colors these toys share with it, are drawn by tools/generate_nursery_assets.py.

Usage: python3 tools/draw_nursery_props.py [--check]
"""
import copy

from PIL import Image

from generate_nursery_assets import HOOK, JACK, WOODS, box, color, rotated, string, sw
from redrawn import NS, Sheet, art, finish

HORSE = {'L': '#f4f0e8', 'w': '#ece8e0', 'g': '#c2bab0', 'n': '#7c706a', 'E': '#141214', 'm': '#5c3c22', 'M': '#6e4a2c', 'r': '#b83430'}
FACES = {
    # The doll: a fringe, eyes set too far apart, a small painted mouth.
    'doll': ('''HhhH
                bssb
                cooc''', {'H': '#e2bc46', 'h': '#ecc850', 's': '#ecc4a0', 'b': '#4a68a8', 'c': '#ecb8a0', 'o': '#dc8c80'}),
    # The jack: his hat's brim, black eyes, a red nose and a grin from cheek to cheek.
    'jack': ('''PPPPP
                wkwkw
                gwrwg
                wgggw''', {'P': '#8c60b4', 'w': '#f0ece4', 'k': '#141214', 'r': '#d22828', 'g': '#a82c38'}),
    # The bear: two button eyes and a pale muzzle with a nose on it.
    'bear': ('''FfffF
                fkfkf
                ftktf
                dtttd''', {'F': '#a0693c', 'f': '#946238', 'd': '#7e5230', 't': '#c49c6e', 'k': '#141214'}),
    # The horse's head from the side that has its nose at the left: an eye, a red bridle, a gray muzzle, the mane down the back.
    'horse': ('''LLLm
                 wEwM
                 wwrm
                 rrwM
                 nggm''', HORSE),
    # And from the front: the forelock, the noseband and two nostrils.
    'horse_front': ('''LmML
                       wwww
                       wwww
                       rrrr
                       nggn''', HORSE),
}

# The letter blocks: bare wood with the letter painted down the whole of it, and a rim in its color around the ends.
LETTERS = {'a': ('#dc7068', '#b02c28', '.#./#.#/###/#.#/#.#'), 'b': ('#6f94e0', '#2a50b0', '##./#.#/##./#.#/##.'),
           'c': ('#74bc72', '#2a7a3a', '###/#../#../#../###'), 'd': ('#eebc4c', '#b8700c', '##./#.#/#.#/#.#/##.')}
WOOD, GRAIN = '#f4e8c8', '#e4d2a4'

PAPER = {'p': '#eee4cc', 'e': '#cabea2', 'k': '#5e5852', 'R': '#d25a5a', 'r': '#b04448', 'B': '#5a82c8', 'b': '#4468a8'}
DOLLS = '''
.ppp.ppp.
.kpk.kpk.
.ppp.ppp.
ppRpppBpp
.RRR.BBB.
.rRr.bBb.
.e.e.e.e.
'''
CUT = {'s': '#28242a', 'Y': '#f0d25a', 'y': '#d4b242', 'M': '#eaeada', 'm': '#ccccba'}
STAR = '''
..s...
..s...
..s...
..s...
..Y...
.YYY..
YYYYY.
.yYy..
..y...
......
'''
MOON = '''
..s...
..s...
..s...
..s...
.MMM..
MMM...
MM....
MMM.m.
.mmmm.
......
'''


def letter_blocks():
    s = Sheet('block/nursery_letter_blocks')
    for key, (rim, ink, rows) in LETTERS.items():
        rows = rows.split('/')
        s.put(key, art('\n'.join('w' + row.replace('.', 'w') + 'w' for row in rows), {'#': ink, 'w': WOOD}))
        s.put(key + '_end', art('rrrrr/rwwwr/rgggr/rwwwr/rrrrr'.replace('/', '\n'), {'r': rim, 'w': WOOD, 'g': GRAIN}))
    return s


def faces():
    s = Sheet('block/nursery_faces')
    for key, (rows, ink) in FACES.items():
        s.put(key, art(rows, ink))
    return s


def cut_outs(*laid):
    """Cut-outs side by side, everything around them clear."""
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for x, rows in laid:
        im.paste(art(rows, {**CUT, **PAPER}), (x, 0))
    return im


HEADS, BLOCKS = faces(), letter_blocks()


def patch(key, w, h, mirrored=False):
    u0, v0, u1, v1 = HEADS.uv(key, w, h, False)
    return 'f', [u1, v0, u0, v1] if mirrored else [u0, v0, u1, v1]


def model(elements, **textures):
    named = {'s': 'nursery_swatches', **WOODS, **textures}
    return {'parent': 'minecraft:block/block', 'render_type': 'minecraft:cutout', 'ambientocclusion': False,
            'textures': {**{k: NS + 'block/' + v for k, v in named.items()}, 'particle': NS + 'block/nursery_white_wood'}, 'elements': elements}


def horse():
    return [box((2, 0, 1), (3, 2, 15), 'r'), box((13, 0, 1), (14, 2, 15), 'r'), color((5, 5, 3), (11, 10, 13), 'white'),
            *[color((x, 2, z), (x + 1, 5, z + 1), 'white') for x in (5, 10) for z in (4, 11)], color((3, 2, 4), (13, 3, 5), 'red'), color((3, 2, 11), (13, 3, 12), 'red'),
            box((6, 9, 1), (10, 14, 5), 's', sw('white'), overrides={'north': patch('horse_front', 4, 5), 'west': patch('horse', 4, 5), 'east': patch('horse', 4, 5, mirrored=True)}),
            color((7, 11, 4), (9, 15, 6), 'darkfur'), color((5, 10, 6), (11, 11, 10), 'red'), color((7, 7, 13), (9, 10, 15), 'darkfur')]


def doll(across=0, up=0):
    """The doll, and where it lies: `across` farther back (on the shelf), `up` higher or lower (in the chest)."""
    out = [color((6, 0, 6), (10, 5, 10), 'pink'), color((6.5, 5, 6.5), (9.5, 7, 9.5), 'pink'),
           box((6, 7, 6), (10, 10, 10), 's', sw('skin'), overrides={'north': patch('doll', 4, 3)}), color((5.8, 9, 6.5), (10.2, 10.5, 10.2), 'yellow'),
           color((5.5, 4, 7), (6.5, 7, 8), 'skin'), color((9.5, 4, 7), (10.5, 7, 8), 'skin')]
    for e in out:
        for end in ('from', 'to'):
            e[end][1] += up; e[end][2] += across
    return out


def jack():
    return [*copy.deepcopy(JACK), color((3.5, 8, 12), (12.5, 14, 13), 'red'), color((7, 8, 7), (9, 11, 9), 'silver'),
            box((5.5, 11, 5.5), (10.5, 15, 10.5), 's', sw('white'), overrides={'north': patch('jack', 5, 4)}), color((6.5, 15, 6.5), (9.5, 16, 9.5), 'purple')]


def teddy():
    return [color((5, 0, 5), (11, 6, 10), 'fur'), box((5.5, 6, 5), (10.5, 10, 9), 's', sw('fur'), overrides={'north': patch('bear', 5, 4)}),
            color((5, 9, 6), (6.5, 10.5, 7.5), 'darkfur'), color((9.5, 9, 6), (11, 10.5, 7.5), 'darkfur'),
            color((4, 2, 6), (5, 5, 8), 'fur'), color((11, 2, 6), (12, 5, 8), 'fur'), color((5, 0, 3), (7, 2, 5), 'darkfur'), color((9, 0, 3), (11, 2, 5), 'darkfur')]


def hanging_blocks():
    """Three blocks from one bar, half a unit between them and each at a height of its own; the next letter on each next side."""
    out = [*copy.deepcopy(HOOK), box((2, 13.5, 7.75), (14, 14, 8.25), 'w')]
    for x, low, first in ((2.5, 6.5, 0), (8, 4, 1), (13.5, 8, 2)):
        side = {f: ('b', BLOCKS.uv('abcd'[(first + n) % 4], 5, 5, False)) for n, f in enumerate(('north', 'east', 'south', 'west'))}
        end = 'abcd'[first] + '_end'
        out += [box((x - 2.5, low, 5.5), (x + 2.5, low + 5, 10.5), 'b', overrides={**side, 'up': ('b', BLOCKS.uv(end, 5, 5, False)), 'down': ('b', BLOCKS.uv(end, 5, 5, False))}),
                string(x, 8, low + 5, 13.5)]
    return out


def hanging_dolls():
    """A square frame on four strings to the ceiling, a chain of paper dolls hanging from each side of it."""
    out = [box((3, 12.5, 2.75), (13, 13, 3.25), 'w'), box((3, 12.5, 12.75), (13, 13, 13.25), 'w'),
           box((2.75, 12.5, 3), (3.25, 13, 13), 'w'), box((12.75, 12.5, 3), (13.25, 13, 13), 'w'), *[string(x, z, 13, 16) for x in (3, 13) for z in (3, 13)]]
    for lo, hi, sides in (((3.5, 5.5, 3), (12.5, 12.5, 3), ('north', 'south')), ((3.5, 5, 13), (12.5, 12, 13), ('north', 'south')),
                          ((3, 5.5, 3.5), (3, 12.5, 12.5), ('east', 'west')), ((13, 6, 3.5), (13, 13, 12.5), ('east', 'west'))):
        out.append(box(lo, hi, 'p', [0, 0, 9, 7], faces_=sides))
    return out


def mobile():
    star, moon = [0, 0, 6, 10], [8, 0, 14, 10]
    return [box((2, 14, 7.5), (14, 14.5, 8.5), 'w'), box((7.5, 14, 2), (8.5, 14.5, 14), 'w'), color((7.75, 14.5, 7.75), (8.25, 16, 8.25), 'black'),
            box((1, 4, 8), (7, 14, 8), 'o', star, faces_=('north', 'south')), box((9, 4, 8), (15, 14, 8), 'o', moon, faces_=('north', 'south')),
            box((8, 4, 1), (8, 14, 7), 'o', star, faces_=('east', 'west')), box((8, 4, 9), (8, 14, 15), 'o', moon, faces_=('east', 'west'))]


def models():
    face = {'f': 'nursery_faces'}
    return {'rocking_horse_0': model(horse(), **face), 'rocking_horse_1': model(rotated(horse(), 'x', 22.5), **face), 'rocking_horse_2': model(rotated(horse(), 'x', -22.5), **face),
            'doll': model(doll(), **face), 'doll_shelf': model(doll(across=2), **face), 'doll_chest': model(doll(up=-7), **face),
            'jack_box_1': model(jack(), **face), 'teddy': model(teddy(), **face),
            'blocks_hanging': model(hanging_blocks(), b='nursery_letter_blocks'), 'doll_hanging': model(hanging_dolls(), p='nursery_paper_dolls'),
            'mobile': model(mobile(), o='nursery_mobile')}


PICTURES = {'block/nursery_faces': HEADS.image(), 'block/nursery_letter_blocks': BLOCKS.image(),
            'block/nursery_paper_dolls': cut_outs((0, DOLLS)), 'block/nursery_mobile': cut_outs((0, STAR), (8, MOON))}

if __name__ == '__main__':
    finish(__doc__, 'nursery_props', PICTURES, {f'models/block/nursery_{name}.json': m for name, m in models().items()}, "the nursery's faces and cut-outs")

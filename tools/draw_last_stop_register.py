#!/usr/bin/env python3
"""The Last Stop's cash register (0.4.850).

One picture of keys and a window had been laid on every side of it, the window squeezed onto faces of five and eight units, so that there were
keys on its back and windows on its lid. Each side has a patch of its own now, a pixel to a unit: the drawer with its handle in front, two rows of
keys on the deck behind it, the amount in the window over the keys, and plain metal for the rest. The display on top is
of the bar's plain colors (tools/generate_last_stop_assets.py), and a paper slip hangs over the drawer.

Usage: python3 tools/draw_last_stop_register.py [--check]
"""
from redrawn import NS, Sheet, art, finish

SIDES = ('north', 'south', 'east', 'west', 'up', 'down')
INK = {'L': '#686a70', 'l': '#54565c', 'm': '#404246', 'd': '#303236', 'k': '#1c1e20', 'W': '#e2decd', 'w': '#beb8ac', 'C': '#c4c8ce', 'c': '#8e9298',
       'q': '#16201a', 'G': '#78c878', 'P': '#eceade', 'p': '#c2bfb2'}
PATCHES = {
    # Seen from above, the front edge first: the two rows of keys, then the metal that carries the upper part (its lid shows the same).
    'deck': '''llllllllll
               mwWmWmWmWm
               dddddddddd
               mwWmWmWmWm
               mLLLLLLLLm
               mllllllllm
               mmmmmmmmmm
               mmmmmmmmmm
               mmmmmmmmmm''',
    'drawer': '''LLLLLLLLLL
                 mkkkkkkkkm
                 mlllCClllm
                 dddddddddd''',
    'window': '''LLLLLLLL
                 mqGqGGqm
                 mqqqqqqm''',
    'metal': '''LLLLLLLLLL
                mmmmmmmmmm
                mmmmmmmmmm
                dddddddddd''',
    'upper': '''LLLLLLLL
                mmmmmmmm
                mkmkmkmm''',
    'glass': '''qqqq
                qGGq
                qqqq''',
    'slip': '''Pp
               PP''',
}
# Too long for the room beside the deck: it stands on end in the picture and is turned back on the model.
ON_END = 'drawer'


def sheet():
    s = Sheet('block/last_stop/register')
    for key, rows in PATCHES.items():
        im = art(rows, INK)
        s.put(key, im.transpose(2) if key == ON_END else im)
    return s


SHEET = sheet()


def face(key, w, h, dx=0, dy=0):
    if key == ON_END:
        return {'texture': '#r', 'uv': SHEET.uv(key, h, w, False), 'rotation': 90}
    return {'texture': '#r', 'uv': SHEET.uv((key, dx, dy), w, h, False)}


def swatch(lo, hi, x, y, **faces):
    """A piece in one of the bar's plain colors, the one in column x and row y of the card."""
    plain = {'texture': '#s', 'uv': [x * 4 + .5, y * 4 + .5, x * 4 + 3.5, y * 4 + 3.5]}
    return {'from': lo, 'to': hi, 'faces': {f: faces.get(f, plain) for f in SIDES}}


def model():
    return {
        'parent': 'minecraft:block/block', 'render_type': 'minecraft:cutout',
        'textures': {'s': NS + 'block/last_stop/swatches', 'r': NS + 'block/last_stop/register', 'particle': NS + 'block/last_stop/register'},
        'elements': [
            {'from': [3, 0, 4], 'to': [13, 4, 13], 'faces': {
                'north': face('drawer', 10, 4), 'south': face('metal', 10, 4), 'east': face('metal', 9, 4), 'west': face('metal', 9, 4),
                'up': face('deck', 10, 9), 'down': {'texture': '#r', 'uv': SHEET.uv(('deck', 1, 6), 8, 3, False)}}},
            {'from': [4, 4, 8], 'to': [12, 7, 13], 'faces': {
                'north': face('window', 8, 3), 'south': face('upper', 8, 3), 'east': face('metal', 5, 3), 'west': face('metal', 5, 3),
                'up': face('deck', 8, 5, 1, 4), 'down': face('deck', 8, 5, 1, 4)}},
            swatch([5, 7, 10], [11, 10, 12], 3, 3),
            swatch([6, 7.2, 9.9], [10, 9.5, 10], 1, 0, north=face('glass', 4, 2.3)),
            swatch([7, 4, 3], [9, 6, 4], 2, 0, north=face('slip', 2, 2), south=face('slip', 2, 2)),
        ]}


if __name__ == '__main__':
    finish(__doc__, 'last_stop_register', {'block/last_stop/register': SHEET.image()}, {'models/block/last_stop_register.json': model()}, "The Last Stop's cash register")

#!/usr/bin/env python3
"""The counselors' iron cots in Camp Blood's cabins (block camp_decor, kinds bed_head and bed_foot) and the chessboard on the table of Three Fingers' cottage
(block cottage, kind chessboard), drawn again (0.4.846).

Both had come from tools/generate_playtest_0483_assets.py. A cot had been two pictures of sixteen pixels laid whole on every side of its boxes: a post two
pixels wide carried sixteen of them side by side, and the pillow's white end lay across the bed a second time in the middle. Here a pixel of a picture is a
pixel of the model: a bedstead of iron tube with bars one can see through at its head, a ticking mattress on a net of springs (a reader who hides under the
bed looks at that), a sheet turned down over the wool, and the blanket's stripes at its foot. The six blankets keep the colors they had, one to a cabin.

The chessboard had been drawn at thirty-two pixels to a block, and its squares lay half a square off the men, who stood on the lines between them. The men
stand a pixel and a half apart, so that no picture of sixteen pixels to a block could hold their squares; now one pixel of the picture is one square, laid so
that every man stands in the middle of his. The men are the boxes they were, all of them three quarters of a pixel farther on, so that the board has the same rim on
its four sides; in stage 1 the one the old man has moved stands two squares on.

This tool puts its own keys into blockstates/camp_decor.json and blockstates/cottage.json and leaves the others there to the tools that draw them
(tools/draw_camp_boards.py, tools/draw_camp_decor.py, tools/generate_paw_assets.py). The outlines a hand meets are in CampDecorBlock and CottageBlock. Run
with '--check' to confirm the committed files.
"""
import json
from PIL import Image
from boxwork import Boxwork, lying, put, tube
from fittings import FACING_Y
from redrawn import A, NS, Sheet, finish, flat, mix, part, tone

IRON, FOOT, RUST = '#46504b', '#23282a', '#795538'
LINEN, TICKING, BLUE = '#d8d2c0', '#c6bea4', '#7f8ea8'
WOOL = ('#6f392c', '#465c50', '#485570', '#856f3c', '#6d4b5a', '#5d6149')


# ------------------------------------------------------------------------------------------------ the bedstead
def post(rust=()):
    """An iron tube with its foot in a rubber cap; `rust` are the places where the paint has gone."""
    def paint(w, h):
        im = tube(IRON, foot=1, rubber=FOOT, lift=22)(w, h)
        for x, y in rust:
            put(im, x, y % h, RUST)
        return im
    return paint


def bars(w, h):
    """The head's lattice: a tube above, a thinner one below and four bars between them, with nothing between the bars."""
    im = Image.new('RGBA', (w, h), (0, 0, 0, 0))
    for x in range(w):
        put(im, x, 0, tone(IRON, 26)); put(im, x, h - 1, tone(IRON, -4))
        if x % 3 == 1:
            for y in range(1, h - 1):
                put(im, x, y, tone(IRON, 10))
    put(im, 4, h - 1, RUST)
    return im


def springs():
    """What a reader sees who lies under the bed: the ticking's stripes in the dark, a net of wire that carries it, and the frame's two long irons."""
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            put(im, x, y, tone(mix(TICKING, BLUE, .4) if x % 4 == 2 else TICKING, -62))
            if (x + y) % 8 == 0 or (x - y) % 8 == 0:
                put(im, x, y, '#2e3533')
            if x in (0, 15):
                put(im, x, y, tone(IRON, 8 if x == 0 else -10))
    return im


# ------------------------------------------------------------------------------------------------ the bedding
def wool(color, w, h, x0=0, z0=0):
    """The blanket: a window-pane check four pixels wide, a shade lighter than its ground. `x0`, `z0` say where on the bed this piece lies, so that the
    check runs on from the top over the side and from one half to the other."""
    im = Image.new('RGBA', (w, h))
    for y in range(h):
        for x in range(w):
            lines = ((x + x0) % 4 == 0) + ((y + z0) % 4 == 0); put(im, x, y, tone(color, (0, 9, 20)[lines]))
    return im


def ticking(w, h, dark=0):
    im = Image.new('RGBA', (w, h))
    for y in range(h):
        for x in range(w):
            put(im, x, y, tone(BLUE if x % 4 == 2 else TICKING, dark))
    return im


FOLD, HEM = 7, 9            # the sheet's fold begins here, and the wool here, counted from the head


def head_top(color):
    """The head half from above, the head uppermost (an upper side's first row lies to the north, where the head is): the pillow with its shadow on the
    sheet, the sheet turned down, the wool."""
    im = flat(16, 16, LINEN, 'sheet', 1); wide = wool(color, 16, 16)
    for z in range(16):
        for x in range(16):
            if z >= HEM:
                put(im, x, z, wide.getpixel((x, z)))
            elif z == HEM - 1:
                put(im, x, z, tone(LINEN, -34))
            elif z == FOLD:
                put(im, x, z, tone(LINEN, 12))
            elif z == FOLD - 1:
                put(im, x, z, tone(LINEN, -20))
    for z in range(1, 6):
        for x in range(2, 14):
            corner = x in (2, 13) and z in (1, 5)
            if not corner:
                put(im, x, z, tone('#e6e1d2', 14 if z == 1 or x == 2 else -22 if z == 5 or x == 13 else 0))
    for x in (6, 7, 8):
        put(im, x, 3, tone('#e6e1d2', -9))
    for x in range(3, 13):
        put(im, x, 6, tone(LINEN, -46))
    return im


def foot_top(color):
    """The foot half: wool all over, two dark stripes and a light one across it, and the last rows drawn in under the iron."""
    im = wool(color, 16, 16)
    for x in range(16):
        put(im, x, 9, tone(color, -26)); put(im, x, 10, mix(color, LINEN, .62)); put(im, x, 11, tone(color, -26)); put(im, x, 13, tone(color, -14))
    return im


def head_side(color):
    """The mattress seen from the west, its head at the left: ticking under the sheet's edge, then the fold and the wool hanging over it."""
    im = ticking(16, 4); wide = wool(color, 16, 4, 0, 1)
    for x in range(16):
        put(im, x, 0, tone(LINEN, -8) if x < HEM else wide.getpixel((x, 0)))
        put(im, x, 3, tone(BLUE if x % 4 == 2 else TICKING, -46))
        for y in (1, 2):
            if x >= HEM:
                put(im, x, y, tone(color, -26) if y == 2 else wide.getpixel((x, y)))
            elif x in (FOLD, HEM - 1):
                put(im, x, y, tone(LINEN, 6 if x == FOLD else -30))
    return im


def foot_side(color):
    im = wool(color, 16, 4, 0, 1)
    for x in range(16):
        put(im, x, 2, tone(color, -26)); put(im, x, 3, tone(BLUE if x % 4 == 2 else TICKING, -46))
    for y in range(3):
        put(im, 9, y, tone(color, -26 - 10 * (y == 2))); put(im, 10, y, mix(color, LINEN, .62 - .12 * y)); put(im, 11, y, tone(color, -26 - 10 * (y == 2)))
    return im


def cot(stage, iron):
    """The bedding of the two halves on the blanket's own sheet, which is named after the cabin; its under side comes from the sheet of the iron they all share."""
    color = WOOL[stage]; soft = Sheet(f'block/camp/blanket_{stage}', 32); mirror = lambda im: im.transpose(Image.Transpose.FLIP_LEFT_RIGHT)
    for key, im in (('head', head_top(color)), ('foot', foot_top(color)), ('head side', head_side(color)), ('foot side', foot_side(color)),
                    ('head side back', mirror(head_side(color))), ('foot side back', mirror(foot_side(color))), ('end', ticking(16, 4)), ('tuck', wool(color, 16, 4, 0, 1))):
        soft.put(key, im)
    halves = {'head': part(soft, (0, 12, 0), (16, 16, 16), north='end', south='tuck', west='head side', east='head side back', up='head', down='#iron'),
              'foot': part(soft, (0, 12, 0), (16, 16, 16), north='tuck', south='tuck', west='foot side', east='foot side back', up='foot', down='#iron')}
    for bed in halves.values():
        for face, f in bed['faces'].items():
            f['texture'] = '#mattress' if face != 'down' else '#iron'
        bed['faces']['down']['uv'] = iron.sheet.uv(iron.under, 16, 16, False)
    return soft, halves


# ------------------------------------------------------------------------------------------------ the chessboard
LIGHT, DARK, EDGE = '#c7b58c', '#493d2f', '#76583a'
AT, STEP, FIRST = 3, 1.5, 2.75  # where the squares begin on the picture, how wide one is on the board, and where the middle of the first lies


def board():
    """One pixel to a square, eight by eight, its edge around it and, below, a strip of the edge for the board's sides."""
    im = Image.new('RGBA', (16, 16), EDGE)
    for z in range(8):
        for x in range(8):
            put(im, AT + x, AT + z, LIGHT if (x + z) % 2 == 0 else DARK)
    for x in range(16):
        put(im, x, 14, tone(EDGE, 12 if x % 7 == 3 else 6)); put(im, x, 15, tone(EDGE, -30))
    return im


def chessmen():
    """Three boxes to a man, a pixel and a half from one to the next: a foot, a stem and a head, the king and queen the tallest. One of each side has moved."""
    out = []
    for color, rows in (('white', (0, 1)), ('black', (6, 7))):
        for z in rows:
            for x in range(8):
                if (color, z, x) in (('white', 1, 4), ('black', 6, 3)):
                    continue
                px, pz = FIRST + x * STEP, FIRST + z * STEP; high = 2.8 if z in (0, 7) and x in (3, 4) else 2.2 if z in (0, 7) else 1.7
                for lo, hi, r in ((1, 1.5, .45), (1.5, high, .27), (high, high + .4, .4)):
                    out.append({'from': [px - r, lo, pz - r], 'to': [px + r, hi, pz + r], 'faces': {f: {'texture': '#' + color} for f in ('north', 'south', 'east', 'west', 'up', 'down')}})
    return out


def chess(moved):
    a, b = (round(AT + .5 + (edge - FIRST) / STEP, 4) for edge in (1, 15))
    top = {'from': [1, 0, 1], 'to': [15, 1, 15], 'faces': {**{f: {'uv': [1, 14, 15, 15], 'texture': '#board'} for f in ('north', 'south', 'east', 'west')},
                                                           'up': {'uv': [a, a, b, b], 'texture': '#board'}, 'down': {'uv': [0, 0, 2, 2], 'texture': '#board'}}}
    men = chessmen()
    for e in men if moved else ():
        x, z = ((e['from'][i] + e['to'][i]) / 2 for i in (0, 2))
        if abs(x - FIRST - 3 * STEP) < .1 and abs(z - FIRST - STEP) < .1:
            e['from'][2] += 3; e['to'][2] += 3
    return {'parent': 'minecraft:block/block', 'textures': {'board': NS + 'block/cottage/chessboard', 'white': 'minecraft:block/sandstone_top', 'black': 'minecraft:block/black_terracotta',
                                                            'particle': NS + 'block/cottage/chessboard'}, 'elements': [top] + men}


def main():
    iron = Boxwork('block/camp/iron'); iron.under = iron.key(springs()); b = iron.box; cap, rail = lying(tone(IRON, 18), 12), lying(IRON, 20); pictures, data = {}, {}
    west, east = post(((0, 6), (1, 7))), post(((1, 11),))
    iron.piece('head', [b(0, 0, 0, 2, 21, 2, west, up=cap, down=None), b(14, 0, 0, 16, 21, 2, east, up=cap, down=None),
                        b(2, 17, 0, 14, 21, 2, bars, east=None, west=None, up=rail, down=lying(tone(IRON, -14), 6))])
    iron.piece('foot', [b(0, 0, 14, 2, 17, 16, east, up=cap, down=None), b(14, 0, 14, 16, 17, 16, west, up=cap, down=None),
                        b(2, 15, 14, 14, 17, 16, rail, east=None, west=None, down=lying(tone(IRON, -14), 6))])
    stead = iron.models()
    for stage in range(6):
        soft, bedding = cot(stage, iron); pictures[soft.name] = soft.image()
        for half, bed in bedding.items():
            elements = [bed] + json.loads(json.dumps(stead[half]['elements']))
            for e in elements[1:]:
                for f in e['faces'].values():
                    f['texture'] = '#iron'
            data[f'models/block/camp_bed_{half}_{stage}.json'] = {
                'parent': 'minecraft:block/block', 'render_type': 'minecraft:cutout',
                'textures': {'iron': NS + 'block/camp/iron', 'mattress': NS + soft.name, 'particle': NS + 'block/camp/iron'}, 'elements': elements}
    pictures['block/camp/iron'] = iron.sheet.image(); pictures['block/cottage/chessboard'] = board()
    data['models/block/cottage_chessboard.json'], data['models/block/cottage_chessboard_move.json'] = chess(False), chess(True)
    shown = {'camp_decor': {(f'bed_{half}', stage): f'camp_bed_{half}_{stage}' for half in ('head', 'foot') for stage in range(6)},
             'cottage': {('chessboard', 0): 'cottage_chessboard', ('chessboard', 1): 'cottage_chessboard_move'}}
    for block, kinds in shown.items():
        states = json.loads((A / f'blockstates/{block}.json').read_text())['variants']
        for (kind, stage), name in kinds.items():
            for facing, y in FACING_Y.items():
                key = f'facing={facing},kind={kind},stage={stage}'; assert key in states, key
                states[key] = {'model': f'{NS}block/{name}', **({'y': y} if y else {})}
        data[f'blockstates/{block}.json'] = {'variants': states}
    finish(__doc__, 'cot_and_chessboard', pictures, data, "the counselors' cots and the cottage's chessboard")


if __name__ == '__main__':
    main()

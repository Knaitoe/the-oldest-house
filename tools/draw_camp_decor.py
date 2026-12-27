#!/usr/bin/env python3
"""The oldest things on the walls of Camp Blood's cabins, drawn again (0.4.843): block camp_decor, kinds sign, notice, first_aid, oar, ring, trunk, boots and
lantern.

Each of them had been one picture laid whole on every side of its boxes, so that a sheet of writing was squeezed onto the edge of its own board, the oar was
a crate on a post and the life ring four crosses in a frame. Here a pixel of a picture is a pixel of the model, and each thing has its own shape: a sign cut
from a slab, with the cabin's number and the cabin's color; a board with the camp's day pinned to it, and what else somebody pinned beside it; a steel box
with a red cross on its door; an oar hung by its blade on two pegs; an eight-sided ring with a rope round it; a lantern with a flame that shows. A footlocker
and a pair of boots of the old kind stand only in worlds made before 0.4.829.

The walls and floors of that block are tools/draw_camp_boards.py's, its iron beds tools/generate_playtest_0483_assets.py's; this tool puts its own keys into
blockstates/camp_decor.json and leaves theirs. The outlines a hand meets are in CampDecorBlock. Run with '--check' to confirm the committed files.
"""
import json
import random
from boxwork import Boxwork, art, even, plate, put, tube
from fittings import FACING_Y
from redrawn import A, NS, finish, flat, tone

HOME = 'block/camp/'
CEDAR, PINE, IRON, TIN = '#7b5636', '#a87d4d', '#454c48', '#a4a9a6'
PAPER, INK, ROPE = '#d6ccab', '#6c6950', '#b39a6d'
STAGES = range(6)
WORKS = []


def work(name):
    B = Boxwork(HOME + name); WORKS.append(B)
    return B


def timber(base, seed, spread=4):
    """A board with its grain along it, light along its upper edge and dark along the lower."""
    def paint(w, h):
        rnd = random.Random(f'{seed} {w} {h}'); im = flat(w, h, base, seed, 0); along = w >= h
        for v in range(h if along else w):
            u, lift = 0, rnd.choice((-3, 0, 0, 2))
            while u < (w if along else h):
                run, k = rnd.randint(3, 7), lift + rnd.randint(-spread, spread)
                for i in range(u, u + run):
                    put(im, *((i, v) if along else (v, i)), tone(base, k))
                u += run
        for x in range(w):
            if h > 1:
                put(im, x, 0, tone(base, 13)); put(im, x, h - 1, tone(base, -20))
        if not along and w > 1:
            for y in range(1, h - 1):
                put(im, 0, y, tone(base, 9)); put(im, w - 1, y, tone(base, -16))
        return im
    return paint


def laid(under, rows, ink, x=0, y=0):
    """What is painted on something: `rows` over a copy of the picture `under`."""
    im = under.copy(); over = art(rows, ink); im.paste(over, (x, y), over)
    return im


# ------------------------------------------------------------------------------------------------ the cabin's number
# The colors of the cabins' banners (tools/draw_camp_fittings.py): Owls, Otters, Pines, Foxes, Moths, Wolves.
CABINS = ('#6d5473', '#4f7d7a', '#4c6c48', '#8a4a34', '#4a6080', '#5d6066')
DIGITS = ('''
    .xx.
    xxx.
    .xx.
    .xx.
    .xx.
    xxxx''', '''
    xxxx
    ..xx
    xxxx
    xx..
    xx..
    xxxx''', '''
    xxxx
    ..xx
    .xxx
    ..xx
    ..xx
    xxxx''', '''
    x..x
    x..x
    xxxx
    ..xx
    ..xx
    ..xx''', '''
    xxxx
    xx..
    xxxx
    ..xx
    ..xx
    xxxx''', '''
    xxxx
    x...
    xxxx
    x..x
    x..x
    xxxx''')


def sign(stage):
    """A slab with its corners cut, the number in the middle and both ends in the color of the cabin's banner."""
    B = work(f'sign_{stage}'); face = timber(CEDAR, 'sign')(14, 8); paint = CABINS[stage]
    for x in (0, 1, 2, 11, 12, 13):
        for y in range(1, 7):
            put(face, x, y, tone(paint, 8 if y == 1 else -14 if y == 6 else 0))
    face = laid(face, DIGITS[stage], {'x': '#e6dcbd'}, 5, 1)
    W = B.whole(1, 3, 14, 15, 11, 16, timber(CEDAR, 'edge'), north=face, south=None)
    return B, [B.box(1, 4, 14, 15, 10, 16, of=W), B.box(2, 10, 14, 14, 11, 16, of=W, down=None), B.box(2, 3, 14, 14, 4, 16, of=W, up=None)]


# ------------------------------------------------------------------------------------------------ the day's plan on its board
# What else is pinned up beside it, cabin by cabin, as (how high its foot is, how tall it is, its color, the pin): a rota, a postcard, a lost sock's owner.
# Cabin Three has one card and it hangs straight; in Cabin Six they have been taken down for the end of the session and one pin is left.
CARDS = (((9, 4, '#cdb765', '#3f5c7a'), (4, 3, '#d9d2bd', '#a5402f')), ((8, 5, '#9db4bb', '#a5402f'),), ((7, 4, '#a9b48c', '#a5402f'),),
         ((10, 3, '#c98a5a', '#3f5c7a'), (5, 4, '#d9d2bd', '#8a7a2e')), ((9, 4, '#d9d2bd', '#8a7a2e'), (3, 4, '#a7a2bd', '#a5402f')), ())


def notice(stage):
    B = work(f'notice_{stage}'); b = B.box; rail = timber(PINE, 'rail'); cork = flat(12, 12, '#80623f', 'cork', 3)
    if not CARDS[stage]:
        for y in (3, 4, 5, 6):
            for x in (9, 10, 11):
                put(cork, x, y, tone('#80623f', 11))
        put(cork, 10, 3, '#8d9490')
    e = [b(1, 14, 14, 15, 15, 16, rail, south=None), b(1, 1, 14, 15, 2, 16, rail, south=None),
         b(14, 2, 14, 15, 14, 16, rail, south=None, up=None, down=None), b(1, 2, 14, 2, 14, 16, rail, south=None, up=None, down=None), b(2, 2, 15, 14, 14, 16, None, north=cork)]
    sheet = laid(flat(7, 10, PAPER, 'sheet', 1), '''
        ooooooo
        o.....o
        oIIII.o
        o.....o
        oi.iiio
        o.....o
        oi.ii.o
        o.....o
        oi.iRRo
        oooooos''', {'o': tone(PAPER, 9), 'I': '#54523f', 'i': INK, 'R': '#a5513f', 's': tone(PAPER, -26)})
    e += [b(6, 3, 14.5, 13, 13, 15, even(tone(PAPER, 6)), north=sheet, south=None), b(9, 12, 14, 10, 13, 14.5, even('#a5402f'), south=None)]
    for y, high, color, pin in CARDS[stage]:
        card = flat(3, high, color, f'card {y}', 1)
        for x in range(3):
            put(card, x, high - 1, tone(color, -18))
        put(card, 0, high - 2, tone(color, -34)); put(card, 1, high - 2, tone(color, -34)); put(card, 1, 0, pin)
        e.append(b(2, y, 14.5, 5, y + high, 15, even(tone(color, 8)), north=card, south=None))
    return B, e


# ------------------------------------------------------------------------------------------------ first aid
def first_aid(stage, B=work('first_aid')):
    b = B.box; enamel, green = '#c9ccb9', '#6d7d6e'
    door = laid(plate(enamel, 9, -20)(10, 8), '''
        ....RR....
        ....RR....
        ..RRRRRR..
        ..RRRRRR..
        ....RR....
        ....RR....''', {'R': '#a94438'}, 0, 1)
    side = plate(green, 8, -16)
    return B, [b(3, 3, 13, 13, 11, 16, side, north=None, south=None), b(3, 3, 12, 13, 11, 13, plate(enamel, 5, -20), north=door, south=None),
               b(3, 6, 11, 4, 8, 12, plate(TIN), south=None), b(6, 11, 13, 10, 12, 15, even('#4a4038'), down=None)]


# ------------------------------------------------------------------------------------------------ an oar on two pegs
def oar(stage, B=work('oar')):
    """It hangs blade up; two pegs bear it where the blade grows narrow. Across the blade runs a band in the color of the cabin's banner."""
    b = B.box; wood, line, leather, peg = '#b58f5c', '#ddd3b6', '#59432f', '#6a4c30'; bands = [wood] * 2 + [line] + [CABINS[stage]] * 2 + [line] + [wood] * 3
    blade, side = flat(6, 9, wood, 'oar', 0), flat(1, 9, wood, 'oar', 0)
    for y, c in enumerate(bands):
        put(side, 0, y, tone(c, -10))
        for x, k in zip(range(1, 5), (12, 4, -8, -24)) if y in (0, 7, 8) else enumerate((12, 4, 0, 0, -8, -24)):
            put(blade, x, y, tone(c, k + (10 if y == 0 else 0)))
    W = B.whole(5, 7, 14, 11, 16, 15, timber(wood, 'thin', 2), north=blade, up=even(tone(wood, 14)), east=side, west=side)

    def shaft(w, h):
        im = tube(wood)(w, h)
        for x in range(w):
            for y in range(h - 5, h - 2):
                put(im, x, y, tone(leather, (8 if x == 0 else -12) + (7 if y == h - 5 else 0)))
            put(im, x, h - 1, tone(wood, -30))
        return im
    return B, [b(6, 15, 14, 10, 16, 15, of=W, down=None), b(5, 9, 14, 11, 15, 15, of=W), b(6, 7, 14, 10, 9, 15, of=W, up=None),
               b(7, 0, 13, 9, 7, 15, shaft, up=even(tone(wood, 12)), down=even(tone(wood, -20))), b(7, 7, 13, 9, 10, 14, tube(wood), south=None, up=even(tone(wood, 14)), down=None),
               b(6, 6, 13, 7, 7, 16, plate(peg, 16, -18), south=None, east=None, north=even(tone(peg, 14))), b(9, 6, 13, 10, 7, 16, plate(peg, 16, -18), south=None, west=None, north=even(tone(peg, 14)))]


# ------------------------------------------------------------------------------------------------ a ring for the water
def ring(stage, B=work('ring')):
    """Cork under canvas, a red quarter and a white one by turns, with a rope that runs loose from one red one to the next; it hangs on a peg."""
    red, white = '#ad4631', '#d6d0b9'; mask = ['..xxxxxx..', '.xxxxxxxx.', 'xxxxxxxxxx', 'xxxx..xxxx', 'xxx....xxx', 'xxx....xxx', 'xxxx..xxxx', 'xxxxxxxxxx', '.xxxxxxxx.', '..xxxxxx..']
    face = flat(10, 10, white, 'ring', 1)

    def on(x, y):
        return 0 <= x < 10 and 0 <= y < 10 and mask[y][x] == 'x'
    for y in range(10):
        for x in range(10):
            a, c = abs(x - 4.5), abs(y - 4.5); base = red if min(a, c) < 2 else white
            lit = 13 if not on(x, y - 1) or not on(x - 1, y) else -20 if not on(x, y + 1) or not on(x + 1, y) else 0
            put(face, x, y, tone(base, lit))

    def edge(w, h):
        """The colors go round it."""
        im = flat(w, h, tone(white, -8), 'edge', 1)
        for x in range(w):
            for y in range(h):
                if abs((x if w > h else y) - 4.5) < 2:
                    put(im, x, y, tone(red, -8))
        return im
    W = B.whole(3, 3, 14, 13, 13, 16, edge, north=face, south=None)
    spans = [(5, 12, 11, 13), (4, 11, 12, 12), (3, 10, 13, 11), (3, 6, 6, 10), (10, 6, 13, 10), (6, 9, 7, 10), (9, 9, 10, 10), (6, 6, 7, 7), (9, 6, 10, 7), (3, 5, 13, 6), (4, 4, 12, 5), (5, 3, 11, 4)]
    e = [B.box(x0, y0, 14, x1, y1, 16, of=W) for x0, y0, x1, y1 in spans]
    # The rope: a short length across each slanting side, turned to lie along it.
    for x, y, angle in ((4.25, 11.75, 45), (11.75, 11.75, -45), (4.25, 4.25, -45), (11.75, 4.25, 45)):
        e.append(B.box(x - 1.25, y - .3, 13.4, x + 1.25, y + .3, 14.2, even(tone(ROPE, -14)), up=even(tone(ROPE, 14)), north=even(ROPE), south=None, spin={'origin': [x, y, 14], 'axis': 'z', 'angle': angle}))
    e.append(B.box(7, 9, 13, 9, 10, 16, even('#6a4c30'), north=even('#8a6744'), south=None))
    return B, e


# ------------------------------------------------------------------------------------------------ a footlocker
def trunk(stage, B=work('canvas')):
    """Olive canvas over boards, two straps round it, a hasp, and a handle at each end."""
    b = B.box; olive, web, steel = '#7c7f55', '#4c4836', '#969b95'

    def strapped(w, h, at, buckle=None):
        im = plate(olive, 9, -18)(w, h)
        for x in at:
            for y in range(h):
                put(im, x, y, tone(web, 8)); put(im, x + 1, y, tone(web, -6))
            if buckle is not None:
                put(im, x, buckle, steel); put(im, x + 1, buckle, tone(steel, -22))
        return im
    lid = strapped(14, 12, (3, 9)); front = strapped(14, 3, (3, 9)); below = strapped(12, 6, (2, 8), 1)
    for im, at in ((lid, ((0, 0), (13, 0), (0, 11), (13, 11))), (front, ((0, 2), (13, 2), (0, 0), (13, 0)))):
        for x, y in at:
            put(im, x, y, tone(steel, -14))
    handle = even('#5a4632')
    return B, [b(2, 0, 3, 14, 6, 13, plate(olive, 6, -18), north=below, south=strapped(12, 6, (2, 8)), up=None), b(1, 6, 2, 15, 9, 14, plate(olive, 9, -18), up=lid, north=front, south=front),
               b(7, 4, 2, 9, 6, 3, plate(steel, 8, -20), up=None, south=None), b(1, 3, 6, 2, 4, 10, handle, east=None), b(14, 3, 6, 15, 4, 10, handle, west=None)]


# ------------------------------------------------------------------------------------------------ a pair of boots
def boots(stage, B=work('boots')):
    b = B.box; hide, lace = '#4f3d2c', '#9a885f'; e = []; ink = {'l': tone(hide, 13), 'h': hide, 'd': tone(hide, -14), 'k': '#1d1a17', 't': lace, 's': '#2a2622', 'c': tone(hide, 5)}
    shaft = art('ldd\nttt\nldd\nttt\nhhh\nhhh', ink); top = art('lhh\nlkh\nlkh\nlhd', ink); toe = art('ttt\nhdd\nlhh', ink)
    for x in (3, 10):
        e += [b(x, 0, 4, x + 3, 1, 11, even(ink['s'])), b(x, 1, 4, x + 3, 3, 7, plate(hide, 10, -10), up=toe, south=None),
              b(x, 1, 7, x + 3, 7, 11, plate(hide, 9, -12), north=shaft, up=top, down=None)]
    return B, e


# ------------------------------------------------------------------------------------------------ the lantern over the middle of a cabin
def lantern(stage, B=work('lantern_glass')):
    b = B.box; iron, brim = plate(IRON, 16, -14), even(tone(IRON, 15))
    glass = art('''
        aaaaaa
        abbbba
        abffba
        abffba
        abFFba
        abFFba
        abbbba
        aakkaa''', {'a': '#b9812f', 'b': '#d9a64a', 'f': '#f3d583', 'F': '#fff2bf', 'k': '#6b4a22'})
    e = [b(4, 0, 4, 12, 2, 12, iron), b(5, 2, 5, 11, 10, 11, glass, up=None, down=None, glow=11), b(3, 10, 3, 13, 11, 13, brim, up=iron, down=iron), b(4, 11, 4, 12, 12, 12, brim, up=iron, down=None), b(6, 12, 6, 10, 13, 10, brim, up=iron, down=None)]
    for x in (4, 11):
        for z in (4, 11):
            e.append(b(x, 2, z, x + 1, 10, z + 1, tube(IRON), up=None, down=None))
    e += [b(6, 13, 7, 7, 15, 8, iron, up=None, down=None), b(9, 13, 7, 10, 15, 8, iron, up=None, down=None), b(6, 15, 7, 10, 16, 8, iron)]
    return B, e


KINDS = {'sign': sign, 'notice': notice, 'first_aid': first_aid, 'oar': oar, 'ring': ring, 'trunk': trunk, 'boots': boots, 'lantern': lantern}


def main():
    for kind, make in KINDS.items():
        for stage in STAGES:
            B, boxes = make(stage); B.piece(f'models/block/camp_{kind}_{stage}.json', boxes)
    pictures, data = {}, {}
    for B in WORKS:
        data.update(B.models()); pictures[B.sheet.name] = B.sheet.image()
    states = json.loads((A / 'blockstates/camp_decor.json').read_text())['variants']
    for kind in KINDS:
        for facing, y in FACING_Y.items():
            for stage in STAGES:
                key = f'facing={facing},kind={kind},stage={stage}'; assert key in states, key
                states[key] = {'model': f'{NS}block/camp_{kind}_{stage}', **({'y': y} if y else {})}
    data['blockstates/camp_decor.json'] = {'variants': states}
    finish(__doc__, 'camp_decor', pictures, data, "the camp's old decor")


if __name__ == '__main__':
    main()

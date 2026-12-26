"""0.4.830: what stands in the drowned house (docs/LAKE_HOUSE_0_4_830.md), room by room, and what its rooms are made of.

- lake_house_fitting: the furniture, one piece to a cell; whatever is longer than a cell is made of its ends and its middle. A piece looks
  toward the side it is used from; _LEFT is the left end for whoever stands before it. LIT is what a hand has just moved, a lamp that burns, or a
  door that stands open;
- lake_house_wall and lake_house_lined_brick: wainscot, paper and cornice, on both sides of an inner wall and on the inside of an outer one;
- lake_house_floor, lake_house_rug, lake_house_red_stair: what one would walk on.

Everything has lain under a lake: the colors are drowned and there is silt on whatever looks up. Run with --check to compare without writing.
"""
import looks
import random
from PIL import Image
from redrawn import NS, art, flat, mix, speck, tone
from draw_cold_room_art import rgb, shade
from fittings import FACING_Y, Family, grain, linen, put, stair_states

F = Family('lake_house_fitting', 'lake_fitting', 'LakeHouseFittingBlock.java', 'Furniture under the lake', own={'brick': NS + 'block/lake_house/drowned_brick'})
b, piece, picture = F.b, F.piece, F.picture

WALNUT, OAK, CREAM, BRASS, IRON, TIN, MARBLE = '#5d4432', '#7d5f40', '#aeab95', '#a98b44', '#3a3f40', '#89918c', '#c2c6bc'
GREEN, RED, BLUE, LINEN, PORCELAIN, CEDAR, SILT = '#566a56', '#7b3b36', '#465c70', '#c2bba4', '#d8dacb', '#94653f', '#7b7962'
HIDE, CARD, PENCIL = '#6a4934', '#8f7855', '#2f3330'


# ------------------------------------------------------------------------------------------------ materials
def silted(im, seed, share):
    return speck(im, seed, [SILT, tone(SILT, -10), tone(SILT, 8)], share)


def weave(base, seed):
    rnd = random.Random(seed); im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            put(im, x, y, tone(base, (4 if (x + y) % 2 else -4) + rnd.randint(-2, 2)))
    return im


def metal(base, seed):
    im = flat(16, 16, base, seed, 3); rnd = random.Random(seed)
    for _ in range(5):
        x, y, n = rnd.randrange(12), rnd.randrange(16), rnd.randint(2, 5)
        for k in range(n):
            put(im, x + k, y, tone(base, 22))
    return speck(im, seed + 1, [tone(base, -34)], .03)


def stone(base, seed):
    """Marble: pale, two veins wandering through it."""
    rnd = random.Random(seed); im = flat(16, 16, base, seed, 3)
    for y0 in (3, 11):
        y = y0
        for x in range(16):
            put(im, x, y % 16, tone(base, -38)); put(im, x, (y + 1) % 16, tone(base, -14)); y += rnd.choice((-1, 0, 0, 1))
    return im


def quilt():
    """Squares of four, two cloths and a plain one between them, stitched along the seams."""
    rnd = random.Random(41); im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            c = (GREEN, LINEN, RED, LINEN)[(x // 4 + y // 4 * 3) % 4]; put(im, x, y, tone(c, rnd.randint(-4, 3) - (16 if x % 4 == 3 or y % 4 == 3 else 0)))
    return im


def small_quilt():
    rnd = random.Random(42); im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            star = abs(x % 8 - 4) + abs(y % 8 - 4) < 2; put(im, x, y, tone(LINEN if star else BLUE, rnd.randint(-4, 4) - (12 if y % 8 == 0 else 0)))
    return im


def rocks(hot):
    rnd = random.Random(51); im = flat(16, 16, '#4a4b48', 51, 5)
    for i in range(4):
        for k in range(4):
            c = rnd.choice(('#5d5e5a', '#6a6761', '#545653')); x0, y0 = i * 4 + (k % 2) * 2, k * 4
            for y in range(3):
                for x in range(3):
                    put(im, (x0 + x) % 16, y0 + y, tone(c, 10 - 8 * y))
    return speck(im, 52, ['#b5532c', '#d07a35'], .07) if hot else im


def wicker():
    im = Image.new('RGBA', (16, 16)); rnd = random.Random(62)
    for y in range(16):
        for x in range(16):
            put(im, x, y, tone(CARD, (10 if (x // 2 + y) % 2 else -14) + rnd.randint(-4, 4)))
    return im


def curtain():
    """Hanging cloth: folds two or three wide, lighter where they come forward, a paler thread along the hem."""
    im = Image.new('RGBA', (16, 16)); rnd = random.Random(63); folds = [0, 1, 2, 2, 1, 0, 0, 1, 2, 1, 0, 1, 2, 2, 1, 0]
    for y in range(16):
        for x in range(16):
            put(im, x, y, tone('#875b4c', (-16, 0, 13)[folds[x]] + rnd.randint(-2, 2) + (18 if y == 14 else 0)))
    return im


RUGS = {'green': ('#4d6350', '#8f8a62'), 'red': ('#6f3631', '#a2895a'), 'blue': ('#42566a', '#9a9a86')}
RIMS = {'none': '', 'one': 'n', 'corner': 'nw', 'runner': 'ew', 'end': 'new', 'whole': 'nesw'}


def rug(tone_, rim):
    """The field with a small lozenge in it; along a side where the rug ends, a border, a line, and its edge."""
    field, line = RUGS[tone_]; rnd = random.Random(180 + len(rim)); im = weave(field, 181)
    for x, y in ((8, 6), (7, 7), (9, 7), (8, 8), (0, 14), (15, 15), (1, 15), (0, 0)):
        put(im, x % 16, y % 16, tone(line, rnd.randint(-6, 4)))
    for y in range(16):
        for x in range(16):
            far = min([d for s, d in (('n', y), ('s', 15 - y), ('w', x), ('e', 15 - x)) if s in rim] or [99])
            if far < 5:
                put(im, x, y, tone(field, -30 + rnd.randint(-2, 2)) if far in (0, 2) else tone(line, rnd.randint(-5, 5)) if far in (1, 4) else tone(field, 10 + rnd.randint(-3, 3)))
    return im


def fire():
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0)); rnd = random.Random(61)
    for x in range(1, 15):
        top = 6 + abs(x - 8) // 2 + rnd.randint(-3, 2)
        for y in range(top, 16):
            t = (y - top) / (16 - top); put(im, x, y, '#f3dc8c' if t > .62 else '#e79a3c' if t > .28 else '#b9552a')
    return im


for name, im in {
        'walnut_x': grain(WALNUT, 1, 'x', knots=1), 'walnut_y': grain(WALNUT, 2, 'y', knots=1), 'walnut_top': silted(grain(tone(WALNUT, 12), 3, 'x', knots=1), 4, .025),
        'oak_x': grain(OAK, 5, 'x', knots=1), 'oak_y': grain(OAK, 6, 'y', knots=1), 'cream': speck(flat(16, 16, CREAM, 7, 3), 8, [tone(CREAM, -26), tone(OAK, -8)], .03),
        'brass': metal(BRASS, 9), 'iron': metal(IRON, 10), 'tin': metal(TIN, 11), 'marble': stone(MARBLE, 12), 'felt': flat(16, 16, '#2f6049', 14, 3),
        'green': weave(GREEN, 16), 'green_top': silted(weave(GREEN, 17), 18, .02), 'red': weave(RED, 19), 'linen': linen(LINEN, 20), 'linen_top': linen(LINEN, 21),
        'porcelain': flat(16, 16, PORCELAIN, 23, 3), 'glass': speck(flat(16, 16, '#8fa39b', 24, 4), 25, ['#b9c9c1'], .05), 'glow': flat(16, 16, '#f2dca0', 26, 5), 'flame': fire(),
        'enamel': metal('#3d5b53', 27), 'hide': speck(flat(16, 16, HIDE, 28, 4), 29, [tone(HIDE, -24)], .08), 'card': grain(CARD, 30, 'y', knots=0), 'black': weave('#23282a', 31),
        'cedar_x': grain(CEDAR, 32, 'x', knots=1), 'cedar_y': grain(CEDAR, 33, 'y', knots=1), 'ember_stones': rocks(True), 'quilt': quilt(), 'small_quilt': small_quilt(),
        'bead': flat(16, 16, '#d3e2e2', 39, 6), 'wicker': wicker(), 'birch': speck(grain('#b8b29d', 40, 'x', knots=0), 41, ['#4a463c', '#6b6555'], .07), 'curtain': curtain(), 'runner': rug('red', 'ew'),
        'ash': flat(16, 16, '#6d6c64', 34, 9), 'log': grain('#3a2f27', 35, 'x', knots=1), 'ball_red': flat(16, 16, '#a2392f', 36, 5), 'ball_yellow': flat(16, 16, '#d0a63c', 37, 5), 'ball_blue': flat(16, 16, '#35527c', 38, 5)}.items():
    picture(name, im)


def boards(w, h, base, seed, along='y'):
    """Veneer of any size: streaks a shade apart along the grain."""
    rnd = random.Random(seed); im = Image.new('RGBA', (w, h)); n, m = (w, h) if along == 'y' else (h, w)
    for u in range(n):
        lift = rnd.choice((-6, -3, 0, 0, 2, 4)); v = 0
        while v < m:
            run, step = rnd.randint(3, 8), rnd.randint(-4, 4)
            for k in range(v, min(m, v + run)):
                im.putpixel((u, k) if along == 'y' else (k, u), shade(base, lift + step + rnd.randint(-1, 1)))
            v += run
    return im


def inset(im, x0, y0, x1, y1, base):
    """A panel or a drawer let into a front: dark along its upper edge, light along its lower one."""
    for x in range(x0, x1):
        put(im, x, y0, tone(base, -34)); put(im, x, y1 - 1, tone(base, 20))
    for y in range(y0, y1):
        put(im, x0, y, tone(base, -30)); put(im, x1 - 1, y, tone(base, 12))


def knob(im, x, y, c=BRASS, wide=1):
    for k in range(wide):
        put(im, x + k, y, tone(c, 22)); put(im, x + k, y + 1, tone(c, -40))


def drawers(w, h, base, seed, rows, pull=2, c=BRASS):
    im = boards(w, h, base, seed, 'x')
    for i in range(rows):
        y0, y1 = round(i * h / rows), round((i + 1) * h / rows); inset(im, 0, y0, w, y1, base); knob(im, (w - pull) // 2, (y0 + y1) // 2 - 1, c, pull)
    return im


def door(w, h, base, seed, hand='right', panels=1, c=BRASS):
    im = boards(w, h, base, seed); inset(im, 0, 0, w, h, base); each = (h - 2) / panels
    for i in range(panels):
        inset(im, 2, round(1 + i * each) + 1, w - 2, round(1 + (i + 1) * each) - (0 if i < panels - 1 else 1), base)
    knob(im, w - 2 if hand == 'right' else 1, h // 2 - 1, c)
    return im


def beside(*ims):
    out = Image.new('RGBA', (sum(i.width for i in ims), ims[0].height)); x = 0
    for i in ims:
        out.paste(i, (x, 0)); x += i.width
    return out


def books(w, h, seed):
    """A row of backs, no two neighbors alike, some lower, a gap where one is out."""
    rnd = random.Random(seed); im = Image.new('RGBA', (w, h)); x = 0; last = None
    for v in range(h):
        for u in range(w):
            put(im, u, v, '#1d1a17')
    while x < w:
        wide = min(w - x, rnd.choice((1, 2, 2, 2, 3))); low = rnd.choice((0, 0, 1, 1, 2)); c = rnd.choice([k for k in ('#6b3a33', '#3f5a52', '#7a6a4a', '#4a4657', '#2f4757', '#8a7d5e', '#59432f') if k != last]); last = c
        if rnd.random() > .08:
            for u in range(wide):
                for v in range(low, h):
                    put(im, x + u, v, tone(c, (10 if u == 0 and wide > 1 else -10 if u == wide - 1 and wide > 1 else 0) + rnd.randint(-2, 2)))
            if wide > 1:
                for u in range(wide):
                    put(im, x + u, low + 1, tone(BRASS, -8))
        x += wide
    return im


# ------------------------------------------------------------------------------------------------ the hall
hall = F.sheet('hall', 64)
hall.put('drawer', drawers(10, 3, WALNUT, 101, 1)); hall.put('pendulum', art('''
    dddddddddd
    dggggggggd
    dgkkkkkkgd
    dgkkbkkkgd
    dgkkbkkkgd
    dgkkbkkkgd
    dgkkbkkkgd
    dgkkbkkkgd
    dgkBBkkkgd
    dgkBBkkkgd
    dgkkkkkkgd
    dggggggggd
    dddddddddd''', {'d': tone(WALNUT, -20), 'g': tone(WALNUT, 14), 'k': '#1c2322', 'b': BRASS, 'B': tone(BRASS, 24)}))
hall.put('dial', art('''
    wwwwwwwwwwww
    wwwbbbbbbwww
    wwbccccccbww
    wbccckccccbw
    wbccckccccbw
    wbccckkkccbw
    wbccccccccbw
    wbcccccccbww
    wwbccccccbww
    wwwbbbbbbwww''', {'w': tone(WALNUT, 8), 'b': BRASS, 'c': '#cfc9b0', 'k': PENCIL}))


def old_glass():
    """A mirror whose silver has gone at the edges: gray-green, and a pale shape in it that is nobody in particular."""
    rnd = random.Random(103); im = flat(10, 12, '#6f827c', 103, 4)
    for y in range(12):
        for x in range(10):
            if min(x, 9 - x, y, 11 - y) < 1 and rnd.random() < .5:
                put(im, x, y, '#3b403a')
    for x, y in ((4, 4), (5, 4), (4, 5), (5, 5), (3, 7), (4, 7), (5, 7), (6, 7), (3, 8), (4, 8), (5, 8), (6, 8), (3, 9), (6, 9)):
        put(im, x, y, '#87968f')
    return im


hall.put('mirror', old_glass())


def lake_picture():
    im = flat(12, 10, '#8b9a98', 105, 3); rnd = random.Random(105)
    for x in range(12):
        top = 4 - (x * 7 % 5 == 0) - (x in (2, 3, 8))
        for y in range(top, 6):
            put(im, x, y, tone('#3d5144', rnd.randint(-4, 4)))
        for y in range(6, 10):
            put(im, x, y, tone('#4d656b', rnd.randint(-5, 5)))
    for x, y in ((5, 8), (6, 7), (7, 8), (5, 9), (6, 8), (7, 9)):
        put(im, x, y, '#5a4c3f')
    return im


def boat_picture():
    im = flat(12, 10, '#6b7f78', 106, 3)
    for x in range(2, 10):
        put(im, x, 6, '#5a3d28'); put(im, x, 5, '#7a5638' if x in (2, 9) else '#2b2f2c')
    for x in range(3, 9):
        put(im, x, 7, '#4b6059')
    return im


def shade_picture():
    im = flat(12, 10, '#c0b896', 107, 3)
    for y, (x0, x1) in enumerate(((5, 7), (4, 8), (4, 8), (3, 8), (4, 8), (5, 7), (4, 8), (3, 9)), 1):
        for x in range(x0, x1):
            put(im, x, y, '#24282a')
    return im


hall.put('picture_a', lake_picture()); hall.put('picture_b', boat_picture()); hall.put('picture_c', shade_picture())


def legs(x0, z0, x1, z1, top, wide=2, m='walnut_y', foot=0):
    return [b(x, foot, z, x + wide, top, z + wide, m) for x in (x0, x1 - wide) for z in (z0, z1 - wide)]


@piece('table')
def table():
    return 'hall', legs(1, 1, 15, 15, 11.4) + [b(2, 8, 2, 14, 11.4, 14, 'walnut_x'), b(3, 8.2, 1.4, 13, 11.2, 2, 'walnut_x', 'hall', north='@drawer'), b(0, 11.4, 0, 16, 13, 16, 'walnut_x', up='walnut_top')]


@piece('hall_table')
def hall_table():
    return 'hall', legs(1, 4, 15, 15.6, 11.4, 1.6) + [b(1.6, 9, 4.6, 14.4, 11.4, 15.4, 'walnut_x'), b(3, 9, 4.2, 13, 11.4, 4.6, 'walnut_x', 'hall', north='@drawer'), b(1.4, 3, 5, 14.6, 4, 15.4, 'walnut_x', up='walnut_top'), b(0, 11.4, 3, 16, 13, 16, 'walnut_x', up='walnut_top'),
                                                      b(4, 4, 7, 9, 5.4, 13, 'hide'), b(4.4, 5.4, 7.4, 8.8, 6.6, 12.6, 'green'), b(11, 4, 8.6, 13.6, 7, 11.2, 'porcelain')]


@piece('clock_low')
def clock_low():
    return 'hall', [b(1.6, 0, 3.6, 14.4, 3, 16, 'walnut_x'), b(3, 3, 5, 13, 16, 16, 'walnut_y', 'hall', north='@pendulum')]


@piece('clock_high')
def clock_high():
    return 'hall', [b(3, 0, 5, 13, 2, 16, 'walnut_y'), b(2, 2, 4, 14, 12, 16, 'walnut_y', 'hall', north='@dial'), b(1.2, 12, 3.2, 14.8, 13.4, 16, 'walnut_x', up='walnut_top'), b(3, 13.4, 4.6, 13, 14.6, 16, 'walnut_x', up='walnut_top'), b(7, 14.6, 6, 9, 16.4, 8, 'brass')]


@piece('mirror')
def mirror():
    return 'hall', [b(2, 1, 15, 14, 15, 16, 'walnut_y'), b(3, 2, 14.7, 13, 14, 15, None, 'hall', north='@mirror'), b(2, 14, 14.4, 14, 15.4, 15, 'brass'), b(2, .8, 14.4, 14, 1.8, 15, 'walnut_x'), b(2, 1.8, 14.4, 3, 14, 15, 'walnut_y'), b(13, 1.8, 14.4, 14, 14, 15, 'walnut_y')]


def framed(name):
    return 'hall', [b(1.2, 2.2, 15, 14.8, 13.8, 16, 'walnut_x'), b(2, 3, 14.7, 14, 13, 15, None, 'hall', north='@' + name), b(1.2, 13, 14.4, 14.8, 13.8, 15, 'walnut_x'), b(1.2, 2.2, 14.4, 14.8, 3, 15, 'walnut_x'), b(1.2, 3, 14.4, 2, 13, 15, 'walnut_y'), b(14, 3, 14.4, 14.8, 13, 15, 'walnut_y')]


for name in ('picture_a', 'picture_b', 'picture_c'):
    F.pieces[name] = (lambda n: lambda: framed(n))(name)


def coats(turn):
    hooks = [b(7.4, 21, z0, 8.6, 22.2, z1, 'walnut_x') for z0, z1 in ((2.6, 7), (9, 13.4))] + [b(x0, 21, 7.4, x1, 22.2, 8.6, 'walnut_x') for x0, x1 in ((2.6, 7), (9, 13.4))]
    hooks += [b(x, 22, z, x + 1, 24, z + 1, 'brass') for x, z in ((7.5, 2.6), (7.5, 12.4), (2.6, 7.5), (12.4, 7.5))]
    coat = [b(9.4, 6, 5, 14, 21, 11, 'green'), b(9, 4, 4.4, 14.6, 8, 11.6, 'green'), b(10, 10, 3.6, 13, 20, 5, 'green'), b(10, 9, 11, 13, 20, 12.4, 'green'), b(3, 22.4, 5.6, 7, 23, 10.4, 'hide'), b(3.8, 23, 6.4, 6.4, 25.4, 9.6, 'hide')]
    out = hooks + coat
    if turn:
        for e in out:
            e['rotation'] = {'origin': [8, 16, 8], 'axis': 'y', 'angle': 22.5}
    return [b(3, 0, 7, 13, 1.4, 9, 'walnut_x'), b(7, 0, 3, 9, 1.6, 13, 'walnut_x'), b(7, 1.4, 7, 9, 25, 9, 'walnut_y'), b(6.4, 25, 6.4, 9.6, 26.4, 9.6, 'brass')] + out


F.pieces['coatrack'] = lambda: coats(False)
F.pieces['coatrack_lit'] = lambda: coats(True)


def ash_tray():
    """A low glass one, a rest in its rim at each corner, a cigarette laid in one of them and gone to ash."""
    e = [b(5, -3, 5, 11, -2.4, 11, 'glass'), b(5.8, -2.4, 5.8, 10.2, -2, 10.2, 'ash')]
    for lo, hi in (((5, 5), (11, 5.8)), ((5, 10.2), (11, 11)), ((5, 5.8), (5.8, 10.2)), ((10.2, 5.8), (11, 10.2))):
        e.append(b(lo[0], -2.4, lo[1], hi[0], -1.3, hi[1], 'glass'))
    return e + [b(8.4, -1.3, 4.2, 9, -.7, 7.4, 'linen'), b(8.4, -1.3, 7.4, 9, -.7, 8.6, 'ash')]


def bowl(moved=False):
    e = [b(5, -3, 5, 11, -2, 11, 'porcelain')]
    for lo, hi in (((4, 4), (12, 5)), ((4, 11), (12, 12)), ((4, 5), (5, 11)), ((11, 5), (12, 11))):
        e.append(b(lo[0], -2.4, lo[1], hi[0], .4, hi[1], 'porcelain'))
    d = 1.4 if moved else 0
    return e + [b(6 + d, -2, 6, 9.4 + d, -1.2, 7, 'brass'), b(8 - d, -2, 7.6, 8.8 - d, -1.1, 10.6, 'tin'), b(5.6 + d, -1.4, 8, 7 + d, -.8, 9.4, 'brass'), b(7, -1.2, 6.6, 7.7, -.7, 9.8, 'tin')]


F.pieces['key_bowl'] = lambda: bowl()
F.pieces['key_bowl_lit'] = lambda: bowl(True)
F.pieces['ash_tray'] = ash_tray


def half_door(open_):
    """The left half of a paneled door, split down its middle from top to bottom."""
    e = [b(0, 0, 13.6, 4, 32, 15.6, 'walnut_y')]
    for y, (w, h) in enumerate(((6.4, 5), (7.4, 4), (5.6, 6), (6.8, 3), (7.8, 5), (6, 4), (7, 5))):
        y0 = sum(k for _, k in ((6.4, 5), (7.4, 4), (5.6, 6), (6.8, 3), (7.8, 5), (6, 4), (7, 5))[:y]); e.append(b(4, y0, 13.8, w, y0 + h, 15.4, 'walnut_y'))
    e += [b(1, 3, 13.2, 4.4, 13, 13.8, 'walnut_x'), b(1, 18, 13.2, 4.4, 29, 13.8, 'walnut_x'), b(0, 5, 13, .8, 8, 16, 'brass'), b(0, 24, 13, .8, 27, 16, 'brass')]
    if open_:
        for p in [q for k in e for q in (k if isinstance(k, list) else [k])]:
            p['rotation'] = {'origin': [0, 16, 14], 'axis': 'y', 'angle': -45}
    return e


F.pieces['half_door'] = lambda: half_door(False)
F.pieces['half_door_lit'] = lambda: half_door(True)


def lit(boxes):
    for e in boxes:
        e['neoforge_data'] = {'block_light': 15, 'sky_light': 15}
    return boxes


def sconce(on):
    glass = [b(5.4, 8, 6.4, 10.6, 13, 11.6, 'glow' if on else 'glass'), b(6.2, 6.8, 7.2, 9.8, 8, 10.8, 'glow' if on else 'glass')]
    return [b(6, 3, 15, 10, 13, 16, 'brass'), b(7, 5, 14, 9, 7, 15, 'brass'), b(7.4, 5.4, 8.4, 8.6, 6.4, 14, 'brass'), b(6.6, 5.6, 7.6, 9.4, 6.8, 10.4, 'brass')] + (lit(glass) if on else glass)


F.pieces['lamp'] = lambda: sconce(False)
F.pieces['lamp_lit'] = lambda: sconce(True)


def pendant(on):
    glass = [b(6.2, 2.4, 6.2, 9.8, 5.6, 9.8, 'glow' if on else 'glass')]
    return [b(7.6, 10, 7.6, 8.4, 16, 8.4, 'iron'), b(6.4, 8.4, 6.4, 9.6, 10, 9.6, 'brass'), b(4.6, 6.8, 4.6, 11.4, 8.4, 11.4, 'enamel'), b(2.8, 5.4, 2.8, 13.2, 6.8, 13.2, 'enamel', down='porcelain')] + (lit(glass) if on else glass)


F.pieces['bulb'] = lambda: pendant(False)
F.pieces['bulb_lit'] = lambda: pendant(True)


@piece('candle')
def candle():
    return [b(4.6, -3, 4.6, 11.4, -2.2, 11.4, 'brass'), b(6.6, -2.2, 6.6, 9.4, -1.4, 9.4, 'brass'), b(7, -1.4, 7, 9, 5, 9, 'linen'), b(6.8, 1, 6.6, 7.4, 4.2, 7.2, 'linen'), b(11.4, -2.6, 7.4, 12.8, -1, 8.6, 'brass')] + lit([b(7.5, 5, 7.5, 8.5, 7.6, 8.5, 'glow')])


# ------------------------------------------------------------------------------------------------ the dining room
dining = F.sheet('dining', 64)
dining.put('doors', beside(door(8, 9, WALNUT, 111, 'right'), door(8, 9, WALNUT, 112, 'left'))); dining.put('rows', drawers(16, 9, WALNUT, 113, 3, 3))


@piece('chair')
def chair():
    return legs(2, 2, 14, 14, 7, 1.8) + [b(1.8, 7, 1.8, 14.2, 8.2, 14.2, 'walnut_x'), b(2.4, 8.2, 2.2, 13.6, 9.6, 13, 'red'), b(2, 8.2, 13, 3.8, 19, 14.4, 'walnut_y'), b(12.2, 8.2, 13, 14, 19, 14.4, 'walnut_y'), b(3.8, 16.6, 13.2, 12.2, 19, 14.2, 'walnut_x'),
                                         b(3.8, 10.6, 13.4, 12.2, 11.8, 14, 'walnut_x'), b(5.4, 11.8, 13.4, 6.6, 16.6, 14, 'walnut_y'), b(7.4, 11.8, 13.4, 8.6, 16.6, 14, 'walnut_y'), b(9.4, 11.8, 13.4, 10.6, 16.6, 14, 'walnut_y')] + \
        [b(x, y, z, x + .7, y + .7, z + .7, 'bead') for x, y, z in ((2.3, 9.6, 3), (12.8, 9.6, 5.6), (6.2, 9.6, 11.6), (9.7, 9.6, 2.6), (3, 19, 13.3), (10.6, 19, 13.6), (1.2, 7.4, 9), (13.7, 14.2, 12.4), (7.7, 17.4, 12.6), (1.3, 3, 2.6), (14, 5, 12.8))]


def cloth(corner=False):
    e = [b(0, 12, 0, 16, 13, 16, 'linen', up='linen_top'), b(0, 7.6, 0, 16, 12, .5, 'linen'), b(3, 6.8, 0, 6, 7.6, .5, 'linen'), b(10, 7, 0, 14, 7.6, .5, 'linen')]
    if corner:
        e += [b(0, 7.6, .5, .5, 12, 16, 'linen'), b(0, 6.4, 0, 2, 7.6, .5, 'linen'), b(0, 6.4, .5, .5, 7.6, 2, 'linen'), b(1.6, 0, 1.6, 4, 12, 4, 'walnut_y')]
    return e


F.pieces['dining_corner'] = lambda: cloth(True)
F.pieces['dining_side'] = lambda: cloth()


@piece('dining_laid')
def dining_laid():
    return cloth() + [b(5, 13, 2.2, 11, 13.5, 8.2, 'porcelain'), b(5.8, 13.5, 3, 10.2, 13.9, 7.4, 'porcelain'), b(6.8, 13.9, 3.8, 9.2, 14.8, 6.6, 'red'), b(12, 13, 2.6, 12.7, 13.3, 7.8, 'tin'), b(3.2, 13, 2.6, 3.9, 13.3, 7.8, 'tin'), b(2, 13, 3, 2.6, 13.3, 7.4, 'tin'),
                      b(3, 13, 9.4, 4.8, 13.4, 11.2, 'glass'), b(3.5, 13.4, 9.9, 4.3, 14.6, 10.7, 'glass'), b(2.9, 14.6, 9.3, 4.9, 17, 11.3, 'glass')]


def sideboard(front, top, left=False, right=False):
    x0, x1 = (.8 if right else 0), (15.2 if left else 16); feet = [b(x, 0, z, x + 2, 1.8, z + 2, 'walnut_y') for x in ([13] if left else [1] if right else []) for z in (4.6, 13.6)]
    return 'dining', [b(x0, 1.8, 4.4, x1, 11.4, 16, 'walnut_y'), b(x0, 2.2, 4, x1, 11.2, 4.4, None, 'dining', north='@' + front), b(0, 11.4, 3.4, 16, 13, 16, 'walnut_x', up='walnut_top')] + feet + top


F.pieces['sideboard_left'] = lambda: sideboard('doors', [b(5, 13, 7, 11, 14, 13, 'porcelain'), b(4.4, 14, 6.4, 11.6, 17, 13.6, 'porcelain'), b(5.2, 17, 7.2, 10.8, 18, 12.8, 'porcelain'), b(7.4, 18, 9.4, 8.6, 19, 10.6, 'brass'), b(3.2, 15, 9, 4.4, 16.2, 11, 'porcelain'), b(11.6, 15, 9, 12.8, 16.2, 11, 'porcelain')], left=True)
F.pieces['sideboard'] = lambda: sideboard('rows', [b(2, 13, 6, 14, 13.5, 14, 'tin'), b(4, 13.5, 8, 7, 17.4, 11, 'glass'), b(4.8, 17.4, 8.8, 6.2, 19.4, 10.2, 'glass'), b(9, 13.5, 7.4, 10.6, 15.6, 9, 'glass'), b(10.8, 13.5, 10.4, 12.4, 15.6, 12, 'glass')])
F.pieces['sideboard_right'] = lambda: sideboard('doors', [b(x, 13, z, x + 2.8, 13.8, z + 2.8, 'brass') for x, z in ((4, 9), (9.4, 10))] + [b(x + .9, 13.8, z + .9, x + 1.9, 17.6, z + 1.9, 'brass') for x, z in ((4, 9), (9.4, 10))] + [b(x + .7, 17.6, z + .7, x + 2.1, 21 - x / 4, z + 2.1, 'linen') for x, z in ((4, 9), (9.4, 10))], right=True)


# ------------------------------------------------------------------------------------------------ the study
study = F.sheet('study', 64)
for i, name in enumerate(('books_a', 'books_b', 'books_c', 'books_d')):
    study.put(name, books(14, 6, 121 + i))
study.put('pedestal', drawers(12, 10, WALNUT, 126, 3)); study.put('long', drawers(16, 3, WALNUT, 127, 1, 4))


def globe_map():
    rnd = random.Random(128); im = flat(16, 8, '#4e6b72', 128, 3)
    for cx, cy, rx, ry in ((3, 3, 2.4, 2), (4, 6, 1.4, 1.6), (9, 3, 2.6, 1.8), (10, 5.6, 1.4, 1.8), (13.6, 5, 1.6, 1.2)):
        for y in range(8):
            for x in range(16):
                if ((x - cx) / rx) ** 2 + ((y - cy) / ry) ** 2 < 1 + rnd.uniform(-.2, .2):
                    put(im, x, y, tone('#8f8a5f', rnd.randint(-8, 6)))
    return im


study.put('world', globe_map())


def shelves(a, c, high=False, out=False):
    e = [b(0, 0, 7, 1, 16, 16, 'walnut_y'), b(15, 0, 7, 16, 16, 16, 'walnut_y'), b(1, 0, 14.6, 15, 16, 16, 'walnut_x'), b(1, 0, 7.4, 15, 1, 14.6, 'walnut_x'), b(1, 7.6, 7.4, 15, 8.6, 14.6, 'walnut_x'), b(1, 15.2, 7.4, 15, 16, 14.6, 'walnut_x')]
    e += [b(1, 1, 8.4, 15, 7, 14.6, None, 'study', north='@' + a, up='linen'), b(1, 8.6, 8.4, 15, 14.6, 14.6, None, 'study', north='@' + c, up='linen')]
    if high:
        e.append(b(-.4, 16, 6.4, 16.4, 17.6, 16, 'walnut_x', up='walnut_top'))
    if out:
        e += [b(4, 9.4, 2.4, 8, 10, 8.4, 'hide'), b(8, 9.4, 2.4, 12, 10, 8.4, 'hide'), b(4.3, 10, 2.7, 8, 10.7, 8.1, 'linen'), b(8, 10, 2.7, 11.7, 10.7, 8.1, 'linen')]
    return 'study', e


for name, spec in {'books_low_a': ('books_a', 'books_b'), 'books_low_b': ('books_c', 'books_a'), 'books_high_a': ('books_d', 'books_c', True), 'books_high_b': ('books_b', 'books_d', True)}.items():
    F.pieces[name] = (lambda s: lambda: shelves(*s))(spec)
    F.pieces[name + '_lit'] = (lambda s: lambda: shelves(s[0], s[1], len(s) > 2, True))(spec)


def desk(part_):
    """The sitter's side is the front; the back is closed down to the floor."""
    top = [b(0 if part_ != 'right' else .4, 11.4, .6, 16 if part_ != 'left' else 15.6, 13, 16, 'walnut_x', up='walnut_top')]
    if part_ == 'mid':
        return 'study', top + [b(0, 8.4, 1.6, 16, 11.4, 14.6, 'walnut_x', 'study', north='@long'), b(0, 1, 14.6, 16, 11.4, 15.4, 'walnut_x'), b(2.4, 13, 3, 13.6, 13.3, 11.6, 'green'), b(5, 13.3, 4.4, 10.4, 13.6, 9.6, 'linen'), b(12, 13, 12.4, 14, 14.6, 14.4, 'glass'), b(9, 13.6, 4, 9.6, 14, 8.4, 'brass')]
    x0, x1 = (3, 15) if part_ == 'left' else (1, 13); end = (15, 0, 1.6, 15.4, 11.4, 15.4) if part_ == 'left' else (.6, 0, 1.6, 1, 11.4, 15.4)
    return 'study', top + [b(x0, 1, 1.6, x1, 11.4, 15.4, 'walnut_y', 'study', north='@pedestal'), b(*end, 'walnut_y'), b(x0 + .6, 0, 2.4, x1 - .6, 1, 14.6, 'walnut_x')] + ([b(0, 1, 14.6, 3, 11.4, 15.4, 'walnut_x')] if part_ == 'left' else [b(13, 1, 14.6, 16, 11.4, 15.4, 'walnut_x')])


for name, p in (('desk_left', 'left'), ('desk', 'mid'), ('desk_right', 'right')):
    F.pieces[name] = (lambda q: lambda: desk(q))(p)


@piece('armchair')
def armchair():
    return legs(2, 2, 14, 14.6, 3, 2) + [b(1.6, 3, 2, 14.4, 6.6, 15, 'hide'), b(3.6, 6.6, 1.6, 12.4, 8.8, 12, 'hide'), b(1, 3.6, 2, 3.6, 11.4, 13, 'hide'), b(12.4, 3.6, 2, 15, 11.4, 13, 'hide'), b(1.6, 6.6, 12, 14.4, 19, 15, 'hide'), b(1.2, 11.4, 9.6, 3, 17.4, 13, 'hide'), b(13, 11.4, 9.6, 14.8, 17.4, 13, 'hide'),
                                         b(4.4, 8.8, 9.6, 11.6, 14, 12, 'green')]


@piece('desk_chair')
def desk_chair():
    """It turns on its foot: four short legs, an iron stem, a leather seat between two arms."""
    e = [b(7, 1.8, 7, 9, 6.6, 9, 'iron'), b(2, .5, 7.2, 14, 1.8, 8.8, 'walnut_x'), b(7.2, .5, 2, 8.8, 1.8, 7.2, 'walnut_x'), b(7.2, .5, 8.8, 8.8, 1.8, 14, 'walnut_x')] + [b(x, 0, z, x + 1.2, .5, z + 1.2, 'brass') for x, z in ((2.2, 7.4), (12.6, 7.4), (7.4, 2.2), (7.4, 12.6))]
    e += [b(2.6, 6.6, 2.4, 13.4, 8, 13.4, 'walnut_x'), b(3.4, 8, 3, 12.6, 9.2, 12.4, 'hide'), b(2, 13, 4.6, 3.6, 14.2, 13.6, 'walnut_x'), b(12.4, 13, 4.6, 14, 14.2, 13.6, 'walnut_x'), b(2.4, 8, 5, 3.4, 13, 6, 'walnut_y'), b(12.6, 8, 5, 13.6, 13, 6, 'walnut_y')]
    return e + [b(x, 8, 12.4, x + 1, 16, 13.2, 'walnut_y') for x in (2.6, 5, 7.5, 10, 12.4)] + [b(2, 16, 12, 14, 18.4, 13.8, 'walnut_x')]


@piece('globe')
def globe():
    return 'study', legs(3.4, 3.4, 12.6, 12.6, 6, 1.2) + [b(3, 6, 3, 13, 7, 13, 'walnut_x', up='walnut_top'), b(7.4, 7, 7.4, 8.6, 8.4, 8.6, 'brass'), b(4.6, 9.6, 4.6, 11.4, 15, 11.4, None, 'study', north='@world', south='@world', east=('@world', 8, 0), west=('@world', 6, 0), up='enamel', down='enamel'),
                                                         b(5.6, 8.4, 5.6, 10.4, 9.6, 10.4, 'enamel'), b(5.6, 15, 5.6, 10.4, 16.2, 10.4, 'enamel'), b(11.6, 8.6, 7.6, 12.4, 16, 8.4, 'brass'), b(8, 16.2, 7.6, 12.4, 17, 8.4, 'brass')]


# ------------------------------------------------------------------------------------------------ the lounge
lounge = F.sheet('lounge', 32)


def still(face):
    """Fruit on a table. Later the same fruit has been put another way, and it looks back."""
    im = flat(14, 13, '#33483d', 131, 3); rnd = random.Random(131)

    def round_(cx, cy, r, c):
        for y in range(13):
            for x in range(14):
                d = ((x - cx) ** 2 + (y - cy) ** 2) ** .5
                if d <= r:
                    put(im, x, y, tone(c, round(16 - 10 * (x - cx + y - cy) / r) + rnd.randint(-3, 3)))
    for y in range(9, 13):
        for x in range(14):
            put(im, x, y, tone('#6b5138', rnd.randint(-4, 4) - (12 if y == 9 else 0)))
    if face:
        round_(7, 6, 5, '#b89458'); round_(4.6, 4.6, 1.3, '#2b2430'); round_(9.4, 4.6, 1.3, '#2b2430'); round_(7, 6.6, 1, '#a4562f')
        for x, y in ((4, 8), (5, 9), (6, 9), (7, 9), (8, 9), (9, 9), (10, 8)):
            put(im, x, y, '#4b2320')
    else:
        round_(4, 7.4, 2.6, '#b89458'); round_(3.6, 4.6, 1.2, '#b89458'); round_(9, 8, 2.1, '#a4562f'); round_(11.6, 9.4, 1.2, '#2b2430'); round_(6.8, 9.8, 1.2, '#2b2430')
        put(im, 9, 5, '#3c2c1e'); put(im, 4, 3, '#3c2c1e')
    return im


lounge.put('still', still(False)); lounge.put('still_face', still(True))


def painting(face):
    return 'lounge', [b(0, 0.4, 15, 16, 15.6, 16, 'walnut_x'), b(1, 1.4, 14.6, 15, 14.4, 15, None, 'lounge', north='@still_face' if face else '@still'), b(0, 14.4, 14.2, 16, 15.6, 15, 'brass'), b(0, .4, 14.2, 16, 1.4, 15, 'brass'), b(0, 1.4, 14.2, 1, 14.4, 15, 'brass'), b(15, 1.4, 14.2, 16, 14.4, 15, 'brass')]


F.pieces['painting'] = lambda: painting(False)
F.pieces['painting_lit'] = lambda: painting(True)


def cloth_table(corner=False):
    e = [b(0, 8, 1.6, 16, 11.6, 16, 'walnut_x'), b(0, 11.6, 2.6, 16, 12.4, 16, 'felt'), b(0, 11, 0, 16, 13.6, 2.6, 'walnut_x', up='walnut_top'), b(0, 12.4, 2.6, 16, 13.3, 3.4, 'felt')]
    if corner:
        # The rails stop short of the corner, and the pocket hangs between them.
        e = [b(1.6, 8, 1.6, 16, 11.6, 16, 'walnut_x'), b(2.6, 11.6, 2.6, 16, 12.4, 16, 'felt'), b(4, 11, 0, 16, 13.6, 2.6, 'walnut_x', up='walnut_top'), b(0, 11, 4, 2.6, 13.6, 16, 'walnut_y', up='walnut_top'), b(4.4, 12.4, 2.6, 16, 13.3, 3.4, 'felt'), b(2.6, 12.4, 4.4, 3.4, 13.3, 16, 'felt'),
             b(0, 11, 0, 4, 13.7, 1, 'brass'), b(0, 11, 1, 1, 13.7, 4, 'brass'), b(1, 8.6, 1, 4, 12.5, 4, 'black'), b(3, 0, 3, 7, 8, 7, 'walnut_y'), b(2.4, 1, 2.4, 7.6, 2.4, 7.6, 'walnut_x')]
    return e


F.pieces['pool_corner'] = lambda: cloth_table(True)
F.pieces['pool_side'] = lambda: cloth_table()


def rack(toward):
    """Half of the triangle: the table's middle line is the seam, and the point of it looks to the east or the west of the piece."""
    e = cloth_table(); colors = ('ball_yellow', 'ball_red', 'ball_blue', 'black', 'ball_red', 'ball_yellow', 'ball_blue', 'ball_red', 'ball_yellow'); n = 0
    for i in range(5):
        x = 8 + toward * (3 - i * 1.35)
        for j in range(i + 1):
            off = (j - i / 2) * 1.5
            if off > .01:
                continue
            z1 = 16 if abs(off) < .01 else 16 + off + .65; e.append(b(x - .65, 12.4, 16 + off - .65, x + .65, 13.7, z1, colors[n % 9])); n += 1
    return e


F.pieces['pool_rack_left'] = lambda: rack(1)
F.pieces['pool_rack_right'] = lambda: rack(-1)
F.pieces['pool_cue'] = lambda: cloth_table() + [b(7.35, 12.4, 9.35, 8.65, 13.7, 10.65, 'porcelain'), b(2, 13.6, 1, 16, 14.3, 1.7, 'oak_x')]
F.pieces['pool_cue_lit'] = lambda: cloth_table() + [b(2, 13.6, 1, 16, 14.3, 1.7, 'oak_x')]


def sofa(left=False, right=False):
    x0, x1 = (3 if right else 0), (13 if left else 16)
    e = [b(x0 if right else 0, 2, 2.4, x1 if left else 16, 6, 15, 'green'), b(x0 + .2, 6, 1.8, x1 - .2, 8.6, 11.4, 'green', up='green_top'), b(x0, 6, 11.4, x1, 16, 15, 'green', up='green_top'), b(x0 + .4, 8.6, 10, x1 - .4, 14.6, 11.4, 'green')]
    for side, x in ((left, 13), (right, 0)):
        if side:
            e += [b(x, 1.6, 1.4, x + 3, 11, 15, 'green'), b(x - .3, 11, 1, x + 3.3, 12.6, 15, 'green', up='green_top'), b(x + .6, 0, 2.4, x + 2.4, 1.6, 4.2, 'walnut_y'), b(x + .6, 0, 12.6, x + 2.4, 1.6, 14.4, 'walnut_y')]
    return e


F.pieces['sofa_left'] = lambda: sofa(left=True) + [b(8, 8.6, 7.4, 12.6, 13, 10, 'red')]
F.pieces['sofa_mid'] = lambda: sofa()
F.pieces['sofa_right'] = lambda: sofa(right=True)


def mantel(things):
    return [b(0, 0, 10.6, 16, 1.6, 16, 'walnut_x', up='walnut_top'), b(0, -2.4, 12.6, 16, 0, 16, 'walnut_x')] + things


F.pieces['mantel_left'] = lambda: mantel([b(6, 1.6, 12, 9, 2.4, 15, 'brass'), b(7, 2.4, 13, 8, 7, 14, 'brass'), b(6.8, 7, 12.8, 8.2, 10.6, 14.2, 'linen')])
F.pieces['mantel'] = lambda: mantel([b(4.6, 1.6, 12, 11.4, 2.6, 15.6, 'walnut_x'), b(5.4, 2.6, 12.4, 10.6, 8, 15.4, 'walnut_y'), b(6.2, 3.6, 12, 9.8, 7.2, 12.4, 'porcelain'), b(7.8, 5.2, 11.8, 8.2, 6.8, 12, 'iron'), b(6.8, 5.2, 11.8, 8.2, 5.6, 12, 'iron')])
F.pieces['mantel_right'] = lambda: mantel([b(7, 1.6, 12, 10.6, 6, 15.4, 'enamel'), b(7.8, 6, 12.8, 9.8, 7.4, 14.6, 'enamel'), b(8.2, 7.4, 13, 8.7, 13, 13.5, 'card'), b(9.2, 7.4, 13.8, 9.7, 11.6, 14.3, 'card')])


@piece('hearth')
def hearth():
    """A firebox in the wall: brick on three sides, the back black, a fire that burns on under water."""
    return [b(0, 0, 14.6, 16, 16, 16, 'black', south='brick'), b(0, 0, 0, 2, 16, 14.6, 'brick'), b(14, 0, 0, 16, 16, 14.6, 'brick'), b(2, 13.4, 0, 14, 16, 14.6, 'brick'), b(2, 0, 0, 14, 1, 14.6, 'brick'), b(3.6, 1, 4, 4.4, 5, 12, 'iron'), b(11.6, 1, 4, 12.4, 5, 12, 'iron'), b(3.6, 2.4, 5, 12.4, 3.2, 5.8, 'iron'),
            b(3, 3.2, 6, 13, 5.4, 8.4, 'log'), b(3.6, 3.2, 8.8, 12.6, 5.2, 11, 'log'), b(4.4, 5.2, 7, 11.4, 7, 9.4, 'log')] + lit([b(3, 3.6, 8.4, 13, 13, 8.4, None, north='flame', south='flame', only=['north', 'south']), b(8, 4, 5, 8, 12, 12, None, east='flame', west='flame', only=['east', 'west'])])


@piece('log_basket')
def log_basket():
    """Split birch, stacked, and none of it floating."""
    e = [b(2, 0, 3, 14, 1, 13, 'wicker'), b(2, 1, 3, 14, 6, 4, 'wicker'), b(2, 1, 12, 14, 6, 13, 'wicker'), b(2, 1, 4, 3, 7.4, 12, 'wicker'), b(13, 1, 4, 14, 7.4, 12, 'wicker'), b(1.6, 6, 2.6, 14.4, 7, 4.2, 'wicker'), b(1.6, 6, 11.8, 14.4, 7, 13.4, 'wicker')]
    return e + [b(x0, y, z, x1, y + 2.8, z + 2.8, 'birch', east='oak_y', west='oak_y') for x0, x1, y, z in ((3.2, 12.8, 3, 4.4), (3.4, 12.4, 3.2, 8.6), (3, 12.6, 5.6, 6.4), (1, 14.2, 7.2, 4.2), (2.2, 15.2, 7.4, 8.8), (1.8, 13.8, 9.8, 6.2))]


@piece('cue_rack')
def cue_rack():
    e = [b(1, 14, 14.8, 15, 16.4, 16, 'walnut_x'), b(1, -2, 13.4, 15, -.4, 16, 'walnut_x')]
    for x, low in ((2.4, 0), (5, .6), (10.2, 0), (12.8, .4)):
        e += [b(x, -.4, 14, x + .9, 11, 14.9, 'oak_y'), b(x + .1, 11, 14.1, x + .8, 21 - low, 14.8, 'cream')]
    return e


# ------------------------------------------------------------------------------------------------ the kitchen
kitchen = F.sheet('kitchen', 64)
kitchen.put('two_doors', beside(door(8, 10, CREAM, 141, 'right'), door(8, 10, CREAM, 142, 'left'))); kitchen.put('three', drawers(16, 10, CREAM, 143, 3, 3)); kitchen.put('isl', drawers(16, 10, CREAM, 144, 2, 3)); kitchen.put('one', drawers(10, 3, CREAM, 145, 1, 3))


def glazed():
    """A cupboard's two doors with panes in them, plates and glasses behind."""
    im = Image.new('RGBA', (16, 16)); rnd = random.Random(146)
    for y in range(16):
        for x in range(16):
            edge = x % 8 in (0, 7) or y in (0, 15) or y == 8; put(im, x, y, tone(CREAM, (-24 if x % 8 == 7 or y == 15 else 4) + rnd.randint(-2, 2)) if edge else tone('#2c3532', rnd.randint(-3, 3)))
    for x, y in ((2, 6), (3, 5), (4, 5), (5, 6), (3, 6), (4, 6), (10, 5), (10, 6), (10, 7), (12, 5), (12, 6), (12, 7), (14, 6), (14, 7), (2, 13), (3, 13), (4, 13), (5, 13), (2, 14), (5, 14), (10, 12), (11, 12), (12, 12), (11, 13), (11, 14), (13, 14)):
        put(im, x, y, tone(PORCELAIN, rnd.randint(-26, -10)))
    knob(im, 7, 11, BRASS); knob(im, 8, 11, BRASS)
    return im


def oven(left):
    im = metal('#33393a', 147 + left).crop((0, 0, 16, 10)); base = '#33393a'
    if left:
        inset(im, 2, 1, 14, 5, base); inset(im, 2, 5, 14, 9, base); knob(im, 12, 2, TIN); knob(im, 12, 6, TIN)
        for x in (4, 6, 8, 10):
            put(im, x, 7, '#a24a26')
    else:
        inset(im, 1, 1, 15, 9, base)
        for x in range(4, 12):
            put(im, x, 2, tone(TIN, 6)); put(im, x, 3, tone(base, -30))
    return im


kitchen.put('glazed', glazed()); kitchen.put('fire_door', oven(True)); kitchen.put('oven_door', oven(False))


def icebox(high):
    im = flat(14, 15 if high else 14, '#b7bcb0', 149 + high, 3); base = '#b7bcb0'; inset(im, 0, 0, 14, im.height, base)
    for y in range(6 if not high else 5, 11 if not high else 11):
        put(im, 11, y, tone(TIN, 24)); put(im, 12, y, tone(TIN, -30))
    if high:
        for x in range(4, 9):
            put(im, x, 3, tone(TIN, -6))
    return im


kitchen.put('icebox_low', icebox(False)); kitchen.put('icebox_high', icebox(True))


def island(left=False, right=False, out=False):
    x0, x1 = (1.4 if right else 0), (14.6 if left else 16)
    e = [b(x0, 1.2, 1.6, x1, 11.2, 14.4, 'cream', 'kitchen', north='@isl', south='@two_doors'), b(x0 + (.6 if right else 0), 0, 2.4, x1 - (.6 if left else 0), 1.2, 13.6, 'walnut_x'), b(0, 11.2, 0, 16, 13, 16, 'marble')]
    if out:
        e += [b(3, 7.4, -3, 13, 7.9, 1.6, 'oak_x'), b(3, 7.9, -3, 13, 10.4, -2.4, 'cream', 'kitchen', north='@one'), b(3, 7.9, -2.4, 3.5, 10, 1.6, 'oak_x'), b(12.5, 7.9, -2.4, 13, 10, 1.6, 'oak_x'), b(5, 7.9, -2, 5.8, 8.4, 1.4, 'tin'), b(7, 7.9, -1.8, 7.8, 8.4, 1.4, 'tin'), b(9.4, 7.9, -2, 10.2, 8.4, 1.4, 'tin')]
    return 'kitchen', e


for name, k in (('island_left', {'left': True}), ('island_mid', {}), ('island_right', {'right': True})):
    F.pieces[name] = (lambda q: lambda: island(**q))(k)
    F.pieces[name + '_lit'] = (lambda q: lambda: island(**q, out=True))(k)


def counter(front, top=None):
    return 'kitchen', [b(0, 1.2, 2, 16, 11.4, 16, 'cream', 'kitchen', north='@' + front), b(0, 0, 3, 16, 1.2, 16, 'walnut_x')] + (top if top is not None else [b(0, 11.4, .8, 16, 13, 16, 'marble')]) + [b(0, 13, 15, 16, 16, 16, 'marble')]


F.pieces['counter_door'] = lambda: counter('two_doors')
F.pieces['counter_drawers'] = lambda: counter('three', [b(0, 11.4, .8, 16, 13, 16, 'marble'), b(3, 13, 5, 7, 18.4, 9, 'porcelain'), b(3.6, 18.4, 5.6, 6.4, 19.2, 8.4, 'oak_x'), b(9, 13, 6, 12.4, 16.6, 9.4, 'porcelain'), b(9.6, 16.6, 6.6, 11.8, 17.4, 8.8, 'oak_x')])


@piece('sink')
def sink():
    return counter('two_doors', [b(0, 11.4, .8, 16, 13, 3.6, 'marble'), b(0, 11.4, 12.4, 16, 13, 16, 'marble'), b(0, 11.4, 3.6, 2, 13, 12.4, 'marble'), b(14, 11.4, 3.6, 16, 13, 12.4, 'marble'), b(2, 11.41, 3.6, 14, 11.6, 12.4, 'tin'), b(7.4, 11.6, 7.4, 8.6, 11.7, 8.6, 'iron'),
                                 b(7.4, 13, 13.2, 8.6, 18, 14.4, 'tin'), b(7.4, 17, 8.6, 8.6, 18, 13.2, 'tin'), b(7.6, 16, 8.6, 8.4, 17, 9.4, 'tin'), b(4.6, 13, 13.2, 6, 15, 14.4, 'tin'), b(10, 13, 13.2, 11.4, 15, 14.4, 'tin')])


@piece('cupboard')
def cupboard():
    return 'kitchen', [b(0, 0, 7.6, 16, 16, 16, 'cream', 'kitchen', north='@glazed'), b(0, 16, 7, 16, 17, 16, 'cream')]


def range_(left):
    top = [b(2, 13, 4, 8, 13.4, 10, 'iron'), b(9, 13, 4, 14, 13.4, 9, 'iron')]
    kettle = [b(3, 13.4, 5, 7, 16.4, 9, 'enamel'), b(3.6, 16.4, 5.6, 6.4, 17.2, 8.4, 'enamel'), b(7, 14.4, 6.6, 8.6, 15.4, 7.4, 'enamel'), b(4, 17.2, 6.6, 6, 18.8, 7.4, 'iron')] if left else [b(9.4, 13.4, 4.4, 13.6, 16, 8.6, 'tin'), b(13.6, 15, 6, 17, 15.7, 7, 'walnut_x')]
    return 'kitchen', [b(0, 1.6, 1, 16, 11.6, 16, 'iron', 'kitchen', north='@fire_door' if left else '@oven_door'), b(0, 11.6, 0, 16, 13, 16, 'iron'), b(0, 8.8, -.6, 16, 9.6, .2, 'tin'), b(1, 0, 2, 3, 1.6, 4, 'iron'), b(13, 0, 2, 15, 1.6, 4, 'iron')] + top + kettle


F.pieces['range_left'] = lambda: range_(True)
F.pieces['range_right'] = lambda: range_(False)
F.pieces['icebox_low'] = lambda: ('kitchen', [b(1, 1, 3, 15, 16, 16, 'porcelain'), b(1, 1.6, 2, 15, 15.6, 3, 'porcelain', 'kitchen', north='@icebox_low'), b(2, 0, 4, 14, 1, 15, 'iron')])
F.pieces['icebox_high'] = lambda: ('kitchen', [b(1, 0, 3, 15, 15.4, 16, 'porcelain'), b(1, 0, 2, 15, 15, 3, 'porcelain', 'kitchen', north='@icebox_high'), b(2, 15.4, 3.6, 14, 16.4, 16, 'porcelain')])


def beaver(tipped):
    """Porcelain, a hand high, holes in the top of its head."""
    e = [b(6, -3, 6, 10, 1.4, 10.4, 'porcelain'), b(5.6, -3, 5.2, 7.4, -1.8, 7, 'oak_x'), b(8.6, -3, 5.2, 10.4, -1.8, 7, 'oak_x'), b(6.4, 1.4, 5, 9.6, 4.4, 9, 'porcelain'), b(7, 1.6, 4, 9, 3, 5, 'porcelain'), b(7.5, .9, 4.2, 8.5, 1.6, 4.7, 'cream'), b(7.6, 2.6, 3.8, 8.4, 3.2, 4.2, 'black'),
         b(6.6, 3, 4.8, 7.1, 3.6, 5.1, 'black'), b(8.9, 3, 4.8, 9.4, 3.6, 5.1, 'black'), b(6, 4, 6.4, 7, 5.2, 7.4, 'oak_x'), b(9, 4, 6.4, 10, 5.2, 7.4, 'oak_x'), b(6.8, -3, 10.4, 9.2, -2.2, 14, 'oak_x'), b(7.4, 4.4, 6.6, 7.8, 4.6, 7, 'black'), b(8.2, 4.4, 7.2, 8.6, 4.6, 7.6, 'black')]
    if tipped:
        for p in e:
            p['rotation'] = {'origin': [8, -3, 5], 'axis': 'x', 'angle': -22.5}
    return e


F.pieces['beaver'] = lambda: beaver(False)
F.pieces['beaver_lit'] = lambda: beaver(True)


# ------------------------------------------------------------------------------------------------ upstairs
bedroom = F.sheet('bedroom', 64)
bedroom.put('door_l', door(7, 14, WALNUT, 151, 'right', 1)); bedroom.put('door_r', door(7, 14, WALNUT, 152, 'left', 1)); bedroom.put('high_l', door(7, 13, WALNUT, 153, 'right', 1)); bedroom.put('high_r', door(7, 13, WALNUT, 154, 'left', 1))


def toys():
    """Two shelves of them: a bear, blocks, a boat, a ball; a drum, a top, books and a tin car."""
    im = art('''
        ................
        ...bb.bb........
        ...bbbbb....w...
        ...bkbkb....ww..
        ...bbbbb....www.
        ..bbyyybb...h...
        ..b.yyy.b.hhhhhh
        ....bbb....hhhh.
        ................
        .rrrr......g....
        .wwww..y...ggg..
        .r.r.r.yy.gggggg
        .wwwwwryyygkggkg
        .rrrrrryyy.k..k.''', {'b': '#8a6a44', 'k': PENCIL, 'y': '#c2a048', 'w': LINEN, 'h': '#7b3b36', 'r': '#a2443a', 'g': '#4f7a6b'})
    return im


bedroom.put('toys', toys())


@piece('stool')
def stool():
    return legs(3.4, 3.4, 12.6, 12.6, 6.4, 1.4) + [b(3, 6.4, 3, 13, 7.6, 13, 'walnut_x'), b(3.2, 7.6, 3.2, 12.8, 9.2, 12.8, 'green', up='green_top'), b(2.8, 5, 2.8, 13.2, 7.8, 3.2, 'green'), b(2.8, 5, 12.8, 13.2, 7.8, 13.2, 'green'), b(2.8, 5, 3.2, 3.2, 7.8, 12.8, 'green'), b(12.8, 5, 3.2, 13.2, 7.8, 12.8, 'green')]


def curtains(high, left):
    """One half of a pair at a window two wide and two high, hanging as straight as in a room with air in it. Tied back half way down."""
    m = lambda x0, y0, z0, x1, y1, z1, what: b(x0, y0, z0, x1, y1, z1, what) if left else b(16 - x1, y0, z0, 16 - x0, y1, z1, what)
    if high:
        return [m(0, 13.6, 13.4, 17.4, 14.8, 14.6, 'brass'), m(17.4, 13.2, 13, 18.6, 15.2, 15, 'brass')] + [m(x, 13.2, 13, x + .8, 15.2, 15, 'brass') for x in (4.4, 8.2, 12, 15)] + \
            [m(3.4, 5, 13.2, 7, 13.4, 14.4, 'curtain'), m(7, 0, 12.8, 10.6, 13.4, 14.2, 'curtain'), m(10.6, 0, 13.2, 13.6, 13.4, 14.6, 'curtain'), m(13.6, 0, 12.8, 16.6, 13.4, 14.2, 'curtain'), m(4.6, 0, 13.2, 7, 5, 14.4, 'curtain')]
    return [m(8, 9, 13, 11, 16, 14.4, 'curtain'), m(11, 7, 12.8, 14, 16, 14.2, 'curtain'), m(14, 7, 13.2, 16.6, 16, 14.6, 'curtain'), m(11, 5.4, 12.6, 16.8, 7, 14.8, 'brass'), m(10.4, -2, 13, 13.6, 5.4, 14.4, 'curtain'), m(13.6, -2, 12.8, 16.6, 5.4, 14.2, 'curtain')]


for high in (False, True):
    for side in ('left', 'right'):
        F.pieces[f'curtain_{"high" if high else "low"}_{side}'] = (lambda h, s: lambda: curtains(h, s == 'left'))(high, side)


def bed(part_, left, dent=False):
    """Two cells wide and two long, foot to the front. The left half's outer side is to the east."""
    out = (15.2, 16) if left else (0, .8); low = .7 if dent else 0; e = [b(0, 2.4, 1.4 if part_ == 'foot' else 0, 16, 5, 16 if part_ == 'foot' else 14.6, 'walnut_x')]
    if part_ == 'head':
        e += [b(0, 5, 0, 16, 8.6, 14.6, 'linen', up='linen_top'), b(0, 0, 14.6, 16, 18, 16, 'walnut_y'), b(0, 18, 14.2, 16, 19.4, 16, 'walnut_x', up='walnut_top'), b(2, 8.6, 8.4, 14, 11.2, 13.8, 'linen', up='linen_top'), b(0, 8.6 - low, 0, 16, 9.6 - low, 7, 'quilt'), b(0, 8.8 - low, 5.6, 16, 10 - low, 7.4, 'linen'),
              b(out[0], 3, 0, out[1], 9 - low, 7, 'quilt'), b(13.4 if left else .8, 0, 13, 15.2 if left else 2.6, 2.4, 14.6, 'walnut_y')]
    else:
        e += [b(0, 5, 1.4, 16, 8.6 - low, 16, 'linen'), b(0, 8.6 - low, 1.4, 16, 9.6 - low, 16, 'quilt'), b(0, 0, 0, 16, 11, 1.4, 'walnut_y'), b(0, 11, -.3, 16, 12.2, 1.7, 'walnut_x', up='walnut_top'), b(out[0], 3, 1.4, out[1], 9 - low, 16, 'quilt')]
    return e


for part_ in ('head', 'foot'):
    for side in ('left', 'right'):
        F.pieces[f'bed_{part_}_{side}'] = (lambda p, s: lambda: bed(p, s == 'left'))(part_, side)
        F.pieces[f'bed_{part_}_{side}_lit'] = (lambda p, s: lambda: bed(p, s == 'left', True))(part_, side)


def small_bed(head, dent=False):
    low = .7 if dent else 0
    if head:
        return [b(2, 2.4, 0, 14, 4.6, 14.6, 'oak_x'), b(2.2, 4.6, 0, 13.8, 7.6, 14.6, 'linen', up='linen_top'), b(1.6, 0, 14.6, 14.4, 13.4, 16, 'oak_y'), b(3.6, 7.6, 9, 12.4, 9.8, 13.8, 'linen', up='linen_top'), b(1.8, 7.6 - low, 0, 14.2, 8.4 - low, 7.4, 'small_quilt'), b(1.8, 4, 0, 2.2, 7.6 - low, 7.4, 'small_quilt'), b(13.8, 4, 0, 14.2, 7.6 - low, 7.4, 'small_quilt'),
                b(4, 7.6, 10.4, 6.2, 11.4, 12, 'hide'), b(3.8, 11.4, 10.2, 6.4, 13.4, 12.2, 'hide')]
    return [b(2, 2.4, 1.4, 14, 4.6, 16, 'oak_x'), b(2.2, 4.6, 1.4, 13.8, 7.6 - low, 16, 'linen'), b(1.6, 0, 0, 14.4, 9.6, 1.4, 'oak_y'), b(1.8, 7.6 - low, 1.4, 14.2, 8.4 - low, 16, 'small_quilt'), b(1.8, 4, 1.4, 2.2, 7.6 - low, 16, 'small_quilt'), b(13.8, 4, 1.4, 14.2, 7.6 - low, 16, 'small_quilt')]


F.pieces['small_bed_head'] = lambda: small_bed(True)
F.pieces['small_bed_head_lit'] = lambda: small_bed(True, True)
F.pieces['small_bed_foot'] = lambda: small_bed(False)
F.pieces['small_bed_foot_lit'] = lambda: small_bed(False, True)


def wardrobe(high, ajar=False):
    e = [b(0, 0, 4, 1, 16, 16, 'walnut_y'), b(15, 0, 4, 16, 16, 16, 'walnut_y'), b(1, 0, 14.6, 15, 16, 16, 'walnut_y')]
    l, r = ('high_l', 'high_r') if high else ('door_l', 'door_r'); y0, y1 = (0, 13) if high else (2, 16)
    e += [b(1, 13, 4, 15, 14, 14.6, 'walnut_x'), b(-.4, 14, 3, 16.4, 16, 16, 'walnut_x', up='walnut_top')] if high else [b(0, 0, 3.6, 16, 2, 16, 'walnut_x')]
    # Whoever stands before it has the east on their left.
    doors = [b(8, y0, 3.2, 15, y1, 4, 'walnut_y', 'bedroom', north='@' + l), b(1, y0, 3.2, 8, y1, 4, 'walnut_y', 'bedroom', north='@' + r)]
    if ajar:
        for d, x, a in ((doors[0], 15, 45), (doors[1], 1, -45)):
            d['rotation'] = {'origin': [x, 8, 4], 'axis': 'y', 'angle': a}
        e += [b(4, 0 if not high else 0, 6.4, 7, 15 if not high else 10, 12, 'black'), b(9, 1 if not high else 0, 7, 12, 15 if not high else 10, 12.4, 'green')] + ([b(1, 11, 8.6, 15, 12, 9.6, 'brass')] if high else [])
    return 'bedroom', e + doors + ([] if high else [b(1, 15, 4, 15, 16, 14.6, 'walnut_x', up='walnut_top')])


F.pieces['wardrobe'] = lambda: wardrobe(False)
F.pieces['wardrobe_lit'] = lambda: wardrobe(False, True)
F.pieces['wardrobe_high'] = lambda: wardrobe(True)
F.pieces['wardrobe_high_lit'] = lambda: wardrobe(True, True)


@piece('dress')
def dress():
    """Black, long, and nobody in it: straps, a waist, and a skirt that widens in folds down past the cell it hangs in."""
    return [b(6, 13, 6.6, 7, 16, 7.6, 'black'), b(9, 13, 6.6, 10, 16, 7.6, 'black'), b(6, 13, 8.8, 7, 16, 9.6, 'black'), b(9, 13, 8.8, 10, 16, 9.6, 'black'), b(5, 7, 6, 11, 13, 10, 'black'), b(5.4, 4.6, 6.3, 10.6, 7, 9.7, 'black'), b(4.4, 1, 5.4, 11.6, 4.6, 10.6, 'black'), b(3.6, -4, 4.6, 12.4, 1, 11.4, 'black'),
            b(3, -8, 4, 7, -4, 12, 'black'), b(7, -7.4, 3.7, 10, -4, 12.3, 'black'), b(10, -8, 4, 13, -4, 12, 'black'), b(5, -4, 4.2, 6, 1, 11.8, 'black'), b(9, -4, 4.2, 10, 1, 11.8, 'black')]


@piece('toy_chest')
def toy_chest():
    return [b(1, 0, 4, 15, 7.4, 15, 'oak_x'), b(.6, 7.4, 3.6, 15.4, 9, 15.4, 'oak_x'), b(1, 0, 3.6, 2.6, 7.4, 4, 'brass'), b(13.4, 0, 3.6, 15, 7.4, 4, 'brass'), b(7, 5.6, 3.2, 9, 8, 3.6, 'brass'), b(3, 9, 6, 9, 10, 9, 'red'), b(4, 10, 7.2, 8, 10.6, 7.8, 'oak_x'), b(5.8, 10.6, 7.4, 6.2, 14, 7.8, 'oak_y'), b(6.2, 11, 7.5, 8.6, 13.6, 7.7, 'linen'),
            b(11, 9, 8, 13.4, 11.4, 10.4, 'ball_blue')]


@piece('toy_shelf')
def toy_shelf():
    return 'bedroom', [b(0, 0, 9, 1, 15, 16, 'oak_y'), b(15, 0, 9, 16, 15, 16, 'oak_y'), b(1, 0, 15, 15, 15, 16, 'oak_x'), b(1, 0, 9.4, 15, 1, 15, 'oak_x'), b(1, 7, 9.4, 15, 8, 15, 'oak_x'), b(0, 15, 8.6, 16, 16, 16, 'oak_x'), b(0, 1, 12, 16, 15, 12, None, 'bedroom', north='@toys', only=['north'])]


@piece('rocking_horse')
def rocking_horse():
    e = [b(4.4, 0, 3, 5.4, 1, 13, 'oak_x'), b(10.6, 0, 3, 11.6, 1, 13, 'oak_x'), b(4.4, .8, 1, 5.4, 1.8, 3.4, 'oak_x'), b(10.6, .8, 1, 11.6, 1.8, 3.4, 'oak_x'), b(4.4, .8, 12.6, 5.4, 1.8, 15, 'oak_x'), b(10.6, .8, 12.6, 11.6, 1.8, 15, 'oak_x'), b(4.4, 1, 7.4, 11.6, 1.8, 8.6, 'oak_x')]
    e += [b(x, 1, z, x + 1.2, 6.4, z + 1.2, 'cream') for x in (5.2, 9.6) for z in (4.4, 10.8)]
    return e + [b(5.6, 6, 4, 10.4, 9.6, 12.4, 'cream'), b(5.4, 9.6, 6.4, 10.6, 10.4, 10, 'red'), b(6.6, 9, 2.6, 9.4, 13.4, 5, 'cream'), b(6.8, 12, -.4, 9.2, 14.4, 4, 'cream'), b(6.7, 13.4, 3.6, 9.3, 15.4, 5.4, 'hide'), b(7.6, 9.6, 4.8, 8.4, 14, 5.8, 'hide'), b(7.4, 5, 12.4, 8.6, 9.4, 13.4, 'hide'), b(4.8, 11.4, 2.8, 11.2, 12.2, 3.6, 'oak_x')]


@piece('banister')
def banister():
    e = [b(0, 0, 7, 16, 1.4, 9, 'walnut_x'), b(0, 12.6, 6.4, 16, 14.4, 9.6, 'walnut_x', up='walnut_top')]
    for x in (1.4, 5.4, 9.4, 13.4):
        e += [b(x, 1.4, 7.4, x + 1.2, 12.6, 8.6, 'walnut_y'), b(x - .4, 5.4, 7, x + 1.6, 7.4, 9, 'walnut_y')]
    return e


# ------------------------------------------------------------------------------------------------ whole in one cell
# What stood in the rooms until 0.4.830, and in houses built out of these pieces since: each has to look right alone.
F.pieces['sofa'] = lambda: sofa(left=True, right=True)
F.pieces['island'] = lambda: island(left=True, right=True)
F.pieces['island_lit'] = lambda: island(left=True, right=True, out=True)


def plain_bed(dent=False):
    low = .7 if dent else 0
    return [b(0, 2.4, 0, 16, 5, 16, 'walnut_x'), b(0, 5, 0, 16, 8.6 - low, 16, 'linen'), b(0, 8.6 - low, 0, 16, 9.6 - low, 16, 'quilt')] + [b(x, 0, z, x + 2, 2.4, z + 2, 'walnut_y') for x in (0, 14) for z in (0, 14)]


F.pieces['bed'] = lambda: plain_bed()
F.pieces['bed_lit'] = lambda: plain_bed(True)


@piece('red_runner')
def red_runner():
    return [b(0, 0, 0, 16, 1, 16, 'red', up='runner')]


def bar_table(moved=False):
    e = [b(2, 8, 2, 14, 11.6, 14, 'walnut_x'), b(2.4, 11.6, 2.4, 13.6, 12.4, 13.6, 'felt'), b(2.4, 11, 0, 13.6, 13.6, 2.4, 'walnut_x', up='walnut_top'), b(2.4, 11, 13.6, 13.6, 13.6, 16, 'walnut_x', up='walnut_top'), b(0, 11, 2.4, 2.4, 13.6, 13.6, 'walnut_y', up='walnut_top'), b(13.6, 11, 2.4, 16, 13.6, 13.6, 'walnut_y', up='walnut_top')]
    e += [b(x, 11, z, x + 2.4, 13.8, z + 2.4, 'brass', up='black') for x in (0, 13.6) for z in (0, 13.6)] + [b(x, 0, z, x + 2.6, 8, z + 2.6, 'walnut_y') for x in (2.4, 11) for z in (2.4, 11)]
    e += [b(x, 12.4, z, x + 1.3, 13.7, z + 1.3, m) for x, z, m in ((5.4, 9.6, 'ball_red'), (7.4, 11, 'ball_yellow'), (10.2, 8.8, 'ball_blue'), (8.6, 7.4, 'black'))]
    return e if moved else e + [b(6.4, 12.4, 4.6, 7.7, 13.7, 5.9, 'porcelain')]


F.pieces['pool_table'] = lambda: bar_table()
F.pieces['pool_table_lit'] = lambda: bar_table(True)


# ------------------------------------------------------------------------------------------------ under the roof
@piece('trunk')
def trunk():
    return [b(1, 0, 3, 15, 8, 14, 'hide'), b(.8, 8, 2.8, 15.2, 11, 14.2, 'hide'), b(1.8, 11, 3.8, 14.2, 11.8, 13.2, 'hide')] + [b(x, 0, 2.6, x + 1.6, 11.2, 14.4, 'oak_y') for x in (3, 11.4)] + [b(6.8, 6.4, 2.2, 9.2, 9, 3, 'brass'), b(.6, 0, 2.6, 2, 1.6, 4, 'brass'), b(14, 0, 2.6, 15.4, 1.6, 4, 'brass')]


@piece('cartons')
def cartons():
    return [b(1, 0, 4, 11, 8, 14, 'card'), b(5.6, 8, 4, 6.4, 8.1, 14, 'linen'), b(2, 8, 5, 9.6, 14, 12, 'card'), b(5.4, 14, 5, 6.2, 14.1, 12, 'linen'), b(11.4, 0, 2, 15.6, 5, 8, 'card'), b(13.2, 5, 2, 13.8, 5.1, 8, 'linen')]


@piece('cradle')
def cradle():
    return [b(2, 0, 2, 14, 1.2, 3.4, 'oak_x'), b(2, 0, 12.6, 14, 1.2, 14, 'oak_x'), b(3, 1.2, 2.4, 13, 2.4, 13.6, 'oak_x'), b(2.6, 2.4, 2, 3.8, 8, 14, 'oak_y'), b(12.2, 2.4, 2, 13.4, 8, 14, 'oak_y'), b(3.8, 2.4, 2, 12.2, 8, 3, 'oak_y'), b(3.8, 2.4, 13, 12.2, 14, 14, 'oak_y'), b(2.6, 8, 10, 3.8, 14, 14, 'oak_y'), b(12.2, 8, 10, 13.4, 14, 14, 'oak_y'),
            b(2.6, 14, 9.6, 13.4, 15, 14, 'oak_x'), b(3.8, 2.4, 3, 12.2, 5, 13, 'linen'), b(3.8, 5, 3, 12.2, 5.8, 9.4, 'small_quilt')]


@piece('frames')
def frames():
    tilt = {'origin': [8, 0, 15], 'axis': 'x', 'angle': 22.5}
    return [b(1, 0, 13.4, 12, 14, 14.4, 'walnut_x', spin=tilt, north='card'), b(5, 0, 11.8, 15, 11, 12.8, 'brass', spin=tilt, north='card'), b(2, 0, 10.4, 9, 8, 11.2, 'walnut_x', spin=tilt, north='card')]


# ------------------------------------------------------------------------------------------------ below
below = F.sheet('below', 64)


CHALK = '#c3c7b4'


def marks(seed):
    """Chalk on stone: a line, a scrawl beside it, a line a little lower."""
    rnd = random.Random(seed); im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y in (rnd.randint(2, 5), rnd.randint(10, 13)):
        x0, n = rnd.randint(1, 3), rnd.randint(6, 9)
        for x in range(x0, x0 + n):
            put(im, x, y, tone(CHALK, rnd.randint(-14, 8)))
        put(im, x0, y - 1, CHALK); put(im, x0, y + 1, CHALK)
        for x in range(x0 + n + 1, 15):
            put(im, x, y - (x % 3 != 1) + rnd.choice((0, 0, 1)), tone(CHALK, -34))
    return im


for i, name in enumerate(('marks_a', 'marks_b', 'marks_c')):
    below.put(name, marks(161 + i)); F.pieces[name] = (lambda n: lambda: ('below', [b(0, 0, 15.9, 16, 16, 16, None, 'below', north='@' + n, only=['north'])]))(name)


def slats(z0, z1, y, n, m='cedar_x'):
    wide = (z1 - z0) / n
    return [b(0, y, z0 + i * wide, 16, y + 1.2, z0 + (i + 1) * wide - .6, m) for i in range(n)]


@piece('sauna_bench')
def sauna_bench():
    """A step, the bench over it, slats to lean on."""
    return slats(1, 6, 4.6, 2) + slats(6.4, 15, 9.8, 3) + [b(x, 0, 1.6, x + 1.4, 4.6, 5.4, 'cedar_y') for x in (2, 12.6)] + [b(x, 0, 7, x + 1.4, 9.8, 14.6, 'cedar_y') for x in (2, 12.6)] + [b(0, y, 14.8, 16, y + 2.2, 15.8, 'cedar_x') for y in (13, 17)]


def sauna_door(open_):
    # Open, it stands along the side it hangs from, clear of the doorway.
    at = (lambda x0, y0, x1, y1, d0, d1: (16 - d1 - (0 if d1 <= 2 else 0), y0, x0, 16 - d0, y1, x1)) if open_ else (lambda x0, y0, x1, y1, d0, d1: (x0, y0, 16 - d1, x1, y1, 16 - d0))
    e = [b(*at(0, 0, 16, 18, .4, 2), 'cedar_y'), b(*at(0, 18, 4, 28, .4, 2), 'cedar_y'), b(*at(12, 18, 16, 28, .4, 2), 'cedar_y'), b(*at(0, 28, 16, 32, .4, 2), 'cedar_y'), b(*at(4, 18, 12, 28, .9, 1.5), 'glass'), b(*at(1, 5, 15, 7, 2, 2.6), 'cedar_x'), b(*at(1, 14, 15, 16, 2, 2.6), 'cedar_x'), b(*at(13, 10, 14.4, 20, 2, 3.4), 'oak_y')]
    return e


F.pieces['sauna_door'] = lambda: sauna_door(False)
F.pieces['sauna_door_lit'] = lambda: sauna_door(True)


@piece('sauna_stove')
def sauna_stove():
    return [b(2, 0, 3, 4, 2, 5, 'iron'), b(12, 0, 3, 14, 2, 5, 'iron'), b(2, 0, 13, 4, 2, 15, 'iron'), b(12, 0, 13, 14, 2, 15, 'iron'), b(1.4, 2, 2.4, 14.6, 12, 15.6, 'iron'), b(3, 4, 1.8, 13, 9, 2.4, 'iron'), b(11, 6, 1.2, 12, 7.4, 1.8, 'brass'), b(1, 12, 2, 15, 13, 16, 'iron'), b(2, 12.6, 3, 14, 14.6, 15, 'ember_stones'), b(4, 14.6, 5, 9, 16, 11, 'ember_stones'), b(8, 14.6, 8, 12.6, 15.6, 13, 'ember_stones')] \
        + lit([b(4, 4.6, 1.7, 10, 5, 1.8, 'flame', only=['north']), b(4, 5.8, 1.7, 10, 6.2, 1.8, 'flame', only=['north'])])


@piece('sauna_bucket')
def sauna_bucket():
    e = [b(4.6, 0, 4.6, 11.4, .8, 11.4, 'cedar_x')]
    for lo, hi in (((4, 4), (12, 5)), ((4, 11), (12, 12)), ((4, 5), (5, 11)), ((11, 5), (12, 11))):
        e.append(b(lo[0], 0, lo[1], hi[0], 7.4, hi[1], 'cedar_y'))
    return e + [b(3.7, 2, 3.7, 12.3, 2.8, 12.3, 'tin'), b(3.7, 5.4, 3.7, 12.3, 6.2, 12.3, 'tin'), b(7.5, 3, 8, 8.5, 13.4, 9, 'oak_y', spin={'origin': [8, 3, 8.5], 'axis': 'z', 'angle': 22.5})]


@piece('pool_ladder')
def pool_ladder():
    """Two bent rails over the coping behind it, and the rungs down into the water."""
    e = []
    for x in (3, 11.8):
        e += [b(x, -14, 12.6, x + 1.2, 24, 13.8, 'tin'), b(x, 22.8, 13.8, x + 1.2, 24, 21, 'tin'), b(x, 16, 19.8, x + 1.2, 22.8, 21, 'tin')]
    return e + [b(4.2, y, 12.4, 11.8, y + 1, 14.2, 'tin') for y in (-12, -6, 0, 6, 12)]


@piece('lounger_head')
def lounger_head():
    back = {'origin': [8, 5, 6], 'axis': 'x', 'angle': -22.5}
    return [b(2, 5, 0, 3, 6, 7, 'tin'), b(13, 5, 0, 14, 6, 7, 'tin'), b(2, 0, 2, 3, 5, 3, 'tin'), b(13, 0, 2, 14, 5, 3, 'tin')] + [b(3, 5.4, z, 13, 5.9, z + 1.6, 'linen') for z in (.4, 2.6, 4.8)] + [b(2, 5, 6, 3, 6, 17, 'tin', spin=back), b(13, 5, 6, 14, 6, 17, 'tin', spin=back)] + [b(3, 5.4, z, 13, 5.9, z + 1.6, 'linen', spin=back) for z in (6.6, 8.8, 11, 13.2, 15.2)]


@piece('lounger_foot')
def lounger_foot():
    return [b(2, 5, 1, 3, 6, 16, 'tin'), b(13, 5, 1, 14, 6, 16, 'tin'), b(3, 5, 1, 13, 6, 2, 'tin'), b(2, 0, 2.4, 3, 5, 3.4, 'tin'), b(13, 0, 2.4, 14, 5, 3.4, 'tin')] + [b(3, 5.4, z, 13, 5.9, z + 1.6, 'linen') for z in (2.4, 4.6, 6.8, 9, 11.2, 13.4)] + [b(3.4, 5.9, 8, 12.6, 6.8, 14, 'red')]


# ------------------------------------------------------------------------------------------------ walls, floors, the red stair
PAPER, PANEL = '#6f7a62', '#4c5a4e'


def paper(top=False, look=0):
    """Stripes a shade apart with a sprig in every other one; a cornice over it at the ceiling. In further looks it is brown with damp, which has run down from
    the ceiling where that is near, or a strip of it has come off the wall."""
    rnd = random.Random(171); im = Image.new('RGBA', (16, 16)); sprig = {(2, 2), (1, 3), (3, 3), (2, 4), (2, 5), (10, 10), (9, 11), (11, 11), (10, 12), (10, 13)}
    for y in range(16):
        for x in range(16):
            c = tone(PAPER, (-7 if x % 8 in (6, 7) else 3 if x % 8 == 5 else 0) + rnd.randint(-2, 2)); put(im, x, y, mix(c, '#9a9568', .75) if (x, y) in sprig else c)
    damp = '#5b5a3c'
    if top and look:
        for x, end in zip(range(2, 14), ((0, 1, 4, 2, 7, 5, 9, 8, 3, 5, 2, 1), (3, 5, 2, 6, 3, 1, 0, 2, 4, 1, 3, 0))[look - 1]):
            for y in range(5, 5 + end):
                looks.tint(im, x, y, damp, .42 if y < 3 + end else .24)
    elif look == 1:
        im = looks.spot(im, (7, 8), 5.5, 188, damp, .42)
    elif look == 2:
        im = looks.spot(looks.spot(im, (11, 5), 3, 186, damp, .36), (5, 11), 3.4, 190, damp, .44)
    elif look == 3:
        # The strip hangs down from the lower edge of the bare plaster, its pale back outward, and throws a little shadow.
        for y, x0, x1, c, much in ((3, 9, 10, '#8b9080', .5), (4, 8, 10, '#8b9080', .6), (5, 8, 11, '#8b9080', .65), (6, 8, 11, '#8b9080', .65), (7, 9, 11, '#8b9080', .6),
                                   (8, 8, 11, '#a3a488', .7), (9, 8, 12, '#a3a488', .6), (10, 9, 12, '#a3a488', .5), (11, 9, 12, '#3f4536', .6)):
            for x in range(x0, x1 + 1):
                looks.tint(im, x, y, c, much)
    if top:
        for y, k in enumerate((16, 6, -20, 10, -34)):
            for x in range(16):
                put(im, x, y, tone(PANEL, k + rnd.randint(-2, 2)))
    return im


def wainscot():
    rnd = random.Random(172); im = boards(16, 16, PANEL, 172)
    for y, k in ((0, 26), (1, 10), (2, -30)):
        for x in range(16):
            put(im, x, y, tone(PANEL, k + rnd.randint(-2, 2)))
    inset(im, 1, 4, 8, 13, PANEL); inset(im, 8, 4, 15, 13, PANEL)
    for y, k in ((13, 14), (14, 4), (15, -16)):
        for x in range(16):
            put(im, x, y, tone(PANEL, k + rnd.randint(-2, 2)))
    return im


def drift(im, seed, rows):
    """Silt that has gathered along a joint: a line of it with gaps, and a grain or two beside it."""
    rnd = random.Random(seed)
    for y, x0, x1 in rows:
        for x in range(x0, x1 + 1):
            if rnd.random() < .75:
                put(im, x, y, tone(SILT, rnd.randint(-10, 8)))
            if rnd.random() < .22:
                put(im, x, y - 1, tone(SILT, rnd.randint(-14, 0)))
    return im


def floorboards(look=0):
    """Boards four wide, their ends staggered. In further looks there is silt in the joints."""
    rnd = random.Random(173); base = '#66503b'; im = Image.new('RGBA', (16, 16)); ends = (5, 13, 9, 1)
    for i in range(4):
        lift = (-4, 5, -1, 3)[i]
        for v in range(4):
            u = 0
            while u < 16:
                run, step = rnd.randint(3, 7), rnd.randint(-3, 3)
                for k in range(u, min(16, u + run)):
                    put(im, k, i * 4 + v, tone(base, lift + step + rnd.randint(-1, 1) - (26 if v == 3 else 0) - (20 if k == ends[i] else 0)))
                u += run
    return drift(im, 174 + look, {1: ((7, 3, 9),), 2: ((11, 8, 13), (3, 2, 5))}[look]) if look else im


def plaster(look=0):
    """The ceilings. In further looks a hairline, or a brown edge where water stood before there was water everywhere."""
    im = flat(16, 16, '#8b9080', 175, 3)
    if look == 1:
        im = looks.crack(im, (4, 3), (1, 1), 11, 176, -28)
    elif look == 2:
        im = looks.spot(im, (8, 8), 5, 177, '#6f6a4c', .5, rim=True)
    return im


def tiles(light, dark, joint, seed, each=8, look=0):
    """Square tiles, each a shade of its own, with its lit edge and its shadow. In further looks there is silt in the joints, or one of them is cracked."""
    rnd = random.Random(seed); im = Image.new('RGBA', (16, 16))
    for j in range(16 // each):
        for i in range(16 // each):
            c = tone(light if (i + j) % 2 else dark, rnd.randint(-5, 5))
            for v in range(each):
                for u in range(each):
                    k = joint if u == each - 1 or v == each - 1 else tone(c, (10 if u == 0 or v == 0 else 0) + rnd.randint(-2, 2)); put(im, i * each + u, j * each + v, k)
    return drift(im, seed + 1, ((7, 5, 12), (15, 1, 5))) if look == 1 else looks.crack(im, (9, 1), (1, 1), 6, seed + 2, -30) if look == 2 else im


def coping(top):
    """The pale rounded stone along the edge of the pool, worn darker where hands and feet go over it."""
    im = flat(16, 16, '#a7ad9b', 176 + top, 3); rnd = random.Random(178 + top)
    for k in range(16):
        put(im, 15, k, '#7c8374')
        if top:
            put(im, k, 15, '#7c8374')
    if not top:
        body = tiles('#7f9282', '#6d8273', '#4c5c50', 179)
        for v in range(5, 16):
            for u in range(16):
                im.putpixel((u, v), body.getpixel((u, v)))
        for u in range(16):
            put(im, u, 4, '#6b7365')
    return speck(im, 180, ['#949a88', '#b5baa9'], .06) if top else im


KITCHEN, POOL = ('#a4a694', '#56635c', '#3c4541', 177), ('#7f9282', '#6d8273', '#4c5c50', 179)


def around():
    pictures, data = {}, {}; home = 'block/lake_rooms/'
    # 0.4.840 (docs/TILES_0_4_840.md): what stood in every square of the walls, the floors, the tiles and the sauna's boards is in one here and there. How often
    # the plain one is laid, and each of the others.
    often = {'paper': (18, 1, 1, 1), 'cornice': (14, 1, 1), 'kitchen_tile': (12, 1, 1), 'pool_tile': (12, 1, 1), 'cedar': (5, 1, 1)}
    marked = {'paper': lambda v: paper(False, v), 'cornice': lambda v: paper(True, v), 'kitchen_tile': lambda v: tiles(*KITCHEN, look=v), 'pool_tile': lambda v: tiles(*POOL, look=v),
              'cedar': lambda v: grain(CEDAR, 192 + 7 * v, 'y', joints=4, knots=v)}
    for name, weights in often.items():
        for v in range(1, len(weights)):
            pictures[f'{home}{name}_{v}'] = marked[name](v)
    every = lambda model, name, turn=None: [{'model': f'{NS}{home}{model}' + (f'_{v}' if v else ''), **({'y': turn} if turn else {}), 'weight': w} for v, w in enumerate(often[name])] \
        if name in often else {'model': NS + home + model, **({'y': turn} if turn else {})}
    for name, im in (('paper', paper()), ('cornice', paper(True)), ('wainscot', wainscot()), ('floor', floorboards()), ('ceiling', plaster()), ('kitchen_tile', tiles(*KITCHEN)), ('pool_tile', tiles(*POOL)),
                     ('coping', coping(True)), ('coping_side', coping(False)), ('cedar', grain(CEDAR, 192, 'y', joints=4, knots=0)), ('stair', grain(WALNUT, 191, 'x', knots=1)), ('stair_tread', rug('red', 'ns')), ('stair_riser', rug('red', 'ew'))):
        pictures[home + name] = im
    plain = lambda name, model: data.update({f'blockstates/lake_house_{name}.json': {'variants': {'': {'model': NS + home + model}}}})
    # A wall's lowest row is wainscot, its topmost has the cornice; a wall by itself is papered.
    rows = {'low': 'wainscot', 'middle': 'paper', 'high': 'cornice'}; brick = NS + 'block/lake_house/drowned_brick'
    for row, look in rows.items():
        ends = NS + home + ('wainscot' if row == 'low' else 'paper')
        for n in ('', *(f'_{v}' for v in range(1, len(often.get(look, (1,)))))):
            data[f'models/{home}wall_{row}{n}.json'] = {'parent': 'minecraft:block/cube_bottom_top', 'textures': {'side': NS + home + look + n, 'top': ends, 'bottom': ends}}
            data[f'models/{home}lined_{row}{n}.json'] = {'parent': 'minecraft:block/cube', 'textures': {**{f: brick for f in ('south', 'east', 'west', 'up', 'down', 'particle')}, 'north': NS + home + look + n}}
    data['blockstates/lake_house_wall.json'] = {'variants': {f'row={r}': every('wall_' + r, look) for r, look in rows.items()}}
    data['blockstates/lake_house_lined_brick.json'] = {'variants': {f'facing={f},row={r}': every('lined_' + r, look, y) for r, look in rows.items() for f, y in FACING_Y.items()}}
    # Under the boards of a floor is the ceiling of the room below.
    laid = lambda top: {'parent': 'minecraft:block/cube_bottom_top', 'textures': {'top': NS + home + top, 'bottom': NS + home + 'ceiling', 'side': NS + home + 'floor'}}
    data[f'models/{home}floor.json'] = laid('floor')
    for v in (1, 2):
        pictures[f'{home}ceiling_{v}'] = plaster(v); data[f'models/{home}floor_{v}.json'] = {**laid('floor'), 'textures': {**laid('floor')['textures'], 'bottom': NS + f'{home}ceiling_{v}'}}
        pictures[f'{home}floor_{v}'] = floorboards(v); data[f'models/{home}floor_{v + 2}.json'] = laid(f'floor_{v}')
    data['blockstates/lake_house_floor.json'] = {'variants': {'': [{'model': NS + home + 'floor' + n, 'weight': w} for n, w in (('', 14), ('_1', 1), ('_2', 1), ('_3', 1), ('_4', 1))]}}
    for name in ('kitchen_tile', 'pool_tile', 'cedar'):
        for n in ('', *(f'_{v}' for v in range(1, len(often[name])))):
            data[f'models/{home}{name}{n}.json'] = {'parent': 'minecraft:block/cube_all', 'textures': {'all': NS + home + name + n}}
    data[f'models/{home}coping.json'] = {'parent': 'minecraft:block/cube_bottom_top', 'textures': {'top': NS + home + 'coping', 'bottom': NS + home + 'pool_tile', 'side': NS + home + 'coping_side'}}
    plain('coping', 'coping')
    for block, name in (('tile', 'kitchen_tile'), ('pool_stone', 'pool_tile'), ('cedar', 'cedar')):
        data[f'blockstates/lake_house_{block}.json'] = {'variants': {'': every(name, name)}}
    # A rug lies in the floor: the board's own cell with the rug on top of it. Six pictures of its border, turned, make all sixteen.
    turned = {'n': 'e', 'e': 's', 's': 'w', 'w': 'n'}; variants = {}
    for tone_ in RUGS:
        for shape, rim in RIMS.items():
            name = f'{home}rug_{tone_}_{shape}'; pictures[name] = rug(tone_, rim); data[f'models/{name}.json'] = laid(f'rug_{tone_}_{shape}')
            for y in (0, 90, 180, 270):
                now = rim
                for _ in range(y // 90):
                    now = ''.join(turned[s] for s in now)
                key = f'east={str("e" in now).lower()},kind={tone_},north={str("n" in now).lower()},south={str("s" in now).lower()},west={str("w" in now).lower()}'
                variants.setdefault(key, {'model': NS + name, **({'y': y} if y else {})})
    assert len(variants) == 48, len(variants)
    data['blockstates/lake_house_rug.json'] = {'variants': variants}
    # The stairs: the wood of the upper one, the foundation's stone for the one behind the wardrobe, and the runner down the middle of the first.
    for name, sheet in (('stair', NS + home + 'stair'), ('silt_stair', NS + 'block/lake_house/silt_stone')):
        for shape, parent in (('straight', 'stairs'), ('inner', 'inner_stairs'), ('outer', 'outer_stairs')):
            data[f'models/{home}{name}_{shape}.json'] = {'parent': 'minecraft:block/' + parent, 'textures': {k: sheet for k in ('top', 'side', 'bottom')}}
        data[f'blockstates/lake_house_{name}.json'] = {'variants': stair_states((NS + home + name, ''))}

    def box(lo, hi, t_, uv=None):
        return {'from': list(lo), 'to': list(hi), 'faces': {f: {'texture': '#' + t_, **({'uv': uv[f]} if uv else {})} for f in (uv or ('north', 'south', 'east', 'west', 'up', 'down'))}}
    wood = [box((0, 0, 0), (16, 8, 16), 'wood')]
    runner = [box((7.5, 16, 2), (16, 16.5, 14), 'tread', {'up': [7.5, 2, 16, 14], 'north': [0, 0, 8.5, .5], 'south': [0, 0, 8.5, .5], 'west': [2, 0, 14, .5]}), box((7.5, 8.5, 2), (8, 16, 14), 'riser', {'west': [2, 0, 14, 7.5], 'north': [0, 0, .5, 7.5], 'south': [0, 0, .5, 7.5]}),
              box((-.5, 8, 2), (8, 8.5, 14), 'tread', {'up': [0, 2, 8.5, 14], 'north': [0, 0, 8.5, .5], 'south': [0, 0, 8.5, .5], 'west': [2, 0, 14, .5]}), box((-.5, 0, 2), (0, 8, 14), 'riser', {'west': [2, 8, 14, 16], 'north': [0, 0, .5, 8], 'south': [0, 0, .5, 8]})]
    shapes = {'straight': wood + [box((8, 8, 0), (16, 16, 16), 'wood')] + runner, 'inner': wood + [box((8, 8, 0), (16, 16, 16), 'wood'), box((0, 8, 8), (8, 16, 16), 'wood')], 'outer': wood + [box((8, 8, 8), (16, 16, 16), 'wood')]}
    for shape, elements in shapes.items():
        used = {f['texture'][1:] for k in elements for f in k['faces'].values()}
        data[f'models/{home}red_stair_{shape}.json'] = {'parent': 'minecraft:block/block', 'textures': {**{k: NS + home + v for k, v in (('wood', 'stair'), ('tread', 'stair_tread'), ('riser', 'stair_riser')) if k in used}, 'particle': NS + home + 'stair'}, 'elements': elements}
    data['blockstates/lake_house_red_stair.json'] = {'variants': stair_states((NS + home + 'red_stair', ''), uvlock=False)}
    return pictures, data


NAMES = {
    'coatrack': 'Coat rack', 'key_bowl': 'Key bowl', 'bulb': 'Hanging lamp', 'table': 'Side table', 'chair': 'Dining chair', 'ash_tray': 'Ashtray', 'bookcase': 'Low bookcase', 'pool_table': 'Small pool table', 'sofa': 'Green armchair', 'painting': 'Still life',
    'island': 'Marble island', 'beaver': 'Porcelain beaver', 'red_runner': 'Red runner', 'wardrobe': 'Wardrobe, lower half', 'bed': 'Bed, plain', 'sauna_bench': 'Sauna bench', 'sauna_door': 'Sauna door', 'half_door': 'Half a door', 'lamp': 'Wall lamp', 'candle': 'Candle',
    'hearth': 'Firebox', 'dress': 'Black dress', 'hall_table': 'Hall table', 'clock_low': 'Tall clock, lower half', 'clock_high': 'Tall clock, upper half', 'mirror': 'Mirror', 'picture_a': 'Picture of a lake', 'picture_b': 'Picture of a canoe', 'picture_c': 'Paper silhouette',
    'dining_corner': 'Dining table, corner', 'dining_side': 'Dining table, side', 'dining_laid': 'Dining table, a place laid', 'sideboard_left': 'Sideboard, left end', 'sideboard': 'Sideboard, middle', 'sideboard_right': 'Sideboard, right end', 'books_low_a': 'Bookcase, lower half',
    'books_low_b': 'Bookcase, lower half, other books', 'books_high_a': 'Bookcase, upper half', 'books_high_b': 'Bookcase, upper half, other books', 'desk_left': 'Desk, left end', 'desk': 'Desk, middle', 'desk_right': 'Desk, right end', 'armchair': 'Leather armchair', 'globe': 'Globe',
    'pool_corner': 'Pool table, corner', 'pool_side': 'Pool table, side', 'pool_rack_left': 'Pool table, racked balls, left half', 'pool_rack_right': 'Pool table, racked balls, right half', 'pool_cue': 'Pool table, cue ball', 'sofa_left': 'Sofa, left end', 'sofa_mid': 'Sofa, middle',
    'sofa_right': 'Sofa, right end', 'mantel_left': 'Mantel, left end', 'mantel': 'Mantel, with its clock', 'mantel_right': 'Mantel, right end', 'cue_rack': 'Cue rack', 'island_left': 'Marble island, left end', 'island_mid': 'Marble island, middle', 'island_right': 'Marble island, right end',
    'counter_door': 'Kitchen counter, doors', 'counter_drawers': 'Kitchen counter, drawers', 'sink': 'Kitchen sink', 'cupboard': 'Wall cupboard', 'range_left': 'Range, left half', 'range_right': 'Range, right half', 'icebox_low': 'Icebox, lower half', 'icebox_high': 'Icebox, upper half',
    'bed_head_left': 'Bed, left half of the head', 'bed_head_right': 'Bed, right half of the head', 'bed_foot_left': 'Bed, left half of the foot', 'bed_foot_right': 'Bed, right half of the foot', 'small_bed_head': "Child's bed, head", 'small_bed_foot': "Child's bed, foot",
    'wardrobe_high': 'Wardrobe, upper half', 'toy_chest': 'Toy chest', 'toy_shelf': 'Toy shelf', 'rocking_horse': 'Rocking horse', 'banister': 'Banister', 'trunk': 'Trunk', 'cartons': 'Cartons', 'cradle': 'Cradle', 'frames': 'Frames, turned to the wall', 'marks_a': 'Chalk marks',
    'marks_b': 'Chalk marks, lower', 'marks_c': 'Chalk marks, lower still', 'sauna_stove': 'Sauna stove', 'sauna_bucket': 'Bucket and ladle', 'pool_ladder': 'Pool ladder', 'lounger_head': 'Lounger, head', 'lounger_foot': 'Lounger, foot', 'desk_chair': 'Desk chair',
    'log_basket': 'Basket of logs', 'stool': 'Stool', 'curtain_low_left': 'Curtain, lower left', 'curtain_low_right': 'Curtain, lower right', 'curtain_high_left': 'Curtain, upper left', 'curtain_high_right': 'Curtain, upper right'}


# A bookcase one cell high is the upper half of a tall one, cornice and all.
BEFORE = {'bookcase': 'books_high_a'}


def states(kinds, models):
    variants, shown = {}, set()
    for kind in kinds:
        look = BEFORE.get(kind, kind)
        if look in models:
            shown.add(kind)
            for facing, y in FACING_Y.items():
                for moved in (False, True):
                    model = look + '_lit' if moved and look + '_lit' in models else look
                    variants[f'facing={facing},kind={kind},lit={str(moved).lower()}'] = {'model': NS + F.home + model, **({'y': y} if y else {})}
    return variants, shown


if __name__ == '__main__':
    F.write(__doc__, 'The drowned house, room by room', states, around(), {
        'lake_house_wall': 'Lake-house wallpaper', 'lake_house_lined_brick': 'Papered Drowned Brick', 'lake_house_floor': 'Lake-house floor', 'lake_house_rug': 'Rug under the lake', 'lake_house_tile': 'Kitchen tile under the lake', 'lake_house_pool_stone': 'Lake-house pool stone',
        'lake_house_coping': 'Edge of the pool', 'lake_house_cedar': 'Lake-house cedar', 'lake_house_stair': 'Lake-house stair', 'lake_house_red_stair': 'Lake-house stair with a runner', 'lake_house_silt_stair': 'Silted stair',
        **{f'piece.the_oldest_house.lake_house_rug.{k}': f'{k.capitalize()} rug' for k in RUGS}, **{f'piece.the_oldest_house.lake_house_fitting.{k}': v for k, v in NAMES.items()}})

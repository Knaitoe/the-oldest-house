#!/usr/bin/env python3
"""The Whale's old ward, drawn again (0.4.843): its walls, floors and ceiling, its furniture, the notebook and the filing cabinet.

The ward's pictures had been cut out of one large painting at thirty-two pixels to a block, twice as fine as everything beside them, and each of them was
laid whole on every box of the furniture, so that a rust stain or a torn corner of plaster stood on every table leg. Here a pixel of a picture is a pixel
of the model. The furniture is what such a ward had: steel under stove enamel, cream and green, chipped at the corners and nowhere else; drawers with
handles, seats of green oilcloth on black tube, an iron bed with a gray blanket and a pillow, a lamp behind wired glass. Walls and floors are plain where
most of them is laid, and what marks them (a crack, a scuff, a place where the paint has come off) is on further looks of the same wall.

The doors, the stair, the shelves on the walls and the banister are here too. The pictures of materials keep their names in textures/block/ward/, since the
ribbed glass and the backs of the pigeonholes are made of them as well: tools/build_whale_hospital_assets.py writes those models, and the states of the
stair and the shelves. The outlines a hand meets are in InstituteFixtureBlock, InstituteNotebookBlock and InstituteCabinetBlock. Run with '--check' to
confirm the committed files.
"""
import random
import textwrap
from PIL import Image
from boxwork import Boxwork, art, even, lifted, lying, plate, tube, weighted
from fittings import FACING_Y, put
from looks import EVERY_WAY, spot, tint
from redrawn import NS, finish, flat, mix, speck, tone

HOME = 'block/ward/'
PICTURES, SHEETS = {}, []

PAINT, PLASTER, CREAM, GREEN, IVORY = '#87957c', '#cdbfa2', '#d6cfb9', '#7f8f7d', '#d9d1c1'
STEEL, CHROME, VINYL, LAMINATE, CERAMIC = '#4d5053', '#a7acaa', '#5f6b47', '#dccba9', '#e3ddcf'


# ------------------------------------------------------------------------------------------------ what everything is made of
def picture(name, im):
    assert name not in PICTURES, name
    PICTURES[HOME + name] = im
    return im


def brushed(base, seed, spread=2):
    """Paint laid on with a wide brush: strokes a shade apart, hardly to be seen."""
    rnd = random.Random(seed); im = Image.new('RGBA', (16, 16))
    for y in range(16):
        x = -rnd.randrange(4)
        while x < 16:
            run, k = rnd.randint(3, 7), rnd.randint(-spread, spread)
            for i in range(max(0, x), min(16, x + run)):
                put(im, i, y, tone(base, k))
            x += run
    return im


def written(rows):
    """A mark written out, a sign to a pixel; it lies wholly inside its tile, since what ran out over the edge would be cut off there by a neighbor."""
    rows = textwrap.dedent(rows).strip().split('\n'); assert len(rows) == 16 and all(len(r) == 16 for r in rows), [len(r) for r in rows]
    out = {(x, y): c for y, r in enumerate(rows) for x, c in enumerate(r) if c != '.'}
    assert all(0 < x < 15 and 0 < y < 15 for x, y in out), 'a mark runs out of its tile'
    return out


def marked(im, rows, color):
    """Something on a wall or a floor: a scuff, a crack, what water left. 1 is hardly to be seen, 4 is strong."""
    im = im.copy()
    for (x, y), c in written(rows).items():
        tint(im, x, y, color, (.16, .32, .48, .66)[int(c) - 1])
    return im


def peeled(im, rows):
    """A place where the paint has come off the plaster: in shadow under its upper edge and beside its left one, and light where the paint curls away
    below; o is where a second coat has gone with it."""
    im = im.copy(); gone = written(rows)
    for (x, y), c in gone.items():
        put(im, x, y, tone(PLASTER, -36 if (x, y - 1) not in gone else -16 if (x - 1, y) not in gone or c == 'o' else (0, 3, 0, -3)[(x * 7 + y * 3) % 4]))
    for x, y in gone:
        if (x, y + 1) not in gone:
            put(im, x, y + 1, tone(PAINT, 15))
    return im


def ring(im, discs, color, rim=.42, inside=.14):
    """Water that stood in a tile and dried: a brown rim, and a little color inside it."""
    im = im.copy(); inner = {(x, y) for x in range(16) for y in range(16) if any((x + .5 - a) ** 2 + (y + .5 - b) ** 2 <= r * r for a, b, r in discs)}
    for x, y in inner:
        tint(im, x, y, color, rim if any((x + a, y + b) not in inner for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1))) else inside)
    return im


def tile_wall():
    """Four glazed tiles, light along the upper edge, and gray joints."""
    im = Image.new('RGBA', (16, 16)); rnd = random.Random(31)
    lift = {(a, b): rnd.randint(-3, 3) for a in (0, 1) for b in (0, 1)}
    for y in range(16):
        for x in range(16):
            u, v = x % 8, y % 8
            c = '#b7ad99' if u == 7 or v == 7 else tone(CERAMIC, lift[x // 8, y // 8] + (8 if v == 0 or u == 0 else -9 if v == 6 or u == 6 else 0))
            put(im, x, y, c)
    return im


def lino(base, seed, flecks):
    """Linoleum: even, with a few flecks in it, and the hint of a joint around the square."""
    im = speck(flat(16, 16, base, seed, 1), seed + 1, flecks, .07)
    for i in range(16):
        for x, y in ((i, 0), (i, 15), (0, i), (15, i)):
            tint(im, x, y, -5, 1)
    return im


def ceiling_tile():
    """A pressed fiber tile: small holes in rows, and the joint around it."""
    im = flat(16, 16, IVORY, 41, 1)
    for y in range(16):
        for x in range(16):
            if x == 15 or y == 15:
                put(im, x, y, tone(IVORY, -20))
            elif x == 0 or y == 0:
                put(im, x, y, tone(IVORY, 5))
            elif x % 4 == 3 and y % 4 == 3:
                put(im, x, y, tone(IVORY, -34))
    return im


def ribbed():
    """Ribbed glass, painted over from the back: light down the side of each rib."""
    im = Image.new('RGBA', (16, 16)); rnd = random.Random(51)
    for x in range(16):
        c = {0: '#c3d4d7', 1: '#a9bfc5', 2: '#a2b8bf', 3: '#8ea6ae'}[x % 4]
        for y in range(16):
            put(im, x, y, tone(c, rnd.randint(-1, 1)))
    return im


paint = picture('paint', brushed(PAINT, 1)); picture('peel', brushed(PAINT, 2)); picture('damp', brushed(PAINT, 3)); ivory = picture('ivory', brushed(IVORY, 4))
dado = picture('dado', tile_wall())
floor_ivory = picture('floor_ivory', lino('#d9c9aa', 21, ('#c4b292', '#e6d9bf'))); floor_gray = picture('floor_gray', lino('#91908d', 23, ('#7f7e7c', '#a2a19d')))
ceiling = picture('ceiling', ceiling_tile()); picture('glass', ribbed())
picture('enamel', flat(16, 16, CREAM, 11, 1)); picture('cabinet', flat(16, 16, GREEN, 12, 1)); picture('vinyl', flat(16, 16, VINYL, 14, 2))
picture('steel', flat(16, 16, STEEL, 13, 2))  # Nothing is made of the plain steel now; its picture stays because art/inventory/character_review_04100.json names it.
picture('ceramic', flat(16, 16, CERAMIC, 15, 1))
laminate = picture('laminate', brushed(LAMINATE, 16, 3))

CRACK = """
    ................
    ......1.........
    ......2.........
    .....2..........
    .....3..........
    .....32.........
    .......3........
    .......2........
    ........2.......
    ........32......
    ..........2.....
    .........2......
    .........1......
    ................
    ................
    ................"""
CRACK_B = """
    ................
    ................
    ..........1.....
    ..........2.....
    ........22......
    ........3.......
    .........3......
    .........2......
    ........2.......
    .......22.......
    ......2.........
    ......1.........
    ................
    ................
    ................
    ................"""
BUMPED = """
    ................
    ................
    ................
    ................
    ................
    ................
    ................
    ...1233221......
    .........1122...
    ................
    ......11........
    ................
    ................
    ................
    ................
    ................"""
PEELS = ["""
    ................
    ................
    ....##..........
    ..######........
    ..##oo####......
    ...#ooo####..#..
    ....#oo####.....
    .....####.......
    ......####......
    .......##....#..
    ................
    ................
    ...#............
    ..##............
    ................
    ................""", """
    ................
    .........###....
    .......######...
    ......##oo####..
    .....##ooo####..
    ...###oooo####..
    ..#####ooo##....
    ..####oo##......
    ...#######......
    ...######...#...
    ....####...##...
    .....###........
    ......#.........
    ................
    ................
    ................""", """
    ................
    ................
    ................
    ....#...........
    ................
    .........##.....
    ......######....
    ...#####oo###...
    ..#####oooo###..
    .####oooooo###..
    ..####..#####...
    ...##....###....
    ..........#.....
    ................
    ................
    ................""", """
    ................
    ...##...........
    ..####..........
    ..###...........
    ................
    ..........#.....
    .........###....
    ........#####...
    ........####....
    .........##.....
    ................
    ................
    .....#..........
    ................
    ................
    ................""", """
    ................
    .....##.........
    .....###........
    ....#oo#........
    ....#ooo#.......
    .....#oo#.......
    .....###........
    ......###.......
    ......#oo#......
    .....##oo#......
    .....####.......
    ......##........
    .........#......
    ......#.........
    ................
    ................"""]
CHIP = """
    ................
    ................
    ................
    ................
    ................
    .........##.....
    .........###....
    ..........#.....
    ................
    ........#.......
    ................
    ................
    ................
    ................
    ................
    ................"""
DAMP = ["""
    ................
    .....2233.......
    .....13432......
    ......24321.....
    ......2431......
    ......1431......
    .......42.......
    .......431......
    .......32.......
    .......31.......
    .......3........
    .......2........
    .......2........
    .......1........
    .......1........
    ................""", """
    ................
    ....11111.......
    ...1222221......
    ..122333221.....
    ..1234443211....
    ..1234344321....
    ...123234321....
    ...12.123431....
    ....2..12321....
    ....1...242.....
    ....1....31.....
    .........3......
    .........2......
    .........1......
    .........1......
    ................""", """
    ................
    ......1111......
    ....11222211....
    ...1223333221...
    ...1233443321...
    ....123444321...
    ....1123443211..
    .....112433211..
    ......11232111..
    .......1221.11..
    .......1221..1..
    ........121..1..
    ........11......
    ........1.......
    ........1.......
    ................"""]
WHEELS = """
    ................
    ................
    ................
    ...112221.......
    .........22.....
    ...........1....
    ................
    ................
    ................
    .....11.........
    .......221......
    ................
    ................
    ................
    ................
    ................"""
TILE_CRACK = """
    ................
    ................
    ................
    ................
    ................
    ................
    ................
    ................
    ................
    .2..............
    .2..............
    ..3.............
    ...3............
    ...32...........
    .....1..........
    ................"""
TILE_CORNER = """
    ................
    .............3..
    ............33..
    ...........2....
    ...........2....
    ..........1.....
    ................
    ................
    ................
    ................
    ................
    ................
    ................
    ................
    ................
    ................"""
DARK, SOFT, WATER, STAIN = '#3c3a36', '#7d7362', '#6d6647', '#a98a58'

# The further looks: each cube, how often its plain picture is laid, and the marked ones with how often.
FURTHER = {
    'paint': (18, [(marked(paint, CRACK, DARK), 1), (peeled(paint, CHIP), 1), (marked(paint, BUMPED, DARK), 1), (spot(paint, (6, 9), 3, 64, 7), 1), (marked(paint, CRACK_B, DARK), 1)]),
    'peel': (18, [(peeled(paint, rows), often) for rows, often in zip(PEELS, (2, 1, 1, 2, 2))]),
    'damp': (1, [(marked(paint, rows, WATER), 1) for rows in DAMP]),
    'ivory': (20, [(marked(ivory, CRACK_B, SOFT), 1), (marked(ivory, BUMPED, SOFT), 1), (ring(ivory, ((7, 7, 3.2), (9.5, 9, 2.6)), '#b79f78', .3, .1), 1), (marked(ivory, CRACK, SOFT), 1)]),
    'dado': (16, [(marked(dado, TILE_CRACK, SOFT), 1), (marked(dado, TILE_CORNER, SOFT), 1)]),
    'floor_ivory': (12, [(marked(floor_ivory, WHEELS, DARK), 1), (spot(floor_ivory, (9, 7), 4, 97, 9), 1), (marked(floor_ivory, CRACK, '#7d6a4a'), 1)]),
    'floor_gray': (12, [(marked(floor_gray, WHEELS, DARK), 1), (spot(floor_gray, (6, 9), 4, 102, 8), 1), (marked(floor_gray, CRACK_B, DARK), 1)]),
    'ceiling': (26, [(ring(ceiling, ((6.5, 7, 4), (9.5, 9.5, 3.4)), STAIN), 1), (ring(ceiling, ((8.5, 6, 2.6), (6.5, 8, 3), (9, 10, 2.8)), STAIN), 1), (marked(ceiling, CRACK, SOFT), 1)]),
}


# ------------------------------------------------------------------------------------------------ steel under enamel, oilcloth, paper
MATERIALS = {n: NS + HOME + n for n in ('enamel', 'cabinet', 'vinyl', 'laminate', 'ceramic', 'ivory', 'floor_gray')}
cream, green, black = plate(CREAM), plate(GREEN), even('#33322f')
TUBE = '#585b5d'


def sheet(name):
    SHEETS.append(Boxwork(HOME + name))
    return SHEETS[-1]


def crumbs(material):
    """What a piece is made of comes first, since its crumbs show that when it breaks; the other materials are there for the faces that ask for them."""
    return {material: MATERIALS[material], **{k: v for k, v in MATERIALS.items() if k != material}}


def cushion(pleats=()):
    """Green oilcloth, welted all round and lighter where people sat. A seat is sewn inside its welt, the narrow pad of a back is sewn into `pleats`."""
    def paint(w, h):
        im = flat(w, h, VINYL, f'cushion {w} {h}', 2); rnd = random.Random(f'rubbed {w} {h}'); sewn = min(w, h) > 8
        for _ in range(w * h // 34 if sewn else 0):
            x, y = rnd.randrange(3, max(4, w - 5)), rnd.randrange(2, max(3, h - 2))
            for i in range(rnd.randint(2, 3)):
                put(im, x + i, y, tone(VINYL, 9))
        for x in range(w):
            for y in range(h):
                if x in pleats or sewn and (x in (1, w - 2) or y in (1, h - 2)):
                    put(im, x, y, tone(VINYL, -15))
                elif x - 1 in pleats:
                    put(im, x, y, tone(VINYL, 8))
                if x in (0, w - 1) or y in (0, h - 1):
                    put(im, x, y, tone(VINYL, 16 if y == 0 or x == 0 else -13))
        return im
    return paint


def two(over, under):
    """An edge of two rows."""
    return lambda w, h: art(['o' * w, 'u' * w], {'o': over, 'u': under})


# ------------------------------------------------------------------------------------------------ what one sits on
B = sheet('seating'); b = B.box
welt, lining = two(tone(VINYL, 12), tone(VINYL, -20)), even(tone(VINYL, -30))


def leg(x, z, y0, y1, color=TUBE):
    """A tube of one pixel, on a black rubber foot where it stands on the floor."""
    return b(x, y0, z, x + 1, y1, z + 1, tube(color, 0 if y0 else 1), down=None if y0 else black)


def rail(x0, y, z0, x1, z1, color=TUBE, **faces):
    """A tube of one pixel lying between two others."""
    ends = {'east': None, 'west': None} if x1 - x0 > z1 - z0 else {'north': None, 'south': None}
    return b(x0, y, z0, x1, y + 1, z1, even(color), **{**ends, 'down': even(tone(color, -20)), **faces})


B.piece('ward_chair', [
    b(2, 7, 2, 14, 9, 13, welt, up=cushion(), down=lining),
    b(2, 10, 12, 14, 15, 13, None, north=cushion((3, 7)), south=plate(tone(VINYL, -12), 6, -10), up=even(tone(VINYL, 12)), down=lining, east=even(tone(VINYL, -6)), west=even(tone(VINYL, -6))),
    leg(2, 2, 0, 7), leg(13, 2, 0, 7), leg(2, 13, 0, 16), leg(13, 13, 0, 16),
    rail(3, 6, 2, 13, 3), rail(3, 6, 13, 13, 14), rail(2, 6, 3, 3, 13), rail(13, 6, 3, 14, 13), rail(3, 15, 13, 13, 14),
    rail(2, 2, 3, 3, 13), rail(13, 2, 3, 14, 13), rail(3, 2, 7, 13, 8)], **crumbs('vinyl'))

# A round seat: the welt goes round it, light on the side the light comes from, and the seam runs inside the welt.
ROUND = [(5, 2, 11, 3), (4, 3, 12, 4), (3, 4, 13, 5), (2, 5, 14, 11), (3, 11, 13, 12), (4, 12, 12, 13), (5, 13, 11, 14)]
disc = flat(12, 12, VINYL, 'stool', 2)
for x, y in ((4, 4), (5, 4), (6, 7), (7, 7), (4, 8)):
    put(disc, x, y, tone(VINYL, 9))
on = {(13 - x, 13 - z) for x0, z0, x1, z1 in ROUND for x in range(x0, x1) for z in range(z0, z1)}
for x, y in sorted(on):
    if not {(x - 1, y), (x, y - 1)} <= on:
        put(disc, x, y, tone(VINYL, 16))
    elif not {(x + 1, y), (x, y + 1)} <= on:
        put(disc, x, y, tone(VINYL, -13))
    elif not {(x - 1, y - 1), (x + 1, y + 1), (x + 1, y - 1), (x - 1, y + 1), (x - 2, y), (x + 2, y), (x, y - 2), (x, y + 2)} <= on:
        put(disc, x, y, tone(VINYL, -15))
round_ = B.whole(2, 7, 2, 14, 9, 14, two(tone(VINYL, 6), CHROME), up=disc, down=lining)
B.piece('ward_stool', [b(x0, 7, z0, x1, 9, z1, of=round_) for x0, z0, x1, z1 in ROUND] +
        [leg(3, 4, 0, 7), leg(12, 4, 0, 7), leg(3, 11, 0, 7), leg(12, 11, 0, 7), rail(4, 2, 4, 12, 5), rail(4, 2, 11, 12, 12), rail(3, 2, 5, 4, 11), rail(12, 2, 5, 13, 11)], **crumbs('vinyl'))

B.piece('ward_bench', [
    b(0, 7, 2, 16, 9, 13, welt, up=cushion(), down=lining),
    b(0, 10, 12, 16, 16, 14, two(tone(VINYL, 12), tone(VINYL, 0)), north=cushion((4, 10)), south=plate(tone(VINYL, -12), 8, -10), down=lining, east=plate(tone(VINYL, -4)), west=plate(tone(VINYL, -4))),
    leg(3, 3, 0, 6), leg(12, 3, 0, 6), leg(3, 14, 0, 15), leg(12, 14, 0, 15), b(0, 6, 3, 16, 7, 4, even(TUBE), up=None, down=even(tone(TUBE, -20))),
    rail(3, 6, 4, 4, 14), rail(12, 6, 4, 13, 14), rail(3, 2, 4, 4, 14), rail(12, 2, 4, 13, 14)], **crumbs('vinyl'))


# ------------------------------------------------------------------------------------------------ cupboards, drawers and tables
B = sheet('cupboards'); b = B.box
BRIGHT, SHADE = tone(CHROME, 26), tone(CHROME, -46)


def bar(x0, y, z0, x1, z1):
    """A handle: a chrome bar, bright along its upper side."""
    return b(x0, y, z0, x1, y + 1, z1, even(CHROME), up=even(BRIGHT), down=even(SHADE))


def grip(x, y0, z0, y1, z1):
    """The same, upright, on a door."""
    return b(x, y0, z0, x + 1, y1, z1, even(CHROME), up=even(BRIGHT), down=even(SHADE), north=even(BRIGHT))


def front(x0, y0, z0, x1, y1, z1, color, chips=(), card=None):
    """A drawer or a door: it stands out of its cupboard, its edge is turned over, and a label may be held on it in a little frame."""
    face = plate(color, chips=chips)(x1 - x0, y1 - y0)
    if card:
        for i in range(3):
            put(face, card[0] + i, card[1], ('#f0ead8', '#9a927f', '#f0ead8')[i]); put(face, card[0] + i, card[1] + 1, '#a39e8d')
    return b(x0, y0, z0, x1, y1, z1, even(tone(color, -8)), north=face, up=even(tone(color, 8)), down=even(tone(color, -26)), south=None)


def feet(high, color=CREAM, inner=(2, 12), wide=2):
    return [b(x, 0, z, x + wide, high, z + wide, tube(color, 1), up=None, down=black) for x in inner for z in inner]


B.piece('ward_bedside', [
    b(1, 14, 1, 15, 15, 15, even(tone(CREAM, -3)), up=plate(CREAM, chips=((0, -1), (1, -1), (-1, 0))), down=even(tone(CREAM, -28))),
    b(2, 3, 2, 14, 14, 14, cream, up=None, down=even(tone(CREAM, -28)), east=plate(CREAM, chips=((0, -1), (0, -2), (1, -1))), west=plate(CREAM, chips=((-1, -1), (-1, -2)))),
    front(3, 10, 1, 13, 13, 2, GREEN, ((-1, -1),)), front(3, 4, 1, 13, 9, 2, GREEN, ((0, -1), (1, -1), (0, -2))),
    bar(6, 11, .5, 10, 1), grip(11, 5, .5, 8, 1)] + feet(3), **crumbs('enamel'))


def edge(w, h):
    """The laminate's own edge, and under it the metal strip nailed around the table."""
    return art(['l' * w, 'm' * w], {'l': tone(LAMINATE, 8), 'm': '#8d8c82'})


top = b(0, 14, 0, 16, 16, 16, edge, up='#laminate', down=even(tone(LAMINATE, -46)))
apron = plate(CREAM, 4, -14)
B.piece('ward_table', [top] + feet(14) + [
    b(4, 12, 2, 12, 14, 3, apron, up=None), b(4, 12, 13, 12, 14, 14, apron, up=None), b(2, 12, 4, 3, 14, 12, apron, up=None), b(13, 12, 4, 14, 14, 12, apron, up=None)], **crumbs('laminate'))

B.piece('ward_desk', [
    top, b(1, 1, 3, 6, 14, 14, green, up=None, down=None, east=plate(GREEN, chips=((0, -1), (1, -1), (0, -2))), west=plate(GREEN, chips=((-1, -1),))),
    b(1, 0, 4, 6, 1, 13, black, up=None),
    front(1, 10, 2, 6, 13, 3, CREAM), front(1, 6, 2, 6, 9, 3, CREAM), front(1, 2, 2, 6, 5, 3, CREAM, ((-1, -1), (-1, -2))),
    bar(2, 11, 1, 5, 2), bar(2, 7, 1, 5, 2), bar(2, 3, 1, 5, 2),
    b(12, 0, 2, 14, 14, 4, tube(CREAM, 1), up=None, down=black), b(12, 0, 12, 14, 14, 14, tube(CREAM, 1), up=None, down=black), b(12, 3, 4, 13, 4, 12, even(tone(CREAM, -6))),
    b(6, 12, 2, 12, 14, 3, plate(CREAM, 6, -18), up=None), bar(8, 13, 1, 10, 2),
    b(6, 7, 12, 12, 14, 13, green, up=None)], **crumbs('cabinet'))

B = sheet('counters'); b = B.box
top = b(0, 14, 0, 16, 16, 16, edge, up='#laminate', down=even(tone(LAMINATE, -46)))


def counter(knocked):
    """A cupboard below a counter, two cream doors in a green frame."""
    doors = plate(GREEN, 8, -20)(16, 12)
    for x0 in (1, 8):
        for x in range(7):
            for y in range(1, 11):
                put(doors, x0 + x, y, tone(CREAM, 9 if y == 1 else -28 if x == 6 or y == 10 else 4 if x == 0 else (0, 1, -1)[(x + 2 * y) % 3]))
    for x, y in knocked:
        put(doors, x, y, '#5b5048')
    return [top, b(0, 0, 2, 16, 2, 16, black, up=None),
            b(0, 2, 1, 16, 14, 16, green, north=doors, up=None, down=even(tone(GREEN, -40)), east=plate(GREEN, chips=((-1, -1), (-1, -2), (-2, -1))), west=plate(GREEN, chips=((0, -1), (0, -2)))),
            grip(6, 9, 0, 12, 1), grip(9, 9, 0, 12, 1)]


B.piece('ward_counter', counter(()), **crumbs('cabinet'))
B.piece('ward_counter_1', counter(((1, 10), (2, 10), (1, 9), (14, 1))), **crumbs('cabinet'))


def cabinet(*knocked):
    """A filing cabinet of three drawers, each with its card and its handle; `knocked` are the chips of the drawers from the top down."""
    knocked = [*knocked, (), (), ()]
    return [b(0, 0, 2, 16, 16, 16, green, east=plate(GREEN, chips=((-1, -1), (-1, -2), (-2, -1)) if knocked[0] else ()), west=plate(GREEN, chips=((0, -1), (0, -2)) if knocked[2] else ()),
              up=plate(GREEN, chips=((-1, -1), (-2, -1), (-1, -2)) if knocked[1] else ())), *[front(1, y, 1, 15, y + 4, 2, CREAM, k, (2, 1)) for y, k in zip((11, 6, 1), knocked)], *[bar(6, y, 0, 10, 1) for y in (12, 7, 2)]]


B = sheet('cabinets'); b = B.box
B.piece('ward_cabinet', cabinet(), **crumbs('cabinet'))
B.piece('ward_cabinet_1', cabinet(((0, 0), (1, 0), (0, 1)), (), ((-1, -1), (-2, -1), (-1, -2))), **crumbs('cabinet'))
B.piece('ward_cabinet_2', cabinet((), ((0, -1), (1, -1), (0, -2))), **crumbs('cabinet'))


# ------------------------------------------------------------------------------------------------ the washbasin
B = sheet('basin'); b = B.box
glazed, lit = plate(CERAMIC, 8, -18), even(tone(CERAMIC, 6))
inner = even(tone(CERAMIC, -26))
bottom = flat(10, 8, tone(CERAMIC, -14), 76, 1)
for x, y, c in ((4, 3, '#8f9391'), (5, 3, '#747876'), (4, 4, '#5f6362'), (5, 4, '#2d2f2f')):
    put(bottom, x, y, c)
bowl = B.whole(1, 8, 2, 15, 13, 15, glazed, up=plate(tone(CERAMIC, 5), 4, -12), down=even(tone(CERAMIC, -34)))
water = art(['aabbbbbbba', 'abbbbbbbbb', 'bbbLLbbbbb', 'bbbbbLbbbb', 'bbbbbbbbbb', 'bbLbbbbLbb', 'bbbbbbbbba', 'abbbbbbbaa'], {'a': '#7f9ca1', 'b': '#8dabb0', 'L': '#bdd2d3'})


def knob(x, dot):
    return [b(x, 14, 12, x + 2, 15, 14, even(CHROME), up=art(['cc', 'dc'], {'c': BRIGHT, 'd': dot}), down=None)]


B.piece('ward_sink', [
    b(4, 0, 5, 12, 1, 14, even(tone(CERAMIC, -6)), up=lit, down=inner), b(5, 1, 6, 11, 6, 13, glazed, up=None, down=None), b(3, 6, 4, 13, 8, 14, plate(CERAMIC, -4, -26), up=None, down=inner),
    b(1, 8, 2, 15, 13, 4, of=bowl, south=inner), b(1, 8, 12, 15, 13, 15, of=bowl, north=inner), b(1, 8, 4, 3, 13, 12, of=bowl, north=None, south=None, east=inner), b(13, 8, 4, 15, 13, 12, of=bowl, north=None, south=None, west=inner),
    b(3, 8, 4, 13, 9, 12, None, up=bottom, down=inner), b(3, 9, 4, 13, 11, 12, None, up=water), b(1, 13, 12, 15, 14, 15, even(tone(CERAMIC, 2)), up=plate(tone(CERAMIC, 5), 4, -12), down=None),
    b(7, 14, 13, 9, 16, 15, tube(CHROME), up=even(BRIGHT), down=None), b(7, 15, 8, 9, 16, 13, even(CHROME), up=even(BRIGHT), down=even(SHADE), south=None), b(7, 14, 8, 9, 15, 9, even(CHROME), up=None, down=even('#3a3c3c'))] + knob(10, '#b0453a') + knob(4, '#40698f'), **crumbs('ceramic'))


# ------------------------------------------------------------------------------------------------ the ceiling lamp
CAGE = ['raawaawaar'] + ['rrrrrrrrrr', 'raawaawaar', 'rabwabwabr', 'rwwwwwwwwr', 'raawaawaar', 'rabwabwabr', 'rwwwwwwwwr', 'raawaawaar', 'rabwabwabr', 'rrrrrrrrrr']
B = sheet('lamp'); b = B.box
for name, glass, inks, light in (('ward_light', 'diffuser', {'a': '#fff3c4', 'b': '#fbe6a2', 'w': '#c7a75f', 'r': '#a4884c'}, 15), ('ward_light_off', 'diffuser_off', {'a': '#98968a', 'b': '#8a887b', 'w': '#62615a', 'r': '#55544e'}, None)):
    # The glass lies in its picture where the game looks for it: its edge in the third row, its face in the ten rows below that.
    picture(glass, art(['r' * 16] * 2 + ['rrr' + row + 'rrr' for row in CAGE] + ['r' * 16] * 3, inks))
    B.piece(name, [b(1, 14, 2, 15, 16, 14, plate(CREAM, 6, -12), up=plate(CREAM)), b(3, 13, 3, 13, 14, 13, '#' + glass, up=None, glow=light)], **{**crumbs('enamel'), glass: NS + HOME + glass})


# ------------------------------------------------------------------------------------------------ the bed, in two halves
B = sheet('bed'); b = B.box
WOOL, STRIPE, LINEN = '#8a8d8d', '#5f6669', '#e4dece'
iron = tube(CREAM, 1)


def blanket(high, long, sheet_=0, stripes=()):
    """A gray wool blanket seen from above, its head end on top: the sheet folded back over it, and the darker bands woven near its foot."""
    def paint(w, h):
        im = flat(w, h, WOOL, f'wool {w} {h}', 2)
        for x in range(w):
            for y in range(h):
                if y < sheet_:
                    put(im, x, y, tone(LINEN, -20 if y == sheet_ - 1 else 0 if y else 6))
                elif y in stripes:
                    put(im, x, y, tone(STRIPE, (0, 2)[(x + y) % 2]))
        return im
    return paint


def hanging(sheet_=0, stripes=(), mirrored=False):
    """The same where it hangs down beside the mattress, its hem in shadow."""
    def paint(w, h):
        im = flat(w, h, tone(WOOL, -4), f'side {w} {h}', 2)
        for x in range(w):
            u = w - 1 - x if mirrored else x
            for y in range(h):
                if u < sheet_:
                    put(im, x, y, tone(LINEN, -26 if u == sheet_ - 1 else -8))
                elif u in stripes:
                    put(im, x, y, tone(STRIPE, -4))
                if y == h - 1:
                    put(im, x, y, tone(LINEN, -40) if u < sheet_ else tone(WOOL, -30))
        return im
    return paint


pillow = plate(LINEN, 6, -16)
B.piece('ward_bed_head', [
    b(1, 0, 0, 3, 15, 2, iron, up=even(tone(CREAM, 12)), down=black), b(13, 0, 0, 15, 15, 2, iron, up=even(tone(CREAM, 12)), down=black),
    b(3, 13, 0, 13, 15, 2, lying(CREAM), east=None, west=None), b(3, 7, 0, 13, 8, 1, even(CREAM), east=None, west=None),
    b(5, 8, 0, 6, 13, 1, even(tone(CREAM, 4)), up=None, down=None), b(7.5, 8, 0, 8.5, 13, 1, even(tone(CREAM, 4)), up=None, down=None), b(10, 8, 0, 11, 13, 1, even(tone(CREAM, 4)), up=None, down=None),
    b(1, 3, 2, 3, 5, 16, lying(CREAM), north=None, south=None), b(13, 3, 2, 15, 5, 16, lying(CREAM), north=None, south=None), b(3, 4, 2, 13, 5, 16, even('#5a5d5f'), north=None, south=None, up=None),
    b(2, 5, 1, 14, 8, 6, plate(LINEN, 4, -26), south=None, down=None),
    b(3, 8, 2, 13, 10, 6, pillow, down=None), b(4, 10, 3, 12, 11, 5, even(tone(LINEN, 4)), down=None),
    b(1, 5, 6, 15, 9, 16, None, up=lambda w, h: blanket(0, 0, 2)(w, h).rotate(180), north=even(tone(LINEN, -14)), west=hanging(2), east=hanging(2, mirrored=True))], **crumbs('enamel'))
B.piece('ward_bed_foot', [
    b(1, 0, 14, 3, 12, 16, iron, up=even(tone(CREAM, 12)), down=black), b(13, 0, 14, 15, 12, 16, iron, up=even(tone(CREAM, 12)), down=black),
    b(3, 10, 14, 13, 12, 16, lying(CREAM), east=None, west=None), b(3, 4, 14, 13, 5, 15, even(CREAM), east=None, west=None),
    b(5, 5, 14, 6, 10, 15, even(tone(CREAM, 4)), up=None, down=None), b(10, 5, 14, 11, 10, 15, even(tone(CREAM, 4)), up=None, down=None),
    b(1, 3, 0, 3, 5, 14, lying(CREAM), north=None, south=None), b(13, 3, 0, 15, 5, 14, lying(CREAM), north=None, south=None), b(3, 4, 0, 13, 5, 14, even('#5a5d5f'), north=None, south=None, up=None),
    b(1, 5, 0, 15, 9, 14, None, up=lambda w, h: blanket(0, 0, 0, (8, 10, 11))(w, h).rotate(180), south=even(tone(WOOL, -20)), west=hanging(0, (8, 10, 11)), east=hanging(0, (8, 10, 11), True)),
    b(6, 5, 15, 10, 10, 16, even('#6f5238'), north=None, south=art(['bccb', 'pppp', 'pllp', 'pppp', 'plpp'], {'b': '#7d5d40', 'c': BRIGHT, 'p': '#ece6d3', 'l': '#8f887a'}))], **crumbs('enamel'))


# ------------------------------------------------------------------------------------------------ the steel shelf, three looks of what is on it
B = sheet('shelves'); b = B.box
SPINES = {'r': '#7b4a3d', 'R': '#8f5a4a', 'g': '#5c6a4e', 'G': '#6f7d5f', 'u': '#4f5e69', 'U': '#64737e', 't': '#a8926a', 'T': '#baa57e', 'k': '#453a33', 'K': '#594c43', 'c': '#d8cca8', 'l': '#8a7f66', 'y': '#a78a4a'}


def spines(*rows):
    return art(rows, SPINES)


def ledgers(x0, y0, x1, face, z=3):
    """Ledgers standing side by side, each with its title on a paper band; from above one sees the edges of their leaves."""
    h = face.height
    return b(x0, y0, z, x1, y0 + h, 13, even('#6b5a48'), north=face, up=art([('klp' * 9)[:x1 - x0]] * (13 - z), {'k': '#5b4c40', 'l': '#cfc3a2', 'p': '#d8cdae'}), down=None, south=None)


def carton(x0, y0, x1, y1, z, color='#a98f66', label=True):
    """An archive box with its lid on, and a label."""
    w, h = x1 - x0, y1 - y0; face = plate(color, 8, -18)(w, h)
    for x in range(w):
        put(face, x, 1, tone(color, -20))
    if label:
        for x in range(1, w - 1):
            put(face, x, 3, '#e7dfc8'); put(face, x, 4, '#d6ccb0')
    return b(x0, y0, z, x1, y1, 13, plate(color, 8, -18), north=face, down=None, south=None)


def folded(x0, y0, x1, y1, z, color, folds):
    """Linen folded and laid one on the other."""
    w, h = x1 - x0, y1 - y0; face = flat(w, h, color, f'folded {w} {h} {color}', 1)
    for y in range(h):
        for x in range(w):
            if y % folds == folds - 1:
                put(face, x, y, tone(color, -30))
            elif x == 0:
                put(face, x, y, tone(color, 7))
    return b(x0, y0, z, x1, y1, 13, even(tone(color, -6)), north=face, up=plate(color, 5, -12), down=None, south=None)


def jar(x, z, y0, glass, stopper, tall=4):
    return [b(x, y0, z, x + 2, y0 + tall, z + 2, tube(glass), north=art(['gd'] + ['ww'] * 2 + ['gd'] * (tall - 3), {'g': tone(glass, 14), 'd': tone(glass, -12), 'w': '#e2dac2'}), up=even(tone(glass, 8)), down=None),
            b(x + .5, y0 + tall, z + .5, x + 1.5, y0 + tall + 1, z + 1.5, even(stopper), down=None)]


def frame(knocked=False):
    """Two sides, a back and three boards of enameled steel."""
    lip = even(tone(CREAM, 4)); under = even(tone(CREAM, -22)); post = even(tone(CREAM, 6))(1, 16)
    if knocked:
        put(post, 0, 14, '#5b5048'); put(post, 0, 15, '#5b5048'); put(post, 0, 13, mix(CREAM, '#9c7a5c', .5))
    return [b(0, 0, 0, 1, 16, 16, cream, up=even(CREAM), down=black, east=even(tone(CREAM, -16)), north=post), b(15, 0, 0, 16, 16, 16, cream, up=even(CREAM), down=black, west=even(tone(CREAM, -16)), north=even(tone(CREAM, 6))),
            b(1, 0, 15, 15, 16, 16, plate(tone(CREAM, -10), 4, -12), up=even(CREAM), down=black, east=None, west=None), b(1, 0, 0, 15, 1, 15, lip, down=black, south=None, east=None, west=None),
            b(1, 8, 0, 15, 9, 15, lip, down=under, south=None, east=None, west=None), b(1, 15, 0, 15, 16, 15, lip, down=under, south=None, east=None, west=None)]


B.piece('ward_shelf', frame() + [
    ledgers(1, 1, 6, spines('rrgGu', 'rRgGu', 'cccGc', 'clcGl', 'rRgGu', 'rrgGu')), ledgers(6, 1, 10, spines('tTkk', 'ccKk', 'cltt', 'tTkk', 'ttkk'), 4), ledgers(11, 1, 14, spines('uUr', 'ccr', 'clc', 'uUr', 'uUr', 'uur')),
    folded(2, 9, 8, 13, 3, LINEN, 2), folded(9, 9, 14, 12, 4, WOOL, 3)], **crumbs('enamel'))
B.piece('ward_shelf_1', frame(True) + [carton(1, 1, 7, 7, 3), carton(8, 1, 14, 6, 4, '#8e8f80')] +
        [ledgers(2, 9, 7, spines('kkttu', 'KkcTu', 'cclTc', 'KkcTl', 'kkttu')), ledgers(7, 9, 9, spines('gG', 'cc', 'gG', 'gg'), 4)] + jar(11, 4, 9, '#6b4526', '#c0a878'), **crumbs('enamel'))
B.piece('ward_shelf_2', frame() + [folded(2, 1, 8, 7, 3, WOOL, 3), folded(9, 1, 14, 5, 4, LINEN, 2)] + jar(2, 3, 9, '#6b4526', '#c0a878') + jar(5, 5, 9, '#5d7a66', '#c0a878', 3) + jar(8, 3, 9, '#6b4526', '#c0a878') + jar(12, 4, 9, '#93a9ad', '#8f8b7d', 4), **crumbs('enamel'))


# ------------------------------------------------------------------------------------------------ the notebook, and the table it is read at
B = sheet('notebook'); b = B.box
PAPER = '#e9e2cd'
INK = {'e': tone(PAPER, -12), 'p': PAPER, 'l': '#b5ac96', 'm': '#9a917d', 's': tone(PAPER, -34), 'f': tone(PAPER, -20)}
left = art("""
    eeees
    eppps
    emlps
    eppps
    ellps
    eppps
    ellps
    eppps
    elpps
    eppps""", INK)
right = art("""
    seeee
    fpppe
    fmlle
    fpppe
    fllle
    fpppe
    fllpe
    fpppe
    fpppe
    fpppe""", INK)
leaves = art(['pq' * 6], {'p': tone(PAPER, -6), 'q': tone(PAPER, -30)})
cover = plate('#4f6152', 10, -14)
book = [
    b(3, 0, 2, 13, .5, 14, cover, up=cover, down=even('#3c4a3f')),
    b(3.5, .5, 3, 8, 1.5, 13, lambda w, h: leaves.crop((0, 0, w, h)) if w <= 12 else None, up=right, down=None, east=None),
    b(8, .5, 3, 12.5, 1.5, 13, lambda w, h: leaves.crop((0, 0, w, h)) if w <= 12 else None, up=left, down=None, west=None)]
pen = b(9.5, 1.5, 4, 10.5, 1.8, 11, even('#2f3438'), up=art(['n', 'c', 'k', 'k', 'k', 'k', 'k'], {'n': BRIGHT, 'c': '#9b8a55', 'k': '#3a4147'}), down=None, spin={'angle': 22.5, 'axis': 'y', 'origin': [10, 1.5, 7.5]})
B.piece('ward_notebook', book + [pen], **crumbs('ivory'))
B.piece('ward_reading_table', [b(0, 12, 0, 16, 14, 16, edge, up='#laminate', down=even(tone(LAMINATE, -46)))] + feet(12) + [
    b(4, 10, 2, 12, 12, 3, apron, up=None), b(4, 10, 13, 12, 12, 14, apron, up=None), b(2, 10, 4, 3, 12, 12, apron, up=None), b(13, 10, 4, 14, 12, 12, apron, up=None)] + lifted(book + [pen], 14), **crumbs('laminate'))


# ------------------------------------------------------------------------------------------------ the doors
def door(color, locked):
    """A steel door, hung at the left of its picture: a window of ribbed glass above; below it a panel, a kick plate, a lever, and on a locked one the lock."""
    upper, lower = plate(color, 8, 0)(16, 16), plate(color, 0, -18)(16, 16); pane = PICTURES[HOME + 'glass']
    for y in range(16):
        for im in (upper, lower):
            put(im, 15, y, tone(color, -16)); put(im, 0, y, tone(color, 5))
    for y in range(2, 14):
        for x in range(3, 13):
            rim = tone(color, -34) if x == 3 or y == 2 else tone(color, 14) if x == 12 or y == 13 else None
            put(upper, x, y, rim or pane.getpixel((x, y)))
    for y in range(3, 11):
        for x in range(3, 13):
            if x in (3, 12) or y in (3, 10):
                put(lower, x, y, tone(color, -22 if x == 3 or y == 3 else 13))
    # The kick plate keeps clear of the three columns the game folds around the door's edge.
    for x in range(3, 13):
        for y in (12, 13, 14):
            put(lower, x, y, tone(CHROME, (2, -14, -34)[y - 12]))
    for x in (4, 11):
        put(lower, x, 13, tone(CHROME, -52))
    for x, y, c in ((13, 0, CHROME), (14, 0, SHADE), (11, 1, BRIGHT), (12, 1, BRIGHT), (13, 1, BRIGHT), (14, 1, SHADE), (11, 2, SHADE), (12, 2, SHADE), (13, 2, CHROME), (14, 2, SHADE)):
        put(lower, x, y, c)
    if locked:
        for x in (13, 14):
            for y in (5, 6, 7):
                put(lower, x, y, tone('#b39348', 16 if y == 5 else 0 if x == 13 else -30))
        put(lower, 13, 6, '#2b2723')
    return lower, upper


for name, color in (('door', CREAM), ('locked_door', GREEN)):
    for half, im in zip(('lower', 'upper'), door(color, name == 'locked_door')):
        picture(f'{name}_{half}', im)


def doors(files):
    """The game's own door, whose two halves are the two pictures; hung and turned as every door of the game's."""
    for name in ('door', 'locked_door'):
        variants = {}
        for facing, y in (('east', 0), ('south', 90), ('west', 180), ('north', 270)):
            for half in ('lower', 'upper'):
                for hinge in ('left', 'right'):
                    for opened in (False, True):
                        shape = f'{half}_{hinge}' + ('_open' if opened else '')
                        files[f'models/block/ward_{name}_{shape}.json'] = {'parent': 'minecraft:block/door_' + shape.replace('lower', 'bottom').replace('upper', 'top'), 'textures': {'bottom': f'{NS}{HOME}{name}_lower', 'top': f'{NS}{HOME}{name}_upper'}}
                        variants[f'facing={facing},half={half},hinge={hinge},open={str(opened).lower()}'] = {'model': f'{NS}block/ward_{name}_{shape}', 'y': (y + (90 if hinge == 'left' else 270) if opened else y) % 360}
        files[f'blockstates/institute_{name}.json'] = {'variants': variants}


# ------------------------------------------------------------------------------------------------ the stair, the shelves on the walls, the banister
def courses(over, under):
    """The side of a step or of a shelf. The game shows the upper half of it on an upper one and the lower half on a lower one, so each half begins with the
    edge of what lies on top and ends in shadow."""
    im = flat(16, 16, CREAM, 91, 1)
    for x in range(16):
        for y in (0, 8):
            put(im, x, y, over); put(im, x, y + 1, under); put(im, x, y + 7, tone(CREAM, -15))
    return im


picture('step', courses('#84837f', tone(CREAM, -30))); picture('board', courses(tone(LAMINATE, 8), '#8d8c82'))
B = sheet('banister'); b = B.box
flange, handrail = plate(TUBE, 14, -10), {'west': lying(CREAM), 'east': lying(CREAM), 'up': even(tone(CREAM, 10)), 'down': even(tone(CREAM, -28))}
B.piece('ward_rail_post', [b(5, 0, 5, 11, 1, 11, flange), b(6, 1, 6, 10, 14, 10, tube(CREAM), up=None, down=None),
                           b(5, 14, 5, 11, 16, 11, plate(CREAM, 9, -18), up=plate(tone(CREAM, 6)), down=even(tone(CREAM, -34)))], **crumbs('enamel'))
B.piece('ward_rail_side', [b(7, y, 0, 9, y + 3, 6, None, **handrail) for y in (12, 6)], **crumbs('enamel'))


def shapes(files):
    """Stairs and slabs are the game's own; the banister joins on as the game's fences do."""
    made = lambda parent, **of: {'parent': 'minecraft:block/' + parent, 'textures': {k: NS + HOME + v for k, v in of.items()}}
    for shape in ('stairs', 'inner_stairs', 'outer_stairs'):
        files[f'models/block/ward_{shape}.json'] = made(shape, bottom='ceiling', top='floor_gray', side='step')
    for shape, parent in (('slab', 'slab'), ('slab_top', 'slab_top'), ('slab_double', 'cube_bottom_top')):
        files[f'models/block/ward_{shape}.json'] = made(parent, bottom='enamel', top='laminate', side='board')
    files['blockstates/institute_rail.json'] = {'multipart': [{'apply': {'model': f'{NS}block/ward_rail_post'}}] + [
        {'when': {side: 'true'}, 'apply': {'model': f'{NS}block/ward_rail_side', **({'y': y} if y else {})}} for side, y in FACING_Y.items()]}


# ------------------------------------------------------------------------------------------------ the states
KINDS = ('chair', 'stool', 'bedside', 'desk', 'table', 'counter', 'bench', 'sink', 'light', 'bed_head', 'bed_foot', 'shelf')
MORE = {'counter': (2, 1), 'shelf': (1, 1, 1), 'cabinet': (4, 1, 1)}


def states(models):
    """Every kind faces four ways. Where a kind has more looks than one the game takes one by the spot; a lamp keeps to one, since it goes on and off."""
    def shown(name, y):
        often = MORE.get(name)
        if often:
            return weighted([(f'block/ward_{name}' + (f'_{i}' if i else ''), n) for i, n in enumerate(often)], (0,), y)
        return {'model': f'{NS}block/ward_{name}', **({'y': y} if y else {})}
    fixtures, drawers, books = {}, {}, {}
    for facing, y in FACING_Y.items():
        for kind, (plain, marked_) in FURTHER.items():
            turns = EVERY_WAY if kind.startswith('floor') else (0,)
            fixtures[f'facing={facing},kind={kind}'] = weighted([(f'block/ward_{kind}', plain)] + [(f'block/ward_{kind}_{i}', often) for i, (_, often) in enumerate(marked_, 1)], turns, y if len(turns) > 1 else 0)
        for kind in KINDS:
            if kind == 'light':
                fixtures[f'facing={facing},kind=light,lit=true'] = shown('light', y); fixtures[f'facing={facing},kind=light,lit=false'] = shown('light_off', y)
            else:
                fixtures[f'facing={facing},kind={kind}'] = shown(kind, y)
        drawers[f'facing={facing}'] = shown('cabinet', y)
        books[f'facing={facing},table=false'] = shown('notebook', y); books[f'facing={facing},table=true'] = shown('reading_table', y)
    assert len(fixtures) == 84
    for block, variants in (('institute_fixture', fixtures), ('institute_cabinet', drawers), ('institute_notebook', books)):
        for v in variants.values():
            for one in v if isinstance(v, list) else [v]:
                assert f"models/{one['model'].split(':')[1]}.json" in models, one
        models[f'blockstates/{block}.json'] = {'variants': variants}


if __name__ == '__main__':
    files = {f'models/block/{n}.json': m for s in SHEETS for n, m in s.models().items()}
    PICTURES.update({s.sheet.name: s.sheet.image() for s in SHEETS})
    for kind, (_, marked_) in FURTHER.items():
        for i, im in enumerate([None] + [im for im, _ in marked_]):
            name = kind + (f'_{i}' if i else '')
            if i:
                picture(name, im)
            files[f'models/block/ward_{name}.json'] = {'parent': 'minecraft:block/cube_bottom_top', 'textures': {'top': MATERIALS['floor_gray'], 'bottom': NS + HOME + name, 'side': NS + HOME + name}} if kind == 'ceiling' else {'parent': 'minecraft:block/cube_all', 'textures': {'all': NS + HOME + name}}
    states(files); doors(files); shapes(files)
    finish(__doc__, 'ward', PICTURES, files, 'the old ward')

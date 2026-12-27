"""The night-duty ward's own materials, its fittings, doors, glass and curtains, sixteen pixels to a block throughout.

A cold clean ward at night: pale paint over a tiled dado, a checked floor, a ceiling of fiber panels with most of its lights out, beds made up with blue
blankets, enamel and steel. A pixel of a picture is a pixel of the model. What a whole cube shows (wall, dado, floor, ceiling) is plain where most of it is
laid, and what marks it lies on further looks of the same tile. The furniture is built box by box on sheets of its own (tools/boxwork.py), so a drawer's front
is on the drawer's front and nowhere else. The bed curtains, the chart's station and the call lights are those of 0.4.590.

All of it lies in textures/block/night_ward/, as client/NightWardVisualProof.java asks of whatever stands in the ward; the incubator and its picture there
belong to tools/draw_hotel_props.py. Run with '--check' to confirm the committed files.
"""
from pathlib import Path
import json
import textwrap
from PIL import Image
from boxwork import Boxwork, art, even, lying, plate, put, tube, weighted
from looks import tint
from redrawn import finish, flat, tone

ROOT = Path(__file__).resolve().parents[1]
A = ROOT / 'src/main/resources/assets/the_oldest_house'
HOME = 'block/night_ward/'
PREFIX = 'the_oldest_house:' + HOME
PICTURES, SHEETS, FILES = {}, [], {}

# 0.4.846: everything but the curtains, the station and the call lights had been drawn at thirty-two pixels to a block, twice as fine as the game and as the
# curtains beside it, and each picture was laid whole on every box of the furniture. The colors are the ones it had.
WALL, ENAMEL, RIM = '#d7d9cf', '#d9ddd2', '#7c9591'
TILE, CAP, LINE, GROUT = '#92aca8', '#c8d3c8', '#647c7a', '#b9c9bf'
CREAM, GREEN, JOINT = '#c9cbbd', '#adbdb7', '#9aaba4'
BOARD, BAR = '#d4d5c8', '#82938f'
STEEL, SHINE, SHADE = '#8a9c9a', '#b4c1ba', '#5d7271'
LINEN, BLANKET, STRIPE, BAND = '#e5e2d3', '#597f8a', '#678c94', '#bdc9bc'
RUBBER, CERAMIC, TOP, COUNTER = '#2b2f2f', '#eef0e8', '#e3dfcf', '#a9bfb3'
DOOR, RED = '#c4d2c8', '#b8423d'


# ------------------------------------------------------------------------------------------------ what everything is made of
def picture(name, im):
    assert name not in PICTURES and im.size == (16, 16), name
    PICTURES[name] = im
    return im


def drawn(color):
    """A picture pixel by pixel: `color` is asked for each."""
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y in range(16):
        for x in range(16):
            c = color(x, y)
            if c:
                put(im, x, y, c)
    return im


def marked(im, rows, color):
    """A further look of a tile: a crack, a scuff, what water left. 1 is hardly to be seen, 4 is strong. It lies wholly inside its tile, since what ran out
    over the edge would be cut off there by a neighbor."""
    im = im.copy(); rows = textwrap.dedent(rows).strip().split('\n'); assert len(rows) == 16 and all(len(r) == 16 for r in rows), [len(r) for r in rows]
    for y, r in enumerate(rows):
        for x, c in enumerate(r):
            if c != '.':
                assert 0 < x < 15 and 0 < y < 15, ('a mark runs out of its tile', x, y)
                tint(im, x, y, color, (.15, .3, .46, .64)[int(c) - 1])
    return im


def floor(x, y):
    """Four tiles to a block, green and cream by turns, a joint along the upper and the left edge of each and a few flecks. The joint had been half a pixel wide;
    it is a whole one now and so much paler, so that the floor is as light as it was."""
    if x % 8 == 0 or y % 8 == 0:
        return JOINT
    base = GREEN if x // 8 == y // 8 else CREAM
    return tone(base, {(3, 5): -5, (6, 2): 4, (10, 6): -5, (13, 3): 4, (4, 13): -5, (2, 10): 4, (14, 10): -5, (11, 13): 4}.get((x, y), 0))


def dado(x, y):
    """Glazed tiles under the wall's paint: a pale cap, two courses of two tiles, and the dark foot."""
    if y == 0:
        return CAP
    if y in (1, 15):
        return LINE
    if x % 8 == 7 or y == 8:
        return GROUT
    return tone(TILE, 9 if y in (2, 9) else 4 if x % 8 == 0 else -9 if y in (7, 14) else 0)


def dado_sill(x, y):
    """The same tiles from above, where the dado is a window's sill."""
    return GROUT if x % 8 == 7 or y % 8 == 7 else tone(TILE, 9 if y % 8 == 0 else 4 if x % 8 == 0 else 0)


def ceiling(x, y):
    """A panel of pressed fiber with small holes, in a bar that shows at the right and the lower edge of each, so that it runs through from block to block."""
    if x == 15 or y == 15:
        return BAR
    if x == 0 or y == 0:
        return '#e6e6d6'
    return tone(BOARD, -14 if (x % 4, y % 4) in ((3, 3), (1, 1)) and x < 14 and y < 14 else 0)


def lamp(lit):
    """Two tubes behind a ribbed cover, in the ceiling's own bars."""
    bright, field, end = ('#f3f5de', '#cddbc7', '#8aa19b') if lit else ('#bcc6bc', '#a7b2aa', '#8aa19b')
    def color(x, y):
        if x == 15 or y == 15:
            return BAR
        if x in (0, 14) or y in (0, 14):
            return '#6e8583'
        if x in (3, 4, 5, 9, 10, 11):
            return end if y in (1, 13) else bright
        return field
    return color


def glass(x, y):
    """Clear glass in a thin rim, light above and at the left, with a gleam on it."""
    if x == 0 or y == 0:
        return '#d5e3d6'
    if x == 15 or y == 15:
        return '#9dbfb9'
    return '#c9ded3' if (x, y) in ((2, 5), (3, 4), (4, 3), (5, 2), (12, 13), (13, 12)) else None


def counter(x, y):
    """The counter's side, two panels to a block. The two uppermost rows lie behind the slab."""
    if y <= 2:
        return '#8ea79c'
    if y >= 14:
        return tone('#6f8a80', 0 if y == 14 else -14)
    return '#8ea79c' if x % 8 == 7 else '#c6d6cc' if y == 3 or x % 8 == 0 else COUNTER


def curtain(x, y):
    """The old bay curtain of saved wards, a whole cube of cloth: folds, and a hem at its foot."""
    c = ('#8faeaa', '#c5d5d0', '#e4e8d8', '#c5d5d0')[x % 4]
    return tone(c, -20) if y == 13 else tone(c, 8) if y > 13 else c


wall = picture('wall', flat(16, 16, WALL, 1, 1))
dado_ = picture('dado', drawn(dado)); picture('dado_sill', drawn(dado_sill))
floor_ = picture('floor', drawn(floor)); ceiling_ = picture('ceiling', drawn(ceiling))
picture('light', drawn(lamp(True))); picture('light_off', drawn(lamp(False)))
picture('glass', drawn(glass)); picture('counter', drawn(counter)); picture('curtain', drawn(curtain))
picture('enamel', flat(16, 16, ENAMEL, 11, 1)); picture('steel', flat(16, 16, STEEL, 12, 1)); picture('ceramic', flat(16, 16, CERAMIC, 13, 1))
picture('rubber', flat(16, 16, RUBBER, 14, 1)); picture('sheet', flat(16, 16, LINEN, 15, 1))
picture('blanket', drawn(lambda x, y: STRIPE if x % 4 == 1 else BLANKET))
picture('worktop', drawn(lambda x, y: tone(TOP, {(3, 2): -8, (11, 9): -8, (13, 4): -6, (5, 12): -8, (8, 6): 5, (1, 8): 5}.get((x, y), 0))))

FURTHER = {
    'wall': (24, [(marked(wall, """
        ................
        ................
        .....1..........
        .....2..........
        ......2.........
        ......2.........
        ......1.........
        .......2........
        .......2........
        ........1.......
        ................
        ................
        ................
        ................
        ................
        ................""", '#76867f'), 1), (marked(wall, """
        ................
        ................
        ................
        ................
        ................
        ................
        ................
        ................
        ................
        ................
        ................
        .........23.....
        .........332....
        ................
        ................
        ................""", '#93a69f'), 1)]),
    'dado': (20, [(marked(dado_, """
        ................
        ................
        ............1...
        ...........2....
        ...........2....
        ..........2.....
        .........21.....
        ........1.......
        ................
        ................
        ................
        ................
        ................
        ................
        ................
        ................""", '#4f6664'), 1), (marked(dado_, """
        ................
        ................
        ................
        ................
        ................
        ................
        ................
        ................
        ................
        .....44.........
        ......4.........
        ................
        ................
        ................
        ................
        ................""", '#d5d6c6'), 1)]),
    'floor': (20, [(marked(floor_, """
        ................
        ................
        ................
        ................
        ................
        ................
        ................
        ................
        ................
        .........1......
        ..........1.....
        ...........2....
        ...........12...
        .............1..
        ................
        ................""", '#5e6c68'), 1), (drawn(lambda x, y: tone(floor(x, y), -7) if 8 < x and 0 < y < 8 else floor(x, y)), 1), (marked(floor_, """
        ................
        ................
        ................
        ................
        ................
        ................
        ................
        ................
        ................
        .33.............
        .3..............
        ................
        ................
        ................
        ................
        ................""", '#8a9b94'), 1)]),
    'ceiling': (30, [(marked(ceiling_, """
        ................
        ................
        ................
        .....11.........
        ...11111122.....
        ..1111111112....
        ..21111111112...
        ...2211111112...
        .....2111112....
        ......22222.....
        ................
        ................
        ................
        ................
        ................
        ................""", '#a08c62'), 1), (marked(ceiling_, """
        ................
        ................
        .........1......
        .........2......
        ........2.......
        ........2.......
        .......2........
        ......1.........
        ................
        ................
        ................
        ................
        ................
        ................
        ................
        ................""", '#7d877f'), 1)]),
}


# ------------------------------------------------------------------------------------------------ the column, the call panel, the doors
VALVES = {'o': '#8fa29c', 'g': '#4f9a5c', 'G': '#3d7c4a', 'y': '#d1b04a', 'Y': '#a98b36', 'w': '#f4f5ec', 'W': '#c3cabf', 'k': '#4a5553', 't': '#a3b1a9'}


def trunk(x, y):
    """The column's enamel trunk, whose edges run on from block to block."""
    return {0: RIM, 1: '#e6e9df', 14: '#b9c4bb', 15: RIM}.get(x, '#d3d8cd')


column_side = picture('column_side', drawn(trunk))


def column():
    """What a bed's nurse plugs in: green, yellow and white outlets, each a cap over its opening, with a label beside it."""
    im = column_side.copy()
    for y, a, b in ((1, 'g', 'G'), (6, 'y', 'Y'), (11, 'w', 'W')):
        for dy, row in enumerate(('oooo', f'o{a}{b}o', 'okko', 'oooo')):
            for dx, c in enumerate(row):
                put(im, 3 + dx, y + dy, VALVES[c])
        for x in range(8, 13):
            put(im, x, y + 1, VALVES['t'])
        for x in range(8, 11):
            put(im, x, y + 3, VALVES['t'])
    return im


def call():
    """The call panel, framed in red, the red cross above the call button that hangs on it. The button covers the pixels from 5 to 11 across and 5 and a half to 10
    and a half down."""
    im = flat(16, 16, ENAMEL, 17, 1)
    for i in range(16):
        for x, y in ((i, 0), (0, i)):
            put(im, x, y, '#b9605c')
        for x, y in ((i, 15), (15, i)):
            put(im, x, y, '#a04a48')
    for x, y in ((7, 2), (8, 2), (6, 3), (7, 3), (8, 3), (9, 3), (7, 4), (8, 4)):
        put(im, x, y, '#a9504e')
    for x in range(4, 9):
        put(im, x, 12, '#8fa29c'); put(im, x, 13, '#c3cabf')
    put(im, 11, 12, '#8fa29c'); put(im, 10, 12, RED)
    return im


picture('column', column()); picture('call', call())


def door():
    """An enamel door hung at the left of its picture: wired glass and a red plate above, a panel, a pull handle and a steel kick plate below."""
    upper, lower = flat(16, 16, DOOR, 31, 1), flat(16, 16, DOOR, 32, 1)
    for im in (upper, lower):
        for y in range(16):
            put(im, 0, y, tone(DOOR, 10)); put(im, 15, y, '#809a94')
    for x in range(16):
        put(upper, x, 0, tone(DOOR, 14)); put(lower, x, 15, '#809a94')
    for y in range(2, 12):
        for x in range(3, 13):
            edge = '#789a98' if x == 3 or y == 2 else '#e0e2d2' if x == 12 or y == 11 else None
            wire = (x - 4) % 3 == 2 or (y - 3) % 3 == 2
            put(upper, x, y, edge or ('#9ab7ab' if wire else '#b8d0c1'))
    for x in range(5, 11):
        put(upper, x, 13, '#b9605c'); put(upper, x, 14, '#a04a48')
    for y in range(1, 11):
        for x in range(3, 13):
            if x in (3, 12) or y in (1, 10):
                put(lower, x, y, '#9fb4a9' if x == 3 or y == 1 else '#e0e2d2')
    for y in range(3, 8):
        put(lower, 10, y, '#d9dfd0' if y == 3 else '#7f9390'); put(lower, 11, y, tone(DOOR, -24))
    for x in range(3, 13):
        put(lower, x, 12, SHINE); put(lower, x, 13, STEEL); put(lower, x, 14, SHADE)
    return lower, upper


for half, im in zip(('lower', 'upper'), door()):
    picture('door_' + half, im)


# ------------------------------------------------------------------------------------------------ the furniture
def sheet(name):
    SHEETS.append(Boxwork(HOME + name))
    return SHEETS[-1]


def crumbs(first, *others):
    """The materials a model names, the one its crumbs are made of first."""
    return {m: PREFIX + {'linen': 'sheet'}.get(m, m) for m in (first, *others)}


def turned(im):
    """What is drawn as the map shows it, north above, is handed on the way a person before the piece sees it."""
    return im.rotate(180)


POST = dict(all_=tube(ENAMEL, 1, lift=16), down=even(RUBBER))
LEG = dict(all_=tube(STEEL, 1, lift=20), down=even(RUBBER))

# The bed. Its head is at the north end and stands to the wall; linen shows about the pillow, and from the sheet's hem on the blue blanket runs over both
# halves without a break, down the sides, to two pale bands before the foot.
B = sheet('beds'); b = B.box


def bedding(z, x, wide, down=False):
    """The color of the made bed so far from its head and so far across it, or, on its sides, so far down."""
    stripe = x == 2 if down else x in (1, 5, 8, 12)
    if z < 7:
        c = LINEN
    elif z == 7:
        return '#c6caba' if not down or x < 3 else '#a9aea0'
    elif z == 8:
        c = '#4a6d78'
        return c if not down or x < 3 else '#3f5d67'
    else:
        c = BAND if z in (26, 28) else STRIPE if stripe else BLANKET
    if down:
        return tone(c, 10 if x == 0 else -34 if x == 3 else 0)
    return tone(c, -10 if x == wide - 1 else 5 if x == 0 else 0)


def bed_top(start):
    im = Image.new('RGBA', (14, 16))
    for y in range(16):
        for x in range(14):
            put(im, x, y, bedding(start + y, x, 14))
    if start == 0:
        for x in range(1, 13):
            put(im, x, 5, '#c6caba')
    return turned(im)


def bed_side(start, west):
    im = Image.new('RGBA', (16, 4))
    for y in range(4):
        for x in range(16):
            put(im, x, y, bedding(start + (x if west else 15 - x), y, 4, True))
    return im


def bed_end(w, h):
    im = Image.new('RGBA', (w, h))
    for y in range(h):
        for x in range(w):
            c = STRIPE if x in (1, 5, 8, 12) else BLANKET
            put(im, x, y, tone(c, 10 if y == 0 else -34 if y == h - 1 else 0))
    return im


pillow = art("""
    wwwwwwwwwwww
    wllllllllllc
    wllllllllllc
    wllllllllllc
    cccccccccccd""", {'w': '#f7f2e4', 'l': '#ece9dc', 'c': '#cfd0c1', 'd': '#b6c1b5'})
pillow_side = lambda w, h: art(['w' * (w - 1) + 'l', 'c' * (w - 1) + 'd'], {'w': '#efecdf', 'l': '#e0ddcf', 'c': '#c6caba', 'd': '#b2bbaf'})
frame = dict(all_=plate(ENAMEL, 8, -24), east=lying(ENAMEL, 8), west=lying(ENAMEL, 8), up=None, down='#enamel')
rail = dict(all_=lying(ENAMEL, 14), up=even(tone(ENAMEL, 10)), down=even(tone(ENAMEL, -24)), east=None, west=None)
B.piece('bed_head', [
    b(1, 3, 0, 15, 5, 16, **frame), b(1, 5, 0, 15, 9, 16, None, up=bed_top(0), west=bed_side(0, True), east=bed_side(0, False), north='#linen', south='#blanket'),
    b(2, 9, 0, 14, 11, 5, pillow_side, up=turned(pillow), down=None),
    b(1, 0, 1, 3, 15, 3, up=even(tone(ENAMEL, 14)), **POST), b(13, 0, 1, 15, 15, 3, up=even(tone(ENAMEL, 14)), **POST), b(3, 12, 1, 13, 14, 3, **rail)], **crumbs('blanket', 'linen', 'enamel'))
B.piece('bed_foot', [
    b(1, 3, 0, 15, 5, 16, **frame), b(1, 5, 0, 15, 9, 16, None, up=bed_top(16), west=bed_side(16, True), east=bed_side(16, False), north='#blanket', south=bed_end),
    b(1, 0, 13, 3, 12, 15, up=even(tone(ENAMEL, 14)), **POST), b(13, 0, 13, 15, 12, 15, up=even(tone(ENAMEL, 14)), **POST), b(3, 10, 13, 13, 12, 15, **rail)], **crumbs('blanket', 'enamel'))

# Seats of the same blue, in vinyl with a welt around them, on steel tube.
B = sheet('seats'); b = B.box
cushion = dict(all_=lambda w, h: plate(BLANKET, 16, -26)(w, h), up=plate(BLANKET, 22, -20), down=even(tone(BLANKET, -40)))
legs = lambda at, high: [b(x, 0, z, x + 2, high, z + 2, up=even(SHINE) if high > 8 else None, **LEG) for x, z in at]
B.piece('chair', [b(2, 7, 2, 14, 9, 14, **cushion), *legs(((2, 2), (12, 2)), 7), *legs(((2, 12), (12, 12)), 16), b(3, 10, 12, 13, 16, 14, **cushion)], **crumbs('blanket'))
B.piece('stool', [b(2, 7, 2, 14, 9, 14, **cushion), *legs(((3, 3), (11, 3), (3, 11), (11, 11)), 7)], **crumbs('blanket'))

# Cupboards and tables.
B = sheet('cupboards'); b = B.box
CUP = {'l': '#eceee4', 'b': ENAMEL, 'c': '#cdd3c8', 'd': '#a9b4ab', 'r': RIM, 's': SHINE, 'S': '#7f9390', 'k': SHADE}
slab = lambda base: lambda w, h: art(['l' * w, 'd' * w], {'l': tone(base, 12), 'd': tone(base, -46)})
STAFF = {'l': '#c6d6cc', 'b': COUNTER, 'd': '#8ea79c', 'p': '#6f8a80', 'P': tone('#6f8a80', -14), 's': '#c8d2cb', 'S': '#5f7a71'}
staff = art("""
    dddddddddddddddd
    lllllllblllllllb
    lbbssbbdlbbssbbd
    dddddddddddddddd
    lllllllblllllllb
    lbbbbbbdlbbbbbbd
    lbbbbsbdlsbbbbbd
    lbbbbSbdlSbbbbbd
    lbbbbbbdlbbbbbbd
    lbbbbbbdlbbbbbbd
    lbbbbbbdlbbbbbbd
    lbbbbbbdlbbbbbbd
    pppppppppppppppp
    PPPPPPPPPPPPPPPP""", STAFF)
B.piece('counter', [b(0, 0, 0, 16, 14, 16, '#counter', south=staff, up=None, down=even('#6f8a80')), b(0, 14, 0, 16, 16, 16, slab(TOP), up='#worktop', down=None),
                    b(3, 9, .4, 7, 10, 1.1, '#steel')], **crumbs('counter', 'worktop', 'steel'))
basin = art("""
    ssssssssssss
    lllllrllllld
    lbbbbrlbbbbd
    lbbSbrlSbbbd
    lbbSbrlSbbbd
    lbbbbrlbbbbd
    lbbbbrlbbbbd
    lbbbbrlbbbbd
    cccccrcccccd
    dddddddddddd""", {**CUP, 's': '#9aa79e'})
plain = lambda w, h: plate(ENAMEL, 9, -40)(w, h)
rim_top = art("""
    llllllllllll
    llrllllllbll
    ldddddddddel
    lde......del
    lde......del
    lde......del
    lde......del
    lde......del
    lde......del
    leeeeeeeeeel
    llllllllllll""", {'l': tone(CERAMIC, 10), 'd': tone(CERAMIC, -4), 'e': tone(CERAMIC, 4), 'r': RED, 'b': '#5f8fb0', '.': CERAMIC})
rim = B.whole(2, 13, 3, 14, 15, 14, plate(CERAMIC, 12, -26), up=rim_top)
inner = even(tone(CERAMIC, -16))
B.piece('sink', [
    b(2, 0, 4, 14, 10, 14, plain, north=basin, up=None), b(1, 10, 2, 15, 13, 15, plate(CERAMIC, 12, -38), up=even(tone(CERAMIC, -3)), down=even(tone(CERAMIC, -44))),
    b(2, 13, 3, 4, 15, 14, of=rim, east=inner, down=None), b(12, 13, 3, 14, 15, 14, of=rim, west=inner, down=None),
    b(4, 13, 3, 12, 15, 5, of=rim, south=inner, down=None, east=None, west=None), b(4, 13, 12, 12, 15, 14, of=rim, north=inner, down=None, east=None, west=None),
    b(7, 15, 11, 9, 16, 14, even(STEEL), up=art(['sk', 'sk', 'ss'], CUP), north=even(SHADE)),
    b(4, 13, 5, 12, 13.2, 12, None, up=art("""
        dddddddd
        dbbbbbbb
        dbbbbbbb
        dbbkkbbb
        dbbbbbbb
        dbbbbbbb
        dbbbbbbb""", {'d': '#c3cbc4', 'b': '#dde5e0', 'k': '#7f9390'}))], **crumbs('ceramic', 'enamel'))
locker = art("""
    llllllllllllll
    lbbbbbbbbbbbbd
    lbbbbSSSSbbbbd
    lbbbbbbbbbbbbd
    rrrrrrrrrrrrrr
    llllllllllllld
    lbbbbbbbbbbbbd
    lbbbbbbbccccbd
    lbbbbbbbbbbbbd
    lbbbbbbbbbbbbd
    lbbbbbbbbbbbbd
    lccccccccccccd
    dddddddddddddd""", CUP)
B.piece('bedside', [b(1, 3, 1, 15, 16, 15, plain, north=locker, up=plate(ENAMEL, 14, -18)), *[b(x, 0, z, x + 2, 3, z + 2, up=None, **POST) for x, z in ((2, 2), (12, 2), (2, 12), (12, 12))],
                    b(3, 9, .4, 7, 10, 1.1, even('#7f9390'), up=even(SHINE))], **crumbs('enamel'))
B.piece('table', [b(0, 14, 0, 16, 16, 16, slab(ENAMEL), up='#enamel', down=even(tone(ENAMEL, -40))),
                  *[b(x, 0, z, x + 2, 14, z + 2, up=None, **POST) for x, z in ((2, 2), (12, 2), (2, 12), (12, 12))]], **crumbs('enamel'))


# ------------------------------------------------------------------------------------------------ what stands and hangs about the beds
B = sheet('bed_unit'); b = B.box
UNIT = {**VALVES, 'l': '#f0efe2', 'n': '#dfe2d6', 'c': '#c3ccc1', 'd': RIM, 'r': RED, 'R': '#8e302c', 'h': '#de7268', 's': '#a3b1a9', 'f': '#6e8583', 'p': '#edf0d8', 'q': '#cddbc7'}
strip = art("""
    llllllllllllllll
    nnnnnnnnnnnnnnnn
    nnnnnnnnnnnnnnnn
    nnnnnnnnnnnnnnnn
    cccccccccccccccc
    cooocooochrcwwwc
    cogocoyocrRcwkwc
    cokocokoccccwwsc
    cccccccccccccccc
    dddddddddddddddd""", UNIT)
B.piece('bed_unit', [
    b(0, 3, 13, 16, 13, 16, plate('#dfe2d6', 16, -40), north=strip, up=even('#eceee4'), down=even('#a9b4ab')),
    b(5, 9, 9, 11, 12, 13, plate(STEEL, 26, -30), up=even(SHINE), south=None, down=art("""
        ffffff
        fpppqf
        fqppqf
        ffffff""", UNIT))], **crumbs('enamel'))

B = sheet('monitor'); b = B.box
SCREEN = {'b': '#3b4646', 'l': '#586664', 'd': '#283131', 's': '#121c19', 'g': '#7fe08a', 'y': '#e0c45a', 'u': '#3f86a8', 'r': RED, 'e': '#5fb36c'}
screen = art("""
    llllllllll
    lsssgssyyd
    lsssgssuud
    lssgsgsssd
    lggssgsggd
    lssssggssd
    lssssssssd
    deedddddrd""", SCREEN)
vents = art("""
    llllllllll
    lbbbbbbbbd
    lbbSSSSbbd
    lbbbbbbbbd
    lbbSSSSbbd
    lbbbbbbbbd
    lbbSSSSbbd
    dddddddddd""", {**CUP, 'S': '#8fa099'})
pole = even('#98a9a5')
B.piece('monitor', [b(7.5, 0, 7.5, 8.5, 6, 8.5, pole, up=None), b(7, 5, 7, 9, 7, 9, plate(STEEL, 26, -30)),
                    b(3, 6, 6, 13, 14, 10, plate(ENAMEL, 16, -46), north=screen, south=vents)], occlusion=False, **crumbs('enamel'))
foot = dict(all_=lying(STEEL, 20), up=lying(STEEL, 14), down=even(SHADE))
B.piece('monitor_stand', [
    b(2, 0, 7, 14, 1.5, 9, **foot), b(7, 0, 2, 9, 1.5, 14, '#steel', up='#steel'),
    *[b(x, 0, z, x + 1.5, 1.25, z + 1.5, '#rubber') for x, z in ((1.5, 7.25), (13, 7.25), (7.25, 1.5), (7.25, 13))],
    b(7.5, 1.5, 7.5, 8.5, 16, 8.5, pole, down=None)], occlusion=False, **crumbs('rubber', 'steel'))

# A lens with a light behind it, low at the wall.
B = sheet('night_light'); b = B.box
B.piece('night_light', [b(5, 2, 14, 11, 5, 16, plate(ENAMEL, 12, -40), north=art("""
    callac
    callac
    cddddc""", {'l': '#f6dca0', 'a': '#e8c27a', 'd': '#c79f55', 'c': '#a98b56'}))], **crumbs('enamel'))

B = sheet('trolley'); b = B.box
BODY = '#5f7f99'
CART = {'l': '#7896ad', 'b': BODY, 'd': '#3e586c', 's': '#c8d2d6', 'S': '#93a5ae'}
drawers = art("""
    dddddddddddd
    llllllllllld
    lbbbssssbbbd
    dddddddddddd
    llllllllllld
    lbbbssssbbbd
    dddddddddddd
    llllllllllld
    lbbbssssbbbd
    dddddddddddd""", CART)
wheel = dict(all_='#rubber', up=None)
B.piece('trolley', [
    b(2, 3, 3, 14, 13, 13, plate(BODY, 14, -34), north=drawers, up=None, down=even('#3e586c')),
    b(1, 13, 2, 15, 14, 14, even(SHINE), up=plate(STEEL, 34, -24), down=even(SHADE)), b(2, 14, 12.5, 14, 15, 13.5, even(SHINE), down=None),
    *[b(x, 0, z, x + 1.5, 3, z + 1.5, **wheel) for x, z in ((2.5, 3.5), (12, 3.5), (2.5, 11), (12, 11))]], **crumbs('rubber'))

B = sheet('bag'); b = B.box
BAG = {'o': '#9fb8b2', 'b': '#d8e6e2', 'w': '#f4f5ee', 'f': '#b9d6cf', 'F': '#a3c4bc'}
B.piece('drip', [
    b(3, 0, 7.5, 13, 1, 8.5, pole), b(7.5, 0, 3, 8.5, 1, 13, pole), b(7.75, 1, 7.75, 8.25, 30, 8.25, pole, down=None), b(5, 28, 7.75, 11, 28.5, 8.25, pole),
    b(4.75, 20, 7.25, 7.25, 26, 8.75, None, up=even('#9fb8b2'), down=even('#8fa9a2'), **{f: art(['ooo', 'bbo', 'wwo', 'wwo', 'ffF', 'fFF'], BAG) for f in ('north', 'south')},
      **{f: art(['oo', 'bo', 'bo', 'bo', 'fF', 'FF'], BAG) for f in ('east', 'west')})], occlusion=False, **crumbs('steel'))

# The call button hangs on the call panel; it is drawn as it is seen there. Pressed, its cap stands less far out.
B = sheet('call_button'); b = B.box
bezel = art("""
    llllld
    leeeed
    leeeed
    leeeed
    dddddd""", {'l': '#f3efe0', 'e': '#d3d5c9', 'd': RIM})
cap = art("""
    hpr
    prr
    rrd""", {'h': '#f0a097', 'p': '#de7268', 'r': RED, 'd': '#8e302c'})
CALL_BUTTON = {name: [b(5, 0, 5.5, 11, 1, 10.5, even('#9fb1ab'), up=bezel), b(6.5, 1, 6.5, 9.5, high, 9.5, even('#8e302c'), up=cap, down=None)]
               for name, high in (('call_button', 2.25), ('call_button_pressed', 1.4))}
for name, elements in CALL_BUTTON.items():
    B.piece(name, elements)


# ------------------------------------------------------------------------------------------------ the curtains, the chart's station and the call lights (0.4.590)
def drawn_before():
    out = {}
    # 0.4.590 (owner: "hospital curtains need improvement"): what is new from here on is drawn at sixteen pixels to the block, one
    # texel to a model pixel. The bed curtains are cubicle curtains: a header tape with eyelets, a band of open mesh, a seam, cloth
    # in folds, and a turned hem. Each sprite's left half is a fold standing toward the eye and its right half a fold lying back,
    # so a face takes its columns from the side it is seen from.
    def small(name):
        im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
        out[name] = im
        return im.load()
    def rgb(c):return tuple(int(c[i:i+2],16) for i in (1,3,5))
    def mix(c,to,k):
        a,b=rgb(c),rgb(to);return tuple(round(a[i]+(b[i]-a[i])*k) for i in range(3))+(255,)
    def solid(c):return rgb(c)+(255,)
    NEAR=['#a9cfd6','#86b3bf','#86b3bf','#78a6b3','#86b3bf','#86b3bf','#a9cfd6','#78a6b3']
    FAR=['#5a8593','#6c98a6','#6c98a6','#5a8593','#6c98a6','#6c98a6','#7aa5b2','#5a8593']
    FOLDS=NEAR+FAR
    PLEATS=['#9cc5cf','#6c98a6','#86b3bf','#557d8c','#9cc5cf','#6c98a6','#9cc5cf','#557d8c','#86b3bf','#6c98a6','#9cc5cf','#557d8c','#86b3bf','#9cc5cf','#6c98a6','#557d8c']
    def upper(name,cols,open_mesh):
        px=small(name)
        for x in range(16):
            eyelet=x%3==1 if open_mesh else x%2==1
            px[x,1]=solid('#6f7f7e') if eyelet else solid('#eceee4')
            for y in range(2,7):
                thread='#dbe6df' if (x<8 if open_mesh else x%2==0) else '#bccdc8'
                if open_mesh:
                    if y%2==0 or x%2==0:px[x,y]=solid(thread)
                else:px[x,y]=mix(thread,'#000000',.12 if y==4 else 0)
            px[x,7]=mix(cols[x],'#000000',.35)
            for y in range(8,16):px[x,y]=solid(cols[x])
    def lower(name,cols):
        px=small(name)
        for x in range(16):
            for y in range(9):px[x,y]=solid(cols[x])
            px[x,9]=mix(cols[x],'#000000',.3)
            for y in (10,11):px[x,y]=mix(cols[x],'#ffffff',.18)
            px[x,12]=mix(cols[x],'#000000',.4)
    upper('curtain_upper',FOLDS,True);lower('curtain_lower',FOLDS)
    upper('curtain_bunch_upper',PLEATS,False);lower('curtain_bunch_lower',PLEATS)
    # Steel for what is new: a track's bands on the left, and four columns that run true down a rod or a pipe on the right.
    px=small('steel16')
    for y in range(16):
        row='#b4c1ba' if y==0 else '#5d7271' if y in (13,15) else '#98a9a5' if y==5 else '#8a9c9a'
        for x in range(12):px[x,y]=solid('#5d7271' if y==8 and x%4==1 else row)
        for x,c in zip(range(12,16),('#b4c1ba','#93a5a2','#8a9c9a','#6c8180')):px[x,y]=solid(c)
    # The chart's carrier station (0.4.590, owner: "the room's vignette text should be highlighted and given a unique display
    # canister"): a cabinet, a clear chamber with the carrier standing in it, and the pipe it came down.
    px=small('tube_front')
    for x in range(10):
        for y in range(12):px[x,y]=solid('#d9ddd2')
    for x in range(10):px[x,0]=solid('#f0ecdc');px[x,11]=solid('#7c9591')
    for y in range(12):px[0,y]=solid('#7c9591');px[9,y]=solid('#7c9591')
    for x in range(2,8):px[x,2]=solid('#a9b8b0');px[x,7]=solid('#a9b8b0')
    for y in range(2,8):px[2,y]=solid('#a9b8b0');px[7,y]=solid('#a9b8b0')
    px[6,4]=solid('#55605e');px[6,5]=solid('#55605e')
    for x in (3,4):px[x,3]=solid('#8a9893')
    for x in (2,4,6):px[x,9]=solid('#647c7a')
    px=small('tube_side')
    for x in range(10):
        for y in range(12):px[x,y]=solid('#d9ddd2')
    for x in range(10):px[x,0]=solid('#f0ecdc');px[x,11]=solid('#7c9591')
    for y in range(12):px[0,y]=solid('#7c9591');px[9,y]=solid('#7c9591')
    for x,y in ((3,8),(7,3)):px[x,y]=solid('#c3cbc1')
    px=small('tube_glass')
    for y in range(12):px[0,y]=solid('#cfe0da');px[5,y]=solid('#cfe0da')
    for x in range(6):px[x,0]=solid('#cfe0da');px[x,11]=solid('#cfe0da')
    for x,y in ((1,2),(1,3),(2,4),(4,8),(4,9)):px[x,y]=solid('#eef5f0')
    px=small('tube_carrier')
    for x in range(3):
        px[x,0]=solid('#a8553c');px[x,8]=solid('#a8553c')
        for y in range(1,8):px[x,y]=solid('#efe8d2')
    for y in range(1,8):px[2,y]=solid('#d9d0b6')
    for y in (2,4,6):px[0,y]=solid('#8b8a7a');px[1,y]=solid('#8b8a7a')
    px[1,4]=solid('#efe8d2')
    for x in range(4,7):
        for y in range(3):px[x,y]=solid('#a8553c')
    px[5,1]=solid('#7d3c2a')
    px=small('tube_pipe')
    for y in range(16):
        for x,c in enumerate(('#e3e7dc','#d3d9cf','#c9d0c6','#b9c3ba','#9fada6')):px[x,y]=solid('#7c9591' if y in (3,12) else c)
    for name,dome,core in (('call_dome','#cfd6cc','#e6eae0'),('call_dome_on','#f2a35a','#ffe0a8')):
        px=small(name)
        for x in range(4):
            for y in range(2):px[x,y]=solid(dome)
        px[1,0]=solid(core);px[2,0]=solid(core)
        for x in range(4):
            for y in range(4,8):px[x,y]=solid(dome)
        for x in (1,2):
            for y in (5,6):px[x,y]=solid(core)
        for x in range(6):
            for y in range(10,16):px[x,y]=solid('#d9ddd2')
        for x in range(6):px[x,10]=solid('#7c9591');px[x,15]=solid('#7c9591')
        for y in range(10,16):px[0,y]=solid('#7c9591');px[5,y]=solid('#7c9591')
    return out


def station():
    built = {}
    # 0.4.590: parts drawn at sixteen pixels, every face given its own texels. A face is (texture, [u0, v0, u1, v1]) or, lit from
    # within, (texture, uv, light).
    def part(a,b,**faces):
        out={}
        for name,spec in faces.items():
            out[name]={'texture':'#'+spec[0],'uv':list(spec[1])}
            if len(spec)>2:out[name]['neoforge_data']={'block_light':spec[2],'sky_light':spec[2]}
        e={'from':list(a),'to':list(b),'faces':out}
        if any(len(spec)>2 for spec in faces.values()):e['shade']=False
        return e
    def round_(t,uv,**more):return {f:(t,uv)+tuple(more.get('light',())) for f in ('north','south','east','west')}
    for lit in (False,True):
        t='call_dome_on' if lit else 'call_dome';glow=(15,) if lit else ()
        built[t]=[part((5,15,5),(11,16,11),**round_(t,[0,10,6,11]),down=(t,[0,10,6,16])),
            part((6,13,6),(10,15,10),**round_(t,[0,0,4,2],light=glow),down=(t,[0,4,4,8])+glow)]
    built['tube_base']=[part((4,0,4),(12,1,12),**round_('steel16',[0,9,8,10])),
        part((3,1,3),(13,13,13),north=('tube_front',[0,0,10,12]),south=('tube_side',[0,0,10,12]),east=('tube_side',[0,0,10,12]),west=('tube_side',[0,0,10,12])),
        part((2,13,2),(14,14,14),**round_('steel16',[0,5,12,6]),up=('steel16',[0,1,12,13]),down=('steel16',[0,1,12,13])),
        part((5,14,5),(11,16,11),**round_('steel16',[0,1,6,3]))]
    built['tube_station']=[part((4,0,4),(12,2,12),**round_('steel16',[0,1,8,3]),up=('steel16',[0,1,8,9])),
        part((5,2,5),(11,14,11),**round_('tube_glass',[0,0,6,12])),
        part((6.5,3,6.5),(9.5,12,9.5),**round_('tube_carrier',[0,0,3,9],light=(12,)),up=('tube_carrier',[4,0,7,3],12)),
        part((4,14,4),(12,16,12),**round_('steel16',[0,1,8,3]),up=('steel16',[0,1,8,9]),down=('steel16',[0,1,8,9])),
        part((7,14.5,3.5),(9,15.5,4),north=('call_dome_on',[1,5,3,6],15),east=('call_dome_on',[1,5,1.5,6],15),west=('call_dome_on',[1,5,1.5,6],15),
            up=('call_dome_on',[1,5,3,5.5],15),down=('call_dome_on',[1,5,3,5.5],15))]
    built['tube_pipe']=[part((5.5,0,5.5),(10.5,16,10.5),**round_('tube_pipe',[0,0,5,16])),
        part((4,15,4),(12,16,12),**round_('steel16',[0,1,8,2]),down=('steel16',[0,1,8,9]))]
    return built


def curtains():
    result={}
    def put(path,value):result[path]=value
    # The bed curtains (0.4.590). Cloth two blocks high on a ceiling track, joined like panes. Each half of a run is three strips
    # of cloth a pixel thick, standing in two planes a pixel apart, so the folds are real and a fold's two sides take the light
    # and the dark of the sprite; the strips in the back plane hang a pixel shorter, so the hem is not a ruled line. The top of
    # the upper half is open mesh. Where a curtain is pulled back its cloth hangs bunched at the end of the run, and the track
    # runs on alone. A drop rod holds the track wherever it turns, ends or meets another, and nowhere else.
    def quad(t,uv,cull=None):
        f={'texture':'#'+t,'uv':list(uv)}
        if cull:f['cullface']=cull
        return f
    STRIPS=((0,3,'a'),(3,4,'b'),(4,7,'a'))
    def strips(t,top,bottoms):
        out=[]
        for z0,z1,plane in STRIPS:
            x0,x1=(7,8) if plane=='a' else (8,9);y0=bottoms[plane];v0,v1=16-top,16-y0
            near,far=[z0,v0,z1,v1],[8+z0,v0,8+z1,v1]
            out.append({'from':[x0,y0,z0],'to':[x1,top,z1],'faces':{
                'east':quad(t,near if plane=='b' else far),'west':quad(t,near if plane=='a' else far),
                'north':quad(t,[8,v0,9,v1],'north' if z0==0 else None),'south':quad(t,[8,v0,9,v1])}})
        return out
    def middle(t,top,bottom):
        v0,v1=16-top,16-bottom
        return {'from':[7,bottom,7],'to':[9,top,9],'faces':{f:quad(t,[6,v0,8,v1] if f in ('east','west') else [9,v0,11,v1]) for f in ('north','south','east','west')}}
    def bunch(t,top,bottoms):
        out=[]
        for z in range(5):
            wide=z%2==0;x0,x1=(6,10) if wide else (7,9);y0=bottoms['a' if wide else 'b'];v0,v1=16-top,16-y0
            column=(0,3,4,7,6)[z];faces={'east':quad(t,[column,v0,column+1,v1]),'west':quad(t,[column,v0,column+1,v1])}
            if wide:faces['north']=quad(t,[8,v0,12,v1]);faces['south']=quad(t,[8,v0,12,v1])
            out.append({'from':[x0,y0,z],'to':[x1,top,z+1],'faces':faces})
        return out
    track_side={'from':[7,15,0],'to':[9,16,7],'faces':{'east':quad('steel16',[0,8,7,9]),'west':quad('steel16',[0,8,7,9]),'north':quad('steel16',[0,8,2,9],'north'),
        'up':quad('steel16',[0,1,2,8]),'down':quad('steel16',[2,9,4,16])}}
    track_post={'from':[7,15,7],'to':[9,16,9],'faces':{**{f:quad('steel16',[0,8,2,9]) for f in ('north','south','east','west')},'up':quad('steel16',[0,1,2,3]),'down':quad('steel16',[2,9,4,11])}}
    rod={'from':[7.5,16,7.5],'to':[8.5,32,8.5],'faces':{f:quad('steel16',[13,0,14,16]) for f in ('north','south','east','west')}}
    whole,short={'a':3,'b':4},{'a':0,'b':0}
    curtain_models={
        'lower_side':strips('curtain_lower',16,whole),'lower_post':[middle('curtain_lower',16,3)],
        'upper_side':strips('curtain_upper',15,short),'upper_post':[middle('curtain_upper',15,0)],
        'rail_side':[track_side],'rail_post':[track_post],'rod':[rod],
        'bunch_lower':bunch('curtain_bunch_lower',16,whole),'bunch_upper':bunch('curtain_bunch_upper',15,short),
    }
    for name,elements in curtain_models.items():
        materials=sorted({f['texture'][1:] for e in elements for f in e['faces'].values()})
        obj={'ambientocclusion':False,'textures':{**{m:PREFIX+m for m in materials},'particle':PREFIX+'curtain_lower'},'elements':elements}
        if name in ('upper_side','upper_post'):obj['render_type']='minecraft:cutout'
        put(f'models/block/night_ward_curtain_{name}.json',obj)
    turns=(('north',0),('east',90),('south',180),('west',270))
    def apply(name,y=0):
        out={'model':f'the_oldest_house:block/night_ward_curtain_{name}'}
        if y:out['y']=y
        return out
    multipart=[]
    for half in ('lower','upper'):
        multipart.append({'when':{'part':half,'gather':'none'},'apply':apply(half+'_post')})
        for direction,y in turns:multipart.append({'when':{'part':half,'gather':'none',direction:'true'},'apply':apply(half+'_side',y)})
        # The bunch hangs at the low end of the run (neg) or the high end (pos). The run lies north and south where the curtain
        # joins either way or joins nothing, east and west where it joins either of those: so every state draws its cloth,
        # a curtain pulled back to the end of its track included.
        for gather,north_south,east_west in (('neg',0,270),('pos',180,90)):
            multipart.append({'when':{'AND':[{'part':half,'gather':gather},{'OR':[{'north':'true'},{'south':'true'},{'east':'false','west':'false'}]}]},'apply':apply('bunch_'+half,north_south)})
            multipart.append({'when':{'AND':[{'part':half,'gather':gather},{'OR':[{'east':'true'},{'west':'true'}]}]},'apply':apply('bunch_'+half,east_west)})
    multipart.append({'when':{'part':'upper|rail'},'apply':apply('rail_post')})
    for direction,y in turns:multipart.append({'when':{'part':'upper|rail',direction:'true'},'apply':apply('rail_side',y)})
    bends=[]
    for bits in range(16):
        joined={d:bool(bits>>i&1) for i,(d,_) in enumerate(turns)}
        if joined in ({'north':True,'east':False,'south':True,'west':False},{'north':False,'east':True,'south':False,'west':True}):continue
        bends.append({'part':'upper|rail',**{d:'true' if on else 'false' for d,on in joined.items()}})
    multipart.append({'when':{'OR':bends},'apply':apply('rod')})
    put('blockstates/night_ward_curtain.json',{'multipart':multipart})
    return result


# ------------------------------------------------------------------------------------------------ the models and the states
KINDS = ('wall', 'dado', 'floor', 'ceiling', 'curtain', 'call_panel', 'window', 'bed_head', 'bed_foot', 'chair', 'bedside', 'table', 'stool', 'light', 'counter', 'sink', 'column',
         'light_off', 'bed_unit', 'monitor_stand', 'monitor', 'night_light', 'trolley', 'drip', 'tube_base', 'tube_station', 'tube_pipe', 'call_dome', 'call_dome_on')
TURNS = {'north': 0, 'east': 90, 'south': 180, 'west': 270}


def native(elements, particle=None, occlusion=True, cutout=False):
    named = sorted({f['texture'][1:] for e in elements for f in e['faces'].values()})
    return {'ambientocclusion': occlusion, 'textures': {**{n: PREFIX + n for n in named}, 'particle': PREFIX + (particle or named[0])}, 'elements': elements,
            **({'render_type': 'minecraft:cutout'} if cutout else {})}


def cube(material, **faces):
    """A whole block of one picture; a face named on its own has another."""
    return [{'from': [0, 0, 0], 'to': [16, 16, 16], 'faces': {f: {'texture': '#' + faces.get(f, material)} for f in ('north', 'south', 'east', 'west', 'up', 'down')}}]


def furnish():
    for s in SHEETS:
        FILES.update({f'models/block/night_ward_{name}.json': m for name, m in s.models().items()}); PICTURES[s.sheet.name[len(HOME):]] = s.sheet.image()
    of = {k: cube(k) for k in ('wall', 'floor', 'ceiling', 'curtain', 'light', 'light_off')}
    of['window'] = cube('glass')
    of['dado'] = cube('dado', up='dado_sill', down='dado_sill')
    of['column'] = cube('column_side', north='column', up='enamel', down='enamel'); of['call_panel'] = cube('column_side', north='call', up='enamel', down='enamel')
    for kind, elements in of.items():
        FILES[f'models/block/night_ward_{kind}.json'] = native(elements, {'window': 'glass', 'dado': 'dado'}.get(kind, 'enamel' if len({f['texture'] for f in elements[0]['faces'].values()}) > 1 else kind), cutout=kind == 'window')
    for kind, (_, marks) in FURTHER.items():
        for i, (im, _) in enumerate(marks, 1):
            picture(f'{kind}_{i}', im)
            FILES[f'models/block/night_ward_{kind}_{i}.json'] = native(cube(f'{kind}_{i}', **({'up': 'dado_sill', 'down': 'dado_sill'} if kind == 'dado' else {})), f'{kind}_{i}')
    for kind, elements in station().items():
        FILES[f'models/block/night_ward_{kind}.json'] = native(elements, occlusion=False, cutout=kind == 'tube_station')


def states():
    """Every kind faces four ways. The wall, the dado, the floor and the ceiling have further looks, of which the game takes one by the spot."""
    variants = {}
    for kind in KINDS:
        for facing, y in TURNS.items():
            if kind in FURTHER:
                plain, marks = FURTHER[kind]
                variants[f'facing={facing},kind={kind}'] = weighted([(f'block/night_ward_{kind}', plain)] + [(f'block/night_ward_{kind}_{i}', often) for i, (_, often) in enumerate(marks, 1)], y=y)
            else:
                variants[f'facing={facing},kind={kind}'] = {'model': f'the_oldest_house:block/night_ward_{kind}', **({'y': y} if y else {})}
    FILES['blockstates/night_ward.json'] = {'variants': variants}
    # The doors are the old ward's in this ward's pictures.
    for src in sorted((A / 'models/block').glob('ward_door_*.json')):
        FILES['models/block/night_' + src.name] = {**json.loads(src.read_text()), 'textures': {'bottom': PREFIX + 'door_lower', 'top': PREFIX + 'door_upper'}}
    FILES['blockstates/night_ward_door.json'] = json.loads((A / 'blockstates/institute_door.json').read_text().replace('the_oldest_house:block/ward_', 'the_oldest_house:block/night_ward_'))
    # 0.4.846: the glass is laid as the game lays its own panes, each half with its own half of the picture. Both halves had shown the right one, once mirrored,
    # so every gleam in the picture stood there twice.
    for shape in ('post', 'side', 'side_alt', 'noside', 'noside_alt'):
        FILES[f'models/block/night_ward_glass_{shape}.json'] = {'parent': 'minecraft:block/template_glass_pane_' + shape, 'textures': {'pane': PREFIX + 'glass', 'edge': PREFIX + 'enamel'}, 'render_type': 'minecraft:cutout'}
    FILES['blockstates/night_ward_glass.json'] = {'multipart': [
        {**({'when': {side: joined}} if side else {}), 'apply': {'model': f'the_oldest_house:block/night_ward_glass_{shape}', **({'y': y} if y else {})}}
        for shape, y, side, joined in (('post', 0, '', ''), ('side', 0, 'north', 'true'), ('side', 90, 'east', 'true'), ('side_alt', 0, 'south', 'true'), ('side_alt', 90, 'west', 'true'),
                                       ('noside', 0, 'north', 'false'), ('noside_alt', 0, 'east', 'false'), ('noside_alt', 90, 'south', 'false'), ('noside', 270, 'west', 'false'))]}
    variants = {}
    for face, x in (('floor', 0), ('wall', 90), ('ceiling', 180)):
        for facing, y in TURNS.items():
            if face == 'ceiling':
                y = (y + 180) % 360
            for powered in ('false', 'true'):
                variants[f'face={face},facing={facing},powered={powered}'] = {'model': 'the_oldest_house:block/night_ward_call_button' + ('_pressed' if powered == 'true' else ''), **({'x': x} if x else {}), **({'y': y} if y else {})}
    FILES['blockstates/night_ward_call_button.json'] = {'variants': variants}
    FILES.update(curtains())


if __name__ == '__main__':
    furnish(); states(); PICTURES.update(drawn_before())
    used = {ref[len(PREFIX):] for m in FILES.values() for ref in m.get('textures', {}).values()}
    assert used == set(PICTURES), ('pictures nothing uses, or models that name one nobody draws', used ^ set(PICTURES))
    finish(__doc__, 'night_ward', {HOME + n: im for n, im in PICTURES.items()}, FILES, 'the night-duty ward', record=False)

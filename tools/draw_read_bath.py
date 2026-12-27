#!/usr/bin/env python3
"""The quiet bathroom's fittings (0.4.842, docs/QUIET_ROOMS_0_4_842.md): every picture, model and state of read_bath_fitting
(labyrinth/HouseReadBathBlock.java names the pieces).

A pixel of a picture is a pixel of the model throughout. A piece is drawn facing north: whoever stands before it has the east on their left.
Run with --check to confirm the committed files.
"""
import math
import random
from PIL import Image
from redrawn import NS, art
from fittings import FACING_Y, Family, put

F = Family('read_bath_fitting', 'read_bath', 'HouseReadBathBlock.java', 'Bathroom fitting')
piece = F.piece

# ------------------------------------------------------------------------------------------------ colors, each from light to dark
CHROME = ('#f3f6f7', '#d2d8dc', '#b1b8be', '#8c949b', '#666e77', '#474e58')
BRASS = ('#e6d08a', '#cdb167', '#ad914c', '#8a713a', '#62502b')
COTTON = ('#f6f1e3', '#ece5d2', '#dcd3bc', '#beb398', '#998e74')
BLUE = ('#a9bfcb', '#86a3b6', '#66869e', '#4e6d85', '#3b5468')
RED = ('#cf8a69', '#b86e50', '#a05a40', '#844733', '#643426')
SAGE = ('#b3bfa3', '#98a789', '#7f9072', '#66765c', '#4e5b47')
PAINT = ('#f5efdf', '#eae3cf', '#ddd5bd', '#c7bda2', '#a69c81', '#7f755d')
WOOD = ('#b8976b', '#94744c', '#6d5335')
INK = {**{str(i): c for i, c in enumerate(PAINT)}, 'w': WOOD[0], 'v': WOOD[1], 'u': WOOD[2]}


def by_row(boxes):
    """Lists of boxes as one list."""
    return [b for more in boxes for b in (more if isinstance(more, list) else [more])]


# ------------------------------------------------------------------------------------------------ chrome pipe
def pipe(long, seed, upright=False, wide=2):
    """Bright along one side and dark along the other, with a gleam and a dull stretch here and there."""
    rnd = random.Random(seed); im = Image.new('RGBA', (long, wide)); bands = {1: (1,), 2: (1, 3), 3: (1, 0, 3), 4: (1, 0, 2, 4)}[wide]
    for v, k in enumerate(bands):
        for u in range(long):
            put(im, u, v, CHROME[k])
        for _ in range(long // 5):
            u, step = rnd.randrange(long), rnd.choice((-1, 1))
            for d in range(rnd.randint(1, 3)):
                put(im, u + d, v, CHROME[max(0, min(5, k + step))])
    return im.transpose(Image.Transpose.TRANSPOSE) if upright else im


PLATE = art("""
    1122
    1023
    1223
    2334""", {str(i): c for i, c in enumerate(CHROME)})


def pipes(sheet):
    """What the bathroom's plumbing is cut from: a pipe lying and upright, its top and its under side, a plate and a small end."""
    sheet.put('pipe_x', pipe(16, 1)); sheet.put('pipe_y', pipe(16, 2, True)); sheet.put('top_x', recolor(pipe(16, 3), {3: 2, 4: 3})); sheet.put('under_x', recolor(pipe(16, 4), {1: 2, 0: 1})); sheet.put('plate', PLATE)
    sheet.put('bit', art("""
        01
        13""", {str(i): c for i, c in enumerate(CHROME)}))


def recolor(im, steps, ramp=CHROME):
    """The same picture with some of its tones moved along their ramp."""
    from draw_cold_room_art import rgb
    to = {(*rgb(ramp[a]), 255): (*rgb(ramp[b]), 255) for a, b in steps.items()}; im = im.copy(); px = im.load()
    for y in range(im.height):
        for x in range(im.width):
            px[x, y] = to.get(px[x, y], px[x, y])
    return im


# ------------------------------------------------------------------------------------------------ the shower curtain
# Faded cream cotton, thin sea blue stripes across it. The cloth is fifty rows long, from the rail to the hem inside the tub, and cut in three.
STRIPES = {2: 1, 4: 0, 10: 1, 15: 1, 17: 0, 23: 1, 28: 1, 30: 0, 36: 1, 41: 1, 43: 0}
LONG = 50
# Each fold: from and to across, from and to in depth, the tones of its columns from the room (from the left), and from inside the tub, and how much short it hangs.
FOLDS = ((9, 10, 2.7, 4.4, (1,), (2,), 1), (7, 9, 2, 4, (0, 1), (3, 3), 0), (6, 7, 3.6, 5, (3,), (0,), 0), (5, 6, 2.3, 4.2, (1,), (3,), 1), (4, 5, 3.7, 5, (3,), (1,), 0), (2, 4, 2.1, 4.1, (0, 1), (2, 3), 0), (1, 2, 3.1, 4.7, (2,), (0,), 1))


def cloth(tones, top, tall, seed):
    """Some columns of the cloth, each of one tone, a crease here and there, the stripes across."""
    rnd = random.Random(seed); im = Image.new('RGBA', (len(tones), tall))
    for x, t in enumerate(tones):
        lean = [0] * LONG
        for _ in range(3):
            y, step = rnd.randrange(LONG - 6), rnd.choice((-1, 1))
            for d in range(rnd.randint(4, 8)):
                lean[min(LONG - 1, y + d)] = step
        for y in range(tall):
            v = top + y; k = max(0, min(4, t + lean[v])); ramp = COTTON
            if v in STRIPES:
                ramp, k = BLUE, max(0, min(4, k + STRIPES[v]))
            if v == LONG - 3:
                ramp, k = (BLUE, 3) if (x + seed) % 2 else (COTTON, min(4, t + 1))
            elif v > LONG - 3:
                k = min(4, t + (1 if v == LONG - 2 else 2))
            put(im, x, y, ramp[k])
    return im


def curtain(sheet, top, tall):
    """Puts one stretch of the cloth on a sheet: every fold as it is seen from the room and from the tub, and what shows of it between its neighbors."""
    for i, (*_, room, tub, _) in enumerate(FOLDS):
        sheet.put(f'room_{i}', cloth(room, top, tall, 100 + i)); sheet.put(f'tub_{i}', cloth(tub, top, tall, 200 + i))
    for k in range(2):
        sheet.put(f'edge_{k}', cloth((1, 2) if k else (2, 1), top, tall, 300 + k))


def folds(sheet, y0, y1, first=0, top=False, bottom=False):
    """The folds between two heights, `first` the row of the sheet's cloth at the upper one; `top` and `bottom` close them where they end."""
    out = []
    for i, (x0, x1, z0, z1, _, _, short) in enumerate(FOLDS):
        low = y0 + short if bottom else y0
        out.append(F.b(x0, low, z0, x1, y1, z1, sheet=sheet, north=(f'@room_{i}', 0, first), south=(f'@tub_{i}', 0, first), east=(f'@edge_{i % 2}', 0, first), west=(f'@edge_{(i + 1) % 2}', 0, first),
                       **({'up': '@edge_0'} if top else {}), **({'down': ('@edge_0', 0, first)} if bottom else {})))
    return out


ROD = F.sheet('rod', 32); pipes(ROD); curtain(ROD, 0, 10)
ROD.put('ring', art("""
    011
    1.2
    2.3
    233""", {str(i): c for i, c in enumerate(BRASS)}))
MID = F.sheet('curtain', 32); curtain(MID, 10, 16)
HEM = F.sheet('curtain_hem', 32); curtain(HEM, 26, 24)


def flange(x0, y0, z0, x1, y1, z1, way):
    """A small round plate on a wall: two boxes crossing, one a hair deeper than the other. `way` is the side it looks to."""
    e = []; back = {'north': 'south', 'west': 'east'}[way]
    for k, (a, c) in enumerate(((1, 0), (0, 1))):
        box = [x0, y0 + a, z0 + c, x1, y1 - a, z1 - c] if way == 'west' else [x0 + c, y0 + a, z0, x1 - c, y1 - a, z1]
        if k:
            box[{'west': 0, 'north': 2}[way]] += .1
        e.append(F.b(*box, '@plate', ROD, **{way: ('@plate', c, a), back: None}))
    return e


@piece('rod_drawn')
def rod_drawn():
    turn = {'origin': [3, 11, 4], 'axis': 'y', 'angle': 45}
    e = [F.b(4, 10, 2, 16, 12, 4, '@pipe_x', ROD, up='@top_x', down='@under_x', west='@bit', only=('north', 'south', 'up', 'down', 'west')),
         F.b(1, 10, 5, 3, 12, 15, '@pipe_x', ROD, up=('@pipe_y', 0, 0), down=('@pipe_y', 0, 0), only=('east', 'west', 'up', 'down', 'north'), north='@bit'),
         F.b(1.2, 10.1, 3, 4.8, 11.9, 5, '@pipe_x', ROD, up='@top_x', down='@under_x', spin=turn)]
    e += flange(0, 9, 15, 4, 13, 16, 'north')
    e += [F.b(2.5, 11.9, 3.5, 3.5, 15.4, 4.5, '@pipe_y', ROD), F.b(1.5, 15.4, 2.5, 4.5, 16, 5.5, '@plate', ROD)]
    for x, low in ((8.7, 8.7), (7.2, 9), (5.2, 8.6), (4.2, 8.9)):
        e.append(F.b(x, low, 1.5, x + .6, 12.4, 4.5, '@ring', ROD))
    return 'rod', by_row(e) + folds(ROD, 0, 10, top=True)


@piece('rod')
def rod():
    return 'rod', [F.b(0, 10, 2, 15, 12, 4, '@pipe_x', ROD, up='@top_x', down='@under_x', only=('north', 'south', 'up', 'down'))] + flange(15, 9, 1, 16, 13, 5, 'west')


# ------------------------------------------------------------------------------------------------ the shower
WET = F.sheet('shower', 32); pipes(WET)
WET.put('rose', art("""
    .121.
    14142
    21412
    14143
    .223.""", {str(i): c for i, c in enumerate(CHROME)}))
WET.put('hot', art('r', {'r': '#a8452f'})); WET.put('cold', art('b', {'b': '#4b6980'}))


def cross_handle(x, y, dot, turn=None):
    """A tap: its stem on the bar, four stubby arms, a porcelain button with a dot of red or blue."""
    spin = {'origin': [x, y, 12.5], 'axis': 'z', 'angle': turn} if turn else None
    return [F.b(x - .6, y - .6, 12.8, x + .6, y + .6, 13.6, '@bit', WET), F.b(x - 1.3, y - .5, 12.2, x + 1.3, y + .5, 13, '@pipe_x', WET, spin=spin, east='@bit', west='@bit'),
            F.b(x - .5, y - 1.3, 12.3, x + .5, y + 1.3, 12.9, '@pipe_y', WET, spin=spin, up='@bit', down='@bit'), F.b(x - .5, y - .5, 12, x + .5, y + .5, 12.2, '@' + dot, WET)]


@piece('riser')
def riser():
    """Out of the wall by a plate, through the bar with its two taps, and up."""
    return 'shower', by_row([F.b(6, 0, 15.3, 10, 4, 16, '@plate', WET), F.b(7, 1, 14, 9, 16, 15.9, '@pipe_y', WET, up=None, down='@plate'),
                             F.b(5, 4, 13.6, 11, 6, 15.6, '@pipe_x', WET, up='@top_x', down='@under_x', east='@plate', west='@plate'), cross_handle(9.6, 5, 'hot', 22.5), cross_handle(6.4, 5, 'cold'),
                             F.b(6.4, 11, 13.6, 9.6, 12, 16, '@top_x', WET, east='@plate', west='@plate', up='@plate', down='@plate')])


@piece('shower')
def shower():
    turn = {'origin': [8, 11, 14], 'axis': 'x', 'angle': 45}
    return 'shower', [F.b(7, 0, 14, 9, 10.4, 15.9, '@pipe_y', WET, up='@plate', down=None), F.b(7.1, 10, 12.6, 8.9, 12, 15.8, '@pipe_y', WET, spin=turn, east='@pipe_x', west='@pipe_x'),
                      F.b(7, 11, 8.6, 9, 13, 13.2, '@pipe_x', WET, up='@pipe_y', down='@pipe_y', north='@plate', south='@plate'), F.b(6.5, 10.2, 6.5, 9.5, 11.4, 9.5, '@pipe_x', WET, up='@plate', down='@plate'),
                      F.b(5.5, 9.2, 6.5, 10.5, 10.2, 9.5, '@pipe_x', WET, up=('@rose', 0, 1), down=('@rose', 0, 1)), F.b(6.5, 9.1, 5.5, 9.5, 10.1, 10.5, '@pipe_x', WET, up=('@rose', 1, 0), down=('@rose', 1, 0)),
                      F.b(6.4, 4, 13.6, 9.6, 5, 16, '@top_x', WET, east='@plate', west='@plate', up='@plate', down='@plate')]


@piece('curtain')
def curtain_middle():
    return 'curtain', [dict(e) for e in folds(MID, 0, 16)]


@piece('curtain_hem')
def curtain_hem():
    return 'curtain_hem', folds(HEM, 0, 16) + folds(HEM, -8, 0, 16, bottom=True)


# ------------------------------------------------------------------------------------------------ paint and folded linen
def brushed(w, h, k, seed, ramp=PAINT, upright=True, strokes=26):
    """Old paint: one tone, and a few strokes of the brush a tone lighter or darker, one to `strokes` pixels."""
    rnd = random.Random(seed); im = Image.new('RGBA', (w, h), (0, 0, 0, 0))
    for y in range(h):
        for x in range(w):
            put(im, x, y, ramp[k])
    for _ in range(round(w * h / strokes)):
        x, y, step = rnd.randrange(w), rnd.randrange(h), rnd.choice((-1, 1, 1))
        for d in range(rnd.randint(2, 4)):
            put(im, x + (0 if upright else d), y + (d if upright else 0), ramp[max(0, min(len(ramp) - 1, k + step))])
    return im


def worn(im, marks):
    """Where the paint has gone, written as (across, down, letter)."""
    for x, y, c in marks:
        put(im, x, y, INK[c])
    return im


def framed(w, h, seed, rail=2):
    """A side of a cupboard: two uprights, two rails, and a panel that lies deeper between them."""
    im = brushed(w, h, 1, seed); im.paste(brushed(w - 2 * rail, h - 2 * rail, 2, seed + 1), (rail, rail))
    for x in range(rail, w - rail):
        put(im, x, rail, PAINT[4]); put(im, x, h - rail - 1, PAINT[0])
    for y in range(rail, h - rail):
        put(im, rail, y, PAINT[4]); put(im, w - rail - 1, y, PAINT[0])
    return im


def towel(sheet, key, ramp, w, d, h, seed, band=()):
    """The faces of a folded towel: its fold in front, round and bright above; its leaves at the sides; its top. `band` is what is woven in near one end, as (across, color)."""
    rnd = random.Random(seed); front, side, top = Image.new('RGBA', (w, h)), Image.new('RGBA', (d, h)), Image.new('RGBA', (w, d))
    for x in range(w):
        for y in range(h):
            put(front, x, y, ramp[((0, 2, 3) if h > 1 else (1,))[y] + (x in (0, w - 1))])
        for z in range(d):
            put(top, x, z, ramp[1])
    for z in range(d):
        for y in range(h):
            put(side, z, y, ramp[(1, 3, 2)[y] if h > 1 else 2 - (z == 0)])
    for _ in range(w * d // 12):
        x, z, step = rnd.randrange(w), rnd.randrange(d), rnd.choice((0, 2))
        for u in range(rnd.randint(1, 3)):
            put(top, x + u, z, ramp[step])
    if h > 1:
        x = rnd.randrange(1, w - 2)
        put(front, x, 1, ramp[1]); put(front, x + 1, 0, ramp[1])
    for x, color in band:
        for y in range(h):
            put(front, x, y, color[min(4, (1, 3, 4)[y])])
        for z in range(d):
            put(top, x, z, color[1])
    for part_, im in (('front', front), ('back', front.transpose(Image.Transpose.FLIP_LEFT_RIGHT)), ('side', side), ('top', top)):
        sheet.put(f'{key}_{part_}', im)


def folded(sheet, key, x, y, z, w, d, h):
    return F.b(x, y, z, x + w, y + h, z + d, f'@{key}_side', sheet, north=f'@{key}_front', south=f'@{key}_back', up=f'@!{key}_top', down=f'@{key}_top')


# ------------------------------------------------------------------------------------------------ the linen press
PRESS = F.sheet('press', 64)
PRESS.put('door_l', art("""
    0111113
    1222224
    1222224
    1222224
    1222224
    1222224
    1222224
    1222234
    1222224
    1222224
    w233334""", INK))
PRESS.put('door_r', art("""
    0111113
    1222223
    1222223
    1222223
    1222223
    1222223
    1222223
    w222223
    1222223
    1222223
    123333v""", INK))
PRESS.put('raised', art("""
    00002
    01113
    01113
    01113
    01113
    01103
    01113
    01113
    23334""", INK))
PRESS.put('front', worn(brushed(16, 13, 2, 11), [(15, 12, 'w')])); PRESS.put('side_low', worn(framed(12, 13, 12), [(0, 12, 'w'), (0, 11, 'w')])); PRESS.put('side_high', worn(framed(12, 13, 14), [(0, 7, 'w')]))
PRESS.put('plinth', worn(brushed(16, 2, 3, 16, upright=False), [(2, 1, 'v'), (3, 1, 'w'), (11, 0, 'w'), (11, 1, 'v'), (12, 1, 'w')]))
PRESS.put('ledge', worn(brushed(16, 1, 0, 17, upright=False), [(5, 0, 'w'), (6, 0, 'w'), (12, 0, '2')])); PRESS.put('top', brushed(16, 14, 1, 18, upright=False))
PRESS.put('crown', brushed(16, 1, 0, 19, upright=False)); PRESS.put('crown_low', brushed(16, 1, 2, 20, upright=False)); PRESS.put('under', brushed(16, 14, 4, 21, upright=False)); PRESS.put('dim', brushed(12, 13, 3, 22))
PRESS.put('edge', brushed(16, 1, 1, 23, upright=False)); PRESS.put('lip', worn(brushed(16, 1, 0, 27, upright=False), [(10, 0, 'w')])); PRESS.put('stile', brushed(1, 13, 1, 24))
back = brushed(14, 13, 3, 25)
for x in (3, 7, 11):
    for y in range(13):
        put(back, x, y, PAINT[4])
PRESS.put('back', back); PRESS.put('knob', art('0', {'0': BRASS[0]})); PRESS.put('knob_side', art('2', {'2': BRASS[2]}))
for key, ramp, h, seed, band in (('blue', BLUE, 2, 31, ()), ('cream', COTTON, 2, 32, ((1, RED),)), ('red', RED, 2, 33, ()), ('sage', SAGE, 2, 34, ()), ('plain', COTTON, 1, 35, ()), ('striped', BLUE, 2, 36, ((4, COTTON),))):
    towel(PRESS, key, ramp, 6, 8, h, seed, band)
for key, ramp, seed in (('cloth_cream', COTTON, 42), ('cloth_blue', BLUE, 43), ('cloth_red', RED, 41)):
    towel(PRESS, key, ramp, 4, 4, 1, seed)
GLASS = {'g': '#b7cfca', 'h': '#edf5f3', 'd': '#93aeaa', 'c': '#fdfcf7', 'e': '#e9e8df', 'f': '#cfd2c9'}
PRESS.put('cotton', art("""
    hggd
    cecf
    ecce""", GLASS)); PRESS.put('cotton_top', art("""
    hggg
    gcec
    gecg
    gggd""", GLASS))
PRESS.put('lid', art("""
    001
    012
    123""", {str(i): c for i, c in enumerate(BRASS)}))


@piece('press_low')
def press_low():
    b = lambda *box, **faces: F.b(*box, sheet=PRESS, **faces)
    doors = []
    for x, side in ((8, 'l'), (1, 'r')):
        doors += [b(x, 3, 3.2, x + 7, 14, 4, '@edge', north=f'@door_{side}', south=None, east='@stile', west='@stile'), b(x + 1, 4, 2.8, x + 6, 13, 3.2, '@edge', north='@raised', south=None, east='@stile', west='@stile')]
    return 'press', [b(0, 0, 5, 16, 2, 16, '@plinth', up=None, down='@under'), b(0, 2, 4, 16, 15, 16, '@side_low', north='@front', south='@front', up=None, down='@under'), b(0, 15, 3, 16, 16, 16, '@ledge', up='@top', down='@under')] + doors + \
        [b(x, 8, 2.2, x + 1, 9, 3.2, '@knob_side', up='@knob', north='@knob') for x in (8.6, 6.4)]


@piece('press_high')
def press_high():
    b = lambda *box, **faces: F.b(*box, sheet=PRESS, **faces)
    case = [b(0, 0, 4, 1, 13, 16, '@stile', west='@side_high', east='@dim', up=None, down=None), b(15, 0, 4, 16, 13, 16, '@stile', east='@side_high', west='@dim', up=None, down=None), b(1, 0, 15, 15, 13, 16, None, north='@back', south='@back'),
            b(1, 0, 4, 15, 1, 15, None, north='@edge', up='@top'), b(1, 8, 4.4, 15, 9, 15, None, north='@lip', up='@top', down='@under'), b(0, 13, 3.4, 16, 14, 16, '@crown_low', up=None, down='@under'), b(0, 14, 2.6, 16, 15, 16, '@crown', up='@top', down='@under')]
    left = [folded(PRESS, key, x, y, z, 6, 8, h) for key, x, y, z, h in (('red', 8.5, 1, 5.5, 2), ('cream', 8.4, 3, 5.3, 2), ('blue', 8.6, 5, 5.6, 2))]
    right = [folded(PRESS, key, x, y, z, 6, 8, h) for key, x, y, z, h in (('striped', 1.5, 1, 5.4, 2), ('plain', 1.6, 3, 5.7, 1), ('sage', 1.4, 4, 5.3, 2))]
    cloths = [folded(PRESS, 'cloth_' + c, x, 9 + i, z, 4, 4, 1) for i, (c, x, z) in enumerate((('blue', 4, 6), ('cream', 4.2, 5.8), ('red', 3.9, 6.1)))]
    return 'press', case + left + right + cloths + [b(9.4, 9, 6, 13.4, 12, 10, '@cotton', up='@cotton_top', down=None), b(9.9, 12, 6.5, 12.9, 12.9, 9.5, '@lid')]


# ------------------------------------------------------------------------------------------------ the hamper
WICKER = ('#dcbd88', '#c9a46b', '#b58d57', '#987244', '#6f5233')
HAMPER = F.sheet('hamper', 64)


def woven(w, h, at=0, ramp=WICKER):
    """Willow in rows: a strand three pixels long and light where it bulges, then the dark where it goes in behind a stake; every other row half a strand on and a little duller."""
    im = Image.new('RGBA', (w, h))
    for y in range(h):
        for x in range(w):
            put(im, x, y, ramp[((0, 1, 1, 3), (1, 1, 2, 3))[y % 2][(x + at + 2 * (y % 2)) % 4]])
    return im


def braided(w, h, ramp=WICKER):
    """A rim: strands wound round it aslant."""
    im = Image.new('RGBA', (w, h))
    for y in range(h):
        for x in range(w):
            put(im, x, y, ramp[(0, 1, 2, 3)[(x + y) % 4] if y == 0 else (1, 2, 3, 3)[(x + y) % 4]])
    return im


HAMPER.put('side', woven(9, 10)); HAMPER.put('foot', braided(10, 1)); HAMPER.put('rim', braided(10, 1)); HAMPER.put('lid_side', braided(10, 2))
# The lid: a braided edge, a seam, and rows of willow going across inside it.
lid = Image.new('RGBA', (10, 10))
for x in range(10):
    for y in range(10):
        ring = min(x, y, 9 - x, 9 - y); put(lid, x, y, WICKER[(0, 1, 2, 1)[(x + y) % 4] if ring == 0 else 3 if ring == 1 else (1, 0, 1, 2)[(x + 2 * (y % 2)) % 4]])
HAMPER.put('lid', lid); HAMPER.put('under', brushed(10, 10, 4, 51, WICKER))
HAMPER.put('liner', art("""
    0000100000
    1112111121
    2122212222
    113...2331""", {str(i): c for i, c in enumerate(COTTON)}))
SHIRT = {'a': '#dbe4e8', 'b': '#c0cfd7', 'c': '#7f9db3', 'd': '#9fb3bf', 'k': '#f6f1e3', 'l': '#cfc6af', 'o': '#9c8259'}
HAMPER.put('sleeve', art("""
    acb
    acb
    bcd""", SHIRT)); HAMPER.put('cuff', art("""
    acb
    kkk
    kol""", SHIRT)); HAMPER.put('sleeve_side', art("""
    c
    b
    d""", SHIRT))


@piece('hamper')
def hamper():
    """Under the lid a sleeve has been caught, its cuff hanging out."""
    b = lambda *box, **faces: F.b(*box, sheet=HAMPER, **faces)
    return 'hamper', [b(3, 0, 3, 13, 1, 13, '@foot', up='@under', down='@under'), b(3.5, 1, 3.5, 12.5, 11, 12.5, '@side', up=None, down=None), b(3, 7.6, 3, 13, 11.6, 13, '@liner', up='@under', down=None),
                      b(3, 11.6, 3, 13, 13, 13, '@lid_side', up='@lid', down='@under'), b(6.1, 13, 7.6, 7.1, 13.6, 8.4, '@rim'), b(8.9, 13, 7.6, 9.9, 13.6, 8.4, '@rim'), b(6, 13.4, 7.5, 10, 14, 8.5, '@rim'),
                      b(9, 8.8, 2.4, 12, 11.8, 3.1, '@sleeve_side', north='@sleeve', south='@sleeve', up='@sleeve', down='@sleeve'), b(8.6, 5.8, 2.3, 11.6, 8.8, 3, '@sleeve_side', north='@cuff', south='@cuff', up='@sleeve', down='@cuff')]


# ------------------------------------------------------------------------------------------------ the stool with its towels
STOOL = F.sheet('stool', 64)
STOOL.put('leg', worn(brushed(2, 9, 2, 61, BLUE), [(0, 8, 'w'), (1, 7, 'v')])); STOOL.put('rail', brushed(8, 1, 2, 62, BLUE, upright=False)); STOOL.put('seat_side', worn(brushed(12, 1, 1, 63, BLUE, upright=False), [(0, 0, 'w'), (7, 0, 'w'), (8, 0, 'v')]))
STOOL.put('seat', worn(brushed(12, 12, 1, 64, BLUE, upright=False), [(0, 0, 'w'), (11, 11, 'w'), (0, 6, 'w'), (0, 7, 'v')])); STOOL.put('apron', brushed(10, 2, 3, 65, BLUE, upright=False)); STOOL.put('foot', art('uu\nuu', INK))
towel(STOOL, 'bottom', COTTON, 10, 9, 2, 66, ((2, RED), (3, RED))); towel(STOOL, 'middle', RED, 9, 8, 2, 67); towel(STOOL, 'upper', COTTON, 8, 7, 1, 68, ((5, BLUE),))
STOOL.put('corner', art("""
    011
    rrR
    112""", {'0': COTTON[0], '1': COTTON[1], '2': COTTON[2], 'r': RED[1], 'R': RED[2]})); STOOL.put('corner_side', art('2\nR\n3', {'2': COTTON[2], '3': COTTON[3], 'R': RED[3]}))


@piece('towel_stool')
def towel_stool():
    """One corner of the bottom towel has slipped and hangs over the seat."""
    b = lambda *box, **faces: F.b(*box, sheet=STOOL, **faces)
    e = [b(x, 0, z, x + 2, 9, z + 2, '@leg', up=None, down='@foot') for x in (3, 11) for z in (3, 11)] + [b(5, 3, z, 11, 4, z + 1, '@rail', east=None, west=None) for z in (3.5, 11.5)] + [b(x, 4.6, 5, x + 1, 5.6, 11, '@rail', north=None, south=None, up=('@leg', 0, 0), down=('@leg', 0, 0)) for x in (3.5, 11.5)]
    return 'stool', e + [b(3.4, 7.4, 3.4, 12.6, 9, 12.6, '@apron', up=None, down='@seat'), b(2, 9, 2, 14, 10, 14, '@seat_side', up='@seat', down='@seat'),
                         folded(STOOL, 'bottom', 3, 10, 3.4, 10, 9, 2), b(5.4, 10, 1.9, 8.4, 10.5, 3.4, '@corner', north=None, south=None, down=None), b(5.4, 7.5, 1.4, 8.4, 10.5, 1.9, '@corner_side', north='@corner', south='@corner', up='@corner', down='@corner'), folded(STOOL, 'middle', 3.6, 12, 3.8, 9, 8, 2), {**folded(STOOL, 'upper', 4.1, 14, 4.4, 8, 7, 1), 'rotation': {'origin': [8, 14, 8], 'axis': 'y', 'angle': 22.5}}]


# ------------------------------------------------------------------------------------------------ the scale
SCALE = F.sheet('scale', 32); BLACK = ('#6a6f71', '#50565a', '#3b4044', '#2a2e32')
SCALE.put('rim', art('121101211112', {str(i): c for i, c in enumerate(CHROME)}))
SCALE.put('plate', brushed(12, 10, 1, 71, CHROME, upright=False)); SCALE.put('plate_long', brushed(10, 12, 1, 72, CHROME)); SCALE.put('under', brushed(12, 12, 3, 73, BLACK))
# Ribbed rubber, gone dull where two feet have stood.
SCALE.put('mat', art("""
    2323232323
    2323232323
    2212232212
    2112121212
    2112121211
    2112121211
    2112121211
    2112121211
    2212232212
    3333333333""", {str(i): c for i, c in enumerate(BLACK)}))
SCALE.put('dial', art("""
    m111112m
    1kwkwkw3
    1wwwwrw3
    1wwwrww3
    m222333m""", {**{str(i): c for i, c in enumerate(CHROME)}, 'w': '#f4eedd', 'k': '#6a6f71', 'r': '#a8452f', 'm': BLACK[2]}))


@piece('scale')
def scale():
    """The needle a little off its rest, as it is on every one of them."""
    b = lambda *box, **faces: F.b(*box, sheet=SCALE, **faces)
    return 'scale', [b(3.6, 0, 3.6, 12.4, .6, 12.4, '@under', up=None), b(2, .5, 3, 14, 1.5, 13, '@rim', up='@plate', down='@under'), b(3, .6, 2, 13, 1.4, 14, '@rim', up='@plate_long', down='@under'),
                     b(3.1, 1.4, 3.1, 12.9, 1.7, 12.9, '@under', up='@!mat', down=None), b(4, 1.6, 2.6, 12, 2, 7.6, '@rim', up='@!dial', down=None)]


# ------------------------------------------------------------------------------------------------ the robe
ROBE = F.sheet('robe', 64)


def terry(w, h, tones, seed, ramp=RED):
    """Toweling: a tone to every upright fold, and short loops lying across it a tone lighter, none touching another."""
    rnd = random.Random(seed); im = Image.new('RGBA', (w, h))
    for x in range(w):
        for y in range(h):
            put(im, x, y, ramp[tones[x % len(tones)]])
    taken = set()
    for _ in range(w * h // 9):
        x, y = rnd.randrange(w), rnd.randrange(h)
        if any((x + a, y + c) in taken for a in (-1, 0, 1, 2) for c in (-1, 0, 1)):
            continue
        for u in range(2):
            if x + u < w:
                put(im, x + u, y, ramp[max(0, tones[(x + u) % len(tones)] - 1)]); taken.add((x + u, y))
    return im


TERRY = {str(i): c for i, c in enumerate(RED)}
# The front, from the collar to the belt: the dark inside of the neck between the lapels, and what lies in their shade.
ROBE.put('front', art("""
    244443
    234443
    224433
    222433
    212222
    222232
    222232
    212232
    222222
    222232
    222222""", TERRY))
ROBE.put('back', terry(6, 11, (2, 3, 2, 2, 3, 2), 80)); ROBE.put('side', terry(3, 11, (3, 2, 3), 81)); ROBE.put('sleeve', terry(2, 8, (1, 2), 82)); ROBE.put('sleeve_side', terry(2, 8, (2, 3), 83)); ROBE.put('shoulder', terry(4, 3, (1,), 84)); ROBE.put('shoulder_side', terry(3, 3, (2,), 85)); ROBE.put('flat', terry(7, 4, (2,), 86))
ROBE.put('cuff', art("""
    000
    121
    222""", TERRY)); ROBE.put('neck', art("""
    1112
    3kk3
    4444""", {**TERRY, 'k': '#c6a88e'}))
ROBE.put('lapel', art("""
    01
    01
    00
    01
    01
    01
    11
    01
    01
    00
    01""", TERRY)); ROBE.put('lapel_r', art("""
    10
    10
    10
    00
    10
    21""", TERRY))
ROBE.put('pocket', art("""
    000
    122
    223""", TERRY))
ROBE.put('belt', art("""
    01001010
    23223232""", TERRY)); ROBE.put('end', art("""
    1
    0
    0
    0
    1
    0
    0
    1
    0""", TERRY)); ROBE.put('end_side', art("""
    3
    3
    3
    2
    3
    3
    3
    3
    3""", TERRY))
ROBE.put('knot', art("""
    012
    123""", TERRY)); ROBE.put('brass', art("""
    0113
    1223
    1223
    2334""", {str(i): c for i, c in enumerate(BRASS)}))


def hem(im, ramp=RED):
    """Two rows turned up and stitched."""
    for x in range(im.width):
        put(im, x, im.height - 2, ramp[4 if x % 2 else 3]); put(im, x, im.height - 1, ramp[2])
    return im


# The folds of the skirt from the left as one stands before it: from and to across, how deep it lies in front, where it ends, and its tones.
SKIRT = ((10.8, 12.6, 13, 4, (2, 3)), (9, 10.8, 12.4, 3.4, (1, 2)), (7.4, 9, 12.8, 3, (2, 3)), (6.4, 7.4, 12.3, 3, (0,)), (5.6, 6.4, 13.6, 5, (4,)), (3.6, 5.6, 12.7, 4, (1, 3)))
for i, (x0, x1, _, y, tones) in enumerate(SKIRT):
    ROBE.put(f'skirt_{i}', hem(terry(math.ceil(x1 - x0), math.ceil(16 - y), tones, 91 + i)))
ROBE.put('skirt_side', hem(terry(3, 13, (2, 3, 2), 98))); ROBE.put('skirt_back', hem(terry(9, 12, (2, 3, 2, 1, 2, 3, 2, 2, 3), 99)))


@piece('robe_high')
def robe_high():
    """It hangs by the loop at its collar, so the shoulders fall steeply from the hook. One front is laid over the other, and its edge runs down to the belt."""
    b = lambda *box, **faces: F.b(*box, sheet=ROBE, **faces)
    e = [b(7, 11, 15.2, 9, 14, 16, '@brass'), b(7.5, 12, 13.2, 8.5, 13, 15.2, '@brass'), b(7.5, 12.2, 12.4, 8.5, 14, 13.2, '@brass'), b(6, 9.6, 13.8, 10, 12.2, 15.3, '@neck', up='@shoulder', east='@shoulder_side', west='@shoulder_side'),
         b(5, 0, 12.4, 11, 10.4, 15.4, '@side', north='@front', south='@back', up='@back', down=None)]
    for x, side, turn in ((10, 1, -45), (6, -1, 45)):
        e.append(b(x - 2 + side * 1.2, 8.4, 12.8, x + 2 + side * 1.2, 10.4, 15.2, '@shoulder', spin={'origin': [x + side * .6, 9.4, 14], 'axis': 'z', 'angle': turn}, east='@shoulder_side', west='@shoulder_side'))
    e += [b(11, 1, 13, 13, 8.4, 15, '@sleeve_side', north='@sleeve', south='@sleeve', up='@cuff', down='@cuff'), b(3, .4, 12.5, 5, 8.4, 14.5, '@sleeve_side', north='@sleeve', south='@sleeve', up='@cuff', down='@cuff'),
          b(10.8, .2, 12.5, 13.2, 2.2, 15.1, '@cuff'), b(2.8, -.4, 12.2, 5.2, 1.6, 14.8, '@cuff')]
    e += [b(7.7, .5, 11.7, 9.3, 11.2, 12.5, '@lapel', spin={'origin': [8.5, 5.8, 12], 'axis': 'z', 'angle': -22.5}, up='@knot', down='@knot'), b(5.8, 5.2, 12, 7.4, 11, 12.6, '@lapel_r', spin={'origin': [6.6, 8, 12], 'axis': 'z', 'angle': 22.5}, up='@knot', down='@knot')]
    return 'robe', e + [b(8.7, 1.4, 12.1, 11.1, 4.2, 12.6, '@pocket'), b(4.6, -.6, 11.9, 11.4, 1, 15.6, '@belt', up='@flat', down='@flat')]


@piece('robe_low')
def robe_low():
    """The upper front with its light edge, the dark between the two, the lower front; the belt's ends hang from the knot, one longer."""
    b = lambda *box, **faces: F.b(*box, sheet=ROBE, **faces)
    e = [b(3.5, 4.4, 14, 12.5, 15.9, 15.6, '@skirt_side', north='@skirt_back', south='@skirt_back', up='@skirt_back', down='@skirt_back')]
    e += [b(x0, y, z, x1, 16, 14.6, '@skirt_side', north=f'@skirt_{i}', south=None, up='@flat', down='@flat') for i, (x0, x1, z, y, _) in enumerate(SKIRT)]
    return 'robe', e + [b(7.4, 13.8, 11.4, 9.8, 15.8, 12.5, '@knot', east='@cuff', west='@cuff'), b(8.7, 6, 11.6, 9.7, 14.4, 12.1, '@end_side', north='@end', up=None), b(7.5, 8, 11.7, 8.5, 14.4, 12.2, '@end_side', north=('@end', 0, 2), up=None)]


# ------------------------------------------------------------------------------------------------ the fern
FERN = F.sheet('fern', 64); LEAF = ('#b4cb72', '#88ab50', '#648a42', '#486c35', '#33502a')
GLAZE = ('#f7f3e4', '#ebe5d1', '#d9d1b8', '#bdb396', '#978c70')


def frond(rows):
    """A frond seen from above, written with its root at the left, and turned for each of the four ways it can lie."""
    im = art(rows, {str(i): c for i, c in enumerate(LEAF)}); T = Image.Transpose
    return {'east': im, 'west': im.transpose(T.FLIP_LEFT_RIGHT), 'south': im.transpose(T.TRANSPOSE), 'north': im.transpose(T.TRANSPOSE).transpose(T.FLIP_TOP_BOTTOM)}


# Fronds from the side, two to a picture: the rib goes up from the pot and bends over, the leaflets hang from it like the teeth of a comb, the tip is light.
FERN.put('spray_a', art("""
    ..1.1.....1.1...
    .1121211.1212110
    1.23232332323.21
    1.2.3.333.3.2..1
    0...2..33...2.10
    0......33......0
    .......33.......
    .......33.......""", {str(i): c for i, c in enumerate(LEAF)})); FERN.put('spray_b', art("""
    ...1.1......1...
    .11212.1..11211.
    11.323223223232.
    1.2.2.3333.3.2.1
    1.....233..2..11
    0......33.....0.
    0......33.......
    .......33.......""", {str(i): c for i, c in enumerate(LEAF)})); FERN.put('spray_c', art("""
    ....11...11.....
    ...1221.1221....
    ..12.323323.1...
    ..1..233.2..1...
    ..0..233.2..0...
    .......33...0...
    .......33.......
    .......33.......""", {str(i): c for i, c in enumerate(LEAF)}))
# The youngest, standing up in the middle, one of them still rolled at its end.
FERN.put('young', art("""
    ..0..
    .101.
    1.1.1
    .212.
    2.2.2
    .323.
    ..3..""", {str(i): c for i, c in enumerate(LEAF)})); FERN.put('curl', art("""
    .001.
    .1.1.
    ..12.
    ..2..
    .22..
    ..3..
    ..3..""", {str(i): c for i, c in enumerate(LEAF)}))
for key, ways, rows in (('inner', ('north', 'east', 'south', 'west'), """
    ..3.2
    .3.2.
    43322
    .3.2.
    ..3.2"""), ('outer', ('north', 'south', 'west'), """
    .2.1..
    2.1...
    221110
    2.1...
    .2.1.."""), ('outer_b', ('east',), """
    .2....
    2.1.1.
    221110
    2.1...
    .2.1.."""), ('flat', ('north', 'south'), """
    .2.1.
    2.1..
    22110
    2.1..
    .2...""")):
    for way in ways:
        FERN.put(f'{key}_{way}', frond(rows)[way])
CLAY = ('#cb9068', '#b27752', '#91603f')
# A crack in the glaze, from the rim down on two sides and from the foot up on the others; at one place the glaze has run down over the clay foot.
FERN.put('pot', art("""
    0013112
    0113122
    0131122""", {str(i): c for i, c in enumerate(GLAZE)})); FERN.put('pot_side', art("""
    0011112
    0111312
    0113122""", {str(i): c for i, c in enumerate(GLAZE)})); FERN.put('pot_foot', art('aa1bbc', {'a': CLAY[0], 'b': CLAY[1], 'c': CLAY[2], '1': GLAZE[1]})); FERN.put('pot_rim', art("""
    00001112
    12222233""", {str(i): c for i, c in enumerate(GLAZE)})); FERN.put('pot_chip', art("""
    0000ab12
    12222233""", {**{str(i): c for i, c in enumerate(GLAZE)}, 'a': CLAY[0], 'b': CLAY[1]}))
FERN.put('pot_top', art("""
    00111111
    1eeffee2
    0efeefe2
    1feeeee2
    1eefeef2
    1eeeefe2
    1efeeee2
    12222223""", {**{str(i): c for i, c in enumerate(GLAZE)}, 'e': '#46382b', 'f': '#5c4a38'}))
STAIN = ('#7d5439', '#62412c', '#4b3122', '#372419')
FERN.put('stand', brushed(8, 8, 1, 101, STAIN, upright=False)); FERN.put('stand_side', art('01101121', {str(i): c for i, c in enumerate(STAIN)})); FERN.put('leg', brushed(1, 6, 1, 102, STAIN))


def arched(way, y, root, up, down, key):
    """A frond in two flat stretches, one rising from the middle and one bending over from its end; `up` and `down` are the lengths and the turns of the two."""
    e, out, height = [], root, y; sign = 1 if way in ('east', 'north') else -1; axis = 'z' if way in ('east', 'west') else 'x'; back = {'south': 'north', 'north': 'south'}.get(way, way)
    for (long, angle), name in ((up, 'inner'), (down, key)):
        at = 8 + out if way in ('east', 'south') else 8 - out; ends = (at, at + long) if way in ('east', 'south') else (at - long, at)
        lo, hi, origin = ((ends[0], height, 5.5), (ends[1], height, 10.5), [at, height, 8]) if axis == 'z' else ((5.5, height, ends[0]), (10.5, height, ends[1]), [8, height, at])
        leaf = F.b(*lo, *hi, None, FERN, up=f'@{name}_{way}', down=f'@{name}_{back}', spin={'origin': [round(v, 4) for v in origin], 'axis': axis, 'angle': sign * angle}); leaf['shade'] = False; e.append(leaf)
        out += long * math.cos(math.radians(angle)); height += long * math.sin(math.radians(angle))
    return e


@piece('fern')
def fern():
    b = lambda *box, **faces: F.b(*box, sheet=FERN, **faces)
    e = [b(4, 4, 4, 12, 5, 12, '@stand_side', up='@stand', down='@stand')]
    for x, z, axis, angle in ((8, 5.2, 'x', 22.5), (10.6, 10.4, 'z', 22.5), (5.4, 10.4, 'z', -22.5)):
        e.append(b(x - .5, -.2, z - .5, x + .5, 4.4, z + .5, '@leg', spin={'origin': [x, 4, z], 'axis': axis, 'angle': angle}))
    e += [b(5, 5, 5, 11, 6, 11, '@pot_foot', up=None, down=None), b(4.5, 6, 4.5, 11.5, 9, 11.5, '@pot_side', north='@pot', south='@pot', up=None, down='@pot_top'), b(4, 9, 4, 12, 10.4, 12, '@pot_rim', north='@pot_chip', up='@pot_top', down='@pot_top')]
    for way, root, up, down, key in (('north', .4, (4, 45), (5, -22.5), 'flat'), ('east', .4, (4, 45), (6, -45), 'outer_b'), ('south', .2, (5, 45), (6, -45), 'outer'), ('west', 0, (5, 45), (6, -45), 'outer')):
        e += arched(way, 10, root, up, down, key)
    for key, angle, box in (('spray_a', 45, (0, 8, 8, 16, 16, 8)), ('spray_b', -45, (0, 8, 8, 16, 16, 8)), ('spray_c', 22.5, (0, 8, 8, 16, 16, 8)), ('spray_c', 22.5, (8, 8, 0, 8, 16, 16))):
        e.append(b(*box, '@' + key, spin={'origin': [8, 8, 8], 'axis': 'y', 'angle': angle}))
    for key, box, axis, angle in (('young', (5.5, 9, 7.6, 10.5, 16, 7.6), 'x', -22.5), ('curl', (5.5, 9, 8.5, 10.5, 16, 8.5), 'x', 22.5), ('young', (7.6, 9, 5.5, 7.6, 16, 10.5), 'z', 22.5), ('young', (8.4, 9, 5.5, 8.4, 16, 10.5), 'z', -22.5)):
        e.append(b(*box, '@' + key, spin={'origin': [8, 9, 8], 'axis': axis, 'angle': angle}))
    for leaf in e[-8:]:
        leaf['shade'] = False
    return 'fern', e


# ------------------------------------------------------------------------------------------------ the shelf
SHELF = F.sheet('shelf', 64); GLASSBLUE = ('#b5d3ea', '#6a9acb', '#4274ab', '#2d5687', '#1e3c62'); ROSE = ('#f0dcdc', '#dcb9bf', '#c394a0', '#a47382')
SHELF.put('board', worn(brushed(16, 6, 1, 111, upright=False), [(9, 5, 'w')])); SHELF.put('board_edge', worn(brushed(16, 1, 1, 112, upright=False), [(3, 0, 'w'), (4, 0, 'v'), (12, 0, '0')])); SHELF.put('board_under', brushed(16, 6, 3, 113, upright=False))
SHELF.put('bracket', art('01112', {str(i): c for i, c in enumerate(BRASS)})); SHELF.put('bracket_y', SHELF.pictures['bracket'].transpose(Image.Transpose.TRANSPOSE)); SHELF.put('bottle', art("""
    012
    112
    lkk
    llL
    124""", {**{str(i): c for i, c in enumerate(GLASSBLUE)}, 'l': COTTON[1], 'L': COTTON[2], 'k': '#a08f72'})); SHELF.put('bottle_side', art("""
    012
    112
    llL
    lLL
    124""", {**{str(i): c for i, c in enumerate(GLASSBLUE)}, 'l': COTTON[1], 'L': COTTON[2]}))
SHELF.put('bottle_top', art("""
    112
    142
    223""", {str(i): c for i, c in enumerate(GLASSBLUE)})); SHELF.put('neck', art('0\n2', {str(i): c for i, c in enumerate(GLASSBLUE)})); SHELF.put('cork', art('0\n1', {'0': '#c79c68', '1': '#9b7446'}))
SHELF.put('talc', art("""
    001
    rrR
    0p1
    pgp
    0p1
    rrR""", {'0': COTTON[0], '1': COTTON[2], 'r': RED[1], 'R': RED[2], 'p': '#cf8f94', 'g': SAGE[2]})); SHELF.put('talc_side', art("""
    12
    RR
    12
    12
    12
    RR""", {'1': COTTON[1], '2': COTTON[2], 'R': RED[2]})); SHELF.put('cap', art("""
    0k1
    1k2""", {**{str(i): c for i, c in enumerate(CHROME)}, 'k': CHROME[4]}))
SHELF.put('salts', art("""
    hgd
    101
    121
    0g2""", {'h': '#edf5f3', 'g': '#c3d6d2', 'd': '#9db5b2', '0': ROSE[0], '1': ROSE[1], '2': ROSE[2]})); SHELF.put('salts_top', art("""
    hgg
    g.g
    ggd""".replace('.', '0'), {'h': '#edf5f3', 'g': '#c3d6d2', 'd': '#9db5b2', '0': ROSE[1]})); SHELF.put('stopper', art("""
    001
    012
    122""", {'0': '#c79c68', '1': '#b08551', '2': '#8f6a3e'}))
SHELF.put('dish', art('011', {str(i): c for i, c in enumerate(GLAZE)})); SHELF.put('dish_top', art("""
    001
    022
    011""", {str(i): c for i, c in enumerate(GLAZE)})); SHELF.put('soap', art("""
    01
    12""", {'0': '#e4eed6', '1': '#cddcb8', '2': '#b1c49a'}))
towel(SHELF, 'cloth', BLUE, 4, 3, 2, 114, ((1, COTTON),))


@piece('shelf')
def shelf():
    b = lambda *box, **faces: F.b(*box, sheet=SHELF, **faces)
    return 'shelf', [b(0, 4, 10, 16, 5, 16, '@board_edge', up='@board', down='@board_under', east=('@board', 0, 0), west=('@board', 0, 0)), b(2, 3, 11, 3, 4, 16, '@bracket', up=None, down='@bracket_y'), b(13, 3, 11, 14, 4, 16, '@bracket', up=None, down='@bracket_y'),
                     b(12.6, 5, 12.4, 15.6, 10, 15.4, '@bottle_side', north='@bottle', south='@bottle', up='@bottle_top', down=None), b(13.6, 10, 13.4, 14.6, 11.6, 14.4, '@neck'), b(13.7, 11.4, 13.5, 14.5, 12.8, 14.3, '@cork'),
                     b(8.8, 5, 12, 11.8, 11, 14, '@talc_side', north='@talc', south='@talc', up='@cap', down=None), b(9.3, 11, 12.4, 11.3, 12, 13.6, '@cap'),
                     b(5.2, 5, 12.6, 8.2, 9, 15.6, '@salts', up='@salts_top', down=None), b(5.5, 8.8, 12.9, 7.9, 10, 15.3, '@stopper'), folded(SHELF, 'cloth', .5, 5, 11.6, 4, 3, 2),
                     b(.8, 7, 11.9, 3.8, 8, 14.3, '@dish', up='@dish_top', down=None), b(1.4, 7.8, 12.3, 3.4, 8.8, 13.9, '@soap')]


# ------------------------------------------------------------------------------------------------ the paper
ROLL = F.sheet('roll', 32); PAPER = ('#fdfaf0', '#f1ecde', '#ddd6c3', '#c2b9a2')
ROLL.put('paper', art("""
    000000
    111111
    101111
    222222""", {str(i): c for i, c in enumerate(PAPER)})); ROLL.put('end', art("""
    0110
    1221
    1221
    2112""", {str(i): c for i, c in enumerate(PAPER)})); ROLL.put('sheet', art("""
    000000
    121212
    000000
    100000
    0000..""", {str(i): c for i, c in enumerate(PAPER)})); ROLL.put('sheet_back', ROLL.pictures['sheet'].transpose(Image.Transpose.FLIP_LEFT_RIGHT)); ROLL.put('arm', pipe(4, 5)); ROLL.put('plate', PLATE)


@piece('paper_roll')
def paper_roll():
    """The roll is two boxes crossing; its last sheet has been torn off a little short on one side."""
    b = lambda *box, **faces: F.b(*box, sheet=ROLL, **faces)
    e = [b(5, 7, 12, 11, 11, 15, '@paper', east='@end', west='@end'), b(5.1, 7.5, 11.5, 10.9, 10.5, 15.5, '@paper', east='@end', west='@end'), b(5, 5.2, 11.4, 11, 10, 11.4, None, north='@sheet', south='@sheet_back')]
    for x in (4, 11):
        e += [b(x, 8.2, 12.6, x + 1, 10.2, 15.4, '@arm', up='@plate', down='@plate'), b(x - .4, 7.4, 15.4, x + 1.4, 11, 16, '@plate')]
    return 'roll', e


# ------------------------------------------------------------------------------------------------ the basket of rolled towels
BASKET = F.sheet('basket', 32)
BASKET.put('wall', woven(12, 4)); BASKET.put('rim', braided(6, 1)); BASKET.put('rim_y', braided(4, 1).transpose(Image.Transpose.TRANSPOSE)); BASKET.put('corner', art('01\n12', {str(i): c for i, c in enumerate(WICKER)})); BASKET.put('inside', brushed(12, 10, 4, 121, WICKER)); BASKET.put('handle', art('01\n12\n23', {str(i): c for i, c in enumerate(WICKER)}))


def rolled(key, ramp, band):
    """A towel rolled up and stood on end: round, so bright toward one side; its border runs round it under the top; from above, the roll."""
    im = Image.new('RGBA', (4, 6))
    for y in range(6):
        for x, k in enumerate((1, 0, 1, 3)):
            put(im, x, y, (band if y == 1 else ramp)[k])
    BASKET.put(key + '_side', im); BASKET.put(key + '_top', art("""
    .01.
    0320
    1031
    .11.""", {str(i): c for i, c in enumerate(ramp)}))


for key, ramp, band in (('blue', BLUE, COTTON), ('cream', COTTON, RED), ('red', RED, COTTON), ('sage', SAGE, COTTON)):
    rolled(key, ramp, band)


def stood(key, x, z, top):
    """One roll as two boxes crossing, so that its corners are off."""
    side, lid = f'@{key}_side', f'@{key}_top'
    return [F.b(x, 4, z + 1, x + 4, top, z + 3, None, BASKET, north=side, south=side, east=(side, 1, 0), west=(side, 1, 0), up=(lid, 0, 1)),
            F.b(x + 1, 4, z, x + 3, top, z + 4, None, BASKET, north=(side, 1, 0), south=(side, 1, 0), east=side, west=side, up=(lid, 1, 0))]


@piece('basket')
def basket():
    b = lambda *box, **faces: F.b(*box, sheet=BASKET, **faces)
    e = [b(x0, 0, z0, x1, 4, z1, None, up=('@inside', x0 - 2, z0 - 3), down=('@inside', x0 - 2, 13 - z1), **{f: ('@wall', at, 0) for f, at in (('north', 14 - x1), ('south', x0 - 2), ('east', 1), ('west', 1))}) for x0, z0, x1, z1 in ((5, 3, 11, 13), (3, 4, 13, 12), (2, 6, 14, 10))]
    e += [b(5, 4, z, 11, 5, z + 1, '@rim') for z in (3, 12)] + [b(x, 4, 6, x + 1, 5, 10, '@rim', up='@rim_y', down=None) for x in (2, 13)] + [b(x, 4, z, x + 2, 5, z + 2, '@corner', down=None) for x in (3, 11) for z in (4, 10)]
    e += [b(x, 3, 7, x + 1, 6, 9, '@handle') for x in (1.4, 13.6)]
    return 'basket', e + by_row([stood('blue', 8.1, 4.2, 9), stood('cream', 3.9, 4.4, 8), stood('sage', 8.3, 7.9, 8.4), stood('red', 4.1, 7.9, 9)])


# ------------------------------------------------------------------------------------------------ the rag rug
RUG = F.sheet('rug', 64); STRAIGHT, ROUND = 8, 15
# From the edge inward: how wide a ring of braid is, and the rags it is made of.
RINGS = ((3, BLUE, 2), (2, COTTON, 1), (3, RED, 1), (2, COTTON, 1), (3, SAGE, 2), (2, RED, 2))


def along(u, v, mid):
    """How far round a ring of the rug a point lies, clockwise from the left end of its upper straight side."""
    if abs(u) <= STRAIGHT:
        return u + STRAIGHT if v < 0 else 3 * STRAIGHT + math.pi * mid - u
    return 2 * STRAIGHT + mid * math.atan2(u - STRAIGHT, -v) if u > 0 else 4 * STRAIGHT + math.pi * mid + mid * math.atan2(-u - STRAIGHT, v)


def on_rug(x, y):
    """How far a pixel of the forty-eight by thirty-two lies from the rug's middle line."""
    return math.hypot(max(0, abs(x + .5 - 24) - STRAIGHT), y + .5 - 16)


def braid():
    """The whole rug: every ring of short slanting stitches, two tones by turns, as many as close it evenly; here and there a rag of a lighter color. Its outermost two pixels lie on a lower picture, the rest of which is the shade under the upper one's edge."""
    whole, rim = Image.new('RGBA', (48, 32), (0, 0, 0, 0)), Image.new('RGBA', (48, 32), (0, 0, 0, 0)); rnd = random.Random(131); rings, out = [], ROUND
    for w, ramp, k in RINGS:
        mid = out - w / 2; way = 4 * STRAIGHT + 2 * math.pi * mid; n = 2 * round(way / 5); rings.append((out - w, out, mid, ramp, k, way, n, [rnd.random() < .12 for _ in range(n)])); out -= w
    for y in range(32):
        for x in range(48):
            d = on_rug(x, y)
            for lo, hi, mid, ramp, k, way, n, odd in rings:
                if lo <= d < hi:
                    i = math.floor(along(x + .5 - 24, y + .5 - 16, mid) / way * n + (d - lo) * .4) % n
                    put(rim if d >= ROUND - 2 else whole, x, y, ramp[k + i % 2 - odd[i]])
            if ROUND - 6 <= d < ROUND - 2:
                put(rim, x, y, BLUE[4])
    return whole, rim


WHOLE, RIM = braid(); RUG.put('side', art('32232332322332323223', {str(i): c for i, c in enumerate(BLUE)}))


def steps():
    """The edge of a quarter of the rug, the north-western, as a stair: where each step begins and ends across, and in depth."""
    top = [next((y for y in range(16) if on_rug(x, y) < ROUND), 16) for x in range(16)]; out, last = [], 16
    for x in range(16):
        if top[x] < last:
            out.append((x, next((u for u in range(x, 16) if top[u] != top[x]), 16), top[x], last)); last = top[x]
    return out


def rug(key, east, south):
    """One of its six squares: the braid, the thinner edge half a pixel lower, and the edge's side, which follows the oval in steps. `east` and `south` say which quarter it is; the middle ones have no east."""
    e = [F.b(0, 1, 0, 16, 1, 16, None, RUG, up='@' + key), F.b(0, .5, 0, 16, .5, 16, None, RUG, up='@' + key + '_rim')]
    for x0, x1, z0, z1 in ([(0, 16, 1, 16)] if east is None else steps()):
        x0, x1 = (16 - x1, 16 - x0) if east else (x0, x1); z0, z1 = (16 - z1, 16 - z0) if south else (z0, z1)
        e.append(F.b(x0, 0, z0, x1, .5, z1, None, RUG, **{'south' if south else 'north': ('@side', x0 % 4, 0)}, **({} if east is None else {'east' if east else 'west': ('@side', z0 % 4, 0)})))
    return 'rug', e


for key, x, y, east in (('nw', 0, 0, False), ('n', 16, 0, None), ('ne', 32, 0, True), ('sw', 0, 16, False), ('s', 16, 16, None), ('se', 32, 16, True)):
    RUG.put(key, WHOLE.crop((x, y, x + 16, y + 16))); RUG.put(key + '_rim', RIM.crop((x, y, x + 16, y + 16)))
    piece('rug_' + key)(lambda key=key, y=y, east=east: rug(key, east, y > 0))


def states(kinds, models):
    variants, shown = {}, set()
    for kind in kinds:
        if kind in models:
            shown.add(kind)
            for facing, y in FACING_Y.items():
                variants[f'facing={facing},kind={kind}'] = {'model': NS + F.home + kind, **({'y': y} if y else {})}
    return variants, shown


if __name__ == '__main__':
    F.write(__doc__, "The quiet bathroom's fittings", states)

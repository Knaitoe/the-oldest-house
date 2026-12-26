#!/usr/bin/env python3
"""The Stanley's laundry (0.4.839, docs/UNFINISHED_CORNERS_0_4_839.md): every picture, model and state of hotel_laundry (labyrinth/HotelLaundryBlock.java
names the pieces): the flatwork ironer, three cells long with a sheet going through it, the soapstone double tub, the canvas carts, and the line across
the room with its sheets and towels.

The room had been three washing machines, a shelf and a bare floor beside the hotel's best-dressed corridor. A pixel of a picture is a pixel of the
model throughout. Run with --check to confirm the committed files.
"""
import random
from PIL import Image
from redrawn import NS, art, flat, speck, tone
from fittings import FACING_Y, Family, linen, put

F = Family('hotel_laundry', 'hotel_laundry', 'HotelLaundryBlock.java', 'Laundry Fitting')
piece, picture = F.piece, F.picture
ENAMEL, STEEL, IRON, LINEN, STONE, CANVAS, WATER, BRASS, TOWEL = '#dcdccf', '#9ea4a4', '#4b5052', '#e6e1d2', '#7d8580', '#b7a988', '#7da0a6', '#b2935a', '#c9b59a'


def enamel(seed):
    """Stove enamel, chipped to the iron in a few places."""
    rnd = random.Random(seed); im = flat(16, 16, ENAMEL, seed, 2)
    for _ in range(3):
        x, y = rnd.randrange(1, 14), rnd.randrange(1, 15)
        put(im, x, y, '#6c6a62'); put(im, x + 1, y, tone(ENAMEL, -26))
    return im


def weave(base, seed):
    rnd = random.Random(seed); im = Image.new('RGBA', (16, 16))
    for x in range(16):
        for y in range(16):
            put(im, x, y, tone(base, (2 if (x + y) % 2 else -2) + rnd.randint(-2, 2)))
    return im


def towel():
    """A bath towel, two bands of the hotel's brown near its hem."""
    rnd = random.Random(31); im = Image.new('RGBA', (16, 16))
    for x in range(16):
        for y in range(16):
            put(im, x, y, tone('#7d5a42' if y in (10, 11, 13) else TOWEL, rnd.randint(-5, 5)))
    return im


picture('enamel', enamel(1)); picture('steel', flat(16, 16, STEEL, 2, 4)); picture('iron', flat(16, 16, IRON, 3, 3)); picture('linen', linen(LINEN, 4)); picture('soapstone', speck(flat(16, 16, STONE, 5, 3), 6, (tone(STONE, 16), tone(STONE, -14)), .07))
picture('canvas', weave(CANVAS, 7)); picture('pad', weave('#cfc4a4', 8)); picture('water', speck(flat(16, 16, WATER, 9, 3), 10, ('#a9c2c4',), .06)); picture('cord', flat(16, 16, '#cdc2a6', 11, 6)); picture('peg', flat(16, 16, '#a98a5e', 12, 6))
picture('towel', towel()); picture('brass', flat(16, 16, BRASS, 13, 5))
S = F.sheet('faces', 32)
# The ironer's near end: a gauge, two buttons, a maker's plate; and its far end, the guard over the belt.
panel = flat(14, 11, ENAMEL, 20, 2)
for x in range(14):
    for y in range(11):
        if x in (0, 13) or y in (0, 10):
            put(panel, x, y, tone(ENAMEL, -30))
        d = ((x - 4) ** 2 + (y - 4) ** 2) ** .5
        if d < 2.6:
            put(panel, x, y, '#efeadb' if d < 1.8 else '#55585a')
put(panel, 4, 4, '#22262a'); put(panel, 5, 3, '#a33a2c'); put(panel, 9, 3, '#a33a2c'); put(panel, 11, 3, '#3f6a47')
for x in range(8, 13):
    put(panel, x, 7, BRASS); put(panel, x, 8, tone(BRASS, -34))
S.put('panel', panel)
guard = flat(14, 11, ENAMEL, 21, 2)
for x in range(14):
    for y in range(11):
        if x in (0, 13) or y in (0, 10):
            put(guard, x, y, tone(ENAMEL, -30))
        elif 3 <= x <= 10 and y in (3, 5, 7):
            put(guard, x, y, '#4a4e50')
S.put('guard', guard)


def b(*box, **faces):
    return F.b(*box, sheet=S, **faces)


def rollers():
    """The padded drum over its bed, eight-sided."""
    return [b(0, 7, 5, 16, 13, 11, 'pad'), F.b(0, 7, 5, 16, 13, 11, 'pad', spin={'angle': 45, 'axis': 'x', 'origin': [8, 10, 8]}, only=('north', 'south', 'up', 'down'))]


@piece('ironer_l')
def ironer_near():
    return 'faces', [b(0, 2, 3, 15, 14, 14, 'enamel'), b(.5, 2.5, 2.5, 14.5, 13.5, 3, 'enamel', north='@panel'), b(1, 0, 4, 3, 2, 6, 'iron'), b(1, 0, 11, 3, 2, 13, 'iron'), b(12, 0, 4, 14, 2, 6, 'iron'), b(12, 0, 11, 14, 2, 13, 'iron')]


@piece('ironer_m')
def ironer_middle():
    # The bed, the drum, the hood behind it; a sheet coming off it into the tray in front.
    return 'faces', [b(0, 2, 4, 16, 6, 14, 'steel'), b(0, 6, 12, 16, 14, 14, 'enamel'), b(0, 13, 9, 16, 14, 12, 'enamel')] + rollers() + \
        [b(1, 6, 1, 15, 6.6, 5, 'linen'), b(1, 3, .4, 15, 6.6, 1, 'linen'), b(0, 5, 2, 16, 6, 4, 'steel')]


@piece('ironer_r')
def ironer_far():
    return 'faces', [b(1, 2, 3, 16, 14, 14, 'enamel'), b(1.5, 2.5, 2.5, 15.5, 13.5, 3, 'enamel', north='@guard'), b(2, 0, 4, 4, 2, 6, 'iron'), b(2, 0, 11, 4, 2, 13, 'iron'), b(13, 0, 4, 15, 2, 6, 'iron'), b(13, 0, 11, 15, 2, 13, 'iron')]


def tub(left):
    """Half of the double tub: a well with water in it, the wall between the two at its inner side, a brass tap over the back rim. (Seen from the front, the left is the east.)"""
    x0, x1 = (0, 15) if left else (1, 16); inner = (0, 1) if left else (15, 16); outer = (13, 15) if left else (1, 3); w0, w1 = (1, 13) if left else (3, 15); leg = 12 if left else 2
    return 'faces', [b(x0, 6, 2, x1, 15, 4, 'soapstone'), b(x0, 6, 14, x1, 16, 16, 'soapstone'), b(outer[0], 6, 4, outer[1], 15, 14, 'soapstone'), b(inner[0], 6, 4, inner[1], 15, 14, 'soapstone'),
                     b(w0, 6, 4, w1, 8, 14, 'soapstone'), b(w0, 8, 4, w1, 11, 14, only=('up',), up='water'), b(leg, 0, 3, leg + 2, 6, 5, 'iron'), b(leg, 0, 13, leg + 2, 6, 15, 'iron'),
                     b(7, 16, 14.5, 9, 19, 16, 'brass'), b(7, 18, 11, 9, 19, 14.5, 'brass'), b(7.5, 17, 11, 8.5, 18, 12, 'brass'), b(5, 17, 15, 7, 18, 16, 'brass'), b(9, 17, 15, 11, 18, 16, 'brass')]


@piece('tub_l')
def tub_left():
    return tub(True)


@piece('tub_r')
def tub_right():
    return tub(False)


def cart():
    return [b(1, 2, 1, 15, 3, 15, 'steel')] + [b(x, 0, z, x + 1, 2, z + 2, 'iron') for x in (2, 13) for z in (2, 12)] + \
        [b(1, 3, 1, 15, 13, 2, 'canvas'), b(1, 3, 14, 15, 13, 15, 'canvas'), b(1, 3, 2, 2, 13, 14, 'canvas'), b(14, 3, 2, 15, 13, 14, 'canvas'), b(.5, 13, .5, 15.5, 14, 2, 'steel'), b(.5, 13, 14, 15.5, 14, 15.5, 'steel'), b(.5, 13, 2, 2, 14, 14, 'steel'), b(14, 13, 2, 15.5, 14, 14, 'steel')]


@piece('cart')
def cart_full():
    return 'faces', cart() + [b(2, 10, 2, 14, 13, 14, 'linen'), b(3, 13, 4, 10, 15, 12, 'linen'), b(9, 13, 3, 13, 14.5, 9, 'linen')]


@piece('cart_empty')
def cart_low():
    return 'faces', cart() + [b(2, 3, 2, 14, 5, 14, 'linen'), b(4, 5, 5, 11, 6.5, 12, 'towel')]


CORD = (0, 14, 7.6, 16, 14.8, 8.4)


@piece('line')
def line():
    return 'faces', [b(*CORD, 'cord')]


@piece('sheet')
def sheet_high():
    return 'faces', [b(*CORD, 'cord'), b(0, 0, 7.5, 16, 14, 8.5, 'linen', up=None), b(2, 12, 7, 3, 15.5, 9, 'peg'), b(13, 12, 7, 14, 15.5, 9, 'peg')]


@piece('sheet_low')
def sheet_low():
    return 'faces', [b(0, 3, 7.5, 16, 16, 8.5, 'linen')]


@piece('towel')
def towel_hung():
    return 'faces', [b(*CORD, 'cord'), b(3, 0, 7.5, 13, 14, 8.5, 'towel'), b(4, 12, 7, 5, 15.5, 9, 'peg'), b(11, 12, 7, 12, 15.5, 9, 'peg')]


def states(kinds, models):
    variants, shown = {}, set()
    for kind in kinds:
        if kind in models:
            shown.add(kind)
            for facing, y in FACING_Y.items():
                variants[f'facing={facing},kind={kind}'] = {'model': NS + F.home + kind, **({'y': y} if y else {})}
    return variants, shown


NAMES = {'ironer_l': 'Flatwork ironer, near end', 'ironer_m': 'Flatwork ironer, drum', 'ironer_r': 'Flatwork ironer, far end', 'tub_l': 'Soapstone tub, left', 'tub_r': 'Soapstone tub, right', 'cart': 'Laundry cart, full',
         'cart_empty': 'Laundry cart', 'line': 'Drying line', 'sheet': 'Sheet on the line', 'sheet_low': 'Sheet, lower half', 'towel': 'Towel on the line'}

if __name__ == '__main__':
    F.write(__doc__, "the hotel's laundry", states, None, {f'piece.the_oldest_house.hotel_laundry.{k}': v for k, v in NAMES.items()})

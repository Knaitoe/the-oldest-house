#!/usr/bin/env python3
"""The backs of Drisking's shops (0.4.839, docs/UNFINISHED_CORNERS_0_4_839.md): every picture, model and state of

- borrasca_back: what hangs on a shop's back wall and stands against it (labyrinth/BorrascaBackBlock.java names the pieces);
- borrasca_weatherboard and borrasca_weatherboard_white: the painted boards of the diner and of the doctor's office.

The backs had been bare walls from corner to corner, and the diner's the plain plaster the builder fills its halls with. A pixel of a
picture is a pixel of the model throughout. Run with --check to confirm the committed files.
"""
import random
from PIL import Image
from redrawn import NS, art, flat, mix, speck, tone
from draw_cold_room_art import shade
from fittings import FACING_Y, Family, grain, put

F = Family('borrasca_back', 'borrasca_back', 'BorrascaBackBlock.java', 'Back of a Shop')
b, piece, picture = F.b, F.piece, F.picture

# ------------------------------------------------------------------------------------------------ materials
DOOR, FRAME, ZINC, GALV, KEG, BOX = '#5a6b62', '#4a5650', '#8b9497', '#959da0', '#a4aaac', '#7d8688'
CRATE, PALLET, CONCRETE, GLASS, BROWN, GREEN = '#a5784a', '#9b8568', '#96938b', '#c9d3cf', '#5b3a1e', '#3f6a47'


def metal(base, seed, along='y', streaks=5):
    """Sheet metal: nearly even, with a few long streaks where the weather has run down it."""
    rnd = random.Random(seed); im = flat(16, 16, base, seed, 2)
    for _ in range(streaks):
        at, start, run, k = rnd.randrange(16), rnd.randrange(0, 9), rnd.randint(4, 9), rnd.choice((-9, -6, 6))
        for d in range(start, min(16, start + run)):
            put(im, *((at, d) if along == 'y' else (d, at)), tone(base, k + rnd.randint(-1, 1)))
    return im


def ribbed(base, seed):
    """A can's side: an upright rib to every other pixel, dented here and there."""
    rnd = random.Random(seed); im = Image.new('RGBA', (16, 16))
    for x in range(16):
        for y in range(16):
            put(im, x, y, tone(base, (6, -12)[x % 2] + rnd.randint(-2, 2)))
    for _ in range(3):
        x, y = rnd.randrange(1, 14), rnd.randrange(3, 13)
        for dx, dy in ((0, 0), (1, 0), (0, 1)):
            put(im, x + dx, y + dy, tone(base, -26))
    return im


picture('door_paint', metal(DOOR, 10)); picture('door_frame', metal(FRAME, 11)); picture('zinc', metal(ZINC, 12)); picture('zinc_inside', flat(16, 16, tone(ZINC, -58), 13, 2))
picture('aluminum', metal('#aeb3b1', 14, 'x', 4)); picture('meter_gray', metal(BOX, 15, streaks=3)); picture('can', ribbed(GALV, 16)); picture('can_lid', metal(GALV, 17, 'x', 4))
picture('keg', metal(KEG, 18, 'x', 6)); picture('crate', grain(CRATE, 19, 'x')); picture('pallet', grain(PALLET, 20, 'x')); picture('pallet_end', grain(tone(PALLET, -14), 21, 'y'))
picture('concrete', speck(flat(16, 16, CONCRETE, 22, 4), 23, (tone(CONCRETE, -20), tone(CONCRETE, 12)), .08)); picture('iron', metal('#3b3f40', 24, streaks=2))
picture('jar', flat(16, 16, GLASS, 25, 3)); picture('bottle_green', flat(16, 16, GREEN, 26, 5)); picture('bottle_brown', flat(16, 16, BROWN, 27, 5)); picture('cap', flat(16, 16, '#b53a30', 28, 6))

S = F.sheet('faces', 32)
# The door's leaf, the lower half: a kick plate, scuffed, and two dents.
low = flat(13, 16, DOOR, 30, 2)
for y in range(11, 15):
    for x in range(1, 12):
        put(low, x, y, tone('#9aa09e', random.Random(x * 31 + y).randint(-5, 4)))
for x, y in ((3, 12), (4, 12), (5, 13), (8, 11), (9, 12)):
    put(low, x, y, '#7a807e')
for x, y in ((3, 5), (4, 5), (4, 6), (7, 9), (8, 9)):
    put(low, x, y, tone(DOOR, -14))
for x in range(13):
    put(low, x, 15, tone(DOOR, -24))
S.put('leaf_low', low)
# The upper half: a small light of wired glass, and the bolt's rose. The meter's face: its figures, and the wheel with its one dark mark.
high = flat(13, 14, DOOR, 31, 2)
for y in range(2, 10):
    for x in range(4, 9):
        edge = x in (4, 8) or y in (2, 9)
        put(high, x, y, FRAME if edge else ('#5d6f74' if (x + y) % 3 == 0 else '#27333a'))
put(high, 5, 3, '#8ea2a6'); put(high, 6, 3, '#5d6f74'); put(high, 5, 4, '#5d6f74')
for x, y in ((11, 12), (11, 13)):
    put(high, x, y, '#8c9290')
S.put('leaf_high', high)
S.put('dial', art('''
    .kkkk.
    kididk
    kwwwwk
    ksssik
    kwwwwk
    .kkkk.''', {'k': '#596063', 'w': '#cfcfc4', 'i': '#3a3d3e', 'd': '#e4e1d2', 's': '#9aa2a3'}))
S.put('dial_rim', flat(6, 6, '#6b7376', 32, 3))
S.put('louvers', art('''
    ZZZZZZZZZZZZZZ
    zzzzzzzzzzzzzz
    dddddddddddddd
    ZZZZZZZZZZZZZZ
    zzzzzzzzzzzzzz
    dddddddddddddd
    ZZZZZZZZZZZZZZ
    zzzzzzzzzzzzzz
    dddddddddddddd
    ZZZZZZZZZZZZZZ''', {'Z': tone(ZINC, 14), 'z': tone(ZINC, -4), 'd': tone(ZINC, -62)}))
S.put('grease', art('''
    .gg.g..gg.
    .gg.g..g..
    ..g.gg.g..
    ..g..g....
    .....g....''', {'g': '#5b4c36'}))
S.put('crate_side', art('''
    ccCcccccCcccCc
    cCcnccccccnccc
    dddddddddddddd
    CccccCcccccCcc
    ccRRcRRcRRcccC
    cccccccccccccc''', {'c': CRATE, 'C': tone(CRATE, 10), 'n': tone(CRATE, -40), 'd': tone(CRATE, -58), 'R': '#8e3a2c'}))
S.put('crate_end', art('''
    cccCcccccC
    ccnccccncc
    dddddddddd
    cccddddccc
    Cccddddccc
    ccccccCccc''', {'c': tone(CRATE, -8), 'C': tone(CRATE, 4), 'n': tone(CRATE, -44), 'd': tone(CRATE, -62)}))


# ------------------------------------------------------------------------------------------------ the pieces, drawn on a wall to the south of them
@piece('door')
def door():
    return 'faces', [b(0, 0, 13, 1.5, 16, 16, 'door_frame'), b(14.5, 0, 13, 16, 16, 16, 'door_frame'),
                     b(1.5, .5, 14, 14.5, 16, 16, 'door_paint', S, north='@leaf_low'), b(1.5, 0, 12.5, 14.5, .5, 16, 'aluminum'),
                     # The lever, at the latch side.
                     b(2.5, 13, 13.5, 4, 15.5, 14, 'aluminum'), b(2.75, 14, 12.5, 6, 14.75, 13.25, 'aluminum'), b(2.75, 14, 13.25, 3.75, 14.75, 13.5, 'aluminum')]


@piece('door_top')
def door_top():
    return 'faces', [b(0, 0, 13, 1.5, 16, 16, 'door_frame'), b(14.5, 0, 13, 16, 16, 16, 'door_frame'), b(1.5, 14, 13, 14.5, 16, 16, 'door_frame'),
                     b(1.5, 0, 14, 14.5, 14, 16, 'door_paint', S, north='@leaf_high'), b(2.5, 1, 13.5, 4, 2.5, 14, 'aluminum')]


@piece('lamp')
def lamp():
    # A bulkhead lamp: its box on the wall, the glass jar hanging from it, a cage of wire round that.
    wires = [b(x, 2, z, x + .5, 8, z + .5, 'iron') for x, z in ((5.75, 10.25), (9.75, 10.25), (5.75, 14), (9.75, 14), (7.75, 9.75))]
    return [b(6, 8, 13, 10, 12, 16, 'meter_gray'), b(6.5, 8, 10.5, 9.5, 9.5, 13, 'meter_gray'), b(6.5, 3, 10.75, 9.5, 8, 13.75, 'jar'),
            b(5.75, 2, 10.25, 10.25, 2.5, 14.5, 'iron'), b(5.75, 5, 10, 10.25, 5.4, 10.25, 'iron')] + wires


@piece('meter')
def meter():
    return 'faces', [b(4, 1, 13, 12, 13, 16, 'meter_gray'), b(4.5, 12.99, 12.5, 11.5, 13.5, 16, 'zinc'), b(5, 5, 11, 11, 11, 13, None, S, north='@dial', east='@dial_rim', west='@dial_rim', up='@dial_rim', down='@dial_rim'),
                     b(5.5, 2, 12.75, 10.5, 4, 13, 'zinc'), b(7, 0, 14, 9, 1, 16, 'zinc')]


@piece('conduit')
def conduit():
    return [b(7, 0, 14, 9, 16, 16, 'zinc'), b(6, 10, 13.75, 10, 11, 16, 'iron')]


@piece('downspout')
def downspout():
    return [b(6.5, 0, 12.5, 9.5, 16, 15.5, 'zinc'), b(6, 7.5, 12.25, 10, 8.5, 16, 'zinc')]


@piece('downspout_foot')
def downspout_foot():
    return [b(6.5, 3.5, 12.5, 9.5, 16, 15.5, 'zinc'), b(6, 11, 12.25, 10, 12, 16, 'zinc'), b(6.5, 1.5, 9.5, 9.5, 3.5, 15.5, 'zinc', north='zinc_inside'),
            # The block it runs out on.
            b(4.5, 0, 2, 11.5, 1, 10.5, 'concrete'), b(4.5, 1, 2, 5.5, 1.75, 10.5, 'concrete'), b(10.5, 1, 2, 11.5, 1.75, 10.5, 'concrete')]


def trough():
    return [b(0, 11, 11.5, 16, 12, 16, 'zinc'), b(0, 12, 11.5, 16, 15, 12.25, 'zinc', south='zinc_inside'), b(0, 12, 15.25, 16, 15, 16, 'zinc', north='zinc_inside'),
            b(0, 12, 12.25, 16, 12.05, 15.25, only=['up'], up='zinc_inside'), b(7.5, 14.4, 12.25, 8.5, 14.9, 15.25, 'zinc')]


@piece('gutter')
def gutter():
    return trough()


@piece('gutter_outlet')
def gutter_outlet():
    return trough() + [b(6.5, 0, 12.5, 9.5, 11, 15.5, 'zinc'), b(6, 9.5, 12.25, 10, 11, 15.75, 'zinc')]


@piece('vent')
def vent():
    # What the kitchen blows out through: a hood of sheet zinc, slatted in front, and what has run down the wall from it.
    return 'faces', [b(1, 4, 11, 15, 14, 16, 'zinc', S, north='@louvers', down='zinc_inside'), b(.5, 14, 10.5, 15.5, 15, 16, 'zinc'),
                     b(3, -1, 15.9, 13, 4, 15.9, None, S, only=['north'], north='@grease')]


def round_can(y0, y1, r, tex, top=None, bottom=None):
    """Eight-sided, near enough: three boxes through one another."""
    top, bottom = top or tex, bottom or tex; s = r - 2
    return [b(8 - s, y0, 8 - r, 8 + s, y1, 8 + r, tex, up=top, down=bottom), b(8 - r, y0, 8 - s, 8 + r, y1, 8 + s, tex, up=top, down=bottom),
            b(8 - r + 1, y0, 8 - r + 1, 8 + r - 1, y1 - .01, 8 + r - 1, tex, up=top, down=bottom)]


@piece('trash_can')
def trash_can():
    return round_can(0, 12, 5.5, 'can') + round_can(12, 13, 6, 'can_lid') + [b(6, 13, 7.5, 6.75, 14.5, 8.5, 'iron'), b(9.25, 13, 7.5, 10, 14.5, 8.5, 'iron'), b(6, 14.5, 7.5, 10, 15, 8.5, 'iron'),
                                                                             b(1.75, 8, 6.5, 2.5, 9, 9.5, 'iron'), b(13.5, 8, 6.5, 14.25, 9, 9.5, 'iron')]


@piece('crates')
def crates():
    # Two crates of empties, one on the other; the upper one full.
    out = []
    for x0, y0, z0 in ((1, 0, 4.5), (1.5, 6, 5)):
        out.append(b(x0, y0, z0, x0 + 14, y0 + 6, z0 + 10, 'crate', S, north='@crate_side', south='@crate_side', east='@crate_end', west='@crate_end', up='crate'))
    for i in range(5):
        for k in range(3):
            x, z, tex = 2.75 + i * 2.5, 6.5 + k * 2.75, 'bottle_brown' if (i * 2 + k) % 3 else 'bottle_green'
            if (i, k) == (3, 1):
                continue
            out += [b(x, 12, z, x + 1.5, 13.5, z + 1.5, tex), b(x + .25, 13.5, z + .25, x + 1.25, 14.5, z + 1.25, tex)]
            if (i + k) % 4 == 0:
                out.append(b(x + .2, 14.5, z + .2, x + 1.3, 14.9, z + 1.3, 'cap'))
    return 'faces', out


@piece('keg')
def keg():
    return round_can(1, 13, 5, 'keg') + round_can(0, 1, 4.5, 'iron') + round_can(4, 5, 5.5, 'keg') + round_can(9, 10, 5.5, 'keg') + \
        [b(3.5, 13, 5.5, 4.5, 15, 10.5, 'keg'), b(11.5, 13, 5.5, 12.5, 15, 10.5, 'keg'), b(5.5, 13, 3.5, 10.5, 15, 4.5, 'keg'), b(5.5, 13, 11.5, 10.5, 15, 12.5, 'keg'), b(7, 13, 7, 9, 13.75, 9, 'iron')]


@piece('pallet')
def pallet():
    # On its edge against the wall: slats before and behind, three bearers between them, one slat split off short.
    out = [b(x, 0, 12.5, x + 1.5, 15, 15, 'pallet_end') for x in (0, 7.25, 14.5)]
    for i, y in enumerate((0, 3.25, 6.5, 9.75, 13)):
        out.append(b(0, y, 11.75, 9.5 if i == 3 else 16, y + 2, 12.5, 'pallet')); out.append(b(0, y, 15, 16, y + 2, 15.75, 'pallet'))
    return out


# ------------------------------------------------------------------------------------------------ the painted boards
def weatherboard(paint, v):
    """Four boards to the block, each lit along its lower edge and dark under it, one of them butted; the paint gone from a spot in two of the four drawings."""
    rnd = random.Random(400 + v + (50 if paint == WHITE else 0)); im = Image.new('RGBA', (16, 16))
    for i in range(4):
        lift = rnd.choice((-3, 0, 0, 2))
        for x in range(16):
            for y, k in enumerate((-30, 0, 3, 7)):
                put(im, x, i * 4 + y, tone(paint, k + lift + (rnd.randint(-2, 2))))
    joint = {0: (0, 9), 1: (2, 4), 2: (1, 12), 3: (3, 6)}[v]
    for y in range(1, 4):
        put(im, joint[1], joint[0] * 4 + y, tone(paint, -22))
    if v >= 2:
        x, y = rnd.randrange(2, 10), rnd.randrange(4) * 4 + 1
        for dx, dy in (((0, 2), (1, 2), (2, 2), (3, 2), (4, 2), (1, 1)) if v == 2 else ((0, 1), (0, 2), (1, 2))):
            put(im, x + dx, y + dy, mix(paint, '#87735a', .75 if dy == 2 else .5))
    return im


CREAM, WHITE = '#ddcfa6', '#dcdcd2'


def around():
    pictures, data = {}, {}
    for name, paint in (('borrasca_weatherboard', CREAM), ('borrasca_weatherboard_white', WHITE)):
        choices = []
        for v, weight in enumerate((5, 5, 1, 1)):
            key = name + (f'_{v}' if v else ''); pictures['block/' + key] = weatherboard(paint, v)
            data[f'models/block/{key}.json'] = {'parent': 'minecraft:block/cube_all', 'textures': {'all': NS + 'block/' + key}}
            choices.append({'model': NS + 'block/' + key, 'weight': weight})
        data[f'blockstates/{name}.json'] = {'variants': {'': choices}}
    return pictures, data


def states(kinds, models):
    variants, shown = {}, set()
    for kind in kinds:
        if kind in models:
            shown.add(kind)
            for facing, y in FACING_Y.items():
                variants[f'facing={facing},kind={kind}'] = {'model': NS + F.home + kind, **({'y': y} if y else {})}
    return variants, shown


NAMES = {'door': 'Back door, lower half', 'door_top': 'Back door, upper half', 'lamp': 'Caged lamp', 'meter': 'Electric meter', 'conduit': 'Conduit', 'downspout': 'Downspout', 'downspout_foot': 'Downspout, foot',
         'gutter': 'Gutter', 'gutter_outlet': 'Gutter, outlet', 'vent': 'Kitchen vent', 'trash_can': 'Trash can', 'crates': 'Crates of empties', 'keg': 'Beer keg', 'pallet': 'Pallet'}

if __name__ == '__main__':
    F.write(__doc__, "the backs of Drisking's shops", states, around(), {'borrasca_weatherboard': 'Cream Weatherboard', 'borrasca_weatherboard_white': 'White Weatherboard',
                                                                         **{f'piece.the_oldest_house.borrasca_back.{k}': v for k, v in NAMES.items()}})

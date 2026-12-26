#!/usr/bin/env python3
"""The dead trees by the tarn (0.4.839, docs/UNFINISHED_CORNERS_0_4_839.md): every picture, model and state of usher_tree (labyrinth/UsherTreeBlock.java names the
pieces). "A few white trunks of decayed trees", as the story has them: a foot with its roots, a trunk split by weather, the fork where a bough goes off and
parts into twigs, a thinner length with a shorter one, and the broken top; and the stump of one that was felled, with the account laid on it. They had been
six posts of stripped oak with two bits of garden fence each, and a block of dark timber.

A bough leaves toward the way its piece faces. A pixel of a picture is a pixel of the model throughout. Run with --check to confirm the committed files.
"""
import random
from PIL import Image
from redrawn import NS, tone
from fittings import FACING_Y, Family, put

F = Family('usher_tree', 'usher_tree', 'UsherTreeBlock.java', 'Dead Tree')
piece, picture, b = F.piece, F.picture, F.b
WOOD, DARK = '#b3aea1', '#5c574e'


def weathered(seed, base=WOOD, splits=3):
    """Wood that has stood without its bark for years: gray-white, long in the grain, split along it here and there."""
    rnd = random.Random(seed); im = Image.new('RGBA', (16, 16))
    for x in range(16):
        lift, y = rnd.choice((-9, -5, -2, 0, 3, 6)), 0
        while y < 16:
            run, step = rnd.randint(4, 9), rnd.randint(-4, 4)
            for k in range(y, min(16, y + run)):
                put(im, x, k, tone(base, lift + step + rnd.randint(-1, 1)))
            y += run
    for _ in range(splits):
        # A split starts as a hair, opens, and closes again.
        x, y, n = rnd.randrange(5, 11), rnd.randrange(0, 6), rnd.randint(7, 10)
        for k in range(n):
            put(im, x, y + k, tone(DARK if n // 4 <= k < n - n // 4 else '#8a8477', rnd.randint(-5, 6)))
            if k == n // 2:
                x += rnd.choice((-1, 1))
    return im


def broken():
    """The wood inside, where the top has snapped: rings, and dark in the middle."""
    rnd = random.Random(9); im = Image.new('RGBA', (16, 16))
    for x in range(16):
        for y in range(16):
            r = max(abs(x - 7.5), abs(y - 7.5))
            put(im, x, y, tone(DARK if r < 1.6 else '#8f8878' if int(r) % 2 else '#a49d8c', rnd.randint(-4, 4)))
    return im


def felled(seed):
    """The side of a stump: the same gray wood, but it has dried from the cut down, and the checks run in from the top, no two to the same depth."""
    rnd = random.Random(seed); im = weathered(seed, splits=0)
    for x, n in ((1, 7), (4, 13), (7, 5), (9, 10), (13, 14), (15, 4)):
        for y in range(n):
            put(im, x, y, tone(DARK if y < n * .6 else '#8a8477', rnd.randint(-6, 8)))
            if y == n // 2 and rnd.random() < .6:
                x += rnd.choice((-1, 1))
    for x in range(16):  # darker where it stands in the wet leaves
        for y in range(16 - rnd.randint(1, 3), 16):
            put(im, x, y, tone('#7c776a', rnd.randint(-6, 6)))
    return im


def sawn():
    """Its top: rings round a heart that is not quite in the middle, and the checks from there to the edge."""
    rnd = random.Random(12); im = Image.new('RGBA', (16, 16))
    for x in range(16):
        for y in range(16):
            r = ((x - 6.6) ** 2 + (y - 8.2) ** 2) ** .5
            put(im, x, y, tone(DARK if r < 1.1 else '#8f8878' if 2.6 < r < 3.6 or 5.4 < r < 6.4 or 8.2 < r < 9.2 else '#a9a291', rnd.randint(-3, 3)))
    for way in (((8, 7), (9, 7), (10, 6), (11, 5), (12, 5), (13, 4)), ((5, 9), (4, 10), (4, 11), (3, 12)), ((7, 10), (8, 11), (8, 12), (9, 13), (9, 14))):
        for i, (x, y) in enumerate(way):
            put(im, x, y, tone(DARK if i < len(way) - 1 else '#7d7768', rnd.randint(-4, 6)))
    return im


picture('wood', weathered(1, splits=0)); picture('wood_split', weathered(2, splits=1)); picture('twig', weathered(3, '#a8a294', 0)); picture('end', broken()); picture('felled', felled(5)); picture('sawn', sawn())


def trunk(x0, x1, y0=0, y1=16, m='wood'):
    return b(x0, y0, x0, x1, y1, x1, m, up='end', down='end')


def limb(y, z, thick, long, angle, x=8, axis='x', m='twig'):
    """A length of wood from a spot outward and up, leaning `angle` off the upright: north for a negative one about x, east for a negative one about z."""
    h = thick / 2
    return b(x - h, y, z - h, x + h, y + long, z + h, m, spin={'angle': angle, 'axis': axis, 'origin': [x, y, z]})


def end(y, z, long, angle):
    """Where a limb about x ends."""
    t = {45: .7071, 22.5: .9239}[abs(angle)]; return y + long * t, z - long * (1 - t * t) ** .5


@piece('foot')
def foot():
    # The roots run out over the ground, each a little lower than the wood it leaves.
    return [trunk(4, 12, m='wood_split'), b(5, 0, 1, 9, 3, 4, 'wood'), b(6, 0, 0, 8, 1.5, 1, 'wood'), b(12, 0, 6, 15, 2.5, 10, 'wood'), b(1, 0, 5, 4, 2, 8, 'wood'), b(7, 0, 12, 11, 3.5, 15, 'wood')]


@piece('trunk')
def plain():
    return [trunk(4, 12)]


@piece('fork')
def fork():
    # The bough goes off at half a right angle and parts: one arm steeper, one to either side; the stub of another at the back.
    y, z = end(4, 8, 14, -45); y1, z1 = end(y - 1, z, 12, -22.5)
    return [trunk(4.5, 11.5, m='wood_split'), limb(4, 8, 3, 14.5, -45), limb(y - 1, z, 2, 12, -22.5), limb(y - 1.5, z + .5, 1.5, 10, -45, axis='z'), limb(y + 3, z - 2, 1, 7, 45, axis='z'), limb(y1 - 3, z1 + 1, 1, 7, -45),
            b(6.5, 9, 11.5, 9.5, 12, 14, 'wood', south='end')]


@piece('thin')
def thin():
    y, z = end(5, 8, 10, -45)
    return [trunk(5.5, 10.5), limb(5, 8, 2, 10.5, -45), limb(y - .5, z, 1.5, 9, -22.5), limb(y - .5, z + .5, 1, 8, 45, axis='z'), b(7, 3, 10.5, 9, 5, 13, 'wood', south='end')]


@piece('top')
def top():
    # It has snapped: a long splinter on one side, the rest low, and one thin bough left.
    return [trunk(6, 10, 0, 7), b(6, 7, 6, 8, 12, 8, 'wood', up='end'), b(6.5, 12, 6.5, 7.5, 16, 7.5, 'twig'), b(8, 7, 8, 10, 8.5, 10, 'wood', up='end'), limb(2, 8, 1.5, 12, -45), limb(9, 1, 1, 8, -22.5)]


@piece('stump')
def stump():
    # Sawn from one side until it went: the last of the wood tore, and stands up along two edges, clear of the book that lies on the cut. Broad at the
    # foot, its roots out over the ground.
    cut = [b(1, 0, 3, 15, 16, 13, 'felled', up='sawn', down='end'), b(3, 0, 1, 13, 16, 15, 'felled', up='sawn', down='end')]
    torn = [b(x0, 16, 1, x1, 16 + h, 2, 'wood', up='end') for x0, x1, h in ((3, 5, 2), (5, 7, 5), (7, 8, 3), (8, 10, 6.5), (10, 13, 4))]
    torn += [b(14, 16, z0, 15, 16 + h, z1, 'wood', up='end') for z0, z1, h in ((3, 5, 5.5), (5, 6, 8), (6, 8, 4), (8, 9, 2))]
    foot = [b(0, 0, 4, 16, 3, 12, 'wood'), b(4, 0, 0, 12, 3, 16, 'wood'), b(2, 0, 2, 14, 2, 14, 'wood')]
    roots = [b(-3, 0, 6, 0, 2.5, 9, 'wood'), b(-6, 0, 7, -3, 1.2, 9, 'wood'), b(6, 0, 16, 9, 2, 19, 'wood'), b(16, 0, 5, 18, 2, 8, 'wood'), b(9, 0, -3, 12, 2.2, 0, 'wood'), b(10, 0, -5, 12, 1, -3, 'wood')]
    return cut + torn + foot + roots


def states(kinds, models):
    variants, shown = {}, set()
    for kind in kinds:
        if kind in models:
            shown.add(kind)
            for facing, y in FACING_Y.items():
                for wet in ('false', 'true'):
                    variants[f'facing={facing},kind={kind},waterlogged={wet}'] = {'model': NS + F.home + kind, **({'y': y} if y else {})}
    return variants, shown


NAMES = {'foot': 'Dead tree, foot', 'trunk': 'Dead tree, trunk', 'fork': 'Dead tree, fork', 'thin': 'Dead tree, upper trunk', 'top': 'Dead tree, broken top', 'stump': 'Stump'}

if __name__ == '__main__':
    F.write(__doc__, 'the dead trees by the tarn', states, None, {f'piece.the_oldest_house.usher_tree.{k}': v for k, v in NAMES.items()})

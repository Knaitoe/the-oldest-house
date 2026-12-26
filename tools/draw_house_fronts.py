#!/usr/bin/env python3
"""What the houses are made of that the House's doors stand in out of doors (0.4.838, docs/ARRIVAL_HOUSES_0_4_838.md): every picture, model and state of

- house_front: windows two cells high with a blind down, curtains drawn, shutters to or boards nailed over them, a small square window, a vent for a
  gable, the two leaves of a big door, and painted boards for corners and frames (labyrinth/HouseFrontBlock.java names the pieces); each in four coats
  of paint;
- front_iron and front_iron_slab: corrugated iron, walls and roof.

A pixel of a picture is a pixel of the model throughout. Run with --check to confirm the committed files.
"""
import random
from PIL import Image
from redrawn import NS, flat, mix, tone
from fittings import FACING_Y, Family, grain, put

F = Family('house_front', 'house_front', 'HouseFrontBlock.java', 'House Front')
b = F.b
COATS = {'white': '#c9c4b4', 'green': '#4a5c4c', 'brown': '#5d4532', 'gray': '#817b72'}
SHUTTERS = {'white': '#3f5348', 'green': '#3e5041', 'brown': '#513a29', 'gray': '#77716a'}
GLASS, GLINT, BLIND, CLOTH, BOARD = '#1d2328', '#34404a', '#c2b48d', '#7f564c', '#8c8272'


# ------------------------------------------------------------------------------------------------ materials
def paint(coat, seed, along):
    """Old paint over wood: the grain still shows through it, and here and there it has come off."""
    im = grain(COATS[coat], seed, along, spread=2, knots=0); rnd = random.Random(seed + 7)
    for _ in range(3 if coat != 'gray' else 0):
        x, y = rnd.randrange(15), rnd.randrange(15)
        for d in range(rnd.randint(1, 3)):
            put(im, *((x + d, y) if along == 'x' else (x, y + d)), mix(COATS[coat], '#7d6d58', .7))
    return im


for i, c in enumerate(COATS):
    F.picture(f'paint_x_{c}', paint(c, 100 + i, 'x')); F.picture(f'paint_y_{c}', paint(c, 110 + i, 'y'))
F.picture('board', grain(BOARD, 120, 'x', spread=6, knots=2))


# ------------------------------------------------------------------------------------------------ what is behind the glass
def dark(w, h, seed, glint=True):
    """Glass with an unlit room behind it: nearly black, a streak of sky across it."""
    im = flat(w, h, GLASS, seed, 1)
    if glint:
        for d in range(4):
            for x, y in ((w - 6 + d, 4 - d), (w - 5 + d, 4 - d)):
                if 0 <= x < w and 0 <= y < h:
                    put(im, x, y, GLINT)
    return im


def blind(high):
    """A roller blind, yellowed; it ends a hand below the middle rail, with its cord and ring."""
    w, h = 12, 13 if high else 14; im = dark(w, h, 130, not high); rnd = random.Random(131)
    down = h if high else 5
    for y in range(down):
        for x in range(w):
            k = (-10 if x in (0, w - 1) else 0) + rnd.randint(-2, 2) + (4 if x in (3, 4) else 0) - (y if high and y < 2 else 0) * 3
            put(im, x, y, tone(BLIND, k))
    if high:
        for x in range(w):
            put(im, x, 0, tone(BLIND, -44)); put(im, x, 1, tone(BLIND, -16))
    else:
        for x in range(w):
            put(im, x, 4, tone(BLIND, -24))
        put(im, 6, 5, tone(BLIND, -30)); put(im, 6, 6, tone(BLIND, -30)); put(im, 5, 7, tone(BLIND, -10)); put(im, 7, 7, tone(BLIND, -10)); put(im, 6, 8, tone(BLIND, -10))
    return im


def curtain(high):
    """Two curtains pulled to, not quite: a finger's width of the dark between them, wider toward the sill."""
    w, h = 12, 13 if high else 14; im = dark(w, h, 140, False); rnd = random.Random(141)
    folds = (-4, 7, 2, -12, -3, 9, 1, -10, 5, 8, -6, -14)
    for y in range(h):
        gap = 0 if high else (1 if y < 8 else 2)
        for x in range(w):
            if gap and abs(x - 6 + (.5 if gap == 2 else 0)) < gap * .6 + .2:
                continue
            put(im, x, y, tone(CLOTH, folds[(x + (0 if high or y < 6 else 0)) % 12] + rnd.randint(-2, 2) - (18 if high and y == 0 else 0)))
    return im


def louvers(coat, high):
    """A pair of shutters to: a stile either side of each leaf, a rail at its foot and its head, slats between, and the line where the leaves meet."""
    w, h = 12, 13 if high else 14; base = SHUTTERS[coat]; rnd = random.Random(150 + len(coat)); im = Image.new('RGBA', (w, h))
    for y in range(h):
        up = (h - 1 - y) if not high else y   # rows from the foot below, from the head above
        for x in range(w):
            leaf = x % 6; k = rnd.randint(-2, 2)
            if leaf in (0, 5):
                k += 8 if leaf == 0 else -4
            elif up < 2:
                k += 5 if up == 1 else -2
            elif high and y >= h - 1:
                k += 4
            else:
                k += 10 if y % 3 == 0 else (-6 if y % 3 == 1 else -34)
            put(im, x, y, tone(base, k))
        put(im, 5, y, tone(base, -52))
    return im


panes = F.sheet('panes', 32)
for n, im in {'blind_low': blind(False), 'blind_high': blind(True), 'curtain_low': curtain(False), 'curtain_high': curtain(True)}.items():
    panes.put(n, im)
dim = F.sheet('dark', 32)
dim.put('low', dark(12, 14, 160)); dim.put('high', dark(12, 13, 161)); dim.put('square', dark(12, 12, 162)); dim.put('vent', flat(12, 12, '#17191b', 163, 1))
shut = F.sheet('shutters', 48)
for c in COATS:
    shut.put(f'low_{c}', louvers(c, False)); shut.put(f'high_{c}', louvers(c, True))


# ------------------------------------------------------------------------------------------------ the windows
def casing(c, high):
    """What every window has round it: the wall's thickness behind, a board down either side, and a sill below or a head above."""
    x, y = f'paint_x_{c}', f'paint_y_{c}'
    out = [b(0, 0, 6, 16, 16, 16, y, only=('south', 'east', 'west', 'up', 'down'), up=x, down=x),
           b(0, 0, 0, 2, 16, 6, y), b(14, 0, 0, 16, 16, 6, y)]
    if high:
        out += [b(2, 13, 0, 14, 16, 6, x), b(-1, 14, -1, 17, 16, 0, x), b(-1, 15, -2, 17, 16, -1, x)]
    else:
        out += [b(2, 0, 0, 14, 2, 6, x), b(-1, 0, -2, 17, 1.5, 0, x)]
    return out


def sash(c, high):
    """The frame the glass sits in, the upper one before the lower as they slide, and the bar down the middle."""
    x, y = f'paint_x_{c}', f'paint_y_{c}'
    if high:
        return [b(2, 0, 2, 3, 13, 4, y), b(13, 0, 2, 14, 13, 4, y), b(3, 0, 2, 13, 1, 4, x), b(3, 12, 2, 13, 13, 4, x), b(7.5, 1, 3, 8.5, 12, 4, y)]
    return [b(2, 2, 3.5, 3, 16, 5, y), b(13, 2, 3.5, 14, 16, 5, y), b(3, 2, 3.5, 13, 4, 5, x), b(3, 15, 3.5, 13, 16, 5, x), b(7.5, 4, 4, 8.5, 15, 5, y)]


def window(c, name, high, frame=True):
    y0, y1 = (0, 13) if high else (2, 16)
    return casing(c, high) + (sash(c, high) if frame else []) + [b(2, y0, 6, 14, y1, 7, sheet=name[0], only=('north',), north='@' + name[1])]


def boarded(c, high):
    boards = ((0, 1, 15, 5), (1, 7, 17, 11), (-1, 12, 15.5, 15.5)) if high else ((-1, 3, 16, 6.5), (0.5, 8, 17, 12), (0, 13, 16, 16))
    return window(c, ('dark', 'high' if high else 'low'), high) + [b(x0, y0, -1, x1, y1, 0, 'board') for x0, y0, x1, y1 in boards]


def square(c):
    x, y = f'paint_x_{c}', f'paint_y_{c}'
    return [b(0, 0, 6, 16, 16, 16, y, only=('south', 'east', 'west', 'up', 'down'), up=x, down=x), b(0, 0, 0, 2, 16, 6, y), b(14, 0, 0, 16, 16, 6, y),
            b(2, 14, 0, 14, 16, 6, x), b(2, 0, 0, 14, 2, 6, x), b(-1, 0, -2, 17, 1.5, 0, x), b(-1, 14.5, -1, 17, 16, 0, x),
            b(2, 2, 3, 3, 14, 5, y), b(13, 2, 3, 14, 14, 5, y), b(3, 2, 3, 13, 3, 5, x), b(3, 13, 3, 13, 14, 5, x),
            b(7.5, 3, 4, 8.5, 13, 5, y), b(3, 7.5, 4, 13, 8.5, 5, x), b(2, 2, 6, 14, 14, 7, sheet='dark', only=('north',), north='@square')]


def vent(c):
    x, y = f'paint_x_{c}', f'paint_y_{c}'
    return [b(0, 0, 6, 16, 16, 16, y, only=('south', 'east', 'west', 'up', 'down'), up=x, down=x), b(0, 0, 0, 2, 16, 6, y), b(14, 0, 0, 16, 16, 6, y),
            b(2, 14, 0, 14, 16, 6, x), b(2, 0, 0, 14, 2, 6, x), b(2, 2, 6, 14, 14, 7, sheet='dark', only=('north',), north='@vent')] + [
            [b(2, v, 1.5, 14, v + .7, 3.5, x), b(2, v + .7, 3.5, 14, v + 1.4, 5.5, x)] for v in (2.4, 5.3, 8.2, 11.1)]


# ------------------------------------------------------------------------------------------------ the big doors
def leaf(coat, seed=170):
    """One leaf of a big door, thirty-two by forty-eight: upright boards, a rail at foot, middle and head, a stile either side, and a brace between the rails."""
    rnd = random.Random(seed); base = COATS[coat] if coat != 'white' else '#b9b4a4'; w, h = 32, 48; im = Image.new('RGBA', (w, h))
    lift = [rnd.randint(-7, 6) for _ in range(8)]
    for x in range(w):
        y = 0
        while y < h:
            run, step = rnd.randint(4, 9), rnd.randint(-3, 3)
            for v in range(y, min(h, y + run)):
                put(im, x, v, tone(base, -10 + lift[x // 5 % 8] + step + rnd.randint(-1, 1) + (-34 if x % 5 == 4 else 0)))
            y += run

    def batten(cells, k=0):
        for x, y, edge in cells:
            if 0 <= x < w and 0 <= y < h:
                put(im, x, y, tone(base, 12 + k + (8 if edge < 0 else -22 if edge > 0 else 0) + rnd.randint(-2, 2)))
    for top in (1, 22, 43):   # the braces first, the rails and stiles over their ends
        if top == 43:
            break
        for x in range(3, 29):
            y = top + 20 - round((x - 3) * 17 / 25)
            batten([(x, y - 2, -1), (x, y - 1, 0), (x, y, 0), (x, y + 1, 1)])
    for top in (1, 22, 43):
        batten([(x, top + r, -1 if r == 0 else 1 if r == 3 else 0) for x in range(w) for r in range(4)], 2)
    for left in (0, 29):
        batten([(left + r, y, -1 if r == 0 else 1 if r == 2 else 0) for y in range(h) for r in range(3)], 2)
    for x, y in ((2, 3), (2, 24), (2, 45), (29, 3), (29, 24), (29, 45), (15, 3), (15, 24), (15, 45)):
        put(im, x, y, '#3a3633')
    for y in range(40, 48):   # what the weather has thrown up against its foot
        for x in range(w):
            if rnd.random() < (y - 39) * .06:
                p = im.getpixel((x, y)); put(im, x, y, mix('#%02x%02x%02x' % p[:3], '#4c4234', .5))
    return im


LEAVES = {}
for c in COATS:
    whole = leaf(c); s = F.sheet(f'leaf_{c}', 48)
    for col, name in enumerate('ab'):
        for row in range(3):
            s.put(f'{name}{row}', whole.crop((col * 16, (2 - row) * 16, col * 16 + 16, (2 - row) * 16 + 16)))


def leaf_cell(c, side, cell):
    """The right-hand leaf is the left one seen in a mirror."""
    return [b(0, 0, 0, 16, 16, 16, f'paint_y_{c}', sheet=f'leaf_{c}', north='@' + cell)], side == 'right'


MIRRORED = set()
for c in COATS:
    for name, fn in {'blind_low': lambda c=c: ('panes', window(c, ('panes', 'blind_low'), False)), 'blind_high': lambda c=c: ('panes', window(c, ('panes', 'blind_high'), True)),
                     'curtain_low': lambda c=c: ('panes', window(c, ('panes', 'curtain_low'), False)), 'curtain_high': lambda c=c: ('panes', window(c, ('panes', 'curtain_high'), True)),
                     'shut_low': lambda c=c: ('shutters', casing(c, False) + [b(2, 2, 2, 14, 16, 3, sheet='shutters', only=('north',), north=f'@low_{c}')]),
                     'shut_high': lambda c=c: ('shutters', casing(c, True) + [b(2, 0, 2, 14, 13, 3, sheet='shutters', only=('north',), north=f'@high_{c}')]),
                     'boarded_low': lambda c=c: ('dark', boarded(c, False)), 'boarded_high': lambda c=c: ('dark', boarded(c, True)),
                     'square': lambda c=c: ('dark', square(c)), 'vent': lambda c=c: ('dark', vent(c)),
                     'post': lambda c=c: [b(0, 0, 0, 16, 16, 16, f'paint_y_{c}', up=f'paint_x_{c}', down=f'paint_x_{c}')],
                     'beam': lambda c=c: [b(0, 0, 0, 16, 16, 16, f'paint_x_{c}')]}.items():
        F.piece(name, c)(fn)
    for side in ('left', 'right'):
        for col in 'ab':
            for row in range(3):
                F.piece(f'leaf_{side}_{col}{row}', c)(lambda c=c, side=side, cell=f'{col}{row}': (f'leaf_{c}', leaf_cell(c, side, cell)[0]))
                if side == 'right':
                    MIRRORED.add(f'leaf_{side}_{col}{row}_{c}')

_build = F.build


def build(name):
    m = _build(name)
    if name in MIRRORED:
        uv = m['elements'][0]['faces']['north']['uv']; uv[0], uv[2] = uv[2], uv[0]
    return m


F.build = build


# ------------------------------------------------------------------------------------------------ corrugated iron
def iron(rust, seed):
    """Corrugated sheet, a ridge every four pixels; an old one runs with rust from the nails down."""
    rnd = random.Random(seed); im = Image.new('RGBA', (16, 16)); base = '#8b9190'
    for x in range(16):
        k = (10, 2, -16, -4)[x % 4]
        for y in range(16):
            put(im, x, y, tone(base, k + rnd.randint(-2, 2)))
    for x in range(1, 16, 4):
        for y in (2, 13):
            put(im, x, y, tone(base, -40))
    for _ in range(rust):
        x, y, n = rnd.randrange(16), rnd.randrange(16), rnd.randint(2, 7)
        for d in range(n):
            c = im.getpixel((x, (y + d) % 16)); put(im, x, (y + d) % 16, mix('#%02x%02x%02x' % c[:3], '#7c4a2c', .75 - d * .08))
    return im


def around():
    pictures, data = {}, {}; home = 'block/house_front/'
    for n, (rust, seed) in {'iron': (3, 180), 'iron_rust': (22, 181)}.items():
        pictures[home + n] = iron(rust, seed)
        data[f'models/{home}{n}.json'] = {'parent': 'minecraft:block/cube_all', 'textures': {'all': NS + home + n}}
    for half in ('', '_top'):
        t = NS + home + 'iron'
        data[f'models/{home}iron_slab{half}.json'] = {'parent': 'minecraft:block/slab' + half, 'textures': {'bottom': t, 'top': t, 'side': t}}
    data['blockstates/front_iron.json'] = {'variants': {'': [{'model': NS + home + 'iron', 'weight': 3}, {'model': NS + home + 'iron_rust'}]}}
    data['blockstates/front_iron_slab.json'] = {'variants': {'type=bottom': {'model': NS + home + 'iron_slab'}, 'type=top': {'model': NS + home + 'iron_slab_top'}, 'type=double': {'model': NS + home + 'iron'}}}
    return pictures, data


def states(kinds, models):
    variants, shown = {}, set()
    for kind in kinds:
        for coat in COATS:
            name = f'{kind}_{coat}'
            if name in models:
                shown.add(kind)
                for facing, y in FACING_Y.items():
                    variants[f'coat={coat},facing={facing},kind={kind}'] = {'model': NS + F.home + name, **({'y': y} if y else {})}
    return variants, shown


if __name__ == '__main__':
    F.write(__doc__, "The fronts of the houses the House's doors stand in", states, around(), {'front_iron': 'Corrugated Iron', 'front_iron_slab': 'Corrugated Iron Slab'})

"""The walls, floors, papers and furniture of the oldest stories: the block vignette_interior.

0.4.843: every material has a drawing of its own. One function had drawn all the woods and cloths, a flat color with four dark lines and the same four
bright dashes, and enamel, iron, brass and water were one framed square. A wall, a floor or a paper is plain now, and what marks it (a crack, a knot, a stain,
the end of a board) lies on further looks that turn up here and there (docs/TILES_0_4_840.md). The furniture has fronts, handles, feet and contents.

Every model and the boxes a body meets are made from the same cuboids.

    python3 tools/draw_vignette_interiors.py            writes the pictures, the models, the block's states and VignetteInteriorGeometry.java
    python3 tools/draw_vignette_interiors.py --check    fails if one of them is not what this draws
"""
from pathlib import Path
import argparse
import io
import json
import random
import re

import flicker
import looks
import tile_marks
from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
A = ROOT / 'src/main/resources/assets/the_oldest_house'
P = 'the_oldest_house:block/interiors/'
PAINT = {}


# ---------------------------------------------------------------- drawing

def rgb(c):
    return tuple(int(c[i:i + 2], 16) for i in (1, 3, 5)) if isinstance(c, str) else tuple(c[:3])


def tone(c, k=0):
    """A color k steps lighter or darker, its three channels together: lighter is a little warmer, darker a little cooler."""
    return tuple(max(0, min(255, round(v + k * much))) for v, much in zip(rgb(c), (1, .95, .86))) + (255,)


def sheet(c):
    return Image.new('RGBA', (16, 16), tone(c))


def dot(im, x, y, c):
    im.putpixel((x % 16, y % 16), tone(c))


def shift(im, x, y, k):
    im.putpixel((x % 16, y % 16), tone(im.getpixel((x % 16, y % 16)), k))


def fill(im, x0, y0, x1, y1, c):
    """A rectangle, first and last pixel counted; a number shifts what is there."""
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            shift(im, x, y, c) if isinstance(c, int) else dot(im, x, y, c)


def plot(im, at, rows, colors):
    """A small drawing laid on the tile, sign by sign, going on across the tile's edge on the other side; a sign that has no color leaves what is there."""
    for j, row in enumerate(rows):
        for i, sign in enumerate(row):
            if sign in colors:
                c = colors[sign]
                shift(im, at[0] + i, at[1] + j, c) if isinstance(c, int) else dot(im, at[0] + i, at[1] + j, c)
    return im


def rim(im, x0, y0, x1, y1, lit=8, dark=-12):
    """The edge of something that stands out: light from above and left, dark below and right. With the two changed about, of something let in."""
    for x in range(x0, x1 + 1):
        shift(im, x, y0, lit); shift(im, x, y1, dark)
    for y in range(y0 + 1, y1):
        shift(im, x0, y, lit); shift(im, x1, y, dark)
    return im


def flecks(im, seed, many, apart, tones):
    for i, (x, y) in enumerate(tile_marks.strewn(random.Random(seed), many, apart)):
        shift(im, x, y, tones[i % len(tones)])
    return im


def strokes(im, seed, many, apart, tones, long=(2, 5), upright=False):
    """Faint strokes of a brush or a trowel, evenly over the tile."""
    rnd = random.Random(seed)
    for i, (x, y) in enumerate(tile_marks.strewn(rnd, many, apart)):
        for a in range(rnd.randint(*long)):
            shift(im, *((x, y + a) if upright else (x + a, y)), tones[i % len(tones)])
    return im


def boards(mid, seam, widths, seed, upright=False, runs=(), long=(3, 7), step=4, ends={}, knots={}, nail=-18):
    """Boards that run on from block to block. `widths` gives each its width, seam included, and its own step of tone, the same in every look; its first row is
    a step lighter. The grain is short runs along them, a step or two lighter or darker, clear of the tile's edges, no two in one row. `ends` and `knots` say on
    which board and how far along it one lies: those are for further looks."""
    rnd = random.Random(seed); im = Image.new('RGBA', (16, 16)); at, lanes, first = 0, [], []
    spot = (lambda a, b: (b, a)) if upright else (lambda a, b: (a, b))
    for wide, k in widths:
        first.append(at)
        for a in range(16):
            for row in range(wide):
                dot(im, *spot(a, at + row), tone(seam) if row == wide - 1 else tone(mid, (k + (row == 0)) * step))
        lanes += [at + row for row in range(wide - 1)]
        at += wide
    assert at == 16, widths
    rnd.shuffle(lanes)
    for lane, k in zip(lanes, runs):
        n = rnd.randint(*long); a = rnd.randint(1, 15 - n)
        for q in range(a, a + n):
            shift(im, *spot(q, lane), k * step)
    for n, a in ends.items():
        # A joint across the board, the next board's end lit beside it, and one nail.
        wide, k = widths[n]
        for row in range(wide - 1):
            dot(im, *spot(a, first[n] + row), tone(seam, 4)); dot(im, *spot(a + 1, first[n] + row), tone(mid, (k + 1) * step))
        if nail:
            shift(im, *spot(a + (3 if a < 8 else -2), first[n] + (wide - 1) // 2), nail)
    for n, a in knots.items():
        wide, k = widths[n]; m = first[n] + (wide - 1) // 2
        for q in range(-2, 4):
            dot(im, *spot(a + q, m), tone(mid, (k - 2) * step))
        for q in (-1, 0, 1):
            dot(im, *spot(a + q, m - 1), tone(mid, (k - 2) * step)); dot(im, *spot(a + q + 1, m + 1), tone(mid, (k - 2) * step))
        dot(im, *spot(a, m), tone(seam, 2)); dot(im, *spot(a + 1, m), tone(seam, 9))
    return im


def timber(mid, seed, runs, long, step, upright=False):
    """Furniture wood: no joints, a quiet grain in short runs evenly over the rows, so that a leg two pixels wide has some of it too."""
    rnd = random.Random(seed); im = sheet(mid); lanes = [i * 2 + rnd.randrange(2) for i in range(8)]; rnd.shuffle(lanes)
    for lane, k in zip(lanes, runs):
        n = rnd.randint(*long); a = rnd.randint(0, 16 - n)
        for q in range(a, a + n):
            shift(im, *((lane, q) if upright else (q, lane)), k * step)
    return im


def weave(mid, seed, k=3, slubs=6, slub=4):
    """Plain cloth: threads over and under by turns, here and there one a little thicker."""
    rnd = random.Random(seed); im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            dot(im, x, y, tone(mid, k if (x + y) % 2 else -k))
    for i, (x, y) in enumerate(tile_marks.strewn(rnd, slubs, 4)):
        for a in range(rnd.randint(2, 4)):
            shift(im, *((x + a, y) if i % 2 else (x, y + a)), slub if i % 3 else -slub)
    return im


def stripes(ground, plan, tones):
    """Paper in stripes: `plan` has a sign for each pixel column of half a block."""
    im = sheet(ground)
    for x in range(16):
        if plan[x % len(plan)] in tones:
            fill(im, x, 0, x, 15, tones[plan[x % len(plan)]])
    return im


# ---------------------------------------------------------------- walls: plaster

def sickroom_plaster(look):
    """Old lime plaster, the trowel's strokes barely there; on further looks a crack, or a place where the skim has come away."""
    im = strokes(sheet('#7f735b'), 11 + (look == 1), 13, 3, (4, -4))
    if look == 2:
        return looks.crack(im, (5, 2), (0, 1), 11, 8421, -20)
    if look == 3:
        return looks.crack(im, (12, 4), (-1, 1), 8, 8427, -18)
    if look == 4:
        plot(im, (4, 6), ('..aaa...', '.abbbba.', 'abbbbbba', '.abbbbc.', '..cccc..'), {'a': -20, 'b': -9, 'c': 9})
    return im


def workshop_plaster(look):
    """Whitewash over plaster, the brush drawn down it; on further looks a hairline or a patch of newer wash."""
    im = strokes(sheet('#cac5aa'), 21 + (look == 1), 13, 3, (4, -4), upright=True)
    if look == 2:
        return looks.crack(im, (9, 1), (0, 1), 10, 8431, -22)
    if look == 3:
        return looks.crack(im, (3, 9), (1, 0), 9, 8437, -18)
    if look == 4:
        fill(im, 5, 5, 11, 10, 6); fill(im, 6, 4, 10, 4, 6); fill(im, 6, 11, 9, 11, 6)
    return im


# ---------------------------------------------------------------- walls: papers, which are meant to repeat

STAR = ('..h..',
        '..i..',
        'hiiii',
        '.iii.',
        '.i.i.')
ROSE = ('..aab..',
        '.abdba.',
        '.bdcdb.',
        '.abdb..',
        'g.bb.g.',
        'gg..gg.',
        '.gggg..',
        '...g...')
SPRIG = ('...a...',
         '..aba..',
         '...g...',
         '.a.g.a.',
         'aba.gba',
         '..g.g..',
         '...gg..',
         '...g...')
DAMASK = ('...l...',
          '..lml..',
          '..lml..',
          '.l.m.l.',
          'lm.m.ml',
          'lmm.mml',
          '.lmmml.',
          '..lml..',
          '.l.m.l.',
          'l..m..l',
          'l.lml.l',
          '.l...l.')


def printed(ground, motif, at, colors, mirrored=True):
    """A motif printed twice to a block, the second half a block across and half a block down from the first."""
    im = plot(sheet(ground), at, motif, colors)
    return plot(im, (at[0] + 8, at[1] + 8), [row[::-1] for row in motif] if mirrored else motif, colors)


def clap_stars():
    """A child's paper: gold stars, and between them stars in the paper's own color."""
    im = printed('#a2b7af', STAR, (2, 2), {'h': '#e0d8ac', 'i': '#d3c99c'}, False)
    return plot(plot(im, (10, 2), STAR, {'h': 9, 'i': 7}), (2, 10), STAR, {'h': 9, 'i': 7})


def usher_linen():
    """Wall linen, its stripe woven into it."""
    im = weave('#636359', 5, 1, 0)
    for x, k in ((2, -9), (3, -9), (5, -5)):
        fill(im, x, 0, x, 15, k); fill(im, x + 8, 0, x + 8, 15, k)
    return im


# ---------------------------------------------------------------- walls: wainscot and stone

def matchboard(mid, groove, widths, bead, shade, runs=(), seed=0):
    """Upright boards with a bead run down each joint: a dark groove, the bead lit beside it."""
    im = Image.new('RGBA', (16, 16)); at = 0; rnd = random.Random(seed); lanes = []
    for wide, k in widths:
        for a in range(wide):
            fill(im, at + a, 0, at + a, 15, tone(groove) if a == 0 else tone(mid, k + (bead if a == 1 else shade if a in (2, wide - 1) else 0)))
        lanes += range(at + 3, at + wide - 1); at += wide
    rnd.shuffle(lanes)
    for lane, k in zip(lanes, runs):
        n = rnd.randint(4, 8); a = rnd.randint(3, 12 - n)
        fill(im, lane, a, lane, a + n, k)
    return im


def wainscot(im, mid):
    """The moldings of a wainscot one block high: a cap along the top and its shadow on the boards, a skirting along the floor."""
    for y, k in ((0, 11), (1, 0), (2, -14), (12, -14), (13, 11), (14, 0), (15, -4)):
        fill(im, 0, y, 15, y, tone(mid, k))
    return im


def vault_stone(look):
    """Cut stone in two courses to a block, each stone as long as the block; on further looks a chipped edge, a crack, moss in a joint."""
    im = Image.new('RGBA', (16, 16)); rnd = random.Random(12)
    for row, (off, k) in enumerate(((0, 2), (8, -3))):
        for x in range(16):
            for a in range(8):
                r = (x - off) % 16
                dot(im, x, row * 8 + a, tone('#3a443d') if a == 7 or r == 15 else tone('#555b52', k + (7 if a == 0 or r == 0 else -5 if a == 6 or r == 14 else 0)))
    for i, (x, y) in enumerate(tile_marks.strewn(rnd, 12, 3.4)):
        if y % 8 not in (0, 6, 7) and (x - 8 * (y // 8)) % 16 not in (0, 14, 15):
            shift(im, x, y, (-4, 4)[i % 2])
    if look == 1:
        return looks.crack(im, (6, 2), (0, 1), 4, 8441, -18)
    if look == 2:
        plot(im, (10, 5), ('.ab', 'abb'), {'a': -8, 'b': '#414b43'})
    if look == 3:
        plot(im, (2, 6), ('..m..m', 'mnmmnmmn', '.m.nm'), {'m': '#4d5f49', 'n': '#5c6f52'})
    return im


# ---------------------------------------------------------------- floors
# Where a board ends or has a knot, by look: the first two looks are plain, two drawings of the grain.

def sickroom_boards(look):
    more = {2: dict(ends={0: 4}), 3: dict(ends={1: 11}), 4: dict(ends={2: 7}), 5: dict(ends={0: 12, 2: 3}), 6: dict(knots={1: 6})}.get(look, {})
    return boards('#624e37', '#3f3429', [(5, 0), (5, -1), (6, 1)], 30 + look, runs=(-2, 1, -1, -2, 1), long=(4, 8), **more)


def hill_floor(look):
    more = {2: dict(ends={0: 9}), 3: dict(ends={1: 4}), 4: dict(ends={2: 12}), 5: dict(ends={1: 13, 0: 5}), 6: dict(knots={0: 8})}.get(look, {})
    return boards('#534536', '#332d26', [(6, 1), (5, -1), (5, 0)], 40 + look, runs=(-2, 1, -1, 1, -2), long=(4, 9), **more)


def clap_boards(look):
    more = {2: dict(ends={0: 5}), 3: dict(ends={2: 10}), 4: dict(ends={1: 13}), 5: dict(ends={3: 6})}.get(look, {})
    return boards('#ad966e', '#8c7756', [(4, 0), (4, -1), (4, 1), (4, 0)], 50 + look, runs=(-1, 1, -2), long=(4, 8), nail=0, **more)


def watchroom_boards(look):
    more = {2: dict(ends={1: 4}), 3: dict(ends={3: 11}), 4: dict(ends={0: 8}), 5: dict(ends={2: 13})}.get(look, {})
    return boards('#af8d63', '#896d4b', [(4, 1), (4, 0), (4, -1), (4, 0)], 60 + look, runs=(-2, 1, -1, 1), long=(4, 9), nail=0, **more)


def crimson_walnut(look):
    more = {2: dict(ends={0: 10}), 3: dict(ends={1: 5})}.get(look, {})
    return boards('#49342b', '#2c2320', [(8, 0), (8, -1)], 70 + look, runs=(-2, -1, 2, -2, 1, 2, -2, -1), long=(5, 11), nail=0, **more)


def usher_boards(look):
    more = {2: dict(ends={1: 6}), 3: dict(ends={0: 11}), 4: dict(ends={2: 4})}.get(look, {})
    im = boards('#4e5043', '#333930', [(5, 0), (6, -1), (5, 1)], 80 + look, runs=(-2, 1, -2, -1), long=(4, 8), **more)
    # Damp that has come up through them.
    return looks.spot(im, (8, 8), 5, 8451, -12) if look == 5 else looks.spot(im, (6, 6), 4, 8457, -10) if look == 6 else im


def holiday_pine(look):
    """Knotty pine, tongue and groove, upright; the knots only on further looks. It is the inner face of the cabin at the world's end too."""
    more = {2: dict(knots={0: 5}), 3: dict(knots={2: 10}), 4: dict(knots={1: 3}), 5: dict(knots={2: 4, 0: 12})}.get(look, {})
    return boards('#9f8255', '#7c6541', [(5, 0), (5, -1), (6, 1)], 100 + look, upright=True, runs=(-2, 1, -2, 1, -1), long=(5, 10), **more)


def holiday_tile(look):
    """Glazed tiles, four to a block, in pale grout; on further looks a hairline or a chipped corner."""
    im = sheet('#cdd2bb')
    for cx in (1, 9):
        for cy in (1, 9):
            for y in range(7):
                for x in range(7):
                    dot(im, cx + x, cy + y, tone('#8faaa5', 6 if 0 in (x, y) else -6 if 6 in (x, y) else 0))
    if look == 1:
        plot(im, (10, 2), ('...a', '..b.', '..b.', '.b..', 'a...'), {'a': -9, 'b': -20})
    if look == 2:
        plot(im, (6, 13), ('.a', 'ab'), {'a': -14, 'b': '#a9ab97'})
    return im


def trailer_vinyl(look):
    """Vinyl in squares, two colors by turns; on further looks a scuff and a worn place."""
    im = sheet('#b8b39a'); fill(im, 0, 0, 7, 7, '#86958c'); fill(im, 8, 8, 15, 15, '#86958c')
    flecks(im, 5, 20, 3, (-3, 3))
    if look == 1:
        plot(im, (9, 3), ('a...', '.bb.', '...a'), {'a': -9, 'b': -17})
    if look == 2:
        plot(im, (2, 10), ('.aaa.', 'abbba', '.aaa.'), {'a': 6, 'b': 10})
    return im


def karen_cork():
    """Cork: grains of three tones. It has no way it runs, so its one picture is laid in all four turns."""
    return flecks(flecks(sheet('#9c7a58'), 3, 26, 2.2, (-9, -9, 7)), 4, 22, 2.2, (-5, 5))


def many(name, draw, *weights):
    """A surface with more than one look: draws each, and tells how often each is laid."""
    for n in range(len(weights)):
        PAINT[f'{name}_{n}' if n else name] = draw(n)
    LOOKS[name] = [(f'{name}_{n}' if n else name, w) for n, w in enumerate(weights)]


LOOKS = {}
many('sickroom_plaster', sickroom_plaster, 10, 10, 1, 1, 1)
many('workshop_plaster', workshop_plaster, 11, 11, 1, 1, 1)
many('sickroom_boards', sickroom_boards, 3, 3, 1, 1, 1, 1, 1)
many('hill_floor', hill_floor, 3, 3, 1, 1, 1, 1, 1)
many('clap_boards', clap_boards, 3, 3, 1, 1, 1, 1)
many('watchroom_boards', watchroom_boards, 3, 3, 1, 1, 1, 1)
many('crimson_walnut', crimson_walnut, 3, 3, 1, 1)
many('usher_boards', usher_boards, 3, 3, 1, 1, 1, 1, 1)
many('holiday_pine', holiday_pine, 4, 4, 1, 1, 1, 1)
many('holiday_tile', holiday_tile, 14, 1, 1)
many('trailer_vinyl', trailer_vinyl, 10, 1, 1)
many('vault_stone', vault_stone, 8, 1, 1, 1)
many('karen_cork', lambda n: karen_cork(), 1)
LOOKS['model_plan'] = [('model_plan', 1), ('model_plan_1', 1)]
LOOKS['karen_noticeboard'] = [('karen_board', 1), ('karen_board_1', 1)]
LOOKS['bench_end'] = LOOKS['bench_corner'] = [('bench_top', 2), ('bench_top_1', 1)]
PAINT['clap_stars'] = clap_stars()
PAINT['hill_roses'] = printed('#c5b9a5', ROSE, (1, 0), {'a': '#baa5a0', 'b': '#ab9090', 'c': '#8d7379', 'd': '#9a7f83', 'g': '#969c82'})
PAINT['watchroom_flowers'] = printed('#c6cab9', SPRIG, (1, 0), {'a': '#97a4b0', 'b': '#7f8da2', 'g': '#9fa992'})
PAINT['crimson_silk'] = printed('#743a3e', DAMASK, (1, 1), {'l': '#8c4a4c', 'm': '#804145'})
PAINT['trailer_paper'] = stripes('#c0b299', '..sss.h.', {'s': '#b5a78e', 'h': '#9e9077'})
PAINT['confession_paper'] = stripes('#837354', '.h.bbb.h', {'b': '#8c7b59', 'h': '#9e885e'})
PAINT['karen_paper'] = stripes('#aca7b5', 'pp.h..h.', {'p': '#c8bfc0', 'h': '#bab3ba'})
PAINT['usher_linen'] = usher_linen()
PAINT['hill_dado'] = wainscot(matchboard('#657876', '#4e605f', [(5, 0), (5, 0), (6, 0)], 11, -4), '#657876')
PAINT['confession_oak'] = wainscot(matchboard('#4b3d31', '#302923', [(8, 0), (8, -4)], 11, -4, (-4, 4, -4, 4, -4, -4), 90), '#4b3d31')


# ---------------------------------------------------------------- furniture: the woods
# Each wood lies along (its own name), stands up (_upright, for legs, stiles and sides) and has a darker inside (_inside) and the edge of a board two pixels
# thick (_edge). The three that are walls or floors as well have a plain furniture wood under the name with _plain.
GRAIN = {'bench': ('#94734c', 201, (1, -1, 1, -2, 1, -1, -1, 1), (5, 11), 4), 'oak': ('#785b3a', 202, (-2, 1, -1, -2, 1, -1, 2, -2), (4, 9), 4),
         'darkwood': ('#453429', 203, (-2, 1, -1, 2, -2, -1, 1, -1), (4, 9), 4), 'whitewood': ('#acaf98', 204, (-1, 1, -2, 1, -1, 1, -1, -2), (5, 11), 3),
         'bluewood': ('#5e7780', 205, (-1, 1, -2, 1, -1, 1, -1, 1), (5, 11), 3), 'nursery_paint': ('#bfb99a', 206, (-1, 1, -1, 1, -1, 1, -1, 1), (5, 11), 3),
         'crimson_walnut_plain': ('#49342b', 207, (-2, -1, 2, -2, 1, 2, -2, -1), (5, 11), 4),
         'confession_oak_plain': ('#4a3c31', 208, (-2, 1, -1, -2, 1, -1, 2, -2), (4, 9), 4), 'holiday_pine_plain': ('#9f8255', 209, (-2, 1, -1, 1, -2, 1, -1, 1), (5, 10), 4),
         'cabin_planks_plain': ('#74512f', 210, (-2, 1, -1, 1, -2, -1, 2, -1), (4, 9), 4)}
for name, (mid, seed, runs, long, step) in GRAIN.items():
    PAINT[name] = timber(mid, seed, runs, long, step)
    PAINT[name + '_upright'] = up = timber(mid, seed, runs, long, step, True)
    PAINT[name + '_inside'] = inside = up.copy(); fill(inside, 0, 0, 15, 15, -14)
    PAINT[name + '_edge'] = edge = PAINT[name].copy(); fill(edge, 0, 0, 15, 0, 9); fill(edge, 0, 1, 15, 1, -5)
PAINT['cabin_planks'] = boards('#775432', '#573d25', [(8, 0), (8, -1)], 207, runs=(-2, 1, -1, 1, -2, -1, 2, -1), long=(4, 9))


def bark():
    """Bark: ridges that run up a log, broken here and there, a dark furrow between them."""
    im = sheet('#59452f'); rnd = random.Random(221); at = 0
    for wide in (3, 2, 3, 3, 2, 3):
        off = rnd.randrange(16)
        for y in range(16):
            gap = (y + off) % 16 in (0, 8)
            for a in range(wide):
                k = -17 if a == wide - 1 else 8 if a == 0 else 0
                dot(im, at + a, y, tone('#59452f', k - (10 if gap and a < wide - 1 else 0)))
        at += wide
    return im


def log_end():
    """The cut end of a log: the bark round it, pale sapwood, the rings of its years, and one split the drying has made."""
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            r = max(abs(x - 7.5), abs(y - 7.5)) * .45 + ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** .5 * .55
            k = '#5b442f' if r > 7.1 else '#ab8a58' if r > 6 else '#8f6f45' if r > 5.2 else '#a5834f' if r > 3.9 else '#8f6f45' if r > 3.1 else '#a07e4b' if r > 1.6 else '#86663f'
            dot(im, x, y, k)
    return plot(im, (8, 3), ('...a', '..a.', '..a.', '.a..'), {'a': '#7a5a38'})


PAINT['cabin_bark'] = bark()
PAINT['log_end'] = log_end()


# ---------------------------------------------------------------- furniture: cloth, metal, glass and clay
PAINT['linen'] = weave('#c1b79c', 301, 3)
PAINT['nursery_linen'] = weave('#c1b898', 302, 2, 4)
PAINT['camp_canvas'] = weave('#706f58', 303, 4, 8, 5)
PAINT['iron'] = strokes(sheet('#535e59'), 310, 9, 4, (-4, 4))
PAINT['brass'] = strokes(sheet('#a08349'), 311, 9, 4, (6, -5))
PAINT['enamel'] = strokes(sheet('#cac8b2'), 312, 7, 4.4, (3, -3))
PAINT['blue_enamel'] = strokes(sheet('#688f96'), 313, 7, 4.4, (4, -4))
PAINT['ink'] = strokes(sheet('#2d322f'), 314, 7, 4.4, (5, -4))
for name, c in (('glass_brown', '#6d4c2e'), ('glass_blue', '#466c84'), ('paint_red', '#944f49'), ('paint_yellow', '#c0a05a'), ('paint_green', '#6d7f5a'), ('plush', '#94714c'),
                ('rubber', '#30322f'), ('card', '#d3c8aa')):
    PAINT[name] = strokes(sheet(c), 315 + len(name), 7, 4.4, (4, -4))


def water():
    """Water in a bowl: long low ripples, each with its shadow under it."""
    im = sheet('#5f9197')
    for i, (x, y) in enumerate(((2, 3), (9, 5), (4, 8), (10, 10), (3, 12))):
        for q in range(4):
            shift(im, x + q, y, 20 if i % 2 else 12); shift(im, x + q + 2, y + 1, -8)
    return im


def shade(lit):
    """The cloth of a lampshade, in narrow folds; with the bulb on behind it, brightest at the bulb's own height."""
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            dot(im, x, y, tone('#ceac6c' if lit else '#c0b69b', (4 if x % 2 else -4) + ({5: 3, 6: 9, 7: 14, 8: 11, 9: 5}.get(y, 0) if lit else 0)))
    return im


def cutting_mat():
    im = sheet('#4e6b61')
    for y in range(16):
        for x in range(16):
            if x % 4 == 0 or y % 4 == 0:
                dot(im, x, y, '#5b7869' if x % 8 and y % 8 else '#6a8771')
    return im


def writing(im, lines, ink='#8d8875'):
    """Lines of handwriting too small to read: runs of ink with the gaps between words. `lines` has for each its row and where its words begin and end."""
    for y, words in lines:
        for a, b in words:
            for x in range(a, b + 1):
                dot(im, x, y, tone(ink, 9 if (x * 3 + y) % 4 == 0 else 0))
    return im


PAINT['water'] = water()
PAINT['amber'] = shade(True)
PAINT['lampshade'] = shade(False)
PAINT['cutting_mat'] = cutting_mat()
PAINT['paper'] = writing(sheet('#d6ccb1'), ((2, ((2, 5), (7, 9), (11, 13))), (4, ((2, 3), (5, 9), (11, 14))), (6, ((2, 6), (8, 12))), (9, ((4, 7), (9, 13))),
                                            (11, ((2, 4), (6, 7), (9, 13))), (13, ((2, 7), (9, 10)))))


def keys():
    """Piano keys as they lie: the white ones two pixels wide with the line of the joint between them, the black ones over the joints, by twos and threes."""
    im = sheet('#ddd5bb')
    for x in range(1, 16, 2):
        fill(im, x, 0, x, 15, '#a9a38d')
    for x in (1, 3, 7, 9, 11, 15):
        fill(im, x, 0, x, 8, '#30352f'); dot(im, x, 8, '#454b43')
    return im


def photo():
    """A small gray photograph with a white border: a house with a tree beside it."""
    return plot(sheet('#cdbf9f'), (2, 2), ('aaaaaaaaaaaa', 'aaaaaaaacca.', 'aabbbbaacccc', 'abbbbbbacccc', 'aaeeeeaaacca', 'aaeheeaaaaca', 'aaeehegggggf', 'ffeehefffffg', 'gggfffggggff',
                                           'ggggfffggggg', 'gggggffffggg'), {'a': '#aaa08d', '.': '#aaa08d', 'b': '#4b4843', 'c': '#5d5c52', 'e': '#8b8475', 'h': '#3f3f3d', 'f': '#7c7566', 'g': '#645f54'})


def spools():
    """Reels of film in their round cans: the rim, the groove inside it, the hub."""
    im = sheet('#6d6652')
    for at in ((0, 0), (8, 0), (0, 8), (8, 8)):
        plot(im, at, ('.hhhhm.', 'hddddmm', 'hdmmmhm', 'hdmckhm', 'hdmkkhm', 'mmhhhhs', '.mmmss.'), {'h': '#717b75', 'm': '#5d6761', 's': '#485049', 'd': '#464e49', 'c': '#b5b19b', 'k': '#33312b'})
    return im


def thread():
    """Thread wound on a spool, layer beside layer."""
    im = sheet('#b1aa93')
    for y in range(16):
        fill(im, 0, y, 15, y, (9, 0, -18, 0)[y % 4])
    return im


def pot_clay():
    im = sheet('#7b563e')
    for y, k in ((1, 5), (4, -5), (7, 4), (10, -5), (13, 4)):
        fill(im, 0, y, 15, y, k)
    return im


PAINT['keys'] = keys(); PAINT['photo'] = photo(); PAINT['spools'] = spools(); PAINT['thread'] = thread(); PAINT['pot_clay'] = pot_clay()
PAINT['bin_steel'] = strokes(sheet('#586446'), 331, 10, 3.6, (5, -5), upright=True)
PAINT['bin_lid'] = flecks(sheet('#373f35'), 332, 14, 3, (4, -4))


# ---------------------------------------------------------------- pictures for one side of one piece
# A front is drawn where it stands on the block, as somebody in front of it sees it: the first pixel column is the block's right-hand side in the model (x 16).

def upright(wood):
    return PAINT[wood + '_upright'].copy()


def panel(im, x0, y0, x1, y1, deep=-15, lit=8, field=3):
    """A panel let into a door or a side: its upper and left edges in shadow, its field a little lighter."""
    rim(im, x0, y0, x1, y1, deep, lit)
    if x1 - x0 > 1 and y1 - y0 > 1:
        fill(im, x0 + 1, y0 + 1, x1 - 1, y1 - 1, field)
    return im


def door(wood, leaves=((1, 14),), top=2, foot=13, stile=2, deep=-15, lit=8):
    """Framed doors, each a leaf from one pixel column to another, with a panel let in."""
    im = upright(wood)
    for a, b in leaves:
        rim(im, a, top, b, foot, lit, -13); panel(im, a + stile, top + 2, b - stile, foot - 2, deep, lit)
    return im


def drawers(wood, rows, columns=((1, 14),), lit=8, dark=-14):
    """Drawer fronts, each with its lit upper edge and the shadow of the gap under it."""
    im = PAINT[wood].copy()
    for top, foot in rows:
        for a, b in columns:
            rim(im, a, top, b, foot, lit, dark)
    return im


TWO = ((1, 7), (8, 14))


def front_medicine():
    """A glazed door in four panes, bottles to be guessed at behind it."""
    im = rim(upright('darkwood'), 1, 2, 14, 13, 9, -12)
    for x in (3, 9):
        for y, foot in ((4, 7), (9, 11)):
            fill(im, x, y, x + 3, foot, '#36413d'); fill(im, x, y, x + 3, y, '#232b29')
    plot(im, (3, 5), ('.a....b.cc', 'aa...bb.cc', 'aa...bb.cc'), {'a': '#5a4430', 'b': '#47616c', 'c': '#7d7f6f'})
    plot(im, (3, 10), ('dddd..aa.b', 'dddd..aa.b'), {'d': '#8c8a78', 'a': '#5a4430', 'b': '#47616c'})
    for x, y in ((6, 5), (5, 6), (12, 5), (11, 6), (6, 9), (12, 9)):
        shift(im, x, y, 22)
    return im


def front_toy():
    im = rim(upright('bluewood'), 1, 2, 14, 13, 9, -13)
    for x0, y0, x1, y1 in ((3, 4, 12, 4), (3, 11, 12, 11), (3, 5, 3, 10), (12, 5, 12, 10)):
        fill(im, x0, y0, x1, y1, '#b9b48f')
    # A little boat under sail.
    return plot(im, (4, 5), ('...h....', '...hi...', '...hii..', '...h....', '.rrrrrr.', '..rrrr..'), {'h': '#e0d8ac', 'i': '#cfc496', 'r': '#a7605a'})


def front_usher():
    """Two leaves, each panel pointed at the top like a window in a chapel."""
    im = upright('darkwood')
    for a, b in TWO:
        rim(im, a, 2, b, 13, 8, -12)
        panel(im, a + 2, 5, b - 2, 11, -14, 9); fill(im, a + 3, 4, b - 3, 4, -14)
    return im


def front_trailer():
    """A flat door with one line cut into it, as they came in the nineteen-seventies."""
    im = rim(upright('oak'), 1, 2, 14, 13, 8, -13)
    for x0, y0, x1, y1 in ((3, 4, 12, 4), (3, 11, 12, 11), (3, 5, 3, 10), (12, 5, 12, 10)):
        fill(im, x0, y0, x1, y1, -13)
    return im


def ledged(im, a, b, top, foot):
    """Two battens across a door of boards, each with its shadow and a nail at either end."""
    for y in (top + 2, foot - 3):
        fill(im, a, y, b, y, tone('#9f8255', 12)); fill(im, a, y + 1, b, y + 1, tone('#9f8255', 2)); fill(im, a, y + 2, b, y + 2, -17)
        for x in (a + 1, b - 1):
            dot(im, x, y + 1, '#6b573b')
    return im


def front_larder():
    return ledged(rim(PAINT['holiday_pine'].copy(), 1, 2, 14, 13, 9, -15), 2, 13, 2, 13)


def front_files():
    """Two deep drawers, a card in a brass holder on each."""
    im = drawers('confession_oak_plain', ((2, 7), (8, 13)), lit=10)
    for y in (3, 9):
        fill(im, 5, y, 10, y + 2, '#8a713f'); fill(im, 6, y + 1, 9, y + 1, '#cfc5a7')
    return im


def front_slides():
    """Four shallow drawers for slides, a card at the left of each."""
    im = drawers('bluewood', ((2, 4), (5, 7), (8, 10), (11, 13)), lit=9)
    for y in (3, 6, 9, 12):
        fill(im, 3, y, 6, y, '#cbc4aa')
    return im


def front_sink(wood):
    """The cupboard under a sink: a rail, and two paneled leaves under it."""
    im = upright(wood); fill(im, 0, 4, 15, 4, -14)
    for a, b in ((1, 7), (8, 14)):
        rim(im, a, 5, b, 13, 8, -13); panel(im, a + 2, 7, b - 2, 11, -12, 7)
    return im


def front_washstand():
    im = PAINT['darkwood'].copy(); fill(im, 0, 4, 15, 4, -9)
    return rim(im, 3, 5, 12, 7, 9, -12)


def front_sideboard():
    im = upright('darkwood')
    for a, b in ((1, 7), (8, 14)):
        rim(im, a, 2, b, 12, 9, -12)
        for y in range(4, 11):
            for x in range(a + 2, b - 1):
                dot(im, x, y, PAINT['oak_upright'].getpixel((x, y)))
        rim(im, a + 2, 4, b - 2, 10, -17, 8)
    return im


def front_drawer(wood, a, b, top, foot):
    return rim(PAINT[wood].copy(), a, top, b, foot, 9, -13)


PAINT['front_medicine'] = front_medicine()
PAINT['front_toy'] = front_toy()
PAINT['front_linen'] = door('nursery_paint', TWO, lit=9)
PAINT['front_usher'] = front_usher()
PAINT['front_trailer'] = front_trailer()
PAINT['front_larder'] = front_larder()
PAINT['front_watchroom'] = door('whitewood', lit=9)
PAINT['front_models'] = drawers('bench', ((2, 5), (6, 9), (10, 13)), TWO, 10)
PAINT['front_files'] = front_files()
PAINT['front_reels'] = drawers('whitewood', ((2, 5), (6, 9), (10, 13)), lit=9)
PAINT['front_slides'] = front_slides()
for name, pulls in (('front_models', ((4, 7, 4, '#c09f5c'),)), ('front_reels', ((6, 7, 9, '#7c8883'),)), ('front_slides', ((10, 9, 11, '#c09f5c'),))):
    PAINT[name + '_pulled'] = im = PAINT[name].copy()
    for x0, y, x1, c in pulls:
        fill(im, x0, y, x1, y, c); fill(im, x0, y + 1, x1, y + 1, -16)
PAINT['front_trailer_sink'] = front_sink('whitewood')
PAINT['front_holiday_sink'] = front_sink('holiday_pine_plain')
PAINT['front_washstand'] = front_washstand()
PAINT['front_sideboard'] = front_sideboard()
PAINT['front_cylinders'] = front_drawer('crimson_walnut_plain', 3, 12, 2, 4)
PAINT['front_desk'] = front_drawer('confession_oak_plain', 3, 12, 2, 4)


# ---------------------------------------------------------------- what stands in the cupboards, and other small things
def layers(c, k, period=2):
    """Things laid one on another, folded linen or plates: the edge of each lit, the gap under it dark."""
    im = sheet(c)
    for y in range(15, -1, -1):
        fill(im, 0, y, 15, y, k if y % period == period - 1 else 3)
    return im


def files():
    """Folders in a drawer, seen from in front: each its own shade of buff, and here and there a tab that stands higher."""
    im = sheet('#c4b592')
    for x in range(16):
        fill(im, x, 0, x, 15, ('#cbbf9f', '#cbbf9f', '#b7a783', '#c2b594', '#c2b594', '#ab9b78')[x % 6])
        if x not in (2, 3, 7, 8, 9, 13):
            fill(im, x, 3, x, 3, '#4a3d30')
    return im


def rolls():
    """The ends of rolled plans, three pixels each way, a dark hole in the middle of each."""
    im = sheet('#4b3a28')
    for x in range(0, 16, 3):
        for y in range(0, 16, 3):
            fill(im, x, y, min(15, x + 2), min(15, y + 2), '#c9bf9f'); fill(im, x, min(15, y + 2), min(15, x + 2), min(15, y + 2), '#a89c7c')
            if x + 1 < 16 and y + 1 < 16:
                dot(im, x + 1, y + 1, '#5d5039')
    return im


def slide_tray():
    """Slides on edge in a tray: white mounts, a dark line of film between."""
    im = sheet('#cdc7b0')
    for x in range(16):
        fill(im, x, 0, x, 15, ('#d3cdb7', '#a39d88', '#cbc4ac', '#5b5a52')[x % 4])
    return im


def wicker():
    """Basket work: willow over and under the stakes by turns, two pixels to a strand."""
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            over = (x // 2 + y // 2) % 2
            dot(im, x, y, tone('#8f6f47', (9 if over else -7) + (-9 if y % 2 else 0)))
    return im


# The small things on shelves and tables, each in the size of the side it goes on.
THINGS = {
    'jar': ('jjj', 'jLj', 'jlj', 'jjJ'), 'bottle_brown': ('gg', 'LL', 'Ll'), 'bottle_blue': ('uu', 'LL', 'Ll'),
    'bear': ('bkbkb', 'bBkBb', 'bBBBb'), 'ball': ('rrR', 'YYY', 'rrr'), 'block_yellow': ('yyy', 'yRy', 'yyY'), 'block_red': ('rrr', 'rYr', 'rrR'),
    'drum': ('eee', 'dDd', 'eee'), 'drum_head': ('DDD', 'DDD', 'DDD'),
    'cup': ('MMM', 'mmm', 'mmJ'), 'mug': ('MM', 'mm', 'mJ'),
    'tin_red': ('ttt', 'TTT', 'TlT', 'ttt'), 'tin_green': ('ttt', 'VlV', 'ttt'), 'tin_small': ('tt', 'TT', 'tt'),
    'books': ('abc', 'abc', 'abe', 'abc', 'abc'), 'cover': ('aaaaa',) * 5, 'logbook': ('oooo', 'oLLo', 'oLLo', 'oooo', 'oooO')}


def packed(small):
    """Where each of them lies on their one sheet: side by side, the tallest first."""
    at, x, y, deep = {}, 0, 0, 0
    for name, rows in sorted(small.items(), key=lambda one: (-len(one[1]), one[0])):
        if x + len(rows[0]) > 16:
            x, y, deep = 0, y + deep, 0
        at[name] = x, y; x += len(rows[0]); deep = max(deep, len(rows))
    assert y + deep <= 16, 'the small things do not fit on one sheet any more'
    return at


THINGS_AT = packed(THINGS)
PAINT['things'] = sheet('#cac8b2')
for name, rows in THINGS.items():
    plot(PAINT['things'], THINGS_AT[name], rows, {
        'j': '#cac8b2', 'J': '#aeb0a0', 'L': '#d5ccb0', 'l': '#8a7a62', 'b': '#94714c', 'B': '#c2a67c', 'k': '#2f2a24', 'y': '#c0a05a', 'Y': '#d1b878', 'r': '#944f49', 'R': '#a7605a',
        't': '#8f9691', 'T': '#9c5a4e', 'M': '#4d6c7d', 'm': '#cfccb8', 'g': '#6d4c2e', 'u': '#466c84', 'o': '#5b4636', 'O': '#4d3b2e', 'd': '#944f49', 'D': '#c9bd97', 'V': '#6d7f5a',
        'a': '#7a4a42', 'c': '#5b6b4e', 'e': '#a98a4e'})
PAINT['folds'] = layers('#c5bc9d', -20)
PAINT['folds_dark'] = layers('#55574a', -16)
PAINT['plates'] = layers('#cdcab5', -34)
PAINT['files'] = files()
PAINT['rolls'] = rolls()
PAINT['slide_tray'] = slide_tray()
PAINT['wicker'] = wicker()


# ---------------------------------------------------------------- lamps, instruments, toys

def shade_top(lit):
    """Down into a lampshade: the light in it or the dark, and the little brass knob that holds it."""
    im = shade(lit); fill(im, 6, 6, 9, 9, '#f2dca4' if lit else '#736b59')
    rim(im, 6, 6, 9, 9, 0 if lit else -10, 6); fill(im, 7, 7, 8, 8, '#a08349')
    return im


PAINT['shade_top_on'] = shade_top(True)
PAINT['shade_top_off'] = shade_top(False)
PAINT['bulb_on'] = sheet('#fbeec2')
PAINT['bulb_off'] = sheet('#bdb9a6')


def score():
    """A sheet of music: thin staves, and the notes on them too small to play from."""
    im = sheet('#d8cfb4')
    for y in (1, 4, 7, 10, 13):
        fill(im, 0, y, 15, y, '#bcb298')
    for x, y in ((1, 1), (4, 0), (6, 2), (9, 1), (12, 0), (14, 1), (2, 5), (3, 3), (7, 4), (10, 3), (11, 5), (15, 4), (1, 8), (5, 7), (8, 6), (13, 7), (3, 10), (6, 11), (10, 10), (12, 9), (2, 13), (9, 12), (14, 13)):
        dot(im, x, y, '#989079')
    return im


def front_toy_piano():
    im = upright('bluewood')
    for x0, y0, x1, y1 in ((3, 6, 12, 6), (3, 8, 12, 8), (3, 7, 3, 7), (12, 7, 12, 7)):
        fill(im, x0, y0, x1, y1, '#b9b48f')
    fill(im, 0, 12, 15, 15, -13)
    return im


def horse():
    """The painted parts of the rocking horse: either side of its head with the eye, the bridle and the pale muzzle, and the blaze down its face."""
    im = PAINT['oak'].copy()
    return plot(im, (0, 0), ('ooKoobbo', 'moRoobbo', 'mmRommmm'), {'R': '#944f49', 'K': '#2b2620', 'm': '#a98a62', 'o': '#805f3d', 'b': '#c4b596'})


PAINT['score'] = score()
PAINT['front_toy_piano'] = front_toy_piano()
PAINT['horse'] = horse()


def saddle():
    im = PAINT['paint_red'].copy()
    for z in (8, 10):
        fill(im, 0, z, 15, z, '#b9a46a'); fill(im, 15 - z, 4, 15 - z, 7, '#b9a46a')
    return im


PAINT['saddle'] = saddle()


def spinet_front():
    """What stands over the spinet's keys: the fallboard with a line of worn gilt round it, and the case below in shadow."""
    im = upright('darkwood')
    fill(im, 2, 2, 13, 5, 3)
    for x0, y0, x1, y1 in ((2, 2, 13, 2), (2, 5, 13, 5), (2, 3, 2, 4), (13, 3, 13, 4)):
        fill(im, x0, y0, x1, y1, '#7b6540')
    fill(im, 0, 8, 15, 12, -12)
    return im


def spinet_strings():
    im = sheet('#5b4430'); fill(im, 0, 9, 15, 9, '#3a2c22')
    for x in range(1, 15, 2):
        fill(im, x, 9, x, 13, '#a68b52')
    return im


PAINT['spinet_front'] = spinet_front()
PAINT['spinet_strings'] = spinet_strings()


# ---------------------------------------------------------------- work tables
def drafting():
    """A sheet on the drafting board: the front of a house in blue line, a title in the corner that is only strokes."""
    im = sheet('#d2c8ab'); ink = '#5b747a'
    for x0, y0, x1, y1 in ((4, 7, 4, 11), (11, 7, 11, 11), (4, 11, 11, 11), (3, 7, 12, 7), (4, 6, 5, 6), (6, 5, 7, 5), (8, 4, 9, 4), (10, 5, 10, 5), (11, 6, 12, 6), (6, 3, 6, 4), (6, 9, 6, 11), (7, 9, 7, 9)):
        fill(im, x0, y0, x1, y1, ink)
    fill(im, 6, 6, 10, 6, '#bcb79f'); fill(im, 8, 5, 9, 5, '#bcb79f')
    for x0, y0, x1, y1 in ((3, 13, 7, 13), (10, 13, 12, 13), (13, 7, 13, 11)):
        fill(im, x0, y0, x1, y1, '#a59b82')
    return im


def ruler():
    im = sheet('#8d9691')
    for y in range(0, 16, 2):
        fill(im, 2, y, 2 if y % 4 else 1, y, '#4c5652'); dot(im, 2, y, '#4c5652')
    return im


def model_wall():
    """The wall of a model house in white card: a window, a door."""
    return plot(sheet('#cfc9b4'), (0, 0), ('wwwwwwww', 'wggwwddw', 'wggwwddw', 'wwwwwddw'), {'w': '#cfc9b4', 'g': '#5f7a82', 'd': '#7d5b3c'})


PAINT['drafting'] = drafting()
PAINT['ruler'] = ruler()
PAINT['model_wall'] = model_wall()


# ---------------------------------------------------------------- cases and machines
def tape_deck():
    """The top of a tape recorder, its front at the upper edge: five keys, the head between, two reels with the tape run from one to the other."""
    im = sheet('#7c8a88'); fill(im, 1, 2, 14, 13, '#59676a'); rim(im, 1, 2, 14, 13, 9, -10)
    for x, c in ((3, '#c5c1ac'), (5, '#c5c1ac'), (7, '#944f49'), (9, '#c5c1ac'), (11, '#c5c1ac')):
        fill(im, x, 3, x, 4, c)
    # One reel nearly full, the other just begun: a pack of brown tape round a pale hub.
    plot(im, (2, 7), ('.rrr.', 'rttTr', 'rtdtr', 'rttTr', '.rrr.'), {'r': '#3b3f3f', 't': '#5d4836', 'T': '#6d5540', 'd': '#d8d3bd'})
    plot(im, (9, 7), ('.rrr.', 'rsssr', 'rsdtr', 'rsttr', '.rrr.'), {'r': '#3b3f3f', 's': '#8d9695', 't': '#5d4836', 'd': '#d8d3bd'})
    fill(im, 4, 6, 11, 6, '#4a4038'); fill(im, 7, 6, 8, 6, '#b7b9ab')
    return im


def slides(lit):
    """A light table covered with slides in pale mounts; with the lamp on under it the glass glows and the films have their colors."""
    im = sheet('#f0e2b4' if lit else '#aaa997')
    films = ('#3f7fa0', '#8aa04c', '#b8604a', '#d09a3e', '#4d8a66', '#7a62a0', '#a8643c', '#3d68ac', '#b0a03f') if lit else ('#3b4746', '#454b40', '#4d433d', '#4f483b', '#3e4842', '#46434a', '#4a4038', '#3c454d', '#4a4839')
    for n, c in enumerate(films):
        x, y = 2 + n % 3 * 4, 2 + n // 3 * 4
        rim(im, x, y, x + 3, y + 3, 5, -9); fill(im, x + 1, y + 1, x + 2, y + 2, c); fill(im, x + 1, y + 1, x + 2, y + 1, 14 if lit else 7)
    return im


PAINT['tape_deck'] = tape_deck()
PAINT['slides_off'] = slides(False)
PAINT['slides_on'] = slides(True)


# ---------------------------------------------------------------- what hangs on the walls
def framed(wood, wide):
    """A picture frame round the edge of the tile, lit along its outer upper edges and its inner lower ones."""
    im = PAINT[wood].copy(); rim(im, 0, 0, 15, 15, 10, -12)
    return rim(im, wide - 1, wide - 1, 16 - wide, 16 - wide, -12, 9) if wide > 1 else im


def model_plan(look=0):
    """The plan of a house, drawn in blue: its walls, three rooms, the swing of a door, the garden beside it in green; or the same house from in front."""
    im = sheet('#cbc0a0'); a, b = '#5b7579', '#8fa09a'
    if look:
        for x0, y0, x1, y1 in ((3, 11, 12, 11), (3, 7, 3, 10), (12, 7, 12, 10), (2, 6, 13, 6), (3, 5, 4, 5), (5, 4, 6, 4), (7, 3, 8, 3), (9, 4, 10, 4), (11, 5, 12, 5), (5, 8, 5, 10), (7, 8, 7, 10), (6, 8, 6, 8)):
            fill(im, x0, y0, x1, y1, a)
        fill(im, 5, 5, 10, 5, '#b9ae8e'); fill(im, 7, 4, 8, 4, '#b9ae8e'); fill(im, 9, 8, 10, 9, b); fill(im, 2, 12, 13, 12, '#8c9a78'); fill(im, 3, 13, 5, 13, '#a19274'); fill(im, 10, 13, 12, 13, '#a19274')
        return im
    for x0, y0, x1, y1 in ((3, 3, 12, 3), (3, 11, 12, 11), (3, 3, 3, 11), (12, 3, 12, 11), (8, 3, 8, 7), (3, 7, 6, 7), (8, 7, 9, 7), (11, 7, 12, 7)):
        fill(im, x0, y0, x1, y1, a)
    fill(im, 5, 11, 6, 11, '#cbc0a0'); dot(im, 5, 10, b); dot(im, 6, 9, b); dot(im, 7, 9, b)
    fill(im, 10, 9, 11, 10, '#8c9a78'); fill(im, 4, 4, 5, 5, '#b9ae8e'); fill(im, 10, 4, 11, 4, '#b9ae8e')
    fill(im, 3, 13, 8, 13, '#a19274'); fill(im, 11, 13, 12, 13, '#a19274')
    return im


def usher_portrait():
    """A dim portrait in oils: somebody in a dark coat with a white collar, half turned to the light, which falls on one side of the face."""
    im = sheet('#313b34')
    rows = ('................',
            '...ggggggggg....',
            '...ggkhhhhkg....',
            '...gkhiihhhkg...',
            '...gkihhhhhhk...',
            '...gfffihhhhk...',
            '...gwffffshhk...',
            '...gfeffeshhk...',
            '...gfffnfsshk...',
            '...ggffnfsshk...',
            '....gfrrfssk....',
            '....kgfffskk....',
            '...klddcuucddk..',
            '..kldddddcdddddk',
            '..dddddddddddd..',
            '..dddddddddddd..')
    return plot(im, (0, 0), rows, {'g': '#3d493f', 'k': '#292f2a', 'h': '#50432f', 'i': '#5f5039', 'f': '#b0a688', 'w': '#c0b696', 's': '#877e63', 'e': '#40392d', 'n': '#9b9073', 'r': '#9b7d67', 'u': '#62594a', 'c': '#b0ab94',
                                   'l': '#63616b', 'd': '#46444e'})


def height_marks():
    """The measuring board by a nursery door: two children's marks in pencil up it, each with a date that is only a scrawl."""
    im = strokes(sheet('#b4b29e'), 341, 7, 4.4, (4, -4), upright=True)
    for y, a, b, c in ((2, 3, 6, '#5f6961'), (4, 3, 7, '#8b7168'), (6, 3, 6, '#5f6961'), (8, 3, 7, '#8b7168'), (9, 3, 6, '#5f6961'), (11, 3, 7, '#8b7168'), (13, 3, 6, '#5f6961')):
        fill(im, a, y, b, y, c)
    for y, runs, c in ((2, ((9, 10), (12, 12)), '#878d80'), (4, ((9, 9), (11, 12)), '#a08f85'), (6, ((9, 11),), '#878d80'), (8, ((9, 10), (12, 12)), '#a08f85'), (11, ((9, 11),), '#a08f85'), (13, ((9, 9), (11, 12)), '#878d80')):
        for a, b in runs:
            fill(im, a, y, b, y, c)
    return im


def karen_board(look=0):
    """Cork with photographs pinned to it: a wide plain, firs, a doorway, two hills; on a second board a road, a lake, somebody far off, a cutting. A red pin at the head of each."""
    im = flecks(sheet('#8f7353'), 351 + look, 26, 2.2, (-8, 7))
    shots = (((2, 2), ('wwwww', 'waaaw', 'wbbaw', 'wcccw', 'wwwww')), ((9, 1), ('wwwww', 'waagw', 'wgagw', 'wgcgw', 'wwwww')),
             ((3, 9), ('wwww', 'wddw', 'wdkw', 'wdkw', 'wwww')), ((9, 8), ('wwwww', 'waaaw', 'waeaw', 'weeew', 'wwwww')))
    if look:
        shots = (((1, 3), ('wwwww', 'waaaw', 'wceew', 'wecew', 'wwwww')), ((8, 2), ('wwwww', 'wgggw', 'waabw', 'wbbbw', 'wwwww')),
                 ((2, 9), ('wwwww', 'wdddw', 'wdkdw', 'wckcw', 'wwwww')), ((10, 8), ('wwww', 'wddw', 'wwww', 'wddw', 'wdww', 'wwww')))
    for at, rows in shots:
        x, y = at
        fill(im, x + 1, y + len(rows), x + len(rows[0]), y + len(rows), -20); fill(im, x + len(rows[0]), y + 1, x + len(rows[0]), y + len(rows) - 1, -20)
        plot(im, at, rows, {'w': '#ddd2b4', 'a': '#93a3a3', 'b': '#50605f', 'c': '#6d6a55', 'g': '#4f6047', 'd': '#8a8576', 'k': '#3a3b38', 'e': '#5e6f6c'})
        dot(im, x + len(rows[0]) // 2, y, '#ad5a4d')
    return im


PAINT['frame_oak'] = framed('oak', 1)
PAINT['frame_bench'] = framed('bench', 1)
PAINT['frame_dark'] = framed('darkwood', 1)
PAINT['frame_gilt'] = rim(rim(sheet('#7f6539'), 0, 0, 15, 15, 14, -18), 1, 1, 14, 14, -14, 10)
PAINT['model_plan'] = model_plan()
PAINT['model_plan_1'] = model_plan(1)
PAINT['usher_portrait'] = usher_portrait()
PAINT['height_marks'] = height_marks()
PAINT['karen_board'] = karen_board()
PAINT['karen_board_1'] = karen_board(1)


# ---------------------------------------------------------------- baskets, bags and cloth
def wicker_rim():
    """The plaited edge of a basket."""
    im = sheet('#94734b')
    for y in range(16):
        for x in range(16):
            dot(im, x, y, tone('#94734b', (12, 5, -9, -4)[(x + y) % 4]))
    return im


def basket_lid():
    """A lid with a padded cloth top, a small print on it, stitched down inside the plait."""
    im = PAINT['wicker'].copy(); fill(im, 4, 4, 11, 11, '#c1b79c'); rim(im, 4, 4, 11, 11, -16, -10)
    for x, y in ((6, 6), (9, 6), (6, 9), (9, 9)):
        dot(im, x, y, '#a2615a'); shift(im, x, y + 1, -14)
    return im


def basket_lining():
    """The inside of the lid: gathered cloth, a band across it that holds the scissors."""
    im = PAINT['wicker'].copy(); fill(im, 3, 2, 12, 8, '#b7ab8d')
    for x in range(4, 13, 3):
        fill(im, x, 2, x, 8, -7)
    fill(im, 3, 5, 12, 5, '#8f4c46')
    return plot(im, (6, 2), ('i..i', 'i..i', '.ii.', '.ii.', 'h..h', 'h..h'), {'i': '#66726d', 'h': '#5a4a34'})


def coat(part):
    """A coat on a hook, seen from in front: the collar open on its lining, a dark opening down the middle, gilt buttons, the folds of its skirt; or a sleeve."""
    im = sheet('#733a3e')
    if part == 'sleeve':
        fill(im, 0, 6, 15, 6, 10); fill(im, 0, 11, 15, 11, '#54292e')
        return im
    fill(im, 3, 6, 3, 14, -20); fill(im, 0, 6, 15, 6, 8); fill(im, 0, 14, 15, 14, -14)
    for x, top, k in ((2, 10, 7), (4, 9, -9)):
        fill(im, x, top, x, 13, k)
    plot(im, (2, 5), ('dkd', 'dkd', 'dkd', '.d.'), {'d': '#5c2d32', 'k': '#c0b595'})
    for y in (8, 10):
        dot(im, 4, y, '#b99a58')
    return im


def pack(part):
    """The canvas of a pack: its front under the flap, the pocket on it, its top shut or open, the flap turned back."""
    im = PAINT['camp_canvas'].copy(); strap, brass = '#5f4731', '#b0914f'
    if part == 'front':
        fill(im, 1, 9, 14, 10, 7); fill(im, 1, 11, 14, 11, -15)
        for x in (2, 13):
            fill(im, x, 9, x, 13, strap); dot(im, x, 12, brass)
    elif part == 'pocket':
        fill(im, 3, 11, 12, 12, 8); fill(im, 3, 13, 12, 13, -15)
        for x in (3, 12):
            fill(im, x, 14, x, 15, -9)
        fill(im, 7, 11, 8, 13, strap); fill(im, 7, 14, 8, 14, brass)
    elif part == 'open':
        fill(im, 2, 4, 13, 13, '#34352b'); rim(im, 2, 4, 13, 13, -8, 6)
    elif part == 'flap':
        fill(im, 0, 0, 15, 15, 9); rim(im, 1, 1, 14, 8, 8, -14)
        for x in (4, 11):
            fill(im, x, 1, x, 6, strap); dot(im, x, 6, brass)
    return im


def blanket(side):
    """A wool blanket rolled up and strapped: from above the round of the roll along it, from in front its near side."""
    im = PAINT['linen'].copy(); wool = '#ab9f82'
    for y in range(16):
        for x in range(16):
            k = (-6 if y == 7 else -16) if side else {6: -14, 7: -2, 8: 7, 9: 9, 10: 5, 11: -4, 12: -14}.get(y, 0)
            dot(im, x, y, tone('#8a4f45' if x in (3, 12) else wool, k + (2 if (x + y) % 2 else -2)))
    for x in (5, 10):
        fill(im, x, 0, x, 15, '#5f4731')
    return im


def basket_inside():
    """Down into the basket: three folded cloths, a pair of scissors across them, a card of buttons."""
    im = sheet('#5c4a33')
    for x0, y0, x1, y1, c in ((3, 3, 12, 6, '#c1b79c'), (3, 7, 7, 12, '#62798a'), (8, 7, 12, 12, '#9a5c55')):
        fill(im, x0, y0, x1, y1, c); rim(im, x0, y0, x1, y1, 9, -14)
    fill(im, 9, 9, 11, 11, '#cfc5a7')
    for x, y in ((9, 9), (11, 9), (9, 11), (11, 11)):
        dot(im, x, y, '#7d8883')
    return im


PAINT['wicker_rim'] = wicker_rim()
PAINT['basket_inside'] = basket_inside()
PAINT['basket_lid'] = basket_lid()
PAINT['basket_lining'] = basket_lining()
PAINT['coat'] = coat('front')
PAINT['coat_sleeve'] = coat('sleeve')
for part in ('front', 'pocket', 'open', 'flap'):
    PAINT['pack_' + part] = pack(part)
PAINT['blanket'] = blanket(False)
PAINT['blanket_side'] = blanket(True)


# ---------------------------------------------------------------- the edges of boards, and what lies on tables
for name, k in (('camp_canvas', 9), ('enamel', 7), ('cabin_planks', 9), ('brass', 14)):
    PAINT[name + '_edge'] = im = PAINT[name + ('_plain' if name == 'cabin_planks' else '')].copy()
    fill(im, 0, 0, 15, 0, k); fill(im, 0, 1, 15, 1, 0 if name == 'cabin_planks' else -k); fill(im, 0, 2, 15, 2, -9)

TOPS = ('eeebbbaaa', 'eteblbaka', 'eeebbbaaa',
        '.........',
        'eeeeeeccccc', 'eppppecsssc', 'epeepecsesc', 'epeepecsssc', 'eppppeccccc', 'eeeeee')
PAINT['tops'] = plot(sheet('#cac8b2'), (0, 0), TOPS, {'e': '#d1cfba', 't': '#6b4a32', 'b': '#7ba0a5', 'l': '#33484c', 'a': '#b8a27b', 'k': '#5d4b34', 'p': '#8ba3a6', 'c': '#d1cfba', 's': '#a6a794'})


def bench_mat():
    """The craft bench from above: a green mat let into the maple, the wood round it nicked where the knife has run on."""
    im = PAINT['bench'].copy(); fill(im, 2, 2, 13, 13, '#4e6b61')
    for y in range(2, 14):
        for x in range(2, 14):
            if x % 4 == 0 or y % 4 == 0:
                dot(im, x, y, '#5b7869' if x % 8 and y % 8 else '#6a8771')
    rim(im, 2, 2, 13, 13, -14, -6)
    return plot(im, (13, 9), ('.b', 'b.'), {'b': -24})


def tray(c, edge):
    im = PAINT[c].copy(); rim(im, 1, 2, 14, 13, edge, edge); return rim(im, 2, 3, 13, 12, -13, 5)


def pot_side():
    """The round of a teapot: light on its shoulder toward the left, dark round the other side, one line of white about it."""
    im = PAINT['blue_enamel'].copy()
    for x, k in ((4, -4), (5, 8), (6, 15), (7, 8), (10, -8), (11, -15)):
        fill(im, x, 0, x, 15, k)
    fill(im, 0, 12, 15, 12, '#b5c3bf'); fill(im, 0, 15, 15, 15, -12)
    return im


def bell_side():
    """Turned brass: a bright streak left of the middle, darker toward the edges."""
    im = sheet('#a08349')
    for x in range(16):
        fill(im, x, 0, x, 15, {4: -12, 5: 4, 6: 26, 7: 14, 8: 4, 10: -8, 11: -20}.get(x, 0))
    return im


PAINT['bench_mat'] = bench_mat()
PAINT['bench_top'] = PAINT['bench'].copy()
PAINT['bench_top_1'] = plot(plot(plot(PAINT['bench'].copy(), (3, 4), ('....b', '..bb.', 'bb...'), {'b': -17}), (10, 9), ('b..', '.b.', '.b.'), {'b': -15}), (4, 11), ('hhh', 'hhh'), {'h': 9})
PAINT['carton'] = im = strokes(sheet('#94754e'), 372, 7, 4.4, (4, -5)); fill(im, 7, 0, 8, 15, '#ab905f')
PAINT['tray'] = tray('brass', 16)
PAINT['crock_tray'] = tray('blue_enamel', 42)
PAINT['pot'] = pot_side()
PAINT['bell'] = bell_side()


# ---------------------------------------------------------------- cases, machines, the phonograph and the music box
def lined(wood, x0, y0, x1, y1, cloth):
    """The inside of a lid: its wooden edge, and cloth let into it."""
    im = PAINT[wood].copy(); fill(im, x0, y0, x1, y1, cloth); return rim(im, x0, y0, x1, y1, -13, 8)


def case_front():
    im = PAINT['bluewood'].copy(); fill(im, 0, 15, 15, 15, -13); fill(im, 0, 12, 15, 12, 8)
    for x in (1, 14):
        fill(im, x, 12, x, 15, '#465a62')
    return im


def tape_side():
    """The front of the tape recorder: a grille over its loudspeaker, a small dial, a lamp."""
    im = PAINT['bluewood'].copy(); fill(im, 0, 13, 15, 13, 9); fill(im, 0, 15, 15, 15, -12)
    for x in range(2, 8):
        fill(im, x, 14, x, 15, '#36434a' if x % 2 == 0 else '#5e7780')
    fill(im, 10, 14, 11, 14, '#cbc4aa'); dot(im, 13, 14, '#944f49')
    return im


def tape_lid():
    im = lined('bluewood', 2, 4, 13, 12, '#575f58'); fill(im, 4, 6, 8, 9, '#cbc2a6'); fill(im, 5, 7, 7, 7, '#8d8875'); fill(im, 5, 8, 6, 8, '#8d8875')
    fill(im, 11, 6, 11, 10, '#2f3331'); return im


def case_lining():
    im = lined('bluewood', 2, 3, 13, 11, '#575f58'); fill(im, 3, 8, 12, 8, '#444b46'); fill(im, 3, 9, 12, 10, '#62695f')
    for x in (5, 10):
        fill(im, x, 4, x, 7, '#6b5238')
    return im


def horn_mouth():
    """Into the horn: the brass going round, darker the further in."""
    im = sheet(BRASS_COLOR)
    for n, c in enumerate(('#8a713f', '#6d5832', '#4a3d27', '#2b2620')):
        fill(im, 4 + n, 4 + n, 11 - n, 11 - n, c)
    return im


def cylinder_box():
    """A pasteboard tube for a phonograph cylinder: its lid, a printed band about it."""
    im = sheet('#b39d76'); fill(im, 0, 7, 15, 7, -22); fill(im, 0, 8, 15, 9, '#7d5043'); fill(im, 0, 8, 15, 8, 8); fill(im, 0, 10, 15, 10, -10)
    for x in range(0, 16, 3):
        fill(im, x, 9, x, 9, '#c9b98f')
    return im


def music_box(part):
    im = PAINT['darkwood'].copy()
    if part == 'side':
        for x0, y0, x1, y1 in ((3, 12, 12, 12), (3, 15, 12, 15), (3, 13, 3, 14), (12, 13, 12, 14)):
            fill(im, x0, y0, x1, y1, '#8a6a42')
        fill(im, 7, 13, 8, 14, '#b99a58')
    elif part == 'lid':
        fill(im, 4, 5, 11, 10, '#785b3a'); rim(im, 4, 5, 11, 10, 14, -12); fill(im, 6, 7, 9, 8, '#a5804e')
    elif part == 'inside':
        fill(im, 3, 4, 12, 9, '#7c3f41')
        for x0, y0, x1, y1 in ((3, 4, 12, 4), (3, 9, 12, 9), (3, 5, 3, 8), (12, 5, 12, 8)):
            fill(im, x0, y0, x1, y1, '#a68b52')
    elif part == 'works':
        fill(im, 3, 4, 12, 11, '#2b221d')
    return im


def music_cylinder():
    """The brass cylinder of a music box, the pins set in it in rows that do not repeat."""
    im = sheet(BRASS_COLOR)
    for y in range(16):
        fill(im, 0, y, 15, y, (10, 16, 4, -8)[y % 4])
    for x, y in tile_marks.strewn(random.Random(361), 30, 2):
        dot(im, x, y, '#d9c48c')
    return im


def horn_case():
    """The phonograph's case: a line of gilt round each side, the maker's plate in the middle of it."""
    im = PAINT['darkwood'].copy()
    for x0, y0, x1, y1 in ((3, 12, 12, 12), (3, 14, 12, 14), (3, 13, 3, 13), (12, 13, 12, 13)):
        fill(im, x0, y0, x1, y1, '#7d6237')
    fill(im, 7, 13, 8, 13, '#b99a58'); return im


def striped(a, b_):
    """Narrow lines by turns: the teeth of a comb, the grooves of a wax cylinder."""
    im = sheet(a)
    for x in range(0, 16, 2):
        fill(im, x, 0, x, 15, b_)
    return im


BRASS_COLOR = '#a08349'
PAINT['case_front'] = case_front()
PAINT['case_lining'] = case_lining()
PAINT['tape_side'] = tape_side()
PAINT['tape_lid'] = tape_lid()
PAINT['horn_mouth'] = horn_mouth()
PAINT['horn_case'] = horn_case()
PAINT['cylinder_box'] = cylinder_box()
for part in ('side', 'lid', 'inside', 'works'):
    PAINT['music_' + part] = music_box(part)
PAINT['music_cylinder'] = music_cylinder()
PAINT['model_floor'] = rim(sheet('#a98f63'), 7, 3, 12, 6, 14, 14)
PAINT['music_comb'] = striped('#535e59', '#7d8883')
PAINT['wax'] = striped('#2f2a26', '#3d3630')


# ---------------------------------------------------------------- pots and bins
def pot_soil():
    im = PAINT['pot_clay'].copy(); rim(im, 4, 4, 11, 11, 10, -4); fill(im, 5, 5, 10, 10, '#3a2f25'); rim(im, 5, 5, 10, 10, -10, 0)
    for x, y in ((7, 6), (9, 8), (6, 9)):
        shift(im, x, y, 13)
    return im


FERN_LEAF = ('..ab..ba..',
             '.abbaabba.',
             'abbcbbcbba',
             'ab.bccb.ba',
             'bb.abba.bb',
             'b.ab.cba.b',
             'c..bccb..c',
             '....cc....')
FERN_NEAR = ('.abba.',
             'abbbba',
             'bb.bab',
             'b.c.cb',
             'c....b')
FERN_TOP = ('...a..a...',
            '.a.bb.b.a.',
            '.abbb.bba.',
            'abbbccbbba',
            '.bbccccbb.',
            'abbccccbb.',
            '..bbccbbba',
            '.abbb.bba.',
            'a..b.bb..a',
            '...a..a...')
LEAF = {'a': '#74895a', 'b': '#5a7349', 'c': '#435a39'}


def fern(rows, at):
    """Fronds with open air between them, from the side as they arch over or from above as they stand out from the middle."""
    return plot(Image.new('RGBA', (16, 16), (0, 0, 0, 0)), at, rows, LEAF)


def bin_front(rusty=False):
    """The side of the bin: flat plate, two pressed ribs up it, the weld along its foot; on one of the two cells the rust that has started there."""
    im = PAINT['bin_steel'].copy()
    for x in (3, 11):
        fill(im, x, 4, x, 11, 13); fill(im, x + 1, 4, x + 1, 11, 4); fill(im, x + 2, 4, x + 2, 11, -15)
    if rusty:
        plot(im, (6, 9), ('a.....', 'ab....', 'abb.a.', 'bcba.a'), {'a': '#6b6241', 'b': '#7f6140', 'c': '#8c653f'})
    return im


def bin_lid_top():
    """Black rubber, ribbed from the hinge to the front."""
    im = PAINT['bin_lid'].copy()
    for x in (1, 5, 9, 13):
        fill(im, x, 1, x, 14, 15); fill(im, x + 1, 1, x + 1, 14, 6); fill(im, x + 2, 1, x + 2, 14, -9)
    return im


PAINT['fern_leaf'] = fern(FERN_LEAF, (3, 2))
PAINT['fern_near'] = fern(FERN_NEAR, (5, 4))
PAINT['fern_top'] = fern(FERN_TOP, (3, 3))
PAINT['pot_soil'] = pot_soil()
PAINT['bin_front'] = bin_front()
PAINT['bin_front_rust'] = bin_front(True)
PAINT['bin_lid_top'] = bin_lid_top()
PAINT['bin_lid_edge'] = im = PAINT['bin_lid'].copy(); fill(im, 0, 0, 15, 0, 13); fill(im, 0, 1, 15, 1, -8)
PAINT['bin_rim'] = im = PAINT['bin_steel'].copy(); fill(im, 0, 2, 15, 2, 15); fill(im, 0, 3, 15, 3, -9)
PAINT['bag'] = strokes(sheet('#3a3e3b'), 371, 9, 4, (9, -7), upright=True)


# ---------------------------------------------------------------- the workshop's long window
# 0.4.839: a gray sheet had stood right behind its glass. Each pane shows its square of the dusk over the garden: the wall and the hedge in the lowest row, the
# pines over them, the sky at the top, and what crosses a pane's edge crosses it at the same height in every pane.
SKY = ['#1c2740', '#1f2b47', '#23304e', '#283655', '#2d3c5b', '#334260', '#394865', '#414e69', '#4a546d', '#555a70', '#626072', '#706672', '#7f6d71', '#8f756e', '#a07e6a', '#b08866']


def pane(name, row, shape, seed):
    rnd = random.Random(seed); im = Image.new('RGBA', (16, 16)); PAINT[name] = im; px = im.load()

    def put_(x, y, c):
        if 0 <= x < 16 and 0 <= y < 16:
            px[x, y] = rgb(c) + (255,)
    far, near, deep = '#2b3340', '#161d1c', '#101514'
    for y in range(16):
        for x in range(16):
            put_(x, y, SKY[y * 5 // 15] if row == 'high' else SKY[min(15, 5 + y * 11 // 13)] if row == 'mid' else near)
    if row == 'high':
        if shape == 'star':
            put_(5, 6, '#c9d2df'); put_(11, 10, '#7d8aa3')
        elif shape == 'stars':
            put_(12, 3, '#aab6cb'); put_(3, 11, '#66738e'); put_(8, 8, '#5a6783')
        elif shape == 'cloud':
            for x0, x1, y in ((0, 9, 9), (3, 13, 10), (0, 6, 11)):
                for x in range(x0, x1):
                    put_(x, y, '#3d4760')
    elif row == 'mid':
        # A line of far woods under the last of the light, and the pines this side of it.
        for x in range(16):
            for y in range(12 - (1 if x in (3, 4, 9, 10, 11) else 0), 16):
                put_(x, y, far)
        for x0, top, h in {'pines': ((5, 4, 12), (11, 7, 9)), 'pine': ((9, 3, 13),), 'low': ((4, 10, 6), (12, 9, 7)), 'gap': (), 'house': ((3, 6, 10),)}[shape]:
            for y in range(top, 16):
                w = (0, 0, 1, 1, 2, 1, 2, 3, 2, 3, 4, 3, 4, 5)[min(13, y - top)]
                for x in range(x0 - max(0, w), x0 + max(0, w) + 1):
                    put_(x, y, near)
        if shape == 'house':
            for y in range(9, 14):
                for x in range(9, 14):
                    put_(x, y, deep)
            for x in range(8, 15):
                put_(x, 9, deep)
            for x in range(10, 13):
                put_(x, 8, deep)
            put_(11, 11, '#e0b065'); put_(11, 12, '#c08a48')
        for x in range(16):
            put_(x, 15, near)
    else:
        # The garden wall, a course of coping on it, the hedge behind and the grass before, a little of the room's own light on it.
        for x in range(16):
            for y in range(0, 3):
                put_(x, y, '#1c2523' if (x * 3 + y * 5 + seed) % 7 == 0 else near)
            put_(x, 3, '#4b4d4c')
            for y in range(4, 11):
                put_(x, y, '#2e3131' if y in (6, 9) or (x + (4 if y in (7, 8) else 0)) % 8 == 0 else ('#3b3d3c' if rnd.random() < .8 else '#424544'))
            for y in range(11, 16):
                put_(x, y, '#26301f' if (x * 5 + y * 3 + seed) % 6 else '#33401f')
        if shape in ('ivy', 'creeper'):
            for x, y in ((5, 3), (5, 4), (6, 4), (6, 5), (5, 6), (7, 6), (6, 7), (7, 8), (6, 9), (5, 9)) if shape == 'ivy' else ((9, 2), (10, 3), (11, 3), (9, 4), (10, 4), (12, 4), (11, 5), (9, 6), (12, 6), (11, 7)):
                put_(x, y, '#1d2a1c')
        elif shape == 'pot':
            for x in range(9, 13):
                put_(x, 11, '#6b4632'); put_(x, 12, '#5a3a2a')
            for x, y in ((9, 10), (10, 9), (11, 8), (12, 9), (10, 10), (11, 10), (12, 10)):
                put_(x, y, '#202c1d')
    # The sashes: dark wood, the light side of each bar toward the room's lamps.
    for i in range(16):
        put_(i, 0, '#4a3826'); put_(0, i, '#4a3826'); put_(i, 15, '#2a2017'); put_(15, i, '#2a2017')


PANES = {'low': [('wall', 5), ('ivy', 1), ('creeper', 1), ('pot', 1)], 'mid': [('low', 3), ('pine', 2), ('pines', 2), ('gap', 2)], 'high': [('clear', 7), ('cloud', 2), ('star', 1), ('stars', 1)]}
for row, shapes in PANES.items():
    for i, (shape, _) in enumerate(shapes):
        pane(f'workshop_panes_{row}_{shape}', row, shape, 40 + i)
pane('workshop_panes_mid_house', 'mid', 'house', 47)
PAINT['workshop_panes'] = PAINT.pop('workshop_panes_low_wall')

SURFACES = ['workshop_panes', 'sickroom_plaster', 'sickroom_boards', 'clap_stars', 'clap_boards', 'hill_roses', 'hill_dado', 'hill_floor', 'workshop_plaster', 'usher_linen', 'usher_boards',
            'vault_stone', 'crimson_silk', 'crimson_walnut', 'trailer_paper', 'trailer_vinyl', 'confession_paper', 'confession_oak', 'watchroom_flowers', 'watchroom_boards', 'holiday_pine',
            'holiday_tile', 'karen_paper', 'karen_cork']


# ================================================================ the pieces
# Each kind is a list of boxes in the block's own sixteenths, looking north, and a second list for the state it has when it is in use. A box is from, to, the
# picture on it, and for single sides a picture of their own: by the side's name, `sides` for the four round it, `caps` for top and bottom. Every side shows
# the patch of its picture that lies where the side does, one pixel of the picture to one of the model; (name, (u0, v0, u1, v1)) shows another patch.
M = {}
SIDES = ('north', 'south', 'east', 'west')


def lies(x0, y0, z0, x1, y1, z1):
    """Where in its picture each side of a box lies: at its own place on the block, one pixel to one."""
    return {'north': [16 - x1, 16 - y1, 16 - x0, 16 - y0], 'south': [x0, 16 - y1, x1, 16 - y0], 'east': [16 - z1, 16 - y1, 16 - z0, 16 - y0], 'west': [z0, 16 - y1, z1, 16 - y0],
            'up': [x0, z0, x1, z1], 'down': [x0, 16 - z1, x1, 16 - z0]}


def b(x0, y0, z0, x1, y1, z1, mat, **faces):
    return x0, y0, z0, x1, y1, z1, mat, faces


def put(name, parts, active=None):
    M[name] = (parts, active)


def thing(name, high=None):
    """One of the small things, from its place on their sheet; a lower side shows it down to `high`."""
    (u, v), rows = THINGS_AT[name], THINGS[name]
    return 'things', (u, v, u + len(rows[0]), v + (high or len(rows)))


for name in SURFACES:
    put(name, [b(0, 0, 0, 16, 16, 16, name)])

BRASS = 'brass'


# ---------------------------------------------------------------- cupboards and chests
def carcass(wood):
    """The box of a cupboard: a plinth set back at the front, two sides, a back, and a top that stands a little over the doors. The front is open."""
    up, inside = wood + '_upright', wood + '_inside'
    return [b(0, 0, 3, 16, 2, 16, wood, up=inside), b(0, 2, 2, 2, 14, 16, up, east=inside), b(14, 2, 2, 16, 14, 16, up, west=inside), b(2, 2, 14, 14, 14, 16, up, north=inside),
            b(0, 14, .5, 16, 16, 16, wood, sides=wood + '_edge', down=inside)]


def cupboard(name, wood, front, contents, leaves=1, pull=BRASS):
    """Shut: the doors and their knobs. Open: the leaves folded back along the inside, a shelf, and what stands on it."""
    up = wood + '_upright'
    shut = [b(1, 2, 1, 15, 14, 2, up, north=front)]
    if leaves == 1:
        shut += [b(2, 7, 0, 3, 9, 1, pull)]
        opened = [b(13, 2, 0, 14, 14, 12, up, west='leaf_' + wood), b(2, 7.5, 4, 13, 8.5, 14, wood)]
    else:
        shut += [b(x, 7, 0, x + 1, 9, 1, pull) for x in (6, 9)]
        opened = [b(2, 2, 0, 3, 14, 7, up, east='leaf_' + wood), b(13, 2, 0, 14, 14, 7, up, west='leaf_' + wood), b(3, 7.5, 4, 13, 8.5, 14, wood)]
    put(name, carcass(wood) + shut, carcass(wood) + opened + contents)


def chest(name, wood, front, pulls, open_from, kept, contents):
    """Drawers: shut, their fronts and pulls. Open, the upper ones are out and what is in them shows down to the height `open_from`, and one more is pulled
    out a little, so that only the pulls up to the height `kept` are where they were."""
    up = wood + '_upright'
    put(name, carcass(wood) + [b(1, 2, 1, 15, 14, 2, wood, north=front)] + pulls,
        carcass(wood) + [b(1, 2, 1, 15, open_from, 2, wood, north=front), b(2, open_from - 1, 2, 14, open_from, 14, wood + '_inside')] + [p for p in pulls if p[4] <= kept] + contents)


for wood, leaves in (('darkwood', 1), ('bluewood', 1), ('oak', 1), ('holiday_pine_plain', 1), ('whitewood', 1), ('nursery_paint', 2)):
    PAINT['leaf_' + wood] = door(wood, ((0, 11 if leaves == 1 else 6),))

cupboard('medicine_press', 'darkwood', 'front_medicine', [
    b(9, 8.5, 8, 12, 12.5, 11, 'enamel', north=thing('jar')), b(9.5, 12.5, 8.5, 11.5, 13.25, 10.5, BRASS),
    b(6, 8.5, 9, 8, 11.5, 11, 'glass_brown', north=thing('bottle_brown')), b(6.5, 11.5, 9.5, 7.5, 13, 10.5, 'glass_brown'),
    b(3, 8.5, 8, 5, 11.5, 10, 'glass_blue', north=thing('bottle_blue')), b(3.5, 11.5, 8.5, 4.5, 12.75, 9.5, 'glass_blue'),
    b(7, 2, 6, 12, 4.5, 11, 'enamel'), b(3, 2, 6, 6.5, 6, 12, 'folds')])
cupboard('toy_cupboard', 'bluewood', 'front_toy', [
    b(8.5, 8.5, 7, 11.5, 10.5, 9.5, 'plush'), b(7.5, 10.5, 6.5, 12.5, 13.5, 9.5, 'plush', north=thing('bear')),
    b(3.5, 8.5, 8, 6.5, 11.5, 11, 'paint_red', sides=thing('ball')),
    b(3, 2, 6, 6, 5, 9, 'paint_yellow', sides=thing('block_yellow')), b(6.5, 2, 7, 9.5, 5, 10, 'paint_red', sides=thing('block_red')), b(4.5, 5, 6.5, 7.25, 7.25, 9.25, 'bluewood'),
    b(9.75, 2, 6, 12.75, 5, 9, 'things', sides=thing('drum'), caps=thing('drum_head'))])
cupboard('linen_press', 'nursery_paint', 'front_linen', [
    b(8.25, 2, 5, 12.5, 6.5, 13, 'folds'), b(3.5, 2, 5, 7.75, 5, 13, 'folds'), b(3.5, 5, 5.5, 7.5, 6.5, 12.5, 'blue_enamel'),
    b(8.25, 8.5, 5, 12.5, 11.5, 13, 'folds'), b(3.5, 8.5, 5, 7.75, 12.5, 13, 'folds')], 2)
cupboard('usher_press', 'darkwood', 'front_usher', [
    b(7.5, 2, 5, 12, 6, 13, 'folds_dark'), b(3, 2, 6, 6.5, 4.5, 12, 'folds'),
    b(3, 8.5, 5, 7.5, 11.5, 13, 'folds'), b(10, 8.5, 8, 12, 9.25, 10, BRASS), b(10.5, 9.25, 8.5, 11.5, 11.5, 9.5, BRASS), b(10.5, 11.5, 8.5, 11.5, 13.25, 9.5, 'card')], 2)
cupboard('trailer_cupboard', 'oak', 'front_trailer', [
    b(8, 8.5, 6, 12.5, 11, 11, 'plates'), b(5, 8.5, 7, 7, 11, 9, 'enamel', sides=thing('mug', 2.5)), b(2.75, 8.5, 9, 4.75, 11, 11, 'enamel', sides=thing('mug', 2.5)),
    b(9.5, 2, 6, 12.5, 6, 9, 'iron', sides=thing('tin_red')), b(6, 2, 7, 9, 5, 10, 'iron', sides=thing('tin_green')),
    b(2.5, 2, 6, 5.5, 6.5, 11, 'card', north=thing('books', 4.5), east=thing('cover', 4.5))], pull='iron')
cupboard('holiday_larder', 'holiday_pine_plain', 'front_larder', [
    b(9, 8.5, 7, 12.5, 12.5, 10.5, 'blue_enamel'), b(9.5, 12.5, 7.5, 12, 13.25, 10, BRASS), b(5.5, 8.5, 7, 8.5, 11.5, 10, 'blue_enamel'), b(6, 11.5, 7.5, 8, 12.25, 9.5, BRASS),
    b(3, 8.5, 7, 5, 10.5, 9, 'blue_enamel'), b(7.5, 2, 5, 12.5, 6.5, 11, 'linen'), b(3, 2, 6, 6.5, 5, 11, 'folds')])
cupboard('watchroom_cupboard', 'whitewood', 'front_watchroom', [
    b(8, 8.5, 6, 12.5, 10.5, 11, 'plates'), b(5, 8.5, 7, 7, 11, 9, 'enamel', sides=thing('mug', 2.5)), b(2.75, 8.5, 8, 4.75, 11, 10, 'enamel', sides=thing('mug', 2.5)),
    b(8.75, 2, 6, 12.75, 7, 8.5, 'card', north=thing('logbook')), b(5.5, 2, 7, 8.5, 5, 10, 'iron', sides=thing('tin_green')), b(3, 2, 7, 5, 5, 9, 'iron', sides=thing('tin_small'))], pull='iron')

chest('model_drawers', 'bench', 'front_models', [b(x, y, 0, x + 1, y + 1, 1, BRASS) for y in (3.5, 7.5, 11.5) for x in (4, 11)], 10, 6, [
    b(3, 10, 2.5, 9, 13, 13, 'rolls'), b(9.5, 10, 3, 11, 12.5, 13, 'oak'), b(11.5, 10, 3, 13, 11.5, 13, 'card'), b(8, 6, 0, 15, 10, 1, 'bench', north='front_models_pulled'),
    b(4, 7.5, 0, 5, 8.5, 1, BRASS)])
chest('dictation_files', 'confession_oak_plain', 'front_files', [b(6, y, 0, 10, y + 1, 1, BRASS) for y in (3.5, 9.5)], 8, 8, [
    b(2, 8, 1.5, 14, 13, 13, 'files'), b(1, 8, 0, 15, 10.5, 1, 'confession_oak_plain', north=('front_files', (1, 2, 15, 4.5)))])
chest('watchroom_drawer', 'whitewood', 'front_reels', [b(6, y, 0, 10, y + 1, 1, 'iron') for y in (3.5, 7.5, 11.5)], 10, 6, [
    b(2.5, 10, 3, 7.5, 13.5, 13, 'spools'), b(8.5, 10, 3, 13.5, 13.5, 13, 'spools'), b(1, 6, 0, 15, 10, 1, 'whitewood', north='front_reels_pulled')])
chest('slide_cabinet', 'bluewood', 'front_slides', [b(4, y, 0, 6, y + 1, 1, BRASS) for y in (3, 6, 9, 12)], 8, 5, [
    b(2.5, 8, 2, 13.5, 9.5, 13, 'slide_tray'), b(2.5, 10.75, 4, 13.5, 12.25, 13, 'slide_tray'), b(2, 10, 3, 14, 10.75, 14, 'bluewood'), b(1, 5, 0, 15, 8, 1, 'bluewood', north='front_slides_pulled')])


# ---------------------------------------------------------------- sinks
def bowl(rim_, inner):
    """The top of a sink: four sides round an open well, its floor with the drain in it."""
    return [b(0, 12, 0, 2, 16, 16, rim_, east=inner), b(14, 12, 0, 16, 16, 16, rim_, west=inner), b(2, 12, 0, 14, 16, 2, rim_, south=inner), b(2, 12, 12, 14, 16, 16, rim_, north=inner),
            b(2, 12, 2, 14, 12.5, 12, rim_, up=inner)]


def sink_inside(name):
    """The inside of a bowl: its sides darker as they go down, a ring of shadow round its floor and the drain."""
    im = PAINT[name].copy(); fill(im, 0, 2, 15, 15, -7); fill(im, 3, 3, 12, 10, 5)
    fill(im, 7, 6, 8, 7, '#4a524d')
    return im


for name in ('enamel', 'blue_enamel'):
    PAINT[name + '_bowl'] = sink_inside(name)
TAP = [b(7.25, 14.75, 8.5, 8.75, 15.75, 12, 'iron'), b(7.5, 14.25, 8.5, 8.5, 14.75, 9.5, 'iron'), b(4.5, 14.5, 11, 5.5, 15.5, 12, 'iron'), b(10.5, 14.5, 11, 11.5, 15.5, 12, 'iron')]
RUNNING = [b(2, 12.5, 2, 14, 13.25, 12, 'water'), b(7.75, 13.25, 8.75, 8.25, 14.25, 9.25, 'water')]
for name, wood, enamel, front in (('trailer_sink', 'whitewood', 'enamel', 'front_trailer_sink'), ('holiday_sink', 'holiday_pine_plain', 'blue_enamel', 'front_holiday_sink')):
    sink = [b(0, 0, 3, 16, 2, 16, wood), b(0, 2, 1, 16, 12, 16, wood + '_upright', north=front)] + [b(x, 7, 0, x + 1, 9, 1, 'iron') for x in (6, 9)] + bowl(enamel, enamel + '_bowl') + TAP
    put(name, sink, sink + RUNNING)
stand = [b(x, 0, z, x + 2, 9, z + 2, 'darkwood_upright') for x in (1, 13) for z in (1, 13)] + [b(1, 3, 3, 15, 4, 13, 'darkwood', sides='darkwood_edge'),
         b(0, 9, .5, 16, 12, 16, 'darkwood', north='front_washstand'), b(7.5, 10, 0, 8.5, 11, .5, BRASS)] + bowl('enamel', 'enamel_bowl')
stand += [b(3.5, 4, 5, 7.5, 6.5, 11, 'folds'), b(9, 4, 6, 12, 6.5, 9, 'blue_enamel'), b(9.5, 6.5, 6.5, 11.5, 8.25, 8.5, 'blue_enamel')]
put('sickroom_washstand', stand, stand + [b(2, 12.5, 2, 14, 13.5, 12, 'water')])


# ---------------------------------------------------------------- lamps
def shade_of(cloth, lit, tiers):
    """A shade open below: four walls round the bulb, and over them one or two smaller tiers."""
    x0, y0, x1, y1 = tiers[0]; top = 'shade_top_on' if lit else 'shade_top_off'
    walls = [b(x0, y0, x0, x1, y1, x0 + 1, cloth), b(x0, y0, x1 - 1, x1, y1, x1, cloth), b(x0, y0, x0 + 1, x0 + 1, y1, x1 - 1, cloth), b(x1 - 1, y0, x0 + 1, x1, y1, x1 - 1, cloth)]
    return walls + [b(a, lo, a, c, hi, c, cloth, up=top if n == len(tiers) - 2 else cloth) for n, (a, lo, c, hi) in enumerate(tiers[1:])] + [b(7, y0, 7, 9, y1, 9, 'bulb_on' if lit else 'bulb_off')]


def lamp(name, body, tiers):
    put(name, body + shade_of('lampshade', False, tiers), body + shade_of('amber', True, tiers))


lamp('bedside_lamp', [b(4, 0, 4, 12, 1, 12, BRASS), b(5.5, 1, 5.5, 10.5, 2, 10.5, BRASS), b(7.25, 2, 7.25, 8.75, 7, 8.75, BRASS)], [(3, 7, 13, 9.5), (4, 9.5, 12, 11), (5, 11, 11, 12)])
lamp('task_lamp', [b(4, 0, 4, 12, 1.5, 12, 'iron'), b(7, 1.5, 7, 9, 7, 9, 'iron'), b(6.5, 4, 6.5, 9.5, 5, 9.5, 'iron')], [(3, 7, 13, 9.5), (4, 9.5, 12, 12)])
lamp('karen_lamp', [b(5.5, 0, 5.5, 10.5, .75, 10.5, 'darkwood'), b(5, .75, 5, 11, 4, 11, 'bluewood'), b(6, 4, 6, 10, 5.5, 10, 'bluewood'), b(7.25, 5.5, 7.25, 8.75, 7, 8.75, BRASS)], [(3, 7, 13, 10), (3.5, 10, 12.5, 12)])
lamp('hill_lamp', [b(4, 0, 4, 12, 1, 12, 'whitewood'), b(7, 1, 7, 9, 2.5, 9, 'whitewood_upright'), b(6, 2.5, 6, 10, 5, 10, 'whitewood_upright'), b(7.25, 5, 7.25, 8.75, 7, 8.75, 'whitewood_upright')],
     [(3, 7, 13, 9), (4, 9, 12, 10.5), (5.5, 10.5, 10.5, 12)])


def slab(x0, y0, z0, x1, y1, z1, wood, **faces):
    """A board whose edge shows: lit along its top and dark along its foot, at whatever height it lies."""
    uv = lies(x0, y0, z0, x1, y1, z1)
    return b(x0, y0, z0, x1, y1, z1, wood, **{side: (wood + '_edge', (uv[side][0], 0, uv[side][2], y1 - y0)) for side in SIDES if side not in faces}, **faces)


CUP, JUG, REEL, PLATE, BOWL = (('tops', uv) for uv in ((0, 0, 3, 3), (3, 0, 6, 3), (6, 0, 9, 3), (0, 4, 6, 10), (6, 4, 11, 9)))


def cup(x, y, z, high=2.5):
    """A cup with tea in it, three pixels wide, a blue line under its lip."""
    return b(x, y, z, x + 3, y + high, z + 3, 'enamel', sides=thing('cup', high), up=CUP)


# ---------------------------------------------------------------- what a child has
def ivories(x0, x1, y0, y1, z0, z1):
    """White keys from one place to another; their picture's first row lies at the back."""
    return b(x0, y0, z0, x1, y1, z1, 'keys', up=('keys', (x0, 16 - (z1 - z0), x1, 16)), north=('keys', (16 - x1, 16 - (y1 - y0), 16 - x0, 16)))


def sharps(y0, y1, z0, z1):
    return [b(x - .75, y0, z0, x + .75, y1, z1, 'ink') for x in (3.5, 7.5, 9.5, 11.5)]


PIANO = [b(1, 0, 8, 15, 10.5, 14, 'bluewood_upright', north='front_toy_piano'), slab(1, 10.5, 7, 15, 12, 14, 'bluewood'), slab(1, 4, 2, 15, 5.5, 8, 'bluewood'),
         b(1, 5.5, 2, 2, 7.5, 8, 'bluewood_upright'), b(14, 5.5, 2, 15, 7.5, 8, 'bluewood_upright'), b(1.5, 0, 2.5, 3, 4, 4, 'bluewood_upright'), b(13, 0, 2.5, 14.5, 4, 4, 'bluewood_upright')]
put('toy_piano', PIANO + [ivories(2, 14, 5.5, 6.5, 2, 8)] + sharps(6.5, 7.25, 4.5, 8),
    PIANO + [ivories(2, 4, 5.5, 6.5, 2, 8), ivories(4, 6, 5.5, 6, 2.5, 8), ivories(6, 14, 5.5, 6.5, 2, 8)] + sharps(6.5, 7.25, 4.5, 8))


def rocking(z, dip):
    """The horse on its rockers, looking north; `z` how far it has gone, `dip` how far its head is down and its tail and mane up."""
    head = 11.25 - dip
    return [b(2, 0, 5 + z, 4, 1, 13 + z, 'bluewood'), b(12, 0, 5 + z, 14, 1, 13 + z, 'bluewood'), b(2, 1, 3 + z, 4, 2, 15 + z, 'bluewood'), b(12, 1, 3 + z, 14, 2, 15 + z, 'bluewood'),
            slab(3, 2, 5.5 + z, 13, 3, 14.25 + z, 'bench')] + \
           [b(x, 3, q + z, x + 1.5, 8, q + 1.5 + z, 'oak_upright') for x in (5.75, 8.75) for q in (6.5, 12)] + \
           [b(5.5, 7, 6.25 + z, 10.5, 11, 13.75 + z, 'oak'), b(5.25, 8.5, 8.75 + z, 10.75, 11.5, 11.75 + z, 'paint_red', sides='saddle', up='saddle'),
            b(6.5, 9.5 - dip, 6 + z, 9.5, 13.5 - dip, 8.5 + z, 'oak_upright'), b(6.75, head, 3 + z, 9.25, head + 2.75, 7 + z, 'oak', west=('horse', (0, 0, 4, 2.75)), east=('horse', (4, 0, 0, 2.75)), north=('horse', (4.25, 0, 6.75, 2.75))),
            b(6.75, head + 2.75, 6 + z, 7.5, 15 - dip, 6.75 + z, 'oak'), b(8.5, head + 2.75, 6 + z, 9.25, 15 - dip, 6.75 + z, 'oak'),
            b(7.25, 11.5 - dip, 7 + z, 8.75, 15 if dip else 14.25, (9.5 if dip else 9) + z, 'nursery_linen'), b(7.25, 5 + dip, 13.75 + z, 8.75, 10.5 + dip, 15 + z, 'nursery_linen')]


put('rocking_horse', rocking(0, 0), rocking(-2, 1))


# ---------------------------------------------------------------- sewing, drawing and modeling
put('sewing_basket', [b(2.5, 0, 2.5, 13.5, 6, 13.5, 'wicker'), b(2, 6, 2, 14, 7, 14, 'wicker_rim'), b(2.5, 7, 2.5, 13.5, 8, 13.5, 'wicker', up='basket_lid'), b(6.5, 8, 6.5, 9.5, 9, 9.5, 'paint_red')],
    [b(2.5, 0, 2.5, 13.5, 1, 13.5, 'wicker'), b(2.5, 1, 2.5, 13.5, 6, 3.5, 'wicker'), b(2.5, 1, 12.5, 13.5, 6, 13.5, 'wicker'), b(2.5, 1, 3.5, 3.5, 6, 12.5, 'wicker'), b(12.5, 1, 3.5, 13.5, 6, 12.5, 'wicker'),
     b(2, 6, 2, 14, 7, 3, 'wicker_rim'), b(2, 6, 13, 14, 7, 14, 'wicker_rim'), b(2, 6, 3, 3, 7, 13, 'wicker_rim'), b(13, 6, 3, 14, 7, 13, 'wicker_rim'),
     b(2.5, 7, 13, 13.5, 15, 14, 'wicker', north='basket_lining'), b(3.5, 1, 3.5, 12.5, 4.5, 12.5, 'linen', up='basket_inside'),
     b(4, 4.5, 4, 7, 8, 7, 'thread', up=REEL), b(9, 4.5, 4.5, 12, 7, 7.5, 'paint_red', up=REEL)])


def legs_of(wood, high, wide=2, rail=0, drop=2):
    """The legs of a table set in a little from its edge, and the rails between them if it has some."""
    near, far = 1, 15 - wide
    parts = [b(x, 0, z, x + wide, high, z + wide, wood + '_upright') for x in (near, far) for z in (near, far)]
    if rail:
        parts += [b(near + wide, high - rail, 1.5, far, high, 2.5, wood), b(near + wide, high - rail, 13.5, far, high, 14.5, wood), b(1.5, high - rail, near + wide, 2.5, high, far, wood),
                  b(13.5, high - rail, near + wide, 14.5, high, far, wood)]
    return parts


put('craft_bench', [slab(0, 14, 0, 16, 16, 16, 'bench', up='bench_mat')] + legs_of('bench', 14, rail=2) + [b(1.5, 3, 3, 2.5, 4, 13, 'bench'), b(13.5, 3, 3, 14.5, 4, 13, 'bench'), b(2.5, 3, 7.5, 13.5, 4, 8.5, 'bench'),
    b(4, 9.5, .5, 9, 13.5, 1.5, 'oak'), b(6, 11, 0, 7, 12, .5, 'iron'), b(3.5, 11.25, 0, 6, 11.75, .5, 'iron'), b(7, 11.25, 0, 9.5, 11.75, .5, 'iron')])
put('drafting_board', [slab(1, 0, 1, 15, 1.25, 15, 'bench'), b(2.5, 1.25, 2, 13.5, 1.5, 13.5, 'card', up=('drafting', (13.5, 13.5, 2.5, 2))),
                       b(1, 1.25, 5, 2, 2.5, 11, 'oak'), b(2, 1.5, 7.25, 14.5, 2, 8.75, 'bench'), b(4, 1.5, 3, 9, 2, 3.75, 'paint_yellow'), b(11, 1.5, 3, 12.5, 2.25, 4, 'paint_red')])
TRAY = [b(1, 0, 1, 15, .75, 15, 'bench'), slab(1, .75, 1, 15, 2, 2, 'bench'), slab(1, .75, 14, 15, 2, 15, 'bench'), slab(1, .75, 2, 2, 2, 14, 'bench'), slab(14, .75, 2, 15, 2, 14, 'bench'),
        b(2.5, .75, 2.5, 4.5, 1.25, 13.5, 'iron', up=('ruler', (0, 2.5, 2, 13.5))), b(10, .75, 9.5, 13, 3.5, 12.5, 'blue_enamel', up=JUG), b(11, 3.5, 10.5, 12, 5, 11.5, 'oak'),
        b(7.5, .75, 3, 12.5, 3, 7, 'card', north=('model_wall', (1, 0, 6, 2.25)), south=('model_wall', (1, 0, 6, 2.25)), east=('model_wall', (0, 0, 4, 2.25)), west=('model_wall', (0, 0, 4, 2.25)), up='model_floor')]
KNIFE = [b(6, .75, 9, 7, 1.75, 13, 'oak'), b(6.25, .75, 6, 6.75, 1.25, 9, 'iron')]
put('model_tools', TRAY + KNIFE + [b(8, .75, 8, 9, 1.25, 13.5, 'paint_red')],
    TRAY + KNIFE + [b(7, 3, 2.75, 13, 4, 7.25, 'paint_red'), b(7, 4, 3.75, 13, 5, 6.25, 'paint_red')])


# ---------------------------------------------------------------- music
SPINET = [b(0, 3, 9, 16, 14, 16, 'darkwood_upright', north='spinet_front', up='spinet_strings'), slab(0, 7.5, 1, 16, 9, 9, 'darkwood'), b(0, 9, 1, 2, 11, 9, 'darkwood_upright'), b(14, 9, 1, 16, 11, 9, 'darkwood_upright'),
          b(.5, 0, 1.5, 2.5, 7.5, 3.5, 'darkwood_upright'), b(13.5, 0, 1.5, 15.5, 7.5, 3.5, 'darkwood_upright'), b(.5, 0, 12, 2.5, 3, 15, 'darkwood_upright'), b(13.5, 0, 12, 15.5, 3, 15, 'darkwood_upright'),
          b(4, 11, 8.25, 12, 15, 8.75, 'score', north=('score', (4, 0, 12, 4)))]
put('usher_spinet', SPINET + [ivories(2, 14, 9, 10, 2, 9), slab(0, 14, 8.75, 16, 16, 16, 'darkwood')] + sharps(10, 10.75, 5, 9),
    SPINET + [ivories(2, 12, 9, 10, 2, 9), ivories(12, 14, 9, 9.5, 2.5, 9), slab(0, 14, 14, 16, 16, 16, 'darkwood')] + sharps(10, 10.75, 5, 9))
WAX = [(3, 4, 4.5), (6.5, 4, 3.5), (10, 4, 4.5), (3, 8.5, 3.5), (10, 8.5, 4.5)]
put('cylinder_cabinet', [slab(0, 14, 0, 16, 16, 16, 'crimson_walnut_plain')] + legs_of('crimson_walnut_plain', 14) + [b(3, 11, 1.5, 13, 14, 14.5, 'crimson_walnut_plain', north='front_cylinders'), b(7.5, 12, 1, 8.5, 13, 1.5, BRASS),
    slab(1.5, 4, 1.5, 14.5, 5, 14.5, 'crimson_walnut_plain')] + [b(x, 5, z, x + 3, 5 + high, z + 3, 'cylinder_box', sides=('cylinder_box', (0, 5, 3, 5 + high)), up=REEL) for x, z, high in WAX])
put('cylinder_horn', [slab(2, 0, 5, 14, 1, 14, 'darkwood'), b(2.5, 1, 5.5, 13.5, 4, 13.5, 'darkwood', sides='horn_case'), b(4, 4.5, 9, 12, 6.5, 11, 'ink', sides='wax', caps='wax'), b(3, 4, 9.25, 4, 6, 10.75, BRASS), b(12, 4, 9.25, 13, 6, 10.75, BRASS),
                      b(7.25, 6.5, 9.25, 8.75, 8.5, 10.75, 'iron'), b(7, 8.5, 8.5, 9, 10.5, 11, BRASS), b(6, 7.5, 6.5, 10, 11.5, 8.5, BRASS), b(5, 6.5, 5, 11, 12.5, 6.5, BRASS, north='horn_mouth'),
                      b(4, 12.5, 3, 12, 13.5, 5, BRASS), b(4, 5.5, 3, 12, 6.5, 5, BRASS), b(4, 6.5, 3, 5, 12.5, 5, BRASS), b(11, 6.5, 3, 12, 12.5, 5, BRASS)])
put('folding_music_stand', [b(7.25, 0, 4, 8.75, 1, 12, 'iron'), b(3, 0, 8.25, 13, 1, 9.75, 'iron'), b(7.25, 1, 8.25, 8.75, 9, 9.75, 'iron'), b(6.75, 5, 7.75, 9.25, 6, 10.25, BRASS),
                            slab(2, 9, 7, 14, 10, 10, 'darkwood'), b(2, 10, 9, 14, 15, 10, 'darkwood', north='darkwood_inside'),
                            b(3, 10, 8.5, 7.75, 14.5, 9, 'score', north=('score', (8, 0, 12.75, 4.5))), b(8.25, 10, 8.5, 13, 14.5, 9, 'score', north=('score', (1, 0, 5.75, 4.5)))])
MUSIC = [b(2, 0, 3, 14, .75, 13, 'darkwood'), b(2.5, .75, 3.5, 13.5, 4, 12.5, 'darkwood', sides='music_side', up='music_works')]
put('parlour_music_box', MUSIC + [slab(2, 4, 3, 14, 5.25, 13, 'darkwood'), b(3.5, 5.25, 4.5, 12.5, 6, 11.5, 'oak', up='music_lid')],
    MUSIC + [b(2, 4, 3, 14, 5, 4, 'darkwood'), b(2, 4, 12, 14, 5, 13, 'darkwood'), b(2, 4, 4, 3, 5, 12, 'darkwood'), b(13, 4, 4, 14, 5, 12, 'darkwood'), b(2, 5, 12, 14, 13, 13, 'darkwood', north='music_inside'),
             b(4, 4, 8, 12, 5.75, 10, BRASS, sides='music_cylinder', caps='music_cylinder'), b(4, 4, 5.5, 12, 4.5, 7.5, 'iron', up='music_comb')])


# ---------------------------------------------------------------- desks and what lies on them
put('dictation_desk', [slab(0, 14, 0, 16, 16, 16, 'confession_oak_plain')] + legs_of('confession_oak_plain', 14, rail=3) + [b(4, 11.25, 1, 12, 13.75, 1.5, 'confession_oak_plain', north='front_desk'), b(7, 12, .5, 9, 13, 1, BRASS)])
put('ink_set', [slab(1, 0, 2, 15, 1, 14, 'darkwood'), b(2, 1, 3, 9, 1.25, 13, 'paper', up=('paper', (9, 13, 2, 3))), b(11, 1, 3.5, 14, 3, 6.5, 'glass_blue'), b(11.75, 3, 4.25, 13.25, 4, 5.75, BRASS),
                b(11, 1, 9, 14, 2.5, 12, BRASS), b(9.75, 1, 4, 10.5, 1.75, 12, 'bench')])
BELL = [slab(4, 0, 4, 12, 1, 12, 'darkwood')] + [b(x0, y0, z0, x1, y1, z1, BRASS, sides='bell') for x0, y0, z0, x1, y1, z1 in (
    (4.5, 1, 5.5, 11.5, 1.75, 10.5), (5.5, 1, 4.5, 10.5, 1.75, 11.5), (5, 1.75, 6, 11, 3, 10), (6, 1.75, 5, 10, 3, 11), (6, 3, 6, 10, 3.75, 10))]
put('desk_bell', BELL + [b(7.25, 3.75, 7.25, 8.75, 5, 8.75, 'iron')], BELL + [b(7.25, 3.25, 7.25, 8.75, 4, 8.75, 'iron')])


# ---------------------------------------------------------------- cases and machines
put('watchroom_tripod_case', [b(1, 0, 3.5, 15, 2.5, 13, 'bluewood', north='case_front'), slab(1, 2.5, 3.5, 15, 4.5, 13, 'bluewood')] + [b(x, 1.75, 3, x + 1.5, 3.25, 3.5, BRASS) for x in (3, 11.5)] + [b(6, 1, 3, 10, 2, 3.5, 'darkwood')]
    + [b(x, 4.5, 3.5, x + 1, 5, 13, 'darkwood') for x in (3.25, 11.75)],
    [b(1, 0, 3.5, 15, 1, 13, 'bluewood'), slab(1, 1, 3.5, 15, 3, 4.5, 'bluewood'), slab(1, 1, 12, 15, 3, 13, 'bluewood'), slab(1, 1, 4.5, 2, 3, 12, 'bluewood'), slab(14, 1, 4.5, 15, 3, 12, 'bluewood'),
     b(2, 1, 4.5, 14, 2, 12, 'rubber'), b(1, 3, 12, 15, 14, 13, 'bluewood', north='case_lining'), b(6, 1, 3, 10, 2, 3.5, 'darkwood')]
    + [b(4, 2, z, 10.5, 3.25, z + 1.25, 'bench') for z in (5, 7.5, 10)] + [b(2.5, 2, z, 4, 3.25, z + 1.25, BRASS) for z in (5, 7.5, 10)]
    + [b(10.5, 2, 4.75, 13.25, 4.25, 11.5, 'ink'), b(11.25, 4.25, 7.5, 12.5, 5, 8.75, BRASS)])
put('watchroom_tape', [b(1, 0, 2, 15, 2.25, 14, 'bluewood', north='tape_side'), slab(1, 2.25, 2, 15, 3.5, 14, 'bluewood'), b(6, 3.5, 7, 10, 4, 9, 'darkwood')],
    [b(1, 0, 2, 15, 3, 14, 'bluewood', north='tape_side', up='tape_deck'), b(1.5, 3, 13, 14.5, 13, 14, 'bluewood', north='tape_lid')]
    + [b(x, 3, 7, x + 5, 3.75, 12, 'rubber', up='tape_deck') for x in (2, 9)] + [b(x, 3.75, 9, x + 1, 4.25, 10, 'enamel') for x in (4, 11)])
SORTER = [b(1, 0, 1, 15, 2, 15, 'bluewood'), slab(1, 2, 1, 15, 2.5, 2, 'bluewood'), slab(1, 2, 14, 15, 2.5, 15, 'bluewood'), slab(1, 2, 2, 2, 2.5, 14, 'bluewood'), slab(14, 2, 2, 15, 2.5, 14, 'bluewood')]
put('karen_slide_sorter', SORTER + [b(2, 2, 2, 14, 2.25, 14, 'slides_off')], SORTER + [b(2, 2, 2, 14, 2.25, 14, 'slides_on')])


# ---------------------------------------------------------------- the table laid
put('holiday_crockery', [b(1, 0, 2, 15, .75, 14, 'blue_enamel', up='crock_tray'), b(2, .75, 6.5, 8, 2.75, 12.5, 'plates', up=PLATE), b(2.5, 2.75, 7, 7.5, 4, 12, 'enamel', up=BOWL),
                         b(9.5, .75, 8.5, 13.5, 4.5, 12.5, 'blue_enamel'), b(10, 4.5, 9, 13, 7, 12, 'blue_enamel', up=JUG), b(13.5, 2, 10, 14.25, 5.5, 11, 'blue_enamel'), b(10.75, 6, 8.25, 12.25, 6.75, 9, 'blue_enamel'),
                         cup(9.5, .75, 3.5), cup(5, .75, 2.75)])
put('tea_service', [b(1, 0, 2, 15, .75, 14, BRASS, up='tray'), b(5, .75, 7.5, 10, 5, 12.5, 'blue_enamel', sides='pot'), b(6, 5, 8.5, 9, 6.25, 11.5, 'blue_enamel'), b(7, 6.25, 9.5, 8, 7, 10.5, BRASS),
                    b(3.5, 2, 9.5, 5, 3, 10.5, 'blue_enamel'), b(2.75, 3, 9.5, 3.75, 5, 10.5, 'blue_enamel'), b(10, 3.5, 9.5, 11.5, 4.25, 10.5, 'blue_enamel'), b(10.75, 1.75, 9.5, 11.5, 3.5, 10.5, 'blue_enamel'),
                    b(2.5, .75, 2.75, 6.5, 1.25, 6.75, 'enamel'), cup(3, 1.25, 3.25, 2), b(9, .75, 2.75, 13, 1.25, 6.75, 'enamel'), cup(9.5, 1.25, 3.25, 2)])


# ---------------------------------------------------------------- the camp
PACK = [b(3, 0, 1, 13, 4.5, 3, 'camp_canvas', north='pack_pocket')]
put('camp_kit', [b(1, 0, 3, 15, 7, 15, 'camp_canvas', north='pack_front')] + PACK + [b(1.5, 7, 6.5, 14.5, 9, 12.5, 'blanket', sides='blanket_side')],
    [b(1, 0, 3, 15, 7, 15, 'camp_canvas', north='pack_front', up='pack_open')] + PACK + [b(1.5, 7, 14, 14.5, 15, 15, 'camp_canvas', north='pack_flap'), b(8.5, 7, 8, 13.5, 9.5, 13, 'linen', sides='folds'),
     cup(3.5, 7, 5, 3), b(6.5, 7.75, 6, 7.5, 9.25, 7, 'enamel'), b(3, 7, 9.5, 7.5, 8.5, 13, 'paint_red', sides='folds')])
put('camp_worktable', [slab(0, 14, 0, 16, 16, 16, 'camp_canvas')] + legs_of('oak', 14) + [b(1.5, 4, 3, 2.5, 6, 13, 'oak'), b(13.5, 4, 3, 14.5, 6, 13, 'oak'), b(3, 12, 1.5, 13, 14, 2.5, 'oak'), b(3, 12, 13.5, 13, 14, 14.5, 'oak')])
put('kitchen_worktable', [slab(0, 14, 0, 16, 16, 16, 'enamel')] + legs_of('oak', 14, rail=2))
put('seance_sideboard', [slab(0, 14, 0, 16, 16, 16, 'darkwood'), b(0, 3, 1, 16, 14, 16, 'darkwood_upright', north='front_sideboard')] + [b(x, 0, z, x + 2, 3, z + 2, 'darkwood_upright') for x in (1, 13) for z in (2, 13)]
    + [b(x, 8, 0, x + 1, 9, 1, BRASS) for x in (6, 9)])


# ---------------------------------------------------------------- what hangs on the walls
def hung(frame, picture, wide):
    """A picture let into the four sides of its frame."""
    far = 16 - wide
    return [b(0, far, 13.5, 16, 16, 16, frame), b(0, 0, 13.5, 16, wide, 16, frame), b(0, wide, 13.5, wide, far, 16, frame), b(far, wide, 13.5, 16, far, 16, frame), b(wide, wide, 14.5, far, far, 16, picture)]


put('model_plan', hung('frame_bench', 'model_plan', 1))
put('usher_portrait', hung('frame_gilt', 'usher_portrait', 2))
put('hill_height_marks', hung('frame_dark', 'height_marks', 1))
put('karen_noticeboard', hung('frame_dark', 'karen_board', 1))
put('crimson_coat_hook', [slab(1, 10, 14.5, 15, 13, 16, 'crimson_walnut_plain')] + [q for x in (2.5, 7.5, 12.5) for q in (b(x, 11, 11, x + 1, 12, 14.5, BRASS), b(x, 12, 10, x + 1, 13, 11, BRASS))]
    + [b(10.75, 1, 11.25, 14.25, 10, 14, 'coat_sleeve', north='coat'), b(10, 4, 11.75, 10.75, 9.5, 13.75, 'coat_sleeve'), b(14.25, 4, 11.75, 15, 9.5, 13.75, 'coat_sleeve'), b(11.25, 10, 12, 13.75, 11, 14, 'coat_sleeve', north='coat')])


# ---------------------------------------------------------------- the cabin
put('cabin_table', [b(0, 13, 0, 16, 16, 16, 'cabin_planks', sides='cabin_planks_edge')] + [b(x, 0, z, x + 3, 13, z + 3, 'cabin_bark') for x in (1, 12) for z in (1, 12)] + [b(2, 4, 7, 14, 6, 9, 'cabin_bark')])
SEAT = [b(1, 6, 2, 15, 9, 14, 'cabin_planks', **{side: ('cabin_planks_edge', (1, 0, 15, 3)) for side in SIDES})] + [b(x, 0, z, x + 3, 6, z + 3, 'cabin_bark') for x in (1, 12) for z in (2, 11)]
put('cabin_stool', SEAT)
put('cabin_chair', SEAT + [b(x, 9, 12, x + 3, 16, 15, 'cabin_bark', up=('log_end', (6, 6, 9, 9))) for x in (1, 12)] + [b(4, 13, 12.75, 12, 15.5, 14.25, 'cabin_planks_plain'), b(4, 10, 12.75, 12, 12, 14.25, 'cabin_planks_plain')])
# The fern: a clay pot, and its fronds in thin sheets with open air between the leaves: two that cross in the middle, four that hang round them, one from above.
ALONG, ACROSS = dict(east=None, west=None, caps=None), dict(north=None, south=None, caps=None)
put('cabin_fern', [b(4.5, 0, 4.5, 11.5, 4, 11.5, 'pot_clay'), b(4, 4, 4, 12, 6, 12, 'pot_clay', up='pot_soil'),
                   b(3, 6, 7.75, 13, 14, 8.25, 'fern_leaf', **ALONG), b(7.75, 6, 3, 8.25, 14, 13, 'fern_leaf', **ACROSS), b(3, 11, 3, 13, 11.5, 13, 'fern_top', sides=None),
                   b(5, 7, 4.5, 11, 12, 5, 'fern_near', **ALONG), b(5, 7, 11, 11, 12, 11.5, 'fern_near', **ALONG), b(4.5, 7, 5, 5, 12, 11, 'fern_near', **ACROSS), b(11, 7, 5, 11.5, 12, 11, 'fern_near', **ACROSS)])


# ---------------------------------------------------------------- the workshop's benches
# 0.4.839: a workbench several cells long stands on the legs of its ends or corners. Each cell had had four of its own.
TOP = [slab(0, 14, 0, 16, 16, 16, 'bench', up='bench_top')]
MAT = [slab(0, 14, 0, 16, 15.8, 16, 'bench'), b(1.5, 15.8, 1.5, 14.5, 16, 14.5, 'cutting_mat')]
put('bench_end', TOP + [b(1, 0, 1, 3, 14, 3, 'bench_upright'), b(13, 0, 1, 15, 14, 3, 'bench_upright'), b(3, 11, 1, 13, 14, 2, 'bench'), b(1, 11, 3, 2, 14, 16, 'bench'), b(14, 11, 3, 15, 14, 16, 'bench')])
put('bench_middle', MAT + [b(1, 11, 0, 2, 14, 16, 'bench'), b(14, 11, 0, 15, 14, 16, 'bench')])
put('bench_corner', TOP + [b(1, 0, 1, 3, 14, 3, 'bench_upright'), b(3, 11, 1, 16, 14, 2, 'bench'), b(1, 11, 3, 2, 14, 16, 'bench')])
put('bench_edge', MAT + [b(0, 11, 1, 16, 14, 2, 'bench')])
# 0.4.839: where two runs of open trapdoors stand along two walls for a wainscot, the corner between them: a panel on either wall, in the game's own picture.
put('panel_corner', [b(0, 0, 13, 16, 16, 16, 'minecraft:dark_oak_trapdoor'), b(13, 0, 0, 16, 16, 13, 'minecraft:dark_oak_trapdoor')])


# ---------------------------------------------------------------- the lot's bin: one steel bin two cells long, hollow, a rubber lid over each half
for name, left in (('dumpster_left', True), ('dumpster_right', False)):
    x0, x1 = (1, 16) if left else (0, 15)
    end, top, pocket = ((1, 2.5), (0, 2.5), (0, 1)) if left else ((13.5, 15), (13.5, 16), (15, 16))
    walls = [b(x0, 2, 1, x1, 3, 15, 'bin_steel'), b(x0, 3, 1, x1, 12, 2.5, 'bin_steel', north='bin_front' if left else 'bin_front_rust'), b(x0, 3, 13.5, x1, 12, 15, 'bin_steel', south='bin_front'),
             b(end[0], 3, 2.5, end[1], 12, 13.5, 'bin_steel'), b(0, 12, 0, 16, 14, 2.5, 'bin_steel', sides='bin_rim'), b(0, 12, 13.5, 16, 14, 15, 'bin_steel', sides='bin_rim'),
             b(top[0], 12, 2.5, top[1], 14, 13.5, 'bin_steel', sides='bin_rim'), b(pocket[0], 6, 4, pocket[1], 9, 12, 'iron')] + [b(x, 0, z, x + 3, 2, z + 2, 'rubber') for x in (2, 11) for z in (2, 12)]
    bags = [b(3, 3, 4, 9, 9, 10, 'bag'), b(9.5, 3, 7, 15, 11, 12.5, 'carton'), b(10, 3, 3, 15, 7.5, 6.5, 'bag')] if left else [b(1, 3, 3.5, 7, 7, 9, 'carton'), b(2, 3, 9, 8, 10, 13, 'bag'), b(7.5, 3, 4, 13, 10.5, 11, 'bag')]
    put(name, walls + [b(0, 14, .5, 16, 16, 16, 'bin_lid', up='bin_lid_top', sides='bin_lid_edge'), b(5, 14.5, 0, 11, 15.25, .5, 'iron')], walls + [b(0, 3, 15, 16, 16, 16, 'bin_lid')] + bags)


# ================================================================ writing it down
OUT = {}
ASKED = {'photo'}  # 0.4.843: the pictures some model asks for, and the photograph, which is on no piece now but keeps its name.
def at(name):
    return name.replace(':', ':block/') if ':' in name else P + name


def model(kind, parts):
    """One state of a kind as a block model. The bits that fly when it is hit are of its first box."""
    textures, elements = {}, []
    for box in parts:
        x0, y0, z0, x1, y1, z1 = box[:6]; mat, own = box[6:]
        assert 0 <= x0 < x1 <= 16 and 0 <= y0 < y1 <= 16 and 0 <= z0 < z1 <= 16, (kind, box)
        faces = {}
        for side, uv in lies(*box[:6]).items():
            picture = own.get(side, own.get('sides' if side in SIDES else 'caps', mat))
            if picture is None:
                continue
            face = {}
            if isinstance(picture, tuple):
                picture, uv = picture[0], list(picture[1])
            if picture.startswith('minecraft:'):
                # As the game's own trapdoor of dark oak wears it when it stands open: upright on its sides, and the last three rows along its edges.
                if side not in SIDES:
                    long = max(x1 - x0, z1 - z0); uv = [0, 16, long, 13] if side == 'up' else [0, 13, long, 16]
                    if x1 - x0 < z1 - z0:
                        face['rotation'] = 90
            else:
                assert picture in PAINT, (kind, picture)
                ASKED.add(picture)
            key = picture.split(':')[-1]; textures[key] = at(picture)
            faces[side] = {'texture': '#' + key, 'uv': uv, **face, **({'cullface': side} if kind in SURFACES else {})}
        elements.append({'from': [x0, y0, z0], 'to': [x1, y1, z1], 'faces': faces})
    first = parts[0][6]
    return {**({'render_type': 'minecraft:cutout'} if kind in SEEN_THROUGH else {}), 'ambientocclusion': True, 'textures': {**dict(sorted(textures.items())), 'particle': at(first)}, 'elements': elements}


def write_model(name, obj):
    text = flicker.dumps(obj, separators=(',', ':'))
    assert len(json.loads(text).get('elements', [])) == len(obj.get('elements', [])), f'{name} has sides in one plane, move the boxes: {flicker.fights(obj["elements"])}'
    OUT[A / f'models/block/interiors/{name}.json'] = text + '\n'


def look(kind, picture, of=None):
    """A kind's model with another picture in the place of one it has; a surface has only the one, of its own name."""
    of = of or kind; name = picture if of == kind else kind + picture[len(of):]
    if picture != of:
        ASKED.add(picture)
        write_model(name, {'parent': P + kind, 'textures': {of: P + picture, **({'particle': P + picture} if of == kind else {})}})
    return P + name


java = ['package io.github.knaitoe.theoldesthouse.labyrinth;', '/** Generated by tools/draw_vignette_interiors.py; mesh and collision share cuboids. */', 'final class VignetteInteriorGeometry {',
        ' static double[][] boxes(VignetteInteriorBlock.Kind kind,boolean active){return switch(kind){']
TURNED = {'karen_cork'}
LOOK_OF = {'karen_noticeboard': 'karen_board', 'bench_end': 'bench_top', 'bench_corner': 'bench_top'}
SEEN_THROUGH = {'cabin_fern'}
variants = {}
for name, (unused, used) in M.items():
    for active, parts in ((False, unused), (True, used if used is not None else unused)):
        own = name + ('_active' if active and used is not None else '')
        write_model(own, model(name, parts))
        for facing, turn in (('north', 0), ('east', 90), ('south', 180), ('west', 270)):
            drawn = [{'model': look(name, picture, LOOK_OF.get(name)), **({'y': y} if y else {}), 'weight': weight} for picture, weight in LOOKS.get(name, ()) for y in ((0, 90, 180, 270) if name in TURNED else (turn,))]
            variants[f'active={str(active).lower()},facing={facing},kind={name}'] = drawn if len(drawn) > 1 else {'model': P + own, **({'y': turn} if turn else {})}
    boxes = lambda parts: 'new double[][]{' + ','.join('{' + ','.join(str(c) for c in box[:6]) + '}' for box in parts) + '}'
    java.append(f' case {name.upper()} -> ' + (f'active?{boxes(used)}:{boxes(unused)}' if used is not None else boxes(unused)) + ';')
# The long window: the row by the facing, south the lowest, west the one over it, north and east the sky; the one lit window far off is the used state of the
# middle row.
for active in (False, True):
    for facing, row in (('south', 'low'), ('west', 'mid'), ('north', 'high'), ('east', 'high')):
        drawn = [{'model': look('workshop_panes', 'workshop_panes' if shape == 'wall' else f'workshop_panes_{row}_{shape}'), 'weight': w} for shape, w in PANES[row]]
        variants[f'active={str(active).lower()},facing={facing},kind=workshop_panes'] = {'model': look('workshop_panes', 'workshop_panes_mid_house')} if active and row == 'mid' else drawn
java += [' };}', '}']
OUT[ROOT / 'src/main/java/io/github/knaitoe/theoldesthouse/labyrinth/VignetteInteriorGeometry.java'] = '\n'.join(java) + '\n'
OUT[A / 'blockstates/vignette_interior.json'] = flicker.dumps({'variants': variants}, separators=(',', ':')) + '\n'
# Each wood has more drawings than its pieces need: only what is asked for is written.
for name, im in PAINT.items():
    if name not in ASKED:
        continue
    held = io.BytesIO(); im.save(held, format='PNG'); OUT[A / f'textures/block/interiors/{name}.png'] = held.getvalue()

block = ROOT / 'src/main/java/io/github/knaitoe/theoldesthouse/labyrinth/VignetteInteriorBlock.java'
if block.exists():
    body = block.read_text().split('enum Kind implements StringRepresentable {', 1)[1].split(';', 1)[0]
    assert set(re.findall(r'\b[A-Z][A-Z_]+\b', body)) == {n.upper() for n in M}, 'Unrendered or stale registry kind'

parser = argparse.ArgumentParser(); parser.add_argument('--check', action='store_true'); args = parser.parse_args(); bad = []
for path, value in OUT.items():
    data = value.encode() if isinstance(value, str) else value
    if args.check:
        if not path.exists() or path.read_bytes() != data:
            bad.append(str(path.relative_to(ROOT)))
    else:
        path.parent.mkdir(parents=True, exist_ok=True); path.write_bytes(data)
if bad:
    raise SystemExit('Stale interior assets: ' + ', '.join(bad))
print(f'{len(ASKED)} pixel tiles; {len(M)} kinds; {sum(used is not None for _, used in M.values())} usable fittings; mesh/collision parity checked.')

"""0.4.827, the living room of the elk and the fan (docs/FAN_ROOM_0_4_827.md): its own surfaces and fittings.

The room was dressed by passes that each added a little and knew nothing of one another: curtains on a wall with no window, a lone strip
of paper, the house's outside boards for walls. It is built whole now, in these. Sixteen pixels to a block, from fixed seeds.

Materials (elk_fan_<name>, each in several pictures the game picks among at random): the old trellis paper; the same with the baseboard
board along its foot; the same with the picture rail, plaster over it; the plaster, the cornice under the ceiling, the ceiling; the
floorboards; the chimney's brick, the same black with soot for the firebox; the hearth's tiles. The carpet is a block that knows which
part of the carpet it is (elk_fan_carpet, facing and part): plain pile in the middle, a bound border at its edges and corners.

Fittings (elk_fan_fitting, kind and stage), drawn facing north; what stands or hangs on a wall faces away from it:
- WINDOW: a pair of tall sash windows in the wall, night behind the panes. Stages 0 to 2 the left one's foot, middle and head as it is
  looked at, 3 to 5 the right one's.
- CURTAIN: one lined curtain drawn back beside the window: hem, folds and heading (0 to 2), and the other side's (3 to 5).
- ROD: the brass rod over the window between the two.
- MANTEL: a thick oak shelf over the fire on iron brackets: its left end, middle and right end (0 to 2).
- GRATE: the fire basket with its logs, burning low (animated). It is wider than its own cell.
- CASING: the oak boards round an opening in the wall: left side, right side, left corner, head, right corner (0 to 4).
- SCONCE: a brass wall lamp under a parchment shade.

--check verifies everything; --sheet PATH writes a contact sheet.
"""
from pathlib import Path
import argparse
import json
import math
import random
import flicker
from PIL import Image
import draw_cold_room_art as cold

ROOT = Path(__file__).resolve().parents[1]
A = ROOT / 'src/main/resources/assets/the_oldest_house'
NS = 'the_oldest_house:'
P = NS + 'block/elk_fan/'
new, fill, dot, line, shade, element = cold.new, cold.fill, cold.dot, cold.line, cold.shade, cold.element

PAPER, TRELLIS, PETAL, HEART = '#cbbb97', '#a3a88f', '#5d8482', '#a4543f'
PLASTER, OAK, BOARD, PILE, BOUND = '#cfc7b3', '#5a3f2a', '#80593a', '#5a5b5e', '#3c3d42'
BRICK, MORTAR, SOOT, TILE, GROUT = '#77493a', '#8f8475', '#2b2522', '#85523c', '#574c42'
LINEN, STRIPE, BRASS, IRON, NIGHT, PAINT = '#d3c9b2', '#6f7a4a', '#a88a48', '#33343a', '#0f1521', '#ddd6c4'


def mix(c1, c2, t):
    a, b = (cold.rgb(c) if isinstance(c, str) else c[:3] for c in (c1, c2))
    return '#%02x%02x%02x' % tuple(round(a[i] + (b[i] - a[i]) * t) for i in range(3))


# ------------------------------------------------------------------------------------------------ materials
def paper(v):
    # Buff paper faded by years of light: a trellis of one thin line, a four-petalled flower in each diamond. Worn in places (the line
    # breaks off), stained in one picture, its seam lifted from the plaster in another.
    im = new(PAPER, 82701, 2); rnd = random.Random(82710 + v)
    for i in range(16):
        for x, y in ((i, i), (15 - i, i)):
            if v and rnd.random() < .12:
                continue
            dot(im, x, y, mix(PAPER, TRELLIS, .62))
    for cx, cy in ((8, 0), (0, 8)):
        for dx, dy in ((0, -2), (0, 1), (-2, 0), (1, 0), (-1, -2), (-1, 1), (-2, -1), (1, -1)):
            dot(im, (cx + dx) % 16, (cy + dy) % 16, mix(PAPER, PETAL, .7 if (dx, dy) in ((0, -2), (-1, 1), (-2, -1), (1, 0)) else .48))
        for dx, dy in ((0, 0), (-1, -1), (-1, 0), (0, -1)):
            dot(im, (cx + dx) % 16, (cy + dy) % 16, mix(PAPER, HEART, .62 if dx == dy else .38))
    px = im.load()
    if v == 4:
        # An old leak: a brown tide mark, paler inside it.
        for y in range(16):
            for x in range(16):
                d = math.hypot((x - 9) / 5.2, (y - 7) / 6.4)
                if d < 1:
                    px[x, y] = shade(mix(px[x, y], '#8f7046' if d > .8 else '#b59a6c', .5 if d > .8 else .28), 0)
    if v == 5:
        # The seam, lifted: a sliver of bare plaster beside a curled edge that throws a little shadow.
        for y in range(3, 14):
            wide = 1 if y in (3, 4, 13) else 2 if y in (5, 6, 12) else 3
            for x in range(wide):
                px[x, y] = shade(PLASTER, rnd.randint(-5, 2))
            px[wide, y] = shade('#e2d6b8', rnd.randint(-3, 3)); px[wide + 1, y] = shade(mix(PAPER, '#6f6148', .55), 0)
    return im


def baseboard(v):
    # The paper down to a stained oak board along the floor, its top edge rounded and lit, scuffed along the foot.
    im = paper(v); rnd = random.Random(82730 + v)
    tone = {10: 26, 11: 8, 12: 0, 13: -3, 14: -6, 15: -20}
    for y in range(10, 16):
        for x in range(16):
            dot(im, x, y, shade(OAK, tone[y] + rnd.randint(-3, 3)))
    for x in range(16):
        dot(im, x, 9, mix(im.getpixel((x, 9)), '#5a4a34', .35))
    for _ in range(3):
        dot(im, rnd.randrange(16), rnd.choice((12, 13, 14)), shade(OAK, 34))
    return im


def rail(v):
    # The picture rail: plaster over it, an oak molding, the paper hung from under it.
    im = paper(v); rnd = random.Random(82750 + v)
    for y in range(5):
        for x in range(16):
            dot(im, x, y, shade(PLASTER, rnd.randint(-3, 2) - (6 if y == 4 else 0)))
    for y, k in ((5, 30), (6, 14), (7, 2), (8, -16)):
        for x in range(16):
            dot(im, x, y, shade(OAK, k + rnd.randint(-3, 3)))
    for x in range(16):
        dot(im, x, 9, mix(im.getpixel((x, 9)), '#4e402c', .45))
    return im


def plaster(v, base=PLASTER, seed=82770):
    im = Image.new('RGBA', (16, 16)); rnd = random.Random(seed + v)
    cloud = [[rnd.randint(-3, 3) for _ in range(4)] for _ in range(4)]
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), shade(base, cloud[y // 4][x // 4] + rnd.randint(-2, 2)))
    if v == 2:
        x, y = rnd.randrange(3, 13), 0
        while y < 13 and 0 <= x < 16:
            dot(im, x, y, mix(base, '#6f6552', .6)); y += 1; x += rnd.choice((-1, 0, 0, 1))
    return im


def cornice(v):
    # The top course: plaster, and under the ceiling a run plaster molding, lit on its round.
    im = plaster(v % 2, seed=82790); rnd = random.Random(82795 + v)
    for y, k in enumerate((-14, 4, 12, 14, 8, -4, -18)):
        for x in range(16):
            dot(im, x, y, shade(PLASTER, k + rnd.randint(-2, 2)))
    return im


def ceiling(v):
    return plaster(v, '#d8d1c0', 82800)


def boards(v):
    # Narrow old floorboards laid toward the window, four to a block, their ends staggered, darker along the joints.
    im = Image.new('RGBA', (16, 16)); rnd = random.Random(82820 + v)
    ends = [rnd.randrange(1, 15) if rnd.random() < .6 else -1 for _ in range(4)]
    tone = [rnd.randint(-9, 9) for _ in range(4)]; grain = [[rnd.choice((0, 0, -5, 4)) for _ in range(8)] for _ in range(4)]
    for x in range(16):
        b, col = x // 4, x % 4
        for y in range(16):
            k = tone[b] + rnd.randint(-2, 2) + (grain[b][y // 2] if col in (1, 2) else 0) + (-22 if col == 3 else 6 if col == 0 else 0)
            im.putpixel((x, y), shade(BOARD, k - (18 if y == ends[b] else 0)))
    for b in range(4):
        if ends[b] >= 0:
            dot(im, b * 4 + 1, (ends[b] + 2) % 16, shade(BOARD, -30))
    return im


def pile(v, seed=82840):
    im = Image.new('RGBA', (16, 16)); rnd = random.Random(seed + v)
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), shade(PILE, rnd.choice((-6, -3, 0, 0, 2, 5)) + (3 if (x + y) % 2 else 0)))
    return im


def carpet_edge(corner):
    # The carpet's bound border, along the picture's top (and down its right side at a corner): a dark band, a pale line within it.
    im = pile(7 + corner); rnd = random.Random(82850 + corner)
    for y in range(16):
        for x in range(16):
            d = min(y, 15 - x) if corner else y
            if d == 0:
                dot(im, x, y, shade(BOUND, -12 + rnd.randint(-2, 2)))
            elif d < 3:
                dot(im, x, y, shade(BOUND, rnd.randint(-3, 3)))
            elif d == 4:
                dot(im, x, y, shade('#8d8a80', rnd.randint(-5, 3)))
    return im


def brick(v, sooty=False):
    # Stretcher bond, four courses to a block. In the firebox the smoke has blackened it.
    im = Image.new('RGBA', (16, 16)); rnd = random.Random((82890 if sooty else 82870) + v); tones = {}
    for y in range(16):
        course = y // 4
        for x in range(16):
            along = (x + 4 * (course % 2)) % 16
            key = course, along // 8
            tones.setdefault(key, (rnd.randint(-13, 12), rnd.random() < .12))
            k, scorched = tones[key]
            if y % 4 == 3 or along % 8 == 7:
                c = shade(MORTAR, rnd.randint(-7, 4))
            else:
                c = shade(mix(BRICK, '#5b3a34', .6) if scorched else BRICK, k + rnd.randint(-4, 4) + (7 if y % 4 == 0 else 0))
            if sooty:
                c = shade(mix(c, SOOT, .74 + .06 * rnd.random()), 0)
            im.putpixel((x, y), c)
    return im


def tile(v):
    # Red quarry tiles, two to a side, one or two of them cracked or paler than the rest.
    im = Image.new('RGBA', (16, 16)); rnd = random.Random(82910 + v); tones = [rnd.randint(-10, 10) for _ in range(4)]
    for y in range(16):
        for x in range(16):
            t = tones[x // 8 + 2 * (y // 8)]; a, b = x % 8, y % 8
            im.putpixel((x, y), shade(GROUT, rnd.randint(-4, 4)) if a == 7 or b == 7 else shade(TILE, t + rnd.randint(-3, 3) + (8 if a == 0 or b == 0 else 0)))
    if v == 1:
        for i in range(6):
            dot(im, 1 + i, 9 + (i * 2) // 3, shade(GROUT, -6))
    return im


MATERIALS = {'paper': (paper, (26, 22, 18, 18, 1, 1)), 'baseboard': (baseboard, (3, 3, 2, 2)), 'rail': (rail, (3, 3, 2)), 'plaster': (plaster, (24, 24, 1)),
             'cornice': (cornice, (1, 1)), 'ceiling': (ceiling, (30, 30, 1)), 'boards': (boards, (1, 1, 1, 1)), 'brick': (brick, (1, 1, 1, 1)),
             'soot_brick': (lambda v: brick(v, True), (1, 1)), 'tile': (tile, (3, 1))}


# ------------------------------------------------------------------------------------------------ fittings' own pictures
def sash():
    im = new(PAINT, 82930, 2); rnd = random.Random(82931)
    for i in range(16):
        dot(im, i, 0, shade(PAINT, 12)); dot(im, i, 15, shade(PAINT, -22)); dot(im, 0, i, shade(PAINT, 8)); dot(im, 15, i, shade(PAINT, -16))
    for _ in range(4):
        dot(im, rnd.randrange(1, 15), rnd.randrange(1, 15), shade(PAINT, -34))
    return im


def night(top):
    # The dark outside the panes, a shade bluer toward the top; the room's one light is in it, small and far off.
    im = Image.new('RGBA', (16, 16)); rnd = random.Random(82940 + top)
    for y in range(16):
        for x in range(16):
            k = (10 if top else 4) - y // 3 + rnd.randint(-1, 1)
            im.putpixel((x, y), shade(NIGHT, k))
    for x, y in ((3, 13), (4, 12), (5, 11), (6, 10), (4, 13), (5, 12)):
        dot(im, x, y, shade(NIGHT, 20))
    if top:
        for x, y, c in ((10, 8, '#8a7a56'), (11, 8, '#c9b27a'), (11, 7, '#8a7a56'), (9, 8, '#3c3a34'), (12, 8, '#3c3a34'), (13, 7, '#2a2c30'), (8, 9, '#2a2c30')):
            dot(im, x, y, c)
    return im


def cloth(part, seed=82950):
    # Lined linen, cream with a moss stripe, hanging in folds: each fold lit along one side and dark in the crease beside it.
    im = Image.new('RGBA', (16, 16)); rnd = random.Random(seed + part)
    light = (-16, 2, 10, 12, 4, -10, -24, -6, 8, 12, 6, -4, -22, -4, 8, 2)
    stripe = {2: 1, 3: 1, 4: .7, 9: 1, 10: .8, 14: 1}
    for x in range(16):
        base = mix(LINEN, STRIPE, stripe.get(x, 0) * .9)
        for y in range(16):
            k = light[x] + rnd.randint(-2, 2) + (-4 if (y + x) % 5 == 0 else 0)
            if part == 0 and y >= 13:
                k += (-26, 4, -10)[y - 13]
            if part == 2 and y <= 6:
                k += (10, -14, 6, 2, -12, 0, 0)[y]
            im.putpixel((x, y), shade(base, k))
    return im


def flat(base, seed, spread=5, edge=0):
    im = new(base, seed, spread)
    if edge:
        for i in range(16):
            dot(im, i, 0, shade(base, edge)); dot(im, i, 15, shade(base, -edge))
    return im


def oak():
    # A thick old oak beam, its grain long, a check or two along it, the lower edge worn dark.
    im = new(OAK, 82970, 3); rnd = random.Random(82971)
    for y in range(16):
        k = rnd.choice((-9, -4, 0, 3, 7))
        for x in range(16):
            dot(im, x, y, shade(OAK, 10 + k + rnd.randint(-3, 3)))
    for y, x0, n in ((4, 2, 7), (10, 8, 6)):
        for x in range(x0, x0 + n):
            dot(im, x, y, shade(OAK, -24))
    return im


def bark():
    im = new('#4a3626', 82980, 5); rnd = random.Random(82981)
    for x in range(0, 16, 2):
        for y in range(16):
            if rnd.random() < .6:
                dot(im, x + rnd.randint(0, 1), y, shade('#4a3626', -18))
    for _ in range(9):
        x, y = rnd.randrange(16), rnd.randrange(16)
        dot(im, x, y, '#e0641e' if rnd.random() < .5 else '#f29a3a')
    return im


def ember():
    im = new('#39302c', 82990, 6); rnd = random.Random(82991)
    for _ in range(58):
        dot(im, rnd.randrange(16), rnd.randrange(16), rnd.choice(('#e2581a', '#f08c2e', '#a53514', '#f7bd58')))
    return im


def lampshade(top=False):
    # Parchment with the bulb behind it, brightest in the middle; seen from above, the bulb itself.
    im = Image.new('RGBA', (16, 16)); rnd = random.Random(82996 + top)
    for y in range(16):
        for x in range(16):
            d = max(abs(x - 7.5) / 3.5, abs(y - 4.5) / 3.5)
            im.putpixel((x, y), shade(mix('#fff0c0' if top else '#ffdf9c', '#b98a4a' if top else '#e0a95c', min(1, d * (1 if top else .7))), rnd.randint(-3, 3)))
    if not top:
        for x in range(16):
            for y in (2, 7):
                dot(im, x, y, '#a97a3e')
    return im


FRAMES = 16


def flames():
    # A low fire, sixteen pictures long, coming round to its first: five tongues that rise and sink each at a time of its own.
    strip = Image.new('RGBA', (16, 16 * FRAMES), (0, 0, 0, 0))
    tongues = [(2.2, 1.7, 5.5, 2, .1), (5.4, 1.9, 8.5, 1, .45), (8.4, 2.1, 10.5, 2, .8), (11.2, 1.8, 7.5, 1, .2), (13.9, 1.6, 5.0, 3, .6)]
    for f in range(FRAMES):
        t = f / FRAMES
        for x in range(16):
            top = 0
            for cx, w, h, n, ph in tongues:
                lean = .8 * math.sin(2 * math.pi * (t + ph)); high = h * (.72 + .28 * math.sin(2 * math.pi * (n * t + ph)))
                top = max(top, high * math.exp(-((x + .5 - cx - lean) / w) ** 2))
            top = int(round(top))
            for i in range(top):
                rise = i / max(1, top)
                c = '#fff0b4' if rise < .22 and top > 5 else '#ffd257' if rise < .5 else '#f7922c' if rise < .8 else '#d0481c'
                strip.putpixel((x, 16 * f + 15 - i), shade(c, 0))
        # A spark or two let go of the tallest tongue.
        for k in range(2):
            s = (t * 2 + k * .5) % 1
            x, y = int(8.4 + 2.2 * math.sin(2 * math.pi * (t + k * .37))), int(15 - 10 - 5 * s)
            if s < .7 and y >= 0:
                strip.putpixel((x, 16 * f + y), shade('#f7922c' if s < .4 else '#b8401a', 0))
    return strip


def textures():
    out = {'sash': sash(), 'night': night(0), 'night_top': night(1), 'rod': flat(BRASS, 82960, 6, 22), 'oak': oak(), 'iron': flat(IRON, 82961, 4, 12),
           'bark': bark(), 'ember': ember(), 'shade': lampshade(), 'shade_top': lampshade(True), 'flames': flames(), 'hem': cloth(0), 'folds': cloth(1), 'heading': cloth(2),
           'carpet_edge': carpet_edge(0), 'carpet_corner': carpet_edge(1)}
    for v in range(3):
        out[f'carpet_{v}'] = pile(v)
    for name, (draw, weights) in MATERIALS.items():
        for v in range(len(weights)):
            out[f'{name}_{v}'] = draw(v)
    return {f'block/elk_fan/{k}.png': im for k, im in out.items()}


# ------------------------------------------------------------------------------------------------ models
def model(elements, names, particle, render='minecraft:cutout'):
    return {'ambientocclusion': False, 'textures': {**{k: P + v for k, v in names.items()}, 'particle': P + particle}, 'elements': elements, 'render_type': render}


def window(stage):
    # One cell of the pair. Looked at from the room (the north) the left window has the high x. A casing proud of the paper all round
    # the pair, the sashes back in the wall, the panes behind them.
    right, row = stage >= 3, stage % 3
    out, inn = ((0, 2), (15, 16)) if right else ((14, 16), (0, 1))
    glass = (2, 15) if right else (1, 14)
    bottom, top = (2 if row == 0 else 0), (14 if row == 2 else 16)
    e = [element([out[0], 0, -.75], [out[1], 16, 6], {'all': 'p'}), element([inn[0], bottom, 1], [inn[1], top, 6], {'all': 'p'}),
         element([glass[0], bottom, 5], [glass[1], top, 6], {'north': 'g'}),
         # The plaster and brick the window is let into, for anything that sees the cell from behind.
         element([0, 0, 6], [16, 16, 16], {'all': 'p'})]
    if row == 0:
        e += [element([0, 0, -2], [16, 1.5, 5], {'all': 'p'}), element([glass[0], 1.5, 3], [glass[1], 3.5, 5], {'all': 'p'})]
    if row == 1:
        e += [element([glass[0], 7, 2.5], [glass[1], 8.5, 5], {'all': 'p'}), element([7, 8.5, 2.5], [9, 9.25, 3.5], {'all': 'b'})]
    if row == 2:
        e += [element([0, 14, -.75], [16, 16, 5], {'all': 'p'}), element([glass[0], 12.5, 3], [glass[1], 14, 5], {'all': 'p'})]
    return model(e, {'p': 'sash', 'g': 'night_top' if stage == 2 else 'night', 'b': 'rod'}, 'sash')


def curtain(stage):
    # Three folds of cloth, the middle one nearer; the outer end of the rod carries a knob.
    right, row = stage >= 3, stage % 3
    name = ('hem', 'folds', 'heading')[row]; low, high = (1 if row == 0 else 0), (13 if row == 2 else 16)
    e = []
    for x0, x1, z0, z1 in ((0, 4.5, 13.5, 15.25), (4.5, 10.5, 12.75, 14.75), (10.5, 16, 13.5, 15.25)):
        e.append(element([x0, low, z0], [x1, high, z1], {'all': 'c'},
                         uv={'north': [16 - x1, 16 - high, 16 - x0, 16 - low], 'south': [x0, 16 - high, x1, 16 - low]}))
    names = {'c': name}
    if row == 2:
        names['r'] = 'rod'
        knob = [-1.5, 0] if right else [16, 17.5]
        e += [element([0, 13.5, 13.5], [16, 14.5, 14.5], {'all': 'r'}), element([knob[0], 12.75, 12.75], [knob[1], 15.25, 15.25], {'all': 'r'}),
              element([7.25, 13.25, 14.5], [8.75, 14.75, 16], {'all': 'r'})]
        for x in (2, 6.5, 9, 13):
            e.append(element([x, 12.75, 13.25], [x + .75, 14.75, 14.75], {'all': 'r'}))
    return model(e, names, name)


def rod():
    return model([element([0, 13.5, 13.5], [16, 14.5, 14.5], {'all': 'r'})], {'r': 'rod'}, 'rod')


def mantel(stage):
    # The oak shelf stands eleven pixels out from the brick, wide enough to put a vase on; an iron bracket under each end.
    e = [element([0, 10, 8], [16, 14, 16], {'all': 'o'}), element([0, 14, 5], [16, 16, 16], {'all': 'o'})]
    if stage != 1:
        x = 11 if stage == 0 else 3
        e += [element([x, 3, 14.5], [x + 2, 10, 16], {'all': 'i'}), element([x, 8.5, 9.5], [x + 2, 10, 14.5], {'all': 'i'})]
    return model(e, {'o': 'oak', 'i': 'iron'}, 'oak')


def glow(e, light):
    # What burns or shines is seen in its own light, whatever the room's.
    e['shade'] = False; e['neoforge_data'] = {'block_light': light, 'sky_light': 0}
    return e


def grate():
    # An iron basket on four feet, nearly two cells wide, a bed of embers, logs across it and the fire over them.
    lo, hi = -5, 21
    e = [element([x, 0, z], [x + 1, 5, z + 1], {'all': 'i'}) for x in (lo, hi - 1) for z in (3, 12)]
    e += [element([lo, y, 3.25], [hi, y + .75, 3.75], {'all': 'i'}) for y in (1.5, 3.5)]
    e += [element([lo + .5, 1, 4], [hi - .5, 1.5, 12], {'all': 'i'}), glow(element([lo + 1, 1.5, 4], [hi - 1, 2.5, 12], {'all': 'e'}), 11)]
    e += [element([x + .4, 2.25, 3.1], [x + 1, 5, 3.25], {'all': 'i'}) for x in range(lo + 3, hi - 2, 4)]
    e += [element([lo + 1, 2.5, 5], [8.5, 4.5, 7], {'all': 'b'}), element([7, 2.5, 5.4], [hi - 1, 4.3, 7.3], {'all': 'b'}),
          element([lo + 2, 2.5, 9], [hi - 2.5, 4.75, 11.25], {'all': 'b'}), element([-1, 4.5, 6.6], [10, 6.3, 8.7], {'all': 'b'}), element([9, 4.4, 7.4], [18, 6, 9.4], {'all': 'b'})]
    for z, x0 in ((6, -5), (8.1, 0), (10.25, -3)):
        for i in range(2):
            a0 = x0 + 13 * i if z != 8.1 else x0 + 8 * i
            a1 = min(a0 + 13, 21)
            e.append(glow(element([a0, 3, z], [a1, 16, z], {'north': 'f', 'south': 'f'}, uv={'north': [1.5, 3, 1.5 + a1 - a0, 16], 'south': [1.5, 3, 1.5 + a1 - a0, 16]}), 15))
    for x in (0, 8, 16):
        e.append(glow(element([x, 3, 3.5], [x, 13, 12.5], {'east': 'f', 'west': 'f'}, uv={'east': [3.5, 6, 12.5, 16], 'west': [3.5, 6, 12.5, 16]}), 15))
    return model(e, {'i': 'iron', 'e': 'ember', 'b': 'bark', 'f': 'flames'}, 'iron')


def casing(stage):
    # Flat oak boards on the wall along the edge of an opening. Looked at, the left side has the high x, and the opening lies at its low x.
    box = ([0, 0, 15], [3, 16, 16]), ([13, 0, 15], [16, 16, 16]), ([0, 0, 14.75], [3.5, 3.5, 16]), ([0, 0, 14.75], [16, 3.5, 16]), ([12.5, 0, 14.75], [16, 3.5, 16])
    return model([element(*box[stage], {'all': 'o'})], {'o': 'oak'}, 'oak')


def sconce():
    e = [element([6, 4.5, 15], [10, 10.5, 16], {'all': 'r'}), element([7.25, 6, 11], [8.75, 7.25, 15], {'all': 'r'}), element([6.5, 7.25, 9.5], [9.5, 8, 12.5], {'all': 'r'}),
         glow(element([5, 8, 8], [11, 14, 14], {'north': 's', 'south': 's', 'east': 's', 'west': 's', 'up': 'u', 'down': 'u'},
                      uv={k: [5, 2, 11, 8] for k in ('north', 'south', 'east', 'west', 'up', 'down')}), 14)]
    return model(e, {'r': 'rod', 's': 'shade', 'u': 'shade_top'}, 'rod')


KINDS = {'window': 6, 'curtain': 6, 'rod': 1, 'mantel': 3, 'grate': 1, 'casing': 5, 'sconce': 1}
MOST = 6
FACING_Y = {'north': 0, 'east': 90, 'south': 180, 'west': 270}
NAMES = {'block.the_oldest_house.elk_fan_fitting': 'Living Room Fitting', 'block.the_oldest_house.elk_fan_carpet': 'Bordered Carpet',
         'block.the_oldest_house.elk_fan_paper': 'Trellis Wallpaper', 'block.the_oldest_house.elk_fan_baseboard': 'Baseboard',
         'block.the_oldest_house.elk_fan_rail': 'Picture Rail', 'block.the_oldest_house.elk_fan_plaster': 'Old Plaster',
         'block.the_oldest_house.elk_fan_cornice': 'Plaster Cornice', 'block.the_oldest_house.elk_fan_ceiling': 'Plaster Ceiling',
         'block.the_oldest_house.elk_fan_boards': 'Old Floorboards', 'block.the_oldest_house.elk_fan_brick': 'Chimney Brick',
         'block.the_oldest_house.elk_fan_soot_brick': 'Sooty Brick', 'block.the_oldest_house.elk_fan_tile': 'Hearth Tile'}


def models():
    m = {f'window_{s}': window(s) for s in range(6)} | {f'curtain_{s}': curtain(s) for s in range(6)}
    return m | {'rod_0': rod(), 'grate_0': grate(), 'sconce_0': sconce()} | {f'mantel_{s}': mantel(s) for s in range(3)} | {f'casing_{s}': casing(s) for s in range(5)}


def cube(top, side):
    return {'parent': 'minecraft:block/cube_bottom_top', 'textures': {'top': P + top, 'side': P + side, 'bottom': P + side}}


def files():
    out = {f'models/block/elk_fan/{k}.json': v for k, v in models().items()}
    states = {}
    for kind, stages in KINDS.items():
        for facing, y in FACING_Y.items():
            for stage in range(MOST):
                v = {'model': P + f'{kind}_{stage if stage < stages else 0}'}
                if y:
                    v['y'] = y
                states[f'facing={facing},kind={kind},stage={stage}'] = v
    out['blockstates/elk_fan_fitting.json'] = {'variants': states}
    for name, (_, weights) in MATERIALS.items():
        choices = []
        for v, w in enumerate(weights):
            out[f'models/block/elk_fan_{name}_{v}.json'] = {'parent': 'minecraft:block/cube_all', 'textures': {'all': P + f'{name}_{v}'}}
            choices.append({'model': NS + f'block/elk_fan_{name}_{v}', 'weight': w})
        out[f'blockstates/elk_fan_{name}.json'] = {'variants': {'': choices}}
    # The carpet lies in the floor, level with the boards; the border runs along the side it faces (at a corner, that side and the next clockwise).
    carpet = {}
    for part, tops in (('middle', ['carpet_0', 'carpet_1', 'carpet_2']), ('edge', ['carpet_edge']), ('corner', ['carpet_corner'])):
        for top in tops:
            out[f'models/block/elk_fan/{top}.json'] = cube(top, 'boards_0')
        for facing, y in FACING_Y.items():
            choice = [{'model': P + top, **({'y': y} if y else {})} for top in tops]
            carpet[f'facing={facing},part={part}'] = choice if len(choice) > 1 else choice[0]
    out['blockstates/elk_fan_carpet.json'] = {'variants': carpet}
    out['textures/block/elk_fan/flames.png.mcmeta'] = {'animation': {'frametime': 2}}
    return out


def sheet(images, path):
    names = sorted(images); wide = 10; cell = 16 * 8 + 8
    s = Image.new('RGBA', (wide * cell, -(-len(names) // wide) * (cell + 12)), (28, 28, 30, 255))
    from PIL import ImageDraw
    pen = ImageDraw.Draw(s)
    for i, n in enumerate(names):
        im = images[n].crop((0, 0, 16, 16)).resize((128, 128), 0); x, y = i % wide * cell, i // wide * (cell + 12)
        s.paste(im, (x, y), im); pen.text((x, y + 130), n.split('/')[-1][:-4], fill=(230, 230, 230, 255))
    s.save(path)


def main():
    args = argparse.ArgumentParser(description=__doc__); args.add_argument('--check', action='store_true')
    args.add_argument('--sheet', default=None, help='also write a contact sheet of every texture to this path')
    opts = args.parse_args(); check = opts.check
    images, data = textures(), files()
    for rel, obj in data.items():
        for tex in obj.get('textures', {}).values():
            assert f'block/elk_fan/{tex[len(P):]}.png' in images, (rel, tex)
    for name, (_, weights) in MATERIALS.items():
        pics = [images[f'block/elk_fan/{name}_{v}.png'].tobytes() for v in range(len(weights))]
        assert len(weights) >= 2 and len(set(pics)) == len(pics), name
    for rel, im in images.items():
        path = A / 'textures' / rel
        if check:
            with Image.open(path) as actual:
                assert actual.convert('RGBA').tobytes() == im.tobytes(), rel
        else:
            path.parent.mkdir(parents=True, exist_ok=True); im.save(path, optimize=True)
    for rel, obj in data.items():
        path = A / rel
        if check:
            assert json.loads(path.read_text()) == flicker.settled(obj), rel
        else:
            path.parent.mkdir(parents=True, exist_ok=True); path.write_text(flicker.dumps(obj, indent=2) + '\n')
    lang = json.loads((A / 'lang/en_us.json').read_text())
    for key, name in NAMES.items():
        assert lang.get(key) == name, key
    if opts.sheet:
        sheet(images, opts.sheet)
    print(('Verified' if check else 'Drew') + f' the fan room: {len(images)} textures, {len(data)} models and states.')


if __name__ == '__main__':
    main()

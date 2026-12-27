"""Architectural pieces for the twelve hallway variants, on the halls' own floors and plaster. 0.4.840: the ceiling that hangs over the Falling Plaster hall,
the lath left when it is down, the heap it makes and the wire in the yard have pictures of their own (textures/block/hallway_variants), and more than one
look each. --check verifies every model and picture."""
import argparse
import json
import random
from pathlib import Path
from PIL import Image
import flicker
import looks

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / 'src/main/resources/assets/the_oldest_house'
NS = 'the_oldest_house:'
OWN = NS + 'block/hallway_variants/'
FACES = ('north', 'south', 'west', 'east', 'up', 'down')


def piece(lo, hi, texture):
    return {'from': lo, 'to': hi, 'faces': {side: {'texture': '#' + texture} for side in FACES}}


def shade(c, k):
    return tuple(max(0, min(255, v + k)) for v in looks._rgb(c)) + (255,)


# ------------------------------------------------------------------------------------------------ the plaster that has come down
# What a ceiling breaks into, seen from above: flat pieces, each corner broken off another way, no side straight for long. L leans on what lies under it.
PIECES = {'A': ('.###..', '#####.', '######', '.#####', '..##..'), 'B': ('####..', '######', '#####.', '..###.'), 'C': ('..##.', '.####', '#####', '####.', '.#...'),
          'D': ('.####', '#####', '####.', '.##..'), 'E': ('##...', '####.', '#####', '..##.'), 'F': ('.##.', '####', '###.'),
          'G': ('###', '###', '.#.'), 'H': ('.##', '###', '#..'), 'I': ('##.', '###'), 'J': ('##', '##'), 'K': ('##', '.#'), 'L': ('..##.', '#####', '#####', '.####', '.##..')}
FACE, INSIDE, DUST = ('#e2dbcc', '#d9d1c0', '#cdc4b1'), '#ab9f88', '#b9a98c'
# One heap to a line, its pieces in the order they came down: the shape, how thick it is, and then b for one that shows its back and + for one that lies
# on another. The seeds are ones whose heap comes right up to each side of its block in one place and stays well back from it in another, so that the end
# of a field is no straight line and no bare lane runs between two blocks. The last has only crumbs and dust.
HEAPS = ((2266, 'L3 A1 B1 C1b D1+ E1 F1+ G1 H2 I1 J1b K1'), (4340, 'B1 A1 L3 C1b+ E1 D1 F1+ G2 H1 I1b J1 K1'), (34, 'A1 C1 E1b B1+ D1 A1+ F1 G1+ H1b I2 J1 K1'),
         (1598, 'L3 B1 D1 A1b E1 C1+ F1 G1 H1+ H1 I1 J1b K1'), (5, ''))


def turned(rows, turn):
    for _ in range(turn % 4):
        rows = [''.join(c) for c in zip(*rows[::-1])]
    return [r[::-1] for r in rows] if turn > 3 else rows


def heap(seed, drops):
    """The pieces of one block's heap: which cells each covers, how high it lies, how it was dropped and which way it was turned. One that is to lie on
    another is dropped where there is one, any other where the floor is still bare; none lies along the side of its block for more than two pixels."""
    rnd = random.Random(seed); high = {}; out = []
    for drop in drops.split():
        over = '+' in drop; best = None
        for _ in range(60):
            turn = rnd.randrange(4 if drop[0] == 'L' else 8); shape = turned(PIECES[drop[0]], turn)
            x0, z0 = rnd.randint(0, 16 - len(shape[0])), rnd.randint(0, 16 - len(shape))
            cells = {(x0 + x, z0 + z) for z, row in enumerate(shape) for x, c in enumerate(row) if c == '#'}
            under = max(high.get(c, 0) for c in cells); lies = sum(c in high for c in cells) / len(cells)
            along = max(len([c for c in cells if c[way] == side]) for way in (0, 1) for side in (0, 15))
            if along > (0 if drop[0] == 'L' else 2) or under + int(drop[1]) > 3 or bool(under) != over or over and not .35 <= lies <= .85:
                continue
            near = sum(high.get((x + dx, z + dz)) == under + int(drop[1]) for x, z in cells for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1))) / len(cells) + rnd.random() * .3
            if best is None or near < best[0]:
                best = near, cells, under, turn
        if best:
            out.append((best[1], best[2], drop, best[3])); high.update({c: best[2] + int(drop[1]) for c in best[1]})
    return out, high


def boxes(cells):
    """An uneven shape as few boxes: rows of it that run the same way are one."""
    runs = []
    for z in range(16):
        x = 0
        while x < 16:
            if (x, z) not in cells:
                x += 1; continue
            x1 = x
            while (x1, z) in cells:
                x1 += 1
            for run in runs:
                if run[0] == x and run[2] == x1 and run[3] == z:
                    run[3] = z + 1; break
            else:
                runs.append([x, z, x1, z + 1])
            x = x1
    return runs


def slab(cells, under, thick):
    """A flat piece of plaster as boxes: its face, a piece of the heap's own picture, and its broken sides, each cut as wide and as high as it is."""
    parts = []
    for x0, z0, x1, z1 in boxes(cells):
        faces = {'up': {'texture': '#top', 'uv': [x0, z0, x1, z1]}}
        for side, beyond, u in (('north', [(x, z0 - 1) for x in range(x0, x1)], (16 - x1, 16 - x0)), ('south', [(x, z1) for x in range(x0, x1)], (x0, x1)),
                                ('west', [(x0 - 1, z) for z in range(z0, z1)], (z0, z1)), ('east', [(x1, z) for z in range(z0, z1)], (16 - z1, 16 - z0))):
            if any(q not in cells for q in beyond):
                faces[side] = {'texture': '#inside', 'uv': [u[0], 3 - thick, u[1], 3]}
        parts.append({'from': [x0, under, z0], 'to': [x1, under + thick, z1], 'faces': faces})
    return parts


def leaning(cells, turn):
    """A piece with one end on the floor and the other on a lump: a pixel thick, tilted by the least the game knows (22.5 degrees)."""
    x0, z0, x1, z1 = min(c[0] for c in cells), min(c[1] for c in cells), max(c[0] for c in cells) + 1, max(c[1] for c in cells) + 1
    axis, angle, origin, lump = (('z', 22.5, [x0, 0, 8], (x0 + 3, z0 + 1, x1, z1 - 2)), ('x', -22.5, [8, 0, z0], (x0 + 2, z0 + 3, x1 - 1, z1)),
                                 ('z', -22.5, [x1, 0, 8], (x0, z0 + 2, x1 - 3, z1 - 1)), ('x', 22.5, [8, 0, z1], (x0 + 1, z0, x1 - 2, z1 - 3)))[turn]
    parts = slab({(x, z) for x in range(lump[0], lump[2]) for z in range(lump[1], lump[3])}, 0, 2)
    for part in slab(cells, 0, 1):
        part['faces']['down'] = flat(*part['faces']['up']['uv'])
        parts.append({**part, 'rotation': {'origin': origin, 'axis': axis, 'angle': angle}})
    return parts


def rubble(look):
    """One heap: its picture as it is seen from above, and its boxes, each showing the piece of that picture that lies on it."""
    seed, drops = HEAPS[look]; pieces, high = heap(seed, drops); rnd = random.Random(seed + 50)
    im = Image.new('RGBA', (16, 16)); parts = []; tones = {}
    # Dust lies in small drifts round what has come down and thins out.
    drift = {(x, z): rnd.random() for z in range(-1, 9) for x in range(-1, 9)}
    for z in range(16):
        for x in range(16):
            near = sum((x + dx, z + dz) in high for dx in (-1, 0, 1) for dz in (-1, 0, 1))
            if drift[x // 2, z // 2] * .7 + rnd.random() * .3 < (.12 + .06 * near if drops else .2):
                im.putpixel((x, z), shade(DUST, rnd.choice((-10, 0, 0, 6))))
    crumbs = []
    while len(crumbs) < (6 if drops else 11):
        c = rnd.randint(0, 15), rnd.randint(0, 15)
        if c not in high and all(abs(c[0] - a) + abs(c[1] - b) > 2 for a, b in crumbs):
            crumbs.append(c)
    parts.append({'from': [0, 0, 0], 'to': [16, .1, 16], 'faces': {'up': {'texture': '#top', 'uv': [0, 0, 16, 16]}}})
    for cells, under, drop, turn in pieces + [({c}, 0, 'x1' + rnd.choice(('b', '')), 0) for c in crumbs]:
        # Beside a piece of its own height it is of another tone, and what it lies on is a little darker round it.
        round_it = {(x + dx, z + dz) for x, z in cells for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1))} - cells
        tone = INSIDE if 'b' in drop else FACE[0] if drop[0] == 'L' else rnd.choice([t for t in FACE if t not in {tones.get(q) for q in round_it}] or FACE)
        dx, dz = rnd.choice(((1, 0), (-1, 0), (0, 1), (0, -1))); height = under + int(drop[1])
        for q in round_it:
            if 0 < high.get(q, 0) < height and q in tones:
                looks.tint(im, *q, -16, 1)
        for x, z in cells:
            dark = -14 if len(cells) > 1 and ((z if dx else x) % 3 == 0 if tone == INSIDE else (x + dx, z + dz) not in cells) else 0
            im.putpixel((x, z), shade(tone, dark)); tones[x, z] = tone
        parts += leaning(cells, turn) if drop[0] == 'L' else slab(cells, under, int(drop[1]))
    return im, {'render_type': 'minecraft:cutout', 'textures': {'top': OWN + f'rubble_{look}', 'inside': OWN + 'plaster_inside', 'particle': OWN + 'plaster_inside'}, 'elements': parts}


def plaster_inside():
    """What shows where plaster has broken: sand and lime, grayer than its painted face. The first three rows are its broken side, coarser the deeper; below
    them it is seen flat."""
    im = Image.new('RGBA', (16, 16)); rnd = random.Random(840)
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), shade(('#bdb199', INSIDE, '#9b8f77')[y] if y < 3 else INSIDE, rnd.choice((-6, 0, 0, 5))))
    return im


def flat(x0, y0, x1, y1):
    """A broken face seen flat, from below the three rows of the picture that are its side."""
    y = max(3, y0)
    return {'texture': '#inside', 'uv': [x0, y, x1, y + y1 - y0]}


# --------------------------------------------------------------------------------------------- the ceiling it came from, and what stays up there
SHEET, LATH, GAP = '#ded7c9', '#8d714d', '#2b2119'
# Which rows of the lath are open: thin strips two pixels wide, the same from either end, so a block of it may be turned about.
OPEN = {1, 4, 7, 8, 11, 14}
# What still hangs on the lath, as it is seen from below with south at the top: how many pixels thick, 3 with its painted face, less where it has broken
# off; k is a little of it squeezed up between two laths, x a place where a lath has snapped. The pieces are broad and lie along the strips; where one
# reaches the side of its block it does so for four pixels and no more, so that it is not cut off straight there.
TORN = ('''
......3333......
...2333333332...
..233333333332..
..1233333333321.
....12333333332.
......122333321.
.........1221...
................
................
................
...kk...........
......22........
.....2332.......
......121.......
................
................''', '''
................
.k..............
................
................
...........11...
.......1223321..
...12233333332..
..23333333333...
.1233333333321..
...1223332122...
.....121........
................
................
................
...........kk...
................''', '''
................
................
.........xxx....
.........xx.....
................
................
................
................
.........kk.....
................
................
................
.122............
.23332..........
...222..........
................''', '''
................
.....kk.........
................
................
................
................
................
................
1...............
22..............
332.............
321.............
1...............
........122.....
.....12333321...
.......333......''')


def sheet(seed, base=SHEET):
    """Plaster under a ceiling: one tone, with short trowel marks a shade off it that keep to no spot."""
    im = Image.new('RGBA', (16, 16), shade(base, 0)); rnd = random.Random(seed)
    for _ in range(26):
        x, y, k = rnd.randrange(16), rnd.randrange(16), rnd.choice((-3, -3, 3))
        for i in range(rnd.randint(1, 3)):
            im.putpixel(((x + i) % 16, y), shade(base, k))
    return im


def hung(face, side):
    """The sheet a span of nine blocks makes under the ceiling: it runs to the sides of its block, so there is no line where two meet. Its sides show only
    where the span ends."""
    return {'textures': {'face': face, 'side': side, 'particle': face},
            'elements': [{'from': [0, 12, 0], 'to': [16, 16, 16], 'faces': {'down': {'texture': '#face'}, 'up': {'texture': '#side', 'cullface': 'up'},
                                                                          **{k: {'texture': '#side', 'uv': [0, 0, 16, 4], 'cullface': k} for k in FACES[:4]}}}]}


def lath(look):
    """The lath from below: thin strips with the dark showing between them, where a strip ends, where one has snapped, and the plaster still squeezed between."""
    im = Image.new('RGBA', (16, 16)); rnd = random.Random(860 + look); rows = TORN[look].split()
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), shade(GAP, 0) if y in OPEN else shade(LATH, {2: -7, 3: -7, 12: -7, 13: -7, 0: 0, 15: 0}.get(y, 7)))
    # A little grain, and one strip in five has its end here.
    for y in (2, 5, 9, 12):
        x, down = rnd.randrange(1, 12), rnd.randrange(2)
        for i in range(rnd.randint(2, 4)):
            looks.tint(im, x + i, y + down, -8, 1)
    x, y = rnd.randrange(2, 14), rnd.choice((2, 5, 9, 12))
    for d in (0, 1):
        looks.tint(im, x, y + d, GAP, .6)
    for y, row in enumerate(rows):
        for x, c in enumerate(row):
            if c in 'kx':
                im.putpixel((x, y), shade('#b9ac92' if c == 'k' else GAP, 0))
    return im


def torn(look, mirrored=False):
    """The lath with what still hangs on it. The picture is seen from below, so its first row is the south side of the block."""
    rows = [row[::-1] if mirrored else row for row in TORN[look].split()]; parts = [{'from': [0, 15, 0], 'to': [16, 16, 16], 'faces': {'down': {'texture': '#lath'}, 'up': {'texture': '#lath'},
                                         **{k: {'texture': '#lath', 'uv': [0, 0, 16, 1]} for k in FACES[:4]}}}]
    thick = {(x, y): int(c) for y, row in enumerate(rows) for x, c in enumerate(row) if c.isdigit()}
    for deep in (1, 2, 3):
        for x0, y0, x1, y1 in boxes({c for c, t in thick.items() if t == deep}):
            faces = {'down': {'texture': '#plaster', 'uv': [x0, y0, x1, y1]} if deep == 3 else flat(x0, y0, x1, y1)}
            for side, beyond, u in (('north', [(x, y1) for x in range(x0, x1)], (16 - x1, 16 - x0)), ('south', [(x, y0 - 1) for x in range(x0, x1)], (x0, x1)),
                                    ('west', [(x0 - 1, y) for y in range(y0, y1)], (16 - y1, 16 - y0)), ('east', [(x1, y) for y in range(y0, y1)], (y0, y1))):
                if any(thick.get(q, 0) < deep for q in beyond):
                    faces[side] = {'texture': '#inside', 'uv': [u[0], deep, u[1], 0]}
            parts.append({'from': [x0, 15 - deep, 16 - y1], 'to': [x1, 15, 16 - y0], 'faces': faces})
    n = f'_{look}' if look else ''
    return {'textures': {'lath': OWN + 'lath' + n, 'plaster': NS + 'block/hall/plaster', 'inside': OWN + 'plaster_inside', 'particle': OWN + 'lath' + n}, 'elements': parts}


# ------------------------------------------------------------------------------------------------------------------------- the wire
# How far a length of the wire lies out of line, to the north (-1) or the south (1), from where to where; at the sides of its block it is always in line.
WIRE = ((), ((3, 9, 1),), ((5, 8, -1), (8, 13, -1)))


def cable():
    """Black rubber: four rows to a look, two for its top with a dull light along one of them, two for its side; below them its cut end, with the copper, and
    0.4.841: the brown glaze of the insulator it is tied to."""
    im = Image.new('RGBA', (16, 16)); rnd = random.Random(870)
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), shade(('#403f41', '#29282a', '#222123', '#161517')[y % 4], rnd.choice((-3, 0, 0, 0, 3))))
    for x, y, k in ((4, 0, 34), (5, 0, 40), (5, 1, 26), (11, 4, 26), (12, 6, 22), (9, 9, 30), (10, 9, 34), (3, 10, 20)):
        looks.tint(im, x, y, k, 1)
    for x, y, c in ((0, 12, '#29282a'), (1, 12, '#b0764a'), (0, 13, '#8a5a38'), (1, 13, '#161517')):
        im.putpixel((x, y), shade(c, 0))
    for y, row in enumerate(('abbbbbba', 'bbccccbb', 'bccccccd', 'dddddddd')):
        for x, c in enumerate(row):
            im.putpixel((8 + x, 12 + y), shade({'a': '#7a4a30', 'b': '#8e5a3a', 'c': '#6a3d27', 'd': '#4c2a1b'}[c], 0))
    return im


def pole(stage):
    """0.4.841: the wire on the pole at the east end of its fall: going up it (1), its foot, where the length on the ground turns up it (2), and its end, tied to
    an insulator (3). A cable of another make had stood there, yellow and nearly a block away from the end of this one."""
    top = 10 if stage == 3 else 16
    side = lambda u, v, w: {'texture': '#cable', 'uv': [16 - top, v, 16, v + w], 'rotation': 90}
    parts = [{'from': [14, 0, 7], 'to': [16, top, 9], 'faces': {'west': side(0, 0, 2), 'north': side(0, 2, 2), 'south': side(0, 2, 2)}}]
    if stage == 2:
        parts.append({'from': [0, 0, 7], 'to': [14, 2, 9], 'faces': {
            'up': {'texture': '#cable', 'uv': [0, 0, 14, 2]}, 'down': {'texture': '#cable', 'uv': [0, 2, 14, 4]}, 'south': {'texture': '#cable', 'uv': [0, 2, 14, 4]},
            'north': {'texture': '#cable', 'uv': [2, 2, 16, 4]}, 'west': {'texture': '#cable', 'uv': [0, 12, 2, 14]}}})
    if stage == 3:
        glaze = lambda w, h, v=12: {'texture': '#cable', 'uv': [8, v, 8 + w, v + h]}
        parts += [{'from': [13, 9, 6], 'to': [16, 12, 10], 'faces': {'west': glaze(4, 3), 'north': glaze(3, 3), 'south': glaze(3, 3), 'up': glaze(3, 4), 'down': glaze(3, 1, 15)}},
                  {'from': [14, 12, 7], 'to': [16, 13, 9], 'faces': {'west': glaze(2, 1, 13), 'north': glaze(2, 1, 13), 'south': glaze(2, 1, 13), 'up': glaze(2, 2, 13)}}]
    return {'textures': {'cable': OWN + 'cable', 'particle': OWN + 'cable'}, 'elements': parts}


def wire(look):
    """One length of it, two pixels thick, lying on the ground."""
    parts = []; at = 0
    for x0, x1, out in (*WIRE[look], (16, 16, 0)):
        for a, b, off in ((at, x0, 0), (x0, x1, out)):
            if b > a:
                r = 4 * look
                parts.append({'from': [a, 0, 7 + off], 'to': [b, 2, 9 + off], 'faces': {
                    'up': {'texture': '#cable', 'uv': [a, r, b, r + 2]}, 'down': {'texture': '#cable', 'uv': [a, r + 2, b, r + 4]},
                    'south': {'texture': '#cable', 'uv': [a, r + 2, b, r + 4]}, 'north': {'texture': '#cable', 'uv': [16 - b, r + 2, 16 - a, r + 4]},
                    **{side: {'texture': '#cable', 'uv': [0, 12, 2, 14] if end in (0, 16) else [0, r + 2, 2, r + 4]} for side, end in (('west', a), ('east', b))}}})
        at = x1
    return {'textures': {'cable': OWN + 'cable', 'particle': OWN + 'cable'}, 'elements': parts}


def drawn():
    """The pictures, and the models and states."""
    images = {'plaster_inside': plaster_inside(), 'ceiling': sheet(850), 'cable': cable()}
    # 0.4.840: a hairline or two in a span of nine says that this ceiling is not sound; most of it is plain.
    images['ceiling_1'] = looks.crack(images['ceiling'], (4, 3), (1, 1), 8, 3, -24)
    images['ceiling_2'] = looks.crack(images['ceiling'], (11, 5), (-1, 1), 7, 8, -24)
    models = {}; variants = {}; every = {}
    for look in range(len(HEAPS)):
        images[f'rubble_{look}'], models[f'rubble_{look}'] = rubble(look)
    for look in range(len(TORN)):
        images['lath' + (f'_{look}' if look else '')] = lath(look)

    def lay(name, look, model, often=1, turns=(0,)):
        n = name + (f'_{look}' if look else ''); models[n] = model
        every.setdefault(name, []).extend({'model': OWN + n, **({'y': y} if y else {}), 'weight': often} for y in turns)

    for look, often in enumerate((12, 1, 1)):
        lay('plaster_0', look, hung(OWN + 'ceiling' + (f'_{look}' if look else ''), OWN + 'ceiling'), often, looks.EVERY_WAY)
    for look in range(5):
        lay('plaster_1', look, hung(NS + 'block/hall/plaster_cracked' + (f'_{look}' if look else ''), NS + 'block/hall/plaster'), 1, looks.EVERY_WAY)
    for look in range(2 * len(TORN)):   # each as it is drawn and in a mirror, both ways round
        lay('plaster_2', look, torn(look % len(TORN), look >= len(TORN)), 1, (0, 180))
    for look in range(len(WIRE)):
        models[f'cable_{look}'] = wire(look)
    for stage in (1, 2, 3):
        models['cable_' + ('pole', 'foot', 'top')[stage - 1]] = pole(stage)
    for kind in ('plaster', 'rubble', 'seam', 'deep_step', 'cable'):
        for stage in range(4):
            key = f'kind={kind},stage={stage}'
            if kind == 'plaster':
                variants[key] = every[f'plaster_{min(stage, 2)}']; continue
            elif kind == 'rubble':
                variants[key] = [{'model': OWN + f'rubble_{look}', **({'y': y} if y else {}), 'weight': 2 if drops else 1}
                                 for look, (_, drops) in enumerate(HEAPS) for y in looks.EVERY_WAY]; continue
            elif kind == 'cable':
                variants[key] = {'model': OWN + 'cable_' + ('pole', 'foot', 'top')[stage - 1]} if stage else [{'model': OWN + f'cable_{look}'} for look in range(len(WIRE))]; continue
            textures = {'floor': NS + 'block/dark_hall/floor', 'ash': NS + 'block/dark_hall/ash', 'particle': NS + 'block/dark_hall/floor'}
            if kind == 'seam':
                # A visible hairline, then a wider warning joint; collision stays whole until the floor actually opens.
                stage = min(stage, 2); gap = 1 if stage == 0 else 3
                parts = [piece([0, 0, 0], [16, 15, 16], 'ash'),
                         piece([0, 15, 0], [16, 16, 8 - gap / 2], 'floor'),
                         piece([0, 15, 8 + gap / 2], [16, 16, 16], 'floor')]
            else:
                stage = min(stage, 2); parts = [piece([0, 0, 0], [16, 8, 16], 'floor')]
            models[f'{kind}_{stage}'] = {'textures': textures, 'elements': parts}
            variants[key] = {'model': OWN + f'{kind}_{stage}'}
    return images, models, variants


def main():
    check = argparse.ArgumentParser(description=__doc__)
    check.add_argument('--check', action='store_true')
    args = check.parse_args()
    missed = []
    images, models, variants = drawn()
    for name, im in images.items():
        path = ASSETS / 'textures/block/hallway_variants' / (name + '.png')
        if args.check:
            if not path.exists() or Image.open(path).convert('RGBA').tobytes() != im.tobytes():
                missed.append(str(path.relative_to(ROOT)))
        else:
            path.parent.mkdir(parents=True, exist_ok=True); im.save(path, optimize=True)
    texts = {ASSETS / 'models/block/hallway_variants' / (name + '.json'): flicker.dumps(model) for name, model in models.items()}
    texts[ASSETS / 'blockstates/hallway_fitting.json'] = json.dumps({'variants': variants}, indent=2) + '\n'
    for path, text in texts.items():
        if args.check:
            if not path.exists() or path.read_text() != text:
                missed.append(str(path.relative_to(ROOT)))
        else:
            path.parent.mkdir(parents=True, exist_ok=True); path.write_text(text)
    if missed:
        raise SystemExit('Hallway assets differ: ' + ', '.join(missed))
    print(('Verified' if args.check else 'Wrote') + f' the hallway variants: {len(images)} pictures, {len(models)} models and their states.')


if __name__ == '__main__':
    main()

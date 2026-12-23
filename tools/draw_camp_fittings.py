#!/usr/bin/env python3
"""Camp Blood's cabins (0.4.828, docs/CAMP_BLOOD_CABINS_0_4_828.md): every picture, model and state of the camp_fitting block.

Two-tier bunks with their ladders and footlockers, a stove, tables and benches, a ping-pong table, the waterfront's canoes and vests, crafts,
easels, games, luggage, each cabin's painted banner, the mess hall's kitchen, the latrine. A pixel of a picture is a pixel of the model throughout; the materials are the camp's own (scrubbed
pine, dark cedar, green iron, olive canvas: tools/draw_camp_session.py and tools/generate_playtest_0483_assets.py drew the older pieces), and
every picture is written out or worked from a small palette here. Run with --check to confirm the committed files.
"""
from pathlib import Path
import json
import math
import random
import re
import sys
import flicker
from PIL import Image
from redrawn import A, NS, ROOT, Sheet, art, finish, flat, mix, model, part, speck, tone
from draw_cold_room_art import rgb, shade

HOME = 'block/camp_fitting/'
JAVA = ROOT / 'src/main/java/io/github/knaitoe/theoldesthouse/labyrinth/CampFittingBlock.java'
NAME = 'Camp gear'
PICTURES, MODELS, SHEETS = {}, {}, {}
FACING_Y = {'north': 0, 'east': 90, 'south': 180, 'west': 270}


MISFITS = []


class Patches(Sheet):
    """A sheet whose patches may stand a face up to a third larger than themselves: a fold of cloth is one swatch whatever its size."""
    def uv(self, spec, w, h, stretch):
        key, dx, dy = spec if isinstance(spec, tuple) else (spec, 0, 0); pw, ph = self.pictures[key.lstrip('!')].size
        if w > (pw - dx) * 1.34 or h > (ph - dy) * 1.34:
            MISFITS.append(f'{self.name} {key}: a face of {w:g} by {h:g} on a patch of {pw} by {ph}')
        return super().uv(spec, min(w, pw - dx), min(h, ph - dy), stretch)


# ------------------------------------------------------------------------------------------------ materials, sixteen pixels to a block
def picture(name, im):
    assert name not in PICTURES, name
    PICTURES[HOME + name] = im
    return name


def put(im, x, y, c):
    if 0 <= x < im.width and 0 <= y < im.height:
        im.putpixel((x, y), (*(rgb(c) if isinstance(c, str) else c)[:3], 255))


def grain(base, seed, along='x', joints=0, spread=5):
    """Boards or a single timber: long streaks a shade apart, a knot or two, and a dark joint every `joints` pixels."""
    rnd = random.Random(seed); im = Image.new('RGBA', (16, 16))
    for v in range(16):
        lift = rnd.choice((-6, -3, 0, 0, 3, 5)); u = 0
        while u < 16:
            run = rnd.randint(3, 8); step = rnd.randint(-spread, spread)
            for k in range(u, min(16, u + run)):
                at = (k, v) if along == 'x' else (v, k)
                im.putpixel(at, shade(base, lift + step + rnd.randint(-1, 1)))
            u += run
    for _ in range(2):
        u, v = rnd.randrange(2, 13), rnd.randrange(1, 14)
        for d, k in ((0, -34), (1, -22)):
            im.putpixel((u + d, v) if along == 'x' else (v, u + d), shade(base, k))
    if joints:
        for v in range(joints - 1, 16, joints):
            for u in range(16):
                im.putpixel((u, v) if along == 'x' else (v, u), shade(base, -48 + rnd.randint(-3, 3)))
    return im


PINE, IRON, BLACK = '#b08454', '#3a413d', '#2c2c2e'
picture('pine_x', grain(PINE, 1, 'x'))
picture('pine_y', grain(PINE, 2, 'y'))
picture('pine_end', speck(flat(16, 16, tone(PINE, 14), 3, 4), 3, [tone(PINE, -14)], .08))
picture('boards_x', grain(PINE, 4, 'x', joints=4))
picture('boards_y', grain(tone(PINE, -10), 5, 'y', joints=4))
picture('beam_x', grain('#6b4a2c', 6, 'x', spread=7))
picture('iron', speck(flat(16, 16, IRON, 8, 3), 8, ['#6e5038', '#59645e'], .04))
picture('stove_black', speck(flat(16, 16, BLACK, 9, 2), 9, ['#3c3c40', '#4a3a30'], .05))
picture('tin', speck(flat(16, 16, '#a4a9a6', 10, 5), 10, ['#c3c8c4', '#7f8682'], .06))
picture('rope', art("""
    abcabcabcabcabca
    bcabcabcabcabcab
    cabcabcabcabcabc
    abcabcabcabcabca
    bcabcabcabcabcab
    cabcabcabcabcabc
    abcabcabcabcabca
    bcabcabcabcabcab
    cabcabcabcabcabc
    abcabcabcabcabca
    bcabcabcabcabcab
    cabcabcabcabcabc
    abcabcabcabcabca
    bcabcabcabcabcab
    cabcabcabcabcabc
    abcabcabcabcabca""", {'a': '#b79f74', 'b': '#a08758', 'c': '#8a7248'}))


def ticking():
    """A camp mattress: cream cotton with thin blue stripes, a button here and there."""
    im = flat(16, 16, '#d6cdb6', 21, 3)
    for x in (1, 5, 9, 13):
        for y in range(16):
            put(im, x, y, '#7f8ea8' if (y + x) % 7 else '#93a0b6')
    for x, y in ((3, 4), (11, 4), (3, 12), (11, 12)):
        put(im, x, y, '#a99f86')
    return im


def plaid():
    """Red and black buffalo check with a thin cream line, as the camp's cots have."""
    im = Image.new('RGBA', (16, 16)); rnd = random.Random(22)
    for y in range(16):
        for x in range(16):
            a, b = x % 8 < 4, y % 8 < 4
            c = '#7e2c28' if a and b else '#5c2422' if a != b else '#8f3a32'
            if x % 8 == 6 or y % 8 == 6:
                c = '#a4694f'
            im.putpixel((x, y), shade(c, rnd.randint(-3, 3)))
    return im


def wool():
    """Gray army wool with a dark stripe near its hem."""
    im = flat(16, 16, '#6d705c', 23, 3); rnd = random.Random(23)
    for y in range(16):
        for x in range(16):
            if (x + y) % 2 and rnd.random() < .5:
                put(im, x, y, tone('#6d705c', -6))
    for x in range(16):
        for y in (9, 10, 11):
            put(im, x, y, '#3b3f36' if y != 10 else '#454a3f')
    return im


def quilt():
    """A quilt from home: four-pixel patches in washed colors, each with a dot of thread."""
    colors = ['#8c5a4a', '#5f7480', '#b39b67', '#6f7d58', '#a88a83', '#c9bd9f']
    rnd = random.Random(24); im = Image.new('RGBA', (16, 16)); rows = [[0, 5, 1, 2], [3, 4, 5, 0], [5, 2, 3, 1], [1, 0, 4, 5]]
    for y in range(16):
        for x in range(16):
            c = colors[rows[y // 4][x // 4]]
            im.putpixel((x, y), shade(c, rnd.randint(-3, 3) - (10 if x % 4 == 3 or y % 4 == 3 else 0)))
    for y in range(4):
        for x in range(4):
            put(im, x * 4 + 1, y * 4 + 1, tone(colors[rows[y][x]], 26))
    return im


def bag():
    """A sleeping bag's navy cotton, quilted in rolls, its zip down one side."""
    im = flat(16, 16, '#3b4c66', 25, 2)
    for x in range(16):
        for y in (0, 5, 10, 15):
            put(im, x, y, '#2c3a50')
        for y in (2, 7, 12):
            put(im, x, y, '#495b77')
    for y in range(16):
        put(im, 14, y, '#b9ad84' if y % 2 else '#8d8461')
    return im


def flannel():
    """The bag's lining: tan flannel with ducks too small to be ducks."""
    im = flat(16, 16, '#b08a62', 26, 3)
    for x, y in ((2, 2), (9, 4), (5, 9), (13, 11), (1, 13)):
        put(im, x, y, '#7a3d2e'); put(im, x + 1, y, '#7a3d2e'); put(im, x + 1, y - 1, '#54402e')
    return im


def linen(base, seed, creases=5):
    rnd = random.Random(seed); im = flat(16, 16, base, seed, 2)
    for _ in range(creases):
        x, y, n = rnd.randrange(12), rnd.randrange(16), rnd.randint(3, 6)
        for k in range(n):
            put(im, x + k, y + (k // 3), tone(base, -12))
    return im


picture('ticking', ticking()); picture('plaid', plaid()); picture('wool', wool()); picture('quilt', quilt()); picture('bag', bag())
picture('flannel', flannel()); picture('linen', linen('#d9d3c0', 27)); picture('pillow', linen('#dcd7c8', 28, 3)); picture('pillow_blue', linen('#9fb0bf', 29, 3))


# ------------------------------------------------------------------------------------------------ models
def piece(kind, stage=0, on=False):
    """Names the model of one look of a kind; the drawing below it returns the boxes, facing north."""
    def wrap(fn):
        MODELS[f'{kind}_{stage}{"_on" if on else ""}'] = fn
        return fn
    return wrap


def b(x0, y0, z0, x1, y1, z1, all_=None, sheet=None, spin=None, only=None, **faces):
    """A box; plain names are materials, names with a leading @ are patches of the piece's own sheet. One longer than its picture is made of two."""
    for i, (lo, hi, back, front) in enumerate(((x0, x1, 'west', 'east'), (y0, y1, 'down', 'up'), (z0, z1, 'north', 'south'))):
        if hi - lo > 16:
            cut = 16 if lo < 16 < hi and i == 1 else lo + 16
            first, second = [x0, y0, z0, x1, y1, z1], [x0, y0, z0, x1, y1, z1]; first[i + 3] = cut; second[i] = cut
            sides = only or ('north', 'south', 'east', 'west', 'up', 'down')
            return [b(*first, all_, sheet, spin, [f for f in sides if f != front], **faces), b(*second, all_, sheet, spin, [f for f in sides if f != back], **faces)]

    def ref(v):
        if v is None:
            return None
        if isinstance(v, tuple):
            return (v[0].lstrip('@'), *v[1:])
        return v[1:] if v.startswith('@') else '#' + v
    return part(sheet, (x0, y0, z0), (x1, y1, z1), ref(all_), spin=spin, only=only, **{k: ref(v) for k, v in faces.items()})


def level(boxes):
    for e in boxes:
        if isinstance(e, list):
            yield from level(e)
        else:
            yield e


# The two walls a window's casing stands in: the cabins' own boards (tools/draw_camp_boards.py) and the mess hall's spruce planks.
WALLS = {'wall': NS + 'block/camp/cedar_3', 'planks': 'minecraft:block/spruce_planks'}


def build(name, fn):
    out = fn(); sheet, boxes = (out if isinstance(out, tuple) else (None, out))
    boxes = list(level(boxes))
    sheet = SHEETS[sheet] if sheet and any(f['texture'] == '#s' for e in boxes for f in e['faces'].values()) else None
    used = sorted({f['texture'][1:] for e in boxes for f in e['faces'].values()} - {'s'})
    m = model(sheet, boxes, particle=True if sheet else None, occlusion=False, render='cutout', **{u: WALLS.get(u, NS + HOME + u) for u in used})
    return m


# ---- bunks. The lower tier: posts to the floor, a slatted frame at twelve pixels, the mattress to sixteen. The upper one stands on it.
SPREAD = {0: 'plaid', 1: 'wool', 2: 'quilt'}


def frame(z0, z1):
    return [b(0, 12, z0, 1.5, 15, z1, 'pine_x', east='pine_x', west='pine_x'), b(14.5, 12, z0, 16, 15, z1, 'pine_x')] \
        + [b(1.5, 12, z, 14.5, 13, z + 2, 'pine_x') for z in (z0 + 1, z0 + 5.5, z0 + 10)]


def bedding(head, stage, let_down):
    """What lies on the mattress: the head half has the pillow, the foot half the tuck."""
    e = [b(1.5, 13, 1.5 if head else 0, 14.5, 16, 16 if head else 14.5, 'ticking')]
    if stage in SPREAD:
        c = SPREAD[stage]
        if head:
            e += [b(3, 16, 2, 13, 18.5, 6.5, 'pillow_blue' if stage == 2 else 'pillow'), b(1, 13.5, 8, 15, 16.6, 16, c), b(1, 13.4, 6.5, 15, 16.9, 8.5, 'linen')]
        else:
            e += [b(1, 13.5, 0, 15, 16.6, 14, c)]
            if stage == 0:
                e += [b(2.5, 16.6, 8.5, 13.5, 18.4, 13.5, 'wool')]
    elif stage == 3:
        if head:
            e += [b(2, 16, 1.5, 14, 17, 9, 'flannel'), b(4, 17, 2, 12, 18.6, 6, 'pillow'), b(2, 16, 9, 14, 18, 16, 'bag'), b(9, 17, 5, 14.4, 18.2, 10.5, 'flannel')]
        else:
            e += [b(2, 16, 0, 14, 18, 14, 'bag')]
    elif stage == 4:
        if head:
            e += [b(1.3, 14, 1.3, 14.7, 16.3, 16, 'linen'), b(4, 16.3, 2, 13, 18.6, 6.5, 'pillow', spin={'origin': [8, 16, 4], 'axis': 'y', 'angle': -22.5})]
        else:
            e += [b(1.3, 14, 0, 14.7, 16.3, 14.5, 'linen'), b(1, 15.5, 4, 14.9, 18, 14, 'plaid'), b(6, 17, 1, 15.2, 19, 7, 'plaid')]
    elif stage == 5 and let_down and head:
        # The mattress rolled to the pillow end and tied; bare slats beyond it.
        e = [b(1.5, 13, 3.5, 14.5, 22, 10.5, 'ticking', east='mattress_roll', west='mattress_roll'), b(1.5, 14.5, 2, 14.5, 20.5, 12, 'ticking', east='mattress_roll', west='mattress_roll')]
        e += [b(x, 12.9, 3.3, x + 1, 22.2, 10.7, 'rope') for x in (4, 11)]
    elif stage == 5 and let_down:
        e = []
    if let_down and stage in (0, 1, 2, 3, 4):
        c = {**SPREAD, 3: 'bag', 4: 'plaid'}[stage]
        z0, z1 = (7, 16) if head else (0, 14)
        e += [b(-.5, 3, z0, .3, 16.6, z1, c), b(15.7, 3, z0, 16.5, 16.6, z1, c), b(-.5, 16.4, z0, 16.5, 17, z1, c)]
    return e


def roll():
    im = flat(16, 16, '#d6cdb6', 30, 2)
    for r, c in ((7.6, '#7f8ea8'), (5.6, '#a99f86'), (3.6, '#7f8ea8'), (1.6, '#a99f86')):
        for a in range(720):
            t = math.radians(a / 2); put(im, round(7.5 + r * math.cos(t)), round(7.5 + r * math.sin(t)), c)
    return im


picture('mattress_roll', roll())
POST = 'pine_y'
for stage in range(6):
    for let in (False, True):
        def low_head(stage=stage, let=let):
            return [b(0, 0, 0, 2, 16, 2, POST), b(14, 0, 0, 16, 16, 2, POST), b(2, 9, .5, 14, 12, 1.5, 'pine_x')] + frame(2, 16) + bedding(True, stage, let)

        def low_foot(stage=stage, let=let):
            return [b(0, 0, 14, 2, 16, 16, POST), b(14, 0, 14, 16, 16, 16, POST), b(2, 9, 14.5, 14, 12, 15.5, 'pine_x'), b(2, 16.5, 14.5, 14, 19, 15.5, 'pine_x')] + frame(0, 14) + bedding(False, stage, let)

        def top_head(stage=stage, let=let):
            return [b(0, 0, 0, 2, 22, 2, POST, up='pine_end'), b(14, 0, 0, 16, 22, 2, POST, up='pine_end'), b(2, 3, .5, 14, 7, 1.5, 'pine_x'), b(2, 17, .5, 14, 21.5, 1.5, 'pine_x'),
                    b(.2, 19, 2, 1.4, 21.5, 16, 'pine_x'), b(14.6, 19, 2, 15.8, 21.5, 16, 'pine_x')] + frame(2, 16) + bedding(True, stage, let and stage == 5)

        def top_foot(stage=stage, let=let):
            return [b(0, 0, 14, 2, 22, 16, POST, up='pine_end'), b(14, 0, 14, 16, 22, 16, POST, up='pine_end'), b(2, 17, 14.5, 14, 21.5, 15.5, 'pine_x'),
                    b(.1, 15, 0, 1.3, 21.5, 1.4, POST), b(14.7, 15, 0, 15.9, 21.5, 1.4, POST)] + frame(0, 14) + bedding(False, stage, let and stage == 5)
        for kind, fn in (('low_head', low_head), ('low_foot', low_foot), ('top_head', top_head), ('top_foot', top_foot)):
            if let and kind.startswith('top') and stage != 5:
                continue
            piece(kind, stage, let)(fn)


@piece('ladder', 0)
def ladder():
    return [b(2, 0, 14, 3.5, 16, 16, POST), b(12.5, 0, 14, 14, 16, 16, POST)] + [b(3.5, y, 14.5, 12.5, y + 1.5, 15.7, 'pine_x') for y in (2, 7.3, 12.6)]


@piece('ladder', 1)
def ladder_top():
    return [b(2, 0, 14, 3.5, 19.5, 16, POST, up='pine_end'), b(12.5, 0, 14, 14, 19.5, 16, POST, up='pine_end')] + [b(3.5, y, 14.5, 12.5, y + 1.5, 15.7, 'pine_x') for y in (2, 7.3, 12.6)] \
        + [b(2, 16.5, 15.9, 3.5, 18, 17.5, 'iron'), b(12.5, 16.5, 15.9, 14, 18, 17.5, 'iron')]


# ---- cloth, folded or hanging: one sheet of swatches that the shelves, trunks, pegs and bags share
CLOTH = {'red': '#8f3a32', 'navy': '#3b4c66', 'olive': '#6d705c', 'mustard': '#b08d3e', 'cream': '#d3c9ac', 'rust': '#a35f38', 'teal': '#4b7472', 'gray': '#8b8d8a',
         'plum': '#6c4a5c', 'green': '#4f6b48', 'denim': '#54708f', 'tan': '#a98a62', 'white': '#d9d6cb', 'black': '#35353a', 'orange': '#c8682c', 'yellow': '#d6b23c'}


def swatch(c, seed):
    """Folded cloth from the front: a light lip on each fold."""
    im = flat(8, 8, c, seed, 2)
    for x in range(8):
        for y in (0, 3, 6):
            put(im, x, y, tone(c, 14))
        for y in (2, 5):
            put(im, x, y, tone(c, -20))
    return im


def cloth_sheet():
    s = Patches(HOME + 'cloth', 48)
    for i, (n, c) in enumerate(CLOTH.items()):
        s.put(n, swatch(c, 40 + i))
    for i, n in enumerate(('red', 'navy', 'cream', 'green', 'rust', 'denim')):
        s.put(n + '_top', speck(flat(8, 8, tone(CLOTH[n], 6), 60 + i, 2), 60 + i, [tone(CLOTH[n], -12)], .1))
    s.put('leather', speck(flat(8, 8, '#5b3d28', 70, 3), 70, ['#74513a'], .08))
    s.put('rubber', flat(8, 8, '#2f3032', 71, 2))
    s.put('steel', flat(8, 8, '#a4a9a6', 72, 6))
    s.put('paper', flat(8, 8, '#ded6bf', 73, 2))
    s.put('board', flat(8, 8, '#a98458', 74, 3))
    s.put('glass', flat(8, 8, '#a9c0bb', 75, 4))
    return s


SHEETS['cloth'] = cloth_sheet()


# ---- footlockers: olive plywood, blue and red fiber, black with stickers, wicker, a painted box; shut, or the lid up and what is inside
def trunk_sheet(stage):
    base, edge, metal = (('#6f7150', '#3d4031', '#2e302c'), ('#3f5877', '#2c3d54', '#b08d3e'), ('#7d3430', '#562321', '#b08d3e'),
                         ('#303136', '#1f2023', '#9aa09c'), ('#b08f5c', '#8a6d42', '#5b3d28'), ('#a98458', '#7c5d3a', '#6e7470'))[stage]
    s = Patches(HOME + f'trunk_{stage}', 48); rnd = random.Random(80 + stage)

    def panel(w, h, seed, feet=False, label=False):
        im = flat(w, h, base, seed, 3)
        if stage == 4:
            for y in range(h):
                for x in range(w):
                    put(im, x, y, tone(base, (10 if (x + y) % 4 < 2 else -14) + (6 if y % 2 else 0)))
        for x in range(w):
            put(im, x, 0, tone(base, 12)); put(im, x, h - 1, edge)
        for y in range(h):
            put(im, 0, y, edge); put(im, w - 1, y, edge)
        if stage in (1, 2, 3):
            for x in (0, 1, w - 2, w - 1):
                for y in ((h - 1, h - 2) if feet else (0, h - 1)):
                    put(im, x, y, metal)
        if stage in (0, 5) and h > 6:
            for x in range(3, w - 3, 4):
                put(im, x, h - 2, metal)
        if label:
            for y in range(3, 6):
                for x in range(3, 11):
                    put(im, x, y, '#d9d6cb')
            for x in (4, 5, 7, 9):
                put(im, x, 4, '#3a3a44')
            put(im, 6, 5, '#3a3a44'); put(im, 9, 3, '#3a3a44')
        return im
    front = panel(14, 8, 81 + stage, True, stage != 3)
    if stage == 3:
        for (x, y, w, h, c) in ((2, 2, 4, 3, '#c8682c'), (7, 4, 3, 3, '#4b7472'), (11, 1, 2, 3, '#d3c9ac')):
            for i in range(w):
                for j in range(h):
                    put(front, x + i, y + j, tone(c, rnd.randint(-4, 4)))
            put(front, x + 1, y + 1, '#2f3032')
    s.put('front', front); s.put('back', panel(14, 8, 91 + stage, True)); s.put('side', panel(11, 8, 101 + stage, True))
    top = panel(15, 12, 111 + stage)
    if stage in (0, 3):
        for x in (4, 10):
            for y in range(12):
                put(top, x, y, edge)
    if stage == 5:
        for x, y in ((7, 2), (7, 3), (4, 4), (5, 4), (6, 4), (7, 4), (8, 4), (9, 4), (10, 4), (5, 5), (6, 5), (7, 5), (8, 5), (9, 5), (6, 6), (7, 6), (8, 6), (5, 7), (6, 7), (8, 7), (9, 7), (5, 8), (9, 8)):
            put(top, x, y, '#c8a038' if (x + y) % 5 else '#a8842c')
    s.put('top', top); s.put('lip', panel(15, 3, 121 + stage)); s.put('lipside', panel(12, 3, 131 + stage))
    lining = flat(15, 11, ('#c9bd9f', '#b9c0c2', '#c7b18c', '#bfb8a2', '#a98458', '#c2a57a')[stage], 141 + stage, 2)
    for x in range(1, 14, 4):
        for y in range(1, 10, 4):
            put(lining, x + (y // 4) % 2 * 2, y, tone('#8a7a5c', rnd.randint(-8, 8)))
    # Something pinned in every lid: a postcard, a pennant, a snapshot.
    c1, c2 = (('#6f8fa8', '#4f6b48'), ('#a35f38', '#d3c9ac'), ('#d9d6cb', '#8b8d8a'), ('#b08d3e', '#3b4c66'), ('#8f3a32', '#d3c9ac'), ('#d9d6cb', '#8b8d8a'))[stage]
    for x in range(8, 13):
        for y in range(3, 7):
            put(lining, x, y, c1 if y < 5 else c2)
    s.put('lining', lining)
    inside = flat(12, 9, '#3a2f24', 151 + stage, 2); names = list(CLOTH.values()); spots = ((0, 0, 5, 4), (5, 0, 4, 5), (9, 0, 3, 5), (0, 4, 4, 5), (4, 5, 5, 4), (9, 5, 3, 4))
    for i, (x, y, w, h) in enumerate(spots):
        c = names[(stage * 5 + i * 3) % len(names)]
        for i2 in range(w):
            for j in range(h):
                put(inside, x + i2, y + j, tone(c, 10 if j == 0 else -16 if j == h - 1 or i2 == w - 1 else rnd.randint(-3, 3)))
    for x in range(5, 8):
        for y in range(6, 8):
            put(inside, x, y, ('#d6b23c', '#d9d6cb')[y % 2])
    s.put('inside', inside); s.put('metal', flat(4, 4, metal if stage else '#59645e', 161 + stage, 6)); s.put('dark', flat(14, 7, '#2b241d', 171 + stage, 2))
    return s


for stage in range(6):
    SHEETS[f'trunk_{stage}'] = trunk_sheet(stage)

    @piece('trunk', stage)
    def trunk(stage=stage):
        s = SHEETS[f'trunk_{stage}']
        return f'trunk_{stage}', [b(1, 0, 3, 15, 8, 14, '@back', s, north='@front', east='@side', west='@side', up='@dark', down=('@top', 0, 0), only=['north', 'south', 'east', 'west', 'down']),
                                  b(.75, 8, 2.75, 15.25, 10.5, 14.25, '@lip', s, east='@lipside', west='@lipside', up='@top', down='@top'),
                                  b(7, 6.5, 2.3, 9, 9.5, 3, '@metal', s), b(.3, 4, 7, 1, 5.5, 10, '@metal', s), b(15, 4, 7, 15.7, 5.5, 10, '@metal', s)]

    @piece('trunk', stage, True)
    def trunk_open(stage=stage):
        s = SHEETS[f'trunk_{stage}']
        return f'trunk_{stage}', [b(1, 0, 3, 15, 8, 4, '@back', s, north='@front', south='@dark', east=('@side', 0, 0), west=('@side', 0, 0), up=('@top', 0, 0)),
                                  b(1, 0, 13, 15, 8, 14, '@back', s, north='@dark', east=('@side', 0, 0), west=('@side', 0, 0), up=('@top', 0, 0)),
                                  b(1, 0, 4, 2, 8, 13, '@side', s, up=('@top', 0, 0), only=['west', 'up']), b(1, 0, 4, 2, 7, 13, None, s, east=('@dark', 0, 0)),
                                  b(14, 0, 4, 15, 8, 13, '@side', s, up=('@top', 0, 0), only=['east', 'up']), b(14, 0, 4, 15, 7, 13, None, s, west=('@dark', 0, 0)),
                                  b(2, 0, 4, 14, 5.5, 13, None, s, up='@inside'), b(3, 5.5, 5, 7, 7, 8, '@inside', s), b(9, 5.5, 8.5, 13, 6.6, 12, '@inside', s),
                                  b(.75, 8, 13.6, 15.25, 19, 16, '@lip', s, north='@lining', south=('@top', 0, 0), east=('@lipside', 0, 0), west=('@lipside', 0, 0), up='@lip', down='@lip', only=['north', 'south', 'up', 'down']),
                                  b(.75, 8, 13.6, 1, 19, 16, None, s, west=('@top', 0, 0)), b(15, 8, 13.6, 15.25, 19, 16, None, s, east=('@top', 0, 0)),
                                  b(7, 17.5, 13, 9, 20, 13.7, '@metal', s), b(.3, 4, 7, 1, 5.5, 10, '@metal', s), b(15, 4, 7, 15.7, 5.5, 10, '@metal', s)]


# ---- cubbies: a low open shelf along a wall, two boxes high and two wide, each load its own; the last of a row has the row's end board
def cubby_load(stage):
    """What lies in the four openings of a cell: (x, y, width, height, depth, swatch)."""
    return (((1.5, 1.5, 6, 3, 9, 'navy'), (1.5, 4.5, 5.5, 1.5, 8, 'cream'), (9, 1.5, 2.6, 2.4, 7, 'rubber'), (12.2, 1.5, 2.6, 2.4, 7, 'rubber'), (1.6, 8, 5.4, 3.6, 8, 'red'), (9, 8, 6, 2, 9, 'denim'), (9.4, 10, 5, 1.6, 7, 'white')),
            ((1.5, 1.5, 5.8, 4.4, 8, 'green'), (8.9, 1.5, 6, 2, 9, 'mustard'), (9, 3.5, 5.6, 2, 8, 'gray'), (2, 8, 2, 4.4, 6, 'red_top'), (4.2, 8, 2, 4, 6, 'cream_top'), (9, 8, 5.8, 4.2, 9, 'plum')),
            ((1.6, 1.5, 2.6, 2.4, 7, 'leather'), (4.8, 1.5, 2.6, 2.4, 7, 'leather'), (9, 1.5, 6, 4.8, 8, 'orange'), (1.6, 8, 5.6, 2.2, 9, 'tan'), (1.8, 10.2, 5, 1.8, 8, 'navy'), (9.2, 8, 5.4, 3, 8, 'olive')),
            ((1.5, 1.5, 6, 2.4, 9, 'white'), (1.5, 3.9, 6, 2.4, 9, 'white'), (9, 1.5, 6, 2.4, 9, 'white'), (9, 3.9, 6, 2.4, 9, 'white'), (1.5, 8, 6, 2.4, 9, 'olive'), (9, 8, 6, 2.4, 9, 'olive')),
            ((9, 1.5, 2.6, 2.2, 7, 'cream'), (2, 8, 4, .6, 6, 'paper')),
            ((1.6, 1.5, 5.6, 4.6, 8, 'teal'), (9, 1.5, 5.8, 3, 8, 'rust'), (1.6, 8, 5.6, 3.6, 7, 'board'), (9.3, 8, 2.2, 4.4, 5, 'glass'), (12, 8, 2.4, 3, 5, 'steel')))[stage]


for stage in range(6):
    for end in (False, True):
        @piece('cubby', stage, end)
        def cubby(stage=stage, end=end):
            s = SHEETS['cloth']
            e = [b(0, 14.5, 4, 16, 16, 16, 'pine_x'), b(0, 0, 4.3, 16, 1.5, 16, 'pine_x'), b(1, 7, 4.6, 16, 8, 15, 'pine_x'), b(0, 1.5, 4.3, 1, 14.5, 15, 'pine_y'), b(7.7, 1.5, 4.6, 8.5, 14.5, 15, 'pine_y'), b(0, 1.5, 15, 16, 14.5, 15.9, 'boards_x')]
            if end:
                e.append(b(15, 1.5, 4.3, 15.99, 14.5, 15, 'pine_y'))
            return 'cloth', e + [b(x, y, 14.6 - d, x + w, y + h, 14.6, '@' + c, s, only=['north', 'east', 'west', 'up']) for x, y, w, h, d, c in cubby_load(stage) for d in [min(d, 8)]]


# ---- a shelf on the wall and what stands on it
def shelf_sheet():
    s = Patches(HOME + 'shelf', 48)
    s.put('spines', art("""
        rrnnnccgggttmmpp
        rrnnnccgggttmmpp
        rRnNnccgGgttmmpp
        rrnnnccgggttmMpp
        rrnnnccgggttmmpp
        rrnnnccgggttmmpp""", {'r': '#8f3a32', 'R': '#d6b23c', 'n': '#3b4c66', 'N': '#d3c9ac', 'c': '#d3c9ac', 'g': '#4f6b48', 'G': '#d3c9ac', 't': '#a98a62', 'm': '#6c4a5c', 'M': '#d3c9ac', 'p': '#a35f38'}))
    s.put('pages', art('\n'.join(['rrnnnccgggttmmpp'] + ['rwnwwcwgwwtwmwpp'] * 2 + ['rrnnnccgggttmmpp']), {'r': '#7a312b', 'n': '#324158', 'c': '#b8ad8c', 'g': '#43593d', 't': '#8f7452', 'm': '#5b3f4d', 'p': '#8a4e2c', 'w': '#d6cdb6'})); s.put('silver', flat(6, 7, '#b9bcb6', 202, 8)); s.put('gold', flat(6, 7, '#c0993f', 203, 8))
    s.put('enamel', art("""
        nnnn
        wwww
        wwwv
        wwwv""", {'n': '#3b4c66', 'w': '#d9d6cb', 'v': '#bdb9ab'}))
    s.put('jar', art("""
        ssss
        gggg
        gGgg
        gllg
        gllg""", {'s': '#8b8d8a', 'g': '#a9c0bb', 'G': '#c6d6d1', 'l': '#6f7d58'}))
    s.put('moth', art("""
        ssss
        gggg
        gbbg
        bbbb
        gggg""", {'s': '#8b8d8a', 'g': '#a9c0bb', 'b': '#8c6e4e'}))
    s.put('tinbox', art("""
        rrrrrr
        rwwwwr
        rwrrwr
        rrrrrr""", {'r': '#8f3a32', 'w': '#d9d6cb'}))
    s.put('battery', art("""
        kk
        yy
        yy
        yk""", {'k': '#2f3032', 'y': '#c8902c'}))
    for n, c in (('paint_red', '#a03a30'), ('paint_blue', '#4a6c94'), ('paint_yellow', '#d0a838'), ('paint_green', '#5c7d4a')):
        s.put(n, art("""
            ssss
            pppp
            wwpw
            wwww
            wwww""", {'s': '#a4a9a6', 'p': c, 'w': '#c9c6ba'}))
    s.put('cone', art("""
        .bb.
        bBbb
        bbBb
        Bbbb""", {'b': '#6b4a2c', 'B': '#8c6640', '.': '#5a3c22'}))
    s.put('rope', art("""
        abcabc
        bcabca
        cabcab""", {'a': '#b79f74', 'b': '#a08758', 'c': '#8a7248'}))
    s.put('wood', flat(6, 6, '#8c6640', 204, 4))
    return s


SHEETS['shelf'] = shelf_sheet()
SHELF_LOADS = (
    lambda s: [b(1, 8, 10.5, 15, 14, 14.5, '@spines', s, up=('@pages', 0, 0), only=['north', 'up', 'west', 'east'], east=('@pages', 0, 0), west=('@pages', 0, 0)) if False else b(1, 8, 10.5, 12, 14, 14.4, '@spines', s, up=('@pages', 0, 0), only=['north', 'up']),
               b(12.5, 8, 11, 15.5, 9.5, 14.5, '@tinbox', s), b(12.7, 9.5, 11.3, 15.2, 10.6, 14.2, '@wood', s)],
    lambda s: [b(1, 8, 10.5, 7, 12, 14.5, '@tinbox', s), b(8, 8, 11, 10, 12, 13, '@battery', s), b(10.3, 8, 11, 12.3, 12, 13, '@battery', s), b(12.8, 8, 10.6, 15.6, 11, 14, ('@rope', 0, 0), s), b(1.5, 12, 11, 6.5, 13, 14, '@wood', s)],
    lambda s: [b(2, 8, 11, 5, 9.2, 14, '@wood', s), b(2.4, 9.2, 11.4, 4.6, 14.5, 13.6, '@gold', s), b(7, 8, 11, 10, 9.2, 14, '@wood', s), b(7.4, 9.2, 11.4, 9.6, 13, 13.6, '@silver', s), b(11.6, 8, 11, 14.8, 9.2, 14, '@wood', s), b(12, 9.2, 11.4, 14.4, 15.4, 13.6, '@gold', s)],
    lambda s: [b(x, 8, 10.8, x + 3.4, 11.6, 14.2, '@enamel', s) for x in (1, 5, 9)] + [b(x, 3.2, 10.8, x + 3.4, 6.6, 14.2, '@enamel', s) for x in (3, 8.6)] + [b(13, 8, 10.6, 15.4, 12.5, 14, ('@silver', 0, 0), s)] + [b(x + 1.4, 6.4, 12, x + 2, 7, 13, '@silver', s) for x in (3, 8.6)],
    lambda s: [b(x, 8, 10.8, x + 3, 12.4, 13.8, '@' + n, s) for x, n in ((.6, 'paint_red'), (4.4, 'paint_blue'), (8.2, 'paint_yellow'), (12, 'paint_green'))] + [b(5.4, 12.4, 11.6, 6, 15.4, 12.2, '@wood', s), b(9.4, 12.4, 12, 10, 14.8, 12.6, '@wood', s)],
    lambda s: [b(.8, 8, 10.6, 4.6, 12.8, 14.2, '@jar', s), b(5.4, 8, 10.6, 9.2, 12.8, 14.2, '@moth', s), b(10.2, 8, 11, 13, 11.8, 13.8, '@cone', s), b(13.2, 8, 11.6, 15.6, 11, 14, '@cone', s)])
for stage in range(6):
    @piece('shelf', stage)
    def shelf(stage=stage):
        return 'shelf', [b(0, 7, 10, 16, 8, 16, 'pine_x'), b(2, 3, 14.6, 3.2, 7, 16, 'pine_y'), b(12.8, 3, 14.6, 14, 7, 16, 'pine_y'), b(2, 5.6, 12, 3.2, 7, 14.6, 'pine_y'), b(12.8, 5.6, 12, 14, 7, 14.6, 'pine_y')] + SHELF_LOADS[stage](SHEETS['shelf'])


# ---- pegs along a wall: a board and three pegs to a cell, and what the cabin has hung there
def pegs_sheet():
    s = Patches(HOME + 'pegs', 48)
    slicker = flat(6, 11, '#d0aa34', 211, 3)
    for y in range(3, 11):
        put(slicker, 3, y, '#9c7c20')
    for y in (4, 7, 10):
        put(slicker, 2, y, '#5b3d28')
    for x in range(6):
        put(slicker, x, 0, '#b08c26'); put(slicker, x, 10, '#a8861f')
    for x in (2, 3):
        put(slicker, x, 1, '#6d5614')
    s.put('slicker', slicker); s.put('slicker_side', flat(2, 11, '#b8942a', 212, 3))
    s.put('cap', flat(5, 3, '#8f3a32', 213, 4)); s.put('brim', flat(5, 2, '#5c2422', 214, 3))
    s.put('canteen', art("""
        .kk..
        ggggg
        gGggg
        ggggd
        ggggd
        ddddd""", {'k': '#2f3032', 'g': '#6d705c', 'G': '#878a74', 'd': '#54573f', '.': '#54573f'}))
    s.put('strap', flat(1, 12, '#7a6a48', 215, 4))
    s.put('satchel', art("""
        tttttt
        tttttt
        tTTTTt
        tttttt
        tbttbt
        dddddd""", {'t': '#a98a62', 'T': '#8a6d42', 'b': '#b08d3e', 'd': '#7c5d3a'}))
    for n, a, c in (('towel_a', '#a35f38', '#d3c9ac'), ('towel_b', '#4b7472', '#d9d6cb'), ('towel_c', '#8f3a32', '#d6b23c')):
        t = flat(4, 10, a, 216, 3)
        for x in range(4):
            for y in (2, 5, 8):
                put(t, x, y, c)
        s.put(n, t)
    shirt = flat(7, 9, '#8b8d8a', 217, 3)
    for x, y in ((1, 4), (2, 5), (3, 4), (4, 5), (5, 4), (2, 4), (4, 4)):
        put(shirt, x, y, '#8f3a32')
    for y in range(9):
        put(shirt, 0, y, '#767876'); put(shirt, 6, y, '#767876')
    s.put('sweatshirt', shirt)
    fl = Image.new('RGBA', (6, 10)); src = plaid()
    fl.paste(src.crop((0, 0, 6, 10))); s.put('shirt', fl)
    s.put('tape', art("""
        www
        wkw""", {'w': '#d9d6cb', 'k': '#4a4a52'}))
    s.put('whistle', art("""
        sss
        ssd""", {'s': '#b9bcb6', 'd': '#7f8682'}))
    s.put('jacket', flat(7, 10, '#54708f', 218, 4)); s.put('cord', flat(1, 6, '#8f3a32', 219, 3))
    return s


SHEETS['pegs'] = pegs_sheet()
PEG_LOADS = (
    lambda s: [b(.8, 1.5, 13, 6.8, 12.5, 14.8, '@slicker', s, east='@slicker_side', west='@slicker_side', up=('@brim', 0, 0), only=['north', 'east', 'west']), b(8.8, 1.5, 13, 14.8, 12.5, 14.8, '@slicker', s, east='@slicker_side', west='@slicker_side', only=['north', 'east', 'west'])],
    lambda s: [b(.6, 3, 12.6, 5.6, 9, 14.8, '@canteen', s), b(2.4, 9, 13.8, 3.4, 13, 14.8, '@strap', s), b(6.6, 1.6, 12.8, 12.6, 7.6, 14.8, '@satchel', s), b(7.2, 7.6, 14, 8.2, 13, 14.9, '@strap', s), b(11, 7.6, 14, 12, 13, 14.9, '@strap', s), b(12.6, 10.4, 11.5, 15.8, 13.2, 14.8, '@cap', s)],
    lambda s: [b(x, 2.4, 13.4, x + 4, 12.4, 14.6, '@' + n, s, only=['north', 'east', 'west', 'down']) for x, n in ((.8, 'towel_a'), (6, 'towel_b'), (11.2, 'towel_c'))],
    lambda s: [b(.6, 3.5, 13, 7.6, 12.5, 14.8, '@sweatshirt', s, only=['north', 'east', 'west', 'down']), b(9, 2.5, 13, 15, 12.5, 14.8, '@shirt', s, only=['north', 'east', 'west', 'down'])],
    lambda s: [b(x, 9, 15.6, x + 3, 11, 15.9, '@tape', s, only=['north']) for x in (1.4, 6.4, 11.4)],
    lambda s: [b(.6, 2.5, 13, 7.6, 12.5, 14.8, '@jacket', s, only=['north', 'east', 'west', 'down']), b(10.4, 6.6, 14, 11.4, 12.6, 14.9, '@cord', s), b(9.6, 5, 13.4, 12.2, 6.6, 14.9, '@whistle', s), b(12.8, 11.4, 11.8, 15.8, 13.4, 14.8, '@cap', s)])
for stage in range(6):
    @piece('pegs', stage)
    def pegs(stage=stage):
        return 'pegs', [b(0, 11.2, 15, 16, 13.6, 16, 'pine_x')] + [b(x, 12, 12.8, x + 1.1, 13, 15, 'pine_end') for x in (2.4, 7.6, 12.6)] + PEG_LOADS[stage](SHEETS['pegs'])


# ---- a rope from wall to wall and what is pinned to it
def hung(rows, ink):
    return art(rows, ink)


picture('line_towels', hung("""
    ................
    ................
    .aaaaaa..cccccc.
    .bbbbbb..cccccc.
    .aaaaaa..dddddd.
    .aaaaaa..cccccc.
    .bbbbbb..cccccc.
    .aaaaaa..cccccc.
    .aaaaaa..dddddd.
    .bbbbbb..cccccc.
    .aaaaaa..cccccc.
    .aaaaaa..cccccc.
    .bbbbbb..dddddd.
    .aAaAaA..cCcCcC.
    ................
    ................""", {'a': '#a35f38', 'A': '#8a4e2c', 'b': '#d3c9ac', 'c': '#4b7472', 'C': '#3c5e5c', 'd': '#d9d6cb'}))
picture('line_shirts', hung("""
    ................
    ................
    .ww.ww......s.s.
    wwwwwww.....s.s.
    wwwwwww.....s.s.
    w.www.w.....ssss
    ..www...nn..ssss
    ..wrw...nn......
    ..www...nnn.....
    ..www...........
    ..WWW...........
    ................
    ................
    ................
    ................
    ................""", {'w': '#d3c9ac', 'W': '#b8ad8c', 'r': '#8f3a32', 'n': '#3b4c66', 's': '#8b8d8a'}))
picture('line_suits', hung("""
    ................
    ................
    ..r..r...bbbbb..
    ..r..r...bbbbb..
    ..rrrr...bbybb..
    ..rRRr...bb.bb..
    ..rrrr...bb.bb..
    ...rr....BB.BB..
    ...rr...........
    ..rrrr..........
    ..r..r..........
    ................
    ................
    ................
    ................
    ................""", {'r': '#a03a30', 'R': '#d3c9ac', 'b': '#3f5877', 'B': '#2c3d54', 'y': '#d6b23c'}))
picture('line_pennants', hung("""
    ................
    ................
    rrrrryyyyygggggw
    rrrrryyyyygggggw
    .rrr..yyy..ggg..
    .rrr..yyy..ggg..
    ..r....y....g...
    ..r....y....g...
    ................
    ................
    ................
    ................
    ................
    ................
    ................
    ................""", {'r': '#8f3a32', 'y': '#c8a038', 'g': '#4f6b48', 'w': '#d3c9ac'}))
picture('line_dyed', hung("""
    ................
    ................
    .oo.oo...oo.oo..
    ooooooo.ppppppp.
    oorrroo.ppbbbpp.
    o.ryr.o.p.bwb.p.
    ..rrr.....bbb...
    ..ooo.....ppp...
    ..ooo.....ppp...
    ..OOO.....PPP...
    ................
    ................
    ................
    ................
    ................
    ................""", {'o': '#c8682c', 'O': '#a35224', 'r': '#8f3a32', 'y': '#d6b23c', 'p': '#6c4a5c', 'P': '#553a48', 'b': '#4a6c94', 'w': '#d9d6cb'}))
picture('line_moths', hung('''
    ................
    ................
    ...t.......t....
    ...t.......t....
    ww.k.ww....t....
    wwwkwww....t....
    wbwkwbw....t....
    .wwkww.....t....
    ..w.w......t....
    ........yy.k.yy.
    ........yyykyyy.
    ........ybykyby.
    .........yykyy..
    ..........y.y...
    ................
    ................''', {'t': '#b79f74', 'w': '#d9d6cb', 'b': '#8b8d8a', 'k': '#6b4a2c', 'y': '#c9b27c'}))
picture('line_stars', hung('''
    ................
    ................
    ...t.......t....
    ...t.......t....
    ...t.......y....
    ...t......yyy...
    ...t....yyyyyyy.
    ...t......yyy...
    ...w.....yy.yy..
    ..www...........
    wwwwwww.........
    ..www...........
    .ww.ww..........
    ................
    ................
    ................''', {'t': '#b79f74', 'w': '#b9bcb6', 'y': '#c8a038'}))
def tied():
    """The rope's two ends, reaching over into the next cells as far as a fence post stands there. In another length of line, or in a wall, they lie hidden."""
    return [b(x, 13.55, 7.65, x + 6.2, 14.15, 8.35, 'rope', only=('north', 'south', 'up', 'down')) for x in (-6.2, 16)]


for stage, load in ((0, 'line_moths'), (1, 'line_stars')):
    @piece('line', stage, True)
    def cut_paper(load=load):
        return [b(0, 13.5, 7.6, 16, 14.2, 8.4, 'rope', east='rope', west='rope'), *tied(), b(0, 0, 7.95, 16, 14, 8.05, None, north=load, south=load)]


for stage, load in enumerate((None, 'line_towels', 'line_shirts', 'line_suits', 'line_pennants', 'line_dyed')):
    @piece('line', stage)
    def line(load=load):
        e = [b(0, 13.5, 7.6, 16, 14.3, 8.4, 'rope'), *tied()]
        if load:
            e += [b(0, 0, 7.8, 16, 14, 8.2, None, north=load, south=load)] + ([] if load == 'line_pennants' else [b(x, 12.6, 7.4, x + .7, 14.6, 8.6, 'pine_end') for x in (2, 5.6, 10, 13.6)])
        return e


@piece('beam', 0)
def beam():
    return [b(0, 8, 5, 16, 16, 11, 'beam_x', east='pine_end', west='pine_end')]


@piece('screen', 0)
def screen():
    return [b(0, 0, 7.2, 16, 16, 8.8, 'boards_y')]


@piece('screen', 1)
def screen_top():
    return [b(0, 0, 7.2, 16, 14.5, 8.8, 'boards_y'), b(0, 14.5, 6.6, 16, 16, 9.4, 'pine_x')]


def braid():
    """One oval braided rug, three cells by two: rings of rags, no two of a color side by side."""
    colors = ['#8f3a32', '#c9bd9f', '#3b4c66', '#a98a62', '#4f6b48', '#d3c9ac', '#6c4a5c', '#a35f38', '#54708f', '#8b8d8a']
    im = Image.new('RGBA', (48, 32), (0, 0, 0, 0)); rnd = random.Random(33)
    for y in range(32):
        for x in range(48):
            # an oval with a straight middle: distance to the segment between two points on the long axis
            px, py = x + .5 - 24, y + .5 - 16; q = max(-8, min(8, px)); d = math.hypot(px - q, py)
            if d <= 15:
                ring = int(d // 1.5); c = colors[ring % len(colors)]
                im.putpixel((x, y), shade(c, (8 if (x + y) % 3 == 0 else -6 if (x + y) % 3 == 1 else 0) + rnd.randint(-2, 2)))
    return im


RUG = braid()
for stage in range(6):
    picture(f'rug_{stage}', RUG.crop((stage % 3 * 16, stage // 3 * 16, stage % 3 * 16 + 16, stage // 3 * 16 + 16)))

    @piece('rug', stage)
    def rug(stage=stage):
        return [b(0, 0, 0, 16, .6, 16, None, up=f'rug_{stage}')]


# ---- tables, benches, a sawn log
def painted():
    """The craft table's boards under years of poster paint: rings of pots, wipes of brushes, drips."""
    im = Image.new('RGBA', (48, 16)); rnd = random.Random(301); base = PICTURES[HOME + 'boards_x']
    for k in range(3):
        im.paste(base, (k * 16, 0))
    colors = ('#a03a30', '#4a6c94', '#d0a838', '#5c7d4a', '#d9d6cb')
    for cx, cy, c in ((6, 5, 0), (19, 10, 1), (30, 4, 2), (41, 11, 3), (12, 12, 4)):
        for x, y in ((-1, -2), (0, -2), (1, -2), (2, -1), (2, 0), (2, 1), (1, 2), (0, 2), (-2, 0), (-2, 1)):
            put(im, cx + x, cy + y, tone(colors[c], rnd.randint(-8, 8)))
    for x, y, n, c in ((1, 9, 5, 1), (9, 2, 4, 3), (23, 5, 6, 0), (34, 13, 5, 1), (36, 2, 4, 2), (43, 6, 3, 0), (26, 13, 4, 4)):
        for i in range(n):
            put(im, x + i, y, tone(colors[c], rnd.randint(-12, 6)))
            if i < n - 2:
                put(im, x + i, y + 1, tone(colors[c], -14))
    for _ in range(26):
        put(im, rnd.randrange(48), rnd.randrange(16), rnd.choice(colors))
    return im


STAINS = painted()
for k in range(3):
    picture(f'stained_{k}', STAINS.crop((k * 16, 0, k * 16 + 16, 16)))


def trestle(x):
    return [b(x, 0, 2, x + 2, 1.5, 14, 'pine_x'), b(x + .2, 1.5, 3.5, x + 1.8, 12, 5.5, 'pine_y'), b(x + .2, 1.5, 10.5, x + 1.8, 12, 12.5, 'pine_y'), b(x, 12, 2.5, x + 2, 14, 13.5, 'pine_x')]


for stage in range(4):
    for on in (False, True):
        @piece('table', stage, on)
        def table(stage=stage, on=on):
            e = [b(0, 14, 1, 16, 16, 15, 'pine_x', up=f'stained_{stage % 3}' if on else 'boards_x', down='boards_x', east='pine_end', west='pine_end')]
            if stage in (0, 3):
                e += trestle(1.5)
            if stage in (2, 3):
                e += trestle(12.5)
            return e + [b(3.5 if stage in (0, 3) else 0, 5, 7.2, 12.5 if stage in (2, 3) else 16, 7, 8.8, 'pine_x', east='pine_end', west='pine_end')]

        @piece('bench', stage, on)
        def bench(stage=stage, on=on):
            legs = [x for x, s in ((1.5, (0, 3)), (13, (2, 3))) if stage in s]
            if on:
                return [b(0, 0, 4.5, 16, 1.5, 11.5, 'pine_x', east='pine_end', west='pine_end')] + [b(x, 1.5, 5.2, x + 1.5, 9, 10.8, 'pine_y', up='pine_end') for x in legs]
            return [b(0, 7.5, 4.5, 16, 9, 11.5, 'pine_x', east='pine_end', west='pine_end')] + [b(x, 0, 5.2, x + 1.5, 7.5, 10.8, 'pine_y') for x in legs]


def rings():
    im = flat(16, 16, '#c7a271', 303, 3)
    for y in range(16):
        for x in range(16):
            d = max(abs(x - 7.5), abs(y - 7.5)) * .55 + math.hypot(x - 7.5, y - 7.5) * .5
            if d > 4.75:
                put(im, x, y, '#5a4632')
            elif int(d * 1.15) % 2:
                put(im, x, y, '#ad8656')
    put(im, 8, 7, '#8c6640'); put(im, 9, 6, '#8c6640'); put(im, 10, 5, '#8c6640')
    return im


def bark():
    im = flat(16, 16, '#5a4632', 304, 5); rnd = random.Random(304)
    for x in range(0, 16, 2):
        y = rnd.randrange(4)
        while y < 16:
            n = rnd.randint(2, 5)
            for k in range(n):
                put(im, x + rnd.randint(0, 1), y + k, tone('#5a4632', -16))
            y += n + rnd.randint(1, 3)
    for _ in range(10):
        put(im, rnd.randrange(16), rnd.randrange(16), '#76604a')
    return im


picture('log_end', rings()); picture('log_bark', bark())


@piece('stool', 0)
def stool():
    return [b(3, 0, 3, 13, 9, 13, 'log_bark', up='log_end', down='log_end')] + [b(*q, 'log_bark') for q in ((4.5, 0, 2.3, 11.5, 8.4, 3), (4.5, 0, 13, 11.5, 8.4, 13.7), (2.3, 0, 4.5, 3, 8.4, 11.5), (13, 0, 4.5, 13.7, 8.4, 11.5))]


# ---- the stove, its pipe, its wood; a hurricane lamp; what sweeps the floor
def stove_sheet():
    s = Patches(HOME + 'stove', 48)
    s.put('door', art("""
        oooooo
        oiiiio
        oiddio
        oiiiio
        oooooo""", {'o': '#232325', 'i': '#3c3c40', 'd': '#6e5038'}))
    s.put('fire', art("""
        kkrrkk
        krooRk
        rooyor
        RoyyoR
        eReReR""", {'k': '#2a1712', 'r': '#8a2f16', 'R': '#b0431a', 'o': '#d8752a', 'y': '#f2c45a', 'e': '#6b2514'}))
    s.put('lids', art("""
        iiiiiiiiiii
        iiooiiiiiii
        ioiioiiooii
        ioiioioiioi
        iiooiioiioi
        iiiiiiiooii
        iiiiiiiiiii
        iiiiiiiiiii
        iiiiiiiiiii
        iiiiiiiiiii
        iiiiiiiiiii""", {'i': '#38383b', 'o': '#1f1f21'}))
    s.put('pad', speck(flat(16, 15, '#777b78', 306, 4), 306, ['#8a5a3c', '#5f6360'], .05))
    s.put('collar', flat(6, 6, '#5a5f5c', 307, 4)); s.put('nickel', flat(4, 4, '#a7aaa6', 308, 6))
    s.put('split', art("""
        bbbbbb
        bwwwwb
        wWwWww
        wwWwwW""", {'b': '#5a4632', 'w': '#c7a271', 'W': '#ad8656'}))
    return s


SHEETS['stove'] = stove_sheet()


def glow(e, n=15):
    e['shade'] = False; e['neoforge_data'] = {'block_light': n, 'sky_light': 0}
    return e


for on in (False, True):
    @piece('stove', 0, on)
    def stove(on=on):
        s = SHEETS['stove']; legs = [b(x, 1, z, x + 1.5, 3, z + 1.5, 'stove_black') for x in (3.5, 11) for z in (4.5, 11.5)]
        body = [b(0, 0, 1, 16, 1, 16, '@pad', s, only=['up', 'north', 'east', 'west']), b(3.5, 3, 4, 12.5, 13, 13, 'stove_black'), b(3, 6, 3.6, 13, 7, 13.4, 'stove_black'), b(2.6, 13, 3.2, 13.4, 14, 13.8, 'stove_black', s, up='@lids'),
                b(6.5, 14, 8, 9.5, 16, 11, 'stove_black')]
        if on:
            return 'stove', legs + body + [glow(b(5, 7.4, 3.3, 11, 12.4, 3.6, None, s, north='@fire')), b(11, 7.4, -1.6, 11.6, 12.4, 3.6, '@door', s), b(4.6, 7, 3, 5, 12.8, 3.6, 'stove_black'), b(4.6, 6.6, 2.2, 11.4, 7.1, 3.6, 'stove_black')]
        return 'stove', legs + body + [b(5, 7.4, 3, 11, 12.4, 3.6, '@door', s), b(5.4, 9.4, 2.4, 6.2, 10.4, 3, '@nickel', s), b(4.6, 6.6, 2.2, 11.4, 7.1, 3.6, 'stove_black')]


@piece('pipe', 0)
def pipe():
    return [b(6.5, 0, 8, 9.5, 16, 11, 'stove_black'), b(6.2, 7, 7.7, 9.8, 8, 11.3, 'iron')]


@piece('pipe', 1)
def elbow():
    return 'stove', [b(6.5, 0, 8, 9.5, 11, 11, 'stove_black'), b(6.5, 8, 11, 9.5, 11, 16, 'stove_black'), b(5, 6.5, 14.8, 11, 12.5, 16, '@collar', SHEETS['stove']), b(6.2, 7, 7.7, 9.8, 8, 11.3, 'iron')]


@piece('woodbox', 0)
def woodbox():
    s = SHEETS['stove']
    logs = [b(x, y, 5, x + 3.6, y + 3, 14, 'log_bark', s, north='@split') for x, y in ((2.2, 4.5), (6.2, 4.8), (10.2, 4.4), (4.1, 7.6), (8.2, 7.8))]
    return 'stove', [b(1, 0, 4, 15, 5, 5, 'boards_x'), b(1, 0, 14, 15, 9, 15, 'boards_x'), b(1, 0, 5, 2, 7, 14, 'boards_x'), b(14, 0, 5, 15, 7, 14, 'boards_x'), b(2, 0, 5, 14, 1, 14, 'boards_x')] + logs


def lamp_sheet():
    s = Patches(HOME + 'lamp', 32)
    s.put('globe', art("""
        gGgg
        ggfg
        gGfg
        gggg
        gwwg""", {'g': '#a9b7ae', 'G': '#c6d2ca', 'f': '#7f8d86', 'w': '#d6cfb6'}))
    s.put('lit', art("""
        aAaa
        ayya
        aYya
        ayYa
        awwa""", {'a': '#d8953a', 'A': '#e8b45c', 'y': '#f6dc8c', 'Y': '#fff2bf', 'w': '#d6cfb6'}))
    s.put('red', flat(6, 6, '#8a3029', 311, 5)); s.put('wire', flat(8, 8, '#6d716e', 312, 5)); s.put('dark', flat(6, 6, '#2c2c2e', 313, 3))
    return s


SHEETS['lamp'] = lamp_sheet()
for on in (False, True):
    @piece('lamp', 0, on)
    def lamp(on=on):
        s = SHEETS['lamp']; g = b(6, 3, 6, 10, 8, 10, '@lit' if on else '@globe', s, up=None, down=None)
        return 'lamp', [b(5, 0, 5, 11, 2, 11, '@red', s), b(5.8, 2, 5.8, 10.2, 3, 10.2, '@dark', s), glow(g) if on else g, b(5.6, 8, 5.6, 10.4, 9, 10.4, '@dark', s), b(6.4, 9, 6.4, 9.6, 11, 9.6, '@red', s),
                        b(4.6, 1.5, 7.6, 5.2, 10, 8.4, '@wire', s), b(10.8, 1.5, 7.6, 11.4, 10, 8.4, '@wire', s), b(4.6, 10, 7.6, 11.4, 10.6, 8.4, '@wire', s), b(6, 10.6, 7.7, 6.5, 12.8, 8.3, '@wire', s), b(9.5, 10.6, 7.7, 10, 12.8, 8.3, '@wire', s),
                        b(6, 12.8, 7.7, 10, 13.3, 8.3, '@wire', s)]


def broom_sheet():
    s = Patches(HOME + 'broom', 32)
    s.put('straw', art("""
        rrrrrr
        sSssSs
        sSssSs
        SssSss
        sSssSs
        s.Ss.S""", {'r': '#8f3a32', 's': '#c2a052', 'S': '#a38440', '.': '#8a6d34'}))
    s.put('mop', art("""
        cCccCc
        CccCcc
        cCccCc
        ccCccC
        CcccCc
        c.Cc.c""", {'c': '#cfc9b6', 'C': '#aaa38e', '.': '#8f8976'}))
    s.put('bucket', art("""
        ssssss
        gGgggg
        gGgggd
        gggggd
        gGgggd
        dddddd""", {'s': '#c3c8c4', 'g': '#9aa09c', 'G': '#b4bab6', 'd': '#747a76'}))
    s.put('water', flat(6, 6, '#6f8486', 321, 4)); s.put('pan', flat(6, 6, '#3f5877', 322, 4))
    return s


SHEETS['broom'] = broom_sheet()


def bucket(s, x, z, fill='@water'):
    return [b(x, 0, z, x + 6, 1, z + 6, '@bucket', s), b(x, 1, z, x + 6, 6, z + .8, '@bucket', s), b(x, 1, z + 5.2, x + 6, 6, z + 6, '@bucket', s), b(x, 1, z + .8, x + .8, 6, z + 5.2, '@bucket', s), b(x + 5.2, 1, z + .8, x + 6, 6, z + 5.2, '@bucket', s),
            b(x + .8, 1, z + .8, x + 5.2, 4.6, z + 5.2, None, s, up=fill)]


@piece('broom', 0)
def broom():
    s = SHEETS['broom']
    return 'broom', [b(2, 0, 13, 8, 6, 15, '@straw', s), b(4.5, 6, 13.6, 5.5, 23, 14.6, 'pine_y', up='pine_end')] + [b(9, 0, 9.5, 15, .8, 14.5, '@pan', s), b(9, .8, 13.7, 15, 4, 14.5, '@pan', s), b(11.6, 2.4, 14.5, 12.6, 8, 15.4, '@pan', s)]


@piece('broom', 1)
def broom_alone():
    s = SHEETS['broom']
    return 'broom', [b(5, 0, 13, 11, 6, 15, '@straw', s), b(7.5, 6, 13.6, 8.5, 23, 14.6, 'pine_y', up='pine_end')]


@piece('broom', 2)
def mop():
    s = SHEETS['broom']
    return 'broom', [b(2, 0, 12.6, 8, 6, 15.4, '@mop', s), b(4.5, 6, 13.6, 5.5, 23, 14.6, 'pine_y', up='pine_end')] + bucket(s, 9, 9)


# ---- the waterfront: a canoe five cells long, paddles, kapok vests, the buddy board
def canoe_sheet():
    s = Patches(HOME + 'canoe', 48)
    hull = flat(16, 9, '#8a3630', 331, 3)
    for x in range(16):
        put(hull, x, 1, '#d3c9ac'); put(hull, x, 8, '#6e2a26')
    for x, y in ((3, 5), (4, 5), (5, 6), (11, 4), (12, 4)):
        put(hull, x, y, '#a4574c')
    s.put('hull', hull); s.put('keel', flat(9, 16, '#7a2e29', 332, 3))
    ribs, floor = flat(16, 9, '#b98f5c', 333, 4), flat(9, 16, '#b98f5c', 334, 4)
    for x in range(1, 16, 4):
        for y in range(9):
            put(ribs, x, y, '#8c6640'); put(ribs, x + 1, y, '#9c7448'); put(floor, y, x, '#8c6640'); put(floor, y, x + 1, '#9c7448')
    s.put('ribs', ribs); s.put('floor', floor); s.put('cane', art("""
        wbwbwbwb
        bwbwbwbw
        wbwbwbwb
        bwbwbwbw""", {'w': '#c9b27c', 'b': '#a08a58'}))
    return s


SHEETS['canoe'] = canoe_sheet()


def canoe_boxes(stage, over):
    """A cell of it, bow to the north. Its sides run straight from the stem to the full width, 22.5 degrees off the keel on either side."""
    s = SHEETS['canoe']; e = []; lift = 8

    def c(x0, y0, z0, x1, y1, z1, all_, spin=None, **faces):
        if over:
            y0, y1 = 16 - y1 + lift, 16 - y0 + lift
            if 'up' in faces or 'down' in faces:
                faces['up'], faces['down'] = faces.get('down', all_), faces.get('up', all_)
        e.append(b(x0, y0, z0, x1, y1, z1, all_, s, spin=spin, **faces))

    def sides(a, y0, d, y1, z0, z1, all_, spin=0, **faces):
        """The same length on both sides of the keel, so many pixels in from the skin; `inside` is its inner face."""
        inner = faces.pop('inside', None)
        for m in (0, 1):
            turn = {'origin': [8, 8, 1.2], 'axis': 'y', 'angle': 22.5 if m else -22.5} if spin else None
            skin = 8 if spin else 15 if m else 1
            x0, x1 = (skin - d, skin - a) if m else (skin + a, skin + d)
            c(x0, y0, z0, x1, y1, z1, all_, spin=turn, **({('west' if m else 'east'): inner} if inner else {}), **faces)

    def length(z0, z1, spin=0, bilge=0, keel=True):
        sides(1.2, 4.1, 3, 6.1, z0 + bilge, z1, '@hull', spin, up='@floor', down='@keel')
        sides(0, 5.7, 1.2, 11.5, z0, z1, '@hull', spin, up='@floor', down='@keel', inside='@ribs')
        sides(-.3, 11.5, 1.4, 12.5, z0, z1, 'pine_y', spin, north='pine_end', south='pine_end', east='pine_x', west='pine_x')
        if keel:
            c(4, 3.5, z0, 12, 4.5, z1, '@keel', up='@floor', north=('@hull', 0, 0), south=('@hull', 0, 0), east=('@hull', 0, 6), west=('@hull', 0, 6))
    if stage == 2:
        length(0, 16); c(1.2, 9.6, 6.4, 14.8, 10.6, 9.6, 'pine_x', up='pine_x', down='pine_x'); c(4, 10.6, 6.6, 12, 10.9, 9.4, '@cane')
    elif stage == 1:
        length(2.1, 16)
        if over:
            # A sawhorse under each shoulder: the rails rest on its beam.
            e.append(b(0, 9.4, 7, 16, 11.5, 9, 'pine_x', east='pine_end', west='pine_end'))
            for x in (1.4, 13.2):
                for turn in (22.5, -22.5):
                    e.append(b(x, -.55, 7.4, x + 1.4, 10.4, 8.6, 'pine_y', spin={'origin': [8, 10.4, 8], 'axis': 'x', 'angle': turn}))
                e.append(b(x + .1, 3.2, 5.4, x + 1.3, 4.2, 10.6, 'pine_y'))
        else:
            e.extend([b(1.4, 2.7, 10, 14.6, 3.4, 11, 'rope'), b(.2, 3, 10, .9, 13, 11, 'rope'), b(15.1, 3, 10, 15.8, 13, 11, 'rope')] + [b(x, 13, 10.2, x + .7, 32, 10.9, 'rope') for x in (.2, 15.1)])
    else:
        length(1.2, 19.4, 1, 6, keel=False)
        for half, z0, z1 in ((4, 14.2, 18.1), (3.3, 12.4, 14.2), (2.7, 11, 12.4), (2, 9.3, 11), (1.3, 7.7, 9.3), (.8, 1.9, 7.7)):
            c(8 - half, 4.1, z0, 8 + half, 5.1, z1, '@keel', up='@floor', north=('@hull', 0, 0), south=('@hull', 0, 0), east=('@hull', 0, 6), west=('@hull', 0, 6))
        c(7.2, 4.6, .3, 8.8, 14, 1.9, '@hull', up='pine_end', down='@keel'); c(6.8, 11.9, 1.9, 9.2, 12.8, 5, 'pine_y', north='pine_end', south='pine_end'); c(5.8, 11.9, 5, 10.2, 12.8, 7.6, 'pine_y', north='pine_end', south='pine_end')
    return e


for stage in range(3):
    for on in (False, True):
        @piece('canoe', stage, on)
        def canoe(stage=stage, on=on):
            return 'canoe', canoe_boxes(stage, on)


def water_sheet():
    s = Patches(HOME + 'waterfront', 48)
    for n, tip in (('red', '#8f3a32'), ('blue', '#3f5877'), ('yellow', '#c8a038')):
        s.put('blade_' + n, art("""
            .pp.
            pppp
            pPpp
            pPpp
            tttt
            tttt
            tttt
            .tt.""", {'p': '#c39a64', 'P': '#ad8656', 't': tip}))
    s.put('shaft', flat(2, 14, '#c39a64', 341, 5)); s.put('grip', flat(3, 2, '#8c6640', 342, 4))
    vest = art("""
        oo..oo
        oOo.oO
        ooOooo
        oobboo
        kkkkkk
        ooOooo
        oooOoo
        kkkkkk
        oooooo
        OooOoO""", {'o': '#c8682c', 'O': '#a9531f', 'b': '#e0c9a0', 'k': '#d9d6cb', '.': '#c8682c'})
    for x in (2, 3):
        vest.putpixel((x, 0), (0, 0, 0, 0))
    vest.putpixel((3, 1), (0, 0, 0, 0))
    s.put('vest', vest); s.put('vest_side', flat(3, 10, '#a9531f', 343, 4)); s.put('vest_top', flat(6, 3, '#b65c25', 345, 4)); s.put('hook', flat(3, 3, '#6d716e', 344, 5))
    return s


SHEETS['waterfront'] = water_sheet()


@piece('paddles', 0)
def paddles():
    s = SHEETS['waterfront']; e = [b(1, 10, 15, 15, 12, 16, 'pine_x')]
    for x, n in ((2, 'red'), (6.4, 'blue'), (10.8, 'yellow')):
        e += [b(x, .5, 14, x + 3.2, 8.5, 14.7, ('@blade_' + n), s), b(x + 1.1, 8.5, 13.9, x + 2.1, 21, 14.8, '@shaft', s), b(x + .3, 21, 13.8, x + 2.9, 22.4, 14.9, '@grip', s), b(x + .3, 10.4, 13.4, x + 1, 11.4, 15, 'pine_end'), b(x + 2.2, 10.4, 13.4, x + 2.9, 11.4, 15, 'pine_end')]
    return 'waterfront', e


@piece('vests', 0)
def vests():
    s = SHEETS['waterfront']; e = [b(0, 12, 15, 16, 14, 16, 'pine_x')]
    for x in (1, 9):
        e += [b(x, 2, 12.4, x + 6, 12, 15, '@vest', s, east='@vest_side', west='@vest_side', up='@vest_top', down='@vest_top'), b(x + 2.6, 11.4, 13, x + 3.4, 13, 15, '@hook', s)]
    return 'waterfront', e


def buddy(stage):
    """The buddy board: a tag to a swimmer, white side out when they are out of the water. One has rusted to its hook, red side out."""
    im = flat(16, 14, '#3f5877', 351, 3)
    for x in range(16):
        put(im, x, 0, '#2c3d54'); put(im, x, 13, '#2c3d54')
    for x in range(3, 13):
        put(im, x, 1, '#d9d6cb' if x not in (5, 9) else '#3f5877')
        put(im, x, 2, '#d9d6cb' if x % 3 else '#3f5877')
    for row in range(3):
        for col in range(5):
            x, y = 1 + col * 3, 4 + row * 3; red = row < stage
            put(im, x, y, '#8d9290'); put(im, x + 1, y, '#8d9290')
            for i in range(2):
                for j in range(2):
                    put(im, x + i, y + j, '#b0403a' if red else '#d9d6cb')
            put(im, x, y, '#6d716e')
    for i in range(2):
        for j in range(2):
            put(im, 13 + i, 10 + j, '#6b3a26' if i + j else '#4a2a1c')
    put(im, 13, 12, '#59432f'); put(im, 14, 12, '#59432f')
    return im


for stage in range(4):
    board = Image.new('RGBA', (16, 16), (*rgb('#2c3d54'), 255)); board.paste(buddy(stage), (0, 1)); picture(f'tags_{stage}', board)

    @piece('tags', stage)
    def tags(stage=stage):
        return [b(0, 1, 14.8, 16, 15, 16, 'pine_x', north=f'tags_{stage}')]


# ---- what the walls carry: scores, chores, pennants, papers, photographs by year
def sheet_of_paper(seed, base='#d9d3c0', w=14, h=14):
    im = flat(w, h, base, seed, 2)
    for x in range(w):
        put(im, x, h - 1, tone(base, -22))
    for y in range(h):
        put(im, w - 1, y, tone(base, -14))
    return im


def chart():
    """The inspection scores: six ruled rows, a red line where the printed days end, and the pencil going on past it."""
    im = sheet_of_paper(401)
    for x in (1, 2, 3, 5, 6, 8, 9, 10):
        put(im, x, 1, '#8f3a32')
    for row in range(5):
        y = 3 + row * 2
        for x in range(13):
            put(im, x, y, '#bdb59d')
        for x in range(2, 13, 2):
            put(im, x, y + 1, '#4a4a55' if x < 10 else '#6a6a75')
        put(im, 0, y + 1, '#3f5877')
    for y in range(2, 13):
        put(im, 9, y, '#a8473c')
    return im


CHORES = ('#8f3a32', '#c8a038', '#4f6b48', '#d3c9ac', '#3f5877', '#a35f38')


def wheel(turn):
    """Six cabins on the board's rim and six chores on a disc that turns, a notch a day."""
    im = grain('#a98458', 402, 'y').crop((0, 0, 14, 14))
    for y in range(14):
        for x in range(14):
            dx, dy = x - 6.5, y - 6.5; d = math.hypot(dx, dy)
            if d < 6.1:
                a = (math.degrees(math.atan2(dx, -dy)) - turn * 60 + 30) % 360
                c = CHORES[int(a // 60)]
                put(im, x, y, tone(c, -26 if d > 5.2 else 6 if d < 2.2 else 0))
    for x, y in ((6, 6), (7, 6), (6, 7), (7, 7)):
        put(im, x, y, '#2f3032')
    for x, y in ((6, 0), (7, 0), (6, 1), (7, 1)):
        put(im, x, y, '#d9d6cb')
    put(im, 6, 2, '#2f3032'); put(im, 7, 2, '#2f3032')
    return im


def pennant(c, band, seed):
    im = Image.new('RGBA', (16, 10), (0, 0, 0, 0))
    for x in range(16):
        reach = 5 - x * 4.4 / 15
        for y in range(10):
            if abs(y + .5 - 5) <= reach:
                put(im, x, y, band if x < 2 else tone(c, (-6 if y > 5 else 4)))
    for x, y in ((4, 3), (4, 4), (4, 5), (5, 6), (6, 5), (6, 4), (7, 6), (8, 5), (8, 4), (8, 3)):
        put(im, x, y, band)
    for x in (10, 11, 12):
        put(im, x, 5, tone(band, -10))
    return im


def papers():
    out = []
    # the camp's map: the lake, the road, six cabins, the hall, and an X
    im = sheet_of_paper(411, '#cfc6a4')
    for x, y in ((x, y) for x in range(1, 6) for y in range(1, 5) if (x, y) not in ((1, 4), (5, 1), (5, 4))):
        put(im, x, y, '#5f7f94')
    for y in range(3, 13):
        put(im, 7, y, '#a98a62')
    for x, y in ((5, 6), (5, 8), (5, 10), (9, 6), (9, 8), (9, 10)):
        put(im, x, y, '#5a4632'); put(im, x + (1 if x > 7 else -1), y, '#5a4632')
    for x, y in ((11, 2), (12, 3), (11, 4), (2, 7), (1, 9), (2, 11), (12, 7), (12, 11), (11, 12)):
        put(im, x, y, '#5c7d4a')
    for x, y in ((9, 2), (10, 1), (8, 1), (8, 3), (10, 3)):
        put(im, x, y, '#a03a30')
    out.append(im)
    # leaves of three
    im = sheet_of_paper(412)
    for x in range(2, 12):
        put(im, x, 1, '#8f3a32')
    for cx, cy in ((6, 5), (3, 8), (9, 8)):
        for x, y in ((0, -1), (-1, 0), (0, 0), (1, 0), (-1, 1), (0, 1), (1, 1), (0, 2)):
            put(im, cx + x, cy + y, '#4f6b48' if x or y > 1 else '#6d8a5c')
    for y in range(8, 12):
        put(im, 6, y, '#7a5a3a')
    for x in (3, 4, 5, 8, 9, 10):
        put(im, x, 12, '#55555e')
    out.append(im)
    # the fire rules
    im = sheet_of_paper(413, '#dccfae')
    for x in range(1, 13):
        put(im, x, 1, '#8f3a32'); put(im, x, 2, '#8f3a32')
    for x, y, c in ((6, 4, '#d8752a'), (5, 5, '#d8752a'), (6, 5, '#f2c45a'), (7, 5, '#d8752a'), (5, 6, '#b0431a'), (6, 6, '#f2c45a'), (7, 6, '#b0431a'), (4, 7, '#5a4632'), (5, 7, '#5a4632'), (6, 7, '#5a4632'), (7, 7, '#5a4632'), (8, 7, '#5a4632')):
        put(im, x, y, c)
    for y, n in ((9, 9), (10, 7), (11, 10), (12, 6)):
        for x in range(2, 2 + n):
            if x % 4 != 1:
                put(im, x, y, '#55555e')
    out.append(im)
    # the swimming test
    im = sheet_of_paper(414, '#cfd6d2')
    for x in range(1, 13):
        put(im, x, 1, '#3f5877')
        for y in (5, 6, 7):
            put(im, x, y, '#6f8fa8' if (x + y) % 3 else '#8fabc0')
    for x, y in ((6, 4), (7, 4), (5, 5), (4, 5), (8, 4)):
        put(im, x, y, '#c39a7a')
    for y, n in ((9, 10), (10, 8), (11, 9), (12, 4)):
        for x in range(2, 2 + n):
            if x % 5 != 3:
                put(im, x, y, '#55555e')
    out.append(im)
    # four postcards, not quite straight
    im = Image.new('RGBA', (14, 14), (0, 0, 0, 0))
    for x0, y0, a, c in ((0, 1, '#8fabc0', '#5c7d4a'), (8, 0, '#d8a05a', '#8f3a32'), (1, 8, '#a9c0bb', '#a98a62'), (8, 7, '#b7c4cf', '#d9d6cb')):
        for x in range(6):
            for y in range(5):
                put(im, x0 + x, y0 + y, '#ddd6c2' if x in (0, 5) or y in (0, 4) else a if y < 2 else c)
        put(im, x0 + 3, y0, '#a03a30')
    put(im, 10, 9, '#5a4632'); put(im, 11, 9, '#5a4632')
    out.append(im)
    # torn squares of newspaper on a nail
    im = Image.new('RGBA', (14, 14), (0, 0, 0, 0))
    for k, (x0, y0) in enumerate(((3, 3), (4, 4), (4, 3))):
        for x in range(7):
            for y in range(8):
                if (x, y) not in ((6, 7), (0, 7), (6, 0)):
                    put(im, x0 + x, y0 + y, tone('#b9b5a8', k * 5 - 6))
    for y in (5, 6, 8, 9):
        for x in range(5, 10):
            if (x + y) % 4:
                put(im, x, y, '#7d7a72')
    put(im, 7, 3, '#2f3032'); put(im, 7, 2, '#6d716e')
    out.append(im)
    return out


def photograph(year):
    """A cabin row by row in front of the pines, a new lot every summer, and at the end of the row the same person in the same coat."""
    rnd = random.Random(420 + year); warm = 1 - year / 5
    im = Image.new('RGBA', (16, 16), (*rgb('#5a4632'), 255))

    def old(c):
        r, g, bl = rgb(c); m = (r * 30 + g * 59 + bl * 11) // 100; s = (min(255, m + 26), min(255, m + 8), max(0, m - 18))
        return tuple(round(a * (1 - warm) + z * warm) for a, z in zip((r, g, bl), s))
    for y in range(3, 13):
        for x in range(1, 15):
            put(im, x, y, '#d6cdb6')
    for y in range(4, 11):
        for x in range(2, 14):
            put(im, x, y, old('#3f5340' if y < 7 else '#8d8a68' if y > 9 else '#4c5f49') if (x * 7 + y * 5 + year) % 5 else old('#33452f'))
    shirts = ('#8f3a32', '#d9d6cb', '#3f5877', '#c8a038', '#4b7472', '#d3c9ac'); hair = ('#5a4632', '#33302c', '#a98a4a', '#7a4a2c')
    for row, xs in ((0, (3, 5, 7, 9)), (1, (2, 4, 6, 8, 10))):
        for x in xs:
            y = 5 + row * 2; put(im, x, y, old(rnd.choice(('#d9b08c', '#a87a58', '#c69a76')))); put(im, x, y + 1, old(rnd.choice(shirts)))
            if row:
                put(im, x, y + 2, old('#6a6a55'))
            if rnd.random() < .6:
                put(im, x, y - 1, old(rnd.choice(hair)))
    put(im, 12, 4, old('#2f2b28')); put(im, 12, 5, old('#d9c0a4'))
    for y in range(6, 10):
        put(im, 12, y, old('#2c3036')); put(im, 11, y, old('#363b42') if y < 8 else im.getpixel((11, y))[:3])
    put(im, 12, 7, '#e4e2d8'); put(im, 12, 10, old('#24272b'))
    for x in (6, 7, 8, 9):
        put(im, x, 13, '#b08d3e')
    return im


CHART = Image.new('RGBA', (16, 16), (*rgb('#7a5a3a'), 255)); CHART.paste(chart(), (1, 1)); picture('chart', CHART)


@piece('chart', 0)
def chart_piece():
    return [b(1, 1, 15.5, 15, 15, 16, 'pine_x', north='chart')]


SHEETS['wheel'] = Patches(HOME + 'wheel', 48)
for stage in range(6):
    SHEETS['wheel'].put(f'turn_{stage}', wheel(stage))

    @piece('wheel', stage)
    def wheel_piece(stage=stage):
        return 'wheel', [b(1, 1, 15.2, 15, 15, 16, 'pine_x', SHEETS['wheel'], north=f'@turn_{stage}')]


SHEETS['papers'] = Patches(HOME + 'papers', 48)
for stage, im in enumerate(papers()):
    SHEETS['papers'].put(f'paper_{stage}', im)

    @piece('poster', stage)
    def poster(stage=stage):
        return 'papers', [b(1, 1, 15.8, 15, 15, 15.9, None, SHEETS['papers'], north=f'@paper_{stage}')]


SHEETS['pennants'] = Patches(HOME + 'pennants', 48)
for stage, (c, band) in enumerate((('#8f3a32', '#d3c9ac'), ('#3b4c66', '#c8a038'), ('#4f6b48', '#d3c9ac'), ('#6c4a5c', '#d3c9ac'), ('#a35f38', '#4b7472'), ('#c8a038', '#35353a'))):
    SHEETS['pennants'].put(f'pennant_{stage}', pennant(c, band, stage))

    @piece('pennant', stage)
    def pennant_piece(stage=stage):
        return 'pennants', [b(0, 3, 15.7, 16, 13, 15.8, None, SHEETS['pennants'], north=f'@pennant_{stage}')]

for stage in range(6):
    picture(f'photos_{stage}', photograph(stage))

    @piece('photos', stage)
    def photos(stage=stage):
        return [b(.5, 2.5, 15.2, 15.5, 13.5, 16, 'beam_x', north=f'photos_{stage}')]


# ---- games, crafts, things from the woods
def table_sheet():
    s = Patches(HOME + 'tabletop', 48); rnd = random.Random(430)
    board = Image.new('RGBA', (10, 10))
    for y in range(10):
        for x in range(10):
            put(board, x, y, '#7a5a3a' if x in (0, 9) or y in (0, 9) else ('#8f3a32', '#2f3032')[(x + y) % 2])
    s.put('checks', board); s.put('red', flat(4, 4, '#b8463a', 431, 5)); s.put('black', flat(4, 4, '#3a3a40', 432, 5))
    s.put('card', art("""
        wwww
        wrww
        wwww
        wwrw
        wwww""", {'w': '#ddd8ca', 'r': '#a03a30'})); s.put('back', art("""
        bbbb
        bBBb
        bBBb
        bBBb
        bbbb""", {'b': '#ddd8ca', 'B': '#3f5877'}))
    s.put('comic', art("""
        yyyyyy
        yrrryy
        bbwbbb
        bwwwbb
        bbrrbb
        grrrgg
        gggrgg
        wwwwww""", {'y': '#d6b23c', 'r': '#a03a30', 'b': '#6f8fa8', 'w': '#ddd8ca', 'g': '#5c7d4a'}))
    s.put('pages', art("""
        wwwwwwwwww
        wrwbwwgwyw
        wrrbwwggyw
        wwwwwwwwww
        wbbgwwrryw
        wbgwwwrwyw
        wwwwwwwwww
        wkkkwwkkkw""", {'w': '#ddd8ca', 'r': '#b8685a', 'b': '#7f9cb4', 'g': '#88a378', 'y': '#d8c070', 'k': '#6a6a75'}))
    puzzle = Image.new('RGBA', (11, 8), (0, 0, 0, 0))
    for y in range(8):
        for x in range(11):
            done = x < 7 or y < 3 or (x, y) in ((7, 3), (8, 3), (7, 5), (9, 6))
            if done and (x, y) not in ((3, 5), (4, 5), (4, 6)):
                c = '#8fabc0' if y < 3 else '#4f6b48' if y < 5 else '#c8a038'
                put(puzzle, x, y, tone(c, -16 if (x % 3 == 2 or y % 3 == 2) else rnd.randint(-4, 6)))
    s.put('puzzle', puzzle); s.put('box', flat(6, 4, '#4b7472', 433, 5))
    s.put('yoyo', art("""
        rrr
        ryr
        rrr""", {'r': '#a03a30', 'y': '#d6b23c'})); s.put('steel', flat(8, 4, '#a4a9a6', 434, 8)); s.put('ball', flat(3, 3, '#c0504a', 435, 6))
    s.put('mug', art("""
        nnn
        wwv
        wwv
        wvv""", {'n': '#3b4c66', 'w': '#d9d6cb', 'v': '#bdb9ab'})); s.put('cocoa', flat(3, 3, '#5b3a26', 436, 4))
    for n, c in (('pot_red', '#a03a30'), ('pot_blue', '#4a6c94'), ('pot_yellow', '#d0a838'), ('pot_white', '#d9d6cb')):
        im = flat(3, 3, '#c9c6ba', 437, 3)
        for x in range(3):
            put(im, x, 0, c)
        put(im, 1, 1, c); s.put(n, im); s.put(n + '_top', flat(3, 3, c, 438, 5))
    s.put('wood', flat(8, 8, '#b98f5c', 439, 4)); s.put('hole', art("""
        ..kk..
        .kkkk.
        .kkkk.
        ..kk..""", {'k': '#2a2018', '.': '#b98f5c'}))
    s.put('half', art("""
        bbbbbb
        bbkkbw
        bkkkkw
        bkkkkw
        bbkkww
        bbbwww""", {'b': '#4a6c94', 'k': '#2a2018', 'w': '#b98f5c'})); s.put('blue', flat(6, 6, '#4a6c94', 440, 5)); s.put('door', art("""
        bbbbbb
        bbkkbb
        bkkkkb
        bkkkkb
        bbkkbb
        bybbyb""", {'b': '#4a6c94', 'k': '#2a2018', 'y': '#d0a838'}))
    s.put('bare', art("""
        wwWwww
        wwkkww
        wkkkkW
        wkkkkw
        wwkkww
        Wwwwww""", {'w': '#b98f5c', 'W': '#a37c4c', 'k': '#2a2018'})); s.put('roof', flat(8, 8, '#a03a30', 441, 6)); s.put('plain_roof', flat(8, 8, '#9c7448', 442, 5)); s.put('rim', flat(8, 2, '#a03a30', 444, 5)); s.put('flask', flat(3, 5, '#8f3a32', 445, 5))
    s.put('loom', art("""
        rkrkrkrk
        kabacabk
        rbababar
        kabacabk
        rcacabar
        k.b.a.bk
        r.b.a.br
        krkrkrkr""", {'r': '#a03a30', 'k': '#7a2c26', 'a': '#d0a838', 'b': '#4a6c94', 'c': '#5c7d4a', '.': '#c9bd9f'}))
    s.put('gimp', art("""
        ryry
        yryr
        ryry
        yryr""", {'r': '#a03a30', 'y': '#d6b23c'})); s.put('gimp_b', art("""
        bwbw
        wbwb
        bwbw
        wbwb""", {'b': '#3f5877', 'w': '#d9d6cb'})); s.put('board', flat(8, 6, '#8c6640', 443, 4))
    return s


SHEETS['tabletop'] = table_sheet()


def flatly(key, x0, y, z0, w, h, s, thick=.4, spin=None, edge=None):
    """Something lying flat, its writing turned to whoever stands in front."""
    return b(x0, y, z0, x0 + w, y + thick, z0 + h, None, s, spin=spin, up='@!' + key, **({} if not edge else {f: '@' + edge for f in ('north', 'south', 'east', 'west')}))


GAMES = (
    lambda s: [b(3, 0, 3, 13, 1, 13, 'pine_x', s, up='@checks')] + [b(x, 1, z, x + 1, 1.6, z + 1, '@red', s) for x, z in ((4, 4), (6, 4), (8, 4), (10, 4), (5, 5), (9, 5), (7, 7))] + [b(x, 1, z, x + 1, 1.6, z + 1, '@black', s) for x, z in ((11, 11), (9, 11), (5, 11), (10, 10), (6, 10), (8, 8))] + [b(13.6, 0, 6, 14.6, 1.4, 7, '@red', s), b(1.4, 0, 9, 2.4, 1, 10, '@black', s)],
    lambda s: [b(6, 0, 7, 10, 1.4, 12, '@card', s, up='@!back')] + [flatly('card', x, y, z, 4, 5, s, .2) for x, y, z in ((2, 0, 2), (4, .2, 2.4), (6.2, .4, 2), (11, 0, 7.4))] + [flatly('back', 1.6, 0, 9, 4, 5, s, .2), flatly('back', 11.4, 0, 1.4, 4, 5, s, .2)],
    lambda s: [flatly('comic', 1.6, y, 3 + y, 6, 8, s, .5, edge='steel') for y in (0, .5, 1)] + [flatly('pages', 6 + 2.4, 0, 3, 7, 8, s, .4)],
    lambda s: [flatly('puzzle', 2, 0, 4, 11, 8, s, .4)] + [b(9.6, 0, 11.4, 14.6, 2, 14.6, '@box', s)] + [b(x, 0, z, x + 1.2, .4, z + 1.2, '@' + c, s) for x, z, c in ((3, 1.8, 'red'), (6, 2, 'box'), (12.6, 7, 'pot_yellow_top'), (9, 1.6, 'pot_white_top'))],
    lambda s: [b(x, 0, z, x + .8, .8, z + .8, '@steel', s) for x, z in ((4, 5), (6, 4), (5, 8), (8, 6.6), (3.4, 10))] + [b(10, 0, 9, 11.6, 1.6, 10.6, '@ball', s), b(10, 0, 3, 13, 1.6, 6, '@yoyo', s), b(8.4, 0, 3.4, 10, .3, 3.8, '@gimp', s), b(6.8, 0, 3.4, 8.4, .3, 3.8, '@gimp', s)],
    lambda s: [b(x, 0, z, x + 3, 4, z + 3, '@mug', s, up='@cocoa') for x, z in ((3, 4), (9.6, 7))] + [b(6, 1, 5, 6.6, 3, 6, '@steel', s), b(12.6, 1, 8, 13.2, 3, 9, '@steel', s), b(5.6, 0, 10, 8.6, 5, 13, '@flask', s, up='@steel'), b(6, 5, 10.4, 8.2, 6, 12.6, '@steel', s)])


def birdhouse(front, side, roof, s):
    lean = lambda angle: {'origin': [8, 8.4, 8], 'axis': 'z', 'angle': angle}
    return [b(4, 0, 5, 12, .8, 12, 'pine_x'), b(5, .8, 5.6, 11, 6.8, 11, '@' + side, s, north='@' + front), b(6.4, 6.8, 5.7, 9.6, 7.7, 10.9, '@' + side, s), b(7.4, 7.7, 5.7, 8.6, 8.2, 10.9, '@' + side, s),
            b(2.8, 8.4, 4.6, 8, 9.2, 12, '@' + roof, s, spin=lean(22.5)), b(8, 8.4, 4.6, 13.2, 9.2, 12, '@' + roof, s, spin=lean(-22.5)), b(7.6, 1.8, 4.6, 8.4, 2.6, 5.6, 'pine_end')]


CRAFTS = (
    lambda s: [b(x, 0, z, x + 3, 3, z + 3, '@' + n, s, up='@' + n + '_top') for x, z, n in ((2, 8, 'pot_red'), (6, 9, 'pot_blue'), (10, 8, 'pot_yellow'), (4, 4, 'pot_white'))] + [b(3, 3, 9, 3.6, 7.6, 9.6, 'pine_end', None), b(11, 3, 9, 11.6, 6.8, 9.6, 'pine_end', None), b(9, 0, 3.6, 13.4, .6, 4.2, 'pine_end', None), b(8.2, 0, 3.4, 9, .8, 4.4, '@red', s)],
    lambda s: birdhouse('bare', 'wood', 'plain_roof', s) + [b(13, 0, 9, 14.6, .4, 13, '@wood', s)],
    lambda s: birdhouse('half', 'wood', 'plain_roof', s) + [b(12.4, 0, 3, 15.4, 3, 6, '@pot_blue', s, up='@pot_blue_top'), b(1.6, 0, 4, 2.2, .6, 9, 'pine_end', None)],
    lambda s: birdhouse('door', 'blue', 'roof', s),
    lambda s: [flatly('loom', 4, 0, 4, 8, 8, s, 1, edge='rim'), b(2, 0, 11.6, 3.4, 1.4, 13, '@pot_yellow_top', s), b(12.8, 0, 3, 14.2, 1.4, 4.4, '@blue', s), b(12.6, 0, 11, 14, 1, 12.4, '@red', s)],
    lambda s: [b(3, 0, 4, 11, .6, 10, '@board', s), b(5, .6, 4, 6.2, 1.6, 9, '@gimp', s), b(8, .6, 5, 9.2, 1.6, 9.6, '@gimp_b', s), b(12, 0, 9, 14, 1, 11, '@gimp', s), b(5, .6, 9, 5.4, 1, 13, '@red', s), b(5.8, .6, 9, 6.2, 1, 12.4, '@pot_yellow_top', s), b(6.6, .6, 9.2, 10.4, 1.8, 10, '@steel', s)])


def woods_sheet():
    s = Patches(HOME + 'woods', 48)
    s.put('moth', art("""
        ssssss
        gggggg
        gGbbgg
        gbBBbg
        gGbbgg
        gggtgg
        gllltg""", {'s': '#8b8d8a', 'g': '#a9c0bb', 'G': '#c6d6d1', 'b': '#9c7c54', 'B': '#d3bd92', 'l': '#6f7d58', 't': '#6b4a2c'})); s.put('lid', flat(6, 6, '#8b8d8a', 451, 6))
    s.put('cone', art("""
        .bBb
        bBbb
        BbbB
        bbBb""", {'b': '#6b4a2c', 'B': '#8c6640', '.': '#5a3c22'}))
    s.put('shell', art("""
        ..kyyk..
        .ykkkky.
        kykyykyk
        kkyykyky
        kykyykyk
        ykykkyyk
        .kyyykk.
        ..kkyk..""", {'k': '#3f3426', 'y': '#c0963c', '.': '#4c3f2c'})); s.put('shell_side', art("""
        kykykyky
        ykykykyk
        ssssssss""", {'k': '#3f3426', 'y': '#a88434', 's': '#8a7a4c'}))
    s.put('nest', art("""
        .sSsSss.
        SsddddsS
        sdDeeDds
        SdeeeDdS
        sdDeedds
        SsdDDdsS
        .SsSsSs.""", {'s': '#8a7248', 'S': '#a38a5a', 'd': '#6b5636', 'D': '#544228', 'e': '#9fb6b8', '.': '#77623c'})); s.put('nest_side', art('\n'.join(['sSsSssSs', 'SssSsSsS', 'ssSsSssS'] * 2), {'s': '#8a7248', 'S': '#a38a5a'}))
    leaves = sheet_of_paper(452, '#ddd6c2', 12, 9)
    for cx, cy, c in ((3, 3, '#a35f38'), (8, 4, '#8f3a32'), (5, 6, '#c8a038')):
        for x, y in ((0, -1), (-1, 0), (0, 0), (1, 0), (0, 1), (0, 2)):
            put(leaves, cx + x, cy + y, tone(c, -20 if x == 0 and y else 0))
    s.put('leaves', leaves)
    for n, c in (('stone_a', '#8b8d8a'), ('stone_b', '#a98a72'), ('stone_c', '#5f6a66'), ('stone_d', '#c9c2b2')):
        s.put(n, speck(flat(4, 4, c, 453, 6), 454, [tone(c, 24), tone(c, -26)], .2))
    s.put('label', art("""
        wwww
        wkkw""", {'w': '#ddd8ca', 'k': '#55555e'})); s.put('paper', flat(12, 9, '#cfc8b2', 455, 2))
    return s


SHEETS['woods'] = woods_sheet()
WOODS = (
    lambda s: [b(5, 0, 5, 11, 7, 11, '@moth', s, up='@lid', down='@lid'), b(4.8, 6, 4.8, 11.2, 7.4, 11.2, ('@lid', 0, 0), s)],
    lambda s: [b(3, 0, 5, 6, 4, 8, '@cone', s), b(7, 0, 8, 10, 4, 11, '@cone', s), b(10, 0, 4, 14, 3, 7, '@cone', s)],
    lambda s: [b(4, 0, 4, 12, 3, 12, '@shell_side', s, up='@shell', down='@shell'), b(5, 3, 5, 11, 4.4, 11, '@shell_side', s, up=('@shell', 1, 1), down='@shell')],
    lambda s: [b(4, 0, 4, 12, 2.6, 11, '@nest_side', s, up='@nest', down='@nest'), b(4, 2.6, 4, 12, 3.6, 5, '@nest_side', s), b(4, 2.6, 10, 12, 3.6, 11, '@nest_side', s), b(4, 2.6, 5, 5, 3.6, 10, '@nest_side', s), b(11, 2.6, 5, 12, 3.6, 10, '@nest_side', s)],
    lambda s: [flatly('leaves', 2, 0, 3.4, 12, 9, s, .5, edge='paper')],
    lambda s: [b(x, 0, z, x + w, h, z + w, '@' + n, s) for x, z, w, h, n in ((2.4, 7, 3, 2.4, 'stone_a'), (6.4, 7.6, 2.6, 1.8, 'stone_b'), (10, 7, 3.4, 2.8, 'stone_c'), (4.6, 11, 2, 1.4, 'stone_d'))] + [flatly('label', x, 0, 4, 3.4, 1.8, s, .3) for x in (2, 6, 10)])
for kind, loads, sheet in (('games', GAMES, 'tabletop'), ('craft', CRAFTS, 'tabletop'), ('nature', WOODS, 'woods')):
    for stage in range(6):
        @piece(kind, stage)
        def load(loads=loads, sheet=sheet, stage=stage):
            return sheet, loads[stage](SHEETS[sheet])


# ---- what campers bring: a guitar, a radio, bats and mitts, bags, shoes, a notebook
def kit_sheet():
    s = Patches(HOME + 'kit', 48)
    s.put('guitar', art("""
        .bWWWWWb..
        .WWWWWWW..
        .WWkkWWW..
        .WkkkkWW..
        bWkkkkWWb.
        WWWkkWWWWb
        WWWWWWWWWW
        WWWdddWWWW
        WWWWWWWWWb
        bWWWWWWWb.""", {'b': '#6b4a2c', 'W': '#c08a4a', 'k': '#2a2018', 'd': '#3f2c1c', '.': '#c08a4a'}))
    s.put('guitar_side', flat(4, 10, '#7a4e2c', 461, 5)); s.put('guitar_rim', flat(10, 3, '#7a4e2c', 466, 5)); s.put('neck', art("""
        kk
        sk
        kk
        kk
        sk
        kk
        kk
        sk
        kk
        kk
        sk
        kk""", {'k': '#3f2c1c', 's': '#a4a9a6'})); s.put('head', art("""
        kkk
        sks
        kkk
        sks""", {'k': '#54382a', 's': '#c3c8c4'}))
    for n, dial in (('radio', '#8a8468'), ('radio_on', '#f0c868')):
        s.put(n, art("""
            ttttttttt
            tggggcDDt
            tgGgGcDDt
            tggggcctt
            tgGgGcrct
            tggggccct
            ttttttttt""", {'t': '#4b7472', 'g': '#d3c9ac', 'G': '#8d846a', 'c': '#5c8886', 'D': dial, 'r': '#a03a30'}))
    s.put('radio_side', flat(4, 7, '#3f6462', 462, 4)); s.put('radio_top', flat(9, 4, '#5c8886', 463, 4)); s.put('steel', flat(8, 12, '#b9bcb6', 464, 6))
    s.put('bat', art("""
        WW
        Ww
        Ww
        ww
        ww
        ww
        bb
        ww""", {'W': '#d0a870', 'w': '#b98f5c', 'b': '#2f3032'})); s.put('mitt', art("""
        .lLlL.
        lLlLlL
        lllllL
        lLddlL
        lldddl
        .llll.""", {'l': '#8a5a32', 'L': '#a06e40', 'd': '#6b4426', '.': '#7a4e2c'})); s.put('ball', art("""
        www
        wrw
        www""", {'w': '#ddd8ca', 'r': '#a03a30'}))
    s.put('quiver', art("""
        lLll
        llLl
        kkkk
        lLll
        llll
        lLll
        kkkk""", {'l': '#7a4e2c', 'L': '#94623a', 'k': '#4a2e1a'})); s.put('fletch', art("""
        rr
        rr
        ww""", {'r': '#a03a30', 'w': '#d0a870'})); s.put('string', flat(1, 14, '#d3c9ac', 465, 3)); s.put('net', art("""
        o.o.o
        .o.o.
        o.o.o
        .o.o.
        ..o..""", {'o': '#7d8f78'}))
    return s


SHEETS['kit'] = kit_sheet()


@piece('guitar', 0)
def guitar():
    s = SHEETS['kit']
    return 'kit', [b(3, 0, 11.4, 13, 5, 14.4, '@guitar_side', s, north=('@guitar', 0, 5), south='pine_x', up='@guitar_rim', down='@guitar_rim'),
                   b(4, 5, 11.4, 12, 10, 14.4, '@guitar_side', s, north=('@guitar', 1, 0), south='pine_x', up='@guitar_rim', down='@guitar_rim'), b(7, 10, 12, 9, 22, 13, '@neck', s, north='@neck'), b(6.5, 22, 12.2, 9.5, 26, 13, '@head', s)]


for on in (False, True):
    @piece('transistor', 0, on)
    def transistor(on=on):
        s = SHEETS['kit']; face = b(3.5, 0, 6, 12.5, 7, 9.5, '@radio_side', s, north='@radio_on' if on else '@radio', south='@radio', up='@radio_top', down='@radio_top')
        return 'kit', [face, b(4.4, 7, 7.4, 11.6, 8.2, 8.1, '@steel', s) if not on else b(4.4, 7, 7.4, 5, 19, 8, '@steel', s)]


SPORTS = (
    lambda s: [b(2.4, 0, 13, 4, 7, 14.6, ('@bat', 0, 0), s), b(2.7, 7, 13.3, 3.7, 15, 14.3, ('@bat', 0, 0), s), b(5.4, 0, 13, 7, 7, 14.6, ('@bat', 0, 0), s), b(5.7, 7, 13.3, 6.7, 14, 14.3, ('@bat', 0, 0), s),
               b(9, 7, 13, 15, 13, 15.4, '@mitt', s), b(9.4, 0, 12, 12.4, 3, 15, '@ball', s), b(12.6, 0, 13, 15.6, 3, 16, '@ball', s), b(10, 13, 15, 14, 14, 16, 'pine_x')],
    lambda s: [b(2, 1, 14.4, 3, 15, 15.4, 'pine_y'), b(4.6, 1, 14.4, 4.9, 15, 14.7, '@string', s), b(2, .6, 14.4, 5, 1.6, 15.4, 'pine_x'), b(2, 14.4, 14.4, 5, 15.4, 15.4, 'pine_x'), b(6.4, 1, 14.4, 7.4, 15, 15.4, 'pine_y'), b(9, 1, 14.4, 9.3, 15, 14.7, '@string', s), b(6.4, .6, 14.4, 9.4, 1.6, 15.4, 'pine_x'), b(6.4, 14.4, 14.4, 9.4, 15.4, 15.4, 'pine_x'),
               b(11, 2, 12.4, 15, 9, 15.6, '@quiver', s)] + [b(x, 9, z, x + .8, 13, z + .8, '@fletch', s) for x, z in ((11.4, 13), (12.8, 14), (13.8, 12.9))],
    lambda s: [b(x, 0, 14, x + .8, 24, 14.8, 'pine_y') for x in (2.4, 5.4)] + [b(x - .3, 3, 13, x + 1.1, 5, 14, '@steel', s) for x in (2.4, 5.4)] + [b(9, 0, 13, 13, 4, 16, '@mitt', s), b(10.4, 4, 14, 11.4, 9, 15, '@steel', s), b(10.4, 9, 14.6, 11.4, 20, 15.4, 'pine_y'), b(8.4, 10.6, 14, 13.4, 15.6, 14.4, None, s, north='@net', south='@net')])
for stage in range(3):
    @piece('sports', stage)
    def sports(stage=stage):
        return 'kit', SPORTS[stage](SHEETS['kit'])


def bags_sheet():
    s = Patches(HOME + 'bags', 48)

    def bag(w, h, c, seed, strap=None, rows=(), cols=()):
        im = flat(w, h, c, seed, 4)
        for x in range(w):
            put(im, x, 0, tone(c, 16)); put(im, x, h - 1, tone(c, -26))
        for y in rows:
            for x in range(w):
                put(im, x, y, strap)
        for x in cols:
            for y in range(h):
                put(im, x, y, strap)
        return im
    s.put('pack', bag(10, 10, '#5d6b4a', 471, '#4a3a28', (3,), (2, 7))); s.put('pack_side', bag(6, 10, '#4f5c3e', 472, '#4a3a28', (3,))); s.put('roll', bag(12, 4, '#3b4c66', 473, '#a4a9a6', (), (2, 9)))
    s.put('duffel', bag(13, 7, '#7a6a48', 474, '#4a3a28', (), (3, 9))); s.put('duffel_end', bag(7, 7, '#6b5d3e', 475, '#4a3a28', (3,)))
    s.put('case', bag(13, 9, '#7d4a34', 476, '#5a3424', (), (2, 10))); s.put('case_side', bag(5, 9, '#6b3e2c', 477)); s.put('case_top', bag(13, 5, '#8a553c', 478)); s.put('brass', flat(4, 4, '#b08d3e', 479, 6))
    s.put('blue', bag(12, 8, '#4a5f7c', 480, '#33445c', (), (2, 9))); s.put('blue_side', bag(5, 8, '#3f5169', 481)); s.put('tag', art("""
        www
        wkw
        wkw
        www""", {'w': '#ddd8ca', 'k': '#55555e'}))
    s.put('bedroll', bag(14, 6, '#8f3a32', 482, '#3a2a20', (), (3, 10))); s.put('coil', art("""
        rrrrrr
        rccccr
        rcrrcr
        rcrccr
        rcccrr
        rrrrrr""", {'r': '#7a312b', 'c': '#c9a878'}))
    s.put('sack', bag(9, 10, '#d3c9ac', 483)); s.put('sack_top', art("""
        kk..
        kddk
        .ddk
        .kk.""", {'k': '#a99f86', 'd': '#6f6a5a', '.': '#d3c9ac'})); s.put('sock', flat(3, 4, '#a03a30', 484, 5))
    return s


SHEETS['bags'] = bags_sheet()
BAGS = (
    lambda s: [b(3, 1.5, 6, 13, 11.5, 12, '@pack', s, east='@pack_side', west='@pack_side', up=('@pack', 0, 0), down=('@pack', 0, 0)), b(4.4, 2.4, 4.6, 11.6, 7, 6, ('@pack', 0, 3), s), b(2, 11.5, 7, 14, 15, 11, '@roll', s, east=('@roll', 0, 0), west=('@roll', 0, 0)), b(2.6, 0, 12, 3.4, 13, 12.8, 'iron'), b(12.6, 0, 12, 13.4, 13, 12.8, 'iron')],
    lambda s: [b(1.6, 0, 5, 14.4, 6.6, 12, '@duffel', s, east='@duffel_end', west='@duffel_end', up=('@duffel', 0, 0), down=('@duffel', 0, 0)), b(4, 6.6, 8, 12, 7.4, 9, '@pack', s)],
    lambda s: [b(1.6, 0, 6, 14.6, 9, 11, '@case', s, east='@case_side', west='@case_side', up='@case_top', down='@case_top'), b(6, 9, 8, 10, 10.4, 9, '@case_top', s), b(4, 7, 5.6, 5.4, 8.4, 6, '@brass', s), b(10.8, 7, 5.6, 12.2, 8.4, 6, '@brass', s), b(8, 4.6, 5.5, 11, 8.6, 5.8, None, s, north='@tag')],
    lambda s: [b(1.4, 0, 8.4, 13.4, 8, 13.4, '@blue', s, east='@blue_side', west='@blue_side', up=('@blue', 0, 0), down=('@blue', 0, 0)), b(5.4, 8, 10.4, 9.4, 9.2, 11.4, '@blue_side', s), b(3, 3.6, 8, 6, 7.6, 8.3, None, s, north='@tag'), b(3, 0, 1.4, 14.6, 5.6, 7.4, '@duffel', s, east=('@duffel_end', 0, 0), west=('@duffel_end', 0, 0), up=('@duffel', 0, 0), down=('@duffel', 0, 0)), b(9.4, 1.4, 1, 12.4, 5.4, 1.3, None, s, north='@tag')],
    lambda s: [b(1, 0, 5.4, 15, 6, 11.4, '@bedroll', s, east='@coil', west='@coil')],
    lambda s: [b(4, 0, 4, 13, 9, 12, '@sack', s, up=('@sack', 0, 0), down=('@sack', 0, 0)), b(6, 9, 6, 10, 10.6, 10, '@sack', s, up='@sack_top'), b(9.4, 9, 5, 11.4, 9.6, 8, '@sock', s)])
for stage in range(6):
    @piece('bags', stage)
    def bags(stage=stage):
        return 'bags', BAGS[stage](SHEETS['bags'])


def shoes_sheet():
    s = Patches(HOME + 'shoes', 32)
    for n, c, sole in (('boot', '#6b4426', '#2f241a'), ('rubber', '#3f5340', '#26302a')):
        s.put(n, speck(flat(6, 6, c, 491, 4), 491, [tone(c, 22)], .1)); s.put(n + '_sole', flat(6, 6, sole, 492, 3))
    s.put('canvas', art("""
        rrwrr
        rwwwr
        rrwrr
        rrrrr
        wwwww""", {'r': '#a03a30', 'w': '#d9d6cb'})); s.put('white', flat(6, 6, '#d9d6cb', 493, 3)); s.put('flop', art("""
        yyy
        yby
        byb
        yyy
        yyy
        yyy""", {'y': '#c8a038', 'b': '#3f5877'})); s.put('sandal', art("""
        lkl
        lll
        kkk
        lll
        kkk
        lll""", {'l': '#a98458', 'k': '#5a3a22'})); s.put('dark', flat(4, 4, '#241c16', 494, 3))
    return s


SHEETS['shoes'] = shoes_sheet()


def pair(fn, step=5, at=4):
    return [e for k in (0, 1) for e in fn(at + k * step, 5 + (k * .8))]


SHOES = (
    lambda s: pair(lambda x, z: [b(x, 0, z, x + 3, .8, z + 6, '@boot_sole', s), b(x + .2, .8, z + .2, x + 2.8, 2.6, z + 5.8, '@boot', s), b(x + .2, 2.6, z + 3, x + 2.8, 6, z + 5.8, '@boot', s, up='@dark')]),
    lambda s: pair(lambda x, z: [b(x, 0, z, x + 3, .8, z + 5.6, '@white', s), b(x + .1, .8, z + .4, x + 2.9, 2, z + 5.4, ('@canvas', 0, 0), s, up=('@canvas', 0, 0)), b(x + .1, 2, z + 2.6, x + 2.9, 3, z + 5.4, ('@canvas', 0, 0), s, up='@dark')]),
    lambda s: pair(lambda x, z: [b(x, 0, z, x + 3, .7, z + 6, '@white', s, up='@flop')]),
    lambda s: pair(lambda x, z: [b(x, 0, z, x + 3.2, .8, z + 6, '@rubber_sole', s), b(x + .2, .8, z + .2, x + 3, 2.8, z + 5.8, '@rubber', s), b(x + .2, 2.8, z + 3, x + 3, 8.8, z + 5.8, '@rubber', s, up='@dark')]),
    lambda s: [b(6, 0, 5, 9, .8, 10.6, '@white', s, spin={'origin': [8, 0, 8], 'axis': 'y', 'angle': 22.5}), b(6.1, .8, 5.4, 8.9, 2, 10.4, ('@canvas', 0, 0), s, up=('@canvas', 0, 0), spin={'origin': [8, 0, 8], 'axis': 'y', 'angle': 22.5}), b(6.1, 2, 7.6, 8.9, 3, 10.4, ('@canvas', 0, 0), s, up='@dark', spin={'origin': [8, 0, 8], 'axis': 'y', 'angle': 22.5})],
    lambda s: pair(lambda x, z: [b(x, 0, z, x + 3, .7, z + 6, '@boot_sole', s, up='@sandal'), b(x, .7, z + 2, x + 3, 1.5, z + 3, '@boot', s)]))
for stage in range(6):
    @piece('shoes', stage)
    def shoes(stage=stage):
        return 'shoes', SHOES[stage](SHEETS['shoes'])


def book_sheet():
    s = Patches(HOME + 'notebook', 32); im = sheet_of_paper(495, '#ddd6c2', 14, 9)
    for y in (1, 2, 4, 5, 6, 7):
        for x in range(1, 13):
            if x not in (6, 7) and (x * 3 + y) % 5 and not (y == 7 and x > 9) and not (y in (6, 7) and x < 4):
                put(im, x, y, '#5a5a66' if x < 7 else '#6a6a78')
    for y in range(9):
        put(im, 7, y, '#a99f86'); put(im, 6, y, '#c9c0a8')
    s.put('spread', im); s.put('cover', flat(14, 9, '#5d6b4a', 496, 3)); s.put('pencil', art("""
        kyyyyr""", {'k': '#3a3a40', 'y': '#d0a838', 'r': '#b8685a'}))
    return s


SHEETS['notebook'] = book_sheet()


@piece('notebook', 0)
def notebook():
    s = SHEETS['notebook']
    return 'notebook', [b(1, 0, 4, 15, .5, 13, '@cover', s, up='@!spread'), b(4, .5, 6, 10, 1.1, 6.6, '@pencil', s, spin={'origin': [8, 0, 6], 'axis': 'y', 'angle': 22.5})]


def hands(stage):
    """Plaster rounds with a hand pressed in each and a name scratched under it. In the last one the hand is a grown person's, cut across."""
    im = grain('#8c6640', 497, 'x'); colors = (('#a03a30', '#4a6c94', '#c8a038', '#4f6b48'), ('#4b7472', '#a35f38', '#6c4a5c', '#5f7480'), ('#c8a038', '#4a6c94', '#7a3a32'))[stage]
    spots = ((1, 2), (9, 2), (1, 9), (9, 9)) if stage < 2 else ((1, 2), (1, 9), (7, 3))
    for (x0, y0), c in zip(spots, colors):
        big = stage == 2 and (x0, y0) == (7, 3); n = 9 if big else 6
        for y in range(n + (2 if big else 0)):
            for x in range(n):
                if (x in (0, n - 1)) + (y in (0, n - 1 + (2 if big else 0))) < 2:
                    put(im, x0 + x, y0 + y, '#ddd6c6')
        if big:
            for x, y in ((3, 1), (3, 2), (3, 3), (4, 1), (4, 2), (4, 3), (5, 1), (5, 2), (5, 3), (6, 2), (6, 3), (1, 4), (2, 5), (3, 4), (4, 4), (5, 4), (6, 4), (3, 5), (4, 5), (5, 5), (6, 5), (3, 6), (4, 6), (5, 6), (6, 6), (3, 7), (4, 7), (5, 7)):
                put(im, x0 + x, y0 + y, c)
            for x in (3, 4, 5, 6):
                put(im, x0 + x, y0 + 5 + (x < 5), '#ddd6c6')
            for x in (2, 3, 5, 6, 7):
                put(im, x0 + x, y0 + 9, '#55555e')
        else:
            for x, y in ((2, 1), (4, 1), (1, 2), (2, 2), (3, 2), (4, 2), (2, 3), (3, 3), (4, 3)):
                put(im, x0 + x, y0 + y, c)
            for x in (1, 2, 4):
                put(im, x0 + x, y0 + 5 - (x == 1), '#77777e')
    return im


for stage in range(3):
    picture(f'prints_{stage}', hands(stage))

    @piece('prints', stage)
    def prints(stage=stage):
        return [b(0, 1, 15.2, 16, 15.9, 16, 'pine_x', north=f'prints_{stage}')]


# ---- the mess hall's kitchen, and what stands on its table
def kitchen_sheet():
    s = Patches(HOME + 'kitchen', 64)
    s.put('oven', art("""
        iiiiiiiiiiiiiiii
        iIIIIIIiiIIIIIIi
        iIooooIiiIooooIi
        iIonnoIiiIonnoIi
        iIooooIiiIooooIi
        iIIIIIIiiIIIIIIi
        iiiiiiiiiiiiiiii
        iIIIIIIIIIIIIIIi
        iIooooooooooooIi
        iIIIIIIIIIIIIIIi
        iiiiiiiiiiiiiiii
        .ii..........ii.""", {'i': '#2f2f33', 'I': '#434348', 'o': '#38383c', 'n': '#a7aaa6', '.': '#1f1f21'}))
    s.put('range_top', art("""
        iiiiiiiiiiiiiiii
        iiiooooiiooooiii
        iiooiiooooiiooii
        iioiiiiooiiiioii
        iioiiiiooiiiioii
        iiooiiooooiiooii
        iiiooooiiooooiii
        iiiiiiiiiiiiiiii
        iiIIIIIIIIIIIIii
        iiIoIoIoIoIoIIii
        iiIIIIIIIIIIIIii
        iiIoIoIoIoIoIIii
        iiIIIIIIIIIIIIii
        iiiiiiiiiiiiiiii
        iiiiiiiiiiiiiiii""", {'i': '#38383b', 'o': '#1f1f21', 'I': '#4a4a4e'}))
    s.put('enamel', flat(10, 9, '#3f5877', 501, 5)); s.put('enamel_rim', flat(10, 9, '#d9d6cb', 502, 3)); s.put('soup', speck(flat(8, 8, '#8a5a32', 503, 6), 503, ['#c8752a', '#6d8a5c'], .2))
    s.put('steel', flat(12, 10, '#a4a9a6', 504, 6)); s.put('dark_steel', flat(10, 8, '#6d7270', 505, 5)); s.put('tray', flat(12, 9, '#8a5a3a', 506, 4)); s.put('tray_edge', art("""
        dddddddddddd
        tttttttttttt
        dddddddddddd
        tttttttttttt""", {'d': '#6b4228', 't': '#a06e48'}))
    s.put('urn', art("""
        SssssS
        sSssss
        sSssss
        sSssgs
        sSssgs
        sSssgs
        sSssss
        sskkss
        kkkkkk""", {'s': '#a9aeab', 'S': '#cdd2ce', 'g': '#5b3a26', 'k': '#2f3032'})); s.put('cup', art("""
        nnn
        wwv
        wvv""", {'n': '#3b4c66', 'w': '#d9d6cb', 'v': '#bdb9ab'}))
    s.put('bread', art("""
        cCccCcc
        ccccccc
        cCccccC
        lllllll""", {'c': '#a86c34', 'C': '#c08646', 'l': '#d9b47c'})); s.put('slice', art("""
        cccc
        clll
        clLl
        clll""", {'c': '#a86c34', 'l': '#e0c698', 'L': '#d0b27e'})); s.put('board', flat(12, 9, '#c39a64', 507, 5)); s.put('blade', flat(6, 2, '#b9bcb6', 508, 6))
    s.put('meal', art("""
        ssssssssssss
        sPPPPsMMMMMs
        sPpPPsMmMMMs
        sPPPpsMMMmMs
        sssssssssssS
        sbbbbbsccccs
        sbbBbbsccCcs
        sbbbbbsccccs
        ssssssssssss""", {'s': '#a4a9a6', 'S': '#8b908d', 'P': '#6d8a5c', 'p': '#567248', 'M': '#ddd2b0', 'm': '#c8b98a', 'b': '#7a4a2e', 'B': '#94623c', 'c': '#c8a038', 'C': '#b0862a'}))
    s.put('milk', art("""
        rrr
        www
        wbw
        www""", {'r': '#a03a30', 'w': '#ddd8ca', 'b': '#3f5877'})); s.put('jug', flat(5, 7, '#c9d4d6', 509, 5)); s.put('bug', flat(4, 4, '#a03a30', 510, 5)); s.put('ketchup', art("""
        ww
        ww
        rr
        rr
        rr
        rr""", {'w': '#ddd8ca', 'r': '#a03a30'})); s.put('mustard', art("""
        ww
        yy
        yy
        yy
        yy
        yy""", {'w': '#ddd8ca', 'y': '#c8a038'})); s.put('plate', art("""
        .nnnnn.
        nwwwwwn
        nwWWWwn
        nwWWWwn
        nwWWWwn
        nwwwwwn
        .nnnnn.""", {'n': '#3b4c66', 'w': '#d9d6cb', 'W': '#c9c5b8', '.': '#3b4c66'})); s.put('spill', flat(6, 4, '#8fa6ac', 511, 5)); s.put('napkin', flat(5, 5, '#ddd8ca', 512, 3))
    return s


SHEETS['kitchen'] = kitchen_sheet()


@piece('range', 0)
def range_piece():
    s = SHEETS['kitchen']
    return 'kitchen', [b(0, 2, 2, 16, 14, 16, 'stove_black', s, north='@oven'), b(0, 14, 1, 16, 15.2, 16, 'stove_black', s, up='@range_top')] + [b(x, 0, z, x + 2, 2, z + 2, 'stove_black') for x in (.6, 13.4) for z in (2.6, 13.4)] + [b(1, 12.6, 1, 15, 13.2, 1.6, '@steel', s), b(1.4, 12.6, 1.6, 2, 13.2, 2, '@steel', s), b(14, 12.6, 1.6, 14.6, 13.2, 2, '@steel', s),
                       b(3, 15.2, 6, 12, 22, 15, '@enamel', s, up='@enamel_rim'), b(3.8, 21.4, 6.8, 11.2, 22.1, 14.2, None, s, up='@soup'), b(2, 19, 9.4, 3, 20.4, 11.6, '@enamel_rim', s), b(12, 19, 9.4, 13, 20.4, 11.6, '@enamel_rim', s)]


@piece('range', 1)
def griddle():
    s = SHEETS['kitchen']
    return 'kitchen', [b(0, 2, 2, 16, 14, 16, 'stove_black', s, north='@oven'), b(0, 14, 1, 16, 15.2, 16, 'stove_black', s, up='@range_top')] + [b(x, 0, z, x + 2, 2, z + 2, 'stove_black') for x in (.6, 13.4) for z in (2.6, 13.4)] + [b(1, 12.6, 1, 15, 13.2, 1.6, '@steel', s), b(1.4, 12.6, 1.6, 2, 13.2, 2, '@steel', s), b(14, 12.6, 1.6, 14.6, 13.2, 2, '@steel', s),
                       b(4.6, 15.2, 8, 10.6, 18.8, 14, '@steel', s), b(6.8, 18.8, 10, 8.4, 19.8, 11.6, 'stove_black'), b(10.6, 16.4, 10.2, 13, 17.4, 11.2, '@dark_steel', s), b(3, 17, 10.4, 4.6, 18, 11.2, '@dark_steel', s), b(4.2, 20.4, 10.6, 10.8, 21.2, 11.2, 'stove_black'), b(4.4, 17.6, 10.6, 5, 20.4, 11.2, 'stove_black'), b(10.2, 17.6, 10.6, 10.8, 20.4, 11.2, 'stove_black')]


def counter(top=True):
    return [b(0, 0, 2.4, 16, 14.4, 16, 'boards_y'), b(.6, 11, 2, 15.4, 11.8, 2.4, 'pine_x')] + ([b(0, 14.4, 1, 16, 16, 16, 'tin')] if top else [])


COUNTERS = (
    lambda s: counter() + [b(2, 16, 5, 14, 20, 14, '@tray_edge', s, east=('@tray_edge', 0, 0), west=('@tray_edge', 0, 0), up='@tray', down='@tray'), b(2.8, 20, 5.8, 13.2, 20.6, 13.2, ('@tray', 0, 0), s)],
    lambda s: counter() + [b(8, 16, 6, 14, 25, 12, '@urn', s, up='@dark_steel'), b(10, 25, 8, 12, 26, 10, '@dark_steel', s), b(10.4, 18, 4.6, 11.6, 19, 6, '@dark_steel', s)] + [b(x, 16, z, x + 3, 19, z + 3, '@cup', s) for x, z in ((1.4, 5), (4.6, 7.4), (1.6, 10))],
    lambda s: counter(False) + [b(0, 14.4, 1, 16, 16, 4, 'tin'), b(0, 14.4, 13, 16, 16, 16, 'tin'), b(0, 14.4, 4, 2.4, 16, 13, 'tin'), b(13.6, 14.4, 4, 16, 16, 13, 'tin'), b(2.4, 14.4, 4, 13.6, 14.8, 13, None, s, up=('@steel', 0, 0)), b(7.4, 16, 13.6, 8.6, 23, 14.8, '@steel', s), b(7.4, 21.8, 9, 8.6, 23, 13.6, '@steel', s), b(7.4, 20.6, 9, 8.6, 21.8, 10.2, '@steel', s), b(4.6, 16, 13.8, 5.8, 18, 15, '@dark_steel', s),
                               b(10.2, 16, 13.8, 11.4, 18, 15, '@dark_steel', s), b(3, 14.8, 5, 10, 15.4, 12, None, s, up='@plate')],
    lambda s: counter() + [b(1.6, 16, 4, 13.6, 16.8, 13, '@board', s), b(3, 16.8, 6, 10, 20.4, 10, '@bread', s, up=('@bread', 0, 0), west='@slice', east='@slice'), b(11, 16.8, 7, 12, 17.2, 11, '@slice', s, up=('@slice', 0, 0)), b(4, 16.8, 11, 10, 17.1, 12, '@blade', s), b(1.8, 16.8, 11, 4, 17.5, 12, 'beam_x')])
for stage in range(4):
    @piece('counter', stage)
    def counter_piece(stage=stage):
        return 'kitchen', COUNTERS[stage](SHEETS['kitchen'])


MEALS = (
    lambda s: [b(2, 0, 3, 14, .8, 12, '@steel', s, up='@!meal'), b(11, .8, 8.6, 13.4, 4.8, 11, '@milk', s, up='@napkin')],
    lambda s: [b(3, 0, 5, 7.4, 7, 9.4, '@jug', s, up='@bug'), b(7.4, 2, 6.6, 8.4, 6, 7.8, '@jug', s)] + [b(x, 0, z, x + 3, 3, z + 3, '@cup', s, up='@bug') for x, z in ((10, 4), (11, 9), (5.6, 11))],
    lambda s: [b(1.6, 0, 4, 8.6, .8, 11, '@enamel_rim', s, up='@plate'), b(9, 0, 7, 15.6, .8, 13.6, '@enamel_rim', s, up=('@plate', 0, 0)), b(3, .8, 5.6, 6, 1.2, 8, '@bug', s), b(9.6, 0, 3, 10.2, .3, 6.6, '@steel', s), b(11.4, 0, 3, 12, .3, 6.4, '@steel', s)],
    lambda s: [b(5, 0, 7, 7, 6, 9, '@ketchup', s, up='@napkin'), b(8.4, 0, 7.4, 10.4, 6, 9.4, '@mustard', s, up='@napkin'), b(11.4, 0, 6, 13.4, 3, 8, '@cup', s), b(3, 0, 10.4, 8, 1.4, 14, '@napkin', s)],
    lambda s: [b(4, 0, 6, 7, 3, 9, '@enamel_rim', s, north=('@cup', 0, 0), west='@bug'), b(1, 0, 5.4, 4, .2, 9.4, None, s, up=('@spill', 0, 0)), b(9, 0, 5, 14, .4, 10, '@napkin', s, spin={'origin': [11, 0, 8], 'axis': 'y', 'angle': 22.5})])
for stage in range(5):
    @piece('meal', stage)
    def meal(stage=stage):
        return 'kitchen', MEALS[stage](SHEETS['kitchen'])


@piece('mail', 0)
def mail():
    s = SHEETS['cloth']; wood = 'pine_x'
    e = [b(1, 1, 15.2, 15, 15, 16, 'boards_x'), b(1, 14, 11, 15, 15, 15.2, wood), b(1, 1, 11, 15, 2, 15.2, wood), b(1, 2, 11, 2, 14, 15.2, 'pine_y'), b(14, 2, 11, 15, 14, 15.2, 'pine_y')]
    e += [b(x, 2, 11.3, x + .8, 14, 15.2, 'pine_y') for x in (5.3, 9.9)] + [b(2, y, 11.3, 14, y + .8, 15.2, wood) for y in (5.6, 9.6)]
    for x, y, h, n in ((2.6, 2, 2.8, 'paper'), (6.7, 2, 2.2, 'cream'), (11.2, 2, 3, 'paper'), (2.6, 6.4, 2.6, 'cream'), (11.2, 6.4, 1.8, 'paper'), (6.7, 10.4, 2.8, 'paper'), (11.2, 10.4, 2.4, 'cream')):
        e += [b(x, y, 12, x + 2.4, y + h, 15, '@' + n, s), b(x + .9, y, 11.8, x + 1.4, y + h + .1, 12.2, 'rope')]
    return 'cloth', e + [b(3.2, 3.4, 11.7, 3.9, 4.2, 11.9, '@red_top', s)]


# ---- the grounds: a wash trough, the latrine's seat and its loose boards, the range's butt, sticks for the fire
def ground_sheet():
    s = Patches(HOME + 'grounds', 48)
    zinc = speck(flat(16, 8, '#8f9693', 521, 5), 521, ['#a9b0ac', '#747b78'], .12)
    for x in range(16):
        put(zinc, x, 0, '#b3bab6'); put(zinc, x, 7, '#666d6a')
    s.put('zinc', zinc); s.put('basin', flat(16, 12, '#7d8481', 522, 4)); water = flat(16, 12, '#6f8f96', 523, 5)
    for x, y in ((2, 3), (3, 3), (4, 4), (9, 7), (10, 7), (11, 6), (13, 10), (6, 9), (5, 9)):
        put(water, x, y, '#9fb9bd')
    s.put('water', water); s.put('stream', flat(2, 12, '#b4ccd0', 524, 6)); s.put('brass', flat(6, 6, '#a07c34', 525, 7))
    seat = grain('#b98f5c', 526, 'x')
    for y in range(16):
        for x in range(16):
            d = math.hypot((x - 7.5) / 1.1, y - 7)
            if d < 3.6:
                put(seat, x, y, '#17120d')
            elif d < 4.4:
                put(seat, x, y, '#8c6640')
    s.put('seat', seat.crop((0, 0, 16, 14)))
    lid = Image.new('RGBA', (10, 9), (0, 0, 0, 0))
    for y in range(9):
        for x in range(10):
            if (x in (0, 9)) + (y in (0, 8)) < 2:
                put(lid, x, y, tone('#a57c4c', -18 if x in (3, 6) else 0))
    s.put('lid', lid)
    return s


SHEETS['grounds'] = ground_sheet()
for stage in range(3):
    for on in (False, True):
        @piece('trough', stage, on)
        def trough(stage=stage, on=on):
            s = SHEETS['grounds']; x0, x1 = (1 if stage == 0 else 0), (15 if stage == 2 else 16)
            e = [b(x0, 6, 2, x1, 7, 14, '@basin', s, north=('@zinc', 0, 7), south=('@zinc', 0, 7), east=('@zinc', 0, 7), west=('@zinc', 0, 7)), b(x0, 7, 2, x1, 13, 3, '@zinc', s, up='tin'), b(x0, 7, 13, x1, 13, 14, '@zinc', s, up='tin')]
            if stage != 1:
                x = 1 if stage == 0 else 14
                e += [b(x, 7, 3, x + 1, 13, 13, '@zinc', s, up='tin'), b(x + (.6 if stage == 0 else -1.6), 0, 2.6, x + (2.6 if stage == 0 else .4), 6, 4.6, 'pine_y'), b(x + (.6 if stage == 0 else -1.6), 0, 11.4, x + (2.6 if stage == 0 else .4), 6, 13.4, 'pine_y')]
            else:
                e += [b(7, 0, 14.2, 9, 20, 15.8, 'pine_y', up='pine_end'), b(7.5, 8, 13.6, 8.5, 18, 14.6, 'iron'), b(7.4, 17, 9, 8.6, 18.2, 14.6, '@brass', s), b(7.4, 15.8, 9, 8.6, 17, 10.2, '@brass', s), b(7.7, 18.2, 11, 8.3, 19.4, 11.6, '@brass', s), b(6.4, 19.4, 11, 9.6, 20, 11.6, '@brass', s)]
            if on:
                e += [b(x0 + (1 if stage == 0 else 0), 9.4, 3, x1 - (1 if stage == 2 else 0), 9.8, 13, None, s, up='@water')] + ([b(7.6, 9.8, 9.2, 8.4, 15.8, 10, '@stream', s)] if stage == 1 else [])
            return 'grounds', e


for on in (False, True):
    @piece('privy', 0, on)
    def privy(on=on):
        s = SHEETS['grounds']; e = [b(0, 0, 3, 16, 7, 16, 'boards_y'), b(0, 7, 2, 16, 8, 16, 'pine_x', s, up='@seat')]
        return 'grounds', e + ([b(3, 8, 12.8, 13, 17, 13.6, '@lid', s, north='@lid', south='@lid', up='pine_x', down='pine_x', east=('@lid', 0, 0), west=('@lid', 0, 0))] if on else [b(3, 8, 4.4, 13, 9, 13.4, 'pine_x', s, up='@lid'), b(7, 9, 5.4, 9, 9.8, 6.4, 'beam_x')])


@piece('boards', 0)
def boards():
    return [b(1.5, 0, 0, 5.5, 1, 16, 'boards_y', up='pine_y', spin={'origin': [4, 0, 8], 'axis': 'y', 'angle': 22.5}), b(8.6, 0, 0, 12.6, 1, 16, 'boards_y', up='pine_y'), b(9.6, 1, 1.2, 10, 2.2, 1.6, 'iron'), b(11.4, 1, 1.4, 11.8, 2, 1.8, 'iron'), b(10, 1, 14.4, 10.4, 2.2, 14.8, 'iron')]


def butt():
    """A round of coiled straw under a painted paper face."""
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0)); rnd = random.Random(531)
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5)
            if d < 8.1:
                c = '#c0504a' if 2 <= d < 3.7 else '#d6b23c' if d < 2 else '#4a6c94' if d < 5.1 else '#35353a' if d < 6.1 else '#d9d6cb' if d < 7 else '#b79a5c'
                put(im, x, y, tone(c, rnd.randint(-5, 5)))
    return im


SHEETS['butt'] = Patches(HOME + 'butt', 32)
SHEETS['butt'].put('face', butt()); SHEETS['butt'].put('fletch', art("""
    rr
    rr
    ww""", {'r': '#a03a30', 'w': '#d0a870'}))


def target_with(arrows):
    s = SHEETS['butt']; e = [b(0, 5, 7, 16, 16, 7.1, None, s, north=('@face', 0, 5)), b(0, 16, 7, 16, 21, 7.1, None, s, north=('@face', 0, 0)), b(1.2, 6.2, 7.1, 14.8, 19.8, 9.4, 'straw')]
    e += [b(x, 0, 9.4, x + 1.4, 22, 10.8, 'pine_y', up='pine_end') for x in (2.4, 12.2)] + [b(2.4, 4, 7, 13.6, 5.4, 9.4, 'pine_x')]
    for x, y in ((8.4, 14.2), (4.6, 11), (11.4, 9.4), (6.6, 17.4), (10.4, 16))[:arrows]:
        e += [b(x, y, 0, x + .6, y + .6, 7, 'pine_y'), b(x - .5, y - .5, -.4, x + 1.1, y + 1.1, 1.8, '@fletch', s)]
    return 'butt', e


for stage in range(6):
    @piece('target', stage)
    def target(stage=stage):
        return target_with(stage)


picture('straw', art("""
    aabaabaabaabaaba
    bababababababbab
    aaaaaaaaaaaaaaaa
    cbccbccbccbccbcc
    aabaabaabaabaaba
    bababababababbab
    aaaaaaaaaaaaaaaa
    cbccbccbccbccbcc
    aabaabaabaabaaba
    bababababababbab
    aaaaaaaaaaaaaaaa
    cbccbccbccbccbcc
    aabaabaabaabaaba
    bababababababbab
    aaaaaaaaaaaaaaaa
    cbccbccbccbccbcc""", {'a': '#c2a45e', 'b': '#a88a48', 'c': '#8a6e38'}))


@piece('sticks', 0)
def sticks():
    s = SHEETS['broom']
    return 'broom', bucket(s, 5, 9, '@water') + [b(x, 1, z, x + .7, h, z + .7, 'pine_y', up='pine_end') for x, z, h in ((6.2, 10.4, 18), (7.8, 11.8, 20), (9, 10.2, 17), (7, 13, 19), (9.2, 13, 21))]


# ---- a ping-pong table, three cells by two; each cabin's painted sheet; the easels of the crafts cabin; the chairs of the porches
def pong_top(stage):
    col, row = stage % 3, stage // 3; im = speck(flat(16, 16, '#40694f', 541 + stage, 3), 541 + stage, ['#4b7a5c', '#38604a'], .06)
    for i in range(16):
        if col == 0:
            put(im, 1, i, '#d9d6cb')
        if col == 2:
            put(im, 14, i, '#d9d6cb')
        put(im, i, 1 if row == 0 else 14, '#d9d6cb')
        put(im, i, 15 if row == 0 else 0, '#a9b8a8')
    if stage in (1, 5):
        for x, y in ((5, 6), (6, 7), (7, 7), (8, 8)):
            put(im, x, y, '#335744')
    return im


for stage in range(6):
    picture(f'pong_{stage}', pong_top(stage))
picture('pong_net', art("""
    wwwwwwwwwwwwwwww
    .g.g.g.g.g.g.g.g
    g.g.g.g.g.g.g.g.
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
    ................
    ................""", {'w': '#d9d6cb', 'g': '#4a5a50'}))
picture('pong_edge', flat(16, 16, '#2f4d3b', 554, 3))
SHEETS['pong'] = Patches(HOME + 'pong', 32)
for n, c, seed in (('red', '#9c342c', 551), ('black', '#35353a', 552), ('ball', '#e8e4d6', 553)):
    SHEETS['pong'].put(n, flat(8, 8, c, seed, 3))


def paddle(x, z, face):
    s = SHEETS['pong']
    return [b(x, 12.5, z + .8, x + 5, 13.2, z + 4.2, '@' + face, s), b(x + .8, 12.5, z, x + 4.2, 13.2, z + 5, '@' + face, s), b(x + 2, 12.5, z + 5, x + 3, 13.3, z + 8, 'pine_y')]


for stage, on in [(n, False) for n in range(6)] + [(1, True)]:
    @piece('pingpong', stage, on)
    def pingpong(stage=stage, on=on):
        s = SHEETS['pong']; col, row = stage % 3, stage // 3; x0, x1, z0, z1 = (1 if col == 0 else 0), (15 if col == 2 else 16), (1 if row == 0 else 0), (15 if row == 1 else 16)
        e = [b(x0, 11, z0, x1, 12.5, z1, 'pong_edge', up=f'pong_{stage}')]
        if col != 1:
            x = 3 if col == 0 else 11.6; z = 3 if row == 0 else 11.6
            e += [b(x, 0, z, x + 1.4, 11, z + 1.4, 'iron'), b(x + .2, 5, z + 1.4 if row == 0 else 0, x + 1.2, 6, 16 if row == 0 else z, 'iron')]
        else:
            e += [b(7.95, 12.5, z0, 8.05, 15.5, z1, None, east='pong_net', west='pong_net')]
            e[-1]['faces']['east']['uv'] = [0, 0, z1 - z0, 3]; e[-1]['faces']['west']['uv'] = [0, 0, z1 - z0, 3]
            e += [b(7.4, 10.6, .4 if row == 0 else 15, 8.6, 15.7, 1 if row == 0 else 15.6, 'iron')]
        return 'pong', e + (paddle(7, 4, 'red') if stage == 0 else paddle(3, 5, 'black') if stage == 5 else [b(3.4, 12.5, 11, 4.8, 13.9, 12.4, '@ball', s)] if stage == 1 and not on else [])


LETTERS = {n: rows.split() for n, rows in {
    'O': '.##. #..# #..# #..# #..# #..# .##.', 'W': '#...# #...# #...# #.#.# #.#.# ##.## #...#', 'L': '#... #... #... #... #... #... ####', 'S': '.### #... #... .##. ...# ...# ###.',
    'T': '##### ..#.. ..#.. ..#.. ..#.. ..#.. ..#..', 'E': '#### #... #... ###. #... #... ####', 'R': '###. #..# #..# ###. #.#. #..# #..#', 'P': '###. #..# #..# ###. #... #... #...',
    'I': '### .#. .#. .#. .#. .#. ###', 'N': '#...# ##..# ##..# #.#.# #..## #..## #...#', 'F': '#### #... #... ###. #... #... #...', 'X': '#...# #...# .#.#. ..#.. .#.#. #...# #...#',
    'M': '#...# ##.## #.#.# #.#.# #...# #...# #...#', 'H': '#..# #..# #..# #### #..# #..# #..#', 'V': '#...# #...# #...# #...# .#.#. .#.#. ..#..'}.items()}
EMBLEMS = (("""
    b.........b
    bb.bbbbb.bb
    bbbbbbbbbbb
    bwwwbbbwwwb
    bwkwbbbwkwb
    bwwwboowwwb
    bbbbbbobbbb
    .bcbcbcbcb.
    .bbcbcbcbb.
    ..bbbbbbb..""", {'b': '#8c6640', 'w': '#e0d8c0', 'k': '#2f3032', 'o': '#c8902c', 'c': '#c9b27c'}), ("""
    ...........
    ..bbb......
    .bkbbb.....
    kbbbbbb....
    ..bbbbbbb..
    ....bbbbbbb
    w.w..bbbb.b
    .w.ww..w.ww
    ...........
    w.ww.w.ww.w""", {'b': '#6b4a2c', 'k': '#2f3032', 'w': '#d9e4e6'}), ("""
    .....g.....
    ....ggg....
    ...ggggg...
    ....ggg....
    ...ggggg...
    ..ggggggg..
    ...ggggg...
    ..ggggggg..
    .ggggggggg.
    .....b.....""", {'g': '#3f5c3c', 'b': '#6b4a2c'}), ("""
    o.........o
    oo.......oo
    ooo.....ooo
    ooooooooooo
    ookoooookoo
    ooooooooooo
    .wwoooooww.
    ..wwwowww..
    ...wwkww...
    ....www....""", {'o': '#c8682c', 'k': '#2f3032', 'w': '#e8e0cc'}), ("""
    ..a.....a..
    ...a...a...
    tt..bbb..tt
    ttttbbbtttt
    tdttbbbttdt
    ttttbbbtttt
    .tttbbbttt.
    ..tt.b.tt..
    .tt..b..tt.
    ...........""", {'a': '#8c6640', 'b': '#8c6640', 't': '#d3c9ac', 'd': '#a35f38'}), ("""
    p.........p
    pp.......pp
    p.p.....p.p
    p..ppppp..p
    p..p...p..p
    .p.......p.
    ..p.....p..
    ...p.p.p...
    ....ppp....
    ...........""", {'p': '#a8a69c'}))
BANNERS = (('OWLS', '#5b4560', '#e0d8c0'), ('OTTERS', '#4b7472', '#e8e0cc'), ('PINES', '#d3c9ac', '#3f5c3c'), ('FOXES', '#5c3428', '#e8c89a'), ('MOTHS', '#3b4c66', '#d3c9ac'), ('WOLVES', '#d9d6cb', '#35353a'))


def banner(stage):
    """A bed sheet, hemmed and painted: the animal, the cabin's name. The last one has its last letters in pencil still."""
    word, ground, ink = BANNERS[stage]; im = Image.new('RGBA', (48, 16), (0, 0, 0, 0)); rnd = random.Random(561 + stage)
    for y in range(1, 15):
        for x in range(48):
            if y == 14 and (x + stage) % 11 < 3 or y == 1 and x % 47 and (x // 6) % 4 == 1:
                continue
            put(im, x, y, tone(ground, rnd.randint(-3, 3) + (-14 if y in (2, 13) else 0) + (8 if (x + stage * 3) % 9 == 0 else 0)))
    im.alpha_composite(art(*EMBLEMS[stage]), (2, 3))
    width = sum(len(LETTERS[c][0]) + 1 for c in word) - 1; x = 15 + (32 - width) // 2; runs = (1, len(word) - 2)
    for i, c in enumerate(word):
        for y, row in enumerate(LETTERS[c]):
            for k, v in enumerate(row):
                if v == '#':
                    put(im, x + k, 4 + y, '#a8a69c' if stage == 5 and i > 2 else tone(ink, rnd.randint(-6, 6)))
        if i in runs and not (stage == 5 and i > 2):
            # Too much on the brush: it ran down from the letter's foot.
            k = LETTERS[c][-1].index('#')
            for y in range(rnd.randint(1, 2)):
                put(im, x + k, 11 + y, tone(ink, -14))
        x += len(LETTERS[c][0]) + 1
    return im


for stage in range(6):
    whole = banner(stage)
    for k, part_name in enumerate('abc'):
        picture(f'banner_{stage}{part_name}', whole.crop((k * 16, 0, k * 16 + 16, 16)))

        @piece(f'banner_{part_name}', stage)
        def hanging(stage=stage, k=k, part_name=part_name):
            # Seen from the front the sheet reads from its left, which is the model's east.
            return [b(0, 0, 15.3, 16, 16, 15.7, None, north=f'banner_{stage}{part_name}')] + ([b(15 if k == 0 else .2, 13.4, 14.8, 15.8 if k == 0 else 1, 14.6, 16, 'iron')] if k != 1 else [])


PAINTINGS = ("""
    ssssssssssss
    sssssyysssss
    ssssyyyyssss
    ggggggGggggg
    gGgggggggGgg
    bbbbbbbbbbbb
    bbrrrrrbbbbb
    bbbbbbbbbwbb
    bwbbbbbbbbbb
    bbbbbbwbbbbb
    bbbbbbbbbbbb""", """
    ssssssssssss
    sssssssssGss
    sssrrrrssGGs
    ssrrrrrrGGGs
    srrrrrrrrGGG
    ssnnnnnnsnss
    ssnynndnsnss
    ggnnnndngggg
    gggggggggggg
    ggggwwwwgggg
    gggwwwwwwggg""", """
    kkkkkkkkkkkk
    kkkkkkwkkkkk
    kwkkkkkkkkwk
    kkkkkykkkkkk
    kkkkyykkkkkk
    kkkkyrykkkkk
    kkkyrryykkkk
    kkknnrnnkkkk
    kkkknnnkkkkk
    GGGGGGGGGGGG
    GGGGGGGGGGGG""", """
    ssssssssssss
    snssnsssssss
    ssnnssssssss
    ssnknsssssss
    sssnnnnnnnss
    sssnnnnnnnns
    sssnnnnnnnss
    gggngngggngg
    gggngngggngg
    gggggggggggg
    gggggggggggg""", """
    ssssssssssss
    sssssssssksk
    sssssssssKKK
    spspspspsKkK
    spspspspsKKK
    sbsrsbsgsKKK
    ssssssssssKK
    pspspspspsKK
    rsbsgsrsbsKK
    gggggggggKKg
    gggggggggKgK""", """
    wwwwwwwwwwww
    wwwwwwwwwwww
    wwwwpppwwwww
    wwwpwwwpwwww
    wwpwwwwwpwww
    wwpwwwwwpwww
    wwwpwwwpwwww
    wwwwpppwwwww
    wwwwwwwwwwww
    wwwwwwwwwwww
    wwwwwwwwwwww""")
SHEETS['easel'] = Patches(HOME + 'easel', 48)
for i, rows in enumerate(PAINTINGS):
    SHEETS['easel'].put(f'paint_{i}', art(rows, {'s': '#a9bcc4', 'y': '#d6b23c', 'g': '#6f7d58', 'G': '#3f5c3c', 'b': '#4a6c94', 'r': '#a03a30', 'w': '#ded6bf', 'n': '#6b4a2c', 'd': '#3a2f24', 'k': '#2f3032', 'K': '#26262a', 'p': '#c39a78' if i == 4 else '#a8a69c'}))
SHEETS['easel'].put('board', flat(12, 11, '#c9bd9f', 571, 3))
for stage in range(6):
    @piece('easel', stage)
    def easel(stage=stage):
        s = SHEETS['easel']; lean = {'origin': [8, 0, 4], 'axis': 'x', 'angle': 22.5}
        return 'easel', [b(x, -.4, 4, x + 1.3, 22, 5.2, 'pine_y', up='pine_end', spin=lean) for x in (2.4, 12.3)] + [b(1.8, 7.6, 2.4, 14.2, 8.6, 5.4, 'pine_x', spin=lean), b(1.8, 19.8, 3.8, 14.2, 20.8, 5.4, 'pine_x', spin=lean),
                b(2, 8.6, 3.3, 14, 19.6, 3.8, '@board', s, north=f'@paint_{stage}', spin=lean), b(7.3, 0, 12, 8.7, 20, 13.2, 'pine_y', up='pine_end'), b(6.6, 8.6, 2.6, 9.4, 9.6, 3.2, '@board', s, spin=lean)]


CHAIRS = ('#c9c4b2', '#8f3a32', '#4f6b48', '#c8a038', '#54708f', '#8c7a5e')
for stage in range(6):
    slat = grain(CHAIRS[stage], 581 + stage, 'y', spread=4); rnd = random.Random(591 + stage)
    for _ in range(9 if stage else 14):
        x, y = rnd.randrange(16), rnd.randrange(14)
        for k in range(rnd.randint(1, 3)):
            put(slat, x, y + k, tone('#8c7a5e', rnd.randint(-8, 8)))
    picture(f'chair_{stage}', slat)

    @piece('chair', stage)
    def chair(stage=stage):
        c = f'chair_{stage}'; lean = {'origin': [8, 6, 11.5], 'axis': 'x', 'angle': 22.5}
        return [b(2.6, 5.6, z, 13.4, 6.8, z + 2.3, c) for z in (1.6, 4.2, 6.8, 9.4)] + [b(2.7 + 2.16 * i, 5.6, 11, 4.6 + 2.16 * i, (18.4, 20, 21, 20, 18.4)[i], 12, c, spin=lean) for i in range(5)] \
            + [b(3, 14, 12, 13, 15.4, 12.8, c, spin=lean)] + [q for x in (.6, 13.8) for q in (b(x, 0, 2, x + 1.6, 10.4, 4, c), b(x + .2, 0, 11.6, x + 1.4, 10.4, 13.4, c), b(x - .6 if x < 8 else x - .2, 10.4, .8, x + 1.8 if x < 8 else x + 2.2, 11.4, 14, c), b(x + .2, 4.2, 4, x + 1.4, 5.6, 11.6, c))]


# ---- the casing round a window, on both sides of the wall and through it: painted green, and worn pale along the sill
def painted(seed, along, sill=False):
    im = grain('#40584a', seed, along, spread=3); rnd = random.Random(seed)
    for _ in range(5 if sill else 2):
        x, y = rnd.randrange(16), rnd.randrange(16)
        for k in range(rnd.randint(2, 4)):
            u, v = (x + k, y) if along == 'x' else (x, y + k)
            put(im, u, v, tone('#6f6a51', rnd.randint(-4, 4)))
    return im


picture('casing_x', painted(601, 'x')); picture('casing_y', painted(602, 'y')); picture('casing_sill', painted(603, 'x', True))
for stage in range(6):
    for planks in (False, True):
        @piece('casing', stage, planks)
        def casing(stage=stage, planks=planks):
            """0 and 1 the lower and upper cell west of the panes, 2 and 3 those east of them, 4 the sill, 5 the head."""
            e = [b(0, 0, 0, 16, 16, 16, 'planks' if planks else 'wall')]
            if stage < 4:
                x0, x1 = (12.5, 16.02) if stage < 2 else (-.02, 3.5)
                e.append(b(x0, 0, -1, x1, 16, 17, 'casing_y', only=('north', 'south', 'east', 'west')))
                if stage % 2:
                    e.append(b(x0 - (1 if stage < 2 else 0), 16, -1.4, x1 + (0 if stage < 2 else 1), 19.5, 17.4, 'casing_x'))
                else:
                    e.append(b(x0 - (1 if stage < 2 else 0), -3, -2.4, x1 + (0 if stage < 2 else 1), .02, 18.4, 'casing_sill'))
            elif stage == 4:
                e.append(b(0, 13, -2.4, 16, 16.02, 18.4, 'casing_sill', only=('north', 'south', 'up', 'down')))
            else:
                e.append(b(0, -.02, -1.4, 16, 3.5, 17.4, 'casing_x', only=('north', 'south', 'up', 'down')))
            return e


# ---- the ring round the fire: ironstone, the Barrens' one stone, rusty and dark at the seams
def ironstone():
    im = flat(16, 16, '#6d4b38', 611, 3); rnd = random.Random(611)
    for _ in range(26):
        x, y, c = rnd.randrange(16), rnd.randrange(16), rnd.choice(('#7d553c', '#5d3f30', '#8a5f3f', '#553a2d'))
        for k in range(rnd.randint(1, 4)):
            put(im, x + k, y + k % 2, tone(c, rnd.randint(-4, 4)))
    return im


picture('ironstone', ironstone())


def stone(x0, z0, x1, z1, high, turn=0):
    spin = {'origin': [(x0 + x1) / 2, 0, (z0 + z1) / 2], 'axis': 'y', 'angle': turn} if turn else None
    return [b(x0, 0, z0, x1, high - 1.2, z1, 'ironstone', spin=spin, only=('north', 'south', 'east', 'west', 'up')),
            b(x0 + 1, high - 1.2, z0 + 1, x1 - 1, high, z1 - 1, 'ironstone', spin=spin, only=('north', 'south', 'east', 'west', 'up'))]


@piece('firestone', 0)
def ring_side():
    """A side of the ring; the fire is on the south."""
    return [stone(.2, 4, 5.4, 9.4, 4.4, 22.5), stone(5.6, 3.2, 10.8, 8.8, 5.2), stone(11.1, 4.2, 15.8, 9.2, 3.8, -22.5)]


@piece('firestone', 1)
def ring_corner():
    """The north-west corner."""
    return [stone(11, 4.4, 15.9, 9.4, 4.6), stone(6.6, 6.6, 11.8, 11.6, 5.2, 45), stone(4.2, 11.2, 9.2, 15.9, 4)]


# ------------------------------------------------------------------------------------------------ states
# ---- the sheets the camp's two games were built from (0.4.829, CampGames): one nailed up by the table in Cabin One, one on the board at the archers' line
SHEET_INK = {'p': '#e4dabd', 'q': '#cbbf9f', 'x': '#54524f', 'o': '#96907f', 'g': '#7f9c86', 'n': '#6f6650', 'r': '#b5483a', 'b': '#5b83ad', 'y': '#d9b34a', 'k': '#3a3a3c'}
SHEETS['sheets'] = Patches(HOME + 'sheets', 48)
SHEETS['sheets'].put('table', art("""
    ppppnnpppp
    pppppppppq
    ppxxxxxxpq
    pxggoggxpq
    pxgggoggxq
    xxxxxxxxxq
    pxpppppxpq
    pppppppppq
    pxoxopppoq
    poxoxoxxxq
    pxoxopppoq
    qqqqqqqqqq""", SHEET_INK))
SHEETS['sheets'].put('under', speck(flat(10, 12, '#d2c7a8', 8291, 2), 8291, ['#c2b694'], .06))
SHEETS['sheets'].put('target', art("""
    pppppq
    ppxxpq
    pxrrxq
    pxrrxq
    ppxxpq
    pppppq
    xoxpxq
    oxopoq""", SHEET_INK))
SHEETS['sheets'].put('board', art("""
    wwwwwwwwwwwwww
    wggggggggggggw
    wrrsssssssiigw
    wggggggggggggw
    wgwwwwgggggggw
    wwbbbbwggggggw
    wwbrrbwggggggw
    wwbrrbwggggggw
    wwbbbbwggggggw
    wgwwwwgggggggw
    wggggggggggggw
    wwwwwwwwwwwwww""", {'w': '#d6d0bd', 'g': '#3d5a49', 'r': '#a83c30', 's': '#c9a468', 'i': '#a9aeb0', 'b': '#3f74a8'}))


@piece('plan')
def plan():
    s = SHEETS['sheets']
    return 'sheets', [b(3.6, 1.4, 15.9, 13.6, 13.4, 15.95, None, s, north='@under'), b(3, 2, 15.7, 13, 14, 15.75, None, s, north='@table'), b(7.6, 13, 15.2, 8.4, 13.8, 15.9, 'iron')]


@piece('rules')
def rules():
    s = SHEETS['sheets']
    return 'sheets', [b(1, 8, 6.9, 15, 20, 7.6, 'pine_x', s, north='@board', south='boards_x'), b(2.4, 0, 7.6, 4, 19, 8.8, 'pine_y', up='pine_end'), b(12, 0, 7.6, 13.6, 19, 8.8, 'pine_y', up='pine_end'),
                      b(2.2, 9, 6.75, 8.2, 17, 6.8, None, s, north='@target'), b(4.8, 16.2, 6.4, 5.6, 17, 6.8, 'iron')]


def java_kinds():
    text = JAVA.read_text(); at = text.index('enum Kind implements StringRepresentable {') + len('enum Kind implements StringRepresentable {')
    return [k.strip().lower() for k in text[at:text.index(';', at)].split(',') if k.strip()]


def main():
    kinds = java_kinds(); models = {name: build(name, fn) for name, fn in MODELS.items()}
    assert not MISFITS, '\n'.join(sorted(set(MISFITS)))
    for name, sheet in SHEETS.items():
        PICTURES[HOME + name] = sheet.image()
    data = {f'models/{HOME}{name}.json': m for name, m in models.items()}
    drawn = {re.sub(r'_\d(_on)?$', '', name) for name in models}
    missing = [k for k in kinds if k not in drawn]
    partial = '--partial' in sys.argv
    if partial:
        sys.argv.remove('--partial'); print('not drawn yet:', ' '.join(missing)); kinds = [k for k in kinds if k in drawn]
    else:
        assert not missing, ('kinds without a model', missing)
    assert drawn <= set(java_kinds()), ('the game has no such kinds', drawn - set(java_kinds()))
    variants = {}
    for kind in kinds:
        for on in (False, True):
            for stage in range(6):
                name = next(n for n in (f'{kind}_{stage}{"_on" if on else ""}', f'{kind}_0_on' if on else f'{kind}_0', f'{kind}_{stage}', f'{kind}_0', *(f'{kind}_{k}' for k in range(6))) if n in models)
                for facing, y in FACING_Y.items():
                    v = {'model': NS + HOME + name}
                    if y:
                        v['y'] = y
                    variants[f'facing={facing},kind={kind},on={str(on).lower()},stage={stage}'] = v
    data['blockstates/camp_fitting.json'] = {'variants': variants}
    used = {v['model'].rsplit('/', 1)[1] for v in variants.values()}
    assert used == set(models), ('models no state shows', sorted(set(models) - used))
    named = {t.rsplit('/', 1)[1] for m in models.values() for t in m['textures'].values() if t not in WALLS.values()}
    assert partial or {p[len(HOME):] for p in PICTURES} == named, ('pictures no model uses', sorted({p[len(HOME):] for p in PICTURES} - named))
    lang_path = A / 'lang/en_us.json'; lang = json.loads(lang_path.read_text()); check = '--check' in sys.argv
    if check:
        assert lang.get('block.the_oldest_house.camp_fitting') == NAME, 'its name'
    elif lang.get('block.the_oldest_house.camp_fitting') != NAME:
        lang['block.the_oldest_house.camp_fitting'] = NAME; lang_path.write_text(flicker.dumps(lang, indent=2, ensure_ascii=False) + '\n')
    finish(__doc__, 'camp_fittings', PICTURES, data, "Camp Blood's cabins", record=False)


if __name__ == '__main__':
    main()

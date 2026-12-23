#!/usr/bin/env python3
"""The camp's two games (0.4.829, docs/CAMP_GAMES_0_4_829.md): every picture, model and state of the table tennis table and the archery target, of the
paddles, bows, arrows and ball they lend, and of the two plans they are built from.

Sixteen pixels to a block throughout. The face of the target is painted by the very rule that counts an arrow (ArcheryGame.ring), read from the Java, so
an arrow standing in red counts as red. The two sheets a reader holds up to read are the interface's own pixels. Run with --check to confirm the files.
"""
import json
import math
import random
import re
import sys
import flicker
from PIL import Image
from redrawn import A, NS, ROOT, Sheet, art, finish, flat, mix, model, part, speck, tone
from draw_cold_room_art import rgb, shade

JAVA = ROOT / 'src/main/java/io/github/knaitoe/theoldesthouse/labyrinth/ArcheryGame.java'
FACING_Y = {'north': 0, 'east': 90, 'south': 180, 'west': 270}
PICTURES, DATA = {}, {}


def put(im, x, y, c, a=255):
    if 0 <= x < im.width and 0 <= y < im.height:
        im.putpixel((x, y), (*(rgb(c) if isinstance(c, str) else c)[:3], a))


def fill(im, x0, y0, x1, y1, c):
    for y in range(y0, y1):
        for x in range(x0, x1):
            put(im, x, y, c)


def timber(w, h, base, seed, along='x'):
    """Sawn wood: streaks a shade apart along the grain."""
    rnd = random.Random(seed); im = Image.new('RGBA', (w, h)); n, m = (h, w) if along == 'x' else (w, h)
    for v in range(n):
        lift, u = rnd.choice((-5, -2, 0, 2, 4)), 0
        while u < m:
            run, step = rnd.randint(3, 7), rnd.randint(-4, 4)
            for k in range(u, min(m, u + run)):
                im.putpixel((k, v) if along == 'x' else (v, k), shade(base, lift + step + rnd.randint(-1, 1)))
            u += run
    return im


# ------------------------------------------------------------------------------------------------ the table, three blocks by two
GREEN, LINE, PLY, IRON = '#39664c', '#dedaca', '#a8895a', '#4a4f4d'
table = Sheet('block/table_tennis_table', 64)


def top(part_no):
    """Painted plywood, a white line round the edge, worn through to the wood at the corners and along the ends."""
    a, c = part_no % 3, part_no // 3; im = speck(flat(16, 16, GREEN, 8290 + part_no, 2), 8290 + part_no, ['#426f55', '#325c44'], .07)
    ends = 1 if a == 0 else 14 if a == 2 else None; side = 2 if c == 0 else 13
    for i in range(16):
        put(im, i, side, tone(LINE, -6 if (i * 7 + part_no * 5) % 11 == 0 else 0))
        if ends is not None and (i >= side if c == 0 else i <= side):
            put(im, ends, i, tone(LINE, -6 if (i * 5 + part_no * 3) % 9 == 0 else 0))
    if ends is not None:
        put(im, ends, side, PLY); inward = 1 if a == 0 else -1
        put(im, ends, 7 if c == 0 else 9, tone(PLY, -8)); put(im, ends + inward, 7 if c == 0 else 9, '#5d7a56')
    else:
        # The two halves of the top meet under the net.
        for i in range(16):
            for x in (7, 8):
                put(im, x, i, '#2d523d' if side != i else tone(LINE, -26))
    return im


def laid(im):
    """From the plan of a cell (along to the right, across downward) to the picture of a face seen from above, along running away from the reader."""
    return im.transpose(Image.Transpose.ROTATE_90)


for n in range(6):
    table.put(f'top_{n}', laid(top(n)))
table.put('under', timber(16, 16, '#927347', 8297, 'y'))
RIM = flat(16, 2, '#2b4d3a', 8298, 2)
for x in range(16):
    put(RIM, x, 1, tone('#8a6f47', -8 if x % 5 == 2 else 0))
table.put('rim', RIM)
table.put('iron', speck(flat(16, 16, IRON, 8299, 3), 8299, ['#6d5844', '#5d6360'], .07))
table.put('foot', flat(2, 2, '#1f2022', 8301, 1))
table.put('tape', speck(flat(16, 1, '#e8e4d6', 8302, 2), 8302, ['#cfc9b6'], .2))
NET = Image.new('RGBA', (16, 3), (0, 0, 0, 0))
for y in range(3):
    for x in range(16):
        if (x + y) % 2 == 0:
            put(NET, x, y, '#4d5a50' if y else '#5a685d')
table.put('net', NET)
table.put('red', flat(4, 6, '#a5342c', 8303, 2)); table.put('black', flat(4, 6, '#2a2a2e', 8304, 2))


def cell(u0, y0, w0, u1, y1, w1, all_=None, only=None, **faces):
    """A box of the table by its own measure: u along it, w to its right. Drawn facing north, so along runs away (toward smaller z) and right is east."""
    names = {'fore': 'north', 'back': 'south', 'left': 'west', 'right': 'east', 'up': 'up', 'down': 'down'}
    return part(table, [w0, y0, 16 - u1], [w1, y1, 16 - u0], all_, only=[names[f] for f in only] if only else None, **{names[f]: v for f, v in faces.items()})


def table_part(n):
    a, c = n % 3, n // 3; u0, u1, w0, w1 = (1 if a == 0 else 0), (15 if a == 2 else 16), (2 if c == 0 else 0), (14 if c == 1 else 16)
    lay = {'up': (f'top_{n}', w0, 16 - u1), 'down': 'under'}
    if a == 0:
        lay['back'] = 'rim'
    if a == 2:
        lay['fore'] = 'rim'
    lay['left' if c == 0 else 'right'] = 'rim'
    e = [cell(u0, 11, w0, u1, 12.5, w1, None, None, **lay)]
    # The line down the middle, half on each row.
    m0, m1 = (15.7, 16) if c == 0 else (0, .3)
    for lo, hi in ((2, 16),) if a == 0 else ((0, 14),) if a == 2 else ((0, 7), (9, 16)):
        e.append(cell(lo, 12.5, m0, hi, 12.55, m1, None, ['up'], up='strip'))
    # The frame under it, set in from the edge, and the legs, braced across.
    r0, r1 = (3.4, 4.6) if c == 0 else (11.4, 12.6); b0, b1 = (3 if a == 0 else 0), (13 if a == 2 else 16)
    e.append(cell(b0, 9.8, r0, b1, 11, r1, 'iron'))
    if a != 1:
        l0 = 3 if a == 0 else 11.4; x0 = 3.4 if c == 0 else 11
        e += [cell(l0, .6, x0, l0 + 1.6, 11, x0 + 1.6, 'iron'), cell(l0 - .1, 0, x0 - .1, l0 + 1.7, .6, x0 + 1.7, 'foot')]
        w2, w3 = (x0 + 1.6, 16) if c == 0 else (0, x0)
        e += [cell(l0 + .3, 4.4, w2, l0 + 1.3, 5.4, w3, 'iron'), cell(l0 + .3, 9.8, w2, l0 + 1.3, 11, w3, 'iron')]
    else:
        n0, n1 = (.8, 16) if c == 0 else (0, 15.2)
        e += [cell(8, 12.5, n0, 8, 14.8, n1, None, ['fore', 'back'], fore='net', back='net'), cell(7.7, 14.7, n0, 8.3, 15.5, n1, 'tape')]
        p0, p1 = (.2, 1.4) if c == 0 else (14.6, 15.8)
        c0, c1 = (p0, p1 + 1.4) if c == 0 else (p0 - 1.4, p1)
        e += [cell(7.3, 11, p0, 8.7, 15.7, p1, 'iron'), cell(6.6, 10.2, c0, 9.4, 11, c1, 'iron')]
        if c == 1:
            # The counter on the net's post: a plate to each side in the players' own colors. The numbers on them are the game's (TableTennisClient).
            e += [cell(7.7, 15.7, 15, 8.3, 17.2, 15.6, 'iron'), cell(7.7, 16.6, 15.6, 8.3, 17.2, 16.4, 'iron')]
            for lo, mine in ((16.4, 'red'), (19.9, 'black')):
                e.append(cell(7.5, 14.4, lo, 8.5, 19.4, lo + 3.2, mine))
            e.append(cell(7.4, 19.4, 16.4, 8.6, 19.9, 23.1, 'strap'))
    return e


table.put('strip', laid(speck(flat(16, 1, LINE, 8306, 2), 8306, [tone(LINE, -14)], .15)))
table.put('strap', flat(7, 2, '#8d918e', 8307, 3))
for n in range(6):
    DATA[f'models/block/table_tennis_table_{n}.json'] = model(table, table_part(n), 'top_0', render='cutout')
DATA['blockstates/table_tennis_table.json'] = {'variants': {
    f'facing={f},part={n}': {'model': NS + f'block/table_tennis_table_{n}', **({'y': y} if y else {})} for f, y in FACING_Y.items() for n in range(6)}}

# ------------------------------------------------------------------------------------------------ the target, two blocks high
RINGS_JAVA = [(n, float(r)) for n, r in re.findall(r'(GOLD|RED|BLUE|BLACK|WHITE)\("\w+",\d+,([\d.]+)\)', JAVA.read_text())]
assert [n for n, _ in RINGS_JAVA] == ['GOLD', 'RED', 'BLUE', 'BLACK', 'WHITE'], RINGS_JAVA
PAINT = {'GOLD': '#e2b63a', 'RED': '#b83a2e', 'BLUE': '#3f74a8', 'BLACK': '#2c2c30', 'WHITE': '#e2dcc8'}
STRAW, STRAW_DARK, STRAW_DEEP, TWINE, PINE = '#c4a65f', '#a98b4a', '#8b6f39', '#6d5a38', '#ab8050'
target = Sheet('block/archery_target', 64)


def ring_at(x, y):
    """ArcheryGame.ring: the ring of a pixel of the face, counted from its middle."""
    d = math.hypot(math.floor(x) + .5, math.floor(y) + .5)
    return next((n for n, r in RINGS_JAVA if d <= r), None)


def coils(w, h, seed):
    """Straw laid in ropes and bound, a rope to every three pixels."""
    rnd = random.Random(seed); im = Image.new('RGBA', (w, h))
    for y in range(h):
        for x in range(w):
            c = STRAW_DEEP if y % 3 == 2 else STRAW if (x + y // 3 * 2) % 4 else STRAW_DARK
            im.putpixel((x, y), shade(c, rnd.randint(-4, 4)))
    return im


def face():
    """Sixteen by eighteen: the painted canvas a block across, with the straw it is pinned to above, below and at its corners."""
    im = coils(16, 18, 8310); rnd = random.Random(8311)
    for y in range(1, 17):
        for x in range(16):
            n = ring_at(x - 8, 8 - y)
            if n:
                put(im, x, y, shade(PAINT[n], rnd.randint(-3, 3)))
    # Where arrows have stood before.
    for x, y in ((4, 6), (10, 4), (6, 12), (12, 10), (9, 7), (3, 11)):
        put(im, x, y, tone(PAINT[ring_at(x - 8, 8 - y)], -30))
    return im


FACE = face()
target.put('face_high', FACE.crop((0, 0, 16, 9))); target.put('face_low', FACE.crop((0, 9, 16, 18)))
BACK = coils(16, 18, 8312)
for y in range(18):
    for x in (3, 12):
        put(BACK, x, y, TWINE)
target.put('back_high', BACK.crop((0, 0, 16, 9))); target.put('back_low', BACK.crop((0, 9, 16, 18)))
target.put('side', coils(5, 9, 8313)); target.put('top', coils(16, 5, 8314))
target.put('rail', timber(16, 4, PINE, 8315)); target.put('post', timber(3, 16, PINE, 8316, 'y')); target.put('end', speck(flat(4, 4, tone(PINE, 14), 8317, 3), 8317, [tone(PINE, -14)], .2))
SLATE = timber(14, 7, tone(PINE, -10), 8318); BOARD = speck(flat(12, 5, '#2f3638', 8319, 2), 8319, ['#3b4446'], .12)
SLATE.paste(BOARD, (1, 1))
for y in range(1, 6):
    put(SLATE, 6, y, '#59605f' if y % 2 else '#4c5453'); put(SLATE, 7, y, '#4c5453' if y % 2 else '#59605f')
put(SLATE, 1, 1, '#c65a4a'); put(SLATE, 12, 1, '#6d97cf')
target.put('slate', SLATE); target.put('slate_back', timber(14, 7, tone(PINE, -16), 8320))


def bit(x0, y0, z0, x1, y1, z1, all_=None, spin=None, only=None, **faces):
    return part(target, [x0, y0, z0], [x1, y1, z1], all_, spin=spin, only=only, **faces)


LOW = [bit(0, 7, 5, 16, 16, 10, 'side', north='face_low', south='back_low', down='top', only=['north', 'south', 'east', 'west', 'down']),
       bit(1, 5.4, 5.6, 15, 7, 9.4, 'rail', east='end', west='end')]
LOW += [bit(x, 0, 6.2, x + 2, 5.4, 8.8, 'post', up='end', down='end') for x in (2, 12)]
LOW += [bit(7, 0, 13, 9, 13.4, 14.4, 'post', spin={'origin': [8, 0, 13.7], 'axis': 'x', 'angle': -22.5}, up='end', down='end')]
HIGH = [bit(0, 0, 5, 16, 9, 10, 'side', north='face_high', south='back_high', up='top', only=['north', 'south', 'east', 'west', 'up']),
        bit(1, 9, 6, 15, 16, 8, 'rail', north='slate', south='slate_back', east='post', west='post')]
DATA['models/block/archery_target_lower.json'] = model(target, LOW, 'back_low')
DATA['models/block/archery_target_upper.json'] = model(target, HIGH, 'back_low')
DATA['blockstates/archery_target.json'] = {'variants': {
    f'facing={f},half={h}': {'model': NS + f'block/archery_target_{h}', **({'y': y} if y else {})} for f, y in FACING_Y.items() for h in ('lower', 'upper')}}

# ------------------------------------------------------------------------------------------------ the paddles
RUBBER = {'red': '#a8322a', 'black': '#29292d'}
paddle = Sheet('item/table_tennis_paddle', 32)
for color, c in RUBBER.items():
    im = flat(8, 8, c, 8330, 1)
    for y in range(8):
        for x in range(8):
            if (x + y) % 2:
                put(im, x, y, tone(c, -9 if color == 'red' else 9))
    paddle.put(color, im)
paddle.put('ply', timber(8, 2, '#c39c62', 8331)); paddle.put('grip', timber(2, 6, '#8d5f34', 8332, 'y')); paddle.put('grip_end', flat(2, 2, '#6f4826', 8333, 3))
# The blade, wide and high, from its throat to its top: a wooden core with a sheet of rubber on each face, both of the paddle's own color, so that
# whose it is can be seen from wherever one stands.
ROWS = [(6, 10, 6, 7), (5, 11, 7, 8), (4, 12, 8, 13), (5, 11, 13, 14), (6, 10, 14, 15)]
paddle.put('ply_long', timber(1, 5, '#c39c62', 8334, 'y'))


def bat(rubber):
    def pt(x0, y0, z0, x1, y1, z1, all_=None, only=None, **faces):
        return part(paddle, [x0, y0, z0], [x1, y1, z1], all_, only=only, **faces)
    e = []
    for i, (x0, x1, y0, y1) in enumerate(ROWS):
        side = 'ply_long' if i == 2 else 'ply'
        e.append(pt(x0, y0, 7.6, x1, y1, 8.4, 'ply', None if i == 0 else ['east', 'west', 'up'] if i > 2 else ['east', 'west', 'down'] if i < 2 else ['east', 'west', 'up', 'down'], east=side, west=side))
        if i:
            at = (x0 - 4, 15 - y1)
            e.append(pt(x0, y0, 7.2, x1, y1, 7.6, rubber, ['north', 'east', 'west', 'up', 'down'], north=(rubber, *at)))
            e.append(pt(x0, y0, 8.4, x1, y1, 8.8, rubber, ['south', 'east', 'west', 'up', 'down'], south=(rubber, *at)))
    e.append(pt(7, .8, 7, 9, 6.6, 9, 'grip', up='grip_end', down='grip_end'))
    return e


# The left hand's are left out: the game then turns the right hand's round for it.
HELD = {
    'thirdperson_righthand': {'rotation': [0, -90, 10], 'translation': [0, 2.2, .8], 'scale': [.5, .5, .5]},
    'firstperson_righthand': {'rotation': [-8, -50, -12], 'translation': [-1.4, 2.7, .4], 'scale': [.48, .48, .48]},
    'gui': {'rotation': [0, 0, -45], 'translation': [0, 0, 0], 'scale': [1, 1, 1]},
    'ground': {'rotation': [0, 0, 0], 'translation': [0, 2, 0], 'scale': [.4, .4, .4]},
    'fixed': {'rotation': [0, 180, 0], 'translation': [0, 0, 0], 'scale': [.6, .6, .6]},
    'head': {'rotation': [0, 180, 0], 'translation': [0, 13, 7], 'scale': [.6, .6, .6]},
}
for mine in ('red', 'black'):
    m = model(paddle, bat(mine), 'ply'); m['gui_light'] = 'front'; m['display'] = HELD
    DATA[f'models/item/table_tennis_paddle_{mine}.json'] = m

# ------------------------------------------------------------------------------------------------ the bows, bent further at each stage, and their arrow
BOWS = {'': """
    ................
    ............wL..
    .........LLLlds.
    .......LLlllds..
    .....LLllddds...
    ....Llldd..s....
    ....gldd..s.....
    ...ggkd..s......
    ...gkk..s.......
    ..Lgkd.s........
    ..Llds..........
    .Lllds..........
    .Llds...........
    .wds............
    .Ls.............
    ................""", '_pulling_0': """
    .i..............
    .iia........LLw.
    ..aaa...LLLLllds
    ....aaLLlllldd.s
    ....gaaldddd..s.
    ....gkaa......s.
    ...ggkdaa....s..
    ...gkk..aa...s..
    ..Lgkd...aa.s...
    ..Lld.....afs...
    ..Lld....sffan..
    ..Lld..ss...nn..
    ..Lldss.........
    .Lldd...........
    .wds............
    ................""", '_pulling_1': """
    ................
    ..i.........LLw.
    ..iia...LLLLllds
    ...aaaLLlllldd.s
    ....gaalddd...s.
    ....gkaa......s.
    ...ggkdaa.....s.
    ...gkk..aa...s..
    ..Lgkd...aa..s..
    ..Lld.....aa.s..
    ..Lld......afs..
    ..Lld......ffa..
    .Lld....sss..nn.
    .Lldssss........
    .wdd............
    ................""", '_pulling_2': """
    ................
    ................
    ...i....LLLLLLw.
    ...iiaLLllllllds
    ....aaalddddd..s
    ....gaaa.......s
    ...ggkaaa.....s.
    ...gkkd.aa....s.
    ..Lgkd...aa...s.
    ..Lld.....aa..s.
    ..Lld......aafs.
    ..Lld......fffa.
    ..Lld....sssf.nn
    ..Lldssss.......
    ..wdd...........
    ................"""}
LIMB = {'red': ('#cf6250', '#a8382c', '#6b221b'), 'blue': ('#6b9acb', '#3d6da3', '#254467')}
BOW_DISPLAY = {
    'thirdperson_righthand': {'rotation': [-80, 260, -40], 'translation': [-1, -2, 2.5], 'scale': [.9, .9, .9]},
    'thirdperson_lefthand': {'rotation': [-80, -280, 40], 'translation': [-1, -2, 2.5], 'scale': [.9, .9, .9]},
    'firstperson_righthand': {'rotation': [0, -90, 25], 'translation': [1.13, 3.2, 1.13], 'scale': [.68, .68, .68]},
    'firstperson_lefthand': {'rotation': [0, 90, -25], 'translation': [1.13, 3.2, 1.13], 'scale': [.68, .68, .68]},
}
for color, (light, plain, dark) in LIMB.items():
    ink = {'L': light, 'l': plain, 'd': dark, 'w': '#ece6d4', 'g': '#4a4640', 'k': '#2a2725', 's': '#d8d1bd', 'a': '#caa468', 'i': '#a9adb0', 'f': plain, 'n': '#3a3634'}
    name = f'range_bow_{color}'
    for stage, rows in BOWS.items():
        PICTURES[f'item/{name}{stage}'] = art(rows, ink)
        DATA[f'models/item/{name}{stage}.json'] = {'parent': 'item/generated' if not stage else NS + f'item/{name}', 'textures': {'layer0': NS + f'item/{name}{stage}'},
            **({'display': BOW_DISPLAY, 'overrides': [{'predicate': {'pulling': 1, **({'pull': at} if at else {})}, 'model': NS + f'item/{name}_pulling_{i}'} for i, at in enumerate((0, .65, .9))]} if not stage else {})}
    # In the game's own layout for an arrow: seen from the side in the first sixteen pixels, tip to the right, and its feathers end on in the next rows.
    arrow = Image.new('RGBA', (32, 32), (0, 0, 0, 0))
    arrow.paste(art("""
        .fff............
        wfffd........ii.
        naaaaabaaaabaiii
        .fffd........jj.
        .fff............
        ..f.............
        ..f.............
        ffnww...........
        ..f.............
        ..f.............""", {'f': plain, 'd': dark, 'w': '#ece6d4', 'n': '#3a3634', 'a': '#caa468', 'b': '#a9824a', 'i': '#b4b8bb', 'j': '#83888b'}), (0, 0))
    PICTURES[f'entity/camp_games/arrow_{color}'] = arrow

# A bow nobody has stands against its target. The picture in a pack lies aslant, and set upright its string ran in steps; here it is built, half by half,
# up from the grip: a straight limb, a bent one, a tip, and the string from tip to tip.
hung = Sheet('block/range_bow', 32)
for color, (light, plain, dark) in LIMB.items():
    im = speck(flat(2, 4, plain, 8341, 2), 8341, [tone(plain, 10)], .2)
    for y in range(4):
        put(im, 0, y, light)
    hung.put(color, im); hung.put(color + '_edge', speck(flat(2, 4, dark, 8342, 2), 8342, [tone(dark, 8)], .2))
hung.put('grip', art("""
    gk
    kk
    gk
    kk""", {'g': '#5a4a3c', 'k': '#3a2f27'})); hung.put('tip', flat(1, 2, '#ece6d4', 8343, 2)); hung.put('string', speck(flat(1, 20, '#e2dcc8', 8344, 2), 8344, ['#cfc7b0'], .2))


def bow(color):
    def pt(lo, hi, all_, spin=None, only=None, **faces):
        return part(hung, lo, hi, all_, spin=spin, only=only, **faces)
    edge = color + '_edge'; sides = {'east': edge, 'west': edge, 'up': edge, 'down': edge}
    e = [pt([3.2, 6, 7], [5.2, 10, 9], 'grip'), pt([7.9, -1.4, 7.8], [8.3, 17.4, 8.2], 'string', only=['north', 'south', 'east', 'west'])]
    for up in (True, False):
        def half(x0, y0, z0, x1, y1, z1, all_, at=None, lean=0, **faces):
            lo, hi, spin = [x0, y0, z0], [x1, y1, z1], {'origin': [*at, 8], 'axis': 'z', 'angle': -lean} if at else None
            if not up:
                lo[1], hi[1] = 16 - y1, 16 - y0
                if spin:
                    spin = {'origin': [at[0], 16 - at[1], 8], 'axis': 'z', 'angle': lean}
            e.append(pt(lo, hi, all_, spin, **faces))
        half(3.6, 10, 7.2, 5, 11.6, 8.8, color, **sides)
        half(3.7, 11.2, 7.25, 5, 14.9, 8.75, color, (4.35, 11.4), 22.5, **sides)
        half(5.05, 14.4, 7.35, 6.25, 17.9, 8.65, color, (5.65, 14.6), 45, **sides)
        half(7.6, 16.6, 7.5, 8.6, 18.2, 8.5, 'tip')
    return e


for color in LIMB:
    DATA[f'models/block/range_bow_{color}.json'] = model(hung, bow(color), 'grip')

# ------------------------------------------------------------------------------------------------ the ball, its shadow, and where its player is looking
PICTURES['entity/camp_games/ball'] = art("""
    abbccdde
    bbcddeee""", {'a': '#ffffff', 'b': '#f6f1e2', 'c': '#ece5d2', 'd': '#d8cfb9', 'e': '#bdb39b'})
PICTURES['entity/camp_games/ball_shadow'] = art("""
    .kk.
    kkkk
    kkkk
    .kk.""", {'k': '#000000'})
PICTURES['entity/camp_games/aim'] = art("""
    .ww.
    w..w
    w..w
    .ww.""", {'w': '#ffffff'})

# ------------------------------------------------------------------------------------------------ the pictures in a reader's pockets
PAPER, PAPER_SHADE, PENCIL, PENCIL_SOFT = '#ece2c8', '#cfc3a4', '#4b4a4c', '#8d897f'
G = {'g': '#4a7a5e', 'G': '#5b8f70', 'd': '#2b4d3a', 'w': '#e4e0d0', 'i': '#5b615e', 'I': '#3c413f', 'n': '#8b988c', 'm': '#5d6a62',
     'r': '#b43c32', 'R': '#8c2a24', 'q': '#cc5a4c', 'h': '#a97b46', 'H': '#805a30', 'b': '#fbf7ea', 'B': '#cfc6b0'}
PICTURES['item/table_tennis_table'] = art("""
    ................
    .........qqrr...
    ........qrrrrr..
    ..bb....rrrrrR..
    ..bB....rrrrrR..
    ........rrrrRR..
    .........hRRR...
    ....www.hH......
    ....nmnhH.......
    ..wwmnmwwwwwww..
    .wggnmnggggGGGw.
    wggggnmggggggggw
    wwwwwwwwwwwwwwww
    dddddddddddddddd
    .iI..........Ii.
    .i............i.""", G)
RINGS_ICON = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
fill(RINGS_ICON, 2, 0, 14, 12, STRAW_DARK)
for y in range(12):
    for x in range(12):
        d = math.hypot(x - 5.5, y - 5.5); c = next((PAINT[n] for n, r in (('GOLD', 1), ('RED', 2.4), ('BLUE', 3.7), ('BLACK', 4.9), ('WHITE', 6.1)) if d <= r), None)
        if c:
            put(RINGS_ICON, x + 2, y, c)
fill(RINGS_ICON, 2, 12, 14, 13, PINE)
for y in (13, 14, 15):
    for x in (3, 4, 11, 12):
        put(RINGS_ICON, x, y, tone(PINE, -12 if x in (4, 12) else 0))
put(RINGS_ICON, 7, 13, tone(PINE, -30)); put(RINGS_ICON, 8, 14, tone(PINE, -30))
PICTURES['item/archery_target'] = RINGS_ICON
SHEET_INK = {'p': PAPER, 'q': PAPER_SHADE, 'x': '#6f6b68', 'o': '#a49d8c', 'h': '#7d7460', 'g': '#9cb3a2', 'r': '#c0665a'}
PICTURES['item/table_tennis_plan'] = art("""
    ................
    ..pppphhppppp...
    ..ppppppppppppq.
    ..pppppppxppppq.
    ..ppppxxxxxxxpq.
    ..pppxgggxggxpq.
    ..ppxgggxggxppq.
    ..pxxxxxxxxxppq.
    ..pxpppppppxpqq.
    ..pxpppppppppqq.
    ..pppppppppppqq.
    ..poxoxopppppqq.
    ..pxoxoxppoxopq.
    ..poxoxoppooopq.
    ..ppppppppppppq.
    ..qqqqqqqqqqqqq.""", SHEET_INK)
PICTURES['item/archery_plan'] = art("""
    ................
    ..pppphhppppp...
    ..ppppppppppppq.
    ..pppxoooxppppq.
    ..ppxorrroxpppq.
    ..pporpppropppq.
    ..pporprproooxq.
    ..pporpppropppq.
    ..ppxorrroxppqq.
    ..pppxoooxppppq.
    ..ppppppppppppq.
    ..poxoxopppppqq.
    ..pxoxoxppoxopq.
    ..poxoxoppooopq.
    ..ppppppppppppq.
    ..qqqqqqqqqqqqq.""", SHEET_INK)
for name in ('table_tennis_table', 'archery_target', 'table_tennis_plan', 'archery_plan'):
    DATA[f'models/item/{name}.json'] = {'parent': 'item/generated', 'textures': {'layer0': NS + f'item/{name}'}}

# ------------------------------------------------------------------------------------------------ the two sheets, held up to read (CampPlanScreen)
SCREEN = ROOT / 'src/main/java/io/github/knaitoe/theoldesthouse/client/CampPlanScreen.java'
W, H, GRID_X, GRID_Y, CELL, MADE_X, MADE_Y = (int(re.search(rf'\b{n}=(\d+)', SCREEN.read_text()).group(1)) for n in ('W', 'H', 'GRID_X', 'GRID_Y', 'CELL', 'MADE_X', 'MADE_Y'))
LETTERS = {'F': '74644', 'T': '72222', 'I': '72227', 'N': '57775', '0': '75557', '1': '26227', '2': '71747', '3': '71717', '4': '55711', '5': '74717', '6': '74757', '7': '71244', '9': '75717', ' ': '00000'}


def paper(seed):
    """A sheet out of a binder: soft at its edges, ruled in faint blue, three holes down its side, and the hole of the nail it hung on."""
    rnd = random.Random(seed); im = Image.new('RGBA', (256, 256), (0, 0, 0, 0))
    for y in range(H):
        for x in range(W):
            if min(x, W - 1 - x) + min(y, H - 1 - y) < 2:
                continue
            edge = min(x, W - 1 - x, y, H - 1 - y); c = PAPER if edge > 1 else tone(PAPER, -10) if edge else tone(PAPER, -22)
            im.putpixel((x, y), shade(c, rnd.randint(-1, 1)))
    for y in range(26, H - 8, 10):
        for x in range(2, W - 2):
            if x % 23 != 7:
                put(im, x, y, mix(PAPER, '#9db4c4', .32))
    for y in range(2, H - 2):
        put(im, 13, y, mix(PAPER, '#c27a6c', .30))
    for hole in (32, H // 2, H - 32):
        for y in range(-3, 4):
            for x in range(-3, 4):
                d = math.hypot(x, y)
                if d < 2.6:
                    im.putpixel((6 + x, hole + y), (0, 0, 0, 0))
                elif d < 3.5:
                    put(im, 6 + x, hole + y, tone(PAPER, -26))
    # Where it has been folded in four, and thumbed.
    for x in range(2, W - 2):
        if im.getpixel((x, H // 2 + 5))[3]:
            put(im, x, H // 2 + 5, tone(PAPER, -9)); put(im, x, H // 2 + 6, tone(PAPER, 6))
    for cx, cy, r in ((W - 20, H - 24, 9), (30, H - 14, 6)):
        for y in range(cy - r, cy + r):
            for x in range(cx - r, cx + r):
                if math.hypot(x - cx, (y - cy) * 1.2) < r and (x + y) % 2 and im.getpixel((x, y))[3]:
                    put(im, x, y, tone(PAPER, -8))
    for x, y, c in ((97, 4, '#3a3630'), (98, 4, '#3a3630'), (97, 5, '#3a3630'), (98, 5, '#3a3630'), (98, 3, '#8a8068'), (98, 2, '#8a8068'), (99, 1, '#a89c80'), (96, 4, tone(PAPER, -24)), (99, 5, tone(PAPER, -24))):
        put(im, x, y, c)
    return im


class Pencil:
    """A soft pencil: a line a pixel wide, now darker and now lighter, that runs a little over at its ends."""
    def __init__(self, im, seed):
        self.im, self.rnd = im, random.Random(seed)

    def line(self, x0, y0, x1, y1, c=PENCIL, over=0, gap=0):
        d = math.hypot(x1 - x0, y1 - y0) or 1; ux, uy = (x1 - x0) / d, (y1 - y0) / d; n = round(max(abs(x1 - x0), abs(y1 - y0)) * (1 + 2 * over / d)) or 1
        x0, y0, x1, y1 = x0 - ux * over, y0 - uy * over, x1 + ux * over, y1 + uy * over; press = 0
        for i in range(n + 1):
            if i % 5 == 0:
                press = self.rnd.choice((.0, .10, .18, .30))
            if gap and i % (2 * gap) >= gap:
                continue
            put(self.im, round(x0 + (x1 - x0) * i / n), round(y0 + (y1 - y0) * i / n), mix(c, PAPER, press))

    def path(self, points, c=PENCIL, shut=False, **k):
        for (ax, ay), (bx, by) in zip(points, points[1:] + (points[:1] if shut else [])):
            self.line(ax, ay, bx, by, c, **k)

    def ring(self, cx, cy, r, c=PENCIL):
        n = max(12, round(r * 7))
        for i in range(n):
            a = 2 * math.pi * i / n; put(self.im, round(cx + r * math.cos(a)), round(cy + r * math.sin(a)), mix(c, PAPER, self.rnd.choice((0, .1, .2, .3))))

    def words(self, x, y, text, c=PENCIL):
        for ch in text:
            for j, row in enumerate(LETTERS[ch]):
                for i in range(3):
                    if int(row) >> (2 - i) & 1:
                        put(self.im, x + i, y + j, mix(c, PAPER, self.rnd.choice((0, .12, .25))))
            x += 4 if ch != ' ' else 2

    def measure(self, ax, ay, bx, by, text, at):
        """A dimension: a thin line with a tick at each end, and what it measures written beside it."""
        self.line(ax, ay, bx, by, PENCIL_SOFT); d = math.hypot(bx - ax, by - ay); nx, ny = -(by - ay) / d * 2, (bx - ax) / d * 2
        for x, y in ((ax, ay), (bx, by)):
            self.line(x - nx, y - ny, x + nx, y + ny, PENCIL_SOFT)
        self.words(*at, text)


def squares(im, seed):
    """The nine squares of a crafting table, ruled by hand, and an arrow to the thing they make."""
    p = Pencil(im, seed); rnd = random.Random(seed); n = 3 * CELL
    for i in range(4):
        a, c = rnd.choice((0, 0, 1)), rnd.choice((0, 0, -1))
        p.line(GRID_X + i * CELL + a, GRID_Y, GRID_X + i * CELL + c, GRID_Y + n, over=2); p.line(GRID_X, GRID_Y + i * CELL + c, GRID_X + n, GRID_Y + i * CELL + a, over=2)
    y = GRID_Y + n // 2
    p.path([(GRID_X + n + 10, y), (MADE_X - 10, y)]); p.path([(MADE_X - 16, y - 5), (MADE_X - 10, y), (MADE_X - 16, y + 5)])
    x0, y0 = MADE_X - 3, MADE_Y - 3; p.path([(x0, y0), (x0 + 26, y0 + 1), (x0 + 26, y0 + 26), (x0 + 1, y0 + 26)], shut=True, over=1)


def table_plan():
    im = paper(8350); p = Pencil(im, 8351)

    def at(x, z, y):
        return 92 + x * 1.95 + z * 1.15, 60 - x * .42 + z * .74 - y * 1.55
    # The far legs first, then the top over them, the net, and the near legs.
    for x, z in ((-20, -11), (18, -11)):
        p.path([at(x, z, 0), at(x, z, 11)], PENCIL_SOFT)
    for x, z in ((-20, 11), (18, 11)):
        p.path([at(x, z, 0), at(x, z, 11)]); p.path([at(x + 1.4, z, 0), at(x + 1.4, z, 11)]); p.path([at(x, z, 0), at(x + 1.4, z, 0)])
        p.path([at(x, z, 5), at(x, -2, 5)], PENCIL_SOFT)
    top_ = [at(-23, -14, 12.5), at(23, -14, 12.5), at(23, 14, 12.5), at(-23, 14, 12.5)]
    xs, ys = [q[0] for q in top_], [q[1] for q in top_]
    for y in range(int(min(ys)), int(max(ys)) + 1):
        for x in range(int(min(xs)), int(max(xs)) + 1):
            if all((bx - ax) * (y - ay) - (by - ay) * (x - ax) >= 0 for (ax, ay), (bx, by) in zip(top_, top_[1:] + top_[:1])):
                put(im, x, y, mix(PAPER, '#8fae98', .42 if (x + y) % 3 else .30))
    p.path(top_, shut=True, over=1); p.path([at(-23, 14, 11), at(23, 14, 11)]); p.path([at(-23, 14, 12.5), at(-23, 14, 11)]); p.path([at(23, 14, 12.5), at(23, 14, 11), at(23, -14, 11)])
    p.path([at(-23, 0, 12.5), at(23, 0, 12.5)], PENCIL_SOFT, gap=3)
    a, b_, c, d = at(0, -16, 12.7), at(0, 16, 12.7), at(0, 16, 17), at(0, -16, 17)
    p.path([a, b_, c, d], shut=True)
    for i in range(1, 16):
        t = i / 16; x, y = a[0] + (b_[0] - a[0]) * t, a[1] + (b_[1] - a[1]) * t; p.line(x, y, x, y - (a[1] - d[1]), PENCIL_SOFT)
    q, r = at(-23, 20, 6), at(23, 20, 6); p.measure(*q, *r, '9 FT', (round((q[0] + r[0]) / 2) + 2, round((q[1] + r[1]) / 2) + 3))
    q, r = at(28, -14, 12), at(28, 14, 12); p.measure(*q, *r, '5 FT', (round((q[0] + r[0]) / 2) + 4, round((q[1] + r[1]) / 2) - 6))
    q, r = at(-29, 8, 0), at(-29, 8, 12.5); p.measure(*q, *r, '30 IN', (round(q[0]) - 21, round((q[1] + r[1]) / 2) - 2))
    squares(im, 8352)
    return im


def target_plan():
    im = paper(8360); p = Pencil(im, 8361)
    # From in front: the straw, the five rings on their canvas, the slate, and what it all stands on.
    x0, y0 = 40, 38
    p.path([(x0, y0), (x0 + 36, y0), (x0 + 36, y0 + 38), (x0, y0 + 38)], shut=True, over=1)
    cx, cy = x0 + 18, y0 + 19
    for y in range(-18, 19):
        for x in range(-18, 19):
            d = math.hypot(x, y); n = next((n for n, r in RINGS_JAVA if d <= r * 2.2), None)
            if n and n != 'WHITE':
                put(im, cx + x, cy + y, mix(PAPER, PAINT[n], .34 if (x + y) % 2 else .22))
    for _, r in RINGS_JAVA:
        p.ring(cx, cy, r * 2.2)
    p.path([(x0 + 3, y0), (x0 + 3, y0 - 13), (x0 + 33, y0 - 13), (x0 + 33, y0)]); p.line(x0 + 18, y0 - 12, x0 + 18, y0 - 1, PENCIL_SOFT)
    p.path([(x0 - 2, y0 + 39), (x0 + 38, y0 + 39), (x0 + 38, y0 + 42), (x0 - 2, y0 + 42)], shut=True)
    for x in (x0 + 4, x0 + 28):
        p.path([(x, y0 + 43), (x, y0 + 54), (x + 4, y0 + 54), (x + 4, y0 + 43)])
    p.measure(x0 - 9, y0 + 1, x0 - 9, y0 + 37, '3 FT', (x0 - 25, y0 + 17))
    # And from the side, with the leg it leans on.
    x1 = 112
    p.path([(x1, y0), (x1 + 11, y0), (x1 + 11, y0 + 38), (x1, y0 + 38)], shut=True, over=1)
    for y in range(y0 + 4, y0 + 38, 4):
        p.line(x1 + 1, y, x1 + 10, y, PENCIL_SOFT)
    p.path([(x1 + 3, y0), (x1 + 3, y0 - 13), (x1 + 7, y0 - 13), (x1 + 7, y0)]); p.path([(x1 - 1, y0 + 39), (x1 + 12, y0 + 39), (x1 + 12, y0 + 42), (x1 - 1, y0 + 42)], shut=True)
    p.path([(x1 + 3, y0 + 43), (x1 + 3, y0 + 54), (x1 + 8, y0 + 54), (x1 + 8, y0 + 43)])
    p.line(x1 + 11, y0 + 16, x1 + 26, y0 + 54); p.line(x1 + 11, y0 + 9, x1 + 29, y0 + 54); p.line(x1 + 26, y0 + 54, x1 + 29, y0 + 54)
    for i in range(3):
        p.line(x1 - 14 - 6 * i, y0 + 19, x1 - 11 - 6 * i, y0 + 19, PENCIL_SOFT)
    p.path([(x1 - 6, y0 + 16), (x1 - 2, y0 + 19), (x1 - 6, y0 + 22)], PENCIL_SOFT)
    # What each ring counts, from the middle out.
    for i, (ring, points) in enumerate((('GOLD', '9'), ('RED', '7'), ('BLUE', '5'), ('BLACK', '3'), ('WHITE', '1'))):
        x, y = x1 + 40, y0 + 2 + i * 9
        fill(im, x, y, x + 7, y + 5, mix(PAPER, PAINT[ring], .62)); p.path([(x - 1, y - 1), (x + 7, y - 1), (x + 7, y + 5), (x - 1, y + 5)], PENCIL_SOFT, shut=True); p.words(x + 12, y, points)
    # Somebody missed.
    hx, hy = W - 14, 30
    for x, y in ((0, 0), (1, 0), (0, 1), (1, 1), (2, 1), (0, -1)):
        im.putpixel((hx + x, hy + y), (0, 0, 0, 0))
    for x, y in ((-1, 0), (-1, 1), (2, 0), (3, 1), (1, 2), (0, 2), (1, -1), (0, -2), (-1, -1), (2, 2), (-2, 2), (3, 3), (0, -3)):
        put(im, hx + x, hy + y, tone(PAPER, -34 if abs(x) + abs(y) < 4 else -18))
    squares(im, 8362)
    return im


PICTURES['gui/camp_plan_table_tennis'] = table_plan()
PICTURES['gui/camp_plan_archery'] = target_plan()

for sheet in (table, target, paddle, hung):
    PICTURES[sheet.name] = sheet.image()

# ------------------------------------------------------------------------------------------------ what they are called, and what is written on the sheets
NAMES = {
    'block.the_oldest_house.table_tennis_table': 'Table Tennis Table',
    'block.the_oldest_house.archery_target': 'Archery Target',
    'item.the_oldest_house.table_tennis_paddle_red': 'Red Paddle',
    'item.the_oldest_house.table_tennis_paddle_black': 'Black Paddle',
    'item.the_oldest_house.range_bow_red': 'Red Range Bow',
    'item.the_oldest_house.range_bow_blue': 'Blue Range Bow',
    'item.the_oldest_house.table_tennis_plan': 'Plan: Table Tennis Table',
    'item.the_oldest_house.archery_plan': 'Plan: Archery Target',
    'entity.the_oldest_house.range_arrow': 'Range Arrow',
    'gui.the_oldest_house.table_tennis_plan': 'Takes two. First to eleven, two clear, winner stays on. The rest of you watch, or put your name down.',
    'gui.the_oldest_house.archery_plan': 'Takes two. One arrow each in turn, three to an end, three ends. Nobody goes for an arrow until both have shot.',
}


def main():
    path = A / 'lang/en_us.json'; lang = json.loads(path.read_text()); wrong = {k: v for k, v in NAMES.items() if lang.get(k) != v}
    if '--check' in sys.argv:
        assert not wrong, wrong
    elif wrong:
        lang.update(wrong); path.write_text(flicker.dumps(lang, indent=2, ensure_ascii=False) + '\n')
    finish(__doc__, 'camp_games', PICTURES, DATA, "the camp's two games", record=False)


if __name__ == '__main__':
    main()

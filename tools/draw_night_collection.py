"""0.4.809, The Night Collection: the street's things (CollectionBlock), drawn facing north. A wheeled bin with its lid shut; the things put
out beside the porches (a black bag, a broken microwave, a carpet rolled and tied with string, a standard lamp, a child's car seat, a box
of plates, a fan heater); a porch light off and on; a house's window dark, lit, and with its sash up; and an access panel on the refuse
truck's body, shut and open on the dark.

The art pass (review of 0.4.809): the street's own materials, each drawn in several variants that the block state picks by position
(red brick, yellow stock brick, painted render and pebble-dash for the fronts; stone banding; slate and clay-tile roofs with their stairs
and slabs; tarmac, its no-waiting line and a gully; concrete flags, a granite kerb, the encaustic garden paths, the alley's setts; the
railway arch's sooty brick, the dark under it and the fade into it; the corner shop's roller shutter; the embankment's scrub, the garden
privet, the bridge's parapet and its ballast and rails; a painted garden gate). New fittings of the same block: four front doors, the
seven house numbers, sash windows with curtains or nets, the porch canopy and its posts, a low garden wall with a coping, chimney pots,
downpipes, a satellite dish, a recycling crate, plant pots, the sodium lamp's column and head, the alley's bulkhead, the council's
notice cable-tied to a column, the account taped to the alley wall, and the refuse truck's parts for its displays (cab, body, hopper,
round wheels, chassis, lift and beacons). The keepsakes are items of their own: a slipper, a dog's lead, a mug, a child's mitten and a
cat's collar.

--check verifies everything. --sheet PATH also writes a contact sheet of the new art, eight times up, labeled."""
from pathlib import Path
from PIL import Image, ImageDraw
import argparse, json, math, random
import flicker
import looks
import tile_marks

ROOT = Path(__file__).resolve().parents[1]; A = ROOT / 'src/main/resources/assets/the_oldest_house'; NS = 'the_oldest_house:'
T = 'block/night_collection/'
KINDS = ['bin', 'bag', 'microwave', 'carpet', 'lamp', 'car_seat', 'plates', 'heater', 'porch_light', 'window', 'panel',
         'door_panelled', 'door_six_panel', 'door_glazed', 'door_replaced',
         'number_1', 'number_2', 'number_3', 'number_4', 'number_5', 'number_6', 'number_7',
         'sash_lower', 'sash_upper', 'net_lower', 'net_upper',
         'canopy', 'porch_post', 'garden_wall', 'chimney_pot', 'downpipe', 'satellite_dish', 'recycling_crate', 'plant_pot',
         'lamp_post', 'lamp_head', 'bulkhead', 'cable_tie_notice', 'wall_notice',
         'truck_cab', 'truck_body', 'truck_hopper', 'truck_wheel', 'truck_chassis', 'truck_lift', 'truck_beacon']
STAGES = {'bin': 1, 'bag': 1, 'microwave': 1, 'carpet': 1, 'lamp': 1, 'car_seat': 1, 'plates': 1, 'heater': 1, 'porch_light': 2, 'window': 3, 'panel': 2,
          'door_panelled': 2, 'door_six_panel': 2, 'door_glazed': 2, 'door_replaced': 2,
          'sash_lower': 3, 'sash_upper': 3, 'net_lower': 3, 'net_upper': 3,
          'garden_wall': 3, 'chimney_pot': 3, 'downpipe': 3, 'plant_pot': 3, 'lamp_post': 2}


# ------------------------------------------------------------------------------------------------ drawing helpers
def C(h):
    h = h.lstrip('#'); return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4))


def mix(a, b, t):
    return tuple(round(a[i] + (b[i] - a[i]) * t) for i in range(3))


def lift(c, d):
    return tuple(max(0, min(255, round(v + d))) for v in c[:3])


def canvas(w=16, h=16, fill=(0, 0, 0, 0)):
    return Image.new('RGBA', (w, h), fill)


def put(px, x, y, c, a=255):
    px[x, y] = tuple(c[:3]) + (a,)


def grain(seed, base, amp, w=16, h=16):
    r = random.Random(seed); im = canvas(w, h); px = im.load(); b = C(base) if isinstance(base, str) else base
    for y in range(h):
        for x in range(w): put(px, x, y, lift(b, r.randint(-amp, amp)))
    return im


def walk(px, r, x, y, n, c, w=16, h=16, dx=(-1, 0, 1), dy=(1,)):
    """A crack or a streak: a random walk of n pixels."""
    for _ in range(n):
        if 0 <= x < w and 0 <= y < h: put(px, x, y, c)
        x = (x + r.choice(dx)) % w; y = y + r.choice(dy)
        if y >= h or y < 0: break


def plain(colour, edge=None):
    im = Image.new('RGBA', (16, 16), colour); d = ImageDraw.Draw(im)
    if edge: d.rectangle((0, 0, 15, 15), outline=edge)
    return im


# ------------------------------------------------------------------------------------------------ the street's things (0.4.809)
def bin_side():
    im = plain('#2f4a3a'); d = ImageDraw.Draw(im)
    for x in (3, 7, 11): d.line((x, 2, x, 14), fill='#274031')
    d.line((0, 1, 15, 1), fill='#3d5d49'); d.line((0, 15, 15, 15), fill='#1f3328')
    return im


def bin_front():
    im = bin_side(); d = ImageDraw.Draw(im)
    d.rectangle((5, 5, 10, 9), fill='#d8d2c0'); d.text((6, 4), '', fill='#000')
    d.line((6, 7, 9, 7), fill='#5a5a5a')
    return im


def bin_lid():
    im = plain('#264034', '#1b2e25'); d = ImageDraw.Draw(im)
    d.rectangle((2, 12, 13, 14), fill='#1b2e25'); d.line((3, 13, 12, 13), fill='#355a47')
    return im


def bag():
    im = plain('#17181a'); d = ImageDraw.Draw(im)
    for x, y, w in ((2, 3, 4), (9, 5, 3), (4, 10, 5), (11, 12, 2)): d.line((x, y, x + w, y + 1), fill='#3a3d42')
    d.point((7, 7), fill='#55595f'); d.point((12, 3), fill='#55595f')
    return im


def microwave_front():
    im = plain('#c9c9c4', '#8f8f8a'); d = ImageDraw.Draw(im)
    d.rectangle((1, 2, 10, 13), fill='#26292b', outline='#6b6b67'); d.line((2, 3, 6, 3), fill='#4a5257')
    d.line((3, 6, 9, 12), fill='#8a9196')
    d.rectangle((12, 3, 14, 5), fill='#3a3d3f')
    for y in (7, 9, 11): d.line((12, y, 14, y), fill='#7a7a76')
    return im


def microwave_body():
    """Scuffed enamel sides, lit from above, and a rating sticker half peeled."""
    r = random.Random(8091); im = canvas(); px = im.load(); b = C('#c9c9c4')
    for y in range(16):
        for x in range(16): put(px, x, y, lift(b, 10 - y * 1.1 + r.randint(-3, 3)))
    for _ in range(7):
        x, y = r.randint(1, 14), r.randint(2, 14)
        for i in range(r.randint(2, 4)):
            if x + i < 16: put(px, x + i, y, lift(b, -38))
    d = ImageDraw.Draw(im); d.rectangle((9, 9, 13, 12), fill='#ecebe3'); d.line((10, 10, 12, 10), fill='#77776f'); d.point((10, 11), fill='#77776f')
    d.point((13, 12), fill='#b5b4ac'); d.rectangle((0, 0, 15, 15), outline='#8f8f8a')
    return im


def carpet_side():
    im = plain('#7d2e2a'); d = ImageDraw.Draw(im)
    for x in range(0, 16, 4): d.line((x, 0, x + 2, 15), fill='#943b34')
    for x in (3, 12): d.rectangle((x, 0, x, 15), fill='#d8c79a')
    return im


def carpet_end():
    im = plain('#6a2622'); d = ImageDraw.Draw(im)
    for r in (6, 4, 2): d.ellipse((7.5 - r, 7.5 - r, 7.5 + r, 7.5 + r), outline='#a0463d')
    d.point((7, 7), fill='#2e0f0d')
    return im


def shade():
    im = plain('#e3d4b0'); d = ImageDraw.Draw(im)
    for x in range(1, 16, 3): d.line((x, 0, x, 15), fill='#d6c59e')
    d.line((0, 15, 15, 15), fill='#b9a67c')
    return im


def brass():
    """The standard lamp's stem and foot: brass gone brown from the top down, bright where hands held it."""
    r = random.Random(8092); im = canvas(); px = im.load(); bright, dull = C('#c9a24e'), C('#6e5626')
    for y in range(16):
        for x in range(16):
            t = 0.25 + 0.5 * (1 - y / 15) + (0.15 if x in (0, 1, 14, 15) else 0)
            c = mix(bright, dull, min(1, t))
            if x in (5, 6): c = lift(c, 22)
            put(px, x, y, lift(c, r.randint(-4, 4)))
    for _ in range(6): put(px, r.randint(0, 15), r.randint(0, 9), C('#4f5a3a'))
    return im


def fabric():
    im = plain('#3d4148'); d = ImageDraw.Draw(im)
    for y in range(1, 16, 3): d.line((0, y, 15, y), fill='#353840')
    d.rectangle((6, 4, 9, 12), fill='#2a2c31')
    return im


def shell():
    """The car seat's molded shell: ribs, a lighter rim and scuffs."""
    r = random.Random(8093); im = canvas(); px = im.load(); b = C('#25272b')
    for y in range(16):
        for x in range(16):
            c = lift(b, r.randint(-2, 2))
            if x % 5 == 1: c = lift(c, 12)
            if x % 5 == 2: c = lift(c, -6)
            if y < 2: c = lift(c, 14)
            put(px, x, y, c)
    for _ in range(4): put(px, r.randint(0, 15), r.randint(3, 15), lift(b, 34))
    return im


def cardboard():
    im = plain('#b48a58', '#8e6a40'); d = ImageDraw.Draw(im)
    d.line((0, 7, 15, 7), fill='#c9a06a'); d.line((2, 10, 9, 10), fill='#5a4a3a')
    return im


def plates_top():
    im = cardboard(); d = ImageDraw.Draw(im)
    for cx, cy in ((5, 5), (11, 5), (5, 11), (11, 11)):
        d.ellipse((cx - 3, cy - 3, cx + 2, cy + 2), fill='#ecebe4', outline='#bdbcb4'); d.ellipse((cx - 1, cy - 1, cx, cy), fill='#d9d8d0')
    return im


def grille():
    im = plain('#d8d0b8', '#9e957c'); d = ImageDraw.Draw(im)
    d.rectangle((2, 3, 13, 11), fill='#4a463e')
    for y in range(4, 11, 2): d.line((3, y, 12, y), fill='#8a8270')
    d.rectangle((10, 13, 12, 14), fill='#a8402e')
    return im


def heater_body():
    """The fan heater's case: cream plastic yellowed from the vents, scuffs, and the flex frayed where it leaves the back."""
    r = random.Random(8094); im = canvas(); px = im.load(); b, yellow = C('#d8d0b8'), C('#bba874')
    for y in range(16):
        for x in range(16): put(px, x, y, lift(mix(b, yellow, max(0, (5 - y) / 10)), 6 - y * .6 + r.randint(-3, 3)))
    d = ImageDraw.Draw(im)
    for x in range(3, 13, 2): d.line((x, 1, x, 3), fill='#8a7f62')
    for _ in range(5): x, y = r.randint(1, 13), r.randint(5, 14); d.line((x, y, x + 2, y), fill='#a89f86')
    d.line((11, 15, 13, 11), fill='#2a2a2a'); d.line((13, 11, 15, 11), fill='#2a2a2a'); d.point((14, 10), fill='#b07a40'); d.point((15, 12), fill='#b07a40')
    d.rectangle((0, 0, 15, 15), outline='#9e957c')
    return im


def porch_glass(on):
    im = plain('#fff1c4' if on else '#8d8a80', '#2a2a2a'); d = ImageDraw.Draw(im)
    if on: d.rectangle((4, 4, 11, 11), fill='#ffffff')
    else: d.rectangle((4, 4, 11, 11), fill='#a7a398')
    return im


def lamp_metal():
    """The porch light's black metal: lit on its top edge, a little rust at the seams."""
    r = random.Random(8095); im = canvas(); px = im.load(); b = C('#2b2b2b')
    for y in range(16):
        for x in range(16): put(px, x, y, lift(b, (14 if y < 2 else 0) + (6 if x < 2 else 0) - (8 if y > 13 else 0) + r.randint(-3, 3)))
    for _ in range(5): put(px, r.choice((0, 15)), r.randint(2, 15), C('#5a3a24'))
    return im


def window(state):
    lit = state > 0
    im = plain('#f0eee6'); d = ImageDraw.Draw(im)
    glass = '#f2c66a' if lit else '#1a2230'
    d.rectangle((1, 1, 14, 14), fill='#d8d4c8'); d.rectangle((2, 2, 13, 7), fill=glass); d.rectangle((2, 9, 13, 13), fill=glass)
    if lit:
        d.rectangle((2, 2, 4, 13), fill='#c98f4a'); d.rectangle((11, 2, 13, 13), fill='#c98f4a')
    else:
        d.line((3, 3, 6, 6), fill='#2c3a4e')
    d.line((1, 8, 14, 8), fill='#bcb7a8')
    return im


def window_open():
    """Number 4's window with the lower sash pushed right up behind the upper one: two frames doubled at the top, a dark gap where
    the lower sash was, the room's light behind it, and an elbow in a knitted sleeve on the sill."""
    im = plain('#f0eee6'); d = ImageDraw.Draw(im)
    d.rectangle((1, 1, 14, 14), fill='#d8d4c8')
    d.rectangle((2, 2, 13, 6), fill='#f2c66a'); d.rectangle((2, 2, 4, 6), fill='#c98f4a'); d.rectangle((11, 2, 13, 6), fill='#c98f4a')
    d.line((1, 4, 14, 4), fill='#e6e2d6'); d.line((1, 7, 14, 7), fill='#bcb7a8'); d.line((1, 6, 14, 6), fill='#e6e2d6')
    d.rectangle((2, 8, 13, 13), fill='#120f0d')
    d.rectangle((4, 8, 11, 10), fill='#6a4a26'); d.rectangle((6, 8, 9, 9), fill='#a8743a')
    d.rectangle((6, 11, 12, 13), fill='#4e4a5e'); d.rectangle((5, 12, 6, 13), fill='#3c3948'); d.line((7, 11, 11, 11), fill='#625d74')
    d.line((1, 14, 14, 14), fill='#b8b2a2')
    return im


def panel(state):
    if state == 1:
        im = plain('#050506'); d = ImageDraw.Draw(im); d.rectangle((0, 0, 15, 15), outline='#3b3e40'); d.rectangle((1, 1, 14, 14), outline='#141516')
        return im
    im = plain('#a7abad', '#5e6264'); d = ImageDraw.Draw(im)
    for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)): d.point((x, y), fill='#6c7072')
    d.rectangle((11, 7, 13, 9), fill='#3c3f41'); d.line((12, 8, 13, 8), fill='#d0d4d6')
    d.line((1, 1, 14, 1), fill='#c4c8ca')
    return im


def round_face(size, tire, rim, hub, seed, tread=True):
    """A wheel seen from its side, clear outside the tire, so a square face reads round."""
    r = random.Random(seed); im = canvas(size, size); px = im.load(); c = (size - 1) / 2; R = size / 2
    for y in range(size):
        for x in range(size):
            dist = math.hypot(x - c, y - c) / R
            if dist > 0.98: continue
            if dist > 0.62:
                col = lift(C(tire), r.randint(-3, 3) + (8 if dist < 0.7 else 0))
                if tread and dist > 0.88 and (round(math.degrees(math.atan2(y - c, x - c))) // 30) % 2: col = lift(col, -10)
            elif dist > 0.30:
                col = lift(C(rim), r.randint(-4, 4) - (18 if dist > 0.55 else 0) + (14 if (y - c) < -1 else 0))
            else:
                col = lift(C(hub), r.randint(-3, 3))
            put(px, x, y, col)
    for a in range(0, 360, 72):
        x, y = round(c + R * .42 * math.cos(math.radians(a))), round(c + R * .42 * math.sin(math.radians(a)))
        put(px, x, y, lift(C(hub), -30))
    return im


def tread(seed, base='#1c1c1e'):
    r = random.Random(seed); im = canvas(); px = im.load(); b = C(base)
    for y in range(16):
        for x in range(16): put(px, x, y, lift(b, (-8 if (x + 2 * (y // 3)) % 6 < 2 else 4) + r.randint(-2, 2)))
    return im


# ------------------------------------------------------------------------------------------------ the street's materials
# 0.4.843: the joints lie at the same place in every look, and a brick that runs on into the next block has one shade in all of them, so that the courses go
# on from block to block. They had been set out anew in each look, with a gradient of soot from the top of every block and rows of short dark bricks in some:
# a wall was made of squares.
def brickwork(seed, look, palette, mortar, tone=0, even=.35, burnt=None):
    """Four courses of brick laid stretcher bond, each brick a shade of its own, lit along its top; `tone` darkens them all alike, `even` brings their shades
    together, and `burnt` is the course in which the look has one that was fired too long."""
    r = random.Random(seed + 40 * (look % 2)); same = random.Random(seed); im = canvas(); px = im.load(); pal = [C(p) for p in palette]; mo = C(mortar)
    middle = tuple(sum(c[k] for c in pal) / len(pal) for k in range(3))
    shade_ = lambda q, k: lift(mix(q.choice(pal), middle, k), q.randint(-4, 4))
    for row in range(4):
        through = shade_(same, .7); cols = [through if row % 2 else shade_(r, even), shade_(r, even)]
        if row == burnt: cols[1] = mix(cols[1], (44, 30, 30), .2)
        for y in range(row * 4, row * 4 + 4):
            for x in range(16):
                b, i = (x + row % 2 * 4) // 8 % 2, (x + row % 2 * 4) % 8
                if y % 4 == 3 or i == 7: c = lift(mo, r.randint(-4, 4))
                else: c = lift(cols[b], r.randint(-3, 3) + (5 if y % 4 == 0 else -5 if y % 4 == 2 else 0))
                put(px, x, y, lift(c, tone))
    return im


RED = ['#8e3b2c', '#9d4532', '#7a3326', '#a8523c', '#84382b']
STOCK = ['#b9a06a', '#a68c58', '#c8b07a', '#9a8250', '#b0915e']
ENGINEERING = ['#3b3f48', '#30343c', '#454852', '#2b2e35']
ARCH = ['#4a3a33', '#3e302b', '#55443a', '#34292a']


# Marks on brick: `#` where the face of one has broken away, `=` and `-` the shadow of its edge, `s` and `t` salt that has come out of a joint.
def spalled(im, at, rows, to):
    return tile_marks.drawn(im, at, rows, {'#': to, '=': -24, '-': -12})


def salted(im, at, rows, to='#ccc8bc', much=.5):
    im = im.copy()
    for j, row in enumerate(rows):
        for i, sign in enumerate(row):
            if sign in 'st': looks.tint(im, at[0] + i, at[1] + j, to, much if sign == 's' else much / 2)
    return im


def brick_red(i):
    im = brickwork(8100, i, RED, '#bdb3a1', tone=-9, burnt=1 if i == 2 else None)
    return spalled(im, (8, 8), (' ====- ', '=#####-', '-####  '), 11) if i == 3 else im


def brick_stock(i):
    im = brickwork(8110, i, STOCK, '#cfc6b0', tone=-15, burnt=3 if i == 2 else None); px = im.load()
    for x, y in tile_marks.strewn(random.Random(8115 + i), 12, 3, lambda x, y: y % 4 != 3 and (x + y // 4 % 2 * 4) % 8 != 7):
        put(px, x, y, mix(px[x, y], (90, 70, 46), .2))   # the flecks a stock brick has
    return spalled(im, (4, 4), (' ===-  ', '-#####-', '  ####-'), 10) if i == 3 else im


def render(i):
    """Painted render over brick, the float's strokes barely showing. In further looks a hairline crack, a place made good in a paler paint, or a flake off."""
    im = grain(8120, '#d9d0bb', 2); px = im.load()
    for n, (x, y) in enumerate(tile_marks.strewn(random.Random(8121), 15, 3)):
        for k in range(2 + n % 2): put(px, (x + k) % 16, y, lift(px[(x + k) % 16, y], -5 if n % 3 else 4))
    if i == 1: im = looks.crack(im, (3, 4), (1, 0), 11, 24, -26)
    if i == 2: im = tile_marks.drawn(im, (3, 5), ('  ----   ', ' +++++-  ', '++++++++-', '+++++++++', ' +++++++ ', '  +++    '), {'+': 7, '-': -7})
    if i == 3: im = tile_marks.drawn(im, (9, 3), (' -- ', '-## ', '-###', ' ##+', '  + '), {'#': C('#c7bca4'), '-': -13, '+': 5})
    return im


PEBBLES = ('#b8b1a3', '#90897b', '#aea798', '#888173', '#a9a292')
def pebbledash(i):
    """Small stones thrown into the wet render, evenly, here a paler one and there a darker. In the last look some have come off."""
    r = random.Random(8130 + i % 3); im = grain(8130 + i % 3, '#a0998a', 3); px = im.load()
    for n, (x, y) in enumerate(tile_marks.strewn(r, 34, 2)):
        put(px, x, y, C(PEBBLES[n % 5]))
        if n % 4 == 0: put(px, (x + 1) % 16, y, lift(C(PEBBLES[n % 5]), -6))
    return tile_marks.drawn(im, (5, 6), ('  ##+  ', ' #####-', '#+####-', ' ####+ ', '  +##  '), {'#': C('#a7a092'), '+': C('#a19a8b'), '-': -12}) if i == 3 else im


def stone_band(i):
    """Dressed sandstone for sills, lintels and the string course: a weathered top, a dark foot, one stone to a block. In the last look a corner is chipped."""
    im = grain(8140, '#c4b89b', 3); px = im.load(); r = random.Random(8141 + i)
    for y in range(16):
        for x in range(16): put(px, x, y, lift(C('#c7bb9e'), -40) if x == 15 else lift(px[x, y], (0, 3, 0)[i] + (9 if y < 2 else -18 if y > 13 else -9 if y == 13 else 0)))
    for x, y in tile_marks.strewn(r, 4, 5, lambda x, y: 2 < y < 12 and x < 15): put(px, x, y, lift(px[x, y], -9))
    return tile_marks.drawn(im, (10, 10), ('   - ', '  -##', ' -###', '-####'), {'#': C('#a79b80'), '-': -16}) if i == 2 else im


# 0.4.843: where the slates and the tiles join, by course: the pixel at which each begins. The last of a course runs on into the next block and has one shade in
# every look. Their widths had been thrown anew for each look, so that at every block's edge a sliver was left standing.
SLATES = ((2, 7, 12), (5, 10, 15), (1, 6, 11), (4, 9, 14))
TILES = ((1, 5, 9, 13), (3, 7, 11, 15), (0, 4, 8, 12), (2, 6, 10, 14), (3, 7, 11, 15))
def courses(seed, look, palette, edge, begins, course, slipped=None, lichen=()):
    """Roof covering in courses: each slate or tile a shade of its own, the edge of the course over it in shadow. `slipped` is the one, by course and place,
    that has slid down a little; `lichen` where a little grows."""
    r = random.Random(seed + 40 * look); same = random.Random(seed); im = canvas(); px = im.load(); pal = [C(p) for p in palette]
    middle = tuple(sum(c[k] for c in pal) / len(pal) for k in range(3))
    shade_ = lambda q: lift(mix(q.choice(pal), middle, .3), q.randint(-3, 3))
    for row, begin in enumerate(begins):
        top = row * course; foot = 15 if row == len(begins) - 1 else top + course - 1
        through = shade_(same)
        for n, x0 in enumerate(begin):
            wide = (begin[n + 1] if n + 1 < len(begin) else begin[0] + 16) - x0; c = through if x0 + wide > 16 else shade_(r)
            for x in range(x0, x0 + wide):
                for y in range(top, foot + 1):
                    if y == foot: col = C(edge)
                    elif x == x0: col = lift(c, -20)
                    else: col = lift(c, r.randint(-3, 3) + (4 if y == top else -1))
                    if (row, n) == slipped: col = C(edge) if y == top else lift(c, 4 if x != x0 else -16)
                    put(px, x % 16, y, col)
    for x, y, c in lichen: put(px, x, y, mix(px[x, y], C(c), .55))
    return im


def slate(i):
    return courses(8150, i, ['#3a3e45', '#434850', '#32353d', '#3e424b', '#484c55'], '#1e2024', SLATES, 4, slipped=(1, 0) if i == 2 else None,
                   lichen=((8, 9, '#6e7a3c'), (9, 9, '#8a8c4a'), (9, 10, '#6e7a3c'), (10, 10, '#a8a888'), (12, 8, '#8a8c4a')) if i == 3 else ())


def roof_tile(i):
    return courses(8160, i, ['#7d3f2c', '#8a4631', '#6e3626', '#93503a', '#74402e'], '#3a1d15', TILES, 3, slipped=(2, 1) if i == 3 else None,
                   lichen=((4, 6, '#8a8c4a'), (5, 6, '#a8a888'), (5, 7, '#6e7a3c'), (6, 7, '#8a8c4a'), (3, 4, '#8a8c4a')) if i == 2 else ())


def tarmac_base(seed):
    """Tarmac: dark, its stones showing evenly, a few paler and a few darker."""
    im = grain(seed, '#2d2d2f', 3); px = im.load()
    for n, (x, y) in enumerate(tile_marks.strewn(random.Random(seed + 1), 24, 2.1)): put(px, x, y, C('#3e3d40') if n % 3 else C('#212123'))
    return im


def tarmac(i):
    """The road. In further looks it has been mended, has cracked, or a car has dripped on it."""
    im = tarmac_base(8170)
    if i == 1: im = tile_marks.drawn(im, (2, 4), ('   --       ', ' -####-  -  ', ' -########- ', '--#######-  ', '   -######- ', '    --##-   ', '      -     '), {'#': -7, '-': -4})
    if i == 2: im = tile_marks.drawn(im, (2, 5), ('        --  ', '  -=-  =    ', ' -   ==     ', '-    =      ', '      =-    '), {'=': C('#1b1b1d'), '-': C('#232325')})
    if i == 3: im = tile_marks.drawn(im, (6, 6), ('  -    ', ' -==-  ', '-=o=== ', ' ===o=-', '  -==- ', '      -'), {'=': C('#1f1d26'), '-': C('#26252a'), 'o': C('#2c2838')})
    return im


# Where the paint of the two lines has worn thin (.) or through (o), by look: a sign a pixel, both lines together.
WORN_LINE = (('', '', '', ''), ('    ..oo.  ', '     .oooo.', '        .', '       ..'), ('  .', '', '   .oo..', '    .oo.     ..'))
def tarmac_line(i):
    """The no-waiting line by the curb: two painted lines along the north edge, worn in places."""
    im = tarmac_base(8180); px = im.load(); r = random.Random(8182 + i); paint = C('#c49e27')
    for k, y in enumerate((1, 2, 4, 5)):
        for x in range(16):
            sign = WORN_LINE[i][k].ljust(16)[x]; c = lift(paint, r.randint(-5, 5) - (10 if k % 2 else 0))
            put(px, x, y, mix(c, px[x, y], {' ': 0, '.': .3, 'o': .62}[sign]))
    return im


def gully():
    im = tarmac_base(8185); px = im.load(); r = random.Random(8186); d = ImageDraw.Draw(im)
    d.rectangle((3, 1, 12, 12), fill='#4a4744', outline='#2e2c2a')
    for x in range(5, 12, 2): d.line((x, 3, x, 10), fill='#0c0c0c')
    for _ in range(8): put(px, r.randint(4, 11), r.randint(2, 11), C('#6a4128'))
    d.line((3, 1, 12, 1), fill='#5e5a55')
    return im


FLAG_TONES = ((-3, 2), (3, -2))
def paving(i):
    """Concrete flags, two by two in the block. In further looks a corner has cracked off one, somebody's gum is trodden in, or one was laid later."""
    r = random.Random(8190); im = canvas(); px = im.load(); b = C('#9b9993')
    for y in range(16):
        for x in range(16):
            tone = -7 if i == 3 and x < 7 and y > 7 else FLAG_TONES[y // 8][x // 8]
            c = lift(C('#6e6c68'), r.randint(-3, 3)) if x % 8 == 7 or y % 8 == 7 else lift(b, tone + r.randint(-3, 3) + (5 if x % 8 == 0 or y % 8 == 0 else 0))
            put(px, x, y, c)
    if i == 1: im = tile_marks.drawn(im, (8, 8), ('   =---', '   =---', '    =--', '    -==', '       '), {'=': -34, '-': -9})
    if i == 2: im = tile_marks.drawn(im, (3, 2), ('-      ', '=      ', '       ', '       ', '       ', '       ', '       ', '      ='), {'=': -34, '-': -16})
    return im


def granite(seed, tones, dark, pale):
    """Curb stone: gray granite, its flecks even and few; the joint to the next stone at the block's edge. `tones` lightens or darkens it by row."""
    im = grain(seed, '#888683', 3); px = im.load()
    for n, (x, y) in enumerate(tile_marks.strewn(random.Random(seed + 1), 24, 2.1)): put(px, x, y, lift(px[x, y], dark if n % 3 else pale))
    for y in range(16):
        for x in range(16): put(px, x, y, lift(C('#4c4a47'), 0 if x % 2 else 4) if x == 15 else lift(px[x, y], tones[y]))
    return im


def kerb_top(i):
    """Granite curb from above: a joint at its end, the road side rounded off. In the last look its edge is chipped."""
    im = granite(8200 + i % 2, (-14,) + (0,) * 12 + (11, -8, -18), -17, 15)
    return tile_marks.drawn(im, (5, 12), ('  -- ', ' -==-', '-====', ' === '), {'=': -26, '-': -12}) if i == 2 else im


def kerb_side(i):
    return granite(8205 + i % 2, (10, 10) + (-8,) * 11 + (-15,) * 3, -15, 13)


def path_tiles(i):
    """The Victorian path's encaustic tiles: a rope border down both sides, a checker of small squares between. In further looks some are worn pale, or three
    have broken out and been filled with cement."""
    r = random.Random(8210); im = canvas(); px = im.load()
    red, cream, black = C('#8a3b2a'), C('#d8cbb0'), C('#2a2522')
    for y in range(16):
        for x in range(16):
            if x in (0, 15): c = black
            elif x in (1, 14): c = red if (y // 2) % 2 else cream
            elif x in (2, 13): c = black
            else: c = red if ((x - 3) // 2 + y // 2) % 2 else cream
            put(px, x, y, lift(c, r.randint(-3, 3)))
    if i == 1: im = salted(im, (4, 3), ('  t t   ', ' ts st  ', 't sss t ', ' tsssst ', '  tss t ', ' t st   ', '   t t  '), '#968c7c', .42)
    if i == 2:
        for tx, ty in ((3, 5), (4, 5), (4, 6)):
            for x, y in ((0, 0), (1, 0), (0, 1), (1, 1)): put(im.load(), 3 + (tx - 1) * 2 + x, ty * 2 + y, lift(C('#8a857c'), r.randint(-3, 3) - 4 * y))
    return im


SETTS = ((2, 7, 13), (4, 10, 15), (1, 6, 12), (3, 9, 14))
def alley_setts(i):
    """Worn granite setts in rows, polished on top, a little moss in the joints. In further looks there is more of it, or one has sunk and holds the wet."""
    r = random.Random(8220 + 40 * (i % 2)); same = random.Random(8220); im = canvas(); px = im.load(); pal = [C('#6e6c68'), C('#7a7772'), C('#64625f'), C('#73706a')]
    for row, begin in enumerate(SETTS):
        through = same.choice(pal)
        for n, x0 in enumerate(begin):
            wide = (begin[n + 1] if n < 2 else begin[0] + 16) - x0; c = lift(through if x0 + wide > 17 else r.choice(pal), 0)
            for x in range(x0, x0 + wide):
                for k in range(4):
                    y = row * 4 + k
                    if k == 3 or x == x0 + wide - 1: col = lift(C('#45502f') if (x * 5 + y * 3) % 7 < 2 else C('#302e2a'), r.randint(-3, 3))
                    else: col = lift(c, r.randint(-3, 3) + (8 if k == 1 and 0 < x - x0 < wide - 2 else 0) - (13 if i == 3 and (row, n) == (2, 1) else 0))
                    put(px, x % 16, y, col)
    if i == 2: im = tile_marks.drawn(im, (3, 6), ('   m    ', 'mMMMMm  ', '   MmMMm', '    m   '), {'m': C('#47522d'), 'M': C('#556434')})
    return im


def arch_brick(i):
    """The railway arch's brick, black with a hundred years of smoke. In further looks a brick has lost its face, or salt has come out of the damp joints."""
    im = brickwork(8230, i, ARCH, '#5a5450', tone=-9, even=.6)
    if i == 2: im = salted(im, (3, 5), (' t  tt    ', 'tsttsst t ', '  t stt t ', '     t    '), much=.24)
    if i == 3: im = spalled(im, (8, 0), ('-====  ', '=#####-', ' -###- '), 9)
    return im


def arch_dark(i):
    r = random.Random(8240 + i); im = canvas(); px = im.load()
    for y in range(16):
        for x in range(16): put(px, x, y, (5 + r.randint(0, 3), 5 + r.randint(0, 2), 7 + r.randint(0, 3)))
    return im


def arch_fade(i):
    """A layer of the dark: see-through, soft and uneven, so layers stacked one behind another thicken into it without an edge."""
    r = random.Random(8245 + i); im = canvas(); px = im.load()
    for y in range(16):
        for x in range(16):
            a = 112 + round(26 * math.sin((x + i * 5) / 2.7) * math.sin((y + i * 3) / 3.1)) + r.randint(-14, 14)
            put(px, x, y, (4, 4, 6), max(60, min(170, a)))
    return im


def shutter(i):
    """The corner shop's roller shutter: galvanized slats, dull. In further looks a slat is dented, or rust has run a little way down from under one."""
    im = canvas(); px = im.load(); r = random.Random(8250); hi, lo, crease = C('#8c9193'), C('#686c6e'), C('#43474a')
    for y in range(16):
        for x in range(16): put(px, x, y, lift((hi, lift(hi, -8), lo, crease)[y % 4], r.randint(-2, 2)))
    if i == 1: im = salted(im, (4, 4), ('  tsstt ', ' tstst  ', '   t s  ', '        ', '     t  '), '#7c4c2e', .62)
    if i == 2: im = tile_marks.drawn(im, (4, 8), ('  ++++   ', ' +--=--+ ', '  -==--  '), {'=': -17, '-': -9, '+': 8})
    return im


# 0.4.843: the leaves are strewn evenly in two layers, those behind in the shade of those in front, and only a few small gaps go right through the bush. Thrown
# down by chance they had left the same wide gaps and the same three upright stems in every block, which stood in rows.
def foliage(seed, pal, dark, gaps, light, twigs=()):
    """A bush, its leaves lit on top, with `gaps` one sees through; every look comes out at the same mean `light`. `twigs`: runs of bare stem among the leaves in
    front, each a start and its steps."""
    r = random.Random(seed); im = canvas(fill=C(dark) + (255,)); px = im.load(); pal = [C(p) for p in pal]
    for many, apart, shift in ((36, 2, -13), (24, 2.1, 5)):
        if shift > 0:
            for x, y, steps in twigs:
                for dx, dy in steps: x += dx; y += dy; px[x % 16, y % 16] = C('#4a2e30') + (255,)
        for n, (x, y) in enumerate(tile_marks.strewn(r, many, apart)):
            leaf = ((0, 0), (1, 0), (0, 1), (1, 1), r.choice(((-1, 0), (0, -1), (2, 1))))
            for dx, dy in leaf:
                if r.random() < .8: px[(x + dx) % 16, (y + dy) % 16] = lift(pal[n % len(pal)], shift + r.randint(-4, 4) + (-7 if dy > 0 else 8)) + (255,)
    for x, y in tile_marks.strewn(r, gaps, 3):
        for dx, dy in ((0, 0), (1, 0), r.choice(((0, 1), (1, 1), (0, -1)))): px[(x + dx) % 16, (y + dy) % 16] = (0, 0, 0, 0)
    seen = [(x, y) for y in range(16) for x in range(16) if px[x, y][3]]; off = light - sum(sum(px[p][:3]) / 3 for p in seen) / len(seen)
    for p in seen: px[p] = lift(px[p], off) + (255,)
    return im


def scrub(i):
    r = random.Random(8264 + i); twigs = []
    for x, y in tile_marks.strewn(r, 3, 6):
        way = r.choice((-1, 1)); twigs.append((x, y, [(way if k % 3 == 2 else 0, 1) for k in range(r.randint(7, 9))]))
    return foliage(8260 + i, ['#38402a', '#4a522e', '#565c35', '#4d4631', '#434630', '#3f4a2c'], '#24261b', 13, 52, twigs)


def privet(i):
    return foliage(8265 + i, ['#345029', '#426132', '#4f6f3a', '#2f4626', '#416031'], '#22361f', 9, 57)


def parapet(i):
    im = brickwork(8270, i, ENGINEERING, '#77746c', tone=-4)
    return spalled(im, (8, 8), (' -===- ', '-#####=', ' ####- '), 9) if i == 2 else im


def ballast(i):
    """The railway on the bridge: ballast, sleepers across and the two rails running north and south."""
    r = random.Random(8275 + i); im = canvas(); px = im.load()
    for y in range(16):
        for x in range(16):
            c = lift(r.choice((C('#6a655c'), C('#7d776c'), C('#57524a'), C('#8a8478'))), r.randint(-5, 5))
            if y % 8 in (1, 2, 3): c = lift(C('#4a3f35'), r.randint(-6, 6) + (6 if y % 8 == 1 else 0))
            if x in (3, 11): c = lift(C('#b4b4b6'), r.randint(-6, 6))
            if x in (4, 12): c = lift(C('#5e4a3a'), r.randint(-6, 6))
            put(px, x, y, c)
    return im


def garden_gate():
    """A painted timber gate: the paint worn to the grain where hands push it."""
    r = random.Random(8280); im = canvas(); px = im.load(); b = C('#2d4a46')
    for y in range(16):
        for x in range(16):
            c = lift(b, r.randint(-4, 4) + (6 if x % 4 == 0 else 0))
            if r.random() < .06: c = C('#8a7458')
            put(px, x, y, c)
    return im


# ------------------------------------------------------------------------------------------------ the houses' fittings
FRAME = C('#ddd8cc')


def door(design, half):
    """A front door and its frame, in two halves: the frame at the edges, the leaf between, its panels raised and shadowed."""
    paint = {'panelled': C('#1f2a44'), 'six_panel': C('#5c1f1f'), 'glazed': C('#24392f'), 'replaced': C('#e6e6e0')}[design]
    r = random.Random(8290 + len(design) * 2 + half); im = canvas(); px = im.load(); d = ImageDraw.Draw(im)
    frame = (226, 226, 220) if design == 'replaced' else FRAME
    for y in range(16):
        for x in range(16):
            if x in (0, 1, 14, 15): c = lift(frame, -12 if x in (1, 14) else 0)
            else: c = lift(paint, r.randint(-3, 3))
            put(px, x, y, c)

    def raised(x0, y0, x1, y1):
        d.rectangle((x0, y0, x1, y1), fill=lift(paint, 6)); d.line((x0, y0, x1, y0), fill=lift(paint, -22)); d.line((x0, y0, x0, y1), fill=lift(paint, -22))
        d.line((x0, y1, x1, y1), fill=lift(paint, 22)); d.line((x1, y0, x1, y1), fill=lift(paint, 18))

    brassy = C('#c4a052'); chrome = C('#c8ccd0')
    if design == 'replaced':
        if half == 0:
            d.line((2, 13, 13, 13), fill=(205, 205, 200)); d.rectangle((2, 14, 13, 15), fill=chrome)
            d.rectangle((5, 1, 10, 2), fill=chrome); d.line((6, 2, 9, 2), fill=(70, 70, 74))
        else:
            d.rectangle((2, 0, 13, 2), fill=(176, 190, 198)); d.line((2, 3, 13, 3), fill=frame)
            d.ellipse((4, 4, 11, 14), fill=(210, 214, 214), outline=(190, 190, 186)); d.ellipse((5, 5, 10, 13), fill=(226, 230, 230))
            d.point((6, 7), fill=(245, 245, 245)); d.line((11, 14, 13, 14), fill=chrome); d.point((12, 15), fill=chrome)
        return im
    if half == 0:
        if design == 'six_panel': raised(3, 4, 6, 13); raised(9, 4, 12, 13)
        else: raised(3, 4, 6, 12); raised(9, 4, 12, 12)
        d.rectangle((5, 1, 10, 2), fill=brassy); d.line((6, 2, 9, 2), fill=(40, 30, 20))
        d.line((2, 15, 13, 15), fill=lift(paint, -18)); d.line((2, 14, 13, 14), fill=lift(paint, -8))
    else:
        d.rectangle((2, 0, 13, 2), fill=(26, 30, 40)); d.line((5, 0, 5, 2), fill=frame); d.line((10, 0, 10, 2), fill=frame)
        d.line((2, 3, 13, 3), fill=frame)
        if design == 'panelled': raised(3, 5, 6, 13); raised(9, 5, 12, 13)
        if design == 'six_panel': raised(3, 5, 6, 7); raised(9, 5, 12, 7); raised(3, 9, 6, 14); raised(9, 9, 12, 14)
        if design == 'glazed':
            d.rectangle((3, 5, 12, 13), fill=(196, 200, 196)); d.rectangle((3, 5, 12, 13), outline=(40, 34, 30))
            glass = [(150, 40, 46), (200, 150, 50), (50, 80, 130), (60, 110, 70)]
            for k, (x, y) in enumerate([(4, 6), (7, 6), (10, 6), (4, 9), (10, 9), (4, 12), (7, 12), (10, 12)]):
                d.rectangle((x, y, x + 1, y), fill=glass[k % 4])
            d.rectangle((6, 8, 9, 10), fill=(214, 218, 212))
        if design == 'glazed': d.point((12, 14), fill=brassy)
        else: d.ellipse((7, 13, 8, 14), fill=brassy)
    return im


DIGITS = {1: ('010', '110', '010', '010', '111'), 2: ('111', '001', '111', '100', '111'), 3: ('111', '001', '011', '001', '111'),
          4: ('101', '101', '111', '001', '001'), 5: ('111', '100', '111', '001', '111'), 6: ('111', '100', '111', '101', '111'),
          7: ('111', '001', '010', '010', '010')}


def number(n):
    """A house number: a glazed ceramic plaque with a rim, the figure in the middle."""
    im = canvas(); d = ImageDraw.Draw(im); px = im.load()
    d.ellipse((4, 3, 11, 12), fill=(236, 234, 226), outline=(70, 82, 110)); d.point((5, 5), fill=(250, 250, 248))
    for y, row in enumerate(DIGITS[n]):
        for x, bit in enumerate(row):
            if bit == '1': put(px, 6 + x, 5 + y, (36, 46, 76))
    return im


CURTAIN = {'sash': C('#7a342c'), 'net': C('#d8d4cc')}


def sash(kind, half, state):
    """A two-over-two sash, its lower (half 0) or upper (half 1) sash: dark with a lamp's reflection and the curtains in shadow (0),
    lit with the curtains open (1), lit through drawn curtains (2). Net curtains: dark nets (0), lit nets (1), a lit blind (2)."""
    r = random.Random(8300 + half * 10 + state + (50 if kind == 'net' else 0)); im = canvas(); px = im.load(); d = ImageDraw.Draw(im)
    white = C('#e8e4d8'); dark, warm = C('#161c28'), C('#ecc472')
    for y in range(16):
        for x in range(16): put(px, x, y, white)
    glass_rows = range(2, 12) if half == 0 else range(2, 14)
    panes = [(2, 6), (9, 13)]
    for y in glass_rows:
        for (x0, x1) in panes:
            for x in range(x0, x1 + 1):
                if state == 0:
                    c = lift(dark, r.randint(-2, 2) + (y - 2) // 3)
                    if x - x0 == (y - 2) // 2 and kind == 'sash': c = mix(c, (110, 80, 44), .5)
                else:
                    c = lift(warm, r.randint(-5, 5) - abs(x - 7.5) * 2)
                if kind == 'sash':
                    if state == 0 and x in (2, 3, 12, 13): c = lift(dark, 10)
                    if state == 1 and x in (2, 3, 12, 13): c = lift(CURTAIN['sash'], (6 if x in (2, 12) else -8) + r.randint(-3, 3))
                    if state == 2: c = lift(mix(CURTAIN['sash'], warm, .45), (8 if x % 3 == 0 else -6) + r.randint(-3, 3))
                else:
                    lace = (x + y) % 2 == 0 or (x * 3 + y) % 5 == 0
                    if state == 0 and lace and (half == 0 or y > 5): c = mix(c, (120, 120, 126), .55)
                    if state == 1 and (half == 0 or y > 5): c = mix(c, (250, 236, 200), .65 if lace else .25)
                    if state == 2: c = lift(C('#e6d6a8'), r.randint(-3, 3) + (6 if y % 4 == 0 else 0))
                put(px, x, y, c)
    if half == 1 and state == 1 and kind == 'sash':
        d.rectangle((6, 4, 9, 5), fill=(250, 226, 150)); d.line((7, 2, 8, 2), fill=(110, 90, 60)); d.line((7, 3, 8, 3), fill=(110, 90, 60))
    if half == 0 and state == 1 and kind == 'sash':
        d.rectangle((4, 9, 11, 11), fill=(120, 74, 48)); d.line((4, 9, 11, 9), fill=(146, 94, 60))
    if kind == 'net' and state == 2 and half == 1:
        d.line((4, 14 - 1, 11, 13), fill=(190, 176, 140)); d.point((11, 13), fill=(140, 120, 90))
    for y in range(16):
        put(px, 0, y, lift(white, -10)); put(px, 15, y, lift(white, -16)); put(px, 7, y, lift(white, -6)); put(px, 8, y, lift(white, -14))
    if half == 0:
        for y in (0, 1): d.line((0, y, 15, y), fill=lift(white, -4 - 6 * y))
        d.line((1, 12, 14, 12), fill=lift(white, -8)); d.line((1, 15, 14, 15), fill=lift(white, -20))
    else:
        for y in (0, 1): d.line((0, y, 15, y), fill=lift(white, -4 - 6 * y))
        d.line((1, 14, 14, 14), fill=lift(white, -4)); d.line((1, 15, 14, 15), fill=lift(white, -14))
    return im


def reveal():
    return grain(8310, '#5a4e46', 5)


def canopy_lead():
    r = random.Random(8320); im = canvas(); px = im.load(); b = C('#787c82')
    for y in range(16):
        for x in range(16):
            c = lift(b, r.randint(-4, 4) + (16 if x % 5 == 0 else 0) - (10 if x % 5 == 1 else 0))
            if r.random() < .05: c = C('#b4b8b6')
            put(px, x, y, c)
    return im


def painted_board(seed, base, shade_rows=(), lines=()):
    r = random.Random(seed); im = canvas(); px = im.load(); b = C(base)
    for y in range(16):
        for x in range(16):
            c = lift(b, r.randint(-3, 3) - (14 if y in shade_rows else 0))
            if y in lines: c = lift(b, -22)
            put(px, x, y, c)
    return im


def post():
    """A turned porch post, painted: lit on its left, shadowed on its right, swelling at two collars."""
    r = random.Random(8325); im = canvas(); px = im.load(); b = C('#e2ddd0')
    for y in range(16):
        for x in range(16):
            c = lift(b, 10 - abs(x - 5) * 3 + r.randint(-2, 2))
            if y in (2, 13): c = lift(c, 10)
            if y in (3, 12): c = lift(c, -18)
            put(px, x, y, c)
    return im


def coping():
    r = random.Random(8330); im = canvas(); px = im.load(); b = C('#a7a196')
    for y in range(16):
        for x in range(16):
            c = lift(b, r.randint(-5, 5) + 16 - abs(y - 7.5) * 3)
            if x == 15: c = C('#5c5852')
            put(px, x, y, c)
    return im


def flaunch():
    return grain(8335, '#827f78', 9)


def chimney_pot():
    r = random.Random(8340); im = canvas(); px = im.load(); b = C('#a45a3c')
    for y in range(16):
        for x in range(16):
            c = lift(b, 12 - abs(x - 6) * 3 + r.randint(-4, 4))
            c = mix(c, (26, 22, 20), max(0, (5 - y) / 6))
            if y in (13, 14): c = lift(c, -14)
            put(px, x, y, c)
    return im


def pot_top():
    im = canvas(); d = ImageDraw.Draw(im)
    d.rectangle((0, 0, 15, 15), fill=(130, 72, 48)); d.ellipse((2, 2, 13, 13), fill=(16, 13, 12)); d.ellipse((4, 4, 11, 11), fill=(6, 5, 5))
    return im


def cowl():
    r = random.Random(8345); im = canvas(); px = im.load(); b = C('#8c8e8c')
    for y in range(16):
        for x in range(16):
            c = lift(b, r.randint(-6, 6) + (8 if y % 4 == 0 else 0))
            if r.random() < .08: c = C('#7a4a2a')
            put(px, x, y, c)
    return im


def downpipe():
    """Cast iron painted over and over: a highlight down the pipe, a socket collar, paint lifting to rust."""
    r = random.Random(8350); im = canvas(); px = im.load(); b = C('#232426')
    for y in range(16):
        for x in range(16):
            c = lift(b, r.randint(-2, 2) + (24 if x in (4, 5) else 0) - (6 if x > 11 else 0))
            if y in (6, 7): c = lift(c, 14)
            if r.random() < .03: c = C('#5a3420')
            put(px, x, y, c)
    return im


def dish(back):
    im = canvas(); d = ImageDraw.Draw(im); px = im.load()
    if back:
        d.ellipse((0, 0, 15, 15), fill=(148, 150, 152)); d.ellipse((6, 6, 9, 9), fill=(110, 112, 114)); return im
    for y in range(16):
        for x in range(16):
            dist = math.hypot(x - 7.5, y - 7.5) / 8
            if dist <= 1: put(px, x, y, lift((214, 216, 216), -dist * 30 + (10 if y < 6 else 0)))
    put(px, 4, 11, (120, 110, 90)); put(px, 5, 12, (120, 110, 90)); put(px, 10, 3, (236, 238, 238))
    return im


def galvanized():
    return grain(8355, '#9a9c9a', 8)


def crate_side():
    """The council's recycling crate: ribbed plastic, scuffed, the three chasing arrows molded in."""
    r = random.Random(8360); im = canvas(); px = im.load(); b = C('#24262a')
    for y in range(16):
        for x in range(16): put(px, x, y, lift(b, r.randint(-3, 3) + (8 if y < 2 else 0) + (5 if x % 4 == 0 else 0)))
    d = ImageDraw.Draw(im); c = (172, 176, 172)
    d.line((6, 10, 8, 6), fill=c); d.line((8, 6, 10, 10), fill=c); d.line((6, 10, 10, 10), fill=c)
    d.point((7, 6), fill=c); d.point((10, 9), fill=c); d.point((5, 10), fill=c)
    for _ in range(4): x, y = r.randint(1, 13), r.randint(3, 14); d.line((x, y, x + 2, y), fill=(60, 62, 66))
    return im


def crate_top():
    im = canvas(); d = ImageDraw.Draw(im); px = im.load(); r = random.Random(8365)
    d.rectangle((0, 0, 15, 15), fill=(30, 32, 36)); d.rectangle((2, 2, 13, 13), fill=(54, 46, 38))
    d.rectangle((2, 2, 8, 7), fill=(206, 202, 190));
    for y in (3, 5): d.line((3, y, 7, y), fill=(140, 138, 130))
    d.rectangle((9, 3, 10, 9), fill=(60, 110, 62)); d.point((9, 3), fill=(120, 170, 120))
    d.rectangle((11, 9, 12, 12), fill=(170, 186, 190)); d.ellipse((3, 9, 6, 12), fill=(176, 176, 182)); d.point((4, 10), fill=(220, 220, 226))
    d.rectangle((7, 10, 9, 12), fill=(150, 40, 40)); d.point((8, 10), fill=(200, 200, 204))
    d.rectangle((9, 0, 15, 1), fill=(44, 46, 50))
    return im


def pot_side():
    r = random.Random(8370); im = canvas(); px = im.load(); b = C('#a8603e')
    for y in range(16):
        for x in range(16):
            c = lift(b, r.randint(-5, 5) + 10 - abs(x - 6) * 2)
            if y < 3: c = lift(c, 10)
            if y == 3: c = lift(c, -24)
            if r.random() < .04: c = C('#d8d2c0')
            put(px, x, y, c)
    return im


def soil():
    r = random.Random(8372); im = canvas(); px = im.load()
    for y in range(16):
        for x in range(16): put(px, x, y, lift(r.choice((C('#3c2a1e'), C('#4a3424'), C('#2c2018'))), r.randint(-4, 4)))
    return im


def plant(stage):
    """What grows in the pot: a geranium (0), a plant left to die (1), nothing but a weed (2)."""
    r = random.Random(8375 + stage); im = canvas(); px = im.load(); d = ImageDraw.Draw(im)
    if stage == 0:
        for _ in range(14):
            x, y = r.randint(2, 13), r.randint(6, 15); d.ellipse((x - 1, y - 1, x + 1, y + 1), fill=lift(C('#3e6a32'), r.randint(-10, 10)))
        for cx, cy in ((5, 4), (10, 3), (8, 7)):
            d.line((cx, cy + 2, cx, 12), fill=(70, 100, 50))
            for dx, dy in ((0, 0), (1, 0), (0, 1), (-1, 0), (0, -1), (1, 1)): put(px, cx + dx, cy + dy, lift(C('#c23a3a'), r.randint(-20, 20)))
    elif stage == 1:
        for x0 in (4, 7, 10, 12):
            walk(px, r, x0, 15, 12, C('#7a5a34'), dx=(-1, 0, 0, 1), dy=(-1,))
        for _ in range(10): put(px, r.randint(2, 13), r.randint(4, 15), r.choice((C('#8c6e3e'), C('#6a5230'), C('#a48850'))))
    else:
        for x0, h in ((7, 5), (9, 4)):
            for y in range(15, 15 - h, -1): put(px, x0, y, C('#5a7a3a'))
        put(px, 6, 11, C('#6e9248')); put(px, 10, 12, C('#6e9248'))
    return im


def column():
    """The street lamp's column: painted steel, a highlight down its round, the paint chipped at knee height."""
    r = random.Random(8380); im = canvas(); px = im.load(); b = C('#3c4640')
    for y in range(16):
        for x in range(16):
            c = lift(b, 14 - abs(x - 5) * 3 + r.randint(-2, 2))
            if r.random() < .025: c = C('#8a8c84')
            put(px, x, y, c)
    return im


def lamp_base():
    im = column(); d = ImageDraw.Draw(im)
    d.rectangle((4, 2, 11, 12), outline=(30, 36, 32)); d.point((10, 7), fill=(150, 150, 140))
    d.rectangle((5, 4, 9, 5), fill=(200, 196, 180)); d.line((6, 4, 8, 4), fill=(60, 60, 60))
    d.line((0, 15, 15, 15), fill=(26, 30, 28)); d.line((0, 14, 15, 14), fill=(70, 80, 74))
    return im


def sodium_housing():
    r = random.Random(8385); im = canvas(); px = im.load(); b = C('#62666a')
    for y in range(16):
        for x in range(16): put(px, x, y, lift(b, r.randint(-4, 4) + (12 if y < 3 else 0) - (14 if y > 12 else 0) + (6 if x % 8 == 0 else 0)))
    return im


def sodium_glow():
    """Low-pressure sodium: one color of light, brightest along the tube."""
    r = random.Random(8387); im = canvas(); px = im.load()
    for y in range(16):
        for x in range(16):
            t = max(0, 1 - abs(y - 7.5) / 8); put(px, x, y, mix((214, 118, 20), (255, 206, 96), t * t + r.random() * .06))
    return im


def bulkhead():
    """The alley's bulkhead: a cast body, an oval of ribbed glass lit from inside, the cage's bars across it."""
    im = canvas(); d = ImageDraw.Draw(im); px = im.load()
    d.rectangle((0, 0, 15, 15), fill=(58, 60, 62)); d.ellipse((2, 3, 13, 12), fill=(250, 214, 150))
    for y in range(3, 13):
        for x in range(2, 14):
            if px[x, y][0] > 200 and x % 3 == 0: put(px, x, y, (236, 190, 120))
    for x in (5, 10): d.line((x, 2, x, 13), fill=(34, 34, 36))
    d.line((2, 7, 13, 7), fill=(34, 34, 36)); d.ellipse((2, 3, 13, 12), outline=(34, 34, 36))
    return im


def bulkhead_body():
    return grain(8390, '#3c3e40', 4)


def council_notice():
    """The council's notice, laminated and cable-tied round the column: a crest, a heading, the lines under it, the times boxed, the
    plastic's shine across it. No word on it can be read at this size, and none needs to be."""
    im = canvas(); d = ImageDraw.Draw(im); px = im.load()
    d.rectangle((4, 2, 11, 13), fill=(236, 236, 230)); d.rectangle((4, 2, 11, 13), outline=(196, 200, 200))
    d.rectangle((5, 3, 6, 4), fill=(52, 72, 112)); d.line((7, 3, 10, 3), fill=(36, 36, 40)); d.line((7, 4, 9, 4), fill=(36, 36, 40))
    for y, w in ((6, 5), (7, 4), (8, 5), (10, 3)): d.line((5, y, 5 + w, y), fill=(120, 120, 126))
    d.rectangle((5, 11, 10, 12), outline=(36, 36, 40)); d.point((7, 11), fill=(36, 36, 40))
    for k in range(4): put(px, 9 - k, 5 + k, (252, 252, 250))
    return im


def cable_tie():
    return grain(8395, '#1e1f22', 3)


def alley_notice():
    """The account, taped flat to the brick: a sheet gone soft in the damp, the writing on it in pen, tape at the corners."""
    r = random.Random(8398); im = canvas(); d = ImageDraw.Draw(im); px = im.load()
    for y in range(1, 14):
        for x in range(3, 13): put(px, x, y, lift(C('#e2ddcf'), r.randint(-4, 3) - (6 if y > 10 else 0)))
    for y in range(3, 12, 2):
        x = 4
        while x < 12 - r.randint(0, 3):
            if r.random() < .8: put(px, x, y + (1 if r.random() < .2 else 0), (58, 62, 92))
            x += 1
    for (x, y) in ((3, 1), (11, 1), (3, 12), (11, 12)):
        for dx in range(2):
            for dy in range(2): put(px, x + dx, y + dy, (214, 196, 146), 190)
    return im


# ------------------------------------------------------------------------------------------------ the refuse truck
WHITE, GREEN = C('#e4e4dc'), C('#2f5c40')


def cab_side():
    """The cab's side, its front to the left: the door with its window, the mirror on its arm, the step and grab rail, a blank panel
    where the council's crest goes, the front wheel's arch, grime low down."""
    r = random.Random(8400); im = canvas(32, 32); px = im.load(); d = ImageDraw.Draw(im)
    for y in range(32):
        for x in range(32): put(px, x, y, lift(WHITE, r.randint(-3, 3) - max(0, y - 22) * 2 - (6 if x < 2 else 0)))
    d.polygon([(2, 16), (5, 6), (11, 6), (11, 16)], fill=(26, 32, 42)); d.line((5, 6, 3, 15), fill=(70, 84, 100))
    d.rectangle((12, 5, 27, 27), outline=(150, 150, 146)); d.rectangle((13, 6, 26, 15), fill=(24, 30, 40)); d.line((14, 14, 19, 7), fill=(60, 72, 90))
    d.rectangle((24, 17, 25, 18), fill=(70, 72, 74))
    d.rectangle((15, 19, 23, 24), fill=(240, 240, 234), outline=(176, 176, 170))
    d.rectangle((0, 7, 1, 13), fill=(30, 30, 32)); d.line((1, 9, 3, 9), fill=(30, 30, 32))
    d.line((29, 9, 29, 24), fill=(196, 200, 204)); d.point((29, 8), fill=(120, 120, 120)); d.point((29, 25), fill=(120, 120, 120))
    d.rectangle((14, 28, 26, 30), fill=(46, 46, 48)); d.line((15, 29, 25, 29), fill=(90, 90, 92))
    d.pieslice((0, 22, 12, 40), 180, 360, fill=(14, 14, 16))
    for _ in range(30):
        x, y = r.randint(0, 31), r.randint(24, 31)
        if px[x, y][0] > 100: put(px, x, y, mix(px[x, y], (80, 70, 56), .5))
    return im


def cab_front():
    """The cab's front: the windscreen and its wipers, the grille, two headlamps, the bumper and a blank plate."""
    r = random.Random(8402); im = canvas(32, 32); px = im.load(); d = ImageDraw.Draw(im)
    for y in range(32):
        for x in range(32): put(px, x, y, lift(WHITE, r.randint(-3, 3) - max(0, y - 20) * 2))
    d.rectangle((2, 3, 29, 15), fill=(22, 28, 38)); d.line((3, 4, 10, 14), fill=(52, 64, 82)); d.line((16, 4, 22, 14), fill=(40, 50, 66))
    d.line((6, 15, 13, 11), fill=(30, 30, 30)); d.line((18, 15, 25, 11), fill=(30, 30, 30))
    d.rectangle((9, 18, 22, 25), fill=(36, 38, 40))
    for y in range(19, 25, 2): d.line((10, y, 21, y), fill=(84, 88, 92))
    for x0 in (2, 24):
        d.rectangle((x0, 18, x0 + 5, 22), fill=(60, 62, 64)); d.rectangle((x0 + 1, 19, x0 + 4, 21), fill=(242, 236, 206))
        d.rectangle((x0 + 1, 23, x0 + 4, 23), fill=(232, 150, 40))
    d.rectangle((0, 27, 31, 31), fill=(52, 54, 56)); d.line((0, 27, 31, 27), fill=(84, 86, 88))
    d.rectangle((12, 28, 19, 30), fill=(236, 232, 214))
    for x in (12, 14, 16, 18): put(px, x, 0, (230, 140, 40))
    return im


def cab_roof():
    im = grain(8404, WHITE, 3); d = ImageDraw.Draw(im); d.rectangle((5, 4, 10, 9), fill=(196, 196, 190), outline=(160, 160, 156)); return im


def body_side():
    """The body's side, 32 by 16 along its length: ribbed panels, rivet lines top and bottom, a reflective band of chevrons, grime
    thrown up over the rear wheels."""
    r = random.Random(8406); im = canvas(32, 16); px = im.load()
    for y in range(16):
        for x in range(32):
            c = lift(GREEN, r.randint(-3, 3) + (10 if x % 4 == 0 else 0) - (8 if x % 4 == 1 else 0))
            if x in (0, 16): c = lift(GREEN, -26)
            if y in (1, 13) and x % 2 == 0: c = lift(GREEN, 30)
            if y in (0, 15): c = lift(GREEN, -18)
            if y in (10, 11):
                c = (226, 196, 60) if ((x + (y - 10)) // 2) % 2 else (196, 46, 40)
                c = lift(c, r.randint(-8, 4))
            put(px, x, y, c)
    for _ in range(40):
        x, y = r.randint(12, 28), r.randint(8, 15)
        put(px, x, y, mix(px[x, y], (52, 44, 34), .55))
    for x in range(13, 28, 3):
        for y in range(15, 15 - r.randint(2, 6), -1): put(px, x, y, mix(px[x, y], (40, 34, 28), .5))
    return im


def body_top():
    im = canvas(); px = im.load(); r = random.Random(8408)
    for y in range(16):
        for x in range(16): put(px, x, y, lift(GREEN, r.randint(-4, 4) + (8 if y % 4 == 0 else 0)))
    for _ in range(10): put(px, r.randint(0, 15), r.randint(0, 15), (78, 74, 60))
    return im


def body_end():
    im = canvas(); px = im.load(); r = random.Random(8409)
    for y in range(16):
        for x in range(16): put(px, x, y, lift(GREEN, r.randint(-3, 3) - (20 if x in (0, 15) or y in (0, 15) else 0)))
    for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)): put(px, x, y, lift(GREEN, 30))
    return im


def hazard(x, y):
    return (230, 186, 36) if ((x + y) // 3) % 2 else (28, 28, 30)


def hopper_rear():
    """The hopper's mouth from behind: the packer blade hanging in the dark, the bin lift's arms and comb below, the tailgate's edge
    striped, the rear lamps."""
    r = random.Random(8410); im = canvas(32, 32); px = im.load(); d = ImageDraw.Draw(im); steel = C('#6e7274')
    for y in range(32):
        for x in range(32):
            c = lift(steel, r.randint(-4, 4))
            if x < 3 or x > 28 or y < 3: c = hazard(x, y)
            put(px, x, y, c)
    d.rectangle((5, 6, 26, 21), fill=(12, 12, 14)); d.polygon([(5, 6), (26, 6), (26, 11), (5, 14)], fill=(96, 100, 102))
    d.line((5, 14, 26, 11), fill=(150, 154, 156)); d.line((7, 7, 24, 7), fill=(120, 124, 126))
    for x0 in (7, 21):
        d.rectangle((x0, 20, x0 + 3, 31), fill=(150, 152, 154)); d.line((x0, 20, x0, 31), fill=(190, 192, 194))
    d.rectangle((6, 24, 25, 26), fill=(120, 122, 124)); d.line((6, 24, 25, 24), fill=(170, 172, 174))
    for x in range(7, 25, 3): put(px, x, 23, (120, 122, 124))
    d.rectangle((3, 26, 5, 30), fill=(190, 34, 30)); d.rectangle((26, 26, 28, 30), fill=(190, 34, 30))
    d.rectangle((3, 23, 5, 25), fill=(232, 150, 40)); d.rectangle((26, 23, 28, 25), fill=(232, 150, 40))
    for _ in range(25):
        x, y = r.randint(5, 26), r.randint(19, 31); put(px, x, y, mix(px[x, y], (60, 50, 36), .45))
    return im


def hopper_side():
    """The hopper's side: steel, the packer's ram slanting up it, hazard stripes at the tailgate's edge."""
    r = random.Random(8412); im = canvas(); px = im.load(); d = ImageDraw.Draw(im); steel = C('#6e7274')
    for y in range(16):
        for x in range(16): put(px, x, y, lift(steel, r.randint(-4, 4) - (12 if y > 12 else 0)))
    d.line((2, 13, 11, 3), fill=(200, 204, 206), width=2); d.line((3, 14, 12, 4), fill=(110, 112, 114))
    for y in range(16):
        for x in (14, 15): put(px, x, y, hazard(x, y))
    return im


def chassis():
    r = random.Random(8414); im = canvas(); px = im.load()
    for y in range(16):
        for x in range(16):
            c = lift(C('#222426'), r.randint(-3, 3))
            if (x % 5, y % 6) == (2, 3): c = C('#5a5c5e')
            if r.random() < .04: c = C('#5a3420')
            put(px, x, y, c)
    return im


def lift_steel():
    r = random.Random(8416); im = canvas(); px = im.load(); d = ImageDraw.Draw(im)
    for y in range(16):
        for x in range(16): put(px, x, y, lift(C('#8c8e90'), r.randint(-5, 5) + (14 if y < 3 else 0)))
    for x in range(1, 16, 3): d.rectangle((x, 0, x + 1, 2), fill=(176, 178, 180))
    for _ in range(6): put(px, r.randint(0, 15), r.randint(4, 15), (40, 36, 30))
    return im


def beacon():
    im = canvas(); px = im.load()
    for y in range(16):
        for x in range(16): put(px, x, y, mix((214, 118, 10), (255, 196, 70), .5 + .5 * math.sin(x / 1.3)))
    return im


def panel_body():
    """The body's ribs where a panel sits, to match the body's side."""
    r = random.Random(8418); im = canvas(); px = im.load()
    for y in range(16):
        for x in range(16):
            c = lift(GREEN, r.randint(-3, 3) + (10 if x % 4 == 0 else 0) - (8 if x % 4 == 1 else 0))
            if y in (1, 14) and x % 2 == 0: c = lift(GREEN, 30)
            put(px, x, y, c)
    return im


# ------------------------------------------------------------------------------------------------ the keepsakes
def outline(im, color):
    """A dark edge round what is drawn, as an item's picture has."""
    px = im.load(); w, h = im.size; edge = []
    for y in range(h):
        for x in range(w):
            if px[x, y][3]: continue
            if any(0 <= x + dx < w and 0 <= y + dy < h and px[x + dx, y + dy][3] and px[x + dx, y + dy][:3] != color
                   for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))): edge.append((x, y))
    for x, y in edge: put(px, x, y, color)
    return im


def slipper():
    """A worn felt house slipper from the side, its heel trodden flat."""
    im = canvas(); d = ImageDraw.Draw(im); px = im.load(); r = random.Random(8500)
    d.polygon([(2, 11), (3, 9), (7, 8), (10, 6), (13, 7), (14, 9), (14, 11)], fill=(124, 92, 76))
    for y in range(6, 12):
        for x in range(2, 15):
            if px[x, y][3] and (x + y) % 4 == 0: put(px, x, y, (110, 80, 66))
    d.line((7, 8, 13, 8), fill=(168, 140, 116)); d.line((3, 10, 6, 10), fill=(96, 70, 58))
    d.rectangle((2, 12, 14, 12), fill=(66, 52, 44)); d.line((1, 13, 14, 13), fill=(44, 34, 30))
    for x in range(8, 13, 2): put(px, x, 9, (196, 176, 150))
    return outline(im, (30, 22, 18))


def lead():
    """A coiled leather dog lead: three loops, a clip at one end, the hand loop at the other worn pale."""
    im = canvas(); d = ImageDraw.Draw(im)
    for box in ((2, 4, 12, 13), (3, 5, 13, 12), (4, 3, 11, 11)): d.ellipse(box, outline=(122, 72, 38))
    d.arc((3, 5, 13, 12), 200, 330, fill=(156, 100, 56))
    d.ellipse((10, 1, 14, 5), outline=(176, 140, 104)); d.point((12, 1), fill=(204, 176, 140))
    d.rectangle((1, 11, 3, 14), fill=(176, 180, 184)); d.point((2, 12), fill=(230, 232, 236)); d.point((1, 14), fill=(110, 112, 116))
    return outline(im, (44, 26, 14))


def mug():
    """A ceramic mug with a chip out of its rim and a tea stain inside it."""
    im = canvas(); d = ImageDraw.Draw(im); px = im.load()
    d.rectangle((3, 5, 11, 14), fill=(226, 220, 204)); d.line((3, 5, 3, 14), fill=(244, 240, 228)); d.line((11, 5, 11, 14), fill=(190, 184, 168))
    d.line((4, 14, 10, 14), fill=(180, 174, 158)); d.line((3, 9, 11, 9), fill=(68, 96, 140)); d.line((3, 10, 11, 10), fill=(68, 96, 140))
    d.ellipse((3, 3, 11, 6), fill=(226, 220, 204)); d.ellipse((4, 4, 10, 6), fill=(150, 104, 62)); d.line((5, 5, 9, 5), fill=(120, 80, 46))
    d.arc((10, 6, 14, 12), 270, 90, fill=(214, 208, 192)); d.arc((11, 7, 13, 11), 270, 90, fill=(186, 180, 164))
    put(px, 8, 3, (0, 0, 0), 0); put(px, 9, 3, (0, 0, 0), 0); put(px, 8, 4, (140, 132, 116))
    return outline(im, (60, 52, 44))


def mitten():
    """A child's knitted mitten on its length of string."""
    im = canvas(); d = ImageDraw.Draw(im); px = im.load()
    d.rounded_rectangle((4, 5, 11, 13), 3, fill=(170, 56, 64)); d.ellipse((2, 7, 5, 10), fill=(170, 56, 64))
    for y in range(5, 14):
        for x in range(2, 12):
            if px[x, y][3] and (x + (y % 2)) % 2: put(px, x, y, (150, 46, 54))
    d.rectangle((4, 13, 11, 15), fill=(222, 216, 204))
    for x in range(4, 12, 2): put(px, x, 14, (190, 184, 172))
    d.line((8, 5, 9, 2), fill=(200, 196, 184)); d.line((9, 2, 13, 1), fill=(200, 196, 184))
    return outline(im, (70, 22, 28))


def collar():
    """A cat's collar: a thin band in a loop, a bell and a name disc hanging from it."""
    im = canvas(); d = ImageDraw.Draw(im)
    d.ellipse((2, 3, 13, 11), outline=(60, 92, 150)); d.ellipse((3, 4, 12, 10), outline=(46, 72, 120))
    d.rectangle((11, 6, 13, 7), fill=(190, 192, 196))
    d.ellipse((5, 10, 8, 13), fill=(214, 172, 60)); d.point((6, 11), fill=(250, 226, 140)); d.point((6, 13), fill=(110, 80, 30))
    d.ellipse((9, 10, 12, 13), fill=(196, 200, 204)); d.point((10, 11), fill=(240, 242, 246))
    return outline(im, (30, 34, 50))


KEEPSAKES = {'collection_slipper': slipper, 'collection_lead': lead, 'collection_mug': mug, 'collection_mitten': mitten, 'collection_collar': collar}


# ------------------------------------------------------------------------------------------------ what is drawn
MATERIALS = {'brick_red': (brick_red, 4), 'brick_stock': (brick_stock, 4), 'render': (render, 4), 'pebbledash': (pebbledash, 4),
             'stone_band': (stone_band, 3), 'slate': (slate, 4), 'roof_tile': (roof_tile, 4), 'tarmac': (tarmac, 4),
             'tarmac_line': (tarmac_line, 3), 'paving': (paving, 4), 'path_tiles': (path_tiles, 3), 'alley_setts': (alley_setts, 4),
             'arch_brick': (arch_brick, 4), 'arch_dark': (arch_dark, 2), 'arch_fade': (arch_fade, 3), 'shutter': (shutter, 3),
             'scrub': (scrub, 4), 'privet': (privet, 3), 'parapet': (parapet, 3), 'ballast': (ballast, 3)}
RENDER_TYPE = {'arch_fade': 'minecraft:translucent', 'scrub': 'minecraft:cutout', 'privet': 'minecraft:cutout'}
ROOFS = ('slate', 'roof_tile')
# 0.4.843: how often each look is laid; what is not named here has looks of equal weight. They had all been laid alike, so that the same crack, patch or bar of
# rust stood in every third or fourth square.
WEIGHTS = {'brick_red': [12, 12, 2, 1], 'brick_stock': [12, 12, 2, 1], 'render': [36, 1, 1, 1], 'pebbledash': [8, 8, 8, 1], 'stone_band': [6, 6, 1],
           'slate': [12, 12, 1, 1], 'roof_tile': [12, 12, 1, 1], 'tarmac': [36, 1, 1, 1], 'tarmac_line': [6, 2, 2], 'paving': [28, 1, 1, 2],
           'path_tiles': [12, 2, 1], 'alley_setts': [8, 8, 2, 1], 'arch_brick': [10, 10, 1, 1], 'shutter': [16, 1, 1], 'parapet': [8, 8, 1], 'kerb': [6, 6, 1]}


def dealt(name, path, n):
    """A material's looks, each with how often it is laid."""
    often = WEIGHTS.get(name, [1] * n); assert len(often) == n, name
    return [{'model': NS + 'block/night_collection/' + path.format(i), **({'weight': w} if w != 1 else {})} for i, w in enumerate(often)]


def new_textures():
    """The art pass's own pictures, by path under textures/."""
    out = {}
    for name, (fn, n) in MATERIALS.items():
        for i in range(n): out[T + f'{name}_{i}.png'] = fn(i)
    for i in range(3): out[T + f'kerb_top_{i}.png'] = kerb_top(i); out[T + f'kerb_side_{i}.png'] = kerb_side(i)
    out[T + 'gully.png'] = gully(); out[T + 'garden_gate.png'] = garden_gate()
    for design in ('panelled', 'six_panel', 'glazed', 'replaced'):
        for half in (0, 1): out[T + f'door_{design}_{half}.png'] = door(design, half)
    for n in range(1, 8): out[T + f'number_{n}.png'] = number(n)
    for kind in ('sash', 'net'):
        for half, name in ((0, 'lower'), (1, 'upper')):
            for state in range(3): out[T + f'{kind}_{name}_{state}.png'] = sash(kind, half, state)
    out.update({T + k + '.png': v for k, v in {
        'reveal': reveal(), 'canopy_lead': canopy_lead(), 'canopy_fascia': painted_board(8322, '#e2ddd0', shade_rows=(14, 15)),
        'canopy_soffit': painted_board(8323, '#c8c2b4', lines=(3, 7, 11, 15)), 'canopy_bracket': painted_board(8324, '#d8d2c4', shade_rows=(0, 15)),
        'porch_post': post(), 'coping': coping(), 'flaunch': flaunch(), 'chimney_pot': chimney_pot(), 'pot_top': pot_top(), 'cowl': cowl(),
        'downpipe': downpipe(), 'dish': dish(False), 'dish_back': dish(True), 'galvanized': galvanized(), 'crate_side': crate_side(),
        'crate_top': crate_top(), 'pot_side': pot_side(), 'soil': soil(), 'plant_0': plant(0), 'plant_1': plant(1), 'plant_2': plant(2),
        'lamp_column': column(), 'lamp_base': lamp_base(), 'sodium_housing': sodium_housing(), 'sodium_head': sodium_glow(),
        'bulkhead': bulkhead(), 'bulkhead_body': bulkhead_body(), 'council_notice': council_notice(), 'cable_tie': cable_tie(),
        'alley_notice': alley_notice(),
        'truck_cab_side': cab_side(), 'truck_cab_front': cab_front(), 'truck_cab_roof': cab_roof(), 'truck_body_side': body_side(),
        'truck_body_top': body_top(), 'truck_body_end': body_end(), 'truck_hopper_rear': hopper_rear(), 'truck_hopper_side': hopper_side(),
        'truck_wheel': round_face(16, '#1c1c1e', '#8e9092', '#4a4c4e', 8420), 'truck_tread': tread(8421), 'truck_chassis': chassis(),
        'truck_lift': lift_steel(), 'truck_beacon': beacon(), 'panel_body': panel_body(), 'bin_tread': tread(8422, '#141414'),
    }.items()})
    for name, fn in KEEPSAKES.items(): out[f'item/{name}.png'] = fn()
    return out


REDRAWN = ('wheel', 'heater', 'microwave', 'shell', 'lamp_metal', 'brass', 'window_open')


def textures():
    out = {T + 'bin_side.png': bin_side(), T + 'bin_front.png': bin_front(), T + 'bin_lid.png': bin_lid(),
           T + 'wheel.png': round_face(16, '#141414', '#5a5c5e', '#2a2a2c', 8090, tread=False),
           T + 'bag.png': bag(), T + 'microwave_front.png': microwave_front(), T + 'microwave.png': microwave_body(),
           T + 'carpet_side.png': carpet_side(), T + 'carpet_end.png': carpet_end(), T + 'shade.png': shade(), T + 'brass.png': brass(),
           T + 'fabric.png': fabric(), T + 'shell.png': shell(), T + 'cardboard.png': cardboard(), T + 'plates_top.png': plates_top(),
           T + 'grille.png': grille(), T + 'heater.png': heater_body(), T + 'porch_off.png': porch_glass(False), T + 'porch_on.png': porch_glass(True),
           T + 'lamp_metal.png': lamp_metal(), T + 'window_dark.png': window(0), T + 'window_lit.png': window(1), T + 'window_open.png': window_open(),
           T + 'panel_shut.png': panel(0), T + 'panel_open.png': panel(1)}
    out.update(new_textures())
    return out


# ------------------------------------------------------------------------------------------------ models
def el(a, b, faces, rot=None):
    """A piece from a to b; each face names its texture, or (texture, uv), or (texture, uv, extra face keys)."""
    fs = {}
    for f, t in faces.items():
        if isinstance(t, tuple):
            face = {'texture': '#' + t[0], 'uv': list(t[1])}
            if len(t) > 2: face.update(t[2])
        else:
            face = {'texture': '#' + t, 'uv': [0, 0, 16, 16]}
        fs[f] = face
    e = {'from': list(a), 'to': list(b), 'faces': fs}
    if rot: e['rotation'] = rot
    return e


SIDES = ('north', 'south', 'east', 'west')
ALL = SIDES + ('up', 'down')
GLOW = {'neoforge_data': {'block_light': 15, 'sky_light': 15}}


def tex(**kw):
    t = {k: (v if ':' in v else NS + v) for k, v in kw.items()}
    t.setdefault('particle', next(iter(t.values())))
    return t


def model(textures_, elements, render_type='minecraft:cutout'):
    return {'parent': 'minecraft:block/block', 'render_type': render_type, 'textures': textures_, 'elements': elements}


def every(t):
    return {s: t for s in ALL}


def new_models():
    out = {}; M = 'models/block/night_collection/'
    # The street's materials, a model for each variant.
    for name, (fn, n) in MATERIALS.items():
        for i in range(n):
            m = {'parent': 'minecraft:block/cube_all', 'textures': {'all': NS + T + f'{name}_{i}'}}
            if name in RENDER_TYPE: m['render_type'] = RENDER_TYPE[name]
            out[M + f'{name}_{i}.json'] = m
    for i in range(3):
        out[M + f'kerb_{i}.json'] = {'parent': 'minecraft:block/cube_bottom_top', 'textures': {
            'top': NS + T + f'kerb_top_{i}', 'bottom': NS + T + f'kerb_side_{i}', 'side': NS + T + f'kerb_side_{i}'}}
    out[M + 'gully_0.json'] = {'parent': 'minecraft:block/cube_bottom_top', 'textures': {
        'top': NS + T + 'gully', 'bottom': NS + T + 'tarmac_0', 'side': NS + T + 'tarmac_0'}}
    for roof in ROOFS:
        for i in range(MATERIALS[roof][1]):
            t = {k: NS + T + f'{roof}_{i}' for k in ('bottom', 'top', 'side')}
            for suffix, parent in (('', 'stairs'), ('_inner', 'inner_stairs'), ('_outer', 'outer_stairs')):
                out[M + f'{roof}_stairs{suffix}_{i}.json'] = {'parent': 'minecraft:block/' + parent, 'textures': t}
            out[M + f'{roof}_slab_{i}.json'] = {'parent': 'minecraft:block/slab', 'textures': t}
            out[M + f'{roof}_slab_top_{i}.json'] = {'parent': 'minecraft:block/slab_top', 'textures': t}
    for suffix in ('', '_open', '_wall', '_wall_open'):
        out[M + f'garden_gate{suffix}.json'] = {'parent': 'minecraft:block/template_fence_gate' + suffix, 'textures': {'texture': NS + T + 'garden_gate'}}

    # The houses' fittings, drawn facing north; a fitting on a wall has the wall to its south.
    for design in ('panelled', 'six_panel', 'glazed', 'replaced'):
        for half in (0, 1):
            leaf = f'door_{design}_{half}'
            parts = [el((0, 0, 0), (2, 16, 16), {'north': ('door', (0, 0, 2, 16)), 'east': 'reveal', 'west': 'reveal', 'up': 'reveal', 'down': 'reveal'}),
                     el((14, 0, 0), (16, 16, 16), {'north': ('door', (14, 0, 16, 16)), 'east': 'reveal', 'west': 'reveal', 'up': 'reveal', 'down': 'reveal'}),
                     el((2, 0, 3), (14, 16, 16), {'north': ('door', (2, 0, 14, 16)), 'up': 'reveal', 'down': 'reveal'})]
            if half == 0:
                parts.append(el((1, 0, -1.5), (15, 1, 3), {'north': ('band', (1, 14, 15, 16)), 'up': ('band', (1, 0, 15, 4)),
                                                           'east': ('band', (0, 14, 4, 16)), 'west': ('band', (0, 14, 4, 16))}))
            else:
                parts.append(el((2, 14, 0), (14, 16, 3), {'north': ('reveal', (2, 0, 14, 2)), 'down': ('door', (2, 0, 14, 3)), 'east': 'reveal', 'west': 'reveal'}))
            out[M + f'door_{design}_{half}.json'] = model(tex(door=T + leaf, reveal=T + 'reveal', band=T + 'stone_band_0'), parts)
    for n in range(1, 8):
        out[M + f'number_{n}_0.json'] = model(tex(plaque=T + f'number_{n}'), [
            el((4, 3, 15.5), (12, 13, 16), {'north': ('plaque', (4, 3, 12, 13)), 'east': ('plaque', (7, 3, 7.5, 13)),
                                             'west': ('plaque', (8, 3, 8.5, 13)), 'up': ('plaque', (5, 7, 11, 7.5)), 'down': ('plaque', (5, 8, 11, 8.5))})])
    for kind in ('sash', 'net'):
        for half, name in ((0, 'lower'), (1, 'upper')):
            for state in range(3):
                parts = [el((0, 0, 2), (16, 16, 16), {'north': 'glass', 'south': 'reveal', 'east': 'reveal', 'west': 'reveal', 'up': 'reveal', 'down': 'reveal'})]
                if half == 0:
                    parts.append(el((-1, 0, -1.5), (17, 1.5, 2), {'north': ('band', (0, 0, 16, 1.5)), 'up': ('band', (0, 2, 16, 5.5)),
                                                                   'down': ('band', (0, 2, 16, 5.5)), 'east': ('band', (0, 0, 3.5, 1.5)), 'west': ('band', (0, 0, 3.5, 1.5))}))
                else:
                    parts.append(el((-1, 14.5, -0.5), (17, 16, 2), {'north': ('band', (0, 2, 16, 3.5)), 'up': ('band', (0, 5, 16, 7.5)),
                                                                     'down': ('band', (0, 5, 16, 7.5)), 'east': ('band', (0, 2, 2.5, 3.5)), 'west': ('band', (0, 2, 2.5, 3.5))}))
                out[M + f'{kind}_{name}_{state}.json'] = model(tex(glass=T + f'{kind}_{name}_{state}', reveal=T + 'reveal', band=T + 'stone_band_1'), parts)
    out[M + 'canopy_0.json'] = model(tex(lead=T + 'canopy_lead', fascia=T + 'canopy_fascia', soffit=T + 'canopy_soffit', bracket=T + 'canopy_bracket'), [
        el((0, 13, 3), (16, 15, 16), {'up': 'lead', 'north': ('fascia', (0, 12, 16, 14)), 'down': 'soffit', 'east': ('fascia', (3, 12, 16, 14)),
                                      'west': ('fascia', (0, 12, 13, 14))}),
        el((1, 8, 12), (2.5, 13, 16), every('bracket')), el((13.5, 8, 12), (15, 13, 16), every('bracket')),
        el((1, 11, 8), (2.5, 13, 12), every('bracket')), el((13.5, 11, 8), (15, 13, 12), every('bracket'))])
    out[M + 'porch_post_0.json'] = model(tex(post=T + 'porch_post'), [
        el((6, 0, 6), (10, 16, 10), {s: 'post' for s in SIDES}), el((5.5, 14.5, 5.5), (10.5, 16, 10.5), every('post')),
        el((5.5, 0, 5.5), (10.5, 1.5, 10.5), every('post'))])
    for stage, wall in enumerate(('brick_red_0', 'brick_stock_1', 'render_0')):
        out[M + f'garden_wall_{stage}.json'] = model(tex(wall=T + wall, coping=T + 'coping'), [
            el((0, 0, 4), (16, 10, 12), {'north': ('wall', (0, 6, 16, 16)), 'south': ('wall', (0, 6, 16, 16)), 'east': ('wall', (4, 6, 12, 16)),
                                         'west': ('wall', (4, 6, 12, 16)), 'down': ('wall', (0, 4, 16, 12))}),
            el((0, 10, 3), (16, 12, 13), {'up': ('coping', (0, 3, 16, 13)), 'north': ('coping', (0, 2, 16, 4)), 'south': ('coping', (0, 12, 16, 14)),
                                          'east': ('coping', (3, 6, 13, 8)), 'west': ('coping', (3, 6, 13, 8)), 'down': ('coping', (0, 3, 16, 13))})])
    pots = {0: [(5, 5, 11, 11, 13)], 1: [(2, 5.5, 7, 10.5, 11), (9, 5.5, 14, 10.5, 12)], 2: [(5, 5, 11, 11, 12)]}
    for stage, ps in pots.items():
        parts = [el((2, 0, 2), (14, 2, 14), {**{s: ('flaunch', (2, 14, 14, 16)) for s in SIDES}, 'up': 'flaunch', 'down': 'flaunch'})]
        for (x0, z0, x1, z1, top) in ps:
            parts.append(el((x0, 2, z0), (x1, top, z1), {**{s: ('pot', (3, 16 - top, 3 + x1 - x0, 14)) for s in SIDES}, 'up': 'pot_top'}))
        if stage == 2:
            parts.append(el((4, 13, 4), (12, 16, 12), {**{s: ('cowl', (4, 0, 12, 3)) for s in SIDES}, 'up': 'cowl', 'down': 'cowl'}))
        out[M + f'chimney_pot_{stage}.json'] = model(tex(flaunch=T + 'flaunch', pot=T + 'chimney_pot', pot_top=T + 'pot_top', cowl=T + 'cowl'), parts)
    for stage in range(3):
        parts = []
        if stage == 0:
            parts += [el((6.5, 0, 13), (9.5, 16, 16), {s: 'pipe' for s in SIDES}), el((6, 7, 12.5), (10, 8, 16), every('pipe'))]
        if stage == 1:
            parts += [el((6.5, 0, 13), (9.5, 10, 16), {s: 'pipe' for s in SIDES}),
                      el((5, 10, 11), (11, 16, 16), {**{s: 'pipe' for s in SIDES}, 'up': 'pipe', 'down': 'pipe'})]
        if stage == 2:
            parts += [el((6.5, 2, 13), (9.5, 16, 16), {s: 'pipe' for s in SIDES}),
                      el((6.5, 0, 10), (9.5, 2, 16), {**{s: 'pipe' for s in SIDES}, 'up': 'pipe', 'down': 'pipe'})]
        out[M + f'downpipe_{stage}.json'] = model(tex(pipe=T + 'downpipe'), parts)
    out[M + 'satellite_dish_0.json'] = model(tex(dish=T + 'dish', back=T + 'dish_back', metal=T + 'galvanized'), [
        el((7, 4, 14), (9, 12, 16), every('metal')), el((7.5, 8, 7), (8.5, 9, 14), every('metal')),
        el((2, 3, 6), (14, 15, 6.5), {'north': 'dish', 'south': 'back', 'east': ('back', (0, 0, 1, 16)), 'west': ('back', (0, 0, 1, 16)),
                                      'up': ('back', (0, 0, 16, 1)), 'down': ('back', (0, 0, 16, 1))},
           rot={'origin': [8, 9, 6.25], 'axis': 'x', 'angle': 22.5}),
        el((7.5, 5, 1), (8.5, 6, 6), every('metal')), el((6.5, 4.5, 0), (9.5, 7, 2), every('metal'))])
    out[M + 'recycling_crate_0.json'] = model(tex(side=T + 'crate_side', top=T + 'crate_top'), [
        el((2, 0, 3), (14, 7, 13), {**{s: ('side', (0, 6, 16, 13)) for s in SIDES}, 'up': 'top', 'down': 'side'})])
    for stage in range(3):
        parts = [el((4, 0, 4), (12, 5, 12), {**{s: ('pot', (0, 4, 16, 16)) for s in SIDES}, 'up': 'soil', 'down': 'pot'}),
                 el((3.5, 5, 3.5), (12.5, 6.5, 12.5), {**{s: ('pot', (0, 0, 16, 3)) for s in SIDES}, 'up': 'soil', 'down': 'pot'})]
        parts.append(el((1, 6.5, 8), (15, 16, 8), {'north': ('plant', (0, 0, 16, 16)), 'south': ('plant', (0, 0, 16, 16))},
                        rot={'origin': [8, 8, 8], 'axis': 'y', 'angle': 45}))
        parts.append(el((8, 6.5, 1), (8, 16, 15), {'east': ('plant', (0, 0, 16, 16)), 'west': ('plant', (0, 0, 16, 16))},
                        rot={'origin': [8, 8, 8], 'axis': 'y', 'angle': 45}))
        out[M + f'plant_pot_{stage}.json'] = model(tex(pot=T + 'pot_side', soil=T + 'soil', plant=T + f'plant_{stage}'), parts)
    out[M + 'lamp_post_0.json'] = model(tex(column=T + 'lamp_column'), [el((6.5, 0, 6.5), (9.5, 16, 9.5), every('column'))])
    out[M + 'lamp_post_1.json'] = model(tex(column=T + 'lamp_column', base=T + 'lamp_base'), [
        el((5.5, 0, 5.5), (10.5, 10, 10.5), {**{s: ('base', (2, 6, 14, 16)) for s in SIDES}, 'up': 'column', 'down': 'column'}),
        el((6.5, 10, 6.5), (9.5, 16, 9.5), {s: 'column' for s in SIDES})])
    out[M + 'lamp_head_0.json'] = model(tex(column=T + 'lamp_column', housing=T + 'sodium_housing', glow=T + 'sodium_head'), [
        el((6.5, 0, 6.5), (9.5, 7, 9.5), {**{s: 'column' for s in SIDES}, 'up': 'column'}),
        el((7, 5.5, -2), (9, 7.5, 6.5), {s: 'column' for s in ('north', 'east', 'west', 'up', 'down')}),
        el((5, 4, -9), (11, 6.5, -1), {**{s: 'housing' for s in SIDES}, 'up': 'housing'}),
        el((5.5, 3, -8.5), (10.5, 4, -1.5), {s: ('glow', (0, 0, 16, 16), {**GLOW}) for s in ('north', 'south', 'east', 'west', 'down')})])
    out[M + 'bulkhead_0.json'] = model(tex(body=T + 'bulkhead_body', glass=T + 'bulkhead'), [
        el((4, 4, 13), (12, 12, 16), {'north': ('glass', (0, 0, 16, 16), {**GLOW}), 'east': 'body', 'west': 'body', 'up': 'body', 'down': 'body'})])
    out[M + 'cable_tie_notice_0.json'] = model(tex(column=T + 'lamp_column', notice=T + 'council_notice', tie=T + 'cable_tie'), [
        el((6.5, 0, 6.5), (9.5, 16, 9.5), every('column')),
        el((4, 3, 6), (12, 15, 6.5), {'north': ('notice', (4, 2, 12, 14)), 'east': ('notice', (11, 2, 11.5, 14)), 'west': ('notice', (4, 2, 4.5, 14)),
                                      'up': ('notice', (4, 2, 12, 2.5)), 'down': ('notice', (4, 13, 12, 13.5))}),
        el((6.3, 12.5, 5.8), (9.7, 13, 9.7), every('tie')), el((6.3, 5, 5.8), (9.7, 5.5, 9.7), every('tie'))])
    out[M + 'wall_notice_0.json'] = model(tex(notice=T + 'alley_notice'), [
        el((3, 2, 15.6), (13, 15, 16), {'north': ('notice', (3, 1, 13, 14)), 'east': ('notice', (12, 1, 12.4, 14)), 'west': ('notice', (3, 1, 3.4, 14)),
                                        'up': ('notice', (3, 1, 13, 1.4)), 'down': ('notice', (3, 13, 13, 13.4))})])

    # The truck's parts, each drawn to fill its block: its display stretches it to the part's size, facing west for the nose.
    mirror = lambda t: (t, (16, 0, 0, 16))
    out[M + 'truck_cab_0.json'] = model(tex(side=T + 'truck_cab_side', front=T + 'truck_cab_front', roof=T + 'truck_cab_roof', under=T + 'truck_chassis'), [
        el((0, 0, 0), (16, 16, 16), {'north': 'front', 'east': 'side', 'west': mirror('side'), 'south': 'roof', 'up': 'roof', 'down': 'under'})])
    out[M + 'truck_body_0.json'] = model(tex(side=T + 'truck_body_side', top=T + 'truck_body_top', end=T + 'truck_body_end', under=T + 'truck_chassis'), [
        el((0, 0, 0), (16, 16, 16), {'north': 'end', 'south': 'end', 'east': 'side', 'west': mirror('side'), 'up': 'top', 'down': 'under'})])
    out[M + 'truck_hopper_0.json'] = model(tex(rear=T + 'truck_hopper_rear', side=T + 'truck_hopper_side', end=T + 'truck_body_end', under=T + 'truck_chassis'), [
        el((0, 0, 0), (16, 16, 16), {'north': 'end', 'south': 'rear', 'east': 'side', 'west': mirror('side'), 'up': 'end', 'down': 'under'})])
    wheel = [el((2.5, 0, 0), (13.5, 16, 16), {'east': 'wheel', 'west': 'wheel'})]
    for angle in (0, 22.5, 45, -22.5):
        e = el((3, 2.35, 2.35), (13, 13.65, 13.65), {s: 'tread' for s in ('north', 'south', 'up', 'down')})
        if angle: e['rotation'] = {'origin': [8, 8, 8], 'axis': 'x', 'angle': angle}
        wheel.append(e)
    out[M + 'truck_wheel_0.json'] = model(tex(wheel=T + 'truck_wheel', tread=T + 'truck_tread'), wheel)
    out[M + 'truck_chassis_0.json'] = model(tex(steel=T + 'truck_chassis'), [el((0, 0, 0), (16, 16, 16), every('steel'))])
    out[M + 'truck_lift_0.json'] = model(tex(steel=T + 'truck_lift'), [el((0, 0, 0), (16, 16, 16), every('steel'))])
    out[M + 'truck_beacon_0.json'] = model(tex(lens=T + 'truck_beacon'), [el((0, 0, 0), (16, 16, 16), {s: ('lens', (0, 0, 16, 16), {**GLOW}) for s in ALL})])
    # The keepsakes.
    for name in KEEPSAKES: out[f'models/item/{name}.json'] = {'parent': 'minecraft:item/generated', 'textures': {'layer0': NS + f'item/{name}'}}
    return out


def models():
    out = {}; M = 'models/block/night_collection/'
    out[M + 'bin_0.json'] = model(tex(side=T + 'bin_side', front=T + 'bin_front', lid=T + 'bin_lid', wheel=T + 'wheel', tread=T + 'bin_tread'), [
        el((3, 1, 3), (13, 15, 13.5), {'north': 'front', 'south': 'side', 'east': 'side', 'west': 'side', 'down': 'side'}),
        el((2.5, 15, 2.5), (13.5, 16, 14), {**{s: 'lid' for s in SIDES}, 'up': 'lid', 'down': 'lid'}),
        el((2, 0, 12), (3, 2.5, 14.5), {'east': 'wheel', 'west': 'wheel', 'north': 'tread', 'south': 'tread', 'up': 'tread', 'down': 'tread'}),
        el((13, 0, 12), (14, 2.5, 14.5), {'east': 'wheel', 'west': 'wheel', 'north': 'tread', 'south': 'tread', 'up': 'tread', 'down': 'tread'}),
        el((3, 1, 13), (13, 2, 14), every('tread')),
        el((4, 13, 13.5), (12, 14.5, 15), every('lid'))])
    out[M + 'bag_0.json'] = model(tex(bag=T + 'bag'), [el((3, 0, 3), (13, 8, 13), every('bag')), el((5, 8, 5), (11, 10, 11), every('bag')),
                                                      el((7, 10, 7), (9, 12, 9), every('bag'))])
    out[M + 'microwave_0.json'] = model(tex(front=T + 'microwave_front', body=T + 'microwave'), [
        el((2, 0, 4), (14, 8, 13), {'north': 'front', 'south': 'body', 'east': 'body', 'west': 'body', 'up': 'body', 'down': 'body'})])
    out[M + 'carpet_0.json'] = model(tex(side=T + 'carpet_side', end=T + 'carpet_end'), [
        el((0, 0, 5.5), (16, 5, 10.5), {'north': 'side', 'south': 'side', 'up': 'side', 'down': 'side', 'east': 'end', 'west': 'end'})])
    out[M + 'lamp_0.json'] = model(tex(shade=T + 'shade', brass=T + 'brass'), [
        el((5, 0, 5), (11, 1, 11), every('brass')), el((7.5, 1, 7.5), (8.5, 11, 8.5), every('brass')),
        el((4, 11, 4), (12, 16, 12), {**{s: 'shade' for s in SIDES}, 'down': 'shade'})])
    out[M + 'car_seat_0.json'] = model(tex(fabric=T + 'fabric', shell=T + 'shell'), [
        el((3, 0, 3), (13, 3, 14), every('shell')), el((4, 3, 4), (12, 5, 11), every('fabric')),
        el((3, 3, 11), (13, 11, 14), {'north': 'fabric', 'south': 'shell', 'east': 'shell', 'west': 'shell', 'up': 'shell', 'down': 'shell'}),
        el((3, 3, 3), (4, 7, 11), every('shell')), el((12, 3, 3), (13, 7, 11), every('shell'))])
    out[M + 'plates_0.json'] = model(tex(box=T + 'cardboard', top=T + 'plates_top'), [
        el((3, 0, 3), (13, 8, 13), {**{s: 'box' for s in SIDES}, 'up': 'top', 'down': 'box'})])
    out[M + 'heater_0.json'] = model(tex(front=T + 'grille', body=T + 'heater'), [
        el((4, 0, 5), (12, 9, 11), {'north': 'front', 'south': 'body', 'east': 'body', 'west': 'body', 'up': 'body', 'down': 'body'})])
    for i, glass in enumerate(('porch_off', 'porch_on')):
        out[M + f'porch_light_{i}.json'] = model(tex(glass=T + glass, metal=T + 'lamp_metal'), [
            el((7, 6, 14), (9, 8, 16), every('metal')), el((6, 4, 12), (10, 10, 14), {**{s: 'glass' for s in SIDES}, 'up': 'metal', 'down': 'glass'}),
            el((5.5, 10, 11.5), (10.5, 11, 14.5), every('metal'))])
    for i, glass in enumerate(('window_dark', 'window_lit', 'window_open')):
        out[M + f'window_{i}.json'] = model(tex(glass=T + glass, brick=T + 'brick_red_0'), [
            el((0, 0, 0), (16, 16, 16), {'north': 'glass', 'south': 'brick', 'east': 'brick', 'west': 'brick', 'up': 'brick', 'down': 'brick'})])
    for i, face in enumerate(('panel_shut', 'panel_open')):
        out[M + f'panel_{i}.json'] = model(tex(face=T + face, body=T + 'panel_body'), [
            el((0, 0, 0), (16, 16, 16), {'north': 'face', 'south': 'body', 'east': 'body', 'west': 'body', 'up': 'body', 'down': 'body'})])
    out.update(new_models())
    return out


FACING_Y = {'north': 0, 'east': 90, 'south': 180, 'west': 270}


def stairs_state(roof):
    """The roof's stairs, each shape and turn picking one of the roof's variants by position."""
    base = {'east': 0, 'south': 90, 'west': 180, 'north': 270}; v = {}; n = MATERIALS[roof][1]
    for f in ['east', 'north', 'south', 'west']:
        for half in ['bottom', 'top']:
            for shape in ['inner_left', 'inner_right', 'outer_left', 'outer_right', 'straight']:
                suffix = '' if shape == 'straight' else '_' + shape.split('_')[0]
                y = base[f]
                if shape != 'straight':
                    y += (-90 if shape.endswith('left') else 0) if half == 'bottom' else (0 if shape.endswith('left') else 90)
                picks = []
                for e in dealt(roof, f'{roof}_stairs{suffix}_{{}}', n):
                    e['uvlock'] = True
                    if half == 'top': e['x'] = 180
                    if y % 360: e['y'] = y % 360
                    picks.append(e)
                v[f'facing={f},half={half},shape={shape}'] = picks
    return {'variants': v}


def files():
    out = dict(models()); variants = {}
    for facing, y in FACING_Y.items():
        for kind in KINDS:
            for stage in range(3):
                v = {'model': NS + f'block/night_collection/{kind}_{min(stage, STAGES.get(kind, 1) - 1)}'}
                if y: v['y'] = y
                variants[f'facing={facing},kind={kind},stage={stage}'] = v
    out['blockstates/collection_fitting.json'] = {'variants': variants}
    for name, (fn, n) in MATERIALS.items():
        out[f'blockstates/collection_{name}.json'] = {'variants': {'': dealt(name, name + '_{}', n)}}
    road = out['blockstates/collection_tarmac.json']['variants']   # 0.4.843: tarmac has no way up, so each of its looks is laid in all four turns
    road[''] = [{**e, **({'y': y} if y else {})} for e in road[''] for y in looks.EVERY_WAY]
    out['blockstates/collection_kerb.json'] = {'variants': {'': dealt('kerb', 'kerb_{}', 3)}}
    out['blockstates/collection_gully.json'] = {'variants': {'': {'model': NS + 'block/night_collection/gully_0'}}}
    for roof in ROOFS:
        n = MATERIALS[roof][1]
        out[f'blockstates/collection_{roof}_stairs.json'] = stairs_state(roof)
        out[f'blockstates/collection_{roof}_slab.json'] = {'variants': {
            f'type={t}': dealt(roof, f'{roof}{suffix}_{{}}', n)
            for t, suffix in (('bottom', '_slab'), ('top', '_slab_top'), ('double', ''))}}
    gate = {}
    for facing, y in (('south', 0), ('west', 90), ('north', 180), ('east', 270)):
        for in_wall in ('false', 'true'):
            for opened in ('false', 'true'):
                suffix = ('_wall' if in_wall == 'true' else '') + ('_open' if opened == 'true' else '')
                e = {'model': NS + f'block/night_collection/garden_gate{suffix}', 'uvlock': True}
                if y: e['y'] = y
                gate[f'facing={facing},in_wall={in_wall},open={opened}'] = e
    out['blockstates/collection_garden_gate.json'] = {'variants': gate}
    return out


NAMES = {'block.the_oldest_house.collection_fitting': 'Street Fitting'}


# ------------------------------------------------------------------------------------------------ the contact sheet
def sheet(path):
    """Every new or redrawn picture eight times up, on a checker so the clear parts show, each with its name."""
    images = new_textures(); old = textures()
    for name in REDRAWN: images[T + name + '.png'] = old[T + name + '.png']
    items = sorted(images.items(), key=lambda kv: (kv[0].startswith('item/'), kv[0]))
    cols, cw, label = 8, 272, 14; rows = []; row = []
    for k, im in items:
        row.append((k, im))
        if len(row) == cols: rows.append(row); row = []
    if row: rows.append(row)
    heights = [max(im.size[1] * 8 for _, im in r) + label + 10 for r in rows]
    out = Image.new('RGB', (cols * cw, sum(heights) + 10), (30, 30, 34)); d = ImageDraw.Draw(out); y = 5
    for r, h in zip(rows, heights):
        for c, (k, im) in enumerate(r):
            big = im.resize((im.size[0] * 8, im.size[1] * 8), Image.NEAREST); x = c * cw + 8
            check = Image.new('RGB', big.size, (90, 90, 96)); cd = ImageDraw.Draw(check)
            for yy in range(0, big.size[1], 16):
                for xx in range(0, big.size[0], 16):
                    if (xx + yy) // 16 % 2: cd.rectangle((xx, yy, xx + 15, yy + 15), fill=(120, 120, 126))
            check.paste(big, (0, 0), big); out.paste(check, (x, y))
            d.text((x, y + big.size[1] + 2), k.replace(T, '').replace('.png', ''), fill=(230, 230, 230))
        y += h
    Path(path).parent.mkdir(parents=True, exist_ok=True); out.save(path)


def main():
    args = argparse.ArgumentParser(description=__doc__); args.add_argument('--check', action='store_true'); args.add_argument('--sheet')
    opts = args.parse_args(); check = opts.check
    images, data = textures(), files()
    for rel, obj in data.items():
        if rel.startswith('models/'):
            for t in obj.get('textures', {}).values():
                if t.startswith(NS): assert (t[len(NS):] + '.png') in images, (rel, t)
                else: assert not t.startswith('minecraft:'), (rel, t)
    for rel, im in images.items():
        path = A / 'textures' / rel
        if check:
            with Image.open(path) as actual: assert actual.convert('RGBA').tobytes() == im.tobytes(), rel
        else:
            path.parent.mkdir(parents=True, exist_ok=True); im.save(path, optimize=True)
    for rel, obj in data.items():
        path = A / rel
        if check: assert json.loads(path.read_text()) == flicker.settled(obj), rel
        else: path.parent.mkdir(parents=True, exist_ok=True); path.write_text(flicker.dumps(obj, indent=2) + '\n')
    lang_path = A / 'lang/en_us.json'; lang = json.loads(lang_path.read_text())
    if check:
        for key, name in NAMES.items(): assert lang.get(key) == name, key
    else:
        lang.update(NAMES); lang_path.write_text(flicker.dumps(lang, indent=2, ensure_ascii=False) + '\n')
    if opts.sheet: sheet(opts.sheet)
    print(('Verified' if check else 'Drew') + f' the Night Collection: {len(images)} textures, {len(data)} models and states.')


if __name__ == '__main__':
    main()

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
import redrawn
import tile_marks
from redrawn import Sheet, art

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


def plain(colour, edge=None):
    im = Image.new('RGBA', (16, 16), colour); d = ImageDraw.Draw(im)
    if edge: d.rectangle((0, 0, 15, 15), outline=edge)
    return im


# 0.4.846: a small thing's picture had been squeezed whole onto each of its faces, so that a bin's front of ten pixels had the sixteen columns of a block in it
# and its pixels came out half as big as those of the wall behind it. Whatever has a front of its own is now drawn at that front's size: a picture is a sheet
# of such drawings, each named, and a face takes the one it names (see model()).
SHEETS = {}


def things(name, size=16, **drawings):
    SHEETS[name] = Sheet(name, size)
    for key, im in drawings.items(): SHEETS[name].put(key, im)


def even(w, h, color, seed, spread=1):
    return redrawn.flat(w, h, color, seed, spread)


# ------------------------------------------------------------------------------------------------ the street's things (0.4.809)
BIN = {'h': '#3d5d49', 'b': '#2f4a3a', 'd': '#274031', 'k': '#1f3328', 'w': '#d8d2c0', 's': '#b9b3a1', 'g': '#5a5a5a', 't': '#264034', 'e': '#1b2e25', 'l': '#355a47'}
things('bin_front', front=art("""
    hhhhhhhhhh
    kkkkkkkkkk
    hbbbbbbbbd
    hbdbbbbdbd
    hbdwwwwdbd
    hbdwggwdbd
    hbdssssdbd
    hbdbbbbdbd
    hbdbbbbdbd
    hbdbbbbdbd
    hbdbbbbdbd
    hbdbbbbdbd
    hbbbbbbbbd
    kkkkkkkkkk""", BIN))
things('bin_side', side=art("""
    hhhhhhhhhhh
    kkkkkkkkkkk
    hbbbbbbbbbd
    hbdbbbbbdbd
    hbdbbbbbdbd
    hbdbbbbbdbd
    hbdbbbbbdbd
    hbdbbbbbdbd
    hbdbbbbbdbd
    hbdbbbbbdbd
    hbdbbbbbdbd
    hbdbbbbbdbd
    hbbbbbbbbbd
    kkkkkkkkkkk""", BIN))
things('bin_lid', top=art("""
    eeeeeeeeeee
    ellllllllle
    eltttttttte
    eltttttttte
    eltttttttte
    eltttttttte
    eltttttttte
    eltttttttte
    eltttttttte
    eltttttttte
    eltttttttte
    eeeeeeeeeee""", BIN), edge=art('e' * 12, BIN), grip=art('llllllll\ntttttttt', BIN))
things('wheel', side=art("""
    kkk
    kgk
    kkk""", {'k': '#141414', 'g': '#6a6c6e'}))

BAG = {'k': '#0f1012', 'b': '#17181b', 'f': '#25272b', 'h': '#3a3d43'}
things('bag', 32, front=art("""
    bbfhbbbfbb
    bfhkbbbkfb
    bfkbbbbbfb
    fhkbbbbbkf
    fkbbbfbbkf
    fkbbfhbbbf
    kbbbbbbbbk
    kkkkkkkkkk""", BAG), side=art("""
    bbbfbbfhbb
    bbfkbbkfhb
    bfkbbbbkfb
    bfkbbbbbfb
    fkbbfbbbkf
    fkbfhbbbkf
    kbbbbbbbbk
    kkkkkkkkkk""", BAG), top=art("""
    kbbbbbbbbk
    bfbbbbbbfb
    bbfbbbbfbb
    bbbkbbkbbb
    bbbbbbbbbb
    bbbbbbbbbb
    bbbkbbkbbb
    bbfbbbbfbb
    bfbbbbbbfb
    kbbbbbbbbk""", BAG), neck=art("""
    fhkfhk
    bfkbfk""", BAG), gathered=art("""
    bfbbfb
    fbkkbf
    bkbbkb
    bkbbkb
    fbkkbf
    bfbbfb""", BAG), knot=art("""
    hf
    fb""", BAG))

ENAMEL = {'h': '#dadad5', 'b': '#c9c9c4', 'd': '#adada8', 's': '#8f8f8a', 'k': '#4b4e50', 'g': '#232628', 'c': '#8a9196', 'p': '#3a3d3f', 'o': '#7a7a76', 'w': '#ecebe3', 'l': '#77776f'}
things('microwave_front', front=art("""
    hhhhhhhhhhhh
    bkkkkkkkkbpp
    bkcgggggkbbb
    bkgccgggkbob
    bkgggcggkbbb
    bkggggcckbob
    bkkkkkkkkbbb
    ssssssssssss""", ENAMEL))
things('microwave', 32, side=art("""
    hhhhhhhhh
    bbbbbbbbb
    bbbbbbbbb
    bbbbbbbbb
    bbbbbbdbb
    bbbbbdbbb
    ddddddddd
    sssssssss""", ENAMEL), vents=art("""
    hhhhhhhhh
    bbbbbbbbb
    bbsbsbsbb
    bbsbsbsbb
    bbsbsbsbb
    bbbbbbbbb
    ddddddddd
    sssssssss""", ENAMEL), back=art("""
    hhhhhhhhhhhh
    bbbbbbbbbbbb
    bsssssbwwwwb
    bbbbbbbwllwb
    bsssssbwwwwb
    bbbbbbbbbbbb
    dddddddddddd
    ssssssssssss""", ENAMEL), top=art("""
    hhhhhhhhhhhh
    hbbbbbbbbbbd
    hbbbbbbbdbbd
    hbbbbbbdbbbd
    hbbbbbbbbbbd
    hbbdbbbbbbbd
    hbbbdbbbbbbd
    hbbbbbbbbbbd
    dddddddddddd""", ENAMEL))

CARPET = {'l': '#a0463d', 'r': '#8c3731', 'b': '#7d2e2a', 'd': '#6a2622', 'k': '#4c1a17', 's': '#d8c79a', 'z': '#ab9a6e', 'n': '#2e0f0d'}
things('carpet_side', long=art("""
    rrrsrrrrrrrrsrrr
    bbbsbbbbbbbbsbbb
    bbbsbbbbbbbbsbbb
    kkkzkkkkkkkkzkkk
    dddzddddddddzddd""", CARPET), top=art("""
    bbbsbbbbbbbbsbbb
    rrrsrrrrrrrrsrrr
    lllsllllllllslll
    rrrsrrrrrrrrsrrr
    bbbsbbbbbbbbsbbb""", CARPET))
things('carpet_end', end=art("""
    ddddd
    dllld
    dlnld
    dllnd
    dddnd""", CARPET))

LAMP = {'t': '#cdbb91', 'e': '#e3d4b0', 'p': '#d6c59e', 'u': '#b9a67c', 'd': '#6e5626', 'b': '#93743a', 'h': '#c9a24e'}
things('shade', side=art("""
    tttttttt
    eepeepee
    eepeepee
    eepeepep
    uuuuuuuu""", LAMP), under=even(8, 8, '#b9a67c', 8091))
things('brass', foot=art("""
    hhhhhb
    hbbbbb
    hbbbbb
    hbbbbb
    hbbbbd
    bbbbdd""", LAMP), edge=art('bbbbbb', LAMP), stem=art('d\nd\nb\nb\nh\nh\nb\nb\nb\nd', LAMP))

SEAT = {'s': '#4c5159', 'f': '#3d4148', 'k': '#2a2c31', 't': '#6d7178', 'r': '#93402f'}
things('fabric', 32, back=art("""
    ssssssssss
    sffffffffs
    sfktkktkfs
    sfktkktkfs
    sfktkktkfs
    sfktkktkfs
    sfktkktkfs
    sfktkktkfs""", SEAT), cushion=art("""
    ssssssss
    sffffffs
    sfkkkkfs
    sfkrrkfs
    sfkttkfs
    sftkktfs
    sftkktfs""", SEAT), edge=art("""
    ssssssss
    ffffffff""", SEAT))


def shell():
    """The car seat's molded shell: ribs and a lighter rim."""
    im = even(16, 16, '#25272b', 8093); px = im.load()
    for y in range(16):
        for x in range(16):
            if x % 5 == 1: put(px, x, y, lift(px[x, y], 11))
            if x % 5 == 2: put(px, x, y, lift(px[x, y], -6))
    return im


BOX = {'l': '#c9a06a', 'b': '#b48a58', 'd': '#9c7446', 'e': '#8e6a40', 'm': '#5a4a3a', 'i': '#6f5231', 'w': '#ecebe4', 'g': '#cfcec6', 's': '#a9a89f'}
things('cardboard', 32, side=art("""
    llllllllll
    bbbbbbbbbb
    bbbbbbbbbb
    bmmmmbmmbb
    bbbbbbbbbb
    bmmmbbbbbb
    bbbbbbbbbb
    dddddddddd""", BOX), under=art("""
    dbbbblbbbd
    dbbbblbbbd
    dbbbblbbbd
    dbbbblbbbd
    dbbbblbbbd
    dbbbblbbbd
    dbbbblbbbd
    dbbbblbbbd
    dbbbblbbbd
    dbbbblbbbd""", BOX))
things('plates_top', top=art("""
    eeeeeeeeee
    eiiwwwwiie
    eiwggwgwie
    ewwwwwwwwe
    ewgwggggwe
    ewwwwwwwse
    ewgggwgwse
    eiwwwwssie
    eiiwsssiie
    eeeeeeeeee""", BOX))

# The heater's cord goes once around it, over the top, and its plug hangs down in front.
HEATER = {'h': '#e6dfca', 'b': '#d8d0b8', 'y': '#c9b98c', 'd': '#b3a98d', 'e': '#9e957c', 'k': '#4a463e', 'g': '#8a8270', 'r': '#a8402e', 'c': '#2a2a2a', 'w': '#8a7f62',
          'p': '#dadde0'}
things('grille', front=art("""
    hhchhhhh
    bkckkkke
    bgcgggge
    bkckkkke
    bgcgggge
    bkckkkke
    bcccbbbe
    bcccbrre
    epepeeee""", HEATER))
things('heater', 32, side=art("""
    hhhhhh
    ybbbbe
    ybbbbe
    bbbbbe
    bbbbbe
    bbbbbe
    bbbbbe
    bbbbbe
    eeeeee""", HEATER), back=art("""
    hhhhhchh
    ywywycye
    ywywycye
    bwbwbcbe
    bbbbbcbe
    bbbbbcbe
    bbbbbcbe
    bbbbbcbe
    eeeeecee""", HEATER), top=art("""
    hhhhhchh
    hyyyycyd
    hwwwwcwd
    hyyyycyd
    hwwwwcwd
    dddddcdd""", HEATER))

PORCH = {'k': '#2a2a2a', 'g': '#8d8a80', 'c': '#a7a398', 'l': '#ffe9b0', 'w': '#ffffff'}
things('porch_off', front=art("""
    kkkk
    kgck
    kcck
    kcck
    kcgk
    kkkk""", PORCH), side=art("""
    kk
    gg
    cc
    cc
    gg
    kk""", PORCH), under=even(4, 2, '#8d8a80', 8098))
things('porch_on', front=art("""
    kkkk
    kllk
    kwwk
    kwwk
    kllk
    kkkk""", PORCH), side=art("""
    kk
    ll
    ww
    ww
    ll
    kk""", PORCH), under=even(4, 2, '#ffe9b0', 8099))


def lamp_metal():
    """The porch light's black metal."""
    return even(16, 16, '#2b2b2b', 8095, 2)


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


def porch_tiles(i):
    """The porch's: the path's checker going on from square to square, in step with the path's own. 0.4.846 (docs/LAST_DRAWINGS_0_4_846.md): the porch had been laid with the path's own tile, five
    wide, so that its two rope borders ran across it five times."""
    r = random.Random(8212); im = canvas(); px = im.load(); red, cream = C('#8a3b2a'), C('#d8cbb0')
    for y in range(16):
        for x in range(16): put(px, x, y, lift(red if ((x + 1) // 2 + y // 2) % 2 else cream, r.randint(-3, 3)))
    if i == 1: im = salted(im, (4, 5), ('  t t   ', ' ts st  ', 't sss t ', ' tsssst ', '  tss t ', ' t st   ', '   t t  '), '#968c7c', .42)
    if i == 2:
        for tx, ty in ((2, 3), (3, 3), (2, 4)):
            for x, y in ((0, 0), (1, 0), (0, 1), (1, 1)): put(im.load(), tx * 2 - 1 + x, ty * 2 + y, lift(C('#8a857c'), r.randint(-3, 3) - 4 * y))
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


def upright(name, colors, rows={}):
    """A thin upright, three or four pixels wide: lit on its left and in shadow on its right. `rows` lightens or darkens a row all round. It has no marks: standing
    several blocks high it would show them again in each."""
    im = canvas(len(colors), 16); px = im.load()
    for y in range(16):
        for x, c in enumerate(colors): put(px, x, y, lift(C(c), rows.get(y, 0)))
    things(name, side=im)


# The turned porch post, painted, with its two collars.
upright('porch_post', ('#ece7da', '#e2ddd0', '#d6d1c4', '#c2bdb0'), rows={2: 10, 3: -20, 12: -20, 13: 10})
SHEETS['porch_post'].put('block', art('hhhhh\nbbbbd\nbbbbd\nbbbbd\nddddd', {'h': '#ece7da', 'b': '#e2ddd0', 'd': '#c9c4b7'}))


def coping():
    r = random.Random(8330); im = canvas(); px = im.load(); b = C('#a7a196')
    for y in range(16):
        for x in range(16):
            c = lift(b, r.randint(-5, 5) + 16 - abs(y - 7.5) * 3)
            if x == 15: c = C('#5c5852')
            put(px, x, y, c)
    return im


def flaunch():
    im = grain(8335, '#827f78', 3); px = im.load()
    for x, y in tile_marks.strewn(random.Random(8336), 14, 3): put(px, x, y, C('#716e68'))
    return im


def chimney_pot():
    r = random.Random(8340); im = canvas(); px = im.load(); b = C('#a45a3c')
    for y in range(16):
        for x in range(16):
            c = lift(b, 12 - abs(x - 6) * 3 + r.randint(-4, 4))
            c = mix(c, (26, 22, 20), max(0, (5 - y) / 6))
            if y in (13, 14): c = lift(c, -14)
            put(px, x, y, c)
    return im


POT = {'r': '#8a4a32', 'h': '#a45a3c', 'd': '#6a3826', 'k': '#17120f', 'i': '#0a0808'}
things('pot_top', six=art("""
    rhhhhr
    hkkkkr
    hkiikr
    hkiikr
    hkkkkd
    rrrddd""", POT), five=art("""
    rhhhr
    hkkkr
    hkikr
    hkkkd
    rrddd""", POT))


def cowl():
    """The cowl on a pot that is no longer used: gray metal in bands, a spot of rust here and there."""
    im = grain(8345, '#8c8e8c', 2); px = im.load()
    for x in range(16):
        for y in range(16): put(px, x, y, lift(px[x, y], (9, 0, -9)[y % 3] if y < 3 else 0))
    for x, y in ((4, 1), (10, 2), (6, 6), (9, 10)): put(px, x, y, C('#7d6048'))
    return im


# The downpipe: cast iron painted over and over, bright down one side, with a socket, a hopper head and a shoe.
IRON = {'h': '#46484b', 'b': '#26272a', 'd': '#18191b', 'l': '#36383b'}
upright('downpipe', ('#404245', '#26272a', '#18191b'))
SHEETS['downpipe'].put('socket', art('hllb\nlbbd\nlbbd\nbddd', IRON))
SHEETS['downpipe'].put('head', art("""
    hhhhhh
    lbbbbd
    lbbbbd
    lbbbbd
    lbbbbd
    dddddd""", IRON))
SHEETS['downpipe'].put('shoe', art('llllll\ndddddd', IRON))


def dish(back):
    """The satellite dish, twelve pixels across and clear at its corners: from the front pale and rounded by its shadow, with rust run down from the bracket."""
    im = canvas(12, 12); px = im.load()
    for y in range(12):
        for x in range(12):
            far = math.hypot(x - 5.5, y - 5.5)
            if far > 6: continue
            if back: c = C('#8a8c8e') if far > 5 else C('#94969a') if y < 6 else C('#84868a')
            else: c = C('#aeb2b4') if far > 5.2 and x + y > 9 else C('#e0e3e3') if (x - 4) ** 2 + (y - 4) ** 2 < 7 else C('#cfd3d3') if x + y < 13 else C('#bfc3c4')
            put(px, x, y, c)
    if back:
        for x, y in ((5, 5), (6, 5), (5, 6), (6, 6)): put(px, x, y, C('#6e7072'))
    else:
        for x, y in ((4, 8), (4, 9)): put(px, x, y, C('#a08a6c'))
    return im


things('dish', front=dish(False))
things('dish_back', back=dish(True))


def galvanized():
    return grain(8355, '#9a9c9a', 3)


# The council's recycling crate: ribbed plastic with a rim and a hand hold, a sticker on it, and what was put out in it: papers, a bottle, a jar and two tins.
CRATE = {'h': '#3b3e44', 'b': '#26282c', 'r': '#2e3136', 'k': '#17181b', 'w': '#aab0aa', 'g': '#5f8a66',
         'i': '#322a22', 'p': '#d2cec0', 'l': '#99968c', 'v': '#3f7441', 'V': '#7fb27c', 't': '#b4b4ba', 'T': '#dcdce2', 'c': '#97302e', 'C': '#c25a50', 'j': '#a5b8bc'}
things('crate_side', 32, long=art("""
    hhhhhhhhhhhh
    kkkkkkkkkkkk
    rbbkkkkkkbbr
    rbbbbbbbbbbr
    rbbbbbbwwwbr
    rbbbbbbgggbr
    kkkkkkkkkkkk""", CRATE), end=art("""
    hhhhhhhhhh
    kkkkkkkkkk
    rbbkkkkbbr
    rbbbbbbbbr
    rbbbbbbbbr
    rbbbbbbbbr
    kkkkkkkkkk""", CRATE), under=art('kkkkkkkkkkkk\n' + 'kbbrbbrbbrbk\n' * 8 + 'kkkkkkkkkkkk', CRATE))
things('crate_top', top=art("""
    hhhhhhhhhhhh
    hppppivijjih
    hpllpivijjih
    hppppivitcih
    hpllpiVitCih
    hppppiiiiiih
    hittiTtippph
    hitTittipllh
    hiiiiiippppk
    hkkkkkkkkkkk""", CRATE))

TERRA = {'h': '#bd7450', 'b': '#a8603e', 'd': '#8c4d32', 'k': '#6e3b27'}
things('pot_side', body=art("""
    kkkkkkkk
    hbbbbbbd
    hbbbbbbd
    hbbbbbbd
    ddddddkk""", TERRA), rim=art("""
    hhhhhhhhh
    bbbbbbbbd""", TERRA), under=even(8, 8, '#7c452e', 8371))


EARTH = {'h': '#bd7450', 'b': '#a8603e', 'd': '#8c4d32', 's': '#3c2a1e', 'S': '#4a3424', 'k': '#2c2018'}
things('soil', top=art("""
    hhhhhhhhb
    hkkkkkkkb
    hksSssssb
    hkssssSsb
    hksssssSb
    hkSsssssb
    hksssSssb
    hkssssssd
    bbbbbbbdd""", EARTH))

# What grows in the pot, as large as it stands: a geranium, one left to die, and nothing but a weed.
PLANT = {'G': '#4d7d3c', 'g': '#3e6a32', 'd': '#2f5226', 'R': '#d64a42', 'r': '#ad2f30', 'b': '#8c6e3e', 'n': '#6a5230', 'l': '#a48850', 'w': '#6e9248', 'v': '#5a7a3a'}
things('plant_0', plant=art("""
    ...RR.........
    ..RRrr....RR..
    ..Rrrr...RRrr.
    ...rr.RR.Rrrr.
    ...g.RRrr.rr..
    .GGg.Rrrr.gGG.
    GGggG.rr.GGgg.
    .gGGggGgGGggd.
    ..dgGGgGggGd..
    ...ddggdggd...""", PLANT))
things('plant_1', plant=art("""
    ...b..........
    ..lb.....ll...
    ...b....l.b...
    ...nb.....b...
    .l..b.b..nb...
    .bl.b.b..b..l.
    ..b.n.b.nb.lb.
    ..nb.nb.b..b..
    ...nbnb.bnn...
    ....nnbnnn....""", PLANT))
things('plant_2', plant=art("""
    ..............
    ..............
    ..............
    ..............
    ........w.....
    .....ww.vw....
    ....wv..v.....
    .....v.vv.ww..
    ......vv.vv...
    ......vvvv....""", PLANT))


# The street lamp's column: painted steel, bright down one side; and the box at its foot with a number plate and the hatch for its wiring.
upright('lamp_column', ('#55625a', '#3f4a43', '#2b322e'))
STEEL = {'h': '#55625a', 'b': '#3f4a43', 'd': '#2b322e', 'k': '#1c211e', 'w': '#c4c0b0', 'i': '#48544c'}
SHEETS['lamp_column'].put('top', art('hhb\nhbb\nbbd', STEEL))
SHEETS['lamp_column'].put('arm', art('hhhhhhhhh\nddddddddd', STEEL))
things('lamp_base', hatch=art("""
    hhhhh
    hwwwd
    hbbbd
    hkkkd
    hkikd
    hkikd
    hkikd
    hkkkd
    hbbbd
    kkkkk""", STEEL), side=art("""
    hhhhh
    hbbbd
    hbbbd
    hbbbd
    hbbbd
    hbbbd
    hbbbd
    hbbbd
    hbbbd
    kkkkk""", STEEL), top=art("""
    hhhhb
    hbbbd
    hbbbd
    hbbbd
    bdddd""", STEEL))

# The lamp over the street: a gray housing, and under it the low-pressure tube, one color of light and brightest along its middle.
SODIUM = {'h': '#7b8084', 'b': '#62666a', 'd': '#4a4e52', 'o': '#d67614', 'y': '#f0a030', 'w': '#ffce60'}
things('sodium_housing', side=art("""
    hhhhhhhh
    bbbbbbbb
    dddddddd""", SODIUM), top=art("""
    hhhhhh
    hbbbbd
    hbbbbd
    hbbbbd
    hbbbbd
    hbbbbd
    hbbbbd
    hddddd""", SODIUM))
things('sodium_head', lens=art("""
    ooooo
    oywyo
    oywyo
    oywyo
    oywyo
    oywyo
    ooooo""", SODIUM), side=art('yyyyyyy', SODIUM))

# The alley's bulkhead: a cast body, a round of glass lit from inside, and the cage's bars before it.
CAST = {'b': '#3c3e40', 'h': '#55585b', 'd': '#2a2b2d', 'k': '#222224', 'y': '#ecbe78', 'w': '#fad696'}
things('bulkhead', front=art("""
    hhhhhhhb
    hbkyykbd
    hykwwkyd
    hykwwkyd
    hykwwkyd
    hykwwkyd
    hbkyykbd
    bddddddd""", CAST))


def bulkhead_body():
    im = even(16, 16, '#3c3e40', 8390, 2); px = im.load()
    for x in range(16):
        for y in range(16):
            if y in (0, 4): put(px, x, y, C('#505356'))
    return im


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
# 0.4.846: the truck stands on the street as block displays that stretch each part's block to the part's size (NightCollection.PARTS), so its body of 6.2 blocks
# had five pixels to a block and its cab thirteen, with dozens of shades in each. A part's picture is now as large as the part stands there, sixteen pixels to a
# block of the street, in a few shades. The sides are drawn with the nose to the left, which is how the road side sees them; the curb side takes them mirrored.
WHITE, GREEN, STEEL_GRAY = C('#e4e4dc'), C('#2f5c40'), C('#6e7274')
CAB, BODY, HOPPER = (38, 39, 45), (99, 47, 46), (22, 36, 45)   # how long, how high and how wide, in pixels
WHEELS = (17.2, 52.4, 74.8)                                    # the middle of each axle: on the cab's side, and on the body's


def framed(im):
    """A drawing in the corner of a picture whose sides are multiples of sixteen; what is left over goes on in the color of its edge."""
    out = canvas(-(-im.width // 16) * 16, -(-im.height // 16) * 16); a, b = im.load(), out.load()
    for y in range(out.height):
        for x in range(out.width): b[x, y] = a[min(x, im.width - 1), min(y, im.height - 1)]
    return out


def paint(w, h, base, seed):
    """Paintwork: one color, and a few pixels a shade off it."""
    im = canvas(w, h, base + (255,)); px = im.load(); r = random.Random(seed)
    for y in range(0, h - 7, 8):
        for x in range(0, w - 7, 8): put(px, x + r.randrange(8), y + r.randrange(8), lift(base, r.choice((5, -5))))
    return im


def disc(px, w, h, cx, cy, radius, c):
    for y in range(h):
        for x in range(w):
            if math.hypot(x + .5 - cx, y + .5 - cy) <= radius: put(px, x, y, c)


def stripes(x, y, a, b):
    return a if ((x + y) // 4) % 2 else b


def hazard(x, y):
    return stripes(x, y, C('#e6ba24'), C('#1c1c1e'))


def cab_side():
    """The cab's side: the mirror, the door with its window, handle and a blank panel where the council's crest goes, the steps before the wheel, the wheel's
    arch, the grab rail behind the door, and the road's dirt along the foot."""
    w, h, _ = CAB; im = paint(w, h, WHITE, 8400); px = im.load(); d = ImageDraw.Draw(im); seam, seam_dark = '#bdbdb4', '#a2a299'
    d.line((0, 0, w, 0), fill='#f4f4ee'); d.line((0, 1, w, 1), fill='#eeeee7'); d.line((0, 0, 0, h), fill='#f0f0e9')
    d.rectangle((5, 3, 27, 31), outline=seam); d.line((27, 3, 27, 31), fill=seam_dark); d.line((5, 31, 27, 31), fill=seam_dark)
    d.rectangle((7, 5, 25, 17), fill='#4a5058'); d.rectangle((8, 6, 24, 16), fill='#1a222d')
    for x0, c in ((11, '#33425a'), (12, '#33425a'), (15, '#26323f')): d.line((x0, 15, x0 + 8, 7), fill=c)
    d.rectangle((1, 7, 3, 14), fill='#1e1f22'); d.line((1, 7, 1, 14), fill='#3b3e42'); d.point((4, 9), fill='#1e1f22')
    d.rectangle((22, 20, 25, 21), fill='#4a4c4e'); d.line((22, 20, 25, 20), fill='#7a7c7e')
    d.rectangle((9, 20, 18, 26), fill='#f2f2ec', outline=seam)
    d.line((31, 9, 31, 27), fill='#8f9396'); d.line((32, 9, 32, 27), fill='#c8c8c0'); d.point((31, 8), fill='#5c5e60'); d.point((31, 28), fill='#5c5e60')
    for x in range(w):
        for y in (36, 37, 38): put(px, x, y, C(('#d2d0c4', '#c2bfb1', '#a9a594')[y - 36]))
        if x % 7 in (1, 2, 5): put(px, x, 35, C('#d2d0c4'))
    d.rectangle((1, 30, 6, 36), fill='#2a2b2d'); d.line((1, 32, 6, 32), fill='#6a6c6e'); d.line((1, 36, 6, 36), fill='#6a6c6e')
    disc(px, w, h, WHEELS[0], 40.2, 9.6, C('#8e8e86')); disc(px, w, h, WHEELS[0], 40.2, 8.6, C('#131315'))
    return im


def cab_front():
    """The cab's front: the marker lamps, the windscreen and its wipers, the grille between the headlamps with their indicators, the bumper and a blank plate."""
    _, h, w = CAB; im = paint(w, h, WHITE, 8402); d = ImageDraw.Draw(im)
    d.line((0, 0, w, 0), fill='#f4f4ee'); d.line((0, 0, 0, h), fill='#f0f0e9'); d.line((w - 1, 1, w - 1, h), fill='#c9c9c0')
    for x in (12, 18, 25, 31): d.line((x, 1, x + 1, 1), fill='#e68c28')
    d.rectangle((2, 3, 42, 18), fill='#4a5058'); d.rectangle((3, 4, 41, 17), fill='#1a222d')
    for x0, c in ((6, '#33425a'), (7, '#33425a'), (11, '#26323f'), (27, '#2b384a')): d.line((x0, 15, x0 + 10, 5), fill=c)
    for x0 in (8, 24):
        d.line((x0, 17, x0 + 11, 13), fill='#0c0e12')
    d.line((2, 19, 42, 19), fill='#f0f0e9'); d.line((2, 21, 42, 21), fill='#bdbdb4')
    d.rectangle((14, 23, 30, 31), fill='#26282a')
    for y in (24, 26, 28, 30): d.line((15, y, 29, y), fill='#5b5f63')
    for x0 in (3, 34):
        d.rectangle((x0, 23, x0 + 7, 28), fill='#4a4c4e'); d.rectangle((x0 + 1, 24, x0 + 6, 27), fill='#f2ecce'); d.rectangle((x0 + 2, 24, x0 + 3, 25), fill='#fffdf0')
        d.rectangle((x0 + 1, 30, x0 + 6, 31), fill='#e89628'); d.line((x0 + 1, 31, x0 + 6, 31), fill='#b8701a')
    d.rectangle((0, 33, w - 1, h - 1), fill='#34363a'); d.line((0, 33, w - 1, 33), fill='#5a5d61'); d.line((0, h - 1, w - 1, h - 1), fill='#202124')
    d.rectangle((15, 34, 29, 37), fill='#ece8d6'); d.line((15, 37, 29, 37), fill='#c4bfa9')
    return im


def cab_roof():
    w, _, h = CAB; im = paint(h, w, WHITE, 8404); d = ImageDraw.Draw(im)
    d.rectangle((0, 0, h - 1, w - 1), outline='#c9c9c0'); d.rectangle((14, 14, 30, 26), fill='#dadad1', outline='#a9a9a0'); d.line((15, 15, 29, 15), fill='#f4f4ee')
    return im


def ribbed(im, across, along, first=12, apart=12):
    """The body's panels: every twelve pixels a rib, lit on one side and in shadow on the other."""
    px = im.load(); n = first
    while n < along - 6:
        for k in range(across):
            for j, by in ((0, 16), (1, -14)):
                x, y = (n + j, k) if im.width == along else (k, n + j); put(px, x, y, lift(GREEN, by))
        n += apart
    return im


def body_side():
    """The body's side: ribbed panels between a top and a bottom rail, a reflective band of slanting red and yellow, an arch over each of the rear wheels, and
    the dirt they throw up. The upper part of each wheel is drawn in its arch, for the wheel's own side lies level with the body's."""
    w, h, _ = BODY; im = ribbed(paint(w, h, GREEN, 8406), h, w); px = im.load(); d = ImageDraw.Draw(im)
    for y, by in ((0, 30), (1, 14), (2, -24), (43, 14), (44, -6), (45, -14), (46, -26)):
        for x in range(w): put(px, x, y, lift(GREEN, by))
    for x, by in ((0, 14), (1, -14), (w - 2, 14), (w - 1, -20)):
        for y in range(2, 43): put(px, x, y, lift(GREEN, by))
    for x in range(6, w - 4, 6):
        if x % 12:
            for y in (5, 40): put(px, x, y, lift(GREEN, 24))
    for y in range(28, 32):
        for x in range(2, w - 2): put(px, x, y, stripes(x, y, C('#e0c03a'), C('#c03228')))
    r = random.Random(8407); dirt = mix(GREEN, C('#4a3e2e'), .55)
    for x in range(38, 92):
        high = r.choice((0, 2, 3, 5, 6)) if x % 2 else r.choice((1, 2, 4))
        for y in range(43 - high, 47): put(px, x, y, dirt if y < 43 else mix(px[x, y][:3], C('#4a3e2e'), .5))
    wheel = truck_wheel()
    for cx in WHEELS[1:]:
        disc(px, w, h, cx, 48.4, 9.8, lift(GREEN, -30)); disc(px, w, h, cx, 48.4, 8.8, C('#0f0f11'))
        im.alpha_composite(wheel.crop((0, 0, 16, 7)), (round(cx - 8), 40))
    return im


def body_top():
    w, _, h = BODY; im = ribbed(paint(h, w, GREEN, 8408), h, w); d = ImageDraw.Draw(im); edge = lift(GREEN, 18)
    d.line((0, 0, 0, w), fill=edge); d.line((h - 1, 0, h - 1, w), fill=edge); d.line((1, 0, 1, w), fill=lift(GREEN, -16)); d.line((h - 2, 0, h - 2, w), fill=lift(GREEN, -16))
    return im


def body_end():
    """The body's two ends, of which only the strip over the cab and the one over the hopper are seen."""
    _, h, w = BODY; im = paint(w, h, GREEN, 8409); d = ImageDraw.Draw(im)
    d.rectangle((0, 0, w - 1, h - 1), outline=lift(GREEN, -20)); d.line((0, 0, w - 1, 0), fill=lift(GREEN, 30)); d.line((1, 1, w - 2, 1), fill=lift(GREEN, 14)); d.line((1, 2, w - 2, 2), fill=lift(GREEN, -24))
    return im


def hopper_rear():
    """The hopper from behind: its mouth with the packer's blade hanging in the dark, the tailgate's edge striped, the lift's two arms with the comb between
    them, and the rear lamps, amber over red."""
    _, h, w = HOPPER; im = paint(w, h, STEEL_GRAY, 8410); px = im.load(); d = ImageDraw.Draw(im)
    for y in range(h):
        for x in range(w):
            if x < 3 or x >= w - 3 or y < 3: put(px, x, y, hazard(min(x, w - 1 - x, w // 2 - 1), y))
    d.line((3, 3, w - 4, 3), fill='#8d9193')
    d.rectangle((6, 5, w - 7, 21), fill='#0e0e10')
    d.rectangle((6, 5, w - 7, 11), fill='#5b5f62'); d.line((6, 5, w - 7, 5), fill='#787c7f'); d.line((6, 12, w - 7, 12), fill='#a4a8aa'); d.line((6, 13, w - 7, 13), fill='#3a3d3f')
    d.line((6, 22, w - 7, 22), fill='#a4a8aa')
    d.rectangle((8, 26, w - 9, 28), fill='#7f8385'); d.line((8, 26, w - 9, 26), fill='#a4a8aa'); d.line((8, 28, w - 9, 28), fill='#55595b')
    for x in range(16, w - 16, 3): d.line((x, 24, x, 25), fill='#8d9193')
    for x0 in (10, w - 14):
        d.rectangle((x0, 20, x0 + 3, h - 1), fill='#969a9c'); d.line((x0, 20, x0, h - 1), fill='#bec2c4'); d.line((x0 + 3, 20, x0 + 3, h - 1), fill='#6c7072')
    for x0 in (4, w - 8):
        d.rectangle((x0, 24, x0 + 3, 26), fill='#e89628'); d.line((x0, 24, x0 + 3, 24), fill='#f6bc5c')
        d.rectangle((x0, 28, x0 + 3, 32), fill='#be221e'); d.line((x0, 28, x0 + 3, 28), fill='#e4564c')
    for x in range(3, w - 3):
        if not (10 <= x < 14 or w - 14 <= x < w - 10): put(px, x, h - 1, C('#4c5052')); put(px, x, h - 2, C('#5b5f61'))
    return im


def hopper_side():
    """The hopper's side: steel, the packer's ram slanting up it, and the stripes at the tailgate's edge."""
    w, h, _ = HOPPER; im = paint(w, h, STEEL_GRAY, 8412); px = im.load(); d = ImageDraw.Draw(im)
    d.line((0, 0, w - 1, 0), fill='#9a9ea0'); d.line((0, 1, w - 1, 1), fill='#83878a'); d.line((0, h - 2, w - 1, h - 2), fill='#5b5f61'); d.line((0, h - 1, w - 1, h - 1), fill='#4c5052')
    d.line((0, 0, 0, h - 1), fill='#585c5e')
    for k, c in ((0, '#c8ccce'), (1, '#a4a8aa'), (2, '#a4a8aa'), (3, '#55595b')):
        for i in range(20): d.point((3 + i // 2 + k, 28 - i), fill=c)
    d.rectangle((2, 28, 7, 31), fill='#55595b'); d.rectangle((3, 29, 6, 30), fill='#83878a')
    d.rectangle((12, 6, 17, 9), fill='#55595b'); d.rectangle((13, 7, 16, 8), fill='#83878a')
    for y in range(h):
        for x in range(w - 3, w): put(px, x, y, hazard(x, y))
    return im


def hopper_top():
    w, _, h = HOPPER; im = paint(h, w, STEEL_GRAY, 8413); px = im.load(); d = ImageDraw.Draw(im)
    d.line((0, 0, 0, w), fill='#83878a'); d.line((h - 1, 0, h - 1, w), fill='#83878a'); d.line((0, 7, h - 1, 7), fill='#585c5e'); d.line((0, 8, h - 1, 8), fill='#83878a')
    for y in range(w - 3, w):
        for x in range(h): put(px, x, y, hazard(x, y))
    return im


def truck_wheel():
    """A wheel from its side, clear outside the tire: the tire, the rim lit from above, the hub and its nuts."""
    return art("""
        .....kkkkkk.....
        ...kkttttttkk...
        ..kttttttttttk..
        .ktttthhhhttttk.
        .kttthrrrrhtttk.
        kttthrrrrrrstttk
        ktthrrrnnrrrsttk
        ktthrrnccnrrsttk
        ktthrrnccnrrsttk
        ktthrrrnnrrrsttk
        kttthrrrrrrstttk
        .ktttsrrrrstttk.
        .kttttssssttttk.
        ..kttttttttttk..
        ...kkttttttkk...
        .....kkkkkk.....""", {'k': '#151516', 't': '#212123', 'h': '#abadaf', 'r': '#8e9092', 's': '#66686a', 'n': '#5a5c5e', 'c': '#3a3c3e'})


def chassis():
    """The frame under the truck: a dark rail along each side, and its underside."""
    im = even(16, 16, '#1c1d1f', 8414); d = ImageDraw.Draw(im)
    d.line((0, 0, 15, 0), fill='#3a3d40'); d.line((0, 1, 15, 1), fill='#292b2d'); d.line((0, 2, 15, 2), fill='#17181a')
    return im


# The bin lift on the curb side: a comb on a hinge bar, two legs and a foot bar; between its teeth and its legs one sees the hopper behind it.
COMB = {'h': '#b4b8ba', 'b': '#8c9092', 'd': '#6a6e70', 'k': '#3a3c3e'}
things('truck_lift', 32, face=art("""
    hb..hb..hb..hb..
    bd..bd..bd..bd..
    hhhhhhhhhhhhhhhh
    bbbbbbbbbbbbbbbb
    dddddddddddddddd
    kkkkkkkkkkkkkkkk
    .hbd........hbd.
    .hbd........hbd.
    .hbd........hbd.
    hhhhhhhhhhhhhhhh
    dddddddddddddddd""", COMB), end=art("""
    hbbd
    hbbd
    hhhh
    bbbb
    dddd
    kkkk
    hbbd
    hbbd
    hbbd
    hhhh
    dddd""", COMB), top=art('\n'.join(['hbbb', 'dddd', '....', '....'] * 4), COMB))
things('truck_beacon', side=art("""
    yyyyyy
    oywwyo
    oywwyo
    oywwyo
    kkkkkk""", {'y': '#ffc446', 'o': '#e08a16', 'w': '#ffe29a', 'k': '#b0660c'}), top=art("""
    oyyyyo
    ywwwwy
    ywwwwy
    ywwwwy
    ywwwwy
    oyyyyo""", {'y': '#ffc446', 'o': '#e08a16', 'w': '#ffe29a'}))


def panel_body():
    """The body's paint at the edges of a panel."""
    return paint(16, 16, GREEN, 8418)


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
             'tarmac_line': (tarmac_line, 3), 'paving': (paving, 4), 'path_tiles': (path_tiles, 3), 'porch_tiles': (porch_tiles, 3), 'alley_setts': (alley_setts, 4),
             'arch_brick': (arch_brick, 4), 'arch_dark': (arch_dark, 2), 'arch_fade': (arch_fade, 3), 'shutter': (shutter, 3),
             'scrub': (scrub, 4), 'privet': (privet, 3), 'parapet': (parapet, 3), 'ballast': (ballast, 3)}
RENDER_TYPE = {'arch_fade': 'minecraft:translucent', 'scrub': 'minecraft:cutout', 'privet': 'minecraft:cutout'}
ROOFS = ('slate', 'roof_tile')
# 0.4.843: how often each look is laid; what is not named here has looks of equal weight. They had all been laid alike, so that the same crack, patch or bar of
# rust stood in every third or fourth square.
WEIGHTS = {'brick_red': [12, 12, 2, 1], 'brick_stock': [12, 12, 2, 1], 'render': [36, 1, 1, 1], 'pebbledash': [8, 8, 8, 1], 'stone_band': [6, 6, 1],
           'slate': [12, 12, 1, 1], 'roof_tile': [12, 12, 1, 1], 'tarmac': [36, 1, 1, 1], 'tarmac_line': [6, 2, 2], 'paving': [28, 1, 1, 2],
           'path_tiles': [12, 2, 1], 'porch_tiles': [12, 2, 1], 'alley_setts': [8, 8, 2, 1], 'arch_brick': [10, 10, 1, 1], 'shutter': [16, 1, 1], 'parapet': [8, 8, 1], 'kerb': [6, 6, 1]}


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
        'coping': coping(), 'flaunch': flaunch(), 'chimney_pot': chimney_pot(), 'cowl': cowl(), 'galvanized': galvanized(),
        'bulkhead_body': bulkhead_body(), 'council_notice': council_notice(), 'cable_tie': cable_tie(), 'alley_notice': alley_notice(),
        'truck_cab_side': framed(cab_side()), 'truck_cab_front': framed(cab_front()), 'truck_cab_roof': framed(cab_roof()), 'truck_body_side': framed(body_side()),
        'truck_body_top': framed(body_top()), 'truck_body_end': framed(body_end()), 'truck_hopper_rear': framed(hopper_rear()), 'truck_hopper_side': framed(hopper_side()),
        'truck_hopper_top': framed(hopper_top()), 'truck_wheel': truck_wheel(), 'truck_tread': tread(8421), 'truck_chassis': chassis(), 'panel_body': panel_body(),
        'bin_tread': tread(8422, '#141414'),
    }.items()})
    for name, fn in KEEPSAKES.items(): out[f'item/{name}.png'] = fn()
    return out


def textures():
    out = {T + name + '.png': things_.image() for name, things_ in SHEETS.items()}
    out.update({T + 'shell.png': shell(), T + 'lamp_metal.png': lamp_metal(), T + 'window_dark.png': window(0), T + 'window_lit.png': window(1),
                T + 'window_open.png': window_open(), T + 'panel_shut.png': panel(0), T + 'panel_open.png': panel(1)})
    new = new_textures(); assert not set(new) & set(out), sorted(set(new) & set(out)); out.update(new)
    return out


# ------------------------------------------------------------------------------------------------ models
def el(a, b, faces, rot=None):
    """A piece from a to b. A face names its texture, and takes of it, at the game's own place, a patch as large as itself; or (texture, the name of a drawing on
    that texture's sheet), a `!` before the name turning it half round; or (texture, uv). Any of the last two may bring extra face keys."""
    fs = {}
    for f, t in faces.items():
        name, at, *extra = t if isinstance(t, tuple) else (t, redrawn._where(a, b, f))
        fs[f] = {'texture': '#' + name, **({'drawing': at} if isinstance(at, str) else {'uv': list(at)}), **(extra[0] if extra else {})}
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
    for e in elements:
        for side, face in e['faces'].items():
            if 'drawing' in face:
                page = SHEETS[textures_[face['texture'][1:]][len(NS + T):]]
                e['faces'][side] = {'texture': face['texture'], 'uv': page.uv(face['drawing'], *redrawn.size_of(e['from'], e['to'], side), False),
                                    **{k: v for k, v in face.items() if k not in ('texture', 'drawing')}}
    return {'parent': 'minecraft:block/block', 'render_type': render_type, 'textures': textures_, 'elements': elements}


def every(t):
    return {s: t for s in ALL}


def round_(t, top=None):
    """The four sides of a thin upright (see upright()), and its two ends."""
    return {**{s: (t, 'side') for s in SIDES}, **({'up': (t, top), 'down': (t, top)} if top else {})}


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
                parts.append(el((1, 0, -1.5), (15, 1, 3), {'north': ('band', (1, 14, 15, 15)), 'up': ('band', (1, 0, 15, 4.5)),
                                                           'east': ('band', (0, 14, 4.5, 15)), 'west': ('band', (0, 14, 4.5, 15))}))
            else:
                parts.append(el((2, 14, 0), (14, 16, 3), {'north': ('reveal', (2, 0, 14, 2)), 'down': ('door', (2, 0, 14, 3)), 'east': 'reveal', 'west': 'reveal'}))
            out[M + f'door_{design}_{half}.json'] = model(tex(door=T + leaf, reveal=T + 'reveal', band=T + 'stone_band_0'), parts)
    for n in range(1, 8):
        out[M + f'number_{n}_0.json'] = model(tex(plaque=T + f'number_{n}'), [
            el((4, 3, 15.5), (12, 13, 16), {'north': ('plaque', (4, 3, 12, 13)), 'east': ('plaque', (4, 3, 4.5, 13)),
                                             'west': ('plaque', (11.5, 3, 12, 13)), 'up': ('plaque', (4, 3, 12, 3.5)), 'down': ('plaque', (4, 12.5, 12, 13))})])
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
        el((6, 0, 6), (10, 16, 10), round_('post')), el((5.5, 14.5, 5.5), (10.5, 16, 10.5), every(('post', 'block'))),
        el((5.5, 0, 5.5), (10.5, 1.5, 10.5), every(('post', 'block')))])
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
            parts.append(el((x0, 2, z0), (x1, top, z1), {**{s: ('pot', (3, 16 - top, 3 + x1 - x0, 14)) for s in SIDES}, 'up': ('pot_top', 'six' if x1 - x0 == 6 else 'five')}))
        if stage == 2:
            parts.append(el((4, 13, 4), (12, 16, 12), {**{s: ('cowl', (4, 0, 12, 3)) for s in SIDES}, 'up': 'cowl', 'down': 'cowl'}))
        out[M + f'chimney_pot_{stage}.json'] = model(tex(flaunch=T + 'flaunch', pot=T + 'chimney_pot', pot_top=T + 'pot_top', cowl=T + 'cowl'), parts)
    for stage in range(3):
        parts = []
        if stage == 0:
            parts += [el((6.5, 0, 13), (9.5, 16, 16), round_('pipe')), el((6, 7, 12.5), (10, 8, 16), every(('pipe', 'socket')))]
        if stage == 1:
            parts += [el((6.5, 0, 13), (9.5, 10, 16), round_('pipe')), el((5, 10, 11), (11, 16, 16), every(('pipe', 'head')))]
        if stage == 2:
            parts += [el((6.5, 2, 13), (9.5, 16, 16), round_('pipe')),
                      el((6.5, 0, 10), (9.5, 2, 16), {**{s: ('pipe', 'shoe') for s in SIDES}, 'up': ('pipe', 'head'), 'down': ('pipe', 'head')})]
        out[M + f'downpipe_{stage}.json'] = model(tex(pipe=T + 'downpipe'), parts)
    out[M + 'satellite_dish_0.json'] = model(tex(dish=T + 'dish', back=T + 'dish_back', metal=T + 'galvanized'), [
        el((7, 4, 14), (9, 12, 16), every('metal')), el((7.5, 8, 7), (8.5, 9, 14), every('metal')),
        el((2, 3, 6), (14, 15, 6.5), {'north': ('dish', 'front'), 'south': ('back', 'back'), **{s: ('back', 'back') for s in ('east', 'west', 'up', 'down')}},
           rot={'origin': [8, 9, 6.25], 'axis': 'x', 'angle': 22.5}),
        el((7.5, 5, 1), (8.5, 6, 6), every('metal')), el((6.5, 4.5, 0), (9.5, 7, 2), every('metal'))])
    out[M + 'recycling_crate_0.json'] = model(tex(side=T + 'crate_side', top=T + 'crate_top'), [
        el((2, 0, 3), (14, 7, 13), {'north': ('side', 'long'), 'south': ('side', 'long'), 'east': ('side', 'end'), 'west': ('side', 'end'), 'up': ('top', 'top'), 'down': ('side', 'under')})])
    for stage in range(3):
        parts = [el((4, 0, 4), (12, 5, 12), {**{s: ('pot', 'body') for s in SIDES}, 'up': ('soil', 'top'), 'down': ('pot', 'under')}),
                 el((3.5, 5, 3.5), (12.5, 6.5, 12.5), {**{s: ('pot', 'rim') for s in SIDES}, 'up': ('soil', 'top'), 'down': ('soil', 'top')})]
        parts.append(el((1, 6.5, 8), (15, 16, 8), {'north': ('plant', 'plant'), 'south': ('plant', 'plant')},
                        rot={'origin': [8, 8, 8], 'axis': 'y', 'angle': 45}))
        parts.append(el((8, 6.5, 1), (8, 16, 15), {'east': ('plant', 'plant'), 'west': ('plant', 'plant')},
                        rot={'origin': [8, 8, 8], 'axis': 'y', 'angle': 45}))
        out[M + f'plant_pot_{stage}.json'] = model(tex(pot=T + 'pot_side', soil=T + 'soil', plant=T + f'plant_{stage}'), parts)
    out[M + 'lamp_post_0.json'] = model(tex(column=T + 'lamp_column'), [el((6.5, 0, 6.5), (9.5, 16, 9.5), round_('column', 'top'))])
    out[M + 'lamp_post_1.json'] = model(tex(column=T + 'lamp_column', base=T + 'lamp_base'), [
        el((5.5, 0, 5.5), (10.5, 10, 10.5), {'north': ('base', 'hatch'), **{s: ('base', 'side') for s in ('south', 'east', 'west')}, 'up': ('base', 'top'), 'down': ('base', 'top')}),
        el((6.5, 10, 6.5), (9.5, 16, 9.5), round_('column'))])
    out[M + 'lamp_head_0.json'] = model(tex(column=T + 'lamp_column', housing=T + 'sodium_housing', glow=T + 'sodium_head'), [
        el((6.5, 0, 6.5), (9.5, 7, 9.5), {**round_('column'), 'up': ('column', 'top')}),
        el((7, 5.5, -2), (9, 7.5, 6.5), {'north': ('column', 'top'), 'east': ('column', 'arm'), 'west': ('column', 'arm'), 'up': ('column', 'side'), 'down': ('column', 'side')}),
        el((5, 4, -9), (11, 6.5, -1), {**{s: ('housing', 'side') for s in SIDES}, 'up': ('housing', 'top')}),
        el((5.5, 3, -8.5), (10.5, 4, -1.5), {**{s: ('glow', 'side', {**GLOW}) for s in SIDES}, 'down': ('glow', 'lens', {**GLOW})})])
    out[M + 'bulkhead_0.json'] = model(tex(body=T + 'bulkhead_body', glass=T + 'bulkhead'), [
        el((4, 4, 13), (12, 12, 16), {'north': ('glass', 'front', {**GLOW}), 'east': 'body', 'west': 'body', 'up': 'body', 'down': 'body'})])
    out[M + 'cable_tie_notice_0.json'] = model(tex(column=T + 'lamp_column', notice=T + 'council_notice', tie=T + 'cable_tie'), [
        el((6.5, 0, 6.5), (9.5, 16, 9.5), round_('column', 'top')),
        el((4, 3, 6), (12, 15, 6.5), {'north': ('notice', (4, 2, 12, 14)), 'east': ('notice', (11, 2, 11.5, 14)), 'west': ('notice', (4, 2, 4.5, 14)),
                                      'up': ('notice', (4, 2, 12, 2.5)), 'down': ('notice', (4, 13, 12, 13.5))}),
        el((6.3, 12.5, 5.8), (9.7, 13, 9.7), every('tie')), el((6.3, 5, 5.8), (9.7, 5.5, 9.7), every('tie'))])
    out[M + 'wall_notice_0.json'] = model(tex(notice=T + 'alley_notice'), [
        el((3, 2, 15.6), (13, 15, 16), {'north': ('notice', (3, 1, 13, 14)), 'east': ('notice', (12, 1, 12.4, 14)), 'west': ('notice', (3, 1, 3.4, 14)),
                                        'up': ('notice', (3, 1, 13, 1.4)), 'down': ('notice', (3, 13, 13, 13.4))})])

    # The truck's parts, each a whole block that its display stretches to the part's size; a block's north is the truck's nose, and its east the curb side.
    def whole(name, wide, high, mirrored=False):
        im = pictures[T + name + '.png']; u, v = round(wide * 16 / im.width, 4), round(high * 16 / im.height, 4)
        return (u, 0, 0, v) if mirrored else (0, 0, u, v)
    pictures = new_textures(); under = ('under', (0, 4, 16, 16)); (cl, ch, cw), (bl, bh, bw), (hl, hh, hw) = CAB, BODY, HOPPER
    out[M + 'truck_cab_0.json'] = model(tex(side=T + 'truck_cab_side', front=T + 'truck_cab_front', roof=T + 'truck_cab_roof', under=T + 'truck_chassis'), [
        el((0, 0, 0), (16, 16, 16), {'north': ('front', whole('truck_cab_front', cw, ch)), 'east': ('side', whole('truck_cab_side', cl, ch, True)),
                                     'west': ('side', whole('truck_cab_side', cl, ch)), 'south': ('roof', whole('truck_cab_roof', cw, cl)),
                                     'up': ('roof', whole('truck_cab_roof', cw, cl)), 'down': under})])
    out[M + 'truck_body_0.json'] = model(tex(side=T + 'truck_body_side', top=T + 'truck_body_top', end=T + 'truck_body_end', under=T + 'truck_chassis'), [
        el((0, 0, 0), (16, 16, 16), {'north': ('end', whole('truck_body_end', bw, bh)), 'south': ('end', whole('truck_body_end', bw, bh)),
                                     'east': ('side', whole('truck_body_side', bl, bh, True)), 'west': ('side', whole('truck_body_side', bl, bh)),
                                     'up': ('top', whole('truck_body_top', bw, bl)), 'down': under})])
    out[M + 'truck_hopper_0.json'] = model(tex(rear=T + 'truck_hopper_rear', side=T + 'truck_hopper_side', top=T + 'truck_hopper_top', end=T + 'truck_body_end', under=T + 'truck_chassis'), [
        el((0, 0, 0), (16, 16, 16), {'north': ('end', whole('truck_body_end', bw, bh)), 'south': ('rear', whole('truck_hopper_rear', hw, hh)),
                                     'east': ('side', whole('truck_hopper_side', hl, hh, True)), 'west': ('side', whole('truck_hopper_side', hl, hh)),
                                     'up': ('top', whole('truck_hopper_top', hw, hl)), 'down': under})])
    wheel = [el((2.5, 0, 0), (13.5, 16, 16), {'east': 'wheel', 'west': 'wheel'})]
    for angle in (0, 22.5, 45, -22.5):
        e = el((3, 2.35, 2.35), (13, 13.65, 13.65), {s: ('tread', (0, 0, 4, 11)) for s in ('north', 'south', 'up', 'down')})
        if angle: e['rotation'] = {'origin': [8, 8, 8], 'axis': 'x', 'angle': angle}
        wheel.append(e)
    out[M + 'truck_wheel_0.json'] = model(tex(wheel=T + 'truck_wheel', tread=T + 'truck_tread'), wheel)
    out[M + 'truck_chassis_0.json'] = model(tex(steel=T + 'truck_chassis'), [
        el((0, 0, 0), (16, 16, 16), {**{s: ('steel', (0, 0, 16, 3)) for s in SIDES}, 'up': ('steel', (0, 4, 16, 16)), 'down': ('steel', (0, 4, 16, 16))})])
    lift_ = SHEETS['truck_lift']; face, end, top = lift_.uv('face', 16, 11, False), lift_.uv('end', 4, 11, False), lift_.uv('top', 4, 16, False)
    out[M + 'truck_lift_0.json'] = model(tex(steel=T + 'truck_lift'), [
        el((0, 0, 0), (16, 16, 16), {'east': ('steel', face), 'west': ('steel', face), 'north': ('steel', end), 'south': ('steel', end), 'up': ('steel', top), 'down': ('steel', top)})])
    lens = SHEETS['truck_beacon']; side, top = lens.uv('side', 6, 5, False), lens.uv('top', 6, 6, False)
    out[M + 'truck_beacon_0.json'] = model(tex(lens=T + 'truck_beacon'), [
        el((0, 0, 0), (16, 16, 16), {**{s: ('lens', side, {**GLOW}) for s in SIDES}, 'up': ('lens', top, {**GLOW}), 'down': ('lens', top, {**GLOW})})])
    # The keepsakes.
    for name in KEEPSAKES: out[f'models/item/{name}.json'] = {'parent': 'minecraft:item/generated', 'textures': {'layer0': NS + f'item/{name}'}}
    return out


def models():
    out = {}; M = 'models/block/night_collection/'
    wheel = {'east': ('wheel', (.25, .25, 2.75, 2.75)), 'west': ('wheel', (.25, .25, 2.75, 2.75)), 'north': 'tread', 'south': 'tread', 'up': 'tread', 'down': 'tread'}
    side = ('side', 'side')
    out[M + 'bin_0.json'] = model(tex(side=T + 'bin_side', front=T + 'bin_front', lid=T + 'bin_lid', wheel=T + 'wheel', tread=T + 'bin_tread'), [
        el((3, 1, 3), (13, 15, 13.5), {'north': ('front', 'front'), 'south': side, 'east': side, 'west': side, 'down': ('lid', 'top')}),
        el((2.5, 15, 2.5), (13.5, 16, 14), {**{s: ('lid', 'edge') for s in SIDES}, 'up': ('lid', 'top'), 'down': ('lid', 'top')}),
        el((2, 0, 12), (3, 2.5, 14.5), wheel), el((13, 0, 12), (14, 2.5, 14.5), wheel), el((3, 1, 13), (13, 2, 14), every('tread')),
        el((4, 13, 13.5), (12, 14.5, 15), every(('lid', 'grip')))])
    out[M + 'bag_0.json'] = model(tex(bag=T + 'bag'), [
        el((3, 0, 3), (13, 8, 13), {'north': ('bag', 'front'), 'south': ('bag', 'front'), 'east': ('bag', 'side'), 'west': ('bag', 'side'), 'up': ('bag', 'top'), 'down': ('bag', 'top')}),
        el((5, 8, 5), (11, 10, 11), {**{s: ('bag', 'neck') for s in SIDES}, 'up': ('bag', 'gathered'), 'down': ('bag', 'gathered')}),
        el((7, 10, 7), (9, 12, 9), every(('bag', 'knot')))])
    out[M + 'microwave_0.json'] = model(tex(front=T + 'microwave_front', body=T + 'microwave'), [
        el((2, 0, 4), (14, 8, 13), {'north': ('front', 'front'), 'south': ('body', 'back'), 'east': ('body', 'side'), 'west': ('body', 'vents'), 'up': ('body', 'top'), 'down': ('body', 'top')})])
    out[M + 'carpet_0.json'] = model(tex(side=T + 'carpet_side', end=T + 'carpet_end'), [
        el((0, 0, 5.5), (16, 5, 10.5), {'north': ('side', 'long'), 'south': ('side', 'long'), 'up': ('side', 'top'), 'down': ('side', 'long'), 'east': ('end', 'end'), 'west': ('end', 'end')})])
    out[M + 'lamp_0.json'] = model(tex(shade=T + 'shade', brass=T + 'brass'), [
        el((5, 0, 5), (11, 1, 11), {**{s: ('brass', 'edge') for s in SIDES}, 'up': ('brass', 'foot'), 'down': ('brass', 'foot')}),
        el((7.5, 1, 7.5), (8.5, 11, 8.5), {s: ('brass', 'stem') for s in SIDES}),
        el((4, 11, 4), (12, 16, 12), {**{s: ('shade', 'side') for s in SIDES}, 'down': ('shade', 'under')})])
    out[M + 'car_seat_0.json'] = model(tex(fabric=T + 'fabric', shell=T + 'shell'), [
        el((3, 0, 3), (13, 3, 14), every('shell')), el((4, 3, 4), (12, 5, 11), {'north': ('fabric', 'edge'), 'up': ('fabric', 'cushion')}),
        el((3, 3, 11), (13, 11, 14), {'north': ('fabric', 'back'), 'south': 'shell', 'east': 'shell', 'west': 'shell', 'up': 'shell', 'down': 'shell'}),
        el((3, 3, 3), (4, 7, 11), every('shell')), el((12, 3, 3), (13, 7, 11), every('shell'))])
    out[M + 'plates_0.json'] = model(tex(box=T + 'cardboard', top=T + 'plates_top'), [
        el((3, 0, 3), (13, 8, 13), {**{s: ('box', 'side') for s in SIDES}, 'up': ('top', 'top'), 'down': ('box', 'under')})])
    out[M + 'heater_0.json'] = model(tex(front=T + 'grille', body=T + 'heater'), [
        el((4, 0, 5), (12, 9, 11), {'north': ('front', 'front'), 'south': ('body', 'back'), 'east': ('body', 'side'), 'west': ('body', 'side'), 'up': ('body', 'top'), 'down': ('body', 'top')})])
    for i, glass in enumerate(('porch_off', 'porch_on')):
        out[M + f'porch_light_{i}.json'] = model(tex(glass=T + glass, metal=T + 'lamp_metal'), [
            el((7, 6, 14), (9, 8, 16), every('metal')),
            el((6, 4, 12), (10, 10, 14), {'north': ('glass', 'front'), 'south': ('glass', 'front'), 'east': ('glass', 'side'), 'west': ('glass', 'side'), 'up': 'metal', 'down': ('glass', 'under')}),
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
    """Every picture up to sixteen times up, on a checker so the clear parts show, each with its name."""
    items = sorted(textures().items(), key=lambda kv: (kv[0].startswith('item/'), kv[0]))
    cols, cw, label = 8, 272, 14; rows = []; row = []
    for k, im in items:
        row.append((k, im))
        if len(row) == cols: rows.append(row); row = []
    if row: rows.append(row)
    up = lambda im: 256 // max(im.size); heights = [max(im.size[1] * up(im) for _, im in r) + label + 10 for r in rows]
    out = Image.new('RGB', (cols * cw, sum(heights) + 10), (30, 30, 34)); d = ImageDraw.Draw(out); y = 5
    for r, h in zip(rows, heights):
        for c, (k, im) in enumerate(r):
            big = im.resize((im.size[0] * up(im), im.size[1] * up(im)), Image.NEAREST); x = c * cw + 8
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

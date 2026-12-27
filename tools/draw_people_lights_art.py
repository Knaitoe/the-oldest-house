"""After the People Lights Have Gone Off (0.4.253): the house Stan built for his daughter and her husband, at night.

Draws, in native Minecraft pixels from fixed seeds: ten materials (the foyer's large tiles, the kitchen's and bathroom's smaller ones,
the living room's oak boards, the bedroom's and study's carpet, the plaster, the high-gloss trim, the lap siding, the asphalt
shingles, the garage's concrete and the driveway), and every fitting of the people_fitting block, its models facing north and turned
by its facing: the wheelchair (facing the way its sitter would, footrests to the front, the seat's top at eight pixels); the newel
post; the bathroom mirror hung where Stan put it and lowered where she can see herself; Mark's work case; the photograph in the
foyer; the loft's rail; the old air mattress, a quarter of it to a cell, with their pillows and without; Stan's folded offer; the wall phone; the cards, squared and dealt; the grab rail; and
the hall runner laid and rolled up. 0.4.817 (the reader is Mark) adds the unfinished house's plywood and sawdust, the chicken bucket
standing, standing at the edge and on its side, the drinks with straws, the streaks on the night's tile, the newel without its finial,
and the rolled runner carried on a shoulder. 0.4.818 furnishes the house with pieces drawn for it alone, in its own palette (honey oak,
warm white enamel, speckled laminate, chrome, the couple's muted blues and greens): the stair's banister and the loft's balustrade,
the newel redrawn to meet the rail; the kitchen's counters, sink, range, fridge, wall cabinets, hood, table and chairs; the moving
boxes; the bathrooms' toilet, vanity, tub, towel bar and mat; the bedroom's bed, nightstands and dresser; the living room's sofa,
coffee table, television and floor lamp; the hanging lights; the foyer's coat hooks and shoe bench; the study's desk, chair and
bookcase; the garage's workbench, shelving, water heater and sump; his sedan and Stan's pickup, each in a front and a rear half;
and the invisible filler for the cells they and the bed cover. The plaster is plain painted drywall and the plywood real sheathing.
Writes the models and block states, the carried things' item models (the case, the folded spare chair, the runner), and the
blocks' names. The review's art pass adds the house from outside (siding, shingle and board variants picked by position, the
poured foundation, corner boards, fascia, soffit, the shingle roof's stairs and slab, double-hung windows with their reveals and
shutters, the gutter and downspout, the porch lantern, the garage door), the ceilings and the two-faced floors, both baths' own
floors, wall tile and fixtures, the bedroom's furnishings, the garage's raw drywall, joists, poured ramp and bulb, and the skins of
the other and of the deer. --check verifies everything.
"""
from pathlib import Path
import argparse
import json
import flicker
import looks
import math
import random
import tile_marks
from PIL import Image
from redrawn import Sheet, art, flat, in_slot, size_of

ROOT = Path(__file__).resolve().parents[1]
A = ROOT / 'src/main/resources/assets/the_oldest_house'
NS = 'the_oldest_house:'
P = NS + 'block/people/'


def rgb(c):
    c = c.lstrip('#')
    return tuple(int(c[i:i + 2], 16) for i in (0, 2, 4))


def shade(c, k, a=255):
    r, g, b = rgb(c) if isinstance(c, str) else c[:3]
    return (max(0, min(255, r + k)), max(0, min(255, g + k)), max(0, min(255, b + k)), a)


def new(base=None, seed=0, spread=4):
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    if base:
        rnd = random.Random(seed); px = im.load()
        for y in range(16):
            for x in range(16):
                px[x, y] = shade(base, rnd.randint(-spread, spread))
    return im


def fill(im, x0, y0, x1, y1, colour, a=255):
    px = im.load()
    for y in range(max(0, y0), min(16, y1)):
        for x in range(max(0, x0), min(16, x1)):
            px[x, y] = shade(colour, 0, a)


def dot(im, x, y, colour, a=255):
    if 0 <= x < 16 and 0 <= y < 16:
        im.putpixel((x, y), shade(colour, 0, a))


def frame(im, x0, y0, x1, y1, colour):
    for x in range(x0, x1):
        dot(im, x, y0, colour); dot(im, x, y1 - 1, colour)
    for y in range(y0, y1):
        dot(im, x0, y, colour); dot(im, x1 - 1, y, colour)


# ------------------------------------------------------------------------------------------------ fronts at the size of their faces
# 0.4.846: a thing's own front (a label, a screen, a wheel) was sixteen pixels square and squeezed whole onto a face of six or ten, which drew it two to
# eight times as fine as the wall behind it. Each is drawn at the size of every face it goes on now, a pixel of the picture to a pixel of the model, side
# by side on the picture of its name. FRONTS says where they lie: a face that asks for the whole picture is given the drawing of its own size.
FRONTS = {}
FULL, MIRROR = [0, 0, 16, 16], [16, 0, 0, 16]


def fronts(name, *drawings, size=16, **named):
    """A picture made of drawings, each called by its size (or by the name it is given), and its place in FRONTS."""
    sheet = FRONTS[name] = Sheet(name, size)
    for key, im in [(f'{im.width}x{im.height}', im) for im in drawings] + list(named.items()):
        sheet.put(key, im)
    return sheet.image()


def on(name, w, h, key=None, dx=0, dy=0):
    """The uv of a face w by h on a drawing: the one of its name, or the one drawn for a face of that size."""
    return FRONTS[name].uv((key or f'{math.ceil(w - .01)}x{math.ceil(h - .01)}', dx, dy), w, h, False)


def anywhere(name, w, h):
    """The uv of a face that has no drawing of its own: a patch as large as the face, on the drawing called 'plain' or else on the smallest it fits on."""
    pictures = FRONTS[name].pictures
    keys = [k for k, im in pictures.items() if im.width >= w - .01 and im.height >= h - .01]
    assert keys, (name, w, h)
    return on(name, w, h, 'plain' if 'plain' in keys else min(keys, key=lambda k: (pictures[k].width * pictures[k].height, k)))


def put(im, spots, color):
    for x, y in spots:
        im.putpixel((x, y), shade(color, 0))
    return im


# ------------------------------------------------------------------------------------------------ materials
def tiles(size, base, grout, seed, spread=3):
    # Square tiles with a grout line; each tile its own slight shade, as fired tiles are.
    im = Image.new('RGBA', (16, 16)); px = im.load(); rnd = random.Random(seed)
    tone = {(tx, ty): rnd.randint(-6, 6) for tx in range(16 // size) for ty in range(16 // size)}
    for y in range(16):
        for x in range(16):
            if x % size == size - 1 or y % size == size - 1:
                px[x, y] = shade(grout, rnd.randint(-2, 2))
            else:
                px[x, y] = shade(base, tone[(x // size, y // size)] + rnd.randint(-spread, spread))
    return im


def boards(base='#b88a54', seed=2530):
    im = new(base=base, seed=seed, spread=4); rnd = random.Random(seed + 1)
    for y in (3, 7, 11, 15):
        for x in range(16):
            dot(im, x, y, shade(base, -38)[:3])
    for row, x in enumerate((5, 12, 2, 9)):
        for dy in range(3):
            dot(im, x, row * 4 + dy, shade(base, -30)[:3])
    for _ in range(10):
        y = rnd.randrange(16)
        if y % 4 != 3:
            x = rnd.randrange(14)
            dot(im, x, y, shade(base, -14)[:3]); dot(im, x + 1, y, shade(base, -14)[:3])
    return im


def carpet():
    # 0.4.843: the flecks lie evenly apart and the picture is laid in all four turns; thrown down by chance they had made the same dashes in every block.
    base = '#8a8478'
    im = new(base=base, seed=2532, spread=5)
    for n, (x, y) in enumerate(tile_marks.strewn(random.Random(2533), 28, 2)):
        dot(im, x, y, shade(base, -12 if n % 2 else 9)[:3])
    return im


def siding():
    # Lap siding: each course shades from its lit top edge to the shadow under the next. 0.4.843: the boards are long; one of the four courses has a butt joint in
    # a block, not all four, which had cut the wall into short pieces.
    base = '#9aa2a6'
    im = new(base=base, seed=2534, spread=2)
    for course in range(4):
        y0 = course * 4
        for x in range(16):
            dot(im, x, y0, shade(base, 10)[:3]); dot(im, x, y0 + 3, shade(base, -30)[:3]); dot(im, x, y0 + 2, shade(base, -10)[:3])
    for dy in range(3):
        dot(im, 4, dy, shade(base, -18)[:3])
    return im


def shingle():
    return shingle_var(2535)


def concrete(base, seed, look=0):
    # Poured concrete. In further looks it has cracked, or a car has stood on it and dripped.
    im = new(base=base, seed=seed, spread=5); rnd = random.Random(seed + 1)
    for _ in range(18):
        dot(im, rnd.randrange(16), rnd.randrange(16), shade(base, rnd.choice([-9, 7]))[:3])
    if look in (1, 2):
        im = looks.crack(im, ((4, 2), (3, 11))[look - 1], ((0, 1), (1, -1))[look - 1], (11, 9)[look - 1], seed + look, -30)
    elif look:
        im = looks.spot(im, (8, 8), 2.8, seed + look, '#34322f', .5)
    return im


def sawdust(look=0):
    # Sawdust over concrete: a pale yellow with no seams, evenly speckled with darker curls and the odd pale chip.
    base = '#d8c68e'
    im = new(base=base, seed=2572 + 40 * look, spread=4)
    for n, (x, y) in enumerate(tile_marks.strewn(random.Random(2573 + 40 * look), 32, 2)):
        dot(im, x, y, shade(base, (-22, 13, -14, -9)[n % 4])[:3])
        if n % 5 == 0:
            dot(im, (x + 1) % 16, y, shade(base, -12)[:3])
    return im


def materials():
    m = {}
    m['tile_large'] = tiles(8, '#c9a882', '#8a7a68', 2536)
    m['tile_small'] = tiles(4, '#e4e2da', '#a8a69e', 2537, 2)
    m['boards'] = boards()
    m['carpet'] = carpet()
    m['plaster'] = plaster_wall()
    trim = new(base='#f2f0ea', seed=2539, spread=1)
    for x in range(16):
        dot(trim, x, 2, '#ffffff'); dot(trim, x, 13, '#cfccc4'); dot(trim, x, 14, '#c4c0b8')
    m['trim'] = trim
    m['siding'] = siding()
    m['shingle'] = shingle()
    m['concrete'] = concrete('#8e8c88', 2540)
    m['drive'] = concrete('#5c5a58', 2542)
    m['plywood'] = plywood_sheet()
    m['sawdust'] = sawdust()
    return m


# ------------------------------------------------------------------------------------------------ fittings
def wheel_face():
    # The big wheel seen from the side: a black tire, the push rim inside it, spokes to the hub; clear outside the circle and between the spokes.
    return fronts('wheel', art("""
        ...ttttt...
        .ttrrrrrtt.
        .tr.....rt.
        tr.s...s.rt
        tr..s.s..rt
        tr...h...rt
        tr..s.s..rt
        tr.s...s.rt
        .tr.....rt.
        .ttrrrrrtt.
        ...ttttt...""", {'t': '#1c1c1e', 'r': '#a4a6aa', 's': '#85878c', 'h': '#4a4c50'}))


def caster_face():
    return fronts('caster', art("ttt\ntgt\nttt", {'t': '#1c1c1e', 'g': '#6a6c70'}))


def mirror_glass():
    im = new(base='#b4c2c8', seed=2550, spread=2)
    for i in range(16):
        for d in (0, 1):
            dot(im, i + d - 4, 15 - i, '#e8f0f2')
        dot(im, i + 5, 15 - i, '#d4e0e4')
    frame(im, 0, 0, 16, 16, '#d8d4c8')
    return im


def case_side():
    im = new(base='#2a2624', seed=2551, spread=3)
    for x in range(16):
        dot(im, x, 2, '#3a3532'); dot(im, x, 13, '#1c1918')
    for x in (3, 12):
        fill(im, x, 4, x + 2, 7, '#b89850'); dot(im, x, 6, '#7a6230')
    return im


def photograph():
    # A wedding photograph: two of them on a step, a door behind, a dark frame. Pixels, not a face.
    im = new(base='#3a2c22', seed=2552, spread=2)
    fill(im, 3, 3, 13, 13, '#c8c2b0')
    fill(im, 3, 3, 13, 7, '#9aa8b0')
    fill(im, 5, 4, 8, 9, '#6a5a4a')
    fill(im, 4, 10, 12, 13, '#a8a090')
    fill(im, 6, 6, 8, 12, '#2a2a30'); dot(im, 6, 5, '#d2a888'); dot(im, 7, 5, '#d2a888'); dot(im, 6, 4, '#3a2a20'); dot(im, 7, 4, '#3a2a20')
    fill(im, 9, 7, 12, 12, '#f2f0ea'); dot(im, 9, 6, '#c89878'); dot(im, 10, 6, '#c89878'); fill(im, 9, 5, 11, 6, '#6a4a30')
    return im


# 0.4.830: an air mattress for two, four cells of it: its channels run from their heads to their feet, each one lit along its middle and
# dark down its sides, and half a one at either edge of a cell makes a whole one with the cell beside it. It was one dark-striped tile
# with a pale corner, laid twice.
AIRBED = '#5a6e88'


def mattress():
    im = new(base=AIRBED, seed=2553, spread=2)
    for x, k in enumerate((10, 6, -6, -26, -26, -8, 3, 10, 10, 3, -8, -26, -26, -6, 6, 10)):
        for y in range(16):
            dot(im, x, y, shade(im.getpixel((x, y)), k)[:3])
    return im


def mattress_side():
    return new(base=shade(AIRBED, -26)[:3], seed=2554, spread=2)


def mattress_pillow():
    # An old pillow in its ticking: cream, with thin blue lines along it.
    base = '#e2dccb'
    im = new(base=base, seed=2555, spread=2)
    for x in (1, 5, 10, 14):
        for y in range(16):
            dot(im, x, y, '#a3aebb')
    return im


def offer():
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    fill(im, 4, 3, 12, 13, '#f2eee2')
    for x in range(4, 12):
        dot(im, x, 8, '#c8c2b4')
    for y in (4, 6, 10):
        for x in range(5, 10 + (y % 3)):
            dot(im, x, y, '#3a3a52')
    dot(im, 10, 11, '#3a3a52'); dot(im, 9, 11, '#3a3a52')
    return im


def cards(dealt):
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    back, face, red, black = '#7a2a2e', '#f4f2ec', '#b42a2a', '#1e1e22'
    if not dealt:
        fill(im, 6, 5, 11, 12, back); frame(im, 6, 5, 11, 12, '#e8e4d8')
        return im
    # Two hands face down, a discard face up, the deck between.
    for x0, y0 in ((2, 1), (4, 1), (2, 12), (4, 12)):
        fill(im, x0, y0, x0 + 3, y0 + 3, back); frame(im, x0, y0, x0 + 3, y0 + 3, '#e8e4d8')
    fill(im, 6, 6, 9, 10, back); frame(im, 6, 6, 9, 10, '#e8e4d8')
    fill(im, 10, 6, 13, 10, face); dot(im, 11, 7, red); dot(im, 11, 8, red)
    fill(im, 11, 10, 14, 14, face); dot(im, 12, 11, black)
    return im


def phone_body():
    im = new(base='#d8ccb0', seed=2554, spread=2)
    fill(im, 5, 9, 11, 14, '#c4b898')
    for y in (10, 12):
        for x in (6, 8, 10):
            dot(im, x, y, '#6a6250')
    return im


def runner(rolled):
    base, border, figure = '#6a3a3a', '#2e3a4e', '#c8a870'
    if rolled:
        im = new(base=base, seed=2556, spread=3)
        for x in range(0, 16, 4):
            for y in range(16):
                dot(im, x, y, border)
        return im
    im = new(base=base, seed=2555, spread=4)
    fill(im, 0, 0, 2, 16, border); fill(im, 14, 0, 16, 16, border)
    for y in range(16):
        dot(im, 2, y, figure); dot(im, 13, y, figure)
    for y in range(1, 16, 8):
        for d in range(4):
            dot(im, 8 - d, y + d, figure); dot(im, 7 + d, y + d, figure); dot(im, 8 - d, y + 6 - d, figure); dot(im, 7 + d, y + 6 - d, figure)
    return im


def runner_end():
    # The rolled runner seen from its end, the winding dark between the turns of red: lying on the floor, and carried.
    red = {'r': '#6a3a3a', 'd': '#4a2a2a'}
    return fronts('runner_end', art("""
        rrrrr
        rdddr
        rdrdr
        rdrrr
        rdddd""", red), art("""
        rrrr
        rddr
        rdrr
        rddd""", red))


def bucket_side():
    # A fried chicken bucket: red and white stripes, a grease stain low down.
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for x in range(16):
        fill(im, x, 0, x + 1, 16, '#c8242a' if (x // 2) % 2 == 0 else '#f0ece0')
    for y in (0, 15):
        for x in range(16):
            dot(im, x, y, '#a81c22')
    for x, y in ((3, 12), (4, 12), (4, 13), (5, 13), (10, 11), (11, 12)):
        dot(im, x, y, '#b8a070')
    return im


def bucket_inside():
    # Looking in: greasy paper, two chicken bones, and the car's lighter.
    return fronts('bucket_in', art("""
        eeeeeeee
        ebbbbbbe
        ebWbbkke
        ebbWbgke
        eBbbWkke
        eWWWBbbe
        ebbBbbbe
        eeeeeeee""", {'e': '#7d6a44', 'b': '#9a8458', 'B': '#867148', 'W': '#efe6d2', 'k': '#1e1e24', 'g': '#b4b6ba'}))


def cup():
    # A clear plastic drink, half full of something dark, the lid's rim at the top; and the lid from above.
    ink = {'L': '#e8f0f2', 'l': '#d2dfe2', 'h': '#eef4f6', 'c': '#c4d4d8', 's': '#adbfc4', 'g': '#a98a78', 'w': '#8a5a3a', 'b': '#6a3a22', 'd': '#54301c'}
    return fronts('cup', art("""
        LLLLLL
        hcccch
        hccccs
        gwwwwd
        gbbbbd
        gbbbbd
        gbbbbd""", ink), lid=art("""
        LLLLLL
        LllllL
        LllllL
        LllllL
        LllllL
        LLLLLs""", ink))


def straw():
    im = new(base='#d83a3a', seed=2577, spread=2)
    for y in range(0, 16, 4):
        for x in range(16):
            dot(im, x, y, '#f4f0ec'); dot(im, x, y + 1, '#f4f0ec')
    return im


def streak(rubbed):
    # Blood on tile: dark red where her thighs dragged, thinner and browner where a hand rubbed it larger.
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0)); rnd = random.Random(2578 + rubbed)
    for y in range(16):
        for x in range(16):
            core = 4 <= x < 12 if not rubbed else 1 <= x < 15
            edge = 2 <= x < 14 if not rubbed else True
            if core or (edge and rnd.random() < .5):
                im.putpixel((x, y), shade('#5a1414' if core else '#7a2a1e', rnd.randint(-10, 10)))
    if rubbed:
        for _ in range(26):
            dot(im, rnd.randrange(16), rnd.randrange(16), '#8a4a3a')
    return im


# ------------------------------------------------------------------------------------------------ the house's own furnishings
# The house's own furniture, drawn for it alone: honey oak cabinets and trim, warm white enamel, a speckled laminate counter, chrome
# taps, the couple's things in muted blues and greens, the moving boxes, his dark green sedan and Stan's faded pickup.
OAK, OAK_DK, STAIN = '#b07a44', '#7e522c', '#4a2e1e'
ENAMEL, PORCELAIN, LAMINATE = '#eee8dc', '#f2f0ea', '#d3ccbc'
CHROME, BRASS, MARKER = '#c8ccd0', '#c09a4e', '#1e1a1a'
CARD, TAPE = '#a87a48', '#d6b878'
QUILT, SOFA = '#5c7290', '#6a7c62'
CAR, TRUCK = '#27463a', '#a8906a'


def line(im, x0, y0, x1, y1, color):
    n = max(abs(x1 - x0), abs(y1 - y0), 1)
    for i in range(n + 1):
        dot(im, round(x0 + (x1 - x0) * i / n), round(y0 + (y1 - y0) * i / n), color)


def grid(palette, rows):
    """A picture drawn pixel by pixel, one character a pixel; '.' is clear."""
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(rows):
        assert len(row) == 16, row
        for x, ch in enumerate(row):
            if ch != '.':
                dot(im, x, y, palette[ch])
    return im


def solid(color, seed, spread=3):
    return new(base=color, seed=seed, spread=spread)


def grain(base, seed, spread=3, lines=6, vertical=False):
    # Wood: a soft noise and the grain running along it in broken darker streaks, a lighter fleck here and there.
    im = new(base=base, seed=seed, spread=spread); rnd = random.Random(seed + 1)
    for _ in range(lines):
        a = rnd.randrange(16); wob = rnd.choice([-1, 0, 0, 1])
        for b in range(16):
            if rnd.random() < .7:
                x, y = (a, b) if vertical else (b, a)
                dot(im, x, y, shade(base, -10)[:3])
            if rnd.random() < .12:
                a = max(0, min(15, a + wob))
    for _ in range(4):
        dot(im, rnd.randrange(16), rnd.randrange(16), shade(base, 10)[:3])
    return im


def bevel(im, x0, y0, x1, y1, light, dark):
    # A raised edge: lit along its top and left, in shadow along its bottom and right.
    for x in range(x0, x1):
        dot(im, x, y0, light); dot(im, x, y1 - 1, dark)
    for y in range(y0, y1):
        dot(im, x0, y, light); dot(im, x1 - 1, y, dark)


def plaster_wall():
    # Plain painted drywall: a warm off-white, almost flat, a very soft roll of the paint and nothing else.
    base = '#e9e3d7'
    im = Image.new('RGBA', (16, 16)); px = im.load(); rnd = random.Random(2580)
    for y in range(16):
        for x in range(16):
            roll = round(1.2 * math.sin((x + 2 * y) * math.pi / 8) + .8 * math.cos((3 * x - y) * math.pi / 8))
            px[x, y] = shade(base, roll + rnd.choice([-1, 0, 0, 0, 1]))
    return im


def plywood_sheet(look=0):
    # Plywood sheathing: a pale yellow-tan face peeled from the log, so its grain swirls in wide loops; the one seam where two sheets butt.
    # 0.4.840: the log is another in each look, and only a sheet here and there has the knot patch or the mill's faint stamp.
    # 0.4.843: the stamp is two short lines of print too small to read; it had read as two letters.
    base = '#d9bf8a'
    im = Image.new('RGBA', (16, 16)); px = im.load(); rnd = random.Random(2581 + 40 * look)
    cx, cy, wide, tall, slope = ((5, 22, .7, 1.6, .15), (11, -7, .65, 1.5, -.1), (3, 24, .8, 1.3, .05), (12, 21, .6, 1.7, -.2), (6, -6, .75, 1.4, .12))[look]
    for y in range(16):
        for x in range(16):
            ring = math.sin(math.hypot((x - cx) * wide, (y - cy) * tall) * 1.3 + x * slope)
            k = -14 if ring > .75 else (-6 if ring > .35 else 2)
            px[x, y] = shade(base, k + rnd.randint(-2, 2))
    if look == 3:
        for x, y in ((9, 5), (10, 5), (11, 5), (9, 6), (10, 6), (11, 6), (12, 6), (10, 7), (11, 7)):
            dot(im, x, y, '#b0905a')
        dot(im, 10, 6, '#8a6a3a'); dot(im, 11, 6, '#97764a')
    if look == 4:
        im = tile_marks.drawn(im, (2, 9), ('ss sts s', '        ', 'tss s   '), {'s': rgb('#bea47a'), 't': rgb('#c9b081')}); px = im.load()
    for y in range(16):
        dot(im, 15, y, '#a88c5a')
    return im


# ---------------------------------------------------------------------------- kitchen
def laminate():
    im = new(base=LAMINATE, seed=3001, spread=2); rnd = random.Random(3002)
    for _ in range(34):
        dot(im, rnd.randrange(16), rnd.randrange(16), rnd.choice(['#b8b0a0', '#e4ded2', '#a89e8e', '#c8c0ae']))
    return im


def lam_edge():
    # The counter's front edge: the laminate wrapped over, with a thin oak strip at its foot.
    im = new(base='#c9c1b0', seed=3003, spread=2)
    for y in range(16):
        if y % 4 == 3:
            for x in range(16):
                dot(im, x, y, '#9a7048')
    return im


def cabinet(doors):
    # A cabinet front in honey oak: a face frame, raised-panel doors (two) or three drawers, small chrome pulls; drawn for the face at
    # y 1.5 to 14 (rows 2 to 14.5 of the picture).
    im = grain(OAK, 3010 + doors, lines=5)
    light, dark, panel = shade(OAK, 22)[:3], shade(OAK, -34)[:3], shade(OAK, -12)[:3]
    if doors:
        for x0, x1 in ((1, 8), (8, 15)):
            bevel(im, x0, 3, x1 - (1 if x0 == 1 else 0), 14, light, dark)
        for x0, x1 in ((3, 6), (10, 13)):
            frame(im, x0, 5, x1, 12, panel)
            for y in range(5, 12):
                dot(im, x1 - 1, y, shade(OAK, 14)[:3])
        for y in range(3, 14):
            dot(im, 7, y, '#3e2816')
        for y in (5, 6):
            dot(im, 6, y, CHROME); dot(im, 9, y, CHROME)
    else:
        for y0, y1 in ((3, 6), (7, 10), (11, 14)):
            bevel(im, 1, y0, 15, y1, light, dark)
            dot(im, 7, (y0 + y1) // 2, CHROME); dot(im, 8, (y0 + y1) // 2, CHROME)
    for x in range(16):
        dot(im, x, 2, shade(OAK, 8)[:3])
    return im


def upper_doors():
    # The wall cabinet's two doors, rows 2 to 14, the bottom rail lit by the room below it.
    im = grain(OAK, 3013, lines=5)
    light, dark, panel = shade(OAK, 22)[:3], shade(OAK, -34)[:3], shade(OAK, -12)[:3]
    for x0, x1 in ((1, 8), (8, 15)):
        bevel(im, x0, 2, x1 - (1 if x0 == 1 else 0), 13, light, dark)
    for x0, x1 in ((3, 6), (10, 13)):
        frame(im, x0, 4, x1, 11, panel)
    for y in range(2, 13):
        dot(im, 7, y, '#3e2816')
    for y in (10, 11):
        dot(im, 6, y, CHROME); dot(im, 9, y, CHROME)
    for x in range(16):
        dot(im, x, 13, shade(OAK, 30)[:3])
    return im


def kick():
    return new(base='#2a221c', seed=3014, spread=2)


def stainless(seed=3015, base='#b4b8bc'):
    im = new(base=base, seed=seed, spread=2); rnd = random.Random(seed + 1)
    for _ in range(6):
        y = rnd.randrange(16); x = rnd.randrange(10)
        for d in range(rnd.randrange(3, 7)):
            dot(im, x + d, y, shade(base, 14)[:3])
    return im


def basin_floor():
    # Looking down into one half of the sink: the steel's bottom in the shadow of its walls, the drain in the middle.
    return fronts('basin', art("""
        dddddd
        dsssss
        dsgggs
        dsgkgs
        dsgggs
        dsssss
        dsssss
        dSSSSS""", {'d': '#6d7276', 's': '#8b9094', 'S': '#a3a8ac', 'g': '#5c6064', 'k': '#2a2c2e'}))


def range_front():
    # The electric range's front: the cooktop's edge, the oven door with its dark window and a chrome bar handle, the storage drawer.
    im = new(base=ENAMEL, seed=3020, spread=2)
    for x in range(16):
        dot(im, x, 1, '#d8d2c6')
    frame(im, 1, 3, 15, 12, '#cfc8ba')
    for x in range(2, 14):
        dot(im, x, 4, CHROME); dot(im, x, 5, '#8a8e92')
    fill(im, 3, 7, 13, 11, '#242426')
    frame(im, 3, 7, 13, 11, '#4a4a4e')
    dot(im, 4, 8, '#6a6e78'); dot(im, 5, 8, '#5a5e66')
    frame(im, 1, 13, 15, 15, '#cfc8ba')
    for x in range(16):
        dot(im, x, 15, '#2a2622')
    return im


def range_top():
    # Four black coil burners in chrome drip pans, the big ones front left and back right.
    im = new(base=ENAMEL, seed=3021, spread=2)
    for cx, cy, big in ((4, 4, 0), (11.5, 4, 1), (4, 11.5, 1), (11.5, 11.5, 0)):
        rp = 3.6 if big else 3.0
        for y in range(16):
            for x in range(16):
                r = math.hypot(x + .5 - cx, y + .5 - cy)
                if r < rp:
                    c = '#b8bcc0'
                    if (1.0 < r < 1.6) or (2.1 < r < 2.7) or (big and 3.0 < r < 3.4):
                        c = '#1e1e20'
                    dot(im, x, y, c)
    return im


def range_panel():
    # The back panel, rows 11 to 16: a chrome trim, four knobs and the green clock between them.
    im = new(base=ENAMEL, seed=3022, spread=2)
    for x in range(16):
        dot(im, x, 11, CHROME)
    for x in (1, 4, 11, 14):
        dot(im, x, 13, '#2a2a2c'); dot(im, x, 14, '#2a2a2c')
        dot(im, x, 12, '#8a8e92')
    fill(im, 6, 13, 10, 15, '#1a1c1a')
    for x in (6, 7, 9):
        dot(im, x, 13, '#5adc6a')
    return im


def fridge_door():
    # The fridge's enamel doors, a soft sheen down the left edge and a shadow down the right.
    im = new(base=ENAMEL, seed=3023, spread=1)
    for y in range(16):
        dot(im, 0, y, '#fbf8f0'); dot(im, 1, y, '#f6f2ea'); dot(im, 15, y, '#d4cec2')
    return im


def fridge_seam():
    # Behind the doors: the dark gap between them and the kick grille.
    im = new(base='#3a3836', seed=3024, spread=2)
    for y in range(0, 16, 2):
        for x in range(16):
            dot(im, x, y, '#24221f')
    return im


def calendar():
    # A bank's free calendar: a picture of a lake and mountains, the month's days below, one ringed in red.
    return fronts('calendar', art("""
        RRRRRR
        smssms
        mmmmmm
        gllllg
        wwwwww
        wkwkwk
        wkwRwk""", {'R': '#c83a32', 's': '#9ab8d0', 'm': '#6a7a8a', 'l': '#3a5a8a', 'g': '#4a7a5a', 'w': '#f4f0e6', 'k': '#a8a294'}))


def hood_front():
    im = new(base='#ece6da', seed=3026, spread=2)
    for x in range(16):
        dot(im, x, 0, '#f8f4ec')
    return im


def grille():
    im = new(base='#3a3a3c', seed=3027, spread=2)
    for y in range(16):
        for x in range(16):
            if (x + y) % 2 == 0:
                dot(im, x, y, '#1e1e20')
    return im


def magazine():
    # A home magazine on the coffee table: a masthead, a picture of somebody's kitchen, a line of cover type.
    return fronts('magazine', art("""
        RRRRR
        RwwwR
        ccccc
        cbbtt
        cbbtt
        wkkkw""", {'R': '#b83a3a', 'w': '#f0ebe0', 'c': '#e8e2d2', 't': '#c8a878', 'b': '#7a5a3a', 'k': '#6a6a70'}), plain=flat(6, 1, '#e4dfd4', 1, 1))


# ---------------------------------------------------------------------------- moving boxes
# 0.4.846: each box's face showed the whole of a sixteen pixel picture, down to a face of seven by five. A face is a window of its own size on the picture now,
# the tape in its middle (see taped), and only the word on a box is finer than the board, as on a sign, so that it can be read.
def corrugated(seed, base=CARD):
    # Brown corrugated board: the flutes show as faint vertical stripes under the liner, a scuff or two.
    im = new(base=base, seed=seed, spread=3); rnd = random.Random(seed + 1)
    for x in range(0, 16, 3):
        for y in range(16):
            dot(im, x, y, shade(base, -6)[:3])
    for _ in range(5):
        dot(im, rnd.randrange(16), rnd.randrange(16), shade(base, -18)[:3])
    return im


def tape_down(im, rows=2):
    # The tape run over the top and down the side, its lower edge a shade darker.
    for x, k in ((7, 6), (8, -10)):
        for y in range(rows):
            dot(im, x, y, shade(TAPE, k)[:3])
        dot(im, x, rows, shade(TAPE, k - 22)[:3])
    return im


def card_face(seed):
    return tape_down(corrugated(seed))


LETTERS = {'A': '.#.|#.#|###|#.#|#.#', 'B': '##.|#.#|##.|#.#|##.', 'C': '.##|#..|#..|#..|.##', 'E': '###|#..|##.|#..|###', 'H': '#.#|#.#|###|#.#|#.#',
           'I': '#|#|#|#|#', 'K': '#.#|#.#|##.|#.#|#.#', 'N': '#..#|##.#|#.##|#..#|#..#', 'O': '.#.|#.#|#.#|#.#|.#.', 'S': '.##|#..|.#.|..#|##.', 'T': '###|.#.|.#.|.#.|.#.'}


def marked(seed, word, y):
    # A box's face with its room written on it in black marker: three dots of the pen to one of the board, each letter a little above or below the last.
    im = card_face(seed).resize((48, 48), Image.NEAREST); rnd = random.Random(seed + 7)
    x = (48 - sum(LETTERS[c].index('|') + 1 for c in word) + 1) // 2; ink = shade(MARKER, 0)
    for i, c in enumerate(word):
        rows = LETTERS[c].split('|'); hop = rnd.choice((0, 0, 1, -1)) if i else 0
        for gy, row in enumerate(rows):
            for gx, cell in enumerate(row):
                if cell == '#':
                    im.putpixel((x + gx, 3 * y + gy + hop), ink)
        x += len(rows[0]) + 1
    return im


def card_side():
    # An end of the box: the hole a hand goes through, its lower edge lit.
    im = corrugated(3039)
    for x in range(6, 10):
        dot(im, x, 2, '#4e3318'); dot(im, x, 3, shade(CARD, 16)[:3])
    return im


def card_top():
    # The box's top: the two flaps meeting down the middle under a run of tape.
    im = corrugated(3031)
    for y in range(16):
        dot(im, 7, y, shade(TAPE, 6)[:3]); dot(im, 8, y, shade(TAPE, -10)[:3])
    return im


def taped(w, h):
    """A face w by h of a moving box: a window on its picture, on whole pixels, with the picture's middle (the tape, or the hand hole) in its middle."""
    x = math.floor(8 - w / 2)
    return [x, 0, x + w, h]


def card_cut():
    # A cut edge of the board: liner, the wavy flute, liner.
    im = new(base=shade(CARD, 14)[:3], seed=3032, spread=2)
    for x in range(16):
        for y in range(16):
            if (x + (y % 2)) % 2 == 0:
                dot(im, x, y, shade(CARD, -26)[:3])
    return im


def card_inside():
    return corrugated(3033, base='#8a6038')


def poster():
    # A rolled poster, the print showing on its outside, a rubber band round it.
    im = new(base='#ece6d8', seed=3034, spread=2)
    for y in range(16):
        for x in range(16):
            if (x + y * 3) % 11 < 3:
                dot(im, x, y, '#3a5a7a' if y < 8 else '#c8783a')
    for x in range(16):
        dot(im, x, 9, '#b83a3a')
    return im


def newsprint():
    im = new(base='#c8c4b8', seed=3035, spread=4)
    for y in range(1, 16, 2):
        for x in range(16):
            if (x * 7 + y) % 5:
                dot(im, x, y, '#8a8880')
    return im


# ---------------------------------------------------------------------------- bathrooms, bedroom, living room
def porcelain(seed=3040):
    return new(base=PORCELAIN, seed=seed, spread=1)


def toilet_seat():
    # Looking down on the seat: a white oval ring, the bowl's water inside it, clear outside.
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y in range(16):
        for x in range(16):
            r = math.hypot((x + .5 - 8) / 4.5, (y + .5 - 6.75) / 4.75)
            if r <= 1.0:
                if r > .66:
                    dot(im, x, y, '#f6f4ee' if y < 6 else '#e4e0d6')
                elif r > .52:
                    dot(im, x, y, '#c8c4ba')
                else:
                    dot(im, x, y, '#a8bcc4' if r < .34 else '#d4dcdc')
    return im


def marble_top():
    # The vanity's cultured marble: cream with a faint vein, the oval basin molded into it, the drain.
    base = '#e8dcc4'
    im = new(base=base, seed=3041, spread=2)
    line(im, 0, 3, 5, 1, '#d4c4a6'); line(im, 10, 15, 15, 12, '#d4c4a6')
    for y in range(16):
        for x in range(16):
            r = math.hypot((x + .5 - 8) / 5, (y + .5 - 8) / 4)
            if r <= 1:
                dot(im, x, y, shade(base, -int(26 * (1 - r)) - 6)[:3] if r < .92 else '#c8b89a')
    dot(im, 7, 8, '#6a6258'); dot(im, 8, 8, '#6a6258')
    return im


def marble():
    im = new(base='#e8dcc4', seed=3042, spread=2)
    line(im, 0, 12, 15, 9, '#d4c4a6')
    return im


def tub_inside():
    im = new(base='#e2ddd2', seed=3043, spread=2)
    return im


def towel():
    # A soft blue bath towel in terry loops, a woven band and its fringe at the bottom; mapped by the towel's own place on the wall.
    base = '#86a2bc'
    im = new(base=base, seed=3044, spread=5)
    for x in range(16):
        dot(im, x, 11, '#d8e2ea'); dot(im, x, 12, '#5a7896')
        if x % 2 == 0:
            dot(im, x, 13, '#6a86a2')
    return im


def bath_mat():
    base = '#7f9a7a'
    im = new(base=base, seed=3045, spread=6)
    frame(im, 0, 0, 16, 16, '#6a8466')
    for y in range(2, 14, 3):
        for x in range(2, 14):
            if (x + y) % 3 == 0:
                dot(im, x, y, '#94ae8e')
    return im


def quilt():
    # Her mother's wedding quilt: muted blue squares, every other one a shade lighter, stitched along their seams.
    im = Image.new('RGBA', (16, 16)); px = im.load(); rnd = random.Random(3046)
    for y in range(16):
        for x in range(16):
            sq = ((x // 4) + (y // 4)) % 2
            c = shade(QUILT, (10 if sq else 0) + rnd.randint(-3, 3))
            if x % 4 == 3 or y % 4 == 3:
                c = shade(QUILT, -16)
            px[x, y] = c
    for y in range(1, 16, 4):
        for x in range(1, 16, 4):
            dot(im, x, y, '#a8b8cc')
    return im


def sheet():
    return new(base='#efece4', seed=3047, spread=2)


def pillow():
    im = new(base='#eae6dc', seed=3048, spread=2)
    frame(im, 0, 0, 16, 16, '#d2ccbe')
    return im


def drawer_front(rows, base=OAK, pull=BRASS, seed=3050, top=0):
    # Drawers in a row of fronts, each with its pull, edges lit above and shadowed below.
    im = grain(base, seed, lines=5)
    light, dark = shade(base, 22)[:3], shade(base, -34)[:3]
    for y0, y1, split in rows:
        if split:
            bevel(im, 1, y0, 8, y1, light, dark); bevel(im, 8, y0, 15, y1, light, dark)
            for x in (4, 11):
                dot(im, x, (y0 + y1) // 2, pull)
        else:
            bevel(im, 1, y0, 15, y1, light, dark)
            for x in (7, 8):
                dot(im, x, (y0 + y1) // 2, pull)
    return im


def stand_front():
    # The nightstand's front, rows 4 to 16: one drawer, the open shelf under it in shadow with a paperback lying in it.
    im = drawer_front([(5, 9, False)], seed=3049)
    fill(im, 1, 10, 15, 15, '#3a2818')
    fill(im, 3, 13, 10, 15, '#5a6a7a'); fill(im, 3, 13, 10, 14, '#e8e0cc')
    return im


def lamp_shade(lit):
    # A pleated fabric shade: warm gray linen, or glowing with the bulb behind it, brightest in the middle.
    base = '#fff0c0' if lit else '#b8afa0'
    im = new(base=base, seed=3051 + lit, spread=2)
    for x in range(0, 16, 2):
        for y in range(16):
            dot(im, x, y, shade(base, -10 if lit else -12)[:3])
    if lit:
        for y in range(5, 11):
            for x in range(16):
                dot(im, x, y, shade(base, 10)[:3] if x % 2 else shade(base, 2)[:3])
    return im


def ceramic():
    # A lamp's glazed ceramic base, sage green, a gloss highlight running down it.
    im = new(base='#8fa58a', seed=3053, spread=3)
    for y in range(16):
        dot(im, 4, y, '#b4c8ae')
    return im


def sofa_fabric(seed=3054, base=SOFA):
    im = new(base=base, seed=seed, spread=4)
    for y in range(0, 16, 2):
        for x in range(16):
            if (x + y // 2) % 2 == 0:
                dot(im, x, y, shade(base, -6)[:3])
    return im


def sofa_cushion():
    im = sofa_fabric(3055)
    frame(im, 0, 0, 16, 16, shade(SOFA, 14)[:3])
    return im


def tv_bezel():
    # The television's gray-black cabinet: the edge of its front lit along the top, the speaker's slots, the badge and the standby light under the screen;
    # and its sides, with the vents.
    ink = {'L': '#4c4c50', 'b': '#3a3a3e', 'd': '#2e2e31', 'k': '#1e1e20', 'g': '#a4a4a8', 'r': '#c84a3a'}
    return fronts('tv_bezel', art("""
        LLLLLLLLLLLL
        Lkkkkkkkkkkd
        Lkkkkkkkkkkd
        Lkkkkkkkkkkd
        Lkkkkkkkkkkd
        Lkkkkkkkkkkd
        Lkkkkkkkkkkd
        Lkkkkkkkkkkd
        Lkkkkkkkkkkd
        Lkkkkkkkkkkd
        Lbbbbbbbbbbd
        Lbkkkbggbrbd""", ink), plain=art("""
        LLLLLLLLLLLL
        bbbbbbbbbbbd
        bkkkkkkkkkbd
        bbbbbbbbbbbd
        bkkkkkkkkkbd
        bbbbbbbbbbbd
        bkkkkkkkkkbd
        bbbbbbbbbbbd
        bbbbbbbbbbbd
        bbbbbbbbbbbd
        bbbbbbbbbbbd
        dddddddddddd""", ink), size=32)


def tv_screen(on_):
    # The tube's glass: off, a dark gray with the room's window in it; on, the blue-gray glow of a channel gone to the blue screen, lighter in its middle.
    if not on_:
        return fronts('tv_off', art("""
            dddddddddd
            dggggggggd
            dgllmggggd
            dglmgggggd
            dgmggggggd
            dggggggggd
            dggggggggd
            dggggggggd
            dddddddddd""", {'d': '#24282a', 'g': '#2c3032', 'm': '#3e4448', 'l': '#4f565c'}))
    return fronts('tv_on', art("""
        eeeeeeeeee
        ebbbbbbbbe
        ebBBBBBBbe
        ebBBBBBBbe
        ebBBBBBBbe
        ebBBBBBBbe
        ebbbbbbbbe
        ewwwbwwwbe
        eeeeeeeeee""", {'e': '#93abc4', 'b': '#a8c0d8', 'B': '#b9cfe4', 'w': '#e8f0f8'}))


def vcr():
    return fronts('vcr', art("""
        KddddddKK
        KKKKKKgKg""", {'K': '#26262a', 'd': '#0e0e10', 'g': '#5adc6a'}))


def brass(seed=3060):
    im = new(base=BRASS, seed=seed, spread=4)
    for y in range(16):
        dot(im, 5, y, '#e2c27a')
    return im


def glass(lit):
    if lit:
        im = new(base='#fff4cc', seed=3061, spread=2)
        for y in range(4, 12):
            for x in range(16):
                dot(im, x, y, '#fffbe8' if (x + y) % 3 else '#fff6d8')
        return im
    im = new(base='#d8d4c8', seed=3062, spread=2)
    for y in range(16):
        if y % 4 == 1:
            for x in range(16):
                dot(im, x, y, '#e8e4da')
    return im


def parka():
    # His winter parka, dark teal nylon in quilted bands, a zip down the front, the hood's fur ruff at the top; and its back and sides.
    ink = {'f': '#b8a888', 'F': '#cbbb9b', 'b': '#3a5868', 'B': '#456577', 'q': '#264454', 'z': '#b8bcc0', 'Z': '#8a8e92'}
    return fronts('parka', art("""
        fFfFf
        FfffF
        BbzbB
        BbzbB
        qqZqq
        BbzbB
        BbzbB
        qqZqq
        BbzbB
        BbzbB
        qqZqq""", ink), plain=art("""
        bbbbb
        bbbbb
        bBBBb
        bbbbb
        qqqqq
        bBBBb
        bbbbb
        qqqqq
        bBBBb
        bbbbb
        qqqqq""", ink), hood=art("FfF\nfFf", ink))


def cardigan():
    # Her cardigan: cream wool, the opening down its front with four dark buttons, the ribbed hem; and its back and sides.
    ink = {'c': '#c8b898', 'C': '#d6c7a8', 'd': '#a89878', 'k': '#6a4a30', 'r': '#b9a989'}
    return fronts('cardigan', art("""
        cdkdc
        CcdcC
        CckcC
        CcdcC
        CckcC
        CcdcC
        CckcC
        CcdcC
        rrkrr""", ink), plain=art("""
        ccccc
        cCcCc
        cCcCc
        cCcCc
        cCcCc
        cCcCc
        cCcCc
        cCcCc
        rrrrr""", ink))


def scarf():
    im = new(base='#9a4a3e', seed=3065, spread=3)
    for y in range(16):
        if y % 5 in (0, 1):
            for x in range(16):
                dot(im, x, y, '#d8c8a8')
    return im


def shoe(color, seed, sole='#e8e4dc', stripe=None):
    im = new(base=color, seed=seed, spread=3)
    for x in range(16):
        dot(im, x, 14, sole); dot(im, x, 15, sole)
    if stripe:
        line(im, 3, 12, 11, 7, stripe); line(im, 3, 11, 11, 6, stripe)
    return im


def papers():
    return fronts('papers', art("""
        wwwwww
        wkkkkw
        wwwwww
        wkkkyy
        wwwwyy""", {'w': '#f4f2ea', 'k': '#9a9aa0', 'y': '#e8d878'}))


def mug():
    im = new(base='#4a6a8a', seed=3067, spread=2)
    for x in range(16):
        dot(im, x, 6, '#f0ece2'); dot(im, x, 7, '#f0ece2')
    return im


def spines():
    # Book spines in the couple's muted colors, one tall, one short, a bright paperback, the odd title band in gold.
    rnd = random.Random(3068)
    cols = ['#5a6a7a', '#6a5a48', '#7a3a32', '#4a6a5a', '#8a7a5a', '#3a3a4a', '#a89a7a', '#c8a050', '#5a4a5a', '#6a7a62', '#2a3a5a']
    im = Image.new('RGBA', (16, 16)); px = im.load()
    x = 0
    while x < 16:
        w = rnd.choice([1, 1, 2, 2, 2, 3]); c = rnd.choice(cols); band = rnd.randrange(3, 12)
        for xx in range(x, min(16, x + w)):
            for y in range(16):
                px[xx, y] = shade(c, rnd.randint(-3, 3) + (8 if xx == x else 0))
            px[xx, band] = shade('#d8b860', 0)
            px[xx, band + 6 if band < 9 else band - 5] = shade(c, -24)
        x += w
    return im


def pages():
    im = new(base='#e8e0cc', seed=3069, spread=2)
    for y in range(0, 16, 2):
        for x in range(16):
            dot(im, x, y, '#d8d0bc')
    return im


def bench_top():
    # The workbench's top of two-by-sixes, oiled dark where hands go, a paint drip, a saw cut, a ring from a can.
    im = grain('#9a7a52', 3070, lines=6)
    for y in (5, 10):
        for x in range(16):
            dot(im, x, y, '#5a4428')
    for x, y in ((3, 2), (4, 2), (12, 13), (12, 12)):
        dot(im, x, y, '#3a6a8a')
    for x, y in ((9, 7), (10, 7), (11, 8), (11, 9), (10, 10), (9, 10), (8, 9), (8, 8)):
        dot(im, x, y, '#6a5034')
    return im


def pegboard():
    # The pegboard over the bench: brown hardboard punched in a grid, the tools hung on it with their outlines drawn round them in
    # marker so you know where each goes back: a hammer, a saw, a wrench, a screwdriver.
    base = '#9a7448'
    im = new(base=base, seed=3071, spread=2)
    for y in range(1, 16, 2):
        for x in range(1, 16, 2):
            dot(im, x, y, '#4a3420')
    # Hammer: handle and head, upper left.
    for y in range(3, 10):
        dot(im, 2, y, '#c89a5a'); dot(im, 3, y, '#b0844a')
    fill(im, 0, 2, 6, 4, '#5a5e66'); dot(im, 0, 3, '#3a3e44')
    # Saw: blade and handle, across the middle.
    for x in range(5, 14):
        dot(im, x, 6, '#c4c8cc'); dot(im, x, 7, '#a8acb0' if x % 2 else '#8a8e92')
    fill(im, 13, 5, 16, 9, '#b83a2a'); dot(im, 14, 6, '#5a2a1e')
    # Wrench, lower left, with its outline.
    for i in range(6):
        dot(im, 3 + i, 14 - i, '#9aa0a8')
    dot(im, 2, 14, '#9aa0a8'); dot(im, 2, 13, '#9aa0a8'); dot(im, 9, 8, '#9aa0a8'); dot(im, 10, 9, '#9aa0a8')
    # Screwdriver, lower right.
    for y in range(10, 13):
        dot(im, 13, y, '#d8b83a')
    for y in range(13, 16):
        dot(im, 13, y, '#c4c8cc')
    for x, y in ((12, 9), (14, 9), (12, 13), (14, 13)):
        dot(im, x, y, MARKER)
    return im


def vice():
    return new(base='#3e5a74', seed=3072, spread=3)


def perforated():
    # Gray steel shelving angle, punched with its rows of slots.
    im = new(base='#8a8e92', seed=3073, spread=3)
    for y in range(1, 16, 3):
        for x in range(4, 12, 4):
            dot(im, x, y, '#3a3c3e'); dot(im, x + 1, y, '#3a3c3e')
    return im


def paint_can():
    # A tin of paint: the rims, the label around it with a square of its color; and a small one.
    ink = {'g': '#b8bcc0', 'G': '#d2d6d9', 'd': '#8a8e92', 'c': '#e8e2d4', 'o': '#c8a03a'}
    return fronts('paint_can', art("""
        GGGd
        cccc
        cooc
        cooc
        gggd""", ink), art("GGd\ncoc\nggd", ink))


def toolbox():
    # A red steel toolbox: its lid, the lid's edge, the catch in the middle; and its top and sides.
    ink = {'r': '#b83a2a', 'R': '#cf5140', 'd': '#8a2a1e', 'g': '#c4c8cc', 'G': '#8a8e92'}
    return fronts('toolbox', art("""
        RRRRRRRRR
        rrrrgrrrr
        ddddGdddd
        rrrrrrrrr""", ink), plain=art("""
        RRRRRRRRR
        rrrrrrrrr
        ddddddddd
        rrrrrrrrr
        rrrrrrrrr
        rrrrrrrrr""", ink), top=art("""
        RRRRRRRRR
        Rrrrrrrrr
        Rrrrrrrrr
        Rrrrrrrrr
        Rrrrrrrrr
        rrrrrrrrr""", ink))


def jug():
    # Washer fluid in a white jug, a blue label around it.
    return fronts('jug', art("""
        wwws
        wwws
        BBBb
        bbbb
        wwws
        ssss""", {'w': '#f0eee5', 's': '#d8d5ca', 'B': '#4a7ab8', 'b': '#3a6aa8'}))


def tarp():
    im = new(base='#3a6aa8', seed=3077, spread=4)
    for y in (3, 8, 12):
        for x in range(16):
            dot(im, x, y, '#2a5088')
    return im


def heater():
    # The water heater's enamelled steel jacket, a soft highlight running down it.
    im = new(base='#d8d8d2', seed=3078, spread=2)
    for y in range(16):
        dot(im, 4, y, '#ecece6'); dot(im, 5, y, '#e4e4de'); dot(im, 13, y, '#c0c0ba')
    return im


def heater_label():
    return fronts('heater_label', art("""
        RRRRRRRR
        RRRRRRRR
        cccccccc
        ckkkkkkc
        cccccccc
        ckkkkkkc
        cccccccc
        ckkkcccc""", {'R': '#c8382a', 'c': '#f0e8c8', 'k': '#77756c'}))


def copper():
    return new(base='#b87348', seed=3080, spread=5)


def sump_lid():
    # The sump pit's black plastic lid, round, ribbed, with its pipe's cut-out at the back; clear outside the circle.
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y in range(16):
        for x in range(16):
            r = math.hypot(x + .5 - 8, y + .5 - 8)
            if r <= 7.9:
                c = '#1e1e20'
                if r > 7.0:
                    c = '#2e2e30'
                elif abs(r - 3.5) < .5 or abs(r - 5.5) < .5:
                    c = '#2a2a2c'
                dot(im, x, y, c)
    for x in range(4, 12):
        dot(im, x, 8, '#2c2c2e')
    return im


def pvc():
    im = new(base='#e8e6e0', seed=3081, spread=2)
    for x in range(0, 16, 3):
        dot(im, x, 3, '#4a4a52')
    return im


# ---------------------------------------------------------------------------- vehicles
def paint(base, seed, chalk=False):
    im = new(base=base, seed=seed, spread=3); rnd = random.Random(seed + 1)
    for _ in range(10):
        dot(im, rnd.randrange(16), rnd.randrange(16), shade(base, 14)[:3])
    if chalk:
        for _ in range(26):
            dot(im, rnd.randrange(16), rnd.randrange(16), shade(base, rnd.choice([12, 18, -10]))[:3])
    return im


def car_side(cell, truck=False):
    """A side of the car's (or the truck's) lower body, one cell's length of it, drawn from the whole vehicle's plan so that the
    pictures join across the cells: x of the picture is z along the vehicle (from the nose at -16), y is the height (row 16 - y).
    Wheel arches, the doors' seams and handles, the rub strip, the side markers and the tail light's wrap."""
    base = TRUCK if truck else CAR
    im = paint(base, 3090 + cell * 3 + (40 if truck else 0), chalk=truck); rnd = random.Random(3100 + cell)
    z0 = cell * 16 - 16
    top, bottom = (16, 4) if truck else (12, 3)
    arches = ((-8, 5, 6.6), (36, 5, 6.6)) if truck else ((-8, 4.5, 5.6), (40, 4.5, 5.6))
    seams = (-1.5, 13.5) if truck else (-2, 13.5, 27.5)
    handles = (10,) if truck else (10, 24)
    for x in range(16):
        g = z0 + x + .5
        for row in range(16):
            y = 15.5 - row
            if y > top or y < bottom:
                continue
            c = None
            arch = min(math.hypot(g - az, y - ay) - r for az, ay, r in arches)
            if arch < 0:
                c = '#121212'
            elif arch < .9:
                c = shade(base, -30)[:3]
                if truck and rnd.random() < .4:
                    c = '#7a4a2a'
            elif abs(y - (top - .5)) < .5:
                c = shade(base, 16)[:3]
            elif not truck and abs(y - 11) < .5 and -3 < g < 39:
                c = '#1e2220'
            elif not truck and abs(y - 7) < .5:
                c = '#2a2c2c'
            elif truck and abs(y - 10.5) < .5:
                c = shade(base, -18)[:3]
            elif any(abs(g - s) < .5 for s in seams if not truck or s < 13):
                c = shade(base, -36)[:3]
            elif truck and 13 < g < 14:
                c = '#1a1816'
            elif any(h <= g < h + 2 for h in handles) and abs(y - (9.5 if not truck else 13)) < .5:
                c = '#c8ccd0' if not truck else '#2a2a2a'
            elif abs(y - bottom - .5) < .5:
                c = shade(base, -24)[:3]
            if g < -14.5 and abs(y - 8.5) < 1 and not truck:
                c = '#d88a2a'
            if g > 45.5 and 7.5 < y < 11 and not truck:
                c = '#b8282a' if y > 8.5 else '#d88a2a'
            if truck and g > 45 and 8 < y < 14:
                c = '#b8282a'
            if truck and g > 29 and abs(y - top + .5) < .5:
                c = shade(base, -10)[:3]
            if c:
                dot(im, x, row, c)
    return im


def wheel(truck=False):
    # A wheel seen from the side: the black tire, a silver hubcap with its slots (the sedan's) or Stan's plain chrome hub.
    if truck:
        return fronts('truck_wheel', art("""
            ...tttt...
            .tttttttt.
            .ttcccctt.
            ttcCCCCctt
            ttcCddCctt
            ttcCddCctt
            ttcCCCCctt
            .ttcccctt.
            .tttttttt.
            ...tttt...""", {'t': '#1a1a1c', 'c': '#9ca0a4', 'C': '#c8ccd0', 'd': '#6a6e72'}))
    return fronts('car_wheel', art("""
        ..ttttt..
        .ttttttt.
        tttccCttt
        ttcsssCtt
        ttcsdsCtt
        ttcsssctt
        tttccCttt
        .ttttttt.
        ..ttttt..""", {'t': '#1a1a1c', 'c': '#b9bdc1', 's': '#4a4c50', 'd': '#7a7e82'}))


def car_glass(truck=False):
    im = new(base='#2a3440' if not truck else '#323a40', seed=3110 + truck, spread=2)
    for i in range(16):
        for d in (0, 1):
            dot(im, i + d - 3, 15 - i, '#5a6a78')
        dot(im, i + 6, 15 - i, '#46525e')
    return im


def headlight(lit, square=False):
    # The sedan's lamps, long, with the amber of the indicator at their outer end; Stan's, nearly square.
    ink = {'w': '#ffffff', 'l': '#fff6d4', 'y': '#f2dfa4', 'g': '#c8ccc8', 'h': '#e8ecea', 'd': '#a9aeaa', 'o': '#d8b880', 'O': '#eccf9a'}
    long_on = art("llllllll\nlwwwwwwl\nyyyyyyyy", ink)
    square_on = art("lllll\nlwwwl\nlwwwl\nlwwwl\nyyyyy", ink)
    if lit:
        return fronts('headlight_on', long_on, square_on)
    if square:
        return fronts('truck_light_off', art("hhhhh\nhhggd\nhgggd\ngggdd\nddddd", ink))
    return fronts('headlight_off', art("hhhhhOOO\ngghggooo\ndddddooo", ink))


def car_grille():
    return fronts('car_grille', art("""
        kkkkcckkkk
        bbbbccbbbb
        kkkkkkkkkk""", {'k': '#1a1c1c', 'b': '#4a4e4e', 'c': '#c8ccd0'}))


def truck_grille():
    # Chrome bars across the front of the pickup, the dark between them.
    return fronts('truck_grille', art("""
        CCCCCCCCCCCCCCCCCd
        CkkkkkkkcckkkkkkkD
        CccccccccccccccccD
        CkkkkkkkcckkkkkkkD
        CccccccccccccccccD
        CkkkkkkkcckkkkkkkD
        cddddddddddddddddD""", {'C': '#dfe3e6', 'c': '#c0c4c8', 'k': '#2a2a2e', 'd': '#9ca0a4', 'D': '#8a8e92'}), size=32)


def bumper():
    im = new(base='#2e3030', seed=3116, spread=2)
    for x in range(16):
        dot(im, x, 5, '#1a1a1a')
    return im


def taillight():
    # The sedan's: red, with the amber and the white at its outer end; the pickup's: a post of red with the white of the reversing light low in it.
    ink = {'r': '#b8282a', 'R': '#d0403c', 'd': '#8a1a1c', 'o': '#d88a2a', 'w': '#e8e6e0'}
    return fronts('taillight', art("RRRRRow\nrrrrrow\ndddddow\nrrrrrow", ink), plain=art("Rr\nrr\nrr\nrr\nww\ndd", ink))


def plate():
    # A license plate: white, its characters one dark line (they cannot be read at this size), with the state's blue band where there
    # is room for it: the pickup's is only two and a half pixels tall.
    ink = {'b': '#2a4a8a', 'w': '#ecece6', 'k': '#3a4460'}
    return fronts('plate', art("bbbbbbb\nwwwwwww\nwkkkkkw\nwwwwwww", ink), art("wwwwwwww\nwkkkkkkw\nwwwwwwww", ink))


def diamond():
    # Diamond plate aluminum on Stan's toolbox.
    im = new(base='#b8bcc0', seed=3119, spread=3)
    for y in range(16):
        for x in range(16):
            if (x + 2 * y) % 6 == 0 and y % 2 == 0:
                dot(im, x, y, '#e4e8ea'); dot(im, x + 1, y, '#8a8e92')
    return im


def bedliner():
    im = new(base='#232323', seed=3120, spread=5)
    for y in range(0, 16, 4):
        for x in range(16):
            dot(im, x, y, '#2e2e2e')
    return im


def tailgate():
    # The pickup's tailgate seen from behind, all of it on one picture: faded tan, a pressed panel, the maker's letters gone pale, the latch's handle, a dent.
    w, h = 29, 12
    im = flat(w, h, TRUCK, 3121, 2); lit, dark = shade(TRUCK, 16)[:3], shade(TRUCK, -26)[:3]
    put(im, [(x, 0) for x in range(w)], lit); put(im, [(x, h - 1) for x in range(w)], dark)
    put(im, [(x, 3) for x in range(3, 26)] + [(3, y) for y in range(3, 9)], shade(TRUCK, -18)[:3])
    put(im, [(x, 8) for x in range(4, 26)] + [(25, y) for y in range(4, 9)], shade(TRUCK, 12)[:3])
    put(im, [(x, 6) for x in range(6, 23) if x % 4 != 1], shade(TRUCK, 26)[:3])
    put(im, [(x, y) for x in range(12, 17) for y in (1, 2)], '#2a2a2a'); put(im, [(x, 1) for x in range(12, 17)], '#454545')
    put(im, [(20, 9), (21, 9), (21, 10)], shade(TRUCK, -20)[:3])
    return fronts('tailgate', im, size=32)


def mirror_face():
    ink = {'m': '#8a98a2', 'l': '#c8d4da', 'd': '#73818b'}
    return fronts('side_mirror', art("mml\nmlm\nlmm\nmmd", ink), art("mlmm\nlmmd", ink))


def house_textures():
    t = {
        'stain': grain(STAIN, 3000), 'oak': grain(OAK, 3004), 'kick': kick(), 'laminate': laminate(), 'lam_edge': lam_edge(),
        'cab_doors': cabinet(True), 'cab_drawers': cabinet(False), 'upper_doors': upper_doors(), 'enamel': new(base=ENAMEL, seed=3005, spread=1),
        'stainless': stainless(), 'basin': basin_floor(), 'range_front': range_front(), 'range_top': range_top(), 'range_panel': range_panel(),
        'black': solid('#1e1e20', 3006, 2), 'fridge_door': fridge_door(), 'fridge_seam': fridge_seam(), 'calendar': calendar(),
        'magnet_red': solid('#c83a32', 3007), 'magnet_yellow': solid('#e0b83a', 3008), 'magnet_green': solid('#4a8a4a', 3009),
        'hood': hood_front(), 'grille': grille(),
        'card': corrugated(3030), 'card_kitchen': marked(3036, 'KITCHEN', 4), 'card_books': marked(3037, 'BOOKS', 4),
        'card_bath': marked(3038, 'BATH', 3), 'card_back': card_face(3040), 'card_side': card_side(), 'card_top': card_top(), 'card_cut': card_cut(),
        'card_in': card_inside(), 'poster': poster(), 'newsprint': newsprint(),
        'porcelain': porcelain(), 'toilet_seat': toilet_seat(), 'marble_top': marble_top(), 'marble': marble(), 'tub_in': tub_inside(),
        'towel': towel(), 'bath_mat': bath_mat(),
        'quilt': quilt(), 'sheet': sheet(), 'pillow': pillow(), 'stand_front': stand_front(),
        'dresser_front': drawer_front([(3, 6, True), (7, 11, False), (11, 15, False)], seed=3050),
        'desk_front': drawer_front([(4, 7, False), (8, 11, False), (12, 16, False)], seed=3052),
        'shade_off': lamp_shade(False), 'shade_on': lamp_shade(True), 'ceramic': ceramic(), 'dish': solid('#8a9aa8', 3082, 4),
        'sofa': sofa_fabric(), 'sofa_cushion': sofa_cushion(), 'magazine': magazine(),
        'tv_bezel': tv_bezel(), 'tv_off': tv_screen(False), 'tv_on': tv_screen(True), 'vcr': vcr(), 'brass': brass(),
        'glass_off': glass(False), 'glass_on': glass(True), 'flex': solid('#2a2624', 3083, 2),
        'parka': parka(), 'cardigan': cardigan(), 'scarf': scarf(),
        'sneaker': shoe('#e8e6e0', 3084, '#c8c4ba', '#3a5a8a'), 'boot': shoe('#6a4a30', 3085, '#2a2220'), 'flat': shoe('#3a4a62', 3086, '#2a2a2a'),
        'papers': papers(), 'mug': mug(), 'office': sofa_fabric(3087, '#3a3c42'),
        'spines': spines(), 'pages': pages(),
        'bench_top': bench_top(), 'pegboard': pegboard(), 'vice': vice(), 'perforated': perforated(), 'paint_can': paint_can(),
        'toolbox': toolbox(), 'jug': jug(), 'tarp': tarp(), 'heater': heater(), 'heater_label': heater_label(), 'copper': copper(),
        'sump_lid': sump_lid(), 'pvc': pvc(),
        'car_paint': paint(CAR, 3088), 'truck_paint': paint(TRUCK, 3089, chalk=True),
        'car_glass': car_glass(), 'truck_glass': car_glass(True), 'car_wheel': wheel(), 'truck_wheel': wheel(True),
        'headlight_off': headlight(False), 'headlight_on': headlight(True), 'truck_light_off': headlight(False, True),
        'car_grille': car_grille(), 'truck_grille': truck_grille(), 'bumper': bumper(), 'taillight': taillight(), 'plate': plate(),
        'diamond': diamond(), 'bedliner': bedliner(), 'tailgate': tailgate(), 'side_mirror': mirror_face(),
    }
    for cell in range(4):
        t[f'car_side_{cell}'] = car_side(cell)
        t[f'truck_side_{cell}'] = car_side(cell, True)
    return t


def textures():
    out = {f'block/people_{k}.png': v for k, v in materials().items()}
    t = {
        'wheel': wheel_face(), 'caster': caster_face(), 'chrome': new(base='#a8aaae', seed=2560, spread=4),
        'tyre': new(base='#1c1c1e', seed=2561, spread=2), 'sling': new(base='#2a2c32', seed=2562, spread=3),
        'gloss': materials()['trim'], 'newel_cap': new(base='#4a3220', seed=2563, spread=3),
        'glass': mirror_glass(), 'case': case_side(), 'case_top': new(base='#2a2624', seed=2564, spread=3),
        'photo': photograph(), 'frame': new(base='#3a2c22', seed=2565, spread=2), 'mattress': mattress(),
        'mattress_side': mattress_side(), 'mattress_pillow': mattress_pillow(),
        'offer': offer(), 'cards_0': cards(False), 'cards_1': cards(True), 'phone': phone_body(),
        'cord': new(base='#c4b898', seed=2566, spread=3), 'steel': new(base='#c4c8cc', seed=2567, spread=3),
        'runner': runner(False), 'runner_roll': runner(True), 'runner_end': runner_end(),
        'bucket': bucket_side(), 'bucket_in': bucket_inside(), 'cup': cup(), 'straw': straw(), 'streak_0': streak(False), 'streak_1': streak(True),
    }
    t.update(house_textures())
    t.update(review_textures())
    out.update({f'block/people_{k}.png': v for k, v in review_materials().items()})
    out.update({f'block/people/{k}.png': v for k, v in t.items()})
    out.update(skins())
    return out


def element(lo, hi, textures, uv=None, rotation=None, rot=None):
    faces = {}
    for f in ('north', 'south', 'east', 'west', 'up', 'down'):
        name = textures.get(f, textures.get('all'))
        if name is None:
            continue
        faces[f] = {'texture': '#' + name}
        if uv and f in uv:
            faces[f]['uv'] = uv[f]
        if rotation and f in rotation:
            faces[f]['rotation'] = rotation[f]
    e = {'from': lo, 'to': hi, 'faces': faces}
    if rot:
        e['rotation'] = rot
    return e


def model(elements, textures, particle):
    return {'ambientocclusion': False, 'render_type': 'minecraft:cutout', 'textures': {**{k: P + v for k, v in textures.items()}, 'particle': P + particle}, 'elements': elements}


def chair():
    # Facing north as its sitter would: the footrests to the north, the big wheels behind, the push handles at the back.
    e = []
    for x in (1.5, 14):
        e.append(element([x, 0, 4.5], [x + 0.5, 11, 15.5], {'east': 'w', 'west': 'w'}, uv={'east': on('wheel', 11, 11), 'west': on('wheel', 11, 11)}))
    for x in (4, 11):
        e.append(element([x, 0, 1], [x + 1, 3, 4], {'east': 'k', 'west': 'k'}, uv={'east': on('caster', 3, 3), 'west': on('caster', 3, 3)}))
        e.append(element([x, 3, 2], [x + 1, 7, 3], {'all': 'c'}))
    for x in (2.5, 12.5):
        e.append(element([x, 6, 3], [x + 1, 7, 14], {'all': 'c'}))
        e.append(element([x, 7, 13], [x + 1, 15, 14], {'all': 'c'}))
        e.append(element([x, 10, 5], [x + 1, 11, 12], {'all': 's'}))
        e.append(element([x, 7, 5], [x + 1, 10, 6], {'all': 'c'}))
        e.append(element([x, 14, 14], [x + 1, 15, 16], {'all': 't'}))
    e.append(element([3.5, 7, 4], [12.5, 8, 13], {'all': 's'}))
    e.append(element([3.5, 8, 12.5], [12.5, 14, 13.5], {'all': 's'}))
    e.append(element([4, 1, 0], [12, 2, 3], {'all': 'c', 'up': 't'}))
    return model(e, {'w': 'wheel', 'k': 'caster', 'c': 'chrome', 's': 'sling', 't': 'tyre'}, 'sling')


def airbed(stage):
    # A quarter of it, the heads to the north: the head end with a pillow on it (0) or bare (2), or the foot end (1), with this side's valve.
    foot = stage == 1; z0, z1 = (0, 15) if foot else (1, 16)
    e = [element([0, 0, 0], [16, 2, 16], {'all': 's'})]
    e += [element([x0, 2, z0], [x1, 3, z1], {'all': 's', 'up': 'm'}) for x0, x1 in ((0, 3), (5, 11), (13, 16))]
    # Along either end they run into one that goes across.
    e += [element([x0, 2, 13 if foot else 1], [x1, 3, 15 if foot else 3], {'up': 's', 'north': 's', 'south': 's'}) for x0, x1 in ((3, 5), (11, 13))]
    t = {'m': 'mattress', 's': 'mattress_side'}
    if stage == 0:
        e += [element([1.5, 3, 1.5], [14.5, 4, 9.5], {'all': 'p'}), element([2.5, 4, 2.5], [13.5, 5, 8.5], {'all': 'p'})]
        t['p'] = 'mattress_pillow'
    if foot:
        e.append(element([7, 3, 11], [9, 3.5, 13], {'all': 'p'})); t['p'] = 'mattress_pillow'
    return model(e, t, 'mattress')


def fitting_models():
    m = {}
    m['chair_0'] = chair()
    # The newel post (redrawn for the house's own stair, 0.4.818): tall enough that the banister's rail meets its cap.
    m['newel_0'] = newel(True)
    for stage, (y0, y1) in enumerate(((6, 16), (0, 10))):
        m[f'mirror_{stage}'] = model([element([3, y0, 15], [13, y1, 16], {'north': 'm', 'south': 'f', 'east': 'f', 'west': 'f', 'up': 'f', 'down': 'f'}, uv={'north': [3, 16 - y1, 13, 16 - y0]})],
                                     {'m': 'glass', 'f': 'frame'}, 'glass')
    m['case_0'] = model([element([3, 0, 5], [13, 6, 11], {'all': 'c', 'up': 'u', 'down': 'u'}, uv={'north': [3, 5, 13, 11], 'south': [3, 5, 13, 11]}),
                         element([6, 7, 7.5], [10, 8, 8.5], {'all': 'u'}), element([6, 6, 7.5], [7, 7, 8.5], {'all': 'u'}), element([9, 6, 7.5], [10, 7, 8.5], {'all': 'u'})],
                        {'c': 'case', 'u': 'case_top'}, 'case')
    m['photo_0'] = model([element([3, 3, 15], [13, 13, 16], {'north': 'p', 'south': 'f', 'east': 'f', 'west': 'f', 'up': 'f', 'down': 'f'}, uv={'north': [3, 3, 13, 13]})],
                         {'p': 'photo', 'f': 'frame'}, 'photo')
    rail = [element([0, 0, 13], [16, 1, 15], {'all': 'g'}), element([0, 14, 12], [16, 16, 16], {'all': 'g'})]
    rail += [element([x, 1, 13.5], [x + 1, 14, 14.5], {'all': 'g'}) for x in (1.5, 5.5, 9.5, 13.5)]
    m['railing_0'] = model(rail, {'g': 'gloss'}, 'gloss')
    for stage in range(3):
        m[f'mattress_{stage}'] = airbed(stage)
    m['offer_0'] = model([element([3, 0, 3], [13, 0.25, 13], {'up': 'o', 'down': 'o'}, uv={'up': [3, 3, 13, 13], 'down': [3, 3, 13, 13]})], {'o': 'offer'}, 'offer')
    # The stack's sides show the cards' own edges: left to the game they fell on the clear margin and drew nothing (0.4.656).
    for stage in range(2):
        m[f'cards_{stage}'] = model([element([1, 0, 1], [15, 0.25 + stage * 0.25, 15], {'up': 'c'}, uv={'up': [1, 1, 15, 15]})] +
                                    ([element([6, 0.25, 5], [11, 1, 12], {'all': 'c'},
                                               uv={'up': [6, 5, 11, 12], 'down': [6, 5, 11, 12], 'north': [6, 5, 11, 5.75], 'south': [6, 11.25, 11, 12],
                                                   'east': [10.25, 5, 11, 12], 'west': [6, 5, 6.75, 12]},
                                               rotation={'east': 90, 'west': 90})] if stage == 0 else []),
                                    {'c': f'cards_{stage}'}, f'cards_{stage}')
    m['phone_0'] = model([element([5, 3, 14], [11, 12, 16], {'all': 'p'}), element([6, 4, 12.5], [10, 12, 14], {'all': 'p'}, uv={'north': [6, 2, 10, 10]}),
                          element([7.5, 0.5, 13], [8.5, 4, 14], {'all': 'c'})], {'p': 'phone', 'c': 'cord'}, 'phone')
    m['grab_rail_0'] = model([element([1, 6, 13], [15, 8, 14], {'all': 's'}), element([1, 5.5, 14], [3, 8.5, 16], {'all': 's'}), element([13, 5.5, 14], [15, 8.5, 16], {'all': 's'})],
                             {'s': 'steel'}, 'steel')
    m['runner_0'] = model([element([0, 0, 0], [16, 0.5, 16], {'up': 'r', 'down': 'r'})], {'r': 'runner'}, 'runner')
    m['runner_1'] = model([element([1, 0, 10], [15, 5, 15], {'north': 'r', 'south': 'r', 'up': 'r', 'down': 'r', 'east': 'n', 'west': 'n'}, uv={'east': on('runner_end', 5, 5), 'west': on('runner_end', 5, 5)})],
                          {'r': 'runner_roll', 'n': 'runner_end'}, 'runner_roll')
    # 0.4.817: the runner rolled and carried upright on a shoulder.
    m['runner_carry'] = model([element([6, 1, 6], [10, 15, 10], {'north': 'r', 'south': 'r', 'east': 'r', 'west': 'r', 'up': 'n', 'down': 'n'}, uv={'up': on('runner_end', 4, 4), 'down': on('runner_end', 4, 4)})],
                              {'r': 'runner_roll', 'n': 'runner_end'}, 'runner_roll')
    # 0.4.817: the newel before Stan turned its finial, the prologue's post.
    m['newel_1'] = newel(False)
    # The chicken bucket: on the loft's floor (0), standing at the edge as the railing (1), on its side in the morning (2).
    for stage in range(2):
        m[f'bucket_{stage}'] = model([element([4, 0, 4], [12, 9, 12], {'north': 'b', 'south': 'b', 'east': 'b', 'west': 'b', 'down': 'b', 'up': 'i'}, uv={'up': on('bucket_in', 8, 8)})],
                                     {'b': 'bucket', 'i': 'bucket_in'}, 'bucket')
    m['bucket_2'] = model([element([4, 0, 3.5], [12, 8, 12.5], {'north': 'i', 'south': 'b', 'east': 'b', 'west': 'b', 'up': 'b', 'down': 'b'}, uv={'north': on('bucket_in', 8, 8)},
                                  rotation={'east': 90, 'west': 90})],
                          {'b': 'bucket', 'i': 'bucket_in'}, 'bucket')
    m['cup_0'] = model([element([5, 0, 5], [11, 7, 11], {'all': 'c'},
                                uv={**{f: on('cup', 6, 7) for f in ('north', 'south', 'east', 'west')}, 'up': on('cup', 6, 6, 'lid'), 'down': on('cup', 6, 6, 'lid')}),
                        element([8.5, 1, 7.5], [9.5, 11, 8.5], {'all': 's'})], {'c': 'cup', 's': 'straw'}, 'cup')
    m['streak_0'] = model([element([1, 0, 1], [15, 0.25, 15], {'up': 't'}, uv={'up': [1, 1, 15, 15]})], {'t': 'streak_0'}, 'streak_0')
    m.update(house_models())
    m.update(review_models())
    m['streak_1'] = model([element([0, 0, 0], [16, 0.25, 16], {'up': 't'}), element([2, 0.25, 4], [14, 0.5, 12], {'up': 't'}, uv={'up': [2, 4, 14, 12]})], {'t': 'streak_1'}, 'streak_1')
    return m


# ------------------------------------------------------------------------------------------------ the house's own furnishings: models
SIDES = ('north', 'south', 'east', 'west', 'up', 'down')


def lies(face, lo, hi, off=(0, 0, 0)):
    """The uv the game gives a face from where its piece lies, the piece first moved back by off (a whole cell), so a picture drawn
    for a cell maps onto a piece that sits in the cell beside it."""
    (x0, y0, z0), (x1, y1, z1) = [a - o for a, o in zip(lo, off)], [a - o for a, o in zip(hi, off)]
    return {'down': [x0, 16 - z1, x1, 16 - z0], 'up': [x0, z0, x1, z1], 'north': [16 - x1, 16 - y1, 16 - x0, 16 - y0],
            'south': [x0, 16 - y1, x1, 16 - y0], 'west': [z0, 16 - y1, z1, 16 - y0], 'east': [16 - z1, 16 - y1, 16 - z0, 16 - y0]}[face]


def piece(lo, hi, tex, uv=None, rot=None, glow=False, local=(), full=()):
    """A piece of a model: tex names a picture for 'all' and for any face by name (None leaves a face off); local faces take the uv of
    where they lie in their own cell, full faces the whole picture."""
    faces = {f: tex.get(f, tex.get('all')) for f in SIDES}
    uv, drawn = dict(uv or {}), set(uv or {})
    off = [16 * math.floor((v + 1e-6) / 16) for v in lo]
    for f in local:
        uv.setdefault(f, lies(f, lo, hi, off))
    for f in full:
        uv.setdefault(f, FULL)
    for f, name in faces.items():
        if name in FRONTS:
            w, h = size_of(lo, hi, f)
            if uv.get(f) == MIRROR:
                u = on(name, w, h); uv[f] = [u[2], u[1], u[0], u[3]]
            elif uv.get(f) == FULL:
                uv[f] = on(name, w, h)
            elif f not in drawn:
                uv[f] = anywhere(name, w, h)
    e = element(lo, hi, {f: n for f, n in faces.items() if n}, uv={f: v for f, v in uv.items() if faces.get(f)})
    if not e['faces']:
        return None
    if rot:
        e['rotation'] = {'origin': rot[2], 'axis': rot[0], 'angle': rot[1]}
    if glow:
        e['shade'] = False
    return e


def house_model(parts, particle):
    parts = [p for p in parts if p]
    names = sorted({f['texture'][1:] for p in parts for f in p['faces'].values()} | {particle})
    return model(parts, {n: n for n in names}, particle)


def turned_corners(e):
    """Where a piece's eight corners end up once its rotation is applied, as the game turns them (right-handed about the axis)."""
    lo, hi = e['from'], e['to']
    out = []
    for c in [(x, y, z) for x in (lo[0], hi[0]) for y in (lo[1], hi[1]) for z in (lo[2], hi[2])]:
        r = e.get('rotation')
        if not r:
            out.append(c); continue
        o, a = r['origin'], math.radians(r['angle'])
        p = [c[i] - o[i] for i in range(3)]
        i, j = {'x': (1, 2), 'y': (2, 0), 'z': (0, 1)}[r['axis']]
        p[i], p[j] = p[i] * math.cos(a) - p[j] * math.sin(a), p[i] * math.sin(a) + p[j] * math.cos(a)
        out.append(tuple(round(p[k] + o[k], 3) for k in range(3)))
    return out


# ---------------------------------------------------------------------------- stair and rails
def banister():
    # The stringer's half-wall capped in white trim, stepping with the tread; the handrail in dark stain sloping up to the north at
    # one in one, its top on y = 30 - z from z 18 to z -2 so that one cell's rail runs on into the next's; two white balusters.
    g, s = {'all': 'gloss'}, {'all': 'stain'}
    rail = piece([6.75, 20, 8 - 10 * math.sqrt(2)], [9.25, 22, 8 + 10 * math.sqrt(2)], s, rot=('x', 45, [8, 22, 8]))
    return house_model([piece([6, 0, 0], [10, 8, 16], g), piece([6, 8, 0], [10, 16, 8], g), rail,
                        piece([7.25, 8, 11.25], [8.75, 17, 12.75], g), piece([7.25, 16, 3.25], [8.75, 25, 4.75], g)], 'gloss')


def newel(finial):
    # The newel post at the stair's foot: a square white post to 28, Stan's turned cap and finial in dark stain (not yet turned in
    # the prologue).
    e = [piece([5, 0, 5], [11, 28, 11], {'all': 'gloss'})]
    if finial:
        e += [piece([4, 28, 4], [12, 30, 12], {'all': 'stain'}), piece([6, 30, 6], [10, 31.5, 10], {'all': 'stain'})]
    return house_model(e, 'gloss')


def balustrade(corner):
    g, s = {'all': 'gloss'}, {'all': 'stain'}
    if corner:
        # The square post at the loft's corner, with short stubs of rail to all four edges so a run from any side meets it.
        return house_model([piece([5, 0, 5], [11, 16, 11], g), piece([4, 16, 4], [12, 18, 12], s),
                            piece([6.75, 12, 0], [9.25, 14, 5], s), piece([6.75, 12, 11], [9.25, 14, 16], s),
                            piece([0, 12, 6.75], [5, 14, 9.25], s), piece([11, 12, 6.75], [16, 14, 9.25], s)], 'gloss')
    e = [piece([0, 0, 7], [16, 1, 9], g), piece([0, 12, 6.75], [16, 14, 9.25], s)]
    e += [piece([x, 1, 7.25], [x + 1.5, 12, 8.75], g) for x in (1.25, 5.25, 9.25, 13.25)]
    return house_model(e, 'gloss')


# ---------------------------------------------------------------------------- kitchen
def counter_base(front):
    # The base cabinet: oak body to fourteen with its front, the dark toe kick set back under it, the laminate top with its edge.
    return [piece([0, 1.5, 1], [16, 14, 16], {'all': 'oak', 'north': front}, local=('north',)),
            piece([0, 0, 2.5], [16, 1.5, 16], {'all': 'kick', 'down': None}),
            piece([0, 14, 0], [16, 15, 16], {'all': 'lam_edge', 'up': 'laminate', 'down': 'oak'})]


def counter(drawers):
    return house_model(counter_base('cab_drawers' if drawers else 'cab_doors'), 'laminate')


def sink():
    # The counter with a stainless double basin let into it, dark inside, and a chrome gooseneck at the back over the divide.
    e = [piece([0, 1.5, 1], [16, 14, 2], {'all': 'oak', 'north': 'cab_doors'}, local=('north',)),
         piece([0, 1.5, 2], [16, 10.5, 16], {'all': 'oak'}),
         piece([0, 0, 2.5], [16, 1.5, 16], {'all': 'kick', 'down': None})]
    lam = {'all': 'stainless', 'up': 'laminate', 'down': None}
    e += [piece([0, 14, 0], [16, 15, 3], {'all': 'lam_edge', 'up': 'laminate', 'south': 'stainless', 'down': 'oak'}),
          piece([0, 10.5, 2], [16, 14, 3], {'all': 'oak', 'south': 'stainless', 'north': None}),
          piece([0, 10.5, 11], [16, 15, 16], {**lam, 'north': 'stainless', 'south': 'oak'}),
          piece([0, 10.5, 3], [2, 15, 11], {**lam, 'east': 'stainless', 'west': 'oak'}),
          piece([14, 10.5, 3], [16, 15, 11], {**lam, 'west': 'stainless', 'east': 'oak'}),
          piece([7.5, 10.5, 3], [8.5, 15, 11], {'all': 'stainless'}),
          piece([2, 10.5, 3], [7.5, 11, 11], {'up': 'basin'}, full=('up',)),
          piece([8.5, 10.5, 3], [14, 11, 11], {'up': 'basin'}, full=('up',))]
    c = {'all': 'chrome'}
    e += [piece([7, 15, 12], [9, 16, 14.5], c), piece([7.5, 16, 12.5], [8.5, 21, 13.5], c), piece([7.5, 20, 8.5], [8.5, 21, 12.5], c),
          piece([7.5, 19, 8.5], [8.5, 20, 9.5], c), piece([4.5, 15, 12.5], [5.5, 16.5, 13.5], c), piece([10.5, 15, 12.5], [11.5, 16.5, 13.5], c)]
    return house_model(e, 'laminate')


def stove():
    # The white electric range: oven door and drawer, four coils on top, the back panel with its knobs and clock to twenty.
    e = [piece([0, 0, 1], [16, 15, 16], {'all': 'enamel', 'north': 'range_front', 'up': 'range_top'}, local=('north',)),
         piece([0, 15, 13], [16, 20, 16], {'all': 'enamel', 'north': 'range_panel'}, uv={'north': [0, 11, 16, 16]}),
         piece([0, 20, 13], [16, 20.5, 16], {'all': 'chrome'})]
    e += [piece([x, 16.5, 12.25], [x + 1.5, 18, 13], {'all': 'black'}) for x in (1, 3.5, 11, 13.5)]
    return house_model(e, 'enamel')


def fridge():
    # The tall white fridge in its one cell: the freezer door over the fridge door, chrome handles, the dark seam between them and
    # the kick grille at its foot; the calendar from the bank and three magnets.
    f = {'all': 'enamel', 'north': 'fridge_door'}
    e = [piece([0.5, 0, 2], [15.5, 30, 16], {'all': 'enamel', 'north': 'fridge_seam'}),
         piece([0.5, 1, 1], [15.5, 16, 2], f, local=('north',)), piece([0.5, 16, 1], [15.5, 20.5, 2], f, local=('north',)),
         piece([0.5, 21, 1], [15.5, 30, 2], f, local=('north',))]
    c = {'all': 'chrome'}
    for y0, y1 in ((8, 19), (22, 27)):
        e += [piece([12.5, y0, 0], [13.5, y1, 0.5], c), piece([12.5, y0, 0.5], [13.5, y0 + 1, 1], c), piece([12.5, y1 - 1, 0.5], [13.5, y1, 1], c)]
    e.append(piece([3, 9, 0.8], [9, 16, 1], {'north': 'calendar', 'south': 'calendar'}, full=('north',)))
    for x, y, m in ((9.5, 14, 'magnet_red'), (4, 17, 'magnet_yellow'), (10, 24, 'magnet_green')):
        e.append(piece([x, y, 0.5], [x + 1, y + 1, 1], {'all': m}))
    return house_model(e, 'enamel')


def upper():
    # The wall cabinet hung over the counter: two oak doors, shallow, its back to the wall, a lit rail along its foot.
    return house_model([piece([0, 2, 9], [16, 14, 16], {'all': 'oak', 'north': 'upper_doors'}, local=('north',)),
                        piece([0, 14, 8.5], [16, 15, 16], {'all': 'oak'})], 'oak')


def hood():
    # The range hood in white: a box against the wall, its front sloping out to the lip, the dark grille under it.
    w = {'all': 'hood'}
    return house_model([piece([0, 5, 10], [16, 14, 16], w), piece([0, 5, 8], [16, 9, 10], w), piece([0, 9, 9.5], [16, 13, 10], w),
                        piece([0, 2, 6], [16, 5, 16], {'all': 'hood', 'down': 'grille'}),
                        piece([0, 5, 6], [16, 14.5, 7], w, rot=('x', 22.5, [8, 5, 6]))], 'hood')


def table(stage):
    # One cell of the oak kitchen table, its length running north and south: the south end (0), the middle (1), the north end (2).
    # The ends stand on two turned legs at their outer corners; a skirt under the top along both sides.
    o = {'all': 'oak'}
    z0, z1 = (0, 15) if stage == 0 else (1, 16) if stage == 2 else (0, 16)
    e = [piece([0, 13, z0], [16, 15, z1], o)]
    if stage == 1:
        e += [piece([1.25, 11, 0], [2.25, 13, 16], o), piece([13.75, 11, 0], [14.75, 13, 16], o)]
        return house_model(e, 'oak')
    lz = 12.5 if stage == 0 else 2
    inner = (0, lz) if stage == 0 else (lz + 1.5, 16)
    e += [piece([1, 0, lz], [2.5, 13, lz + 1.5], o), piece([13.5, 0, lz], [15, 13, lz + 1.5], o),
          piece([1.25, 11, inner[0]], [2.25, 13, inner[1]], o), piece([13.75, 11, inner[0]], [14.75, 13, inner[1]], o),
          piece([2.5, 11, lz + .25], [13.5, 13, lz + 1.25], o)]
    for y in (3, 6.5, 10):
        e += [piece([0.75, y, lz - .25], [2.75, y + 1, lz + 1.75], o), piece([13.25, y, lz - .25], [15.25, y + 1, lz + 1.75], o)]
    return house_model(e, 'oak')


def kitchen_chair():
    # A wooden kitchen chair, its sitter facing north: the seat at nine, four legs and their stretchers, the spindle back at the
    # south to twenty-two.
    o = {'all': 'oak'}
    e = [piece([3, 8, 3], [13, 9.5, 14.5], o)]
    for x, z in ((3.25, 3.25), (11.25, 3.25)):
        e.append(piece([x, 0, z], [x + 1.5, 8, z + 1.5], o))
    for x in (3.25, 11.25):
        e.append(piece([x, 0, 13], [x + 1.5, 22, 14.5], o))
    e += [piece([4.75, 3, 3.75], [11.25, 4, 4.75], o), piece([4.75, 3, 13.25], [11.25, 4, 14.25], o),
          piece([3.5, 2, 4.75], [4.5, 3, 13], o), piece([11.5, 2, 4.75], [12.5, 3, 13], o),
          piece([4.75, 19.5, 12.75], [11.25, 22, 14.75], {'all': 'stain'})]
    e += [piece([x, 9.5, 13.25], [x + 1, 19.5, 14.25], o) for x in (5.75, 7.5, 9.25)]
    return house_model(e, 'oak')


# ---------------------------------------------------------------------------- moving boxes
def carton(lo, hi, front, rot=None):
    return piece(lo, hi, {'all': 'card_side', 'north': front, 'south': 'card_back', 'up': 'card_top', 'down': 'card'}, rot=rot,
                 uv={f: taped(*size_of(lo, hi, f)) for f in SIDES[:5]})


def boxes(stage):
    # The moving boxes: three stacked by hand (0), two (1), or one open with a lamp's base and a rolled poster standing out of it (2).
    if stage == 0:
        e = [carton([1, 0, 1.5], [14.5, 9, 15], 'card_kitchen'),
             carton([3, 9, 3], [13.5, 16, 13], 'card_books', rot=('y', 22.5, [8, 9, 8])),
             carton([4.5, 16, 4], [11.5, 21.5, 11], 'card_bath')]
        return house_model(e, 'card')
    if stage == 1:
        e = [carton([1.5, 0, 1], [15, 8.5, 14.5], 'card_books'),
             carton([2.5, 8.5, 3.5], [12.5, 15, 12], 'card_bath', rot=('y', -22.5, [7.5, 8.5, 7.75]))]
        return house_model(e, 'card')
    k = {'up': 'card_cut', 'down': 'card'}
    e = [piece([2, 0, 2], [14, 9, 2.5], {**k, 'all': 'card_in', 'north': 'card_kitchen'}, uv={'north': taped(12, 9)}),
         piece([2, 0, 13.5], [14, 9, 14], {**k, 'all': 'card_in', 'south': 'card_back'}, uv={'south': taped(12, 9)}),
         piece([2, 0, 2.5], [2.5, 9, 13.5], {**k, 'all': 'card_in', 'west': 'card_side'}, uv={'west': taped(11, 9)}),
         piece([13.5, 0, 2.5], [14, 9, 13.5], {**k, 'all': 'card_in', 'east': 'card_side'}, uv={'east': taped(11, 9)}),
         piece([2.5, 0, 2.5], [13.5, 0.5, 13.5], {'up': 'card_in'})]
    flap = {'all': 'card_cut', 'north': 'card', 'south': 'card_in', 'east': 'card', 'west': 'card_in'}
    e += [piece([2, 9, 2], [14, 14, 2.5], {**flap, 'north': 'card', 'south': 'card_in'}, rot=('x', -45, [8, 9, 2.5])),
          piece([2, 9, 13.5], [14, 14, 14], {**flap, 'south': 'card', 'north': 'card_in'}, rot=('x', 45, [8, 9, 13.5])),
          piece([13.5, 9, 2.5], [14, 13, 13.5], {**flap, 'east': 'card', 'west': 'card_in'}, rot=('z', -45, [13.5, 9, 8])),
          piece([2, 9, 2.5], [2.5, 13, 13.5], {**flap, 'west': 'card', 'east': 'card_in'}, rot=('z', 45, [2.5, 9, 8]))]
    # Inside: crumpled newspaper, the lamp's ceramic base and its brass neck, the rolled poster leaning on the corner.
    e += [piece([2.5, 6.5, 2.5], [13.5, 7.5, 13.5], {'up': 'newsprint'}),
          piece([4, 0.5, 5], [8, 12, 9], {'all': 'ceramic'}), piece([5.5, 12, 6.5], [6.5, 15, 7.5], {'all': 'brass'}),
          piece([9.5, 0.5, 9], [11.5, 18, 11], {'all': 'poster'}, rot=('z', -22.5, [10.5, 0.5, 10]))]
    return house_model(e, 'card')


# ---------------------------------------------------------------------------- bathrooms
def toilet():
    # White porcelain: the tank against the wall with its lid and chrome lever, the bowl on its pedestal, the seat down.
    p = {'all': 'porcelain'}
    return house_model([piece([5, 0, 4], [11, 4, 13], p), piece([3.5, 4, 2], [12.5, 7, 12.5], p),
                        piece([3.5, 7, 2], [12.5, 8, 11.5], {'all': 'porcelain', 'up': 'toilet_seat'}, local=('up',)),
                        piece([3.5, 7, 11.5], [12.5, 8.5, 12.5], p),
                        piece([3, 7, 12.5], [13, 15, 16], p), piece([2.5, 15, 12], [13.5, 16, 16], p),
                        piece([3, 12.5, 11.5], [5.5, 13.25, 12.5], {'all': 'chrome'})], 'porcelain')


def vanity():
    # The oak vanity: two doors, the kick under them, the cultured-marble top with its oval basin, the faucet at the back.
    c = {'all': 'chrome'}
    return house_model([piece([0.5, 1.5, 2], [15.5, 14, 16], {'all': 'oak', 'north': 'cab_doors'}, local=('north',)),
                        piece([0.5, 0, 3.5], [15.5, 1.5, 16], {'all': 'kick', 'down': None}),
                        piece([0, 14, 1], [16, 15, 16], {'all': 'marble', 'up': 'marble_top'}, local=('up',)),
                        piece([7, 15, 13], [9, 16, 15], c), piece([7.5, 16, 12.5], [8.5, 18.5, 13.5], c), piece([7.5, 17.5, 10.5], [8.5, 18.5, 12.5], c),
                        piece([5, 15, 13.5], [6, 16, 14.5], c), piece([10, 15, 13.5], [11, 16, 14.5], c)], 'marble')


def tub(stage):
    # The built-in white tub, two cells long: the faucet end (0) with its end wall at the north and the spout and handles on the house
    # wall over it, and the foot (1) with its rounded end at the south. White outside, a shade darker in, the rim on top.
    o = {'all': 'enamel', 'up': 'porcelain'}
    e = [piece([0, 0, 0], [2, 9, 16], {**o, 'east': 'tub_in'}), piece([14, 0, 0], [16, 9, 16], {**o, 'west': 'tub_in'}),
         piece([2, 0, 0], [14, 2, 16], {'all': 'enamel', 'up': 'tub_in'})]
    if stage == 0:
        c = {'all': 'chrome'}
        e += [piece([2, 0, 0], [14, 9, 2], {**o, 'south': 'tub_in'}),
              piece([7, 10.5, 0], [9, 11.5, 3], c), piece([7.25, 9.75, 2.25], [8.75, 10.5, 3], c),
              piece([4, 12.5, 0], [5.5, 14, 1.25], c), piece([10.5, 12.5, 0], [12, 14, 1.25], c),
              piece([7.5, 13, 0], [8.5, 14, 1], c), piece([6.75, 1.9, 4], [9.25, 2.1, 6.5], {'up': 'stainless'})]
    else:
        e += [piece([2, 0, 14], [14, 9, 16], {**o, 'north': 'tub_in'}),
              piece([2, 2, 8], [14, 2.5, 8 + 6.5 * math.sqrt(2)], {'up': 'tub_in', 'down': 'tub_in'}, rot=('x', -45, [8, 2, 8])),
              piece([2, 2, 11.5], [3.5, 9, 14], {**o, 'all': 'tub_in'}), piece([12.5, 2, 11.5], [14, 9, 14], {**o, 'all': 'tub_in'})]
    return house_model(e, 'enamel')


def towel_bar():
    # The chrome bar screwed to the wall on its two posts, the soft blue towel folded over it.
    c, t = {'all': 'chrome'}, {'all': 'towel'}
    return house_model([piece([2, 8.5, 14], [3, 10.5, 16], c), piece([13, 8.5, 14], [14, 10.5, 16], c),
                        piece([2, 9, 13], [14, 10, 14], c),
                        piece([3.5, 2, 12.5], [12.5, 10.25, 13], t, local=('north', 'south')),
                        piece([3.5, 4, 14], [12.5, 10.25, 14.5], t, local=('north', 'south')),
                        piece([3.5, 10.25, 12.5], [12.5, 10.75, 14.5], t)], 'towel')


def bath_mat_model():
    return house_model([piece([2, 0, 3], [14, 0.5, 13], {'all': 'bath_mat'}, local=('up',))], 'bath_mat')


# ---------------------------------------------------------------------------- bedroom
def bed(stage):
    # The queen bed, two cells wide (into the cell to the east) and two long: the head (0) with the oak headboard, the turned-back
    # quilt and two pillows; the foot (1) with the quilt hanging over its end and the low footboard.
    o, q = {'all': 'oak'}, {'all': 'quilt'}
    e = [piece([0.5, 2, 0], [1.5, 5, 16], o), piece([30.5, 2, 0], [31.5, 5, 16], o)]
    if stage == 0:
        e += [piece([0, 0, 0], [2, 18, 2], o), piece([30, 0, 0], [32, 18, 2], o),
              piece([2, 4, 0.25], [30, 18, 1.25], o), piece([0, 18, 0], [32, 20, 1.75], {'all': 'stain'}),
              piece([1.5, 4, 1.25], [30.5, 9.5, 16], {'all': 'sheet'}),
              piece([1, 5, 7], [31, 10, 16], q), piece([1, 9.5, 5.5], [31, 10.5, 7.5], {'all': 'sheet'}),
              piece([3, 9.5, 1.75], [15, 12, 5.5], {'all': 'pillow'}), piece([17, 9.5, 1.75], [29, 12, 5.5], {'all': 'pillow'})]
    else:
        e += [piece([1.5, 4, 0], [30.5, 9.5, 15], {'all': 'sheet'}), piece([1, 5, 0], [31, 10, 15.25], q),
              piece([0.5, 0, 15], [31.5, 8, 16], o), piece([0, 0, 15], [1.5, 9, 16.25], o), piece([30.5, 0, 15], [32, 9, 16.25], o),
              piece([1.5, 6.5, 15.25], [30.5, 10, 16.5], q)]
    return house_model(e, 'quilt')


def nightstand(stage):
    # The oak nightstand with one drawer and the open shelf under it; the lamp on it, out (1) or lit (2).
    e = [piece([2, 0, 3], [14, 12, 15], {'all': 'oak', 'north': 'stand_front'}, local=('north',)),
         piece([1.75, 12, 2.75], [14.25, 12.75, 15.25], {'all': 'stain'})]
    if stage:
        lit = stage == 2
        sh = 'shade_on' if lit else 'shade_off'
        e += [piece([6, 12.75, 7], [10, 18, 11], {'all': 'ceramic'}), piece([7.5, 18, 8.5], [8.5, 20.5, 9.5], {'all': 'brass'}),
              piece([4, 20, 5], [12, 27, 13], {'all': sh, 'up': None}, glow=lit), piece([4.5, 26.5, 5.5], [11.5, 26.75, 12.5], {'up': sh, 'down': sh}, glow=lit)]
        if lit:
            e.append(piece([5, 20, 6], [11, 20.25, 12], {'down': 'shade_on'}, glow=True))
    return house_model(e, 'oak')


def dresser():
    # The low oak dresser, three rows of drawers with brass pulls, a blue dish for rings on top.
    return house_model([piece([0, 1, 4], [16, 14, 16], {'all': 'oak', 'north': 'dresser_front'}, local=('north',)),
                        piece([0.5, 0, 4.5], [15.5, 1, 15.5], {'all': 'kick'}), piece([-0.25, 14, 3.75], [16.25, 15, 16], {'all': 'stain'}),
                        piece([10, 15, 8], [13, 15.75, 11], {'all': 'dish'})], 'oak')


# ---------------------------------------------------------------------------- living room
def sofa(stage):
    # The two-seat green sofa, sitter facing north: two cells side by side, the left end (0, the sitter's left, the west cell) with
    # its arm at the west, the right end (1) with its arm at the east; the back at the south to sixteen, the seat cushion over a base.
    s, c = {'all': 'sofa'}, {'all': 'sofa_cushion'}
    ax = (0, 3) if stage == 0 else (13, 16)
    seat = (3, 16) if stage == 0 else (0, 13)
    e = [piece([0, 1, 1], [16, 5, 16], s), piece([0, 5, 11], [16, 16, 16], s), piece([ax[0], 5, 1], [ax[1], 12, 16], s),
         piece([seat[0], 5, 1], [seat[1], 9, 11], c), piece([seat[0], 9, 10], [seat[1], 15, 11], c)]
    e += [piece([x, 0, z], [x + 1.5, 1, z + 1.5], {'all': 'stain'}) for x in (1, 13.5) for z in (1.5, 13.5)]
    return house_model(e, 'sofa')


def coffee_table():
    o = {'all': 'oak'}
    e = [piece([1, 8, 3], [15, 10, 13], o)]
    e += [piece([x, 0, z], [x + 1.5, 8, z + 1.5], o) for x in (1.5, 13) for z in (3.5, 11)]
    e += [piece([1.75, 2, 3.75], [14.25, 2.75, 12.25], o)]
    e.append(piece([4, 10, 5], [9, 10.25, 11], {'all': 'magazine'}, full=('up',), rot=('y', 22.5, [6.5, 10, 8])))
    return house_model(e, 'oak')


def tv(on):
    # A late-nineties tube set on a low oak stand, the VCR on its shelf; the screen dark gray glass, or glowing blue-gray.
    o = {'all': 'oak'}
    e = [piece([1, 7, 4], [15, 8, 15], o), piece([1, 0, 4], [15, 1.5, 15], o), piece([1, 1.5, 4], [2.5, 7, 15], o),
         piece([13.5, 1.5, 4], [15, 7, 15], o), piece([2.5, 1.5, 14], [13.5, 7, 15], o),
         piece([3.5, 1.5, 6], [12.5, 3.5, 13], {'all': 'black', 'north': 'vcr'}, full=('north',)),
         piece([2, 8, 5], [14, 20, 11], {'all': 'tv_bezel'}, full=('north',)),
         piece([4, 9.5, 11], [12, 18, 15], {'all': 'tv_bezel'}),
         piece([3, 10, 4.75], [13, 19, 5], {'north': 'tv_on' if on else 'tv_off'}, full=('north',), glow=on)]
    return house_model(e, 'tv_bezel')


def floor_lamp(on):
    # A slim brass pole on a round base, the drum shade at the top: out, or glowing.
    b = {'all': 'brass'}
    sh = 'shade_on' if on else 'shade_off'
    e = [piece([5, 0, 6], [11, 1, 10], b), piece([6, 0, 5], [10, 1, 11], b), piece([7.5, 1, 7.5], [8.5, 25, 8.5], b),
         piece([4, 24, 4], [12, 31, 12], {'all': sh, 'up': None, 'down': None}, glow=on),
         piece([4.5, 30.5, 4.5], [11.5, 30.75, 11.5], {'up': sh, 'down': sh}, glow=on)]
    if on:
        e.append(piece([5, 24, 5], [11, 24.25, 11], {'down': 'shade_on'}, glow=True))
    return house_model(e, 'brass')


# ---------------------------------------------------------------------------- lights
def pendant(on):
    # Hanging from the ceiling: the white canopy, the cord, a frosted glass dome over the table, out or lit.
    g = 'glass_on' if on else 'glass_off'
    return house_model([piece([6, 15, 6], [10, 16, 10], {'all': 'enamel'}), piece([7.75, 11, 7.75], [8.25, 15, 8.25], {'all': 'flex'}),
                        piece([7, 10.5, 7], [9, 11.5, 9], {'all': 'brass'}),
                        piece([6, 9, 6], [10, 10.5, 10], {'all': g}, glow=on), piece([5, 6, 5], [11, 9, 11], {'all': g}, glow=on)], g)


def ceiling_light(on):
    g = 'glass_on' if on else 'glass_off'
    return house_model([piece([3.5, 15.5, 3.5], [12.5, 16, 12.5], {'all': 'brass'}),
                        piece([4, 14, 4], [12, 15.5, 12], {'all': g}, glow=on), piece([5, 13, 5], [11, 14, 11], {'all': g}, glow=on),
                        piece([7.5, 12.75, 7.5], [8.5, 13, 8.5], {'all': 'brass'})], g)


# ---------------------------------------------------------------------------- foyer and study
def coat_hooks():
    # The oak rail on the wall with three brass hooks; his parka and her cardigan hanging from the outer two, a scarf from the middle.
    b = {'all': 'brass'}
    e = [piece([1, 11, 14], [15, 13, 16], {'all': 'oak'})]
    for x in (3.5, 7.5, 11.5):
        e += [piece([x, 11.5, 13], [x + 1, 12.5, 14], b), piece([x, 12.5, 12.5], [x + 1, 13.5, 13.25], b)]
    e += [piece([1.5, 1, 11], [6.5, 12, 15], {'all': 'parka'}, full=('north',)), piece([2.5, 11, 12.5], [5.5, 13, 14], {'all': 'parka'}),
          piece([9.5, 3, 12], [14.5, 12, 15], {'all': 'cardigan'}, full=('north',)),
          piece([7, 4, 13], [9, 12, 13.75], {'all': 'scarf'}), piece([7.25, 4.5, 13.75], [8.75, 11.5, 14], {'all': 'scarf'})]
    return house_model(e, 'oak')


def shoe_bench():
    # A small oak bench by the door, the shelf under it with three pairs of shoes: her sneakers, his boots, her flats.
    o = {'all': 'oak'}
    e = [piece([1, 7, 6], [15, 9, 15], o), piece([1, 0, 6], [2.5, 7, 15], o), piece([13.5, 0, 6], [15, 7, 15], o),
         piece([2.5, 1.5, 6.5], [13.5, 2.5, 14.5], o)]
    for x, tex, h in ((3, 'sneaker', 1.75), (6.75, 'boot', 3.5), (10.5, 'flat', 1.25)):
        e += [piece([x, 2.5, 8], [x + 1.25, 2.5 + h, 12], {'all': tex}), piece([x + 1.5, 2.5, 8.5], [x + 2.75, 2.5 + h, 12.5], {'all': tex})]
    return house_model(e, 'oak')


def desk():
    # The oak writing desk: a drawer pedestal on the east, a panel leg on the west, the modesty panel; papers and a mug on top.
    o = {'all': 'oak'}
    return house_model([piece([0, 13, 3], [16, 15, 16], o),
                        piece([10, 0, 3.5], [15.5, 13, 16], {'all': 'oak', 'north': 'desk_front'}, local=('north',)),
                        piece([0.5, 0, 3.5], [2, 13, 16], o), piece([2, 5, 14.5], [10, 13, 15.5], o),
                        piece([2, 15, 5], [8, 15.1, 10], {'all': 'papers'}, full=('up',), rot=('y', -22.5, [5, 15, 7.5])),
                        piece([11, 15, 9], [13, 17.5, 11], {'all': 'mug', 'up': 'black'}), piece([13, 15.5, 9.5], [13.75, 17, 10.5], {'all': 'mug'})],
                       'oak')


def desk_chair():
    # A nineties office chair: five black legs from the hub, the gas column, a charcoal seat and back; the sitter faces north.
    k = {'all': 'black'}
    e = []
    # Five legs about the hub, as near a fifth of a turn apart as the model's turns allow: 0, 67.5, 135, 225 and 292.5 degrees.
    px, pz, nx, nz = ([8, 0.5, 7.5], [14, 1.5, 8.5]), ([7.5, 0.5, 8], [8.5, 1.5, 14]), ([2, 0.5, 7.5], [8, 1.5, 8.5]), ([7.5, 0.5, 2], [8.5, 1.5, 8])
    for (lo, hi), ang in ((px, 0), (pz, 22.5), (pz, -45), (nx, -45), (nz, -22.5)):
        e.append(piece(lo, hi, k, rot=('y', ang, [8, 1, 8]) if ang else None))
    e += [piece([7, 1, 7], [9, 3, 9], k), piece([7.5, 3, 7.5], [8.5, 8, 8.5], {'all': 'chrome'}),
          piece([3, 8, 3], [13, 10, 13], {'all': 'office'}), piece([7.5, 8.5, 12.5], [8.5, 14, 13.5], k),
          piece([3.5, 13, 12], [12.5, 22, 14], {'all': 'office'})]
    return house_model(e, 'office')


def bookcase():
    # The oak bookcase, one cell, to thirty-one: four shelves of books in the couple's muted colors, a gap, one lying flat.
    o = {'all': 'oak'}
    e = [piece([1, 0, 9], [2, 31, 16], o), piece([14, 0, 9], [15, 31, 16], o), piece([2, 0, 15], [14, 31, 16], o)]
    e += [piece([2, y, 9], [14, y + 1, 15], o) for y in (0, 8, 15.5, 23, 30)]
    rnd = random.Random(3200)
    for shelf, (y0, y1) in enumerate(((1, 8), (9, 15.5), (16.5, 23), (24, 30))):
        x, end, n = 2.25, 9.25 if shelf == 1 else 13.75, 0
        while x < end - 0.75:
            w = min(rnd.choice([2, 2.5, 3, 3.5, 4]), end - x); h = y1 - y0 - rnd.choice([0.5, 1, 1.5, 2]); n += 1
            if shelf == 3 and n == 3:
                x += 2.5; continue
            u = rnd.randrange(0, 12)
            e.append(piece([x, y0, 10], [x + w, y0 + h, 14.75], {'all': 'pages', 'north': 'spines'},
                           uv={'north': [u, 0, u + min(w, 16 - u), h]}))
            x += w + 0.1
    e += [piece([9.75, 9, 10], [13.75, 10, 14.5], {'all': 'pages', 'up': 'spines'}), piece([10, 10, 10.5], [13.5, 11, 14], {'all': 'pages', 'up': 'spines'})]
    return house_model(e, 'oak')


# ---------------------------------------------------------------------------- garage
def workbench():
    # Stan's workbench in the garage: a two-by top on four legs, a shelf under, the vice bolted at the west end; the pegboard over it
    # with the tools hung in their outlines.
    w = {'all': 'bench_top'}
    e = [piece([0, 12, 4], [16, 14, 16], w)]
    e += [piece([x, 0, z], [x + 2, 12, z + 2], w) for x in (0.5, 13.5) for z in (4.5, 13.5)]
    e += [piece([1, 3, 5], [15, 4, 15], w), piece([0, 14, 15], [16, 30, 16], {'all': 'bench_top', 'north': 'pegboard'}, full=('north',))]
    v = {'all': 'vice'}
    e += [piece([1, 14, 4], [5, 17, 6.5], v), piece([1.5, 14, 6.5], [4.5, 15.5, 10], v),
          piece([2.5, 15, 1.5], [3.5, 16, 4], {'all': 'chrome'}), piece([1, 15, 1.5], [5, 15.75, 2.25], {'all': 'chrome'})]
    return house_model(e, 'bench_top')


def shelf():
    # Gray steel utility shelving: four posts, four shelves; paint cans, a red toolbox, a jug of washer fluid, a folded blue tarp.
    p = {'all': 'perforated'}
    e = [piece([x, 0, z], [x + 1, 31, z + 1], p) for x in (1, 14) for z in (6, 15)]
    e += [piece([1, y, 6], [15, y + 1, 16], p) for y in (1, 9.5, 18, 26.5)]
    can = {'all': 'paint_can', 'up': 'stainless', 'down': 'stainless'}
    e += [piece([2.5, 2, 8], [6.5, 7, 12], can, full=('north',)), piece([7, 2, 9], [11, 7, 13], can, full=('north',)),
          piece([11.5, 2, 7.5], [14, 4.5, 10], can),
          piece([2.5, 10.5, 8], [11, 14.5, 14], {'all': 'toolbox'}, full=('north',)), piece([5, 14.5, 10.5], [8.5, 15.5, 11.5], {'all': 'black'}),
          piece([3, 19, 8], [7, 25, 12], {'all': 'jug'}, full=('north',)), piece([4.5, 25, 9.5], [5.5, 26, 10.5], {'all': 'magnet_red'}),
          piece([8, 19, 7.5], [13.5, 21.5, 15], {'all': 'tarp'}), piece([8.5, 21.5, 8], [13, 23, 14.5], {'all': 'tarp'}),
          piece([3, 27.5, 7.5], [9, 30, 14], {'all': 'card', 'north': 'card_back', 'south': 'card_back', 'up': 'card_top'},
                uv={'north': taped(6, 2.5), 'south': taped(6, 2.5), 'up': taped(6, 6.5)})]
    return house_model(e, 'perforated')


def water_heater():
    # The water heater in the garage corner: a round tank built of crossed boxes, its label, the cold and hot pipes in copper, the
    # relief valve on its side with the drain line to the floor.
    h = {'all': 'heater'}
    e = [piece([3, 1, 4.5], [13, 27, 11.5], h),
         piece([4.5, 1, 3], [11.5, 27, 13], {'all': 'heater', 'north': 'heater', 'up': None}),
         piece([3.5, 1, 3.5], [12.5, 27, 12.5], {'all': 'heater', 'up': None}),
         piece([4, 27, 4], [12, 28, 12], h), piece([4, 0, 4], [12, 1, 12], {'all': 'kick'})]
    e += [piece([4.25, 10, 2.9], [11.75, 18, 3], {'north': 'heater_label'}, full=('north',))]
    cu = {'all': 'copper'}
    e += [piece([5.5, 28, 9], [6.5, 32, 10], cu), piece([9.5, 28, 9], [10.5, 32, 10], cu),
          piece([12.5, 22, 7.5], [14.5, 23, 8.5], {'all': 'brass'}), piece([14, 2, 7.5], [15, 23, 8.5], cu),
          piece([6, 3, 2.25], [7, 5, 3], {'all': 'brass'})]
    return house_model(e, 'heater')


def sump():
    # The sump pit's lid set flush in the garage floor, and the white discharge pipe standing up out of it at the back.
    return house_model([piece([3, 0, 3], [13, 0.25, 13], {'up': 'sump_lid', 'down': 'sump_lid'}, local=('up',)),
                        piece([7, 0, 11.5], [9, 6, 13.5], {'all': 'pvc'}), piece([6.75, 3, 11.25], [9.25, 4, 13.75], {'all': 'pvc'})], 'pvc')


# ---------------------------------------------------------------------------- vehicles
def body_side(lo, hi, cell, paint_, side):
    """The lower body's long side faces, one piece per cell, each showing its own cell's share of the vehicle's side picture; the
    east face mirrored so the nose is at the north on both sides."""
    out = []
    for z0 in range(-16, 32, 16):
        a, b = max(lo[2], z0), min(hi[2], z0 + 16)
        if b <= a:
            continue
        c = cell + (z0 + 16) // 16
        tex = f'{side}_{c}'
        uv = {'west': [a - z0, 16 - hi[1], b - z0, 16 - lo[1]], 'east': [b - z0, 16 - hi[1], a - z0, 16 - lo[1]]}
        faces = {'all': paint_, 'west': tex, 'east': tex}
        if a > lo[2]:
            faces['north'] = None
        if b < hi[2]:
            faces['south'] = None
        out.append(piece([lo[0], lo[1], a], [hi[0], hi[1], b], faces, uv=uv))
    return out


def steps(x0, x1, z0, z1, y0, top, paint_):
    """Side glass under a sloping windshield: boxes stepping up (or down) under the glass's line, top(z) the line's height."""
    out, z = [], z0
    while z < z1 - 1e-6:
        b = min(z + 1.5, z1)
        h = min(top(z), top(b)) - .25
        if h > y0 + .2:
            out.append(piece([x0, y0, z], [x1, h, b], {'all': paint_, 'east': 'car_glass' if paint_ == 'car_paint' else 'truck_glass',
                                                       'west': 'car_glass' if paint_ == 'car_paint' else 'truck_glass'}))
        z = b
    return out


def wheels(zc, r, width=1.75, tex='car_wheel'):
    return [piece([x, 0, zc - r], [x + width, 2 * r, zc + r], {'all': 'tyre', 'east': tex, 'west': tex}, full=('east', 'west'))
            for x in (0.5, 31.5 - width)]


def car(front, lit=False):
    """His dark green sedan, parked nose north, two cells wide and four long, in two models: the front half (0, headlights off; 1,
    on) spans its own cell and the cell north of it, nose at z -16; the rear half, two cells south of it, the same. Front and rear
    meet at the rear half's z -16."""
    p, g = 'car_paint', 'car_glass'
    e = []
    if front:
        e += body_side([1.5, 3, -15], [30.5, 12, 16], 0, p, 'car_side')
        e += [piece([1, 3, -16], [31, 6.5, -15], {'all': 'bumper'}), piece([1, 2.5, -15], [31, 3, 16], {'all': 'black', 'up': None})]
        e += [piece([11, 7, -15.25], [21, 10, -15], {'north': 'car_grille'}, full=('north',)),
              piece([2.5, 7.5, -15.25], [10, 10.5, -15], {'north': 'headlight_on' if lit else 'headlight_off'}, full=('north',), glow=lit),
              piece([22, 7.5, -15.25], [29.5, 10.5, -15], {'north': 'headlight_on' if lit else 'headlight_off'}, full=('north',), glow=lit,
                    uv={'north': [16, 0, 0, 16]})]
        # The windshield from the hood at z -4 up to the roof, its side glass stepping up under it; the cabin and the roof.
        e.append(piece([3.5, 12, -4], [28.5, 12.6, -4 + 9 * math.sqrt(2)], {'all': p, 'up': g}, rot=('x', -45, [16, 12, -4])))
        e += steps(3.5, 28.5, -4, 5, 12, lambda z: 12 + (z + 4), p)
        e += [piece([3.5, 12, 5], [28.5, 20.5, 16], {'all': p, 'east': g, 'west': g}),
              piece([4, 20.5, 4.75], [28, 21.25, 16], {'all': p}),
              piece([3.25, 12, 13.25], [28.75, 20.5, 14.75], {'all': 'black'}),
              piece([0.25, 13, -2.5], [3.5, 15, -0.75], {'all': p, 'north': 'side_mirror'}, full=('north',)),
              piece([28.5, 13, -2.5], [31.75, 15, -0.75], {'all': p, 'north': 'side_mirror'}, full=('north',))]
        e += wheels(-8, 4.5)
        return house_model(e, p)
    e += body_side([1.5, 3, -16], [30.5, 12, 15], 2, p, 'car_side')
    e += [piece([1, 3, 15], [31, 6.5, 16], {'all': 'bumper'}), piece([1, 2.5, -16], [31, 3, 15], {'all': 'black', 'up': None}),
          piece([2.5, 7.5, 15], [9.5, 11, 15.25], {'south': 'taillight'}, full=('south',)),
          piece([22.5, 7.5, 15], [29.5, 11, 15.25], {'south': 'taillight'}, uv={'south': [16, 0, 0, 16]}),
          piece([12.5, 6.75, 15], [19.5, 10.5, 15.25], {'south': 'plate'}, full=('south',)),
          piece([3.5, 12, -16], [28.5, 20.5, -2], {'all': p, 'east': g, 'west': g}),
          piece([4, 20.5, -16], [28, 21.25, -1.5], {'all': p}),
          piece([3.5, 21, -1.5], [28.5, 21.6, -1.5 + 8 * math.sqrt(2)], {'all': p, 'up': g}, rot=('x', 45, [16, 21, -1.5]))]
    e += steps(3.5, 28.5, -2, 6.5, 12, lambda z: 21 - (z + 1.5), p)
    e += wheels(8, 4.5)
    return house_model(e, p)


def bed_walls(z0, z1, cell):
    # The pickup bed's two side walls: the body's side picture outside, the black liner inside.
    out = body_side([1.5, 4, z0], [3, 16, z1], cell, 'truck_paint', 'truck_side') + body_side([29, 4, z0], [30.5, 16, z1], cell, 'truck_paint', 'truck_side')
    for q in out:
        q['faces']['east' if q['from'][0] < 16 else 'west']['texture'] = '#bedliner'
        q['faces']['east' if q['from'][0] < 16 else 'west'].pop('uv', None)
    return out


def truck(front, lit=False):
    """Stan's faded pickup, the same scheme as the car but taller: the front half the hood and the cab to twenty-eight, the rear half
    the open bed with his toolbox across it."""
    p, g = 'truck_paint', 'truck_glass'
    e = []
    if front:
        e += body_side([1.5, 4, -15], [30.5, 16, 13], 0, p, 'truck_side')
        e += [piece([0.5, 3, -16], [31.5, 6.5, -15], {'all': 'chrome'}), piece([1, 3, -15], [31, 4, 16], {'all': 'black', 'up': None}),
              piece([7, 7.5, -15.25], [25, 14, -15], {'north': 'truck_grille'}, full=('north',))]
        for x0, x1 in ((2, 7), (25, 30)):
            e.append(piece([x0, 9, -15.25], [x1, 13.5, -15], {'north': 'headlight_on' if lit else 'truck_light_off'}, full=('north',), glow=lit))
        e.append(piece([2.5, 16, -1.6], [29.5, 16 + 12 / math.cos(math.radians(22.5)), -1], {'all': p, 'north': g}, rot=('x', 22.5, [16, 16, -1])))
        e += steps(2.5, 29.5, -1, 4, 16, lambda z: 16 + (z + 1) / math.tan(math.radians(22.5)), p)
        e += [piece([2.5, 16, 4], [29.5, 27.5, 13], {'all': p, 'east': g, 'west': g, 'south': g}),
              piece([2.5, 27.5, 3.5], [29.5, 28.5, 13], {'all': p}),
              piece([-0.5, 18, 0], [2.5, 22, 1.5], {'all': 'chrome', 'north': 'side_mirror'}, full=('north',)),
              piece([29.5, 18, 0], [32, 22, 1.5], {'all': 'chrome', 'north': 'side_mirror'}, full=('north',))]
        # The bed's first stretch behind the cab.
        e += bed_walls(13.5, 16, 0) + [piece([3, 6, 13.5], [29, 7, 16], {'all': 'bedliner'}), piece([3, 7, 13], [29, 16, 13.5], {'all': 'bedliner'})]
        e += wheels(-8, 5, tex='truck_wheel')
        return house_model(e, p)
    e += bed_walls(-16, 14.5, 2)
    e += [piece([3, 6, -16], [29, 7, 14.5], {'all': 'bedliner'}), piece([1, 3, -16], [31, 6, 14.5], {'all': 'black', 'up': None}),
          piece([1.5, 4, 14.5], [30.5, 16, 16], {'all': p, 'south': 'tailgate', 'north': 'bedliner'}, full=('south',)),
          piece([1.25, 8.5, 15], [3.25, 14, 16.25], {'all': 'taillight'}), piece([28.75, 8.5, 15], [30.75, 14, 16.25], {'all': 'taillight'}),
          piece([0.5, 2.5, 16], [31.5, 5.5, 17], {'all': 'chrome'}),
          piece([12, 2.75, 17], [20, 5.25, 17.25], {'south': 'plate'}, full=('south',)),
          piece([1, 16, -16], [31, 20, -11.5], {'all': 'diamond'})]
    e += wheels(4, 5, tex='truck_wheel')
    # The faces at the north edge meet the front half's bed and are never seen; left off, they cannot fight each other.
    for q in e:
        if q['from'][2] == -16:
            q['faces'].pop('north', None)
    return house_model(e, p)


def solid_model():
    # Nothing to see: the invisible filler for the vehicles' and the bed's other cells, there only to be stood against.
    return {'textures': {'particle': P + 'car_paint'}, 'elements': []}


# ============================================================================ the review's art pass: the house from outside, both baths,
# the bedroom, the garage, the other and the deer
# The house Stan built is a tall, narrow, three-storey frame house of the early nineties: gray lap siding over a poured foundation,
# white corner boards, casings and fascia, a pitched roof of dark three-tab shingle with a K-style gutter, double-hung windows with
# louvered shutters on the front, a coach lantern by the door, a steel sectional garage door. Mark's bath upstairs is the older-looking
# one, its fixtures almond, a hex mosaic floor and white wall tile round a tub with a shower; Kelly's below has the fittings she needs.
# Every large surface comes in several drawn variants, which the block states pick among by position.

def wobble(im, seed, n, k):
    rnd = random.Random(seed)
    for _ in range(n):
        x, y = rnd.randrange(16), rnd.randrange(16)
        dot(im, x, y, shade(im.getpixel((x, y)), rnd.choice(k))[:3])
    return im


def siding_var(seed, joint=None, nail=None):
    # The same four lap courses as people_siding, lit along each top edge and shadowed under the next, so any two blocks of either meet
    # course to course; a variant has a butt joint in one course (a dark seam with its caulk bead), and it may show the nail that holds it.
    base = '#9aa2a6'
    im = new(base=base, seed=seed, spread=2)
    for course in range(4):
        y0 = course * 4
        for x in range(16):
            dot(im, x, y0, shade(base, 10)[:3]); dot(im, x, y0 + 3, shade(base, -30)[:3]); dot(im, x, y0 + 2, shade(base, -10)[:3])
    if joint:
        x, course = joint
        for dy in range(3):
            dot(im, x, course * 4 + dy, shade(base, -20)[:3])
        dot(im, x + 1, course * 4 + 1, shade(base, 6)[:3])
    if nail:
        dot(im, nail[0], nail[1] * 4 + 1, shade(base, -16)[:3])
    return im


def shingle_var(seed, worn=None):
    # Three-tab asphalt shingle in four courses, the slots of every second one over the tabs of the last, each tab its own shade of the dark
    # granules, and in one look a tab worn paler. 0.4.843: the slots are at the same places in every look, and the tab that runs on into the next
    # block has one shade in all of them; they had met at the blocks' edges in slivers.
    base = '#3e3a3a'
    im = new(base=base, seed=seed, spread=4); rnd = random.Random(seed + 1); same = random.Random(2535)
    for row in range(4):
        off = 4 * (row % 2); tones = [same.randint(-3, 3) if off else rnd.randint(-5, 5), rnd.randint(-5, 5)]
        for x in range(16):
            tab, u = (x + off) // 8 % 2, (x + off) % 8
            k = tones[tab] + (10 if (row, tab) == worn else 0)
            for dy in range(3):
                dot(im, x, row * 4 + dy, '#2a2627' if u == 0 else shade(im.getpixel((x, row * 4 + dy)), k)[:3])
            dot(im, x, row * 4 + 3, '#242122')
    for n, (x, y) in enumerate(tile_marks.strewn(rnd, 10, 3.5, lambda x, y: y % 4 != 3 and (x + y // 4 % 2 * 4) % 8)):
        dot(im, x, y, shade(im.getpixel((x, y)), (-7, 7)[n % 2])[:3])
    return im


def foundation(seed, hole=None, crack=False, patch=False):
    # Poured concrete, a shade warmer than the garage's: the faint lip where two form panels met, the sill's shadow along the top, the splash of
    # the ground along the foot. 0.4.843: a hole the form's tie left, a hair crack and a rough place are in blocks here and there; four holes had
    # been in every one, the same bent crack in every fourth.
    base = '#9e978b'
    im = new(base=base, seed=4121, spread=2)
    for n, (x, y) in enumerate(tile_marks.strewn(random.Random(seed), 15, 3)):
        dot(im, x, y, shade(base, (-8, 6, -5)[n % 3])[:3])
    for x in range(16):
        for y, k in ((0, -30), (1, -12), (8, 5), (9, -9), (14, -7), (15, -15)):
            dot(im, x, y, shade(base, k + (x * 5 + y) % 3 - 1)[:3])
    if hole:
        x, y = hole
        dot(im, x, y, shade(base, -36)[:3]); dot(im, x + 1, y, shade(base, -26)[:3]); dot(im, x, y + 1, shade(base, 9)[:3]); dot(im, x + 1, y + 1, shade(base, 12)[:3])
    if crack:
        im = looks.crack(im, (9, 3), (0, 1), 10, 34, -28)
    if patch:
        im = tile_marks.drawn(im, (3, 10), ('  -  --   ', '--=--=--- ', ' -----==- ', '     -- - '), {'=': -11, '-': -6})
    return im


def corner_board(seed, nail=None, knot=None, check=None):
    # The corner boards: two painted one-by boards meeting on the corner, seen face on, the seam between them, the grain faint under
    # the paint; here and there a nail head, the ghost of a knot or a short check.
    base = '#eeebe3'
    im = new(base=base, seed=seed, spread=1); rnd = random.Random(seed + 1)
    for _ in range(5):
        x = rnd.randrange(16)
        for y in range(16):
            if rnd.random() < .6:
                dot(im, x, y, shade(base, -5)[:3])
    for y in range(16):
        dot(im, 0, y, '#fbfaf6'); dot(im, 7, y, '#c8c4ba'); dot(im, 8, y, '#faf8f2'); dot(im, 15, y, '#c4c0b6')
    if nail:
        dot(im, *nail, '#c2beb3')
    if knot:
        im = tile_marks.drawn(im, knot, ('--  ', '-=- ', '-==-', ' -- '), {'=': rgb('#dfd6c4'), '-': rgb('#e6e0d2')})
    if check:
        x, y = check
        for i, (dx, c) in enumerate(((0, '#dedad0'), (0, '#d0ccc1'), (0, '#d0ccc1'), (1, '#d6d2c8'), (1, '#dedad0'))):
            dot(im, x + dx, y + i, c)
    return im


def fascia(seed, joint=None, nail=None):
    # The fascia: the metal drip edge along the top (lit on its lip, its shadow under it), then the painted one-by-eight with its grain
    # running along it, the shadow where it meets the soffit. 0.4.843: the plain board has no nails; a joint or a nail is in one here and there.
    base = '#efede6'
    im = new(base=base, seed=seed, spread=1); rnd = random.Random(seed + 1)
    for x in range(16):
        dot(im, x, 0, '#f8f8f6'); dot(im, x, 1, '#e2e2de'); dot(im, x, 2, '#cacac6'); dot(im, x, 3, '#aeaca6')
        dot(im, x, 15, '#c6c2b8'); dot(im, x, 14, '#e2dfd6')
    for _ in range(4):
        y = rnd.randrange(5, 13)
        for x in range(16):
            if rnd.random() < .55:
                dot(im, x, y, shade(base, -5)[:3])
    if joint is not None:
        for y in range(4, 15):
            dot(im, joint, y, '#cdc9bf')
        dot(im, joint + 1, 4, '#faf9f4')
    if nail:
        dot(im, *nail, '#c0bcb1'); dot(im, nail[0], nail[1] + 1, '#e2ddd0')
    return im


def soffit(seed, vented):
    # Aluminum soffit under the eaves: its long V-grooves, and on a vented panel here and there three rows of small perforations. 0.4.843: they had
    # been on two panels of three, as so many boxes of dots, and a cross seam in every third had ended at its block's edges.
    base = '#e4e2dc'
    im = new(base=base, seed=seed, spread=1)
    for y in range(16):
        for x in range(16):
            if x % 4 == 0:
                dot(im, x, y, '#c8c6c0')
            elif x % 4 == 1:
                dot(im, x, y, '#f2f1ec')
            elif vented and x % 4 == 2 and y in (6, 8, 10):
                dot(im, x, y, '#b2b0a9')
    return im


def ceiling(seed, pop=None):
    # The ceilings: painted drywall, whiter than the walls, with the light knockdown stipple Stan's drywall man rolled on; here and there a nail
    # pop. 0.4.843: the stipple lies evenly and runs on over every edge; smooth bands, meant for taped seams, had ended at their block's edges and
    # shown the grid.
    base = '#efebe3'
    im = new(base=base, seed=seed, spread=1)
    for x, y in tile_marks.strewn(random.Random(seed + 1), 26, 2.2):
        dot(im, x, y, shade(base, 6)[:3]); dot(im, (x + 1) % 16, (y + 1) % 16, shade(base, -6)[:3])
    if pop:
        x, y = pop
        dot(im, x, y, shade(base, -10)[:3]); dot(im, x + 1, y, shade(base, -4)[:3]); dot(im, x, y + 1, shade(base, 4)[:3])
    return im


def boards_var(seed, joints, knot=None):
    # The oak boards again, with their end joints in other places, so the floor stops repeating block by block.
    base = '#b88a54'
    im = new(base=base, seed=seed, spread=4); rnd = random.Random(seed + 1)
    for y in (3, 7, 11, 15):
        for x in range(16):
            dot(im, x, y, shade(base, -38)[:3])
    for row, x in enumerate(joints):
        for dy in range(3):
            dot(im, x, row * 4 + dy, shade(base, -30)[:3])
    for _ in range(10):
        y = rnd.randrange(16)
        if y % 4 != 3:
            x = rnd.randrange(14)
            dot(im, x, y, shade(base, -14)[:3]); dot(im, x + 1, y, shade(base, -14)[:3])
    if knot:
        x, y = knot
        dot(im, x, y, shade(base, -36)[:3]); dot(im, x + 1, y, shade(base, -22)[:3]); dot(im, x - 1, y, shade(base, -16)[:3])
    return im


def hex_mosaic(seed, accents=(), chip=None):
    # Mark's bath floor: one-inch hexagons of white porcelain set in gray grout, each a shade of its own.
    tile, grout = '#efede6', '#a6a49e'
    centers = [(2 + 4 * i + 2 * (j % 2), 2 + 4 * j) for i in range(4) for j in range(4)]
    rnd = random.Random(seed)
    tone = {c: rnd.randint(-4, 3) for c in centers}
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            ds = []
            for c in centers:
                dx = (x + .5 - c[0] - .5 + 8) % 16 - 8
                dy = (y + .5 - c[1] - .5 + 8) % 16 - 8
                ds.append((math.hypot(dx * 1.15, dy), c))
            ds.sort()
            (d1, c1), (d2, _) = ds[0], ds[1]
            if d2 - d1 < .55:
                im.putpixel((x, y), shade(grout, rnd.randint(-2, 2)))
            else:
                k = tone[c1] + rnd.randint(-1, 1) - (18 if c1 in accents else 0)
                if (x, y) == (c1[0] - 1, c1[1] - 1):
                    k += 6
                im.putpixel((x, y), shade(tile, k))
    if chip:
        dot(im, chip[0], chip[1], '#c8c6be')
    return im


def octagon_dot(seed, crack=False, odd=None):
    # Kelly's bath floor: two-inch white octagons with a small slate square set where four of them meet.
    tile, grout, dot_ = '#ebe9e2', '#b0aea8', '#5e6a74'
    rnd = random.Random(seed)
    tone = {(i, j): rnd.randint(-3, 3) for i in range(2) for j in range(2)}
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            u, v = x % 8, y % 8
            near = min(u, 8 - u) + min(v, 8 - v)
            if near <= 2:
                im.putpixel((x, y), shade(dot_, rnd.randint(-3, 3) + (6 if (u, v) == (1, 1) else 0)))
            elif u == 0 or v == 0:
                im.putpixel((x, y), shade(grout, rnd.randint(-2, 2)))
            else:
                k = tone[(x // 8, y // 8)] + rnd.randint(-1, 1) + (5 if (u, v) in ((2, 1), (1, 2)) else 0)
                if odd == (x // 8, y // 8):
                    k -= 5
                im.putpixel((x, y), shade(tile, k))
    if crack:
        im = tile_marks.drawn(im, (10, 10), ('-=   ', '  =  ', '  =  ', '  -  ', '   - '), {'=': rgb('#c0bcb4'), '-': rgb('#d6d3cb')})
    return im


def glossy_tile(seed, scum=False, odd=None):
    # The wall tile: four-inch glossy white squares, the light caught at each one's top left, grout a warm gray.
    tile, grout = '#f3f1ec', '#c8c5bd'
    rnd = random.Random(seed)
    tone = {(i, j): rnd.randint(-3, 3) for i in range(4) for j in range(4)}
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            u, v = x % 4, y % 4
            if u == 3 or v == 3:
                im.putpixel((x, y), shade(grout, rnd.randint(-2, 2)))
            else:
                k = tone[(x // 4, y // 4)] + (10 if (u, v) == (0, 0) else 4 if (u, v) in ((1, 0), (0, 1)) else -3 if (u, v) == (2, 2) else 0)
                if odd == (x // 4, y // 4):
                    k -= 6
                im.putpixel((x, y), shade(tile, k))
    if scum:
        for x in range(16):
            for y in (14, 15):
                if rnd.random() < .5:
                    dot(im, x, y, shade(im.getpixel((x, y)), -7)[:3])
    return im


def tile_cap(seed):
    # The top course: the painted wall above, the bullnose tile rounding over (lit on its crown), then two rows of the field tile.
    im = glossy_tile(seed)
    wall = plaster_wall()
    for y in range(4):
        for x in range(16):
            im.putpixel((x, y), wall.getpixel((x, y)))
    for x in range(16):
        dot(im, x, 3, shade(wall.getpixel((x, 3)), -10)[:3])
        dot(im, x, 4, '#ffffff' if x % 4 != 3 else '#d8d6d0'); dot(im, x, 5, '#f6f4f0' if x % 4 != 3 else '#c8c5bd')
    return im


def plaster_base(kind=None):
    # The painted wall at a room's floor: the gloss baseboard with its rounded top and the quarter-round's shadow at the floor; on one
    # a duplex outlet, on another the louvered register of the forced-air heat. 0.4.843: either is in a wall here and there, not in every
    # second block, and the outlet's two sockets no longer read as a letter.
    im = plaster_wall()
    for x in range(16):
        dot(im, x, 11, shade(im.getpixel((x, 11)), -9)[:3])
        dot(im, x, 12, '#fdfcf8'); dot(im, x, 13, '#f2f0ea'); dot(im, x, 14, '#e8e5dd'); dot(im, x, 15, '#c4c0b6')
    if kind == 'outlet':
        fill(im, 6, 4, 10, 9, '#f8f6ef')
        for i in range(4):
            dot(im, 6 + i, 9, '#d3cdc1')
        for y in range(5, 10):
            dot(im, 10, y, '#d9d3c7')
        for y in (5, 7):
            dot(im, 7, y, '#a09a8e'); dot(im, 8, y, '#a09a8e')
    elif kind == 'register':
        fill(im, 3, 6, 12, 11, '#ece8de')
        for x in range(3, 12):
            dot(im, x, 6, '#f8f5ed'); dot(im, x, 10, '#cdc8bc')
        for x in range(4, 11):
            dot(im, x, 7, '#aaa498'); dot(im, x, 9, '#aaa498')
    return im


def drywall_raw(seed, joint=False, wiped=False, thin=False):
    # The garage's walls: drywall hung and taped but never painted. The paper's gray-white, the mud in a pale band over the seam between one row of
    # sheets and the next, and a spot of it over each screw along a stud. 0.4.843: the seam and the screws are at the same places in every look, so
    # that they run on along the wall; a carpenter's mark that read as a cross is gone, and the bands that ended in the middle of the wall. In the
    # further looks two sheets meet, or the knife was wiped on the paper.
    base, mud = '#d4d2ca', '#e4e1d8'
    im = new(base=base, seed=seed, spread=2)
    for x in range(16):
        for y, k in ((0, -1), (1, 0), (2, -8), (14, -8), (15, 0)):
            dot(im, x, y, shade(mud, k + (x * 7 + y) % 3 - 1)[:3])
    for y in (5, 8, 11):
        dot(im, 11, y, shade(mud, -5)[:3]); dot(im, 12, y, shade(mud, -9)[:3])
    if joint:
        for y in range(16):
            seam = y < 3 or y > 13   # where it runs into the seam above and below there is no thin edge
            for x, k in ((3 if y < 8 else 6, y % 2 - 8), (4, 0), (5, 1)):
                dot(im, x, y, shade(mud, max(k, -1) if seam else k)[:3])
    if wiped:
        im = tile_marks.drawn(im, (2, 5), ('  --    ', ' -===-- ', '--=====-', '  --==- ', '     -- '), {'=': rgb('#dfdcd3'), '-': rgb('#dad7cf')})
    if thin:
        im = tile_marks.drawn(im, (3, 9), ('  -=--  ', '-==-=== ', ' --=--=-', '   -    '), {'=': rgb('#dddad1'), '-': rgb('#d9d6ce')})
    return im


def joists(seed, stamp=False, knot=None):
    # The garage's ceiling, open to the floor above: two-by-eight joists at sixteen inches, their undersides lit, their sides in
    # shadow, and the dark of the subfloor between them. 0.4.843: the mill's stamp is faint, in brown ink and on a joist here and there; it had
    # been violet, on every third, beside a length of white cable that led nowhere.
    wood, gap = '#c6a672', '#3a332c'
    im = Image.new('RGBA', (16, 16)); rnd = random.Random(seed)
    for y in range(16):
        for x in range(16):
            u = x % 8
            if u in (0, 1, 2):
                k = {0: 6, 1: 0, 2: -12}[u] + rnd.randint(-3, 3)
                im.putpixel((x, y), shade(wood, k))
            elif u == 3:
                im.putpixel((x, y), shade(wood, -48 + rnd.randint(-3, 3)))
            else:
                im.putpixel((x, y), shade(gap, rnd.randint(-4, 4)))
    tile_marks.grain(im, rnd, 6, (0, 1, 2, 8, 9, 10), (-8, 5), long=(3, 6))
    if stamp:
        im = tile_marks.drawn(im, (9, 4), ('t', 's', 's', ' ', 's', 't', ' ', 's', 's'), {'s': rgb('#a98a5c'), 't': rgb('#b59866')})
    if knot:
        x, y = knot
        dot(im, x, y, shade(wood, -34)[:3]); dot(im, x, y + 1, shade(wood, -22)[:3]); dot(im, x + 1, y, shade(wood, -20)[:3])
    return im


def review_materials():
    """The new blocks' pictures and the variants of the old ones, by the file name after people_ (block/people_<name>.png)."""
    m = {}
    m['siding_b'] = siding_var(4101, joint=(9, 1), nail=(7, 1))
    m['siding_c'] = siding_var(4102, joint=(12, 3))
    m['siding_d'] = siding_var(4103, joint=(7, 2), nail=(9, 2))
    m['shingle_b'] = shingle_var(4111)
    m['shingle_c'] = shingle_var(4112)
    m['shingle_d'] = shingle_var(4113, worn=(1, 1))
    m['foundation'] = foundation(4121)
    m['foundation_b'] = foundation(4122, hole=(6, 5))
    m['foundation_c'] = foundation(4123, crack=True)
    m['foundation_d'] = foundation(4124, patch=True)
    m['corner'] = corner_board(4131)
    m['corner_b'] = corner_board(4132, nail=(4, 11), knot=(10, 6))
    m['corner_c'] = corner_board(4133, nail=(12, 7), check=(3, 3))
    m['fascia'] = fascia(4141)
    m['fascia_b'] = fascia(4142, joint=10)
    m['fascia_c'] = fascia(4143, nail=(5, 8))
    m['soffit'] = soffit(4151, False)
    m['soffit_b'] = soffit(4152, True)
    m['soffit_c'] = soffit(4153, False)
    m['ceiling'] = ceiling(4161)
    m['ceiling_b'] = ceiling(4162)
    m['ceiling_c'] = ceiling(4163)
    m['ceiling_d'] = ceiling(4164, pop=(11, 12))
    m['boards_b'] = boards_var(4171, (9, 2, 13, 6))
    m['boards_c'] = boards_var(4172, (1, 11, 7, 14), knot=(5, 9))
    m['boards_d'] = boards_var(4173, (14, 6, 3, 10))
    m['bath_floor'] = hex_mosaic(4181)
    m['bath_floor_b'] = hex_mosaic(4182, chip=(9, 6))
    m['bath_floor_c'] = hex_mosaic(4183)
    m['bath_tile_b'] = octagon_dot(4191)
    m['bath_tile_b2'] = octagon_dot(4192, odd=(1, 0))
    m['bath_tile_b3'] = octagon_dot(4193, crack=True)
    m['wall_tile'] = glossy_tile(4201)
    m['wall_tile_b'] = glossy_tile(4202, odd=(2, 1))
    m['wall_tile_c'] = glossy_tile(4203, scum=True)
    m['wall_tile_cap'] = tile_cap(4204)
    m['wall_tile_cap_b'] = tile_cap(4205)
    m['plaster_base'] = plaster_base()
    m['plaster_base_b'] = plaster_base('outlet')
    m['plaster_base_c'] = plaster_base('register')
    m['drywall_raw'] = drywall_raw(4211)
    m['drywall_raw_b'] = drywall_raw(4212, joint=True)
    m['drywall_raw_c'] = drywall_raw(4213, wiped=True)
    m['drywall_raw_d'] = drywall_raw(4214, thin=True)
    m['joists'] = joists(4221)
    m['joists_b'] = joists(4222, stamp=True)
    m['joists_c'] = joists(4223, knot=(1, 4))
    return m


# Which pictures each block wears, picked by position (the block state lists them; the game chooses one per block by a hash of its
# place). The first is the block's own picture, which its item and particles use; one that is named several times is laid that much oftener.
# 0.4.843: the plain picture is laid the most and has no mark in it, the marked ones turn up here and there. They had been laid alike, so that the
# same socket, nail, crack or vent stood in every second or third block.
VARIANTS = {
    'siding': ['siding', 'siding_b', 'siding_c', 'siding_d'],
    'shingle': ['shingle'] * 5 + ['shingle_b'] * 5 + ['shingle_c'] * 5 + ['shingle_d'],
    'boards': ['boards'] * 4 + ['boards_b'] * 4 + ['boards_c'] + ['boards_d'] * 4,
    'foundation': ['foundation'] * 14 + ['foundation_b'] * 2 + ['foundation_c', 'foundation_d'],
    'corner': ['corner'] * 12 + ['corner_b', 'corner_c'],
    'fascia': ['fascia'] * 9 + ['fascia_b', 'fascia_c'],
    'soffit': ['soffit'] * 4 + ['soffit_b'] + ['soffit_c'] * 4,
    'ceiling': ['ceiling'] * 5 + ['ceiling_b'] * 5 + ['ceiling_c'] * 5 + ['ceiling_d'],
    'bath_floor': ['bath_floor'] * 8 + ['bath_floor_b'] + ['bath_floor_c'] * 8,
    'bath_tile_b': ['bath_tile_b'] * 12 + ['bath_tile_b2'] * 6 + ['bath_tile_b3'],
    'wall_tile': ['wall_tile'] * 8 + ['wall_tile_b'] * 3 + ['wall_tile_c'],
    'wall_tile_cap': ['wall_tile_cap', 'wall_tile_cap_b'],
    'plaster_base': ['plaster_base'] * 24 + ['plaster_base_b'] * 2 + ['plaster_base_c'],
    'drywall_raw': ['drywall_raw'] * 14 + ['drywall_raw_b'] * 2 + ['drywall_raw_c', 'drywall_raw_d'],
    'joists': ['joists'] * 12 + ['joists_b'] + ['joists_c'] * 2,
}
# The floors between storeys, a floor above and a ceiling below: the up face the floor's own picture, the down face the ceiling's.
TWO_FACED = {'floor_carpet': 'carpet', 'floor_boards': 'boards'}
# The new simple blocks, in the order PeopleLightsRegistry.MATERIAL_NAMES lists them after the first twelve.
NEW_MATERIALS = ['foundation', 'corner', 'fascia', 'soffit', 'ceiling', 'floor_carpet', 'floor_boards', 'bath_floor', 'bath_tile_b',
                 'wall_tile', 'wall_tile_cap', 'plaster_base', 'drywall_raw', 'joists']


# ---------------------------------------------------------------------------- the review's fittings: pictures
ALMOND, SHUTTER, VINYL, LINEN = '#e6d9c0', '#3f4d47', '#b9c0bc', '#ddd5c4'


def sash():
    # The window's painted wood: white, its edge lit, a fine groove along it.
    im = new(base='#f1efe8', seed=4301, spread=1)
    for y in range(16):
        dot(im, 0, y, '#fbfaf6'); dot(im, 15, y, '#cfcbc2'); dot(im, 8, y, '#e2dfd6')
    return im


def window_glass():
    # Clear glass, drawn only where it catches something: two short slanting glints, and the faint wave of old float glass.
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for i in range(5):
        dot(im, 3 + i, 9 - i, '#dce8ec'); dot(im, 4 + i, 9 - i, '#eef4f6')
    for i in range(3):
        dot(im, 10 + i, 14 - i, '#dce8ec')
    dot(im, 12, 3, '#c8d8de'); dot(im, 13, 3, '#c8d8de')
    return im


def window_sill():
    # The sill: painted trim, lit along its nose, the drip groove under it in shadow, weathered where the rain sits.
    im = new(base='#ece9e0', seed=4304, spread=1); rnd = random.Random(4305)
    for x in range(16):
        dot(im, x, 0, '#fbfaf6'); dot(im, x, 14, '#c2beb4'); dot(im, x, 15, '#a8a49a')
        if rnd.random() < .3:
            dot(im, x, rnd.randrange(3, 12), '#dcd8ce')
    return im


def shutter():
    # Louvered shutters in a dark slate green: the stiles at either edge, the slats between, each lit on its top edge and shadowed
    # under. The left four columns are the lower half of a tall pair (its bottom rail), the middle the upper half (its top rail),
    # the right a shutter one block high.
    im = Image.new('RGBA', (16, 16)); rnd = random.Random(4306)
    for y in range(16):
        for x in range(16):
            c = shade(SHUTTER, rnd.randint(-2, 2))
            im.putpixel((x, y), c)
    for x0, top, bottom in ((0, False, True), (6, True, False), (11, True, True)):
        for y in range(16):
            dot(im, x0, y, shade(SHUTTER, 10)[:3]); dot(im, x0 + 4, y, shade(SHUTTER, -14)[:3])
        for y in range(1, 15):
            for x in range(x0 + 1, x0 + 4):
                if y % 2 == 0:
                    dot(im, x, y, shade(SHUTTER, 9)[:3])
                else:
                    dot(im, x, y, shade(SHUTTER, -16)[:3])
        if top:
            for x in range(x0, x0 + 5):
                dot(im, x, 0, shade(SHUTTER, 12)[:3]); dot(im, x, 1, shade(SHUTTER, 2)[:3]); dot(im, x, 2, shade(SHUTTER, -10)[:3])
        if bottom:
            for x in range(x0, x0 + 5):
                dot(im, x, 13, shade(SHUTTER, 6)[:3]); dot(im, x, 14, shade(SHUTTER, 0)[:3]); dot(im, x, 15, shade(SHUTTER, -18)[:3])
    for x in (5, 10):
        for y in range(16):
            dot(im, x, y, shade(SHUTTER, -6)[:3])
    return im


def gutter_face():
    # The K-style gutter's face: white aluminium, its ogee profile in three bands, the lip rolled over at the top, a seam.
    im = new(base='#eeeeea', seed=4307, spread=1)
    for x in range(16):
        dot(im, x, 0, '#ffffff'); dot(im, x, 1, '#d4d4d0'); dot(im, x, 5, '#f8f8f6'); dot(im, x, 6, '#cfcfca'); dot(im, x, 10, '#c4c4c0')
        dot(im, x, 15, '#b4b4b0')
    for y in range(16):
        dot(im, 11, y, '#d8d8d4')
    return im


def gutter_inside():
    # Looking into the gutter: its dark wet trough, a few leaves and spruce needles in it.
    im = new(base='#4a4c48', seed=4308, spread=4); rnd = random.Random(4309)
    for _ in range(9):
        x, y = rnd.randrange(15), rnd.randrange(16)
        dot(im, x, y, rnd.choice(['#6a5a3a', '#5a4a30', '#7a6a44'])); dot(im, x + 1, y, '#4e4430')
    return im


def downspout():
    # The downspout: the same white aluminium, its corner crimps as two lines down it, a strap across.
    im = new(base='#ecece8', seed=4310, spread=1)
    for y in range(16):
        dot(im, 1, y, '#ffffff'); dot(im, 4, y, '#d0d0cc'); dot(im, 11, y, '#d0d0cc'); dot(im, 14, y, '#c0c0bc')
    for x in range(16):
        dot(im, x, 6, '#c8c8c4'); dot(im, x, 7, '#bcbcb8'); dot(im, x, 8, '#f6f6f2')
    dot(im, 8, 7, '#8a8a86')
    return im


def lantern(lit):
    # The coach lantern's four panes: frosted glass in a dark bronze frame, its two glazing bars, lit (the bulb's glow round the
    # middle) or out.
    base = '#f2dfa8' if lit else '#9c9a90'
    im = Image.new('RGBA', (16, 16)); rnd = random.Random(4311 + lit)
    for y in range(16):
        for x in range(16):
            r = math.hypot(x - 7.5, y - 8.5)
            k = int(24 - r * 3) if lit else rnd.randint(-4, 4) - int(r)
            im.putpixel((x, y), shade(base, k + rnd.randint(-2, 2)))
    for i in range(16):
        dot(im, i, 0, '#3a2e22'); dot(im, i, 15, '#3a2e22'); dot(im, 0, i, '#3a2e22'); dot(im, 15, i, '#3a2e22')
        dot(im, 7, i, '#4a3a2a'); dot(im, 8, i, '#3a2e22')
    for x in range(16):
        dot(im, x, 5, '#4a3a2a')
    return im


def bronze():
    im = new(base='#40342a', seed=4313, spread=3)
    for y in range(16):
        dot(im, 2, y, '#5a4a38')
    return im


def garage_panel(bottom=False):
    # The steel sectional door: two sections to a block, each with its stamped short raised panels (lit on their top and left, in
    # shadow on their bottom and right), the section joint dark between. The bottom section carries the rubber seal.
    base = '#e8e6e0'
    im = new(base=base, seed=4314 + bottom, spread=2)
    for y0 in (0, 8):
        for x in range(16):
            dot(im, x, y0, '#f8f7f2'); dot(im, x, y0 + 7, '#9e9c96')
        for x0 in (1, 9):
            bevel(im, x0, y0 + 2, x0 + 6, y0 + 6, '#fbfaf6', '#bebcb6')
            fill(im, x0 + 1, y0 + 3, x0 + 5, y0 + 5, shade(base, 3)[:3])
    if bottom:
        for x in range(16):
            dot(im, x, 14, '#5a5a58'); dot(im, x, 15, '#2a2a2a')
        fill(im, 6, 10, 10, 12, '#6a6a68'); fill(im, 7, 10, 9, 11, '#8a8a88')
    return im


def garage_back():
    # The door from inside: bare galvanized steel, the struts' shadows, the hinges at the section joints.
    im = new(base='#b8bab8', seed=4316, spread=3)
    for x in range(16):
        dot(im, x, 7, '#7e807e'); dot(im, x, 15, '#7e807e'); dot(im, x, 3, '#a8aaa8')
    for x0 in (2, 12):
        fill(im, x0, 6, x0 + 2, 9, '#8e908e')
    return im


def ramp_top():
    # The poured ramp's face: new concrete with a broom finish drawn across it (fine lines across the slope for grip), the edges
    # tooled smooth.
    base = '#aaa59b'
    im = new(base=base, seed=4317, spread=3); rnd = random.Random(4318)
    for y in range(16):
        for x in range(2, 14):
            if rnd.random() < (.55 if y % 2 == 0 else .12):
                dot(im, x, y, shade(base, -10)[:3])
    for y in range(16):
        for x in (0, 1, 14, 15):
            dot(im, x, y, shade(base, 8 if x in (1, 14) else 3)[:3])
        dot(im, 2, y, shade(base, -14)[:3]); dot(im, 13, y, shade(base, -14)[:3])
    return im


def ramp_side():
    # Its sides: smooth formed concrete, the boards of the form printed in it as faint level lines, a bug hole or two.
    base = '#a29d93'
    im = new(base=base, seed=4319, spread=3); rnd = random.Random(4320)
    for y in (3, 7, 11, 15):
        for x in range(16):
            if rnd.random() < .7:
                dot(im, x, y, shade(base, -8)[:3])
    for _ in range(4):
        dot(im, rnd.randrange(16), rnd.randrange(16), shade(base, -26)[:3])
    return im


def galvanized():
    im = new(base='#a8aca8', seed=4321, spread=4); rnd = random.Random(4322)
    for _ in range(14):
        dot(im, rnd.randrange(16), rnd.randrange(16), rnd.choice(['#c4c8c4', '#8e928e', '#b8bcb6']))
    return im


def bulb(lit):
    im = new(base='#fff2c8' if lit else '#d8d6cc', seed=4323 + lit, spread=2)
    for y in range(16):
        dot(im, 4, y, '#ffffff' if lit else '#eceae2')
    return im


def socket():
    # The keyless porcelain socket: glazed white, its ribbed shoulder.
    im = new(base='#ece8de', seed=4325, spread=1)
    for x in range(16):
        dot(im, x, 4, '#c8c4ba'); dot(im, x, 9, '#c8c4ba')
    return im


def door_leaf():
    """The painted six-panel door, two blocks tall, as one 16 by 32 picture: the stiles, the rails, the center stile, and six raised
    panels (two short at the top, four tall), each lit on its top and left bevel and shadowed on its bottom and right; split into
    the upper and the lower block."""
    base = '#efece3'
    im = Image.new('RGBA', (16, 32)); rnd = random.Random(4326)
    for y in range(32):
        for x in range(16):
            im.putpixel((x, y), shade(base, rnd.randint(-1, 1)))
    for y in range(32):
        im.putpixel((0, y), shade(base, 10)); im.putpixel((15, y), shade(base, -22))
    for x0, x1 in ((2, 7), (9, 14)):
        for y0, y1 in ((2, 8), (10, 19), (21, 30)):
            for x in range(x0, x1):
                im.putpixel((x, y0), shade(base, 12)); im.putpixel((x, y1 - 1), shade(base, -20))
            for y in range(y0, y1):
                im.putpixel((x0, y), shade(base, 10)); im.putpixel((x1 - 1, y), shade(base, -18))
            for x in range(x0 + 1, x1 - 1):
                for y in range(y0 + 1, y1 - 1):
                    if x in (x0 + 1, x1 - 2) or y in (y0 + 1, y1 - 2):
                        im.putpixel((x, y), shade(base, -6))
    up, low = Image.new('RGBA', (16, 16)), Image.new('RGBA', (16, 16))
    up.paste(im.crop((0, 0, 16, 16))); low.paste(im.crop((0, 16, 16, 32)))
    return up, low


def door_back():
    # The closet side of the door: a plain flush skin, a little grubby round where a hand pushes it.
    im = new(base='#e8e4da', seed=4327, spread=1)
    for y in range(16):
        dot(im, 0, y, '#f4f2ea'); dot(im, 15, y, '#cec9be')
    return im


def almond(seed=4328):
    return new(base=ALMOND, seed=seed, spread=1)


def almond_in():
    im = new(base=shade(ALMOND, -8)[:3], seed=4329, spread=1)
    for x in range(16):
        dot(im, x, 0, '#f4ead6')
    return im


def oak_seat():
    # Looking down on Mark's toilet: the oak seat's ring, its grain going round, the almond bowl's water inside, clear outside.
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y in range(16):
        for x in range(16):
            r = math.hypot((x + .5 - 8) / 4.5, (y + .5 - 6.75) / 4.75)
            if r <= 1.0:
                if r > .62:
                    k = 8 if (y < 6) else -4
                    if int(r * 20) % 3 == 0:
                        k -= 10
                    dot(im, x, y, shade('#b07a44', k)[:3])
                elif r > .5:
                    dot(im, x, y, shade(ALMOND, -20)[:3])
                else:
                    dot(im, x, y, '#a2b4b4' if r < .32 else '#cfd6d0')
    return im


def painted_doors():
    # Mark's vanity: a painted white base, two flat-panel doors with their reveal and two small brass knobs.
    base = '#eceae2'
    im = new(base=base, seed=4330, spread=1)
    bevel(im, 1, 1, 8, 15, '#faf9f4', '#c8c4ba'); bevel(im, 8, 1, 15, 15, '#faf9f4', '#c8c4ba')
    for x in range(16):
        dot(im, x, 0, '#d4d0c6')
    dot(im, 6, 4, '#c09a4e'); dot(im, 9, 4, '#c09a4e')
    return im


def laminate_almond():
    # His vanity's top: almond laminate with its fine speckle, the round drop-in basin, its chrome ring and drain.
    base = '#e2d6bc'
    im = new(base=base, seed=4331, spread=2); rnd = random.Random(4332)
    for _ in range(30):
        dot(im, rnd.randrange(16), rnd.randrange(16), rnd.choice(['#c8baa0', '#ece2cc', '#b8aa90']))
    for y in range(16):
        for x in range(16):
            r = math.hypot(x + .5 - 8, y + .5 - 8.5)
            if r <= 5.2:
                dot(im, x, y, '#c4c8cc' if r > 4.4 else shade(ALMOND, -int(22 * (1 - r / 4.4)) - 4)[:3])
    dot(im, 7, 8, '#5a5650'); dot(im, 8, 8, '#5a5650')
    return im


def med_mirror():
    # The medicine cabinet's door: a plain mirror in its chrome frame, a slant of light across it.
    return fronts('med_mirror', art("""
        CCCCCCCCCCC
        CgggggglLLc
        CggggglLLgc
        CgggglLLggc
        CggglLLgglc
        CgglLLgglgc
        CglLLgglggc
        ClLLgglgggc
        CLLgglggggc
        CLgglgggggc
        Cgglggggggc
        Cgggggggggc
        ccccccccccc""", {'C': '#dadee2', 'c': '#a8b2b8', 'g': '#8e9ca4', 'l': '#9dabb2', 'L': '#bccad1'}))


def stripe_towel():
    # His towel: a sage terry with a cream band and its loose end; where it lies over the rail it is plain.
    ink = {'t': '#8a9a7e', 'T': '#95a589', 'w': '#e2dcc8', 'W': '#cfc8b2', 'd': '#76866a'}
    return fronts('towel_stripe', art("""
        TTTTTTTT
        tttttttt
        wwwwwwww
        tttttttt
        wwwwwwww
        WWWWWWWW
        tttttttt
        tttttttt
        dddddddd""", ink), art("""
        TTTTTTTT
        tttttttt
        wwwwwwww
        tttttttt
        wwwwwwww
        WWWWWWWW
        dddddddd""", ink), plain=art("TTTTTTTT\nTTTTTTTT\ntttttttt", ink), size=32)


def robe():
    # His robe: a heathered charcoal terry, the shawl collar lighter down to the belt, the folds under it; its back, and a sleeve with its cuff.
    ink = {'b': '#55585c', 'c': '#6c7074', 'C': '#7a7e82', 'd': '#4a4d51', 'k': '#35373b', 'B': '#64686c', 'K': '#46484c'}
    return fronts('robe', art("""
        bCcckcccb
        bbCckccbb
        bbCckccbb
        bbbCkcbbb
        bbbCkcbbb
        bbbCkcbbb
        bbbbkbbbb
        bbbbkbbbb
        BBBBBBBBB
        KKKKKKKKK
        bbbbkbbbb
        bdbbkbbdb
        bdbbkbbdb
        bdbbkbbdb
        bdbbkbbdb
        bdbbkbbdb
        bdbbkbbdb
        ddddddddd""", ink), back=art("""
        bcccccccb
        bbbbbbbbb
        bbbbbbbbb
        bbbbbbbbb
        bbbbbbbbb
        bbbbbbbbb
        bbbbbbbbb
        bbbbbbbbb
        BBBBBBBBB
        KKKKKKKKK
        bbbbbbbbb
        bdbbdbbdb
        bdbbdbbdb
        bdbbdbbdb
        bdbbdbbdb
        bdbbdbbdb
        bdbbdbbdb
        ddddddddd""", ink), plain=art("""
        ccccccccc
        bbbbbbbbb
        bbbbbbbbb
        bbbbbbbbb
        bbbbbbbbb
        bbbbbbbbb
        bbbbbbbbb
        bbbbbbbbb
        bbbbbbbbb
        bbbbbbbbb
        KKKKKKKKK
        BBBBBBBBB""", ink), size=32)


def shower_curtain(kelly):
    # The shower curtains, a block wide and a block and a half long: drawn across, and pushed back to one end with its folds close together. His (upstairs):
    # plain vinyl in a muted gray-green with its hem and grommets. Hers: cotton in the soft blue of her things, a small sprig printed on it.
    base = '#86a2bc' if kelly else VINYL
    def hung(w, folds, sprigs=()):
        im = flat(w, 24, base, 4336 + kelly, 1)
        for y in range(24):
            for x in range(w):
                im.putpixel((x, y), shade(im.getpixel((x, y)), folds[x % len(folds)] + (8 if y == 0 else -6 if y == 1 else 8 if y == 22 else -12 if y == 23 else 0)))
        for x, y in sprigs:
            put(im, [(x, y), (x + 1, y - 1)], '#e4ebf0'); put(im, [(x, y + 1)], '#5e7a92')
        return im
    whole = put(hung(16, (-10, 0, 6, 0), ((2, 5), (10, 8), (5, 13), (13, 15), (1, 18), (9, 20)) if kelly else ()), [(x, 0) for x in (2, 6, 10, 14)], '#d4d8dc')
    return fronts('curtain_kelly' if kelly else 'curtain_vinyl', whole, put(hung(4, (6, -8, 4, -14)), [(0, 0), (2, 0)], '#d4d8dc'), hung(3, (-14, 2, -8)), size=32)


def molded_seat():
    # The transfer bench's seat: molded white plastic, a lip around it, the drain holes in rows; its back, with a slot to hold it by; and its edges.
    white, lip, hole = '#f0eee8', '#d6d2c8', '#8a8880'
    def panel(w, h, holes):
        im = flat(w, h, white, 4339, 1); put(im, [(x, y) for x in range(w) for y in range(h) if x in (0, w - 1) or y in (0, h - 1)], lip)
        return put(im, holes, hole)
    return fronts('bench_seat', panel(21, 10, [(x, y) for x in range(3, 18, 3) for y in (3, 6)]), panel(10, 6, [(x, 2) for x in range(3, 7)]),
                  plain=flat(21, 2, shade(white, -6)[:3], 4340, 1), size=32)


def aluminum():
    im = new(base='#c6cacc', seed=4340, spread=3)
    for y in range(16):
        dot(im, 1, y, '#e2e6e8')
    return im


def tp_roll():
    # The paper roll: white, the faint perforations round it.
    im = new(base='#f4f2ee', seed=4341, spread=1)
    for x in (4, 9, 14):
        for y in range(16):
            if y % 2 == 0:
                dot(im, x, y, '#dcd8d0')
    return im


def tp_end():
    return fronts('tp_end', art("pppq\npbBp\npBbp\npppq\nqqqq", {'p': '#f4f2ee', 'q': '#e2dfd8', 'b': '#8d7a58', 'B': '#a8946e'}))


def wastebasket(wire):
    # The wastebaskets: hers a woven plastic basket in a soft sage; the study's a black wire mesh one.
    if wire:
        im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
        for y in range(16):
            for x in range(16):
                if (x + y) % 4 == 0 or (x - y) % 4 == 0 or y in (0, 15):
                    im.putpixel((x, y), shade('#2a2a2c', 0))
        return im
    base = '#9aa88e'
    im = new(base=base, seed=4342, spread=3)
    for y in range(16):
        for x in range(16):
            if (x // 2 + y // 2) % 2 == 0:
                dot(im, x, y, shade(base, -10)[:3])
    for x in range(16):
        dot(im, x, 0, shade(base, 12)[:3]); dot(im, x, 1, shade(base, 4)[:3])
    return im


def waste_inside(wire):
    # Looking in: tissues in hers; in the study's, crumpled paper and the fortune's slip, white with its small print in a line.
    base = '#e8e6e0' if not wire else '#d8d2c4'
    im = new(base=base, seed=4343 + wire, spread=6); rnd = random.Random(4345 + wire)
    for _ in range(16):
        x, y = rnd.randrange(16), rnd.randrange(16)
        dot(im, x, y, shade(base, rnd.choice([-22, -12, 10]))[:3])
    if wire:
        fill(im, 3, 7, 13, 9, '#faf8f2')
        for x in range(4, 12):
            if x % 3 != 0:
                dot(im, x, 8, '#8a4a40' if x < 6 else '#6a6a6e')
    return im


def toiletry(kind):
    """Small solid pictures for the things on the vanities: her lotion's pump bottle (muted teal), the toothbrush cup (frosted),
    the brushes, her hairbrush; his shaving mug (stoneware), the brush, the razor and the aftershave."""
    colors = {'lotion': '#7fa2a0', 'cup': '#d8e0e2', 'bristle': '#eef2f2', 'handle': '#c87a8a', 'handle_b': '#6a8aa8',
              'mug': '#8a7a6a', 'lather': '#f4f2ec', 'razor': '#3a3c40', 'aftershave': '#a87a3a', 'pump': '#f0eee8', 'hairbrush': '#5a4a3a'}
    if kind in ('lotion', 'aftershave'):
        # The bottle, lit down one side, and its paper label.
        ink = {'b': colors[kind], 'l': shade(colors[kind], 18)[:3], 'd': shade(colors[kind], -18)[:3], 'w': '#f2efe6', 'k': '#a8a49a'}
        tall = kind == 'lotion'
        return fronts('kit_' + kind, art('lbd\nwww\nwkw\nwww\nlbd\nlbd' if tall else 'lbd\nwww\nwkw\nwww\nlbd', ink), plain=art('\n'.join(['lbd'] * (6 if tall else 5)), ink))
    im = new(base=colors[kind], seed=4350 + len(kind), spread=2)
    if kind == 'mug':
        for x in range(16):
            dot(im, x, 1, '#c8b49a'); dot(im, x, 2, '#6a5a4a')
    return im


def clock_face():
    # Mark's side: the clock radio's face, a dark lens with its red numbers glowing, two forty-seven, the middle of the night, and a dot for the alarm. The numbers
    # are as fine as a sign's letters, four dots to a pixel of the case.
    return fronts('clock_face', art("""
        kkkkkkkkkkkkkkkk
        dddddddddddddddd
        drrrddrdrdrrrddd
        dddrdrrdrdddrddd
        drrrdddrrrddrddd
        drdddrddrdddrddd
        drrrddddrdddrddd
        dddddddddddddddd
        dddddddddddddadd
        oooooooooooooooo""", {'k': '#3a383a', 'd': '#1c1a1c', 'o': '#0e0c0e', 'r': '#ff4a3a', 'a': '#ff8a6a'}))


def clock_case():
    im = new(base='#2a2826', seed=4361, spread=2)
    for x in range(0, 16, 2):
        for y in (3, 5, 7):
            dot(im, x, y, '#1a1816')
    return im


def water_glass():
    return fronts('water_glass', art("Hg\nHg\nLw\nLw", {'H': '#eef4f6', 'g': '#ccdadc', 'L': '#d2e2e6', 'w': '#b0c6cc'}))


def pill_bottle():
    # Her pills: an amber vial with the pharmacy's white label on it, under a white cap.
    return fronts('pill_bottle', art("cC\nlw\nab", {'c': '#f6f4ee', 'C': '#dedcd4', 'l': '#c8843a', 'w': '#f2efe6', 'a': '#b8742a', 'b': '#a26424'}))


def remote():
    im = new(base='#2c2c30', seed=4364, spread=2)
    for y in range(3, 14, 2):
        for x in (4, 8, 12):
            dot(im, x, y, '#8a8a90')
    dot(im, 8, 1, '#b84a3a')
    return im


def braided_rug():
    """The braided oval rug at the bed's foot, as one 32 by 16 picture split across its two cells: rings of braid going round,
    each ring a different one of her muted colors, the braid's slant drawn in it, clear outside the oval."""
    ring_colors = ['#6a5a4a', '#8a7a62', '#5c7290', '#a89878', '#7f9a7a', '#8a6a5a', '#c8b898']
    im = Image.new('RGBA', (32, 16), (0, 0, 0, 0))
    for y in range(16):
        for x in range(32):
            fx, fy = (x + .5 - 16) / 15.5, (y + .5 - 8) / 7.5
            r = math.hypot(fx, fy)
            if r > 1:
                continue
            # The distance in from the edge, in braid widths, measured on the long oval.
            band = int((1 - r) * 7.4)
            c = ring_colors[min(band, len(ring_colors) - 1)]
            k = 8 if (x + y + band) % 3 == 0 else (-10 if (x + y + band) % 3 == 1 else 0)
            im.putpixel((x, y), shade(c, k))
    left, right = Image.new('RGBA', (16, 16)), Image.new('RGBA', (16, 16))
    left.paste(im.crop((0, 0, 16, 16))); right.paste(im.crop((16, 0, 32, 16)))
    return left, right


def linen_curtain():
    # The bedroom's curtains: plain unbleached linen, the pleats as light and shadow down it. A panel drawn shut is ten wide, the lower block's with the hem at
    # its foot and the upper's gathered under the rod; one pushed open is four wide and hangs down through both.
    def cloth(w, h, pleats, hem=False, head=False):
        im = flat(w, h, LINEN, 4365, 1)
        for y in range(h):
            for x in range(w):
                k = pleats[x % len(pleats)] + (-8 if head and y == 0 else 0) + ({h - 3: -10, h - 1: -12}.get(y, 6 if y == h - 2 else 0) if hem else 0)
                im.putpixel((x, y), shade(im.getpixel((x, y)), k))
        return im
    shut = (8, 3, -3, -14, -5)
    return fronts('curtain_linen', cloth(10, 16, shut, hem=True), cloth(10, 14, shut, head=True), cloth(4, 30, (8, -12, 5, -9), hem=True, head=True), plain=cloth(2, 30, (-4, -14)), size=32)


def wicker():
    # The laundry basket: woven wicker, the weavers going over and under the stakes.
    base = '#b89a68'
    im = new(base=base, seed=4367, spread=4)
    for y in range(16):
        for x in range(16):
            if x % 3 == 0:
                dot(im, x, y, shade(base, -20)[:3])
            elif (y + (x // 3)) % 2 == 0:
                dot(im, x, y, shade(base, 10)[:3])
    for x in range(16):
        dot(im, x, 0, shade(base, -8)[:3]); dot(im, x, 1, shade(base, 14)[:3])
    return im


def laundry_top():
    # In the basket: his flannel, a towel, her sweater, all in a heap.
    im = new(base='#8a3a30', seed=4368, spread=4); rnd = random.Random(4369)
    for y in range(16):
        for x in range(16):
            if (x + y) % 5 == 0:
                dot(im, x, y, '#5a2a24')
    fill(im, 6, 2, 15, 9, '#86a2bc'); fill(im, 0, 9, 8, 16, '#7a6a88')
    for _ in range(18):
        x, y = rnd.randrange(16), rnd.randrange(16)
        dot(im, x, y, shade(im.getpixel((x, y)), rnd.choice([-14, 10]))[:3])
    return im


def wedding_photo():
    # Over the bed: a larger frame, the two of them at the altar rail, her veil long and pale, him in a dark suit, the church window
    # behind them; a cream mat round the print. Shapes, not faces.
    im = new(base='#e8e0cc', seed=4370, spread=1)
    fill(im, 2, 2, 14, 14, '#8a7c6c')
    fill(im, 2, 2, 14, 7, '#b0a48c')
    fill(im, 6, 2, 10, 6, '#c8bc9a'); fill(im, 7, 2, 9, 5, '#d8cca8')
    fill(im, 2, 11, 14, 14, '#6a5a48')
    fill(im, 4, 6, 7, 14, '#f2efe6'); fill(im, 3, 7, 4, 13, '#e6e2d8'); dot(im, 5, 5, '#d2a888'); dot(im, 5, 4, '#5a3a26'); dot(im, 4, 5, '#f2efe6')
    fill(im, 9, 6, 12, 14, '#26262c'); dot(im, 10, 5, '#c89878'); dot(im, 10, 4, '#2e241c'); dot(im, 10, 6, '#f2efe6')
    dot(im, 7, 9, '#c8a8b8'); dot(im, 8, 9, '#a8c098')
    return im


def gate_wood(vertical):
    # The driveway's gate: spruce like the arbor's, weathered a little, the grain along the rail or up the stile.
    im = grain('#6c5031', 4372 + vertical, spread=3, lines=6, vertical=vertical); rnd = random.Random(4376 + vertical)
    for _ in range(9):
        x, y = rnd.randrange(16), rnd.randrange(16)
        dot(im, x, y, shade(im.getpixel((x, y)), 12)[:3])
    return im


def gate_iron():
    # Its straps, its hasp and the bolt that drops into the drive: black iron, rust coming through in specks.
    im = new(base='#2c2b2c', seed=4378, spread=2); rnd = random.Random(4379)
    for _ in range(12):
        dot(im, rnd.randrange(16), rnd.randrange(16), rnd.choice(['#4a3325', '#3a2d26', '#3d3c3e']))
    return im


def review_textures():
    t = {'gate_rail': gate_wood(False), 'gate_stile': gate_wood(True), 'gate_iron': gate_iron(),
         'sash': sash(), 'pane': window_glass(), 'sill': window_sill(), 'shutter': shutter(),
         'gutter': gutter_face(), 'gutter_in': gutter_inside(), 'downspout': downspout(),
         'lantern_off': lantern(False), 'lantern_on': lantern(True), 'bronze': bronze(),
         'garage_panel': garage_panel(), 'garage_bottom': garage_panel(True), 'garage_back': garage_back(),
         'ramp_top': ramp_top(), 'ramp_side': ramp_side(), 'galvanized': galvanized(),
         'bulb_off': bulb(False), 'bulb_on': bulb(True), 'socket': socket(),
         'door_back': door_back(), 'almond': almond(), 'almond_in': almond_in(), 'oak_seat': oak_seat(),
         'painted_doors': painted_doors(), 'laminate_almond': laminate_almond(), 'med_mirror': med_mirror(),
         'towel_stripe': stripe_towel(), 'robe': robe(), 'curtain_vinyl': shower_curtain(False), 'curtain_kelly': shower_curtain(True),
         'bench_seat': molded_seat(), 'aluminum': aluminum(), 'tp_roll': tp_roll(), 'tp_end': tp_end(),
         'waste_bath': wastebasket(False), 'waste_wire': wastebasket(True), 'waste_bath_in': waste_inside(False), 'waste_study_in': waste_inside(True),
         'clock_face': clock_face(), 'clock_case': clock_case(), 'water_glass': water_glass(), 'pill_bottle': pill_bottle(), 'remote': remote(),
         'curtain_linen': linen_curtain(), 'wicker': wicker(), 'laundry': laundry_top(), 'photo_wedding': wedding_photo()}
    t['door_upper'], t['door_lower'] = door_leaf()
    t['rug_west'], t['rug_east'] = braided_rug()
    for kind in ('lotion', 'cup', 'bristle', 'handle', 'handle_b', 'mug', 'lather', 'razor', 'aftershave', 'pump', 'hairbrush'):
        t['kit_' + kind] = toiletry(kind)
    return t


# ---------------------------------------------------------------------------- the review's fittings: models
def kept_on(r):
    """A face's uv moved whole onto its picture: a piece that reaches into the next cell (a casing over the siding, a sill's nose)
    takes the same stretch of its picture it would in its own cell; one longer than its picture takes all of it."""
    r = list(r)
    for a, b in ((0, 2), (1, 3)):
        lo, hi = min(r[a], r[b]), max(r[a], r[b]); w = hi - lo
        if w > 16:
            lo, w = 0, 16
        else:
            lo = lo % 16
            if lo + w > 16:
                lo = 16 - w
        flip = r[a] > r[b]
        r[a], r[b] = (lo + w, lo) if flip else (lo, lo + w)
    return [round(v, 4) for v in r]


def pc(lo, hi, tex, uv=None, rot=None, glow=False):
    """A piece whose every face takes the picture from where it lies (as the game would), kept on the picture.
    0.4.846: a face longer than its picture (a sill twenty-two long) is given no place on it, so that the piece is cut where the cells meet and the wood
    is not drawn out along it. The painted casings stay in one piece: their picture has a molded edge, which would come back in the middle of the board."""
    name = {f: tex.get(f, tex.get('all')) for f in SIDES}
    u = {f: kept_on(lies(f, lo, hi)) for f in SIDES if name[f] not in FRONTS and (name[f] == 'sash' or max(size_of(lo, hi, f)) <= 16)}
    u.update(uv or {})
    return piece(lo, hi, tex, uv=u, rot=rot, glow=glow)


def window(stage, shutters=False):
    # A double-hung window set in the wall's cell, its outside to the north: the painted jambs lining the opening, the sashes with
    # their six-over-six muntins and the glass between, the outside casing over the siding and the inside casing over the plaster.
    # Stage 0 is the lower block of a window two blocks tall (the sill out, the stool in), 1 the upper (the head casings), 2 a window
    # one block tall. With shutters, a louvered pair stands beside the outside casing.
    s, g, gl = {'all': 'sash'}, {'all': 'gloss'}, {'all': 'pane'}
    low, high = stage in (0, 2), stage in (1, 2)
    e = [pc([0, 0, 0], [1, 16, 16], s), pc([15, 0, 0], [16, 16, 16], s)]
    if low:
        e.append(pc([1, 0, 0], [15, 1, 16], {'all': 'sash', 'up': 'sill'}))
    if high:
        e.append(pc([1, 15, 0], [15, 16, 16], s))
    y0, y1 = (1 if low else 0), (15 if high else 16)
    sash_ = {'all': 'sash'}
    e += [pc([1, y0, 7], [2.5, y1, 9], sash_), pc([13.5, y0, 7], [15, y1, 9], sash_)]
    if stage == 0:
        rails, panes = [(1, 3), (14.5, 16)], [(3, 14.5)]
    elif stage == 1:
        rails, panes = [(0, 1.5), (13, 15)], [(1.5, 13)]
    else:
        rails, panes = [(1, 2.5), (7.25, 8.75), (13.5, 15)], [(2.5, 7.25), (8.75, 13.5)]
    for a, b in rails:
        e.append(pc([2.5, a, 7], [13.5, b, 9], sash_))
    for a, b in panes:
        e.append(pc([2.5, a, 7.9], [13.5, b, 8.1], {'north': 'pane', 'south': 'pane'}))
        e.append(pc([7.5, a, 7.5], [8.5, b, 8.5], sash_))
        mid = (a + b) / 2
        e.append(pc([2.5, mid - .5, 7.5], [7.5, mid + .5, 8.5], sash_)); e.append(pc([8.5, mid - .5, 7.5], [13.5, mid + .5, 8.5], sash_))
    # The casings, outside (z below 0) and in (z past 16), over the wall to either side.
    cy0, cy1 = (0 if low else 0), 16
    e += [pc([-2.5, cy0, -1], [1, cy1, 0], s), pc([15, cy0, -1], [18.5, cy1, 0], s)]
    if low:
        e.append(pc([-3, -0.5, -2.5], [19, 1, 1], {'all': 'sill'}))
    if high:
        e.append(pc([-3, 15, -1.5], [19, 17.5, 0], s))
    if shutters:
        u = {0: [0, 0, 5, 16], 1: [6, 0, 11, 16], 2: [11, 0, 16, 16]}[stage]
        sy0, sy1 = (1 if low else 0), (15 if high else 16)
        sh = {'all': 'shutter'}
        e += [pc([-7.5, sy0, -1.75], [-2.75, sy1, -0.75], sh, uv={'north': u, 'south': u}),
              pc([18.75, sy0, -1.75], [23.5, sy1, -0.75], sh, uv={'north': [u[2], u[1], u[0], u[3]], 'south': [u[2], u[1], u[0], u[3]]})]
    return house_model(e, 'sash')


def window_inner(stage):
    # The house's walls are two blocks thick (the siding's, then the plaster's): the inner block of a window's opening, behind the
    # window, is this reveal, its painted jambs, and on the room's side (south as drawn) the inside casing, the stool under the
    # sash with its apron (0 and 2) and the head casing (1 and 2).
    s, g = {'all': 'sash'}, {'all': 'gloss'}
    low, high = stage in (0, 2), stage in (1, 2)
    e = [pc([0, 0, 0], [1, 16, 16], s), pc([15, 0, 0], [16, 16, 16], s),
         pc([-2.5, 0, 16], [1, 16, 17], s), pc([15, 0, 16], [18.5, 16, 17], s)]
    if low:
        e += [pc([1, 0, 0], [15, 1, 16], {'all': 'sash', 'up': 'sill'}), pc([-1.5, 0.5, 15], [17.5, 1.5, 17.75], g),
              pc([-1, -1.5, 16], [17, 0.5, 16.75], s)]
    if high:
        e += [pc([1, 15, 0], [15, 16, 16], s), pc([-3, 15, 16], [19, 17.5, 17.5], s)]
    return house_model(e, 'sash')


def gutter(stage):
    # Hung on the fascia under the eave, in the cell outside the wall's top (its back to the wall): the K-style gutter, its hangers,
    # leaves in it; with its outlet and the elbow back to the wall (1); or a length of the downspout strapped to the wall (2).
    d = {'all': 'downspout'}
    if stage == 2:
        return house_model([pc([6.5, 0, 13], [9.5, 16, 16], d), pc([6, 10, 12.5], [10, 11, 16], {'all': 'galvanized'})], 'downspout')
    k = {'all': 'gutter'}
    e = [pc([0, 9, 14], [16, 16, 16], {'all': 'gloss'}),
         pc([0, 10, 7], [16, 16, 8], k), pc([0, 10, 8], [16, 11, 14], {'all': 'gutter', 'up': 'gutter_in'}),
         pc([0, 10.5, 13], [16, 15.5, 14], k),
         pc([3.5, 15.5, 8], [4.5, 16, 13], {'all': 'galvanized'}), pc([11.5, 15.5, 8], [12.5, 16, 13], {'all': 'galvanized'})]
    if stage == 1:
        e += [pc([6.5, 4, 9.5], [9.5, 10, 12.5], d), pc([6.5, 0, 12.5], [9.5, 5, 16], d)]
    return house_model(e, 'gutter')


def porch_light(lit):
    # The coach lantern beside the front door: a bronze backplate and arm, the four frosted panes in their frame, the pan under it,
    # the roof and its finial; out, or lit and glowing.
    b, l = {'all': 'bronze'}, 'lantern_on' if lit else 'lantern_off'
    return house_model([pc([6, 5, 15], [10, 12.5, 16], b), pc([7.5, 8, 12], [8.5, 9, 15], b),
                        pc([5, 4, 6], [11, 12, 12], {'all': l, 'up': None, 'down': None}, glow=lit),
                        pc([4.5, 3, 5.5], [11.5, 4, 12.5], b), pc([4, 12, 5], [12, 13, 13], b), pc([5, 13, 6], [11, 14, 12], b),
                        pc([7.5, 14, 8.5], [8.5, 15.5, 9.5], b)], l)


def garage_door(stage):
    # The steel sectional door in its opening, its outside to the north: a panel (0), the bottom panel with its seal and lift handle
    # (1), or the door rolled up and lying under the garage's ceiling, seen from below (2).
    if stage == 2:
        return house_model([pc([0, 13.5, 0], [16, 15.5, 16], {'all': 'garage_back', 'up': 'garage_panel'})], 'garage_back')
    face = 'garage_bottom' if stage == 1 else 'garage_panel'
    e = [pc([0, 0, 6], [16, 16, 8], {'all': 'garage_back', 'north': face})]
    if stage == 1:
        e.append(pc([6.5, 4.5, 5], [9.5, 5.5, 6], {'all': 'galvanized'}))
    return house_model(e, face)


def ramp(stage, rail=False):
    # Stan's ramp for her chair from the garage floor to the side door, poured in concrete: it rises a block over two, to the north
    # as drawn, the upper half (0) and the lower (1). Its face is grooved across in eight shallow steps a cell for grip, broomed
    # between, its sides formed. With rail: a galvanized pipe handrail on its right-hand side going up, on two posts.
    base = 8 if stage == 0 else 0
    e = []
    for i in range(8):
        z0, z1, h = 16 - 2 * (i + 1), 16 - 2 * i, base + i + 1
        tex = {'all': 'ramp_side', 'up': 'ramp_top', 'north': 'ramp_top', 'down': None, 'south': 'ramp_side' if i == 0 else None}
        e.append(pc([0, 0, z0], [16, h, z1], tex))
    if rail:
        gv = {'all': 'galvanized'}
        c = base + 18
        t = math.tan(math.radians(22.5))
        e += [pc([13.75, base + 2, 13], [15.25, c - (13.75 - 8) * t + .75, 14.5], gv),
              pc([13.75, base + 7, 2.5], [15.25, c + (8 - 3.25) * t + .75, 4], gv),
              pc([13.75, c - .75, -1], [15.25, c + .75, 17], gv, rot=('x', 22.5, [14.5, c, 8]))]
    return house_model(e, 'ramp_top')


def shop_light(lit):
    # The garage's light on its cord: a junction box on the joists, the cord, a keyless porcelain socket and a bare bulb.
    b = 'bulb_on' if lit else 'bulb_off'
    return house_model([pc([6.5, 15, 6.5], [9.5, 16, 9.5], {'all': 'galvanized'}), pc([7.75, 9, 7.75], [8.25, 15, 8.25], {'all': 'flex'}),
                        pc([6.75, 6.5, 6.75], [9.25, 9, 9.25], {'all': 'socket'}), pc([7, 4, 7], [9, 6.5, 9], {'all': b}, glow=lit),
                        pc([7.5, 3.25, 7.5], [8.5, 4, 8.5], {'all': b}, glow=lit)], b)


def closet_door(stage):
    # A closet's door in a wall's cell, the room to the north: the six-panel door shut in its jambs, the casing over the plaster,
    # its brass knob on the lower block (0); the upper (1) with the head jamb and head casing.
    s = {'all': 'sash'}
    face = 'door_lower' if stage == 0 else 'door_upper'
    e = [pc([0.5, 0, 2], [15.5, 16 if stage == 0 else 15.5, 3.5], {'all': 'door_back', 'north': face}, uv={'north': FULL, 'south': FULL}),
         pc([0, 0, 0], [0.5, 16, 16], s), pc([15.5, 0, 0], [16, 16, 16], s),
         pc([-2.5, 0, -1], [0.5, 16, 0], s), pc([15.5, 0, -1], [18.5, 16, 0], s)]
    if stage == 0:
        b = {'all': 'brass'}
        e += [pc([11.75, 13.25, 1.5], [13.75, 15.25, 2], b), pc([12.25, 13.75, 0], [13.25, 14.75, 1.5], b),
              pc([12.25, 13.75, 3.5], [13.25, 14.75, 5], b)]
    else:
        e += [pc([0.5, 15.5, 0], [15.5, 16, 16], s), pc([-2.5, 16, -1], [18.5, 18.5, 0], s)]
    return house_model(e, face)


def toilet_b():
    # Mark's toilet upstairs, in almond: the tank against the wall, the round bowl on its pedestal, the oak seat down and its oak lid
    # raised against the tank, a chrome lever.
    a = {'all': 'almond'}
    return house_model([pc([5, 0, 4], [11, 4, 13], a), pc([3.5, 4, 2.5], [12.5, 7, 12.5], a),
                        pc([3.5, 7, 2.5], [12.5, 8, 11.5], {'all': 'oak', 'up': 'oak_seat'}, uv={'up': lies('up', [3.5, 7, 2.5], [12.5, 8, 11.5])}),
                        pc([3.5, 8, 11.5], [12.5, 17, 12.25], {'all': 'oak'}),
                        pc([3, 7, 12.5], [13, 15, 16], a), pc([2.5, 15, 12], [13.5, 16, 16], a),
                        pc([3, 12.5, 11.5], [5.5, 13.25, 12.5], {'all': 'chrome'})], 'almond')


def tub_shower(stage):
    # Mark's tub, two blocks long, in almond, with the shower over it: the faucet end (0) with the spout, the single valve handle, the
    # riser up the wall to the shower head; the foot (1) with its sloped back.
    o = {'all': 'almond'}
    e = [pc([0, 0, 0], [2, 9, 16], {**o, 'east': 'almond_in'}), pc([14, 0, 0], [16, 9, 16], {**o, 'west': 'almond_in'}),
         pc([2, 0, 0], [14, 2, 16], {'all': 'almond', 'up': 'almond_in'})]
    c = {'all': 'chrome'}
    if stage == 0:
        e += [pc([2, 0, 0], [14, 9, 2], {**o, 'south': 'almond_in'}),
              pc([7, 10.5, 0], [9, 11.5, 3], c), pc([7, 13, 0], [9, 15, 1.25], c), pc([7.5, 13.5, 1.25], [8.5, 14.5, 3], c),
              pc([7.5, 16, 0], [8.5, 27, 0.75], c), pc([7.5, 26, 0.75], [8.5, 27, 3], c), pc([6.5, 24.5, 2.5], [9.5, 26.5, 4.5], c)]
    else:
        e += [pc([2, 0, 14], [14, 9, 16], {**o, 'north': 'almond_in'}),
              pc([2, 2, 8], [14, 2.5, 8 + 6.5 * math.sqrt(2)], {'up': 'almond_in', 'down': 'almond_in'}, rot=('x', -45, [8, 2, 8])),
              pc([2, 2, 11.5], [3.5, 9, 14], {'all': 'almond_in'}), pc([12.5, 2, 11.5], [14, 9, 14], {'all': 'almond_in'})]
    return house_model(e, 'almond')


def vanity_b():
    # Mark's vanity: a painted base with two doors, the kick, an almond laminate top with its round basin and backsplash, and an old
    # two-handle chrome faucet.
    c = {'all': 'chrome'}
    return house_model([pc([0.5, 1.5, 2], [15.5, 14, 16], {'all': 'sash', 'north': 'painted_doors'}, uv={'north': [0.5, 2, 15.5, 14.5]}),
                        pc([0.5, 0, 3.5], [15.5, 1.5, 16], {'all': 'kick', 'down': None}),
                        pc([0, 14, 1], [16, 15, 16], {'all': 'lam_edge', 'up': 'laminate_almond'}),
                        pc([0, 15, 15], [16, 18, 16], {'all': 'lam_edge'}),
                        pc([7.25, 15, 12], [8.75, 16.5, 13.5], c), pc([7.25, 16, 10], [8.75, 16.75, 12], c),
                        pc([4.5, 15, 12.5], [6, 16, 14], c), pc([10, 15, 12.5], [11.5, 16, 14], c)], 'laminate_almond')


def med_cabinet():
    # Over his vanity: the medicine cabinet, a painted steel box on the wall with a mirror for a door, the light bar over it.
    return house_model([pc([2.5, 2, 12.5], [13.5, 14.5, 16], {'all': 'enamel', 'north': 'med_mirror'}, uv={'north': FULL}),
                        pc([3, 14.5, 13.5], [13, 16, 16], {'all': 'chrome'}),
                        pc([4, 14.75, 13.25], [12, 15.75, 13.5], {'all': 'bulb_on'})], 'med_mirror')


def towel_bar_b(stage):
    # His side of the upstairs bath: an oak dowel on two oak brackets with his sage towel over it (0); or a brass hook with his robe
    # hanging from it, down past the cell into the one below (1).
    if stage == 0:
        o, t = {'all': 'oak'}, {'all': 'towel_stripe'}
        return house_model([pc([2, 8.5, 12.5], [3.5, 10.5, 16], o), pc([12.5, 8.5, 12.5], [14, 10.5, 16], o),
                            pc([3.5, 9, 12.75], [12.5, 10, 13.75], o),
                            pc([4, 2, 12], [12, 10.25, 12.75], t, uv={'north': FULL, 'south': FULL}),
                            pc([4, 4, 13.75], [12, 10.25, 14.5], t, uv={'north': FULL, 'south': FULL}),
                            pc([4, 10.25, 12], [12, 10.75, 14.5], t)], 'towel_stripe')
    b, r = {'all': 'brass'}, {'all': 'robe'}
    return house_model([pc([7, 12, 14.5], [9, 13, 16], b), pc([7, 13, 14], [9, 14, 15], b),
                        pc([3.5, -6, 11.5], [12.5, 12, 14.5], r, uv={'north': FULL, 'south': on('robe', 9, 18, 'back')}),
                        pc([5.5, 11.5, 11], [10.5, 13.5, 14.5], r),
                        pc([2, -1, 12], [3.5, 11, 14], r), pc([12.5, -1, 12], [14, 11, 14], r),
                        pc([6, -3, 11], [7, 3, 11.5], r), pc([9, -2, 11], [10, 3, 11.5], r)], 'robe')


def curtain_on_rod(stage, tex):
    # A shower curtain hung at the open side of a tub, in the cell beside it with its back to the tub's edge: the rod at head height
    # and over, the curtain drawn across (0), pushed back to one end (1), or only the rod (2).
    c = {'all': 'chrome'}
    e = [pc([0, 29, 14.5], [16, 30, 15.5], c)]
    if stage == 0:
        e.append(pc([0, 5, 14.75], [16, 29, 15.25], {'all': tex}, uv={'north': FULL, 'south': FULL}))
    elif stage == 1:
        e.append(pc([0, 5, 13.5], [4, 29, 16], {'all': tex}, uv={'north': FULL, 'south': FULL, 'east': FULL, 'west': FULL}))
    return house_model(e, tex if stage < 2 else 'chrome')


def tub_bench():
    # Kelly's tub foot with the transfer bench across its wall: the white molded seat and its back over the tub, two aluminium legs
    # standing in the tub and two on the bathroom floor outside it, to the west as drawn, where she comes alongside in her chair.
    e = tub(1)['elements']
    seat, al = {'all': 'bench_seat'}, {'all': 'aluminum'}
    e = e + [pc([-9, 9.5, 3], [12, 11, 13], seat), pc([10.5, 11, 3], [12, 17, 13], seat),
             pc([9.5, 2, 3.5], [10.5, 9.5, 4.5], al), pc([9.5, 2, 11.5], [10.5, 9.5, 12.5], al),
             pc([-8, 0, 3.5], [-7, 9.5, 4.5], al), pc([-8, 0, 11.5], [-7, 9.5, 12.5], al)]
    return house_model(e, 'bench_seat')


def tp_holder():
    # By her toilet: the chrome holder on the wall and its roll.
    c = {'all': 'chrome'}
    return house_model([pc([3, 8, 13.5], [4, 10, 16], c), pc([12, 8, 13.5], [13, 10, 16], c),
                        pc([4, 6.5, 10], [12, 11, 14], {'all': 'tp_roll', 'east': 'tp_end', 'west': 'tp_end'}, uv={'east': FULL, 'west': FULL})], 'tp_roll')


def wastebasket_model(study):
    # A small wastebasket: hers in the bath, woven, tissues in it (0); the study's wire one, crumpled paper and the fortune's slip (1).
    w = 'waste_wire' if study else 'waste_bath'
    inside = 'waste_study_in' if study else 'waste_bath_in'
    return house_model([pc([5, 0, 5], [11, 7, 5.5], {'all': w}), pc([5, 0, 10.5], [11, 7, 11], {'all': w}),
                        pc([5, 0, 5.5], [5.5, 7, 10.5], {'all': w}), pc([10.5, 0, 5.5], [11, 7, 10.5], {'all': w}),
                        pc([5.5, 0, 5.5], [10.5, 4.5 if study else 5, 10.5], {'up': inside})], w)


def toiletries(stage):
    # On a vanity's top, a pixel below the cell: hers (0), the pump bottle of lotion, the toothbrush cup with two brushes, her
    # hairbrush laid down; his (1), the shaving mug and brush, the razor, the aftershave.
    k = lambda n: {'all': 'kit_' + n}
    if stage == 0:
        e = [pc([3, -1, 10], [5.5, 5, 12.5], k('lotion'), uv={'north': FULL}), pc([3.75, 5, 10.75], [4.75, 6, 11.75], k('pump')),
             pc([4, 5.25, 9.5], [4.5, 5.75, 10.75], k('pump')),
             pc([11, -1, 11], [13.5, 3, 13.5], k('cup')), pc([11.75, 3, 12], [12.25, 7, 12.5], k('handle')),
             pc([12.5, 3, 11.75], [13, 6.5, 12.25], k('handle_b')), pc([11.5, 6, 11.75], [12.25, 7, 12.5], k('bristle')),
             pc([5, -1, 3], [9, 0, 5], k('hairbrush')), pc([9, -1, 3.5], [12.5, -0.25, 4.5], k('hairbrush'))]
        return house_model(e, 'kit_lotion')
    e = [pc([10.5, -1, 10.5], [13.5, 3, 13.5], {'all': 'kit_mug', 'up': 'kit_lather'}), pc([11.25, 3, 11.25], [12.75, 5, 12.75], k('lather')),
         pc([11.5, 5, 11.5], [12.5, 7, 12.5], k('hairbrush')),
         pc([3, -1, 5], [4, -0.5, 10], k('razor')), pc([2.5, -1, 4], [4.5, -0.25, 5], k('razor')),
         pc([4, -1, 11], [6.5, 4, 13], k('aftershave'), uv={'north': FULL}), pc([4.5, 4, 11.5], [6, 5, 12.5], k('razor'))]
    return house_model(e, 'kit_mug')


def nightstand_with(stage, kelly):
    # The two sides of the bed. Mark's nightstand with his clock radio at the front, its numbers glowing; Kelly's with her water glass,
    # her pill bottle and the television's remote. Each bare of a lamp (0), the lamp out (1), or the lamp lit (2).
    e = nightstand(stage)['elements']
    if kelly:
        e = e + [pc([10.5, 12.75, 3.5], [12.5, 16, 5.5], {'all': 'water_glass'}, uv={'north': FULL, 'south': FULL, 'east': FULL, 'west': FULL}),
                 pc([3, 12.75, 3.5], [4.75, 15, 5.25], {'all': 'pill_bottle', 'up': 'kit_pump'}, uv={'north': FULL, 'south': FULL, 'east': FULL, 'west': FULL}),
                 pc([2.5, 12.75, 8], [4, 13.25, 12.5], {'all': 'remote'})]
        return house_model(e, 'pill_bottle')
    e = e + [pc([2.25, 12.75, 3.25], [6.25, 15.25, 6], {'all': 'clock_case', 'north': 'clock_face'}, uv={'north': FRONTS['clock_face'].uv('16x10', 16, 10, False)}, glow=True)]
    return house_model(e, 'clock_face')


def rug():
    # The braided oval rug at the bed's foot, two cells wide (into the cell to the east, as the bed is).
    return house_model([pc([0, 0, 0], [16, 0.5, 16], {'up': 'rug_west', 'down': 'rug_west'}, uv={'up': FULL, 'down': FULL}),
                        pc([16, 0, 0], [32, 0.5, 16], {'up': 'rug_east', 'down': 'rug_east'}, uv={'up': FULL, 'down': FULL})], 'rug_west')


def curtains(stage):
    # Linen curtains at the bedroom window, in the room's cell before it, the window to the south as drawn: drawn shut, the lower
    # block (0) and the upper with the oak rod and its finials (1); or open, from the upper block, the two panels gathered at the
    # sides down past the lower (2).
    l = {'all': 'curtain_linen'}
    o = {'all': 'oak'}
    rod = [pc([-2, 14, 12.5], [18, 15, 13.5], o), pc([-3, 13.5, 12], [-2, 15.5, 14], o), pc([18, 13.5, 12], [19, 15.5, 14], o),
           pc([-1, 14, 13.5], [0, 15, 16], o), pc([16, 14, 13.5], [17, 15, 16], o)]
    if stage == 2:
        return house_model(rod + [pc([-2.5, -15.5, 13.5], [1.5, 14, 15], l, uv={'north': FULL, 'south': FULL}),
                                  pc([14.5, -15.5, 13.5], [18.5, 14, 15], l, uv={'north': FULL, 'south': FULL})], 'curtain_linen')
    top = 14 if stage == 1 else 16
    bottom = 0 if stage == 1 else 0.5
    e = [pc([-1, bottom, 13.75], [8.25, top, 14.5], l, uv={'north': FULL, 'south': FULL}),
         pc([7.75, bottom, 13.5], [17, top, 14.25], l, uv={'north': FULL, 'south': FULL})]
    return house_model(e + (rod if stage == 1 else []), 'curtain_linen')


def laundry():
    # The laundry basket by the closet: woven wicker, heaped with the week's wash, a sleeve over its edge.
    w = {'all': 'wicker'}
    return house_model([pc([3, 0, 4], [13, 9, 4.75], w), pc([3, 0, 11.25], [13, 9, 12], w), pc([3, 0, 4.75], [3.75, 9, 11.25], w),
                        pc([12.25, 0, 4.75], [13, 9, 11.25], w), pc([3.75, 0, 4.75], [12.25, 8.5, 11.25], {'up': 'laundry'}),
                        pc([9, 4, 3.5], [11, 9, 4], {'all': 'laundry'})], 'wicker')


def wedding_frame():
    # Over the bed: the larger frame, the two of them at the altar.
    f = 'frame'
    return house_model([pc([1, 1, 15], [15, 15, 16], {'all': f, 'north': 'photo_wedding'}, uv={'north': FULL})], 'photo_wedding')


def drive_gate(stage):
    # One leaf of the gate across the driveway, three cells wide and a block and a half high, hung at the west end as drawn: the
    # hanging stile with its two iron straps (0), the middle (1), the meeting stile with its half of the hasp and the bolt that
    # drops into the drive (2). Five rails, closer together toward the ground, and a brace from the foot of the hanging stile up to
    # the head of the other. The other leaf is this one turned round, so whatever is on one face of the wood is on both.
    r, s, i = {'all': 'gate_rail'}, {'all': 'gate_stile'}, {'all': 'gate_iron'}
    x0, x1 = (3 if stage == 0 else 0), (13.5 if stage == 2 else 16)
    e = [pc([x0, y0, 7], [x1, y1, 9], r) for y0, y1 in ((2.5, 5), (7, 9), (11.5, 13.5), (16, 18), (20.5, 23))]
    y = 6.07 + 6.627 * stage
    e.append(pc([-0.66, y - 1.25, 7.4], [16.66, y + 1.25, 8.6], {**r, 'east': None, 'west': None}, rot=('z', 22.5, [8, y, 8])))
    if stage == 0:
        e += [pc([0, 1.5, 6.5], [3, 16, 9.5], s), pc([0, 16, 6.5], [3, 24, 9.5], s),
              pc([0, 3, 6.25], [9, 4.5, 9.75], i), pc([0, 21, 6.25], [9, 22.5, 9.75], i)]
    if stage == 2:
        e += [pc([13.5, 1.5, 6.5], [16, 16, 9.5], s), pc([13.5, 16, 6.5], [16, 24, 9.5], s), pc([14, 12, 6], [16, 14.5, 10], i),
              pc([11.25, 0, 6.25], [12, 14.5, 7], i), pc([10.75, 7.5, 6], [12.5, 8.5, 7], i), pc([11.25, 14.5, 5.25], [12, 15.25, 7], i)]
    return house_model(e, 'gate_rail')


REVIEW_KINDS = ['window', 'window_inner', 'shutters', 'gutter', 'porch_light', 'garage_door', 'ramp', 'ramp_rail', 'shop_light', 'closet_door',
                'toilet_b', 'tub_shower', 'vanity_b', 'med_cabinet', 'towel_bar_b', 'shower_curtain', 'bath_curtain', 'tub_bench',
                'tp_holder', 'wastebasket', 'toiletries', 'nightstand_b', 'nightstand_c', 'rug', 'curtains', 'laundry', 'drive_gate']
REVIEW_STAGES = {'drive_gate': 3, 'window': 3, 'window_inner': 3, 'shutters': 3, 'gutter': 3, 'porch_light': 2, 'garage_door': 3, 'ramp': 2, 'ramp_rail': 2, 'shop_light': 2,
                 'closet_door': 2, 'tub_shower': 2, 'towel_bar_b': 2, 'shower_curtain': 3, 'bath_curtain': 3, 'wastebasket': 2,
                 'toiletries': 2, 'nightstand_b': 3, 'nightstand_c': 3, 'curtains': 3, 'photo': 2}


def review_models():
    m = {'toilet_b_0': toilet_b(), 'vanity_b_0': vanity_b(), 'med_cabinet_0': med_cabinet(), 'tub_bench_0': tub_bench(),
         'tp_holder_0': tp_holder(), 'rug_0': rug(), 'laundry_0': laundry(), 'photo_1': wedding_frame()}
    for s in range(3):
        m[f'window_{s}'] = window(s); m[f'window_inner_{s}'] = window_inner(s); m[f'shutters_{s}'] = window(s, True); m[f'gutter_{s}'] = gutter(s); m[f'garage_door_{s}'] = garage_door(s); m[f'drive_gate_{s}'] = drive_gate(s)
        m[f'shower_curtain_{s}'] = curtain_on_rod(s, 'curtain_vinyl'); m[f'bath_curtain_{s}'] = curtain_on_rod(s, 'curtain_kelly')
        m[f'nightstand_b_{s}'] = nightstand_with(s, False); m[f'nightstand_c_{s}'] = nightstand_with(s, True); m[f'curtains_{s}'] = curtains(s)
    for s in range(2):
        m[f'porch_light_{s}'] = porch_light(s == 1); m[f'ramp_{s}'] = ramp(s); m[f'ramp_rail_{s}'] = ramp(s, True)
        m[f'shop_light_{s}'] = shop_light(s == 1); m[f'closet_door_{s}'] = closet_door(s); m[f'tub_shower_{s}'] = tub_shower(s)
        m[f'towel_bar_b_{s}'] = towel_bar_b(s); m[f'wastebasket_{s}'] = wastebasket_model(s == 1); m[f'toiletries_{s}'] = toiletries(s)
    return m


# ---------------------------------------------------------------------------- the other, and the deer
ENTITY = A / 'textures/entity'


def faces_of(u, v, w, h, d):
    return {'top': (u + d, v, w, d), 'bottom': (u + d + w, v, w, d), 'right': (u, v + d, d, h), 'front': (u + d, v + d, w, h),
            'left': (u + d + w, v + d, d, h), 'back': (u + 2 * d + w, v + d, w, h)}


def likeness(source):
    """The other: Kelly's own sheet (literary_people_kelly, or the man Kelly's) gone to shadow. Every pixel kept but dropped to a
    near-black of its own lightness, so the clothes' folds and the hair still read in the dark; the eyes made a deer's, large and
    wet-dark with one point of light and no whites; the feet bare; and at the right hip the mouth, a dark lipped slit."""
    with Image.open(ENTITY / f'{source}.png') as kept:
        base = kept.convert('RGBA')
    im = base.copy(); px = im.load(); k = im.size[0] // 128; rnd = random.Random(4401 + len(source))
    for y in range(im.size[1]):
        for x in range(im.size[0]):
            r, g, b, a = px[x, y]
            if a:
                v = 12 + int((.3 * r + .59 * g + .11 * b) * .2)
                px[x, y] = (v + 2, v, v + 3, a)

    def put(x, y, c, n=0):
        n = rnd.randint(-n, n) if n else 0
        px[x, y] = (max(0, min(255, c[0] + n)), max(0, min(255, c[1] + n)), max(0, min(255, c[2] + n)), 255)

    # The eyes: on the head's front (8,8)+8 and on its outer layer's front (40,8)+8 left clear, two ellipses where hers were.
    u, v = 8 * k, 8 * k
    for cx in (2.4, 5.6):
        for y in range(v, v + 8 * k):
            for x in range(u, u + 8 * k):
                fx, fy = (x - u + .5) / k, (y - v + .5) / k
                d = ((fx - cx) / 1.45) ** 2 + ((fy - 4.1) / 1.05) ** 2
                if d < 1:
                    put(x, y, (10, 6, 6) if d < .55 else (26, 16, 12), 2)
        hx, hy = u + round((cx - .55) * k), v + round(3.6 * k)
        for dx in range(max(1, k // 2)):
            for dy in range(max(1, k // 2)):
                put(hx + dx, hy + dy, (214, 210, 200))
    # The feet: the lowest two pixels of each leg's four sides her shadowed skin, the toes parted on the fronts; the soles dark.
    skin = rgb('#d4ae94'); sv = 12 + int((.3 * skin[0] + .59 * skin[1] + .11 * skin[2]) * .2) + 10
    foot, sole, gap = (sv + 6, sv, sv - 2), (22, 18, 16), (sv - 18, sv - 21, sv - 20)
    for lu, lv in ((0, 16), (16, 48)):
        f = faces_of(lu, lv, 4, 12, 4)
        for side in ('front', 'back', 'left', 'right'):
            fu, fv, fw, fh = f[side]
            for y in range((fv + fh - 2) * k, (fv + fh) * k):
                for x in range(fu * k, (fu + fw) * k):
                    put(x, y, foot, 3)
            if side == 'front':
                for t in range(1, 4):
                    for y in range((fv + fh - 1) * k, (fv + fh) * k):
                        put((fu + t) * k, y, gap)
        fu, fv, fw, fh = f['bottom']
        for y in range(fv * k, (fv + fh) * k):
            for x in range(fu * k, (fu + fw) * k):
                put(x, y, sole, 4)
    for ou, ov in ((0, 32), (0, 48)):
        f = faces_of(ou, ov, 4, 12, 4)
        for side in ('front', 'back', 'left', 'right', 'bottom'):
            fu, fv, fw, fh = f[side]
            top = fv if side == 'bottom' else fv + fh - 2
            for y in range(top * k, (fv + fh) * k):
                for x in range(fu * k, (fu + fw) * k):
                    px[x, y] = (0, 0, 0, 0)
    # The mouth at the right hip: on the body's front, low on the wearer's right, a lens-shaped slit with its lips and one wet glint.
    bu, bv = 20 * k, 20 * k
    cx, cy = 1.9, 10.6
    for y in range(bv + 9 * k, bv + 12 * k):
        for x in range(bu, bu + 4 * k):
            fx, fy = (x - bu + .5) / k, (y - bv + .5) / k
            d = ((fx - cx) / 1.6) ** 2 + ((fy - cy) / .62) ** 2
            if d < 1:
                put(x, y, (8, 4, 5) if d < .35 else (58, 30, 32), 2)
    put(bu + round(1.4 * k), bv + round(10.4 * k), (150, 120, 118))
    return im


def fur(im, box, color, k, seed, belly=None, back=None):
    """Paints one face of the deer: its coat in short strokes of a darker and a lighter tone along the lie of the hair, a pale band
    toward one edge (belly) or a darker one (back) if asked."""
    px = im.load(); rnd = random.Random(seed)
    u, v, w, h = box
    c = rgb(color)
    for y in range(v * k, (v + h) * k):
        for x in range(u * k, (u + w) * k):
            t = (y - v * k) / max(1, h * k - 1)
            col = c
            if belly and t > belly[0]:
                col = rgb(belly[1])
            if back and t < back[0]:
                col = rgb(back[1])
            n = rnd.randint(-5, 5)
            px[x, y] = (max(0, min(255, col[0] + n)), max(0, min(255, col[1] + n)), max(0, min(255, col[2] + n)), 255)
    for _ in range(w * h * k // 3):
        x, y = rnd.randrange(u * k, (u + w) * k), rnd.randrange(v * k, (v + h) * k)
        r, g, b, a = px[x, y]
        dk = rnd.choice([-14, -9, 8])
        for dy in range(rnd.randint(1, 3)):
            if y + dy < (v + h) * k:
                px[x, y + dy] = (max(0, r + dk), max(0, g + dk), max(0, b + dk), 255)


def deer():
    """The deer on the lawn by Stan's truck: a mule deer in its winter coat, for the house's own deer at the elk's geometry
    (LiteraryRenderers.ElkModel, 128 by 64, drawn here at four pixels to the unit): the coat a dun gray-brown, darker along the back,
    the belly pale; the white rump and the white tail with its black tip; the large ears, gray outside, pale within and rimmed dark;
    the dark forehead, the pale muzzle and the black nose; the white throat patch; the eyes dark, ringed pale."""
    k = 4
    im = Image.new('RGBA', (128 * k, 64 * k), (0, 0, 0, 0)); px = im.load()
    coat, dorsal, belly, rump, leg, hoof = '#8a7d6c', '#6c604f', '#d8ccb2', '#ece6d8', '#94795a', '#26201c'
    body = faces_of(0, 0, 10, 12, 23)
    fur(im, body['top'], dorsal, k, 4501)
    fur(im, body['bottom'], belly, k, 4502)
    for i, side in enumerate(('right', 'left')):
        fur(im, body[side], coat, k, 4503 + i, belly=(.78, belly), back=(.2, dorsal))
    fur(im, body['front'], coat, k, 4505, back=(.15, dorsal))
    fur(im, body['back'], rump, k, 4506, back=(.12, dorsal))
    # The rump patch's dark edge, round the white.
    u, v, w, h = body['back']
    for y in range(v * k, (v + h) * k):
        for x in (u * k, u * k + 1, (u + w) * k - 2, (u + w) * k - 1):
            px[x, y] = rgb(coat) + (255,)
    # On the flanks, the white of the rump showing round toward the back edge (the right face's left, the left face's right).
    for side in ('right', 'left'):
        u, v, w, h = body[side]
        for y in range((v + 2) * k, (v + 8) * k):
            for dx in range(k + 2):
                x = u * k + dx if side == 'right' else (u + w) * k - 1 - dx
                px[x, y] = rgb(rump) + (255,)
    neck = faces_of(0, 36, 7, 15, 8)
    for i, (side, c) in enumerate((('top', coat), ('bottom', coat), ('right', coat), ('left', coat), ('front', coat), ('back', dorsal))):
        fur(im, neck[side], c, k, 4510 + i)
    # The throat patch, white, high on the neck's front under the jaw.
    u, v, w, h = neck['front']
    for y in range((v + 1) * k, (v + 5) * k):
        for x in range((u + 1) * k, (u + w - 1) * k):
            px[x, y] = rgb(rump) + (255,)
    head = faces_of(68, 0, 8, 7, 10)
    for i, (side, c) in enumerate((('top', '#5e5246'), ('bottom', belly), ('right', coat), ('left', coat), ('front', '#5e5246'), ('back', coat))):
        fur(im, head[side], c, k, 4520 + i)
    for side in ('left', 'right'):
        u, v, w, h = head[side]
        ex = u + 2 if side == 'left' else u + w - 3.5
        x0, y0 = round(ex * k), round((v + 2.5) * k)
        for y in range(y0 - 2, y0 + k + 2):
            for x in range(x0 - 2, x0 + round(1.5 * k) + 2):
                px[x, y] = (226, 220, 206, 255)
        for y in range(y0, y0 + k):
            for x in range(x0, x0 + round(1.5 * k)):
                px[x, y] = (24, 18, 16, 255)
        px[x0 + 1, y0] = (196, 190, 176, 255)
    muzzle = faces_of(68, 20, 6, 4, 5)
    for i, side in enumerate(('top', 'bottom', 'right', 'left', 'back')):
        fur(im, muzzle[side], '#cfc6b4' if side != 'top' else '#7a6c5a', k, 4530 + i)
    u, v, w, h = muzzle['front']
    for y in range(v * k, (v + h) * k):
        for x in range(u * k, (u + w) * k):
            px[x, y] = (26, 22, 20, 255) if y < (v + 2) * k else (222, 216, 202, 255)
    for side in ('right', 'left'):
        u, v, w, h = muzzle[side]
        for x in range(u * k, (u + w) * k):
            px[x, (v + 3) * k] = (40, 32, 28, 255)
    ears = faces_of(100, 20, 6, 3, 2)
    for i, side in enumerate(('top', 'bottom', 'back', 'right', 'left')):
        fur(im, ears[side], '#3a322c' if side in ('top', 'bottom') else coat, k, 4540 + i)
    u, v, w, h = ears['front']
    for y in range(v * k, (v + h) * k):
        for x in range(u * k, (u + w) * k):
            edge = y < v * k + 2 or y >= (v + h) * k - 2 or x >= (u + w) * k - 3
            px[x, y] = (40, 34, 30, 255) if edge else (214, 200, 186, 255)
    legs = faces_of(32, 38, 3, 13, 3)
    for i, side in enumerate(legs):
        fur(im, legs[side], leg if side != 'front' else '#7a6248', k, 4550 + i)
    for side in ('front', 'back', 'left', 'right'):
        u, v, w, h = legs[side]
        for y in range((v + h - 4) * k, (v + h - 3) * k):
            for x in range(u * k, (u + w) * k):
                px[x, y] = (54, 46, 40, 255)
    hooves = faces_of(48, 38, 4, 2, 4)
    for i, side in enumerate(hooves):
        fur(im, hooves[side], hoof, k, 4560 + i)
    tail = faces_of(68, 38, 2, 2, 5)
    for i, side in enumerate(tail):
        fur(im, tail[side], rump, k, 4570 + i)
    for side in ('right', 'left', 'top', 'back'):
        u, v, w, h = tail[side]
        for y in range(v * k, (v + h) * k):
            for x in range(u * k, (u + w) * k):
                tip = side == 'back' or (side == 'right' and x < (u + 2) * k) or (side == 'left' and x >= (u + w - 2) * k) or (side == 'top' and y < (v + 2) * k)
                if tip:
                    px[x, y] = (24, 20, 18, 255)
    return im


def skins():
    return {'entity/literary_people_likeness.png': likeness('literary_people_kelly'),
            'entity/literary_people_likeness_m.png': likeness('literary_people_kelly_m'),
            'entity/literary_people_deer.png': deer()}


# ---------------------------------------------------------------------------- the review's blocks: models and states
def weighted(names, model_of, extra=None):
    """A block state's list of models, one per distinct picture, weighted by how often the picture is listed."""
    out = []
    for name in dict.fromkeys(names):
        v = {'model': model_of(name)}
        if names.count(name) > 1:
            v['weight'] = names.count(name)
        v.update(extra or {})
        out.append(v)
    return out if len(out) > 1 else out[0]


def roof_stairs(tex):
    # A roof's stair, its high side to the east as the game's own stairs are: the shingle's courses running along the eave (the top
    # faces' pictures turned a quarter), the soffit under it, and at the two ends, where a gable's rake shows them, the fascia.
    t = NS + f'block/people_{tex}'
    return {'parent': 'minecraft:block/block', 'textures': {'particle': t, 'roof': t, 'under': NS + 'block/people_soffit', 'end': NS + 'block/people_fascia'},
            'elements': [
                {'from': [0, 0, 0], 'to': [16, 8, 16], 'faces': {
                    'down': {'uv': [0, 0, 16, 16], 'texture': '#under', 'cullface': 'down'},
                    'up': {'uv': [0, 0, 16, 16], 'texture': '#roof', 'rotation': 90},
                    'north': {'uv': [0, 8, 16, 16], 'texture': '#end', 'cullface': 'north'},
                    'south': {'uv': [0, 8, 16, 16], 'texture': '#end', 'cullface': 'south'},
                    'west': {'uv': [0, 8, 16, 16], 'texture': '#roof', 'cullface': 'west'},
                    'east': {'uv': [0, 8, 16, 16], 'texture': '#roof', 'cullface': 'east'}}},
                {'from': [8, 8, 0], 'to': [16, 16, 16], 'faces': {
                    'up': {'uv': [0, 0, 16, 8], 'texture': '#roof', 'rotation': 90, 'cullface': 'up'},
                    'north': {'uv': [0, 0, 8, 8], 'texture': '#end', 'cullface': 'north'},
                    'south': {'uv': [8, 0, 16, 8], 'texture': '#end', 'cullface': 'south'},
                    'west': {'uv': [0, 0, 16, 8], 'texture': '#roof'},
                    'east': {'uv': [0, 0, 16, 8], 'texture': '#roof', 'cullface': 'east'}}}]}


def roof_slab(tex, top):
    t = NS + f'block/people_{tex}'
    y0, y1 = (8, 16) if top else (0, 8)
    side = [0, 16 - y1, 16, 16 - y0]
    return {'parent': 'minecraft:block/block', 'textures': {'particle': t, 'roof': t, 'under': NS + 'block/people_soffit', 'end': NS + 'block/people_fascia'},
            'elements': [{'from': [0, y0, 0], 'to': [16, y1, 16], 'faces': {
                'down': {'uv': [0, 0, 16, 16], 'texture': '#under', **({'cullface': 'down'} if not top else {})},
                'up': {'uv': [0, 0, 16, 16], 'texture': '#roof', 'rotation': 90, **({'cullface': 'up'} if top else {})},
                'north': {'uv': side, 'texture': '#end', 'cullface': 'north'}, 'south': {'uv': side, 'texture': '#end', 'cullface': 'south'},
                'west': {'uv': side, 'texture': '#roof', 'cullface': 'west'}, 'east': {'uv': side, 'texture': '#roof', 'cullface': 'east'}}}]}


def review_files():
    """The models and block states of the review's blocks: the variant pictures of the old materials and the new ones, the two
    faced floors, and the shingle's stairs and slab."""
    out = {}
    pics = VARIANTS
    for block, names in pics.items():
        for name in dict.fromkeys(names):
            out[f'models/block/people_{name}.json'] = {'parent': 'minecraft:block/cube_all', 'textures': {'all': NS + f'block/people_{name}'}}
        out[f'blockstates/people_{block}.json'] = {'variants': {'': weighted(names, lambda n: NS + f'block/people_{n}')}}
    ceilings = VARIANTS['ceiling']
    for block, floor in TWO_FACED.items():
        floors = VARIANTS.get(floor, [floor])
        names = []
        for fi, f in enumerate(dict.fromkeys(floors)):
            for ci, c in enumerate(dict.fromkeys(ceilings)):
                name = f'{block}_{"abcd"[fi]}{"abcd"[ci]}'
                names += [name] * (floors.count(f) * ceilings.count(c))
                out[f'models/block/people_{name}.json'] = {'parent': 'minecraft:block/cube_bottom_top',
                                                           'textures': {'top': NS + f'block/people_{f}', 'bottom': NS + f'block/people_{c}', 'side': NS + 'block/people_plaster'}}
        laid = weighted(names, lambda n: NS + f'block/people_{n}')
        if block == 'floor_carpet':
            laid = [{**m, **({'y': y} if y else {})} for m in laid for y in looks.EVERY_WAY]
        out[f'blockstates/people_{block}.json'] = {'variants': {'': laid}}
    roofs = list(dict.fromkeys(VARIANTS['shingle']))
    for tex in roofs:
        sfx = '' if tex == 'shingle' else '_' + tex.split('_')[-1]
        out[f'models/block/people_shingle_stairs{sfx}.json'] = roof_stairs(tex)
        for shape in ('inner', 'outer'):
            out[f'models/block/people_shingle_stairs_{shape}{sfx}.json'] = {'parent': f'minecraft:block/{shape}_stairs', 'textures': {
                'bottom': NS + 'block/people_soffit', 'top': NS + f'block/people_{tex}', 'side': NS + f'block/people_{tex}'}}
        out[f'models/block/people_shingle_slab{sfx}.json'] = roof_slab(tex, False)
        out[f'models/block/people_shingle_slab_top{sfx}.json'] = roof_slab(tex, True)
    sfxs = [('' if t == 'shingle' else '_' + t.split('_')[-1], {'weight': VARIANTS['shingle'].count(t)} if VARIANTS['shingle'].count(t) > 1 else {}) for t in roofs]
    stairs = {}
    turn = {'east': 0, 'south': 90, 'west': 180, 'north': 270}
    for facing, y in turn.items():
        for half in ('bottom', 'top'):
            for shape in ('straight', 'inner_left', 'inner_right', 'outer_left', 'outer_right'):
                kind = '' if shape == 'straight' else '_' + shape.split('_')[0]
                if shape == 'straight':
                    yy, lock = y, False
                elif half == 'bottom':
                    yy, lock = (y - 90) % 360 if shape.endswith('left') else y, True
                else:
                    yy, lock = y if shape.endswith('left') else (y + 90) % 360, True
                extra = {}
                if half == 'top':
                    extra['x'] = 180
                if yy:
                    extra['y'] = yy
                if lock:
                    extra['uvlock'] = True
                stairs[f'facing={facing},half={half},shape={shape}'] = [dict({'model': NS + f'block/people_shingle_stairs{kind}{s}'}, **extra, **often) for s, often in sfxs]
    out['blockstates/people_shingle_stairs.json'] = {'variants': stairs}
    out['blockstates/people_shingle_slab.json'] = {'variants': {
        'type=bottom': [{'model': NS + f'block/people_shingle_slab{s}', **often} for s, often in sfxs],
        'type=top': [{'model': NS + f'block/people_shingle_slab_top{s}', **often} for s, often in sfxs],
        'type=double': weighted(VARIANTS['shingle'], lambda n: NS + f'block/people_{n}')}}
    return out


HOUSE_KINDS = ['banister', 'balustrade', 'counter', 'sink', 'range', 'fridge', 'upper', 'hood', 'table', 'kitchen_chair', 'boxes',
               'toilet', 'vanity', 'tub', 'towel_bar', 'bath_mat', 'bed', 'nightstand', 'dresser', 'sofa', 'coffee_table', 'tv',
               'floor_lamp', 'pendant', 'ceiling_light', 'coat_hooks', 'shoe_bench', 'desk', 'desk_chair', 'bookcase', 'workbench',
               'shelf', 'water_heater', 'sump', 'car_front', 'car_rear', 'truck_front', 'truck_rear', 'solid']
HOUSE_STAGES = {'balustrade': 2, 'counter': 2, 'table': 3, 'boxes': 3, 'tub': 2, 'bed': 2, 'nightstand': 3, 'sofa': 2, 'tv': 2,
                'floor_lamp': 2, 'pendant': 2, 'ceiling_light': 2, 'car_front': 2, 'truck_front': 2}


def house_models():
    m = {'banister_0': banister(), 'balustrade_0': balustrade(False), 'balustrade_1': balustrade(True),
         'counter_0': counter(False), 'counter_1': counter(True), 'sink_0': sink(), 'range_0': stove(), 'fridge_0': fridge(),
         'upper_0': upper(), 'hood_0': hood(), 'kitchen_chair_0': kitchen_chair(), 'toilet_0': toilet(), 'vanity_0': vanity(),
         'towel_bar_0': towel_bar(), 'bath_mat_0': bath_mat_model(), 'dresser_0': dresser(), 'coffee_table_0': coffee_table(),
         'coat_hooks_0': coat_hooks(), 'shoe_bench_0': shoe_bench(), 'desk_0': desk(), 'desk_chair_0': desk_chair(),
         'bookcase_0': bookcase(), 'workbench_0': workbench(), 'shelf_0': shelf(), 'water_heater_0': water_heater(), 'sump_0': sump(),
         'car_front_0': car(True), 'car_front_1': car(True, True), 'car_rear_0': car(False),
         'truck_front_0': truck(True), 'truck_front_1': truck(True, True), 'truck_rear_0': truck(False), 'solid_0': solid_model()}
    for s in range(3):
        m[f'table_{s}'] = table(s); m[f'boxes_{s}'] = boxes(s); m[f'nightstand_{s}'] = nightstand(s)
    for s in range(2):
        m[f'tub_{s}'] = tub(s); m[f'bed_{s}'] = bed(s); m[f'sofa_{s}'] = sofa(s); m[f'tv_{s}'] = tv(s == 1)
        m[f'floor_lamp_{s}'] = floor_lamp(s == 1); m[f'pendant_{s}'] = pendant(s == 1); m[f'ceiling_light_{s}'] = ceiling_light(s == 1)
    return m


KINDS = ['chair', 'newel', 'mirror', 'case', 'photo', 'railing', 'mattress', 'offer', 'phone', 'cards', 'grab_rail', 'runner', 'bucket', 'cup', 'streak']
STAGES = {'mirror': 2, 'mattress': 3, 'cards': 2, 'runner': 2, 'bucket': 3, 'streak': 2, 'newel': 2}
KINDS += HOUSE_KINDS
STAGES.update(HOUSE_STAGES)
KINDS += REVIEW_KINDS
STAGES.update(REVIEW_STAGES)
FACING_Y = {'north': 0, 'east': 90, 'south': 180, 'west': 270}
MAX_STAGE = 3
# What a visitor carries, by custom model data from 1: the work case, the folded spare chair, the rolled runner.
CARRIED = {'case': 'case_0', 'chair': 'chair_0', 'runner': 'runner_carry'}
DISPLAY = {
    'gui': {'rotation': [30, 225, 0], 'translation': [0, 0, 0], 'scale': [0.625, 0.625, 0.625]},
    'ground': {'rotation': [0, 0, 0], 'translation': [0, 3, 0], 'scale': [0.25, 0.25, 0.25]},
    'fixed': {'rotation': [0, 0, 0], 'translation': [0, 0, 0], 'scale': [0.5, 0.5, 0.5]},
    'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 2.5, 0], 'scale': [0.375, 0.375, 0.375]},
    'thirdperson_lefthand': {'rotation': [75, 45, 0], 'translation': [0, 2.5, 0], 'scale': [0.375, 0.375, 0.375]},
    'firstperson_righthand': {'rotation': [0, 45, 0], 'translation': [0, -2, 0], 'scale': [0.6, 0.6, 0.6]},
    'firstperson_lefthand': {'rotation': [0, 225, 0], 'translation': [0, -2, 0], 'scale': [0.6, 0.6, 0.6]},
}
NAMES = {'people_fitting': 'Household Fitting', 'people_tile_large': 'Foyer Tile', 'people_tile_small': 'Kitchen Tile', 'people_boards': 'Oak Boards',
         'people_carpet': 'Carpet', 'people_plaster': 'Painted Plaster', 'people_trim': 'Gloss Trim', 'people_siding': 'Lap Siding',
         'people_shingle': 'Asphalt Shingle', 'people_concrete': 'Garage Concrete', 'people_drive': 'Driveway', 'people_plywood': 'Plywood',
         'people_sawdust': 'Sawdust',
         # The review's art pass.
         'people_foundation': 'Poured Foundation',
         'people_corner': 'Corner Board',
         'people_fascia': 'Fascia Board',
         'people_soffit': 'Vented Soffit',
         'people_ceiling': 'Drywall Ceiling',
         'people_floor_carpet': 'Carpeted Floor',
         'people_floor_boards': 'Oak Board Floor',
         'people_bath_floor': 'Hex Mosaic Tile',
         'people_bath_tile_b': 'Octagon Floor Tile',
         'people_wall_tile': 'Bath Wall Tile',
         'people_wall_tile_cap': 'Bullnose Wall Tile',
         'people_plaster_base': 'Plaster with Baseboard',
         'people_drywall_raw': 'Taped Drywall',
         'people_joists': 'Open Joists',
         'people_shingle_stairs': 'Asphalt Shingle Stairs',
         'people_shingle_slab': 'Asphalt Shingle Slab'}
ITEM_NAMES = {'item.the_oldest_house.people_carried': 'Something to Carry'}


def files():
    out = {}
    for name in materials():
        out[f'models/block/people_{name}.json'] = {'parent': 'minecraft:block/cube_all', 'textures': {'all': NS + f'block/people_{name}'}}
        out[f'blockstates/people_{name}.json'] = {'variants': {'': {'model': NS + f'block/people_{name}'}}}
    for key, obj in fitting_models().items():
        out[f'models/block/people/{key}.json'] = obj
    variants = {}
    for kind in KINDS:
        for facing, y in FACING_Y.items():
            for stage in range(MAX_STAGE):
                drawn = stage if stage < STAGES.get(kind, 1) else 0
                v = {'model': NS + f'block/people/{kind}_{drawn}'}
                if y:
                    v['y'] = y
                variants[f'facing={facing},kind={kind},stage={stage}'] = v
    out['blockstates/people_fitting.json'] = {'variants': variants}
    for kind, drawn in CARRIED.items():
        out[f'models/item/people_carried_{kind}.json'] = {'parent': NS + f'block/people/{drawn}',
                                                          'display': {**DISPLAY, 'gui': in_slot(out[f'models/block/people/{drawn}.json']['elements'], DISPLAY['gui'], 12)}}
    out['models/item/people_carried.json'] = {'parent': NS + 'item/people_carried_case',
                                              'overrides': [{'predicate': {'custom_model_data': i + 1}, 'model': NS + f'item/people_carried_{kind}'} for i, kind in enumerate(CARRIED)]}
    out.update(review_files())
    return out


def main():
    check = argparse.ArgumentParser()
    check.add_argument('--check', action='store_true')
    check = check.parse_args().check
    images, data = textures(), files()
    # 0.4.840 (docs/TILES_0_4_840.md): the marks that had been in every square are in one here and there.
    looks.looks(images, data, 'people_plywood', 'block/people_plywood', 6, [(plywood_sheet(1), 6), (plywood_sheet(2), 6), (plywood_sheet(3), 1), (plywood_sheet(4), 1)])
    looks.looks(images, data, 'people_drive', 'block/people_drive', 12, [(concrete('#5c5a58', 2542, v), 1) for v in (1, 2, 3)], looks.EVERY_WAY)
    # 0.4.843: the sawdust's curls had lain in the same slanting row in every block; the carpet and the garage's floor had one picture, laid one way.
    looks.looks(images, data, 'people_sawdust', 'block/people_sawdust', 1, [(sawdust(1), 1)], looks.EVERY_WAY)
    looks.turned(data, 'people_carpet', 'people_concrete')
    models = fitting_models()
    for kind in KINDS:
        for stage in range(STAGES.get(kind, 1)):
            assert f'{kind}_{stage}' in models, (kind, stage)
    for key, obj in models.items():
        for tex in obj['textures'].values():
            assert f'block/people/{tex.split("people/")[1]}.png' in images, (key, tex)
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
    lang_path = A / 'lang/en_us.json'; lang = json.loads(lang_path.read_text())
    wanted = {**{f'block.the_oldest_house.{k}': v for k, v in NAMES.items()}, **ITEM_NAMES}
    for key, name in wanted.items():
        if check:
            assert lang.get(key) == name, key
        else:
            lang[key] = name
    if not check:
        lang_path.write_text(flicker.dumps(lang, indent=2, ensure_ascii=False) + '\n')
    print(('Verified' if check else 'Drew') + f' the house Stan built: {len(images)} textures, {len(data)} models and states.')


if __name__ == '__main__':
    main()

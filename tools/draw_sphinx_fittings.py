"""The Sphinx (0.4.306): her first crossing's fittings and the vestibule they stand in, in vanilla Minecraft's own manner.

Every texture is 16x16 from a small palette with per-pixel noise, the way vanilla's are drawn: quarry tiles four to a block like vanilla
bricks, a marked tile with a brass stud, limewash plaster with the faint mottling of vanilla's calcite, spruce ceiling boards in vanilla
spruce plank tones, and a plaster seam cracked in a door's shape. The fittings: the umbrella stand, a letter flap (shut, and open on a
real hole), a door latch (down and lifted), the stop pin (hidden, exposed, pulled), a grille, and her fingers, sandstone-coloured skin
painted like stone. Writes models, block states and names. --check verifies everything.
"""
from pathlib import Path
import argparse
import json
import flicker
import random
import looks
from PIL import Image
from redrawn import art

from draw_tank_fittings import new, shade, fill, dot, frame, line, element
import sphinx_face_art

ROOT = Path(__file__).resolve().parents[1]
A = ROOT / 'src/main/resources/assets/the_oldest_house'
NS = 'the_oldest_house:'
P = NS + 'block/sphinx/'


def noisy(palette, seed, weights=None):
    """Vanilla-style noise: each pixel picks from a few close tones rather than a smooth gradient."""
    im = Image.new('RGBA', (16, 16)); rnd = random.Random(seed)
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), shade(rnd.choices(palette, weights)[0], 0))
    return im


# ------------------------------------------------------------------------------------------------ materials
TILE = ['#9c5a3c', '#a4613f', '#94553a', '#8c5034']
GROUT = '#5e3a2a'


def tile(seed=3061):
    im = noisy(TILE, seed, [4, 3, 3, 1])
    for i in range(16):
        dot(im, i, 7, GROUT); dot(im, i, 15, GROUT); dot(im, 7, i, GROUT); dot(im, 15, i, GROUT)
    return im


def marked():
    im = tile(3062)
    # A brass stud at the crossing of the joints, catching the light on its top-left like vanilla's gold.
    fill(im, 6, 6, 10, 10, '#c9a43c'); dot(im, 6, 6, '#f2dc6e'); dot(im, 7, 6, '#f2dc6e'); dot(im, 6, 7, '#f2dc6e')
    dot(im, 9, 9, '#7a5e1c'); dot(im, 8, 9, '#8e6e22'); dot(im, 9, 8, '#8e6e22')
    return im


PLASTER = ['#e2ddd2', '#dbd6ca', '#d4cfc2', '#e8e4da']


def plaster(seed=3063):
    return noisy(PLASTER, seed, [5, 4, 2, 2])


def ceiling():
    # Vanilla spruce planks: four boards, the same dark seams and end grain.
    im = noisy(['#735432', '#6b4d2e', '#7a5a36', '#664a2c'], 3064, [4, 3, 2, 2])
    for y in (3, 7, 11, 15):
        for x in range(16):
            dot(im, x, y, '#4f3a22')
    for x, y in ((4, 1), (11, 5), (2, 9), (13, 13)):
        dot(im, x, y, '#4f3a22')
    return im


def seam():
    im = plaster(3065)
    for a, b in (((3, 0), (4, 6)), ((4, 6), (2, 11)), ((2, 11), (4, 16)), ((12, 0), (11, 5)), ((11, 5), (13, 10)), ((13, 10), (12, 16)), ((4, 6), (8, 7)), ((8, 7), (11, 5))):
        line(im, a[0], a[1], b[0], b[1], '#8c867a')
    return im


def dark():
    # Plaster the lamplight never reaches: almost black, the faintest mottle, so walls are walls and then are not.
    return noisy(['#141312', '#181715', '#11100f', '#1b1a18'], 3067, [4, 3, 2, 1])


ASHLAR = ['#a9a28f', '#a09987', '#b2ab98', '#989180']


def ashlar(seed=3091):
    # 0.4.335, the stair: dressed limestone in long courses, two to a block and staggered, like vanilla's stone bricks but paler.
    im = noisy(ASHLAR, seed, [4, 3, 2, 2])
    for x in range(16):
        dot(im, x, 7, '#6e695c'); dot(im, x, 15, '#6e695c')
    for y in range(0, 7):
        dot(im, 4, y, '#6e695c')
    for y in range(8, 15):
        dot(im, 12, y, '#6e695c')
    return im


# The upright joints of the flags' two courses in each look, none on a block's border. Where both courses have the same two joints, one large stone lies
# between them, as high as both.
FLAG_JOINTS = (((10,), (4,)), ((3, 12), (3, 12)), ((13,), (7,)), ((4, 11), (4, 11)), ((5,), (2, 9)))


def flags(look=0):
    """Worn flagstones, darker in the joints and smoothed down the middle where feet go. 0.4.840: the joints had run askew and stopped in the middle of a stone,
    the same way in every block. Every joint runs from one to another now, the level ones at the same heights in every look and the upright ones at other places
    in each, and a stone that goes on into the next block has the same tone in both."""
    rnd = random.Random(3092 + look * 100)
    im = Image.new('RGBA', (16, 16))
    upper, lower = FLAG_JOINTS[look]; large = upper == lower; own = rnd.choice((-5, -4, 4, 5))
    for y in range(16):
        course = int(y > 7)
        stands = FLAG_JOINTS[look][course]
        for x in range(16):
            inner = len(stands) == 2 and stands[0] < x < stands[1]
            if y == 0 or x in stands or y == 7 and not (large and inner):
                dot(im, x, y, '#5c584e')
                continue
            top, foot = (1, 15) if large and inner else ((1, 6), (8, 15))[course]
            smooth = 1 + 2 * min(2, y - top, foot - y, *(abs(x - u) - 1 for u in stands))
            dot(im, x, y, shade('#868173', rnd.randint(-3, 3) + (own if inner else (2, -2)[course]) + smooth)[:3])
    return im


def ashlar_seam():
    # Ashlar cracked through in the shape of a stair mouth: her weight came down on it and it closed.
    im = ashlar(3093)
    for a, b in (((2, 16), (2, 4)), ((2, 4), (8, 1)), ((8, 1), (14, 4)), ((14, 4), (14, 16)), ((5, 10), (8, 8)), ((8, 8), (11, 11))):
        line(im, a[0], a[1], b[0], b[1], '#3e3a33')
    return im


ROCK = ['#3a3836', '#33312f', '#42403d', '#2d2b29']


# The rock's looks: three of plain grain, then three with one broken crack each, its two halves given by where they begin, which way they run, how long
# they are, and their seeds.
ROCK_GRAIN = (3617, 4683, 3115, 3371, 3138, 3240)
ROCK_CRACKS = {3: (((2, 6), (1, 0), 6, 230), ((9, 5), (1, 0), 5, 241)), 4: (((9, 2), (0, 1), 6, 108), ((7, 9), (0, 1), 5, 310)),
               5: (((3, 4), (1, 1), 6, 278), ((9, 7), (1, 1), 4, 66))}


def rock(look=0):
    """0.4.336, the shelf: the dark halls' raw rock, close-grained, a little damp. 0.4.840: the same four dark strokes had stood in every block, and the
    far wall came out as fish scales. Most of the rock is plain grain now, in three pictures, since a turn does not change a wall."""
    im = noisy(ROCK, ROCK_GRAIN[look], [4, 3, 2, 2])
    for half in ROCK_CRACKS.get(look, ()):
        im = looks.crack(im, *half, '#1f1e1c')
    return im


def rock_seam():
    # Rock closed over where a ladder hooked: the crack runs across in a ladder's width.
    im = noisy(ROCK, 3102, [4, 3, 2, 2])
    for a, b in (((4, 0), (5, 16)), ((11, 0), (10, 16)), ((5, 5), (10, 4)), ((5, 11), (10, 12))):
        line(im, a[0], a[1], b[0], b[1], '#121110')
    return im


def materials():
    return {'tile': tile(), 'marked': marked(), 'plaster': plaster(), 'ceiling': ceiling(), 'seam': seam(), 'dark': dark(),
            'ashlar': ashlar(), 'flags': flags(), 'ashlar_seam': ashlar_seam(), 'rock': rock(), 'rock_seam': rock_seam()}


# ------------------------------------------------------------------------------------------------ fittings
def iron():
    return noisy(['#5a5a5a', '#4e4e4e', '#646464'], 3070)


def brass():
    im = noisy(['#c9a43c', '#b8932e', '#d6b24a'], 3071)
    return im


def stop_plate(pulled):
    """0.4.840: the ladder's stop plate had been a blank light gray square. A small iron plate let into the post, drawn at pixels 5 to 10 because the
    model's face shows just those: a darker rim, two screw heads in opposite corners, and a faint round seam about the end of the pin, which lies flush.
    Pulled, the pin has left its hole."""
    im = iron(); frame(im, 5, 5, 11, 11, '#454545')
    fill(im, 6, 6, 10, 10, '#626262')
    for x, y in ((7, 6), (8, 6), (6, 7), (6, 8), (9, 7), (9, 8), (7, 9), (8, 9)):
        dot(im, x, y, '#515151')
    fill(im, 7, 7, 9, 9, '#121212' if pulled else '#6c6c6c')
    for x, y in ((6, 6), (9, 9)):
        dot(im, x, y, '#8c8c8c')
    return im


def pot():
    # Glazed earthenware with brass bands, like vanilla's flower pot in tone.
    im = noisy(['#7a4632', '#84503a', '#6e3e2c'], 3072)
    for y in (1, 13):
        for x in range(16):
            dot(im, x, y, '#c9a43c'); dot(im, x, y + 1, '#8e6e22')
    return im


def umbrella():
    im = noisy(['#2e3a4a', '#283444', '#34404e'], 3073)
    for y in range(16):
        dot(im, 7, y, '#1c2430')
    return im


def flap():
    """The letter flap's plate: ten pixels by six in the middle of the sheet, where its face takes it from. 0.4.846: at one pixel to one; the whole sheet had been pressed onto it."""
    im = brass()
    im.alpha_composite(art("""
        rrrrrrrrrr
        rh......hr
        r.ssssss.r
        r.llllll.r
        r........r
        rrrrrrrrrr""", {'r': '#7a5e1c', 'h': '#f2dc6e', 's': '#3a2e14', 'l': '#e0c05c'}), (3, 5))
    return im


def latch(lifted):
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    fill(im, 5, 3, 11, 13, '#4e4e4e'); frame(im, 5, 3, 11, 13, '#2e2e2e')
    if lifted:
        line(im, 7, 9, 12, 4, '#7a7a7a'); line(im, 8, 9, 13, 4, '#5a5a5a')
    else:
        fill(im, 7, 7, 15, 9, '#7a7a7a'); dot(im, 14, 8, '#5a5a5a')
    # A chalk tick by the latch, the way someone marked it before.
    line(im, 1, 11, 2, 12, '#e8e8e0'); line(im, 2, 12, 4, 8, '#e8e8e0')
    return im


def grille():
    im = noisy(['#3e3e3e', '#464646'], 3074)
    for y in range(2, 14, 3):
        fill(im, 2, y, 14, y + 2, '#121212')
    frame(im, 0, 0, 16, 16, '#2a2a2a')
    return im


def skin():
    # Her skin: sandstone ochres with a painted band of faded blue across it, the colour left on old stone.
    im = noisy(['#cfa86a', '#c49c5e', '#d8b476', '#b88f52'], 3075, [4, 3, 2, 2])
    for x in range(16):
        dot(im, x, 9, '#5a7a96'); dot(im, x, 10, '#4e6c86')
    for x in range(0, 16, 4):
        dot(im, x, 5, '#a07a44')
    return im


def nail():
    im = noisy(['#e6d4b0', '#dcc8a2'], 3076)
    frame(im, 0, 0, 16, 16, '#a88c5e')
    return im


def eye_tiles(look=7):
    # Her eye, 64 by 32 pixels across eight blocks: sandstone lids with a painted kohl line that runs out past the outer corner,
    # a yellowed white, an amber iris with a darker rim, a round black pupil and one highlight. Recognizable from the one eye.
    import math
    W, H = 64, 32
    big = Image.new('RGBA', (W, H)); rnd = random.Random(3077)
    for y in range(H):
        for x in range(W):
            big.putpixel((x, y), shade(rnd.choice(['#b38a50', '#a8804a', '#bc9258', '#9e7844']), 0))
    cx, cy, rx, ry = 31.5, 16.5, 27.5, 12.0
    for y in range(H):
        for x in range(W):
            if ((x - cx) / rx) ** 2 + ((y - cy) / ry) ** 2 <= 1:
                big.putpixel((x, y), shade('#e2d6b0', rnd.randint(-8, 4)))
    # The pupil turned by the gaze: left/middle/right across, and (seen from below, where the picture's top is the hall side) toward
    # the hall upward, under her in the middle, away from it downward.
    col, row = look % 3, look // 3
    px, py = cx + (col - 1) * 9, cy + (1 - row) * 4
    for y in range(H):
        for x in range(W):
            d = math.hypot(x - px, y - py)
            if d <= 10.5 and ((x - cx) / rx) ** 2 + ((y - cy) / ry) ** 2 <= 1:
                c = '#0c0a08' if d <= 4.5 else ('#6a4410' if d > 9.2 else '#b07a1e')
                big.putpixel((x, y), shade(c, 0 if d <= 4.5 else rnd.randint(-10, 10)))
    # Beyond the lids the skin falls away into the dark, then nothing: no edge of a block, only the eye.
    for y in range(H):
        for x in range(W):
            e = ((x - cx) / (rx + 1.2)) ** 2 + ((y - cy) / (ry + 1.6)) ** 2
            if e > 1.9:
                big.putpixel((x, y), (0, 0, 0, 0))
            elif e > 1.0:
                big.putpixel((x, y), shade(rnd.choice(['#3e3220', '#352a1b', '#2c2316']), int(-24 * (e - 1.0))))
    for x, y in ((int(px) - 4, int(py) - 4), (int(px) - 3, int(py) - 4), (int(px) - 4, int(py) - 3)):
        big.putpixel((x, y), (250, 245, 220, 255))
    for x in range(2, 62):
        t = (x - cx) / (rx + .5)
        yt = int(round(cy - (ry + .6) * math.sqrt(max(0, 1 - t * t))))
        yb = int(round(cy + (ry + .4) * math.sqrt(max(0, 1 - t * t))))
        for k in range(3):
            big.putpixel((x, max(0, yt - k)), shade('#1a1c2c', 0))
        big.putpixel((x, min(H - 1, yb)), shade('#3a2c1e', 0))
    for i in range(8):
        big.putpixel((min(W - 1, 58 + i // 2), max(0, 15 - i)), shade('#1a1c2c', 0)); big.putpixel((min(W - 1, 59 + i // 2), max(0, 15 - i)), shade('#1a1c2c', 0))
    return [big.crop((c * 16, r * 16, c * 16 + 16, r * 16 + 16)) for r in range(2) for c in range(4)]


def skin_dark():
    # The rest of her face in the dark: the same sandstone, unlit, no painted band; half seen.
    return noisy(['#4a3c26', '#433622', '#52432a', '#3c3020'], 3079, [4, 3, 2, 2])


def fur(seed=3080):
    # Her coat: tawny, coarse, the hairs running down.
    im = noisy(['#b8904e', '#a8803f', '#c49c58', '#9c7438'], seed, [4, 3, 2, 2]); rnd = random.Random(seed + 1)
    for _ in range(18):
        x, y = rnd.randrange(16), rnd.randrange(15)
        dot(im, x, y, '#86622e'); dot(im, x, y + 1, '#86622e')
    return im


def claw():
    # A claw: dark keratin, paler where it grows out of the toe (the top rows), a hard highlight along its curve. 0.4.330 (owner: "one
    # nail per finger"): the pale root band was at the bottom, so each of a claw's two pieces showed its own band and read as two nails;
    # the root is at the top now, drawn once, on the upper piece only.
    im = noisy(['#2a2420', '#221d1a', '#332b25'], 3082)
    for y in range(16):
        dot(im, 2, y, '#5a4e42')
    for y in range(0, 3):
        for x in range(16):
            dot(im, x, y, '#6e5c48')
    return im


def pad():
    return noisy(['#3a2c26', '#33261f', '#43332b'], 3083)


def reach():
    # Her fingers coming down a wall: four long sandstone digits, the painted band at the knuckle.
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0)); rnd = random.Random(3078)
    for x0 in (0, 4, 8, 12):
        for x in range(x0, x0 + 3):
            for y in range(16):
                dot(im, x, y, shade(rnd.choice(['#cfa86a', '#c49c5e', '#d8b476']), 0)[:3])
        for y in range(16):
            dot(im, x0 + 2, y, '#a07a44')
        dot(im, x0, 7, '#5a7a96'); dot(im, x0 + 1, 7, '#5a7a96')
    return im


def socket():
    # 0.4.334: a survey socket, a brass plate screwed to the plaster with a bored hole for a pin, its rim worn bright.
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    fill(im, 4, 3, 12, 13, '#b8932e'); frame(im, 4, 3, 12, 13, '#7a5e1c')
    dot(im, 5, 4, '#f2dc6e'); dot(im, 10, 11, '#5e4614'); dot(im, 5, 11, '#5e4614'); dot(im, 10, 4, '#5e4614')
    fill(im, 7, 7, 9, 9, '#1e1a10'); dot(im, 6, 7, '#f2dc6e'); dot(im, 6, 8, '#d6b24a'); dot(im, 9, 9, '#8e6e22')
    return im


def tag():
    # A strip of surveyor's cloth tied below a pin's ring, darker at its knot. 0.4.846: the strip is a pixel and a half wide, so the pencil tick it had was a scribble; it went.
    im = new(base='#e4dccb', seed=3090, spread=2)
    fill(im, 0, 0, 16, 1, '#bdb39c')
    return im


def rail():
    # Wrought iron, blacked and worn bright at the top where hands go.
    im = noisy(['#2c2c2e', '#323234', '#28282a'], 3094)
    for x in range(16):
        dot(im, x, 0, '#5e5e62'); dot(im, x, 1, '#48484c')
    return im


def chip():
    return noisy(['#a49d8a', '#968f7d', '#b0a995', '#8a8372'], 3095, [3, 3, 2, 1])


def tray():
    # A shallow spruce tray's boards, for its rim and its underside.
    im = new(base='#5c4227', seed=3096, spread=2)
    for y in range(16):
        for x in range(16):
            if (x * 3 + y * 7) % 11 == 0:
                dot(im, x, y, '#4f3a22')
    return im


def tray_top():
    """The tray from above: a darker rim round three boards, and loose chips lying in it. 0.4.846: twelve pixels by ten, as large as the tray."""
    im = tray()
    im.alpha_composite(art("""
        rrrrrrrrrrrr
        r.lcc...l.lr
        r.ddd.lc...r
        rjjjjjddjjjr
        r.l......c.r
        r...lcc..d.r
        r.l.ddd....r
        rjjjjjjjjjjr
        r..l...lc..r
        rrrrrrrrrrrr""", {'r': '#4f3a22', '.': '#6b4d2e', 'l': '#735432', 'j': '#5c4227', 'c': '#b0a995', 'd': '#7d786a'}), (2, 3))
    return im


def grate():
    # A landing of iron grating: flat bars on a square mesh, the gaps open so the stair below shows through.
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for i in range(0, 16, 4):
        for j in range(16):
            dot(im, i, j, '#3a3a3c'); dot(im, j, i, '#3a3a3c'); dot(im, i + 1, j, '#2a2a2c')
    return im


def shelf():
    # A shelf of pale stone, its top worn flat and a grey grit along its edge.
    im = noisy(['#7d776c', '#746e63', '#868075', '#6c665b'], 3103, [4, 3, 2, 2])
    for x in range(16):
        dot(im, x, 0, '#9a9488'); dot(im, x, 1, '#8a8478')
    return im


def peg():
    # An iron survey pin driven into the rock, a level line scored through its head.
    im = noisy(['#5a5a5c', '#4e4e50', '#666668'], 3104)
    for x in range(16):
        dot(im, x, 7, '#e8e4d8'); dot(im, x, 8, '#b8b4a8')
    return im


def wood():
    # The ladder's spruce, rubbed pale on the rungs.
    im = noisy(['#7a5a36', '#6b4d2e', '#836240'], 3105)
    for x in range(16):
        dot(im, x, 0, '#9a7a52')
    return im


# ------------------------------------------------------------------------------------------------ 0.4.339, the field
def earth():
    # Field earth in the side of a cut: vanilla dirt's browns, a pebble or two.
    im = noisy(['#6e4f35', '#634631', '#7a593c', '#5a3f2b'], 3110, [4, 3, 2, 2]); rnd = random.Random(3111)
    for _ in range(4):
        dot(im, rnd.randrange(16), rnd.randrange(16), '#8a8478')
    return im


def soil(stage):
    # The loose soil at a gap's mouth, and what brushing it away shows: packed dirt with footprints in it, or cracked asphalt with the
    # edge of an old painted line, soil still in the cracks.
    rnd = random.Random(3112 + stage)
    if stage == 0:
        im = noisy(['#4a3424', '#53392a', '#3f2c1f', '#5c4230'], 3113, [4, 3, 3, 2])
        for _ in range(9):
            x, y = rnd.randrange(15), rnd.randrange(16)
            dot(im, x, y, '#b8a868'); dot(im, x + 1, y, '#9c8c50')
        return im
    if stage == 1:
        im = noisy(['#7a5c40', '#735538', '#806246', '#6c5034'], 3114, [4, 3, 2, 2])
        for ox, oy in ((3, 2), (9, 8)):
            for y in range(oy, oy + 6):
                for x in range(ox, ox + 3):
                    dot(im, x, y, '#4e3826')
            for y in range(oy + 1, oy + 6, 2):
                dot(im, ox + 1, y, '#3a2a1c')
        return im
    im = noisy(['#3a3a3c', '#333335', '#424244', '#2e2e30'], 3115, [4, 3, 2, 2])
    for y in range(16):
        dot(im, 2, y, '#b89a3a' if rnd.random() < .8 else '#5a5a50'); dot(im, 3, y, '#a88c34' if rnd.random() < .7 else '#4a4a48')
    x, y = 6, 0
    for _ in range(22):
        dot(im, x, y, '#1c1c1e'); x = max(4, min(15, x + rnd.choice((-1, 0, 1)))); y = min(15, y + rnd.choice((0, 1, 1)))
    for _ in range(6):
        dot(im, rnd.randrange(4, 16), rnd.randrange(16), '#5c4230')
    for x in range(12, 16):
        for y in range(12, 16):
            if x + y > 25:
                dot(im, x, y, '#53392a')
    return im


def flat_corn():
    # Corn pressed flat under her forearm: broken stalks lying one way, pale where they split, the dirt between them.
    im = noisy(['#4a3424', '#53392a'], 3116); rnd = random.Random(3117)
    for row in range(0, 16, 3):
        for x in range(16):
            y = (row + x // 3) % 16
            dot(im, x, y, rnd.choice(['#b8a868', '#a89858', '#8c8a48'])); dot(im, x, (y + 1) % 16, '#6c7a38')
    return im


def tin():
    # The surveyor's tin box: grey-green paint dented and chipped, a paper label gone soft with damp.
    im = noisy(['#5c6a58', '#566452', '#627060'], 3118)
    fill(im, 3, 4, 13, 11, '#ddd2b4'); frame(im, 3, 4, 13, 11, '#a89c7e')
    for y in (6, 8):
        line(im, 5, y, 11, y, '#6a6250')
    dot(im, 1, 2, '#8a6a4a'); dot(im, 14, 13, '#8a6a4a')
    return im


def drift():
    # 0.4.342, the dream: sand drifted in against a door from a dry yard, pale and fine, a few darker grains and a ripple or two.
    im = noisy(['#d8c494', '#cfba88', '#e0cc9c', '#c6b07c'], 3119, [4, 3, 2, 2]); rnd = random.Random(3120)
    for row in (4, 10):
        for x in range(16):
            dot(im, x, (row + x // 5) % 16, '#b89c68')
    for _ in range(7):
        dot(im, rnd.randrange(16), rnd.randrange(16), '#8a7450')
    return im


def textures():
    out = {f'block/sphinx_{k}.png': v for k, v in materials().items()}
    t = {'fur': fur(), 'claw': claw(), 'pad': pad(), 'iron': iron(), 'stop_plate': stop_plate(False), 'stop_plate_pulled': stop_plate(True), 'brass': brass(), 'pot': pot(), 'umbrella': umbrella(), 'flap': flap(), 'latch_0': latch(False), 'latch_1': latch(True),
         'grille': grille(), 'socket': socket(), 'tag': tag(), 'rail': rail(), 'chip': chip(), 'tray': tray(), 'tray_top': tray_top(), 'grate': grate(), 'ashlar': ashlar(3098),
         'shelf': shelf(), 'peg': peg(), 'wood': wood(), 'rock': noisy(ROCK, 3106, [4, 3, 2, 2]), 'skin': skin(), 'nail': nail(), 'plaster': plaster(3066), 'reach': reach(), 'skin_dark': skin_dark(),
         'earth': earth(), 'soil_0': soil(0), 'soil_1': soil(1), 'soil_2': soil(2), 'flat_corn': flat_corn(), 'tin': tin(), 'drift': drift()}
    for look in range(9):
        for i, q in enumerate(eye_tiles(look)):
            t[f'eye_{look}_{i}'] = q
    out.update({f'block/sphinx/{k}.png': v for k, v in t.items()})
    return out


def model(elements, textures, particle):
    return {'ambientocclusion': True, 'render_type': 'minecraft:cutout', 'textures': {**{k: P + v for k, v in textures.items()}, 'particle': P + particle}, 'elements': elements}


def fitting_models():
    m = {}
    m['stand_0'] = model([element([4, 0, 4], [12, 9, 12], {'all': 'p', 'up': 'i'}), element([6, 9, 5], [8, 15, 7], {'all': 'u'}), element([8, 9, 8], [10, 14, 10], {'all': 'u'}),
                          element([9.5, 9, 5.5], [10.5, 16, 6.5], {'all': 'i'})], {'p': 'pot', 'u': 'umbrella', 'i': 'iron'}, 'pot')
    m['flap_0'] = model([element([0, 0, 0], [16, 16, 16], {'all': 'w', 'south': 'w'}), element([3, 5, -0.5], [13, 11, 0], {'north': 'f'})],
                        {'w': 'plaster', 'f': 'flap'}, 'plaster')
    # Open, the plaster round a real hole, and the flap swung up above it.
    m['flap_1'] = model([element([0, 0, 0], [16, 4, 16], {'all': 'w'}), element([0, 12, 0], [16, 16, 16], {'all': 'w'}), element([0, 4, 0], [3, 12, 16], {'all': 'w'}),
                         element([13, 4, 0], [16, 12, 16], {'all': 'w'}), element([3, 11, -1.5], [13, 12, 0], {'all': 'f'}, uv={'north': [3, 5, 13, 6], 'south': [3, 5, 13, 6], 'east': [3, 5, 4.5, 6], 'west': [3, 5, 4.5, 6], 'up': [3, 0, 13, 1.5], 'down': [3, 1, 13, 2.5]})],
                        {'w': 'plaster', 'f': 'flap'}, 'plaster')
    for s in range(2):
        m[f'latch_{s}'] = model([element([0, 0, 15.5], [16, 16, 16], {'north': 'l'}, uv={'north': [0, 0, 16, 16]})], {'l': f'latch_{s}'}, 'iron')
    for s, depth in ((0, 15.6), (1, 10), (2, 15.6)):
        els = [element([5, 5, 15.5], [11, 11, 16], {'all': 'i', 'north': 's'})]
        if s != 2:
            els.append(element([6.5, 6.5, depth], [9.5, 9.5, 15.5], {'all': 'b'}))
        m[f'pin_{s}'] = model(els, {'i': 'iron', 's': 'stop_plate_pulled' if s == 2 else 'stop_plate', 'b': 'brass'}, 'iron')
    m['grille_0'] = model([element([1, 1, 15], [15, 15, 16], {'all': 'i', 'north': 'g'}, uv={'north': [0, 0, 16, 16]})], {'i': 'iron', 'g': 'grille'}, 'grille')
    # Her paw hooked over the frame, one toe to a block: the heel of it on top, a heavy toe over the edge, and one talon out of it curling
    # down into the wood. 0.4.447 (owner: "Sphinx talons still need three distinct nails, not the many several smaller ones."): three
    # of these always stand side by side under the three columns of her foreleg, and each had four toes with a claw apiece, a fringe of
    # twelve small claws. The talon is one nail in three pieces (root, body, tip), the claw's pale root on the top piece only.
    els = [element([0, 9, 9], [16, 16, 16], {'all': 'f', 'down': 'd'}),
           element([1, 4.5, 7.5], [15, 11, 13.5], {'all': 'f', 'down': 'd'}),
           # 0.4.846: each piece takes a patch as large as itself, the light edge running on from one to the next; the whole picture's width had been pressed onto each.
           element([4.5, 2.5, 5.8], [11.5, 7, 8.4], {'all': 'c'}, uv={'north': [0, 0, 7, 4.5], 'south': [7, 0, 14, 4.5], 'east': [3, 0, 5.6, 4.5], 'west': [3, 0, 5.6, 4.5], 'up': [0, 0, 7, 2.6], 'down': [3, 7, 10, 9.6]}),
           element([5.5, -.5, 5.6], [10.5, 3, 7.6], {'all': 'c'}, uv={'north': [1, 7, 6, 10.5], 'south': [7, 7, 12, 10.5], 'east': [3, 7, 5, 10.5], 'west': [3, 7, 5, 10.5], 'up': [3, 7, 8, 9], 'down': [3, 7, 8, 9]}),
           element([6.75, -3, 5.4], [9.25, 0, 6.8], {'all': 'c'}, uv={'north': [2.25, 12, 4.75, 15], 'south': [7, 12, 9.5, 15], 'east': [3, 12, 4.4, 15], 'west': [3, 12, 4.4, 15], 'up': [3, 12, 5.5, 13.4], 'down': [3, 12, 5.5, 13.4]})]
    m['fingers_0'] = model(els, {'f': 'fur', 'c': 'claw', 'd': 'pad'}, 'fur')
    # Her foreleg down the wall: a thick furred limb against the plaster, a darker ridge down its front.
    m['reach_0'] = model([element([1, 0, 9], [15, 16, 16], {'north': 'f', 'south': 'f', 'east': 'f', 'west': 'f', 'up': 'f', 'down': 'f'})], {'f': 'fur'}, 'fur')
    # 0.4.334: the survey socket, empty, with one pin set in it, and with two or more (a second pin beside the first).
    def survey_pin(x, y):
        return [element([x, y, 9.5], [x + 1, y + 1, 15.5], {'all': 'i'}),
                element([x - .5, y - .5, 9], [x + 1.5, y + 1.5, 9.5], {'all': 'i'}),
                element([x - .25, y - 3, 10], [x + 1.25, y - .5, 10.5], {'all': 't'}, uv={**{f: [4, 0, 5.5, 2.5] for f in ('north', 'south')}, **{f: [4, 0, 4.5, 2.5] for f in ('east', 'west')}, **{f: [4, 1, 5.5, 1.5] for f in ('up', 'down')}})]
    # The plate shows its picture one pixel to one, as the block's own shape is drawn: eight by ten of brass with its rim round every
    # edge. Until 0.4.656 the whole picture was squeezed onto its face, so the brass showed at half size in a clear margin and its
    # edges drew nothing.
    plate = element([4, 3, 15.5], [12, 13, 16], {'north': 's', 'south': 's', 'east': 's', 'west': 's', 'up': 's', 'down': 's'},
                    uv={'east': [4, 3, 4.5, 13], 'west': [11.5, 3, 12, 13], 'up': [4, 3, 12, 3.5], 'down': [4, 12.5, 12, 13]})
    m['survey_0'] = model([plate], {'s': 'socket', 'i': 'iron', 't': 'tag'}, 'socket')
    m['survey_1'] = model([plate] + survey_pin(7.5, 7.5), {'s': 'socket', 'i': 'iron', 't': 'tag'}, 'socket')
    m['survey_2'] = model([plate] + survey_pin(6, 7.5) + survey_pin(9, 8.5), {'s': 'socket', 'i': 'iron', 't': 'tag'}, 'socket')
    # 0.4.335, the stair: a stair mouth's iron gate, shut (balusters across the mouth), released (swung back along its post), bowed
    # (bent out toward the gallery under her hand).
    def gate(z0, sag):
        els = [element([0, 13 - sag, z0], [16, 15 - sag, z0 + 2], {'all': 'r'}), element([0, 1, z0], [16, 3, z0 + 2], {'all': 'r'})]
        for x in (1, 5, 9, 13):
            els.append(element([x, 3, z0 + .5], [x + 1.5, 13 - sag, z0 + 1.5], {'all': 'r'}))
        return els
    m['rail_0'] = model(gate(7, 0), {'r': 'rail'}, 'rail')
    m['rail_1'] = model([element([0, 13, 0], [2, 15, 16], {'all': 'r'}), element([0, 1, 0], [2, 3, 16], {'all': 'r'})]
                        + [element([.25, 3, z], [1.75, 13, z + 1.5], {'all': 'r'}) for z in (1, 5, 9, 13)],
                        {'r': 'rail'}, 'rail')
    m['rail_2'] = model(gate(11, 4), {'r': 'rail'}, 'rail')
    m['tray_0'] = model([element([6, 0, 6], [10, 9, 10], {'all': 'a'}), element([2, 9, 3], [14, 11, 13], {'all': 't', 'up': 'c'})],
                        {'a': 'ashlar', 't': 'tray', 'c': 'tray_top'}, 'tray')
    m['chip_0'] = model([element([6, 0, 6], [9.5, 1.5, 9], {'all': 'c'}), element([8, 0, 7.5], [10, 1, 10], {'all': 'c'})], {'c': 'chip'}, 'chip')
    m['grate_0'] = model([element([0, 13, 0], [16, 16, 16], {'all': 'g'}, uv={'up': [0, 0, 16, 16], 'down': [0, 0, 16, 16]})], {'g': 'grate'}, 'grate')
    # The landing's edge: the same grating with a low stone lip along its south side, for a chip to stop against.
    m['grate_1'] = model([element([0, 13, 0], [16, 16, 16], {'all': 'g'}, uv={'up': [0, 0, 16, 16], 'down': [0, 0, 16, 16]}), element([0, 16, 14], [16, 18, 16], {'all': 'a'})], {'g': 'grate', 'a': 'ashlar'}, 'grate')
    # Her foreleg laid up a stair: thick, furred, the line of the bone under it.
    m['limb_0'] = model([element([2, 0, 0], [14, 13, 16], {'all': 'f'})], {'f': 'fur'}, 'fur')
    # 0.4.336, the shelf: a stone shelf, settled (0) or lifted past its pin as she breathes (1); the iron survey pin in the far wall, its
    # top level with a settled shelf; the short ladder stowed upright at the near edge (0), lowered (1) or dropped toward a false shelf
    # (2); the ladder lying across the gap.
    m['shelf_0'] = model([element([0, 0, 0], [16, 16, 16], {'all': 's'})], {'s': 'shelf'}, 'shelf')
    m['shelf_1'] = model([element([0, 4, 0], [16, 20, 16], {'all': 's'})], {'s': 'shelf'}, 'shelf')
    m['peg_0'] = model([element([6, 0, 4], [10, 2, 16], {'all': 'p'}), element([5, -.5, 3], [11, 2.5, 4], {'all': 'p'})], {'p': 'peg'}, 'peg')
    def ladder_up(tilt):
        els = []
        for x in (2, 12):
            els.append(element([x, 0, 7 + tilt], [x + 2, 16, 9 + tilt], {'all': 'w'}))
        for y in (3, 8, 13):
            els.append(element([4, y, 7.5 + tilt], [12, y + 1.5, 8.5 + tilt], {'all': 'w'}))
        return els
    m['ladder_0'] = model(ladder_up(4), {'w': 'wood'}, 'wood')
    hook = [element([2, 13, 0], [4, 16, 16], {'all': 'w'}), element([12, 13, 0], [14, 16, 16], {'all': 'w'})] + [element([4, 13.5, z], [12, 15, z + 1.5], {'all': 'w'}) for z in (2, 7, 12)]
    # Lowered, all that is left at the edge is the hinge: the rails' ends lying on the rock, pinned to an iron staple.
    hinge = [element([2, 0, 10], [4, 2, 16], {'all': 'w'}), element([12, 0, 10], [14, 2, 16], {'all': 'w'}), element([1, 0, 14], [15, 1, 15], {'all': 'p'})]
    m['ladder_1'] = model(hinge, {'w': 'wood', 'p': 'peg'}, 'wood')
    m['ladder_2'] = model(hinge, {'w': 'wood', 'p': 'peg'}, 'wood')
    m['span_0'] = model(hook, {'w': 'wood'}, 'wood')
    # 0.4.339, the field: the loose soil at a gap's mouth, brushed to footprints (1) or to the old road (2); corn pressed flat; the
    # surveyor's tin box on its post at the turnout.
    for st in range(3):
        m[f'soil_{st}'] = model([element([0, 0, 0], [16, 16, 16], {'all': 'e', 'up': 's'})], {'e': 'earth', 's': f'soil_{st}'}, f'soil_{st}')
    m['flat_0'] = model([element([0, 0, 0], [16, 2, 16], {'all': 'f'})], {'f': 'flat_corn'}, 'flat_corn')
    m['box_0'] = model([element([7, 0, 7], [9, 10, 9], {'all': 'w'}), element([4, 10, 5], [12, 15, 11], {'all': 't'}), element([3.5, 15, 4.5], [12.5, 16, 11.5], {'all': 't'})],
                       {'w': 'wood', 't': 'tin'}, 'tin')
    # 0.4.342, the dream: sand drifted against the front door, heaped, shallower and a skin of it.
    for st, h in ((0, 6), (1, 3), (2, 1)):
        m[f'drift_{st}'] = model([element([0, 0, 0], [16, h, 16], {'all': 'd'})], {'d': 'drift'}, 'drift')
    for look in range(9):
        for i in range(8):
            # 0.4.336: her face turned sideways to see under the overhang: the eye upright, facing south, the picture's top upward.
            m[f'eye_side_{look}_{i}'] = model([element([0, 0, 15], [16, 16, 16], {'south': 'e', 'north': 'k', 'up': 'k', 'down': 'k', 'east': 'k', 'west': 'k'}, uv={'south': [0, 0, 16, 16]})], {'e': f'eye_{look}_{i}', 'k': 'skin_dark'}, f'eye_{look}_{i}')
    for look in range(9):
        for i in range(8):
            # 0.4.335: face up, looking up through the gap between two flights; flipped so the hall side (the gallery) is the
            # picture's top, as it is face down.
            m[f'eye_up_{look}_{i}'] = model([element([0, 15, 0], [16, 16, 16], {'up': 'e', 'down': 'k'}, uv={'up': [0, 16, 16, 0]})], {'e': f'eye_{look}_{i}', 'k': 'skin_dark'}, f'eye_{look}_{i}')
    for look in range(9):
        for i in range(8):
            # Face down: the eye is on the underside, read from the hall below.
            m[f'eye_{look}_{i}'] = model([element([0, 0, 0], [16, 1, 16], {'down': 'e', 'up': 'k'}, uv={'down': [0, 0, 16, 16]})], {'e': f'eye_{look}_{i}', 'k': 'skin_dark'}, f'eye_{look}_{i}')
    return m


KINDS = ['stand', 'flap', 'latch', 'pin', 'grille', 'fingers', 'reach', 'survey', 'rail', 'tray', 'chip', 'grate', 'limb', 'shelf', 'peg', 'ladder', 'span', 'soil', 'flat', 'box', 'drift']
STAGES = {'stand': 1, 'flap': 2, 'latch': 2, 'pin': 3, 'grille': 1, 'fingers': 1, 'reach': 1, 'survey': 3, 'rail': 3, 'tray': 1, 'chip': 1, 'grate': 2, 'limb': 1,
          'shelf': 2, 'peg': 1, 'ladder': 3, 'span': 1, 'soil': 3, 'flat': 1, 'box': 1, 'drift': 3}
FACING_Y = {'north': 0, 'east': 90, 'south': 180, 'west': 270}
MAX_STAGE = 3
NAMES = {'sphinx_fitting': 'Vestibule Fittings', 'sphinx_tile': 'Quarry Tiles', 'sphinx_marked': 'Marked Tile', 'sphinx_plaster': 'Limewash Plaster',
         'sphinx_ceiling': 'Spruce Ceiling', 'sphinx_seam': 'Cracked Plaster', 'sphinx_dark': 'Dark Plaster', 'sphinx_eye': 'Eye in the Dark', 'sphinx_face': 'Her Face in the Dark',
         'sphinx_ashlar': 'Dressed Stone', 'sphinx_flags': 'Worn Flagstones', 'sphinx_ashlar_seam': 'Cracked Masonry', 'sphinx_rock': 'Dark Rock', 'sphinx_rock_seam': 'Closed Rock'}


def files():
    out = {}
    for name in materials():
        out[f'models/block/sphinx_{name}.json'] = {'parent': 'minecraft:block/cube_all', 'textures': {'all': NS + f'block/sphinx_{name}'}}
        out[f'blockstates/sphinx_{name}.json'] = {'variants': {'': {'model': NS + f'block/sphinx_{name}'}}}
    for key, obj in fitting_models().items():
        out[f'models/block/sphinx/{key}.json'] = obj
    variants = {}
    for kind in KINDS:
        for facing, y in FACING_Y.items():
            for stage in range(MAX_STAGE):
                drawn = stage if stage < STAGES[kind] else 0
                v = {'model': NS + f'block/sphinx/{kind}_{drawn}'}
                if y:
                    v['y'] = y
                variants[f'facing={facing},kind={kind},stage={stage}'] = v
    out['blockstates/sphinx_fitting.json'] = {'variants': variants}
    faces = {0: '', 1: 'up_', 2: 'side_'}
    out['blockstates/sphinx_eye.json'] = {'variants': {f'face={face},look={look},tile={i}': {'model': NS + f'block/sphinx/eye_{prefix}{look}_{i}'}
                                                       for look in range(9) for i in range(8) for face, prefix in faces.items()}}
    # 0.4.337: her face over the first crossing's hall is drawn by its renderer; the block itself shows nothing.
    out['models/block/sphinx/face_anchor.json'] = {'textures': {'particle': P + 'skin_dark'}}
    out['blockstates/sphinx_face.json'] = {'multipart': [{'apply': {'model': NS + 'block/sphinx/face_anchor'}}]}
    return out


def main():
    check = argparse.ArgumentParser(); check.add_argument('--check', action='store_true'); check = check.parse_args().check
    images, data = textures(), files()
    looks.looks(images, data, 'sphinx_rock', 'block/sphinx_rock', 8, [(rock(1), 8), (rock(2), 8), (rock(3), 1), (rock(4), 1), (rock(5), 1)], looks.EVERY_WAY)
    looks.looks(images, data, 'sphinx_flags', 'block/sphinx_flags', 1, [(flags(look), 1) for look in range(1, len(FLAG_JOINTS))])
    models = fitting_models()
    for kind in KINDS:
        for stage in range(STAGES[kind]):
            assert f'{kind}_{stage}' in models, (kind, stage)
    for look in range(9):
        for i in range(8):
            assert f'eye_{look}_{i}' in models, (look, i)
    for key, obj in models.items():
        for tex in obj['textures'].values():
            assert f'block/sphinx/{tex.split("sphinx/")[1]}.png' in images, (key, tex)
    for rel, im in images.items():
        assert im.size == (16, 16), rel
        path = A / 'textures' / rel
        if check:
            with Image.open(path) as actual:
                assert actual.convert('RGBA').tobytes() == im.tobytes(), rel
        else:
            path.parent.mkdir(parents=True, exist_ok=True); im.save(path, optimize=True)
    # Her face and its eyes: pictures for the renderer, not block textures.
    face = sphinx_face_art.pictures()
    for rel, im in face.items():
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
    for key, name in {f'block.the_oldest_house.{k}': v for k, v in NAMES.items()}.items():
        if check:
            assert lang.get(key) == name, key
        else:
            lang[key] = name
    if not check:
        lang_path.write_text(flicker.dumps(lang, indent=2, ensure_ascii=False) + '\n')
    print(('Verified' if check else 'Drew') + f' the Sphinx\'s vestibule: {len(images)} textures, {len(face)} pictures of her face, {len(data)} models and states.')


if __name__ == '__main__':
    main()

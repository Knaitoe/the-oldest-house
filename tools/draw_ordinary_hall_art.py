"""The new ordinary halls (0.4.390, docs/LAUNDRY_CORRIDOR_0_4_390.md): materials, washing and fittings for the halls of
docs/HALLS_TRIALS_AND_TIME_DESIGN.md ("New hallway variations").

Draws, in native Minecraft pixels from fixed seeds:

- the laundry corridor (0.4.390): limewashed brick with the courses showing through, the same brick tarred at its foot, worn
  quarry tiles, a boarded ceiling; washing on the lines (a plain sheet, a striped ticking cover and a towel, the line and its
  pegs), a wicker basket of folded washing and a wooden stool.
- the long bedroom hall (0.4.391): sprigged wallpaper, a panelled dado, boards and a runner, a plaster ceiling, the door frames,
  and one bedroom door, drawn once: painted onto the wall eighteen times, and on the two doors that open.
- the atrium (0.4.391): panelled plaster, a chequered floor, the balcony's boards, a coffered ceiling, stone steps, a skylight
  lit from above, and a turned balustrade. 0.4.769: the same balustrade climbing a stair of half-block treads (the back stair's,
  HallwayVariants), over a whole tread, on a half tread, and at the foot with its newel.
- the cistern walk (0.4.391): wet dressed stone, the walk's flags, silted stone under the water, the columns' drums and a brick
  vault.
- the library stacks (0.4.391): dark panelling, worn boards, a ceiling between beams, shelves packed with books in two fillings,
  and a reading table. 0.4.824: one shelf with the gap a book left, its dark going back.
- 0.4.824 (House hands, content lines 53 and 54): a pair of work overalls on the laundry's fifth line, hung by the straps, the bib
  to the far side: twill faded unevenly and darker where it is still wet, brass buckles and buttons, the bib pocket, the pockets
  at the hips and on the seat, the straps crossing on the back, turned-up cuffs.

The washing is modelled at every stage of its swing (HallSheetBlock): pushed, swung back and settling, the cloth turning about
the line so the two halves of a sheet stay one sheet.

Writes the models and block states, and the blocks' names. --check verifies everything written.
"""
from pathlib import Path
import argparse
import json
import draw_hall_art
import flicker
import looks
import math
import random
from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
A = ROOT / 'src/main/resources/assets/the_oldest_house'
NS = 'the_oldest_house:'
P = NS + 'block/ordinary_hall/'

LIME = '#c9c3b2'
LIME_SHADOW = '#aea795'
BRICK = '#7b4a3a'
MORTAR = '#8e877a'
TAR = '#25211e'
QUARRY = '#7c4a38'
QUARRY_JOINT = '#4a3127'
BOARD = '#b8ad94'
BOARD_SEAM = '#7f765f'
LINEN = '#dcd6c6'
LINEN_FOLD = '#bdb6a3'
TICKING = '#d6d0bf'
STRIPE = '#4b5866'
TERRY = '#c7b497'
BAND = '#7a5a46'
ROPE = '#9d8a66'
ROPE_DARK = '#6f5f45'
PEG = '#a07e55'
WICKER = '#9a7a4c'
WICKER_DARK = '#6a5232'
SPRIG_GROUND = '#b8b49a'
SPRIG = '#6d7a5c'
SPRIG_BLOOM = '#9a6a64'
DADO = '#8c8a78'
FLOOR = '#7a5c40'
RUNNER = '#6b3a34'
RUNNER_BORDER = '#c2a66a'
PAINT = '#c9c4b2'
DOOR = '#8f7b5c'
DOOR_SHADE = '#6d5c43'
BRASS = '#b8953f'
STUCCO = '#c2b49a'
MARBLE_A = '#d8d2c2'
MARBLE_B = '#3b3a38'
STEP = '#9c968a'
SKY = '#e8e2c8'
LEAD = '#4a4a46'
BALUSTER = '#d7d0bd'
RAIL = '#4c3828'
ASHLAR = '#5b5f58'
WET = '#3d423d'
FLAG = '#6c6a60'
SILT = '#4a5240'
DRUM = '#77746a'
VAULT_BRICK = '#5b4d44'
PANEL = '#3b2c22'
OLD_BOARD = '#5e4632'
BEAM = '#3a2a1e'
SPINES = ['#6b2f2a', '#2f4a3a', '#3a3f5c', '#7a6a3c', '#4a3328', '#5c2f45', '#2c3b3f', '#8a7a5a']
DENIM = '#566a88'
DENIM_BACK = '#71839f'
THREAD = '#cf9440'
GAP_DARK = '#0b0807'


def rgb(c):
    c = c.lstrip('#')
    return tuple(int(c[i:i + 2], 16) for i in (0, 2, 4))


def shade(c, k, a=255):
    r, g, b = rgb(c) if isinstance(c, str) else c[:3]
    return (max(0, min(255, r + k)), max(0, min(255, g + k)), max(0, min(255, b + k)), a)


def mix(c, d, t):
    a, b = rgb(c) if isinstance(c, str) else c[:3], rgb(d) if isinstance(d, str) else d[:3]
    return tuple(int(round(a[i] + (b[i] - a[i]) * t)) for i in range(3)) + (255,)


def marked(im, at, rows, tones):
    """0.4.840: a mark laid over a copy of a tile, drawn pixel by pixel: each letter in `rows` stands for a tone (a color or a number that only darkens
    or lightens) and how much of it."""
    im = im.copy()
    for v, row in enumerate(rows):
        for u, c in enumerate(row):
            if c in tones:
                looks.tint(im, at[0] + u, at[1] + v, *tones[c])
    return im


def brick_courses(x, y):
    """Whether a pixel is mortar in a running bond of bricks four pixels high and eight long."""
    course = y // 4
    return y % 4 == 3 or (x + (4 if course % 2 else 0)) % 8 == 7


# How far down the tar begins at the foot of a wall, column by column. 0.4.840: one edge had stood in every block, a tooth at every other pixel; it was laid on
# with a broad brush, and no two blocks beside each other need have the same edge. Each begins and ends at the same height, so that any two of them meet.
TAR_EDGE = ((5, 5, 5, 5, 6, 6, 6, 6, 6, 5, 5, 5, 5, 5, 5, 5), (5, 5, 5, 5, 5, 5, 5, 5, 5, 4, 4, 4, 4, 5, 5, 5), (5, 5, 6, 6, 6, 5, 5, 5, 5, 5, 5, 4, 4, 4, 5, 5),
            (5, 4, 4, 4, 4, 4, 4, 5, 5, 5, 5, 5, 6, 6, 5, 5))


def limewash(seed, tarred, look=0):
    """Brick under limewash: the courses show through as faint shadow, and in further looks the wash has flaked to the brick in a place or two.
    Tarred: the same wall at its foot, painted black against the wet, the tar's top edge ragged and the wash above it stained."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            k = rnd.randint(-3, 3)
            c = shade(LIME_SHADOW, k) if brick_courses(x, y) else shade(LIME, k)
            im.putpixel((x, y), c)
    # The wash has come off part of a brick, raggedly, and lies thin round the place.
    for x0, y0, rows in ((), ((9, 4, ('.xx..', 'xxxxx', '..xx.')),), ((3, 8, ('.xxxx.', 'xxxxxx', 'xx.xx.')), (10, 12, ('.xx', '..x', '...'))), ((2, 0, ('..xx', '.xxx', '....')),))[0 if tarred else look]:
        for v, row in enumerate(rows):
            for u, c in enumerate(row):
                if c == 'x' and not brick_courses(x0 + u, y0 + v):
                    looks.tint(im, x0 + u, y0 + v, '#8a5344', (.62, .8, .7)[(u + v + look) % 3])
    if tarred:
        edge = TAR_EDGE[look]
        for x in range(16):
            for y in range(edge[x], 16):
                k = rnd.randint(-3, 3) + (6 if y == edge[x] else 0)
                im.putpixel((x, y), shade(TAR, k))
            for y in range(max(0, edge[x] - 2), edge[x]):
                im.putpixel((x, y), mix(im.getpixel((x, y)), TAR, .25))
    return im


def quarry(seed, look=0):
    """Quarry tiles, four to a block, each fired its own tone, the joints dark and the middles rubbed smooth and paler. 0.4.840: four pale chips had lain
    in every block, two of them in the joints; in further looks one tile has cracked or lost a corner."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    tones = [rnd.randint(-9, 9) for _ in range(4)]
    for y in range(16):
        for x in range(16):
            tile = (y // 8) * 2 + x // 8
            centre = 3 if 2 <= x % 8 <= 5 and 2 <= y % 8 <= 5 else 0
            im.putpixel((x, y), shade(QUARRY, tones[tile] + rnd.randint(-3, 3) + centre))
    for i in range(16):
        for j in (0, 8):
            im.putpixel((i, j), shade(QUARRY_JOINT, rnd.randint(-2, 2)))
            im.putpixel((j, i), shade(QUARRY_JOINT, rnd.randint(-2, 2)))
    at, rows = {1: ((9, 9), ('....f..', '....m..', '...m...', '...m...', '..m....', '...m...', '...f...')), 2: ((9, 5), ('l......', 'jl.....', 'jjl....')),
                3: ((2, 1), ('f....', 'm....', '.mm..', '...m.', '...m.', '..f..'))}.get(look, ((0, 0), ()))
    return marked(im, at, rows, {'m': (-22, 1), 'f': (-22, .5), 'j': (QUARRY_JOINT, 1), 'l': (14, 1)})


def ceiling_boards(seed):
    """Tongue-and-groove boards painted pale and gone yellow, four to a block, the grooves dark."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    tones = [rnd.randint(-4, 4) for _ in range(4)]
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), shade(BOARD, tones[y // 4] + rnd.randint(-2, 2)))
    for x in range(16):
        for y in (3, 7, 11, 15):
            im.putpixel((x, y), shade(BOARD_SEAM, rnd.randint(-2, 2)))
    return im


def weave(rnd, base, x, y):
    """A plain weave: alternate threads a touch lighter, so the cloth reads as cloth up close."""
    return shade(base, (2 if (x + y) % 2 else -1) + rnd.randint(-2, 2))


def linen(seed, upper):
    """A plain sheet. Upper: the top folded over the line, a crease below the fold and the shadows of the pegs. Lower: the rest
    of it, a soft crease down it and the hem stitched across."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), weave(rnd, LINEN, x, y))
    if upper:
        for x in range(16):
            im.putpixel((x, 2), shade(LINEN_FOLD, rnd.randint(-2, 2)))
            im.putpixel((x, 3), shade(LINEN, -6))
        for px in (3, 11):
            for y in range(1, 3):
                im.putpixel((px, y), shade(LINEN_FOLD, -8))
    for y in range(16):
        x = 9 + (1 if y % 7 > 3 else 0)
        im.putpixel((x, y), mix(im.getpixel((x, y)), LINEN_FOLD, .6))
    if not upper:
        for x in range(16):
            im.putpixel((x, 8), shade(LINEN_FOLD, rnd.randint(-2, 1)))
            im.putpixel((x, 9), shade(LINEN, -10))
    return im


def ticking(seed, upper):
    """A striped ticking cover: narrow dark stripes in pairs on a pale ground, the top over the line or the hem at the foot."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            stripe = x % 8 in (1, 3)
            im.putpixel((x, y), shade(STRIPE, rnd.randint(-3, 3)) if stripe else weave(rnd, TICKING, x, y))
    if upper:
        for x in range(16):
            im.putpixel((x, 2), mix(im.getpixel((x, 2)), LINEN_FOLD, .7))
    else:
        for x in range(16):
            im.putpixel((x, 9), mix(im.getpixel((x, 9)), STRIPE, .5))
    return im


def towel(seed):
    """A towel: looped cotton, flecked, a woven band near its foot and the fringe below it."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), shade(TERRY, rnd.randint(-6, 4)))
    for x in range(16):
        im.putpixel((x, 8), shade(BAND, rnd.randint(-3, 3)))
        im.putpixel((x, 9), shade(BAND, rnd.randint(-3, 3) - 6))
        if x % 2 == 0:
            im.putpixel((x, 11), shade(TERRY, -14))
    for x in range(16):
        im.putpixel((x, 2), shade(TERRY, -10))
    return im


def line(seed):
    """The line, a twisted cord (top rows), and the wood of the pegs (below)."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16), shade(PEG, 0))
    for x in range(16):
        im.putpixel((x, 0), shade(ROPE, 4) if x % 3 else shade(ROPE_DARK, 0))
        im.putpixel((x, 1), shade(ROPE_DARK, 0) if x % 3 == 1 else shade(ROPE, -4))
    for y in range(2, 16):
        for x in range(16):
            im.putpixel((x, y), shade(PEG, rnd.randint(-4, 4) + (6 if x % 4 == 1 else 0)))
    for x in range(16):
        im.putpixel((x, 8), shade(PEG, -20))
    return im


def wicker(seed):
    """Wicker: stakes upright every four pixels, the weavers passed in and out of them, the rim bound at the top."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            over = ((x // 2) + (y // 2)) % 2 == 0
            c = shade(WICKER, rnd.randint(-4, 4) + (8 if over else -4))
            if x % 4 == 0:
                c = shade(WICKER_DARK, rnd.randint(-3, 3))
            im.putpixel((x, y), c)
    for x in range(16):
        for y in (0, 1):
            im.putpixel((x, y), shade(WICKER, 10 - y * 8 + rnd.randint(-2, 2)))
    return im


def folded(seed):
    """Folded washing seen from above: sheets laid square, the folds' edges in shadow."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), weave(rnd, LINEN, x, y))
    for i in range(16):
        im.putpixel((i, 5), shade(LINEN_FOLD, -4))
        im.putpixel((i, 11), shade(LINEN_FOLD, -4))
        im.putpixel((7, i), shade(LINEN_FOLD, 0))
    for y in range(5, 11):
        for x in range(8, 16):
            if (x + y) % 4 == 0:
                im.putpixel((x, y), shade(STRIPE, 20))
    return im


def twill(rnd, x, y, k=0, base=DENIM):
    """Denim: a right-hand twill, its diagonal ribs a touch lighter, faded unevenly; k darkens or lightens it."""
    rib = 5 if (x + y) % 4 == 0 else (-3 if (x + y) % 4 == 2 else 0)
    return shade(base, k + rib + rnd.randint(-3, 3))


def damp(row, upper):
    """How much darker the overalls are where they are still wet: dry at the line, wettest at the cuffs, where the water runs to."""
    t = (row + (0 if upper else 16)) / 31
    return -int(round(t * t * 16))


def stitch(im, pts, k=.38):
    """Topstitching: the thread drawn into the cloth under it, not over it, so it reads as a seam and not as a spot."""
    for x, y in pts:
        im.putpixel((x, y), mix(im.getpixel((x, y)), THREAD, k))


def patch(im, rnd, x0, x1, y0, y1, upper, wet=0):
    """A patch pocket: a lighter square of the same cloth, its hem folded over at the top, a shadow under its foot, and its
    sides stitched down."""
    for y in range(y0, y1):
        for x in range(x0, x1):
            im.putpixel((x, y), twill(rnd, x, y, 7 + damp(y, upper) + (wet if y >= (y0 + y1) // 2 else wet // 3)))
    for x in range(x0, x1):
        im.putpixel((x, y0), shade(im.getpixel((x, y0)), 9))
        if y1 < 16:
            im.putpixel((x, y1), shade(im.getpixel((x, y1)), -9))
    stitch(im, [(x0, y) for y in range(y0 + 1, y1)] + [(x1 - 1, y) for y in range(y0 + 1, y1)] + [(x, y1 - 1) for x in range(x0 + 1, x1 - 1)])


def overalls_bib(seed):
    """The overalls' top, seen from the front (the bib's side): the straps down from the line to brass buckles, the bib with its
    patch pocket (a pencil slot stitched into it), the seam where the bib meets the waist, and the brass buttons at the waist's
    sides. Drawn as seen, from the north."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), twill(rnd, x, y, damp(y, True)))
    for cols in ((4, 5), (10, 11)):
        for y in range(1, 4):
            for x in cols:
                im.putpixel((x, y), twill(rnd, x, y, -10 + damp(y, True) - (5 if x == cols[0] else 0)))
        im.putpixel((cols[0], 4), shade(BRASS, 10)); im.putpixel((cols[1], 4), shade(BRASS, -8))
        im.putpixel((cols[0], 5), shade(BRASS, -26)); im.putpixel((cols[1], 5), shade(BRASS, -2))
    for x in range(6, 10):
        im.putpixel((x, 5), twill(rnd, x, 5, -9))
    patch(im, rnd, 6, 10, 7, 11, True)
    stitch(im, [(8, y) for y in range(8, 11)], .3)
    for x in range(2, 14):
        im.putpixel((x, 13), twill(rnd, x, 13, -13 + damp(13, True)))
    for x in (2, 13):
        im.putpixel((x, 14), shade(BRASS, -4)); im.putpixel((x, 15), shade(BRASS, -30))
    stitch(im, [(9, 14), (9, 15)])
    return im


def overalls_back(seed):
    """The overalls' top, seen from the back: the inside of the bib, the twill's paler side, between the straps crossing over it
    on their way up to the pegs, a darker patch where they cross, and the hem of the low back with the straps' ends sewn into it.
    Drawn as seen, from the south."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            inside = 4 <= x <= 11 and 5 <= y <= 12
            im.putpixel((x, y), twill(rnd, -x, y, damp(y, True) // 2, DENIM_BACK) if inside else twill(rnd, x, y, damp(y, True)))
    def strap(x, y):
        for dx in (0, 1):
            if 0 <= x + dx < 16:
                im.putpixel((x + dx, y), twill(rnd, x + dx, y, -12 - dx * 4 + damp(y, True)))
    for y in range(1, 5):
        strap(4, y); strap(10, y)
    for i, y in enumerate(range(5, 13)):
        step = round(i * 6 / 7)
        strap(4 + step, y); strap(10 - step, y)
    for x in (7, 8):
        for y in (8, 9):
            im.putpixel((x, y), twill(rnd, x, y, -20))
    for x in range(2, 14):
        im.putpixel((x, 13), twill(rnd, x, 13, 6 + damp(13, True)))
    stitch(im, [(x, 14) for x in range(3, 13, 2)], .3)
    for x in (4, 5, 10, 11):
        im.putpixel((x, 13), twill(rnd, x, 13, -14 + damp(13, True)))
    return im


def overalls_front(seed):
    """The overalls' legs and hips, seen from the front: the fly stitched in a curve, the hip pockets' slanting mouths, a rule
    pocket on one leg, the knees worn pale, a crease down each leg, and the cuffs turned up, all of it darker as it goes down,
    where it is wettest. Drawn as seen, from the north."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), twill(rnd, x, y, damp(y, False)))
    for y in range(0, 4):
        im.putpixel((8, y), shade(im.getpixel((8, y)), -8))
    stitch(im, [(9, 0), (9, 1), (9, 2), (9, 3), (8, 4)])
    for pts in (((3, 0), (4, 1), (5, 2)), ((12, 0), (11, 1), (10, 2))):
        for x, y in pts:
            im.putpixel((x, y), twill(rnd, x, y, -24 + damp(y, False)))
    for x in (4, 11):
        for y in range(6, 12):
            im.putpixel((x, y), shade(im.getpixel((x, y)), 5))
    for x in (3, 4, 5, 10, 11, 12):
        for y in (9, 10):
            im.putpixel((x, y), shade(im.getpixel((x, y)), 9 if x in (4, 11) else 6))
    for y in range(6, 9):
        for x in (12, 13):
            im.putpixel((x, y), twill(rnd, x, y, 6 + damp(y, False)))
    im.putpixel((12, 6), shade(im.getpixel((12, 6)), 8)); im.putpixel((13, 6), shade(im.getpixel((13, 6)), 8))
    im.putpixel((12, 9), shade(im.getpixel((12, 9)), -8)); im.putpixel((13, 9), shade(im.getpixel((13, 9)), -8))
    for x in list(range(2, 7)) + list(range(9, 14)):
        im.putpixel((x, 12), twill(rnd, x, 12, 12 + damp(12, False)))
        for y in (13, 14):
            im.putpixel((x, y), twill(rnd, x, y, damp(y, False) + (2 if y == 13 else -6), DENIM_BACK))
    return im


def overalls_seat(seed):
    """The overalls' legs and seat, seen from the back: the seam down the middle, two patch pockets on the seat, one of them
    darker with the wet still in it, creases behind the knees, the cuffs turned up. Drawn as seen, from the south."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), twill(rnd, x, y, damp(y, False)))
    for y in range(0, 6):
        im.putpixel((7, y), twill(rnd, 7, y, -12 + damp(y, False)))
    stitch(im, [(8, y) for y in range(0, 6, 2)], .3)
    patch(im, rnd, 3, 7, 1, 5, False, -12)
    patch(im, rnd, 9, 13, 1, 5, False)
    for x, y in ((3, 9), (4, 10), (11, 9), (12, 10), (5, 9), (10, 10)):
        im.putpixel((x, y), shade(im.getpixel((x, y)), -9))
    for x in list(range(2, 7)) + list(range(9, 14)):
        im.putpixel((x, 12), twill(rnd, x, 12, 12 + damp(12, False)))
        for y in (13, 14):
            im.putpixel((x, y), twill(rnd, x, y, damp(y, False) + (2 if y == 13 else -6), DENIM_BACK))
    return im


MATERIALS = [
    ('laundry_wall', 'Limewashed Brick'),
    ('laundry_wall_low', 'Tarred Brick'),
    ('laundry_floor', 'Quarry Tiles'),
    ('laundry_ceiling', 'Boarded Ceiling'),
    ('bedroom_wall', 'Sprigged Wallpaper'),
    ('bedroom_dado', 'Paneled Dado'),
    ('bedroom_floor', 'Hall Boards'),
    ('bedroom_runner', 'Hall Runner'),
    ('bedroom_ceiling', 'Hall Ceiling'),
    ('bedroom_trim', 'Door Frame'),
    ('atrium_wall', 'Paneled Plaster'),
    ('atrium_floor', 'Checkered Marble'),
    ('atrium_deck', 'Balcony Boards'),
    ('atrium_ceiling', 'Coffered Ceiling'),
    ('atrium_step', 'Stone Step'),
    ('atrium_skylight', 'Skylight'),
    ('cistern_wall', 'Wet Ashlar'),
    ('cistern_floor', 'Causeway Flags'),
    ('cistern_under', 'Silted Stone'),
    ('cistern_pillar', 'Column Drum'),
    ('cistern_vault', 'Vault Brick'),
    ('stacks_wall', 'Dark Paneling'),
    ('stacks_floor', 'Worn Boards'),
    ('stacks_ceiling', 'Beamed Ceiling'),
    ('daylight', 'Daylight'),
    ('stair_worn', 'Worn Tread'),
]


def sprig_paper(seed):
    """Wallpaper: a pale ground with a faint stripe, a small sprig of leaves and a bud repeated in a half-drop, two to a block. 0.4.840: the stem had ended at
    its lower leaf, and the whole wall was covered with the letter L; the stem goes on now, bare between its leaves, and every other sprig faces the other way."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), shade(SPRIG_GROUND, rnd.randint(-2, 2) - (3 if x % 8 == 0 else 0)))
    for ox, oy, side in ((4, 2, 1), (12, 10, -1)):
        for dx, dy in ((0, 0), (0, 1), (-1, 1), (0, 2), (1, 3), (0, 3), (0, 4)):
            im.putpixel(((ox + side * dx) % 16, (oy + dy) % 16), shade(SPRIG, rnd.randint(-3, 3)))
        im.putpixel((ox % 16, (oy - 1) % 16), shade(SPRIG_BLOOM, 0))
    return im


def dado(seed):
    """A panelled dado painted over: a rail along the top, a sunk panel with its moulding, the skirting at the foot."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), shade(DADO, rnd.randint(-2, 2)))
    for x in range(16):
        im.putpixel((x, 0), shade(DADO, 18)); im.putpixel((x, 1), shade(DADO, -12))
        im.putpixel((x, 14), shade(DADO, -10)); im.putpixel((x, 15), shade(DADO, -18))
    for x in range(2, 14):
        im.putpixel((x, 3), shade(DADO, -10)); im.putpixel((x, 12), shade(DADO, 10))
    for y in range(3, 13):
        im.putpixel((2, y), shade(DADO, -10)); im.putpixel((13, y), shade(DADO, 10))
    return im


def floorboards(seed, base, seams, ends=()):
    """Boards four to a block running the length of the hall, each its own tone, their joints dark. 0.4.840: two nails had stood at the same spot in every
    block and made rows; in further looks a board ends (`ends`: which board, and where) and the next begins, a nail either side of the joint."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    tones = [rnd.randint(-6, 6) // 2 for _ in range(4)]
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), shade(base, tones[x // 4] + rnd.randint(-3, 3)))
    for y in range(16):
        for x in (0, 4, 8, 12):
            im.putpixel((x, y), shade(base, -seams))
    for board, y in ends:
        for x in range(4 * board + 1, 4 * board + 4):
            im.putpixel((x, y), shade(base, -seams))
        for nail in (y - 2, y + 2):
            looks.tint(im, 4 * board + 2, nail, -seams, .6)
    return im


def runner(seed):
    """A runner down the middle of the boards: a border either side, a small repeating figure down the field."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            k = rnd.randint(-3, 3)
            if x in (0, 15):
                c = shade(RUNNER, -16 + k)
            elif x in (1, 2, 13, 14):
                c = shade(RUNNER_BORDER, k - (8 if (x + y) % 4 == 0 else 0))
            else:
                c = shade(RUNNER, k)
                if (abs(x - 7.5) + abs((y % 8) - 3.5)) in (3.0, 4.0):
                    c = shade(RUNNER_BORDER, k - 10)
            im.putpixel((x, y), c)
    return im


def plaster_ceiling(seed, base, grain=3):
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), shade(base, rnd.randint(-grain, grain)))
    return im


def trim(seed, look=0):
    """A door frame painted over many times: the grain gone, the edges rounded. 0.4.840: three chips at its edge had stood in every block, one above the
    other; in further looks the paint is knocked off the bead in one place."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            k = rnd.randint(-2, 2) + (6 if x in (3, 12) else -4 if x in (4, 11) else 0)
            im.putpixel((x, y), shade(PAINT, k))
    at, rows = {1: ((11, 4), ('.f', 'wf', 'ww', '.w', '.f')), 2: ((2, 8), ('.w', 'ww', 'wf')), 3: ((6, 5), ('f..', 'ww.', '.wf'))}.get(look, ((0, 0), ()))
    return marked(im, at, rows, {'w': (shade(DOOR, -10), .8), 'f': (shade(DOOR, -10), .35)})


def casing(seed, piece):
    """0.4.841: the painted boards round a door, three pixels wide: a quirk against the wall, the flat of the board, and its edge in shade toward the door. In the
    jambs' picture the board at the left stands right of a door, and the one at the right stands left of it. The head lies along the foot of its own picture, with
    the two corners at the top of it, where the lines of jamb and head turn into each other. The lining is what shows in the opening, a bead near either edge."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            across = x if x < 3 else 15 - x if x > 12 else 1
            if piece == 'jamb':
                k = (-9, 15, -46)[across]
            elif piece == 'head':
                k = (-9, 15, -46)[15 - y] if y > 12 else (-9, 15, -46)[max(2 - y, across)] if y < 3 and (x < 3 or x > 12) else 15
            else:
                k = -20 if x in (2, 13) else 1 if x in (3, 12) else -6
            im.putpixel((x, y), shade(PAINT, k + rnd.randint(-2, 2)))
    return im


def stair_worn():
    """0.4.841: the hall's own boards (tools/draw_hall_art.py), gone pale in the middle of a tread, where feet come down on it. It fades out before either end of
    the boards: the floor's worn strip runs on from block to block, and laid across a stair it had left a pale oblong on every step."""
    im = draw_hall_art.floor(2195)
    for y in range(16):
        for x in range(16):
            t = max(0, 1 - ((x - 7.5) / 8) ** 2) * max(0, 1 - ((y - 7.5) / 7.5) ** 2)
            im.putpixel((x, y), mix(im.getpixel((x, y)), '#a39377', .5 * t))
    return im


def daylight(seed):
    """0.4.841: the day behind frosted glass. There is nothing to be made out in it, only pale light, a little warmer here and a little cooler there."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    warm = [[rnd.uniform(-1, 1) for _ in range(2)] for _ in range(2)]
    for y in range(16):
        for x in range(16):
            u, v = (1 - math.cos(math.pi * x / 8)) / 2, (1 - math.cos(math.pi * y / 8)) / 2
            t = (warm[0][0] * (1 - u) + warm[0][1] * u) * (1 - v) + (warm[1][0] * (1 - u) + warm[1][1] * u) * v
            im.putpixel((x, y), (round(244 + t), 242, round(233 - 2 * t), 255))
    return im


def bedroom_door(seed, upper):
    """A four-panel bedroom door, painted the wood's own colour long ago: two tall panels in the upper half and two short ones
    below, the rails and stiles between, and a brass knob on the lower half. The same picture is painted on the wall and hung on
    the two doors that open."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), shade(DOOR, rnd.randint(-3, 3)))
    panels = ((3, 2, 7, 15), (9, 2, 13, 15)) if upper else ((3, 3, 7, 11), (9, 3, 13, 11))
    for x0, y0, x1, y1 in panels:
        for x in range(x0, x1 + 1):
            for y in range(y0, y1 + 1):
                im.putpixel((x, y), shade(DOOR, rnd.randint(-2, 2) - 9))
        for x in range(x0, x1 + 1):
            im.putpixel((x, y0), shade(DOOR_SHADE, -4)); im.putpixel((x, y1), shade(DOOR, 16))
        for y in range(y0, y1 + 1):
            im.putpixel((x0, y), shade(DOOR_SHADE, -4)); im.putpixel((x1, y), shade(DOOR, 16))
    for y in range(16):
        im.putpixel((0, y), shade(DOOR_SHADE, -6)); im.putpixel((15, y), shade(DOOR_SHADE, -6))
    if not upper:
        im.putpixel((13, 13), shade(BRASS, 10)); im.putpixel((14, 13), shade(BRASS, -10)); im.putpixel((13, 14), shade(BRASS, -20))
        for x in range(16):
            im.putpixel((x, 15), shade(DOOR_SHADE, -10))
    else:
        for x in range(16):
            im.putpixel((x, 0), shade(DOOR_SHADE, -10))
    return im


def stucco_panel(seed):
    """Plaster in panels: a raised moulding round a sunk field, washed a warm stone colour."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), shade(STUCCO, rnd.randint(-2, 2)))
    for i in range(2, 14):
        im.putpixel((i, 2), shade(STUCCO, 10)); im.putpixel((i, 13), shade(STUCCO, -10))
        im.putpixel((2, i), shade(STUCCO, 10)); im.putpixel((13, i), shade(STUCCO, -10))
    return im


def chequer(seed, look=0):
    """Marble squares, two to a block each way, pale and dark. 0.4.840: the same dotted vein had run through every second pale square; it is in further
    looks now, each with a vein of its own, two in a pale square and one in a dark."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            pale = (x // 8 + y // 8) % 2 == 0
            im.putpixel((x, y), shade(MARBLE_A if pale else MARBLE_B, rnd.randint(-3, 3)))
    at, rows = {1: ((0, 0), ('f.......', '.m......', '.mm.....', '...mm...', '....fmm.', '...f...m', '..f....f')),
                2: ((8, 9), ('......ff', '....mm..', '...m....', '..mm....', '.m..f...', 'f....f..')),
                3: ((8, 0), ('..f.....', '..m.....', '...m....', '...mm...', '..f..m..', '.....m..', '......f.'))}.get(look, ((0, 0), ()))
    return marked(im, at, rows, {'m': (12 if look == 3 else -15, 1), 'f': (12 if look == 3 else -15, .5)})


def coffers(seed):
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            edge = x in (0, 15) or y in (0, 15)
            sunk = 3 <= x <= 12 and 3 <= y <= 12
            k = rnd.randint(-2, 2) + (8 if edge else -10 if sunk else 0)
            im.putpixel((x, y), shade(STUCCO, k))
    return im


def stone_step(seed):
    """A stone step: worn smooth where feet land, its nosing a pale line along the front."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), shade(STEP, rnd.randint(-4, 4) + (4 if 4 <= x <= 11 else 0)))
    for x in range(16):
        im.putpixel((x, 0), shade(STEP, 14)); im.putpixel((x, 1), shade(STEP, 6))
    return im


def skylight(seed):
    """Frosted panes in leading, the light coming through from above."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            lead = x % 8 == 0 or y % 8 == 0
            im.putpixel((x, y), shade(LEAD, rnd.randint(-2, 2)) if lead else shade(SKY, rnd.randint(-6, 4)))
    return im


def balustrade_tex(seed):
    """The balustrade: the rail's polished wood in the top rows, the painted balusters below."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), shade(RAIL, rnd.randint(-3, 3) + (8 if y == 1 else 0)) if y < 4 else shade(BALUSTER, rnd.randint(-3, 3) - (10 if x % 4 == 3 else 0)))
    return im


# Where water runs down the cistern's wall: from which pixel, and how far. It comes out at a joint, broad, and thins out on its way down.
RUNS = (((0, 0), ()),
        ((2, 0), ('.fff.', 'fwwwf', '.wwwf', '.wwf.', '.www.', '.fww.', '..ww.', '..ww.', '..wwf', '..ww.', '..fw.', '...w.', '...w.', '...f.')),
        ((9, 7), ('wwwww', 'fwwwf', '.wwwf', '.wwf.', '.fww.', '..w..', '..w..', '..f..')),
        ((11, 1), ('.f..', '.w..', '.w..', 'fw..', '.w..', '.wf.', '.ww.', '..w.', '..w.', '..wf', '..w.', '..w.', '..f.')),
        ((5, 0), ('.ffff.', 'fwwwwf', '.wwwwf', '..wwfw', '..wf.f', '..w...', '..f...')))


def ashlar(seed, base, run=0):
    """Dressed stone in long courses, the joints dark. 0.4.840: the water that comes out at the joints had run down every block of the wall the same way; the
    wall is plain wet stone now, and in further looks (`run`: which of RUNS) water has run down it."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            course = y // 8
            joint = y % 8 == 7 or (x + course * 8) % 16 == 15
            k = rnd.randint(-4, 4)
            im.putpixel((x, y), shade(base, k // 2 - 14 if joint else k))
    return marked(im, *RUNS[run], {'w': (WET, .5), 'f': (WET, .25)})


def silt(seed):
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), shade(SILT, rnd.randint(-6, 6)))
    return im


def drum(seed):
    """A column built of drums, the joint between two across the middle, worn upright flutes faint on the stone."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), shade(DRUM, rnd.randint(-3, 3) + (-6 if x % 4 == 0 else 2 if x % 4 == 2 else 0)))
    for x in range(16):
        im.putpixel((x, 7), shade(DRUM, -18))
    return im


def vault_brick(seed):
    """The vault's brick, small and dark, the mortar white with lime where the water has come through."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            mortar = y % 4 == 3 or (x + (4 if (y // 4) % 2 else 0)) % 8 == 7
            im.putpixel((x, y), shade('#9a978c', rnd.randint(-6, 6)) if mortar else shade(VAULT_BRICK, rnd.randint(-6, 6)))
    return im


def panelling(seed):
    """Dark panelling: tall panels between stiles, the varnish gone almost black."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            stile = x in (0, 1, 8, 9)
            im.putpixel((x, y), shade(PANEL, rnd.randint(-2, 2) + (6 if stile else 0) + (3 if x in (2, 10) else 0)))
    return im


def beamed(seed):
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            beam = y < 4
            im.putpixel((x, y), shade(BEAM, rnd.randint(-3, 3)) if beam else shade('#a59c86', rnd.randint(-3, 3)))
    return im


# 0.4.840 (docs/TILES_0_4_840.md): the stacks had two fillings, and the same row of books with the same gilt bands came back on nearly every shelf. Each of the
# two has further ones now, by their seeds; which one a shelf has is settled by where it stands.
SHELVES = {'shelf': (3941, 3951, 3966, 3973), 'shelf_b': (3946, 3955, 3968)}


def books(seed, gap=False):
    """A block of shelf: two shelves of books, every spine its own height, width and cloth, the shelf boards between. With gap
    (0.4.824, content line 60), the same shelf with the book that stood across its upper row's middle gone: the dark goes back
    past where the shelf's back should be, and the board it stood on is cleaner than the dusty board either side."""
    rnd = random.Random(seed)
    taken = None
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), shade(PANEL, rnd.randint(-3, 3) - 8))
    for top, bottom in ((1, 7), (9, 15)):
        x = 1
        while x < 15:
            w = rnd.choice((1, 2, 2, 3)); w = min(w, 15 - x)
            h = rnd.randint(4, 6); c = rnd.choice(SPINES)
            for dx in range(w):
                for y in range(bottom - h, bottom):
                    im.putpixel((x + dx, y), shade(c, rnd.randint(-3, 3) + (6 if dx == 0 else 0)))
                if h >= 5 and w >= 2 and (x * 7 + top) % 3 == 0:
                    im.putpixel((x + dx, bottom - h + 1), shade(BRASS, -30))
            if gap and top == 1 and x <= 8 < x + w:
                taken = (x, w)
            x += w
        for x in range(16):
            im.putpixel((x, bottom), shade(OLD_BOARD, 6))
    for y in range(16):
        im.putpixel((0, y), shade(OLD_BOARD, -4)); im.putpixel((15, y), shade(OLD_BOARD, -4))
    if taken:
        x0, w = taken
        for y in range(1, 7):
            for dx in range(w):
                deep = min(y - 1, 6 - y, 1 if 0 < dx < w - 1 else 0)
                im.putpixel((x0 + dx, y), shade(GAP_DARK, 3 - deep * 3 + rnd.randint(-1, 1)))
        for dx in range(w):
            im.putpixel((x0 + dx, 6), shade(OLD_BOARD, -34))
            im.putpixel((x0 + dx, 7), shade(OLD_BOARD, -3))
    return im


def textures():
    return {
        'laundry_wall': limewash(3900, False), 'laundry_wall_low': limewash(3900, True), 'laundry_floor': quarry(3901),
        'laundry_ceiling': ceiling_boards(3902),
        'linen_upper': linen(3903, True), 'linen_lower': linen(3904, False),
        'ticking_upper': ticking(3905, True), 'ticking_lower': ticking(3906, False),
        'towel': towel(3907), 'line': line(3908), 'basket': wicker(3909), 'basket_top': folded(3910),
        'bedroom_wall': sprig_paper(3911), 'bedroom_dado': dado(3912), 'bedroom_floor': floorboards(3913, FLOOR, 18),
        'bedroom_runner': runner(3914), 'bedroom_ceiling': plaster_ceiling(3915, '#c4bfae'), 'bedroom_trim': trim(3916),
        'door_lower': bedroom_door(3917, False), 'door_upper': bedroom_door(3917, True),
        'atrium_wall': stucco_panel(3918), 'atrium_wall_top': plaster_ceiling(3939, STUCCO, 2), 'atrium_floor': chequer(3919), 'atrium_deck': floorboards(3920, '#8a6a4a', 16),
        'atrium_ceiling': coffers(3921), 'atrium_step': stone_step(3922), 'atrium_skylight': skylight(3923), 'balustrade': balustrade_tex(3924),
        'cistern_wall': ashlar(3925, ASHLAR), 'cistern_floor': ashlar(3926, FLAG), 'cistern_under': silt(3927),
        'cistern_pillar': drum(3928), 'cistern_vault': vault_brick(3929),
        'stacks_wall': panelling(3930), 'stacks_floor': floorboards(3931, OLD_BOARD, 14), 'stacks_ceiling': beamed(3932),
        'shelf': books(3933), 'shelf_b': books(3934), 'shelf_gap': books(3933, gap=True),
        **{f'{k}_{v + 1}': books(seed) for k, more in SHELVES.items() for v, seed in enumerate(more)},
        'overalls_bib': overalls_bib(3935), 'overalls_back': overalls_back(3936), 'overalls_front': overalls_front(3937),
        'overalls_seat': overalls_seat(3938),
        'casing_jamb': casing(3940, 'jamb'), 'casing_head': casing(3941, 'head'), 'casing_lining': casing(3942, 'lining'), 'daylight': daylight(3943),
        'stair_worn': stair_worn(),
    }


FACES = ('north', 'south', 'east', 'west', 'up', 'down')
# The swing (HallSheetBlock.SWAY): 1 to 3 begin toward +z, 4 to 6 toward -z. A turn about the line (x axis) by a negative angle
# carries the hanging cloth toward +z; the settling stages only shift it.
TURN = {1: -22.5, 4: 22.5}
SHIFT = {0: 0, 2: -1.5, 3: 0.75, 5: 1.5, 6: -0.75}


def cloth(tex, y0, y1, v0, sway, upper):
    """One block's piece of the cloth, half a pixel thick across the middle of the block, from y0 to y1, its texture cropped
    from row v0. The upper block turns it about the line at its top; the lower block about the same line, a block above."""
    shift = SHIFT.get(sway, 0)
    z0, z1 = 7.75 + shift, 8.25 + shift
    face = {'texture': tex, 'uv': [0, v0, 16, v0 + (y1 - y0)]}
    edge = {'texture': tex, 'uv': [0, v0, 0.5, v0 + (y1 - y0)]}
    flat = {'texture': tex, 'uv': [0, v0, 16, v0 + 0.5]}
    el = {'from': [0, y0, z0], 'to': [16, y1, z1], 'faces': {'north': face, 'south': face, 'east': edge, 'west': edge, 'up': flat, 'down': flat}}
    if sway in TURN:
        el['rotation'] = {'origin': [8, 15 if upper else 31, 8], 'axis': 'x', 'angle': TURN[sway]}
    return el


def rope_and_pegs(pegs, at=(3, 11)):
    rope = {'texture': '#line', 'uv': [0, 0, 16, 1]}
    end = {'texture': '#line', 'uv': [0, 0, 1, 1]}
    els = [{'from': [0, 15, 7.5], 'to': [16, 16, 8.5], 'faces': {'north': rope, 'south': rope, 'up': rope, 'down': rope, 'east': end, 'west': end}}]
    if pegs:
        wood = {'texture': '#line', 'uv': [4, 3, 5, 7]}
        for x in at:
            els.append({'from': [x, 13, 7.25], 'to': [x + 1, 16.5, 8.75], 'faces': {f: wood for f in FACES}})
    return els


# 0.4.824: the overalls, piece by piece in each block (x0, x1, y0, y1): above, the straps, the bib and the waist; below, the hips
# and the two legs. HallSheetBlock's outline is the same shape, and swings with it (TURN and SHIFT).
OVERALLS = {True: ((4, 6, 11, 15), (10, 12, 11, 15), (4, 12, 3, 11), (2, 14, 0, 3)),
            False: ((2, 14, 10, 16), (2, 7, 1, 10), (9, 14, 1, 10))}


def garment(x0, x1, y0, y1, sway, upper):
    """One flat piece of the overalls, half a pixel thick across the middle of the block, swinging with the line as a sheet does:
    the front's picture on the north face and the back's on the south, each as seen from its own side."""
    shift = SHIFT.get(sway, 0)
    z0, z1 = 7.75 + shift, 8.25 + shift
    v0, v1 = 16 - y1, 16 - y0
    el = {'from': [x0, y0, z0], 'to': [x1, y1, z1], 'faces': {
        'north': {'texture': '#front', 'uv': [16 - x1, v0, 16 - x0, v1]},
        'south': {'texture': '#back', 'uv': [x0, v0, x1, v1]},
        'east': {'texture': '#back', 'uv': [x1 - 0.5, v0, x1, v1]},
        'west': {'texture': '#back', 'uv': [x0, v0, x0 + 0.5, v1]},
        'up': {'texture': '#back', 'uv': [x0, v0, x1, v0 + 0.5]},
        'down': {'texture': '#back', 'uv': [x0, v1 - 0.5, x1, v1]}}}
    if sway in TURN:
        el['rotation'] = {'origin': [8, 15 if upper else 31, 8], 'axis': 'x', 'angle': TURN[sway]}
    return el


def sheet_model(kind, upper, sway):
    """The washing on one block of the line (HallSheetBlock), modelled with the line running east to west."""
    textures = {'line': P + 'line'}
    els = []
    if upper:
        # The overalls are pegged by their straps.
        els += rope_and_pegs(kind != 'bare', (4.5, 10.5) if kind == 'overalls' else (3, 11))
    if kind == 'overalls':
        textures['front'] = P + ('overalls_bib' if upper else 'overalls_front')
        textures['back'] = P + ('overalls_back' if upper else 'overalls_seat')
        els += [garment(*piece, sway, upper) for piece in OVERALLS[upper]]
        textures['particle'] = textures['back']
        return {'ambientocclusion': False, 'textures': textures, 'elements': els}
    if kind in ('linen', 'ticking'):
        tex = P + f'{kind}_{"upper" if upper else "lower"}'
        textures['cloth'] = tex
        els.append(cloth('#cloth', 0, 15, 1, sway, True) if upper else cloth('#cloth', 6, 16, 0, sway, False))
    elif kind == 'towel' and upper:
        textures['cloth'] = P + 'towel'
        els.append(cloth('#cloth', 4, 15, 1, sway, True))
    textures['particle'] = textures.get('cloth', P + 'line')
    return {'ambientocclusion': False, 'textures': textures, 'elements': els}


def basket_model():
    """A wicker basket of folded washing on the floor, its rim a pixel proud."""
    wick = {f: {'texture': '#wicker'} for f in ('north', 'south', 'east', 'west', 'down')}
    return {'textures': {'wicker': P + 'basket', 'top': P + 'basket_top', 'particle': P + 'basket'}, 'elements': [
        {'from': [2, 0, 2], 'to': [14, 8, 14], 'faces': wick | {'up': {'texture': '#wicker', 'uv': [2, 2, 14, 14]}}},
        {'from': [3, 8, 3], 'to': [13, 9, 13], 'faces': {f: {'texture': '#top'} for f in FACES}},
        {'from': [1.5, 7, 1.5], 'to': [14.5, 8.5, 14.5], 'faces': {f: {'texture': '#wicker', 'uv': [0, 0, 16, 2]} for f in ('north', 'south', 'east', 'west')}},
    ]}


def stool_model():
    """A plain wooden stool, its seat a hand across and its four legs splayed a little, the wood of the pegs."""
    leg = {f: {'texture': '#wood', 'uv': [4, 10, 6, 12] if f in ('up', 'down') else [4, 4, 6, 13]} for f in FACES}
    # The seat is of two boards, their joint across it.
    els = [{'from': [3, 9, 3], 'to': [13, 11, 13], 'faces': {f: {'texture': '#wood', 'uv': [0, 3, 10, 13] if f in ('up', 'down') else [0, 10, 10, 12]} for f in FACES}}]
    for x, z in ((3.5, 3.5), (10.5, 3.5), (3.5, 10.5), (10.5, 10.5)):
        els.append({'from': [x, 0, z], 'to': [x + 2, 9, z + 2], 'faces': leg})
    els.append({'from': [4.5, 4, 7.5], 'to': [11.5, 5, 8.5], 'faces': {f: {'texture': '#wood', 'uv': [4, 10, 5 if f in ('east', 'west') else 11, 11]} for f in FACES}})
    return {'textures': {'wood': P + 'line', 'particle': P + 'line'}, 'elements': els}


def box_el(a, b, tex, uv=None):
    face = {'texture': tex} | ({'uv': uv} if uv else {})
    return {'from': a, 'to': b, 'faces': {f: dict(face) for f in FACES}}


def step_model():
    t = P + 'atrium_step'
    side = {'texture': '#s', 'uv': [0, 8, 16, 16]}
    return {'textures': {'s': t, 'particle': t}, 'elements': [{'from': [0, 0, 0], 'to': [16, 8, 16], 'faces': {
        'up': {'texture': '#s'}, 'down': {'texture': '#s'}, 'north': side, 'south': side, 'east': side, 'west': side}}]}


def boards(worn):
    """0.4.841: the pictures of a half tread laid with the hall's boards (tools/draw_hall_art.py draws them for its floors), as laid or worn."""
    hall = NS + 'block/hall/'
    return {'b': P + 'stair_worn' if worn else hall + 'floor', 'e': hall + 'floor_edge', 'u': hall + 'floor_under'}


def board_step():
    """A half tread of the hall's boards. The stair climbs to the north and its boards run across it; at its front and its ends are the boards' ends, their shadow,
    and the beam under them, the upper half of what a whole block of the floor shows there, so that whole and half treads look alike."""
    side = {'texture': '#e', 'uv': [0, 0, 16, 8]}
    return {'from': [0, 0, 0], 'to': [16, 8, 16], 'faces': {'up': {'texture': '#b', 'rotation': 90}, 'down': {'texture': '#u', 'rotation': 90},
                                                          **{f: dict(side) for f in ('north', 'south', 'east', 'west')}}}


def board_step_model(worn):
    t = boards(worn)
    return {'textures': {**t, 'particle': t['b']}, 'elements': [board_step()]}


def piece(a, b, u, v, along='x', hidden=()):
    """0.4.840: a box each of whose sides shows a piece of the picture as large as the side itself, beginning at (u, v). On a box that runs along z the piece is
    turned on its top and underside, so that a rail's stripes run along the rail; the sides named in `hidden` lie against something and are left out."""
    w, h, d = (b[i] - a[i] for i in range(3))
    faces = {'north': [w, h], 'south': [w, h], 'east': [d, h], 'west': [d, h], 'up': [w, d] if along == 'x' else [d, w], 'down': [w, d] if along == 'x' else [d, w]}
    return {'from': a, 'to': b, 'faces': {f: {'texture': '#t', 'uv': [u, v, u + size[0], v + size[1]]} | ({'rotation': 90} if along == 'z' and f in ('up', 'down') else {})
                                          for f, size in faces.items() if f not in hidden}}


def balustrade_model(corner):
    """A turned balustrade along the north side of the block (and for a corner the east side too, with a newel where they
    meet): a bottom rail, four balusters and a handrail a block high. 0.4.840: the bottom rail had stopped a quarter of a pixel short of the block's edge, and
    a dashed line of what lies below showed between it and the floor; it goes to the edge. At a corner both rails end at the newel."""
    end = 13 if corner else 16
    against = ('east',) if corner else ()
    els = [piece([0, 0, 0], [end, 1.5, 1.75], 0, 4, hidden=against), piece([0, 14.5, 0], [end, 16, 2], 0, 0, hidden=against)]
    for x in (1.5, 5.5, 9.5, 13)[:3 if corner else 4]:
        els.append(box_el([x, 1.5, 0.5], [x + 1.5, 14.5, 1.5], '#t', [x, 4, x + 1.5, 16]))
    if corner:
        els += [piece([14.25, 0, 3], [16, 1.5, 16], 0, 4, 'z', ('north',)), piece([14, 14.5, 3], [16, 16, 16], 0, 0, 'z', ('north',))]
        for z in (5.5, 9.5, 13):
            els.append(box_el([14.5, 1.5, z], [15.5, 14.5, z + 1.5], '#t', [z, 4, z + 1.5, 16]))
        # 0.4.840: the newel's top is dark wood like the rail's; the whole length of the post had been squeezed onto it, a cream square with a stripe.
        newel = box_el([13, 0, 0], [16, 16.5, 3], '#t', [0, 0, 3, 16])
        newel['faces']['up']['uv'] = [0, 0, 3, 3]
        newel['faces']['down']['uv'] = [0, 12, 3, 15]
        els.append(newel)
    t = P + 'balustrade'
    return {'textures': {'t': t, 'particle': t}, 'elements': els}


def rake_model(step, foot, laid=False):
    """0.4.769 (owner, of the back stair: "stair rails should be fixed"): a balustrade that climbs with a stair of half-block
    treads, along the west side of its block and rising to the north, half a block in a block's length. The handrail is laid in
    pixel steps along the line of the treads' nosings, a block above it; two balusters stand on the tread. Over a whole tread the
    rail starts at the block's floor; with step, the block is the half tread itself (spruce, like the slabs beside it) and the
    rail stands on it; with foot, a newel stands at its south end, the stair's foot. 0.4.841: with laid, the half tread is of the hall's boards."""
    base = 8 if step else 0
    els = []
    if step and laid:
        els.append(board_step())
    elif step:
        plank = {'texture': '#p'}
        side = {'texture': '#p', 'uv': [0, 8, 16, 16]}
        els.append({'from': [0, 0, 0], 'to': [16, 8, 16], 'faces': {'up': dict(plank), 'down': dict(plank), 'north': dict(side),
                    'south': dict(side), 'east': dict(side), 'west': dict(side)}})
    top = lambda lz: base + 24 - lz / 2
    for k in range(8):
        t = base + 23.5 - k
        els.append(box_el([0, t - 2, 2 * k], [2, t, 2 * k + 2], '#t', [0, 0, 2, 2]))
    for c in (4, 12):
        els.append(box_el([0.5, base, c - 0.75], [1.5, top(c) - 1.5, c + 0.75], '#t', [c, 4, c + 1, 16]))
    if foot:
        els.append(box_el([-0.5, base, 12.5], [2.5, base + 18, 15.5], '#t', [0, 0, 3, 3]))
        els.append(box_el([-1, base + 18, 12], [3, base + 19.5, 16], '#t', [0, 0, 4, 2]))
    t = P + 'balustrade'
    textures = {'t': t, 'particle': t} | (boards(False) if step and laid else {'p': 'minecraft:block/spruce_planks'} if step else {})
    return {'textures': textures, 'elements': els}


# 0.4.841: the casing round a door (DoorCasingBlock), let into the wall the door stands in: each wall's own picture, as it is drawn for that wall.
CASED = {'sprig': P + 'bedroom_wall', 'sprig_dado': P + 'bedroom_dado',
         **{wall: NS + 'block/life_stage/' + name for wall, name in (('hall', 'hall_paper'), ('nursery', 'nursery_paper'), ('child', 'child_paper'), ('teen', 'teen_paint'),
                                                                      ('apartment', 'apartment_wall'), ('hospital', 'hospital_tile'), ('mother', 'mother_paper'))},
         # 0.4.853: the piece of a room at the end of the escape, in the same plaster as the ceilings that come down there.
         'collapse': NS + 'block/zampano_plaster'}
# What each piece shows on its front: rectangles in the picture's own pixels, from the left and from the top, each of the wall ('w') or of the casing.
CUTS = {'jamb_left': (('w', 0, 0, 13, 16), ('jamb', 13, 0, 16, 16)), 'jamb_right': (('jamb', 0, 0, 3, 16), ('w', 3, 0, 16, 16)),
        'corner_left': (('w', 0, 0, 16, 13), ('w', 0, 13, 13, 16), ('head', 13, 13, 16, 16, 13, 0)), 'corner_right': (('w', 0, 0, 16, 13), ('head', 0, 13, 3, 16, 0, 0), ('w', 3, 13, 16, 16)),
        'head': (('w', 0, 0, 16, 13), ('head', 0, 13, 16, 16))}


def casing_model(wall, cut):
    """A block of the wall, its front (north) cut up between the wall and the casing, and the painted lining on the side that lies in the door's opening."""
    opening = {'jamb_left': 'west', 'jamb_right': 'east', 'head': 'down'}.get(cut)
    els = [{'from': [0, 0, 0], 'to': [16, 16, 16], 'faces': {f: {'texture': '#lining' if f == opening else '#w', 'cullface': f} for f in ('south', 'east', 'west', 'up', 'down')}}]
    for name, u0, v0, u1, v1, *at in CUTS[cut]:
        u, v = at or (u0, v0)
        els.append({'from': [16 - u1, 16 - v1, 0], 'to': [16 - u0, 16 - v0, 16], 'faces': {'north': {'texture': '#' + name, 'uv': [u, v, u + u1 - u0, v + v1 - v0], 'cullface': 'north'}}})
    used = {name for name, *_ in CUTS[cut]} | ({'lining'} if opening else set())
    return {'parent': 'minecraft:block/block', 'textures': {**{k: P + 'casing_' + k for k in sorted(used - {'w'})}, 'w': CASED[wall], 'particle': CASED[wall]}, 'elements': els}


def table_model():
    """A reading table: a plain top on four square legs, a book left open on it."""
    wood = P + 'stacks_floor'
    els = [box_el([0.5, 11, 0.5], [15.5, 13, 15.5], '#w')]
    for x, z in ((1, 1), (13, 1), (1, 13), (13, 13)):
        leg = box_el([x, 0, z], [x + 2, 11, z + 2], '#w', [0, 0, 2, 11])
        for f in ('up', 'down'):
            leg['faces'][f]['uv'] = [1, 0, 3, 2]
        els.append(leg)
    els.append(box_el([5, 13, 6], [11, 13.5, 10], '#b', [2, 2, 8, 6]))
    return {'textures': {'w': wood, 'b': P + 'basket_top', 'particle': wood}, 'elements': els}


def face_model(front, side):
    """A whole block with a picture on its south face, the wall's own surface on the others."""
    return {'parent': 'minecraft:block/cube', 'textures': {'north': side, 'east': side, 'west': side, 'up': side, 'down': side,
            'south': front, 'particle': front}}


KINDS = ('linen', 'ticking', 'towel', 'bare', 'overalls')


def files():
    out = {}
    for name, _ in MATERIALS:
        out[f'models/block/hall_{name}.json'] = {'parent': 'minecraft:block/cube_all', 'textures': {'all': P + name}}
        out[f'blockstates/hall_{name}.json'] = {'variants': {'': {'model': NS + f'block/hall_{name}'}}}
    # 0.4.840: the wall beside the atrium's stair goes up in steps, and its raised panels had lain flat on top of them; it is plain plaster above and below.
    out['models/block/hall_atrium_wall.json'] = {'parent': 'minecraft:block/cube_bottom_top', 'textures': {'top': P + 'atrium_wall_top', 'bottom': P + 'atrium_wall_top',
                                                 'side': P + 'atrium_wall'}}
    # 0.4.840: the skylight gives light, yet its panes were drawn like the ceiling's own underside, dead gray: they are drawn lit now, whatever falls on them.
    out['models/block/hall_atrium_skylight.json'] = {'parent': 'minecraft:block/block', 'textures': {'s': P + 'atrium_skylight', 'particle': P + 'atrium_skylight'}, 'elements': [
        {'from': [0, 0, 0], 'to': [16, 16, 16], 'shade': False, 'neoforge_data': {'block_light': 15, 'sky_light': 15},
         'faces': {f: {'texture': '#s', 'cullface': f} for f in ('north', 'south', 'east', 'west', 'up', 'down')}}]}
    variants = {}
    for kind in KINDS:
        for upper in (False, True):
            half = 'upper' if upper else 'lower'
            for sway in range(7):
                # The line and a bare stretch never swing; their models are the same at every stage.
                still = kind == 'bare' or (kind == 'towel' and not upper)
                name = f'hall_sheet_{kind}_{half}' + ('' if still else f'_{sway}')
                if not still or sway == 0:
                    out[f'models/block/{name}.json'] = sheet_model(kind, upper, 0 if still else sway)
                for axis, turn in (('x', 0), ('z', 90)):
                    variant = {'model': NS + 'block/' + name}
                    if turn:
                        variant['y'] = turn
                    variants[f'axis={axis},kind={kind},sway={sway},upper={str(upper).lower()}'] = variant
    out['blockstates/hall_sheet.json'] = {'variants': variants}
    out['models/block/hall_basket.json'] = basket_model()
    out['models/block/hall_stool.json'] = stool_model()
    out['models/block/hall_step.json'] = step_model()
    out['models/block/hall_balustrade.json'] = balustrade_model(False)
    out['models/block/hall_balustrade_corner.json'] = balustrade_model(True)
    out['models/block/hall_table.json'] = table_model()
    out['models/block/hall_rake.json'] = rake_model(False, False)
    out['models/block/hall_rake_step.json'] = rake_model(True, False)
    out['models/block/hall_rake_foot.json'] = rake_model(True, True)
    for worn, name in ((False, 'board_step'), (True, 'worn_step')):
        out[f'models/block/hall_{name}.json'] = board_step_model(worn)
    out['models/block/hall_board_rake_step.json'] = rake_model(True, False, True)
    out['models/block/hall_board_rake_foot.json'] = rake_model(True, True, True)
    turn = {'south': 0, 'west': 90, 'north': 180, 'east': 270}
    # The balustrade is modelled on the north side of its block, so it turns from north.
    rail = {'north': 0, 'east': 90, 'south': 180, 'west': 270}
    # 0.4.769: the raking balustrade is modelled on the west side of its block, so it turns from west.
    rake = {'west': 0, 'north': 90, 'east': 180, 'south': 270}
    fitting = {}
    for k in ('basket', 'stool', 'step', 'balustrade', 'balustrade_corner', 'table', 'rake', 'rake_step', 'rake_foot', 'board_step', 'worn_step', 'board_rake_step', 'board_rake_foot'):
        for f in turn:
            y = rail[f] if k.startswith('balustrade') else rake[f] if 'rake' in k else turn[f]
            fitting[f'facing={f},kind={k}'] = {'model': NS + f'block/hall_{k}'} | ({'y': y} if y else {})
    out['blockstates/hall_fitting.json'] = {'variants': fitting}
    # 0.4.841: the casings are modelled facing north, so they turn from north as the balustrade does.
    casing = {}
    for wall in CASED:
        for cut in CUTS:
            out[f'models/block/door_casing/{wall}_{cut}.json'] = casing_model(wall, cut)
            for f, y in rail.items():
                casing[f'cut={cut},facing={f},wall={wall}'] = {'model': NS + f'block/door_casing/{wall}_{cut}'} | ({'y': y} if y else {})
    out['blockstates/door_casing.json'] = {'variants': casing}
    # The whole tread is the floor's block with its own top, its boards across the stair as the half treads' are.
    out['models/block/hall_stair_worn.json'] = {'parent': 'minecraft:block/cube_bottom_top', 'textures': {'side': NS + 'block/hall/floor_edge', 'top': P + 'stair_worn', 'bottom': NS + 'block/hall/floor_under'}}
    out['blockstates/hall_stair_worn.json'] = {'variants': {'': {'model': NS + 'block/hall_stair_worn', 'y': 90}}}
    # The day behind frosted glass is drawn lit, whatever falls on it, as the atrium's skylight is.
    out['models/block/hall_daylight.json'] = {'parent': 'minecraft:block/block', 'textures': {'s': P + 'daylight', 'particle': P + 'daylight'}, 'elements': [
        {'from': [0, 0, 0], 'to': [16, 16, 16], 'shade': False, 'neoforge_data': {'block_light': 15, 'sky_light': 15},
         'faces': {f: {'texture': '#s', 'cullface': f} for f in ('north', 'south', 'east', 'west', 'up', 'down')}}]}
    # The painted doors and the shelves (HallFaceBlock), facing as the painting faces.
    out['models/block/hall_painted_door.json'] = face_model(P + 'door_lower', P + 'bedroom_wall')
    out['models/block/hall_painted_door_top.json'] = face_model(P + 'door_upper', P + 'bedroom_wall')
    for k, more in SHELVES.items():
        for t in [k] + [f'{k}_{v + 1}' for v in range(len(more))]:
            out[f'models/block/hall_{t}.json'] = {'parent': 'minecraft:block/cube', 'textures': {**{f: P + t for f in ('north', 'south', 'east', 'west')},
                                                  'up': P + 'stacks_floor', 'down': P + 'stacks_floor', 'particle': P + t}}
    # 0.4.824: the shelf with the gap shows it on the face it is turned to, and the first filling on its other sides.
    out['models/block/hall_shelf_gap.json'] = {'parent': 'minecraft:block/cube', 'textures': {'north': P + 'shelf', 'east': P + 'shelf',
                                               'west': P + 'shelf', 'south': P + 'shelf_gap', 'up': P + 'stacks_floor',
                                               'down': P + 'stacks_floor', 'particle': P + 'shelf'}}
    face = {}
    for k in ('painted_door', 'painted_door_top', 'shelf', 'shelf_b', 'shelf_gap'):
        for f in turn:
            face[f'facing={f},kind={k}'] = {'model': NS + f'block/hall_{k}'} | ({'y': turn[f]} if turn[f] else {})
            if k in SHELVES:
                one = face[f'facing={f},kind={k}']
                face[f'facing={f},kind={k}'] = [one] + [{**one, 'model': one['model'] + f'_{v + 1}'} for v in range(len(SHELVES[k]))]
    out['blockstates/hall_face.json'] = {'variants': face}
    # The two doors that open (HallDoorBlock), on the game's own door shapes, with the painted doors' picture.
    door = {}
    for half, part in (('lower', 'bottom'), ('upper', 'top')):
        for hinge in ('left', 'right'):
            for opened in (False, True):
                name = f'hall_door_{part}_{hinge}' + ('_open' if opened else '')
                out[f'models/block/{name}.json'] = {'parent': f'minecraft:block/door_{part}_{hinge}' + ('_open' if opened else ''),
                                                    'textures': {'bottom': P + 'door_lower', 'top': P + 'door_upper'}}
                for f, base in (('east', 0), ('south', 90), ('west', 180), ('north', 270)):
                    y = (base + ((90 if hinge == 'left' else 270) if opened else 0)) % 360
                    door[f'facing={f},half={half},hinge={hinge},open={str(opened).lower()}'] = {'model': NS + 'block/' + name} | ({'y': y} if y else {})
    out['blockstates/hall_door.json'] = {'variants': door}
    out['models/block/hall_cistern_drip.json'] = {'parent': 'minecraft:block/cube_all', 'textures': {'all': P + 'cistern_vault'}}
    out['blockstates/hall_cistern_drip.json'] = {'variants': {'': {'model': NS + 'block/hall_cistern_drip'}}}
    return out


def names():
    out = {f'block.the_oldest_house.hall_{name}': title for name, title in MATERIALS}
    out['block.the_oldest_house.hall_sheet'] = 'Washing'
    out['block.the_oldest_house.hall_fitting'] = 'Hall Fitting'
    out['block.the_oldest_house.hall_face'] = 'Painted Door'
    out['block.the_oldest_house.hall_door'] = 'Bedroom Door'
    out['block.the_oldest_house.hall_cistern_drip'] = 'Dripping Vault'
    out['block.the_oldest_house.door_casing'] = 'Door Casing'
    return out


def main():
    check = argparse.ArgumentParser()
    check.add_argument('--check', action='store_true')
    check = check.parse_args().check
    images, data = textures(), files()
    # 0.4.840 (docs/TILES_0_4_840.md): the marks that had been in every square are in one here and there.
    laid = lambda name, plain, more, turns=(0,): looks.looks(images, data, f'hall_{name}', f'block/ordinary_hall/{name}', plain, more, turns, lambda p: p.rsplit('/', 1)[1])
    laid('laundry_wall', 14, [(limewash(3900, False, v), 1) for v in (1, 2, 3)])
    laid('laundry_wall_low', 1, [(limewash(3900, True, v), 1) for v in (1, 2, 3)])
    laid('laundry_floor', 14, [(quarry(3901, v), 1) for v in (1, 2, 3)])
    laid('bedroom_floor', 7, [(floorboards(3913, FLOOR, 18, ends), 1) for ends in (((1, 5),), ((3, 10),), ((0, 12), (2, 3)))])
    laid('bedroom_trim', 12, [(trim(3916, v), 1) for v in (1, 2, 3)])
    laid('atrium_floor', 12, [(chequer(3919, v), 1) for v in (1, 2, 3)], (0, 180))
    laid('atrium_deck', 7, [(floorboards(3920, '#8a6a4a', 16, ends), 1) for ends in (((2, 9),), ((0, 4),), ((1, 12), (3, 6)))])
    laid('cistern_wall', 18, [(ashlar(3925, ASHLAR, run), 1) for run in (1, 2, 3, 4)])
    looks.turned(data, 'hall_cistern_under')
    laid('stacks_floor', 7, [(floorboards(3931, OLD_BOARD, 14, ends), 1) for ends in (((3, 4),), ((1, 11),), ((0, 7), (2, 13)))])
    looks.laid(data, *(f'hall_{name}' for name in ('bedroom_runner', 'bedroom_floor', 'stacks_floor', 'stacks_ceiling', 'atrium_deck', 'laundry_ceiling', 'stair_worn')))
    for key, im in images.items():
        path = A / 'textures/block/ordinary_hall' / f'{key}.png'
        if check:
            with Image.open(path) as actual:
                assert actual.convert('RGBA').tobytes() == im.tobytes(), key
        else:
            path.parent.mkdir(parents=True, exist_ok=True); im.save(path, optimize=True)
    for rel, obj in data.items():
        path = A / rel
        if check:
            assert json.loads(path.read_text()) == flicker.settled(obj), rel
        else:
            path.parent.mkdir(parents=True, exist_ok=True); path.write_text(flicker.dumps(obj, indent=2) + '\n')
    lang_path = A / 'lang/en_us.json'; lang = json.loads(lang_path.read_text())
    for key, title in names().items():
        if check:
            assert lang.get(key) == title, key
        else:
            lang[key] = title
    if not check:
        lang_path.write_text(flicker.dumps(lang, indent=2, ensure_ascii=False) + '\n')
    print(('Verified' if check else 'Drew') + f' the ordinary halls: {len(images)} textures, {len(data)} models and states.')


if __name__ == '__main__':
    main()

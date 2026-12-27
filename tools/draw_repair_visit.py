"""0.4.807, the Repair Visit: 31 Weir Terrace, a two-story row house with water coming through the kitchen ceiling, in its own
materials and furniture. Everything here is drawn for this house only, in native 16x16 pixels from fixed seeds.

The house's materials (simple blocks, repair_<name>, each with several variants the game picks by position): the front room and
hall's trellis paper, the bedrooms' sprig paper, the kitchen's washable paper, the bathroom's tiles, the plaster ceilings, the
varnished boards (their undersides seen from the crawl space), the kitchen's tile-effect linoleum, the bedrooms' Axminster carpet,
the bathroom's linoleum and the landing's fitted carpet (each laid on top of the ceiling below it), the brick, the yard's flags, the
crawl space's clay, and at the back the neighbors' walls, their lit windows, their roofs and the night. The stair's carpeted treads,
dry and wet; the painted four-panel doors, the back door, the yard gate and the outside toilet's door; the coal hole's iron plate;
the pendant lamps, the yard lights and the front step's grating.

The fittings (RepairBlock, repair_fitting), drawn facing north and turned by their facing; a thing against a wall faces away from
it. The old thirteen kinds in their own textures, the bedroom wall's stain as one stain across the wall (STAIN_<column><row>), the
front room ceiling's bulge as one dome across its six cells (SAG_<cell>), and the house's furniture and fixtures.

--check verifies everything."""
from pathlib import Path
from PIL import Image
import argparse, json, math, random
import flicker
import looks
import tile_marks

ROOT = Path(__file__).resolve().parents[1]; A = ROOT / 'src/main/resources/assets/the_oldest_house'; NS = 'the_oldest_house:'
T = 'block/repair_visit/'
TEXTURES = {}   # 'block/repair_visit/x' -> Image


# ------------------------------------------------------------------------------------------------ drawing
def rgb(c):
    if isinstance(c, tuple): return c[:3]
    c = c.lstrip('#'); return tuple(int(c[i:i + 2], 16) for i in (0, 2, 4))


def cl(v): return max(0, min(255, int(round(v))))


def shade(c, k, a=255):
    r, g, b = rgb(c); return (cl(r + k), cl(g + k), cl(b + k), a)


def mix(c1, c2, t, a=255):
    p, q = rgb(c1), rgb(c2); return tuple(cl(p[i] + (q[i] - p[i]) * t) for i in range(3)) + (a,)


def canvas(base, seed, spread=3, size=(16, 16)):
    rnd = random.Random(seed); im = Image.new('RGBA', size); px = im.load()
    for y in range(size[1]):
        for x in range(size[0]): px[x, y] = shade(base, rnd.randint(-spread, spread))
    return im


def clear(size=(16, 16)): return Image.new('RGBA', size, (0, 0, 0, 0))


def dot(im, x, y, c, a=255, wrap=False):
    w, h = im.size
    if wrap: x, y = x % w, y % h
    if 0 <= x < w and 0 <= y < h: im.putpixel((x, y), shade(c, 0, a) if isinstance(c, str) or len(c) == 3 else c)


def rect(im, x0, y0, x1, y1, c, spread=0, seed=0):
    rnd = random.Random(seed)
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1): dot(im, x, y, shade(c, rnd.randint(-spread, spread)) if spread else c)


def line(im, x0, y0, x1, y1, c):
    n = max(abs(x1 - x0), abs(y1 - y0), 1)
    for i in range(n + 1): dot(im, round(x0 + (x1 - x0) * i / n), round(y0 + (y1 - y0) * i / n), c)


def outline(im, x0, y0, x1, y1, light, dark):
    for x in range(x0, x1 + 1): dot(im, x, y0, light); dot(im, x, y1, dark)
    for y in range(y0, y1 + 1): dot(im, x0, y, light); dot(im, x1, y, dark)


def darken(im, k, x0=0, y0=0, x1=None, y1=None):
    """Multiply the pixels in a box by k (k < 1 darkens)."""
    px = im.load(); w, h = im.size; x1 = w - 1 if x1 is None else x1; y1 = h - 1 if y1 is None else y1
    for y in range(max(0, y0), min(h, y1 + 1)):
        for x in range(max(0, x0), min(w, x1 + 1)):
            r, g, b, a = px[x, y]; px[x, y] = (cl(r * k), cl(g * k), cl(b * k), a)


def grain(im, seed, light, dark, n=10, horizontal=True, length=(2, 5)):
    rnd = random.Random(seed); w, h = im.size
    for _ in range(n):
        x, y, l = rnd.randrange(w), rnd.randrange(h), rnd.randint(*length); c = light if rnd.random() < .5 else dark
        for i in range(l): dot(im, x + i if horizontal else x, y if horizontal else y + i, c, wrap=True)


def worn(im, at, rows, to, much):
    """0.4.843: a patch worn, faded or soaked, laid over a copy of the tile and drawn by hand, a sign a pixel: `#` goes `much` of the way to the color `to` (a
    number darkens or lightens instead), `+` half as far. The signs stand loose along its edge, so that it thins out and never ends in a line."""
    im = im.copy()
    for j, row in enumerate(rows):
        for i, sign in enumerate(row):
            if sign in '#+':
                assert 0 < at[0] + i < 15 and 0 < at[1] + j < 15, ('a patch runs out of its tile', at, rows)
                looks.tint(im, at[0] + i, at[1] + j, to, much if sign == '#' else much / 2)
    return im


def smooth(seed, cell=8):
    """Value noise, smooth, about -1..1, for stains and tide lines."""
    rnd = random.Random(seed); grid = {}

    def g(i, j):
        if (i, j) not in grid: grid[i, j] = rnd.uniform(-1, 1)
        return grid[i, j]

    def f(x, y):
        i, j = math.floor(x / cell), math.floor(y / cell); u, v = x / cell - i, y / cell - j
        u, v = u * u * (3 - 2 * u), v * v * (3 - 2 * v)
        return (g(i, j) * (1 - u) + g(i + 1, j) * u) * (1 - v) + (g(i, j + 1) * (1 - u) + g(i + 1, j + 1) * u) * v
    return f


def tiled(tile, w, h):
    out = Image.new('RGBA', (w, h))
    for y in range(0, h, 16):
        for x in range(0, w, 16): out.paste(tile, (x, y))
    return out


def put(name, im):
    TEXTURES[T + name] = im; return T + name


# ------------------------------------------------------------------------------------------------ the walls
# 0.4.843: the papers, the tiles and the plaster are plain in most squares, and each mark stands on a further look that turns up now and then. A whole square of
# the paper had been faded, a seam had run up one block and stopped at the next, and one look had hung half a square out of true.
def paper(i, seed=80710):
    """The front room, hall and stairs: a busy trellis on a warm ground, small roses in its diamonds and leaves between. In further looks it is a little
    faded, torn to the backing, or dark from hands."""
    im = canvas('#cdb68c', seed, 2); rnd = random.Random(seed + 50)
    for y in range(16):
        for x in range(16):
            if (x + y) % 8 == 0 or (x - y) % 8 == 0: dot(im, x, y, shade('#98794f', rnd.randint(-4, 3)))
    for cx, cy in ((4, 0), (12, 0), (4, 8), (12, 8)):
        for dx, dy in ((0, -1), (-1, 0), (1, 0), (0, 1)): dot(im, cx + dx, cy + dy, '#a65a48', wrap=True)
        for d in (-1, 1): dot(im, cx + d, cy + d, '#b87460', wrap=True)   # 0.4.843: two softer petals; five pixels alone had read as a red plus sign
        dot(im, cx, cy, '#7a3830', wrap=True)
    for cx, cy in ((0, 4), (8, 4), (0, 12), (8, 12)):
        dot(im, cx - 1, cy, '#6e7a4c', wrap=True); dot(im, cx + 1, cy, '#6e7a4c', wrap=True); dot(im, cx, cy - 1, '#87925f', wrap=True)
    if i == 1: im = worn(im, (2, 3), ('   + + +  ', '  +##+ +  ', ' + ####+ +', '  +#####+ ', '+ +####+  ', ' + ###+ + ', '   +#+ +  ', '  +  +    '), '#dccaa4', .36)
    if i == 2: im = tile_marks.drawn(im, (9, 7), ('#   ', '#-  ', '##- ', ' #- ', ' ##-', '  #-', '  - '), {'#': rgb('#d8caa9'), '-': -20})
    if i == 3: im = worn(im, (4, 5), ('  ++  ', ' +##+ ', '+ ###+', ' +##+ ', '  +  +', ' +    '), -20, 1)
    return im


def bedroom_paper(i, seed=80730):
    """The bedrooms: a sprig of rosebuds in a half-drop on a pale ground, with a faint stripe. In further looks it is a little faded, torn, or scuffed."""
    im = canvas('#d6c5b3', seed, 2)
    for y in range(16):
        dot(im, 0, y, shade(im.getpixel((0, y)), -7)); dot(im, 8, y, shade(im.getpixel((8, y)), -7))
    for cx, cy in ((4, 3), (12, 11)):
        dot(im, cx, cy, '#b06e78'); dot(im, cx + 1, cy, '#9a5462'); dot(im, cx, cy - 1, '#c4848c')
        dot(im, cx, cy + 1, '#7d8e68'); dot(im, cx, cy + 2, '#7d8e68'); dot(im, cx - 1, cy + 2, '#90a07a'); dot(im, cx + 1, cy + 3, '#90a07a')
    for cx, cy in ((12, 3), (4, 11)):
        dot(im, cx, cy, '#c08890'); dot(im, cx - 1, cy + 1, '#90a07a'); dot(im, cx + 1, cy + 1, '#90a07a')
    if i == 1: im = worn(im, (4, 5), ('   + +   ', ' + ++  + ', '  +#+ +  ', '+ +##+  +', ' + ##++  ', '  ++ + + ', ' +  + +  ', '  +      '), '#e6dccf', .3)
    if i == 2: im = tile_marks.drawn(im, (6, 6), ('  # ', '  #-', ' ##-', ' #- ', '##- ', '--  '), {'#': rgb('#e3d8c9'), '-': -18})
    if i == 3: im = worn(im, (8, 7), (' +  ', '+#+ ', ' ##+', ' +# ', '  + '), -16, 1)
    return im


def bedroom_foot(i):
    """The lowest course in the front bedroom: its paper down to the same baseboard that runs under the stain on the wall to the bathroom. In a further look
    somebody's shoe has caught it."""
    im = bedroom_paper(0); skirting_band(im, 12)
    if i == 1:
        for x, y, k in ((5, 13, -22), (6, 13, -34), (7, 14, -28), (8, 14, -14)): dot(im, x, y, shade(im.getpixel((x, y)), k))
    return im


def kitchen_paper(i, seed=80750):
    """The kitchen: washable paper printed as small tiles, a sprig in every other one. In further looks a little grease has got into it, or it has a nick."""
    im = canvas('#dbd2ae', seed, 2)
    for y in range(16):
        for x in range(16):
            if x % 4 == 3 or y % 4 == 3: dot(im, x, y, shade('#c2b892', random.Random(seed + x * 17 + y).randint(-2, 2)))
    for ty in range(4):
        for tx in range(4):
            x, y = tx * 4 + 1, ty * 4 + 1
            if (tx + ty) % 2 == 0: dot(im, x, y, '#86986e'); dot(im, x + 1, y + 1, '#86986e'); dot(im, x + 1, y, '#a4b28a')
            else: dot(im, x, y, '#b0704e'); dot(im, x + 1, y + 1, '#c08a68')
    if i == 1: im = worn(im, (3, 4), ('  + +   ', ' + ##+  ', '+ ### +  ', ' +####+ ', '  ###+  ', ' + #+ + ', '   +    '), '#bfae7c', .42)
    if i == 2: im = tile_marks.drawn(im, (8, 4), (' ##', '## ', '#- '), {'#': rgb('#e4dcc0'), '-': -26})
    return im


# Which pixels of the joints have gone dark in the look that shows it: short stretches, never one from edge to edge.
MILDEW = ((7, 4), (7, 5), (7, 6), (7, 7), (7, 9), (7, 10), (9, 11), (10, 11), (11, 11), (13, 11), (3, 1), (3, 2), (3, 4))
def bath_tile(i, seed=80770):
    """The bathroom: square glazed tiles, the grout gone gray. In further looks a tile has a hair crack, the damp has got into some of the joints, or a tile
    has been put in later that is not quite the same white."""
    im = canvas('#e2e4dc', seed, 2); rnd = random.Random(seed + 20)
    for y in range(16):
        for x in range(16):
            if x % 4 == 3 or y % 4 == 3: dot(im, x, y, shade('#b4b6ac', rnd.randint(-3, 3)))
    for ty in range(4):
        for tx in range(4): dot(im, tx * 4, ty * 4, '#f4f5f0')
    if i == 1:
        for x, y, k in ((9, 4, -16), (9, 5, -30), (10, 6, -30)): dot(im, x, y, shade(im.getpixel((x, y)), k))
    if i == 2:
        for n, (x, y) in enumerate(MILDEW): dot(im, x, y, shade(im.getpixel((x, y)), -13 if n % 3 == 0 else -24))
    if i == 3: rect(im, 4, 8, 6, 10, '#e4dfcc', 1, seed); dot(im, 4, 8, '#f2eedf')
    return im


def plaster(i, seed=80790):
    """The ceilings: plaster, the strokes of the float barely showing in it. In further looks a hair crack, or an old stain dried to a rim."""
    im = canvas('#ddd7c9', seed, 2); rnd = random.Random(seed + 60)
    for n, (x, y) in enumerate(tile_marks.strewn(rnd, 17, 3)):   # 0.4.843: short strokes, evenly strewn; two round swirls a block had made rows of rings
        for k in range(1 + n % 3): dot(im, x + k, y + (k > 1 and n % 2), shade(im.getpixel(((x + k) % 16, (y + (k > 1 and n % 2)) % 16)), -6 if n % 3 else 4), wrap=True)
    if i == 1: im = looks.crack(im, (2, 7), (1, 0), 11, 34, -23)
    if i == 2: im = worn(im, (2, 2), ('  ++ +      ', ' +++++      ', '  #++++ +   ', ' +#++++++#+ ', '  +++++++++#', '   ++  ++++#', '    ++++++# ', '  +  ##+##  ', '        +   '), '#b9a77f', .4)
    if i == 3: im = looks.crack(im, (12, 3), (-1, 1), 10, 5, -23)
    return im


# ------------------------------------------------------------------------------------------------ the floors
# 0.4.843: each board keeps its tone in every look and most run on through the block: only in further looks does one end, with a nail by it. Every board had
# ended once in every block, in tones of its own, so that no seam met the next block's and the floor lay in short pieces.
BOARDS = (-3, 3, -5, 2)
ENDS = ({}, {0: 4, 2: 12}, {1: 9}, {3: 3, 1: 13}, {2: 6, 0: 13})
def boards(i, seed=80810):
    """Narrow varnished boards with dark gaps between them, butt joints over the joists."""
    im = canvas('#62402a', seed + i, 2); rnd = random.Random(seed + 30 + i)
    for y in range(16):
        for x in range(16): dot(im, x, y, '#2c1d12' if y % 4 == 0 else shade(im.getpixel((x, y)), BOARDS[y // 4] + (4 if y % 4 == 1 else 0)))
    tile_marks.grain(im, rnd, 13, [y for y in range(16) if y % 4], (-9, 7), (3, 7), across=True)
    for b, x in ENDS[i].items():
        for y in range(b * 4 + 1, b * 4 + 4): dot(im, x, y, '#35231a')
        dot(im, x + 3 if x < 8 else x - 3, b * 4 + 2, '#473022')
    return im


def boards_under(i, seed=80830):
    """The boards' undersides from the crawl space: rough sawn, open at the gaps. In the second look a board ends, and a nail comes through beside it."""
    im = canvas('#8a7254', seed, 3); rnd = random.Random(seed)
    for y in range(16):
        for x in range(16): dot(im, x, y, '#1e150e' if y % 4 == 0 else shade(im.getpixel((x, y)), (-4, 2, -2, 5)[y // 4]))
    tile_marks.grain(im, rnd, 12, [y for y in range(16) if y % 4], (-12, 9), (3, 6), across=True)
    if i:
        for y in (5, 6, 7): dot(im, 9, y, '#33271b')
        dot(im, 12, 6, '#5c5650')
    return im


def lino(i, seed=80850):
    """The kitchen's tile-effect linoleum: marbled squares, cream and terracotta. In further looks it is scuffed, or worn through at one place."""
    im = Image.new('RGBA', (16, 16)); rnd = random.Random(seed)
    for ty in range(2):
        for tx in range(2):
            base = '#c6b997' if (tx + ty) % 2 == 0 else '#9a5a44'
            rect(im, tx * 8, ty * 8, tx * 8 + 7, ty * 8 + 7, base, 2, seed + tx + ty * 2)
            for x, y in tile_marks.strewn(rnd, 3, 2.5, lambda x, y: x < 5 and 0 < y < 7, 8):   # the marbling, faint: strong streaks had come back in every square
                c = shade(base, rnd.choice((-8, 7)))
                for k in range(rnd.randint(2, 3)): dot(im, tx * 8 + x + k, ty * 8 + y - (k // 2), c)
    for x in range(16): dot(im, x, 7, shade(im.getpixel((x, 7)), -10)); dot(im, x, 15, shade(im.getpixel((x, 15)), -10))
    if i == 1: im = tile_marks.drawn(im, (2, 9), ('  +##  ', ' +#### ', '-####- ', ' -##-  ', '  --   '), {'#': rgb('#7f634c'), '+': 9, '-': -14})
    if i == 2: im = tile_marks.drawn(im, (8, 2), ('--    ', ' -==  ', '   =- ', '    - '), {'=': -19, '-': -10})
    return im


def bedroom_carpet(i, seed=80870):
    """The bedrooms' Axminster: a medallion on a deep ground, leaves at its corners. In further looks it is worn a little, or something was spilled on it."""
    im = canvas('#6a2a26', seed, 3)
    for k in range(-4, 5):
        for x, y in ((8 + k, 8 - (4 - abs(k))), (8 + k, 8 + (4 - abs(k)))): dot(im, x, y, '#b48c4e')
    for k in range(-2, 3):
        for x, y in ((8 + k, 8 - (2 - abs(k))), (8 + k, 8 + (2 - abs(k)))): dot(im, x, y, '#3a1818')
    dot(im, 8, 8, '#c89e5a')
    for cx, cy in ((0, 0), (16, 0), (0, 16), (16, 16)):
        for dx, dy in ((1, 1), (2, 1), (1, 2), (-2, -1), (-1, -2), (-2, 1), (1, -2), (2, -1), (-1, 2)):
            dot(im, cx + dx, cy + dy, '#56603a', wrap=True)
        dot(im, cx, cy, '#a0783e', wrap=True)
    for x, y in ((4, 8), (12, 8), (8, 0), (8, 15)): dot(im, x, y, '#8a3c30')
    if i == 1: im = worn(im, (3, 4), ('  + + +  ', ' +##+ + ', '+ ###+ + ', ' +####+ ', '+ +###+ +', '  + ##+ ', ' +  + +  '), '#8a5a48', .3)
    if i == 2: im = worn(im, (3, 10), (' ++ ', '+##+', ' ###', ' +#+', '   +'), -20, 1)
    return im


def bath_lino(i, seed=80890):
    """The bathroom's linoleum: a small check of two pales with a darker line every eight. In further looks a scuff, or a place rubbed dull."""
    im = Image.new('RGBA', (16, 16)); rnd = random.Random(seed)
    for y in range(16):
        for x in range(16):
            base = '#d4dad0' if (x // 2 + y // 2) % 2 == 0 else '#b4beb2'
            if x % 8 == 7 or y % 8 == 7: base = '#a4b0a2'
            dot(im, x, y, shade(base, rnd.randint(-2, 2)))
    if i == 1: im = worn(im, (3, 2), ('  + ', ' +#+ ', '+##  ', ' +#+', '  + '), -10, 1)
    if i == 2: im = tile_marks.drawn(im, (9, 9), ('-    ', '==   ', '  =- ', '   - '), {'=': -30, '-': -15})
    return im


def stair_carpet(i, wet=False, seed=80910):
    """The fitted carpet on the stair and the landing: a small diamond repeat on a dark ground. In further looks it is worn a little, or has a dark spot."""
    im = canvas('#4a3246', seed + i, 3) if wet else canvas('#4a3246', seed, 3)
    for y in range(16):
        for x in range(16):
            if (x + y) % 8 == 4 and (x - y) % 8 == 4: dot(im, x, y, '#b48e5e')
            elif (x + y) % 8 == 0 or (x - y) % 8 == 0:
                if (x + y) % 2 == 0: dot(im, x, y, '#7c5a50')
    if i == 1: im = worn(im, (4, 3), ('  + +  ', ' +##+ +', '+ ###+ ', ' +###+ ', '  +## +', ' + + + '), '#6e5866', .3)
    if i == 2: im = worn(im, (8, 8), (' ++ ', '+##+', ' ##+', '  + '), -16, 1)
    if wet: wetten(im, seed + i)
    return im


def wetten(im, seed):
    px = im.load(); rnd = random.Random(seed)
    for y in range(im.size[1]):
        for x in range(im.size[0]): r, g, b, a = px[x, y]; px[x, y] = (cl(r * .62), cl(g * .64), cl(b * .7), a)
    for _ in range(7): dot(im, rnd.randrange(16), rnd.randrange(16), '#8a90a0')


def tread(i, wet=False):
    """The tread's top: the carpet with a brass stair rod at the foot of each riser."""
    im = stair_carpet(i, wet)
    for x, light, dark in ((7, '#e2c462', '#8e7030'), (15, '#e2c462', '#8e7030')):
        for y in range(16): dot(im, x - 1, y, '#2a1c22' if not wet else '#1e161a'); dot(im, x, y, light if y % 5 else dark)
        dot(im, x, 2, '#fff0b0'); dot(im, x, 10, '#fff0b0')
    return im


# ------------------------------------------------------------------------------------------------ outside
BRICKS = ['#8a4a32', '#7a3e2c', '#965a3c', '#6c3a2a', '#a0643f', '#84503a']


# 0.4.843: a brick that runs on into the next block has one tone in every look, so that it is one brick there: each half had been given a tone of its own.
def brick(i, seed=80930, palette=BRICKS, mortar='#8b8578'):
    im = Image.new('RGBA', (16, 16)); rnd = random.Random(seed + i); same = random.Random(seed)
    for y in range(16):
        for x in range(16): dot(im, x, y, shade(mortar, rnd.randint(-4, 4)))
    middle = tuple(sum(rgb(c)[k] for c in palette) / len(palette) for k in range(3))
    for course in range(4):
        off = 0 if course % 2 == 0 else 4; through = same.choice(palette), same.randint(-4, 2)
        for b in range(-1, 3):
            x0 = b * 8 + off; base, k = through if off and b != 0 else (rnd.choice(palette), rnd.randint(-6, 3)); base = mix(base, middle, .3)
            for y in range(course * 4, course * 4 + 3):
                for x in range(max(0, x0), min(16, x0 + 7)): dot(im, x, y, shade(base, k + rnd.randint(-3, 3) + (4 if y % 4 == 0 else 0)))
    if i == 2 and palette is BRICKS: rect(im, 4, 4, 10, 6, '#7e3f2d', 3, seed)   # one burned darker than its neighbors
    if i == 3 and palette is BRICKS: im = worn(im, (3, 8), ('  +  ++ +  ', ' +##+#+#+ +', '+ #+##+ +  ', '   +  +    '), '#c9c0b2', .36)   # salt come through
    return im


FLAGS = ((-3, 2), (4, -2))
MOSS = {'m': rgb('#4f5638'), 'M': rgb('#56603c'), 'L': rgb('#626b42'), 'l': rgb('#6c7350')}
def flags(i, seed=80950):
    """The yard: concrete flags, four to a block. In further looks one has cracked, moss grows in a joint, or a corner has broken off."""
    im = Image.new('RGBA', (16, 16))
    for fy in range(2):
        for fx in range(2): rect(im, fx * 8, fy * 8, fx * 8 + 7, fy * 8 + 7, shade('#8c8982', FLAGS[fy][fx]), 4, seed + fx + fy * 3)
    for k in range(16):
        dot(im, 7, k, '#4e4c46'); dot(im, k, 7, '#4e4c46'); dot(im, 15, k, '#4e4c46'); dot(im, k, 15, '#4e4c46')
    if i == 1: im = tile_marks.drawn(im, (8, 0), ('     - ', '    =  ', '   =-  ', '   =   ', '  ==   ', ' =-    ', '-      '), {'=': -34, '-': -16})
    if i == 2: im = tile_marks.drawn(im, (8, 6), ('  l   ', 'mMLMm ', '    l '), MOSS)
    if i == 3: im = tile_marks.drawn(im, (3, 8), ('=###', ' =##', '  =#', '   -'), {'#': -17, '=': -36, '-': -18})
    if i == 4: im = tile_marks.drawn(im, (6, 1), (' m ', ' M ', 'lL ', ' M ', ' m '), MOSS)
    return im


# 0.4.843: what the clay holds, by look: a sign a pixel. Every block had held a stone, three broken bricks and four white crumbs, and they stood in rows.
RUBBLE = ((), ((5, 5), ('BB  ', 'bBBb', ' bb ')), ((8, 9), (' WW', 'WSS', 'SS ')), ((3, 10), ('TTTT ', ' SSTT')), ((10, 4), ('L  ', ' LL')))
def crawl_earth(i, seed=80970):
    """Under the house: damp clay. In further looks a piece of the builders' rubble lies in it."""
    im = canvas('#5a4734', seed, 4); rnd = random.Random(seed + 10)
    for n, (x, y) in enumerate(tile_marks.strewn(rnd, 20, 2.3)):
        k = -11 if n % 3 else 8
        for a in range(1 + n % 2): dot(im, x + a, y, shade(im.getpixel(((x + a) % 16, y)), k), wrap=True)
    if i: im = tile_marks.drawn(im, *RUBBLE[i], {'B': rgb('#74443a'), 'b': rgb('#643a2e'), 'W': rgb('#7e7a70'), 'S': rgb('#66625a'), 'T': rgb('#4e4c4e'), 'L': rgb('#857f6e')})
    return im


def far_wall(i, seed=80990):
    """The backs of the next street across the yards, at night: soot-dark brick."""
    return brick(i, seed, ['#2e2422', '#2a201e', '#32282a', '#282224'], '#3a3532')


def far_window(i, seed=81010):
    """A lit window across the yards: a curtain drawn, or a blind half down."""
    im = brick(0, seed + i, ['#2e2422', '#2a201e', '#32282a'], '#3a3532')
    rect(im, 3, 2, 12, 13, '#4a4640'); rect(im, 4, 3, 11, 12, '#e0ae62', 6, seed)
    if i == 0:
        for x in (4, 5, 10, 11):
            for y in range(3, 13): dot(im, x, y, '#8a5436' if x in (4, 11) else '#9e6644')
        for y in range(3, 13): dot(im, 7, y, '#c8904c')
    else:
        rect(im, 4, 3, 11, 7, '#d8c08a', 2, seed); line(im, 4, 7, 11, 7, '#a88a5a'); dot(im, 8, 8, '#a88a5a')
    for x in range(3, 13): dot(im, x, 7 if i == 0 else 8, '#4a4640') if i == 0 else None
    rect(im, 2, 14, 13, 14, '#5a5650')
    return im


def far_roof(i, seed=81030):
    im = canvas('#24262c', seed + i, 2)
    for y in range(16):
        for x in range(16):
            if y % 4 == 0: dot(im, x, y, '#16171b')
            elif (x + (y // 4) * 4) % 8 == 0: dot(im, x, y, '#1a1b20')
            elif y % 4 == 1: dot(im, x, y, '#30323a')
    if i == 1:
        for x in range(9, 12): dot(im, x, 7, '#1b1c21')   # a slate slipped a little
    return im


def night(i, seed=81050):
    """The night beyond the yards. In further looks one faint star."""
    im = canvas('#0b0e16', seed, 2)
    if i: dot(im, *((5, 4), (11, 10))[i - 1], '#2f323c')
    return im


# ------------------------------------------------------------------------------------------------ doors, plate, lights
def door(kind, half):
    """16 wide, the lower half and the upper; the knob on the right of the lower half's top."""
    if kind == 'door':      # an inside door, painted, four panels
        base, edge, lit = '#d8d0ba', '#b4aa92', '#eee8da'
        im = canvas(base, 81100 + half, 2)
        y0, y1 = (2, 13) if half == 0 else (3, 14)
        for x0, x1 in ((2, 6), (9, 13)):
            outline(im, x0, y0, x1, y1, edge, lit); rect(im, x0 + 1, y0 + 1, x1 - 1, y1 - 1, base, 1, 81102)
        if half == 0:
            rect(im, 12, 0, 13, 0, '#c8a24a'); dot(im, 12, 0, '#f0d88a'); dot(im, 13, 1, '#8a6a2a'); dot(im, 12, 1, '#7a6440')
            for x in range(1, 15): dot(im, x, 15, '#a89e86')
            for x, y in ((3, 15), (4, 14), (10, 15)): dot(im, x, y, '#9a9078')
        return im
    if kind == 'back_door':  # outside paint, two panels low, four lights high
        base, edge, lit = '#4c5a52', '#36423c', '#66746a'
        im = canvas(base, 81110 + half, 2)
        if half == 0:
            for x0, x1 in ((2, 6), (9, 13)): outline(im, x0, 3, x1, 14, edge, lit)
            rect(im, 12, 0, 13, 0, '#c8a24a'); dot(im, 13, 1, '#8a6a2a')
        else:
            rect(im, 2, 2, 13, 13, '#2e3a34')
            for x0, x1 in ((3, 7), (9, 12)):
                for y0, y1 in ((3, 7), (9, 12)):
                    rect(im, x0, y0, x1, y1, '#18202a'); dot(im, x0, y0, '#3a4a5a'); dot(im, x0 + 1, y0, '#2a3644')
            rect(im, 1, 14, 14, 15, '#3e4a44')
        return im
    if kind == 'gate':      # the yard gate: boards, two ledges and a brace, the latch
        im = Image.new('RGBA', (16, 16)); rnd = random.Random(81120 + half)
        for x in range(16):
            for y in range(16): dot(im, x, y, '#1e1812' if x % 4 == 3 else shade('#5e4a36', rnd.randint(-6, 6) + (x % 4 == 0) * 6))
        ly = 11 if half == 0 else 3
        rect(im, 0, ly, 15, ly + 2, '#6a543c', 3, 81121); line(im, 0, ly + 3, 15, ly + 3, '#3a2c20')
        if half == 0: line(im, 2, 10, 13, 0, '#6a543c'); line(im, 3, 10, 14, 0, '#4e3c2a')
        else: line(im, 2, 15, 13, 5, '#6a543c'); line(im, 3, 15, 14, 5, '#4e3c2a'); rect(im, 12, 13, 13, 14, '#2a2a2a'); dot(im, 11, 14, '#4a4a4a')
        return im
    # the outside toilet: painted boards, worn to the wood in places, a diamond cut high up
    im = Image.new('RGBA', (16, 16)); rnd = random.Random(81130 + half); f = smooth(81131 + half, 4)
    for x in range(16):
        for y in range(16):
            c = '#6e8064' if f(x, y) < .35 else '#8a6c4a'
            dot(im, x, y, '#2a3026' if x % 4 == 3 else shade(c, rnd.randint(-5, 5)))
    if half == 1:
        for k in range(3): line(im, 8 - k, 4 + k, 8 + k, 4 + k, '#141414'); line(im, 8 - k, 8 - k, 8 + k, 8 - k, '#141414')
        rect(im, 0, 12, 15, 13, '#5e6e56', 2, 81132)
    else:
        rect(im, 0, 2, 15, 3, '#5e6e56', 2, 81133); rect(im, 12, 0, 13, 1, '#2a2a2a')
    return im


def coal_plate():
    """The coal hole's cast-iron plate, round, set in a square of the yard's flags."""
    im = flags(0, 81150)
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5)
            if d < 6.6:
                c = '#3a3a3c'
                if d > 5.6: c = '#55555a' if (x + y) < 15 else '#26262a'
                elif 3.2 < d < 4.2: c = '#2c2c30'
                elif d < 1.2: c = '#4c4c50'
                elif d < 3.2 and (x + y) % 3 == 0: c = '#48484c'
                elif 4.2 <= d <= 5.6 and (int(math.degrees(math.atan2(y - 7.5, x - 7.5))) // 30) % 2 == 0: c = '#44444a'
                dot(im, x, y, shade(c, random.Random(x * 19 + y).randint(-3, 3)))
            elif d < 7.4: dot(im, x, y, '#2e2c28')
    for x, y in ((10, 4), (11, 5), (4, 10)): dot(im, x, y, '#6a4a32')
    return im


def grating():
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            if x % 4 in (0, 1) or y in (0, 15): dot(im, x, y, '#1e1e20' if x % 4 == 0 else '#2c2c30')
            else: dot(im, x, y, mix('#d8a860', '#8a6a44', abs(y - 7.5) / 9))
    return im


def iron_plain():
    im = canvas('#2c2c30', 81170, 3); grain(im, 81171, '#3a3a40', '#222226', 6); return im


def lampshade():
    im = canvas('#d8be84', 81180, 2)
    for y in range(16):
        for x in range(0, 16, 3): dot(im, x, y, '#c4a66c')
    for x in range(16): dot(im, x, 15, '#a8844c' if x % 2 else '#c09a5a'); dot(im, x, 0, '#c4a66c')
    return im


def shade_under():
    im = Image.new('RGBA', (16, 16), shade('#e8d29a', 0))
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5)
            dot(im, x, y, mix('#fff6d0', '#d8b874', min(1, d / 8)))
    for y in range(6, 10):
        for x in range(6, 10): dot(im, x, y, '#fffbe8')
    return im


def flex():
    im = canvas('#2a2624', 81190, 2); return im


def yard_light_glass():
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            dot(im, x, y, '#2e3032' if x % 5 == 0 or y % 5 == 0 else mix('#fff2c0', '#e8c878', abs(x - 7.5) / 8))
    return im


# ------------------------------------------------------------------------------------------------ the stain and the bulge
STAIN_COLS, STAIN_ROWS = 'abcdef', (1, 2, 3)        # columns x -5..0, rows y 4..6
STAIN_SOURCE = (3 * 16 + 8, 44)                       # just over the skirting, above the split pipe at x -2
STAIN_REACH = [0, 15, 30, 54]


def skirting_band(im, y0, wet=0.):
    """The skirting board along the foot of the wall, the bottom four pixels."""
    w = im.size[0]
    for x in range(w):
        for k, c in enumerate(('#f4efe2', '#e4ddcc', '#e0d8c6', '#b4ac98')): dot(im, x, y0 + k, shade(c, random.Random(x * 7 + k).randint(-2, 2)))


def stain_master(stage):
    """One stain across the bedroom's north wall, 96 by 48, from just over the skirting at the split, climbing more than it spreads."""
    im = tiled(bedroom_paper(0), 96, 48); skirting_band(im, 44)
    if stage == 0: return im
    px = im.load(); f = smooth(81300, 9); g = smooth(81301, 4); sx, sy = STAIN_SOURCE; r = STAIN_REACH[stage]
    dark = [0, .16, .28, .42][stage]
    for y in range(48):
        for x in range(96):
            d = math.hypot((x - sx) * 1.05, (y - sy) * .72) + f(x, y) * 7 + g(x, y) * 1.5
            c = px[x, y]; board = y >= 44
            if d < r:
                k = 1 - dark * (1 - .55 * d / r) * (.45 if board else 1)
                px[x, y] = (cl(c[0] * k), cl(c[1] * k * .95), cl(c[2] * k * .8), 255)
                for old in STAIN_REACH[1:stage]:   # the tide lines of where it stopped before
                    if old - .7 < d < old + .5 and not board: px[x, y] = mix(px[x, y], '#7a6040', .45)
            elif d < r + 1.3 and not board:
                px[x, y] = mix(c, '#7a5e3c', .6)
    if stage >= 2:   # runs down the paper from the wettest part
        rnd = random.Random(81302 + stage)
        for _ in range(3 * stage):
            x = sx + rnd.randint(-r // 2, r // 2); y0 = rnd.randint(14, 30)
            for y in range(y0, min(44, y0 + rnd.randint(4, 10))):
                if 0 <= x < 96: px[x, y] = shade(px[x, y], -12)
    return im


def stain_slice(stage, col, row):
    m = stain_master(stage) if stage not in _MASTERS else _MASTERS[stage]
    _MASTERS[stage] = m; c, r = STAIN_COLS.index(col), 3 - row
    return m.crop((c * 16, r * 16, c * 16 + 16, r * 16 + 16))


_MASTERS = {}

# The front room's ceiling: cells x -3, -2 (columns 0, 1) and z -5, -4, -3 (rows 0, 1, 2). Master pixel (wx, wz) is world
# x = -3 + wx/16, z = -5 + wz/16; the dome's lowest point is over the middle of (-3..-2, 3, -4).
SAG_CELLS = {'nw': (0, 0), 'ne': (1, 0), 'w': (0, 1), 'e': (1, 1), 'sw': (0, 2), 'se': (1, 2)}
SAG_CENTRE = (16, 24); SAG_R = (15, 21)
SAG_DEPTH = [0, 2, 5, 0]


def lath_patch(im, x0, y0, x1, y1, seed):
    """Laths seen through a hole: wet strips with dark gaps between."""
    rnd = random.Random(seed)
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            dot(im, x, y, '#140e0a' if y % 3 == 0 else shade('#6e5236', rnd.randint(-8, 6)))


def sag_master(stage):
    """32 by 48, seen from below. Rows run north to south."""
    im = tiled(plaster(0), 32, 48); px = im.load()
    if stage == 0: return im
    f = smooth(81400, 6); cx, cz = SAG_CENTRE
    reach = [0, .78, 1.0, 1.12][stage]; dark = [0, .17, .32, .4][stage]
    for z in range(48):
        for x in range(32):
            p = math.hypot((x + .5 - cx) / SAG_R[0], (z + .5 - cz) / SAG_R[1]) + f(x, z) * .1
            c = px[x, z]
            if p < reach:
                k = 1 - dark * (1 - .5 * p / reach)
                px[x, z] = (cl(c[0] * k * .98), cl(c[1] * k * .96), cl(c[2] * k * .9), 255)
                if stage >= 2 and abs(p - .78) < .05: px[x, z] = mix(px[x, z], '#9a8462', .4)
            elif p < reach + .08: px[x, z] = mix(c, '#a48e68', .5)
    if stage >= 2:   # cracks out from the middle
        rnd = random.Random(81401)
        for a in (20, 110, 200, 290, 340):
            x, z = cx, cz
            for k in range(14):
                x += math.cos(math.radians(a + rnd.randint(-25, 25))) * 1.0; z += math.sin(math.radians(a)) * 1.3
                if 0 <= x < 32 and 0 <= z < 48: px[int(x), int(z)] = shade(px[int(x), int(z)], -38)
    if stage == 3:   # burst: the plaster gone over the middle, laths showing, its torn edge
        for z in range(48):
            for x in range(32):
                p = math.hypot((x + .5 - cx) / 7.5, (z + .5 - cz) / 9.5) + f(x * 2, z * 2) * .25
                if p < 1: dot(im, x, z, '#140e0a' if z % 3 == 0 else shade('#6a4e34', random.Random(x * 3 + z * 5).randint(-8, 6)))
                elif p < 1.18: dot(im, x, z, shade(px[x, z], 20))
    return im


def sag_slice(stage, cell):
    key = ('sag', stage)
    if key not in _MASTERS: _MASTERS[key] = sag_master(stage)
    c, r = SAG_CELLS[cell]; m = _MASTERS[key]
    # Pixel (u, v) of a cell's down face lies at local x = u, z = 15 - v (the game maps a down face's v from the south edge).
    out = Image.new('RGBA', (16, 16))
    for v in range(16):
        for u in range(16): out.putpixel((u, v), m.getpixel((c * 16 + u, r * 16 + 15 - v)))
    return out


def rug_master():
    """The front room's hearth rug, 32 by 32: a border, a field and a medallion, fringed at its ends."""
    im = canvas('#c4ac7c', 81450, 3, (32, 32)); rnd = random.Random(81451)
    for y in range(32):
        for x in range(32):
            e = min(x, 31 - x, y - 1, 30 - y)
            if y in (0, 31): dot(im, x, y, '#e0d6bc' if x % 2 else (0, 0, 0, 0))
            elif e < 2: dot(im, x, y, shade('#6a2e2a', rnd.randint(-4, 4)))
            elif e == 2 or e == 4: dot(im, x, y, '#2e3a4e')
            elif e == 3: dot(im, x, y, '#b08a4e' if (x + y) % 2 else '#6a2e2a')
    for y in range(32):
        for x in range(32):
            d = abs(x - 15.5) / 7 + abs(y - 15.5) / 9
            if d < 1:
                dot(im, x, y, '#6a2e2a' if d > .78 else ('#2e3a4e' if d > .5 else ('#b08a4e' if d > .3 else '#6a2e2a')))
    for cx, cy in ((9, 8), (22, 8), (9, 23), (22, 23)):
        for dx, dy in ((0, 0), (1, 0), (0, 1), (-1, 0), (0, -1)): dot(im, cx + dx, cy + dy, '#5a6a44')
    return im


# ------------------------------------------------------------------------------------------------ fittings' surfaces
def wood(base, seed, light, dark, n=12, horizontal=True):
    im = canvas(base, seed, 3); grain(im, seed + 1, light, dark, n, horizontal); return im


def chrome():
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16): dot(im, x, y, ['#d8dcde', '#b8bcbe', '#9a9ea2', '#c4c8ca', '#eef0f0', '#a8acb0'][(x + y // 3) % 6])
    return im


def plain(base, seed, spread=2): return canvas(base, seed, spread)


def vinyl():
    im = canvas('#a84638', 81500, 2)
    for x in range(16): dot(im, x, 0, '#c0584a'); dot(im, x, 15, '#7a2e24')
    for x, y in ((3, 3), (4, 3), (5, 4), (10, 9), (11, 9)): dot(im, x, y, '#c46a5a')
    return im


def formica():
    im = canvas('#cfcfc0', 81510, 2); rnd = random.Random(81511)
    for _ in range(9):
        x, y = rnd.randrange(15), rnd.randrange(16); c = rnd.choice(('#a8b0a8', '#c0987a', '#8a9098'))
        dot(im, x, y, c); dot(im, x + 1, y + (1 if rnd.random() < .5 else -1), c, wrap=True)
    return im


def cooker_front():
    im = canvas('#e2dabc', 81520, 2)
    rect(im, 1, 1, 14, 2, '#1c1c1c'); rect(im, 1, 4, 14, 5, '#cfc6a6')
    for x in (3, 6, 9, 12): dot(im, x, 4, '#1a1a1a'); dot(im, x, 5, '#3a3a3a')
    outline(im, 1, 7, 14, 15, '#f0ead6', '#a8a088'); rect(im, 3, 8, 12, 8, '#b8bcbe'); dot(im, 3, 8, '#e8ecee')
    rect(im, 5, 10, 10, 13, '#3a3026'); outline(im, 5, 10, 10, 13, '#8a8a8a', '#5a5a5a')
    return im


def hob():
    im = canvas('#2a2a2a', 81530, 2)
    for cx, cy in ((4, 4), (11, 4), (4, 11), (11, 11)):
        for y in range(16):
            for x in range(16):
                d = math.hypot(x - cx, y - cy)
                if 1.5 < d < 2.6: dot(im, x, y, '#5c5c5c')
                elif d <= 1.5: dot(im, x, y, '#3e3e3e')
    for k in range(16): dot(im, 7, k, '#4a4a4a'); dot(im, k, 7, '#4a4a4a')
    return im


def grill_front():
    im = canvas('#e2dabc', 81540, 2); rect(im, 1, 3, 14, 9, '#1c1c1c'); rect(im, 2, 4, 13, 4, '#6a6a6a'); rect(im, 6, 11, 9, 11, '#b8bcbe')
    return im


def aluminium(): im = Image.new('RGBA', (16, 16)); [dot(im, x, y, ['#c4c6c2', '#a8aaa6', '#d8dad6', '#b6b8b4'][(x + y) // 2 % 4]) for y in range(16) for x in range(16)]; return im


def steel():
    im = canvas('#a6aaa9', 81550, 3)
    for y in range(0, 16, 2): [dot(im, x, y, shade(im.getpixel((x, y)), 6)) for x in range(16)]
    return im


def sink_top():
    im = steel()
    for y in range(2, 14):
        for x in range(1, 8):
            d = max(abs(x - 4) / 3.5, abs(y - 7.5) / 6)
            dot(im, x, y, mix('#5e6262', '#9a9e9e', d))
    dot(im, 4, 8, '#2a2a2a'); dot(im, 4, 7, '#3a3a3a')
    for y in range(2, 15):
        for x in range(9, 15):
            if (x + y) % 3 == 0: dot(im, x, y, '#888c8c')
    return im


def cupboard_front(base='#e0d8bc', seed=81560):
    im = canvas(base, seed, 2)
    for y in range(16): dot(im, 7, y, shade(base, -40)); dot(im, 8, y, shade(base, 14))
    outline(im, 1, 1, 6, 14, shade(base, 14), shade(base, -24)); outline(im, 9, 1, 14, 14, shade(base, 14), shade(base, -24))
    for y in (6, 7, 8): dot(im, 5, y, '#b8bcbe'); dot(im, 10, y, '#b8bcbe')
    return im


def candlewick(seed=81570):
    """The bedspread: tufted rows on white cotton."""
    im = canvas('#ece5d6', seed, 2)
    for y in range(16):
        for x in range(16):
            if (x + y) % 4 == 0 and (x - y) % 4 == 0: dot(im, x, y, '#d2c8b2'); dot(im, x + 1, y, '#f8f4ea', wrap=True)
            elif (x + y) % 8 == 2 and y % 2 == 0: dot(im, x, y, '#dcd3c0')
    return im


def pillow():
    im = canvas('#f2eee4', 81580, 2)
    for x in range(16): dot(im, x, 0, '#d8d2c4'); dot(im, x, 15, '#d8d2c4')
    for y in range(16): dot(im, 0, y, '#d8d2c4'); dot(im, 15, y, '#d8d2c4')
    line(im, 3, 6, 9, 8, '#e0dace')
    return im


def drawers_front(base='#8a643e', seed=81590):
    im = wood(base, seed, shade(base, 12), shade(base, -14), 10)
    for y0, y1 in ((1, 4), (6, 9), (11, 14)):
        outline(im, 1, y0, 14, y1, shade(base, 16), shade(base, -30))
        for x in (4, 11): dot(im, x, (y0 + y1) // 2, '#c8a048'); dot(im, x + 1, (y0 + y1) // 2, '#8a6a28')
    return im


def headboard():
    im = wood('#7e5634', 81600, '#94683e', '#5e3e24', 12)
    outline(im, 2, 2, 13, 13, '#9a7048', '#4e3420'); rect(im, 4, 4, 11, 11, '#8e6640', 2, 81601)
    for y in range(4, 12):
        for x in range(4, 12):
            if (x * 3 + y * 5) % 7 == 0: dot(im, x, y, '#a07850')
    return im


def moquette(seed=81610):
    im = canvas('#7e6a36', seed, 3); rnd = random.Random(seed)
    for _ in range(22): dot(im, rnd.randrange(16), rnd.randrange(16), rnd.choice(('#94804a', '#5e4e26', '#8a5a34')))
    return im


def cushion():
    im = moquette(81620)
    for x in range(16): dot(im, x, 0, '#5a4a24'); dot(im, x, 15, '#5a4a24')
    for y in range(16): dot(im, 0, y, '#5a4a24'); dot(im, 15, y, '#5a4a24')
    dot(im, 7, 7, '#4a3c1c'); dot(im, 8, 8, '#4a3c1c')
    return im


def fire_tiles():
    im = Image.new('RGBA', (16, 16)); rnd = random.Random(81630)
    for ty in range(4):
        for tx in range(4):
            base = rnd.choice(('#c6a676', '#b89666', '#cdb084', '#ae8a5c'))
            rect(im, tx * 4, ty * 4, tx * 4 + 3, ty * 4 + 3, base, 4, 81631 + tx + ty * 4)
            dot(im, tx * 4, ty * 4, shade(base, 20)); dot(im, tx * 4 + 3, ty * 4 + 3, shade(base, -24))
    return im


def fire_front():
    im = fire_tiles()
    rect(im, 3, 5, 12, 15, '#1c1816')
    for y in range(5, 8): [dot(im, x, y, '#b8bcbe') for x in range(4, 12) if y == 5]
    for x0 in (4, 7, 10):
        for y in range(7, 14): dot(im, x0, y, '#e6dccc' if y % 2 else '#c8bca8'); dot(im, x0 + 1, y, '#d8ccb8' if y % 2 else '#b4a894')
    for x in range(4, 12): dot(im, x, 14, '#8a8a8a'); dot(im, x, 6, '#2a2624')
    return im


def hearth():
    im = Image.new('RGBA', (16, 16)); rnd = random.Random(81640)
    for ty in range(2):
        for tx in range(2):
            base = '#8a4a34' if (tx + ty) % 2 else '#6e3a2a'; rect(im, tx * 8, ty * 8, tx * 8 + 7, ty * 8 + 7, base, 4, 81641 + tx + ty)
    for k in range(16): dot(im, 7, k, '#3a2a22'); dot(im, k, 7, '#3a2a22')
    return im


def clock():
    im = wood('#4e2c1e', 81650, '#64402a', '#3a1e12', 6)
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5)
            if d < 5: dot(im, x, y, '#ece4cc')
            elif d < 6: dot(im, x, y, '#b89848')
    line(im, 8, 8, 8, 4, '#1a1a1a'); line(im, 8, 8, 11, 9, '#1a1a1a')
    for a in range(0, 360, 30): dot(im, round(7.5 + 4.2 * math.cos(math.radians(a))), round(7.5 + 4.2 * math.sin(math.radians(a))), '#5a5a5a')
    return im


def picture(i):
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            if i == 0:   # hills and a lake under a pale sky
                c = mix('#a8bcc8', '#d8d4c0', y / 7) if y < 7 else ('#6a7e4e' if y < 11 else ('#7894a0' if y < 13 else '#5a6a40'))
                if 6 <= y <= 8 and abs(x - 11) < (9 - y) * 2: c = '#5e6e48'
            else:        # a ship under sail at evening
                c = mix('#d8b888', '#c89a6a', y / 9) if y < 9 else mix('#46627a', '#2e4a60', (y - 9) / 6)
            dot(im, x, y, c)
    if i == 1:
        rect(im, 6, 4, 9, 8, '#ece4d0'); line(im, 8, 2, 8, 9, '#3a2a1e'); rect(im, 5, 9, 11, 10, '#3a2a1e')
    for k in range(16):
        for c, p in (('#c8a450', (k, 0)), ('#c8a450', (0, k)), ('#7a5e28', (k, 15)), ('#7a5e28', (15, k))): dot(im, *p, c)
        dot(im, k, 1, '#9a7a38') if 0 < k < 15 else None; dot(im, 1, k, '#9a7a38') if 0 < k < 15 else None
    return im


def gilt(): im = canvas('#b89444', 81660, 6); return im


def glass(kind):
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            if kind == 'night': c = '#18202c' if (x - y) % 11 not in (0, 1) else '#2a3646'
            elif kind == 'lit': c = mix('#f0c070', '#c88a48', abs(x - 7.5) / 8)
            else: c = mix('#f0d090', '#d8a860', abs(x - 7.5) / 8)
            dot(im, x, y, c)
    if kind == 'lit':     # the curtains drawn, seen from the yard
        for y in range(16): dot(im, 7, y, '#ffe0a0'); dot(im, 3, y, '#b07040'); dot(im, 12, y, '#b07040')
    if kind == 'kitchen':  # a cafe curtain across the lower half
        for y in range(9, 16):
            for x in range(16): dot(im, x, y, '#e8dcc0' if (x + y) % 2 else '#d8c8a0')
        for x in range(16): dot(im, x, 9, '#8a8a8a')
    for k in range(16): dot(im, 7, k, '#4a4a48') if kind != 'lit' else None; dot(im, k, 7, '#4a4a48') if kind != 'lit' else None
    return im


def net():
    """Net curtain: thin cloth one sees the night through, hanging in folds, a closer weave along its head and its scalloped foot."""
    im = clear()
    for x in range(16):
        fold, thick = [('#f4f2ea', 150), ('#e2dfd4', 126), ('#cfccc0', 108), ('#e6e3d8', 132)][x % 4]
        foot = 15 - (x % 4 in (1, 2))
        for y in range(foot + 1):
            c = tuple(int(fold[i:i + 2], 16) for i in (1, 3, 5))
            hem = y == 0 or y >= foot - 1
            sprig = not hem and (x % 8, y % 6) in ((2, 3), (6, 0))
            im.putpixel((x, y), (*c, 226 if hem else thick + 60 if sprig else thick))
    return im


def curtain(seed=81670):
    im = canvas('#7a4e48', seed, 2)
    for x in range(16):
        k = [-14, -4, 8, 2][x % 4]
        for y in range(16): dot(im, x, y, shade(im.getpixel((x, y)), k))
    for y in range(2, 16, 5):
        for x in range(16):
            if (x + y) % 5 == 0: dot(im, x, y, '#a07060')
    return im


def sash(): return canvas('#e8e4d8', 81680, 2)


def stone_sill(): return canvas('#a8a49a', 81690, 4)


def porcelain():
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16): dot(im, x, y, mix('#f6f5ef', '#d6d4cc', abs(x - 5) / 14 + y / 40))
    return im


def toilet_bowl():
    im = porcelain()
    for y in range(16):
        for x in range(16):
            d = math.hypot((x - 7.5) / 6, (y - 8) / 7)
            if d < .62: dot(im, x, y, '#8aa0a8' if d < .35 else '#b6c2c4')
            elif d < .9: dot(im, x, y, '#c8c8c0')
    return im


def cistern_front():
    im = canvas('#3e4448', 81700, 3); outline(im, 1, 2, 14, 13, '#5a6064', '#2a2e30')
    for x in range(3, 13, 3): rect(im, x, 5, x + 1, 10, '#4c5256')
    return im


def chain_tex():
    im = clear()
    for y in range(16):
        if y % 3 != 2: dot(im, 7, y, '#a8aaa6'); dot(im, 8, y, '#8a8c88')
        else: dot(im, 7, y, '#6e706c')
    return im


def bath_inside():
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16): dot(im, x, y, mix('#f2f1ea', '#d8d6cc', abs(x - 7.5) / 9))
    for x in range(16): dot(im, x, 5, '#c4c0b0')
    return im


def bath_panel():
    im = canvas('#e6e2d4', 81710, 2)
    for x0, x1 in ((1, 6), (9, 14)): outline(im, x0, 2, x1, 13, '#f6f2e6', '#b8b2a0')
    return im


def mirror():
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16): dot(im, x, y, '#d8e2e4' if (x + y) % 9 in (0, 1) else mix('#a8b8c0', '#8898a2', y / 16))
    outline(im, 0, 0, 15, 15, '#f2f2ee', '#c0c0b8')
    return im


def towel(kind):
    base = {'dry': '#e6dfca', 'damp': '#bcc2bc', 'wrung': '#a8b0ac'}[kind]
    im = canvas(base, 81720 + len(kind), 3)
    if kind == 'wrung':
        for y in range(16):
            for x in range(16):
                if (x + y * 2) % 5 == 0: dot(im, x, y, shade(base, -26))
                elif (x + y * 2) % 5 == 1: dot(im, x, y, shade(base, 14))
    else:
        for y in (2, 3, 12, 13): [dot(im, x, y, shade('#6a7c98', -20 if kind == 'damp' else 0)) for x in range(16)]
        if kind == 'damp':
            f = smooth(81725, 4)
            for y in range(16):
                for x in range(16):
                    if f(x, y) > .2: dot(im, x, y, shade(im.getpixel((x, y)), -14))
    return im


def galvanized():
    im = canvas('#9ea29c', 81730, 4); rnd = random.Random(81731)
    for y in range(0, 16, 4): [dot(im, x, y, '#7c807a') for x in range(16)]
    for y in range(1, 16, 4): [dot(im, x, y, '#b6bab4') for x in range(16)]
    for _ in range(8): dot(im, rnd.randrange(16), rnd.randrange(16), '#c2c6c0')
    return im


def dustbin_lid():
    im = galvanized()
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5)
            if 3 < d < 3.8 or 6 < d < 6.8: dot(im, x, y, '#7c807a')
    return im


def copper():
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16): dot(im, x, y, ['#d08a52', '#b8743e', '#9a5e30', '#c47e46', '#e4a26a', '#a8683a'][(x + y // 4) % 6])
    return im


def iron_shaded():
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16): dot(im, x, y, ['#6e7072', '#5a5c5e', '#4a4c4e', '#64666a', '#7c7e80', '#525456'][(x + y // 4) % 6])
    return im


def lagging():
    im = canvas('#a84a3a', 81740, 3)
    for x in range(0, 16, 4): [dot(im, x, y, '#7a3226') for y in range(16)]
    for x in range(2, 16, 4): [dot(im, x, y, '#c05e4c') for y in range(16)]
    for y in (5, 6): [dot(im, x, y, '#d8cca8') for x in range(16)]
    return im


def linen(seed):
    im = canvas('#ebe4d2', seed, 2)
    for y in range(0, 16, 3): [dot(im, x, y, '#cfc6b0') for x in range(16)]
    if seed % 2: [dot(im, x, 7, '#8a98ac') for x in range(16)]
    return im


def cardboard():
    im = canvas('#b08e5c', 81750, 4); grain(im, 81751, '#bc9c6a', '#9a7a4a', 6)
    for x in range(16): dot(im, x, 7, '#c8b07a'); dot(im, x, 8, '#d0b888')
    return im


def suitcase():
    im = canvas('#6a4632', 81760, 3)
    for y in range(16): dot(im, 4, y, '#3e2a1e'); dot(im, 11, y, '#3e2a1e')
    for x in (2, 13): dot(im, x, 1, '#c8a048')
    outline(im, 0, 0, 15, 15, '#82583e', '#4a3224')
    return im


def washing(kind):
    if kind == 'shirt':
        im = canvas('#e6e8e4', 81770, 2)
        for y in range(16): dot(im, 7, y, '#c8ccc8')
        for y in range(3, 16, 3): dot(im, 8, y, '#a8aca8')
        for x in range(4, 12): dot(im, x, 0, '#d0d4d0')
        return im
    if kind == 'towel':
        im = canvas('#c8b898', 81771, 3)
        for y in range(16): [dot(im, x, y, '#8a5a48') for x in range(16) if y in (3, 4, 11, 12)]
        return im
    im = canvas('#ecebe4', 81772, 2)
    for x in range(16): dot(im, x, 0, '#d8d6cc')
    return im


def meter_front():
    im = canvas('#6e7a68', 81780, 3)
    rect(im, 2, 3, 13, 8, '#1c1c1c')
    for cx in (4, 7, 10, 13):
        dot(im, cx - 1, 5, '#e8e4d8'); dot(im, cx - 1, 6, '#e8e4d8'); dot(im, cx, 5, '#e8e4d8'); dot(im, cx, 6, '#c8c4b8')
    rect(im, 5, 11, 10, 12, '#c8a048'); outline(im, 0, 0, 15, 15, '#82907c', '#4a5446')
    return im


def vac_bag():
    im = canvas('#b4a888', 81790, 3)
    for y in range(16):
        for x in range(16):
            if x % 5 == 0 or y % 5 == 0: dot(im, x, y, '#8a5a48')
    return im


def baluster():
    im = canvas('#e8e4d8', 81800, 2)
    for y in (3, 4, 11, 12): [dot(im, x, y, '#c8c2b2') for x in range(16)]
    return im


def rope(): im = canvas('#c8c0a6', 81810, 4); [dot(im, x, y, '#a8a088') for y in range(16) for x in range(16) if (x + y) % 3 == 0]; return im


def joist():
    im = canvas('#7a6248', 81820, 4); grain(im, 81821, '#8e7456', '#5e4a34', 14)
    for y in range(16):
        if y % 7 == 3: [dot(im, x, y, '#6a5440') for x in range(16) if x % 2]
    return im


def lead():
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16): dot(im, x, y, ['#7a7e82', '#6a6e72', '#5c6064', '#868a8e'][(y + x // 6) % 4])
    return im


def low_plaster():
    """The landing's ceiling come down: plaster split and sagging between the laths, wet through."""
    im = plaster(1); px = im.load(); f = smooth(81830, 4)
    for y in range(16):
        for x in range(16):
            r, g, b, a = px[x, y]; px[x, y] = (cl(r * .78), cl(g * .76), cl(b * .7), a)
            if f(x, y) > .35: lath_patch(im, x, y, x, y, 81831 + x + y)
    for x in range(16): dot(im, x, 7, '#8a7e6a') if x % 5 else None
    return im


def lath_top():
    im = Image.new('RGBA', (16, 16))
    lath_patch(im, 0, 0, 15, 15, 81840)
    return im


def plaster_chunk():
    im = canvas('#cfc8b8', 81850, 6); f = smooth(81851, 3)
    for y in range(16):
        for x in range(16):
            if f(x, y) > .1: dot(im, x, y, '#a8a290')
    return im


def lath():
    im = canvas('#7a5a3a', 81860, 4); grain(im, 81861, '#8a6a48', '#5a4028', 8); return im


def crockery():
    im = canvas('#ece8dc', 81870, 2)
    for k in range(16): dot(im, k, 0, '#3c5a7a'); dot(im, k, 15, '#3c5a7a'); dot(im, 0, k, '#3c5a7a'); dot(im, 15, k, '#3c5a7a')
    for k in range(2, 14): dot(im, k, 2, '#9aaabc'); dot(im, k, 13, '#9aaabc'); dot(im, 2, k, '#9aaabc'); dot(im, 13, k, '#9aaabc')
    return im


def pie():
    im = canvas('#c8964e', 81880, 4)
    for x in range(16):
        for y in range(16):
            if (x * 2 + y) % 7 == 0: dot(im, x, y, '#a87436')
    for x, y in ((7, 7), (8, 8), (7, 8), (8, 7)): dot(im, x, y, '#5a3418')
    return im


def dish(): im = canvas('#8a5a2a', 81890, 3); [dot(im, x, 1, '#b07a42') for x in range(16)]; return im


def tray():
    im = canvas('#7a5232', 81900, 3); grain(im, 81901, '#8e6440', '#5c3c22', 10)
    outline(im, 0, 0, 15, 15, '#a07048', '#4a301c'); outline(im, 1, 1, 14, 14, '#5c3c22', '#906440')
    return im


def calendar():
    im = canvas('#f0ece0', 81910, 1)
    for y in range(1, 7):
        for x in range(1, 15): dot(im, x, y, mix('#9ab4c4', '#7a9a5a', y / 7) if y < 5 else '#6a8a4a')
    rect(im, 6, 3, 9, 5, '#c8b8a0'); line(im, 6, 3, 9, 2, '#8a4a3a')
    for y in range(8, 15, 2):
        for x in range(2, 14, 2): dot(im, x, y, '#5a5a5a' if (x + y) % 7 else '#a83a3a')
    dot(im, 7, 0, '#6a6a6a')
    return im


def stand_front():
    im = wood('#86603a', 81920, '#9a7048', '#62442a', 10)
    outline(im, 1, 1, 14, 4, '#a07a50', '#4e341e'); dot(im, 7, 2, '#c8a048'); dot(im, 8, 2, '#8a6a28')
    outline(im, 1, 6, 8, 14, '#a07a50', '#4e341e'); outline(im, 10, 6, 14, 14, '#a07a50', '#4e341e')
    rect(im, 11, 7, 13, 13, '#2a1e14')
    return im


def photo():
    im = canvas('#c8a848', 81930, 3); rect(im, 2, 2, 13, 13, '#d8d0c0')
    rect(im, 4, 5, 6, 12, '#4a4040'); dot(im, 5, 4, '#8a7060'); rect(im, 9, 6, 11, 12, '#5a5050'); dot(im, 10, 5, '#8a7060')
    return im


def nightstand_front():
    im = wood('#7e5634', 81940, '#94683e', '#5e3e24', 8)
    outline(im, 1, 1, 14, 4, '#9a7048', '#4e3420'); dot(im, 7, 2, '#c8a048')
    outline(im, 1, 6, 14, 14, '#9a7048', '#4e3420'); dot(im, 12, 10, '#c8a048')
    return im


def mat(docket):
    im = Image.new('RGBA', (16, 16), '#8a6a3e')
    for y in range(0, 16, 2): line(im, 0, y, 15, y, '#7a5c33')
    outline(im, 0, 0, 15, 15, '#5a4428', '#5a4428')
    if docket:
        rect(im, 4, 3, 11, 12, '#ece6d4'); line(im, 5, 5, 10, 5, '#5a5a6a'); line(im, 5, 7, 9, 7, '#5a5a6a')
        line(im, 5, 9, 10, 9, '#5a5a6a'); line(im, 4, 3, 11, 3, '#c8a0a0')
    return im


def bristle():
    im = Image.new('RGBA', (16, 16), '#b89a5a')
    for x in range(0, 16, 2): line(im, x, 0, x, 15, '#9c7f45')
    return im


def water(seed, alpha=150):
    im = Image.new('RGBA', (16, 16), (88, 106, 118, alpha)); rnd = random.Random(seed)
    for _ in range(4):
        x, y, w = rnd.randrange(12), rnd.randrange(16), rnd.randint(3, 6)
        for k in range(w): dot(im, x + k, y, (160, 178, 188, alpha))
    return im


def skirting_board_tex():
    im = canvas('#e8e2d2', 81950, 2)
    for x in range(16): dot(im, x, 0, '#f6f2e6'); dot(im, x, 1, '#d8d0bc')
    return im


def skirting(state):
    """The skirting cell over the split pipe, drawn over the stain: damp over the board while it is on, wetter once it is off."""
    wet, dry = stain_slice(3, 'd', 1), stain_slice(0, 'd', 1)
    if state == 'on':   # a fresh damp patch just over the board, dry at the cell's edges whatever the wall is doing
        im = dry.copy(); f = smooth(81310, 3)
        for y in range(16):
            for x in range(16):
                d = math.hypot((x - 7.5) * 1.1, (y - 12) * .8) + f(x, y) * 1.5
                if d < 5.5: im.putpixel((x, y), mix(dry.getpixel((x, y)), wet.getpixel((x, y)), min(1, (5.5 - d) / 3)))
                elif d < 6.4 and y < 12: im.putpixel((x, y), mix(dry.getpixel((x, y)), '#7a5e3c', .5))
        return im
    im = wet
    rect(im, 0, 11, 15, 15, '#3a332c'); line(im, 0, 11, 15, 11, '#8a7f6c')
    rect(im, 0, 13, 15, 14, '#b0703f'); line(im, 0, 13, 15, 13, '#cf8d57')
    if state == 'off':
        line(im, 7, 13, 9, 14, '#2a1a10'); dot(im, 8, 15, '#7f9bb0'); dot(im, 6, 15, '#7f9bb0'); dot(im, 8, 12, '#9ab4c4')
    else:
        rect(im, 4, 12, 11, 15, '#c4cac4')
        for x in (5, 7, 9): line(im, x, 12, x + 1, 15, '#9ea6a2')
    return im


def landing_board(state):
    im = stair_carpet(0) if state == 'carpet' else boards(0)
    if state == 'carpet': return im
    rect(im, 0, 5, 15, 10, '#1f1a16'); rect(im, 0, 7, 15, 8, '#b0703f'); line(im, 0, 7, 15, 7, '#cf8d57')
    rect(im, 0, 4, 15, 4, '#2e2420')
    if state == 'lifted':
        for y in range(5, 11):
            for x in range(16):
                if math.hypot(x - 7.5, y - 7.5) < 2.6: dot(im, x, y, '#a8302a')
        dot(im, 7, 7, '#7e231f'); dot(im, 8, 8, '#7e231f'); dot(im, 3, 9, '#7f9bb0'); dot(im, 12, 9, '#7f9bb0')
    else:
        for y in range(5, 11):
            for x in range(16):
                if math.hypot(x - 7.5, y - 7.5) < 2.6: dot(im, x, y, '#a8302a')
        line(im, 7, 5, 8, 10, '#7e231f')
    return im


def tea_towel_item():
    im = clear()
    for y in range(3, 14):
        for x in range(2, 14):
            c = '#e8e4d8' if (x // 2 + y // 2) % 2 else '#b8c4cc'
            if (x // 2) % 2 and (y // 2) % 2: c = '#8a9cac'
            dot(im, x, y, c)
    for x in range(2, 14): dot(im, x, 13, '#9a9890'); dot(im, x, 3, '#f4f2ea')
    for y in range(3, 14): dot(im, 13, y, '#9a9890')
    line(im, 2, 8, 13, 8, '#a8a8a0')
    return im


def broom_item():
    im = clear()
    for k in range(10): dot(im, 4 + k, 11 - k, '#8a643e'); dot(im, 5 + k, 11 - k, '#6a4a2a') if k < 9 else None
    for x, y in ((1, 12), (2, 11), (3, 12), (2, 13), (3, 13), (4, 13), (1, 14), (2, 14), (3, 14), (4, 12), (0, 13), (0, 14), (2, 15), (1, 15)):
        dot(im, x, y, '#b89a5a')
    for x, y in ((1, 13), (3, 15), (0, 15)): dot(im, x, y, '#9c7f45')
    dot(im, 3, 11, '#3a2a1a'); dot(im, 4, 12, '#3a2a1a')
    return im


# ------------------------------------------------------------------------------------------------ every texture
MATERIAL_VARIANTS = {'paper': 4, 'bedroom_paper': 4, 'bedroom_foot': 2, 'kitchen_paper': 3, 'bath_tile': 4, 'plaster': 4, 'boards': 5, 'lino': 3,
                     'bedroom_carpet': 3, 'bath_lino': 3, 'stair_carpet': 3, 'brick': 5, 'flags': 5, 'crawl_earth': 5, 'far_wall': 3,
                     'far_window': 2, 'far_roof': 2, 'night': 3}
DRAW = {'paper': paper, 'bedroom_paper': bedroom_paper, 'bedroom_foot': bedroom_foot, 'kitchen_paper': kitchen_paper, 'bath_tile': bath_tile, 'plaster': plaster,
        'boards': boards, 'lino': lino, 'bedroom_carpet': bedroom_carpet, 'bath_lino': bath_lino, 'stair_carpet': stair_carpet,
        'brick': brick, 'flags': flags, 'crawl_earth': crawl_earth, 'far_wall': far_wall, 'far_window': far_window,
        'far_roof': far_roof, 'night': night}
LETTERS = 'abcde'


def textures():
    TEXTURES.clear(); _MASTERS.clear()
    for name, n in MATERIAL_VARIANTS.items():
        for i in range(n): put(f'{name}_{LETTERS[i]}', DRAW[name](i))
    for i in range(2): put(f'boards_under_{LETTERS[i]}', boards_under(i))
    for i in range(3):
        put(f'tread_{LETTERS[i]}', tread(i)); put(f'tread_wet_{LETTERS[i]}', tread(i, True))
        put(f'riser_{LETTERS[i]}', stair_carpet(i)); put(f'riser_wet_{LETTERS[i]}', stair_carpet(i, True))
    put('string', plain('#e6e0d0', 81960))
    for kind in ('door', 'back_door', 'gate', 'privy_door'):
        put(f'{kind}_lower', door(kind, 0)); put(f'{kind}_upper', door(kind, 1))
    put('coal_plate', coal_plate()); put('grating', grating()); put('iron_plain', iron_plain())
    put('lampshade', lampshade()); put('shade_under', shade_under()); put('flex', flex()); put('yard_light', yard_light_glass())
    for stage in range(4):
        for col in STAIN_COLS:
            for row in STAIN_ROWS:
                put(f'stain_{col}{row}_{stage}', stain_slice(stage, col, row))
        for cell in SAG_CELLS: put(f'sag_{cell}_{stage}', sag_slice(stage, cell))
        put(f'wall_wet_{stage}', wall_wet(stage)); put(f'ceiling_wet_{stage}', ceiling_wet(stage))
    for state in ('on', 'off', 'towel'): put(f'skirting_{state}', skirting(state))
    rug = rug_master()
    for q, (x, y) in enumerate(((0, 0), (16, 0), (0, 16), (16, 16))): put(f'rug_{q}', rug.crop((x, y, x + 16, y + 16)))
    put('rug_edge', plain('#6a2e2a', 81970, 4))
    put('damp_side', ceiling_wet(2))
    for state in ('carpet', 'lifted', 'turned'): put(f'board_{state}', landing_board(state))
    put('mat', mat(False)); put('mat_docket', mat(True)); put('bristle', bristle())
    put('water_a', water(81980)); put('water_b', water(81981)); put('water_deep_a', water(81982, 190)); put('water_deep_b', water(81983, 190))
    put('copper', copper()); put('iron', iron_shaded()); put('red', plain('#a8302a', 81990, 6)); put('towel', towel('dry'))
    put('towel_damp', towel('damp')); put('towel_wrung', towel('wrung'))
    put('tray', tray()); put('crockery', crockery()); put('pie', pie()); put('dish', dish())
    put('wood_oak', wood('#8a643e', 82000, '#9e7448', '#6a4a2a')); put('wood_dark', wood('#4e2c1e', 82001, '#64402a', '#3a1e12'))
    put('wood_pale', wood('#b89a70', 82002, '#c8aa80', '#a08058')); put('wood_painted', plain('#e0d8bc', 82003))
    put('chrome', chrome()); put('vinyl', vinyl()); put('formica', formica()); put('enamel_white', plain('#ebe9e2', 82004, 1))
    put('enamel_cream', plain('#e2dabc', 82005)); put('cooker_front', cooker_front()); put('hob', hob()); put('grill_front', grill_front())
    put('aluminium', aluminium()); put('plastic_black', plain('#1e1e1e', 82006)); put('steel', steel()); put('sink_top', sink_top())
    put('sink_cupboard', cupboard_front()); put('wall_cupboard', cupboard_front('#e4dcc2', 82007)); put('calendar', calendar())
    put('candlewick', candlewick()); put('pillow', pillow()); put('headboard', headboard()); put('drawers_front', drawers_front())
    put('nightstand_front', nightstand_front()); put('photo', photo()); put('brass', plain('#c8a048', 82008, 8))
    put('coat', plain('#4a4a52', 82009, 3)); put('moquette', moquette()); put('cushion', cushion())
    put('fire_tiles', fire_tiles()); put('fire_front', fire_front()); put('hearth', hearth()); put('clock', clock())
    put('picture_a', picture(0)); put('picture_b', picture(1)); put('gilt', gilt())
    put('glass_night', glass('night')); put('glass_lit', glass('lit')); put('glass_kitchen', glass('kitchen')); put('net', net())
    put('curtain', curtain()); put('sash', sash()); put('stone_sill', stone_sill())
    put('porcelain', porcelain()); put('toilet_bowl', toilet_bowl()); put('cistern', cistern_front()); put('chain', chain_tex())
    put('bath_inside', bath_inside()); put('bath_panel', bath_panel()); put('mirror', mirror())
    put('galvanized', galvanized()); put('dustbin_lid', dustbin_lid()); put('lagging', lagging())
    put('linen_a', linen(82010)); put('linen_b', linen(82011)); put('cardboard', cardboard()); put('suitcase', suitcase())
    put('washing_shirt', washing('shirt')); put('washing_towel', washing('towel')); put('washing_sheet', washing('sheet'))
    put('meter', meter_front()); put('meter_paint', plain('#6e7a68', 82012, 3)); put('vac_bag', vac_bag())
    put('vac_base', plain('#7a3a30', 82013, 3)); put('baluster', baluster()); put('rope', rope()); put('joist', joist())
    put('lead', lead()); put('low_plaster', low_plaster()); put('lath_top', lath_top()); put('plaster_chunk', plaster_chunk())
    put('lath', lath()); put('stand_front', stand_front()); put('skirting_board', skirting_board_tex()); put('glass', plain('#c8dcd8', 82014, 4))
    out = dict(TEXTURES)
    out['item/repair_visit/tea_towel'] = tea_towel_item(); out['item/repair_visit/broom'] = broom_item()
    return out


def wall_wet(stage):
    """The bedroom paper wet all over to a stage, for a wall cell that is not part of the drawn stain."""
    im = bedroom_paper(0); px = im.load(); k = [1, .9, .8, .68][stage]
    for y in range(16):
        for x in range(16): r, g, b, a = px[x, y]; px[x, y] = (cl(r * k), cl(g * k * .96), cl(b * k * .84), a)
    return im


def ceiling_wet(stage):
    im = plaster(0); px = im.load(); k = [1, .88, .76, .68][stage]
    for y in range(16):
        for x in range(16): r, g, b, a = px[x, y]; px[x, y] = (cl(r * k), cl(g * k * .98), cl(b * k * .92), a)
    return im


# ------------------------------------------------------------------------------------------------ models
SIDES = ('north', 'south', 'east', 'west')
ALL = SIDES + ('up', 'down')


def auto_uv(f, a, b):
    x0, y0, z0 = a; x1, y1, z1 = b
    return {'down': [x0, 16 - z1, x1, 16 - z0], 'up': [x0, z0, x1, z1], 'north': [16 - x1, 16 - y1, 16 - x0, 16 - y0],
            'south': [x0, 16 - y1, x1, 16 - y0], 'west': [z0, 16 - y1, z1, 16 - y0], 'east': [16 - z1, 16 - y1, 16 - z0, 16 - y0]}[f]


def fit(a, b):
    if b - a >= 16: return 0, 16
    if a < 0: s = math.ceil(-a / 16) * 16; a, b = a + s, b + s
    if b > 16: s = math.ceil((b - 16) / 16) * 16; a, b = a - s, b - s
    return a, b


def uv_of(f, a, b):
    u0, v0, u1, v1 = auto_uv(f, a, b); u0, u1 = fit(u0, u1); v0, v1 = fit(v0, v1)
    return [round(u0, 4) + 0, round(v0, 4) + 0, round(u1, 4) + 0, round(v1, 4) + 0]


def el(a, b, faces, rot=None, uv=None):
    """A piece; faces maps a face to its texture key (or a texture key for all six); each face's uv is where it lies, unless given."""
    a, b = list(a), list(b)
    if isinstance(faces, str): faces = {f: faces for f in ALL}
    uv = uv or {}
    e = {'from': a, 'to': b, 'faces': {f: {'texture': '#' + t, 'uv': uv.get(f) or uv_of(f, a, b)} for f, t in faces.items() if t}}
    if rot: e['rotation'] = rot
    return e


def but(t, **over):
    d = {f: t for f in ALL}; d.update(over); return d


def full(**faces): return {'from': [0, 0, 0], 'to': [16, 16, 16], 'faces': {f: {'texture': '#' + t, 'uv': [0, 0, 16, 16]} for f, t in faces.items()}}


def model(tex_, elements, translucent=False, particle=None):
    t = {k: (v if ':' in v else NS + (v if v.startswith('block/') else T + v)) for k, v in tex_.items()}
    t['particle'] = (t.get(particle) or NS + T + particle) if particle else next(iter(t.values()))
    return {'parent': 'minecraft:block/block', 'render_type': 'minecraft:translucent' if translucent else 'minecraft:cutout',
            'textures': t, 'elements': elements}


def auto(elements, translucent=False, particle=None):
    """A model whose texture keys are the texture names themselves."""
    keys = []
    for e in elements:
        for f in e['faces'].values():
            k = f['texture'][1:]
            if k not in keys: keys.append(k)
    return model({k: k for k in keys}, elements, translucent, particle)


def plates(y):
    """Two places laid and a pie dish between them, on a surface at y."""
    return [el([2, y, 4], [7, y + .5, 9], but('crockery')), el([9, y, 7], [14, y + .5, 12], but('crockery')),
            el([6, y, 10], [10, y + 2, 14], but('dish', up='pie'))]


def dome(cell, stage):
    """The hanging pieces of one cell of the front room's bulge: layers a pixel deep, each smaller, clipped to the cell."""
    c, r = SAG_CELLS[cell]; out = []; d = SAG_DEPTH[stage]; tex = f'sag_{cell}_{stage}'
    cx, cz = SAG_CENTRE
    for k in range(1, d + 1):
        rho = math.sqrt(max(0, 1 - (k - .5) / d)); ax, az = SAG_R[0] * rho * .92, SAG_R[1] * rho * .92
        rects = [(cx - ax * .62, cz - az, cx + ax * .62, cz + az), (cx - ax, cz - az * .62, cx - ax * .62, cz + az * .62),
                 (cx + ax * .62, cz - az * .62, cx + ax, cz + az * .62)]
        for x0, z0, x1, z1 in rects:
            x0, x1 = max(x0, c * 16), min(x1, c * 16 + 16); z0, z1 = max(z0, r * 16), min(z1, r * 16 + 16)
            if x1 - x0 < .5 or z1 - z0 < .5: continue
            lx0, lx1, lz0, lz1 = [round(v * 2) / 2 for v in (x0 - c * 16, x1 - c * 16, z0 - r * 16, z1 - r * 16)]
            if lx1 - lx0 < .5 or lz1 - lz0 < .5: continue
            faces = {'down': tex}
            for f, edge in (('west', lx0 > 0), ('east', lx1 < 16), ('north', lz0 > 0), ('south', lz1 < 16)):
                if edge: faces[f] = 'damp_side'
            out.append(el([lx0, -k, lz0], [lx1, -(k - 1), lz1], faces))
    return out


def burst_flaps(cell):
    """The burst ceiling's plaster hanging in flaps round the hole, in the cells it reaches."""
    flaps = {'w': [([10, -4, 2], [14, 0, 3]), ([13, -5, 12], [14, 0, 15])], 'e': [([2, -3, 13], [6, 0, 14]), ([2, -5, 3], [3, 0, 7])],
             'nw': [([12, -3, 14], [15, 0, 15])], 'se': [([1, -4, 1], [4, 0, 2])], 'ne': [], 'sw': []}[cell]
    return [el(a, b, 'low_plaster') for a, b in flaps]


def fitting_models():
    """Every kind's every stage, as {kind: [model per stage]}."""
    m = {}
    # The basin on its pedestal; running and full, full and still, empty, empty with the wrung towel over its front.
    basin = [el([6, 0, 7], [10, 9, 11], but('porcelain')), el([2, 9, 3], [14, 10, 14], but('porcelain')),
             el([2, 10, 3], [14, 14, 4], 'porcelain'), el([2, 10, 13], [14, 14, 14], 'porcelain'),
             el([2, 10, 4], [3, 14, 13], 'porcelain'), el([13, 10, 4], [14, 14, 13], 'porcelain'),
             el([7, 14, 12], [9, 17, 14], 'chrome'), el([7.5, 16, 9], [8.5, 17, 12], 'chrome')]
    fullw = el([3, 10, 4], [13, 13.8, 13], {'up': 'water_a'})
    m['tap'] = [auto(basin + [fullw, el([7.6, 10, 9.2], [8.4, 16, 10], {s: 'water_a' for s in SIDES}),
                              el([1.5, 0, 2.5], [14.5, 14.2, 14.5], {s: 'water_a' for s in SIDES})], True),
                auto(basin + [fullw], True), auto(basin),
                auto(basin + [el([3, 13, 2], [13, 15, 4.5], 'towel_wrung'), el([5, 7, 1.5], [9, 13, 2.5], 'towel_wrung')])]
    # The wall cells away from the stain, wet all over; the skirting over the split; the stain's own cells.
    m['wall'] = [auto([full(**{f: f'wall_wet_{s}' for f in ALL})]) for s in range(4)]
    m['skirting'] = [auto([full(north=f'skirting_{st}', south='bath_tile_a', east='bedroom_paper_a', west='bedroom_paper_a',
                                up='bedroom_paper_a', down='bedroom_paper_a')], particle=f'skirting_{st}') for st in ('on', 'off', 'towel')]
    for col in STAIN_COLS:
        for row in STAIN_ROWS:
            m[f'stain_{col}{row}'] = [auto([full(north=f'stain_{col}{row}_{s}', south='bath_tile_a', east='bedroom_paper_a',
                                                 west='bedroom_paper_a', up='bedroom_paper_a', down='bedroom_paper_a')],
                                           particle=f'stain_{col}{row}_{s}') for s in range(4)]
    # The ceiling: SAG as one cell on its own (flat, damp, damper, burst through); SAG_<cell> as the six cells of one bulge.
    m['sag'] = [auto([full(down=f'ceiling_wet_{s}', up='bedroom_carpet_a', north='plaster_a', south='plaster_a', east='plaster_a',
                           west='plaster_a')] + ([el([1, -1, 1], [15, 0, 15], {'down': 'low_plaster', 'north': 'damp_side', 'south': 'damp_side',
                                                                               'east': 'damp_side', 'west': 'damp_side'})] if s == 3 else []),
                     particle=f'ceiling_wet_{s}') for s in range(4)]
    for cell in SAG_CELLS:
        m[f'sag_{cell}'] = [auto([full(down=f'sag_{cell}_{s}', up='bedroom_carpet_a', north='plaster_a', south='plaster_a',
                                       east='plaster_a', west='plaster_a')] + dome(cell, s) + (burst_flaps(cell) if s == 3 else []),
                                 particle=f'sag_{cell}_{s}') for s in range(4)]
    m['puddle'] = [[auto([el([3, 0, 2], [13, .5, 12], {'up': w})], True) for w in ('water_a', 'water_b')],
                   [auto([el([0, 0, 0], [16, .5, 16], {'up': w})], True) for w in ('water_a', 'water_b')],
                   [auto([el([0, 0, 0], [16, 4, 16], {s: w for s in ALL})], True) for w in ('water_deep_a', 'water_deep_b')]]
    m['board'] = [auto([full(up=f'board_{t}', north='boards_a', south='boards_a', east='boards_a', west='boards_a', down='plaster_a')],
                       particle='boards_a') for t in ('carpet', 'lifted', 'turned')]
    # The stopcock: its pipe out of the foundation and the T of its handle, a quarter turned by the fourth.
    pipe = [el([6, 2, 8], [10, 6, 16], 'copper'), el([5, 1, 9], [11, 7, 12], 'iron'), el([7.5, 7, 10], [8.5, 9, 11], 'iron')]
    m['stopcock'] = []
    for i, angle in enumerate((0, 22.5, 45, 0)):
        bar = ([4, 9, 10], [12, 10, 11]) if i < 3 else ([7.5, 9, 6.5], [8.5, 10, 14.5])
        rot = {'angle': angle, 'axis': 'y', 'origin': [8, 9, 10.5]} if angle else None
        m['stopcock'].append(auto(pipe + [el(bar[0], bar[1], 'red', rot)], particle='copper'))
    # The kitchen table, formica on chrome: bare; dinner laid; the pan under the drip; both.
    table = [el([0, 11, 0], [16, 12, 16], but('formica', down='chrome', north='chrome', south='chrome', east='chrome', west='chrome'))] + \
            [el([x, 0, z], [x + 1.5, 11, z + 1.5], 'chrome') for x in (1, 13.5) for z in (1, 13.5)]
    pan = [el([10, 12, 1], [15, 15, 6], but('aluminium', up=None)), el([10.5, 12.5, 1.5], [14.5, 14.5, 5.5], {'up': 'water_a'})]
    m['table'] = [auto(table + (plates(12) if i & 1 else []) + (pan if i & 2 else []), i & 2 == 2, particle='formica') for i in range(4)]
    low = [el([1, 6, 1], [15, 7, 15], 'wood_dark')] + [el([x, 0, z], [x + 1, 6, z + 1], 'wood_dark') for x in (2, 13) for z in (2, 13)]
    m['low_table'] = [auto(low), auto(low + plates(7))]
    trayp = lambda y: [el([1, y, 2], [15, y + .5, 15], 'tray'), el([1, y + .5, 2], [15, y + 1.5, 2.5], 'tray'),
                       el([1, y + .5, 14.5], [15, y + 1.5, 15], 'tray'), el([1, y + .5, 2.5], [1.5, y + 1.5, 14.5], 'tray'),
                       el([14.5, y + .5, 2.5], [15, y + 1.5, 14.5], 'tray')]
    m['tray'] = [auto(trayp(0) + plates(.5)), auto(trayp(-6) + plates(-5.5))]
    m['broom'] = [auto([el([7.5, 4, 14], [8.5, 20, 15], 'wood_oak', {'angle': -22.5, 'axis': 'x', 'origin': [8, 0, 15]}),
                        el([5, 0, 12], [11, 4, 15], 'bristle'), el([5, 3.5, 12], [11, 4.5, 15], 'wood_oak')]),
                  {'parent': 'minecraft:block/block', 'textures': {'particle': NS + T + 'bristle'}, 'elements': []}]
    m['hall_stand'] = [auto([el([1, 1, 9], [15, 10, 16], but('wood_oak', north='stand_front')), el([.5, 10, 8.5], [15.5, 11, 16], 'wood_oak'),
                             el([1.5, 0, 9.5], [3, 1, 11], 'wood_oak'), el([13, 0, 9.5], [14.5, 1, 11], 'wood_oak'),
                             el([1.5, 0, 14], [3, 1, 15.5], 'wood_oak'), el([13, 0, 14], [14.5, 1, 15.5], 'wood_oak'),
                             el([5, 11, 10], [9, 12, 13], 'brass'), el([11.5, 7, 12], [12.5, 17, 13], 'wood_dark')])]
    m['doormat'] = [auto([full(up=top, north='boards_a', south='boards_a', east='boards_a', west='boards_a', down='boards_under_a')],
                         particle='mat') for top in ('mat_docket', 'mat')]
    # -------------------------------------------------------------------------------------- the house's furniture
    chair = [el([x, 0, z], [x + 1, 9, z + 1], 'chrome') for x in (3, 12) for z in (3, 12)] + \
            [el([2.5, 9, 2.5], [13.5, 10.5, 13.5], 'vinyl'), el([3, 10.5, 12], [4, 20, 13], 'chrome'), el([12, 10.5, 12], [13, 20, 13], 'chrome'),
             el([4, 15, 12.25], [12, 19.5, 13.25], 'vinyl')]
    m['kitchen_chair'] = [auto(chair)]
    cooker = [el([1, 0, 2], [15, 13, 16], but('enamel_cream', north='cooker_front', up='hob')),
              el([1, 13, 13], [15, 21, 16], but('enamel_cream', north='grill_front')), el([1, 0, 1.5], [15, 1, 2], 'plastic_black')]
    kettle = [el([3, 13, 4], [8, 17, 9], 'aluminium'), el([5, 17, 6], [6, 18, 7], 'plastic_black'), el([1.5, 14, 6], [3, 16, 7], 'aluminium'),
              el([4, 17, 6.25], [4.75, 19, 6.75], 'plastic_black'), el([6.25, 17, 6.25], [7, 19, 6.75], 'plastic_black'),
              el([4, 19, 6.25], [7, 19.75, 6.75], 'plastic_black')]
    m['cooker'] = [auto(cooker + kettle, particle='enamel_cream'), auto(cooker, particle='enamel_cream')]
    m['sink'] = [auto([el([0, 0, 2], [16, 13, 16], but('wood_painted', north='sink_cupboard')),
                       el([0, 13, 1], [16, 14, 16], but('steel', up='sink_top')), el([0, 0, 1.5], [16, 1, 2], 'plastic_black'),
                       el([2, 14, 14], [3, 17, 15], 'chrome'), el([2, 16, 11.5], [3, 17, 14], 'chrome'), el([1.5, 17, 14], [3.5, 17.5, 15], 'brass'),
                       el([5, 14, 14], [6, 17, 15], 'chrome'), el([5, 16, 11.5], [6, 17, 14], 'chrome'), el([4.5, 17, 14], [6.5, 17.5, 15], 'brass'),
                       el([0, 14, 15], [16, 20, 16], 'bath_tile_c')], particle='steel')]
    m['wall_cupboard'] = [auto([el([0, 2, 9], [16, 15, 16], but('wood_painted', north='wall_cupboard'))])]
    m['calendar'] = [auto([el([4, 2, 15.5], [12, 13, 16], but('calendar', south=None))])]
    m['bed'] = [auto([el([0, 0, 14], [16, 20, 16], but('wood_oak', north='headboard', south='headboard')),
                      el([0, 2, 0], [16, 10, 14], 'candlewick'), el([2, 10, 9], [14, 12, 13.5], 'pillow'),
                      el([1, 0, 0], [2.5, 2, 1.5], 'wood_oak'), el([13.5, 0, 0], [15, 2, 1.5], 'wood_oak')], particle='candlewick'),
                auto([el([0, 2, 1.5], [16, 10, 16], 'candlewick'), el([0, 0, 0], [16, 12, 1.5], but('wood_oak', north='headboard', south='headboard')),
                      el([1, 0, 14.5], [2.5, 2, 16], 'wood_oak'), el([13.5, 0, 14.5], [15, 2, 16], 'wood_oak')], particle='candlewick')]
    chest = [el([1, 1, 5], [15, 14, 16], but('wood_oak', north='drawers_front')), el([.5, 14, 4.5], [15.5, 15, 16], 'wood_oak'),
             el([1, 0, 5], [15, 1, 16], 'wood_dark')]
    m['drawers'] = [auto(chest + [el([3, 15, 7], [6, 16, 9], 'wood_dark'), el([9, 15, 11], [13, 20, 12], but('wood_dark', north='photo')),
                                  el([6.5, 15, 8], [8.5, 15.5, 10], 'crockery')], particle='wood_oak'), auto(chest, particle='wood_oak')]
    m['nightstand'] = [auto([el([3, 0, 5], [13, 9, 15], but('wood_oak', north='nightstand_front')), el([2.5, 9, 4.5], [13.5, 10, 15.5], 'wood_oak'),
                             el([6.5, 10, 8.5], [9.5, 11, 11.5], 'brass'), el([7.5, 11, 9.5], [8.5, 15, 10.5], 'brass'),
                             el([5, 15, 7], [11, 19, 13], but('lampshade', down='shade_under', up='shade_under')),
                             el([10.5, 10, 5.5], [12, 12.5, 7], 'glass')], particle='wood_oak')]
    stand = [el([7, 1, 7], [9, 30, 9], 'wood_dark'), el([3, 0, 7.5], [13, 1, 8.5], 'wood_dark'), el([7.5, 0, 3], [8.5, 1, 7.5], 'wood_dark'),
             el([7.5, 0, 8.5], [8.5, 1, 13], 'wood_dark'), el([5, 27, 7.5], [7, 28, 8.5], 'brass'), el([9, 27, 7.5], [11, 28, 8.5], 'brass'),
             el([7.5, 27, 5], [8.5, 28, 7], 'brass'), el([7.5, 30, 7.5], [8.5, 31, 8.5], 'brass'),
             el([4.5, 13, 4], [11.5, 27, 7], 'coat'), el([5.5, 26, 5], [10.5, 28, 7], 'coat')]
    m['coat_stand'] = [auto(stand, particle='wood_dark'), auto(stand + [el([10, 18, 6.5], [12, 27.5, 9.5], 'towel')], particle='wood_dark')]
    for side, (arm, seat) in enumerate((((0, 3), (3, 16)), ((13, 16), (0, 13)))):
        legs = [el([x, 0, z], [x + 1.5, 2, z + 1.5], 'wood_dark') for x in ((1,) if side == 0 else (13.5,)) for z in (2.5, 13.5)]
        m.setdefault('settee', []).append(auto([el([0, 2, 2], [16, 7, 16], 'moquette'), el([seat[0], 7, 2], [seat[1], 9, 12], but('moquette', up='cushion')),
                                                el([0, 7, 12], [16, 17, 16], 'moquette'), el([arm[0], 7, 1], [arm[1], 12, 12], 'moquette')] + legs))
    m['armchair'] = [auto([el([0, 2, 2], [16, 7, 16], 'moquette'), el([3, 7, 2], [13, 9, 12], but('moquette', up='cushion')),
                           el([0, 7, 12], [16, 18, 16], 'moquette'), el([0, 7, 1], [3, 12, 12], 'moquette'), el([13, 7, 1], [16, 12, 12], 'moquette')] +
                          [el([x, 0, z], [x + 1.5, 2, z + 1.5], 'wood_dark') for x in (1, 13.5) for z in (2.5, 13.5)])]
    m['fireplace'] = [auto([el([0, 0, 10], [16, 16, 16], but('fire_tiles', north='fire_front')), el([0, 0, 4], [16, 1, 10], but('fire_tiles', up='hearth'))],
                           particle='fire_tiles'),
                      auto([el([1, 0, 10], [15, 6, 16], 'fire_tiles'), el([0, 6, 8], [16, 7.5, 16], 'wood_dark'),
                            el([5, 7.5, 10], [11, 13, 12], but('wood_dark', north='clock')), el([1.5, 7.5, 11], [3.5, 10, 13], 'crockery'),
                            el([12.5, 7.5, 11], [14.5, 10, 13], 'crockery')], particle='fire_tiles')]
    m['picture'] = [auto([el([2, 4, 15], [14, 13, 16], but('gilt', north=p, south=None))], particle=p) for p in ('picture_a', 'picture_b')]
    m['window'] = window_models()
    m['rug'] = [auto([el([0, 0, 0], [16, 1, 16], but('rug_edge', up=f'rug_{q}', down=None))], particle=f'rug_{q}') for q in range(4)]
    m['toilet'] = [auto([el([5.5, 0, 6], [10.5, 5, 13], 'porcelain'), el([4, 5, 4], [12, 8, 14], but('porcelain', up='toilet_bowl')),
                         el([3.5, 8, 3.5], [12.5, 9, 13.5], 'wood_dark'), el([7, 5, 14], [9, 16, 16], 'lead')], particle='porcelain'),
                   auto([el([7, 0, 14], [9, 16, 16], 'lead'), el([12.5, 6, 11], [12.5, 16, 12], {'east': 'chain', 'west': 'chain'}, uv={'east': [7.5, 0, 8.5, 10], 'west': [7.5, 0, 8.5, 10]}),
                         el([11.75, 3.5, 10.75], [13.25, 6, 12.25], 'porcelain')], particle='lead'),
                   auto([el([7, 0, 14], [9, 4, 16], 'lead'), el([2, 4, 9], [14, 10, 16], but('iron', north='cistern')),
                         el([2, 2, 14], [3, 4, 16], 'iron'), el([13, 2, 14], [14, 4, 16], 'iron'), el([12, 8, 7], [13, 9, 9], 'iron'),
                         el([12.5, 0, 7.5], [12.5, 8, 8.5], {'east': 'chain', 'west': 'chain'})], particle='iron')]
    tub = [el([1, 0, 0], [15, 2, 16], but('enamel_white', up='bath_inside')), el([1, 2, 0], [2.5, 9, 16], 'enamel_white'),
           el([13.5, 2, 0], [15, 9, 16], 'enamel_white'), el([15, 0, 0], [16, 9, 16], but('enamel_white', east='bath_panel'))]
    m['bath'] = [auto(tub + [el([2.5, 2, 0], [13.5, 9, 1.5], 'enamel_white'), el([4, 9, .5], [5.5, 11.5, 2.5], 'chrome'),
                             el([10.5, 9, .5], [12, 11.5, 2.5], 'chrome'), el([4, 11, 2.5], [5.5, 11.5, 4], 'chrome'),
                             el([10.5, 11, 2.5], [12, 11.5, 4], 'chrome')], particle='enamel_white'),
                 auto(tub + [el([2.5, 2, 14.5], [13.5, 9, 16], 'enamel_white')], particle='enamel_white')]
    m['mirror'] = [auto([el([3, 1, 12], [13, 13, 16], but('enamel_white', north='mirror')), el([2.5, 0, 11], [13.5, 1, 16], 'enamel_white'),
                         el([4, 1, 12], [5.5, 3.5, 13.5], 'glass')], particle='mirror')]
    rail = [el([1, 7, 14], [2, 9, 16], 'chrome'), el([14, 7, 14], [15, 9, 16], 'chrome'), el([1, 8, 13], [15, 9, 14], 'chrome')]
    m['towel_rail'] = [auto(rail + [el([3, 2, 12.25], [13, 9, 13], 'towel_damp'), el([3, 4, 14], [13, 9, 14.75], 'towel_damp'),
                                    el([3, 9, 12.25], [13, 9.5, 14.75], 'towel_damp')], particle='chrome'),
                       auto(rail, particle='chrome'), auto(rail + [el([4, 6.5, 12], [12, 9.5, 15], 'towel_wrung')], particle='chrome')]
    pail = [el([4, 0, 4], [12, 9, 5], 'galvanized'), el([4, 0, 11], [12, 9, 12], 'galvanized'), el([4, 0, 5], [5, 9, 11], 'galvanized'),
            el([11, 0, 5], [12, 9, 11], 'galvanized'), el([5, 0, 5], [11, 1, 11], 'galvanized'),
            el([3.5, 8, 7.5], [4, 11, 8.5], 'iron'), el([12, 8, 7.5], [12.5, 11, 8.5], 'iron'), el([3.5, 11, 7.5], [12.5, 11.5, 8.5], 'iron')]
    wet = el([5, 6, 5], [11, 6.5, 11], {'up': 'water_a'})
    m['bucket'] = [auto(pail, particle='galvanized'), auto(pail + [wet], True, particle='galvanized'),
                   auto(pail + [wet, el([3.5, 6.5, 6], [8, 10, 10], 'towel_wrung')], True, particle='galvanized')]
    cyl = lambda y0, y1, t: [el([3, y0, 4], [13, y1, 12], t), el([4, y0, 3], [12, y1, 4], t), el([4, y0, 12], [12, y1, 13], t)]
    m['tank'] = [auto(cyl(0, 2, 'copper') + cyl(2, 16, 'lagging'), particle='lagging'),
                 auto(cyl(0, 7, 'lagging') + [el([4, 7, 4], [12, 11, 12], 'copper'), el([7, 11, 7], [9, 14, 9], 'copper'),
                                              el([0, 14, 0], [16, 15, 16], 'wood_pale'), el([2, 15, 2], [7, 18, 8], 'linen_a'),
                                              el([9, 15, 3], [14, 17, 9], 'linen_b'), el([7, 15, 7], [9, 16, 9], 'copper')], particle='lagging')]
    m['boxes'] = [auto([el([1, 0, 2], [11, 8, 12], 'cardboard'), el([3, 8, 4], [10, 14, 10], 'cardboard'), el([10, 0, 11], [15, 5, 15], 'cardboard')]),
                  auto([el([2, 0, 1], [14, 10, 13], 'cardboard'), el([4, 10, 3], [9, 11, 8], 'linen_a')])]
    m['suitcase'] = [auto([el([1, 0, 3], [15, 4, 13], 'suitcase'), el([6, 1.5, 2.5], [10, 2.5, 3], 'wood_dark')]),
                     auto([el([2, 0, 6], [14, 12, 10], 'suitcase'), el([6, 12, 7.5], [10, 13, 8.5], 'wood_dark')])]
    horse = [el([1, 0, 7.5], [2, 14, 8.5], 'wood_pale'), el([14, 0, 7.5], [15, 14, 8.5], 'wood_pale'), el([0, 0, 5], [3, 1, 11], 'wood_pale'),
             el([13, 0, 5], [16, 1, 11], 'wood_pale')] + [el([2, y, 7.5], [14, y + 1, 8.5], 'wood_pale') for y in (5, 9, 13)]
    m['clothes_horse'] = [auto(horse + [el([2.5, 6, 7], [8, 13.5, 7.25], 'washing_shirt'), el([2.5, 6, 8.75], [8, 13.5, 9], 'washing_shirt'),
                                        el([2.5, 14, 7], [8, 14.25, 9], 'washing_shirt'), el([9, 2, 7], [13.5, 9, 7.25], 'washing_towel'),
                                        el([9, 2, 8.75], [13.5, 9, 9], 'washing_towel'), el([9, 10, 7], [13.5, 10.25, 9], 'washing_towel')],
                               particle='wood_pale'), auto(horse, particle='wood_pale')]
    m['meter'] = [auto([el([2, 1, 15], [14, 15, 16], 'wood_painted'), el([3, 3, 10], [13, 12, 15], but('meter_paint', north='meter')),
                        el([4, 12, 11.5], [5.5, 16, 13], 'lead'), el([10.5, 12, 11.5], [12, 16, 13], 'lead')], particle='meter_paint')]
    m['vacuum'] = [auto([el([4, 0, 3], [12, 2.5, 11], 'vac_base'), el([5.5, 2.5, 6], [10.5, 14, 10], 'vac_bag'),
                         el([7.5, 14, 7.5], [8.5, 26, 8.5], 'chrome'), el([6, 25, 7.5], [10, 26.5, 8.5], 'plastic_black')], particle='vac_bag')]
    m['banister'] = [auto([el([6.5, 14, 0], [9.5, 16, 16], 'wood_dark'), el([7, 0, 0], [9, 1.5, 16], 'wood_dark')] +
                          [el([7.25, 1.5, z], [8.75, 14, z + 1.5], 'baluster') for z in (1, 5, 9, 13)], particle='wood_dark'),
                     auto([el([5, 0, 5], [11, 17, 11], 'wood_dark'), el([4.5, 17, 4.5], [11.5, 18.5, 11.5], 'wood_dark'),
                           el([6.5, 14, 0], [9.5, 16, 5], 'wood_dark'), el([7, 0, 0], [9, 1.5, 5], 'wood_dark'),
                           el([7.25, 1.5, 1.5], [8.75, 14, 3], 'baluster')], particle='wood_dark')]
    m['dustbin'] = [auto([el([3, 0, 3], [13, 12, 13], but('galvanized', up='dustbin_lid')), el([2.5, 12, 2.5], [13.5, 13.5, 13.5], 'dustbin_lid'),
                          el([6, 13.5, 7.5], [10, 14.5, 8.5], 'galvanized'), el([2, 9, 7], [3, 10, 9], 'galvanized'),
                          el([13, 9, 7], [14, 10, 9], 'galvanized')], particle='galvanized')]
    line_ = [el([0, 12, 7.75], [16, 12.5, 8.25], 'rope')]
    pegs = lambda xs: [el([x, 11.5, 7.25], [x + 1, 13, 8.75], 'wood_pale') for x in xs]
    m['washing_line'] = [auto(line_), auto(line_ + [el([3, 4, 7.75], [13, 12, 7.75], {'north': 'washing_shirt', 'south': 'washing_shirt'})] + pegs((4, 11))),
                         auto(line_ + [el([0, 2, 7.75], [16, 12, 7.75], {'north': 'washing_sheet', 'south': 'washing_sheet'})] + pegs((1, 7, 14)))]
    brackets = [el([6, 6, 15], [10, 7, 16], 'iron_plain')]
    m['drainpipe'] = [auto([el([6.5, 0, 12], [9.5, 16, 15], 'iron_plain')] + brackets),
                      auto([el([6.5, 0, 12], [9.5, 10, 15], 'iron_plain'), el([5, 10, 10], [11, 16, 16], 'iron_plain')] + brackets),
                      auto([el([6.5, 3, 12], [9.5, 16, 15], 'iron_plain'), el([6.5, 0, 8], [9.5, 3, 15], 'iron_plain'),
                            el([5, 0, 4], [11, .5, 8], but('iron_plain', up='grating'))] + brackets)]
    m['gutter'] = [auto([el([0, 12, 10], [16, 15, 16], but('iron_plain', up='plastic_black'))])]
    m['joist'] = [auto([el([0, 8, 6], [16, 16, 10], 'joist')])]
    clips = [el([6, 0, z], [10, 1, z + 1], 'iron_plain') for z in (3, 12)]
    m['pipe'] = [auto([el([6.5, .5, 0], [9.5, 3.5, 16], 'lead')] + clips), auto([el([6.5, .5, 0], [9.5, 3.5, 16], 'lead'), el([6, 0, 6], [10, 4, 10], 'lead')] + clips)]
    low = lambda extra: [el([0, 8, 0], [16, 16, 16], but('plaster_a', down='low_plaster', up='lath_top'))] + extra
    m['low_plaster'] = [auto(low([el([2, 6, 3], [6, 8, 4], 'low_plaster'), el([10, 7, 11], [14, 8, 12], 'low_plaster')]), particle='low_plaster'),
                        auto(low([el([2, 5, 3], [6, 8, 4], 'low_plaster'), el([10, 6, 11], [14, 8, 12], 'low_plaster'),
                                  el([7, 6.5, 7], [9, 8, 9], 'low_plaster')]), particle='low_plaster')]
    lumps = [([2, 0, 3], [6, 1.5, 6]), ([9, 0, 8], [13, 1, 12]), ([5, 0, 10], [7, 1, 13]), ([11, 0, 2], [14, 1, 4]), ([3, 0, 12], [5, 1, 14]),
             ([6, 1, 4], [10, 2.5, 8]), ([8, 1, 9], [11, 2, 11])]
    lath_bits = [el([3, 1.5, 4], [8, 2, 4.5], 'lath'), el([8, 1, 10], [13, 1.5, 10.5], 'lath'), el([4, 2.5, 6], [10, 3, 6.5], 'lath')]
    m['fallen_plaster'] = [auto([el(a, b, but('plaster_chunk')) for a, b in lumps[:3]] + lath_bits[:1], particle='plaster_chunk'),
                           auto([el(a, b, but('plaster_chunk')) for a, b in lumps[:5]] + lath_bits[:2], particle='plaster_chunk'),
                           auto([el(a, b, but('plaster_chunk')) for a, b in lumps] + lath_bits, particle='plaster_chunk')]
    return m


def window_models():
    jamb = lambda x0, x1: el([x0, 0, 0], [x1, 16, 16], 'sash')
    head, sill = el([1, 15, 0], [15, 16, 16], 'sash'), el([1, 0, 0], [15, 2, 16], 'sash')
    inner_sill = el([1, 2, 0], [15, 2.5, 5], 'sash')
    out = []
    for side in (0, 1):   # the front room's window, two cells wide: its west half and its east half, nets and curtains drawn back
        frame = [jamb(0, 1), el([15, 2, 6], [16, 15, 10], 'sash')] if side == 0 else [jamb(15, 16), el([0, 2, 6], [1, 15, 10], 'sash')]
        # 0.4.837: the head, the sill and the sill inside run on through the middle, from one half into the other.
        frame += [el([1 - side, 15, 0], [15 + (1 - side), 16, 16], 'sash'), el([1 - side, 0, 0], [15 + (1 - side), 2, 16], 'sash'), el([1 - side, 2, 0], [15 + (1 - side), 2.5, 5], 'sash')]
        glass_ = el([1 - side, 2, 7.5], [15 + side, 15, 8.5], {'north': 'glass_night', 'south': 'glass_night'})
        nets = el([1 - side, 2.5, 6], [15 + side, 15, 6], {'north': 'net', 'south': 'net'})
        cur = el([1, 2.5, 4], [4, 15, 5], 'curtain') if side == 0 else el([12, 2.5, 4], [15, 15, 5], 'curtain')
        pelmet = el([0, 14.5, 3.5], [16, 16, 4], 'curtain')
        out.append(auto([glass_, nets, cur, pelmet] + frame, translucent=True, particle='sash'))
    outer_sill = el([0, 0, 14], [16, 1.5, 16], 'stone_sill')
    out.append(auto([jamb(0, 1), jamb(15, 16), head, sill, inner_sill, outer_sill,
                     el([1, 2, 7.5], [15, 15, 8.5], {'north': 'glass_night', 'south': 'glass_kitchen'}),
                     el([1, 2.5, 6], [15, 8.5, 6], {'north': 'net', 'south': 'net'}), el([1, 8.5, 5.5], [15, 9, 6.5], 'chrome')], translucent=True, particle='sash'))
    out.append(auto([jamb(0, 1), jamb(15, 16), head, sill, inner_sill, outer_sill,
                     el([1, 2, 7.5], [15, 15, 8.5], {'north': 'glass_night', 'south': 'glass_lit'}),
                     el([1, 2.5, 5.5], [15, 15, 6.5], 'curtain')], particle='sash'))
    return out


# ------------------------------------------------------------------------------------------------ the materials' blocks
# name: variants, each the faces it shows; a floor laid over a ceiling shows the floor up and the ceiling down.
def material_models():
    def every(t): return {f: t for f in ALL}

    def floor(top, under, side): return dict(up=top, down=under, north=side, south=side, east=side, west=side)
    out = {}
    out['paper'] = [every(f'paper_{c}') for c in 'abcd']
    out['bedroom_paper'] = [every(f'bedroom_paper_{c}') for c in 'abcd']
    out['bedroom_foot'] = [every(f'bedroom_foot_{c}') for c in 'ab']
    out['kitchen_paper'] = [every(f'kitchen_paper_{c}') for c in 'abc']
    out['bath_tile'] = [every(f'bath_tile_{c}') for c in 'abcd']
    out['plaster'] = [every(f'plaster_{c}') for c in 'abcd']
    out['boards'] = [floor(f'boards_{c}', f'boards_under_{u}', f'boards_{c}') for c, u in zip('abcde', 'aabaa')]
    out['lino'] = [floor(f'lino_{c}', f'boards_under_{u}', 'boards_a') for c, u in zip('abca', 'aaab')]
    # 0.4.843: a floor's marks and those of the ceiling under it are looks of their own, and most squares are plain on both sides: a crack, a stain or another
    # plaster had hung under every square of the rooms above, and the plain ceiling hardly anywhere.
    out['bedroom_floor'] = [floor(f'bedroom_carpet_{c}', f'plaster_{u}', 'plaster_a') for c, u in zip('abcaa', 'aaabd')]
    out['bath_floor'] = [floor(f'bath_lino_{c}', f'plaster_{u}', 'plaster_a') for c, u in zip('abcaa', 'aaacb')]
    out['landing_floor'] = [floor(f'stair_carpet_{c}', f'plaster_{u}', 'plaster_a') for c, u in zip('abca', 'aaab')]
    for name in ('brick', 'flags', 'crawl_earth', 'far_wall', 'far_window', 'far_roof', 'night'):
        out[name] = [every(f'{name}_{LETTERS[i]}') for i in range(MATERIAL_VARIANTS[name])]
    return out


# How often each look is laid; what is not named here has looks of equal weight.
WEIGHTS = {'paper': [26, 3, 1, 2], 'bedroom_paper': [26, 3, 1, 2], 'bedroom_foot': [18, 1], 'kitchen_paper': [16, 2, 1], 'bath_tile': [22, 1, 2, 1], 'plaster': [32, 1, 1, 1],
           'boards': [9, 3, 3, 3, 3], 'lino': [20, 1, 2, 2], 'bedroom_floor': [20, 3, 1, 1, 1], 'bath_floor': [20, 2, 1, 1, 1], 'landing_floor': [20, 3, 1, 1],
           'brick': [8, 8, 1, 1, 8], 'flags': [18, 1, 2, 1, 2], 'crawl_earth': [18, 1, 1, 1, 1], 'far_roof': [9, 1], 'night': [22, 1, 1]}
MATERIAL_NAMES = ['paper', 'bedroom_paper', 'bedroom_foot', 'kitchen_paper', 'bath_tile', 'plaster', 'boards', 'lino', 'bedroom_floor', 'bath_floor',
                  'landing_floor', 'brick', 'flags', 'crawl_earth', 'far_wall', 'far_window', 'far_roof', 'night']


def cube(faces):
    t = {f: NS + T + v for f, v in faces.items()}; t['particle'] = t['north']
    return {'parent': 'minecraft:block/cube', 'textures': t}


def stairs(tread_, riser):
    """The tread's own stair model, facing east as the game's are: the stair rod at the foot of each riser, the carpet over the risers."""
    t = {'tread': NS + T + tread_, 'riser': NS + T + riser, 'string': NS + T + 'string', 'under': NS + T + 'boards_under_a'}
    t['particle'] = t['riser']
    els = [el([0, 0, 0], [16, 8, 16], {'down': 'under', 'up': 'tread', 'north': 'string', 'south': 'string', 'west': 'riser', 'east': 'string'}),
           el([8, 8, 0], [16, 16, 16], {'up': 'tread', 'north': 'string', 'south': 'string', 'west': 'riser', 'east': 'string'})]
    for e, culls in zip(els, ({'down': 'down', 'north': 'north', 'south': 'south', 'west': 'west', 'east': 'east'},
                              {'up': 'up', 'north': 'north', 'south': 'south', 'east': 'east'})):
        for f, c in culls.items(): e['faces'][f]['cullface'] = c
    return {'parent': 'minecraft:block/block', 'textures': t, 'elements': els}


def stair_states(m):
    v = {}
    for facing, y in (('east', 0), ('south', 90), ('west', 180), ('north', 270)):
        for half in ('bottom', 'top'):
            for shape in ('straight', 'inner_left', 'inner_right', 'outer_left', 'outer_right'):
                kind = 'straight' if shape == 'straight' else shape.split('_')[0]
                yy = y + (270 if shape.endswith('left') and half == 'bottom' else 0) + (90 if shape.endswith('right') and half == 'top' else 0)
                s = {'model': m[kind]}
                if half == 'top': s['x'] = 180
                if yy % 360: s['y'] = yy % 360
                if kind != 'straight': s['uvlock'] = True
                v[f'facing={facing},half={half},shape={shape}'] = s
    return {'variants': v}


def door_states(name):
    v = {}
    for facing, base in (('east', 0), ('south', 90), ('west', 180), ('north', 270)):
        for half, part in (('lower', 'bottom'), ('upper', 'top')):
            for hinge in ('left', 'right'):
                for opened in ('false', 'true'):
                    y = (base + ((90 if hinge == 'left' else 270) if opened == 'true' else 0)) % 360
                    s = {'model': NS + f'block/repair_visit/{name}_{part}_{hinge}' + ('_open' if opened == 'true' else '')}
                    if y: s['y'] = y
                    v[f'facing={facing},half={half},hinge={hinge},open={opened}'] = s
    return {'variants': v}


def trapdoor_states(name):
    v = {}
    for facing, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270)):
        for half in ('bottom', 'top'):
            for opened in ('false', 'true'):
                if opened == 'true':
                    s = {'model': NS + f'block/repair_visit/{name}_open'}
                    if half == 'top': s['x'] = 180; s['y'] = (y + 180) % 360
                    elif y: s['y'] = y
                else:
                    s = {'model': NS + f'block/repair_visit/{name}_{half}'}
                    if y: s['y'] = y
                if not s.get('y'): s.pop('y', None)
                v[f'facing={facing},half={half},open={opened}'] = s
    return {'variants': v}


KINDS = ['tap', 'wall', 'skirting', 'sag', 'puddle', 'board', 'stopcock', 'table', 'low_table', 'tray', 'broom', 'hall_stand', 'doormat'] + \
        [f'stain_{c}{r}' for c in STAIN_COLS for r in STAIN_ROWS] + [f'sag_{c}' for c in SAG_CELLS] + \
        ['kitchen_chair', 'cooker', 'sink', 'wall_cupboard', 'calendar', 'bed', 'drawers', 'nightstand', 'coat_stand', 'settee', 'armchair',
         'fireplace', 'picture', 'window', 'rug', 'toilet', 'bath', 'mirror', 'towel_rail', 'bucket', 'tank', 'boxes', 'suitcase',
         'clothes_horse', 'meter', 'vacuum', 'banister', 'dustbin', 'washing_line', 'drainpipe', 'gutter', 'joist', 'pipe', 'low_plaster',
         'fallen_plaster']
FACING_Y = {'north': 0, 'east': 90, 'south': 180, 'west': 270}
M = 'models/block/repair_visit/'


def files():
    out = {}; fm = fitting_models(); variants = {}
    assert sorted(fm) == sorted(KINDS), set(fm) ^ set(KINDS)
    for kind in KINDS:
        for stage, mm in enumerate(fm[kind]):
            if isinstance(mm, list):
                for k, one in enumerate(mm): out[M + f'{kind}_{stage}' + ('' if k == 0 else '_b') + '.json'] = one
            else: out[M + f'{kind}_{stage}.json'] = mm
    for facing, y in FACING_Y.items():
        for kind in KINDS:
            n = len(fm[kind])
            for stage in range(4):
                s = min(stage, n - 1); names = [f'{kind}_{s}'] + ([f'{kind}_{s}_b'] if isinstance(fm[kind][s], list) else [])
                vs = []
                for name in names:
                    v = {'model': NS + 'block/repair_visit/' + name}
                    if y: v['y'] = y
                    vs.append(v)
                variants[f'facing={facing},kind={kind},stage={stage}'] = vs if len(vs) > 1 else vs[0]
    out['blockstates/repair_fitting.json'] = {'variants': variants}
    # The materials.
    for name, faces_list in material_models().items():
        w = WEIGHTS.get(name)
        vs = []
        for i, faces in enumerate(faces_list):
            out[M + f'mat_{name}_{LETTERS[i]}.json'] = cube(faces)
            v = {'model': NS + f'block/repair_visit/mat_{name}_{LETTERS[i]}'}
            for y in looks.EVERY_WAY if name == 'crawl_earth' else (0,):   # 0.4.843: clay has no way up
                vs.append({**v, **({'y': y} if y else {}), **({'weight': w[i]} if w and w[i] != 1 else {})})
        out[f'blockstates/repair_{name}.json'] = {'variants': {'': vs}}
    # The treads, dry and wet: the straight flight is the house's own model; a corner (never built) the game's shapes in the carpet.
    for name, wet in (('treads', ''), ('treads_wet', '_wet')):
        out[M + f'{name}.json'] = stairs(f'tread{wet}_a', f'riser{wet}_a')
        for kind in ('inner', 'outer'):
            out[M + f'{name}_{kind}.json'] = {'parent': f'minecraft:block/{kind}_stairs', 'textures': {
                'bottom': NS + T + 'boards_under_a', 'top': NS + T + f'tread{wet}_b', 'side': NS + T + f'riser{wet}_b'}}
        out[f'blockstates/repair_{name}.json'] = stair_states({'straight': NS + f'block/repair_visit/{name}',
                                                               'inner': NS + f'block/repair_visit/{name}_inner', 'outer': NS + f'block/repair_visit/{name}_outer'})
    for name in ('door', 'back_door', 'gate', 'privy_door'):
        for part in ('bottom', 'top'):
            for hinge in ('left', 'right'):
                for opened in ('', '_open'):
                    out[M + f'{name}_{part}_{hinge}{opened}.json'] = {'parent': f'minecraft:block/door_{part}_{hinge}{opened}', 'textures': {
                        'bottom': NS + T + f'{name}_lower', 'top': NS + T + f'{name}_upper'}}
        out[f'blockstates/repair_{name}.json'] = door_states(name)
    for part in ('bottom', 'top', 'open'):
        out[M + f'coal_plate_{part}.json'] = {'parent': f'minecraft:block/template_orientable_trapdoor_{part}', 'textures': {'texture': NS + T + 'coal_plate'}}
    out['blockstates/repair_coal_plate.json'] = trapdoor_states('coal_plate')
    # The lights: a pendant under a ceiling, a bulkhead on the yard side of the back wall, the front step's grating seen from below.
    out[M + 'lamp.json'] = auto([el([7.75, 10, 7.75], [8.25, 16, 8.25], 'flex'),
                                 el([4, 5, 4], [12, 10, 12], but('lampshade', down='shade_under')), el([7, 10, 7], [9, 11, 9], 'brass')], particle='lampshade')
    out[M + 'yard_light.json'] = auto([el([5, 5, 15], [11, 12, 16], 'iron_plain'), el([5.5, 6, 12], [10.5, 11, 15], but('yard_light', south=None)),
                                       el([7, 11, 13], [9, 12, 15], 'iron_plain')], particle='yard_light')
    out[M + 'grating.json'] = cube(dict(down='grating', up='iron_plain', north='iron_plain', south='iron_plain', east='iron_plain', west='iron_plain'))
    for name in ('lamp', 'yard_light', 'grating'):
        out[f'blockstates/repair_{name}.json'] = {'variants': {'': {'model': NS + f'block/repair_visit/{name}'}}}
    # The tea towel and the broom, as things held.
    for name in ('tea_towel', 'broom'):
        out[f'models/item/repair_visit/{name}.json'] = {'parent': 'minecraft:item/' + ('handheld' if name == 'broom' else 'generated'),
                                                         'textures': {'layer0': NS + f'item/repair_visit/{name}'}}
        out[f'models/item/repair_{name}.json'] = {'parent': NS + f'item/repair_visit/{name}'}   # the registered item's own model
    return out


NAMES = {'block.the_oldest_house.repair_fitting': 'Row House Fitting',
         'block.the_oldest_house.repair_paper': 'Trellis Wallpaper',
         'block.the_oldest_house.repair_bedroom_paper': 'Sprig Wallpaper',
         'block.the_oldest_house.repair_bedroom_foot': 'Sprig Wallpaper and Baseboard',
         'block.the_oldest_house.repair_kitchen_paper': 'Kitchen Wallpaper',
         'block.the_oldest_house.repair_bath_tile': 'Bathroom Tiles',
         'block.the_oldest_house.repair_plaster': 'Ceiling Plaster',
         'block.the_oldest_house.repair_boards': 'Varnished Floorboards',
         'block.the_oldest_house.repair_lino': 'Tile-Effect Linoleum',
         'block.the_oldest_house.repair_bedroom_floor': 'Bedroom Carpet',
         'block.the_oldest_house.repair_bath_floor': 'Bathroom Linoleum',
         'block.the_oldest_house.repair_landing_floor': 'Stair Carpet',
         'block.the_oldest_house.repair_brick': 'Sooty Red Brick',
         'block.the_oldest_house.repair_flags': 'Yard Flagstones',
         'block.the_oldest_house.repair_crawl_earth': 'Damp Clay',
         'block.the_oldest_house.repair_far_wall': "Neighbors' Back Wall",
         'block.the_oldest_house.repair_far_window': 'Lit Window Across the Yards',
         'block.the_oldest_house.repair_far_roof': 'Slate Roof at Night',
         'block.the_oldest_house.repair_night': 'Night Sky',
         'block.the_oldest_house.repair_treads': 'Carpeted Stairs',
         'block.the_oldest_house.repair_treads_wet': 'Wet Carpeted Stairs',
         'block.the_oldest_house.repair_door': 'Four-Panel Door',
         'block.the_oldest_house.repair_back_door': 'Back Door',
         'block.the_oldest_house.repair_gate': 'Yard Gate',
         'block.the_oldest_house.repair_privy_door': 'Outhouse Door',
         'block.the_oldest_house.repair_coal_plate': 'Coal Hole Plate',
         'block.the_oldest_house.repair_lamp': 'Pendant Lamp',
         'block.the_oldest_house.repair_yard_light': 'Bulkhead Light',
         'block.the_oldest_house.repair_grating': 'Step Grating',
         'item.the_oldest_house.repair_tea_towel': 'A tea towel',
         'item.the_oldest_house.repair_broom': 'A broom'}


def stale(images, data):
    """Files of this tool's that it no longer draws."""
    wanted = {A / 'textures' / (rel + '.png') for rel in images} | {A / rel for rel in data}
    out = []
    for folder in (A / 'textures/block/repair_visit', A / 'textures/item/repair_visit', A / 'models/block/repair_visit', A / 'models/item/repair_visit'):
        if folder.is_dir(): out += [p for p in folder.iterdir() if p not in wanted]
    return out


def main():
    check = argparse.ArgumentParser(description=__doc__); check.add_argument('--check', action='store_true'); check = check.parse_args().check
    images, data = textures(), files()
    for rel, im in images.items():
        path = A / 'textures' / (rel + '.png')
        if check:
            with Image.open(path) as actual: assert actual.convert('RGBA').tobytes() == im.tobytes(), rel
        else:
            path.parent.mkdir(parents=True, exist_ok=True); im.save(path, optimize=True)
    for rel, obj in data.items():
        path = A / rel
        if check: assert json.loads(path.read_text()) == json.loads(flicker.dumps(obj)), rel
        else: path.parent.mkdir(parents=True, exist_ok=True); path.write_text(flicker.dumps(obj, indent=2) + '\n')
    old = stale(images, data)
    if check: assert not old, [str(p) for p in old]
    else:
        for p in old: p.unlink()
    lang_path = A / 'lang/en_us.json'; lang = json.loads(lang_path.read_text())
    if check:
        for key, name in NAMES.items(): assert lang.get(key) == name, key
    else:
        lang.update(NAMES); lang_path.write_text(flicker.dumps(lang, indent=2, ensure_ascii=False) + '\n')
    print(('Verified' if check else 'Drew') + f' the Repair Visit: {len(images)} textures, {len(data)} models and states.')


if __name__ == '__main__':
    main()

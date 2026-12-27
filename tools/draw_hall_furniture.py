"""The House's hall pieces (candidate 0.4.824, House hands slice 5 and 6): twelve pieces for the halls and the stone halls, and the
cover anyone can use. A hall table in cherry with one drawer in its apron, a shoe bench painted sage and worn to the wood where hands
lift the lid, a stoneware umbrella stand holding an umbrella and a cane, coat hooks with a hat shelf and three coats, a hall cabinet
in dark oak (panel doors below, glazed doors above with folded linen behind the glass), a loose stone in a stone brick wall with
its hairline joint and the edge fingers have worn (and the same stone drawn out a hand's width), a dressed stone slab on two
uprights, a pine supply crate with rope handles and a stenciled lid, a canvas pack on its frame leaned on the wall, an iron ring
and chain on a cistern's curb, library steps in light oak, a porter's chair in oxblood leather under its hood, a peg rail painted
slate with a canvas work coat and a knitted scarf on its maple pegs (the coats of the halls with nothing to stand on, so no shelf),
and the cupboard door, a two-panel door painted cream, cut into a hall wall. Every picture is drawn here and used by nothing else. --check verifies everything."""
from pathlib import Path
from PIL import Image
import argparse, json, random
import flicker

ROOT = Path(__file__).resolve().parents[1]; A = ROOT / 'src/main/resources/assets/the_oldest_house'; NS = 'the_oldest_house:'
T = 'block/hall_furniture/'


def C(h):
    h = h.lstrip('#'); return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (255,)


def sh(c, k):
    return tuple(max(0, min(255, int(round(v + k)))) for v in c[:3]) + (c[3],)


def mix(a, b, t):
    return tuple(int(round(a[i] + (b[i] - a[i]) * t)) for i in range(3)) + (255,)


def blank():
    return Image.new('RGBA', (16, 16), (0, 0, 0, 0))


def solid(c):
    return Image.new('RGBA', (16, 16), C(c) if isinstance(c, str) else c)


def jitter(im, amp, seed, box=(0, 0, 15, 15)):
    """Every drawn pixel in the box a little lighter or darker, the same way every time."""
    r = random.Random(seed); px = im.load()
    for y in range(box[1], box[3] + 1):
        for x in range(box[0], box[2] + 1):
            if px[x, y][3]: px[x, y] = sh(px[x, y], r.randint(-amp, amp))
    return im


def grain(base, dark, light, seed, across=False, knots=0):
    """Wood: streaks that run the length of the board (down the picture, or across it), a few dark lines in the figure, a lighter
    run or two, and here and there a knot."""
    r = random.Random(seed); B, D, L = C(base), C(dark), C(light); im = solid(base); px = im.load()
    lanes = []
    for i in range(16):
        k = r.random()
        lanes.append(D if k < .14 else L if k > .88 else None)
    for i in range(16):
        drift = 0
        for j in range(16):
            if r.random() < .12: drift = max(-1, min(1, drift + r.choice((-1, 1))))
            lane = lanes[min(15, max(0, i + drift))]
            c = sh(B, r.randint(-5, 5)) if lane is None else mix(B, lane, .55 + r.random() * .3)
            x, y = (j, i) if across else (i, j)
            px[x, y] = c
    for _ in range(knots):
        kx, ky = r.randint(3, 12), r.randint(3, 12)
        for dx, dy in ((0, 0), (1, 0), (0, 1), (1, 1)): px[kx + dx, ky + dy] = mix(D, B, .2)
        for dx, dy in ((-1, 0), (2, 1), (0, -1), (1, 2)): px[min(15, max(0, kx + dx)), min(15, max(0, ky + dy))] = mix(D, B, .5)
    return im


def rect(im, box, c):
    px = im.load(); c = C(c) if isinstance(c, str) else c
    for y in range(box[1], box[3] + 1):
        for x in range(box[0], box[2] + 1): px[x, y] = c


def frame(im, box, c):
    x0, y0, x1, y1 = box
    rect(im, (x0, y0, x1, y0), c); rect(im, (x0, y1, x1, y1), c); rect(im, (x0, y0, x0, y1), c); rect(im, (x1, y0, x1, y1), c)


def dot(im, x, y, c):
    im.load()[x, y] = C(c) if isinstance(c, str) else c


# Cherry, for the hall table.
CHERRY, CHERRY_D, CHERRY_L = '#8b4a30', '#5f2c1b', '#ac6340'


def table_top():
    im = grain(CHERRY, CHERRY_D, CHERRY_L, 11, across=True)
    for y in (5, 10): rect(im, (0, y, 15, y), sh(C(CHERRY_D), -8))
    for x, y in ((3, 2), (4, 2), (10, 7), (11, 7), (6, 12)): dot(im, x, y, sh(C(CHERRY_L), 8))
    return im


def table_wood():
    return grain(CHERRY, CHERRY_D, CHERRY_L, 12)


def table_apron():
    """Rows nought to two are the apron's face: a drawer from column four to eleven with a brass knob."""
    im = grain(CHERRY, CHERRY_D, CHERRY_L, 13, across=True)
    frame(im, (4, 0, 11, 2), C(CHERRY_D)); rect(im, (5, 1, 10, 1), sh(C(CHERRY_L), 4))
    dot(im, 7, 1, '#d2a84e'); dot(im, 8, 1, '#a8822f')
    return im


# Sage paint over pine, for the shoe bench: worn through to the wood at the edges and where hands lift the lid.
SAGE, SAGE_D, SAGE_L, BARE = '#8da48a', '#6d826a', '#a9bba4', '#a77f55'


def bench_paint():
    im = jitter(solid(SAGE), 4, 21)
    r = random.Random(22)
    for x in range(16):
        if r.random() < .3: rect(im, (x, 0, x, 15), sh(C(SAGE), -4))
    for x, y in ((0, 3), (0, 4), (15, 9), (15, 10), (0, 15), (1, 15), (14, 15), (15, 15)): dot(im, x, y, BARE)
    return im


def bench_front():
    """Rows nought to six are the bench's front under the lid (a sunk panel, a kick at the foot); row eight is the lid's edge."""
    im = bench_paint()
    rect(im, (0, 0, 15, 0), SAGE_D)
    frame(im, (2, 1, 13, 5), C(SAGE_D)); rect(im, (3, 2, 12, 2), sh(C(SAGE_D), 10)); rect(im, (3, 3, 12, 4), sh(C(SAGE), 6))
    rect(im, (13, 2, 13, 5), C(SAGE_L)); rect(im, (3, 5, 13, 5), C(SAGE_L))
    rect(im, (0, 6, 15, 6), sh(C(SAGE_D), -14))
    rect(im, (0, 8, 15, 8), SAGE_L)
    for x, y in ((0, 8), (1, 8), (14, 8), (15, 8), (7, 6), (8, 6), (0, 5), (15, 1)): dot(im, x, y, BARE)
    return im


def bench_lid():
    """Rows nought to ten are the lid from its front edge back to the hinges; worn to the wood in the middle of the front."""
    im = bench_paint(); r = random.Random(23)
    frame(im, (0, 0, 15, 10), C(SAGE_D))
    for x0 in (2, 11): rect(im, (x0, 9, x0 + 2, 10), '#b59a52'); dot(im, x0 + 1, 9, '#e0c67a')
    for x in range(5, 11):
        for y in range(0, 3):
            if r.random() < .5 + (.3 if y == 0 else 0): dot(im, x, y, sh(C(BARE), r.randint(-8, 6)))
    for x, y in ((4, 0), (11, 0), (6, 3), (9, 3)): dot(im, x, y, sh(C(BARE), -6))
    return im


# Glazed stoneware: a running green-brown glaze over a pale clay foot.
GLAZE, GLAZE_D, GLAZE_L, CLAY = '#3f5a4e', '#2a3f37', '#5f7f68', '#cbb48c'


def stand_glaze():
    im = solid(GLAZE); r = random.Random(31)
    for x in range(16):
        stop = 11 + r.choice((0, 0, 1, 2, 3))
        for y in range(16):
            if y >= stop: dot(im, x, y, sh(C(CLAY), r.randint(-6, 6)))
            elif y >= stop - 2 and r.random() < .5: dot(im, x, y, C(GLAZE_D))
            else: dot(im, x, y, sh(C(GLAZE), r.randint(-6, 6)))
        if r.random() < .3: rect(im, (x, 2, x, stop - 1), sh(C(GLAZE_L), r.randint(-6, 4)))
    rect(im, (0, 4, 15, 4), C('#6f8a72')); rect(im, (0, 5, 15, 5), C(GLAZE_D))
    return im


def stand_mouth():
    """The stand's mouth seen from above, in columns and rows five to ten: the pale rim and the dark inside."""
    im = solid('#1c211e'); jitter(im, 3, 32)
    frame(im, (5, 5, 10, 10), C('#8aa08a')); dot(im, 5, 5, '#a9bba4'); dot(im, 10, 10, '#5f7f68')
    return im


def umbrella_cloth():
    im = solid('#25282f'); r = random.Random(33); px = im.load()
    for y in range(16):
        for x in range(16):
            if (x + y // 3) % 4 == 0: px[x, y] = C('#33373f')
            elif (x + y // 3) % 4 == 2: px[x, y] = C('#1a1c21')
    rect(im, (0, 6, 15, 7), '#2f323a'); rect(im, (0, 7, 15, 7), '#15171b'); dot(im, 7, 6, '#9aa0a8'); dot(im, 8, 6, '#9aa0a8')
    rect(im, (0, 14, 15, 15), '#8c9198')
    return jitter(im, 2, 34)


def umbrella_crook():
    im = grain('#a9773f', '#7d5328', '#c99659', 35)
    rect(im, (0, 0, 15, 0), '#c8cdd3')
    return im


def cane_wood():
    im = grain('#5b3c24', '#3c2617', '#7a5435', 36)
    for y in (4, 9, 13): rect(im, (0, y, 15, y), '#3a2415')
    rect(im, (0, 0, 15, 1), '#c9a443'); rect(im, (0, 1, 15, 1), '#9c7c2c')
    return im


# The coat hooks: an oak board, brass hooks, three coats and a felt hat.
OAK, OAK_D, OAK_L = '#a27b4c', '#7a5a33', '#c29a66'


def hook_rail():
    im = grain(OAK, OAK_D, OAK_L, 41, across=True)
    rect(im, (0, 0, 15, 0), OAK_L); rect(im, (0, 15, 15, 15), OAK_D)
    return im


def hook_brass():
    im = solid('#b8923a'); jitter(im, 6, 42)
    for x, y in ((3, 3), (4, 3), (3, 4), (10, 9), (11, 9), (10, 10)): dot(im, x, y, '#ead08a')
    return im


def coat(base, dark, light, seed, kind):
    """A coat's cloth with its front drawn on the six columns from five to ten, from the collar at row four down to the hem: a
    herringbone tweed buttoned down the middle, a waxed rain coat with a storm flap and a belt, a duffel coat with toggles."""
    im = jitter(solid(base), 4, seed); px = im.load(); B, D, L = C(base), C(dark), C(light)
    if kind == 'tweed':
        for y in range(16):
            for x in range(16):
                px[x, y] = sh(B, (8 if (x + y) % 2 else -6) * (1 if (x // 2) % 2 == 0 else -1))
        rect(im, (5, 4, 5, 7), D); rect(im, (10, 4, 10, 7), D); rect(im, (6, 4, 9, 4), L); rect(im, (7, 5, 8, 15), sh(B, -14))
        for y in (8, 11, 14): dot(im, 8, y, '#2e241a')
    elif kind == 'mac':
        r = random.Random(seed + 1)
        for x in range(16):
            if r.random() < .3: rect(im, (x, 0, x, 15), sh(L, r.randint(-8, 0)))
        rect(im, (5, 4, 10, 5), D); rect(im, (8, 6, 9, 15), sh(B, -10)); rect(im, (5, 10, 10, 10), D); dot(im, 8, 10, '#9c8a4a')
        for y in (7, 12, 14): dot(im, 9, y, '#24261c')
    else:
        rect(im, (5, 4, 10, 4), D); dot(im, 5, 5, D); dot(im, 10, 5, D); rect(im, (7, 5, 8, 15), sh(B, -8))
        for y in (7, 10, 13):
            rect(im, (7, y, 8, y), '#d9c9a0'); dot(im, 6, y, '#6e5a3a'); dot(im, 9, y, '#6e5a3a')
    return im


def hat_felt():
    im = jitter(solid('#4b3a2c'), 4, 45)
    rect(im, (0, 10, 15, 11), '#2a1f17'); rect(im, (0, 0, 15, 0), '#5a4636')
    return im


# The peg rail, for the halls with nothing to stand on: a board painted a worn slate, turned maple pegs, a canvas work coat and a
# knitted scarf. No shelf, so nothing up out of reach.
SLATE, SLATE_D, SLATE_L = '#4c5558', '#363d40', '#626d71'
MAPLE, MAPLE_D, MAPLE_L = '#c9a874', '#9f8150', '#e0c493'


def peg_rail():
    """The board: slate paint, brushed along its length, worn through to the pine at its edges and around each peg."""
    r = random.Random(61); im = solid(SLATE); px = im.load()
    for y in range(16):
        for x in range(16): px[x, y] = sh(C(SLATE), r.randint(-4, 4) + (3 if y % 5 == 1 else 0))
    for x in range(16):
        if r.random() < .45: dot(im, x, 0, '#a88d63')
        if r.random() < .35: dot(im, x, 15, '#8c7350')
    rect(im, (0, 0, 15, 0), sh(C(SLATE_L), 4)); rect(im, (0, 15, 15, 15), SLATE_D)
    for cx in (2, 6, 10, 14):
        for dx, dy in ((-1, 7), (0, 6), (0, 9), (1, 8)): dot(im, max(0, min(15, cx + dx)), dy, mix(C(SLATE), C('#9a8058'), .55))
    return im


def peg_wood():
    """Maple, turned: rings round the peg and the end grain gone dark where hands have taken coats off it."""
    im = grain(MAPLE, MAPLE_D, MAPLE_L, 62)
    for y in (3, 8, 12): rect(im, (0, y, 15, y), MAPLE_D)
    rect(im, (6, 6, 9, 9), sh(C(MAPLE_D), -14))
    return im


def coat_canvas():
    """A work coat in brown duck canvas: a corduroy collar, a placket with metal buttons, two patch pockets stitched on, and the
    cloth gone pale along its folds."""
    B, D, L = C('#8a6a3c'), C('#624a29'), C('#a8865a'); r = random.Random(63); im = solid(B); px = im.load()
    for y in range(16):
        for x in range(16): px[x, y] = sh(B, r.randint(-5, 5) + (4 if (x + 2 * y) % 7 == 0 else 0))
    for x in (2, 13):
        for y in range(16):
            if r.random() < .7: px[x, y] = mix(B, L, .5)
    for x in range(4, 12): rect(im, (x, 3, x, 5), '#4a3520' if x % 2 else '#5a4128')
    rect(im, (7, 6, 8, 15), sh(B, -12)); rect(im, (8, 6, 8, 15), D)
    for y in (7, 10, 13): dot(im, 7, y, '#b9b4a6')
    for x0 in (5, 9):
        rect(im, (x0, 10, x0 + 1, 13), sh(B, -9)); rect(im, (x0, 10, x0 + 1, 10), L); rect(im, (x0, 13, x0 + 1, 13), D)
    return im


def scarf_knit():
    """A knitted scarf in a faded rust: ribbed columns, two bands of oatmeal across it, and a fringe at its end."""
    B = C('#7c4636'); im = solid(B); px = im.load(); r = random.Random(64)
    for y in range(14):
        for x in range(16): px[x, y] = sh(B, (7 if x % 2 == 0 else -7) + r.randint(-3, 3))
    for y in (3, 4, 9, 10):
        for x in range(16): px[x, y] = sh(C('#b5a27c'), (5 if x % 2 == 0 else -5) + r.randint(-3, 3))
    for x in range(16):
        for y in (14, 15): px[x, y] = sh(B, -10) if x % 2 == 0 and r.random() < .9 else (0, 0, 0, 0)
    return im


# The hall cabinet: dark oak, two panel doors below and two glazed doors above with folded linen behind the glass.
DOAK, DOAK_D, DOAK_L = '#46301e', '#2c1d12', '#5e4229'


def cabinet_side():
    im = grain(DOAK, DOAK_D, DOAK_L, 51)
    frame(im, (0, 0, 15, 15), sh(C(DOAK_D), -4)); frame(im, (3, 3, 12, 12), C(DOAK_D))
    rect(im, (3, 3, 12, 3), sh(C(DOAK_D), -6)); rect(im, (12, 4, 12, 12), C(DOAK_L)); rect(im, (4, 12, 12, 12), C(DOAK_L))
    return im


def cabinet_end(upper):
    """0.4.846: an end of the cabinet, ten pixels deep: a frame round one sunk panel, the upper half's in the last eleven rows. The back's picture, sixteen wide, had been
    pressed onto the ends."""
    im = grain(DOAK, DOAK_D, DOAK_L, 57 if upper else 56); top = 5 if upper else 0
    frame(im, (0, top, 9, 15), sh(C(DOAK_D), -4)); frame(im, (2, top + 2, 7, 13), C(DOAK_D))
    rect(im, (2, top + 2, 7, top + 2), sh(C(DOAK_D), -6)); rect(im, (7, top + 3, 7, 13), C(DOAK_L)); rect(im, (3, 13, 7, 13), C(DOAK_L))
    return im


def cabinet_lower():
    im = grain(DOAK, DOAK_D, DOAK_L, 52)
    rect(im, (0, 14, 15, 15), sh(C(DOAK_D), -10)); rect(im, (0, 0, 15, 0), DOAK_L)
    rect(im, (7, 1, 8, 13), DOAK_D); rect(im, (0, 1, 0, 13), DOAK_D); rect(im, (15, 1, 15, 13), DOAK_D); rect(im, (1, 13, 14, 13), DOAK_D)
    for x0, x1 in ((2, 5), (10, 13)):
        frame(im, (x0, 3, x1, 11), C(DOAK_D)); rect(im, (x0 + 1, 4, x1 - 1, 10), sh(C(DOAK), 8))
        rect(im, (x1, 4, x1, 11), DOAK_L); rect(im, (x0 + 1, 11, x1, 11), DOAK_L)
    rect(im, (6, 6, 6, 7), '#c9a443'); rect(im, (9, 6, 9, 7), '#c9a443'); dot(im, 6, 7, '#7a6024'); dot(im, 9, 7, '#7a6024')
    return im


def cabinet_upper():
    """Rows four to fifteen are drawn: a cornice, then two glazed doors, each pane crossed by a glazing bar, with sheets and towels
    folded flat on two shelves behind the glass and a pale streak of reflection over them."""
    im = grain(DOAK, DOAK_D, DOAK_L, 53)
    rect(im, (0, 4, 15, 4), DOAK_L); rect(im, (0, 5, 15, 5), DOAK_D)
    rect(im, (0, 15, 15, 15), DOAK_D); rect(im, (7, 6, 8, 14), DOAK_D)
    for x0, x1 in ((1, 6), (9, 14)):
        rect(im, (x0 + 1, 7, x1 - 1, 13), '#2a2420')
        for y, c in ((7, '#cfc8b6'), (8, '#e3dccb'), (9, '#b8b09c'), (10, '#3b2d20')): rect(im, (x0 + 1, y, x1 - 1, y), c)
        for y, c in ((11, '#9fa7a0'), (12, '#c4bfae'), (13, '#3b2d20')): rect(im, (x0 + 1, y, x1 - 1, y), c)
        rect(im, (x0 + 1, 10, x1 - 1, 10), DOAK_D)
        dot(im, x0 + 1, 8, '#f2eee4'); dot(im, x0 + 2, 7, '#f2eee4'); dot(im, x1 - 1, 12, '#dfe3df')
        frame(im, (x0, 6, x1, 14), C(DOAK_D))
    dot(im, 6, 11, '#c9a443'); dot(im, 9, 11, '#c9a443')
    return im


def cabinet_top():
    im = grain(DOAK, DOAK_D, DOAK_L, 54, across=True); r = random.Random(55)
    for _ in range(14): dot(im, r.randint(1, 14), r.randint(1, 14), '#7a6a58')
    frame(im, (0, 0, 15, 15), C(DOAK_D))
    return im


# Stone: the stone halls' own bricks (courses eight high, as the wall is laid), one of them loose.
ASHLAR = A / 'textures/block/hall_stone/ashlar.png'


def ashlar_face():
    """The stone halls' own wall, as tools/draw_stone_hall_art.py drew it: the loose stone is one of its stones, not a stone of its own."""
    return Image.open(ASHLAR).convert('RGBA').crop((0, 0, 16, 16))


def loose_stone():
    """The wall's upper course, whose one stone (columns one to fifteen, rows nought to six) is the loose one. Its joints are raked out
    darker than the wall's: down its left end and its right, along its bed, and a hairline along its top where it has dropped a little.
    Its foot is worn smooth and pale where fingers have gone under it to pull."""
    im = ashlar_face(); px = im.load()
    for y in range(0, 7): px[0, y] = sh(px[0, y], -26); px[15, y] = sh(px[15, y], -22)
    for x in range(0, 16): px[x, 7] = sh(px[x, 7], -22)
    for x in range(1, 15): px[x, 0] = sh(px[x, 0], -28)
    for x, y, k in ((4, 6, 14), (5, 6, 20), (6, 6, 22), (7, 6, 20), (8, 6, 14), (5, 5, 9), (6, 5, 12), (7, 5, 8)): px[x, y] = sh(px[x, y], k)
    return im


def loose_stone_hole():
    """The stone drawn out a hand's width: where it sat, a socket in shadow, its floor catching a little of the hall's light."""
    im = loose_stone(); px = im.load()
    for y in range(0, 7):
        for x in range(1, 15):
            rim = x == 1 or x == 14 or y == 0
            px[x, y] = C('#4a443b') if y == 6 else C('#332e28') if rim else sh(C('#1b1915'), (x * 7 + y * 3) % 5 - 2)
    return im


def loose_brick():
    """The stone's bed and ends, never meant to be seen: the wall's stone left rough from the quarry, tool strokes across it, and a
    crumb of old mortar along one edge."""
    wall = ashlar_face().load(); base = wall[4, 3]; mortar = wall[4, 7]
    im = jitter(solid(base), 6, 62); px = im.load(); r = random.Random(63)
    for _ in range(8):
        x, y = r.randrange(14), r.randrange(14)
        for k in range(3): px[x + k, y + k // 2] = sh(base, -14)
    for x in range(0, 16, 3): px[x, 15] = mortar
    return im


# Dressed stone for the slab: a warmer, finer stone with the chisel's drafted margin and its strokes across the face.
DRESSED, DRESSED_D, DRESSED_L = '#9c968c', '#847e74', '#b0aaa0'


def slab_top():
    """A drafted margin round the edge, smooth, and inside it the batting: fine parallel strokes of the chisel, broken here and there."""
    im = jitter(solid(DRESSED), 3, 71); r = random.Random(73)
    rect(im, (0, 0, 15, 0), DRESSED_L); rect(im, (0, 0, 0, 15), DRESSED_L); rect(im, (0, 15, 15, 15), DRESSED_D); rect(im, (15, 0, 15, 15), DRESSED_D)
    for x in range(2, 14, 2):
        for y in range(2, 14):
            if r.random() < .55: dot(im, x, y, sh(C(DRESSED), -r.randint(6, 12)))
    for x, y in ((5, 6), (9, 10), (11, 4)): dot(im, x, y, DRESSED_L)
    return im


def slab_side():
    im = jitter(solid(DRESSED), 3, 72); r = random.Random(74)
    for x in range(1, 16, 2):
        for y in range(1, 15):
            if r.random() < .5: dot(im, x, y, sh(C(DRESSED), -r.randint(6, 12)))
    rect(im, (0, 0, 15, 0), DRESSED_L); rect(im, (0, 15, 15, 15), DRESSED_D)
    return im


# The supply crate: rough pine, battens at the ends, a stenciled lid and rope handles.
PINE, PINE_D, PINE_L = '#c29a5f', '#957240', '#d9b477'


def crate_side():
    im = grain(PINE, PINE_D, PINE_L, 81, across=True, knots=1)
    for y in (4, 9): rect(im, (0, y, 15, y), sh(C(PINE_D), -10))
    rect(im, (0, 0, 1, 15), PINE_D); rect(im, (14, 0, 15, 15), PINE_D); rect(im, (0, 0, 15, 0), PINE_D); rect(im, (0, 15, 15, 15), PINE_D)
    for x, y in ((1, 2), (14, 2), (1, 13), (14, 13), (1, 7), (14, 7)): dot(im, x, y, '#4a4a4a')
    return im


def crate_lid():
    """Three boards with a stenciled shipping mark: a diamond, a bar through it, and two lines of broken stencil figures below."""
    im = grain(PINE, PINE_D, PINE_L, 82, across=True)
    for y in (5, 10): rect(im, (0, y, 15, y), sh(C(PINE_D), -10))
    frame(im, (0, 0, 15, 15), C(PINE_D))
    ink = C('#34302a')
    for i in range(4):
        for x, y in ((7 - i, 1 + i), (8 + i, 1 + i), (7 - i, 8 - i), (8 + i, 8 - i)): dot(im, x, y, ink)
    rect(im, (5, 4, 10, 5), ink); dot(im, 7, 4, '#6e5d40'); dot(im, 8, 5, '#6e5d40')
    for x in (3, 4, 6, 8, 9, 11, 12): dot(im, x, 11, ink)
    for x in (3, 5, 6, 8, 10, 11): dot(im, x, 12, ink)
    for x in (4, 5, 9, 10): dot(im, x, 13, ink)
    return im


def crate_rope():
    im = solid('#b59e76'); px = im.load()
    for y in range(16):
        for x in range(16):
            if (x + y) % 3 == 0: px[x, y] = C('#8c7652')
            elif (x + y) % 3 == 1: px[x, y] = C('#cdb88e')
    return im


# The pack: khaki canvas on an ash frame, leather straps with steel buckles.
CANVAS, CANVAS_D, CANVAS_L = '#8a8256', '#6a643f', '#a39b6b'


def pack_canvas():
    im = jitter(solid(CANVAS), 5, 91); px = im.load()
    for y in range(16):
        for x in range(16):
            if (x * 3 + y) % 7 == 0: px[x, y] = sh(C(CANVAS_D), 6)
    for y in (3, 12): rect(im, (0, y, 15, y), CANVAS_D)
    rect(im, (4, 0, 5, 15), '#5a3a22'); rect(im, (10, 0, 11, 15), '#5a3a22'); rect(im, (4, 8, 5, 9), '#a8acb0'); rect(im, (10, 8, 11, 9), '#a8acb0')
    return im


def pack_flap():
    im = jitter(solid(CANVAS_L), 4, 92)
    frame(im, (0, 0, 15, 15), C(CANVAS_D)); rect(im, (1, 14, 14, 14), sh(C(CANVAS_D), -6))
    rect(im, (4, 0, 5, 15), '#5a3a22'); rect(im, (10, 0, 11, 15), '#5a3a22')
    return im


def pack_pocket():
    """The pack's side pocket. 0.4.846: its front, four pixels by five, is drawn in the sheet's corner as large as it is: the flap, its strap and the buckle."""
    im = jitter(solid(CANVAS), 4, 93)
    rect(im, (0, 0, 3, 1), CANVAS_L); rect(im, (0, 2, 3, 2), CANVAS_D); rect(im, (0, 4, 3, 4), CANVAS_D)
    rect(im, (1, 0, 2, 2), '#5a3a22'); rect(im, (1, 3, 2, 3), '#a8acb0')
    return im


def pack_frame():
    return grain('#bf9f6c', '#8f7448', '#d6b884', 94)


# Iron for the cistern: a ring on the curb and a chain over the edge, rust over black iron.
def cistern_iron():
    im = jitter(solid('#5e3a26'), 8, 101); r = random.Random(102)
    for _ in range(20): dot(im, r.randint(0, 15), r.randint(0, 15), r.choice(('#3a2418', '#8a5433', '#2b2b2b', '#4a4a48')))
    return im


def cistern_chain():
    """Links on a clear ground: one seen face on (an open loop) and one edge on (a bar), down the middle of the picture."""
    im = blank()
    for top in (0, 8):
        frame(im, (6, top, 9, top + 4), C('#6a4029')); dot(im, 6, top, '#8a5433'); dot(im, 9, top + 4, '#3a2418')
        rect(im, (7, top + 5, 8, top + 7), '#4e3020'); dot(im, 7, top + 5, '#8a5433')
    return im


# Light oak for the library steps.
LOAK, LOAK_D, LOAK_L = '#c9a571', '#a6834f', '#dcbd8a'


def steps_tread():
    im = grain(LOAK, LOAK_D, LOAK_L, 111, across=True)
    rect(im, (0, 0, 15, 0), LOAK_L); rect(im, (0, 15, 15, 15), LOAK_D)
    r = random.Random(112)
    for x in range(3, 13):
        if r.random() < .5: dot(im, x, r.randint(6, 9), sh(C(LOAK_L), 10))
    return im


def steps_side():
    im = grain(LOAK, LOAK_D, LOAK_L, 113)
    frame(im, (0, 0, 15, 15), C(LOAK_D))
    rect(im, (5, 3, 10, 4), '#5a4628'); rect(im, (5, 5, 10, 5), LOAK_L)
    return im


# The porter's chair: oxblood leather buttoned inside the hood, brass studs at its edges, a mahogany frame outside.
OX, OX_D, OX_L = '#5c1b1d', '#3c0f12', '#7a2a2b'


def porter_leather():
    """Buttoned leather: a button every four pixels in rows that step half across, and the soft swell of leather between them."""
    im = jitter(solid(OX), 3, 121); px = im.load()
    for y in range(16):
        for x in range(16):
            dx, dy = (x - (2 if (y // 4) % 2 else 0)) % 4, y % 4
            if (dx, dy) == (0, 0): px[x, y] = C('#36100f')
            elif (dx, dy) == (2, 2): px[x, y] = sh(C(OX), 10)
            elif (dx, dy) in ((1, 0), (0, 1)): px[x, y] = sh(C(OX_D), 18)
    return im


def porter_studs():
    im = jitter(solid(OX), 3, 122)
    rect(im, (0, 0, 15, 1), OX_D); rect(im, (0, 14, 15, 15), OX_D)
    for i in range(0, 16, 3):
        dot(im, i, 2, '#d8b65a'); dot(im, i, 13, '#d8b65a')
        if i + 1 < 16: dot(im, i + 1, 2, '#8c6c26'); dot(im, i + 1, 13, '#8c6c26')
    return im


def porter_wood():
    im = grain('#3d2018', '#26120d', '#552d22', 123)
    frame(im, (0, 0, 15, 15), C('#26120d')); frame(im, (2, 2, 13, 13), C('#26120d'))
    rect(im, (13, 3, 13, 13), '#5c3326'); rect(im, (3, 13, 13, 13), '#5c3326')
    return im


# The cupboard door: an old two-panel door painted cream, chipped to the pine at the edges, with a brass knob.
PAINT, PAINT_D, PAINT_L = '#d6cdb4', '#aea58c', '#e7dfc8'


def cupboard_half(top):
    """One half of a two-panel door: a raised panel in each, the paint chipped to the pine at the corners, the knob at the
    bottom half's top on the side away from the hinge."""
    im = jitter(solid(PAINT), 3, 131 if top else 132)
    frame(im, (0, 0, 15, 15), C(PAINT_D))
    rect(im, (0, 0, 0, 15), sh(C(PAINT_D), -10)); rect(im, (15, 0, 15, 15), sh(C(PAINT_D), -10))
    box = (3, 2, 12, 13) if top else (3, 2, 12, 13)
    frame(im, box, C(PAINT_D)); rect(im, (box[0] + 1, box[1] + 1, box[2] - 1, box[1] + 1), sh(C(PAINT_D), 12))
    rect(im, (box[2], box[1] + 1, box[2], box[3]), C(PAINT_L)); rect(im, (box[0] + 1, box[3], box[2], box[3]), C(PAINT_L))
    if not top:
        rect(im, (12, 0, 13, 0), '#c9a443'); dot(im, 12, 0, '#ead08a'); dot(im, 13, 0, '#8c6c26')
        for x, y in ((0, 15), (1, 15), (15, 14), (15, 15), (14, 15)): dot(im, x, y, BARE)
    else:
        rect(im, (12, 15, 13, 15), '#c9a443'); dot(im, 12, 15, '#ead08a')
        for x, y in ((0, 0), (15, 3), (15, 4)): dot(im, x, y, BARE)
    return im


def textures():
    pics = {'table_top': table_top(), 'table_wood': table_wood(), 'table_apron': table_apron(),
            'bench_paint': bench_paint(), 'bench_front': bench_front(), 'bench_lid': bench_lid(),
            'stand_glaze': stand_glaze(), 'stand_mouth': stand_mouth(), 'umbrella_cloth': umbrella_cloth(),
            'umbrella_crook': umbrella_crook(), 'cane_wood': cane_wood(),
            'hook_rail': hook_rail(), 'hook_brass': hook_brass(), 'hat_felt': hat_felt(),
            'coat_tweed': coat('#6d5c4a', '#4a3d31', '#8a7862', 43, 'tweed'),
            'coat_mac': coat('#4f5638', '#363b25', '#6a7250', 44, 'mac'),
            'coat_wool': coat('#2f3650', '#1f2438', '#444c6a', 46, 'wool'),
            'cabinet_side': cabinet_side(), 'cabinet_end': cabinet_end(False), 'cabinet_end_top': cabinet_end(True), 'cabinet_lower': cabinet_lower(), 'cabinet_upper': cabinet_upper(), 'cabinet_top': cabinet_top(),
            'loose_stone': loose_stone(), 'loose_stone_hole': loose_stone_hole(), 'loose_brick': loose_brick(),
            'slab_top': slab_top(), 'slab_side': slab_side(),
            'crate_side': crate_side(), 'crate_lid': crate_lid(), 'crate_rope': crate_rope(),
            'pack_canvas': pack_canvas(), 'pack_flap': pack_flap(), 'pack_pocket': pack_pocket(), 'pack_frame': pack_frame(),
            'cistern_iron': cistern_iron(), 'cistern_chain': cistern_chain(),
            'steps_tread': steps_tread(), 'steps_side': steps_side(),
            'porter_leather': porter_leather(), 'porter_studs': porter_studs(), 'porter_wood': porter_wood(),
            'cupboard_door_bottom': cupboard_half(False), 'cupboard_door_top': cupboard_half(True),
            'peg_rail': peg_rail(), 'peg_wood': peg_wood(), 'coat_canvas': coat_canvas(), 'scarf_knit': scarf_knit()}
    return {T + k + '.png': v for k, v in pics.items()}


SIDES = ('north', 'south', 'east', 'west'); FACES = SIDES + ('up', 'down')
FACING_Y = {'north': 0, 'east': 90, 'south': 180, 'west': 270}


def auto(face, f, t):
    """The uv the game gives a face that names none, from where its piece lies, moved back onto the picture where the piece reaches
    past the cell, and never larger than the picture."""
    x1, y1, z1 = f; x2, y2, z2 = t
    u0, v0, u1, v1 = {'down': (x1, 16 - z2, x2, 16 - z1), 'up': (x1, z1, x2, z2), 'north': (16 - x2, 16 - y2, 16 - x1, 16 - y1),
                      'south': (x1, 16 - y2, x2, 16 - y1), 'west': (z1, 16 - y2, z2, 16 - y1), 'east': (16 - z2, 16 - y2, 16 - z1, 16 - y1)}[face]
    def fit(a, b):
        if b - a > 16: return 0, 16
        if a < 0: return 0, b - a
        if b > 16: return 16 - (b - a), 16
        return a, b
    u0, u1 = fit(u0, u1); v0, v1 = fit(v0, v1)
    return [round(u0, 4), round(v0, 4), round(u1, 4), round(v1, 4)]


def el(f, t, tex, uv=None, skip=(), rot=None, shade=True):
    """One piece from f to t. tex is one picture for every face or a dict by face (missing faces are left off); uv names a face's
    own uv where the game's would not do."""
    uv = uv or {}; faces = {}
    for face in FACES:
        if face in skip: continue
        name = tex.get(face) if isinstance(tex, dict) else tex
        if not name: continue
        faces[face] = {'texture': '#' + name, 'uv': list(uv.get(face, auto(face, f, t)))}
    e = {'from': list(f), 'to': list(t), 'faces': faces}
    if rot: e['rotation'] = rot
    if not shade: e['shade'] = False
    return e


def model(parts, particle, extra=None):
    names = sorted({fc['texture'][1:] for p in parts for fc in p['faces'].values()})
    textures = {n: NS + T + n for n in names}; textures['particle'] = NS + T + particle
    m = {'textures': textures, 'elements': parts}
    if extra: m.update(extra)
    return m


def piece_hall_table():
    top = {'up': 'table_top', 'down': 'table_top', 'north': 'table_wood', 'south': 'table_wood', 'east': 'table_wood', 'west': 'table_wood'}
    parts = [el((0, 14, 0), (16, 16, 16), top, uv={'north': (0, 0, 16, 2), 'south': (0, 0, 16, 2), 'east': (0, 0, 16, 2), 'west': (0, 0, 16, 2)})]
    for x in (2, 13):
        for z in (2, 13): parts.append(el((x, 0, z), (x + 1, 14, z + 1), 'table_wood', skip=('up',)))
    apron = 'table_wood'
    parts.append(el((3, 11, 2), (13, 14, 3), {'north': 'table_apron', 'south': apron, 'down': apron}, uv={'north': (3, 0, 13, 3)}))
    parts.append(el((3, 11, 13), (13, 14, 14), {'north': apron, 'south': apron, 'down': apron}))
    for x in (2, 13): parts.append(el((x, 11, 3), (x + 1, 14, 13), {'east': apron, 'west': apron, 'down': apron}))
    return model(parts, 'table_wood')


def piece_shoe_bench():
    paint = 'bench_paint'
    parts = [el((0, 0, 6), (16, 7, 16), {'north': 'bench_front', 'south': paint, 'east': paint, 'west': paint, 'down': paint},
                uv={'north': (0, 0, 16, 7)}),
             el((0, 7, 5), (16, 8, 16), {'up': 'bench_lid', 'north': 'bench_front', 'south': paint, 'east': 'bench_front', 'west': 'bench_front', 'down': paint},
                uv={'up': (0, 0, 16, 11), 'north': (0, 8, 16, 9), 'east': (0, 8, 11, 9), 'west': (5, 8, 16, 9)})]
    return model(parts, paint)


def piece_umbrella_stand():
    parts = [el((5, 0, 9), (11, 12, 15), {'north': 'stand_glaze', 'south': 'stand_glaze', 'east': 'stand_glaze', 'west': 'stand_glaze',
                                         'up': 'stand_mouth', 'down': 'stand_glaze'}, uv={'up': (5, 5, 11, 11), 'down': (0, 12, 6, 16)})]
    lean = {'origin': [7.5, 12, 12], 'axis': 'z', 'angle': 22.5}
    parts += [el((6.5, 6, 10.5), (8.5, 19, 12.5), 'umbrella_cloth', rot=lean, uv={'up': (7, 1, 9, 3), 'down': (7, 14, 9, 16),
                 'north': (7, 1, 9, 14), 'south': (7, 1, 9, 14), 'east': (7, 1, 9, 14), 'west': (7, 1, 9, 14)}),
              el((7.25, 19, 11.25), (7.75, 21, 11.75), 'umbrella_crook', rot=lean, skip=('up', 'down'), uv={s: (3, 3, 3.5, 5) for s in SIDES}),
              el((7, 21, 11), (10.5, 22.5, 12), 'umbrella_crook', rot=lean, uv={s: (4, 4, 7.5, 5.5) for s in SIDES} | {'up': (4, 6, 7.5, 7), 'down': (4, 6, 7.5, 7)}),
              el((9.5, 18.5, 11), (10.5, 21, 12), 'umbrella_crook', rot=lean, skip=('up',), uv={s: (9, 4, 10, 6.5) for s in SIDES} | {'down': (0, 0, 1, 1)})]
    tilt = {'origin': [9.5, 6, 12], 'axis': 'x', 'angle': -22.5}
    parts += [el((9, 6, 11.5), (10, 20, 12.5), 'cane_wood', rot=tilt, skip=('down',),
                 uv={'north': (7, 0, 8, 16), 'south': (7, 0, 8, 16), 'east': (7, 0, 8, 16), 'west': (7, 0, 8, 16), 'up': (7, 0, 8, 1)}),
              el((8.5, 20, 11), (10.5, 21.5, 13), 'cane_wood', rot=tilt, uv={'north': (0, 0, 2, 2), 'south': (0, 0, 2, 2), 'east': (0, 0, 2, 2),
                 'west': (0, 0, 2, 2), 'up': (2, 2, 4, 4), 'down': (2, 2, 4, 4)})]
    return model(parts, 'stand_glaze')


COATS = (('coat_tweed', .5, 12.75), ('coat_mac', 5.25, 12.25), ('coat_wool', 10, 12.75))


def piece_coat_hooks():
    """The board, the shelf on two brackets with a felt hat on it, and three coats on their hooks, the middle one hung over the
    other two so no two cloths lie in one plane."""
    parts = [el((0, 6, 15), (16, 10, 16), 'hook_rail', skip=('south',), uv={'north': (0, 6, 16, 10)}),
             el((0, 12, 10), (16, 13, 16), 'hook_rail', skip=('south',)),
             el((1, 9, 12), (2, 12, 15), 'hook_rail', skip=('south', 'up')), el((14, 9, 12), (15, 12, 15), 'hook_rail', skip=('south', 'up'))]
    for name, x0, z0 in COATS:
        hx = x0 + 2.25
        parts.append(el((hx, 8, 12), (hx + 1, 9, 15), 'hook_brass', skip=('south',)))
        parts.append(el((hx, 9, 11.5), (hx + 1, 10.5, 12.5), 'hook_brass', skip=('down',)))
        parts.append(el((x0 - .25, 6, z0 - .25), (x0 + 5.75, 8.5, 15.25), name, skip=('south',),
                        uv={'north': (5, 1.5, 11, 4), 'up': (5, 0, 11, 2.5)}))
        parts.append(el((x0, -6, z0), (x0 + 5.5, 6, 15), name, skip=('south', 'up'), uv={'north': (5, 4, 10.5, 16)}))
    parts += [el((9.5, 13, 11.5), (13.5, 15.5, 15), 'hat_felt', skip=('down',), uv={'north': (0, 8.5, 4, 11), 'south': (4, 8.5, 8, 11),
              'east': (0, 8.5, 3.5, 11), 'west': (4, 8.5, 7.5, 11), 'up': (2, 2, 6, 5.5)}),
              el((8.5, 13, 10.5), (14.5, 13.5, 16), 'hat_felt', uv={'north': (0, 0, 6, .5), 'south': (0, 0, 6, .5), 'east': (0, 0, 5.5, .5),
              'west': (0, 0, 5.5, .5), 'up': (1, 1, 7, 6.5), 'down': (1, 1, 7, 6.5)})]
    return model(parts, 'hook_rail')


def piece_coat_rail():
    """A board along the wall with four turned pegs: a work coat hung on the first, a scarf looped over the third, the others bare.
    No shelf: it reaches no higher than its pegs."""
    parts = [el((0, 7, 15), (16, 10, 16), 'peg_rail', skip=('south',), uv={'north': (0, 6, 16, 9), 'up': (0, 0, 16, 1), 'down': (0, 15, 16, 16)})]
    for x in (1.5, 5.5, 9.5, 13.5):
        parts.append(el((x, 8, 12.5), (x + 1, 9, 15), 'peg_wood', skip=('south',), uv={'north': (6, 6, 10, 10)}))
        parts.append(el((x - .25, 7.75, 11.75), (x + 1.25, 9.25, 12.5), 'peg_wood', uv={'north': (5, 5, 11, 11)}))
    # The coat on the first peg, its shoulders over the peg and its body hung down the wall.
    parts.append(el((-.5, 6, 11.25), (5.5, 8.75, 15.25), 'coat_canvas', skip=('south',), uv={'north': (5, 1.5, 11, 4.25), 'up': (5, 0, 11, 4)}))
    parts.append(el((-.25, -7, 12), (5.25, 6, 15), 'coat_canvas', skip=('south', 'up'), uv={'north': (5, 3, 10.5, 16)}))
    # The scarf over the third peg: the loop over it and its two ends, one longer, hung a little apart.
    parts.append(el((8.75, 9.25, 11.25), (11.25, 10.25, 13), 'scarf_knit', uv={'north': (2, 0, 4.5, 1), 'up': (2, 0, 4.5, 1.75)}))
    parts.append(el((8.75, -3, 11.5), (10, 9.25, 12.5), 'scarf_knit', skip=('up',), uv={'north': (0, 2, 1.25, 16), 'south': (0, 2, 1.25, 16)}))
    parts.append(el((10.25, 0, 11.75), (11.5, 9.25, 12.75), 'scarf_knit', skip=('up',), uv={'north': (6, 6.75, 7.25, 16), 'south': (6, 6.75, 7.25, 16)}))
    return model(parts, 'peg_rail')


def piece_hall_cabinet(upper):
    end = 'cabinet_end_top' if upper else 'cabinet_end'; side = {'east': end, 'west': end, 'south': 'cabinet_side'}
    if not upper:
        parts = [el((0, 0, 6), (16, 16, 16), dict(side, north='cabinet_lower', down='cabinet_side'),
                    uv={'east': (0, 0, 10, 16), 'west': (0, 0, 10, 16), 'north': (0, 0, 16, 16)})]
        return model(parts, 'cabinet_side')
    parts = [el((0, 0, 6), (16, 11, 16), dict(side, north='cabinet_upper'), uv={'east': (0, 5, 10, 16), 'west': (0, 5, 10, 16), 'north': (0, 5, 16, 16)}),
             el((0, 11, 5), (16, 12, 16), {'north': 'cabinet_upper', 'east': 'cabinet_upper', 'west': 'cabinet_upper', 'up': 'cabinet_top',
                                         'down': 'cabinet_top', 'south': 'cabinet_side'},
                uv={'north': (0, 4, 16, 5), 'east': (0, 4, 11, 5), 'west': (5, 4, 16, 5), 'up': (0, 0, 16, 11), 'down': (0, 0, 16, 1)})]
    return model(parts, 'cabinet_side')


def piece_loose_stone(drawn):
    """A wall block whose other faces are the wall's own picture, and, drawn, the stone itself a hand's width out of its socket."""
    face = 'loose_stone_hole' if drawn else 'loose_stone'
    parts = [el((0, 0, 0), (16, 16, 16), {'north': face, 'south': 'wall', 'east': 'wall', 'west': 'wall', 'up': 'wall', 'down': 'wall'})]
    for k, fc in parts[0]['faces'].items(): fc['cullface'] = k
    if drawn:
        parts.append(el((0, 9, -4), (15, 16, 0), {'north': 'loose_stone', 'east': 'loose_brick', 'west': 'loose_brick', 'up': 'loose_brick',
                                                 'down': 'loose_brick'}, uv={'north': (1, 0, 16, 7), 'east': (0, 0, 4, 7), 'west': (0, 0, 4, 7),
                                                                             'up': (0, 0, 15, 4), 'down': (0, 0, 15, 4)}))
    m = model(parts, 'loose_brick')
    m['textures']['wall'] = NS + 'block/hall_stone/ashlar'
    return m


def piece_slab():
    parts = [el((0, 14, 0), (16, 16, 16), {'up': 'slab_top', 'down': 'slab_top', 'north': 'slab_side', 'south': 'slab_side', 'east': 'slab_side', 'west': 'slab_side'}),
             el((0, 0, 0), (2, 14, 16), 'slab_side', skip=('up',)), el((14, 0, 0), (16, 14, 16), 'slab_side', skip=('up',))]
    return model(parts, 'slab_side')


def piece_supply_crate():
    parts = [el((1, 0, 1), (15, 14, 15), {'north': 'crate_side', 'south': 'crate_side', 'east': 'crate_side', 'west': 'crate_side', 'up': 'crate_lid', 'down': 'crate_side'},
                uv={s: (1, 2, 15, 16) for s in SIDES} | {'up': (1, 1, 15, 15), 'down': (1, 1, 15, 15)})]
    for x0, x1 in ((0, 1), (15, 16)):
        parts += [el((x0, 9, 5), (x1, 10, 11), 'crate_rope'), el((x0, 10, 5), (x1, 11, 6), 'crate_rope', skip=('down',)),
                  el((x0, 10, 10), (x1, 11, 11), 'crate_rope', skip=('down',))]
    return model(parts, 'crate_side')


def piece_pack_frame():
    lean = {'origin': [8, 0, 11], 'axis': 'x', 'angle': 22.5}
    parts = [el((2, 0, 10), (3, 13, 11), 'pack_frame', rot=lean), el((13, 0, 10), (14, 13, 11), 'pack_frame', rot=lean),
             el((3, 2, 10), (13, 3, 11), 'pack_frame', rot=lean), el((3, 11, 10), (13, 12, 11), 'pack_frame', rot=lean),
             el((3, 1, 4), (13, 11, 10), {'north': 'pack_canvas', 'east': 'pack_canvas', 'west': 'pack_canvas', 'down': 'pack_canvas', 'south': 'pack_canvas'},
                rot=lean, uv={'north': (3, 3, 13, 13), 'east': (0, 3, 6, 13), 'west': (10, 3, 16, 13)}),
             el((3, 11, 4), (13, 12, 10), {'up': 'pack_flap', 'north': 'pack_flap', 'east': 'pack_flap', 'west': 'pack_flap'}, rot=lean,
                uv={'up': (3, 4, 13, 10), 'north': (3, 0, 13, 1), 'east': (0, 0, 6, 1), 'west': (0, 0, 6, 1)}),
             el((3, 7.5, 3.5), (13, 11, 4), {'north': 'pack_flap', 'east': 'pack_flap', 'west': 'pack_flap', 'down': 'pack_flap'}, rot=lean,
                uv={'north': (3, 11, 13, 14.5), 'down': (3, 14, 13, 14.5)}),
             el((13, 2, 5), (14.5, 7, 9), {'east': 'pack_pocket', 'north': 'pack_pocket', 'south': 'pack_pocket', 'up': 'pack_pocket', 'down': 'pack_pocket'},
                rot=lean, uv={'east': (0, 0, 4, 5)})]
    return model(parts, 'pack_canvas')


def piece_cistern_chain():
    iron = 'cistern_iron'
    parts = [el((5, 0, 5), (11, 1, 6), iron), el((5, 0, 10), (11, 1, 11), iron), el((5, 0, 6), (6, 1, 10), iron), el((10, 0, 6), (11, 1, 10), iron),
             el((7, 0, 9), (9, 1.5, 12), iron),
             el((6, .1, -1.5), (10, .1, 5), {'up': 'cistern_chain', 'down': 'cistern_chain'}, uv={'up': (6, 0, 10, 6.5), 'down': (6, 0, 10, 6.5)}, shade=False),
             el((6, -16, -1.5), (10, 0, -1.5), {'north': 'cistern_chain', 'south': 'cistern_chain'}, uv={'north': (6, 0, 10, 16), 'south': (6, 0, 10, 16)}, shade=False),
             el((8, -16, -3.5), (8, 0, .5), {'east': 'cistern_chain', 'west': 'cistern_chain'}, uv={'east': (6, 0, 10, 16), 'west': (6, 0, 10, 16)}, shade=False)]
    return model(parts, iron, {'ambientocclusion': False})


def piece_library_steps():
    side, tread = 'steps_side', 'steps_tread'
    parts = [el((1, 4, 1), (15, 6, 8), tread, uv={'north': (1, 0, 15, 2), 'south': (1, 0, 15, 2)}),
             el((1, 10, 8), (15, 12, 15), tread, uv={'north': (1, 0, 15, 2), 'south': (1, 0, 15, 2)})]
    for x in (0, 15):
        parts += [el((x, 0, 1), (x + 1, 6, 8), side, uv={'east': (8, 10, 15, 16), 'west': (1, 10, 8, 16)}),
                  el((x, 0, 8), (x + 1, 12, 15), side, uv={'east': (1, 4, 8, 16), 'west': (8, 4, 15, 16)})]
    parts.append(el((1, 6, 8), (15, 10, 9), side, skip=('up', 'down')))
    return model(parts, tread)


def piece_porter_chair(upper):
    wood, leather, studs = 'porter_wood', 'porter_leather', 'porter_studs'
    if not upper:
        parts = [el((1, 0, 2), (15, 7, 14), {'north': wood, 'down': wood}, uv={'north': (1, 2, 15, 9)}),
                 el((1, 7, 1), (15, 9, 14), {'up': leather, 'north': studs, 'down': leather}, uv={'north': (1, 0, 15, 2)}),
                 el((0, 0, 14), (16, 16, 16), {'south': wood, 'down': wood}),
                 el((1, 9, 13), (15, 16, 14), {'north': leather}),
                 el((0, 0, 1), (1, 16, 16), {'west': wood, 'east': leather, 'north': studs, 'down': wood}, uv={'north': (0, 0, 1, 16)}),
                 el((15, 0, 1), (16, 16, 16), {'east': wood, 'west': leather, 'north': studs, 'down': wood}, uv={'north': (0, 0, 1, 16)})]
        return model(parts, wood)
    parts = [el((0, 0, 14), (16, 14, 16), {'south': wood}),
             el((1, 0, 13), (15, 12, 14), {'north': leather}),
             el((0, 0, 1), (1, 12, 16), {'west': wood, 'east': leather, 'north': studs}, uv={'north': (0, 0, 1, 12)}),
             el((15, 0, 1), (16, 12, 16), {'east': wood, 'west': leather, 'north': studs}, uv={'north': (0, 0, 1, 12)}),
             el((0, 12, 1), (16, 14, 16), {'up': wood, 'down': leather, 'north': studs, 'east': wood, 'west': wood},
                uv={'north': (0, 0, 16, 2), 'east': (1, 2, 16, 4), 'west': (0, 2, 15, 4)})]
    return model(parts, wood)


DOORS = ('bottom_left', 'bottom_left_open', 'bottom_right', 'bottom_right_open', 'top_left', 'top_left_open', 'top_right', 'top_right_open')


def piece_cupboard_door(kind):
    return {'parent': 'minecraft:block/door_' + kind, 'render_type': 'minecraft:cutout',
            'textures': {'bottom': NS + T + 'cupboard_door_bottom', 'top': NS + T + 'cupboard_door_top'}}


KINDS = ('hall_table', 'shoe_bench', 'umbrella_stand', 'coat_hooks', 'hall_cabinet', 'slab', 'supply_crate', 'pack_frame', 'cistern_chain',
         'library_steps', 'porter_chair', 'coat_rail')
TALL = ('hall_cabinet', 'porter_chair')


def models():
    """Every model by its name, the block's kinds first (the name is the kind's), then the cupboard door's eight."""
    out = {'hall_table': piece_hall_table(), 'shoe_bench': piece_shoe_bench(), 'umbrella_stand': piece_umbrella_stand(), 'coat_hooks': piece_coat_hooks(),
           'hall_cabinet': piece_hall_cabinet(False), 'hall_cabinet_top': piece_hall_cabinet(True), 'slab': piece_slab(), 'supply_crate': piece_supply_crate(),
           'pack_frame': piece_pack_frame(), 'cistern_chain': piece_cistern_chain(), 'library_steps': piece_library_steps(),
           'porter_chair': piece_porter_chair(False), 'porter_chair_top': piece_porter_chair(True),
           'loose_stone': piece_loose_stone(False), 'loose_stone_drawn': piece_loose_stone(True), 'coat_rail': piece_coat_rail()}
    for name in ('coat_hooks', 'cistern_chain', 'umbrella_stand', 'pack_frame', 'coat_rail'): out[name]['render_type'] = 'minecraft:cutout'
    out.update({'cupboard_door_' + k: piece_cupboard_door(k) for k in DOORS})
    return out


# The block's kinds, in the order of HallFurnitureBlock.Kind: each is drawn by the model of its own name.
BLOCK_KINDS = ('hall_table', 'shoe_bench', 'umbrella_stand', 'coat_hooks', 'hall_cabinet', 'hall_cabinet_top', 'slab', 'supply_crate', 'pack_frame',
               'cistern_chain', 'library_steps', 'porter_chair', 'porter_chair_top', 'loose_stone', 'loose_stone_drawn', 'coat_rail')
# The cupboard door turns as every door does: by its facing, its hinge, and whether it stands open.
DOOR_Y = {('east', 'left', False): 0, ('east', 'left', True): 90, ('east', 'right', False): 0, ('east', 'right', True): 270,
          ('north', 'left', False): 270, ('north', 'left', True): 0, ('north', 'right', False): 270, ('north', 'right', True): 180,
          ('south', 'left', False): 90, ('south', 'left', True): 180, ('south', 'right', False): 90, ('south', 'right', True): 0,
          ('west', 'left', False): 180, ('west', 'left', True): 270, ('west', 'right', False): 180, ('west', 'right', True): 90}


def files():
    out = {f'models/block/hall_furniture/{name}.json': m for name, m in models().items()}
    variants = {}
    for kind in BLOCK_KINDS:
        for facing, y in FACING_Y.items():
            v = {'model': NS + 'block/hall_furniture/' + kind}
            if y: v['y'] = y
            variants[f'facing={facing},kind={kind}'] = v
    out['blockstates/hall_furniture.json'] = {'variants': variants}
    doors = {}
    for (facing, hinge, opened), y in DOOR_Y.items():
        for half, part in (('lower', 'bottom'), ('upper', 'top')):
            v = {'model': NS + f'block/hall_furniture/cupboard_door_{part}_{hinge}' + ('_open' if opened else '')}
            if y: v['y'] = y
            doors[f'facing={facing},half={half},hinge={hinge},open={str(opened).lower()}'] = v
    out['blockstates/cupboard_door.json'] = {'variants': doors}
    return out


NAMES = {'block.the_oldest_house.hall_furniture': 'Hall Furniture', 'block.the_oldest_house.cupboard_door': 'Cupboard Door'}


def main():
    check = argparse.ArgumentParser(description=__doc__); check.add_argument('--check', action='store_true'); check = check.parse_args().check
    images, data = textures(), files()
    folder = A / 'textures' / T
    if check:
        stray = sorted(p.name for p in folder.glob('*.png') if T + p.name not in images)
        assert not stray, f'pictures nothing draws: {stray}'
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
    print(('Verified' if check else 'Drew') + f' the hall furniture: {len(images)} textures, {len(data)} models and states.')


if __name__ == '__main__':
    main()

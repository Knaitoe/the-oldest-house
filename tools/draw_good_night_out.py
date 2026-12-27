"""0.4.810, A Good Night Out: the club's own things (ClubBlock), drawn facing north.

A folding table (standing, turned over on its side for cover, and broken); a folding chair (standing, with a man's jacket over its back,
knocked over, and broken); a speaker cabinet (whole and smashed in); the wood panelling on the walls (whole and splintered); a folding
partition (standing and broken down); a stack of delivery crates (stacked and burst); the breach wall (plaster and studwork, and the
rubble when it has been gone through); the stage's front edge (whole and torn loose); the bar's padded front; a man's jacket on the
floor; pans on the kitchen's counter (stacked and knocked down); the coat hooks (coats on them, and bare); glasses; and the club's
paper, flat on its walls: the dance-night poster on the back lot's bricks and the bar's price card in the lobby.

For the review of December 15: the club's outside (BRICK: its own brick four ways, the damp course, the parapet's coping, a drainpipe,
the toilet's window, the kitchen's extractor, the sign over the back door, the lintel; OUTWALL, the kitchen's outer wall, tiled in and
brick out), the back lot (YARD: tarmac four ways, the lot's own wall, the bulkhead lamp, two bins, crates of empties, the dark where the
woods close up; FENCE, posts and chain-link two high), the kitchen (KITCHEN: the sink, shelving, the hood and its duct, the prep table, the pass),
the doors (DOOR: the kitchen's swing door and the fire door, whole, open and broken), the stage (BAND: a tinsel backdrop, a mic stand, an
amp, a drum kit; its top in boards), a mirror ball, the club's card, three more papers for the long walls, and the drinks and the jacket
as things of their own (item textures and models, and the jacket's worn layer).

The broken states lie low and nothing stands in the way of feet in them (ClubBlock), so no combination of damage closes an exit.
--check verifies everything."""
from pathlib import Path
from PIL import Image, ImageDraw
import argparse, functools, json, math, random
import flicker
import looks
import redrawn

ROOT = Path(__file__).resolve().parents[1]; A = ROOT / 'src/main/resources/assets/the_oldest_house'; NS = 'the_oldest_house:'
T = 'block/good_night_out/'
KINDS = ['table', 'chair', 'speaker', 'panel', 'partition', 'crate', 'wall', 'stage_edge', 'bar', 'coat', 'pans', 'hooks', 'glasses', 'poster', 'card',
         'screen', 'floor', 'ceiling', 'sconce', 'shelf', 'counter', 'stove', 'menu', 'host', 'brick', 'outwall', 'yard', 'fence', 'kitchen', 'door', 'band']
STAGES = {'table': 3, 'chair': 4, 'speaker': 2, 'panel': 2, 'partition': 2, 'crate': 2, 'wall': 2, 'stage_edge': 2, 'bar': 2, 'coat': 1,
          'pans': 2, 'hooks': 2, 'glasses': 1, 'poster': 1, 'card': 1, 'screen': 2, 'floor': 1, 'ceiling': 1, 'sconce': 1, 'shelf': 1,
          'counter': 1, 'stove': 1, 'menu': 1, 'host': 1, 'brick': 1, 'outwall': 1, 'yard': 1, 'fence': 1, 'kitchen': 1, 'door': 3, 'band': 1}
# The kinds whose VAR is the thing itself, all sixteen of it (or as many as there are): no wall course, no break.
FULL_VAR = {'brick': 16, 'outwall': 16, 'yard': 16, 'fence': 7, 'kitchen': 7, 'band': 8}


def rng(name):
    return random.Random(sum(ord(c) * (i + 1) for i, c in enumerate(name)))


def plain(colour, edge=None):
    im = Image.new('RGBA', (16, 16), colour); d = ImageDraw.Draw(im)
    if edge: d.rectangle((0, 0, 15, 15), outline=edge)
    return im


def grain(base, dark, light, name, vertical=True):
    """Wood: streaks two to six pixels long, darker and lighter, along the grain, which go on over the picture's edge. 0.4.846: it had been single dots
    thrown over the board, which read as grit."""
    im = plain(base); px = im.load(); r = rng(name)
    for i in range(16):
        k, left = r.randrange(16), 16
        while left > 3:
            n, c = r.randint(2, 6), dark if r.random() < .6 else light
            if r.random() < .55:
                for j in range(n): px[(i, (k + j) % 16) if vertical else ((k + j) % 16, i)] = hexa(c) if isinstance(c, str) else c
            gap = n + r.randint(2, 5); k += gap; left -= gap
    return im


def panel_whole():
    im = grain('#7a5232', '#5e3d22', '#8c6440', 'panel')
    d = ImageDraw.Draw(im)
    for x in (0, 4, 8, 12): d.line((x, 0, x, 15), fill='#4a301a')
    d.line((0, 15, 15, 15), fill='#3a2614')
    return im


def panel_splintered():
    im = panel_whole(); d = ImageDraw.Draw(im); r = rng('splinter')
    cracks = [(6, 0), (7, 3), (5, 6), (8, 9), (6, 12), (7, 15)]
    d.line(cracks, fill='#1a120a', width=2)
    for x, y in cracks[1:-1]:
        d.point((x + 2, y), fill='#c8a070'); d.point((x - 2, y + 1), fill='#c8a070')
    for _ in range(10): d.point((r.randrange(3, 11), r.randrange(16)), fill='#d6b07c')
    return im


def speaker(broken):
    im = plain('#1a1a1c', '#5a4632'); d = ImageDraw.Draw(im)
    d.rectangle((1, 1, 14, 14), outline='#2c2c30')
    if not broken:
        d.ellipse((3, 6, 12, 15), fill='#0c0c0e', outline='#3a3a40'); d.ellipse((6, 9, 9, 12), fill='#2a2a2e')
        d.ellipse((5, 2, 10, 5), fill='#0c0c0e', outline='#3a3a40'); d.point((13, 2), fill='#c89040')
    else:
        d.polygon([(3, 6), (9, 4), (13, 9), (11, 15), (4, 14)], fill='#060606')
        d.line([(5, 8), (8, 11), (12, 10)], fill='#8a4a2a'); d.line([(4, 12), (7, 10)], fill='#b0a090')
        d.point((10, 6), fill='#c8b080'); d.point((6, 13), fill='#c8b080')
    return im


def formica():
    im = plain('#c8c0a8', '#9a927a'); d = ImageDraw.Draw(im); r = rng('formica')
    for _ in range(18): d.point((r.randrange(1, 15), r.randrange(1, 15)), fill='#b4ac94')
    return im


def vinyl(colour, seam):
    im = plain(colour); d = ImageDraw.Draw(im)
    for y in (3, 8, 13): d.line((0, y, 15, y), fill=seam)
    for x, y in ((4, 1), (12, 6), (7, 11)): d.point((x, y), fill=seam)
    return im


def crate():
    im = plain('#2a4a7a', '#1a2e4e'); d = ImageDraw.Draw(im)
    for x in (4, 8, 12): d.line((x, 3, x, 13), fill='#1a2e4e')
    d.rectangle((5, 1, 10, 2), fill='#10203a')
    return im


def plaster():
    im = plain('#d4cbb4'); d = ImageDraw.Draw(im); r = rng('plaster')
    for _ in range(26): d.point((r.randrange(16), r.randrange(16)), fill=r.choice(('#c4bba4', '#ddd5c0')))
    return im


def rubble():
    im = plain('#00000000'); d = ImageDraw.Draw(im); r = rng('rubble')
    for _ in range(30):
        x, y = r.randrange(16), r.randrange(16); c = r.choice(('#d4cbb4', '#a89f88', '#7a5232', '#5e3d22', '#3a3a3a'))
        d.rectangle((x, y, min(15, x + r.randrange(3)), min(15, y + r.randrange(2))), fill=c)
    return im


def splinters():
    im = plain('#00000000'); d = ImageDraw.Draw(im); r = rng('splinters')
    for _ in range(14):
        x, y = r.randrange(14), r.randrange(16); d.line((x, y, x + r.randrange(2, 5), y + r.randrange(-1, 2)), fill=r.choice(('#7a5232', '#c8a070', '#5e3d22', '#c8c0a8')))
    return im


def trim():
    im = grain('#4a2e1a', '#36200f', '#5c3a22', 'trim', vertical=False); d = ImageDraw.Draw(im)
    d.line((0, 0, 15, 0), fill='#c8a050'); d.line((0, 15, 15, 15), fill='#26160a')
    return im


WOOL = {'m': '#3e3f43', 'l': '#505157', 'd': '#2c2d31', 'k': '#1c1d20', 'c': '#5c5d64', 'b': '#8e8c86', 'r': '#7a3030', 'R': '#5e2424', 't': '#d8d0b8'}


@functools.lru_cache(None)
def jacket():
    """The gray jacket: from behind, hung over a chair (collar, sleeves down either side, the seam down its back), its tail; dropped on the floor, open, with
    its red lining showing at the neck, a row of buttons and two pockets; a sleeve by itself; its edges."""
    return sheet('coat', 32, back=redrawn.art('''
        mlcccccccdm
        lldddddddmd
        mdmmmmmmmkd
        mdlmmmmmmkd
        mdlmmmmmmkd
        mdlmmdmmmkd
        mdlmmdmmmkd
        mdlmmdmmmkd
        ldlmmdmmmkl
        ddlmmdmmmkd''', WOOL), tail=redrawn.art('''
        lmmmmdmmmd
        lmmmmdmmmd
        lmmmmdmmmd
        ddddddkddk''', WOOL), spread=redrawn.art('''
        lllccrrccmmm
        lmmcRrrcdmmd
        lmmdccccdmmd
        lmmmdcckmmmd
        lmmmmmbkmmmd
        lmdddmmkdddd
        lmmmmmbkmmmd
        lmmmmmmkmmmd
        lmmmmmbkmmmd
        dddddddkdddk''', WOOL), sleeve=redrawn.art('''
        cdlll
        cdmmm
        kkddd''', WOOL), edge=redrawn.art('ld\nmd\nmd\nmd\nmd\nmd\nmd\nmd\nld\ndk', WOOL), hem=redrawn.art('mmmmmmmmmmmm\ndddddddddddd', WOOL))


def lining():
    """The jacket from the front as it hangs over a chair, open: its red lining, the maker's tab at the neck."""
    return page((0, 0, redrawn.art('''
        lcccccccccmm
        lcRrrttrRcmm
        mdRrrrrrRdmm
        mdRrrRrrRdmm
        mdRrrRrrRdmm
        mdRrrRrrRdmm
        mdRrrRrrRdmm
        mdRrrRrrRdmm
        mdRrrRrrRdmm
        kkRRRRRRRkkk''', WOOL)))


def steel():
    im = plain('#9a9ea4', '#6a6e74'); d = ImageDraw.Draw(im); d.line((2, 3, 13, 3), fill='#c4c8ce'); return im


def glass():
    """The glasses left on the tables, three pixels wide: a pint with its head on, a long drink with a slice of lime, a short one, each on its thick foot,
    clear above the drink. The second row holds their tops, the last the wine glasses a pixel wide."""
    ink = {'r': '#dfeaf0', 'f': '#f6efdc', 'F': '#e2d6b8', 'b': '#d09a3a', 'B': '#a8741e', 't': '#c2d8d4', 'T': '#a8c2be', 'l': '#9aba4a', 'w': '#a4561e', 'W': '#7e3e14', 'v': '#7a1c2a'}
    return page((0, 0, redrawn.art('''
        fFfr.rr.r
        bbBr.rr.r
        bbBtlTwwW
        bbBttTrrr
        rrrttT...
        ...rrr...''', ink)), (0, 6, redrawn.art('fffrrrrrr\nfffrlrrwr\nffFrrrrrr', ink)), (0, 9, redrawn.art('r\nv\nr', ink)))


# A small capital font, three pixels by five, for the club's printed paper.
GLYPHS = {
    'A': '010101111101101', 'B': '110101110101110', 'C': '011100100100011', 'D': '110101101101110', 'E': '111100110100111',
    'F': '111100110100100', 'G': '011100101101011', 'H': '101101111101101', 'I': '111010010010111', 'K': '101101110101101',
    'L': '100100100100111', 'M': '101111111101101', 'N': '110101101101101', 'O': '010101101101010', 'P': '110101110100100',
    'R': '110101110101101', 'S': '011100010001110', 'T': '111010010010010', 'U': '101101101101111', 'V': '101101101101010',
    'W': '101101111111101', 'Y': '101101010010010', '0': '111101101101111', '1': '010110010010111', '2': '110001010100111',
    '3': '110001010001110', '4': '101101111001001', '5': '111100110001110', '6': '011100111101111', '7': '111001010010010',
    '8': '111101111101111', '9': '111101111001110', '.': '000000000000010', ':': '000010000010000', '-': '000000111000000',
    '&': '010101010101011', ' ': '000000000000000', 'X': '101101010101101'}


def write(d, x, y, text, ink, scale=1):
    """Prints text in the small font from its top left; returns the x after it."""
    for ch in text:
        g = GLYPHS[ch]
        for i, bit in enumerate(g):
            if bit == '1':
                cx, cy = x + (i % 3) * scale, y + (i // 3) * scale
                d.rectangle((cx, cy, cx + scale - 1, cy + scale - 1), fill=ink)
        x += 4 * scale
    return x


def centred(d, y, text, ink, x0, x1, scale=1):
    width = len(text) * 4 * scale - scale
    return write(d, x0 + (x1 - x0 + 1 - width) // 2, y, text, ink, scale)


# ---- 0.4.846: a pixel of a picture is a pixel of the model ----
# Most of the club's small things had their whole picture of sixteen pixels laid on each face, however small, so that a bin's pixels were finer than the
# wall's behind it and a tap was a smear. Their pictures are drawn at the size of the faces now, one or several on a picture, and cut() lays them on.
def page(*patches):
    """Drawings side by side on one picture, each at its place: (across, down, drawing). What is left free takes the color beside it."""
    im = Image.new('RGBA', (16, 16)); boxes = []
    for x, y, one in patches:
        assert x + one.width <= 16 and y + one.height <= 16 and not any(x < a + w and a < x + one.width and y < c + h and c < y + one.height for a, c, w, h in boxes), (x, y, one.size)
        im.paste(one, (x, y)); boxes.append((x, y, *one.size))
    src = im.copy()
    for y in range(16):
        for x in range(16):
            if not any(a <= x < a + w and c <= y < c + h for a, c, w, h in boxes):
                _, a, c, w, h = min((max(a - x, 0, x - a - w + 1) + max(c - y, 0, y - c - h + 1), a, c, w, h) for a, c, w, h in boxes)
                im.putpixel((x, y), src.getpixel((min(max(x, a), a + w - 1), min(max(y, c), c + h - 1))))
    return im


def field(w, h, color, light=0, dark=0, seed=None, spread=0):
    """A plain face w by h: its upper and left edge lighter, its lower and right one darker."""
    im = Image.new('RGBA', (w, h), color); px = im.load(); r = random.Random(seed if seed is not None else f'{color} {w} {h}')
    for y in range(h):
        for x in range(w):
            k = -dark if dark and (x == w - 1 and w > 1 or y == h - 1 and h > 1) else light if light and (y == 0 or x == 0) else 0
            px[x, y] = shade(color, k + (r.randint(-spread, spread) if spread else 0))
    return im


def sheet(name, size, **faces):
    """Several drawings of faces on one picture under one of the club's names, which finds each of them its place (redrawn.Sheet)."""
    s = redrawn.Sheet(T + name, size)
    for k, im in faces.items(): s.put(k, im)
    return s


def laid(on, key, a, b, all_=None, rot=None, **faces):
    """An element whose faces are drawings of such a sheet, which the model calls `key`."""
    e = redrawn.part(on, a, b, all_, spin=rot, **faces)
    for f in e['faces'].values():
        if f['texture'] == '#s': f['texture'] = '#' + key
    return e


def vessel(w, h, light, mid, dark, rim, foot):
    """The side of a round pot: its rim, the light down its left, the shadow down its right, its foot."""
    im = Image.new('RGBA', (w, h), mid); d = ImageDraw.Draw(im); x = 1 if w > 5 else 0
    d.line((x, 0, x, h), fill=light); d.line((w - 1, 0, w - 1, h), fill=dark)
    if w > 8: d.line((w - 2, 0, w - 2, h), fill=dark)
    d.line((0, h - 1, w, h - 1), fill=foot); d.line((0, 0, w, 0), fill=rim)
    return im


def from_above(w, h, rim, inside, glint=None):
    """A pot from above: the ring of its rim and what is in it."""
    im = Image.new('RGBA', (w, h), rim); d = ImageDraw.Draw(im); d.rectangle((1, 1, w - 2, h - 2), fill=inside)
    if glint: d.line((1, 1, w - 3, 1), fill=glint); d.line((1, 1, 1, h - 3), fill=glint)
    return im


def strips(light, mid, dark):
    """Bright metal for thin things: three rows for a rod that lies (light, middle, dark), and under them three columns for one that stands."""
    im = plain(mid); d = ImageDraw.Draw(im)
    for k, c in enumerate((light, mid, dark)): d.line((k, 3, k, 15), fill=c); d.line((0, k, 15, k), fill=c)
    return im


def poster():
    """The club's dance-night poster, pasted to the back lot's brick wall and left there through a winter: printed in red and black on cream, worn at its
    edges, damp at the foot, a corner torn away. The face is the middle 48 pixels across (12 of the block's 16) by the whole 64 down. 0.4.846: the words stay
    as fine as they must be to be read, but the paper under them wears in the block's own pixels now, in three tones, where it had been shaded smoothly
    toward its edges and flecked with pink and green."""
    im = Image.new('RGBA', (64, 64), (0, 0, 0, 0)); d = ImageDraw.Draw(im); x0, x1 = 8, 55
    ink = {'.': '#ddd2b8', 'w': '#cec2a4', 'd': '#bbae8e'}
    wear = ('wwwwwwwwwwww', '............', '............', '............', 'w..........w', 'w...........', '...........w', 'w..........w', 'w.........ww', '...........w', 'w...........',
            'w..........w', 'ww.........w', 'w..........w', 'ww..w....www', 'dwwddwwddddd')
    for y, row in enumerate(wear):
        for x, c in enumerate(row): d.rectangle((x0 + x * 4, y * 4, x0 + x * 4 + 3, y * 4 + 3), fill=ink[c])
    d.rectangle((x0, 2, x1, 15), fill='#a8231e')
    centred(d, 4, 'FRIDAY', '#f1e6cc', x0, x1, 2)
    centred(d, 19, 'DANCE', '#1e1a18', x0, x1, 2)
    centred(d, 31, 'NIGHT', '#1e1a18', x0, x1, 2)
    d.line((x0 + 6, 43, x1 - 6, 43), fill='#a8231e')
    centred(d, 46, '8 TILL LATE', '#1e1a18', x0, x1)
    centred(d, 52, 'BAR TILL 11', '#1e1a18', x0, x1)
    centred(d, 58, 'ALL WELCOME', '#7a1a16', x0, x1)
    d.polygon([(x1 - 4, 63), (x1, 63), (x1, 59)], fill=(0, 0, 0, 0))
    d.line((x1 - 4, 63, x1, 59), fill='#ece2ca')
    return im


def card():
    """The bar's price card on the lobby wall, typed and pinned: the evening's prices. The face is 48 pixels across (12 of 16) by 56
    down (14 of 16), from the fourth row."""
    im = Image.new('RGBA', (64, 64), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    x0, x1, y0, y1 = 8, 55, 4, 59
    d.rectangle((x0, y0, x1, y1), fill='#eee7d6', outline='#b8ae98')
    centred(d, y0 + 3, 'BAR', '#7a1a16', x0, x1, 2)
    rows = [('BITTER', '1.20'), ('LAGER', '1.30'), ('WOLF', '2.40'), ('WINE', '1.10'), ('SPIRIT', '1.10'), ('SOFT', '.60')]
    for i, (name, price) in enumerate(rows):
        y = y0 + 18 + i * 6; write(d, x0 + 2, y, name, '#26221e'); write(d, x1 - 15, y, price, '#26221e')
    d.rectangle((x0 + 22, y0, x0 + 25, y0 + 1), fill='#8a8e92')
    return im


# ---- the dead (the owner, December 8: "the individual npcs should have appropriately grotesque death renderings too") ----
# Overlays drawn over the cast's own skin, in its layout (the classic humanoid's, in 128 by 64 texels, painted at four times that),
# where he left each of them. Ruth, killed the second time he reached her: laid on her back, her throat torn out under the jaw and
# her chest opened from the collar to the belly, the ribs showing; her forearms cut where she put them up. The bartender, killed
# where he crawled: face down, his right arm torn off at the shoulder (the stump raw, the arm itself apart on the floor, its torn
# end showing the bone), and his back clawed open in four furrows through the waistcoat, the white hair matted dark.
GORE_X = 4
BLOOD, DARK, FLESH, RAW, BONE, CLOT = (122, 14, 14, 255), (58, 6, 6, 255), (156, 52, 44, 255), (190, 84, 74, 255), (226, 214, 192, 255), (34, 4, 4, 255)


def _gore_canvas():
    im = Image.new('RGBA', (128 * GORE_X, 64 * GORE_X), (0, 0, 0, 0)); return im, ImageDraw.Draw(im)


def _ragged(d, rng, x0, y0, x1, y1, fill, edge, jag=3):
    """A torn hole from (x0, y0) to (x1, y1) in texels (times GORE_X): ragged at its edge, the edge drawn in another color."""
    X = GORE_X
    for y in range(y0 * X, y1 * X):
        a = x0 * X + rng.randint(0, jag); b = x1 * X - 1 - rng.randint(0, jag)
        if a < b: d.line((a - 1, y, b + 1, y), fill=edge); d.line((a, y, b, y), fill=fill)


def _soak(im, rng, x0, y0, x1, y1, amount, colour=BLOOD):
    """Blood soaked into cloth and skin: most of the area, unevenly, thicker where amount is higher."""
    X = GORE_X; d = ImageDraw.Draw(im); w, h = (x1 - x0) * X, (y1 - y0) * X
    for _ in range(int(w * h * amount / 14)):
        cx, cy, r_ = x0 * X + rng.randrange(w), y0 * X + rng.randrange(h), rng.choice((1, 1, 2, 2, 3))
        tone = (max(0, colour[0] + rng.randint(-18, 8)), colour[1], colour[2], 255)
        d.ellipse((max(x0 * X, cx - r_), max(y0 * X, cy - r_), min(x1 * X - 1, cx + r_), min(y1 * X - 1, cy + r_)), fill=tone)


def _drip(d, rng, x, y0, y1, colour=BLOOD):
    X = GORE_X; x = x * X + rng.randint(0, X - 1); y = y0 * X
    while y < y1 * X:
        d.line((x, y, x, y + 2), fill=colour); y += 2
        if rng.random() < .25: x += rng.choice((-1, 1))
    d.rectangle((x - 1, y - 1, x + 1, y + 1), fill=colour)


def _claw(d, a, b, width=2):
    """A furrow torn by a claw: dark at its middle, raw flesh either side."""
    d.line((a[0] * GORE_X, a[1] * GORE_X, b[0] * GORE_X, b[1] * GORE_X), fill=FLESH, width=width + 4)
    d.line((a[0] * GORE_X, a[1] * GORE_X, b[0] * GORE_X, b[1] * GORE_X), fill=DARK, width=width)


def dead_ruth():
    im, d = _gore_canvas(); rng = random.Random(364)
    # The throat, seen under the jaw with the head thrown back: torn out.
    _ragged(d, rng, 16, 0, 24, 8, DARK, FLESH, 6); _ragged(d, rng, 18, 2, 22, 6, CLOT, RAW, 3)
    d.rectangle((19 * GORE_X, 3 * GORE_X, 21 * GORE_X - 1, 4 * GORE_X), fill=BONE)
    # The jaw and mouth: blood out of the mouth and down both cheeks; the face's lower edge torn.
    _ragged(d, rng, 9, 14, 15, 16, DARK, FLESH, 5); _soak(im, rng, 8, 13, 16, 16, .45)
    for x in (9, 14): _drip(d, rng, x, 12, 16)
    _soak(im, rng, 0, 13, 8, 16, .35); _soak(im, rng, 16, 13, 24, 16, .35)
    # Lying in it: the back of the head matted.
    _soak(im, rng, 24, 8, 32, 16, .55, DARK)
    # The neck's stump of the body, and the chest torn open from the collar to the belly, the ribs in it.
    _soak(im, rng, 20, 16, 28, 20, .9, FLESH)
    _ragged(d, rng, 21, 20, 27, 29, CLOT, FLESH, 6)
    for y in (22, 24, 26):
        d.line((22 * GORE_X + 2, y * GORE_X, 26 * GORE_X - 2, y * GORE_X + 1), fill=BONE, width=2)
    _soak(im, rng, 20, 20, 28, 32, .4); _soak(im, rng, 16, 24, 20, 32, .55); _soak(im, rng, 28, 24, 32, 32, .55)
    _soak(im, rng, 32, 20, 40, 32, .85, DARK)
    # Her forearms, put up between them: cut across, the hands red (the left arm is drawn from the right's pixels).
    for k in range(3): _claw(d, (44, 24 + k * 2.5), (48, 26 + k * 2.5), 1)
    _soak(im, rng, 40, 28, 56, 32, .7)
    # Her legs: blood run down them from where she lay.
    _soak(im, rng, 0, 20, 16, 24, .3); _drip(d, rng, 5, 20, 31); _drip(d, rng, 13, 20, 29)
    return im


def dead_barman():
    im, d = _gore_canvas(); rng = random.Random(365)
    # His back, clawed open through the waistcoat: four furrows from the left shoulder down to the right hip, the spine in the third.
    for k in range(4): _claw(d, (32.5 + k * 1.6, 20.5), (35.5 + k * 1.4, 31.5), 3)
    d.line((37 * GORE_X, 23 * GORE_X, 37 * GORE_X, 29 * GORE_X), fill=BONE, width=2)
    _soak(im, rng, 32, 20, 40, 32, .3)
    # The shoulder where the arm was: raw, the socket white, the body's top there red.
    _ragged(d, rng, 16, 20, 20, 25, FLESH, DARK, 4); d.ellipse((17 * GORE_X, 21 * GORE_X, 19 * GORE_X, 23 * GORE_X), fill=BONE, outline=DARK)
    _soak(im, rng, 20, 16, 24, 20, .95, FLESH); _soak(im, rng, 16, 25, 20, 32, .6)
    # The arm's torn end (its top face, the shoulder end), bone in the middle of it; blood run down it.
    _ragged(d, rng, 44, 16, 48, 20, FLESH, DARK, 3); d.ellipse((45 * GORE_X + 2, 17 * GORE_X + 2, 47 * GORE_X - 2, 19 * GORE_X - 2), fill=BONE, outline=DARK)
    for x in (44, 46, 49, 53): _drip(d, rng, x, 20, 27)
    # Face down in it: the front soaked, the white hair matted dark at the back and the crown.
    _soak(im, rng, 20, 20, 28, 32, .8, DARK); _soak(im, rng, 8, 12, 16, 16, .6); _soak(im, rng, 24, 8, 32, 14, .5); _soak(im, rng, 8, 0, 16, 8, .35)
    # The legs smeared from the crawl.
    _soak(im, rng, 4, 20, 8, 32, .5); _soak(im, rng, 12, 22, 16, 32, .25)
    return im


# ---- the dining room (the owner, December 8: "make the restaurant look overall more like a restaurant. implement custom textures
# as needed", and "give the collapsed/broken objects slightly different textures so it's not just a pile of replicas") ----
def hexa(c):
    c = c.lstrip('#'); return tuple(int(c[i:i + 2], 16) for i in (0, 2, 4)) + ((int(c[6:8], 16),) if len(c) == 8 else (255,))


def shade(c, k):
    r, g, b, a = hexa(c) if isinstance(c, str) else c
    f = lambda v: max(0, min(255, int(v + k)))
    return (f(r), f(g), f(b), a)


def speckle(im, name, amount, spread):
    r = rng(name); px = im.load()
    for y in range(im.height):
        for x in range(im.width):
            if px[x, y][3] and r.random() < amount: px[x, y] = shade(px[x, y], r.randint(-spread, spread))
    return im


def wainscot(course):
    """The dado's painted panels, bottle green, a raised field with its light and shadow edges; the skirting under the lowest course,
    the moulded rail over the second."""
    im = plain('#2e4a3a'); d = ImageDraw.Draw(im)
    top, bottom = (0, 15) if course else (0, 11)
    if course == 1: top = 4
    d.rectangle((2, top + 2, 13, bottom - 2), fill='#35543f')
    d.line((2, top + 2, 13, top + 2), fill='#4a6e56'); d.line((2, top + 2, 2, bottom - 2), fill='#4a6e56')
    d.line((2, bottom - 2, 13, bottom - 2), fill='#1e3226'); d.line((13, top + 2, 13, bottom - 2), fill='#1e3226')
    if course == 0:
        d.rectangle((0, 12, 15, 15), fill='#3a2416'); d.line((0, 12, 15, 12), fill='#5c3c24')
    if course == 1:
        d.rectangle((0, 0, 15, 3), fill='#5a3a22'); d.line((0, 0, 15, 0), fill='#7a5432'); d.line((0, 3, 15, 3), fill='#2a1a0e')
        d.line((0, 1, 15, 1), fill='#6a4628')
    return speckle(im, 'wainscot%d' % course, .12, 6)


def paper(cornice):
    """The wallpaper: an oxblood damask, a small gold lozenge and its dots on a 8-pixel repeat; under the cornice, the cream moulding."""
    im = plain('#5e1c22'); d = ImageDraw.Draw(im)
    for ox in (0, 8):
        for oy in (0, 8):
            cx, cy = ox + 4, oy + 4
            d.polygon([(cx, cy - 3), (cx + 2, cy), (cx, cy + 3), (cx - 2, cy)], outline='#74362e')
            d.point((cx, cy), fill='#8a5a36'); d.point((ox, oy), fill='#6a2a28')
    speckle(im, 'paper%d' % cornice, .15, 5)
    if cornice:
        d.rectangle((0, 0, 15, 5), fill='#e2d8c2'); d.line((0, 5, 15, 5), fill='#a89c84'); d.line((0, 3, 15, 3), fill='#c8bca4')
        for x in range(0, 16, 3): d.point((x, 1), fill='#bcb098')
    return im


def tiles(base, grout, size, name, jitter=8):
    im = plain(base); d = ImageDraw.Draw(im); r = rng(name)
    for oy in range(0, 16, size):
        for ox in range(0, 16, size):
            d.rectangle((ox, oy, ox + size - 2, oy + size - 2), fill=shade(base, r.randint(-jitter, jitter)))
    for k in range(0, 16, size): d.line((k + size - 1, 0, k + size - 1, 15), fill=grout); d.line((0, k + size - 1, 15, k + size - 1), fill=grout)
    return speckle(im, name, .1, 5)


def parquet():
    """Herringbone oak, its blocks in two tones."""
    im = plain('#7a5430'); px = im.load(); r = rng('parquet')
    for y in range(16):
        for x in range(16):
            band = ((x + y) // 4) % 2; step = (x - y) % 8
            c = ('#86603a', '#76522e')[band]
            if (step == 0) if band else ((x + y) % 4 == 0): c = '#5a3c22'
            px[x, y] = shade(c, r.randint(-4, 4))
    return im


def boards():
    """The dance floor: four pale boards to a block, each with one joint. 0.4.846: the boards had run on without an end, and nails had stood in rows in
    the middle of them."""
    im = grain('#b48a58', '#9c7446', '#c89c68', 'dance', vertical=False); d = ImageDraw.Draw(im)
    for y in (3, 7, 11, 15): d.line((0, y, 15, y), fill='#7a5634')
    for x, y in ((5, 1), (12, 5), (2, 9), (9, 13)): d.line((x, y - 1, x, y + 1), fill='#7a5634')
    return im


def lobby():
    im = plain('#e8e2d4'); d = ImageDraw.Draw(im)
    for y in range(0, 16, 4):
        for x in range(0, 16, 4):
            if (x // 4 + y // 4) % 2: d.rectangle((x, y, x + 3, y + 3), fill='#1e1e22')
    return speckle(im, 'lobby', .1, 6)


def tin():
    """The pressed-tin ceiling, painted cream: a square boss in a raised frame on a four-pixel grid."""
    im = plain('#d8ceb4'); d = ImageDraw.Draw(im)
    for o in (0, 8):
        for p in (0, 8):
            d.rectangle((o + 1, p + 1, o + 6, p + 6), outline='#e8e0ca'); d.line((o + 6, p + 1, o + 6, p + 6), fill='#b8ae94')
            d.line((o + 1, p + 6, o + 6, p + 6), fill='#b8ae94'); d.rectangle((o + 3, p + 3, o + 4, p + 4), fill='#c4ba9e')
    return im


def beam():
    """The ceiling's beams of black oak, the grain along them: a side of three pixels in the rows 0 to 2, the under side in the rows 3 to 12, the edges
    between them a shade lighter."""
    im = grain('#2a1a10', '#1f130a', '#35221a', 'beam', False); d = ImageDraw.Draw(im)
    d.line((0, 0, 15, 0), fill='#1a0f08')
    for y in (2, 3, 12): d.line((0, y, 15, y), fill='#3b271b')
    return im


def mahogany(name, light=0):
    return speckle(grain(shade('#4a2418', light), shade('#38180e', light), shade('#5c2e1e', light), name), name, .05, 4)


def chair_wood():
    return grain('#3a2214', '#2a180c', '#4c2e1c', 'bentwood')


def velvet(name='velvet', base='#6e1a22'):
    im = plain(base); r = rng(name); px = im.load()
    for y in range(16):
        for x in range(16): px[x, y] = shade(base, r.randint(-10, 10) + (6 if (x + y) % 5 == 0 else 0))
    return im


def linen(name='linen', stain=None):
    """A table's white cloth: plain, a thread darker here and there, a hem along one edge."""
    im = plain('#eeebe2'); d = ImageDraw.Draw(im); r = rng(name)
    for y in range(1, 15, 2):
        x = r.randrange(16); d.line((x, y, min(15, x + r.randint(2, 5)), y), fill='#e4e0d6')
    d.line((0, 15, 15, 15), fill='#cfcabd')
    if stain:
        for _ in range(8): x, y = r.randrange(16), r.randrange(16); d.ellipse((x - 2, y - 1, x + 2, y + 2), fill=stain)
    return im


def linen_drop():
    """The same cloth where it hangs over the table's edge, seven pixels deep: its folds, and the hem at its foot."""
    im = plain('#e6e2d8'); d = ImageDraw.Draw(im); d.line((0, 0, 15, 0), fill='#f4f2ea')
    for x, y in ((2, 2), (5, 3), (9, 1), (13, 2)): d.line((x, y, x, 15), fill='#cbc6b9'); d.line((x + 1, y, x + 1, 15), fill='#f0ede4')
    d.line((0, 6, 15, 6), fill='#c4bfb2')
    return im


def plate():
    """A dinner plate, four pixels across."""
    return page((0, 0, redrawn.art('.rr.\nrssr\nrssr\n.rr.', {'r': '#fdfcf7', 's': '#c2cdc4'})))


def candle():
    """A lit candle, a pixel wide: the flame, the glow in the wax under it."""
    im = plain('#efe6c8'); d = ImageDraw.Draw(im); d.line((0, 0, 15, 0), fill='#fff6cc'); d.line((0, 1, 15, 1), fill='#f6b04a'); return im


def bottle(colour='#1e4a2a'):
    """A bottle of the house wine, two pixels wide: the foil on its neck, its label."""
    im = plain(colour); d = ImageDraw.Draw(im); d.line((0, 0, 15, 0), fill='#8a1e2a'); d.line((0, 1, 0, 15), fill=shade(colour, 34)); d.rectangle((0, 3, 1, 4), fill='#e8dcc0')
    return im


def flowers():
    """The posy in a table's vase: two sides, four pixels by three, and from above. 0.4.846: it had been dots of five colors strewn over the picture, so that
    one or two of them hung in the air over the vase; now it is red, white and yellow heads close together over their leaves."""
    ink = {'r': '#c23a40', 'R': '#8e2430', 'w': '#ece2d4', 'y': '#e2ae3c', 'g': '#4c7c36', 'G': '#345c28'}
    side = redrawn.art('.rw.\nrRyw\nGgGg', ink); other = redrawn.art('.yr.\nwgRr\ngGgG', ink); top = redrawn.art('.ry.\nwrgr\nrywR\n.wr.', ink)
    im = Image.new('RGBA', (16, 16)); im.paste(side, (0, 0)); im.paste(other, (4, 0)); im.paste(top, (0, 4)); return im


def bread():
    """A round loaf, five pixels across, with two floury cuts over its crown (0, 0), and its side (0, 5)."""
    ink = {'c': '#b27a3e', 'l': '#d09a58', 'd': '#8a5828', 'f': '#e6c898'}
    top = redrawn.art('clllc\nlflfc\nlflfc\nlflfd\nccddd', ink); side = redrawn.art('lllcc\ncccdd', ink)
    return page((0, 0, top), (0, 5, side))


def brass():
    return strips('#dcb85c', '#b08a3a', '#7e6228')


def lampshade():
    """The wall lamps' shades: pleated cloth five pixels square, lit from inside, a braid at either end."""
    return page((0, 0, redrawn.art('''
        ttttt
        pqpqp
        PqPqP
        PqPqP
        ttttt''', {'t': '#b48c4a', 'p': '#ecd09a', 'P': '#f6e0b0', 'q': '#dcb880'})))


def pendant():
    """The green glass shade of the lamps over the tables: its side, its top and the white inside of it."""
    ink = {'h': '#58906c', 'g': '#2e5a3a', 'G': '#234630', 'y': '#c49e48', 'Y': '#93722e', 'w': '#e2d6a4', 'W': '#fff2c0'}
    side = '''
        hhhhhhg
        hggggGG
        yyyyyYY'''
    top = '''
        GGGGGGG
        GhhhhgG
        GhggggG
        GhgygGG
        GhggGGG
        GggGGGG
        GGGGGGG'''
    inside = '''
        YYYYYYY
        YwwwwwY
        YwWWWwY
        YwWWWwY
        YwWWWwY
        YwwwwwY
        YYYYYYY'''
    return page((0, 0, redrawn.art(side, ink)), (0, 3, redrawn.art(top, ink)), (7, 3, redrawn.art(inside, ink)))


def bulb():
    """A bulb three pixels wide, and the light at the bottom of a wall lamp's shade."""
    ink = {'a': '#ffe8a0', 'w': '#fff6d4', 'W': '#ffffff'}
    return page((0, 0, redrawn.art('aaa\naWa\naaa', ink)), (3, 0, redrawn.art('aaaaa\nawwwa\nawWwa\nawwwa\naaaaa', ink)), (0, 3, redrawn.art('www', ink)))


def cupboard():
    im = mahogany('cupboard'); d = ImageDraw.Draw(im)
    for x0 in (1, 9):
        d.rectangle((x0, 1, x0 + 5, 13), outline='#6a3a26'); d.rectangle((x0 + 1, 2, x0 + 4, 12), fill='#3e1e12')
    d.point((7, 7), fill='#d4b058'); d.point((9, 7), fill='#d4b058'); d.line((0, 15, 15, 15), fill='#1e0e08')
    return im


# The bar's bottles (the owner, December 8: "make more distinct liquor bottles for behind the bar"), each its own kind by its shape,
# its glass, what is in it, its label and its top.
# 0.4.846: they had been drawn at 32 pixels to the block and then squeezed, so that a bottle's pixels were a third of the shelf's. Each is written out
# here a pixel of the picture to a pixel of the model: c its cap, h the light down its left side, b its body, d its foot, l its label, k what is printed.
BOTTLES = {
    'whisky': ('''
        .cc.
        .cc.
        .hb.
        hbbb
        hbbb
        llll
        kkkk
        llll
        hbbb
        dddd''', dict(c='#2a2224', h='#e6a850', b='#b8702a', d='#8a4e1e', l='#1d191c', k='#d8b25a')),
    'gin': ('''
        .c.
        .h.
        .h.
        hbb
        hbb
        lll
        kkk
        lll
        hbb
        hbb
        ddd''', dict(c='#e4e8ea', h='#dcf0f4', b='#9cc6d2', d='#7aa6b6', l='#f1ede2', k='#2f5f9c')),
    'vodka': ('''
        .c.
        .c.
        .h.
        hbb
        hbb
        hbb
        kkk
        kkk
        hbb
        hbb
        hbb
        ddd''', dict(c='#b8232c', h='#ffffff', b='#ccd8dd', d='#a4b4bc', k='#b8232c')),
    'claret': ('''
        .c.
        .c.
        .c.
        .b.
        hbb
        hbb
        lll
        lll
        lll
        hbb
        hbb
        ddd''', dict(c='#8a1f2a', h='#4c7a50', b='#24402a', d='#182c20', l='#ece2c8')),
    'champagne': ('''
        .cc.
        .cc.
        .cc.
        .hb.
        hbbb
        hbbb
        llll
        llll
        hbbb
        hbbb
        dddd''', dict(c='#d4af50', h='#416a4a', b='#1f3a26', d='#15291d', l='#e8dcb0')),
    'cognac': ('''
        ..c..
        ..c..
        ..h..
        .hbb.
        hbbbb
        hbllb
        hbllb
        .ddd.''', dict(c='#4a2c1a', h='#dc9c54', b='#9c5a22', d='#74401a', l='#e4c264')),
    'rum': ('''
        .cc.
        .hb.
        hbbb
        hbbb
        llll
        kkkk
        llll
        hbbb
        dddd''', dict(c='#d8b04a', h='#7a5030', b='#43281a', d='#2e1a12', l='#e8bf40', k='#b02a20')),
    'liqueur': ('''
        ..c..
        ..h..
        ..h..
        ..h..
        .hbb.
        hbbbb
        hbllb
        hbbbb
        .ddd.''', dict(c='#e8dcc8', h='#f4a47c', b='#d0552a', d='#a03c1e', l='#f0d890')),
    'absinthe': ('''
        .c.
        .h.
        hbb
        hbb
        lll
        lll
        hbb
        hbb
        ddd''', dict(c='#97713e', h='#b8e480', b='#6cae3c', d='#4c8632', l='#e8e0c0')),
    'tequila': ('''
        .cc.
        .cc.
        hbbb
        hbbb
        kkkk
        kkkk
        hbbb
        dddd''', dict(c='#c09a68', h='#f8e8a4', b='#dcac48', d='#b48432', k='#2f5190')),
    'vermouth': ('''
        .c.
        .h.
        .b.
        hbb
        hbb
        lll
        kkk
        lll
        hbb
        hbb
        ddd''', dict(c='#d8b25a', h='#94a45c', b='#5e6c38', d='#46532e', l='#e8e0d0', k='#a8281e')),
    'bitters': ('''
        cc
        bb
        ll
        ll
        ll
        bb''', dict(c='#e8c040', b='#5a3420', l='#f1ede2')),
}
SHELF_SHADOW = '#1c100c'


def bottles(row, behind):
    """A row of bottles on a shelf fourteen pixels wide, its foot on the shelf's floor, with a little air between them (a dot in `row` is a pixel more of
    it). The row at the back stands in the shadow of the shelf."""
    kinds = row.split(); things = [None if k == '.' else redrawn.art(*BOTTLES[k]) for k in kinds]
    span = sum(1 if t is None else t.width + 1 for t in things) - 1; assert span <= 14, (row, span)
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0)); x = 1 + (14 - span) // 2
    for t in things:
        if t is None: x += 1; continue
        im.paste(t, (x, 15 - t.height), t); x += t.width + 1
    if behind:
        px = im.load()
        for y in range(16):
            for x in range(16):
                if px[x, y][3]: px[x, y] = hexa(redrawn.mix(px[x, y], SHELF_SHADOW, .56))
    return im


# Twelve shelves of bottles behind the bar, each its own (the owner, December 8: "please don't loop the liquor cabinet"): the row at the back, which is
# mostly the tall ones, and the row in front of it. No two rows are alike.
SHELF_ROWS = (
    ('champagne vodka claret', 'rum cognac bitters'), ('whisky gin vermouth', 'liqueur tequila absinthe'), ('claret whisky vodka', 'absinthe cognac tequila'),
    ('gin champagne claret', 'bitters rum liqueur'), ('vodka vermouth whisky', 'tequila . absinthe rum'), ('vermouth claret champagne', 'gin bitters cognac'),
    ('claret . vodka gin', 'liqueur absinthe . bitters'), ('champagne vermouth vodka', 'tequila bitters cognac'), ('gin . claret vermouth', 'whisky absinthe tequila'),
    ('vodka champagne whisky', 'cognac bitters liqueur'), ('vermouth gin champagne', 'claret tequila bitters'), ('whisky claret . gin', 'absinthe rum . vodka'))
SHELVES = {f'bottles_{2 * i + k}': (row, k == 0) for i, rows in enumerate(SHELF_ROWS) for k, row in enumerate(rows)}
SHELF_SETS = len(SHELF_ROWS)
SHELF_BARE = SHELF_SETS + 1
assert SHELF_SETS == 12 and len({row for row, behind in SHELVES.values()}) == 24


def mirror():
    """The glass at the back of the shelves in its gilt frame, one broad glint across it."""
    im = plain('#56666d'); d = ImageDraw.Draw(im)
    for y in range(16):
        x = 3 + (15 - y) // 2; d.line((x, y, x + 1, y), fill='#74868d'); d.point((x + 4, y), fill='#64757c')
    d.rectangle((0, 0, 15, 15), outline='#b08a3a')
    return im


def cabinet():
    im = plain('#e4e2dc', '#a8a6a0'); d = ImageDraw.Draw(im); d.line((7, 1, 7, 14), fill='#a8a6a0'); d.line((8, 1, 8, 14), fill='#f4f2ee')
    d.rectangle((5, 3, 5, 6), fill='#6a6e74'); d.rectangle((10, 3, 10, 6), fill='#6a6e74'); d.rectangle((0, 14, 15, 15), fill='#2a2a2c')
    return im


def steel_top():
    """A steel worktop: a rolled edge along its front, which its narrow sides show too, an upstand at the back, a few long scratches. No line down its
    sides, so that a row of cupboards has one top."""
    im = plain('#b4b8bc'); d = ImageDraw.Draw(im)
    for x, y, n in ((2, 3, 5), (9, 5, 4), (4, 8, 3), (10, 10, 5), (1, 12, 4)): d.line((x, y, x + n - 1, y), fill='#c2c6ca')
    for x, y, n in ((7, 6, 3), (12, 8, 2), (5, 11, 3)): d.line((x, y, x + n - 1, y), fill='#a4a8ac')
    d.line((0, 0, 15, 0), fill='#cdd1d5'); d.line((0, 15, 15, 15), fill='#8e9296')
    return im


def range_front():
    """The kitchen range: a steel strip with four knobs, the rail to hang a cloth on, the oven's door with the light on inside."""
    return page((0, 0, redrawn.art('''
        ssssssssssssssss
        kKKKKKKKKKKKKKKk
        kKlmKKlmKKlmKlmk
        kKmdKKmdKKmdKmdk
        kKKKKKKKKKKKKKKk
        kkkkkkkkkkkkkkkk
        kllllllllllllllk
        kmddddddddddddmk
        kKKKKKKKKKKKKKKk
        kKKooooooooooKKk
        kKKooOOOOooooKKk
        kKKoooooOOOooKKk
        kKKooooooooooKKk
        kKKKKKKKKKKKKKKk
        kkkkkkkkkkkkkkkk
        kkkkkkkkkkkkkkkk''', {'s': '#8a8e92', 'k': '#1a1a1c', 'K': '#2a2a2e', 'l': '#c8ccd0', 'm': '#9a9ea2', 'd': '#5e6266', 'o': '#4a2a10', 'O': '#7a4818'})))


def hob():
    """Its top: four iron rings, one of them lit."""
    im = plain('#202024'); ring = '''
        .oooo.
        oxxxxo
        oxccxo
        oxccxo
        oxxxxo
        .oooo.'''
    for x, y, lit in ((1, 1, 0), (9, 1, 1), (1, 9, 0), (9, 9, 0)):
        one = redrawn.art(ring, {'o': '#d8581e' if lit else '#4e4e54', 'x': '#2a1a14' if lit else '#17171a', 'c': '#8a3a1a' if lit else '#38383e'}); im.paste(one, (x, y), one)
    return im


def planter():
    im = grain('#4a3a24', '#3a2c1a', '#5a4a2e', 'planter', vertical=False); d = ImageDraw.Draw(im)
    d.rectangle((0, 0, 15, 1), fill='#6a5434'); d.line((0, 15, 15, 15), fill='#1e160c')
    for x in (0, 15): d.line((x, 0, x, 15), fill='#2e2214')
    return im


def ivy(name, density=.55):
    im = plain('#00000000'); px = im.load(); r = rng(name)
    for y in range(16):
        for x in range(16):
            if r.random() < density: px[x, y] = hexa(r.choice(('#2e5a24', '#3a6e2c', '#24481c', '#4a7e34', '#1e3a18')))
    return im


def trellis(name):
    """Diagonal lattice, stained dark, with the ivy grown up through it thick at the foot and thinning to the top."""
    im = plain('#00000000'); d = ImageDraw.Draw(im); r = rng(name); px = im.load()
    for k in range(-16, 32, 5): d.line((k, 0, k + 15, 15), fill='#4a3420'); d.line((k + 15, 0, k, 15), fill='#3e2c1a')
    d.rectangle((0, 0, 15, 15), outline='#3a2818')
    for y in range(16):
        for x in range(16):
            if r.random() < .12 + y * .03: px[x, y] = hexa(r.choice(('#2e5a24', '#3a6e2c', '#24481c', '#4a7e34')))
    return im


def host_top():
    im = mahogany('hosttop', 10); d = ImageDraw.Draw(im)
    d.rectangle((2, 3, 13, 12), fill='#f0ead8'); d.line((7, 3, 7, 12), fill='#b8ae98')
    for y in range(5, 12, 2): d.line((3, y, 6, y), fill='#6a6a74'); d.line((9, y, 12, y), fill='#6a6a74')
    d.line((10, 7, 12, 7), fill='#8a1e1e')
    return im


def chalk_menu():
    """The chalked menu by the doors: tonight's dishes in a dark board's frame."""
    im = Image.new('RGBA', (64, 64), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    d.rectangle((4, 4, 59, 59), fill='#5a3a22'); d.rectangle((7, 7, 56, 56), fill='#1e2420')
    r = random.Random(4)
    for _ in range(60): x, y = r.randint(8, 55), r.randint(8, 55); im.putpixel((x, y), (46, 54, 50, 255))
    centred(d, 10, 'TONIGHT', '#f0ece0', 7, 56)
    for i, row in enumerate(('SOUP', 'PATE', 'STEAK', 'SOLE', 'PIE', 'TART')): write(d, 10, 19 + i * 6, row, '#d8d4c8')
    for i, row in enumerate(('2.10', '2.40', '6.80', '5.90', '3.90', '1.80')): write(d, 39, 19 + i * 6, row, '#e8c870')
    return im


def picture(kind):
    """A framed picture on the paper, twelve pixels by ten: an old gilt frame, gone dull, round hills with a lane, two boats in a harbor, or flowers in a
    jug. 0.4.846: they had been painted at sixty-four pixels, four times as fine as the paper they hang on."""
    ink = {'s': '#b8c8c8', 'c': '#dfe4da', 'f': '#93a396', 'h': '#6f8262', 'g': '#84934a', 'G': '#6b7a3a', 'y': '#c8b684', 'T': '#3c4f28',
           'e': '#c2b48c', 'E': '#d2c6a0', 'o': '#4a6c7c', 'O': '#6e909c', 'w': '#fbf6e6', 'W': '#dccfae', 'm': '#4a3424', 'b': '#6a2e1c', 'B': '#4c2014',
           'k': '#3e2c24', 'K': '#4c372c', 't': '#7a5630', 'j': '#d4ccb8', 'J': '#a8a08c', 'r': '#c8303c', 'R': '#8e1e2a', 'a': '#e08a34', 'v': '#ecdcb0', 'l': '#46703a'}
    inside = ('''
        sssccsssss
        ssccccssss
        ssssssssff
        sfffsssfff
        ffffhhhhhh
        hhhhhhTTgg
        ggygggTTgg
        GgyygGGGgG''', '''
        EEEeeeeeee
        eeewWeeEEE
        eeewwWeeee
        EEewwwWewW
        eeewwwWewW
        oobbbbBobB
        oOoBBBoooo
        ooooooOOOo''', '''
        kkkrRkakkk
        kKrRlvaakk
        kKvlrrlRkk
        kKKvlRvKkk
        KKKjjjJKKk
        KKKKjJKKKK
        tttjjjJttt
        tttjjJJttt''')[kind - 1]
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    d.rectangle((2, 3, 13, 12), fill='#74571f'); d.line((2, 3, 13, 3), fill='#a8843a'); d.line((2, 3, 2, 12), fill='#8e6c2c'); d.line((2, 12, 13, 12), fill='#5a4218')
    im.paste(redrawn.art(inside, ink), (3, 4))
    return im


# The wreckage's own looks, four of each, each its own palette and its own seed.
WOODS = (('#3a2214', '#6a4628', '#c8a070'), ('#4a2418', '#7a4a32', '#d6b07c'), ('#2e4a3a', '#5a3a22', '#b89a6a'), ('#6a5434', '#3a2c1a', '#e0c898'))


def splinters_v(v):
    im = plain('#00000000'); d = ImageDraw.Draw(im); r = random.Random(600 + v)
    for _ in range(10 + v * 3):
        x, y = r.randrange(14), r.randrange(16); d.line((x, y, x + r.randrange(2, 6), y + r.randrange(-2, 3)), fill=r.choice(WOODS[v]))
    for _ in range(4 + v): x, y = r.randrange(16), r.randrange(16); d.point((x, y), fill=r.choice(('#eeebe2', '#c8c4b8', '#2a2a2c')))
    return im


def linen_torn(v):
    """The cloth come down with the table: crumpled, torn, and each one spilled on differently (wine, gravy, candle wax, nothing)."""
    im = plain('#00000000'); d = ImageDraw.Draw(im); r = random.Random(700 + v)
    pts = [(r.randint(0, 5), r.randint(0, 5)), (r.randint(10, 15), r.randint(0, 4)), (r.randint(11, 15), r.randint(9, 15)), (r.randint(4, 9), r.randint(12, 15)),
           (r.randint(0, 3), r.randint(8, 12))]
    d.polygon(pts, fill='#e8e4da', outline='#c8c2b4')
    for _ in range(6): x, y = r.randrange(16), r.randrange(16); d.line((x, y, x + r.randint(-4, 4), y + r.randint(-4, 4)), fill='#d4cfc2')
    stain = ('#6a1420', '#7a5a2a', '#f0e4b0', None)[v]
    if stain:
        for _ in range(5): x, y = r.randrange(3, 13), r.randrange(3, 13); d.ellipse((x - 2, y - 1, x + 2, y + 1), fill=stain)
    return im


def shards(v):
    im = plain('#00000000'); d = ImageDraw.Draw(im); r = random.Random(800 + v)
    for _ in range(7 + v * 2):
        x, y = r.randrange(15), r.randrange(15); c = r.choice(('#f4f2ec', '#e0dcd2', '#2e5a46', '#c8d8e0') if v != 2 else ('#1e4a2a', '#c8d8e0', '#5a3214'))
        d.polygon([(x, y), (x + r.randint(1, 3), y + r.randint(0, 1)), (x + r.randint(0, 2), y + r.randint(1, 3))], fill=c)
    return im


def rubble_v(v):
    im = plain('#00000000'); d = ImageDraw.Draw(im); r = random.Random(900 + v)
    pal = (('#d4cbb4', '#a89f88', '#5e1c22', '#3a3a3a'), ('#2e4a3a', '#d4cbb4', '#5a3a22', '#8a8070'), ('#b08a5a', '#5e1c22', '#e2d8c2', '#4a4a4a'),
           ('#a89f88', '#7a5232', '#2e4a3a', '#c4bba4'))[v]
    for _ in range(24 + v * 4):
        x, y = r.randrange(16), r.randrange(16); d.rectangle((x, y, min(15, x + r.randrange(3)), min(15, y + r.randrange(2))), fill=r.choice(pal))
    return im


def spill(v):
    """What was in a burst crate, on the floor: potatoes, greens, broken bottles, onions."""
    im = plain('#00000000'); d = ImageDraw.Draw(im); r = random.Random(1000 + v)
    pal = (('#a8844a', '#8a6a38', '#c49a5a'), ('#4a7e34', '#3a6a2e', '#6a9a44'), ('#1e4a2a', '#c8d8e0', '#5a3214'), ('#c8a060', '#e0c8a0', '#8a5a2a'))[v]
    for _ in range(9):
        x, y = r.randrange(1, 14), r.randrange(1, 14); c = r.choice(pal)
        if v == 2: d.polygon([(x, y), (x + 2, y + 1), (x, y + 2)], fill=c)
        else: d.ellipse((x - 1, y - 1, x + 1, y + 1), fill=c); d.point((x - 1, y - 1), fill=shade(c, 30))
    return im


def soil_spill(v):
    im = plain('#00000000'); d = ImageDraw.Draw(im); r = random.Random(1100 + v)
    cx, cy = 4 + v * 2, 6 + (v % 2) * 4
    for _ in range(60): x, y = int(r.gauss(cx, 3)), int(r.gauss(cy, 3)); d.point((max(0, min(15, x)), max(0, min(15, y))), fill=r.choice(('#3a2a1a', '#2a1e12', '#4a3622')))
    for _ in range(14): x, y = r.randrange(16), r.randrange(16); d.point((x, y), fill=r.choice(('#2e5a24', '#3a6e2c', '#24481c')))
    return im


def crate_wood(v):
    return speckle(grain(('#a88a5a', '#9a7a4a', '#b49464', '#8a6e44')[v], '#7a6038', '#c4a878', 'crate%d' % v), 'crate%d' % v, .05, 4)


def speaker_broken_v(v):
    """The same smashed in: the cloth hanging in flaps around a black hole, the paper of the cone, a wire, splinters of the box. 0.4.846: a broken cabinet
    had been a brown wooden box, though the whole one is black with brass corners. Which look a broken cell gets comes from where it stands and not from
    which cell it is (ClubSite): 0 is cloth alone and suits either, 2 stands at the bottom, 1 and 3 on top."""
    hole = (('''
        ............
        ............
        ....k..kk...
        ...kkkkkkf..
        ..fkkkpkkk..
        ..kkkppkkkk.
        .kkwkpkkkkk.
        .kkkwkkkkkf.
        ..kkwkkpkk..
        ..fkkwppkkk.
        ...kkkpkkkf.
        ....kkkkkk..
        .....fk.k...
        ............''', '''
        ............
        ...k........
        ..kkk..k....
        ..fkkkkkkk..
        ...kkkkskkk.
        ..kkwkkkskf.
        .kkkkwkkkk..
        .fkkkwkkkkk.
        ..kkkkwkkkkk
        ..kskkkkkkf.
        ...kskkkkk..
        ....kkfkkk..
        .......kk...
        ............''', '''
        ............
        .......k....
        ...kk.kkk...
        ..kkkwkkkk..
        .fkkkwkkkkk.
        .kkkkkwkkkk.
        ..kkkkwkkkf.
        ..kskkkkkk..
        .kkkkkkkppk.
        .fkkkkkkppk.
        ...kkkpppkf.
        ...fkkkkkk..
        .....kk.k...
        ............''', '''
        ............
        ........kk..
        ..k...kkkk..
        .kkkkkkkkf..
        ..kkkkskkkk.
        ..fkkskkkkk.
        .kkkwkkkkk..
        .kkkkwwkkkf.
        ..fkkkkwkkk.
        ...kkkkkkkk.
        ..kkkskkkf..
        ..fkkkkkk...
        ....kk.k....
        ............''')[v])
    im = speaker_front((None, 1, 0, 1)[v]); tear = redrawn.art(hole, {'k': '#060607', 'f': '#46464e', 'p': '#a09078', 'w': '#b4643a', 's': '#c8a878'}); im.paste(tear, (2, 1), tear)
    return im


def crack(im, seed):
    im = im.copy(); d = ImageDraw.Draw(im); r = random.Random(seed); x = r.randint(4, 11); pts = []
    for y in range(0, 17, 3): pts.append((x, y)); x = max(1, min(14, x + r.randint(-2, 2)))
    d.line(pts, fill='#140c08', width=2)
    for px_, py in pts[1:-1]: d.point((px_ + 2, py), fill='#c8a070')
    return im


def kitchen_tile(course):
    """The kitchen's walls by course, floor up: a dado of bottle-green tile, then white tile laid like bricks with a green pencil line over
    the dado, and a green cornice under the ceiling. Each tile its own shade of white, the grout greyer at the bottom where the mop goes."""
    r = rng('ktile%d' % course); im = plain('#1e3a2e' if course == 0 else '#c6c2b6'); d = ImageDraw.Draw(im)
    if course == 0:
        for oy in range(0, 16, 4):
            for ox in range(0, 16, 4):
                c = shade('#2e5a46', r.randint(-8, 8)); d.rectangle((ox, oy, ox + 2, oy + 2), fill=c); d.point((ox, oy), fill=shade(c, 22))
        d.rectangle((0, 0, 15, 0), fill='#1e3a2e'); d.rectangle((0, 14, 15, 15), fill='#3a2e26')
        return speckle(im, 'ktile0', .08, 6)
    for row, oy in enumerate(range(0, 16, 4)):
        off = 4 if row % 2 else 0
        for ox in range(-off, 16, 8):
            c = shade('#ece8dc', r.randint(-6, 4)); d.rectangle((max(0, ox), oy, min(15, ox + 6), oy + 2), fill=c)
            if ox + 1 >= 0: d.point((max(0, ox + 1), oy), fill='#fbfaf4')
    if course == 1: d.rectangle((0, 15, 15, 15), fill='#2e5a46')
    if course == 3: d.rectangle((0, 0, 15, 1), fill='#2e5a46'); d.line((0, 2, 15, 2), fill='#1e3a2e')
    return speckle(im, 'ktile%d' % course, .04, 5)


PRODUCE = [('potatoes', '#8a6a3e', '#a8865a'), ('onions', '#a0522e', '#c88a4a'), ('greens', '#4a7a2e', '#6a9a3e'), ('ale', '#3a2410', '#d0a848')]


def crate_side(v):
    """A produce crate's side, fourteen pixels by eight: three slats between two posts, what is in it showing in the gaps, and the grower's paper label
    with its band of color."""
    _, ink, light = PRODUCE[v]; base = ('#8a6e44', '#7a5e38', '#94784e', '#6e5636')[v]; im = Image.new('RGBA', (14, 8), base); d = ImageDraw.Draw(im); r = rng('slats%d' % v)
    for y in (0, 3, 6):
        d.line((0, y, 13, y), fill=shade(base, 14))
        for x in (r.randint(2, 4), r.randint(8, 10)): d.line((x, y + 1, x + r.randint(1, 3), y + 1), fill=shade(base, -10))
    for y in (2, 5):
        d.line((0, y, 13, y), fill='#2e2010')
        for x in r.sample(range(2, 12), 3): d.point((x, y), fill=shade(ink, -14))
    for x in (0, 12): d.line((x, 0, x, 7), fill=shade(base, 6)); d.line((x + 1, 0, x + 1, 7), fill=shade(base, -22))
    d.rectangle((5, 3, 8, 6), fill='#e4dcc4'); d.line((5, 3, 8, 3), fill=ink if v != 3 else light); d.line((5, 6, 8, 6), fill='#c4bca4')
    return page((0, 0, im))


def crate_top(v):
    """A crate from above, thirteen pixels square: its rim and what is in it, potatoes, onions, cabbages or bottles of ale."""
    _, dark, light = PRODUCE[v]; base = ('#8a6e44', '#7a5e38', '#94784e', '#6e5636')[v]; im = field(13, 13, base, 14, 14); d = ImageDraw.Draw(im); d.rectangle((1, 1, 11, 11), fill='#22160a')
    ink = {'m': dark, 'l': light, 'd': shade(dark, -22), 'k': '#22160a', 'g': '#8ab85a', 'c': light, 'C': '#f0d890', 'e': '#8a6a24'}
    inside = ('''
        lmmkklmmklm
        mmdklmmdkmd
        kkkkmmdkkkk
        lmkkkkklmmk
        mmmklmkmmmd
        kmdklmmkmdk
        kkkkkmdkkkk
        klmmkkkklmk
        lmmdklmklmm
        kmdklmmdmmd
        kkkkmmdkkkk''', '''
        klmkkklmkkk
        lmmmklmmmkl
        mmmdkmmmdkm
        kmdkkkmdkkk
        kkklmkkkklm
        lmklmmmklmm
        mmdmmmdkmmm
        mdkkmdkkkmd
        kklmkkklmkk
        klmmmklmmmk
        kmmmdkmmmdk''', '''
        kmmmkkkmmmk
        mllmdkmgllm
        mlgglmmlgmd
        mmlgmdmmlmd
        kmmddkkmddk
        kkkkkkkkkkk
        kmmmkkkmmmk
        mlgmdkmllmd
        mlllgmmgglm
        mmgmdkmlmmd
        kmddkkkmddk''', '''
        CckCckCckCc
        cekcekcekce
        kkkkkkkkkkk
        CckCckCckCc
        cekcekcekce
        kkkkkkkkkkk
        CckkkkCckCc
        cekkkkcekce
        kkkkkkkkkkk
        CckCckCckCc
        cekcekcekce''')[v]
    im.paste(redrawn.art(inside, ink), (1, 1))
    return page((0, 0, im))


def speaker_front(part=None):
    """A PA cabinet's two cells, fourteen pixels wide (columns 1 to 14): black cloth in a black box with brass corners. The lower cell (0) shows the bass
    speaker's ring, cone and cap through the cloth, the upper one (1) the horn and the maker's badge; without a part it is the cloth alone."""
    im = plain('#141416'); d = ImageDraw.Draw(im); px = im.load()
    d.rectangle((2, 1, 13, 14), fill='#26262b')
    for y in range(1, 15, 2):
        for x in range(2 + y // 2 % 2, 14, 2): px[x, y] = hexa('#2d2d33')
    if part == 0:
        for y in range(12):
            for x in range(12):
                r = math.hypot(x - 5.5, y - 5.5)
                if r < 6.1: px[x + 2, y + 2] = hexa(('#5a5a63' if x + y < 11 else '#3a3a41') if r > 4.9 else '#19191c' if r > 2.2 else '#4a4a52' if x + y < 11 else '#34343a')
    elif part == 1:
        d.rectangle((3, 2, 12, 8), fill='#4a4a52'); d.line((3, 8, 12, 8), fill='#34343a'); d.line((12, 3, 12, 8), fill='#34343a'); d.rectangle((4, 3, 11, 7), fill='#1c1c20'); d.rectangle((6, 4, 9, 6), fill='#08080a')
        d.rectangle((6, 11, 9, 12), fill='#b49040'); d.line((6, 11, 8, 11), fill='#e8d090')
    for x in (1, 13) if part is not None else ():
        d.rectangle((x, 14 if part == 0 else 0, x + 1, 15 if part == 0 else 1), fill='#b49040'); d.point((x, 14 if part == 0 else 0), fill='#dcb85c')
    return im


def tolex():
    """The cabinet's other sides: black grained cloth."""
    im = plain('#18181a'); d = ImageDraw.Draw(im); r = rng('tolex')
    for y in range(1, 16, 3): x = r.randrange(13); d.line((x, y, x + r.randint(1, 3), y), fill=r.choice(('#222226', '#101012')))
    return im


def tolex_torn():
    """The same, kicked in: the wood shows where the cloth is scraped off."""
    im = tolex(); d = ImageDraw.Draw(im)
    for x, y, n in ((3, 3, 4), (5, 4, 3), (9, 9, 3), (4, 12, 2)): d.line((x, y, x + n - 1, y), fill='#6a5440')
    d.point((6, 3), fill='#a88a5a'); d.point((11, 9), fill='#a88a5a')
    return im


def coat_hanging(kind):
    """A coat on a hook, five pixels wide: the navy one with brass buttons and pocket flaps, the camel one belted; its sleeve from the side, its shoulders."""
    if kind == 'navy':
        ink = {'n': '#2e3a52', 'c': '#4a5a7a', 'd': '#1c2434', 'b': '#c8a24a'}
        front, side = '''
            dcccd
            ncdcn
            nncnd
            nnbnd
            nnnnd
            nnbnd
            ddndd
            nnbnd
            nnnnd
            nnnnd
            ddddd''', '''
            cnd
            cnd
            cnd
            cnd
            cnd
            cnd
            cnd
            ddd
            nnd
            nnd
            ddd'''
    else:
        ink = {'n': '#a07a4a', 'c': '#c49e68', 'd': '#7a5a34', 'b': '#5c4022', 'B': '#dcb85c'}
        front, side = '''
            dcccd
            ncdcn
            nncnd
            nnnnd
            bbBbb
            nnnnd
            ddnnd
            nnnnd
            nnnnd
            ddddd''', '''
            cnd
            cnd
            cnd
            cnd
            bbb
            cnd
            cnd
            ddd
            nnd
            ddd'''
    return page((0, 0, redrawn.art(front, ink)), (5, 0, redrawn.art(side, ink)), (8, 0, redrawn.art('ncccn\nnnnnn\nddddd', ink)))


def stage_skirt():
    """The stage's front, hung with a pleated skirt of the same red as the seats, a brass rail along its top."""
    im = plain('#5a1a20'); d = ImageDraw.Draw(im)
    for x in range(0, 16, 3): d.line((x, 2, x, 15), fill='#3e1016'); d.line((x + 1, 2, x + 1, 15), fill='#741f28')
    d.rectangle((0, 0, 15, 1), fill='#b49040'); d.line((0, 0, 15, 0), fill='#e0c070'); d.line((0, 15, 15, 15), fill='#2a0a0e')
    return im


def copper():
    """The copper pot, six pixels wide: its side with the tinned rim, and from above."""
    return page((0, 0, vessel(6, 4, '#e09a68', '#b4643a', '#8a4826', '#d8d4d0', '#7a3e20')), (0, 4, from_above(6, 6, '#c8c4c0', '#4a2414', '#6a3820')))


def pan():
    """Black iron: the stew pot on the range, its side and from above; the frying pan's edge, its inside and its handle."""
    return page((0, 0, vessel(6, 4, '#57575d', '#3a3a3e', '#28282b', '#66666c', '#222224')), (0, 4, from_above(6, 6, '#57575d', '#6a3a1c', '#84502a')), (6, 0, redrawn.art('hhhhm', {'h': '#4a4a50', 'm': '#34343a'})),
                (6, 4, from_above(5, 5, '#4a4a50', '#1c1c1f', '#2a2a2e')), (12, 4, redrawn.art('h\nm\nm\nk', {'h': '#4a4a50', 'm': '#34343a', 'k': '#1c1c1f'})))


def saucepan():
    """The saucepan, its side, its inside, and its handle a pixel wide."""
    return page((0, 0, vessel(5, 5, '#dfe3e8', '#a8acb2', '#7a7e84', '#d0d4da', '#5e6268')), (0, 5, from_above(5, 5, '#d0d4da', '#565a60', '#3e4248')),
                (5, 0, redrawn.art('hhhk\nmmmk', {'h': '#8a8e94', 'm': '#6a6e74', 'k': '#2a2a2e'})), (5, 2, redrawn.art('hm\nhm\nkk\nkk', {'h': '#8a8e94', 'm': '#6a6e74', 'k': '#2a2a2e'})))


def restaurant_textures():
    out = {}
    for c in range(4):
        face = wainscot(c) if c < 2 else paper(c == 3)
        out['course_%d' % c] = face; out['course_%d_split' % c] = crack(face, 30 + c)
    out.update({'white_tile': tiles('#ecece6', '#d2d2ca', 4, 'whitetile', 3), 'quarry': tiles('#6e3424', '#4a3e36', 8, 'quarry', 9), 'parquet': parquet(),
                'boards': boards(), 'lobby_tile': lobby(), 'tin': tin(), 'beam': beam(),
                'mahogany': mahogany('mahogany'), 'bar_panel': None, 'bentwood': chair_wood(), 'velvet': velvet(), 'linen': linen(), 'plate': plate(),
                'candle': candle(), 'linen_drop': linen_drop(), 'wine': bottle(), 'flowers': flowers(), 'vase': plain('#e8e4da', '#b8b4aa'), 'bread': bread(), 'brass': brass(),
                'shade': lampshade(), 'shade_green': pendant(), 'bulb': bulb(), 'cupboard': cupboard(), 'mirror': mirror(), 'cabinet': cabinet(), 'steel_top': steel_top(), 'range': range_front(), 'hob': hob(),
                'range_side': plain('#2a2a2e', '#1a1a1c'), 'planter': planter(), 'ivy': ivy('ivy'), 'trellis': trellis('trellis'),
                'host_top': host_top(), 'menu_0': chalk_menu(), 'menu_1': picture(1), 'menu_2': picture(2), 'menu_3': picture(3),
                'speaker_lo': speaker_front(0), 'speaker_hi': speaker_front(1), 'tolex': tolex(), 'coat_navy': coat_hanging('navy'),
                'coat_mac': coat_hanging('mac'), 'skirt': stage_skirt(), 'copper': copper(), 'saucepan': saucepan()})
    for c in range(4): out['ktile_%d' % c] = kitchen_tile(c)
    out.update({k: bottles(*v) for k, v in SHELVES.items()})
    bar = mahogany('barfront', 6); d = ImageDraw.Draw(bar)
    d.rectangle((2, 2, 13, 12), outline='#6a3a26'); d.line((2, 12, 13, 12), fill='#2a1008'); d.rectangle((0, 14, 15, 15), fill='#2a1008'); out['bar_panel'] = bar
    for v in range(4):
        out['splinters_%d' % v] = splinters_v(v); out['linen_torn_%d' % v] = linen_torn(v); out['shards_%d' % v] = shards(v)
        out['rubble_%d' % v] = rubble_v(v); out['spill_%d' % v] = spill(v); out['soil_spill_%d' % v] = soil_spill(v); out['crate_%d' % v] = crate_wood(v)
        out['crate_side_%d' % v] = crate_side(v); out['crate_top_%d' % v] = crate_top(v)
        out['speaker_broken_%d' % v] = speaker_broken_v(v); out['velvet_%d' % v] = velvet('velvet%d' % v, ('#6e1a22', '#5a1a20', '#7a2228', '#4e161c')[v])
    return out


def elx(a, b, faces, rot=None):
    """An element whose faces take their texture from where they are in the block, so a thin piece is not a squashed whole."""
    e = {'from': list(a), 'to': list(b), 'faces': {f: {'texture': '#' + t} for f, t in faces.items()}}
    if rot: e['rotation'] = rot
    return e


def cut(a, b, faces, rot=None):
    """An element whose faces are cut out of their pictures at the size they have: a name begins at the picture's upper left corner, (name, across, down)
    further in."""
    e = {'from': list(a), 'to': list(b), 'faces': {}}
    for f, t in faces.items():
        if t is None: continue
        name, u, v = t if isinstance(t, tuple) else (t, 0, 0); w, h = (round(n, 4) for n in redrawn.size_of(a, b, f))
        assert u + w <= 16 and v + h <= 16, (a, b, f, t, w, h)
        e['faces'][f] = {'texture': '#' + name, 'uv': [u, v, round(u + w, 4), round(v + h, 4)]}
    if rot: e['rotation'] = rot
    return e


def jacket_over_chair():
    """The jacket hung over a chair's back: outside and lining, and its tail below."""
    a, b = (2.5, 7, 12.5), (13.5, 16.5, 14); hung = laid(jacket(), 'coat', a, b, 'edge', north=None, south='back', up='hem', down='hem'); hung['faces'].update(cut(a, b, {'north': 'lining'})['faces'])
    return [hung, laid(jacket(), 'coat', (3, 3, 13.5), (13, 7, 14.5), 'edge', north='tail', south='tail', up='hem', down=('hem', 0, 1))]


def rod(a, b, t, rot=None):
    """A thin piece of bright metal (strips()): light on top, dark underneath."""
    faces = {}
    for f in ALL:
        w, h = redrawn.size_of(a, b, f); row = 0 if f == 'up' else 2 if f == 'down' else 1
        faces[f] = (t, 0, row) if w >= h and row + h <= 3 else (t, 0 if w > 1 or f == 'up' else 1, 3)
    return cut(a, b, faces, rot)


def ry(o, angle):
    return {'origin': list(o), 'axis': 'y', 'angle': angle}


ANGLES = (22.5, -22.5, 45, 0)


def restaurant_models(out, M):
    def put(name, textures_, elements): out[M + name + '.json'] = model(textures_, elements)
    def faced(front, rest): return {'north': front, 'south': rest, 'east': rest, 'west': rest, 'up': rest, 'down': rest}
    for c in range(4):
        side = {'north': 'face', 'south': 'back', 'east': 'face', 'west': 'face', 'up': 'back', 'down': 'back'}
        put('panel_0_v%d' % c, tex(face='course_%d' % c, back='plaster'), [el((0, 0, 0), (16, 16, 16), side)])
        put('panel_1_v%d' % c, tex(face='course_%d_split' % c, back='plaster'), [el((0, 0, 0), (16, 16, 16), side)])
        put('wall_0_v%d' % c, tex(face='course_%d' % c, back='plaster', stud='stud'), [el((0, 0, 0), (16, 16, 16), {'north': 'face', 'south': 'back', 'east': 'stud', 'west': 'stud', 'up': 'stud', 'down': 'stud'})])
        # The kitchen's wall: tiled on its own side (the way it faces), the dining room's course on the other.
        put('partition_0_v%d' % c, tex(tile='ktile_%d' % c, face='course_%d' % c, back='plaster'),
            [el((0, 0, 0), (16, 16, 16), {'north': 'tile', 'south': 'face', 'east': 'face', 'west': 'face', 'up': 'back', 'down': 'back'})])
    # A table laid for dinner: a white cloth to the knee over a pedestal, two places set, and on each table its own thing in the middle.
    base = [elx((7, 0, 7), (9, 6, 9), every('wood')), elx((4, 0, 4), (12, 1, 12), every('wood')),
            elx((0, 11, 1), (16, 12.2, 15), every('cloth')), cut((0, 6, .8), (16, 12.2, 1), every('drop')), cut((0, 6, 15), (16, 12.2, 15.2), every('drop')),
            cut((-.2, 6, .8), (0, 12.2, 15.2), every('drop')), cut((16, 6, .8), (16.2, 12.2, 15.2), every('drop')),
            cut((2, 12.2, 4), (6, 12.4, 8), {'up': 'plate', 'down': 'plate'}), cut((10, 12.2, 8), (14, 12.4, 12), {'up': 'plate', 'down': 'plate'})]
    middles = ([cut((7.5, 12.2, 7.5), (8.5, 15.5, 8.5), every('candle')), rod((7, 12.2, 7), (9, 13, 9), 'brass')],
               [elx((7, 12.2, 7), (9, 15, 9), every('vase')), cut((6, 15, 6), (10, 17.5, 10), dict(north='flowers', south='flowers', east=('flowers', 4, 0), west=('flowers', 4, 0), up=('flowers', 0, 4), down=None))],
               [cut((7.2, 12.2, 7.2), (8.8, 17.5, 8.8), dict(every('wine'), down=('wine', 0, 5))), cut((4, 12.2, 10), (5, 14, 11), every(('glass', 0, 9))), cut((11, 12.2, 5), (12, 14, 6), every(('glass', 0, 9)))],
               [cut((5.5, 12.2, 5.5), (10.5, 13.6, 10.5), dict(every(('bread', 0, 5)), up='bread', down='bread')), cut((11.5, 12.2, 3), (12.5, 15, 4), every('candle'))])
    tt = dict(wood='mahogany', cloth='linen', drop='linen_drop', plate='plate', candle='candle', brass='brass', vase='vase', flowers='flowers', wine='wine', glass='glass', bread='bread')
    for v in range(4): put('table_0_v%d' % v, tex(**tt), base + middles[v])
    put('table_1', tex(cloth='linen', wood='mahogany'), [elx((0, 0, 3), (16, 14, 4), every('cloth')), elx((7, 7, 4), (9, 9, 12), every('wood')),
        elx((4, 4, 12), (12, 12, 13), every('wood')), elx((0, 0, 4), (16, .4, 12), {'up': 'cloth', 'down': 'cloth'})])
    for v in range(4):
        a = ANGLES[v]; o = 2 + v * 2
        put('table_2_v%d' % v, tex(cloth='linen_torn_%d' % v, wood='mahogany', bits='splinters_%d' % v, sh='shards_%d' % v, top='linen'), [
            el((0, 0, 0), (16, .3, 16), {'up': 'cloth', 'down': 'cloth'}), el((0, .35, 0), (16, .6, 16), {'up': 'sh', 'down': 'sh'}),
            el((0, .65, 0), (16, .9, 16), {'up': 'bits', 'down': 'bits'}),
            elx((o, 0, 2), (o + 8, 1.2, 10), every('top'), ry((8, 0, 8), a)), elx((3 + v, 0, 11 - v), (13 - v, 1.5, 13 - v), every('wood'), ry((8, 0, 12), ANGLES[(v + 2) % 4]))])
    # Bentwood chairs, an oxblood velvet seat.
    chair = [elx((3, 6, 3), (13, 7.5, 13), {'up': 'seat', 'down': 'wood', 'north': 'wood', 'south': 'wood', 'east': 'wood', 'west': 'wood'})] + \
            [elx((x, 0, z), (x + 1, 6, z + 1), every('wood')) for x, z in ((3.5, 3.5), (11.5, 3.5), (3.5, 11.5), (11.5, 11.5))] + \
            [elx((3.5, 7.5, 12), (4.5, 16, 13), every('wood')), elx((11.5, 7.5, 12), (12.5, 16, 13), every('wood')), elx((3.5, 14, 12), (12.5, 15.5, 13), every('wood')),
             elx((6.5, 7.5, 12.3), (9.5, 14, 12.8), every('seat'))]
    put('chair_0', tex(seat='velvet', wood='bentwood'), chair)
    put('chair_1', tex(seat='velvet', wood='bentwood', coat='coat', lining='lining'), chair + [
        *jacket_over_chair()])
    put('chair_2', tex(seat='velvet', wood='bentwood'), [elx((3, 0, 3), (13, 1.5, 13), {'up': 'seat', 'down': 'wood', 'north': 'wood', 'south': 'wood', 'east': 'wood', 'west': 'wood'}),
        elx((3.5, 0, 13), (12.5, 9, 14), every('wood'), {'origin': [8, 0, 13], 'axis': 'x', 'angle': -45}), elx((3.5, 1.5, 3), (4.5, 2.5, 9), every('wood')), elx((11.5, 1.5, 3), (12.5, 2.5, 9), every('wood'))])
    for v in range(4):
        a = ANGLES[(v + 1) % 4]
        put('chair_3_v%d' % v, tex(seat='velvet_%d' % v, wood='bentwood', bits='splinters_%d' % ((v + 2) % 4)), [el((0, 0, 0), (16, .5, 16), {'up': 'bits', 'down': 'bits'}),
            elx((4 + v, 0, 4), (12 + v // 2, 1.4, 11), {'up': 'seat', 'down': 'wood', 'north': 'wood', 'south': 'wood', 'east': 'wood', 'west': 'wood'}, ry((8, 0, 8), a)),
            elx((1 + v, 0, 12 - v), (10 + v, .9, 13 - v), every('wood'), ry((6, 0, 12), -a if a else 45)), elx((11 - v, 0, 2 + v), (12 - v, .9, 9 + v), every('wood'))])
    for v in range(4):
        put('speaker_1_v%d' % v, tex(face='speaker_broken_%d' % v, side='speaker_side'), [elx((1, 0, 2), (15, 16, 15), faced('face', 'side'))])
        a = ANGLES[(v + 2) % 4]
        put('crate_1_v%d' % v, tex(c='crate_%d' % v, bits='splinters_%d' % v, s='spill_%d' % v), [el((0, 0, 0), (16, .4, 16), {'up': 's', 'down': 's'}),
            el((0, .45, 0), (16, .8, 16), {'up': 'bits', 'down': 'bits'}), elx((2 + v, 0, 3), (12, 2, 12 - v), every('c'), ry((8, 0, 8), a)),
            elx((1, 0, 12 - v), (8 + v, 1, 14 - v), every('c'))])
        put('wall_1_v%d' % v, tex(r='rubble_%d' % v, p='course_%d' % (v % 3 + 0), s='stud'), [el((0, 0, 0), (16, .5, 16), {'up': 'r', 'down': 'r'}),
            elx((2 + v, 0, 4), (7 + v, 2, 8), every('p'), ry((4, 0, 6), ANGLES[v])), elx((9 - v, 0, 9 + v // 2), (15 - v, 1, 10 + v // 2), every('s'))])
        put('partition_1_v%d' % v, tex(r='rubble_%d' % ((v + 1) % 4), p='course_%d' % (v % 2), t='ktile_%d' % (v % 4), s='stud'), [el((0, 0, 0), (16, .5, 16), {'up': 'r', 'down': 'r'}),
            elx((1 + v, 0, 3), (10 + v, 1.5, 8), {'up': 'p', 'down': 't', 'north': 's', 'south': 's', 'east': 's', 'west': 's'}, ry((6, 0, 6), ANGLES[(v + 3) % 4])),
            elx((8 - v, 0, 10), (14 - v, 1, 14), {'up': 't', 'down': 'p', 'north': 's', 'south': 's', 'east': 's', 'west': 's'}, ry((10, 0, 12), 22.5 if v % 2 else -45))])
        put('stage_edge_1_v%d' % v, tex(t='trim', bits='splinters_%d' % v, s='stud'), [el((0, 0, 0), (16, .5, 16), {'up': 'bits', 'down': 'bits'}),
            elx((0, 0, 9 + v), (16, 9 - v * 2, 16), every('s')), elx((2 + v, 0, 2), (14, 1.5, 6), every('t'), ry((8, 0, 4), ANGLES[v]))])
    # The screens: a planter of box and ivy under a stained trellis grown through.
    put('screen_0_v0', tex(box='planter', ivy='ivy', soil='soil_spill_0'), [elx((0, 0, 4), (16, 9, 12), every('box')),
        elx((0, 9, 5), (16, 16, 11), every('ivy'))])
    put('screen_0_v1', tex(t='trellis', post='beam'), [elx((0, 0, 7.5), (16, 16, 8.5), {'north': 't', 'south': 't'}), elx((0, 0, 7), (1, 16, 9), every('post')),
        elx((15, 0, 7), (16, 16, 9), every('post')), elx((0, 15, 7), (16, 16, 9), every('post'))])
    for v in range(4):
        put('screen_1_v%d' % v, tex(box='planter', soil='soil_spill_%d' % v, t='trellis', bits='splinters_%d' % ((v + 3) % 4)), [
            el((0, 0, 0), (16, .4, 16), {'up': 'soil', 'down': 'soil'}), el((0, .45, 0), (16, .8, 16), {'up': 'bits', 'down': 'bits'}),
            elx((2, 0, 4 + v), (14, 1.8, 10 + v // 2), every('box'), ry((8, 0, 8), ANGLES[v])), elx((0, .9, 1), (16, 1.1, 7), {'up': 't', 'down': 't'}, ry((8, 1, 4), ANGLES[(v + 1) % 4]))])
    for v, t in enumerate(('quarry', 'parquet', 'boards', 'lobby_tile')): put('floor_0_v%d' % v, tex(f=t), [el((0, 0, 0), (16, 16, 16), every('f'))])
    put('ceiling_0_v0', tex(t='tin'), [el((0, 0, 0), (16, 16, 16), every('t'))])
    put('ceiling_0_v1', tex(t='tin', b='beam'), [el((0, 0, 0), (16, 16, 16), every('t')), cut((0, -3, 3), (16, 0, 13), dict(every('b'), up=('b', 0, 3), down=('b', 0, 3)))])
    put('ceiling_0_v2', tex(t='tin', b='brass', s='shade_green', l='bulb'), [el((0, 0, 0), (16, 16, 16), every('t')), rod((7, -1, 7), (9, 0, 9), 'b'),
        rod((7.6, -9, 7.6), (8.4, -1, 8.4), 'b'), cut((4.5, -12, 4.5), (11.5, -9, 11.5), dict(every('s'), up=('s', 0, 3), down=('s', 7, 3))),
        cut((6.5, -13, 6.5), (9.5, -12, 9.5), dict(every(('l', 0, 3)), up='l', down='l'))])
    put('sconce_0', tex(b='brass', s='shade', l='bulb'), [rod((7, 5, 15), (9, 10, 16), 'b'), rod((7.5, 7, 12), (8.5, 8, 15), 'b'),
        cut((5.5, 8, 9.5), (10.5, 13, 14.5), {'north': 's', 'south': 's', 'east': 's', 'west': 's', 'down': ('l', 3, 0)}), cut((6.5, 8, 10.5), (9.5, 9, 13.5), dict(every(('l', 0, 3)), up='l', down='l'))])
    put('shelf_0_v0', tex(f='cupboard', w='mahogany'), [el((0, 0, 0), (16, 16, 16), faced('f', 'w'))])
    frame = [elx((0, 0, 15), (16, 16, 16), {'north': 'm', 'south': 'w', 'east': 'w', 'west': 'w', 'up': 'w', 'down': 'w'}),
             elx((0, 0, 0), (16, 1, 16), every('w')), elx((0, 0, 0), (1, 16, 15), every('w')), elx((15, 0, 0), (16, 16, 15), every('w'))]
    # Every shelf is closed at the top, so that glasses can stand on the highest row.
    lid = elx((1, 15, 0), (15, 16, 15), {'north': 'w', 'up': 'w', 'down': 'w'})
    # A bare shelf: the mirror and the wood, nothing on it; the bottles stand together in the middle of the back bar.
    put('shelf_0_v%d' % SHELF_BARE, tex(m='mirror', w='mahogany'), frame + [lid, elx((1, 7.5, 2), (15, 8.5, 15), every('w'))])
    for v in range(1, SHELF_SETS + 1):
        b, back = 'bottles_%d' % (2 * v - 2), 'bottles_%d' % (2 * v - 1)
        put('shelf_0_v%d' % v, tex(m='mirror', w='mahogany', b=b, k=back), [elx((0, 0, 15), (16, 16, 16), {'north': 'm', 'south': 'w', 'east': 'w', 'west': 'w', 'up': 'w', 'down': 'w'}),
            elx((0, 0, 0), (16, 1, 16), every('w')), elx((0, 0, 0), (1, 16, 15), every('w')), elx((15, 0, 0), (16, 16, 15), every('w')), lid,
            elx((1, 1, 9), (15, 15, 9), {'north': 'b'}), elx((1, 1, 5), (15, 14, 5), {'north': 'k'})])
    put('counter_0', tex(f='cabinet', t='steel_top'), [el((0, 0, 0), (16, 16, 16), {'north': 'f', 'south': 'f', 'east': 'f', 'west': 'f', 'up': 't', 'down': 'f'})])
    put('stove_0', tex(f='range', t='hob', s='range_side', p='pan'), [el((0, 0, 0), (16, 16, 16), {'north': 'f', 'south': 's', 'east': 's', 'west': 's', 'up': 't', 'down': 's'}),
        cut((2, 16, 9), (8, 20, 15), dict(every('p'), up=('p', 0, 4), down=('p', 0, 4)))])
    put('host_0', tex(w='mahogany', t='host_top', b='brass', s='shade_green'), [elx((4, 0, 4), (12, 12, 12), every('w')), elx((3, 0, 3), (13, 1, 13), every('w')),
        elx((2.5, 12, 2.5), (13.5, 13.5, 13.5), {'up': 't', 'down': 'w', 'north': 'w', 'south': 'w', 'east': 'w', 'west': 'w'}, {'origin': [8, 12, 8], 'axis': 'x', 'angle': -22.5}),
        rod((11, 13, 11), (12, 16, 12), 'b'), cut((9.5, 15.5, 9.5), (13.5, 17, 13.5), dict(every(('s', 1, 1)), up=('s', 1, 4), down=('s', 8, 4)))])
    put('bar_0', tex(front='bar_panel', top='bar_top', b='brass'), [elx((0, 0, 1), (16, 15, 16), {'north': 'front', 'south': 'top', 'east': 'front', 'west': 'front', 'up': 'top', 'down': 'top'}),
        elx((0, 15, 0), (16, 16, 16), every('top')), rod((0, 1.5, -1.5), (16, 2.5, -.5), 'b')])
    # The bar torn up (the owner, December 8: "Daniel should be able to break the bar itself too"): its padded front stove in and
    # down, the top's slab broken off and tipped across it, the brass rail wrenched loose, splinters and glass under it all.
    for v in range(4):
        a = ANGLES[(v + 1) % 4]
        put('bar_1_v%d' % v, tex(front='bar_panel', top='bar_top', b='brass', bits='splinters_%d' % v), [el((0, 0, 0), (16, .5, 16), {'up': 'bits', 'down': 'bits'}),
            elx((0, 0, 9 + v), (16, 4 - v // 2, 16), {'north': 'front', 'south': 'top', 'east': 'front', 'west': 'front', 'up': 'top', 'down': 'top'}),
            elx((1 + v, 0, 2), (15, 1.5, 9 - v // 2), {'up': 'front', 'down': 'front', 'north': 'top', 'south': 'top', 'east': 'top', 'west': 'top'}, ry((8, 0, 6), a)),
            elx((2, 1, 5 + v), (14 - v, 2, 12), every('top'), {'origin': [8, 1, 8], 'axis': 'x', 'angle': 22.5 if v % 2 else -22.5}),
            rod((0, .5, 1 + v), (13 - v, 1.3, 1.8 + v), 'b', ry((6, 0, 2), ANGLES[(v + 3) % 4]))])


# ---- outside, the kitchen, the doors, the stage, the paper, the drinks and the jacket (the review of December 15: the outside of the
# building, the back lot, the kitchen's sink and its fittings, the doors and the stage leant on vanilla blocks or were bare; the long
# walls repeated one paper tile; the drinks and the jacket were vanilla items). Every one drawn here for this club and nowhere else. ----
def bond(pal, mortar, name, rows=4, length=8, jitter=8):
    """Brick in stretcher bond: each course `rows` pixels (the brick and its mortar bed), each brick `length` long with its joint, every
    other course moved half a brick; each brick its own shade, its top edge catching the light and its foot in shadow. Returns the picture
    and the bricks, (x0, y0, x1, y1) each, for the variants to work on."""
    im = plain(mortar); d = ImageDraw.Draw(im); r = rng(name); cells = []
    for row, y in enumerate(range(0, 16, rows)):
        off = length // 2 if row % 2 else 0
        for x in range(-off, 16, length):
            c = shade(r.choice(pal), r.randint(-jitter, jitter)); x0, x1 = max(0, x), min(15, x + length - 2)
            d.rectangle((x0, y, x1, y + rows - 2), fill=c); d.line((x0, y, x1, y), fill=shade(c, 10)); d.line((x0, y + rows - 2, x1, y + rows - 2), fill=shade(c, -10))
            cells.append((x0, y, x1, y + rows - 2))
    return speckle(im, name, .1, 6), cells


CLUB_BRICK = ('#8e4a34', '#7e4030', '#9a5638', '#844634', '#8a4e3a')
YARD_BRICK = ('#9a8a5e', '#8a7a50', '#a89464', '#7e6e48', '#6e6040')


def club_brick(v):
    """The club's own back wall: a soft red brick in a pale lime mortar. Four ways, so a long wall does not repeat: plain; a brick
    replaced in a newer, brighter one and soot down from the flue; three bricks spalled by frost and a patch of fresh pointing; salt
    bloomed out of the lower courses and a crack stepping down the joints. 0.4.846: two more that are plain (4, 5), each brick in another of the five reds;
    the three with something to them had each stood in a quarter of the wall, the same crack beside the same crack, and turn up now and then."""
    im, cells = bond(CLUB_BRICK, '#a49c8a', 'club_brick%d' % v); d = ImageDraw.Draw(im); r = random.Random(1500 + v); px = im.load()
    if v == 1:
        x0, y0, x1, y1 = cells[r.randrange(len(cells))]; d.rectangle((x0, y0, x1, y1), fill='#a8644a'); d.line((x0, y0, x1, y0), fill='#bc7458')
        for y in range(16):
            for x in range(16):
                k = max(0, 4 - abs(x - 4 - y // 4)) * 3
                if k: px[x, y] = shade(px[x, y], -k)
    elif v == 2:
        for x0, y0, x1, y1 in r.sample(cells, 3):
            for _ in range(5): px[r.randint(x0, x1), r.randint(y0, y1)] = hexa('#4e2418')
            d.point((x0 + 1, y0 + 1), fill='#c87a5a')
        for y in range(3, 16, 4):
            for x in range(8, 16): px[x, y] = hexa('#c4bcac')
    elif v == 3:
        for y in range(9, 16):
            for x in range(16):
                if r.random() < .06 + (y - 9) * .03: px[x, y] = hexa('#d8d2c4')
        d.line((9, 4, 9, 7), fill='#5a3a2a'); d.line((9, 7, 12, 7), fill='#5a3a2a'); d.line((12, 8, 12, 10), fill='#5a3a2a')
    return im


def club_brick_top():
    """The top of a course of the club's brick where it shows (a corner, a sill): headers and their joints."""
    im = plain('#a49c8a'); d = ImageDraw.Draw(im); r = rng('brick_top')
    for y in range(0, 16, 8):
        for x in range(0 if y else 2, 16, 4): d.rectangle((x, y, x + 2, y + 6), fill=shade(r.choice(CLUB_BRICK), r.randint(-8, 8)))
    return speckle(im, 'brick_top', .1, 5)


def damp_course(v):
    """The foot of the wall: two courses of hard engineering brick, nearly black, under the slate line of the damp course, the club's
    red over it; splashed and stained up from the tarmac."""
    im = club_brick(v); d = ImageDraw.Draw(im); r = random.Random(1600 + v)
    for row, y in enumerate((8, 12)):
        off = 4 if row % 2 else 0
        for x in range(-off, 16, 8):
            c = shade('#3a3a46', r.randint(-8, 8)); d.rectangle((max(0, x), y, min(15, x + 6), y + 2), fill=c); d.line((max(0, x), y, min(15, x + 6), y), fill=shade(c, 14))
        d.line((0, y + 3, 15, y + 3), fill='#7a766c')
    d.line((0, 7, 15, 7), fill='#22242a')
    for _ in range(12 + v * 6): d.point((r.randrange(16), r.randint(11, 15)), fill='#5a5248')
    return im


def coping(v, top=False):
    """The parapet along the flat roof's edge: a cast stone coping over the last course, its drip throwing a shadow; weathered (0) or
    gone green with lichen on its top (1). With top, the coping seen from above."""
    if top:
        im = plain('#aaa69a'); d = ImageDraw.Draw(im); r = random.Random(1700 + v)
        for x in (7, 15): d.line((x, 0, x, 15), fill='#7e7a70')
        d.line((0, 8, 15, 8), fill='#c4c0b4')
        for _ in range(30): d.point((r.randrange(16), r.randrange(16)), fill=r.choice(('#9a968a', '#b8b4a8', '#5a6a3a' if v else '#8a867c')))
        return im
    im = club_brick(v * 2); d = ImageDraw.Draw(im); r = random.Random(1710 + v)
    d.rectangle((0, 0, 15, 4), fill='#aaa69a'); d.line((0, 0, 15, 0), fill='#c8c4b8'); d.line((0, 4, 15, 4), fill='#6a665c'); d.line((0, 5, 15, 5), fill='#3a2a22')
    for x in (7, 15): d.line((x, 0, x, 4), fill='#7e7a70')
    for _ in range(10): d.point((r.randrange(16), r.randrange(1, 4)), fill=r.choice(('#9a968a', '#5a6a3a' if v else '#8a867c')))
    for x in range(16):
        if r.random() < .35: d.line((x, 6, x, 6 + r.randint(1, 4)), fill=shade(im.getpixel((x, 7)), -18))
    return im


def iron(name):
    """Cast iron painted black, its paint gone in places to rust: the drainpipe three pixels wide, the box it runs from and that box's lip, its straps."""
    ink = {'h': '#565b62', 'm': '#33373c', 'd': '#1d1f22', 'r': '#7a4524', 'R': '#5a3420'}
    pipe = '''
        hmd
        hmd
        hmd
        hrd
        hmd
        hmd
        hmd
        hmd
        rmd
        Rmd
        hmd
        hmd
        hmd
        hmr
        hmd
        hmd'''
    box = '''
        mmmmmmm
        hmmmmmd
        hmmmmrd
        hmmmmRd
        ddddddd'''
    return page((0, 0, redrawn.art(pipe, ink)), (3, 0, redrawn.art(box, ink)), (3, 5, redrawn.art('hhhhhhhh', ink)), (3, 6, redrawn.art('hhhhm\nddddd', ink)))


def window_frosted():
    """The toilet's window in the back wall: a sill of stone, a painted frame of four small panes of reeded glass, lit warm from inside."""
    im = club_brick(2); d = ImageDraw.Draw(im)
    d.rectangle((2, 1, 13, 12), fill='#e8e4d8'); d.rectangle((3, 2, 12, 11), fill='#f2d894')
    for x in range(3, 13):
        for y in range(2, 12): d.point((x, y), fill=('#f6e2a8', '#e8c878', '#f2d894')[(x + (y // 3)) % 3])
    d.line((7, 2, 8, 2), fill='#e8e4d8'); d.line((7, 2, 7, 11), fill='#e8e4d8'); d.line((8, 2, 8, 11), fill='#d4d0c4'); d.line((3, 6, 12, 6), fill='#e8e4d8')
    d.rectangle((1, 13, 14, 14), fill='#aaa69a'); d.line((1, 13, 14, 13), fill='#c8c4b8'); d.line((1, 15, 14, 15), fill='#3a2a22')
    return im


def extractor():
    """The kitchen's extractor in the back wall: a square of louvres in a steel frame, greasy, its blades open, dark behind, the brick
    under it stained where the grease ran."""
    im = club_brick(1); d = ImageDraw.Draw(im)
    d.rectangle((2, 2, 13, 13), fill='#8a8e92'); d.rectangle((3, 3, 12, 12), fill='#1a1a1c')
    for y in range(3, 13, 2): d.line((3, y, 12, y), fill='#9a9ea2'); d.line((3, y + 1, 12, y + 1), fill='#2a2a2c')
    for x, y in ((3, 14), (6, 14), (11, 14), (6, 15)): d.point((x, y), fill='#4a3a1e')
    return im


def louvre():
    """The extractor's outside, eleven pixels square: five steel blades in a frame, the dark between them, and grease run down from the lowest."""
    return page((0, 0, redrawn.art('''
        hhhhhhhhhhm
        hsssssssssd
        hkkkkkkkkkd
        hsssssssssd
        hkkkkkkkkkd
        hsssssssssd
        hkkkkkkkkkd
        hsssssgsssd
        hkkkkkgkkkd
        hsssssgsssd
        mdddddddddd''', {'h': '#b8bcc0', 'm': '#8a8e92', 's': '#a4a8ac', 'k': '#33363a', 'd': '#5e6266', 'g': '#7a6236'})), (11, 0, field(2, 11, '#7e8286')))


def lintel():
    """The concrete lintel over the back door and the brick over it."""
    im = club_brick(0); d = ImageDraw.Draw(im); r = rng('lintel')
    d.rectangle((0, 10, 15, 15), fill='#a8a498'); d.line((0, 10, 15, 10), fill='#c4c0b4'); d.line((0, 15, 15, 15), fill='#5a564c')
    for _ in range(14): d.point((r.randrange(16), r.randint(11, 14)), fill=r.choice(('#8e8a7e', '#bcb8ac')))
    for x in range(16):
        if r.random() < .3: d.line((x, 14, x, 15), fill='#6a6458')
    return im


WIDE = {'M': ('10001', '11011', '10101', '10001', '10001'), 'W': ('10001', '10001', '10101', '11011', '10001')}


def sign_write(d, y, text, ink, x0, x1, scale):
    """The small font, centred, with an M and a W five wide so they read as themselves on a sign."""
    width = sum((6 if ch in WIDE else 4) * scale for ch in text) - scale; x = x0 + (x1 - x0 + 1 - width) // 2
    for ch in text:
        if ch in WIDE:
            for j, row in enumerate(WIDE[ch]):
                for i, bit in enumerate(row):
                    if bit == '1': d.rectangle((x + i * scale, y + j * scale, x + (i + 1) * scale - 1, y + (j + 1) * scale - 1), fill=ink)
            x += 6 * scale
        else: x = write(d, x, y, ch, ink, scale)


def club_sign():
    """The club's sign over the back door, a painted board screwed to the brick: SOCIAL CLUB, MEMBERS ONLY. Two cells across, 64 to the block; the board is
    the middle twelve rows, the left half as read first. 0.4.846: the words stay as fine as they must be to be read; the board's paint is worn, and gone
    along its foot, in the block's own pixels, where it had been peppered with specks a quarter of that size."""
    im = Image.new('RGBA', (128, 64), (0, 0, 0, 0)); d = ImageDraw.Draw(im); r = random.Random(1800)
    d.rectangle((0, 8, 127, 55), fill='#22324a')
    for y in range(8, 56, 4):
        for x in range(0, 128, 4):
            c = r.choices((None, '#1e2c42', '#273852'), (80, 11, 9))[0]
            if c: d.rectangle((x, y, x + 3, y + 3), fill=c)
    d.rectangle((3, 11, 124, 52), outline='#d8ccaa')
    centred(d, 17, 'SOCIAL CLUB', '#ece2c4', 0, 127, 2)
    sign_write(d, 35, 'MEMBERS ONLY', '#ece2c4', 0, 127, 2)
    for x, y in ((6, 14), (121, 14), (6, 49), (121, 49)): d.rectangle((x, y, x + 1, y + 1), fill='#8a8e92')
    for x in (4, 20, 24, 60, 88, 92, 112): d.rectangle((x, 52, x + 3, 55), fill='#4a3a2e')
    return im.crop((0, 0, 64, 64)), im.crop((64, 0, 128, 64))


def board_edge():
    return grain('#22324a', '#1a2638', '#2e405a', 'board_edge', False)


def tarmac(v):
    """The back lot's tarmac: black stone chippings in their binder, worn gray. Plain (0); cracked, with a weed in the crack (1); the painted line of a bay
    along its foot, worn to the stone (2), which goes where a bay is marked and is laid turned a quarter there, so that the squares make one line along the
    fence; an oil stain where a car stood (3). 0.4.846: the crack and the stain had been in every fourth square each; the ground is plain now, turned four
    ways, and they turn up now and then (NOW_AND_THEN)."""
    im = plain('#3c3c40'); px = im.load(); r = random.Random(1900)
    for y in range(16):
        for x in range(16): px[x, y] = hexa(r.choices(('#3c3c40', '#353539', '#434347', '#4d4d51'), (60, 20, 16, 4))[0])
    if v == 1:
        im = looks.crack(im, (2, 6), (1, 0), 12, 1911, -20); px = im.load()
        for x, y, c in ((7, 5, '#4a7a2e'), (8, 4, '#5a8a34'), (6, 4, '#3a6a24'), (8, 5, '#3a6a24')): px[x, y] = hexa(c)
    elif v == 2:
        for y in range(16):
            for x in (13, 14):
                if r.random() < .8: px[y, x] = hexa(r.choice(('#d4cebc', '#c4beac')))
    elif v == 3: im = looks.spot(im, (8, 8), 4.4, 1913, -15)
    return im


def yard_brick(v):
    """The back lot's own walls: an older yellow stock brick in a sooty mortar, not the club's. Plain and sooted (0, and 3 with its bricks in other
    yellows); moss in the low joints (1); a patch rebuilt in odd red bricks (2)."""
    im, cells = bond(YARD_BRICK, '#5e5a50', 'yard_brick%d' % v, jitter=10); px = im.load(); r = random.Random(2000 + v); d = ImageDraw.Draw(im)
    if v in (0, 3):
        for y in range(16):
            for x in range(16):
                if r.random() < .12 + (15 - y) * .01: px[x, y] = shade(px[x, y], -14)
    elif v == 1:
        for y in range(7, 16, 4):
            for x in range(16):
                if r.random() < .5: px[x, y] = hexa(r.choice(('#3a5a24', '#4a6a2a', '#2e4a1e')))
        for _ in range(6): d.point((r.randrange(16), r.randint(10, 15)), fill='#5a7a34')
    else:
        for x0, y0, x1, y1 in cells:
            if 4 <= y0 <= 8 and x0 >= 4: d.rectangle((x0, y0, x1, y1), fill=shade('#8a4434', r.randint(-10, 8)))
    return im


def yard_coping(top=False):
    """The lot wall's top: bricks laid on edge, standing in a row."""
    if top:
        im = plain('#5e5a50'); d = ImageDraw.Draw(im); r = rng('yard_cope_top')
        for x in range(0, 16, 3): d.rectangle((x, 2, x + 1, 13), fill=shade(r.choice(YARD_BRICK), r.randint(-10, 6)))
        return im
    im = yard_brick(0); d = ImageDraw.Draw(im); r = rng('yard_cope')
    d.rectangle((0, 0, 15, 6), fill='#5e5a50')
    for x in range(0, 16, 3): c = shade(r.choice(YARD_BRICK), r.randint(-10, 6)); d.rectangle((x, 0, x + 1, 5), fill=c); d.point((x, 0), fill=shade(c, 16))
    return im


def woods_dark(v):
    """Where the woods close up: trunks behind trunks going back into the dark, nearly black, the nearest with a little bark and moss
    to them, the gaps between them blacker still. Four, each with its own trunks, so a long wall of it is never the same tree twice."""
    im = plain('#060706'); d = ImageDraw.Draw(im); r = random.Random(2100 + v); px = im.load()
    for depth, (c, cmax) in enumerate((('#0e100d', 3), ('#161511', 2), ('#1e1c17', 2))):
        for _ in range(cmax):
            x = r.randrange(16); w = r.randint(1, 2 + depth)
            for y in range(16):
                xx = x + (1 if r.random() < .08 else 0)
                for k in range(w): px[(xx + k) % 16, y] = shade(c, r.randint(-3, 3))
            if depth == 2:
                for y in range(0, 16, r.randint(2, 4)): px[(x + r.randint(0, w - 1)) % 16, y] = hexa('#2a2620')
                if r.random() < .7:
                    for y in range(r.randint(8, 12), 16): px[x % 16, y] = hexa(r.choice(('#16200f', '#1a2612')))
    return im


def bulkhead():
    """The caged bulkhead lamp over the back door, its front seven pixels square: a frosted dome, lit."""
    return page((0, 0, redrawn.art('''
        kyyyyyk
        yYYYYYy
        yYWWWYy
        yYWWWYy
        yYWWWYy
        yYYYYYy
        kyyyyyk''', {'k': '#3a3a3c', 'y': '#dccf98', 'Y': '#f6eec8', 'W': '#fffef4'})))


def bulk_glass():
    """The same dome from the side, ribbed."""
    im = Image.new('RGBA', (16, 16)); d = ImageDraw.Draw(im)
    for x in range(16): d.line((x, 0, x, 15), fill=('#f4ecc6', '#dccf98')[x % 2])
    return im


def cast():
    im = plain('#2e2e30'); d = ImageDraw.Draw(im); r = rng('cast')
    for _ in range(30): d.point((r.randrange(16), r.randrange(16)), fill=r.choice(('#3a3a3e', '#242426', '#4a3a2a')))
    for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)): d.point((x, y), fill='#8a8a8e')
    return im


BINS = ('#33463a', '#2e3a32')


def bin_side(v):
    """A wheelie bin's side: molded plastic with two ribs across it, scuffed; the second one older, with mud splashed up it."""
    base = BINS[v]; im = plain(base); d = ImageDraw.Draw(im)
    d.line((0, 0, 15, 0), fill=shade(base, -20))
    for y in (4, 9): d.line((0, y, 15, y), fill=shade(base, 20)); d.line((0, y + 1, 15, y + 1), fill=shade(base, -14))
    d.line((0, 13, 15, 13), fill=shade(base, -20))
    for x, y, n in (((2, 7, 3), (8, 2, 2)), ((1, 2, 3), (6, 7, 4)))[v]: d.line((x, y, x + n - 1, y), fill=shade(base, 12))
    if v:
        for x, y in ((0, 12), (1, 12), (1, 11), (4, 12), (7, 12), (7, 11), (8, 12), (11, 12)): d.point((x, y), fill='#4a3e2a')
    return im


def bin_front(v):
    """Its front, twelve pixels by fourteen: a raised plate with the bin's number painted on it (0.4.846: the first had borne the word CLUB, which takes
    more pixels than a bin is wide)."""
    base = BINS[v]; im = field(12, 14, base); d = ImageDraw.Draw(im)
    d.line((0, 0, 11, 0), fill=shade(base, -20)); d.line((0, 13, 11, 13), fill=shade(base, -20)); d.rectangle((2, 3, 9, 11), fill=shade(base, 7))
    d.line((2, 3, 9, 3), fill=shade(base, 22)); d.line((2, 11, 9, 11), fill=shade(base, -16))
    write(d, 4, 5, '12'[v], '#d8d4c4')
    if v:
        for x, y in ((1, 12), (4, 12), (5, 12), (10, 12)): d.point((x, y), fill='#4a3e2a')
    return page((0, 0, im))


def bin_lid(v):
    """Its lid from above, thirteen pixels square: two ribs across it and the hinge at the back; under it the row for the lid's edge."""
    base = BINS[v]; im = field(13, 13, shade(base, 4), 14, 10); d = ImageDraw.Draw(im)
    for y in (3, 7): d.line((2, y, 10, y), fill=shade(base, 20)); d.line((2, y + 1, 10, y + 1), fill=shade(base, -12))
    d.line((0, 11, 12, 11), fill=shade(base, -20))
    return page((0, 0, im), (0, 13, field(16, 1, shade(base, 16))))


def binbag():
    """A tied black bag: folds that catch the light."""
    im = plain('#17171a'); d = ImageDraw.Draw(im)
    for a, b in (((1, 2), (4, 1)), ((7, 3), (9, 5)), ((3, 6), (5, 9)), ((11, 1), (12, 4)), ((10, 9), (13, 8)), ((1, 11), (3, 13)), ((7, 12), (10, 13))): d.line((*a, *b), fill='#2c2c32')
    for x, y in ((2, 1), (8, 4), (12, 2), (4, 7), (11, 9)): d.point((x, y), fill='#55555e')
    return im


def wheel():
    """A bin's wheel, two pixels square."""
    return page((0, 0, redrawn.art('hm\nmk', {'h': '#4a4a4e', 'm': '#2c2c2e', 'k': '#19191a'})))


def empties(top):
    """A plastic crate of empties out for the brewery, fourteen pixels long: its side with a hand hole and the bottles showing through the slots; from
    above, sixteen necks standing in their grid."""
    ink = {'h': '#c8483e', 'r': '#a8282a', 'd': '#7c1c22', 'k': '#2a0e10', 'b': '#5a3a18', 'g': '#33502a', 'B': '#8a5e2a', 'G': '#5c7e42', 'c': '#d4b058', 'C': '#f0d890'}
    if top:
        return page((0, 0, redrawn.art('''
            hhhhhhhhhhhhr
            hBbkGgdBbkBbd
            hbbkggdbbkbbd
            hkkkkkdkkkkkd
            hGgkBbdBbkGgd
            hggkbbdbbkggd
            hdddddddddddd
            hBbkBbdCckBbd
            hbbkbbdcckbbd
            hkkkkkdkkkkkd
            hBbkGgdGgkBbd
            hbbkggdggkbbd
            rdddddddddddd''', ink)))
    return page((0, 0, redrawn.art('''
        hhhhhhhhhhhhhh
        rrrrkkkkkkrrrr
        rrrrrrrrrrrrrr
        rrbbbrggrbbbrr
        rrbbbrggrbbbrr
        rrrrrrrrrrrrrr
        dddddddddddddd''', ink)))


def chainlink(top=False):
    """Chain-link, galvanized and rusting, on its own (clear between the wires). At the top of a fence, the mesh sags off its wire."""
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0)); px = im.load(); r = rng('chainlink%d' % top)
    for y in range(16):
        for x in range(16):
            sag = 3 + int(round(2.2 * (1 - ((x - 7.5) / 8) ** 2))) if top else -1
            if y < sag: continue
            if (x + y) % 4 == 0 or (x - y) % 4 == 0: px[x, y] = hexa(r.choice(('#a8aeac', '#8e9492', '#9aa09e', '#7a5a3a' if r.random() < .3 else '#a0a6a4')))
    d = ImageDraw.Draw(im)
    if top: d.line((0, 1, 15, 1), fill='#b8bcba')
    else: d.line((0, 14, 15, 14), fill='#8e9492')
    return im


def fence_post():
    im = plain('#a29e92'); d = ImageDraw.Draw(im); r = rng('post')
    for _ in range(40): d.point((r.randrange(16), r.randrange(16)), fill=r.choice(('#8e8a7e', '#b4b0a4', '#7a766c')))
    d.line((0, 0, 0, 15), fill='#c0bcb0'); d.line((15, 0, 15, 15), fill='#6a665c')
    for y in (4, 11): d.point((7, y), fill='#3a3a3a'); d.point((8, y), fill='#3a3a3a')
    return im


# The kitchen.
def sink_top():
    """The kitchen's sink from above: a double bowl with its plug holes, a ribbed drainer at the right with a cloth over its front edge, and the ledge the
    taps stand on at the back (0.4.846: the ledge had been drawn along the front, and the taps stood in the bowls)."""
    return page((0, 0, redrawn.art('''
        hhhhhhhhhhhhhcch
        mmmmmmmmmmmmmcCm
        mkkkklmkkkklmcCm
        mkddddmkddddmccm
        mkddddmkddddmsmm
        mkddddmkddddmsmm
        mkdpddmkdpddmsmm
        mkddddmkddddmsmm
        mkddddmkddddmsmm
        mkddddmkddddmsmm
        mlllllmlllllmsmm
        mmmmmmmmmmmmmsmm
        hhhhhhhhhhhhhhhh
        mmmmmmmmmmmmmmmm
        mmmmmmmmmmmmmmmm
        ssssssssssssssss''', {'h': '#cdd1d5', 'm': '#b4b8bc', 's': '#8e9296', 'k': '#5e6266', 'd': '#7e8286', 'l': '#d4d8dc', 'p': '#232326', 'c': '#c8d8e2', 'C': '#9ab0be'})))


def chrome():
    return strips('#e4e8eb', '#b4b9be', '#7a7f85')


def wire_shelf():
    """A wire shelf from above, thirteen pixels deep: wires with gaps between them, and the two rails and the rib that carry them."""
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    for x in range(0, 16, 2): d.line((x, 0, x, 12), fill='#a4a8ac')
    for y in (0, 6, 12): d.line((0, y, 15, y), fill='#c4c8cc')
    return im


def post_steel():
    """The shelving's uprights, a pixel wide: a lit side, the front with a hole punched in it here and there, a dark side."""
    im = plain('#9a9ea2'); d = ImageDraw.Draw(im); d.line((0, 0, 0, 15), fill='#b6babe'); d.line((2, 0, 2, 15), fill='#7e8286')
    for y in range(2, 16, 5): d.point((1, y), fill='#7e8286')
    return im


@functools.lru_cache(None)
def pots():
    """The steel on the kitchen's shelves: five pots and deep trays with their lids on, each face drawn at its own size, a grip at either end."""
    steel, out = ('#d8dce0', '#a6aaae', '#7e8286', '#c8ccd0', '#6a6e72'), {}
    for w, h in ((7, 7), (5, 5), (5, 4), (5, 6), (3, 6)):
        im = vessel(w, h, *steel); d = ImageDraw.Draw(im); d.line((0, 1, w - 1, 1), fill='#8e9296')
        if w > 3: d.point((0, 3), fill='#3a3a3e'); d.point((w - 1, 3), fill='#3a3a3e')
        out['side%d_%d' % (w, h)] = im
    for w, h in ((9, 7), (7, 5), (7, 4), (9, 6), (7, 6)):
        im = vessel(w, h, *steel); d = ImageDraw.Draw(im); d.line((0, 1, w - 1, 1), fill='#8e9296'); d.line((w // 2 - 1, 3 if h > 4 else 2, w // 2 + 1, 3 if h > 4 else 2), fill='#3a3a3e')
        out['side%d_%d' % (w, h)] = im
    for w, h in ((7, 9), (5, 7), (5, 9), (3, 7)):
        im = field(w, h, '#b4b8bc', 24, 30); d = ImageDraw.Draw(im); d.line((w // 2, h // 2 - 1, w // 2, h // 2 + 1), fill='#3a3a3e'); out['lid%d_%d' % (w, h)] = im
    return sheet('stockpot', 32, **out)


def pot(a, b):
    w, h, l = (math.ceil(b[i] - a[i]) for i in range(3)); front, side = 'side%d_%d' % (w, h), 'side%d_%d' % (l, h)
    return laid(pots(), 's', a, b, front, east=side, west=side, up='lid%d_%d' % (w, l), down='lid%d_%d' % (w, l))


def plate_stack():
    """Stacks of the club's plates: the rims one over another, and three stacks from above, each plate with a green line around it."""
    im = plain('#efece2'); d = ImageDraw.Draw(im)
    for y in range(1, 5, 2): d.line((0, y, 15, y), fill='#bdb8aa')
    for x, w, h in ((0, 5, 8), (5, 4, 8), (9, 7, 7)):
        d.rectangle((x, 5, x + w - 1, 4 + h), fill='#efece2'); d.rectangle((x + 1, 6, x + w - 2, 3 + h), outline='#3c6e56')
        if w > 5: d.rectangle((x + 2, 7, x + w - 3, 2 + h), fill='#dcd8cc')
    return im


def hood():
    """The extractor hood over the range: its canopy, sixteen pixels by six, in brushed steel with a bright edge and a greasy lip, and the duct above it."""
    ink = {'h': '#ccd0d4', 'm': '#a8acb0', 'l': '#b6babe', 'd': '#7e8388', 'g': '#8a7444'}
    return page((0, 0, redrawn.art('''
        hhhhhhhhhhhhhhhh
        mmllllmmmmmlllmm
        mmmmmmmlllmmmmmm
        mlllmmmmmmmmllll
        dddddddddddddddd
        lllgllllllggllll''', ink)), (0, 6, redrawn.art('''
        hmmmmmmmmmmd
        hmmlllmmmmmd
        hmmmmmmmmmmd
        hmmmmmmlllmd
        hddddddddddd
        hhhhhhhhhhhd
        hmllmmmmmmmd
        hmmmmmmllmmd
        hmmmmmmmmmmd
        hddddddddddd''', ink)))


def hood_filter():
    im = plain('#6a6a6a'); d = ImageDraw.Draw(im)
    for x in range(0, 16, 2): d.line((x, 0, x, 15), fill='#8a8478'); d.line((x + 1, 0, x + 1, 15), fill='#3a3630')
    for x, y in ((3, 4), (9, 10), (12, 3)): d.point((x, y), fill='#a8843a')
    d.rectangle((0, 0, 15, 15), outline='#9a9ea2')
    return im


def chopping_board():
    """The chopping board, eight pixels by six, scored by the knife; its edge under it."""
    return page((0, 0, redrawn.art('''
        llllllll
        lwwwwwwm
        lwkwwkwm
        lwwkwwkm
        lwwwwwwm
        lmmmmmmm''', {'l': '#ecd6a6', 'w': '#d8bc8a', 'm': '#c0a06c', 'k': '#b8986a'})), (0, 6, redrawn.art('mmmmmmmm', {'m': '#b8986a'})))


def knife():
    """The knife on it: a black handle and a blade, seven pixels in all."""
    return page((0, 0, redrawn.art('kkkssss', {'k': '#1e1e20', 's': '#dfe3e7'})))


def onion():
    """An onion, from the side and from above."""
    ink = {'l': '#e0a466', 'm': '#c8884a', 'd': '#9a5e2c', 'r': '#e8dcc0'}
    return page((0, 0, redrawn.art('lmm\nmmd', ink)), (0, 2, redrawn.art('lmm\nmrm\nmmd', ink)))


def tickets():
    """The orders clipped to the pass, sixteen pixels by ten: slips three pixels wide, each with the table's number in ink at its head and a line or two
    of scrawl, one of them yellow, none as long as the next."""
    return page((0, 0, redrawn.art('''
        ssssssssssssssss
        nnn.nnn.nnn.nnn.
        ppp.ppp.yyy.ppp.
        pii.iip.iiy.pii.
        ppp.ppp.yyy.ppp.
        iip.pii.yiy.iip.
        ppp.ppp.yyy.ppp.
        .pp.ppp.....pii.
        ....iip.....ppp.
        ....ppp.........''', {'s': '#a4a8ac', 'n': '#4a4a62', 'p': '#f0ecdc', 'y': '#ecd894', 'i': '#a09c98'})))


def heat_lamp():
    """The bar of lamps that keeps the plates warm: its front, its underside with the three lamps, its top."""
    ink = {'h': '#6e6e74', 'm': '#4a4a50', 'd': '#2e2e32', 'o': '#e8743c', 'O': '#ffd49a'}
    return page((0, 0, redrawn.art('''
        hhhhhhhhhhhhhhhh
        mmoommmmoommmoom
        dddddddddddddddd
        ddOoddddOodddOod
        ddooddddoodddood
        dddddddddddddddd
        hhhhhhhhhhhhhhhh
        mmmmmmmmmmmmmmmm
        mmmmmmmmmmmmmmmm
        dddddddddddddddd''', ink)))


# The doors.
def veneer(name):
    return speckle(grain('#8a6a44', '#7a5c3a', '#9a7a52', name), name, .05, 4)


def swing_door(upper):
    """The kitchen's swing door from the dining room, fourteen pixels wide (columns 1 to 14): a veneered leaf, a steel kick plate and push plate scuffed by
    every tray through it; up top, a round porthole of wired glass to see who is coming."""
    im = veneer('swing%d' % upper); d = ImageDraw.Draw(im)
    if upper:
        for y, (x0, x1) in enumerate(((5, 10), (4, 11), (3, 12), (3, 12), (3, 12), (3, 12), (3, 12), (3, 12), (4, 11), (5, 10)), 4):
            d.line((x0, y, x1, y), fill='#c8ccd0' if y < 12 else '#868c90'); d.point((x1, y), fill='#868c90')
            if 4 < y < 13: d.line((x0 + 1, y, x1 - 1, y), fill=(150, 170, 178, 160) if y in (7, 10) else (176, 198, 206, 140))
        for x in (6, 9): d.line((x, 5, x, 12), fill=(150, 170, 178, 160))
        for a, b in (((4, 8), (7, 5)), ((8, 11), (11, 8))): d.line((*a, *b), fill=(226, 238, 242, 190))
    else:
        d.rectangle((1, 10, 14, 15), fill='#a8acb0'); d.line((1, 10, 14, 10), fill='#d0d4d8'); d.line((1, 15, 14, 15), fill='#7e8286')
        for x, y, n in ((3, 12, 3), (9, 11, 2), (7, 13, 4), (2, 14, 2), (12, 13, 2)): d.line((x, y, x + n - 1, y), fill='#8a8e92')
        d.rectangle((10, 1, 13, 7), fill='#b8bcc0'); d.line((10, 1, 13, 1), fill='#dfe3e7'); d.line((10, 1, 10, 7), fill='#dfe3e7'); d.line((10, 7, 13, 7), fill='#7a7e82'); d.line((13, 2, 13, 7), fill='#7a7e82')
    return im


def fire_door(upper, inside):
    """The service door, a steel fire door in gray-green gloss, fourteen pixels wide (columns 1 to 14): inside, the scuffs of the crates under its push bar;
    outside, plain and rusting at its foot, nothing to take hold of."""
    base = '#5e6c64'; im = plain(base); d = ImageDraw.Draw(im); r = rng('fire%d%d' % (upper, inside))
    for y in range(2, 15, 3):
        x = r.randint(2, 11); d.line((x, y, x + r.randint(1, 3), y), fill=shade(base, r.choice((-9, 8))))
    d.line((1, 0, 1, 15), fill=shade(base, 18)); d.line((14, 0, 14, 15), fill=shade(base, -18))
    if not upper:
        if inside:
            for x, y, n in ((3, 9, 3), (8, 11, 4), (4, 13, 2), (10, 14, 3), (2, 11, 2)): d.line((x, y, x + n - 1, y), fill='#424a44')
        else:
            for x, top in enumerate((13, 13, 12, 13, 14, 14, 13, 11, 12, 14, 15, 14, 13, 12, 13, 14)):
                d.line((x, top, x, 15), fill='#6a3a1e'); d.point((x, top), fill='#8a4a22')
            d.rectangle((11, 1, 12, 3), fill='#8a8e92'); d.line((11, 1, 12, 1), fill='#c4c8cc'); d.point((12, 2), fill='#1a1a1a')
    return im


def fire_sign(inside):
    """The sign on the fire door, 64 to the block: FIRE EXIT and an arrow on the inside; FIRE EXIT, KEEP CLEAR on the outside, where the
    crates and the bins get left."""
    im = Image.new('RGBA', (64, 64), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    d.rectangle((8, 16, 55, 43), fill='#f2f0e8', outline='#1e6a3a'); d.rectangle((9, 17, 54, 42), outline='#1e6a3a')
    if inside:
        centred(d, 21, 'FIRE EXIT', '#1e6a3a', 8, 55)
        d.line((20, 33, 42, 33), fill='#1e6a3a', width=3); d.polygon([(42, 28), (48, 33), (42, 38)], fill='#1e6a3a')
    else:
        centred(d, 22, 'FIRE EXIT', '#1e6a3a', 8, 55); centred(d, 32, 'KEEP CLEAR', '#1a1a1a', 8, 55)
    return im


def door_frame():
    """The doors' white woodwork: a lit edge, a chip or two in the paint."""
    im = plain('#e2ded2'); d = ImageDraw.Draw(im); d.line((0, 0, 0, 15), fill='#efece2')
    for x, y in ((1, 5), (3, 12), (2, 9)): d.point((x, y), fill='#cdc9bc')
    return im


# The stage.
def stage_boards(v):
    """The stage's top: stained boards with a nail by each joint, three ways, and (2) a strip of gaffer tape left where a microphone's stand goes. 0.4.846: a
    white star of tape and a spatter of wear had stood in every other square of the stage; the tape is one strip now and turns up now and then (NOW_AND_THEN)."""
    im = grain('#4e3420', '#432b18', '#5a3c26', 'stage_boards%d' % (v if v != 2 else 0), vertical=False); d = ImageDraw.Draw(im); r = random.Random(2300 + (v if v != 2 else 0))
    for y in (3, 7, 11, 15): d.line((0, y, 15, y), fill='#22160c')
    for y in (1, 5, 9, 13):
        j = r.randint(2, 12); d.line((j, y - 1, j, y + 1), fill='#22160c'); d.point((j + 1, y), fill='#6e6458')
    if v == 2: d.line((5, 5, 9, 5), fill='#d0c8b0'); d.line((5, 6, 8, 6), fill='#b0a890')
    return im


def tinsel(v):
    """The backdrop behind the band: a curtain of tinsel strips, silver and gold catching the lights, the dark showing between them; each
    of the four hung differently so a long run of it is not one strip repeated."""
    im = plain('#120e14'); px = im.load(); r = random.Random(2400 + v)
    for x in range(16):
        if r.random() < .18: continue
        tone = r.choice(('#b8b4c4', '#a8a4b4', '#c8a858', '#d8c88a', '#9a96a8'))
        wobble = r.randint(0, 15)
        for y in range(16):
            c = shade(tone, r.randint(-22, 12))
            if (y + wobble) % 7 == 0: c = hexa('#ffffff') if r.random() < .5 else shade(tone, 40)
            px[x, y] = c
    return im


def mic():
    """The microphone: its wire ball from the front, and from the side with the collar behind it."""
    ink = {'l': '#9a9aa2', 'm': '#6a6a72', 'd': '#45454b', 'k': '#1c1c1f'}
    return page((0, 0, redrawn.art('lm\nmd', ink)), (2, 0, redrawn.art('lmk\nmdk', ink)), (0, 2, redrawn.art('ml\ndm\nkk', ink)))


def amp_front():
    """A combo amplifier's front, twelve pixels square: its control panel with knobs and the red pilot light, the grille cloth, the maker's plate."""
    return page((0, 0, redrawn.art('''
        llllllllllll
        lkkkkkkkkkkm
        lkwkwkwkwkrm
        lkkkkkkkkkkm
        lmmmmmmmmmmm
        lgggggggggGm
        lgGgGgGgGgGm
        lggggggggGGm
        lgGgGgGgGgGm
        lgggggpppgGm
        lgGGGGGGGGGm
        mmmmmmmmmmmm''', {'l': '#e8dec6', 'm': '#b8ab8a', 'k': '#24242a', 'w': '#e4e4e8', 'r': '#e84a2a', 'g': '#6c5c46', 'G': '#584a37', 'p': '#d8c890'})))


def amp_side():
    """Its other sides, in cream cloth: rows 0 to 11 a side, rows 4 to 15 for the top."""
    im = plain('#d8ccb0'); d = ImageDraw.Draw(im); d.line((0, 0, 15, 0), fill='#e8dec6')
    for x, y, n in ((2, 3, 3), (6, 7, 2), (1, 9, 2), (10, 5, 2), (9, 9, 3)): d.line((x, y, x + n - 1, y), fill='#cec1a4')
    d.line((0, 11, 15, 11), fill='#b8ab8a')
    return im


SHELL = {'m': '#4a2a60', 'l': '#6c4688', 'd': '#331c44', 'c': '#d0d4d8', 'C': '#8e9296'}


@functools.lru_cache(None)
def shells():
    """The kit's shells in a purple wrap, each at its own size, with the bright hoops and lugs of each: the bass drum from the side and from above, the
    small drums, the big one that stands on the floor, the snare."""
    side = '''
        CmmmmmmC
        cllllllc
        cmcmmcmc
        cmcmmcmc
        cmmmmmmc
        cmmmmmmc
        cmcmmcmc
        cmcmmcmc
        cmmmmmmc
        CddddddC'''
    top = '''
        ccccc
        lllll
        lmcml
        lmcml
        lmcml
        lmcml
        lllll
        CCCCC'''
    floor = '''
        cccccc
        lmmmmd
        lcmmcd
        lcmmcd
        lmmmmd
        lcmmcd
        lmmmmd
        CCCCCC'''
    return sheet('drum_shell', 32, bass=redrawn.art(side, SHELL), over=redrawn.art(top, SHELL), floor=redrawn.art(floor, SHELL),
                 tom=redrawn.art('ccccc\nlmcmd\nlmcmd\nCCCCC', SHELL), snare=redrawn.art('cccccc\nlcmmcd\nCCCCCC', SHELL))


def drum_head():
    """The drums from above, four pixels by five and six by six: the hoop, the skin, the gray worn into it where the sticks land."""
    ink = {'c': '#c4c8cc', 'C': '#9a9ea2', 'w': '#ece8de', 'g': '#cfc8b8'}
    return page((0, 0, redrawn.art('cccC\ncwwC\ncggC\ncwwC\nCCCC', ink)), (4, 0, redrawn.art('cccccC\ncwwwwC\ncwggwC\ncwggwC\ncwwwwC\nCCCCCC', ink)))


def bass_head():
    """The bass drum's front, ten pixels square over the kit's two cells: the round head in its hoop, a gold ring painted on the skin, a port cut low to one side,
    and the shell's dark purple in the corners; and half of the head the pedal strikes."""
    ink = {'p': '#c4c8cc', 'P': '#8e9296', 'w': '#e8e2d2', 'W': '#d2cbb8', 'g': '#c8a24a', 'k': '#1a1a1a', 's': SHELL['m'], 'S': SHELL['d']}
    return page((0, 0, redrawn.art('''
        sssppppsss
        sspwwwwPss
        spwwggwwPs
        pwwgwwgwwP
        pwgwwwwgwP
        pwgwwwwgwP
        pwwgwwkkWP
        SpwwggkkPS
        SSpwwWWPSS
        SSSPPPPSSS''', ink)), (10, 0, redrawn.art('ppsss\nwwPss\nwwwPs\nwwwwP\ngwwwP\ngwwwP\nwwwWP\nwwWPS\nWWPSS\nPPSSS', ink)))


def cymbal():
    """The cymbals from above, nine pixels across and seven, and their edges: round, a groove in the brass, the bell in the middle."""
    ink = {'m': '#c8a24a', 'l': '#ecd084', 'd': '#9c7830'}
    return page((0, 0, redrawn.art('''
        ..mmmmm..
        .mlldddm.
        mlmmmmmdm
        mlmlllmdm
        mdmlmdmdm
        mdmmddmlm
        mdmmmmmlm
        .mdddllm.
        ..mmmmm..''', ink)), (9, 0, redrawn.art('''
        ..mmm..
        .mlldm.
        mlmmmdm
        mlmlmdm
        mdmmmlm
        .mdllm.
        ..mmm..''', ink)), (0, 9, redrawn.art('..mmmmm..', ink)), (9, 9, redrawn.art('..mmm..', ink)))


def stool_top():
    """Black: the foot of the microphone's stand, six pixels square, and its edge; the drummer's stool, five, and from the side: a cushion on three legs."""
    ink = {'l': '#4a4a50', 'm': '#2c2c30', 'k': '#1a1a1c', 'c': '#b4b9be', 'C': '#7a7f85'}
    return page((0, 0, redrawn.art('mllllk\nlmmmmk\nlmmmmk\nlmmmmk\nlmmmmk\nkkkkkk', ink)), (6, 0, redrawn.art('lllll\nlmmmk\nlmmmk\nlmmmk\nkkkkk', ink)),
                (0, 6, redrawn.art('mmmmmm', ink)), (11, 0, redrawn.art('lllll\nkkkkk\n.cCc.\n.cCc.\nc.C.c\ncCCCc\nc...c', ink)))


def mirrorball():
    """The mirror ball over the dance floor, six pixels across: a pixel to a mirror, most of them dull, a few throwing the light."""
    ink = {'k': '#3a3e46', 'd': '#5c626c', 'm': '#868d98', 'l': '#b4bcc8', 'w': '#ffffff'}
    one, two, top = '''
        dmlmdk
        mlwlmd
        lmlmdm
        mlmdmd
        dmdmld
        kdmddk''', '''
        kdmlmd
        dmlmlm
        mlmwmd
        lmlmdm
        mdmlmd
        dmdmdk''', '''
        dmlmld
        mlmlml
        lmwmlm
        mlmlmd
        lmlmdm
        dmdmdk'''
    return page((0, 0, redrawn.art(one, ink)), (6, 0, redrawn.art(two, ink)), (0, 6, redrawn.art(top, ink)))


def chain():
    """The ball's chain, a pixel wide: a link seen flat, the next on its edge, and so on."""
    ink = {'l': '#b2b8bd', 'm': '#8a9096', 'k': '#4a4e54'}
    return page((0, 0, redrawn.art('l\nm\nk\nl\nm\nk', ink)), (1, 0, redrawn.art('k\nl\nm\nk\nl\nm', ink)))


def club_card():
    """The club's own card on the lobby wall, where the price card hung before: SOCIAL CLUB, the dance on Fridays, the bar's hours, the
    coats in the alcove. The face as the price card's, 48 by 56 from the fourth row."""
    im = Image.new('RGBA', (64, 64), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    x0, x1, y0, y1 = 8, 55, 4, 59
    d.rectangle((x0, y0, x1, y1), fill='#f0e8d4', outline='#b8ae98')
    d.rectangle((x0, y0 + 3, x1, y0 + 11), fill='#7a1a16'); centred(d, y0 + 5, 'SOCIAL CLUB', '#f0e8d4', x0, x1)
    for y, row in ((y0 + 15, 'DANCE NIGHT'), (y0 + 21, 'EVERY FRIDAY'), (y0 + 30, 'BAR TILL 11'), (y0 + 39, 'COATS IN'), (y0 + 45, 'THE ALCOVE')):
        centred(d, y, row, '#26221e', x0, x1)
    d.line((x0 + 14, y0 + 27, x1 - 14, y0 + 27), fill='#b8ae98'); d.line((x0 + 14, y0 + 36, x1 - 14, y0 + 36), fill='#b8ae98')
    d.rectangle((x0 + 22, y0, x0 + 25, y0 + 1), fill='#8a8e92')
    return im


# The paper above the wainscot, by the wall's length (the review: "Break up the paper with 2-4 variants of course_2").
def paper_v(cornice, pv):
    """The oxblood damask again, and three ways it has aged on a long wall: (1) a paler square where a picture hung for years, its nail still there; (2) a
    seam between two drops that has come away for a hand's breadth, its edge curling; (3) a stain where water came through once, dried to a brown ring.
    0.4.846: the seam had run from edge to edge with the pattern a pixel out beside it, the water's line had been cut off at both sides, and each stood in
    every fourth square of the wall; now each lies whole inside its square over the same pattern, and turns up now and then (NOW_AND_THEN)."""
    im = paper(cornice).copy(); px = im.load(); top = 6 if cornice else 0
    if pv == 1:
        for y in range(top + 5 - top // 3, 14 if cornice else 13):
            for x in range(5, 12): px[x, y] = shade(px[x, y], 9)
        px[8, top + 1 if cornice else 3] = hexa('#2a2422')
    elif pv == 2:
        for y in range(top + 3, top + 9): px[10, y] = hexa('#3c1014')
        for y, x in ((top + 4, 11), (top + 5, 11), (top + 6, 11), (top + 7, 11), (top + 6, 12)): px[x, y] = hexa('#8c4a42' if x == 11 else '#74322e')
    else:
        ring = ('..####..', '.#....#.', '#......#', '#.....#.', '.##..#..', '...##...')
        for y, row in enumerate(ring):
            for x, c in enumerate(row):
                at = 3 + x, top + (2 if cornice else 5) + y; px[at] = hexa('#5a3420') if c == '#' else shade(px[at], -7) if '#' in row[:x] and '#' in row[x:] else px[at]
    return im


# The drinks and the jacket, as things in the hand (the review: every drink showed as a potion flask, the jacket as a leather tunic).
def _icon():
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0)); return im, ImageDraw.Draw(im)


GLASS_EDGE, GLASS_LIGHT = (200, 214, 222, 230), (244, 250, 252, 255)


def drink(kind):
    """A drink as it is handed over the bar, 16 by 16: a half of bitter in a dimpled mug; a lemonade in a tumbler with a straw; a gin and
    tonic in a highball with ice and a slice; a glass of red; the Wolf in a coupe, frothed on top; and a half glass emptied, the foam left
    in rings down it."""
    im, d = _icon()
    if kind in ('bitter', 'empty'):
        d.rectangle((3, 3, 12, 14), fill=(210, 224, 230, 90), outline=GLASS_EDGE); d.rectangle((12, 6, 14, 11), outline=GLASS_EDGE)
        if kind == 'bitter':
            d.rectangle((4, 6, 11, 13), fill=(176, 104, 36, 235)); d.rectangle((4, 4, 11, 5), fill='#efe6cc'); d.point((6, 4), fill='#ffffff')
            for x, y in ((6, 9), (9, 11), (7, 12)): d.point((x, y), fill=(220, 150, 70, 255))
        else:
            for y in (6, 9, 12): d.line((4, y, 11, y), fill=(236, 228, 206, 200))
            d.rectangle((4, 13, 11, 13), fill=(176, 104, 36, 200))
        for y in range(5, 14, 3):
            for x in range(5, 11, 3): d.point((x, y), fill=GLASS_LIGHT)
        d.line((3, 14, 12, 14), fill=(150, 164, 172, 255))
    elif kind == 'lemonade':
        d.polygon([(3, 5), (12, 5), (11, 14), (4, 14)], fill=(236, 240, 214, 200), outline=GLASS_EDGE); d.line((4, 6, 11, 6), fill='#ffffff')
        for x, y in ((6, 9), (9, 8), (7, 12), (10, 11)): d.point((x, y), fill='#ffffff')
        d.line((9, 1, 8, 10), fill='#d83a3a'); d.line((10, 1, 9, 10), fill='#f2e8e0'); d.line((4, 7, 4, 13), fill=GLASS_LIGHT)
    elif kind == 'gin':
        d.rectangle((4, 1, 11, 14), fill=(222, 236, 242, 130), outline=GLASS_EDGE)
        for x, y in ((5, 5), (8, 8), (5, 10)): d.rectangle((x, y, x + 2, y + 2), fill=(240, 248, 252, 230), outline=(180, 200, 210, 255))
        d.ellipse((7, 1, 13, 6), fill='#f0e070', outline='#c8b030'); d.point((10, 3), fill='#fff8c0')
        for x, y in ((9, 12), (6, 13), (10, 7)): d.point((x, y), fill='#ffffff')
        d.line((5, 2, 5, 13), fill=GLASS_LIGHT)
    elif kind == 'wine':
        d.polygon([(4, 1), (11, 1), (11, 5), (9, 8), (6, 8), (4, 5)], fill=(210, 224, 230, 90), outline=GLASS_EDGE)
        d.polygon([(4, 4), (11, 4), (11, 5), (9, 7), (6, 7), (4, 5)], fill=(110, 16, 34, 240)); d.line((5, 4, 10, 4), fill=(150, 40, 60, 255))
        d.line((7, 8, 8, 8), fill=GLASS_EDGE); d.rectangle((7, 9, 8, 13), fill=GLASS_EDGE); d.rectangle((4, 14, 11, 14), fill=GLASS_EDGE)
        d.point((5, 2), fill=GLASS_LIGHT)
    elif kind == 'wolf':
        d.polygon([(2, 3), (13, 3), (11, 7), (4, 7)], fill=(186, 186, 176, 235), outline=GLASS_EDGE); d.line((3, 3, 12, 3), fill='#f0ece2')
        d.line((4, 4, 11, 4), fill='#e0dcd0'); d.point((6, 5), fill='#9a9a90'); d.point((9, 6), fill='#9a9a90')
        d.rectangle((7, 8, 8, 13), fill=GLASS_EDGE); d.rectangle((4, 14, 11, 14), fill=GLASS_EDGE); d.point((3, 3), fill=GLASS_LIGHT)
    return im


JACKET = ('................', '...DWWWKKWWWD...', '..DWWLLSSLLWWD..', '.DWWWLLSSLLWWWD.', '.DWWWWLSSLWWWWD.', '.DWDWWWLLWWWDWD.',
          '.DWDWWWWDBWWDWD.', '.DWDWWWWDWWWDWD.', '.DWDWWWWDBWWDWD.', '.DWDDDWWDWDDDWD.', '.DWDWWWWDWWWDWD.', '.DWDWWWWDWWWDWD.',
          '.CCDWWWWDWWWDCC.', '...DWWWWDWWWD...', '...DDDDDDDDDD...', '................')


def jacket_icon():
    """Daniel's jacket as it is carried: a dark wool sport coat seen from the front, the lining at the collar, the notched lapels down
    to the buttons, the shirt in the opening, the pocket flaps, the sleeves hanging with their cuffs."""
    im, d = _icon(); r = rng('jacket_icon')
    ink = {'W': '#3a3c44', 'D': '#202226', 'L': '#4e5058', 'S': '#e8e4da', 'K': '#6a2a2a', 'B': '#0e0c0a', 'C': '#2a2c32'}
    for y, row in enumerate(JACKET):
        for x, ch in enumerate(row):
            if ch == '.': continue
            c = hexa(ink[ch])
            if ch == 'W' and r.random() < .25: c = shade(c, r.choice((-6, 6)))
            im.putpixel((x, y), c)
    return im


def jacket_layer():
    """The jacket worn (the armor layer, 64 by 32 in the game's layout): over the body, lapels and buttons on the front, a vent at the
    back, the collar's top; the sleeves on both arms, a cuff at each wrist. The head's part is left clear."""
    im = Image.new('RGBA', (64, 32), (0, 0, 0, 0)); d = ImageDraw.Draw(im); r = rng('jacket_layer')
    wool_c, dark, light = '#3a3c44', '#202226', '#52545c'
    def wool(box):
        d.rectangle(box, fill=wool_c)
        for _ in range((box[2] - box[0] + 1) * (box[3] - box[1] + 1) // 12): d.point((r.randint(box[0], box[2]), r.randint(box[1], box[3])), fill=r.choice((dark, light)))
    for box in ((20, 16, 27, 19), (28, 16, 35, 19), (16, 20, 19, 31), (20, 20, 27, 31), (28, 20, 31, 31), (32, 20, 39, 31)): wool(box)
    for box in ((44, 16, 47, 19), (48, 16, 51, 19), (40, 20, 43, 31), (44, 20, 47, 31), (48, 20, 51, 31), (52, 20, 55, 31)): wool(box)
    # The front: the lapels down to the buttons, the shirt in the opening, the pockets.
    d.polygon([(21, 20), (23, 20), (23, 25), (22, 23)], fill=light); d.polygon([(26, 20), (24, 20), (24, 25), (25, 23)], fill=light)
    d.rectangle((23, 20, 24, 24), fill='#e8e4da'); d.line((23, 20, 24, 20), fill='#6a2a2a')
    d.line((23, 25, 23, 31), fill=dark); d.point((24, 26), fill='#1a140e'); d.point((24, 28), fill='#1a140e')
    d.line((20, 28, 22, 28), fill=dark); d.line((25, 28, 27, 28), fill=dark); d.line((25, 22, 26, 22), fill=dark)
    # The back: a centre seam and the vent at the hem.
    d.line((35, 20, 35, 31), fill=dark); d.line((36, 28, 36, 31), fill=light)
    for x0 in (40, 44, 48, 52): d.line((x0, 30, x0 + 3, 30), fill=dark); d.line((x0, 31, x0 + 3, 31), fill='#1e2024')
    return im


def new_textures():
    """Everything drawn for the review of December 15, by its path under textures/."""
    out = {}
    for v in range(4):
        out['club_brick_%d' % v] = club_brick(v); out['tarmac_%d' % v] = tarmac(v); out['woods_dark_%d' % v] = woods_dark(v)
        out['stage_boards_%d' % v] = stage_boards(v); out['tinsel_%d' % v] = tinsel(v)
    for v in range(2): out['damp_course_%d' % v] = damp_course(v); out['coping_%d' % v] = coping(v); out['coping_top_%d' % v] = coping(v, True)
    for v in range(4): out['yard_brick_%d' % v] = yard_brick(v)
    for v in (4, 5): out['club_brick_%d' % v] = club_brick(v)
    for v in range(2): out['bin_side_%d' % v] = bin_side(v); out['bin_front_%d' % v] = bin_front(v); out['bin_lid_%d' % v] = bin_lid(v)
    sl, sr = club_sign()
    out.update({'brick_top': club_brick_top(), 'pipe': iron('pipe'), 'frosted_window': window_frosted(), 'extractor': extractor(), 'louvre': louvre(),
                'lintel': lintel(), 'club_sign_l': sl, 'club_sign_r': sr, 'board_edge': board_edge(), 'yard_coping': yard_coping(), 'yard_coping_top': yard_coping(True),
                'bulkhead': bulkhead(), 'bulk_glass': bulk_glass(), 'cast': cast(), 'binbag': binbag(), 'wheel': wheel(),
                'empties_side': empties(False), 'empties_top': empties(True), 'chainlink': chainlink(), 'chainlink_top': chainlink(True), 'fence_post': fence_post(),
                'sink_top': sink_top(), 'chrome': chrome(), 'wire_shelf': wire_shelf(), 'post_steel': post_steel(), 'stockpot': pots().image(),
                'plate_stack': plate_stack(), 'hood': hood(), 'hood_filter': hood_filter(), 'chopping_board': chopping_board(), 'knife': knife(), 'onion': onion(),
                'tickets': tickets(), 'heat_lamp': heat_lamp(), 'swing_door_lo': swing_door(0), 'swing_door_hi': swing_door(1),
                'fire_door_lo_in': fire_door(0, 1), 'fire_door_hi_in': fire_door(1, 1), 'fire_door_lo_out': fire_door(0, 0), 'fire_door_hi_out': fire_door(1, 0),
                'fire_sign_in': fire_sign(1), 'fire_sign_out': fire_sign(0), 'door_frame': door_frame(), 'mic': mic(), 'amp_front': amp_front(), 'amp_side': amp_side(),
                'drum_shell': shells().image(), 'drum_head': drum_head(), 'bass_head': bass_head(), 'cymbal': cymbal(), 'stool_top': stool_top(),
                'mirrorball': mirrorball(), 'chain': chain(), 'club_card': club_card()})
    for c in (2, 3):
        for pv in (1, 2, 3):
            face = paper_v(c == 3, pv); out['course_%d_p%d' % (c, pv)] = face; out['course_%d_p%d_split' % (c, pv)] = crack(face, 40 + c * 4 + pv)
    out = {T + k + '.png': v for k, v in out.items()}
    for k in DRINKS: out['item/good_night_out/club_drink_%s.png' % k] = drink(k)
    out['item/good_night_out/club_glass_empty.png'] = drink('empty'); out['item/good_night_out/daniels_jacket.png'] = jacket_icon()
    out['models/armor/daniels_jacket_layer_1.png'] = jacket_layer()
    return out


DRINKS = ('bitter', 'lemonade', 'gin', 'wine', 'wolf')
ITEMS = ['club_drink_%s' % k for k in DRINKS] + ['club_glass_empty', 'daniels_jacket']


def new_models(out, M):
    def put(name, textures_, elements): out[M + name + '.json'] = model(textures_, elements)
    def box(front, rest, up=None): return {'north': front, 'south': rest, 'east': rest, 'west': rest, 'up': up or rest, 'down': rest}
    # BRICK, the club's outside: the face is north, the wall itself the block.
    def brick(name, face, extra=(), up='top', side=None, **kw):
        put(name, tex(f=face, s=side or 'club_brick_%d' % (len(name) % 4), top='brick_top', **kw), [el((0, 0, 0), (16, 16, 16), box('f', 's', up))] + list(extra))
    for v in range(4): brick('brick_0_v%d' % v, 'club_brick_%d' % v)
    for v in (1, 2): brick('brick_0_v%d_plain' % v, 'club_brick_%d' % (3 + v))
    for v in range(2): brick('brick_0_v%d' % (4 + v), 'damp_course_%d' % v)
    for v in range(2):
        # The coping reaches half a pixel over its neighbors at either end, so its sides are a pixel longer than a picture; its edge is one row of the stone.
        cap = el((-.5, 16, -1.5), (16.5, 17, 16), {'north': 'ct', 'east': 'ct', 'west': 'ct', 'up': 'ct', 'down': 'ct'})
        for f in ('north', 'east', 'west'): cap['faces'][f]['uv'] = [0, 5, 16, 6]
        brick('brick_0_v%d' % (6 + v), 'coping_%d' % v, [cap], up='ct', side='coping_%d' % v, ct='coping_top_%d' % v)
    iron_box = dict(every(('p', 3, 0)), up=('p', 3, 6), down=('p', 3, 6))
    pipe = lambda y0, y1: cut((6.5, y0, -3), (9.5, y1, 0), every('p'))
    bracket = lambda y: cut((5.5, y, -3.5), (10.5, y + 1, 0), dict(every(('p', 3, 6)), up=('p', 3, 1), down=('p', 3, 1)))
    brick('brick_0_v8', 'club_brick_1', [pipe(0, 16), bracket(10)], p='pipe')
    brick('brick_0_v9', 'club_brick_3', [pipe(0, 10), cut((4.5, 10, -5), (11.5, 15, 0), iron_box),
        cut((4, 14.5, -5.5), (12, 15.5, -4.5), every(('p', 3, 5))), bracket(4)], p='pipe')
    brick('brick_0_v10', 'damp_course_1', [pipe(3, 16), cut((6.5, 0, -6), (9.5, 3, -2), every('p'), {'origin': [8, 3, -3], 'axis': 'x', 'angle': 22.5}), bracket(12)], p='pipe')
    brick('brick_0_v11', 'frosted_window', [cut((1, 2, -1), (15, 3, 0), {'north': ('sill', 1, 5), 'up': ('sill', 1, 8), 'down': ('sill', 1, 7), 'east': ('sill', 1, 5), 'west': ('sill', 1, 5)})], sill='coping_top_0')
    brick('brick_0_v12', 'extractor', [cut((2.5, 2.5, -1.5), (13.5, 13.5, 0), {'north': 'l', 'east': ('l', 11, 0), 'west': ('l', 11, 0), 'up': 'l', 'down': 'l'})], l='louvre')
    for v, half in ((13, 'club_sign_l'), (14, 'club_sign_r')):
        face = {'texture': '#sg', 'uv': [0, 2, 16, 14]}
        brick('brick_0_v%d' % v, 'club_brick_%d' % (v - 13), [{'from': [0, 2, -1], 'to': [16, 14, 0], 'faces': {'north': face, 'up': {'texture': '#be', 'uv': [0, 0, 16, 1]},
              'down': {'texture': '#be', 'uv': [0, 0, 16, 1]}, 'east': {'texture': '#be', 'uv': [0, 0, 1, 12]}, 'west': {'texture': '#be', 'uv': [0, 0, 1, 12]}}}], sg=half, be='board_edge')
    brick('brick_0_v15', 'lintel')
    # OUTWALL: the kitchen's outer wall, tiled on its own side (north, by course) and the club's brick outside (south).
    for v in range(16):
        put('outwall_0_v%d' % v, tex(t='ktile_%d' % (v % 4), b='club_brick_%d' % (v // 4), top='brick_top'),
            [el((0, 0, 0), (16, 16, 16), {'north': 't', 'south': 'b', 'east': 'b', 'west': 'b', 'up': 'top', 'down': 'top'})])
    # YARD: the back lot.
    for v in range(4): put('yard_0_v%d' % v, tex(t='tarmac_%d' % v), [el((0, 0, 0), (16, 16, 16), every('t'))])
    for n, v in (('4', 0), ('5', 1), ('6', 2), ('5_plain', 3)): put('yard_0_v' + n, tex(b='yard_brick_%d' % v, top='yard_coping_top'), [el((0, 0, 0), (16, 16, 16), box('b', 'b', 'top'))])
    put('yard_0_v7', tex(b='yard_coping', s='yard_brick_0', top='yard_coping_top'), [el((0, 0, 0), (16, 16, 16), {'north': 'b', 'south': 'b', 'east': 'b', 'west': 'b', 'up': 'top', 'down': 's'})])
    put('yard_0_v8', tex(c='cast', d='bulkhead', g='bulk_glass'), [elx((3, 3, 14), (13, 13, 16), every('c')), cut((4.5, 4.5, 10.5), (11.5, 11.5, 14), box('d', 'g')),
        elx((4, 7.5, 10), (12, 8.5, 10.5), every('c')), elx((7.5, 4, 10), (8.5, 12, 10.5), every('c')), elx((7.5, 13, 14.5), (8.5, 16, 15.5), every('c'))])
    for v in range(2):
        edge = ('l', 0, 13); shut = dict(every(edge), up='l', down='l')
        body = [cut((2, 1, 2), (14, 15, 13), {'north': 'f', 'south': 's', 'east': 's', 'west': 's', 'up': 'bag', 'down': 's'}),
                cut((3, 0, 11.5), (5, 2, 13.5), every('w')), cut((11, 0, 11.5), (13, 2, 13.5), every('w')), cut((3, 13, 13), (13, 14, 14.5), every(edge))]
        lid = [cut((1.5, 15, 1.5), (14.5, 16, 14), shut)] if v == 0 else [
            cut((1.5, 15, 1.5), (14.5, 16, 14), shut, {'origin': [8, 15, 14], 'axis': 'x', 'angle': 22.5}), cut((3, 13, 3), (13, 17, 12), every(('bag', 1, 1)))]
        put('yard_0_v%d' % (9 + v), tex(f='bin_front_%d' % v, s='bin_side_%d' % v, l='bin_lid_%d' % v, w='wheel', bag='binbag'), body + lid)
    put('yard_0_v11', tex(s='empties_side', t='empties_top'), [cut((1, 0, 1), (15, 7, 15), box('s', 's', 't')),
        cut((1.5, 7, 1.5), (14.5, 14, 14.5), box('s', 's', 't'), {'origin': [8, 8, 8], 'axis': 'y', 'angle': 22.5})])
    for v in range(4): put('yard_0_v%d' % (12 + v), tex(t='woods_dark_%d' % v), [el((0, 0, 0), (16, 16, 16), every('t'))])
    # FENCE: concrete posts and chain-link, two cells high, standing (0, 1), leaning (2, 3), flattened (4), a post alone (5, 6).
    post = lambda h: elx((0, 0, 6.5), (2.5, h, 9.5), every('p'))
    mesh = lambda t, y1: el((0, 0, 7.9), (16, y1, 8.1), {'north': t, 'south': t})
    lean = {'origin': [8, 0, 8], 'axis': 'x', 'angle': -22.5}; lean_hi = {'origin': [8, -16, 8], 'axis': 'x', 'angle': -22.5}
    put('fence_0_v0', tex(p='fence_post', m='chainlink'), [post(16), mesh('m', 16)])
    put('fence_0_v1', tex(p='fence_post', m='chainlink_top'), [post(14), elx((0, 14, 6.5), (2.5, 15, 8), every('p')), mesh('m', 16)])
    put('fence_0_v2', tex(p='fence_post', m='chainlink'), [post(16), cut((2.5, 0, 7.9), (16, 16, 8.1), {'north': 'm', 'south': ('m', 2, 0)}, lean)])
    put('fence_0_v3', tex(p='fence_post', m='chainlink_top'), [post(14), cut((2.5, 0, 7.9), (16, 16, 8.1), {'north': 'm', 'south': ('m', 2, 0)}, lean_hi)])
    put('fence_0_v4', tex(p='fence_post', m='chainlink', t='chainlink_top'), [el((0, .2, 0), (16, .4, 16), {'up': 'm', 'down': 'm'}),
        elx((0, .5, 1), (16, .7, 15), {'up': 't', 'down': 't'}, ry((8, 0, 8), 22.5)), elx((1, 0, 2), (3.5, 2.5, 15), every('p'), ry((2, 0, 8), -22.5))])
    put('fence_0_v5', tex(p='fence_post'), [post(16)])
    put('fence_0_v6', tex(p='fence_post'), [post(14), elx((0, 14, 6.5), (2.5, 15, 8), every('p'))])
    # KITCHEN: the sink (0), the shelving two high (1, 2), the hood over the range (3), the prep table (4), the pass (5), the hood's duct going up (6).
    put('kitchen_0_v0', tex(f='cabinet', t='sink_top', c='chrome'), [el((0, 0, 0), (16, 16, 16), box('f', 'f', 't')),
        rod((2.5, 16, 13), (3.5, 19, 14), 'c'), rod((2.5, 18, 10.5), (3.5, 19, 13), 'c'), rod((7.5, 16, 13), (8.5, 19, 14), 'c'),
        rod((7.5, 18, 10.5), (8.5, 19, 13), 'c')])
    upright = lambda x, y0, y1, z: cut((x, y0, z), (x + 1, y1, z + 1), dict(north=('p', 1, 0), south=('p', 1, 0), east=('p', 2, 0), west=('p', 2, 0), up='p', down=('p', 2, 0)))
    posts = [upright(x, 0, 16, z) for x, z in ((0, 3), (15, 3), (0, 15), (15, 15))]
    shelf = lambda y: cut((0, y, 3), (16, y + .5, 16), {'up': 'w', 'down': 'w'})
    put('kitchen_0_v1', tex(p='post_steel', w='wire_shelf', s='stockpot'), posts + [shelf(1), shelf(8), shelf(15),
        pot((1.5, 1.5, 5), (8.5, 8, 14)), pot((9.5, 1.5, 6), (14.5, 6, 13)), pot((2, 8.5, 6), (7, 12, 13)), pot((9, 8.5, 5), (14, 14, 14))])
    put('kitchen_0_v2', tex(p='post_steel', w='wire_shelf', pl='plate_stack', s='stockpot'), posts + [shelf(6), shelf(13),
        cut((1.5, 6.5, 5), (6.5, 11, 13), dict(every('pl'), up=('pl', 0, 5), down=('pl', 0, 5))), cut((7, 6.5, 5), (11, 9.5, 13), dict(every('pl'), up=('pl', 5, 5), down=('pl', 5, 5))),
        pot((11.5, 6.5, 6), (14.5, 12, 13)), cut((2, 13.5, 6), (9, 15.5, 13), dict(every('pl'), up=('pl', 9, 5), down=('pl', 9, 5)))])
    put('kitchen_0_v3', tex(h='hood', f='hood_filter', t='steel_top'), [cut((0, 0, 0), (16, 6, 16), {'north': 'h', 'south': 'h', 'east': 'h', 'west': 'h', 'up': 't', 'down': 'f'}),
        cut((3, 6, 4), (13, 16, 16), {'north': ('h', 0, 6), 'south': ('h', 2, 6), 'east': ('h', 0, 6), 'west': ('h', 0, 6), 'up': ('t', 0, 1), 'down': ('t', 0, 1)})])
    # 0.4.846: a second hood had stood on the first, like the upper floor of a house.
    put('kitchen_0_v6', tex(h='hood', t='steel_top'), [cut((3, y, 4), (13, y + 8, 16), {'north': ('h', 0, 7), 'south': ('h', 2, 7), 'east': ('h', 0, 7), 'west': ('h', 0, 7), 'up': ('t', 0, 1), 'down': ('t', 0, 1)}) for y in (0, 8)])
    put('kitchen_0_v4', tex(t='steel_top', p='post_steel', w='wire_shelf', b='chopping_board', k='knife', o='onion'), [
        cut((0, 13, 1), (16, 14, 15), dict(every('t'), up=('t', 0, 1), down=('t', 0, 1))), shelf(3), *[upright(x, 0, 13, z) for x, z in ((0, 1), (15, 1), (0, 14), (15, 14))],
        cut((3, 14, 4), (11, 15, 10), dict(every(('b', 0, 6)), up='b', down='b')), cut((6, 15, 7), (13, 15.3, 8), dict(every('k'), east=('k', 6, 0), west='k'), ry((8, 15, 7), -22.5)),
        cut((11.5, 14, 10), (14, 15.5, 12.5), dict(every('o'), up=('o', 0, 2), down=('o', 0, 2)))])
    put('kitchen_0_v5', tex(t='steel_top', k='tickets', h='heat_lamp'), [cut((0, 6, 10), (16, 7, 16), every('t')),
        cut((0, 12, 12), (16, 13.5, 16), dict(every('h'), up=('h', 0, 6), down=('h', 0, 2))), cut((0, 2, 15.6), (16, 12, 15.8), {'north': 'k', 'south': 'k'}), cut((0, 11.5, 15), (16, 12, 15.6), every('t'))])
    # DOOR: whole (stage 0), open (1), broken (2). The swing door is 0 and 1 (its foot and its head), the fire door 2 and 3.
    for v in range(4):
        fire, hi = v >= 2, v % 2
        inside = ('fire_door_%s_in' if fire else 'swing_door_%s') % ('hi' if hi else 'lo'); outside = ('fire_door_%s_out' % ('hi' if hi else 'lo')) if fire else inside
        t = tex(i=inside, o=outside, fr='door_frame', c='chrome', si='fire_sign_in', so='fire_sign_out')
        frame = [elx((0, 0, 6), (1, 16, 10), every('fr')), elx((15, 0, 6), (16, 16, 10), every('fr'))] + ([elx((0, 14, 6), (16, 16, 10), every('fr'))] if hi else [])
        top = 14 if hi else 16
        face = lambda name: (name, 1, 16 - top)
        leaf = cut((1, 0, 7), (15, top, 9), {'north': face('i'), 'south': face('o'), 'east': 'fr', 'west': 'fr', 'up': 'fr', 'down': 'fr'})
        bits = []
        if fire and hi: bits = [{'from': [3, 4, 6.9], 'to': [13, 11, 7], 'faces': {'north': {'texture': '#si', 'uv': [2, 4, 14, 12]}}},
                                {'from': [3, 4, 9], 'to': [13, 11, 9.1], 'faces': {'south': {'texture': '#so', 'uv': [2, 4, 14, 12]}}}]
        if fire and not hi: bits = [elx((2.5, 13, 5.5), (13.5, 14.5, 6.5), every('c')), elx((2.5, 12.5, 6.5), (3.5, 15, 7), every('c')), elx((12.5, 12.5, 6.5), (13.5, 15, 7), every('c'))]
        put('door_0_v%d' % v, t, frame + [leaf] + bits)
        # Open: the leaf swung back square to the wall on its hinge side, out of the way.
        put('door_1_v%d' % v, t, frame + [cut((1, 0, -5), (3, top, 9), {'east': face('i'), 'west': face('o'), 'north': 'fr', 'south': 'fr', 'up': 'fr', 'down': 'fr'})])
        wreck = [el((0, 0, 0), (16, .5, 16), {'up': 'bits', 'down': 'bits'}), elx((2, 0, 1 + v), (14, 1.5, 13), {'up': 'i', 'down': 'o', 'north': 'fr', 'south': 'fr', 'east': 'fr', 'west': 'fr'},
                 ry((8, 0, 8), ANGLES[v]))] if not hi else [elx((0, 14, 6), (16, 16, 10), every('fr')), elx((0, 6, 6), (1, 16, 10), every('fr'))]
        put('door_2_v%d' % v, tex(i=inside, o=outside, fr='door_frame', bits='splinters_%d' % v), wreck)
    # BAND: the stage's things. The tinsel backdrop (0 to 3), the mic stand (4), the amp (5), the drum kit's two cells (6, 7).
    for v in range(4): put('band_0_v%d' % v, tex(t='tinsel_%d' % v, r='chrome'), [el((0, 0, 13), (16, 16, 15), {'north': 't', 'south': 't'}),
        *([elx((0, 15, 12.5), (16, 16, 15.5), every('r'))] if v % 2 == 0 else [])])
    put('band_0_v4', tex(c='chrome', m='mic', k='stool_top'), [cut((5, 0, 5), (11, 1, 11), dict(every(('k', 0, 6)), up='k', down='k')), rod((7.5, 1, 7.5), (8.5, 13, 8.5), 'c'),
        rod((7.5, 12, 2), (8.5, 13, 9), 'c', {'origin': [8, 12.5, 8], 'axis': 'x', 'angle': -22.5}), cut((7, 12.5, 0.5), (9, 14.5, 3), {'north': 'm', 'south': 'm', 'east': ('m', 2, 0), 'west': ('m', 2, 0), 'up': ('m', 0, 2), 'down': ('m', 0, 2)}, {'origin': [8, 12.5, 8], 'axis': 'x', 'angle': -22.5})])
    put('band_0_v5', tex(f='amp_front', s='amp_side', h='cast'), [cut((2, 0, 5), (14, 12, 13), box('f', 's', ('s', 0, 4))), elx((5, 12, 8.5), (11, 12.8, 9.5), every('h'))])
    # The bass drum is ten pixels across and stands in both cells, half in each; its back head's half is drawn once and turned over for the other.
    def bass(x0, x1, u):
        e = laid(shells(), 'sh', (x0, 0, 4), (x1, 10, 12), 'bass', up='over', down='over')
        e['faces']['north'] = {'texture': '#bh', 'uv': [u, 0, u + 5, 10]}; e['faces']['south'] = {'texture': '#bh', 'uv': [15, 0, 10, 10] if u else [10, 0, 15, 10]}
        return e
    def cym(x, z, y, w):
        u, n = (0, 9) if w > 4 else (9, 7)
        return cut((x - w, y, z - w), (x + w, y + .5, z + w), dict(every(('cy', u, 9)), up=('cy', u, 0), down=('cy', u, 0)))
    def drum(a, b, kind, u):
        e = laid(shells(), 'sh', a, b, kind, up=None, down=None)
        e['faces'].update(cut(a, b, {'up': ('dh', u, 0), 'down': ('dh', u, 0)})['faces']); return e
    stand = lambda x, z, h: rod((x - .5, 0, z - .5), (x + .5, h, z + .5), 'c')
    kit = tex(bh='bass_head', sh='drum_shell', dh='drum_head', cy='cymbal', c='chrome', st='stool_top')
    # As seen from the front (north), the left cell (6) is the east one in the model's own frame, so the bass drum's two halves meet at x 0
    # of the left cell and x 16 of the right.
    put('band_0_v6', kit, [bass(0, 5, 0), drum((0, 10, 5), (4, 14, 10), 'tom', 0), drum((8, 0, 8), (14, 8, 14), 'floor', 4), stand(4, 4, 13), cym(4, 4, 13, 4.5)])
    put('band_0_v7', kit, [bass(11, 16, 5), drum((12, 10, 5), (16, 14, 10), 'tom', 0), stand(5, 10, 9), drum((2, 9, 7.5), (8, 12, 13.5), 'snare', 4), stand(13, 14, 11),
        cym(13, 14, 11, 3.5), cym(13, 14, 11.8, 3.5), cut((9, 0, 15), (14, 7, 20), dict(every(('st', 11, 0)), up=('st', 6, 0), down=('st', 6, 0)))])
    # The stage's top in boards, four ways (STAGE_EDGE by VAR).
    for v in range(4):
        put('stage_edge_0_v%d' % v, tex(t='trim', k='skirt', top='stage_boards_%d' % v), [el((0, 0, 0), (16, 16, 16), {'north': 'k', 'south': 't', 'east': 't', 'west': 't', 'up': 'top', 'down': 't'})])
    # The mirror ball (CEILING 3), on its chain under the tin.
    put('ceiling_0_v3', tex(t='tin', c='chain', m='mirrorball'), [el((0, 0, 0), (16, 16, 16), every('t')), cut((7.5, -6, 7.9), (8.5, 0, 8.1), {'north': 'c', 'south': 'c'}),
        cut((7.9, -6, 7.5), (8.1, 0, 8.5), {'east': ('c', 1, 0), 'west': ('c', 1, 0)}),
        cut((5, -12, 5), (11, -6, 11), {'north': 'm', 'south': ('m', 6, 0), 'east': ('m', 6, 0), 'west': 'm', 'up': ('m', 0, 6), 'down': ('m', 0, 6)})])
    # The club's own card (CARD 1).
    # The paper's variants on the long walls (PANEL, WALL and PARTITION, VAR = course + 4 x variant, for the paper's two courses).
    side = {'north': 'face', 'south': 'back', 'east': 'face', 'west': 'face', 'up': 'back', 'down': 'back'}
    for c in (2, 3):
        for pv in (1, 2, 3):
            n = 'course_%d_p%d' % (c, pv)
            put('panel_0_v%d_p%d' % (c, pv), tex(face=n, back='plaster'), [el((0, 0, 0), (16, 16, 16), side)])
            put('panel_1_v%d_p%d' % (c, pv), tex(face=n + '_split', back='plaster'), [el((0, 0, 0), (16, 16, 16), side)])
            put('wall_0_v%d_p%d' % (c, pv), tex(face=n, back='plaster', stud='stud'), [el((0, 0, 0), (16, 16, 16), {'north': 'face', 'south': 'back', 'east': 'stud', 'west': 'stud', 'up': 'stud', 'down': 'stud'})])
            put('partition_0_v%d_p%d' % (c, pv), tex(tile='ktile_%d' % c, face=n, back='plaster'),
                [el((0, 0, 0), (16, 16, 16), {'north': 'tile', 'south': 'face', 'east': 'face', 'west': 'face', 'up': 'back', 'down': 'back'})])


def item_models():
    return {'models/item/%s.json' % n: {'parent': 'minecraft:item/generated', 'textures': {'layer0': NS + 'item/good_night_out/' + n}} for n in ITEMS}


PAPERED = {('panel', 0), ('panel', 1), ('wall', 0), ('partition', 0)}


BY_VAR = {('crate', 0): None, ('speaker', 0): lambda v: min(v, 1), ('table', 0): None, ('table', 2): None, ('chair', 3): None, ('speaker', 1): None, ('panel', 0): None, ('panel', 1): None,
          ('partition', 0): None, ('partition', 1): None, ('crate', 1): None, ('wall', 0): None, ('wall', 1): None, ('stage_edge', 1): None, ('bar', 1): None,
          ('screen', 0): lambda v: min(v, 1), ('screen', 1): None, ('floor', 0): None, ('ceiling', 0): lambda v: min(v, 3),
          ('shelf', 0): None, ('menu', 0): None, ('stage_edge', 0): None, ('card', 0): lambda v: min(v, 1), ('door', 0): None, ('door', 1): None, ('door', 2): None}


def mname(kind, stage, var):
    st = min(stage, STAGES[kind] - 1); name = f'{kind}_{st}'
    if kind in FULL_VAR: return name + '_v%d' % min(var, FULL_VAR[kind] - 1)
    if (kind, st) in PAPERED and var % 4 >= 2 and var // 4: return name + '_v%d_p%d' % (var % 4, var // 4)
    if (kind, st) in BY_VAR:
        pick = BY_VAR[(kind, st)]; name += '_v%d' % (pick(var % 4) if pick else min(var, SHELF_BARE) if kind == 'shelf' else var % 4)
    return name


def textures():
    out = {'panel': panel_whole(), 'panel_splintered': panel_splintered(), 'speaker': speaker(False), 'speaker_broken': speaker(True),
           'speaker_side': tolex_torn(), 'formica': formica(), 'leg': steel(),
           'seat': vinyl('#6a2a24', '#541e1a'), 'crate': crate(), 'plaster': plaster(), 'stud': grain('#b08a5a', '#8e6a40', '#c49c6a', 'stud'),
           'rubble': rubble(), 'splinters': splinters(), 'trim': trim(), 'bar_front': vinyl('#5a1e1e', '#3e1212'), 'bar_top': grain('#3a2414', '#2a180a', '#4a3020', 'bartop', False),
           'coat': jacket().image(), 'lining': lining(), 'pan': pan(), 'hook': steel(), 'coat_blue': plain('#2a3448', '#1e2636'),
           'coat_camel': plain('#a07a4a', '#86623a'), 'glass': glass(),
           'poster': poster(), 'card': card()}
    out.update(restaurant_textures())
    out = {T + k + '.png': v for k, v in out.items()}
    out.update(new_textures())
    out['entity/literary_goodnight_dead_ruth.png'] = dead_ruth(); out['entity/literary_goodnight_dead_barman.png'] = dead_barman()
    return out


def el(a, b, faces, rot=None):
    e = {'from': list(a), 'to': list(b), 'faces': {f: {'texture': '#' + t, 'uv': [0, 0, 16, 16]} for f, t in faces.items()}}
    if rot: e['rotation'] = rot
    return e


SIDES = ('north', 'south', 'east', 'west')
ALL = SIDES + ('up', 'down')


def tex(**kw):
    t = {k: (v if ':' in v else NS + T + v) for k, v in kw.items()}
    t.setdefault('particle', next(iter(t.values())))
    return t


def model(textures_, elements):
    return {'parent': 'minecraft:block/block', 'render_type': 'minecraft:translucent', 'textures': textures_, 'elements': elements}


def every(t):
    return {s: t for s in ALL}


def flat(t):
    """Something lying on the floor, seen from above."""
    return el((0, 0, 0), (16, .5, 16), {'up': t, 'down': t})


def models():
    out = {}; M = 'models/block/good_night_out/'
    legs = [el((x, 0, z), (x + 1, 11, z + 1), every('leg')) for x, z in ((1, 2), (14, 2), (1, 13), (14, 13))]
    out[M + 'table_0.json'] = model(tex(top='formica', leg='leg'), [el((0, 11, 1), (16, 12, 15), every('top'))] + legs)
    # Turned over on its long edge, the top standing as cover facing north, its legs sticking out behind.
    out[M + 'table_1.json'] = model(tex(top='formica', leg='leg'), [el((0, 0, 3), (16, 14, 4), every('top')),
        el((1, 1, 4), (2, 2, 15), every('leg')), el((14, 1, 4), (15, 2, 15), every('leg')), el((1, 12, 4), (2, 13, 15), every('leg')), el((14, 12, 4), (15, 13, 15), every('leg'))])
    out[M + 'table_2.json'] = model(tex(top='formica', leg='leg', bits='splinters'), [flat('bits'),
        el((1, 0, 2), (9, 1, 9), every('top'), {'origin': [5, 0, 5], 'axis': 'y', 'angle': 22.5}), el((8, 0, 8), (15, 1.5, 14), every('top')),
        el((3, 0, 11), (13, 1, 12), every('leg'), {'origin': [8, 0, 11], 'axis': 'y', 'angle': -22.5})])
    chair = [el((3, 6, 3), (13, 7, 13), every('seat')), el((3, 7, 12), (13, 16, 13), every('seat'))] + \
            [el((x, 0, z), (x + 1, 6, z + 1), every('leg')) for x, z in ((3, 3), (12, 3), (3, 12), (12, 12))]
    out[M + 'chair_0.json'] = model(tex(seat='seat', leg='leg'), chair)
    out[M + 'chair_1.json'] = model(tex(seat='seat', leg='leg', coat='coat', lining='lining'), chair + [
        *jacket_over_chair()])
    out[M + 'chair_2.json'] = model(tex(seat='seat', leg='leg'), [el((3, 0, 3), (13, 1, 13), every('seat')), el((3, 0, 13), (13, 10, 14), every('seat'), {'origin': [8, 0, 13], 'axis': 'x', 'angle': -45}),
        el((3, 1, 3), (4, 2, 9), every('leg')), el((12, 1, 3), (13, 2, 9), every('leg'))])
    out[M + 'chair_3.json'] = model(tex(seat='seat', leg='leg', bits='splinters'), [flat('bits'), el((4, 0, 5), (12, .8, 12), every('seat'), {'origin': [8, 0, 8], 'axis': 'y', 'angle': 45}),
        el((2, 0, 11), (10, .8, 12), every('leg'))])
    # A PA cabinet two cells high: the woofer's cell under the horn's.
    for v, f in ((0, 'speaker_lo'), (1, 'speaker_hi')):
        out[M + 'speaker_0_v%d.json' % v] = model(tex(face=f, side='tolex'), [elx((1, 0, 2), (15, 16, 15), {'north': 'face', 'south': 'side', 'east': 'side', 'west': 'side', 'up': 'side', 'down': 'side'})])
    out[M + 'speaker_1.json'] = model(tex(face='speaker_broken', side='speaker_side'), [el((1, 0, 2), (15, 16, 15), {'north': 'face', 'south': 'side', 'east': 'side', 'west': 'side', 'up': 'side', 'down': 'side'})])
    out[M + 'panel_0.json'] = model(tex(face='panel', back='plaster'), [el((0, 0, 0), (16, 16, 16), {'north': 'face', 'south': 'back', 'east': 'back', 'west': 'back', 'up': 'back', 'down': 'back'})])
    out[M + 'panel_1.json'] = model(tex(face='panel_splintered', back='plaster'), [el((0, 0, 0), (16, 16, 16), {'north': 'face', 'south': 'back', 'east': 'back', 'west': 'back', 'up': 'back', 'down': 'back'})])
    out[M + 'partition_0.json'] = model(tex(face='panel', edge='trim'), [el((0, 0, 7), (16, 16, 9), {'north': 'face', 'south': 'face', 'east': 'edge', 'west': 'edge', 'up': 'edge', 'down': 'edge'})])
    out[M + 'partition_1.json'] = model(tex(face='panel_splintered', bits='splinters', edge='trim'), [flat('bits'),
        el((1, 0, 6), (11, 1.5, 12), {'up': 'face', 'down': 'face', 'north': 'edge', 'south': 'edge', 'east': 'edge', 'west': 'edge'}, {'origin': [8, 0, 8], 'axis': 'y', 'angle': -22.5})])
    # A stack of two produce crates, by what came in them: potatoes, onions, greens, a crate of ale.
    for v in range(4):
        box = {'north': 's', 'south': 's', 'east': 's', 'west': 's', 'up': 't', 'down': 's'}
        out[M + 'crate_0_v%d.json' % v] = model(tex(s='crate_side_%d' % v, t='crate_top_%d' % v), [cut((1, 0, 1), (15, 7.5, 15), box),
            cut((1.5, 7.5, 1.2), (14.5, 15, 14.2), box, {'origin': [8, 8, 8], 'axis': 'y', 'angle': (0, 22.5, -22.5, 0)[v] if v in (1, 2) else 0})])
    out[M + 'crate_1.json'] = model(tex(c='crate', bits='splinters'), [flat('bits'), el((2, 0, 3), (12, 2, 13), every('c'), {'origin': [8, 0, 8], 'axis': 'y', 'angle': 22.5})])
    out[M + 'wall_0.json'] = model(tex(face='panel', back='plaster', stud='stud'), [el((0, 0, 0), (16, 16, 16), {'north': 'face', 'south': 'back', 'east': 'stud', 'west': 'stud', 'up': 'stud', 'down': 'stud'})])
    out[M + 'wall_1.json'] = model(tex(r='rubble', p='plaster', s='stud'), [flat('r'), el((2, 0, 4), (7, 2, 8), every('p'), {'origin': [4, 0, 6], 'axis': 'y', 'angle': 22.5}),
        el((9, 0, 9), (15, 1, 10), every('s'))])
    out[M + 'stage_edge_1.json'] = model(tex(t='trim', bits='splinters', s='stud'), [flat('bits'), el((0, 0, 9), (16, 9, 16), every('s')),
        el((2, 0, 2), (14, 1.5, 6), every('t'), {'origin': [8, 0, 4], 'axis': 'y', 'angle': 22.5})])
    out[M + 'bar_0.json'] = model(tex(front='bar_front', top='bar_top'), [el((0, 0, 1), (16, 15, 16), {'north': 'front', 'south': 'top', 'east': 'front', 'west': 'front', 'up': 'top', 'down': 'top'}),
        el((0, 15, 0), (16, 16, 16), every('top'))])
    out[M + 'coat_0.json'] = model(tex(coat='coat', lining='lining'), [laid(jacket(), 'coat', (2, 0, 3), (14, 1.2, 13), 'hem', up='spread', down='spread', south=('hem', 0, 0)),
        laid(jacket(), 'coat', (0, 0, 9), (5, 1, 12), ('hem', 0, 1), {'origin': [3, 0, 10], 'axis': 'y', 'angle': -22.5}, up='sleeve', down='sleeve'),
        laid(jacket(), 'coat', (11, 0, 4), (16, 1, 7), ('hem', 0, 1), up='!sleeve', down='sleeve')])
    # The counter under the pans: a cupboard front and a steel top; on it a copper pot with its handle, a saucepan, and a frying pan on
    # the pot. Knocked down, the copper pot is gone off the counter and the saucepan lies on its side.
    # The counter as high as the counter beside it (counter_0), the pans on its top (the review of December 15: the worktop stepped down).
    unit = el((0, 0, 0), (16, 16, 16), {'north': 'f', 'south': 'f', 'east': 'f', 'west': 'f', 'up': 'top', 'down': 'f'})
    grip = lambda a, b: cut(a, b, every(('sp', 5, 0)) if b[0] - a[0] > 1 else every(('sp', 5, 2)))
    skillet = lambda y: [cut((2.5, y, 3.5), (7.5, y + .6, 8.5), dict(every(('pan', 6, 0)), up=('pan', 6, 4), down=('pan', 6, 4))), cut((4.5, y, 8.5), (5.5, y + .5, 12.5), every(('pan', 12, 4)))]
    out[M + 'pans_0.json'] = model(tex(f='cabinet', top='steel_top', cu='copper', sp='saucepan', pan='pan'), [unit,
        cut((2, 16, 3), (8, 20, 9), dict(every('cu'), up=('cu', 0, 4), down=('cu', 0, 4))), grip((8, 19, 5.5), (11, 19.6, 6.5)),
        cut((9.5, 16, 7), (14, 19.5, 11.5), dict(every('sp'), up=('sp', 0, 5), down=('sp', 0, 5))), grip((11.2, 19, 11.5), (12.2, 19.6, 15)), *skillet(20)])
    out[M + 'pans_1.json'] = model(tex(f='cabinet', top='steel_top', sp='saucepan', pan='pan'), [unit,
        cut((8, 16, 7), (13, 20.5, 11.5), dict(every('sp'), up=('sp', 0, 5), down=('sp', 0, 5)), {'origin': [10, 16, 9], 'axis': 'z', 'angle': -45}), skillet(16)[0]])
    out[M + 'hooks_0.json'] = model(tex(hook='brass', blue='coat_navy', camel='coat_mac'), [rod((0, 13, 15), (16, 14, 16), 'hook'),
        *[cut(a, b, dict(north=c, south=c, east=(c, 5, 0), west=(c, 5, 0), up=(c, 8, 0), down=(c, 8, 0))) for a, b, c in (((2, 2, 13), (7, 13, 15.5), 'blue'), ((9, 3, 13), (14, 13, 15.5), 'camel'))]])
    out[M + 'hooks_1.json'] = model(tex(hook='brass'), [rod((0, 13, 15), (16, 14, 16), 'hook'), rod((4, 11, 13), (5, 13, 15), 'hook'), rod((11, 11, 13), (12, 13, 15), 'hook')])
    out[M + 'glasses_0.json'] = model(tex(g='glass'), [cut(a, b, dict(every(('g', u, 0)), up=('g', u, 6), down=('g', u, 6)))
        for a, b, u in (((3, 0, 3), (6, 5, 6), 0), ((9, 0, 8), (12, 6, 11), 3), ((5, 0, 10), (8, 4, 13), 6))])
    # The club's paper, flat on the wall behind it (the wall is to the south of a fitting that faces north): a sheet a third of a
    # pixel thick, printed on its face, its edges the paper's own.
    def sheet(name, x0, y0, x1, y1):
        u0, v0, u1, v1 = x0, 16 - y1, x1, 16 - y0
        face = {'texture': '#p', 'uv': [u0, v0, u1, v1]}
        edge = {'texture': '#p', 'uv': [u0, v0, u0 + .3, v1]}
        return model(tex(p=name), [{'from': [x0, y0, 15.6], 'to': [x1, y1, 16], 'faces': {'north': face, 'south': face, 'east': edge, 'west': edge,
            'up': {'texture': '#p', 'uv': [u0, v0, u1, v0 + .3]}, 'down': {'texture': '#p', 'uv': [u0, v1 - .3, u1, v1]}}}])
    out[M + 'poster_0.json'] = sheet('poster', 2, 0, 14, 16)
    out[M + 'card_0_v0.json'] = sheet('card', 2, 1, 14, 15); out[M + 'card_0_v1.json'] = sheet('club_card', 2, 1, 14, 15)
    out[M + 'menu_0_v0.json'] = sheet('menu_0', 1.5, 1.5, 14.5, 14.5)
    for v in (1, 2, 3): out[M + 'menu_0_v%d.json' % v] = sheet('menu_%d' % v, 2, 3, 14, 13)
    # The dining room's things, and the broken ones each their own way (restaurant_models); what they replace goes.
    restaurant_models(out, M); new_models(out, M)
    for old in ('table_0', 'table_2', 'chair_3', 'speaker_1', 'panel_0', 'panel_1', 'partition_0', 'partition_1', 'crate_1', 'wall_0', 'wall_1', 'stage_edge_1'):
        out.pop(M + old + '.json', None)
    return out


FACING_Y = {'north': 0, 'east': 90, 'south': 180, 'west': 270}


# 0.4.846: what had stood in every square of a look the site picks for a quarter of them. The state keeps its name; it is the plain look now, that often and
# turned those ways, and the marked one once.
NOW_AND_THEN = {'stage_edge_0_v2': (('stage_edge_0_v0', 'stage_edge_0_v1'), 7, (0,)), 'yard_0_v1': (('yard_0_v0',), 3, (0, 90, 180, 270)), 'yard_0_v3': (('yard_0_v0',), 3, (0, 90, 180, 270)),
                'yard_0_v0': (('yard_0_v0',), 1, (0, 90, 180, 270)), 'yard_0_v5': (('yard_0_v5_plain',), 7, (0,)), 'yard_0_v6': (('yard_0_v4', 'yard_0_v5_plain'), 5, (0,)),
                'brick_0_v1': (('brick_0_v1_plain',), 9, (0,)), 'brick_0_v2': (('brick_0_v2_plain',), 9, (0,)), 'brick_0_v3': (('brick_0_v0', 'brick_0_v1_plain', 'brick_0_v2_plain'), 4, (0,)),
                **{'%s_0_v%d_p%d' % (kind, c, pv): (('%s_0_v%d' % (kind, c),), 13, (0,)) for kind in ('panel', 'wall', 'partition') for c in (2, 3) for pv in (1, 2, 3)}}


def look(name, y):
    """The model of a state, turned to its facing; where its mark turns up only now and then, all it may show and how often."""
    one = lambda n, y, **more: {'model': NS + 'block/good_night_out/' + n, **({'y': y % 360} if y % 360 else {}), **more}
    if name not in NOW_AND_THEN: return one(name, y)
    common, often, turns = NOW_AND_THEN[name]; every = [one(n, y + turn, weight=often) for n in common for turn in turns]
    return every if name in common else every + [one(name, y, weight=1)]


def files():
    out = dict(models()); out.update(item_models()); variants = {}
    for facing, y in FACING_Y.items():
        for kind in KINDS:
            for stage in range(4):
                for var in range(16):
                    variants[f'facing={facing},kind={kind},stage={stage},var={var}'] = look(mname(kind, stage, var), y)
    for k, m in out.items():
        for e in m.get('elements', ()):
            assert e.get('rotation', {}).get('angle', 0) in (-45, -22.5, 0, 22.5, 45), k
    missing = {one['model'] for v in variants.values() for one in (v if isinstance(v, list) else [v])} - {NS + 'block/' + k[len('models/block/'):-len('.json')] for k in out if k.startswith('models/block/')}
    assert not missing, sorted(missing)
    out['blockstates/club_fitting.json'] = {'variants': variants}
    return out


NAMES = {'block.the_oldest_house.club_fitting': 'Club Fitting'}


def main():
    check = argparse.ArgumentParser(description=__doc__); check.add_argument('--check', action='store_true'); check = check.parse_args().check
    images, data = textures(), files()
    for rel, im in images.items():
        path = A / 'textures' / rel
        if check:
            with Image.open(path) as actual: assert actual.convert('RGBA').tobytes() == im.convert('RGBA').tobytes(), rel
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
    print(('Verified' if check else 'Drew') + f' A Good Night Out: {len(images)} textures, {len(data)} models and states.')


if __name__ == '__main__':
    main()

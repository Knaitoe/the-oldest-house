"""0.4.810, A Good Night Out: the club's own things (ClubBlock), drawn facing north.

A folding table (standing, turned over on its side for cover, and broken); a folding chair (standing, with a man's jacket over its back,
knocked over, and broken); a speaker cabinet (whole and smashed in); the wood panelling on the walls (whole and splintered); a folding
partition (standing and broken down); a stack of delivery crates (stacked and burst); the breach wall (plaster and studwork, and the
rubble when it has been gone through); the stage's front edge (whole and torn loose); the bar's padded front; a man's jacket on the
floor; pans on the kitchen's counter (stacked and knocked down); the coat hooks (coats on them, and bare); glasses; and the club's
paper, flat on its walls: the dance-night poster on the back lot's bricks and the bar's price card in the lobby.

The broken states lie low and nothing stands in the way of feet in them (ClubBlock), so no combination of damage closes an exit.
--check verifies everything."""
from pathlib import Path
from PIL import Image, ImageDraw
import argparse, json, random
import flicker

ROOT = Path(__file__).resolve().parents[1]; A = ROOT / 'src/main/resources/assets/the_oldest_house'; NS = 'the_oldest_house:'
T = 'block/good_night_out/'
KINDS = ['table', 'chair', 'speaker', 'panel', 'partition', 'crate', 'wall', 'stage_edge', 'bar', 'coat', 'pans', 'hooks', 'glasses', 'poster', 'card',
         'screen', 'floor', 'ceiling', 'sconce', 'shelf', 'counter', 'stove', 'menu', 'host']
STAGES = {'table': 3, 'chair': 4, 'speaker': 2, 'panel': 2, 'partition': 2, 'crate': 2, 'wall': 2, 'stage_edge': 2, 'bar': 1, 'coat': 1,
          'pans': 2, 'hooks': 2, 'glasses': 1, 'poster': 1, 'card': 1, 'screen': 2, 'floor': 1, 'ceiling': 1, 'sconce': 1, 'shelf': 1,
          'counter': 1, 'stove': 1, 'menu': 1, 'host': 1}


def rng(name):
    return random.Random(sum(ord(c) * (i + 1) for i, c in enumerate(name)))


def plain(colour, edge=None):
    im = Image.new('RGBA', (16, 16), colour); d = ImageDraw.Draw(im)
    if edge: d.rectangle((0, 0, 15, 15), outline=edge)
    return im


def grain(base, dark, light, name, vertical=True):
    im = plain(base); d = ImageDraw.Draw(im); r = rng(name)
    for i in range(16):
        for k in range(16):
            if r.random() < .16:
                x, y = (i, k) if vertical else (k, i)
                d.point((x, y), fill=dark if r.random() < .6 else light)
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


def wool(name):
    im = plain('#3c3d40'); d = ImageDraw.Draw(im); r = rng(name)
    for _ in range(40): d.point((r.randrange(16), r.randrange(16)), fill=r.choice(('#34353a', '#45464a')))
    return im


def lining():
    im = plain('#6a2a2a'); d = ImageDraw.Draw(im)
    for x in range(0, 16, 3): d.line((x, 0, x, 15), fill='#5a2222')
    return im


def steel():
    im = plain('#9a9ea4', '#6a6e74'); d = ImageDraw.Draw(im); d.line((2, 3, 13, 3), fill='#c4c8ce'); return im


def glass():
    im = plain('#00000000'); d = ImageDraw.Draw(im)
    d.rectangle((3, 2, 12, 15), fill='#c8d8e0a0', outline='#e8f0f4c0'); d.rectangle((4, 8, 11, 14), fill='#c89040b0')
    return im


# A small capital font, three pixels by five, for the club's printed paper.
GLYPHS = {
    'A': '010101111101101', 'B': '110101110101110', 'C': '011100100100011', 'D': '110101101101110', 'E': '111100110100111',
    'F': '111100110100100', 'G': '011100101101011', 'H': '101101111101101', 'I': '111010010010111', 'K': '101101110101101',
    'L': '100100100100111', 'M': '101111111101101', 'N': '110101101101101', 'O': '010101101101010', 'P': '110101110100100',
    'R': '110101110101101', 'S': '011100010001110', 'T': '111010010010010', 'U': '101101101101111', 'V': '101101101101010',
    'W': '101101111111101', 'Y': '101101010010010', '0': '111101101101111', '1': '010110010010111', '2': '110001010100111',
    '3': '110001010001110', '4': '101101111001001', '5': '111100110001110', '6': '011100111101111', '7': '111001010010010',
    '8': '111101111101111', '9': '111101111001110', '.': '000000000000010', ':': '000010000010000', '-': '000000111000000',
    '&': '010101010101011', ' ': '000000000000000'}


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


def poster():
    """The club's dance-night poster, pasted to the back lot's brick wall and left there through a winter: printed in red and black on
    cream, gone soft and grey at the edges, a corner torn away and the paste showing in a stain. The face is the middle 48 pixels
    across (12 of the block's 16) by the whole 64 down."""
    im = Image.new('RGBA', (64, 64), (0, 0, 0, 0)); d = ImageDraw.Draw(im); rng = random.Random(810)
    x0, x1 = 8, 55
    d.rectangle((x0, 0, x1, 63), fill='#ddd2b8')
    for _ in range(140):
        x, y = rng.randint(x0, x1), rng.randint(0, 63); im.putpixel((x, y), (200 + rng.randint(-14, 6), 190 + rng.randint(-14, 6), 166 + rng.randint(-14, 6), 255))
    d.rectangle((x0, 2, x1, 15), fill='#a8231e')
    centred(d, 4, 'FRIDAY', '#f1e6cc', x0, x1, 2)
    centred(d, 19, 'DANCE', '#1e1a18', x0, x1, 2)
    centred(d, 31, 'NIGHT', '#1e1a18', x0, x1, 2)
    d.line((x0 + 6, 43, x1 - 6, 43), fill='#a8231e')
    centred(d, 46, '8 TILL LATE', '#1e1a18', x0, x1)
    centred(d, 52, 'BAR TILL 11', '#1e1a18', x0, x1)
    centred(d, 58, 'ALL WELCOME', '#7a1a16', x0, x1)
    # A season on the wall: damp at the foot, the edges greyed, a corner gone and the brick's paste showing where it was.
    for y in range(64):
        for x in range(x0, x1 + 1):
            r_, g_, b_, a_ = im.getpixel((x, y))
            edge = min(x - x0, x1 - x, y, 63 - y)
            k = max(0, 4 - edge) * 9 + (max(0, y - 52) * 3 if rng.random() < .7 else 0)
            if k: im.putpixel((x, y), (max(0, r_ - k), max(0, g_ - k), max(0, b_ - k + 4), a_))
    d.polygon([(x1 - 4, 63), (x1, 63), (x1, 59)], fill=(0, 0, 0, 0))
    d.line((x1 - 4, 63, x1, 59), fill='#b9ae94')
    return im


def card():
    """The bar's price card on the lobby wall, typed and pinned: the evening's prices. The face is 48 pixels across (12 of 16) by 56
    down (14 of 16), from the fourth row."""
    im = Image.new('RGBA', (64, 64), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    x0, x1, y0, y1 = 8, 55, 4, 59
    d.rectangle((x0, y0, x1, y1), fill='#eee7d6', outline='#b8ae98')
    centred(d, y0 + 3, 'BAR', '#7a1a16', x0, x1, 2)
    rows = [('BITTER', '1.20'), ('LAGER', '1.30'), ('CIDER', '1.25'), ('WINE', '1.10'), ('SPIRIT', '1.10'), ('SOFT', '.60')]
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
    im = grain('#b48a58', '#9c7446', '#c89c68', 'dance', vertical=False); d = ImageDraw.Draw(im)
    for y in (3, 7, 11, 15): d.line((0, y, 15, y), fill='#7a5634')
    for x, y in ((5, 1), (12, 5), (2, 9), (9, 13)): d.point((x, y), fill='#6a4628')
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
    im = plain('#eeebe2'); d = ImageDraw.Draw(im); r = rng(name)
    for y in range(0, 16, 2): d.line((0, y, 15, y), fill='#e2ded4')
    d.line((0, 15, 15, 15), fill='#cfcabd')
    if stain:
        for _ in range(8): x, y = r.randrange(16), r.randrange(16); d.ellipse((x - 2, y - 1, x + 2, y + 2), fill=stain)
    return im


def plate():
    im = plain('#00000000'); d = ImageDraw.Draw(im)
    d.ellipse((0, 0, 15, 15), fill='#f4f2ec', outline='#c8c4b8'); d.ellipse((4, 4, 11, 11), outline='#e0dcd2')
    d.arc((1, 1, 14, 14), 200, 260, fill='#2e5a46')
    return im


def candle():
    im = plain('#efe6c8'); d = ImageDraw.Draw(im); d.rectangle((0, 0, 15, 2), fill='#ffd27a'); d.point((7, 0), fill='#fff4c0'); return im


def bottle(colour='#1e4a2a'):
    im = plain(colour); d = ImageDraw.Draw(im)
    d.rectangle((0, 7, 15, 11), fill='#e8dcc0'); d.line((0, 9, 15, 9), fill='#8a1e1e'); d.line((3, 0, 3, 15), fill=shade(colour, 40))
    return im


def flowers():
    im = plain('#00000000'); d = ImageDraw.Draw(im); r = rng('flowers')
    for _ in range(26):
        x, y = r.randrange(16), r.randrange(16); d.point((x, y), fill=r.choice(('#3a6a2e', '#2e5424', '#c8283a', '#e8d8e0', '#e8b030')))
    return im


def bread():
    im = plain('#a8743a'); d = ImageDraw.Draw(im)
    for x in range(0, 16, 3): d.line((x, 0, x + 2, 15), fill='#8a5a28')
    d.ellipse((3, 3, 12, 10), fill='#d49a52', outline='#b07a3a')
    return im


def brass():
    im = plain('#b08a3a', '#7a5e24'); d = ImageDraw.Draw(im); d.line((2, 3, 13, 3), fill='#e8c870'); d.line((2, 4, 13, 4), fill='#d4b058'); return im


def lampshade(base='#e8c890'):
    im = plain(base); d = ImageDraw.Draw(im)
    for x in range(0, 16, 2): d.line((x, 0, x, 15), fill=shade(base, -14))
    d.line((0, 15, 15, 15), fill='#b08a3a'); d.line((0, 0, 15, 0), fill='#b08a3a')
    return im


def bulb():
    im = plain('#fff2c0'); d = ImageDraw.Draw(im); d.ellipse((4, 4, 11, 11), fill='#ffffff'); return im


def cupboard():
    im = mahogany('cupboard'); d = ImageDraw.Draw(im)
    for x0 in (1, 9):
        d.rectangle((x0, 1, x0 + 5, 13), outline='#6a3a26'); d.rectangle((x0 + 1, 2, x0 + 4, 12), fill='#3e1e12')
    d.point((7, 7), fill='#d4b058'); d.point((9, 7), fill='#d4b058'); d.line((0, 15, 15, 15), fill='#1e0e08')
    return im


def bottles(seed):
    """A shelf of bottles against the bar's mirror: green, brown, clear and the odd red, tall and short, labels catching the light."""
    im = plain('#00000000'); d = ImageDraw.Draw(im); r = random.Random(seed)
    x = 0
    while x < 15:
        w = r.choice((2, 3, 3)); h = r.randint(8, 14); c = r.choice(('#1e4a2a', '#5a3214', '#c8d8d0', '#3a2a10', '#7a1a1a', '#2a3a5a'))
        d.rectangle((x, 16 - h, x + w - 1, 15), fill=c); d.line((x + w // 2, 16 - h - 2, x + w // 2, 16 - h), fill=c)
        if r.random() < .7: d.rectangle((x, 16 - h + 3, x + w - 1, 16 - h + 5), fill=r.choice(('#e8dcc0', '#d4b058', '#f0f0f0')))
        d.point((x, 16 - h + 1), fill=shade(c, 60)); x += w + r.choice((0, 1))
    return im


def mirror():
    im = plain('#5a6a70'); d = ImageDraw.Draw(im)
    for k in range(0, 16, 5): d.line((k, 15, k + 6, 0), fill='#7a8a90')
    d.rectangle((0, 0, 15, 15), outline='#b08a3a')
    return im


def cabinet():
    im = plain('#e4e2dc', '#a8a6a0'); d = ImageDraw.Draw(im); d.line((7, 1, 7, 14), fill='#a8a6a0'); d.line((8, 1, 8, 14), fill='#f4f2ee')
    d.rectangle((5, 3, 5, 6), fill='#6a6e74'); d.rectangle((10, 3, 10, 6), fill='#6a6e74'); d.rectangle((0, 14, 15, 15), fill='#2a2a2c')
    return im


def steel_top():
    im = plain('#b4b8bc'); d = ImageDraw.Draw(im); r = rng('steel')
    for _ in range(12): x, y = r.randrange(16), r.randrange(16); d.line((x, y, min(15, x + 3), y), fill='#c8ccd0')
    d.rectangle((0, 0, 15, 15), outline='#8a8e92')
    return im


def range_front():
    im = plain('#2a2a2e', '#1a1a1c'); d = ImageDraw.Draw(im)
    for x in (2, 6, 10, 13): d.ellipse((x - 1, 1, x + 1, 3), fill='#b4b8bc')
    d.rectangle((2, 6, 13, 14), fill='#18181a', outline='#8a8e92'); d.rectangle((4, 8, 11, 11), fill='#4a2a10'); d.line((3, 5, 12, 5), fill='#c8ccd0')
    return im


def hob():
    im = plain('#202024'); d = ImageDraw.Draw(im)
    for cx, cy in ((4, 4), (11, 4), (4, 11), (11, 11)):
        d.ellipse((cx - 3, cy - 3, cx + 3, cy + 3), outline='#4a4a50'); d.ellipse((cx - 1, cy - 1, cx + 1, cy + 1), fill='#3a3a40')
    d.ellipse((8, 1, 14, 7), outline='#c84a1a')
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
    """A framed picture on the paper: a gilt frame round a landscape, a harbour, or flowers in a jug."""
    im = Image.new('RGBA', (64, 64), (0, 0, 0, 0)); d = ImageDraw.Draw(im); r = random.Random(kind)
    d.rectangle((6, 10, 57, 53), fill='#a8843a'); d.rectangle((8, 12, 55, 51), fill='#6a5020'); d.rectangle((10, 14, 53, 49), fill='#8a9aa0')
    x0, y0, x1, y1 = 10, 14, 53, 49
    if kind == 1:
        d.rectangle((x0, y0, x1, 34), fill='#a8b8b8'); d.rectangle((x0, 34, x1, y1), fill='#5a6a34')
        d.polygon([(x0, 34), (22, 24), (34, 34)], fill='#6a7a6a'); d.polygon([(26, 34), (42, 22), (x1, 34)], fill='#7a8a7a')
        d.rectangle((x0, 40, x1, 42), fill='#7a7a54'); d.ellipse((40, 36, 48, 44), fill='#3a4a24')
    elif kind == 2:
        d.rectangle((x0, y0, x1, 30), fill='#c8c0a0'); d.rectangle((x0, 30, x1, y1), fill='#3a5a6a')
        for bx in (16, 34):
            d.polygon([(bx, 36), (bx + 12, 36), (bx + 9, 40), (bx + 3, 40)], fill='#5a2a1a'); d.line((bx + 6, 22, bx + 6, 36), fill='#2a1a10')
            d.polygon([(bx + 7, 23), (bx + 12, 33), (bx + 7, 33)], fill='#e8e0c8')
        for y in range(42, 49, 3): d.line((x0 + r.randint(0, 6), y, x1 - r.randint(0, 6), y), fill='#5a7a8a')
    else:
        d.rectangle((x0, y0, x1, y1), fill='#3a2a22'); d.rectangle((x0, 42, x1, y1), fill='#6a4a2a')
        d.polygon([(26, 42), (38, 42), (36, 30), (28, 30)], fill='#c8c0b0')
        for _ in range(16):
            cx, cy = r.randint(22, 42), r.randint(17, 31); d.ellipse((cx - 2, cy - 2, cx + 2, cy + 2), fill=r.choice(('#c8283a', '#e8d8b0', '#d87a2a', '#3a6a2e')))
    d.rectangle((6, 10, 57, 53), outline='#d4b058'); d.rectangle((8, 12, 55, 51), outline='#5a4218')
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
    im = speaker(True); d = ImageDraw.Draw(im); r = random.Random(1200 + v)
    if v:
        im = plain('#1a1a1c', '#5a4632'); d = ImageDraw.Draw(im)
        pts = [(r.randint(2, 6), r.randint(3, 7)), (r.randint(9, 13), r.randint(2, 6)), (r.randint(10, 14), r.randint(10, 14)), (r.randint(2, 6), r.randint(11, 15))]
        d.polygon(pts, fill='#060606')
        for _ in range(3): x, y = r.randrange(3, 13), r.randrange(3, 13); d.line((x, y, x + r.randint(-3, 3), y + r.randint(-3, 3)), fill=r.choice(('#8a4a2a', '#b0a090', '#c8b080')))
    return im


def crack(im, seed):
    im = im.copy(); d = ImageDraw.Draw(im); r = random.Random(seed); x = r.randint(4, 11); pts = []
    for y in range(0, 17, 3): pts.append((x, y)); x = max(1, min(14, x + r.randint(-2, 2)))
    d.line(pts, fill='#140c08', width=2)
    for px_, py in pts[1:-1]: d.point((px_ + 2, py), fill='#c8a070')
    return im


def restaurant_textures():
    out = {}
    for c in range(4):
        face = wainscot(c) if c < 2 else paper(c == 3)
        out['course_%d' % c] = face; out['course_%d_split' % c] = crack(face, 30 + c)
    out.update({'white_tile': tiles('#ecece6', '#d2d2ca', 4, 'whitetile', 3), 'quarry': tiles('#6e3424', '#4a3e36', 8, 'quarry', 9), 'parquet': parquet(),
                'boards': boards(), 'lobby_tile': lobby(), 'tin': tin(), 'beam': grain('#2a1a10', '#1e1208', '#38241a', 'beam', False),
                'mahogany': mahogany('mahogany'), 'bar_panel': None, 'bentwood': chair_wood(), 'velvet': velvet(), 'linen': linen(), 'plate': plate(),
                'candle': candle(), 'wine': bottle(), 'flowers': flowers(), 'vase': plain('#e8e4da', '#b8b4aa'), 'bread': bread(), 'brass': brass(),
                'shade': lampshade(), 'shade_green': lampshade('#2e5a3a'), 'bulb': bulb(), 'cupboard': cupboard(), 'bottles_a': bottles(1),
                'bottles_b': bottles(2), 'mirror': mirror(), 'cabinet': cabinet(), 'steel_top': steel_top(), 'range': range_front(), 'hob': hob(),
                'range_side': plain('#2a2a2e', '#1a1a1c'), 'planter': planter(), 'ivy': ivy('ivy'), 'trellis': trellis('trellis'),
                'host_top': host_top(), 'menu_0': chalk_menu(), 'menu_1': picture(1), 'menu_2': picture(2), 'menu_3': picture(3)})
    bar = mahogany('barfront', 6); d = ImageDraw.Draw(bar)
    d.rectangle((2, 2, 13, 12), outline='#6a3a26'); d.line((2, 12, 13, 12), fill='#2a1008'); d.rectangle((0, 14, 15, 15), fill='#2a1008'); out['bar_panel'] = bar
    for v in range(4):
        out['splinters_%d' % v] = splinters_v(v); out['linen_torn_%d' % v] = linen_torn(v); out['shards_%d' % v] = shards(v)
        out['rubble_%d' % v] = rubble_v(v); out['spill_%d' % v] = spill(v); out['soil_spill_%d' % v] = soil_spill(v); out['crate_%d' % v] = crate_wood(v)
        out['speaker_broken_%d' % v] = speaker_broken_v(v); out['velvet_%d' % v] = velvet('velvet%d' % v, ('#6e1a22', '#5a1a20', '#7a2228', '#4e161c')[v])
    return out


def elx(a, b, faces, rot=None):
    """An element whose faces take their texture from where they are in the block, so a thin piece is not a squashed whole."""
    e = {'from': list(a), 'to': list(b), 'faces': {f: {'texture': '#' + t} for f, t in faces.items()}}
    if rot: e['rotation'] = rot
    return e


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
        put('partition_0_v%d' % c, tex(tile='white_tile', face='course_%d' % c, back='plaster'),
            [el((0, 0, 0), (16, 16, 16), {'north': 'tile', 'south': 'face', 'east': 'face', 'west': 'face', 'up': 'back', 'down': 'back'})])
    # A table laid for dinner: a white cloth to the knee over a pedestal, two places set, and on each table its own thing in the middle.
    base = [elx((7, 0, 7), (9, 6, 9), every('wood')), elx((4, 0, 4), (12, 1, 12), every('wood')),
            elx((0, 11, 1), (16, 12.2, 15), every('cloth')), elx((0, 6, .8), (16, 12.2, 1), every('cloth')), elx((0, 6, 15), (16, 12.2, 15.2), every('cloth')),
            elx((-.2, 6, .8), (0, 12.2, 15.2), every('cloth')), elx((16, 6, .8), (16.2, 12.2, 15.2), every('cloth')),
            elx((2, 12.2, 4), (6, 12.4, 8), {'up': 'plate', 'down': 'plate'}), elx((10, 12.2, 8), (14, 12.4, 12), {'up': 'plate', 'down': 'plate'})]
    middles = ([elx((7.5, 12.2, 7.5), (8.5, 15.5, 8.5), every('candle')), elx((7, 12.2, 7), (9, 13, 9), every('brass'))],
               [elx((7, 12.2, 7), (9, 15, 9), every('vase')), elx((6, 15, 6), (10, 17.5, 10), every('flowers'))],
               [elx((7.2, 12.2, 7.2), (8.8, 17.5, 8.8), every('wine')), elx((4, 12.2, 10), (5, 14, 11), every('glass')), elx((11, 12.2, 5), (12, 14, 6), every('glass'))],
               [elx((5.5, 12.2, 5.5), (10.5, 13.6, 10.5), every('bread')), elx((11.5, 12.2, 3), (12.5, 15, 4), every('candle'))])
    tt = dict(wood='mahogany', cloth='linen', plate='plate', candle='candle', brass='brass', vase='vase', flowers='flowers', wine='wine', glass='glass', bread='bread')
    for v in range(4): put('table_0_v%d' % v, tex(**tt), base + middles[v])
    put('table_1', tex(cloth='linen', wood='mahogany'), [el((0, 0, 3), (16, 14, 4), every('cloth')), elx((7, 7, 4), (9, 9, 12), every('wood')),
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
        el((2.5, 7, 12.5), (13.5, 16.5, 14), {'north': 'lining', 'south': 'coat', 'east': 'coat', 'west': 'coat', 'up': 'coat', 'down': 'coat'}),
        el((3, 3, 13.5), (13, 7, 14.5), every('coat'))])
    put('chair_2', tex(seat='velvet', wood='bentwood'), [elx((3, 0, 3), (13, 1.5, 13), {'up': 'seat', 'down': 'wood', 'north': 'wood', 'south': 'wood', 'east': 'wood', 'west': 'wood'}),
        elx((3.5, 0, 13), (12.5, 9, 14), every('wood'), {'origin': [8, 0, 13], 'axis': 'x', 'angle': -45}), elx((3.5, 1.5, 3), (4.5, 2.5, 9), every('wood')), elx((11.5, 1.5, 3), (12.5, 2.5, 9), every('wood'))])
    for v in range(4):
        a = ANGLES[(v + 1) % 4]
        put('chair_3_v%d' % v, tex(seat='velvet_%d' % v, wood='bentwood', bits='splinters_%d' % ((v + 2) % 4)), [el((0, 0, 0), (16, .5, 16), {'up': 'bits', 'down': 'bits'}),
            elx((4 + v, 0, 4), (12 + v // 2, 1.4, 11), {'up': 'seat', 'down': 'wood', 'north': 'wood', 'south': 'wood', 'east': 'wood', 'west': 'wood'}, ry((8, 0, 8), a)),
            elx((1 + v, 0, 12 - v), (10 + v, .9, 13 - v), every('wood'), ry((6, 0, 12), -a if a else 45)), elx((11 - v, 0, 2 + v), (12 - v, .9, 9 + v), every('wood'))])
    for v in range(4):
        put('speaker_1_v%d' % v, tex(face='speaker_broken_%d' % v, side='speaker_side'), [el((1, 0, 2), (15, 16, 15), faced('face', 'side'))])
        a = ANGLES[(v + 2) % 4]
        put('crate_1_v%d' % v, tex(c='crate_%d' % v, bits='splinters_%d' % v, s='spill_%d' % v), [el((0, 0, 0), (16, .4, 16), {'up': 's', 'down': 's'}),
            el((0, .45, 0), (16, .8, 16), {'up': 'bits', 'down': 'bits'}), elx((2 + v, 0, 3), (12, 2, 12 - v), every('c'), ry((8, 0, 8), a)),
            elx((1, 0, 12 - v), (8 + v, 1, 14 - v), every('c'))])
        put('wall_1_v%d' % v, tex(r='rubble_%d' % v, p='course_%d' % (v % 3 + 0), s='stud'), [el((0, 0, 0), (16, .5, 16), {'up': 'r', 'down': 'r'}),
            elx((2 + v, 0, 4), (7 + v, 2, 8), every('p'), ry((4, 0, 6), ANGLES[v])), elx((9 - v, 0, 9 + v // 2), (15 - v, 1, 10 + v // 2), every('s'))])
        put('partition_1_v%d' % v, tex(r='rubble_%d' % ((v + 1) % 4), p='course_%d' % (v % 2), t='white_tile', s='stud'), [el((0, 0, 0), (16, .5, 16), {'up': 'r', 'down': 'r'}),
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
    put('ceiling_0_v1', tex(t='tin', b='beam'), [el((0, 0, 0), (16, 16, 16), every('t')), el((0, -3, 3), (16, 0, 13), every('b'))])
    put('ceiling_0_v2', tex(t='tin', b='brass', s='shade_green', l='bulb'), [el((0, 0, 0), (16, 16, 16), every('t')), el((7, -1, 7), (9, 0, 9), every('b')),
        el((7.6, -9, 7.6), (8.4, -1, 8.4), every('b')), el((4.5, -12, 4.5), (11.5, -9, 11.5), every('s')), el((6.5, -13, 6.5), (9.5, -12, 9.5), every('l'))])
    put('sconce_0', tex(b='brass', s='shade', l='bulb'), [elx((7, 5, 15), (9, 10, 16), every('b')), elx((7.5, 7, 12), (8.5, 8, 15), every('b')),
        elx((5.5, 8, 9.5), (10.5, 13, 14.5), {'north': 's', 'south': 's', 'east': 's', 'west': 's', 'down': 'l'}), elx((6.5, 8, 10.5), (9.5, 9, 13.5), every('l'))])
    put('shelf_0_v0', tex(f='cupboard', w='mahogany'), [el((0, 0, 0), (16, 16, 16), faced('f', 'w'))])
    for v, b in ((1, 'bottles_a'), (2, 'bottles_b')):
        put('shelf_0_v%d' % v, tex(m='mirror', w='mahogany', b=b), [elx((0, 0, 15), (16, 16, 16), {'north': 'm', 'south': 'w', 'east': 'w', 'west': 'w', 'up': 'w', 'down': 'w'}),
            elx((0, 0, 0), (16, 1, 16), every('w')), elx((0, 0, 0), (1, 16, 15), every('w')), elx((15, 0, 0), (16, 16, 15), every('w')),
            el((1, 1, 9), (15, 15, 9), {'north': 'b', 'south': 'b'}), el((1, 1, 5), (15, 12, 5), {'north': 'b', 'south': 'b'})])
    put('counter_0', tex(f='cabinet', t='steel_top'), [el((0, 0, 0), (16, 16, 16), {'north': 'f', 'south': 'f', 'east': 'f', 'west': 'f', 'up': 't', 'down': 'f'})])
    put('stove_0', tex(f='range', t='hob', s='range_side', p='pan'), [el((0, 0, 0), (16, 16, 16), {'north': 'f', 'south': 's', 'east': 's', 'west': 's', 'up': 't', 'down': 's'}),
        elx((2, 16, 9), (8, 20, 15), every('p'))])
    put('host_0', tex(w='mahogany', t='host_top', b='brass', s='shade_green'), [elx((4, 0, 4), (12, 12, 12), every('w')), elx((3, 0, 3), (13, 1, 13), every('w')),
        elx((2.5, 12, 2.5), (13.5, 13.5, 13.5), {'up': 't', 'down': 'w', 'north': 'w', 'south': 'w', 'east': 'w', 'west': 'w'}, {'origin': [8, 12, 8], 'axis': 'x', 'angle': -22.5}),
        elx((11, 13, 11), (12, 16, 12), every('b')), elx((9.5, 15.5, 9.5), (13.5, 17, 13.5), every('s'))])
    put('bar_0', tex(front='bar_panel', top='bar_top', b='brass'), [el((0, 0, 1), (16, 15, 16), {'north': 'front', 'south': 'top', 'east': 'front', 'west': 'front', 'up': 'top', 'down': 'top'}),
        el((0, 15, 0), (16, 16, 16), every('top')), elx((0, 1.5, -1.5), (16, 2.5, -.5), every('b'))])


BY_VAR = {('table', 0): None, ('table', 2): None, ('chair', 3): None, ('speaker', 1): None, ('panel', 0): None, ('panel', 1): None,
          ('partition', 0): None, ('partition', 1): None, ('crate', 1): None, ('wall', 0): None, ('wall', 1): None, ('stage_edge', 1): None,
          ('screen', 0): lambda v: min(v, 1), ('screen', 1): None, ('floor', 0): None, ('ceiling', 0): lambda v: min(v, 2),
          ('shelf', 0): lambda v: (0, 1, 2, 1)[v], ('menu', 0): None}


def mname(kind, stage, var):
    st = min(stage, STAGES[kind] - 1); name = f'{kind}_{st}'
    if (kind, st) in BY_VAR:
        pick = BY_VAR[(kind, st)]; name += '_v%d' % (pick(var) if pick else var)
    return name


def textures():
    out = {'panel': panel_whole(), 'panel_splintered': panel_splintered(), 'speaker': speaker(False), 'speaker_broken': speaker(True),
           'speaker_side': grain('#5a4632', '#463624', '#6a5440', 'cabinet'), 'formica': formica(), 'leg': steel(),
           'seat': vinyl('#6a2a24', '#541e1a'), 'crate': crate(), 'plaster': plaster(), 'stud': grain('#b08a5a', '#8e6a40', '#c49c6a', 'stud'),
           'rubble': rubble(), 'splinters': splinters(), 'trim': trim(), 'bar_front': vinyl('#5a1e1e', '#3e1212'), 'bar_top': grain('#3a2414', '#2a180a', '#4a3020', 'bartop', False),
           'coat': wool('coat'), 'lining': lining(), 'pan': plain('#3a3a3e', '#26262a'), 'hook': steel(), 'coat_blue': plain('#2a3448', '#1e2636'),
           'coat_camel': plain('#a07a4a', '#86623a'), 'glass': glass(), 'stage_floor': grain('#2a1a10', '#1e1208', '#38241a', 'stage', False),
           'poster': poster(), 'card': card()}
    out.update(restaurant_textures())
    out = {T + k + '.png': v for k, v in out.items()}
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
        el((2.5, 7, 12.5), (13.5, 16.5, 14), {'north': 'lining', 'south': 'coat', 'east': 'coat', 'west': 'coat', 'up': 'coat', 'down': 'coat'}),
        el((3, 3, 13.5), (13, 7, 14.5), every('coat'))])
    out[M + 'chair_2.json'] = model(tex(seat='seat', leg='leg'), [el((3, 0, 3), (13, 1, 13), every('seat')), el((3, 0, 13), (13, 10, 14), every('seat'), {'origin': [8, 0, 13], 'axis': 'x', 'angle': -45}),
        el((3, 1, 3), (4, 2, 9), every('leg')), el((12, 1, 3), (13, 2, 9), every('leg'))])
    out[M + 'chair_3.json'] = model(tex(seat='seat', leg='leg', bits='splinters'), [flat('bits'), el((4, 0, 5), (12, .8, 12), every('seat'), {'origin': [8, 0, 8], 'axis': 'y', 'angle': 45}),
        el((2, 0, 11), (10, .8, 12), every('leg'))])
    out[M + 'speaker_0.json'] = model(tex(face='speaker', side='speaker_side'), [el((1, 0, 2), (15, 16, 15), {'north': 'face', 'south': 'side', 'east': 'side', 'west': 'side', 'up': 'side', 'down': 'side'})])
    out[M + 'speaker_1.json'] = model(tex(face='speaker_broken', side='speaker_side'), [el((1, 0, 2), (15, 16, 15), {'north': 'face', 'south': 'side', 'east': 'side', 'west': 'side', 'up': 'side', 'down': 'side'})])
    out[M + 'panel_0.json'] = model(tex(face='panel', back='plaster'), [el((0, 0, 0), (16, 16, 16), {'north': 'face', 'south': 'back', 'east': 'back', 'west': 'back', 'up': 'back', 'down': 'back'})])
    out[M + 'panel_1.json'] = model(tex(face='panel_splintered', back='plaster'), [el((0, 0, 0), (16, 16, 16), {'north': 'face', 'south': 'back', 'east': 'back', 'west': 'back', 'up': 'back', 'down': 'back'})])
    out[M + 'partition_0.json'] = model(tex(face='panel', edge='trim'), [el((0, 0, 7), (16, 16, 9), {'north': 'face', 'south': 'face', 'east': 'edge', 'west': 'edge', 'up': 'edge', 'down': 'edge'})])
    out[M + 'partition_1.json'] = model(tex(face='panel_splintered', bits='splinters', edge='trim'), [flat('bits'),
        el((1, 0, 6), (11, 1.5, 12), {'up': 'face', 'down': 'face', 'north': 'edge', 'south': 'edge', 'east': 'edge', 'west': 'edge'}, {'origin': [8, 0, 8], 'axis': 'y', 'angle': -22.5})])
    out[M + 'crate_0.json'] = model(tex(c='crate_1'), [el((1, 0, 1), (15, 7.5, 15), every('c')), el((1, 8, 1), (15, 15.5, 15), every('c'))])
    out[M + 'crate_1.json'] = model(tex(c='crate', bits='splinters'), [flat('bits'), el((2, 0, 3), (12, 2, 13), every('c'), {'origin': [8, 0, 8], 'axis': 'y', 'angle': 22.5})])
    out[M + 'wall_0.json'] = model(tex(face='panel', back='plaster', stud='stud'), [el((0, 0, 0), (16, 16, 16), {'north': 'face', 'south': 'back', 'east': 'stud', 'west': 'stud', 'up': 'stud', 'down': 'stud'})])
    out[M + 'wall_1.json'] = model(tex(r='rubble', p='plaster', s='stud'), [flat('r'), el((2, 0, 4), (7, 2, 8), every('p'), {'origin': [4, 0, 6], 'axis': 'y', 'angle': 22.5}),
        el((9, 0, 9), (15, 1, 10), every('s'))])
    out[M + 'stage_edge_0.json'] = model(tex(t='trim', top='stage_floor'), [el((0, 0, 0), (16, 16, 16), {'north': 't', 'south': 't', 'east': 't', 'west': 't', 'up': 'top', 'down': 't'})])
    out[M + 'stage_edge_1.json'] = model(tex(t='trim', bits='splinters', s='stud'), [flat('bits'), el((0, 0, 9), (16, 9, 16), every('s')),
        el((2, 0, 2), (14, 1.5, 6), every('t'), {'origin': [8, 0, 4], 'axis': 'y', 'angle': 22.5})])
    out[M + 'bar_0.json'] = model(tex(front='bar_front', top='bar_top'), [el((0, 0, 1), (16, 15, 16), {'north': 'front', 'south': 'top', 'east': 'front', 'west': 'front', 'up': 'top', 'down': 'top'}),
        el((0, 15, 0), (16, 16, 16), every('top'))])
    out[M + 'coat_0.json'] = model(tex(coat='coat', lining='lining'), [el((2, 0, 3), (14, 1.2, 13), {'up': 'coat', 'down': 'lining', 'north': 'coat', 'south': 'coat', 'east': 'coat', 'west': 'coat'}),
        el((0, 0, 9), (5, 1, 12), every('coat'), {'origin': [3, 0, 10], 'axis': 'y', 'angle': -22.5}), el((11, 0, 4), (16, 1, 7), every('coat'))])
    out[M + 'pans_0.json'] = model(tex(pan='pan', top='leg'), [el((0, 0, 0), (16, 9, 16), every('top')), el((2, 9, 3), (8, 12, 9), every('pan')), el((9, 9, 7), (14, 13, 12), every('pan')),
        el((3, 12, 4), (7, 15, 8), every('pan'))])
    out[M + 'pans_1.json'] = model(tex(pan='pan', top='leg'), [el((0, 0, 0), (16, 9, 16), every('top')), el((9, 9, 7), (14, 11, 12), every('pan'))])
    out[M + 'hooks_0.json'] = model(tex(hook='hook', blue='coat_blue', camel='coat_camel'), [el((0, 13, 15), (16, 14, 16), every('hook')),
        el((2, 2, 13), (7, 13, 15.5), every('blue')), el((9, 3, 13), (14, 13, 15.5), every('camel'))])
    out[M + 'hooks_1.json'] = model(tex(hook='hook'), [el((0, 13, 15), (16, 14, 16), every('hook')), el((4, 11, 13), (5, 13, 15), every('hook')), el((11, 11, 13), (12, 13, 15), every('hook'))])
    out[M + 'glasses_0.json'] = model(tex(g='glass'), [el((3, 0, 3), (6, 5, 6), every('g')), el((9, 0, 8), (12, 6, 11), every('g')), el((5, 0, 10), (8, 4, 13), every('g'))])
    # The club's paper, flat on the wall behind it (the wall is to the south of a fitting that faces north): a sheet a third of a
    # pixel thick, printed on its face, its edges the paper's own.
    def sheet(name, x0, y0, x1, y1):
        u0, v0, u1, v1 = x0, 16 - y1, x1, 16 - y0
        face = {'texture': '#p', 'uv': [u0, v0, u1, v1]}
        edge = {'texture': '#p', 'uv': [u0, v0, u0 + .3, v1]}
        return model(tex(p=name), [{'from': [x0, y0, 15.6], 'to': [x1, y1, 16], 'faces': {'north': face, 'south': face, 'east': edge, 'west': edge,
            'up': {'texture': '#p', 'uv': [u0, v0, u1, v0 + .3]}, 'down': {'texture': '#p', 'uv': [u0, v1 - .3, u1, v1]}}}])
    out[M + 'poster_0.json'] = sheet('poster', 2, 0, 14, 16)
    out[M + 'card_0.json'] = sheet('card', 2, 1, 14, 15)
    out[M + 'menu_0_v0.json'] = sheet('menu_0', 1.5, 1.5, 14.5, 14.5)
    for v in (1, 2, 3): out[M + 'menu_0_v%d.json' % v] = sheet('menu_%d' % v, 2, 3, 14, 13)
    # The dining room's things, and the broken ones each their own way (restaurant_models); what they replace goes.
    restaurant_models(out, M)
    for old in ('table_0', 'table_2', 'chair_3', 'speaker_1', 'panel_0', 'panel_1', 'partition_0', 'partition_1', 'crate_1', 'wall_0', 'wall_1', 'stage_edge_1'):
        out.pop(M + old + '.json', None)
    return out


FACING_Y = {'north': 0, 'east': 90, 'south': 180, 'west': 270}


def files():
    out = dict(models()); variants = {}
    for facing, y in FACING_Y.items():
        for kind in KINDS:
            for stage in range(4):
                for var in range(4):
                    v = {'model': NS + 'block/good_night_out/' + mname(kind, stage, var)}
                    if y: v['y'] = y
                    variants[f'facing={facing},kind={kind},stage={stage},var={var}'] = v
    for k, m in out.items():
        for e in m.get('elements', ()):
            assert e.get('rotation', {}).get('angle', 0) in (-45, -22.5, 0, 22.5, 45), k
    missing = {v['model'] for v in variants.values()} - {NS + 'block/' + k[len('models/block/'):-len('.json')] for k in out}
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

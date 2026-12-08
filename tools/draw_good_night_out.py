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
KINDS = ['table', 'chair', 'speaker', 'panel', 'partition', 'crate', 'wall', 'stage_edge', 'bar', 'coat', 'pans', 'hooks', 'glasses', 'poster', 'card']
STAGES = {'table': 3, 'chair': 4, 'speaker': 2, 'panel': 2, 'partition': 2, 'crate': 2, 'wall': 2, 'stage_edge': 2, 'bar': 1, 'coat': 1,
          'pans': 2, 'hooks': 2, 'glasses': 1, 'poster': 1, 'card': 1}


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


def textures():
    out = {'panel': panel_whole(), 'panel_splintered': panel_splintered(), 'speaker': speaker(False), 'speaker_broken': speaker(True),
           'speaker_side': grain('#5a4632', '#463624', '#6a5440', 'cabinet'), 'formica': formica(), 'leg': steel(),
           'seat': vinyl('#6a2a24', '#541e1a'), 'crate': crate(), 'plaster': plaster(), 'stud': grain('#b08a5a', '#8e6a40', '#c49c6a', 'stud'),
           'rubble': rubble(), 'splinters': splinters(), 'trim': trim(), 'bar_front': vinyl('#5a1e1e', '#3e1212'), 'bar_top': grain('#3a2414', '#2a180a', '#4a3020', 'bartop', False),
           'coat': wool('coat'), 'lining': lining(), 'pan': plain('#3a3a3e', '#26262a'), 'hook': steel(), 'coat_blue': plain('#2a3448', '#1e2636'),
           'coat_camel': plain('#a07a4a', '#86623a'), 'glass': glass(), 'stage_floor': grain('#2a1a10', '#1e1208', '#38241a', 'stage', False),
           'poster': poster(), 'card': card()}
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
    out[M + 'crate_0.json'] = model(tex(c='crate'), [el((1, 0, 1), (15, 7.5, 15), every('c')), el((1, 8, 1), (15, 15.5, 15), every('c'))])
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
    return out


FACING_Y = {'north': 0, 'east': 90, 'south': 180, 'west': 270}


def files():
    out = dict(models()); variants = {}
    for facing, y in FACING_Y.items():
        for kind in KINDS:
            for stage in range(4):
                v = {'model': NS + f'block/good_night_out/{kind}_{min(stage, STAGES[kind] - 1)}'}
                if y: v['y'] = y
                variants[f'facing={facing},kind={kind},stage={stage}'] = v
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

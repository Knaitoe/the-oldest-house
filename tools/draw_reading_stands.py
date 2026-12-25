"""0.4.164 (owner: "podiums like this need new textures suited to their vignettes"): the reading stands, drawn in code.

Six scenes kept their paper on a vanilla lectern standing on a table. Each now has a stand of its own (ReadingStandBlock,
a native lectern underneath), drawn here at Minecraft's own sixteen-pixel scale:

  program       Movie Night    Ray's printed program for *Teeth of Summer* on a little pine easel, a stack in front.
  scorecard     Costume Night  Hank's judge's card clipped to a board on a stand, the judge's pencil beside it.
  folded_note   Winter Lake    Bud's note, folded small and opened out on the stump under a stone, snow in its creases.
  ledger_rest   Winchester     the construction ledger open on a mahogany book rest with brass corners and a ribbon.
  script_stand  Ghosts         a black script stand whose desk lies where a lectern's top does, so the call sheet the
                               client draws (GhostsCallSheetRenderer) lies on it.
  trail_rack    Borrasca       the county's green leaflet box at the trailhead, a trail leaflet standing in its pocket.
  rental_log    The Lake House (0.4.830) the rental log open on the boathouse's counter: a stretch of that counter, and so
                               drawn with it by tools/draw_lake_landing.py.
  vault_register  Usher        (0.4.181) the vault register open on a black oak slope desk strapped in iron, its
                               columns of names and dates, a red wax seal at the foot of the last page.
  letter_stool  the old man's cabin  (0.4.832) a three-legged stool by his chair, his letter on it under a tin cup of tea.
  mailbox       We Used to Live Here  (0.4.833) an old enameled mailbox on its post, its flag up and its door hanging open, the
                               letter lying out on it; the plate with the name has been taken off its side.

Each face's texture is painted only where Minecraft's own automatic UV reads it, so every pixel is a native pixel.
The models face north (the reader stands to the north), as a lectern's do; the blockstate turns them.

Usage: python3 tools/draw_reading_stands.py [--check]
"""
from pathlib import Path
import json
import flicker
import random
import sys

from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / 'src/main/resources/assets/the_oldest_house'
NS = 'the_oldest_house'
KINDS = ('program', 'scorecard', 'folded_note', 'ledger_rest', 'script_stand', 'trail_rack', 'vault_register', 'floor_plan', 'letter_stool', 'mailbox')


def rng(name):
    return random.Random(164 + sum(map(ord, name)) * 11)


def grain(name, base, dark, light, along_y=False, density=.2):
    """Plain wood: a base colour with streaks of grain running along one axis."""
    im = Image.new('RGBA', (16, 16), base)
    d = ImageDraw.Draw(im)
    r = rng(name)
    for line in range(16):
        tone = dark if r.random() < .35 else (light if r.random() < .25 else None)
        if tone:
            for k in range(16):
                if r.random() < .7:
                    d.point((line, k) if along_y else (k, line), fill=tone)
    for _ in range(int(256 * density)):
        d.point((r.randrange(16), r.randrange(16)), fill=dark if r.random() < .5 else light)
    return im


def speckle(name, base, colours, count):
    im = Image.new('RGBA', (16, 16), base)
    d = ImageDraw.Draw(im)
    r = rng(name)
    for _ in range(count):
        d.point((r.randrange(16), r.randrange(16)), fill=r.choice(colours))
    return im


def text_lines(d, x0, x1, ys, colour, name, gap=.18):
    """Rows of printed or written words: short runs of pixels with gaps between them."""
    r = rng(name)
    for y in ys:
        x = x0
        while x <= x1:
            run = r.randint(1, 3)
            for k in range(run):
                if x + k <= x1:
                    d.point((x + k, y), fill=colour)
            x += run + 1 + (1 if r.random() < gap else 0)


def textures():
    t = {}
    # ---------------------------------------------------------------- Movie Night: the program on its easel
    t['pine'] = grain('pine', '#c9a46c', '#b28b55', '#d8b884', along_y=True)
    im = Image.new('RGBA', (16, 16), '#efe8d6')
    d = ImageDraw.Draw(im)
    # The card's face is read at x 3..12, y 1..13: a sea-blue band with a fin, the red title, the night's listing.
    d.rectangle((3, 1, 12, 4), fill='#2f6f9a')
    d.line((3, 4, 12, 4), fill='#4b8bb4')
    d.point((3, 2), fill='#4b8bb4'); d.point((11, 3), fill='#4b8bb4')
    for x, y in ((8, 2), (8, 3), (9, 3), (7, 3)):
        d.point((x, y), fill='#16263a')
    d.rectangle((3, 6, 12, 7), fill='#b8322a')
    for x in (4, 6, 7, 9, 11):
        d.point((x, 6), fill='#f3d9c6')
    text_lines(d, 4, 11, (9, 11), '#3a3530', 'program')
    d.point((4, 13), fill='#3a3530'); d.point((5, 13), fill='#3a3530'); d.point((10, 13), fill='#b8322a'); d.point((11, 13), fill='#b8322a')
    t['program_front'] = im
    im = Image.new('RGBA', (16, 16), '#e4dcc6')
    d = ImageDraw.Draw(im)
    text_lines(d, 4, 11, (4, 6, 8), '#b5ab93', 'program_back', gap=.4)
    t['program_back'] = im
    t['paper_edge'] = speckle('paper_edge', '#e9e2cf', ['#d9d0b8', '#f4eedf'], 30)
    im = Image.new('RGBA', (16, 16), '#e9e2cf')
    d = ImageDraw.Draw(im)
    # The stack's top is read at x 4..11, z 1..4 (rows 1..4): the top program's blue band and red title, as on the card.
    d.rectangle((4, 1, 11, 1), fill='#2f6f9a')
    d.point((7, 1), fill='#16263a')
    d.rectangle((4, 2, 11, 2), fill='#b8322a')
    text_lines(d, 5, 10, (3, 4), '#5a544c', 'program_top', gap=.4)
    t['program_top'] = im
    # ---------------------------------------------------------------- Costume Night: the judge's card
    t['masonite'] = speckle('masonite', '#7a5a3b', ['#6c4f33', '#87674a', '#5f452c'], 70)
    im = t['masonite'].copy()
    d = ImageDraw.Draw(im)
    # The sheet is read at x 3..12, y 1..13: pumpkin header, twelve entrants in two columns, the thirteenth circled.
    d.rectangle((4, 2, 11, 13), fill='#f1ecdf')
    d.rectangle((4, 2, 11, 3), fill='#d9792b')
    d.point((5, 2), fill='#f1ecdf'); d.point((7, 2), fill='#f1ecdf'); d.point((9, 2), fill='#f1ecdf')
    for row, y in enumerate((5, 7, 9, 11)):
        for x0 in (5, 9):
            d.point((x0, y), fill='#3b352f')
            d.line((x0 + 1, y, x0 + 2, y), fill='#8f877b')
            if (row + x0) % 3 == 0:
                d.point((x0 + 2, y - 1), fill='#2e4f9a')
    d.point((7, 13), fill='#a72a24'); d.point((8, 12), fill='#a72a24'); d.point((9, 13), fill='#a72a24'); d.point((8, 13), fill='#3b352f')
    t['clipboard_front'] = im
    t['clip'] = speckle('clip', '#b9bcbf', ['#9da1a5', '#d6d8da', '#8a8e92'], 60)
    im = Image.new('RGBA', (16, 16), '#e2b33a')
    d = ImageDraw.Draw(im)
    d.line((0, 0, 15, 0), fill='#c99a26')
    for x in range(3, 5):
        for y in range(16):
            d.point((x, y), fill='#e7a7a1')
    d.rectangle((9, 0, 10, 15), fill='#e9d3a8')
    d.point((10, 0), fill='#3a3330')
    t['pencil'] = im
    t['stand_dark'] = speckle('stand_dark', '#3b3430', ['#332c28', '#463e39'], 60)
    # ---------------------------------------------------------------- Winter Lake: the note under a stone
    im = Image.new('RGBA', (16, 16), '#ebe6da')
    d = ImageDraw.Draw(im)
    # Read at x 3..12, z 3..12 from above: blue rules and a red margin, the two fold creases, pencil, snow in the creases.
    for y in range(4, 13, 2):
        d.line((3, y, 12, y), fill='#b9c9dd')
    d.line((5, 3, 5, 12), fill='#d6a0a0')
    d.line((8, 3, 8, 12), fill='#cfc8b8')
    d.line((3, 8, 12, 8), fill='#cfc8b8')
    text_lines(d, 6, 11, (5, 7, 9, 11), '#5b5a63', 'note', gap=.35)
    for x, y in ((8, 4), (8, 10), (4, 8), (11, 8), (12, 12), (3, 3)):
        d.point((x, y), fill='#ffffff')
    t['note_top'] = im
    t['stone'] = speckle('stone', '#7d7d7a', ['#6b6b68', '#8f8f8b', '#5f605d', '#a0a09b'], 90)
    im = t['stone'].copy()
    d = ImageDraw.Draw(im)
    for x, y in ((10, 5), (11, 5), (11, 6), (10, 4)):
        d.point((x, y), fill='#f4f6f8')
    t['stone_top'] = im
    # ---------------------------------------------------------------- Winchester: the ledger on its book rest
    t['mahogany'] = grain('mahogany', '#6b2f22', '#57241a', '#7d3b2c')
    im = t['mahogany'].copy()
    d = ImageDraw.Draw(im)
    for x, y in ((0, 0), (15, 0), (0, 15), (15, 15), (1, 0), (0, 1), (14, 0), (15, 1), (0, 14), (1, 15), (15, 14), (14, 15)):
        d.point((x, y), fill='#c9a24b')
    d.line((0, 2, 15, 2), fill='#a8843a')
    t['mahogany_brass'] = im
    t['leather'] = speckle('leather', '#5e2420', ['#4f1d1a', '#6e2d27'], 70)
    im = Image.new('RGBA', (16, 16), '#e6dcc0')
    d = ImageDraw.Draw(im)
    # Read at x 2..13, z 3..13 from above: two pages either side of the spine, ruled columns of rooms and names.
    d.line((8, 3, 8, 13), fill='#a99b7a')
    d.line((7, 3, 7, 13), fill='#d3c8aa')
    for page in ((2, 6), (9, 13)):
        d.line((page[0] + 1, 3, page[0] + 1, 13), fill='#c49a8f')
        for y in range(4, 14, 2):
            d.line((page[0], y, page[1], y), fill='#cbbf9f')
        text_lines(d, page[0] + 2, page[1], range(4, 13, 2), '#4a3d33', 'ledger%d' % page[0], gap=.3)
    t['ledger_pages'] = im
    t['page_edge'] = speckle('page_edge', '#e2d6b6', ['#d2c5a2', '#ece3c8'], 40)
    t['ribbon'] = speckle('ribbon', '#9e1f22', ['#861a1c', '#b5292b'], 30)
    # ---------------------------------------------------------------- Ghosts: the script stand
    t['metal_black'] = speckle('metal_black', '#26272a', ['#1d1e20', '#323438', '#3c3e42'], 70)
    im = t['metal_black'].copy()
    d = ImageDraw.Draw(im)
    for x in range(2, 14, 3):
        d.line((x, 4, x, 14), fill='#1b1c1e')
    t['metal_desk'] = im
    # ---------------------------------------------------------------- Borrasca: the county's leaflet box
    t['county_green'] = grain('county_green', '#3f5a3a', '#344c30', '#4b6a45', along_y=True, density=.12)
    im = t['county_green'].copy()
    d = ImageDraw.Draw(im)
    # The pocket's front is read at x 3..12, y 11..15: a routed, cream-filled TRAILS across it.
    d.rectangle((3, 11, 12, 15), fill='#3f5a3a')
    for x in (4, 6, 8, 10, 11):
        d.point((x, 13), fill='#e1d7b5')
    d.point((4, 12), fill='#e1d7b5'); d.point((5, 12), fill='#e1d7b5'); d.point((8, 12), fill='#e1d7b5'); d.point((10, 14), fill='#e1d7b5')
    t['county_front'] = im
    t['county_roof'] = grain('county_roof', '#2f4529', '#26391f', '#3a5433', density=.1)
    im = Image.new('RGBA', (16, 16), '#ede4c8')
    d = ImageDraw.Draw(im)
    # Read at x 4..11, y 6..12: TRIPLE TREE over three pines growing out of one root, the dotted walk to Marker Two.
    d.rectangle((4, 6, 11, 7), fill='#3f5a3a')
    d.point((5, 6), fill='#ede4c8'); d.point((7, 6), fill='#ede4c8'); d.point((9, 6), fill='#ede4c8')
    for x in (5, 7, 9):
        d.point((x, 8), fill='#2f5a2a')
    d.line((4, 9, 10, 9), fill='#2f5a2a')
    d.point((6, 10), fill='#5b3a22'); d.point((7, 10), fill='#5b3a22'); d.point((8, 10), fill='#5b3a22')
    for x in (4, 6, 8):
        d.point((x, 12), fill='#8a6a3c')
    d.point((10, 12), fill='#a72a24'); d.point((11, 11), fill='#a72a24')
    t['leaflet_front'] = im
    t['leaflet_back'] = speckle('leaflet_back', '#e4dbbe', ['#d4c9a8'], 25)
    # ---------------------------------------------------------------- Usher: the vault register on its desk
    t['black_oak'] = grain('black_oak', '#2a211c', '#1f1814', '#382c25', along_y=True)
    im = t['black_oak'].copy()
    d = ImageDraw.Draw(im)
    # Iron straps where the post meets the plinth and the desk: rows 0..1 and 14..15, rivets on them.
    for y in (0, 1, 14, 15):
        d.line((0, y, 15, y), fill='#3d3f42' if y in (0, 15) else '#4d5054')
    for x in (2, 7, 13):
        d.point((x, 1), fill='#6d7175'); d.point((x, 14), fill='#6d7175')
    t['black_oak_iron'] = im
    t['iron'] = speckle('iron', '#45484c', ['#3a3d40', '#55595d', '#2f3134'], 70)
    t['vellum_edge'] = speckle('vellum_edge', '#d8ccab', ['#c7b994', '#e3d8bb', '#b8a983'], 40)
    t['register_cover'] = speckle('register_cover', '#2b302a', ['#232822', '#353b33', '#1d211c'], 70)
    im = Image.new('RGBA', (16, 16), '#ddd0ae')
    d = ImageDraw.Draw(im)
    # Read at x 2..13, z 3..13 from above: two pages either side of the gutter, a column of names and one of dates on
    # each, the ink browned with damp at the foot, a red wax seal under the last entry.
    d.line((8, 3, 8, 13), fill='#9c8d6a')
    d.line((7, 3, 7, 13), fill='#cbbd98')
    for page in ((2, 6), (9, 13)):
        d.line((page[0] + 3, 3, page[0] + 3, 13), fill='#c4b38c')
        text_lines(d, page[0], page[0] + 2, range(4, 13, 2), '#3a2c22', 'names%d' % page[0], gap=.25)
        text_lines(d, page[0] + 4, page[1], range(4, 13, 2), '#5a3e2a', 'dates%d' % page[0], gap=.4)
    for x, y in ((3, 12), (4, 13), (11, 13), (12, 12), (2, 13)):
        d.point((x, y), fill='#b9a57a')
    d.rectangle((11, 11, 12, 12), fill='#8e1d1a')
    d.point((12, 11), fill='#b23a2e')
    t['register_pages'] = im
    # ---------------------------------------------------------------- Mapping the Interior (0.4.202): the floor plan lies on the
    # kitchen table where he drew it, on graph paper, in pencil, with the pencil left on it.
    im = Image.new('RGBA', (16, 16), '#eef0ea')
    d = ImageDraw.Draw(im)
    for i in range(0, 16, 2):
        d.line((i, 0, i, 15), fill='#d4dde6'); d.line((0, i, 15, i), fill='#d4dde6')
    d.rectangle((2, 3, 13, 12), outline='#5a5a5e')
    d.line((7, 3, 7, 8), fill='#5a5a5e'); d.line((2, 8, 13, 8), fill='#5a5a5e'); d.line((9, 8, 9, 12), fill='#5a5a5e')
    for x, y in ((8, 5), (8, 6), (8, 7), (8, 9), (8, 10)):
        d.point((x, y), fill='#7a7a80')
    d.point((11, 14), fill='#5a5a5e'); d.point((12, 15), fill='#5a5a5e'); d.point((12, 13), fill='#5a5a5e')
    t['graph_plan'] = im
    # The old man's cabin (0.4.832): a three-legged elm stool worn pale in the middle, with the ring of a hot cup in it; a letter that has
    # been folded in four and written in a slow hand; and a tin cup, dented, a little tea left.
    seat = grain('stool_seat', (134, 98, 62, 255), (108, 76, 46, 255), (158, 120, 80, 255))
    d = ImageDraw.Draw(seat)
    r = rng('stool_worn')
    for y in range(3, 13):
        for x in range(3, 13):
            if (x - 7.5) ** 2 + (y - 7.5) ** 2 < 18 and r.random() < .5:
                d.point((x, y), fill=(166, 130, 90, 255))
    for x, y in ((3, 10), (4, 9), (5, 9), (6, 10), (6, 11), (5, 12), (4, 12), (3, 11)):
        d.point((x, y), fill=(96, 66, 40, 255))
    t['stool_seat'] = seat
    leg = grain('stool_leg', (112, 80, 50, 255), (88, 60, 36, 255), (134, 98, 62, 255), along_y=True)
    d = ImageDraw.Draw(leg)
    for x in range(16):
        d.point((x, 15), fill=(70, 48, 30, 255))
        if x % 2:
            d.point((x, 14), fill=(84, 58, 36, 255))
    t['stool_leg'] = leg
    letter = Image.new('RGBA', (16, 16), (226, 214, 184, 255))
    d = ImageDraw.Draw(letter)
    r = rng('letter_paper')
    for _ in range(26):
        d.point((r.randrange(16), r.randrange(16)), fill=(214, 200, 168, 255))
    d.line((7, 3, 7, 11), fill=(210, 195, 162, 255))
    d.line((4, 7, 10, 7), fill=(210, 195, 162, 255))
    ink = (122, 100, 88, 255)
    text_lines(d, 5, 10, (4, 6, 9), ink, 'letter_words')
    d.line((8, 11, 9, 11), fill=ink)
    for x, y in ((4, 3), (10, 11), (4, 11)):
        d.point((x, y), fill=(200, 183, 146, 255))
    t['letter_top'] = letter
    tin = speckle('tin', (150, 154, 158, 255), [(132, 136, 142, 255), (168, 172, 176, 255)], 46)
    d = ImageDraw.Draw(tin)
    d.line((0, 3, 15, 3), fill=(192, 196, 198, 255))
    d.line((0, 5, 15, 5), fill=(112, 116, 124, 255))
    d.point((11, 4), fill=(108, 112, 120, 255))
    t['tin'] = tin
    cup = Image.new('RGBA', (16, 16), (196, 200, 202, 255))
    d = ImageDraw.Draw(cup)
    d.rectangle((10, 10, 11, 11), fill=(92, 52, 26, 255))
    d.point((10, 10), fill=(122, 72, 36, 255))
    t['tin_cup_top'] = cup
    # We Used to Live Here (0.4.833): enamel gone yellow, rust along the seams and round the screws where the name was; the post is gray.
    white, dull, worn, rust, deep = (203, 198, 183, 255), (190, 184, 168, 255), (214, 210, 197, 255), (139, 86, 54, 255), (104, 62, 40, 255)
    side = speckle('mail_side', white, [dull, dull, worn], 60)
    d = ImageDraw.Draw(side)
    # Its sides are read at x 1..10 (east) and 5..14 (west), y 2..7: the seam along the foot, the pale place where a plate was.
    d.line((0, 2, 15, 2), fill=worn)
    d.line((0, 7, 15, 7), fill=dull)
    d.rectangle((5, 4, 10, 5), fill=(224, 221, 211, 255))
    for x in (4, 11):
        d.point((x, 4), fill=deep)
        d.point((x, 5), fill=rust)
    for x, y in ((1, 7), (2, 7), (3, 7), (7, 7), (8, 7), (12, 7), (13, 7), (14, 7), (2, 6), (13, 6), (12, 6), (11, 6)):
        d.point((x, y), fill=rust if (x + y) % 3 else deep)
    t['mail_side'] = side
    top = speckle('mail_top', worn, [white, white, dull], 60)
    d = ImageDraw.Draw(top)
    for x, y in ((5, 9), (6, 9), (10, 12), (9, 12), (10, 13)):
        d.point((x, y), fill=(176, 160, 134, 255))
    d.line((0, 5, 15, 5), fill=dull)
    t['mail_top'] = top
    t['mail_inside'] = speckle('mail_inside', (58, 54, 50, 255), [(48, 45, 42, 255), (70, 64, 58, 255), (92, 66, 48, 255)], 60)
    flap = speckle('mail_flap', dull, [white, (176, 169, 152, 255)], 50)
    d = ImageDraw.Draw(flap)
    # The door hangs open: its inner face is read at x 4..11, z 0..4.
    d.line((4, 0, 11, 0), fill=(168, 160, 142, 255))
    d.point((7, 0), fill=deep)
    d.point((8, 0), fill=rust)
    d.point((4, 4), fill=rust)
    d.point((11, 4), fill=rust)
    t['mail_flap'] = flap
    t['mail_flag'] = speckle('mail_flag', (164, 48, 40, 255), [(148, 40, 34, 255), (180, 62, 50, 255)], 70)
    post = grain('mail_post', (122, 113, 101, 255), (101, 92, 81, 255), (141, 132, 119, 255), along_y=True)
    d = ImageDraw.Draw(post)
    for x in range(16):
        d.point((x, 15), fill=(84, 78, 66, 255))
        if x % 3:
            d.point((x, 14), fill=(94, 88, 74, 255))
    t['mail_post'] = post
    letter = Image.new('RGBA', (16, 16), (234, 227, 208, 255))
    d = ImageDraw.Draw(letter)
    # The envelope is read at x 5..10, z 1..7: whoever stands before it has the stamp at the far right.
    d.line((5, 7, 10, 7), fill=(219, 210, 187, 255))
    d.rectangle((5, 6, 5, 6), fill=(150, 60, 50, 255))
    text_lines(d, 6, 9, (3, 4), (108, 96, 90, 255), 'mail_address', gap=.3)
    d.point((10, 1), fill=(214, 204, 180, 255))
    t['mail_letter'] = letter
    return t


def face(tex, frm, to, side):
    """A face whose UV is the one Minecraft would choose for this element, written out so nothing is left to chance."""
    x0, y0, z0 = frm
    x1, y1, z1 = to
    if side == 'north':
        uv = [16 - x1, 16 - y1, 16 - x0, 16 - y0]
    elif side == 'south':
        uv = [x0, 16 - y1, x1, 16 - y0]
    elif side == 'east':
        uv = [16 - z1, 16 - y1, 16 - z0, 16 - y0]
    elif side == 'west':
        uv = [z0, 16 - y1, z1, 16 - y0]
    elif side == 'up':
        uv = [x0, z0, x1, z1]
    else:
        uv = [x0, 16 - z1, x1, 16 - z0]
    return {'texture': '#' + tex, 'uv': [round(v, 3) for v in uv]}


def el(frm, to, faces, rotation=None):
    """faces: {'all': tex} with per-side overrides."""
    out = {}
    for side in ('north', 'south', 'east', 'west', 'up', 'down'):
        tex = faces.get(side, faces.get('all'))
        if tex:
            out[side] = face(tex, frm, to, side)
    e = {'from': list(frm), 'to': list(to), 'faces': out}
    if rotation:
        e['rotation'] = rotation
    return e


def tilt(angle, origin):
    return {'angle': angle, 'axis': 'x', 'origin': list(origin)}


def models():
    m = {}
    back = tilt(22.5, (8, 1.5, 6.3))
    strut = tilt(-22.5, (8, 0, 10.5))
    m['program'] = ({'pine': 'pine', 'front': 'program_front', 'back': 'program_back', 'edge': 'paper_edge', 'top': 'program_top'}, [
        el((2, 0, 5), (14, 1.5, 7), {'all': 'pine'}),
        el((3, 1.5, 6), (13, 15, 6.6), {'all': 'edge', 'north': 'front', 'south': 'back'}, back),
        el((7.5, 0, 10), (8.5, 6, 11), {'all': 'pine'}, strut),
        el((4, 0, 1), (12, 1, 4.5), {'all': 'edge', 'up': 'top'}),
    ])
    m['scorecard'] = ({'stand': 'stand_dark', 'board': 'masonite', 'front': 'clipboard_front', 'clip': 'clip', 'pencil': 'pencil'}, [
        el((3, 0, 5), (13, 1.5, 8), {'all': 'stand'}),
        el((3, 1.5, 6), (13, 15, 6.8), {'all': 'board', 'north': 'front'}, back),
        el((6, 13, 5.5), (10, 14.5, 6.1), {'all': 'clip'}, back),
        el((7.5, 0, 10), (8.5, 6, 11), {'all': 'stand'}, strut),
        el((3, 0, 2), (11, 1, 3), {'all': 'pencil'}),
    ])
    m['folded_note'] = ({'note': 'note_top', 'edge': 'paper_edge', 'stone': 'stone', 'snow': 'stone_top'}, [
        el((3, 0, 3), (13, 0.25, 13), {'all': 'edge', 'up': 'note'}),
        el((9, 0.25, 4), (13, 2, 7), {'all': 'stone'}),
        el((9.5, 2, 4.5), (12.5, 2.75, 6.5), {'all': 'stone', 'up': 'snow'}),
    ])
    rest = tilt(-22.5, (8, 4, 2))
    m['ledger_rest'] = ({'wood': 'mahogany', 'brass': 'mahogany_brass', 'leather': 'leather', 'pages': 'ledger_pages', 'edge': 'page_edge', 'ribbon': 'ribbon'}, [
        el((1, 0, 3), (15, 2, 14), {'all': 'brass', 'up': 'wood', 'down': 'wood'}),
        el((2, 2, 10), (14, 6.5, 13.5), {'all': 'wood'}),
        el((1, 2, 2), (15, 4, 15), {'all': 'brass', 'up': 'wood'}, rest),
        el((1.5, 4, 2.5), (14.5, 4.5, 14.5), {'all': 'leather'}, rest),
        el((2, 4.5, 3), (14, 5.5, 14), {'all': 'edge', 'up': 'pages'}, rest),
        el((1, 4, 2), (15, 5.25, 2.75), {'all': 'brass'}, rest),
        el((7.5, 1.5, 1.6), (8.5, 4, 1.7), {'all': 'ribbon'}),
    ])
    desk = tilt(-22.5, (8, 8, 8))
    m['script_stand'] = ({'metal': 'metal_black', 'desk': 'metal_desk'}, [
        el((4, 0, 4), (12, 1, 12), {'all': 'metal'}),
        el((7.5, 1, 7.5), (8.5, 12, 8.5), {'all': 'metal'}),
        el((7, 12, 7), (9, 14.5, 9), {'all': 'metal'}),
        el((1.5, 15, 3.5), (14.5, 16, 15.5), {'all': 'metal', 'up': 'desk'}, desk),
        el((1.5, 16, 3.5), (14.5, 17, 4.25), {'all': 'metal'}, desk),
    ])
    m['trail_rack'] = ({'green': 'county_green', 'front': 'county_front', 'roof': 'county_roof', 'leaflet': 'leaflet_front', 'back': 'leaflet_back'}, [
        el((3, 0, 6), (13, 9, 11), {'all': 'green'}),
        el((3, 0, 4.5), (13, 5, 6), {'all': 'green', 'north': 'front'}),
        el((4, 3, 5), (12, 10, 5.4), {'all': 'back', 'north': 'leaflet'}),
        el((4.5, 4, 5.5), (11.5, 11, 5.9), {'all': 'back', 'north': 'leaflet'}),
        el((2.5, 9, 5.5), (13.5, 10, 11.5), {'all': 'roof'}),
    ])
    slope = tilt(-22.5, (8, 12, 8))
    m['vault_register'] = ({'oak': 'black_oak', 'strapped': 'black_oak_iron', 'iron': 'iron', 'cover': 'register_cover', 'pages': 'register_pages', 'edge': 'vellum_edge'}, [
        el((3, 0, 4), (13, 2, 12), {'all': 'iron', 'up': 'oak'}),
        el((5, 2, 6), (11, 11, 10), {'all': 'strapped', 'up': 'oak', 'down': 'oak'}),
        el((1, 11, 2), (15, 13, 15), {'all': 'oak'}, slope),
        el((1.5, 13, 2.5), (14.5, 13.5, 14.5), {'all': 'cover'}, slope),
        el((2, 13.5, 3), (14, 14.5, 14), {'all': 'edge', 'up': 'pages'}, slope),
        el((1, 13, 2), (15, 14.25, 2.75), {'all': 'iron'}, slope),
    ])
    # Mapping (0.4.202, owner: "unnaturally placed podium"): no podium. The floor plan lies on the west half of the kitchen table,
    # which this block is; the table's other half is the boys' house's own piece beside it.
    table = 'the_oldest_house:block/tract_house/map_table'
    els = [el((0, 14, 1), (16, 16, 15), {'all': 'table'})]
    els += [el((1, 12, 2), (16, 14, 3), {'all': 'table'}), el((1, 12, 13), (16, 14, 14), {'all': 'table'}), el((1, 12, 3), (2, 14, 13), {'all': 'table'})]
    for z in (2, 12.5):
        els += [el((1.5, 0, z), (3, 2, z + 1.5), {'all': 'table'}), el((1.75, 2, z + .25), (2.75, 9, z + 1.25), {'all': 'table'}),
                el((1.5, 9, z), (3, 12, z + 1.5), {'all': 'table'})]
    els += [el((2, 16, 2.5), (14, 16.2, 13.5), {'all': 'edge', 'up': 'plan'}), el((10, 16.2, 10), (15, 16.8, 10.6), {'all': 'pencil'})]
    m['floor_plan'] = ({'table': table, 'plan': 'graph_plan', 'edge': 'paper_edge', 'pencil': 'pencil'}, els)
    # Its front, the side the letter is read from, is north. The seat is cut at the corners; the sheet lies a little crooked on it.
    crooked = {'angle': 22.5, 'axis': 'y', 'origin': [7.5, 10, 7.5]}
    m['letter_stool'] = ({'seat': 'stool_seat', 'leg': 'stool_leg', 'letter': 'letter_top', 'edge': 'paper_edge', 'tin': 'tin', 'tea': 'tin_cup_top'}, [
        el((3, 8, 2), (13, 10, 14), {'all': 'seat'}),
        el((2, 8, 3), (3, 10, 13), {'all': 'seat'}),
        el((13, 8, 3), (14, 10, 13), {'all': 'seat'}),
        el((3.5, 0, 3.5), (5.5, 8, 5.5), {'all': 'leg'}),
        el((10.5, 0, 3.5), (12.5, 8, 5.5), {'all': 'leg'}),
        el((7, 0, 11), (9, 8, 13), {'all': 'leg'}),
        el((5.5, 3, 4), (10.5, 4, 5), {'all': 'leg'}),
        el((7.5, 3, 5), (8.5, 4, 11), {'all': 'leg'}),
        el((4, 10, 3), (11, 10.25, 12), {'all': 'edge', 'up': 'letter'}, crooked),
        el((9, 10.25, 9), (13, 13.25, 13), {'all': 'tin', 'up': 'tea'}),
        el((13, 11, 10.5), (14, 12.5, 11.5), {'all': 'tin'}),
    ])
    # The letter is read from the north, over the open door. Walls a pixel thick, dark on the inside; the top is narrower than the box.
    m['mailbox'] = ({'side': 'mail_side', 'top': 'mail_top', 'inside': 'mail_inside', 'flap': 'mail_flap', 'flag': 'mail_flag', 'post': 'mail_post', 'letter': 'mail_letter', 'edge': 'paper_edge'}, [
        el((6.5, 0, 8), (9.5, 7, 11), {'all': 'post'}),
        el((5, 7, 6), (11, 8, 14), {'all': 'post'}),
        el((4, 8, 5), (12, 9, 15), {'all': 'side', 'up': 'inside'}),
        el((4, 9, 5), (5, 14, 15), {'all': 'side', 'east': 'inside', 'up': 'top'}),
        el((11, 9, 5), (12, 14, 15), {'all': 'side', 'west': 'inside', 'up': 'top'}),
        el((5, 14, 5), (11, 15, 15), {'all': 'side', 'up': 'top', 'down': 'inside'}),
        el((5, 9, 14), (11, 14, 15), {'all': 'side', 'north': 'inside'}),
        el((4, 8, 0), (12, 9, 5), {'all': 'side', 'up': 'flap'}),
        el((5, 9, 1), (11, 9.25, 8), {'all': 'edge', 'up': 'letter'}),
        el((12, 9, 7), (12.5, 15, 8), {'all': 'flag'}),
        el((12, 13, 8), (12.5, 15, 11), {'all': 'flag'}),
    ])
    return m


def outputs():
    """Every file this tool writes, as bytes, keyed by its path under the assets folder."""
    import io
    out = {}
    for name, im in textures().items():
        buf = io.BytesIO()
        im.save(buf, 'PNG')
        out['textures/block/reading_stand/%s.png' % name] = buf.getvalue()
    variants = {}
    for kind, (keys, elements) in models().items():
        tex = {k: v if ':' in v else '%s:block/reading_stand/%s' % (NS, v) for k, v in keys.items()}
        tex['particle'] = tex[next(iter(keys))]
        model = {'render_type': 'minecraft:cutout', 'ambientocclusion': False, 'textures': tex, 'elements': elements}
        out['models/block/reading_stand_%s.json' % kind] = (flicker.dumps(model, indent=2) + '\n').encode()
        for facing, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270)):
            v = {'model': '%s:block/reading_stand_%s' % (NS, kind)}
            if y:
                v['y'] = y
            variants['facing=%s,kind=%s' % (facing, kind)] = v
    for facing, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270)):
        variants['facing=%s,kind=rental_log' % facing] = {'model': '%s:block/lake_landing/rental_log' % NS, **({'y': y} if y else {})}
    out['blockstates/reading_stand.json'] = (flicker.dumps({'variants': variants}, indent=2) + '\n').encode()
    return out


def main():
    check = '--check' in sys.argv
    stale = []
    for rel, data in outputs().items():
        path = ASSETS / rel
        if check:
            if not path.is_file() or (path.read_bytes() != data if not rel.endswith('.png') else Image.open(path).convert('RGBA').tobytes() != Image.open(__import__('io').BytesIO(data)).convert('RGBA').tobytes()):
                stale.append(rel)
            continue
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_bytes(data)
    if stale:
        raise SystemExit('reading stand assets differ from tools/draw_reading_stands.py: ' + ', '.join(stale))


if __name__ == '__main__':
    main()

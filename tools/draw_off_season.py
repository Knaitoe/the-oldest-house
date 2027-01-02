"""0.4.814, Off Season (docs/OFF_SEASON_0_4_814.md): Gull House, a guesthouse on the sea front out of season. Its fittings
(OffSeasonBlock), drawn facing north, its own materials, its doors, and the whistle. Nothing here is drawn from another place's pictures.

Fittings (off_season_fitting, kind and stage):
- BED: a painted iron bed on the house's own ticking, its head with the pillow and its foot, made up under a white counterpane with a
  blue band (0 head, 1 foot), and stripped to the ticking (2 head, 3 foot). The head's facing points to the foot.
- NIGHTSTAND: the bedside table with its brass oil lamp (0), a glass of milk beside the lamp (1), the glass empty and filmed (2),
  the glass knocked over on its side, the milk run across the top and over the edge (3).
- DRESSER: a painted chest of drawers, shut (0) and its top drawer out (1).
- WASHSTAND: the pine stand, marble top and tiled splashback, the jug in the basin, a soap dish, a towel over the side rail.
- SHEET: a sheet heaped on the floor, pulled off the spare bed in the night.
- HALL_TABLE: the hall's table, bare (0), with the last lodger's diary (1), with the bill folded in an envelope (2, the account), with
  the house's register open and the brass bell (3).
- WINDOW: a sash window cell, the lower sash shut with its net (0) or pushed up open (1); the upper sash (2), with the lower raised
  in front of it (3). PENDANT: a frosted shade on a flex. WARDROBE and COAT_STAND: two high, foot (0) and top (1).
- CHAIR: bentwood, bare (0) or with a coat over it (1). RUG: a rag rug three long, west end, middle, east end (0-2). GRATE: the
  bedroom fireplace (0) and the shelf's things above it (1). PICTURE: a sea watercolor, the terms card, the fire notice, the tide
  table (0-3). MIRROR, BAROMETER, LAVENDER (a jug of dried sea lavender on a little table), WET_SAND (a decal on the boards).

Materials (off_season_<name>, each in several pictures the game picks among by position, the plain one most): the bedrooms' paper, the
hall's paper, the dado, the boards, the hall's lino, the ceiling, the corridor runner; outside, the render, the roof slate, the sea
wall, the shingle, the sand, and the view from the window: the night sky, the horizon, the far sea and the surf (animated). Stairs:
the hall's carpeted treads and the slate roof. Doors: the two guest rooms' (numbered), the front door and the back door.

Writes the models and block states and the whistle's item model. --check verifies everything; --sheet PATH writes a contact sheet.
"""
from pathlib import Path
import argparse
import json
import math
import random
import flicker
from PIL import Image
import draw_cold_room_art as cold
import looks
import tile_marks
from redrawn import art

ROOT = Path(__file__).resolve().parents[1]
A = ROOT / 'src/main/resources/assets/the_oldest_house'
NS = 'the_oldest_house:'
P = NS + 'block/off_season/'
new, fill, dot, line, frame, shade = cold.new, cold.fill, cold.dot, cold.line, cold.frame, cold.shade
PAINT, COUNTERPANE, BAND, CHINA = '#e4e0d4', '#eeebe2', '#4a6a8e', '#f2f0ea'


# ------------------------------------------------------------------------------------------------ textures
def paint_iron():
    # The bed's iron, painted white long ago and chipped to the black at the joints.
    im = new(PAINT, 81401, 3); rnd = random.Random(81402)
    for _ in range(7):
        dot(im, rnd.randrange(16), rnd.randrange(16), '#3a3a3e')
    for i in range(16):
        dot(im, i, 0, '#f4f2ea'); dot(im, 0, i, '#f4f2ea')
    return im


def counterpane():
    # A white honeycomb counterpane with a blue band near its edge.
    im = new(COUNTERPANE, 81403, 2)
    for y in range(1, 16, 3):
        for x in range((y // 3) % 2, 16, 2):
            dot(im, x, y, '#dcd8cc')
    for x in range(16):
        dot(im, x, 12, BAND); dot(im, x, 13, shade(BAND, 18))
    return im


def pillow():
    im = new('#f0ede4', 81404, 2)
    frame(im, '#f8f6f0', '#d0ccc0')
    for x in range(3, 13):
        dot(im, x, 8, '#dedad0')
    return im


def bare_pillow():
    # The pillow out of its slip: the same striped ticking as the mattress, a little yellowed.
    im = new('#cfc8b0', 81405, 2)
    for x in range(1, 16, 3):
        for y in range(16):
            dot(im, x, y, '#8e8a8a')
    frame(im, '#d8d2bc', '#a8a290')
    return im


def milk():
    im = new('#f4f2ec', 81406, 1)
    for y in range(16):
        dot(im, 0, y, '#ffffff'); dot(im, 15, y, '#d8d6d0')
    for x in range(16):
        dot(im, x, 0, '#fafaf6')
    return im


def empty_glass():
    # The glass drained: clear, with a white film dried down its sides.
    im = new('#c8d4d6', 81407, 2)
    for y in range(4, 16):
        for x in range(16):
            if random.Random(81408 + x * 17 + y).random() < .35:
                dot(im, x, y, '#eceae4')
    for y in range(16):
        dot(im, 0, y, '#e6eeef')
    return im


def painted_wood(seed):
    im = new('#d6ccb4', seed, 3)
    rnd = random.Random(seed + 1)
    for _ in range(3):
        y = rnd.randrange(16)
        for x in range(16):
            if rnd.random() < .6:
                dot(im, x, y, '#c8bea6')
    return im


def dresser_front():
    # Three painted drawers, each with two brass knobs.
    im = painted_wood(81409)
    for y0 in (1, 6, 11):
        for x in range(1, 15):
            dot(im, x, y0, '#e4dcc6'); dot(im, x, y0 + 3, '#a89e86')
        dot(im, 4, y0 + 2, '#b09a52'); dot(im, 11, y0 + 2, '#b09a52')
    return im


def marble():
    im = new('#e6e4e0', 81410, 2); rnd = random.Random(81411)
    x, y = 0, rnd.randrange(16)
    for _ in range(24):
        dot(im, x, y, '#b8b6b4'); x += 1; y = max(0, min(15, y + rnd.choice((-1, 0, 1))))
        if x > 15:
            x, y = 0, rnd.randrange(16)
    return im


def china():
    # The jug and basin: white china with a blue band.
    im = new(CHINA, 81412, 1)
    for x in range(16):
        dot(im, x, 2, BAND); dot(im, x, 3, BAND)
    return im


def heap():
    # A sheet thrown down, its folds in long shadows.
    im = new('#e8e4da', 81413, 3)
    for y, x0, x1 in ((2, 2, 13), (5, 0, 10), (8, 4, 16), (11, 1, 12), (14, 6, 15)):
        for x in range(x0, x1):
            dot(im, x, y, '#c8c4b8'); dot(im, x, y - 1, '#f4f2ec')
    return im


def diary():
    # The last lodger's diary: a brown cloth notebook gone soft at the corners, a pencil in its spine.
    im = new('#5a4230', 81414, 3)
    frame(im, '#6a5240', '#3a2a1e')
    for y in range(16):
        dot(im, 2, y, '#3a2a1e')
    for x in range(5, 13):
        dot(im, x, 5, '#7a6250')
    return im


def envelope():
    im = new('#ece4d0', 81415, 2)
    line(im, 0, 0, 8, 7, '#c8bea6'); line(im, 15, 0, 8, 7, '#c8bea6')
    frame(im, '#f4eedc', '#c0b69c')
    for x in range(4, 12):
        dot(im, x, 11, '#5a5a6a')
    return im


def whistle():
    # The item: a little bronze tube, green with sea-bloom, its mouthpiece at one end and the cut letters along it.
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for i in range(3, 13):
        x, y = i, 15 - i
        dot(im, x, y, '#8a6a32'); dot(im, x + 1, y, '#a8843e'); dot(im, x, y - 1, '#6a4e22')
        if i % 3 == 0:
            dot(im, x + 1, y, '#5e8a6a')
    dot(im, 2, 13, '#4a3618'); dot(im, 3, 13, '#4a3618'); dot(im, 2, 12, '#4a3618')
    dot(im, 13, 3, '#c8a050'); dot(im, 13, 2, '#8a6a32'); dot(im, 14, 2, '#8a6a32')
    for x, y in ((6, 9), (8, 7), (10, 5)):
        dot(im, x, y, '#3a2a10')
    return im


def wdot(im, x, y, colour, a=255):
    # A dot that wraps round the tile, so a motif cut by the edge carries on in the next block.
    dot(im, x % 16, y % 16, colour, a)


def mix(c1, c2, t):
    a, b = cold.rgb(c1), cold.rgb(c2)
    return '#%02x%02x%02x' % tuple(round(a[i] + (b[i] - a[i]) * t) for i in range(3))


def ticking():
    # The guesthouse's own mattress ticking: unbleached drill with paired brown stripes and a thin fawn one between, two tufts.
    im = new('#dcd6c4', 81420, 2)
    for x in range(16):
        for y in range(16):
            if x in (1, 2, 9, 10):
                dot(im, x, y, '#7a5e48' if (x + y) % 5 else '#6e5440')
            elif x in (5, 13):
                dot(im, x, y, '#b0a084')
    for x, y in ((4, 4), (12, 12)):
        dot(im, x, y, '#a89c84'); dot(im, x, y + 1, '#c8c0aa')
    return im


def stain_ticking():
    # The mattress stripped bare: the house's ticking, and a faint long stain where someone has lain.
    im = ticking(); px = im.load()
    for y in range(3, 14):
        for x in range(5, 11):
            r, g, b, a = px[x, y]; px[x, y] = (int(r * .9), int(g * .88), int(b * .8), a)
    return im


# ------------------------------------------------------------------------------------------------ the house's materials
# 0.4.843: every material had two to four pictures laid nearly as often one as another, and each had one strong mark (a worn disc, a ring, a
# crack from edge to edge, a pale box) at one place, so that the marks stood in rows. The one laid most is plain now; the marks lie on further
# pictures that turn up here and there, each of another shape and at another place, over the same ground, pattern and joints.
def marked(im, at, rows, tones):
    # A mark laid over a copy of the tile, as tile_marks.drawn does it: a number darkens or lightens what is there, a color replaces it.
    return tile_marks.drawn(im, at, rows, {k: t if isinstance(t, int) else cold.rgb(t) for k, t in tones.items()})


# Paper and paint rubbed by shoulders, cases and years: uneven patches, a shade darker or paler.
RUBS = (('    ---  ', ' ------- ', '---------', ' ------  ', '   ----- ', '      -  '), ('  --     ', ' -----   ', '-------- ', '  -------', '    ---- '))
NAIL = ('n', '-'), {'n': -112, '-': -26}
SHELL = ('..SsS..', '.sSsSs.', 'SsSsSsS', '.sSsSs.', '..ddd..')


def paper(v):
    # The rooms' and corridor's paper: a faded shell-and-ribbon stripe on cream, from about 1900. 0 plain; 1 the damp coming through as a few
    # brown freckles; 2 a little of it torn off; 3 a nail hole where a picture hung. 0.4.843: the shell is a scallop; it had come out as a cross.
    im = new('#e2dcc8', 81500, 2)
    for y in range(16):
        for x0 in (3, 11):
            dot(im, x0, y, '#c8bea4')
            dot(im, x0 + (1 if (y // 2) % 2 == 0 else -1), y, '#d6ccb2')
    for sx, sy in ((4, 1), (12, 9)):
        for dy, row in enumerate(SHELL):
            for dx, sign in enumerate(row):
                if sign != '.':
                    wdot(im, sx + dx, sy + dy, {'s': '#cebbaa', 'S': '#dbcebc', 'd': '#bea996'}[sign])
    if v == 1:
        return marked(im, (4, 8), ('  .     ', '     -  ', ' .-     ', '    .  .', '.    -  ', '   .    '), {'.': '#d6cab0', '-': '#c9b897'})
    if v == 2:
        return marked(im, (6, 6), ('  ww ', ' wpp ', 'wpp- ', ' p-  ', ' -   '), {'w': '#efeadb', 'p': '#cfc7b4', '-': '#b9ae98'})
    return marked(im, (8, 7), *NAIL) if v == 3 else im


def hall_paper(v):
    # The hall's own paper, heavier than the bedrooms': a raised trellis of diamonds on stone, painted over, a bud in each diamond.
    # 0 plain; 1 and 2 rubbed darker where coats and cases go by; 3 a nail hole.
    im = new('#cdcab2', 81520, 2)
    for y in range(16):
        for x in range(16):
            if (x + y) % 8 == 0 or (x - y) % 8 == 0:
                dot(im, x, y, '#a4ab90')
            elif (x + y) % 8 == 1 or (x - y) % 8 == 7:
                dot(im, x, y, '#dad8c2')
    for x, y in ((4, 0), (0, 4), (12, 0), (8, 4), (4, 8), (12, 8), (0, 12), (8, 12)):
        dot(im, x, y, '#a89676')
    if v in (1, 2):
        return marked(im, ((3, 6), (4, 3))[v - 1], RUBS[v - 1], {'-': -8})
    return marked(im, (10, 6), *NAIL) if v == 3 else im


def dado(v):
    # The painted tongue-and-groove below the rail, the bottom row of every wall in the hall and the corridor: boards four wide in
    # deep gloss, the rail along the top and the skirting along the foot. 1 and 2 chipped to the undercoat; 3 kicked along the skirting.
    im = new('#5c6c56', 81540, 2)
    for y in range(3, 13):
        for x in (3, 7, 11, 15):
            dot(im, x, y, '#44503e'); dot(im, (x + 1) % 16, y, '#6c7c64')
    for x in range(16):
        dot(im, x, 0, '#7a8a70'); dot(im, x, 1, '#64745c'); dot(im, x, 2, '#36402f')
        dot(im, x, 12, '#36402f'); dot(im, x, 13, '#6e7e66')
        dot(im, x, 14, '#4a5844'); dot(im, x, 15, '#3a4636')
    if v == 1:
        return marked(im, (5, 5), ('c ', 'c ', '-c', ' -'), {'c': '#a6ab8c', '-': -16})
    if v == 2:
        return marked(im, (9, 0), ('ccc ', ' -cc'), {'c': '#a6ab8c', '-': -16})
    return marked(im, (4, 13), ('  --.  ', '.--    '), {'-': 26, '.': 13}) if v == 3 else im


# How much each floorboard and each slate is lighter or darker than the rest, the same in every look, for it runs on into the next block.
BOARD_TONES = (3, -4, 5, -2)
# By look which boards end in it, and where: a board is longer than a block, so most looks have no end.
BOARD_ENDS = ({}, {}, {1: 4}, {2: 11}, {0: 13}, {3: 2, 1: 10}, {}, {0: 6})
# By look where sand lies in a joint between two boards: the row, how far along, how long.
SAND_IN = {6: ((7, 5, 3), (11, 11, 2)), 7: ((3, 9, 4),)}


def boards(v):
    # Scrubbed deal boards, pale and dry from the salt air, four to a block running east and west, sand in some of the joints. 0.4.843: every
    # joint had been broken into dashes by the sand, and most boards ended in every block, between two nails.
    im = new('#c6b28c', 81560, 1); rnd = random.Random(81570 + v)
    for b, k in enumerate(BOARD_TONES):
        for x in range(16):
            for y in range(b * 4, b * 4 + 3):
                dot(im, x, y, shade(im.getpixel((x, y)), k))
            dot(im, x, b * 4 + 3, '#8c7856')
    tile_marks.grain(im, rnd, 12, [n for n in range(16) if n % 4 != 3], (-9, 5), across=True)
    for b, at in BOARD_ENDS[v].items():
        tile_marks.end(im, (b * 4, b * 4 + 2), at, -36, -44, across=True)
    for y, x0, long in SAND_IN.get(v, ()):
        for x in range(x0, x0 + long):
            dot(im, x, y, '#b5a27c' if x in (x0, x0 + long - 1) else '#c9b991')
    return im


# Where the print is worn off the linoleum, by look: thinnest in the middle and gone over into the whole print on every side.
WORN = {1: ((2, 3), ('     --    ', '  ------   ', ' --====--- ', '  --====-- ', '   --==--  ', '  ------   ', '    --     ')),
        3: ((4, 5), ('  ---     ', ' --==--   ', '---===--- ', '  --====--', '   -----  ', '     --   '))}


def lino(v):
    # The hall's linoleum: a printed tile of brick and stone squares, each with a dot, ringed in a thin dark line. 0 plain; 1 and 3 the print
    # worn paler; 2 a small tear. 0.4.843: a pale disc had filled near every second block, a black tear across half of them, and the print's
    # own colors stood out harder than anything else in the house.
    im = new('#c4b08a', 81580, 1); print_ = random.Random(81581)
    for y in range(16):
        for x in range(16):
            cell = (x // 4 + y // 4) % 2
            if x % 4 == 0 or y % 4 == 0:
                dot(im, x, y, '#705d4b')
            elif cell:
                dot(im, x, y, shade('#8f6249', print_.randint(-2, 2)))
            if x % 4 == 2 and y % 4 == 2:
                dot(im, x, y, '#6f6d59' if cell else '#a88a68')
    if v in WORN:
        (x0, y0), rows = WORN[v]
        for dy, row in enumerate(rows):
            for dx, sign in enumerate(row):
                if sign != ' ':
                    looks.tint(im, x0 + dx, y0 + dy, '#bda787', .22 if sign == '-' else .4)
    if v == 2:
        return marked(im, (6, 6), (' -     ', ' =-    ', '  ==l  ', '   -=- ', '    ll '), {'-': '#5f4f42', '=': '#4a3d33', 'l': '#cdbb97'})
    return im


def ceiling(v):
    # Lime-washed plaster, laid in all four turns. 0 plain; 1 a hairline crack; 2 where a leak upstairs came through long ago, dried to an
    # uneven stain, darkest at its rim.
    im = new('#e6e4da', 81600, 2)
    if v == 1:
        return marked(im, (3, 4), ('--        ', '  --      ', '    -     ', '    -  -- ', '     --   '), {'-': -30})
    if v == 2:
        return marked(im, (2, 3), ('     .--    ', '  ,-...,-   ', ' ,......--  ', ' .......,-  ', '.......-    ', ',.....-- ,  ', '--...,-     ', '  ---,      '),
                      {'.': '#e1dccb', ',': '#dbd3ba', '-': '#d2c8a9'})
    return im


def runner(v):
    # The corridor's runner, narrow, laid east to west: a border down both long sides, a small diamond in the field, trodden paler down the
    # middle. 1 a diamond worn thin; 2 a dark spill, dried in.
    im = new('#844840', 81620, 2)
    for x in range(16):
        for y, c in ((0, '#3a2622'), (1, '#b49a66'), (2, '#3a2622'), (13, '#3a2622'), (14, '#b49a66'), (15, '#3a2622')):
            dot(im, x, y, c)
        for y in range(6, 10):
            dot(im, x, y, shade(im.getpixel((x, y)), 7))
    for cx in (3, 11):
        for dx, dy in ((0, -2), (-1, -1), (1, -1), (-2, 0), (2, 0), (-1, 1), (1, 1), (0, 2)):
            dot(im, cx + dx, 7 + dy + (cx == 11), '#a86a5a')
        dot(im, cx, 7 + (cx == 11), '#5e2c26')
    if v == 1:
        return marked(im, (7, 5), ('   --  ', ' ----- ', '-------', ' ------', '  ---- ', '   -   '), {'-': 12})
    if v == 2:
        return marked(im, (3, 4), ('  ..   ', ' .--.  ', '.----. ', ' .---. ', '  .. . '), {'.': -14, '-': -30})
    return im


def render(v):
    # Outside: the house's painted render. 0 plain; 1 and 4 a hairline crack; 2 a place made good in a whiter mix; 3 rust run from a nail.
    # 0.4.843: a dashed line had lain along the foot of every block of it, and crack, box and rust hung in rows four high in the way in.
    im = new('#d6d0c0', 81640, 3)
    if v == 1:
        return marked(im, (6, 2), ('.    ', '-    ', ' =   ', ' =-  ', '  =  ', '  =  ', ' ==  ', ' -   ', ' .   '), {'.': -14, '-': -26, '=': -42})
    if v == 2:
        return marked(im, (3, 5), RUBS[0], {'-': 6})
    if v == 3:
        return marked(im, (9, 3), ('n  ', 'r- ', 'r  ', '=- ', '-= ', ' - ', ' . '), {'n': '#5a4a3c', 'r': '#b08a6e', '=': '#bd9f86', '-': '#c9b7a2', '.': '#d0c6b4'})
    if v == 4:
        return marked(im, (3, 9), ('     --.', '  -==   ', '.-      '), {'.': -14, '-': -26, '=': -42})
    return im


# The slates of the roof, four courses to a block: where each course is jointed, and how light each slate is. The last of a course runs on
# into the next block. Every look has them alike.
SLATES = (((1, 7, 12), (3, -5, 1)), ((4, 10, 15), (-3, 4, -6)), ((2, 8, 13), (5, -2, -4)), ((5, 11, 0), (0, -6, 3)))


def slate(v):
    # The roof: blue-gray slates in courses, each a little different, a patch of lichen in 1 and a spot of it in 2.
    im = new('#4a5058', 81660, 2)
    for row, (joints, tones) in enumerate(SLATES):
        y0 = row * 4
        for x in range(16):
            own = max((j for j in joints if j <= x), default=max(joints))
            for y in range(y0, y0 + 3):
                dot(im, x, y, '#383c44' if x in joints else shade(im.getpixel((x, y)), tones[joints.index(own)] + (14 if y == y0 else 0)))
            dot(im, x, y0 + 3, '#2e3238')
    if v == 1:
        return marked(im, (3, 4), ('  -g  ', ' -gg- ', '  --g-', '      ', '  -g- '), {'g': '#70745a', '-': '#5a5f58'})
    if v == 2:
        return marked(im, (9, 12), (' -', 'g-'), {'g': '#70745a', '-': '#5a5f58'})
    return im


def sea_wall(v):
    # The sea wall under the house: dressed granite in courses, mortar gone dark. 1 weed grown out of a joint; 2 barnacles close over one.
    im = new('#7e7c74', 81680, 4)
    for i, (x, y) in enumerate(tile_marks.strewn(random.Random(81690), 16, 2.6)):
        dot(im, x, y, ('#8c8a82', '#706e66', '#868074')[i % 3])
    for x in range(16):
        dot(im, x, 7, '#4a4a46'); dot(im, x, 15, '#4a4a46'); dot(im, x, 0, '#908e86'); dot(im, x, 8, '#908e86')
    for y in range(0, 7):
        dot(im, 4, y, '#4a4a46')
    for y in range(8, 15):
        dot(im, 12, y, '#4a4a46')
    if v == 1:
        return marked(im, (2, 9), ('    d       ', '  ddgd  d   ', ' dgdgddgdd  ', '   ddggdgdd ', '     dd ddd ', '      d  d  '), {'d': '#5a5e4c', 'g': '#666a50'})
    if v == 2:
        return marked(im, (3, 10), ('     w  ', '  w  -  ', '  -w  w ', ' w -w -w', ' -w  w- '), {'w': '#a9a598', '-': '#6e6c65'})
    return im


# The shingle's stones: those along a block's edges, the same in every look, for each of them lies in two blocks; and by look the rest.
PEBBLES_ROUND = ((2, 0), (6, 1), (10, 15), (14, 0), (0, 4), (15, 8), (0, 12))
PEBBLES = (((4, 5), (8, 4), (12, 5), (5, 9), (9, 8), (12, 10), (4, 12), (8, 12)), ((5, 4), (9, 5), (12, 4), (4, 8), (8, 9), (12, 8), (5, 12), (10, 12)),
           ((4, 5), (7, 5), (11, 4), (4, 9), (8, 8), (12, 8), (6, 12), (11, 12)), ((5, 5), (9, 4), (12, 6), (4, 9), (8, 9), (6, 12), (11, 11)))
PEBBLE_TONES = ('#8a8478', '#8f897d', '#868074', '#8d8472'), ('#928c80', '#93897a', '#847f75', '#8b8274', '#958f85')


def shingle(v):
    # The shingle at the top of the beach: rounded pebbles of close grays and buffs, packed, each with its light side up. 0.4.843: they had been
    # small boxes of every tone thrown over each other, and cut off where one block met the next.
    im = new('#716a5f', 81700, 2); round_, rest = PEBBLE_TONES
    stones = {at: n for at, (n, inside) in looks.cells(PEBBLES_ROUND + PEBBLES[v]).items() if inside > .75}
    for (x, y), n in stones.items():
        own = n - len(PEBBLES_ROUND); c = round_[n % 4] if own < 0 else rest[(own * 3 + v) % 5]
        up, down, left, right = (stones.get(((x + dx) % 16, (y + dy) % 16)) == n for dx, dy in ((0, -1), (0, 1), (-1, 0), (1, 0)))
        corner = not (up and down) and not (left and right)
        dot(im, x, y, mix('#%02x%02x%02x' % shade(c, 0 if up else 10)[:3], '#716a5f', .5 if corner else 0))
    return im


def sand(v):
    # The beach below: damp sand at night, rippled by the last tide. 0 and 1 plain; 2 and 3 a shell. 0.4.843: the ripples meet from block to block.
    im = new('#a8946e', 81720, 2)
    for n, y0 in enumerate((2, 7, 12)):
        for x in range(16):
            inward = min(x, 15 - x) / 7.5
            y = y0 + round(math.sin((x / 8 + n * .37) * math.pi) * .9 + (math.sin(x * .9 + n + 1.7) * inward * .9 if v % 2 else 0))
            wdot(im, x, y, '#97835f'); wdot(im, x, y - 1, '#b29e78')
    if v == 2:
        return marked(im, (6, 9), ('sS', ' d'), {'s': '#cfc6b2', 'S': '#ded7c6', 'd': '#8a7654'})
    if v == 3:
        return marked(im, (10, 4), ('S ', 'dd'), {'S': '#d6cdb9', 'd': '#8a7654'})
    return im


# The cloud over the sea by look: long wisps a shade lighter than the rest, thinning out before the block's edge; and where a star shows.
WISPS = {1: ((2, 4), ('   ------   ', ' ----==----- ', '     ---    ')), 2: ((3, 9), ('    ----  ', '  ---==---', '-----     ')), 3: ((1, 11), ('  ----    ', '    -----  '))}
STARS = {3: (11, 3, '#7c8292'), 4: (5, 6, '#8a90a0'), 5: (9, 12, '#6a7080')}


def night_sky(v):
    # Over the sea at night: heavy dark cloud, thinner in places, and once or twice a star.
    im = new('#161c28', 81740, 1)
    if v in WISPS:
        im = marked(im, *WISPS[v], {'-': 4, '=': 8})
    if v in STARS:
        x, y, c = STARS[v]; dot(im, x, y, c)
    return im


# The glints on the water by look: how far along, how far down, how long.
GLINTS = (((3, 11, 3), (11, 13, 2)), ((8, 10, 2), (2, 14, 3)), ((6, 12, 3), (13, 10, 2)))


def horizon(v):
    # Where the sea meets the sky: the sky paling to a band of light low down, the sea line, the dark water under it with a glint.
    # 3 has a ship's light far out.
    im = new('#121a24', 81760, 1)
    for y in range(8):
        for x in range(16):
            dot(im, x, y, mix('#181e2a', '#46506a', (y / 7) ** 1.6))
    for x in range(16):
        dot(im, x, 8, '#6a7488'); dot(im, x, 9, '#26303e')
    for x, y, long in GLINTS[v % 3]:
        for i in range(long):
            dot(im, x + i, y, '#2c3a4e' if i else '#24303f')
    if v == 3:
        dot(im, 11, 8, '#d8b070'); dot(im, 11, 9, '#7a6448')
    return im


# The wave crests on the sea by look: how far along, how far down, how long. In 5 the last catches the light.
CRESTS = (((2, 3, 4), (10, 7, 3), (5, 12, 4)), ((9, 2, 4), (3, 8, 3), (11, 13, 3)), ((6, 5, 4), (12, 10, 2), (2, 14, 4)),
          ((1, 1, 2), (8, 6, 4), (4, 11, 3), (12, 15, 2)), ((11, 0, 3), (5, 4, 2), (9, 9, 4), (1, 13, 3)), ((3, 6, 3), (11, 3, 2), (8, 11, 3)))


def far_sea(v):
    # The sea under the sea line: dark water, the crests catching what light there is.
    im = new('#101820', 81780, 1)
    for n, (x, y, long) in enumerate(CRESTS[v]):
        for i in range(long):
            dot(im, x + i, y, '#6e7c88' if v == 5 and n == 2 and i == 1 else '#34445a' if i == long - 1 and n == 0 else '#223044')
    return im


# Where the foam runs farther up the beach or hangs back, by look: the middle of it, half its width, how far. The first picture of every look is a
# little more than half foam, so that tools/verify_laid_tiles.py judges the edges of all of them alike.
TONGUES = (((7, 7, 2.4),), ((11, 4, 2.2), (4, 4, 1.2)), ((4, 4, -1.6), (11, 4, 1.8)), ((10, 5, -1.6), (4, 4, 1.8)))


def surf(v):
    # The surf at the water's edge, four frames high (an animated texture): foam running up and drawing back, the sea above it in the picture and
    # the beach below. 0.4.843: how far it reaches is the same at a block's edges in every look, so the line of it runs on; it had broken off at
    # every block, and every fifth pixel of it had been a hole.
    im = Image.new('RGBA', (16, 64))
    for k in range(4):
        rnd = random.Random(81800 + v * 10 + k); frame_ = new('#1a2a34', 81810, 2); turn = k * math.pi / 2
        reach = [round(6 + math.sin(turn) + sum(far * (1 + .5 * math.sin(turn + mid)) * (1 + math.cos((x - mid) / half * math.pi)) / 2
                                                for mid, half, far in TONGUES[v] if abs(x - mid) < half)) for x in range(16)]
        for i in range(1, 15):
            # No tip or notch of a single pixel.
            low, high = sorted((reach[i - 1], reach[i + 1])); reach[i] = min(max(reach[i], low), high)
        for x, end in enumerate(reach):
            for y in range(end + 2):
                dot(frame_, x, y, '#a5b1b4' if y < end - 3 else '#c9d1cf' if y < end else '#74868f' if y == end else '#2f414a')
        for hx, hy in zip((rnd.randint(1, 3), rnd.randint(6, 8), rnd.randint(11, 12)), rnd.sample((0, 1, 2), 3)):
            # The older foam, thin in places.
            for x in range(hx, hx + rnd.randint(2, 3)):
                if hy < reach[x] - 3:
                    dot(frame_, x, hy, '#96a4a9')
        for fx in (rnd.randint(1, 5), rnd.randint(9, 13)):
            y = min(14, max(reach[fx:fx + 2]) + rnd.randint(3, 5)); dot(frame_, fx, y, '#465a65'); dot(frame_, fx + 1, y, '#465a65')
        im.paste(frame_, (0, k * 16))
    return im


# ------------------------------------------------------------------------------------------------ the fittings' own pictures
def lamp_brass():
    im = new('#a8843e', 81830, 4)
    for y in range(16):
        dot(im, 1, y, '#d8b860'); dot(im, 2, y, '#c4a050'); dot(im, 13, y, '#7a5e28'); dot(im, 14, y, '#6a5020')
    return im


def lamp_globe():
    # The lit globe of the oil lamp: frosted glass glowing from the wick.
    im = new('#f2e2b0', 81831, 3)
    for y in range(16):
        for x in range(16):
            d = abs(x - 7.5) / 8
            if d > .7:
                dot(im, x, y, '#dcc890')
    for x in range(16):
        dot(im, x, 0, '#c8b478')
    return im


def lamp_chimney():
    # The chimney glass over the flame, clear, smoked at the top.
    im = new('#e8e6d2', 81832, 2)
    for y in range(5):
        for x in range(16):
            dot(im, x, y, mix('#5a5448', '#e8e6d2', y / 5))
    for y in range(16):
        dot(im, 2, y, '#fafaf2')
    return im


def drawer_side():
    # The drawer's side, plain deal with the dovetails at the front end.
    im = new('#c8b898', 81833, 3)
    for y in range(1, 16, 4):
        dot(im, 0, y, '#8a7a5a'); dot(im, 1, y, '#8a7a5a'); dot(im, 0, y + 1, '#8a7a5a')
    for x in range(16):
        dot(im, x, 0, '#d8cab0'); dot(im, x, 15, '#9e8e6e')
    return im


def washstand_paint():
    # The washstand's varnished pine, its grain running long.
    im = new('#a87e4c', 81834, 3)
    rnd = random.Random(81835)
    for _ in range(5):
        x = rnd.randrange(16)
        for y in range(16):
            if rnd.random() < .7:
                dot(im, x, y, '#8e663a')
    return im


def tiles():
    # The splashback: four glazed tiles, each with a small sea-green flower, the grout gone grey.
    im = new('#e6e8e0', 81836, 2)
    for i in range(16):
        dot(im, i, 0, '#a8aaa2'); dot(im, i, 8, '#a8aaa2'); dot(im, 0, i, '#a8aaa2'); dot(im, 8, i, '#a8aaa2')
    for cx, cy in ((4, 4), (12, 4), (4, 12), (12, 12)):
        for dx, dy in ((0, -1), (-1, 0), (1, 0), (0, 1)):
            dot(im, cx + dx, cy + dy, '#5a8a7a')
        dot(im, cx, cy, '#c8a050')
        for dx, dy in ((-2, -2), (2, -2), (-2, 2), (2, 2)):
            dot(im, cx + dx, cy + dy, '#9ab8ac')
    return im


def towel():
    # A huckaback towel, its weave in little lifts, with a woven band near the end.
    im = new('#ece8dc', 81837, 2)
    for y in range(16):
        for x in range(16):
            if (x + 2 * y) % 4 == 0:
                dot(im, x, y, '#d8d4c6')
    for x in range(16):
        dot(im, x, 11, '#8a3a34'); dot(im, x, 12, '#8a3a34'); dot(im, x, 14, '#8a3a34')
    return im


def wardrobe_wood():
    # The wardrobe's walnut veneer, its figure running up the doors.
    im = new('#5e3a24', 81838, 3)
    rnd = random.Random(81839)
    for _ in range(6):
        x = rnd.randrange(16)
        for y in range(16):
            dot(im, (x + (y // 5)) % 16, y, '#4a2c1a')
    return im


def wardrobe_front(top):
    # The wardrobe's two doors from the front: lower panels and the drawer in the plinth (0); the upper panels, the left door glazed
    # with a long mirror, and the cornice (1).
    im = wardrobe_wood(); rnd = random.Random(81840 + top)
    for y in range(16):
        dot(im, 7, y, '#2e1a10'); dot(im, 8, y, '#6e4630')
    if top:
        for x in range(16):
            dot(im, x, 0, '#7a5038'); dot(im, x, 1, '#3a2214'); dot(im, x, 2, '#6a4430')
        fill(im, 2, 4, 6, 16, '#8e9a9e')
        for y in range(4, 16):
            dot(im, 2, y, '#b4c0c4'); dot(im, 5, y, '#6e7a7e')
        for x, y in ((2, 4), (3, 4), (2, 5)):
            dot(im, x, y, '#6a6a5e')
        frame_panel(im, 10, 4, 14, 16)
    else:
        frame_panel(im, 2, 0, 6, 9); frame_panel(im, 10, 0, 14, 9)
        for x in range(16):
            dot(im, x, 10, '#2e1a10'); dot(im, x, 15, '#2e1a10')
        dot(im, 4, 12, '#c8a050'); dot(im, 11, 12, '#c8a050')
        dot(im, 6, 1, '#c8a050'); dot(im, 9, 1, '#c8a050')
    return im


def frame_panel(im, x0, y0, x1, y1):
    for x in range(x0, x1):
        dot(im, x, y0, '#3e2416'); dot(im, x, y1 - 1, '#7a5038')
    for y in range(y0, y1):
        dot(im, x0, y, '#3e2416'); dot(im, x1 - 1, y, '#7a5038')


def stand_wood():
    # The coat stand's turned and bent beech, stained almost black.
    im = new('#3e2a1e', 81841, 2)
    for y in range(16):
        dot(im, 0, y, '#5e4430'); dot(im, 15, y, '#2a1c12')
    return im


def coat():
    # A long overcoat in heavy herringbone tweed.
    im = new('#4c4a44', 81842, 2)
    for y in range(16):
        for x in range(16):
            if ((x // 2) % 2 == 0 and (x + y) % 3 == 0) or ((x // 2) % 2 == 1 and (x - y) % 3 == 0):
                dot(im, x, y, '#5e5c54')
    return im


def hat():
    im = new('#3a3430', 81843, 2)
    for x in range(16):
        dot(im, x, 5, '#1e1a18'); dot(im, x, 6, '#1e1a18'); dot(im, x, 0, '#4a443e')
    return im


def umbrella():
    # A furled umbrella: its black silk wound tight, the cane crook.
    im = new('#24242a', 81844, 2)
    for y in range(16):
        dot(im, (y // 2) % 16, y, '#34343c'); dot(im, (y // 2 + 8) % 16, y, '#34343c')
    return im


def register():
    # The visitors' book open on the hall table: two ruled pages, the left full of names and dates in ink, the right with three.
    im = new('#ece4cc', 81845, 2)
    for y in range(16):
        dot(im, 7, y, '#c4b896'); dot(im, 8, y, '#d4caa8')
    for y in range(2, 16, 2):
        for x in range(16):
            if x not in (7, 8):
                dot(im, x, y, '#d8cdb0')
    rnd = random.Random(81846)
    for y in range(1, 15, 2):
        x = 1
        while x < 7:
            n = rnd.randrange(1, 4)
            for i in range(n):
                if x + i < 7:
                    dot(im, x + i, y, '#3a3a52')
            x += n + 1
    for y in (1, 3, 5):
        for x in range(9, 9 + rnd.randrange(3, 7)):
            if rnd.random() < .8:
                dot(im, x, y, '#3a3a52')
    for x in range(16):
        dot(im, x, 0, '#5a2626'); dot(im, x, 15, '#5a2626')
    return im


def register_cover():
    im = new('#5a2626', 81847, 3)
    frame(im, '#6a3030', '#3a1818')
    for x in range(5, 11):
        dot(im, x, 7, '#b8964a'); dot(im, x, 8, '#b8964a')
    return im


def brass():
    im = new('#b8923e', 81848, 4)
    for y in range(16):
        dot(im, 3, y, '#e8cc78'); dot(im, 4, y, '#d4b45e'); dot(im, 12, y, '#86682a')
    return im


def bentwood():
    im = new('#5a3a24', 81849, 2)
    for y in range(16):
        dot(im, 0, y, '#7a5236'); dot(im, 15, y, '#3e2616')
    return im


def cane():
    # The chair's cane seat, woven in the open six-way pattern.
    im = new('#c8a868', 81850, 2)
    for y in range(16):
        for x in range(16):
            if x % 4 == 1 and y % 4 == 1:
                dot(im, x, y, '#4a3420')
            elif (x + y) % 4 == 0:
                dot(im, x, y, '#b0904e')
    return im


def rag_rug(v):
    # A rag rug between the beds: strips of old clothes hooked in rows, every row a different cloth.
    im = new('#6a5a4a', 81860 + v, 2)
    rnd = random.Random(81870 + v)
    cloths = ('#7a4a3e', '#4e5a6a', '#8a7a5a', '#5a6a4e', '#9a8a7a', '#6a4a5a', '#a89068', '#3e4a5a')
    for y in range(0, 16, 2):
        x = rnd.randrange(4)
        while x < 16 + 4:
            c = rnd.choice(cloths); n = rnd.randrange(2, 6)
            for i in range(n):
                wdot(im, x + i, y, c); wdot(im, x + i, y + 1, shade(c, -14))
            x += n
    for y in range(16):
        if v == 0:
            dot(im, 0, y, '#3a2e26'); dot(im, 1, y, '#5a4a3e')
        if v == 2:
            dot(im, 15, y, '#3a2e26'); dot(im, 14, y, '#5a4a3e')
    return im


def cast_iron():
    im = new('#2c2c2e', 81880, 3)
    for y in range(16):
        dot(im, 0, y, '#46464a')
    for x in range(16):
        dot(im, x, 0, '#46464a')
    return im


def fireplace_front():
    # The bedroom's small cast-iron fireplace from the front: the arched opening with the cold grate and old ash, glazed tiles in
    # the cheeks, the shelf along the top.
    im = new('#2c2c2e', 81881, 3)
    for y in range(4, 15):
        for x in (2, 3, 12, 13):
            dot(im, x, y, '#4e6a5e' if (y // 3) % 2 else '#5e7a6e')
    for y in range(6, 15):
        for x in range(5, 11):
            dot(im, x, y, '#121212')
    for x in range(6, 10):
        dot(im, x, 5, '#121212')
    for x in range(5, 11):
        dot(im, x, 11, '#5a5a5c'); dot(im, x, 13, '#5a5a5c')
    for x in range(6, 10):
        dot(im, x, 12, '#6e6862')
    for x in range(16):
        dot(im, x, 0, '#d4ccb8'); dot(im, x, 1, '#d4ccb8'); dot(im, x, 2, '#9e9684'); dot(im, x, 15, '#58544e')
    return im


def mantel_paint():
    im = new('#d4ccb8', 81882, 2)
    for x in range(16):
        dot(im, x, 15, '#a8a08c')
    return im


def candle():
    im = new('#eee6d0', 81883, 2)
    for x in range(16):
        dot(im, x, 0, '#f8f2e0')
    for y in range(3):
        dot(im, 6, y, '#d8ccb0')
    return im


def shell_box():
    # A box covered in little shells, a seaside present on the mantel.
    im = new('#d8c8b0', 81884, 3)
    rnd = random.Random(81885)
    for _ in range(20):
        x, y = rnd.randrange(16), rnd.randrange(16); c = rnd.choice(('#f0e8dc', '#c8a898', '#b8a888', '#e8d0c0'))
        dot(im, x, y, c); wdot(im, x + 1, y, shade(c, -18))
    return im


def wall_picture(kind):
    # Pictures for the walls, each in its frame and mount: a sea watercolor (0); "Gull House, terms weekly", lettered card (1); the
    # fire notice for the corridor (2); the tide table by the front door (3). The words are too small to read at this size; what
    # shows is the shape of a notice.
    im = new('#e8e0cc', 81890 + kind, 2)
    for i in range(16):
        for c, at in (('#5a3e26', 0), ('#3e2a1a', 15)):
            dot(im, i, at, c); dot(im, at, i, c)
    if kind == 0:
        for y in range(2, 14):
            for x in range(2, 14):
                if y < 7:
                    dot(im, x, y, mix('#b8c8d4', '#dcdcd0', (y - 2) / 5))
                elif y < 10:
                    dot(im, x, y, '#6a8a96' if (x + y) % 5 else '#8aa4ac')
                else:
                    dot(im, x, y, '#d4c49c' if (x * 3 + y) % 7 else '#c4b088')
        for y in range(3, 8):
            dot(im, 9, y, '#4a3a2a')
        for y, x0, x1 in ((4, 7, 9), (5, 6, 9), (6, 5, 9)):
            for x in range(x0, x1):
                dot(im, x, y, '#f0ece0')
        for x in range(7, 12):
            dot(im, x, 8, '#3e2e22')
        dot(im, 4, 4, '#4a4a4a'); dot(im, 5, 3, '#4a4a4a'); dot(im, 6, 4, '#4a4a4a')
    else:
        heads = {1: '#3a3a52', 2: '#7a2a24', 3: '#26384e'}
        for x in range(3, 13):
            dot(im, x, 3, heads[kind]); dot(im, x, 4, heads[kind])
        rnd = random.Random(81895 + kind)
        if kind == 3:
            for y in range(6, 14, 2):
                for x in range(3, 13):
                    dot(im, x, y, '#5a6070' if x % 3 else '#b0a890')
        else:
            for y in range(6, 14, 2):
                for x in range(3, 3 + rnd.randrange(6, 11)):
                    if rnd.random() < .85:
                        dot(im, x, y, '#5a5a6a')
    return im


def picture_frame():
    im = new('#4e3622', 81899, 2)
    for i in range(16):
        dot(im, i, 0, '#6e5236')
    return im


def mirror_glass():
    # The mirror over the washstand: old silvering gone dim, foxed brown at the corners.
    im = new('#8a969a', 81900, 2)
    for y in range(16):
        for x in range(16):
            dot(im, x, y, shade(mix('#9aa6aa', '#6e7a80', (x + y) / 30), 0))
    rnd = random.Random(81901)
    for cx, cy in ((0, 0), (15, 15), (15, 0)):
        for _ in range(7):
            x, y = cx + rnd.randint(-3, 3), cy + rnd.randint(-3, 3); dot(im, x, y, '#6a5e4a')
    for i in range(4, 12):
        dot(im, i, 15 - i, '#b0bcc0')
    return im


def gilt():
    im = new('#9e8448', 81902, 4)
    for i in range(16):
        dot(im, i, 0, '#c8aa62'); dot(im, i, 15, '#6e5a2e')
    return im


def barometer():
    # A banjo barometer in mahogany: the round dial above, the thermometer in its neck. Clear round the shape (cut out).
    import math
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y in range(16):
        for x in range(16):
            dial = (x - 7.5) ** 2 + (y - 10.5) ** 2 <= 5.6 ** 2
            neck = 5 <= x <= 10 and y <= 10
            top = (x - 7.5) ** 2 + (y - 2) ** 2 <= 2.6 ** 2
            if dial or neck or top:
                dot(im, x, y, '#5a2e1e' if (x + y) % 5 else '#4a2416')
    for y in range(16):
        for x in range(16):
            if (x - 7.5) ** 2 + (y - 10.5) ** 2 <= 3.8 ** 2:
                dot(im, x, y, '#ece4cc')
    for a in range(12):
        t = a / 12 * 2 * math.pi
        dot(im, round(7.5 + 3.2 * math.cos(t)), round(10.5 + 3.2 * math.sin(t)), '#3a3a3a')
    line(im, 8, 11, 6, 9, '#2a2a2a')
    for y in range(3, 7):
        dot(im, 7, y, '#d8d4c8'); dot(im, 8, y, '#8a2a24' if y > 4 else '#d8d4c8')
    return im


def mahogany():
    im = new('#5a2e1e', 81903, 2)
    for y in range(16):
        dot(im, 0, y, '#6e3e2a')
    return im


def stoneware():
    im = new('#8a7a64', 81904, 3)
    for x in range(16):
        dot(im, x, 0, '#5a4a38'); dot(im, x, 1, '#6e5e4a'); dot(im, x, 5, '#a8987e')
    return im


def sea_lavender():
    # Dried sea lavender in the jug: wiry stems and the papery heads, cut out. 0.4.850: ten pixels a side, as its planes are; the two lowest rows
    # stand in the jug, so nothing in them reaches past its walls.
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    im.paste(art("""
        ....a..w..
        .w.ab..ba.
        .ba.a.wa.b
        ab..wba.ba
        .a.ws.b.as
        ..s.s.s.s.
        ..ss.s.s..
        ...s.ss...
        ...s.ss...
        ...s.ss...""", {'a': '#8a7a9a', 'b': '#a090b0', 'w': '#d8d0d8', 's': '#6a6a4e'}), (0, 0))
    return im


def pendant_shade():
    # The pendant's frosted shade, lit, a fluted rim.
    im = new('#f0e8d2', 81906, 2)
    for x in range(0, 16, 2):
        for y in range(16):
            dot(im, x, y, '#e2d8bc')
    for x in range(16):
        dot(im, x, 15, '#c8b890')
    return im


def flex():
    im = new('#2e2822', 81907, 2)
    for y in range(0, 16, 2):
        dot(im, 7, y, '#4a4036'); dot(im, 8, y + 1, '#4a4036')
    return im


def wet_sand():
    # Wet sand trodden onto the boards: clots and smears, cut out round them.
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0)); rnd = random.Random(81908)
    for cx, cy, r in ((4, 4, 2.2), (11, 9, 2.6), (6, 12, 1.6), (12, 3, 1.4)):
        for y in range(16):
            for x in range(16):
                if (x - cx) ** 2 + (y - cy) ** 2 <= (r + rnd.random() * .8) ** 2:
                    dot(im, x, y, rnd.choice(('#6a5a42', '#5a4c38', '#7a6a50')))
    return im


def sash_paint():
    # The window's sash bars and frame, gloss paint gone chalky, a little flaked.
    im = new('#e8e4d8', 81909, 2)
    rnd = random.Random(81910)
    for _ in range(4):
        dot(im, rnd.randrange(16), rnd.randrange(16), '#a8a294')
    return im


def glass():
    # The window glass at night: dark, with the room's light caught in a streak (seen through, translucent).
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y in range(16):
        for x in range(16):
            dot(im, x, y, '#5a7080', 70)
    for i in range(4, 13):
        dot(im, i, 15 - i, '#c8d4dc', 120); dot(im, i + 1, 15 - i, '#a8b8c4', 100)
    return im


def net():
    # A net curtain across the lower sash: a thin white veil hanging in folds, the window seen through it, two lines of stitching above
    # the hem, and the hem in scallops. (0.4.839: it had been open lace a pixel wide, and read as a chessboard.)
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    folds = (150, 122, 96, 100, 130, 162, 150, 116, 92, 98, 124, 156, 168, 140, 110, 100)
    for x in range(16):
        for y in range(14):
            seam = 34 if y in (10, 12) else 0
            dot(im, x, y, '#f0ece4' if folds[x] + seam > 120 else '#dcdad8', folds[x] + seam)
        dot(im, x, 14, '#f4f1ea', 226)
        if x % 4 != 3:
            dot(im, x, 15, '#f4f1ea', 214)
    return im


def door_half(n, top):
    # A guest room's door, one half: four fielded panels in cream gloss, the brass number plate on the upper half, the knob just
    # under the middle on the latch side, and a scuffed kick at the foot.
    im = new('#e2dac6', 81920 + n * 2 + top, 2)
    for y in range(16):
        dot(im, 0, y, '#cec6b0'); dot(im, 15, y, '#b8b09a')
    panels = ((2, 3, 7, 14), (9, 3, 14, 14)) if not top else ((2, 2, 7, 14), (9, 2, 14, 14))
    for x0, y0, x1, y1 in panels:
        for x in range(x0, x1):
            dot(im, x, y0, '#b4ac96'); dot(im, x, y1 - 1, '#f2ecdc')
        for y in range(y0, y1):
            dot(im, x0, y, '#b4ac96'); dot(im, x1 - 1, y, '#f2ecdc')
    if top:
        for x in range(16):
            dot(im, x, 0, '#c8c0aa')
        fill(im, 5, 3, 11, 10, '#b8923e')
        for x in range(5, 11):
            dot(im, x, 3, '#e0c070'); dot(im, x, 9, '#7a5e28')
        glyph = {1: ('.#.', '##.', '.#.', '.#.', '###'), 2: ('##.', '..#', '.#.', '#..', '###')}[n]
        for dy, row in enumerate(glyph):
            for dx, ch in enumerate(row):
                if ch == '#':
                    dot(im, 7 + dx, 4 + dy, '#2a2418')
    else:
        dot(im, 12, 1, '#c8a050'); dot(im, 13, 1, '#8a6a2a'); dot(im, 12, 2, '#8a6a2a')
        for x in range(1, 15):
            if (x * 7) % 5 < 2:
                dot(im, x, 15, '#a8a08a')
    return im


def front_door_half(top):
    # The front door, from inside the hall: deep painted, two tall lights of glass in the upper half (dark: it is night outside),
    # the letter plate and the knob in the lower.
    im = new('#2e4a46', 81930 + top, 2)
    for y in range(16):
        dot(im, 0, y, '#3e5a56'); dot(im, 15, y, '#1e3230')
    if top:
        for x0 in (2, 9):
            fill(im, x0, 2, x0 + 5, 13, '#1a2430')
            for y in range(2, 13):
                dot(im, x0, y, '#14201c')
            for i in range(3):
                dot(im, x0 + 1 + i, 4 + i, '#4a5a6a')
        for x in range(16):
            dot(im, x, 14, '#1e3230'); dot(im, x, 0, '#3e5a56')
    else:
        for x0 in (2, 9):
            for x in range(x0, x0 + 5):
                dot(im, x, 6, '#1e3230'); dot(im, x, 14, '#4a6662')
            for y in range(6, 15):
                dot(im, x0, y, '#1e3230'); dot(im, x0 + 4, y, '#4a6662')
        fill(im, 5, 2, 11, 4, '#b8923e')
        for x in range(6, 10):
            dot(im, x, 3, '#2a2418')
        dot(im, 13, 1, '#c8a050')
    return im


def back_door_half(top):
    # The back door at the end of the corridor, out to the front: matchboard painted a worn grey-green, a frosted pane in the upper
    # half, an iron latch.
    im = new('#8a9a88', 81940 + top, 3)
    for y in range(16):
        for x in (3, 7, 11):
            dot(im, x, y, '#6a7a68')
        dot(im, 0, y, '#9aaa98'); dot(im, 15, y, '#5e6e5c')
    rnd = random.Random(81945 + top)
    for _ in range(6):
        dot(im, rnd.randrange(16), rnd.randrange(16), '#c8c4b4')
    if top:
        fill(im, 3, 3, 13, 13, '#c4ccc8')
        for y in range(3, 13):
            for x in range(3, 13):
                if rnd.random() < .3:
                    dot(im, x, y, '#d4dcd8')
        for x in range(3, 13):
            dot(im, x, 2, '#4e5e4c'); dot(im, x, 13, '#a4b4a2')
        for y in range(3, 13):
            dot(im, 2, y, '#4e5e4c'); dot(im, 13, y, '#a4b4a2')
    else:
        for x in range(10, 15):
            dot(im, x, 2, '#2a2a2a')
        dot(im, 12, 3, '#2a2a2a'); dot(im, 12, 1, '#3a3a3a')
    return im


def treads(side):
    # The hall stairs: a stair carpet up the middle of painted treads, a brass rod at the back of each tread (top); the riser and
    # stringer, the carpet down over the nosing (side).
    im = new('#3e3026', 81950 + side, 2)
    for y in range(16):
        for x in range(3, 13):
            dot(im, x, y, '#844840')
        dot(im, 3, y, '#b49a66'); dot(im, 12, y, '#b49a66')
    if not side:
        for x in range(1, 15):
            dot(im, x, 1, '#d4b45e'); dot(im, x, 2, '#86682a')
    else:
        for x in range(16):
            dot(im, x, 0, '#56443a')
    return im


# Each material with how often its looks are laid beside each other: the plain ones first and most.
MATERIALS = {'paper': (paper, (20, 2, 1, 1)), 'hall_paper': (hall_paper, (20, 2, 2, 1)), 'dado': (dado, (16, 1, 1, 1)),
             'boards': (boards, (6, 6, 1, 1, 1, 1, 1, 1)), 'lino': (lino, (24, 2, 1, 2)), 'ceiling': (ceiling, (24, 1, 1)),
             'runner': (runner, (16, 2, 1)), 'render': (render, (24, 1, 2, 1, 1)), 'slate': (slate, (22, 1, 1)),
             'sea_wall': (sea_wall, (20, 1, 1)), 'shingle': (shingle, (1, 1, 1, 1)), 'sand': (sand, (10, 10, 1, 1)),
             'night_sky': (night_sky, (16, 3, 3, 1, 1, 1)), 'horizon': (horizon, (10, 10, 10, 1)), 'far_sea': (far_sea, (3, 3, 3, 3, 3, 1)),
             'surf': (surf, (1, 1, 1, 1))}
# What is mere grain, without a joint, a board or a pattern, is laid in all four turns.
TURNED = ('ceiling',)
ANIMATED = {'surf': {'animation': {'frametime': 6, 'interpolate': True}}}
DOORS = {'off_season_door_1': lambda top: door_half(1, top), 'off_season_door_2': lambda top: door_half(2, top),
         'off_season_front_door': front_door_half, 'off_season_back_door': back_door_half}


def textures():
    faces = {'paint_iron': paint_iron(), 'counterpane': counterpane(), 'pillow': pillow(), 'bare_pillow': bare_pillow(),
             'bare_ticking': stain_ticking(), 'milk': milk(), 'empty_glass': empty_glass(), 'dresser_paint': painted_wood(81416),
             'dresser_front': dresser_front(), 'marble': marble(), 'china': china(), 'heap': heap(), 'diary': diary(),
             'envelope': envelope(), 'table_paint': painted_wood(81417),
             'ticking': ticking(), 'lamp_brass': lamp_brass(), 'lamp_globe': lamp_globe(), 'lamp_chimney': lamp_chimney(),
             'drawer_side': drawer_side(), 'washstand_paint': washstand_paint(), 'tiles': tiles(), 'towel': towel(),
             'wardrobe_wood': wardrobe_wood(), 'wardrobe_low': wardrobe_front(0), 'wardrobe_high': wardrobe_front(1),
             'stand_wood': stand_wood(), 'coat': coat(), 'hat': hat(), 'umbrella': umbrella(), 'register': register(),
             'register_cover': register_cover(), 'brass': brass(), 'bentwood': bentwood(), 'cane': cane(),
             'cast_iron': cast_iron(), 'fireplace': fireplace_front(), 'mantel_paint': mantel_paint(), 'candle': candle(),
             'shell_box': shell_box(), 'picture_frame': picture_frame(), 'mirror_glass': mirror_glass(), 'gilt': gilt(),
             'barometer': barometer(), 'mahogany': mahogany(), 'stoneware': stoneware(), 'sea_lavender': sea_lavender(),
             'pendant_shade': pendant_shade(), 'flex': flex(), 'wet_sand': wet_sand(), 'sash_paint': sash_paint(),
             'glass': glass(), 'net': net(), 'treads': treads(0), 'treads_side': treads(1)}
    for v in range(3):
        faces[f'rag_rug_{v}'] = rag_rug(v)
    for k, name in enumerate(('watercolor', 'terms_card', 'fire_notice', 'tide_table')):
        faces[name] = wall_picture(k)
    for name, (draw, weights) in MATERIALS.items():
        for v in range(len(weights)):
            faces[f'{name}_{v}'] = draw(v)
    for door, draw in DOORS.items():
        for top in (0, 1):
            faces[f'{door[len("off_season_"):]}_{"top" if top else "bottom"}'] = draw(top)
    out = {f'block/off_season/{k}.png': v for k, v in faces.items()}
    out['item/off_season_whistle.png'] = whistle()
    return out


# ------------------------------------------------------------------------------------------------ models
element = cold.element


def model(elements, textures, particle, render='minecraft:cutout'):
    def where(v):
        return v if ':' in v else P + v
    return {'ambientocclusion': False, 'textures': {**{k: where(v) for k, v in textures.items()}, 'particle': where(particle)},
            'elements': elements, 'render_type': render}


def bed_model(stage):
    made = stage < 2; head = stage % 2 == 0
    t = {'i': 'paint_iron', 'k': 'ticking', 's': 'counterpane' if made else 'bare_ticking', 'p': 'pillow' if made else 'bare_pillow'}
    e = [element([0, 5, 0], [16, 10, 16], {'all': 'k', 'up': 's'})]
    if made:
        # The counterpane hangs over the sides.
        e.append(element([-0.25, 4, 0], [16.25, 10.1, 16], {'east': 's', 'west': 's', 'up': 's'}))
    if head:
        e += [element([0, 0, 14.5], [1.5, 17, 16], {'all': 'i'}), element([14.5, 0, 14.5], [16, 17, 16], {'all': 'i'}),
              element([1.5, 15, 15], [14.5, 16, 15.5], {'all': 'i'}), element([1.5, 10, 15], [14.5, 11, 15.5], {'all': 'i'})]
        for x in (3.5, 6, 8.5, 11):
            e.append(element([x, 11, 15], [x + 1, 15, 15.5], {'all': 'i'}))
        e.append(element([2, 10, 9], [14, 12.5, 14.5], {'all': 'p'}))
        e += [element([0, 0, 0], [1.5, 5, 1.5], {'all': 'i'}), element([14.5, 0, 0], [16, 5, 1.5], {'all': 'i'})]
    else:
        e += [element([0, 0, 0], [1.5, 12, 1.5], {'all': 'i'}), element([14.5, 0, 0], [16, 12, 1.5], {'all': 'i'}),
              element([1.5, 11, 0.5], [14.5, 12, 1], {'all': 'i'}), element([1.5, 8, 0.5], [14.5, 9, 1], {'all': 'i'}),
              element([0, 0, 14.5], [1.5, 5, 16], {'all': 'i'}), element([14.5, 0, 14.5], [16, 5, 16], {'all': 'i'})]
    return model(e, t, 'paint_iron')


def nightstand_model(stage):
    # The bedside table with the house's own oil lamp: a brass font on its foot, the lit globe, the chimney glass.
    t = {'w': 'table_paint', 'b': 'lamp_brass', 'g': 'lamp_globe', 'c': 'lamp_chimney', 'm': 'milk', 'e': 'empty_glass'}
    e = [element([2, 9, 2], [14, 10, 14], {'all': 'w'}), element([2.5, 0, 2.5], [13.5, 9, 13.5], {'all': 'w'}),
         element([7, 10, 8], [11, 10.5, 12], {'all': 'b'}), element([7.5, 10.5, 8.5], [10.5, 13, 11.5], {'all': 'b'}),
         element([8.25, 13, 9.25], [9.75, 13.5, 10.75], {'all': 'b'}), element([7, 13.5, 8], [11, 16.5, 12], {'all': 'g'}),
         element([8.25, 16.5, 9.25], [9.75, 20, 10.75], {'north': 'c', 'south': 'c', 'east': 'c', 'west': 'c', 'up': 'b'})]
    if stage in (1, 2):
        e.append(element([3.5, 10, 3.5], [6, 14, 6], {'all': 'm' if stage == 1 else 'e'}))
    if stage == 3:
        # On its side by the edge, the milk out across the top, down the front and onto the floor.
        e += [element([3, 10, 2.5], [7, 12.5, 5], {'all': 'e'}), element([4, 10, 2], [12, 10.1, 8], {'up': 'm', 'north': 'm'}),
              element([7, 3, 1.9], [8.2, 10, 2], {'north': 'm', 'south': 'm'}), element([5, 0, 0.5], [10, 0.1, 2], {'up': 'm'})]
    return model(e, t, 'table_paint')


def dresser_model(stage):
    t = {'w': 'dresser_paint', 'f': 'dresser_front', 'd': 'drawer_side'}
    e = [element([1, 0, 3], [15, 16, 16], {'all': 'w', 'north': 'f'})]
    if stage == 1:
        e.append(element([2, 11, -4], [14, 15, 3], {'all': 'd', 'north': 'f'}, uv={'north': [1, 1, 15, 5]}))
    return model(e, t, 'dresser_paint')


def washstand_model():
    # The pine washstand: marble top, a tiled splashback, a shelf below, the jug in the basin and a soap dish, and a huckaback towel
    # over the rail at its side.
    t = {'w': 'washstand_paint', 'm': 'marble', 'c': 'china', 't': 'tiles', 'h': 'towel'}
    e = [element([1, 11, 6], [15, 12, 16], {'all': 'm'}), element([1, 12, 15], [15, 20, 16], {'all': 'w', 'north': 't'}),
         element([1.5, 3, 7], [14.5, 4, 15.5], {'all': 'w'})]
    for x, z in ((1.5, 6.5), (13.5, 6.5), (1.5, 14.5), (13.5, 14.5)):
        e.append(element([x, 0, z], [x + 1, 11, z + 1], {'all': 'w'}))
    e += [element([3, 12, 7], [11, 14, 14], {'all': 'c'}), element([5, 12.5, 8.5], [9, 19, 12.5], {'all': 'c'}),
          element([8.5, 17, 10], [10, 18, 11], {'all': 'c'}), element([11.5, 12, 12], [13.5, 12.5, 14], {'all': 'c'}),
          element([14.5, 10.25, 7], [15.75, 10.75, 15], {'all': 'w'}), element([14.75, 4.5, 8], [15.5, 10.25, 14], {'all': 'h'})]
    return model(e, t, 'marble')


def sheet_model():
    t = {'h': 'heap'}
    e = [element([0, 0, 1], [15, 1.5, 15], {'all': 'h'}), element([2, 1.5, 3], [11, 3, 12], {'all': 'h'}), element([4, 3, 5], [8, 4, 9], {'all': 'h'})]
    return model(e, t, 'heap')


def hall_table_model(stage):
    # Bare (0), the diary (1), the bill (2), and the house's register open with the brass bell by it (3).
    t = {'w': 'table_paint', 'd': 'diary', 'e': 'envelope', 'r': 'register', 'k': 'register_cover', 'b': 'brass'}
    e = [element([1, 12, 8], [15, 13, 16], {'all': 'w'})]
    for x, z in ((1.5, 8.5), (13.5, 8.5), (1.5, 14.5), (13.5, 14.5)):
        e.append(element([x, 0, z], [x + 1, 12, z + 1], {'all': 'w'}))
    if stage == 1:
        e.append(element([4, 13, 9.5], [11, 14.5, 14.5], {'all': 'd'}))
    if stage == 2:
        e.append(element([4, 13, 10], [12, 13.25, 14.5], {'all': 'e'}))
    if stage == 3:
        e += [element([2.5, 13, 9], [10.5, 13.75, 15], {'all': 'k', 'up': 'r'}),
              element([11.5, 13, 10.5], [14, 13.5, 13], {'all': 'b'}), element([12, 13.5, 11], [13.5, 14.75, 12.5], {'all': 'b'}),
              element([12.5, 14.75, 11.5], [13, 15.25, 12], {'all': 'b'})]
    return model(e, t, 'table_paint')


def window_model(stage):
    # The sash window, one cell of it, the room side to the north: the lower sash shut with its net (0), the lower sash pushed up
    # open (1), the upper sash (2), the upper sash with the lower one raised in front of it (3). Glass is see-through.
    t = {'p': 'sash_paint', 'g': 'glass', 'n': 'net', 'b': 'brass'}
    e = [element([0, 0, 6], [2, 16, 10], {'all': 'p'}), element([14, 0, 6], [16, 16, 10], {'all': 'p'})]
    if stage < 2:
        e.append(element([0, 0, 3], [16, 1.5, 10], {'all': 'p'}))
    if stage == 0:
        e += [element([2, 1.5, 7], [14, 3, 8.5], {'all': 'p'}), element([2, 14.5, 7], [14, 16, 8.5], {'all': 'p'}),
              element([7.5, 3, 7.25], [8.5, 14.5, 8.25], {'all': 'p'}), element([2, 3, 7.75], [14, 14.5, 7.75], {'north': 'g', 'south': 'g'}),
              element([2, 3, 6], [14, 10, 6], {'north': 'n', 'south': 'n'}, uv={'north': [2, 9, 14, 16], 'south': [2, 9, 14, 16]}),
              element([2, 10, 5.75], [14, 10.5, 6.25], {'all': 'b'})]
    if stage == 1:
        e.append(element([2, 14.5, 7], [14, 16, 8.5], {'all': 'p'}))
    if stage >= 2:
        e += [element([0, 14, 6], [16, 16, 10], {'all': 'p'}), element([2, 0, 8.5], [14, 1.5, 10], {'all': 'p'}),
              element([2, 12.5, 8.5], [14, 14, 10], {'all': 'p'}), element([7.5, 1.5, 8.75], [8.5, 12.5, 9.75], {'all': 'p'}),
              element([2, 1.5, 9.25], [14, 12.5, 9.25], {'north': 'g', 'south': 'g'})]
    if stage == 3:
        e += [element([2, 12.5, 7], [14, 14, 8.5], {'all': 'p'}), element([7.5, 1.5, 7.25], [8.5, 12.5, 8.25], {'all': 'p'}),
              element([2, 1.5, 7.75], [14, 12.5, 7.75], {'north': 'g', 'south': 'g'})]
    return model(e, t, 'sash_paint', 'minecraft:translucent')


def pendant_model():
    # The light in the hall and corridor: a frosted shade on a flex from the ceiling, a brass gallery at its neck.
    t = {'f': 'flex', 'b': 'brass', 's': 'pendant_shade'}
    e = [element([7.75, 8, 7.75], [8.25, 16, 8.25], {'all': 'f'}), element([7, 15.5, 7], [9, 16, 9], {'all': 'b'}),
         element([6.5, 7, 6.5], [9.5, 8, 9.5], {'all': 'b'}), element([5, 4, 5], [11, 7, 11], {'all': 's'}),
         element([4.5, 3, 4.5], [11.5, 4, 11.5], {'all': 's'})]
    return model(e, t, 'pendant_shade')


def wardrobe_model(stage):
    # The walnut wardrobe, two high: its foot with the plinth drawer (0), its top with the long mirror and the cornice (1).
    t = {'w': 'wardrobe_wood', 'f': 'wardrobe_high' if stage else 'wardrobe_low', 'b': 'brass'}
    e = [element([0, 0, 4], [16, 16, 16], {'all': 'w', 'north': 'f'})]
    if stage:
        e.append(element([-0.5, 15, 3.5], [16.5, 16, 16], {'all': 'w'}))
    else:
        e.append(element([-0.25, 0, 3.75], [16.25, 1, 16], {'all': 'w'}))
    return model(e, t, 'wardrobe_wood')


def coat_stand_model(stage):
    # The hall's coat stand, two high: its foot, with an umbrella leaning on it and the hem of the coat (0); its top, the hooks, the
    # coat's shoulders and a hat (1).
    t = {'w': 'stand_wood', 'c': 'coat', 'h': 'hat', 'u': 'umbrella'}
    if stage == 0:
        e = [element([7, 0, 7], [9, 16, 9], {'all': 'w'}), element([3, 0, 7.5], [13, 1, 8.5], {'all': 'w'}),
             element([7.5, 0, 3], [8.5, 1, 13], {'all': 'w'}), element([4, 6, 8.5], [7.5, 16, 11], {'all': 'c'}),
             element([10.5, 0.5, 9], [12, 13, 10.5], {'all': 'u'}, rotation={'origin': [10.5, 0.5, 9], 'axis': 'z', 'angle': 22.5})]
    else:
        e = [element([7, 0, 7], [9, 9, 9], {'all': 'w'}), element([6.5, 9, 6.5], [9.5, 10.5, 9.5], {'all': 'w'}),
             element([5, 7, 7.5], [11, 7.5, 8.5], {'all': 'w'}), element([7.5, 7, 5], [8.5, 7.5, 11], {'all': 'w'}),
             element([4, 0, 8.5], [7.5, 7, 11], {'all': 'c'}), element([9.5, 7.5, 6], [13.5, 8, 10], {'all': 'h'}),
             element([10.5, 8, 7], [12.5, 10, 9], {'all': 'h'})]
    return model(e, t, 'stand_wood')


def chair_model(stage):
    # A bentwood chair with a cane seat (0), the guest's coat over its back (1).
    t = {'w': 'bentwood', 's': 'cane', 'c': 'coat'}
    e = [element([3, 7, 3], [13, 8, 13], {'all': 'w', 'up': 's'})]
    for x, z in ((3.5, 3.5), (11.5, 3.5), (3.5, 11.5), (11.5, 11.5)):
        e.append(element([x, 0, z], [x + 1, 7, z + 1], {'all': 'w'}))
    e += [element([3.5, 8, 12], [4.5, 19, 13], {'all': 'w'}), element([11.5, 8, 12], [12.5, 19, 13], {'all': 'w'}),
          element([4.5, 18, 12], [11.5, 19, 13], {'all': 'w'}), element([4.5, 13, 12.25], [11.5, 14, 12.75], {'all': 'w'})]
    if stage:
        e.append(element([3, 10, 11.25], [13, 19.5, 13.75], {'all': 'c'}))
    return model(e, t, 'bentwood')


def rug_model(stage):
    # The rag rug, three cells long east to west: its west end (0), middle (1) and east end (2).
    t = {'r': f'rag_rug_{stage}'}
    return model([element([0, 0, 1], [16, 0.5, 15], {'up': 'r', 'north': 'r', 'south': 'r', 'east': 'r', 'west': 'r'})], t, f'rag_rug_{stage}')


def grate_model(stage):
    # The bedroom's small cast-iron fireplace: the grate and its surround under the shelf (0); on the shelf above, a box covered in
    # shells and a brass candlestick with its candle (1).
    if stage == 0:
        t = {'i': 'cast_iron', 'f': 'fireplace', 'm': 'mantel_paint'}
        e = [element([0, 0, 12], [16, 16, 16], {'all': 'i', 'north': 'f'}), element([-1, 15, 10], [17, 16, 16], {'all': 'm'}),
             element([0, 0, 8], [16, 0.5, 12], {'all': 'i'}), element([5, 1.5, 11], [11, 4, 12], {'all': 'i'})]
        return model(e, t, 'cast_iron')
    t = {'s': 'shell_box', 'b': 'brass', 'c': 'candle'}
    e = [element([2, 0, 11], [5, 2, 14], {'all': 's'}), element([11, 0, 11], [13, 0.5, 13], {'all': 'b'}),
         element([11.75, 0.5, 11.75], [12.25, 3, 12.25], {'all': 'b'}), element([11.5, 3, 11.5], [12.5, 7, 12.5], {'all': 'c'})]
    return model(e, t, 'shell_box')


PICTURES = ['watercolor', 'terms_card', 'fire_notice', 'tide_table']


def picture_model(stage):
    # Framed on the wall: the sea watercolor over a bed (0), the terms card (1), the fire notice in the corridor (2), the tide table
    # by the front door (3).
    t = {'p': PICTURES[stage], 'f': 'picture_frame'}
    return model([element([3, 3, 15], [13, 13, 16], {'all': 'f', 'north': 'p'})], t, PICTURES[stage])


def mirror_model():
    # The mirror over the washstand, in a tarnished gilt frame.
    t = {'g': 'gilt', 'm': 'mirror_glass'}
    e = [element([2.5, 1.5, 15.25], [13.5, 14.5, 16], {'all': 'g'}), element([3.5, 2.5, 15], [12.5, 13.5, 15.25], {'north': 'm', 'east': 'g', 'west': 'g', 'up': 'g', 'down': 'g'})]
    return model(e, t, 'gilt')


def barometer_model():
    # The banjo barometer in the hall.
    t = {'b': 'barometer', 'm': 'mahogany'}
    e = [element([2, 0, 15], [14, 16, 16], {'north': 'b', 'south': 'b'}, uv={'north': [2, 0, 14, 16], 'south': [14, 0, 2, 16]})]
    return model(e, t, 'mahogany')


def lavender_model():
    # The corridor's little round table with a stoneware jug of dried sea lavender.
    t = {'w': 'table_paint', 'j': 'stoneware', 'l': 'sea_lavender'}
    e = [element([3, 10, 3], [13, 11, 13], {'all': 'w'}), element([7, 0, 7], [9, 10, 9], {'all': 'w'}),
         element([4, 0, 7.5], [12, 1, 8.5], {'all': 'w'}), element([7.5, 0, 4], [8.5, 1, 12], {'all': 'w'}),
         element([6, 11, 6], [10, 15, 10], {'all': 'j'})]
    for a in (45, -45):
        e.append(element([3, 13, 8], [13, 23, 8], {'north': 'l', 'south': 'l'}, uv={'north': [0, 0, 10, 10], 'south': [0, 0, 10, 10]},
                         rotation={'origin': [8, 13, 8], 'axis': 'y', 'angle': a}))
    return model(e, t, 'stoneware')


def wet_sand_model():
    # Wet sand on the boards, in a line from the window in the morning.
    return model([element([0, 0, 0], [16, 0.1, 16], {'up': 'w'})], {'w': 'wet_sand'}, 'wet_sand')


def models():
    m = {'washstand_0': washstand_model(), 'sheet_0': sheet_model(), 'pendant_0': pendant_model(), 'mirror_0': mirror_model(),
         'barometer_0': barometer_model(), 'lavender_0': lavender_model(), 'wet_sand_0': wet_sand_model()}
    for s in range(4):
        m[f'bed_{s}'] = bed_model(s)
        m[f'hall_table_{s}'] = hall_table_model(s)
        m[f'nightstand_{s}'] = nightstand_model(s)
        m[f'window_{s}'] = window_model(s)
        m[f'picture_{s}'] = picture_model(s)
    for s in range(2):
        m[f'dresser_{s}'] = dresser_model(s)
        m[f'wardrobe_{s}'] = wardrobe_model(s)
        m[f'coat_stand_{s}'] = coat_stand_model(s)
        m[f'chair_{s}'] = chair_model(s)
        m[f'grate_{s}'] = grate_model(s)
    for s in range(3):
        m[f'rug_{s}'] = rug_model(s)
    return m


KINDS = ['bed', 'nightstand', 'dresser', 'washstand', 'sheet', 'hall_table', 'window', 'pendant', 'wardrobe', 'coat_stand', 'chair',
         'rug', 'grate', 'picture', 'mirror', 'barometer', 'lavender', 'wet_sand']
STAGES = {'bed': 4, 'nightstand': 4, 'dresser': 2, 'hall_table': 4, 'window': 4, 'wardrobe': 2, 'coat_stand': 2, 'chair': 2, 'rug': 3,
          'grate': 2, 'picture': 4}
STAGE_MAX = 4
FACING_Y = {'north': 0, 'east': 90, 'south': 180, 'west': 270}
# The names the tool has always written. The new blocks' names are listed in the manifest for whoever owns the lang file.
NAMES = {'block.the_oldest_house.off_season_fitting': 'Guesthouse Fitting', 'item.the_oldest_house.off_season_whistle': 'Bronze Whistle'}
STAIRS = {'off_season_treads': {'top': 'treads', 'bottom': 'boards_0', 'side': 'treads_side'},
          'off_season_slate_stairs': {'top': 'slate_0', 'bottom': 'slate_0', 'side': 'slate_0'}}


def door_state(name):
    v = {}
    for h in ('lower', 'upper'):
        for hinge in ('left', 'right'):
            for opened in (False, True):
                n = ('bottom' if h == 'lower' else 'top') + '_' + hinge + ('_open' if opened else '')
                for face, rot in (('east', 0), ('south', 90), ('west', 180), ('north', 270)):
                    y = (rot + (90 if hinge == 'left' else -90)) % 360 if opened else rot
                    e = {'model': NS + f'block/{name}_{n}'}
                    if y:
                        e['y'] = y
                    v[f'facing={face},half={h},hinge={hinge},open={str(opened).lower()}'] = e
    return {'variants': v}


# The night, the sea line and the sea beyond the beach are painted on walls round it: drawn without the game's own shading by side,
# which made each wall another shade of night and showed the corners of the box.
FAR_AWAY = ('night_sky', 'horizon', 'far_sea')


def far_away(texture):
    return {'parent': 'minecraft:block/block', 'ambientocclusion': False, 'textures': {'all': texture, 'particle': texture},
            'elements': [{'from': [0, 0, 0], 'to': [16, 16, 16], 'shade': False,
                          'faces': {f: {'texture': '#all', 'cullface': f} for f in ('north', 'south', 'east', 'west', 'up', 'down')}}]}


def files():
    out = {f'models/block/off_season/{k}.json': v for k, v in models().items()}
    variants = {}
    for kind in KINDS:
        for facing, y in FACING_Y.items():
            for stage in range(STAGE_MAX):
                drawn = stage if stage < STAGES.get(kind, 1) else 0
                v = {'model': P + f'{kind}_{drawn}'}
                if y:
                    v['y'] = y
                variants[f'facing={facing},kind={kind},stage={stage}'] = v
    out['blockstates/off_season_fitting.json'] = {'variants': variants}
    out['models/item/off_season_whistle.json'] = {'parent': 'minecraft:item/generated', 'textures': {'layer0': NS + 'item/off_season_whistle'}}
    # The house's materials: each a few variants, picked at random by the game wherever one is placed, so no wall is one tile.
    for name, (_, weights) in MATERIALS.items():
        choices = []
        for v, w in enumerate(weights):
            out[f'models/block/off_season_{name}_{v}.json'] = far_away(P + f'{name}_{v}') if name in FAR_AWAY else \
                {'parent': 'minecraft:block/cube_all', 'textures': {'all': P + f'{name}_{v}'}}
            choices += [{'model': NS + f'block/off_season_{name}_{v}', **({'y': y} if y else {}), 'weight': w}
                        for y in (looks.EVERY_WAY if name in TURNED else (0,))]
        out[f'blockstates/off_season_{name}.json'] = {'variants': {'': choices}}
        if name in ANIMATED:
            for v in range(len(weights)):
                out[f'textures/block/off_season/{name}_{v}.png.mcmeta'] = ANIMATED[name]
    looks.laid(out, 'off_season_runner')
    for name, tex in STAIRS.items():
        t = {k: P + v for k, v in tex.items()}
        for suffix, parent in (('', 'stairs'), ('_inner', 'inner_stairs'), ('_outer', 'outer_stairs')):
            out[f'models/block/{name}{suffix}.json'] = {'parent': 'minecraft:block/' + parent, 'textures': t}
        out[f'blockstates/{name}.json'] = cold.stairs_state(name)
    for door in DOORS:
        short = door[len('off_season_'):]
        for h in ('bottom', 'top'):
            for hinge in ('left', 'right'):
                for opened in ('', '_open'):
                    out[f'models/block/{door}_{h}_{hinge}{opened}.json'] = {
                        'parent': f'minecraft:block/door_{h}_{hinge}{opened}', 'render_type': 'minecraft:cutout',
                        'textures': {'bottom': P + f'{short}_bottom', 'top': P + f'{short}_top'}}
        out[f'blockstates/{door}.json'] = door_state(door)
    return out


# Pictures drawn before 0.4.814's art pass and kept as they were; the contact sheet shows only what is new or redrawn.
KEPT = {'paint_iron', 'counterpane', 'pillow', 'bare_pillow', 'milk', 'empty_glass', 'dresser_paint', 'dresser_front', 'marble', 'china',
        'heap', 'diary', 'envelope', 'table_paint', 'off_season_whistle'}


def sheet(images, path):
    # The contact sheet: every texture this tool draws, eight times up, labelled (animated ones show their first frame).
    from PIL import ImageDraw
    keys = sorted(k for k in images if k.split('/')[-1][:-4] not in KEPT)
    cols = 10; cell = 16 * 8; pad = 22
    rows = (len(keys) + cols - 1) // cols
    out = Image.new('RGBA', (cols * (cell + 8) + 8, rows * (cell + pad + 8) + 8), (44, 44, 48, 255)); d = ImageDraw.Draw(out)
    for i, k in enumerate(keys):
        im = images[k]
        if im.height > im.width:
            im = im.crop((0, 0, im.width, im.width))
        x, y = 8 + (i % cols) * (cell + 8), 8 + (i // cols) * (cell + pad + 8)
        back = Image.new('RGBA', (cell, cell), (90, 90, 96, 255))
        for cy in range(0, cell, 16):
            for cx in range(0, cell, 16):
                if (cx // 16 + cy // 16) % 2:
                    back.paste((110, 110, 116, 255), (cx, cy, cx + 16, cy + 16))
        back.alpha_composite(im.resize((cell, cell), Image.NEAREST))
        out.paste(back, (x, y))
        d.text((x, y + cell + 4), k.split('/')[-1][:-4][:21], fill=(230, 230, 230, 255))
    out.save(path)


def main():
    args = argparse.ArgumentParser(description=__doc__); args.add_argument('--check', action='store_true')
    args.add_argument('--sheet', default=None, help='also write a contact sheet of every texture to this path')
    opts = args.parse_args(); check = opts.check
    images, data = textures(), files()
    ms = models()
    for key, obj in ms.items():
        for tex in obj['textures'].values():
            assert tex.startswith(P), (key, tex)
            assert f'block/off_season/{tex[len(P):]}.png' in images, (key, tex)
    for rel, obj in data.items():
        if rel.startswith('models/block/off_season_'):
            for tex in obj['textures'].values():
                assert f'block/off_season/{tex[len(P):]}.png' in images, (rel, tex)
    # Made is not stripped; the milk is not the empty glass; the shut chest is not the open one; the window shut is not open.
    assert ms['bed_0'] != ms['bed_2'] and ms['nightstand_1'] != ms['nightstand_2'] != ms['nightstand_3'] and ms['dresser_0'] != ms['dresser_1']
    assert ms['window_0'] != ms['window_1'] and ms['window_2'] != ms['window_3']
    # Every material comes in more than one picture, so no surface reads as one tile repeated.
    for name, (_, weights) in MATERIALS.items():
        pics = [images[f'block/off_season/{name}_{v}.png'].tobytes() for v in range(len(weights))]
        assert len(weights) >= 2 and len(set(pics)) == len(pics), name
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
    for key, name in NAMES.items():
        assert lang.get(key) == name, key
    if opts.sheet:
        sheet(images, opts.sheet)
    print(('Verified' if check else 'Drew') + f' Off Season: {len(images)} textures, {len(data)} models and states.')


if __name__ == '__main__':
    main()

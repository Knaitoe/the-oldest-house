"""The Other Platform (0.4.808): an underground station of two platforms with the line between them, in a tiled tunnel.

Draws, in native Minecraft pixels from fixed seeds, the station's own set (nothing in it is another place's picture or a vanilla one):

- Materials, each drawn several times and picked by position (a weighted list in its block state), so no surface is one tile repeated:
  the glazed subway tile of the walls (two plain, one cracked, one streaked with grime), the band of tile with its raised trim, the
  platforms' worn terrazzo paving (with gum spots), the safety edge (tactile domes on a coping stone), the tunnel's sooty concrete
  lining, the lining with its cable run, the tunnel mouth's portal and the dark recess beyond it, the painted concrete ceiling, the
  ceiling with its conduit, the track bed's oily ballast, the ballast with the concrete sleepers in it, the exit stair's concrete; the
  train's fluted stainless body, the body with its painted stripe, its ribbed rubber floor, what hangs under that floor (0.4.836) and
  its wheels, its roof (the ceiling panel inside), and its window (scratched glass in a rubber gasket).
- The exit stair's treads: concrete with a nosing strip at each step's edge.
- Every fitting of the platform_fitting block, its models facing north and turned by its facing: TUBE_LIGHT (lit, dead), CAR_LAMP
  (lit, dark), RAIL (running rail, third rail under its cover), BENCH, SEAT, NOTICE (the notice to passengers, its second sheet),
  TIMETABLE (five departures, all the same, with the doors of each turn drawn from OtherPlatform.TIMETABLE), NAME_SIGN (three blocks),
  LADDER, GRILLE (shut, folded open, chained), DOOR (shut and slid open, below and above).

Writes the textures, models and block states. The blocks' names are listed in NAMES for the lang file, which this tool does not
write. --check verifies everything; --sheet PATH also writes a contact sheet of every texture, eight times up.
"""
from pathlib import Path
import argparse
import json
import random
import flicker
import looks
import tile_marks
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[1]
A = ROOT / 'src/main/resources/assets/the_oldest_house'
NS = 'the_oldest_house:'
P = NS + 'block/other_platform/'
STATION = 'ASHFORD'
# The timetable's five turns, as OtherPlatform.TIMETABLE has them: the carriages whose near doors are open, the far door onto the
# platform (carriage, side), the far door onto the track (carriage, side), the end door that is locked.
TURNS = [((0, 4), (2, 1), (0, 0), 1), ((1, 3), (3, 0), (0, 1), 3), ((2, 4), (1, 1), (4, 0), 2), ((0, 3), (2, 0), (4, 0), 0),
         ((1, 4), (1, 1), (4, 1), 3)]


def rgb(c):
    c = c.lstrip('#')
    return tuple(int(c[i:i + 2], 16) for i in (0, 2, 4))


def shade(c, k, a=255):
    r, g, b = rgb(c) if isinstance(c, str) else c[:3]
    return (max(0, min(255, r + k)), max(0, min(255, g + k)), max(0, min(255, b + k)), a)


def new(base=None, seed=0, spread=3, size=(16, 16)):
    im = Image.new('RGBA', size, (0, 0, 0, 0))
    if base:
        rnd = random.Random(seed); px = im.load()
        for y in range(size[1]):
            for x in range(size[0]):
                px[x, y] = shade(base, rnd.randint(-spread, spread))
    return im


def fill(im, x0, y0, x1, y1, colour, a=255):
    px = im.load(); w, h = im.size
    for y in range(max(0, y0), min(h, y1)):
        for x in range(max(0, x0), min(w, x1)):
            px[x, y] = shade(colour, 0, a)


def dot(im, x, y, colour, a=255):
    w, h = im.size
    if 0 <= x < w and 0 <= y < h:
        im.putpixel((x, y), shade(colour, 0, a))


def darken(im, x, y, k):
    w, h = im.size
    if 0 <= x < w and 0 <= y < h:
        r, g, b, a = im.getpixel((x, y)); im.putpixel((x, y), (max(0, min(255, r + k)), max(0, min(255, g + k)), max(0, min(255, b + k)), a))


def line(im, x0, y0, x1, y1, colour):
    n = max(abs(x1 - x0), abs(y1 - y0), 1)
    for i in range(n + 1):
        dot(im, round(x0 + (x1 - x0) * i / n), round(y0 + (y1 - y0) * i / n), colour)


# ------------------------------------------------------------------------------------------------ lettering
# Block capitals three wide and five high for the notices and the timetable; five by seven for the station's name.
SMALL = {
    'A': ['010', '101', '111', '101', '101'], 'B': ['110', '101', '110', '101', '110'], 'C': ['011', '100', '100', '100', '011'],
    'D': ['110', '101', '101', '101', '110'], 'E': ['111', '100', '110', '100', '111'], 'F': ['111', '100', '110', '100', '100'],
    'G': ['011', '100', '101', '101', '011'], 'H': ['101', '101', '111', '101', '101'], 'I': ['111', '010', '010', '010', '111'],
    'J': ['001', '001', '001', '101', '010'], 'K': ['101', '101', '110', '101', '101'], 'L': ['100', '100', '100', '100', '111'],
    'M': ['10001', '11011', '10101', '10001', '10001'], 'N': ['1001', '1101', '1011', '1001', '1001'], 'O': ['010', '101', '101', '101', '010'],
    'P': ['110', '101', '110', '100', '100'], 'Q': ['010', '101', '101', '110', '011'], 'R': ['110', '101', '110', '101', '101'],
    'S': ['011', '100', '010', '001', '110'], 'T': ['111', '010', '010', '010', '010'], 'U': ['101', '101', '101', '101', '111'],
    'V': ['101', '101', '101', '101', '010'], 'W': ['10001', '10001', '10101', '11011', '10001'], 'X': ['101', '101', '010', '101', '101'],
    'Y': ['101', '101', '010', '010', '010'], 'Z': ['111', '001', '010', '100', '111'], ' ': ['00', '00', '00', '00', '00'],
    '0': ['111', '101', '101', '101', '111'], '1': ['010', '110', '010', '010', '111'], '2': ['110', '001', '010', '100', '111'],
    '3': ['110', '001', '010', '001', '110'], '4': ['101', '101', '111', '001', '001'], '5': ['111', '100', '110', '001', '110'],
    '6': ['011', '100', '110', '101', '010'], '7': ['111', '001', '010', '010', '010'], '8': ['010', '101', '010', '101', '010'],
    '9': ['010', '101', '011', '001', '110'], ':': ['0', '1', '0', '1', '0'], '.': ['0', '0', '0', '0', '1'],
}
LARGE = {
    'A': ['01110', '11011', '11011', '11111', '11011', '11011', '11011'], 'S': ['01111', '11000', '11000', '01110', '00011', '00011', '11110'],
    'H': ['11011', '11011', '11011', '11111', '11011', '11011', '11011'], 'F': ['11111', '11000', '11000', '11110', '11000', '11000', '11000'],
    'O': ['01110', '11011', '11011', '11011', '11011', '11011', '01110'], 'R': ['11110', '11011', '11011', '11110', '11100', '11010', '11011'],
    'D': ['11110', '11011', '11011', '11011', '11011', '11011', '11110'],
}


def width(text, font=SMALL):
    return sum(len(font[c][0]) + 1 for c in text) - 1 if text else 0


def write(im, x, y, text, colour, font=SMALL):
    for c in text:
        rows = font[c]
        for r, row in enumerate(rows):
            for i, bit in enumerate(row):
                if bit == '1':
                    dot(im, x + i, y + r, colour)
        x += len(rows[0]) + 1


def centred(im, y, text, colour, x0=0, x1=None, font=SMALL):
    x1 = im.size[0] if x1 is None else x1
    write(im, x0 + (x1 - x0 - width(text, font)) // 2, y, text, colour, font)


# ------------------------------------------------------------------------------------------------ the station's materials
def wall_tile(variant):
    # Glazed subway tile, four courses of 2x4 tiles to a block in a running bond, grey grout, each tile its own shade of the glaze
    # with a bright top edge and a shaded foot. Two plain; one with a hair crack through two tiles; one with a little grime run down it.
    # 0.4.843: a tile that runs on into the next block has one shade in every look, the crack wanders, and both marks are rare.
    rnd = random.Random(80800 + variant % 2); same = random.Random(80808)
    im = new('#dcd8ca', 80810 + variant % 2, 2)
    for row in range(4):
        through = same.randint(-3, 2); tones = [through if row % 2 else rnd.randint(-5, 3), rnd.randint(-5, 3)]
        for x in range(16):
            t, u = (x + row % 2 * 4) // 8 % 2, (x + row % 2 * 4) % 8
            for v in range(4):
                if v == 3 or u == 7:
                    dot(im, x, row * 4 + v, shade('#8e8a7e', rnd.randint(-3, 3)))
                else:
                    darken(im, x, row * 4 + v, tones[t] + (12 if v == 0 else -10 if v == 2 else 6 if u == 0 else 0))
        dot(im, 1 + row % 2 * 4, row * 4, '#f6f4ec'); dot(im, 9 + row % 2 * 4, row * 4, '#f6f4ec')
    if variant == 2:
        im = tile_marks.drawn(im, (5, 4), (' -      ', ' ==     ', '  =-    ', '        ', '   =-   ', '    ==  ', '     -= ', '        ', '      - '), {'=': -52, '-': -28})
    if variant == 3:
        im = tile_marks.drawn(im, (4, 3), ('  -==-  ', ' -====- ', '  -==-  ', '  -=-   ', '   ==-  ', '   -=   ', '   -    ', '   --   ', '    -   '), {'=': -20, '-': -10})
    return im


def band_tile(variant):
    # The band: a raised bead of trim at top and foot, and between them a course of small square tiles in the band's green glaze.
    rnd = random.Random(80820 + variant % 2)
    im = new('#3c6a50', 80825 + variant % 2, 3)
    for x in range(16):
        dot(im, x, 0, '#76a688'); dot(im, x, 1, '#4c7a5e'); dot(im, x, 2, '#244232'); dot(im, x, 3, '#7a7668')
        dot(im, x, 12, '#7a7668'); dot(im, x, 13, '#76a688'); dot(im, x, 14, '#4c7a5e'); dot(im, x, 15, '#244232')
    for tx in range(4):
        for ty in range(2):
            x0, y0 = tx * 4, 4 + ty * 4; k = rnd.randint(-6, 5)
            for y in range(y0, y0 + 3):
                for x in range(x0, x0 + 3):
                    darken(im, x, y, k)
            for x in range(x0, x0 + 3):
                darken(im, x, y0, 14)
            for y in range(y0, y0 + 4):
                dot(im, x0 + 3, y, '#7a7668')
            for x in range(x0, x0 + 4):
                dot(im, x, y0 + 3, '#7a7668')
    if variant == 2:   # 0.4.843: a corner of one tile broken off to the clay, not a white square in the middle of it
        dot(im, 10, 6, '#b4a88e'); dot(im, 9, 6, '#a4987e'); dot(im, 10, 5, '#a4987e')
    return im


def floor(variant):
    # Worn terrazzo: a gray ground with small chips of light and dark stone set evenly in it. 0.4.843: the chips had been thrown down by chance, with black gum
    # in every block, so that the same knots of dark came back all over the platform. Now two looks are plain; in one more gum is trodden in, in one wet has dried.
    rnd = random.Random(80830 + variant % 2)
    im = new('#84807a', 80835 + variant % 2, 3)
    for n, (x, y) in enumerate(tile_marks.strewn(rnd, 34, 2)):
        c = ('#9e9a90', '#6b6760', '#928e85', '#a5a094', '#716d65')[n % 5]
        dot(im, x, y, c)
        if n % 4 == 0:
            dot(im, (x + 1) % 16, y, shade(c, -5))
    if variant == 2:
        im = tile_marks.drawn(im, (4, 3), ('gG      ', ' g      ', '        ', '        ', '        ', '        ', '      G ', '      gg'), {'G': rgb('#4c4843'), 'g': rgb('#5a564f')})
    if variant == 3:
        im = tile_marks.drawn(im, (3, 4), ('  ---     ', ' -===--   ', '-==--==-  ', ' -=---=-  ', '  -=-==-- ', '   ---  - '), {'=': -11, '-': -6})
    return im


def edge_top(variant):
    # The safety edge: truncated domes in rows on the warning strip's mustard ground, scuffed; some domes worn flat and dirty.
    rnd = random.Random(80840 + variant)
    im = new('#c2a23a', 80841 + variant, 4)
    for gy in range(4):
        for gx in range(4):
            x, y = gx * 4 + 1 + (gy % 2) * 2, gy * 4 + 1
            worn = variant == 1 and rnd.random() < .35
            dot(im, x % 16, y, '#e0c460' if not worn else '#a88c34'); dot(im, (x + 1) % 16, y, '#d2b44c')
            dot(im, x % 16, y + 1, '#d2b44c'); dot(im, (x + 1) % 16, y + 1, '#8e7428' if not worn else '#9a8030')
    for _ in range(6 + variant * 6):
        darken(im, rnd.randrange(16), rnd.randrange(16), -24)
    return im


def edge_side(variant):
    # The coping's face to the track: the strip's edge, a granite coping lip, then the platform wall's concrete, sooted toward the bed.
    rnd = random.Random(80843 + variant)
    im = new('#7e7a72', 80844 + variant, 4)
    for x in range(16):
        dot(im, x, 0, '#d8b84e'); dot(im, x, 1, '#a88a30')
        dot(im, x, 2, '#b2aea4'); dot(im, x, 3, '#9c988e'); dot(im, x, 4, '#5c5852')
        for y in range(9, 16):
            darken(im, x, y, -(y - 8) * 3)
    for _ in range(8):
        dot(im, rnd.randrange(16), rnd.randrange(2, 4), rnd.choice(['#c8c4ba', '#7a766c']))
    return im


def tunnel_wall(variant):
    # The tunnel's lining: poured concrete, the boards' lines still in it, black with years of brake dust and soot. 0.4.843: two are plain. In the further ones
    # soot has settled unevenly, a little lime has come out of the wall, or one form-tie's hole was left open. They had been two dashes, a dark stripe and two
    # white bars, each in every fourth or fifth block.
    im = new('#4b4945', 80855 + variant % 2, 3)
    tile_marks.grain(im, random.Random(80850 + variant % 2), 10, [y for y in range(16) if y not in (4, 5, 10, 11)], (-4, 4), across=True)
    for x in range(16):
        for y in (4, 10):
            darken(im, x, y, -7)
    if variant == 2:
        im = tile_marks.drawn(im, (2, 5), ('   ---    -  ', ' --==---=--  ', '--===-====-- ', '  --==---=-  ', '    --   --  '), {'=': -8, '-': -4})
    if variant == 3:
        im = tile_marks.drawn(im, (3, 10), ('-==--=--  ', ' -=-  -   ', '  -       ', '  -   -   ', '          '), {'=': 24, '-': 12})
    if variant == 4:
        im = tile_marks.drawn(im, (10, 7), ('hh', 'hs', 'l '), {'h': rgb('#232220'), 's': rgb('#302f2c'), 'l': 9})
    return im


def tunnel_cables(variant):
    # The lining with its cable run: three cables, black and greasy, slung along it on steel brackets.
    im = tunnel_wall(0)
    for x in (3, 11):
        for y in range(4, 12):
            dot(im, x, y, '#6a6c6e')
        dot(im, x, 4, '#8a8c8e'); dot(im, x - 1, 11, '#5a5c5e'); dot(im, x + 1, 11, '#5a5c5e')
    for y0 in (5, 7, 9):
        for x in range(16):
            sag = 1 if 5 < x < 10 else 0
            dot(im, x, y0 + sag, '#141416'); dot(im, x, y0 + sag + 1, '#26262a')
            if x % 5 == 2:
                dot(im, x, y0 + sag, '#3a3a40')
    return im


def tunnel_portal(variant):
    # The tunnel mouth's portal: heavier concrete in blocks, a chamfered arris down one side of each. 0.4.843: the scribbles of soot in every block are gone; the
    # last look has a loose trace of it.
    im = new('#605c56', 80865 + variant % 2, 3)
    tile_marks.grain(im, random.Random(80860 + variant % 2), 10, range(2, 16), (-4, 3), long=(3, 5))
    for y in range(16):
        dot(im, 0, y, shade('#726e66', y % 3 - 1)); dot(im, 1, y, shade('#57534d', y % 2))
    for x in range(1, 16):
        dot(im, x, 0, shade('#726e66', x % 3 - 1))
    if variant == 2:
        im = tile_marks.drawn(im, (4, 1), (' -===--  ', '--=====- ', ' -==-==- ', '  -=--=- ', '  -=- -  ', '   -=    ', '   -     '), {'=': -11, '-': -6})
    return im


def tunnel_mouth(variant):
    # The dark beyond the mouth: nearly black, the lining just there, and far off a glint of wet on a rail or a cable.
    im = new('#0e0e10', 80870 + variant, 2)
    if variant == 1:
        for x, y in ((5, 11), (6, 11), (10, 4)):
            dot(im, x, y, '#24262a')
    return im


def ceiling(variant):
    # The vault: concrete painted a cream that the soot has turned the color of weak tea. 0.4.843: the bolts, the round stain and the box on its pipe, which came
    # back in rows, are gone. In the further looks a little paint has flaked off, water has dried on it unevenly, or the concrete has a hair crack.
    im = new('#8c887c', 80885, 2)
    for n, (x, y) in enumerate(tile_marks.strewn(random.Random(80880), 16, 3)):
        darken(im, x, y, (-7, 5, -5)[n % 3])
    if variant == 1:
        im = tile_marks.drawn(im, (3, 5), ('  ++  ++  ', ' +ff++f+  ', '  fffffff+', ' ff-fff-  ', '  -  -ff  ', '       -  '), {'f': rgb('#7f7b71'), '+': 6, '-': -6})
    if variant == 2:
        im = tile_marks.drawn(im, (2, 3), ('     -- -   ', '  -......-  ', ' ..... ...- ', '-....  ...  ', '-..   ....- ', ' .... .. .- ', '  -.....-   ', '    - --    '), {'-': -13, '.': -6})
    if variant == 3:
        im = looks.crack(im, (2, 7), (1, 0), 11, 34, -24)
    return im


def ceiling_conduit(variant):
    # The vault with the lights' conduit along it, held up by straps.
    im = ceiling(0)
    for x in range(16):
        dot(im, x, 7, '#a2a4a2'); dot(im, x, 8, '#7a7c7a'); dot(im, x, 9, '#4e504e')
    for x in (3, 11):
        for y in range(6, 11):
            dot(im, x, y, '#5e605e')
        dot(im, x, 6, '#8e908e')
    return im


# The stones of the track bed: which pixels one covers beside its first.
STONES = ((), ((1, 0),), ((0, 1),), ((1, 0), (0, 1)), ((1, 0), (1, 1)), ((0, 1), (1, 1)), ((1, 0), (0, 1), (1, 1)))
def ballast(variant):
    # The track bed: dark crushed stone, black with oil and brake dust. 0.4.843: the stones lie evenly, and only the last look has a place where oil lies.
    rnd = random.Random(80890 + variant % 2)
    im = new('#2b2825', 80895 + variant % 2, 3)
    for n, (x, y) in enumerate(tile_marks.strewn(rnd, 26, 2.2)):
        c = ('#48443e', '#3b3733', '#4f4b45', '#353230', '#423e39')[n % 5]
        for u, v in ((0, 0),) + STONES[rnd.randrange(7)]:
            dot(im, (x + u) % 16, (y + v) % 16, shade(c, rnd.randint(-3, 3) - 7 * v))
        dot(im, x, y, shade(c, 9))
    if variant == 2:
        im = tile_marks.drawn(im, (3, 5), ('    -- -  ', '  --=--   ', '---==-=-- ', '   -===-- ', ' - -==-   ', '     -- - '), {'=': rgb('#1f1d1c'), '-': rgb('#262422')})
    return im


def ballast_ties(variant):
    # The bed under the rails: the ballast with the concrete sleepers in it, two to a block (where the rails' plates sit).
    rnd = random.Random(80900 + variant)
    im = ballast(1)
    if variant:   # 0.4.843: the same stones the other way round; in the bed's first picture few lie at its edge, which would show between two sleepers as a joint
        im = im.transpose(Image.Transpose.FLIP_LEFT_RIGHT)
    for x0 in (2, 10):
        for x in range(x0, x0 + 4):
            for y in range(16):
                dot(im, x, y, shade('#6c6862', rnd.randint(-4, 4) - (6 if x == x0 + 3 else 0)))
        for y in range(16):
            dot(im, x0 - 1, y, '#1c1a18')
        for y in (1, 6, 9, 14):
            dot(im, x0 + 1, y, '#3a3632'); dot(im, x0 + 2, y, '#3a3632')
    return im


def stair_concrete(variant):
    # The exit stair's concrete: smooth, scuffed, a pit or two.
    rnd = random.Random(80910 + variant)
    im = new('#8a8780', 80915 + variant, 3)
    for _ in range(9):
        darken(im, rnd.randrange(16), rnd.randrange(16), rnd.choice([-14, -8, 8]))
    return im


def stair_tread():
    # A tread: the concrete with a steel nosing at each step's edge and a strip of black grit behind it.
    im = stair_concrete(0)
    for y in (5, 13):
        for x in range(16):
            dot(im, x, y, '#2a2a2a' if (x * 7 + y) % 3 else '#4a4a48'); dot(im, x, y + 1, '#2a2a2a' if (x * 5 + y) % 4 else '#4a4a48')
            dot(im, x, y + 2, '#b8bab8' if x % 4 else '#8a8c8a')
    return im


def stair_riser():
    # A riser and a stair's side: the concrete, its nosing's steel lip along the top of each step.
    im = stair_concrete(1)
    for y in (0, 8):
        for x in range(16):
            dot(im, x, y, '#b8bab8'); dot(im, x, y + 1, '#6a6c6a')
    return im


# ------------------------------------------------------------------------------------------------ the train's materials
def car_body(variant):
    # Fluted stainless steel, the flutes running the carriage's length, one side of each bright and one in shade. 0.4.843: there are four flutes to a block, so that
    # they go on evenly from one to the next, and the riveted seam and the darkened foot, which stood in single blocks, are gone. Two are plain; in the others the
    # steel is dented a little, or dirt has settled in the flutes.
    rnd = random.Random(80920 + variant % 2)
    im = new('#a4a6a4', 80925 + variant % 2, 2)
    for y in range(16):
        for x in range(16):
            darken(im, x, y, (7, 2, -3, -8)[y % 4])
    for x, y in tile_marks.strewn(rnd, 5, 5):
        darken(im, x, y, -6); darken(im, (x + 1) % 16, y, -4)
    if variant == 2:
        im = tile_marks.drawn(im, (4, 5), ('  +++    ', ' +--=-+  ', '  -===-+ ', '   --=-  ', '     -   '), {'=': -17, '-': -9, '+': 8})
    if variant == 3:
        im = tile_marks.drawn(im, (3, 3), ('   -==-   ', '          ', '          ', '     -    ', '--===-    ', '          ', '          ', '    -     ', '   --=-==-'), {'=': -14, '-': -7})
    return im


def car_stripe(variant):
    # The body's lowest course: the flutes, a painted band along the carriage with a pinstripe at either side, and the skirt below.
    im = car_body(0)
    rnd = random.Random(80930 + variant)
    for x in range(16):
        dot(im, x, 3, '#e6e2d6')
        for y in range(4, 9):
            dot(im, x, y, shade('#8a2c26', rnd.randint(-4, 4) + (6 if y == 4 else -6 if y == 8 else 0)))
        dot(im, x, 9, '#e6e2d6')
        for y in range(13, 16):
            dot(im, x, y, shade('#3e403e', rnd.randint(-3, 3)))
    if variant == 1:   # scraped, some of it down to the steel
        im = tile_marks.drawn(im, (4, 5), ('   d s ', ' dssd  ', '  d    '), {'s': rgb('#a4a6a4'), 'd': rgb('#75302a')})
    return im


def car_window(variant):
    # A window: the body's steel round a black rubber gasket with rounded corners, and the glass in it: clear enough, dirtier toward its foot. Someone has
    # scratched at the second. 0.4.843: its lines had crossed one another and read as a sign; they are a few short ones side by side now.
    im = car_body(0)
    glass = (170, 186, 184, 80)
    for y in range(2, 14):
        for x in range(2, 14):
            corner = (x in (2, 13)) and (y in (2, 13))
            if corner:
                continue
            if x in (2, 13) or y in (2, 13) or (x in (3, 12) and y in (3, 12)):
                im.putpixel((x, y), (24, 24, 26, 255))
            else:
                a = glass[3] + max(0, y - 8) * 6
                im.putpixel((x, y), (glass[0] - max(0, y - 8) * 3, glass[1] - max(0, y - 8) * 3, glass[2] - max(0, y - 8) * 3, a))
    for x, y in ((4, 4), (5, 4), (4, 5)):
        im.putpixel((x, y), (230, 236, 234, 140))
    for x, y, a in ((5, 9, 120), (6, 8, 135), (7, 8, 120), (8, 7, 105)) if variant == 0 else ((5, 9, 130), (6, 8, 160), (7, 7, 135), (6, 11, 120), (7, 10, 150), (8, 9, 165), (9, 8, 150),
                                                                                              (10, 7, 115), (9, 11, 130), (10, 10, 120)):
        im.putpixel((x, y), (214, 222, 220, a))
    return im


def car_floor(variant):
    # The carriage floor: black rubber with ribs along the carriage. 0.4.840: it had been laid turned about, so that the ribs ran every way, with a paler band
    # and the same few dark dashes in every square. The ribs run one way now and the plain square is laid the most; in the further ones a heel has rubbed the
    # rubber black, a piece of gum is trodden into it, or the ribs are worn down.
    im = new('#3a3a3c', 80955, 2)
    for y in range(0, 16, 2):
        for x in range(16):
            darken(im, x, y, 10)
    at, rows = (((0, 0), ()), ((3, 9), ('.bbb....', 'bbbbbb..', '..bbbbb.', '....bb..')), ((10, 5), ('.gg', 'ggg', 'ggs')),
                ((4, 3), ('..wwwww...', 'wwwwwwwww.', '.wwwwwwwww', '...wwwwww.', '.....ww...')))[variant]
    for v, row in enumerate(rows):
        for u, c in enumerate(row):
            x, y = at[0] + u, at[1] + v
            if c == 'b':
                darken(im, x, y, -12 if y % 2 else -18)
            elif c == 'w':
                darken(im, x, y, 6 if y % 2 else 0)
            elif c in 'gs':
                dot(im, x, y, '#625e58' if c == 'g' else '#504d4a')
    return im


def sole_bar(im, rnd):
    # The carriage's frame along the top of the picture: a steel channel, its lip catching what light there is, a rivet here and there.
    for x in range(16):
        dot(im, x, 0, '#6e706c'); dot(im, x, 1, shade('#4c4e4c', rnd.randint(-3, 3))); dot(im, x, 2, shade('#424442', rnd.randint(-3, 3)))
        dot(im, x, 3, '#26282a')
    for x in (2, 13):
        dot(im, x, 1, '#7e807c'); dot(im, x, 2, '#2e3030')


def car_frame(variant):
    # Under a carriage's floor: the frame, and what hangs from it in the dark. A case of switchgear with its louvers; the brake's air
    # cylinder in its straps; two pipes and a slack cable.
    rnd = random.Random(80980 + variant)
    im = new('#17181a', 80985 + variant, 2)
    if variant == 0:
        fill(im, 2, 4, 13, 12, '#323432'); fill(im, 2, 4, 13, 4, '#484a48'); fill(im, 2, 12, 13, 12, '#1e2020')
        for y in range(6, 11, 2):
            for x in range(4, 9):
                dot(im, x, y, '#1a1c1c'); dot(im, x, y + 1, '#3e403e')
        dot(im, 11, 8, '#8a8c86'); dot(im, 11, 9, '#5a5c58')
        for x in (3, 12):
            dot(im, x, 5, '#5a5c58'); dot(im, x, 11, '#5a5c58')
    elif variant == 1:
        for y, c in ((5, '#3a3c3a'), (6, '#5c5e5a'), (7, '#4c4e4a'), (8, '#40423e'), (9, '#343634'), (10, '#282a28'), (11, '#1e2020')):
            for x in range(1, 15):
                dot(im, x, y, shade(c, rnd.randint(-2, 2)))
        for y in range(4, 12):
            dot(im, 4, y, '#262826'); dot(im, 11, y, '#262826')
        dot(im, 1, 5, '#17181a'); dot(im, 14, 5, '#17181a'); dot(im, 1, 11, '#17181a'); dot(im, 14, 11, '#17181a')
        dot(im, 8, 12, '#3e403e'); dot(im, 8, 13, '#5a3a24')
    else:
        for x in range(16):
            dot(im, x, 5, '#3c3e3c'); dot(im, x, 6, '#262826'); dot(im, x, 9, '#4a3a2c'); dot(im, x, 10, '#2a221c')
            dot(im, x, 7 + (2 if 5 <= x <= 10 else 1 if 3 <= x <= 12 else 0) + 4, '#0e0f10')
        for x in (3, 12):
            for y in range(4, 10):
                dot(im, x, y, '#2e302e')
    sole_bar(im, rnd)
    return im


def car_wheels(variant):
    # A wheel under the frame: its steel tire worn bright, the dished web, the axle box on its spring in front of it, the brake shoe at
    # one side. The second has oil down its web.
    rnd = random.Random(80990 + variant)
    im = new('#17181a', 80995 + variant, 2)
    for y in range(3, 16):
        for x in range(16):
            d = ((x - 7.5) ** 2 + (y - 9.5) ** 2) ** .5
            if d <= 6.6:
                dot(im, x, y, '#8a8c88' if d > 5.6 and y < 10 else '#5e605c' if d > 5.6 else shade('#3e3c38', rnd.randint(-3, 3)) if d > 2.6 else '#2c2c2a')
    for x, y in ((5, 6), (10, 6), (5, 13), (10, 13)):
        dot(im, x, y, '#2a2826')
    fill(im, 6, 7, 9, 11, '#4a4c48'); fill(im, 6, 7, 9, 7, '#6a6c66'); fill(im, 6, 11, 9, 11, '#262826')
    dot(im, 7, 9, '#7e807a'); dot(im, 8, 9, '#5a5c56')
    for y in range(4, 7):
        fill(im, 6, y, 9, y, '#565852' if y % 2 else '#2e302e')
    fill(im, 14, 6, 15, 12, '#2e2824'); dot(im, 14, 9, '#54483c')
    if variant == 1:
        for y in range(11, 15):
            dot(im, 7, y, '#141212'); dot(im, 6 + y % 2, y, '#1e1a18')
    sole_bar(im, rnd)
    return im


def car_roof_top(variant):
    # The roof from above: gray painted steel in sheets, a seam at the same place in every one, and on the second a vent beside it.
    im = new('#626462', 80965, 3)
    for y in range(16):
        dot(im, 7, y, '#4a4c4a')
    for x, y in tile_marks.strewn(random.Random(80960), 9, 4, lambda x, y: x != 7):
        darken(im, x, y, -6)
    if variant == 1:
        fill(im, 9, 5, 14, 11, '#525452')
        for y in range(6, 11, 2):
            for x in range(10, 13):
                dot(im, x, y, '#2e302e')
    return im


def car_ceiling(variant):
    # The ceiling inside: enamelled panels in an off-white, a seam between them, a row of screw heads.
    rnd = random.Random(80970 + variant)
    im = new('#d2cec2', 80975 + variant, 2)
    for x in range(16):
        dot(im, x, 0, '#a8a498'); dot(im, x, 15, '#bab6aa')
    for x in (2, 13):
        dot(im, x, 2, '#8a867a'); dot(im, x, 13, '#8a867a')
    if variant == 1:
        for _ in range(5):
            darken(im, rnd.randrange(16), rnd.randrange(3, 13), -10)
    return im


# ------------------------------------------------------------------------------------------------ fitting textures
def metal(seed=80980, base='#9a9c9a'):
    return new(base, seed, 4)


def dark_metal(seed=80981):
    return new('#3a3c3e', seed, 3)


def housing():
    # The tube light's housing: an enamelled steel trough, gone yellow, a fly or two dead in it.
    im = new('#c8c6bc', 80982, 3)
    for x in range(16):
        dot(im, x, 0, '#e0ded4'); dot(im, x, 15, '#8a887e')
    for x, y in ((5, 7), (11, 9)):
        dot(im, x, y, '#3a3630')
    return im


def tube(lit):
    # The tube: lit, a hard white, a little warmer at its ends; dead, grey glass with the ends burnt black.
    if lit:
        im = new('#fbf9ee', 80983, 2)
        for y in range(16):
            for x in (0, 1, 14, 15):
                dot(im, x, y, '#ece6cc')
        return im
    im = new('#8e8e88', 80984, 3)
    for y in range(16):
        for x in (0, 1, 2, 13, 14, 15):
            dot(im, x, y, '#3a3834')
    return im


def diffuser(lit):
    # A carriage's roof light: a long ribbed diffuser between two strips of ceiling, lit or dark.
    im = car_ceiling(0)
    for y in range(4, 12):
        for x in range(16):
            if lit:
                dot(im, x, y, '#fffbea' if x % 2 else '#f2ecd6')
            else:
                dot(im, x, y, '#6a6a66' if x % 2 else '#5a5a56')
    for x in range(16):
        dot(im, x, 3, '#8a867a'); dot(im, x, 12, '#8a867a')
    return im


def rail_steel():
    # The rail: its head worn bright by the wheels, its web and foot rust-brown.
    im = new('#6a4a36', 80985, 4)
    for y in range(16):
        for x in range(16):
            if x < 5:
                dot(im, x, y, shade('#c8cacc', random.Random(80986 + x * 16 + y).randint(-6, 6)))
    return im


def sleeper():
    # A concrete sleeper's top, grimed.
    return new('#6a665e', 80987, 4)


def tie_plate():
    return new('#3e3c3a', 80988, 3)


def cover_board():
    # The third rail's cover: a board of grey fiberglass, weathered, a stencilled band of warning hatch along it.
    im = new('#8a8676', 80989, 4)
    for x in range(16):
        for y in range(16):
            if 6 <= y <= 9 and (x + y) % 4 < 2:
                dot(im, x, y, '#c8a838')
    return im


def insulator():
    return new('#5a4436', 80990, 4)


def bench_slats():
    # The bench's slats: perforated steel, painted, the paint worn to bright metal where people sit.
    im = new('#566468', 80991, 3)
    for y in range(16):
        if y % 4 == 3:
            for x in range(16):
                dot(im, x, y, '#1e2224')
        else:
            for x in range(1, 16, 3):
                if y % 4 == 1:
                    dot(im, x, y, '#2a3032')
    for x in range(5, 11):
        for y in range(16):
            if y % 4 != 3:
                darken(im, x, y, 10)
    return im


def bench_frame():
    return new('#2e3234', 80992, 3)


def seat_shell():
    # A carriage seat: molded fiberglass, two sitting places to a block, each a hollow worn paler in the middle.
    im = new('#b8782e', 80993, 3)
    for x in range(16):
        for y in range(16):
            cx = 3.5 if x < 8 else 11.5
            d = abs(x - cx)
            darken(im, x, y, int(-d * 3) + (6 if d < 2 else 0))
        dot(im, 7, x, '#7a4c1c'); dot(im, 8, x, '#8a5a24')
    return im


def seat_metal():
    return new('#7a7c7e', 80994, 3)


def frame_metal():
    # The aluminium frames of the notice and the timetable, and the sign's edge.
    im = new('#a6a8a6', 80995, 3)
    for x in range(16):
        dot(im, x, 0, '#c8cac8'); dot(im, x, 15, '#7a7c7a')
    return im


def framed(seed, paper):
    # A frame of aluminium round a sheet, the glass over it catching the light in one corner.
    im = new(paper, seed, 2, (64, 64))
    for i in range(64):
        for d in range(3):
            c = ['#c2c4c2', '#9a9c9a', '#6e706e'][d]
            dot(im, i, d, c); dot(im, d, i, c); dot(im, i, 63 - d, ['#7a7c7a', '#8a8c8a', '#5a5c5a'][d]); dot(im, 63 - d, i, ['#7a7c7a', '#8a8c8a', '#5a5c5a'][d])
    for i in range(3, 61):
        darken(im, i, 3, -14); darken(im, 3, i, -14)
    for i in range(8):
        darken(im, 52 + i, 4 + i, 18); darken(im, 51 + i, 4 + i, 10)
    return im


NOTICES = [
    ['NO WAY ACROSS', 'EXCEPT THROUGH', 'THE TRAIN.', '', 'THE EXIT IS', 'ON THE FAR', 'PLATFORM.'],
    ['KEEP BACK', 'FROM THE EDGE.', 'DO NOT WALK', 'ON THE LINE.', '', 'STAND CLEAR', 'OF THE DOORS.'],
]


def notice(stage):
    # The line's notice in its frame: a black header bar with NOTICE in it, then block lettering on a cream sheet. The first is the
    # notice to passengers (the source's own words); the second, its second sheet.
    im = framed(81000 + stage, '#e8e2d0')
    fill(im, 4, 4, 60, 12, '#1c1c1e')
    centred(im, 5, 'NOTICE', '#ece8dc', 4, 60)
    for i, text in enumerate(NOTICES[stage]):
        assert width(text) <= 56, text
        centred(im, 16 + i * 6, text, '#202022', 4, 60)
    for x in range(6, 58):
        if x % 3:
            dot(im, x, 59, '#9a968a')
    return im


def timetable():
    # The timetable: DEPARTURES over TO ASHFORD, then five departures, every one at the same minute, and beside each a plan of the
    # train's five carriages seen from above, far side up: a tick over a far door that opens onto the platform, a hollow mark over
    # the one onto the track, ticks under the near doors that open, and a bar where an end door is locked. Drawn from the timetable.
    im = framed(81010, '#ece6d4')
    fill(im, 4, 4, 60, 12, '#1c1c1e')
    centred(im, 5, 'DEPARTURES', '#ece8dc', 4, 60)
    centred(im, 14, 'TO ' + STATION, '#202022', 4, 60)
    for x in range(5, 59):
        dot(im, x, 20, '#8a867a')
    for row, (near, plat, track, locked) in enumerate(TURNS):
        y = 22 + row * 7
        write(im, 4, y + 1, '12:04', '#202022')
        for car in range(5):
            x0 = 22 + car * 8
            fill(im, x0, y + 2, x0 + 7, y + 6, '#c8c6bc')
            for x in range(x0, x0 + 7):
                dot(im, x, y + 2, '#3a3c3a'); dot(im, x, y + 5, '#3a3c3a')
            for yy in (y + 3, y + 4):
                dot(im, x0, yy, '#3a3c3a'); dot(im, x0 + 6, yy, '#3a3c3a')
            for side in (0, 1):
                dx = 1 if side == 0 else 5
                if (car, side) == plat:
                    dot(im, x0 + dx, y, '#1a1a1c'); dot(im, x0 + dx, y + 1, '#1a1a1c'); dot(im, x0 + dx, y + 2, '#ece6d4')
                elif (car, side) == track:
                    for ddx, ddy in ((-1, 0), (1, 0), (0, 1), (-1, 2), (1, 2)):
                        dot(im, x0 + dx + ddx, y + ddy - 1 if ddy == 2 else y + ddy, '#8a2a24')
                    dot(im, x0 + dx, y + 2, '#8a2a24')
            if car in near:
                dot(im, x0 + 3, y + 5, '#ece6d4'); dot(im, x0 + 3, y + 6, '#1a1a1c')
            if car < 4:
                gx = x0 + 7
                if car == locked:
                    for yy in range(y + 1, y + 7):
                        dot(im, gx, yy, '#1a1a1c')
                else:
                    dot(im, gx, y + 3, '#6a6c6a'); dot(im, gx, y + 4, '#6a6c6a')
    for x in range(5, 59):
        if x % 3:
            dot(im, x, 59, '#9a968a')
    return im


def name_sign():
    # The station's name: a plain enamelled plate, black, a fine white line inset from its edge, the name in tall white capitals.
    im = new('#18181a', 81020, 2, (48, 16))
    for x in range(1, 47):
        dot(im, x, 1, '#d8d6ce'); dot(im, x, 14, '#d8d6ce')
    for y in range(1, 15):
        dot(im, 1, y, '#d8d6ce'); dot(im, 46, y, '#d8d6ce')
    for x in range(48):
        dot(im, x, 0, '#4a4a4c'); dot(im, x, 15, '#0a0a0a')
    centred(im, 4, STATION, '#f0eee6', 0, 48, LARGE)
    for x, y in ((3, 3), (44, 12)):
        dot(im, x, y, '#5a5a5a')
    return im


def ladder():
    # Steel rungs between two flat stiles, painted once, rusted since; the gaps between see through to the wall.
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0)); rnd = random.Random(81030)
    for y in range(16):
        for x in (1, 2, 13, 14):
            dot(im, x, y, shade('#5a5e60', rnd.randint(-5, 5) + (8 if x in (1, 13) else 0)))
    for y in (2, 6, 10, 14):
        for x in range(3, 13):
            dot(im, x, y, shade('#6e7274', rnd.randint(-5, 5))); dot(im, x, y + 1, shade('#3e4244', rnd.randint(-3, 3)))
    for x, y in ((6, 6), (7, 7), (10, 14), (2, 9), (13, 4)):
        dot(im, x, y, '#7a4a2a')
    return im


def grille(chained):
    # The folding gate: flat steel bars upright every four pixels, the lattice crossing between them, open to see through.
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for x in range(16):
        dot(im, x, 0, '#4a4e50'); dot(im, x, 15, '#3a3e40')
    for x in (0, 4, 8, 12):
        for y in range(16):
            dot(im, x, y, '#6a6e70'); dot(im, x + 1, y, '#4a4e50')
    for x0 in (0, 4, 8, 12):
        for i in range(4):
            dot(im, x0 + 1 + i, 1 + i, '#5a5e60'); dot(im, x0 + 1 + i, 7 - i, '#5a5e60')
            dot(im, x0 + 1 + i, 8 + i, '#5a5e60'); dot(im, x0 + 1 + i, 14 - i, '#5a5e60')
    if chained:
        for x in range(16):
            dot(im, x, 7 + (x % 2), '#8a8c8a' if x % 2 else '#6a6c6a')
        fill(im, 6, 8, 10, 12, '#4a4a46'); dot(im, 7, 7, '#9a9c9a'); dot(im, 8, 7, '#9a9c9a'); dot(im, 8, 10, '#1a1a1a')
    return im


def grille_folded():
    # The gate folded back: its bars stacked close, the lattice closed up between them.
    im = new('#4a4e50', 81031, 3)
    for x in range(16):
        for y in range(16):
            if x % 2 == 0:
                darken(im, x, y, 18)
    return im


def door():
    # A carriage's doors, 16 wide and 32 high: two stainless leaves meeting at a black rubber edge, each with a tall window in its
    # gasket, a kick plate along the foot, the meeting edge's rubber worn grey at hand height.
    im = new('#a8aaa8', 81040, 3, (16, 32))
    for y in range(32):
        for x in range(16):
            if y % 3 == 0:
                darken(im, x, y, 6)
        dot(im, 7, y, '#1a1a1c'); dot(im, 8, y, '#1a1a1c'); dot(im, 0, y, '#7a7c7a'); dot(im, 15, y, '#7a7c7a')
    for x0 in (2, 10):
        for y in range(5, 19):
            for x in range(x0 - 1, x0 + 5):
                edge = x in (x0 - 1, x0 + 4) or y in (5, 18)
                if edge and not ((x in (x0 - 1, x0 + 4)) and (y in (5, 18))):
                    im.putpixel((x, y), (24, 24, 26, 255))
                elif not edge:
                    k = max(0, y - 13) * 4
                    im.putpixel((x, y), (168 - k, 184 - k, 182 - k, 84 + k * 2))
        im.putpixel((x0, 6), (230, 236, 234, 150))
    for y in range(26, 32):
        for x in range(1, 15):
            if x not in (7, 8):
                dot(im, x, y, shade('#7a7c7e', -2 if y % 2 else 4))
    for y in (14, 15, 16):
        dot(im, 7, y, '#4a4a4c'); dot(im, 8, y, '#4a4a4c')
    return im


def door_edge():
    # A leaf slid back into the wall: its edge, steel with the black rubber along it.
    im = new('#a8aaa8', 81041, 3)
    for y in range(16):
        for x in range(8, 16):
            dot(im, x, y, '#1a1a1c')
    return im


def rubber():
    return new('#1c1c1e', 81042, 2)


def glass_edge():
    return car_body(1)


# ------------------------------------------------------------------------------------------------ models
def element(lo, hi, textures, uv=None, light=None, turn=()):
    faces = {}
    keys = ['north', 'south', 'east', 'west', 'up', 'down']
    if 'all' in textures:
        textures = {**{k: textures['all'] for k in keys}, **{k: v for k, v in textures.items() if k != 'all'}}
    for k in keys:
        if k in textures:
            face = {'texture': '#' + textures[k]}
            if uv and k in uv:
                face['uv'] = uv[k]
            if k in turn:
                face['rotation'] = 90
            faces[k] = face
    e = {'from': lo, 'to': hi, 'faces': faces}
    if light:
        e['shade'] = False; e['neoforge_data'] = {'block_light': light, 'sky_light': light}
    return e


def model(elements, textures, particle, render='cutout'):
    def where(v):
        return v if ':' in v else P + v
    m = {'ambientocclusion': False, 'textures': {**{k: where(v) for k, v in textures.items()}, 'particle': where(particle)}, 'elements': elements}
    if render:
        m['render_type'] = 'minecraft:' + render
    return m


def tube_light_model(stage):
    lit = stage == 0
    t = {'h': 'housing', 't': 'tube_lit' if lit else 'tube_dead', 'm': 'metal'}
    e = [element([1, 14, 5], [15, 16, 11], {'all': 'h'}),
         element([2, 12.5, 6.5], [14, 14, 9.5], {'north': 't', 'south': 't', 'down': 't', 'east': 't', 'west': 't'}, light=15 if lit else None)]
    return model(e, t, 'housing')


def car_lamp_model(stage):
    t = {'d': 'diffuser_lit' if stage == 0 else 'diffuser_dark', 'r': 'car_roof_top_0', 's': 'car_body_0'}
    e = [element([0, 0.01, 0], [16, 16, 16], {'up': 'r', 'north': 's', 'south': 's', 'east': 's', 'west': 's'}),
         element([0, 0, 0], [16, 0.01, 16], {'down': 'd'}, light=15 if stage == 0 else None)]
    return model(e, t, 'diffuser_dark', None)


def rail_piece(lo, hi, u, up=True):
    """A length of the rail: its picture is drawn along the rail from top to bottom, so every face takes a strip of it as wide as the face is high, from
    the column `u` on, laid down along the rail."""
    faces = ('up', 'north', 'south') if up else ('north', 'south')
    wide = {'up': hi[2] - lo[2], 'north': hi[1] - lo[1], 'south': hi[1] - lo[1]}
    return element(lo, hi, {f: 'r' for f in faces}, uv={f: [u, 0, u + wide[f], 16] for f in faces}, turn=faces)


def rail_model(stage):
    t = {'s': 'sleeper', 'p': 'tie_plate', 'r': 'rail_steel', 'c': 'cover_board', 'i': 'insulator'}
    e = []
    for x0 in (2, 10):
        e.append(element([x0, 0, 0], [x0 + 4, 1, 16], {'up': 's', 'north': 's', 'south': 's', 'east': 's', 'west': 's'}))
        e.append(element([x0, 1, 5], [x0 + 4, 1.5, 11], {'up': 'p', 'north': 'p', 'south': 'p', 'east': 'p', 'west': 'p'}))
    e.append(rail_piece([0, 1.5, 6.5], [16, 2.5, 9.5], 6))
    e.append(rail_piece([0, 2.5, 7.5], [16, 4, 8.5], 11, up=False))
    e.append(rail_piece([0, 4, 7], [16, 5, 9], 1))
    if stage == 1:
        for x0 in (3, 11):
            e.append(element([x0, 1, 1], [x0 + 2, 4, 3], {'north': 'i', 'south': 'i', 'east': 'i', 'west': 'i', 'up': 'i'}))
        e.append(rail_piece([0, 4, 1], [16, 5, 3], 2))
        e.append(element([0, 6, 0], [16, 7, 4.5], {'up': 'c', 'north': 'c', 'south': 'c', 'down': 'c'}))
        for x0 in (1, 13):
            e.append(element([x0, 5, 3.5], [x0 + 2, 6, 4.5], {'north': 'i', 'south': 'i', 'east': 'i', 'west': 'i'}))
    return model(e, t, 'sleeper')


def bench_model():
    t = {'s': 'bench_slats', 'f': 'bench_frame'}
    e = [element([1, 0, 5], [3, 7, 13], {'all': 'f'}), element([13, 0, 5], [15, 7, 13], {'all': 'f'}),
         element([0, 7, 4], [16, 8, 13], {'up': 's', 'down': 's', 'north': 'f', 'east': 'f', 'west': 'f'}),
         element([0, 8, 13], [16, 15, 14], {'north': 's', 'south': 's', 'up': 'f', 'east': 'f', 'west': 'f'}),
         element([1, 7, 13], [3, 8, 14], {'all': 'f'}), element([13, 7, 13], [15, 8, 14], {'all': 'f'})]
    return model(e, t, 'bench_frame')


def seat_model():
    t = {'s': 'seat_shell', 'm': 'seat_metal'}
    e = [element([0, 5, 3], [16, 7, 15], {'up': 's', 'north': 's', 'down': 'm', 'east': 's', 'west': 's'}),
         element([0, 7, 14], [16, 15, 16], {'north': 's', 'up': 's', 'east': 's', 'west': 's', 'south': 'm'}),
         element([3, 0, 12], [13, 5, 15], {'north': 'm', 'east': 'm', 'west': 'm', 'south': 'm'})]
    return model(e, t, 'seat_shell')


def board_model(face, render='cutout'):
    t = {'f': face, 'm': 'frame_metal'}
    e = [element([0, 0, 14], [16, 16, 16], {'north': 'f', 'south': 'm', 'east': 'm', 'west': 'm', 'up': 'm', 'down': 'm'})]
    return model(e, t, face)


def name_sign_model(stage):
    t = {'f': 'name_sign', 'm': 'frame_metal'}
    u0, u1 = 16 * stage / 3, 16 * (stage + 1) / 3
    faces = {'north': 'f', 'south': 'm', 'up': 'm', 'down': 'm'}
    if stage == 0:
        faces['west'] = 'm'
    if stage == 2:
        faces['east'] = 'm'
    e = [element([0, 0, 14], [16, 16, 16], faces, uv={'north': [round(u0, 4), 0, round(u1, 4), 16]})]
    return model(e, t, 'frame_metal')


def ladder_model():
    t = {'l': 'ladder'}
    e = [element([0, 0, 14.5], [16, 16, 15.5], {'north': 'l', 'south': 'l'})]
    return model(e, t, 'ladder')


def grille_model(stage):
    if stage == 1:
        t = {'g': 'grille_folded', 'm': 'frame_metal'}
        e = [element([0, 0, 6], [4, 16, 10], {'north': 'g', 'south': 'g', 'east': 'g', 'west': 'm', 'up': 'm', 'down': 'm'})]
        return model(e, t, 'grille_folded')
    t = {'g': 'grille_chained' if stage == 2 else 'grille', 'm': 'frame_metal'}
    e = [element([0, 0, 7.5], [16, 16, 8.5], {'north': 'g', 'south': 'g'}),
         element([0, 15, 7], [16, 16, 9], {'up': 'm', 'down': 'm', 'north': 'm', 'south': 'm'}, uv={'north': [0, 0, 16, 1], 'south': [0, 0, 16, 1]})]
    return model(e, t, 'frame_metal')


def door_model(stage):
    upper = stage % 2 == 1
    v = [0, 0, 16, 8] if upper else [0, 8, 16, 16]
    back = [16, 0, 0, 8] if upper else [16, 8, 0, 16]
    if stage < 2:
        t = {'d': 'door', 'r': 'rubber'}
        e = [element([0, 0, 7], [16, 16, 9], {'north': 'd', 'south': 'd', 'east': 'r', 'west': 'r', **({'up': 'r'} if upper else {'down': 'r'})},
                     uv={'north': v, 'south': back})]
        return model(e, t, 'rubber', 'translucent')
    t = {'e': 'door_edge', 'r': 'rubber'}
    e = [element([0, 0, 5.5], [1.5, 16, 10.5], {'north': 'e', 'south': 'e', 'east': 'r', **({'up': 'r'} if upper else {'down': 'r'})}),
         element([14.5, 0, 5.5], [16, 16, 10.5], {'north': 'e', 'south': 'e', 'west': 'r', **({'up': 'r'} if upper else {'down': 'r'})},
                 uv={'north': [16, 0, 0, 16], 'south': [16, 0, 0, 16]})]
    return model(e, t, 'rubber')


def fitting_models():
    m = {'bench_0': bench_model(), 'seat_0': seat_model(), 'notice_0': board_model('notice_0'), 'notice_1': board_model('notice_1'),
         'timetable_0': board_model('timetable'), 'ladder_0': ladder_model()}
    for s in range(2):
        m[f'tube_light_{s}'] = tube_light_model(s); m[f'car_lamp_{s}'] = car_lamp_model(s); m[f'rail_{s}'] = rail_model(s)
    for s in range(3):
        m[f'name_sign_{s}'] = name_sign_model(s); m[f'grille_{s}'] = grille_model(s)
    for s in range(4):
        m[f'door_{s}'] = door_model(s)
    return m


# ------------------------------------------------------------------------------------------------ materials and their variants
# name: (drawer, how many, weights, model kind). A material's variants are picked by position, the plain ones most often.
# 0.4.843: a mark comes about once in twenty blocks; it had been once in three, and whoever looked along the platform could count them.
MATERIALS = {
    'wall_tile': (wall_tile, 4, [18, 18, 1, 1]),
    'band_tile': (band_tile, 3, [10, 10, 1]),
    'floor': (floor, 4, [16, 16, 1, 1]),
    'edge': (None, 2, [3, 2]),
    'tunnel_wall': (tunnel_wall, 5, [14, 14, 3, 1, 1]),
    'tunnel_cables': (tunnel_cables, 1, [1]),
    'tunnel_portal': (tunnel_portal, 3, [6, 6, 1]),
    'tunnel_mouth': (tunnel_mouth, 2, [5, 1]),
    'ceiling': (ceiling, 4, [66, 1, 1, 1]),
    'ceiling_conduit': (ceiling_conduit, 1, [1]),
    'ballast': (ballast, 3, [8, 8, 1]),
    'ballast_ties': (ballast_ties, 2, [1, 1]),
    'stair_concrete': (stair_concrete, 2, [1, 1]),
    'car_body': (car_body, 4, [12, 12, 1, 2]),
    'car_stripe': (car_stripe, 2, [9, 1]),
    'car_floor': (car_floor, 4, [12, 1, 1, 1]),
    'car_frame': (car_frame, 3, [2, 1, 2]),
    'car_wheels': (car_wheels, 2, [3, 1]),
    'car_roof': (None, 2, [6, 1]),
    'car_window': (car_window, 2, [6, 1]),
}
# Isotropic materials are also turned about by position (the ballast, the paving, the vault, the dark).
TURNED = {'ballast', 'floor', 'ceiling', 'tunnel_mouth'}


def textures():
    out = {}
    for name, (draw, n, _) in MATERIALS.items():
        for i in range(n):
            if name == 'edge':
                out[f'block/other_platform/edge_top_{i}.png'] = edge_top(i); out[f'block/other_platform/edge_side_{i}.png'] = edge_side(i)
            elif name == 'car_roof':
                out[f'block/other_platform/car_roof_top_{i}.png'] = car_roof_top(i); out[f'block/other_platform/car_ceiling_{i}.png'] = car_ceiling(i)
            else:
                out[f'block/other_platform/{name}_{i}.png'] = draw(i)
    faces = {
        'stair_tread': stair_tread(), 'stair_riser': stair_riser(),
        'housing': housing(), 'tube_lit': tube(True), 'tube_dead': tube(False), 'metal': metal(),
        'diffuser_lit': diffuser(True), 'diffuser_dark': diffuser(False),
        'rail_steel': rail_steel(), 'sleeper': sleeper(), 'tie_plate': tie_plate(), 'cover_board': cover_board(), 'insulator': insulator(),
        'bench_slats': bench_slats(), 'bench_frame': bench_frame(), 'seat_shell': seat_shell(), 'seat_metal': seat_metal(),
        'frame_metal': frame_metal(), 'notice_0': notice(0), 'notice_1': notice(1), 'timetable': timetable(), 'name_sign': name_sign(),
        'ladder': ladder(), 'grille': grille(False), 'grille_chained': grille(True), 'grille_folded': grille_folded(),
        'door': door(), 'door_edge': door_edge(), 'rubber': rubber(),
    }
    for name, im in faces.items():
        out[f'block/other_platform/{name}.png'] = im
    return out


KINDS = ['tube_light', 'car_lamp', 'rail', 'bench', 'seat', 'notice', 'timetable', 'name_sign', 'ladder', 'grille', 'door']
STAGES = {'tube_light': 2, 'car_lamp': 2, 'rail': 2, 'notice': 2, 'name_sign': 3, 'grille': 3, 'door': 4}
STAGE_MAX = 4
FACING_Y = {'north': 0, 'east': 90, 'south': 180, 'west': 270}
NAMES = {'platform_fitting': 'Station Fitting', 'platform_wall_tile': 'Subway Tile', 'platform_band_tile': 'Tile Band',
         'platform_floor': 'Platform Paving', 'platform_edge': 'Platform Edge', 'platform_tunnel_wall': 'Tunnel Lining',
         'platform_tunnel_cables': 'Tunnel Cable Run', 'platform_tunnel_portal': 'Tunnel Portal', 'platform_tunnel_mouth': 'Tunnel Mouth',
         'platform_ceiling': 'Station Ceiling', 'platform_ceiling_conduit': 'Ceiling Conduit', 'platform_ballast': 'Track Ballast',
         'platform_ballast_ties': 'Track Ties', 'platform_stair_concrete': 'Stair Concrete', 'platform_stair_tread': 'Station Stair Treads',
         'platform_car_body': 'Train Body', 'platform_car_stripe': 'Train Stripe', 'platform_car_floor': 'Train Floor',
         'platform_car_frame': 'Train Underframe', 'platform_car_wheels': 'Train Wheels',
         'platform_car_roof': 'Train Roof', 'platform_car_window': 'Train Window'}


def stairs_state(name):
    base = {'east': 0, 'south': 90, 'west': 180, 'north': 270}; v = {}
    for f in ['east', 'north', 'south', 'west']:
        for half in ['bottom', 'top']:
            for shape in ['inner_left', 'inner_right', 'outer_left', 'outer_right', 'straight']:
                suffix = '' if shape == 'straight' else '_' + shape.split('_')[0]
                y = base[f]
                if shape != 'straight':
                    y += (-90 if shape.endswith('left') else 0) if half == 'bottom' else (0 if shape.endswith('left') else 90)
                e = {'model': NS + f'block/{name}{suffix}', 'uvlock': True}
                if half == 'top':
                    e['x'] = 180
                if y % 360:
                    e['y'] = y % 360
                v[f'facing={f},half={half},shape={shape}'] = e
    return {'variants': v}


def material_model(name, i):
    if name == 'edge':
        return {'parent': 'minecraft:block/cube_bottom_top', 'textures': {'top': P + f'edge_top_{i}', 'side': P + f'edge_side_{i}', 'bottom': P + 'floor_0'}}
    if name == 'car_roof':
        return {'parent': 'minecraft:block/cube_bottom_top', 'textures': {'top': P + f'car_roof_top_{i}', 'side': P + 'car_body_0', 'bottom': P + f'car_ceiling_{i}'}}
    m = {'parent': 'minecraft:block/cube_all', 'textures': {'all': P + f'{name}_{i}'}}
    if name == 'car_window':
        m['render_type'] = 'minecraft:translucent'
    return m


def files():
    out = {}
    for name, (_, n, weights) in MATERIALS.items():
        listed = []
        for i in range(n):
            out[f'models/block/platform_{name}_{i}.json'] = material_model(name, i)
            for y in ((0, 90, 180, 270) if name in TURNED else (0,)):
                v = {'model': NS + f'block/platform_{name}_{i}', 'weight': weights[i]}
                if y:
                    v['y'] = y
                listed.append(v)
        out[f'blockstates/platform_{name}.json'] = {'variants': {'': listed if len(listed) > 1 else {'model': listed[0]['model']}}}
    t = {'bottom': P + 'stair_concrete_0', 'top': P + 'stair_tread', 'side': P + 'stair_riser'}
    for suffix, parent in (('', 'stairs'), ('_inner', 'inner_stairs'), ('_outer', 'outer_stairs')):
        out[f'models/block/platform_stair_tread{suffix}.json'] = {'parent': 'minecraft:block/' + parent, 'textures': t}
    out['blockstates/platform_stair_tread.json'] = stairs_state('platform_stair_tread')
    for key, obj in fitting_models().items():
        out[f'models/block/other_platform/{key}.json'] = obj
    variants = {}
    for kind in KINDS:
        for facing, y in FACING_Y.items():
            for stage in range(STAGE_MAX):
                drawn = stage if stage < STAGES.get(kind, 1) else 0
                v = {'model': NS + f'block/other_platform/{kind}_{drawn}'}
                if y:
                    v['y'] = y
                variants[f'facing={facing},kind={kind},stage={stage}'] = v
    out['blockstates/platform_fitting.json'] = {'variants': variants}
    return out


def sheet(images, path):
    # Every texture eight times up on a grey ground, labelled, in rows.
    scale, pad, label = 8, 12, 14
    items = sorted(images.items(), key=lambda kv: (kv[1].size[1], kv[0]))
    rows, row, x, maxw = [], [], 0, 1800
    for rel, im in items:
        w = im.size[0] * scale + pad
        if row and x + w > maxw:
            rows.append(row); row, x = [], 0
        row.append((rel, im)); x += w
    rows.append(row)
    height = sum(max(im.size[1] for _, im in r) * scale + pad + label for r in rows) + pad
    out = Image.new('RGBA', (maxw + pad, height), (58, 58, 62, 255)); d = ImageDraw.Draw(out)
    y = pad
    for r in rows:
        x = pad
        for rel, im in r:
            big = im.resize((im.size[0] * scale, im.size[1] * scale), Image.NEAREST)
            checker = Image.new('RGBA', big.size, (40, 40, 44, 255))
            out.paste(Image.alpha_composite(checker, big), (x, y + label))
            d.text((x, y), Path(rel).stem, fill=(230, 230, 230, 255))
            x += big.size[0] + pad
        y += max(im.size[1] for _, im in r) * scale + pad + label
    Path(path).parent.mkdir(parents=True, exist_ok=True); out.save(path)


def main():
    args = argparse.ArgumentParser()
    args.add_argument('--check', action='store_true')
    args.add_argument('--out', default=None, help='write under this directory instead of the mod (for a look before it goes in)')
    args.add_argument('--sheet', default=None, help='also write a contact sheet of every texture here')
    opts = args.parse_args()
    check = opts.check
    base = Path(opts.out) / 'assets/the_oldest_house' if opts.out else A
    images, data = textures(), files()
    models = fitting_models()
    for kind in KINDS:
        for stage in range(STAGES.get(kind, 1)):
            assert f'{kind}_{stage}' in models, (kind, stage)
    for key, obj in data.items():
        for tex in obj.get('textures', {}).values():
            if tex.startswith(P):
                assert f'block/other_platform/{tex[len(P):]}.png' in images, (key, tex)
    # The timetable is the controller's: five turns, one door onto the platform and one onto the track in each, never the same door.
    assert len(TURNS) == 5 and all(t[1] != t[2] for t in TURNS)
    assert models['tube_light_0'] != models['tube_light_1'] and models['door_0'] != models['door_2'] and models['grille_0'] != models['grille_1']
    for rel, im in images.items():
        path = base / 'textures' / rel
        if check:
            with Image.open(path) as actual:
                assert actual.convert('RGBA').tobytes() == im.tobytes(), rel
        else:
            path.parent.mkdir(parents=True, exist_ok=True); im.save(path, optimize=True)
    for rel, obj in data.items():
        path = base / rel
        if check:
            assert json.loads(path.read_text()) == flicker.settled(obj), rel
        else:
            path.parent.mkdir(parents=True, exist_ok=True); path.write_text(flicker.dumps(obj, indent=2) + '\n')
    if opts.sheet:
        sheet(images, opts.sheet)
    print(('Verified' if check else 'Drew') + f' the other platform: {len(images)} textures, {len(data)} models and states.')


if __name__ == '__main__':
    main()

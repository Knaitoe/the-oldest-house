"""Until Evening (0.4.770): the night coach's and Lowry Transfer's fittings, and the things a reader is handed on the ride in.

16x16 textures in vanilla's manner, from small palettes with per-pixel noise and fixed seeds:
- the coach: a seat in blue moquette with a cream headrest cover, the driver's black vinyl seat and wheel, the dash and its gauges,
  the beige inside wall, a side window and the windshield (dark glass, seen through, snow streaking past), a roof light, the step
  down to the front door, the folding front door, shut and open, and the bay's parked coaches as cream shells with a maroon stripe;
- the terminal: a row of two bolted fiberglass chairs; a snack machine, whole, broken open and emptied; the board's blank flaps and
  its day cell (1, 2, 4, 7, 10, 14, 17, 19); the clock, stopped at eight minutes to twelve; a phone, working and dead; the ticket
  window's shutter and bell; a bin, cold and burning; a bay door, rolled up and down; a high window with snow packed against it; a
  glass front door leaf, shut and open; a ceiling light; the break room's green lockers, brown couch, paperbacks and kettle; the
  office's route map, the desk with the passenger lists and the desk with the microphone; the bay's canopy;
- the kiosk: its counter, the coffee, the candy rack, the register and the lit sign; a snow pole for the road; (0.4.774) the camp's box;
- and the ticket, a quarter, the receipt, a paper cup of coffee, the cup left when it is drunk, and the candy bar; (0.4.774) the
  machines' crackers, peanuts and soda; (0.4.775) what the poor camp trades: Gil's wool coat, Marnie's half pack of cigarettes and
  Lyle's paperback, and (0.4.786) Gil's coat as worn, on the House's coat sheet; (0.4.776) the staff key, the route map and Walt's letter;
- (0.4.777) day 19: a camp grill and a stockpot on the break room's counter, a pile of coats and shoes, the couch made up as a bed
  with coats for blankets, the coach's dashboard clock at 11:40 going in and 10:52 going out, Rudd's sack on a seat, Benny's plate,
  the ticket's torn stub and Rudd's candy bar;
- (0.4.789) blood on the tiles, fresh and dried; (0.4.794) meat on the grill on day 19; (0.4.795) the terminal's light, as seen
  from the snow past the cut.
The rear doors of the coach are the House's own spruce door, drawn by the game.

Writes the lowry_fitting block's models and states, the items' models, and their names. --check verifies everything.
"""
from pathlib import Path
import argparse
import json
import math
import flicker
from PIL import Image

from draw_tank_fittings import dot, fill, frame, element, line
from draw_sphinx_fittings import noisy
from redrawn import art

ROOT = Path(__file__).resolve().parents[1]
A = ROOT / 'src/main/resources/assets/the_oldest_house'
NS = 'the_oldest_house:'
P = NS + 'block/lowry/'

CREAM = ['#e6dcc2', '#e0d6bc', '#eae0c8']
MAROON = '#6a1c22'
PANEL = ['#c6bea8', '#c0b8a2', '#ccc4ae']
MOQUETTE = ['#34466a', '#2e3f60', '#3a4c72']
VINYL = ['#1e1e20', '#1a1a1c', '#242426']
CHROME = ['#c4c8cc', '#b8bcc0', '#d0d4d8']
RUBBER = ['#2c2c2e', '#282829', '#303032']
NIGHT = ['#0c1018', '#0a0e16', '#10141c']
BRICK = ['#7a3e2c', '#844430', '#70382a', '#7e4230']
ENAMEL = ['#8fb8a0', '#88b09a', '#96bea6']
FIBERGLASS = ['#c89a5a', '#c29454', '#cea060']
STEEL = ['#6a6e72', '#64686c', '#707478']
WOOD = ['#7a5a3a', '#74543a', '#805e3e']
SNOW = ['#eef2f8', '#e6ecf4', '#f4f6fa']
BROWN_VINYL = ['#5a3a26', '#543622', '#603e2a']
AMBER = '#e0a030'

DIGITS = {'0': ['111', '101', '101', '101', '111'], '1': ['010', '110', '010', '010', '111'], '2': ['111', '001', '111', '100', '111'],
          '4': ['101', '101', '111', '001', '001'], '5': ['111', '100', '111', '001', '111'], '7': ['111', '001', '010', '010', '010'],
          '9': ['111', '101', '111', '001', '111']}
DAYS_A, DAYS_B = ['1', '2', '4', '7'], ['10', '14', '17', '19']


def clear():
    return Image.new('RGBA', (16, 16), (0, 0, 0, 0))


def drawn(im, x, y, ink, rows):
    """0.4.846: a thing's own front, a letter to a pixel, laid on a sheet of its material where the face is cut from it. Whole pictures of sixteen
    pixels had been pressed onto faces of eight, ten or twelve, twice as fine as the wall behind them."""
    front = art(rows, ink)
    im.paste(front, (x, y), front)
    return im


def digits(im, text, x, y, color):
    for ch in text:
        for r, row in enumerate(DIGITS[ch]):
            for c, on in enumerate(row):
                if on == '1':
                    dot(im, x + c, y + r, color)
        x += 4


# ---------------------------------------------------------------------------------------------------------- the coach

def seat_back():
    im = noisy(MOQUETTE, 7101)
    for y in range(4, 16, 3):                              # the moquette's small figure
        for x in range(1 + (y % 2), 16, 4):
            dot(im, x, y, '#5a6a8e')
    fill(im, 2, 0, 14, 4, '#e8e2d0')                       # the headrest cover
    for x in range(2, 14):
        dot(im, x, 4, '#c8c2b0')
    return im


def dash():
    # 0.4.846: one speedometer with its needle, two lamps and a small display behind one pane. Two round gauges over a row of lights had made a face.
    return drawn(noisy(VINYL, 7102), 0, 2, dict(e='#3a3a3e', f='#101012', g='#9a9ea2', n='#e05a2a', w='#e0e0d8', s='#5a5e62', a=AMBER, v='#4f9a58', t='#2c2c30'), """
        .eeeeeeeeeeeeee.
        .effgggffffffff.
        .efgfffgffafvff.
        .egfffnfgffffff.
        .egffnffgfssssf.
        .egffwffgfssssf.
        .efffffffffffff.
        .tttttttttttttt.""")


def dash_top():
    im = noisy(VINYL, 7103)
    for x in range(16):
        dot(im, x, 15, '#3a3a3c')
    return im


def glass(seed, base_alpha, streaks):
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            v = (seed * 31 + x * 7 + y * 13) % 5
            im.putpixel((x, y), (10 + v, 14 + v, 24 + v, base_alpha))
    for i in range(streaks):                               # snow going past, aslant
        x0, y0 = (seed + i * 5) % 16, (seed * 3 + i * 7) % 16
        for k in range(3):
            dot(im, (x0 + k) % 16, (y0 + k * 2) % 16, '#dfe6f2', 170 - k * 40)
    return im


def roof_light():
    return drawn(noisy(['#f2ead2', '#eee6cc', '#f6eed8'], 7104), 4, 2, dict(f='#9a9ea2', d='#83878b', l='#fffaea', s='#ddd5bb'), """
        ffffffff
        f......d
        f.ll...d
        f.ll...d
        f......d
        fssssssd
        f......d
        f.ll...d
        f.ll...d
        f......d
        f......d
        dddddddd""")


def stair():
    im = noisy(RUBBER, 7105)
    for y in range(1, 16, 3):
        for x in range(16):
            dot(im, x, y, '#3c3c3e')
    fill(im, 0, 0, 16, 2, '#d8b830')                       # the yellow nosing
    return im


def coach_door(top):
    im = clear()
    fill(im, 0, 0, 16, 16, '#1c1c1e')
    for x0 in (1, 9):
        fill(im, x0, 1 if top else 0, x0 + 6, 16 if top else 10, '#16202c')     # the glass
        for k in range(3):
            dot(im, x0 + 1 + k, (2 if top else 1) + k, '#4a5a70')
    if not top:
        fill(im, 1, 11, 15, 15, '#3a3a3c')                 # the kick panel
    fill(im, 7, 0, 9, 16, '#2a2a2c')                       # the rubber meeting edge
    return im


def shell():
    im = noisy(CREAM, 7106)
    fill(im, 0, 9, 16, 12, MAROON)
    for x in range(16):
        dot(im, x, 12, '#4a1418')
    return im


def shell_window():
    im = noisy(CREAM, 7107)
    fill(im, 1, 1, 15, 14, '#0e121a')
    for k in range(4):
        dot(im, 3 + k, 3 + k, '#2a3446')
    return im


def shell_front():
    im = noisy(CREAM, 7108)
    fill(im, 3, 9, 13, 14, '#3a3a3c')                      # the grille
    for y in range(10, 14):
        for x in range(4, 12, 2):
            dot(im, x, y, '#8a8e92')
    fill(im, 0, 10, 3, 13, '#e8e2b0'); fill(im, 13, 10, 16, 13, '#e8e2b0')    # the headlights, dark
    fill(im, 0, 0, 16, 7, '#0e121a')                       # the windshield's foot
    return im


def shell_wheel():
    im = noisy(CREAM, 7109)
    fill(im, 0, 0, 16, 3, MAROON)
    fill(im, 2, 4, 14, 16, '#1a1a1c')                      # the tyre
    fill(im, 5, 7, 11, 13, '#9a9ea2')                      # the hub
    dot(im, 8, 10, '#5a5e62')
    fill(im, 0, 13, 16, 16, '#eef2f8')                     # snow to the arch
    return im


def shell_roof():
    im = noisy(CREAM, 7110)
    for x in range(0, 16, 5):
        for y in range(16):
            dot(im, x, y, '#cec4aa')
    return im


def wheel():
    return drawn(clear(), 0, 0, dict(l='#4e4e52', k='#2c2c2f', h='#5a5a5e', d='#1c1c1e'), """
        ...llll...
        .ll....kk.
        .l......k.
        l........k
        l...hh...k
        lkkkhhkkkk
        k...kk...k
        .k..kk..d.
        .kk.kk.dd.
        ...dddd...""")


# ---------------------------------------------------------------------------------------------------------- the terminal

def chair():
    im = noisy(FIBERGLASS, 7201)
    for x in range(16):
        dot(im, x, 0, '#a87a42')
    return im


def machine(stage, top):
    im = clear()
    fill(im, 0, 0, 16, 16, '#5a1e1e')                      # the painted body
    fill(im, 1, 1, 12, 16 if top else 14, '#1a1410')       # behind the glass
    for row in (range(3, 16, 4) if top else range(1, 13, 4)):
        for x in range(2, 11, 3):                          # the coils
            dot(im, x, row, '#8a8e92'); dot(im, x + 1, row, '#8a8e92')
            if stage == 0:
                fill(im, x, row - 2, x + 2, row, ['#c8322a', '#e8b82a', '#2a6a3a', '#d87a2a'][(x + row) % 4])
    if top:
        fill(im, 1, 0, 15, 2, AMBER)                       # the lit header
    if stage == 0:
        for k in range(5):
            dot(im, 2 + k, (2 if top else 1) + k, '#ffffff', 60)
    elif stage == 1:                                       # the glass broken in
        for x, y in ((3, 4), (4, 5), (6, 3), (7, 7), (5, 9), (9, 6), (8, 11), (3, 12)):
            dot(im, x, y, '#cfd8e0')
        line(im, 1, 2, 11, 12, '#a8b2bc')
    if not top:
        fill(im, 13, 3, 15, 9, '#3a3a3c')                  # the coin plate
        dot(im, 14, 4, '#c4c8cc'); dot(im, 14, 7, AMBER if stage == 0 else '#4a3a2a')
        fill(im, 2, 14, 11, 16, '#0a0a0a')                 # the flap
    return im


def board():
    im = noisy(['#141414', '#121212', '#161616'], 7202)
    for y0 in (1, 9):
        fill(im, 1, y0, 15, y0 + 6, '#1e1e1e')
        for x in range(1, 15):
            dot(im, x, y0 + 3, '#0a0a0a')
    return im


def day(text):
    im = board()
    fill(im, 1, 1, 15, 15, '#1e1e1e')
    for x in range(1, 15):
        dot(im, x, 8, '#0a0a0a')
    w = 4 * len(text) - 1
    digits(im, text, 8 - w // 2, 6, '#f0ece0')
    return im


def clock():
    # Eight minutes to twelve.
    return drawn(noisy(STEEL, 7009), 0, 0, dict(k='#222224', w='#eeeade', t='#8f8c84', m='#1a1a1a'), """
        ..kkkkkk..
        .kwwttwwk.
        kwmwwwwwwk
        kwwmwmwwwk
        kwwwmmwwwk
        ktwwwmwwtk
        kwwwwwwwwk
        kwwwwwwwwk
        .kwwttwwk.
        ..kkkkkk..""")


def phone(dead):
    # 0.4.846: the handset at the left, the plate with its card, nine keys that stand apart and the coin return under them. The keys had run together to a
    # checkerboard.
    ink = dict(l='#c4c8cc', m='#9a9ea2', d='#6f7377', k='#1a1a1c', s='#26262a', c='#dcd8c6', r='#b23a2e', p='#3a3a3e')
    sheet = noisy(CHROME, 7005)
    if dead:                                               # the card gone, the hook empty and the handset hanging low
        return drawn(sheet, 4, 1, ink, """
            llllllll
            ddmssssd
            lmmssssd
            lmmssssd
            ddmmmmmd
            lmpmpmpd
            lmmmmmmd
            lmpmpmpd
            kkmmmmmd
            kmpmpmpd
            kmmmmmmd
            kmmmsssd
            kkmmmmmd
            kkdddddd""")
    return drawn(sheet, 4, 1, ink, """
        llllllll
        kkmssssd
        kkmsccsd
        kmmsrcsd
        kmmmmmmd
        kmpmpmpd
        kmmmmmmd
        kmpmpmpd
        kmmmmmmd
        kmpmpmpd
        kkmmmmmd
        kkmmsssd
        mkkkmmmd
        dddddddd""")


def shutter():
    im = noisy(['#8a8e92', '#84888c', '#909498'], 7203)
    for y in range(0, 16, 2):
        for x in range(16):
            dot(im, x, y, '#6a6e72')
    fill(im, 6, 14, 10, 16, '#4a4e52')
    return im


def bin_side():
    im = noisy(STEEL, 7204)
    for x in range(0, 16, 3):
        for y in range(16):
            dot(im, x, y, '#5a5e62')
    return im


def bin_top(stage):
    ink = dict(l='#7d8185', d='#53575b', k='#141414', K='#222224', r='#c8322a', o='#e07a2a', y='#e8b82a', Y='#f8e8a0', e='#6a1e12', E='#a8441c', c='#c25a20')
    inside = (""" KKKKKKKK kkkkkkkk kkkkkkkk kkkkkkkk kkkkkkkk kkkkkkkk kkkkkkkk kkkkkkkk""",
              """ KKroKKKK kroyokrk koyYyork krYYyokk krryYyok kroyyork kkrookrk kkkrrkkk""",
              # 0.4.788: the camp's fire burned down to embers.
              """ KKKKKKKK kkekkEkk kEkkekkk kkkckkek kekkEkkk kkEkkkek kkkekkkk kkkkkkkk""")[stage].split()
    return drawn(noisy(STEEL, 7205), 3, 3, ink, "\n".join(['l' * 10] + ['l' + row + 'd' for row in inside] + ['d' * 10]))


def bay_door():
    im = noisy(['#7a7e82', '#74787c', '#80848a'], 7206)
    for y in range(0, 16, 3):
        for x in range(16):
            dot(im, x, y, '#5a5e62')
    return im


def drifted():
    im = noisy(SNOW, 7207)
    frame(im, 0, 0, 16, 16, '#8a8e92')
    for x in range(1, 15):
        dot(im, x, 1, '#c8d2e0')
    return im


def leaf(top):
    im = clear()
    fill(im, 0, 0, 16, 16, '#a8acb0')                      # the aluminum frame
    fill(im, 2, 2 if top else 0, 14, 16 if top else 11, '#dfe6ee')   # snow packed against the glass
    for x in range(2, 14):
        dot(im, x, 2 if top else 0, '#c8d2e0')
    if not top:
        fill(im, 2, 12, 14, 15, '#8a8e92')
        fill(im, 12, 5, 14, 7, '#c4c8cc')                  # the push bar's end
    return im


def ceiling_light():
    return drawn(noisy(['#f6f4ec', '#f2f0e8', '#fafaf2'], 7208), 2, 5, dict(f='#9a9ea2', d='#83878b', t='#ffffff', s='#d8d6ce'), """
        ffffffffffff
        f..........d
        f.tttttttt.d
        f.ssssssss.d
        f..........d
        dddddddddddd""")


def ceiling_light_off():
    # 0.4.776: the power gone: the diffuser gray, the tube a darker line behind it.
    return drawn(noisy(['#8e9088', '#8a8c84', '#92948c'], 7210), 2, 5, dict(f='#6a6e72', d='#5a5e62', s='#6e7068'), """
        ffffffffffff
        f..........d
        f.ssssssss.d
        f.ssssssss.d
        f..........d
        dddddddddddd""")


def lockers():
    im = noisy(ENAMEL, 7209)
    for x in (0, 8):
        frame(im, x, 0, x + 8, 16, '#5e8a70')
        for y in (2, 4):
            for vx in range(x + 2, x + 6):
                dot(im, vx, y, '#4a6e5a')
        dot(im, x + 6, 9, '#c4c8cc')
    return im


def books():
    im = noisy(WOOD, 7210)
    x = 1
    for i, (w, h, c) in enumerate(((2, 10, '#8a2a2a'), (1, 9, '#2a4a7a'), (2, 11, '#d8c890'), (1, 8, '#3a6a3a'), (2, 10, '#c86a2a'),
                                   (1, 9, '#4a2a5a'), (2, 11, '#e0e0d8'), (2, 9, '#7a5a2a'))):
        fill(im, x, 13 - h, x + w, 13, c)
        x += w
    fill(im, 0, 13, 16, 14, '#5a3e26')
    return im


def kettle():
    im = noisy(CHROME, 7211)
    fill(im, 0, 0, 16, 2, '#2a2a2c')
    return im


def cabinet():
    im = noisy(ENAMEL, 7212)
    frame(im, 1, 1, 15, 15, '#5e8a70')
    dot(im, 12, 7, '#c4c8cc')
    return im


def route_map():
    # 0.4.846: the roads as a map shows them, along a river. They had met in a figure with its arms up.
    return drawn(noisy(['#e8e2c8', '#e2dcc2', '#ece6ce'], 7213), 0, 0, dict(f='#5a3e26', F='#74543a', w='#a9c4cc', r='#c8322a', o='#d8a03a', k='#1a1a1a'), """
        FFFFFFFFFFFFFFFf
        F..............f
        F.k....w....k..f
        F.r...ww....r..f
        F.rr..w....rr..f
        F..r.ww....r...f
        F..rrwrrrrkr...f
        F..o.w....ro...f
        F..o.ww....oo..f
        F..k..w.....o..f
        F..o..ww....o..f
        F.oo...w..ook..f
        F.o....wwoo....f
        F.krrrrrwk.....f
        F.......w......f
        ffffffffffffffff""")


def papers():
    # The passengers' names, sheet on sheet: a heading, and a line for each.
    return drawn(noisy(['#f2f0e6', '#eeece2', '#f6f4ea'], 7214), 0, 0, dict(k='#5a5a60', g='#a2a2a6', e='#d8d5c8'), """
        ........e
        .kkkk...e
        ........e
        .ggg.gg.e
        ........e
        .gg.ggg.e
        ........e
        .gggg.g.e
        eeeeeeeee""")


def desk():
    im = noisy(WOOD, 7215)
    frame(im, 2, 3, 14, 7, '#5a3e26')
    dot(im, 8, 5, '#c4c8cc')
    return im


def mic():
    im = noisy(['#3a3a3c', '#343436', '#404042'], 7216)
    for y in range(0, 16, 2):
        for x in range(0, 16, 2):
            dot(im, x + (y // 2) % 2, y, '#1a1a1c')
    return im


def canopy():
    im = noisy(STEEL, 7217)
    for x in range(0, 16, 4):
        for y in range(16):
            dot(im, x, y, '#4a4e52'); dot(im, x + 1, y, '#7a7e82')
    return im


# ---------------------------------------------------------------------------------------------------------- the kiosk and the road

def counter():
    im = noisy(WOOD, 7301)
    for x in range(0, 16, 4):
        for y in range(16):
            dot(im, x, y, '#5a3e26')
    fill(im, 0, 0, 16, 2, '#9a9ea2')
    return im


def counter_top():
    im = noisy(['#c8c2b0', '#c2bcaa', '#cec8b6'], 7302)
    return im


def coffee_machine():
    # The pot on its plate, half full.
    return drawn(noisy(VINYL, 7004), 0, 0, dict(l='#4a4a4e', p='#38383c', k='#0f0f10', r='#c8322a', g='#7d8a90', G='#59646a', c='#4a2c18', C='#352012', s='#8a8e92'), """
        llllllllll
        lppppppprp
        lppppppppp
        lkkksskkkp
        lkgggggkkp
        lkGkkkGgkp
        lkGccCGkgp
        lkGcCCGgkp
        lkkCCCkkkp
        lssssssssp""")


def candy_rack():
    # Two shelves of bars standing in their boxes.
    return drawn(noisy(CHROME, 7005), 0, 0, dict(c='#c4c8cc', s='#8a8e92', k='#4a4c50', r='#c8322a', R='#e0604a', y='#d8a424', Y='#f2cf5a', b='#2a4a7a', B='#4a70a8', n='#5a3018', N='#8a5530'), """
        cccccccccccc
        RRkYYkBBkNNk
        rrkyykbbknnk
        ssssssssssss
        NNkRRkYYkBBk
        nnkrrkyykbbk
        ssssssssssss""")


def register():
    # 0.4.846: the lit readout over four key caps, each light above and in shade below, the last one red.
    return drawn(noisy(['#4a4e52', '#44484c', '#505458'], 7303), 0, 0, dict(l='#676b70', k='#10141a', e='#3f8a50', E='#6fbf7c', w='#c4c8cc', W='#8b8f94', d='#3a3e42', r='#b8402f',
                                                                            R='#7c2a20'), """
        llllllllll
        lkkkeeEkk.
        l.w.w.w.r.
        l.W.W.W.R.
        dddddddddd""")


def register_top():
    im = noisy(['#4a4e52', '#44484c', '#505458'], 7303)
    return im


def sign():
    """The kiosk's sign: a red mug with steam over it on a cream board in a gray frame. 0.4.846: fourteen pixels by twelve, as large as the board."""
    im = Image.new('RGBA', (16, 16), '#9a9ea2')
    im.paste(art("""
        ffffffffffffff
        fccccccccccccf
        fccccgcccgcccf
        fcccccgcgccccf
        fccccccccccccf
        fcccrrrrrccccf
        fcccrrrrdrrccf
        fcccrrrrdcrccf
        fcccrrrrdrrccf
        fcccrrrrdccccf
        fcccccccccccc.
        ffffffffffffff""".replace('.', 'f'), {'f': '#9a9ea2', 'c': '#f6eed0', 'r': '#c8322a', 'd': '#9e2420', 'g': '#a9aca8'}), (1, 2))
    return im


def pole():
    return noisy(['#e8a030', '#e29a2a', '#eea636'], 7304)


def pole_tip():
    return noisy(['#c8322a', '#c22e26', '#ce362e'], 7305)


def reflector():
    im = clear()
    fill(im, 0, 0, 16, 16, '#f4f4f0')
    frame(im, 0, 0, 16, 16, '#c4c8cc')
    return im


def cardboard():
    im = noisy(['#b08a58', '#a8845a', '#b8925e'], 7301)
    for x in range(16):
        dot(im, x, 2, '#c8a06a')                           # the tape along the top edge
    fill(im, 5, 6, 11, 9, '#8a6a40')                       # a printed panel, the machine company's
    return im


def carton_top():
    im = noisy(['#b08a58', '#a8845a', '#b8925e'], 7302)
    fill(im, 2, 2, 14, 14, '#2a2420')                      # open, the inside in shadow
    for x, y, c in ((4, 4, '#e8d8a8'), (5, 4, '#e8d8a8'), (9, 5, '#d8b030'), (10, 5, '#d8b030'), (6, 9, '#b8222a'), (11, 10, '#5a3018'), (12, 10, '#e07a2a')):
        dot(im, x, y, c)                                   # what is left in it
    return im


# ---------------------------------------------------------------------------------------------------------- the things carried

def item_ticket():
    im = clear()
    fill(im, 1, 4, 15, 12, '#ece6d2')
    frame(im, 1, 4, 15, 12, '#b8b2a0')
    for x in range(3, 13):
        dot(im, x, 6, '#3a3a3c')                           # the name line
    for x in (3, 4, 5, 7, 8, 9):
        dot(im, x, 9, '#c8322a')                           # ONE WAY
    fill(im, 10, 8, 14, 10, '#d8d2be')                     # the destination, rubbed away
    return im


def item_quarter():
    im = clear()
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5)
            if d <= 5.5:
                im.putpixel((x, y), (150, 154, 158, 255) if d > 4.6 else (186, 190, 194, 255))
    for x, y in ((6, 6), (7, 6), (8, 7), (7, 8), (6, 9)):
        dot(im, x, y, '#8a8e92')
    return im


def item_receipt():
    im = clear()
    fill(im, 5, 1, 11, 15, '#f2f0e6')
    for y in range(3, 14, 2):
        for x in range(6, 10):
            if (x + y) % 3:
                dot(im, x, y, '#8a8a90')
    dot(im, 10, 14, '#d8d6cc'); dot(im, 5, 1, '#d8d6cc')   # a corner curled
    return im


def item_coffee():
    im = clear()
    fill(im, 5, 5, 11, 15, '#f2eee0')
    fill(im, 4, 4, 12, 6, '#2a2a2c')                       # the lid
    fill(im, 5, 9, 11, 12, '#7a4a2a')                      # the sleeve
    for x, y in ((7, 1), (8, 2), (9, 1)):
        dot(im, x, y, '#c8ccd0', 160)
    return im


def item_cup():
    im = clear()
    fill(im, 5, 5, 11, 15, '#f2eee0')
    fill(im, 4, 4, 12, 5, '#d8d2c0')                       # the rim
    fill(im, 5, 5, 11, 6, '#4a3020')                       # the dregs, looking in
    fill(im, 5, 9, 11, 12, '#7a4a2a')                      # the sleeve
    return im


def item_candy():
    im = clear()
    fill(im, 2, 6, 14, 11, '#5a3018')                      # the wrapper
    fill(im, 6, 6, 9, 11, '#e07a2a')                       # its orange band
    dot(im, 1, 7, '#4a2614'); dot(im, 1, 9, '#4a2614'); dot(im, 14, 7, '#4a2614'); dot(im, 14, 9, '#4a2614')
    return im


def item_crackers():
    im = clear()
    fill(im, 3, 4, 13, 12, '#e8d8a8')                      # the sleeve of crackers, cellophane over them
    frame(im, 3, 4, 13, 12, '#b89a5a')
    for x in (5, 8, 11):
        for y in (6, 9):
            dot(im, x, y, '#c8a060')                       # the docking holes
    fill(im, 3, 7, 13, 8, '#c8322a')                       # the red band of the label
    dot(im, 2, 5, '#d8d0c0', 160); dot(im, 13, 11, '#d8d0c0', 160)
    return im


def item_nuts():
    im = clear()
    fill(im, 4, 3, 12, 14, '#d8b030')                      # a small bag, yellow
    fill(im, 4, 2, 12, 3, '#b08a20')                       # its crimped top
    fill(im, 6, 7, 10, 11, '#f4ead0')                      # the window on the front
    for x, y in ((7, 8), (9, 8), (8, 10)):
        dot(im, x, y, '#a8703a')                           # peanuts through it
    return im


def item_soda():
    im = clear()
    fill(im, 5, 3, 11, 15, '#b8222a')                      # a red can
    fill(im, 5, 3, 11, 4, '#c4c8cc')                       # its lid
    fill(im, 5, 14, 11, 15, '#9a9ea2')                     # its foot
    fill(im, 6, 8, 10, 10, '#f2f0e6')                      # the white band
    dot(im, 7, 3, '#7a7e82')                               # the tab
    return im


def item_coat():
    im = clear()
    fill(im, 4, 2, 12, 14, '#5a4a3a')                      # a wool coat, brown, folded
    fill(im, 3, 4, 4, 12, '#4e4032'); fill(im, 12, 4, 13, 12, '#4e4032')   # its sleeves
    fill(im, 7, 2, 9, 5, '#3e3228')                        # the collar, turned up
    line(im, 8, 5, 8, 14, '#3a2e24')                       # where it buttons
    for y in (7, 10, 13):
        dot(im, 9, y, '#b8a888')                           # its buttons, one gone
    fill(im, 5, 9, 6, 11, '#6a5848'); dot(im, 11, 12, '#6e5c4a')   # wear at a pocket and a cuff
    return im


def worn_coat():
    """0.4.786 (owner: "let the player actually wear the coat too"): Gil's coat as worn, on the House's coat sheet (64x32, laid out as
    client/HouseReadClothes cuts a long coat: the body, the sleeves, and the skirt in two halves). The icon's brown wool, darker at
    the edges, buttoned down the middle with three pale buttons, the collar turned up, worn at a pocket."""
    import random
    rnd = random.Random(775)
    im = Image.new('RGBA', (64, 32), (0, 0, 0, 0))
    px = im.load()
    def rgb(h):
        return tuple(int(h[i:i + 2], 16) for i in (1, 3, 5)) + (255,)
    base, shade_, dark, seam, button, wear = (rgb(c) for c in ('#5a4a3a', '#4e4032', '#3e3228', '#3a2e24', '#b8a888', '#6a5848'))
    # Each part's faces, as boxes of pixels: the body (0, 0), the sleeves (28, 0), the skirt's halves (0, 18).
    for x0, y0, x1, y1 in ((0, 0, 27, 18), (28, 0, 48, 18), (0, 18, 19, 29)):
        for y in range(y0, y1):
            for x in range(x0, x1):
                r = rnd.random()
                px[x, y] = shade_ if r < .18 else wear if r > .95 else base
        for x in range(x0, x1):
            px[x, y1 - 1] = dark                            # the hems and cuffs, darker
    for y in range(5, 18):
        px[9, y] = seam                                     # where it buttons, down the body's front
    for y in (7, 10, 13):
        px[10, y] = button                                  # three buttons
    for x in range(6, 13):
        for y in range(5, 7):
            if x != 9:
                px[x, y] = dark                             # the collar, turned up
    for x, y in ((6, 13), (7, 13), (6, 14)):
        px[x, y] = wear                                     # wear at a pocket
    return im


def item_cigarettes():
    im = clear()
    fill(im, 4, 3, 11, 14, '#f0ece0')                      # a soft pack, white
    fill(im, 4, 9, 11, 14, '#b8282a')                      # its red lower half
    fill(im, 5, 2, 7, 3, '#e8dcc0'); dot(im, 9, 2, '#e8dcc0')   # three left standing in it, their filters
    fill(im, 4, 3, 11, 3, '#c8c4b8')                       # the torn foil
    dot(im, 7, 11, '#f2e6c8'); dot(im, 8, 11, '#f2e6c8')   # a mark on the label
    return im


def item_paperback():
    im = clear()
    fill(im, 3, 2, 12, 14, '#2a4a6a')                      # a paperback, blue, its cover creased
    fill(im, 3, 2, 4, 14, '#1e3650')                       # the spine
    fill(im, 6, 4, 11, 6, '#e8c860')                       # the title in yellow
    fill(im, 6, 9, 10, 12, '#c8b898')                      # a picture on the cover
    fill(im, 12, 3, 13, 14, '#ece4d0')                     # the pages' edge, yellowed
    line(im, 5, 7, 11, 13, '#3a5a7a')                      # a crease across it
    return im


def item_key():
    im = clear()
    fill(im, 3, 3, 6, 6, '#c8a040'); dot(im, 4, 4, '#3a3020'); dot(im, 5, 5, '#3a3020')   # a brass key's bow, its hole
    line(im, 6, 6, 11, 11, '#b89030')                       # its shank
    dot(im, 10, 12, '#b89030'); dot(im, 12, 10, '#b89030')  # its bit
    fill(im, 9, 2, 14, 6, '#e8dcc0'); line(im, 7, 4, 9, 4, '#8a7a60')   # a paper tag on a string
    line(im, 10, 4, 13, 4, '#7a2a20')                       # STAFF, in red pen
    return im


def item_route_map():
    im = clear()
    fill(im, 2, 3, 13, 13, '#6a4a2e')                       # a frame, dark wood
    fill(im, 3, 4, 12, 12, '#e4dcc4')                       # the map under its glass
    line(im, 4, 10, 11, 5, '#a83a2a'); line(im, 4, 6, 11, 11, '#4a6a9a')   # two highways crossing
    dot(im, 6, 8, '#2a2a2a'); dot(im, 9, 7, '#2a2a2a'); dot(im, 10, 10, '#2a2a2a')   # towns, none of them Lowry
    dot(im, 11, 4, '#f4f2ea')                               # light on the glass
    return im


def item_count():
    im = clear()
    fill(im, 3, 2, 13, 14, '#ece6d2')                       # a sheet off the back of the route map, folded once
    line(im, 8, 2, 8, 13, '#cfc8b2')                        # the fold
    line(im, 4, 6, 7, 3, '#e4bcb2'); line(im, 4, 11, 7, 8, '#bcc6d8')   # the map's highways, faint through the paper
    for y in (4, 6, 8, 10, 12):
        line(im, 9, y, 12, y, '#5a5a62')                    # names and words, in pencil
    dot(im, 12, 13, '#d8d0ba')                              # a corner soft from handling
    return im


def item_letter():
    im = clear()
    fill(im, 2, 4, 14, 12, '#ece6d4')                       # an envelope, soft from a pocket
    line(im, 2, 4, 8, 8, '#c8c0aa'); line(im, 14, 4, 8, 8, '#c8c0aa')   # its flap
    line(im, 5, 9, 11, 9, '#4a4a52'); line(im, 6, 11, 10, 11, '#4a4a52')   # an address, in pencil
    fill(im, 11, 5, 13, 7, '#9a5a4a')                       # a stamp
    dot(im, 3, 11, '#d0c8b2')                               # a corner worn
    return im



def item_cards():
    im = clear()
    fill(im, 3, 6, 12, 14, '#6a1e24')                       # a pack of cards, its box worn soft, maroon
    for x in range(4, 12, 2):
        for y in range(7, 14, 2):
            dot(im, x, y, '#8a3a40')                        # the lattice on the back
    fill(im, 3, 2, 12, 5, '#ece8dc')                        # the lid open, its inside white
    for x in (4, 5, 7, 8, 9):
        dot(im, x, 3, '#6a6a74')                            # written inside the lid, in pencil
    dot(im, 5, 4, '#7a7a84'); dot(im, 6, 4, '#7a7a84'); dot(im, 9, 4, '#7a7a84')
    line(im, 4, 5, 10, 5, '#f6f4ee')                        # the cards' edges
    dot(im, 11, 13, '#4a1418'); dot(im, 3, 13, '#4a1418')   # its corners rubbed dark
    return im


# ---------------------------------------------------------------------------------------------------------- 0.4.777: day 19
def grill():
    im = clear()
    fill(im, 0, 0, 16, 16, '#2a2a2c')                       # a camp grill's black steel side
    for x in (2, 5, 8, 11, 14):
        line(im, x, 3, x, 12, '#1a1a1c')                   # its vents
    fill(im, 0, 0, 16, 2, '#3a3a3c')                        # its rim
    dot(im, 4, 13, '#5a3a2a'); dot(im, 10, 14, '#5a3a2a')  # grease run down the side
    return im


def grill_top():
    im = clear()
    fill(im, 0, 0, 16, 16, '#3a1a12')                       # the coals, gone dull
    for x, y, c in ((3, 3, '#a83a1a'), (4, 3, '#6a2816'), (10, 3, '#6a2816'), (7, 5, '#a83a1a'), (12, 6, '#a83a1a'), (11, 6, '#6a2816'), (2, 6, '#6a2816'),
                    (5, 8, '#6a2816'), (9, 9, '#a83a1a'), (10, 9, '#6a2816'), (3, 11, '#a83a1a'), (13, 12, '#6a2816'), (7, 11, '#6a2816')):
        dot(im, x, y, c)                                   # a few still red
    for y in range(1, 16, 3):
        line(im, 0, y, 15, y, '#5a5a5e')                   # the grate over them
    return im


def meat():
    im = clear()
    fill(im, 0, 0, 16, 16, '#6e2c22')                       # meat seared on the grate
    for x, y in ((2, 2), (7, 5), (12, 3), (4, 10), (10, 11), (13, 14), (1, 14)):
        dot(im, x, y, '#8e4030')                           # redder where it is thin
    for y in (4, 9, 14):
        line(im, 0, y, 15, y, '#2e1812')                   # the grate's marks, charred
    for x, y in ((5, 7), (11, 8), (3, 12)):
        dot(im, x, y, '#c8b49a')                           # fat
    return im



def glow():
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))   # the terminal's light seen through the snow: warm, soft at its edge
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5) / 7.5
            if d < 1:
                a = int(255 * (1 - d) ** 1.6)
                im.putpixel((x, y), (255, 226, 176, a))
    return im


def stockpot():
    im = clear()
    fill(im, 0, 0, 16, 16, '#9a9ea2')                       # a steel stockpot's side
    fill(im, 0, 3, 16, 4, '#7a7e82')                        # a band below the rim
    for x in (3, 9, 13):
        line(im, x, 5, x, 14, '#b0b4b8')                   # light down its side
    fill(im, 0, 13, 16, 16, '#4a4446')                      # soot at its foot
    return im


def stockpot_lid():
    # Its lid in two steps, with the light on it; the knob's black lies in the corner of the sheet.
    return drawn(Image.new('RGBA', (16, 16), '#2a2a2c'), 3, 4, dict(l='#b9bdc1', m='#94989c', d='#74787c', k='#2a2a2c'), """
        lllllllllm
        lmmmmmmmmd
        lmddddddmd
        lmdlmmmdmd
        lmdmkkmdmd
        lmdmkkmdmd
        lmdmmmmdmd
        lmdddddlmd
        lmmmmmmmmd
        mddddddddd""")


def coat_pile():
    im = clear()
    colors = ['#3a3a4a', '#5a4a3a', '#2a3a2a', '#6a2a2a', '#4a4a4a', '#2a2a3a', '#7a6a4a']
    for i, (x0, y0, x1, y1) in enumerate(((0, 0, 9, 7), (7, 0, 16, 6), (0, 6, 7, 16), (6, 5, 16, 11), (5, 10, 12, 16), (11, 10, 16, 16), (3, 3, 8, 9))):
        fill(im, x0, y0, x1, y1, colors[i])                # coats, a great many, every color
    line(im, 1, 2, 7, 5, '#22222a'); line(im, 9, 7, 15, 9, '#3a2a1a')   # their folds
    fill(im, 10, 12, 14, 14, '#1a1a1a'); fill(im, 2, 9, 5, 11, '#4a2a1a')   # shoes in among them
    dot(im, 12, 2, '#c8b898'); dot(im, 4, 13, '#c8b898')    # a button, a buckle
    return im


def blood(dried):
    """0.4.789: blood on the tiles where a body was cut: dark and wet, with the light on it; by the morning dried brown-black, darker at
    its edge and cracked. The same pool both times, and a few drops thrown clear of it."""
    im = clear()
    colors = ['#3a1410', '#341210', '#40180f'] if dried else ['#5c0a0e', '#681012', '#520a0c']
    for y in range(16):
        for x in range(16):
            dx, dy = (x - 7.5) / 6.5, (y - 8.5) / 5.0
            wobble = 0.18 * math.sin(x * 1.3 + 0.7) + 0.14 * math.cos(y * 1.7 + 1.9)
            d = dx * dx + dy * dy
            if d < 1 + wobble:
                c = colors[((x * 73856093) ^ (y * 19349663)) % 3]
                dot(im, x, y, '#2a0e0c' if dried and d > 0.78 + wobble else c)
    for x, y in ((1, 2), (14, 2), (13, 14), (2, 14), (15, 9)):
        dot(im, x, y, colors[0])
    if dried:
        line(im, 4, 9, 7, 8, '#241008'); line(im, 9, 6, 11, 9, '#241008')     # cracks
    else:
        dot(im, 5, 6, '#a0302c'); dot(im, 6, 6, '#8a2422'); dot(im, 10, 10, '#8a2422')   # the light on it
    return im


def blanket():
    # A coat laid over the couch for a blanket, a second along its edge.
    return drawn(Image.new('RGBA', (16, 16), '#4a4a5a'), 0, 1, dict(b='#5a4a3a', B='#46392c', d='#3a3a48', l='#5b5b6d', o='#b8a888'), """
        bbbbbbbbbbbbbbbb
        bbbbbBBbbbbbbbbb
        BBBBB..BBBBBBBBB
        ................
        .lll.....ddd....
        ....ddd.........
        ........oll.....
        ...dd.......dddd
        dddd....ol......
        ......lll.......""")


def dash_clock(night=False):
    im = clear()
    fill(im, 0, 0, 16, 16, '#141416')                       # a dashboard clock's black face
    color = '#7ae070'
    if night:                                               # 11:40, on the way in
        line(im, 1, 5, 1, 9, color); line(im, 3, 5, 3, 9, color)
        dot(im, 5, 6, color); dot(im, 5, 8, color)
        digits(im, '40', 7, 5, color)
        return im
    line(im, 1, 5, 1, 9, color)                             # 10:52, eleven hours on from the receipt
    digits(im, '0', 3, 5, color)
    dot(im, 7, 6, color); dot(im, 7, 8, color)
    digits(im, '52', 9, 5, color)
    return im


def sack():
    im = noisy(['#8a7450', '#826c48', '#927c58'], 7015)    # a burlap sack
    for y in range(0, 16, 2):                               # its weave
        for x in range((y // 2) % 2, 16, 2):
            dot(im, x, y, '#6e5a38')
    line(im, 0, 3, 15, 3, '#5a4a2e')                        # where the neck is gathered
    return im


def item_plate():
    im = clear()
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 8)
            if d <= 7:
                im.putpixel((x, y), (224, 222, 214, 255) if d > 5.6 else (236, 234, 226, 255))   # an enamel plate, chipped
    fill(im, 5, 6, 11, 10, '#6a3a2a'); fill(im, 6, 9, 10, 11, '#5a2e22')   # something on it, cooked dark
    dot(im, 7, 7, '#8a5a3a'); dot(im, 9, 8, '#8a5a3a')
    dot(im, 13, 5, '#5a5a5e')                               # the chip in its rim
    return im


def item_stub():
    im = clear()
    fill(im, 2, 4, 10, 12, '#e8dcb8')                       # the ticket's left half
    line(im, 10, 4, 9, 6, '#e8dcb8'); line(im, 9, 7, 10, 9, '#e8dcb8')   # its torn edge
    fill(im, 2, 4, 10, 5, '#7a2a20')                        # the line's red band
    line(im, 3, 7, 7, 7, '#4a4a52'); line(im, 3, 9, 6, 9, '#4a4a52')   # ONE WAY, a name
    return im


def item_rudd_candy():
    im = clear()
    fill(im, 1, 5, 15, 11, '#1e3a6a')                       # a full-size bar, its wrapper navy, not the terminal's make
    fill(im, 4, 6, 12, 10, '#e8c050')                       # a gold star across it
    dot(im, 8, 5, '#e8c050'); dot(im, 8, 10, '#e8c050')
    fill(im, 1, 5, 2, 11, '#16305a'); fill(im, 14, 5, 15, 11, '#16305a')   # its crimped ends
    dot(im, 1, 5, '#4a5a7a'); dot(im, 14, 10, '#4a5a7a'); dot(im, 2, 10, '#4a5a7a')   # the corners worn soft
    return im

def item_slat():
    im = clear()
    for i in range(11):                                    # a chair's slat, pale wood, along the diagonal
        x, y = 3 + i, 12 - i
        dot(im, x, y, '#c8a878'); dot(im, x + 1, y, '#b8945e'); dot(im, x, y - 1, '#d8bc8e')
    dot(im, 14, 1, '#c8a878'); dot(im, 13, 0, '#b8945e')   # its split end, where it came away
    dot(im, 15, 2, '#a88450'); dot(im, 12, 1, '#d8bc8e')
    dot(im, 2, 13, '#8a6a40'); dot(im, 3, 13, '#8a6a40'); dot(im, 2, 12, '#9a7a4a')   # the end that was bolted, darker
    dot(im, 7, 8, '#6a6a6a'); dot(im, 10, 5, '#6a6a6a')    # the holes the bolts went through
    return im

def meat_shape():
    """0.4.794: the outline of a piece cut from a body, a slab longer than it is wide, uneven along its cut edge."""
    cells = []
    for y in range(3, 14):
        for x in range(2, 15):
            dx, dy = (x - 8.2) / 6.2, (y - 8.4) / 4.6
            if dx * dx + dy * dy <= 1 - .06 * math.sin(x * 1.7 + y * .9):
                cells.append((x, y))
    return cells


def item_meat():
    im = clear()
    cells = meat_shape()
    for x, y in cells:
        im.putpixel((x, y), (168, 38, 46, 255) if (x * 7 + y * 3) % 5 else (146, 30, 38, 255))   # raw, dark red
    for x, y in cells:
        if (x, y - 1) not in cells or (x - 1, y) not in cells:
            im.putpixel((x, y), (222, 196, 176, 255))                 # the pale edge of the fat
    for x, y in ((6, 8), (7, 9), (9, 7), (10, 9), (11, 8)):
        dot(im, x, y, '#d0606a')                                    # the grain
    dot(im, 12, 11, '#6a1018'); dot(im, 4, 10, '#6a1018')           # where it was cut, darker
    return im


def item_cooked_meat():
    im = clear()
    cells = meat_shape()
    for x, y in cells:
        im.putpixel((x, y), (122, 70, 44, 255) if (x * 5 + y * 3) % 4 else (106, 58, 36, 255))   # cooked through, brown
    for x, y in cells:
        if (x, y - 1) not in cells or (x - 1, y) not in cells or (x + 1, y) not in cells:
            im.putpixel((x, y), (60, 34, 22, 255))                    # the edge charred
    for x in range(4, 13, 3):
        for y in range(5, 13):
            if (x + (y - 5), y) in cells:
                dot(im, x + (y - 5), y, '#2e1a10')                  # the marks of the grate
    dot(im, 7, 6, '#a06a46'); dot(im, 10, 10, '#a06a46')            # fat, cooked clear
    return im


def item_box_cutter():
    im = clear()
    for i in range(9):                                              # the yellow handle, along the diagonal
        x, y = 2 + i, 13 - i
        dot(im, x, y, '#d8b020'); dot(im, x + 1, y, '#b89010'); dot(im, x, y - 1, '#e8c840')
    for x, y in ((4, 11), (6, 9), (8, 7)):
        dot(im, x, y, '#8a6a08')                                    # the grip's ridges
    dot(im, 9, 5, '#5a5a5e'); dot(im, 10, 5, '#5a5a5e')             # the slider
    for i in range(4):                                              # the blade, out
        x, y = 11 + i, 4 - i
        dot(im, x, y, '#d8dce0'); dot(im, x, y + 1, '#9ca0a4')
    dot(im, 15, 0, '#f0f2f4')                                       # its point
    return im


ITEMS = {'lowry_ticket': (item_ticket, 'Ticket'), 'lowry_quarter': (item_quarter, 'Quarter'), 'lowry_receipt': (item_receipt, 'Receipt'),
         'lowry_coffee': (item_coffee, 'Coffee'), 'lowry_candy': (item_candy, 'Candy bar'), 'lowry_cup': (item_cup, 'Paper cup'),
         'lowry_crackers': (item_crackers, 'Crackers'), 'lowry_nuts': (item_nuts, 'Peanuts'), 'lowry_soda': (item_soda, 'Soda'),
         'lowry_coat': (item_coat, 'Coat'), 'lowry_cigarettes': (item_cigarettes, 'Cigarettes'), 'lowry_paperback': (item_paperback, 'Paperback'),
         'lowry_key': (item_key, 'Key'), 'lowry_route_map': (item_route_map, 'Route map'), 'lowry_letter': (item_letter, 'Letter'),
         'lowry_plate': (item_plate, 'Plate'), 'lowry_stub': (item_stub, 'Ticket stub'), 'lowry_rudd_candy': (item_rudd_candy, 'Starlite bar'),
         'lowry_count': (item_count, 'The count'), 'lowry_slat': (item_slat, 'Slat'), 'lowry_meat': (item_meat, 'Raw meat'),
         'lowry_cooked_meat': (item_cooked_meat, 'Meat'), 'lowry_box_cutter': (item_box_cutter, 'Box cutter'),
         'lowry_cards': (item_cards, 'Pack of cards')}


def textures():
    t = {'cream': noisy(CREAM, 7001), 'panel': noisy(PANEL, 7002), 'moquette': noisy(MOQUETTE, 7003), 'vinyl': noisy(VINYL, 7004),
         'chrome': noisy(CHROME, 7005), 'rubber': noisy(RUBBER, 7006), 'brick': noisy(BRICK, 7007), 'enamel': noisy(ENAMEL, 7008),
         'steel': noisy(STEEL, 7009), 'wood': noisy(WOOD, 7010), 'snow': noisy(SNOW, 7011), 'couch': noisy(BROWN_VINYL, 7012),
         'machine_side': noisy(['#5a1e1e', '#541c1c', '#602020'], 7013), 'paper_edge': noisy(['#f2f0e6', '#eeece2'], 7014),
         'seat_back': seat_back(), 'dash': dash(), 'dash_top': dash_top(), 'window': glass(3, 120, 4), 'windshield': glass(9, 90, 2),
         'roof_light': roof_light(), 'stair': stair(), 'coach_door': coach_door(False), 'coach_door_top': coach_door(True),
         'shell': shell(), 'shell_window': shell_window(), 'shell_front': shell_front(), 'shell_wheel': shell_wheel(), 'shell_roof': shell_roof(),
         'wheel': wheel(), 'chair': chair(), 'board': board(), 'clock': clock(), 'shutter': shutter(), 'bin': bin_side(),
         'bay_door': bay_door(), 'drifted': drifted(), 'leaf': leaf(False), 'leaf_top': leaf(True), 'ceiling_light': ceiling_light(), 'ceiling_light_off': ceiling_light_off(),
         'lockers': lockers(), 'books': books(), 'kettle': kettle(), 'cabinet': cabinet(), 'route_map': route_map(), 'papers': papers(),
         'desk': desk(), 'mic': mic(), 'canopy': canopy(), 'counter': counter(), 'counter_top': counter_top(),
         'coffee_machine': coffee_machine(), 'candy_rack': candy_rack(), 'register': register(), 'register_top': register_top(),
         'sign': sign(), 'pole': pole(), 'pole_tip': pole_tip(), 'reflector': reflector(), 'cardboard': cardboard(), 'carton_top': carton_top(),
         'grill': grill(), 'grill_top': grill_top(), 'meat': meat(), 'glow': glow(), 'stockpot': stockpot(), 'stockpot_lid': stockpot_lid(), 'coat_pile': coat_pile(),
         'blanket': blanket(), 'dash_clock': dash_clock(), 'dash_clock_night': dash_clock(True), 'sack': sack()}
    for n in range(3):
        t[f'machine_{n}'] = machine(n, False)
        t[f'machine_top_{n}'] = machine(n, True)
    for d in DAYS_A + DAYS_B:
        t[f'day_{d}'] = day(d)
    for n in range(2):
        t[f'phone_{n}'] = phone(n == 1)
    for n in range(3):
        t[f'bin_top_{n}'] = bin_top(n)
    for n in range(2):
        t[f'blood_{n}'] = blood(n == 1)
    out = {f'block/lowry/{k}.png': v for k, v in t.items()}
    out.update({f'item/{k}.png': f() for k, (f, _) in ITEMS.items()})
    return out


FULL = [0, 0, 16, 16]


def model(elements, textures, particle, render='cutout'):
    return {'ambientocclusion': True, 'render_type': 'minecraft:' + render, 'textures': {**{k: P + v for k, v in textures.items()}, 'particle': P + particle}, 'elements': elements}


def el(lo, hi, faces, whole=(), cut=None):
    """An element whose faces named in `whole` show their texture entire, however small the face, and those named in `cut` the piece of it given there."""
    return element(lo, hi, faces, uv={**{f: FULL for f in whole}, **(cut or {})} or None)


def cube(sides, up=None, down=None, north=None):
    faces = {'all': sides}
    if up:
        faces['up'] = up
    if down:
        faces['down'] = down
    if north:
        faces['north'] = north
    return el([0, 0, 0], [16, 16, 16], faces)


def fitting_models():
    m = {}
    seat = [el([7, 0, 5], [9, 4, 9], {'all': 'c'}), el([1, 4, 2], [15, 7, 13], {'all': 'm'}), el([1, 7, 12], [15, 20, 15], {'all': 'm', 'north': 'b'}, ('north',))]
    m['seat_0'] = model(seat, {'c': 'chrome', 'm': 'moquette', 'b': 'seat_back'}, 'moquette')
    # 0.4.777: Rudd's sack on the seat beside his, on the road out.
    m['seat_1'] = model(seat + [el([3, 7, 3], [12, 15, 11], {'all': 's'}), el([6, 15, 5], [9, 17, 8], {'all': 's'})],
                        {'c': 'chrome', 'm': 'moquette', 'b': 'seat_back', 's': 'sack'}, 'moquette')
    m['seat_driver_0'] = model([el([7, 0, 5], [9, 4, 9], {'all': 'c'}), el([1, 4, 2], [15, 7, 13], {'all': 'v'}), el([1, 7, 12], [15, 22, 15], {'all': 'v'}),
                                el([3, 10, -6], [13, 20, -5], {'north': 'w', 'south': 'w'}, cut={'north': [0, 0, 10, 10], 'south': [10, 0, 0, 10]}), el([7.5, 8, -5], [8.5, 10, 0], {'all': 'v'})],
                               {'c': 'chrome', 'v': 'vinyl', 'w': 'wheel'}, 'vinyl')
    m['dash_0'] = model([cube('p', up='t', north='d')], {'p': 'vinyl', 't': 'dash_top', 'd': 'dash'}, 'vinyl')
    m['panel_0'] = model([el([0, 0, 0], [16, 16, 16], {'all': 'c', 'north': 'p'})], {'c': 'cream', 'p': 'panel'}, 'panel')
    for kind, tex, bars in (('window', 'window', True), ('windshield', 'windshield', False)):
        parts = [el([0, 0, 7.5], [16, 16, 8.5], {'north': 'g', 'south': 'g'}, ('north', 'south')), el([0, 0, 6], [16, 1, 10], {'all': 'r'})]
        if bars:
            parts += [el([0, 15, 6], [16, 16, 10], {'all': 'r'}), el([0, 1, 6], [1, 15, 10], {'all': 'r'}), el([15, 1, 6], [16, 15, 10], {'all': 'r'})]
        m[f'{kind}_0'] = model(parts, {'g': tex, 'r': 'rubber'}, 'rubber', 'translucent')
    m['roof_light_0'] = model([el([4, 15, 2], [12, 16, 14], {'all': 'c', 'down': 'l'})], {'c': 'chrome', 'l': 'roof_light'}, 'roof_light')
    m['stairwell_0'] = model([el([0, 0, 0], [16, 8, 16], {'all': 'r', 'up': 's'}, ('up',))], {'r': 'rubber', 's': 'stair'}, 'rubber')
    for kind, tex in (('front_door', 'coach_door'), ('front_door_top', 'coach_door_top'), ('front_leaf', 'leaf'), ('front_leaf_top', 'leaf_top')):
        edge = 'rubber' if kind.startswith('front_door') else 'chrome'
        m[f'{kind}_0'] = model([el([0, 0, 7], [16, 16, 9], {'all': 'e', 'north': 'd', 'south': 'd'}, ('north', 'south'))], {'e': edge, 'd': tex}, edge)
        # 0.4.846: folded back, a leaf shows four pixels of itself, not the whole of it pressed into them.
        folded = {'east': [0, 0, 4, 16], 'west': [12, 0, 16, 16]}
        m[f'{kind}_1'] = model([el([0, 0, 6], [3, 16, 10], {'all': 'e', 'east': 'd', 'west': 'd'}, cut=folded),
                                el([13, 0, 6], [16, 16, 10], {'all': 'e', 'east': 'd', 'west': 'd'}, cut=folded)], {'e': edge, 'd': tex}, edge)
    spruce = {'bottom': 'minecraft:block/spruce_door_bottom', 'top': 'minecraft:block/spruce_door_top'}
    m['rear_door_0'] = {'parent': 'minecraft:block/door_bottom_left', 'textures': {**spruce, 'particle': 'minecraft:block/spruce_door_bottom'}}
    m['rear_door_top_0'] = {'parent': 'minecraft:block/door_top_left', 'textures': {**spruce, 'particle': 'minecraft:block/spruce_door_top'}}
    m['shell_0'] = model([cube('s', up='c', down='c')], {'s': 'shell', 'c': 'cream'}, 'cream')
    m['shell_window_0'] = model([cube('w', up='c', down='c')], {'w': 'shell_window', 'c': 'cream'}, 'cream')
    m['shell_front_0'] = model([cube('s', up='c', down='c', north='f')], {'s': 'shell', 'c': 'cream', 'f': 'shell_front'}, 'cream')
    m['shell_wheel_0'] = model([cube('w', up='c', down='c')], {'w': 'shell_wheel', 'c': 'cream'}, 'cream')
    m['shell_roof_0'] = model([cube('c', up='r')], {'c': 'cream', 'r': 'shell_roof'}, 'cream')
    m['chair_row_0'] = model([el([0, 0, 6], [16, 2, 10], {'all': 's'}), el([7.5, 2, 7], [8.5, 10, 9], {'all': 's'}),
                              el([1, 5, 2], [7.5, 6.5, 13], {'all': 'f'}), el([8.5, 5, 2], [15, 6.5, 13], {'all': 'f'}),
                              el([1, 6.5, 12], [7.5, 15, 13.5], {'all': 'f'}), el([8.5, 6.5, 12], [15, 15, 13.5], {'all': 'f'}),
                              el([3, 2, 7], [4, 5, 9], {'all': 's'}), el([12, 2, 7], [13, 5, 9], {'all': 's'})], {'s': 'steel', 'f': 'chair'}, 'chair')
    for n in range(3):
        m[f'machine_{n}'] = model([el([1, 0, 1], [15, 16, 16], {'all': 's', 'north': 'f'}, ('north',))], {'s': 'machine_side', 'f': f'machine_{n}'}, 'machine_side')
        m[f'machine_top_{n}'] = model([el([1, 0, 1], [15, 16, 16], {'all': 's', 'north': 'f'}, ('north',))], {'s': 'machine_side', 'f': f'machine_top_{n}'}, 'machine_side')
    m['board_0'] = model([el([0, 0, 12], [16, 16, 16], {'all': 's', 'north': 'f'}, ('north',))], {'s': 'steel', 'f': 'board'}, 'steel')
    for kind, days in (('board_day_a', DAYS_A), ('board_day_b', DAYS_B)):
        for n, d in enumerate(days):
            m[f'{kind}_{n}'] = model([el([0, 0, 12], [16, 16, 16], {'all': 's', 'north': 'f'}, ('north',))], {'s': 'steel', 'f': f'day_{d}'}, 'steel')
    m['clock_0'] = model([el([3, 3, 14], [13, 13, 16], {'all': 's', 'north': 'f'}, cut={'north': [0, 0, 10, 10]})], {'s': 'steel', 'f': 'clock'}, 'clock')
    for n in range(2):
        m[f'phone_{n}'] = model([el([4, 1, 11], [12, 15, 16], {'all': 'c', 'north': 'f'})], {'c': 'chrome', 'f': f'phone_{n}'}, 'chrome')
    for n in range(3):
        m[f'bin_{n}'] = model([el([3, 0, 3], [13, 13, 13], {'all': 's', 'up': 't'})], {'s': 'bin', 't': f'bin_top_{n}'}, 'bin')
    m['shutter_0'] = model([cube('b', north='s')], {'b': 'brick', 's': 'shutter'}, 'shutter')
    m['bell_0'] = model([el([5, 0, 5], [11, 1, 11], {'all': 's'}), el([6, 1, 6], [10, 3, 10], {'all': 'c'}), el([7.5, 3, 7.5], [8.5, 4, 8.5], {'all': 'c'})],
                        {'s': 'steel', 'c': 'chrome'}, 'chrome')
    m['bay_door_0'] = model([el([0, 11, 8], [16, 16, 16], {'all': 'd'})], {'d': 'bay_door'}, 'bay_door')
    m['bay_door_1'] = model([el([0, 0, 6], [16, 16, 10], {'all': 's', 'north': 'd', 'south': 'd'}, ('north', 'south'))], {'s': 'steel', 'd': 'bay_door'}, 'bay_door')
    m['drifted_glass_0'] = model([cube('g')], {'g': 'drifted'}, 'drifted')
    for n, tex in enumerate(('ceiling_light', 'ceiling_light_off')):
        m[f'ceiling_light_{n}'] = model([el([2, 14, 5], [14, 16, 11], {'all': 's', 'down': 'l'})], {'s': 'steel', 'l': tex}, tex)
    m['lockers_0'] = model([el([0, 0, 2], [16, 16, 16], {'all': 'e', 'north': 'f'}, ('north',))], {'e': 'enamel', 'f': 'lockers'}, 'enamel')
    m['couch_0'] = model([el([0, 0, 1], [16, 8, 15], {'all': 'c'}), el([0, 8, 11], [16, 14, 15], {'all': 'c'})], {'c': 'couch'}, 'couch')
    m['couch_1'] = model([el([0, 0, 1], [16, 8, 15], {'all': 'c'}), el([0, 8, 11], [16, 14, 15], {'all': 'c'}),
                          el([0, 8, 1], [16, 9, 11], {'all': 'b'}), el([1, 9, 8], [6, 11, 11], {'all': 'b'})], {'c': 'couch', 'b': 'blanket'}, 'couch')
    m['paperbacks_0'] = model([el([0, 0, 8], [16, 14, 16], {'all': 'w', 'north': 'b'}, ('north',))], {'w': 'wood', 'b': 'books'}, 'wood')
    m['kettle_0'] = model([el([0, 0, 1], [16, 15, 16], {'all': 'e', 'north': 'f', 'up': 't'}, ('north',)), el([5, 15, 5], [10, 20, 10], {'all': 'k'}),
                           el([10, 16, 7], [11, 19, 8], {'all': 'k'})], {'e': 'enamel', 'f': 'cabinet', 't': 'counter_top', 'k': 'kettle'}, 'enamel')
    m['route_map_0'] = model([el([0, 0, 15], [16, 16, 16], {'all': 'm'}, ('north', 'south'))], {'m': 'route_map'}, 'route_map')
    desk_parts = [el([0, 0, 1], [16, 13, 15], {'all': 'w', 'north': 'd'}, ('north',)), el([0, 13, 0], [16, 15, 16], {'all': 'w'})]
    m['papers_0'] = model(desk_parts + [el([3, 15, 2], [12, 15.5, 11], {'all': 'e', 'up': 'p'}, cut={'up': [0, 0, 9, 9]}), el([4, 15.5, 3], [13, 16, 12], {'all': 'e', 'up': 'p'}, cut={'up': [0, 0, 9, 9]})],
                          {'w': 'wood', 'd': 'desk', 'e': 'paper_edge', 'p': 'papers'}, 'wood')
    m['mic_0'] = model(desk_parts + [el([6, 15, 6], [10, 16, 10], {'all': 's'}), el([7.5, 16, 7.5], [8.5, 22, 8.5], {'all': 's'}), el([7, 22, 6.5], [9, 25, 9.5], {'all': 'm'})],
                       {'w': 'wood', 'd': 'desk', 's': 'steel', 'm': 'mic'}, 'wood')
    m['canopy_0'] = model([el([0, 12, 0], [16, 16, 16], {'all': 's', 'down': 'c', 'up': 'n'})], {'s': 'steel', 'c': 'canopy', 'n': 'snow'}, 'steel')
    counter_body = el([0, 0, 0], [16, 15, 16], {'all': 'w', 'north': 'f', 'up': 't'}, ('north',))
    m['kiosk_counter_0'] = model([counter_body], {'w': 'wood', 'f': 'counter', 't': 'counter_top'}, 'wood')
    m['kiosk_coffee_0'] = model([counter_body, el([3, 15, 6], [13, 25, 14], {'all': 'k', 'north': 'm'}, cut={'north': [0, 0, 10, 10]})],
                                {'w': 'wood', 'f': 'counter', 't': 'counter_top', 'k': 'vinyl', 'm': 'coffee_machine'}, 'wood')
    m['kiosk_candy_0'] = model([counter_body, el([2, 15, 4], [14, 22, 12], {'all': 'c', 'north': 'r'}, cut={'north': [0, 0, 12, 7]})],
                               {'w': 'wood', 'f': 'counter', 't': 'counter_top', 'c': 'chrome', 'r': 'candy_rack'}, 'wood')
    m['kiosk_register_0'] = model([counter_body, el([3, 15, 5], [13, 20, 13], {'all': 'g', 'north': 'r'}, cut={'north': [0, 0, 10, 5]})],
                                  {'w': 'wood', 'f': 'counter', 't': 'counter_top', 'g': 'register_top', 'r': 'register'}, 'wood')
    m['kiosk_sign_0'] = model([el([1, 2, 14], [15, 14, 16], {'all': 's', 'north': 'f'})], {'s': 'steel', 'f': 'sign'}, 'sign')
    cabinet_body = el([0, 0, 1], [16, 15, 16], {'all': 'e', 'north': 'f', 'up': 't'}, ('north',))
    m['grill_0'] = model([cabinet_body, el([2, 15, 3], [14, 19, 13], {'all': 'g', 'up': 'u'})],
                         {'e': 'enamel', 'f': 'cabinet', 't': 'counter_top', 'g': 'grill', 'u': 'grill_top'}, 'grill')
    # 0.4.794: on day 19, meat on the grate.
    m['grill_1'] = model([cabinet_body, el([2, 15, 3], [14, 19, 13], {'all': 'g', 'up': 'u'}),
                          el([3.5, 19, 4], [8.5, 20.5, 9.5], {'all': 'm'}), el([9, 19, 6], [13, 20.5, 12], {'all': 'm'}),
                          el([4, 19, 10.5], [7.5, 20, 12.5], {'all': 'm'})],
                         {'e': 'enamel', 'f': 'cabinet', 't': 'counter_top', 'g': 'grill', 'u': 'grill_top', 'm': 'meat'}, 'grill')
    m['stockpot_0'] = model([cabinet_body, el([3, 15, 4], [13, 25, 14], {'all': 's', 'up': 'l'}), el([7, 25, 8], [9, 26, 10], {'all': 'l'}, cut={f: [0, 0, 2, 2] for f in ('north', 'south', 'east', 'west', 'up')})],
                            {'e': 'enamel', 'f': 'cabinet', 't': 'counter_top', 's': 'stockpot', 'l': 'stockpot_lid'}, 'stockpot')
    m['coat_pile_0'] = model([el([0, 0, 0], [16, 5, 16], {'all': 'c'}), el([2, 5, 1], [14, 9, 14], {'all': 'c'}), el([4, 9, 3], [12, 11, 11], {'all': 'c'})],
                             {'c': 'coat_pile'}, 'coat_pile')
    for n, face in enumerate(('dash_clock_night', 'dash_clock')):
        m[f'dash_clock_{n}'] = model([el([4, 0, 11], [12, 4, 16], {'all': 'v', 'north': 'f'}, ('north',))], {'v': 'vinyl', 'f': face}, 'vinyl')
    for n in range(2):
        m[f'blood_{n}'] = model([el([0, 0, 0], [16, 0.25, 16], {'up': 'b'}, ('up',))], {'b': f'blood_{n}'}, f'blood_{n}')
    m['box_0'] = model([el([2, 0, 2], [14, 7, 14], {'all': 'c', 'up': 't'})], {'c': 'cardboard', 't': 'carton_top'}, 'cardboard')
    m['snow_pole_0'] = model([el([7.5, 0, 7.5], [8.5, 22, 8.5], {'all': 'p'}), el([7.5, 22, 7.5], [8.5, 26, 8.5], {'all': 't'}),
                              el([6.5, 18, 7], [9.5, 20, 7.5], {'all': 'r'}, cut={f: [6, 6, 9, 8] for f in ('north', 'south')})], {'p': 'pole', 't': 'pole_tip', 'r': 'reflector'}, 'pole')
    return m


KINDS = ['seat', 'seat_driver', 'dash', 'panel', 'window', 'windshield', 'roof_light', 'stairwell', 'front_door', 'front_door_top', 'rear_door', 'rear_door_top',
         'shell', 'shell_window', 'shell_front', 'shell_wheel', 'shell_roof',
         'chair_row', 'machine', 'machine_top', 'board', 'board_day_a', 'board_day_b', 'clock', 'phone', 'shutter', 'bell', 'bin', 'bay_door', 'drifted_glass',
         'front_leaf', 'front_leaf_top', 'ceiling_light', 'lockers', 'couch', 'paperbacks', 'kettle', 'route_map', 'papers', 'mic', 'canopy',
         'kiosk_counter', 'kiosk_coffee', 'kiosk_candy', 'kiosk_register', 'kiosk_sign', 'snow_pole', 'box',
         'grill', 'stockpot', 'coat_pile', 'dash_clock', 'blood']
STAGES = {**{k: 1 for k in KINDS}, 'front_door': 2, 'front_door_top': 2, 'phone': 2, 'bin': 3, 'ceiling_light': 2, 'bay_door': 2, 'front_leaf': 2, 'front_leaf_top': 2,
          'machine': 3, 'machine_top': 3, 'board_day_a': 4, 'board_day_b': 4, 'couch': 2, 'seat': 2, 'dash_clock': 2, 'blood': 2, 'grill': 2}
FACING_Y = {'north': 0, 'east': 90, 'south': 180, 'west': 270}
# The rear doors are the game's own door, drawn facing east; the fittings are drawn facing north.
VANILLA_DOOR = {'rear_door', 'rear_door_top'}


def files():
    out = {f'models/block/lowry/{k}.json': v for k, v in fitting_models().items()}
    variants = {}
    for kind in KINDS:
        for facing, y in FACING_Y.items():
            if kind in VANILLA_DOOR:
                y = (y + 270) % 360
            for stage in range(4):
                drawn = stage if stage < STAGES[kind] else STAGES[kind] - 1
                v = {'model': NS + f'block/lowry/{kind}_{drawn}'}
                if y:
                    v['y'] = y
                variants[f'facing={facing},kind={kind},stage={stage}'] = v
    out['blockstates/lowry_fitting.json'] = {'variants': variants}
    for item in ITEMS:
        out[f'models/item/{item}.json'] = {'parent': 'minecraft:item/generated', 'textures': {'layer0': NS + f'item/{item}'}}
    return out


NAMES = {'block.the_oldest_house.lowry_fitting': 'Coach and Terminal Fittings', **{f'item.the_oldest_house.{k}': n for k, (_, n) in ITEMS.items()}}


def main():
    check = argparse.ArgumentParser(); check.add_argument('--check', action='store_true'); check = check.parse_args().check
    images, data = textures(), files()
    models = fitting_models()
    for kind in KINDS:
        for stage in range(STAGES[kind]):
            assert f'{kind}_{stage}' in models, (kind, stage)
    for key, obj in models.items():
        for tex in obj.get('textures', {}).values():
            if tex.startswith('minecraft:'):
                continue
            assert f'block/lowry/{tex.split("lowry/")[1]}.png' in images, (key, tex)
    for rel, im in images.items():
        assert im.size == (16, 16)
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
    worn = worn_coat(); worn_path = A / 'textures/entity/lowry/coat.png'
    if check:
        with Image.open(worn_path) as actual:
            assert actual.convert('RGBA').tobytes() == worn.tobytes(), 'entity/lowry/coat.png'
    else:
        worn_path.parent.mkdir(parents=True, exist_ok=True); worn.save(worn_path, optimize=True)
    lang_path = A / 'lang/en_us.json'; lang = json.loads(lang_path.read_text())
    if check:
        for key, name in NAMES.items():
            assert lang.get(key) == name, key
    else:
        lang.update(NAMES); lang_path.write_text(flicker.dumps(lang, indent=2, ensure_ascii=False) + '\n')
    print(('Verified' if check else 'Drew') + f' the coach and Lowry Transfer: {len(images)} textures, {len(data)} models and states.')


if __name__ == '__main__':
    main()

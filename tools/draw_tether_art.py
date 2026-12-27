"""Tether (0.4.779): the station's fittings, the visor's edge and the Earth.

16x16 textures in vanilla's manner, from small palettes with per-pixel noise and fixed seeds:
- the hull: white plates with their seams and rivets; the module's inside wall, its deck and its ceiling (each a plate outside);
  an equipment rack with its switches and lamps; a yellow handhold; the viewport (a heavy frame round thick glass, seen through);
  the laminated checklist; a hatch, its upper half with a small round window, and an open hatch (the frame alone, passed through);
  the handrail on its stanchion; the bulkhead at the hull's far end, with its warning stripes; the clip on the rail; a ceiling lamp;
- the visor's edge, 256x256, drawn over the screen in first person: the helmet's dark rim, round-cornered, and the glass clear;
- the Earth, 64x64, as the sky draws it: a lit disc, sea and cloud, and the night side dark;
- (0.4.780) the Tether Clip in the hand: wound (bright, the gate shut, the line wound on its reel) and spent (dull, the gate open,
  the reel bare and the line paid out), and its model turning to the spent look;
- (0.4.780) the suit at the end of the second line: a spacesuit on a player model's outer layer, hands bare, with a name tape, and
  its helmet (shell, the visor's rim, and the glass).
- (0.4.787) the hull's plates and the module's inside wall panels two blocks by two, each cut into four pieces for the blocks it
  covers, and the bulkhead's foot with its warning stripes once along the hull, not on every block.

Writes the tether_station and tether_fitting blocks' models and states, the clip's models, and their names. --check verifies everything.
"""
from pathlib import Path
import argparse
import json
import math
import random
import flicker
from PIL import Image

from draw_tank_fittings import dot, fill, frame, element, line, shade
from draw_sphinx_fittings import noisy
from redrawn import art

ROOT = Path(__file__).resolve().parents[1]
A = ROOT / 'src/main/resources/assets/the_oldest_house'
NS = 'the_oldest_house:'
P = NS + 'block/tether/'

HULL = ['#dcdee0', '#d6d8da', '#e0e2e4']
SEAM = '#9ea2a6'
RIVET = '#b4b8bc'
WALL = ['#cfcabd', '#c9c4b7', '#d4cfc2']
DECK = ['#5a5e62', '#54585c', '#606468']
STEEL = ['#7e8286', '#787c80', '#84888c']
DARK = ['#2a2c30', '#26282c', '#2e3034']
YELLOW = ['#d8b02a', '#d0a826', '#e0b82e']
ORANGE = '#d86a1e'


def clear():
    return Image.new('RGBA', (16, 16), (0, 0, 0, 0))


def plate(seed=9101):
    im = noisy(HULL, seed)
    frame(im, 0, 0, 16, 16, SEAM)                          # the seams between plates
    for x, y in ((2, 2), (13, 2), (2, 13), (13, 13), (8, 2), (8, 13)):
        dot(im, x, y, RIVET)                               # rivets along them
    return im


def wall():
    im = noisy(WALL, 9102)
    frame(im, 0, 0, 16, 16, '#aaa596')                     # the panel's edge
    frame(im, 3, 3, 13, 13, '#b8b3a5')                     # a recessed square in it
    fill(im, 4, 10, 9, 12, '#e8e4d8')                      # a stenciled label, too small to read
    line(im, 5, 11, 8, 11, '#6a665c')
    return im










def viewport_frame():
    im = noisy(STEEL, 9107)
    fill(im, 3, 3, 13, 13, '#000000', 0)                   # the glass shows through the frame
    frame(im, 2, 2, 14, 14, '#4a4e52')                     # the gasket
    for x, y in ((1, 1), (14, 1), (1, 14), (14, 14), (8, 1), (8, 14), (1, 8), (14, 8)):
        dot(im, x, y, RIVET)
    return im


def viewport_glass():
    im = clear()
    fill(im, 0, 0, 16, 16, '#9ab4c8', 40)                  # thick glass, a little blue
    line(im, 2, 12, 11, 3, '#ffffff'); line(im, 4, 13, 13, 4, '#ffffff')   # light across it
    im2 = clear()
    for y in range(16):
        for x in range(16):
            r, g, b, a = im.getpixel((x, y))
            im2.putpixel((x, y), (r, g, b, 70 if (r, g, b) == (255, 255, 255) else a))
    return im2


def checklist():
    """The laminated card by the hatch: an orange band, its lines, and the last one underlined in grease pencil. 0.4.846: twelve pixels by thirteen, as large as the card on the
    wall, and the rest of the sheet is its plain edge; the ends of its lines had stood on its sides."""
    im = Image.new('RGBA', (16, 16), '#d0d0c8')
    im.paste(art("""
        eeeeeeeeeeee
        eooooooooooe
        eooooooooooe
        ewwwwwwwwwwe
        ewkkkkkkkkwe
        ewwwwwwwwwwe
        ewkkkkkwwwwe
        ewwwwwwwwwwe
        ewkkkkkkkkwe
        ewwwwwwwwwwe
        ewkkkkkkkwwe
        ewrrrrrrrwwe
        eeeeeeeeeeee""", {'e': '#d0d0c8', 'o': ORANGE, 'w': '#f2f0e8', 'k': '#3a3a40', 'r': '#c02020'}), (2, 1))
    return im


def hatch(top):
    im = noisy(STEEL, 9108 + top)
    frame(im, 0, 0, 16, 16, '#4a4e52')
    if top:
        for y in range(16):                                # a small round window
            for x in range(16):
                d = math.hypot(x - 7.5, y - 8.5)
                if d < 4:
                    im.putpixel((x, y), shade('#14181e', 0))
                elif d < 5:
                    im.putpixel((x, y), shade('#4a4e52', 0))
        dot(im, 6, 7, '#5a6a7a')
    else:
        fill(im, 5, 6, 11, 8, '#2e3034')                   # the handle
        fill(im, 4, 6, 5, 9, '#a8acb0'); fill(im, 11, 6, 12, 9, '#a8acb0')
        for x, y in ((2, 3), (13, 3), (2, 12), (13, 12)):  # the dogs that hold it shut
            fill(im, x - 1, y, x + 1, y + 2, '#5a5e62')
        fill(im, 3, 14, 13, 15, ORANGE)                    # a stripe along its sill
    return im


def hatch_open(half=None):
    im = clear()
    frame(im, 0, 0, 16, 16, '#4a4e52')                     # the frame alone; the hatch has swung back into the wall
    frame(im, 1, 1, 15, 15, '#7e8286')
    if half:                                               # 0.4.837: one half of a way two blocks high has no bar where the other goes on
        for y in ((0, 1) if half == 'lower' else (14, 15)):
            for x in range(1, 15):
                if x in (1, 14):
                    dot(im, x, y, '#7e8286')
                else:
                    im.putpixel((x, y), (0, 0, 0, 0))
    return im


def rail():
    im = noisy(YELLOW, 9110)
    line(im, 0, 7, 15, 7, '#f0cc4a')
    return im




# 0.4.787 (the owner: "the repeated textures for the walls in tether also look poor"): the hull and the module's inside walls are laid
# in plates two blocks by two, so the seams and rivets come every two blocks, not round every one. Each is drawn whole, 32x32, and
# cut into its four pieces; a block shows the piece for where it stands (TetherBlock.Piece). The one-block plate is kept for the
# odd column and for blocks laid before.
PIECES = ['lower_left', 'lower_right', 'upper_left', 'upper_right']
CORNER = {'upper_left': (0, 0), 'upper_right': (16, 0), 'lower_left': (0, 16), 'lower_right': (16, 16)}
MIRROR = {'lower_left': 'lower_right', 'lower_right': 'lower_left', 'upper_left': 'upper_right', 'upper_right': 'upper_left'}


def big(palette, seed):
    im = Image.new('RGBA', (32, 32)); rnd = random.Random(seed)
    for y in range(32):
        for x in range(32):
            im.putpixel((x, y), shade(rnd.choice(palette), 0))
    return im


def put_px(im, x, y, colour):
    if 0 <= x < im.width and 0 <= y < im.height:
        im.putpixel((x, y), shade(colour, 0))


def big_plate():
    im = big(HULL, 9120)
    for i in range(32):
        for x, y in ((i, 0), (i, 31), (0, i), (31, i)):
            put_px(im, x, y, SEAM)                         # the seams round the plate
        put_px(im, i, 1, '#e8eaec'); put_px(im, 1, i, '#e8eaec')       # its lit edge
        put_px(im, i, 30, '#c4c7ca'); put_px(im, 30, i, '#c4c7ca')     # and its shaded one
    for k in (3, 10, 21, 28):                              # rivets along the seams
        for x, y in ((k, 3), (k, 28), (3, k), (28, k)):
            put_px(im, x, y, RIVET); put_px(im, x + 1, y + 1, '#a6aaae')
    return im                                              # plain between its seams, so a long run of them does not read as tiles


def big_wall():
    im = big(WALL, 9121)
    for i in range(32):
        for x, y in ((i, 0), (i, 31), (0, i), (31, i)):
            put_px(im, x, y, '#aaa596')                    # the panel's edge
        if 3 <= i <= 28:
            for x, y in ((i, 3), (i, 28), (3, i), (28, i)):
                put_px(im, x, y, '#b8b3a5')                # a recessed field in it
            put_px(im, i, 4, '#c2bdb0'); put_px(im, 4, i, '#c2bdb0')
    for x in range(6, 15):                                 # a stenciled label low on it, too small to read
        for y in range(23, 26):
            put_px(im, x, y, '#e8e4d8')
    for x in range(7, 14):
        put_px(im, x, 24, '#6a665c')
    for x, y in ((6, 6), (25, 6), (6, 25), (25, 25)):      # the fasteners at its corners
        put_px(im, x, y, '#9a9588')
    return im


def piece_of(whole, piece):
    x, y = CORNER[piece]
    return whole.crop((x, y, x + 16, y + 16))


def foot(im):
    """The warning stripes along a block's foot, in step from block to block (their period divides sixteen)."""
    im = im.copy()
    for x in range(16):
        put_px(im, x, 10, '#2a2c30')
        for y in range(11, 16):
            put_px(im, x, y, '#1a1a1a' if ((x + y) // 4) % 2 else '#e0b82e')
    return im


def bulkhead():
    return foot(plate())


def clip():
    im = noisy(['#c8ccd0', '#c0c4c8', '#d0d4d8'], 9113)    # a steel carabiner
    line(im, 0, 8, 15, 8, '#8a8e92')
    return im




def new_sheet(color):
    return Image.new('RGBA', (16, 16), color)


def laid(im, x, y, ink, rows):
    """A front drawn a letter to a pixel, laid on its sheet where the model's face lies, so one pixel of it is one of the model."""
    front = art(rows, ink)
    im.paste(front, (x, y), front)
    return im


def lamp():
    # A lit panel, two tubes behind its cover. 0.4.846: ten pixels a side, as the lamp is, in the middle of its sheet; so are the gauge and the laptop below.
    return laid(new_sheet('#9ea2a6'), 3, 3, dict(f='#b2b6ba', d='#868a8e', w='#f4f8ff', s='#dfe6f2'), """
        ffffffffff
        fwwwwwwwwd
        fwsswwsswd
        fwsswwsswd
        fwsswwsswd
        fwsswwsswd
        fwsswwsswd
        fwsswwsswd
        fwwwwwwwwd
        dddddddddd""")


def carabiner(im, body, light, dark, gate, gate_dark, open_gate, shine=None):
    """The clip itself, upright in the slot's upper left: a steel D, two pixels thick, its gate on the right."""
    for x in range(3, 8):
        dot(im, x, 1, dark); dot(im, x, 2, body)           # the top of the D
        dot(im, x, 11, dark); dot(im, x, 10, body)         # its foot
    for y in range(2, 11):
        dot(im, 2, y, dark); dot(im, 3, y, light)          # the spine, catching the light
    for y in range(3, 6):
        dot(im, 3, y, shine or light)                      # a glint on it, while it is new
    dot(im, 8, 2, dark); dot(im, 8, 10, dark)              # its rounded corners
    if open_gate:
        line(im, 7, 9, 5, 4, gate); dot(im, 6, 9, gate_dark)    # the gate swung in, the D open at its top right
        dot(im, 8, 9, dark)
    else:
        for y in range(3, 10):
            dot(im, 8, y, gate_dark); dot(im, 7, y, gate)  # the gate, shut
    fill(im, 5, 11, 7, 13, dark)                           # the eye the line is tied through


def reel(im, full, flange, drum):
    """The small reel the line is kept on, below and right of the clip: its two cheeks, and between them the line wound round, or the
    bare drum."""
    for y in range(9, 16):
        dot(im, 9, y, flange); dot(im, 15, y, flange)
    for y in range(10, 15):
        for x in range(10, 15):
            dot(im, x, y, ('#f2f2ee' if y % 2 == 0 else '#c4c4bc') if full else drum)
    if not full:
        line(im, 10, 12, 14, 12, flange)


def clip_item():
    """The Tether Clip, wound: bright, the gate shut, its line wound on the reel."""
    im = clear()
    carabiner(im, '#d8dce0', '#eef2f6', '#5a5e64', ORANGE, '#a04e14', False, '#ffffff')
    reel(im, True, '#5a5e64', None)
    line(im, 6, 13, 8, 13, '#e8e8e4')                      # tied through the eye
    return im


def clip_spent():
    """Spent: dull, the gate open, the reel bare and the line paid out, trailing away."""
    im = clear()
    carabiner(im, '#8e9296', '#9a9ea2', '#4a4e52', '#8a5a36', '#6a4428', True)
    reel(im, False, '#4a4e52', '#7c8084')
    for (x0, y0), (x1, y1) in zip([(5, 13), (4, 14), (2, 15)], [(4, 14), (2, 15), (0, 15)]):
        line(im, x0, y0, x1, y1, '#b4b4ac')
    return im

def put(im, x0, y0, x1, y1, colour, a=255):
    """A filled rectangle on a picture of any size (the station's own helpers stop at sixteen pixels)."""
    r, g, b = (int(colour[i:i + 2], 16) for i in (1, 3, 5))
    for y in range(y0, y1):
        for x in range(x0, x1):
            im.putpixel((x, y), (r, g, b, a))


def suit_skin():
    """The spacesuit over a player model, in the skin's own layout, on its outer layer only (the jacket, the sleeves, the trousers'
    overlay), so the skin beneath shows where it is left clear: the hands, gloves off, and the head, under the helmet. White cloth with
    darker cuffs, boots, a belt with the line's ring at the front, a pack on the back, and a blank name tape on the chest, where the
    name is written."""
    im = Image.new('RGBA', (64, 64), (0, 0, 0, 0))
    cloth = noisy(['#e4e4e0', '#dcdcd8', '#eaeae6'], 9131)
    for x0, y0, x1, y1 in ((16, 32, 40, 48), (40, 32, 56, 48), (48, 48, 64, 64), (0, 32, 16, 48), (0, 48, 16, 64)):
        for y in range(y0, y1):
            for x in range(x0, x1):
                im.putpixel((x, y), cloth.getpixel((x % 16, y % 16)))
    put(im, 40, 44, 56, 45, '#9a9ea2'); put(im, 48, 60, 64, 61, '#9a9ea2')      # the cuffs
    put(im, 40, 45, 56, 48, '#000000', 0); put(im, 48, 61, 64, 64, '#000000', 0)  # the hands bare below them
    put(im, 48, 32, 52, 36, '#000000', 0); put(im, 56, 48, 60, 52, '#000000', 0)  # and the sleeves open at the wrist
    put(im, 0, 45, 16, 48, '#5a5e64'); put(im, 0, 61, 16, 64, '#5a5e64')        # the boots
    put(im, 16, 45, 40, 46, '#7e8286')                                          # the belt, all the way round
    put(im, 23, 45, 25, 47, ORANGE)                                             # the line's ring at the front
    put(im, 33, 37, 39, 45, '#b4b8bc'); put(im, 34, 38, 38, 44, '#9ea2a6')      # the pack on the back
    put(im, 21, 37, 27, 39, '#f6f6f2')                                          # the name tape
    for x in range(21, 27):
        im.putpixel((x, 39), (90, 94, 100, 255))
    put(im, 22, 41, 26, 43, '#7e8286'); im.putpixel((23, 41), (216, 106, 30, 255))  # the chest's controls
    return im


def helmet():
    """The helmet, 32x32: its shell (top left), its front with the visor's rim round a clear hole (top right), and the visor's glass,
    faint and see-through (bottom left)."""
    im = Image.new('RGBA', (32, 32), (0, 0, 0, 0))
    shell = noisy(['#eeeeea', '#e8e8e4', '#f2f2ee'], 9132)
    im.paste(shell, (0, 0)); im.paste(shell, (16, 0))
    for x in range(16):
        im.putpixel((x, 15), (190, 192, 196, 255))                           # the seam at the neck ring
    put(im, 18, 2, 30, 12, '#2a2c30'); put(im, 19, 3, 29, 11, '#c8a040')     # the visor's rim, dark, with a gold edge
    put(im, 19, 3, 29, 11, '#000000', 0)                                     # and the hole the glass is set in
    put(im, 0, 16, 16, 32, '#9ab0c4', 70)
    for i in range(6):
        im.putpixel((3 + i, 18 + i), (230, 240, 250, 120))                   # a streak of light across the glass
    return im


def visor():
    """The helmet's rim round the screen: dark, a little blue at its inner edge, the corners rounded; the glass clear."""
    n = 256
    im = Image.new('RGBA', (n, n), (0, 0, 0, 0))
    px = im.load()
    for y in range(n):
        for x in range(n):
            u, v = (x + .5) / n * 2 - 1, (y + .5) / n * 2 - 1
            # a rounded rectangle's distance: wide, a little narrower top and bottom, as a visor is
            qx, qy = abs(u) / .97, abs(v) / .90
            k = 4.0
            d = (qx ** k + qy ** k) ** (1 / k)
            if d < .92:
                continue
            t = min(1, (d - .92) / .06)
            edge = max(0, 1 - abs(d - .935) / .015)     # light caught on the glass's edge
            r = int(10 + 30 * edge); g = int(12 + 40 * edge); b = int(16 + 56 * edge)
            px[x, y] = (r, g, b, int(255 * t))
    return im


def earth():
    """The Earth from far off: a disc lit from one side, sea and cloud, the night side dark, a thin bright edge of air."""
    n = 64
    rnd = random.Random(10842)
    blobs = [(rnd.uniform(-1, 1), rnd.uniform(-1, 1), rnd.uniform(.12, .35)) for _ in range(14)]
    land = [(rnd.uniform(-.8, .8), rnd.uniform(-.8, .8), rnd.uniform(.15, .3)) for _ in range(5)]
    im = Image.new('RGBA', (n, n), (0, 0, 0, 0))
    px = im.load()
    sun = (-.6, -.35, .72)
    for y in range(n):
        for x in range(n):
            u, v = (x + .5) / n * 2 - 1, (y + .5) / n * 2 - 1
            rr = u * u + v * v
            if rr > 1:
                continue
            z = math.sqrt(1 - rr)
            lit = max(0, u * sun[0] + v * sun[1] + z * sun[2])
            sea = (24, 62, 132)
            col = sea
            if any((u - a) ** 2 + (v - b) ** 2 < s * s for a, b, s in land):
                col = (70, 96, 52)
            cloud = sum(max(0, 1 - ((u - a) ** 2 + (v - b) ** 2 * 3) / (s * s)) for a, b, s in blobs)
            if cloud > .6:
                col = (230, 236, 242)
            k = .08 + .92 * lit
            limb = max(0, 1 - z / .25) * lit
            r = int(min(255, col[0] * k + 120 * limb)); g = int(min(255, col[1] * k + 170 * limb)); b = int(min(255, col[2] * k + 255 * limb))
            px[x, y] = (r, g, b, 255)
    return im


# ------------------------------------------------------------------------------------------------ 0.4.813: the lived-in station
# The review (tether.md, findings 1, 2, 3, 6, 7, 8 and 12): the hull's plates in variants and with frame numbers, so 600 blocks do
# not read as one plate; the deck and the ceiling laid two by two; the rack in three faces; the module's kit (a sleeping bag, a
# galley, lockers, screens, stowage and its nets, a photo); the airlock's suit hooks and gauge; the outside (antennas, radiators,
# solar wings, a truss under the hull, the node module's blanket); the far hatch and the way in as hatches of the station's own;
# and the line as a woven strap. Every picture here is drawn for the station alone.

GLYPHS = {
    '0': ['111', '101', '101', '101', '111'], '1': ['010', '110', '010', '010', '111'], '2': ['111', '001', '111', '100', '111'],
    '3': ['111', '001', '011', '001', '111'], '4': ['101', '101', '111', '001', '001'], '5': ['111', '100', '111', '001', '111'],
    '6': ['111', '100', '111', '101', '111'], '7': ['111', '001', '010', '010', '010'], '8': ['111', '101', '111', '101', '111'],
    '9': ['111', '101', '111', '001', '111'], 'A': ['010', '101', '111', '101', '101'], 'D': ['110', '101', '101', '101', '110'],
    'E': ['111', '100', '110', '100', '111'], 'F': ['111', '100', '110', '100', '100'], 'H': ['101', '101', '111', '101', '101'],
    'I': ['1', '1', '1', '1', '1'], 'N': ['101', '111', '111', '101', '101'], 'O': ['111', '101', '101', '101', '111'],
    'P': ['110', '101', '110', '100', '100'], 'R': ['110', '101', '110', '101', '101'], 'S': ['011', '100', '010', '001', '110'],
    'T': ['111', '010', '010', '010', '010'], 'W': ['10001', '10001', '10101', '10101', '01010'], ' ': ['0', '0', '0', '0', '0'],
}


def text_width(s):
    return sum(len(GLYPHS[c][0]) + 1 for c in s) - 1


def stencil(im, x, y, s, colour, worn=None, seed=0, glyphs=None):
    """Letters three pixels by five (W five wide), a pixel apart. worn: the share of pixels the paint has lost; glyphs: letters drawn
    otherwise than GLYPHS has them."""
    rnd = random.Random(seed)
    for c in s:
        rows = (glyphs or {}).get(c) or GLYPHS[c]
        for j, row in enumerate(rows):
            for i, bit in enumerate(row):
                if bit == '1' and not (worn and rnd.random() < worn):
                    put_px(im, x + i, y + j, colour)
        x += len(rows[0]) + 1


def canvas(w, h, palette, seed):
    im = Image.new('RGBA', (w, h)); rnd = random.Random(seed)
    for y in range(h):
        for x in range(w):
            im.putpixel((x, y), shade(rnd.choice(palette), 0))
    return im


def rect(im, x0, y0, x1, y1, colour, a=255):
    for y in range(max(0, y0), min(im.height, y1)):
        for x in range(max(0, x0), min(im.width, x1)):
            im.putpixel((x, y), shade(colour, 0, a))


def box(im, x0, y0, x1, y1, colour):
    for x in range(x0, x1):
        put_px(im, x, y0, colour); put_px(im, x, y1 - 1, colour)
    for y in range(y0, y1):
        put_px(im, x0, y, colour); put_px(im, x1 - 1, y, colour)


def seg(im, x0, y0, x1, y1, colour):
    n = max(abs(x1 - x0), abs(y1 - y0), 1)
    for i in range(n + 1):
        put_px(im, round(x0 + (x1 - x0) * i / n), round(y0 + (y1 - y0) * i / n), colour)


def tint(im, x, y, k):
    """Lightens (k > 0) or darkens what is already at a pixel, keeping its own grain."""
    if 0 <= x < im.width and 0 <= y < im.height:
        r, g, b, a = im.getpixel((x, y))
        im.putpixel((x, y), (max(0, min(255, r + k)), max(0, min(255, g + k)), max(0, min(255, b + k)), a))


def pieces(whole):
    return {piece: piece_of(whole, piece) for piece in PIECES}


def hull_base(seed):
    """A plate two by two with its seams, lit and shaded edges and rivets, on its own grain."""
    im = big(HULL, seed)
    for i in range(32):
        for x, y in ((i, 0), (i, 31), (0, i), (31, i)):
            put_px(im, x, y, SEAM)
        put_px(im, i, 1, '#e8eaec'); put_px(im, 1, i, '#e8eaec')
        put_px(im, i, 30, '#c4c7ca'); put_px(im, 30, i, '#c4c7ca')
    for k in (3, 10, 21, 28):
        for x, y in ((k, 3), (k, 28), (3, k), (28, k)):
            put_px(im, x, y, RIVET); put_px(im, x + 1, y + 1, '#a6aaae')
    return im


def plate_scuffed():
    """Scuffed by boots and kit dragged along it: short streaks running with the walk, and a smudge of grime by a rivet row."""
    im = hull_base(9140); rnd = random.Random(9141)
    for _ in range(14):
        x, y, n = rnd.randint(4, 27), rnd.randint(4, 24), rnd.randint(2, 6)
        k = rnd.choice((-22, -16, -12, 10))
        for j in range(n):
            tint(im, x + (j // 3) * rnd.choice((0, 1)), y + j, k)
    for x in range(5, 12):
        for y in range(25, 28):
            if rnd.random() < .6:
                tint(im, x, y, -14)
    return im


def plate_pitted():
    """Pitted by micrometeoroids: small craters, each dark with a bright rim on its sunward side, and one chipped rivet."""
    im = hull_base(9142); rnd = random.Random(9143)
    for _ in range(11):
        x, y = rnd.randint(5, 26), rnd.randint(5, 26)
        put_px(im, x, y, '#6a6e72'); put_px(im, x - 1, y - 1, '#f2f4f6')
        if rnd.random() < .4:
            put_px(im, x + 1, y, '#8a8e92'); put_px(im, x, y - 1, '#f2f4f6')
    put_px(im, 21, 3, '#7a7e82'); put_px(im, 22, 4, '#7a7e82')
    for x, y in ((14, 17), (15, 17), (14, 18), (16, 16)):  # one wider strike with a ring of spall round it
        put_px(im, x, y, '#5a5e62')
    for x, y in ((13, 16), (13, 18), (17, 17), (15, 19), (16, 15)):
        tint(im, x, y, -18)
    return im


def plate_no_step():
    """A plate with a stencil boxed on it, half worn off, and a fainter scuff."""
    im = hull_base(9144)
    w = text_width('NO STEP')
    box(im, (32 - w) // 2 - 2, 10, (32 - w) // 2 + w + 2, 21, '#c8541a')
    stencil(im, (32 - w) // 2, 13, 'NO STEP', '#c8541a')
    rnd = random.Random(9146)
    for _ in range(6):
        tint(im, rnd.randint(5, 26), rnd.randint(22, 27), -12)
    return im


def tread_base(seed):
    """A one-block plate down the hull's middle, where boots go: framed all round, a darker band worn down its middle with the walk,
    the paint polished thin in it."""
    im = noisy(HULL, seed); rnd = random.Random(seed + 1)
    frame(im, 0, 0, 16, 16, SEAM)
    for y in range(1, 15):
        for x in range(4, 12):
            tint(im, x, y, -26 if 5 <= x <= 10 else -12)
            if rnd.random() < .12:
                tint(im, x, y, 14)                         # where the metal shows bright through the paint
    for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)):
        dot(im, x, y, RIVET)
    return im


def plate_tread():
    return tread_base(9147)


def plate_edge():
    """The hull's edge plate: a raised lip along its right side, lit on top and shaded on its outer face, riveted down."""
    im = noisy(HULL, 9148)
    frame(im, 0, 0, 16, 16, SEAM)
    for y in range(16):
        dot(im, 12, y, '#eef0f2'); dot(im, 13, y, '#cfd2d5'); dot(im, 14, y, '#b2b6ba'); dot(im, 15, y, '#8e9296')
    for y in (2, 7, 12):
        dot(im, 13, y, RIVET); dot(im, 14, y + 1, '#9a9ea2')
    for x, y in ((2, 2), (2, 13)):
        dot(im, x, y, RIVET)
    return im


def frame_mark(n):
    """The plate stamped with its frame number, every ten blocks down the hull: the tread's plate with a stenciled box."""
    im = tread_base(9150 + n)
    rect(im, 2, 2, 14, 14, '#eceef0')                    # the stencil's painted ground
    stencil(im, 7, 3, 'F', '#2e3034')
    s = str(n)
    stencil(im, 8 - (text_width(s) + 1) // 2, 8, s, '#2e3034')
    return im


def deck_grating(bar):
    """The module's deck, two blocks by two: an open grating of square cells on its frame, and across it a foot-restraint bar,
    a loop of yellow tube on two feet, that a reader hooks a toe under."""
    im = canvas(32, 32, DECK, 9160 if bar else 9161)
    for y in range(32):
        for x in range(32):
            if x % 4 in (1, 2) and y % 4 in (1, 2):
                put_px(im, x, y, '#1e2024' if (x + y) % 3 else '#24272b')   # the cells, dark beneath
            elif x % 4 == 0 and y % 4 == 0:
                put_px(im, x, y, '#72767a')                # the bars' crossings, catching the light
    box(im, 0, 0, 32, 32, '#3e4246')
    if bar:
        for x in range(6, 26):
            put_px(im, x, 14, '#f0cc4a'); put_px(im, x, 15, '#d8b02a'); put_px(im, x, 16, '#a8861c')
        for x0 in (4, 26):
            rect(im, x0, 13, x0 + 2, 18, '#7e8286'); put_px(im, x0, 13, '#a8acb0')
    return im


def deck_whole():
    im = noisy(DECK, 9162)
    for y in range(16):
        for x in range(16):
            if x % 4 in (1, 2) and y % 4 in (1, 2):
                dot(im, x, y, '#1e2024')
    frame(im, 0, 0, 16, 16, '#3e4246')
    return im


CEIL = ['#dadad4', '#d4d4ce', '#dedfd8']


def ceiling_panel():
    """The ceiling, two blocks by two: panels with fasteners, a light trough down the middle (a recessed channel with its diffuser),
    and a grille for the air in one corner."""
    im = canvas(32, 32, CEIL, 9163)
    box(im, 0, 0, 32, 32, '#a6a69e')
    for y in range(32):
        put_px(im, 13, y, '#8a8a82'); put_px(im, 18, y, '#8a8a82')
        for x in (14, 15, 16, 17):
            put_px(im, x, y, '#eef2f6' if x in (15, 16) else '#dfe4ea')
    for y in (0, 31):
        for x in range(13, 19):
            put_px(im, x, y, '#8a8a82')
    for x, y in ((3, 3), (10, 3), (3, 28), (10, 28), (21, 3), (28, 3), (21, 28), (28, 28)):
        put_px(im, x, y, '#9c9c94')
    for y in range(22, 28, 2):                            # the grille
        for x in range(22, 29):
            put_px(im, x, y, '#7a7a72')
    return im


def ceiling_whole():
    im = noisy(CEIL, 9164)
    frame(im, 0, 0, 16, 16, '#a6a69e')
    for y in range(16):
        dot(im, 7, y, '#eef2f6'); dot(im, 8, y, '#eef2f6'); dot(im, 6, y, '#8a8a82'); dot(im, 9, y, '#8a8a82')
    return im


def rack_drawers():
    """The rack's lowest row: three drawers, each with a handle and a label card."""
    im = noisy(DARK, 9165)
    frame(im, 0, 0, 16, 16, '#45484c')
    for y0 in (1, 6, 11):
        box(im, 1, y0, 15, y0 + 4, '#3a3d42')
        rect(im, 3, y0 + 1, 8, y0 + 3, '#e8e4d8'); seg(im, 4, y0 + 2, 6, y0 + 2, '#6a665c')
        rect(im, 10, y0 + 2, 14, y0 + 3, '#a8acb0')
    return im


def rack_patch():
    """The rack's middle row: a patch panel, two rows of ports and the short leads looped between them."""
    im = noisy(DARK, 9166)
    frame(im, 0, 0, 16, 16, '#45484c')
    for y in (3, 9):
        for x in range(2, 15, 2):
            dot(im, x, y, '#101214'); dot(im, x, y + 1, '#5a5e62')
    for x0, x1, colour in ((2, 8, '#3a7ad0'), (4, 12, '#e0a030'), (6, 14, '#d84a3a'), (10, 2, '#6ac070')):
        seg(im, x0, 5, (x0 + x1) // 2, 7, colour); seg(im, (x0 + x1) // 2, 7, x1, 8, colour)
    for x in range(2, 15, 3):
        dot(im, x, 13, '#5ae070' if x % 2 else '#3a3d42')
    return im


def rack_screen():
    """The rack's top row: a small screen in its bezel, its lines of figures and a plot."""
    im = noisy(DARK, 9167)
    frame(im, 0, 0, 16, 16, '#45484c')
    rect(im, 2, 2, 14, 11, '#0c1a14')
    for y in (3, 5):
        seg(im, 3, y, 9 if y == 3 else 11, y, '#5ad08a')
    for x in range(3, 13):
        dot(im, x, 9 - (x * 7 % 5) // 2, '#9ae0b0')
    for x in (4, 8, 12):
        dot(im, x, 13, '#a8acb0')
    return im


def locker():
    """A crew locker set in the wall: its door with slots for air at the top, a name card, two velcro patches and a latch."""
    im = noisy(['#b8beba', '#b2b8b4', '#bec4c0'], 9168)
    frame(im, 0, 0, 16, 16, '#7a807c')
    for y in (2, 4):
        seg(im, 4, y, 11, y, '#5a605c')
    rect(im, 4, 6, 12, 9, '#f2f0e8'); seg(im, 5, 7, 10, 7, '#4a4a50')
    rect(im, 2, 11, 5, 13, '#3a3a3a'); rect(im, 11, 11, 14, 13, '#3a3a3a')
    rect(im, 7, 12, 9, 15, '#d8b02a')
    return im


def galley():
    """The galley: a food warmer's small door with its window, a strip of food pouches held by elastic, and the water spigot."""
    im = noisy(['#c4c6c2', '#bec0bc', '#cacbc8'], 9169)
    frame(im, 0, 0, 16, 16, '#868884')
    box(im, 1, 1, 9, 7, '#5a5c58'); rect(im, 2, 2, 8, 6, '#2a2c2a'); dot(im, 3, 3, '#6a6c6a')
    dot(im, 7, 5, '#e0a030')
    for i, colour in enumerate(('#e8d8a8', '#c87a3a', '#e8d8a8', '#6a9a50', '#d0c090')):
        rect(im, 1 + i * 3, 9, 3 + i * 3, 14, colour); dot(im, 1 + i * 3, 9, '#ffffff')
    seg(im, 0, 10, 15, 10, '#2e3034')
    rect(im, 11, 2, 14, 6, '#7e8286'); rect(im, 12, 6, 13, 8, '#a8acb0')
    return im


def collar(top):
    """The collar the House's door is bolted into: a band of steel ring with bolts along both its edges and a hose clamp across it."""
    im = noisy(STEEL, 9170 + top)
    frame(im, 0, 0, 16, 16, '#4a4e52')
    for i in range(1, 15, 3):
        if top:
            dot(im, i, 2, RIVET); dot(im, i, 13, RIVET); dot(im, i + 1, 3, '#5a5e62'); dot(im, i + 1, 14, '#5a5e62')
        else:
            dot(im, 2, i, RIVET); dot(im, 13, i, RIVET); dot(im, 3, i + 1, '#5a5e62'); dot(im, 14, i + 1, '#5a5e62')
    for k in range(16):
        if top:
            dot(im, 7, k, '#c8ccd0'); dot(im, 8, k, '#9a9ea2')
        else:
            dot(im, k, 7, '#c8ccd0'); dot(im, k, 8, '#9a9ea2')
    if top:
        fill(im, 6, 5, 10, 11, '#6a6e72'); dot(im, 8, 6, '#d0d4d8')
    else:
        fill(im, 5, 6, 11, 10, '#6a6e72'); dot(im, 6, 8, '#d0d4d8')
    return im


BLANKET = ['#ece6d2', '#e6e0cc', '#f0ead8']


def node_blanket():
    """The node module's skin: insulation blanket quilted in diamonds over the hull, its stitching, a seam laced across, and a
    handrail's foot."""
    im = canvas(32, 32, BLANKET, 9172)
    for y in range(32):
        for x in range(32):
            if (x + y) % 8 == 0 or (x - y) % 8 == 0:
                put_px(im, x, y, '#c8c0a8')
            elif (x + y) % 8 == 1:
                tint(im, x, y, -6)
    for x in range(32):
        put_px(im, x, 15, '#b4ac94'); put_px(im, x, 16, '#f6f2e6')
    for x in range(2, 32, 4):
        put_px(im, x, 14, '#8a8470'); put_px(im, x + 1, 17, '#8a8470')
    rect(im, 24, 4, 28, 8, '#d8b02a'); box(im, 24, 4, 28, 8, '#a8861c')
    return im


def sleep_bag(top):
    """The sleeping bag tethered upright to the wall, zipped, with its straps; at the top the hood, a small pillow strapped in and
    an eye mask clipped to it."""
    im = clear()
    body = noisy(['#5a6a8a', '#566684', '#5e6e8e'], 9174 + top)
    for y in range(16):
        for x in range(2, 14):
            im.putpixel((x, y), body.getpixel((x, y)))
    for y in range(16):
        dot(im, 2, y, '#3e4a62'); dot(im, 13, y, '#3e4a62')
        if y % 4 == 2:
            seg(im, 3, y, 12, y, '#4c5a76')
    if top:
        rect(im, 4, 3, 12, 8, '#e4e0d4'); rect(im, 5, 2, 11, 3, '#e4e0d4'); rect(im, 5, 8, 11, 9, '#d4d0c4')   # a soft pillow
        seg(im, 4, 5, 11, 5, '#3a3a3a')                    # strapped in
        rect(im, 5, 9, 11, 11, '#2a2c34'); dot(im, 5, 10, '#6a6c74')
        rect(im, 6, 0, 10, 2, '#7e8286')                  # the strap's buckle to the wall
    else:
        for y in range(16):
            dot(im, 10, y, '#9aa0a8')                      # the zip
        rect(im, 2, 5, 14, 7, '#3a3a3a'); rect(im, 2, 12, 14, 14, '#3a3a3a')    # the straps round it
    return im


def stowage():
    """A cloth stowage bag: a soft box with velcro straps over its flap, a label pocket, and a pull loop."""
    im = clear()
    cloth = noisy(['#d4c8a8', '#cec2a2', '#dacfb0'], 9176)
    for y in range(2, 13):
        for x in range(2, 14):
            im.putpixel((x, y), cloth.getpixel((x, y)))
    box(im, 2, 2, 14, 13, '#a49878')
    seg(im, 3, 5, 12, 5, '#b4a888')
    rect(im, 4, 2, 6, 9, '#3a3a3a'); rect(im, 10, 2, 12, 9, '#3a3a3a')
    rect(im, 6, 8, 10, 11, '#f2f0e8'); box(im, 6, 8, 10, 11, '#a8a498')
    rect(im, 7, 13, 9, 14, '#d86a1e')
    return im


def stow_net():
    """The net over a shelf of loose kit: cord knotted in diamonds, see-through between."""
    im = clear()
    for y in range(16):
        for x in range(16):
            if (x + y) % 5 == 0 or (x - y) % 5 == 0:
                im.putpixel((x, y), shade('#2e3034' if (x * y) % 3 else '#3e4044', 0))
    frame(im, 0, 0, 16, 16, '#5a5e62')
    return im


def stow_kit():
    """What the net holds: a food pouch, a rolled towel, a paperback and a tube of something, packed in."""
    im = clear()
    rect(im, 1, 3, 5, 12, '#c87a3a'); rect(im, 1, 3, 5, 4, '#e8e4d8')
    rect(im, 5, 6, 11, 12, '#7a9ab8'); seg(im, 5, 8, 10, 8, '#5a7a98'); seg(im, 5, 10, 10, 10, '#5a7a98')
    rect(im, 11, 2, 14, 12, '#b0463a'); seg(im, 13, 2, 13, 11, '#e8e4d8')
    rect(im, 3, 12, 13, 14, '#a8acb0')
    return im


def wall_screen():
    """A screen on the wall: the station's status, a ground track of the orbit, and the clock."""
    im = noisy(DARK, 9178)
    frame(im, 0, 0, 16, 16, '#45484c')
    rect(im, 1, 2, 15, 13, '#0a1220')
    for x in range(2, 14):
        dot(im, x, 7 + round(2 * math.sin(x / 2.0)), '#4a9ad8')
    dot(im, 9, 7 + round(2 * math.sin(4.5)), '#f0f0f0')
    for x in range(2, 7):
        dot(im, x, 3, '#9ab0c8')
    for x in range(9, 14, 2):
        dot(im, x, 11, '#5ad08a')
    rect(im, 6, 13, 10, 16, '#7e8286')
    return im


def laptop(part):
    """A laptop strapped to a wall arm: its open screen (an email half written) and its keys."""
    ink = dict(d='#26282c', D='#3a3c40', w='#e8ecf0', t='#5a6068', c='#2a2c30', o='#74787e', p='#565a60', b='#4a4c50')
    if part == 0:
        return laid(new_sheet('#3a3c40'), 3, 1, ink, """
            DDDDDDDDDd
            Dwwwwwwwwd
            Dwttttttwd
            Dwwwwwwwwd
            Dwtttttwwd
            Dwwwwwwwwd
            Dwttcwwwwd
            dddddddddd""")
    return laid(new_sheet('#3a3c40'), 3, 6, ink, """
        dddddddddd
        dopopopopd
        dpopopopod
        dopooooopd
        dDDDDDDDDd
        dDDbbbbDDd
        dDDbbbbDDd
        dddddddddd""")


def cable():
    """A bundle of cables run along the ceiling's edge: strands with their stripes, and a tie every few pixels."""
    im = clear()
    strands = ['#5a5e62', '#3a7ad0', '#7e8286', '#e0a030', '#4a4e52', '#8a8e92']
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), shade(strands[y % 6], (x * 5 + y * 3) % 7 - 3))
    for x in range(1, 16, 5):
        for y in range(16):
            dot(im, x, y, '#e8e8e4')
    return im


def suit_hook():
    """The board the suits hang from, by the outer hatch: two hooks, numbered; on one the comms cap still hangs, the other is empty."""
    im = clear()
    board = noisy(STEEL, 9181)
    for y in range(1, 15):
        for x in range(1, 15):
            im.putpixel((x, y), board.getpixel((x, y)))
    box(im, 1, 1, 15, 15, '#4a4e52')
    stencil(im, 3, 2, '1', '#2a2c30'); stencil(im, 10, 2, '2', '#2a2c30')
    for x in (4, 11):
        rect(im, x, 8, x + 1, 11, '#d8dce0'); dot(im, x - 1, 11, '#d8dce0')
    rect(im, 2, 10, 6, 14, '#e8e4d8'); box(im, 2, 10, 6, 14, '#5a5c60'); dot(im, 3, 12, '#2a2c30')
    return im


def gauge():
    """The airlock's pressure gauge: a round dial, its ticks, the needle just short of the green, set in the steel of its box."""
    return laid(noisy(STEEL, 9182), 3, 3, dict(k='#2e3034', w='#f2f0e8', t='#7c7e84', g='#4fae66', r='#d84a3a', n='#c02020', h='#2a2c30'), """
        ..kkkkkk..
        .kwwttwwk.
        kwtwwwwtwk
        kwwwwwnwgk
        ktwwwnwwgk
        ktwwhwwwgk
        krwwwwwwwk
        kwrwwwwtwk
        .kwwwwwwk.
        ..kkkkkk..""")


def photo():
    """A photo stuck to the wall with a tab of velcro: a house at the end of a path, its door open, a tree beside it. 0.4.846: six pixels by six, as large as it hangs."""
    im = Image.new('RGBA', (16, 16), '#e4e0d4')
    im.paste(art("""
        wwwtww
        wsrssw
        wrrrTw
        wcdcTw
        wgpggw
        wwwwww""", {'w': '#f6f4ee', 't': '#3a3a3a', 's': '#9ab8d0', 'r': '#9a4a38', 'c': '#e8dcc0', 'd': '#2a2420', 'g': '#6a8a4a', 'p': '#d8c898', 'T': '#3e5a32'}), (5, 5))
    return im


def antenna(top):
    """The antenna mast on the module's roof: a lattice tube banded for the cameras; at its top, a small dish."""
    im = noisy(['#e4e6e8', '#dee0e2', '#e8eaec'], 9184 + top)
    for y in range(16):
        dot(im, 0, y, '#9ea2a6'); dot(im, 15, y, '#9ea2a6')
        if y % 4 == 0:
            seg(im, 0, y, 15, y, '#9ea2a6')
        dot(im, (y * 4) % 16, y, '#b4b8bc')
    if top:
        # 0.4.846: twelve pixels across, as the dish is, in the middle of the sheet, on a darker plate: a rim, the bowl and the dark foot of its mast
        im = noisy(['#8e9296', '#94989c', '#888c90'], 9185)
        for y in range(16):
            for x in range(16):
                d = math.hypot(x - 7.5, y - 7.5)
                if d < 6:
                    im.putpixel((x, y), shade('#7e8286' if d < 1.5 else '#f0f0ea' if d < 4.8 else '#d4d6d2', 0))
    else:
        for y in (5, 6, 13, 14):
            seg(im, 0, y, 15, y, '#c8541a')
    return im


def radiator_panel():
    """A radiator wing, two blocks by two: a pale fin panel with its coolant tubes running the length of it, and the manifold."""
    im = canvas(32, 32, ['#f0f2f4', '#eceef0', '#f4f6f8'], 9186)
    box(im, 0, 0, 32, 32, '#9ea2a6')
    for x in range(3, 32, 5):
        for y in range(2, 30):
            put_px(im, x, y, '#c8ccd0'); put_px(im, x + 1, y, '#dcdfe2')
    for x in range(1, 31):
        put_px(im, x, 1, '#7e8286'); put_px(im, x, 2, '#a8acb0'); put_px(im, x, 30, '#7e8286')
    return im


def solar_wing():
    """A solar array wing, two blocks by two: dark cells in rows on a gold frame of film, the fine wires across each cell."""
    im = canvas(32, 32, ['#c8a040', '#c09838', '#d0a848'], 9188)
    rnd = random.Random(9189)
    for cy in range(2, 30, 7):
        for cx in range(2, 30, 7):
            k = rnd.randint(-6, 6)
            for y in range(cy, cy + 6):
                for x in range(cx, cx + 6):
                    lit = 10 if x == cx or y == cy else 0
                    put_px(im, x, y, '#%02x%02x%02x' % shade('#1e2440', k + lit)[:3])
                put_px(im, cx + 2, y, '#3a4466')
            for x in range(cx, cx + 6):
                put_px(im, x, cy + 3, '#3a4466')
    box(im, 0, 0, 32, 32, '#8a6a20')
    return im


def solar_back():
    im = noisy(['#d8d2c0', '#d2ccba', '#ded8c6'], 9190)
    for k in (0, 7, 8, 15):
        seg(im, k, 0, k, 15, '#9ea2a6'); seg(im, 0, k, 15, k, '#9ea2a6')
    return im


def truss():
    """A truss under the hull and along the wings: square tube frame with a cross brace, open between (cut out)."""
    im = clear()
    for k in range(16):
        for x, y in ((k, 0), (k, 15), (0, k), (15, k), (k, k), (15 - k, k)):
            dot(im, x, y, '#a8acb0')
        dot(im, k, 1, '#7e8286'); dot(im, 1, k, '#7e8286')
    for x, y in ((0, 0), (15, 0), (0, 15), (15, 15), (7, 7), (8, 8), (7, 8), (8, 7)):
        dot(im, x, y, '#d0d4d8')
    return im


def nav_light():
    """The amber lamp on the hull. 0.4.846: six pixels a side, as the lamp is, in the middle of its sheet."""
    return laid(noisy(STEEL, 9192), 5, 5, dict(r='#4a4e52', a='#f0b040', l='#ffe8b0'), """
        rrrrrr
        raaaar
        rallar
        rallar
        raaaar
        rrrrrr""")


def far_hatch(upper):
    """The far hatch, a hatch of the station's own: lower, a recessed wheel lock with its spokes and the orange latch bar; upper, a
    round port dark inside, and the hatch's number stenciled over it."""
    im = noisy(['#8a9096', '#848a90', '#90969c'], 9194 + upper)
    frame(im, 0, 0, 16, 16, '#3e4448')
    if upper:
        for y in range(16):
            for x in range(16):
                d = math.hypot(x - 8, y - 9)
                if d < 3.6:
                    im.putpixel((x, y), shade('#06080c', 0))
                elif d < 4.8:
                    im.putpixel((x, y), shade('#3e4448', 0))
        dot(im, 7, 7, '#2a3a4a')
        stencil(im, 2, 1, '2', '#1e2226')
        for x, y in ((13, 2), (2, 13), (13, 13)):
            dot(im, x, y, RIVET)
    else:
        for y in range(16):
            for x in range(16):
                d = math.hypot(x - 7.5, y - 6.5)
                if 4.2 < d < 5.4:
                    im.putpixel((x, y), shade('#2a2e32', 0))
                elif d < 4.2:
                    im.putpixel((x, y), shade('#5a6066', 0))
        for a in range(0, 360, 60):
            t = math.radians(a)
            seg(im, 8, 7, round(7.5 + 3.8 * math.cos(t)), round(6.5 + 3.8 * math.sin(t)), '#b4b8bc')
        dot(im, 7, 6, '#d0d4d8'); dot(im, 8, 6, '#d0d4d8')
        rect(im, 2, 12, 14, 14, ORANGE); seg(im, 2, 12, 13, 12, '#f08a3e')
        rect(im, 1, 14, 15, 16, '#5a6066')
    return im


def entry_hatch(upper):
    """The way in: a hatch that takes the House's own door through into the module. Lower, a kick plate and its lever; upper, a
    round port with the warm light of the hallway in it, and the hatch's number."""
    im = noisy(['#9a9e98', '#949892', '#a0a49e'], 9196 + upper)
    frame(im, 0, 0, 16, 16, '#4a4e4a')
    if upper:
        for y in range(16):
            for x in range(16):
                d = math.hypot(x - 8, y - 9)
                if d < 3.6:
                    im.putpixel((x, y), shade('#e8b870' if d < 2.2 else '#c88a48', 0))
                elif d < 4.8:
                    im.putpixel((x, y), shade('#4a4e4a', 0))
        stencil(im, 2, 1, '1', '#24282a')
    else:
        rect(im, 10, 4, 13, 6, '#d8dce0'); rect(im, 12, 6, 13, 9, '#a8acb0')
        rect(im, 1, 11, 15, 15, '#6a6e68'); seg(im, 1, 11, 14, 11, '#868a84')
        for x in (3, 7, 11):
            dot(im, x, 13, RIVET)
    return im


def line_strap():
    """The tether line as a flat woven strap: a tight diagonal twill, its edges bound, and an orange tracer woven across one end."""
    im = clear()
    for y in range(16):
        for x in range(16):
            twill = (x + y) % 4
            im.putpixel((x, y), shade(['#f2f2ec', '#e2e2da', '#d2d2ca', '#e8e8e2'][twill], 0))
        dot(im, 0, y, '#b8b8b0'); dot(im, 15, y, '#b8b8b0')
    for y in (13, 14):
        for x in range(1, 15):
            dot(im, x, y, '#e07020' if (x + y) % 4 < 2 else '#c85a14')
    return im


def handhold_bar():
    """A handhold: the yellow bar wrapped in two grip bands, so it reads apart from the rail."""
    im = noisy(YELLOW, 9198)
    line(im, 0, 7, 15, 7, '#f0cc4a'); line(im, 0, 9, 15, 9, '#a8861c')
    for x0 in (2, 11):
        fill(im, x0, 0, x0 + 3, 16, '#3a3a3a')
        for y in range(0, 16, 2):
            dot(im, x0 + 1, y, '#5a5a5a')
    return im


def stanchion_post():
    im = noisy(['#8a8e92', '#84888c', '#8e9296'], 9199)
    for y in range(0, 16, 5):
        line(im, 0, y, 15, y, '#6a6e72')
    return im


def lived_in():
    t = {'deck': deck_whole(), 'ceiling': ceiling_whole(), 'rack': rack_drawers(), 'rack_patch': rack_patch(), 'rack_screen': rack_screen(),
         'line': line_strap(), 'handhold': handhold_bar(), 'stanchion': stanchion_post(),
         'plate_tread': plate_tread(), 'plate_edge': plate_edge(), 'locker': locker(), 'galley': galley(),
         'collar_side': collar(0), 'collar_top': collar(1), 'sleep_bag': sleep_bag(0), 'sleep_bag_top': sleep_bag(1),
         'stowage': stowage(), 'stow_net': stow_net(), 'stow_kit': stow_kit(), 'screen': wall_screen(),
         'laptop_screen': laptop(0), 'laptop_keys': laptop(1), 'cable': cable(), 'suit_hook': suit_hook(), 'gauge': gauge(),
         'photo': photo(), 'antenna': antenna(0), 'antenna_top': antenna(1), 'solar_back': solar_back(), 'truss': truss(),
         'nav_light': nav_light(), 'far_hatch_lower': far_hatch(0), 'far_hatch_upper': far_hatch(1),
         'entry_hatch_lower': entry_hatch(0), 'entry_hatch_upper': entry_hatch(1)}
    for name, whole in (('plate_scuffed', plate_scuffed()), ('plate_pitted', plate_pitted()), ('plate_no_step', plate_no_step()),
                        ('deck', deck_grating(False)), ('deck_bar', deck_grating(True)), ('ceiling', ceiling_panel()),
                        ('node', node_blanket()), ('radiator', radiator_panel()), ('solar', solar_wing())):
        for piece, im in pieces(whole).items():
            t[f'{name}_{piece}'] = im
    for n in FRAMES:
        t[f'frame_{n}'] = frame_mark(n)
    return t


FRAMES = list(range(10, 121, 10))


def textures():
    t = {'plate': plate(), 'wall': wall(), 'viewport_frame': viewport_frame(), 'viewport_glass': viewport_glass(), 'checklist': checklist(),
         'hatch': hatch(0), 'hatch_top': hatch(1), 'hatch_open': hatch_open(), 'hatch_open_lower': hatch_open('lower'), 'hatch_open_upper': hatch_open('upper'), 'rail': rail(),
         'bulkhead': bulkhead(), 'clip': clip(), 'lamp': lamp(), 'steel': noisy(STEEL, 9115)}
    t.update(lived_in())
    hull, panel = big_plate(), big_wall()
    for piece in PIECES:
        t['plate_' + piece] = piece_of(hull, piece)
        t['wall_' + piece] = piece_of(panel, piece)
        t['bulkhead_' + piece] = foot(piece_of(hull, piece))
    out = {f'block/tether/{k}.png': v for k, v in t.items()}
    out['item/tether_clip.png'] = clip_item()
    out['item/tether_clip_spent.png'] = clip_spent()
    out['entity/tether_suit.png'] = suit_skin()
    out['entity/tether_helmet.png'] = helmet()
    out['gui/tether_visor.png'] = visor()
    out['environment/tether_earth.png'] = earth()
    return out


FULL = [0, 0, 16, 16]


def model(elements, textures, particle, render='cutout'):
    return {'ambientocclusion': True, 'render_type': 'minecraft:' + render, 'textures': {**{k: P + v for k, v in textures.items()}, 'particle': P + particle}, 'elements': elements}


def el(lo, hi, faces, whole=()):
    return element(lo, hi, faces, uv={f: FULL for f in whole} or None)


def piece_name(base, piece):
    return base if piece == 'whole' else f'{base}_{piece}'


def fitting_models():
    m = {}
    cube = lambda faces: el([0, 0, 0], [16, 16, 16], faces)
    # The station's solid kinds: each is hull plate outside, and the face turned toward the room is the room's. 0.4.787: each in
    # every piece of a plate two by two (TetherBlock.Piece); the inside wall shows the same piece of its panel, mirrored, since it
    # is seen from the other side. The bulkhead is plain plate; its foot has the stripes.
    for piece in ['whole'] + PIECES:
        p = piece_name('plate', piece)
        w = piece_name('wall', MIRROR.get(piece, piece))
        m[piece_name('plate', piece)] = model([cube({'all': 'p'})], {'p': p}, p, 'solid')
        m[piece_name('panel', piece)] = model([cube({'all': 'p', 'north': 'w'})], {'p': p, 'w': w}, w, 'solid')
        # 0.4.813: the deck and the ceiling laid two by two as the hull is (the ceiling seen from below, so its pieces upside down).
        d, c = piece_name('deck', piece), piece_name('ceiling', VFLIP.get(piece, piece))
        m[piece_name('deck', piece)] = model([cube({'all': 'p', 'up': 'd'})], {'p': p, 'd': d}, d, 'solid')
        m[piece_name('deck_bar', piece)] = model([cube({'all': 'p', 'up': 'd'})], {'p': p, 'd': piece_name('deck_bar', 'upper_left' if piece == 'whole' else piece)}, d, 'solid')
        m[piece_name('ceiling', piece)] = model([cube({'all': 'p', 'down': 'c'})], {'p': p, 'c': c}, c, 'solid')
        m[piece_name('rack', piece)] = model([cube({'all': 'p', 'north': 'r'})], {'p': p, 'r': 'rack'}, 'rack', 'solid')
        # 0.4.813: the hull's plates in their variants, the node's blanket, and the module's fittings set in its walls.
        for variant in ('plate_scuffed', 'plate_pitted', 'plate_no_step', 'node'):
            v = piece_name(variant, 'upper_left' if piece == 'whole' else piece)
            m[piece_name(variant, piece)] = model([cube({'all': 'v'})], {'v': v}, v, 'solid')
        for kind, face in (('rack_patch', 'rack_patch'), ('rack_screen', 'rack_screen'), ('locker', 'locker'), ('galley', 'galley'),
                           ('collar_side', 'collar_side'), ('collar_top', 'collar_top')):
            m[piece_name(kind, piece)] = model([cube({'all': 'p', 'north': 'f'})], {'p': p, 'f': face}, face, 'solid')
        r, sw = piece_name('radiator', 'upper_left' if piece == 'whole' else piece), piece_name('solar', 'upper_left' if piece == 'whole' else piece)
        m[piece_name('radiator', piece)] = model([el([0, 0, 7], [16, 16, 9], {'all': 's', 'north': 'r', 'south': 'r'}, ('north', 'south'))],
                                                 {'s': 'steel', 'r': r}, r)
        m[piece_name('solar', piece)] = model([el([0, 7, 0], [16, 9, 16], {'all': 's', 'up': 'c', 'down': 'b'}, ('up', 'down'))],
                                              {'s': 'steel', 'c': sw, 'b': 'solar_back'}, sw)
        m[piece_name('bulkhead', piece)] = model([cube({'all': 'p'})], {'p': p}, p, 'solid')
        f = piece_name('bulkhead', piece)
        m[piece_name('bulkhead_foot', piece)] = model([cube({'all': 'p', 'north': 'b'})], {'p': p, 'b': f}, f, 'solid')
    m['hatch'] = model([cube({'all': 's', 'north': 'h', 'south': 'h'})], {'s': 'steel', 'h': 'hatch'}, 'hatch', 'solid')
    m['hatch_top'] = model([cube({'all': 's', 'north': 'h', 'south': 'h'})], {'s': 'steel', 'h': 'hatch_top'}, 'hatch_top', 'solid')
    # The fittings: seen through, or small.
    m['viewport'] = model([el([0, 0, 0], [16, 16, 16], {'all': 'f'}), el([0, 0, 7.5], [16, 16, 8.5], {'north': 'g', 'south': 'g'})],
                          {'f': 'viewport_frame', 'g': 'viewport_glass'}, 'viewport_frame', 'translucent')
    # The card's edges show its frame's column of the picture.
    m['checklist'] = model([element([2, 2, 15], [14, 15, 16], {'all': 'c'})], {'c': 'checklist'}, 'checklist')
    m['handhold'] = model([el([1, 7, 13], [15, 9, 15], {'all': 'y'}), el([1, 7, 15], [3, 9, 16], {'all': 'y'}), el([13, 7, 15], [15, 9, 16], {'all': 'y'})],
                          {'y': 'handhold'}, 'handhold')
    for half in ('', '_lower', '_upper'):
        m['hatch_open' + half] = model([el([0, 0, 0], [16, 16, 16], {'north': 'o', 'south': 'o'}, ('north', 'south'))], {'o': 'hatch_open' + half}, 'hatch_open')
    bar = el([0, 9, 7], [16, 11, 9], {'all': 'r'})
    post = el([7, 0, 7], [9, 9, 9], {'all': 's'})
    m['rail'] = model([bar, post], {'r': 'rail', 's': 'stanchion'}, 'rail')
    m['clip'] = model([bar, post, el([5, 6, 6], [10, 12, 10], {'all': 'c'}), el([7.5, 9.5, 0], [8.5, 10.5, 6], {'all': 'l'})],
                      {'r': 'rail', 's': 'stanchion', 'c': 'clip', 'l': 'line'}, 'clip')
    m['lamp'] = model([el([3, 15, 3], [13, 16, 13], {'all': 's', 'down': 'l'})], {'s': 'steel', 'l': 'lamp'}, 'lamp')
    # 0.4.813: the hull's middle row, worn by boots, and its edge with a lip.
    m['plate_tread'] = model([cube({'all': 'p', 'up': 't'})], {'p': 'plate', 't': 'plate_tread'}, 'plate_tread', 'solid')
    m['plate_edge'] = model([cube({'all': 'p', 'up': 'e'})], {'p': 'plate', 'e': 'plate_edge'}, 'plate_edge', 'solid')
    # The module's kit: what someone living here has strapped to its walls.
    m['sleep_bag'] = model([el([2, 0, 12], [14, 16, 16], {'all': 'b'})], {'b': 'sleep_bag'}, 'sleep_bag')
    m['sleep_bag_top'] = model([el([2, 0, 12], [14, 14, 16], {'all': 'b'})], {'b': 'sleep_bag_top'}, 'sleep_bag_top')
    m['stowage'] = model([el([2, 2, 11], [14, 14, 16], {'all': 'b'})], {'b': 'stowage'}, 'stowage')
    m['stow_net'] = model([el([1, 2, 15], [15, 14, 16], {'north': 'k'}), el([0, 0, 13.5], [16, 16, 13.5], {'north': 'n', 'south': 'n'}, ('north', 'south'))],
                          {'k': 'stow_kit', 'n': 'stow_net'}, 'stow_net')
    m['screen'] = model([el([1, 1, 14], [15, 15, 16], {'all': 's', 'north': 'd'}, ('north',))], {'s': 'steel', 'd': 'screen'}, 'screen')
    m['laptop'] = model([el([7, 4, 12], [9, 6, 16], {'all': 's'}), el([3, 6, 6], [13, 7, 14], {'all': 's', 'up': 'k'}),
                         el([3, 7, 12], [13, 15, 13], {'all': 's', 'north': 'd'})],
                         {'s': 'steel', 'k': 'laptop_keys', 'd': 'laptop_screen'}, 'laptop_screen')
    m['cable'] = model([el([0, 13, 13], [16, 15, 16], {'all': 'c'}), el([0, 15, 10], [16, 16, 13], {'all': 'c'})], {'c': 'cable'}, 'cable')
    m['suit_hook'] = model([el([1, 1, 15], [15, 15, 16], {'all': 's', 'north': 'h'}, ('north',)), el([11, 9, 12], [12, 11, 15], {'all': 's'})],
                           {'s': 'steel', 'h': 'suit_hook'}, 'suit_hook')
    m['gauge'] = model([el([3, 3, 14], [13, 13, 16], {'all': 's', 'north': 'g'})], {'s': 'steel', 'g': 'gauge'}, 'gauge')
    m['photo'] = model([el([5, 5, 15.5], [11, 11, 16], {'all': 'p'})], {'p': 'photo'}, 'photo')
    # Outside: the antenna, its top, the truss under the hull and the lights on its corners.
    m['antenna'] = model([el([6, 0, 6], [10, 16, 10], {'all': 'a'})], {'a': 'antenna'}, 'antenna')
    m['antenna_top'] = model([el([7, 0, 7], [9, 9, 9], {'all': 'a'}), el([2, 9, 2], [14, 10, 14], {'all': 's', 'up': 'd', 'down': 'd'}),
                              el([7.5, 10, 7.5], [8.5, 14, 8.5], {'all': 's'})], {'a': 'antenna', 's': 'steel', 'd': 'antenna_top'}, 'antenna_top')
    m['truss'] = model([el([0, 0, 0], [16, 16, 16], {'all': 't'}, ('north', 'south', 'east', 'west', 'up', 'down'))], {'t': 'truss'}, 'truss')
    m['nav_light'] = model([el([5, 0, 5], [11, 3, 11], {'all': 's', 'up': 'l'})], {'s': 'steel', 'l': 'nav_light'}, 'nav_light')
    return m


VFLIP = {'lower_left': 'upper_left', 'upper_left': 'lower_left', 'lower_right': 'upper_right', 'upper_right': 'lower_right'}
# In TetherBlock.Kind's order. 0.4.813 adds the hull's variants, the module's kit, the outside's parts and Starward's own (whose models
# tools/draw_starward_art.py draws, under block/starward/).
SOLID = ['plate', 'panel', 'deck', 'ceiling', 'rack', 'bulkhead', 'hatch', 'hatch_top', 'bulkhead_foot',
         'plate_scuffed', 'plate_pitted', 'plate_no_step', 'plate_tread', 'plate_edge', 'deck_bar', 'rack_patch', 'rack_screen',
         'locker', 'galley', 'collar_side', 'collar_top', 'node', 'suit_locker', 'dock_wall', 'dock_map', 'dock_floor', 'dock_start',
         'dock_ceiling']
PIECED = ['plate', 'panel', 'deck', 'ceiling', 'rack', 'bulkhead', 'bulkhead_foot', 'plate_scuffed', 'plate_pitted', 'plate_no_step',
          'deck_bar', 'rack_patch', 'rack_screen', 'locker', 'galley', 'collar_side', 'collar_top', 'node', 'radiator', 'solar',
          'dock_wall', 'dock_map', 'dock_floor', 'dock_start', 'dock_ceiling']
FITTING = ['viewport', 'checklist', 'handhold', 'hatch_open', 'rail', 'clip', 'lamp',
           'sleep_bag', 'sleep_bag_top', 'stowage', 'stow_net', 'screen', 'laptop', 'cable', 'suit_hook', 'gauge', 'photo',
           'antenna', 'antenna_top', 'radiator', 'solar', 'truss', 'nav_light', 'course_card', 'start_light', 'dock_mast', 'dock_sign']
STARWARD_KINDS = ['suit_locker', 'dock_wall', 'dock_map', 'dock_floor', 'dock_start', 'dock_ceiling', 'course_card', 'start_light', 'dock_mast',
                  'dock_sign']
KINDS = SOLID + FITTING
FACING_Y = {'north': 0, 'east': 90, 'south': 180, 'west': 270}


def files():
    out = {f'models/block/tether/{k}.json': v for k, v in fitting_models().items()}
    for block in ('tether_station', 'tether_fitting'):
        variants = {}
        for kind in KINDS:
            for facing, y in FACING_Y.items():
                for piece in ['whole'] + PIECES:
                    folder = 'block/starward/' if kind in STARWARD_KINDS else 'block/tether/'
                    v = {'model': NS + folder + (piece_name(kind, piece) if kind in PIECED else kind)}
                    if kind == 'hatch_open' and piece != 'whole':
                        v['model'] += '_' + piece.split('_')[0]
                    if y:
                        v['y'] = y
                    variants[f'facing={facing},kind={kind},piece={piece}'] = v
        out[f'blockstates/{block}.json'] = {'variants': variants}
    # 0.4.813: the hull's frame numbers, each a simple block of its own (TetherRegistry.MATERIAL_NAMES), the number on its top, read
    # walking north; and the far hatch and the way in, doors of the station's own (TetherRegistry.FAR_HATCH, ENTRY_HATCH).
    for n in FRAMES:
        out[f'models/block/tether/frame_{n}.json'] = {'parent': 'minecraft:block/cube', 'textures': {'up': P + f'frame_{n}', 'down': P + 'plate',
            'north': P + 'plate', 'south': P + 'plate', 'east': P + 'plate', 'west': P + 'plate', 'particle': P + f'frame_{n}'}}
        out[f'blockstates/tether_frame_{n}.json'] = {'variants': {'': {'model': NS + f'block/tether/frame_{n}'}}}
    for name in ('far_hatch', 'entry_hatch'):
        door_variants = {}
        for half, vanilla in (('lower', 'bottom'), ('upper', 'top')):
            for hinge in ('left', 'right'):
                for opened in ('', '_open'):
                    out[f'models/block/tether/{name}_{half}_{hinge}{opened}.json'] = {'parent': f'minecraft:block/door_{vanilla}_{hinge}{opened}', 'render_type': 'minecraft:cutout',
                                                                                      'textures': {'top': P + f'{name}_upper', 'bottom': P + f'{name}_lower'}}
        for facing, y in (('east', 0), ('south', 90), ('west', 180), ('north', 270)):
            for half in ('lower', 'upper'):
                for hinge in ('left', 'right'):
                    for opened in (False, True):
                        turn = y + (90 if hinge == 'left' else -90) if opened else y
                        for powered in ('false', 'true'):
                            door_variants[f'facing={facing},half={half},hinge={hinge},open={str(opened).lower()},powered={powered}'] = {
                                'model': NS + f'block/tether/{name}_{half}_{hinge}{"_open" if opened else ""}', 'y': turn % 360}
        out[f'blockstates/tether_{name}.json'] = {'variants': door_variants}
    # The clip in the hand: wound, and spent once it has caught a fall (client.TetherClient gives the model its 'spent').
    out['models/item/tether_clip.json'] = {'parent': 'minecraft:item/generated', 'textures': {'layer0': NS + 'item/tether_clip'},
                                           'overrides': [{'predicate': {NS + 'spent': 1}, 'model': NS + 'item/tether_clip_spent'}]}
    out['models/item/tether_clip_spent.json'] = {'parent': 'minecraft:item/generated', 'textures': {'layer0': NS + 'item/tether_clip_spent'}}
    return out


NAMES = {'block.the_oldest_house.tether_station': 'Station Hull', 'block.the_oldest_house.tether_fitting': 'Station Fittings',
         'item.the_oldest_house.tether_clip': 'Tether Clip'}


def main():
    check = argparse.ArgumentParser(); check.add_argument('--check', action='store_true'); check = check.parse_args().check
    images, data = textures(), files()
    models = fitting_models()
    for kind in KINDS:
        assert kind in models or kind in STARWARD_KINDS, kind
    for key, obj in models.items():
        for tex in obj.get('textures', {}).values():
            assert f'block/tether/{tex.split("tether/")[1]}.png' in images, (key, tex)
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
    if check:
        for key, name in NAMES.items():
            assert lang.get(key) == name, key
    else:
        lang.update(NAMES); lang_path.write_text(flicker.dumps(lang, indent=2, ensure_ascii=False) + '\n')
    print(('Verified' if check else 'Drew') + f' the station: {len(images)} textures, {len(data)} models and states.')
    import draw_starward_art                               # 0.4.813: Starward's own, whose dock kinds the station's states name
    draw_starward_art.run(check)


if __name__ == '__main__':
    main()

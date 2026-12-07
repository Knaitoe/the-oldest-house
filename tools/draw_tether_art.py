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


def deck():
    im = noisy(DECK, 9103)
    for y in range(1, 16, 4):                              # a gripping deck, raised bars in rows
        for x in range(1 + (y // 4) % 2 * 2, 16, 4):
            line(im, x, y, x + 1, y, '#7a7e82')
    frame(im, 0, 0, 16, 16, '#3e4246')
    return im


def ceiling():
    im = noisy(WALL, 9104)
    frame(im, 0, 0, 16, 16, '#aaa596')
    for x in range(2, 16, 4):                              # vents
        line(im, x, 6, x, 9, '#8a867a')
    return im


def rack():
    im = noisy(DARK, 9105)
    frame(im, 0, 0, 16, 16, '#45484c')
    for y in (3, 8, 13):                                   # three units, each with its switches and lamps
        line(im, 1, y - 2, 14, y - 2, '#3a3d42')
        for x in (3, 5, 7):
            dot(im, x, y, '#a8acb0')
        dot(im, 11, y, '#5ae070' if y != 8 else '#e0a030')
        dot(im, 13, y, '#3a3d42')
    return im


def handhold():
    im = noisy(YELLOW, 9106)
    line(im, 0, 7, 15, 7, '#f0cc4a')                       # light along the bar
    line(im, 0, 9, 15, 9, '#a8861c')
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
    im = clear()
    fill(im, 1, 0, 15, 16, '#f2f0e8')                      # a laminated card
    fill(im, 1, 0, 15, 2, ORANGE)                          # its band
    for y in range(4, 14, 2):
        line(im, 3, y, 3 + (7 if y % 4 else 10), y, '#3a3a40')   # its lines
    line(im, 3, 13, 11, 13, '#c02020')                     # the last one underlined in grease pencil
    frame(im, 1, 0, 15, 16, '#d0d0c8')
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


def hatch_open():
    im = clear()
    frame(im, 0, 0, 16, 16, '#4a4e52')                     # the frame alone; the hatch has swung back into the wall
    frame(im, 1, 1, 15, 15, '#7e8286')
    return im


def rail():
    im = noisy(YELLOW, 9110)
    line(im, 0, 7, 15, 7, '#f0cc4a')
    return im


def stanchion():
    return noisy(STEEL, 9111)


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


def line_tex():
    im = noisy(['#f0f0ec', '#e8e8e4', '#f4f4f0'], 9114)    # the tether's white line
    for y in range(0, 16, 3):
        dot(im, 7, y, '#c8c8c0')
    return im


def lamp():
    im = clear()
    fill(im, 0, 0, 16, 16, '#f4f8ff')                      # a lit panel
    frame(im, 0, 0, 16, 16, '#9ea2a6')
    for x in range(3, 16, 4):
        line(im, x, 1, x, 14, '#e2e8f2')
    return im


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


def textures():
    t = {'plate': plate(), 'wall': wall(), 'deck': deck(), 'ceiling': ceiling(), 'rack': rack(), 'handhold': handhold(),
         'viewport_frame': viewport_frame(), 'viewport_glass': viewport_glass(), 'checklist': checklist(),
         'hatch': hatch(0), 'hatch_top': hatch(1), 'hatch_open': hatch_open(), 'rail': rail(), 'stanchion': stanchion(),
         'bulkhead': bulkhead(), 'clip': clip(), 'line': line_tex(), 'lamp': lamp(), 'steel': noisy(STEEL, 9115)}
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
        m[piece_name('deck', piece)] = model([cube({'all': 'p', 'up': 'd'})], {'p': p, 'd': 'deck'}, 'deck', 'solid')
        m[piece_name('ceiling', piece)] = model([cube({'all': 'p', 'down': 'c'})], {'p': p, 'c': 'ceiling'}, 'ceiling', 'solid')
        m[piece_name('rack', piece)] = model([cube({'all': 'p', 'north': 'r'})], {'p': p, 'r': 'rack'}, 'rack', 'solid')
        m[piece_name('bulkhead', piece)] = model([cube({'all': 'p'})], {'p': p}, p, 'solid')
        f = piece_name('bulkhead', piece)
        m[piece_name('bulkhead_foot', piece)] = model([cube({'all': 'p', 'north': 'b'})], {'p': p, 'b': f}, f, 'solid')
    m['hatch'] = model([cube({'all': 's', 'north': 'h', 'south': 'h'})], {'s': 'steel', 'h': 'hatch'}, 'hatch', 'solid')
    m['hatch_top'] = model([cube({'all': 's', 'north': 'h', 'south': 'h'})], {'s': 'steel', 'h': 'hatch_top'}, 'hatch_top', 'solid')
    # The fittings: seen through, or small.
    m['viewport'] = model([el([0, 0, 0], [16, 16, 16], {'all': 'f'}), el([0, 0, 7.5], [16, 16, 8.5], {'north': 'g', 'south': 'g'})],
                          {'f': 'viewport_frame', 'g': 'viewport_glass'}, 'viewport_frame', 'translucent')
    # The card's edges show its frame's column of the picture.
    m['checklist'] = model([element([2, 2, 15], [14, 15, 16], {'all': 'c'}, uv={'north': FULL, 'east': [1, 1, 2, 14], 'west': [1, 1, 2, 14]})], {'c': 'checklist'}, 'checklist')
    m['handhold'] = model([el([1, 7, 13], [15, 9, 15], {'all': 'y'}), el([1, 7, 15], [3, 9, 16], {'all': 'y'}), el([13, 7, 15], [15, 9, 16], {'all': 'y'})],
                          {'y': 'handhold'}, 'handhold')
    m['hatch_open'] = model([el([0, 0, 0], [16, 16, 16], {'north': 'o', 'south': 'o'}, ('north', 'south'))], {'o': 'hatch_open'}, 'hatch_open')
    bar = el([0, 9, 7], [16, 11, 9], {'all': 'r'})
    post = el([7, 0, 7], [9, 9, 9], {'all': 's'})
    m['rail'] = model([bar, post], {'r': 'rail', 's': 'stanchion'}, 'rail')
    m['clip'] = model([bar, post, el([5, 6, 6], [10, 12, 10], {'all': 'c'}), el([7.5, 9.5, 0], [8.5, 10.5, 6], {'all': 'l'})],
                      {'r': 'rail', 's': 'stanchion', 'c': 'clip', 'l': 'line'}, 'clip')
    m['lamp'] = model([el([3, 15, 3], [13, 16, 13], {'all': 's', 'down': 'l'}, ('down',))], {'s': 'steel', 'l': 'lamp'}, 'lamp')
    return m


SOLID = ['plate', 'panel', 'deck', 'ceiling', 'rack', 'bulkhead', 'hatch', 'hatch_top', 'bulkhead_foot']
PIECED = ['plate', 'panel', 'deck', 'ceiling', 'rack', 'bulkhead', 'bulkhead_foot']
FITTING = ['viewport', 'checklist', 'handhold', 'hatch_open', 'rail', 'clip', 'lamp']
KINDS = SOLID + FITTING
FACING_Y = {'north': 0, 'east': 90, 'south': 180, 'west': 270}


def files():
    out = {f'models/block/tether/{k}.json': v for k, v in fitting_models().items()}
    for block in ('tether_station', 'tether_fitting'):
        variants = {}
        for kind in KINDS:
            for facing, y in FACING_Y.items():
                for piece in ['whole'] + PIECES:
                    v = {'model': NS + 'block/tether/' + (piece_name(kind, piece) if kind in PIECED else kind)}
                    if y:
                        v['y'] = y
                    variants[f'facing={facing},kind={kind},piece={piece}'] = v
        out[f'blockstates/{block}.json'] = {'variants': variants}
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
        assert kind in models, kind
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


if __name__ == '__main__':
    main()

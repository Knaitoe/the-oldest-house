"""Work print (0.4.203): the closed rental shop, the rooms behind it, the things a reader carries, the film, and its monster.

Draws, in native Minecraft pixels from fixed seeds: seven materials (the shop's worn carpet tiles, its painted wall panels,
the suspended ceiling, the back room's concrete, the edit bay's pegboard, the booth's acoustic foam and the set's plywood);
every fitting of the work_print_fitting block, its models facing north and turned by its facing; the seven carried things as
items; the costume's sheet (64 by 64, the player net, the arms two pixels longer); and the film itself, Hallstand, as an atlas
of 128 by 96 shots, the figure at three distances, the writing hand and the handprints. The CRT's snow is an animation with
one frame, once in a long cycle, that is not snow. Writes the models and block states with them. --check verifies everything
already written.

Drawn here are the tape shelves, the till, the posters, the papers on the walls, the items and the film. Since 0.4.830 the
suit, its form and the camera, which stand as tall as a person, are in work_print_figures.py, and the rest of the furniture
and most of the materials in work_print_room.py.
"""
from pathlib import Path
import argparse
import json
import flicker
import math
import random
import work_print_figures as figures
import work_print_cases as cases
import work_print_room as room
from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
A = ROOT / 'src/main/resources/assets/the_oldest_house'
NS = 'the_oldest_house:'
P = NS + 'block/work_print/'
VHS, BULB = '#161616', '#f0c070'


def rgb(c):
    c = c.lstrip('#')
    return tuple(int(c[i:i + 2], 16) for i in (0, 2, 4))


def shade(c, k, a=255):
    r, g, b = rgb(c) if isinstance(c, str) else c[:3]
    return (max(0, min(255, r + k)), max(0, min(255, g + k)), max(0, min(255, b + k)), a)


def new(size=(16, 16), base=None, seed=0, spread=5):
    im = Image.new('RGBA', size, (0, 0, 0, 0))
    if base:
        rnd = random.Random(seed); px = im.load()
        for y in range(size[1]):
            for x in range(size[0]):
                px[x, y] = shade(base, rnd.randint(-spread, spread))
    return im


def fill(im, x0, y0, x1, y1, colour, seed=0, spread=0, a=255):
    rnd = random.Random(seed); px = im.load()
    for y in range(max(0, y0), min(im.size[1], y1)):
        for x in range(max(0, x0), min(im.size[0], x1)):
            px[x, y] = shade(colour, rnd.randint(-spread, spread) if spread else 0, a)


def line(im, x0, y0, x1, y1, colour, a=255):
    px = im.load(); n = max(abs(x1 - x0), abs(y1 - y0), 1)
    for i in range(n + 1):
        x, y = round(x0 + (x1 - x0) * i / n), round(y0 + (y1 - y0) * i / n)
        if 0 <= x < im.size[0] and 0 <= y < im.size[1]:
            px[x, y] = shade(colour, 0, a)


def frame_rect(im, x0, y0, x1, y1, colour):
    line(im, x0, y0, x1 - 1, y0, colour); line(im, x0, y1 - 1, x1 - 1, y1 - 1, colour)
    line(im, x0, y0, x0, y1 - 1, colour); line(im, x1 - 1, y0, x1 - 1, y1 - 1, colour)


def foam():
    """Charcoal acoustic foam in wedges, alternating direction every eight pixels."""
    im = new(base='#2f3033', seed=61, spread=2); px = im.load()
    for y in range(16):
        for x in range(16):
            horizontal = (x // 8 + y // 8) % 2 == 0
            k = (8 - (y % 4) * 5) if horizontal else (8 - (x % 4) * 5)
            px[x, y] = shade(px[x, y], k)
    return im


def materials():
    return {'carpet': room.carpet(), 'wall': room.wall(), 'ceiling': room.ceiling(), 'concrete': room.concrete(), 'pegboard': room.pegboard(), 'foam': foam(), 'plywood': room.plywood()}


# ---------------------------------------------------------------------------------------------------- fittings
def till(part):
    """0.4.220 (owner: "improve texture and properly face the cash register"): the shop's register, its keys toward the clerk
    behind the counter and its little display turned to the customer. part: 0 keys, 1 body, 2 display, 3 drawer, 4 open drawer."""
    if part == 0:
        im = new(base='#cfc6b2', seed=101, spread=2)
        fill(im, 1, 1, 15, 4, '#2a2a2a'); fill(im, 2, 2, 10, 3, '#3a2a10')
        for x in range(3, 9):
            im.load()[x, 2] = shade('#e8a040', 0) if x % 2 else shade('#3a2a10', 0)
        keys = ('#8a8478', '#8a8478', '#8a8478', '#c84a3a', '#4a7aa8')
        for row, y in enumerate(range(6, 15, 2)):
            for col, x in enumerate(range(2, 14, 3)):
                fill(im, x, y, x + 2, y + 1, keys[4] if col == 3 and row < 2 else keys[3] if col == 3 else keys[0])
        fill(im, 13, 6, 15, 15, '#e8e2d2')
        return im
    if part == 1:
        im = new(base='#bfb6a2', seed=102, spread=2)
        for x in range(16):
            im.load()[x, 15] = shade('#8a8270', 0)
        return im
    if part == 2:
        im = new(base='#2a2a2a', seed=103, spread=1)
        fill(im, 2, 4, 14, 12, '#0c1a10')
        digits = ['111', '101', '101', '101', '111']
        for x0 in (3, 7, 11):
            for j, row in enumerate(digits):
                for i, c in enumerate(row):
                    if c == '1' and x0 + i < 14:
                        im.load()[x0 + i, 5 + j] = shade('#40e070', 0)
        return im
    if part == 3:
        im = new(base='#b8af9a', seed=104, spread=2)
        fill(im, 1, 1, 15, 15, '#c4bba6'); fill(im, 6, 6, 10, 8, '#6a6458')
        return im
    im = new(base='#2a2a2a', seed=105, spread=2)
    for i, x0 in enumerate(range(1, 15, 3)):
        fill(im, x0, 1, x0 + 2, 8, ('#7a9a6a', '#8aa878', '#7a9a6a', '#a8b890', '#7a9a6a')[i % 5])
    for i, x0 in enumerate(range(1, 15, 3)):
        fill(im, x0, 10, x0 + 2, 14, '#a8a8a0' if i % 2 else '#c8a050')
    return im


def till_on(stage):
    """0.4.220: the till on the counter keys toward the clerk (the model's south), its drawer under them; the display stands at the back,
    turned to the customer. Stage 2 is the till with its drawer open."""
    es = [element([2.5, 16, 3], [13.5, 18.5, 13], {'all': 'b', 'south': 'd'}, None, {'south': [0, 0, 16, 16]}),
          element([2.5, 18.5, 5], [13.5, 20, 13], {'all': 'b', 'up': 'k'}, None, {'up': [0, 0, 16, 16]}),
          element([4, 20, 4], [12, 23.5, 6], {'all': 'b', 'north': 'v'}, None, {'north': [0, 2, 16, 14]})]
    if stage == 2:
        es += [element([3, 16.2, 13], [13, 18.2, 17], {'all': 'b', 'up': 'o', 'south': 'd'}, None, {'up': [0, 0, 16, 16], 'south': [0, 0, 16, 16]})]
    return es


def slot():
    im = new(base='#a88a3a', seed=141, spread=4)
    fill(im, 2, 6, 14, 10, '#1a1610'); line(im, 2, 5, 13, 5, '#d8b860')
    return im


def poster(stage):
    """Four posters for films that do not exist: a face in shadow, a car's headlights, a house with one lit window, a hand."""
    rnd = random.Random(181 + stage)
    base = ('#2a1a1a', '#10182a', '#1a2a1a', '#2a2210')[stage]
    im = new(base=base, seed=181 + stage, spread=3); px = im.load()
    frame_rect(im, 0, 0, 16, 16, '#e8e0d0')
    if stage == 0:
        for y in range(3, 11):
            for x in range(4, 12):
                if (x - 8) ** 2 / 12 + (y - 7) ** 2 / 18 < 1:
                    px[x, y] = shade('#c8a088' if x < 8 else '#3a2a24', rnd.randint(-6, 6))
    elif stage == 1:
        fill(im, 3, 7, 13, 10, '#2a2a3a'); px[4, 8] = shade('#fff4c0', 0); px[11, 8] = shade('#fff4c0', 0)
        for x in range(1, 15):
            px[x, 10] = shade('#3a3a3a', 0)
    elif stage == 2:
        fill(im, 4, 5, 12, 11, '#0c0c0c'); line(im, 3, 5, 8, 2, '#0c0c0c'); line(im, 8, 2, 12, 5, '#0c0c0c'); px[9, 7] = shade(BULB, 0)
    else:
        for y in range(4, 11):
            for x in range(5, 11):
                if y > 7 or (x - 5) % 2 == 0:
                    px[x, y] = shade('#c8b098', rnd.randint(-8, 8))
    fill(im, 2, 12, 14, 14, '#c8c0b0'); line(im, 3, 12, 10, 12, '#8a2a2a')
    return im


def snow_frames():
    """The empty channel, twelve frames; the last, shown once in a long cycle, is a well in a clearing."""
    frames = []
    for f in range(12):
        im = room.glass(False); px = im.load(); rnd = random.Random(221 + f)
        for y in range(5, 13):
            for x in range(3, 13):
                v = rnd.randint(40, 220)
                px[x, y] = (v, v, v, 255)
        if f == 11:
            for y in range(5, 13):
                for x in range(3, 13):
                    v = 120 if y < 8 else 70
                    if 9 <= y <= 11 and 6 <= x <= 9:
                        v = 150
                    if y == 9 and 7 <= x <= 8:
                        v = 18
                    px[x, y] = (v, v, v, 255)
        frames.append(im)
    strip = Image.new('RGBA', (16, 16 * len(frames)))
    for i, im in enumerate(frames):
        strip.paste(im, (0, 16 * i))
    return strip


SNOW_META = {'animation': {'frametime': 1, 'interpolate': False, 'frames': list(range(11)) * 9 + [11]}}


def photos(stage):
    """Continuity photographs pinned in rows: the same stretch of hall, a darker rectangle at its far end in each."""
    im = new(); rnd = random.Random(311 + stage); px = im.load()
    for row in range(2):
        for col in range(3):
            x0, y0 = 1 + col * 5, 2 + row * 7
            fill(im, x0, y0, x0 + 4, y0 + 5, '#d8d0c0', rnd.randint(0, 99), 3)
            depth = 1 + (stage * 6 + row * 3 + col) % 3
            fill(im, x0 + 1, y0 + 1, x0 + 3, y0 + 4, '#6a6258')
            px[x0 + 1 + (depth > 1), y0 + 1 + min(2, depth)] = shade('#2a2622', 0)
            px[x0 + 2, y0] = shade('#c83030', 0)
    return im


def paper(seed, lines, header='#2a2a2a'):
    im = new(base='#ece8dc', seed=seed, spread=2); px = im.load()
    fill(im, 2, 1, 10, 3, header)
    for y in range(4, 15, lines):
        line(im, 2, y, 13 - (y * 7) % 5, y, '#6a6a70')
    return im


def mark():
    """Chalk on the boards: a cross, a number beside it."""
    im = new(); px = im.load()
    for i in range(3, 13):
        px[i, i] = (232, 230, 220, 230); px[15 - i, i] = (232, 230, 220, 230)
    for x, y in ((12, 1), (13, 1), (12, 2), (13, 3), (12, 3), (14, 1), (14, 3)):
        px[x, y] = (232, 230, 220, 200)
    return im


# ---------------------------------------------------------------------------------------------------- items
def cassette(label=None, stain=False, wrap=False, seed=401):
    im = new(); fill(im, 1, 4, 15, 13, VHS, seed, 2); px = im.load()
    fill(im, 4, 7, 6, 9, '#4a4a4a'); fill(im, 10, 7, 12, 9, '#4a4a4a'); fill(im, 7, 7, 9, 9, '#2a2a2a')
    if label:
        fill(im, 3, 4, 13, 6, label)
        if label == '#efe8d8':
            pass
        else:
            line(im, 4, 5, 11, 5, '#3a3a6a')
    if stain:
        for a in range(0, 360, 12):
            x, y = 8 + round(4.5 * math.cos(math.radians(a))), 8 + round(3.2 * math.sin(math.radians(a)))
            px[x, y] = shade('#6a6458', 0)
    if wrap:
        for y in range(4, 13):
            px[2 + (y % 3), y] = (220, 230, 240, 160)
    frame_rect(im, 1, 4, 15, 13, '#2c2c2c')
    return im


def item_scene():
    """The last scene: a short roll of exposed film in a tin, marked 88."""
    im = new(); px = im.load()
    for y in range(16):
        for x in range(16):
            d = (x - 8) ** 2 + (y - 8) ** 2
            if d < 42:
                px[x, y] = shade('#9aa0a6', -8 if d > 30 else 0)
            if d < 14:
                px[x, y] = shade('#2a2420', 0)
            if d < 3:
                px[x, y] = shade('#c8c8c0', 0)
    for x, y in ((11, 3), (12, 3), (11, 4), (12, 5), (11, 5), (13, 3), (13, 4), (13, 5)):
        px[x, y] = shade('#f0f0e8', 0)
    return im


# ---------------------------------------------------------------------------------------------------- the film
W, H = 128, 96
GLYPHS = {
    'H': ['10001', '10001', '10001', '11111', '10001', '10001', '10001'],
    'A': ['01110', '10001', '10001', '11111', '10001', '10001', '10001'],
    'L': ['10000', '10000', '10000', '10000', '10000', '10000', '11111'],
    'S': ['01111', '10000', '10000', '01110', '00001', '00001', '11110'],
    'T': ['11111', '00100', '00100', '00100', '00100', '00100', '00100'],
    'N': ['10001', '11001', '10101', '10101', '10011', '10001', '10001'],
    'D': ['11110', '10001', '10001', '10001', '10001', '10001', '11110'],
    'E': ['11111', '10000', '10000', '11110', '10000', '10000', '11111'],
}


def text(im, ox, oy, word, colour, scale=2, spacing=2):
    px = im.load(); x = ox
    for ch in word:
        if ch == ' ':
            x += 3 * scale; continue
        for r, row in enumerate(GLYPHS[ch]):
            for c, bit in enumerate(row):
                if bit == '1':
                    for dy in range(scale):
                        for dx in range(scale):
                            px[x + c * scale + dx, oy + r * scale + dy] = colour
        x += 5 * scale + spacing
    return x


def text_width(word, scale=2, spacing=2):
    return sum(3 * scale if ch == ' ' else 5 * scale + spacing for ch in word) - spacing


def hallway(far, bulb_at=.88, wall='#8a7a62', floor='#5a4632', ceiling_c='#9a9284', dark=1.0, seed=0):
    """One-point perspective down a hall: papered walls, boards, a bulb near the far end. far: the far wall's half size."""
    im = Image.new('RGBA', (W, H)); px = im.load(); rnd = random.Random(500 + seed)
    vx, vy = 64, 42
    fl, fr, ft, fb = vx - far[0], vx + far[0], vy - far[1], vy + far[1] + far[1] // 2
    s = (fr - fl) / W
    for y in range(H):
        for x in range(W):
            limits = {'left': x / fl if fl else 9, 'right': (W - 1 - x) / (W - 1 - fr), 'top': y / ft, 'bottom': (H - 1 - y) / (H - 1 - fb)}
            surface = min(limits, key=limits.get); t = limits[surface]
            if t >= 1:
                surface, t = 'far', 1
            depth = 1 / (1 - t * (1 - s))
            light = max(.18, 1 - (abs(t - bulb_at) * 1.6)) ** 1.2 * dark
            if surface in ('left', 'right'):
                stripe = int(depth * 3) % 2 == 0
                top, bottom = ft * t, H - 1 - (H - 1 - fb) * t
                v = (y - top) / max(1, bottom - top)
                c = shade(wall, (-10 if stripe else 4) + (-16 if v > .78 else 0))
            elif surface == 'bottom':
                half = (W / 2) * (1 - t * (1 - s))
                u = (x - vx) / max(1, half)
                c = shade(floor, -12 if int((u + 1) * 5) != int((u + 1) * 5 + .15) else 0)
            elif surface == 'top':
                c = shade(ceiling_c, 0)
            else:
                c = shade(wall, -24)
            k = light * (1.15 if surface == 'top' and abs(t - bulb_at) < .05 else 1)
            n = rnd.randint(-4, 4)
            px[x, y] = (max(0, min(255, int(c[0] * k) + n)), max(0, min(255, int(c[1] * k) + n)), max(0, min(255, int(c[2] * k * .92) + n)), 255)
    # The bulb, hanging from the ceiling at its depth, and its glow.
    bt = bulb_at; by = int(ft * bt) + 3; bx = vx
    for y in range(H):
        for x in range(W):
            d = math.hypot(x - bx, (y - by) * 1.3)
            if d < 16:
                r, g, b, a = px[x, y]; k = (1 - d / 16) ** 2 * 60
                px[x, y] = (min(255, int(r + k)), min(255, int(g + k * .85)), min(255, int(b + k * .5)), 255)
    line(im, bx, int(ft * bt), bx, by - 1, '#2a2622')
    for dx in (-1, 0, 1):
        px[bx + dx, by] = rgb(BULB) + (255,)
    px[bx, by + 1] = rgb(BULB) + (255,)
    return im


def plate_title():
    im = Image.new('RGBA', (W, H), (8, 8, 8, 255))
    word = 'HALLSTAND'; w = text_width(word); text(im, (W - w) // 2, 38, word, (214, 208, 196, 255))
    line(im, 34, 58, 93, 58, '#6a6660')
    return im


def plate_hall():
    im = hallway((10, 12), seed=1)
    fill(im, 8, 62, 36, 66, '#3a2c20'); fill(im, 10, 66, 12, 86, '#2a2018'); fill(im, 32, 66, 34, 86, '#2a2018')
    fill(im, 14, 60, 22, 62, '#d8d0c0')
    return im


def plate_door():
    """A door from the side it should not be seen from: the hinges toward us, a line of light along its foot."""
    im = Image.new('RGBA', (W, H), (40, 34, 28, 255)); rnd = random.Random(511); px = im.load()
    for y in range(H):
        for x in range(W):
            px[x, y] = shade('#3a3026', rnd.randint(-4, 4))
    fill(im, 36, 4, 92, 96, '#2a2018')
    fill(im, 40, 8, 88, 92, '#6a5038', 512, 4)
    for x0, y0, x1, y1 in ((44, 12, 62, 44), (66, 12, 84, 44), (44, 52, 62, 88), (66, 52, 84, 88)):
        frame_rect(im, x0, y0, x1, y1, '#4a3626')
    for y0 in (18, 76):
        fill(im, 40, y0, 44, y0 + 8, '#9a8a60')
    fill(im, 84, 48, 87, 54, '#8a7a50')
    for x in range(40, 88):
        px[x, 92] = (240, 220, 170, 255); px[x, 93] = (180, 160, 120, 255)
    return im


def plate_corridor():
    return hallway((4, 5), bulb_at=.7, wall='#6a5e4c', floor='#463626', ceiling_c='#7a7468', dark=.85, seed=2)


def plate_room():
    """A bedroom, dim: two walls meeting, a bed, a window with its blind half down."""
    im = Image.new('RGBA', (W, H)); px = im.load(); rnd = random.Random(521)
    for y in range(H):
        for x in range(W):
            if y > 64 + (x - 70) * .18 if x > 70 else y > 64 - (70 - x) * .25:
                c = shade('#3a3026', rnd.randint(-3, 3))
            else:
                c = shade('#6a6e74' if x > 70 else '#5a5e64', rnd.randint(-3, 3))
            px[x, y] = c
    line(im, 70, 0, 70, 64, '#3a3e44')
    fill(im, 84, 14, 112, 46, '#9aa8b8'); fill(im, 84, 14, 112, 28, '#c8c4b8')
    for y in range(14, 28, 2):
        line(im, 84, y, 111, y, '#a8a498')
    frame_rect(im, 83, 13, 113, 47, '#2a2e34')
    fill(im, 6, 58, 58, 76, '#8a8478'); fill(im, 6, 54, 20, 60, '#c8c0b0'); fill(im, 6, 76, 58, 84, '#3a3024')
    return im


def plate_page():
    """A sheet of paper on a table, from above; the writing is put on it by the film as it plays."""
    im = Image.new('RGBA', (W, H)); px = im.load(); rnd = random.Random(531)
    for y in range(H):
        for x in range(W):
            px[x, y] = shade('#4a3424', rnd.randint(-5, 5) + (-8 if (y + x // 9) % 7 == 0 else 0))
    for y in range(12, 86):
        for x in range(20, 110):
            if 20 + (y - 12) * .06 <= x <= 108 + (y - 12) * .04:
                px[x, y] = shade('#e8e0cc', rnd.randint(-3, 3))
    for y in range(26, 84, 9):
        for x in range(26, 104):
            if px[x, y][0] > 180:
                px[x, y] = shade('#c8c8d4', 0)
    return im


def plate_end():
    """The hall's far end, nobody under the bulb, the mark chalked on the boards."""
    im = hallway((7, 9), bulb_at=.95, wall='#5a5040', floor='#3e3022', ceiling_c='#6a6458', dark=.8, seed=3); px = im.load()
    for i in range(-4, 5):
        px[64 + i, 56 + i // 2] = (200, 196, 186, 255); px[64 + i, 56 - i // 2] = (200, 196, 186, 255)
    return im


def plate_well():
    """A stone well in a clearing at dusk, from a little way off."""
    im = Image.new('RGBA', (W, H)); px = im.load(); rnd = random.Random(541)
    for y in range(H):
        for x in range(W):
            if y < 40:
                c = shade('#8a8e98', -y)
            elif y < 46:
                c = shade('#1e2420', rnd.randint(-3, 3))
            else:
                c = shade('#3e4a34', rnd.randint(-6, 6))
            px[x, y] = c
    for y in range(56, 78):
        for x in range(44, 84):
            if ((x - 64) / 20) ** 2 + ((y - 62) / 6) ** 2 <= 1 or (y > 62 and 44 <= x < 84 and y < 76):
                px[x, y] = shade('#7a7468', rnd.randint(-8, 8) + (-12 if (x // 5 + y // 3) % 2 else 0))
    for y in range(57, 67):
        for x in range(48, 80):
            if ((x - 64) / 16) ** 2 + ((y - 62) / 4.5) ** 2 <= 1:
                px[x, y] = (6, 6, 6, 255)
    return im


def figure(scale):
    """The figure in the costume: a rounded hood, shoulders, arms too long, hanging below its knees. Transparent elsewhere."""
    w, h = 48 * scale // 4, 96 * scale // 4
    big = Image.new('RGBA', (48, 96), (0, 0, 0, 0)); px = big.load(); rnd = random.Random(551)

    def put(x, y, k=0):
        if 0 <= x < 48 and 0 <= y < 96:
            px[x, y] = shade('#3a3128', rnd.randint(-5, 5) + k)
    for y in range(4, 22):
        for x in range(14, 34):
            if ((x - 24) / 10) ** 2 + ((y - 14) / 10) ** 2 <= 1:
                put(x, y, 6 if x < 20 else 0)
    for y in range(20, 56):
        for x in range(12, 36):
            if abs(x - 24) <= 10 - max(0, 26 - y) // 2:
                put(x, y)
    for side in (-1, 1):
        for y in range(22, 78):
            for t in range(5):
                x = 24 + side * (12 + (y - 22) // 14) + side * (t - 2)
                put(x, y, 4 if t == 0 else 0)
        for f in range(4):
            for y in range(78, 86 + f % 2 * 2):
                put(24 + side * (11 + (78 - 22) // 14) + side * (f - 2), y, -10)
    for leg in (-1, 1):
        for y in range(54, 94):
            for x in range(24 + leg * 2 - 4 if leg > 0 else 24 - 8, 24 + leg * 2 + 4 if leg > 0 else 24):
                put(x, y, -4)
    if scale == 4:
        return big
    return big.resize((w, h), Image.NEAREST)


def hand():
    """A hand writing, side on, the pen in it."""
    im = Image.new('RGBA', (32, 24), (0, 0, 0, 0)); px = im.load(); rnd = random.Random(561)
    for y in range(4, 20):
        for x in range(6, 30):
            if ((x - 18) / 12) ** 2 + ((y - 12) / 7) ** 2 <= 1:
                px[x, y] = shade('#c8a088', rnd.randint(-6, 6) - (y - 12) * 2)
    line(im, 2, 22, 12, 12, '#1a1a2a'); line(im, 3, 22, 13, 12, '#2a2a3a')
    return im


def handprints():
    """Hands pressed flat on the inside of the glass, pale and smeared."""
    im = Image.new('RGBA', (W, H), (0, 0, 0, 0)); px = im.load(); rnd = random.Random(571)
    for cx, cy, ang in ((30, 50, -.3), (62, 34, .1), (96, 54, .35), (48, 74, -.1), (84, 20, .2)):
        ca, sa = math.cos(ang), math.sin(ang)

        def put(dx, dy, a):
            x, y = int(cx + dx * ca - dy * sa), int(cy + dx * sa + dy * ca)
            if 0 <= x < W and 0 <= y < H:
                px[x, y] = (226, 228, 222, max(px[x, y][3], a))
        for dy in range(-7, 8):
            for dx in range(-6, 7):
                if (dx / 6.5) ** 2 + (dy / 7.5) ** 2 <= 1:
                    put(dx, dy, 150 + rnd.randint(-30, 20))
        for f, (fx, length) in enumerate(((-5, 8), (-2, 11), (1, 12), (4, 10))):
            for dy in range(-7 - length, -6):
                for dx in (fx - 1, fx, fx + 1):
                    put(dx, dy, 130 + rnd.randint(-40, 20))
        for t in range(7):
            put(7 + t // 2, -2 + t, 120)
        for t in range(10):
            put(rnd.randint(-6, 6), 7 + t, 60)
    return im


def atlas():
    im = Image.new('RGBA', (512, 288), (0, 0, 0, 0))
    for (x, y), shot in (((0, 0), plate_title()), ((128, 0), plate_hall()), ((256, 0), plate_door()), ((384, 0), plate_corridor()),
                         ((0, 96), plate_room()), ((128, 96), plate_page()), ((256, 96), plate_end()), ((384, 96), plate_well())):
        im.paste(shot, (x, y))
    im.paste(figure(1), (0, 192)); im.paste(figure(2), (16, 192)); im.paste(figure(4), (48, 192))
    im.paste(hand(), (96, 192)); im.paste(handprints(), (128, 192))
    return im


# ---------------------------------------------------------------------------------------------------- models
def element(lo, hi, textures, rotation=None, uv=None):
    faces = {}
    for face in ('north', 'south', 'east', 'west', 'up', 'down'):
        name = textures.get(face, textures.get('all'))
        if name is None:
            continue
        faces[face] = {'texture': '#' + name}
        if uv and face in uv:
            faces[face]['uv'] = uv[face]
    e = {'from': lo, 'to': hi, 'faces': faces}
    if rotation:
        e['rotation'] = rotation
    return e


def model(elements, textures, particle, render='cutout'):
    return {'ambientocclusion': False, 'render_type': 'minecraft:' + render, 'textures': {**{k: P + v for k, v in textures.items()}, 'particle': P + particle}, 'elements': elements}


def fitting_models():
    m = {}
    m['slot_0'] = model([element([3, 8, 15], [13, 12, 16], {'all': 's'})], {'s': 'slot'}, 'slot')
    m['flat_0'] = model([element([0, 0, 0], [16, 16, 16], {'all': 'b', 'north': 'p', 'up': 'e', 'down': 'e'})], {'b': 'flat_back', 'p': 'flat_paper', 'e': 'flat_edge'}, 'flat_paper')
    m['flat_1'] = model([element([0, 0, 0], [16, 16, 16], {'all': 'b', 'up': 'e', 'down': 'e'})], {'b': 'flat_back', 'e': 'flat_edge'}, 'flat_back')
    for s in range(3):
        m[f'photos_{s}'] = model([element([0, 0, 15.5], [16, 16, 16], {'north': 'p', 'south': 'p'})], {'p': f'photos_{s}'}, f'photos_{s}')
    m.update(figures.models()); m.update(room.models(till_on)); m['flatbed_3'] = figures.unseen()
    m['script_0'] = model([element([2, 2, 15.5], [14, 14, 16], {'north': 'p', 'south': 'p'}, None, {'north': [2, 2, 14, 14], 'south': [2, 2, 14, 14]})], {'p': 'script'}, 'script')
    m['call_sheet_0'] = model([element([3, 3, 15.5], [13, 13, 16], {'north': 'p', 'south': 'p'}, None, {'north': [3, 3, 13, 13], 'south': [3, 3, 13, 13]})], {'p': 'call_sheet'}, 'call_sheet')
    m['mark_0'] = model([element([0, 0, 0], [16, .05, 16], {'up': 'x'})], {'x': 'mark'}, 'mark')
    return m


def textures():
    out = {}
    for k, v in materials().items():
        out[f'block/work_print/{k}.png'] = v
    for s in range(3):
        out[f'block/work_print/photos_{s}.png'] = photos(s)
    out['block/work_print/till_front.png'] = till(0); out['block/work_print/till_side.png'] = till(1)
    out['block/work_print/till_display.png'] = till(2); out['block/work_print/till_drawer.png'] = till(3); out['block/work_print/till_open.png'] = till(4)
    out['block/work_print/slot.png'] = slot()
    for s in range(4):
        out[f'block/work_print/poster_{s}.png'] = poster(s)
    out['block/work_print/crt_dark.png'] = room.glass(False); out['block/work_print/crt_lit.png'] = room.glass(True); out['block/work_print/crt_snow.png'] = snow_frames()
    out['block/work_print/script.png'] = paper(341, 2, '#2a3a8a'); out['block/work_print/call_sheet.png'] = paper(342, 3)
    out['block/work_print/flat_paper.png'] = room.paper(); out['block/work_print/flat_back.png'] = room.batten(); out['block/work_print/flat_edge.png'] = new(base='#c8a878', seed=362, spread=3)
    out['block/work_print/mark.png'] = mark()
    out['block/work_print/ceiling_stained.png'] = room.ceiling(True); out['block/work_print/concrete_cracked.png'] = room.concrete(True); out['block/work_print/plywood_patched.png'] = room.plywood(75, True); out['block/work_print/plywood_other.png'] = room.plywood(76)
    out.update(figures.pictures()); out.update(room.pictures(till_on))
    out['item/work_print_tape.png'] = cassette()
    out['item/work_print_blank.png'] = cassette(label='#efe8d8', wrap=True, seed=402)
    out['item/work_print_copy.png'] = cassette(label='#e8dcc0', seed=403)
    out['item/work_print_stained.png'] = cassette(stain=True, seed=404)
    out['item/work_print_scene.png'] = item_scene()
    out['item/work_print_camera.png'] = figures.carried()
    out['item/work_print_costume.png'] = figures.folded()
    out['entity/work_print_costume.png'] = figures.worn()
    out['work_print/hallstand.png'] = atlas()
    return out


KINDS = ['shelf', 'counter', 'ledger', 'card', 'returns', 'slot', 'phone', 'mannequin', 'poster', 'section', 'tube',
         'crt', 'cart', 'blanks', 'chair', 'tapes',
         'rack', 'splicer', 'light_table', 'photos', 'script', 'call_sheet', 'flatbed', 'trim_bin',
         'desk', 'mic',
         'flat', 'bulb', 'mark', 'tripod', 'slate', 'shelf_cult', 'shelf_new']
STAGES = {'poster': 4, 'cart': 4, 'shelf': 4, 'returns': 3, 'crt': 3, 'photos': 3, 'flatbed': 4, 'tripod': 4,
          'counter': 3, 'phone': 2, 'rack': 2, 'mannequin': 3, 'section': 2, 'tube': 2, 'splicer': 2, 'light_table': 3, 'bulb': 2, 'flat': 4, 'shelf_cult': 4, 'shelf_new': 4}
# Laid at random, so that a floor or a ceiling is not one tile over and over: the carpet turned, a wet ceiling tile now and then, three sheets of plywood.
OTHER_LOOKS = ('ceiling_stained', 'concrete_cracked', 'plywood_patched', 'plywood_other')
LAID = {'concrete': [{'model': NS + 'block/work_print_concrete', **({'y': y} if y else {}), 'weight': 6} for y in (0, 90, 180, 270)] + [{'model': NS + 'block/work_print_concrete_cracked'}],
        'carpet': [{'model': NS + 'block/work_print_carpet', **({'y': y} if y else {})} for y in (0, 90, 180, 270)],
        'ceiling': [{'model': NS + 'block/work_print_ceiling', 'weight': 30}, {'model': NS + 'block/work_print_ceiling_stained'}, {'model': NS + 'block/work_print_ceiling_stained', 'y': 180}],
        'plywood': [{'model': NS + 'block/work_print_plywood', 'weight': 3}, {'model': NS + 'block/work_print_plywood_other', 'weight': 3}, {'model': NS + 'block/work_print_plywood_patched'}]}
# What stands behind the counter and on the racks: one of three, by where the block stands, so that a run of them is not one cell over and over.
BY_CHANCE = ('counter_0', 'rack_0', 'rack_1')
FACING_Y = {'north': 0, 'east': 90, 'south': 180, 'west': 270}
ITEMS = ('work_print_tape', 'work_print_blank', 'work_print_copy', 'work_print_scene', 'work_print_camera', 'work_print_costume', 'work_print_stained')


def files():
    out = {}
    for name in (*materials(), *OTHER_LOOKS):
        out[f'models/block/work_print_{name}.json'] = {'parent': 'minecraft:block/cube_all', 'textures': {'all': P + name}}
    for name in materials():
        out[f'blockstates/work_print_{name}.json'] = {'variants': {'': LAID.get(name, {'model': NS + f'block/work_print_{name}'})}}
    for key, obj in fitting_models().items():
        out[f'models/block/work_print/{key}.json'] = obj
    variants = {}
    for kind in KINDS:
        for facing, y in FACING_Y.items():
            for stage in range(4):
                drawn = stage if stage < STAGES.get(kind, 1) else 0
                v = [{'model': NS + f'block/work_print/{kind}_{drawn}{look}', **({'y': y} if y else {})} for look in (('', 'b', 'c') if f'{kind}_{drawn}' in BY_CHANCE else ('',))]
                variants[f'facing={facing},kind={kind},stage={stage}'] = v if len(v) > 1 else v[0]
    out['blockstates/work_print_fitting.json'] = {'variants': variants}
    for item in ITEMS:
        out[f'models/item/{item}.json'] = {'parent': 'minecraft:item/generated', 'textures': {'layer0': NS + f'item/{item}'}}
    out['textures/block/work_print/crt_snow.png.mcmeta'] = SNOW_META
    out['textures/block/work_print/camera_reels_running.png.mcmeta'] = figures.TURNING
    out['textures/block/work_print/rolls_running.png.mcmeta'] = room.ROLLING
    return out


def main():
    table = A.parents[1] / 'the_oldest_house' / 'video_cases.json'; written = json.dumps(cases.table(), indent=1) + '\n'
    check = argparse.ArgumentParser()
    check.add_argument('--check', action='store_true')
    check = check.parse_args().check
    images, data = textures(), files()
    if check:
        assert table.read_text() == written, table
    else:
        table.write_text(written)
    models = fitting_models()
    for kind in KINDS:
        for stage in range(STAGES.get(kind, 1)):
            assert f'{kind}_{stage}' in models, (kind, stage)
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
    print(('Verified' if check else 'Drew') + f' the video shop: {len(images)} textures, {len(data)} models and states.')


if __name__ == '__main__':
    main()

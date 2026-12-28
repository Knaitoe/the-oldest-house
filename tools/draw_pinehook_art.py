"""Last Weekend at Pinehook (0.4.364): the cabin's fittings and the weekend's things.

16x16 textures in vanilla's manner, from small palettes with per-pixel noise and fixed seeds:
- the stereo, off and playing; the television with its tape deck, off, Casey's film and the rented film;
- the breaker box, on and with its main switch pulled; a ceiling lamp, dark and lit;
- the stove, cold, cooking and done; Jude's duffel, zipped, open, and open with the costume gone;
- the bag behind the shed, with its strap and without; the cooler; the shelf of rented films; the first-aid kit, full and taken;
- and the things readers carry: the cooler, the camera, the torch, the mixtape, the portable player, the rented film, the first-aid
  bag and the elastic strap.
0.4.365, the night: the rowboat's bow and stern with its tarp (over a bundle, and pulled back); wet footprints; dark spots; a coverall's
tie; Casey's bag, shut and open; Len's safe, shut and open; the portable player set down, stopped and recording; and the coverall's tie,
the mask and coverall bundled, and Casey's plan, carried.
0.4.366: the junction box on the cabin wall (off, to the dock, to the house, mended) and a floodlight, dark and lit; the boathouse
door's brace bar, leaning and across; the slip gate; the release rope's cleat; the wall rack with its oars and hook; the woodshed's paddle;
the safe open and empty; the rowboat with oars or the paddle in it; and the oars, the hook, the paddle, the small key and Len's envelope.

Writes the pinehook_fitting block's models and states, the items' models, and their names. --check verifies everything.
"""
from pathlib import Path
import argparse
import json
import flicker
import random
from PIL import Image

from draw_tank_fittings import dot, fill, frame, element
from draw_sphinx_fittings import noisy
from redrawn import Sheet, art, part

ROOT = Path(__file__).resolve().parents[1]
A = ROOT / 'src/main/resources/assets/the_oldest_house'
NS = 'the_oldest_house:'
P = NS + 'block/pinehook/'

WOOD = ['#7a5a3a', '#74543a', '#805e3e']
PLASTIC = ['#3a3836', '#363432', '#3e3c3a']
STEEL = ['#9a9c9e', '#94969a', '#a0a2a6']
CANVAS = ['#6e6a4c', '#686448', '#747050']
CREAM = ['#e4dcc8', '#ddd5c0', '#e8e0cc']


def clear():
    return Image.new('RGBA', (16, 16), (0, 0, 0, 0))


def stereo(on):
    im = noisy(PLASTIC, 6400)
    frame(im, 0, 0, 16, 16, '#222120')
    fill(im, 2, 2, 7, 9, '#2a2928')
    fill(im, 9, 2, 14, 9, '#2a2928')
    for x0 in (2, 9):
        for y in range(3, 9, 2):
            for x in range(x0 + 1, x0 + 4):
                dot(im, x, y, '#4a4846')
    fill(im, 3, 11, 13, 13, '#1a1918')
    for x in range(4, 12):
        dot(im, x, 12, '#5a5856')
    dot(im, 14, 12, '#d8a040' if on else '#4a3a2a')
    if on:
        for x in (4, 6, 8, 10):
            dot(im, x, 11, '#c89030', 200)
    return im


FLICK = 48  # frames in each film, four ticks a frame: about ten seconds, then it plays again
SCREEN = (40, 28)  # the picture, at four times the cabin's resolution over the set's screen (3..13 by 3..10)


def flick(state):
    """0.4.811 (the owner: "Try to animate actual short flicks there, similar to how the jaws parody worked?"): a film's picture, FLICK
    frames stacked top to bottom, drawn over the set's screen by client.PinehookFilm on the level's clock, so everyone in the cabin sees
    the same frame and hears its cues (tools/generate_pinehook_audio.py) together. Casey's film: a wedding, the groom crossing with
    the cake trips, goes face first into it, the bride doubled up laughing, confetti. The rented film: a girl on a lake shore at night,
    a masked figure coming up behind her, the knife, her scream (the screen goes white and red), black. Each frame through an old tape:
    a pale bar rolling down, and snow. client.PinehookFilm's cue frames follow these."""
    from PIL import ImageDraw
    W, H = SCREEN
    strip = Image.new('RGBA', (W, H * FLICK))
    for f in range(FLICK):
        scr = Image.new('RGBA', (W, H))
        d = ImageDraw.Draw(scr)

        def person(x, y, body, head='#e0c0a0', legs='#2a2a30', lean=0):
            d.rectangle((x - 1 + lean, y - 11, x + 1 + lean, y - 9), fill=head)
            d.rectangle((x - 2 + lean // 2, y - 8, x + 2 + lean // 2, y - 4), fill=body)
            d.rectangle((x - 2, y - 3, x - 1, y), fill=legs)
            d.rectangle((x + 1, y - 3, x + 2, y), fill=legs)
        if state == 1:
            d.rectangle((0, 0, W, H), fill='#e8d8c0')
            d.rectangle((0, H - 8, W, H), fill='#a88868')
            for k in range(0, W, 8):
                d.line((k, 0, k, H - 9), fill='#dccab0')
            d.rectangle((24, H - 14, 36, H - 8), fill='#f4f0e8')     # the table
            if f < 24:
                d.rectangle((28, H - 20, 33, H - 15), fill='#f8f4ec'); d.rectangle((29, H - 23, 32, H - 21), fill='#f8f4ec')
                d.point((30, H - 24), fill='#e85a7a')
            else:
                d.ellipse((24, H - 18, 38, H - 13), fill='#f8f4ec')       # flattened
                for k in range(8):
                    d.point(((f * 7 + k * 11) % W, (f * 5 + k * 9) % (H - 10)), fill=['#e85a7a', '#5aa8e8', '#f0d040'][k % 3])
            lean = 0 if f < 26 else (2 if (f // 2) % 2 else 1)
            person(40, H - 8, '#ffffff', head='#f0d0b0', legs='#ffffff', lean=-lean)
            d.line((38 - lean, H - 20, 38 - lean, H - 13), fill='#d8d0e8')  # the veil
            if f >= 26:
                d.rectangle((39 - lean, H - 18, 40 - lean, H - 18), fill='#5a3a3a')  # laughing
            gx = min(4 + f, 26)
            if f < 18:
                person(gx, H - 8, '#2a2a34', legs='#2a2a34' if f % 4 < 2 else '#3a3a44')
            elif f < 24:
                person(gx + (f - 18), H - 8 + (f - 18) // 2, '#2a2a34', lean=f - 17)
            else:
                d.rectangle((22, H - 12, 34, H - 9), fill='#2a2a34'); d.rectangle((33, H - 13, 36, H - 10), fill='#f8f4ec')
        else:
            if 36 <= f < 42:
                d.rectangle((0, 0, W, H), fill='#f4f4f0' if f % 2 == 0 else '#c83a2a')
            elif f >= 42:
                d.rectangle((0, 0, W, H), fill='#060608')
                if f in (44, 45):
                    d.line((W // 2 - 6, H // 2, W // 2 + 6, H // 2), fill='#b81e1e')
            else:
                d.rectangle((0, 0, W, H), fill='#141c2c')
                d.ellipse((W - 9, 2, W - 4, 7), fill='#d8dce0')      # the moon
                d.rectangle((0, H - 9, W, H), fill='#0c1420')        # the lake
                d.line((W - 9, H - 7 + (f // 6) % 2, W - 4, H - 7 + (f // 6) % 2), fill='#5a6a80')
                d.polygon([(2, H - 9), (8, H - 16), (14, H - 9)], fill='#08080c')  # the cabin
                gx = 18 + min(f // 2, 12)
                person(gx, H - 9, '#c8a0b0', head='#f0d0b0')
                if f >= 12:
                    mx = 2 + (f - 12) if f < 28 else gx - 5
                    person(mx, H - 9, '#3a3c34', head='#d8d2c0')
                    if f >= 28:
                        d.line((mx + 2, H - 22, mx + 2, H - 17), fill='#e8e8f0')  # the knife, raised
                    if f >= 30:
                        d.rectangle((gx - 1, H - 18, gx, H - 17), fill='#1a0a0a')  # she turns, her mouth open
        # The tape: a pale bar rolling down, and snow.
        rnd = random.Random(6410 + state * 100 + f)
        bar = (f * 2) % (H + 6) - 3
        for y in range(H):
            for x in range(W):
                c = scr.getpixel((x, y))
                if abs(y - bar) <= 1:
                    c = tuple(min(255, v + 34) for v in c[:3]) + (255,)
                if rnd.random() < .03:
                    g = rnd.randint(150, 235); c = (g, g, g, 255)
                scr.putpixel((x, y), c)
        strip.paste(scr, (0, f * H))
    return strip


def tv(state):
    im = noisy(WOOD, 6401)
    frame(im, 0, 0, 16, 16, '#4a3420')
    fill(im, 2, 2, 14, 11, '#1e2226')
    frame(im, 2, 2, 14, 11, '#2a2e32')
    if state == 1:
        rnd = random.Random(6402)
        for y in range(3, 10):
            for x in range(3, 13):
                dot(im, x, y, rnd.choice(['#a8b8c8', '#b8c8d4', '#c8d4dc', '#98a8b8']))
        fill(im, 5, 6, 7, 10, '#6a5a4a')
        fill(im, 9, 5, 11, 10, '#5a4a3a')
    elif state == 2:
        rnd = random.Random(6403)
        for y in range(3, 10):
            for x in range(3, 13):
                dot(im, x, y, rnd.choice(['#2a3a4a', '#1e2a36', '#34465a']))
        for x in range(4, 12):
            dot(im, x, 8, '#3a4a3a')
        fill(im, 8, 4, 9, 8, '#c8c8c8')
        dot(im, 8, 3, '#e8e8e8')
    fill(im, 2, 12, 14, 15, '#2a2826')
    fill(im, 4, 13, 10, 14, '#121110')
    dot(im, 12, 13, '#a83020' if state else '#3a2a20')
    return im


def breaker(pulled):
    im = noisy(STEEL, 6404)
    frame(im, 0, 0, 16, 16, '#5a5c5e')
    fill(im, 2, 2, 14, 14, '#6e7072')
    for i, y in enumerate((3, 6, 9)):
        for x in (4, 9):
            fill(im, x, y, x + 3, y + 2, '#2a2a2a')
            dot(im, x + 1, y, '#e8e4d8')
    fill(im, 6, 12, 10, 14, '#2a2a2a')
    if pulled:
        dot(im, 7, 13, '#c83020'); dot(im, 8, 13, '#c83020')
    else:
        dot(im, 7, 12, '#e8e4d8'); dot(im, 8, 12, '#e8e4d8')
    return im


def lamp(lit):
    im = clear()
    glass = ['#f4e8c0', '#f8eec8', '#f0e4b8'] if lit else ['#7a7468', '#746e62', '#807a6e']
    rnd = random.Random(6405 + lit)
    for y in range(4, 12):
        for x in range(4, 12):
            dot(im, x, y, rnd.choice(glass))
    frame(im, 4, 4, 12, 12, '#5a5048')
    for x in range(7, 9):
        for y in range(0, 4):
            dot(im, x, y, '#3a3632')
    return im


def stove(state):
    im = noisy(['#e0dcd4', '#d8d4cc', '#e4e0d8'], 6406)
    frame(im, 0, 0, 16, 16, '#8a8680')
    fill(im, 2, 9, 14, 15, '#2a2826')
    for x0, y0 in ((2, 2), (9, 2)):
        frame(im, x0, y0, x0 + 5, y0 + 5, '#3a3836')
        if state == 1:
            dot(im, x0 + 2, y0 + 2, '#e05a20'); dot(im, x0 + 3, y0 + 2, '#f07a30')
    if state >= 1:
        fill(im, 3, 3, 6, 6, '#3a3a3a')
        for x, y in ((4, 4), (5, 5)):
            dot(im, x, y, '#7a4a2a' if state == 1 else '#5a3a22')
    return im


# ------------------------------------------------------------------------------------------------ what everybody came with
# 0.4.839: the duffel, the rucksack, the suitcase and the bags on the porch are drawn as they stand: a view of the front, of an end and of the
# top each, sixteen pixels to a block. They had been boxes of one speckled color, and the two on the porch a block of wool and a carpet.
RED, TAN, GREEN, WEB = ['#7c302b', '#772d29', '#81342e'], '#9a6f42', ['#40593b', '#3c5538', '#455f40'], '#3f3c28'


def patch(im, x0, y0, x1, y1, color):
    """A patch where it is on the thing: from the left, and from the ground up."""
    fill(im, x0, 16 - y1, x1, 16 - y0, color)


def duffel_front():
    im = noisy(CANVAS, 6440)
    patch(im, 0, 0, 16, 1, '#5a563c')
    for x in (4, 10):
        patch(im, x, 0, x + 2, 6, WEB)
        for y in range(0, 6, 2):
            patch(im, x, y, x + 1, y + 1, '#55513a')
    patch(im, 7, 2, 9, 4, '#5a563c')
    return im


def duffel_end():
    im = noisy(CANVAS, 6441)
    patch(im, 4, 0, 12, 1, '#5a563c')
    patch(im, 6, 1, 10, 5, '#5f5b41'); patch(im, 7, 2, 9, 4, '#7a7656')
    patch(im, 7, 5, 9, 6, WEB)
    return im


def duffel(state):
    """From above: the zip shut (0); the bottom of the open bag, with what lies on it drawn by its own boxes (1, 2)."""
    im = noisy(CANVAS, 6407)
    if state:
        fill(im, 0, 0, 16, 16, '#2a2818')
        for x in range(3, 13, 3):
            dot(im, x, 6 + x % 2, '#332f1e')
        return im
    for x in (4, 10):
        fill(im, x, 0, x + 2, 16, WEB)
    fill(im, 2, 7, 14, 9, '#5a563c')
    for x in range(3, 13):
        dot(im, x, 8, '#c8c0a0' if x % 2 else '#8a8468')
    dot(im, 13, 8, '#d8b45a')
    # 0.4.850: in the rows the bag's top does not show, its handle: webbing, seven pixels by two.
    fill(im, 4, 0, 11, 1, '#4c4a32'); fill(im, 4, 1, 11, 2, WEB)
    return im


# The coverall, folded, in gray blue, and on it the rubber mask: 0.4.850, a pixel to a pixel of the model. The mask's face is written upright;
# the model turns it so that it looks up at whoever stands before the bag.
COSTUME_INK = {'l': '#5a6b7a', 'c': '#4a5a68', 'd': '#3a4854', 's': '#2e3a44', 'h': '#e6dcc4', 'm': '#d8ccb0', 'n': '#b8a884', 'e': '#2a2820', 'r': '#8a5a48'}
COSTUME = Sheet('block/pinehook/costume')
COSTUME.put('cloth', art("""
    llllll
    cccdcc
    cccdcc
    lccdcc
    dddddd""", COSTUME_INK))
COSTUME.put('folds', art("""
    llllll
    dddddd
    cccccc""", COSTUME_INK))
COSTUME.put('mask', art("""
    hhh
    eme
    mnm
    nrn""", COSTUME_INK))
COSTUME.put('edge', art('nnnn', COSTUME_INK))


def props():
    """The rubber knife, silver with its painted edge, and the bottle of stage blood."""
    im = noisy(['#b4b6b8', '#aeb0b2'], 6443)
    fill(im, 0, 11, 8, 16, '#5a3a22'); fill(im, 0, 10, 8, 11, '#2a2a2a')
    fill(im, 8, 0, 16, 16, '#8a1c1a'); fill(im, 8, 0, 16, 3, '#e4dcc8'); fill(im, 8, 7, 16, 11, '#e4dcc8')
    return im


def rucksack():
    """The rucksack behind the shed, from above as it lies on its back: the pocket's flap and its two straps."""
    im = noisy(['#8a8468', '#857f64', '#8f896d'], 6444)
    for x in (4, 11):
        fill(im, x, 0, x + 1, 16, '#4a4636')
        dot(im, x, 9, '#b9b6ac')
    fill(im, 5, 7, 11, 8, '#6a654e'); fill(im, 7, 10, 9, 11, '#4a4636')
    return im


def bag(full):
    """Its mouth and what hangs out of it: a length of black elastic with a steel hook at either end (0), or nothing."""
    im = noisy(['#2c2a20', '#302d23'], 6408)
    if full:
        fill(im, 0, 0, 16, 8, '#17171a')
        for x in range(0, 16, 4):
            fill(im, x, 0, x + 1, 8, '#2c2c32')
        fill(im, 0, 0, 4, 4, '#c4c6c8')
    return im


def weekend(view):
    """The weekend bag on the porch: red cloth, leather at its foot and for its straps, a brass zip."""
    im = noisy(RED, {'front': 6445, 'end': 6446, 'top': 6447}[view])
    if view == 'top':
        for x in (4, 11):
            fill(im, x, 0, x + 1, 16, TAN)
        for x in range(2, 14):
            dot(im, x, 8, '#d0b070' if x % 2 else '#8a7040')
        dot(im, 13, 7, '#e8c878')
        return im
    for x in range(3, 16, 4):
        patch(im, x, 0, x + 1, 9, '#6a2823')
    patch(im, 0, 5, 16, 6, '#6a2823')
    patch(im, 0, 0, 16, 2, TAN)
    for x in range(1, 16, 2):
        patch(im, x, 1, x + 1, 2, '#c09a66')
    if view == 'front':
        for x in (4, 11):
            patch(im, x, 0, x + 1, 9, TAN); patch(im, x, 4, x + 1, 5, '#d8b45a')
    else:
        patch(im, 7, 2, 9, 7, TAN); patch(im, 7, 5, 9, 6, '#d8b45a')
    return im


def handle():
    im = noisy([TAN, '#946a3e', '#a07446'], 6448)
    for x in range(0, 16, 3):
        dot(im, x, 8, '#c09a66')
    return im


def roll(view):
    """The sleeping bag, rolled: quilted green outside and plaid within, two straps round it."""
    im = noisy(GREEN, {'front': 6449, 'end': 6450, 'top': 6451}[view])
    if view == 'end':
        patch(im, 5, 0, 12, 7, '#2f4530'); patch(im, 6, 1, 11, 6, '#c08a4c'); patch(im, 7, 2, 10, 5, '#40593b'); patch(im, 8, 3, 9, 4, '#c08a4c')
        patch(im, 7, 1, 8, 2, '#8a3a2c'); patch(im, 10, 3, 11, 4, '#8a3a2c')
        return im
    for x in range(1, 16, 3):
        fill(im, x, 0, x + 1, 16, '#35492f')
    for x in (4, 11):
        fill(im, x, 0, x + 1, 16, '#26251f')
        dot(im, x, 12 if view == 'front' else 8, '#b9b6ac')
    return im


def cooler():
    im = noisy(['#c84a3a', '#c04636', '#d04e3e'], 6409)
    frame(im, 0, 0, 16, 16, '#8a2e24')
    fill(im, 0, 0, 16, 4, '#ece8e0')
    frame(im, 0, 0, 16, 4, '#b0aca4')
    fill(im, 6, 1, 10, 3, '#9a968e')
    return im


def tapes():
    im = noisy(WOOD, 6410)
    frame(im, 0, 0, 16, 16, '#4a3420')
    rnd = random.Random(6411)
    for y0 in (1, 9):
        x = 1
        while x < 15:
            c = rnd.choice(['#2a3a5a', '#5a2a2a', '#2a4a3a', '#4a3a2a', '#1a1a1a', '#6a5a2a'])
            for y in range(y0, y0 + 6):
                dot(im, x, y, c)
                dot(im, x + 1, y, c)
            dot(im, x, y0 + 1, '#e8e4d8')
            x += 3
        for xx in range(16):
            dot(im, xx, y0 + 6, '#3a2818')
    return im


def kit(full):
    im = noisy(['#e8e4dc', '#e2ded6', '#eeeae2'], 6412)
    frame(im, 0, 0, 16, 16, '#9a968e')
    if full:
        fill(im, 7, 4, 9, 12, '#c82a20')
        fill(im, 4, 7, 12, 9, '#c82a20')
    else:
        fill(im, 2, 2, 14, 14, '#8a867e')
        dot(im, 8, 3, '#4a4846')
    return im


def hull():
    im = noisy(['#6a5a48', '#645444', '#70604c'], 6420)
    for y in (3, 7, 11, 15):
        for x in range(16):
            dot(im, x, y, '#4a3e30')
    return im


def tarp(state):
    im = noisy(['#4a5a4a', '#465646', '#4e5e4e'], 6421 + state)
    frame(im, 0, 0, 16, 16, '#2e3a2e')
    if state == 0:
        for i in range(5):
            dot(im, 3 + i * 2, 4 + (i % 2), '#3a463a'); dot(im, 4 + i * 2, 10 - (i % 2), '#3a463a')
    else:
        fill(im, 1, 1, 15, 15, '#3e4a56')
        fill(im, 3, 3, 9, 10, '#d8ccb0'); frame(im, 3, 3, 9, 10, '#a89c80')
        dot(im, 4, 5, '#1a1a1a'); dot(im, 5, 5, '#1a1a1a'); dot(im, 7, 6, '#1a1a1a'); dot(im, 8, 6, '#1a1a1a')
        for x in range(5, 8):
            dot(im, x, 8, '#6a5e48')
        fill(im, 10, 2, 14, 14, '#4a5a6a')
    return im


def prints():
    im = clear()
    for x0, y0 in ((3, 1), (9, 5), (4, 9), (10, 12)):
        for dx, dy in ((0, 0), (1, 0), (0, 1), (1, 1), (0, 2), (1, 2)):
            dot(im, x0 + dx, y0 + dy, '#3a3428', 170)
        dot(im, x0, y0 - 1 if y0 > 0 else y0, '#3a3428', 120)
    return im


def blood():
    im = clear()
    rnd = random.Random(6425)
    for _ in range(9):
        x, y = rnd.randrange(2, 14), rnd.randrange(2, 14)
        dot(im, x, y, '#5a1010', 230)
        if rnd.random() < 0.5:
            dot(im, x + 1, y, '#4a0c0c', 210)
    return im


def tie():
    im = clear()
    for i in range(12):
        dot(im, 2 + i, 6 + (i // 4), '#4a5a6a'); dot(im, 2 + i, 7 + (i // 4), '#3e4e5e')
    dot(im, 13, 9, '#2e3a46'); dot(im, 14, 10, '#2e3a46')
    return im


def suitcase(open_):
    """From above: leather with darker corners and a traveler's label; or the lining of the open case."""
    if open_:
        im = noisy(['#cbbfa2', '#c5b99c', '#d0c5a8'], 6452)
        for x in range(1, 16, 3):
            fill(im, x, 0, x + 1, 16, '#b3a482')
        return im
    im = leather()
    for x in (1, 13):
        for y in (4, 10):
            fill(im, x, y, x + 2, y + 2, '#3a2418')
    fill(im, 9, 6, 13, 9, '#c9bd9c'); fill(im, 10, 7, 12, 8, '#3f6a8a')
    return im


def suitcase_side(end):
    """Its front, with the seam, two brass catches and the darker corners; and an end of it."""
    im = leather()
    patch(im, 0, 4, 16, 5, '#3a2418')
    for x in ((4, 10) if end else (1, 13)):
        patch(im, x, 0, x + 2, 2, '#3a2418'); patch(im, x, 6, x + 2, 8, '#3a2418')
    if not end:
        for x in (4, 11):
            patch(im, x, 3, x + 1, 6, '#d0a850'); patch(im, x, 4, x + 1, 5, '#8a6c2c')
    return im


def leather():
    return noisy(['#5a3a28', '#543626', '#603e2c'], 6427)


def safe(open_):
    im = noisy(['#3a3e42', '#363a3e', '#3e4246'], 6428)
    frame(im, 0, 0, 16, 16, '#22262a')
    if open_:
        fill(im, 2, 2, 14, 14, '#141618')
        fill(im, 4, 9, 12, 12, '#e8e0cc'); fill(im, 5, 4, 11, 6, '#a89c80')
    else:
        frame(im, 2, 2, 14, 14, '#2a2e32')
        frame(im, 6, 5, 10, 9, '#9a9c9e'); dot(im, 8, 7, '#d8d8d8')
        fill(im, 11, 10, 13, 11, '#9a9c9e')
    return im


def recorder(on):
    im = noisy(['#5a6a7a', '#566676', '#5e6e7e'], 6429)
    frame(im, 0, 0, 16, 16, '#2a3440')
    fill(im, 3, 3, 13, 9, '#1a1a1a'); frame(im, 5, 4, 11, 8, '#6a6a6a')
    for x in range(3, 13, 3):
        fill(im, x, 11, x + 2, 13, '#2a2a2a')
    dot(im, 13, 11, '#e03020' if on else '#4a2a2a')
    return im


def junction(state):
    im = noisy(['#7a7c7e', '#74767a', '#7e8084'], 6440)
    frame(im, 0, 0, 16, 16, '#4a4c4e')
    fill(im, 2, 2, 9, 14, '#2a2c2e')
    for y, c in ((4, '#c8a040'), (7, '#3a3a3a' if state < 3 else '#c8a040'), (10, '#c8a040')):
        for x in range(3, 9):
            dot(im, x, y, c)
    if state < 3:
        for x in (5, 6):
            dot(im, x, 7, '#1a1a1a'); dot(im, x, 8, '#2a2218')
    fill(im, 11, 3, 14, 13, '#3a3c3e')
    lever_y = {0: 8, 1: 4, 2: 11, 3: 4}[state]
    fill(im, 11, lever_y, 14, lever_y + 2, '#d8d4cc')
    if state == 3:
        fill(im, 11, 11, 14, 13, '#d8d4cc')
    return im


def flood(lit):
    # A floodlight's face (the owner: "Poor textures from pinehook"): a painted steel rim, a ribbed reflector round the bulb, the glass
    # catching a little light when it is dark and blazing when it is on.
    im = noisy(['#4a4e50', '#464a4c', '#505456'], 6441)
    frame(im, 0, 0, 16, 16, '#2a2e30')
    fill(im, 1, 1, 15, 2, '#6a6e70')
    fill(im, 2, 2, 14, 14, '#d8d0a8' if lit else '#2c3032')
    ring = ['#f4ecc4', '#fff6d8', '#fffcee'] if lit else ['#3a3e40', '#44484a', '#4e5254']
    for i, c in enumerate(ring):
        fill(im, 3 + i, 3 + i, 13 - i, 13 - i, c)
    fill(im, 6, 6, 10, 10, '#ffffff' if lit else '#5a5e5c')
    for x in range(3, 13, 2):
        dot(im, x, 3, '#c8c0a0' if lit else '#34383a')
        dot(im, x, 12, '#c8c0a0' if lit else '#34383a')
    if not lit:
        dot(im, 4, 4, '#7a7e80')
        dot(im, 5, 4, '#6a6e70')
    return im


def flood_body():
    im = noisy(['#3c4042', '#383c3e', '#42464a'], 6442)
    for x in range(16):
        dot(im, x, 0, '#5a5e60')
        dot(im, x, 15, '#26292b')
    for y in range(2, 14, 3):
        for x in range(1, 15):
            dot(im, x, y, '#303436')
    return im


def safe_empty():
    im = noisy(['#3a3e42', '#363a3e', '#3e4246'], 6428)
    frame(im, 0, 0, 16, 16, '#22262a')
    fill(im, 2, 2, 14, 14, '#141618')
    return im


def timber():
    im = noisy(['#8a6a44', '#846440', '#906e48'], 6442)
    for y in (5, 10):
        for x in range(16):
            dot(im, x, y, '#6a5034')
    return im


def gate():
    im = noisy(['#5a4a3a', '#544636', '#60503e'], 6443)
    frame(im, 0, 0, 16, 16, '#3a2e22')
    for x in (4, 8, 12):
        for y in range(16):
            dot(im, x, y, '#3a2e22')
    return im


def rope():
    im = clear()
    for i in range(16):
        dot(im, i, 7 + (i % 3 == 0), '#c8b088'); dot(im, i, 8, '#a89068')
    return im


def rack(state):
    im = noisy(WOOD, 6444)
    frame(im, 0, 0, 16, 16, '#4a3420')
    if not state & 1:
        for x in (3, 6):
            fill(im, x, 1, x + 2, 15, '#b0905c'); fill(im, x - 1, 11, x + 3, 15, '#c8a870')
    if not state & 2:
        fill(im, 11, 1, 12, 15, '#8a6a44'); fill(im, 10, 1, 14, 3, '#7a7c7e'); dot(im, 13, 3, '#7a7c7e')
    return im


def oak():
    return noisy(WOOD, 6413)


def steel():
    return noisy(STEEL, 6414)


def canvas():
    return noisy(CANVAS, 6415)


def white():
    return noisy(['#ece8e0', '#e6e2da', '#f0ece4'], 6416)


def black():
    return noisy(PLASTIC, 6417)


# ------------------------------------------------------------------------------------------------ the things carried
def item_cooler():
    im = clear()
    fill(im, 2, 5, 14, 14, '#c84a3a'); fill(im, 2, 4, 14, 6, '#ece8e0'); frame(im, 2, 4, 14, 14, '#8a2e24')
    fill(im, 6, 2, 10, 4, '#9a968e')
    return im


def item_camera():
    im = clear()
    fill(im, 2, 5, 14, 13, '#2a2826'); frame(im, 2, 5, 14, 13, '#141312')
    fill(im, 6, 7, 11, 12, '#4a5a6a'); frame(im, 6, 7, 11, 12, '#1a1a1a'); dot(im, 8, 9, '#c8d8e8')
    fill(im, 11, 3, 14, 5, '#d8d4cc'); dot(im, 4, 6, '#c8c4bc')
    return im


def item_torch(lit=False):
    im = clear()
    for i in range(9):
        x, y = 3 + i, 12 - i
        dot(im, x, y, '#3a3836'); dot(im, x + 1, y, '#4a4846')
    fill(im, 11, 2, 14, 5, '#9a9c9e'); dot(im, 13, 2, '#f8eec0')
    dot(im, 6, 9, '#c83020')
    return im


def item_mixtape():
    im = clear()
    fill(im, 2, 4, 14, 12, '#1a1a1a'); frame(im, 2, 4, 14, 12, '#3a3a3a')
    fill(im, 3, 5, 13, 8, '#ece4cc')
    for x in range(4, 12, 2):
        dot(im, x, 6, '#2a3a8a')
    frame(im, 4, 9, 7, 11, '#6a6a6a'); frame(im, 9, 9, 12, 11, '#6a6a6a')
    return im


def item_player():
    im = clear()
    fill(im, 4, 3, 12, 14, '#5a6a7a'); frame(im, 4, 3, 12, 14, '#2a3440')
    fill(im, 5, 5, 11, 9, '#1a1a1a'); frame(im, 6, 6, 10, 8, '#6a6a6a')
    for x in range(5, 11, 2):
        dot(im, x, 11, '#2a2a2a')
    for y in range(1, 4):
        dot(im, 3, y, '#2a2a2a')
    dot(im, 2, 1, '#2a2a2a'); dot(im, 13, 2, '#2a2a2a')
    return im


def item_tape():
    im = clear()
    fill(im, 3, 2, 13, 14, '#1a1a1a'); frame(im, 3, 2, 13, 14, '#3a3a3a')
    fill(im, 4, 3, 12, 9, '#3a1a1a')
    for x in range(6, 10):
        dot(im, x, 5, '#d8d8d8')
    dot(im, 8, 4, '#f0f0f0')
    fill(im, 4, 10, 12, 13, '#e8c840')
    return im


def item_firstaid():
    im = clear()
    fill(im, 2, 4, 14, 13, '#c82a20'); frame(im, 2, 4, 14, 13, '#7a1a14')
    fill(im, 7, 6, 9, 12, '#f0ece4'); fill(im, 5, 8, 11, 10, '#f0ece4')
    fill(im, 6, 2, 10, 4, '#7a1a14')
    return im


def item_elastic():
    im = clear()
    for i in range(10):
        x, y = 3 + i, 4 + (i % 3)
        dot(im, x, y, '#1a1a1a'); dot(im, x, y + 1, '#2a2a2a')
    for x, y in ((2, 4), (13, 6)):
        frame(im, x - 1, y - 1, x + 2, y + 3, '#b0b0b0')
    for i in range(6):
        dot(im, 4 + i, 11 + (i % 2), '#1a1a1a')
    return im


def item_tie():
    im = clear()
    for i in range(12):
        x, y = 2 + i, 3 + i
        dot(im, x, y, '#4a5a6a'); dot(im, x + 1, y, '#3e4e5e')
    dot(im, 13, 14, '#2e3a46'); dot(im, 14, 14, '#2e3a46')
    return im


def item_costume():
    im = clear()
    fill(im, 2, 6, 14, 14, '#4a5a6a'); frame(im, 2, 6, 14, 14, '#2e3a46')
    fill(im, 4, 2, 11, 9, '#d8ccb0'); frame(im, 4, 2, 11, 9, '#a89c80')
    dot(im, 5, 4, '#1a1a1a'); dot(im, 6, 4, '#1a1a1a'); dot(im, 8, 5, '#1a1a1a'); dot(im, 9, 5, '#1a1a1a')
    for x in range(6, 9):
        dot(im, x, 7, '#6a5e48')
    return im


def item_plan():
    im = clear()
    fill(im, 3, 2, 13, 14, '#ece4cc'); frame(im, 3, 2, 13, 14, '#a89c80')
    for y in range(4, 13, 2):
        for x in range(5, 12 if y % 4 else 10):
            dot(im, x, y, '#2a2a3a')
    dot(im, 11, 12, '#c83020')
    return im


def item_oars():
    im = clear()
    for i in range(10):
        dot(im, 2 + i, 13 - i, '#b0905c'); dot(im, 4 + i, 13 - i, '#b0905c')
    fill(im, 11, 1, 15, 5, '#c8a870')
    return im


def item_hook():
    im = clear()
    for i in range(11):
        dot(im, 2 + i, 14 - i, '#8a6a44')
    fill(im, 12, 1, 15, 3, '#7a7c7e'); dot(im, 15, 4, '#7a7c7e')
    return im


def item_paddle():
    im = clear()
    for i in range(8):
        dot(im, 2 + i, 14 - i, '#a07a4a')
    fill(im, 9, 2, 14, 7, '#b88a54'); frame(im, 9, 2, 14, 7, '#7a5a34')
    return im


def block_paddle():
    """The paddle lying in the boat (the item's picture as a whole), and in its top corner, which the boat never shows, the blade as
    the paddle standing on the wall shows it: four wide, six high, its edge darker (0.4.651; the standing blade took the picture's
    clear top and showed one line of the lying blade, so it all but drew nothing)."""
    im = item_paddle()
    fill(im, 0, 0, 4, 6, '#b88a54'); frame(im, 0, 0, 4, 6, '#7a5a34')
    return im


BLADE = {'north': [0, 0, 4, 6], 'south': [0, 0, 4, 6], 'east': [0, 0, 1, 6], 'west': [3, 0, 4, 6], 'up': [0, 0, 4, 1], 'down': [0, 5, 4, 6]}


def item_key():
    im = clear()
    frame(im, 3, 4, 8, 9, '#b0a070'); fill(im, 8, 6, 14, 7, '#b0a070'); dot(im, 12, 8, '#b0a070'); dot(im, 13, 8, '#b0a070')
    return im


def item_envelope():
    im = clear()
    fill(im, 2, 4, 14, 12, '#d8c8a0'); frame(im, 2, 4, 14, 12, '#a8986e')
    for i in range(6):
        dot(im, 2 + i, 4 + i, '#a8986e'); dot(im, 13 - i, 4 + i, '#a8986e')
    return im


ITEMS = {'pinehook_cooler': (item_cooler, 'Cooler'), 'pinehook_camera': (item_camera, 'Camera'), 'pinehook_torch': (item_torch, 'Flashlight'),
         'pinehook_mixtape': (item_mixtape, 'Mixtape'), 'pinehook_player': (item_player, 'Portable player'), 'pinehook_tape': (item_tape, 'Rented film'),
         'pinehook_firstaid': (item_firstaid, 'First-aid bag'), 'pinehook_elastic': (item_elastic, 'Elastic strap'),
         'pinehook_tie': (item_tie, 'Coverall tie'), 'pinehook_costume': (item_costume, 'Mask and coverall'), 'pinehook_plan': (item_plan, "Casey's plan"),
         'pinehook_oars': (item_oars, 'Oars'), 'pinehook_hook': (item_hook, 'Boat hook'), 'pinehook_paddle': (item_paddle, 'Paddle'),
         'pinehook_key': (item_key, 'Small key'), 'pinehook_envelope': (item_envelope, "Len's envelope")}


def textures():
    t = {'oak': oak(), 'steel': steel(), 'canvas': canvas(), 'white': white(), 'black': black(), 'cooler': cooler(), 'tapes': tapes()}
    t.update({f'stereo_{n}': stereo(n == 1) for n in range(2)})
    t.update({f'tv_{n}': tv(n) for n in range(3)})
    t.update({f'breaker_{n}': breaker(n == 1) for n in range(2)})
    t.update({f'lamp_{n}': lamp(n) for n in range(2)})
    t.update({f'stove_{n}': stove(n) for n in range(3)})
    t.update({f'duffel_{n}': duffel(n) for n in range(2)})
    t.update({'duffel_front': duffel_front(), 'duffel_end': duffel_end(), 'costume': COSTUME.image(), 'props': props(), 'rucksack': rucksack(), 'handle': handle()})
    t.update({f'weekend_{v}': weekend(v) for v in ('front', 'end', 'top')})
    t.update({f'roll_{v}': roll(v) for v in ('front', 'end', 'top')})
    t.update({'suitcase_front': suitcase_side(False), 'suitcase_end': suitcase_side(True)})
    t.update({f'bag_{n}': bag(n == 0) for n in range(2)})
    t.update({f'kit_{n}': kit(n == 0) for n in range(2)})
    t.update({'hull': hull(), 'prints': prints(), 'blood': blood(), 'tie': tie(), 'leather': leather()})
    t.update({f'tarp_{n}': tarp(n) for n in range(2)})
    t.update({f'suitcase_{n}': suitcase(n == 1) for n in range(2)})
    t.update({f'safe_{n}': safe(n == 1) for n in range(2)})
    t.update({f'recorder_{n}': recorder(n == 1) for n in range(2)})
    t.update({f'junction_{n}': junction(n) for n in range(4)})
    t.update({f'flood_{n}': flood(n == 1) for n in range(2)})
    t['flood_body'] = flood_body()
    t.update({'safe_2': safe_empty(), 'timber': timber(), 'gate': gate(), 'rope': rope()})
    t.update({f'rack_{n}': rack(n) for n in range(4)})
    t.update({'paddle': block_paddle(), 'oars_top': item_oars()})
    out = {f'block/pinehook/{k}.png': v for k, v in t.items()}
    out.update({f'item/{k}.png': f() for k, (f, _) in ITEMS.items()})
    return out


def model(elements, textures, particle, render='cutout'):
    return {'ambientocclusion': True, 'render_type': 'minecraft:' + render, 'textures': {**{k: P + v for k, v in textures.items()}, 'particle': P + particle}, 'elements': elements}


FACES = ('north', 'south', 'east', 'west', 'up', 'down')


def front(face_key, side='o'):
    return {'north': face_key, 'south': side, 'east': side, 'west': side, 'up': side, 'down': side}


def fitting_models():
    m = {}
    for n in range(2):
        m[f'stereo_{n}'] = model([element([1, 0, 3], [15, 10, 13], front('f', 'b'))], {'f': f'stereo_{n}', 'b': 'black'}, 'black')
        m[f'breaker_{n}'] = model([element([4, 2, 13], [12, 14, 16], front('f', 's'))], {'f': f'breaker_{n}', 's': 'steel'}, 'steel')
        m[f'lamp_{n}'] = model([element([5, 9, 5], [11, 13, 11], {'all': 'g'}), element([7.5, 13, 7.5], [8.5, 16, 8.5], {'all': 'c'})], {'g': f'lamp_{n}', 'c': 'black'}, f'lamp_{n}')
        sack = [element([3, 0, 5], [13, 5, 13], {'all': 'c'}), element([4, 5, 6], [12, 6, 12], {'all': 'c'}), element([5, 6, 7], [11, 7, 11], {'all': 'c'}),
                element([4, 0.5, 4], [12, 4.5, 5], {'all': 'c', 'north': 'm'}, uv={'north': [0, 9, 8, 13]})]
        # The elastic hangs out of its mouth and over the needles, a hook at either end.
        band = {'up': [4, 0, 5, 7], 'north': [4, 0, 5, 1], 'south': [4, 0, 5, 1], 'east': [4, 0, 11, 1], 'west': [4, 0, 11, 1], 'down': [4, 0, 5, 7]}
        hook = {k: [0, 0, 2, 1] for k in band}
        if n == 0:
            sack += [element([6, 0, 0], [7, 0.5, 4], {'all': 'm'}, uv=band), element([9, 0, 1], [10, 0.5, 4], {'all': 'm'}, uv=band), element([6, 2, 3.75], [10, 3, 4], {'all': 'm'}, uv={k: [4, 0, 8, 1] for k in band}),
                     element([5.5, 0, -0.5], [7.5, 0.75, 0], {'all': 'm'}, uv=hook), element([8.5, 0, 0.5], [10.5, 0.75, 1], {'all': 'm'}, uv=hook)]
        m[f'bag_{n}'] = model(sack, {'c': 'rucksack', 'm': f'bag_{n}'}, 'rucksack')
        m[f'kit_{n}'] = model([element([3, 3, 13], [13, 13, 16], front('f', 'w'))], {'f': f'kit_{n}', 'w': 'white'}, 'white')
    for n in range(3):
        m[f'tv_{n}'] = model([element([1, 0, 2], [15, 14, 14], front('f', 'o'))], {'f': f'tv_{n}', 'o': 'oak'}, 'oak')
        m[f'stove_{n}'] = model([element([0, 0, 0], [16, 15, 16], {'north': 'w', 'south': 'w', 'east': 'w', 'west': 'w', 'down': 'w', 'up': 't'})], {'w': 'white', 't': f'stove_{n}'}, 'white')
        cloth, parts = {'north': 'f', 'south': 'f', 'east': 'e', 'west': 'e', 'down': 'c', 'up': 't'}, {'f': 'duffel_front', 'e': 'duffel_end', 'c': 'canvas', 't': 'duffel_0', 'i': 'duffel_1', 's': 'costume', 'p': 'props'}
        if n == 0:
            post = {k: [4, 10, 5, 11] if k in ('north', 'south') else [4, 10, 6, 11] if k in ('east', 'west') else [4, 10, 5, 12] for k in FACES}
            kit_bag = [element([2, 0, 4], [14, 5, 12], cloth), element([2.5, 5, 5], [13.5, 6, 11], cloth), element([4, 6, 7], [5, 7, 9], {'all': 'f'}, uv=post),
                       element([10, 6, 7], [11, 7, 9], {'all': 'f'}, uv=post),
                       element([4, 7, 7], [11, 7.5, 9], {'all': 't'}, uv={k: [4, 0, 11, 2] if k in ('up', 'down') else [4, 1, 11, 1.5] if k in ('north', 'south') else [4, 1, 6, 1.5] for k in FACES})]
            parts = {k: parts[k] for k in 'fect'}
        else:
            kit_bag = [element([2, 0, 4], [14, 5.5, 5], cloth), element([2, 0, 11], [14, 5.5, 12], cloth), element([2, 0, 5], [3, 5.5, 11], cloth), element([13, 0, 5], [14, 5.5, 11], cloth),
                       element([3, 0, 5], [13, 2, 11], {'up': 'i', 'down': 'c'}),
                       element([9.75, 2, 5.5], [10.75, 2.5, 10.5], {'all': 'p'}, uv={'up': [2, 1, 4, 16], 'east': [1, 1, 16, 2], 'west': [1, 1, 16, 2], 'north': [2, 2, 4, 3], 'south': [2, 13, 4, 14]}),
                       element([11.25, 2, 6], [12.5, 3.25, 9.5], {'all': 'p'}, uv={'up': [9, 0, 12, 16], 'east': [9, 0, 12, 16], 'west': [9, 0, 12, 16], 'north': [9, 0, 12, 3], 'south': [9, 13, 12, 16]},
                               rotation={'east': 90, 'west': 270})]
            if n == 1:
                kit_bag += [part(COSTUME, [3.5, 2, 5.5], [9, 4.5, 10.5], 'folds', up='cloth', down='cloth'),
                            part(COSTUME, [4.5, 4.5, 6], [7.5, 5, 10], 'edge', up='!mask', down='mask')]
            else:
                parts.pop('s')
        m[f'duffel_{n}'] = model(kit_bag, parts, 'canvas')
    hull_faces = {'all': 'h'}
    bow = [element([2, 6, 2], [14, 7, 16], hull_faces), element([1, 6, 2], [2, 12, 16], hull_faces), element([14, 6, 2], [15, 12, 16], hull_faces),
           element([3, 6, 0], [13, 12, 2], hull_faces), element([2, 9, 10], [14, 10, 12], hull_faces)]
    m['boat_bow_0'] = model(bow, {'h': 'hull'}, 'hull')
    stern = [element([2, 6, 0], [14, 7, 14], hull_faces), element([1, 6, 0], [2, 12, 14], hull_faces), element([14, 6, 0], [15, 12, 14], hull_faces),
             element([1, 6, 14], [15, 12, 15], hull_faces), element([2, 9, 9], [14, 10, 11], hull_faces)]
    m['boat_stern_0'] = model(stern, {'h': 'hull'}, 'hull')
    m['boat_stern_1'] = model(stern + [element([3, 7, 1], [13, 11, 8], {'all': 't'})], {'h': 'hull', 't': 'tarp_0'}, 'hull')
    m['boat_stern_2'] = model(stern + [element([3, 7, 1], [13, 8, 8], {'all': 'h', 'up': 't'})], {'h': 'hull', 't': 'tarp_1'}, 'hull')
    m['boat_stern_3'] = model(stern + [element([3, 7, 1], [13, 7.5, 8], {'all': 'h', 'up': 't'})], {'h': 'hull', 't': 'tarp_0'}, 'hull')
    m['prints_0'] = model([element([0, 0, 0], [16, 0.25, 16], {'up': 'p', 'down': 'p'})], {'p': 'prints'}, 'prints')
    m['blood_0'] = model([element([0, 0, 0], [16, 0.25, 16], {'up': 'p', 'down': 'p'})], {'p': 'blood'}, 'blood')
    m['tie_0'] = model([element([2, 0, 3], [14, 0.5, 13], {'up': 'p', 'down': 'p'})], {'p': 'tie'}, 'tie')
    for n in range(2):
        case = {'north': 'f', 'south': 'l', 'east': 'e', 'west': 'e', 'down': 'l'}
        grip = [element([6, 2.5, 3], [10, 3.5, 3.5], {'all': 'l'}), element([6, 2.5, 3.5], [7, 3.5, 4], {'all': 'l'}), element([9, 2.5, 3.5], [10, 3.5, 4], {'all': 'l'})]
        if n == 0:
            m['suitcase_0'] = model([element([1, 0, 4], [15, 8, 12], {**case, 'up': 't'})] + grip, {'l': 'leather', 'f': 'suitcase_front', 'e': 'suitcase_end', 't': 'suitcase_0'}, 'leather')
        else:
            # Open: the tray with its lining, and the lid standing up behind it.
            m['suitcase_1'] = model([element([1, 0, 4], [15, 4, 5], {**case, 'south': 'n', 'up': 'l'}), element([1, 0, 11], [15, 4, 12], {**case, 'north': 'n', 'up': 'l'}),
                                     element([1, 0, 5], [2, 4, 11], {**case, 'east': 'n', 'up': 'l'}), element([14, 0, 5], [15, 4, 11], {**case, 'west': 'n', 'up': 'l'}),
                                     element([2, 0, 5], [14, 1, 11], {'up': 'n', 'down': 'l'}), element([1, 4, 11], [15, 12, 12], {'north': 'n', 'south': 't', 'east': 'l', 'west': 'l', 'up': 'l', 'down': 'l'},
                                                                                                        uv={'south': [1, 4, 15, 12]}),
                                     element([1, 4, 8], [2, 12, 11], {'all': 'l'}), element([14, 4, 8], [15, 12, 11], {'all': 'l'}), element([2, 11, 8], [14, 12, 11], {'all': 'l'})] + grip,
                                    {'l': 'leather', 'f': 'suitcase_front', 'e': 'suitcase_end', 'n': 'suitcase_1', 't': 'suitcase_0'}, 'leather')
        m[f'safe_{n}'] = model([element([1, 0, 1], [15, 16, 15], front('f', 'd'))], {'f': f'safe_{n}', 'd': 'black'}, 'black')
        m[f'recorder_{n}'] = model([element([4, 0, 5], [12, 4, 11], {'north': 'd', 'south': 'd', 'east': 'd', 'west': 'd', 'down': 'd', 'up': 't'})], {'d': 'black', 't': f'recorder_{n}'}, 'black')
    m['safe_2'] = model([element([1, 0, 1], [15, 16, 15], front('f', 'd'))], {'f': 'safe_2', 'd': 'black'}, 'black')
    m['boat_bow_1'] = model(bow + [element([3, 10, 4], [4, 11, 16], {'all': 't'}), element([12, 10, 4], [13, 11, 16], {'all': 't'})], {'h': 'hull', 't': 'timber'}, 'hull')
    m['boat_bow_2'] = model(bow + [element([5, 7, 4], [11, 7.5, 15], {'all': 'h', 'up': 'p'})], {'h': 'hull', 'p': 'paddle'}, 'hull')
    # The owner: "water sucking the boat in lol". The hull sat below the lake's surface in a dry cell. It now floats: its bottom just under
    # the waterline and its gunwales standing clear, in a cell that holds the lake's water round it.
    # The hull's elements are shared between the boat's models: each is lifted once (0.4.811: lifted once per model, the stern rose
    # 24 and past the top of what a model may hold, and the game drew the boat as missing).
    lifted = set()
    for k, v in m.items():
        if k.startswith('boat_'):
            for e in v['elements']:
                if id(e) not in lifted:
                    lifted.add(id(e))
                    e['from'][1] += 6
                    e['to'][1] += 6
    for k, v in m.items():
        for e in v['elements']:
            assert all(-16 <= c <= 32 for c in e['from'] + e['to']), (k, e)
    m['brace_0'] = model([element([7, 0, 12], [9, 16, 14], {'all': 't'})], {'t': 'timber'}, 'timber')
    m['brace_1'] = model([element([0, 6, 0], [16, 10, 3], {'all': 't'}), element([-6, 6, 0], [0, 10, 3], {'all': 't'}), element([16, 6, 0], [22, 10, 3], {'all': 't'})], {'t': 'timber'}, 'timber')
    m['gate_0'] = model([element([0, 0, 6], [16, 16, 10], {'all': 'g'})], {'g': 'gate'}, 'gate')
    for n in range(2):
        cleat = [element([6, 0, 6], [10, 8, 10], {'all': 't'}), element([4, 8, 7], [12, 10, 9], {'all': 't'})]
        # The line's sides lie on the rope's full row; left to the game they fell on a clear row and drew nothing (0.4.656).
        m[f'release_{n}'] = model(cleat + ([element([0, 9, 7.5], [8, 9.5, 8.5], {'up': 'r', 'down': 'r', 'north': 'r', 'south': 'r'},
                                                          uv={'north': [8, 8, 16, 8.5], 'south': [0, 8, 8, 8.5]})] if n == 0 else []), {'t': 'timber', 'r': 'rope'}, 'timber')
    for n in range(4):
        m[f'rack_{n}'] = model([element([0, 2, 13], [16, 14, 16], front('f', 'o'))], {'f': f'rack_{n}', 'o': 'oak'}, 'oak')
    m['paddle_0'] = model([element([7, 0, 12], [9, 10, 14], {'all': 't'}), element([6, 10, 12.5], [10, 16, 13.5], {'all': 'p'}, BLADE)], {'t': 'timber', 'p': 'paddle'}, 'timber')
    for n in range(4):
        m[f'junction_{n}'] = model([element([3, 2, 12], [13, 14, 16], front('f', 's'))], {'f': f'junction_{n}', 's': 'steel'}, 'steel')
    for n in range(2):
        # The lamp on a stem and a yoke down to the post or the bracket it stands on, not floating over it.
        m[f'flood_{n}'] = model([element([4, 5, 7], [12, 13, 13], front('f', 'b')), element([5, 6, 13], [11, 12, 15], {'all': 'b'}),
                                 element([3, 7, 9], [4, 11, 11], {'all': 'b'}), element([12, 7, 9], [13, 11, 11], {'all': 'b'}),
                                 element([3, 3, 9], [13, 4, 11], {'all': 'b'}), element([3, 4, 9], [4, 7, 11], {'all': 'b'}), element([12, 4, 9], [13, 7, 11], {'all': 'b'}),
                                 element([7, 0, 9], [9, 3, 11], {'all': 'b'})], {'f': f'flood_{n}', 'b': 'flood_body'}, 'flood_body')
        # 0.4.827: the one over the back step, bolted to the cabin's wall by its back.
        m[f'flood_wall_{n}'] = model([element([4, 5, 7], [12, 13, 13], front('f', 'b')), element([5, 6, 13], [11, 12, 15], {'all': 'b'}),
                                      element([4, 5, 15], [12, 13, 16], {'all': 'b'})], {'f': f'flood_{n}', 'b': 'flood_body'}, 'flood_body')
    m['luggage_0'] = model([element([1, 0, 4], [15, 7, 12], {'north': 'f', 'south': 'f', 'east': 'e', 'west': 'e', 'down': 'h', 'up': 't'}),
                            element([2, 7, 5], [14, 9, 11], {'north': 'f', 'south': 'f', 'east': 'e', 'west': 'e', 'up': 't'}),
                            element([4, 9, 7.5], [5, 11, 8.5], {'all': 'h'}), element([11, 9, 7.5], [12, 11, 8.5], {'all': 'h'}), element([4, 11, 7.5], [12, 12, 8.5], {'all': 'h'})],
                           {'f': 'weekend_front', 'e': 'weekend_end', 't': 'weekend_top', 'h': 'handle'}, 'weekend_front')
    quilt = {'north': 'f', 'south': 'f', 'east': 'e', 'west': 'e', 'up': 't', 'down': 't'}
    m['luggage_1'] = model([element([1, 1, 5], [15, 6, 12], quilt), element([1.05, 0, 6], [14.95, 7, 11], quilt)], {'f': 'roll_front', 'e': 'roll_end', 't': 'roll_top'}, 'roll_front')
    m['cooler_0'] = model([element([1, 0, 3], [15, 11, 13], {'all': 'c'})], {'c': 'cooler'}, 'cooler')
    m['tapes_0'] = model([element([0, 0, 9], [16, 16, 16], front('f', 'o'))], {'f': 'tapes', 'o': 'oak'}, 'oak')
    return m


KINDS = ['stereo', 'tv', 'breaker', 'lamp', 'stove', 'duffel', 'bag', 'cooler', 'tapes', 'kit', 'boat_bow', 'boat_stern', 'prints', 'blood', 'tie', 'suitcase', 'safe', 'recorder', 'junction', 'flood', 'brace', 'gate', 'release', 'rack', 'paddle', 'flood_wall', 'luggage']
STAGES = {'stereo': 2, 'tv': 3, 'breaker': 2, 'lamp': 2, 'stove': 3, 'duffel': 3, 'bag': 2, 'cooler': 1, 'tapes': 1, 'kit': 2,
          'boat_bow': 3, 'boat_stern': 4, 'prints': 1, 'blood': 1, 'tie': 1, 'suitcase': 2, 'safe': 3, 'recorder': 2, 'junction': 4, 'flood': 2,
          'brace': 2, 'gate': 1, 'release': 2, 'rack': 4, 'paddle': 1, 'flood_wall': 2, 'luggage': 2}
FACING_Y = {'north': 0, 'east': 90, 'south': 180, 'west': 270}


def files():
    out = {f'models/block/pinehook/{k}.json': v for k, v in fitting_models().items()}
    variants = {}
    for kind in KINDS:
        for facing, y in FACING_Y.items():
            for stage in range(4):
                drawn = stage if stage < STAGES[kind] else STAGES[kind] - 1
                v = {'model': NS + f'block/pinehook/{kind}_{drawn}'}
                if y:
                    v['y'] = y
                variants[f'facing={facing},kind={kind},stage={stage}'] = v
    out['blockstates/pinehook_fitting.json'] = {'variants': variants}
    for item in ITEMS:
        out[f'models/item/{item}.json'] = {'parent': 'minecraft:item/generated', 'textures': {'layer0': NS + f'item/{item}'}}
    return out


NAMES = {'block.the_oldest_house.pinehook_fitting': 'Cabin Fittings', **{f'item.the_oldest_house.{k}': n for k, (_, n) in ITEMS.items()}}


def main():
    check = argparse.ArgumentParser(); check.add_argument('--check', action='store_true'); check = check.parse_args().check
    images, data = textures(), files()
    models = fitting_models()
    for kind in KINDS:
        for stage in range(STAGES[kind]):
            assert f'{kind}_{stage}' in models, (kind, stage)
    for key, obj in models.items():
        for tex in obj['textures'].values():
            assert f'block/pinehook/{tex.split("pinehook/")[1]}.png' in images, (key, tex)
    for rel, im in images.items():
        assert im.size == (16, 16), rel
        path = A / 'textures' / rel
        if check:
            with Image.open(path) as actual:
                assert actual.convert('RGBA').tobytes() == im.tobytes(), rel
        else:
            path.parent.mkdir(parents=True, exist_ok=True); im.save(path, optimize=True)
    for n in (1, 2):
        strip = flick(n); path = A / f'textures/movie/pinehook_film_{n}.png'
        assert strip.size == (SCREEN[0], SCREEN[1] * FLICK)
        if check:
            with Image.open(path) as actual:
                assert actual.convert('RGBA').tobytes() == strip.tobytes(), path
        else:
            path.parent.mkdir(parents=True, exist_ok=True); strip.save(path, optimize=True)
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
    print(('Verified' if check else 'Drew') + f' the cabin at Pinehook: {len(images)} textures, {len(data)} models and states.')


if __name__ == '__main__':
    main()

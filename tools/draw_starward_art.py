"""Starward (0.4.813): the course's own surfaces, so it reads as a course of its own and not as Tether's hull laid out again.

16x16 textures in vanilla's manner, from small palettes with per-pixel noise and fixed seeds, in the station's technique (the helpers
are tools/draw_tether_art.py's) but drawn for the course alone, in a palette of its own: a graphite hull with teal course markings and
amber lights, where Tether is white plate and orange.

- the bent girder: an I-beam's flange on top with its rivet row and a crease where it bent, its web with lightening holes on the sides,
  its section at the ends;
- the drifting wreckage, three ways: scorched, buckled hull with blistered paint, a torn edge and a stub of cable;
- the solar panels, a panel two blocks by two (cells, bus bars, one cracked cell), with its edge and the strut beneath;
- deck grating three ways, the four checkpoint decks with their numbers in a painted ring, and the finish band;
- the checkpoint beacon, a deck light behind a cage grille that blinks (two frames);
- the launch plates of the ledge and the stepping plates, with chevrons pointing up the course;
- the dock: its inside wall two by two, plain and with the course map stenciled on it; its floor mat two by two, and the row with the
  start line; its ceiling two by two with its lights; its hull outside two by two; the suit locker; the course card; the start light
  over the hatch; the course's name; the mast on its roof;
- the finish bulkhead's panels, two by two.

Simple blocks (TetherRegistry.STARWARD_MATERIAL_NAMES) get their models and states here; the dock's kinds of the station block
(TetherBlock.Kind SUIT_LOCKER, DOCK_*, COURSE_CARD, START_LIGHT, DOCK_MAST, DOCK_SIGN) get their models here and their states from
tools/draw_tether_art.py, which also runs this tool. --check verifies everything.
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
from draw_tether_art import (PIECES, MIRROR, VFLIP, put_px, piece_of, canvas, rect, box, seg, tint, stencil, text_width,
                             piece_name, clear)

ROOT = Path(__file__).resolve().parents[1]
A = ROOT / 'src/main/resources/assets/the_oldest_house'
NS = 'the_oldest_house:'
P = NS + 'block/starward/'

HULL = ['#4c525a', '#485056', '#50565e']
SEAM = '#2a2e34'
LIT = '#646a72'
SHADE = '#3a3f46'
BOLT = '#868c94'
TEAL = '#3cc0b0'
TEAL_DARK = '#2a8a80'
AMBER = '#e8a23a'
SAGE = ['#b8c4be', '#b2beb8', '#bec9c3']
GRATE = ['#3a3e44', '#363a40', '#3e4248']
BRONZE = ['#7a6a4e', '#74644a', '#806f52']


def pieces(whole):
    return {piece: piece_of(whole, piece) for piece in PIECES}


# ------------------------------------------------------------------------------------------------ the course

def girder_top():
    """The girder's top: the I-beam's flange, its rivet row down the middle, its edges worn bright, and the crease where it bent."""
    im = noisy(BRONZE, 9301)
    for y in range(16):
        dot(im, 0, y, '#a8987a'); dot(im, 15, y, '#a8987a'); dot(im, 1, y, '#8a7a5c'); dot(im, 14, y, '#5e5038')
        if y % 3 == 1:
            dot(im, 7, y, '#b4a482'); dot(im, 8, y + 1, '#4e4230')
    for x in range(2, 14):
        dot(im, x, 9 + (x > 7), '#5e5038'); dot(im, x, 8 + (x > 7), '#958566')
    return im


def girder_side():
    """Its side: the web between the two flanges, with round lightening holes punched through it, dark behind."""
    im = noisy(BRONZE, 9302)
    for x in range(16):
        for y in (0, 1, 2):
            dot(im, x, y, '#958566' if y == 0 else '#8a7a5c')
        for y in (13, 14, 15):
            dot(im, x, y, '#6a5a40' if y == 13 else '#74644a')
        dot(im, x, 3, '#4e4230'); dot(im, x, 12, '#4e4230')
    for cx in (3.5, 11.5):
        for y in range(16):
            for x in range(16):
                d = math.hypot(x - cx, y - 7.5)
                if d < 2.6:
                    dot(im, x, y, '#14161a')
                elif d < 3.4:
                    dot(im, x, y, '#958566' if y < 7.5 else '#5e5038')
    return im


def girder_end():
    """Its end: the I-beam's section, the flanges and the web bright where they were cut, dark between."""
    im = noisy(['#1c1e22', '#1a1c20', '#202226'], 9303)
    for x in range(16):
        for y in (0, 1, 2, 13, 14, 15):
            dot(im, x, y, '#b4a482' if y in (0, 15) else '#958566')
    for y in range(3, 13):
        for x in (6, 7, 8, 9):
            dot(im, x, y, '#a8987a' if x in (7, 8) else '#8a7a5c')
    return im


def wreckage(i):
    """A pad of drifting wreckage: hull scorched and buckled, its paint blistered, rivet holes torn open; one with a honeycomb core
    showing, one with a fragment of its painted stripe left."""
    rnd = random.Random(9310 + i)
    im = noisy(['#3e3a36', '#3a3632', '#423e3a', '#2e2c2a'], 9310 + i)
    for _ in range(18):                                     # blisters in what is left of the paint
        x, y = rnd.randint(1, 14), rnd.randint(1, 14)
        dot(im, x, y, '#6a645c'); dot(im, x + 1, y + 1, '#262422')
    for _ in range(4):                                      # rivet holes, torn
        x, y = rnd.randint(2, 13), rnd.randint(2, 13)
        dot(im, x, y, '#0e0e10'); dot(im, x + 1, y, '#5a5650')
    for k in range(16):                                     # a buckle across it
        y = 5 + i * 2 + round(1.5 * math.sin(k / 2.5 + i))
        dot(im, k, y, '#58524a'); dot(im, k, y + 1, '#201e1c')
    if i == 2:
        for y in range(9, 14):
            for x in range(3, 9):
                dot(im, x, y, '#a89a6a' if (x + (y % 2)) % 2 else '#6a5e40')
        frame(im, 3, 9, 9, 14, '#262422')
    if i == 3:
        for x in range(0, 9):
            dot(im, x, 12, TEAL_DARK); dot(im, x, 13, TEAL_DARK)
        for x in (9, 10):
            dot(im, x, 12, '#5a5650')
    return im


def wreckage_side(i):
    """Its torn edge: a few pixels of plate along the top, ragged below, with a stub of cable hanging out of the tear."""
    rnd = random.Random(9320 + i)
    im = noisy(['#2a2826', '#262422', '#2e2c2a'], 9320 + i)
    depth = [rnd.randint(4, 8) for _ in range(16)]
    for x in range(16):
        for y in range(depth[x]):
            dot(im, x, y, '#4a4640' if y else '#6a645c')
        dot(im, x, depth[x], '#7a7268')                    # the torn lip, bright
    cx = 4 + i * 3
    for y in range(depth[cx], depth[cx] + 6):
        dot(im, cx, y, '#d86a1e' if y % 2 else '#e8e4d8')
    dot(im, cx + 1, depth[cx] + 6, '#b8b0a0')
    return im


def wreckage_under():
    im = noisy(['#242220', '#201e1c', '#282624'], 9324)
    for y in range(0, 16, 5):
        line(im, 0, y, 15, y, '#3a3632')
    return im


def solar_panel():
    """A solar panel two blocks by two: cells in a grid, the bus bars between them bright, its frame, and one cell cracked."""
    im = canvas(32, 32, ['#1a2a5a', '#182858', '#1c2c5e'], 9330)
    rnd = random.Random(9331)
    for y in range(32):
        for x in range(32):
            if x % 5 == 0 or y % 5 == 0:
                put_px(im, x, y, '#b8c0c8' if (x % 5 == 0) != (y % 5 == 0) else '#d8e0e8')
            elif (x % 5, y % 5) in ((1, 1), (2, 1)):
                put_px(im, x, y, '#3a4c84')                # light caught on each cell
    for x, y in ((21, 11), (22, 12), (23, 12), (22, 13), (24, 13), (21, 14)):
        put_px(im, x, y, '#e0e8f0')                        # the cracked cell
    for k in range(32):
        for x, y in ((k, 0), (k, 31), (0, k), (31, k)):
            put_px(im, x, y, '#8a9098')
    return im


def solar_edge():
    im = noisy(['#22262c', '#1e2228', '#262a30'], 9332)
    for x in range(16):
        dot(im, x, 0, '#c0c8d0'); dot(im, x, 1, '#8a9098'); dot(im, x, 2, '#1a2a5a')
    for y in range(3, 16):                                  # the strut beneath it
        dot(im, 7, y, '#7e858c'); dot(im, 8, y, '#5a6068')
    return im


def solar_back():
    im = noisy(['#2e3238', '#2a2e34', '#32363c'], 9333)
    for k in range(16):
        dot(im, 7, k, '#7e858c'); dot(im, 8, k, '#5a6068'); dot(im, k, 7, '#7e858c'); dot(im, k, 8, '#5a6068')
    return im


def grate(i):
    """Deck grating: a diamond mesh, dark beneath; plain, with a bolted access plate, and scuffed by landings."""
    im = noisy(GRATE, 9340 + i)
    for y in range(16):
        for x in range(16):
            if (x + y) % 4 == 0 or (x - y) % 4 == 0:
                dot(im, x, y, '#5a6068')
            elif (x + y) % 4 == 2 and (x - y) % 4 == 2:
                dot(im, x, y, '#16181c')
    frame(im, 0, 0, 16, 16, SEAM)
    if i == 2:
        fill(im, 9, 9, 15, 15, '#4c525a'); frame(im, 9, 9, 15, 15, SEAM)
        for x, y in ((10, 10), (13, 10), (10, 13), (13, 13)):
            dot(im, x, y, BOLT)
    if i == 3:
        rnd = random.Random(9344)
        for _ in range(14):
            x, y = rnd.randint(2, 13), rnd.randint(2, 13)
            tint(im, x, y, 26)
    return im


DIGIT2 = {d: rows for d, rows in {'1': ['010', '110', '010', '010', '111'], '2': ['111', '001', '111', '100', '111'],
                                   '3': ['111', '001', '011', '001', '111'], '4': ['101', '101', '111', '001', '001']}.items()}


def checkpoint(n):
    """A checkpoint's deck: the grating with a ring painted on it and the checkpoint's number, big, inside the ring."""
    im = grate(1 + n % 3)
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5)
            if 6 < d < 7.4:
                dot(im, x, y, TEAL)
            elif d <= 6:
                tint(im, x, y, -8)
    for j, row in enumerate(DIGIT2[str(n)]):
        for i, bit in enumerate(row):
            if bit == '1':
                fill(im, 5 + i * 2, 3 + j * 2, 7 + i * 2, 5 + j * 2, '#e8f4f0')
    return im


def finish_band():
    """The finish line, painted across the deck: a checker, worn where boots land."""
    im = clear()
    rnd = random.Random(9350)
    for y in range(16):
        for x in range(16):
            light = ((x // 4) + (y // 4)) % 2 == 0
            im.putpixel((x, y), shade('#e8e8e0' if light else '#202326', rnd.randint(-5, 5)))
    for _ in range(8):
        tint(im, rnd.randint(1, 14), rnd.randint(1, 14), -30)
    return im


def beacon():
    """A checkpoint beacon, two frames: a deck light behind its cage grille, bright, then dim."""
    im = Image.new('RGBA', (16, 32))
    for f, (core, glow) in enumerate((('#fff4d0', AMBER), ('#c8902e', '#8a5a1e'))):
        for y in range(16):
            for x in range(16):
                d = math.hypot(x - 7.5, y - 7.5)
                c = core if d < 3 else glow if d < 6.5 else '#2a2e34'
                im.putpixel((x, y + 16 * f), shade(c, 0))
        for k in range(16):
            for x, y in ((k, 0), (k, 15), (0, k), (15, k)):
                im.putpixel((x, y + 16 * f), shade('#5a6068', 0))
            if k % 4 == 0 and 0 < k < 15:
                for t in range(1, 15):
                    im.putpixel((k, t + 16 * f), shade('#3a3f46', 0))       # the cage's bars
                    im.putpixel((t, k + 16 * f), shade('#3a3f46', 0))
    return im


def launch(i):
    """The ledge and the stepping plates: graphite plate with launch chevrons painted pointing up the course (north), a rail groove
    either side, or plain with its bolts."""
    im = noisy(HULL, 9360 + i)
    frame(im, 0, 0, 16, 16, SEAM)
    for y in range(1, 15):
        dot(im, 1, y, LIT); dot(im, 14, y, SHADE)
    if i in (1, 2):
        for k, y0 in enumerate((3, 9)):
            if i == 2 and k == 1:
                continue
            for d in range(5):
                dot(im, 7 - d, y0 + d, TEAL); dot(im, 8 + d, y0 + d, TEAL)
                dot(im, 7 - d, y0 + d + 1, TEAL_DARK); dot(im, 8 + d, y0 + d + 1, TEAL_DARK)
    if i == 2:
        for y in range(1, 15):
            dot(im, 3, y, '#26292e'); dot(im, 12, y, '#26292e')
    if i == 3:
        for x, y in ((3, 3), (12, 3), (3, 12), (12, 12), (7, 7)):
            dot(im, x, y, BOLT); dot(im, x + 1, y + 1, SHADE)
    return im


def deck_side():
    im = noisy(HULL, 9365)
    for x in range(16):
        dot(im, x, 0, LIT); dot(im, x, 1, SEAM); dot(im, x, 15, SEAM)
    for x in range(0, 16, 4):
        dot(im, x + 1, 2, AMBER); dot(im, x + 2, 2, AMBER)
    return im


def graphite_plate(seed, mark=None):
    """A graphite plate two by two: its seams, lit and shaded edges and bolts; mark: stenciled on it."""
    im = canvas(32, 32, HULL, seed)
    for i in range(32):
        for x, y in ((i, 0), (i, 31), (0, i), (31, i)):
            put_px(im, x, y, SEAM)
        put_px(im, i, 1, LIT); put_px(im, 1, i, LIT); put_px(im, i, 30, SHADE); put_px(im, 30, i, SHADE)
    for k in (4, 27):
        for x, y in ((k, 4), (k, 27)):
            put_px(im, x, y, BOLT); put_px(im, x + 1, y + 1, SHADE)
    if mark:
        mark(im)
    return im


def dock_hull():
    def mark(im):
        for k in range(8):                                 # a teal course stripe across the plate, low
            for x in range(2, 30):
                if k < 3:
                    put_px(im, x, 21 + k, TEAL if k < 2 else TEAL_DARK)
        stencil(im, 4, 8, 'S1', '#9aa2aa')
    return graphite_plate(9370, mark)


def finish_bulkhead():
    def mark(im):
        for i in range(2, 30):                             # a raised brace corner to corner, both ways
            for x, y in ((i, i), (31 - i, i)):
                put_px(im, x, y, LIT); put_px(im, x + 1, y, SHADE)
        for x in range(2, 30):
            for y in (28, 29):
                put_px(im, x, y, AMBER if ((x + y) // 3) % 2 else '#1e2024')
    return graphite_plate(9372, mark)


# ------------------------------------------------------------------------------------------------ the dock's inside

def dock_wall(course_map):
    """The dock's inside wall, two by two: a pale panel in its frame, a teal stripe at hand height, its fasteners; with course_map, the
    course stenciled on it from the dock to the finish: a dotted path, four numbered rings, and the finish's square."""
    im = canvas(32, 32, SAGE, 9380 + course_map)
    for i in range(32):
        for x, y in ((i, 0), (i, 31), (0, i), (31, i)):
            put_px(im, x, y, '#8a9690')
    for x in range(1, 31):
        put_px(im, x, 20, TEAL); put_px(im, x, 21, TEAL_DARK)
    for x, y in ((3, 3), (28, 3), (3, 28), (28, 28)):
        put_px(im, x, y, '#7a8680')
    if course_map:
        rect(im, 4, 2, 28, 19, '#d4ddd8'); box(im, 4, 2, 28, 19, '#7a8680')
        path = [(7, 17), (9, 14), (12, 13), (14, 10), (18, 9), (21, 7), (24, 5)]
        for (x0, y0), (x1, y1) in zip(path, path[1:]):
            n = max(abs(x1 - x0), abs(y1 - y0))
            for k in range(0, n + 1, 2):
                put_px(im, round(x0 + (x1 - x0) * k / n), round(y0 + (y1 - y0) * k / n), TEAL_DARK)
        for x, y in path[1:5]:
            box(im, x - 1, y - 1, x + 2, y + 2, TEAL)
        rect(im, 23, 3, 27, 6, '#202326'); put_px(im, 24, 3, '#e8e8e0'); put_px(im, 26, 3, '#e8e8e0'); put_px(im, 25, 4, '#e8e8e0')
        rect(im, 6, 16, 9, 18, AMBER)                      # here, the dock
    else:
        for y in range(6, 12, 2):                          # a vent
            for x in range(20, 28):
                put_px(im, x, y, '#8a9690')
    return im


def dock_floor():
    """The dock's floor, two by two: a rubber mat with raised studs, its seams, and the scuffs of boots by the hatch."""
    im = canvas(32, 32, ['#34383e', '#30343a', '#383c42'], 9384)
    for y in range(2, 32, 4):
        for x in range(2 + (y // 4) % 2 * 2, 32, 4):
            put_px(im, x, y, '#626870'); put_px(im, x + 1, y, '#50565e'); put_px(im, x + 1, y + 1, '#1e2024')
    for i in range(32):
        put_px(im, i, 0, '#1e2024'); put_px(im, 0, i, '#1e2024')
    return im


def dock_start():
    """The row of floor at the hatch: the mat with the start line painted across it, and arrows pointing out of the hatch (north)."""
    im = noisy(['#34383e', '#30343a', '#383c42'], 9385)
    frame(im, 0, 0, 16, 16, '#1e2024')
    for x in range(16):
        for y in (3, 4, 5):
            dot(im, x, y, AMBER if y < 5 else '#a8701e')
    for x0 in (3, 11):
        for d in range(3):
            dot(im, x0 - d, 9 + d, TEAL); dot(im, x0 + d, 9 + d, TEAL)
    return im


def dock_ceiling():
    """The dock's ceiling, two by two: panels with a round light port in each and the seams crossing."""
    im = canvas(32, 32, ['#c8d2cc', '#c2ccc6', '#ced8d2'], 9386)
    for i in range(32):
        for x, y in ((i, 0), (i, 31), (0, i), (31, i), (i, 15), (15, i)):
            put_px(im, x, y, '#8a9690')
    for cx, cy in ((7.5, 7.5), (23.5, 23.5)):
        for y in range(32):
            for x in range(32):
                d = math.hypot(x - cx, y - cy)
                if d < 2.6:
                    put_px(im, x, y, '#f4fbf8')
                elif d < 3.6:
                    put_px(im, x, y, '#6a7670')
    return im


def suit_locker():
    """The suit locker in the dock's wall: a tall door with a window onto the suit's helmet on its shelf, its number, and a latch."""
    im = noisy(HULL, 9387)
    frame(im, 0, 0, 16, 16, SEAM)
    rect(im, 3, 2, 13, 8, '#14181e'); box(im, 3, 2, 13, 8, '#7e858c')
    rect(im, 6, 3, 10, 7, '#e4e4e0'); rect(im, 7, 4, 9, 6, '#2a2c30')   # a helmet behind the window
    stencil(im, 3, 9, '3', TEAL)
    rect(im, 11, 10, 13, 14, AMBER)
    return im


def course_card():
    """The course card: a laminated card with a teal title band and a star on it, three numbered rules, and a small map of the
    course at its foot, the path dotted and the finish a checker."""
    im = clear()
    rect(im, 1, 0, 15, 16, '#f2f0e8')
    rect(im, 1, 0, 15, 3, TEAL); dot(im, 8, 1, '#f8f8f0'); dot(im, 7, 1, '#d0f0e8'); dot(im, 9, 1, '#d0f0e8'); dot(im, 8, 0, '#d0f0e8'); dot(im, 8, 2, '#d0f0e8')
    for k, y in enumerate((4, 6, 8)):
        dot(im, 3, y, '#202326')
        seg(im, 5, y, 5 + (8, 6, 9)[k], y, '#5a5e64')
    for x, y in ((3, 14), (5, 13), (7, 13), (9, 12), (11, 11)):
        dot(im, x, y, TEAL_DARK)
    dot(im, 12, 10, '#202326'); dot(im, 13, 10, '#e8e8e0'); dot(im, 12, 11, '#e8e8e0'); dot(im, 13, 11, '#202326')
    box(im, 1, 0, 15, 16, '#d0d0c8')
    return im


def start_light():
    """The start light over the hatch: a housing with three lamps in a row, the middle one lit."""
    im = noisy(['#2a2e34', '#262a30', '#2e3238'], 9388)
    frame(im, 0, 0, 16, 16, '#5a6068')
    for k, cx in enumerate((3.5, 7.5, 11.5)):
        for y in range(16):
            for x in range(16):
                d = math.hypot(x - cx, y - 7.5)
                if d < 1.8:
                    dot(im, x, y, '#fff0c0' if k == 1 else '#5a4a2a')
                elif d < 2.6:
                    dot(im, x, y, AMBER if k == 1 else '#3a3226')
    return im


def dock_mast():
    """The mast on the dock's roof: a graphite tube banded teal, a whip antenna at its top and a small amber light."""
    im = noisy(HULL, 9389)
    for y in range(16):
        dot(im, 0, y, SEAM); dot(im, 15, y, SEAM)
    for y in (3, 4, 11, 12):
        line(im, 0, y, 15, y, TEAL)
    return im


def dock_sign():
    """The course's name over the hatch, stenciled in two lines on a graphite plate, a star either side."""
    im = noisy(HULL, 9390)
    for x in range(16):
        dot(im, x, 0, SEAM); dot(im, x, 15, SEAM); dot(im, x, 1, LIT)
    stencil(im, 0, 2, 'STAR', TEAL)
    stencil(im, 0, 9, 'WARD', TEAL, glyphs={'W': ['101', '101', '101', '111', '101']})   # a narrow W, so the line fits
    return im


def textures():
    t = {'girder_top': girder_top(), 'girder_side': girder_side(), 'girder_end': girder_end(), 'wreckage_under': wreckage_under(),
         'solar_edge': solar_edge(), 'solar_back': solar_back(), 'finish_band': finish_band(), 'beacon': beacon(), 'deck_side': deck_side(),
         'dock_start': dock_start(), 'suit_locker': suit_locker(), 'course_card': course_card(), 'start_light': start_light(),
         'dock_mast': dock_mast(), 'dock_sign': dock_sign()}
    for i in (1, 2, 3):
        t[f'wreckage_{i}'] = wreckage(i); t[f'wreckage_side_{i}'] = wreckage_side(i)
        t[f'grate_{i}'] = grate(i); t[f'launch_{i}'] = launch(i)
    for n in (1, 2, 3, 4):
        t[f'checkpoint_{n}'] = checkpoint(n)
    for name, whole in (('solar', solar_panel()), ('dock_hull', dock_hull()), ('bulkhead', finish_bulkhead()), ('dock_wall', dock_wall(False)),
                        ('dock_map', dock_wall(True)), ('dock_floor', dock_floor()), ('dock_ceiling', dock_ceiling())):
        for piece, im in pieces(whole).items():
            t[f'{name}_{piece}'] = im
    return {f'block/starward/{k}.png': v for k, v in t.items()}


# ------------------------------------------------------------------------------------------------ models and states
FULL = [0, 0, 16, 16]


def model(elements, textures, particle, render='cutout'):
    return {'ambientocclusion': True, 'render_type': 'minecraft:' + render, 'textures': {**{k: P + v for k, v in textures.items()}, 'particle': P + particle}, 'elements': elements}


def el(lo, hi, faces, whole=()):
    return element(lo, hi, faces, uv={f: FULL for f in whole} or None)


def cube6(up, down, north, south, east, west, particle=None):
    return {'parent': 'minecraft:block/cube', 'textures': {'up': P + up, 'down': P + down, 'north': P + north, 'south': P + south,
                                                            'east': P + east, 'west': P + west, 'particle': P + (particle or up)}}


MATERIALS = ['girder', 'wreckage_1', 'wreckage_2', 'wreckage_3', 'solar_upper_left', 'solar_upper_right', 'solar_lower_left', 'solar_lower_right',
             'grate_1', 'grate_2', 'grate_3', 'checkpoint_1', 'checkpoint_2', 'checkpoint_3', 'checkpoint_4', 'finish_band', 'beacon',
             'launch_1', 'launch_2', 'launch_3', 'dock_hull_upper_left', 'dock_hull_upper_right', 'dock_hull_lower_left', 'dock_hull_lower_right',
             'bulkhead_upper_left', 'bulkhead_upper_right', 'bulkhead_lower_left', 'bulkhead_lower_right']


def material_model(name):
    if name == 'girder':
        return cube6('girder_top', 'girder_top', 'girder_end', 'girder_end', 'girder_side', 'girder_side')
    if name.startswith('wreckage_'):
        i = name[-1]
        side = f'wreckage_side_{i}'
        return cube6(name, 'wreckage_under', side, side, side, side)
    if name.startswith('solar_'):
        return cube6(name, 'solar_back', 'solar_edge', 'solar_edge', 'solar_edge', 'solar_edge')
    if name.startswith(('grate_', 'checkpoint_', 'finish_band', 'launch_')):
        return cube6(name, 'deck_side', 'deck_side', 'deck_side', 'deck_side', 'deck_side')
    return {'parent': 'minecraft:block/cube_all', 'textures': {'all': P + name}}


def kind_models():
    """The dock's kinds of the station block (TetherBlock), drawn facing the room as the station's are: each solid one is dock hull
    outside, its piece of the hull two by two."""
    m = {}
    cube = lambda faces: el([0, 0, 0], [16, 16, 16], faces)
    for piece in ['whole'] + PIECES:
        p = piece_name('dock_hull', 'upper_left' if piece == 'whole' else piece)
        one = 'upper_left' if piece == 'whole' else piece
        w, mp = piece_name('dock_wall', MIRROR.get(one, one)), piece_name('dock_map', MIRROR.get(one, one))
        f, c = piece_name('dock_floor', one), piece_name('dock_ceiling', VFLIP.get(one, one))
        m[piece_name('dock_wall', piece)] = model([cube({'all': 'p', 'north': 'w'})], {'p': p, 'w': w}, w, 'solid')
        m[piece_name('dock_map', piece)] = model([cube({'all': 'p', 'north': 'w'})], {'p': p, 'w': mp}, mp, 'solid')
        m[piece_name('dock_floor', piece)] = model([cube({'all': 'p', 'up': 'f'})], {'p': p, 'f': f}, f, 'solid')
        m[piece_name('dock_start', piece)] = model([cube({'all': 'p', 'up': 'f'})], {'p': p, 'f': 'dock_start'}, 'dock_start', 'solid')
        m[piece_name('dock_ceiling', piece)] = model([cube({'all': 'p', 'down': 'c'})], {'p': p, 'c': c}, c, 'solid')
    m['suit_locker'] = model([cube({'all': 'p', 'north': 'l'})], {'p': 'dock_hull_upper_left', 'l': 'suit_locker'}, 'suit_locker', 'solid')
    m['course_card'] = model([element([2, 2, 15], [14, 15, 16], {'all': 'c'}, uv={'north': FULL, 'east': [1, 1, 2, 14], 'west': [1, 1, 2, 14]})],
                             {'c': 'course_card'}, 'course_card')
    m['start_light'] = model([el([2, 10, 12], [14, 15, 16], {'all': 's', 'north': 'l'}, ('north',))], {'s': 'dock_mast', 'l': 'start_light'}, 'start_light')
    m['dock_mast'] = model([el([6, 0, 6], [10, 16, 10], {'all': 'm'})], {'m': 'dock_mast'}, 'dock_mast')
    m['dock_sign'] = model([el([0, 0, 15], [16, 16, 16], {'all': 's', 'north': 's'}, ('north',))], {'s': 'dock_sign'}, 'dock_sign')
    return m


def files():
    out = {f'models/block/starward/{k}.json': v for k, v in kind_models().items()}
    for name in MATERIALS:
        out[f'models/block/starward/{name}.json'] = material_model(name)
        out[f'blockstates/starward_{name}.json'] = {'variants': {'': {'model': NS + f'block/starward/{name}'}}}
    return out


MCMETA = {'block/starward/beacon.png.mcmeta': {'animation': {'frametime': 12}}}


def run(check):
    images, data = textures(), files()
    for key, obj in data.items():
        for tex in obj.get('textures', {}).values():
            assert f'block/starward/{tex.split("starward/")[1]}.png' in images, (key, tex)
    for rel, im in images.items():
        path = A / 'textures' / rel
        if check:
            with Image.open(path) as actual:
                assert actual.convert('RGBA').tobytes() == im.tobytes(), rel
        else:
            path.parent.mkdir(parents=True, exist_ok=True); im.save(path, optimize=True)
    for rel, obj in MCMETA.items():
        path = A / 'textures' / rel
        if check:
            assert json.loads(path.read_text()) == obj, rel
        else:
            path.write_text(json.dumps(obj, indent=2) + '\n')
    for rel, obj in data.items():
        path = A / rel
        if check:
            assert json.loads(path.read_text()) == flicker.settled(obj), rel
        else:
            path.parent.mkdir(parents=True, exist_ok=True); path.write_text(flicker.dumps(obj, indent=2) + '\n')
    print(('Verified' if check else 'Drew') + f' the course: {len(images)} textures, {len(data)} models and states.')


def main():
    check = argparse.ArgumentParser(); check.add_argument('--check', action='store_true')
    run(check.parse_args().check)


if __name__ == '__main__':
    main()

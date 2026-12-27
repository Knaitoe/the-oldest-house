"""Second Person (0.4.274): a flat above a launderette, across a terraced street.

Draws, in native Minecraft pixels from fixed seeds: twelve materials (yellow stock brick, paving slabs, road, granite kerb, the
launderette's green fascia, the flat's faded wallpaper, the kitchen's flowered tiles, a worn carpet, chequered lino, avocado bathroom
tile, an artexed ceiling and the launderette's floor), and every fitting of the sp_fitting block, its models facing north and turned
by its facing: the children's adventure book lying on a shelf; the low bookcase; a moving box, taped, opened and full, opened and
empty, and flattened; the hall glass as it hangs and turned to the wall; the bathroom mirror, clear and steamed; the airing
cupboard's tank (lower and upper); the photograph from home, standing and face down; the drawing as a loose sheet; the coat folded
over itself; the sixteen routine items lying flat, each from that item's own picture; the launderette's fascia (three parts); the
bus stop flag on its pole; the shift rota on the wall; the tablecloth rumpled, straightened and laid for two; and the telephone on
its hook and off it. 0.4.369, winter: Iris's sewing tin, shut, open with the half-finished sleeve on its needles, and open with
only buttons and needles left; the train ticket in its envelope; the sleeve lying on the armchair's arm, the finished cardigan folded
on the seat, and the sleeve set down flat. 0.4.827: the street's sash windows (dark, with nets, with curtains, with a blind down) and
its painted front doors with their fanlights, in place of clear glass one block thick that showed the sky behind the houses; and the bus
stop at a person's height, its flag beside the pole. Writes the models and block states, the carried thing's item models and the blocks' names. --check verifies
everything.
"""
from pathlib import Path
import argparse
import json
import flicker
import looks
import math
import random
from PIL import Image
from redrawn import in_slot

ROOT = Path(__file__).resolve().parents[1]
A = ROOT / 'src/main/resources/assets/the_oldest_house'
NS = 'the_oldest_house:'
P = NS + 'block/second/'


def rgb(c):
    c = c.lstrip('#')
    return tuple(int(c[i:i + 2], 16) for i in (0, 2, 4))


def shade(c, k, a=255):
    r, g, b = rgb(c) if isinstance(c, str) else c[:3]
    return (max(0, min(255, r + k)), max(0, min(255, g + k)), max(0, min(255, b + k)), a)


def new(base=None, seed=0, spread=4):
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    if base:
        rnd = random.Random(seed); px = im.load()
        for y in range(16):
            for x in range(16):
                px[x, y] = shade(base, rnd.randint(-spread, spread))
    return im


def fill(im, x0, y0, x1, y1, colour, a=255):
    px = im.load()
    for y in range(max(0, y0), min(16, y1)):
        for x in range(max(0, x0), min(16, x1)):
            px[x, y] = shade(colour, 0, a)


def dot(im, x, y, colour, a=255):
    if 0 <= x < 16 and 0 <= y < 16:
        im.putpixel((x, y), shade(colour, 0, a))


def frame(im, x0, y0, x1, y1, colour):
    for x in range(x0, x1):
        dot(im, x, y0, colour); dot(im, x, y1 - 1, colour)
    for y in range(y0, y1):
        dot(im, x0, y, colour); dot(im, x1 - 1, y, colour)


def written(rows, ink, w=16, h=16):
    """A picture written out, a letter to a pixel; what is left of the sixteen by sixteen stays clear."""
    rows = [x.strip() for x in rows.strip().split('\n')]
    assert len(rows) <= h and all(len(x) == len(rows[0]) <= w for x in rows), [len(x) for x in rows]
    im = new(); px = im.load()
    for y, row in enumerate(rows):
        for x, c in enumerate(row):
            if c in ink:
                px[x, y] = shade(ink[c], 0)
    return im


def front(rows, ink, rest, seed, spread=2, at=(0, 0)):
    """0.4.846: a thing's own front, drawn at the size of the face it goes on, in the top left corner; the rest is plain, for the thing's edges. These
    pictures were sixteen across on faces of five to ten, so their pixels came out half as big as those of everything round them."""
    im = new(base=rest, seed=seed, spread=spread)
    im.alpha_composite(written(rows, ink), at)
    return im


# ------------------------------------------------------------------------------------------------ materials
def brick():
    # London stock brick: yellow-grey, sooted, in stretcher bond with recessed grey mortar.
    im = new(base='#b8a47a', seed=2740, spread=6); rnd = random.Random(2741)
    for y in range(16):
        for x in range(16):
            row = y // 4; off = 4 if row % 2 else 0
            if y % 4 == 3 or (x + off) % 8 == 7:
                dot(im, x, y, shade('#8a8478', rnd.randint(-4, 4)))
            elif rnd.random() < .12:
                dot(im, x, y, shade('#7a6a50', rnd.randint(-6, 6)))
    return im


def paving():
    im = new(base='#9a9890', seed=2742, spread=4); rnd = random.Random(2743)
    for i in range(16):
        dot(im, i, 7, '#6e6c66'); dot(im, i, 15, '#6e6c66'); dot(im, 7, i, '#6e6c66'); dot(im, 15, i, '#6e6c66')
    for _ in range(10):
        dot(im, rnd.randrange(16), rnd.randrange(16), shade('#7c7a74', rnd.randint(-5, 5)))
    return im


def road():
    im = new(base='#3c3c3e', seed=2744, spread=5); rnd = random.Random(2745)
    for _ in range(28):
        dot(im, rnd.randrange(16), rnd.randrange(16), shade('#5a5a5c', rnd.randint(-6, 8)))
    return im


def kerb():
    im = new(base='#a4a4a0', seed=2746, spread=5); rnd = random.Random(2747)
    for x in range(16):
        dot(im, x, 0, '#c6c6c2'); dot(im, x, 1, '#b8b8b4'); dot(im, x, 15, '#6c6c68')
    for _ in range(14):
        dot(im, rnd.randrange(16), rnd.randrange(2, 15), shade('#888884', rnd.randint(-6, 6)))
    return im


def shopfront():
    # The launderette's fascia and stallriser: bottle-green gloss paint over boards, the paint flaking to grey at the seams.
    im = new(base='#2e5a44', seed=2748, spread=3); rnd = random.Random(2749)
    for y in (0, 15):
        for x in range(16):
            dot(im, x, y, '#1e3a2c')
    for y in range(1, 15):
        if y % 5 == 0:
            for x in range(16):
                dot(im, x, y, '#24483a')
    for _ in range(8):
        dot(im, rnd.randrange(16), rnd.randrange(1, 15), shade('#8a8c84', rnd.randint(-6, 6)))
    return im


def paper():
    # The flat's paper: faded orange-brown seventies circles on a cream ground, browned toward the top.
    im = new(base='#d8c8a0', seed=2750, spread=3)
    for cx, cy in ((4, 4), (12, 12)):
        for x in range(16):
            for y in range(16):
                d = ((x - cx) ** 2 + (y - cy) ** 2) ** .5
                if 2.2 <= d <= 3.4:
                    dot(im, x, y, '#b07840')
                elif d < 1.2:
                    dot(im, x, y, '#8a5a30')
    for x, y in ((12, 4), (4, 12)):
        dot(im, x, y, '#c09060'); dot(im, x + 1, y, '#c09060'); dot(im, x, y + 1, '#c09060')
    return im


def kitchen():
    # Cream kitchen tiles, a brown flower on every other one.
    im = new(base='#e4dcc4', seed=2752, spread=2)
    for i in range(16):
        dot(im, i, 7, '#b4ac94'); dot(im, i, 15, '#b4ac94'); dot(im, 7, i, '#b4ac94'); dot(im, 15, i, '#b4ac94')
    for ox, oy in ((0, 0), (8, 8)):
        cx, cy = ox + 3, oy + 3
        for dx, dy in ((0, -1), (0, 1), (-1, 0), (1, 0)):
            dot(im, cx + dx, cy + dy, '#9a6a3a')
        dot(im, cx, cy, '#d0a040')
    return im


def carpet():
    im = new(base='#7a5a3e', seed=2754, spread=5); rnd = random.Random(2755)
    for _ in range(40):
        dot(im, rnd.randrange(16), rnd.randrange(16), shade('#6a4c34', rnd.randint(-5, 5)))
    for _ in range(6):
        x, y = rnd.randrange(15), rnd.randrange(15)
        dot(im, x, y, '#8e6e50'); dot(im, x + 1, y, '#8e6e50')
    return im


def lino():
    im = new(base='#c8c0a8', seed=2756, spread=3)
    for y in range(16):
        for x in range(16):
            if (x // 4 + y // 4) % 2:
                dot(im, x, y, shade('#8a7a5a', (x * 7 + y * 3) % 5 - 2))
    return im


def tile():
    im = new(base='#8a9a5a', seed=2758, spread=3)
    for i in range(16):
        dot(im, i, 3, '#6a7844'); dot(im, i, 7, '#6a7844'); dot(im, i, 11, '#6a7844'); dot(im, i, 15, '#6a7844')
        dot(im, 3, i, '#6a7844'); dot(im, 7, i, '#6a7844'); dot(im, 11, i, '#6a7844'); dot(im, 15, i, '#6a7844')
    for x, y in ((1, 1), (9, 5), (5, 13)):
        dot(im, x, y, '#a8b878')
    return im


def ceiling():
    # Artex: swirled plaster, off-white, with the swirls picked out in shadow.
    im = new(base='#e4e0d4', seed=2760, spread=2); rnd = random.Random(2761)
    for cx, cy in ((4, 5), (12, 3), (8, 12), (0, 13), (15, 10)):
        for t in range(14):
            ang = t * .55; r = 1 + t * .22
            dot(im, int(cx + r * math.cos(ang)) % 16, int(cy + r * math.sin(ang)) % 16, shade('#c4c0b4', rnd.randint(-3, 3)))
    return im


def launderette():
    im = new(base='#e0dcd0', seed=2762, spread=2)
    for y in range(16):
        for x in range(16):
            if (x // 2 + y // 2) % 2:
                dot(im, x, y, shade('#2a2a2c', (x + y) % 3 - 1))
    return im


def materials():
    return {'brick': brick(), 'paving': paving(), 'road': road(), 'kerb': kerb(), 'shopfront': shopfront(), 'paper': paper(),
            'kitchen': kitchen(), 'carpet': carpet(), 'lino': lino(), 'tile': tile(), 'ceiling': ceiling(), 'launderette': launderette()}


# ------------------------------------------------------------------------------------------------ fitting textures
def grain(base, seed):
    im = new(base=base, seed=seed, spread=3); rnd = random.Random(seed + 1)
    for y in range(16):
        if rnd.random() < .3:
            for x in range(16):
                if rnd.random() < .7:
                    dot(im, x, y, shade(base, -10))
    return im


def book_cover():
    # A children's adventure book, cloth over board, rubbed pale at the corners; a white panel with a little red figure on a hill.
    return front('''
        cBBBBBBc
        BwwwwwwB
        BwwwhwwB
        BwwwrwwB
        BwwwrwgB
        BwgggggB
        BGGGGGGB
        BBBBBBBB
        BttttBBB
        cBBBBBBc''', {'B': '#2a5a8a', 'c': '#8aa0b8', 'w': '#e8e0cc', 'h': '#d8a070', 'r': '#b03028', 'g': '#8aa06a', 'G': '#6a8450', 't': '#e8e0cc'}, '#2a5a8a', 2770)


def pages():
    im = new(base='#e8e0c8', seed=2771, spread=2)
    for y in range(1, 16, 2):
        for x in range(16):
            dot(im, x, y, '#d0c4a4')
    return im


def shelf_front():
    im = grain('#6a4428', 2772)
    for x in range(16):
        dot(im, x, 0, '#4a2e1a'); dot(im, x, 7, '#4a2e1a'); dot(im, x, 15, '#4a2e1a')
    rnd = random.Random(2773); x = 1
    while x < 15:
        w = rnd.choice((1, 2)); col = rnd.choice(('#8a2a24', '#2a4a6a', '#5a6a2a', '#c8a050', '#e0d8c0', '#3a3a3a'))
        h = rnd.randint(4, 6)
        fill(im, x, 7 - h, x + w, 7, col); fill(im, x, 15 - h + 1, x + w, 15, col)
        x += w + (1 if rnd.random() < .3 else 0)
    return im


def cardboard(tape):
    im = new(base='#b8935c', seed=2774 + tape, spread=4); rnd = random.Random(2775)
    for _ in range(10):
        dot(im, rnd.randrange(16), rnd.randrange(16), '#9a7848')
    if tape:
        fill(im, 6, 0, 10, 16, '#c8b480')
        for y in range(16):
            dot(im, 6, y, '#a8986a'); dot(im, 9, y, '#a8986a')
    return im


def box_inside():
    im = new(base='#8a6a40', seed=2776, spread=3)
    frame(im, 0, 0, 16, 16, '#6a4c2a')
    return im


def box_full():
    im = box_inside()
    fill(im, 2, 2, 7, 8, '#e0dcd0'); fill(im, 8, 3, 14, 7, '#5a6a8a'); fill(im, 3, 9, 13, 13, '#c8b490'); dot(im, 10, 10, '#8a2a24')
    return im


def glass():
    # 0.4.846: the light in it was two lines that crossed, corner to corner: a great X on the hall glass and the bathroom cabinet.
    im = new(base='#9ab0b8', seed=2777, spread=3)
    for x, y, n in ((4, 10, 6), (5, 10, 6), (9, 12, 3)):
        for i in range(n):
            dot(im, x + i, y - i, '#c8dce0')
    return im


def steam():
    im = new(base='#c4ccce', seed=2778, spread=4)
    rnd = random.Random(2779)
    for _ in range(30):
        dot(im, rnd.randrange(16), rnd.randrange(16), '#dde3e4')
    return im


def copper():
    im = new(base='#b06a3a', seed=2780, spread=6); rnd = random.Random(2781)
    for y in (3, 12):
        for x in range(16):
            dot(im, x, y, '#7a4424')
    for _ in range(10):
        dot(im, rnd.randrange(16), rnd.randrange(16), '#d8945a')
    return im


def lagging():
    # The red jacket on the tank, quilted.
    im = new(base='#a8382c', seed=2782, spread=4)
    for y in range(0, 16, 4):
        for x in range(16):
            dot(im, x, y, '#782620')
    for x in range(0, 16, 5):
        for y in range(16):
            dot(im, x, y, '#782620')
    return im


def photo():
    # A small house front, two figures in front of it, sun-faded.
    return front('''
        wwwwwwww
        wssssssw
        wsRRRRsw
        wRRRRRRw
        wBgBBBBw
        wBBfBfBw
        wBdnBmBw
        wGGnGmGw
        wwwwwwww''', {'w': '#f0ece0', 's': '#a8c0d0', 'R': '#5a4038', 'B': '#b07a5a', 'g': '#e0e8e8', 'd': '#5a3a2a', 'f': '#ecc8a8', 'n': '#3a3a5a', 'm': '#8a3a3a',
                        'G': '#7a9a5a'}, '#f0ece0', 2783)


def sheet():
    # The reader's own drawing, the face from the kitchen table. Pencil only: what color skin and hair have is each reader's own choice,
    # and all of them carry this one sheet.
    return front('''
        pppppppppp
        ppggggggpp
        pgGgggGggp
        pggppppggp
        pgppppppgp
        plpeppeplp
        plpppppplp
        plppmmpplp
        pplpppplpp
        pppllllppp
        ppttppttpp
        pttttttttp''', {'p': '#f0ece0', 'g': '#7e7a72', 'G': '#928e84', 'l': '#b4b0a6', 'e': '#3a3a3a', 'm': '#7a766e', 't': '#a4a096'}, '#f0ece0', 2784)


def coat():
    im = new(base='#4a4e5a', seed=2785, spread=4)
    for y in range(16):
        dot(im, 7, y, '#36383f'); dot(im, 8, y, '#36383f')
    for y in (4, 9, 13):
        dot(im, 6, y, '#c8b890')
    return im


def fascia(part):
    # LAUNDERETTE in cream letters on the green fascia, across three blocks.
    im = shopfront()
    word = 'LAUNDERETTE'
    glyphs = {
        'L': ['1..', '1..', '1..', '111'], 'A': ['.1.', '1.1', '111', '1.1'], 'U': ['1.1', '1.1', '1.1', '111'],
        'N': ['1.1', '111', '111', '1.1'], 'D': ['11.', '1.1', '1.1', '11.'], 'E': ['111', '11.', '1..', '111'],
        'R': ['11.', '1.1', '11.', '1.1'], 'T': ['111', '.1.', '.1.', '.1.'],
    }
    x0 = 2 - part * 16
    for i, ch in enumerate(word):
        g = glyphs[ch]
        for gy, row in enumerate(g):
            for gx, c in enumerate(row):
                if c == '1':
                    dot(im, x0 + i * 4 + gx, 6 + gy, '#ece0c0')
    return im


def stop_flag():
    # Ten by twelve, at the game's own scale: a red panel with a white bus on it over a strip of route numbers.
    return written('''
        RRRRRRRRRR
        RrrrrrrrrR
        RrWWWWWWrR
        RrWbbbbWrR
        RrWbbbbWrR
        RrWWWWWWrR
        RryWWWWyrR
        RrWWWWWWrR
        RrkrrrrkrR
        RRRRRRRRRR
        wkwkkwkwkw
        wwwwwwwwww''', {'R': '#8f1f1f', 'r': '#b02828', 'W': '#e8e8e0', 'b': '#3a4650', 'y': '#e6c75a', 'k': '#2a2a2a', 'w': '#d8d8d0'})


# 0.4.827: the street's windows and doors. A sash is one cell wide and two high: what can be seen of the room, then the frame over it.
SASH_LOOKS = ('dark', 'nets', 'curtains', 'blind')


def sash(look, low):
    im = new(base='#1d2328', seed=2830 + 2 * SASH_LOOKS.index(look) + low, spread=1)
    # The day in the glass: two short slanting lights, never at the same place in the two halves.
    for x, y in (((4, 5), (5, 4), (6, 3), (10, 8), (11, 7)) if low else ((10, 6), (11, 5), (12, 4), (4, 11), (5, 10))):
        dot(im, x, y, '#39444c')
    if look == 'nets':
        for y in range(16):
            for x in range(16):
                fold = x % 4
                dot(im, x, y, shade('#b9bab2', {0: -26, 1: 0, 2: 8, 3: -8}[fold] - (6 if (x + y * 3) % 7 == 0 else 0)))
        if low:
            for x in range(16):
                dot(im, x, 11, '#8b8d86' if x % 2 else '#c9cac2')
    elif look == 'curtains':
        for y in range(16):
            for x in (*range(0, 6), *range(10, 16)):
                dot(im, x, y, shade('#8c5a3c', {0: -14, 1: 6, 2: -4}[x % 3]))
    elif look == 'blind':
        for y in range(16 if not low else 4):
            for x in range(16):
                dot(im, x, y, shade('#c8bd9c', -10 if y % 5 == 4 else (x * 5 + y) % 3 - 1))
        if low:
            for x in range(16):
                dot(im, x, 3, '#9a8f70')
            dot(im, 8, 4, '#c8bd9c'); dot(im, 8, 5, '#9a8f70')
    return im


def fanlight():
    im = new(base='#1d2328', seed=2840, spread=1)
    for x, y in ((3, 6), (4, 5), (11, 8), (12, 7)):
        dot(im, x, y, '#39444c')
    return im


DOORS = {'green': '#2e4a3a', 'red': '#6e2c2a', 'blue': '#2c3c58', 'black': '#2a2b2f'}


def front_door(paint, low):
    """A painted door of four panels, its half: the letter flap over the lock rail, the knocker above it."""
    c = DOORS[paint]; im = new(base=c, seed=2850 + 2 * list(DOORS).index(paint) + low, spread=2)
    for x0, x1 in ((3, 7), (9, 13)):
        y0, y1 = (6, 14) if low else (3, 15)
        for y in range(y0, y1):
            for x in range(x0, x1):
                edge = -16 if x == x0 or y == y0 else 12 if x == x1 - 1 or y == y1 - 1 else -4
                dot(im, x, y, shade(c, edge))
    if low:
        for x in range(2, 14):
            dot(im, x, 15, shade(c, -12))
    return im


def rota():
    # A printed sheet: a heading, a line for each name, and the shifts filled in with blue pen.
    return front('''
        pppppppppp
        ptttttpppp
        pppppppppp
        pllllllllp
        pnpbbppppp
        pnppppbbpp
        pllllllllp
        pnppbbpppp
        pnbbpppbbp
        pllllllllp
        pnppppbbpp
        pppppppppp''', {'p': '#f4f0e4', 't': '#5a5650', 'l': '#c4c0b6', 'n': '#8a867e', 'b': '#3a5a9a'}, '#f4f0e4', 2787, 1)


def cloth(rumpled):
    im = new(base='#e8e4d8', seed=2788 + rumpled, spread=2)
    for y in range(0, 16, 4):
        for x in range(16):
            dot(im, x, y, '#b8484a')
    for x in range(0, 16, 4):
        for y in range(16):
            dot(im, x, y, '#b8484a')
    if rumpled:
        rnd = random.Random(2790)
        for _ in range(18):
            dot(im, rnd.randrange(16), rnd.randrange(16), '#c4bfb2')
    return im


def plate():
    # A plate from above: a chop, potatoes and beans.
    return front('''
        wwwwww
        wsssgw
        wmmsgw
        wmMsgw
        wspppw
        wwwwww''', {'w': '#f0ede4', 's': '#d4d0c4', 'm': '#a86a3a', 'M': '#8a4a2a', 'p': '#d8b468', 'g': '#6e8a48'}, '#f0ede4', 2791, 1)


def bakelite():
    im = new(base='#2a2624', seed=2792, spread=3)
    for x in range(16):
        dot(im, x, 1, '#4a4440')
    return im


def dial():
    # 0.4.846: a dial twelve across was cut off at both sides of a phone eight deep; this one lies whole on it, with its finger holes and its brass middle.
    return front('''
        kkcccccckk
        kcchcchcck
        kchcccchck
        kcccbbccck
        kcccbbccck
        kchcccchck
        kcchcchcck
        kkcccccckk''', {'k': '#2a2624', 'c': '#e0dcd0', 'h': '#4a4440', 'b': '#b08a40'}, '#2a2624', 2793, at=(3, 4))


def tin_lid():
    # A biscuit tin kept for sewing: a painted lid of flowers round a ring, its rim worn to metal.
    return front('''
        bbbbbbbbb
        bbgggggbb
        bgrpbbbgb
        bgpcccrgb
        bgbcccpgb
        bgbcccbgb
        bgrpbprgb
        bbgggggbb
        bbbbbbbbb''', {'b': '#2c4a6a', 'g': '#c8b070', 'c': '#d8d0b8', 'r': '#c85a5a', 'p': '#e8a0a0'}, '#2c4a6a', 2810, 3)


def tin_side():
    im = new(base='#2c4a6a', seed=2812, spread=3)
    for x in range(16):
        dot(im, x, 0, '#c8b070'); dot(im, x, 15, '#9a8a60')
        if x % 4 == 1:
            dot(im, x, 7, '#c85a5a'); dot(im, x, 8, '#e8a0a0')
    return im


def tin_in():
    # Inside: a pincushion, buttons loose in the bottom, two needles and a card of thread.
    im = new(base='#a8a294', seed=2813, spread=3)
    fill(im, 2, 2, 6, 6, '#b84a4a'); dot(im, 3, 3, '#d8d8d8'); dot(im, 4, 4, '#d8d8d8')
    rnd = random.Random(2814)
    for c in ('#e8e0c8', '#3a3a3a', '#8a5a3a', '#c8c0b0', '#5a6a8a', '#e8e0c8'):
        x, y = rnd.randrange(7, 14), rnd.randrange(2, 14)
        dot(im, x, y, c); dot(im, x + 1, y, shade(c, -30))
    for i in range(9):
        dot(im, 2 + i, 12 - i // 3, '#d0d0d8')
    fill(im, 2, 9, 5, 14, '#e8e4d8'); fill(im, 2, 10, 5, 13, '#7a3a5a')
    return im


def wool():
    # Hand knitting: rows of little V stitches, a little uneven.
    im = new(base='#8a7a9a', seed=2815, spread=4)
    for y in range(16):
        for x in range(16):
            if (x + (y // 2) % 2) % 2 == 0 and y % 2 == 0:
                dot(im, x, y, '#6a5a7a')
            elif y % 2 == 1 and x % 2 == 1:
                dot(im, x, y, '#a898b8')
    return im


def needle():
    im = new(base='#c8c8d0', seed=2816, spread=2)
    for y in range(16):
        dot(im, 0, y, '#8a8a92')
    return im


def envelope():
    # The post nobody opened: a brown envelope with a stamp and the address in a hand they know; under it, its back with the flap.
    im = front('''
        eeeeeeeeee
        eeeeeeeeee
        eeeeeeeeee
        eekkkkeeee
        eeeeeewwwe
        eekkkewrwe
        eeeeeewwwe
        ffffffffff''', {'e': '#c8b088', 'f': '#b49c74', 'w': '#e8e0c8', 'r': '#c84a4a', 'k': '#4a4a5a'}, '#c8b088', 2817)
    im.alpha_composite(written('''
        feeeeeeeef
        efeeeeeefe
        eefeeeefee
        eeefeefeee
        eeeeffeeee
        eeeeeeeeee
        eeeeeeeeee
        eeeeeeeeee''', {'e': '#c8b088', 'f': '#a89068'}), (0, 8))
    return im


def ticket():
    return front('''
        ooooo
        wkkkw
        wwwww''', {'o': '#c86a3a', 'w': '#e8dcb8', 'k': '#6a6458'}, '#e8dcb8', 2818)


def form():
    # 0.4.633, spring: the letting agent's application form, filled in. A printed header band, ruled boxes, and the answers in a
    # hand that leans the wrong way; the name box at the top, the signature line at the foot still empty.
    im = new(base='#ece8de', seed=2819, spread=2)
    fill(im, 0, 0, 16, 2, '#5a6a7a')
    for x in range(2, 14):
        if x % 3 != 0:
            dot(im, x, 1, '#dfe4e8')
    for y in (4, 7, 10):
        for x in range(1, 15):
            dot(im, x, y + 1, '#a8acb4')
        dot(im, 1, y, '#7a8290'); dot(im, 2, y, '#7a8290')
    # The answers, in ink, a little slanted.
    for x, y in ((4, 4), (5, 3), (6, 4), (7, 4), (8, 3), (9, 4), (10, 4), (4, 7), (5, 7), (6, 6), (7, 7), (9, 7), (10, 6), (4, 10), (5, 9), (6, 10), (8, 10), (9, 10)):
        dot(im, x, y, '#2a3a6a')
    for x in range(6, 14):
        dot(im, x, 14, '#6a7080')
    dot(im, 4, 13, '#7a8290'); dot(im, 5, 14, '#7a8290')
    return im


def form_signed():
    # 0.4.634: the same form, signed: a name in ink looped along the line at the foot, a little wet-dark where the pen paused.
    im = form()
    for x, y in ((5, 13), (6, 12), (7, 13), (8, 13), (9, 12), (10, 13), (11, 13), (12, 12)):
        dot(im, x, y, '#1e2a5a')
    dot(im, 12, 13, '#14204a')
    return im


def forwarding():
    # 0.4.637, the aftermath: the card left on the mat by someone who went. It is sampled from x 4 to 11 and y 5 to 10, one pixel to a
    # sixteenth: a cream card with a worn edge, a stamp in the top corner, a line of capitals (PLEASE FORWARD) and two lines of address.
    im = new(base='#d9d2c2', seed=2824, spread=1)
    fill(im, 4, 5, 8, 6, '#efe9da')
    for x in range(4, 12):
        dot(im, x, 5, '#e2dbc9'); dot(im, x, 10, '#d4ccb8')
    for y in range(5, 11):
        dot(im, 4, y, '#e2dbc9'); dot(im, 11, y, '#d4ccb8')
    dot(im, 10, 6, '#9a4a3a'); dot(im, 10, 7, '#7a3a2e'); dot(im, 9, 6, '#b8a07a')
    for x in (5, 6, 7, 8):
        dot(im, x, 6, '#2a2e3a')
    for x in (5, 6, 8, 9):
        dot(im, x, 8, '#3a4a7a')
    for x in (5, 7, 8):
        dot(im, x, 9, '#3a4a7a')
    return im


def mug():
    # 0.4.636, E4: the side of an ordinary glazed mug at the game's own pixel size: the cups sample its top-left 4 by 5. A pale rim,
    # cream glaze, one blue band, and darker where the glaze pooled at the foot. The rest of the sheet repeats the pattern for the handles.
    im = new(base='#e6dfcf', seed=2822, spread=1)
    for x in range(16):
        dot(im, x, 0, '#f2ecdf')
        dot(im, x, 2, '#46669a')
        dot(im, x, 4, '#c8bea8')
    dot(im, 1, 1, '#f4efe4')
    return im


def mug_top(full):
    # From above, 4 by 4: the rim all round and, inside it, tea to near the top with a glint, or the bare inside and a ring of stain.
    im = new(base='#e2dbca', seed=2823 + full, spread=1)
    if full:
        dot(im, 1, 1, '#8a5634'); dot(im, 2, 1, '#6e4226'); dot(im, 1, 2, '#6e4226'); dot(im, 2, 2, '#5e381e')
    else:
        dot(im, 1, 1, '#a88a66'); dot(im, 2, 1, '#cfc6b2'); dot(im, 1, 2, '#cfc6b2'); dot(im, 2, 2, '#b89a76')
    return im

def form_back():
    # Turned face down: the blank back, and the boxes faintly through the paper.
    im = new(base='#e6e2d6', seed=2820, spread=2)
    for y in (5, 8, 11):
        for x in range(1, 15):
            if x % 2 == 0:
                dot(im, x, y, '#d8d4c8')
    fill(im, 0, 0, 16, 1, '#dcd8cc')
    return im


def hardboard():
    # The clipboard's back: brown hardboard, a fine speckle, the edges worn paler.
    im = new(base='#7a5a3a', seed=2821, spread=3)
    for i in range(16):
        dot(im, i, 0, '#9a7a56'); dot(im, i, 15, '#9a7a56'); dot(im, 0, i, '#9a7a56'); dot(im, 15, i, '#9a7a56')
    return im


def knit_folded():
    # The cardigan folded on the seat: the neck, the band down the front with its buttons, the sleeves folded in behind.
    return front('''
        mmdDDDDdmm
        lmmdDDdmml
        mmmmdbmmmm
        lmlmddmlml
        mmmmdbmmmm
        lmlmddmlml
        mmmmdbmmmm
        lmlmddmlml
        dddddddddd''', {'m': '#8a7a9a', 'l': '#9c8cac', 'd': '#6a5a7a', 'D': '#5a4a6a', 'b': '#e8e0c8'}, '#8a7a9a', 2815)


def textures():
    out = {f'block/sp_{k}.png': v for k, v in materials().items()}
    t = {
        'wood': grain('#7a5030', 2800), 'wood_dark': grain('#3e2818', 2801), 'book': book_cover(), 'pages': pages(),
        'shelf': shelf_front(), 'card': cardboard(0), 'card_tape': cardboard(1), 'box_in': box_inside(), 'box_full': box_full(),
        'glass': glass(), 'steam': steam(), 'copper': copper(), 'lagging': lagging(), 'photo': photo(), 'sheet': sheet(),
        'coat': coat(), 'fascia_0': fascia(0), 'fascia_1': fascia(1), 'fascia_2': fascia(2), 'flag': stop_flag(),
        'pole': new(base='#6a6a6c', seed=2802, spread=2), 'rota': rota(), 'cloth': cloth(0), 'cloth_rumpled': cloth(1), 'plate': plate(),
        'bakelite': bakelite(), 'dial': dial(), 'cream': new(base='#e8e2d0', seed=2803, spread=2), 'frame': new(base='#3a2c22', seed=2804, spread=2),
        'tin_lid': tin_lid(), 'tin_side': tin_side(), 'tin_in': tin_in(), 'wool': wool(), 'needle': needle(), 'envelope': envelope(),
        'ticket': ticket(), 'knit_folded': knit_folded(), 'form': form(), 'form_signed': form_signed(), 'mug': mug(), 'forwarding': forwarding(), 'mug_full': mug_top(1), 'mug_empty': mug_top(0), 'form_back': form_back(), 'hardboard': hardboard(),
        'sash_paint': new(base='#d9d7cd', seed=2860, spread=3), 'brass': new(base='#b08d3f', seed=2861, spread=6), 'fanlight': fanlight(),
    }
    t.update({f'sash_{look}_{part}': sash(look, low) for look in SASH_LOOKS for low, part in enumerate(('high', 'low'))})
    t.update({f'door_{paint}_{part}': front_door(paint, part == 'low') for paint in DOORS for part in ('low', 'high')})
    out.update({f'block/second/{k}.png': v for k, v in t.items()})
    return out


# ------------------------------------------------------------------------------------------------ models
def element(lo, hi, textures, uv=None, rot=None):
    faces = {}
    for f in ('north', 'south', 'east', 'west', 'up', 'down'):
        name = textures.get(f, textures.get('all'))
        if name is None:
            continue
        faces[f] = {'texture': '#' + name}
        if uv and f in uv:
            faces[f]['uv'] = uv[f]
    e = {'from': lo, 'to': hi, 'faces': faces}
    if rot:
        e['rotation'] = rot
    return e


def model(elements, textures, particle):
    tex = {k: (v if ':' in v else P + v) for k, v in textures.items()}
    return {'ambientocclusion': False, 'render_type': 'minecraft:cutout', 'textures': {**tex, 'particle': tex.get(particle, P + particle)}, 'elements': elements}


def sash_frame(low):
    """The front of a sash window's upper or lower cell: the box at both sides, the bar down the middle, the rail where the two sashes meet."""
    parts = [element([0, 0, 4], [16, 16, 16], {'all': 'w', 'north': 'g'}), element([0, 0, 1], [2, 16, 4], {'all': 'w'}), element([14, 0, 1], [16, 16, 4], {'all': 'w'})]
    if low:
        return parts + [element([2, 15, 3], [14, 16, 4], {'all': 'w'}), element([7.5, 3, 3.5], [8.5, 15, 4], {'all': 'w', 'up': None, 'down': None}),
                        element([2, 1, 2], [14, 3, 4], {'all': 'w'}), element([0, 0, -1], [16, 1, 1], {'all': 's', 'south': None}), element([2, 0, 1], [14, 1, 4], {'all': 's'})]
    return parts + [element([2, 14, 1], [14, 16, 4], {'all': 'w'}), element([7.5, 1, 3], [8.5, 14, 4], {'all': 'w', 'up': None, 'down': None}), element([2, 0, 2], [14, 1, 4], {'all': 'w'})]


def fitting_models():
    m = {}
    cover = {'up': [0, 0, 8, 10], 'down': [0, 0, 8, 10], 'west': [0, 7, 10, 8.5]}
    m['book_0'] = model([element([4, 0, 3], [12, 1.5, 13], {'up': 'b', 'down': 'b', 'north': 'p', 'south': 'p', 'east': 'p', 'west': 'w'}, uv=cover)],
                        {'b': 'book', 'p': 'pages', 'w': 'wood_dark'}, 'book')
    # The keepsake at the end: the same book lying on the middle of the bus-stop bench, drawn with the bench's own seat under it.
    m['book_1'] = model([element([0, 0, 0], [16, 8, 16], {'all': 's'}),
                         element([4, 8, 3], [12, 9.5, 13], {'up': 'b', 'down': 'b', 'north': 'p', 'south': 'p', 'east': 'p', 'west': 'w'}, uv=cover)],
                        {'b': 'book', 'p': 'pages', 'w': 'wood_dark', 's': 'minecraft:block/spruce_planks'}, 'book')
    m['shelf_0'] = model([element([0, 0, 2], [16, 16, 16], {'north': 's', 'south': 'w', 'east': 'w', 'west': 'w', 'up': 'w', 'down': 'w'}, uv={'north': [0, 0, 16, 16]})],
                         {'s': 'shelf', 'w': 'wood'}, 'shelf')
    m['box_0'] = model([element([1, 0, 1], [15, 12, 15], {'all': 'c', 'up': 't'})], {'c': 'card', 't': 'card_tape'}, 'card')
    flaps = [element([1, 12, 1], [15, 12.5, 4], {'all': 'c'}, rot={'origin': [8, 12, 1], 'axis': 'x', 'angle': -45}),
             element([1, 12, 12], [15, 12.5, 15], {'all': 'c'}, rot={'origin': [8, 12, 15], 'axis': 'x', 'angle': 45})]
    m['box_1'] = model([element([1, 0, 1], [15, 12, 15], {'north': 'c', 'south': 'c', 'east': 'c', 'west': 'c', 'down': 'c', 'up': 'f'})] + flaps, {'c': 'card', 'f': 'box_full'}, 'card')
    m['box_2'] = model([element([1, 0, 1], [15, 12, 15], {'north': 'c', 'south': 'c', 'east': 'c', 'west': 'c', 'down': 'c', 'up': 'i'})] + flaps, {'c': 'card', 'i': 'box_in'}, 'card')
    m['box_3'] = model([element([0, 0, 1], [16, 1.5, 15], {'all': 'c', 'up': 't'})], {'c': 'card', 't': 'card_tape'}, 'card')
    face = {'north': 'g', 'south': 'w', 'east': 'w', 'west': 'w', 'up': 'w', 'down': 'w'}
    m['glass_0'] = model([element([3, 1, 15], [13, 15, 16], face, uv={'north': [3, 1, 13, 15]})], {'g': 'glass', 'w': 'wood_dark'}, 'glass')
    m['glass_1'] = model([element([3, 1, 15], [13, 15, 16], {**face, 'north': 'w'})], {'w': 'wood_dark'}, 'wood_dark')
    for stage, g in ((0, 'glass'), (1, 'steam')):
        # 0.4.846: flat on the wall. It had been a cabinet four pixels deep, and the tap of the basin below it stood inside that.
        m[f'mirror_{stage}'] = model([element([2, 2, 15], [14, 14, 16], {'north': 'g', 'south': 'c', 'east': 'c', 'west': 'c', 'up': 'c', 'down': 'c'}, uv={'north': [2, 2, 14, 14]})],
                                     {'g': g, 'c': 'cream'}, g)
    m['tank_0'] = model([element([2, 0, 2], [14, 16, 14], {'all': 'l', 'up': 'c', 'down': 'c'}), element([7, 2, 0], [9, 4, 2], {'all': 'c'})], {'l': 'lagging', 'c': 'copper'}, 'lagging')
    m['tank_1'] = model([element([2, 0, 2], [14, 8, 14], {'all': 'l', 'up': 'c'}), element([3, 8, 3], [13, 10, 13], {'all': 'c'}), element([7.5, 10, 7.5], [8.5, 16, 8.5], {'all': 'c'})],
                        {'l': 'lagging', 'c': 'copper'}, 'lagging')
    m['photo_0'] = model([element([4, 0, 7], [12, 9, 8], {'north': 'i', 'south': 'f', 'east': 'f', 'west': 'f', 'up': 'f', 'down': 'f'}, uv={'north': [0, 0, 8, 9]}),
                          element([7.5, 0, 8], [8.5, 5, 11], {'all': 'f'})], {'i': 'photo', 'f': 'frame'}, 'photo')
    m['photo_1'] = model([element([4, 0, 3], [12, 1, 12], {'up': 'f', 'down': 'i', 'north': 'f', 'south': 'f', 'east': 'f', 'west': 'f'}, uv={'down': [0, 0, 8, 9]})], {'i': 'photo', 'f': 'frame'}, 'frame')
    m['sheet_0'] = model([element([3, 0, 2], [13, 0.25, 14], {'up': 's', 'down': 'c'}, uv={'up': [0, 0, 10, 12]})], {'s': 'sheet', 'c': 'cream'}, 'sheet')
    m['coat_0'] = model([element([2, 0, 3], [14, 2, 13], {'all': 'c'}), element([3, 2, 4], [13, 3, 12], {'all': 'c'})], {'c': 'coat'}, 'coat')
    for i in range(16):
        m[f'routine_{i}'] = model([element([2, 0, 2], [14, 0.25, 14], {'up': 'i'}, uv={'up': [0, 0, 16, 16]})], {'i': NS + f'item/read_routine_{i}'}, 'i')
    for i in range(3):
        m[f'sign_{i}'] = model([element([0, 0, 14], [16, 16, 16], {'north': 'f', 'south': 'g', 'east': 'g', 'west': 'g', 'up': 'g', 'down': 'g'}, uv={'north': [0, 0, 16, 16]})],
                               {'f': f'fascia_{i}', 'g': 'pole'}, f'fascia_{i}')
    # A pole a person's height, a collar at its foot, and the flag standing out from one side of it: the same picture whichever way it is met.
    m['stop_0'] = model([element([7, 0, 7], [9, 32, 9], {'all': 'p', 'down': None}),
                         element([6, 0, 6], [10, 2, 10], {'all': 'p', 'down': None}, uv={**{f: [6, 0, 10, 2] for f in ('north', 'south', 'east', 'west')}, 'up': [6, 6, 10, 10]}),
                         element([9, 19, 7.5], [19, 31, 8.5], {'north': 'f', 'south': 'f', 'east': 'p', 'up': 'p', 'down': 'p'},
                                 uv={'north': [0, 0, 10, 12], 'south': [0, 0, 10, 12], 'east': [0, 0, 1, 12], 'up': [0, 0, 10, 1], 'down': [0, 0, 10, 1]})],
                        {'p': 'pole', 'f': 'flag'}, 'flag')
    # 0.4.827: a sash's cell. The room behind is a picture four pixels back in the wall; the box, the bars and the sill are paint and stone.
    for i, look in enumerate(SASH_LOOKS):
        for low, part in enumerate(('high', 'low')):
            m[f'sash_{2 * i + low}'] = model(sash_frame(low), {'w': 'sash_paint', 'g': f'sash_{look}_{part}', 's': 'minecraft:block/smooth_stone'}, 'sash_paint')
    m['sash_8'] = model([element([0, 0, 4], [16, 16, 16], {'all': 'w', 'north': 'g'}), element([0, 0, 1], [2, 16, 4], {'all': 'w'}), element([14, 0, 1], [16, 16, 4], {'all': 'w'}),
                         element([2, 13, 1], [14, 16, 4], {'all': 'w'}), element([2, 0, 1], [14, 2, 4], {'all': 'w'}),
                         element([5.5, 2, 3], [6.5, 13, 4], {'all': 'w', 'up': None, 'down': None}), element([9.5, 2, 3], [10.5, 13, 4], {'all': 'w', 'up': None, 'down': None})],
                        {'w': 'sash_paint', 'g': 'fanlight'}, 'sash_paint')
    for i, paint in enumerate(DOORS):
        for high, part in enumerate(('low', 'high')):
            leaf = [element([0, 0, 3], [16, 16, 16], {'all': 'w', 'north': 'd'}), element([0, 0, 1], [2, 16, 3], {'all': 'w'}), element([14, 0, 1], [16, 16, 3], {'all': 'w'})]
            leaf += [element([5, 0, 2.5], [11, 2, 3], {'all': 'b', 'south': None}), element([7, 5, 2], [9, 9, 3], {'all': 'b', 'south': None})] if high else \
                [element([2, 0, 2], [14, 1, 3], {'all': 'b', 'south': None}), element([3, 13, 1.5], [4.5, 14.5, 3], {'all': 'b', 'south': None})]
            m[f'front_{2 * i + high}'] = model(leaf, {'w': 'sash_paint', 'd': f'door_{paint}_{part}', 'b': 'brass'}, f'door_{paint}_{part}')
    m['rota_0'] = model([element([3, 2, 15.5], [13, 14, 16], {'north': 'r', 'south': 'r', 'east': 'r', 'west': 'r', 'up': 'r', 'down': 'r'}, uv={'north': [0, 0, 10, 12]})], {'r': 'rota'}, 'rota')
    m['cloth_0'] = model([element([0, 0, 0], [16, 0.5, 16], {'up': 'c', 'down': 'c', 'north': 'c', 'south': 'c', 'east': 'c', 'west': 'c'}, rot={'origin': [8, 0, 8], 'axis': 'y', 'angle': 22.5})], {'c': 'cloth_rumpled'}, 'cloth_rumpled')
    m['cloth_1'] = model([element([0, 0, 0], [16, 0.5, 16], {'up': 'c', 'down': 'c', 'north': 'c', 'south': 'c', 'east': 'c', 'west': 'c'})], {'c': 'cloth'}, 'cloth')
    m['cloth_2'] = model([element([0, 0, 0], [16, 0.5, 16], {'up': 'c', 'down': 'c', 'north': 'c', 'south': 'c', 'east': 'c', 'west': 'c'})] +
                         [element([x, 0.5, 4], [x + 6, 1, 10], {'up': 'p', 'north': 'w', 'south': 'w', 'east': 'w', 'west': 'w'}, uv={'up': [0, 0, 6, 6]}) for x in (1, 9)],
                         {'c': 'cloth', 'p': 'plate', 'w': 'cream'}, 'cloth')
    base = element([3, 0, 4], [13, 3, 12], {'all': 'k', 'up': 'd'}, uv={'up': [3, 4, 13, 12]})
    m['phone_0'] = model([base, element([2.5, 3, 6], [13.5, 5, 8], {'all': 'k'})], {'k': 'bakelite', 'd': 'dial'}, 'bakelite')
    m['phone_1'] = model([base, element([12, 0, 12], [15, 2, 15.5], {'all': 'k'}), element([3, 0, 13], [11, 2, 15], {'all': 'k'})], {'k': 'bakelite', 'd': 'dial'}, 'bakelite')
    # 0.4.370: the cradle empty while the resident has the receiver at their ear; the receiver itself, for their hand.
    m['phone_2'] = model([base, element([3, 3, 6], [4, 4, 8], {'all': 'k'}), element([12, 3, 6], [13, 4, 8], {'all': 'k'})], {'k': 'bakelite', 'd': 'dial'}, 'bakelite')
    m['receiver'] = model([element([2.5, 0, 7], [13.5, 2, 9], {'all': 'k'}), element([2.5, 2, 7], [4.5, 3, 9], {'all': 'k'}), element([11.5, 2, 7], [13.5, 3, 9], {'all': 'k'})], {'k': 'bakelite'}, 'bakelite')
    # Iris's tin: shut; open with the sleeve on its needles bunched in it and the lid leant against the back; open with only the bits.
    can = element([4, 0, 4], [12, 4, 12], {'north': 's', 'south': 's', 'east': 's', 'west': 's', 'down': 's', 'up': 'i'}, uv={'up': [4, 4, 12, 12]})
    m['tin_0'] = model([element([4, 0, 4], [12, 4, 12], {'all': 's'}), element([3.5, 4, 3.5], [12.5, 5, 12.5], {'north': 's', 'south': 's', 'east': 's', 'west': 's', 'down': 's', 'up': 'l'}, uv={'up': [0, 0, 9, 9]})],
                       {'s': 'tin_side', 'l': 'tin_lid', 'i': 'tin_in'}, 'tin_lid')
    lid = element([3.5, 0, 12.5], [12.5, 9, 13.5], {'north': 'l', 'south': 's', 'east': 's', 'west': 's', 'up': 's', 'down': 's'}, uv={'north': [0, 0, 9, 9]}, rot={'origin': [8, 0, 13], 'axis': 'x', 'angle': 22.5})
    m['tin_1'] = model([can, lid, element([5, 3, 5], [11, 5, 10], {'all': 'w'}), element([6, 4.5, 4], [6.5, 5, 12], {'all': 'n'}), element([9, 4.5, 4], [9.5, 5, 12], {'all': 'n'})],
                       {'s': 'tin_side', 'l': 'tin_lid', 'i': 'tin_in', 'w': 'wool', 'n': 'needle'}, 'tin_lid')
    m['tin_2'] = model([can, lid], {'s': 'tin_side', 'l': 'tin_lid', 'i': 'tin_in'}, 'tin_lid')
    m['ticket_0'] = model([element([3, 0, 4], [13, 0.25, 12], {'up': 'e', 'down': 'e', 'north': 'e', 'south': 'e', 'east': 'e', 'west': 'e'}, uv={'up': [0, 0, 10, 8], 'down': [0, 8, 10, 16]}),
                           element([9, 0.25, 5], [14, 0.5, 8], {'up': 't', 'down': 't', 'north': 't', 'south': 't', 'east': 't', 'west': 't'}, uv={'up': [0, 0, 5, 3]}, rot={'origin': [11, 0, 6], 'axis': 'y', 'angle': -22.5})],
                          {'e': 'envelope', 't': 'ticket'}, 'envelope')
    # The sleeve along the armchair's right arm (arm tops at 12 in the cell below, so -4 here), its two needles through the last row.
    sleeve = [element([13, -4, 2], [16, -3.25, 13], {'all': 'w'}, uv={'up': [0, 0, 3, 11]}), element([12.5, -3.25, 12], [16.5, -3, 12.5], {'all': 'n'}), element([12.5, -3.25, 13], [16.5, -3, 13.5], {'all': 'n'})]
    m['sleeve_0'] = model(sleeve, {'w': 'wool', 'n': 'needle'}, 'wool')
    m['sleeve_1'] = model([element([3, -8, 3], [13, -6, 12], {'up': 'f', 'north': 'w', 'south': 'w', 'east': 'w', 'west': 'w', 'down': 'w'}, uv={'up': [0, 0, 10, 9]})], {'f': 'knit_folded', 'w': 'wool'}, 'knit_folded')
    m['sleeve_2'] = model([element([3, 0, 2], [13, 0.75, 13], {'all': 'w'}, uv={'up': [0, 0, 10, 11]}), element([2.5, 0.75, 12], [13.5, 1, 12.5], {'all': 'n'}), element([2.5, 0.75, 13], [13.5, 1, 13.5], {'all': 'n'})],
                          {'w': 'wool', 'n': 'needle'}, 'wool')
    # 0.4.633: the agent's clipboard, the form clipped to hardboard under a steel clip.
    m['clipboard'] = model([element([3, 0, 1], [13, 0.5, 15], {'all': 'h'}, uv={'up': [3, 1, 13, 15], 'down': [3, 1, 13, 15]}),
                            element([3.5, 0.5, 1.5], [12.5, 0.75, 13.5], {'up': 'f', 'down': 'f', 'north': 'b', 'south': 'b', 'east': 'b', 'west': 'b'}, uv={'up': [3, 2, 13, 14]}),
                            element([6, 0.5, 13], [10, 1.5, 14.5], {'all': 'n'})],
                           {'h': 'hardboard', 'f': 'form', 'b': 'form_back', 'n': 'needle'}, 'hardboard')
    # 0.4.633: the application on the mat, face up (0) or turned face down (1); a sheet lying a little askew where it fell through the door.
    sheet_rot = {'origin': [8, 0, 8], 'axis': 'y', 'angle': 22.5}
    m['application_0'] = model([element([3, 0, 2], [13, 0.25, 14], {'up': 'f', 'down': 'b', 'north': 'b', 'south': 'b', 'east': 'b', 'west': 'b'}, uv={'up': [3, 2, 13, 14], 'down': [3, 2, 13, 14]}, rot=sheet_rot)],
                               {'f': 'form', 'b': 'form_back'}, 'form')
    m['application_1'] = model([element([3, 0, 2], [13, 0.25, 14], {'up': 'b', 'down': 'f', 'north': 'b', 'south': 'b', 'east': 'b', 'west': 'b'}, uv={'up': [3, 2, 13, 14], 'down': [3, 2, 13, 14]}, rot=sheet_rot)],
                               {'f': 'form', 'b': 'form_back'}, 'form_back')
    m['application_2'] = model([element([3, 0, 2], [13, 0.25, 14], {'up': 'f', 'down': 'b', 'north': 'b', 'south': 'b', 'east': 'b', 'west': 'b'}, uv={'up': [3, 2, 13, 14], 'down': [3, 2, 13, 14]}, rot=sheet_rot)],
                               {'f': 'form_signed', 'b': 'form_back'}, 'form_signed')
    # 0.4.637, the aftermath: the forwarding card on the mat, smaller than the form and turned the other way, as if dropped in passing.
    card_rot = {'origin': [8, 0, 8], 'axis': 'y', 'angle': -22.5}
    m['application_3'] = model([element([4, 0, 5], [12, 0.25, 11], {'up': 'c', 'down': 'k', 'north': 'k', 'south': 'k', 'east': 'k', 'west': 'k'}, uv={'up': [4, 5, 12, 11], 'down': [4, 5, 12, 11]}, rot=card_rot)],
                               {'c': 'forwarding', 'k': 'form_back'}, 'forwarding')

    # 0.4.636, E4: two cups on the kitchen table, one at each chair, handles turned out; stage 1, theirs drunk, the reader's still full.
    def cup(x0, z0, handle_south, top):
        x1, z1 = x0 + 4, z0 + 4
        hz = (z1, z1 + 1.5) if handle_south else (z0 - 1.5, z0)
        outer = (z1 + 1, z1 + 1.5) if handle_south else (z0 - 1.5, z0 - 1)
        return [element([x0, 0, z0], [x1, 5, z1], {'north': 'm', 'south': 'm', 'east': 'm', 'west': 'm', 'down': 'm', 'up': top}, uv={'up': [0, 0, 4, 4], 'north': [0, 0, 4, 5], 'south': [0, 0, 4, 5], 'east': [0, 0, 4, 5], 'west': [0, 0, 4, 5]}),
                element([x0 + 1.5, 3.5, hz[0]], [x0 + 2.5, 4, hz[1]], {'all': 'm'}),
                element([x0 + 1.5, 1, hz[0]], [x0 + 2.5, 1.5, hz[1]], {'all': 'm'}),
                element([x0 + 1.5, 1.5, outer[0]], [x0 + 2.5, 3.5, outer[1]], {'all': 'm'})]
    for stage, theirs in ((0, 'f'), (1, 'e')):
        m[f'cups_{stage}'] = model(cup(2, 6, True, theirs) + cup(10, 6, False, 'f'), {'m': 'mug', 'f': 'mug_full', 'e': 'mug_empty'}, 'mug')
    return m


KINDS = ['book', 'shelf', 'box', 'glass', 'mirror', 'tank', 'photo', 'sheet', 'coat', 'routine', 'sign', 'stop', 'rota', 'cloth', 'phone', 'tin', 'ticket', 'sleeve', 'application', 'cups', 'sash', 'front']
STAGES = {'book': 2, 'box': 4, 'glass': 2, 'mirror': 2, 'tank': 2, 'photo': 2, 'routine': 16, 'sign': 3, 'cloth': 3, 'phone': 3, 'tin': 3, 'sleeve': 3, 'application': 4, 'cups': 2, 'sash': 9, 'front': 8}
FACING_Y = {'north': 0, 'east': 90, 'south': 180, 'west': 270}
MAX_STAGE = 16
DISPLAY = {
    'gui': {'rotation': [30, 225, 0], 'translation': [0, 2, 0], 'scale': [0.8, 0.8, 0.8]},
    'ground': {'rotation': [0, 0, 0], 'translation': [0, 3, 0], 'scale': [0.4, 0.4, 0.4]},
    'fixed': {'rotation': [0, 0, 0], 'translation': [0, 0, 0], 'scale': [0.6, 0.6, 0.6]},
    'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 2.5, 0], 'scale': [0.45, 0.45, 0.45]},
    'thirdperson_lefthand': {'rotation': [75, 45, 0], 'translation': [0, 2.5, 0], 'scale': [0.45, 0.45, 0.45]},
    'firstperson_righthand': {'rotation': [20, 45, 0], 'translation': [0, 2, 0], 'scale': [0.7, 0.7, 0.7]},
    'firstperson_lefthand': {'rotation': [20, 225, 0], 'translation': [0, 2, 0], 'scale': [0.7, 0.7, 0.7]},
}
# The receiver in the resident's hand: solved for the phone gesture (the arm up beside the head, xRot -2.85, yRot -0.1, zRot 0.1),
# so it runs from the hand at the temple down the side of the face to the mouth, its cups toward the head.
RECEIVER_DISPLAY = dict(DISPLAY, thirdperson_righthand={'rotation': [146.7, 8.1, 92.8], 'translation': [-4.19, -3.64, 4.32], 'scale': [0.55, 0.55, 0.55]},
                        thirdperson_lefthand={'rotation': [146.7, 8.1, 92.8], 'translation': [-4.19, -3.64, 4.32], 'scale': [0.55, 0.55, 0.55]})
# 0.4.633: the clipboard held upright against the forearm, its face out, the way it is carried round a flat.
CLIPBOARD_DISPLAY = dict(DISPLAY, thirdperson_righthand={'rotation': [0, 0, 0], 'translation': [0, 1, -1], 'scale': [0.6, 0.6, 0.6]},
                         thirdperson_lefthand={'rotation': [0, 0, 0], 'translation': [0, 1, -1], 'scale': [0.6, 0.6, 0.6]})
# 0.4.846: whatever is flat (what a morning needs, the drawing, the ticket, the knitting, the photograph) was a thin slanting diamond in the slot, the
# drawing's face on its head. It is seen straight on there now, a pixel of it to a pixel of the slot, as the game shows its own flat things.
FLAT = {'sheet': ([90, 0, 0], 0), 'ticket': ([90, 0, 0], 0), 'sleeve': ([90, 180, 0], 0), 'photo': ([0, 180, 0], 3), **{f'routine_{i}': ([90, 0, 0], 0) for i in range(16)}}   # turned so, and lifted so far
DISPLAYS = {'receiver': RECEIVER_DISPLAY, 'form': CLIPBOARD_DISPLAY,
            **{name: dict(DISPLAY, gui={'rotation': turn, 'translation': [0, up, 0], 'scale': [1, 1, 1]}) for name, (turn, up) in FLAT.items()}}
# What a reader carries: the routine item by its number (custom model data 1-16), the coat (17), the drawing (18), the photograph (19);
# 0.4.369, the train ticket (20) and Iris's sleeve (21); 0.4.370, the landline's receiver in the resident's hand (22); 0.4.633, the agent's
# clipboard form (23).
CARRIED = [(f'routine_{i}', f'routine_{i}') for i in range(16)] + [('coat', 'coat_0'), ('sheet', 'sheet_0'), ('photo', 'photo_0'), ('ticket', 'ticket_0'), ('sleeve', 'sleeve_2'), ('receiver', 'receiver'), ('form', 'clipboard')]
NAMES = {'sp_fitting': 'Things in the Flat', 'sp_brick': 'Stock Brick', 'sp_party': 'Papered Brick', 'sp_paving': 'Paving Slab', 'sp_road': 'Road', 'sp_kerb': 'Curb',
         'sp_shopfront': 'Painted Shopfront', 'sp_paper': 'Faded Wallpaper', 'sp_kitchen': 'Kitchen Tiles', 'sp_carpet': 'Worn Carpet',
         'sp_lino': 'Checkered Lino', 'sp_tile': 'Avocado Tile', 'sp_ceiling': 'Artex Ceiling', 'sp_launderette': 'Launderette Floor'}
ITEM_NAMES = {'item.the_oldest_house.sp_carried': 'Something of Theirs'}


def files():
    out = {}
    for name in materials():
        out[f'models/block/sp_{name}.json'] = {'parent': 'minecraft:block/cube_all', 'textures': {'all': NS + f'block/sp_{name}'}}
        out[f'blockstates/sp_{name}.json'] = {'variants': {'': {'model': NS + f'block/sp_{name}'}}}
    # 0.4.839: the wall between the flat and the stair, one block thick: brick, papered on the side it faces west.
    out['models/block/sp_party.json'] = {'parent': 'minecraft:block/cube', 'textures': {
        'particle': NS + 'block/sp_paper', 'west': NS + 'block/sp_paper', **{side: NS + 'block/sp_brick' for side in ('north', 'south', 'east', 'up', 'down')}}}
    out['blockstates/sp_party.json'] = {'variants': {'': {'model': NS + 'block/sp_party'}}}
    for key, obj in fitting_models().items():
        out[f'models/block/second/{key}.json'] = obj
    variants = {}
    for kind in KINDS:
        for facing, y in FACING_Y.items():
            for stage in range(MAX_STAGE):
                drawn = stage if stage < STAGES.get(kind, 1) else 0
                v = {'model': NS + f'block/second/{kind}_{drawn}'}
                if y:
                    v['y'] = y
                variants[f'facing={facing},kind={kind},stage={stage}'] = v
    out['blockstates/sp_fitting.json'] = {'variants': variants}
    for name, parent in CARRIED:
        held = DISPLAYS.get(name, DISPLAY); boxes = out[f'models/block/second/{parent}.json']['elements']
        out[f'models/item/sp_carried_{name}.json'] = {'parent': NS + f'block/second/{parent}', **({'gui_light': 'front'} if name in FLAT else {}),
                                                      'display': held if name in FLAT else {**held, 'gui': in_slot(boxes, held['gui'])}}
    out['models/item/sp_carried.json'] = {'parent': NS + 'item/sp_carried_coat',
                                          'overrides': [{'predicate': {'custom_model_data': i + 1}, 'model': NS + f'item/sp_carried_{name}'} for i, (name, _) in enumerate(CARRIED)]}
    return out


def main():
    check = argparse.ArgumentParser()
    check.add_argument('--check', action='store_true')
    check = check.parse_args().check
    images, data = textures(), files()
    # 0.4.840 (docs/TILES_0_4_840.md): what is lighter or darker in these stands at another place in each square: they are laid in all four turns.
    looks.turned(data, 'sp_ceiling', 'sp_road')
    models = fitting_models()
    for kind in KINDS:
        for stage in range(STAGES.get(kind, 1)):
            assert f'{kind}_{stage}' in models, (kind, stage)
    for key, obj in models.items():
        for tex in obj['textures'].values():
            if tex.startswith('minecraft:'):
                continue
            if '/second/' in tex:
                assert f'block/second/{tex.split("second/")[1]}.png' in images, (key, tex)
            else:
                assert (A / 'textures' / (tex.split(':')[1] + '.png')).exists(), (key, tex)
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
    wanted = {**{f'block.the_oldest_house.{k}': v for k, v in NAMES.items()}, **ITEM_NAMES}
    for key, name in wanted.items():
        if check:
            assert lang.get(key) == name, key
        else:
            lang[key] = name
    if not check:
        lang_path.write_text(flicker.dumps(lang, indent=2, ensure_ascii=False) + '\n')
    print(('Verified' if check else 'Drew') + f" the flat: {len(images)} textures, {len(data)} models and states.")


if __name__ == '__main__':
    main()

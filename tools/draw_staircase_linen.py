#!/usr/bin/env python3
"""The linen of the household off the great staircase, drawn again (0.4.847): thirty-nine kinds of block leak_prop, and seven things a hand holds.

The beds, the airing cupboard, the washing and the yard of Ruth, Jonah, Mara and Bell had been boxes of the game's own wool, planks and iron, a picture of
sixteen pixels squeezed onto every side of them however small, so that a sock was finer than the wall behind it and a basket was a crate. Here a pixel of a
picture is a pixel of the model, and each thing has its own shape: an iron bedstead with brass knobs, a mattress in striped ticking, two pillows with or without
their cases; a cupboard open to the room, its slatted shelf over a copper tank in a quilted jacket; a wicker basket with linen in it and over its rim; a sheet
held up by one end and by both, folded in four, or folded by one reader alone with a crease; socks with a heel, a toe and a ribbed cuff, the odd one with a pale
band; shirts folded, shirts on the line by their shoulders, and the same shirts dark and dripping after the rain; a red blanket with a pale stripe; a clothes
horse on which no rail is free; a page of somebody's handwriting.

Kinds that are one thing before and after a chore are built from the same boxes and differ only in what the chore changed. The two halves of a bed run on into
each other, and so does the line from cell to cell. What the rooms and the notes say of a thing is what is drawn: Ruth's towel is wet at one end, the shopping
list sticks out of the trousers' pocket, one sleeve in the basket of dry shirts is still damp.

A piece stays where it stood: labyrinth/StaircaseLeakRooms.java and labyrinth/StaircaseHouseholdRooms.java put them there, some of them on a bed or a chair in
the cell below. Run with '--check' to confirm the committed files.
"""
import math
import random
from PIL import Image
from boxwork import Boxwork, art, put
from redrawn import finish, flat, in_slot, tone

HOME = 'block/staircase_linen/'
WORKS, MODELS = [], {}


# ------------------------------------------------------------------------------------------------ colors
IRON, BRASS = '#d5d3c9', '#bf974a'
FRESH, OLDER = '#edebe4', '#c9c5b9'
TICK, TICK_LINE = '#ddd3c0', '#7f8a9a'
WOOL = '#8ea3ab'
FEATHER, CASE, CASE_BLUE = '#cbb48e', '#ebe8df', '#6b93bd'
FADED = '#9db0bd'


# ------------------------------------------------------------------------------------------------ boxes
class Work(Boxwork):
    """A sheet of the family. What lies on top is drawn here as a map, north above and west on the left, for most of these things are looked down on."""
    def __init__(self, name):
        super().__init__(HOME + name); WORKS.append(self)

    @staticmethod
    def _map(v):
        return (lambda w, h: v(w, h).rotate(180)) if callable(v) else v.rotate(180) if isinstance(v, Image.Image) else v

    def b(self, x0, y0, z0, x1, y1, z1, all_=None, **faces):
        """A box whose underside is left out unless it is named."""
        faces['up'] = self._map(faces.get('up', all_)); faces['down'] = faces.get('down')
        return self.box(x0, y0, z0, x1, y1, z1, all_, **faces)

    def kind(self, name, *elements):
        every = []

        def level(of):
            for e in of:
                level(e) if isinstance(e, (list, tuple)) else every.append(e)
        level(elements); self.piece(name, every, particle=True, occlusion=False)


def leaning(axis, angle, x, y, z):
    return {'origin': [x, y, z], 'axis': axis, 'angle': angle}


# ------------------------------------------------------------------------------------------------ painters
def even(base, spread=1):
    return lambda w, h: flat(w, h, base, f'{base} {w} {h}', spread)


def edged(base, light=9, dark=-16, spread=1):
    """Cloth, wood or copper seen from the side: its upper edge in the light, its lower one in shadow."""
    def paint(w, h):
        im = flat(w, h, base, f'{base} {w} {h}', spread)
        for x in range(w):
            if h > 1:
                put(im, x, 0, tone(base, light)); put(im, x, h - 1, tone(base, dark))
        return im
    return paint


def layers(base, *lines):
    """Folded linen seen from the side: a light row and a shaded one for every fold, `lines` rows in a color of their own (a hem's stripe)."""
    told = dict(lines)

    def paint(w, h):
        im = Image.new('RGBA', (w, h))
        for y in range(h):
            for x in range(w):
                put(im, x, y, told.get(y) or tone(base, 6 if (h - y) % 2 == 0 else -24))
        return im
    return paint


def mirrored(im):
    return im.transpose(Image.FLIP_LEFT_RIGHT)


def covered(boxes):
    """The cells of a picture that some box of a piece takes up; a face between two of them is seen by nobody."""
    return {(i, j) for a, b, c, d in boxes for i in range(a, c) for j in range(b, d)}


def run(im, points, k, upright=False):
    """A side one pixel wide whose colors go on from the edge of the picture beside it, `k` shades off: one pixel for each of `points`."""
    out = Image.new('RGBA', (1, len(points)) if upright else (len(points), 1))
    for i, at in enumerate(points):
        put(out, *((0, i) if upright else (i, 0)), tone(im.getpixel(at), k))
    return out


def cut(work, x, y, z, seen, boxes):
    """Something lying flat, one pixel thick, drawn whole as a map `seen` with its corner at x, z, and put together of boxes (left, back, right, front on that map)."""
    e, there = [], covered(boxes)
    for a, b, c, d in boxes:
        ends = {'north': [(i, b) for i in range(c - 1, a - 1, -1)], 'south': [(i, d - 1) for i in range(a, c)], 'west': [(a, j) for j in range(b, d)], 'east': [(c - 1, j) for j in range(d - 1, b - 1, -1)]}
        step = {'north': (0, -1), 'south': (0, 1), 'west': (-1, 0), 'east': (1, 0)}
        sides = {f: None if all((i + step[f][0], j + step[f][1]) in there for i, j in at) else run(seen, at, -14) for f, at in ends.items()}
        e.append(work.b(x + a, y, z + b, x + c, y + 1, z + d, None, up=seen.crop((a, b, c, d)), **sides))
    return e


def hang(work, x, y, z0, z1, front, back, boxes, toward='north'):
    """Something hanging, drawn whole from its front (which looks `toward` one side) and from its back, its lower corner at x, y, and put together of boxes
    (left, top, right, bottom as one sees them from the south)."""
    e, there = [], covered(boxes); w, h = front.size; south, north = (back, front) if toward == 'north' else (front, back)
    for a, b, c, d in boxes:
        sides = {'south': south.crop((a, b, c, d)), 'north': north.crop((w - c, b, w - a, d))}
        for f, i, di in (('west', a, -1), ('east', c - 1, 1)):
            if not all((i + di, j) in there for j in range(b, d)):
                sides[f] = run(south, [(i, j) for j in range(b, d)], -6, upright=True)
        for f, j, dj, k in (('up', b, -1, 8), ('down', d - 1, 1, -24)):
            if not all((i, j + dj) in there for i in range(a, c)):
                sides[f] = run(south, [(i, j) for i in range(a, c)], k)
        e.append(work.b(x + a, y + h - d, z0, x + c, y + h - b, z1, None, **{'up': None, 'down': None, **sides}))
    return e


# ------------------------------------------------------------------------------------------------ the bed
BED = Work('bed')


def iron_post(w, h):
    """Painted iron, light down its left side; the foot of the post is a dark caster."""
    im = Image.new('RGBA', (w, h))
    for y in range(h):
        put(im, 0, y, tone(IRON, 4 if y % 5 else -4))
    put(im, 0, h - 1, '#4a4540')
    return im


def iron_lying(w, h):
    im = Image.new('RGBA', (w, h))
    for x in range(w):
        for y in range(h):
            put(im, x, y, tone(IRON, (10 if y == 0 else -18) if h > 1 else 2))
    return im


iron_top = even(tone(IRON, 10), 0)


def knob(w, h):
    return art('hb\nbd', {'h': tone(BRASS, 44), 'b': BRASS, 'd': tone(BRASS, -40)})


def bed_frame(head):
    """Iron: two posts with brass knobs, a rail with an arch in its middle, three bars, and the long rails that carry the mattress over to the other half."""
    b = BED.b; e = []; z, low, knobs, foot = (.5, 5, 12, 0) if head else (14.5, 2, 7, 14)
    for x in (.5, 14.5):
        e += [b(x, 0, z, x + 1, knobs, z + 1, iron_post, up=None), b(x - .5, knobs, foot, x + 1.5, knobs + 2, foot + 2, knob, down=knob)]
    e += [b(1.5, knobs - 2, z, 4.5, knobs - 1, z + 1, iron_lying, down=iron_lying), b(11.5, knobs - 2, z, 14.5, knobs - 1, z + 1, iron_lying, down=iron_lying)] if head else \
         [b(1.5, knobs - 1, z, 4.5, knobs, z + 1, iron_lying, down=iron_lying), b(11.5, knobs - 1, z, 14.5, knobs, z + 1, iron_lying, down=iron_lying)]
    top = knobs - 1 if head else knobs
    e += [b(4.5, top, z, 11.5, top + 1, z + 1, iron_lying, down=iron_lying), b(1.5, low, z, 14.5, low + 1, z + 1, iron_lying)]
    e += [b(x, low + 1, z + .25, x + 1, top, z + .75, iron_lying, up=None) for x in (4.5, 7.5, 10.5)]
    e += [b(x, 2, 1.5, x + 1, 4, 16, iron_lying, up=iron_top, north=None, south=None) if head else b(x, 2, 0, x + 1, 4, 14.5, iron_lying, up=iron_top, north=None, south=None) for x in (.5, 14.5)]
    return e


def ticking(first, length):
    """The mattress from above, `first` the row of it that this half begins with: stripes along it, and buttons drawn down into the feathers."""
    im = flat(13, length, TICK, f'tick {first}', 1)
    for z in range(length):
        for x in (0, 3, 6, 9, 12):
            put(im, x, z, TICK_LINE if x not in (0, 12) else tone(TICK_LINE, 26 if x == 0 else 4))
    for row in (5, 12, 19, 26):
        z = row - first
        if 0 <= z < length:
            for x in (4, 8):
                put(im, x, z, '#5d5650'); put(im, x + (1 if x == 4 else -1), z, tone(TICK, -26))
                if z + 1 < length:
                    put(im, x, z + 1, tone(TICK, -20))
    return im


def ticking_side(first, w, h=4):
    im = flat(w, h, tone(TICK, -4), f'tick side {first}', 1)
    for x in range(w):
        if (x + first) % 3 == 0:
            for y in range(h):
                put(im, x, y, tone(TICK_LINE, 4))
        put(im, x, 0, tone(TICK_LINE, 26)); put(im, x, h - 1, tone(TICK, -40))
    return im


def bare(head):
    z0, z1, first = (2, 16, 2) if head else (0, 14, 16); side = ticking_side(first, 14); end = ticking_side(0, 13)
    return [BED.b(1.5, 3, z0, 14.5, 7, z1, None, up=ticking(first, 14), west=side, east=mirrored(side), **{'north' if head else 'south': end})]


BARS = {25: '#dfd8c6', 26: '#dfd8c6', 28: '#dfd8c6'}


def wool_top(first, length):
    """Woven wool drawn tight: small gaps in its weave at even distances, and near the foot two bars across it."""
    im = flat(14, length, WOOL, f'wool {first}', 1)
    for z in range(length):
        g = z + first
        for x in range(14):
            if g % 2 == 0 and (x + g // 2 % 2 * 2) % 4 == 1:
                put(im, x, z, tone(WOOL, -9))
            if g in BARS:
                put(im, x, z, BARS[g])
        put(im, 0, z, tone(im.getpixel((0, z)), 12)); put(im, 13, z, tone(im.getpixel((13, z)), -14))
    return im


def wool_side(first, w, h):
    im = flat(w, h, tone(WOOL, -2), f'wool side {first}', 1)
    for x in range(w):
        for y in range(h):
            if x + first in BARS:
                put(im, x, y, BARS[x + first])
        put(im, x, h - 1, tone(im.getpixel((x, h - 1)), -18))
    return im


def turned_down(w, h):
    """The older sheet turned down over the blanket, a faded line along its hem."""
    im = flat(w, h, tone(OLDER, 8), 'turned down', 1)
    for x in range(w):
        put(im, x, 1, FADED)
    return im


def pillow_face(base, stripes=None):
    """A pillow's front or top: light along its upper seam, dull along the lower and the right one. `stripes` is how far from a stripe its left side lies."""
    def paint(w, h):
        im = flat(w, h, base, f'pillow {base} {w} {h}', 1)
        for x in range(w):
            for y in range(h):
                if stripes is not None and (x + stripes) % 3 == 0:
                    put(im, x, y, CASE_BLUE)
                if h > 1 and y == h - 1 or w > 1 and x == w - 1:
                    put(im, x, y, tone(im.getpixel((x, y)), -16))
                elif h > 1 and y == 0:
                    put(im, x, y, tone(im.getpixel((x, y)), 10))
        return im
    return paint


def pillows(look):
    """Two of them, one lying and one leaning on the head rail: bare feather ticking, or each in its case, or the upper one in the striped case."""
    b = BED.b; base = FEATHER if look == 'made' else CASE; plain = pillow_face(base); lean = leaning('x', -22.5, 8, 9, 4)
    e = [b(2, 7, 2, 14, 9, 7, plain), b(2.5, 9, 3, 13.5, 9.5, 6, plain, north=None)]
    for x0, y0, z0, x1, y1, z1 in ((3, 9, 4, 13, 13, 6), (4, 10, 6, 12, 12, 6.5)):
        front = pillow_face(base, x0 - 1) if look == 'striped' else plain; side = pillow_face(base, 1) if look == 'striped' else plain
        e.append({**b(x0, y0, z0, x1, y1, z1, front, west=side, east=side, north=front if z0 == 4 else None), 'spin': lean})
    return e


def made(head, look=None):
    b = BED.b
    if not head:
        side = wool_side(16, 15, 5)
        return [b(1, 3, 0, 15, 7.5, 14.25, None, up=wool_top(16, 15), west=side, east=mirrored(side), south=wool_side(0, 14, 5))]
    side = wool_side(7, 9, 5); under = edged(OLDER, 4, -22)
    return [b(1.5, 3, 2, 14.5, 7, 7, under, up=even(OLDER), south=None), b(1, 3, 7, 15, 7.5, 16, None, up=wool_top(7, 9), north=under, west=side, east=mirrored(side)),
            b(.5, 5, 6, 15.5, 8, 9, under, up=turned_down)] + pillows(look)


BED.kind('bed_head_bare', bed_frame(True), bare(True))
BED.kind('bed_foot_bare', bed_frame(False), bare(False))
BED.kind('bed_foot_made', bed_frame(False), made(False))
for look in ('made', 'plain', 'striped'):
    BED.kind(f'bed_head_{look}', bed_frame(True), made(True, look))


# ------------------------------------------------------------------------------------------------ the airing cupboard
AIRING = Work('airing')
BOARD, SLAT, COPPER, JACKET, STRAP = '#7d5d3a', '#c2a272', '#b9683f', '#8a97a3', '#5f6b78'


def boards(w, h):
    """Upright boards, three pixels wide, a dark joint between them."""
    im = Image.new('RGBA', (w, h))
    for x in range(w):
        for y in range(h):
            put(im, x, y, tone(BOARD, -34 if x % 4 == 3 else (4, 0, -4)[x % 4] + (-7 if (x // 4 * 5 + y) % 11 in (0, 1, 2) else 0)))
    return im


def board_edge(w, h):
    return edged(tone(BOARD, 20), 8, -14, 0)(w, h)


def slat(w, h):
    """One slat from above: pale wood, its grain a stroke or two along it."""
    rnd = random.Random(f'slat {w} {h}'); im = flat(w, h, SLAT, f'slat {w} {h}', 1)
    for x in range(w):
        for _ in range(2):
            y = rnd.randrange(h)
            for k in range(rnd.randint(2, 4)):
                put(im, x, y + k, tone(SLAT, -13))
    return im


def pipe(w, h):
    """Copper standing up: light down one side; at even heights the ring of a joint."""
    im = Image.new('RGBA', (w, h))
    for x in range(w):
        for y in range(h):
            put(im, x, y, tone(COPPER, (22, -22)[x % 2] if y % 8 != 5 else (50, 8)[x % 2]))
    return im


def round_(w):
    """How the light falls on something round, `w` pixels wide: brightest a little to the left, dull toward the right."""
    return {5: (24, 40, 14, 0, -16), 6: (4, 14, 8, 0, -8, -16), 7: (12, 34, 16, 4, -2, -10, -18), 9: (4,) * 4 + (-26,) * 5}.get(w, (0,) * w)


def jacket(w, h):
    """The jacket round the tank: blue-gray cloth quilted in upright rolls, a strap of the same cloth round its middle."""
    return art([''.join('lmd'[(x + w) % 3] for x in range(w)), ''.join('sS'[(x + w) % 3 == 2] for x in range(w)), ''.join('mde'[(x + w) % 3] for x in range(w))][:h],
               {'l': tone(JACKET, 12), 'm': JACKET, 'd': tone(JACKET, -20), 'e': tone(JACKET, -36), 's': STRAP, 'S': tone(STRAP, -16)})


def shell(w, h):
    """The tank itself, beaten copper."""
    im = Image.new('RGBA', (w, h))
    for x in range(w):
        for y in range(h):
            put(im, x, y, tone(COPPER, round_(w)[x] - 8 * y))
    return im


def cupboard(low):
    """The inside of the cupboard behind its opening: boards behind and on both sides, a slatted shelf on two bearers, the hot pipe going up in the corner."""
    b = AIRING.b; y = 10 if low else 3
    e = [b(0, 0, 14, 16, 16, 15, None, up=None, north=boards), b(0, 0, 1, 1, 16, 14, None, up=None, north=board_edge, east=boards), b(15, 0, 1, 16, 16, 14, None, up=None, north=board_edge, west=boards)]
    e += [b(1, 0, 1, 15, 1, 14, None, up=even(tone(BOARD, -16)), north=board_edge)] if low else [b(1, 15, 1, 15, 16, 14, None, up=None, down=even(tone(BOARD, -10)), north=board_edge)]
    e += [b(1, y - 1, z, 15, y, z + 1, edged(tone(SLAT, -26), 6, -12, 0), up=None, west=None, east=None) for z in (2, 10)]
    e += [b(x, y, 1.5, x + 2, y + 1, 11.5, slat, north=even(tone(SLAT, 6), 0)) for x in (1, 4, 7, 10, 13)]
    return e + [b(12, 1 if low else 0, 12, 14, 16 if low else 15, 14, pipe, south=None, up=None)]


def tank():
    """The hot water tank: copper, a quilted jacket round its middle and a brass tap in front, and a pipe from its dome to the one in the corner."""
    b = AIRING.b; shoulder = even(tone(COPPER, 2)); e = []
    for y0, y1, look, up in ((1, 2, edged(COPPER, 14, -34), None), (2, 5, jacket, None), (5, 7, shell, shoulder)):
        e += [b(4, y0, 3, 11, y1, 4, look, up=up, south=None), b(3, y0, 4, 12, y1, 10, look, up=up), b(4, y0, 10, 11, y1, 11, look, up=up, north=None)]
    return e + [b(5, 7, 4, 10, 8, 10, even(tone(COPPER, 40)), up=even(tone(COPPER, 44))), b(7, 2, 2, 8, 3, 3, even(BRASS), down=even(tone(BRASS, -40)), south=None), b(6.5, 3, 2.25, 8.5, 3.5, 2.75, even(tone(BRASS, 30), 0), down=even(tone(BRASS, -30))),
                b(7, 8, 7, 8, 9, 12, edged(COPPER, 20, -10)), b(8, 8, 12, 12, 9, 13, edged(COPPER, 20, -10))]


def folded_top(base, stripe=None, fold=0):
    """A folded sheet from above: one fold line across it, and the stripe of its hem if it has one."""
    def paint(w, h):
        im = flat(w, h, base, f'folded {base} {w} {h}', 1)
        for x in range(w):
            put(im, x, h // 2 - 1 + fold, tone(base, -15)); put(im, x, h - 1, tone(base, -10))
            if stripe:
                put(im, x, h - 3, stripe)
        return im
    return paint


def older():
    """Four of the older sheets, gone thin and gray, two and two and not quite straight."""
    b = AIRING.b; top = folded_top(OLDER, FADED)
    return [b(2, 11, 2, 14, 13, 11, layers(OLDER, (1, tone(FADED, -10))), up=top), b(3, 13, 2, 14, 15, 10, layers(tone(OLDER, -9)), up=top)]


def pile(stacked):
    """What is put away above: two sheets and, to the right of whoever looks in, the plain pillowcases. The fresh sheet comes on top of the pile, thick and white."""
    b = AIRING.b; gray = tone(OLDER, 4)
    e = [b(6, 4, 2, 15, 6, 11, layers(gray), up=folded_top(gray)), b(6, 6, 2, 14, 8, 10, layers(OLDER, (0, tone(FADED, -6))), up=folded_top(OLDER, FADED)),
         b(1, 4, 2, 5, 5, 9, edged(CASE, 0, -20), up=folded_top(CASE)), b(1, 5, 2, 5, 6, 8, edged(CASE, 4, -20), up=folded_top(CASE))]
    if stacked:
        e += [b(6, 8, 2, 15, 12, 11, fresh_side, up=folded_top(FRESH, fold=1))]
    return e


def fresh_side(w, h):
    """The fresh sheet from the side: two thick folds, each round and light above, the hollow between them dark."""
    im = Image.new('RGBA', (w, h))
    for x in range(w):
        for y, k in enumerate((10, -10, 8, -22)):
            put(im, x, y, tone(FRESH, k))
    return im


AIRING.kind('airing_low_empty', cupboard(True), tank())
AIRING.kind('airing_low', cupboard(True), tank(), older())
AIRING.kind('airing_high', cupboard(False), pile(False))
AIRING.kind('airing_high_stacked', cupboard(False), pile(True))


# ------------------------------------------------------------------------------------------------ the wicker basket
BASKET = Work('basket')
WICKER = '#b58a4f'


def creased(base, *folds, hem=None):
    """Cloth lying loose: each fold (across, down, step across, step down, length) a dark stroke with a light one on its upper side; `hem` a line along its lower edge."""
    def paint(w, h):
        im = flat(w, h, base, f'creased {base} {w} {h} {len(folds)}', 1)
        for x, y, dx, dy, n in folds:
            for i in range(n):
                put(im, x + dx * i, y + dy * i - 1, tone(base, 11))
            for i in range(n):
                put(im, x + dx * i, y + dy * i, tone(base, -24))
        for x in range(w if hem else 0):
            put(im, x, h - 1, hem)
        return im
    return paint


def willow(dim=0, damp=0):
    """Willow rods passing before and behind upright stakes, the next row the other way round; `damp` rows from below are dark with water."""
    def paint(w, h):
        im = Image.new('RGBA', (w, h))
        for y in range(h):
            for x in range(w):
                put(im, x, y, tone(WICKER, (-30, 13, 2, -4)[(x + (h - y) % 2 * 2) % 4] + dim - (30 if h - y <= damp else 0)))
        return im
    return paint


def plait(w, h):
    """The border and the handles: rods laid round each other."""
    im = Image.new('RGBA', (w, h))
    for x in range(w):
        for y in range(h):
            put(im, x, y, tone(WICKER, (28, 12, -14)[(x + y) % 3]))
    return im


def basket(damp=False):
    """Narrow at its foot and widest at its plaited border, hollow, a handle at each end with room for a hand below it."""
    b = BASKET.b; out, into = willow(0, 1 if damp else 0), willow(-34)
    e = [b(4, 0, 5, 12, 2, 11, willow(-8, 2 if damp else 0), up=willow(-46 if damp else -30)),
         b(3, 2, 4, 13, 5, 5, out, south=into, up=None), b(3, 2, 11, 13, 5, 12, out, north=into, up=None),
         b(3, 2, 5, 4, 5, 11, out, east=into, up=None, north=None, south=None), b(12, 2, 5, 13, 5, 11, out, west=into, up=None, north=None, south=None),
         b(2, 5, 4, 14, 6, 5, plait), b(2, 5, 11, 14, 6, 12, plait), b(2, 5, 5, 4, 6, 11, plait, north=None, south=None), b(12, 5, 5, 14, 6, 11, plait, north=None, south=None)]
    for x in (2, 13):
        e += [b(x, 6, 6, x + 1, 7, 7, plait, up=None), b(x, 6, 9, x + 1, 7, 10, plait, up=None), b(x, 7, 6, x + 1, 8, 10, plait)]
    return e


def over_rim(x0, x1, low, side, cloth, top):
    """A piece of cloth that comes out of the basket over one of the long sides, where it looks as `top` does, and hangs down outside to `low`."""
    b = BASKET.b; z0, z1 = (3, 4) if side == 'north' else (12, 13); z2, z3 = (3, 5) if side == 'north' else (11, 13)
    return [b(x0, 6, z2, x1, 7, z3, top), b(x0, low, z0, x1, 6, z1, cloth, up=None)]


def askew(element, angle):
    """A box lying at an angle, turned round its own middle."""
    lo, hi = element['lo'], element['hi']
    return {**element, 'spin': leaning('y', angle, (lo[0] + hi[0]) / 2, lo[1], (lo[2] + hi[2]) / 2)}


def heap(base, *tops):
    """Linen as it was thrown in: a layer over the whole basket, and smaller ones on it, the last lying askew."""
    b = BASKET.b; e = []
    for i, (box, folds, *angle) in enumerate(tops):
        one = b(*box, None if i == 0 else edged(base, 6, -20, 0), up=creased(base, *folds)); e.append(askew(one, angle[0]) if angle else one)
    return e


def sheets(full):
    hanging = creased(FRESH, (2, 1, 0, 1, 3), hem=tone(FRESH, -30)); lying = creased(FRESH)
    if full:
        return [heap(FRESH, ((4, 4, 5, 12, 6, 11), ((0, 2, 1, 0, 3), (4, 5, 1, 0, 4))), ((4, 6, 5, 11, 7, 11), ((0, 3, 1, 0, 4), (4, 2, 1, 1, 3))), ((6, 7, 6, 11, 8, 10), ((0, 2, 1, 0, 4),), 22.5)),
                over_rim(4, 8, 2, 'south', hanging, lying), over_rim(8, 12, 2, 'north', hanging, lying)]
    return heap(FRESH, ((4, 2, 5, 12, 4, 11), ((0, 2, 1, 0, 3), (4, 5, 1, 0, 4))), ((5, 4, 6, 10, 5, 10), ((0, 2, 1, 0, 4),), 22.5))


def striped(w, h, hem=True):
    """The pillowcase: blue stripes on white, a plain band at its open end."""
    im = flat(w, h, CASE, f'striped {w} {h}', 1)
    for x in range(w):
        for y in range(h):
            if x % 3 == 1:
                put(im, x, y, CASE_BLUE)
        if hem and h > 3:
            put(im, x, h - 1, tone(CASE, -12)); put(im, x, h - 2, CASE)
    return im


def pillowcase():
    """Laid over the empty basket, so that both its ends hang down outside: it cannot be missed from anywhere in the room."""
    b = BASKET.b; side = edged(CASE, 0, -18, 0)
    return [b(4, 6, 3, 11, 7, 13, lambda w, h: striped(w, h, False), west=side, east=side), b(4, 2, 12, 11, 6, 13, striped, up=None, west=side, east=side, north=None), b(4, 3, 3, 11, 6, 4, striped, up=None, west=side, east=side, south=None)]


# ------------------------------------------------------------------------------------------------ socks
SOCKS = {'blue': '#5b8fc4', 'ochre': '#d6a23c', 'grey': '#5c6367', 'green': '#5f9150', 'red': '#b8453d', 'single': '#8656a8'}
BAND = '#efe4cb'


def sock_ink(kind):
    """The wool, its cuff a shade lighter and ribbed, heel and toe darker. The odd one alone has a pale band round its leg."""
    c = SOCKS[kind]
    return {'m': c, 'l': tone(c, 12), 'c': tone(c, 40), 'C': tone(c, 20), 'h': tone(c, -40), 't': tone(c, -40), 'y': BAND if kind == 'single' else c, 'd': tone(c, -14)}


def sock_map(kind, long=7):
    """A sock lying on its side: cuff at the back, the foot to the right. Six pixels wide, and `long` of them."""
    return art(['cCc...'] * (long - 5) + ['yyy...', 'lmm...', 'lmmlll', 'hmmmtt', 'hhdmtt'], sock_ink(kind))


def sock(work, kind, x, y, z, long=7, turn=0, other=False):
    """One lying sock, turned by quarters, or lying on its other side."""
    seen, boxes = sock_map(kind, long), [(0, 0, 3, long), (3, long - 3, 6, long)]
    if other:
        seen = mirrored(seen); boxes = [(6 - c, b, 6 - a, d) for a, b, c, d in boxes]
    for _ in range(turn % 4):
        h = seen.height; seen = seen.transpose(Image.ROTATE_270); boxes = [(h - d, a, h - b, c) for a, b, c, d in boxes]
    return cut(work, x, y, z, seen, boxes)


def sock_over_rim():
    """The odd sock on the basket's border: its cuff inside, its heel and toe hanging outside."""
    b = BASKET.b; ink = sock_ink('single'); foot = art(['lmm...', 'yyy...', 'lmmlll', 'hmmmtt', 'hhdmtt'], ink); lying = art(['lmm', 'cCc', 'cCc'], ink); thin = even(tone(SOCKS['single'], -10), 0)
    return [b(6, 6, 3, 9, 7, 6, thin, up=lying), b(6, 1, 3, 9, 6, 4, thin, up=None, north=foot.crop((0, 0, 3, 5)), south=None), b(3, 1, 3, 6, 4, 4, thin, north=foot.crop((3, 2, 6, 5)), south=None, east=None)]


BASKET.kind('basket_empty', basket())
BASKET.kind('basket_half', basket(), sheets(False))
BASKET.kind('basket_full', basket(), sheets(True))
BASKET.kind('basket_striped', basket(), pillowcase())
BASKET.kind('basket_sock', basket(), sock_over_rim())


# ------------------------------------------------------------------------------------------------ Saturday washing: the bed in the laundry
SATURDAY = Work('saturday')
SHIRT, BUTTON, BLUE = '#efede6', '#7d8896', '#4c6396'


def thrown(elements, angle, x, z):
    """Several boxes turned together round one upright line."""
    return [{**e, 'spin': leaning('y', angle, x, e['lo'][1], z)} for e in elements]


def sock_heap():
    """Five pairs and the odd one, as they came out of the basket: each lies on others, some of them askew, the odd one on top."""
    w = SATURDAY
    return [sock(w, 'blue', 2, -7, 5), sock(w, 'red', 8, -7, 4, turn=2), cut(w, 5, -7, 4, sock_map('green'), [(0, 0, 3, 5)]), cut(w, 8, -7, 7, sock_map('ochre'), [(0, 2, 3, 5)]),
            thrown(sock(w, 'grey', 3, -6, 5, 6, turn=1), 22.5, 6, 8), sock(w, 'ochre', 8, -6, 5, other=True), cut(w, 4, -5, 4, sock_map('green').transpose(Image.ROTATE_270), [(0, 0, 4, 4)]),
            sock(w, 'red', 5, -5, 4, other=True), thrown(sock(w, 'single', 5, -4, 5, turn=1), -22.5, 8, 8)]


def shirt_ink(base, button=BUTTON):
    return {'l': tone(base, 8), 'm': base, 'd': tone(base, -14), 'D': tone(base, -30), 'k': tone(base, -70), 'b': button}


def shirts():
    """Three shirts, folded and laid on each other: a cream one, a striped one, and on top a white one with its collar, its buttons and its breast pocket."""
    b = SATURDAY.b; ink = shirt_ink(SHIRT); cream = '#ddd3bb'
    lines = lambda w, h: art([''.join('sm'[i % 2] for i in range(w))] * h, {'s': '#8ba0bd', 'm': '#dfe0de'})
    top = art(['lmmmddmmmd', 'lmmmddmmmd', 'lmmmldmmmd', 'lmmmbdDDDd', 'lmmmldlmmd', 'lmmmbdlmmd', 'lmmmldmmmd', 'dddddDdddD'], ink)
    edge = lambda w, h: art(['l' + 'm' * (w - 2) + 'd'], shirt_ink(tone(SHIRT, -10)))
    return [b(2, -7, 4, 14, -6, 12, even(tone(cream, -8), 0), up=even(cream)), b(3, -6, 4, 14, -5, 12, lines, up=lines), b(3, -5, 4, 13, -4, 12, edge, up=top),
            b(5, -4, 4, 11, -3, 6, art(['mmmmmm'], ink), up=art(['lmkkml', 'llmmll'], ink), west=even(SHIRT), east=even(SHIRT)), b(5, -4, 6, 7, -3.5, 7, even(tone(SHIRT, -14), 0), up=art(['lm'], ink), north=None), b(9, -4, 6, 11, -3.5, 7, even(tone(SHIRT, -14), 0), up=art(['ml'], ink), north=None)]


def trousers():
    """Blue trousers with their ends folded back over the legs; from the right pocket a corner of paper sticks out."""
    b = SATURDAY.b; ink = {**shirt_ink(BLUE, BRASS), 'c': tone(BLUE, 18), 'p': '#efe9d8', 'i': '#8b8676'}; dark = even(tone(BLUE, -16), 0); inside = tone(BLUE, 30)
    hip = art(['lmDmDmmDmd', 'lDmmDmmmDd', 'lmmmDmmmmd', 'lmmmDmmmmd', 'lcmmDDmcmd'], ink)
    leg = art(['lcmd'] * 6, ink); turned = lambda w, h: art(['DDDD', 'nnnn', 'nnnn', 'eeee'][:h], {'n': inside, 'D': tone(inside, -26), 'e': tone(inside, 10)})
    e = [b(4, 0, 2, 12, 1.5, 3, dark, up=art(['cDccbcDd'], ink)), b(3, 0, 3, 13, 1.5, 8, dark, up=hip), b(3, 0, 8, 7, 1, 14, dark, up=leg, north=None), b(9, 0, 8, 13, 1, 14, dark, up=leg, north=None),
         b(3, 1, 10, 7, 2, 14, even(tone(inside, -20), 0), up=turned), b(9, 1, 11, 13, 2, 14, even(tone(inside, -20), 0), up=turned), b(10, 1.5, 3, 12, 2, 5, even('#d8d1be', 0), up=art(['pi', 'pp'], ink))]
    return e


SATURDAY.kind('laundry', sock_heap())
SATURDAY.kind('sock_single', sock(SATURDAY, 'single', 5, -7, 5))
SATURDAY.kind('floor_sock', sock(SATURDAY, 'single', 5, 0, 5, 6))
SATURDAY.kind('shirts', shirts())
SATURDAY.kind('trousers', trousers())


# ------------------------------------------------------------------------------------------------ the kitchen: Ruth's towel, the apron, the washing across the street
KITCHEN = Work('kitchen')
TOWEL, TOWEL_RED, RAIL, PEG = '#e9e6dc', '#b84a40', '#7a5836', '#b08a57'
DAMP = -38


def towel():
    """A tea towel over a wooden rail: white linen with two red stripes, its lower end dark with water up to an uneven line."""
    b = KITCHEN.b; ink = {'l': tone(TOWEL, 9), 'm': TOWEL, 'd': tone(TOWEL, -13), 'r': TOWEL_RED}
    dry = ['llllllll', 'lmmmmdmm', 'lmmmmdmd', 'lmdmmdmd', 'lmdmmmmd', 'rrrrrrrr', 'lmdmmmmd', 'rrrrrrrr', 'lmmmdmmd', 'lmmmdmmd', 'lmmmdmmd', 'lmmmdmmd', 'dddddddd']
    front = art(dry, ink); wet = (9, 8, 8, 9, 9, 10, 9, 9)
    for x in range(8):
        for y in range(wet[x], 13):
            put(front, x, y, tone(front.getpixel((x, y)), DAMP))
    back = front.crop((0, 0, 8, 8)); side = Image.new('RGBA', (1, 13)); rear = Image.new('RGBA', (1, 8))
    for y in range(13):
        put(side, 0, y, tone(front.getpixel((7, y)), -6))
    for y in range(8):
        put(rear, 0, y, tone(back.getpixel((7, y)), -20))
    wood = lambda w, h: flat(w, h, RAIL, f'rail {w} {h}', 2)
    return [b(3, 13, 1, 13, 14, 2, wood), *[b(x, 12, 0, x + 1, 13, 2, edged(RAIL, 6, -14), north=None) for x in (3, 12)], *[b(x, 13, 0, x + 1, 15, 1, edged(RAIL, 12, -6), north=None, down=None) for x in (3, 12)],
            b(4, 1, 2, 12, 14, 3, None, south=front, north=front, west=side, east=side, up=None), b(4, 14, 0.5, 12, 15, 3, even(TOWEL), up=art(['mmmmmmmm', 'llllllll', 'llllllll'], ink)), b(4, 6, 0.5, 12, 14, 1, None, west=rear, east=rear, south=back)]


def apron():
    """An apron dropped on the seat along the back of the chair: the loop for the neck, the bib, the blue band it is tied with, the gathered skirt
    with its pocket."""
    base, blue = '#eceae2', '#4f76a8'; ink = {**shirt_ink(base), 't': blue, 'T': tone(blue, -26), 'h': tone(blue, 18)}
    seen = art(['.hhh.', '.t.t.', '.lmd.', '.lmd.', 'hhttT', 'lDmDd', 'lmmmd', 'lttTd', 'lmmmd'], ink)
    return [cut(KITCHEN, 3, -7, 4, seen, [(1, 0, 4, 1), (1, 1, 2, 2), (3, 1, 4, 2), (1, 2, 4, 4), (0, 4, 5, 5), (0, 5, 5, 9)])]


def across_the_street():
    """A long white shirt on the neighbors' line, pegged at both shoulders, its front toward the kitchen window. It is only ever seen from there, so the shape
    has to tell it: two sleeves, a collar, a row of buttons, shirt tails."""
    b = KITCHEN.b; ink = {**shirt_ink(SHIRT), 'P': tone(PEG, 16), 'p': PEG, 'q': tone(PEG, -24)}
    front = art(['lmmlkklmmd', 'lDmllllmDd', 'lDmmldmmDd', 'lDmmbdDDDd', 'lDmmldlmDd', 'lDmmldlmDd', 'lDmmbdmmDd', 'DDmmldmmDD', 'lmmmldmmmd', '..mmbdmd..', '..lmldmd..', '..lmldmd..', '..lmbdmd..', '..lmldmd..', '...DDDD...'], ink)
    back = art(['lmmDDDDmmd', 'lDmmmmmmDd', 'lDDDDDDDDd'] + ['lDmmmdmmDd', 'lDmdmdmmDd'] * 2 + ['DDmdmmmmDD', 'lmmdmmdmmd'] + ['..lmmmdd..'] * 5 + ['...DDDD...'], ink)
    peg = {'north': art('P\np\nq', ink), 'south': art('P\np\nq', ink), 'up': art('P\np', ink), 'down': art('q\nq', ink)}
    return [b(x, 14, 7, x + 1, 17, 9, art(['Pp', 'pq', 'qq'], ink), **peg) for x in (4, 11)] + hang(KITCHEN, 3, 0, 7.5, 8.5, front, back, [(0, 0, 10, 9), (2, 9, 8, 14), (3, 14, 7, 15)], 'south')


KITCHEN.kind('towel', towel())
KITCHEN.kind('apron', apron())
KITCHEN.kind('washing', across_the_street())


# ------------------------------------------------------------------------------------------------ folding a sheet on the rag rug
FOLD = Work('folding')
RAGS = ('#7b7f86', '#8f9298', '#5d6b7d', '#a5a4a0', '#7b7f86', '#8b5f5c', '#9a9a98', '#6b6f77', '#8f9298', '#5d6b7d', '#a5a4a0', '#7b7f86')


def rug_top(w, h):
    """Strips of old cloth woven across: one color a row, here and there a piece of another where a strip was joined, and a fringe at both ends."""
    rnd = random.Random('rag rug'); im = Image.new('RGBA', (w, h))
    for y in range(h):
        c = RAGS[y % len(RAGS)]
        for x in range(w):
            put(im, x, y, tone(c, 6 if (x + y) % 2 == 0 else -6))
        x = rnd.randint(1, w - 5)
        for i in range(3):
            put(im, x + i, y, tone(RAGS[(y + 5) % len(RAGS)], 4))
        put(im, 0, y, tone('#cfc8b6', 0 if y % 2 else -40)); put(im, w - 1, y, tone('#cfc8b6', -8 if y % 2 else -46))
    return im


def rug():
    return [FOLD.b(1, 0, 2, 15, 0.25, 14, even('#6d7077', 0), up=rug_top)]


def draped(work, spans, y, z, steps, toward, thick, picture, tail=0, slim=.03):
    """Cloth that is held up by one edge at y, z and goes down from there `toward` the south (1) or the north (-1): `steps` are (degrees from the level, length
    along the cloth). The cloth is drawn as one long `picture`, its held edge above, as one sees it from the side it slopes to. `spans` are (left, right, how much
    shorter it begins there), for between two hands the edge hangs through. Where it bends, both boxes run on in their own colors until their outer corners meet;
    `tail` is how far the last one does; and each is `slim` narrower than the one above it, so that their sides do not lie in one plane."""
    e, down, first, last = [], 0, spans[0][0], spans[-1][1]; angles = [angle for angle, _ in steps]; hair = .01
    bends = [0] + [thick / 2 * math.tan(math.radians(a - b) / 2) + hair for a, b in zip(angles, angles[1:])] + [tail]
    toward_, away = ('south', 'north') if toward == 1 else ('north', 'south')
    for n, (angle, long) in enumerate(steps):
        before, after = bends[n], bends[n + 1]
        for x0, x1, less in spans if n == 0 else [(first, last, 0)]:
            x2, x3 = x0 + slim * n, x1 - slim * n; w, h = x1 - x0, math.ceil(before + long - less + after - 1e-6); seen = Image.new('RGBA', (w, h))
            for i in range(w):
                for j in range(h):
                    put(seen, i, j, picture.getpixel((x0 - first + i, down + min(less + j, math.ceil(long) - 1))))
            edge = {f: run(seen, [(i, v) for v in range(h)], -16, upright=True) if x == end or n == 0 and less == 0 else None for f, i, x, end in (('west', 0, x0, first), ('east', w - 1, x1, last))}
            lip = run(seen, [(i, 0) for i in range(w)], 8) if n == 0 else None; end = run(seen, [(i, h - 1) for i in range(w)], -16) if n == len(steps) - 1 else None
            if angle >= 45:
                box = work.b(x2, y - long - after, z - thick / 2, x3, y + before - less, z + thick / 2, None, up=lip, down=end, **{toward_: seen, away: mirrored(seen)}, **edge); turn = -toward * (90 - angle)
            else:
                flat_ = seen if toward == 1 else seen.rotate(180); edge = {f: v and v.rotate(90 if (f == 'west') == (toward == 1) else -90, expand=True) for f, v in edge.items()}; z0, z1 = sorted((z - toward * before, z + toward * (long + after)))
                box = work.b(x2, y - thick / 2, z0, x3, y + thick / 2, z1, None, up=flat_, down=mirrored(flat_), **{toward_: end}, **edge); turn = toward * angle
            e.append({**box, 'spin': leaning('x', turn, 8, y, z) if turn else None})
        c = math.radians(angle); y -= long * math.sin(c); z += toward * long * math.cos(c); down += long
    return e


def sheet_seen(long):
    """The whole sheet: a hem along the held edge, two long creases that run down from the hands to its middle, and a soft fold where it bends."""
    im = flat(12, long, FRESH, f'sheet {long}', 1)
    for x in range(12):
        put(im, x, 1, tone(FRESH, -10)); put(im, x, long - 2, tone(FRESH, -14))
    for y in range(2, min(long, 12)):
        for x, lit in ((1 + (y - 2) // 3, -1), (10 - (y - 2) // 3, 1)):
            put(im, x, y, tone(FRESH, -24)); put(im, x + lit, y, tone(FRESH, 8))
    for x, y0, n in ((6, 4, 3), (8, 13, 3), (3, 12, 3)):
        for y in range(y0, min(long - 2, y0 + n)):
            put(im, x, y, tone(FRESH, -14))
    return im


HANDS = ((2, 4, 0), (4, 12, 1), (12, 14, 0))


def one_end():
    """The reader's end is in the air, the other one still lies on the rug."""
    return draped(FOLD, HANDS, 13.9, 2.65, ((67.5, 10), (45, 6), (0, 3)), 1, .5, sheet_seen(19))


def both_ends():
    """The other end has come up too: the sheet hangs between two pairs of hands, only one of which can be seen."""
    return [draped(FOLD, HANDS, 13.9, z, ((67.5, 6), (22.5, 3)), toward, .5, sheet_seen(9), tail=.11, slim=slim) for z, toward, slim in ((2.932, 1, .03), (13.068, -1, .06))]


def in_four(alone):
    """Folded in four on the rug, square, one soft fold across it. Folded by one reader alone its corners do not meet, and a hard crease runs down its middle."""
    b = FOLD.b; k = lambda n: tone(FRESH, n); ink = {'l': k(9), 'm': FRESH, 'd': k(-10), 's': k(-20), 'k': k(-28), 'K': k(-80)}
    if not alone:
        side = lambda w, h: art(['l' * w, 'k' * w][:h], {'l': k(2), 'k': k(-28)})
        return [b(4, .25, 5, 12, 2, 12, side, up=art(['llllllll', 'mmmmmmmd', 'mmmmmmmd', 'ssssssss', 'lllllllm', 'mmmmmmmd', 'dddddddd'], ink))]
    top = art(['mmlKkmmm', 'mmlKkmmd', 'mmmlKkmd', 'mmmlKkmd', 'mmmlKkmd', 'mmlKkmmd', 'ddlKkddd'], ink); low = even(k(-26), 0)
    south, north = art(['mmkKkmmm'], ink), art(['mmmkKkmm'], ink)
    return [b(3, .25, 4, 11, 1, 11, low, up=even(k(-6))), b(5, .25, 11, 13, 1, 13, low, up=even(k(-6))), b(11, .25, 7, 13, 1, 11, low, up=even(k(-6))),
            b(4, 1, 5, 12, 2, 12, even(k(-8), 0), up=top, south=south, north=north)]


FOLD.kind('fold_empty', rug())
FOLD.kind('sheet_one_end', rug(), one_end())
FOLD.kind('sheet_lifted', rug(), both_ends())
FOLD.kind('sheet_folded', rug(), in_four(False))
FOLD.kind('sheet_creased', rug(), in_four(True))


# ------------------------------------------------------------------------------------------------ washing day: the basket, the line
YARD = Work('yard')
SOAKED, DROP = '#94a3b2', '#8fc4ec'


def sleeve_end(base, button=BUTTON):
    """A sleeve hanging over the border of the basket: a fold down it, the cuff with its button."""
    ink = shirt_ink(base, button); rows = ['lmd', 'lmd', 'lDd', 'lmd', 'DDD', 'lbd']; return lambda w, h: art([r[3 - w:] for r in rows[-h:]], ink)


def shirt_heap(base, damp_sleeve=None):
    """Shirts in the basket: a collar and a row of buttons on top, sleeves hanging out on both sides, one of them damp if that is its color."""
    b = BASKET.b; ink = shirt_ink(base, tone(BUTTON, -20)); lying = creased(base); e = heap(base, ((4, 4, 5, 12, 6, 11), ((0, 2, 1, 0, 3), (4, 5, 1, 0, 4))), ((4, 6, 5, 12, 7, 11), ((0, 2, 1, 1, 3), (5, 4, 1, -1, 3))))
    top = art(['lmkkmd', 'llkkld', 'lmldmd', 'lmbdmd', 'lmldDd'], ink); e.append(askew(b(6, 7, 5.5, 12, 8, 10.5, edged(base, 6, -20, 0), up=top), -22.5))
    first, second = sleeve_end(base), sleeve_end(damp_sleeve or base)
    return e + over_rim(5, 8, 1, 'south', second, lying if not damp_sleeve else creased(damp_sleeve)) + over_rim(8, 11, 2, 'north', first, lying)


BASKET.kind('wet_basket_empty', basket(True))
BASKET.kind('wet_basket', basket(True), shirt_heap(SOAKED))
BASKET.kind('dry_basket', basket(True), shirt_heap(SHIRT, SOAKED))


def cord(*gaps):
    """The line, a twisted cord: four pixels to a turn, so that it runs on into the next cell. `gaps` are where a peg holds it."""
    twist = art(['hmdm' * 4], {'h': '#d8cdb0', 'm': '#bfb192', 'd': '#96896c'}); e, at = [], 0
    for g in (*gaps, 16):
        piece = twist.crop((at, 0, g, 1)); e.append(YARD.b(at, 15, 7.75, g, 15.5, 8.25, None, up=piece, down=piece, north=mirrored(piece), south=piece)); at = g + 1
    return e


def peg_on_line(x, y0, y1, z0, z1):
    ink = {'P': tone(PEG, 18), 'p': PEG, 'q': tone(PEG, -26)}; face = lambda w, h: art(['P', 'p', 'q'][:h], ink)
    return YARD.b(x, y0, z0, x + 1, y1, z1, None, north=face, south=face, west=lambda w, h: art([('Pp', 'pq', 'qq')[i][:w] for i in range(h)], ink), east=lambda w, h: art([('Pp', 'pq', 'qq')[i][:w] for i in range(h)], ink),
                  up=lambda w, h: art(['Pp'[:h][i] for i in range(h)], ink), down=lambda w, h: art(['q'] * h, ink))


def line_shirt():
    """A white shirt by its shoulders, two pegs, its sleeves hanging free of it; the front looks toward the house."""
    ink = shirt_ink(SHIRT)
    front = art(['...lmmkkmmd...', '.lmmmlkklmmmd.', 'lmDmmmllmmmDmd', 'lm.lmmldmmd.md', 'lm.lmmbdDDd.md', 'lm.lmmldlmd.md', 'DD.lmmldlmd.md', 'lb.lmmbdmmd.DD', '...DDDDDDDD.lb'], ink)
    back = art(['...lmmmmmmd...', '.lmmmmmmmmmmd.', 'lmDDDDDDDDDDmd', 'lm.lmmdmmmd.md', 'lm.lmmdmmmd.md', 'lm.lmdmmdmd.md', 'md.lmdmmdmd.DD', 'DD.lmmmmmmd.md', 'md.DDDDDDDD...'], ink)
    return [cord(), peg_on_line(5, 14, 16, 7.4, 8.6), peg_on_line(10, 14, 16, 7.4, 8.6),
            hang(YARD, 1, 6, 7.5, 8.5, front, back, [(3, 0, 11, 9), (1, 1, 3, 3), (11, 1, 13, 3), (0, 2, 1, 9), (13, 2, 14, 8), (1, 3, 2, 9), (12, 3, 13, 8)])]


def line_soaked():
    """The same shirt with the rain in it: dark, drawn long by its own weight, the sleeves hanging straight down beside it, one longer than the other, and water
    dripping from all of it."""
    ink = shirt_ink(SOAKED, tone(BUTTON, -34))
    front = art(['...lmmkkmmd...', '.lmDmlkklmDmd.', '.mDDmmllmmDDm.', '.mD.mDbdDm.Dm.', '.mD.mDldDm.Dm.', '.lD.mmldDm.md.', '.lD.mmbdmm.Dm.', '.mD.mDldmD.DD.', '.mD.DDDDDD.bm.', '.DD...........', '.mb...........'], ink)
    back = art(['...lmmmmmmd...', '.lmDDDDDDDDmd.', '.mDmmDmmDmmDm.', '.mD.mDmmDm.Dm.', '.mD.mDmmDm.Dm.', '.mD.mmDmDm.Dl.', '.mD.mmDmmm.Dl.', '.DD.DmDmDm.Dl.', '.md.DDDDDD.Dl.', '...........DD.', '...........md.'], ink)
    e = [cord(5, 10), peg_on_line(5, 14, 15.5, 7.5, 8.5), peg_on_line(10, 14, 15.5, 7.5, 8.5), hang(YARD, 1, 4, 7.6, 8.4, front, back, [(3, 0, 11, 3), (4, 3, 10, 9), (1, 1, 3, 9), (11, 1, 13, 11)])]
    for x, y0 in ((3, 5), (6, 4.5), (9, 5)):  # drops, still hanging from the cuff and the hem
        e.append(YARD.b(x, y0, 7.75, x + 1, 6, 8.25, even(DROP, 0), up=None, down=even(DROP, 0)))
    return e


# ------------------------------------------------------------------------------------------------ washing day: the blanket at the back door
RED, CREAM, DARK = '#a93f37', '#e2d6bb', '#5f2a2c'
STRIPE = {1: DARK, 2: CREAM, 3: CREAM, 4: DARK}


def blanket_seen(w, long, both=True):
    """The red blanket flat, its short edge above: a stitched hem there, and across each end a pale stripe between two dark ones."""
    im = flat(w, long, RED, f'blanket {w} {long}', 1)
    for y in range(long):
        c = STRIPE.get(y) or both and STRIPE.get(long - 1 - y)
        for x in range(w):
            if y in (0, long - 1):
                put(im, x, y, tone(RED, 12 if x % 2 else -20))
            elif c:
                put(im, x, y, c)
            elif y % 2 == 0 and (x + y) % 4 == 0:
                put(im, x, y, tone(RED, -9))
        put(im, 0, y, tone(im.getpixel((0, y)), 9)); put(im, w - 1, y, tone(im.getpixel((w - 1, y)), -14))
    return im


def blanket_folded():
    """Folded up thick, the hollow between its folds dark, the striped end on top."""
    b = YARD.b; top = blanket_seen(10, 8, False).rotate(180); fold = lambda k: lambda w, h: art([''.join('ml'[i // 2 % 2] for i in range(w))] * h, {'m': tone(RED, k), 'l': tone(RED, k - 6)})
    ends = {f: run(top, [(x, i) for i in order], 6) for f, x, order in (('west', 0, range(8)), ('east', 9, range(7, -1, -1)))}
    return [b(3, 0, 4, 13, 1, 12, fold(-6), up=None), b(3, 1, 4, 13, 2, 12, fold(-52), up=None), b(3, 2, 4, 13, 3, 12, fold(6), up=top, **ends)]


def blanket_one_end():
    """The end away from the house is up in the reader's hands, the other one with its stripe still trails on the grass."""
    hands = ((2, 5, 0), (5, 11, 1), (11, 14, 0)); return draped(YARD, hands, 13.717, 13.53, ((67.5, 12), (45, 3), (0, 3.8)), -1, 1, blanket_seen(12, 19))


def blanket_shaken():
    """Shaken out and folded once over the step, not quite smooth, and the crumbs that flew out of it in the grass all round."""
    b = YARD.b; top = blanket_seen(10, 9, False).rotate(180); crumb = '#dcbd80'
    for x, y, n in ((2, 1, 3), (3, 2, 1), (6, 3, 3)):
        for i in range(n):
            put(top, x + i, y, tone(RED, -30)); put(top, x + i, y - 1, tone(RED, 10))
    e = [b(3, 0, 3, 13, .5, 13, even(tone(RED, -28), 0), up=even(tone(RED, -6))), b(3, .5, 4, 13, 1, 13, even(tone(RED, 2), 0), up=top)]
    for x, z, k in ((1, 5, 0), (2, 9, -22), (1, 11, 6), (14, 4, -14), (13, 8, 6), (14, 11, -4), (5, 1, -8), (8, 0, 6), (11, 2, -20)):
        e.append(b(x, 0, z, x + 1, .25, z + 1, even(tone(crumb, k - 20), 0), up=even(tone(crumb, k), 0)))
    return e


# ------------------------------------------------------------------------------------------------ washing day: the clothes horse
def over_rail(x, rail, seen, behind, high=.5):
    """Something thin hung over a rail whose upper side is at `rail`: `seen` is its front as one looks at it from the yard, to the north, its uppermost row lying on
    the rail; behind, it comes down `behind` pixels."""
    b = YARD.b; w, h = seen.size; x1 = x + w; front, back = seen.crop((0, 1, w, h)), mirrored(seen.crop((0, 1, w, 1 + behind))); top = seen.crop((0, 0, w, 1))
    lid = Image.new('RGBA', (w, 2)); lid.paste(mirrored(top), (0, 0)); lid.paste(mirrored(top), (0, 1)); low = rail - (h - 1)
    edge = lambda im, i, n: run(im, [(i, v) for v in range(n)], -10, upright=True); cap = lambda i: run(top, [(i, 0)] * 2, -10)
    return [b(x, rail, 7, x1, rail + high, 9, None, up=lid, north=top, south=mirrored(top), west=cap(w - 1), east=cap(0)),
            b(x, low, 7, x1, rail, 7.5, None, up=None, north=front, south=mirrored(front), west=edge(front, w - 1, h - 1), east=edge(front, 0, h - 1)),
            b(x, rail - behind, 8.5, x1, rail, 9, None, up=None, south=back, north=mirrored(back), west=edge(back, 0, behind), east=edge(back, w - 1, behind))]


def horse(sleeve):
    """Thin rails between two posts, and none of them free: over the top one a shirt, its sleeve beside it, on the lower ones a cloth and a pair of socks. At the
    end the damp sleeve of the last shirt lies folded over the other one."""
    b = YARD.b; wood = '#c9a76f'; post = lambda w, h: art(['m'] * h, {'m': wood}); ink = shirt_ink(SHIRT); wet = shirt_ink(SOAKED, tone(BUTTON, -34)); wool = sock_ink('grey')
    e = [b(x, 1, 7.5, x + 1, 14, 8.5, post, up=even(tone(wood, 18), 0)) for x in (1, 14)] + [b(x, 0, 7, x + 1, 1, 9, even(tone(wood, -14), 0), up=even(wood)) for x in (1, 14)]
    e += [b(2, y, 7.5, 14, y + 1, 8.5, even(tone(wood, -4), 1), up=even(tone(wood, 12)), down=even(tone(wood, -30)), east=None, west=None) for y in (12, 7, 3)]
    e += over_rail(2, 13, art(['lmmmmd', 'lmmldd', 'lmmbdd', 'lmmldd', 'lmmldd', 'lmmbdd', 'lmmldd', 'lmmldd', 'DDDDDD'], ink), 5)
    e += over_rail(9, 8, art(['wwww', 'wwww', 'oooo', 'wwww', 'qqqq'], {'w': '#e6d6a8', 'q': '#cdbb8a', 'o': '#c98a3a'}), 3)
    e += over_rail(3, 4, art(['Cc', 'mm', 'mm', 'tt'], wool), 2) + over_rail(6, 4, art(['Cc', 'mm', 'mm', 'tt'], wool), 1)
    if sleeve:
        e += over_rail(9, 13, art(['lmmd', 'lDmd', 'lmDd', 'DDDD'], wet), 3, 1)
    else:
        e += over_rail(9, 13, art(['lmd', 'lDd', 'lmd', 'DDD', 'lbd'], ink), 2)
    return e


YARD.kind('line_empty', cord())
YARD.kind('line_shirt', line_shirt())
YARD.kind('line_soaked', line_soaked())
YARD.kind('blanket_folded', blanket_folded())
YARD.kind('blanket_one_end', blanket_one_end())
YARD.kind('blanket_shaken', blanket_shaken())
YARD.kind('clothes_horse', horse(False))
YARD.kind('clothes_horse_sleeve', horse(True))


# ------------------------------------------------------------------------------------------------ what is carried: six socks to pair, a page to read
HELD = Work('held')
IN_HAND = {'thirdperson_righthand': {'rotation': [0, 0, 0], 'translation': [0, 2, 0], 'scale': [.7] * 3}, 'firstperson_righthand': {'rotation': [0, 0, 0], 'translation': [0, 1, 0], 'scale': [.6] * 3}}


def sock_in_hand(kind):
    """The same wool as the socks on the bed, held up by its cuff: ribbed there, darker at heel and toe, the odd one with its pale band."""
    seen = art(['cCcC...', 'cCcC...', 'dddd...', 'lmmd...', 'yyyy...', 'lmmd...', 'lmmd...', 'lmmd...', 'lmmm...', 'hmmmml.', 'hhmmmtt', '.hdddtt'], sock_ink(kind))
    return hang(HELD, 5, 3, 7.5, 8.5, seen, mirrored(seen), [(0, 0, 4, 9), (0, 9, 6, 10), (0, 10, 7, 11), (1, 11, 7, 12)], 'south')


def page():
    """A loose page of somebody's handwriting: rows of short strokes in faded ink, the last one broken off, a corner gone. Behind, only what shows through."""
    paper = '#ebe5d3'; front = flat(12, 11, paper, 'reading sheet', 1); back = flat(12, 11, tone(paper, -10), 'its back', 1)
    for y, row in ((1, '.......II.I.'), (3, '.II.III.III.'), (5, '.III.I.II.I.'), (7, '.I.III.III..'), (9, '.II.II......')):
        for x, stroke in enumerate(row):
            if stroke == 'I':
                put(front, x, y, tone('#666c80', 10 if (x * 3 + y) % 5 == 0 else 0)); put(back, 11 - x, y, tone(paper, -22))
    for x in range(12):
        put(front, x, 10, tone(paper, -14)); put(back, x, 10, tone(paper, -24))
    put(front, 11, 9, tone(paper, -26)); put(front, 10, 10, tone(paper, -26))
    return hang(HELD, 2, 3, 7.8, 8.2, front, back, [(0, 0, 12, 10), (0, 10, 11, 11)], 'south')


HELD.kind('leak_reading_sheet', page())
for name in SOCKS:
    HELD.kind(f'leak_sock_{name}', sock_in_hand(name))


if __name__ == '__main__':
    for work in WORKS:
        for name, one in work.models().items():
            if work is HELD:
                MODELS[f'models/item/{name}.json'] = {**one, 'gui_light': 'front', 'display': {'gui': in_slot(one['elements'], {'rotation': [0, 0, 0], 'scale': [1, 1, 1]}), **IN_HAND}}
            else:
                MODELS[f'models/block/leak/{name}.json'] = one
    finish(__doc__, 'staircase_linen', {w.sheet.name: w.sheet.image() for w in WORKS}, MODELS, "the household's linen")

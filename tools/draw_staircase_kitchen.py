#!/usr/bin/env python3
"""The kitchens and the Sunday table of the family behind the great staircase's doors, drawn anew (0.4.847).

On the way down the great staircase doors open into the rooms of a family, Ruth, Jonah, Mara and Bell, and everything that stands in those rooms is one block,
leak_prop, with a model to each kind of thing. Every one of them had been a few boxes in the game's own wool, concrete and planks, the whole of a picture pressed
onto each face however small, so that the side of a cup was many times finer than the wall behind it. Here are the fifty things of the kitchens, the dining room and
the food along the way (models/block/leak/<kind>.json), each made so that its outline alone says what it is, on pictures of their own
(textures/block/staircase_kitchen/), a pixel of the picture to a pixel of the model:

  mugs     the three mugs, each its own glaze, and the hooks they hang on
  counter  the cracked plate, and the geranium that is set down on it; the sink full, let out and rinsed; the bread in its bag; Jonah's candle
  table    the long table, in cells under one white cloth: its places, the loaf, the bunch by the door, the hatch with the bowls
  dresser  the sideboard with the forks and knives, the cupboard with the six good cups
  morning  the kettle, the tea, the potatoes and Bell's supper; the little table by the settee; the sandwiches and coffees of the lay-by

What the rooms count on stays as it was. Each thing keeps its size and its place, the cloth lies between 12 and 12.25 over the whole of each cell of the table, and
two kinds of one thing differ only in what the reader's hand has changed.
"""
import random
from PIL import Image
from draw_cold_room_art import rgb
from redrawn import FACES, Sheet, art, finish, flat, model, part, tone

HOME = 'block/staircase_kitchen/'
PICTURES, MODELS = {}, {}


# ------------------------------------------------------------------------------------------------ strokes
def put(im, x, y, c):
    if 0 <= x < im.width and 0 <= y < im.height:
        im.putpixel((x, y), (*rgb(c)[:3], 255))


def fill(im, x0, y0, x1, y1, c):
    """A plain field, both ends counted."""
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            put(im, x, y, c)
    return im


def ring(im, x0, y0, x1, y1, lit, dark):
    """The four edges of a field: lit along its top and left, dark along its right and foot. The other way round it lies sunk."""
    fill(im, x0, y0, x1, y0, lit); fill(im, x0, y0, x0, y1, lit); fill(im, x1, y0 + 1, x1, y1, dark); fill(im, x0 + 1, y1, x1, y1, dark)
    return im


def over(im, rows, ink, x=0, y=0):
    """Lays a picture written out in letters over another; what has no color of its own leaves the one below as it is."""
    top = art(rows, ink); im.paste(top, (x, y), top)
    return im


def timber(w, h, base, seed, along='x', lively=1):
    """Planed wood: streaks a shade apart, four to nine pixels long. It goes on over its own edge, so that two pieces laid end to end are one board."""
    rnd = random.Random(seed); im = Image.new('RGBA', (w, h)); far, wide = (w, h) if along == 'x' else (h, w)
    for v in range(wide):
        lift = rnd.choice((-6, -3, 0, 0, 3, 5)) * lively; cuts = sorted(rnd.sample(range(far), max(1, far // 7))); steps = [rnd.choice((-4, 0, 0, 4)) * lively for _ in cuts]
        for u in range(far):
            step = steps[sum(c <= u for c in cuts) - 1]
            put(im, *((u, v) if along == 'x' else (v, u)), tone(base, round(lift + step)))
    return im


# How far each row of a round thing n pixels across is drawn in, from its far edge to its near one.
ROUND = {4: (1, 0, 0, 1), 5: (1, 0, 0, 0, 1), 6: (1, 0, 0, 0, 0, 1), 7: (2, 1, 0, 0, 0, 1, 2), 8: (2, 1, 0, 0, 0, 0, 1, 2), 9: (2, 1, 0, 0, 0, 0, 0, 1, 2),
         10: (2, 1, 0, 0, 0, 0, 0, 0, 1, 2), 12: (3, 2, 1, 0, 0, 0, 0, 0, 0, 1, 2, 3)}


def rounds(n, colors, cut=None):
    """A round thing from above, drawn in rings from its edge inward, the last color going on to the middle. A ring may be a color and how much lighter its
    upper left is than that, its lower right as much darker: a rim stands up so, and with a number below nothing a hollow goes down."""
    cut = cut or ROUND[n]; at = {(x, y) for y in range(n) for x in range(cut[y], n - cut[y])}; im = Image.new('RGBA', (n, n), (0, 0, 0, 0)); step = 0
    while at:
        c, lit = colors[min(step, len(colors) - 1)] if isinstance(colors[min(step, len(colors) - 1)], tuple) else (colors[min(step, len(colors) - 1)], 0)
        inner = set() if step >= len(colors) - 1 else {(x, y) for x, y in at if all((x + i, y + j) in at for i in (-1, 0, 1) for j in (-1, 0, 1))}
        for x, y in at - inner:
            put(im, x, y, tone(c, lit if x + y < n - 2 else -lit if x + y > n else 0))
        at, step = inner, step + 1
    return im


class Things:
    """A sheet, what is painted on it, and the things whose boxes show it. A box is only noted down when it is named and laid when the sheet is closed, so
    that pictures and boxes may be written in any order."""
    def __init__(self, name, size=32):
        self.sheet, self.kinds = Sheet(HOME + name, size), {}

    def paint(self, key, im, ink=None):
        im = art(im, ink) if ink else im; self.sheet.put(key, im); return im

    def rod(self, key, im, ink=None):
        """What runs across the picture, and under its name with a z behind it the same running down, for a thing that lies along z."""
        self.paint(key + 'z', self.paint(key, im, ink).transpose(Image.Transpose.TRANSPOSE))

    def box(self, x0, y0, z0, x1, y1, z1, all_=None, only=None, glow=None, turn=None, **faces):
        """`turn` is an axis, an angle and the point it is turned about; `glow` the light it shines with by itself."""
        def lay():
            e = part(self.sheet, (x0, y0, z0), (x1, y1, z1), all_, only=only, **faces)
            if turn:
                e['rotation'] = {'origin': list(turn[2]), 'axis': turn[0], 'angle': turn[1]}
            if glow:
                e['shade'] = False
                for f in e['faces'].values():
                    f['neoforge_data'] = {'block_light': glow, 'sky_light': 0}
            return e
        return lay

    def sheet_of(self, x0, z0, w, d, y, up, down=None, turn=None):
        """A leaf, a slip, a flat thing without a side of its own, seen from above and from below."""
        return self.box(x0, y, z0, x0 + w, y, z0 + d, up=up, down=down or up, north=None, south=None, east=None, west=None, turn=turn)

    def pane(self, across, at, u0, y0, u1, y1, spec, glow=None, turn=None):
        """A leaf standing on edge without a thickness of its own: at one z, going along x, or at one x, going along z. It is the same leaf from behind, so
        its two sides mirror each other."""
        def lay():
            lo, hi = ((u0, y0, at), (u1, y1, at)) if across == 'x' else ((at, y0, u0), (at, y1, u1))
            e = self.box(*lo, *hi, spec, only=('south', 'north') if across == 'x' else ('west', 'east'), glow=glow, turn=turn)(); back = e['faces']['north' if across == 'x' else 'east']
            u = back['uv']; back['uv'] = [u[2], u[1], u[0], u[3]]; e['shade'] = False
            return e
        return lay

    def tube(self, x, z, n, y0, y1, out, rim, inn, wall=1, cut=1):
        """An upright vessel n pixels across, open at the top, its four corners cut: `out` is one side of it seen whole, `rim` it from above, `inn` one wall inside."""
        a, b, w, c = x, z, wall, cut
        return [
            self.box(a + c, y0, b, a + n - c, y1, b + w, north=(out, c, 0), south=(inn, 0, 0), up=(rim, c, 0), west=(out, 0, 0), east=(out, n - c, 0), down=None),
            self.box(a + c, y0, b + n - w, a + n - c, y1, b + n, south=(out, c, 0), north=(inn, 0, 0), up=(rim, c, n - w), west=(out, n - c, 0), east=(out, 0, 0), down=None),
            self.box(a, y0, b + c, a + w, y1, b + n - c, west=(out, c, 0), east=(inn, 0, 0), up=(rim, 0, c), north=(out, n - c, 0), south=(out, 0, 0), down=None),
            self.box(a + n - w, y0, b + c, a + n, y1, b + n - c, east=(out, c, 0), west=(inn, 0, 0), up=(rim, n - w, c), north=(out, 0, 0), south=(out, n - c, 0), down=None)]

    def disc(self, x, z, n, y0, y1, up=None, side=None, down=None, cut=None):
        """A round slab n pixels across: `side` is it seen from any side, `up` and `down` it from above and below."""
        cut = cut or ROUND[n]; out = []; a = 0
        while a < n:
            b = a
            while b < n and cut[b] == cut[a]:
                b += 1
            k = cut[a]; faces = {}
            if up: faces['up'] = (up, k, a)
            if down: faces['down'] = (down, k, n - b)
            if side:
                faces.update(west=(side, a, 0), east=(side, n - b, 0))
                if a == 0 or cut[a - 1] > k: faces['north'] = (side, k, 0)
                if b == n or cut[b] > k: faces['south'] = (side, k, 0)
            out.append(self.box(x + k, y0, z + a, x + n - k, y1, z + b, **{f: faces.get(f) for f in FACES})); a = b
        return out

    def done(self, kind, *boxes):
        assert kind not in self.kinds and f'models/block/leak/{kind}.json' not in MODELS, kind
        self.kinds[kind] = boxes

    def close(self):
        def laid(of):
            for b in of:
                if isinstance(b, (list, tuple)):
                    yield from laid(b)
                else:
                    e = b()
                    if e['faces']:
                        yield e
        for kind, boxes in self.kinds.items():
            # A table runs on over eight cells: its cloth takes the light as a wall does, or each cell would be a square of its own.
            table = kind.startswith(('place_', 'table_', 'bread_'))
            MODELS[f'models/block/leak/{kind}.json'] = model(self.sheet, list(laid(boxes)), particle=True, occlusion=table, render='cutout')
        PICTURES[self.sheet.name] = self.sheet.image()


# ------------------------------------------------------------------------------------------------ the mugs and their hooks
def mugs():
    """Three mugs, each its own glaze, and the hooks they hang on."""
    t = Things('mugs', 32)
    glazes = {
        # The blue runs thin and pale at the rim and has pooled dark at the foot.
        'blue': ("""
            rrrrr
            blbbd
            blbbd
            bbbdd
            ddddd""", {'r': '#9fcfe0', 'b': '#2f86b8', 'l': '#5fb0d6', 'd': '#1f6390'}, '#9fcfe0', '#7fb6cc', '#235f84', '#184762', '#c4b28e', '#2f86b8', '#1f6390'),
        # The cream is oatmeal stoneware, flecked with iron.
        'cream': ("""
            rrrrr
            clcce
            cckce
            clcce
            ekeee""", {'r': '#f6f0df', 'c': '#e2d9c1', 'l': '#f1ead6', 'e': '#c6bb9f', 'k': '#a88d62'}, '#f6f0df', '#e6dcc4', '#b9ae92', '#968b70', '#a9885a', '#e2d9c1', '#c6bb9f'),
        # The red's rim has gone brown in the kiln.
        'red': ("""
            iiiii
            rlrrd
            rlrrd
            rrrdd
            ddddd""", {'i': '#d79a72', 'r': '#a93630', 'l': '#cf5a4c', 'd': '#7b2322'}, '#d79a72', '#b97b58', '#8a2c28', '#5a1b1b', '#b99a72', '#a93630', '#7b2322')}
    for name, (side, ink, rim, rim_low, inn, floor, foot, ear, ear_low) in glazes.items():
        t.paint(name, side, ink)
        t.paint(name + '_rim', '.rrr.\nrrrrl\nrrrrl\nrrrrl\n.lll.', {'r': rim, 'l': rim_low})
        t.paint(name + '_in', 'iii\nddd\nddd\nddd\nddd', {'i': inn, 'd': tone(inn, -12)})
        t.paint(name + '_floor', 'ddd\ndff\ndff', {'d': tone(floor, -10), 'f': floor})
        t.paint(name + '_foot', flat(3, 3, foot, 1, 0))
        t.paint(name + '_ear', 'eee\need\need\nddd', {'e': ear, 'd': ear_low})
    t.paint('board', 'lll\nwwd\nwdd', {'l': '#a87c4c', 'w': '#80592f', 'd': '#5c3e20'})
    t.paint('board_side', 'l\nw\nd', {'l': '#8d6538', 'w': '#6d4a27', 'd': '#4d331b'})
    t.paint('brass', 'gbb\nbbd\nbdd', {'g': '#f0d584', 'b': '#c59b3f', 'd': '#8b6726'})

    def mug(name, x, z, y, ear):
        """Its ear stands on the side `ear` (1 east, -1 west), `z` pixels back or forth of its middle."""
        side, back = ear; near, far, w = (x + 5, x + 7, z + 2) if side > 0 else (x - 2, x - 3, z + 2); w += back
        return [t.tube(x, z, 5, y + 1, y + 6, name, name + '_rim', name + '_in'), t.box(x + 1, y + 1, z + 1, x + 4, y + 1.5, z + 4, up=name + '_floor', down=name + '_foot'),
                t.box(x + 1, y, z + 1, x + 4, y + 1, z + 4, name + '_foot'),
                t.box(near, y + 4, w, near + 2, y + 5, w + 1, name + '_ear'), t.box(near, y + 1, w, near + 2, y + 2, w + 1, (name + '_ear', 0, 3)), t.box(far, y + 2, w, far + 1, y + 4, w + 1, (name + '_ear', 2, 1))]
    hook = [t.box(6, 4, 0, 9, 7, 1, south='board', north='board', up='board', down=('board', 0, 2), east='board_side', west='board_side'),
            t.box(7, 5, 1, 8, 6, 4, 'brass'), t.box(7, 6, 3, 8, 7, 4, 'brass', down=None)]
    t.done('hook', hook)
    for name in glazes:
        t.done('cup_' + name, mug(name, 4, 6, 0, (1, 0)))
        t.done('cup_hung_' + name, hook, mug(name, 8, 1, 2, (-1, -1)))
    t.close()


# ------------------------------------------------------------------------------------------------ the kitchen counter
CHINA, CHINA_DIM, CHINA_LOW, LINE = '#f0eee6', '#dcd9cd', '#bdb9ac', '#5b7fa6'


def cracked(im):
    """The crack across the old plate: from a chip in its edge nearly to the other side, bent twice, with one short branch. It starts at the near edge, where
    it shows beside the pot as well."""
    for x, y, c in ((7, 9, '#4f473d'), (7, 8, '#6e655a'), (6, 7, '#6e655a'), (6, 6, '#6e655a'), (5, 5, '#6e655a'), (4, 4, '#7d7468'), (4, 3, '#8d8475'), (3, 2, '#a39b8d'), (8, 6, '#a39b8d'), (7, 7, '#a39b8d')):
        put(im, x, y, c)
    return im


def counter():
    """What stands on the counter: the cracked plate, the geranium, the sink, and the bread and the candle of the other small rooms."""
    t = Things('counter', 64)
    # The plate has lost its blue line in two places.
    plate = rounds(10, ('#8fa3b5', (CHINA, 5), ('#e4e1d7', -6), CHINA))
    for x, y in ((2, 0), (3, 0), (9, 6), (1, 8)):
        put(plate, x, y, CHINA_DIM)
    t.paint('plate', cracked(plate)); t.paint('plate_side', flat(10, 1, CHINA_LOW, 3, 1)); t.paint('plate_foot', rounds(10, (CHINA_DIM, CHINA_LOW, CHINA_DIM)))
    plate = t.disc(3, 3, 10, 0, .5, 'plate', 'plate_side', 'plate_foot')
    t.done('plate', plate)

    # The geranium: a clay pot with a white bloom of lime at its foot, round leaves with a dark band, three heads of red petals.
    clay = {'l': '#cf7f56', 'c': '#b9663f', 'd': '#96502f', 'k': '#783e25', 'w': '#cfa58a'}
    t.paint('pot', 'kkkkk\nlcccd\nlcccd\nlcwcd\nwwcwd', clay); t.paint('pot_rim', 'llllccd\nlccccdd', clay)
    t.paint('pot_top', rounds(7, (('#c97a51', 10), '#4a3223', '#3b281c'))); t.paint('pot_foot', rounds(5, ('#96502f', '#783e25')))
    green = {'d': '#2c5a2a', 'g': '#417a35', 'l': '#5f9c48', 'h': '#86b95f', 'k': '#1f4321'}
    t.paint('bush', """
        dggdgd
        ghgdlg
        glgkgd
        dgdghg
        kdlglg
        dgdgdk""", green)
    t.paint('leaf', """
        .hg.
        hgdg
        gdgl
        .gl.""", green)
    t.paint('leaf_low', """
        .dd.
        ddgd
        dgdd
        .dd.""", green)
    t.paint('stalk', 'l\nl\ng\ng\ng\nd', green)
    petals = {'l': '#f0705a', 'r': '#d2342c', 'd': '#a11f22', 'k': '#741419'}
    t.paint('bloom', 'rlr\nlrd\nrdk', petals); t.paint('bloom_top', 'lrl\nrlr\nlrd', petals)

    def geranium(y):
        pot = [t.disc(5, 5, 5, y, y + 4, None, 'pot', 'pot_foot'), t.disc(4, 4, 7, y + 4, y + 6, 'pot_top', 'pot_rim', 'pot_top')]
        bush = t.box(5, y + 6, 5, 10, y + 8, 10, 'bush')

        def leaf(x, z, h, axis=None, angle=0):
            return t.sheet_of(x, z, 4, 4, y + h, 'leaf', 'leaf_low', axis and (axis, angle, (8, y + h, 8)))
        leaves = [leaf(4, 6, 8.5, 'z', 22.5), leaf(8, 5, 8.5, 'z', -22.5), leaf(5, 8, 9, 'x', 22.5), leaf(7, 4, 9.25, 'x', -22.5), leaf(6, 6, 9.5)]
        heads = []
        for x, z, h in ((5, 6, 14.5), (9, 6, 13), (7, 9, 12)):
            heads += [t.box(x, y + h - 2, z, x + 3, y + h, z + 3, 'bloom', up='bloom_top'), t.box(x + 1, y + 8, z + 1, x + 2, y + h - 2, z + 2, ('stalk', 0, 0), up=None, down=None)]
        return [pot, bush, leaves, heads]
    t.done('geranium', geranium(0)); t.done('geranium_plate', plate, geranium(.5))
    sink(t); bread_bag(t); candle(t)
    t.close()


def sink(t):
    """A white stoneware basin with a thick rolled rim, a ledge behind it and a brass bridge tap; the plug lies on the ledge when the water is out."""
    glaze = {'h': '#ffffff', 'w': CHINA, 'd': CHINA_DIM, 'l': CHINA_LOW, 'k': '#9b978b', 'b': '#8a6a45'}
    top = Image.new('RGBA', (14, 14)); fill(top, 0, 0, 13, 13, CHINA); ring(top, 0, 0, 13, 13, '#ffffff', CHINA_DIM); fill(top, 1, 3, 12, 3, CHINA_DIM); ring(top, 1, 3, 12, 12, CHINA_LOW, '#ffffff')
    t.paint('sink_rim', top)
    side = fill(fill(Image.new('RGBA', (14, 2)), 0, 0, 13, 0, CHINA), 0, 1, 13, 1, CHINA_LOW); put(side, 3, 0, '#ffffff'); put(side, 4, 0, '#ffffff')
    t.paint('sink_rim_side', side)
    t.paint('sink_side', """
        kkkkkkkkkkkk
        ddwwwwwwwwdl
        dwwwwwwwwddl
        dllllllllllk""", glaze)
    t.paint('sink_foot', flat(12, 12, CHINA_LOW, 5, 1))
    # Inside: clean it shines, and before the last rinse a gray line shows how high the water stood.
    t.paint('in_clean', """
        dddddddddd
        dwwwwwwwwd
        dwwwwwwwwd
        dwwwwwwwwd
        lddddddddl""", glaze)
    t.paint('in_empty', """
        dddddddddd
        dwwwwwwwwd
        sssasssass
        dwswwwawwd
        lddddddddl""", {**glaze, 's': '#a5a493', 'a': '#8f8d7a'})
    floor = """
        lddddddddl
        dwwwwwwwwd
        dwwwbbwwwd
        dwwbkkgwwd
        dwwbkkgwwd
        dwwwggwwhd
        dwwwwwwhwd
        lddddddddl"""
    brass = {'g': '#e6c76f', 'b': '#a37f33', 'k': '#241f1a'}
    t.paint('floor_clean', floor, {**glaze, **brass})
    # A ring of suds about the plug hole, a brown mark a cup has left.
    t.paint('floor_empty', """
        lddddddddl
        dwwwwwwwud
        duuwbbuwwd
        duubkkguwd
        dwubkkguud
        dmmwgguwwd
        dmwwuuwwwd
        lddddddddl""", {**glaze, **brass, 'u': '#c3cfd3', 'm': '#a88a5e'})
    # Gray water, one pale light on it; and under it, almost invisible, a spoon.
    t.paint('water', """
        mmmmmmmmmm
        maaaaaaaaa
        massaaaaaa
        manssssaaa
        aaaaaalhha
        aaaaaaalla
        aaaaaaaaam
        aaaaaaammm""", {'a': '#93a0a2', 'm': '#7a888c', 'l': '#aab6b6', 'h': '#e6eeec', 's': '#a6b1b0', 'n': '#84918e'})
    t.paint('suds', """
        .wwhw.
        whwwwd
        wwdwhw
        hwwwwd
        .dwwd.""", {'w': '#e9f0f0', 'h': '#ffffff', 'd': '#c2d0d4'})
    t.rod('tap', 'lllllll\nggggggg\nddddddd', {'l': '#f3dc8f', 'g': '#c9a147', 'd': '#8c692b'})
    t.paint('plug', 'gkk\nkkk\nkkd', {'g': '#5b5753', 'k': '#33302d', 'd': '#23201e'})
    t.paint('wisp', """
        ..w.
        .w..
        .w.w
        ..w.
        .w..""", {'w': '#e3eaeb'})
    t.paint('wisp_low', """
        .w..
        w...
        .w..
        .w..""", {'w': '#e3eaeb'})
    rim = [t.box(2, 4, 14, 14, 6, 15, south=('sink_rim_side', 1, 0), up=('sink_rim', 1, 13), down=('sink_rim', 1, 0), east=('sink_rim_side', 0, 0), west=('sink_rim_side', 0, 0)),
           t.box(1, 4, 13, 15, 6, 14, 'sink_rim_side', only=('south', 'east', 'west', 'up'), up=('sink_rim', 0, 12)),
           t.box(1, 4, 5, 3, 6, 13, west=('sink_rim_side', 4, 0), up=('sink_rim', 0, 4), down=('sink_foot', 0, 0)), t.box(13, 4, 5, 15, 6, 13, east=('sink_rim_side', 4, 0), up=('sink_rim', 12, 4), down=('sink_foot', 0, 0)),
           t.box(1, 4, 2, 15, 6, 5, west=('sink_rim_side', 1, 0), east=('sink_rim_side', 1, 0), north='sink_rim_side', up=('sink_rim', 0, 1), down=('sink_rim', 0, 0)),
           t.box(2, 4, 1, 14, 6, 2, north=('sink_rim_side', 1, 0), up=('sink_rim', 1, 0), down=('sink_rim', 1, 0), east=('sink_rim_side', 0, 0), west=('sink_rim_side', 0, 0))]
    body = [t.box(2, 0, 2, 14, 4, 14, 'sink_side', only=('north', 'south', 'east', 'west', 'down'), down='sink_foot')]

    def inside(which):
        w = 'in_' + which
        return [t.box(3, 1, 4, 13, 6, 5, south=w), t.box(3, 1, 13, 13, 6, 14, north=w), t.box(2, 1, 5, 3, 6, 13, east=(w, 1, 0)), t.box(13, 1, 5, 14, 6, 13, west=(w, 1, 0)), t.box(3, 0, 5, 13, 1, 13, up='floor_' + which)]
    tap = [t.box(4, 6, 2, 5, 8, 3, 'tap', only=('north', 'south', 'east', 'west')), t.box(10, 6, 2, 11, 8, 3, 'tap', only=('north', 'south', 'east', 'west')),
           t.box(3, 8, 2, 6, 9, 3, 'tap'), t.box(9, 8, 2, 12, 9, 3, 'tap'), t.box(5, 7, 2, 10, 8, 3, 'tap', only=('north', 'south', 'up', 'down')),
           t.box(7, 8, 2, 8, 9, 7, 'tap', up='tapz', down='tapz'), t.box(7, 7, 6, 8, 8, 7, 'tap', down='plug')]
    plug = t.box(11, 6, 3, 13, 6.5, 5, 'plug')
    frame = [rim, body, tap]
    t.done('sink_clean', frame, inside('clean'), plug); t.done('sink_empty', frame, inside('empty'), plug)
    t.done('sink_full', frame, inside('empty'), t.box(3, 3, 5, 13, 4, 13, up='water'), t.box(3, 4, 9, 9, 4.5, 13, 'suds', only=('up',)), t.box(9, 4, 6, 12, 4.5, 8, 'suds', only=('up',)),
           t.pane('x', 9, 8, 4, 12, 9, 'wisp'), t.pane('x', 11.5, 4, 4.5, 8, 8.5, 'wisp_low'), t.pane('z', 10.5, 7, 4, 11, 9, 'wisp'), t.pane('z', 5.5, 9, 4.5, 13, 8.5, 'wisp_low'))


def bread_bag(t):
    """A bag of brown paper lying on its side, creased and rounded, its mouth cut in teeth, and the end of a loaf looking out of it to the east, where the
    car's door is."""
    paper = {'h': '#dcc7a0', 'l': '#c9b088', 'p': '#b59a71', 'd': '#97805b', 'k': '#76623f', 'x': '#4d3d25', 'y': '#5f4d31'}
    t.paint('bag_top', """
        hhhll.
        hhlldl
        hlldp.
        lldppl
        ldppl.
        dpplll""", paper)
    t.paint('bag_side', """
        lldppl
        ldppl.
        ppplpp
        kddkd.""", paper)
    t.paint('bag_edge', 'hllplh\npllpp.', paper)
    t.paint('bag_end', """
        dlhhllld
        dplllppd
        dpdkkdpd
        kddddddk""", paper)
    t.paint('bag_mouth', """
        yxxxxxxy
        yxxxxxxy
        yxxxxxxy
        kyyyyyyk""", paper)
    crust = {'h': '#f7d489', 'l': '#e3a750', 'c': '#c97f2f', 'd': '#9f5a1c', 'k': '#7b4212', 'w': '#fbeccb'}
    t.paint('loaf_top', """
        lcclcc
        llwlcl
        clwwlc
        lclwwl
        cclclc
        dccdcc""", crust)
    t.paint('loaf_side', 'lclclc\ncccdcc\nddddkd\nkkkkkk', crust)
    t.paint('loaf_end', """
        .hhll.
        hllllc
        lllccd
        .ddkk.""", crust)
    t.done('bread_bag', t.box(3, 0, 5, 4, 4, 11, north=('bag_side', 0, 0), south=('bag_side', 0, 0), west=('bag_end', 1, 0), up=('bag_top', 0, 0)),
           t.box(4, 0, 4, 9, 4, 12, 'bag_side', west='bag_end', east='bag_mouth', up=None, down=None), t.box(4, 4, 4, 9, 4, 5, only=('up',), up='bag_edge'), t.box(4, 4, 11, 9, 4, 12, only=('up',), up='bag_edge'),
           t.box(4, 4, 5, 9, 5, 11, north=('bag_edge', 0, 0), south=('bag_edge', 0, 0), west=('bag_end', 1, 0), east=('bag_mouth', 1, 0), up='bag_top'),
           # the teeth of the mouth, paper-thin
           t.box(9, 0, 4, 10, 4, 12, north=('bag_side', 5, 0), south=('bag_side', 5, 0)), t.box(9, 4, 5, 10, 5, 11, up=('bag_top', 5, 0), down=('bag_top', 5, 0), north=('bag_edge', 5, 0), south=('bag_edge', 5, 0)),
           t.box(9, .5, 6, 13, 4.5, 10, north='loaf_side', south='loaf_side', up=('loaf_top', 0, 1), down=('loaf_top', 0, 1), east=('loaf_end', 1, 0)),
           t.box(9, 1.5, 5, 13, 3.5, 11, north=('loaf_side', 0, 1), south=('loaf_side', 0, 1), up='loaf_top', down='loaf_top', east=('loaf_end', 0, 1)))


def candle(t):
    """A stub of tallow in a copper dish with a tab for the thumb. Its end is soft: it has leaned over a little and run down its side into a puddle."""
    copper = {'h': '#f0a583', 'l': '#d9835f', 'c': '#bd6546', 'd': '#8f4630', 'k': '#6b3323'}
    t.paint('dish', rounds(5, (('#d07a57', 14), '#a45338', '#8f4630'))); t.paint('dish_side', 'lcccd', copper); t.paint('dish_tab', 'hl\nld', copper)
    wax = {'h': '#fffaea', 'w': '#f1e7c9', 'd': '#d8c89c', 'k': '#b8a474', 'y': '#e2cd90'}
    t.paint('stub', 'hw\nhd\nwd\ndk', wax); t.paint('stub_top', 'hw\nwy', wax); t.paint('run', 'h\nw\nd', wax)
    t.paint('puddle', """
        .ww
        whw
        wwd""", wax); t.paint('puddle_side', 'wwd', wax); t.paint('wick', 'kk\nkk\nkk', {'k': '#2a2522'})
    t.done('candle', t.disc(5, 5, 5, 0, .5, 'dish', 'dish_side', 'dish'), t.tube(5, 5, 5, .5, 1, 'dish_side', 'dish', 'dish_side'), t.box(10, .5, 7, 11, 1, 8, 'dish_tab'),
           t.box(6, .5, 6, 9, 1, 9, 'puddle_side', up='puddle', down=None), t.box(6, 1, 6.5, 8, 3, 8.5, ('stub', 0, 1), up='stub_top', down=None), t.box(6.5, 3, 6.5, 8.5, 4, 8.5, 'stub', up='stub_top', down='stub_top'),
           t.box(8, 1, 7, 8.5, 2, 8, 'run', down=None), t.box(7.5, 4, 7.25, 8, 5, 7.75, 'wick', down=None))


# ------------------------------------------------------------------------------------------------ the Sunday table
OAK = '#4b3221'
BLUE = '#4f74a8'


def china(t, shelved=False):
    """The good china, white with a blue line, as the table, the cupboard and the vase's little table all have it. In the cupboard nobody looks into a cup far
    enough to see its floor, so there its top is drawn in one piece."""
    w = {'h': '#ffffff', 'w': CHINA, 'd': CHINA_DIM, 'l': CHINA_LOW, 'b': BLUE, 'k': '#39598a', 's': '#a7a498', 'c': '#a0988a'}
    t.paint('cup', 'bbbk\nhwwd\nwwdl', w); t.paint('cup_cracked', 'bcbk\nhcwd\nwwcl', w); t.paint('cup_ear', 'wwd\nwwd\ndll', w)
    if shelved:
        t.paint('cup_top', '.hh.\nhssw\nhlsw\n.ww.', w)
        return
    t.paint('cup_rim', '.hh.\nhhhw\nhhww\n.ww.', w); t.paint('cup_in', 'ls\nss\nss', w); t.paint('cup_floor', 'ld\ndw', w)
    t.paint('dish', """
        ..bbbb..
        .bwhhwb.
        bwllddwb
        bhldwwwb
        bhdwwwwb
        bwdwwwhk
        .bwwwhk.
        ..bbkk..""", w); t.paint('dish_side', flat(8, 1, CHINA_LOW, 3, 1))


def good_cup(t, x, y, z, ear='west', side='cup', full=None):
    """Four pixels across and two and a quarter high, on a foot; one can look into it."""
    e = {'west': ((x - 1, z + 1.5, x, z + 2.5), 'x'), 'east': ((x + 4, z + 1.5, x + 5, z + 2.5), 'x'), 'north': ((x + 1.5, z - 1, x + 2.5, z), 'z')}[ear][0]
    return [t.tube(x, z, 4, y + .25, y + 2.25, side, 'cup_rim', 'cup_in'), t.box(x + 1, y, z + 1, x + 3, y + .75, z + 3, 'cup_floor', up=full or 'cup_floor', down='cup_floor'),
            t.box(e[0], y + .75, e[1], e[2], y + 1.75, e[3], 'cup_ear')]


def bowl(t, x, y, z):
    """Six pixels across, with stew in it."""
    return [t.tube(x, z, 6, y, y + 1.75, 'bowl', 'bowl_rim', 'bowl_in'), t.box(x + 1, y, z + 1, x + 5, y + 1.25, z + 5, up='stew')]


def table(t):
    """The cells of the long table. Its cloth lies over the whole of each and hangs down where the table can end: along the diners' side of every cell, at
    the table's foot, and, unseen where another cell stands against it, at both sides of a place, so that the head of the table is covered too."""
    cloth = {'h': '#fbf9f2', 'w': '#efebdf', 'd': '#dcd7c8', 'l': '#c4beac', 'b': BLUE, 'k': '#3f5f8e'}
    top = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            put(top, x, y, ('#f0ece1', '#e8e3d6', '#ddd8c8')[(x % 8 in (3, 4)) + (y % 8 in (3, 4))])
    t.paint('cloth', top)
    fold, low = 'whwdlwhw' * 2, (3, 4, 11, 12)
    drop = Image.new('RGBA', (16, 6), (0, 0, 0, 0))
    for x in range(16):
        n = 5 if x in low else 6
        for y in range(n):
            put(drop, x, y, cloth['h'] if y == 0 and x not in low else cloth[('k' if x in low else 'b') if y == n - 2 else fold[x]])
    t.paint('drop', drop); dim = drop.copy()
    for x in range(16):
        for y in range(6):
            if dim.getpixel((x, y))[3]:
                put(dim, x, y, '#a49e8e')
    t.paint('drop_in', dim)
    wood = {'h': '#7a5638', 'l': '#63442b', 'w': OAK, 'd': '#382416', 'k': '#291a10'}
    t.paint('leg_block', 'lwwd\nlwwd\nlwwd\nkkkk', wood); t.paint('leg_neck', 'lw\nwd\nwd', wood); t.paint('leg_neck_top', 'wd\ndd', wood)
    t.paint('leg_bulb', 'hlwd\nlwwd\nwddk', wood); t.paint('leg_bulb_top', 'hlll\nlwwd\nlwwd\nlddd', wood); t.paint('leg_foot', 'hlwd', wood); t.paint('leg_foot_top', 'hlll\nlwwd\nlwwd\nlddd', wood)
    t.paint('board_foot', flat(16, 16, '#2f1f14', 9, 2))
    steel = {'h': '#d6dde0', 'l': '#a9b3b8', 's': '#89949b', 'd': '#626d75', 'k': '#4a545b', 'b': '#8a5a33', 'c': '#b27a46', 'e': '#5f3b20', 'g': '#d9b75a'}
    # The fork with its handle toward the diner, and the knife, whose edge looks at the plate.
    t.paint('fork', """
        .l.
        .s.
        .s.
        .d.
        lsd
        s.d
        s.d
        s.d""", steel)
    t.paint('fork_odd', """
        cbe
        cbe
        cbe
        .g.
        lsd
        s.d
        s.d
        s.d""", steel)
    t.paint('knife', """
        d.
        d.
        k.
        k.
        lh
        lh
        lh
        s.""", steel)
    t.paint('bowl', 'bbbbbk\nhwwwwd', {'b': BLUE, 'k': '#39598a', 'h': '#ffffff', 'w': CHINA, 'd': CHINA_LOW}); t.paint('bowl_rim', rounds(6, (('#fbfaf5', 4), CHINA))); t.paint('bowl_in', 'dddd\ndddd', {'d': '#a7a498'})
    t.paint('stew', """
        gppd
        gdgg
        dgoo
        egdg""", {'g': '#94602c', 'd': '#774820', 'o': '#d8792a', 'p': '#ecd596', 'e': '#7e9a3c'})
    china(t)

    def half(x0, z0, x1, z1, joint=None, under=0):
        """A turned leg four pixels thick; or, cut flat on the side `joint`, the half of one that its neighbor's half makes whole. Where the cloth hangs down
        over that side the upper part stands `under` pixels behind it."""
        def cut(y0, y1, k, key):
            lo, hi = [x0 + k, z0 + k], [x1 - k, z1 - k]
            if joint:
                i, at = {'west': (0, x0), 'north': (1, z0), 'east': (0, x1), 'south': (1, z1)}[joint]; back = under if y1 > 6 else 0
                if joint in ('west', 'north'): lo[i] = at + back
                else: hi[i] = at - back
            return t.box(lo[0], y0, lo[1], hi[0], y1, hi[1], key, up=key + '_top' if y1 < 7 else None, down=None)
        return [cut(0, 1, 0, 'leg_foot'), cut(1, 3, 1, 'leg_neck'), cut(3, 6, 0, 'leg_bulb'), cut(6, 7, 1, 'leg_neck'), cut(7, 10.5, 0, 'leg_block')]

    def top_(*sides):
        out = [t.box(0, 12, 0, 16, 12.25, 16, 'cloth', down=None), t.box(0, 10.5, 0, 16, 12, 16, down='board_foot'),
               t.box(0, 6, 0, 16, 12, .5, north='drop', south='drop_in', west='drop', east='drop')]
        if 'west' in sides: out.append(t.box(0, 6, .5, .5, 12, 16, west=('drop', 0, 0), east='drop_in'))
        if 'east' in sides: out.append(t.box(15.5, 6, .5, 16, 12, 16, east=('drop', 0, 0), west='drop_in'))
        return out
    place = [top_('west', 'east'), half(0, 1, 2, 5, 'west', .5), half(14, 1, 16, 5, 'east', .5)]
    end = [top_('east'), half(11, 1, 15, 5), half(11, 14, 15, 16, 'south')]
    plate = t.disc(4, 1, 8, 12.25, 12.75, 'dish', 'dish_side')
    knife, fork, odd = t.box(1.5, 12.25, 1, 3.5, 12.5, 9, up='knife'), t.box(12.5, 12.25, 1, 15.5, 12.5, 9, up='fork'), t.box(12.5, 12.25, 1, 15.5, 12.5, 9, up='fork_odd')
    cup = good_cup(t, 2, 12.25, 10)

    laid = [plate, knife, fork]
    t.done('place_bare', place); t.done('table_plain', place); t.done('place_laid', place, laid); t.done('place_odd', place, plate, knife, odd)
    t.done('place_cup', place, laid, cup); t.done('place_bowl', place, laid, cup, bowl(t, 5, 12.75, 2))
    t.done('table_end', end); t.done('table_end_laid', end, laid); t.done('table_end_cup', end, laid, cup)
    bread(t, [top_('west'), half(1, 1, 5, 5), half(1, 14, 5, 16, 'south')])


def bread(t, cell):
    """The loaf on its board at the corner of the table: whole, with three slashes in its crust; and cut, the crumb showing, two slices and the crumbs."""
    t.paint('bread_board', timber(12, 9, '#a9784a', 21)); t.paint('bread_board_side', timber(12, 1, '#7d5531', 22))
    crust = {'h': '#f0c67c', 'l': '#dba14f', 'c': '#c17d35', 'd': '#985a22', 'k': '#754017', 'w': '#f8ecca', 'm': '#ecd6a4'}
    t.paint('crust_top', """
        cllcllclc
        llwllwllw
        lwclwclwl
        wclwclwcl
        dccdccdcd""", crust)
    t.paint('crust_side', 'lclclcclc\ncccdcccdc\ndddkddddk', crust)
    t.paint('crust_end', '.lll.\nlcccd\nddddk', crust); t.paint('crumb', '.ccc.\ncwmwc\ncmwmc\nccccc', crust)
    t.paint('slice', """
        .ccc.
        cwwmc
        cmwwc
        cwmwc
        ccccc""", crust)
    t.paint('slice_flat', """
        ccc
        cww
        cwm
        cmw
        ccc""", crust)
    t.paint('crumbs', """
        .m..w.
        w..m.m""", crust)
    steel = {'h': '#d6dde0', 'l': '#a9b3b8', 'd': '#626d75', 'b': '#6a4427', 'c': '#8d5f38', 'k': '#3e2716'}
    t.paint('bread_knife', 'cccbhhhhh.\nbbbklldldl', steel)
    board = [t.box(2, 12.25, 4, 14, 12.75, 13, 'bread_board_side', up='bread_board', down=None)]
    knife = t.box(3, 12.75, 10.5, 13, 13, 12.5, up='bread_knife')

    def loaf(n, end):
        return [t.box(3, 12.75, 5, 3 + n, 14.75, 10, 'crust_side', only=('north', 'south', 'west', 'east', 'up'), north=('crust_side', 0, 1), south=('crust_side', 0, 1), west=('crust_end', 0, 1), east=(end, 0, 1), up='crust_top'),
                t.box(4, 14.75, 6, 3 + n - (end == 'crust_end'), 15.5, 9, 'crust_side', only=('north', 'south', 'west', 'east', 'up'), west=('crust_end', 1, 0), east=(end, 1, 0), up=('crust_top', 1, 1))]
    t.done('bread_board', cell, board, knife, loaf(9, 'crust_end'))
    slices = [t.box(8, 12.75, 5, 9, 15.5, 10, 'crust_side', only=('north', 'south', 'east', 'west', 'up'), east=('slice', 0, 0), west=('slice', 0, 0), up=('crust_top', 0, 0), turn=('z', -22.5, (8, 12.75, 8))),
              t.box(10.5, 12.75, 4.5, 13.5, 13.25, 9.5, 'crust_side', up='slice_flat', down=None)]
    t.done('bread_cut', cell, board, knife, loaf(4, 'crumb'), slices, t.box(5, 12.75, 10, 11, 12.8, 12, up='crumbs'))


def vase(t):
    """A blue-gray vase with a daisy, a poppy and a marigold, on its little table by the door; and beside it the cracked cup with a pink from the bunch in it."""
    glaze = {'h': '#c3cee1', 'l': '#93a4c2', 'w': '#7486a8', 'd': '#566888', 'k': '#3d4c68', 'x': '#1c2431'}
    t.paint('vase', 'lwwd\nhhhl\nlwwd\nwddk', glaze); t.paint('vase_top', '.ll.\nlwwd\nlwwd\n.dd.', glaze); t.paint('vase_low', '.kk.\nkkkk\nkkkk\n.kk.', glaze)
    t.paint('neck', 'hl\nwd', glaze); t.paint('neck_top', 'xx\nxx', glaze)
    green = {'l': '#7fb05a', 'g': '#57883f', 'd': '#3b6530'}
    t.paint('leaves', """
        .g....
        lg..g.
        dgg.gl
        .dggd.
        ..dg..""", green)
    t.paint('leaves_low', """
        g...l
        gg.gg
        .gdg.""", green)
    t.paint('leaves_side', """
        ..l.
        g.gg
        gdg.
        .gd.
        .dg.""", green)
    t.paint('stalk', 'l\ng\ng\nd\ng\ng\nd\nd', green)
    for name, (h, w, d, m, n) in {'daisy': ('#ffffff', '#f1f0e8', '#cfd1cc', '#f0c33f', '#c48d22'), 'poppy': ('#f37a5e', '#dc4632', '#a92824', '#4a1d20', '#2c1216'),
                                  'marigold': ('#fbdd74', '#f0b734', '#cb8a1f', '#b4641c', '#8a4714'), 'pink': ('#fac9d8', '#ea93b2', '#c56a90', '#f3df9a', '#d8b25c')}.items():
        ink = {'h': h, 'w': w, 'd': d, 'm': m, 'n': n}; t.paint(name, '.hw.\nhmmw\nwmnd\n.wd.', ink); t.paint(name + '_edge', 'hw\nwd', ink)

    def head(name, x, y, z):
        """A round flower a pixel thick that looks at whoever stands before the vase."""
        e = name + '_edge'
        return [t.box(x + 1, y + 3, z, x + 3, y + 4, z + 1, north=(name, 1, 0), south=(name, 1, 0), up=e, east=e, west=e), t.box(x, y + 1, z, x + 4, y + 3, z + 1, north=(name, 0, 1), south=(name, 0, 1), east=e, west=e, up=None),
                t.box(x + 1, y, z, x + 3, y + 1, z + 1, north=(name, 1, 3), south=(name, 1, 3), down=e, east=e, west=e)]

    def stalk(x, z, y0, y1):
        return t.box(x, y0, z, x + 1, y1, z + 1, 'stalk', down=None)
    jug = [t.disc(5, 5, 4, 0, 4, 'vase_top', 'vase', 'vase_low'), t.box(6, 4, 6, 8, 6, 8, 'neck', up='neck_top', down=None)]
    bunch = [t.pane('x', 7.5, 4, 6, 10, 11, 'leaves'), t.pane('z', 6.5, 5, 6, 9, 11, 'leaves_side'), stalk(6, 7, 6, 11),
             head('daisy', 4, 10, 6), head('poppy', 6, 7, 5), head('marigold', 5, 8, 8)]
    t.paint('cup_water', 'mw\nwm', {'m': '#8fb0b8', 'w': '#b7d0d4'})
    posy = [good_cup(t, 9, 0, 8, 'north', 'cup_cracked', 'cup_water'), stalk(10, 9, .75, 7), head('pink', 9, 5, 8), t.pane('x', 9.5, 8, 2, 13, 5, 'leaves_low')]
    t.done('vase_flowers', jug, bunch); t.done('vase_cup', jug, bunch, posy)


def hatch(t):
    """The sill of the hatch to the kitchen, its grain going on through all three cells; and on it, on a striped cloth, the bowls for the six places."""
    wood = {'l': '#8a6343', 'd': '#4a3020'}
    t.paint('sill', timber(16, 16, '#6b4a31', 51)); t.paint('sill_edge', over(timber(16, 2, '#7a563a', 52), 'l' * 16 + '\n' + ' ' * 0 + 'd' * 16, wood)); t.paint('sill_foot', flat(16, 16, '#3a2618', 53, 2))
    runner = Image.new('RGBA', (16, 12))
    for y, c in enumerate('wbwwwwwwwwbw'):
        fill(runner, 0, y, 15, y, {'w': '#ece8db', 'b': BLUE}[c])
    for x in range(1, 16, 2):
        put(runner, x, 0, '#dcd7c8'); put(runner, x, 11, '#dcd7c8')
    t.paint('runner', runner); t.paint('runner_edge', flat(16, 1, '#c4beac', 54, 0))
    sill = t.box(0, 0, 0, 16, 2, 16, up='sill', north='sill_edge', south='sill_edge', east='sill_edge', west='sill_edge', down='sill_foot')
    t.done('hatch_empty', sill); t.done('hatch_bowls', sill, t.box(0, 2, 2, 16, 2.25, 14, 'runner_edge', only=('north', 'south', 'up'), up='runner'), bowl(t, 1, 2, 5), bowl(t, 9, 2, 5))


# ------------------------------------------------------------------------------------------------ the sideboard and the cupboard
def dresser():
    """The sideboard, two of a kind side by side, and the cupboard of the good cups on its chest of drawers."""
    t = Things('dresser', 64); china(t, shelved=True)
    wood = {'h': '#8a6343', 'l': '#6f4d33', 'w': '#5a3c27', 'p': '#644430', 'd': '#432c1c', 'k': '#2c1c12', 'x': '#1a110b'}
    # The front, a rail over the doors and one over the drawer. Where the drawer runs it is dark; its own front stands before that when it is shut.
    front = timber(16, 13, wood['w'], 31, lively=.6); fill(front, 1, 1, 14, 3, wood['x']); fill(front, 0, 0, 15, 0, wood['d']); fill(front, 0, 4, 15, 4, wood['l']); fill(front, 1, 5, 14, 11, wood['k'])
    t.paint('front', front)
    t.paint('door', """
        llllllw
        lwwwwwd
        lwkkkpd
        lwkpphd
        lwkpphd
        lwphhhd
        wdddddd""", wood)
    t.paint('door_edge', 'lllllll', wood)
    t.paint('drawer', """
        llllllllllllll
        lwwwwwwwwwwwwd
        dddddddddddddd""", wood)
    end = timber(14, 13, wood['w'], 33, 'y', .6); ring(end, 0, 0, 13, 12, wood['l'], wood['d']); ring(end, 3, 2, 11, 10, wood['k'], wood['l'])
    t.paint('end', end); t.paint('plinth', flat(16, 1, wood['k'], 35, 2))
    top = timber(16, 16, '#6b4a31', 36, lively=.8); t.paint('top', top); t.paint('top_edge', timber(16, 1, wood['h'], 37, lively=.6))
    brass = {'g': '#f0d584', 'b': '#c59b3f', 'd': '#8b6726'}
    t.paint('pull', 'gbbd', brass); t.paint('drop', 'g\nb\nd', brass)
    # The tray of the drawer lined with green baize: two forks, one of them with a wooden handle, a knife, the big spoon.
    steel = {'h': '#e2e8ea', 's': '#b3bdc2', 'd': '#7c878e', 'k': '#4b555c', 'f': '#3f5a41', 'g': '#33492f', 'b': '#9a6438', 'w': '#6f4d33'}
    t.paint('tray', """
        hfsghfsghwhh
        hfsghfsghwsh
        hssghssgswsd
        fdffgbgfkwdf""", steel)
    t.paint('tray_side', 'llll\nwwww\ndddd', wood); t.paint('tray_rim', 'l\nl\nl\nl', wood)

    body = [t.box(0, 1, 2, 16, 14, 16, north='front', east='end', west='end'), t.box(0, 0, 3, 16, 1, 16, 'plinth', only=('north', 'east', 'west')),
            t.box(0, 14, .5, 16, 15, 16, 'top_edge', south=None, up='top', down='top'),
            *(t.box(x, 2, 1, x + 7, 9, 2, north='door', east='door_side', west='door_side', up='door_edge', down='door_edge') for x in (1, 8)),
            t.box(6, 5, .5, 7, 7, 1, 'drop'), t.box(9, 5, .5, 10, 7, 1, 'drop')]
    t.paint('door_side', 'l\nw\nw\nw\nw\nw\nd', wood)

    def drawer(z):
        return [t.box(1, 10, z, 15, 13, z + 1, 'drawer', east='door_side', west='door_side'), t.box(6, 11, z - 1, 10, 12, z, 'pull')]
    t.done('sideboard_shut', body, drawer(1))
    t.done('sideboard_open', body, drawer(-3), t.box(2, 10, -2, 14, 12, 2, up='tray', down='tray'), *(t.box(x, 10, -2, x + 1, 12.5, 2, east='tray_side', west='tray_side', up='tray_rim', down='tray_rim') for x in (1, 14)))

    # The cupboard stands open to the room; its inside is painted, so that the white cups show from the door. Three shelves, two cups to each, every
    # one on its saucer.
    inside = fill(Image.new('RGBA', (12, 13)), 0, 0, 11, 12, '#7b968c')
    for x in (3, 7, 11):
        fill(inside, x, 0, x, 12, '#6e887e')
    for y in (0, 4, 9):
        fill(inside, 0, y, 11, y, '#5b726a')
    t.paint('inside', inside); t.paint('inside_side', fill(Image.new('RGBA', (10, 13)), 0, 0, 9, 12, '#6d877e'))
    t.paint('shelf', timber(12, 11, '#7a573b', 41, lively=.7)); t.paint('shelf_edge', timber(14, 1, wood['h'], 42, lively=.6)); t.paint('shelf_low', timber(12, 12, wood['d'], 46, lively=.6))
    side = timber(12, 15, wood['w'], 43, 'y', .7); ring(side, 0, 0, 11, 14, wood['l'], wood['d']); t.paint('cup_side', side); t.paint('stile', timber(1, 15, wood['l'], 47, 'y', .7))
    t.paint('back', timber(14, 15, wood['d'], 44, 'y', .7)); t.paint('cup_roof', timber(14, 12, '#6b4a31', 45, lively=.8))
    case = [t.box(1, 0, 3, 2, 15, 15, north='stile', west='cup_side', up=('cup_roof', 0, 0)), t.box(14, 0, 3, 15, 15, 15, north='stile', east='cup_side', up=('cup_roof', 13, 0)),
            t.box(2, 14, 3, 14, 15, 15, north='shelf_edge', up=('cup_roof', 1, 0), down='shelf_low'), t.box(2, 0, 3, 14, 1, 14, north='shelf_edge', up='shelf'),
            *(t.box(2, y, 3.5, 14, y + .5, 14, north='shelf_edge', up='shelf', down='shelf_low') for y in (5, 9.5)),
            t.box(2, 1, 14, 14, 14, 15, north='inside'), t.box(1, 0, 14.5, 15, 15, 15, south='back'), t.box(1, 1, 4, 2, 14, 14, east='inside_side'), t.box(14, 1, 4, 15, 14, 14, west='inside_side')]
    t.paint('saucer', """
        .bbbb.
        bhhwwb
        bhddwb
        bwdhwk
        bwwwhk
        .bbkk.""", {'b': BLUE, 'k': '#39598a', 'h': '#ffffff', 'w': CHINA, 'd': '#d3cfc2'}); t.paint('saucer_side', 'wwwddd', {'w': CHINA, 'd': CHINA_DIM})
    spots = [(x, y, z) for y in (10, 5.5, 1) for x, z in ((2, 4), (8, 6))]
    saucers = [t.disc(x, z, 6, y, y + .5, 'saucer', 'saucer_side') for x, y, z in spots]
    cups = [[t.disc(x + 1, z + 1, 4, y + .5, y + 2.75, 'cup_top', 'cup_cracked' if n == 2 else 'cup'), t.box(x, y + 1.25, z + 2.5, x + 1, y + 2.25, z + 3.5, 'cup_ear')] for n, (x, y, z) in enumerate(spots)]
    t.done('cupboard_empty', case, saucers); t.done('cupboard_cups', case, saucers, cups)
    t.close()


# ------------------------------------------------------------------------------------------------ the kitchen at dawn, and the lay-by
def kettle(t):
    """A steel kettle on the ring of the stove: cold; on, with tongues of flame under it; boiled, with a wisp of steam at its spout."""
    steel = {'h': '#e9eef0', 'l': '#c3ccd1', 'w': '#9da8af', 'd': '#77838b', 'k': '#525d65', 'x': '#2b3136'}
    t.paint('belly', """
        llhlwwdd
        wlhlwwdk
        wwlwwddk""", steel)
    t.paint('belly_top', rounds(8, (('#c3ccd1', 14), ('#9da8af', 12), '#9da8af'))); t.paint('belly_low', rounds(8, ('#525d65', '#3f484e')))
    t.paint('shoulder', 'lhlwwd', steel)
    t.paint('shoulder_top', """
        .llll.
        lhkkkw
        lkllwx
        lklwwx
        wkwwdd
        .wxxd.""", steel)
    black = {'h': '#6b6864', 'l': '#4a4744', 'w': '#34322f', 'd': '#211f1d'}
    t.paint('grip', 'hhllll\nwwwwwd', black); t.paint('knob', 'hl\nwd', black); t.paint('spout', 'lw\nwd\nwd', steel); t.paint('spout_top', 'lw\nxx', steel); t.paint('post', 'l\nw\nd', steel)
    iron = {'l': '#5a5753', 'w': '#3f3d3a', 'd': '#2a2826', 'x': '#181716'}
    t.paint('ring', """
        lllllw
        lxxxxd
        lxddxd
        lxddxd
        lxxxxd
        wddddd""", iron); t.paint('ring_side', 'lwwwwd', iron); t.paint('prong', 'lw\nwd', iron)
    # Tongues of flame out from under the ring, the color of a stove, not of gas.
    t.paint('flame', """
        .r....o.
        ro.o.oy.
        yy.yo.yo""", {'y': '#ffe58a', 'o': '#ffae38', 'r': '#f06f1c'})
    t.paint('steam', """
        .ww.
        w.w.
        ..ww
        ...w""", {'w': '#f4f8f8'})
    t.paint('steam_side', """
        ww..
        .w.w
        .ww.
        ..w.""", {'w': '#f4f8f8'})
    stove = [t.box(5, 0, 5, 11, .5, 11, 'ring_side', up='ring', down=None), *(t.box(x, .5, z, x + 1, 2, z + 1, 'prong', only=('north', 'south', 'east', 'west')) for x, z in ((5, 5), (10, 5), (5, 10), (10, 10)))]
    pot = [t.disc(4, 4, 8, 2, 5, 'belly_top', 'belly', 'belly_low'), t.disc(5, 5, 6, 5, 6, 'shoulder_top', 'shoulder'), t.box(7, 6, 7, 9, 7, 9, 'knob', down=None),
           t.box(12, 2.5, 7, 13, 4.5, 9, 'spout', only=('north', 'south', 'up', 'down', 'east')), t.box(13, 3.5, 7, 14, 5.5, 9, 'spout'), t.box(14, 4.5, 7, 15, 6.5, 9, 'spout', up='spout_top'),
           t.box(5, 6, 7.5, 6, 9, 8.5, 'post', only=('north', 'south', 'east', 'west')), t.box(10, 6, 7.5, 11, 9, 8.5, 'post', only=('north', 'south', 'east', 'west')), t.box(5, 9, 7, 11, 10, 9, 'grip')]
    fire = [t.pane(across, at, 4, 0, 12, 3, 'flame', glow=15) for across in 'xz' for at in (4.5, 11.5)]
    steam = [t.pane('x', 8, 11, 6, 15, 10, 'steam', glow=9), t.pane('z', 14.5, 6, 6, 10, 10, 'steam_side', glow=9)]
    t.done('kettle_cold', stove, pot); t.done('kettle_on', stove, pot, fire); t.done('kettle_boiled', stove, pot, fire, steam)


def tea(t, y):
    """An everyday cup with a green line, on its saucer."""
    return [t.disc(5, 5, 6, y, y + .5, 'tea_saucer', 'tea_saucer_side', 'tea_saucer'), t.tube(6, 6, 4, y + 1, y + 4, 'tea_cup', 'tea_rim', 'tea_in'), t.box(7, y + .5, 7, 9, y + 1.5, 9, 'tea_foot'),
            t.box(10, y + 3, 7.5, 11.5, y + 3.5, 8.5, 'tea_ear'), t.box(11, y + 2, 7.5, 11.5, y + 3, 8.5, 'tea_ear', only=('north', 'south', 'east', 'west')), t.box(10, y + 1.5, 7.5, 11.5, y + 2, 8.5, 'tea_ear')]


def poured(t, y):
    """The tea in it, to the brim. Over the rim, whoever stands at the counter hardly sees that, so the string of the bag hangs out on their side with its tag."""
    return [t.box(7, y + 1, 7, 9, y + 3.75, 9, up='tea'), t.box(7.25, y + 2, 5.75, 7.75, y + 4, 6, 'tea_string', south=None, down=None), t.box(7, y + 1, 5.75, 8, y + 2, 6, 'tea_tag', south=None)]


def side_table(t):
    """A little oak table on turned legs, a ring on it where cups have stood; and with the cup set down on it."""
    oak = {'h': '#d6ac70', 'l': '#c2955a', 'w': '#a97e48', 'd': '#8a6437', 'k': '#674827'}
    top = timber(14, 14, '#b88b52', 61, lively=.8); ring(top, 0, 0, 13, 13, oak['h'], oak['d'])
    over(top, """
        .dd.
        d..d
        d..d
        .dd.""", {'d': '#9c7341'}, 9, 8)
    t.paint('side_top', top); t.paint('side_edge', timber(14, 1, oak['w'], 62, lively=.6)); t.paint('apron', timber(10, 2, oak['w'], 63, lively=.6)); t.paint('side_low', flat(14, 14, oak['k'], 64, 2))
    t.paint('side_block', 'lw\nwd\nwd', oak); t.paint('side_shaft', 'l\nw\nw\nd\nl\nw', oak); t.paint('side_ball', 'hw\nwd', oak)

    def leg(x, z):
        return [t.box(x, 7, z, x + 2, 10, z + 2, 'side_block', only=('north', 'south', 'east', 'west', 'down')), t.box(x + .5, 1, z + .5, x + 1.5, 7, z + 1.5, 'side_shaft', only=('north', 'south', 'east', 'west')),
                t.box(x, 4, z, x + 2, 5, z + 2, 'side_ball'), t.box(x, 0, z, x + 2, 1, z + 2, 'side_ball', down=None)]
    frame = [t.box(1, 10, 1, 15, 11, 15, 'side_edge', up='side_top', down='side_low'), [leg(x, z) for x in (2, 12) for z in (2, 12)],
             t.box(4, 8, 2.5, 12, 10, 3, 'apron', only=('north', 'south', 'down')), t.box(4, 8, 13, 12, 10, 13.5, 'apron', only=('north', 'south', 'down')),
             t.box(2.5, 8, 4, 3, 10, 12, 'apron', only=('east', 'west')), t.box(13, 8, 4, 13.5, 10, 12, 'apron', only=('east', 'west'))]
    t.done('side_empty', frame); t.done('side_cup', frame, tea(t, 11), poured(t, 11))


def potatoes(t):
    """Potatoes in a brown bowl with a paring knife beside it; then pale, in cold water, and a curl of peel by the knife."""
    clay = {'h': '#9a6a4b', 'l': '#7f5237', 'w': '#684029', 'd': '#4e2e1d', 'k': '#371f13'}
    t.paint('pan', """
        hhllllllld
        wlwwwwwwdd
        ddddddddkk""", clay); t.paint('pan_rim', rounds(10, (('#a97957', 12), '#684029'))); t.paint('pan_in', 'dddddddd\nkkkkkkkk\nkkkkkkkk', clay)
    t.paint('pan_foot', 'kkkkkkkk', clay); t.paint('pan_low', rounds(8, ('#371f13', '#371f13'))); t.paint('pan_dark', flat(8, 8, '#2a180e', 71, 1))
    skin = {'h': '#dcb980', 'l': '#c9a165', 'w': '#b1884f', 'd': '#8f6a3a', 'k': '#6f5029'}
    pale = {'h': '#fdf6d6', 'l': '#f3e6b0', 'w': '#e5d291', 'd': '#cbb26c', 'k': '#b2985a'}
    for name, ink in (('raw', skin), ('bare', pale)):
        t.paint(name + '_top', """
            .hl.
            hllw
            lwdw
            .ww.""", ink)
        t.paint(name, 'llwd\nwwdk', ink)
    t.paint('cold_water', """
        aaaaaaaa
        abbaaaaa
        aaaaabba
        aaaaaaaa
        abaaaaaa
        aaaaaaaa
        aaaaabba
        aaaaaaaa""", {'a': '#8fb3ba', 'b': '#c3dadd'})
    t.paint('paring', """
        cb
        cb
        gk
        hs
        hs
        hs
        .s""", {'c': '#a06a3c', 'b': '#6d4526', 'g': '#d3b14e', 'k': '#8f7430', 'h': '#d9e0e3', 's': '#8d989f'})
    t.paint('peel', 'bbp\np.b\nbpb', {'b': '#a67d47', 'p': '#f3e6b0'})
    pan = [t.disc(3, 4, 8, 0, 1, None, 'pan_foot', 'pan_low'), t.tube(2, 3, 10, 1, 4, 'pan', 'pan_rim', 'pan_in'), t.box(3, 1, 4, 11, 1.5, 12, up='pan_dark')]
    knife = t.box(12, 0, 3, 14, .25, 10, up='paring')

    def lump(kind, x, y, z):
        """A potato, four pixels across and round."""
        return t.disc(x, z, 4, y, y + 2, kind + '_top', kind)
    t.done('potatoes', pan, knife, lump('raw', 3, 2.5, 4), lump('raw', 7, 3.25, 4), lump('raw', 3, 3, 8), lump('raw', 7, 2.25, 8), lump('raw', 5, 4, 6))
    t.done('potatoes_peeled', pan, knife, t.box(3, 1, 4, 11, 3.25, 12, up='cold_water'), lump('bare', 3, 1.75, 4), lump('bare', 7, 2.75, 4), lump('bare', 3, 2.25, 8), lump('bare', 7, 1.5, 8), lump('bare', 5, 3.75, 6),
           t.box(11, 0, 10, 14, .25, 13, up='peel'))


def supper(t):
    """Bell's plate: meat in its gravy, greens and the potatoes; the same wrapped in paper; and the name on the paper."""
    t.paint('supper_dish', rounds(10, ('#8fa3b5', (CHINA, 5), ('#e4e1d7', -6), CHINA))); t.paint('supper_side', flat(10, 1, CHINA_LOW, 3, 1))
    dish = t.disc(3, 3, 10, 0, .5, 'supper_dish', 'supper_side', 'supper_dish')
    meat = {'h': '#b9764a', 'l': '#99592f', 'w': '#7c4423', 'd': '#5b2f18', 'f': '#d9b48a'}
    t.paint('meat', 'fhlhw\nflwld\nfwldd\n.ddd.', meat); t.paint('meat_side', 'llwwd\ndddd' + 'd', meat)
    t.paint('greens', """
        gl.g
        lgdg
        gdgl
        .gl.""", {'l': '#8cc05b', 'g': '#5c933c', 'd': '#3c6a2b'})
    roast = {'h': '#fbe7a4', 'l': '#efcf7a', 'w': '#dcb159', 'd': '#b98838'}
    t.paint('roast', 'hl\nlw', roast); t.paint('roast_side', 'lw\nwd', roast)
    food = [t.box(5, .5, 7, 10, 1.5, 11, 'meat_side', up='meat', down=None), t.box(4, .5, 4, 8, 1.25, 8, up='greens'), t.box(5, .5, 5, 7, 1.75, 7, up=('greens', 1, 1), north=('greens', 1, 0), south=('greens', 1, 1), east=('greens', 1, 0), west=('greens', 1, 1)),
            *(t.box(x, .5, z, x + 2, 2, z + 2, 'roast_side', up='roast', down=None) for x, z in ((8, 4), (10, 6), (10, 8)))]
    t.done('supper_plate', dish, food)
    # The paper is folded over and tucked in at both ends. The name takes the whole of its breadth, in blue pencil: in capitals it would need twelve pixels,
    # and there are ten.
    paper = {'h': '#faf5e8', 'w': '#ece5d3', 'v': '#dfd7c2', 'd': '#cfc5ad', 'k': '#b3a78c', 'i': '#2f5496'}
    top = art("""
        .hhhhhhhh.
        hwwwwwwvvd
        hwwwwwvvwd
        hwwwwvvwwd
        hvwwvvwwwd
        hvvwwwwwwd
        hwvvwwwwvd
        hwwvvwwvvd
        hkkkkkkkkd
        .dddddddd.""", paper)
    name = over(top.copy(), """
        ii.....i.i
        i.i....i.i
        i.i.ii.i.i
        ii..ii.i.i
        i.i.i..i.i
        i.i.ii.i.i
        ii.....i.i""", paper, 0, 1)
    for key, im in (('parcel', top), ('parcel_name', name)):
        t.paint(key, im.transpose(Image.Transpose.ROTATE_180))
    t.paint('parcel_side', """
        hwwwwwwwwd
        wdwwwwwwdd
        kwdkkkkdwk""", paper)
    for key, up in (('supper_wrapped', 'parcel'), ('supper_named', 'parcel_name')):
        t.done(key, dish, t.disc(3, 3, 10, .5, 3, up, 'parcel_side', None, (1, 0, 0, 0, 0, 0, 0, 0, 0, 1)))


def lay_by(t):
    """Two sandwiches on their paper, egg and cress; the paper with the crumbs; the paper folded small; and two coffees from the petrol station.

    They lie on the bonnet with their backs to the windscreen: whoever eats stands before the car or beside it, and looks at the south and west of these models."""
    paper = {'h': '#fdfcf7', 'w': '#edeae0', 'v': '#dedacd', 'd': '#cbc6b7', 'k': '#aaa594'}
    t.paint('sheet', """
        hhhhhhhhhh
        hwwvwwwwwd
        hwwwwwwwwd
        hwwwwwwwwd
        hwwwwwwwwd
        hwwwwwwwvd
        hvwwwvwwwd
        dddddddddk""", paper)
    bread = {'h': '#f7e8c4', 'l': '#ecd6a2', 'w': '#dcbf83', 'd': '#b98a4c', 'c': '#a56c34', 'y': '#f4cf45', 'o': '#dda52b', 'g': '#5f9a3d', 'n': '#3f7029'}
    t.paint('slice_top', """
        cccc
        cllc
        chlc
        clwc
        hlhl""", bread); t.paint('trimmed_top', """
        hhl
        hll
        lhw
        lww""", bread); t.paint('slice_edge', 'hlhlw', bread); t.paint('slice_crust', 'ccdcc', bread); t.paint('egg', 'ygyoy', bread); t.paint('egg_cut', 'yygy', bread)

    def crusted(x, z):
        """Mara's, cut across: crust on three sides, and on the fourth the white crumb with the egg between."""
        return [t.box(x, .25, z, x + 4, 1, z + 5, 'slice_crust', south='slice_edge', down=None, up=None), t.box(x, 1, z, x + 4, 1.75, z + 5, 'egg', south='egg_cut', up=None, down=None),
                t.box(x, 1.75, z, x + 4, 2.5, z + 5, 'slice_crust', south='slice_edge', up='slice_top', down=None)]

    def trimmed(x, z):
        """The reader's: somebody has cut the crusts off it."""
        return [t.box(x, .25, z, x + 3, 1, z + 4, 'slice_edge', down=None, up=None), t.box(x, 1, z, x + 3, 1.75, z + 4, 'egg_cut', up=None, down=None),
                t.box(x, 1.75, z, x + 3, 2.5, z + 4, 'slice_edge', up='trimmed_top', down=None)]
    t.done('sandwiches', t.box(3, 0, 4, 13, .25, 12, up='sheet', down='sheet'), trimmed(4, 6), crusted(8, 5))
    # Unwrapped it keeps its folds, each field of it lying a little differently in the light. Crumbs, and a leaf of cress.
    t.paint('sheet_open', """
        hhhhwvvvvd
        hwwwwvvdvd
        hwwvwdvvvd
        wwwwvvvvdd
        dvvvdhhhhw
        vvdvdhwwww
        vvvvdhwwvd
        dvvddwwwwd""", paper)
    t.paint('crumb', 'lc\ncd', bread); t.paint('cress', 'gn\nng', bread);
    t.done('wrapper', t.box(3, 0, 4, 13, .25, 12, up='sheet_open', down='sheet_open'), t.box(5, .25, 6, 6, .5, 7, 'crumb'), t.box(10, .25, 9, 11, .5, 10, 'crumb'), t.box(7, .25, 9, 8, .5, 10, 'crumb'), t.box(5, .25, 9, 7, .5, 10, 'cress'),
           t.box(11, .25, 5, 12, .5, 6, 'crumb'))
    # Folded, the last fold does not reach quite over the one below it.
    t.paint('square', """
        hhhw
        hwwv
        wwvd""", paper); t.paint('square_under', """
        dvvd
        wwvv
        wwwv
        wwvd""", paper); t.paint('square_side', 'wwwd', paper); t.paint('square_low', 'kkdk', paper)
    t.done('wrapper_folded', t.box(6, .5, 6, 10, 1, 9, 'square_side', up='square', down=None), t.box(6, 0, 6, 10, .5, 10, 'square_low', up='square_under', down='square_under'))
    cup = {'h': '#ffffff', 'w': '#f0eee6', 'd': '#cfccc0', 'b': '#a8794a', 'l': '#c09161', 'k': '#7c5530', 'x': '#3a2216', 'c': '#5b3a22'}
    t.paint('paper_cup', 'hwd\nlbk\nlbk\nhwd', cup); t.paint('coffee', 'xxx\nxcx\nxxx', cup); t.paint('lip', 'hww', cup); t.paint('lipz', 'h\nw\nw', cup)

    def coffee(x, z):
        return [t.box(x, 0, z, x + 3, 4, z + 3, 'paper_cup', up='coffee', down='coffee'), t.box(x, 4, z, x + 3, 4.5, z + .5, 'lip', down=None), t.box(x, 4, z + 2.5, x + 3, 4.5, z + 3, 'lip', down=None),
                t.box(x, 4, z + .5, x + .5, 4.5, z + 2.5, 'lip', up='lipz', down=None), t.box(x + 2.5, 4, z + .5, x + 3, 4.5, z + 2.5, 'lip', up='lipz', down=None)]
    t.done('coffees', coffee(3, 5), coffee(9, 7))


def morning():
    t = Things('morning', 64)
    kettle(t)
    w = {'h': '#ffffff', 'w': '#f3f0e4', 'd': '#d9d4c3', 'l': '#b9b3a0', 'g': '#6f9a6a', 'k': '#527a50', 's': '#a8a290', 't': '#7a4520', 'b': '#a4632e'}
    t.paint('tea_cup', 'wwwd\ngggk\nwwdl', w); t.paint('tea_rim', '.hh.\nhhhw\nhhww\n.ww.', w); t.paint('tea_in', 'ss\nll\nll', w); t.paint('tea_foot', 'dl\nld', w); t.paint('tea_ear', 'wwd\nwdd', w)
    t.paint('tea', 'tb\ntt', w); t.paint('tea_string', 'c\nc', {'c': '#efe6cb'}); t.paint('tea_tag', 'r', {'r': '#c8432f'}); t.paint('tea_saucer', rounds(6, ('#7fa67a', ('#f6f3e8', 6), '#ddd8c8'))); t.paint('tea_saucer_side', 'wwwddd', w)
    t.done('teacup_empty', tea(t, 0)); t.done('teacup_full', tea(t, 0), poured(t, 0))
    side_table(t); potatoes(t); supper(t); lay_by(t)
    t.close()


def dining():
    t = Things('table', 64)
    table(t); vase(t); hatch(t)
    t.close()


if __name__ == '__main__':
    mugs()
    counter()
    dining()
    dresser()
    morning()
    finish(__doc__, 'staircase_kitchen', PICTURES, MODELS, "the staircase family's kitchens and their Sunday table")

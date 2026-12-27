#!/usr/bin/env python3
"""What stands out of doors in the scenes off the great staircase (0.4.848, docs/STAIRCASE_ROOMS_0_4_848.md): every picture, model and state of block
household_outside (labyrinth/HouseholdOutsideBlock.java names the pieces).

The street, the back yard, the lay-by and the camp on the last landing had been put together of the game's own blocks: a lantern on a fence for the street
lamp, a stripped log for the pear tree's stump, a composter for the dustbin, a fence gate in a hedge, tripwire for a rope. These are the things themselves:

- the street: an old cast-iron lamp four blocks high, and the same lamp in one piece for a car to drive past; the stump of the pear tree and the flagstone
  its root has lifted; a chimney with two pots; two empties in their wire carrier, a note for whoever brings the milk rolled up in one of them;
- the yard: the washing line's post and its bare line, a board fence and its corner, the dustbin, the coal bunker, the pipe that brings the rain down the wall
  with its hopper and its drain, a geranium grown leggy, the mop in its bucket, three canes with beans up them;
- the lay-by: a field gate in two leaves chained together, the parking sign on its post, a litter bin, the dashes down the road;
- the camp: the bare rope between the socks, and the iron bracket at either end of it.

A pixel of a picture is a pixel of the model. The washing line and the camp's rope have the height, the thickness and the colors of the ones the shirts and the
socks hang on (leak_prop's line_empty and camp_line), so that a cell of one runs on into a cell of the other. Run with --check to confirm the committed files.
"""
import math
import random
from PIL import Image
from fittings import FACING_Y, Family, put
from redrawn import FACES, NS, art, flat, mix, part, size_of, tone

F = Family('household_outside', 'household_outside', 'HouseholdOutsideBlock.java', 'Household Yard and Street')


# ------------------------------------------------------------------------------------------------ sheets and boxes
def level(of):
    for e in of:
        if isinstance(e, (list, tuple)):
            yield from level(e)
        else:
            yield e


class Things:
    """One sheet and the pieces whose faces lie on it. A face is a picture of just its own size, or a painter that is asked for one; equal pictures are laid
    once. What lies on top is drawn the way somebody sees it who stands before the piece: its front edge at the picture's foot."""
    def __init__(self, name):
        self.name, self.sheet, self.keys = name, F.sheet(name), {}

    def key(self, im):
        known = (im.size, im.tobytes())
        if known not in self.keys:
            self.keys[known] = f'p{len(self.keys):03d}'; self.sheet.put(self.keys[known], im)
        return self.keys[known]

    def box(self, x0, y0, z0, x1, y1, z1, all_=None, spin=None, glow=None, **faces):
        """`all_` is for every side but the underside, which nobody sees and which is there only if it is named."""
        lo, hi, out = (x0, y0, z0), (x1, y1, z1), {}
        assert all(a <= b for a, b in zip(lo, hi)), (self.name, lo, hi)
        for f in FACES:
            look = faces.pop(f, None if f == 'down' else all_); w, h = (math.ceil(v - 1e-6) for v in size_of(lo, hi, f))
            if look is None or not w or not h:
                continue
            im = look(w, h) if callable(look) else look
            assert im.size == (w, h), (self.name, lo, hi, f, 'is', (w, h), 'and its picture', im.size)
            if im.getextrema()[3][1]:
                out[f] = self.key(im.rotate(180) if f == 'up' else im)
        assert not faces, faces
        return {'lo': lo, 'hi': hi, 'faces': out, 'spin': spin, 'glow': glow}

    def leaf(self, x0, y0, z0, x1, y1, z1, im, back=None, spin=None, glow=None):
        """Something without a thickness of its own, seen from both sides: `im` is its front, or what one sees of it from above."""
        flat_ = [f for f, a, b in (('north', z0, z1), ('west', x0, x1), ('up', y0, y1)) if a == b][0]
        back = back or (mirrored(im) if flat_ != 'up' else im.transpose(Image.Transpose.FLIP_TOP_BOTTOM))
        return self.box(x0, y0, z0, x1, y1, z1, None, spin, glow, **{flat_: im, {'north': 'south', 'west': 'east', 'up': 'down'}[flat_]: back})

    def lathe(self, r, y0, y1, side, top=None, under=None, at=(8, 8), rows=None):
        """A round thing as near as boxes come to it, `r` pixels from its middle to its rim. `side` is one side of it seen whole, or a side for each way it
        looks; `top` it from above."""
        cx, cz = at; out = []; rows = rows or ROUND[r]; widest = max(hw for _, _, hw in rows)
        pick = lambda f: (lambda s: s(2 * r, math.ceil(y1 - y0)) if callable(s) else s)(side[f] if isinstance(side, dict) else side)
        whole = {f: pick(f) for f in ('north', 'south', 'east', 'west')}; first = next(i for i, row in enumerate(rows) if row[2] == widest); last = max(i for i, row in enumerate(rows) if row[2] == widest)
        lid = top(2 * r, 2 * r) if callable(top) else top; h = whole['north'].height
        for i, (z0, z1, hw) in enumerate(rows):
            faces = {'west': whole['west'].crop((r + z0, 0, r + z1, h)), 'east': whole['east'].crop((r - z1, 0, r - z0, h))}
            if i <= first:
                faces['north'] = whole['north'].crop((r - hw, 0, r + hw, h))
            if i >= last:
                faces['south'] = whole['south'].crop((r - hw, 0, r + hw, h))
            if lid:
                faces['up'] = lid.crop((r - hw, r - z1, r + hw, r - z0))
            out.append(self.box(cx - hw, y0, cz + z0, cx + hw, y1, cz + z1, None, down=under, **faces))
        return out

    def vessel(self, r, y0, y1, side, rim, inside, under, at=(8, 8), wall=1):
        """The same, open at the top: four walls with their corners cut."""
        cx, cz = at; a, b, w = cx - r, cz - r, wall; n, h = 2 * r, math.ceil(y1 - y0); c = wall
        out = side(n, h) if callable(side) else side; into = inside(n - 2 * c, h) if callable(inside) else inside; lid = rim(n, n) if callable(rim) else rim
        cut = lambda im, x, y, dx, dy: im.crop((x, y, x + dx, y + dy))
        return [
            self.box(a + c, y0, b, a + n - c, y1, b + w, north=cut(out, c, 0, n - 2 * c, h), south=into, west=cut(out, 0, 0, w, h), east=cut(out, n - w, 0, w, h), up=cut(lid, c, n - w, n - 2 * c, w), down=under),
            self.box(a + c, y0, b + n - w, a + n - c, y1, b + n, south=cut(out, c, 0, n - 2 * c, h), north=into, west=cut(out, n - w, 0, w, h), east=cut(out, 0, 0, w, h), up=cut(lid, c, 0, n - 2 * c, w), down=under),
            self.box(a, y0, b + c, a + w, y1, b + n - c, west=cut(out, c, 0, n - 2 * c, h), east=into, north=cut(out, n - w, 0, w, h), south=cut(out, 0, 0, w, h), up=cut(lid, n - w, c, w, n - 2 * c), down=under),
            self.box(a + n - w, y0, b + c, a + n, y1, b + n - c, east=cut(out, c, 0, n - 2 * c, h), west=into, north=cut(out, 0, 0, w, h), south=cut(out, n - w, 0, w, h), up=cut(lid, 0, c, w, n - 2 * c), down=under)]

    def piece(self, kind, look=''):
        """The function below returns the boxes of one kind, as it stands facing north."""
        def wrap(fn):
            boxes = list(level([fn()])); F.pieces[kind + (f'_{look}' if look else '')] = lambda: (self.name, [self.made(e) for e in boxes])
            return fn
        return wrap

    def made(self, e):
        one = part(self.sheet, e['lo'], e['hi'], spin=e['spin'], **e['faces'])
        assert one['faces'], (self.name, e['lo'], e['hi'])
        if e['glow'] is not None:
            one['shade'] = False
            for f in one['faces'].values():
                f['neoforge_data'] = {'block_light': e['glow'], 'sky_light': 0}
        return one

    def fit(self):
        """As small a sheet as its pictures allow."""
        for size in (16, 32, 48, 64):
            self.sheet.size, self.sheet.at = size, None
            try:
                return self.sheet.lay()
            except AssertionError:
                if size == 64:
                    raise


# Each row of a round thing from its near edge to its far one: from where, to where, and how far out to either side.
ROUND = {2: ((-2, -1, 1), (-1, 1, 2), (1, 2, 1)), 3: ((-3, -2, 2), (-2, 2, 3), (2, 3, 2)), 4: ((-4, -3, 2), (-3, -2, 3), (-2, 2, 4), (2, 3, 3), (3, 4, 2)),
         5: ((-5, -4, 3), (-4, -3, 4), (-3, 3, 5), (3, 4, 4), (4, 5, 3)), 6: ((-6, -5, 3), (-5, -3, 5), (-3, 3, 6), (3, 5, 5), (5, 6, 3))}


def turn(axis, angle, x, y, z):
    return {'origin': [x, y, z], 'axis': axis, 'angle': angle}


# ------------------------------------------------------------------------------------------------ painters
def mirrored(im):
    return im.transpose(Image.Transpose.FLIP_LEFT_RIGHT)


def clear(w, h):
    return Image.new('RGBA', (w, h), (0, 0, 0, 0))


def dots(im, c, *spots):
    for x, y in spots:
        put(im, x % im.width, y % im.height, c)
    return im


def bit(im):
    """As much of a picture as a side takes, from its upper left corner, for a small thing that looks the same all round."""
    return lambda w, h: im.crop((0, 0, w, h))


def even(base, spread=1):
    """One color, hardly a shade from pixel to pixel."""
    return lambda w, h: flat(w, h, base, f'{base} {w} {h}', spread)


def edged(base, light=16, dark=-18, spread=1):
    """A side in the light from above: its upper edge pale, its lower one in shadow."""
    def paint(w, h):
        im = flat(w, h, base, f'{base} {w} {h}', spread)
        for x in range(w):
            if h > 1:
                put(im, x, 0, tone(base, light))
            if h > 2:
                put(im, x, h - 1, tone(base, dark))
        return im
    return paint


def speckled(base, steps, one_in, spread=1):
    """One color with a grain in it: one pixel in so many is lighter or darker by one of `steps`."""
    def paint(w, h):
        rnd = random.Random(f'speck {base} {w} {h}'); im = flat(w, h, base, f'{base} {w} {h}', spread)
        for _ in range(max(1, w * h // one_in)):
            put(im, rnd.randrange(w), rnd.randrange(h), tone(base, rnd.choice(steps)))
        return im
    return paint


def upright(base, light=18, dark=-20, spread=1):
    """A bar standing up: light down its left side, dark down its right."""
    def paint(w, h):
        im = flat(w, h, base, f'{base} {w} {h}', spread)
        for y in range(h):
            if w > 1:
                put(im, 0, y, tone(base, light)); put(im, w - 1, y, tone(base, dark))
        return im
    return paint


def rimmed(base, light=16, dark=-18, spread=1):
    """A plate from above or before: light along its far and left edge, dark along the near and right one."""
    def paint(w, h):
        im = flat(w, h, base, f'{base} {w} {h}', spread)
        for x in range(w):
            for y in range(h):
                if y == h - 1 or x == w - 1:
                    put(im, x, y, tone(base, dark))
                elif y == 0 or x == 0:
                    put(im, x, y, tone(base, light))
        return im
    return paint


def timber(base, seed, along='x', light=0, dark=0, lively=1, worn=None, share=0):
    """A sawn piece of wood: streaks a shade apart that run its length; `light` and `dark` lift and lower its two long edges, and with `worn` some of its
    paint is off, in short runs along the grain, most of them at an edge."""
    def paint(w, h):
        rnd = random.Random(f'{seed} {w} {h}'); im = Image.new('RGBA', (w, h)); far, wide = (w, h) if along == 'x' else (h, w)
        at = (lambda u, v: (u, v)) if along == 'x' else (lambda u, v: (v, u))
        for v in range(wide):
            lift = rnd.choice((-5, -2, 0, 0, 3, 5)) * lively; u = 0
            if wide > 1:
                lift += light if v == 0 else dark if v == wide - 1 else 0
            while u < far:
                run, step = rnd.randint(3, 7), rnd.choice((-4, 0, 0, 4)) * lively
                for k in range(u, min(far, u + run)):
                    put(im, *at(k, v), tone(base, round(lift + step)))
                u += run
        if worn:
            for _ in range(round(far * wide * share / 3)):
                u, v = rnd.randrange(far), rnd.choice((0, wide - 1, rnd.randrange(wide)))
                for k in range(rnd.randint(2, 4)):
                    put(im, *at(min(far - 1, u + k), v), tone(worn, rnd.choice((-8, 0, 6))))
        return im
    return paint


# ------------------------------------------------------------------------------------------------ the street lamp
LAMP = Things('lamp')
IRON, IRON_L, IRON_D, IRON_K = '#3a5544', '#5c7c65', '#2a3f33', '#1b2a22'
iron, iron_top, iron_low = edged(IRON, 30, -20), rimmed(IRON, 26, -14), even(IRON_K)


def fluted(w, h):
    """The foot's pillar: ribs all round it between two moldings."""
    im = Image.new('RGBA', (w, h)); cols = [IRON, IRON_L, IRON_D, IRON_L, IRON_D, IRON_L, IRON_D, IRON_K]
    for x in range(w):
        for y in range(h):
            put(im, x, y, cols[(x + (8 - w) // 2) % 8])
        put(im, x, 0, tone(IRON_L, 8)); put(im, x, h - 1, IRON_D)
    return im


def lamp_door(w, h):
    """The front of the pillar has the plate one opens to get at the works."""
    im = fluted(w, h); door = art("""LLLL
                                     Lmmd
                                     Lmmd
                                     Lkmd
                                     Lmmd
                                     Lmmd
                                     dddd""", {'L': tone(IRON_L, 10), 'm': IRON, 'd': IRON_D, 'k': '#0f1713'})
    im.paste(door, (2, 0)); return im


def shaft(w, h):
    im = Image.new('RGBA', (w, h))
    for y in range(h):
        for x in range(w):
            put(im, x, y, (IRON_L, IRON, IRON_D)[min(2, x)])
    return im


def lamp_shaft(y0, y1):
    return LAMP.box(6.5, y0, 6.5, 9.5, y1, 9.5, shaft, up=None)


def knop(y):
    """A ring cast on the shaft."""
    return [LAMP.box(6, y, 6, 10, y + 3, 10, edged(IRON, 26, -24), down=iron_low), LAMP.box(5, y + 1, 5, 11, y + 2, 11, even(IRON_L), up=iron_top, down=iron_low)]


def ladder_bar(y):
    e = [LAMP.box(2, y, 7.5, 14, y + 1, 8.5, even(IRON), up=even(IRON_L), down=iron_low)]
    return e + [LAMP.box(x, y - .5, 7, x + 1, y + 1.5, 9, edged(IRON, 26, -20), down=iron_low) for x in (1, 14)]


GLASS, FLAME, FLAME_M, FLAME_D = '#ece6cf', '#fff6da', '#ffdc8c', '#f3ad4c'


def lantern(y):
    """Twelve pixels high: a tray, four panes that lean outward in an iron frame, the mantle alight between them, and a roof like a small hat."""
    b = LAMP.box; frame = clear(11, 7); panes = []
    for r, x in enumerate((0, 0, 1, 1, 2, 2, 2)):
        dots(frame, IRON, (x, r), (10 - x, r))
    dots(frame, GLASS, (3, 2), (4, 1), (7, 4))
    for f, at, axis, angle in (('north', 5, 'x', -22.5), ('south', 11, 'x', 22.5), ('west', 5, 'z', 22.5), ('east', 11, 'z', -22.5)):
        lo, hi = ((2.5, y + .5, at), (13.5, y + 7.5, at)) if axis == 'x' else ((at, y + .5, 2.5), (at, y + 7.5, 13.5))
        out, back = f, {'north': 'south', 'south': 'north', 'west': 'east', 'east': 'west'}[f]
        panes.append(b(*lo, *hi, None, turn(axis, angle, 8 if axis == 'x' else at, y + .5, at if axis == 'x' else 8), **{out: frame, back: mirrored(frame)}))
    mantle = art("""mFFm
                    FFFF
                    FFFF
                    mFFm
                    dmmd""", {'F': FLAME, 'm': FLAME_M, 'd': FLAME_D})
    shine = flat(8, 8, '#ffd991', 5, 0)
    for k in range(8):
        dots(shine, '#e8a852', (k, 0), (k, 7), (0, k), (7, k))
    return [b(4, y, 4, 12, y + 1, 12, iron, up=iron_top, down=iron_low), panes, b(7, y + 1, 7, 9, y + 2, 9, even('#a98444'), up=None),
            b(6, y + 2, 6, 10, y + 7, 10, mantle, glow=15, up=None), b(4, y + 6.9, 4, 12, y + 7, 12, None, glow=15, down=shine),
            b(2, y + 7, 2, 14, y + 8, 14, iron, up=iron_top, down=iron_low), b(3, y + 8, 3, 13, y + 9, 13, iron, up=iron_top), b(5, y + 9, 5, 11, y + 10, 11, iron, up=iron_top),
            b(6, y + 10, 6, 10, y + 11, 10, even(IRON_D), up=iron_top), b(7, y + 11, 7, 9, y + 12, 9, iron, up=even(IRON_L))]


@LAMP.piece('lamp_foot')
def lamp_foot():
    b = LAMP.box
    return [b(3, 0, 3, 13, 2, 13, iron, up=iron_top), b(4, 2, 4, 12, 3, 12, iron, up=iron_top), LAMP.lathe(4, 3, 10, {'north': lamp_door, 'south': fluted, 'east': fluted, 'west': fluted}),
            LAMP.lathe(4, 10, 11, even(IRON_L), iron_top, iron_low, rows=((-4, -3, 3), (-3, 3, 4), (3, 4, 3))), b(5, 11, 5, 11, 12, 11, iron, up=iron_top), b(6, 12, 6, 10, 13, 10, iron, up=iron_top), lamp_shaft(13, 16)]


@LAMP.piece('lamp_post')
def lamp_post():
    return [lamp_shaft(0, 6), knop(6), lamp_shaft(9, 16)]


@LAMP.piece('lamp_head')
def lamp_head():
    return [lamp_shaft(0, 4), ladder_bar(1), lantern(4)]


@LAMP.piece('lamp_passing')
def lamp_passing():
    return [lamp_shaft(-16, -4), knop(-4), lamp_shaft(-1, 8), knop(8), lamp_shaft(11, 20), ladder_bar(17), lantern(20)]


# ------------------------------------------------------------------------------------------------ the pear tree's stump and what its root has done
PAVEMENT = Things('pavement')
BARK, BARK_L, BARK_D, BARK_K = '#6b5b4a', '#86745d', '#514436', '#382e24'
WOOD_L, WOOD_D, HEART, HEART_D = '#dbbd92', '#ab8659', '#b5805d', '#97654a'
STONE, STONE_L, STONE_D, EARTH = '#8d8b84', '#a6a49b', '#706e68', '#43372b'


def bark(w, h):
    """Broken into upright plates, as a pear tree's is."""
    rnd = random.Random(f'bark {w} {h}'); im = flat(w, h, BARK, f'bark {w} {h}', 2); x = rnd.randrange(2)
    while x < w:
        y = -rnd.randrange(3)
        while y < h:
            long = rnd.randint(3, 5)
            for k in range(y, y + long):
                put(im, x, k, BARK_K if k < y + long - 1 else BARK_D)
            for k in range(y, y + long - 1):
                put(im, x + 1, k, BARK_L)
            y += long + rnd.randint(0, 1)
        x += rnd.choice((2, 3, 3))
    for x in range(w):
        put(im, x, 0, tone(BARK_L, rnd.choice((0, 8))))
    return im


def rings(w, h):
    """The cut: bark, pale sapwood, the red heart off its middle, and the split that has opened in it since."""
    im = clear(w, h); cx, cy = w / 2 - .5 - .8, h / 2 - .5 + .6; out = {(x, y) for i, (z0, z1, hw) in enumerate(ROUND[6]) for y in range(6 - z1, 6 - z0) for x in range(6 - hw, 6 + hw)}
    for x, y in out:
        d = math.hypot((x - cx) * .92, y - cy); k = int(d + .35)
        rim = any((x + i, y + j) not in out for i, j in ((1, 0), (-1, 0), (0, 1), (0, -1)))
        put(im, x, y, BARK_D if rim else (HEART_D if k == 0 else HEART if k % 2 else HEART_D) if k < 3 else WOOD_D if k % 2 else WOOD_L)
    return dots(im, '#5c4030', (5, 6), (6, 5), (7, 5), (8, 4))


@PAVEMENT.piece('stump')
def stump():
    b = PAVEMENT.box; side = edged(BARK, 22, -22); low = edged(BARK_D, 22, -12); along, deep = timber(BARK_L, 'root', 'x', 6, -14), timber(BARK_L, 'root', 'z', 6, -14)
    e = [PAVEMENT.lathe(6, 0, 7, bark, rings)]
    # The splinters where the last of it broke instead of being sawn.
    e += [b(4, 7, 11, 7, 8, 12, even(WOOD_D), up=even(WOOD_L)), b(7, 7, 11, 9, 9, 12, even(WOOD_D), up=even(WOOD_L)), b(9, 7, 11, 10, 7.5, 12, even(WOOD_D), up=even(WOOD_L))]
    # The roots, each lower and thinner the farther it runs: to the left and right hand, to the front, to the back and one between.
    e += [b(14, 0, 6, 16, 4, 10, side, up=along), b(16, 0, 6.5, 19, 2.5, 9.5, low, up=along), b(19, 0, 7, 23, 1.5, 9, low, up=along)]
    # The one on the right hand goes no farther than the cell, as thick there as the root under paving_lifted, which goes on from it.
    e += [b(1, 0, 6, 3, 3.5, 10, side, up=deep), b(0, 0, 7, 1, 2, 9, side, up=along)]
    bend = turn('y', 22.5, 7, 0, 3)
    e += [b(5, 0, 0, 9, 4, 3, side, bend, up=deep), b(5.5, 0, -3, 8.5, 2, 0, low, bend, up=deep), b(6.5, 0, -6, 7.5, 1, -3, low, bend, up=deep)]
    slant = turn('y', -45, 8, 0, 8)
    e += [b(-1, 0, 6.5, 2, 3.5, 9.5, side, slant, up=along), b(-4, 0, 7, -1, 1.75, 9, low, slant, up=along)]
    return e + [b(7, 0, 14, 11, 3, 16, side, up=deep), b(7.5, 0, 16, 9.5, 1.5, 19, low, up=deep)]


def flag(w, h):
    """A slab of the pavement as it was before it broke: worn, its near and right edge in shadow."""
    im = rimmed(STONE, 18, -16, 2)(w, h); rnd = random.Random(f'flag {w} {h}')
    for _ in range(w * h // 18):
        put(im, rnd.randrange(1, w - 1), rnd.randrange(1, h - 1), tone(STONE, rnd.choice((-10, 9))))
    return im


@PAVEMENT.piece('paving_lifted')
def paving_lifted():
    """It has broken across. The half on the right lies where it lay; the root has come in from the left under the other, and stands it up along the crack."""
    b, leaf = PAVEMENT.box, PAVEMENT.leaf; up = turn('z', 22.5, 6, 0, 8); edge = edged(STONE_D, 24, -14); under = even('#3a322a', 2); whole = flag(14, 12); e = []
    # The crack is not straight. For each strip of the slab, from the near edge to the far one: where the half that stands up begins.
    cuts = ((2, 5, 6), (5, 8, 5), (8, 11, 6), (11, 14, 7))
    for z0, z1, x in cuts:
        lit = whole.crop((0, 14 - z1, 15 - x, 14 - z0)); flat_ = whole.crop((15 - x + 1, 14 - z1, 14, 14 - z0))
        for j in range(z1 - z0):
            put(lit, 0, j, STONE_L); put(lit, lit.width - 1, j, STONE_D); put(flat_, 0, j, tone(STONE_D, -8))
        e.append(b(x, 0, z0, 15, 1, z1, edge, up, up=lit, down=under, west=even('#4d4a45')))
        e.append(b(1, 0, z0, x - 1, 1, z1, edge, up=flat_, east=even('#4d4a45')))
    side = edged(BARK, 26, -24); soil = lambda w, h: speckled(EARTH, (-10, 9), 5)(w, h)
    e += [b(11, 0, 7, 16, 2, 9, side, up=timber(BARK_L, 'root', 'x', 8, -14)), b(9, 0, 6, 13, 1, 11, soil), b(12, 0, 9, 14, 1.5, 12, soil), b(12, 0, 4, 14, .75, 6, soil)]
    ground = clear(16, 16); rnd = random.Random(7)
    for x in range(16):
        for y in range(16):
            near = max(abs(x - 2.5) / 3.5, abs(y - 7.5) / 7) if x < 7 else 0 if 8 < x < 12 and 2 < y < 14 else 1
            if near < 1 and rnd.random() < 1.25 - near:
                put(ground, x, y, tone(EARTH, rnd.choice((-8, 0, 0, 7))))
    e.append(b(0, 0, 0, 16, .1, 16, None, up=ground))
    tuft = art("""....l
                  l..g.
                  .l.gl
                  .glg.""", {'l': '#8fae5c', 'g': '#66883f'}); dandelion = art(""".yYy.
                                                                                 ..s..
                                                                                 l.s.g
                                                                                 glslg""", {'l': '#7f9f50', 'g': '#587a3a', 's': '#8aa55c', 'y': '#d9b036', 'Y': '#f0d25a'})
    for x, y, z, im in ((5.5, .9, 4, tuft), (12.5, 0, .2, dandelion), (4.5, .9, 12.5, dandelion)):
        e += [leaf(x - 2.5, y, z, x + 2.5, y + 4, z, im, spin=turn('y', a, x, y, z)) for a in (45, -45)]
    return e


# ------------------------------------------------------------------------------------------------ the chimney
ROOF = Things('roof')
BRICKS, MORTAR = ('#82493a', '#8f5442', '#743f33', '#7c4437'), '#5e4a41'
CLAY, CLAY_L, CLAY_D, CLAY_K = '#b9663f', '#cf7f56', '#96502f', '#783e25'


def brickwork(first, y0, soot=0):
    """Courses of four pixels, bricks of eight; `first` is where this side begins on the way round the stack, so that the bond goes on round its corners."""
    def paint(w, h):
        im = Image.new('RGBA', (w, h))
        for j in range(h):
            y = y0 + h - 1 - j; course = y // 4
            for i in range(w):
                u = first + i + (4 if course % 2 else 0)
                if y % 4 == 3 or u % 8 == 7:
                    c = MORTAR
                else:
                    c = tone(BRICKS[(u // 8 * 3 + course * 5) % 4], 9 if y % 4 == 2 else -6 if y % 4 == 0 else 0)
                put(im, i, j, mix(c, '#2b2523', min(.6, soot * max(0, y - 6) / 10)))
        return im
    return paint


def pot(x, y0, y1, rim):
    r = ROOF; side = lambda w, h: dots(upright(CLAY, 22, -30)(w, h), CLAY_K, *((i, 0) for i in range(w)))
    lip = lambda w, h: edged(CLAY_L, 14, -26)(w, h)
    top = lambda w, h: (lambda im: [put(im, i, j, '#17120f') for i in range(1, w - 1) for j in range(1, h - 1)] and im)(rimmed(CLAY_L, 10, -20)(w, h))
    return [r.box(x - 2, y0, 6, x + 2, y1 - rim, 10, side), r.box(x - 3, y1 - rim, 5, x + 3, y1, 11, lip, up=top, down=even(CLAY_K))]


@ROOF.piece('chimney')
def chimney():
    b = ROOF.box
    e = [b(1, 0, 3, 15, 1, 13, edged('#7b828a', 18, -16), up=rimmed('#7b828a', 14, -14)),
         b(2, 1, 4, 14, 12, 12, None, north=brickwork(0, 1, .3), west=brickwork(12, 1, .3), south=brickwork(20, 1, .3), east=brickwork(32, 1, .3)),
         b(1, 12, 3, 15, 16, 13, None, north=brickwork(3, 12, .5), west=brickwork(17, 12, .5), south=brickwork(27, 12, .5), east=brickwork(41, 12, .5), up=even('#4a4340', 2), down=even('#40302a')),
         b(2, 16, 4, 14, 17, 12, edged('#827d75', 12, -18), up=rimmed('#77726a', 8, -12, 2))]
    return e + pot(5, 17, 25, 2) + pot(11, 17, 23, 1)


# ------------------------------------------------------------------------------------------------ the empties
STEP = Things('step')
WIRE, WIRE_L = '#8e979b', '#b9c1c4'


@STEP.piece('milk_bottles')
def milk_bottles():
    """Rinsed and put out for the morning. One sees through them: the glass is its two edges, a glint, and the last of the milk in the bottom."""
    b, leaf = STEP.box, STEP.leaf; ink = {'w': WIRE, 'l': WIRE_L}
    long = art("""llllllllllll
                  w....ww....w
                  w....ww....w
                  wwwwwwwwwwww""", ink); short = art("""llllll
                                                      w....w
                                                      w....w
                                                      wwwwww""", ink)
    e = [leaf(2, 0, z, 14, 4, z, long) for z in (9, 15)] + [leaf(x, 0, 9, x, 4, 15, short) for x in (2, 14)]
    # The ring one carries it by stands up between the two.
    e += [b(7.5, 0, 11.5, 8.5, 7, 12.5, even(WIRE), up=None), b(6.5, 7, 11.5, 9.5, 8, 12.5, even(WIRE), up=even(WIRE_L), down=even('#6b7478')), b(6.5, 9, 11.5, 9.5, 10, 12.5, even(WIRE_L), up=even('#ced5d7'), down=even('#6b7478'))]
    e += [b(x, 8, 11.5, x + 1, 9, 12.5, even(WIRE), up=None) for x in (6.5, 8.5)] + [b(2, 0, 9, 14, .25, 15, None, up=even('#59605f', 2))]
    glass = {'e': '#c3d7d8', 'g': '#f4fbf9', 'm': '#f1f0e4', 'n': '#d8d8ca', 'd': '#86a0a4'}
    side = art("""eggd
                  eg.d
                  eg.d
                  e..d
                  mmmn""", glass); shoulder = art('ggd', glass); neck = art("""gg
                                                                              ed
                                                                              ed""", glass)
    for x in (3, 9):
        e += [b(x, .25, 10, x + 4, 5.25, 14, side, up=even('#a9c2c4', 0)), b(x + .5, 5.25, 10.5, x + 3.5, 6.25, 13.5, shoulder, up=even('#c3d7d8', 0)), b(x + 1, 6.25, 11, x + 3, 9.25, 13, neck, up=art('gg\ngd', glass))]
    # A note for whoever brings the milk, rolled up in the neck of one of them.
    return e + [b(10.5, 8, 11.5, 11.5, 11.25, 12.5, bit(art('p\np\nq\np', {'p': '#f2ecd8', 'q': '#c9bfa2'})), up=even('#b9ae8f'))]


# ------------------------------------------------------------------------------------------------ the washing line
YARD = Things('yard')
PAINT, BARE = '#66836a', '#8f826c'
LINE = ('#d8cdb0', '#bfb192', '#96896c', '#bfb192')
HOOK, HOOK_L, HOOK_D, RUST = '#4a5054', '#737b80', '#33383b', '#7d4c33'


def cord(w, h):
    """Four pixels to a turn of its strands, as on the line the shirts hang from."""
    im = Image.new('RGBA', (w, h))
    for x in range(w):
        put(im, x, 0, LINE[x % 4])
    return im


def line(x0, x1):
    round_ = lambda w, h: cord(16, 1).crop((x0, 0, x1, 1))
    return YARD.box(x0, 15, 7.75, x1, 15.5, 8.25, None, north=lambda w, h: mirrored(round_(w, h)), south=round_, up=lambda w, h: round_(w, h).rotate(180), down=round_)


@YARD.piece('line_rope')
def line_rope():
    return line(0, 16)


green = timber(PAINT, 'post', 'z', 12, -22, 1, BARE, .16)
end = rimmed('#a0937c', 8, -14, 2)


@YARD.piece('line_post_low')
def line_post_low():
    foot = lambda w, h: (lambda im: [put(im, x, y, mix(im.getpixel((x, y)), '#5a5446', .55)) for x in range(w) for y in range(h - 3, h)] and im)(green(w, h))
    return [YARD.box(6, 0, 6, 10, 16, 10, foot, up=None)]


@YARD.piece('line_post_top')
def line_post_top():
    """The arms go the way the line goes, and each has an eye at its end: whichever side the line comes from, it is held."""
    b = YARD.box; arm = timber(PAINT, 'arm', 'x', 14, -22, 1, BARE, .14)
    e = [b(6, 0, 6, 10, 14, 10, green, up=even(tone(PAINT, -20))), b(2, 14, 6.5, 14, 17, 9.5, arm, up=timber('#93a88f', 'arm', 'x', 6, -10, 1, BARE, .2), down=even(tone(PAINT, -34)), east=end, west=end)]
    brace = timber(PAINT, 'brace', 'x', 10, -22, 1)
    for s, x in ((45, 10), (-45, 6)):
        lo, hi = (x - .5, x + 4.5) if x == 10 else (x - 4.5, x + .5)
        e.append(b(lo, 10, 7, hi, 12, 9, brace, turn('z', s, x, 11, 8), down=even(tone(PAINT, -34))))
    for x in (14, 1):
        e.append(b(x, 15, 7.75, x + 1, 15.5, 8.25, even(HOOK), up=even(HOOK_L), down=even(HOOK_D)))
    eye = art("""lm
                 md""", {'l': HOOK_L, 'm': HOOK, 'd': HOOK_D})
    for x in (15, 0):
        e.append(b(x, 14.5, 7.5, x + 1, 16, 8.5, lambda w, h: eye.crop((0, 0, w, h)), down=even(HOOK_D)))
    return e


# ------------------------------------------------------------------------------------------------ the fence
FENCE = Things('fence')
GRAY, BOARDS = '#887d6d', (3, -8, 7, -2)


def board(i, top):
    """One board, the same tone wherever it is: its left edge in the light, a dark joint on its right, the heads of two nails in it."""
    base = tone(GRAY, BOARDS[i % 4])

    def paint(w, h):
        im = timber(base, f'board {i % 4}', 'z', 12 if w > 1 else 0, 0, .8)(w, 16).crop((0, 16 - h, w, 16)) if h < 16 else timber(base, f'board {i % 4}', 'z', 12 if w > 1 else 0, 0, .8)(w, h)
        for y in range(h):
            if w > 2:
                put(im, w - 1, y, tone(base, -32))
        for x in range(w):
            put(im, x, 0, tone(base, 20))
            # Damp has gone up into the foot of it, in one board farther than in the next.
            for y, much in ((h - 1, .5), (h - 2, .3 if (x + i) % 3 else .12)):
                put(im, x, y, mix(im.getpixel((x, y)), '#4b5138', much))
        if w == 4:
            for y in (h - 4, h - 12):
                put(im, 1, y, tone(base, -15))
        return im
    return paint


rail = timber(tone(GRAY, -14), 'rail', 'x', 12, -18)
rail_deep = timber(tone(GRAY, -14), 'rail', 'z', 12, -18)
stake = timber(tone(GRAY, -20), 'stake', 'z', 12, -18)


def behind(i):
    """The same boards from the back, where the sun does not come: darker, and damp at the foot as well."""
    def paint(w, h):
        im = timber(tone(GRAY, BOARDS[i % 4] - 16), f'back {i % 4}', 'z', -26, 6)(w, h)
        for x in range(w):
            put(im, x, h - 1, mix(im.getpixel((x, h - 1)), '#4b5138', .4))
        return im
    return paint


edge_on, cap, shut, butt = timber(tone(GRAY, -14), 'side', 'z'), even(tone(GRAY, 26), 3), even(tone(GRAY, -50)), even(tone(GRAY, 8), 3)


def fence(tops):
    b = FENCE.box
    boards = [b(12 - 4 * i, 0, 6, 16 - 4 * i, top, 7, None, north=board(i, top), south=behind(i), up=cap, east=edge_on, west=edge_on) for i, top in enumerate(tops)]
    return boards + [b(0, y, 7, 16, y + 2, 9, None, south=rail, up=rail, down=shut, east=butt, west=butt) for y in (3, 11)] + [b(6, 0, 9, 10, 14, 10, stake, up=even(tone(GRAY, 10), 2))]


@FENCE.piece('fence')
def fence_plain():
    return fence((16, 15, 16, 16))


@FENCE.piece('fence', 'b')
def fence_b():
    return fence((15, 16, 16, 15))


@FENCE.piece('fence', 'c')
def fence_c():
    return fence((16, 16, 14, 16))


@FENCE.piece('fence_corner')
def fence_corner():
    b = FENCE.box; e = [b(8, 0, 6, 10, 16, 8, stake, up=cap)]
    for i, top in ((2, 16), (3, 15)):
        e.append(b(12 - 4 * i, 0, 6, 16 - 4 * i, top, 7, None, north=board(i, top), south=behind(i), up=cap, east=edge_on, west=edge_on))
    for i, top in ((0, 15), (1, 16)):
        e.append(b(9, 0, 12 - 4 * i, 10, top, 16 - 4 * i, None, east=board(i, top), west=behind(i), up=cap, north=edge_on, south=edge_on))
    for y in (3, 11):
        e += [b(0, y, 7, 8, y + 2, 9, None, south=rail, up=rail, down=shut, west=butt), b(7, y, 9, 9, y + 2, 16, None, west=rail, up=rail_deep, down=shut, south=butt), b(8, y, 8, 9, y + 2, 9, None, up=even(tone(GRAY, -8)), down=shut)]
    return e


# ------------------------------------------------------------------------------------------------ the dustbin
TIN = Things('tin')
ZINC, ZINC_L, ZINC_D, ZINC_S = '#8f9ba0', '#b7c1c4', '#6f7a80', '#59636a'


def ribs(w, h):
    im = Image.new('RGBA', (w, h)); cols = [ZINC_D, ZINC, ZINC_L, ZINC_D, ZINC_L, ZINC_D, ZINC_L, ZINC_D, ZINC, ZINC_S]
    for x in range(w):
        for y in range(h):
            put(im, x, y, cols[x % 10])
        put(im, x, 0, ZINC_L); put(im, x, 1, ZINC); put(im, x, h - 2, ZINC); put(im, x, h - 1, ZINC_S)
    return im


def disc_top(r, base, light=16, dark=-18, middle=0, rows=None):
    """The lid of a round thing from above: its far left edge catches the light, its near right one is in shadow."""
    def paint(w, h):
        im = clear(w, h); out = {(x, y) for z0, z1, hw in rows or ROUND[r] for y in range(r - z1, r - z0) for x in range(r - hw, r + hw)}
        for x, y in out:
            rim = any((x + i, y + j) not in out for i, j in ((1, 0), (-1, 0), (0, 1), (0, -1)))
            put(im, x, y, tone(base, (light if x + y < w - 1 else dark) if rim else middle))
        return im
    return paint


@TIN.piece('dustbin')
def dustbin():
    b = TIN.box; loop = edged(ZINC_D, 24, -16)
    e = [TIN.lathe(5, 0, 12, ribs), TIN.lathe(6, 12, 13, edged(ZINC, 20, -20), disc_top(6, ZINC, 26, -20, 6), even(ZINC_S)), TIN.lathe(4, 13, 14, edged(ZINC, 20, -10), disc_top(4, ZINC, 34, -6, 14))]
    e += [b(6, 14, 7.5, 7, 15, 8.5, loop, up=None), b(9, 14, 7.5, 10, 15, 8.5, loop, up=None), b(6, 15, 7.5, 10, 16, 8.5, even(ZINC), up=even(ZINC_L), down=even(ZINC_S))]
    for x, far in ((13, 14), (2, 1)):
        e += [b(x, 8, z, x + 1, 9, z + 1, even(ZINC_D), up=even(ZINC), down=even(ZINC_S)) for z in (6, 9)]
        e.append(b(far, 7, 6, far + 1, 9, 10, edged(ZINC_D, 26, -14), down=even(ZINC_S)))
    return e


# ------------------------------------------------------------------------------------------------ the coal bunker
BUNKER = Things('bunker')
CONCRETE, CONCRETE_L, CONCRETE_D, CONCRETE_S = '#918d84', '#aaa69c', '#78746c', '#5b5851'
COAL, COAL_L, COAL_H, COAL_D = '#222327', '#363940', '#5a606a', '#141518'


def cast(w, h, damp=True):
    """Concrete as it came out of its boards: the odd pit, green where it is damp at the foot."""
    im = edged(CONCRETE, 16, -10, 2)(w, h); rnd = random.Random(f'cast {w} {h}')
    for _ in range(w * h // 26):
        put(im, rnd.randrange(w), rnd.randrange(1, h), tone(CONCRETE, rnd.choice((-18, -12, 9))))
    for x in range(w):
        if damp:
            put(im, x, h - 1, mix(CONCRETE_D, '#566046', .45 if (x * 7) % 5 else .2))
    return im


def coals(w, h):
    rnd = random.Random(f'coal {w} {h}'); im = flat(w, h, COAL, f'coal {w} {h}', 3)
    if w * h < 3:
        return dots(im, COAL_L, (0, 0))
    for _ in range(max(2, w * h // 5)):
        x, y = rnd.randrange(w), rnd.randrange(h); put(im, x, y, rnd.choice((COAL_L, COAL_L, COAL_H, COAL_D, COAL_D)))
    return im


@BUNKER.piece('coal_bunker')
def coal_bunker():
    b = BUNKER.box; front = cast(14, 8)
    for y in range(3, 8):
        dots(front, CONCRETE_S, (4, y), (9, y))
    e = [b(1, 0, 5, 15, 8, 16, None, east=cast, west=cast, south=cast, north=even('#100f10')), b(11, 0, 3, 15, 8, 5, None, north=front.crop((0, 0, 4, 8)), east=cast, west=even(CONCRETE_S)),
         b(1, 0, 3, 5, 8, 5, None, north=front.crop((10, 0, 14, 8)), west=cast, east=even(CONCRETE_S)), b(5, 5, 3, 11, 8, 5, None, north=front.crop((4, 0, 10, 3)), down=even(CONCRETE_S))]
    # The sides go up to the lid that slopes over them.
    wedge = clear(13, 6)
    for x in range(13):
        for y in range(6):
            if 5 - y <= x * .4142 + .52:
                put(wedge, x, y, tone(CONCRETE, (x * 5 + y * 3) % 4 - 2))
    e.append(b(1, 8, 3, 15, 14, 16, None, west=wedge, east=mirrored(wedge), south=lambda w, h: cast(w, h, False)))
    lean = turn('x', -22.5, 8, 13.5, 16); lid = rimmed(CONCRETE_L, 14, -18, 2)(16, 15)
    dots(lid, CONCRETE, (4, 4), (11, 7), (12, 3), (2, 10), (9, 12)); dots(lid, '#7d8465', (1, 2), (2, 1), (1, 3), (14, 1))
    e += [b(0, 13.5, 1, 16, 15, 16, None, lean, up=lid, north=edged(CONCRETE, 12, -18), east=edged(CONCRETE_D, 14, 0), west=edged(CONCRETE_D, 14, 0), south=even(CONCRETE_D), down=even(CONCRETE_S)),
          b(6, 15, 3, 7, 16, 4, even(HOOK), lean, up=None), b(9, 15, 3, 10, 16, 4, even(HOOK), lean, up=None), b(6, 16, 3, 10, 16.5, 4, even(HOOK), lean, up=even(HOOK_L), down=even(HOOK_D))]
    # The shutter is up, and what has slid out lies before the hole.
    plate = rimmed('#6d5e4c', 14, -18, 2)(8, 4); dots(plate, HOOK_D, (3, 2), (4, 2))
    e.append(b(4, 5, 2.5, 12, 9, 3, None, north=plate, east=even('#574a3b'), west=even('#574a3b'), up=even('#85745f'), down=even('#3f352a')))
    for x0, z0, x1, y1, z1 in ((5, 4, 11, 4, 5), (5, 3, 11, 3, 4), (6, 2, 10, 2, 3), (4, 1, 7, 1, 3), (9, 1, 12, 1, 3)):
        e.append(b(x0, 0, z0, x1, y1, z1, coals, south=None))
    return e + [b(7, 0, 0, 8.5, 1.5, 1.5, coals, turn('y', 22.5, 8, 0, 1)), b(12, 0, 0, 13, 1, 1, coals, turn('y', -22.5, 12.5, 0, .5))]


# ------------------------------------------------------------------------------------------------ the rainwater pipe
PIPE = Things('pipe')
CAST, CAST_L, CAST_D, CAST_K = '#3b4247', '#626b71', '#292e32', '#17191b'


def piping(w, h):
    im = Image.new('RGBA', (w, h))
    for y in range(h):
        for x in range(w):
            put(im, x, y, (CAST_L, CAST, CAST_D)[min(2, x)])
    return im


def pipe(y0, y1):
    return PIPE.box(6.5, y0, 12.5, 9.5, y1, 15.5, piping, up=None, south=None)


def collar(y):
    """A socket the next length stands in, with an ear on either side nailed to the wall."""
    ear = dots(edged(CAST, 18, -10)(6, 1), CAST_K, (0, 0), (5, 0))
    return [PIPE.box(6, y, 12, 10, y + 2, 16, lambda w, h: dots(edged(CAST, 30, -16)(w, h), CAST_D, (w - 1, h - 1)), south=None, up=rimmed(CAST_L, 6, -14), down=even(CAST_K)),
            PIPE.box(5, y + .5, 15, 11, y + 1.5, 16, even(CAST), north=ear, up=even(CAST_L), down=even(CAST_K), south=None)]


@PIPE.piece('drainpipe')
def drainpipe():
    return [pipe(0, 12), collar(12), pipe(14, 16)]


@PIPE.piece('drainpipe_low')
def drainpipe_low():
    """The shoe throws the water out over a grate let into the ground."""
    b = PIPE.box; bend = turn('x', 45, 8, 5, 14)
    mouth = art("""lmm
                   mkd
                   mdd""", {'l': CAST_L, 'm': CAST, 'd': CAST_D, 'k': CAST_K})
    e = [pipe(7, 12), collar(12), pipe(14, 16), b(6, 5, 12, 10, 7, 16, edged(CAST, 30, -16), south=None, up=rimmed(CAST_L, 6, -14), down=even(CAST_K)), b(6.5, .5, 12.5, 9.5, 5.5, 15.5, piping, bend, up=even(CAST_K), down=mouth)]
    curb = edged('#8a867d', 14, -20, 2); rim = even('#9a968c', 3)
    e += [b(3, 0, 6, 13, 1, 7, curb, up=rim), b(3, 0, 14, 13, 1, 15, curb, up=rim), b(3, 0, 7, 4, 1, 14, curb, up=rim), b(12, 0, 7, 13, 1, 14, curb, up=rim)]
    grate = Image.new('RGBA', (8, 7))
    for x in range(8):
        for y in range(7):
            put(grate, x, y, CAST_L if y in (0, 6) else (CAST if x % 2 else '#0e0f10'))
    return e + [b(4, 0, 7, 12, .5, 14, None, up=grate)]


@PIPE.piece('drainpipe_top')
def drainpipe_top():
    b = PIPE.box; e = [pipe(0, 5), b(6, 5, 12, 10, 7, 16, edged(CAST, 24, -16), south=None, up=None, down=even(CAST_K))]
    e += [b(5, 7, 11, 11, 9, 16, edged(CAST, 14, -18), south=None, up=None, down=even(CAST_K))]
    band = edged(CAST, 14, -14)
    inner = even(CAST_K)
    e += [b(4, 9, 9, 12, 14, 10, None, north=band, south=inner, east=band, west=band, down=even(CAST_K)), b(4, 9, 10, 5, 14, 16, None, west=band, east=inner, down=even(CAST_K)), b(11, 9, 10, 12, 14, 16, None, east=band, west=inner, down=even(CAST_K)),
          b(5, 9, 10, 11, 12, 16, None, up=even('#30362c', 3), down=even(CAST_K))]
    lip, top = even(CAST_L), even(tone(CAST_L, 10))
    return e + [b(3, 14, 8, 13, 15, 10, lip, up=top, down=even(CAST_K)), b(3, 14, 10, 5, 15, 16, lip, up=top, down=even(CAST_K), south=None, north=None), b(11, 14, 10, 13, 15, 16, lip, up=top, down=even(CAST_K), south=None, north=None)]


# ------------------------------------------------------------------------------------------------ what grows, and what has been left out
GARDEN = Things('garden')
LEAF = {'d': '#2c5a2a', 'g': '#417a35', 'l': '#5f9c48', 'h': '#86b95f', 'k': '#1f4321', 'y': '#b9a548'}


@GARDEN.piece('plant_pot')
def plant_pot():
    """A geranium that wanted more light than the wall gives it: three long bare stems, the leaves all at the top, and one head of flowers."""
    g, b, leaf = GARDEN, GARDEN.box, GARDEN.leaf; clay = {'l': CLAY_L, 'c': CLAY, 'd': CLAY_D, 'k': CLAY_K, 'w': '#cfa58a'}
    side = art("""kkkkkk
                  lccccd
                  lccccd
                  lcccwd
                  lcwccd
                  wwcwcd""", clay)
    rim = art("""lllllccd
                 lcccccdd""", clay)
    square = ((-4, -3, 3), (-3, 3, 4), (3, 4, 3)); top = disc_top(4, CLAY_L, 8, -24, 0, square)(8, 8)
    for x in range(8):
        for y in range(8):
            if 1 <= x < 7 and 1 <= y < 7 and not (x in (1, 6) and y in (1, 6)):
                put(top, x, y, '#4a3223' if (x + 2 * y) % 5 else '#5d412e')
    e = [g.lathe(3, 0, 6, side), g.lathe(4, 6, 8, rim, top, even(CLAY_K), rows=square)]
    stem = lambda w, h: art('\n'.join(('g', 'l', 'b')[(y * 2 + h) % 3] for y in range(h)), {'g': '#6f8a45', 'l': '#86a052', 'b': '#7a6b43'})
    stems = [(6, 9, 7, turn('z', 22.5, 6.5, 8, 9.5)), (8, 8, 13, None), (9, 6, 8, turn('z', -22.5, 9.5, 8, 6.5))]
    for x, z, long, spin in stems:
        e.append(b(x, 8, z, x + 1, 8 + long, z + 1, stem, spin, up=None))
    round_leaf = art(""".hg.
                        hgdg
                        gdgl
                        .gl.""", LEAF); low = art(""".dd.
                                                     ddgd
                                                     dgdd
                                                     .dd.""", LEAF)
    for x, y, z, axis, angle in ((1, 14.6, 8, 'z', 22.5), (3, 15.4, 5.6, 'x', -22.5), (4, 13.2, 10, 'x', 22.5), (6, 18.4, 6, 'x', -22.5), (8, 17.2, 8.6, 'z', -22.5), (5, 17.6, 8.4, 'z', 22.5), (11, 15.4, 5, 'z', -22.5), (10, 14.2, 7.4, 'x', 22.5), (9.6, 15.8, 3.2, 'x', -22.5)):
        e.append(leaf(x, y, z, x + 4, y, z + 4, round_leaf, low, turn(axis, angle, x + 2, y, z + 2)))
    petals = {'l': '#f0806a', 'r': '#d64a40', 'd': '#a92f30'}
    bloom, bloom_top = art("""lrl
                              rrd""", petals), art("""rlr
                                                      lrl
                                                      rlr""", petals)
    e.append(b(7, 21, 7, 10, 23, 10, bloom, up=bloom_top, down=even('#a92f30')))
    # A leaf that has gone yellow hangs on low down, and another lies by the pot.
    old = art(""".yo
                 yoy
                 .y.""", {'y': '#c0a94c', 'o': '#99813a'})
    return e + [leaf(4, 10.4, 8, 7, 10.4, 11, old, spin=turn('z', 22.5, 7, 10.4, 9)), leaf(1, .1, 2, 4, .1, 5, old)]


@GARDEN.piece('bucket_mop')
def bucket_mop():
    g, b = GARDEN, GARDEN.box; at = (8, 7)
    pail = lambda w, h: (lambda im: [put(im, x, 0, ZINC_L) for x in range(w)] and im)(upright(ZINC, 24, -24)(w, h))
    e = [g.lathe(3, 0, 3, lambda w, h: dots(upright(ZINC, 18, -26)(w, h), ZINC_S, *((x, h - 1) for x in range(w))), at=at), g.vessel(4, 3, 8, pail, rimmed(ZINC_L, 14, -10), even(ZINC_S), even(ZINC_S), at=at),
         b(5, 3, 4, 11, 6, 10, None, up=even('#5f6d70', 3), down=even(ZINC_S))]
    # The handle lies down on the rim.
    e += [b(3, 6, 6.5, 4, 8, 7.5, even(ZINC_D), up=even(ZINC)), b(12, 6, 6.5, 13, 8, 7.5, even(ZINC_D), up=even(ZINC))]
    strands = lambda w, h: (lambda im: [put(im, x, y, ('#d6d0be', '#b3ab96', '#c8c1ad', '#9c947f')[(x + (y // 3)) % 4]) for x in range(w) for y in range(h)] and im)(Image.new('RGBA', (w, h)))
    lean = turn('x', 22.5, 8, 8, 8)
    e += [b(6, 6, 5, 10, 10, 9, strands, up=strands), b(6, 5, 2, 10, 9, 3, strands, up=strands, down=even('#9c947f')), b(6, 8, 3, 10, 9, 5, strands, up=strands), b(7, 3, 2, 8, 5, 3, strands, up=None, down=even('#9c947f')),
          b(7, 9, 7, 9, 12, 9, edged(RUST, 10, -20), lean, up=even(RUST)), b(7.5, 12, 7.5, 8.5, 28, 8.5, timber('#b08a58', 'mop', 'z', 0, 0), lean, up=even('#c9a673'))]
    return e


@GARDEN.piece('beans')
def beans():
    """Runner beans: leaves in threes, a few red flowers, and the pods that nobody has picked yet."""
    b, leaf = GARDEN.box, GARDEN.leaf; rnd = random.Random(31)
    soil = lambda w, h: (lambda im: [put(im, rnd.randrange(w), rnd.randrange(h), tone('#5a4636', rnd.choice((-16, 14)))) for _ in range(w * h // 7)] and im)(flat(w, h, '#5a4636', f'soil {w} {h}', 3))
    top = soil(16, 14); e = [b(0, 0, 2, 16, 1, 16, soil, up=top)]
    cane = timber('#b79a5e', 'cane', 'z', 0, 0, 1.4)
    canes = [(turn('z', -22.5, 1.5, 0, 8), 1, 7.5), (turn('z', 22.5, 14.5, 0, 9), 14, 8.5), (turn('x', -22.5, 8, 0, 15), 7.5, 14.5)]
    for spin, x, z in canes:
        e.append(b(x, 1, z, x + 1, 21, z + 1, cane, spin, up=even('#cdb47c')))
    e.append(b(6.5, 15, 7, 9.5, 17, 10, art("""tut
                                               utu""", {'t': '#8a7a55', 'u': '#a89668'}), up=even('#a89668'), down=even('#6d6043')))
    vine = art("""..gl.....
                  .glhg.lg.
                  ..gdcglhl
                  .Rg.c.gd.
                  .rR.clg..
                  .lg.cglhg
                  glhlc.gd.
                  .gd.cp...
                  ..gcp.lg.
                  .lgcp.glh
                  glhc...gd
                  .gdclg...
                  ...cglh..
                  .lgc.gdR.
                  glhcg..r.
                  .gdclhg..""", {**LEAF, 'c': '#6f8a45', 'r': '#c23f33', 'R': '#e2664f', 'p': '#8fbb58'})
    for (spin, x, z), im in zip(canes, (vine, mirrored(vine), vine)):
        e.append(leaf(x - 4, 1, z + .5, x + 5, 17, z + .5, im, spin=spin)); e.append(leaf(x + .5, 1, z - 4, x + .5, 17, z + 5, mirrored(im), spin=spin))
    return e


# ------------------------------------------------------------------------------------------------ the lay-by
FIELD = Things('field')
OAK, OAK_L, OAK_D = '#7f7360', '#978a74', '#5f5546'
CHAIN, CHAIN_L, CHAIN_D = '#7c868b', '#a5afb3', '#545d62'


def gate(left):
    """One leaf of it, with its post. Whoever stands before the gate has the left one on the east."""
    b, m = FIELD.box, (lambda d0, d1: (16 - d1, 16 - d0)) if left else (lambda d0, d1: (d0, d1)); e = []
    top, low, strap = rimmed(OAK_L, 8, -12, 2), even(tone(OAK, -46)), edged(HOOK, 20, -10)

    def put_up(d0, y0, z0, d1, y1, z1, look, **more):
        """`d` counts from the outer edge of the gate toward its middle, so that one leaf is the other in a mirror."""
        x0, x1 = m(d0, d1); e.append(b(x0, y0, z0, x1, y1, z1, look, **more))
    put_up(0, 0, 6, 4, 22, 10, timber(OAK_D, 'gatepost', 'z', 14, -16), up=even(tone(OAK_D, -8))); put_up(.5, 22, 6.5, 3.5, 23, 9.5, even(tone(OAK_D, 6)), up=top)
    # Five bars, closer together toward the ground, where a lamb would try it. What stands upright is behind them, and so is the brace.
    for i, y in enumerate((1, 5, 9, 13, 18)):
        put_up(4, y, 7, 15.5, y + 2, 8, timber(tone(OAK, (4, -6, 5, -3, 7)[i]), f'bar {i}', 'x', 14, -20), up=even(OAK_L, 2), down=low)
    for d0, d1 in ((4.5, 6.5), (13.5, 15.5)):
        put_up(d0, 0, 8, d1, 21, 9, timber(tone(OAK, -8), 'stile', 'z', 12, -20), up=top, down=low)
    x, s = (16 - 9.5, -45) if left else (9.5, 45)
    e.append(b(x - 7, 9, 8.1, x + 7, 11, 8.9, timber(tone(OAK, -8), 'brace', 'x', 12, -22), turn('z', s, x, 10, 8.5), down=low, east=None, west=None, up=even(tone(OAK, 6), 2)))
    for y in (5, 18):
        put_up(3.5, y + .5, 6.5, 9, y + 1.5, 7, strap, up=even(HOOK_L), down=even(HOOK_D))
    # The chain goes round both leaves where they meet, and its end hangs down with the lock on it.
    links = bit(art('lkl', {'l': CHAIN_L, 'k': CHAIN_D}))
    for z0, z1 in ((6.5, 7), (9.5, 10)):
        put_up(13, 15.5, z0, 16, 16.5, z1, links, up=even(CHAIN), down=even(CHAIN_D))
    put_up(13, 15.5, 7, 13.5, 16.5, 9.5, links, down=even(CHAIN_D))
    if left:
        lock = art("""kk
                      bB
                      bb""", {'k': CHAIN, 'b': '#a8843f', 'B': '#cba95e'}); brass = even('#8d6c32')
        e += [b(.5, 12.5, 6.25, 1.5, 15.5, 6.75, bit(art('k\nl\nk', {'l': CHAIN_L, 'k': CHAIN_D}))), b(0, 10, 6, 2, 12.5, 7, None, north=lock, south=lock, east=brass, west=brass, up=even(CHAIN_L), down=even('#6f5626'))]
    return e


@FIELD.piece('field_gate_left')
def field_gate_left():
    return gate(True)


@FIELD.piece('field_gate_right')
def field_gate_right():
    return gate(False)


SIGN = Things('sign')
STEEL, STEEL_L, STEEL_D = '#8b9499', '#aeb7bb', '#666f74'


@SIGN.piece('sign_post')
def sign_post():
    b = SIGN.box
    return [b(5, 0, 5, 11, 1, 11, edged('#77756f', 12, -14, 2), up=rimmed('#7f7d76', 10, -14, 2)), b(7, 1, 7, 9, 16, 9, upright(STEEL, 20, -26), up=None)]


@SIGN.piece('sign_layby')
def sign_layby():
    b = SIGN.box; p = art("""wwwwwwwwwwwwww
                             wbbbbbbbbbbbbw
                             wbbPPPPPPPbbbw
                             wbbPPPPPPPPbbw
                             wbbPPPbbPPPbbw
                             wbbPPPbbPPPbbw
                             wbbPPPbbPPPbbw
                             wbbPPPPPPPPbbw
                             wbbPPPPPPPbbbw
                             wbbPPPbbbbbbbw
                             wbbPPPbbbbbbbw
                             wbbPPPbbbbbbbw
                             wbbbbbbbbbbbbw
                             wwwwwwwwwwwwww""", {'w': '#dfe2dd', 'P': '#eef0ea', 'b': '#2160a4'})
    back = rimmed(STEEL, 14, -20)(14, 14)
    e = [b(1, 1, 6, 15, 15, 7, even('#c3c8c6'), north=p, south=back, down=even(STEEL_D)), b(7, 0, 7, 9, 1, 9, upright(STEEL, 20, -26), up=None), b(7, 1, 7, 9, 14, 9, upright(STEEL, 20, -26), north=None, up=even(STEEL_L))]
    return e + [b(6, y, 7, 10, y + 1, 9.5, even(STEEL_D), north=None, up=even(STEEL_L), down=even('#4c5458')) for y in (3, 11)]


@SIGN.piece('litter_bin')
def litter_bin():
    """The council's: ribbed steel, painted green, open at the top. Somebody has had a cup of tea here before."""
    b = SIGN.box; g, gl, gd, gk = '#3f7350', '#5d9470', '#2e573c', '#1f3d2a'

    def ribbed(w, h):
        im = edged(g, 28, -24)(w, h)
        for x in range(w):
            for y in range(2, h - 1):
                put(im, x, y, (g, gl, gd)[(x + (8 - w) // 2) % 3] if 0 < x < w - 1 or w < 8 else (gl if x == 0 else gk))
        return im
    e = [b(7, .5, 7, 9, 4, 9, upright(STEEL_D, 20, -20), up=None), b(6, 0, 6, 10, .5, 10, even(STEEL_D), up=rimmed(STEEL_D, 14, -10))]
    e += SIGN.vessel(4, 4, 13, ribbed, even(gl), even('#1a231d'), even(gk)) + [b(5, 4, 5, 11, 10, 11, None, up=speckled('#4b4a42', (-14, 12, 22), 4), down=even(gk))]
    lean = turn('z', -22.5, 8, 10, 8)
    cup = art("""wwww
                 pppq
                 rrrs
                 rrrs
                 pppq""", {'w': '#fbf8ee', 'p': '#e9e3d2', 'q': '#c6bfac', 'r': '#b5563f', 's': '#8f412f'})
    e += [b(6.5, 10, 5.5, 9.5, 15, 8.5, cup.crop((0, 0, 3, 5)), lean, up=rimmed('#efe9da', 8, -18)(3, 3)),
          b(5.5, 10, 8.25, 8, 12, 10.5, speckled('#c9c6ba', (-22, -34, 10), 3), turn('y', 22.5, 6.75, 10, 9.5)), b(8.5, 10, 9, 10.75, 11.5, 10.75, speckled('#c9a03e', (-26, 20), 3))]
    return e


def dash(gone, thin):
    """Paint that wheels have gone over for years: hardly a shade from end to end, and in some of them a bit of it is gone."""
    im = flat(16, 3, '#cbc9be', 3, 2); dots(im, '#b3b1a6', *thin)
    for spot in gone:
        im.putpixel(spot, (0, 0, 0, 0))
    return SIGN.box(0, 0, 6.5, 16, .1, 9.5, None, up=im)


@SIGN.piece('road_dash')
def road_dash():
    return dash(((0, 0), (15, 2)), ((1, 0), (14, 2), (0, 1)))


@SIGN.piece('road_dash', 'b')
def road_dash_b():
    return dash(((0, 2), (5, 2), (6, 2), (15, 0)), ((4, 2), (7, 2), (6, 1), (14, 0)))


@SIGN.piece('road_dash', 'c')
def road_dash_c():
    return dash(((0, 0), (10, 0), (11, 0), (15, 1), (15, 2)), ((9, 0), (12, 0), (10, 1), (3, 2), (14, 2)))


# ------------------------------------------------------------------------------------------------ the camp's line
CAMP = Things('camp')
ROPE, ROPE_D = '#cbbd98', '#a3946e'


def strand(x0, x1):
    """The rope the socks hang on: pale, with a dark turn of its strands every four pixels, and dark underneath."""
    whole = flat(16, 1, ROPE, 9, 0); dots(whole, ROPE_D, *((x, 0) for x in range(1, 16, 4))); seen = whole.crop((x0, 0, x1, 1)); front = whole.crop((16 - x1, 0, 16 - x0, 1))
    return CAMP.box(x0, 13, 7.75, x1, 13.5, 8.25, None, north=front, south=seen, up=seen.rotate(180), down=even(ROPE_D))


@CAMP.piece('camp_rope')
def camp_rope():
    return [strand(0, 16)]


def bracket(left):
    """A plate bolted to the stone, an arm with its end turned up, a stay under it, and the rope made fast round the arm with its end left hanging."""
    b, m = CAMP.box, (lambda x0, x1: (x0, x1)) if left else (lambda x0, x1: (16 - x1, 16 - x0)); e = [strand(0, 11) if left else strand(5, 16)]

    def put_up(x0, y0, z0, x1, y1, z1, look, **more):
        a, c = m(x0, x1); e.append(b(a, y0, z0, c, y1, z1, look, **more))
    plate = art("""llm
                   lkd
                   lmd
                   lrd
                   lmd
                   lrd
                   lkd
                   mdd""", {'l': HOOK_L, 'm': HOOK, 'd': HOOK_D, 'k': '#1d2022', 'r': mix(HOOK, RUST, .55)})
    put_up(10, 7, 15, 13, 15, 16, None, north=plate, east=even(HOOK_D), west=even(HOOK), up=even(HOOK_L), down=even(HOOK_D))
    bar = lambda w, h: (lambda im: dots(im, mix(HOOK, RUST, .5), (w - 3, 0)) if w > 3 else im)(flat(w, h, HOOK, f'arm {w} {h}', 1))
    put_up(11, 13, 7, 12, 14, 15, bar, up=even(HOOK_L), down=even(HOOK_D)); put_up(11, 13, 6, 12, 15.5, 7, edged(HOOK_L, 12, -26), up=even(tone(HOOK_L, 14)), down=even(HOOK_D))
    put_up(11, 10, 9.5, 12, 11, 15, even(HOOK), spin=turn('x', 45, 8, 10.5, 12.5), up=even(HOOK_L), down=even(HOOK_D))
    hitch = art("""oq
                   oq""", {'o': ROPE, 'q': ROPE_D}); tail = bit(art('o\nq\no\no', {'o': ROPE, 'q': ROPE_D}))
    put_up(10.75, 12.5, 7.25, 12.25, 14.5, 8.75, hitch, up=even(ROPE), down=even(ROPE_D))
    put_up(11.25, 9.5, 8.75, 11.75, 13, 9.25, tail, up=None); put_up(11, 8.5, 8.5, 12, 9.5, 9.5, even(tone(ROPE, 14)), down=even(ROPE_D))
    return e


@CAMP.piece('camp_bracket_left')
def camp_bracket_left():
    return bracket(True)


@CAMP.piece('camp_bracket_right')
def camp_bracket_right():
    return bracket(False)


# ------------------------------------------------------------------------------------------------ states and names
LOOKS = {'fence': ((None, 8), ('b', 5), ('c', 1)), 'road_dash': ((None, 6), ('b', 2), ('c', 2))}


def states(kinds, models):
    variants, shown = {}, set()
    for kind in kinds:
        if kind in models:
            shown.add(kind)
            for facing, y in FACING_Y.items():
                variants[f'facing={facing},kind={kind}'] = {'model': NS + F.home + kind, **({'y': y} if y else {})}
    return variants, shown


def looked():
    """The states once more, with the further looks of the pieces that have some: the game picks one by the spot."""
    models = set(F.pieces); variants, _ = states(F.kinds(), models)
    for kind, looks in LOOKS.items():
        for facing, y in FACING_Y.items():
            key = f'facing={facing},kind={kind}'
            if key in variants:
                variants[key] = [{'model': NS + F.home + kind + (f'_{look}' if look else ''), **({'y': y} if y else {}), 'weight': often} for look, often in looks]
    return {f'blockstates/{F.block}.json': {'variants': variants}}


SHEETS = (LAMP, PAVEMENT, ROOF, STEP, YARD, FENCE, TIN, BUNKER, PIPE, GARDEN, FIELD, SIGN, CAMP)


if __name__ == '__main__':
    for things in SHEETS:
        things.fit()
    F.elsewhere |= {f'{kind}_{look}' for kind, looks in LOOKS.items() for look, _ in looks if look}
    F.write(__doc__, "the household's street, yard, lay-by and camp line", states, ({}, looked()))

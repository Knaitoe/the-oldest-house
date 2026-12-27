#!/usr/bin/env python3
"""Mara's car, and the tractor that goes by the lay-by (0.4.848, docs/STAIRCASE_ROOMS_0_4_848.md): every picture, model and state of the block
household_car (labyrinth/HouseholdCarBlock.java names the pieces).

The car had been a box of terracotta and black glass. It is a small upright hatchback of about 1980 now, pale blue, clean but no longer
new: round lamps, chrome bumpers, a strip along its flanks, one long door to a side, and inside it a dashboard with an open shelf, two dials,
a glove box, a bench and a rug on the ledge behind it, because in two of the household's rooms a reader sits in it.

It is drawn as ONE car, in measures of its own: a pixel is a pixel, the ground is 0, its nose points north and the block that is x 0 to 16,
z 0 to 16 lies between its two seats. A picture is laid over a whole side of it (Plan), each box takes what lies where it stands, and cut()
then cuts the boxes at the borders of the blocks and leaves out the sides a cut would make. So a line painted along the flank is one line from
lamp to lamp, and nobody can tell where a block ends. What stands in a block that another thing has taken belongs to a neighbor by name (of=).
The left half is drawn and the right is its mirror image, but for the few things a car has on one side only.

The passenger's door is drawn shut like the driver's; swung() turns the same boxes about their hinge for the lay-by, where it stands open.

    python3 tools/draw_household_car.py            writes the pictures, the models, the states and the block's name
    python3 tools/draw_household_car.py --check    says whether what is there is what this draws
"""
import math
from PIL import Image
from draw_cold_room_art import shade
from fittings import FACING_Y, Family
from redrawn import NS, Sheet, art, part, tone

F = Family('household_car', 'household_car', 'HouseholdCarBlock.java', 'Small Blue Car')

# ------------------------------------------------------------------------------------------------ what it is made of
PAINT, PAINT_L, PAINT_H, PAINT_S, PAINT_D, SEAM = '#a3c3d3', '#b8d3de', '#d3e4e8', '#8cacbe', '#7191a4', '#46606e'
CHROME, CHROME_L, CHROME_H, CHROME_S, CHROME_D = '#a3adb2', '#cdd5d8', '#f0f3f2', '#707b82', '#434b52'
RUBBER, RUBBER_L, RUBBER_D = '#26282d', '#373a41', '#17181b'
DARK = '#141518'
RUST, RUST_L = '#8a5b3e', '#a77a56'
AMBER, AMBER_L, AMBER_D = '#cf7f2a', '#eba552', '#9c5a1d'
RED, RED_L, RED_D = '#a72c2a', '#cf5049', '#7a2022'
LENS, LENS_S = '#c6cfcc', '#94a19f'
# Inside: the trim, the cloth of its seats (as the front seats have it, leak_prop's car_seat), the roof's lining, the carpet.
TRIM, TRIM_L, TRIM_H, TRIM_D = '#31343a', '#434750', '#575c66', '#212329'
CLOTH, CLOTH_L, CLOTH_D, PIPE, WORN = '#474f56', '#566067', '#3c444a', '#78848b', '#69727a'
LINING, LINING_L, LINING_D = '#ddd6c6', '#ebe5d7', '#c4bcaa'
CARPET, CARPET_L, CARPET_D = '#2d3036', '#383b42', '#24262b'
GLINT, GLINT_S = '#d5e4e7', '#97abb3'


# ------------------------------------------------------------------------------------------------ pictures laid over the car
# For each side of a box: which of the car's measures runs across it and which down it as one looks at it, and which way each runs.
ACROSS = {'north': (0, -1), 'south': (0, 1), 'east': (2, -1), 'west': (2, 1), 'up': (0, 1), 'down': (0, 1)}
DOWN = {'north': (1, -1), 'south': (1, -1), 'east': (1, -1), 'west': (1, -1), 'up': (2, 1), 'down': (2, -1)}
OTHER = {'east': 'west', 'west': 'east'}
SIDES = ('north', 'south', 'east', 'west', 'up', 'down')


class Plan:
    """A picture in the car's own measures, a pixel to a pixel: x or z across, and y (or z, on what faces up or down) the other way."""
    def __init__(self, a0, b0, a1, b1, color=None):
        self.a0, self.b0, self.a1, self.b1, self.px = a0, b0, a1, b1, {}
        if color:
            self.fill(a0, b0, a1, b1, color)

    def fill(self, a0, b0, a1, b1, color):
        for a in range(max(a0, self.a0), min(a1, self.a1)):
            for b in range(max(b0, self.b0), min(b1, self.b1)):
                if color is None:
                    self.px.pop((a, b), None)
                else:
                    self.px[a, b] = shade(color, 0)
        return self

    def dots(self, color, *at):
        for a, b in at:
            self.fill(a, b, a + 1, b + 1, color)
        return self

    def art(self, rows, ink, a, b, step=1, down=-1):
        """A letter picture with its first letter at a, b: each letter one farther by `step`, each row one farther by `down`."""
        im = art(rows, ink)
        for y in range(im.height):
            for x in range(im.width):
                c = im.getpixel((x, y))
                if c[3]:
                    self.px[a + x * step, b + y * down] = c
        return self

    def seen(self, lo, hi, face, mirrored=False, by=(0, 0)):
        """What of it lies on one side of a box, as one looks at that side, and how far inside that picture the side begins."""
        (i, right), (j, down) = ACROSS[face], DOWN[face]; a0, a1, b0, b1 = lo[i] - by[0], hi[i] - by[0], lo[j] - by[1], hi[j] - by[1]
        if mirrored and i == 0:
            a0, a1, right = 16 - hi[0] - by[0], 16 - lo[0] - by[0], -right
        A0, A1, B0, B1 = math.floor(a0 + 1e-6), math.ceil(a1 - 1e-6), math.floor(b0 + 1e-6), math.ceil(b1 - 1e-6)
        im = Image.new('RGBA', (max(1, A1 - A0), max(1, B1 - B0)), (0, 0, 0, 0))
        for u in range(im.width):
            for v in range(im.height):
                at = (A0 + u if right > 0 else A1 - 1 - u, B0 + v if down > 0 else B1 - 1 - v)
                assert self.a0 <= at[0] < self.a1 and self.b0 <= at[1] < self.b1, ('a box reaches over the edge of its picture', lo, hi, face)
                im.putpixel((u, v), self.px.get(at, (0, 0, 0, 0)))
        return im, a0 - A0 if right > 0 else A1 - a1, b0 - B0 if down > 0 else B1 - b1


PLANS = {}


def plan(name, *size):
    PLANS[name] = Plan(*size)
    return PLANS[name]


def stuff(mid, light=None, dark=None, left=None, right=None):
    """One material for a side of any size: the edge the light falls on, the edge it does not reach, and one color between."""
    def look(w, h):
        im = Image.new('RGBA', (w, h), shade(mid, 0))
        for x in range(w):
            if light and h > 1:
                im.putpixel((x, 0), shade(light, 0))
            if dark and h > 1 + bool(light):
                im.putpixel((x, h - 1), shade(dark, 0))
        for y in range(h):
            if left and w > 1:
                im.putpixel((0, y), shade(left, 0))
            if right and w > 1 + bool(left):
                im.putpixel((w - 1, y), shade(right, 0))
        return im
    return look


# ------------------------------------------------------------------------------------------------ boxes
BOXES, GROUP = [], ['body']


class Box:
    def __init__(self, lo, hi, faces, of=None, spin=None, glow=0, mirrored=False, group='body'):
        self.lo, self.hi, self.faces, self.of, self.spin, self.glow, self.mirrored, self.group = tuple(lo), tuple(hi), faces, of, spin, glow, mirrored, group

    def pictures(self):
        """Each side it shows: its picture, and where in that picture the side begins."""
        out = {}
        for face, look in self.faces.items():
            (i, _), (j, _) = ACROSS[face], DOWN[face]; w, h = self.hi[i] - self.lo[i], self.hi[j] - self.lo[j]
            if w <= 0 or h <= 0:
                continue
            if callable(look):
                out[face] = look(math.ceil(w - 1e-6), math.ceil(h - 1e-6)), 0, 0
            else:
                name, *by = look if isinstance(look, tuple) else (look,)
                out[face] = PLANS[name].seen(self.lo, self.hi, face, self.mirrored, by or (0, 0))
        return out

    def twin(self):
        """Its mirror image on the car's other side."""
        lo, hi = (16 - self.hi[0], *self.lo[1:]), (16 - self.lo[0], *self.hi[1:]); s = self.spin
        spin = s and {**s, 'origin': [16 - s['origin'][0], *s['origin'][1:]], 'angle': s['angle'] * (1 if s['axis'] == 'x' else -1)}
        of = self.of and self.of.replace('left', '*').replace('right', 'left').replace('*', 'right')
        return Box(lo, hi, {OTHER.get(f, f): v for f, v in self.faces.items()}, of, spin, self.glow, not self.mirrored, self.group)


def box(x0, y0, z0, x1, y1, z1, all_=None, of=None, spin=None, glow=0, both=False, only=None, **faces):
    """A side is given the name of the plan laid over it (or that and how far it is moved), or a material; `all_` is for every side but the underside, and
    of a plan for the four upright ones. `both`: and its mirror image on the other side. `of`: the block it belongs to, wherever it stands."""
    named = {f: faces.get(f, None if f == 'down' or f == 'up' and isinstance(all_, str) else all_) for f in only or SIDES}
    turn = spin and {'axis': spin[0], 'angle': spin[1], 'origin': list(spin[2:])}
    new = Box((x0, y0, z0), (x1, y1, z1), {f: v for f, v in named.items() if v}, of, turn, glow, False, GROUP[0]); BOXES.append(new)
    if both:
        BOXES.append(new.twin())


def cut(boxes, cell, name):
    """The boxes of one block: those that are its own by name, and of the rest what lies within it. A side that only a cut makes is left out."""
    at = [16 * c for c in cell]; out = []
    for e in boxes:
        if e.of:
            if e.of == name:
                assert all(e.lo[i] - at[i] >= -16 and e.hi[i] - at[i] <= 32 for i in range(3)), ('out of reach of its block', name, e.lo, e.hi)
                out.append(e)
            continue
        lo, hi = [max(e.lo[i], at[i]) for i in range(3)], [min(e.hi[i], at[i] + 16) for i in range(3)]
        if any(hi[i] < lo[i] or hi[i] == lo[i] and e.lo[i] < e.hi[i] for i in range(3)):
            continue
        assert not e.spin, ('a turned box must be given to a block by name', e.lo, e.hi)
        lost = {f for f, i, ends, whole in (('west', 0, lo, e.lo), ('down', 1, lo, e.lo), ('north', 2, lo, e.lo), ('east', 0, hi, e.hi), ('up', 1, hi, e.hi), ('south', 2, hi, e.hi)) if ends[i] != whole[i]}
        out.append(Box(lo, hi, {f: v for f, v in e.faces.items() if f not in lost}, None, None, e.glow, e.mirrored, e.group))
    return out


class Swung(Box):
    """A box of the passenger's door with the door open: turned a quarter about the hinge at the front of the opening, its outside to the north."""
    def __init__(self, e):
        super().__init__((e.lo[2] + 52, e.lo[1], 20 - e.hi[0]), (e.hi[2] + 52, e.hi[1], 20 - e.lo[0]), {}, None, None, e.glow)
        self.shut = e
        self.faces = {f: True for f in e.pictures()}

    def pictures(self):
        out = {}
        for face, (im, dx, dy) in self.shut.pictures().items():
            if face in ('up', 'down'):
                assert not dx and not dy, ('no whole pixels', self.shut.lo, self.shut.hi)
                im = im.transpose(Image.Transpose.ROTATE_90 if face == 'up' else Image.Transpose.ROTATE_270)
            out[{'east': 'north', 'west': 'south', 'south': 'east', 'north': 'west'}.get(face, face)] = im, dx, dy
        return out


# ------------------------------------------------------------------------------------------------ the sheets
class Halves(Sheet):
    """A sheet on which a picture and its mirror image are one patch: a leading ~ lays it left for right."""
    def lay(self):
        """As Sheet lays them, the highest first, and quicker: a row of the sheet is a number, and a bit of it a pixel that is taken."""
        if self.at is None:
            self.at, rows = {}, [0] * self.size
            for key, im in sorted(self.pictures.items(), key=lambda kv: (-kv[1].height, -kv[1].width, kv[0])):
                w, h = im.size; spot = None
                for y in range(self.size - h + 1):
                    taken = 0
                    for r in rows[y:y + h]:
                        taken |= r
                    spot = next(((x, y) for x in range(self.size - w + 1) if not taken >> x & (1 << w) - 1), None)
                    if spot:
                        break
                assert spot, (self.name, key, (w, h), 'does not fit')
                self.at[key] = spot
                for y in range(spot[1], spot[1] + h):
                    rows[y] |= (1 << w) - 1 << spot[0]
        return self.at

    def uv(self, spec, w, h, stretch):
        key, dx, dy = spec
        if not key.startswith('~'):
            return super().uv(spec, w, h, stretch)
        u = super().uv((key[1:], self.pictures[key[1:]].width - dx - w, dy), w, h, stretch)
        return [u[2], u[1], u[0], u[3]]


def sheet(name, size):
    F.sheets[name] = Halves(F.home + name, size); F.sheets[name].known = {}


def give(kind, on, boxes, cell=(0, 0, 0)):
    """One piece: its boxes' pictures go on a sheet, each once, whichever way round; the model is made when every piece has brought its own."""
    known, put, at, laid = F.sheets[on].known, F.sheets[on].put, [16 * c for c in cell], []
    for e in boxes:
        faces = {}
        for face, (im, dx, dy) in e.pictures().items():
            if not im.getchannel('A').getbbox():
                continue
            mine, its = (im.size, im.tobytes()), (im.size, im.transpose(Image.Transpose.FLIP_LEFT_RIGHT).tobytes())
            if mine not in known and its not in known:
                known[mine] = f'{len(known):03d}'; put(known[mine], im)
            faces[face] = (known[mine] if mine in known else '~' + known[its]), dx, dy
        if faces:
            laid.append((e, faces))

    def made():
        out = []
        for e, faces in laid:
            spin = e.spin and {**e.spin, 'origin': [e.spin['origin'][i] - at[i] for i in range(3)]}
            p = part(F.sheets[on], [e.lo[i] - at[i] for i in range(3)], [e.hi[i] - at[i] for i in range(3)], spin=spin, **faces)
            if e.glow:
                p['shade'] = False
                for f in p['faces'].values():
                    f['neoforge_data'] = {'block_light': e.glow, 'sky_light': 0}
            out.append(p)
        return on, out
    assert kind not in F.pieces, kind
    F.pieces[kind] = made


# ------------------------------------------------------------------------------------------------ the outside
def arch(p, z):
    """The opening for a wheel whose middle is at z: round above, upright below, with a lip that takes the light on its front half."""
    hole = {(a, b) for a in range(z - 8, z + 8) for b in range(13) if ((a + .5 - z) / 8) ** 2 + (max(0, b + .5 - 7) / 6) ** 2 <= 1.02}
    for a, b in hole:
        for c, d in ((a - 1, b), (a + 1, b), (a, b + 1), (a - 1, b + 1), (a + 1, b + 1)):
            if (c, d) not in hole and d >= 3:
                p.dots(PAINT_H if c < z + 3 and d > 6 or c < z and d > 4 else PAINT_D, (c, d))
    for at in hole:
        p.px.pop(at, None)


def outside_plans():
    p = plan('flank', -48, 0, 48, 36, PAINT)
    p.fill(-48, 15, 48, 16, PAINT_H).fill(-48, 14, 48, 15, PAINT_L).fill(-48, 4, 48, 7, PAINT_S).fill(-48, 0, 48, 4, PAINT_D)
    p.fill(-48, 9, 48, 10, CHROME_L).fill(-48, 8, 48, 9, PAINT_D)
    # The door, from one seam to the other, and its handle.
    for z, light in ((-16, -15), (15, 14)):
        p.fill(z, 4, z + 1, 16, SEAM).fill(light, 4, light + 1, 14, PAINT_L if light < 0 else PAINT_S)
    p.fill(-15, 4, 15, 5, PAINT_D)
    p.art("""hllls
             kkkkk""", {'h': CHROME_H, 'l': CHROME_L, 's': CHROME_S, 'k': PAINT_D}, 8, 12)
    p.dots(CHROME_D, (13, 11))
    arch(p, -28); arch(p, 26)
    # A lamp for turning on the wing, a little rust where the wet stands: behind the front wheel and before the back one.
    p.art("""lam""", {'a': AMBER, 'l': AMBER_L, 'm': AMBER_D}, -21, 11)
    p.dots(RUST, (-18, 4), (17, 4), (16, 3), (38, 4)).dots(RUST_L, (-18, 5), (17, 5))
    # The pillars: the light runs down their front edges; the back one has three slits for air.
    p.fill(-18, 16, -17, 32, PAINT_H).fill(16, 16, 17, 32, PAINT_L).fill(17, 16, 18, 32, PAINT_S).fill(37, 16, 38, 32, PAINT_H).fill(42, 16, 43, 32, PAINT_S)
    for y in (24, 26, 28):
        p.fill(39, y, 42, y + 1, SEAM)
    # The windows' frames, dark: the door's own, and the rubber round the window behind it.
    p.fill(-16, 16, 16, 32, RUBBER).fill(-16, 31, 16, 32, RUBBER_L).fill(-16, 17, -15, 31, RUBBER_L).fill(-9, 17, -8, 31, RUBBER_L).fill(18, 16, 37, 17, RUBBER).fill(18, 31, 37, 32, RUBBER_L)
    # The roof's edge: a gutter, bright along its lip and dark under it.
    p.fill(-48, 32, 48, 33, CHROME_L).fill(-48, 33, 48, 34, PAINT).fill(-48, 34, 48, 35, PAINT_H)

    p = plan('front', -20, 0, 36, 36, PAINT)
    p.fill(-20, 15, 36, 16, PAINT_H).fill(-20, 14, 36, 15, PAINT_L).fill(-20, 13, 36, 14, PAINT_D).fill(-20, 0, 36, 7, PAINT_S).fill(-20, 0, 36, 4, PAINT_D)
    p.fill(-20, 3, -18, 15, PAINT_L).fill(34, 3, 36, 15, PAINT_S).fill(-20, 14, -18, 15, PAINT_H)
    for x in (-18, 31):
        p.art("""laa
                 aam
                 mmd""", {'l': AMBER_L, 'a': AMBER, 'm': '#b56c22', 'd': AMBER_D}, x + 2, 11, -1)
    p.fill(-20, 32, 36, 33, CHROME_L).fill(-20, 33, 36, 34, PAINT_L).fill(-20, 34, 36, 35, PAINT_H).fill(-18, 16, -16, 32, PAINT_L).fill(32, 16, 34, 32, PAINT_S)
    # The grille: bars across the dark in a bright frame, and a round badge in the middle of it.
    p = plan('grille', -4, 7, 20, 13, '#1a1c20')
    p.fill(-4, 11, 20, 12, '#59626a').fill(-4, 9, 20, 10, '#59626a').fill(-4, 12, 20, 13, CHROME_H).fill(-4, 7, 20, 8, CHROME_S).fill(-4, 7, -3, 13, CHROME_S).fill(19, 7, 20, 13, CHROME_L)
    p.art("""LL
             bB
             BB""", {'L': CHROME_H, 'b': '#5d7f9c', 'B': '#3f5d78'}, 8, 11, -1)
    # A round lamp, seen from before: a bright ring, the ribbed glass a little green in it, a gleam above and to the left.
    plan('lamp', -14, 6, -6, 14).art("""
        ..HHHH..
        .HgWgLC.
        HWWgLgLC
        HgWWLgLC
        HgLgLgSC
        HLLgLSSC
        .CgLgSC.
        ..CCCC..""", {'H': CHROME_H, 'C': CHROME_S, 'g': '#a9bab6', 'L': LENS, 'W': '#f7faf3', 'S': LENS_S}, -7, 13, -1)
    p = plan('bumper', -20, 3, 36, 6, CHROME)
    p.fill(-20, 5, 36, 6, CHROME_H).fill(-20, 3, 36, 4, CHROME_D)
    for x0, x1 in ((-17, -9), (-6, -2), (22, 25), (28, 33)):
        p.fill(x0, 4, x1, 5, CHROME_L)
    p.fill(-20, 5, -19, 6, CHROME_L).fill(35, 5, 36, 6, CHROME_L)
    plan('plate', 2, 3, 14, 6).art("""
        wwwwwwwwwwww
        wkkkwkkwkkkw
        ssssssssssss""", {'w': '#e6e6dc', 'k': '#33353a', 's': '#c3c3b9'}, 13, 5, -1)

    p = plan('top', -20, -48, 36, 48, PAINT)
    # The bonnet: seams beside it and behind it, a crease to either side of its middle, a few chips from the road at its front edge.
    p.fill(-20, -48, -18, 48, PAINT_H).fill(34, -48, 36, 48, PAINT_L).fill(-18, -45, 34, -44, PAINT_H)
    p.fill(-16, -44, -15, -19, SEAM).fill(31, -44, 32, -19, SEAM).fill(-15, -44, -14, -19, PAINT_L).fill(-16, -20, 32, -19, SEAM)
    p.fill(-5, -44, -4, -21, PAINT_L).fill(-4, -44, -3, -21, PAINT_S).fill(20, -44, 21, -21, PAINT_L).fill(21, -44, 22, -21, PAINT_S)
    p.dots(PAINT_D, (3, -43), (13, -42), (27, -43)).dots(RUST, (-10, -43))
    p.fill(-19, -19, 35, -17, PAINT_S)
    for x in range(-3, 18, 4):
        p.fill(x, -19, x + 3, -18, RUBBER)

    p = plan('rear', -20, 0, 36, 36, PAINT)
    p.fill(-20, 15, 36, 16, PAINT_H).fill(-20, 14, 36, 15, PAINT_L).fill(-20, 0, 36, 7, PAINT_S).fill(-20, 0, 36, 4, PAINT_D).fill(-20, 3, -18, 15, PAINT_L).fill(34, 3, 36, 15, PAINT_S)
    # The hatch: a seam down either side of it and under it, a bright handle over the plate.
    p.fill(-11, 6, -10, 16, SEAM).fill(26, 6, 27, 16, SEAM).fill(-11, 6, 27, 7, SEAM).fill(-10, 7, -9, 15, PAINT_L)
    p.art("""hllllls
             kkkkkkk""", {'h': CHROME_H, 'l': CHROME_L, 's': CHROME_S, 'k': PAINT_D}, 5, 13)
    p.art("cccc", {'c': CHROME_L}, 20, 12)
    p.fill(-18, 16, -16, 32, PAINT_L).fill(32, 16, 34, 32, PAINT_S).fill(-16, 16, 32, 17, PAINT_L).fill(-16, 31, 32, 32, PAINT_S)
    p.fill(-16, 16, -15, 32, SEAM).fill(31, 16, 32, 32, SEAM).fill(-20, 32, 36, 33, CHROME_L).fill(-20, 33, 36, 34, PAINT_L).fill(-20, 34, 36, 35, PAINT_H)
    plan('tail', -17, 7, -11, 13).art("""
        cccccC
        claaaC
        crrrdC
        cRrrdC
        cwwvsC
        CCCCCC""", {'c': CHROME_H, 'C': CHROME_S, 'l': AMBER_L, 'a': AMBER, 'r': RED, 'R': RED_L, 'd': RED_D, 'w': '#d9dcd6', 'v': '#b9beb9', 's': '#9a9f9c'}, -17, 12)
    plan('plate_back', 1, 7, 15, 10).art("""
        yyyyyyyyyyyyyy
        ykkkyykkyykkky
        oooooooooooooo""", {'y': '#d9b843', 'k': '#33302a', 'o': '#b29331'}, 1, 9)

    p = plan('roof', -20, -20, 36, 48, PAINT)
    p.fill(-20, -20, -16, 48, PAINT_H).fill(32, -20, 36, 48, PAINT_L)
    # Ribs pressed into it lengthwise, one to a block, so that the rows of blocks run on.
    for x in (-8, 8, 24):
        p.fill(x - 1, -14, x, 40, PAINT_L).fill(x, -14, x + 1, 40, PAINT_S)
    # Under the roof: its overhang, the seal of the doors, and inside the lining.
    p = plan('under', -20, -20, 36, 48, LINING)
    p.fill(-20, -20, -17, 48, PAINT_D).fill(33, -20, 36, 48, PAINT_D).fill(-17, -20, -16, 48, RUBBER).fill(32, -20, 33, 48, RUBBER).fill(-20, -20, 36, -17, PAINT_D).fill(-20, 42, 36, 48, PAINT_D)

    # A wheel from the side: fourteen across, the tire, a bright cap.
    plan('wheel', 0, 0, 14, 14).art("""
        ....tttttt....
        ..ttTTTTTTtt..
        .tTTTTTTTTTTt.
        .tTTTdddddTTt.
        tTTTdLLHLMdTTt
        tTTdLHLLLMMdTt
        tTTdLLkkMMMdTt
        tTTdHLkkMMSdTt
        tTTdLLMMMSSdTt
        tTTTdLMMSSdTTt
        .tTTTdddddTTt.
        .tTTTTTTTTTTt.
        ..ttTTTTTTtt..
        ....tttttt....""", {'t': '#202125', 'T': '#2b2d32', 'd': '#121316', 'H': CHROME_H, 'L': CHROME_L, 'M': CHROME, 'S': CHROME_S, 'k': '#5a656c'}, 0, 13)


def wheel(z):
    """On the ground, its middle at z; what the wing hides of it is not drawn. Behind it the wheel's own dark housing."""
    grip = stuff('#1f2024', '#2a2c31')
    for y0, y1, r in ((0, 1, 3), (1, 2, 5), (2, 4, 6), (4, 10, 7), (10, 12, 6), (12, 13, 5)):
        box(-19, y0, z - r, -16.5, y1, z + r, grip, both=True, east=None, west=('wheel', z - 7, 0), up=grip if y1 > 9 else None, down=stuff('#17181b') if 0 < y0 < 7 else None)
    dark = stuff(DARK)
    box(-16.5, 0, z - 10, -16, 14, z + 10, both=True, west=dark)
    box(-20, 1, z - 9, -16, 14, z - 8, both=True, south=dark); box(-20, 1, z + 8, -16, 14, z + 9, both=True, north=dark)


def nose():
    chrome = stuff(CHROME_L, CHROME_H, CHROME_S)
    box(-18, 3, -44, 34, 14, -43, 'front', only=('north', 'east', 'west'), east=stuff(PAINT_S), west=stuff(PAINT_L))
    box(-20, 3, -43, -18, 15, -20, 'flank', both=True, only=('north', 'west', 'up'), north='front', up='top')
    # The bonnet and the lip of its front edge; the scuttle behind it, with the wipers at rest.
    box(-18, 14, -45, 34, 16, -43, 'front', only=('north', 'east', 'west', 'up'), up='top', east=stuff(PAINT_L, PAINT_H), west=stuff(PAINT_L, PAINT_H))
    box(-19, 15, -43, 35, 16, -17, 'flank', only=('north', 'east', 'west', 'up'), north='front', up='top')
    box(-20, 3, -20, -18, 15, -16, 'flank', both=True, only=('west', 'up'), up='top')
    black = stuff(RUBBER)
    for x, of in ((-13, 'bonnet_left'), (4, 'bonnet')):
        box(x, 16, -18, x + 13, 16.5, -17.5, black, of=of); box(x, 16, -19, x + 1, 17, -18, stuff(RUBBER_L), of=of)
    # Grille, lamps, bumper, plate.
    box(-4, 7, -44.5, 20, 13, -44, stuff(CHROME_L), north='grille', down=stuff(CHROME_S))
    for y0, y1, x0, x1 in ((6, 7, -12, -8), (7, 8, -13, -7), (8, 12, -14, -6), (12, 13, -13, -7), (13, 14, -12, -8)):
        box(x0, y0, -45, x1, y1, -44, stuff(CHROME), both=True, north='lamp', up=stuff(CHROME_L), down=stuff(CHROME))
    box(-19, 3, -47, 35, 6, -45, 'bumper', up=stuff(CHROME_L, None, CHROME_S), south=None, east=stuff(CHROME_L, CHROME_H, CHROME_D), west=stuff(CHROME_L, CHROME_H, CHROME_D))
    box(-20, 3, -46, -19, 6, -43, both=True, only=('north', 'west', 'up'), north='bumper', west=stuff(CHROME, CHROME_H, CHROME_D), up=stuff(CHROME_L))
    box(-19, 3, -45, -18, 6, -43, both=True, only=('up',), up=stuff(CHROME_L))
    box(-3, 2, -48, -1, 7, -46.5, chrome, both=True, north=stuff(RUBBER_L, CHROME_H, CHROME_S), down=stuff(CHROME_D))
    box(2, 3, -47.5, 14, 6, -47, stuff('#c3c3b9'), north='plate', south=None)
    wheel(-28)
    # The aerial, on the passenger's wing alone.
    box(33, 16, -22, 34, 17, -21, stuff(RUBBER_L), of='wing_right'); box(33.25, 17, -21.75, 33.75, 32, -21.25, stuff(CHROME, None, None, CHROME_L), of='wing_right', spin=('x', 22.5, 33.5, 17, -21.5))


def cabin():
    """The flanks between the wheels: the sill, and the door over it. Where the door stands open the sill has a tread, and the frame it shuts in shows."""
    GROUP[0] = 'shut'
    box(-20, 3, -16, -16, 4, 16, 'flank', both=True, only=('west',))
    GROUP[0] = 'open'
    box(-20, 3, -16, -16, 4, 16, 'flank', both=True, only=('west', 'east', 'up'), up='tread', east='lining')
    GROUP[0] = 'sill'
    box(-18, 0, -16, -16, 3, 16, both=True, only=('west', 'east'), west=stuff(DARK), east='lining')
    GROUP[0] = 'body'
    box(-20, 3, -17, -16, 15, -16, both=True, only=('south',), south='edge'); box(-19, 15, -17, -16, 16, -16, both=True, only=('south',), south='edge')
    GROUP[0] = 'door'
    box(-20, 4, -16, -16, 15, 16, 'flank', both=True, up='top', north='edge', south='edge', east='lining', down=stuff(PAINT_D))
    box(-19, 15, -16, -16, 16, 16, 'flank', both=True, up='top', north='edge', south='edge', east='lining')
    # Inside: an arm rest one pulls the door shut by, the lever that opens it, the winder.
    pad = stuff(TRIM_L, TRIM_H, TRIM_D)
    box(-16, 9, -3, -14, 11, 9, pad, both=True, of='door_front_left', down=stuff(TRIM_D), west=None)
    box(-16, 12, -12, -15, 13, -8, stuff(CHROME_L, CHROME_H, CHROME_S), both=True, of='door_front_left', down=stuff(CHROME_D), west=None)
    box(-16, 8, -10, -15, 10, -8, stuff(CHROME, CHROME_H, CHROME_D), both=True, of='door_front_left', down=stuff(CHROME_D), west=None)
    box(-15.5, 6, -9.5, -15, 8, -8.5, stuff(CHROME_L), both=True, of='door_front_left', west=None)
    box(-15.5, 5, -10, -14, 6, -8, stuff(RUBBER_L), both=True, of='door_front_left', down=stuff(RUBBER_D))
    GROUP[0] = 'body'


def tank_cap(w, h):
    return art("""
        hcs
        cks
        sss""", {'h': CHROME_H, 'c': CHROME_L, 's': CHROME_S, 'k': CHROME_D}).crop((0, 0, w, h))


def tail():
    chrome = stuff(CHROME_L, CHROME_H, CHROME_S)
    box(-20, 3, 16, -19, 15, 42, 'flank', both=True, only=('north', 'west', 'up', 'south'), up='top', north='edge', south='rear')
    box(-19, 3, 16, -16, 16, 18, 'edge', both=True, only=('north',))
    box(-19, 15, 16, -16, 16, 42, 'flank', both=True, only=('west',)); box(-19, 15, 16, -16, 16, 43, both=True, only=('up',), up='top')
    box(-19, 3, 42, 35, 16, 43, 'rear', only=('south', 'east', 'west'), east=stuff(PAINT_S, PAINT_H), west=stuff(PAINT_S, PAINT_H))
    # The cap of the tank, on the right side alone.
    box(36, 10, 37, 36.4, 13, 40, stuff(CHROME_L, CHROME_H, CHROME_S), west=None, down=stuff(CHROME_S), east=tank_cap)
    box(-19, 3, 43, 35, 6, 45, 'bumper', up=stuff(CHROME_L, CHROME_S), north=None, east=stuff(CHROME_L, CHROME_H, CHROME_D), west=stuff(CHROME_L, CHROME_H, CHROME_D))
    box(-20, 3, 42, -19, 6, 44, both=True, only=('south', 'west', 'up'), south='bumper', west=stuff(CHROME, CHROME_H, CHROME_D), up=stuff(CHROME_L))
    box(-17, 7, 43, -11, 13, 43.5, chrome, both=True, south='tail', north=None, down=stuff(CHROME_S))
    box(1, 7, 43, 15, 10, 43.5, stuff('#b29331'), south='plate_back', north=None)
    box(3, 10, 43, 13, 11, 44, chrome, north=None, down=stuff(CHROME_S))
    box(22, 1, 41, 24, 3, 45.5, stuff('#4c4a49', '#5e5b58'), south=stuff('#1a1a1c', '#5e5b58'), down=stuff('#3a3837'), north=None)
    wheel(26)


# ------------------------------------------------------------------------------------------------ the glass and the roof
def pane_plans():
    """Glass is a few pale strokes on nothing: up to the right as light falls through a window, longer in the big panes."""
    p = plan('screen', -16, 16, 32, 32)
    p.fill(-16, 16, 32, 17, RUBBER).fill(-16, 31, 32, 32, RUBBER).fill(-16, 17, -15, 31, RUBBER).fill(31, 17, 32, 31, RUBBER).fill(-15, 31, 31, 32, RUBBER_L)
    strokes(p, (24, 29, 5), (4, 28, 6), (7, 28, 3), (-8, 29, 4))
    p = plan('screen_back', -16, 16, 32, 32)
    p.fill(-15, 17, 31, 18, RUBBER).fill(-15, 30, 31, 31, RUBBER_L).fill(-15, 18, -14, 30, RUBBER).fill(30, 18, 31, 30, RUBBER)
    strokes(p, (-9, 28, 5), (13, 28, 6), (16, 28, 4), (26, 27, 3))
    p = plan('side_glass', -48, 16, 48, 32).fill(18, 17, 19, 31, RUBBER_L).fill(36, 17, 37, 31, RUBBER)
    strokes(p, (-11, 29, 3), (0, 29, 6), (3, 29, 4), (25, 29, 5), (28, 29, 3))


def strokes(p, *at):
    """Each from its upper end down to the left, two long and one across, the last pixel fainter."""
    for x, y, n in at:
        for k in range(n):
            p.fill(x - k, y - k, x - k + 1, y - k + 1, GLINT if k < n - 1 else GLINT_S)


def glass():
    frame = stuff(RUBBER, RUBBER_L)
    box(-18, 16, -18, -16, 32, -16, 'flank', both=True, north='front', south='edge', east=stuff(TRIM))
    box(-16, 16, -16.5, 32, 32, -16.5, 'screen', only=('north', 'south'))
    # The driver's window: a frame that goes with the door, a bar where the small pane in front of it begins, and the glass.
    GROUP[0] = 'door'
    side = {'west': 'flank', 'east': 'lining', 'north': frame, 'south': frame}
    box(-18, 16, -16, -16, 17, 16, **side, both=True, up=frame)
    box(-18, 31, -16, -16, 32, 16, **side, both=True, up=frame, down=frame)
    for z0, z1 in ((-16, -15), (-9, -8), (15, 16)):
        box(-18, 17, z0, -16, 31, z1, **side, both=True)
    box(-17, 17, -15, -17, 31, -9, 'side_glass', both=True, only=('west', 'east')); box(-17, 17, -8, -17, 31, 15, 'side_glass', both=True, only=('west', 'east'))
    # A bright mirror on the door.
    chrome = stuff(CHROME_L, CHROME_H, CHROME_S)
    box(-20, 17, -12, -18, 18, -11, chrome, both=True, of='glass_front_left', down=stuff(CHROME_D), east=None)
    box(-23, 18, -12, -19, 21, -11, chrome, both=True, of='glass_front_left', down=stuff(CHROME_D), south=glass_of_mirror)
    GROUP[0] = 'body'
    # The post the door shuts against, the window beside the bench, the broad pillar at the back.
    box(-18, 16, 16, -16, 32, 18, 'flank', both=True, east='lining', north='edge', south=stuff(PAINT_S))
    box(-18, 16, 18, -16, 17, 37, 'flank', both=True, only=('west', 'east', 'up'), up=frame, east='lining')
    box(-18, 31, 18, -16, 32, 37, 'flank', both=True, only=('west', 'east', 'down'), down=frame, east='lining')
    box(-17, 17, 18, -17, 31, 37, 'side_glass', both=True, only=('west', 'east'))
    box(-18, 16, 37, -16, 32, 43, 'flank', both=True, east='lining', north=stuff(TRIM), south='rear')
    # The screen in the hatch.
    box(-16, 16, 42, 32, 17, 43, only=('south', 'up', 'north'), south='rear', up=frame, north=stuff(TRIM))
    box(-16, 31, 42, 32, 32, 43, only=('south', 'down', 'north'), south='rear', down=frame, north=stuff(TRIM))
    box(-16, 17, 42, -15, 31, 43, both=True, only=('south', 'east', 'north'), south='rear', east=frame, north=stuff(TRIM))
    box(-15, 17, 42.5, 31, 31, 42.5, 'screen_back', only=('north', 'south'))


def glass_of_mirror(w, h):
    return art("""
        cccc
        cgbs
        cccs""", {'c': CHROME_L, 'g': '#dbe7ea', 'b': '#8fa3ad', 's': '#74868f'}).crop((0, 0, w, h))


def roof():
    """Three steps, so that its edge is round: the gutter, the bend, the flat top. Its front reaches no farther than the screen."""
    steps = ((-19, -18, 35, 44), (-18, -17, 34, 43), (-17, -17, 33, 42))
    for y, (x0, z0, x1, z1) in enumerate(steps, 32):
        box(x0, y, z0, x1, y + 1, z1, 'flank', north='front', south='rear', up='roof' if y == 34 else None, down='under' if y == 32 else None)
        if y < 34:
            # Of a lower step only the ledge before the next one shows.
            X0, Z0, X1, Z1 = steps[y - 31]
            box(x0, y, z0, X0, y + 1, z1, both=True, only=('up',), up='roof'); box(X0, y, z0, X1, y + 1, Z0, only=('up',), up='roof'); box(X0, y, Z1, X1, y + 1, z1, only=('up',), up='roof')
    # Under it, before the front seats: two sun visors folded away, and the driving mirror between them.
    visor = stuff(LINING_L, LINING_L, LINING_D)
    box(1, 31, -15, 15, 32, -9, visor, of='roof_front', down=stuff(LINING_D, LINING_L, tone(LINING_D, -12)), up=None)
    box(7, 29, -15.5, 9, 32, -14.5, stuff(TRIM_L), of='roof_front_mirror', up=None)
    box(3, 26, -15, 13, 29, -14, stuff(TRIM, TRIM_L, TRIM_D), of='roof_front_mirror', down=stuff(TRIM_D), south=mirror_glass)
    box(4, 31, 5, 12, 32, 11, stuff(CHROME, CHROME, CHROME_S), of='roof_lamp', up=None, down=lamp_glass)


def mirror_glass(w, h):
    return art("""
        kkkkkkkkkk
        kabbbbbcck
        kkkkkkkkkk""", {'k': TRIM_L, 'a': '#b9cbd0', 'b': '#8fa3ab', 'c': '#75888f'}).crop((0, 0, w, h))


def lamp_glass(w, h):
    """The small lamp in the roof, unlit: milky ribs in a bright rim, a switch at its end."""
    return art("""
        cccccccc
        cwvwvwkc
        cwvwvwkc
        cwvwvwkc
        cwvwvwcc
        ssssssss""", {'c': CHROME_L, 's': CHROME_S, 'w': '#d8d5c9', 'v': '#c4c0b2', 'k': RUBBER_L}).crop((0, 0, w, h))


# ------------------------------------------------------------------------------------------------ the cabin
def inside_plans():
    # The doors and the sides from within: a padded top, a bright strip, pleated cloth, a pocket; over it the window's frame.
    p = plan('lining', -16, 0, 48, 36, CLOTH)
    p.fill(-16, 15, 48, 16, PAINT_L).fill(-16, 14, 48, 15, PAINT).fill(-16, 13, 48, 14, CHROME_L)
    for z in range(-14, 48, 4):
        p.fill(z, 8, z + 1, 13, CLOTH_D).fill(z + 1, 8, z + 2, 13, CLOTH_L)
    p.fill(-16, 7, 48, 8, PIPE).fill(-16, 4, 48, 7, CLOTH_D).fill(-16, 0, 48, 4, CARPET_D).fill(-16, 3, 48, 4, TRIM_L)
    p.fill(-6, 6, 11, 7, TRIM_H).fill(-6, 4, 11, 6, TRIM_D)
    p.fill(-16, 16, 48, 36, TRIM).fill(-16, 16, 48, 17, RUBBER_L).fill(-16, 31, 48, 32, RUBBER)
    # The edges of a door and what it shuts against: paint, the black seal toward the inside, hinges and a lock.
    p = plan('edge', -20, 0, 36, 36, PAINT_S)
    p.fill(-20, 0, 36, 5, PAINT_D).fill(-20, 5, -19, 16, PAINT_L).fill(-17, 4, -16, 32, RUBBER).fill(32, 4, 33, 32, RUBBER).fill(35, 5, 36, 16, PAINT_L)
    for x in (-19, 33):
        p.fill(x, 11, x + 2, 13, CHROME_S).fill(x, 6, x + 2, 8, CHROME_S).fill(x, 12, x + 2, 13, CHROME_L).fill(x, 7, x + 2, 8, CHROME_L)
    p = plan('tread', -20, -20, 36, 48, CHROME)
    p.fill(-20, -20, -19, 48, PAINT_S).fill(35, -20, 36, 48, PAINT_S).fill(-17, -20, -16, 48, RUBBER).fill(32, -20, 33, 48, RUBBER)
    for z in range(-15, 16, 3):
        p.fill(-19, z, -17, z + 1, CHROME_S).fill(33, z, 35, z + 1, CHROME_S)
    # The dashboard from the seats: the shelf's padded lip, and what is under it.
    p = plan('dash', -16, 0, 32, 28, TRIM_D)
    p.fill(-16, 15, 32, 16, TRIM_H).fill(-16, 14, 32, 15, TRIM_L).fill(-16, 0, 32, 5, CARPET_D)
    # The console: two square vents, a slide for the heater, the ash tray, a kick plate of carpet.
    p.fill(2, 0, 14, 14, TRIM).fill(2, 0, 3, 14, TRIM_L).fill(2, 0, 14, 3, CARPET)
    p.art("""
        kkkkkkkkkk
        kabakkabak
        kbabkkbabk
        kkkkkkkkkk
        TTTTTTTTTT
        rrrrrwwbbb
        kkkkkkkkkk
        TTTTTTTTTT
        chhhhhhhhs
        cmmmkkmmms
        cmmmmmmmms""", {'k': RUBBER_D, 'a': TRIM_H, 'b': '#6d747f', 'T': TRIM, 'r': '#9c4a3c', 'w': CHROME_L, 'c': CHROME_S, 'h': CHROME, 'm': TRIM_L, 's': RUBBER_D}, 3, 13)
    PLANS['dash'].art("bbb", {'b': '#54779a'}, 10, 8)
    # The glove box: a lid with a bright edge, a round lock, a small crease where a knee has been.
    p = plan('glove', 17, 6, 31, 14, TRIM_L)
    p.fill(17, 13, 31, 14, RUBBER_D).fill(18, 12, 30, 13, TRIM_H).fill(17, 6, 18, 13, TRIM).fill(30, 6, 31, 13, TRIM).fill(17, 6, 31, 7, TRIM_D)
    p.fill(18, 9, 30, 10, CHROME_S)
    p.art("""
        cc
        cs""", {'c': CHROME_H, 's': CHROME_S}, 23, 11)
    # The shelf from above: a mat with a low rim, the slots that keep the screen clear.
    p = plan('shelf', -16, -17, 32, 0, TRIM)
    p.fill(-16, -4, 32, 0, TRIM_L).fill(-16, -3, 32, 0, TRIM_H)
    for x in range(-14, 31, 5):
        p.fill(x, -15, x + 4, -14, RUBBER_D)
    # The dials before the driver, lit from within: how fast, and beside it how much is left in the tank.
    plan('dials', -15, 17, -1, 24).art("""
        ..rrr....rrr..
        .rktkr..rkkkr.
        rtkkNtrrkkNkkr
        rkkNkkrrkkNkkr
        rtkkktrrtkNktr
        .rkkkr..rkkkr.
        ..rrr....rrr..""", {'r': '#7d8488', 'k': '#25221f', 't': '#f2deae', 'N': '#f08a4c'}, -15, 23)
    # The bench: ribbed like the front seats, piped, two places wide, the middle a little worn.
    p = plan('bench', -16, 0, 32, 28, CLOTH)
    for x in range(-11, 27):
        if x < 3 or x > 12:
            p.fill(x, 0, x + 1, 28, CLOTH_L if x % 2 else CLOTH)
    for x in (-12, 3, 12, 27):
        p.fill(x, 0, x + 1, 28, PIPE)
    p.fill(-16, 20, 32, 21, CLOTH_L).fill(-16, 14, 32, 15, CLOTH_D).fill(-16, 0, 32, 4, CLOTH_D).fill(-16, 9, 32, 10, CLOTH_D)
    p = plan('seat', -16, 16, 32, 32, CLOTH)
    for x in range(-11, 27):
        if x < 3 or x > 12:
            p.fill(x, 16, x + 1, 32, CLOTH_L if x % 2 else CLOTH)
    for x in (-12, 3, 12, 27):
        p.fill(x, 16, x + 1, 32, PIPE)
    p.fill(-16, 18, 32, 19, CLOTH_L).dots(WORN, (-6, 21), (-4, 22), (-4, 21), (19, 20), (20, 20), (20, 21))
    p = plan('ledge', -16, 30, 32, 44, TRIM)
    p.fill(-16, 30, 32, 32, TRIM_L).fill(-16, 41, 32, 42, TRIM_D)
    for x0 in (-13, 19):
        p.fill(x0, 34, x0 + 10, 39, TRIM_D)
        for x in range(x0 + 1, x0 + 9, 2):
            p.fill(x, 35, x + 1, 38, TRIM_L)


def inside():
    """What a reader sees who sits in the passenger's seat."""
    dark = stuff(TRIM_D)
    # The wall before the feet, and the shelf over it from door to door; the right third belongs to the bonnet, for a shopping bag has the foot well.
    box(-16, 0, -17, 32, 14, -16, only=('south',), south='dash')
    # Whoever stoops to look under the bumpers sees dark metal, not the carpet.
    box(-16, 0, -16.5, 32, 4, -16.5, only=('north',), north=stuff(DARK)); box(-16, 0, 31.5, 32, 4, 31.5, only=('south',), south=stuff(DARK))
    for x, of in ((-16, 'pedals'), (0, 'console'), (16, 'bonnet_right')):
        box(x, 14, -16, x + 16, 16, -3, of=of, only=('south', 'up', 'down') + (('east',) if x == 16 else ()), south='dash', up='shelf', down=dark, east=stuff(TRIM_L, TRIM_H))
    box(17, 6, -16, 31, 14, -6, stuff(TRIM), of='bonnet_right', south='glove', up=None, north=None, down=dark)
    # The console between the foot wells: it holds the radio up, and a gear stick stands before it.
    box(2, 0, -16, 14, 14, -4, stuff(TRIM, None, CARPET_D), of='console', south='dash', up=None, north=None)
    box(1, 14, -3, 15, 16, -1, of='console', south=stuff(TRIM_L, TRIM_H), up=stuff(TRIM_H, TRIM_L), down=dark, east=stuff(TRIM_L, TRIM_H), west=stuff(TRIM_L, TRIM_H))
    box(5, 0, -2, 11, 2, 2, stuff(RUBBER, RUBBER_L), of='console')
    box(7, 2, -1, 9, 4, 1, stuff(RUBBER_L, RUBBER_L, RUBBER), of='console'); box(7.5, 4, -.5, 8.5, 9, .5, stuff(CHROME, None, None, CHROME_L), of='console')
    box(7, 9, -1, 9, 11, 1, stuff(RUBBER, '#5a5e68'), of='console', down=stuff(RUBBER_D))
    # Before the driver: two dials under a hood, the column the wheel sits on, three pedals.
    box(-16, 16, -14, 0, 24, -11, stuff(TRIM, TRIM_L, TRIM_D), of='pedals', up=None, south=stuff(RUBBER_D)); box(-15, 16, -16, -1, 19, -14, stuff(TRIM, TRIM_L), of='pedals', south=None)
    box(-15, 17, -10.9, -1, 24, -10.9, of='pedals', only=('south',), south='dials', glow=11)
    box(-16, 24, -14, 0, 25, -9, stuff(TRIM_L, TRIM_H, TRIM), of='pedals', down=dark)
    for x in (-16, -1):
        box(x, 16, -11, x + 1, 24, -10, stuff(TRIM, TRIM_L), of='pedals', up=None)
    box(-10, 16, -11, -6, 18.5, -6.5, stuff(TRIM_L, TRIM_H, TRIM), of='pedals')
    box(-9, 0, -10, -7, 14, -8, stuff(RUBBER, None, None, RUBBER_L), of='pedals', up=None)
    for x in (-14, -6, -3):
        w = 3 if x > -14 and x < -3 else 2
        box(x, 2, -12, x + w, 5, -11, stuff(RUBBER_L, '#5a5e68', RUBBER), of='pedals', down=dark)
        box(x + w / 2 - .5, 5, -13, x + w / 2 + .5, 14, -12, stuff(CHROME_D, None, None, CHROME_S), of='pedals', up=None)
    # The bench behind, and the ledge under the rear screen with a rug folded on it.
    box(-16, 0, 20, 32, 3, 28, only=('north',), north=dark)
    box(-16, 3, 18, 32, 9, 28, only=('north', 'up'), north='bench', up='seat')
    for x, of, end in ((-16, 'rear_seat_left', 'west'), (0, 'rear_seat', None), (16, 'rear_seat_right', 'east')):
        box(x, 9, 27, x + 16, 21, 31, of=of, only=('north', 'up', 'south') + ((end,) if end else ()), north='bench', up='bench_top', south=stuff(TRIM), **({end: stuff(CLOTH_D, CLOTH)} if end else {}))
    box(-16, 15, 31, 32, 16, 42, only=('up',), up='ledge')
    box(-19, 4, 16, -16, 16, 42, both=True, only=('east',), east='lining')
    box(-12, 16, 33, 3, 18, 40, 'rug', of='boot_left', down=None, up='rug_top')
    box(-12, 18, 34, 3, 19, 40, 'rug', of='boot_left', down=None, up='rug_top')


def rug_plans():
    """The rug's red and brown checks with a thin pale line, one weave over its top and its sides; and the upper edge of the bench before it."""
    p, q, t = plan('rug', -16, 14, 48, 22), plan('rug_top', -16, 30, 8, 44), plan('bench_top', -16, 26, 32, 32, CLOTH_L)
    for x in (-12, 3, 12, 27):
        t.fill(x, 26, x + 1, 32, PIPE)
    t.fill(-16, 30, 32, 32, CLOTH)

    def weave(a, b):
        across, down = a % 6, b % 6
        if across == 1 or down == 1:
            return '#c9b98a' if across == 1 and down == 1 else '#a78d62'
        return '#5b2322' if across > 3 and down > 3 else '#8c3230' if across < 4 and down < 4 else '#6b3a2f'
    for a in range(-16, 48):
        for b in range(14, 22):
            p.px[a, b] = shade(weave(a, b), 0)
    for a in range(-16, 8):
        for b in range(30, 44):
            q.px[a, b] = shade(weave(a, b), 0)


# ------------------------------------------------------------------------------------------------ the floor, a block thick
def floor():
    """Carpet with a ribbed mat on it, its rim standing a little lighter; dark metal round it and beneath."""
    top = Image.new('RGBA', (16, 16), shade(CARPET, 0))
    for x, y in ((0, 5), (15, 11), (6, 0), (12, 15), (0, 13), (3, 15), (15, 2)):
        top.putpixel((x, y), shade(CARPET_L, -4))
    for x in range(2, 14):
        for y in range(2, 14):
            top.putpixel((x, y), shade('#363940' if x == 2 or y == 2 else '#1d1f23' if x == 13 or y == 13 else '#2d3036' if y % 2 == 0 and 3 < x < 12 else RUBBER, 0))
    side = stuff('#24272c', '#2e3238', '#1b1d21')
    boxes = [Box((0, -16, 0), (16, 0, 16), {'up': lambda w, h: top, 'down': stuff('#1b1d21'), **{f: side for f in ('north', 'south', 'east', 'west')}})]
    give('floor', 'floor', boxes, (0, -1, 0))


# ------------------------------------------------------------------------------------------------ the tractor
TRED, TRED_L, TRED_H, TRED_D, TRED_S = '#a8302a', '#c4453a', '#da6a58', '#7c2222', '#5b1a1c'
IRON, IRON_L, IRON_D = '#3b3e42', '#53575c', '#25272a'
TIRE, TIRE_L, TIRE_D = '#26272a', '#383a3f', '#161719'
HUB, HUB_L, HUB_D = '#d0c39a', '#e6dcb8', '#a3966f'


def round_rows(d):
    """A circle d across cut into bands of equal width: (from, to, half the width)."""
    half = [max(1, round(math.sqrt(max(0, (d / 2) ** 2 - (y + .5 - d / 2) ** 2)))) for y in range(d)]; out = []
    for y in range(d):
        if out and out[-1][2] == half[y]:
            out[-1][1] = y + 1
        else:
            out.append([y, y + 1, half[y]])
    return out


def tractor():
    """It goes by in the drizzle on the far side of the lay-by: its outline has to do the work. Tall ribbed wheels behind, small ones before, a long bonnet with a
    pipe standing on it, a cab under a flat roof, a beacon. The cab's glass is dark: nobody is seen in it."""
    BOXES.clear()
    # The two wheels of a side, seen from the side.
    big = plan('big', 9, 0, 31, 22); small = plan('small', -14, 0, -2, 12)
    for p, z, d, rim, dish, cap in ((big, 20, 22, 6.4, 4.9, 1.9), (small, -8, 12, 3.3, 2.3, .8)):
        r = d / 2
        for a in range(p.a0, p.a1):
            for b in range(0, d):
                x, y = a + .5 - z, b + .5 - r; at = math.hypot(x, y); turn = math.degrees(math.atan2(y, x)) % 360
                # The rim stands out and the disc in it lies deep: so the light falls on the upper left of the one and on the lower right of the other.
                if at <= cap:
                    c = IRON_L if y - x > .5 else IRON
                elif at <= dish:
                    c = HUB if x - y > dish * .35 else HUB_D
                elif at <= rim:
                    c = HUB if x - y > rim * .4 else HUB_L
                elif at <= rim + 1:
                    c = TIRE_D
                elif at > r - (2.6 if d > 12 else 1.4):
                    c = TIRE_L if int(turn / (15 if d > 12 else 30)) % 2 else TIRE_D
                else:
                    c = TIRE_L if y - x > r * .75 else TIRE
                p.fill(a, b, a + 1, b + 1, c)
        for k in range(6 if d > 12 else 0):
            x, y = 3.5 * math.cos(math.radians(k * 60 + 15)), 3.5 * math.sin(math.radians(k * 60 + 15)); p.dots(IRON_D, (math.floor(z + x), math.floor(r + y)))

    def tread(w, h):
        im = Image.new('RGBA', (w, h), shade(TIRE_D, 0))
        for y in range(h):
            for x in range(w):
                if (y + min(x, w - 1 - x)) % 3 == 0:
                    im.putpixel((x, y), shade(TIRE_L, 0))
        return im
    for y0, y1, r in round_rows(22):
        box(-5, y0, 20 - r, 1, y1, 20 + r, tread, both=True, west='big', east=stuff(TIRE_D), up=tread if y0 > 10 else None, down=tread if 0 < y0 and y1 < 12 else None)
    for y0, y1, r in round_rows(12):
        box(-3, y0, -8 - r, 1, y1, -8 + r, tread, both=True, west='small', east=stuff(TIRE_D), up=tread if y0 > 5 else None, down=tread if 0 < y0 and y1 < 7 else None)
    red, iron = stuff(TRED, TRED_L, TRED_D), stuff(IRON, IRON_L, IRON_D)
    box(1, 5, -9, 15, 7, -7, iron, down=stuff(IRON_D)); box(5, 7, -14, 11, 12, 9, iron, down=stuff(IRON_D))
    # The bonnet: a pale band along it, a dark louver, the grille with a lamp to either side.
    p = plan('hood', -16, 12, 9, 21, TRED)
    p.fill(-16, 20, 9, 21, TRED_H).fill(-16, 19, 9, 20, TRED_L).fill(-16, 12, 9, 13, TRED_D).fill(-15, 16, 8, 17, HUB_L)
    for z in range(-11, 3, 2):
        p.fill(z, 13, z + 1, 16, TRED_S)
    p = plan('face', 4, 12, 12, 21, TRED)
    p.fill(4, 20, 12, 21, TRED_H).fill(5, 13, 11, 19, IRON_D)
    for y in (14, 16, 18):
        p.fill(5, y, 11, y + 1, IRON_L)
    p.fill(7, 13, 9, 19, TRED)
    box(4, 12, -16, 12, 20, 9, 'hood', north='face', up=stuff(TRED_L), down=stuff(TRED_S), south=None)
    box(5, 20, -15, 11, 21, 9, 'hood', north=stuff(TRED_L), up=stuff(TRED_H), south=None)
    for x in (2, 12):
        box(x, 14, -14, x + 2, 17, -12, stuff(IRON, IRON_L), down=stuff(IRON_D)); box(x, 14, -15, x + 2, 17, -14, stuff('#ffeec0', '#fffbe6', '#f3d99a'), south=None, down=stuff('#f3d99a'), glow=15)
    # The pipe, a cap flapped half open at its end; the box for the clean air beside it.
    box(9, 21, -6, 11, 24, -4, stuff(IRON, IRON_L, IRON_D)); box(9.5, 24, -5.5, 10.5, 31, -4.5, stuff('#6b6460', '#8a817b', None, '#8a817b')); box(9, 26, -6, 11, 29, -4, stuff(IRON, IRON_L, IRON_D), down=stuff(IRON_D))
    box(5.5, 21, -10, 8.5, 23, -7, stuff(IRON, IRON_L, IRON_D))
    # Tank, step, the wings over the wheels.
    box(1, 6, 1, 4, 12, 8, red, both=True, down=stuff(TRED_S)); box(1, 3, 3, 4, 4, 7, iron, both=True, down=stuff(IRON_D)); box(2, 4, 4, 3, 6, 5, iron, both=True, up=None)
    box(-4, 22, 13, 2, 23, 28, stuff(TRED, TRED_L), both=True, up=stuff(TRED_L, TRED_H), down=stuff(TRED_S))
    box(-4, 18, 10, 2, 22, 11, stuff(TRED, TRED_L, TRED_D), both=True, down=stuff(TRED_S)); box(-4, 21, 11, 2, 22, 13, stuff(TRED, TRED_L), both=True, down=stuff(TRED_S))
    box(-4, 21, 28, 2, 22, 30, stuff(TRED, TRED_L), both=True, down=stuff(TRED_S)); box(-4, 17, 30, 2, 21, 31, red, both=True, down=stuff(TRED_S))
    box(-4, 18, 31, -1, 20, 32, stuff('#f2503c', '#ff8a70'), both=True, glow=12, north=None, down=stuff('#c93a2c'))
    box(-4.3, 19, 10.5, -4, 21, 12.5, stuff('#ffb03a', '#ffd27a'), both=True, glow=12, east=None)
    # The cab: dark glass between posts, a flat pale roof, the beacon, a drawbar behind.
    p = plan('cab', 9, 8, 27, 28, '#1c2730')
    p.fill(9, 8, 27, 14, TRED).fill(9, 13, 27, 14, TRED_L).fill(9, 8, 27, 9, TRED_D).fill(9, 14, 10, 28, IRON).fill(26, 14, 27, 28, IRON).fill(20, 14, 21, 28, IRON).fill(9, 27, 27, 28, IRON).fill(10, 14, 26, 15, IRON_D)
    strokes(p, (17, 25, 6), (19, 24, 4), (25, 25, 3)); p.fill(13, 15, 16, 19, '#121a20')
    p = plan('cab_end', 1, 8, 15, 28, '#1c2730')
    p.fill(1, 8, 15, 14, TRED).fill(1, 13, 15, 14, TRED_L).fill(1, 14, 2, 28, IRON).fill(14, 14, 15, 28, IRON).fill(1, 27, 15, 28, IRON).fill(2, 14, 14, 15, IRON_D); strokes(p, (7, 25, 5), (9, 25, 3), (13, 24, 3))
    box(2, 8, 9, 14, 28, 27, 'cab', both=False, north='cab_end', south='cab_end', down=stuff(IRON_D), up=None)
    box(1, 28, 7, 15, 29, 28, stuff('#b5ac93', '#cfc6ad'), down=stuff('#7d765f'), up=stuff('#d4cbb2', '#e4dcc4')); box(2, 29, 8, 14, 30, 27, stuff('#cfc6ad', '#e4dcc4'), up=stuff('#ddd4bb', '#e9e2cc'))
    box(6, 30, 20, 10, 30.5, 24, stuff(IRON_D)); box(6.5, 30.5, 20.5, 9.5, 32, 23.5, stuff('#ffb03a', '#ffd27a'), up=stuff('#ffd27a'), glow=15)
    for x in (2, 11):
        box(x, 26, 7, x + 3, 28, 8, stuff('#ffeec0', '#fffbe6'), south=None, glow=14)
    box(5, 5, 9, 11, 8, 28, iron, north=None, down=stuff(IRON_D)); box(4, 8, 27, 12, 12, 28, iron, north=None); box(7, 6, 28, 9, 8, 32, iron, north=None, down=stuff(IRON_D))
    give('tractor', 'tractor', list(BOXES))


# ------------------------------------------------------------------------------------------------ the pieces
def row(y, z, *kinds):
    return [(k, (x, y, z)) for x, k in zip(range(-2, 3), kinds) if k]


CELLS = [
    ('nose', row(0, -3, 'nose_left', 'nose_lamp_left', 'nose_grille', 'nose_lamp_right', 'nose_right') + row(0, -2, 'wing_left', 'bonnet_left', 'bonnet', 'bonnet_right', 'wing_right')),
    ('cabin', row(0, -1, 'door_front_left', 'pedals', 'console', None, 'door_front_right') + row(0, 0, 'door_left', None, None, None, 'door_right')
     + row(0, 1, 'side_left', 'rear_seat_left', 'rear_seat', 'rear_seat_right', 'side_right')),
    ('tail', row(0, 2, 'tail_left', 'boot_left', 'boot', 'boot_right', 'tail_right')),
    ('glass', row(1, -2, 'pillar_front_left', 'screen_left', 'screen', 'screen_right', 'pillar_front_right') + row(1, -1, 'glass_front_left', None, None, None, 'glass_front_right')
     + row(1, 0, 'glass_left', None, None, None, 'glass_right') + row(1, 1, 'glass_rear_left', None, None, None, 'glass_rear_right')
     + row(1, 2, 'pillar_rear_left', 'rear_screen_left', 'rear_screen', 'rear_screen_right', 'pillar_rear_right')),
    ('roof', row(2, -2, 'roof_front_left', None, 'roof_front', None, 'roof_front_right') + [('roof_front_mirror', (0, 2, -2))] + row(2, 0, 'roof_left', None, 'roof', None, 'roof_right')
     + [('roof_lamp', (0, 2, 0))] + row(2, 2, 'roof_back_left', None, 'roof_back', None, 'roof_back_right')),
]


def whole():
    """Every box of the car, both ways its passenger's side can be."""
    BOXES.clear(); PLANS.clear()
    for make in (outside_plans, pane_plans, inside_plans, rug_plans, nose, cabin, tail, glass, roof, inside):
        make()
    shut, ajar = ([e for e in BOXES if e.group in groups] for groups in (('body', 'sill', 'shut', 'door'), ('body', 'sill', 'open')))
    for e in shut:
        # The edges of a shut door face what it shuts against.
        if e.group == 'door':
            e.faces = {f: v for f, v in e.faces.items() if v != 'edge'}
    return shut, ajar


def nothing_lost(boxes):
    """A box that is no block's by name is drawn by the blocks it lies in: so there must be one wherever it reaches."""
    there = {cell for _, cells in CELLS for _, cell in cells} | {(x, 2, z) for x in range(-2, 3) for z in range(-2, 3)}
    for e in boxes:
        if not e.of:
            low, high = [math.floor(v / 16 + 1e-6) for v in e.lo], [max(math.floor(e.lo[i] / 16 + 1e-6), math.ceil(e.hi[i] / 16 - 1e-6) - 1) for i in range(3)]
            bare = [(x, y, z) for x in range(low[0], high[0] + 1) for y in range(low[1], high[1] + 1) for z in range(low[2], high[2] + 1) if (x, y, z) not in there]
            assert not bare, ('part of a box is in no block', e.lo, e.hi, bare)


def one(kind):
    """The boxes of one piece in its block's own measures, with their pictures: what is drawn on a window of this car needs the window (draw_staircase_road_and_camp.py)."""
    (cell, name), = [(cell, k) for _, cells in CELLS for k, cell in cells if k == kind]
    return [([e.lo[i] - 16 * cell[i] for i in range(3)], [e.hi[i] - 16 * cell[i] for i in range(3)], {f: im for f, (im, _, _) in e.pictures().items() if im.getchannel('A').getbbox()})
            for e in cut(whole()[0], cell, name)]


def pieces():
    shut, ajar = whole(); nothing_lost(shut)
    for name, size in (('nose', 128), ('cabin', 128), ('tail', 64), ('glass', 64), ('roof', 64), ('open', 64), ('floor', 32), ('tractor', 128)):
        sheet(name, size)
    for on, cells in CELLS:
        for kind, cell in cells:
            give(kind, on, cut(shut, cell, kind), cell)
    for kind, cell in (('sill_front_right', (2, 0, -1)), ('sill_right', (2, 0, 0))):
        give(kind, 'open', cut(ajar, cell, kind), cell)


def swung():
    """The passenger's door as it stands open."""
    whole(); BOXES.clear(); cabin(); glass(); door = [Swung(e) for e in BOXES if e.group == 'door' and e.lo[0] >= 8]
    for kind, y in (('door_open_low', 0), ('door_open_high', 1)):
        lo, hi = y * 16, y * 16 + 16; assert all(e.hi[1] <= 16 or e.lo[1] >= 16 for e in door)
        give(kind, 'open', [e for e in door if lo <= e.lo[1] < hi], (3, y, -1))


def states(kinds, models):
    variants, shown = {}, set()
    for kind in kinds:
        if kind in models:
            shown.add(kind)
            for facing, y in FACING_Y.items():
                variants[f'facing={facing},kind={kind}'] = {'model': NS + F.home + kind, **({'y': y} if y else {})}
    return variants, shown


if __name__ == '__main__':
    pieces(); swung(); floor(); tractor()
    F.write(__doc__, "Mara's car and the tractors", states)

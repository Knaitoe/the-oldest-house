"""0.4.843, the Barretts' house as a film set: the rooms' own surfaces and the family's things, at the game's own scale.

Everything here was cut from painted sheets that laid a hundred and more pixels along the side of every block, or was one whole picture
squeezed onto every face of every box, so that the floor, the counters and the lamps were four to eight times finer than the block beside
them. The owner: "when you come across textures like this, where the quality is out of whack with the rest of the mod/minecraft, please
revise them." This draws them again, a pixel of a picture to a pixel of the model, each face its own part of its sheet, and each thing in
the shape it has.

- the rooms: the wallpaper, the floorboards, the ceiling, the basement's tiles and its paneling, the stair, the landing's banister and
  the stair's rail (their boxes as they were, for a hand slides along them);
- the kitchen: the formica table on its legs, the rusty fitting under its edge, the chairs, the counters, the sink, the cooker;
- the meals: an empty plate, spaghetti with sauce and without, stew, sandwiches, soup, the roast, the potatoes;
- the girls' rooms: the beds in two halves, the drawing, the sequined hat, the jug, the old books, the cardboard playhouse and what is
  left of it, the desk's drawer and the metalwork in it, a rug;
- the ceiling lamps, lit and out, and the crew's old case and monitor.

A picture is drawn as the piece is seen from that side, and a box takes the part of it that lies where the box does. The files keep
their names. art/inventory/redrawn/ghosts_set.json records what each picture replaced. --check verifies everything; --sheet PATH
writes a contact sheet.
"""
import json
import math
import random
from PIL import Image
import redrawn
from redrawn import A, NS, Sheet, art, flat, part, tone
from draw_cold_room_art import shade

STATES = 'blockstates/ghosts_set.json'
TURN = {'north': 0, 'east': 90, 'south': 180, 'west': 270}
PICTURES, MODELS = {}, {}

WOOD, CREAM, SAGE, STEEL = '#9a693b', '#e2dbc4', '#94a18d', '#9aa1a7'


# ------------------------------------------------------------------------------------------------ what every piece is made with
def dot(im, x, y, c, k=0):
    if 0 <= x < im.width and 0 <= y < im.height:
        im.putpixel((x, y), shade(c, k))


def rect(im, x0, y0, x1, y1, c, k=0):
    """Both corners included."""
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            dot(im, x, y, c, k)


def timber(w, h, seed, base=WOOD, along='y', rim=True):
    """Wood: a few long streaks a shade apart along the grain; the edge toward the light a shade paler, the one away from it darker."""
    rnd = random.Random(seed); im = Image.new('RGBA', (w, h)); long, wide = (h, w) if along == 'y' else (w, h)
    for v in range(wide):
        u, last = 0, None
        while u < long:
            k = rnd.choice([t for t in (-9, 0, 0, 7) if t != last]); last = k; run = rnd.randint(3, 6)
            for i in range(u, min(long, u + run)):
                dot(im, *((v, i) if along == 'y' else (i, v)), base, k)
            u += run
    if rim and wide > 1:
        for i in range(long):
            for v, k in ((0, 13), (wide - 1, -17)):
                dot(im, *((v, i) if along == 'y' else (i, v)), base, k)
    return im


def worn(w, h, base, seed, share=.1, k=6):
    """A plain surface: one color, with short strokes a shade off it here and there."""
    rnd = random.Random(seed); im = Image.new('RGBA', (w, h), shade(base, 0))
    for _ in range(round(w * h * share / 2)):
        x, y, d = rnd.randrange(w), rnd.randrange(h), rnd.choice((-k, k))
        for i in range(rnd.randint(1, 3)):
            dot(im, (x + i) % w, y, base, d)
    return im


class Piece:
    """One thing: its sheet of pictures and the models made with it. The boxes are made last, once every picture has its place on the sheet."""
    def __init__(self, sheet, size=32):
        self.sheet = Sheet('block/ghosts_set/' + sheet, size); self.over, self.models = {}, []

    def put(self, _over=(0, 0, 0, 16, 16, 16), **pictures):
        """`_over` is what the pictures show, seen from their side: the whole block, or a part of it."""
        for k, im in pictures.items():
            self.sheet.put(k, im); self.over[k] = _over

    def seen(self, spec, lo, hi, face):
        """'@front' is a picture of the piece from that side; the box takes the part of it that lies where the box does."""
        if isinstance(spec, str) and spec.startswith('@'):
            x0, y0, z0, x1, y1, z1 = *lo, *hi; a0, b0, c0, a1, b1, c1 = self.over[spec[1:]]
            return (spec[1:], *{'north': (a1 - x1, b1 - y1), 'south': (x0 - a0, b1 - y1), 'west': (z0 - c0, b1 - y1), 'east': (c1 - z1, b1 - y1), 'up': (x0 - a0, z0 - c0), 'down': (x0 - a0, c1 - z1)}[face])
        return spec

    def box(self, x0, y0, z0, x1, y1, z1, all_=None, spin=None, light=None, **faces):
        """A face is a patch, '@' and a picture of the whole, '#' and one of the shared sixteen-pixel pictures, or None where nobody sees it."""
        def made():
            lo, hi = (x0, y0, z0), (x1, y1, z1); named = {f: self.seen(faces.get(f, all_), lo, hi, f) for f in redrawn.FACES}
            e = part(self.sheet, lo, hi, None, spin=spin, **{k: v for k, v in named.items() if v})
            if light:
                e['shade'] = False; e['neoforge_data'] = {'block_light': light, 'sky_light': 0}
            return e
        return made

    def model(self, name, boxes, particle, occlusion=True, render=None, **other):
        """`particle` tells whose colors fly when the piece is struck: its own sheet's, or, where it is None, the first of the shared pictures'."""
        self.models.append((name, boxes, particle, occlusion, render, other))

    def done(self):
        for name, boxes, particle, occlusion, render, other in self.models:
            assert name not in MODELS, name
            MODELS[name] = redrawn.model(self.sheet, [b() for b in boxes], particle, occlusion, render, **{k: v if ':' in v else NS + v for k, v in other.items()})
        PICTURES[self.sheet.name] = self.sheet.image()


def turn(axis, angle, x, y, z):
    return {'origin': [x, y, z], 'axis': axis, 'angle': angle}


# ------------------------------------------------------------------------------------------------ the rooms' own surfaces
def boards(seed, base, seam, across=None):
    """Four boards to a block. `across` gives a board its end joint, or None where it runs on; paneling has none at all."""
    rnd = random.Random(seed); im = Image.new('RGBA', (16, 16))
    for b, lift in enumerate((3, -3, 0, -6)):
        for v in range(3):
            u, last = 0, None
            while u < 16:
                k = rnd.choice([t for t in (-7, 0, 0, 6) if t != last]); last = k; run = rnd.randint(3, 7)
                for i in range(u, min(16, u + run)):
                    dot(im, i, b * 4 + v, base, lift + k)
                u += run
        for i in range(16):
            dot(im, i, b * 4 + 3, seam, 4 if i % 5 == b else 0)
        if across and across[b] is not None:
            for v in range(3):
                dot(im, across[b], b * 4 + v, seam, 12)
    return im


def tiles():
    """Two by two, each a shade from the next and lit along its upper left, the joint a pixel wide."""
    im = Image.new('RGBA', (16, 16)); base = '#8a9a80'; rnd = random.Random(84210)
    for n, k in enumerate((0, -5, -4, 2)):
        ox, oy = n % 2 * 8, n // 2 * 8
        for y in range(8):
            for x in range(8):
                joint = x == 7 or y == 7
                dot(im, ox + x, oy + y, '#626c59' if joint else base, 0 if joint else k + (9 if x == 0 or y == 0 else 0))
        for _ in range(3):
            dot(im, ox + rnd.randint(1, 5), oy + rnd.randint(1, 5), base, k - 6)
    return im


def wallpaper():
    ink = {'.': '#e2d9bd', ',': '#dcd2b4', 'p': '#c98b80', 'P': '#b06d66', 'g': '#8d9f78', 'G': '#74875f'}
    return art('''
        ....,.......,...
        ...pP.......,...
        ..pPp.......,...
        ...Pg.......,...
        ..g.Gg......,...
        ..gG.g......,...
        ...Gg.......,...
        ....G.......,...
        ....,.......,...
        ....,......Pp...
        ....,......pPp..
        ....,......gP...
        ....,.....gG.g..
        ....,.....g.Gg..
        ....,......gG...
        ....,.......G...''', ink)


def fleck(seed):
    """Formica: one green with single flecks a little paler and a little darker, spread evenly and none touching another, so that it runs on over any number of blocks, turned any way."""
    rnd = random.Random(seed); im = Image.new('RGBA', (16, 16), shade(SAGE, 0)); taken = []
    for n in range(26):
        spots = [(rnd.randrange(16), rnd.randrange(16)) for _ in range(40)]
        x, y = max(spots, key=lambda q: min((min(abs(q[0] - a), 16 - abs(q[0] - a)) ** 2 + min(abs(q[1] - b), 16 - abs(q[1] - b)) ** 2 for a, b in taken), default=99))
        taken.append((x, y)); dot(im, x, y, ('#a9b49f', '#828f7b', '#9faa96')[n % 3])
    return im


def rooms():
    """The five surfaces, each a whole block, and the formica the counters and the table share."""
    PICTURES['block/ghosts/floor'] = boards(84201, WOOD, '#6f4825', (10, None, 3, None))
    PICTURES['block/ghosts/panel'] = boards(84202, '#573a23', '#2b1b10').transpose(Image.Transpose.TRANSPOSE)
    PICTURES['block/ghosts/ceiling'] = worn(16, 16, '#e2d8c8', 84203, .16, 4)
    PICTURES['block/ghosts/tile'] = tiles()
    PICTURES['block/ghosts/wallpaper'] = wallpaper()
    PICTURES['block/ghosts/formica'] = fleck(84205)
    for name in ('floor', 'panel', 'ceiling', 'tile', 'wallpaper'):
        e = part(None, (0, 0, 0), (16, 16, 16), '#all', **({'up': '#end', 'down': '#end'} if name == 'wallpaper' else {}))
        for f in e['faces']:
            e['faces'][f]['cullface'] = f
        MODELS[name] = redrawn.model(None, [e], None, all=NS + 'block/ghosts/' + name, **({'end': NS + 'block/ghosts/ceiling'} if name == 'wallpaper' else {}))


# ------------------------------------------------------------------------------------------------ the kitchen
TOP = {'f': 'block/ghosts/formica'}


def table():
    p = Piece('table', 32)
    edge = Image.new('RGBA', (16, 1))
    for x in range(16):
        dot(edge, x, 0, STEEL, 16 if x % 8 in (1, 2, 3) else -14 if x % 8 == 7 else 0)
    under = worn(16, 16, '#a4875c', 84211, .3, 9)
    leg = timber(2, 14, 84212); rect(leg, 0, 13, 1, 13, '#b7a06a')
    dot(leg, 1, 13, '#b7a06a', -28)
    plate = Image.new('RGBA', (4, 4), shade(STEEL, -8))
    rect(plate, 3, 0, 3, 3, STEEL, -30); rect(plate, 0, 3, 3, 3, STEEL, -30); dot(plate, 3, 0, '#4d5358'); dot(plate, 0, 3, '#4d5358')
    p.put(edge=edge, under=under, leg=leg, foot=flat(2, 2, '#8d7a4e', 3, 0), plate=plate)
    top = [p.box(0, 15, 0, 16, 16, 16, 'edge', up='#f', down='under')]
    leg = [p.box(1, 14, 1, 5, 15, 5, 'plate', up=None), p.box(1, 0, 1, 3, 14, 3, 'leg', up=None, down='foot')]
    p.model('table', top, 'under', **TOP); p.model('table_leg', top + leg, 'under', **TOP)

    # The old fitting under the table's edge: an iron strap hung from two bolts and bent down, its lip torn and rusted through.
    iron, rust, deep = '#6d6a66', '#9a5a30', '#6f3c22'; ink = {'L': tone(iron, 26), 'm': iron, 'd': tone(iron, -20), 'r': rust, 'R': deep, 'b': '#b87843'}
    p.put((4, 9, 6, 12, 15, 11), strap=art('''
        LLLLLLLL
        mmmmmmmm
        mrmmmmmm
        rRmrmmrm
        RbrRrrRr
        bbbbbbbb''', ink), back=art('''
        dddddddd
        mmmmmmmm
        mmmrmmmm
        rmmRmmrr
        RrrbrrRb
        bbbbbbbb''', ink), end=art('ddddL\nmmmmm\nmmmmm\nmmmmr\nrrrrR\nbbbbb', ink), lid=art('''
        mmmmmmmm
        mrmmmmmm
        rRmmmmrm
        mmmmmmmm
        dddddddd''', ink))
    p.put(rod=art('r\nR\nr\nR', ink), nut=art('br\nrR', ink))
    strap = dict(north='@strap', south='@back', west='@end', east='@end', down='@lid')
    fit = [p.box(4, 14, 6, 12, 15, 11, **strap), p.box(4, 11, 6, 12, 14, 7, **strap), p.box(4, 10, 6, 6, 11, 7, **strap), p.box(7, 9, 6, 8, 11, 7, **strap), p.box(10, 10, 6, 12, 11, 7, **strap),
           p.box(5, 13, 8, 7, 14, 10, 'nut', up=None), p.box(5.5, 10, 8.5, 6.5, 13, 9.5, 'rod', up=None), p.box(9, 13, 8, 11, 14, 10, 'nut', up=None), p.box(9.5, 11, 8.5, 10.5, 13, 9.5, 'rod', up=None)]
    p.model('bolts', top + leg + fit, 'under', **TOP)
    p.done()


def chair():
    """A ladder-back kitchen chair with a tied-on cushion. The seat is where it was: people sit on it."""
    p = Piece('chair', 32); blue = '#7e92b4'
    p.put(leg=timber(2, 8, 84220), post=timber(2, 22, 84221), post2=timber(2, 22, 84222), rail=timber(12, 4, 84223, along='x'), bar=timber(8, 1, 84224, along='x'), frame=timber(12, 10, 84225, along='x'),
          pad=worn(10, 9, blue, 84226, .16, 7), hem=Image.new('RGBA', (10, 1), shade(blue, -16)), end=flat(2, 2, tone(WOOD, -14), 5, 0))
    pad = p.sheet.pictures['pad']
    for x in range(10):
        dot(pad, x, 0, blue, 12); dot(pad, x, 8, blue, -12)
    for y in range(9):
        dot(pad, 0, y, blue, 12); dot(pad, 9, y, blue, -12)
    for x, y in ((3, 3), (6, 3), (3, 5), (6, 5)):
        dot(pad, x, y, blue, -24)
    legs = [p.box(x, 0, 2, x + 2, 8, 4, 'leg', up=None, down='end') for x in (2, 12)]
    posts = [p.box(x, 0, 12, x + 2, 22, 14, k, up='end', down='end') for x, k in ((2, 'post'), (12, 'post2'))]
    back = [p.box(4, 17, 12, 12, 21, 13, 'rail', up='bar', down='bar', east=None, west=None), p.box(4, 12, 12, 12, 14, 13, 'rail', up='bar', down='bar', east=None, west=None)]
    seat = [p.box(2, 8, 2, 14, 9, 12, 'frame', south=None), p.box(3, 9, 3, 13, 10, 12, 'hem', up='pad', down=None), p.box(4, 8, 12, 12, 9, 13, 'bar', east=None, west=None)]
    rungs = [p.box(4, 4, 2.5, 12, 5, 3.5, 'bar', east=None, west=None), p.box(2.5, 3, 4, 3.5, 4, 12, 'bar', north=None, south=None, up=('post', 0, 2), down=('post', 0, 2)), p.box(12.5, 3, 4, 13.5, 4, 12, 'bar', north=None, south=None, up=('post', 0, 2), down=('post', 0, 2))]
    p.model('chair', legs + posts + back + seat + rungs, 'frame'); p.done()


def leaf(im, x0, y0, x1, y1, base=CREAM):
    """A cupboard door: its edge lit above and to the left, and a panel sunk in the middle, shaded along its top."""
    rect(im, x0, y0, x1, y1, base); rect(im, x0, y0, x1, y0, base, 11); rect(im, x0, y0, x0, y1, base, 11)
    rect(im, x0, y1, x1, y1, base, -30); rect(im, x1, y0, x1, y1, base, -30)
    if y1 - y0 > 4:
        rect(im, x0 + 2, y0 + 2, x1 - 2, y1 - 2, base, -13); rect(im, x0 + 2, y0 + 2, x1 - 2, y0 + 2, base, -34)


def cupboard():
    """The front of a kitchen cupboard under its worktop: a drawer, or the sink's blind panel, over two doors."""
    im = Image.new('RGBA', (16, 12), shade(CREAM, -12)); rect(im, 0, 0, 15, 0, CREAM, -46)
    leaf(im, 1, 1, 14, 3); rect(im, 0, 4, 15, 4, CREAM, -46)
    leaf(im, 1, 5, 7, 11); leaf(im, 8, 5, 14, 11)
    return im


def boarded(w, h, seed):
    """What closes a cupboard's sides and back: upright boards, painted with the rest."""
    im = worn(w, h, CREAM, seed, .06, 4)
    for x in range(3, w, 4):
        rect(im, x, 0, x, h - 1, CREAM, -24)
    rect(im, 0, h - 1, w - 1, h - 1, CREAM, -30)
    return im


KNOB = {'h': '#c8cdd1', 's': STEEL, 'd': '#6c737a'}


def counter():
    p = Piece('counter', 32)
    p.put((0, 2, 0, 16, 14, 16), front=cupboard(), side=boarded(16, 12, 84230), back=boarded(16, 12, 84231))
    p.put(kick=flat(16, 2, '#4b443a', 84232, 2), pull=art('hssd', KNOB), tip=art('s', KNOB))
    p.model('counter', plinth(p) + [
        p.box(0, 2, 1, 16, 14, 16, '@side', north='@front', south='@back', up=None, down=None), p.box(0, 14, 0, 16, 16, 16, '#f'),
        p.box(6, 11, 0, 10, 12, 1, 'pull', east='tip', west='tip', south=None), *knobs(p)], None, **TOP)
    p.done()


def plinth(p):
    return [p.box(0, 0, 2, 16, 2, 16, 'kick', up=None, down=None)]


def knobs(p):
    return [p.box(x, 7, .5, x + 1, 8, 1, 'tip', south=None) for x in (6, 9)]


def sink():
    """The same cupboard with an enameled basin let into its top, a stain round the waste, and a mixer tap that swings over it."""
    p = Piece('sink', 64); bowl, stain = '#d3d6d2', '#b9a987'; formica = PICTURES['block/ghosts/formica']
    side, back = (boarded(16, 14, n) for n in (84233, 84234))
    for im in (side, back):
        im.paste(formica.crop((0, 0, 16, 2)), (0, 0))
    p.put((0, 2, 0, 16, 14, 16), front=cupboard()); p.put((0, 2, 0, 16, 16, 16), side=side, back=back); p.put(kick=flat(16, 2, '#4b443a', 84232, 2))
    top = formica.copy(); rect(top, 2, 2, 13, 12, bowl, 12); rect(top, 2, 12, 13, 12, bowl, -14); rect(top, 13, 3, 13, 12, bowl, -14)
    floor = worn(16, 16, bowl, 84235, .06, 5); rect(floor, 3, 3, 12, 3, bowl, -24); rect(floor, 3, 3, 3, 11, bowl, -16)
    for x, y, k in ((6, 6, 0), (9, 7, 6), (7, 5, 16), (8, 9, 10), (9, 5, 22), (6, 8, 16), (10, 6, 20)):
        dot(floor, x, y, stain, k)
    rect(floor, 7, 6, 8, 7, '#6c737a'); dot(floor, 8, 7, '#3b4046'); dot(floor, 7, 6, '#a9b0b5'); p.put(top=top, floor=floor)
    wall = Image.new('RGBA', (16, 6), shade(bowl, 0)); rect(wall, 0, 0, 15, 0, bowl, 12); rect(wall, 0, 5, 15, 5, bowl, -14); p.put((0, 10, 0, 16, 16, 16), wall=wall)
    p.put(stem=art('\n'.join('hd' if i % 2 else 'hs' for i in range(6)), KNOB), spout=art('hhhhsh\nssdsss', KNOB), nib=art('sd\ndd', KNOB), foot=art('hhhhhh\nssssdd', KNOB), tap=art('hs\nsd', KNOB), tip=art('s', KNOB))
    p.model('sink', plinth(p) + [
        p.box(0, 2, 1, 16, 10, 16, '@side', north='@front', south='@back', up='@floor', down=None), p.box(0, 10, 1, 16, 14, 3, '@side', north='@front', south='@wall', up=None, down=None),
        p.box(0, 14, 0, 16, 16, 3, '#f', south='@wall', up='@top'), p.box(0, 10, 12, 16, 16, 16, '@side', south='@back', north='@wall', up='@top', down=None),
        p.box(0, 10, 3, 3, 16, 12, None, west='@side', east='@wall', up='@top'), p.box(13, 10, 3, 16, 16, 12, None, east='@side', west='@wall', up='@top'),
        p.box(5, 16, 13, 11, 17, 15, 'foot', down=None), p.box(7, 17, 13.5, 8, 22, 14.5, 'stem', up=None, down=None), p.box(7, 22, 8.5, 8, 23, 14.5, 'spout', east=('spout', 0, 1), west=('spout', 0, 1), north='nib', south='nib', up='stem', down=('stem', 1, 0)),
        p.box(7, 21, 8.5, 8, 22, 9.5, 'nib', up=None), p.box(5, 17, 13.5, 6, 18, 14.5, 'tap', down=None), p.box(10, 17, 13.5, 11, 18, 14.5, 'tap', down=None), *knobs(p)], None, **TOP)
    p.done()


def cooker():
    """An enameled cooker: four iron rings on its top, the knobs along its front, an oven door with a window in it and a rail to pull it by."""
    p = Piece('cooker', 64); white, iron = '#dcd8cb', '#34373b'
    front = worn(16, 13, white, 84240, .05, 4)
    rect(front, 0, 0, 15, 0, white, -26); rect(front, 0, 3, 15, 3, white, -52)
    rect(front, 7, 1, 8, 1, '#23272b'); dot(front, 7, 1, '#c4472f')
    rect(front, 1, 4, 14, 10, white, 6); rect(front, 1, 4, 14, 4, white, 14); rect(front, 1, 4, 1, 10, white, 14); rect(front, 14, 4, 14, 10, white, -26); rect(front, 1, 10, 14, 10, white, -26); rect(front, 3, 5, 12, 5, white, -34)
    rect(front, 3, 6, 12, 9, iron); rect(front, 4, 7, 11, 9, '#1f2124'); rect(front, 4, 8, 11, 8, '#5b5145')
    dot(front, 5, 7, '#4b5057'); dot(front, 10, 9, '#4b5057'); dot(front, 9, 9, '#3a3e44'); dot(front, 6, 7, '#3a3e44')
    rect(front, 0, 11, 15, 11, white, -52); rect(front, 0, 12, 15, 12, white, -10)
    side = worn(16, 13, white, 84241, .05, 4); rect(side, 0, 11, 15, 11, white, -30); rect(side, 0, 12, 15, 12, white, -10)
    back = worn(16, 13, '#b9b5a8', 84242, .08, 5)
    for y in (3, 5, 7):
        rect(back, 4, y, 11, y, '#5b5a54')
    p.put((0, 1, 0, 16, 14, 16), front=front, side=side, back=back)
    top = worn(16, 16, white, 84243, .04, 5); rect(top, 0, 0, 15, 0, white, 14); rect(top, 0, 0, 0, 15, white, 10); rect(top, 15, 0, 15, 15, white, -14); rect(top, 0, 15, 15, 15, white, -20)
    p.put(top=top, edge=art('h' + 'e' * 14 + 'd', {'h': tone(white, 14), 'e': white, 'd': tone(white, -14)}))
    ring = {'d': iron, 'l': '#565a5f', 'm': '#45494e', 'c': '#8f9498', '.': iron}; plate = art('''
        .lld.
        lmmmd
        lmcmd
        dmmmd
        .ddd.''', ring)
    hob = Image.new('RGBA', (16, 16), shade(iron, 0))
    for x in (2, 9):
        for y in (2, 9):
            hob.paste(plate, (x, y))
    p.put(hob=hob, rim=art('ldddd', {'l': '#4a4e53', 'd': '#2a2d30'}), knob=art('k', {'k': '#2a2d30'}), cap=art('c', {'c': '#63686d'}), rail=art('h' + 's' * 8 + 'd', KNOB), tip=art('s', KNOB), foot=flat(14, 1, '#26282b', 84244, 2))
    rings = [p.box(*b, 'rim', up='@hob', down=None) for x in (2, 9) for z in (2, 9) for b in ((x, 15, z + 1, x + 5, 16, z + 4), (x + 1, 15, z, x + 4, 16, z + 5))]
    p.model('cooker', [p.box(1, 0, 2, 15, 1, 15, 'foot', up=None, down=None), p.box(0, 1, 1, 16, 14, 16, '@side', north='@front', south='@back', up=None, down=None), p.box(0, 14, 0, 16, 15, 16, 'edge', up='@top', down='@top')] + rings
            + [p.box(x, 11, 0, x + 1, 12, 1, 'knob', up='cap', south=None) for x in (2, 4, 11, 13)] + [p.box(3, 9, 0, 13, 10, 1, 'rail', east='tip', west='tip', south=None)], 'top')
    p.done()


# ------------------------------------------------------------------------------------------------ what is on the table, day by day
CHINA = {'w': '#eeeae0', 's': '#d6d1c5', 'b': '#96b0b8', 'e': '#c6c0b4', 'd': '#b3ad9f', 'n': '#e0dacd'}
FOOD = {'L': '#f6e2a0', 'M': '#e4c878', 'D': '#c2a052', 'R': '#b0261a', 'r': '#8a1812', 'o': '#d4462a', 'g': '#5f8a3c', 'G': '#43682b', 'l': '#86ad55',
        'q': '#7b4726', 'Q': '#93592f', 'u': '#63361b', 'm': '#5a3220', 'a': '#74432b', 'c': '#d67d2e', 'C': '#b5621f', 'p': '#e3c784', 'P': '#c9a55e',
        't': '#cfa45c', 'x': '#b98a45', 'i': '#efe4c6', 'h': '#d08578', 'H': '#b9665c', 'k': '#a06d3f', 'j': '#8a5a31', 'z': '#dcb888', 'Z': '#cda574',
        'y': '#f0d97c', 'Y': '#d9b94e', 'f': '#a94f42', 'F': '#c4685a', 'A': '#c98f45', 'B': '#dba857', 'N': '#a56f31', '1': '#c8cdd1', '2': '#9aa1a7', '3': '#6c737a'}


def meals():
    """Seven plates and bowls for the days on which supper is filmed; a heap is two crossed boxes cut from one view of it from above."""
    p = Piece('meals', 64)
    p.put((3, 0, 3, 13, 1, 13), plate=art('''
        .ssssssss.
        sbbbbbbbbs
        sbwwwwwwbs
        sbwwwwwwbs
        sbwwwwwwbs
        sbwwwwwwbs
        sbwwwwwnbs
        sbwwwwnnbs
        sbbbbbbbbs
        .ssssssss.''', CHINA))
    p.put(china=art('wssssssd\neeeeeeed', CHINA), low=art('d' * 10, CHINA))
    plate = [p.box(4, 0, 3, 12, .5, 13, 'low', up='@plate', down='@plate'), p.box(3, 0, 4, 13, .5, 12, 'low', up='@plate', down='@plate'),
             p.box(4, .5, 3, 12, 1, 4, 'china', up='@plate', down=None), p.box(4, .5, 12, 12, 1, 13, 'china', up='@plate', down=None),
             p.box(3, .5, 4, 4, 1, 12, 'china', up='@plate', down=None), p.box(12, .5, 4, 13, 1, 12, 'china', up='@plate', down=None)]

    def heap(x0, z0, x1, z1, y0, y1, side, top):
        """Round enough: a box and one across it, a pixel shorter where the other is longer."""
        return [p.box(x0 + 1, y0, z0, x1 - 1, y1, z1, side, up=top, down=None), p.box(x0, y0, z0 + 1, x1, y1, z1 - 1, side, up=top, down=None)]

    # Spaghetti, on the second day and the last: a nest of it with a few ends lying loose, red sauce on the family's, butter and grated cheese on
    # Merry's ("the final meal should be spaghetti with red sauce. merry's spaghetti doesn't have sauce").
    p.put((4, 0, 4, 12, 3, 12), nest=art('''
        ...M....
        ..LLLM..
        .LMDDLM.
        .LDLMDLM
        MLDMLDM.
        .MLDDMD.
        ..MMMD..
        ....D...''', FOOD), sauced=art('''
        ........
        ........
        ..oRR...
        ..RgRr..
        ..RRoR..
        ...RRr..
        ........
        ........''', FOOD), buttered=art('''
        ........
        ........
        ..LiL...
        ..Myyi..
        ..LyYM..
        ...iLM..
        ........
        ........''', FOOD))
    p.put(strands=art('LMLLML\nDMMDDM', FOOD), gravy=art('RoRr\nrRrr', FOOD), drip=art('R', FOOD), strand=art('M', FOOD))
    loose = [p.box(x, .5, z, x + 1, .9, z + 1, 'strand', up='@nest', down=None) for x, z in ((7, 4), (11, 7), (4, 8), (8, 11))]

    def ladled(y0, y1, side, top):
        """What is put on the nest: two squares, one a pixel off the other, so that it is a spoonful and no regular shape."""
        return [p.box(6, y0, 6, 9, y1, 9, side, up=top, down=None), p.box(7, y0, 7, 10, y1 - .2, 10, side, up=top, down=None)]
    p.model('plate', plate, 'plate', False); p.model('plain_plate', plate, 'plate', False)
    p.model('meal_spaghetti', plate + loose + heap(5, 5, 11, 11, .5, 1.5, 'strands', '@nest') + ladled(1.5, 2.4, 'gravy', '@sauced') + [p.box(10, 1.5, 8, 11, 1.8, 9, 'drip', down=None), p.box(5, 1.5, 7, 6, 1.8, 8, 'drip', down=None)], 'plate', False)
    p.model('meal_spaghetti_plain', plate + loose + heap(5, 5, 11, 11, .5, 1.2, 'strands', '@nest') + ladled(1.2, 1.6, 'strands', '@buttered'), 'plate', False)

    # The bowls: a foot, a wall as round as a plate's, what is in them, and a spoon left in it with its handle over the rim.
    p.put((3, 0, 3, 13, 2, 13), stew=art('''
        .wwwwwwww.
        wuqqqqqquw
        wqqqQqqqqw
        wqqqqqgqqw
        wqqQqqqqqw
        wqqqqqqQqw
        wqgqqqqqqw
        wqqqqQqqqn
        wuqqqqqqun
        .wwwwwwnn.''', {**CHINA, 'q': FOOD['q'], 'Q': FOOD['Q'], 'u': FOOD['u'], 'g': FOOD['g']}), soup=art('''
        .wwwwwwww.
        wxttttttxw
        wtiittgttw
        wttttttttw
        wtthHtiitw
        wtthhttttw
        wtgtttttgw
        wttiitthHn
        wxttttttxn
        .wwwwwwnn.''', {**CHINA, 't': FOOD['t'], 'x': FOOD['x'], 'i': FOOD['i'], 'g': FOOD['g'], 'h': FOOD['h'], 'H': FOOD['H']}))
    p.put(wall=art('wwwwwwwn\nbbbbbbbb', CHINA), foot=art('dddddd', CHINA), handle=art('1\n2\n1\n1\n2', FOOD), ladle=art('12\n23', FOOD), thin=art('12223', FOOD), meat=art('am\nmm', FOOD), carrot=art('cC\ncc', FOOD), potato=art('pP\npp', FOOD))

    def bowl(what):
        return [p.box(5, 0, 5, 11, .5, 11, 'foot', up=None, down=None), p.box(4, .5, 4, 12, 1.5, 12, None, up='@' + what)] + [p.box(*b, 'wall', up='@' + what, down='@plate') for b in ((3, .5, 4, 4, 2, 12), (12, .5, 4, 13, 2, 12), (4, .5, 3, 12, 2, 4), (4, .5, 12, 12, 2, 13))]
    spoon = [p.box(8, 2, 3, 9, 2.4, 8, 'thin', up='handle', down='handle'), p.box(7.5, 1.4, 8, 9.5, 1.9, 10, 'thin', up='ladle', down=None)]
    bits = [p.box(5, 1.5, 6, 7, 2.2, 8, 'meat', down=None), p.box(6, 1.5, 9, 7, 2.1, 11, 'carrot', down=None), p.box(9, 1.5, 5, 11, 2.2, 7, 'potato', down=None), p.box(10, 1.5, 8, 11, 2.1, 10, 'carrot', down=None), p.box(7, 1.5, 4, 8, 2, 6, 'carrot', down=None), p.box(9, 1.5, 10, 11, 2.1, 12, 'meat', down=None)]
    p.model('meal_stew', bowl('stew') + bits, 'plate', False); p.model('meal_soup', bowl('soup') + spoon, 'plate', False)

    # Sandwiches, cut: one half lies on its bread, the other on its crust, with what is in it to be seen.
    p.put(bread=art('jkj\njzk\njzz\njZz\njzz\njzk\njkj', FOOD), crust=art('jkkjkkj\nkjkkkjk', FOOD), side=art('zzzZzzz\nlhyhlhy\nzZzzzzz', FOOD),
          upright=art('jlk\nzhz\nzyz\nZlz\nzhz\nzyZ\nkhj', FOOD), slice=art('jkjkkkj\nkzzzzZk\njkkjkkj', FOOD), end=art('klj\njhk\nkyj', FOOD))
    p.model('meal_sandwich', plate + [
        p.box(4.5, .5, 4.5, 7.5, 1.5, 11.5, 'crust', up=None, down=None, east=('side', 0, 0)), p.box(4.5, 1.5, 4.5, 7.5, 2.5, 11.5, ('side', 0, 1), down=None, up=None), p.box(4.5, 2.5, 4.5, 7.5, 3.5, 11.5, 'crust', up='bread', down=None, east=('side', 0, 2)),
        p.box(8.5, .5, 4.5, 11.5, 3.5, 11.5, 'slice', north='end', south='end', up='upright', down=None)], 'plate', False)

    # The roast: two slices of beef, pink inside a brown rim, one on the other; potatoes, greens and carrots.
    p.put(beef=art('jffj\nfFFf\njffj', FOOD), rind=art('jkjj', FOOD), golden=art('BA\nAN', FOOD), skin=art('AB\nNA\nNN', FOOD), greens=art('lgl\ngGg\nlgG', FOOD), peas=art('lgl\nglg\nlgl\nglg', FOOD), pod=art('gGgg\nGgGG', FOOD), butter=art('yY', FOOD))

    def potato(x, z, y0, y1):
        return p.box(x, y0, z, x + 2, y1, z + 2, 'skin', up='golden', down=None)
    p.model('meal_roast', plate + [p.box(4, .5, 5, 8, 1.2, 8, 'rind', up='beef', down=None), p.box(5, 1.2, 6, 9, 1.9, 9, 'rind', up='beef', down='beef'), potato(9, 4, .5, 2.3), potato(10, 6, .5, 2), potato(10, 8, .5, 2.4),
                                       p.box(5, .5, 9, 8, 1.6, 12, 'pod', up='greens', down=None), p.box(8, .5, 10, 9, 1.4, 12, 'carrot', down=None), p.box(9, .5, 10, 10, 1.2, 12, 'carrot', down=None)], 'plate', False)
    p.model('meal_potatoes', plate + [potato(4, 5, .5, 2.2), potato(6, 4, .5, 2.4), potato(4, 7, .5, 2), potato(6, 6, .5, 2.2), potato(6, 8, .5, 2.3), p.box(5, 2.2, 6, 7, 3.1, 8, 'skin', up='golden', down=None), p.box(5, 3.1, 7, 7, 3.3, 8, 'butter', down=None),
                                          p.box(9, .5, 5, 12, 1.5, 9, 'pod', up='peas', down=None), p.box(9, .5, 9, 11, 1.3, 11, 'pod', up=('peas', 0, 1), down=None), p.box(9, 1.5, 6, 11, 2.1, 8, 'pod', up=('peas', 1, 0), down=None)], 'plate', False)
    p.done()


# ------------------------------------------------------------------------------------------------ the family's things
def hat():
    """Marjorie's sequined hat: a brim longer before and behind, a dark band with a bow at its side, and a crown with a crease along the top."""
    p = Piece('hat', 32); ink = {'m': '#61407a', 'l': '#7b5895', 'd': '#4b2f60', 'D': '#38224a', 's': '#eadcf2', 'v': '#a98cc0', 'b': '#241a2c', 'B': '#443654'}
    p.put((4, 0, 1, 12, 5, 12), top=art('''
        .llllll.
        lmmmsmmm
        lmllllmd
        llmDlmmd
        vlmDlsmd
        mlsDlmdd
        lmmDlmdd
        smmDlvdd
        lmmmmddd
        lmmmmmmd
        mvmmmsmd
        .mdddddd''', ink))
    p.put(side=art('''
        llsllld
        lmmmmmd
        mvmmmsd
        bbbbbbb''', ink), end=art('''
        llllld
        lmsmmd
        mmmmvd
        bBBbbb''', ink), brim=art('lmsmmmvmmsmd', ink), bow=art('Bb\nbB', ink)); p.put((4, 0, 1, 12, 5, 12), under=flat(8, 11, '#3d2950', 84250, 3))
    p.model('hat', [p.box(5, 0, 1, 11, 1, 12, 'brim', up='@top', down='@under'), p.box(4, 0, 2, 12, 1, 11, 'brim', up='@top', down='@under'),
                    p.box(5, 1, 4, 11, 5, 9, 'side', north='end', south='end', up='@top', down=None), p.box(6, 1, 3, 10, 5, 10, 'side', north=('end', 1, 0), south=('end', 1, 0), up='@top', down=None),
                    p.box(4.5, 1, 5, 5, 3, 7, 'bow')], 'top', False)
    p.done()


def books():
    """Two old hardbacks off the basement's shelves, the smaller laid across the larger: boards wider than the leaves, a rounded spine, a title on each."""
    p = Piece('books', 64); page = {'p': '#e4dabd', 'q': '#cbbf9d', 'r': '#d8cdae'}
    p.put(leaves=art('pppqpppprppp\nqqrqqqqqqqrq', page))
    done = []
    for name, base, title, (x0, z0, x1, z1), y, spin in (('blue', '#48608a', '#d9cda6', (3, 4, 13, 12), 0, None), ('red', '#93392f', '#d8b257', (4, 5, 12, 11), 1.5, turn('y', 22.5, 8, 1.5, 8))):
        w, d = x1 - x0, z1 - z0; board = worn(w, d, base, 84251 + w, .1, 7)
        rect(board, 0, 0, w - 1, 0, base, 14); rect(board, 0, 0, 0, d - 1, base, 12); rect(board, 0, d - 1, w - 1, d - 1, base, -16); rect(board, w - 1, 0, w - 1, d - 1, base, -16)
        rect(board, 0, d - 2, w - 1, d - 2, base, -20)
        if name == 'blue':
            rect(board, 3, 1, 6, 2, title); rect(board, 3, 2, 6, 2, title, -26); dot(board, 0, 0, '#8a7a5c'); dot(board, 1, 0, '#8a7a5c', -16); dot(board, 0, 1, '#8a7a5c', -16)
        else:
            rect(board, 2, 1, 5, 2, title); rect(board, 2, 2, 5, 2, title, -26); dot(board, w - 1, d - 1, '#8a7a5c'); dot(board, w - 1, d - 2, '#8a7a5c', -16)
        spine = Image.new('RGBA', (w, 2), shade(base, 6)); rect(spine, 0, 1, w - 1, 1, base, -14)
        for x in (1, w - 2):
            rect(spine, x, 0, x, 1, title, -10)
        rect(spine, 3, 0, 5, 0, title)
        p.put(**{name: board, name + '_edge': Image.new('RGBA', (w, 1), shade(base, -6)), name + '_spine': spine})
        edge = dict(all_=name + '_edge', spin=spin)
        done += [p.box(x0, y, z0, x1, y + .5, z1, **edge, up=name, down=name, south=name + '_spine'), p.box(x0, y + 1, z0, x1, y + 1.5, z1, **edge, up=name, down=name, south=name + '_spine'),
                 p.box(x0, y + .5, z1 - 1, x1, y + 1, z1, spin=spin, south=(name + '_spine', 0, .5), east=name + '_edge', west=name + '_edge'),
                 p.box(x0 + .5, y + .5, z0 + .5, x1 - .5, y + 1, z1 - 1, 'leaves', spin=spin, south=None, up=None, down=None)]
    p.model('books', done, 'blue', False); p.done()


def jug():
    """A stoneware milk jug: a foot, a round belly with a blue band, a neck, a lip drawn out to pour and a handle to lift it by. Its
    hollow lies in shade, for it holds milk in one story and tea or water in another."""
    p = Piece('jug', 32); ink = {'w': '#ebe6d8', 'l': '#f6f2e6', 's': '#d3ccba', 'd': '#b8b09d', 'b': '#5f7ea6', 'B': '#48648a', 'i': '#7d7565', 'o': '#8f8776', 'e': '#9c9484'}
    p.put(belly=art('''
        llwwws
        lwwwws
        bbbbbB
        lwwwws
        wwwwsd''', ink), shoulder=art('''
        llllls
        lwwwws
        lwwwws
        lwwwws
        lwwwws
        ssssss''', ink), neck=art('lwws\nlwws\nwwsd\nssdd', ink), hollow=art('iiii\niioi\nioei\niiii', ink), foot=art('dddddd\neeeeee', ink), rim=art('llws\nlwws\nwwss\nwssd', ink), loop=art('lws\nwsd\nsdd', ink), rod=art('l\nw\nw\ns\nd', ink), base=flat(4, 4, ink['d'], 3, 0))
    p.model('jug', [p.box(6, 0, 6, 10, 1, 10, 'foot', up=None, down='base'), p.box(5, 1, 6, 11, 6, 10, 'belly', up=('shoulder', 0, 1), down=('shoulder', 0, 1), north=('belly', 0, 0), east=('belly', 1, 0), west=('belly', 1, 0)), p.box(6, 1, 5, 10, 6, 11, 'belly', up=('shoulder', 1, 0), down=('shoulder', 1, 0), north=('belly', 1, 0), south=('belly', 1, 0)), p.box(6, 6, 6, 10, 8, 10, 'neck', up='hollow', down=None),
                    p.box(6, 8, 6, 10, 9, 7, 'rim'), p.box(6, 8, 9, 10, 9, 10, 'rim'), p.box(9, 8, 7, 10, 9, 9, 'rim', north=None, south=None), p.box(5, 7, 7, 6, 9, 9, 'rim', down='rim'), p.box(6, 8, 7, 7, 8.5, 9, 'rim', west=None, north=None, south=None, down=None),
                    p.box(10, 7, 7.5, 13, 8, 8.5, 'loop', west=None), p.box(12, 3, 7.5, 13, 7, 8.5, 'rod', up=None, down=None), p.box(11, 3, 7.5, 12, 4, 8.5, 'rim', west=None, east=None), ], 'belly', False)
    p.done()


def drawing():
    """The sisters' drawing, in wax crayon and taped up by its corners: the two of them before a yellow house with a red roof, green vines climbing it on both sides."""
    p = Piece('drawing', 32); ink = {'.': '#efe8d3', 'r': '#c8463a', 'R': '#b53d32', 'y': '#ecc65c', 'Y': '#dfb64c', 'b': '#5a86c4', 'g': '#6aa84c', 'G': '#3c7331', 't': '#d8c78e', 'o': '#f0a83c',
                                     'n': '#4b2f1f', 'h': '#c9742f', 'f': '#e3ab85', 'a': '#a8353f', 'u': '#7b56b0'}
    p.put(paper=art('''
        tt........tt
        t..rrr...oot
        .grrRrr..oo.
        GGrRrrrR....
        gGRrrrRrr.g.
        .GyyyyyyyGg.
        gGybbyyYyG..
        .GybbyyyyGg.
        GgyyYnyhyG..
        .GyyyfyfyGGg
        gGgyyayuyGgG
        GgGggaguggGg''', ink), back=flat(12, 12, '#d9d0b6', 84260, 2), edge=art('.' * 12, ink), long=art('\n'.join('.' * 12), ink))
    p.model('drawing', [p.box(2, 2, 15.5, 14, 14, 16, 'edge', north='paper', south='back', east='long', west='long')], 'paper', False); p.done()


def lamps():
    """The rooms' ceiling lamp: a rose, a rod, and a pleated shade in two steps, open below, with the bulb in it. Lit it glows; out it is only cloth."""
    p = Piece('lamp', 64)
    for n, cloth, trim, inside, bulb in (('lit', '#f4dfa8', '#d8a95a', '#fbeec4', '#fffbe6'), ('out', '#c9bf9f', '#9a8a62', '#b3a98b', '#dcdcd2')):
        skirt, crown = (Image.new('RGBA', (w, h), shade(cloth, 0)) for w, h in ((10, 3), (8, 2)))
        for im in (skirt, crown):
            for x in range(1, im.width, 3):
                rect(im, x, 0, x, im.height - 1, cloth, -13)
        rect(skirt, 0, 2, 9, 2, trim)
        lid = Image.new('RGBA', (10, 10), shade(cloth, -8)); rect(lid, 0, 0, 9, 0, cloth, 4); rect(lid, 0, 9, 9, 9, cloth, -20)
        within = Image.new('RGBA', (10, 10), shade(inside, -10)); rect(within, 2, 2, 7, 7, inside); rect(within, 3, 3, 6, 6, inside, 8)
        p.put(**{n + '_skirt': skirt, n + '_crown': crown, n + '_lid': lid, n + '_within': within, n + '_wall': Image.new('RGBA', (10, 3), shade(inside, 0)), n + '_bulb': flat(2, 2, bulb, 3, 0), n + '_lip': Image.new('RGBA', (10, 10), shade(trim, -10))})
    p.put(rose=art('hsss\nsssd\nsssd\nsddd', KNOB), band=art('hssd', KNOB), rod=art('h\ns\ns', KNOB))
    for model, n, light in (('lamp', 'lit', 12), ('lamp_off', 'out', None)):
        skirt, wall, rim = n + '_skirt', n + '_wall', dict(up=n + '_lid', down=n + '_lip', light=light)
        p.model(model, [
            p.box(6, 15, 6, 10, 16, 10, 'band', up='rose', down='rose'), p.box(7.5, 12, 7.5, 8.5, 15, 8.5, 'rod', up=None, down=None), p.box(6, 11, 6, 10, 12, 10, 'band', up='rose', down=None),
            p.box(4, 9, 4, 12, 11, 12, n + '_crown', up=n + '_lid', down=(n + '_within', 1, 1), light=light),
            p.box(3, 6, 3, 13, 9, 4, skirt, south=wall, **rim), p.box(3, 6, 12, 13, 9, 13, skirt, north=wall, **rim), p.box(3, 6, 4, 4, 9, 12, None, west=(skirt, 1, 0), east=wall, **rim), p.box(12, 6, 4, 13, 9, 12, None, east=(skirt, 1, 0), west=wall, **rim),
            p.box(7, 7, 7, 9, 9, 9, n + '_bulb', up=None, light=light)], n + '_crown', False)
    p.done()


def beds():
    """A single bed in two halves: posts at the four corners and nowhere else, a headboard, side rails, a mattress, a pillow, and a denim
    quilt of four-pixel patches with the sheet turned down over it. The quilt is one picture, cut where the halves meet."""
    p = Piece('bed', 64); denim, sheet, tick = '#6c84ad', '#ece7da', '#d9d2bd'; rnd = random.Random(84270)
    top, fall, end = Image.new('RGBA', (16, 25)), Image.new('RGBA', (25, 4)), Image.new('RGBA', (16, 4))
    tones = [[rnd.choice((-9, 0, 0, 9)) for _ in range(6)] for _ in range(8)]
    for u in range(25):
        q = u - 2
        for v in range(16):
            dot(top, v, u, *((sheet, -12 * u) if q < 0 else (denim, tones[q // 4][v // 4] - (15 if q % 4 == 3 or v % 4 == 3 else 0))))
        for v in range(4):
            dot(fall, u, v, *((sheet, -16 if v == 3 else -6) if q < 0 else (denim, tones[q // 4][4] - (15 if q % 4 == 3 or v == 3 else 0))))
    for x in range(16):
        for v in range(4):
            dot(end, x, v, denim, tones[5][x // 4] - (15 if x % 4 == 3 or v == 3 else 0))
    side = worn(16, 5, tick, 84270, .05, 5); rect(side, 0, 4, 15, 4, tick, -16)
    p.put(top=top, fall=fall, fallen=fall.transpose(Image.Transpose.FLIP_LEFT_RIGHT), end=end, turned=Image.new('RGBA', (16, 4), shade(sheet, -8)), side=side, under=worn(14, 16, '#a99f86', 84271, .1, 6), linen=worn(14, 6, sheet, 84272, .1, 5))
    down = '#f3efe4'; pillow = Image.new('RGBA', (12, 4), shade(down, 0)); rect(pillow, 0, 3, 11, 3, down, -16); rect(pillow, 11, 0, 11, 3, down, -12)
    for x, y in ((3, 1), (4, 1), (7, 2), (8, 2)):
        dot(pillow, x, y, down, -14)
    slip = Image.new('RGBA', (12, 2), shade(down, -6)); rect(slip, 0, 1, 11, 1, down, -20)
    p.put(pillow=pillow, slip=slip, post=timber(2, 14, 84273), board=timber(12, 9, 84274, along='x'), rail=timber(16, 4, 84275, along='x'), knob=flat(2, 2, tone(WOOD, 8), 4, 0), lip=timber(12, 1, 84276, along='x'), ledge=timber(1, 14, 84277))

    def rails(z0, z1):
        return [p.box(x, 4, z0, x + 1, 8, z1, None, west='rail', east='rail', up='ledge', down='ledge') for x in (0, 15)]

    def post(x, z, h):
        return p.box(x, 0, z, x + 2, h, z + 2, 'post', up='knob', down='knob')
    p.model('bed_head', [post(0, 0, 14), post(14, 0, 14), p.box(2, 4, 0, 14, 13, 1, 'board', east=None, west=None, up='lip', down='lip')] + rails(2, 16) + [
        p.box(1, 6, 1, 15, 11, 7, 'side', north=None, south=None, up='linen', down='under'), p.box(1, 6, 7, 15, 8, 16, None, down='under'),
        p.box(2, 11, 1, 14, 13, 5, 'slip', up='pillow', down=None), p.box(3, 13, 1.5, 13, 14, 4.5, 'slip', up=('pillow', 1, 0), down=None),
        p.box(0, 8, 6, 16, 12, 16, None, up='top', west='fall', east=('fallen', 15, 0), north='turned')], 'top')
    p.model('bed_foot', [post(0, 14, 12), post(14, 14, 12), p.box(2, 4, 15, 14, 11, 16, 'board', east=None, west=None, up='lip', down='lip')] + rails(0, 14) + [
        p.box(1, 6, 0, 15, 8, 15, None, down='under'), p.box(0, 8, 0, 16, 12, 14, None, up=('top', 0, 10), west=('fall', 10, 0), east=('fallen', 1, 0), south='end'),
        p.box(2, 8, 14, 14, 12, 15, None, up=('top', 2, 24), south=('end', 2, 0))], 'top')
    p.done()


# ------------------------------------------------------------------------------------------------ the crew's things
def case():
    """The crew's flight case: painted panels in a metal frame, a lid with its own rim, capped corners, two latches, a handle and a label."""
    p = Piece('case', 64); ink = {'C': '#cfd4d8', 'c': '#8f969d', 'a': '#b0b7bd', 'e': '#7d858d', 'P': '#5b6671', 'p': '#67727e', 'q': '#505a64', 'G': '#262a2f', 'R': '#b5463a', 'L': '#e6dfc6', 'l': '#a59d83'}
    p.put((1, 0, 2, 15, 12, 15), front=art('''
        CCaaaaaaaaaaCC
        CcppppppppppcC
        aPPPPPPPPPPPPe
        eeeeeeeeeeeeee
        GGGGGGGGGGGGGG
        aaaaaaaaaaaaaa
        appppppppppppe
        aPPPRRRRRRPPPe
        aPPPLLLLLLPPPe
        aPPPLllllLPPPe
        CcqqqqqqqqqqcC
        CCeeeeeeeeeeCC''', ink), back=art('''
        CCaaaaaaaaaaCC
        CcppppppppppcC
        aPPPPPPPPPPPPe
        eeeCCCeeCCCeee
        GGGaaaGGaaaGGG
        aaacccaacccaaa
        appppppppppppe
        aPPPPPPPPPPPPe
        aPPPPPPPPPPPPe
        aPPPPPPPPPPPPe
        CcqqqqqqqqqqcC
        CCeeeeeeeeeeCC''', ink), side=art('''
        CCaaaaaaaaaCC
        CcpppppppppcC
        aPPPPPPPPPPPe
        eeeeeeeeeeeee
        GGGGGGGGGGGGG
        aaaaaaaaaaaaa
        apppppppppppe
        aPPPPPPPPPPPe
        aPPPPPPPPPPPe
        aPPPPPPPPPPPe
        CcqqqqqqqqqcC
        CCeeeeeeeeeCC''', ink), lid=art('''
        CCaaaaaaaaaaCC
        CcppppppppppcC
        appPPPPPPPPPPe
        apPPPPPPPPPPPe
        apPPPPPPPPPPPe
        apPPPPPPPPPPPe
        apPPPPPPPPPPPe
        apPPPPPPPPPPPe
        apPPPPPPPPPPPe
        apPPPPPPPPPPPe
        apPPPPPPPPPPqe
        CcPqqqqqqqqqcC
        CCeeeeeeeeeeCC''', ink))
    p.put(latch=art('Ca\nee\nac', ink), cap=art('Ca', ink), jaw=art('a\ne\nc', ink), grip=art('kkkkkm', {'k': '#2e3237', 'm': '#23272b'}), grab=art('hhhhhk', {'h': '#454a50', 'k': '#2e3237'}))
    p.model('case', [p.box(1, 0, 2, 15, 12, 15, '@side', north='@front', south='@back', up='@lid', down='@lid')] + [p.box(x, 6, 1, x + 2, 9, 2, 'latch', east='jaw', west='jaw', up='cap', down='cap', south=None) for x in (3, 11)] + [
        p.box(5, 12, 8, 6, 13, 9, 'grip', up=None, down=None), p.box(10, 12, 8, 11, 13, 9, 'grip', up=None, down=None), p.box(5, 13, 8, 11, 14, 9, 'grip', up='grab')], 'lid')
    p.done()


def monitor():
    """The crew's field monitor: a dark housing on feet, the screen set back in its frame with the supper on it, a row of buttons below, two knobs and the red lamp beside."""
    p = Piece('monitor', 64); ink = {'k': '#33373c', 'l': '#454a50', 'd': '#272a2f', 'D': '#1d2023', 'n': '#8b9299', 'N': '#aab0b6', 'o': '#5b6167', 'O': '#74abc0'}
    p.put((2, 1, 3, 14, 10, 13), front=art('''
        lllllllllllk
        lkkddddddddk
        lnoddddddddk
        lookdddddddk
        lkkddddddddk
        lnoddddddddk
        lookdddddddk
        lkkkkkkkkkkk
        lddkNkNkNkOd''', ink), side=art('''
        llllllllll
        lkkkkkkkkd
        lkdkdkdkkd
        lkdkdkdkkd
        lkdkdkdkkd
        lkkkkkkkkd
        lkkkkkkkkd
        lkkkkkkkkd
        dddddddddd''', ink), back=art('''
        lllllllllllk
        lkkkkkkkkkkd
        lkddddddddkd
        lkkkkkkkkkkd
        lkddddddddkd
        lkkkkkkkkkkd
        lkkkkkkkkkkd
        lkNokkkkNokd
        dddddddddddd''', ink), lid=art('\n'.join(['llllllllllll'] + ['lkkkkkkkkkkd'] * 8 + ['dddddddddddd']), ink))
    p.put(screen=art('''
        wwwLLwww
        whwwwwHw
        wfwwwwfw
        bbbwwrrr
        TTCTTTCT
        tttttttt''', {'w': '#b98f5c', 'L': '#f7e3a4', 'h': '#4b2f1f', 'H': '#7c4526', 'f': '#dcaa85', 'b': '#4a6aa0', 'r': '#a8453b', 'T': '#93a58a', 't': '#5d6a57', 'C': '#ece6d6'}), foot=art('dDDDDDDDDD', ink), lamp=art('r', {'r': '#e23a2c'}), rim=art('l', {'l': '#8a2219'}), inner=art('d' * 8, ink), reveal=art('\n'.join('d' * 9), ink))
    p.model('monitor', [p.box(3, 0, 4, 13, 1, 12, 'foot', up=None, down=None), p.box(2, 1, 4, 14, 10, 13, '@side', north=None, south='@back', up='@lid', down='@lid'),
                        p.box(3, 3, 3.9, 11, 9, 4, None, north='screen', light=9),
                        p.box(2, 1, 3, 3, 10, 4, '@side', north='@front', south=None, up='@lid', down='@lid', east='reveal'), p.box(11, 1, 3, 14, 10, 4, '@side', north='@front', south=None, up='@lid', down='@lid', west='reveal'),
                        p.box(3, 9, 3, 11, 10, 4, None, north='@front', up='@lid', down='inner'), p.box(3, 1, 3, 11, 3, 4, None, north='@front', up='inner', down='@lid'),
                        p.box(12, 8, 2.9, 13, 9, 3, 'rim', north='lamp', south=None, light=12)], 'side', False)
    p.done()


# ------------------------------------------------------------------------------------------------ cardboard, and Marjorie's desk
BOX = {'b': '#a98a5e', 'e': '#8e7048', 't': '#d6be8a', 'T': '#c9b07c', 'S': '#5f8fd0', 's': '#7ba6de', 'F': '#3c4f7a', 'v': '#5aa646', 'V': '#3b7a31', 'y': '#f2c23a', 'k': '#e07aa8', 'u': '#8a5bc4', 'r': '#b8463a', 'R': '#9a382e', 'n': '#6a5334'}


def cardboard(w, h, seed):
    """Brown board, its flutes just to be seen: every third column a shade darker."""
    im = worn(w, h, BOX['b'], seed, .05, 5)
    for x in range(1, w, 3):
        rect(im, x, 0, x, h - 1, BOX['b'], -7)
    return im


def paint(im, x, y, rows):
    """A child's poster paint on the board: a letter to a pixel, a dot where the board shows."""
    im.alpha_composite(art(rows, BOX), (x, y)); return im


def playhouse():
    """Merry's cardboard house: a doorway cut out, windows, a sun and creepers in poster paint, brown tape, and a red roof of two leaned sheets."""
    p = Piece('playhouse', 64); ink = BOX
    front = paint(cardboard(12, 12, 84290), 0, 0, '''
        ............
        .....yy.....
        ...k.yy..k..
        ............
        FFFF....FFFF
        FSsF....FSsF
        FSSF....FSSF
        FFFF....FFFF
        .v.k....u..v
        vV.v....v..V
        .V.V....V.vV
        VvvV....vVvv''')
    side = paint(cardboard(12, 10, 84291), 0, 0, '''
        ............
        .......TT...
        .......TT...
        .FFFF..TT.k.
        .FSsF..TT.v.
        .FSSF..TT.V.
        .......TT.Vv
        v....u.TTvV.
        Vv...v.TT.V.
        .VvvvVvTTvVv''')
    back = paint(cardboard(12, 12, 84292), 0, 0, '''
        ............
        ............
        ..nnnnnnnn..
        TTTTTTTTTTTT
        TTTTTTTTTTTT
        ....rrrr....
        ..rryyyyrr..
        .rryySSyyrr.
        .ryyS..SyyrV
        V..S....S..v
        v.v......V.V
        vVvv.vV.vVvv''')
    p.put((2, 0, 1, 14, 12, 15), front=front, back=back); p.put((2, 0, 2, 14, 10, 14), side=side); p.put(within=cardboard(12, 12, 84293))
    roof = worn(16, 8, ink['r'], 84294, .1, 6)
    for x in range(16):
        dot(roof, x, 0, ink['r'], 18)
        for y in (2, 5):
            dot(roof, x, y, ink['R'], 6 if (x + y) % 4 == 0 else -4)
        dot(roof, x, 7, ink['R'], -10)
    p.put(roof=roof, turned=roof.transpose(Image.Transpose.ROTATE_270), other=roof.transpose(Image.Transpose.ROTATE_90), lining=cardboard(8, 16, 84295),
          flute=art(('te' * 8)[:16], ink), slit=art('\n'.join('te' * 8), ink))

    def gable(z, x0, y0, x1, y1, look, away):
        return p.box(x0, y0, z, x1, y1, z + 1, 'slit', north=look, south=away, up='flute', down='flute')
    walls = []
    for z, look, away in ((1, '@front', 'within'), (14, 'within', '@back')):
        walls += [gable(z, 3, 9, 13, 10, look, away), gable(z, 5, 10, 11, 11, look, away), gable(z, 7, 11, 9, 12, look, away)]
    walls += [gable(1, 2, 0, 6, 9, '@front', 'within'), gable(1, 10, 0, 14, 9, '@front', 'within'), gable(1, 6, 7, 10, 9, '@front', 'within'), gable(14, 2, 0, 14, 9, 'within', '@back')]
    walls += [p.box(2, 0, 2, 3, 9.5, 14, None, west='@side', east='within'), p.box(13, 0, 2, 14, 9.5, 14, None, east='@side', west='within')]
    # The two sheets cross under the ridge, so one is a hair shorter than the other.
    p.model('playhouse', walls + [p.box(8, 12, 0, 16, 13, 16, 'flute', turn('z', -22.5, 8, 13, 8), up='turned', down='lining', east='roof', west=None), p.box(0, 12, .02, 8, 13, 15.98, 'flute', turn('z', 22.5, 8, 13, 8), up='other', down='lining', west='roof', east=None)], 'within', False)

    # What is left of it: the front with a window in it, half the roof, and a scrap or two, each torn along the flutes.
    floor = paint(cardboard(12, 10, 84296), 0, 0, '''
        ttttttt.....
        t.....ttt...
        t.FFFF...ttt
        t.FSsF.k...t
        t.FSSF.v...t
        tv.....V.v.t
        tVv..v.VvV.t
        t.VvvVvV...t
        tt......tttt
        .tttttttt...''')
    shred = roof.crop((0, 0, 10, 7)); rect(shred, 0, 6, 9, 6, ink['t']); rect(shred, 9, 0, 9, 6, ink['t']); dot(shred, 8, 5, ink['t'])
    scrap = paint(cardboard(5, 4, 84297), 0, 0, 'tttt.\nt.k.t\n..v.t\nttttt')
    p.put((0, 0, 0, 12, 1, 10), floor=floor); p.put(shred=shred, scrap=scrap, tear=art('tetetetetete', ink))
    p.model('torn_card', [p.box(0, 0, 1, 11, 1, 8, 'tear', up='@floor', down='@floor'), p.box(1, 0, 0, 7, 1, 1, 'tear', up='@floor', down='@floor'), p.box(11, 0, 2, 12, 1, 6, 'tear', up='@floor', down='@floor'), p.box(1, 0, 8, 9, 1, 10, 'tear', up='@floor', down='@floor'),
                          p.box(5, 1, 7, 15, 2, 13, 'tear', turn('y', 22.5, 10, 1, 10), up='shred', down='within'), p.box(7, 1, 13, 12, 2, 14, 'tear', turn('y', 22.5, 10, 1, 10), up=('shred', 2, 6), down='within'),
                          p.box(9.4, 0, 2, 14.4, 1, 6, 'tear', turn('z', -22.5, 14.4, 0, 4), up='scrap', down='within'), p.box(1, 0, 12, 5, 1, 15, 'tear', turn('y', -22.5, 3, 0, 13), up='scrap', down='scrap')], 'within', False)
    p.done()


def drawer():
    """The writing desk's drawer, of the desk's own dark wood, and the metalwork the crew hid in it: a plate, two coil springs, a slide and the red bar they throw."""
    p = Piece('drawer', 32); wood, red = '#6f5034', '#a83a2e'
    front = timber(12, 4, 84300, wood, along='x'); inner = tone(wood, -16)
    p.put(front=front, side=timber(12, 4, 84301, wood, along='x'), floor=timber(8, 11, 84302, inner), rim=timber(12, 1, 84303, tone(wood, 12), along='x'), edge=timber(1, 12, 84304, tone(wood, 12)), pull=art('hsd\nsdd', KNOB))
    p.model('drawer', [p.box(2, 0, 0, 14, 4, 1, 'front', up='rim', down='rim'), p.box(3, 0, 1, 4, 4, 13, None, west='side', east='side', south='edge', up='edge', down='edge'), p.box(12, 0, 1, 13, 4, 13, None, west='side', east='side', south='edge', up='edge', down='edge'),
                       p.box(4, 0, 12, 12, 4, 13, 'side', east=None, west=None, up='rim', down='rim'), p.box(4, 0, 1, 12, 1, 12, None, up='floor', down='floor'), p.box(6.5, 1.5, -1, 9.5, 2.5, 0, 'pull', south=None)], 'front', False)
    steel = {'h': '#c8cdd1', 's': '#9aa1a7', 'd': '#6c737a', 'k': '#3d4247', 'r': red, 'R': tone(red, -24), 'q': tone(red, 20)}
    p.put(plate=art('''
        hssssssh
        sksddsks
        ssdkkdss
        ssdkkdss
        ssdkkdss
        sddddddd''', steel), lip=art('sssssssd', steel), coil=art('hkhk\nskdk', steel), turns=art('hs\nkk\nhs\nkk', steel), cap=art('ss\nsd', steel), bar=art('qrrrrrrR\nrRRRRRRR', steel), end=art('q\nR', steel), slide=art('h\ns\ns\nd', steel))
    p.model('drawer_rig', [p.box(4, 1, 2, 12, 2, 8, 'lip', up='plate', down=None)] + [p.box(x, 2, 2, x + 2, 4, 6, 'cap', up='turns', down=None, west='coil', east='coil', south=None) for x in (5, 9)]
            + [p.box(4, 2, 6, 12, 4, 7, 'bar', up='bar', down=None, east='end', west='end'), p.box(7.5, 2, 2, 8.5, 2.5, 6, 'slide', up='slide', down=None, south=None, north='cap', east='lip', west='lip')], 'plate', False)
    p.done()


def rug():
    """A woven rug, red on red with a cream stitch, the pattern running on from one square to the next."""
    p = Piece('rug', 32); ink = {'r': '#9c3a31', 'R': '#842e27', 'q': '#ab463b', 'c': '#d9c39a'}
    rows = []
    for y in range(16):
        row = ''
        for x in range(16):
            a, b = min(x % 8, 8 - x % 8), min(y % 8, 8 - y % 8)
            row += 'c' if (a, b) == (4, 4) else 'q' if a + b == 0 else 'R' if a + b == 4 else 'r'
        rows.append(row)
    p.put(weave=art('\n'.join(rows), ink), fringe=art('RrRrRrRrRrRrRrRr', ink))
    p.model('rug', [p.box(0, 0, 0, 16, 1, 16, 'fringe', up='weave', down='weave')], 'weave'); p.done()


# ------------------------------------------------------------------------------------------------ the stair and its rails
def stairs():
    """White-painted sides and risers, dark treads with a worn front edge, white posts and handrails. Every box is where it was: the rail
    stands on the treads, climbs a block a block, and levels at the landing's own height."""
    p = Piece('stair', 64); white, dark = '#e6e1d6', '#5c3d25'
    riser = worn(16, 8, white, 84310, .08, 5); rect(riser, 0, 0, 15, 0, white, -34); rect(riser, 0, 7, 15, 7, white, -18); rect(riser, 0, 6, 15, 6, white, 6)
    flank = worn(16, 16, white, 84311, .08, 5); rect(flank, 0, 0, 15, 0, white, -26)
    tread = timber(16, 8, 84312, dark, along='x', rim=False); rect(tread, 0, 7, 15, 7, dark, 26); rect(tread, 0, 3, 15, 3, dark, -16); rect(tread, 0, 0, 15, 0, dark, -20)
    for x in range(4, 12):
        dot(tread, x, 7, dark, 38 if x % 3 else 30)
    p.put(riser=riser, flank=flank, tread=tread, lip=timber(16, 1, 84313, tone(dark, 14), along='x'))
    stair = [p.box(0, 0, 0, 16, 7, 16, None, north=('flank', 0, 9), south=('riser', 0, 0), east=('flank', 0, 9), west=('flank', 0, 9), down='flank'), p.box(0, 7, 0, 16, 15, 8, None, north=('flank', 0, 1), south='riser', east=('flank', 0, 1), west=('flank', 8, 1)),
             p.box(0, 7, 8, 16, 8, 16, 'lip', north=None, up='tread', down=None), p.box(0, 15, 0, 16, 16, 8, 'lip', up='tread', down=None)]
    p.model('stair', stair, 'flank')

    # The wood the hand slides along, and what holds it.
    grip = worn(24, 3, white, 84314, .08, 5); rect(grip, 0, 0, 23, 0, white, 6); rect(grip, 0, 2, 23, 2, white, -22)
    post = worn(4, 19, white, 84315, .06, 5); rect(post, 0, 0, 0, 18, white, 8); rect(post, 3, 0, 3, 18, white, -24)
    thin = worn(2, 22, white, 84316, .06, 5); rect(thin, 0, 0, 0, 21, white, 8); rect(thin, 1, 0, 1, 21, white, -24)
    panel = worn(12, 9, white, 84317, .06, 4)
    for x in range(1, 12, 3):
        rect(panel, x, 0, x, 8, white, -30); rect(panel, x + 1, 0, x + 1, 8, white, 6)
    rect(panel, 0, 0, 11, 0, white, -34)
    cap = worn(6, 6, white, 84318, .1, 5); rect(cap, 0, 0, 5, 0, white, 8); rect(cap, 0, 5, 5, 5, white, -18); rect(cap, 5, 0, 5, 5, white, -18)
    p.put(grip=grip, along=grip.transpose(Image.Transpose.ROTATE_270), post=post, thin=thin, panel=panel, cap=cap)
    broad = worn(6, 16, white, 84319, .08, 5); rect(broad, 0, 0, 0, 15, white, 8); rect(broad, 5, 0, 5, 15, white, -20)
    newel = worn(5, 17, white, 84320, .06, 5); rect(newel, 0, 0, 0, 16, white, 8); rect(newel, 4, 0, 4, 16, white, -24); p.put(broad=broad, newel=newel)
    p.model('rail', [p.box(6, 0, 1, 10, 15, 3, 'post', east='thin', west='thin', up=None, down='cap'), p.box(6, 0, 13, 10, 15, 15, 'post', east='thin', west='thin', up=None, down='cap'),
                     p.box(5, 14, 0, 11, 16, 16, 'grip', north='cap', south='cap', up='broad', down='broad'), p.box(7, 4, 2, 9, 13, 14, None, east='panel', west='panel', up='along', down='along')], 'broad')
    for top in (False, True):
        end = 16 - (7 if top else 16) * math.sqrt(2)
        parts = [p.box(13, -8, 12, 15, 11, 14, 'thin', up=None, down='cap'), p.box(13, 0, 4, 15, 14 if top else 19, 6, 'thin', up=None, down='cap'),
                 p.box(12.5, 7, end, 15.5, 9, 16, 'grip', {**turn('x', 45, 14, 8, 16), 'rescale': False}, north='cap', south='cap', up='along', down='along')]
        if top:
            parts += [p.box(12.5, 14, -11, 15.5, 16, 9, 'grip', north='cap', south='cap', up='along', down='along'), p.box(15.5, 14, -11, 16, 16, -5, 'grip', north='cap', south='cap', up='along', down='along'),
                      p.box(12, 0, -10.5, 16, 17, -5.5, None, north='post', south='post', east='newel', west='newel', up='cap', down='cap')]
        p.model('stair_rail_top' if top else 'stair_rail', parts, 'broad')
    p.done()


def states():
    """Every kind this tool draws, and the camera and the cracked plaster, whose own tools draw only the model. The other kinds' states are
    their tools' and stay as they are, and so do the order of the file and its keys."""
    now = json.loads((A / STATES).read_text()); mine = {*MODELS, 'camera', 'plaster'}; found = []
    for key in now['variants']:
        at = dict(p.split('=') for p in key.split(','))
        if at['kind'] in mine:
            now['variants'][key] = {'model': f"{NS}block/ghosts_{at['kind']}", 'y': TURN[at['facing']]}; found.append((at['kind'], at['facing']))
    assert sorted(found) == sorted((k, f) for k in mine for f in TURN), 'A kind without its four states'
    return now


def main():
    rooms(); table(); chair(); counter(); sink(); cooker(); meals()
    hat(); books(); jug(); drawing(); lamps(); beds()
    case(); monitor(); playhouse(); drawer(); rug(); stairs()
    data = {f'models/block/ghosts_{n}.json': m for n, m in MODELS.items()}
    redrawn.finish(__doc__, 'ghosts_set', PICTURES, {**data, STATES: states()}, 'the film set')


if __name__ == '__main__':
    main()

#!/usr/bin/env python3
"""The oldest props of the hotel and of the first novels' rooms, drawn again (0.4.843, docs/TEXTURES_0_4_827.md has the rule).

hotel_prop (labyrinth/HotelPropBlock.java): the piano, the typewriter, the boiler and its gauge, the breakfast tray, the desk front, the hose in its
cabinet, the photograph of closing night, the headstones and the boards over the hole in the dining room's ceiling. novel_prop
(labyrinth/NovelPropBlock.java): the film projector, the incubator, the mail slot and the shelf of files. And of the older parlors the pieces whose
pictures had been squeezed in the same way: Mr. Harrigan's casket and name stand, the seance's cupboard, letters, sitting record, album and table.

They had been plain boxes with one whole picture pressed onto each face, however small, so that a drawer front came out on a table leg and the pixels
were two to sixteen times finer than those of the wall behind, on the smallest faces finer still. Here every face has a patch of its own, as large as
itself: a pixel of the picture is a pixel of the model. The shapes are new too, each inside the room the old one took up.

Two pictures are drawn again under their old names, because the 0.4.100 review names them: block/stanley/party, which three keepsakes and
client/HotelPhotoPainter.java use as well, and block/seance_table. The Harrigan sheets keep the names the build looks for in the finished jar.

    python3 tools/draw_hotel_props.py            writes the pictures, the models and the states
    python3 tools/draw_hotel_props.py '--check'  confirms the committed files
"""
import random
from PIL import Image
from redrawn import FACES, NS, Sheet, art, finish, flat, model, part, size_of, tone
from draw_cold_room_art import rgb

HOME = 'block/hotel_props/'
FACING_Y = {'north': 0, 'east': 90, 'south': 180, 'west': 270}
PICTURES, MODELS = {}, {}


# ------------------------------------------------------------------------------------------------ strokes
def put(im, x, y, c):
    if 0 <= x < im.width and 0 <= y < im.height:
        im.putpixel((x, y), (*(rgb(c) if isinstance(c, str) else c)[:3], 255))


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


def timber(w, h, base, seed, along='x', lively=1):
    """Planed wood: long streaks, each a shade off its neighbor, and nothing finer than that."""
    rnd = random.Random(seed); im = Image.new('RGBA', (w, h)); far, wide = (w, h) if along == 'x' else (h, w)
    for v in range(wide):
        lift, u = rnd.choice((-6, -3, 0, 0, 3, 5)) * lively, 0
        while u < far:
            run, step = rnd.randint(4, 9), rnd.choice((-4, 0, 0, 4)) * lively
            for k in range(u, min(far, u + run)):
                put(im, *((k, v) if along == 'x' else (v, k)), tone(base, round(lift + step)))
            u += run
    return im


def cast(w, h, base, seed):
    """Metal or stone: one color, a shade lighter here and there."""
    rnd = random.Random(seed); im = flat(w, h, base, seed, 0)
    for _ in range(max(1, w * h // 24)):
        x, y, n, k = rnd.randrange(w), rnd.randrange(h), rnd.randint(2, 4), rnd.choice((-5, 5))
        for i in range(n):
            put(im, x + i, y, tone(base, k))
    return im


def over(im, rows, ink, x=0, y=0):
    """Lays a picture written out in letters over another; what has no color of its own leaves the one below as it is."""
    top = art(rows, ink); im.paste(top, (x, y), top)
    return im


class Piece:
    """One model with a sheet of its own; box() lays a box of it, each face named by its patch. `more` are further sheets, {letter: (picture, size)}."""
    def __init__(self, name, size=32, home=HOME, **more):
        self.name, self.boxes, self.misfits, self.on = name, [], [], {}
        self.sheets = {'s': Sheet(home + name, size), **{t: Sheet(*v) for t, v in more.items()}}

    def put(self, key, im, on='s'):
        self.sheets[on].put(key, im); self.on[key] = on; return im

    def box(self, x0, y0, z0, x1, y1, z1, all_=None, only=None, spin=None, **faces):
        lo, hi, shown = (x0, y0, z0), (x1, y1, z1), {t: {} for t in self.sheets}
        for f in only or FACES:
            spec = faces.get(f, all_)
            if spec is None:
                continue
            key, dx, dy = spec if isinstance(spec, tuple) else (spec, 0, 0); tag = self.on[key.lstrip('!')]
            (w, h), (pw, ph) = size_of(lo, hi, f), self.sheets[tag].pictures[key.lstrip('!')].size
            if dx + w > pw or dy + h > ph:
                self.misfits.append(f'{self.name}: the {f} face of {lo} to {hi} is {w:g} by {h:g}, its patch {key} {pw} by {ph}')
            else:
                shown[tag][f] = spec
        laid = {}
        for tag, own in shown.items():
            e = part(self.sheets[tag], lo, hi, only=list(own), spin=spin, **own); laid.update({f: {**v, 'texture': '#' + tag} for f, v in e['faces'].items()})
        self.boxes.append({**e, 'faces': {f: laid[f] for f in FACES if f in laid}})

    def done(self, *names, occlusion=True, render='cutout', **textures):
        assert not self.misfits, '\n'.join(self.misfits)
        PICTURES.update({v.name: v.image() for v in self.sheets.values()})
        textures.update({t: NS + v.name for t, v in self.sheets.items() if t != 's'})
        for n in names:
            MODELS[f'models/block/{n}.json'] = model(self.sheets['s'], self.boxes, particle=True, occlusion=occlusion, render=render, **textures)


def hotel(kind, *pressures):
    return [f'hotel_{kind}_{p}' for p in pressures or range(4)]


WALNUT, LIT, DEEP = '#5a3423', '#7e5236', '#341e14'
BRASS, GILT, BRONZE = '#c79c47', '#ecc878', '#80602a'


# ------------------------------------------------------------------------------------------------ the piano
def piano():
    """An upright, two blocks wide: thirteen white keys of two pixels, the black ones over them by twos and threes, cheeks at either end of them,
    an open sheet of music on the desk, turned legs, two pedals. (Seen from the front, the left and the low notes are at the far end of x.)"""
    p = Piece('piano', 80)
    ivory, gap, ebony = '#e8e0ca', '#cdc3a8', '#211d1e'
    keys = Image.new('RGBA', (26, 6))
    for x in range(26):
        for y in range(6):
            put(keys, x, y, tone(gap if x % 2 else ivory, -30 if y == 5 else 0))
    p.put('keys', keys)
    black = Image.new('RGBA', (26, 4), (0, 0, 0, 0))
    for n in range(13):
        if 'CDEFGAB'[n % 7] in 'CDFGA':
            for y in range(4):
                put(black, n * 2 + 1, y, '#3f393a' if y == 3 else ebony)
    p.put('black', black); p.put('black_end', black.crop((0, 3, 26, 4)))
    # The front in one: the foot board, two long panels under the keys, two sunk ones beside the music desk.
    front = timber(26, 28, WALNUT, 11, lively=.8)
    for x in (2, 14):
        ring(fill(front, x + 1, 18, x + 8, 24, tone(WALNUT, 6)), x, 17, x + 9, 25, LIT, DEEP)
    ring(front, 1, 1, 24, 10, LIT, DEEP); fill(front, 0, 27, 25, 27, DEEP)
    for x in (3, 19):
        ring(fill(front, x, 3, x + 3, 8, tone(WALNUT, 8)), x, 3, x + 3, 8, DEEP, LIT)
    p.put('front', front)
    p.put('end', ring(timber(9, 28, WALNUT, 13, 'y', .6), 0, 0, 8, 27, LIT, DEEP))
    p.put('lid', ring(timber(30, 10, tone(WALNUT, 8), 14, lively=.8), 0, 0, 29, 9, LIT, tone(LIT, 12)))
    p.put('lid_edge', fill(Image.new('RGBA', (30, 1)), 0, 0, 29, 0, LIT))
    fall = timber(26, 3, tone(WALNUT, -10), 16); fill(fall, 0, 0, 25, 0, LIT); fill(fall, 10, 1, 15, 1, BRASS); p.put('fall', fall)
    p.put('shelf', timber(26, 6, tone(WALNUT, 4), 17))
    slip = timber(30, 2, WALNUT, 18); fill(slip, 0, 0, 29, 0, LIT); p.put('slip', slip)
    p.put('under', timber(30, 13, tone(WALNUT, -14), 19, lively=.6))
    p.put('cheek', ring(timber(11, 3, WALNUT, 20), 0, 0, 10, 2, LIT, DEEP))
    p.put('cheek_top', timber(2, 11, tone(WALNUT, 14), 21, 'y'))
    # The back: posts and rails, the pale soundboard between them with a rib laid slantwise across each bay.
    back = timber(30, 28, '#98704a', 22, 'y', .6)
    for left in (2, 11, 21):
        for i in range(8):
            for y in range(2):
                for top in (3, 15):
                    put(back, left + i, top + 1 + i + y, '#82603f' if y == 0 else '#74543a')
    for x in (0, 1, 9, 10, 19, 20, 28, 29):
        fill(back, x, 0, x, 27, tone(WALNUT, 6 if x in (0, 9, 19, 28) else -10))
    for y in (0, 1, 13, 14, 26, 27):
        fill(back, 0, y, 29, y, tone(WALNUT, 6 if y in (0, 13, 26) else -10))
    p.put('back', back)
    leg = timber(4, 12, WALNUT, 23, 'y')
    fill(leg, 0, 0, 0, 11, LIT); fill(leg, 3, 0, 3, 11, DEEP); p.put('leg', leg)
    p.put('ring', art('aaaa\nabbd\nabbd\ndddd', {'a': LIT, 'b': tone(WALNUT, 10), 'd': DEEP}))
    p.put('brass', art('gbd\ngbd\nbdd', {'g': GILT, 'b': BRASS, 'd': BRONZE}))
    p.put('page', art("""
        wwwwwmwwwww
        wlllwmwlllw
        wnlnwmwlnnw
        wwwwwmwwwww
        wlllwmwlllw
        wlnnwmwnlnw
        wwwwwmwwwww""", {'w': '#ece5d0', 'l': '#b3a88f', 'n': '#443b36', 'm': '#cbc0a5'}))
    p.put('desk', ring(timber(13, 7, tone(WALNUT, 4), 24), 0, 0, 12, 6, LIT, DEEP))

    for x in (0, 28):
        p.box(x, 0, 8, x + 2, 28, 17, west='end', east='end', north='end', south=('back', x, 0), down='under')
    p.box(2, 0, 10, 28, 28, 17, north='front', south=('back', 2, 0), down='under')
    p.box(0, 12, -3, 30, 14, 8, 'under', north='slip', east=('cheek', 0, 1), west=('cheek', 0, 1), up=None, south=None)
    p.box(2, 14, -2, 28, 15, 4, up='!keys', north=('keys', 0, 5))
    p.box(2, 15, 0, 28, 15.6, 4, up='!black', north='black_end')
    for x in (0, 28):
        p.box(x, 14, -3, x + 2, 17, 8, up='cheek_top', west='cheek', east='cheek', north=('leg', 1, 1))
    p.box(2, 13, 4, 28, 17, 10, up='shelf', north=None)
    p.box(2, 14, 4, 28, 17, 10, north='fall')
    p.box(8, 17, 5, 22, 18, 7, up=('lid', 1, 1), north='lid_edge', south='lid_edge', east='lid_edge', west='lid_edge')
    lean = {'origin': [15, 18, 6], 'axis': 'x', 'angle': 22.5}
    p.box(8.5, 18, 6, 21.5, 25, 7, 'desk', spin=lean)
    p.box(9.5, 18, 5.6, 20.5, 25, 6, north='page', east=('page', 0, 0), west=('page', 0, 0), up=('page', 0, 0), spin=lean)
    p.box(0, 28, 7, 30, 29, 17, 'lid_edge', up='!lid', down='under')
    for x in (1, 27):
        p.box(x, 0, -2, x + 2, 12, 0, ('leg', 1, 0), up=None, down=None)
        for y in (0, 9):
            p.box(x - 1, y, -3, x + 3, y + 1, 1, ('ring', 0, 0), up='ring', down='ring')
    for x in (13, 16):
        p.box(x, 1, 7, x + 1, 2, 10, 'brass', south=None)
    p.done(*hotel('piano'))


# ------------------------------------------------------------------------------------------------ the typewriter
def typewriter():
    """A black office machine of the thirties: a space bar, three rows of keys going up by steps, the arch of the type basket, two spools, a roller
    as wide as the machine with a knob at each end, the lever at its left, and a sheet that somebody has typed the same line on again and again."""
    p = Piece('typewriter', 32)
    black, shine, deep, pin = '#2f2d31', '#55525a', '#19181a', '#a98439'
    side = ring(cast(12, 8, black, 31), 0, 0, 11, 7, shine, deep); fill(side, 2, 2, 8, 2, pin); p.put('side', side)
    back = ring(cast(12, 8, black, 32), 0, 0, 11, 7, shine, deep); ring(back, 2, 2, 9, 5, pin, pin); p.put('back', back)
    p.put('front', art("""
        kkkssssssskk
        kkssddddddsk
        kssddddddssk
        kkddddddddkk
        kkkkkkkkkkkk
        kkkkkkkkkkkk""", {'k': black, 's': '#8e9096', 'd': deep}))
    sill = cast(12, 2, black, 33); fill(sill, 0, 0, 11, 0, shine); fill(sill, 2, 1, 9, 1, pin); p.put('sill', sill)
    for row, first in enumerate((0, 1, 0)):
        im = fill(Image.new('RGBA', (12, 2)), 0, 0, 11, 1, deep)
        for x in range(first, 12, 2):
            put(im, x, 1, '#e6deca')
        if row == 0:
            put(im, 0, 1, '#a8402f')
        p.put(f'row{row}', im)
    p.put('riser', fill(Image.new('RGBA', (12, 1)), 0, 0, 11, 0, black))
    top = cast(12, 6, black, 34); fill(top, 0, 5, 11, 5, shine); fill(top, 3, 4, 8, 4, '#6e2f2a'); p.put('top', top)
    p.put('spool', art('lss\nsds\nssm', {'l': '#9b9da3', 's': '#77797f', 'm': '#595a60', 'd': '#232125'}))
    p.put('bar', art('wwwwwwww\nvvvvvvvv', {'w': '#8a7a62', 'v': '#6d5f4b'}))
    p.put('roller', art('\n'.join(''.join(c * 12) for c in 'abcd'), {'a': '#4f4d53', 'b': '#3d3b41', 'c': '#2b2a2e', 'd': '#201f22'}))
    p.put('knob', art('abb\nbbc\nbcc', {'a': '#6a676e', 'b': '#4b494f', 'c': '#2c2a2e'}))
    p.put('steel', art('ssss\nmmmm\nmmmm\ndddd', {'s': '#c5c8cb', 'm': '#9a9da1', 'd': '#6f7276'}))
    page = fill(Image.new('RGBA', (8, 8)), 0, 0, 7, 7, '#ece6d4')
    for y in (1, 3, 5):
        for x in (1, 2, 4, 5, 6) if y != 5 else (1, 2):
            put(page, x, y, '#6b655c')
    fill(page, 7, 0, 7, 7, '#d3cbb5'); p.put('page', page)
    p.put('blank', art('\n'.join(['wwwwwwwv'] * 8), {'w': '#dcd5c1', 'v': '#c7bfa9'}))

    p.box(2, 0, 3, 14, 2, 14, east=('side', 1, 6), west=('side', 0, 6), north='sill', south=('back', 0, 6), down=None, up=None)
    p.box(4, 1, 2, 12, 2, 3, 'bar', up=('bar', 0, 0), north=('bar', 0, 1), south=None)
    for row, (z0, z1) in enumerate(((3, 5), (5, 7), (7, 8))):
        p.box(2, 2, z0, 14, 3 + row, z1, up=(f'!row{row}', 0, 2 - (z1 - z0)), north=('row0', 0, 0) if row == 0 else None, east=('side', 1, 1), west=('side', 1, 1))
        if row:
            p.box(2, 2 + row, z0, 14, 3 + row, z1, north='riser')
    p.box(2, 2, 8, 14, 8, 14, north='front', south='back', east=('side', 0, 0), west=('side', 0, 0), up='!top')
    for x in (2, 11):
        p.box(x, 8, 8, x + 3, 9, 11, 'spool')
    p.box(2, 8, 11, 14, 11, 14, 'roller', east=None, west=None)
    for x in (1, 14):
        p.box(x, 8, 11, x + 1, 11, 14, 'knob')
    p.box(14, 11, 9, 15, 12, 13, 'steel')
    p.box(4, 9, 10.6, 12, 16, 11, north='page', south='blank', east=('blank', 7, 0), west=('page', 0, 0), up=('page', 0, 0))
    p.done(*hotel('typewriter'))


# ------------------------------------------------------------------------------------------------ the boiler and its gauge
IRON, IRON_LIT, IRON_DEEP, RUST = '#505452', '#727775', '#323534', '#75503a'


def plates(w, h, seed, bands, step=2):
    """Boiler plate: riveted straps round it at the rows of `bands`, rust under a rivet here and there."""
    rnd = random.Random(seed); im = cast(w, h, IRON, seed)
    for y in bands:
        fill(im, 0, y, w - 1, y, IRON_LIT); fill(im, 0, y + 1, w - 1, y + 1, tone(IRON, 8)); fill(im, 0, y + 2, w - 1, y + 2, IRON_DEEP)
        for x in range(0 if step == 2 else 1, w, step):
            put(im, x, y + 1, '#8f9592')
            if rnd.random() < .22:
                put(im, x, y + 3, RUST)
    return im


def boiler():
    """A riveted iron boiler as round as whole pixels make it: a fire door with its hinges and latch, the fire showing in its slots, the ash door under
    it, a flange in front that carries the gauge, a copper pipe up its side, the flue at the top."""
    p = Piece('boiler', 48)
    p.put('bulge', plates(8, 25, 41, (0, 11, 21))); p.put('core', plates(12, 25, 42, (0, 11, 21)))
    top = cast(14, 14, IRON, 43); ring(top, 0, 0, 13, 13, IRON_LIT, IRON_DEEP)
    for x, y in ((3, 3), (10, 3), (3, 10), (10, 10)):
        put(top, x, y, '#8f9592')
    p.put('top', top)
    foot = cast(14, 3, tone(IRON, -14), 44); fill(foot, 0, 0, 13, 0, IRON); fill(foot, 0, 2, 13, 2, IRON_DEEP); p.put('foot', foot)
    p.put('door', art("""
        llllllll
        lmmmmmmd
        lhhhhmmd
        lmmmmmsd
        lmmmmmsd
        lhhhhmmd
        lmmmmmmd
        lmemgmed
        dddddddd""", {'l': IRON_LIT, 'm': tone(IRON, 10), 'h': '#3b3f3d', 's': '#c3c7c4', 'e': '#a8481f', 'g': '#d9782e', 'd': IRON_DEEP}))
    p.put('ash', art('llllll\nldeedd\nllllll', {'l': IRON, 'd': '#1f2121', 'e': '#5e2c18'}))
    p.put('flange', art('.llll.\nlbmmbd\nlmddmd\nlmddmd\nlbmmbd\n.dddd.', {'l': IRON_LIT, 'b': '#9aa09d', 'm': IRON, 'd': IRON_DEEP, '.': IRON}))
    copper = Image.new('RGBA', (2, 19))
    for y in range(19):
        put(copper, 0, y, '#b8754c'); put(copper, 1, y, '#8d5434')
    p.put('copper', copper); p.put('collar', art('oooo\nmmmm\ndddd', {'o': '#d59a6b', 'm': '#b8754c', 'd': '#7c482c'}))
    p.put('flue', plates(6, 4, 45, (0,), 3)); p.put('flue_top', art('llllll\nlmmmmd\nlm..md\nlm..md\nlmmmmd\ndddddd', {'l': IRON_LIT, 'm': IRON, 'd': IRON_DEEP, '.': '#1b1d1d'}))

    p.box(1, 0, 1, 15, 3, 15, 'foot', up='top', down=None)
    p.box(2, 3, 2, 14, 28, 14, 'core', up=('top', 1, 1), down=None)
    p.box(4, 3, 1, 12, 27, 2, north=('bulge', 0, 1), up=('top', 3, 0), east=('core', 0, 1), west=('core', 0, 1))
    p.box(4, 3, 14, 12, 27, 15, south=('bulge', 0, 1), up=('top', 3, 13), east=('core', 0, 1), west=('core', 0, 1))
    p.box(1, 3, 4, 2, 27, 12, west=('bulge', 0, 1), up=('top', 0, 3), north=('core', 0, 1), south=('core', 0, 1))
    p.box(14, 3, 4, 15, 27, 12, east=('bulge', 0, 1), up=('top', 13, 3), north=('core', 0, 1), south=('core', 0, 1))
    p.box(4, 5, 0, 12, 14, 1, 'door', south=None, up=('foot', 0, 0), down=('foot', 0, 2))
    p.box(5, 0, .4, 11, 3, 1, north='ash', east=('foot', 0, 0), west=('foot', 0, 0))
    p.box(5, 21, 0, 11, 27, 1, 'flange', south=None)
    p.box(0, 6, 7, 1, 22, 9, 'copper', east=None, up=None, down=None)
    for y in (4, 22):
        p.box(0, y, 6, 1, y + 2, 10, 'collar', east=None, up='copper', down='copper')
    p.box(4, 28, 4, 12, 29, 12, 'foot', up=('top', 3, 3), down=None)
    p.box(5, 29, 5, 11, 32, 11, 'flue', up='flue_top', down=None)
    p.done(*hotel('boiler'))


def gauge():
    """The pressure gauge, one dial at a pixel to a pixel: green round most of it, a little amber, red at the end. The needle hangs down at the left
    when the pressure is low, stands to the upper left when it is steady, to the upper right when it rises, and in the red when it is critical."""
    way = {0: ((4, 7), (3, 8)), 1: ((4, 4), (3, 3)), 2: ((7, 4), (8, 3)), 3: ((7, 7), (8, 8))}
    arc = [(3, 9), (2, 8), (1, 7), (1, 6), (1, 5), (1, 4), (2, 3), (3, 2), (4, 1), (5, 1), (6, 1), (7, 1), (8, 2), (9, 3), (10, 4), (10, 5), (10, 6), (10, 7), (9, 8), (8, 9)]
    for state, needle in way.items():
        p = Piece(f'gauge_{state}', 32)
        dial = art("""
            ..aaaaaaaa..
            .accccccccb.
            accccccccccb
            accccccccccb
            accccccccccb
            accccccccccb
            accccccccccb
            accccccccccb
            accccccccccb
            accccccccccb
            .accccccccb.
            ..bbbbbbbb..""", {'a': GILT, 'b': BRONZE, 'c': '#ece4cc'})
        for i, at in enumerate(arc):
            put(dial, *at, '#5f8a4a' if i < 12 else '#c9973a' if i < 15 else '#b03a2c')
        for x, y in ((5, 5), (6, 5), (5, 6), (6, 6), *needle):
            put(dial, x, y, '#2a2524')
        p.put('dial', dial)
        p.put('brass', art('\n'.join(['gggggggggggg'] + ['bbbbbbbbbbbb'] * 10 + ['dddddddddddd']), {'g': GILT, 'b': BRASS, 'd': BRONZE}))
        p.put('stem', art('gbbd\ngbbd', {'g': '#c9ccce', 'b': '#9da1a4', 'd': '#6d7174'}))
        p.box(2, 4, 13, 14, 12, 16, 'brass', north=('dial', 0, 2), south=('brass', 0, 1))
        for y, row in ((3, 10), (12, 1)):
            p.box(3, y, 13, 13, y + 1, 16, 'brass', north=('dial', 1, row), south=('brass', 0, 1))
        for y, row in ((2, 11), (13, 0)):
            p.box(4, y, 13, 12, y + 1, 16, 'brass', north=('dial', 2, row), south=('brass', 0, 1))
        p.box(7, 0, 14, 9, 2, 16, ('stem', 1, 0), up=None)
        p.done(f'hotel_gauge_{state}')


# ------------------------------------------------------------------------------------------------ the breakfast tray
def meal():
    """Breakfast on a walnut tray with a raised rim: a fried egg and bacon on a round plate, fork and knife either side of it, toast in a rack,
    coffee, orange juice. (Seen from the front, the left is at the far end of x.)"""
    p = Piece('meal', 32)
    china, dim, silver, glaze, band = '#eeeae0', '#cbc4b5', '#c9cdd0', '#9fb0b0', '#8c3a34'
    p.put('floor', timber(14, 12, tone(WALNUT, 12), 51, lively=.7))
    p.put('rim', art('\n'.join(('l' * 14, 'm' * 14)), {'l': LIT, 'm': WALNUT})); p.put('rim_up', art('\n'.join('l' * 10), {'l': LIT}))
    p.put('plate', art("""
        .wwwww.
        wddddyw
        wdyyyyw
        wdyyyyw
        wdyyyyv
        wyyyyyv
        .vvvvv.""", {'w': '#dfe4e0', 'y': glaze, 'd': tone(glaze, -16), 'v': '#b9c4c2', '.': '#dfe4e0'}))
    p.put('china', art('wwwwwww\nvvvvvvv', {'w': '#c3ccca', 'v': '#a3b0ae'}))
    p.put('egg', art('wwww\nwoow\nwoqv\nwvvv', {'w': '#fcf8ee', 'o': '#efb233', 'q': '#d9942a', 'v': '#e0d9c9'}))
    p.put('bacon', art('rrprrr\nprrrpr', {'r': '#8f3a2a', 'p': '#d99a7c'}))
    p.put('toast', art('ccccc\nctttc\ncttuc\nctttc', {'c': '#b0763a', 't': '#ecc584', 'u': '#d9a860'})); p.put('crust', art('c\nc\nc\nc', {'c': '#a56c34'}))
    p.put('rack', art('sssssss', {'s': '#9ea3a7'})); p.put('rack_up', art('ssssss\nmmmmmm\nssssss', {'s': '#c9cdd0', 'm': '#9ea3a7'}))
    p.put('fork', art('sds\nsss\n.s.\n.s.\n.s.\n.m.', {'s': silver, 'm': '#9ea3a7', 'd': tone(WALNUT, 12), '.': tone(WALNUT, 12)}))
    p.put('silver', art('sssm', {'s': silver, 'm': '#8f9498'})); p.put('blade', art('s\ns\ns\nm\nk\nk', {'s': silver, 'm': '#8f9498', 'k': '#3c2f27'}))
    p.put('cup', art('wwwwv\nrrrrr', {'w': china, 'v': dim, 'r': band})); p.put('coffee', art('www\nwkw\nwwv', {'w': china, 'v': dim, 'k': '#3d2214'}))
    p.put('glass', art('gg\noo\noq\nqq', {'g': '#dfe9e8', 'o': '#e8a03a', 'q': '#cf862b'})); p.put('juice', art('oo\noq', {'o': '#f2b852', 'q': '#e8a03a'}))

    p.box(1, 0, 2, 15, 1, 14, 'floor', north=('rim', 0, 1), south=('rim', 0, 1))
    for z in (2, 13):
        p.box(1, 1, z, 15, 2, z + 1, ('rim', 0, 0), down=None)
    for x in (1, 14):
        p.box(x, 1, 3, x + 1, 2, 13, 'rim', up='rim_up', down=None, north=None, south=None)
    p.box(6, 1, 4, 13, 2, 9, 'china', up=('!plate', 0, 1), down=None)
    for z, row in ((3, 6), (9, 0)):
        p.box(7, 1, z, 12, 2, z + 1, 'china', up=('!plate', 1, row), down=None)
    p.box(8, 2, 5, 12, 2.5, 9, 'egg', up='!egg', down=None)
    p.box(7, 2, 3, 13, 2.4, 5, 'bacon', down=None)
    p.box(13, 1, 4, 14, 1.4, 10, up=('!fork', 1, 0), north='silver', east='rack', west='rack')
    p.box(5, 1, 4, 6, 1.4, 10, up='!blade', north='blade', east='rack', west='rack')
    p.box(7, 1, 10, 13, 1.5, 13, 'rack', up='rack_up', down=None)
    for z in (10.5, 12):
        p.box(7.5, 1.5, z, 12.5, 5.5, z + 1, 'toast', east='crust', west='crust', up=('toast', 0, 0), down=None)
    p.box(2, 1, 5, 5, 3, 8, 'cup', up='!coffee', down=None)
    p.box(3, 1, 4, 4, 3, 5, 'cup', south=None, down=None)
    p.box(2, 1, 10, 4, 5, 12, 'glass', up='!juice', down=None)
    p.done(*hotel('meal'))


# ------------------------------------------------------------------------------------------------ the desk in the lobby
def reception():
    """One cell of the front desk, in the tones and at the heights of the counter it stands in a row with (tools/generate_stanley_hotel_assets.py):
    two raised panels, a brass kick plate, an overhanging top whose grain and light edge run on into the counter's. On it the brass bell, where a
    hand finds it, and the closed register."""
    p = Piece('reception', 48)
    wood, lit, deep = '#583422', '#784c30', '#341e14'
    front = timber(16, 14, wood, 61, 'y', .7)
    for x in (1, 9):
        ring(front, x, 0, x + 5, 9, lit, deep)
    fill(front, 0, 11, 15, 11, GILT); fill(front, 0, 12, 15, 13, '#cca048'); p.put('front', front)
    p.put('side', timber(13, 14, wood, 62, 'y', .7)); p.put('back', timber(16, 14, wood, 63, 'y', .7))
    top = timber(16, 16, wood, 65, 'y', .7); fill(top, 0, 0, 15, 0, '#825636'); fill(top, 0, 15, 15, 15, deep); p.put('top', top)
    p.put('edge', art('l' * 16 + '\n' + 'w' * 16, {'l': '#825636', 'w': wood}))
    p.put('felt', art('bbbb\nbbbb\nbbbb\nbbbb', {'b': '#2b1a13'}))
    p.put('dome', art('.gg.\ngGbb\ngbbd\n.bd.', {'G': '#fff0bd', 'g': GILT, 'b': '#cca048', 'd': BRONZE, '.': '#2b1a13'}))
    p.put('dome_side', art('ggb\nbbd', {'g': GILT, 'b': '#cca048', 'd': BRONZE})); p.put('knob', art('g', {'g': GILT}))
    cover = ring(cast(6, 8, '#6d2320', 66), 0, 0, 5, 7, '#8c3530', '#4a1613'); ring(cover, 2, 2, 4, 4, BRASS, BRASS); fill(cover, 3, 3, 3, 3, '#6d2320'); p.put('cover', cover)
    p.put('binding', art('rrrrrrrr', {'r': '#5a1c19'})); p.put('board', cast(6, 8, '#5a1c19', 67)); p.put('pages', art('wvwvwvwv'.replace('w', 'p') + '\n' + 'pppppppp', {'p': '#e2d8bd', 'v': '#cbbf9f'}))

    p.box(0, 0, 3, 16, 14, 16, 'side', north='front', south='back', up=None, down=None)
    p.box(0, 14, 0, 16, 16, 16, 'edge', up='top', down='top')
    p.box(10, 16, 4, 14, 17, 8, 'felt', down=None)
    p.box(10.5, 17, 4.5, 13.5, 19, 7.5, 'dome_side', up=('dome', 0, 0), down=None)
    p.box(11.5, 19, 5.5, 12.5, 20, 6.5, 'knob', down=None)
    bound(p, 2, 16, 5, 8, 18, 13)
    p.done(*hotel('reception'))


# ------------------------------------------------------------------------------------------------ the hose
def hose_rack():
    """The fire hose in its open steel cabinet: one length of it led down from the valve and up again over its two pins, and at the end of it, hanging
    at the right, the brass nozzle. It is the brown canvas of the hose that leaves the rack at night (textures/entity/hotel_hose.png)."""
    p = Piece('hose_rack', 32)
    steel, lit, deep = '#8c9194', '#b9bec0', '#5f6467'
    canvas, high, low = '#63492f', '#80613f', '#3b2b1d'
    p.put('inside', ring(cast(16, 16, '#565b5e', 71), 1, 1, 14, 14, '#3b3f42', '#686d70'))
    p.put('back', ring(cast(16, 16, steel, 72), 0, 0, 15, 15, lit, deep)); p.put('side', ring(cast(6, 16, steel, 73), 0, 0, 5, 15, lit, deep))
    p.put('wall', cast(5, 16, '#666b6e', 74)); p.put('shelf', cast(16, 6, '#7b8083', 75))
    p.put('lip', art('l' * 14, {'l': lit})); p.put('jamb', art('\n'.join('l' * 16), {'l': lit}))
    ink = {'h': high, 'm': canvas, 'l': low, 'd': tone(low, -18)}
    p.put('strand', art('\n'.join(['hm'] * 10), ink)); p.put('flank', art('\n'.join(['ml'] * 10), {'m': tone(canvas, -14), 'l': low}))
    p.put('under', art('hmmmm\ndllld', ink)); p.put('over', art('mhhhl\nhmmmm', ink)); p.put('flat', art('hhhhh\nmmmmm', ink))
    p.put('pin', art('ls\nsd', {'l': '#dfe2e4', 's': steel, 'd': deep}))
    p.put('brass', art('gbd\nbbd\ngbd\ngbd\ngbd\nggb', {'g': GILT, 'b': BRASS, 'd': BRONZE}))

    p.box(0, 0, 15, 16, 16, 16, 'shelf', north='inside', south='back', east=('side', 0, 0), west=('side', 5, 0))
    p.box(0, 0, 10, 1, 16, 15, 'wall', north='jamb', south=None, up='jamb', down='jamb', west=('side', 0, 0))
    p.box(15, 0, 10, 16, 16, 15, 'wall', north='jamb', south=None, up='jamb', down='jamb', east=('side', 1, 0))
    for y in (0, 15):
        p.box(1, y, 10, 15, y + 1, 15, 'shelf', north='lip', south=None, east=None, west=None)
    for x, y0, y1 in ((13, 4, 14), (10, 4, 12), (7, 4, 12), (4, 4, 12), (1, 8, 12)):
        p.box(x, y0, 11, x + 2, y1, 13, 'flank', north='strand', south=None, up=None, down=None)
    for x in (10, 4):
        p.box(x, 2, 11, x + 5, 4, 13, 'flat', north='under', south=None, east='flank', west='flank')
    for x in (7, 1):
        p.box(x, 12, 11, x + 5, 14, 13, 'flat', north='over', south=None, east='flank', west='flank')
        p.box(x + 2, 11, 10.5, x + 3, 12, 15, only=('north', 'east', 'west', 'down'), north='pin', east='shelf', west='shelf', down='jamb')
    p.box(13, 14, 11, 15, 15, 13, ('brass', 0, 0), up=None, down=None)
    p.box(1, 6, 11, 3, 8, 13, 'brass', up=None)
    p.box(1.5, 2, 11.5, 2.5, 6, 12.5, ('brass', 0, 2), up=None)
    p.done(*hotel('hose_rack'))


# ------------------------------------------------------------------------------------------------ the stones in the snow
STONE, STONE_LIT, STONE_DEEP, MOSS, LICHEN = '#8b8e89', '#acafa8', '#666a66', '#5f6d3c', '#a49c68'


def mossy(im, seed, high):
    """Moss climbs up to `high` pixels from the foot in clumps a few pixels wide; a patch or two of lichen above it."""
    rnd = random.Random(seed)
    for _ in range(im.width * im.height // 50):
        x, y = rnd.randrange(1, im.width - 1), rnd.randrange(1, im.height - 1)
        if im.getpixel((x, y))[3]:
            put(im, x, y, LICHEN)
    x = 0
    while x < im.width:
        wide, up, c = rnd.randint(2, 4), rnd.choice((0, high // 2, high)), tone(MOSS, rnd.choice((-8, 0, 6)))
        for k in range(x, min(im.width, x + wide)):
            for y in range(up - (up > 1 and k in (x, x + wide - 1))):
                put(im, k, im.height - 1 - y, tone(c, 10) if y == up - 1 else c)
        x += wide
    return im


def cut(im, x0, x1, y):
    """A line cut into the stone: its groove dark, the lower lip of it catching the light."""
    fill(im, x0, y, x1, y, '#565a57'); fill(im, x0, y + 1, x1, y + 1, STONE_LIT)


def stone(look, tops, seed, lines, chip=None):
    """A stone four pixels thick on its plinth. `tops` are the steps of its head: from x, to x, height, the lowest first; `lines` what is cut into it."""
    p = Piece(f'headstone_{look}', 32); high = tops[-1][2]
    pictures = []
    for front in (True, False):
        im = cast(10, high - 2, STONE, seed + front)
        def solid(x, y):
            at, up = (12 - x if front else x + 3), high - 1 - y
            return any(x0 <= at < x1 and up < h for x0, x1, h in tops)
        for x in range(10):
            for y in range(high - 2):
                if not solid(x, y - 1) or not solid(x - 1, y):
                    put(im, x, y, STONE_LIT)
                elif not solid(x + 1, y):
                    put(im, x, y, STONE_DEEP)
        pictures.append(im)
    for x0, x1, y in lines:
        cut(pictures[0], x0, x1, y)
    p.put('face', mossy(pictures[0], seed + 2, 2)); p.put('rear', mossy(pictures[1], seed + 3, 4))
    edge = cast(4, high - 2, STONE, seed + 4); fill(edge, 0, 0, 0, high - 3, STONE_LIT); fill(edge, 3, 0, 3, high - 3, STONE_DEEP); p.put('edge', mossy(edge, seed + 5, 3))
    foot = cast(14, 2, tone(STONE, -6), seed + 6); fill(foot, 0, 0, 13, 0, STONE); p.put('foot', mossy(foot, seed + 7, 1))
    step = cast(14, 8, tone(STONE, 6), seed + 8); rnd = random.Random(seed)
    for _ in range(5):                                                                          # clumps of it along the front and the back of the step
        x, y, wide = rnd.randrange(12), rnd.choice((0, 6)), rnd.randint(2, 4); fill(step, x, y, x + wide - 1, y + 1, tone(MOSS, rnd.choice((-8, 0, 6))))
    p.put('step', step); p.put('top', cast(10, 4, STONE_LIT, seed + 9))

    p.box(1, 0, 4, 15, 2, 12, 'foot', up='step', down=None)
    low = 2
    for x0, x1, h in tops:
        p.box(x0, low, 6, x1, h, 10, ('edge', 0, high - h), north=('face', 13 - x1, high - h), south=('rear', x0 - 3, high - h), up='top', down=None)
        low = h
    if chip:
        p.box(*chip, ('step', 2, 2), down=None)
    p.done(f'hotel_headstone_{look}')


def headstones():
    """Four looks for one key, laid by chance: a round head, a shouldered one, one whose corner broke off and lies at its foot, a low square one."""
    stone(0, ((3, 13, 16), (4, 12, 17), (5, 11, 18)), 81, ((2, 7, 5), (3, 6, 8)))
    stone(1, ((3, 13, 15), (4, 12, 16), (5, 11, 19), (6, 10, 20)), 91, ((3, 6, 4), (2, 7, 8), (2, 6, 11)))
    stone(2, ((3, 13, 12), (3, 11, 13), (3, 9, 15), (3, 7, 16)), 101, ((3, 7, 6), (2, 6, 9)), chip=(9, 2, 4, 12, 3, 6))
    stone(3, ((3, 13, 13),), 111, ((2, 7, 3), (2, 7, 6)))


# ------------------------------------------------------------------------------------------------ the boards over the hole
def patch():
    """What closes the hole between the dining room and Room 217: from below, three pale boards nailed across the coffer where its plaster came down,
    from above, new boards let into the dark floor. It fills its cell, so that nobody sees past it."""
    p = Piece('patch', 32)
    pine, seam, nail = '#c6a676', '#7d6240', '#5b5753'
    top = timber(16, 16, pine, 121, lively=1.2)
    for y, joint in ((0, None), (4, 9), (8, None), (12, 5)):
        fill(top, 0, y, 15, y, tone(pine, 16)); fill(top, 0, y + 3, 15, y + 3, seam)
        if joint:
            fill(top, joint, y, joint, y + 2, seam)
    for x, y in ((1, 1), (14, 1), (1, 5), (7, 5), (11, 5), (14, 5), (1, 9), (14, 9), (3, 13), (7, 13), (14, 13)):
        put(top, x, y, nail)
    p.put('top', top)
    for n, seed in enumerate((122, 123, 124)):
        board = timber(15, 4, tone(pine, (4, -8, 0)[n]), seed, lively=1.2); fill(board, 0, 0, 14, 0, tone(pine, 18)); fill(board, 0, 3, 14, 3, tone(pine, -30))
        for x in (1, 13):
            put(board, x, 1, nail)
        p.put(f'board{n}', board)
    # What is left of the coffer: its border, broken off unevenly, and the dark of the hole with a lath or two across it.
    hole = cast(16, 16, '#e6dec6', 125); ring(hole, 1, 1, 14, 14, '#f4eedc', '#beb498')
    for y, (x0, x1) in enumerate(((5, 9), (3, 12), (3, 13), (2, 13), (2, 12), (3, 12), (3, 13), (2, 13), (2, 12), (3, 13), (3, 12), (6, 11)), 2):
        fill(hole, x0, y, x1, y, '#59452f' if y in (6, 11) else '#2b221b'); put(hole, x0 - 1, y, '#a89e84'); put(hole, x1 + 1, y, '#cfc5aa')
    p.put('hole', hole)
    side = timber(16, 16, '#6d4d30', 127, lively=.8); fill(side, 0, 0, 15, 0, tone(pine, 10)); fill(side, 0, 1, 15, 1, pine); fill(side, 0, 2, 15, 2, seam)
    fill(side, 0, 13, 15, 13, '#2f261e'); fill(side, 0, 14, 15, 15, '#ddd4bb'); p.put('side', side)

    p.box(0, 1, 0, 16, 16, 16, 'side', up='top', down='hole')
    for n, (x0, z0) in enumerate(((0, 1), (1, 6), (0, 11))):
        p.box(x0, 0, z0, x0 + 15, 1, z0 + 4, (f'board{n}', 0, 2), down=f'board{n}', up=None)
    p.done(*hotel('patch'))


# ------------------------------------------------------------------------------------------------ the photograph of closing night
FLOOR = '#6a6555'   # client/HotelPhotoPainter.java lays this very color under the guest it adds


def party():
    """Closing night, 1921, a pixel of the wall to a cell of the picture (two of its own pixels): the ballroom with its chandelier and the orchestra on
    its platform, two rows of guests in evening dress, and a row of them sitting on the floor in front. In that row one place is empty and the
    floor there is polished. HotelPhotoPainter puts a guest who has died into it, at x 28 to 36 and y 38 to 55."""
    im = Image.new('RGBA', (32, 32))
    ring(fill(im, 0, 0, 31, 31, WALNUT), 0, 0, 31, 31, LIT, DEEP); ring(im, 1, 1, 30, 30, tone(WALNUT, 8), tone(WALNUT, -8)); fill(im, 13, 30, 18, 30, BRASS)
    ring(fill(im, 2, 2, 29, 29, '#d9ceb0'), 2, 2, 29, 29, '#b6aa8c', '#e6dcc2')
    fill(im, 4, 4, 27, 19, '#9a9077'); fill(im, 4, 4, 27, 4, '#aea386'); fill(im, 4, 5, 27, 5, '#857b64')
    for x in (4, 25):                                                                           # tall windows with the night in them
        fill(im, x, 7, x + 2, 13, '#aea386'); fill(im, x + 1, 7, x + 1, 13, '#4a4438')
    over(im, """
        ........l........
        kkkkkkl.l.lkkkkkk
        kfkkfklllllkfkkfk
        kdgkdk.l.l.kdkbdk
        kdkgdk.....kdkbdk""", {'k': '#5a5241', 'f': '#bda983', 'd': '#2f2923', 'g': '#d8b765', 'b': '#8a6236', 'l': '#f1e8cd'}, 8, 4)

    def behind(x, hair, skin, coat):
        fill(im, x, 9, x + 1, 9, hair); fill(im, x, 10, x + 1, 11, skin); fill(im, x - 1, 12, x + 2, 14, coat)

    def standing(x, hair, skin, coat, gown):
        """Four cells wide; a man in tails with a white shirt front, or a woman in a long dress, her arms bare."""
        fill(im, x + 1, 11, x + 2, 11, hair); fill(im, x + 1, 12, x + 2, 13, skin); fill(im, x, 14, x + 3, 19, coat); fill(im, x + 3, 15, x + 3, 19, tone(coat, -12))
        if gown:
            fill(im, x, 14, x, 16, skin); fill(im, x + 3, 14, x + 3, 16, tone(skin, -24)); fill(im, x + 1, 14, x + 2, 14, skin)
        else:
            fill(im, x + 1, 14, x + 2, 14, shirt); put(im, x + 1, 15, shirt); fill(im, x + 1, 18, x + 1, 19, tone(coat, 10))

    def sitting(x, hair, skin, coat, gown):
        """On the floor in front, the legs folded or the skirt spread out round her."""
        fill(im, x + 1, 19, x + 2, 19, hair); fill(im, x + 1, 20, x + 2, 21, skin); fill(im, x, 22, x + 3, 25, coat); fill(im, x + 3, 23, x + 3, 25, tone(coat, -12))
        if gown:
            fill(im, x, 22, x, 24, skin); fill(im, x + 3, 22, x + 3, 24, tone(skin, -24)); fill(im, x + 1, 22, x + 2, 22, skin)
            fill(im, max(4, x - 1), 25, min(27, x + 4), 26, coat); fill(im, max(4, x - 1), 26, min(27, x + 4), 26, tone(coat, -18))
        else:
            fill(im, x + 1, 22, x + 2, 22, shirt); put(im, x + 1, 23, shirt); fill(im, max(4, x - 1), 26, min(27, x + 4), 26, tone(coat, 12)); fill(im, x + 1, 25, x + 2, 25, skin)

    light, warm, shirt = '#d3c096', '#b89f76', '#e6dcc2'
    black, brown, white, sand, slate = '#2f2923', '#4d4234', '#dcd1b2', '#b3a583', '#7b715c'
    for x, hair, coat in ((9, '#3b332a', slate), (14, '#8b7b5c', black), (19, '#3b332a', brown), (24, '#5f523d', black)):
        behind(x, hair, warm, tone(coat, -6))
    for x, hair, skin, coat, gown in ((6, '#3b332a', light, black, 0), (11, '#5f523d', light, white, 1), (16, '#3b332a', warm, black, 0), (21, '#a08c66', light, sand, 1)):
        standing(x, hair, skin, coat, gown)
    fill(im, 4, 20, 27, 27, '#575243'); fill(im, 13, 20, 18, 27, FLOOR); fill(im, 13, 20, 13, 27, '#7b7663')
    for x, hair, skin, coat, gown in ((4, '#6b5c43', light, sand, 1), (9, '#3b332a', light, black, 0), (19, '#3b332a', light, white, 1), (24, '#5f523d', warm, black, 0)):
        sitting(x, hair, skin, coat, gown)
    return im.resize((64, 64), Image.Resampling.NEAREST)


def photo():
    """The photograph on the ballroom's wall, two blocks high and wide, in a walnut frame."""
    PICTURES['block/stanley/party'] = party()
    p = Piece('photo', 48)
    p.put('frame', ring(timber(32, 32, WALNUT, 131), 0, 0, 31, 31, LIT, DEEP)); p.put('edge', timber(32, 3, WALNUT, 132)); p.put('end', timber(3, 32, WALNUT, 133, 'y'))
    p.box(0, 0, 13, 32, 32, 16, 'edge', north='frame', south='frame', east='end', west='end')
    # The ballroom's sconces do not reach it: seen from the floor it was a dark square, and the story turns on who is in it.
    p.boxes.append({'from': [1, 1, 12.8], 'to': [31, 31, 13], 'faces': {'north': {'uv': [0, 0, 16, 16], 'texture': '#photo',
                                                                              'neoforge_data': {'block_light': 10, 'sky_light': 0}}}})
    p.done(*hotel('photo'), photo=NS + 'block/stanley/party')


# ------------------------------------------------------------------------------------------------ the dining room's tables
LINEN, SILVER, SILVER_LIT = '#e8e4d8', '#a4a8ac', '#d3d6d6'


def damask():
    """The cloth from above: white woven on white, a line along its border, and the two creases it was ironed with."""
    im = flat(16, 16, LINEN, 846, 0)
    for y in range(16):
        for x in range(16):
            a, b = min(x, 15 - x), min(y, 15 - y)
            lift = -9 if min(a, b) == 1 else 0 if min(a, b) == 0 else -5 if (a + b) % 4 == 0 else 0
            put(im, x, y, tone(LINEN, lift + (4 if x == 7 or y == 7 else -4 if x == 8 or y == 8 else 0)))
    return im


def drop(folds):
    """One side of it, from the table's edge down to the corners' tips. Each fold is (where, how wide, how far down it begins): a lit ridge, and the shade it
    throws beside it, deepest at the hem."""
    im = flat(16, 14, tone(LINEN, -6), 852, 0)
    for x in range(16):
        put(im, x, 0, tone(LINEN, 4))
    for at, wide, top in folds:
        for y in range(top, 14):
            deep = min(1, (y - top + 2) / 6)
            put(im, at, y, tone(LINEN, 5))
            for k in range(1, wide + 1):
                if at + k < 16:
                    put(im, at + k, y, tone(LINEN, round((-46 if k == 1 else -26) * deep)))
    for x in range(16):
        y = 13 if x < 3 or x > 12 else 11
        put(im, x, y, tone(im.getpixel((x, y))[:3], -16))
    return im


def tables():
    """A table for two in the dining room under a white cloth that hangs over its edges, longest at the corners, and shows the feet of four walnut legs. Cleared,
    or laid with two places around a candle: what the guest is served lies on the plate to the south, and then what is left of it. (0.4.846. It had been one
    whole cube of cloth, and the cleared ones read as crates.)"""
    for name, stage in (('table', None), ('table_set_0', 0), ('table_set_1', 1), ('table_set_2', 2)):
        p = Piece(name, 48 if stage is None else 64)
        cloth = damask()
        if stage is not None:
            for z in (3, 12):  # a fork and a knife beside each plate
                for x in (3, 12):
                    fill(cloth, x, z - 2, x, z + 1, SILVER); put(cloth, x, z - 2 if z == 3 else z + 1, SILVER_LIT); fill(cloth, x + 1, z - 1, x + 1, z + 1, tone(LINEN, -18))
        p.put('top', cloth)
        p.put('drop_0', drop(((1, 1, 3), (4, 2, 2), (8, 1, 4), (11, 2, 2), (14, 1, 3)))); p.put('drop_1', drop(((0, 2, 3), (4, 1, 5), (6, 2, 2), (10, 1, 3), (13, 1, 2))))
        p.put('leg', timber(2, 4, WALNUT, 849, 'y')); p.put('hem', flat(3, 3, tone(LINEN, -34), 850, 0))
        if stage is not None:
            p.put('plate', art("""
                .www.
                wssow
                wsssw
                wsssw
                .www.""", {'w': '#faf8f1', 's': '#dedcd4', 'o': '#cdcbc3'})); p.put('rim', flat(5, 1, '#d5d1c5', 851, 0))
            p.put('wax', art('ww\nww\nwv', {'w': '#f3ecd6', 'v': '#ddd3b8'})); p.put('wax_up', art('ww\nwv', {'w': '#f8f2df', 'v': '#e4dabf'}))
            p.put('brass', art('ggb\ngbb\nbbd', {'g': GILT, 'b': BRASS, 'd': BRONZE})); p.put('wick', art('o\ny', {'y': '#fff0b0', 'o': '#ffb04a'}))
            p.put('glass', art('kg\ngg', {'g': '#b9cbd0', 'k': '#eef6f7'})); p.put('glass_up', art('gg\ngw', {'g': '#e6f0f1', 'w': '#9fb4ba'}))
            if stage == 1:
                p.put('meat', art('mnm\nnmm', {'m': '#7c4526', 'n': '#955a31'})); p.put('green', art('gh\nhg', {'g': '#4f7a34', 'h': '#6a9444'})); p.put('potato', art('p', {'p': '#dfc36f'}))
            if stage == 2:
                p.put('crumb', art('c', {'c': '#a37d52'})); p.put('done', art('f\nf\nf', {'f': SILVER}))
        sides = {'north': 'drop_0', 'south': 'drop_0', 'east': 'drop_1', 'west': 'drop_1'}
        p.box(0, 4, 0, 16, 16, 16, up='top', **sides)
        for x in (0, 13):  # the four tips of the cloth, each folded around its corner; a side's picture runs from the left of whoever looks at it
            for z, f in ((0, 'north'), (15, 'south')):
                p.box(x, 2, z, x + 3, 4, z + 1, 'hem', up=None, **{f: (sides[f], x if f == 'south' else 13 - x, 12)}, **{'west' if x == 0 else 'east': None})
        for z in (0, 13):
            for x, f in ((0, 'west'), (15, 'east')):
                p.box(x, 2, z, x + 1, 4, z + 3, 'hem', up=None, **{f: (sides[f], z if f == 'west' else 13 - z, 12)}, **{'north' if z == 0 else 'south': None, 'down': None})
        for x in (2, 12):
            for z in (2, 12):
                p.box(x, 0, z, x + 2, 4, z + 2, 'leg', up=None)
        if stage is not None:
            for z in (1, 10):  # a plate is round: a wide box with a narrow one before and behind it
                p.box(5, 16, z + 1, 10, 16.5, z + 4, 'rim', up=('plate', 0, 1), down=None)
                p.box(6, 16, z, 9, 16.5, z + 1, 'rim', up=('plate', 1, 0), down=None, south=None); p.box(6, 16, z + 4, 9, 16.5, z + 5, 'rim', up=('plate', 1, 4), down=None, north=None)
            for x, z in ((2, 6), (12, 8)):  # each glass stands by its own knife
                p.box(x, 16, z, x + 2, 16.4, z + 2, 'glass', up='glass_up', down=None); p.box(x + .6, 16.4, z + .6, x + 1.4, 17.6, z + 1.4, 'glass', up=None, down=None)
                p.box(x, 17.6, z, x + 2, 19.6, z + 2, 'glass', up='glass_up')
            p.box(6, 16, 6.5, 9, 16.6, 9.5, 'brass', down=None)
            p.box(6.5, 16.6, 7, 8.5, 19.6, 9, 'wax', up='wax_up', down=None)
            p.box(7, 19.6, 7.5, 8, 21.6, 8.5, 'wick', down=None)
            p.boxes[-1]['shade'] = False
            for f in p.boxes[-1]['faces'].values():
                f['neoforge_data'] = {'block_light': 15, 'sky_light': 0}
            if stage == 1:
                p.box(6, 16.5, 12, 9, 17.3, 14, 'meat', down=None); p.box(6, 16.5, 11, 8, 17, 12, 'green', down=None); p.box(8, 16.5, 11, 9, 17.3, 12, 'potato', down=None)
            if stage == 2:
                for x, z in ((6, 11), (8, 13)):
                    p.box(x, 16.5, z, x + 1, 16.8, z + 1, 'crumb', down=None)
                p.box(7, 16.5, 11, 8, 16.8, 14, up='done')
        p.done(f'stanley_{name}')


# ------------------------------------------------------------------------------------------------ the film projector
OLIVE, OLIVE_LIT, OLIVE_DEEP = '#757b6b', '#929983', '#4a5146'
STEEL, STEEL_LIT, STEEL_DEEP = '#8f9498', '#c3c8ca', '#5d6266'


def projector():
    """A film projector that looks north: lens in front, lamp house behind with its slots, knobs on the side where a hand works it, and on two arms the
    reels, each two steel plates with the dark film between them, one ahead at the west and one behind at the east."""
    p = Piece('projector', 32)
    side = ring(cast(10, 7, OLIVE, 141), 0, 0, 9, 6, OLIVE_LIT, OLIVE_DEEP)                      # the west side, front at the left
    over(side, """
        kkk...
        kkk...
        ......
        .r.a..""", {'k': '#22282a', 'r': '#9c4436', 'a': '#c79c47'}, 2, 2); put(side, 2, 2, '#5b6a6c'); p.put('side', side)
    plain = ring(cast(10, 7, OLIVE, 142), 0, 0, 9, 6, OLIVE_LIT, OLIVE_DEEP); slots = plain.copy()
    for im, x0, x1 in ((plain, 5, 7), (slots, 2, 5)):
        for y in (2, 4):
            fill(im, x0, y, x1, y, '#22282a'); fill(im, x0, y + 1, x1, y + 1, OLIVE_LIT)
    p.put('plain', plain); fill(slots, 7, 2, 8, 4, '#c9bf9c'); fill(slots, 7, 3, 8, 3, '#8f8567'); p.put('slots', slots)
    front = ring(cast(10, 7, OLIVE, 143), 0, 0, 9, 6, OLIVE_LIT, OLIVE_DEEP)
    over(front, '.kkkk.\nkkkkkk\nkkkkkk\nkkkkkk\nkkkkkk\n.kkkk.', {'k': '#363b34'}, 2, 1); p.put('front', front)
    p.put('top', ring(cast(10, 10, tone(OLIVE, 6), 144), 0, 0, 9, 9, OLIVE_LIT, OLIVE))
    p.put('foot', art('l' * 12 + '\n' + 'd' * 12, {'l': '#5b6157', 'd': '#363b34'})); p.put('foot_top', cast(12, 10, '#666c5e', 145))
    p.put('lens', art("""
        dlsd
        lbgk
        sbbk
        dkkd""", {'l': STEEL_LIT, 's': STEEL, 'd': STEEL_DEEP, 'b': '#4f7580', 'g': '#c4dde0', 'k': '#26383f'}))
    p.put('barrel', art('llll\nssss\nssss\ndddd', {'l': STEEL, 's': '#6a7074', 'd': '#3d4245'}))
    p.put('reel', art("""
        ..lll..
        .lsssd.
        lskskss
        lsshssd
        lskskss
        .ssssd.
        ..ddd..""", {'l': STEEL_LIT, 's': STEEL, 'd': STEEL_DEEP, 'k': '#352c27', 'h': '#dfe3e4'}))
    p.put('tread', art('\n'.join(['sks'] * 7), {'s': '#a5aaae', 'k': '#352c27'}))
    p.put('arm', art('ls\nls\nls\nls\nld', {'l': OLIVE_LIT, 's': OLIVE, 'd': OLIVE_DEEP}))
    p.put('vent', art('lkkl\nllll\nlkkl\nllll', {'l': OLIVE_LIT, 'k': '#22282a'}))

    p.box(2, 0, 3, 14, 2, 13, 'foot', up='foot_top', down=None)
    p.box(3, 2, 3, 13, 9, 13, north='front', south='slots', west='side', east='plain', up='top')
    p.box(6, 3, 1, 10, 7, 3, 'barrel', north='lens', south=None)
    p.box(6, 9, 8, 10, 10, 12, 'vent', down=None)
    for x, z, arm, low in ((3, 1, 6, 9), (10, 6, 9, 10)):                                      # a reel seven pixels across, laid in five rows
        for y0, y1, cut_ in ((0, 1, 2), (1, 2, 1), (2, 5, 0), (5, 6, 1), (6, 7, 2)):
            p.box(x, 9 + y0, z + cut_, x + 3, 9 + y1, z + 7 - cut_, 'tread', east=('reel', cut_, 7 - y1), west=('reel', cut_, 7 - y1),
                  up='tread' if y0 >= 2 else None, down='tread' if y1 <= 5 else None)
        p.box(arm, low, z + 3, arm + 1, 13, z + 4, 'arm', down=None)
    p.done('novel_projector')


# ------------------------------------------------------------------------------------------------ the ward's incubator
def incubator():
    """Empty: an enamel cabinet with a dial, a lamp and two knobs, a made-up mattress, and a clear hood in a white frame with two round ports for the
    hands. Its picture lies with the ward's own (block/night_ward/), as client/NightWardVisualProof.java asks of everything that stands there."""
    p = Piece('incubator', 48, 'block/night_ward/')
    white, lit, deep, teal, dark = '#d9ddd2', '#f0ecdc', '#a9b4ab', '#7c9591', '#435e5e'
    front = ring(cast(14, 5, white, 151), 0, 0, 13, 4, lit, deep)
    over(front, """
        tttttt.......
        ttgttt.kk.r..
        ggtggg.kk.a..""", {'t': dark, 'g': '#9fd0a8', 'k': teal, 'r': '#ad5551', 'a': '#c9a24b'}, 1, 1); p.put('front', front)
    p.put('side', ring(cast(14, 5, white, 152), 0, 0, 13, 4, lit, deep)); back = ring(cast(14, 5, white, 153), 0, 0, 13, 4, lit, deep)
    for x in (4, 6, 8):
        fill(back, x, 1, x, 3, teal)
    p.put('back', back); p.put('kick', cast(12, 1, dark, 154)); p.put('under', cast(14, 14, deep, 155))
    p.put('rail', art('l' * 14 + '\n' + 'w' * 14, {'l': lit, 'w': white})); p.put('tray', ring(cast(14, 14, white, 156), 0, 0, 13, 13, lit, white))
    sheet = cast(12, 12, '#e5e2d3', 157); fill(sheet, 0, 7, 11, 7, '#c6caba'); fill(sheet, 0, 8, 11, 11, '#a9c2bd'); fill(sheet, 0, 9, 11, 9, '#bcd1cb')
    ring(sheet, 2, 1, 9, 4, '#f7f3e6', '#c6caba'); p.put('sheet', sheet); p.put('hem', art('wwwwwwwbbbbb', {'w': '#cfcdbd', 'b': '#8fa9a4'}))
    def film(w, h, *streak):
        """Clear plastic: a faint tint, and one streak of light slantwise across it."""
        im = Image.new('RGBA', (w, h), (190, 220, 212, 44))
        for x, y in streak:
            im.putpixel((x, y), (236, 248, 242, 130)); im.putpixel((x + 1, y), (236, 248, 242, 130))
        return im
    p.put('pane', film(12, 7, (9, 0), (8, 1), (7, 2)))
    ports = film(12, 7)
    for x in (1, 7):
        over(ports, '.tt.\nt..d\nt..d\n.dd.', {'t': '#8fb0ab', 'd': teal}, x, 2)
    p.put('ports', ports); lid = film(12, 12, (8, 1), (7, 2), (6, 3), (5, 4))
    p.put('lid', lid); p.put('post', art('\n'.join('l' * 14), {'l': lit}))

    p.box(2, 0, 2, 14, 1, 14, 'kick', up=None, down=None)
    p.box(1, 1, 1, 15, 6, 15, 'side', north='front', south='back', up='tray', down='under')
    p.box(2, 6, 2, 14, 7, 14, 'hem', up='!sheet', down=None)
    for x in (1, 14):
        for z in (1, 14):
            p.box(x, 6, z, x + 1, 14, z + 1, 'post', up=None, down=None)
    for z in (1, 14):
        p.box(1, 14, z, 15, 15, z + 1, 'rail')
    for x in (1, 14):
        p.box(x, 14, 2, x + 1, 15, 14, 'rail', up='post', down='post', north=None, south=None)
    p.box(2, 7, 1.5, 14, 14, 1.5, north='ports', south='ports')
    p.box(2, 7, 14.5, 14, 14, 14.5, north='pane', south='pane')
    for x in (1.5, 14.5):
        p.box(x, 7, 2, x, 14, 14, east='pane', west='pane')
    p.box(2, 14.5, 2, 14, 14.5, 14, up='lid', down='lid')
    p.done('novel_incubator', render='translucent')


# ------------------------------------------------------------------------------------------------ the slot in the wall of the Whale Institute
def mail_slot():
    """One steel plate with one slot in it, on the front only; the rest of the cell is plain painted steel, for the wall it is let into."""
    p = Piece('mail_slot', 48)
    navy, lit, deep = '#222c48', '#33405e', '#141b2d'
    plate = ring(cast(14, 14, navy, 161), 0, 0, 13, 13, deep, lit)
    for x, y in ((1, 1), (12, 1), (1, 12), (12, 12)):
        put(plate, x, y, '#6b4630')
    fill(plate, 2, 4, 11, 6, '#07090e'); fill(plate, 1, 7, 12, 7, '#5a667c'); fill(plate, 4, 10, 9, 10, lit); fill(plate, 4, 11, 9, 11, deep); p.put('plate', plate)
    for n, name in enumerate(('side', 'back', 'top')):
        p.put(name, ring(cast(16, 16, navy, 162 + n), 0, 0, 15, 15, lit, deep))
    p.put('frame', art('l' * 16 + '\n' + 'n' * 16, {'l': lit, 'n': navy})); p.put('post', art('\n'.join('l' * 14), {'l': lit})); p.put('flap', art('l' * 12 + '\n' + 'm' * 12, {'l': '#aab3c2', 'm': '#76819a'}))
    p.box(0, 0, 1, 16, 16, 16, 'side', north=None, south='back', up='top', down='top')
    p.box(1, 1, 1, 15, 15, 2, only=('north',), north='plate')
    for y in (0, 15):
        p.box(0, y, 0, 16, y + 1, 1, 'frame', south=None)
    for x in (0, 15):
        p.box(x, 1, 0, x + 1, 15, 1, 'post', south=None, up=None, down=None)
    p.box(2, 11, 0, 14, 12, 1, 'flap', south=None)
    p.done('novel_mail_slot')


# ------------------------------------------------------------------------------------------------ the shelf of files
def archive_files():
    """An open oak case, two shelves in it: files standing side by side, each with a label and the hole for a finger, and at the end of the lower
    shelf a pile of loose sheets. Plain boards on every other side."""
    p = Piece('archive_files', 48)
    oak, lit, deep = '#4f3520', '#6b4b2f', '#2e1e12'
    for n, name in enumerate(('side', 'back')):
        im = timber(16, 16, oak, 171 + n, 'y', .8)
        for x in (5, 10):
            fill(im, x, 0, x, 15, deep)
        fill(im, 0, 0, 15, 0, lit); fill(im, 0, 15, 15, 15, deep); p.put(name, im)
    p.put('top', ring(timber(16, 16, tone(oak, 5), 173), 0, 0, 15, 15, lit, tone(oak, -8)))
    p.put('inside', cast(14, 14, '#21150d', 174)); p.put('board', timber(16, 4, tone(oak, 4), 175)); p.put('wall', timber(4, 14, tone(oak, -10), 176, 'y'))
    p.put('edge', art('l' * 16, {'l': lit})); p.put('jamb', art('\n'.join('l' * 14), {'l': lit}))
    for key, c in (('green', '#5f6d5c'), ('red', '#7c4238'), ('buff', '#b59c6c'), ('blue', '#4d5a6b')):
        ink = {'l': tone(c, 16), 'c': c, 'd': tone(c, -22), 'w': '#ece3cb', 'o': '#1f1a17'}
        p.put(key, art('lcd\nlwd\nlwd\nlcd\nlod\nccd', ink)); p.put(key + '_end', art('\n'.join(['ccc'] * 6), {'c': tone(c, -8)})); p.put(key + '_top', art('cwd\ncwd\ncwd', {**ink, 'w': '#d9cfb4'}))
    p.put('sheets', art('wwwww\nvvvvv\nwwwww', {'w': '#ddd3b8', 'v': '#b5a98a'})); p.put('sheet', art('wwwww\nwkkkw\nwwwww', {'w': '#ece3cb', 'k': '#a79c85'}))

    p.box(0, 0, 4, 16, 16, 16, 'side', north=None, south='back', up=('top', 0, 0), down='top')
    p.box(1, 1, 3.9, 15, 15, 4, only=('north',), north='inside')
    for y in (0, 15):
        p.box(0, y, 0, 16, y + 1, 4, 'board', north='edge', south=None, east=('side', 12, 15 - y), west=('side', 0, 15 - y), up=('top', 0, 0) if y else 'board', down='board')
    p.box(1, 7, 0, 15, 8, 4, 'board', north='edge', south=None, east=None, west=None)
    for x in (0, 15):
        p.box(x, 1, 0, x + 1, 15, 4, 'wall', north='jamb', south=None, up=None, down=None, **{'east' if x else 'west': ('side', 12 if x else 0, 1)})
    for x, y, z, key in ((12, 8, 1, 'green'), (9, 8, 1.5, 'green'), (6, 8, 1, 'red'), (2, 8, 2, 'buff'), (11, 1, 1.5, 'blue'), (8, 1, 1, 'buff')):
        p.box(x, y, z, x + 3, y + 6, 4, key + '_end', north=key, south=None, up=key + '_top', down=None)
    p.box(2, 1, 1, 7, 4, 4, 'sheets', up='sheet', south=None, down=None)
    p.done('novel_archive_files')


# ------------------------------------------------------------------------------------------------ Peabody & Sons
ROSEWOOD, ROSE_LIT, ROSE_DEEP = '#43292a', '#6e463c', '#26191a'


def name_stand():
    """The board in the funeral home's foyer, its front to the south, with a rule across it. Its words are set in the game's own letters by
    client/NameStandRenderer, as a sign's are: twelve pixels hold none."""
    p = Piece('harrigan_plaque_front', 32, 'block/', b=('block/harrigan_plaque_back', 32))
    plate = cast(12, 16, '#20292b', 181); fill(plate, 0, 0, 11, 0, '#141a1c'); fill(plate, 0, 1, 0, 15, '#141a1c')
    over(plate, """
        ............
        ............
        ............
        ............
        ............
        ............
        ............
        .rrr.bb.rrr.""", {'r': '#6d5f40', 'b': '#8b9a7c'}); p.put('plate', plate)
    p.put('bar', art('g' * 14 + '\n' + 'b' * 14 + '\n' + 'd' * 14, {'g': GILT, 'b': '#a98443', 'd': BRONZE}))
    p.put('post', art('\n'.join(['gbd'] * 16), {'g': GILT, 'b': '#a98443', 'd': BRONZE}))
    back = timber(12, 16, ROSEWOOD, 182, 'y', .7); ring(back, 2, 2, 9, 13, ROSE_DEEP, ROSE_LIT); p.put('back', back, 'b')
    p.put('foot', art('l' * 16 + '\n' + 'm' * 16, {'l': ROSE_LIT, 'm': ROSEWOOD}), 'b'); p.put('foot_top', ring(timber(16, 8, tone(ROSEWOOD, 6), 183), 0, 0, 15, 7, ROSE_LIT, ROSEWOOD), 'b')
    leg = timber(2, 8, ROSEWOOD, 184, 'y'); fill(leg, 0, 0, 0, 7, ROSE_LIT); p.put('leg', leg, 'b'); p.put('rail', art('l' * 6 + '\n' + 'd' * 6, {'l': ROSE_LIT, 'd': ROSE_DEEP}), 'b')

    p.box(0, 0, 4, 16, 2, 12, 'foot', up='foot_top', down=None)
    for x in (3, 11):
        p.box(x, 2, 7, x + 2, 10, 9, 'leg', up=None, down=None)
    p.box(5, 7, 7.5, 11, 9, 8.5, 'rail', east=None, west=None)
    p.box(2, 11, 7, 14, 27, 8, north='back', south='plate')
    for y in (10, 27):
        p.box(1, y, 6, 15, y + 1, 9, 'bar', east=('post', 0, 0), west=('post', 0, 0))
    for x in (1, 14):
        p.box(x, 11, 6, x + 1, 27, 9, 'post', up=None, down=None)
    p.done('harrigan_plaque')


def casket():
    """Mr. Harrigan's casket, open: a molding at the foot and a wide rim at the top, between them three brass handles a side, quilted satin and a pillow
    inside. The heights within are those he lies at."""
    p = Piece('harrigan_casket_wood', 64, 'block/', b=('block/harrigan_casket_brass', 16), l=('block/harrigan_casket_lining', 48))
    def panel(w, seed, lugs=()):
        im = timber(w, 6, ROSEWOOD, seed, lively=.8); fill(im, 0, 0, w - 1, 0, ROSE_DEEP); fill(im, 0, 5, w - 1, 5, ROSE_DEEP); fill(im, 0, 1, w - 1, 1, tone(ROSEWOOD, 10))
        for x in lugs:
            put(im, x, 2, GILT); put(im, x, 3, '#a98443')
        return im
    p.put('side', panel(38, 191, (5, 10, 16, 21, 27, 32))); p.put('end', panel(18, 192))
    foot = over(panel(18, 193), 'gggggg\nbbbbbd', {'g': GILT, 'b': BRASS, 'd': '#a98443'}, 6, 2); p.put('foot_end', foot)
    p.put('step', ring(timber(20, 40, tone(ROSEWOOD, 4), 194, 'y'), 0, 0, 19, 39, ROSE_LIT, ROSEWOOD))
    p.put('mold', art('l' * 40 + '\n' + 'd' * 40, {'l': ROSE_LIT, 'd': ROSE_DEEP}))
    rim = timber(40, 4, tone(ROSEWOOD, 6), 195, lively=.8); fill(rim, 0, 0, 39, 0, ROSE_LIT); fill(rim, 0, 3, 39, 3, ROSE_DEEP); p.put('rim', rim)
    p.put('rim_up', timber(2, 36, ROSE_LIT, 196, 'y')); p.put('rim_end', timber(20, 2, ROSE_LIT, 197))
    p.put('bar', art('ggbbbd', {'g': GILT, 'b': BRASS, 'd': BRONZE}), 'b'); p.put('bar_up', art('g\ng\ng\ng\ng\nb', {'g': GILT, 'b': BRASS}), 'b')
    satin, seam, button, shine = '#d8d0b9', '#c4bba4', '#a2967d', '#ece5d4'
    def quilt(w, h):
        im = cast(w, h, satin, 198 + w); mid = w // 2
        for y in range(h):
            for x in range(w):
                one, two = (x - mid + y) % 8 == 0, (x - mid - y) % 8 == 0
                if one or two:
                    put(im, x, y, button if one and two else seam)
        return im
    p.put('bed', quilt(16, 36), 'l')
    wall = cast(36, 4, satin, 199); fill(wall, 0, 0, 35, 0, ROSEWOOD); fill(wall, 0, 1, 35, 1, '#b3a98f')
    for x in range(2, 36, 4):
        fill(wall, x, 2, x, 3, seam)
    p.put('wall', wall, 'l')
    pillow = ring(cast(10, 6, '#e6dfcd', 200), 0, 0, 9, 5, '#f3eddf', seam); fill(pillow, 3, 2, 6, 3, '#d2c9b3'); p.put('pillow', pillow, 'l'); p.put('hem', art('w' * 10, {'w': seam}), 'l')
    sheet = cast(14, 12, '#e0d8c4', 201); ring(sheet, 0, 0, 13, 11, shine, seam); p.put('sheet', sheet, 'l')

    p.box(-2, 0, -12, 18, 2, 28, 'mold', up='step', down=None)
    p.box(-1, 2, -11, 17, 8, 27, 'side', north='end', south='foot_end', up=None, down=None)
    for x in (-2, 16):
        p.box(x, 8, -10, x + 2, 12, 26, 'rim', north=None, south=None, up='rim_up', down=None, **{'east' if x < 0 else 'west': 'wall'})
    p.box(-2, 8, -12, 18, 12, -10, 'rim', south=None, up='rim_end', down=None); p.box(0, 8, -11, 16, 12, -10, only=('south',), south='wall')
    p.box(-2, 8, 26, 18, 12, 28, 'rim', north=None, up='rim_end', down=None); p.box(0, 8, 26, 16, 12, 27, only=('north',), north='wall')
    p.box(0, 8, -10, 16, 9, 26, only=('up',), up='bed')
    p.box(1, 9, -9, 15, 9.5, 3, 'sheet', down=None)
    p.box(3, 9.5, -9, 13, 10.5, -3, 'hem', up='pillow', down=None)
    for z in (-6, 5, 16):
        p.box(-2, 4, z, -1, 5, z + 6, 'bar', east=None, up='bar_up', down='bar_up'); p.box(17, 4, z, 18, 5, z + 6, 'bar', west=None, up='bar_up', down='bar_up')
    p.done('harrigan_casket')


# ------------------------------------------------------------------------------------------------ the drawing room of the seance
MAHOGANY, MAHOGANY_LIT, MAHOGANY_DEEP = '#4a2a1c', '#6b4330', '#2c1810'


def bound(p, x0, y0, z0, x1, y1, z1):
    """A closed book lying down for someone at the north of it: two covers half a pixel thick, wider than the pages, the spine at his left."""
    p.box(x0, y0, z0, x1, y0 + .5, z1, 'binding', up='board', down=None)
    p.box(x0 + .5, y0 + .5, z0 + .5, x1 - 1, y1 - .5, z1 - .5, 'pages', east=None, up=None, down=None)
    p.box(x1 - 1, y0 + .5, z0, x1, y1 - .5, z1, 'binding', up=None, down=None)
    p.box(x0, y1 - .5, z0, x1, y1, z1, 'binding', up='!cover', down='board')


def side_table(p, seed):
    """The small table under the letters and under the album."""
    p.put('table', ring(timber(14, 14, tone(MAHOGANY, 4), seed, lively=.8), 0, 0, 13, 13, MAHOGANY_LIT, MAHOGANY)); p.put('table_edge', art('l' * 14 + '\n' + 'd' * 14, {'l': MAHOGANY_LIT, 'd': MAHOGANY_DEEP}))
    leg = timber(2, 11, MAHOGANY, seed + 1, 'y'); fill(leg, 0, 0, 0, 10, MAHOGANY_LIT); fill(leg, 0, 0, 1, 0, MAHOGANY_DEEP); fill(leg, 0, 9, 1, 9, MAHOGANY_DEEP); p.put('leg', leg)
    p.box(1, 11, 1, 15, 13, 15, 'table_edge', up='table', down='table')
    for x in (2, 12):
        for z in (2, 12):
            p.box(x, 0, z, x + 2, 11, z + 2, 'leg', up=None, down=None)


def letters():
    """The bundle of letters on its table: envelopes tied both ways with a red ribbon, the uppermost with its address and stamp."""
    p = Piece('seance_letters', 32); paper, dim, red, dark_red = '#e2d6b4', '#bfb08a', '#a64b48', '#7a2f30'
    p.put('top', art("""
        wwwrwwss
        wwwrwwst
        rrrRrrrr
        wwwrwwww
        wkkrkkkw
        dddtdddd""", {'w': paper, 'd': dim, 'r': red, 'R': '#c0655e', 't': dark_red, 's': '#4f6a8a', 'k': '#a3967a'}))
    p.put('side', art('wwwrwwww\ndddtdddd', {'w': paper, 'd': dim, 'r': red, 't': dark_red})); p.put('end', art('wwrwww\nddtddd', {'w': paper, 'd': dim, 'r': red, 't': dark_red}))
    p.put('bow', art('Rr\nrt', {'r': red, 'R': '#c0655e', 't': dark_red}))
    side_table(p, 211)
    p.box(4, 13, 5, 12, 15, 11, 'side', east='end', west='end', up='!top', down=None)
    p.box(7, 15, 8, 9, 15.5, 9, 'bow', down=None)
    p.done('seance_letters')


def album():
    """The family's album: green cloth, brass corners, a small photograph let into the cover."""
    p = Piece('seance_album', 32); green, lit, deep = '#2f4a38', '#46664f', '#1c3025'
    cover = ring(cast(10, 8, green, 221), 0, 0, 9, 7, lit, deep)
    for x, y, dx, dy in ((0, 0, 1, 1), (9, 0, -1, 1), (0, 7, 1, -1), (9, 7, -1, -1)):
        for at in ((x, y), (x + dx, y), (x, y + dy)):
            put(cover, *at, BRASS if y else GILT)
    over(cover, """
        gggg
        gssb
        gkkb
        bbbb""", {'g': GILT, 'b': BRONZE, 's': '#d8c8a0', 'k': '#7a6549'}, 3, 2); p.put('cover', cover)
    p.put('binding', art('gggggggggg\ngggggggggg', {'g': '#27402f'})); p.put('board', cast(10, 8, '#27402f', 223)); p.put('pages', art('wwwwwwwww\nvvvvvvvvv', {'w': '#e8dcc0', 'v': '#c3b48f'}))
    side_table(p, 222)
    bound(p, 3, 13, 4, 13, 16, 12)
    p.done('seance_album')


def sitting():
    """The record of the sittings, open on its sloping desk, both pages written on."""
    p = Piece('seance_sitting', 32); ink = {'w': '#e8dcc0', 'k': '#7a6a55', 'd': '#cdbf9c', 'f': '#ab9c78'}
    p.put('left', art("""
        wwwwd
        wkkkd
        wwwwd
        wkkkd
        wwwwd
        wkkwd
        wwwwd
        wwwwd""", ink))
    p.put('right', art("""
        fwwww
        fkkkw
        fwwww
        fkkkw
        fwwww
        fkkkw
        fwwww
        fkwww""", ink))
    p.put('pages', art('v' * 8, {'v': '#b8a985'})); p.put('binding', cast(12, 10, '#5a1f1c', 231))
    p.put('desk', ring(timber(14, 12, tone(MAHOGANY, 6), 232, lively=.8), 0, 0, 13, 11, MAHOGANY_LIT, MAHOGANY)); p.put('desk_edge', art('l' * 14, {'l': MAHOGANY_LIT}))
    p.put('foot', art('l' * 10 + '\n' + 'd' * 10, {'l': MAHOGANY_LIT, 'd': MAHOGANY_DEEP})); p.put('foot_top', ring(timber(10, 10, tone(MAHOGANY, 4), 233), 0, 0, 9, 9, MAHOGANY_LIT, MAHOGANY))
    post = timber(2, 10, MAHOGANY, 234, 'y'); fill(post, 0, 0, 0, 9, MAHOGANY_LIT); p.put('post', post)
    p.put('collar', art('llll\nlmmm\nlmmm\nlmmd', {'l': MAHOGANY_LIT, 'm': tone(MAHOGANY, 8), 'd': MAHOGANY_DEEP}))

    p.box(3, 0, 3, 13, 2, 13, 'foot', up='foot_top', down=None)
    for y in (2, 10):
        p.box(6, y, 6, 10, y + 1, 10, 'collar', down='collar' if y > 2 else None)
    p.box(7, 3, 7, 9, 12.6, 9, 'post', up=None, down=None)
    slope = {'origin': [8, 13, 8], 'axis': 'x', 'angle': -22.5}
    p.box(1, 12, 2, 15, 13, 14, 'desk_edge', up='desk', down='desk', spin=slope)
    p.box(1, 13, 2, 15, 13.5, 3, 'desk_edge', down=None, spin=slope)
    p.box(2, 13, 3, 14, 13.5, 13, 'binding', down=None, spin=slope)
    p.box(8, 13.5, 4, 13, 14.5, 12, 'pages', up='!left', west=None, down=None, spin=slope)
    p.box(3, 13.5, 4, 8, 14.5, 12, 'pages', up='!right', east=None, down=None, spin=slope)
    p.done('seance_sitting')


def seance_table():
    """The table they sit at is four of these, one to each quarter: a leg at its own corner of the whole, a rail from leg to leg at either end and one
    between the two down the middle, so that nobody's knees meet wood. The inlaid lines run on from one to the next; a candle stands in the ring. One
    that stands by itself, and the table of an older world, has a leg at every corner of the block."""
    p = Piece('seance_table', 32, 'block/')
    walnut, lit, deep, inlay = '#4c2f1d', '#6d4730', '#2e1a10', '#9a7336'
    top = timber(16, 16, walnut, 241, lively=.9)
    for x in range(8):
        for ax, ay in ((7 - x, x), (8 + x, x), (x, 8 + x), (15 - x, 8 + x)):
            put(top, ax, ay, '#6f5130')
    over(top, """
        ..gggg..
        .g....g.
        g......g
        g......g
        g......g
        g......g
        .g....g.
        ..gggg..""", {'g': inlay}, 4, 4); p.put('top', top)
    p.put('under', timber(16, 16, deep, 242, lively=.6)); p.put('edge', art('l' * 16 + '\n' + 'd' * 16, {'l': lit, 'd': deep}))
    leg = timber(2, 14, walnut, 243, 'y'); fill(leg, 0, 0, 0, 13, lit)
    for y, c in ((0, deep), (1, inlay), (11, inlay), (12, deep), (13, deep)):
        fill(leg, 0, y, 1, y, c)
    p.put('leg', leg); p.put('bar', art('l' * 14 + '\n' + 'd' * 14, {'l': tone(walnut, 10), 'd': deep})); p.put('slat', art('\n'.join('l' * 14), {'l': tone(walnut, 10)}))

    for corner, x, z in (('north_west', 1, 1), ('north_east', 13, 1), ('south_west', 1, 13), ('south_east', 13, 13)):
        p.boxes = []; p.box(0, 14, 0, 16, 16, 16, 'edge', up='top', down='under')
        p.box(x, 0, z, x + 2, 14, z + 2, 'leg', up=None, down=None)
        p.box(x + .5, 3, 3 if z == 1 else 0, x + 1.5, 5, 16 if z == 1 else 13, 'bar', up='slat', north=None, south=None, down=None)
        p.box(2.5 if x == 1 else 0, 3, 15 if z == 1 else 0, 16 if x == 1 else 13.5, 5, 16 if z == 1 else 1, 'bar', east=None, west=None, down=None, **{'south' if z == 1 else 'north': None})
        p.done(f'seance_table_{corner}')
    p.boxes = []; p.box(0, 14, 0, 16, 16, 16, 'edge', up='top', down='under')
    for x in (1, 13):
        for z in (1, 13):
            p.box(x, 0, z, x + 2, 14, z + 2, 'leg', up=None, down=None)
    for z in (1.5, 13.5):
        p.box(3, 3, z, 13, 5, z + 1, 'bar', east=None, west=None)
    p.done('seance_table')


def cabinet():
    """The cupboard the family watches: two paneled doors with a brass lock between them; standing open, a bottle, a pile of linen and a brass box on
    its shelves."""
    p = Piece('seance_cabinet', 48)
    door = timber(7, 12, tone(MAHOGANY, 6), 251, 'y', .7); ring(door, 0, 0, 6, 11, MAHOGANY_LIT, MAHOGANY_DEEP)
    ring(fill(door, 2, 2, 4, 9, tone(MAHOGANY, -6)), 2, 2, 4, 9, MAHOGANY_DEEP, MAHOGANY_LIT)
    p.put('door', door); lock = over(door.copy(), 'g\ng\nb', {'g': GILT, 'b': BRONZE}, 6, 4); p.put('door_lock', lock)
    inner = timber(7, 12, MAHOGANY, 252, 'y', .7); ring(inner, 0, 0, 6, 11, tone(MAHOGANY, 10), MAHOGANY_DEEP); p.put('door_inner', inner); p.put('door_edge', art('\n'.join('l' * 12), {'l': MAHOGANY_LIT}))
    for n, name in enumerate(('side', 'back')):
        im = timber(12 if n == 0 else 14, 12, MAHOGANY, 253 + n, 'y', .7); ring(im, 0, 0, im.width - 1, 11, tone(MAHOGANY, 8), MAHOGANY_DEEP); p.put(name, im)
    p.put('top', ring(timber(16, 13, tone(MAHOGANY, 6), 255, lively=.8), 0, 0, 15, 12, MAHOGANY_LIT, MAHOGANY)); p.put('edge', art('l' * 16 + '\n' + 'd' * 16, {'l': MAHOGANY_LIT, 'd': MAHOGANY_DEEP}))
    p.put('inside', cast(12, 12, '#1c0f0a', 256)); p.put('wall', cast(5, 12, '#2a170f', 257)); p.put('shelf', timber(12, 4, tone(MAHOGANY, 4), 258)); p.put('shelf_edge', art('l' * 12, {'l': MAHOGANY_LIT}))
    p.put('bottle', art('bb\nbd\nbd', {'b': '#8fb0ab', 'd': '#5f7f7c'})); p.put('linen', art('wwww\nvvvv', {'w': '#d8ccb0', 'v': '#a99c80'})); p.put('linen_up', art('wwww\nwwww', {'w': '#e2d6b4'}))
    p.put('box', art('ggg\nbbd', {'g': GILT, 'b': BRASS, 'd': BRONZE}))

    def carcass():
        p.box(0, 0, 3, 16, 2, 16, 'edge', up='top', down=None)
        p.box(0, 14, 3, 16, 16, 16, 'edge', up='top', down='top')

    carcass()
    p.box(1, 2, 4, 15, 14, 16, 'side', north=None, south='back', up=None, down=None)
    p.box(8, 2, 4, 15, 14, 5, only=('north',), north='door_lock'); p.box(1, 2, 4, 8, 14, 5, only=('north',), north='door')
    p.done('seance_cabinet')
    p.boxes = []
    carcass()
    p.box(1, 2, 9, 15, 14, 16, ('side', 0, 0), north=None, south='back', up=None, down=None, east=('side', 0, 0), west=('side', 5, 0))
    p.box(2, 2, 9, 14, 14, 10, only=('north',), north='inside')
    for x in (1, 14):
        p.box(x, 2, 4, x + 1, 14, 9, 'wall', north='door_edge', south=None, up=None, down=None, **{'east' if x > 1 else 'west': ('side', 7 if x > 1 else 0, 0)})
    for y in (6, 10):
        p.box(2, y, 5, 14, y + 1, 9, 'shelf', north='shelf_edge', south=None, east=None, west=None)
    p.box(10, 11, 6, 12, 14, 8, 'bottle', down=None); p.box(4, 7, 6, 8, 9, 8, 'linen', up='linen_up', down=None); p.box(9, 2, 6, 12, 4, 8, 'box', down=None)
    for x in (0, 15):
        p.box(x, 2, -3, x + 1, 14, 4, 'door_edge', south=None, up=('door_edge', 0, 0), down=None, **({'west': 'door', 'east': 'door_inner'} if x == 0 else {'east': 'door', 'west': 'door_inner'}))
    p.done('seance_cabinet_open')


# ------------------------------------------------------------------------------------------------ the states
def states():
    """Which model stands under which state. Four looks of headstone lie under each of its states, and chance picks one for every grave."""
    where = lambda facing: {'y': FACING_Y[facing]}
    hotels = {}
    for kind in ('piano', 'typewriter', 'boiler', 'gauge', 'meal', 'reception', 'hose_rack', 'photo', 'headstone', 'patch'):
        for pressure in range(4):
            for facing in FACING_Y:
                one = {'model': f'{NS}block/hotel_{kind}_{pressure}', **where(facing)}
                hotels[f'facing={facing},kind={kind},pressure={pressure}'] = one if kind != 'headstone' else [
                    {'model': f'{NS}block/hotel_headstone_{look}', **where(facing), 'weight': weight} for look, weight in enumerate((3, 3, 1, 2))]
    MODELS['blockstates/hotel_prop.json'] = {'variants': hotels}
    MODELS['blockstates/novel_prop.json'] = {'variants': {f'facing={facing},kind={kind}': {'model': f'{NS}block/novel_{kind}', **where(facing)}
                                                          for kind in ('projector', 'incubator', 'mail_slot', 'archive_files') for facing in FACING_Y}}
    MODELS['blockstates/seance_fitting.json'] = {'variants': {
        f'facing={facing},kind={kind},open={shut}': {'model': f'{NS}block/seance_{kind}' + ('_open' if kind == 'cabinet' and shut == 'true' else ''), **(where(facing) if facing != 'north' else {})}
        for kind in ('cabinet', 'letters', 'sitting', 'album') for facing in FACING_Y for shut in ('false', 'true')}}
    MODELS['blockstates/seance_table.json'] = {'variants': {f'corner={corner}': {'model': f'{NS}block/seance_table' + ('' if corner == 'all' else '_' + corner)}
                                                            for corner in ('all', 'north_west', 'north_east', 'south_west', 'south_east')}}


for draw in (piano, typewriter, boiler, gauge, meal, reception, hose_rack, headstones, patch, photo, tables, projector, incubator, mail_slot, archive_files, name_stand, casket, letters, album, sitting, seance_table, cabinet, states):
    draw()

if __name__ == '__main__':
    finish(__doc__, 'hotel_props', PICTURES, MODELS, "the hotel's and the first novels' oldest props")

"""The Fuse Board (0.4.254): a basement's electrics, and the basement.

Draws, in native Minecraft pixels from fixed seeds: four materials (whitewashed brick, painted concrete with its oil stains, a concrete
soffit, steel plate) and every part of the power_fitting block, its models facing north (front to the room, back to the wall) and turned
by its facing: a fuse holder for each circuit with its label plate (a work light, the shutter, the door latch, the hoist), empty and
with its fuse; the spare clip with the board's pilot lamp, empty and holding a fuse; a cloth-covered cable for each circuit in its
own colour (a horizontal run, a vertical run, a junction box; 0.4.841: boxes with a way out only where the cable goes on, and the two pieces
that take it round a corner of the room); the caged work light, cold and burning, by itself and with its cable; the roller shutter's slats and
its bottom slat with the line of light under it; the shutter's housing, its motor lamp dark and lit; the guide rail; the manual catch,
engaged and pinned back; the latch box, dark and lit; the wedge, lying by the wall and kicked under the door; the hoist's motor,
dark and lit; its jib and the jib's end with its pulley; the crate; and the floor hatch, shut and open. Writes the models, the block
states and the blocks' names. --check verifies everything.
"""
from pathlib import Path
import argparse
import json
import flicker
import looks
import random
from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
A = ROOT / 'src/main/resources/assets/the_oldest_house'
NS = 'the_oldest_house:'
P = NS + 'block/power/'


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


def put(im, x0, y0, rows, tones):
    # A small thing set down pixel by pixel: every letter of `rows` is a tone out of `tones` (a color, or a number that only darkens or
    # lightens what is there), and a point leaves the picture as it is.
    for v, row in enumerate(rows):
        for u, c in enumerate(row):
            if c != '.':
                k = tones[c]
                dot(im, x0 + u, y0 + v, shade(im.getpixel((x0 + u, y0 + v)), k)[:3] if isinstance(k, int) else k)
    return im


# ------------------------------------------------------------------------------------------------ materials
# 0.4.840: the wash is off a brick or two in a further look, in a small worn place that keeps clear of the joints. Nine red specks had
# stood in every block, some of them in the mortar, and a wall of it was dotted all over.
WORN = ((), ((6, 4, ('xxx..', '.xxo.')),), ((11, 9, ('.xxo', 'xxx.')), (2, 1, ('xx', 'o.'))), ((8, 12, ('.x', 'xx', 'o.')),))


def brick(look=0):
    # Whitewashed brick, the wash thin over the courses and gone grey in the mortar.
    base, mortar = '#d8d4c8', '#a8a49a'
    im = new(base=base, seed=2540, spread=4)
    for row in range(4):
        y = row * 4 + 3
        for x in range(16):
            dot(im, x, y, mortar)
        off = 0 if row % 2 == 0 else 4
        for x in range(off, 16, 8):
            for dy in range(3):
                dot(im, x, row * 4 + dy, mortar)
    for x, y, rows in WORN[look]:
        put(im, x, y, rows, {'x': '#b8907a', 'o': '#c8ae9e'})
    return im


# 0.4.840: the oil lies in further looks, one stain in each. Three dark blots and a line along one edge had come back in every square.
OIL = ((), ('...ooo..', '.ooxxxo.', 'oxxxxxo.', 'oxxxxxxo', '.oxxxoo.', '.oxxo...', '..oo....'),
       ('.....ooo.', '.ooooxxxo', 'oxxxxxxo.', '.oxxxoo..', '..ooo....'),
       ('.oo...', 'oxxo..', 'oxxxo.', '.oxxo.', '..oo..', '......', '....oo', '....o.'))


def floor(look=0):
    # Concrete under a gray green paint, trodden dull.
    im = new(base='#6a6e6a', seed=2542, spread=4)
    return put(im, *((0, 0), (3, 5), (4, 4), (5, 5))[look], OIL[look], {'x': -24, 'o': -12})


def materials():
    plate = new(base='#7a7e82', seed=2544, spread=3)
    frame(plate, 0, 0, 16, 16, '#5a5e62')
    for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)):
        dot(plate, x, y, '#a8acb0')
    return {'brick': brick(), 'floor': floor(), 'ceiling': new(base='#8a8a86', seed=2545, spread=3), 'plate': plate}


# ------------------------------------------------------------------------------------------------ fittings
CIRCUITS = {'light': '#a98731', 'shutter': '#26262a', 'latch': '#8e2a24', 'hoist': '#44665c'}


def slate():
    # 0.4.840: two slates side by side, a holder's (eight by twelve) and the clip's (eight by ten), each with its own dark edge.
    im = new(base='#3c4044', seed=2550, spread=3)
    frame(im, 0, 0, 8, 12, '#2a2c30'); frame(im, 8, 0, 16, 10, '#2a2c30')
    return im


# 0.4.840: a sign for what the circuit feeds, in the plate's own eight by six pixels: a lamp, the shutter's level slats, a door with its latch,
# a crane's hook. They had been drawn sixteen pixels wide and pressed into six by two, where all four read as a blot.
SIGNS = {
    'light': ('...xx...', '..xxxx..', '.xxxxxx.', '..yyyy..', '...yy...', '........'),
    'shutter': ('........', '.xxxxxx.', '........', '.xxxxxx.', '........', '.xxxxxx.'),
    'latch': ('..xxxx..', '..xxxx..', '..xxxo..', '..xxxx..', '..xxxx..', '..xxxx..'),
    'hoist': ('...xx...', '...xx...', '.....x..', '.x...x..', '.xx.xx..', '..xxx...'),
}


def label(circuit):
    # An enamel plate with a mark for what the circuit feeds, inked by hand, and over it an edge in the color of the circuit's cable.
    im = new(base='#e4dcc4', seed=2551, spread=2)
    fill(im, 0, 0, 16, 1, CIRCUITS[circuit])
    return put(im, 0, 1, SIGNS[circuit], {'x': '#2a2420', 'o': '#c8902a', 'y': '#e6ac3a'})


def porcelain():
    # 0.4.840: the holder's block, six by four, with the groove its fuse lies in.
    im = new(base='#ece8de', seed=2552, spread=2)
    return put(im, 0, 0, ('......', 'ssssss', 'tttttt', '......'), {'s': '#a49e90', 't': '#c4beb0'})


def fuse():
    # 0.4.840: five by three, a copper cap at each end.
    im = new(base='#d8c8a0', seed=2553, spread=2)
    fill(im, 8, 0, 16, 16, '#b87838')
    return put(im, 0, 0, ('CLLLC', 'c...c', 'dDDDd'), {'C': '#d09050', 'c': '#b87838', 'd': '#96602a', 'L': '#e6d8b4', 'D': '#bcaa80'})


def clip_steel():
    # 0.4.840: the sprung steel that holds a fuse, pale enough to be seen against the slate.
    im = new(base='#8a9096', seed=2567, spread=3)
    return im


def cable(colour, seed):
    # 0.4.840: cloth wound along the cable, lit above and dark below, in pairs of rows; a run shows two of the rows and a rise the same two turned.
    # The weave comes round every four pixels, so it goes on from block to block and through a junction.
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            dot(im, x, y, shade(colour, (-26 if x % 4 == (1 if y % 2 else 3) else -8 if y % 2 else 12))[:3])
    return im


def junction():
    # 0.4.840: the lid of a cast box, eight by eight, with a screw in each corner; the rest of the picture is the box's plain side.
    im = new(base='#4e524e', seed=2554, spread=3)
    fill(im, 0, 0, 8, 8, '#5a5e5a'); frame(im, 0, 0, 8, 8, '#3a3e3a')
    return put(im, 1, 1, ('s....s', '.llll.', '.l..d.', '.l..d.', '.dddd.', 's....s'), {'s': '#9a9e9a', 'l': 10, 'd': -12})


def cage():
    # 0.4.840: the guard of the work light, whole dark bars round all four sides (eight wide, five deep, eight high) and a steel cap on either end.
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0)); tones = {'x': '#2a2a2c', 's': '#3e4246'}
    put(im, 0, 0, ('xxxxxxxx', 'x.x..x.x', 'xxxxxxxx', 'x.x..x.x', 'x.x..x.x', 'x.x..x.x', 'x.x..x.x', 'xxxxxxxx'), tones)
    put(im, 8, 0, ('xxxxx', 'x.x.x', 'xxxxx', 'x.x.x', 'x.x.x', 'x.x.x', 'x.x.x', 'xxxxx'), tones)
    return put(im, 0, 8, ('xxxxxxxx', 'xssssssx', 'xssssssx', 'xssssssx', 'xxxxxxxx'), tones)


def lamp(lit):
    # 0.4.840: the glass inside the guard, seven by seven, with its bulb hanging in it: solid, where it had been a wire basket with nothing in it.
    tones = {'G': '#ffe8a4', 'b': '#fff6d8', 'f': '#ffffff', 's': '#b8802e'} if lit else {'G': '#c0ccca', 'b': '#dfe2d8', 'f': '#8a8272', 's': '#565c5c'}
    im = new(base='#ffd873' if lit else '#a3b3b2', seed=2556, spread=1)
    return put(im, 0, 0, ('..sss..', '.Gsss..', '.Gbbb..', '..bbb..', '.bbfbb.', '.bbfbb.', '..bbb..'), tones)


def pilot():
    # 0.4.840: the board's pilot lamp, two by two, with a light on its glass.
    im = new(base='#c83a2a', seed=2565, spread=4)
    return put(im, 0, 0, ('p.', '.d'), {'p': '#ee8468', 'd': '#9c2a1e'})


def slats(bottom):
    # 0.4.840: four slats to a block, so that the last of one block meets the first of the next; the bottom slat's picture is fourteen rows high, as the
    # model shows it: two slats more, then the bar with its handle, whole, and the rubber lip it closes on.
    base = '#8a9094'
    im = new(base=base, seed=2555 + bottom, spread=2)
    for y in range(0, 16, 4):
        for x in range(16):
            dot(im, x, y, '#5a6064'); dot(im, x, y + 1, '#a4aaae')
    if bottom:
        fill(im, 0, 8, 16, 16, '#4a5054'); fill(im, 0, 8, 16, 9, '#363b3e'); fill(im, 0, 9, 16, 10, '#5c6266'); fill(im, 0, 13, 16, 16, '#1c1e20')
        put(im, 4, 10, ('llllllll', 'ldddddds', 's......s'), {'l': '#a4aaae', 's': '#7a8084', 'd': '#2a2e30'})
    return im


def light_line():
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    fill(im, 0, 0, 16, 16, '#fff0b0')
    return im


LAMP = {False: {'a': '#4a3a14', 'b': '#5e4a1c'}, True: {'a': '#ffb82a', 'b': '#ffe08a'}}


def housing(lit):
    # 0.4.840: the shutter's housing, pressed steel with a rib along its head and its foot that goes on through every block of its length, and the motor's
    # lamp in a bezel. It had been a bare plate with a red dot.
    im = new(base='#6a6e72', seed=2557, spread=3)
    for y, k in ((0, -30), (1, 14), (2, 4), (3, -16), (4, 10), (11, -16), (12, 10), (13, 2), (14, -12), (15, -34)):
        for x in range(16):
            looks.tint(im, x, y, k, 1)
    return put(im, 6, 6, ('xxxx', 'xbax', 'xaax', 'xxxx'), {'x': '#3e4246', 'a': '#ff4a2a' if lit else '#4a1a14', 'b': '#ff9a6a' if lit else '#6a2a20'})


def guide(catch=None):
    im = new(base='#d8d4c8', seed=2558, spread=3)
    fill(im, 5, 0, 11, 16, '#5a5e62'); fill(im, 7, 0, 9, 16, '#2a2e30')
    if catch == 'engaged':
        fill(im, 3, 6, 13, 9, '#9a3a28'); fill(im, 3, 6, 5, 10, '#6a2a1c')
    elif catch == 'pinned':
        fill(im, 3, 2, 6, 10, '#9a3a28'); fill(im, 2, 1, 7, 3, '#c8c8c8')
    return im


def latch_face(lit):
    # 0.4.840: the front of the latch's box, eight by ten: its lid with a screw in each corner, the lamp in its bezel, and the keyhole.
    im = new(base='#5a5e62', seed=2559, spread=3)
    frame(im, 0, 0, 8, 10, shade('#5a5e62', -22)[:3])
    put(im, 1, 1, ('s....s', '.xxxx.', '.xbax.', '.xaax.', '.xxxx.', '......', '..kk..', 's.kk.s'), {'s': '#8a8e92', 'x': '#3a3e42', 'k': '#26282a', **LAMP[lit]})
    return im


def motor_face(lit, color='#4e6a62'):
    # 0.4.840: the end of the hoist's motor, twelve by twelve: the seat of its shaft in the middle, cooling slots under it, and the lamp in a corner of its own.
    # The shaft had stood in front of the lamp.
    im = new(base=color, seed=2559, spread=3)
    frame(im, 0, 0, 12, 12, shade(color, -20)[:3])
    return put(im, 1, 1, ('s.....xbax', '......xaax', '..rrrrxxxx', '..rrrrrr..', '..rrrrrr..', '..rrrrrr..', '..rrrrrr..', '..rrrrrr..', '.k.k..k.k.', '.k.k..k.k.'),
               {'s': 34, 'r': -12, 'k': -28, 'x': '#2c3a36', **LAMP[lit]})


def motor_side():
    # Its flank: steel with a cooling fin every third row.
    im = new(base='#6a6e72', seed=2566, spread=3)
    for y in range(1, 16, 3):
        for x in range(16):
            looks.tint(im, x, y, 10, 1); looks.tint(im, x, y + 1, -20, 1)
    return im


def wood(base='#8a6a42', seed=2560):
    im = new(base=base, seed=seed, spread=5)
    for y in (4, 9, 13):
        for x in range(16):
            dot(im, x, y, shade(base, -24)[:3])
    return im


def crate(top=False):
    # 0.4.840: fourteen by fourteen, as the crate is: boards in a steel frame, a brace nailed across each side, and over the lid the strap that holds the eye. The
    # frame had been cut off at three edges, and the brace was a scratch one pixel wide.
    im = new(base='#9a7a4a', seed=2561, spread=4)
    for y in (4, 7, 10):
        for x in range(2, 14):
            dot(im, x, y, '#7c603a'); looks.tint(im, x, y + 1, 10, 1)
    if top:
        for x in range(2, 14):
            dot(im, x, 7, '#767a7e'); dot(im, x, 8, '#52565a')
    else:
        for i in range(12):
            for d, c in ((-1, '#b6935c'), (0, '#a8864f'), (1, '#a8864f'), (2, '#6c5230')):
                if 2 <= 13 - i + d <= 13:
                    dot(im, 13 - i + d, 2 + i, c)
    frame(im, 1, 1, 15, 15, '#5a5e62')
    for x, y in ((1, 1), (14, 1), (1, 14), (14, 14)):
        dot(im, x, y, '#8a8e92')
    return im


def hatch():
    im = wood('#7a6040', 2562)
    frame(im, 0, 0, 16, 16, '#4a4e52')
    fill(im, 6, 6, 10, 10, '#5a5e62'); fill(im, 7, 7, 9, 9, '#7a6040')
    return im


def textures():
    out = {f'block/power_{k}.png': v for k, v in materials().items()}
    t = {
        'slate': slate(), 'porcelain': porcelain(), 'fuse': fuse(), 'junction': junction(),
        'lamp_cage': cage(), 'lamp_off': lamp(False), 'lamp_on': lamp(True), 'bracket': new(base='#3a3e42', seed=2563, spread=2), 'clip_steel': clip_steel(),
        'slats': slats(0), 'slats_bottom': slats(1), 'light_line': light_line(),
        'housing_off': housing(False), 'housing_on': housing(True), 'steel': new(base='#6a6e72', seed=2564, spread=3),
        'guide': guide(), 'catch_engaged': guide('engaged'), 'catch_pinned': guide('pinned'),
        'latch_off': latch_face(False), 'latch_on': latch_face(True), 'motor_off': motor_face(False), 'motor_on': motor_face(True), 'motor_side': motor_side(),
        'wood': wood(), 'crate': crate(), 'crate_top': crate(True), 'hatch': hatch(), 'pilot': pilot(),
    }
    for i, (c, colour) in enumerate(CIRCUITS.items()):
        t[f'label_{c}'] = label(c)
        t[f'cable_{c}'] = cable(colour, 2570 + i)
    out.update({f'block/power/{k}.png': v for k, v in t.items()})
    return out


def element(lo, hi, textures, uv=None, rotation=None):
    faces = {}
    for f in ('north', 'south', 'east', 'west', 'up', 'down'):
        name = textures.get(f, textures.get('all'))
        if name is None:
            continue
        faces[f] = {'texture': '#' + name}
        if uv and f in uv:
            faces[f]['uv'] = uv[f]
        if rotation and f in rotation:
            faces[f]['rotation'] = rotation[f]
    return {'from': lo, 'to': hi, 'faces': faces}


def part(lo, hi, name, at=(0, 0), turned=(), other=None, **own):
    # 0.4.840: a box whose every face shows a piece of its picture as large as the face. `at` is where that piece begins, unless `own` names another place for
    # a face; `other` gives a face a picture of its own; the faces in `turned` show their piece lying on its side, for what runs up the wall.
    (x0, y0, z0), (x1, y1, z1) = lo, hi
    faces = {}
    for f, (w, h) in {'north': (x1 - x0, y1 - y0), 'south': (x1 - x0, y1 - y0), 'east': (z1 - z0, y1 - y0), 'west': (z1 - z0, y1 - y0),
                      'up': (x1 - x0, z1 - z0), 'down': (x1 - x0, z1 - z0)}.items():
        (u, v), (w, h) = own.get(f, at), (h, w) if f in turned else (w, h)
        faces[f] = {'texture': '#' + (other or {}).get(f, name), 'uv': [u, v, u + w, v + h], **({'rotation': 90} if f in turned else {})}
    return {'from': lo, 'to': hi, 'faces': faces}


def model(elements, textures, particle):
    return {'ambientocclusion': False, 'render_type': 'minecraft:cutout', 'textures': {**{k: P + v for k, v in textures.items()}, 'particle': P + particle}, 'elements': elements}


def fitting_models():
    m = {}
    # 0.4.841: a cable against the wall, level from x0 to x1 (somebody who faces the wall has x 0 at the right hand) or upright from y0 to y1; `beyond` is the
    # same cable gone round the corner at the right, along the next wall.
    level = lambda x0, x1, c='c': part([x0, 7, 15], [x1, 9, 16], c, (x0, 0), up=(x0, 0), down=(x0, 1))
    upright = lambda y0, y1, c='c': part([7, y0, 15], [9, y1, 16], c, (16 - y1, 0), turned=('north', 'south', 'east', 'west'))
    beyond = lambda: part([0, 7, 0], [1, 9, 15], 'c', (0, 0), turned=('up', 'down'), down=(0, 1))
    for c in CIRCUITS:
        for stage in range(4):
            fused, sideways = stage % 2, stage > 1
            els = [part([4, 2, 15], [12, 14, 16], 's'), part([4, 13, 14], [12, 14, 15], 'l'), part([4, 7, 14.5], [12, 13, 15], 'l', (0, 1)),
                   part([5, 3, 14], [11, 7, 15], 'p', (8, 8), north=(0, 0)),
                   part([5.25, 3.5, 13.5], [6.75, 6.5, 14], 'e'), part([9.25, 3.5, 13.5], [10.75, 6.5, 14], 'e')]
            if fused:
                els.append(part([5.5, 4, 13], [10.5, 6, 14], 'f', (0, 0), east=(8, 0), west=(8, 0)))
            # 0.4.841: its own cable, from the edge of the slate to the next piece of it; two pixels of bare wall had been left between them.
            els.append(level(0, 4) if sideways else upright(14, 16))
            m[f'holder_{c}_{stage}'] = model(els, {'s': 'slate', 'p': 'porcelain', 'l': f'label_{c}', 'f': 'fuse', 'e': 'clip_steel', 'c': f'cable_{c}'}, 'slate')
        run = model([level(0, 16), part([2, 6.5, 14.5], [3, 9.5, 16], 'b'), part([12, 6.5, 14.5], [13, 9.5, 16], 'b')], {'c': f'cable_{c}', 'b': 'bracket'}, f'cable_{c}')
        rise = model([upright(0, 16), part([6.5, 2, 14.5], [9.5, 3, 16], 'b'), part([6.5, 12, 14.5], [9.5, 13, 16], 'b')], {'c': f'cable_{c}', 'b': 'bracket'}, f'cable_{c}')
        down, up, right, left = upright(0, 4), upright(12, 16), level(0, 4), level(12, 16)
        box = lambda *ways: model([part([4, 4, 13], [12, 12, 16], 'j', (8, 0), north=(0, 0)), *ways], {'j': 'junction', 'c': f'cable_{c}'}, 'junction')
        round_ = model([level(0, 16), part([12, 6.5, 14.5], [13, 9.5, 16], 'b'), beyond(), part([0, 6.5, 3], [1.5, 9.5, 4], 'b')], {'c': f'cable_{c}', 'b': 'bracket'}, f'cable_{c}')
        # The stages as PowerBlock names them: RUN, RISE, JUNCTION, DOWN_RIGHT, DOWN_LEFT, LEFT_RIGHT, UP_LEFT, CORNER, DOWN_CORNER.
        for stage, made in enumerate((run, rise, box(down, up, right, left), box(down, right), box(down, left), box(left, right), box(up, left), round_, box(down, right, beyond()))):
            m[f'cable_{c}_{stage}'] = made
    for stage in range(2):
        els = [part([4, 3, 15], [12, 13, 16], 's', (8, 0)), part([5, 5, 14], [11, 6, 15], 'e'), part([5, 9, 14], [11, 10, 15], 'e'), part([7, 11, 13.5], [9, 13, 15], 'g')]
        if stage:
            els.append(part([5.5, 6, 13.5], [10.5, 9, 14.5], 'f', (0, 0), east=(8, 0), west=(8, 0)))
        m[f'clip_{stage}'] = model(els, {'s': 'slate', 'e': 'clip_steel', 'g': 'pilot', 'f': 'fuse'}, 'slate')
    for stage in range(6):
        light = ('lamp_off', 'lamp_on')[stage % 2]
        sides = {'north': (0, 0), 'south': (0, 0), 'east': (8, 0), 'west': (8, 0), 'up': (0, 8), 'down': (0, 8)}
        fed = [[], [upright(10, 16)], [level(10, 16)]][stage // 2]   # 0.4.841: by itself, with its cable from above, with its cable from the left
        m[f'work_lamp_{stage}'] = model([part([6, 6, 15], [10, 10, 16], 'b'), part([7, 7, 13], [9, 9, 15], 'b'),
                                         part([4.5, 4.5, 8.5], [11.5, 11.5, 12.5], 'l', east=(1.5, 0), west=(1.5, 0)), part([4, 4, 8], [12, 12, 13], 'k', **sides), *fed],
                                        {'b': 'bracket', 'l': light, 'k': 'lamp_cage', **({'c': 'cable_light'} if fed else {})}, light)
    m['shutter_0'] = model([element([0, 0, 6], [16, 16, 10], {'north': 's', 'south': 's', 'up': 'e', 'down': 'e', 'east': 'e', 'west': 'e'})], {'s': 'slats', 'e': 'steel'}, 'slats')
    m['shutter_1'] = model([element([0, 2, 6], [16, 16, 10], {'north': 's', 'south': 's', 'up': 'e', 'down': 'e', 'east': 'e', 'west': 'e'}, uv={'north': [0, 0, 16, 14], 'south': [0, 0, 16, 14]}),
                            element([0, 0, 9], [16, 1, 9.5], {'north': 'l', 'up': 'l'})],
                           {'s': 'slats_bottom', 'e': 'steel', 'l': 'light_line'}, 'slats_bottom')
    for stage, face in enumerate(('housing_off', 'housing_on')):
        m[f'shutter_box_{stage}'] = model([element([0, 0, 2], [16, 16, 14], {'all': 'e', 'north': 'h', 'south': 'e'})], {'e': 'steel', 'h': face}, 'steel')
    def wall_cube(front):
        return model([element([0, 0, 0], [16, 16, 16], {'north': 'f', 'south': 'f', 'east': 'b', 'west': 'b', 'up': 'p', 'down': 'p'})],
                     {'f': front, 'b': 'guide', 'p': 'steel'}, 'guide')
    m['guide_0'] = wall_cube('guide')
    m['catch_0'], m['catch_1'] = wall_cube('catch_engaged'), wall_cube('catch_pinned')
    for stage, face in enumerate(('latch_off', 'latch_on')):
        m[f'latch_{stage}'] = model([part([4, 3, 12], [12, 13, 16], 'e', other={'north': 'f'}), upright(13, 16)], {'e': 'steel', 'f': face, 'c': 'cable_latch'}, 'steel')
    m['wedge_0'] = model([element([3, 0, 9], [13, 3, 15], {'all': 'w'})], {'w': 'wood'}, 'wood')
    m['wedge_1'] = model([element([10, 0, 6], [16, 2, 16], {'all': 'w'}), element([10, 2, 11], [16, 3, 16], {'all': 'w'})], {'w': 'wood'}, 'wood')
    for stage, face in enumerate(('motor_off', 'motor_on')):
        m[f'hoist_{stage}'] = model([part([2, 2, 6], [14, 14, 16], 'e', other={'north': 'f', 'east': 'w', 'west': 'w'}), part([6, 6, 3], [10, 10, 6], 'e'), level(14, 16)],
                                    {'e': 'steel', 'f': face, 'w': 'motor_side', 'c': 'cable_hoist'}, 'steel')
    m['jib_0'] = model([element([6, 10, 0], [10, 14, 16], {'all': 'e'})], {'e': 'steel'}, 'steel')
    m['jib_1'] = model([element([6, 10, 8], [10, 14, 16], {'all': 'e'}), element([7, 5, 5], [9, 11, 11], {'all': 'e'}), element([7.5, 0, 7.5], [8.5, 5, 8.5], {'all': 'b'})],
                       {'e': 'steel', 'b': 'bracket'}, 'steel')
    m['crate_0'] = model([part([1, 0, 1], [15, 14, 15], 'c', (1, 1), other={'up': 't'}), part([7, 14, 7], [9, 16, 9], 'e')], {'c': 'crate', 't': 'crate_top', 'e': 'steel'}, 'crate')
    m['hatch_0'] = model([element([0, 0, 0], [16, 16, 16], {'all': 'p', 'up': 'h'})], {'p': 'steel', 'h': 'hatch'}, 'hatch')
    m['hatch_1'] = model([element([0, 0, 0], [16, 16, 2], {'all': 'p'}), element([0, 0, 14], [16, 16, 16], {'all': 'p'}), element([0, 0, 2], [2, 16, 14], {'all': 'p'}),
                          element([14, 0, 2], [16, 16, 14], {'all': 'p'}), element([0, 16, 0], [16, 30, 2], {'all': 'h'}, uv={'north': [0, 1, 16, 15], 'south': [0, 1, 16, 15]})],
                         {'p': 'steel', 'h': 'hatch'}, 'hatch')
    return m


KINDS = ['holder_light', 'holder_shutter', 'holder_latch', 'holder_hoist', 'clip', 'cable_light', 'cable_shutter', 'cable_latch', 'cable_hoist',
         'work_lamp', 'shutter', 'shutter_box', 'guide', 'catch', 'latch', 'wedge', 'hoist', 'jib', 'crate', 'hatch']
STAGES = {k: 2 for k in ('clip', 'shutter', 'shutter_box', 'catch', 'latch', 'wedge', 'hoist', 'jib', 'hatch')}
STAGES.update({'holder_light': 4, 'holder_shutter': 4, 'holder_latch': 4, 'holder_hoist': 4, 'work_lamp': 6, 'cable_light': 9, 'cable_shutter': 9, 'cable_latch': 9, 'cable_hoist': 9})
FACING_Y = {'north': 0, 'east': 90, 'south': 180, 'west': 270}
MAX_STAGE = 9
NAMES = {'power_fitting': 'Basement Electrics', 'power_floor': 'Painted Concrete', 'power_brick': 'Whitewashed Brick', 'power_ceiling': 'Concrete Soffit',
         'power_plate': 'Steel Plate'}


def files():
    out = {}
    for name in materials():
        out[f'models/block/power_{name}.json'] = {'parent': 'minecraft:block/cube_all', 'textures': {'all': NS + f'block/power_{name}'}}
        out[f'blockstates/power_{name}.json'] = {'variants': {'': {'model': NS + f'block/power_{name}'}}}
    for key, obj in fitting_models().items():
        out[f'models/block/power/{key}.json'] = obj
    variants = {}
    for kind in KINDS:
        for facing, y in FACING_Y.items():
            for stage in range(MAX_STAGE):
                drawn = stage if stage < STAGES.get(kind, 1) else 0
                v = {'model': NS + f'block/power/{kind}_{drawn}'}
                if y:
                    v['y'] = y
                variants[f'facing={facing},kind={kind},stage={stage}'] = v
    out['blockstates/power_fitting.json'] = {'variants': variants}
    return out


def main():
    check = argparse.ArgumentParser()
    check.add_argument('--check', action='store_true')
    check = check.parse_args().check
    images, data = textures(), files()
    looks.looks(images, data, 'power_floor', 'block/power_floor', 18, [(floor(1), 1), (floor(2), 1), (floor(3), 1)], looks.EVERY_WAY)
    looks.looks(images, data, 'power_brick', 'block/power_brick', 16, [(brick(1), 1), (brick(2), 1), (brick(3), 1)])
    models = fitting_models()
    for kind in KINDS:
        for stage in range(STAGES.get(kind, 1)):
            assert f'{kind}_{stage}' in models, (kind, stage)
    for key, obj in models.items():
        for tex in obj['textures'].values():
            assert f'block/power/{tex.split("power/")[1]}.png' in images, (key, tex)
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
    for key, name in {f'block.the_oldest_house.{k}': v for k, v in NAMES.items()}.items():
        if check:
            assert lang.get(key) == name, key
        else:
            lang[key] = name
    if not check:
        lang_path.write_text(flicker.dumps(lang, indent=2, ensure_ascii=False) + '\n')
    print(('Verified' if check else 'Drew') + f' the basement electrics: {len(images)} textures, {len(data)} models and states.')


if __name__ == '__main__':
    main()

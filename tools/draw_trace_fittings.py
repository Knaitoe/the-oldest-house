"""Traces and the door wedge (0.4.231): the shut-up rooms under dust, a cloakroom, and three rooms with doors that shut themselves.

Draws, in native Minecraft pixels from fixed seeds: four materials (grey unpolished boards, faded sprigged paper, dark panelling,
stained plaster) and every fitting of the trace_fitting block, its models facing north and turned by its facing: dust clean, walked
through (a pair of shoe prints pointing the way the reader went), a second set of bare prints, both, and scored where a chair was
dragged; the loose chair, on a bare floor, in dust and in grit; a small table; furniture under a dust sheet; a coat hook with the wedge
on it; a door closer with its folded arm. And the wedge itself, as an item. 0.4.234: grit over a stone floor (polished andesite), the same
five stages, for the grit gallery in the stone depths. Writes the models, the block states and the names. --check verifies everything.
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
P = NS + 'block/trace/'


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


def put(im, x0, y0, rows, tones):
    # A small thing set down pixel by pixel: every letter of `rows` is a tone out of `tones` (a color, or a number that only darkens or
    # lightens what is there), and a point leaves the picture as it is.
    for v, row in enumerate(rows):
        for u, c in enumerate(row):
            if c != '.':
                k = tones[c]
                dot(im, x0 + u, y0 + v, shade(im.getpixel((x0 + u, y0 + v)), k)[:3] if isinstance(k, int) else k)
    return im


# ------------------------------------------------------------------ materials
def boards():
    im = new(base='#6f6a62', seed=2311, spread=5)
    for y in (3, 7, 11, 15):
        for x in range(16):
            dot(im, x, y, '#4c4842')
    rnd = random.Random(2312)
    for row, y in enumerate((1, 5, 9, 13)):
        dot(im, (row * 5 + 3) % 16, y, '#4c4842'); dot(im, (row * 5 + 11) % 16, y + 1, '#4c4842')
        for _ in range(3):
            dot(im, rnd.randrange(16), y + rnd.randrange(2), '#7d776e')
    return im


def paper():
    im = new(base='#a59e8a', seed=2313, spread=3)
    # A small sprig, gone grey, on a half-drop.
    for cx, cy in ((3, 3), (11, 3), (7, 11), (15, 11)):
        for dx, dy, c in ((0, 0, '#7f8270'), (-1, 1, '#868a76'), (1, 1, '#868a76'), (0, 2, '#7c7464')):
            dot(im, (cx + dx) % 16, (cy + dy) % 16, c)
    for x in range(16):
        dot(im, x, 15, '#968f7c')
    return im


def panel():
    im = new(base='#4a3a2c', seed=2315, spread=3)
    for y in range(16):
        dot(im, 0, y, '#3a2d22'); dot(im, 15, y, '#5a4838')
    for x in range(16):
        dot(im, x, 0, '#5a4838'); dot(im, x, 15, '#3a2d22')
    for y in range(3, 13):
        dot(im, 3, y, '#3a2d22'); dot(im, 12, y, '#5a4838')
    for x in range(3, 13):
        dot(im, x, 3, '#3a2d22'); dot(im, x, 12, '#5a4838')
    return im


def plaster(look=0):
    # Bare plaster, troweled smooth. In further looks an old damp spot has dried in it.
    im = new(base='#c2bcae', seed=2317, spread=3)
    if look:
        im = looks.spot(im, ((8, 8), (7, 8))[look - 1], (5, 3.6)[look - 1], 2319 + look, '#a4987d', .34, rim=True)
    return im


def materials():
    return {'boards': boards(), 'paper': paper(), 'panel': panel(), 'plaster': plaster()}


# ------------------------------------------------------------------ fittings
DUST = '#a49e93'
BARE = '#6f6a62'
GRIT = '#a3a199'
STONE = '#7e807f'


def grains(im, seed, tones):
    # One grain to every square of four pixels by four, somewhere inside it, so that they lie evenly and none stands out.
    rnd = random.Random(seed)
    for y in range(0, 16, 4):
        for x in range(0, 16, 4):
            looks.tint(im, x + rnd.randrange(4), y + rnd.randrange(4), tones[rnd.randrange(len(tones))], 1)
    return im


# 0.4.840: what lies in the dust and in the grit here and there, each in a further look: two drifts and some crumbs of plaster; a few chips, a spill of dark
# grains, a flake of the vault. The same pale specks had come back in every block, and a floor of dust looked printed. Nothing in the dust is darker than the
# dust itself but the prints, so that nothing is taken for one.
DRIFTS = ((), ((3, 5, ('...aa.....', '.aaaaab...', 'aaaabaaaab', '..baaaab..', '....ab....')),), ((3, 3, ('p.....', '......', '...pp.', '......')), (8, 9, ('..p.', '....', 'pb..'))),
          ((2, 8, ('.......bab.', '...aaaaaaab', 'baaaab.....', '.ba........')),))
CHIPS = ((), ((3, 4, ('pp......', '........', '.....p..', '........', '..p.....', '......qp', '......p.')),), ((4, 5, ('.d......', '...d..d.', '........', 'd...d..d', '..d.....', '.....d..')),),
         ((5, 6, ('.qpp.', 'qppqp', '.pqq.')),))


def dust(seed=2321, look=0):
    im = grains(new(base=DUST, seed=seed, spread=3), seed + 1, (-6, -4, 5, 7))
    for x, y, rows in DRIFTS[look]:
        put(im, x, y, rows, {'a': 8, 'b': 5, 'p': '#b8b2a6'})
    return im


def grit(seed=2361, look=0):
    """Grit shed from a stone vault: grey, coarser than dust, with darker grains and a few pale chips."""
    im = grains(grains(new(base=GRIT, seed=seed, spread=4), seed + 1, (-13, -10, 9)), seed + 2, (-11, 8, 10))
    for x, y, rows in CHIPS[look]:
        put(im, x, y, rows, {'p': '#b9b7af', 'q': '#aeaca4', 'd': '#8a8882'})
    return im


def shoe(im, x, y, colour=BARE):
    """A shoe print pointing north (toward the top): sole four rows, a gap, a heel."""
    for dy, (x0, x1) in enumerate(((1, 3), (0, 3), (0, 3), (0, 3))):
        fill(im, x + x0, y + dy, x + x1, y + dy + 1, colour)
    fill(im, x, y + 5, x + 3, y + 7, colour)


def bare(im, x, y, colour='#7a756d'):
    """A bare footprint pointing north: a narrow sole and a heel, four toes above."""
    for dx in range(4):
        dot(im, x + dx, y, colour)
    fill(im, x, y + 2, x + 3, y + 5, colour)
    fill(im, x + 1, y + 5, x + 3, y + 7, colour)


def prints(floor=None, under=BARE):
    im = floor() if floor else dust(); shoe(im, 3, 8, under); shoe(im, 9, 1, under); return im


def other(floor=None, toes='#7a756d'):
    im = floor(2371) if floor else dust(2331); bare(im, 4, 9, toes); bare(im, 9, 2, toes); return im


def both(floor=None, under=BARE, toes='#7a756d'):
    im = floor(2373) if floor else dust(2333); shoe(im, 1, 8, under); shoe(im, 5, 1, under); bare(im, 10, 9, toes); bare(im, 12, 2, toes); return im


def dragged(floor=None, scored=('#8a847a', '#7c766d')):
    im = floor(2375) if floor else dust(2335)
    for x in (3, 4, 11, 12):
        for y in range(16):
            dot(im, x, y, scored[0] if x in (3, 11) else scored[1])
    return im


def wood(base='#7a5a3a', seed=2341):
    im = new(base=base, seed=seed, spread=4)
    for y in (4, 9, 13):
        for x in range(16):
            if (x + y) % 5:
                dot(im, x, y, shade(base, -14)[:3])
    return im


def sheet():
    # 0.4.240: the cloth hangs in uneven folds to a greyed, dusty hem; no line across the top, so a tall piece's two blocks meet
    # without a seam.
    im = new(base='#d8d2c4', seed=2343, spread=3)
    for x, lean in ((2, 0), (6, 1), (11, 0), (14, 1)):
        for y in range(16):
            fx = x + (lean if y > 9 else 0)
            dot(im, fx, y, '#c4bdae'); dot(im, fx + 1, y, '#e2ddd1')
    for x in range(16):
        dot(im, x, 15, '#bab3a4'); dot(im, x, 14, '#c9c2b4' if x % 3 else '#bdb6a7')
    return im


def sheet_top():
    # The top of a covered piece: the cloth gathered over it in creases running corner to corner.
    im = new(base='#ddd8cb', seed=2347, spread=3)
    for i in range(16):
        dot(im, i, i, '#c8c1b2'); dot(im, (i + 5) % 16, i, '#e6e1d6')
        dot(im, 15 - i, (i + 3) % 16, '#cbc4b5')
    return im


def brass():
    im = new(base='#a88a3c', seed=2345, spread=6)
    return im


def metal():
    return new(base='#55585a', seed=2347, spread=4)


def closer():
    # 0.4.840: a door closer in cast metal: its front seven by three with the seam of its end cap and one screw cap, its ends three by three, its top and its
    # underside, and at the foot of the picture the plain bar its arm is made of.
    im = new(base='#5c6062', seed=2381, spread=3); tones = {'l': '#7c8082', 'd': '#45494b', 's': '#a4a8aa', 'k': '#3c4042'}
    put(im, 0, 0, ('lllllll', '.d...s.', 'kkkkkkk'), tones); put(im, 8, 0, ('lll', '...', 'kkk'), tones)
    put(im, 0, 3, ('.....d.', '.....d.', 'llllldl'), tones); put(im, 8, 3, ('kkkkkkk',) * 3, tones)
    fill(im, 0, 8, 16, 16, '#83878a')
    for y in range(8, 16):
        dot(im, 5, y, '#6a6e70')
    return im


def china():
    """0.4.659: the familiar kitchen's plain china. A plate seen from above in the top left five pixels, round at that size (its
    four corners empty, so the table shows round it): a rim round a well, the well a shade lower toward its far side; the plate's
    thin edge along row 7, empty at its ends as the top is at its corners; a glass from above at (8, 0) and its side below it."""
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    rim, well, edge = '#e2ded3', '#eeeae0', '#c6c1b5'
    for y in range(5):
        for x in range(5):
            if x in (0, 4) and y in (0, 4):
                continue
            dot(im, x, y, well if x in (1, 2, 3) and y in (1, 2, 3) else rim)
    for x in (1, 2, 3):
        dot(im, x, 3, shade(well, -5)[:3])
    for x in (1, 2, 3):
        dot(im, x, 7, edge)
    dot(im, 8, 0, '#d4dde0')
    for y in range(4, 6):
        dot(im, 8, y, '#bcc6c9')
    return im


def wedge_item():
    """The wedge in profile: a long low triangle of worn wood, the thin edge to the left, its worn underside paler."""
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for x in range(1, 15):
        top = 11 - (x * 6) // 14
        for y in range(top, 12):
            c = '#8a6440' if y > top else '#a07650'
            dot(im, x, y, shade(c, ((x * 7 + y * 3) % 5) - 2)[:3])
        dot(im, x, 12, '#5c4128')
    for y in range(5, 12):
        dot(im, 15, y, '#6e4f31')
    for x in range(2, 14, 4):
        dot(im, x, 11, '#b08a60')
    return im


def wedge_side():
    """The wedge hanging on its hook, seen side on: the same profile, turned point down."""
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y in range(1, 15):
        w = 1 + (y * 5) // 14
        for x in range(8 - w, 8 + w):
            dot(im, x, 15 - y, shade('#8a6440', ((x + y) % 3) - 1)[:3])
    dot(im, 7, 0, '#3a2d22'); dot(im, 8, 0, '#3a2d22')
    return im


def textures():
    out = {f'block/trace/{k}.png': v for k, v in materials().items()}
    t = {'dust_0': dust(), 'dust_1': prints(), 'dust_2': other(), 'dust_3': both(), 'dust_4': dragged(),
         'grit_0': grit(), 'grit_1': prints(grit, STONE), 'grit_2': other(grit, '#888a89'), 'grit_3': both(grit, STONE, '#888a89'),
         'grit_4': dragged(grit, ('#8b8d8c', '#7e807f')),
         **{f'dust_0_{v}': dust(look=v) for v in (1, 2, 3)}, **{f'grit_0_{v}': grit(look=v) for v in (1, 2, 3)},
         'chair': wood(), 'table': wood('#6a4a30', 2349), 'table_top': wood('#74543a', 2351), 'sheet': sheet(), 'sheet_top': sheet_top(),
         'brass': brass(), 'metal': metal(), 'closer': closer(), 'wedge_side': wedge_side(), 'china': china()}
    out.update({f'block/trace/{k}.png': v for k, v in t.items()})
    out['item/door_wedge.png'] = wedge_item()
    return out


def element(lo, hi, textures, uv=None):
    faces = {}
    for f in ('north', 'south', 'east', 'west', 'up', 'down'):
        name = textures.get(f, textures.get('all'))
        if name is None:
            continue
        faces[f] = {'texture': '#' + name}
        if uv and f in uv:
            faces[f]['uv'] = uv[f]
    return {'from': lo, 'to': hi, 'faces': faces}


def upright(lo, hi, name, u, v):
    # 0.4.840: a leg or a post: its picture stands on end, so that the grain runs up it, and each face shows as much of it as the face is large.
    x, y, z = (b - a for a, b in zip(lo, hi))
    e = element(lo, hi, {'all': name}, {'north': [u, v, u + y, v + x], 'south': [u, v, u + y, v + x], 'east': [u, v, u + y, v + z], 'west': [u, v, u + y, v + z],
                                        'up': [u, v, u + x, v + z], 'down': [u, v, u + x, v + z]})
    for f in ('north', 'south', 'east', 'west'):
        e['faces'][f]['rotation'] = 90
    return e


def model(elements, textures, particle, render='cutout'):
    return {'ambientocclusion': False, 'render_type': 'minecraft:' + render, 'textures': {**{k: P + v for k, v in textures.items()}, 'particle': P + particle}, 'elements': elements}


def fitting_models():
    m = {}
    # Dust lies a quarter of a pixel thick over the boards; its prints point north and turn with the block.
    for stage in range(5):
        m[f'dust_{stage}'] = model([element([0, 0, 0], [16, 0.25, 16], {'all': 'd'})], {'d': f'dust_{stage}'}, f'dust_{stage}')
        m[f'grit_{stage}'] = model([element([0, 0, 0], [16, 0.25, 16], {'all': 'd'})], {'d': f'grit_{stage}'}, f'grit_{stage}')
    for name in (f'{k}_0_{v}' for k in ('dust', 'grit') for v in (1, 2, 3)):
        m[name] = model([element([0, 0, 0], [16, 0.25, 16], {'all': 'd'})], {'d': name}, name)
    # The loose chair: four legs, a seat, a back of two posts and a rail, the sitter facing north. The posts rise above the block.
    chair = ([upright([x, 0, z], [x + 2, 8, z + 2], 'w', 3, 3) for x in (2, 12) for z in (2, 12)] + [element([2, 8, 2], [14, 10, 14], {'all': 'w'})]
             + [upright([x, 10, 12], [x + 2, 21, 14], 'w', 1, 8) for x in (2, 12)]
             + [element([4, 15, 12.5], [12, 20, 13.5], {'all': 'w'}, {'north': [4, 1, 12, 6], 'south': [4, 1, 12, 6], 'east': [12.5, 1, 13.5, 6], 'west': [12.5, 1, 13.5, 6]})])
    m['chair_0'] = model(chair, {'w': 'chair'}, 'chair')
    # 0.4.840: the chair in dust (1) and in grit (2), with what lies on the floor round it laid under it as well: a clean square had been left where it
    # stood. The floor is lit as the floor beside it is, from corner to corner, and the chair by itself as before. Its underside is left off, where the legs' feet are.
    own = [{**e, 'faces': {f: {**face, 'neoforge_data': {'ambient_occlusion': False}} for f, face in e['faces'].items()}} for e in chair]
    for stage, floor in ((1, 'dust_0'), (2, 'grit_0')):
        under = element([0, 0, 0], [16, 0.25, 16], {f: 'd' for f in ('north', 'south', 'east', 'west', 'up')})
        m[f'chair_{stage}'] = {**model(own + [under], {'w': 'chair', 'd': floor}, 'chair'), 'ambientocclusion': True}
    table = ([element([x, 0, z], [x + 2, 13, z + 2], {'all': 't'}) for x in (1.5, 12.5) for z in (1.5, 12.5)]
             + [element([1, 13, 1], [15, 15, 15], {'all': 't', 'up': 'u'})])
    m['table_0'] = model(table, {'t': 'table', 'u': 'table_top'}, 'table')
    # 0.4.659 (the second chair): the table laid for one at its north side (stage 1), and with a second place laid at the side
    # opposite (2), at the next side clockwise seen from above (3), or at the next side anticlockwise (4).
    laid = {'t': 'table', 'u': 'table_top', 'c': 'china', 'm': 'metal'}
    for stage, turns in ((1, (0,)), (2, (0, 2)), (3, (0, 1)), (4, (0, 3))):
        m[f'table_{stage}'] = model(table + [e for t in turns for e in setting(t)], laid, 'table')
    # Furniture under a dust sheet (0.4.240): one piece (stage 0), or a tall piece's lower block (1) and upper block (2), which meet
    # as one cloth; the hem flares a quarter pixel at the floor. Faces that reach past the block are mapped onto the texture.
    hem = element([-0.25, 0, -0.25], [16.25, 1, 16.25], {'north': 's', 'south': 's', 'east': 's', 'west': 's'},
                  {f: [0, 15, 16, 16] for f in ('north', 'south', 'east', 'west')})
    sides = {'north': 's', 'south': 's', 'east': 's', 'west': 's'}
    m['sheet_0'] = model([element([0, 0, 0], [16, 13, 16], {**sides, 'up': 't'}), element([1, 13, 1], [15, 14, 15], {**sides, 'up': 't'}), hem],
                         {'s': 'sheet', 't': 'sheet_top'}, 'sheet')
    m['sheet_1'] = model([element([0, 0, 0], [16, 16, 16], sides), hem], {'s': 'sheet'}, 'sheet')
    m['sheet_2'] = model([element([0, 0, 0], [16, 13, 16], {**sides, 'up': 't'}, {f: [0, 0, 16, 13] for f in sides}),
                          element([1, 13, 1], [15, 14, 15], {**sides, 'up': 't'})], {'s': 'sheet', 't': 'sheet_top'}, 'sheet')
    # The hook: a brass plate on the wall behind, its arm, and the wedge hanging from it point down.
    m['hook_0'] = model([element([6, 12, 15], [10, 15, 16], {'all': 'b'}), element([7.5, 12.5, 13], [8.5, 13.5, 15], {'all': 'b'}),
                         element([4, 4, 13.5], [12, 14, 14.5], {'north': 'e', 'south': 'e'})], {'b': 'brass', 'e': 'wedge_side'}, 'brass')
    # The closer: a cast housing on the wall over the door, down at the door's head, and its arm folded along it, two bars from the housing's end to a joint and back.
    # 0.4.840: it had hung most of a block over the door, with bare wall between.
    def bar(lo, hi, u=0):
        w, h, d = (b - a for a, b in zip(lo, hi))
        return element(lo, hi, {'all': 'm'}, {**{f: [u, 8, u + w, 8 + h] for f in ('north', 'south')}, **{f: [u, 8, u + d, 8 + h] for f in ('east', 'west')}, **{f: [u, 8, u + w, 8 + d] for f in ('up', 'down')}})
    m['closer_0'] = model([element([2, 0, 13], [9, 3, 16], {'all': 'm'}, {'north': [0, 0, 7, 3], 'south': [0, 0, 7, 3], 'east': [8, 0, 11, 3], 'west': [8, 0, 11, 3], 'up': [0, 3, 7, 6], 'down': [8, 3, 15, 6]}),
                           bar([9, 2, 14], [13, 3, 15]), bar([13, 0, 13.75], [14.5, 3.5, 15.25], 4.5), bar([10, 0, 14], [13, 1, 15]), bar([9.5, 0, 15], [11.5, 1.5, 16], 7)],
                          {'m': 'closer'}, 'closer')
    return m


def setting(turn):
    """0.4.659: one place laid at the table's north edge, turned a quarter turn clockwise (seen from above) `turn` times: a round
    plate five pixels across between its fork and knife (the fork to the east, on the left of someone sitting at that edge), and a
    glass beyond the plate toward the table's middle. A place keeps inside its own quarter of the top (the triangle between the
    table's centre and that edge): where two places laid at neighbouring sides come nearest, only the plates' empty corners and the
    ends of a knife and a fork meet, so nothing of one lies in another. Nothing has a face underneath, where it lies on the table's
    own top."""
    def turned(lo, hi):
        (x1, y1, z1), (x2, y2, z2) = lo, hi
        for _ in range(turn % 4):
            x1, z1, x2, z2 = 16 - z2, x1, 16 - z1, x2
        return [x1, y1, z1], [x2, y2, z2]
    sides = ('north', 'south', 'east', 'west', 'up')
    def piece(lo, hi, tex, up, side):
        lo, hi = turned(lo, hi)
        return element(lo, hi, {f: tex for f in sides}, {'up': up, **{f: side for f in sides if f != 'up'}})
    return [piece([5.5, 15, 1.5], [10.5, 15.5, 6.5], 'c', [0, 0, 5, 5], [0, 7, 5, 8]),
            piece([4.5, 15, 2], [5, 15.25, 4.5], 'm', [0, 0, 1, 3], [0, 0, 3, 1]),
            piece([11, 15, 2], [11.5, 15.25, 4.5], 'm', [2, 0, 3, 3], [0, 2, 3, 3]),
            piece([7.5, 15, 6.5], [8.5, 16.5, 7.5], 'c', [8, 0, 9, 1], [8, 4, 9, 6])]


KINDS = ['dust', 'chair', 'table', 'sheet', 'hook', 'closer', 'grit']
STAGES = {'dust': 5, 'grit': 5, 'chair': 3, 'sheet': 3, 'table': 5}
FACING_Y = {'north': 0, 'east': 90, 'south': 180, 'west': 270}
MAX_STAGE = 5
NAMES = {'block.the_oldest_house.trace_fitting': 'Furniture', 'block.the_oldest_house.trace_boards': 'Grey Boards',
         'block.the_oldest_house.trace_paper': 'Faded Paper', 'block.the_oldest_house.trace_panel': 'Dark Panelling',
         'block.the_oldest_house.trace_plaster': 'Stained Plaster', 'item.the_oldest_house.door_wedge': 'Door Wedge',
         'block.the_oldest_house.trace_boards_dusty': 'Dusty Boards', 'block.the_oldest_house.trace_flags_gritty': 'Gritty Flags'}

# 0.4.841: the floor under a table, or a lantern, in the shut-up rooms and in the grit gallery. What lies on the floor is laid block by block, and where a piece of
# furniture took the block a clean square was left under it. It is the same floor, with what the pieces beside it have on them laid as thick as theirs.
UNDER = {'boards_dusty': (P + 'boards', 'dust_0'), 'flags_gritty': (NS + 'block/hall_stone/flags', 'grit_0')}


def files():
    out = {}
    for name in materials():
        out[f'models/block/trace_{name}.json'] = {'parent': 'minecraft:block/cube_all', 'textures': {'all': P + name}}
        out[f'blockstates/trace_{name}.json'] = {'variants': {'': {'model': NS + f'block/trace_{name}'}}}
    for name, (floor, laid) in UNDER.items():
        out[f'models/block/trace_{name}.json'] = {'parent': 'minecraft:block/block', 'textures': {'a': floor, 'd': P + laid, 'particle': floor}, 'elements': [
            {'from': [0, 0, 0], 'to': [16, 16, 16], 'faces': {f: {'texture': '#a', 'cullface': f} for f in ('north', 'south', 'east', 'west', 'down')}},
            {'from': [0, 16, 0], 'to': [16, 16.25, 16], 'faces': {'up': {'texture': '#d'}}}]}
        out[f'blockstates/trace_{name}.json'] = {'variants': {'': {'model': NS + f'block/trace_{name}'}}}
    for key, obj in fitting_models().items():
        out[f'models/block/trace/{key}.json'] = obj
    variants = {}
    for kind in KINDS:
        for facing, y in FACING_Y.items():
            for stage in range(MAX_STAGE):
                drawn = stage if stage < STAGES.get(kind, 1) else 0
                v = {'model': NS + f'block/trace/{kind}_{drawn}'}
                if y:
                    v['y'] = y
                if stage == 0 and kind in ('dust', 'grit'):
                    # 0.4.840: untrodden, it has no way it points, so it is laid in all four turns, the plain look the most.
                    v = [{'model': NS + f'block/trace/{kind}_0{n}', **({'y': t} if t else {}), 'weight': often} for n, often in (('', 9), ('_1', 1), ('_2', 1), ('_3', 1)) for t in looks.EVERY_WAY]
                variants[f'facing={facing},kind={kind},stage={stage}'] = v
    out['blockstates/trace_fitting.json'] = {'variants': variants}
    out['models/item/door_wedge.json'] = {'parent': 'minecraft:item/generated', 'textures': {'layer0': NS + 'item/door_wedge'}}
    return out


def main():
    check = argparse.ArgumentParser()
    check.add_argument('--check', action='store_true')
    check = check.parse_args().check
    images, data = textures(), files()
    # 0.4.840 (docs/TILES_0_4_840.md): the marks that had been in every square are in one here and there.
    looks.looks(images, data, 'trace_plaster', 'block/trace/plaster', 26, [(plaster(1), 1), (plaster(2), 1)])
    models = fitting_models()
    for kind in KINDS:
        for stage in range(STAGES.get(kind, 1)):
            assert f'{kind}_{stage}' in models, (kind, stage)
    for key, obj in models.items():
        for tex in obj['textures'].values():
            assert f'block/trace/{tex.split("trace/")[1]}.png' in images, (key, tex)
    # Prints are drawn on the dust itself, so dust read by its own pixels shows them: clean dust has no bare board showing.
    def pixels(im):
        px = im.load(); return [px[x, y][:3] for y in range(16) for x in range(16)]
    assert rgb(BARE) not in pixels(images['block/trace/dust_0.png'])
    assert rgb(BARE) in pixels(images['block/trace/dust_1.png'])
    # And grit the same over its stone.
    assert rgb(STONE) not in pixels(images['block/trace/grit_0.png'])
    assert rgb(STONE) in pixels(images['block/trace/grit_1.png'])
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
    for key, name in NAMES.items():
        if check:
            assert lang.get(key) == name, key
        else:
            lang[key] = name
    if not check:
        lang_path.write_text(flicker.dumps(lang, indent=2, ensure_ascii=False) + '\n')
    print(('Verified' if check else 'Drew') + f' the trace rooms: {len(images)} textures, {len(data)} models and states.')


if __name__ == '__main__':
    main()

"""The Header Tank (0.4.256): a utility room's waterworks, and the utility room.

Draws, in native Minecraft pixels from fixed seeds: six materials (quarry tiles, glazed wall brick, the same brick with the brown line
of an old water level, with a fainter older one, galvanized plate, attic boards) and every part of the tank_fitting block, its
models facing north (front to the room, back to the wall) and turned by its facing: the slatted platform on its floats; the feed
valve's wheel, shut and open; the hand pump, its handle up and down; a pipe's mouth, dry and running; the gauge board for the tank
overhead, its float at five heights; a pipe on the wall (a run, a rise, a joint, a tee, two elbows); and the transfer valve's dial, shut, turned one way
and turned the other. Writes the models, the block states and the blocks' names. --check verifies everything.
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
P = NS + 'block/tank/'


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


def line(im, x0, y0, x1, y1, colour):
    n = max(abs(x1 - x0), abs(y1 - y0), 1)
    for i in range(n + 1):
        dot(im, round(x0 + (x1 - x0) * i / n), round(y0 + (y1 - y0) * i / n), colour)


# ------------------------------------------------------------------------------------------------ materials
def tiles():
    # Quarry tiles, four to a block, worn paler where feet go, the grout dark.
    im = Image.new('RGBA', (16, 16)); rnd = random.Random(2560)
    tones = ['#9a5a3e', '#a4644a', '#8e5236', '#a05e42']
    for ty in range(2):
        for tx in range(2):
            base = tones[ty * 2 + tx]
            for y in range(8):
                for x in range(8):
                    im.putpixel((tx * 8 + x, ty * 8 + y), shade(base, rnd.randint(-5, 5)))
    for i in range(16):
        dot(im, i, 7, '#4a3428'); dot(im, i, 15, '#4a3428'); dot(im, 7, i, '#4a3428'); dot(im, 15, i, '#4a3428')
    return im


def glazed(seed):
    # Glazed wall brick, long and pale, a gloss line along each course.
    base, joint = '#dcdcd2', '#a8a8a0'
    im = new(base=base, seed=seed, spread=3)
    for row in range(4):
        y = row * 4 + 3
        for x in range(16):
            dot(im, x, y, joint); dot(im, x, row * 4, shade(base, 14)[:3])
        off = 0 if row % 2 == 0 else 8
        for x in range(off, 16, 16):
            for dy in range(3):
                dot(im, x, row * 4 + dy, joint)
    return im


# The water line in each look: the row it stands at in every column, the same at both sides so that it meets the next block's, and where it has worn thin (1).
TIDES = (('5555555554444555', '0000110000000000'), ('5555555555555555', '0001110000001100'), ('5555666666555555', '0000000000011000'),
         ('5544444455555555', '0000000011100000'))


def marked(strong, look=0):
    """The same brick with the line of a level the water used to stand at, and the stain it left, fading downward. 0.4.840: the line had been a near-black
    zigzag, the same in every block; it is brown now, stands level as water does, and has four looks."""
    im = glazed(2562 if strong else 2563); rnd = random.Random((2564 if strong else 2565) + look * 10)
    strength, *stain = (.8, .36, .23, .1) if strong else (.4, .17, .09, 0)
    down = 0 if strong else 1
    ends = []
    for last in (8, 11, 13):
        # Where one tone of the stain ends and the next begins: up or down a pixel every few columns, and level at both sides.
        rows, off = [], 0
        while len(rows) < 16:
            rows += [last + down + off] * rnd.randint(2, 4); off = max(-1, min(1, off + rnd.choice((-1, 1))))
        ends.append([last + down] * 2 + rows[2:14] + [last + down] * 2)
    for x in range(16):
        top = int(TIDES[look][0][x]) + down
        looks.tint(im, x, top, '#6b5232', strength * (.6 if TIDES[look][1][x] == '1' else 1))
        for y in range(top + 1, min(15, ends[2][x]) + 1):
            looks.tint(im, x, y, '#7a6240', next(much for much, rows in zip(stain, ends) if y <= rows[x]))
    return im


def plate():
    im = new(base='#8c9296', seed=2566, spread=4); rnd = random.Random(2567)
    for _ in range(14):
        dot(im, rnd.randrange(16), rnd.randrange(16), '#a8aeb2')
    frame(im, 0, 0, 16, 16, '#6a7074')
    for x, y in ((2, 2), (13, 2), (2, 13), (13, 13), (7, 2), (7, 13)):
        dot(im, x, y, '#c4c8cc')
    return im


def boards():
    base = '#8e7656'
    im = new(base=base, seed=2568, spread=5)
    for y in (3, 7, 11, 15):
        for x in range(16):
            dot(im, x, y, shade(base, -26)[:3])
    for x, y in ((4, 1), (12, 5), (2, 9), (10, 13)):
        dot(im, x, y, '#4a3a28')
    return im


def materials():
    return {'tiles': tiles(), 'brick': glazed(2561), 'mark': marked(True), 'faint': marked(False), 'plate': plate(), 'boards': boards()}


# ------------------------------------------------------------------------------------------------ fittings
def slats():
    # The platform seen from above: boards with gaps between them, the water showing through.
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0)); rnd = random.Random(2570)
    for x0 in (0, 4, 8, 12):
        for x in range(x0, x0 + 3):
            for y in range(16):
                dot(im, x, y, shade('#9a7e58', rnd.randint(-6, 6))[:3])
        for y in range(16):
            dot(im, x0 + 2, y, '#6e5a3e')
    for y in (2, 13):
        for x in range(16):
            dot(im, x, y, '#5a4630')
    return im


def floats():
    # The platform's edge: a board on top, then the drum of a float under it.
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    fill(im, 0, 0, 16, 2, '#8a6e4a'); fill(im, 0, 2, 16, 6, '#5a646a')
    for x in (3, 12):
        dot(im, x, 3, '#3a4044'); dot(im, x, 4, '#3a4044')
    return im


def iron(seed=2571):
    return new(base='#3a3e42', seed=seed, spread=3)


def pipe():
    im = new(base='#8a9094', seed=2572, spread=3)
    for y in range(16):
        dot(im, 0, y, '#5e6468'); dot(im, 15, y, '#5e6468'); dot(im, 5, y, '#a8aeb2')
    return im


def wheel(open_):
    """The valve's handwheel from the front: a rim, a hub and spokes, turned an eighth when open. 0.4.840: it was a picture 16 pixels wide on a face of 10, which
    broke the spokes of the open wheel into crumbs. It is drawn 10 by 10 now, at the pixels the face shows, as are the gauge and the dial."""
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    rim, lit, dark = '#8a2a20', '#a43a2c', '#6c2018'
    for y, row in enumerate(('..######..', '.##....##.', '##......##', '#........#', '#........#', '#........#', '#........#', '##......##', '.##....##.', '..######..')):
        for x, c in enumerate(row):
            if c == '#':
                dot(im, 3 + x, 3 + y, lit if y == 0 or (x < 2 and y < 5) else dark if y == 9 or (x > 7 and y > 4) else rim)
    if open_:
        for x, y in ((5, 5), (6, 5), (6, 6), (7, 6)):
            dot(im, x, y, lit); dot(im, 15 - x, y, rim); dot(im, x, 15 - y, rim); dot(im, 15 - x, 15 - y, dark)
    else:
        for i in (1, 2, 3, 6, 7, 8):
            dot(im, 7, 3 + i, lit); dot(im, 8, 3 + i, dark)
            dot(im, 3 + i, 7, lit); dot(im, 3 + i, 8, dark)
    fill(im, 7, 7, 9, 9, '#4a4e52'); dot(im, 7, 7, '#9a9ea2')
    return im


def pump_body():
    im = new(base='#2e4a3a', seed=2573, spread=3)
    for y in (2, 13):
        for x in range(16):
            dot(im, x, y, '#1e3428')
    return im


def mouth(running):
    """The pipe's open end. 0.4.840: it had been a disk 16 pixels wide squeezed onto a face of 6, with see-through corners where the sides should meet it.
    It is drawn 6 by 6 now, at the pixels the face shows: a rim of the pipe's own metal with full corners, and the hole or the water in it."""
    im = pipe(); frame(im, 5, 5, 11, 11, '#8a9094')
    inner, back = ('#4a6e86', '#3c5a70') if running else ('#1a1c1e', '#282b2e')
    fill(im, 6, 6, 10, 10, inner); fill(im, 6, 6, 10, 7, back)  # its topmost row is the inside of the pipe
    for x in range(5, 11):
        dot(im, x, 5, '#a0a6aa'); dot(im, x, 10, '#747a7e')
    return im


def stream():
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0)); rnd = random.Random(2574)
    for y in range(16):
        for x in range(4, 12):
            if rnd.random() < .75:
                dot(im, x, y, shade('#5a86a8', rnd.randint(-10, 18))[:3], 210)
    return im


def gauge(level):
    # The gauge board: a scale of five marks, the float on its rod, the pointer at the tank's level. Drawn 10 by 12, at the pixels the board's face shows.
    im = new(base='#e0d8c0', seed=2575, spread=2)
    frame(im, 3, 2, 13, 14, '#5a4a36')
    for i in range(5):
        fill(im, 4, 12 - i * 2, 6 if i % 2 == 0 else 5, 13 - i * 2, '#2a2420')
    fill(im, 9, 3, 10, 13, '#6a6e72')
    y = 12 - level * 2
    fill(im, 8, y - 1, 11, y + 1, '#b03a2a'); fill(im, 6, y, 8, y + 1, '#b03a2a'); dot(im, 8, y - 1, '#cc5040')
    return im


def joint():
    im = new(base='#7a8084', seed=2576, spread=3)
    frame(im, 0, 0, 16, 16, '#5a6064')
    for x, y in ((3, 3), (12, 3), (3, 12), (12, 12)):
        dot(im, x, y, '#b4babe')
    return im


def dial(state):
    # The transfer valve's dial plate: a lever across it, upright when shut, over to one side or the other when open. Drawn 10 by 10.
    im = new(base='#b8b0a0', seed=2577, spread=2)
    frame(im, 3, 3, 13, 13, '#5a5040')
    for x, y in ((4, 4), (11, 4), (4, 11), (11, 11)):
        dot(im, x, y, '#3a3428')
    lever = '#2a2420'
    if state == 0:
        fill(im, 7, 4, 9, 12, lever)
    else:
        fill(im, 4, 7, 12, 9, lever)
        for x, y in ((5, 6), (5, 9), (6, 5), (6, 10)):
            dot(im, x if state == 1 else 15 - x, y, lever)
    fill(im, 7, 7, 9, 9, '#8a2a20')
    return im


def textures():
    out = {f'block/tank_{k}.png': v for k, v in materials().items()}
    t = {'slats': slats(), 'floats': floats(), 'iron': iron(), 'pipe': pipe(), 'wheel_0': wheel(False), 'wheel_1': wheel(True),
         'pump': pump_body(), 'mouth_0': mouth(False), 'mouth_1': mouth(True), 'stream': stream(), 'joint': joint(),
         'board': new(base='#6a5038', seed=2578, spread=3)}
    for level in range(5):
        t[f'gauge_{level}'] = gauge(level)
    for state in range(3):
        t[f'dial_{state}'] = dial(state)
    out.update({f'block/tank/{k}.png': v for k, v in t.items()})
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


def model(elements, textures, particle):
    return {'ambientocclusion': False, 'render_type': 'minecraft:cutout', 'textures': {**{k: P + v for k, v in textures.items()}, 'particle': P + particle}, 'elements': elements}


def fitting_models():
    m = {}
    m['platform_0'] = model([element([0, 13, 0], [16, 16, 16], {'up': 's', 'down': 's', 'north': 'f', 'south': 'f', 'east': 'f', 'west': 'f'},
                                     uv={f: [0, 0, 16, 3] for f in ('north', 'south', 'east', 'west')}),
                             element([2, 10, 2], [6, 13, 14], {'all': 'd'}), element([10, 10, 2], [14, 13, 14], {'all': 'd'})],
                            {'s': 'slats', 'f': 'floats', 'd': 'iron'}, 'slats')
    for stage in range(2):
        # 0.4.840: the valve's and the pump's own piece of pipe is as thick as the pipe it goes on in (4 pixels, not 2); the valve's stem joins its wheel to it.
        m[f'valve_{stage}'] = model([element([7, 7, 12], [9, 9, 13], {'all': 'p'}), element([3, 3, 11], [13, 13, 12], {'north': 'w', 'south': 'w'}, uv={'north': [3, 3, 13, 13], 'south': [13, 3, 3, 13]}),
                                     element([6, 0, 13], [10, 16, 16], {'all': 'p'})],
                                    {'p': 'pipe', 'w': f'wheel_{stage}'}, 'pipe')
    for stage in range(2):
        handle = element([7, 13, 3], [9, 14, 11], {'all': 'i'}) if stage == 0 else element([7, 10, 3], [9, 11, 11], {'all': 'i'})
        m[f'pump_{stage}'] = model([element([5, 0, 7], [11, 12, 13], {'all': 'b'}), element([6, 12, 8], [10, 14, 12], {'all': 'i'}),
                                    element([7, 8, 4], [9, 10, 7], {'all': 'i'}), handle, element([6, 0, 13], [10, 16, 16], {'all': 'p'})],
                                   {'b': 'pump', 'i': 'iron', 'p': 'pipe'}, 'pump')
    m['outlet_0'] = model([element([5, 5, 10], [11, 11, 16], {'all': 'p', 'north': 'm'})], {'p': 'pipe', 'm': 'mouth_0'}, 'pipe')
    m['outlet_1'] = model([element([5, 5, 10], [11, 11, 16], {'all': 'p', 'north': 'm'}),
                           # 0.4.840: with a top, so that from above the water runs out of the opening and does not begin under the pipe's lip.
                           element([6, -16, 8], [10, 6, 10], {'north': 'w', 'south': 'w', 'east': 'w', 'west': 'w', 'up': 'w'}, uv={'up': [6, 9, 10, 11]})],
                          {'p': 'pipe', 'm': 'mouth_1', 'w': 'stream'}, 'pipe')
    for level in range(5):
        m[f'gauge_{level}'] = model([element([3, 2, 14], [13, 14, 16], {'all': 'b', 'north': 'g'}, uv={'north': [3, 2, 13, 14]})], {'b': 'board', 'g': f'gauge_{level}'}, 'board')
    m['pipe_0'] = model([element([0, 6, 13], [16, 10, 16], {'all': 'p'})], {'p': 'pipe'}, 'pipe')
    m['pipe_1'] = model([element([6, 0, 13], [10, 16, 16], {'all': 'p'})], {'p': 'pipe'}, 'pipe')
    m['pipe_2'] = model([element([4, 4, 12], [12, 12, 16], {'all': 'j'}), element([6, 0, 13], [10, 4, 16], {'all': 'p'}), element([6, 12, 13], [10, 16, 16], {'all': 'p'})],
                        {'j': 'joint', 'p': 'pipe'}, 'joint')
    # 0.4.841: a tee, for a main with an outlet under it: the level run goes through the joint, and one length of pipe goes down to the top of the outlet in
    # the block below. The upright joint had stood in the level main, open above, below and at both sides.
    m['pipe_3'] = model([element([4, 4, 12], [12, 12, 16], {'all': 'j'}), element([0, 6, 13], [4, 10, 16], {'all': 'p'}), element([12, 6, 13], [16, 10, 16], {'all': 'p'}),
                         element([6, -5, 13], [10, 4, 16], {'all': 'p'}, uv={f: [6, 4, 10, 13] if f in ('north', 'south') else [0, 4, 3, 13] for f in ('north', 'south', 'east', 'west')})],
                        {'j': 'joint', 'p': 'pipe'}, 'joint')
    # 0.4.841: the two elbows, where a level run turns down the wall: the run comes in at the left, or at the right, of somebody who faces the wall.
    m['pipe_4'] = model([element([4, 4, 12], [12, 12, 16], {'all': 'j'}), element([12, 6, 13], [16, 10, 16], {'all': 'p'}), element([6, 0, 13], [10, 4, 16], {'all': 'p'})],
                        {'j': 'joint', 'p': 'pipe'}, 'joint')
    m['pipe_5'] = model([element([4, 4, 12], [12, 12, 16], {'all': 'j'}), element([0, 6, 13], [4, 10, 16], {'all': 'p'}), element([6, 0, 13], [10, 4, 16], {'all': 'p'})],
                        {'j': 'joint', 'p': 'pipe'}, 'joint')
    for state in range(3):
        # 0.4.840: the piece of pipe under the dial is as thick as the pipe it goes on in, as the valve's is.
        m[f'transfer_{state}'] = model([element([3, 3, 12], [13, 13, 16], {'all': 'b', 'north': 'd'}, uv={'north': [3, 3, 13, 13]}), element([6, 0, 13], [10, 3, 16], {'all': 'p'})],
                                       {'b': 'pipe', 'd': f'dial_{state}', 'p': 'pipe'}, 'pipe')
    return m


KINDS = ['platform', 'valve', 'pump', 'outlet', 'gauge', 'pipe', 'transfer']
STAGES = {'platform': 1, 'valve': 2, 'pump': 2, 'outlet': 2, 'gauge': 5, 'pipe': 6, 'transfer': 3}
FACING_Y = {'north': 0, 'east': 90, 'south': 180, 'west': 270}
MAX_STAGE = 6
NAMES = {'tank_fitting': 'Waterworks', 'tank_tiles': 'Quarry Tiles', 'tank_brick': 'Glazed Brick', 'tank_mark': 'Watermarked Brick',
         'tank_faint': 'Faintly Watermarked Brick', 'tank_plate': 'Galvanized Plate', 'tank_boards': 'Attic Boards'}


def files():
    out = {}
    for name in materials():
        out[f'models/block/tank_{name}.json'] = {'parent': 'minecraft:block/cube_all', 'textures': {'all': NS + f'block/tank_{name}'}}
        out[f'blockstates/tank_{name}.json'] = {'variants': {'': {'model': NS + f'block/tank_{name}'}}}
    for key, obj in fitting_models().items():
        out[f'models/block/tank/{key}.json'] = obj
    variants = {}
    for kind in KINDS:
        for facing, y in FACING_Y.items():
            for stage in range(MAX_STAGE):
                drawn = stage if stage < STAGES[kind] else 0
                v = {'model': NS + f'block/tank/{kind}_{drawn}'}
                if y:
                    v['y'] = y
                variants[f'facing={facing},kind={kind},stage={stage}'] = v
    out['blockstates/tank_fitting.json'] = {'variants': variants}
    return out


def main():
    check = argparse.ArgumentParser()
    check.add_argument('--check', action='store_true')
    check = check.parse_args().check
    images, data = textures(), files()
    for name, strong in (('mark', True), ('faint', False)):
        looks.looks(images, data, f'tank_{name}', f'block/tank_{name}', 1, [(marked(strong, look), 1) for look in range(1, len(TIDES))])
    models = fitting_models()
    for kind in KINDS:
        for stage in range(STAGES[kind]):
            assert f'{kind}_{stage}' in models, (kind, stage)
    for key, obj in models.items():
        for tex in obj['textures'].values():
            assert f'block/tank/{tex.split("tank/")[1]}.png' in images, (key, tex)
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
    print(('Verified' if check else 'Drew') + f' the waterworks: {len(images)} textures, {len(data)} models and states.')


if __name__ == '__main__':
    main()

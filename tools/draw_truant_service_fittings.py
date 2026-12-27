"""Johnny Truant's service halls (0.4.307): the chalk arrow, the steam main, the lift brakes and the lift's car, in vanilla's manner.

16x16 textures from small palettes with per-pixel noise: chalk strokes (none, left, right) on a transparent plane; a cast-iron steam
main, still, shivering (a pale blur along it) and venting (a white plume); a brake lever with a red grip, off and hauled on; the car's
boards in an iron frame; and (0.4.359) his copying room's sheaf of pages (written, run by the wet, blank and ruled), its blotter (clean, and
with a line taken off backwards), and the pigeonholes stuffed with papers. Writes models, block states and the block's name. --check
verifies everything.
"""
from pathlib import Path
import argparse
import json
import flicker
import random
from PIL import Image

from draw_tank_fittings import shade, fill, dot, frame, line, element
from draw_sphinx_fittings import noisy

ROOT = Path(__file__).resolve().parents[1]
A = ROOT / 'src/main/resources/assets/the_oldest_house'
NS = 'the_oldest_house:'
P = NS + 'block/truant_service/'
CHALK = '#ecebe4'


def arrow(direction):
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0)); rnd = random.Random(3070 + direction)
    if direction == 0:
        for _ in range(5):
            dot(im, rnd.randrange(3, 13), rnd.randrange(12, 16), CHALK, 120)
        return im
    y = 8
    for x in range(2, 14):
        dot(im, x, y + (1 if rnd.random() < .2 else 0), CHALK)
    tip, back = (2, 1) if direction == 1 else (13, -1)
    for i in range(1, 5):
        dot(im, tip + back * i, y - i, CHALK); dot(im, tip + back * i, y + i, CHALK)
    if direction == 2:
        # The smudge of the one rubbed out.
        for x in range(3, 13):
            if rnd.random() < .5:
                dot(im, x, 11 + rnd.randrange(2), CHALK, 70)
    return im


def iron_pipe(stage):
    im = noisy(['#4a4a4a', '#525252', '#444444'], 3071)
    for x in range(16):
        dot(im, x, 0, '#2c2c2c'); dot(im, x, 15, '#2c2c2c'); dot(im, x, 4, '#6a6a6a')
    for x in (3, 11):
        for y in range(16):
            dot(im, x, y, '#363636')
    if stage == 1:
        rnd = random.Random(3072)
        for _ in range(26):
            dot(im, rnd.randrange(16), rnd.randrange(1, 15), '#8a8a8a', 160)
    return im


def plume():
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0)); rnd = random.Random(3073)
    for y in range(16):
        for x in range(16):
            if rnd.random() < .55 - abs(x - 7.5) / 20:
                dot(im, x, y, shade('#f0f0f0', rnd.randint(-20, 0))[:3], 170)
    return im


def lever_iron():
    return noisy(['#5a5a5a', '#4e4e4e', '#666666'], 3074)


def grip():
    return noisy(['#9c2a22', '#8a221c', '#aa3428'], 3075)


def boards():
    im = noisy(['#8a6a44', '#7e603c', '#94744c'], 3076)
    for y in (3, 7, 11, 15):
        for x in range(16):
            dot(im, x, y, '#5a432a')
    frame(im, 0, 0, 16, 16, '#3c3c3c')
    return im


INK = '#2a2a3a'


def paper(kind):
    """A sheet of his papers, ruled: written in a small even hand (0), the same with one line run by a drip (1), or blank (2). 0.4.846: the sheet is eleven pixels
    wide, as it lies on the desk, in the middle of the picture; sixteen had been pressed onto it."""
    im = noisy(['#e8e2d0', '#e2dcc8', '#ece6d6'], 3590)
    for y in (5, 8, 11):
        line(im, 3, y, 11, y, '#cbc6b6')
    if kind != 2:
        for y, words in ((4, '.kkk.kk.k'), (7, '.kk.kkkk.'), (10, '.k.kk.kk.')):
            for x, c in enumerate(words):
                if c == 'k':
                    dot(im, 3 + x, y, INK)
    if kind == 1:
        # The run: a drip landed on the end of the second line and took its ink down the sheet, paler and narrower as it went.
        for y, x0, x1, tone in ((7, 7, 11, '#5a5a70'), (8, 7, 11, '#7d7d8e'), (9, 8, 11, '#8f8f9c'), (10, 9, 11, '#a6a5ac'), (11, 9, 10, '#b4b2b2')):
            line(im, x0, y, x1, y, tone)
        for x, y in ((8, 7), (10, 8)):
            dot(im, x, y, INK if y == 7 else '#6d6d80')
    frame(im, 2, 2, 13, 13, '#bdb6a2')
    return im


def blotter(inked):
    # 0.4.846: the pad lies in the middle of its sheet, fourteen pixels by twelve, as large as it is on the desk, a leather corner at each end.
    im = noisy(['#3f5a3c', '#3a5437', '#466243'], 3592)
    for dx in range(3):
        for dy in range(3 - dx):
            for x in (1 + dx, 14 - dx):
                for y in (2 + dy, 13 - dy):
                    dot(im, x, y, '#5a3a24')
    if inked:
        # A line of writing taken off backwards where the wet page lay on it. 0.4.846: in ink that thins in whole tones; as half clear pixels it all came out one dark.
        rnd = random.Random(3593); x = 13
        while x > 2:
            word = rnd.randrange(1, 4)
            for i in range(word):
                if x - i > 2:
                    dot(im, x - i, 8, '#252d33')
            x -= word + 1
        for x in (7, 8):
            dot(im, x, 9, '#2f3f36'); dot(im, x, 10, '#354838')
    return im


OAK = ['#3e2a18', '#382614', '#44301c']
# 0.4.840: what a hole four pixels a side may hold, folded sheets lying flat on each other: the edge of a sheet (o), the fold under it (-), one that lies
# farther in (=), and the dark of the hole.
SHEETS = {'o': '#ddd7c3', '-': '#b9b29c', '=': '#9c947f', ' ': '#1c140c'}
STACKS = {'low': ('    ', '    ', 'oooo', '--=-'), 'flat': ('    ', 'oooo', '----', 'oooo'), 'full': ('oooo', '=---', 'oooo', '----'), 'left': ('    ', 'ooo ', '----', 'oooo'),
          'right': ('    ', ' ooo', 'oooo', '--=-'), 'step': ('  oo', 'oo--', '--oo', 'oooo'), 'lean': ('oo  ', '--oo', 'oooo', '=---')}
# The nine stacks of each front, and in two of them the hole with a sheet that lies askew: its corner droops over the shelf below, the turned edge a tone darker.
FRONTS = (('step flat full full right flat flat full lean', None), ('flat full right lean flat full full low left', (4, ('.=oo', '..=o'))),
          ('full left flat right full low flat step full', (2, ('oo=.', 'o=..'))))


def pigeonholes(look=0):
    """The front of a run of pigeonholes in dark oak, every hole stuffed with folded paper. 0.4.840: the paper had stood up in the holes like teeth, the same
    nine stacks in all forty blocks. It lies flat now, in three fronts, some holes fuller than others; in the two rarer ones the corner of a sheet hangs out."""
    im = noisy(OAK, 3594); rnd = random.Random(3595 + look); names, hangs = FRONTS[look]
    for n, name in enumerate(names.split()):
        for dy, row in enumerate(STACKS[name]):
            for dx, c in enumerate(row):
                dot(im, 1 + n % 3 * 5 + dx, 1 + n // 3 * 5 + dy, shade(SHEETS[c], 0 if c == ' ' else rnd.randint(-6, 4))[:3])
    if hangs:
        n, corner = hangs
        for dy, row in enumerate(corner):
            for dx, c in enumerate(row):
                if c != '.':
                    dot(im, 1 + n % 3 * 5 + dx, 5 + n // 3 * 5 + dy, SHEETS[c])
    return im


def pigeonholes_side():
    """0.4.840: the case the holes are in, seen at its ends, had been one bare brown noise: three upright boards between two darker posts. Two cases stand on
    each other, so nothing runs across the picture."""
    im = Image.new('RGBA', (16, 16)); rnd = random.Random(8401)
    for x in range(16):
        board = 0 if x < 6 else 1 if x < 11 else 2
        for y in range(16):
            im.putpixel((x, y), shade('#24180d' if x in (0, 15) else '#2c1d10' if x in (5, 10) else ('#3e2a18', '#392615', '#422d1a')[board], 0))
    for x in (2, 3, 7, 8, 12, 13):
        y = rnd.randrange(3)
        while y < 15:
            for k in range(min(rnd.randrange(3, 6), 16 - y)):
                dot(im, x, y + k, ('#352312', '#312010', '#392615')[0 if x < 6 else 1 if x < 11 else 2])
            y += rnd.randrange(7, 11)
    return im


def textures():
    t = {f'arrow_{d}': arrow(d) for d in range(3)}
    t.update({f'paper_{k}': paper(k) for k in range(3)})
    t.update({'blotter_0': blotter(False), 'blotter_1': blotter(True), 'oak': noisy(OAK, 3596), 'pigeonholes_side': pigeonholes_side()})
    t.update({'pigeonholes' + (f'_{look}' if look else ''): pigeonholes(look) for look in range(len(FRONTS))})
    t.update({'pipe_0': iron_pipe(0), 'pipe_1': iron_pipe(1), 'plume': plume(), 'iron': lever_iron(), 'grip': grip(), 'boards': boards(), 'leaf': leaves(), 'twig': noisy(['#6b5a44','#5a4a37','#7a6850'],3163)})
    return {f'block/truant_service/{k}.png': v for k, v in t.items()}


def leaves():
    """0.4.827: a spray of birch leaves, see-through between them, in the four greens the game gives its birches. The boughs of the
    windbreak had been flat boards of solid green, standing off their trunks like doors."""
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0)); rnd = random.Random(8271)
    for n in range(64):
        x, y, wide = rnd.randrange(16), rnd.randrange(16), rnd.random() < .6
        for k, ink in enumerate(('#5b793d', '#4c6432', '#44582d') if n % 3 else ('#4c6432', '#44582d', '#384725')):
            dx, dy = ((k, 0) if k < 2 else (rnd.randrange(2), 1)) if wide else ((0, k) if k < 2 else (1, rnd.randrange(2)))
            im.putpixel(((x + dx) % 16, (y + dy) % 16), tuple(int(ink[i:i + 2], 16) for i in (1, 3, 5)) + (255,))
    return im


def model(elements, textures, particle):
    return {'ambientocclusion': True, 'render_type': 'minecraft:cutout', 'textures': {**{k: P + v for k, v in textures.items()}, 'particle': P + particle}, 'elements': elements}


def lever(on):
    rot = {'origin': [8, 1, 13], 'axis': 'x', 'angle': -45 if on else 22.5}
    handle = element([7, 1, 12], [9, 14, 14], {'all': 'i'}); handle['rotation'] = rot
    knob = element([6.5, 12, 11.5], [9.5, 15, 14.5], {'all': 'g'}); knob['rotation'] = rot
    return [element([5, 0, 10], [11, 2, 16], {'all': 'i'}), handle, knob]


def fitting_models():
    m = {}
    for d in range(3):
        m[f'arrow_{d}'] = model([element([0, 0, 15.9], [16, 16, 16], {'north': 'c'}, uv={'north': [0, 0, 16, 16]})], {'c': f'arrow_{d}'}, f'arrow_{d}')
    for s in range(3):
        els = [element([0, 5, 9], [16, 11, 15], {'all': 'p'}), element([2, 4, 15], [4, 12, 16], {'all': 'p'}), element([12, 4, 15], [14, 12, 16], {'all': 'p'})]
        if s == 2:
            els.append(element([2, -16, 9], [14, 5, 15], {'north': 'v', 'south': 'v', 'east': 'v', 'west': 'v'}))
        m[f'pipe_{s}'] = model(els, {'p': f'pipe_{min(s, 1)}', 'v': 'plume'}, 'pipe_0')
    for s in range(2):
        m[f'brake_{s}'] = model(lever(s == 1), {'i': 'iron', 'g': 'grip'}, 'iron')
        m[f'car_brake_{s}'] = model(lever(s == 1), {'i': 'iron', 'g': 'grip'}, 'iron')
    m['platform_0'] = model([element([0, 13, 0], [16, 16, 16], {'all': 'b'}), element([0, 10, 0], [16, 13, 2], {'all': 'i'}), element([0, 10, 14], [16, 13, 16], {'all': 'i'})],
                            {'b': 'boards', 'i': 'iron'}, 'boards')
    for stage in range(2):
        m[f'hasp_{stage}'] = model([element([4, 5, 14], [12, 8, 16], {'all':'i'}),element([7, 1 if stage else 8, 12], [9, 8 if stage else 15, 14], {'all':'i'})], {'i':'iron'}, 'iron')
        m[f'wedge_{stage}'] = model([] if stage == 0 else [element([2,0,2],[13,1,14],{'all':'b'}),element([4,1,6],[12,3,14],{'all':'b'})], {'b':'boards'}, 'boards')
        m[f'hatch_{stage}'] = model([element([0,0,13],[16,16,16],{'all':'b'})] if stage == 0 else [element([0,13,0],[16,16,3],{'all':'b'})], {'b':'boards'}, 'boards')
        m[f'stock_chain_{stage}'] = model([element([2,7,14],[14,9,16],{'all':'i'})] if stage == 0 else [element([6,0,14],[8,13,16],{'all':'i'})], {'i':'iron'}, 'iron')
    m['split_0'] = model([element([0,0,13],[7,16,16],{'all':'b'}),element([9,0,13],[16,16,16],{'all':'b'})], {'b':'boards'}, 'boards')
    for stage in range(3):
        # A twig out of the trunk behind it and three sprays of leaves on it; the wind lifts the whole of it, or bears it down.
        els = [element([7, 7, 9], [9, 9, 16], {'all': 't'}), element([1, 4, 3], [15, 12, 12], {'all': 'l'}), element([4, 1, 1], [12, 4, 9], {'all': 'l'}), element([3, 12, 5], [12, 15, 14], {'all': 'l'})]
        for one in els if stage else ():
            one['rotation'] = {'origin': [8, 8, 16], 'axis': 'x', 'angle': 22.5 if stage == 1 else -22.5, 'rescale': False}
        m[f'bough_{stage}'] = model(els, {'l': 'leaf', 't': 'twig'}, 'leaf')
    # 0.4.359, the copying room: a sheaf of pages lying on the desk, the blotter, and a run of pigeonholes (a whole block).
    for k in range(3):
        under = element([3, 0, 3.5], [14, .25, 14], {'up': 'b', 'north': 'b', 'south': 'b', 'east': 'b', 'west': 'b'})
        top = element([2, .25, 2.5], [13, .5, 13], {'up': 'w', 'north': 'b', 'south': 'b', 'east': 'b', 'west': 'b'}, uv={'up': [2, 2, 13, 12.5]})
        m[f'page_{k}'] = model([under, top], {'b': 'paper_2', 'w': f'paper_{k}'}, f'paper_{k}')
    for k in range(2):
        m[f'blotter_{k}'] = model([element([1, 0, 2], [15, .5, 14], {'up': 'f', 'north': 'o', 'south': 'o', 'east': 'o', 'west': 'o', 'down': 'o'})], {'f': f'blotter_{k}', 'o': 'oak'}, f'blotter_{k}')
    for look in range(len(FRONTS)):
        n = f'_{look}' if look else ''
        # Above and below, its boards lie along the run.
        m['pigeonholes_0' + n] = model([element([0, 0, 0], [16, 16, 16], {'all': 'o', 'north': 'p'}, rotation={'up': 90, 'down': 90})],
                                       {'p': 'pigeonholes' + n, 'o': 'pigeonholes_side'}, 'oak')
    return m


KINDS = ['arrow', 'pipe', 'brake', 'car_brake', 'platform', 'hasp', 'wedge', 'hatch', 'split', 'stock_chain', 'bough', 'page', 'blotter', 'pigeonholes']
STAGES = {'arrow': 3, 'pipe': 3, 'brake': 2, 'car_brake': 2, 'platform': 1, 'hasp': 2, 'wedge': 2, 'hatch': 2, 'split': 1, 'stock_chain': 2, 'bough': 3, 'page': 3, 'blotter': 2, 'pigeonholes': 1}
FACING_Y = {'north': 0, 'east': 90, 'south': 180, 'west': 270}


def files():
    out = {f'models/block/truant_service/{k}.json': v for k, v in fitting_models().items()}
    variants = {}
    for kind in KINDS:
        for facing, y in FACING_Y.items():
            for stage in range(3):
                drawn = stage if stage < STAGES[kind] else 0
                v = {'model': NS + f'block/truant_service/{kind}_{drawn}'}
                if y:
                    v['y'] = y
                if kind == 'pigeonholes':
                    v = [{**v, 'weight': 2}] + [{**v, 'model': v['model'] + f'_{look}'} for look in range(1, len(FRONTS))]
                variants[f'facing={facing},kind={kind},stage={stage}'] = v
    out['blockstates/truant_fitting.json'] = {'variants': variants}
    return out


def main():
    check = argparse.ArgumentParser(); check.add_argument('--check', action='store_true'); check = check.parse_args().check
    images, data = textures(), files()
    for key, obj in fitting_models().items():
        for tex in obj['textures'].values():
            assert f'block/truant_service/{tex.split("truant_service/")[1]}.png' in images, (key, tex)
    for rel, im in images.items():
        assert im.size == (16, 16)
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
    lang_path = A / 'lang/en_us.json'; lang = json.loads(lang_path.read_text()); key = 'block.the_oldest_house.truant_fitting'
    if check:
        assert lang.get(key) == 'Service Fittings', key
    else:
        lang[key] = 'Service Fittings'; lang_path.write_text(flicker.dumps(lang, indent=2, ensure_ascii=False) + '\n')
    print(('Verified' if check else 'Drew') + f' Truant\'s service fittings: {len(images)} textures, {len(data)} models and states.')


if __name__ == '__main__':
    main()

"""0.4.807, the Repair Visit: the row house's fittings (RepairBlock), drawn facing north. The wallpaper dry, damp, wet and dark; the
skirting board, off over the split pipe, and the pipe wrapped in the towel; the front room's ceiling, flat, bulging, bulging lower and
burst; standing water, a puddle and ankle deep; the landing's top board under its runner, lifted over the stop valve, and the valve
turned; the stopcock under the front step in its four turns; the kitchen table with dinner and the pan; the front room's low table;
the tray on the floor and on a bed; the broom; the hall stand; the doormat with the job sheet on it; and the bathroom basin running,
full and still, and empty. The house's walls, boards and plaster are the cold room's own (tools/draw_cold_room_art.py).
--check verifies everything."""
from pathlib import Path
from PIL import Image, ImageDraw
import argparse, json, math
import flicker

ROOT = Path(__file__).resolve().parents[1]; A = ROOT / 'src/main/resources/assets/the_oldest_house'; NS = 'the_oldest_house:'
T = 'block/repair_visit/'
COPPER, COPPER_DARK, IRON, RED, TOWEL = '#b0703f', '#7d4c2a', '#5d5f61', '#a8302a', '#e6e0cf'
KINDS = ['tap', 'wall', 'skirting', 'sag', 'puddle', 'board', 'stopcock', 'table', 'low_table', 'tray', 'broom', 'hall_stand', 'doormat']


def base(name):
    with Image.open(A / 'textures/block' / (name + '.png')) as im: return im.convert('RGBA').copy()


def stain(level):
    """The wallpaper with the water in it: a tide-marked bloom from low on the wall, wider and darker as it goes on."""
    im = base('cold_room_paper')
    if level == 0: return im
    px = im.load(); r = [0, 6.5, 10, 14][level]; dark = [0, .12, .24, .38][level]
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, (y - 12) * 1.3)
            if d < r:
                c = px[x, y]; k = 1 - dark * (1 - .35 * d / r)
                px[x, y] = (int(c[0] * k * .97), int(c[1] * k), int(c[2] * k * 1.03), 255)
            elif d < r + 1:
                c = px[x, y]; px[x, y] = (int(c[0] * .82), int(c[1] * .76), int(c[2] * .66), 255)
    return im


def skirting(state):
    im = base('cold_room_paper'); d = ImageDraw.Draw(im)
    if state == 'on':
        d.rectangle((0, 12, 15, 15), fill='#e9e4d6'); d.line((0, 12, 15, 12), fill='#f6f3ea'); d.line((0, 15, 15, 15), fill='#b8b1a0')
    else:
        d.rectangle((0, 11, 15, 15), fill='#3a332c'); d.line((0, 11, 15, 11), fill='#8a7f6c')
        d.rectangle((0, 13, 15, 14), fill=COPPER); d.line((0, 13, 15, 13), fill='#cf8d57')
        if state == 'off':
            d.line((7, 13, 9, 14), fill='#2a1a10'); d.point((8, 15), fill='#7f9bb0'); d.point((6, 15), fill='#7f9bb0')
        else:
            d.rectangle((4, 12, 11, 15), fill=TOWEL)
            for x in (5, 7, 9): d.line((x, 12, x + 1, 15), fill='#c9c2ad')
    return im


def plaster(kind):
    im = base('cold_room_plaster'); px = im.load()
    if kind == 'flat': return im
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5); c = px[x, y]
            k = .7 if kind == 'burst' else 1 - .25 * max(0, 1 - d / 9)
            px[x, y] = (int(c[0] * k * .96), int(c[1] * k * .97), int(c[2] * k), 255)
    if kind == 'burst':
        d = ImageDraw.Draw(im)
        for x, y in ((2, 3), (12, 2), (4, 12), (13, 11), (8, 6)): d.line((x, y, x + 2, y + 1), fill='#6c665c')
    return im


def water(alpha=150):
    im = Image.new('RGBA', (16, 16), (88, 106, 118, alpha)); d = ImageDraw.Draw(im)
    for x, y, w in ((2, 3, 5), (9, 6, 4), (4, 10, 6), (11, 13, 3)): d.line((x, y, x + w, y), fill=(160, 178, 188, alpha))
    return im


def board(state):
    im = base('cold_room_runner') if state == 'carpet' else base('cold_room_boards')
    if state == 'carpet': return im
    d = ImageDraw.Draw(im); d.rectangle((0, 5, 15, 10), fill='#1f1a16')
    d.rectangle((0, 7, 15, 8), fill=COPPER); d.line((0, 7, 15, 7), fill='#cf8d57')
    if state == 'lifted':
        d.ellipse((5, 5, 10, 10), outline=RED); d.point((7, 7), fill=RED); d.point((8, 8), fill=RED)
        d.point((3, 9), fill='#7f9bb0'); d.point((12, 9), fill='#7f9bb0')
    else:
        d.ellipse((5, 5, 10, 10), outline=RED); d.line((7, 5, 8, 10), fill=RED)
    return im


def mat(docket):
    im = Image.new('RGBA', (16, 16), '#8a6a3e'); d = ImageDraw.Draw(im)
    for y in range(0, 16, 2): d.line((0, y, 15, y), fill='#7a5c33')
    d.rectangle((0, 0, 15, 15), outline='#5a4428')
    if docket:
        d.rectangle((4, 3, 11, 12), fill='#ece6d4'); d.line((5, 5, 10, 5), fill='#5a5a6a'); d.line((5, 7, 9, 7), fill='#5a5a6a')
        d.line((5, 9, 10, 9), fill='#5a5a6a'); d.line((4, 3, 11, 3), fill='#c8a0a0')
    return im


def plain(colour, edge=None):
    im = Image.new('RGBA', (16, 16), colour); d = ImageDraw.Draw(im)
    if edge: d.rectangle((0, 0, 15, 15), outline=edge)
    return im


def bristle():
    im = Image.new('RGBA', (16, 16), '#b89a5a'); d = ImageDraw.Draw(im)
    for x in range(0, 16, 2): d.line((x, 0, x, 15), fill='#9c7f45')
    return im


def textures():
    out = {T + 'paper_dry.png': stain(0), T + 'paper_damp.png': stain(1), T + 'paper_wet.png': stain(2), T + 'paper_dark.png': stain(3),
           T + 'skirting_on.png': skirting('on'), T + 'skirting_off.png': skirting('off'), T + 'skirting_towel.png': skirting('towel'),
           T + 'plaster_flat.png': plaster('flat'), T + 'plaster_damp.png': plaster('damp'), T + 'plaster_burst.png': plaster('burst'),
           T + 'water.png': water(), T + 'water_deep.png': water(190), T + 'board_carpet.png': board('carpet'),
           T + 'board_lifted.png': board('lifted'), T + 'board_turned.png': board('turned'), T + 'mat.png': mat(False), T + 'mat_docket.png': mat(True),
           T + 'copper.png': plain(COPPER, COPPER_DARK), T + 'iron.png': plain(IRON, '#45474a'), T + 'red.png': plain(RED, '#7e231f'),
           T + 'towel.png': plain(TOWEL, '#c9c2ad'), T + 'bristle.png': bristle(), T + 'tray.png': plain('#7a5232', '#5c3d25')}
    return out


def el(a, b, faces, rot=None):
    e = {'from': a, 'to': b, 'faces': {f: {'texture': '#' + t, 'uv': [0, 0, 16, 16]} for f, t in faces.items()}}
    if rot: e['rotation'] = rot
    return e


SIDES = ('north', 'south', 'east', 'west')
ALL = SIDES + ('up', 'down')


def cube(t, a=(0, 0, 0), b=(16, 16, 16)):
    return el(list(a), list(b), {s: t for s in ALL})


def tex(**kw):
    t = {k: (v if ':' in v else NS + v) for k, v in kw.items()}
    t.setdefault('particle', next(iter(t.values())))
    return t


def model(textures_, elements, translucent=False):
    m = {'parent': 'minecraft:block/block', 'render_type': 'minecraft:translucent' if translucent else 'minecraft:cutout',
         'textures': textures_, 'elements': elements}
    return m


def plates(y, wood='wood'):
    """Two places laid and a dish between them, standing on a surface at y."""
    return [el([2, y, 4], [7, y + 1, 9], {**{s: 'crockery' for s in SIDES}, 'up': 'crockery', 'down': 'crockery'}),
            el([9, y, 7], [14, y + 1, 12], {**{s: 'crockery' for s in SIDES}, 'up': 'crockery', 'down': 'crockery'}),
            el([6, y, 10], [10, y + 2.5, 14], {**{s: 'bowl' for s in SIDES}, 'up': 'bowl', 'down': 'bowl'})]


def models():
    out = {}; M = 'models/block/repair_visit/'
    cr = 'block/cold_room/'
    # The basin on its pedestal, the tap on its back edge; running and full, full and still, empty.
    bt = tex(enamel=cr + 'enamel', metal=cr + 'metal', water=T + 'water', particle=cr + 'enamel')
    basin = [el([6, 0, 7], [10, 9, 11], {**{s: 'enamel' for s in SIDES}, 'down': 'enamel'}),
             el([2, 9, 3], [14, 10, 14], {**{s: 'enamel' for s in SIDES}, 'up': 'enamel', 'down': 'enamel'}),
             el([2, 10, 3], [14, 14, 4], {s: 'enamel' for s in ALL}), el([2, 10, 13], [14, 14, 14], {s: 'enamel' for s in ALL}),
             el([2, 10, 4], [3, 14, 13], {s: 'enamel' for s in ALL}), el([13, 10, 4], [14, 14, 13], {s: 'enamel' for s in ALL}),
             el([7, 14, 12], [9, 17, 14], {s: 'metal' for s in ALL}), el([7.5, 16, 9], [8.5, 17, 12], {s: 'metal' for s in ALL})]
    full = el([3, 10, 4], [13, 13.8, 13], {'up': 'water'})
    out[M + 'tap_0.json'] = model(bt, basin + [full, el([7.6, 10, 9.2], [8.4, 16, 10], {s: 'water' for s in SIDES}),
                                               el([1.5, 0, 2.5], [14.5, 14.2, 14.5], {s: 'water' for s in SIDES})], True)
    out[M + 'tap_1.json'] = model(bt, basin + [full], True)
    out[M + 'tap_2.json'] = model(bt, basin)
    for i, name in enumerate(('dry', 'damp', 'wet', 'dark')):
        out[M + f'wall_{i}.json'] = model(tex(paper=T + 'paper_' + name), [cube('paper')])
    for i, name in enumerate(('on', 'off', 'towel')):
        out[M + f'skirting_{i}.json'] = model(tex(paper=T + 'skirting_' + name), [cube('paper')])
    # The ceiling seen from below: flat; bulging two down at its middle; five down; burst, with its plaster hanging in flaps.
    pt = tex(plaster=T + 'plaster_flat', damp=T + 'plaster_damp', burst=T + 'plaster_burst', particle=T + 'plaster_flat')
    out[M + 'sag_0.json'] = model(pt, [cube('plaster')])
    out[M + 'sag_1.json'] = model(pt, [cube('damp'), el([3, -2, 3], [13, 0, 13], {s: 'damp' for s in ALL})])
    out[M + 'sag_2.json'] = model(pt, [cube('damp'), el([2, -3, 2], [14, 0, 14], {s: 'damp' for s in ALL}),
                                       el([5, -5, 5], [11, -3, 11], {s: 'damp' for s in ALL})])
    out[M + 'sag_3.json'] = model(pt, [cube('burst'), el([1, -4, 1], [5, 0, 2], {s: 'burst' for s in ALL}),
                                       el([11, -3, 13], [15, 0, 14], {s: 'burst' for s in ALL}), el([1, -5, 9], [2, 0, 14], {s: 'burst' for s in ALL})])
    # Standing water: a puddle not yet across its cell; across it; ankle deep.
    wt = tex(water=T + 'water', deep=T + 'water_deep')
    out[M + 'puddle_0.json'] = model(wt, [el([3, 0, 2], [13, .5, 12], {'up': 'water'})], True)
    out[M + 'puddle_1.json'] = model(wt, [el([0, 0, 0], [16, .5, 16], {'up': 'water'})], True)
    out[M + 'puddle_2.json'] = model(wt, [el([0, 0, 0], [16, 4, 16], {s: 'deep' for s in ALL})], True)
    bt2 = tex(carpet=T + 'board_carpet', lifted=T + 'board_lifted', turned=T + 'board_turned', boards='block/cold_room_boards', particle='block/cold_room_boards')
    for i, top in enumerate(('carpet', 'lifted', 'turned')):
        out[M + f'board_{i}.json'] = model(bt2, [el([0, 0, 0], [16, 16, 16], {**{s: 'boards' for s in SIDES}, 'down': 'boards', 'up': top})])
    # The stopcock: its pipe out of the foundation and the T of its handle, a quarter turned by the fourth.
    st = tex(copper=T + 'copper', iron=T + 'iron', particle=T + 'copper')
    pipe = [el([6, 2, 8], [10, 6, 16], {s: 'copper' for s in ALL}), el([5, 1, 9], [11, 7, 12], {s: 'iron' for s in ALL}),
            el([7.5, 7, 10], [8.5, 9, 11], {s: 'iron' for s in ALL})]
    for i, angle in enumerate((0, 22.5, 45, 0)):
        bar = [4, 9, 10], [12, 10, 11]
        if i == 3: bar = [7.5, 9, 6.5], [8.5, 10, 14.5]
        rot = {'angle': angle, 'axis': 'y', 'origin': [8, 9, 10.5]} if angle else None
        out[M + f'stopcock_{i}.json'] = model(st, pipe + [el(bar[0], bar[1], {s: 'iron' for s in ALL}, rot)])
    # The kitchen table: bare; dinner laid; the pan under the drip; both.
    tt = tex(wood=cr + 'table_wood', cloth=cr + 'oilcloth', crockery=cr + 'crockery', bowl=cr + 'bowl', metal=cr + 'metal', water=T + 'water', particle=cr + 'table_wood')
    table = [el([0, 11, 0], [16, 12, 16], {**{s: 'cloth' for s in SIDES}, 'up': 'cloth', 'down': 'wood'})] + \
            [el([x, 0, z], [x + 2, 11, z + 2], {s: 'wood' for s in ALL}) for x in (1, 13) for z in (1, 13)]
    pan = [el([10, 12, 1], [15, 15, 6], {**{s: 'metal' for s in SIDES}, 'down': 'metal'}), el([10.5, 12.5, 1.5], [14.5, 14.5, 5.5], {'up': 'water'})]
    for i in range(4):
        out[M + f'table_{i}.json'] = model(tt, table + (plates(12) if i & 1 else []) + (pan if i & 2 else []), i & 2 == 2)
    low = [el([1, 6, 1], [15, 7, 15], {s: 'wood' for s in ALL})] + [el([x, 0, z], [x + 1, 6, z + 1], {s: 'wood' for s in ALL}) for x in (2, 13) for z in (2, 13)]
    out[M + 'low_table_0.json'] = model(tt, low); out[M + 'low_table_1.json'] = model(tt, low + plates(7))
    tr = tex(tray=T + 'tray', crockery=cr + 'crockery', bowl=cr + 'bowl', particle=T + 'tray')
    for i, y in enumerate((0, -6)):
        out[M + f'tray_{i}.json'] = model(tr, [el([1, y, 2], [15, y + 1, 15], {s: 'tray' for s in ALL})] + plates(y + 1))
    bm = tex(wood=cr + 'table_wood', bristle=T + 'bristle', particle=T + 'bristle')
    out[M + 'broom_0.json'] = model(bm, [el([7.5, 4, 14], [8.5, 20, 15], {s: 'wood' for s in ALL}, {'angle': -22.5, 'axis': 'x', 'origin': [8, 0, 15]}),
                                         el([5, 0, 12], [11, 4, 15], {s: 'bristle' for s in ALL})])
    out[M + 'broom_1.json'] = model(bm, [])
    hs = tex(cupboard=cr + 'cupboard', wood=cr + 'table_wood', particle=cr + 'cupboard')
    out[M + 'hall_stand_0.json'] = model(hs, [el([1, 0, 8], [15, 12, 16], {**{s: 'wood' for s in SIDES}, 'north': 'cupboard', 'up': 'wood', 'down': 'wood'})])
    mt = tex(mat=T + 'mat', docket=T + 'mat_docket', boards='block/cold_room_boards', particle=T + 'mat')
    for i, top in enumerate(('docket', 'mat')):
        out[M + f'doormat_{i}.json'] = model(mt, [el([0, 0, 0], [16, 16, 16], {**{s: 'boards' for s in SIDES}, 'down': 'boards', 'up': top})])
    return out


STAGES = {'tap': 3, 'wall': 4, 'skirting': 3, 'sag': 4, 'puddle': 3, 'board': 3, 'stopcock': 4, 'table': 4, 'low_table': 2, 'tray': 2,
          'broom': 2, 'hall_stand': 1, 'doormat': 2}
FACING_Y = {'north': 0, 'east': 90, 'south': 180, 'west': 270}


def files():
    out = dict(models()); variants = {}
    for facing, y in FACING_Y.items():
        for kind in KINDS:
            for stage in range(4):
                v = {'model': NS + f'block/repair_visit/{kind}_{min(stage, STAGES[kind] - 1)}'}
                if y: v['y'] = y
                variants[f'facing={facing},kind={kind},stage={stage}'] = v
    out['blockstates/repair_fitting.json'] = {'variants': variants}
    return out


NAMES = {'block.the_oldest_house.repair_fitting': 'Row House Fitting'}


def main():
    check = argparse.ArgumentParser(description=__doc__); check.add_argument('--check', action='store_true'); check = check.parse_args().check
    images, data = textures(), files()
    for rel, im in images.items():
        path = A / 'textures' / rel
        if check:
            with Image.open(path) as actual: assert actual.convert('RGBA').tobytes() == im.tobytes(), rel
        else:
            path.parent.mkdir(parents=True, exist_ok=True); im.save(path, optimize=True)
    for rel, obj in data.items():
        path = A / rel
        if check: assert json.loads(path.read_text()) == flicker.settled(obj), rel
        else: path.parent.mkdir(parents=True, exist_ok=True); path.write_text(flicker.dumps(obj, indent=2) + '\n')
    lang_path = A / 'lang/en_us.json'; lang = json.loads(lang_path.read_text())
    if check:
        for key, name in NAMES.items(): assert lang.get(key) == name, key
    else:
        lang.update(NAMES); lang_path.write_text(flicker.dumps(lang, indent=2, ensure_ascii=False) + '\n')
    print(('Verified' if check else 'Drew') + f' the Repair Visit: {len(images)} textures, {len(data)} models and states.')


if __name__ == '__main__':
    main()

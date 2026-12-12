"""0.4.814, Off Season (docs/OFF_SEASON_0_4_814.md): Gull House's fittings (OffSeasonBlock), drawn facing north, and the whistle.

- BED: a painted iron bed, its head with the pillow and its foot, made up under a white counterpane with a blue band (0 head, 1 foot),
  and stripped to the ticking (2 head, 3 foot). The head's facing points to the foot.
- NIGHTSTAND: the bedside table with its lamp (0), a glass of milk beside the lamp (1), the glass empty and filmed (2),
  the glass knocked over on its side, the milk run across the top and over the edge (3).
- DRESSER: a painted chest of drawers, shut (0) and its top drawer out (1).
- WASHSTAND: the marble-topped stand with the jug in the basin.
- SHEET: a sheet heaped on the floor, pulled off the spare bed in the night.
- HALL_TABLE: the hall's table, bare (0), with the last lodger's diary (1), with the bill folded in an envelope (2, the account).

The walls, floors and ceilings are the cold room's own materials (tools/draw_cold_room_art.py), and so are the lamp and the drawer sides.
Writes the models and block state, the whistle's item model, and their names. --check verifies everything.
"""
from pathlib import Path
import argparse
import json
import random
import flicker
from PIL import Image
import draw_cold_room_art as cold

ROOT = Path(__file__).resolve().parents[1]
A = ROOT / 'src/main/resources/assets/the_oldest_house'
NS = 'the_oldest_house:'
P = NS + 'block/off_season/'
C = NS + 'block/cold_room/'
new, fill, dot, line, frame, shade = cold.new, cold.fill, cold.dot, cold.line, cold.frame, cold.shade
PAINT, COUNTERPANE, BAND, CHINA = '#e4e0d4', '#eeebe2', '#4a6a8e', '#f2f0ea'


# ------------------------------------------------------------------------------------------------ textures
def paint_iron():
    # The bed's iron, painted white long ago and chipped to the black at the joints.
    im = new(PAINT, 81401, 3); rnd = random.Random(81402)
    for _ in range(7):
        dot(im, rnd.randrange(16), rnd.randrange(16), '#3a3a3e')
    for i in range(16):
        dot(im, i, 0, '#f4f2ea'); dot(im, 0, i, '#f4f2ea')
    return im


def counterpane():
    # A white honeycomb counterpane with a blue band near its edge.
    im = new(COUNTERPANE, 81403, 2)
    for y in range(1, 16, 3):
        for x in range((y // 3) % 2, 16, 2):
            dot(im, x, y, '#dcd8cc')
    for x in range(16):
        dot(im, x, 12, BAND); dot(im, x, 13, shade(BAND, 18))
    return im


def pillow():
    im = new('#f0ede4', 81404, 2)
    frame(im, '#f8f6f0', '#d0ccc0')
    for x in range(3, 13):
        dot(im, x, 8, '#dedad0')
    return im


def bare_pillow():
    # The pillow out of its slip: the same striped ticking as the mattress, a little yellowed.
    im = new('#cfc8b0', 81405, 2)
    for x in range(1, 16, 3):
        for y in range(16):
            dot(im, x, y, '#8e8a8a')
    frame(im, '#d8d2bc', '#a8a290')
    return im


def stain_ticking():
    # The mattress stripped bare: ticking, and a faint long stain where someone has lain.
    with Image.open(A / 'textures/block/cold_room/ticking.png') as t:
        im = t.convert('RGBA').copy()
    px = im.load()
    for y in range(3, 14):
        for x in range(5, 11):
            r, g, b, a = px[x, y]; px[x, y] = (int(r * .9), int(g * .88), int(b * .8), a)
    return im


def milk():
    im = new('#f4f2ec', 81406, 1)
    for y in range(16):
        dot(im, 0, y, '#ffffff'); dot(im, 15, y, '#d8d6d0')
    for x in range(16):
        dot(im, x, 0, '#fafaf6')
    return im


def empty_glass():
    # The glass drained: clear, with a white film dried down its sides.
    im = new('#c8d4d6', 81407, 2)
    for y in range(4, 16):
        for x in range(16):
            if random.Random(81408 + x * 17 + y).random() < .35:
                dot(im, x, y, '#eceae4')
    for y in range(16):
        dot(im, 0, y, '#e6eeef')
    return im


def painted_wood(seed):
    im = new('#d6ccb4', seed, 3)
    rnd = random.Random(seed + 1)
    for _ in range(3):
        y = rnd.randrange(16)
        for x in range(16):
            if rnd.random() < .6:
                dot(im, x, y, '#c8bea6')
    return im


def dresser_front():
    # Three painted drawers, each with two brass knobs.
    im = painted_wood(81409)
    for y0 in (1, 6, 11):
        for x in range(1, 15):
            dot(im, x, y0, '#e4dcc6'); dot(im, x, y0 + 3, '#a89e86')
        dot(im, 4, y0 + 2, '#b09a52'); dot(im, 11, y0 + 2, '#b09a52')
    return im


def marble():
    im = new('#e6e4e0', 81410, 2); rnd = random.Random(81411)
    x, y = 0, rnd.randrange(16)
    for _ in range(24):
        dot(im, x, y, '#b8b6b4'); x += 1; y = max(0, min(15, y + rnd.choice((-1, 0, 1))))
        if x > 15:
            x, y = 0, rnd.randrange(16)
    return im


def china():
    # The jug and basin: white china with a blue band.
    im = new(CHINA, 81412, 1)
    for x in range(16):
        dot(im, x, 2, BAND); dot(im, x, 3, BAND)
    return im


def heap():
    # A sheet thrown down, its folds in long shadows.
    im = new('#e8e4da', 81413, 3)
    for y, x0, x1 in ((2, 2, 13), (5, 0, 10), (8, 4, 16), (11, 1, 12), (14, 6, 15)):
        for x in range(x0, x1):
            dot(im, x, y, '#c8c4b8'); dot(im, x, y - 1, '#f4f2ec')
    return im


def diary():
    # The last lodger's diary: a brown cloth notebook gone soft at the corners, a pencil in its spine.
    im = new('#5a4230', 81414, 3)
    frame(im, '#6a5240', '#3a2a1e')
    for y in range(16):
        dot(im, 2, y, '#3a2a1e')
    for x in range(5, 13):
        dot(im, x, 5, '#7a6250')
    return im


def envelope():
    im = new('#ece4d0', 81415, 2)
    line(im, 0, 0, 8, 7, '#c8bea6'); line(im, 15, 0, 8, 7, '#c8bea6')
    frame(im, '#f4eedc', '#c0b69c')
    for x in range(4, 12):
        dot(im, x, 11, '#5a5a6a')
    return im


def whistle():
    # The item: a little bronze tube, green with sea-bloom, its mouthpiece at one end and the cut letters along it.
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for i in range(3, 13):
        x, y = i, 15 - i
        dot(im, x, y, '#8a6a32'); dot(im, x + 1, y, '#a8843e'); dot(im, x, y - 1, '#6a4e22')
        if i % 3 == 0:
            dot(im, x + 1, y, '#5e8a6a')
    dot(im, 2, 13, '#4a3618'); dot(im, 3, 13, '#4a3618'); dot(im, 2, 12, '#4a3618')
    dot(im, 13, 3, '#c8a050'); dot(im, 13, 2, '#8a6a32'); dot(im, 14, 2, '#8a6a32')
    for x, y in ((6, 9), (8, 7), (10, 5)):
        dot(im, x, y, '#3a2a10')
    return im


def textures():
    faces = {'paint_iron': paint_iron(), 'counterpane': counterpane(), 'pillow': pillow(), 'bare_pillow': bare_pillow(),
             'bare_ticking': stain_ticking(), 'milk': milk(), 'empty_glass': empty_glass(), 'dresser_paint': painted_wood(81416),
             'dresser_front': dresser_front(), 'marble': marble(), 'china': china(), 'heap': heap(), 'diary': diary(),
             'envelope': envelope(), 'table_paint': painted_wood(81417)}
    out = {f'block/off_season/{k}.png': v for k, v in faces.items()}
    out['item/off_season_whistle.png'] = whistle()
    return out


# ------------------------------------------------------------------------------------------------ models
element = cold.element


def model(elements, textures, particle):
    def where(v):
        return v if ':' in v else P + v
    return {'ambientocclusion': False, 'textures': {**{k: where(v) for k, v in textures.items()}, 'particle': where(particle)},
            'elements': elements, 'render_type': 'minecraft:cutout'}


def bed_model(stage):
    made = stage < 2; head = stage % 2 == 0
    t = {'i': 'paint_iron', 'k': C + 'ticking', 's': 'counterpane' if made else 'bare_ticking', 'p': 'pillow' if made else 'bare_pillow'}
    e = [element([0, 5, 0], [16, 10, 16], {'all': 'k', 'up': 's'})]
    if made:
        # The counterpane hangs over the sides.
        e.append(element([-0.25, 4, 0], [16.25, 10.1, 16], {'east': 's', 'west': 's', 'up': 's'}))
    if head:
        e += [element([0, 0, 14.5], [1.5, 17, 16], {'all': 'i'}), element([14.5, 0, 14.5], [16, 17, 16], {'all': 'i'}),
              element([1.5, 15, 15], [14.5, 16, 15.5], {'all': 'i'}), element([1.5, 10, 15], [14.5, 11, 15.5], {'all': 'i'})]
        for x in (3.5, 6, 8.5, 11):
            e.append(element([x, 11, 15], [x + 1, 15, 15.5], {'all': 'i'}))
        e.append(element([2, 10, 9], [14, 12.5, 14.5], {'all': 'p'}))
        e += [element([0, 0, 0], [1.5, 5, 1.5], {'all': 'i'}), element([14.5, 0, 0], [16, 5, 1.5], {'all': 'i'})]
    else:
        e += [element([0, 0, 0], [1.5, 12, 1.5], {'all': 'i'}), element([14.5, 0, 0], [16, 12, 1.5], {'all': 'i'}),
              element([1.5, 11, 0.5], [14.5, 12, 1], {'all': 'i'}), element([1.5, 8, 0.5], [14.5, 9, 1], {'all': 'i'}),
              element([0, 0, 14.5], [1.5, 5, 16], {'all': 'i'}), element([14.5, 0, 14.5], [16, 5, 16], {'all': 'i'})]
    return model(e, t, 'paint_iron')


def nightstand_model(stage):
    t = {'w': 'table_paint', 'b': C + 'lamp_base', 's': C + 'lamp_shade', 'm': 'milk', 'g': 'empty_glass'}
    e = [element([2, 9, 2], [14, 10, 14], {'all': 'w'}), element([2.5, 0, 2.5], [13.5, 9, 13.5], {'all': 'w'}),
         element([7, 10, 8], [11, 11, 12], {'all': 'b'}), element([8.5, 11, 9.5], [9.5, 15, 10.5], {'all': 'b'}),
         element([6, 15, 7], [12, 20, 13], {'north': 's', 'south': 's', 'east': 's', 'west': 's', 'up': 's'})]
    if stage in (1, 2):
        e.append(element([3.5, 10, 3.5], [6, 14, 6], {'all': 'm' if stage == 1 else 'g'}))
    if stage == 3:
        # On its side by the edge, the milk out across the top, down the front and onto the floor.
        e += [element([3, 10, 2.5], [7, 12.5, 5], {'all': 'g'}), element([4, 10, 2], [12, 10.1, 8], {'up': 'm', 'north': 'm'}),
              element([7, 3, 1.9], [8.2, 10, 2], {'north': 'm', 'south': 'm'}), element([5, 0, 0.5], [10, 0.1, 2], {'up': 'm'})]
    return model(e, t, 'table_paint')


def dresser_model(stage):
    t = {'w': 'dresser_paint', 'f': 'dresser_front', 'd': C + 'drawer_side'}
    e = [element([1, 0, 3], [15, 16, 16], {'all': 'w', 'north': 'f'})]
    if stage == 1:
        e.append(element([2, 11, -4], [14, 15, 3], {'all': 'd', 'north': 'f'}, uv={'north': [1, 1, 15, 5]}))
    return model(e, t, 'dresser_paint')


def washstand_model():
    t = {'w': 'table_paint', 'm': 'marble', 'c': 'china'}
    e = [element([1, 11, 6], [15, 12, 16], {'all': 'm'})]
    for x, z in ((1.5, 6.5), (13.5, 6.5), (1.5, 14.5), (13.5, 14.5)):
        e.append(element([x, 0, z], [x + 1, 11, z + 1], {'all': 'w'}))
    e += [element([3, 12, 7], [13, 14, 15], {'all': 'c'}), element([6, 12.5, 9], [10, 19, 13], {'all': 'c'}), element([9.5, 17, 10.5], [11, 18, 11.5], {'all': 'c'})]
    return model(e, t, 'marble')


def sheet_model():
    t = {'h': 'heap'}
    e = [element([0, 0, 1], [15, 1.5, 15], {'all': 'h'}), element([2, 1.5, 3], [11, 3, 12], {'all': 'h'}), element([4, 3, 5], [8, 4, 9], {'all': 'h'})]
    return model(e, t, 'heap')


def hall_table_model(stage):
    t = {'w': 'table_paint', 'd': 'diary', 'e': 'envelope'}
    e = [element([1, 12, 8], [15, 13, 16], {'all': 'w'})]
    for x, z in ((1.5, 8.5), (13.5, 8.5), (1.5, 14.5), (13.5, 14.5)):
        e.append(element([x, 0, z], [x + 1, 12, z + 1], {'all': 'w'}))
    if stage == 1:
        e.append(element([4, 13, 9.5], [11, 14.5, 14.5], {'all': 'd'}))
    if stage == 2:
        e.append(element([4, 13, 10], [12, 13.25, 14.5], {'all': 'e'}))
    return model(e, t, 'table_paint')


def models():
    m = {'washstand_0': washstand_model(), 'sheet_0': sheet_model()}
    for s in range(4):
        m[f'bed_{s}'] = bed_model(s)
    for s in range(3):
        m[f'hall_table_{s}'] = hall_table_model(s)
    for s in range(4):
        m[f'nightstand_{s}'] = nightstand_model(s)
    for s in range(2):
        m[f'dresser_{s}'] = dresser_model(s)
    return m


KINDS = ['bed', 'nightstand', 'dresser', 'washstand', 'sheet', 'hall_table']
STAGES = {'bed': 4, 'nightstand': 4, 'dresser': 2, 'hall_table': 3}
STAGE_MAX = 4
FACING_Y = {'north': 0, 'east': 90, 'south': 180, 'west': 270}
NAMES = {'block.the_oldest_house.off_season_fitting': 'Guesthouse Fitting', 'item.the_oldest_house.off_season_whistle': 'Bronze Whistle'}


def files():
    out = {f'models/block/off_season/{k}.json': v for k, v in models().items()}
    variants = {}
    for kind in KINDS:
        for facing, y in FACING_Y.items():
            for stage in range(STAGE_MAX):
                drawn = stage if stage < STAGES.get(kind, 1) else 0
                v = {'model': P + f'{kind}_{drawn}'}
                if y:
                    v['y'] = y
                variants[f'facing={facing},kind={kind},stage={stage}'] = v
    out['blockstates/off_season_fitting.json'] = {'variants': variants}
    out['models/item/off_season_whistle.json'] = {'parent': 'minecraft:item/generated', 'textures': {'layer0': NS + 'item/off_season_whistle'}}
    return out


def main():
    args = argparse.ArgumentParser(description=__doc__); args.add_argument('--check', action='store_true'); check = args.parse_args().check
    images, data = textures(), files()
    ms = models()
    for key, obj in ms.items():
        for tex in obj['textures'].values():
            if tex.startswith(P):
                assert f'block/off_season/{tex[len(P):]}.png' in images, (key, tex)
            elif tex.startswith(C):
                assert (A / 'textures/block/cold_room' / (tex[len(C):] + '.png')).exists(), (key, tex)
    # Made is not stripped; the milk is not the empty glass; the shut chest is not the open one.
    assert ms['bed_0'] != ms['bed_2'] and ms['nightstand_1'] != ms['nightstand_2'] != ms['nightstand_3'] and ms['dresser_0'] != ms['dresser_1']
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
    if check:
        for key, name in NAMES.items():
            assert lang.get(key) == name, key
    else:
        lang.update(NAMES); lang_path.write_text(flicker.dumps(lang, indent=2, ensure_ascii=False) + '\n')
    print(('Verified' if check else 'Drew') + f' Off Season: {len(images)} textures, {len(data)} models and states.')


if __name__ == '__main__':
    main()

"""0.4.809, The Night Collection: the street's things (CollectionBlock), drawn facing north. A wheeled bin with its lid shut; the things put
out beside the porches (a black bag, a broken microwave, a carpet rolled and tied with string, a standard lamp, a child's car seat, a box
of plates, a fan heater); a porch light off and on; a house's window dark, lit, and with its sash up; and an access panel on the refuse
truck's body, shut and open on the dark. The houses' brick, the road and the pavement are the game's own.
--check verifies everything."""
from pathlib import Path
from PIL import Image, ImageDraw
import argparse, json
import flicker

ROOT = Path(__file__).resolve().parents[1]; A = ROOT / 'src/main/resources/assets/the_oldest_house'; NS = 'the_oldest_house:'
T = 'block/night_collection/'
KINDS = ['bin', 'bag', 'microwave', 'carpet', 'lamp', 'car_seat', 'plates', 'heater', 'porch_light', 'window', 'panel']
STAGES = {'bin': 1, 'bag': 1, 'microwave': 1, 'carpet': 1, 'lamp': 1, 'car_seat': 1, 'plates': 1, 'heater': 1, 'porch_light': 2, 'window': 3, 'panel': 2}


def plain(colour, edge=None):
    im = Image.new('RGBA', (16, 16), colour); d = ImageDraw.Draw(im)
    if edge: d.rectangle((0, 0, 15, 15), outline=edge)
    return im


def bin_side():
    im = plain('#2f4a3a'); d = ImageDraw.Draw(im)
    for x in (3, 7, 11): d.line((x, 2, x, 14), fill='#274031')
    d.line((0, 1, 15, 1), fill='#3d5d49'); d.line((0, 15, 15, 15), fill='#1f3328')
    return im


def bin_front():
    im = bin_side(); d = ImageDraw.Draw(im)
    d.rectangle((5, 5, 10, 9), fill='#d8d2c0'); d.text((6, 4), '', fill='#000')
    d.line((6, 7, 9, 7), fill='#5a5a5a')
    return im


def bin_lid():
    im = plain('#264034', '#1b2e25'); d = ImageDraw.Draw(im)
    d.rectangle((2, 12, 13, 14), fill='#1b2e25'); d.line((3, 13, 12, 13), fill='#355a47')
    return im


def bag():
    im = plain('#17181a'); d = ImageDraw.Draw(im)
    for x, y, w in ((2, 3, 4), (9, 5, 3), (4, 10, 5), (11, 12, 2)): d.line((x, y, x + w, y + 1), fill='#3a3d42')
    d.point((7, 7), fill='#55595f'); d.point((12, 3), fill='#55595f')
    return im


def microwave_front():
    im = plain('#c9c9c4', '#8f8f8a'); d = ImageDraw.Draw(im)
    d.rectangle((1, 2, 10, 13), fill='#26292b', outline='#6b6b67'); d.line((2, 3, 6, 3), fill='#4a5257')
    d.line((3, 6, 9, 12), fill='#8a9196')
    d.rectangle((12, 3, 14, 5), fill='#3a3d3f')
    for y in (7, 9, 11): d.line((12, y, 14, y), fill='#7a7a76')
    return im


def carpet_side():
    im = plain('#7d2e2a'); d = ImageDraw.Draw(im)
    for x in range(0, 16, 4): d.line((x, 0, x + 2, 15), fill='#943b34')
    for x in (3, 12): d.rectangle((x, 0, x, 15), fill='#d8c79a')
    return im


def carpet_end():
    im = plain('#6a2622'); d = ImageDraw.Draw(im)
    for r in (6, 4, 2): d.ellipse((7.5 - r, 7.5 - r, 7.5 + r, 7.5 + r), outline='#a0463d')
    d.point((7, 7), fill='#2e0f0d')
    return im


def shade():
    im = plain('#e3d4b0'); d = ImageDraw.Draw(im)
    for x in range(1, 16, 3): d.line((x, 0, x, 15), fill='#d6c59e')
    d.line((0, 15, 15, 15), fill='#b9a67c')
    return im


def fabric():
    im = plain('#3d4148'); d = ImageDraw.Draw(im)
    for y in range(1, 16, 3): d.line((0, y, 15, y), fill='#353840')
    d.rectangle((6, 4, 9, 12), fill='#2a2c31')
    return im


def cardboard():
    im = plain('#b48a58', '#8e6a40'); d = ImageDraw.Draw(im)
    d.line((0, 7, 15, 7), fill='#c9a06a'); d.line((2, 10, 9, 10), fill='#5a4a3a')
    return im


def plates_top():
    im = cardboard(); d = ImageDraw.Draw(im)
    for cx, cy in ((5, 5), (11, 5), (5, 11), (11, 11)):
        d.ellipse((cx - 3, cy - 3, cx + 2, cy + 2), fill='#ecebe4', outline='#bdbcb4'); d.ellipse((cx - 1, cy - 1, cx, cy), fill='#d9d8d0')
    return im


def grille():
    im = plain('#d8d0b8', '#9e957c'); d = ImageDraw.Draw(im)
    d.rectangle((2, 3, 13, 11), fill='#4a463e')
    for y in range(4, 11, 2): d.line((3, y, 12, y), fill='#8a8270')
    d.rectangle((10, 13, 12, 14), fill='#a8402e')
    return im


def porch_glass(on):
    im = plain('#fff1c4' if on else '#8d8a80', '#2a2a2a'); d = ImageDraw.Draw(im)
    if on: d.rectangle((4, 4, 11, 11), fill='#ffffff')
    else: d.rectangle((4, 4, 11, 11), fill='#a7a398')
    return im


def window(state):
    lit = state > 0
    im = plain('#f0eee6'); d = ImageDraw.Draw(im)
    glass = '#f2c66a' if lit else '#1a2230'
    d.rectangle((1, 1, 14, 14), fill='#d8d4c8'); d.rectangle((2, 2, 13, 7), fill=glass); d.rectangle((2, 9, 13, 13), fill=glass)
    if lit:
        d.rectangle((2, 2, 4, 13), fill='#c98f4a'); d.rectangle((11, 2, 13, 13), fill='#c98f4a')
    else:
        d.line((3, 3, 6, 6), fill='#2c3a4e')
    if state == 2:
        d.rectangle((2, 9, 13, 13), fill='#ffe3a0'); d.rectangle((2, 6, 13, 8), fill='#d8d4c8'); d.rectangle((2, 2, 13, 5), fill=glass)
    d.line((1, 8, 14, 8), fill='#bcb7a8')
    return im


def panel(state):
    if state == 1:
        im = plain('#050506'); d = ImageDraw.Draw(im); d.rectangle((0, 0, 15, 15), outline='#3b3e40'); d.rectangle((1, 1, 14, 14), outline='#141516')
        return im
    im = plain('#a7abad', '#5e6264'); d = ImageDraw.Draw(im)
    for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)): d.point((x, y), fill='#6c7072')
    d.rectangle((11, 7, 13, 9), fill='#3c3f41'); d.line((12, 8, 13, 8), fill='#d0d4d6')
    d.line((1, 1, 14, 1), fill='#c4c8ca')
    return im


def textures():
    return {T + 'bin_side.png': bin_side(), T + 'bin_front.png': bin_front(), T + 'bin_lid.png': bin_lid(), T + 'wheel.png': plain('#141414', '#2a2a2a'),
            T + 'bag.png': bag(), T + 'microwave_front.png': microwave_front(), T + 'microwave.png': plain('#c9c9c4', '#8f8f8a'),
            T + 'carpet_side.png': carpet_side(), T + 'carpet_end.png': carpet_end(), T + 'shade.png': shade(), T + 'brass.png': plain('#9a7a3a', '#6e5626'),
            T + 'fabric.png': fabric(), T + 'shell.png': plain('#222326', '#151517'), T + 'cardboard.png': cardboard(), T + 'plates_top.png': plates_top(),
            T + 'grille.png': grille(), T + 'heater.png': plain('#d8d0b8', '#9e957c'), T + 'porch_off.png': porch_glass(False), T + 'porch_on.png': porch_glass(True),
            T + 'lamp_metal.png': plain('#2b2b2b', '#1a1a1a'), T + 'window_dark.png': window(0), T + 'window_lit.png': window(1), T + 'window_open.png': window(2),
            T + 'panel_shut.png': panel(0), T + 'panel_open.png': panel(1)}


def el(a, b, faces, rot=None):
    e = {'from': list(a), 'to': list(b), 'faces': {f: {'texture': '#' + t, 'uv': [0, 0, 16, 16]} for f, t in faces.items()}}
    if rot: e['rotation'] = rot
    return e


SIDES = ('north', 'south', 'east', 'west')
ALL = SIDES + ('up', 'down')


def tex(**kw):
    t = {k: (v if ':' in v else NS + v) for k, v in kw.items()}
    t.setdefault('particle', next(iter(t.values())))
    return t


def model(textures_, elements):
    return {'parent': 'minecraft:block/block', 'render_type': 'minecraft:cutout', 'textures': textures_, 'elements': elements}


def every(t):
    return {s: t for s in ALL}


def models():
    out = {}; M = 'models/block/night_collection/'
    out[M + 'bin_0.json'] = model(tex(side=T + 'bin_side', front=T + 'bin_front', lid=T + 'bin_lid', wheel=T + 'wheel'), [
        el((3, 1, 3), (13, 15, 13.5), {'north': 'front', 'south': 'side', 'east': 'side', 'west': 'side', 'down': 'side'}),
        el((2.5, 15, 2.5), (13.5, 16, 14), {**{s: 'lid' for s in SIDES}, 'up': 'lid', 'down': 'lid'}),
        el((3, 0, 12), (5, 2, 14), every('wheel')), el((11, 0, 12), (13, 2, 14), every('wheel')),
        el((4, 13, 13.5), (12, 14.5, 15), every('lid'))])
    out[M + 'bag_0.json'] = model(tex(bag=T + 'bag'), [el((3, 0, 3), (13, 8, 13), every('bag')), el((5, 8, 5), (11, 10, 11), every('bag')),
                                                      el((7, 10, 7), (9, 12, 9), every('bag'))])
    out[M + 'microwave_0.json'] = model(tex(front=T + 'microwave_front', body=T + 'microwave'), [
        el((2, 0, 4), (14, 8, 13), {'north': 'front', 'south': 'body', 'east': 'body', 'west': 'body', 'up': 'body', 'down': 'body'})])
    out[M + 'carpet_0.json'] = model(tex(side=T + 'carpet_side', end=T + 'carpet_end'), [
        el((0, 0, 5.5), (16, 5, 10.5), {'north': 'side', 'south': 'side', 'up': 'side', 'down': 'side', 'east': 'end', 'west': 'end'})])
    out[M + 'lamp_0.json'] = model(tex(shade=T + 'shade', brass=T + 'brass'), [
        el((5, 0, 5), (11, 1, 11), every('brass')), el((7.5, 1, 7.5), (8.5, 11, 8.5), every('brass')),
        el((4, 11, 4), (12, 16, 12), {**{s: 'shade' for s in SIDES}, 'down': 'shade'})])
    out[M + 'car_seat_0.json'] = model(tex(fabric=T + 'fabric', shell=T + 'shell'), [
        el((3, 0, 3), (13, 3, 14), every('shell')), el((4, 3, 4), (12, 5, 11), every('fabric')),
        el((3, 3, 11), (13, 11, 14), {'north': 'fabric', 'south': 'shell', 'east': 'shell', 'west': 'shell', 'up': 'shell', 'down': 'shell'}),
        el((3, 3, 3), (4, 7, 11), every('shell')), el((12, 3, 3), (13, 7, 11), every('shell'))])
    out[M + 'plates_0.json'] = model(tex(box=T + 'cardboard', top=T + 'plates_top'), [
        el((3, 0, 3), (13, 8, 13), {**{s: 'box' for s in SIDES}, 'up': 'top', 'down': 'box'})])
    out[M + 'heater_0.json'] = model(tex(front=T + 'grille', body=T + 'heater'), [
        el((4, 0, 5), (12, 9, 11), {'north': 'front', 'south': 'body', 'east': 'body', 'west': 'body', 'up': 'body', 'down': 'body'})])
    for i, glass in enumerate(('porch_off', 'porch_on')):
        out[M + f'porch_light_{i}.json'] = model(tex(glass=T + glass, metal=T + 'lamp_metal'), [
            el((7, 6, 14), (9, 8, 16), every('metal')), el((6, 4, 12), (10, 10, 14), {**{s: 'glass' for s in SIDES}, 'up': 'metal', 'down': 'glass'}),
            el((5.5, 10, 11.5), (10.5, 11, 14.5), every('metal'))])
    for i, glass in enumerate(('window_dark', 'window_lit', 'window_open')):
        out[M + f'window_{i}.json'] = model(tex(glass=T + glass, brick='minecraft:block/bricks'), [
            el((0, 0, 0), (16, 16, 16), {'north': 'glass', 'south': 'brick', 'east': 'brick', 'west': 'brick', 'up': 'brick', 'down': 'brick'})])
    for i, face in enumerate(('panel_shut', 'panel_open')):
        out[M + f'panel_{i}.json'] = model(tex(face=T + face, body='minecraft:block/green_concrete'), [
            el((0, 0, 0), (16, 16, 16), {'north': 'face', 'south': 'body', 'east': 'body', 'west': 'body', 'up': 'body', 'down': 'body'})])
    return out


FACING_Y = {'north': 0, 'east': 90, 'south': 180, 'west': 270}


def files():
    out = dict(models()); variants = {}
    for facing, y in FACING_Y.items():
        for kind in KINDS:
            for stage in range(3):
                v = {'model': NS + f'block/night_collection/{kind}_{min(stage, STAGES[kind] - 1)}'}
                if y: v['y'] = y
                variants[f'facing={facing},kind={kind},stage={stage}'] = v
    out['blockstates/collection_fitting.json'] = {'variants': variants}
    return out


NAMES = {'block.the_oldest_house.collection_fitting': 'Street Fitting'}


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
    print(('Verified' if check else 'Drew') + f' the Night Collection: {len(images)} textures, {len(data)} models and states.')


if __name__ == '__main__':
    main()

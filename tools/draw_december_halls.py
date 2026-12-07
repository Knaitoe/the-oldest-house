"""The halls and hazards of the owner's list of December 7. 0.4.801, the Delivery Passage: the roll cages' wire, taped boxes and the
six printed pictures on the boxes (a lamp, an armchair, a clock, a kettle, a rug, a standard lamp), the cage's two halves as models,
its states and its name. 0.4.802, the Soft Landing: the carpet, flat, sagging, dimpled, rolled back and lifted. 0.4.803, the Room Above: the
lath and plaster ceiling, whole and cracked. --check verifies
everything."""
from pathlib import Path
from PIL import Image, ImageDraw
import argparse, json
import flicker

ROOT = Path(__file__).resolve().parents[1]; A = ROOT / 'src/main/resources/assets/the_oldest_house'; NS = 'the_oldest_house:'
PICTURES = ['lamp', 'armchair', 'clock', 'kettle', 'rug', 'standard_lamp']
CARD, CARD_DARK, CARD_LIGHT, TAPE, INK = '#a9804f', '#7d5c37', '#c49a66', '#c9b38a', '#2b2622'


def mesh():
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    for i in range(0, 16, 5):
        d.line((i, 0, i, 15), fill='#8e9396'); d.line((0, i, 15, i), fill='#8e9396')
    d.rectangle((0, 0, 15, 15), outline='#6f7477'); d.line((1, 1, 14, 1), fill='#b5babd')
    return im


def card():
    im = Image.new('RGBA', (16, 16), CARD); d = ImageDraw.Draw(im)
    d.line((0, 7, 15, 7), fill=CARD_DARK); d.line((0, 8, 15, 8), fill=TAPE); d.line((0, 15, 15, 15), fill=CARD_DARK)
    d.line((7, 0, 7, 6), fill=TAPE); d.line((1, 1, 5, 1), fill=CARD_LIGHT); d.line((9, 10, 13, 10), fill=CARD_LIGHT)
    return im


def wheel():
    im = Image.new('RGBA', (16, 16), '#2e2c2b'); d = ImageDraw.Draw(im); d.rectangle((5, 5, 10, 10), fill='#5b5753')
    return im


def picture(name):
    """A box's side with a label printed in one ink: the thing inside, drawn plainly, as a catalogue would."""
    im = card(); d = ImageDraw.Draw(im)
    d.rectangle((2, 2, 13, 13), fill='#e3d8c2', outline=CARD_DARK)
    if name == 'lamp':
        d.polygon([(5, 4), (10, 4), (11, 8), (4, 8)], outline=INK); d.line((7, 9, 7, 11), fill=INK); d.line((5, 12, 10, 12), fill=INK)
    elif name == 'armchair':
        d.rectangle((5, 4, 10, 8), outline=INK); d.rectangle((3, 7, 12, 10), outline=INK); d.line((4, 11, 4, 12), fill=INK); d.line((11, 11, 11, 12), fill=INK)
    elif name == 'clock':
        d.ellipse((4, 4, 11, 11), outline=INK); d.line((7, 5, 7, 8), fill=INK); d.line((7, 8, 9, 9), fill=INK)
    elif name == 'kettle':
        d.polygon([(5, 6), (10, 6), (11, 11), (4, 11)], outline=INK); d.arc((5, 3, 10, 8), 180, 360, fill=INK); d.line((11, 8, 12, 7), fill=INK)
    elif name == 'rug':
        d.rectangle((4, 5, 11, 10), outline=INK); d.rectangle((6, 7, 9, 8), outline=INK)
        for x in (4, 6, 8, 10, 11): d.point((x, 11), fill=INK); d.point((x, 4), fill=INK)
    elif name == 'standard_lamp':
        d.polygon([(6, 3), (9, 3), (10, 6), (5, 6)], outline=INK); d.line((7, 7, 7, 11), fill=INK); d.line((5, 12, 10, 12), fill=INK)
    return im


def carpet(dark=False):
    base, line, fleck = ('#5e2a23', '#4a201b', '#7a3a2e') if not dark else ('#47201b', '#381915', '#5a2b23')
    im = Image.new('RGBA', (16, 16), base); d = ImageDraw.Draw(im)
    for y in range(0, 16, 4): d.line((0, y, 15, y), fill=line)
    for x, y in ((2, 1), (9, 2), (5, 6), (13, 7), (1, 10), (10, 11), (6, 14)): d.point((x, y), fill=fleck)
    d.rectangle((0, 0, 15, 15), outline=line)
    return im


def underside():
    im = Image.new('RGBA', (16, 16), '#8a7a62'); d = ImageDraw.Draw(im)
    for y in range(1, 16, 3): d.line((0, y, 15, y), fill='#7a6b55')
    return im


def plaster(cracked=False):
    im = Image.new('RGBA', (16, 16), '#cfc6b2'); d = ImageDraw.Draw(im)
    for x, y in ((3, 2), (11, 4), (6, 9), (13, 12), (1, 13)): d.point((x, y), fill='#bdb39d')
    d.line((0, 15, 15, 15), fill='#b7ad97')
    if cracked:
        d.line((2, 3, 6, 7), fill='#6d6250'); d.line((6, 7, 5, 11), fill='#6d6250'); d.line((6, 7, 12, 9), fill='#6d6250')
        d.line((12, 9, 14, 13), fill='#6d6250'); d.rectangle((7, 8, 9, 8), fill='#8b6f4a')
    return im


def lath():
    im = Image.new('RGBA', (16, 16), '#3b2f24'); d = ImageDraw.Draw(im)
    for y in range(1, 16, 4): d.rectangle((0, y, 15, y + 1), fill='#7d6243')
    return im


def textures():
    out = {'block/lath_ceiling/plaster.png': plaster(), 'block/lath_ceiling/cracked.png': plaster(True), 'block/lath_ceiling/lath.png': lath(),'block/soft_carpet/carpet.png': carpet(), 'block/soft_carpet/dimpled.png': carpet(True), 'block/soft_carpet/underside.png': underside(),'block/delivery/mesh.png': mesh(), 'block/delivery/card.png': card(), 'block/delivery/wheel.png': wheel()}
    for p in PICTURES: out[f'block/delivery/picture_{p}.png'] = picture(p)
    return out


def el(a, b, faces):
    return {'from': a, 'to': b, 'faces': {f: {'texture': '#' + t, 'uv': [0, 0, 16, 16]} for f, t in faces.items()}}


SIDES = ('north', 'south', 'east', 'west')


def models():
    tex = {'mesh': NS + 'block/delivery/mesh', 'card': NS + 'block/delivery/card', 'wheel': NS + 'block/delivery/wheel', 'particle': NS + 'block/delivery/card'}
    shell = lambda h: el([1, 0, 1], [15, h, 15], {s: 'mesh' for s in SIDES})
    out = {}
    lower = [shell(16), el([2, 1.5, 2], [14, 15.9, 14], {**{s: 'card' for s in SIDES}, 'up': 'card', 'down': 'card'}),
             el([1, 1, 1], [15, 1.5, 15], {'up': 'mesh', 'down': 'mesh'})]
    for x, z in ((1.5, 1.5), (12.5, 1.5), (1.5, 12.5), (12.5, 12.5)):
        lower.append(el([x, 0, z], [x + 2, 1, z + 2], {**{s: 'wheel' for s in SIDES}, 'down': 'wheel'}))
    out['models/block/delivery/cage_lower.json'] = {'render_type': 'minecraft:cutout', 'textures': tex, 'elements': lower}
    for p in PICTURES:
        t = dict(tex); t['picture'] = NS + f'block/delivery/picture_{p}'
        upper = [shell(14), el([1, 13.9, 1], [15, 14, 15], {'up': 'mesh', 'down': 'mesh'}),
                 el([2, 0, 2], [14, 12, 14], {'north': 'picture', 'south': 'card', 'east': 'card', 'west': 'card', 'up': 'card'})]
        out[f'models/block/delivery/cage_upper_{p}.json'] = {'render_type': 'minecraft:cutout', 'textures': t, 'elements': upper}
    ct = {'carpet': NS + 'block/soft_carpet/carpet', 'under': NS + 'block/soft_carpet/underside', 'particle': NS + 'block/soft_carpet/carpet'}
    dt = dict(ct); dt['carpet'] = NS + 'block/soft_carpet/dimpled'
    flat = lambda y0, y1: el([0, y0, 0], [16, y1, 16], {**{s: 'carpet' for s in SIDES}, 'up': 'carpet', 'down': 'under'})
    out['models/block/soft_carpet/flat.json'] = {'textures': ct, 'elements': [flat(15, 16)]}
    out['models/block/soft_carpet/sag.json'] = {'textures': ct, 'elements': [flat(14, 15)]}
    out['models/block/soft_carpet/dimpled.json'] = {'textures': dt, 'elements': [flat(14, 15)]}
    # Rolled back to the west wall: a roll along the wall, its row's floor left bare.
    out['models/block/soft_carpet/rolled.json'] = {'textures': ct, 'elements': [
        el([0, 15, 0], [4, 19, 16], {**{s: 'carpet' for s in SIDES}, 'up': 'carpet', 'down': 'under'})]}
    out['models/block/soft_carpet/lifted.json'] = {'textures': ct, 'elements': []}
    for crack in (False, True):
        t = {'down': NS + 'block/lath_ceiling/' + ('cracked' if crack else 'plaster'), 'lath': NS + 'block/lath_ceiling/lath',
             'particle': NS + 'block/lath_ceiling/plaster'}
        out[f'models/block/lath_ceiling/{"cracked" if crack else "whole"}.json'] = {'textures': t, 'elements': [
            el([0, 0, 0], [16, 16, 16], {**{s: 'lath' for s in SIDES}, 'up': 'lath', 'down': 'down'})]}
    return out


LAYS = ['flat', 'sag', 'dimpled', 'rolled', 'lifted']
FACING_Y = {'north': 0, 'east': 90, 'south': 180, 'west': 270}


def files():
    out = dict(models()); variants = {}
    for facing, y in FACING_Y.items():
        for half in ('lower', 'upper'):
            for p in PICTURES:
                v = {'model': NS + ('block/delivery/cage_lower' if half == 'lower' else f'block/delivery/cage_upper_{p}')}
                if y: v['y'] = y
                variants[f'facing={facing},half={half},picture={p}'] = v
    out['blockstates/delivery_cage.json'] = {'variants': variants}
    carpet_variants = {}
    roll_y = {'west': 0, 'north': 90, 'east': 180, 'south': 270}
    for facing in FACING_Y:
        for lay in LAYS:
            v = {'model': NS + 'block/soft_carpet/' + lay}
            if lay == 'rolled' and roll_y[facing]: v['y'] = roll_y[facing]
            carpet_variants[f'facing={facing},lay={lay}'] = v
    out['blockstates/soft_carpet.json'] = {'variants': carpet_variants}
    out['blockstates/lath_ceiling.json'] = {'variants': {'cracked=false': {'model': NS + 'block/lath_ceiling/whole'},
                                                         'cracked=true': {'model': NS + 'block/lath_ceiling/cracked'}}}
    return out


NAMES = {'block.the_oldest_house.delivery_cage': 'Roll Cage', 'block.the_oldest_house.soft_carpet': 'Fitted Carpet',
         'block.the_oldest_house.lath_ceiling': 'Lath and Plaster'}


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
    print(('Verified' if check else 'Drew') + f' the December halls: {len(images)} textures, {len(data)} models and states.')


if __name__ == '__main__':
    main()

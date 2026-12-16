"""The halls and hazards of the owner's list of December 7. 0.4.801, the Delivery Passage: the roll cages' wire, taped boxes and the
six printed pictures on the boxes (a lamp, an armchair, a clock, a kettle, a rug, a standard lamp), the cage's two halves as models,
its states and its name, and the room's one rug, four blocks by four. 0.4.802, the Soft Landing: the carpet, flat, sagging, dimpled, rolled back and lifted. 0.4.803, the Room Above: the
lath and plaster ceiling, whole and cracked. 0.4.804, the closing fire doors: the doors shut and open, what holds them, the bays,
and the extinguisher and stacking chair as things to carry. --check verifies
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


RUG_WIDE, RUG_DEEP = 4, 4


def rug():
    """The Delivery Passage room's one rug (the owner, December 8: "the rug is fucked up": it was sixteen little rugs), painted
    whole at sixteen pixels a block, four by four. A worn wool rug of the kind the boxes picture: a dark binding, a faded red border
    with a cream guard either side and small tan diamonds along it, a dusty rose field with a little abrash, a stepped medallion in
    the middle in navy and cream with navy corners, and the pile worn pale along the west side, where feet go between the door and
    the armchair. Each block shows its own sixteen pixels of it."""
    import random
    W, H = RUG_WIDE * 16, RUG_DEEP * 16
    im = Image.new('RGBA', (W, H)); px = im.load(); rng = random.Random(801)
    for y in range(H):
        for x in range(W):
            k = rng.randint(-6, 6) + (4 if (y // 9) % 2 else 0)
            px[x, y] = (0x8a + k, 0x5a + k, 0x52 + k, 255)
    d = ImageDraw.Draw(im)
    d.rectangle((0, 0, W - 1, H - 1), outline='#3a2622'); d.rectangle((1, 1, W - 2, H - 2), outline='#4a302a')
    d.rectangle((2, 2, W - 3, H - 3), outline='#d2bf98')
    d.rectangle((3, 3, W - 4, 8), fill='#7a2e28'); d.rectangle((3, H - 9, W - 4, H - 4), fill='#7a2e28')
    d.rectangle((3, 3, 8, H - 4), fill='#7a2e28'); d.rectangle((W - 9, 3, W - 4, H - 4), fill='#7a2e28')
    for i in range(11, W - 10, 6):
        for (cx, cy) in ((i, 5), (i, H - 6), (5, i), (W - 6, i)):
            d.polygon([(cx, cy - 1), (cx + 1, cy), (cx, cy + 1), (cx - 1, cy)], fill='#c49a66')
    d.rectangle((9, 9, W - 10, H - 10), outline='#d2bf98')
    cx, cy = W // 2, H // 2
    for r_, col in ((15, '#d2bf98'), (13, '#2f4a5c'), (9, '#8a5a52'), (7, '#d2bf98'), (5, '#2f4a5c'), (2, '#7a2e28')):
        d.polygon([(cx, cy - r_), (cx + r_, cy), (cx, cy + r_), (cx - r_, cy)], fill=col)
    for (sx, sy) in ((1, 1), (-1, 1), (1, -1), (-1, -1)):
        x0, y0 = (10 if sx > 0 else W - 11), (10 if sy > 0 else H - 11)
        d.polygon([(x0, y0), (x0 + sx * 7, y0), (x0, y0 + sy * 7)], fill='#2f4a5c')
    for y in range(10, H - 10):
        for x in range(10, 26):
            r0, g0, b0, a0 = px[x, y]
            if (x + y * 3) % 5: px[x, y] = (min(255, r0 + 14), min(255, g0 + 12), min(255, b0 + 10), a0)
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


DOOR, DOOR_DARK, DOOR_LIGHT, STEEL, GLASS, WIRE = '#6f7d74', '#56625a', '#87958b', '#a3a6a8', '#a9bcc0', '#7d8b8e'


def door(glass=False, kick=False):
    im = Image.new('RGBA', (16, 16), DOOR); d = ImageDraw.Draw(im)
    d.line((0, 0, 0, 15), fill=DOOR_LIGHT); d.line((15, 0, 15, 15), fill=DOOR_DARK)
    if glass:
        d.rectangle((4, 3, 11, 13), fill=GLASS, outline=DOOR_DARK)
        for i in range(5, 13, 3): d.line((5, i, 10, i), fill=WIRE)
        for i in range(6, 11, 3): d.line((i, 4, i, 12), fill=WIRE)
    if kick:
        d.rectangle((0, 11, 15, 15), fill=STEEL); d.line((0, 11, 15, 11), fill='#c4c7c9')
        d.rectangle((2, 1, 13, 2), fill='#b9bcbd'); d.line((2, 3, 13, 3), fill=DOOR_DARK)
    return im


def plain(colour, edge=None):
    im = Image.new('RGBA', (16, 16), colour); d = ImageDraw.Draw(im)
    if edge: d.rectangle((0, 0, 15, 15), outline=edge)
    return im


def extinguisher_item():
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    d.rectangle((5, 4, 10, 15), fill='#b3231e'); d.line((5, 4, 5, 15), fill='#d8463e'); d.rectangle((5, 8, 10, 10), fill='#e8e2d0')
    d.rectangle((6, 1, 9, 3), fill='#2b2622'); d.line((9, 2, 13, 6), fill='#2b2622'); d.line((13, 6, 13, 12), fill='#2b2622')
    return im


def chair_item():
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    d.rectangle((4, 1, 11, 6), fill='#2f5d8a'); d.rectangle((3, 8, 12, 9), fill='#2f5d8a'); d.line((4, 1, 11, 1), fill='#4a7cab')
    for x in (4, 11): d.line((x, 6, x, 15), fill='#8d9192')
    d.line((3, 10, 3, 15), fill='#8d9192'); d.line((12, 10, 12, 15), fill='#8d9192')
    return im


def textures():
    out = {'block/fire_door/door.png': door(), 'block/fire_door/door_glass.png': door(glass=True), 'block/fire_door/door_kick.png': door(kick=True),
           'block/fire_door/edge.png': plain(DOOR_DARK), 'block/fire_door/wedge.png': plain('#8a6a45', '#6d5234'), 'block/fire_door/red.png': plain('#b3231e', '#8a1a16'),
           'block/fire_door/chair.png': plain('#2f5d8a', '#264d73'), 'block/fire_door/steel.png': plain('#8d9192', '#6f7375'),
           'item/fire_extinguisher.png': extinguisher_item(), 'item/stacking_chair.png': chair_item(),'block/lath_ceiling/plaster.png': plaster(), 'block/lath_ceiling/cracked.png': plaster(True), 'block/lath_ceiling/lath.png': lath(),'block/soft_carpet/carpet.png': carpet(), 'block/soft_carpet/dimpled.png': carpet(True), 'block/soft_carpet/underside.png': underside(),'block/delivery/mesh.png': mesh(), 'block/delivery/card.png': card(), 'block/delivery/wheel.png': wheel(), 'block/delivery/rug.png': rug()}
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
    ft = {'door': NS + 'block/fire_door/door', 'glass': NS + 'block/fire_door/door_glass', 'kick': NS + 'block/fire_door/door_kick',
          'edge': NS + 'block/fire_door/edge', 'wedge': NS + 'block/fire_door/wedge', 'red': NS + 'block/fire_door/red',
          'chair': NS + 'block/fire_door/chair', 'steel': NS + 'block/fire_door/steel', 'card': NS + 'block/delivery/card', 'particle': NS + 'block/fire_door/door'}
    E = {s: 'edge' for s in SIDES}
    for name, face in (('shut_lower', 'kick'), ('shut_upper', 'door'), ('shut_glass', 'glass')):
        out[f'models/block/fire_door/{name}.json'] = {'textures': ft, 'elements': [el([0, 0, 7], [16, 16, 9], {**E, 'north': face, 'south': face, 'up': 'edge', 'down': 'edge'})]}
    for side, (x0, x1), inner in (('west', (0, 2), 'east'), ('east', (14, 16), 'west')):
        for half, face in (('lower', 'kick'), ('upper', 'glass')):
            out[f'models/block/fire_door/open_{side}_{half}.json'] = {'textures': ft, 'elements': [
                el([x0, 0, 0], [x1, 16, 9], {**E, inner: face, 'west' if inner == 'east' else 'east': 'door', 'up': 'edge', 'down': 'edge'})]}
    out['models/block/fire_door/open_mid.json'] = {'textures': ft, 'elements': []}
    out['models/block/fire_door/held_wedge.json'] = {'textures': ft, 'elements': [el([5, 0, 6], [11, 2, 11], {**{s: 'wedge' for s in SIDES}, 'up': 'wedge', 'down': 'wedge'})]}
    out['models/block/fire_door/held_extinguisher.json'] = {'textures': ft, 'elements': [
        el([5, 0, 5], [11, 11, 11], {**{s: 'red' for s in SIDES}, 'up': 'red', 'down': 'red'}),
        el([7, 11, 7], [9, 13, 9], {**{s: 'edge' for s in SIDES}, 'up': 'edge'})]}
    chair = [el([2, 7, 2], [14, 8, 14], {**{s: 'chair' for s in SIDES}, 'up': 'chair', 'down': 'chair'}),
             el([2, 8, 12], [14, 16, 13], {**{s: 'chair' for s in SIDES}, 'up': 'chair', 'down': 'chair'})]
    for x, z in ((2, 2), (13, 2), (2, 13), (13, 13)):
        chair.append(el([x, 0, z], [x + 1, 7, z + 1], {**{s: 'steel' for s in SIDES}, 'down': 'steel'}))
    out['models/block/fire_door/held_chair.json'] = {'textures': ft, 'elements': chair}
    # Match the four-pixel slit in FireDoorBlock. Keep the grain aligned at the edges.
    for half, face in [('lower', 'kick'), ('upper', 'door')]:
        pieces = []
        for left, right in [(0, 6), (10, 16)]:
            part = el([left, 0, 7], [right, 16, 9], {**E, 'north': face, 'south': face, 'up': 'edge', 'down': 'edge'})
            part['faces']['north']['uv'] = [16-right, 0, 16-left, 16]
            part['faces']['south']['uv'] = [left, 0, right, 16]
            pieces.append(part)
        out[f'models/block/fire_door/ajar_{half}.json'] = {'textures': ft, 'elements': pieces}
    # The chair rests against the north side. Leave the entry face unobstructed.
    def solid(a, b, tex):
        return el(a, b, {s: tex for s in (*SIDES, 'up', 'down')})
    bar = [solid([1, 14, 5.9], [15, 15, 7], 'steel'), solid([2, 7, -5], [14, 8, 6], 'chair'),
           solid([2, 8, 5], [14, 14, 6], 'chair')]
    for x in (2, 13):
        for z in (-5, 5):
            bar.append(solid([x, 0, z], [x+1, 7, z+1], 'steel'))
    out['models/block/fire_door/barred.json'] = {'textures': ft, 'elements': out['models/block/fire_door/shut_lower.json']['elements'] + bar}
    out['models/block/fire_door/store_chair.json'] = {'textures': ft, 'elements': chair}
    out['models/block/fire_door/store_box.json'] = {'textures': ft, 'elements': [
        el([3, 0, 3], [13, 5, 13], {**{s: 'card' for s in SIDES}, 'up': 'card', 'down': 'card'}),
        el([4, 5, 5], [7, 6, 11], {**{s: 'wedge' for s in SIDES}, 'up': 'wedge'}), el([8, 5, 5], [11, 6, 11], {**{s: 'wedge' for s in SIDES}, 'up': 'wedge'})]}
    out['models/block/fire_door/store_box_empty.json'] = {'textures': ft, 'elements': [
        el([3, 0, 3], [13, 5, 13], {**{s: 'card' for s in SIDES}, 'up': 'card', 'down': 'card'})]}
    bracket = el([0, 4, 6], [1, 12, 10], {**{s: 'steel' for s in SIDES}, 'up': 'steel', 'down': 'steel'})
    out['models/block/fire_door/store_extinguisher.json'] = {'textures': ft, 'elements': [bracket,
        el([1, 2, 5], [6, 13, 10], {**{s: 'red' for s in SIDES}, 'up': 'red', 'down': 'red'}), el([3, 13, 7], [5, 15, 9], {**{s: 'edge' for s in SIDES}, 'up': 'edge'})]}
    out['models/block/fire_door/store_bracket.json'] = {'textures': ft, 'elements': [bracket]}
    out['models/block/fire_door/store_none.json'] = {'textures': ft, 'elements': []}
    for item in ('fire_extinguisher', 'stacking_chair'):
        out[f'models/item/{item}.json'] = {'parent': 'minecraft:item/generated', 'textures': {'layer0': NS + 'item/' + item}}
    return out


LAYS = ['flat', 'sag', 'dimpled', 'rolled', 'lifted']
FACING_Y = {'north': 0, 'east': 90, 'south': 180, 'west': 270}


def rug_models():
    """One model a cell: a carpet's thickness, its own share of the one rug on top, the rug's edge on its sides."""
    out = {}; tex = {'rug': NS + 'block/delivery/rug', 'particle': NS + 'block/delivery/rug'}
    s = 16 / RUG_WIDE
    for c in range(RUG_WIDE * RUG_DEEP):
        e, n = c % RUG_WIDE, c // RUG_WIDE; u, v = e * s, n * s
        faces = {'up': [u, v, u + s, v + s], 'down': [u, v, u + s, v + s], 'north': [u, v, u + s, v + .25], 'south': [u, v + s - .25, u + s, v + s],
                 'west': [u, v, u + .25, v + s], 'east': [u + s - .25, v, u + s, v + s]}
        out[f'models/block/delivery/rug_{c}.json'] = {'textures': tex, 'elements': [
            {'from': [0, 0, 0], 'to': [16, 1, 16], 'faces': {f: {'texture': '#rug', 'uv': uv, **({'cullface': 'down'} if f == 'down' else {})} for f, uv in faces.items()}}]}
    return out


def files():
    out = dict(models()); out.update(rug_models()); variants = {}
    for facing, y in FACING_Y.items():
        for half in ('lower', 'upper'):
            for p in PICTURES:
                v = {'model': NS + ('block/delivery/cage_lower' if half == 'lower' else f'block/delivery/cage_upper_{p}')}
                if y: v['y'] = y
                for rolling in ('false', 'true'): variants[f'facing={facing},half={half},picture={p},rolling={rolling}'] = v
    out['blockstates/delivery_cage.json'] = {'variants': variants}
    out['blockstates/delivery_rug.json'] = {'variants': {f'cell={c}': {'model': NS + f'block/delivery/rug_{c}'} for c in range(RUG_WIDE * RUG_DEEP)}}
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
    doors = {}
    for col in ('west', 'mid', 'east'):
        for half in ('lower', 'upper'):
            for opened in ('false', 'true'):
                for wedge in ('none', 'wedge', 'extinguisher', 'chair'):
                    if opened == 'false':
                        m = 'shut_lower' if half == 'lower' else 'shut_upper' if col == 'mid' else 'shut_glass'
                    elif col == 'mid':
                        m = 'held_' + wedge if half == 'lower' and wedge != 'none' else 'open_mid'
                    else:
                        m = f'open_{col}_{half}'
                    key = f'column={col},half={half},open={opened},wedge={wedge}'
                    if opened == 'false' and col == 'mid':
                        if half == 'lower' and wedge == 'chair':
                            m = 'barred'
                        doors['ajar=true,' + key] = {'model': NS + 'block/fire_door/ajar_' + half}
                        key = 'ajar=false,' + key
                    doors[key] = {'model': NS + 'block/fire_door/' + m}
    out['blockstates/fire_door.json'] = {'variants': doors}
    stores = {}
    for kind in ('box', 'extinguisher', 'chair'):
        for left in range(3):
            m = {'box': 'store_box' if left else 'store_box_empty', 'extinguisher': 'store_extinguisher' if left else 'store_bracket',
                 'chair': 'store_chair' if left else 'store_none'}[kind]
            stores[f'kind={kind},left={left}'] = {'model': NS + 'block/fire_door/' + m}
    out['blockstates/wedge_store.json'] = {'variants': stores}
    return out


NAMES = {'block.the_oldest_house.delivery_cage': 'Roll Cage', 'block.the_oldest_house.delivery_rug': 'Rug', 'block.the_oldest_house.soft_carpet': 'Fitted Carpet',
         'block.the_oldest_house.lath_ceiling': 'Lath and Plaster', 'block.the_oldest_house.fire_door': 'Fire Door',
         'block.the_oldest_house.wedge_store': 'Door Bay', 'item.the_oldest_house.fire_extinguisher': 'Fire Extinguisher',
         'item.the_oldest_house.stacking_chair': 'Stacking Chair'}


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

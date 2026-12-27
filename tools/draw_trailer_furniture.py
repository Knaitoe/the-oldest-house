"""Draw the trailer's dinette chairs and bunk frames: the chair from two pixel materials, and the bunk from a picture of its own.

0.4.843: the bunk frame was one board picture of 32 pixels laid over every post and rail, so that a plank's seam and its nails turned up in the middle of a
post. It is drawn box by box now, a pixel of the picture to a pixel of the model: posts with their end grain, rails let into them with a bolt at each joint,
slats across to bear the mattress, a ladder at the foot and two boards at the head.
"""
from pathlib import Path
import argparse
import json
import flicker
import math
import random
from PIL import Image, ImageDraw
from boxwork import Boxwork, put
from redrawn import flat, tone

ROOT = Path(__file__).resolve().parents[1]
A = ROOT / 'src/main/resources/assets/the_oldest_house'
PREFIX = 'the_oldest_house:block/trailer/'

def shade(c, k):
    c = c.lstrip('#'); r, g, b = (int(c[i:i + 2], 16) for i in (0, 2, 4))
    return (max(0, min(255, r + k)), max(0, min(255, g + k)), max(0, min(255, b + k)), 255)

def grain(im, base, seed, streaks=7, knots=1, seams=()):
    """Plank grain like the native planks: tone noise, long wavy streaks, oval knots and optional plank seams."""
    rnd = random.Random(seed); px = im.load()
    for y in range(32):
        row = rnd.randint(-6, 6)
        for x in range(32):
            px[x, y] = shade(base, row + rnd.randint(-4, 4))
    for _ in range(streaks):
        y0, amp, period, phase, k = rnd.randint(0, 31), rnd.choice((0, 1, 1, 2)), rnd.uniform(6, 14), rnd.uniform(0, 6), rnd.choice((-18, -13, -9, 9))
        x0 = rnd.randint(0, 31)
        for i in range(rnd.randint(10, 32)):
            x = (x0 + i) % 32; y = (y0 + round(math.sin((x + phase) / period * math.pi) * amp)) % 32
            px[x, y] = shade(base, k + rnd.randint(-2, 2))
    for _ in range(knots):
        kx, ky = rnd.randint(4, 27), rnd.randint(4, 27)
        for dx in range(-2, 3):
            for dy in range(-1, 2):
                if abs(dx) + abs(dy) <= 2:
                    px[kx + dx, ky + dy] = shade(base, -30 if dy == 0 and abs(dx) <= 1 else -14)
    for y in seams:
        for x in range(32):
            px[x, y] = shade(base, -34); px[x, (y + 1) % 32] = shade(base, 10)

def paintings():
    out = {}
    # Warm knotty pine for the chairs.
    im = Image.new('RGBA', (32, 32)); grain(im, '#b9824c', 31, knots=2); out['chair_wood'] = im
    # A worn tartan cushion: rust ground, brown bands, a thin mustard and cream overcheck, two tufting buttons.
    im = Image.new('RGBA', (32, 32), '#9a3f2b'); out['chair_cushion'] = im; d = ImageDraw.Draw(im); rnd = random.Random(32); px = im.load()
    for n in range(0, 32, 10):
        d.rectangle((n, 0, n + 3, 31), fill='#7a3022'); d.rectangle((0, n, 31, n + 3), fill='#7a3022')
        d.rectangle((n, n, n + 3, n + 3), fill='#5e2419')
    for n in range(6, 32, 10):
        d.line((n, 0, n, 31), fill='#a8843e'); d.line((0, n + 2, 31, n + 2), fill='#b49a74')
    for y in range(32):
        for x in range(32):
            r, g, b, a = px[x, y]; k = rnd.randint(-6, 6); px[x, y] = (max(0, min(255, r + k)), max(0, min(255, g + k)), max(0, min(255, b + k)), a)
    for x, y in ((9, 9), (23, 23)):
        d.ellipse((x - 1, y - 1, x + 1, y + 1), fill='#4e1d14'); d.point((x, y - 1), fill='#b8664e')
    return out

# ------------------------------------------------------------------------------------------------ the bunk frame
WOOD, SLAT, BOLT = '#74492b', '#8c6540', '#b0aba1'

def timber(seed, base=WOOD, joint='', bolts=()):
    """Stained wood, its grain along the longer side: light along one edge, dark along the other, a few short streaks. `joint` names the ends let into a post
    ('a' the upper or the left one, 'z' the other), `bolts` the pixels where the head of a bolt sits."""
    def paint(w, h):
        rnd = random.Random(f'{seed} {w} {h}'); im = flat(w, h, base, f'{seed} {w} {h}', 1); long, wide, upright = max(w, h), min(w, h), h > w
        for v in range(wide):
            edge = 0 if wide == 1 else 12 if v == 0 else -14 if v == wide - 1 else 0; shades = [edge] * long; u = rnd.randint(1, 4)
            while u < long - 2:
                run = rnd.randint(2, 4); shades[u:u + run] = [edge - 9] * len(shades[u:u + run]); u += run + rnd.randint(3, 6)
            if 'a' in joint:
                shades[0] = -36
            if 'z' in joint:
                shades[-1] = -36
            for u, k in enumerate(shades):
                put(im, *((v, u) if upright else (u, v)), tone(base, k))
        for x, y in bolts:
            put(im, x, y, BOLT)
        return im
    return paint

def sawn(w, h):
    """The end of a post."""
    im = flat(w, h, tone(WOOD, 34), 'sawn', 1); put(im, w - 1, h - 1, tone(WOOD, 14))
    return im

def bunk():
    """Two halves, the foot to the west and the head to the east. The rails go on from one to the other, so they have a joint at their post alone."""
    B = Boxwork('block/trailer/bunk_wood'); b = B.box; light, dark = timber('top', tone(WOOD, 14)), timber('under', tone(WOOD, -18))

    def post(x, z, outer, bolts):
        """`outer` are its two outer faces; there the bolts go through."""
        sides = {f: timber(f'post {x} {z} {f}', bolts=[(0, y) for y in bolts[f]] if f in outer else ()) for f in ('north', 'south', 'east', 'west')}
        return b(x, 0, z, x + 2, 16, z + 2, up=sawn, down=sawn, **sides)

    def rail(x, z, north, south):
        return b(x, 13, z, x + 14, 16, z + 1, up=light, down=dark, east=None, west=None, north=timber(f'rail {x} {z} n', joint=north), south=timber(f'rail {x} {z} s', joint=south))

    def across(x, y, high, kind, base=WOOD):
        """A board or a rung from post to post."""
        side = timber(f'{kind} {y}', base, 'az')
        return b(x + .5, y, 2, x + 1.5, y + high, 14, side, north=None, south=None, up=timber('top', tone(base, 14)), down=timber('under', tone(base, -18)))

    def slats(*places):
        return [b(x, 14, 1, x + 2, 15, 15, timber('slat side', SLAT), north=None, south=None, up=timber(f'slat {x}', tone(SLAT, 8)), down=timber(f'slat under {x}', tone(SLAT, -10))) for x in places]
    B.piece('models/block/trailer_bunk_foot.json', [
        post(0, 0, ('north', 'west'), {'north': (1,), 'west': (1,)}), post(0, 14, ('south', 'west'), {'south': (1,), 'west': (1,)}),
        rail(2, 0, 'z', 'a'), rail(2, 15, 'z', 'a'), across(0, 13, 3, 'end')] + [across(0, y, 1, 'rung', SLAT) for y in (2, 6, 10)] + slats(4, 9, 14))
    B.piece('models/block/trailer_bunk_head.json', [
        post(14, 0, ('north', 'east'), {'north': (1,), 'east': (1, 6, 11)}), post(14, 14, ('south', 'east'), {'south': (1,), 'east': (1, 6, 11)}),
        rail(0, 0, 'a', 'z'), rail(0, 15, 'a', 'z'), across(14, 13, 3, 'end'), across(14, 8, 3, 'board'), across(14, 3, 3, 'board')] + slats(3, 8))
    return B

# ------------------------------------------------------------------------------------------------ the chair
def box(lo, hi, texture, skip=()):
    faces = {f: {'texture': '#' + texture} for f in ('north', 'south', 'east', 'west', 'up', 'down') if f not in skip}
    return {'from': lo, 'to': hi, 'faces': faces}

def models():
    def model(elements, materials):
        return {'ambientocclusion': True, 'textures': {**{m: PREFIX + m for m in materials}, 'particle': PREFIX + materials[0]}, 'elements': elements}
    result = {}
    # The chair's back is on the east side, as a stair's raised step is in the native east-facing model.
    chair = [box([x, 0, z], [x + 1.5, 6, z + 1.5], 'wood', ('up',)) for x in (2, 12.5) for z in (2, 12.5)]
    chair += [box([1.5, 6, 1.5], [14.5, 7, 14.5], 'wood'), box([2, 7, 2], [13, 8, 14], 'cushion', ('down',)),
              box([13, 7, 2], [14.5, 19, 3.5], 'wood'), box([13, 7, 12.5], [14.5, 19, 14], 'wood'),
              box([13.2, 11, 3.5], [14.2, 18, 12.5], 'cushion'), box([13, 18, 2], [14.5, 19.5, 14], 'wood')]
    result['models/block/trailer_chair.json'] = model(chair, ['wood', 'cushion'])
    for m in result.values():
        m['textures'] = {k: (PREFIX + 'chair_' + k if k != 'particle' else v) for k, v in m['textures'].items()}
        m['textures']['particle'] = m['textures']['wood']
    result.update(bunk().models())
    variants = {f'facing={facing}': ({'model': 'the_oldest_house:block/trailer_chair', 'y': y} if y else {'model': 'the_oldest_house:block/trailer_chair'})
                for facing, y in (('east', 0), ('south', 90), ('west', 180), ('north', 270))}
    result['blockstates/trailer_chair.json'] = {'variants': variants}
    result['blockstates/trailer_bunk_frame.json'] = {'variants': {'part=foot': {'model': 'the_oldest_house:block/trailer_bunk_foot'},
                                                                  'part=head': {'model': 'the_oldest_house:block/trailer_bunk_head'}}}
    return result

def main():
    p = argparse.ArgumentParser(); p.add_argument('--check', action='store_true'); check = p.parse_args().check; frame = bunk(); frame.models()
    for name, im in {**paintings(), 'bunk_wood': frame.sheet.image()}.items():
        path = A / f'textures/block/trailer/{name}.png'
        if check:
            with Image.open(path) as actual:
                assert actual.convert('RGBA').tobytes() == im.tobytes(), name
        else:
            path.parent.mkdir(parents=True, exist_ok=True); im.save(path, optimize=True)
    for name, obj in models().items():
        path = A / name
        if check:
            assert json.loads(path.read_text()) == flicker.settled(obj), name
        else:
            path.write_text(flicker.dumps(obj, indent=2) + '\n')
    print(('Verified' if check else 'Painted') + ' the trailer chairs and bunk frames.')

if __name__ == '__main__':
    main()

"""Draw the trailer's dinette chairs and bunk frames, each from pictures of its own.

0.4.843: the bunk frame was one board picture of 32 pixels laid over every post and rail, so that a plank's seam and its nails turned up in the middle of a
post. It is drawn box by box now, a pixel of the picture to a pixel of the model: posts with their end grain, rails let into them with a bolt at each joint,
slats across to bear the mattress, a ladder at the foot and two boards at the head.

0.4.846: the chair is drawn the same way. Its pine and its tartan had been painted at 32 pixels to a block with a hundred browns and reds in them, twice as fine
as the trailer's walls; the cushions are cut to their size now, a check of five pixels with a piping around it.
"""
from pathlib import Path
import argparse
import json
import flicker
import random
from PIL import Image
from boxwork import Boxwork, put
from redrawn import Sheet, flat, part, tone

ROOT = Path(__file__).resolve().parents[1]
A = ROOT / 'src/main/resources/assets/the_oldest_house'
PREFIX = 'the_oldest_house:block/trailer/'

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
PINE = '#b9824c'
RUST, BAND, CROSSED, THREAD, PIPING = '#a04530', '#7c3223', '#5c2419', '#a8763c', '#6a2a1d'

def tartan(w, h, x0=0, y0=0):
    """A worn cushion: brown bands two pixels wide across a rust ground, darker where they cross, a mustard thread down between them, duller where it runs
    under a band (a thread both ways made plus signs of the crossings); its piping, lit above and at the left. `x0`, `y0` say where in the check the cloth
    was cut."""
    im = Image.new('RGBA', (w, h))
    for y in range(h):
        for x in range(w):
            across, down = (x + x0) % 5, (y + y0) % 4
            put(im, x, y, (THREAD if down > 1 else tone(THREAD, -26)) if across == 3 else (RUST, BAND, CROSSED)[(across < 2) + (down < 2)])
            if x in (0, w - 1) or y in (0, h - 1):
                put(im, x, y, tone(PIPING, 26) if (y == 0 or x == 0) and x < w - 1 and y < h - 1 else PIPING)
    return im

def chair():
    """Its back is on the east side, as a stair's raised step is in the native east-facing model."""
    B, soft = Boxwork('block/trailer/chair_wood'), Sheet('block/trailer/chair_cushion', 32); b = B.box
    post, top, under = timber('chair', PINE), timber('chair top', tone(PINE, 12)), timber('chair under', tone(PINE, -26)); end = lambda w, h: flat(w, h, tone(PINE, 26), 'chair end', 1)
    B.piece('models/block/trailer_chair.json', [b(x, 0, z, x + 1.5, 6, z + 1.5, post, up=None, down=end) for x in (2, 12.5) for z in (2, 12.5)] + [
        b(1.5, 6, 1.5, 14.5, 7, 14.5, timber('chair seat', PINE), up=top, down=under), b(13, 7, 2, 14.5, 19, 3.5, post, up=end, down=None), b(13, 7, 12.5, 14.5, 19, 14, post, up=end, down=None),
        b(13, 18, 2, 14.5, 19.5, 14, timber('chair rail', PINE), up=top, down=under)])
    soft.put('seat', tartan(11, 12, 4, 3)); soft.put('back', tartan(9, 7, 1, 1)); soft.put('edge', flat(12, 1, PIPING, 'edge', 1)); soft.put('side', flat(1, 7, PIPING, 'side', 1))
    cushions = [part(soft, (2, 7, 2), (13, 8, 14), 'edge', up='seat', down=None), part(soft, (13.2, 11, 3.5), (14.2, 18, 12.5), 'side', west='back', east='back', up=None, down=None)]
    # The narrow upper and lower sides of the back's cushion lie the other way than its ends: they take the piping's long strip, turned.
    for e, sides in ((cushions[1], ('up', 'down')),):
        for f in sides:
            x, y = soft.lay()['edge']; e['faces'][f] = {'uv': [x / 2, y / 2, (x + 9) / 2, (y + 1) / 2], 'rotation': 90, 'texture': '#s'}
    m = B.models()['models/block/trailer_chair.json']
    for e in cushions:
        for f in e['faces'].values():
            f['texture'] = '#cushion'
    m['elements'] += cushions; m['textures']['cushion'] = PREFIX + 'chair_cushion'
    return m, {'chair_wood': B.sheet.image(), 'chair_cushion': soft.image()}

def models():
    result = {'models/block/trailer_chair.json': chair()[0]}
    result.update(bunk().models())
    variants = {f'facing={facing}': ({'model': 'the_oldest_house:block/trailer_chair', 'y': y} if y else {'model': 'the_oldest_house:block/trailer_chair'})
                for facing, y in (('east', 0), ('south', 90), ('west', 180), ('north', 270))}
    result['blockstates/trailer_chair.json'] = {'variants': variants}
    result['blockstates/trailer_bunk_frame.json'] = {'variants': {'part=foot': {'model': 'the_oldest_house:block/trailer_bunk_foot'},
                                                                  'part=head': {'model': 'the_oldest_house:block/trailer_bunk_head'}}}
    return result

def main():
    p = argparse.ArgumentParser(); p.add_argument('--check', action='store_true'); check = p.parse_args().check; frame = bunk(); frame.models()
    for name, im in {**chair()[1], 'bunk_wood': frame.sheet.image()}.items():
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

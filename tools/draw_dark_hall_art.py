"""The dark halls (0.4.208): the house the book describes, smooth ash-grey, without fixtures.

Draws, in native Minecraft pixels from fixed seeds, three materials: the ash wall (smooth, faintly mottled, a hairline seam now
and then), its floor (darker, scuffed) and its ceiling (darkest). --check verifies everything already written.

0.4.840: the seams are now and then. They were in the one picture each material had, so the same two dashes stood in every block and made an even grid of
all four walls as soon as anybody brought a light.
"""
from pathlib import Path
import argparse
import json
import random
from PIL import Image

import looks as further

ROOT = Path(__file__).resolve().parents[1]
A = ROOT / 'src/main/resources/assets/the_oldest_house'
NS = 'the_oldest_house:'
P = NS + 'block/dark_hall/'


def rgb(c):
    c = c.lstrip('#')
    return tuple(int(c[i:i + 2], 16) for i in (0, 2, 4))


def shade(c, k, a=255):
    r, g, b = rgb(c) if isinstance(c, str) else c[:3]
    return (max(0, min(255, r + k)), max(0, min(255, g + k)), max(0, min(255, b + k)), a)


def mottled(base, seed, spread):
    im = Image.new('RGBA', (16, 16)); px = im.load(); rnd = random.Random(seed)
    for y in range(16):
        for x in range(16):
            px[x, y] = shade(base, rnd.randint(-spread, spread))
    return im


def seamed(im, *seams):
    """Hairline seams, each from a spot so many pixels across or down, inside the block at both ends and fainter there."""
    im = im.copy(); px = im.load()
    for x0, y0, across, down in seams:
        n = max(across, down)
        for i in range(n):
            x, y = (x0 + i, y0) if across else (x0, y0 + i)
            px[x, y] = shade(px[x, y], -5 if i in (0, n - 1) else -9)
    return im


def materials():
    return {'ash': mottled('#6e6c68', 811, 3), 'floor': mottled('#4c4a47', 812, 5), 'ceiling': mottled('#3a3937', 813, 2)}


# The further pictures of each: a seam or two, and how often each turns up beside the plain one's twenty-four.
SEAMS = {'ash': (((3, 5, 0, 7),), ((6, 10, 8, 0), (13, 3, 0, 4)), ((10, 2, 0, 9),)), 'floor': (((2, 4, 9, 0),), ((5, 12, 7, 0), (4, 3, 0, 6))),
         'ceiling': (((3, 9, 10, 0),),)}


def looks(images, data):
    for name, seams in SEAMS.items():
        picture = f'block/dark_hall/{name}'
        further.looks(images, data, f'dark_hall_{name}', picture, 24, [(seamed(images[picture + '.png'], *s), 1) for s in seams],
                      (0,) if name == 'ash' else further.EVERY_WAY)


def files():
    out = {}
    for name in materials():
        out[f'models/block/dark_hall_{name}.json'] = {'parent': 'minecraft:block/cube_all', 'textures': {'all': P + name}}
        out[f'blockstates/dark_hall_{name}.json'] = {'variants': {'': {'model': NS + f'block/dark_hall_{name}'}}}
    return out


def main():
    check = argparse.ArgumentParser()
    check.add_argument('--check', action='store_true')
    check = check.parse_args().check
    images = {f'block/dark_hall/{k}.png': v for k, v in materials().items()}
    data = files(); looks(images, data)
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
            assert json.loads(path.read_text()) == obj, rel
        else:
            path.parent.mkdir(parents=True, exist_ok=True); path.write_text(json.dumps(obj, indent=2) + '\n')
    print(('Verified' if check else 'Drew') + f' the dark halls: {len(images)} textures, {len(data)} models and states.')


if __name__ == '__main__':
    main()

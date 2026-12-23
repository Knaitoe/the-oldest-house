"""The moon over the outdoor stories (0.4.827, docs/SKY_0_4_827.md).

Until now it was a plain square of one color. This one is a small full moon of eight pixels by eight with its corners off and seas of its
own, in the middle of a picture of 32 by 32, with a faint ring of light round it that thins out with distance. It is added to the sky
behind it (client/SkyDome), so black is nothing at all. --check verifies the picture; --sheet PATH draws it large.
"""
from pathlib import Path
import argparse
import math

from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / 'src/main/resources/assets/the_oldest_house/textures/environment/house_moon.png'

INK = {'a': (214, 219, 226), 'b': (190, 197, 207), 'c': (152, 160, 174), 'd': (120, 129, 146)}
MOON = ['.aabaab.',
        'aaccaabb',
        'acdcbaab',
        'accbaacb',
        'babaacdc',
        'aaabaccc',
        'baccbbbd',
        '.bbcbbd.']


def moon():
    im = Image.new('RGBA', (32, 32), (0, 0, 0, 255)); px = im.load()
    for y in range(32):
        for x in range(32):
            # The ring of light, in whole steps, from the moon's edge to where it is gone.
            far = math.hypot(x - 15.5, y - 15.5) - 4
            k = max(0.0, 1 - max(0.0, far) / 9.5) ** 2
            px[x, y] = (round(20 * k), round(24 * k), round(32 * k), 255)
    for y, row in enumerate(MOON):
        for x, ink in enumerate(row):
            if ink != '.':
                px[12 + x, 12 + y] = (*INK[ink], 255)
    return im


def main():
    p = argparse.ArgumentParser(); p.add_argument('--check', action='store_true'); p.add_argument('--sheet'); a = p.parse_args()
    im = moon()
    if a.sheet:
        im.resize((512, 512), Image.NEAREST).save(a.sheet); return
    if a.check:
        assert OUT.exists(), f'{OUT.name} is missing'
        assert Image.open(OUT).convert('RGBA').tobytes() == im.tobytes(), f'{OUT.name} is not what tools/draw_sky_art.py draws'
        print('Verified the moon over the outdoor stories.'); return
    OUT.parent.mkdir(parents=True, exist_ok=True); im.save(OUT, optimize=True); print('Drew the moon over the outdoor stories.')


if __name__ == '__main__':
    main()

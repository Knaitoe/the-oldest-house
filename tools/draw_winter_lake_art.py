"""Winter Lake (0.4.104): the frozen lake's own blocks and her ribbon, drawn in code.

Black ice you can see down through, ice the wind has drifted over with snow, the two stages of a crack she knocks into
it from beneath, the cattails frozen round the hole that never froze, the boys' heap of snowballs, and the blue hair
ribbon Hank has carried since the shallows. The drawing helpers are Movie Night's.

0.4.840 (docs/TILES_0_4_840.md): every square of the black ice had a pale rim and the same five bubbles, so the lake was a grid from shore to shore. The
ice is one sheet now, and what froze into it lies in one square here and there.
0.4.843: the heap of snowballs had been seven cubes with a whole picture of snow squeezed onto every side. Each ball is round now, as far as four pixels go,
and drawn a pixel to a pixel.

Usage: python3 tools/draw_winter_lake_art.py [--check]
"""
import argparse
import json
import flicker

import numpy as np
from PIL import Image

from boxwork import Boxwork, art
from draw_movie_night_art import ASSETS, canvas, rect, px, ellipse, line, noise

T = 'the_oldest_house:block/'
KINDS = ('black_ice', 'snow_ice', 'cracked', 'split', 'cattails', 'snowballs')


# What is laid more often stands first: the plain one, then each further look.
ICE, SNOW = (13, 2, 2, 1), (8, 1, 1)
SEAM = (44, 62, 84, 184)


def black_ice(seed, look=0):
    """Deep, nearly black water seen through clear ice, as clear at its edges as in its middle: the lake is one sheet. In further looks a crack that has
    healed, a shorter one, air that rose and was caught."""
    ice = canvas(16, 16, (14, 24, 38, 178))
    rng = np.random.default_rng(seed)
    for x, y in rng.integers(0, 16, (26, 2)):                                 # the water under it, never quite one tone
        px(ice, x, y, (17, 28, 44, 178))
    noise(ice, .05, seed)
    if look == 1:
        for x, y in ((2, 4), (3, 4), (4, 5), (5, 5), (6, 5), (7, 6), (8, 7), (9, 7), (10, 7), (11, 8), (12, 9), (13, 9), (8, 6), (9, 5)):
            px(ice, x, y, SEAM if 3 < x < 12 else (30, 44, 62, 180))
    elif look == 2:
        for x, y in ((9, 10), (10, 10), (11, 11), (12, 11), (8, 9), (7, 9)):
            px(ice, x, y, SEAM if 8 < x < 12 else (30, 44, 62, 180))
    elif look == 3:
        for x, y, c in ((6, 9, (150, 172, 194, 205)), (7, 9, (176, 196, 214, 210)), (7, 8, (112, 134, 158, 196)), (9, 7, (128, 150, 172, 198)), (5, 11, (92, 112, 134, 190)), (9, 10, (74, 94, 116, 186))):
            px(ice, x, y, c)
    return ice


def drifted(look=0):
    """Snow the wind has packed onto the ice: opaque and quiet underfoot. In further looks a low ridge of it, lit along the top."""
    snow = canvas(16, 16, (232, 238, 246))
    for x0, x1, y in {1: ((3, 11, 5), (5, 13, 6)), 2: ((6, 12, 10), (2, 6, 9))}.get(look, ()):
        rect(snow, x0, y, x1, y + 1, (247, 250, 255))
        rect(snow, x0 + 1, y + 1, x1 + 1, y + 2, (217, 226, 238))
    noise(snow, .012, 1044 + look)
    return snow


def beneath(look=0):
    """The same ice from the water: dark, with air caught under it in further looks."""
    under = canvas(16, 16, (30, 44, 62))
    for x, y, c in {1: ((5, 6, (104, 130, 156)), (6, 6, (120, 148, 174)), (6, 7, (84, 106, 130)), (9, 8, (70, 90, 112))), 2: ((10, 10, (104, 130, 156)), (11, 11, (74, 94, 118)), (4, 4, (62, 80, 102)))}.get(look, ()):
        px(under, x, y, c)
    noise(under, .05, 1046 + look)
    return under


def crack(ice, lines, color=(226, 236, 246, 236)):
    for points in lines:
        line(ice, points, color)
    return ice


def textures():
    out = {'winter_black_ice' + (f'_{k}' if k else ''): black_ice(1041, k) for k in range(len(ICE))}
    out['winter_cracked'] = crack(black_ice(1042), [[(8, 8), (2, 3)], [(8, 8), (15, 6)], [(8, 8), (6, 15)], [(8, 8), (12, 13)], [(2, 3), (0, 5)], [(15, 6), (15, 1)]])
    split = crack(black_ice(1043), [[(8, 8), (0, 2)], [(8, 8), (15, 5)], [(8, 8), (5, 15)], [(8, 8), (13, 15)], [(8, 8), (9, 0)],
                                    [(4, 5), (1, 9)], [(12, 6), (14, 10)], [(6, 12), (2, 13)], [(11, 12), (15, 12)]])
    # The middle has given: a ragged dark gap where the water shows through.
    for x, y in ((7, 7), (8, 7), (7, 8), (8, 8), (9, 8), (8, 9), (6, 8)):
        px(split, x, y, (4, 8, 14, 230))
    out['winter_split'] = split
    out.update({'winter_snow_ice' + (f'_{k}' if k else ''): drifted(k) for k in range(len(SNOW))})
    side = canvas(16, 16, (36, 54, 76))
    rect(side, 0, 0, 16, 4, (232, 238, 246))
    rect(side, 0, 4, 16, 5, (196, 208, 224))
    for x, y in ((3, 9), (11, 12), (7, 14)):
        px(side, x, y, (150, 176, 200))
    noise(side, .04, 1045)
    out['winter_snow_ice_side'] = side
    out.update({'winter_snow_ice_bottom' + (f'_{k}' if k else ''): beneath(k) for k in range(len(SNOW))})
    # Cattails frozen where they stood: brown heads, pale stalks, frost on their tips.
    tails = canvas(16, 16)
    for x, top, lean in ((3, 3, 1), (7, 1, 0), (10, 4, -1), (13, 6, 0)):
        line(tails, [(x, 15), (x + lean, top + 5)], (150, 140, 104))
        rect(tails, x + lean, top + 1, x + lean + 1, top + 5, (86, 54, 34))
        px(tails, x + lean, top, (230, 236, 244))
        px(tails, x + lean, top + 1, (214, 222, 232))
    line(tails, [(5, 15), (2, 9)], (128, 120, 88))
    line(tails, [(11, 15), (14, 10)], (128, 120, 88))
    out['winter_cattails'] = tails
    return {k: Image.fromarray(np.clip(v, 0, 255).astype(np.uint8), 'RGBA') for k, v in out.items()}


def ribbon():
    """Her hair ribbon: a blue satin bow, the knot darker, the two tails cut on the slant."""
    r = canvas(16, 16)
    blue, deep, shine = (58, 104, 188), (34, 64, 132), (132, 172, 232)
    ellipse(r, (1, 3, 7, 9), blue)
    ellipse(r, (9, 3, 15, 9), blue)
    rect(r, 7, 4, 9, 8, deep)
    line(r, [(7, 8), (4, 14)], blue, 2)
    line(r, [(9, 8), (12, 14)], blue, 2)
    px(r, 3, 14, deep)
    px(r, 13, 14, deep)
    for x, y in ((3, 5), (11, 5), (4, 4), (12, 4)):
        px(r, x, y, shine)
    px(r, 2, 6, deep)
    px(r, 14, 6, deep)
    return Image.fromarray(np.clip(r, 0, 255).astype(np.uint8), 'RGBA')


# Where the balls of the heap lie: five on the ice, and two on top of them.
HEAP = ((2, 0, 3), (7, 0, 2), (11, 0, 5), (3, 0, 8), (7, 0, 8), (4, 3, 2), (8, 3, 5))


def snowballs():
    """The boys' heap. A ball is four pixels through: a flat box for its middle and a narrow one through it for its top and its foot."""
    B = Boxwork('block/winter_snowballs'); b = B.box; e = []; ink = {'w': '#fcfdff', 'l': '#f0f4fb', 'm': '#dde5f1', 'd': '#bccade', 'k': '#98abc8'}
    side, top, under = art(['lmmd', 'ddkk'], ink), art(['mllm', 'lwwd', 'lwwd', 'mddk'], ink), art(['kkkk'] * 4, ink)
    crown, core = art(['wl', 'lm'], ink), art(['lm', 'mm', 'mm', 'kk'], ink)
    for x, y, z in HEAP:
        e += [b(x, y + 1, z, x + 4, y + 3, z + 4, side, up=top, down=under), b(x + 1, y, z + 1, x + 3, y + 4, z + 3, core, up=crown, down=None)]
    B.piece('winter_snowballs', e)
    return B


def models():
    def cube(tex, render='minecraft:translucent'):
        return {'parent': 'minecraft:block/cube_all', 'render_type': render, 'textures': {'all': T + tex}}
    out = {name: cube(name) for name in ('winter_black_ice', *(f'winter_black_ice_{k}' for k in range(1, len(ICE))), 'winter_cracked', 'winter_split')}
    for k in ('', *(f'_{k}' for k in range(1, len(SNOW)))):
        out['winter_snow_ice' + k] = {'parent': 'minecraft:block/cube_bottom_top',
                                      'textures': {'top': T + 'winter_snow_ice' + k, 'side': T + 'winter_snow_ice_side', 'bottom': T + 'winter_snow_ice_bottom' + k}}
    out['winter_cattails'] = {'parent': 'minecraft:block/cross', 'render_type': 'minecraft:cutout', 'textures': {'cross': T + 'winter_cattails'}}
    return out


def laid(name, often, turns):
    return [{'model': T + name + (f'_{look}' if look else ''), **({'y': y} if y else {}), **({'weight': w} if w > 1 else {})} for look, w in enumerate(often) for y in turns]


def files():
    """Every file this tool owns: {path below the assets: picture or what the json says}."""
    out = {f'textures/block/{name}.png': img for name, img in textures().items()}
    out['textures/item/winter_ribbon.png'] = ribbon()
    out.update({f'models/block/{name}.json': model for name, model in models().items()})
    heap = snowballs()
    out['models/block/winter_snowballs.json'] = heap.models()['winter_snowballs']
    out['textures/block/winter_snowballs.png'] = heap.sheet.image()
    out['models/item/winter_ribbon.json'] = {'parent': 'minecraft:item/generated', 'textures': {'layer0': 'the_oldest_house:item/winter_ribbon'}}
    variants = {f'kind={kind}': {'model': T + 'winter_' + kind} for kind in KINDS}
    variants['kind=black_ice'] = laid('winter_black_ice', ICE, (0, 90, 180, 270))
    variants['kind=snow_ice'] = laid('winter_snow_ice', SNOW, (0, 180))           # the wind comes down the lake: its ridges lie across it, never along
    out['blockstates/winter_prop.json'] = {'variants': variants}
    return out


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--check', action='store_true')
    check = ap.parse_args().check
    made = files()
    for rel, what in made.items():
        path = ASSETS / rel
        if check and isinstance(what, Image.Image):
            with Image.open(path) as there:
                assert there.convert('RGBA').tobytes() == what.tobytes(), rel
        elif check:
            assert json.loads(path.read_text()) == flicker.settled(what), rel
        elif isinstance(what, Image.Image):
            what.save(path)
        else:
            path.write_text(flicker.dumps(what, indent=2) + '\n')
    print(('Verified' if check else 'Drew') + f' the frozen lake: {len(made)} files.')


if __name__ == '__main__':
    main()

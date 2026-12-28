"""Costume Night (0.4.103): the party's props, drawn in code.

The contest board in two halves: the title band, a crawling witch, the twelve numbers and a ribbon. Each model faces
north; the blockstate turns it and swaps the lit and dark bulbs and radio. The drawing helpers are Movie Night's. The
bulbs, the radio and the pail of candy are drawn by tools/draw_party_props.py since 0.4.850, and the tub for bobbing
apples by tools/draw_first_materials.py since 0.4.846; only their states are told here.

Usage: python3 tools/draw_costume_night_art.py
"""
import json
import flicker

import numpy as np
from PIL import Image

from draw_movie_night_art import ASSETS, canvas, rect, px, ellipse, element, vgrad

T = 'the_oldest_house:block/'
DIGITS = {'0': ['111', '101', '101', '101', '111'], '1': ['010', '110', '010', '010', '111'], '2': ['111', '001', '111', '100', '111'],
          '3': ['111', '001', '011', '001', '111'], '4': ['101', '101', '111', '001', '001'], '5': ['111', '100', '111', '001', '111'],
          '6': ['111', '100', '111', '101', '111'], '7': ['111', '001', '010', '010', '010'], '8': ['111', '101', '111', '101', '111'],
          '9': ['111', '101', '111', '001', '111']}


def digit(img, ch, x, y, color):
    for row, bits in enumerate(DIGITS[ch]):
        for col, bit in enumerate(bits):
            if bit == '1':
                px(img, x + col, y + row, color)


def textures():
    out = {}
    # The contest board, sixteen by thirty-two: the title band, a crawling witch, the twelve numbers and the blue ribbon.
    board = canvas(16, 32, (232, 140, 40))
    vgrad(board, 0, 32, (240, 156, 52), (200, 110, 30))
    rect(board, 0, 1, 16, 7, (24, 20, 22))
    for x0, w in ((2, 2), (5, 3), (9, 2), (12, 2)):
        rect(board, x0, 2, x0 + w, 3, (240, 156, 52))
    for x0, w in ((3, 3), (7, 4), (12, 1)):
        rect(board, x0, 4, x0 + w, 5, (240, 156, 52))
    # The witch, on all fours, hair hanging.
    rect(board, 3, 10, 11, 12, (24, 20, 22))
    for x in (3, 4, 9, 10):
        rect(board, x, 12, x + 1, 15, (24, 20, 22))
    rect(board, 10, 8, 13, 11, (24, 20, 22))
    for x in (10, 12):
        rect(board, x, 11, x + 1, 14, (24, 20, 22))
    # The twelve entry cards pinned up in rows, each with its number in red, and the blue ribbon below.
    for i in range(12):
        col, row = i % 4, i // 4
        x, y = 1 + col * 4, 17 + row * 4
        rect(board, x, y, x + 3, y + 3, (240, 236, 222))
        px(board, x + 1, y + 1, (168, 50, 44))
        if i >= 9:
            px(board, x, y + 1, (168, 50, 44))
    ellipse(board, (10, 28, 14, 32), (50, 90, 200))
    px(board, 12, 30, (240, 220, 120))
    rect(board, 11, 31, 12, 32, (40, 70, 170))
    rect(board, 0, 0, 16, 1, (90, 60, 30))
    rect(board, 0, 31, 16, 32, (90, 60, 30))
    rect(board, 0, 0, 1, 32, (90, 60, 30))
    rect(board, 15, 0, 16, 32, (90, 60, 30))
    out['costume_board_top'] = board[:16].copy()
    out['costume_board_bottom'] = board[16:].copy()
    return {k: Image.fromarray(np.clip(v, 0, 255).astype(np.uint8), 'RGBA') for k, v in out.items()}


def models():
    spruce, log = 'minecraft:block/spruce_planks', 'minecraft:block/stripped_spruce_log'
    out = {}

    def board(half, top):
        h = 14 if top else 16
        face = element((1, 0, 7), (15, h, 9), {'north': '#art', 'south': '#wood', 'east': '#wood', 'west': '#wood', 'down': '#wood', 'up': '#wood'})
        face['faces']['north']['uv'] = [0, 16 - h, 16, 16]
        els = [face, element((2, 0, 9), (3, h, 10), {'all': '#post'}), element((13, 0, 9), (14, h, 10), {'all': '#post'})]
        if top:
            els.append(element((.5, 14, 6.5), (15.5, 15, 9.5), {'all': '#wood'}))
        return {'textures': {'art': T + 'costume_board_' + half, 'wood': spruce, 'post': log, 'particle': spruce}, 'elements': els}
    out['costume_board'] = board('bottom', False)
    out['costume_board_top'] = board('top', True)
    return out


KINDS = ('bulbs', 'radio', 'apple_tub', 'candy_bowl', 'board', 'board_top')


def write():
    folder = ASSETS / 'models/block'
    for name, img in textures().items():
        img.save(ASSETS / 'textures/block' / f'{name}.png')
    for name, model in models().items():
        (folder / f'{name}.json').write_text(flicker.dumps(model, indent=2) + '\n')
    variants = {}
    for kind in KINDS:
        for lit in ('true', 'false'):
            model = f'costume_{kind}' + ('_off' if lit == 'false' and kind in ('bulbs', 'radio') else '')
            for facing, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270)):
                v = {'model': T + model}
                if y:
                    v['y'] = y
                variants[f'facing={facing},kind={kind},lit={lit}'] = v
    (ASSETS / 'blockstates/costume_prop.json').write_text(flicker.dumps({'variants': variants}, indent=2) + '\n')


if __name__ == '__main__':
    write()

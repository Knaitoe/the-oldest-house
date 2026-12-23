#!/usr/bin/env python3
"""Camp Blood's cabin boards (0.4.828): the walls and the floors of the six cabins, block camp_decor, kinds wall and floor.

The boards of 0.4.83 were noise with the same nails, scratches and pale dashes stamped on every block. These are eight-pixel boards with
their grain along them, an end joint and its two nails here and there, and four pictures of each, the plain one laid most, so that no wall
or floor repeats itself block by block. tools/generate_playtest_0483_assets.py drew the rest of that block and leaves these to this tool. Run with --check to
confirm the committed files.
"""
import json
import random
from PIL import Image
from redrawn import A, NS, finish, tone
from draw_cold_room_art import rgb, shade

HOME = 'block/camp/'
FACING_Y = {'north': 0, 'east': 90, 'south': 180, 'west': 270}


def boards(base, seed, joints, knots, lit, foot):
    """Two boards to a block, grain along x: a lit upper edge, a dark lower one; `joints` are (board, x), `knots` (x, y)."""
    rnd = random.Random(seed); im = Image.new('RGBA', (16, 16))

    def put(x, y, c):
        if 0 <= x < 16 and 0 <= y < 16:
            im.putpixel((x, y), (*(rgb(c) if isinstance(c, str) else c)[:3], 255))
    for board in range(2):
        lift = rnd.choice((-5, -2, 0, 3))
        for v in range(8):
            y = board * 8 + v; row = rnd.choice((-3, -1, 0, 0, 2)); x = 0
            while x < 16:
                run = rnd.randint(4, 9); step = rnd.choice((-4, -2, 0, 0, 2, 3))
                for k in range(x, min(16, x + run)):
                    im.putpixel((k, y), shade(base, lift + row + step + (lit if v == 0 else foot if v == 7 else 0) + rnd.randint(-1, 1)))
                x += run
    for board, x in joints:
        for v in range(0, 7):
            put(x, board * 8 + v, tone(base, -26)); put(x + 1, board * 8 + v, tone(base, 6 if v else lit + 4))
        for dx in (-2, 3):
            for v in (2, 5):
                put(x + dx, board * 8 + v, tone(base, -34))
    for x, y in knots:
        put(x, y, tone(base, -30)); put(x + 1, y, tone(base, -22)); put(x, y + 1, tone(base, -14)); put(x - 1, y, tone(base, -10)); put(x + 2, y, tone(base, -8))
    return im


WALL, FLOOR = '#6d573c', '#7f6546'
PICTURES = {
    HOME + 'cedar': boards(WALL, 601, ((0, 5),), ((11, 11),), 7, -30),
    HOME + 'cedar_1': boards(WALL, 602, (), ((4, 3),), 7, -30),
    HOME + 'cedar_2': boards(WALL, 603, ((1, 11),), (), 7, -30),
    HOME + 'cedar_3': boards(WALL, 604, (), (), 7, -30),
    HOME + 'floor': boards(FLOOR, 611, ((1, 4),), ((11, 3),), 5, -34),
    HOME + 'floor_1': boards(FLOOR, 612, ((0, 12),), (), 5, -34),
    HOME + 'floor_2': boards(FLOOR, 613, (), ((5, 11),), 5, -34),
    HOME + 'floor_3': boards(FLOOR, 614, (), (), 5, -34),
}
# How often each of the four is laid.
WEIGHTS = (2, 2, 2, 5)


def main():
    data = {}; state = A / 'blockstates/camp_decor.json'; variants = json.loads(state.read_text())['variants']
    for kind, picture in (('wall', 'cedar'), ('floor', 'floor')):
        for n in range(len(WEIGHTS)):
            tex = NS + HOME + picture + (f'_{n}' if n else '')
            faces = {f: {'texture': '#main', 'uv': [0, 0, 16, 16], 'cullface': f} for f in ('north', 'south', 'east', 'west', 'up', 'down')}
            data[f'models/block/camp_{kind}_{n}.json'] = {'parent': 'minecraft:block/block', 'textures': {'main': tex, 'particle': tex}, 'elements': [{'from': [0, 0, 0], 'to': [16, 16, 16], 'faces': faces}]}
        for facing, y in FACING_Y.items():
            for stage in range(6):
                key = f'facing={facing},kind={kind},stage={stage}'; assert key in variants, key
                variants[key] = [{'model': f'{NS}block/camp_{kind}_{n}', 'weight': w, **({'y': y} if y else {})} for n, w in enumerate(WEIGHTS)]
    data['blockstates/camp_decor.json'] = {'variants': variants}
    finish(__doc__, 'camp_boards', PICTURES, data, "the cabins' boards")


if __name__ == '__main__':
    main()

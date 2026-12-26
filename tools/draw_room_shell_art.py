"""The child's room and the hotel's boiler room (0.4.380, docs/TEXTURE_PASS_ROOMS_0_4_380.md): the texture pass's fourth interior release.

Draws, in native Minecraft pixels from fixed seeds, what was still vanilla in two rooms built whole. The child's room: honey floorboards,
cream beadboard to the rail, the rail itself, a plaster ceiling (some of it with the pale stars a child sticks up there), the corner
posts, and the cellar's whitewashed brick and cracked floor. The boiler room: soot-dark brick, stained concrete, the underside of
the porch floor on its joists, and the service stair's worn stone. Writes the models and block states (the stair's in full) and the
blocks' names. --check verifies everything written.
"""
from pathlib import Path
import argparse
import json
import looks
import random
import tile_marks
from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
A = ROOT / 'src/main/resources/assets/the_oldest_house'
NS = 'the_oldest_house:'
P = NS + 'block/room_shell/'

HONEY = '#b88a58'
CREAM = '#e6dcc4'
WHITE = '#eee8d8'
PLASTER = '#ebe7dc'
STAR = '#e9ebb4'
OLD_BRICK = '#7c4c3c'
OLD_MORTAR = '#9b9384'
WASH = '#d8d4c6'
CELLAR = '#8b8880'
SOOT_BRICK = '#6a3c2e'
SOOT_MORTAR = '#56514a'
CONCRETE = '#807d75'
OIL = '#3d3a34'
JOIST = '#4e3a28'
BOARD = '#7a5c3e'
STEP = '#8e8d87'


def rgb(c):
    c = c.lstrip('#')
    return tuple(int(c[i:i + 2], 16) for i in (0, 2, 4))


def shade(c, k, a=255):
    r, g, b = rgb(c) if isinstance(c, str) else c[:3]
    return (max(0, min(255, r + k)), max(0, min(255, g + k)), max(0, min(255, b + k)), a)


def mix(a, b, t):
    a, b = (rgb(a) if isinstance(a, str) else a[:3]), (rgb(b) if isinstance(b, str) else b[:3])
    return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3)) + (255,)


BOARDS = (-2, -2, 2, -1)
# 0.4.840: where boards end, by look: which board, and how far down. Every board had ended once in every block, always at the same height, with its nail in
# the same place, and half the blocks were laid the other way round, so that their seams did not meet.
ENDS = ({}, {0: 4, 2: 12}, {1: 9}, {3: 2, 1: 14}, {2: 6, 0: 13})


def floorboards(seed, look=0):
    """Honey pine boards, four a block, the grain drawn along them in faint runs. A board is longer than a block: only in further looks does one end, with a
    nail by it. Seams and each board's tone are the same in every look, so that the boards run on from block to block."""
    rnd = random.Random(seed + 40 * look)
    im = Image.new('RGBA', (16, 16))
    for x in range(16):
        for y in range(16):
            im.putpixel((x, y), shade(HONEY, BOARDS[x // 4] + rnd.randint(-2, 2) + (-14 if x % 4 == 3 else 5 if x % 4 == 0 else 0)))
    tile_marks.grain(im, rnd, 14, [x for x in range(16) if x % 4 in (1, 2)], (-6, 4))
    for b, y in ENDS[look].items():
        tile_marks.end(im, (b * 4, b * 4 + 3), y, -18, -14)
    return im


def beadboard(seed):
    """Cream beadboard: narrow tongue-and-groove boards stood upright, a bead down each joint, lit on one side."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    for x in range(16):
        col = x % 4
        for y in range(16):
            k = rnd.randint(-2, 2) + (-16 if col == 0 else 7 if col == 1 else 0)
            im.putpixel((x, y), shade(CREAM, k))
    return im


def rail(seed):
    """The rail: a painted moulding along the top of the panelling, lit along its round and shadowed under its lip."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    profile = [6, 10, 12, 8, 0, -4, -2, 4, 2, 0, -6, -16, -10, -2, 0, 2]
    for y in range(16):
        for x in range(16):
            k = profile[y] + rnd.randint(-2, 2)
            im.putpixel((x, y), shade(WHITE, k) if y < 11 else shade(CREAM, k))
    return im


# 0.4.840: one set of four stars had hung over a quarter of the room, the same four every time. By look: where a star is stuck, and whether it is a big one.
STARS = ((), ((4, 5, 1), (11, 10, 0)), ((10, 3, 1), (5, 12, 1), (13, 9, 0)), ((7, 8, 1),), ((3, 11, 0), (12, 4, 0), (9, 12, 1)))


def ceiling(seed, look=0):
    """Plaster ceiling, soft and pale, the trowel's marks barely there. In further looks one to three of the pale stars a child sticks up."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    cloud = [[rnd.randint(-1, 1) for _ in range(4)] for _ in range(4)]
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), shade(PLASTER, cloud[y // 4][x // 4] + rnd.randint(-2, 1)))
    for x, y, big in STARS[look]:
        for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)) if big else ():
            im.putpixel((x + dx, y + dy), shade(STAR, -8))
        im.putpixel((x, y), shade(STAR, 6 if big else -2))
    return im


def post(seed):
    """The corner post: a square post painted cream, a bead run down each arris."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    for x in range(16):
        k0 = 10 if x in (1, 14) else -14 if x in (0, 15) else -6 if x in (2, 13) else 0
        for y in range(16):
            im.putpixel((x, y), shade(CREAM, k0 + rnd.randint(-2, 2) - 4))
    return im


# 0.4.840: the bricks the whitewash has come off, by look, and after them those it has worn thin on: which course, and which of its two. The first of an odd
# course runs on into the next block, which may have another look, and it had been red on this side of the edge and white on that: now it is the same in every
# look, thin in one course and white in the other. One look has a single bare brick and one has four, for the same number in each had spread them as evenly as
# a pattern; never two in one course, or they join up in rows.
FLAKED = (({(0, 1)}, {(1, 0), (2, 0), (3, 1)}), ({(0, 0), (1, 1), (2, 1), (3, 1)}, {(1, 0)}), ({(0, 1), (2, 1)}, {(0, 0), (1, 0)}),
          ({(0, 0), (1, 1), (2, 0)}, {(1, 0), (3, 1)}), ({(2, 0), (3, 1)}, {(0, 1), (1, 0)}))


def brick(seed, base, mortar, soot=False, wash=False, look=0):
    """Brick in stretcher bond, four courses a block. Soot: blackened by the boiler's smoke, some bricks more than others. Wash: whitewashed long ago, the wash
    still whole on most bricks and the joints, worn thin on some and flaked off others down to the red: which ones, is another matter in each look."""
    rnd = random.Random(seed + 40 * look)
    im = Image.new('RGBA', (16, 16))
    tones, sooted = {}, {}
    bare, thin = FLAKED[look] if wash else ((), ())
    for course in range(4):
        for which in range(2):
            on = course % 2 == 1 and which == 0
            tones[course, which] = 0 if on else rnd.randint(-8, 8)
            sooted[course, which] = .2 if on else rnd.uniform(.02, .42)
    for y in range(16):
        course = y // 4
        for x in range(16):
            key = (course, ((x + 4 * (course % 2)) // 8) % 2)
            joint = y % 4 == 3 or (x + 4 * (course % 2)) % 8 == 0
            c = shade(mortar, rnd.randint(-3, 3)) if joint else shade(base, tones[key] + rnd.randint(-2, 2) + (4 if y % 4 == 0 else 0))
            if soot:
                c = mix(c, '#1e1a17', .2 + (.2 if joint else sooted[key]) + rnd.random() * .06)
            if wash and (joint or key not in bare):
                c = mix(c, WASH, .5 + rnd.random() * .08 if key in thin and not joint else .75 + rnd.random() * .15)
            im.putpixel((x, y), c)
    return im


def cellar_brick(look=0):
    return brick(3806, OLD_BRICK, OLD_MORTAR, wash=True, look=look)


def boiler_brick(look=0):
    return brick(3808, SOOT_BRICK, SOOT_MORTAR, soot=True, look=look)


# - is faint, = is the crack itself. Drawn by hand, for of two that chance had drawn one ran straight from corner to corner like a scratch.
CELLAR_MARKS = (((3, 5), ('  --      ', '-=  ==    ', '      = --', '       =  ')), ((5, 3), ('-    ', '=    ', ' =   ', ' =   ', '  =  ', ' =   ', ' ==  ', '   - ')),
                ((4, 5), ('  ..    ', ' .....  ', '.......', ' ..  .. ', '      . ')))


def cellar_floor(seed, look=0):
    """The cellar floor: old poured concrete, dusty. In further looks a crack wanders in it, or the damp has come up."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), shade(CELLAR, rnd.randint(-4, 4)))
    return tile_marks.drawn(im, *CELLAR_MARKS[look - 1], {'-': -14, '=': -28, '.': -10}) if look else im


def boiler_floor(seed, look=0):
    """Concrete under the boiler: trowelled smooth once and worn. In further looks oil has soaked in, a crack wanders in it, or there is a drain with its grate."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), shade(CONCRETE, rnd.randint(-4, 4)))
    if look == 1:
        im = looks.spot(im, (7, 8), 4.6, seed + look, OIL, .5)
    if look == 2:
        im = tile_marks.drawn(im, (6, 4), ('  --   ', ' ===-  ', '-====  ', ' -==-  ', '       ', '     --', '     - '), {'-': -14, '=': -31})
    if look == 3:
        im = looks.crack(im, (4, 11), (1, -1), 9, seed + 5, -26)
    if look == 4:
        for y in range(5, 11):
            for x in range(5, 11):
                edge = x in (5, 10) or y in (5, 10)
                im.putpixel((x, y), shade('#4a4a46', 8 if edge else (-18 if (x + y) % 2 else -4)))
    return im


def joists(seed):
    """The underside of the porch floor: boards run one way, a dark joist across them every half block, lit along its foot."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            k = rnd.randint(-3, 3) + (-10 if x % 4 == 3 else 0)
            im.putpixel((x, y), shade(BOARD, k))
    for y0 in (2, 10):
        for x in range(16):
            for dy, k in ((0, -6), (1, 0), (2, 0), (3, 10)):
                im.putpixel((x, y0 + dy), shade(JOIST, k + rnd.randint(-2, 2)))
    return im


def step(seed, worn=False):
    """The service stair's stone: coursed blocks with a tooled face. Worn (the tread): hollowed pale in the middle."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            k = rnd.randint(-3, 3) + (6 if y % 8 == 0 else -2 if y % 8 == 6 else 0)
            if y % 8 == 7 or (x == (5 if y < 8 else 11)):
                k = -22 + rnd.randint(-2, 2)
            if worn:
                d = abs(x - 7.5) / 7.5 + abs(y - 9) / 9
                k += max(0, int(16 * (1 - d)))
            im.putpixel((x, y), shade(STEP, k))
    return im


BLOCKS = [
    ('nursery_floor', 'Nursery Floorboards'),
    ('nursery_panel', 'Nursery Panelling'),
    ('nursery_rail', 'Nursery Rail'),
    ('nursery_ceiling', 'Nursery Ceiling'),
    ('nursery_post', 'Nursery Corner Post'),
    ('cellar_brick', 'Cellar Brick'),
    ('cellar_floor', 'Cellar Floor'),
    ('boiler_brick', 'Boiler Room Brick'),
    ('boiler_floor', 'Boiler Room Floor'),
    ('boiler_joists', 'Porch Floor Joists'),
    ('boiler_stone', 'Service Stair Stone'),
    ('boiler_stair', 'Service Stair'),
]


def textures():
    return {'nursery_floor': floorboards(3801), 'nursery_panel': beadboard(3802), 'nursery_rail': rail(3803), 'nursery_ceiling': ceiling(3804),
            'nursery_post': post(3805), 'cellar_brick': cellar_brick(), 'cellar_floor': cellar_floor(3807), 'boiler_brick': boiler_brick(),
            'boiler_floor': boiler_floor(3809), 'boiler_joists': joists(3810), 'boiler_stone': step(3811), 'boiler_stair': step(3811, worn=True)}


def stair_states(model):
    """The stair's block states, laid out as vanilla's own stairs are: every facing, half and shape, turned and lit alike."""
    rot = {'east': 0, 'south': 90, 'west': 180, 'north': 270}
    out = {}
    for facing, y0 in rot.items():
        for half in ('bottom', 'top'):
            for shape in ('straight', 'inner_left', 'inner_right', 'outer_left', 'outer_right'):
                kind = '' if shape == 'straight' else '_inner' if shape.startswith('inner') else '_outer'
                y = y0
                if half == 'bottom' and shape.endswith('left'):
                    y = y0 - 90
                if half == 'top' and shape.endswith('right'):
                    y = y0 + 90
                v = {'model': model + kind}
                if half == 'top':
                    v['x'] = 180
                y %= 360
                if y:
                    v['y'] = y
                if half == 'top' or y:
                    v['uvlock'] = True
                out[f'facing={facing},half={half},shape={shape}'] = v
    return out


def cube(name):
    return {'parent': 'minecraft:block/cube_all', 'textures': {'all': P + name}}


def files():
    out = {}
    for name, _ in BLOCKS:
        model = NS + f'block/room_shell_{name}'
        variant = {'model': model}
        if name == 'boiler_stair':
            tex = {'bottom': P + 'boiler_stone', 'top': P + 'boiler_stair', 'side': P + 'boiler_stone'}
            out[f'models/block/room_shell_{name}.json'] = {'parent': 'minecraft:block/stairs', 'textures': tex}
            out[f'models/block/room_shell_{name}_inner.json'] = {'parent': 'minecraft:block/inner_stairs', 'textures': tex}
            out[f'models/block/room_shell_{name}_outer.json'] = {'parent': 'minecraft:block/outer_stairs', 'textures': tex}
            out[f'blockstates/room_shell_{name}.json'] = {'variants': stair_states(model)}
            continue
        if name == 'boiler_joists':
            # The ceiling is the porch's floor too: plain spruce from above, the joists from the boiler room below.
            out[f'models/block/room_shell_{name}.json'] = {'parent': 'minecraft:block/cube_bottom_top', 'textures': {
                'top': 'minecraft:block/spruce_planks', 'side': 'minecraft:block/spruce_planks', 'bottom': P + name}}
        else:
            out[f'models/block/room_shell_{name}.json'] = cube(name)
        out[f'blockstates/room_shell_{name}.json'] = {'variants': {'': variant}}
    return out


def more_looks(images, data):
    """0.4.840 (docs/TILES_0_4_840.md): what marks a surface has are on further pictures of it that turn up here and there. What is mere grain is laid in all
    four turns; boards and bricks never are, for then their joints would not meet."""
    def further(name, plain, marked, turns=(0,)):
        looks.looks(images, data, f'room_shell_{name}', f'block/room_shell/{name}', plain, marked, turns, key=lambda p: p.rsplit('/', 1)[1])
    further('nursery_floor', 4, [(floorboards(3801, v), 1) for v in range(1, len(ENDS))])
    further('nursery_ceiling', 9, [(ceiling(3804, v), 1) for v in range(1, len(STARS))], looks.EVERY_WAY)
    further('cellar_brick', 1, [(cellar_brick(v), 1) for v in range(1, len(FLAKED))])
    further('cellar_floor', 24, [(cellar_floor(3807, v), w) for v, w in ((1, 1), (2, 1), (3, 2))], looks.EVERY_WAY)
    further('boiler_brick', 1, [(boiler_brick(v), 1) for v in range(1, 5)])
    further('boiler_floor', 96, [(boiler_floor(3809, v), often) for v, often in ((1, 5), (2, 6), (3, 6), (4, 1))], looks.EVERY_WAY)


def main():
    check = argparse.ArgumentParser()
    check.add_argument('--check', action='store_true')
    check = check.parse_args().check
    images, data = textures(), files()
    more_looks(images, data)
    for key, im in images.items():
        path = A / 'textures/block/room_shell' / f'{key}.png'
        if check:
            with Image.open(path) as actual:
                assert actual.convert('RGBA').tobytes() == im.tobytes(), key
        else:
            path.parent.mkdir(parents=True, exist_ok=True); im.save(path, optimize=True)
    for rel, obj in data.items():
        path = A / rel
        if check:
            assert json.loads(path.read_text()) == obj, rel
        else:
            path.parent.mkdir(parents=True, exist_ok=True); path.write_text(json.dumps(obj, indent=2) + '\n')
    lang_path = A / 'lang/en_us.json'; lang = json.loads(lang_path.read_text())
    for name, title in BLOCKS:
        key = f'block.the_oldest_house.room_shell_{name}'
        if check:
            assert lang.get(key) == title, key
        else:
            lang[key] = title
    if not check:
        lang_path.write_text(json.dumps(lang, indent=2, ensure_ascii=False) + '\n')
    print(('Verified' if check else 'Drew') + f' the child\'s room and the boiler room: {len(images)} textures, {len(data)} models and states.')


if __name__ == '__main__':
    main()

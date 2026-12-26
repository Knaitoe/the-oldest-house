"""Holloway's camp and the preserved cave's chapel (0.4.381, docs/TEXTURE_PASS_CAMP_0_4_381.md): the texture pass's fifth interior release.

Draws, in native Minecraft pixels from fixed seeds, what was still vanilla in Holloway's hunt and the drowned congregation's chapel.
The camp's three rooms: rough ashlar (plain the most, or cracked, or mossed in the joints, picked by position), irregular flags, hewn timber,
plank boards, packed grit and slate. The chapel: pews worn smooth where people sat, and the dark boards of the causeway. Writes the
models and block states (the pew's in full) and the blocks' names. --check verifies everything written.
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

STONE = '#7d7c76'
JOINT = '#4f4e4a'
MOSS = '#556b34'
MOSS_THIN = '#677050'
FLAG = '#86847c'
TIMBER = '#6e5a44'
BOARD = '#5c4a36'
GRIT = '#6f6a5f'
SLATE = '#3e4146'
PEW = '#4a3626'
PEW_SEAT = '#5e4530'
CAUSEWAY = '#3e3024'


def rgb(c):
    c = c.lstrip('#')
    return tuple(int(c[i:i + 2], 16) for i in (0, 2, 4))


def shade(c, k, a=255):
    r, g, b = rgb(c) if isinstance(c, str) else c[:3]
    return (max(0, min(255, r + k)), max(0, min(255, g + k)), max(0, min(255, b + k)), a)


# 0.4.840: by look and course, the upright joints and the tone of a stone that has both its ends in the block. The joints of the common look had stood over
# one another like a stack of boxes, and a stone that ran over the edge had one tone on this side and another on that.
ASHLAR_OVER = (-2, 2)
ASHLAR_CUTS = (((5,), 0, (12,), 0), ((11,), 0, (3,), 0), ((2, 10), 4, (7,), 0),
               ((13,), 0, (4, 11), -4), ((6,), 0, (14,), 0), ((3,), 0, (9,), 0), ((12,), 0, (5,), 0))
# What marks a stone, by look, never in the same place twice. = is a crack and - where it thins out; m is moss, thin at l and in shadow at n, which sits in
# the joints in patches and creeps a little way over them.
ASHLAR_MARKS = {3: (((6, 1), ('-   ', '=   ', '==  ', ' =  ', ' == ', '  - ')),),
                4: (((9, 10), ('   ==', '  =  ', ' ==  ', '-    ')),),
                5: (((3, 7), ('lm nmmnm l', '   l  m   ', '      l   ')),),
                6: (((6, 14), ('     l   ', 'mm nmmnml')), ((12, 3), ('l', 'm', 'n', 'm')))}


def ashlar(seed, look=0):
    """The hunt's rough ashlar: big blocks in two courses, the joints wide and dark, the upright ones at other places in each look. Three looks are plain, two
    have a crack run down in a stone, and two have moss grown into the joints."""
    rnd = random.Random(seed + 40 * look); cuts = ASHLAR_CUTS[look]
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        course = y // 8; at, tone = cuts[course * 2:course * 2 + 2]
        for x in range(16):
            inside = len(at) == 2 and at[0] < x < at[1]
            k = (tone if inside else ASHLAR_OVER[course]) + rnd.randint(-4, 4) + (5 if y % 8 == 0 else -4 if y % 8 == 6 else 0)
            im.putpixel((x, y), shade(JOINT, rnd.randint(-3, 3)) if y % 8 == 7 or x in at else shade(STONE, k))
    for at, rows in ASHLAR_MARKS.get(look, ()):
        im = tile_marks.drawn(im, at, rows, {'-': -16, '=': -34, 'm': shade(MOSS, 0), 'l': shade(MOSS_THIN, 0), 'n': shade(MOSS, -10)})
    return im


# 0.4.840: the flags had been laid in all four turns, and their joints, which lie on the top and the left edge only, met none on the next block or lay beside a
# second one. In every look the level joints now meet the edge at the same heights and the stone that runs over it has the same tone, and no upright joint
# stands on it, so that where a block ends does not show.
FLAG_ROWS = (0, 4, 9, 16)
FLAG_OVER = (1, -3, 2)
# By look and row: the two upright joints, the tone of the stone between them, and by how much it is set higher or lower than its neighbors.
FLAG_CUTS = (((5, 12, 4, 0), (3, 9, -5, 1), (7, 13, 0, -1)),
             ((3, 9, -3, 0), (5, 11, -1, -1), (8, 14, 4, 0)),
             ((6, 11, 4, 0), (4, 12, 0, 0), (2, 9, 5, 1)),
             ((4, 13, -2, 0), (8, 14, 1, 1), (5, 11, 4, 0)))


def flags(seed, look=0):
    """Irregular flags: three rows of uneven height, each cut at its own places, worn smooth."""
    rnd = random.Random(seed + 40 * look); cuts = FLAG_CUTS[look]
    im = Image.new('RGBA', (16, 16))
    top = [[FLAG_ROWS[r] + (cuts[r][3] if cuts[r][0] <= x <= cuts[r][1] else 0) for x in range(16)] for r in range(3)] + [[16] * 16]
    joints = {(x, top[r][x]) for r in range(3) for x in range(16)}
    for r in range(3):
        for x in cuts[r][:2]:
            joints |= {(x, y) for y in range(min(top[r][x - 1:x + 2]), max(top[r + 1][x - 1:x + 2]))}
    for y in range(16):
        for x in range(16):
            r = max(r for r in range(3) if top[r][x] <= y)
            tone = cuts[r][2] if cuts[r][0] < x < cuts[r][1] else FLAG_OVER[r]
            im.putpixel((x, y), shade(JOINT, rnd.randint(-3, 4)) if (x, y) in joints else shade(FLAG, tone + rnd.randint(-3, 3)))
    return im


def timber(seed, look=0):
    """Hewn timber: three planks stood upright, of uneven widths, the adze's marks here and there across them. 0.4.840: the marks lie elsewhere in each look; the
    seams and each plank's tone are the same in all, so that the planks run on."""
    rnd = random.Random(seed); own = random.Random(seed + 40 * look)
    im = Image.new('RGBA', (16, 16))
    tone = [rnd.randint(-6, 6) for _ in range(3)]
    for x in range(16):
        b = 0 if x < 5 else 1 if x < 11 else 2
        for y in range(16):
            im.putpixel((x, y), shade(TIMBER, -24 if x in (0, 5, 11) else tone[b] - 1 + own.randint(-2, 2)))
    tile_marks.adzed(im, own, 4, 6, (2, -6), lambda x: x not in (0, 5, 11))
    return im


# 0.4.840: where boards end, by look: which board, and how far down. Every board had ended once in every block, always at the same height, and half the blocks
# were laid the other way round, so that their seams did not meet.
CAMP_ENDS = ({}, {1: 5, 3: 13}, {0: 10}, {2: 3, 0: 14}, {3: 7})
CAUSEWAY_ENDS = ({}, {2: 11, 0: 3}, {1: 6}, {3: 12})


def boards(seed, base, tone, ends):
    """Boards, four a block, with a faint grain; in further looks some of them end. Seams and each board's tone are the same in every look, so that the boards
    run on from block to block."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    for x in range(16):
        for y in range(16):
            im.putpixel((x, y), shade(base, tone[x // 4] + rnd.randint(-2, 2) + (-14 if x % 4 == 3 else 4 if x % 4 == 0 else 0)))
    tile_marks.grain(im, rnd, 10, [x for x in range(16) if x % 4 in (1, 2)], (-5, 4))
    for b, y in ends.items():
        tile_marks.end(im, (b * 4, b * 4 + 3), y, -16)
    return im


def camp_boards(look=0):
    return boards(3815 + 40 * look, BOARD, (4, -1, 0, 1), CAMP_ENDS[look])


def causeway(look=0):
    return boards(3820 + 40 * look, CAUSEWAY, (-5, -3, -4, 2), CAUSEWAY_ENDS[look])


def grit(seed):
    """Packed grit: fine, with a dark stone or a pale one here and there."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), shade(GRIT, rnd.randint(-5, 5)))
    for i, (x, y) in enumerate(tile_marks.strewn(rnd, 26, 2.2)):
        im.putpixel((x, y), shade(GRIT, (-14 if i % 2 else 10) + rnd.randint(-3, 3)))
    return im


def slate(seed):
    """Slate laid in courses overhead, each course staggered, the lower edges dark."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        row = y // 4
        for x in range(16):
            off = (x + 2 * (row % 2)) % 8
            k = rnd.randint(-3, 3) + (-14 if y % 4 == 3 or off == 0 else 4 if y % 4 == 0 else 0)
            im.putpixel((x, y), shade(SLATE, k))
    return im


def pew_seat(seed):
    """The pew's seat, worn smooth and pale where people sat, the grain running along it."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            k = rnd.randint(-2, 2) + ((x + y // 5) % 7 == 0) * -4 + (8 if 4 <= y <= 11 else 0) - (12 if y in (0, 15) else 0)
            im.putpixel((x, y), shade(PEW_SEAT, k))
    return im


def pew_side(seed):
    """The pew's ends and back: dark boards framed at either edge."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            k = rnd.randint(-2, 2) + (-14 if x in (0, 15) else 6 if x in (1, 14) else 0) + ((y + x // 3) % 6 == 0) * -3
            im.putpixel((x, y), shade(PEW, k))
    return im

BLOCKS = [
    ('camp_ashlar', 'Rough Ashlar'),
    ('camp_flags', 'Hunt Flags'),
    ('camp_timber', 'Hewn Timber'),
    ('camp_boards', 'Camp Boards'),
    ('camp_grit', 'Packed Grit'),
    ('camp_slate', 'Slate Ceiling'),
    ('pew', 'Chapel Pew'),
    ('causeway', 'Causeway Boards'),
]


def textures():
    return {'camp_ashlar': ashlar(3812), 'camp_flags': flags(3813), 'camp_timber': timber(3814), 'camp_boards': camp_boards(), 'camp_grit': grit(3816),
            'camp_slate': slate(3817), 'pew_seat': pew_seat(3818), 'pew_side': pew_side(3819), 'causeway': causeway()}


def stair_states(model):
    """The pew's block states, laid out as vanilla's own stairs are: every facing, half and shape, turned and lit alike."""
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
        if name == 'pew':
            tex = {'bottom': P + 'pew_side', 'top': P + 'pew_seat', 'side': P + 'pew_side'}
            out[f'models/block/room_shell_{name}.json'] = {'parent': 'minecraft:block/stairs', 'textures': tex}
            out[f'models/block/room_shell_{name}_inner.json'] = {'parent': 'minecraft:block/inner_stairs', 'textures': tex}
            out[f'models/block/room_shell_{name}_outer.json'] = {'parent': 'minecraft:block/outer_stairs', 'textures': tex}
            out[f'blockstates/room_shell_{name}.json'] = {'variants': stair_states(model)}
            continue
        out[f'models/block/room_shell_{name}.json'] = cube(name)
        out[f'blockstates/room_shell_{name}.json'] = {'variants': {'': variant}}
    return out


def more_looks(images, data):
    """0.4.840 (docs/TILES_0_4_840.md): no tile with a joint in it is laid in turns any more. Each has further looks instead, their joints at the same pixels
    where they meet the edge, and what marks a surface has are in one block here and there."""
    further = lambda name, plain, marked: looks.looks(images, data, f'room_shell_{name}', f'block/room_shell/{name}', plain, marked, key=lambda p: p.rsplit('/', 1)[1])
    further('camp_ashlar', 9, [(ashlar(3812, v), often) for v, often in ((1, 9), (2, 7), (3, 1), (4, 1), (5, 1), (6, 1))])
    further('camp_timber', 1, [(timber(3814, v), 1) for v in (1, 2, 3)])
    further('camp_flags', 1, [(flags(3813, v), 1) for v in range(1, len(FLAG_CUTS))])
    further('camp_boards', 4, [(camp_boards(v), 1) for v in range(1, len(CAMP_ENDS))])
    further('causeway', 3, [(causeway(v), 1) for v in range(1, len(CAUSEWAY_ENDS))])
    looks.turned(data, 'room_shell_camp_grit')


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
    print(('Verified' if check else 'Drew') + f' Holloway\'s camp and the chapel: {len(images)} textures, {len(data)} models and states.')


if __name__ == '__main__':
    main()

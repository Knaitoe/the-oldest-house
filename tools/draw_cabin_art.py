"""The cabin at the end of the world (0.4.406, docs/TEXTURE_PASS_CABIN_0_4_406.md): the texture pass's eleventh release.

Draws, in native Minecraft pixels from fixed seeds, what was still vanilla in the cabin by the lake: the weathered shiplap of its
outer walls (the knotty pine it already had stays inside), the fieldstone its walls stand on with a dark skirting within, its wide
worn floorboards, the tongue-and-groove ceiling between hewn beams, the cedar shakes of its roof with their eaves, the board and
batten of its gables and the grey decking of its porch. Writes the models and block states (the outer walls and their foot by
facing, the roof's edge as a slab) and the blocks' names. --check verifies everything written.
"""
from pathlib import Path
import argparse
import json
import flicker
import looks
import math
import random
import tile_marks
from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
A = ROOT / 'src/main/resources/assets/the_oldest_house'
NS = 'the_oldest_house:'
P = NS + 'block/room_shell/'
PINE = NS + 'block/interiors/holiday_pine'

CEDAR = '#7a6753'
STONES = ['#7d7a72', '#8b8477', '#6d6a64', '#94897a', '#76705f']
MORTAR = '#4a463f'
FLOOR = '#9a6e43'
CEILING = '#c4a273'
BEAM = '#4b3626'
SHAKE = '#6c6255'
MOSS = '#56613a'
GABLE = '#6a5947'
DECK = '#8a8274'


def rgb(c):
    c = c.lstrip('#')
    return tuple(int(c[i:i + 2], 16) for i in (0, 2, 4))


def shade(c, k, a=255):
    r, g, b = rgb(c) if isinstance(c, str) else c[:3]
    return (max(0, min(255, r + k)), max(0, min(255, g + k)), max(0, min(255, b + k)), a)


SHIPLAP_ENDS = ({}, {0: 4}, {2: 10, 0: 13}, {1: 6}, {3: 12, 1: 2})


def shiplap(seed, look=0):
    """Weathered shiplap: four boards a block, each a shade of its own, the lip of the one above casting a dark line; in further looks a board ends, with a nail
    by it (0.4.840: every one had ended in every block, one under the other, and the wall looked like brick)."""
    rnd = random.Random(seed + 40 * look)
    im = Image.new('RGBA', (16, 16))
    tone = (5, 2, 5, -3)
    for y in range(16):
        for x in range(16):
            k = -30 + rnd.randint(-2, 2) if y % 4 == 3 else tone[y // 4] + rnd.randint(-3, 3) + (6 if y % 4 == 0 else 0)
            im.putpixel((x, y), shade(CEDAR, k))
    tile_marks.grain(im, rnd, 14, [y for y in range(16) if y % 4 != 3], (-7, 5), across=True)
    for b, x in SHIPLAP_ENDS[look].items():
        tile_marks.end(im, (b * 4, b * 4 + 2), x, -26, -18, across=True)
    return im


# 0.4.840: the stones that run on into the next block lie at one place in every look, none of them of a color the eye would find again; what lies between them
# is another matter in each. There had been one drawing, and in it a tall stone on a wide one that stood in every block like a row of people.
OVER_THE_EDGE = ((0, 4, '#8c867a'), (15.4, 11.2, '#847d71'), (4.6, 15.6, '#91887a'), (11.4, .4, '#8a8172'))
BETWEEN = (((5.4, 6, 3), (10.6, 6.6, 0), (9, 11.4, 1)), ((7.6, 5.2, 0), (4.4, 10, 4), (10, 10.4, 1)),
           ((5, 8.6, 1), (9.6, 5, 0), (10.4, 10.6, 3)), ((8.4, 7.8, 1), (4.2, 8.4, 2)))


def fieldstone(seed, look=0):
    """Fieldstone laid in dark mortar: uneven stones of several greys and browns, each lit along its top and shadowed below."""
    rnd = random.Random(seed + 40 * look)
    im = Image.new('RGBA', (16, 16))
    lie = [(x + dx, y + dy, c) for x, y, c in OVER_THE_EDGE for dx in (-16, 0, 16) for dy in (-16, 0, 16)] + [(x, y, STONES[c]) for x, y, c in BETWEEN[look]]

    def stone(x, y):
        near = sorted((math.hypot(x - a, (y - b) * 1.15), c) for a, b, c in lie)
        return None if near[1][0] - near[0][0] < 1.1 else near[0][1]
    for y in range(16):
        for x in range(16):
            c = stone(x, y)
            k = 10 if stone(x, y - 1) is None else -10 if stone(x, y + 1) is None else 0
            im.putpixel((x, y), shade(MORTAR, rnd.randint(-4, 4)) if c is None else shade(c, k + rnd.randint(-4, 4)))
    return im


# 0.4.840: where boards end, by look: which board, and how far down (along it, for the porch, whose boards lie level). The floor's middle board had ended in
# every block at the same height, with two nails under it that made a little table of it, and half the blocks were laid the other way round, so that the seams
# did not meet.
FLOOR_BOARDS = ((1, 4), (6, 10), (12, 15))
FLOOR_ENDS = ({}, {1: 4}, {0: 11}, {2: 8, 0: 1}, {1: 13})
DECK_ENDS = ({}, {0: 5}, {2: 11}, {1: 3, 3: 12}, {3: 7})


def floor(seed, look=0):
    """Wide pine floorboards: three boards to a block, a dark seam between them, the grain drawn along them in faint runs; in further looks a board ends, with a
    nail by it. Seams and each board's tone are the same in every look, so that the boards run on from block to block."""
    rnd = random.Random(seed + 40 * look)
    im = Image.new('RGBA', (16, 16))
    seams, tone = (0, 5, 11), (2, 5, -4)
    for x in range(16):
        for y in range(16):
            k = -32 if x in seams else tone[0 if x < 5 else 1 if x < 11 else 2] + rnd.randint(-3, 3)
            im.putpixel((x, y), shade(FLOOR, k))
    tile_marks.grain(im, rnd, 16, [x for x in range(16) if x not in seams], (-7, 5))
    for b, y in FLOOR_ENDS[look].items():
        tile_marks.end(im, FLOOR_BOARDS[b], y, -24, -18)
    return im


def ceiling(seed):
    """Tongue-and-groove ceiling boards, four to a block, pale pine darkened a little by years of a stove."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    tone = [rnd.randint(-6, 6) for _ in range(4)]
    for x in range(16):
        for y in range(16):
            k = tone[x // 4] + rnd.randint(-3, 3) - 1
            c = shade(CEILING, k)
            if x % 4 == 0:
                c = shade(CEILING, -26)
            elif x % 4 == 1:
                c = shade(CEILING, k + 7)
            im.putpixel((x, y), c)
    return im


# 0.4.840: the check had been in every block, one straight stroke, and stood in rows. = is the check, - where it closes.
CHECKS = (((2, 5), ('-==     ', '   ==-  ', '     ==-')), ((5, 10), ('    -==-', '-===    ')), ((3, 8), ('--==   ', '    ===', '      -')))


def beam(seed, look=0):
    """A hewn beam: dark timber with the scallops an adze leaves, elsewhere in each of the first three looks; in three further ones a check wanders along the
    grain besides."""
    rnd = random.Random(seed + 40 * (look % 3))
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), shade(BEAM, rnd.randint(-2, 2)))
    tile_marks.adzed(im, rnd, 8, 4, (6, -4), upright=True)
    return tile_marks.drawn(im, *CHECKS[look - 3], {'-': -8, '=': -17}) if look > 2 else im


# 0.4.840: by look and course, where one shake ends and the next begins. The one that runs on into the next block has one tone everywhere, for what lies there
# may be another look.
SPLITS = (((2, 6, 9, 13), (4, 8, 13), (1, 5, 10, 14), (3, 7, 11)), ((4, 8, 12), (2, 7, 10, 14), (3, 6, 11), (1, 6, 9, 13)),
          ((1, 5, 10, 13), (3, 7, 12), (4, 9, 14), (2, 5, 10, 14)), ((3, 7, 11, 14), (1, 5, 9, 13), (2, 6, 12), (4, 8, 12)))


def shakes(seed, look=0):
    """Cedar shakes in courses: split by hand to uneven widths, each course's butts shadowed, silvered by the weather, moss in the joints here and there."""
    rnd = random.Random(seed + 40 * look)
    im = Image.new('RGBA', (16, 16))
    for course, cuts in enumerate(SPLITS[look]):
        tone = {0: 0, len(cuts): 0, **{i: rnd.choice((-8, -4, 3, 6)) for i in range(1, len(cuts))}}
        a, b = rnd.sample(cuts, 2)
        moss = {(a, 1), (a, 2), (b, 2), (b, 3), (b + rnd.choice((-1, 1)), 3)}
        for row in range(4):
            for x in range(16):
                k = -24 if x in cuts else tone[sum(x >= c for c in cuts)] + rnd.randint(-3, 3) - (12 if row == 3 else 0)
                im.putpixel((x, course * 4 + row), shade(MOSS, rnd.randint(-6, 4)) if (x, row) in moss else shade(SHAKE, k))
    return im


def shake_edge(seed):
    """The roof's edge: shake butts above, a dark fascia, then the eave boards under it."""
    rnd = random.Random(seed)
    top, eave = shakes(seed), ceiling(seed + 1)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            c = top.getpixel((x, y + 4)) if y < 8 else shade(BEAM, -6 + rnd.randint(-2, 2)) if y < 10 else eave.getpixel((x, y))
            im.putpixel((x, y), c)
    return im


# 0.4.840: by look, where a nail shows in the battens. There had been two in each batten of every block, at the same heights, and they made rows of dots.
NAILS = ((), ((7, 4),), ((15, 11),), ((7, 13), (15, 2)))


def gable(seed, look=0):
    """Board and batten: wide upright boards with a narrow batten over each seam, standing proud and catching the light; in further looks a nail in it."""
    rnd = random.Random(seed); own = random.Random(seed + 40 * look)
    im = Image.new('RGBA', (16, 16))
    tone = [rnd.randint(-8, 8) for _ in range(2)]
    for x in range(16):
        for y in range(16):
            k = {7: 12, 6: -24}.get(x % 8, tone[x // 8])
            im.putpixel((x, y), shade(GABLE, k + own.randint(-2, 2)))
    tile_marks.grain(im, own, 14, [x for x in range(16) if x % 8 < 6], (-7, 4), (3, 6))
    for at in NAILS[look]:
        im.putpixel(at, shade(GABLE, -38))
    return im


def deck(seed, look=0):
    """The porch decking: narrow boards gone grey, a dark gap between each, cupped a little so their middles catch the light; in further looks a board ends,
    with a nail by it. Gaps and each board's tone are the same in every look, so that the boards run on from block to block."""
    rnd = random.Random(seed + 40 * look)
    im = Image.new('RGBA', (16, 16))
    tone = (-4, 3, -2, -4)
    for y in range(16):
        for x in range(16):
            k = -38 + rnd.randint(-2, 2) if y % 4 == 3 else tone[y // 4] + rnd.randint(-3, 3) + (5 if y % 4 == 1 else 0)
            im.putpixel((x, y), shade(DECK, k))
    tile_marks.grain(im, rnd, 14, [y for y in range(16) if y % 4 != 3], (-7, 5), across=True)
    for b, x in DECK_ENDS[look].items():
        tile_marks.end(im, (b * 4, b * 4 + 2), x, -24, -18, across=True)
    return im


BLOCKS = [('cabin_wall', 'Cabin Wall'), ('cabin_sill', 'Fieldstone Footing'), ('cabin_floor', 'Pine Floorboards'),
          ('cabin_ceiling', 'Tongue and Groove Ceiling'), ('cabin_beam', 'Hewn Beam'), ('cabin_shakes', 'Cedar Shakes'),
          ('cabin_shake_slab', 'Cedar Shake Slab'), ('cabin_gable', 'Board and Batten'), ('cabin_porch', 'Porch Decking')]


def textures():
    return {'cabin_shiplap': shiplap(4061), 'cabin_fieldstone': fieldstone(4062), 'cabin_floor': floor(4063), 'cabin_ceiling': ceiling(4064),
            'cabin_beam': beam(4065), 'cabin_shakes': shakes(4066), 'cabin_shake_edge': shake_edge(4067), 'cabin_gable': gable(4068),
            'cabin_porch': deck(4069)}


def cube(name):
    return {'parent': 'minecraft:block/cube_all', 'textures': {'all': P + name}}


def skin(out, inside):
    """A wall block one thick: its outside on the side it faces and on its edges, its inside on the side within."""
    faces = {'north': '#out', 'south': '#in', 'east': '#out', 'west': '#out', 'up': '#out', 'down': '#out'}
    return {'parent': 'minecraft:block/block', 'textures': {'particle': out, 'out': out, 'in': inside},
            'elements': [{'from': [0, 0, 0], 'to': [16, 16, 16], 'faces': {f: {'texture': t, 'cullface': f} for f, t in faces.items()}}]}


def files():
    out = {}
    for name in ('cabin_ceiling', 'cabin_beam', 'cabin_shakes', 'cabin_gable', 'cabin_floor', 'cabin_porch'):
        out[f'models/block/room_shell_{name}.json'] = cube(name)
        out[f'blockstates/room_shell_{name}.json'] = {'variants': {'': {'model': NS + f'block/room_shell_{name}'}}}
    return out


def nth(name, v):
    return name + f'_{v}' if v else name


def more_looks(images, data):
    """0.4.840 (docs/TILES_0_4_840.md): boards, stones and shakes are laid in several looks that meet at the edge, and no tile with a seam in it is turned any
    more. A wall block has them under every facing, and the roof's slab under each of its types."""
    further = lambda name, plain, marked: looks.looks(images, data, f'room_shell_{name}', f'block/room_shell/{name}', plain, marked, key=lambda p: p.rsplit('/', 1)[1])
    further('cabin_floor', 4, [(floor(4063, v), 1) for v in range(1, len(FLOOR_ENDS))])
    further('cabin_porch', 4, [(deck(4069, v), 1) for v in range(1, len(DECK_ENDS))])
    further('cabin_beam', 8, [(beam(4065, v), 8 if v < 3 else 1) for v in range(1, 3 + len(CHECKS))])
    further('cabin_shakes', 1, [(shakes(4066, v), 1) for v in range(1, len(SPLITS))])
    further('cabin_gable', 6, [(gable(4068, v), 1) for v in range(1, len(NAILS))])
    images.update({nth('cabin_shiplap', v): shiplap(4061, v) for v in range(1, len(SHIPLAP_ENDS))})
    images.update({nth('cabin_fieldstone', v): fieldstone(4062, v) for v in range(1, len(BETWEEN))})
    for name, outside, inside, often in (('cabin_wall', 'cabin_shiplap', PINE, [4] + [1] * (len(SHIPLAP_ENDS) - 1)),
                                         ('cabin_sill', 'cabin_fieldstone', P + 'cabin_beam', [1] * len(BETWEEN))):
        model = NS + f'block/room_shell_{name}'
        for v in range(len(often)):
            data[f'models/block/room_shell_{nth(name, v)}.json'] = skin(P + nth(outside, v), inside)
        data[f'blockstates/room_shell_{name}.json'] = {'variants': {
            f'facing={f}': [dict({'model': nth(model, v)}, **({'y': y} if y else {}), weight=w) for v, w in enumerate(often)]
            for f, y in {'north': 0, 'east': 90, 'south': 180, 'west': 270}.items()}}
    slab = NS + 'block/room_shell_cabin_shake_slab'
    for v in range(len(SPLITS)):
        tex = {'bottom': P + 'cabin_ceiling', 'top': P + nth('cabin_shakes', v), 'side': P + 'cabin_shake_edge'}
        data[f"models/block/room_shell_{nth('cabin_shake_slab', v)}.json"] = {'parent': 'minecraft:block/slab', 'textures': tex}
        data[f"models/block/room_shell_{nth('cabin_shake_slab_top', v)}.json"] = {'parent': 'minecraft:block/slab_top', 'textures': tex}
    data['blockstates/room_shell_cabin_shake_slab.json'] = {'variants': {
        f'type={kind}': [{'model': nth(model, v)} for v in range(len(SPLITS))]
        for kind, model in (('bottom', slab), ('top', slab + '_top'), ('double', NS + 'block/room_shell_cabin_shakes'))}}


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
            assert json.loads(path.read_text()) == flicker.settled(obj), rel
        else:
            path.parent.mkdir(parents=True, exist_ok=True); path.write_text(flicker.dumps(obj, indent=2) + '\n')
    lang_path = A / 'lang/en_us.json'; lang = json.loads(lang_path.read_text())
    for name, title in BLOCKS:
        key = f'block.the_oldest_house.room_shell_{name}'
        if check:
            assert lang.get(key) == title, key
        else:
            lang[key] = title
    if not check:
        lang_path.write_text(flicker.dumps(lang, indent=2, ensure_ascii=False) + '\n')
    print(('Verified' if check else 'Drew') + f' the cabin at the end of the world: {len(images)} textures, {len(data)} models and states.')


if __name__ == '__main__':
    main()

"""Mapping the Interior (0.4.396, docs/TEXTURE_PASS_MAPPING_0_4_396.md): the texture pass's tenth release.

Draws, in native Minecraft pixels from fixed seeds, what was still vanilla in the brothers' house: the panelling of its partitions
and inside its outer walls, the siding outside them, the popcorn ceiling, the kitchen's linoleum, the three rooms' carpets, the
vinyl skirting round its base, the asphalt shingles of its roof and the plywood under its eaves, and below it the tunnel's
trodden floor and the cistern's old brick. Writes the models and block states (the outer walls by facing, the roof's edge as a
slab) and the blocks' names. --check verifies everything written.
"""
from pathlib import Path
import argparse
import json
import flicker
import looks
import random
import tile_marks
from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
A = ROOT / 'src/main/resources/assets/the_oldest_house'
NS = 'the_oldest_house:'
P = NS + 'block/room_shell/'

WALNUT = '#6e4b2e'
SIDING = '#7d7b67'
POPCORN = '#e2dccb'
LINO = '#d9cfa9'
LINO_LINE = '#9c8f6c'
SKIRT = '#d6d1c2'
CARPETS = {'mapping_carpet_front': '#87582f', 'mapping_carpet_boys': '#3d5079', 'mapping_carpet_bed': '#8d8577'}
SHINGLE = '#4a4b4f'
SOFFIT = '#b59b72'
EARTH = '#6b5440'
BRICK = '#6f4f3e'
MORTAR = '#3e3a33'


def rgb(c):
    c = c.lstrip('#')
    return tuple(int(c[i:i + 2], 16) for i in (0, 2, 4))


def shade(c, k, a=255):
    r, g, b = rgb(c) if isinstance(c, str) else c[:3]
    return (max(0, min(255, r + k)), max(0, min(255, g + k)), max(0, min(255, b + k)), a)


# 0.4.840: two knots, each a dark cross, had been in every block of every wall. o is a knot's heart, - the grain that runs round it.
KNOTS = (((8, 4), (' - ', '-o-', 'oo-', '-o-', ' - ')), ((13, 9), ('-', 'o', 'o', '-')), ((4, 10), ('- ', 'o-', '- ')))


def panel(seed, look=0):
    """Prefinished wall panelling: grooves at uneven spacing, a printed walnut grain running down; in further looks a knot in it."""
    rnd = random.Random(seed); own = random.Random(seed + 40 * look)
    im = Image.new('RGBA', (16, 16))
    grooves = {0, 3, 7, 12}
    tone = [rnd.randint(-3, 3) for _ in range(16)]
    for x in range(16):
        for y in range(16):
            im.putpixel((x, y), shade(WALNUT, (-34 if x else -28) if x in grooves else tone[x] - 2 + own.randint(-2, 2)))
    tile_marks.grain(im, own, 18, [x for x in range(16) if x not in grooves], (-8, 4), (3, 7))
    return tile_marks.drawn(im, *KNOTS[look - 1], {'-': -9, 'o': -20}) if look else im


# 0.4.840: the outside had been a picture four times as fine as the game's own, with a course cut short at the edge of every block and three dark dashes that
# came back in each. | is a seam where two lengths of siding lap, + the lip beside it, and - and = are a chip.
SEAMS = (((5, 4), ('|+', '|+', '|+')), ((10, 12), ('|+', '|+', '|+')), ((8, 9), ('-= ', ' =-')))


def siding(seed, look=0):
    """Siding in level courses four pixels high, each lit along its top and in shadow along its foot; in further looks a seam in it, or a chip."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), shade(SIDING, (17, 1, -1, -39)[y % 4] + (1, -2, 2, -1)[y // 4] + rnd.randint(-2, 2)))
    tile_marks.grain(im, rnd, 9, [y for y in range(16) if y % 4 in (1, 2)], (-4, 4), (4, 8), across=True)
    return tile_marks.drawn(im, *SEAMS[look - 1], {'|': -26, '+': 7, '-': -14, '=': -28}) if look else im


def popcorn(seed):
    """The popcorn ceiling: a close stipple of lumps, the light catching their tops."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            r = rnd.random()
            k = rnd.randint(-2, 2) + (9 if r < .18 else -10 if r > .8 else 0)
            im.putpixel((x, y), shade(POPCORN, k))
    return im


# 0.4.840: where the kitchen's floor has had it hardest: - and = are a scuff, and at 0 the printed line has been walked pale.
WORN = (((9, 10), (' -=-', '-=- ')), ((3, 8), ('0000 000',)), ((2, 3), ('--  ', ' -=-')))


def lino(seed, look=0):
    """Kitchen linoleum printed as tiles, every other one a shade darker: a hairline grid, a dark nick where four meet; in further looks a scuff, or a line
    walked pale. 0.4.840: its lines lie on the left and the top edge only, so it is never laid in turns."""
    rnd = random.Random(seed + 40 * look)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            c = shade(LINO, rnd.randint(-3, 3) - (7 if (x // 8 + y // 8) % 2 else 0) + 1)
            if x % 8 == 0 or y % 8 == 0:
                nick = min(x % 8, 8 - x % 8) + min(y % 8, 8 - y % 8) == 1
                c = shade(LINO_LINE, -18 if nick else rnd.randint(-3, 3))
            im.putpixel((x, y), c)
    return tile_marks.drawn(im, *WORN[look - 1], {'-': -9, '=': -18, '0': 26}) if look else im


def skirt(seed, look=0):
    """Vinyl skirting round the house's base: ribbed panels standing upright, mud splashed up from the yard. 0.4.840: otherwise in each look, for one drawing
    had stood in every block, the same few clots in a row all round the house."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    for x in range(16):
        for y in range(16):
            im.putpixel((x, y), shade(SKIRT, {0: 8, 3: -10}.get(x % 4, 0) + rnd.randint(-2, 2)))
    tile_marks.mud(im, rnd, look, '#6a5a44')
    return im


def carpet(seed, base):
    """Wall-to-wall carpet: a deep pile of tufts, each a little lighter at its tip."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), shade(base, rnd.randint(-8, 4)))
    for _ in range(40):
        x, y = rnd.randrange(16), rnd.randrange(15)
        im.putpixel((x, y), shade(base, 12))
        im.putpixel((x, y + 1), shade(base, -14))
    return im


# 0.4.840: by look and course, where a tab ends. One drawing had stood in every block, its cuts one beside another like a tally.
TABS = (((3, 11), (7, 14), (2, 9), (5, 13)), ((6, 13), (2, 10), (7, 14), (3, 10)), ((4, 12), (6, 13), (3, 11), (8, 14)), ((8, 14), (4, 11), (5, 12), (2, 9)))


def shingles(seed, look=0):
    """Asphalt shingles in courses of four: tabs of uneven width, the courses staggered, gritty, a shadow under each lip."""
    rnd = random.Random(seed + 40 * look)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            k = (2, -3, 3, -1)[y // 4] + rnd.randint(-3, 3) - (16 if y % 4 == 3 else 0) - (20 if x in TABS[look][y // 4] and y % 4 else 0)
            im.putpixel((x, y), shade(SHINGLE, k))
    for i, (x, y) in enumerate(tile_marks.strewn(rnd, 26, 2.1, lambda x, y: y % 4 != 3 and x not in TABS[look][y // 4])):
        im.putpixel((x, y), shade(im.getpixel((x, y)), 9 if i % 2 else -12))
    return im


def soffit(seed):
    """The plywood under the eaves, with a strip of vent holes."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            k = rnd.randint(-4, 4) + ((x + y // 3) % 7 == 0) * -6
            if 6 <= y <= 9 and x % 2 == 0 and y % 2 == 1:
                k = -40
            im.putpixel((x, y), shade(SOFFIT, k))
    return im


def shingle_edge(seed):
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            c = shade(SHINGLE, rnd.randint(-4, 4)) if y < 8 else shade('#b8b6ad', -14 if y == 15 else rnd.randint(-3, 3)) if y < 10 else shade(SOFFIT, rnd.randint(-4, 4))
            im.putpixel((x, y), c)
    return im


# 0.4.840: how far each of the two smears wanders, by look and row; at the edge both are where the next block's begin. The tile had been laid in all four turns,
# and the smears went off to the side in every other block.
WANDER = (('0000000000000000', '0000111111000000'), ('0001111100000000', '0000000000000000'),
          ('0000000-----0000', '0011110000000000'), ('0000000011110000', '00000----0000000'))


def tunnel(seed, look=0):
    """The tunnel's floor, trodden hard: packed earth with two long smears where knees have gone, a stone here and there."""
    rnd = random.Random(seed + 40 * look)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        smears = {at + d + '-01'.index(WANDER[look][i][y]) - 1 for i, at in enumerate((4, 10)) for d in (0, 1)}
        for x in range(16):
            im.putpixel((x, y), shade(EARTH, rnd.randint(-4, 4) - (12 if x in smears else 0)))
    for i, (x, y) in enumerate(tile_marks.strewn(rnd, 20, 2.6)):
        im.putpixel((x, y), shade(im.getpixel((x, y)), 14 if i % 2 else -10))
    return im


# 0.4.840: the bloom had lain along the bottom course of every block, a green line at every height. g is where it sits, thin at l, and it keeps to the joints.
BLOOM = (((1, 6), ('   l      ', ' lggl gl  ', '  l       ')), ((4, 10), ('        l ', ' gg lgggl ', '   l  l   ')), ((8, 2), ('  l   ', 'lgg gl', '    l ')))


def cistern(seed, look=0):
    """The cistern's old brick, small and wet, the mortar dark; in further looks a green bloom along a joint."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        row = y // 4
        for x in range(16):
            joint = y % 4 == 3 or (x + 4 * (row % 2)) % 8 == 0
            im.putpixel((x, y), shade(MORTAR, rnd.randint(-3, 3)) if joint else shade(BRICK, rnd.randint(-6, 6)))
    return tile_marks.drawn(im, *BLOOM[look - 1], {'g': shade('#4f5e34', 0), 'l': shade('#5a5836', 0)}) if look else im


BLOCKS = [('mapping_wall', 'Siding'), ('mapping_panel', 'Wood Panelling'), ('mapping_ceiling', 'Popcorn Ceiling'),
          ('mapping_lino', 'Kitchen Linoleum'), ('mapping_skirt', 'Vinyl Skirting'), ('mapping_carpet_front', 'Front Room Carpet'),
          ('mapping_carpet_boys', 'Boys\' Room Carpet'), ('mapping_carpet_bed', 'Bedroom Carpet'),
          ('mapping_shingles', 'Asphalt Shingles'), ('mapping_shingle_slab', 'Asphalt Shingle Slab'),
          ('mapping_tunnel', 'Tunnel Floor'), ('mapping_cistern', 'Cistern Brick')]


def textures():
    out = {'mapping_siding': siding(3843), 'mapping_panel': panel(3831), 'mapping_ceiling': popcorn(3832), 'mapping_lino': lino(3833), 'mapping_skirt': skirt(3834),
           'mapping_shingles': shingles(3838), 'mapping_soffit': soffit(3839), 'mapping_shingle_edge': shingle_edge(3840),
           'mapping_tunnel': tunnel(3841), 'mapping_cistern': cistern(3842)}
    for i, (name, base) in enumerate(CARPETS.items()):
        out[name] = carpet(3835 + i, base)
    return out


def cube(name):
    return {'parent': 'minecraft:block/cube_all', 'textures': {'all': P + name}}


def nth(name, v):
    return name + f'_{v}' if v else name


def files():
    out = {}
    for name in ['mapping_panel', 'mapping_ceiling', 'mapping_skirt', 'mapping_shingles', 'mapping_cistern', 'mapping_lino', 'mapping_tunnel'] + list(CARPETS):
        out[f'models/block/room_shell_{name}.json'] = cube(name)
        out[f'blockstates/room_shell_{name}.json'] = {'variants': {'': {'model': NS + f'block/room_shell_{name}'}}}
    return out


def more_looks(images, data):
    """0.4.840 (docs/TILES_0_4_840.md): what marks a surface has are on further pictures of it that turn up here and there. What is mere grain is laid in all
    four turns; what has a line, a groove or a course in it never is, for then they would not meet."""
    further = lambda name, plain, marked: looks.looks(images, data, f'room_shell_{name}', f'block/room_shell/{name}', plain, marked, key=lambda p: p.rsplit('/', 1)[1])
    further('mapping_panel', 9, [(panel(3831, v), 1) for v in range(1, len(KNOTS) + 1)])
    further('mapping_lino', 12, [(lino(3833, v), 1) for v in range(1, len(WORN) + 1)])
    further('mapping_skirt', 1, [(skirt(3834, v), 1) for v in range(1, len(tile_marks.SPLASHED))])
    further('mapping_shingles', 1, [(shingles(3838, v), 1) for v in range(1, len(TABS))])
    further('mapping_tunnel', 1, [(tunnel(3841, v), 1) for v in range(1, len(WANDER))])
    further('mapping_cistern', 9, [(cistern(3842, v), 1) for v in range(1, len(BLOOM) + 1)])
    looks.turned(data, 'room_shell_mapping_ceiling', *(f'room_shell_{name}' for name in CARPETS))
    # The outer wall: the house's siding on the side it faces, the panelling within; no look of it has a mark on both.
    wall = NS + 'block/room_shell_mapping_wall'
    faces = {'north': '#out', 'south': '#in', 'east': '#out', 'west': '#out', 'up': '#out', 'down': '#out'}
    images.update({nth('mapping_siding', v): siding(3843, v) for v in range(1, len(SEAMS) + 1)})
    sides = [(0, 0)] + [(0, v) for v in range(1, len(KNOTS) + 1)] + [(v, 0) for v in range(1, len(SEAMS) + 1)]
    for v, (out, within) in enumerate(sides):
        data[f"models/block/room_shell_{nth('mapping_wall', v)}.json"] = {
            'parent': 'minecraft:block/block',
            'textures': {'particle': P + 'mapping_siding', 'out': P + nth('mapping_siding', out), 'in': P + nth('mapping_panel', within)},
            'elements': [{'from': [0, 0, 0], 'to': [16, 16, 16], 'faces': {f: {'texture': t, 'cullface': f} for f, t in faces.items()}}]}
    data['blockstates/room_shell_mapping_wall.json'] = {'variants': {
        f'facing={f}': [dict({'model': nth(wall, v)}, **({'y': y} if y else {}), weight=1 if v else 9) for v in range(len(sides))]
        for f, y in {'north': 0, 'east': 90, 'south': 180, 'west': 270}.items()}}
    slab = NS + 'block/room_shell_mapping_shingle_slab'
    for v in range(len(TABS)):
        tex = {'bottom': P + 'mapping_soffit', 'top': P + nth('mapping_shingles', v), 'side': P + 'mapping_shingle_edge'}
        data[f"models/block/room_shell_{nth('mapping_shingle_slab', v)}.json"] = {'parent': 'minecraft:block/slab', 'textures': tex}
        data[f"models/block/room_shell_{nth('mapping_shingle_slab_top', v)}.json"] = {'parent': 'minecraft:block/slab_top', 'textures': tex}
    data['blockstates/room_shell_mapping_shingle_slab.json'] = {'variants': {
        f'type={kind}': [{'model': nth(model, v)} for v in range(len(TABS))]
        for kind, model in (('bottom', slab), ('top', slab + '_top'), ('double', NS + 'block/room_shell_mapping_shingles'))}}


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
    print(('Verified' if check else 'Drew') + f' the brothers\' house: {len(images)} textures, {len(data)} models and states.')


if __name__ == '__main__':
    main()

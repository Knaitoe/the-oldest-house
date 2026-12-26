"""Goatman's trailer (0.4.382, docs/TEXTURE_PASS_TRAILER_0_4_382.md): the texture pass's ninth release.

Draws, in native Minecraft pixels from fixed seeds, the camper's own skin where it was vanilla terracotta, concrete, iron and smooth
stone. Its walls are one block thick, so each wall block has two faces: ribbed aluminium outside and the camper's wood-veneer
panelling inside. The skirt course is darker sheet with a skirting board inside; the band course carries the trailer's painted
stripe; the long sides' top course is the drip rail outside and the ceiling cove inside. The corners are rounded trim; the roof is
coated sheet on top and the camper's ceiling underneath; the floor is linoleum in two tones laid as a checker. Writes the models and
block states (the walls' by facing, the roof's as a slab) and the blocks' names. --check verifies everything written.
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

METAL = '#d3d1c8'
SKIRT = '#8e8f8a'
BAND = '#3f7c76'
TRIM = '#b9bab4'
VENEER = '#8a6744'
ROOF = '#c9c8c1'
CEILING = '#d9d2bf'
LINO = '#d8cfae'
LINO_DARK = '#a98f5e'


def rgb(c):
    c = c.lstrip('#')
    return tuple(int(c[i:i + 2], 16) for i in (0, 2, 4))


def shade(c, k, a=255):
    r, g, b = rgb(c) if isinstance(c, str) else c[:3]
    return (max(0, min(255, r + k)), max(0, min(255, g + k)), max(0, min(255, b + k)), a)


def ribs(im, rnd, base, y0=0, y1=16, rivets=()):
    """Ribbed sheet across the block: a lit crest and a shadowed trough every four pixels, and any rivets in it, each with a faint streak run down from it."""
    runs = {(x, y + down) for x, y, long in rivets for down in range(1, long + 1)}
    for y in range(y0, y1):
        for x in range(16):
            row = y % 4
            k = rnd.randint(-2, 2) + (9 if row == 0 else -12 if row == 3 else 2 if row == 1 else 0) - (7 if (x, y) in runs else 0)
            im.putpixel((x, y), shade(base, k))
    for x, y, _ in rivets:
        im.putpixel((x, y), shade(base, -30))


# 0.4.840: the rivets, by look: where one is and how far its streak runs. They had stood on every rib at both edges of every block, so that each block of the
# side could be counted by its dashes. Never two in one look: at one height they are a pair of eyes.
RIVETS = ((), ((4, 5, 6),), ((9, 1, 7),), ((12, 9, 5),))


def siding_out(seed, look=0):
    """The ribbed sheet of the sides; in further looks a rivet in it."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    ribs(im, rnd, METAL, rivets=RIVETS[look])
    return im


# 0.4.840: where the paint has come off the stripe, by look, mostly from its edges inward. The chips had stood in every block at the same places, three rows of
# white dots all round.
CHIPS = (((3, 2), ('## #####', '    ### ')), ((6, 12), (' ##     ', '##### ##')), ((9, 8), (' ###', '####')))


def band_out(seed, look=0):
    """The painted stripe along the side, faded; in further looks a chip of it gone, back to the metal."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    ribs(im, rnd, METAL)
    for y in range(3, 13):
        for x in range(16):
            row = y % 4
            im.putpixel((x, y), shade(BAND, rnd.randint(-3, 3) + (8 if row == 0 else -12 if row == 3 else 0)))
    for x in range(16):
        im.putpixel((x, 2), shade(BAND, -26))
        im.putpixel((x, 13), shade(BAND, -30))
    return tile_marks.drawn(im, *CHIPS[look - 1], {'#': shade(METAL, -4)}) if look else im


def skirt_out(seed, look=0):
    """The lowest course: darker sheet under a drip edge, splashed with mud along its foot, otherwise in each look."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    ribs(im, rnd, SKIRT)
    for x in range(16):
        im.putpixel((x, 0), shade(TRIM, 14))
        im.putpixel((x, 1), shade(TRIM, -18))
    tile_marks.mud(im, rnd, look, '#5d5140')
    return im


def eave_out(seed):
    """The drip rail along the top of the long sides: a rounded rail over the last rib of siding."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    ribs(im, rnd, METAL, y0=8)
    for y in range(8):
        k = {0: 18, 1: 12, 2: 6, 3: 0, 4: -6, 5: -14, 6: -26, 7: -36}[y]
        for x in range(16):
            im.putpixel((x, y), shade(TRIM, k + rnd.randint(-2, 2)))
    for x in (3, 11):
        im.putpixel((x, 3), shade(TRIM, -40))
    return im


def corner(seed):
    """The rounded corner trim, lit down its middle, screwed every four pixels."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            k = 16 - abs(x - 7) * 4 + rnd.randint(-2, 2)
            if x in (0, 15):
                k = -30
            im.putpixel((x, y), shade(TRIM, k))
    for y in range(2, 16, 4):
        im.putpixel((7, y), shade(TRIM, -46))
    return im


# 0.4.840: the four boards of the veneer have one tone each in every course and every look, for they stand upright and run on from course to course.
BOARDS = (-5, 1, 5, -2)


def veneer(seed, foot=False, cove=False, look=0):
    """The camper's panelling: wood-grain veneer in boards four wide, a dark groove between them; a skirting board at its foot,
    or the ceiling cove at its head."""
    rnd = random.Random(seed + 40 * look)
    im = Image.new('RGBA', (16, 16))
    for x in range(16):
        for y in range(16):
            im.putpixel((x, y), shade(VENEER, BOARDS[x // 4] + rnd.randint(-2, 2) if x % 4 else -30))
    tile_marks.grain(im, rnd, 14, [x for x in range(16) if x % 4], (-7, -7, 4), (3, 7))
    if foot:
        for x in range(16):
            for y in range(12, 16):
                im.putpixel((x, y), shade(VENEER, -34 + (8 if y == 12 else 0) + rnd.randint(-2, 2)))
    if cove:
        for x in range(16):
            for y in range(4):
                im.putpixel((x, y), shade(CEILING, (-4 * y) + rnd.randint(-2, 2)))
            im.putpixel((x, 4), shade(VENEER, -24))
    return im


def edge(seed):
    """The wall seen end on: a skin of metal, the frame, the panelling."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            c = shade(METAL, 4) if y < 2 else shade(VENEER, -8) if y > 13 else shade('#9d958a', rnd.randint(-6, 6))
            im.putpixel((x, y), c)
    return im


def roof_top(seed, look=0):
    """Coated roof sheet: seams every eight pixels, dirt settled along them, a speck here and there, elsewhere in each look."""
    rnd = random.Random(seed + 40 * look)
    im = Image.new('RGBA', (16, 16))
    specks = tile_marks.strewn(rnd, 7, 4, lambda x, y: x % 8 not in (0, 1, 7))
    for y in range(16):
        for x in range(16):
            k = rnd.randint(-4, 4) - (18 if x % 8 == 0 else 6 if x % 8 in (1, 7) else 0)
            im.putpixel((x, y), shade(ROOF, k - (12 if (x, y) in specks else 0)))
    return im


def roof_side(seed):
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            k = 12 if y in (8, 9) else -22 if y in (14, 15) else rnd.randint(-3, 3)
            im.putpixel((x, y), shade(TRIM, k))
    return im


# 0.4.840: where rain has come through, by look: a pale brown patch with a darker rim. A little ring had been in every block of the ceiling.
WATER = (((2, 3), ('  --==    ', ' -....==  ', ' =......=-', '=........=', '=.......= ', ' =.....== ', '  ==..=   ', '    ==    ')),
         ((6, 8), (' ===-   ', '=....=  ', '=.....= ', '=....== ', ' -===   ')))


def ceiling(seed, look=0):
    """The camper's ceiling: vinyl-faced board between battens every eight pixels; in further looks the mark of water that has come through."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), shade(CEILING, rnd.randint(-2, 2) + (-16 if x % 8 == 0 else 0)))
    return tile_marks.drawn(im, *WATER[look - 1], {'=': -11, '-': -6, '.': -4}) if look else im


def lino(seed, base, look=0):
    """Linoleum: a mottle of small flecks, a hairline where the tile meets its neighbor. 0.4.840: the hairline is on the left and the top edge only, so the
    tile has several looks and is never laid in turns; and the flecks lie evenly, as many and as dark as before."""
    rnd = random.Random(seed + 40 * look)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), shade(base, rnd.randint(-3, 3) - (8 if x == 0 or y == 0 else 0)))
    for i, (x, y) in enumerate(tile_marks.strewn(rnd, 30, 2)):
        im.putpixel((x, y), shade(im.getpixel((x, y)), -14 if i % 5 < 3 else 11))
    return im


WALLS = [('trailer_siding', 'Trailer Siding', 'trailer_panel'), ('trailer_band', 'Trailer Stripe', 'trailer_panel'),
         ('trailer_skirt', 'Trailer Skirt', 'trailer_panel_foot'), ('trailer_eave', 'Trailer Drip Rail', 'trailer_panel_cove')]
BLOCKS = WALLS + [('trailer_corner', 'Trailer Corner Trim', None), ('trailer_roof', 'Trailer Roof', None),
                  ('trailer_lino', 'Camper Linoleum', None), ('trailer_lino_dark', 'Camper Linoleum Tile', None)]


def textures():
    return {
        'trailer_siding': siding_out(3821), 'trailer_siding_streaked': siding_out(3822, 1), 'trailer_band': band_out(3823),
        'trailer_skirt': skirt_out(3824), 'trailer_eave': eave_out(3825), 'trailer_corner': corner(3826),
        'trailer_panel': veneer(3827), 'trailer_panel_foot': veneer(3828, foot=True), 'trailer_panel_cove': veneer(3829, cove=True),
        'trailer_edge': edge(3830), 'trailer_roof': roof_top(3831), 'trailer_roof_side': roof_side(3832),
        'trailer_ceiling': ceiling(3833), 'trailer_lino': lino(3834, LINO), 'trailer_lino_dark': lino(3835, LINO_DARK),
    }


def wall_model(outside, inside):
    """North is the outside: a facing of north, east, south or west turns it to face away from the trailer."""
    faces = {'north': '#out', 'south': '#in', 'east': '#out', 'west': '#out', 'up': '#edge', 'down': '#edge'}
    return {'parent': 'minecraft:block/block', 'textures': {'particle': P + outside, 'out': P + outside, 'in': P + inside,
                                                            'edge': P + 'trailer_edge'},
            'elements': [{'from': [0, 0, 0], 'to': [16, 16, 16],
                          'faces': {f: {'texture': t, 'cullface': f} for f, t in faces.items()}}]}


def cube(name):
    return {'parent': 'minecraft:block/cube_all', 'textures': {'all': P + name}}


def nth(name, v):
    return name + f'_{v}' if v else name


# 0.4.840 (docs/TILES_0_4_840.md): the looks of a wall under each of its facings: what its model's name ends in, the picture outside, the one inside, and how
# often it comes. About one stretch of siding in five has a rivet with a streak under it, and one block of the painted stripe in five is chipped.
LOOKS = {
    'trailer_siding': [('', 'trailer_siding', 'trailer_panel', 4), ('_1', 'trailer_siding', 'trailer_panel_1', 4), ('_2', 'trailer_siding', 'trailer_panel_2', 4),
                       ('_streaked', 'trailer_siding_streaked', 'trailer_panel', 1), ('_streaked_1', 'trailer_siding_streaked_1', 'trailer_panel_1', 1),
                       ('_streaked_2', 'trailer_siding_streaked_2', 'trailer_panel_2', 1)],
    'trailer_band': [('', 'trailer_band', 'trailer_panel', 4), ('_1', 'trailer_band_1', 'trailer_panel_1', 1), ('_2', 'trailer_band_2', 'trailer_panel_2', 1),
                     ('_3', 'trailer_band_3', 'trailer_panel', 1), ('_4', 'trailer_band', 'trailer_panel_1', 4), ('_5', 'trailer_band', 'trailer_panel_2', 4)],
    'trailer_skirt': [(f'_{v}' if v else '', nth('trailer_skirt', v), nth('trailer_panel_foot', v % 3), 1) for v in range(4)],
    'trailer_eave': [(f'_{v}' if v else '', 'trailer_eave', nth('trailer_panel_cove', v), 1) for v in range(3)],
}


def files():
    out = {}
    rot = {'north': 0, 'east': 90, 'south': 180, 'west': 270}
    for name, *_ in WALLS:
        model = NS + f'block/room_shell_{name}'
        for ends, outside, inside, _ in LOOKS[name]:
            out[f'models/block/room_shell_{name}{ends}.json'] = wall_model(outside, inside)
        out[f'blockstates/room_shell_{name}.json'] = {'variants': {
            f'facing={facing}': [dict({'model': model + ends}, **({'y': y} if y else {}), **({'weight': w} if w > 1 else {})) for ends, _, _, w in LOOKS[name]]
            for facing, y in rot.items()}}
    out['models/block/room_shell_trailer_corner.json'] = {'parent': 'minecraft:block/cube_column',
                                                          'textures': {'side': P + 'trailer_corner', 'end': P + 'trailer_edge'}}
    out['blockstates/room_shell_trailer_corner.json'] = {'variants': {'': {'model': NS + 'block/room_shell_trailer_corner'}}}
    # The roof's looks: its specks lie elsewhere in each, and one block in eleven has a water mark on the ceiling under it.
    roof = NS + 'block/room_shell_trailer_roof'
    under = [0] * 4 + list(range(1, len(WATER) + 1))
    for v, mark in enumerate(under):
        tex = {'bottom': P + nth('trailer_ceiling', mark), 'top': P + nth('trailer_roof', v % 4), 'side': P + 'trailer_roof_side'}
        out[f"models/block/room_shell_{nth('trailer_roof', v)}.json"] = {'parent': 'minecraft:block/slab', 'textures': tex}
        out[f"models/block/room_shell_{nth('trailer_roof_top', v)}.json"] = {'parent': 'minecraft:block/slab_top', 'textures': tex}
        out[f"models/block/room_shell_{nth('trailer_roof_double', v)}.json"] = {'parent': 'minecraft:block/cube_bottom_top', 'textures': tex}
    out['blockstates/room_shell_trailer_roof.json'] = {'variants': {
        f'type={kind}': [{'model': nth(roof + ends, v), 'weight': 1 if mark else 5} for v, mark in enumerate(under)]
        for kind, ends in (('bottom', ''), ('top', '_top'), ('double', '_double'))}}
    for name in ('trailer_lino', 'trailer_lino_dark'):
        out[f'models/block/room_shell_{name}.json'] = cube(name)
        out[f'blockstates/room_shell_{name}.json'] = {'variants': {'': {'model': NS + f'block/room_shell_{name}'}}}
    return out


def more_looks(images, data):
    """0.4.840 (docs/TILES_0_4_840.md): the linoleum's further looks, and the pictures for those of the walls and the roof."""
    for name, seed, base in (('trailer_lino', 3834, LINO), ('trailer_lino_dark', 3835, LINO_DARK)):
        looks.looks(images, data, f'room_shell_{name}', f'block/room_shell/{name}', 1, [(lino(seed, base, v), 1) for v in (1, 2, 3)], key=lambda p: p.rsplit('/', 1)[1])
    images.update({nth('trailer_siding_streaked', v): siding_out(3822, v + 1) for v in range(1, len(RIVETS) - 1)})
    images.update({nth('trailer_band', v): band_out(3823, v) for v in range(1, len(CHIPS) + 1)})
    images.update({nth('trailer_ceiling', v): ceiling(3833, v) for v in range(1, len(WATER) + 1)})
    for v in (1, 2, 3):
        images.update({nth('trailer_skirt', v): skirt_out(3824, v), nth('trailer_roof', v): roof_top(3831, v)})
    for v in (1, 2):
        images.update({nth('trailer_panel', v): veneer(3827, look=v), nth('trailer_panel_foot', v): veneer(3828, foot=True, look=v),
                       nth('trailer_panel_cove', v): veneer(3829, cove=True, look=v)})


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
    for name, title, *_ in BLOCKS:
        key = f'block.the_oldest_house.room_shell_{name}'
        if check:
            assert lang.get(key) == title, key
        else:
            lang[key] = title
    if not check:
        lang_path.write_text(flicker.dumps(lang, indent=2, ensure_ascii=False) + '\n')
    print(('Verified' if check else 'Drew') + f' Goatman\'s trailer: {len(images)} textures, {len(data)} models and states.')


if __name__ == '__main__':
    main()

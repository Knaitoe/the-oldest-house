"""The quiet and threshold halls (0.4.375, docs/TEXTURE_PASS_PAINT_0_4_375.md): the texture pass's release 2b.

Draws, in native Minecraft pixels from fixed seeds, the surfaces of the halls that test a reader rather than lead them on (the last
sconce, the watched threshold, the mirror hall, the blind stretch and the quiet hall): sheet linoleum laid in tiles and the same
worn pale down the middle, painted plaster and the same marked, a wall foot of darker paint between a rubber cove and a dado rail,
dark panelling for the quiet hall, and a ceiling of fibre tiles in a grid. Writes the models and block states, and the blocks'
names. --check verifies everything written.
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
P = NS + 'block/hall_paint/'

LINO = '#a39c8d'
LINO_SEAM = '#857e71'
PAINT = '#c6c1b0'
LOWER = '#7b8273'
RAIL = '#5b4734'
COVE = '#3b3936'
WOOD = '#4b3425'
TILE = '#d3cfc3'
GRID = '#aeaba2'


def rgb(c):
    c = c.lstrip('#')
    return tuple(int(c[i:i + 2], 16) for i in (0, 2, 4))


def shade(c, k, a=255):
    r, g, b = rgb(c) if isinstance(c, str) else c[:3]
    return (max(0, min(255, r + k)), max(0, min(255, g + k)), max(0, min(255, b + k)), a)


LINO_TONES = (-2, 0, -2, 1)


def lino(look=0, worn=False):
    """Four tiles a block, each its own tone, flecked; along the seams a faint dark line. Worn: paler, the flecks rubbed faint, and in further looks a scuff.
    0.4.840: the seams lie on the left and the top edge only, so a block that was turned had none on one side and two on another. They lie at the same pixels
    in every look now, and only the flecks are strewn anew."""
    rnd = random.Random(375 + 20 * look + worn)
    im = Image.new('RGBA', (16, 16))
    seam = lambda x, y: x % 8 == 0 or y % 8 == 0
    for y in range(16):
        for x in range(16):
            k = 6 if worn and seam(x, y) else 0 if seam(x, y) else LINO_TONES[y // 8 * 2 + x // 8] + (4 if worn else 0)
            im.putpixel((x, y), shade(LINO_SEAM if seam(x, y) else LINO, k + rnd.choice((0, 0, 0, -2, 2))))
    for i, (x, y) in enumerate(tile_marks.strewn(rnd, 14 if worn else 24, 2.2, lambda x, y: not seam(x, y))):
        im.putpixel((x, y), shade(im.getpixel((x, y)), (-6, 6)[i % 2] if worn else (-14, 13)[i % 2]))
    return im


SCUFFS = (((2, 10), ('  -==-', '-=-   ')),
          ((10, 2), ('  -', ' =-', '=- ', '-  ')),
          ((3, 3), ('-=-  ', ' -==-')))


def scuffed(v):
    """The worn linoleum where a heel has turned or something was dragged, each time in another place and another way."""
    at, rows = SCUFFS[v - 1]
    return tile_marks.drawn(lino(v, worn=True), at, rows, {'-': -9, '=': -17})


def paint(seed):
    """Plaster under several coats of flat paint: barely any grain, a roller's faint stripes, evenly spaced (0.4.840: one that was stronger than the rest
    had drawn an upright line in every block of the wall)."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    stripes = (0, 1, 0, -1) * 4
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), shade(PAINT, stripes[x] + rnd.randint(-2, 2)))
    return im


# 0.4.840: the one mark had stood at the same spot in every marked block, and from across a hall it was a flight of dark birds. # is the older, darker coat
# where a chip of paint has come away, + the edge the paint has left standing, - and = a rub from something carried past.
MARKS = (((4, 9), (' ++  ', '+### ', '####', ' ## ')),
         ((2, 3), ('  -==-', '-=-   ')),
         ((9, 3), (' ++  ', '+##  ', ' ### ', '  ###', '   # ')),
         ((8, 7), ('--=--  ', '  --=-')),
         ((8, 11), ('+##   ', '###   ', '    # ')))


def marked(v):
    """The painted wall with one of the chips and rubs in it."""
    at, rows = MARKS[v - 1]
    return tile_marks.drawn(paint(3751), at, rows, {'#': shade(LOWER, 22), '+': shade(PAINT, 9), '-': -7, '=': -13})


# 0.4.840: the same three dark specks had been in every block along the foot of every wall.
KNOCKS = (((3, 7), (' -=-', '-==  ')),
          ((9, 5), ('- ', '=-', ' =', ' -')),
          ((5, 9), ('-==-', '   -=-')))


def dado(seed, look=0):
    """The foot of a painted wall: a dado rail of stained wood along the top, lit on its upper edge; below it the darker paint that
    takes the knocks, in further looks with one of them; and at the floor a rubber cove, lit where it curves out."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            if y < 3:
                c = shade(RAIL, rnd.randint(-2, 2) + (12 if y == 0 else -6 if y == 2 else 0))
            elif y < 13:
                c = shade(LOWER, rnd.randint(-2, 2) + (-8 if y == 3 else 0))
            else:
                c = shade(COVE, rnd.randint(-2, 2) + (10 if y == 13 else 0))
            im.putpixel((x, y), c)
    if look:
        im = tile_marks.drawn(im, *KNOCKS[look - 1], {'-': -9, '=': -18})
    return im


def panel(seed, foot=False, look=0):
    """Dark stained panelling: a frame of stiles and rails round a sunk panel, its grain running up the block, the frame lit along
    its upper edges. With a foot, a skirting board takes the bottom of the block. In further looks the panel is cut from another board, the frame the same."""
    rnd = random.Random(seed); board = random.Random(seed + 30 * look + 7)
    im = Image.new('RGBA', (16, 16))
    grain = [board.choice((-3, -1, 0, 1, 3)) for _ in range(16)]
    bottom = 11 if foot else 14
    for y in range(16):
        for x in range(16):
            frame = x < 2 or x > 13 or y < 2 or y >= bottom
            if frame:
                k = rnd.randint(-2, 2) + (8 if y == 0 or (x == 0 and y < bottom) else 0)
            else:
                k = grain[x] - 8 + rnd.randint(-1, 1)
                if x == 2 or y == 2:
                    k -= 8
                elif x == 13 or y == bottom - 1:
                    k += 6
            im.putpixel((x, y), shade(WOOD, k))
    if foot:
        for x in range(16):
            for y in range(12, 16):
                im.putpixel((x, y), shade(WOOD, rnd.randint(-2, 2) - 12 + (12 if y == 12 else 0)))
    return im


def ceiling(seed, look=0):
    """Fibre ceiling tiles in a light metal grid, four to a block, each pitted all over with the short marks the tiles are pressed with."""
    rnd = random.Random(seed + 200 * look)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), shade(TILE, rnd.randint(-2, 2)))
    # 0.4.840: a pit is one pixel or two side by side, never more: longer ones had come out as slanting strokes and as letters, the same in every fourth tile.
    for i, (x, y) in enumerate(tile_marks.strewn(rnd, 18, 2.3, lambda x, y: x % 8 and y % 8)):
        for px, py in ((x, y),) if i % 3 else ((x, y), (x + 1, y)) if i % 2 else ((x, y), (x, y + 1)):
            if px % 8 and py % 8:
                im.putpixel((px, py), shade(TILE, -16))
    for i in range(16):
        im.putpixel((i, 0), shade(GRID, 6)); im.putpixel((i, 8), shade(GRID, 6))
        im.putpixel((0, i), shade(GRID, -2)); im.putpixel((8, i), shade(GRID, -2))
    return im


BLOCKS = [
    ('lino', 'Linoleum'),
    ('lino_worn', 'Worn Linoleum'),
    ('wall', 'Painted Plaster'),
    ('wall_marked', 'Marked Plaster'),
    ('dado', 'Dado'),
    ('panel', 'Panelling'),
    ('panel_low', 'Panelling with Skirting'),
    ('ceiling', 'Ceiling Tiles'),
]


def textures():
    return {
        'lino': lino(), 'lino_worn': lino(worn=True), 'wall': paint(3751), 'wall_marked': marked(1),
        'dado': dado(3752), 'panel': panel(3753), 'panel_low': panel(3753, foot=True), 'ceiling': ceiling(3754),
    }


def files():
    out = {}
    for name, _ in BLOCKS:
        out[f'models/block/hall_paint_{name}.json'] = {'parent': 'minecraft:block/cube_all', 'textures': {'all': P + name}}
        out[f'blockstates/hall_paint_{name}.json'] = {'variants': {'': {'model': NS + f'block/hall_paint_{name}'}}}
    return out


def more_looks(images, data):
    """0.4.840 (docs/TILES_0_4_840.md): what marks a surface has are on further pictures of it that turn up now and then."""
    further = lambda name, plain, marked: looks.looks(images, data, f'hall_paint_{name}', f'block/hall_paint/{name}', plain, marked, key=lambda p: p.rsplit('/', 1)[1])
    further('lino', 1, [(lino(v), 1) for v in (1, 2, 3)])
    further('lino_worn', 9, [(scuffed(v), 1) for v in (1, 2, 3)])
    further('dado', 14, [(dado(3752, v), 1) for v in (1, 2, 3)])
    further('panel', 1, [(panel(3753, look=v), 1) for v in (1, 2)])
    further('panel_low', 1, [(panel(3753, True, v), 1) for v in (1, 2)])
    further('ceiling', 1, [(ceiling(3754, v), 1) for v in (1, 2, 3)])
    # About one block of plaster in nine is a marked one. Of those, four in nine show nothing but the plaster, so that a mark is something to come upon.
    further('wall_marked', 1, [(marked(v), 1) for v in range(2, len(MARKS) + 1)])
    data['blockstates/hall_paint_wall_marked.json']['variants'][''].insert(0, {'model': NS + 'block/hall_paint_wall', 'weight': 4})


def main():
    check = argparse.ArgumentParser()
    check.add_argument('--check', action='store_true')
    check = check.parse_args().check
    images, data = textures(), files()
    more_looks(images, data)
    for key, im in images.items():
        path = A / 'textures/block/hall_paint' / f'{key}.png'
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
        key = f'block.the_oldest_house.hall_paint_{name}'
        if check:
            assert lang.get(key) == title, key
        else:
            lang[key] = title
    if not check:
        lang_path.write_text(json.dumps(lang, indent=2, ensure_ascii=False) + '\n')
    print(('Verified' if check else 'Drew') + f' the painted halls: {len(images)} textures, {len(data)} models and states.')


if __name__ == '__main__':
    main()

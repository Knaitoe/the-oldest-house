"""The service lift, the turning landings and the twin lifts (0.4.378, docs/TEXTURE_PASS_PUZZLES_0_4_378.md): the texture pass's
second interior release.

Draws, in native Minecraft pixels from fixed seeds, the three older puzzle rooms' own shells: limewashed plaster (plain, here and there
cracked or flaked), scrubbed deal floorboards, beaded boarding for ceilings and counters, sooty
brick for the lift shaft, the stairwell's damp coursed stone and its flags with moss in the joints, old dark landing boards, the
worn tread of the landing stair, and the twin lifts' lobby brick. Writes the models and block states (the stair's in full, every
facing, half and shape), and the blocks' names. --check verifies everything written.
"""
from pathlib import Path
import argparse
import json
import looks
import random
from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
A = ROOT / 'src/main/resources/assets/the_oldest_house'
NS = 'the_oldest_house:'
P = NS + 'block/puzzle_shell/'

LIME = '#d5cfc0'
DEAL = '#b9a37f'
SPRUCE = '#86684a'
SOOT_BRICK = '#5f463b'
SOOT_MORTAR = '#38312e'
CISTERN = '#6d7169'
CISTERN_JOINT = '#3d413b'
MOSS = '#4f6a36'
DARK = '#4a3425'
LOBBY = '#87503d'
LOBBY_MORTAR = '#b4ab98'
UNDERCOAT = '#b9b2a1'

# Where the lime has come off (o), and where water comes through the stairwell's stone: L and l lime, strong and faint, d and e damp, dark and drying.
FLAKES = (((4, 6), ('..oo...', '.ooooo.', 'oooooo.', '.oooo..', '...o...')),
          ((8, 3), ('.oo..', 'oooo.', '.oooo', '..oo.')))
SEEPS = (((0, 0), ()),
         ((8, 8), ('.L...', '.Ll..', '.lL..', '..l..', '..l..')),
         ((2, 0), ('eddddde..', '.eddddde.', '..edd.de.', '...de..e.', '...e.....')),
         ((6, 8), ('.edddddde', '..edddde.', '..edde...', '...de....')))


def rgb(c):
    c = c.lstrip('#')
    return tuple(int(c[i:i + 2], 16) for i in (0, 2, 4))


def shade(c, k, a=255):
    r, g, b = rgb(c) if isinstance(c, str) else c[:3]
    return (max(0, min(255, r + k)), max(0, min(255, g + k)), max(0, min(255, b + k)), a)


def plaster(seed, look=0):
    """Limewash over plaster, a fine grain. Further looks (0.4.840, there had been one crack and one flake, the same wherever they
    came): a hairline crack running down, or a place where the lime has come off the coat below, its edge lit above."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), shade(LIME, rnd.randint(-2, 2)))
    if look in (1, 2, 3):
        at, run, steps = {1: ((6, 2), (1, 1), 11), 2: ((10, 5), (-1, 1), 8), 3: ((4, 7), (0, 1), 7)}[look]
        return looks.crack(im, at, run, steps, seed + look, -27)
    if look:
        (x0, y0), rows = FLAKES[look - 4]
        gone = {(x0 + u, y0 + v) for v, row in enumerate(rows) for u, c in enumerate(row) if c != '.'}
        for x, y in gone:
            im.putpixel((x, y), shade(UNDERCOAT, rnd.randint(-3, 3) - (7 if (x, y - 1) not in gone else 0)))
            if (x, y + 1) not in gone:
                im.putpixel((x, y + 1), shade(LIME, 9))
    return im


def boards(seed, base, worn=False, ends=()):
    """Floorboards, four a block running north to south, scrubbed pale along the grain. Worn (the landing stair's tread): the middle of the tread rubbed paler
    where every foot has gone. 0.4.840: every board had ended once in every block, at the same four places, and the joints and their nails made rows. The
    boards run on from block to block now; in further looks one ends there (`ends`: which board, and where), a nail in either end of the joint."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    tone = [rnd.randint(-4, 4) for _ in range(4)]
    grain = [[rnd.randint(-3, 3) for _ in range(16)] for _ in range(4)]
    for x in range(16):
        b, col = x // 4, x % 4
        for y in range(16):
            k = tone[b] + grain[b][y] // 2 + rnd.randint(-1, 1) + (-12 if col == 3 else 4 if col == 0 else 0)
            if worn:
                d = abs(x - 7.5) / 7.5 + abs(y - 7.5) / 9
                k += max(0, int(14 * (1 - d)))
            im.putpixel((x, y), shade(base, k))
    for b, y in ends:
        for x in range(b * 4, b * 4 + 3):
            looks.tint(im, x, y, -14, 1)
        # A nail to each board end, set off the line of the other.
        looks.tint(im, b * 4 + 1, y - 2, -14, .7); looks.tint(im, b * 4 + 2, y + 2, -14, .7)
    return im


def boarding(seed):
    """Beaded tongue-and-groove: narrow boards, a bead run down each joint, lit on one side and shadowed on the other."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    tone = [rnd.randint(-4, 4) for _ in range(4)]
    for x in range(16):
        b, col = x // 4, x % 4
        for y in range(16):
            k = tone[b] + rnd.randint(-2, 2) + (y * 7 + b * 5) % 9 // 4
            k += -14 if col == 0 else 8 if col == 1 else 0
            im.putpixel((x, y), shade(SPRUCE, k))
    return im


def brick(seed, base, mortar, courses=4, length=8, soot=False):
    """Brick in stretcher bond: four courses a block, two bricks to a course and the courses staggered. Sooty: darker towards
    the top, where the smoke and the rope's grease went up the shaft."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    h = 16 // courses
    tones = {}
    for y in range(16):
        course = y // h
        for x in range(16):
            n = ((x + (length // 2) * (course % 2)) // length) % (16 // length)
            key = (course, n)
            if key not in tones:
                tones[key] = rnd.randint(-8, 8)
            k = tones[key] + rnd.randint(-2, 2) + (4 if y % h == 0 else 0)
            if soot:
                k -= (15 - y) // 3
            joint = y % h == h - 1 or (x + (length // 2) * (course % 2)) % length == 0
            im.putpixel((x, y), shade(mortar, rnd.randint(-3, 3) - ((15 - y) // 4 if soot else 0)) if joint else shade(base, k))
    return im


def cistern(seed, look=0):
    """The stairwell's coursed stone: two courses of uneven blocks, the joints wide and dark. 0.4.840: the damp and the streak of lime had been in every block,
    and made rows of white strokes. They are in further looks now: 1 lime washed out of an upright joint, 2 and 3 damp under a level one."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    cuts = [rnd.randrange(4, 8), rnd.randrange(9, 13)]
    tones = [rnd.randint(-6, 6) for _ in range(4)]
    for y in range(16):
        course = y // 8
        for x in range(16):
            # The one upright joint of a course leaves one stone, which goes on into the next block: it has one tone.
            k = tones[course * 2] + rnd.randint(-3, 3) + (5 if y % 8 == 0 else -3 if y % 8 == 6 else 0)
            im.putpixel((x, y), shade(CISTERN, k))
    for x in range(16):
        im.putpixel((x, 7), shade(CISTERN_JOINT, rnd.randint(-2, 2)))
        im.putpixel((x, 15), shade(CISTERN_JOINT, rnd.randint(-2, 2)))
    for course in range(2):
        for y in range(course * 8, course * 8 + 7):
            im.putpixel((cuts[course], y), shade(CISTERN_JOINT, rnd.randint(-2, 2)))
    (x0, y0), rows = SEEPS[look]
    for v, row in enumerate(rows):
        for u, c in enumerate(row):
            if c != '.':
                looks.tint(im, x0 + u, y0 + v, {'d': -13, 'e': -7}.get(c, '#a9a99c'), {'L': .75, 'l': .4}.get(c, 1))
    return im


# 0.4.840 (docs/TILES_0_4_840.md): the moss in the joints of the flags had been a row of green and dark dots, the same in every block, and the flags were laid
# turned about, so that one joint met a second beside it and another met none. The joints lie at the same edges everywhere now and are plain; in each further
# look the moss has filled one stretch of them (m, and f where it thins out) and grown out over the stone's edge in a place or two (u).
MOSSES = (((0, 0), ()),
          ((1, 7), ('....u...', 'fmmmmmmf', '..uu....', '..u.....')),
          ((7, 1), ('.f..', '.mu.', '.m..', '.m..', 'umu.', '.mu.', '.m..')),
          ((8, 0), ('fmmmmmf', '..u.uu.')),
          ((0, 9), ('m..', 'mu.', 'm..', 'muu', 'mu.', 'f..')),
          ((8, 6), ('.....u.', '.u..uu.', 'fmmmmmf')))


def flags(seed, look=0):
    """The cistern floor: flags in a grid, worn smooth, moss grown into the joints."""
    rnd = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    tones = [rnd.randint(-6, 6) for _ in range(4)]
    for y in range(16):
        for x in range(16):
            k = tones[(y // 8) * 2 + x // 8] + rnd.randint(-3, 3)
            im.putpixel((x, y), shade(CISTERN, k - 4))
    for i in range(16):
        for x, y in ((i, 0), (i, 8), (0, i), (8, i)):
            im.putpixel((x, y), shade(CISTERN_JOINT, rnd.randint(-2, 2)))
            looks.tint(im, x, y, MOSS, .3)
    (x0, y0), rows = MOSSES[look]
    for v, row in enumerate(rows):
        for u, c in enumerate(row):
            if c != '.':
                looks.tint(im, x0 + u, y0 + v, shade(MOSS, rnd.choice((-4, 0, 6))), {'m': 1, 'f': .6, 'u': .7}[c])
    return im


BLOCKS = [
    ('plaster', 'Limewashed Plaster'),
    ('boards', 'Scrubbed Boards'),
    ('boarding', 'Beaded Boarding'),
    ('shaft', 'Shaft Brick'),
    ('cistern', 'Cistern Stone'),
    ('cistern_floor', 'Cistern Flags'),
    ('landing', 'Landing Boards'),
    ('stair', 'Landing Stair'),
    ('lobby', 'Lobby Brick'),
]


def textures():
    out = {
        'boards': boards(3781, DEAL), 'boarding': boarding(3782), 'shaft': brick(3783, SOOT_BRICK, SOOT_MORTAR, soot=True),
        'plaster': plaster(3780), 'cistern': cistern(3784), 'cistern_floor': flags(3785), 'landing': boards(3786, DARK), 'stair': boards(3786, DARK, worn=True),
        'lobby': brick(3787, LOBBY, LOBBY_MORTAR),
    }
    return out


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


def files():
    out = {}
    for name, _ in BLOCKS:
        model = NS + f'block/puzzle_shell_{name}'
        if name == 'stair':
            tex = {'bottom': P + 'landing', 'top': P + 'stair', 'side': P + 'landing'}
            out[f'models/block/puzzle_shell_{name}.json'] = {'parent': 'minecraft:block/stairs', 'textures': tex}
            out[f'models/block/puzzle_shell_{name}_inner.json'] = {'parent': 'minecraft:block/inner_stairs', 'textures': tex}
            out[f'models/block/puzzle_shell_{name}_outer.json'] = {'parent': 'minecraft:block/outer_stairs', 'textures': tex}
            out[f'blockstates/puzzle_shell_{name}.json'] = {'variants': stair_states(model)}
            continue
        out[f'models/block/puzzle_shell_{name}.json'] = {'parent': 'minecraft:block/cube_all', 'textures': {'all': P + name}}
        out[f'blockstates/puzzle_shell_{name}.json'] = {'variants': {'': {'model': model}}}
    return out


def main():
    check = argparse.ArgumentParser()
    check.add_argument('--check', action='store_true')
    check = check.parse_args().check
    images, data = textures(), files()
    laid = lambda name, plain, more: looks.looks(images, data, f'puzzle_shell_{name}', f'block/puzzle_shell/{name}', plain, more, key=lambda p: p.rsplit('/', 1)[1])
    laid('boards', 7, [(boards(3781, DEAL, ends=ends), 1) for ends in (((1, 5),), ((3, 11),), ((0, 9), (2, 3)))])
    laid('landing', 7, [(boards(3786, DARK, ends=ends), 1) for ends in (((2, 6),), ((0, 12),), ((1, 3), (3, 9)))])
    laid('plaster', 24, [(plaster(3780, v), 1) for v in range(1, 6)])
    laid('cistern', 18, [(cistern(3784, v), 1) for v in range(1, len(SEEPS))])
    laid('cistern_floor', 5, [(flags(3785, v), 1) for v in range(1, len(MOSSES))])
    for key, im in images.items():
        path = A / 'textures/block/puzzle_shell' / f'{key}.png'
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
        key = f'block.the_oldest_house.puzzle_shell_{name}'
        if check:
            assert lang.get(key) == title, key
        else:
            lang[key] = title
    if not check:
        lang_path.write_text(json.dumps(lang, indent=2, ensure_ascii=False) + '\n')
    print(('Verified' if check else 'Drew') + f' the puzzle rooms\' shells: {len(images)} textures, {len(data)} models and states.')


if __name__ == '__main__':
    main()

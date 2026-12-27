#!/usr/bin/env python3
"""The face the Polaroid Trail's cinema turns to the yard (0.4.839, docs/UNFINISHED_CORNERS_0_4_839.md): every picture, model and state of
polaroid_front (labyrinth/CinemaFrontBlock.java names the pieces): its two doors and the ticket window between them, let into the wall and drawn from
both sides, two poster cases, the canopy over them with its letter board, and the name standing on top of it.

It had been a bare dark box with nothing to say what it was. A pixel of a picture is a pixel of the model throughout. Run with --check to confirm the
committed files.
"""
import random
from PIL import Image
from redrawn import NS, art, flat, mix, speck, tone
from fittings import FACING_Y, Family, put

F = Family('polaroid_front', 'polaroid_front', 'CinemaFrontBlock.java', 'Movie Theater Front')
piece, picture = F.piece, F.picture
PLUM, RED, BRASS, CREAM, INK, GLASS = '#3a2a30', '#6d2a2d', '#b2935a', '#d9d2ba', '#26221f', '#20272c'


def wall():
    im = flat(16, 16, PLUM, 1, 3)
    for y in (0, 8):
        for x in range(16):
            put(im, x, y, '#2a1c22')
    return im


def brass(seed):
    rnd = random.Random(seed); im = flat(16, 16, BRASS, seed, 3)
    for _ in range(9):
        x, y = rnd.randrange(16), rnd.randrange(16)
        put(im, x, y, tone(BRASS, -30)); put(im, (x + 1) % 16, y, tone(BRASS, -18))
    return im


picture('wall', wall()); picture('brass', brass(2)); picture('frame', flat(16, 16, '#4a3a34', 3, 3)); picture('roofing', speck(flat(16, 16, '#343236', 4, 3), 5, ('#403e42', '#29272b'), .12))
S = F.sheet('faces', 128)


def b(*box, **faces):
    return F.b(*box, sheet=S, **faces)


# ------------------------------------------------------------------------------------------------ the doors
def leaf(high, inside):
    """Half a door: painted boards, a round light with a brass rim in the upper half, a kick plate at the foot; from within, the bar one leans on."""
    rnd = random.Random(20 + high + 2 * inside); im = Image.new('RGBA', (16, 16))
    for x in range(16):
        for y in range(16):
            c = tone(RED, rnd.randint(-3, 3) + (0 if x % 5 else -9))
            put(im, x, y, '#4a3a34' if x in (0, 15) else c)
    if high:
        for x in range(16):
            for y in range(16):
                d = ((x - 7.5) ** 2 + (y - 6.5) ** 2) ** .5
                if d < 4.7:
                    pane = ('#8d9a98' if inside else GLASS)
                    put(im, x, y, tone(BRASS, rnd.randint(-12, 6)) if d > 3.5 else tone(pane, 14 if x + y < 11 else 0))
        if inside:
            for x in range(2, 14):
                put(im, x, 14, '#a9adab'); put(im, x, 15, '#6e7271')
    else:
        for x in range(2, 14):
            for y in range(11, 15):
                put(im, x, y, tone(BRASS, rnd.randint(-22, 2)))
        for x, y in ((4, 12), (5, 12), (6, 13), (10, 12)):
            put(im, x, y, tone(BRASS, -40))
    return im


for high in (0, 1):
    for inside in (0, 1):
        S.put(f'leaf_{high}{inside}', leaf(high, inside))


def booth(high, inside):
    """The ticket window: fluted panels under the sill; over it the glass, its blind down, and the arch one's money goes through."""
    rnd = random.Random(40 + high + 2 * inside); im = Image.new('RGBA', (16, 16))
    for x in range(16):
        for y in range(16):
            if not high:
                c = tone(CREAM if x // 4 % 2 == 0 else RED, (-16 if x % 4 == 3 else 4 if x % 4 == 0 else 0) + rnd.randint(-3, 3))
                c = tone(BRASS, -20) if y == 15 else c
            else:
                c = tone('#c3b48c', (-8 if y % 4 == 3 else 0) + rnd.randint(-3, 3)) if y < 11 else GLASS
            put(im, x, y, '#4a3a34' if x in (0, 15) else c)
    if high:
        for x in range(1, 15):
            put(im, x, 10, tone('#c3b48c', -34))
        put(im, 7, 11, CREAM); put(im, 7, 12, BRASS)
        if not inside:
            for x in range(4, 12):
                for y in range(12, 16):
                    if (x - 7.5) ** 2 + (y - 16) ** 2 < 14:
                        put(im, x, y, '#0d1012')
            for x, y in ((4, 14), (4, 15), (11, 14), (11, 15), (5, 13), (10, 13), (6, 12), (9, 12)):
                put(im, x, y, tone(BRASS, -6))
    return im


for high in (0, 1):
    for inside in (0, 1):
        S.put(f'booth_{high}{inside}', booth(high, inside))

# ------------------------------------------------------------------------------------------------ the poster cases
SMALL = {'T': ('###', '.#.', '.#.', '.#.', '.#.'), 'A': ('.#.', '#.#', '###', '#.#', '#.#'), 'G': ('.##', '#..', '#.#', '#.#', '.##')}


def poster(empty):
    """A case two cells high behind glass. One holds a sheet: a yellow balloon over somebody standing with their back to us. The other, its pins and a corner of the last one."""
    rnd = random.Random(60 + empty); im = Image.new('RGBA', (16, 32))
    for x in range(16):
        for y in range(32):
            edge = x in (0, 15) or y in (0, 31); rim = x in (1, 14) or y in (1, 30)
            ground = tone('#6b5a44', rnd.randint(-5, 5)) if empty else mix('#18263a', '#3a4a5c', max(0, min(1, (y - 2) / 26)))
            put(im, x, y, tone(BRASS, rnd.randint(-10, 6)) if edge else tone(BRASS, -52) if rim else ground)
    if empty:
        for x, y in ((3, 3), (12, 3), (3, 28), (12, 28)):
            put(im, x, y, '#c9c6bc')
        for x, y in ((3, 2), (4, 2), (5, 2), (2, 2), (2, 3), (2, 4), (4, 3), (3, 4), (6, 2), (2, 5)):
            put(im, x, y, '#d8d0b8' if (x, y) != (3, 3) else '#c9c6bc')
    else:
        for x in range(16):
            for y in range(32):
                if ((x - 8.5) / 2.9) ** 2 + ((y - 12) / 3.6) ** 2 < 1:
                    put(im, x, y, tone('#d9b23a', 26 if x + y < 19 else -14 if x + y > 22 else 0))
        for x, y in ((8, 16), (8, 17), (8, 18), (7, 19), (7, 20), (6, 21)):
            put(im, x, y, '#cfc7b0')
        for y, (x0, x1) in {19: (4, 5), 20: (4, 5), 21: (3, 6), 22: (3, 6), 23: (3, 6), 24: (3, 6), 25: (4, 5), 26: (4, 5), 27: (4, 5)}.items():
            for x in range(x0, x1 + 1):
                put(im, x, y, '#10151c')
        for i, c in enumerate('TAG'):
            for dy, row in enumerate(SMALL[c]):
                for dx, on in enumerate(row):
                    if on == '#':
                        put(im, 2 + i * 4 + dx, 2 + dy, '#e2dac2')
    # The glass: a reflection across the upper corner.
    for x, y in ((11, 4), (12, 3), (10, 5), (12, 5), (11, 6)):
        r, g, bl, a = im.getpixel((x, y)); put(im, x, y, tone('#%02x%02x%02x' % (r, g, bl), 22))
    return im


for name, empty in (('tag', 0), ('empty', 1)):
    whole = poster(empty); S.put(name + '_high', whole.crop((0, 0, 16, 16))); S.put(name + '_low', whole.crop((0, 16, 16, 32)))

# ------------------------------------------------------------------------------------------------ the canopy, its letter board, and the name
under = flat(16, 16, '#8c8168', 70, 3)
for y in range(16):
    for x in range(16):
        d = min(((x - cx) ** 2 + (y - cy) ** 2) ** .5 for cx in (3.5, 11.5) for cy in (3.5, 11.5))
        if d < 2.3:
            put(under, x, y, '#c8c0a4' if d < 1.2 else '#5d543f')
S.put('soffit', under)
FIVE = {'T': '##### ..#.. ..#.. ..#.. ..#..', 'O': '.###. #...# #...# #...# .###.', 'N': '#...# ##..# #.#.# #..## #...#', 'I': '.###. ..#.. ..#.. ..#.. .###.', 'G': '.#### #.... #.### #...# .####',
        'H': '#...# #...# ##### #...# #...#', '8': '.###. #...# .###. #...# .###.', '0': '.###. #...# #...# #...# .###.', 'L': '#.... #.... #.... #.... #####', 'A': '.###. #...# ##### #...# #...#',
        'E': '##### #.... ####. #.... #####', 'C': '.#### #.... #.... #.... .####', 'M': '#...# ##.## #.#.# #...# #...#', 'R': '####. #...# ####. #..#. #...#', 'S': '.#### #.... .###. ....# ####.', ' ': '..... ..... ..... ..... .....'}


def board():
    """Two lines of black letters slid into the rails of a milk-glass board, seven cells long; one of them has slipped."""
    rnd = random.Random(80); im = Image.new('RGBA', (112, 16))
    for x in range(112):
        for y in range(16):
            edge = y in (0, 15) or x in (0, 111)
            put(im, x, y, tone(BRASS, rnd.randint(-16, 4)) if edge else tone(CREAM, (-26 if y in (1, 8, 14) else 0) + rnd.randint(-3, 3) - (10 if x % 28 == 0 else 0)))
    for text, top, slipped in (('TONIGHT 8 00', 2, None), ('NO LATECOMERS', 9, 8)):
        left = (112 - (len(text) * 6 - 1)) // 2
        for i, c in enumerate(text):
            for dy, row in enumerate(FIVE[c].split()):
                for dx, on in enumerate(row):
                    if on == '#' and top + dy + (1 if i == slipped else 0) < 15:
                        put(im, left + i * 6 + dx, top + dy + (1 if i == slipped else 0), INK)
    return im


BIG = {'O': '.#######. ######### ###...### ###...### ###...### ###...### ###...### ###...### ###...### ###...### ######### .#######.',
       'R': '########. ######### ###...### ###...### ###...### ######### ########. ###.###.. ###..###. ###..###. ###...### ###...###',
       'P': '########. ######### ###...### ###...### ###...### ######### ########. ###...... ###...... ###...... ###...... ###......',
       'H': '###...### ###...### ###...### ###...### ###...### ######### ######### ###...### ###...### ###...### ###...### ###...###',
       'E': '######### ######### ###...... ###...... ###...... #######.. #######.. ###...... ###...... ###...... ######### #########',
       'U': '###...### ###...### ###...### ###...### ###...### ###...### ###...### ###...### ###...### ###...### ######### .#######.',
       'M': '##.....## ###...### ####.#### ######### ##.###.## ##..#..## ##.....## ##.....## ##.....## ##.....## ##.....## ##.....##'}


def lettering():
    """ORPHEUM, each letter as high as somebody's arm is long, on a rail; the paint gone from their feet."""
    rnd = random.Random(90); im = Image.new('RGBA', (80, 16), (0, 0, 0, 0))
    for i, c in enumerate('ORPHEUM'):
        for dy, row in enumerate(BIG[c].split()):
            for dx, on in enumerate(row):
                if on == '#':
                    x, y = 2 + i * 11 + dx, 3 + dy
                    c0 = tone('#e4dabb', rnd.randint(-4, 4) - (16 if dy == 0 else 0))
                    if dy > 8 and rnd.random() < .16:
                        c0 = '#8d5f45'
                    put(im, x, y, c0)
    return im


strip, name = board(), lettering()
for i, k in enumerate('abcdefg'):
    S.put('board_' + k, strip.crop((i * 16, 0, i * 16 + 16, 16)))
for i, k in enumerate('abcde'):
    cell = name.crop((i * 16, 0, i * 16 + 16, 16)); S.put('name_' + k, cell); S.put('back_' + k, cell.transpose(Image.FLIP_LEFT_RIGHT))


# ------------------------------------------------------------------------------------------------ the pieces, looking north
def recess(high, deep):
    """What stands round an opening sunk into the wall: a jamb either side, and the sill or the head."""
    return [b(0, 0, 0, 1, 16, deep, 'frame'), b(15, 0, 0, 16, 16, deep, 'frame'), b(1, 15, 0, 15, 16, deep, 'frame') if high else b(1, 0, 0, 15, 1, deep, 'brass')]


@piece('door')
def door():
    return 'faces', recess(0, 3) + [b(0, 0, 3, 16, 16, 16, 'wall', north='@leaf_00', south='@leaf_01'), b(11, 8, 1.5, 12, 16, 2.5, 'brass'), b(11, 8, 2.5, 12, 9, 3, 'brass')]


@piece('door_top')
def door_top():
    return 'faces', recess(1, 3) + [b(0, 0, 3, 16, 16, 16, 'wall', north='@leaf_10', south='@leaf_11'), b(11, 0, 1.5, 12, 3, 2.5, 'brass'), b(11, 2, 2.5, 12, 3, 3, 'brass')]


@piece('booth')
def booth_low():
    return 'faces', [b(0, 0, 0, 16, 14, 16, 'wall', north='@booth_00', south='@booth_01'), b(0, 14, -3, 16, 16, 16, 'brass')]


@piece('booth_top')
def booth_high():
    return 'faces', recess(1, 3) + [b(0, 0, 3, 16, 16, 16, 'wall', north='@booth_10', south='@booth_11')]


for kind, sheet_name in (('case', 'tag_low'), ('case_top', 'tag_high'), ('empty_case', 'empty_low'), ('empty_case_top', 'empty_high')):
    @piece(kind)
    def case(face=sheet_name):
        return 'faces', [b(0, 0, 14, 16, 16, 16, 'brass', north='@' + face)]


@piece('canopy')
def canopy():
    return 'faces', [b(0, 0, 0, 16, 16, 16, 'brass', down='@soffit', up='roofing', north='wall', south='wall', east='wall', west='wall')]


for k in 'abcdefg':
    @piece('board_' + k)
    def lettered(face='@board_' + k):
        return 'faces', [b(0, 0, 0, 16, 16, 16, 'wall', north=face, down='@soffit', up='roofing', east='wall', west='wall')]
for k in 'abcde':
    @piece('name_' + k)
    def standing(k=k):
        return 'faces', [b(0, 0, 7.5, 16, 16, 8.5, only=('north', 'south'), north='@name_' + k, south='@back_' + k), b(0, 0, 7, 16, 1, 9, 'brass'), b(7, 1, 8.5, 9, 9, 9.5, 'frame')]


def states(kinds, models):
    variants, shown = {}, set()
    for kind in kinds:
        if kind in models:
            shown.add(kind)
            for facing, y in FACING_Y.items():
                variants[f'facing={facing},kind={kind}'] = {'model': NS + F.home + kind, **({'y': y} if y else {})}
    return variants, shown


if __name__ == '__main__':
    F.write(__doc__, "the cinema's front", states)

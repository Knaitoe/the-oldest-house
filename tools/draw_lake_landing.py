#!/usr/bin/env python3
"""The Lake House's two lakes and what stands at them (0.4.830, docs/LAKE_HOUSE_0_4_830.md): every picture, model and state of

- lake_landing: what lies about on the raft, in the boathouse and on the shore beside it (labyrinth/LakeLandingBlock.java names the pieces);
- lake_house_raft: the raft's deck of peeled logs, lashed over cross-poles;
- lake_reed: the cattails, four clumps in three heights;
- lake_house_shingle, lake_house_ridge and lake_house_skylight: the drowned house's roof, and the windows in its slope, dark and lit.

A pixel of a picture is a pixel of the model throughout. Run with --check to confirm the committed files.
"""
import json
import math
import random
from PIL import Image
from redrawn import NS, art, flat, mix, speck, tone
from draw_cold_room_art import rgb, shade
from fittings import stair_states, FACING_Y, Family, grain, linen, put

F = Family('lake_landing', 'lake_landing', 'LakeLandingBlock.java', 'Boathouse gear')
b, piece, picture = F.b, F.piece, F.picture

# ------------------------------------------------------------------------------------------------ materials
PEELED, SPRUCE, GREEN, ROPE, TIN, IRON = '#957f61', '#6f5236', '#3f5d4a', '#b79f74', '#9aa19e', '#3c4042'
DRUM, RUST, RED, WHITE, ORANGE, YELLOW = '#2b4153', '#84492a', '#9c3b30', '#d8d4c4', '#c4662c', '#cfa93c'


def logs_top(seed):
    """Four peeled logs side by side, lengthwise down the picture: round, so light along the middle and dark where they meet."""
    rnd = random.Random(seed); im = Image.new('RGBA', (16, 16))
    for i in range(4):
        base = tone(PEELED, rnd.choice((-7, -2, 3, 8)))
        for x, k in enumerate((-16, 7, 2, -34)):
            y = 0
            while y < 16:
                run, step = rnd.randint(3, 7), rnd.randint(-5, 5)
                for v in range(y, min(16, y + run)):
                    put(im, i * 4 + x, v, shade(base, k + step + rnd.randint(-1, 1)))
                y += run
        # Checks where the wood has split as it dried, and a knot.
        y = rnd.randrange(0, 9)
        for v in range(y, y + rnd.randint(4, 7)):
            put(im, i * 4 + 2, v, tone(base, -26))
        put(im, i * 4 + 1, rnd.randrange(16), tone(base, -40))
    return im


def log_side(seed):
    """One log from the side in the top six rows, the waterline dark on it."""
    rnd = random.Random(seed); im = flat(16, 16, tone(PEELED, -22), seed, 2)
    for y, k in enumerate((2, 6, -4, -18, -34, -46)):
        for x in range(16):
            c = tone(PEELED, k + rnd.randint(-3, 3))
            put(im, x, y, mix(c, '#3c4a36', .45) if y > 3 else c)
    return im


def log_ends(seed):
    """Four sawn ends, four wide and six high."""
    rnd = random.Random(seed); im = flat(16, 16, tone(PEELED, -30), seed, 2)
    for i in range(4):
        lift = rnd.randint(-6, 6)
        rows = ('.aa.', 'abba', 'bccb', 'bcdb', 'abba', '.aa.')
        ink = {'.': tone(PEELED, -54), 'a': tone(PEELED, -28 + lift), 'b': tone(PEELED, 14 + lift), 'c': tone(PEELED, 26 + lift), 'd': tone(PEELED, -8 + lift)}
        for y, r in enumerate(rows):
            for x, c in enumerate(r):
                put(im, i * 4 + x, y, ink[c])
    return im


ROPE_INK = {'a': ROPE, 'b': tone(ROPE, -22), 'c': tone(ROPE, -46)}
picture('logs', logs_top(1)); picture('logs_wet', mixed := logs_top(2)); picture('log_side', log_side(3)); picture('log_end', log_ends(4))
for y in range(16):
    for x in range(16):
        put(mixed, x, y, mix(mixed.getpixel((x, y)), '#33402f', .5))
picture('rope', art('\n'.join(''.join('abc'[(x + y) % 3] for x in range(16)) for y in range(16)), ROPE_INK))
picture('spruce_x', grain(SPRUCE, 11, 'x')); picture('spruce_y', grain(SPRUCE, 12, 'y')); picture('spruce_end', speck(flat(16, 16, tone(SPRUCE, 18), 13, 4), 13, [tone(SPRUCE, -8)], .1))
picture('boards_x', grain(tone(SPRUCE, 22), 14, 'x', joints=4)); picture('top_x', grain('#8a6b48', 15, 'x', joints=8, spread=6))
picture('iron', speck(flat(16, 16, IRON, 16, 3), 16, ['#6e4a34', '#565c5e'], .05)); picture('tin', speck(flat(16, 16, TIN, 17, 4), 17, ['#b9bfbb', '#767d7a'], .06))


def painted(color, seed, bare, share=.05):
    """Old paint on boards: one color worn a little unevenly, bare wood where it has come off."""
    rnd = random.Random(seed); im = flat(16, 16, color, seed, 3)
    for _ in range(round(256 * share / 3)):
        x, y = rnd.randrange(15), rnd.randrange(16)
        for d in range(rnd.randint(2, 4)):
            put(im, x + d, y, tone(bare, rnd.randint(-10, 6)))
    return im


def panel(color, seed):
    """Board and batten under paint: a joint every eight pixels with a light edge."""
    im = painted(color, seed, SPRUCE, .04)
    for y in range(16):
        for x in (7, 15):
            put(im, x, y, tone(color, -30)); put(im, x - 1, y, tone(color, 12))
    return im


picture('counter', panel(GREEN, 21)); picture('paint_red', painted(RED, 22, SPRUCE, .03)); picture('hull', painted(GREEN, 23, '#b08d5e', .05))


def hull_seams():
    im = painted(GREEN, 24, '#b08d5e', .03); rnd = random.Random(24)
    for y in (4, 9, 14):
        for x in range(16):
            put(im, x, y, tone(GREEN, -20 + rnd.randint(-3, 3)))
    return im


picture('hull_side', hull_seams()); picture('hull_up', hull_seams().rotate(90)); picture('trim', grain('#7a4e2e', 25, 'x', knots=0)); picture('trim_up', grain('#7a4e2e', 27, 'y', knots=0)); picture('blade', painted('#c39c62', 26, '#a8834f', .1))


def drum():
    """The end of a steel drum's side: blue gone chalky, rust at the ribs and where it stands in the water."""
    rnd = random.Random(31); im = flat(16, 16, DRUM, 31, 4)
    for y in range(16):
        for x in (4, 5, 10, 11):
            put(im, x, y, tone(DRUM, 14 if x in (4, 10) else -20))
    for _ in range(26):
        x, y = rnd.choice((3, 4, 5, 6, 9, 10, 11, 12, 15, 0)), rnd.randrange(16)
        for d in range(rnd.randint(1, 3)):
            put(im, x, y + d, tone(RUST, rnd.randint(-10, 12)))
    return im


picture('drum', drum()); picture('drum_end', speck(flat(16, 16, tone(DRUM, -10), 32, 4), 32, [RUST, tone(RUST, 14)], .14))


def bag(color, seed):
    im = flat(16, 16, color, seed, 2)
    for x in range(16):
        for y in (3, 7, 11, 15):
            put(im, x, y, tone(color, -16))
        for y in (1, 5, 9, 13):
            put(im, x, y, tone(color, 9))
    return im


picture('bag', bag('#5c6b46', 41)); picture('pad', flat(16, 16, '#4b5560', 42, 3)); picture('pillow', linen('#cfc8b4', 43, 3))


def check():
    rnd = random.Random(44); im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            a, c = x % 6 < 3, y % 6 < 3
            im.putpixel((x, y), shade('#8c4634' if a and c else '#a86a4c' if a != c else '#c9a27c', rnd.randint(-3, 3)))
    return im


picture('flannel', check()); picture('towel', linen('#7f9aa3', 45, 6)); picture('vest', speck(linen(ORANGE, 46, 6), 46, [tone(ORANGE, 18)], .05)); picture('vest_yellow', speck(linen(YELLOW, 47, 6), 47, [tone(YELLOW, 18)], .05))
picture('web', flat(16, 16, '#3b3a36', 48, 3)); picture('white', speck(flat(16, 16, WHITE, 49, 3), 49, [tone(WHITE, -18)], .05)); picture('can', speck(flat(16, 16, RED, 50, 3), 50, [tone(RED, -30), tone(RED, 16)], .07))
picture('glow', speck(flat(16, 16, '#ffdf9c', 51, 6), 51, ['#fff3cf', '#f4c06a'], .2)); picture('ash', speck(flat(16, 16, '#6b6a66', 52, 5), 52, ['#33312e', '#8d8b84'], .2))
picture('stone', speck(flat(16, 16, '#7b7d78', 53, 7), 53, ['#95978f', '#5f625d', '#6c7a5c'], .16)); picture('char', speck(flat(16, 16, '#2d2925', 54, 4), 54, ['#4a423a', '#8b8780'], .1))
picture('jar', speck(flat(16, 16, '#9fb3a6', 55, 5), 55, ['#c7d6cb'], .1))

SMALL = F.sheet('small', 32)
SMALL.put('gauge', art("""
    kkkkkk
    kwwwwk
    kwrwwk
    kwwrwk
    kwwwwk
    kkkkkk""", {'k': '#2d2f30', 'w': '#ddd8c6', 'r': '#a33327'}))
SMALL.put('till', art("""
    gggggggg
    gddddddg
    gdkkkkdg
    gddddddg
    gggggggg""", {'g': '#59626a', 'd': '#454d54', 'k': '#23272a'}))
SMALL.put('card', art("""
    pppppppq
    pxxxxxpq
    pppppppq
    pxxxxppq
    pxxxxxpq
    pppppppq
    qqqqqqqq""", {'p': '#dccfa8', 'q': '#b9a87e', 'x': '#5b4a37'}))
SMALL.put('tins', art("""
    rrrrggggbbbb
    rwwrgyygbwwb
    rwwrgyygbwwb
    rrrrggggbbbb
    kkkkkkkkkkkk""", {'r': '#93402f', 'g': '#54704c', 'b': '#3f5a74', 'w': '#d9cfae', 'y': '#c9a646', 'k': '#4a4e4c'}))
SMALL.put('box', art("""
    ttttttttttt
    tdddddddddt
    tdddbbbdddt
    ttttttttttt
    tdddddddddt
    ttttttttttt""", {'t': '#4f6a52', 'd': '#415845', 'b': '#c2b26a'}))


# ------------------------------------------------------------------------------------------------ the raft
@piece('drum')
def drum_piece():
    return [b(3, 1, 0, 13, 15, 16, 'drum', north='drum_end', south='drum_end'), b(1, 3, 0, 15, 13, 16, 'drum', north='drum_end', south='drum_end'), b(2, 2, 0, 14, 14, 16, 'drum', north='drum_end', south='drum_end'),
            b(7, 14.8, 6, 8.4, 15.4, 7.4, 'iron')]


@piece('bedroll_head')
def bedroll_head():
    return [b(1, 0, 1, 15, 1, 16, 'pad'), b(1.6, 1, 6, 14.4, 3.4, 16, 'bag'), b(3, 1, 1.6, 13, 3.6, 6.2, 'pillow'), b(8, 3.4, 6, 14.6, 4.2, 13, 'flannel'), b(1.4, 3.4, 6, 8, 3.9, 8.4, 'flannel')]


@piece('bedroll_foot')
def bedroll_foot():
    return [b(1, 0, 0, 15, 1, 15, 'pad'), b(1.6, 1, 0, 14.4, 3.4, 14, 'bag'), b(3.4, 3.4, 4, 12.4, 4.4, 13, 'bag'), b(14.4, 1.2, 0, 14.9, 3.2, 14, 'web')]


@piece('pole')
def pole():
    return [b(7, 0, 7, 9, 16, 9, 'spruce_y'), b(5, 0, 5, 11, 1.4, 11, 'spruce_x', up='spruce_end'), b(6.2, 1.4, 6.2, 9.8, 3.2, 9.8, 'rope')]


@piece('lantern')
def lantern():
    return [b(7, 0, 7, 9, 11, 9, 'spruce_y', up='spruce_end'), b(7.2, 9, 2, 8.8, 10.4, 7, 'spruce_x'), b(7.7, 8, 3.6, 8.3, 9, 4.4, 'iron'), b(6.4, 7.2, 2.4, 9.6, 8, 5.6, 'iron'), b(6.6, 3.4, 2.6, 9.4, 7.2, 5.4, 'glow'),
            b(6.2, 2.4, 2.2, 9.8, 3.4, 5.8, 'iron'), *(b(x, 3.4, z, x + .5, 7.2, z + .5, 'iron') for x in (6.3, 9.2) for z in (2.3, 5.2))]


@piece('cooler')
def cooler():
    return [b(2, 0, 4, 14, 6.6, 12, 'can'), b(1.6, 6.6, 3.6, 14.4, 9, 12.4, 'white'), b(4, 8.9, 3.3, 9, 9.4, 12.7, 'towel'), b(4, 3.4, 3.2, 9, 9.4, 3.8, 'towel'), b(1.2, 4, 7, 2, 5.4, 9, 'white'), b(14, 4, 7, 14.8, 5.4, 9, 'white')]


@piece('rope')
def rope():
    ring = [b(3, 0, 3, 13, 1.6, 5.4, 'rope'), b(3, 0, 10.6, 13, 1.6, 13, 'rope'), b(3, 0, 5.4, 5.4, 1.6, 10.6, 'rope'), b(10.6, 0, 5.4, 13, 1.6, 10.6, 'rope')]
    return ring + [b(4, 1.6, 4, 12, 3, 6, 'rope'), b(4, 1.6, 10, 12, 3, 12, 'rope'), b(4, 1.6, 6, 6, 3, 10, 'rope'), b(10, 1.6, 6, 12, 3, 10, 'rope'), b(12, 0, 7.4, 16, 1, 8.6, 'rope')]


@piece('ladder')
def ladder():
    return [b(3, 0, 14.7, 3.8, 16, 15.5, 'rope'), b(12.2, 0, 14.7, 13, 16, 15.5, 'rope')] + [b(2.4, y, 14.4, 13.6, y + 1.4, 15.8, 'spruce_x', east='spruce_end', west='spruce_end') for y in (1.6, 7, 12.4)]


# ------------------------------------------------------------------------------------------------ the boathouse
def counter(left=False, right=False):
    # Whoever stands before it looks south, and has the east on their left.
    x0, x1 = (1 if right else 0), (15 if left else 16)
    return [b(x0, 1.6, 2, x1, 14, 16, 'counter', up='boards_x'), b(x0 + (.6 if right else 0), 0, 3, x1 - (.6 if left else 0), 1.6, 16, 'spruce_x'), b(0, 14, .4, 16, 16, 16, 'top_x', north='trim')]


@piece('counter')
def counter_mid():
    return counter()


@piece('counter_left')
def counter_left():
    """The rental cards, and a brass bell to ring for somebody."""
    return 'small', counter(left=True) + [b(3, 16, 4, 11, 16.4, 11, None, 'small', up='@card', north='white', south='white', east='white', west='white'), b(4.4, 16.4, 4.6, 12.4, 16.7, 11.6, None, 'small', up='@card', north='white', south='white', east='white', west='white'),
                                          b(12.6, 16, 3, 15, 16.6, 5.4, 'iron'), b(13, 16.6, 3.4, 14.6, 17.8, 5, 'glow'), b(13.6, 17.8, 4, 14, 18.4, 4.4, 'iron')]


@piece('counter_right')
def counter_right():
    """The cash box, shut, and a jar for pencils."""
    return 'small', counter(right=True) + [b(3, 16, 5, 11, 20, 11, None, 'small', up='@till', north='iron', south='iron', east='iron', west='iron'), b(6, 20, 7.6, 8, 20.6, 8.4, 'tin'),
                                           b(12, 16, 9, 14.4, 19.4, 11.4, 'jar'), b(12.6, 19.4, 9.6, 13.1, 22, 10.1, 'vest_yellow'), b(13.4, 19.4, 10.4, 13.9, 21.4, 10.9, 'paint_red')]


LOG = F.sheet('log', 16)
# Drawn as it is read; it lies the other way round to the picture's rows, since its reader stands to the north of it.
LOG.put('log', art("""
    pppppqqppppp
    phhhpqqphhhp
    pppppqqppppp
    xxxpxqqpxxpr
    xxppxqqpxxxp
    xxxpxqqpxxpr
    xxppxqqpxppp
    xxxxpqqppppp
    pppppqqppppp""", {'p': '#e2d8ba', 'q': '#b5a783', 'h': '#7d5a3c', 'x': '#4c4a55', 'r': '#a33f34'}).rotate(180))


@piece('rental_log')
def rental_log():
    """The rental log, open on its stretch of the counter, the pencil beside it. A lectern to the game: labyrinth/ReadingStandBlock.java."""
    return 'log', counter() + [b(1.6, 16, 3.6, 14.4, 16.4, 13.4, 'trim'), b(2, 16.4, 4, 14, 17.4, 13, None, 'log', up='@log', north='white', south='white', east='white', west='white'), b(4, 16, 1.6, 10, 16.7, 2.3, 'vest_yellow')]


F.elsewhere.add('rental_log')


def bench(left=False, right=False):
    e = [b(0, 14, 1, 16, 16, 16, 'top_x'), b(0, 3.6, 4, 16, 4.8, 15, 'boards_x'), b(0, 12, 14.6, 16, 14, 15.6, 'spruce_x')]
    for x in ([13] if left else []) + ([1] if right else []):
        e += [b(x, 0, 2, x + 2, 14, 4, 'spruce_y'), b(x, 0, 13, x + 2, 14, 15, 'spruce_y')]
    return e


@piece('bench_bare')
def bench_bare():
    """Nothing on it but what has been spilled; a box of rags underneath."""
    return 'small', bench() + [b(3, 4.8, 6, 12, 8.6, 13, 'boards_x', up='towel'), b(4, 8.6, 7.4, 9, 9.6, 11.6, 'towel')]


@piece('bench')
def bench_mid():
    """A paddle being mended on it, clamped, with a pot of varnish; tins underneath."""
    return 'small', bench() + [b(0, 16, 7, 16, 17.2, 8.2, 'blade'), b(3, 15.9, 6.6, 4.2, 18, 8.6, 'iron'), b(10, 16, 10.6, 13.4, 19, 14, 'tin'), b(10.5, 18.9, 11.1, 12.9, 19.1, 13.5, 'trim'), b(12, 18.6, 11.8, 12.6, 22.4, 12.4, 'spruce_y'),
                               b(2, 4.8, 6, 14, 9.8, 12, None, 'small', north='@tins', south='@tins', up='tin', east='tin', west='tin')]


@piece('bench_left')
def bench_left():
    """The vise."""
    return bench(left=True) + [b(5, 16, 2, 10, 17.2, 9, 'iron'), b(5.4, 17.2, 2, 9.6, 20.4, 4, 'iron'), b(5.4, 17.2, 6, 9.6, 20.4, 8.6, 'iron'), b(7, 17.8, 0, 8, 18.8, 6, 'tin'), b(4.6, 17.9, .2, 10.4, 18.7, 1, 'tin'),
                               b(6, 19, 4, 9, 20, 6, 'blade'), b(5, 4.8, 6, 9.6, 9.6, 10.6, 'tin'), b(5.4, 9.6, 6.4, 9.2, 10, 10.2, 'paint_red'), b(10.4, 4.8, 7, 14.4, 8.6, 11, 'tin'), b(10.8, 8.6, 7.4, 14, 9, 10.6, 'hull')]


@piece('bench_right')
def bench_right():
    """The tackle box, a hammer beside it."""
    return 'small', bench(right=True) + [b(2, 16, 7, 13, 22, 13, None, 'small', north='@box', south='@box', up='hull', east='hull', west='hull'), b(6, 22, 9.4, 9, 23, 10.6, 'iron'), b(3, 16, 3.4, 10, 16.9, 4.3, 'spruce_x'), b(10, 16, 2.4, 11.6, 17.4, 5.4, 'iron'),
                                         b(2.4, 4.8, 6, 11, 8.4, 13, 'boards_x')]


@piece('paddles_low')
def paddles_low():
    e = [b(0, 3, 14.8, 16, 5, 16, 'spruce_x')]
    for x, c in ((1.4, 'blade'), (5.2, 'hull'), (9, 'blade'), (12.6, 'blade')):
        e += [b(x, .4, 13, x + 2.6, 9.4, 13.8, c), b(x + .8, 9.4, 12.9, x + 1.8, 16, 13.9, 'blade'), b(x + .4, 9.4, 12.95, x + 2.2, 10.6, 13.85, c)]
    return e


@piece('paddles_high')
def paddles_high():
    e = [b(0, 4, 14.8, 16, 6, 16, 'spruce_x')]
    for x, h in ((1.4, 9.6), (5.2, 11), (9, 9), (12.6, 10.4)):
        e += [b(x + .8, 0, 12.9, x + 1.8, h, 13.9, 'blade'), b(x, h, 12.8, x + 2.6, h + 1.3, 14, 'trim'), b(x + 2.1, 3.6, 12, x + 2.7, 6.4, 14.8, 'iron')]
    return e


@piece('vests')
def vests():
    e = [b(0, 14, 15, 16, 15.6, 16, 'spruce_x')]
    for x, c, y in ((.6, 'vest', 2.6), (5.8, 'vest_yellow', 3.4), (11, 'vest', 2)):
        e += [b(x + 1.8, 13.4, 13.6, x + 2.6, 14.4, 15.4, 'iron'), b(x, y, 13.2, x + 4.4, y + 7, 15.6, c), b(x, y + 7, 13.4, x + 1.5, y + 10.6, 15.4, c), b(x + 2.9, y + 7, 13.4, x + 4.4, y + 10.6, 15.4, c),
              b(x - .1, y + 1.4, 13.1, x + 4.5, y + 2.2, 15.7, 'web'), b(x - .1, y + 4.6, 13.1, x + 4.5, y + 5.4, 15.7, 'web'), b(x + 1.9, y, 13.05, x + 2.4, y + 7, 13.2, 'web')]
    return e


@piece('ring')
def ring():
    e = []
    for lo, hi in (((4.6, 1.4), (11.4, 4.4)), ((4.6, 11.6), (11.4, 14.6)), ((1.4, 4.6), (4.4, 11.4)), ((11.6, 4.6), (14.6, 11.4)), ((2.4, 2.4), (5.4, 5.4)), ((10.6, 2.4), (13.6, 5.4)), ((2.4, 10.6), (5.4, 13.6)), ((10.6, 10.6), (13.6, 13.6))):
        e.append(b(lo[0], lo[1], 13.4, hi[0], hi[1], 15.8, 'white'))
    e += [b(6.6, 1.2, 13.2, 9.4, 4.6, 15.9, 'paint_red'), b(6.6, 11.4, 13.2, 9.4, 14.8, 15.9, 'paint_red'), b(1.2, 6.6, 13.2, 4.6, 9.4, 15.9, 'paint_red'), b(11.4, 6.6, 13.2, 14.8, 9.4, 15.9, 'paint_red'), b(7.4, 14, 14.6, 8.6, 15.6, 16, 'iron')]
    return e


def board():
    """CANOES, and what an hour and a day come to, on two boards' width of dark green."""
    im = flat(32, 14, '#2f4a3b', 61, 2); w, y0 = '#ddd3b2', 2
    for x in range(32):
        for y in (0, 13):
            put(im, x, y, '#7a5a38')
    for y in range(14):
        for x in (0, 31):
            put(im, x, y, '#7a5a38')
    font = {'C': ('.##', '#..', '#..', '#..', '.##'), 'A': ('.#.', '#.#', '###', '#.#', '#.#'), 'N': ('#..#', '##.#', '#.##', '#..#', '#..#'), 'O': ('.#.', '#.#', '#.#', '#.#', '.#.'), 'E': ('###', '#..', '##.', '#..', '###'), 'S': ('.##', '#..', '.#.', '..#', '##.')}
    x = 4
    for c in 'CANOES':
        for y, row in enumerate(font[c]):
            for k, on in enumerate(row):
                if on == '#':
                    put(im, x + k, y0 + y, w)
        x += len(font[c][0]) + 1
    for y, runs in ((9, ((4, 7), (9, 14), (22, 23), (25, 27))), (11, ((4, 7), (9, 12), (22, 24), (25, 27)))):
        for lo, hi in runs:
            for k in range(lo, hi + 1):
                put(im, k, y, tone(w, -26))
    return im


BOARD = F.sheet('board', 32); whole = board(); BOARD.put('left', whole.crop((0, 0, 16, 14))); BOARD.put('right', whole.crop((16, 0, 32, 14)))


@piece('board_left')
def board_left():
    return 'board', [b(0, 1, 14.8, 16, 15, 15.8, None, 'board', north='@left', south='spruce_x', up='trim', down='trim', east='trim', west='trim')]


@piece('board_right')
def board_right():
    return 'board', [b(0, 1, 14.8, 16, 15, 15.8, None, 'board', north='@right', south='spruce_x', up='trim', down='trim', east='trim', west='trim')]


def hull(z0, z1, w=0, low=0):
    """A canoe laid bottom up: its rail below, its keel on top, narrower toward an end by `w` and lower by `low`."""
    return [b(1 + w, 0, z0, 15 - w, 1, z1, 'trim'), b(1.6 + w, 1, z0, 14.4 - w, 5 - low, z1, 'hull_side', up='hull'), b(3 + w * .9, 5 - low, z0, 13 - w * .9, 7.6 - low, z1, 'hull'), b(5.4 + w * .6, 7.6 - low, z0, 10.6 - w * .6, 9 - low, z1, 'hull'), b(7.5, 9 - low, z0, 8.5, 9.8 - low, z1, 'trim')]


@piece('hull_mid')
def hull_mid():
    return hull(0, 16)


@piece('hull_end')
def hull_end():
    return hull(10, 16, .6) + hull(5.4, 10, 2, .4) + hull(2, 5.4, 3.8, 1) + [b(6.6, 0, .4, 9.4, 7.6, 2.4, 'trim'), b(7, 0, -.6, 9, 5, .6, 'trim')]


def stood(y0, y1, w=0, low=0):
    """The same canoe on end against a wall, its keel to the room."""
    return [b(1 + w, y0, 15, 15 - w, y1, 16, 'trim_up'), b(1.6 + w, y0, 11 + low, 14.4 - w, y1, 15, 'hull_up', north='hull'), b(3 + w * .9, y0, 8.4 + low, 13 - w * .9, y1, 11 + low, 'hull'), b(5.4 + w * .6, y0, 7 + low, 10.6 - w * .6, y1, 8.4 + low, 'hull'), b(7.5, y0, 6.2 + low, 8.5, y1, 7 + low, 'trim_up')]


@piece('hull_stood_mid')
def hull_stood_mid():
    return stood(0, 16)


@piece('hull_stood_low')
def hull_stood_low():
    return stood(10, 16, .6) + stood(5.4, 10, 2, .4) + stood(2, 5.4, 3.8, 1) + [b(6.6, 0, 8.4, 9.4, 2, 16, 'trim_up')]


@piece('hull_stood_high')
def hull_stood_high():
    return stood(0, 6, .6) + stood(6, 10.6, 2, .4) + stood(10.6, 14, 3.8, 1) + [b(6.6, 14, 8.4, 9.4, 15.6, 16, 'trim_up')]


@piece('trestle')
def trestle():
    e = [b(1, 13.4, 6.6, 15, 16, 9.4, 'spruce_x', east='spruce_end', west='spruce_end'), b(3, 5.6, 7.3, 13, 7.2, 8.7, 'spruce_x')]
    for x in (2.2, 12.2):
        e += [b(x, -.2, 7.2, x + 1.6, 14.2, 8.8, 'spruce_y', spin={'origin': [8, 14, 8], 'axis': 'x', 'angle': a}) for a in (22.5, -22.5)]
    return e


@piece('gas_can')
def gas_can():
    return [b(4, 0, 5, 12, 8.6, 11, 'can'), b(5, 8.6, 6, 11, 9.4, 10, 'can'), b(5.4, 9.4, 7.4, 6.4, 11, 8.6, 'can'), b(8.6, 9.4, 7.4, 9.6, 11, 8.6, 'can'), b(5.4, 10.6, 7.4, 9.6, 11.4, 8.6, 'can'), b(10, 9.4, 7.2, 11.4, 10.6, 8.8, 'iron'), b(3.9, 3, 4.9, 12.1, 3.8, 11.1, 'web')]


@piece('bucket')
def bucket():
    e = [b(4.6, 0, 4.6, 11.4, .8, 11.4, 'tin')]
    for lo, hi in (((4.2, 4.2), (11.8, 5)), ((4.2, 11), (11.8, 11.8)), ((4.2, 5), (5, 11)), ((11, 5), (11.8, 11))):
        e.append(b(lo[0], .4, lo[1], hi[0], 8, hi[1], 'tin'))
    return e + [b(3.9, 7.4, 3.9, 12.1, 8.1, 4.5, 'iron'), b(3.9, 7.4, 11.5, 12.1, 8.1, 12.1, 'iron'), b(3.9, 7.4, 4.5, 4.5, 8.1, 11.5, 'iron'), b(11.5, 7.4, 4.5, 12.1, 8.1, 11.5, 'iron'), b(5.4, .8, 5.6, 10.4, 4.6, 10, 'vest_yellow')]


@piece('ropes')
def ropes():
    e = [b(0, 13.4, 15, 16, 15, 16, 'spruce_x')]
    for x, y in ((1.4, 3), (9, 5)):
        e += [b(x + 2.3, 12.4, 13.4, x + 3.3, 13.6, 15.4, 'iron'), b(x, y + 1.4, 14, x + 1.5, 12, 15.4, 'rope'), b(x + 4.1, y + 1.4, 14, x + 5.6, 12, 15.4, 'rope'), b(x + .6, y, 14, x + 5, y + 1.6, 15.4, 'rope'), b(x + .9, 11.6, 13.9, x + 4.7, 13, 15.3, 'rope'),
              b(x - .1, 8, 13.8, x + 5.7, 9.6, 15.5, 'rope')]
    return e


@piece('shelf')
def shelf():
    return 'small', [b(0, 5.4, 9.4, 16, 6.6, 16, 'spruce_x'), b(2, 3, 13, 3.2, 5.4, 16, 'iron'), b(12.8, 3, 13, 14, 5.4, 16, 'iron'), b(1, 6.6, 11, 13, 11.6, 15, None, 'small', north='@tins', south='@tins', up='tin', east='tin', west='tin'),
                     b(13.4, 6.6, 11.4, 15.6, 11, 13.6, 'jar'), b(13.2, 11, 11.2, 15.8, 11.8, 13.8, 'iron')]


@piece('lamp')
def lamp():
    return [b(7.6, 11.6, 7.6, 8.4, 16, 8.4, 'iron'), b(6.4, 10.4, 6.4, 9.6, 12, 9.6, 'hull'), b(5.2, 9.2, 5.2, 10.8, 10.6, 10.8, 'hull', down='white'), b(4, 8.2, 4, 12, 9.4, 12, 'hull', down='white'), b(7, 6.4, 7, 9, 8.8, 9, 'glow')]


@piece('fire_ring')
def fire_ring():
    e = [b(3.6, 0, 3.6, 12.4, .6, 12.4, 'ash')]
    for x, z, h, w in ((1, 5, 3.4, 3), (1.6, 9.4, 2.6, 3.2), (4.8, 12, 3, 3.6), (9, 12.2, 2.4, 3), (12, 8.8, 3.4, 3), (12.2, 4.6, 2.6, 3), (8.8, 1.4, 3.2, 3.2), (4.6, 1.6, 2.6, 3.4)):
        e.append(b(x, 0, z, x + w, h, z + w, 'stone'))
    return e + [b(4.6, .6, 7, 11.6, 1.9, 8.4, 'char'), b(7.2, .6, 4.4, 8.6, 1.7, 11.4, 'char'), b(6, 1.6, 6, 7.2, 2.8, 10.4, 'char')]


# ------------------------------------------------------------------------------------------------ the raft's deck
def deck(part):
    """The logs run from the raft's one end to its other; at an end they are sawn off as each came."""
    e = []
    for i, (top, start) in enumerate(((16, .8), (15.5, 0), (16, 2.2), (15.7, .4))):
        z = start if part == 'end' else 0
        e.append(b(i * 4, 10, z, i * 4 + 4, top, 16, 'log_side', up='logs', down='logs_wet', north='log_end', south='log_end'))
    if part == 'lashed':
        e += [b(0, 6.4, 6, 16, 10, 10, 'log_side', east='log_end', west='log_end', down='logs_wet'), b(0, 15.4, 5.4, 16, 16.4, 7, 'rope'), b(0, 15.4, 9, 16, 16.4, 10.6, 'rope')]
        e += [b(x, 9.9, 5.4, x + .9, 15.8, 10.6, 'rope') for x in (3.6, 11.6)]
    return e


for name in ('mid', 'lashed', 'end'):
    piece('deck', name)(lambda name=name: deck(name))


# ------------------------------------------------------------------------------------------------ the cattails
BLADES = ('#586a35', '#4c5d30', '#64753c', '#41502b', '#6f7f44')
STRAW, HEAD = '#8f8250', ('#5a3a1e', '#6f4826', '#472d17')


def clump(k):
    """A clump three cells high, cut in three: where a blade leaves a cell it stands in the same column in every one of them, so a tall stand and a low one both join."""
    rnd = random.Random(700 + k); cells = {n: Image.new('RGBA', (16, 16), (0, 0, 0, 0)) for n in ('foot', 'stem', 'head')}; at = sorted(rnd.sample(range(1, 15), 8 + k % 2))
    heads = set(rnd.sample(at[1:-1], 2 + k % 2)); spikes = []
    for x in at:
        c = rnd.choice(BLADES); dry = rnd.random() < .1; c = STRAW if dry else c
        # Under water: drawn together toward the root.
        for y in range(16):
            u = round(8 + (x - 8) * (1 - max(0, y - 5) / 16)); put(cells['foot'], u, y, tone(mix(c, '#46502c', y / 22), rnd.randint(-5, 3)))
        for y in range(16):
            put(cells['stem'], x, y, tone(c, rnd.randint(-5, 5)))
        if x in heads:
            top = rnd.randint(1, 4); spikes.append((x, top)); lean = 0
            for y in range(15, top + 5, -1):
                put(cells['head'], x, y, tone('#7d8a48', rnd.randint(-5, 4)))
            continue
        # Above it: each bends over its own way, thinner as it goes.
        reach, bend = rnd.randint(5, 13), rnd.uniform(-3.6, 3.6)
        for y in range(15, 15 - reach, -1):
            t = (15 - y) / reach; u = x + bend * t * t; put(cells['head'], round(u), y, tone(c, rnd.randint(-4, 6) + round(10 * t)))
            if t < .45 and rnd.random() < .5:
                put(cells['head'], round(u) + (1 if bend > 0 else -1), y, tone(c, -12))
    for x, top in spikes:
        put(cells['head'], x, top, STRAW)
        for y in range(top + 1, top + 6):
            put(cells['head'], x, y, HEAD[1]); put(cells['head'], x + 1, y, HEAD[2 if y % 2 else 0])
    return cells


CLUMPS = 4


def cross(picture_):
    return {'parent': 'minecraft:block/cross', 'render_type': 'minecraft:cutout', 'textures': {'cross': picture_}}


# ------------------------------------------------------------------------------------------------ the roof
SLATE, SILT, MOSS = '#4b4f50', '#8f8a70', '#66763f'


def shingles(coat, seed, face):
    """Slates in courses of four with staggered joints; what has settled on them lies on the lower edge of each, and from the ridge down thick enough to hide it."""
    rnd = random.Random(seed); im = Image.new('RGBA', (16, 16)); lifts = {}
    for y in range(16):
        course, row = y // 4, y % 4
        for x in range(16):
            u = x + (course % 2) * 3 + course; key = (course, u // 5); lift = lifts.setdefault(key, rnd.randint(-8, 9)); c = tone(SLATE, lift + rnd.randint(-2, 2) + (5 if row == 0 else 0))
            if row == 3 or u % 5 == 0:
                c = tone(SLATE, -26 + rnd.randint(-3, 3))
            share = {0: .1, 1: .38, 2: .78}[coat] * (1.15 if face == 'top' else .55)
            if rnd.random() < share:
                c = mix(c, tone(SILT, rnd.randint(-10, 8)), .35 + .35 * (coat > 0) + rnd.random() * .15)
            if coat == 2 and rnd.random() < .2 or coat == 1 and rnd.random() < .05:
                c = mix(c, MOSS, .7)
            put(im, x, y, c)
    return im


def roof_boards():
    """What the shingles are nailed to, seen from under them: sawn boards along the ridge, eight wide."""
    return grain('#5d4a37', 921, 'x', joints=8, knots=1)


def course():
    """A course of the roof as the game draws a stair, but boards where it looks into the house: from below, and at its back."""
    def face(texture, *uv, cull=None):
        return {'uv': list(uv), 'texture': texture} | ({'cullface': cull} if cull else {})
    return [
        {'from': [0, 0, 0], 'to': [16, 8, 16], 'faces': {
            'down': face('#bottom', 0, 0, 16, 16, cull='down'), 'up': face('#top', 0, 0, 16, 16), 'north': face('#side', 0, 8, 16, 16, cull='north'),
            'south': face('#side', 0, 8, 16, 16, cull='south'), 'west': face('#side', 0, 8, 16, 16, cull='west'), 'east': face('#bottom', 0, 8, 16, 16, cull='east')}},
        {'from': [8, 8, 0], 'to': [16, 16, 16], 'faces': {
            'up': face('#top', 8, 0, 16, 16, cull='up'), 'north': face('#side', 0, 0, 8, 8, cull='north'), 'south': face('#side', 8, 0, 16, 8, cull='south'),
            'west': face('#side', 0, 0, 16, 8), 'east': face('#bottom', 0, 0, 16, 8, cull='east')}},
    ]


def pane(lit):
    """Four lights in a frame, seen from above: dark with silt in the lower corners, or with the lamps of the house behind them, bright enough to come up through the lake."""
    rnd = random.Random(910 + lit); im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            if lit:
                d = math.hypot((x - 7.5) / 8, (y - 7.5) / 8); im.putpixel((x, y), shade(mix('#fff6d8', '#ffd079', min(1, d)), rnd.randint(-3, 3)))
            else:
                im.putpixel((x, y), shade(mix('#28373a', '#55573f', max(0, y - 9) / 9), rnd.randint(-4, 4)))
    for k in range(0 if lit else 6):
        put(im, 4 + k, 9 - k, '#4b5f63')
    for v in range(16):
        for w in (0, 15):
            put(im, w, v, '#5c5644'); put(im, v, w, '#5c5644')
        put(im, 7, v, '#4a4638'); put(im, v, 7, '#4a4638')
    return im


def slope(lit):
    """The pane lies along the slope, from the course's lower edge to its upper one; under it the frame, and beside it nothing, for the next light joins on."""
    turn = {'origin': [8, 8, 8], 'axis': 'x', 'angle': 45}; long = 11.4
    boxes = [b(0, 7.2, 8 - long, 16, 8.6, 8, None, spin=turn, up='pane', down='pane', north='frame', east='frame', west='frame', only=['up', 'down', 'north', 'east', 'west']),
             b(0, 7.2, 8, 16, 8.6, 8 + long, None, spin=turn, up='pane', down='pane', south='frame', east='frame', west='frame', only=['up', 'down', 'south', 'east', 'west'])]
    out = {'ambientocclusion': False, 'render_type': 'minecraft:cutout', 'textures': {'pane': NS + 'block/lake_house/skylight' + ('_lit' if lit else ''), 'frame': NS + 'block/lake_house/skylight_frame', 'particle': NS + 'block/lake_house/skylight_frame'}, 'elements': boxes}
    # 0.4.850: each half takes as much of the picture as it is long, from the end where the frame is, so that the two make one window: its frame around it, and
    # between that and the bars three rows of lights. From below it is the same picture seen through, so the bars lie under the bars.
    for e, (v0, v1) in zip(boxes, ((0, long), (16 - long, 16))):
        e['faces']['up']['uv'] = [0, v0, 16, v1]; e['faces']['down']['uv'] = [0, v1, 16, v0]
        for f in ('north', 'south'):
            if f in e['faces']:
                e['faces'][f]['uv'] = [0, 0, 16, 1.4]
        for f in ('east', 'west'):
            e['faces'][f]['uv'] = [0, 2, 11.4, 3.4]
        if lit:
            e['neoforge_data'] = {'block_light': 15, 'sky_light': 15}
    return out


def around():
    """The blocks beside lake_landing: pictures and files by name."""
    pictures, data = {}, {}
    home = 'block/lake_house/'
    data['blockstates/lake_house_raft.json'] = {'variants': {f'facing={f},part={p}': {'model': NS + F.home + 'deck_' + p, **({'y': y} if y else {})} for p in ('mid', 'lashed', 'end') for f, y in FACING_Y.items()}}
    states = {}
    for k in range(CLUMPS):
        for part_, im in clump(k).items():
            pictures[f'block/lake_reed/{part_}_{k}'] = im; data[f'models/block/lake_reed/{part_}_{k}.json'] = cross(NS + f'block/lake_reed/{part_}_{k}'); states[f'clump={k},part={part_}'] = {'model': NS + f'block/lake_reed/{part_}_{k}'}
    data['blockstates/lake_reed.json'] = {'variants': states}
    variants = {}
    for coat in range(3):
        for face in ('top', 'side'):
            pictures[f'{home}shingle_{face}_{coat}'] = shingles(coat, 800 + coat * 2 + (face == 'side'), face)
        t = {'bottom': NS + f'{home}roof_boards', 'top': NS + f'{home}shingle_top_{coat}', 'side': NS + f'{home}shingle_side_{coat}'}
        for shape, parent in (('straight', 'stairs'), ('inner', 'inner_stairs'), ('outer', 'outer_stairs')):
            data[f'models/{home}shingle_{shape}_{coat}.json'] = {'parent': 'minecraft:block/' + parent, 'textures': t} | ({'elements': course()} if shape == 'straight' else {})
        variants.update(stair_states((NS + home + 'shingle', f'_{coat}'), f'coat={coat},'))
    data['blockstates/lake_house_shingle.json'] = {'variants': variants}
    pictures[home + 'roof_boards'] = roof_boards(); t = {'bottom': NS + f'{home}roof_boards', 'top': NS + f'{home}shingle_top_2', 'side': NS + f'{home}shingle_side_2'}
    for n, parent in (('', 'slab'), ('_top', 'slab_top')):
        data[f'models/{home}ridge{n}.json'] = {'parent': 'minecraft:block/' + parent, 'textures': t}
    data[f'models/{home}ridge_double.json'] = {'parent': 'minecraft:block/cube_bottom_top', 'textures': t}
    data['blockstates/lake_house_ridge.json'] = {'variants': {'type=bottom': {'model': NS + home + 'ridge'}, 'type=top': {'model': NS + home + 'ridge_top'}, 'type=double': {'model': NS + home + 'ridge_double'}}}
    pictures[home + 'skylight'] = pane(0); pictures[home + 'skylight_lit'] = pane(1); pictures[home + 'skylight_frame'] = grain('#5c5644', 920, 'x', knots=0)
    for lit in (False, True):
        data[f'models/{home}skylight{"_lit" if lit else ""}.json'] = slope(lit)
    data['blockstates/lake_house_skylight.json'] = {'variants': {f'facing={f},lit={str(lit).lower()}': {'model': NS + home + 'skylight' + ('_lit' if lit else ''), **({'y': y} if y else {})} for lit in (False, True) for f, y in FACING_Y.items()}}
    return pictures, data


def states(kinds, models):
    variants, shown = {}, set()
    for kind in kinds:
        if kind in models:
            shown.add(kind)
            for facing, y in FACING_Y.items():
                variants[f'facing={facing},kind={kind}'] = {'model': NS + F.home + kind, **({'y': y} if y else {})}
    return variants, shown


# What a piece is called where it is cut at a stonecutter and in the hand.
NAMES = {
    'drum': 'Float drum', 'bedroll_head': 'Bedroll, head', 'bedroll_foot': 'Bedroll, foot', 'pole': 'Lantern pole', 'lantern': 'Pole lantern', 'cooler': 'Cooler', 'rope': 'Coil of rope', 'ladder': 'Rope ladder',
    'counter_left': 'Rental counter, left end', 'counter': 'Rental counter, middle', 'counter_right': 'Rental counter, right end', 'bench_left': 'Workbench, left end', 'bench': 'Workbench, middle', 'bench_right': 'Workbench, right end',
    'paddles_low': 'Paddle rack, lower half', 'paddles_high': 'Paddle rack, upper half', 'vests': 'Life vests', 'ring': 'Life ring', 'board_left': 'Rental board, left half', 'board_right': 'Rental board, right half',
    'hull_end': 'Canoe, end', 'hull_mid': 'Canoe, middle', 'trestle': 'Trestle', 'gas_can': 'Gas can', 'bucket': 'Bucket', 'ropes': 'Ropes on a hook', 'shelf': 'Boathouse shelf', 'lamp': 'Boathouse lamp', 'fire_ring': 'Fire ring', 'bench_bare': 'Workbench, bare',
    'hull_stood_low': 'Canoe stood up, lower part', 'hull_stood_mid': 'Canoe stood up, middle part', 'hull_stood_high': 'Canoe stood up, upper part',
}


if __name__ == '__main__':
    for name in ('mid', 'lashed', 'end'):
        F.elsewhere.add('deck_' + name)
    F.write(__doc__, "The lake's shore, raft, boathouse and roof", states, around(), {
        'lake_house_raft': 'Raft Deck', 'lake_reed': 'Cattails', 'lake_house_shingle': 'Drowned Shingles', 'lake_house_ridge': 'Drowned Ridge', 'lake_house_skylight': 'Drowned Skylight',
        **{f'piece.the_oldest_house.lake_landing.{k}': v for k, v in NAMES.items()}})

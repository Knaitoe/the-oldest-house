#!/usr/bin/env python3
"""0.4.843, the small things that stand about in some thirty stories, at the game's own scale (house/SceneDetailBlock names the 24 kinds).

They were among the first props of the mod: every box of a piece one plain color with a fine noise over it, the whole square of it squeezed onto
each small face, so that a pile of books was five bars, a coat a slab with two posts beside it, and the coil of rope at the explorers' camp a mat.
Each is drawn here as the thing it is, a pixel of the picture to a pixel of the model, each face its own part of its sheet:

- books, hymnals, ink_papers, file_tray: bound volumes with their spines and a paperback; hymn books with ribbons; letters, an inkwell and a pen;
- tea_set, crock, dish_rack, vase, bottles: a pot and two cups on a tray; a glazed crock; plates on edge; flowers; three bottles, no two alike;
- shoes, coat, satchel, blanket, towels: what people take off, put down and fold away;
- tools, crate, rope_coil, feed_sack, dustpan, medical_tray: what they work with;
- table_lamp, clock, frame, toys: what stands and hangs in their rooms. The lamp has two looks, lit and put out.

No piece reaches past the room it had, and what stands keeps its place on the ground, since other things are laid beside it (ROOM below).
Books, coats and hanging pictures stand near others of their kind, so those three have several looks. The pictures detail_*.png are the materials
the plain faces and the crumbs are of; they keep their names, for the review of 0.4.100 lists them. The sixteenth, detail_floral.png, is on no
piece now; it is not drawn here and stays as it was.
art/inventory/redrawn/scene_details.json records what each replaced. '--check' verifies everything; --sheet PATH writes a contact sheet.
"""
import random
import flicker
import redrawn
from PIL import Image
from draw_cold_room_art import shade
from redrawn import NS, Sheet, art, flat, part, tone

HOME = 'block/scene_details/'
# How far each piece may reach: the room its boxes took before 0.4.843, for the things beside it were laid out by that.
ROOM = {
    'books': (1, 0, 2, 14, 10, 12), 'tea_set': (1, 0, 2, 15, 5, 14), 'shoes': (2, 0, 1, 13, 3, 13), 'blanket': (2, 0, 2, 14, 7, 13),
    'satchel': (3, 0, 2, 13, 12, 12), 'tools': (1, 0, 2, 15, 6, 13), 'bottles': (2, 0, 4, 14, 10, 12), 'vase': (4, 0, 5, 12, 15, 11),
    'feed_sack': (2, 0, 1, 14, 11, 14), 'file_tray': (1, 0, 2, 15, 5, 14), 'towels': (2, 0, 2, 14, 7, 13), 'coat': (2, 2, 12, 14, 15, 16),
    'crate': (1, 0, 1, 15, 13, 15), 'rope_coil': (2, 0, 3, 14, 3, 13), 'crock': (3, 0, 3, 13, 12, 13), 'table_lamp': (3, 0, 3, 13, 15, 13),
    'clock': (3, 3, 11.5, 13, 14, 16), 'toys': (2, 0, 2, 14, 7, 9), 'dish_rack': (1, 0, 1, 15, 8, 15), 'frame': (2, 2, 11.5, 14, 14, 16),
    'ink_papers': (1, 0, 1, 15, 4, 14), 'medical_tray': (1, 0, 2, 15, 6, 14), 'dustpan': (1, 0, 4, 15, 2, 13), 'hymnals': (2, 0, 3, 14, 4.3, 12)}
ON_WALL = ('coat', 'clock', 'frame')
# How often each look of a kind comes up, where not all are as common.
OFTEN = {'coat': (3, 2, 1, 1)}
# The materials, each by the color it has always had.
WOOD, LEATHER, BRASS, PAPER, BLUE, RED, GREEN, CREAM = '#54351f', '#4d382b', '#99773e', '#cfc3a1', '#3f5467', '#77352e', '#45563d', '#b8aa8c'
GLASS, BLACK, WHITE, CLOTH, ROPE, STEEL, INK = '#4f6f65', '#23201d', '#d1d3c9', '#836c51', '#9f8559', '#6f7474', '#39362f'
GILT, GILT_L, GILT_D = '#b08a45', '#d2ae66', '#80622f'
PIECES = {}


def piece(kind):
    """Names a kind; the function below it returns {the end of a model's name: (its sheet, its boxes, the material its crumbs are of)}."""
    def wrap(fn):
        assert kind in ROOM and kind not in PIECES, kind
        PIECES[kind] = fn
        return fn
    return wrap


def kit(s, plain=None):
    """box(x0, y0, z0, x1, y1, z1, patch or '#material' for every face, or one for each). A face that is larger than the patch every face
    has takes the material `plain`: a wall's thin edges are plain metal, whatever is drawn on the wall."""
    def box(x0, y0, z0, x1, y1, z1, all_=None, **faces):
        lo, hi = [x0, y0, z0], [x1, y1, z1]
        if plain and all_ and not str(all_).startswith('#'):
            key, dx, dy = all_ if isinstance(all_, tuple) else (all_, 0, 0); pw, ph = s.pictures[key.lstrip('!')].size
            for f in redrawn.FACES:
                w, h = redrawn.size_of(lo, hi, f)
                if f not in faces and (dx + w > pw or dy + h > ph):
                    faces[f] = plain
        return part(s, lo, hi, all_, **faces)
    return box


def turn(axis, angle, x, y, z):
    return {'origin': [x, y, z], 'axis': axis, 'angle': angle}


def dots(im, color, *at):
    for x, y in at:
        im.putpixel((x, y), shade(color, 0))
    return im


# ------------------------------------------------------------------------------------------------ the materials
def runs(base, seed, tones, long=(4, 9), along='x'):
    """Streaks along the grain, each one of a few tones."""
    rnd = random.Random(seed); im = Image.new('RGBA', (16, 16)); last = 0
    for v in range(16):
        u = -rnd.randint(0, 5)
        while u < 16:
            k = rnd.choice([t for t in tones if t != last]); last = k
            for i in range(u, u + rnd.randint(*long)):
                if 0 <= i < 16:
                    im.putpixel((i, v) if along == 'x' else (v, i), shade(base, k))
                u = i + 1
    return im


def strokes(im, seed, color, n, long=(2, 4), slope=0):
    """Short lines, none touching another."""
    rnd = random.Random(seed); taken = set(); w, h = im.size
    for _ in range(n * 6):
        if n <= 0:
            break
        x, y, k = rnd.randrange(w), rnd.randrange(h), rnd.randint(*long); line = [((x + i) % w, (y + i * slope) % h) for i in range(k)]
        if any(((a + dx) % w, (b + dy) % h) in taken for a, b in line for dx in (-1, 0, 1) for dy in (-1, 0, 1)):
            continue
        taken |= set(line); n -= 1
        for at in line:
            im.putpixel(at, shade(color, 0))
    return im


def materials():
    def cloth(base, seed):
        return strokes(strokes(flat(16, 16, base, seed, 1), seed + 1, tone(base, -9), 7), seed + 2, tone(base, 8), 6)

    def twist(base):
        return art('\n'.join(''.join('abbc'[(x + y) % 4] for x in range(16)) for y in range(16)), {'a': tone(base, 16), 'b': base, 'c': tone(base, -26)})
    sack = art('\n'.join(''.join('ab'[(x // 2 + y) % 2] for x in range(16)) for y in range(16)), {'a': tone(CLOTH, 5), 'b': tone(CLOTH, -7)})
    return {'wood': runs(WOOD, 84201, (-10, -4, 0, 0, 6)), 'leather': strokes(strokes(flat(16, 16, LEATHER, 84202, 1), 84203, tone(LEATHER, -12), 7, slope=1), 84204, tone(LEATHER, 12), 5),
            'brass': runs(BRASS, 84205, (-7, 0, 8), (10, 20)), 'paper': strokes(strokes(flat(16, 16, PAPER, 84206, 1), 84207, tone(PAPER, -7), 8), 84208, tone(PAPER, 6), 7),
            'blue': cloth(BLUE, 84210), 'red': cloth(RED, 84213), 'green': cloth(GREEN, 84216), 'cream': cloth(CREAM, 84219),
            'glass': strokes(flat(16, 16, GLASS, 84222, 1), 84223, tone(GLASS, 16), 5, (3, 5), -1), 'black': cloth(BLACK, 84224), 'white': cloth(WHITE, 84227),
            'cloth': sack, 'rope': twist(ROPE), 'steel': runs(STEEL, 84230, (-5, 0, 6), (10, 20)), 'ink': cloth(INK, 84231)}


# ------------------------------------------------------------------------------------------------ books and papers
def bound(s, key, base, spine, w, d, h, front=None):
    """The pictures of one bound volume: its spine written out, its upper cover with the spine's back edge as its first row, its leaves."""
    ink = {'c': base, 'l': tone(base, 14), 'd': tone(base, -16), 'n': tone(base, -26), 'Y': GILT, 'L': GILT_L, 'y': GILT_D, 'k': BLACK, 'K': tone(BLACK, 12)}
    s.put(key + '_spine', art(spine, ink))
    top = spine.strip().split('\n')[0].strip().replace('k', 'l').replace('K', 'l'); rows = [top, 'n' * w]
    for y in range(2, d):
        rows.append(''.join('l' if y == d - 1 and x in (0, w - 1) else 'd' if y == d - 1 or x in (0, w - 1) else 'c' for x in range(w)))
    im = art('\n'.join(rows), ink)
    if front:
        im.alpha_composite(art(front, ink), ((w - len(front.strip().split('\n')[0].strip())) // 2, 3))
    s.put(key + '_cover', im)


def volume(s, key, stuff, w, d, h, x, y, z, back=False, spin=None, leaves='leaves', board=.5):
    """A volume lying flat: two boards wider than the leaves between them, and the spine along the near side, or along the far one."""
    b = kit(s); t = '!' if back else ''; m = '#' + stuff; sp = {'spin': spin} if spin else {}
    z0, z1, zs = (z, z + d - 1, z + d - 1) if back else (z + 1, z + d, z)
    near = 'south' if back else 'north'
    leaf = (z0 + .5, z1) if back else (z0, z1 - .5)
    return [b(x, y, zs, x + w, y + h, zs + 1, m, **{near: key + '_spine', 'up': (t + key + '_cover', 0, 0)}, **sp),
            b(x, y, z0, x + w, y + board, z1, m, **{near: None}, **sp),
            b(x + .5, y + board, leaf[0], x + w - .5, y + h - board, leaf[1], leaves, up=None, down=None, **{near: None}, **sp),
            b(x, y + h - board, z0, x + w, y + h, z1, m, **{near: None, 'up': (t + key + '_cover', 0, 1)}, **sp)]


def leaves(s, w=12, h=3, key='leaves'):
    """The cut edges of the leaves between two boards: lines along the book, a shade apart."""
    s.put(key, art('\n'.join(('aaaaaaabaaaaaaaa'[:w], 'bbbabbbbbbbabbbb'[:w], 'aaaabaaaaaaaabaa'[:w])[:h]), {'a': PAPER, 'b': '#b9ac88'}))


BIG = 'lYllkkkkllYl\ncYcckYLkccYc\ndyddkkkkddyd'
NEXT = 'llYlYllllYYl\nccYcYccccYYc\nddydyddddyyd'
SMALL = 'lYlllYYlY\ndydddyydy'
TITLE = 'YYYYY\nccccc\ncYYYc'


@piece('books')
def books():
    out = {}
    for n, (big, second, paper, top) in enumerate(((('blue', BLUE), ('red', RED), ('#b3924f', '#7c5a2b', '#6b3a2c'), ('green', GREEN)),
                                                  (('leather', LEATHER), ('green', GREEN), ('#8d9a97', '#5f6d6d', '#39434a'), ('red', RED)),
                                                  (('green', GREEN), ('ink', INK), ('#a9593f', '#743626', '#d0bd92'), ('blue', BLUE)))):
        name = 'books' + (f'_{n}' if n else ''); s = Sheet(HOME + name, 32); b = kit(s); leaves(s)
        bound(s, 'big', big[1], BIG, 12, 9, 3); bound(s, 'next', second[1], NEXT, 12, 9, 3); bound(s, 'top', top[1], SMALL, 9, 7, 2, TITLE)
        c, cd, ct = paper
        s.put('paper_spine', art('ccttttttcc\nddttttttdd', {'c': c, 'd': cd, 't': ct}))
        s.put('paper_cover', dots(flat(10, 8, c, 84240 + n, 2), cd, *((x, 0) for x in range(10))))
        out[name] = (s, [*volume(s, 'big', big[0], 12, 9, 3, 2, 0, 3), *volume(s, 'next', second[0], 12, 9, 3, 1, 3, 2, back=True),
                         b(3, 6, 3, 13, 8, 11, 'leaves', north='paper_spine', up='paper_cover', down='paper_cover'),
                         *volume(s, 'top', top[0], 9, 7, 2, 3, 8, 3.5, spin=turn('y', -22.5 if n == 1 else 22.5, 7.5, 8, 7))], big[0])
    return out


@piece('hymnals')
def hymnals():
    s = Sheet(HOME + 'hymnals', 32); b = kit(s); leaves(s, 10, 1); plain = 'llllYYYlll\ndddddddddd'
    bound(s, 'low', BLACK, plain, 10, 7, 2); bound(s, 'mid', RED, plain, 10, 7, 2); bound(s, 'top', BLACK, 'llllYYYll\nddddddddd', 9, 6, 2, TITLE)
    for key, c in (('red', '#b2443a'), ('gold', GILT_L)):
        s.put(key, art('ab\nab\nba', {'a': c, 'b': tone(c, -22)}))
    lying = turn('y', 22.5, 8, 3, 7.5)
    # The ribbons fall from the leaves of the middle book over the back of the lowest.
    return {'hymnals': (s, [*volume(s, 'low', 'black', 10, 7, 1.5, 3, 0, 4), *volume(s, 'mid', 'red', 10, 7, 1.5, 4, 1.5, 4.5, back=True),
                            *volume(s, 'top', 'black', 9, 6, 1.3, 3.5, 3, 4.5, spin=lying, board=.4),
                            b(10, .25, 3.75, 11, 2.5, 4, 'red', down=None), b(11, 2, 3.75, 12, 2.5, 5, 'gold'), b(11, .75, 3.75, 12, 2, 4, 'gold')], 'black')}


PENS = {'i': '#6a6051', 'I': '#4b4338', 'p': '#d8ceb0', 'q': '#c3b795', 'r': '#98382f', 'R': '#b9584a'}


@piece('ink_papers')
def ink_papers():
    s = Sheet(HOME + 'ink_papers', 32); b = kit(s)
    s.put('letter', art('''
        pppppppq
        ppppiiip
        pppppppp
        piiipiip
        pppppppp
        piipiiip
        pppppppp
        piiiiipp
        pppppppp
        qpppppqq''', PENS))
    s.put('sheet', art('''
        ppppppp
        piiIiip
        ppppppp
        piIiiip
        ppppppp
        piiipip
        ppppppp
        pIipppp
        qppppqq''', PENS))
    glass = {'h': '#5b6a79', 'g': '#3a4652', 'k': '#262e37', 'd': '#1b2027'}
    s.put('well', art('''
        hhhg
        hgkk
        gkkd''', glass))
    s.put('shoulder', art('''
        hhhg
        hggk
        hggk
        gkkk''', glass))
    s.put('collar', art('Yy\nYy', {'Y': BRASS, 'y': tone(BRASS, -24)}))
    s.put('ink', art('YYYY\nYkky\nYkgy\nyyyy', {'Y': tone(BRASS, 18), 'y': BRASS, 'k': '#14161c', 'g': '#3c4658'}))
    s.put('shaft', art('rrrrRr', {'R': '#a65541', 'r': '#7e3d2c'}))
    s.put('nib', art('Yss', {'Y': GILT, 's': '#b1b6b3'}))
    sp = turn('y', 22.5, 10, 0, 7); pen = turn('y', -45, 9.5, .5, 7)
    boxes = [b(2, 0, 1, 10, .25, 11, '#paper', up='!letter', down=None), b(6.5, 0, 2.5, 13.5, .5, 11.5, '#paper', up='!sheet', down=None, spin=sp),
             b(1, 0, 11, 4, 2.5, 14, ('well', 0, 0), up='shoulder', down=None), b(1.5, 2.5, 11.5, 3.5, 3.5, 13.5, 'collar', up=('ink', 1, 1), down=None),
             b(6.5, .5, 6.5, 12.5, 1, 7, 'shaft', spin=pen), b(3.5, .5, 6.5, 6.5, 1, 7, 'nib', spin=pen)]
    return {'ink_papers': (s, boxes, 'paper')}


def rimmed(w, h, base, seed, lit=16, dark=-14):
    """A plate of metal or a board: its upper edge catches the light, its foot is in shade."""
    im = flat(w, h, base, seed, 1)
    for x in range(w):
        dots(im, tone(base, lit), (x, 0)); dots(im, tone(base, dark), (x, h - 1))
    return im


@piece('file_tray')
def file_tray():
    s = Sheet(HOME + 'file_tray', 48); b = kit(s, '#steel')
    s.put('sheet', art('''
        pppppsspp
        piiiisspp
        ppppppppp
        piiiiipip
        ppppppppp
        piipiiiip
        ppppppppp
        piiiprrRp
        qpppprRrq''', {**PENS, 's': '#8e9494'}))
    s.put('folder', dots(flat(12, 10, '#b99b62', 84250, 2), '#94773f', *((x, 0) for x in range(12))))
    s.put('stack', art('aaaabaaaabaa\nbbabbbabbbbb', {'a': PAPER, 'b': '#b9ac88'}))
    s.put('back', rimmed(14, 4, STEEL, 84251)); s.put('side', rimmed(12, 5, STEEL, 84252)); s.put('low', rimmed(6, 3, STEEL, 84253))
    s.put('foot', dots(flat(14, 2, STEEL, 84254, 1), tone(STEEL, -14), *((x, 1) for x in range(14))))
    boxes = [b(1, 0, 2, 15, 1, 14, ('foot', 0, 1), up='#steel', down='#steel'), b(1, 1, 7, 2, 5, 14, 'side', down=None), b(1, 1, 2, 2, 3, 7, 'low', down=None, south=None),
             b(14, 1, 7, 15, 5, 14, 'side', down=None), b(14, 1, 2, 15, 3, 7, 'low', down=None, south=None), b(2, 1, 13, 14, 5, 14, 'back', down=None, east=None, west=None),
             b(2, 1, 2, 5, 2, 3, ('back', 0, 0), down=None), b(11, 1, 2, 14, 2, 3, ('back', 0, 0), down=None),
             b(2.5, 1, 3, 13.5, 2, 12.5, 'stack', up='#paper', down=None), b(2.5, 2, 3.5, 13.5, 2.5, 12.5, '#blue', down=None),
             b(3, 2.5, 3.5, 13, 3, 12, 'stack', up='#paper', down=None), b(2.5, 3, 4, 13.5, 3.5, 12.5, 'folder', down=None),
             b(3.5, 3.5, 3.5, 12.5, 3.75, 12.5, '#paper', up='!sheet', down=None)]
    return {'file_tray': (s, boxes, 'steel')}


# ------------------------------------------------------------------------------------------------ the table and the kitchen
CHINA = {'l': '#dcd2b8', 'c': '#c8bb9c', 'd': '#a99b7b', 's': '#857860', 'G': GILT, 'g': GILT_D, 'b': '#5b7186', 'B': '#47596b', 't': '#7a4a28', 'T': '#94602f', 'k': '#4a4234'}


@piece('tea_set')
def tea_set():
    s = Sheet(HOME + 'tea_set', 32); b = kit(s, '#cream')
    W, w, D, e = tone(WOOD, 12), WOOD, tone(WOOD, -14), tone(WOOD, 26)
    top = Image.new('RGBA', (14, 12))
    for y in range(12):
        for x in range(14):
            rim = x in (0, 13) or y in (0, 11); shadow = not rim and (y == 1 or x == 1)
            dots(top, e if rim else D if shadow else (W if (y // 3 + (x > 6)) % 2 else w), (x, y))
    s.put('tray', top); s.put('edge', art('eeeeeeeeeeeeee\nDDDDDDDDDDDDDD', {'e': W, 'D': D}))
    s.put('grip', art('eeeeeeee\nekkkkkke', {'e': e, 'k': tone(WOOD, -34)}))
    s.put('pot', art('''
        lllccd
        lcbccd
        cbBbdd
        ccccds''', CHINA))
    s.put('lid', art('''
        lllcc
        lcccc
        lcccd
        cccdd''', CHINA))
    s.put('hood', art('''
        llllcc
        lccccc
        lccccd
        lccccd
        ccccdd''', CHINA))
    s.put('knob', art('G', CHINA)); s.put('spout', art('lcd\nccd', CHINA)); s.put('arm', art('lc\ncd', CHINA))
    s.put('cup', art('llcd\nbBbd', CHINA))
    s.put('tea', art('''
        lllc
        ltTc
        lttc
        cccd''', CHINA))
    s.put('saucer', art('''
        llllc
        lddsc
        ldssc
        lsssc
        ccccd''', CHINA))
    s.put('dish', art('ccccd', CHINA))
    boxes = [b(1, 0, 2, 15, 1, 14, 'edge', up='tray', down='#wood')]
    for x in (1, 14):
        boxes.append(b(x, 1, 4, x + 1, 2, 12, 'grip', east=('grip', 0, 1), west=('grip', 0, 1), up='#wood', down=None))
    # The pot stands behind, its spout to one side and its handle to the other; the cups before it, each on its saucer.
    boxes += [b(5, 1, 8, 11, 4, 13, 'pot', up='hood', down=None), b(5.5, 4, 8.5, 10.5, 4.5, 12.5, 'lid', down=None), b(7.5, 4.5, 10, 8.5, 5, 11, 'knob', down=None),
              b(2.5, 2, 10, 5.5, 3, 11, 'spout', spin=turn('z', -45, 5.5, 2, 10.5)), b(11, 3, 10, 13, 3.75, 11, 'arm', west=None), b(12, 1.5, 10, 13, 3, 11, 'arm', up=None), b(11, 1.5, 10, 12, 2.25, 11, 'arm', east=None, west=None)]
    for x in (2.5, 8.5):
        boxes += [b(x, 1, 2.5, x + 5, 1.5, 7.5, 'dish', up='saucer', down=None), b(x + .5, 1.5, 3, x + 4.5, 3.5, 7, 'cup', up='tea', down=None)]
    return {'tea_set': (s, boxes, 'cream')}


@piece('crock')
def crock():
    s = Sheet(HOME + 'crock', 48); b = kit(s, '#wood')
    glaze = {'l': '#8d6a45', 'c': '#74533a', 'd': '#5a3f2c', 'L': '#d8cdb0', 'C': '#c4b797', 'D': '#a69878', 'S': '#8a7d62', 'b': '#5b7186', 'B': '#4c6074'}
    s.put('front', art('''
        lllccd
        lccccd
        LCcCCD
        LCCCCD
        bbbbbB
        LCCCCD
        LCCCCD
        SSSSSS''', glaze))
    s.put('belly', art('''
        llllcccd
        llccccdd
        LLCCcCCD
        LLCCCCDD
        bbbbbbBB
        LCCCCCDD
        LCCCCCDD
        SSSSSSSS''', glaze))
    s.put('neck', art('lllcccd\nddddddd', glaze)); s.put('shoulder', flat(8, 6, '#7d5b40', 84260, 1)); s.put('ear', art('ll\ncd', glaze))
    lid = {'e': tone(WOOD, 22), 'W': tone(WOOD, 10), 'w': WOOD, 'D': tone(WOOD, -20)}
    s.put('lid', art('''
        eeeeeeeeee
        eWWWWWWWWe
        eWWWWwwWWe
        eDDDDDDDDe
        ewwwwwwwwe
        ewwWWWwwwe
        eDDDDDDDDe
        eWWWWWWWWe
        ewwwwWWWwe
        eeeeeeeeee''', lid))
    s.put('rim', art('WWWWwwwwWWWW\nDDDDDDDDDDDD', lid)); s.put('knob', art('ee\nWw', lid))
    boxes = [b(4, 0, 5, 12, 8, 11, 'belly', east=('belly', 1, 0), west=('belly', 1, 0), up='shoulder', down=None),
             b(5, 0, 4, 11, 8, 5, ('belly', 0, 0), north='front', up='shoulder', south=None, down=None), b(5, 0, 11, 11, 8, 12, ('belly', 0, 0), south=('belly', 1, 0), up='shoulder', north=None, down=None),
             b(4.5, 8, 4.5, 11.5, 10, 11.5, 'neck', up=None, down=None), b(3, 5, 7, 4, 7, 9, 'ear', east=None), b(12, 5, 7, 13, 7, 9, 'ear', west=None),
             b(4, 10, 4, 12, 11, 12, 'rim', up=('lid', 1, 1), down='#wood'), b(7, 11, 7, 9, 12, 9, 'knob', down=None),
             b(5, 10, 3, 11, 11, 4, 'rim', up=('lid', 2, 0), down='#wood', south=None), b(5, 10, 12, 11, 11, 13, 'rim', up=('lid', 2, 9), down='#wood', north=None),
             b(3, 10, 5, 4, 11, 11, 'rim', up=('lid', 0, 2), down='#wood', east=None), b(12, 10, 5, 13, 11, 11, 'rim', up=('lid', 9, 2), down='#wood', west=None)]
    return {'crock': (s, boxes, 'cream')}


@piece('dish_rack')
def dish_rack():
    s = Sheet(HOME + 'dish_rack', 48); b = kit(s, '#steel')
    hi, st, lo, dk = tone(STEEL, 34), tone(STEEL, 10), tone(STEEL, -14), tone(STEEL, -34)
    pan = Image.new('RGBA', (14, 14))
    for y in range(14):
        for x in range(14):
            rim = x in (0, 13) or y in (0, 13)
            dots(pan, hi if rim else dk if y == 1 or x == 1 else (lo if x % 2 else STEEL), (x, y))
    s.put('pan', pan); s.put('edge', art('h' * 14 + '\n' + 's' * 14, {'h': st, 's': lo}))
    s.put('wire', art('h' * 14 + '\n' + 's' * 14, {'h': hi, 's': st})); s.put('peg', art('h\ns\ns\nl', {'h': hi, 's': st, 'l': lo}))
    plate = {**CHINA, 'w': '#e4dcc6'}
    s.put('plate', art('''
        .lllccc.
        llbbbbcc
        lbwwwlbc
        lbwlllbc
        lbwllcbd
        ccbbbbdd
        .ccccdd.''', plate))
    s.put('foot', art('''
        .lllccc.
        lllccccc
        llddddcc
        lcdccldc
        lcdllldd
        cccccddd
        .cccddd.''', plate))
    s.put('brim', art('llllllll\ncccccccc', plate)); s.put('cup', art('sccd\nbbBd\nlccd', plate)); s.put('base', art('''
        cccd
        clsd
        clsd
        dddd''', plate)); s.put('ear', art('lc\nlc', plate))
    boxes = [b(1, 0, 1, 15, 1, 15, 'edge', up='pan', down='#steel')]
    for x in (1, 14):
        boxes += [b(x, 1, 1, x + 1, 4, 2, 'peg', down=None), b(x, 1, 14, x + 1, 4, 15, 'peg', down=None), b(x, 4, 1, x + 1, 5, 15, 'wire')]
    for x, z in ((3.5, 5.5), (3, 8.5), (3.5, 11.5)):
        boxes += [b(x, 2, z, x + 8, 7, z + .75, 'brim', north=('plate', 0, 1), south=('foot', 0, 1), east=('plate', 0, 1), west=('plate', 0, 1)),
                  b(x + 1, 7, z, x + 7, 8, z + .75, 'brim', north=('plate', 1, 0), south=('foot', 1, 0), down=None), b(x + 1, 1, z, x + 7, 2, z + .75, 'brim', north=('plate', 1, 6), south=('foot', 1, 6), up=None, down=None)]
    boxes += [b(10.5, 1, 2, 13.5, 4, 5, 'cup', up='base', down=None), b(9.5, 1.5, 3, 10.5, 3.5, 4, 'ear')]
    return {'dish_rack': (s, boxes, 'steel')}


@piece('vase')
def vase():
    s = Sheet(HOME + 'vase', 32); b = kit(s, '#cream')
    s.put('belly', art('''
        lllccd
        rgrrgr
        lccccd
        ccccdd''', {**CHINA, 'r': '#8a4a3c', 'g': '#6f7f58'}))
    s.put('neck', art('llcd\nlccd\nccdd', CHINA))
    s.put('mouth', art('llcc\nlkkc\nlkkc\ncccd', CHINA)); s.put('cap', art('''
        lllccc
        lccccd
        lccccd
        lccccd
        lccccd
        cccddd''', CHINA))
    bloom = {'g': '#4f6a3a', 'G': '#6b8a4a', 'd': '#3a5030', 'w': '#e2dfd0', 'W': '#c9c6b4', 'y': '#d0a63c', 'Y': '#a87f2a', 'r': '#a8493c', 'R': '#80352d', 'p': '#c37562'}
    s.put('stems', art('''
        ........
        .G....g.
        .g..G.gG
        G.g.g.g.
        GG.gg.gG
        .Gdgg.gG
        ..dggdG.
        ...ggd..''', bloom))
    s.put('leaves', art('''
        ........
        ..g...G.
        G.g..gG.
        GG.g.g..
        .Ggg.gGG
        .G.g.gG.
        ..dggd..
        ...gg...''', bloom))
    s.put('daisy', art('wwW\nwyw\nWww', bloom))
    s.put('petal', art('www\nWWW', bloom)); s.put('rose', art('pr\nrR', bloom)); s.put('rose_side', art('rr\nRR', bloom))
    boxes = [b(6, 0, 6, 10, 1, 10, 'neck', down=None), b(5, 1, 6, 11, 5, 10, 'belly', up='cap', down='#cream'), b(6, 1, 5, 10, 5, 6, ('belly', 1, 0), south=None, up='cap', down='#cream'), b(6, 1, 10, 10, 5, 11, ('belly', 1, 0), north=None, up='cap', down='#cream'),
             b(6.5, 5, 6.5, 9.5, 7, 9.5, 'neck', up=None, down=None), b(6, 7, 6, 10, 8, 10, 'neck', up='mouth', down='mouth')]
    for key, angle in (('stems', 45), ('leaves', -45)):
        plane = b(4, 7, 8, 12, 15, 8, None, north=key, south=key, only=('north', 'south'), spin=turn('y', angle, 8, 8, 8)); plane['shade'] = False; boxes.append(plane)
    for x, y, z in ((4.5, 13, 7), (8.5, 14, 6.5), (7, 11.5, 5.02)):
        boxes.append(b(x, y, z, x + 3, y + 1, z + 3, 'petal', up='daisy', down='daisy'))
    for x, y, z in ((9.75, 11.25, 8.25), (5.25, 10.75, 8.75), (7.25, 12.75, 8.98)):
        boxes.append(b(x, y, z, x + 2, y + 2, z + 2, 'rose_side', up='rose'))
    return {'vase': (s, boxes, 'cream', {'render': 'cutout'})}


@piece('bottles')
def bottles():
    s = Sheet(HOME + 'bottles', 32); b = kit(s, '#glass')
    g = {'h': '#8fae9c', 'g': GLASS, 'G': '#3f5b54', 'k': '#2c403c', 'r': '#8a4336', 'R': '#6d332a', 'p': '#cdbf9b', 'q': '#ab9c78', 'i': '#83745a', 'c': '#a98456', 'C': '#80603a', 'a': '#8b5a2c', 'A': '#6a4120', 'H': '#b98a4c', 'K': '#4c2e18'}
    s.put('wine', art('''
        hggG
        hggG
        rrrR
        ppqq
        iipq
        hgGk''', g))
    s.put('wine_back', art('''
        hggG
        hggG
        hggG
        hgGG
        hgGG
        hGGk''', g))
    s.put('shoulder', art('hgG\ngGG', g)); s.put('neck', art('hG\nhG', g)); s.put('cork', art('cC\nCC', g)); s.put('wine_top', art('hggG\ngGGG\ngGGG\nGGGk', g))
    s.put('drug', art('''
        HaaA
        rrrR
        ppqq
        iipq
        aAAK''', g))
    s.put('drug_side', art('''
        HaAA
        HaAA
        HaAA
        HAAK
        aAKK''', g))
    s.put('drug_top', art('HaaA\naAAA\nAAAK', g)); s.put('drug_neck', art('aA', g)); s.put('stopper', art('Ha\naA', g))
    blue = {'h': '#7f9ab4', 'b': '#4a6784', 'B': '#344b63', 'k': '#25374a'}
    s.put('jar', art('''
        hbB
        hbB
        hbB
        bBk''', blue)); s.put('jar_top', art('hbb\nbBB\nbBk', blue)); s.put('jar_neck', art('hB', blue))
    boxes = [b(9, 0, 8, 13, 6, 12, 'wine_back', north='wine', up='wine_top', down=None), b(9.5, 6, 8.5, 12.5, 7, 11.5, 'shoulder', up='wine_top', down=None), b(10, 7, 9, 12, 9, 11, 'neck', up='neck', down=None), b(10.25, 9, 9.25, 11.75, 10, 10.75, 'cork', down=None),
             b(2, 0, 8, 6, 5, 11, 'drug_side', north='drug', up='drug_top', down=None), b(3, 5, 8.5, 5, 6, 10.5, 'drug_neck', up=None, down=None), b(3, 6, 8.5, 5, 7, 10.5, 'stopper'),
             b(6, 0, 4, 9, 4, 7, 'jar', up='jar_top', down=None), b(6.5, 4, 4.5, 8.5, 5, 6.5, 'jar_neck', up=None, down=None), b(6.5, 5, 4.5, 8.5, 6, 6.5, 'cork')]
    return {'bottles': (s, boxes, 'glass')}


# ------------------------------------------------------------------------------------------------ what people take off and fold away
HIDE = {'l': '#6f5240', 'c': '#553d2e', 'd': '#3e2b20', 'k': '#1c1512', 'w': '#b8a684', 's': '#2a2521', 'S': '#3d3630', 'e': '#8a6a50'}


@piece('shoes')
def shoes():
    s = Sheet(HOME + 'shoes', 32); b = kit(s, '#leather')
    s.put('tip', art('elc\nsss', HIDE)); s.put('sole', art('SSSSS\nsssss', HIDE))
    s.put('vamp', art('''
        ellc
        lccd
        dddd
        lccd
        cccd''', HIDE))
    s.put('side', art('lcclc\nccddd', HIDE))
    s.put('quarter', art('''
        lllll
        cccwc
        ccddd''', HIDE))
    s.put('heel', art('lcd\nlcd', HIDE)); s.put('open', art('''
        lddc
        lkkc
        lkkc
        lkkc
        dccd''', HIDE)); s.put('back', art('llcd\nlccd', HIDE)); s.put('tongue', art('wW\ndd\nwW', {**HIDE, 'W': '#93825f'}))
    boxes = []
    for x, z in ((2, 3), (9, 1)):
        boxes += [b(x + .5, 0, z, x + 3.5, 2, z + 1, 'tip', up=('vamp', 0, 0), south=None, down=None), b(x, 0, z + 1, x + 4, 1, z + 6, ('sole', 0, 1), up=None, down=None),
                  b(x, 1, z + 1, x + 4, 2, z + 5, 'side', up=('vamp', 0, 1), north=('back', 0, 1), south=None, down='#leather'), b(x, 1, z + 5, x + 4, 3, z + 10, 'quarter', up='open', south='back', north='back', down='#leather'),
                  b(x, 0, z + 7, x + 4, 1, z + 10, ('sole', 0, 1), up=None, down=None), b(x + 1, 1.35, z + 2.5, x + 3, 1.85, z + 5.5, 'tongue', down=None, south=None, spin=turn('x', -22.5, x + 2, 1.35, z + 2.5))]
    return {'shoes': (s, boxes, 'leather')}


@piece('blanket')
def blanket():
    s = Sheet(HOME + 'blanket', 48); b = kit(s, '#cloth')
    wool = {'b': CLOTH, 'l': tone(CLOTH, 12), 'd': tone(CLOTH, -18), 'k': tone(CLOTH, -40), 'c': '#c5b792', 'C': '#a99b78', 'r': '#7d3b31', 'R': '#642e27', 'f': '#cfc3a1'}
    over = 'blcrclblcrcb'
    dark = str.maketrans({'b': 'd', 'l': 'd', 'c': 'C', 'r': 'R'})
    s.put('top', art('\n'.join([over] * 11), wool)); s.put('nose', art('\n'.join((over, over.translate(dark))), wool)); s.put('front', art('\n'.join((over, over.translate(dark), over.translate(dark))), wool))
    s.put('fold', art('\n'.join([over] * 2 + [over.translate(dark)] * 8), wool))
    s.put('side', art('''
        lbbbbblbbbb
        kkkkkkkkkbb
        bdddddddddd''', wool))
    s.put('flap', art('lbbbbbbb\ndddddddd', wool))
    boxes = [b(2, 0, 3, 14, 3, 13, 'side', north='front', south='front', up='top', down=None), b(2, .5, 2, 14, 2.5, 3, 'nose', east='side', west='side', south=None),
             b(2, 3, 3, 14, 6, 13, 'side', north='front', south='front', up='fold', down=None), b(2, 3.5, 2, 14, 5.5, 3, 'nose', east='side', west='side', south=None),
             b(2, 6, 6, 14, 7, 13, 'flap', north='nose', south='nose', up='top', down=None)]
    return {'blanket': (s, boxes, 'cloth')}


@piece('towels')
def towels():
    s = Sheet(HOME + 'towels', 48); b = kit(s, '#white')
    terry = {'w': '#dcded5', 'W': WHITE, 'd': '#b0b4ab', 'k': '#8b908a', 'b': '#4f687e', 'B': '#3c5164', 'l': '#6a849a'}
    over = 'wWwwWbwbWwwW'; dark = str.maketrans({'w': 'd', 'W': 'd', 'b': 'B'})
    s.put('top', art('\n'.join([over, over.replace('W', 'w')] * 5 + [over]), terry)); s.put('front', art('\n'.join((over, over.translate(dark))), terry))
    s.put('side', art('wwWwwwwWwwW\ndkkkkkkkkkd', terry))
    s.put('small', art('\n'.join(['llllll'] + ['bbbbbb'] * 3 + ['wwwwww', 'bbbbbb']), terry)); s.put('small_side', art('lbbbbB', terry))
    boxes = [b(2, 0, 2, 14, 2, 13, 'side', north='front', south='front', up='top', down=None), b(3, 2, 3, 14, 4, 13, 'side', north=('front', 0, 0), south=('front', 1, 0), up=('top', 1, 0), down=None),
             b(2, 4, 2.5, 13, 6, 12.5, 'side', north=('front', 1, 0), south='front', up='top', down=None), b(4, 6, 4, 10, 7, 10, 'small_side', up='small', down=None)]
    return {'towels': (s, boxes, 'white')}


@piece('satchel')
def satchel():
    s = Sheet(HOME + 'satchel', 48); b = kit(s, '#leather')
    hide = {'l': '#7a5a45', 'c': '#5f4534', 'C': '#553d2e', 'd': '#432f24', 'k': '#2c1f18', 'Y': GILT_L, 'y': GILT_D, 'n': '#8d6d52'}
    s.put('front', art('''
        llllllllll
        lccccccccd
        lccccccccd
        lccccccccd
        lnccccccnd
        .dnnnnnnd.''', hide))
    s.put('pouch', art('''
        kkkkkkkk
        cCCCCCCd
        cCCCCCCd
        dddddddd''', hide))
    s.put('side', art('''
        lcccccd
        lcccccd
        dCCCCCd
        dCCCCCd
        dCCCCCd
        dCCCCCd
        dCCCCCd
        dCCCCCd
        kkkkkkk''', hide))
    s.put('back', art('\n'.join(['llllllllll'] + ['lCCCCCCCCd'] * 2 + ['lnnnnnnnnd'] + ['lCCCCCCCCd'] * 4 + ['kkkkkkkkkk']), hide))
    s.put('top', art('\n'.join(['lccccccccd'] * 2 + ['lccccccccl'] * 3 + ['dddddddddd']), hide))
    s.put('belt', art('\n'.join(['mn'] * 7 + ['nd']), {**hide, 'm': '#9c7a5c'})); s.put('buckle', art('YYy\nYky', hide)); s.put('band', art('lcccccccc\nccccccccd', hide)); s.put('up', art('lc\nlc\nlc\nlc', hide))
    boxes = [b(3, 0, 5, 13, 9, 11, 'back', north='back', south='back', east='side', west='side', up='top', down=None), b(4, 0, 4, 12, 4, 5, ('pouch', 0, 0), south=None, down=None),
             b(3, 3, 3.5, 13, 9, 5, 'front', east=('side', 0, 0), west=('side', 0, 0), up='top', down='#leather', south=None)]
    boxes += [b(7, 1, 3, 9, 9, 3.5, 'belt', south=None), b(6.5, 3, 2.5, 9.5, 5, 3, 'buckle', south=None)]
    # The strap goes up from both ends and falls over the top.
    for x, a in ((3, -45), (12, 45)):
        boxes += [b(x, 9, 7, x + 1, 10, 9, 'up', down=None), b(x, 10, 7.1, x + 1, 12.25, 8.9, 'up', down=None, spin=turn('z', a, x + .5, 10, 8))]
    boxes.append(b(5, 11, 7, 11, 12, 9, 'band'))
    return {'satchel': (s, boxes, 'leather', {'render': 'cutout'})}


@piece('coat')
def coat():
    out = {}
    for n, (base, crumbs) in enumerate(((BLUE, 'blue'), ('#5d4a39', 'leather'), ('#4b5a43', 'green'), ('#643c3a', 'red'))):
        name = 'coat' + (f'_{n}' if n else ''); s = Sheet(HOME + name, 32); b = kit(s, '#black')
        w = {'l': tone(base, 22), 'c': base, 'd': tone(base, -14), 'k': tone(base, -32), 'K': tone(base, -46), 'Y': GILT_L}
        s.put('front', art('''
            cllKKllc
            cllKKllc
            ccllKlcd
            cdclKccd
            cdcYKcdd
            cdcckcdd
            cdcYkcdd
            cddckddd
            cdcYkcdd
            ddcckddk''', w))
        s.put('side', art('\n'.join(['ccd'] * 4 + ['cdd'] * 5 + ['ddk']), w))
        s.put('sleeve', art('''
            lcd
            lcd
            lcd
            ldd
            lcd
            lcd
            kkk''', w))
        s.put('collar', art('lKKl\nlKKl\nlKKc', w)); s.put('nape', art('lccd\nlcdd', w)); s.put('gap', art('llKKlc', w)); s.put('yoke', art('lllccccd\n' * 3, w)); s.put('dark', flat(8, 3, w['k'], 84270, 1))
        boxes = [b(7, 12.5, 15.5, 9, 15, 16, '#brass'), b(7.5, 13, 13.5, 8.5, 14, 15.5, '#brass'), b(7.5, 14, 13.5, 8.5, 15, 14.25, '#brass', down=None),
                 b(6, 12, 13.25, 10, 13.5, 15.5, 'nape', north='collar', south=None, up='dark', down=None), b(5, 11, 13.5, 11, 12, 16, 'yoke', north='gap', south=None, down=None),
                 b(4, 2, 13, 12, 11, 16, 'side', north='front', south=None, up='yoke', down='dark'),
                 b(3, 3, 12.5, 5, 10, 15, 'sleeve', up='yoke', down='dark'), b(11, 3, 12.5, 13, 10, 15, 'sleeve', up='yoke', down='dark')]
        out[name] = (s, boxes, crumbs)
    return out


# ------------------------------------------------------------------------------------------------ what they work with
@piece('rope_coil')
def rope_coil():
    s = Sheet(HOME + 'rope_coil', 32); b = kit(s)
    hemp = {'a': '#c8ac77', 'b': '#ac9061', 'k': '#806840', 'g': '#5f4c2e', 'G': '#483923', 'e': '#dcc697', 'A': '#9d8357', 'B': '#86704a'}
    # Two turns side by side and three one on another, a dark line between them, the strands laid aslant along each.
    s.put('over', art('aabkaabk\ngggggggg\nkaabkaab', hemp)); s.put('down', art('\n'.join(('agk', 'aga', 'eee', 'bab', 'kgb', 'aga')), hemp)); s.put('across', art('\n'.join(('kga', 'aga', 'agb', 'bgk')), hemp))
    s.put('out', art('aabkaabk\ngggggggg\nkaabkaab', hemp)); s.put('within', art('ABkAABkA\nGGGGGGGG\nkkBkkkBk', hemp)); s.put('tied', art('baeb\ngaeg\nkaeb', hemp)); s.put('end', art('bae\nkbe', hemp))
    boxes = [b(5, 0, 3, 11, 3, 6, None, up='over', north='out', south='within'), b(5, 0, 10, 11, 3, 13, None, up='over', south='out', north='within'),
             b(2, 0, 6, 5, 3, 10, None, up='across', west='out', east='within'), b(11, 0, 6, 14, 3, 10, None, up=('down', 0, 1), east='tied', west='within')]
    # The four corners are short lengths turned half way, a hair lower than the straight ones they run into.
    half, off = 1.5 * 2 ** .5, 1.5 / 2 ** .5
    for sx, sz in ((-1, -1), (1, -1), (-1, 1), (1, 1)):
        x, z = 8 + sx * (4.5 - off), 8 + sz * (3.5 - off)
        boxes.append(b(x - half, 0, z - 1.5, x + half, 2.95, z + 1.5, None, up='over', **{'north' if sz < 0 else 'south': 'out', 'south' if sz < 0 else 'north': 'within'}, spin=turn('y', 45 if sx == sz else -45, x, 0, z)))
    boxes.append(b(11.5, 0, 3, 14, 1, 4, 'end', west=None, down=None))
    return {'rope_coil': (s, boxes, 'rope')}


@piece('crate')
def crate():
    s = Sheet(HOME + 'crate', 64); b = kit(s, '#wood')
    w = {'l': tone(WOOD, 26), 'c': tone(WOOD, 12), 'd': tone(WOOD, -4), 'k': tone(WOOD, -22), 'n': '#8f8c86', 'p': tone(WOOD, 18), 'P': tone(WOOD, 2)}
    s.put('wall', art('''
        pPllllcllllcpP
        nPcccdccccccnP
        pP..........pP
        pPlllllllcllpP
        nPccccdcccccnP
        pP..........pP
        pPllcllllllcpP
        nPccccccdcccnP
        kkkkkkkkkkkkkk''', w))
    s.put('inner', art('\n'.join('d' * 14 if y in (0, 3, 6) else 'k' * 14 if y in (1, 4, 7, 8) else 'dd..........dd' for y in range(9)), w))
    straw = strokes(strokes(flat(14, 14, '#a58c52', 84280, 2), 84281, '#c4ab6c', 16, (2, 4)), 84282, '#7c6738', 14, (2, 3), 1)
    s.put('straw', straw)
    tin = {'l': '#67805c', 'c': GREEN, 'd': '#36442f', 'k': '#2a3524', 'p': '#cdbf9b', 'q': '#ab9c78', 'r': '#8a4336', 's': '#9aa09c', 'S': '#747b78'}
    s.put('tin', art('''
        sssS
        lccd
        pppq
        rrrr
        pppq
        lccd''', tin)); s.put('tin_top', art('sssS\nsSSS\nsSSS\nSSSS', tin))
    paper = {'p': '#b99b6c', 'l': '#cdb084', 'd': '#957a4e', 't': '#7a5c36', 'w': '#ddd2b6', 'i': '#83745a'}
    s.put('parcel_top', art('''
        ltppptp
        ltppptp
        ptwwptp
        ptwiptd
        ptppptd
        ptpddtd''', paper))
    s.put('parcel', art('''
        ltppptp
        ptppptd
        dtpddtd''', paper))
    s.put('apple', art('oa\naA', {'o': '#c56a58', 'a': '#9c3f35', 'A': '#742c27'})); s.put('bung', art('cC\nCC', {'c': '#a98456', 'C': '#80603a'})); s.put('neck', art('hg\nhg\nhG', {'h': '#8fae9c', 'g': GLASS, 'G': '#3f5b54'}))
    boxes = [b(1, 0, 1, 15, 9, 2, 'wall', south='inner', down=None), b(1, 0, 14, 15, 9, 15, 'inner', south='wall', down=None, east='#wood', west='#wood'),
             b(1, 0, 2, 2, 9, 14, ('inner', 1, 0), west=('wall', 1, 0), north=None, south=None, down=None), b(14, 0, 2, 15, 9, 14, ('inner', 1, 0), east=('wall', 1, 0), north=None, south=None, down=None),
             b(2, 0, 2, 14, 7, 14, 'straw', down=None), b(3, 7, 6, 10, 10, 12, 'parcel', up='parcel_top', down=None), b(9.5, 7, 3, 13.5, 13, 7, 'tin', up='tin_top', down=None),
             b(4, 7, 3, 6, 9, 5, 'apple', down=None), b(6.5, 7, 3.5, 8.5, 9, 5.5, 'apple', down=None), b(11, 7, 9, 13, 11, 11, 'neck', up=None, down=None), b(11.25, 11, 9.25, 12.75, 12, 10.75, 'bung', down=None)]
    return {'crate': (s, boxes, 'wood', {'render': 'cutout'})}


@piece('feed_sack')
def feed_sack():
    s = Sheet(HOME + 'feed_sack', 48); b = kit(s, '#cloth')
    jute = {'l': tone(CLOTH, 20), 'c': tone(CLOTH, 6), 'd': tone(CLOTH, -12), 'D': tone(CLOTH, -24), 'k': tone(CLOTH, -36), 'K': tone(CLOTH, -54), 'p': '#cbbf9a', 'q': '#b5a884', 'r': '#8d4a3b', 'R': '#743a2e', 'i': '#75674c'}
    s.put('body', art('''
        lccccccccd
        lccccccccd
        lccccccccd
        cccccccccd
        cccccccccd
        dddddddddk''', jute))
    # The mill's print is on the cloth itself, before and behind.
    s.put('print', art('''
        crrrrrRd
        cpppppqd
        ciiipiqd
        cpppppqd
        drrrrrRd''', jute))
    s.put('seam', art('''
        llclkccc
        lcccdccd
        lccckccd
        ccccdccd
        ddcckcdd''', jute))
    s.put('ledge', art('lcclcclc', jute))
    # The cloth slopes up to the cord in folds, narrower row by row; the cloth below shows in the creases at the corners.
    slope = art('''
        lcdcclccdc
        .ccdclcdc.
        ..cdcldc..''', jute)
    across = slope.transpose(Image.TRANSPOSE)
    s.put('slope_north', slope); s.put('slope_south', slope.rotate(180)); s.put('slope_west', across); s.put('slope_east', across.transpose(Image.FLIP_LEFT_RIGHT))
    s.put('crease', art('llllllll', jute)); s.put('gathered', art('\n'.join(('lcdclc', 'cddddd', 'dddddc', 'cddddd', 'lddddc', 'cdcldd')), jute))
    s.put('cord', art('abba', {'a': '#c8ac77', 'b': '#a88b5b'})); s.put('mouth', art('Dkkd\nkKkk\nkkKk\ndkkD', jute))
    s.put('ruffle', art('ccdlcd\n.kdkc.', jute)); s.put('lining', art('kDkdkd\n.KKkK.', jute))
    boxes = [b(3, 0, 3, 13, 6, 13, 'body', up='#cloth', down=None), b(4, 1, 2, 12, 6, 3, ('body', 1, 1), north='print', south=None, up='ledge'), b(4, 1, 13, 12, 6, 14, ('body', 1, 1), south='print', north=None, up='ledge'),
             b(2, 1, 4, 3, 6, 12, 'seam', east=None, up='#cloth'), b(13, 1, 4, 14, 6, 12, 'seam', west=None, up='#cloth'), b(4, 6, 4, 12, 7, 12, 'crease', up=None, down=None), b(5, 7, 5, 11, 8, 11, 'crease', up='gathered', down=None), b(6, 8, 6, 10, 9, 10, 'cord', up='mouth', down=None)]
    long = 2 * 2 ** .5; over = 3 - long
    boxes += [b(3, 6, 3, 13, 6, 3 + long, None, up='slope_north', only=('up',), spin=turn('x', -45, 8, 6, 3)), b(3, 6, 13 - long, 13, 6, 13, None, up=('slope_south', 0, over), only=('up',), spin=turn('x', 45, 8, 6, 13)),
              b(3, 6, 3, 3 + long, 6, 13, None, up='slope_west', only=('up',), spin=turn('z', 45, 3, 6, 8)), b(13 - long, 6, 3, 13, 6, 13, None, up=('slope_east', over, 0), only=('up',), spin=turn('z', -45, 13, 6, 8))]
    # Above the cord the mouth stands open.
    boxes += [b(5, 9, 6, 11, 11, 6, None, north='ruffle', south='lining', only=('north', 'south'), spin=turn('x', -22.5, 8, 9, 6)), b(5, 9, 10, 11, 11, 10, None, south='ruffle', north='lining', only=('north', 'south'), spin=turn('x', 22.5, 8, 9, 10)),
              b(6, 9, 5, 6, 11, 11, None, west='ruffle', east='lining', only=('east', 'west'), spin=turn('z', 22.5, 6, 9, 8)), b(10, 9, 5, 10, 11, 11, None, east='ruffle', west='lining', only=('east', 'west'), spin=turn('z', -22.5, 10, 9, 8))]
    return {'feed_sack': (s, boxes, 'cloth', {'render': 'cutout'})}


@piece('tools')
def tools():
    s = Sheet(HOME + 'tools', 48); b = kit(s, '#wood')
    w = {'l': tone(WOOD, 30), 'c': tone(WOOD, 14), 'd': WOOD, 'k': tone(WOOD, -24), 'n': '#8f8c86', 'h': '#c39b66', 'H': '#a67e4b', 'g': '#80603a',
         's': '#9ea4a2', 'S': '#7b8280', 't': '#5a6160', 'T': '#434948', 'w': '#c2c7c4', 'r': '#a5462f', 'R': '#7c3222', 'y': GILT, 'Y': GILT_D}
    s.put('long', art('''
        llllllllllllll
        cnccccdccccncc
        dddddcddddddkd''', w))
    s.put('end', art('''
        lllllllll
        cckkkkkcc
        ddddddddd''', w))
    s.put('floor', art('\n'.join(['kkkkkkkkkkkk'] + ['kddddcdddddd', 'kddcddddddcd'] + ['kkkkkkkkkkkk'] + ['kdddddddcddd', 'kdcddddddddd'] + ['kkkkkkkkkkkk'] + ['kddddddcdddd', 'kddcdddddddd']), w))
    s.put('ash', art('hhhhHhhh\nHHgHHHHg', w)); s.put('head', art('StT\ntTT', w)); s.put('head_top', art('ws\nSt\nSt', w)); s.put('claw', art('St\ntT', w))
    s.put('shank', art('wssssss\nSSStSSS', w)); s.put('jaw', art('wsS\nsSS\nSSt', w)); s.put('eye', art('wsS\nskS\nSSt', w))
    s.put('grip', art('rrrRrR\nRRRRRR', w)); s.put('ferrule', art('yY\nYY', w)); s.put('blade', art('swww\nSSss', w))
    boxes = [b(2, 0, 3, 14, 2, 12, None, up='floor', down='#wood'), b(1, 0, 2, 15, 3, 3, 'long', down=None), b(1, 0, 12, 15, 3, 13, 'long', down=None), b(1, 0, 3, 2, 3, 12, 'end', north=None, south=None, down=None), b(14, 0, 3, 15, 3, 12, 'end', north=None, south=None, down=None),
             # The hammer lies along the tray, its head across it.
             b(3, 2, 4, 5, 4, 7, 'head', up='head_top', down=None), b(3, 2.5, 7, 5, 3.5, 8.5, 'claw', north=None), b(5, 2.5, 5, 13, 3.5, 6, 'ash', up='ash', down='ash', west=None),
             b(6, 2, 9.5, 11, 2.75, 10.5, 'shank', up='shank', down=None), b(4, 2, 8.75, 6, 3, 11.25, 'jaw', up='jaw', down=None), b(3, 2, 8.75, 4, 3, 9.5, 'jaw', down=None), b(3, 2, 10.5, 4, 3, 11.25, 'jaw', down=None), b(11, 2, 9, 13.5, 3, 11, 'eye', up='eye', down=None)]
    chisel = turn('y', 22.5, 10, 2, 7.75)
    boxes += [b(9, 2, 7, 13, 3.25, 8.25, 'grip', up='grip', down=None, spin=chisel), b(8, 2, 7.1, 9, 3, 8.1, 'ferrule', up='ferrule', down=None, spin=chisel), b(5.5, 2, 7.1, 8, 2.5, 8.1, 'blade', up='blade', down=None, spin=chisel)]
    return {'tools': (s, boxes, 'wood')}


@piece('dustpan')
def dustpan():
    s = Sheet(HOME + 'dustpan', 32); b = kit(s, '#steel')
    c = {'w': tone(STEEL, 40), 'l': tone(STEEL, 20), 'c': STEEL, 'd': tone(STEEL, -18), 'k': tone(STEEL, -42), 'f': '#a89b84', 'F': '#83775f', 'h': tone(WOOD, 34), 'H': tone(WOOD, 16), 'g': WOOD, 'G': tone(WOOD, -18), 'b': '#39342e', 'B': '#23201d', 'x': '#524b42'}
    s.put('pan', art('''
        kddddddw
        dcccccfw
        dccclfcw
        dccccFfw
        dccccccw
        dddddddw''', c))
    s.put('rim', art('llllllll\ndddddddd', c)); s.put('shaft', art('lllllk\ncccccd', c))
    s.put('bristle', art('xBbxBbxBbx\nBbBBbBBbBB', c)); s.put('back', art('hhhhhhhhh\nHgHHHgHHH', c)); s.put('handle', art('hhhHhG\ngggggG', c))
    boxes = [b(1, 0, 8, 8, .5, 12, None, up='!pan', north=None, south=None, west='rim', down='#steel'), b(1, 0, 7, 9, 1.5, 8, 'rim', down=None), b(1, 0, 12, 9, 1.5, 13, 'rim', down=None), b(8, 0, 8, 9, 2, 12, 'rim', north=None, south=None, down=None),
             b(9, 1, 9.5, 15, 1.75, 10.5, 'shaft', up='shaft', west=None),
             b(1.5, 0, 4, 9.5, 1, 6, 'bristle', up=None, down=None), b(1, 1, 4, 10, 2, 6, 'back', down='#black'), b(10, 1, 4.5, 15, 2, 5.5, 'handle', west=None)]
    return {'dustpan': (s, boxes, 'steel')}


@piece('medical_tray')
def medical_tray():
    s = Sheet(HOME + 'medical_tray', 48); b = kit(s, '#steel')
    hi, st, lo, dk = tone(STEEL, 58), tone(STEEL, 28), tone(STEEL, 10), tone(STEEL, -14)
    plate = Image.new('RGBA', (14, 12))
    for y in range(12):
        for x in range(14):
            rim = x in (0, 13) or y in (0, 11)
            dots(plate, hi if rim else dk if y == 1 or x == 1 else lo, (x, y))
    s.put('plate', plate); s.put('edge', art('h' * 14 + '\n' + 'd' * 14, {'h': st, 'd': dk}))
    c = {'H': '#b98a4c', 'a': '#8b5a2c', 'A': '#6a4120', 'K': '#4c2e18', 'w': '#dcdfd6', 'W': '#c3c7be', 'v': '#a2a79f', 'V': '#8b9088', 'r': '#9a4034', 'R': '#7c3026',
         'e': '#e4e8e5', 'S': '#9ba2a0', 'k': '#6d7371', 'b': '#2f2b28', 'B': '#1f1c1a', 'g': '#6f9384', 'G': '#52756a', 'n': '#5c645f'}
    s.put('bottle', art('''
        HaaA
        rrrR
        wwwW
        aAAK''', c)); s.put('bottle_top', art('HaaA\naAAA\nAAAK', c)); s.put('cap', art('wW\nWv', c))
    # The bandage stands on its end, so that one sees how it is wound.
    s.put('wound', art('''
        .wwW.
        wvvvW
        wvnvW
        wwvvW
        .WWW.''', c)); s.put('roll', art('wwvWW\nwwvWW\nWWvvv', c))
    s.put('drape', art('\n'.join(['ggggggg'] + ['GGGGGGG'] * 8 + ['ggggggg']), c)); s.put('hem', art('G' * 10, c))
    # Open: two black rings, the rivet, and the blades apart.
    s.put('scissors', art('''
        bbb.bbb
        b.b.b.b
        bbB.bbB
        ..B.B..
        ...k...
        ..e.S..
        ..e.S..
        ..e.S..
        .e...S.''', c))
    boxes = [b(1, 0, 2, 15, 1, 14, 'edge', up='plate', down='#steel'), b(7, 1, 3, 14, 1.25, 13, 'hem', up='drape', down=None), b(7, 1.5, 3.5, 14, 1.5, 12.5, None, up='scissors', only=('up',)),
             b(2.5, 1, 9.5, 6.5, 5, 12.5, 'bottle', up='bottle_top', down=None), b(3.5, 5, 10, 5.5, 6, 12, 'cap', down=None),
             b(2, 1, 4, 7, 4, 7, 'roll', up=('wound', 0, 1), down=None), b(3, 1, 3, 6, 4, 4, ('roll', 1, 0), up=('wound', 1, 0), down=None, south=None), b(3, 1, 7, 6, 4, 8, ('roll', 1, 0), up=('wound', 1, 4), down=None, north=None)]
    return {'medical_tray': (s, boxes, 'steel', {'render': 'cutout'})}


# ------------------------------------------------------------------------------------------------ what stands and hangs in their rooms
# Pleated linen on a brass foot. The block knows whether its lamp burns (SceneDetailBlock.LIT): lit, the shade glows from within, brightest round
# the bulb; put out, it is dull linen. It had looked the same either way.
LAMPS = {'lit': {'t': '#bd8545', 'a': '#ffe9b0', 'b': '#f6d58e', 'c': '#e7bb6e', 'd': '#cf9c51', 'w': '#fff6d6', 'W': '#ffe7a8'},
         'dark': {'t': '#837156', 'a': '#c9bc9e', 'b': '#b8aa8c', 'c': '#a69879', 'd': '#8f8265', 'w': '#c9c8bd', 'W': '#a9a99f'}}


@piece('table_lamp')
def table_lamp():
    out = {}
    for name, look in {'table_lamp': 'lit', 'table_lamp_off': 'dark'}.items():
        s = Sheet(HOME + name, 48); b = kit(s, '#brass'); g = LAMPS[look]
        brass = {'l': tone(BRASS, 34), 'c': BRASS, 'd': tone(BRASS, -26), 'k': tone(BRASS, -52)}
        s.put('low', art('''
            cbababbabc
            cbababbabc
            dcbcbccbcd
            tttttttttt''', g)); s.put('high', art('''
            tttttttt
            dbababbd
            cbababbc''', g))
        s.put('low_in', art('''
            cbaaaaaabc
            cbaawwaabc
            dcbaaaabcd
            dddddddddd''', g)); s.put('high_in', art('''
            ddccccdd
            cbaaaabc
            cbaaaabc''', g)); s.put('hem', art('t' * 10, g)); s.put('hem_side', art('\n'.join('t' * 8), g)); s.put('bulb', art('wW\nww', g)); s.put('foot', art('llllccdd\nccccddkk', brass))
        s.put('dish', art('''
            llllllcc
            lccccccd
            lcddddcd
            lcddddcd
            lcddddcd
            lcddddcd
            cccccccd
            ccdddddk''', brass)); s.put('stem', art('ld\nld\nlk\nld', brass)); s.put('knop', art('llcd\ncddk', brass))
        boxes = [b(4, 0, 5, 12, 1, 11, 'foot', up=('dish', 0, 1), down=None), b(5, 0, 4, 11, 1, 5, 'foot', up=('dish', 1, 0), down=None, south=None), b(5, 0, 11, 11, 1, 12, 'foot', up=('dish', 1, 7), down=None, north=None),
                 b(7, 1, 7, 9, 3, 9, 'stem', up=None, down=None), b(6, 3, 6, 10, 5, 10, 'knop', up='dish', down='dish'), b(7, 5, 7, 9, 9, 9, 'stem', down=None)]
        light = []
        # The shade is open below and above, and there is the bulb in it.
        for y0, y1, r, q, key in ((8, 12, 5, 4, 'low'), (12, 15, 4, 3.5, 'high')):
            for n, (x0, z0, x1, z1) in {'north': (8 - r, 8 - r, 8 + r, 8 - q), 'south': (8 - r, 8 + q, 8 + r, 8 + r), 'west': (8 - r, 8 - q, 8 - q, 8 + q), 'east': (8 + q, 8 - q, 8 + r, 8 + q)}.items():
                within = {'north': 'south', 'south': 'north', 'west': 'east', 'east': 'west'}[n]; edge = 'hem' if n in ('north', 'south') else 'hem_side'; sides = {n: (key, 0 if n in ('north', 'south') else r - q, 0), within: (key + '_in', 0 if n in ('north', 'south') else r - q, 0), 'up': edge, 'down': edge}
                if n in ('north', 'south'):
                    sides |= {'west': (key, 0, 0), 'east': (key, 0, 0)}
                light.append((b(x0, y0, z0, x1, y1, z1, None, **sides), 11))
        light.append((b(7, 9, 7, 9, 11, 9, 'bulb', down=None), 15))
        for e, n in light:
            if look == 'lit':
                e['shade'] = False; e['neoforge_data'] = {'block_light': n, 'sky_light': 0}
            boxes.append(e)
        out[name] = (s, boxes, 'brass')
    return out


@piece('clock')
def clock():
    s = Sheet(HOME + 'clock', 32); b = kit(s, '#wood')
    w = {'L': tone(WOOD, 44), 'l': tone(WOOD, 26), 'c': tone(WOOD, 8), 'd': tone(WOOD, -14), 'C': tone(WOOD, -4), 'p': '#d8ceb0', 'q': '#c2b591', 's': '#a3956f', 'k': '#2b2724'}
    s.put('face', art('''
        ...lLLl...
        .lLskksqd.
        .Lsppppqc.
        lsppppppqd
        LkppppppkC
        LkppppppkC
        lsppppppqd
        .cqppppqd.
        .dqqkkqcd.
        ...dCCd...''', w))
    s.put('hand', art('k\nk\nk', w)); boxes = []
    # A round case, a row or two at a time; a quarter past eleven.
    for y0, y1, r in ((12, 13, 2), (10, 12, 4), (6, 10, 5), (4, 6, 4), (3, 4, 2)):
        boxes.append(b(8 - r, y0, 13, 8 + r, y1, 16, '#wood', north=('face', 5 - r, 13 - y1), south=None))
    boxes += [b(7.5, 8, 12.5, 8.5, 10.5, 13, 'hand', south=None, spin=turn('z', -22.5, 8, 8, 13)), b(4.25, 7.6, 12.6, 8, 8.4, 13, '#black', south=None), b(7.5, 7.5, 12, 8.5, 8.5, 12.75, '#brass', south=None),
              b(7.5, 13, 15, 8.5, 14, 16, '#brass', south=None)]
    return {'clock': (s, boxes, 'wood')}


VIEWS = (
    # A lake among hills, a birch on the near bank.
    ('''
     ssssssSSss
     sshhsssSss
     shhHHssHhh
     HHHHHHHHHH
     aaAaaaaAaa
     ggaaaAaagg
     gGgggagGgg''', {'s': '#a9bcc0', 'S': '#c9cfc6', 'h': '#7f9088', 'H': '#5f7569', 'a': '#7b9aa6', 'A': '#a3bac0', 'g': '#66794a', 'G': '#4d5f38'}),
    # A white house on a rise, a tree beside it.
    ('''
     sssssssSSs
     sSSsrrrsss
     ssttrrrrss
     stTTwkwwss
     ggTTwwwkgg
     ggDggpggGg
     gGggppgggG''', {'s': '#b7bba4', 'S': '#cfceb8', 'r': '#7a4a3b', 'w': '#cdc6b2', 'k': '#4c4a42', 't': '#6c7f4e', 'T': '#4f6239', 'D': '#5c452f', 'g': '#8a9058', 'G': '#6f7644', 'p': '#b39f72'}),
    # The sea under a low sun, one sail.
    ('''
     eeeeeEEeee
     eeewEEEEee
     feewwEEfff
     ffwwwffyff
     nnnmnnyynn
     nNnnnNnynN
     nnNnnnnnnn''', {'e': '#c79a6a', 'E': '#e3c18a', 'f': '#a9765a', 'w': '#ddd3bb', 'm': '#4a3527', 'n': '#4f6b7a', 'N': '#6f8a95', 'y': '#c9a673'}),
    # Snow on two mountains, dark firs before them.
    ('''
     bbbbbbbbbb
     bbbwbbbbbb
     bbwwWbbwbb
     bwwMWWwwWb
     wMMMMMMMWM
     MfMMMfMMMf
     ffffMffffF''', {'b': '#8fa3b0', 'w': '#dfe2dc', 'W': '#aab4b7', 'M': '#66757d', 'f': '#3f5446', 'F': '#2f4035'}))


@piece('frame')
def frame():
    out = {}
    for n, (view, inks) in enumerate(VIEWS):
        name = 'frame' + (f'_{n}' if n else ''); s = Sheet(HOME + name, 32); b = kit(s, '#wood')
        w = {'L': tone(WOOD, 50), 'l': tone(WOOD, 30), 'c': tone(WOOD, 12), 'd': tone(WOOD, -10), 'k': tone(WOOD, -28), 'Y': GILT_L, 'y': GILT_D}
        s.put('view', art(view, inks)); s.put('rail', art('llllllllllll\ncccccccccccc', w)); s.put('foot', art('cccccccccccc\ndddddddddddd', w)); s.put('stile', art('\n'.join(['lc'] * 9), w))
        boxes = [b(2, 11, 14, 14, 12, 16, 'rail', south=None), b(2, 3, 14, 14, 4, 16, 'foot', south=None), b(2, 4, 14, 3, 11, 16, 'stile', south=None, up=None, down=None), b(13, 4, 14, 14, 11, 16, 'stile', south=None, up=None, down=None),
                 b(3, 4, 15, 13, 11, 15, None, north='view', only=('north',)), b(7.5, 13, 15, 8.5, 14, 16, '#brass', south=None),
                 b(3.8, 13.25, 15.25, 8, 13.6, 15.75, '#rope', south=None, spin=turn('z', 22.5, 8, 13.6, 15.5)), b(8, 13.25, 15.25, 12.2, 13.6, 15.75, '#rope', south=None, spin=turn('z', -22.5, 8, 13.6, 15.5))]
        out[name] = (s, boxes, 'wood')
    return out


@piece('toys')
def toys():
    s = Sheet(HOME + 'toys', 48); b = kit(s, '#wood')
    c = {'r': '#9c4338', 'R': '#7a332b', 'o': '#b9594a', 'O': '#cf7a68', 'g': '#5b7349', 'G': '#465a38', 'l': '#75905f', 'b': '#4f6c86', 'B': '#3d556b', 'h': '#6d8ba4', 'y': '#c79c43', 'Y': '#a17b2f', 'e': '#ddb963',
         'w': '#d9cdae', 'W': '#b9ab88', 'k': '#26221e', 'K': '#3b3530', 'n': '#8b8a80', 's': '#a9bcc0', 'S': '#8399a0'}
    s.put('wheel', art('KKk\nKnk\nkkk', c)); s.put('cab', art('''
        oorr
        rssR
        rSSR
        rrrR''', c)); s.put('cab_side', art('''
        orr
        ssr
        SSr
        rrR''', c)); s.put('bed', art('eyyyy\nyYYYY', c)); s.put('roof', art('ooo\norr\norr\nrrr', c))
    s.put('ball', art('''
        .or.
        orrR
        wwwW
        .RR.''', c)); s.put('ball_top', art('''
        .oo.
        oOor
        ooor
        .rr.''', c))
    s.put('block_g', art('lll\nlwG\ngGG', c)); s.put('block_b', art('hwh\nbwb\nBWB', c)); s.put('block_y', art('eee\nrrR\nyyY', c)); s.put('block_y_top', art('eee\neyy\neyY', c))
    # A truck with a block in its bed; two blocks one on the other; a ball before them.
    boxes = [b(6, 2, 5, 9, 6, 8.5, 'cab_side', west='cab', east='cab', up='roof', down='#red'), b(9, 2, 5, 14, 4, 8.5, 'bed', up='#wood', down='#red', west=None, east='bed')]
    for x in (6.25, 10.5):
        boxes += [b(x, 0, 4.25, x + 3, 3, 5, 'wheel'), b(x, 0, 8.25, x + 3, 3, 9, 'wheel')]
    boxes += [b(10, 4, 5.25, 13, 7, 8.25, 'block_y', up='block_y_top', down=None), b(2, 0, 6, 5, 3, 9, 'block_b', down=None), b(2.5, 3, 6, 5.5, 6, 9, 'block_g')]
    boxes += [b(3, 0, 3, 5, 4, 5, ('ball', 1, 0), up=('ball_top', 1, 1), down=None), b(3, 1, 2, 5, 3, 3, ('ball', 0, 1), north=('ball', 1, 1), south=None, up=('ball_top', 1, 0), down='#red'), b(3, 1, 5, 5, 3, 6, ('ball', 0, 1), north=None, south=('ball', 1, 1), up=('ball_top', 1, 3), down='#red'),
              b(2, 1, 3, 3, 3, 5, ('ball', 1, 1), east=None, north=('ball', 3, 1), south=('ball', 0, 1), up=('ball_top', 0, 1), down='#red'), b(5, 1, 3, 6, 3, 5, ('ball', 1, 1), west=None, north=('ball', 0, 1), south=('ball', 3, 1), up=('ball_top', 3, 1), down='#red')]
    return {'toys': (s, boxes, 'red')}


# ------------------------------------------------------------------------------------------------ all of them
def main():
    pictures = {f'block/detail_{k}': im for k, im in materials().items()}; data = {}; looks = {k: ['detail_' + k] for k in ROOM}
    for kind, draw in PIECES.items():
        looks[kind] = []
        for name, (sheet, boxes, crumbs, *more) in draw().items():
            used = sorted({f['texture'][1:] for e in boxes for f in e['faces'].values()} - {'s', crumbs})
            m = redrawn.model(sheet, boxes, **{k: NS + 'block/detail_' + k for k in (crumbs, *used)}, **(more[0] if more else {}))
            lo, hi = reach(boxes); room = ROOM[kind]
            assert all(lo[i] >= room[i] - 1e-6 and hi[i] <= room[i + 3] + 1e-6 for i in range(3)), (name, 'reaches past its room', lo, hi, room)
            assert abs(hi[2] - 16) < 1e-6 if kind in ON_WALL else abs(lo[1]) < 1e-6, (name, 'touches neither the ground nor its wall', lo, hi)
            pictures[sheet.name] = sheet.image(); data[f'models/block/detail_{name}.json'] = m; looks[kind].append('detail_' + name)
    data['blockstates/scene_detail.json'] = {'variants': states(looks)}
    redrawn.finish(__doc__, 'scene_details', pictures, data, 'the small things of some thirty stories')


def reach(boxes):
    """How far a piece goes each way, a turned box by its corners."""
    at = [flicker.placed((x, y, z), e.get('rotation')) for e in boxes for x in (e['from'][0], e['to'][0]) for y in (e['from'][1], e['to'][1]) for z in (e['from'][2], e['to'][2])]
    return [min(p[i] for p in at) for i in range(3)], [max(p[i] for p in at) for i in range(3)]


def states(looks):
    out = {}
    for facing, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270)):
        for kind, models in looks.items():
            every = [{'model': f'{NS}block/{m}', **({'y': y} if y else {})} for m in models]; key = f'facing={facing},kind={kind}'
            if kind == 'table_lamp':
                out[key + ',lit=true'], out[key + ',lit=false'] = every
                continue
            for look, weight in zip(every, OFTEN.get(kind, ())):
                look['weight'] = weight
            out[key] = every[0] if len(every) == 1 else every
    return out


if __name__ == '__main__':
    main()

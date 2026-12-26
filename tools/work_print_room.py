"""Work print, 0.4.830: the shop's fittings and the walls round them (docs/WORK_PRINT_0_4_203.md).

Most of them were a box of one color with a mark or two on its front: the cart, the editing table, the mixing desk, the microphone, the
bench, the bin, the telephone. Here each is built of its parts, a pixel of its sheet to a pixel of the model, every one with its front to
the north: shelves have what stands on them, plates carry film, a flap is a flap. draw_work_print_art.py writes all of it out with the
rest of the shop; the suit, its form and the camera are in work_print_figures.py.
"""
import random
import work_print_cases as cases
from PIL import Image
from draw_cold_room_art import shade
from redrawn import NS, Sheet, art, flat, mix, model, part
from work_print_figures import bump, dot

HOME = 'block/work_print/'
# Black to white steel, beige plastic, paper, red, blue, amber, green, wood, carton, film.
INK = {'h': '#121316', 'k': '#1d1e22', 'K': '#2a2c31', 'g': '#3a3d44', 'G': '#50545d', 's': '#696e78', 'S': '#8b9098', 'w': '#b4b9c1', 'W': '#e2e5e9',
       'B': '#93876a', 'b': '#b0a482', 'c': '#cbc0a0', 'C': '#dfd6bb', 'q': '#c6bda5', 'p': '#e2dbc8', 'P': '#f3eede', 'r': '#a3302a', 'R': '#cf4a3c', 'n': '#345c93', 'N': '#5c89bd',
       'y': '#d99a3c', 'Y': '#f0cf7c', 'e': '#2b5a3a', 'E': '#58d468', 'D': '#3b2a1e', 'd': '#573f2d', 't': '#735439', 'T': '#8a6747', 'u': '#80643f', 'a': '#9a7a50', 'A': '#b09064',
       'm': '#2e211b', 'M': '#6e4429', 'f': '#a8683a'}


def box(s, x0, y0, z0, x1, y1, z1, all_=None, spin=None, only=None, **faces):
    return part(s, (x0, y0, z0), (x1, y1, z1), all_, spin=spin, only=only, **faces)


def turned(x, y, z, axis, angle):
    return {'origin': [x, y, z], 'axis': axis, 'angle': angle}


def pic(rows):
    return art(rows, INK)


def steel(w, h, base, seed, rim=20):
    """Painted sheet steel: a light line where the sheet is folded over, a little darker toward the foot and along its right side."""
    rnd = random.Random(seed); im = Image.new('RGBA', (w, h))
    for y in range(h):
        for x in range(w):
            im.putpixel((x, y), shade(base, rnd.randint(-2, 2) - round(8 * y / max(1, h - 1)) + (rim if y == 0 and h > 1 else rim // 2 if x == 0 and w > 2 else -10 if x == w - 1 and w > 2 else 0)))
    return im


def grain(w, h, base, seed, along='x', strips=0):
    """Wood: long streaks a shade apart along the board; with `strips`, boards of that width glued side by side."""
    rnd = random.Random(seed); im = Image.new('RGBA', (w, h)); n, m = (h, w) if along == 'x' else (w, h)
    for i in range(n):
        board = random.Random(seed + 97 * (i // strips)).randint(-9, 9) if strips else 0; k = board + rnd.randint(-5, 5)
        for j in range(m):
            if rnd.random() < .16:
                k = board + rnd.randint(-6, 6)
            im.putpixel((j, i) if along == 'x' else (i, j), shade(base, k - (9 if strips and i % strips == strips - 1 else 0)))
    return im


def edged(im, light=16, dark=-14):
    """The picture as a board of its own: a light upper and left edge, a dark lower and right one."""
    for x in range(im.width):
        bump(im, x, 0, light); bump(im, x, im.height - 1, dark)
    for y in range(1, im.height - 1):
        bump(im, 0, y, light // 2); bump(im, im.width - 1, y, dark // 2)
    return im


def disc(s, x, y, z, size, tall, side, top, cut=1, up=True):
    """A round thing lying flat: a wide box and two narrow ones beside it, one round picture over all three."""
    a = {'only': tuple(f for f in ('north', 'south', 'east', 'west', 'up') if up or f != 'up')}
    return [box(s, x + cut, y, z, x + size - cut, y + tall, z + size, side, up=(top, cut, 0), **a),
            box(s, x, y, z + cut, x + cut, y + tall, z + size - cut, side, up=(top, 0, cut), only=tuple(f for f in a['only'] if f != 'east')),
            box(s, x + size - cut, y, z + cut, x + size, y + tall, z + size - cut, side, up=(top, size - cut, cut), only=tuple(f for f in a['only'] if f != 'west'))]


# ------------------------------------------------------------------------------------------------ materials
# 0.4.840: every wet tile of the ceiling had the same oval, and half of them were laid turned, so that their steel missed their neighbors'. Three stains of
# different shape and size instead, none of them turned: E and e are the brown line where the water dried, F the paper just inside it, f the rest that was wet.
STAINS = (((2, 5), ('...EEee.....', '.eeFFFFe....', 'EFfffffFee..', 'EFffffffFFe.', 'eFfffffffffE', '.eFfffffffFE', '..eFFfffFFe.', '....eeEEe...')),
          ((9, 3), ('.EE..', 'EFFe.', 'eFffe', '.eFfE', '..eE.')),
          ((4, 3), ('....eEe.', '..eEFfFE', '.EFffffE', '.eFffffe', 'eFfffFe.', 'EFffffe.', 'EFfffFe.', '.eFfFE..', '..EEe...')))


def ceiling(stained=0):
    """A suspended tile in its grid of white steel, pinholed so finely that it only looks soft. Under a leak, one of the three that have been wet."""
    im = flat(16, 16, '#dad5c8', 31, 1); rnd = random.Random(32)
    for x in range(2, 16, 2):
        for y in range(2, 16, 2):
            if rnd.random() < .55:
                bump(im, x + rnd.randint(0, 1), y, -9)
    if stained:
        (x0, y0), rows = STAINS[stained - 1]
        for y, row in enumerate(rows, y0):
            for x, c in enumerate(row, x0):
                if c != '.':
                    dot(im, x, y, mix('#dad5c8', '#a98b57', {'E': .55, 'e': .38, 'F': .26, 'f': .16}[c]))
    for i in range(16):
        dot(im, i, 0, '#b3aea2'); dot(im, 0, i, '#b3aea2')
    for i in range(1, 16):
        bump(im, i, 1, 8); bump(im, 1, i, 8)
    return im


def concrete(cracked=False):
    """A poured floor, worn even: soft clouds a shade or two apart, a pit here and there; now and then a slab with a crack across it."""
    im = flat(16, 16, '#8a8783', 41, 1); rnd = random.Random(44 if cracked else 42)
    for _ in range(9):
        cx, cy, r, k = rnd.randrange(16), rnd.randrange(16), rnd.choice((2.2, 3.1, 3.8)), rnd.choice((-4, -3, 3, 4))
        for y in range(16):
            for x in range(16):
                dx, dy = min(abs(x - cx), 16 - abs(x - cx)), min(abs(y - cy), 16 - abs(y - cy))
                if dx * dx + dy * dy <= r * r:
                    bump(im, x, y, k)
    for x, y in ((3, 5), (11, 2), (8, 12)) if not cracked else ((13, 13),):
        bump(im, x, y, -16)
    if cracked:
        for x, y in ((0, 9), (1, 9), (2, 8), (3, 8), (4, 7), (5, 7), (6, 7), (7, 6), (8, 6), (8, 5), (9, 4), (10, 4), (11, 3), (6, 8), (6, 9), (7, 10)):
            bump(im, x, y, -30)
    return im


def wall():
    """The shop's wall panels: cream gone yellow, tongue and groove, a groove every eight pixels."""
    im = Image.new('RGBA', (16, 16)); rnd = random.Random(21)
    for x in range(16):
        k = (-24, 7, 2, 0, -1, 1, 0, -3)[x % 8] + rnd.randint(-1, 1)
        for y in range(16):
            im.putpixel((x, y), shade('#d3c8ab', k + (rnd.randint(-2, 2) if x % 8 else 0)))
    return im


def carpet():
    """Carpet tiles, eight pixels a side, each laid a quarter turn from the next; the confetti in them has been walked flat."""
    im = Image.new('RGBA', (16, 16)); rnd = random.Random(12)
    for y in range(16):
        for x in range(16):
            lie = (x if (x // 8 + y // 8) % 2 else y) % 2
            im.putpixel((x, y), shade('#1f2a44', (2 if (x // 8 + y // 8) % 2 else -2) + (2 if lie else -1) + rnd.randint(-1, 1)))
    for x, y, c in ((2, 3, '#93404f'), (3, 3, '#93404f'), (11, 1, '#3a7374'), (6, 9, '#a88a3e'), (14, 6, '#655488'), (14, 7, '#655488'), (1, 12, '#3a7374'), (9, 13, '#93404f'), (12, 11, '#a88a3e'), (13, 11, '#a88a3e'), (5, 14, '#655488'), (8, 5, '#3a7374')):
        dot(im, x, y, c)
    return im


def pegboard():
    """Brown hardboard with a hole every four pixels; the light catches the lower edge of each."""
    im = flat(16, 16, '#7d6146', 51, 2)
    for y in range(2, 16, 4):
        for x in range(2, 16, 4):
            dot(im, x, y, '#33271c'); bump(im, x, y + 1, 12)
    return im


def plywood(seed=71, patched=False):
    """A sheet of plywood: the grain in long low streaks, a joint along one side; in some a patch let in where a knot was."""
    im = grain(16, 16, '#a98a60', seed); rnd = random.Random(seed + 1)
    for y in range(1, 15):
        if rnd.random() < .5:
            x0 = rnd.randint(0, 9)
            for x in range(x0, x0 + rnd.randint(4, 7)):
                bump(im, x, y, -9)
    for x, y in ((9, 6), (10, 6), (8, 7), (9, 7), (10, 7), (11, 7), (9, 8), (10, 8)) if patched else ():
        dot(im, x, y, shade('#b99a6c', 0))
    for x in range(16):
        bump(im, x, 15, -20)
    return im


def paper():
    """The film's hallway: a sprig and a lozenge by turns, set half a drop apart, the ground gone the color of tea."""
    im = flat(16, 16, '#a99a7b', 361, 2)
    sprig = ((0, 0), (-1, 1), (1, 1), (0, 2), (0, 3), (-1, 3), (1, 4), (0, 4))
    for ox, oy in ((3, 1), (11, 9)):
        for i, (x, y) in enumerate(sprig):
            dot(im, ox + x, oy + y, '#7c4f40' if i == 0 else '#8a5c49' if i < 3 else '#6b6a4c')
    for ox, oy in ((11, 2), (3, 10)):
        for x, y in ((0, 0), (-1, 1), (1, 1), (0, 2)):
            dot(im, ox + x, oy + y, '#bfb08f')
    for y in range(16):
        bump(im, 7, y, 5); bump(im, 15, y, 5)
    return im


def batten():
    """The back of a flat: bare ply on two battens."""
    im = plywood(74)
    for y in range(16):
        for x, k in ((2, 14), (3, 4), (4, -20), (11, 14), (12, 4), (13, -20)):
            dot(im, x, y, shade('#b7935f', k - (4 if y % 5 == 0 else 0)))
    return im


# ------------------------------------------------------------------------------------------------ the shop floor
def returns():
    """The returns bin: folded sheet steel on four feet, open at the top, a foam pad to drop on. In it nothing, the tape, or the stained one."""
    s = Sheet(HOME + 'returns', 48)
    s.put('front', pic("""
        wwwwwwwwwwww
        SssssssssssG
        SsPPPPPPPPsG
        SsPRRRRRRPsG
        SsppppppppsG
        SspkkkpkkpsG
        SsqqqqqqqqsG
        GGGGGGGGGGGg
        SsgGgGgGgGsG
        SssssssssssG
        gggggggggggg"""))
    side = steel(12, 11, '#666b74', 131)
    for x in (4, 7):
        for y in range(2, 10):
            bump(side, x, y, -16); bump(side, x + 1, y, 10)
    s.put('side', side); s.put('in', steel(12, 7, '#33363c', 132, 8)); s.put('rim', flat(12, 12, '#a9aeb7', 133, 2)); s.put('foot', flat(2, 1, '#1d1e22', 134, 1))
    pad = flat(10, 10, '#3e4046', 135, 1)
    for x in range(10):
        for y in range(10):
            bump(pad, x, y, 8 if (x + y) % 4 == 0 else -8 if (x + y) % 4 == 2 else 0)
    s.put('pad', pad)
    s.put('tape', pic("""
        GGGGGGG
        GhhGhhG
        GhwGwhG
        GhhGhhG
        kkkkkkk""")); s.put('tapeside', pic("""
        GgggggG
        kkkkkkk"""))
    ring = s.pictures['tape'].copy()
    for x, y in ((2, 0), (3, 0), (4, 0), (1, 1), (5, 1), (0, 2), (6, 2), (1, 3), (5, 3), (2, 4), (3, 4), (4, 4)):
        dot(ring, x, y, '#8b8064')
    s.put('ring', ring)
    base = [box(s, x, 0, z, x + 2, 1, z + 2, 'foot', only=('north', 'south', 'east', 'west')) for x in (2.5, 11.5) for z in (2.5, 11.5)]
    base += [box(s, 2, 1, 2, 14, 5, 14, north=('front', 0, 7), south=('side', 0, 7), east=('side', 0, 7), west=('side', 0, 7), down=('rim', 0, 0), up=None),
             box(s, 3, 4, 3, 13, 5, 13, only=('up',), up='pad'),
             box(s, 2, 5, 2, 14, 12, 3, north='front', south='in', east='side', west='side', up='rim'),
             box(s, 2, 5, 13, 14, 12, 14, north='in', south='side', east='side', west='side', up='rim'),
             box(s, 2, 5, 3, 3, 12, 13, 'side', east='in', up='rim', only=('east', 'west', 'up')),
             box(s, 13, 5, 3, 14, 12, 13, 'side', west='in', up='rim', only=('east', 'west', 'up'))]
    tape = lambda top: [box(s, 4.5, 5, 5.5, 11.5, 6.25, 10.5, 'tapeside', up='!' + top, only=('north', 'south', 'east', 'west', 'up'), spin=turned(8, 5, 8, 'y', 22.5))]
    return s, {'returns_0': base, 'returns_1': base + tape('tape'), 'returns_2': base + tape('ring')}


def phone():
    """A beige desk telephone: a sloped row of keys, the line's own lamp, the handset across its rest and the coil of its cord."""
    s = Sheet(HOME + 'phone', 32)
    keys = pic("""
        CCCCCCCC
        cgCgCgcr
        cccccccc
        cgCgCgcB
        bbbbbbbb""")
    lit = keys.copy(); dot(lit, 7, 1, '#ff6a4c'); dot(lit, 6, 1, '#e8a088')
    s.put('keys', keys); s.put('keys_lit', lit); s.put('body', steel(8, 7, '#c3b896', 151, 14)); s.put('grip', pic("""
        CCCCCCCCCC
        cccccccccc
        bbbbbbbbbb""")); s.put('end', pic("""
        CCc
        ccb
        bbB""")); s.put('coil', pic("""
        bBbB
        BbBb
        bBbB
        BbBb"""))
    def look(k):
        return [box(s, 4, 0, 4.5, 12, 1.25, 11.5, 'body', only=('north', 'south', 'east', 'west', 'up')),
                box(s, 4, .6, 4.7, 12, 1.6, 9.2, 'body', spin=turned(8, .6, 4.7, 'x', -22.5), up='!' + k),
                box(s, 4, 1.25, 8, 12, 3.4, 11.5, 'body', only=('north', 'south', 'east', 'west', 'up')),
                box(s, 5.2, 3.4, 9, 6.4, 4.2, 11, 'end', only=('north', 'south', 'east', 'west')), box(s, 9.6, 3.4, 9, 10.8, 4.2, 11, 'end', only=('north', 'south', 'east', 'west')),
                box(s, 5, 4.2, 9.4, 11, 5.4, 10.8, 'grip'), box(s, 3, 3, 8.6, 5, 5.4, 11.4, 'end'), box(s, 11, 3, 8.6, 13, 5.4, 11.4, 'end'),
                box(s, 12.2, 0, 7, 13.2, 1, 11, 'coil'), box(s, 12.2, 1, 10, 13.2, 3, 11, 'coil', only=('north', 'south', 'east', 'west'))]
    return s, {'phone_0': look('keys'), 'phone_1': look('keys_lit')}


def counter(till):
    """The counter: two panels under an overhanging top, a black kick set back at the floor. Behind it, on the clerk's side, tapes to go back on the wall and
    the bags and rolls below them. The till is the older one (0.4.220), standing on it."""
    s = Sheet(HOME + 'counter', 48); wood = '#6a4c35'
    front = grain(16, 13, wood, 91)
    for x0 in (0, 8):
        for y in range(13):
            for x in range(8):
                e = min(x, 7 - x, y, 12 - y)
                bump(front, x0 + x, y, -16 if e == 0 else 12 if e == 1 and (x == 6 or y == 11) else -22 if e == 1 else 0)
    s.put('front', front); s.put('side', edged(grain(16, 13, wood, 92), 10, -12)); s.put('kick', flat(16, 2, '#17181b', 93, 1)); s.put('top', edged(flat(16, 16, '#c4bca8', 95, 2), 4, -8))
    s.put('lip', pic("""
        CCCCCCCCCCCCCCCC
        bbbbbbbbbbbbbbbb""")); s.put('dark', grain(16, 13, '#33251a', 94))
    s.put('board', grain(16, 13, '#5a4130', 96)); s.put('spines', pic("""
        kKkKkkKkKk
        prpnpphprp
        kKkKkkKkKk
        kKkhkkKkKk""")); s.put('spinetop', pic("""
        KkKkkKkKkh
        KkKkkKkKkh
        KkKkkKkKkh
        KkKkkKkKkh
        KkKkkKkKkh
        KkKkkKkKkh""")); s.put('bags', pic("""
        AAAAAA
        aaaaaa
        uuuuuu
        aaaaaa""")); s.put('roll', pic("""
        PPPp
        Pqqp
        Pqqp
        pppq"""))
    s.put('carton', pic("""
        AAAAAAA
        AaaPPaA
        AaaPraA
        uuuuuuu""")); s.put('cartontop', pic("""
        kPkpkPk
        kKkKkKk
        kKkKkKk
        kPkhkpk
        kKkKkKk""")); s.put('flatpile', pic("""
        kPPrPkK
        KkkkkkK
        kPnPPkK
        KkkkkkK
        kPPPPkK""")); s.put('index', pic("""
        CCCCCC
        cgccgc
        bbbbbb""")); s.put('indextop', pic("""
        PpPpPp
        cccccc
        PpPpPp
        cccccc""")); s.put('mug', pic("""
        RRr
        RRr
        RRr""")); s.put('coffee', flat(3, 3, '#2e211b', 97, 1))
    body = [box(s, 0, 14.5, 0, 16, 16, 16, 'lip', up='top', down=('dark', 0, 0), only=('north', 'south', 'east', 'west', 'up')), box(s, 0, 14.5, 0, 16, 14.5, 1, only=('down',), down='lip'),
            box(s, 0, 1.5, 1, 16, 14.5, 3, 'side', north='front', south='dark', only=('north', 'south', 'east', 'west')), box(s, 0, 0, 2, 16, 1.5, 15, 'kick', only=('north', 'south', 'east', 'west')),
            box(s, 0, 1.5, 3, .5, 14.5, 16, 'side', east='dark', only=('south', 'east', 'west')), box(s, 15.5, 1.5, 3, 16, 14.5, 16, 'side', west='dark', only=('south', 'east', 'west')),
            box(s, .5, 1.5, 3, 15.5, 2.5, 16, 'board', only=('south', 'up', 'down')), box(s, .5, 8, 3, 15.5, 9, 15.5, 'board', only=('south', 'up', 'down'))]
    seen = {'only': ('south', 'east', 'west', 'up')}
    tapes = [box(s, 2, 9, 9, 12, 13, 15, 'spinetop', south='spines', east=('spinetop', 0, 0), west=('spinetop', 0, 0), **seen), box(s, 2, 2.5, 8, 8, 6.5, 14, 'bags', up=('board', 2, 2), **seen), box(s, 10, 2.5, 10, 14, 5.5, 13, 'roll', **seen)]
    returned = [box(s, 1.5, 9, 9, 8.5, 14, 14, 'flatpile', up=('spinetop', 1, 0), **seen), box(s, 9.5, 9, 10, 15, 11, 14.5, 'flatpile', up=('spinetop', 1, 0), **seen), box(s, 5, 2.5, 9, 12, 6.5, 14, 'carton', up='cartontop', **seen)]
    cards = [box(s, 3, 9, 10.5, 9, 12, 14.5, 'index', up='indextop', **seen), box(s, 10.5, 9, 11, 13.5, 12, 14, 'mug', up='coffee', **seen), box(s, 13.5, 9.75, 12.25, 14.5, 11.25, 12.75, 'mug', **seen), box(s, 1.5, 2.5, 8.5, 8.5, 6.5, 13.5, 'carton', up=('board', 1, 1), **seen), box(s, 9, 2.5, 9.5, 15, 6.5, 14.5, 'bags', up=('board', 2, 2), **seen)]
    out = {'counter_0': body + tapes, 'counter_0b': body + returned, 'counter_0c': body + cards}
    for i in (1, 2):
        out[f'counter_{i}'] = body + tapes + till(i)
    return s, out


def lit(e):
    """A sign with its lamp on behind it."""
    e['shade'] = False; e['neoforge_data'] = {'block_light': 15, 'sky_light': 0}
    return e


def gondola():
    """Between the two middle runs of tapes: a frame at their backs and, at each end of the run, a small display of what has just come in."""
    s = Sheet(HOME + 'gondola', 48); cases.on_sheet(s, cases.DISPLAY)
    s.put('top', edged(grain(16, 16, '#57473a', 83, 'y', 5), 0, 0)); s.put('back', edged(grain(16, 16, '#4b3c30', 85, 'x', 4), 8, -10))
    s.put('ledge', pic("""
        TTTTTTTTTTTTTTTT
        dddddddddddddddd""")); s.put('new', pic("""
        RRRRRRRRRRRRRRRR
        rPrrPrPPPrPrrrPr
        rPPrPrPrrrPrrrPr
        rPrPPrPPrrPrPrPr
        rPrrPrPrrrPPrPPr
        rPrrPrPPPrPrrrPr
        rrrrrrrrrrrrrrrr"""))
    es = [box(s, 0, 0, 0, 16, 16, 16, 'back', up='top'), box(s, 0, .25, -2, 16, 1.25, 0, 'ledge'), lit(box(s, 0, 8.75, -.4, 16, 15.75, 0, 'new', only=('north', 'up', 'down')))]
    for i, name in enumerate(cases.DISPLAY):
        es += cases.case(s, name, cases.left(i), 1.25, -1.5, 1)
    return s, {'shelf_3': es}


def section():
    """The lit boxes over the shelves: CULT on one wall, NEW on the other."""
    out = {}
    for i, rows in enumerate(("""
            RRRRRRRRRRRRRRRR
            RrrrrrrrrrrrrrrR
            rPPPrPrPrPrrPPPr
            rPrrrPrPrPrrrPrr
            rPrrrPrPrPrrrPrr
            rPrrrPrPrPrrrPrr
            rPPPrPPPrPPPrPrr
            rrrrrrrrrrrrrrrr""", """
            RRRRRRRRRRRRRRRR
            RrrrrrrrrrrrrrrR
            rPrrPrPPPrPrrrPr
            rPPrPrPrrrPrrrPr
            rPrPPrPPrrPrPrPr
            rPrrPrPrrrPPrPPr
            rPrrPrPPPrPrrrPr
            rrrrrrrrrrrrrrrr""")):
        s = Sheet(HOME + f'section_{i}', 32); s.put('sign', pic(rows)); s.put('edge', flat(16, 1, '#7c241f', 192, 2))
        s.put('case', grain(16, 8, '#3a3d42', 193, 'x', 2))
        out[f'section_{i}'] = (s, [box(s, 0, 4, 14, 16, 12, 16, 'case', north=None, south=None), lit(box(s, 0, 4, 13.75, 16, 12, 14, 'edge', north='sign', south=None, east=('sign', 0, 0), west=('sign', 0, 0)))])
    return out


def tube():
    """A strip light on the suspended ceiling: two tubes under a white tray. Lit, or with a tube gone and the other going."""
    s = Sheet(HOME + 'tube', 32); s.put('tray', edged(flat(14, 6, '#d3d3ca', 201, 2), 8, -14)); s.put('lit', pic("""
        WPPPPPPPPPPPW
        pPPPPPPPPPPPp""")); s.put('dim', pic("""
        ggqqpppppqqsg
        ggsqqqqqqqsgg""")); s.put('dead', pic("""
        KgSSSSSSSSSgK
        KgsssssssssgK""")); s.put('cap', pic("""
        wwww
        SSSS
        SSSS
        ssss"""))
    out = {}
    for i, looks in enumerate((('lit', 'lit'), ('dim', 'dead'))):
        es = [box(s, 1, 15.25, 5, 15, 16, 11, 'tray', up=None), box(s, 1, 14, 6, 1.5, 15.25, 10, 'cap', up=None), box(s, 14.5, 14, 6, 15, 15.25, 10, 'cap', up=None)]
        for k, z in enumerate((6.4, 8.6)):
            e = box(s, 1.5, 14.1, z, 14.5, 15.1, z + 1, looks[k], only=('north', 'south', 'down', 'up'))
            if looks[k] != 'dead':
                e['shade'] = False; e['neoforge_data'] = {'block_light': 15 if i == 0 else 11, 'sky_light': 0}
            es.append(e)
        out[f'tube_{i}'] = es
    return s, out


def ledger():
    """The returns ledger, open on the counter with a pen across it, the read half of it thicker than the rest."""
    s = Sheet(HOME + 'ledger', 32); s.put('cover', edged(flat(11, 9, '#5a2326', 336, 2), 14, -10)); s.put('leaves', pic("""
        qpqpqpqp
        cqcqcqcq""")); s.put('left', pic("""
        PPPPp
        PkkkP
        PPPPp
        PssPp
        PPPPp
        PsssP
        PPPPp
        PsspP""")); s.put('right', pic("""
        pPPPP
        pkkPP
        pPPPP
        psssP
        pPPPP
        pnnPP
        pPPPP
        pPPPP""")); s.put('pen', pic("""
        kkkkY"""))
    return s, {'ledger_0': [box(s, 2.5, 0, 3.5, 13.5, .5, 12.5, 'cover', down=None), box(s, 3, .5, 4, 8, 1.75, 12, 'leaves', up='!right', down=None), box(s, 8, .5, 4, 13, 1.25, 12, 'leaves', up='!left', down=None),
                            box(s, 5, 1.75, 7, 10, 2.25, 7.6, 'pen', spin=turned(7.5, 1.75, 7.3, 'y', 45), down=None)]}


def card():
    """The rental card on the counter's rubber mat, the shop's pen beside it."""
    s = Sheet(HOME + 'card', 16); s.put('mat', edged(flat(10, 8, '#2b3a33', 346, 1), 10, -8)); s.put('card', pic("""
        RRRRRRR
        PPPPPPP
        PsssPsP
        PPPPPPP
        PnNnnPP""")); s.put('edge', flat(7, 1, '#cfc7b3', 347, 2)); s.put('pen', pic("""
        r
        r
        r
        r
        K"""))
    return s, {'card_0': [box(s, 3, 0, 4, 13, .25, 12, 'mat', down=None), box(s, 5, .25, 5.4, 12, .6, 10.4, 'edge', up='!card', down=None), box(s, 3.6, .25, 5.5, 4.2, .85, 10.5, up='pen', only=('up',)), box(s, 3.6, .25, 5.5, 4.2, .85, 10.5, 'edge', only=('north', 'south', 'east', 'west'))]}


def poster():
    """A poster in the shop's snap frame: upright, as posters are, so that its foot is in the cell below."""
    s = Sheet(HOME + 'poster_frame', 32); s.put('rail', steel(16, 2, '#8b9098', 398, 16)); s.put('stile', steel(2, 20, '#8b9098', 399, 16))
    out = {}
    for i in range(4):
        picture = box(s, 1.5, 0, 15.6, 14.5, 14.5, 15.6, only=('north',), north='#p'); picture['from'][1] = -5.5; picture['faces']['north']['uv'] = [0, 0, 13, 10]
        out[f'poster_{i}'] = [box(s, .5, 14.5, 15.25, 15.5, 15.5, 16, 'rail', south=None), box(s, .5, -6.5, 15.25, 15.5, -5.5, 16, 'rail', south=None),
                              box(s, .5, -5.5, 15.25, 1.5, 14.5, 16, 'stile', only=('north', 'east', 'west')), box(s, 14.5, -5.5, 15.25, 15.5, 14.5, 16, 'stile', only=('north', 'east', 'west')), picture]
    return s, out


# ------------------------------------------------------------------------------------------------ the back room
def deck(loaded, light):
    """The front of a tape deck: a flap that stands in when a tape is behind it, a clock, a row of keys."""
    im = pic("""
        GggggggggggwG
        khhhhhhhkhhhk
        kSkSkSkkkkkkk""")
    if loaded:
        for x in range(1, 8):
            dot(im, x, 1, '#5d616b' if x in (1, 7) else '#d9d2be' if 2 < x < 6 else '#3a3d44')
    for x, on in ((9, 1), (10, 0), (11, 1)):
        dot(im, x, 1, (light if on else '#1d3a25') if loaded else ('#2b5a3a' if on else '#16261b'))
    if light != '#58d468':
        dot(im, 11, 2, '#ff5a40')
    return im


def cart():
    """The set's cart: steel posts on casters, three shelves, two decks one on the other, and below them the shop's own tapes and the lead."""
    s = Sheet(HOME + 'cart', 48)
    s.put('shelf', edged(steel(16, 16, '#565b64', 241, 0), 14, -10)); s.put('edge', pic("""
        SSSSSSSSSSSSSSSS""")); s.put('post', steel(2, 15, '#6a6f79', 242, 10)); s.put('wheel', pic("""
        kKk
        KwK"""))
    s.put('case', edged(flat(13, 13, '#26272c', 243, 1), 12, -8)); s.put('vent', pic("""
        GGGGGGGGGGGGG
        kKkKkKkKkKkKk
        kkkkkkkkkkkkk"""))
    for i in range(4):
        s.put(f'upper{i}', deck(i >= 1, '#58d468')); s.put(f'lower{i}', deck(i >= 2, '#58d468' if i < 3 else '#ff5a40'))
    s.put('pile', pic("""
        KKKKKKK
        kprpppk
        KKKKKKK
        kpppnpk""")); s.put('piletop', pic("""
        GGGGGGG
        GhhGhhG
        GhwGwhG
        GhhGhhG
        GGGGGGG
        kkkkkkk
        kkkkkkk
        kkkkkkk
        kkkkkkk""")); s.put('pileside', pic("""
        KKKKKKKKK
        kkkkkkkkk
        KKKKKKKKK
        kkkkkkkkk""")); s.put('lead', pic("""
        hKh
        KhK
        hKh"""))
    out = {}
    for i in range(4):
        es = [box(s, x, 0, z, x + 1.5, 1.5, z + 1.5, 'wheel') for x in (.25, 14.25) for z in (.25, 14.25)]
        es += [box(s, x, 1.5, z, x + 1, 15, z + 1, 'post', only=('north', 'south', 'east', 'west')) for x in (.5, 14.5) for z in (.5, 14.5)]
        es += [box(s, 0, y, 0, 16, y + 1, 16, 'edge', up='shelf', down='shelf') for y in (1.5, 7.5, 15)]
        es += [box(s, 1.75, 8.5, 1.25, 14.75, 11.5, 13.75, 'vent', north=f'lower{i}', up='case', down=None), box(s, 1.75, 11.5, 1.75, 14.75, 14.5, 13.25, 'vent', north=f'upper{i}', up='case', down=None),
               box(s, 2.5, 2.5, 3, 9.5, 6.5, 12, 'pile', up='piletop', down=None, east='pileside', west='pileside'),
               box(s, 11, 2.5, 5, 14, 3.5, 6, 'lead'), box(s, 11, 2.5, 9, 14, 3.5, 10, 'lead'), box(s, 11, 2.5, 6, 12, 3.5, 9, 'lead'), box(s, 13, 2.5, 6, 14, 3.5, 9, 'lead')]
        out[f'cart_{i}'] = es
    return s, out


def glass(lit):
    """A curved tube: darker toward its corners, a window's shine across the upper left. Its upper left fifteen by twelve are the glass."""
    base = '#5c6462' if lit else '#121715'; im = flat(16, 16, base, 214, 1)
    for x in range(15):
        for y in range(12):
            bump(im, x, y, -round(((x - 7) ** 2 / 46 + (y - 5.5) ** 2 / 30) * (7 if lit else 3)))
    for x, y in ((2, 1), (3, 1), (4, 1), (5, 1), (6, 1), (2, 2), (3, 2), (4, 2), (5, 2), (2, 3), (3, 3), (4, 3), (2, 4), (3, 4), (2, 5)):
        bump(im, x, y, 12 if lit else 22)
    return im


def crt():
    """
    The set: a wooden cabinet with its tube set back behind the frame, knobs and a speaker under it, the works behind, and a pair of rods on top.
    A little wider and higher than its cell, so that a picture can be made out from the chairs (WorkPrintClient.rect).
    """
    s = Sheet(HOME + 'crt', 64)
    s.put('front', pic("""
        gGGGGGGGGGGGGGGGGGg
        GkkkkkkkkkkkkkkkkkK
        Gk...............hK
        Gk...............hK
        Gk...............hK
        Gk...............hK
        Gk...............hK
        Gk...............hK
        Gk...............hK
        Gk...............hK
        Gk...............hK
        Gk...............hK
        Gk...............hK
        Gk...............hK
        GkGGGGGGsSsGGGGGGkK
        GkekhGhGhGhkSkSkSkK
        KKKKKKKKKKKKKKKKKKK""")); s.put('on', pic("""
        GkGGGGGGsSsGGGGGGkK
        GkEkhGhGhGhkSkSkSkK
        KKKKKKKKKKKKKKKKKKK"""))
    s.put('wood', edged(grain(19, 17, '#5a3f2b', 211), 10, -14)); s.put('case', edged(flat(16, 14, '#26272b', 212, 1), 10, -8)); s.put('in', flat(15, 1, '#0d0e10', 213, 1))
    vents = s.pictures['case'].copy()
    for y in (3, 5, 7, 9):
        for x in range(2, 14):
            dot(vents, x, y, '#0f1012')
    s.put('vents', vents); s.put('rod', pic("""
        W
        w
        S
        w
        S
        w
        S
        S""")); s.put('foot', pic("""
        GGGG
        gggg
        KKKK"""))
    def frame(foot):
        return [box(s, -1.5, 15, 0, 17.5, 17, 1, 'front', north='front', south=None, up='wood', down='in', east='wood', west='wood', only=('north', 'east', 'west', 'up')),
                box(s, -1.5, 0, 0, 17.5, 3, 1, 'front', north=foot, only=('north', 'east', 'west', 'down'), east=('wood', 0, 14), west=('wood', 0, 14), down='wood'),
                box(s, 15.5, 3, 0, 17.5, 15, 1, 'front', north=('front', 0, 2), east=('wood', 0, 2), only=('north', 'east')), box(s, -1.5, 3, 0, .5, 15, 1, 'front', north=('front', 17, 2), west=('wood', 0, 2), only=('north', 'west')),
                box(s, .5, 15, 0, 15.5, 15, 1, only=('down',), down='in'), box(s, .5, 3, 0, 15.5, 3, 1, only=('up',), up='in'),
                box(s, 15.5, 3, 0, 15.5, 15, 1, only=('west',), west=('case', 1, 1)), box(s, .5, 3, 0, .5, 15, 1, only=('east',), east=('case', 1, 1))]
    shell = [box(s, -1.5, 0, 1, 17.5, 17, 8, 'wood', only=('east', 'west', 'up', 'down')), box(s, -1.5, 0, 8, 17.5, 17, 8, only=('south',), south='wood'),
             box(s, 0, 1, 8, 16, 15, 12, 'case', south='vents', only=('south', 'east', 'west', 'up', 'down')), box(s, 4, 3, 12, 12, 11, 15.5, 'case', only=('south', 'east', 'west', 'up', 'down')),
             box(s, 6, 17, 3, 10, 18, 6, 'foot'), box(s, 6.6, 18, 4.25, 7.1, 26, 4.75, 'rod', spin=turned(7, 18, 4.5, 'z', 22.5)), box(s, 8.9, 18, 4.25, 9.4, 26, 4.75, 'rod', spin=turned(9, 18, 4.5, 'z', -22.5))]
    out = {}
    for i in range(3):
        tube = box(s, .5, 3, 1, 15.5, 15, 1, only=('north',), north='#v'); tube['faces']['north']['uv'] = [0, 0, 15, 12]
        out[f'crt_{i}'] = frame('on' if i else ('front', 0, 14)) + shell + [tube]
    return s, out


def blanks():
    """The carton of blanks: its four flaps folded out, the tapes on edge in their wrap."""
    s = Sheet(HOME + 'blanks', 32)
    s.put('front', pic("""
        AAAAAAAAAA
        appppppppa
        apnnnnpRpa
        appppppppa
        aaaaaaaaaa
        uuuuuuuuuu""")); s.put('side', edged(flat(10, 6, '#9a7a50', 252, 3), 10, -20)); s.put('flap', edged(flat(10, 3, '#ab8b5e', 253, 3), 10, -14)); s.put('in', flat(10, 6, '#6d5434', 254, 3)); s.put('edge', flat(1, 7, '#b8996a', 255, 3))
    s.put('tapes', pic("""
        hhhhhhhhh
        KkKkKkKkh
        pkpkpkpkh
        pkpkpkpkh
        pkWkpkpkh
        KkKkKWKkh
        hhhhhhhhh"""))
    walls = [box(s, 3, 0, 4, 13, 6, 4.75, 'side', north='front', south='in', up='flap', only=('north', 'south', 'east', 'west', 'up')), box(s, 3, 0, 11.25, 13, 6, 12, 'side', north='in', up='flap', only=('north', 'south', 'east', 'west', 'up')),
             box(s, 3, 0, 4.75, 3.75, 6, 11.25, 'side', east='in', up='edge', only=('east', 'west', 'up')), box(s, 12.25, 0, 4.75, 13, 6, 11.25, 'side', west='in', up='edge', only=('east', 'west', 'up')),
             box(s, 3.75, 4, 4.75, 12.25, 5, 11.25, only=('up',), up='!tapes')]
    flaps = [box(s, 3, 5.75, 1.5, 13, 6, 4, 'flap', spin=turned(8, 6, 4, 'x', -22.5)), box(s, 3, 5.75, 12, 13, 6, 14.5, 'flap', spin=turned(8, 6, 12, 'x', 22.5)),
             box(s, 1, 5.75, 4.5, 3, 6, 11.5, 'side', spin=turned(3, 6, 8, 'z', 22.5), up=('in', 0, 0), only=('north', 'south', 'east', 'west')), box(s, 13, 5.75, 4.5, 15, 6, 11.5, 'side', spin=turned(13, 6, 8, 'z', -22.5), only=('north', 'south', 'east', 'west'))]
    for e, x0, x1 in ((flaps[2], 1, 3), (flaps[3], 13, 15)):
        for f in ('up', 'down'):
            e['faces'][f] = {'uv': s.uv(('side', 0, 0), 2, 6, False), 'texture': '#s'}
    return s, {'blanks_0': walls + flaps}


def chair():
    """A folding chair: bent tube from its front feet up to its back, a second pair of legs crossing under the seat, both pressed out of sheet."""
    s = Sheet(HOME + 'chair', 32); c = '#666b73'
    s.put('tube', steel(1, 17, '#7d828b', 262, 0)); seat = edged(flat(8, 8, c, 261, 2), 16, -12)
    for x, y in ((2, 3), (3, 3), (4, 3), (5, 3), (2, 4), (5, 4), (3, 5), (4, 5)):
        bump(seat, x, y, 8)
    s.put('seat', seat); back = edged(flat(8, 4, c, 263, 2), 18, -14)
    for x in range(2, 6):
        bump(back, x, 1, -14); bump(back, x, 2, 10)
    s.put('back', back); s.put('edge', pic("""
        SSSSSSSS""")); s.put('foot', flat(2, 2, '#1d1e22', 264, 1))
    lean, brace = turned(8, 8, 8, 'x', 22.5), turned(8, 3.9, 9, 'x', -22.5)
    es = [box(s, x, -.4, 7.5, x + 1, 16.4, 8.5, 'tube', spin=lean, up='foot', down='foot') for x in (3, 12)]
    es += [box(s, 4, 11.4, 7.7, 12, 15.4, 8.3, 'back', spin=lean, up='edge', down='edge', east=None, west=None), box(s, 4, 3, 7.75, 12, 3.7, 8.25, 'edge', spin=lean, east=None, west=None)]
    es += [box(s, x, -.2, 8.6, x + .8, 7.9, 9.4, 'tube', spin=brace, up='foot', down='foot') for x in (4.1, 11.1)]
    es += [box(s, 4.9, 1, 8.75, 11.1, 1.7, 9.25, 'edge', spin=brace, east=None, west=None), box(s, 4, 7.5, 3.5, 12, 8.25, 11.5, 'edge', up='seat', down='seat')]
    return s, {'chair_0': es}


# ------------------------------------------------------------------------------------------------ the edit bay
def rack():
    """Steel shelving: film cans in piles, a strip of tape with a number on the side of most of them; or the shop's stock, tapes and the cartons they came in."""
    s = Sheet(HOME + 'rack', 48)
    upright = steel(8, 16, '#4a4f58', 281, 10)
    for y in range(1, 16, 3):
        dot(upright, 3, y, '#1d1e22'); dot(upright, 4, y, '#1d1e22')
    s.put('upright', upright); s.put('board', edged(steel(15, 8, '#5a5f69', 282, 0), 12, -8)); s.put('lip', pic("""
        SSSSSSSSSSSSSSSS""")); s.put('back', steel(16, 16, '#2c2f35', 283, 0))
    for name, body in (('steel', 'S'), ('blue', 'N'), ('rust', 'f'), ('dark', 'G')):
        low = {'S': 's', 'N': 'n', 'f': 'M', 'G': 'g'}[body]
        s.put(name, pic(f"""
            {body}PPp{body}{body}
            {low}{low}{low}{low}{low}{low}""" if name != 'dark' else f"""
            {body}{body}{body}{body}{body}{body}
            {low}{low}{low}{low}{low}{low}"""))
        s.put(name + 'lid', pic(f"""
            .{body}ww{body}.
            {body}{low}{low}{low}{low}{body}
            {body}{low}{body}{body}{low}{low}
            {body}{low}{body}{body}{low}{low}
            {body}{low}{low}{low}{low}{low}
            .{low}{low}{low}{low}."""))
    for n, ink in (('a', 'r'), ('b', 'n')):
        s.put('big' + n, pic(f"""
            AAAAAAA
            AaaaaaA
            AaPPPaA
            Aa{ink}{ink}PaA
            AaPPPaA
            uuuuuuu""")); s.put('low' + n, pic(f"""
            AAAAAAA
            AaP{ink}PaA
            uuuuuuu"""))
        s.put('tape%d' % (n == 'b'), pic(f"""
            KPP{ink}PK
            kkkkkk"""))
    s.put('tape2', pic("""
        KPPPPK
        kkkkkk""")); s.put('tapelid', flat(6, 4, '#2a2c31', 284, 1)); s.put('lidtape', pic("""
        AAAccAA
        AAAccAA
        AaAccAA
        AAAccaA
        AAAccAA
        AAAccAA"""))
    es = [box(s, 0, 0, 15.25, 16, 16, 16, 'back', only=('north', 'south')), box(s, 0, 0, 8, .75, 16, 15.25, 'upright', only=('north', 'east', 'west', 'up', 'down'), up=('upright', 0, 0), down=('upright', 0, 0)), box(s, 15.25, 0, 8, 16, 16, 15.25, 'upright', only=('north', 'east', 'west', 'up', 'down'), up=('upright', 0, 0), down=('upright', 0, 0))]
    es += [box(s, .75, y, 8, 15.25, y + .75, 15.25, 'lip', up='board', down='board', east=None, west=None) for y in (0, 8)]
    out = {}
    for look, piles in (('rack_0', ((.75, 1.25, ('steel', 'rust', 'steel')), (.75, 8.6, ('blue', 'steel', 'dark', 'steel')), (8.75, 1.4, ('dark', 'steel', 'blue', 'rust')), (8.75, 8.9, ('steel', 'steel')))),
                        ('rack_0b', ((.75, 1.3, ('dark', 'steel', 'steel', 'blue')), (.75, 8.8, ('steel',)), (8.75, 1.2, ('rust', 'rust')), (8.75, 8.7, ('steel', 'blue', 'steel')))),
                        ('rack_0c', ((.75, 1.5, ('steel', 'steel')), (.75, 8.5, ('dark', 'rust', 'steel')), (8.75, 1.3, ('steel', 'steel', 'dark')), (8.75, 8.8, ('blue', 'dark', 'steel', 'steel'))))):
        out[look] = list(es)
        for y, x, cans in piles:
            for i, name in enumerate(cans):
                out[look] += disc(s, x + (.3 if i % 2 else 0), y + 1.6 * i, 8.6 + (.25 if i % 3 == 1 else 0), 6, 1.5, name, name + 'lid', up=True)
    front = {'only': ('north', 'east', 'west', 'up')}
    big, flatbox = (lambda x, y, n: [box(s, x, y, 8.75, x + 7, y + 6, 14.75, 'big' + n, east=('big' + n, 0, 0), west=('big' + n, 0, 0), up='lidtape', **front)]), (lambda x, y, n: [box(s, x, y, 8.9, x + 7, y + 3, 14.4, 'low' + n, east=('low' + n, 0, 0), west=('low' + n, 0, 0), up='lidtape', **front)])
    pile = lambda x, y, n: [box(s, x, y + 1.5 * i, 9 + .3 * (i % 2), x + 6, y + 1.5 * i + 1.5, 12.5 + .3 * (i % 2), 'tape%d' % ((i + n) % 3), up='tapelid', **front) for i in range(4 if n else 3)]
    for look, stock in (('rack_1', big(1, .75, 'a') + pile(9, .75, 1) + flatbox(1, 8.75, 'b') + flatbox(8.2, 8.75, 'a') + flatbox(8.5, 11.75, 'b')),
                        ('rack_1b', pile(1.25, .75, 0) + big(8, .75, 'b') + big(1.1, 8.75, 'b') + pile(9, 8.75, 0)),
                        ('rack_1c', flatbox(1, .75, 'a') + flatbox(1.4, 3.75, 'b') + big(8.1, .75, 'a') + pile(1.5, 8.75, 1) + big(8, 8.75, 'a'))):
        out[look] = es + stock
    return s, out


def bench_wood(s):
    s.put('slab', edged(grain(16, 16, '#a88559', 293, 'x', 3), 4, -10)); s.put('slabside', grain(16, 2, '#9a784f', 294)); s.put('leg', edged(grain(2, 14, '#7d5f41', 295, 'y'), 8, -10))
    s.put('drawer', pic("""
        TTTTTTTTTT
        TttttttttD
        TttttttttD
        DDDDDDDDDD""")); s.put('apron', grain(14, 4, '#7d5f41', 296)); s.put('under', grain(14, 14, '#6b5037', 297)); s.put('knob', flat(1, 1, '#c8a45c', 298, 0))
    s.put('boxes', pic("""
        YYYYYYYY
        yyRRRyyy
        yyyyyyyM""")); s.put('boxtop', pic("""
        YYYYYYYY
        yyyyyyyy
        yyppppyy
        yypkkpyy
        yyppppyy
        yyyyyyyy"""))


def workbench(s):
    """The bench the splicer stands on: a glued maple top on square legs, a drawer, a shelf of film boxes."""
    es = [box(s, 0, 14, 0, 16, 16, 16, 'slabside', up='slab', down='slab')] + [box(s, x, 0, z, x + 2, 14, z + 2, 'leg', only=('north', 'south', 'east', 'west', 'down'), down=('leg', 0, 0)) for x in (.5, 13.5) for z in (.5, 13.5)]
    es += [box(s, 2.5, 10, 1.25, 13.5, 14, 14.75, 'apron', only=('south', 'east', 'west', 'down', 'north'), down='under', north=('apron', 0, 0)), box(s, 3, 10.25, .75, 13, 14, 1.25, 'drawer', only=('north', 'east', 'west', 'down', 'up')),
           box(s, 7.5, 12, .25, 8.5, 13, .75, 'knob'), box(s, 1.5, 3, 1.5, 14.5, 4, 14.5, 'apron', up='under', down='under'),
           box(s, 3, 4, 4, 11, 7, 10, 'boxes', up='boxtop', down=None), box(s, 4, 7, 5, 12, 10, 11, 'boxes', up='boxtop', down=('boxtop', 0, 0))]
    return es


def splicer():
    """On the bench: the splicer with its blade up, its tape, a grease pencil; and the reel, once there is something to cut."""
    s = Sheet(HOME + 'bench', 64); bench_wood(s)
    s.put('plate', edged(steel(9, 5, '#8b9098', 301, 0), 20, -20)); s.put('plateside', pic("""
        wwwwwwwww
        sssssssss""")); s.put('track', pic("""
        SkSkSkSkS
        wwwwwwwww
        SkSkSkSkS""")); s.put('arm', pic("""
        GGg
        GGg
        gKK
        gKK
        gKK""")); s.put('armside', pic('GGGgg')); s.put('red', pic("""
        RR
        rr""")); s.put('tape', pic("""
        PPPp
        Pkkp
        Pkkp
        pppq""")); s.put('pencil', pic("""
        rrrrrY"""))
    s.put('reel', pic("""
        .GGGG.
        GmmmmG
        GmSSmg
        GmSSmg
        gmmmmg
        .gggg.""")); s.put('reelside', pic("""
        wwwwww
        mMmmMm"""))
    es = workbench(s) + [box(s, 3.5, 16, 5, 12.5, 16.75, 10, 'plateside', up='plate', down=None), box(s, 3.5, 16.75, 6, 12.5, 17.25, 9, 'plateside', up='track', down=None),
           box(s, 7.5, 17.25, 5.5, 8.5, 18.25, 10.5, 'arm', spin=turned(8, 17.25, 10.5, 'x', 22.5), east='armside', west='armside'), box(s, 7.25, 18.1, 5, 8.75, 19.4, 6.4, 'red', spin=turned(8, 17.25, 10.5, 'x', 22.5)),
           box(s, 12.75, 16, 2, 14.5, 18, 5, 'tape', down=None), box(s, 2, 16, 2.5, 8, 16.6, 3.1, 'pencil', spin=turned(5, 16, 3, 'y', 22.5), down=None)]
    return s, {'splicer_0': es, 'splicer_1': es + disc(s, 9.4, 16, 10, 6, 1.25, 'reelside', 'reel')}


def light_table():
    """The light table: opal glass in a steel frame on angle iron, strips of film laid over it and a glass to look through. Dark, lit, and the second one, lit, with
    its slides and a sheet of notes."""
    s = Sheet(HOME + 'light_table', 64)
    opal = lambda c, seed: edged(flat(14, 14, c, seed, 1), -8, -8)
    s.put('off', opal('#8f9a9d', 301)); s.put('lit', opal('#f1f6f4', 302)); s.put('frame', steel(16, 4, '#5b606a', 303, 24)); s.put('rim', flat(16, 16, '#757b85', 304, 2)); s.put('leg', steel(2, 10, '#4a4e57', 305, 8))
    s.put('tray', edged(steel(14, 14, '#4a4e57', 306, 0), 10, -10)); s.put('sheets', pic("""
        PPPPPPPP
        qqqqqqqq
        pppppppp""")); s.put('sheet', pic("""
        PPPPPPPP
        PkkkkPPP
        PPPPPPPP
        PssssssP
        PsssssPP
        PPPPPPPP
        PssssssP
        PPPPPPPP
        PssssPPP
        PPPPPPPP"""))
    strip = Image.new('RGBA', (2, 12))
    for y in range(12):
        for x in range(2):
            strip.putpixel((x, y), shade('#2e211b' if y % 3 == 2 else ('#a8683a', '#8a4f2c')[(y // 3 + x) % 2], 0))
    s.put('strip', strip); s.put('loupe', pic("""
        kKk
        KNK
        kKk""")); s.put('slide', pic("""
        PPP
        PMp
        ppp"""))
    base = [box(s, x, 0, z, x + 1.5, 10, z + 1.5, 'leg', only=('north', 'south', 'east', 'west', 'down'), down=('leg', 0, 0)) for x in (.5, 14) for z in (.5, 14)]
    base += [box(s, 0, 10, 0, 16, 14, 1, 'frame', up='rim', down='rim'), box(s, 0, 10, 15, 16, 14, 16, 'frame', up='rim', down='rim'), box(s, 0, 10, 1, 1, 14, 15, 'frame', up='rim', down='rim', only=('east', 'west', 'up', 'down')), box(s, 15, 10, 1, 16, 14, 15, 'frame', up='rim', down='rim', only=('east', 'west', 'up', 'down')),
             box(s, 1, 10.5, 1, 15, 10.5, 15, only=('down',), down='tray'), box(s, 1, 3, 1, 15, 3.75, 15, 'leg', up='tray', down='tray', only=('up', 'down')),
             box(s, .5, 3, 1, 15.5, 3.75, 1.5, 'frame', only=('north', 'south', 'up', 'down')), box(s, .5, 3, 14.5, 15.5, 3.75, 15, 'frame', only=('north', 'south', 'up', 'down'))]
    def pane(name):
        e = box(s, 1, 13.6, 1, 15, 13.6, 15, only=('up',), up=name)
        if name == 'lit':
            e['shade'] = False; e['neoforge_data'] = {'block_light': 15, 'sky_light': 0}
        return e
    first = [box(s, 3, 13.6, 2, 5, 13.75, 14, only=('up',), up='strip'), box(s, 6.5, 13.6, 2, 8.5, 13.8, 14, only=('up',), up='strip', spin=turned(7.5, 13.6, 8, 'y', 22.5)),
             box(s, 11, 13.6, 8, 14, 15, 11, 'loupe'), box(s, 4, 3.75, 4, 12, 6, 10, 'sheets', up=('sheet', 0, 0), down=None)]
    second = [box(s, 2, 13.6, 2.5, 10, 13.7, 12.5, only=('up',), up='!sheet', spin=turned(6, 13.6, 8, 'y', -22.5))]
    second += [box(s, x, 13.6, z, x + 3, 13.75, z + 3, only=('up',), up='slide') for x, z in ((11.5, 1.8), (11.5, 5.2), (11.2, 8.6), (11.7, 11.8))]
    return s, {'light_table_0': base + [pane('off')] + first, 'light_table_1': base + [pane('lit')] + first, 'light_table_2': base + [pane('lit')] + second}


def rolls(turn):
    """Film on a plate, wound tight round its core; running, the light goes round on it."""
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0)); im.paste(pic("""
        .mmmm.
        mmMMmm
        mMwSMm
        mMSwMm
        mmMMmm
        .mmmm."""), (0, 0))
    for x, y in (((1, 1), (4, 4)), ((3, 0), (2, 5)), ((4, 1), (1, 4)), ((5, 3), (0, 2)))[turn]:
        dot(im, x, y, '#8a5634')
    return im


def flatbed():
    """The flatbed editing table: a steel top on two pedestals, four plates, the sound head between them and the hooded screen behind. The work print
    as it is, ending at 87; with the last scene in; running."""
    s = Sheet(HOME + 'flatbed', 64)
    top = edged(steel(16, 16, '#5d636d', 324, 0), 14, -12)
    s.put('top', top); threaded = top.copy()
    for x in range(4, 12):
        dot(threaded, x, 3, '#2e211b'); dot(threaded, x, 9, '#2e211b')
    s.put('threaded', threaded)
    s.put('front', pic("""
        SSSSSSSSSSSSSSSS
        sskkksswwswwssrs
        sskKkssswswsssss
        GGGGGGGGGGGGGGGG""")); s.put('side', steel(16, 4, '#565b65', 325, 20)); s.put('pedestal', edged(steel(12, 12, '#43474f', 326, 0), 12, -10)); s.put('panel', steel(7, 8, '#393c43', 327, 8))
    s.put('plate', pic("""
        .ssss.
        sSSSSs
        sSwkSs
        sSkwSs
        sSSSSs
        .ssss.""")); s.put('platerim', flat(6, 1, '#5a5f69', 328, 3)); s.put('wound', pic("""
        mMmmMm"""))
    s.put('head', pic("""
        GGG
        gyg
        gkg""")); s.put('headtop', edged(flat(3, 6, '#2a2c31', 329, 1), 14, -8)); s.put('hood', edged(flat(14, 12, '#26282d', 330, 1), 16, -8)); s.put('stem', flat(4, 2, '#1d1e22', 331, 1))
    s.put('bezel', pic("""
        GggggggggggG
        gkkkkkkkkkkg
        gk........kg
        gk........kg
        gk........kg
        gk........kg
        gk........kg
        gk........kg
        gkkkkkkkkkkg
        gKKKKKKKKEKg"""))
    def look(i):
        es = [box(s, 0, 12, 0, 16, 16, 16, 'side', north='front', up='threaded', down='top')]
        es += [box(s, x, 0, 3, x + 4, 12, 15, 'pedestal', up=None) for x in (.75, 11.25)] + [box(s, 4.75, 4, 12, 11.25, 12, 12.75, 'panel', only=('north', 'south', 'down'), down=('panel', 0, 0))]
        for n, (x, z) in enumerate(((.6, .4), (9.4, .4), (.6, 6), (9.4, 6))):
            film = i > 0 or n < 2; es += disc(s, x, 16, z, 6, .5, 'platerim', 'plate', up=not film)
            if film:
                es += [box(s, x + 1, 16.5, z, x + 5, 17.4, z + 6, 'wound', only=('north', 'south', 'east', 'west')), box(s, x, 16.5, z + 1, x + 6, 17.4, z + 5, 'wound', only=('east', 'west', 'north', 'south')),
                       {'from': [x, 17.4, z], 'to': [round(x + 6, 4), 17.4, z + 6], 'faces': {'up': {'uv': [0, 0, 6, 6], 'texture': '#r'}}}]
        es += [box(s, 6.75, 16, 3.5, 9.25, 18, 8.5, 'head', up='headtop', down=None, east=('head', 0, 0), west=('head', 0, 0), only=('north', 'south', 'up')), box(s, 6.75, 16, 3.5, 9.25, 18, 8.5, only=('east', 'west'), east=('panel', 0, 0), west=('panel', 0, 0)),
               box(s, 6, 16, 13, 10, 17, 15, 'stem'), box(s, 2, 16.5, 12, 14, 26, 14.5, 'hood', up='hood', down='hood', only=('south', 'east', 'west', 'up', 'down')),
               box(s, 1.25, 25.5, 10, 14.75, 26.25, 12, 'hood', only=('north', 'south', 'east', 'west', 'up', 'down')), box(s, 1.25, 17, 10.5, 2, 25.5, 12.5, 'hood'), box(s, 14, 17, 10.5, 14.75, 25.5, 12.5, 'hood'),
               {'from': [2, 16.5, 12], 'to': [14, 26, 12], 'faces': {'north': {'uv': [2, 0, 14, 9.5], 'texture': '#v'}}}]
        return es
    return s, {f'flatbed_{i}': look(i) for i in range(3)}


def viewer(lit):
    """The flatbed's screen: ground glass in its frame, twelve pixels by nine and a half from the picture's left and top."""
    im = Image.new('RGBA', (16, 16), (*shade('#26282d', 0)[:3], 255)); base = '#7f8a85' if lit else '#1a2320'
    for y in range(1, 9):
        for x in range(3, 13):
            dot(im, x, y, shade(base, (14 if x < 7 and y < 4 and x + y < 8 else 0) - (x + y) % 2))
    dot(im, 12, 9, '#58d468' if lit else '#2b5a3a')
    return im


def trim_bin():
    """The trim bin: a canvas bag in a steel frame on casters, and the strips hung over it by their first holes, each as long as the cut was."""
    s = Sheet(HOME + 'trim_bin', 48)
    canvas = flat(13, 8, '#b8ab8a', 332, 2)
    for x in range(13):
        k = (-14, 6, 8, 0, -8, 4, 8, 2, -6, 6, 4, -4, -16)[x]
        for y in range(8):
            bump(canvas, x, y, k - y * 2)
        dot(canvas, x, 1, '#8f8262' if x % 2 else '#c9bd9c')
    s.put('canvas', canvas); s.put('hem', flat(14, 2, '#cfc3a2', 333, 3)); s.put('lining', flat(12, 3, '#6f6650', 334, 3)); s.put('post', steel(1, 16, '#6a6f79', 335, 0)); s.put('rail', pic("""
        wSwSwSwSwSwSwSw
        sssssssssssssss""")); s.put('wheel', pic("""
        kKk
        KwK"""))
    heap = Image.new('RGBA', (12, 12)); rnd = random.Random(336)
    for y in range(12):
        for x in range(12):
            heap.putpixel((x, y), shade(('#1a1310', '#2e211b', '#4b3122', '#6e4429')[(x * 5 + y * 3 + rnd.randint(0, 2)) % 7 % 4], rnd.randint(-3, 3)))
    s.put('heap', heap)
    for i in range(2):
        strip = Image.new('RGBA', (1, 10))
        for y in range(10):
            strip.putpixel((0, y), shade(('#2e211b' if (y + i) % 3 == 2 else ('#8a4f2c', '#6e4429')[i]), 0))
        s.put(f'strip{i}', strip)
    es = [box(s, x, 0, z, x + 1.5, 1.5, z + 1.5, 'wheel') for x in (1, 13.5) for z in (2, 12.5)]
    es += [box(s, 1.5, 1.5, 2.5, 14.5, 9.5, 3.25, 'canvas', up=None, down=None, east=('canvas', 0, 0), west=('canvas', 0, 0)), box(s, 1.5, 1.5, 12.75, 14.5, 9.5, 13.5, 'canvas', up=None, down=None),
           box(s, 1.5, 1.5, 3.25, 2.25, 9.5, 12.75, 'canvas', only=('west', 'east')), box(s, 13.75, 1.5, 3.25, 14.5, 9.5, 12.75, 'canvas', only=('west', 'east')), box(s, 1.5, 1.5, 2.5, 14.5, 1.5, 13.5, only=('down',), down='#m'),
           box(s, 1, 9.5, 2, 15, 10.25, 3.25, 'hem'), box(s, 1, 9.5, 12.75, 15, 10.25, 14, 'hem'), box(s, 1, 9.5, 3.25, 2.25, 10.25, 12.75, 'hem', only=('east', 'west', 'up', 'down'), up='#m', down='#m'), box(s, 13.75, 9.5, 3.25, 15, 10.25, 12.75, 'hem', only=('east', 'west', 'up', 'down'), up='#m', down='#m'),
           box(s, 2.25, 7.5, 3.25, 13.75, 7.5, 12.75, only=('up',), up='heap'), box(s, .5, 1, 7.5, 1.25, 16, 8.5, 'post', up='post', down='post'), box(s, 14.75, 1, 7.5, 15.5, 16, 8.5, 'post', up='post', down='post'),
           box(s, 1.25, 15, 7.5, 14.75, 16, 8.5, 'rail')]
    for i, (x, long, z) in enumerate(((2.3, 6, 7.2), (3.9, 8.5, 7.3), (5.2, 4.5, 7.2), (6.8, 8, 7.35), (8.4, 9.5, 7.2), (9.9, 5.5, 7.3), (11.1, 8, 7.2), (12.5, 7, 7.3))):
        es.append(box(s, x, 15.4 - long, z, x + 1, 15.4, z, f'strip{i % 2}', only=('north', 'south')))
    return s, {'trim_bin_0': es}


# ------------------------------------------------------------------------------------------------ the booth
def desk():
    """The mixing desk: a sloped panel of knobs and faders between two walnut cheeks, two lit meters over it, a cabinet under it."""
    s = Sheet(HOME + 'desk', 64)
    s.put('panel', pic("""
        GGGGGGGGGGGGGG
        grgrgrgrgrgrgr
        gkgkgkgkgkgkgk
        gNgNgNgNgNgNgN
        gkgkgkgkgkgkgk
        gSgSgSgSgSgSgS
        gsgsgsgsgsgsgs
        gggggggggggggg
        ghghghghghghgh
        ghghghghghghgh
        ghghghghghghgh
        ghghghghghghgh
        KKKKKKKKKKKKKK""")); s.put('cap', pic("""
        WW
        ss""")); s.put('meters', pic("""
        GGGGGGGGGGGGGG
        KYYYYYKKYYYYYK
        KYkYYRKKYYkYRK
        KYYkYYKKYkYYYK
        KKKKKKKKKKKKKK""")); s.put('case', edged(flat(14, 14, '#33363c', 342, 1), 10, -10)); s.put('cheek', edged(grain(14, 14, '#5c4230', 343), 12, -14))
    s.put('door', pic("""
        KKKKKKKKKKKKKK
        KggggggggggggK
        KggggGwggggggK
        KggggggggggggK
        KggggggggggggK
        KggggggggggggK
        KggggggggggggK
        KggggggggggggK
        KKKKKKKKKKKKKK""")); s.put('rest', flat(14, 2, '#1d1e22', 344, 1))
    slope = turned(8, 10, 1.5, 'x', -22.5)
    es = [box(s, 1, 0, 3, 15, 9, 15, 'case', north='door', up=None), box(s, 0, 0, 2, 1, 12, 16, 'cheek'), box(s, 15, 0, 2, 16, 12, 16, 'cheek'), box(s, 0, 12, 8, 1, 16, 16, 'cheek'), box(s, 15, 12, 8, 16, 16, 16, 'cheek'),
          box(s, 1, 9, .5, 15, 10, 2, 'rest'), box(s, 1, 9.4, 1.5, 15, 10, 14, 'case', spin=slope, up='!panel', north=None), box(s, 1, 9, 12.5, 15, 18, 15.5, 'case', only=('south', 'up', 'east', 'west')),
          box(s, 1, 14, 12.5, 15, 18, 12.5, only=('north',), north='meters')]
    es[-1]['neoforge_data'] = {'block_light': 9, 'sky_light': 0}
    for i, z in enumerate((3.2, 4.4, 2.4, 3.9, 5, 2.9, 4.6)):
        es.append(box(s, 1.9 + 2 * i, 10, z, 3.1 + 2 * i, 10.7, z + .9, 'cap', spin=slope, down=None))
    return s, {'desk_0': es}


def mic():
    """The booth's microphone on its stand: a grille over a black body in a sprung cradle, and a round of gauze before it."""
    s = Sheet(HOME + 'mic', 32)
    s.put('grille', pic("""
        wSSw
        SsSs
        sSsS
        SsSs""")); s.put('body', pic("""
        GggK
        gyyK
        gkkK""")); s.put('foot', pic("""
        .GGGG.
        GggggK
        GgSSgK
        GgSSgK
        GggggK
        .KKKK.""")); s.put('rim', flat(6, 1, '#3a3d44', 351, 2)); s.put('pole', steel(1, 14, '#6a6f79', 352, 0)); s.put('ring', steel(5, 4, '#8b9098', 353, 14)); s.put('gauze', pic("""
        ..sSs..
        .gkkkg.
        gkkhkkg
        gkhkhkg
        gkkhkkg
        .gkkkg.
        ..ggg.."""))
    es = disc(s, 5, 0, 5, 6, .8, 'rim', 'foot') + [box(s, 7.6, .8, 7.6, 8.4, 13.6, 8.4, 'pole', only=('north', 'south', 'east', 'west')), box(s, 7.2, 7, 7.2, 8.8, 8, 8.8, 'ring'),
          box(s, 6.6, 13.4, 7, 9.4, 16, 9.2, 'body'), box(s, 6.6, 16, 7, 9.4, 19.4, 9.2, 'grille'),
          box(s, 5.6, 14.2, 6.6, 10.4, 14.8, 7, 'ring'), box(s, 5.6, 14.2, 9.2, 10.4, 14.8, 9.6, 'ring'), box(s, 5.6, 14.2, 7, 6, 14.8, 9.2, 'ring', only=('east', 'west', 'up', 'down')), box(s, 10, 14.2, 7, 10.4, 14.8, 9.2, 'ring', only=('east', 'west', 'up', 'down')),
          box(s, 9.6, 12.4, 4.6, 10, 12.8, 8, 'ring', only=('east', 'west', 'up', 'down')), box(s, 9.6, 12.4, 4.2, 10, 15.5, 4.6, 'pole')]
    es.append(box(s, 4.5, 14, 4.2, 11.5, 21, 4.2, only=('north', 'south'), north='gauze', south='gauze'))
    return s, {'mic_0': es}


def bulb():
    """The set's bare bulb on its flex: a brass cap, a round glass with the filament in it."""
    s = Sheet(HOME + 'bulb', 16); s.put('on', pic("""
        PPPP
        PWWP
        PWWP
        YPPY""")); s.put('off', pic("""
        pppp
        pqqp
        qkkq
        bqqb""")); s.put('cap', pic("""
        yy
        BB""")); s.put('flex', flat(1, 5, '#17181b', 372, 1))
    out = {}
    for i, glow in enumerate(('on', 'off')):
        es = [box(s, 7.6, 11, 7.6, 8.4, 16, 8.4, 'flex', only=('north', 'south', 'east', 'west')), box(s, 7, 9.5, 7, 9, 11, 9, 'cap'), box(s, 6.25, 6, 6.25, 9.75, 9.5, 9.75, glow), box(s, 6.75, 5.4, 6.75, 9.25, 6, 9.25, glow, up=None)]
        if glow == 'on':
            for e in es[2:]:
                e['shade'] = False; e['neoforge_data'] = {'block_light': 15, 'sky_light': 0}
        out[f'bulb_{i}'] = es
    return s, out


def tapes():
    """Tapes nobody has put back: a pile of nine that has begun to lean, a lower one beside it, one lying by itself."""
    s = Sheet(HOME + 'tapes', 32); rnd = random.Random(271)
    for i, (label, line) in enumerate((('P', 'r'), ('y', 'k'), ('p', 'n'), ('N', 'P'), ('R', 'P'))):
        s.put(f'case{i}', pic(f"""
            KKKKKKK
            k{label}{label}{line}{label}{label}k"""))
    s.put('end', pic("""
        KKKKK
        kkkkk""")); s.put('lid', pic("""
        GGGGGGG
        GKKKKKG
        GKhhhKG
        GKKKKKG
        GGGGGGG"""))
    def pile(x, z, n, first):
        return [box(s, x + dx, 1.5 * i, z + dz, x + dx + 7, 1.5 * i + 1.4, z + dz + 5, 'end', north=f'case{(first + 3 * i) % 5}', south=f'case{(first + i) % 5}', up='lid', down='lid') for i in range(n) for dx, dz in ((rnd.choice((-.6, -.2, .2, .6)), rnd.choice((-.4, 0, .4))),)]
    es = pile(1, 8.5, 8, 0) + pile(8.6, 9.5, 5, 2) + pile(2.4, 2, 3, 1)
    es.append(box(s, 9, 0, 2, 16 - 1.5, 1.4, 7, 'end', north=('case4', 0, 0), south=('case4', 0, 0), up='lid', down='lid', only=('north', 'south', 'up', 'down'), spin=turned(12, 0, 4.5, 'y', 22.5)))
    es.append(box(s, 9, 0, 2, 14.5, 1.4, 7, 'end', only=('east', 'west'), spin=turned(12, 0, 4.5, 'y', 22.5)))
    return s, {'tapes_0': es}


def slate():
    """The clapper board, left leaning open: scene and take chalked in, the sticks striped."""
    s = Sheet(HOME + 'slate', 32); s.put('board', pic("""
        KKKKKKKKKK
        KPpPKKpKPK
        KKKKKKKKKK
        SSSSSSSSSS
        KpPKKSKPPK
        KKKKKSKpKK
        SSSSSSSSSS
        KKKKKKKKKK""")); s.put('stick', pic("""
        PkkPPkkPPk
        kkPPkkPPkk""")); s.put('edge', pic("""
        gK
        kK
        kK
        kK
        kK
        kK
        kK
        kK""")); s.put('back', flat(10, 8, '#232428', 375, 2)); s.put('foot', grain(8, 3, '#735439', 376))
    return s, {'slate_0': [box(s, 3, 1, 7.25, 13, 9, 8.75, 'edge', north='board', south='back', up=('back', 0, 0), down=('back', 0, 0)), box(s, 3, 9, 7.25, 13, 11, 8.75, 'edge', north='stick', south='stick', up=('back', 0, 0), down=None),
                           box(s, 3, 11, 7.25, 13, 13, 8.75, 'edge', north='stick', south='stick', up=('back', 0, 0), down=('back', 0, 0), spin=turned(3, 11, 8, 'z', 22.5)), box(s, 4, 0, 6.5, 12, 1, 9.5, 'foot')]}


# ------------------------------------------------------------------------------------------------ all of it
ROLLING = {'animation': {'frametime': 2}}


def pieces(till):
    """Every fitting drawn here: model name -> (sheet, boxes, other pictures by letter)."""
    out = {}
    def add(made, others=lambda k: {}):
        s, looks = made
        for k, es in looks.items():
            out[k] = (s, es, others(k))
    add(returns()); add(phone()); add(gondola()); add(cases.shelves()); add(tube()); add(blanks()); add(chair()); add(rack()); add(splicer()); add(light_table()); add(desk()); add(mic()); add(bulb()); add(tapes()); add(slate()); add(ledger()); add(card())
    add(counter(till), lambda k: {n: NS + HOME + 'till_' + p for n, p in (('b', 'side'), ('k', 'front'), ('v', 'display'), ('d', 'drawer'), ('o', 'open'))})
    add(cart())
    add(crt(), lambda k: {'v': NS + HOME + ('crt_dark', 'crt_snow', 'crt_lit')[int(k[-1])]})
    add(flatbed(), lambda k: {'r': NS + HOME + ('rolls_running' if k == 'flatbed_2' else 'rolls'), 'v': NS + HOME + ('viewer_lit' if k == 'flatbed_2' else 'viewer')})
    add(trim_bin(), lambda k: {'m': NS + HOME + 'canvas'}); add(poster(), lambda k: {'p': NS + HOME + k})
    for k, (s, es) in section().items():
        out[k] = (s, es, {})
    return out


def models(till):
    out = {k: model(s, es, particle=True, occlusion=False, render='cutout', **others) for k, (s, es, others) in pieces(till).items()}
    for i, name in ((2, 'pegboard'), (3, 'foam')):
        # A wall between two rooms: the shop's panels on one side, the other room's own lining on the other.
        out[f'flat_{i}'] = {'textures': {'a': NS + HOME + name, 'w': NS + HOME + 'wall', 'particle': NS + HOME + 'wall'},
                            'elements': [{'from': [0, 0, 0], 'to': [16, 16, 16], 'faces': {f: {'uv': [0, 0, 16, 16], 'texture': '#a' if f == 'north' else '#w', 'cullface': f} for f in ('north', 'south', 'east', 'west', 'up', 'down')}}]}
    return out


def pictures(till):
    out = {}
    for s, _, _ in pieces(till).values():
        out[s.name + '.png'] = s.image()
    strip = Image.new('RGBA', (16, 64), (0, 0, 0, 0))
    for i in range(4):
        strip.paste(rolls(i), (0, 16 * i))
    out[HOME + 'rolls.png'] = rolls(0); out[HOME + 'rolls_running.png'] = strip; out[HOME + 'viewer.png'] = viewer(False); out[HOME + 'viewer_lit.png'] = viewer(True); out[HOME + 'canvas.png'] = flat(16, 16, '#a89b7a', 337, 3)
    return out

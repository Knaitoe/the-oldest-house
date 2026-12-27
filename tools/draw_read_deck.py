#!/usr/bin/env python3
"""What stands and hangs in the boat shelter on the lake (0.4.842, docs/QUIET_ROOMS_0_4_842.md): every picture, model and state of
read_deck_fitting, whose kinds labyrinth/HouseReadDeckBlock.java names.

A piece is drawn as it stands facing north: its front toward z 0, its wall at z 16, and, for whoever stands before it, its left end at x 16.
A pixel of a picture is a pixel of the model throughout: a face larger than its patch is refused (redrawn.Sheet). A material has four to six
tones, laid in runs and patches as the game lays them. Run with --check to confirm the committed files.
"""
import random
from PIL import Image
from redrawn import NS, Sheet, art
from draw_cold_room_art import shade
from fittings import FACING_Y, Family, put

F = Family('read_deck_fitting', 'read_deck', 'HouseReadDeckBlock.java', 'Boat shelter gear')
b, piece, picture = F.b, F.piece, F.picture


def sheet(name, size=32):
    F.sheets[name] = Sheet(F.home + name, size)
    return F.sheets[name]


def plain(w, h, color):
    return Image.new('RGBA', (w, h), shade(color, 0))


def ink(ramp, **more):
    """The letters a picture is written in: d, s, b, w for a material's four tones from dark to light, and whatever else is in it."""
    return dict(zip('dsbw', ramp)) | more


def on_end(im):
    """The same picture with its rows for columns: wood stood up, a rope laid the other way."""
    return im.transpose(Image.Transpose.TRANSPOSE)


def marks(im, color, *at):
    for x, y in at:
        put(im, x, y, color)


def runs(im, rnd, color, count, short, long, box=None):
    """Streaks of one tone along a picture's rows, no two of them touching end to end."""
    x0, y0, x1, y1 = box or (0, 0, im.width, im.height); taken = set()
    for _ in range(count * 9):
        if not count:
            break
        n = rnd.randint(short, long); x, y = rnd.randrange(x0 - n // 2, x1), rnd.randrange(y0, y1); cells = [(k, y) for k in range(max(x0, x), min(x1, x + n))]
        if len(cells) < 2 or any((u + d, v) in taken for u, v in cells for d in (-1, 0, 1)):
            continue
        marks(im, color, *cells); taken |= set(cells); count -= 1
    return im


# ------------------------------------------------------------------------------------------------ the woods
# From a groove's dark to a worn face; then what the weather has made of it.
CEDAR = ('#432f26', '#664935', '#7f5d43', '#8e6b4c', '#9b7854', '#aa8760')
SILVER = ('#a2998a', '#bdb5a5')


def cedar(w, h, seed, base, dark, light, silver=0):
    """Weathered cedar with its grain along the rows: so many streaks of each tone."""
    rnd = random.Random(seed); im = plain(w, h, CEDAR[base]); runs(im, rnd, CEDAR[base - 1], dark, 3, 9); runs(im, rnd, CEDAR[base + 1], light, 3, 7)
    return runs(im, rnd, SILVER[0], silver, 3, 8)


picture('cedar_x', cedar(16, 16, 11, 3, 15, 12, 3)); picture('cedar_y', on_end(cedar(16, 16, 12, 3, 15, 12, 3))); picture('cedar_under', cedar(16, 16, 13, 2, 15, 9))
picture('groove', runs(plain(16, 16, '#32221c'), random.Random(14), CEDAR[0], 9, 3, 8))

# A whole table seen from the south, three blocks long: its right end, its middle, its left end.
LONG = 48


def planks(high, specs):
    """Planks side by side, each `high` rows: (seed, tone, which long edge has gone silver). The one edge of a plank catches the light, the other is dark; between them it is quiet."""
    im = Image.new('RGBA', (LONG, high * len(specs)))
    for i, (seed, base, silver) in enumerate(specs):
        rnd = random.Random(seed); own = plain(LONG, high, CEDAR[base]); inside = (0, 1, LONG, high - 1)
        for y, tone in ((0, base + 1), (high - 1, base - 2)):
            own.paste(plain(LONG, 1, CEDAR[tone]), (0, y)); runs(own, rnd, CEDAR[base], 4, 3, 8, (0, y, LONG, y + 1))
        runs(own, rnd, CEDAR[base - 1], 2 * (high - 2), 5, 12, inside); runs(own, rnd, CEDAR[base + 1], high - 2, 4, 8, inside)
        if silver is not None:
            own.paste(plain(LONG, 1, SILVER[0]), (0, silver)); runs(own, rnd, SILVER[1], 3, 3, 8, (0, silver, LONG, silver + 1)); runs(own, rnd, CEDAR[base], 3, 2, 5, (0, silver, LONG, silver + 1))
        im.paste(own, (0, i * high))
    return im


def edge(seed):
    """A plank's long side: worn silver above in stretches, dark below."""
    rnd = random.Random(seed); im = plain(LONG, 2, CEDAR[4]); im.paste(plain(LONG, 1, CEDAR[2]), (0, 1))
    runs(im, rnd, SILVER[0], 3, 5, 12, (0, 0, LONG, 1)); return runs(im, rnd, CEDAR[1], 3, 4, 9, (0, 1, LONG, 2))


def cut_in_three(to, name, im):
    for i, end in enumerate(('right', 'mid', 'left')):
        to.put(f'{name}_{end}', im.crop((i * 16, 0, i * 16 + 16, im.height)))


TOP = planks(3, ((21, 4, 0), (22, 3, None), (23, 4, None), (24, 3, None), (25, 4, 2)))
for i in range(5):
    # A nail to a plank over each trestle; the ends gray, and split here and there.
    marks(TOP, CEDAR[0], (4 + i % 2, i * 3 + 1), (43 + i % 2, i * 3 + 1))
    marks(TOP, SILVER[0], *((x, i * 3 + (i + x) % 2) for x in (0, 1, 46, 47)), *((x, i * 3 + 2) for x in (0, 1, 46, 47) if i in (1, 4)))
marks(TOP, CEDAR[1], (1, 4), (2, 4), (3, 4), (47, 10), (46, 10), (45, 10), (44, 10))
# The right end: where a wet bottle stood, twice. The left one: somebody's penknife, long ago.
marks(TOP, CEDAR[1], (8, 6), (9, 6), (7, 7), (10, 7), (7, 8), (10, 8), (8, 9), (9, 9), (11, 9), (12, 10), (12, 11), (11, 12))
marks(TOP, CEDAR[0], (36, 6), (38, 6), (36, 7), (37, 8), (38, 7)); marks(TOP, CEDAR[5], (37, 7))
WOOD = {'a': CEDAR[3], 'b': CEDAR[1], 'c': SILVER[0], 'd': CEDAR[0]}
TABLE = sheet('table'); cut_in_three(TABLE, 'top', TOP); cut_in_three(TABLE, 'front', edge(31)); cut_in_three(TABLE, 'back', edge(32))
TABLE.put('ends', art("""
    aacaabcaaaacaac
    bbdbbbabbdbbbab""", WOOD))
# What goes on into the next block shows no end there.
OUTER = {'left': ['east'], 'right': ['west'], None: []}


def boards(own, end, sizes, y, z0, wide, step, high):
    """The planks of a table or a bench, by where each begins and stops. Only the outermost sides are worn; what faces a gap is dark."""
    n = end or 'mid'; last = len(sizes) - 1
    return [b(x0, y, z0 + i * step, x1, y + 2, z0 + i * step + wide, None, own, up=('@top_' + n, x0, i * high), down='cedar_under', north='groove' if i else ('@front_' + n, x0, 0),
              south='groove' if i < last else ('@back_' + n, x0, 0), east=('@ends', i * high, 0), west=('@ends', i * high, 0)) for i, (x0, x1) in enumerate(sizes)]


def sawbuck(x, y, half, low, high):
    """Two timbers crossed at half height, side by side in three pixels."""
    return [b(x + k * 1.5, y - low, 8 - half, x + 1.5 + k * 1.5, y + high, 8 + half, 'cedar_y', spin={'origin': [8, y, 8], 'axis': 'x', 'angle': a}) for k, a in ((0, 45), (1, -45))]


def table(end=None, sizes=((0, 16),) * 5):
    """The planks lie half a pixel apart over a dark board, so that each gap is a groove; under them the rail that ties the trestles."""
    lo, hi = (0, 10.2) if end == 'left' else (5.8, 16) if end == 'right' else (0, 16); x = 10 if end == 'left' else 3
    e = boards(TABLE, end, sizes, 11, 0, 2.8, 3.3, 3) + [b(2 if end == 'right' else 0, 11.2, .4, 14 if end == 'left' else 16, 12.6, 15.6, 'groove', only=['up', 'down', *OUTER[end]]),
                                                        b(lo, 9, 7, hi, 11, 9, 'cedar_x', only=['north', 'south', 'down'])]
    if end:
        e += [b(x + .2, 9.4, 1, x + 2.8, 11, 15, 'cedar_x', down='cedar_y', only=['north', 'south', 'east', 'west', 'down'])] + sawbuck(x, 5.5, 1.5, 7.3, 8.3)
    return 'table', e


@piece('table')
def table_mid():
    return table()


@piece('table_left')
def table_left():
    return table('left', ((0, 16), (0, 15), (0, 16), (0, 15), (0, 16)))


@piece('table_right')
def table_right():
    return table('right', ((1, 16), (0, 16), (0, 16), (1, 16), (0, 16)))


SEAT = planks(5, ((41, 4, 0), (42, 4, 4)))
for i in (0, 5):
    marks(SEAT, CEDAR[0], (4, i + 1), (5, i + 3), (44, i + 1), (43, i + 3)); marks(SEAT, SILVER[0], *((x, i + y) for x in (0, 47) for y in (0, 1, 3)))
BENCH = sheet('bench'); cut_in_three(BENCH, 'top', SEAT); cut_in_three(BENCH, 'front', edge(43)); cut_in_three(BENCH, 'back', edge(44))
BENCH.put('ends', art("""
    aacaaaaaca
    bbbdbabbbb""", WOOD))


def bench(end=None, sizes=((0, 16),) * 2):
    e = boards(BENCH, end, sizes, 6, 2.7, 5, 5.6, 5) + [b(2 if end == 'right' else 0, 6.2, 6, 14 if end == 'left' else 16, 7.5, 10, 'groove', only=['up', 'down', *OUTER[end]])]
    return 'bench', e + (sawbuck(10 if end == 'left' else 3, 3, 1, 4.6, 5.2) if end else [])


@piece('bench')
def bench_mid():
    return bench()


@piece('bench_left')
def bench_left():
    return bench('left', ((0, 15), (0, 16)))


@piece('bench_right')
def bench_right():
    return bench('right', ((0, 16), (1, 16)))


# ------------------------------------------------------------------------------------------------ on the wall
CREAM = ('#a3957c', '#c4b799', '#ddd2b6', '#eee6cf')
RED = ('#6d1f1d', '#8f2a25', '#b23a2f', '#cc5641')
CORD = ('#6f5636', '#937549', '#b89a68', '#d2b987')
RING = sheet('ring')
# From the front, fourteen across. Round, so its upper half is lit along the crown and its lower half along the inside; tan where the peg has dripped on it.
RING.put('face', art("""
    ....bbbbbb....
    ..bwwwwwwwws..
    .bwwwwwbwwwws.
    .bwwbbbbbbwbs.
    bwwbs....sbwbs
    bwbs......sbbs
    bsdb......sbbs
    bwbd......sbbs
    bwbb......bbbs
    sbwtw....wwbbs
    .sbwtwwwwwbbs.
    .ssbbbbbssbss.
    ..ssbbbbbbss..
    ....dssssd....""", ink(CREAM, t='#b89a6c')))
for name, im in (('rim', art("""
    wwwwbbbwwwwwbb
    bbbbbbbbbssbbb
    ssssddssssssss""", ink(CREAM))), ('band', art("""
    bbb
    wwb
    bbb
    bbs
    sss""", ink(RED))), ('strip', art("""
    bbbss
    wbbbs
    bbbbs
    bbsss
    bbssd""", ink(RED))), ('line', art('wbswbswb', ink(CORD)))):
    RING.put(name, im); RING.put(name + '_up', on_end(im))


@piece('life_ring')
def life_ring():
    """It hangs by its inside on a peg, turned a little as the last hand left it; the bands hold the line round it."""
    e = []
    for x0, y0, x1, y1 in ((5, 14, 11, 15), (3, 13, 13, 14), (2, 11, 14, 13), (1, 10, 6, 11), (10, 10, 15, 11), (1, 6, 5, 10), (11, 6, 15, 10), (1, 5, 6, 6), (10, 5, 15, 6), (2, 3, 14, 5), (3, 2, 13, 3), (5, 1, 11, 2)):
        e.append(b(x0, y0, 13, x1, y1, 16, None, RING, north=('@face', 15 - x1, 15 - y1), south=('@face', x0 - 1, 15 - y1), up=('@rim', x0 - 1, 0), down=('@!rim', x0 - 1, 0), west=('@rim_up', 0, y0 - 1), east=('@!rim_up', 0, y0 - 1)))
    e += [b(6, 10.8, 12.2, 9, 15.2, 15.9, '@strip', RING, north='@band'), b(7, .8, 12.2, 10, 5.2, 15.9, '@strip', RING, north='@!band'),
          b(10.8, 7.1, 12.2, 15.2, 10.1, 15.9, '@strip_up', RING, north='@band_up'), b(.8, 5.9, 12.2, 5.2, 8.9, 15.9, '@strip_up', RING, north='@!band_up')]
    # The line, slack from band to band: from the side of one it runs out, bends, and comes in at the end of the next. The four are one, turned by quarters.
    for k, slack in enumerate((.1, .5, .2, .4)):
        for (x, y), (dx, dy), long, angle, near in (((1, 6.6), (1, 0), 4.9 + slack, -22.5, 12.5), ((6.6, 2 - slack), (0, 1), 3.1 + slack, 22.5, 12.6)):
            for _ in range(k):
                x, y, dx, dy = -y, x, -dy, dx
            x0, x1 = sorted((8 + x, 8 + x + dx * long)); y0, y1 = sorted((8 + y, 8 + y + dy * long)); own, end = ('@line', '@line_up') if dx else ('@line_up', '@line'); u, v = (0, .4) if dx else (.4, 0)
            e.append(b(x0 - u, y0 - v, near, x1 + u, y1 + v, near + .8, own, RING, spin={'origin': [8 + x, 8 + y, 13], 'axis': 'z', 'angle': angle}, **({'east': end, 'west': end} if dx else {'up': end, 'down': end})))
    return 'ring', e + [b(7, 9, 12, 8.8, 10.8, 16, 'cedar_y', north='cedar_x')]


WEB = ('#1b1a1d', '#2a292d', '#3d3c42')
DYE = {'orange': ('#8a3914', '#b9521b', '#dd7427', '#f39c4d'), 'red': ('#6a2929', '#8d3d39', '#ab554c', '#c37466'), 'yellow': ('#8f6a1e', '#ba8f2a', '#dab441', '#eed272')}
VESTS = sheet('vests')
for name, ramp in DYE.items():
    # A quilt is lit above and dark where the strap draws it in; the zipper runs down between the halves. A strap's loose end hangs over the lowest.
    own = ink(ramp, k=WEB[1], h=WEB[2], r='#d3d5c8', t='#a9ada0')
    VESTS.put(name + '_low', art("""
        wwbdwkb
        bbsdbks
        bssdsss""", own)); VESTS.put(name + '_mid', art("""
        wbbdwwb
        bbsdbbb
        ssbdbss""", own)); VESTS.put(name + '_chest', art('bbsdwbs', own)); VESTS.put(name + '_top', art("""
        wwbswwb
        bbssbbs""", own))
    VESTS.put(name + '_side', art("""
        wb
        bs
        ss""", own)); VESTS.put(name + '_strap', art("""
        wb
        rt
        bs""" if name == 'orange' else """
        wb
        bs
        bs""", own))
VESTS.put('core', art("""
    kkkkkkk
    kkhgfkk
    kkkkkkk
    kkkkkkk
    kkkkkkk
    khgfkhk
    kkkkkkk""", {'k': WEB[1], 'h': WEB[2], 'g': '#c6c5bb', 'f': '#8b8a83'}))


def vest(dye, x, y, z):
    """A foam vest seven across: a dark core, and over it the quilts that bulge between its two straps. By the back of its neck it hangs on a peg."""
    def quilt(lo, hi, face):
        return b(x, y + lo, z, x + 7, y + hi, z + 2, f'@{dye}_side', VESTS, north=f'@{dye}_{face}', south=f'@{dye}_{face}', up=f'@{dye}_top', down=f'@!{dye}_top')
    e = [b(x + .3, y + 2, z + .4, x + 6.7, y + 9, z + 1.7, None, VESTS, north=('@core', .3, 0), south=('@core', .3, 0), east=('@core', 5, 0), west=('@core', 0, 0)), quilt(0, 3, 'low'), quilt(4, 7, 'mid'), quilt(8, 9, 'chest')]
    e += [b(x + k, y + 9, z + .1, x + k + 2, y + 12, z + 1.9, f'@{dye}_side', VESTS, north=f'@{dye}_strap', south=f'@{dye}_strap', up=f'@{dye}_top', only=['north', 'south', 'east', 'west', 'up']) for k in (0, 5)]
    return e + [b(x + 2, y + 11, z + 1.2, x + 5, y + 11.9, z + 1.8, (f'@{dye}_chest', 0, 0), VESTS), b(x + 3.1, y + 10.1, z - .4, x + 4, y + 10.9, 15.2, 'cedar_y', north='cedar_x')]


@piece('vests')
def vests():
    """Three on a board of pegs, the orange one in front of the other two."""
    return 'vests', [b(1, 11, 15, 15, 16, 16, 'cedar_x')] + vest('yellow', 8, 3, 13) + vest('red', 1, 2, 13) + vest('orange', 5, 1, 11)


FRAME = ('#38241b', '#523527', '#6b4633', '#835a43')
CORK = ('#95693f', '#b38554', '#c99c67', '#dbb380')
NOTES = sheet('notices')
NOTES.put('cork', art("""
    ssssssssssssss
    sbbbwbbbbbdbbb
    sbdbbbbbbbbbbb
    sbbbbbbwbbbbwb
    sbbwbbbbbbbbbb
    sbbbbbbbsbbbbb
    sbbbbbdbbbwbbd
    swbbbbbbbbbbbb
    sbbbsbbbbbbbbb
    sbbbbbbwbbsbbb
    sbdbbbbbbbbbwb
    sbbbbwbbbbbbbb""", ink(CORK)))
rail = art("""
    bbwwwbbbbbwwbbbs
    ssbbssssbbbssssd""", ink(FRAME)); NOTES.put('rail', rail); NOTES.put('post', on_end(rail).crop((0, 2, 2, 14)))
WHITE, YELLOW, PALE = ('#c9c1ab', '#ebe5d3', '#77777f'), ('#cfac45', '#ecd06c', '#7a5f2c'), ('#9fb98c', '#c8ddb2', '#3f6349')


def paper(name, rows, tones, **more):
    NOTES.put(name, art(rows, {'p': tones[0], 'w': tones[1], 'i': tones[2]} | more))


paper('boat', """
    .wwwww
    .wsiww
    .ssiww
    wwwiww
    whhhhw
    wuhhuw
    wiiiwp
    wwwwpp""", WHITE, s='#5f86a0', h='#a8402f', u='#9fc0cb')
paper('fish', """
    wwwwwwww
    wwiiiwiw
    wiwiiiiw
    wwiiiwiw
    pwwwwwpp""", PALE)
paper('lines', """
    wwww
    wiiw
    wwww
    wiip
    wwpp""", YELLOW)
paper('fringe', """
    wwwww
    wiiiw
    wwwww
    wiiww
    pwpwp
    w.w.p
    w...p""", WHITE)
paper('torn', """
    ww..
    wiw.
    wwwp
    wiip""", YELLOW)
NOTES.put('pins', art('rugy', {'r': '#c23a2e', 'u': '#3f6d9c', 'g': '#3d7f4c', 'y': '#d9b43c'}))


@piece('notices')
def notices():
    """What people leave for one another: a boat for sale, a fish somebody is proud of, one with slips to tear off. Pinned as each came."""
    def pinned(name, x, y, w, h, z, pin, at, spin=None):
        turn = {'spin': {'origin': [x - at - .5, y - .5, z], 'axis': 'z', 'angle': spin}} if spin else {}
        return [b(x - w, y - h, z, x, y, z + .2, None, NOTES, north='@' + name, only=['north'], **turn), b(x - at - 1, y - 1, z - .5, x - at, y, 15, ('@pins', pin, 0), NOTES, only=['north', 'east', 'west', 'up', 'down'])]
    e = [b(0, y, 14, 16, y + 1, 16, '@rail', NOTES, east='@post', west='@post') for y in (14, 1)] + [b(x, 2, 14.1, x + 1, 14, 16, '@post', NOTES, only=['north', 'south', 'east', 'west']) for x in (15, 0)]
    e += [b(1, 2, 15, 15, 14, 15.9, None, NOTES, north='@cork', south='cedar_under')] + pinned('boat', 14.5, 13.7, 6, 8, 14.7, 0, 3) + pinned('fish', 8.7, 13, 7.7, 5, 14.6, 3, 4)
    return 'notices', e + pinned('lines', 14, 6.8, 4, 5, 14.8, 1, 1, 22.5) + pinned('fringe', 10, 8.6, 5, 7, 14.5, 2, 2) + pinned('torn', 5.4, 7.4, 4, 4, 14.8, 0, 1, -22.5)


SPRUCE = ('#7a5530', '#9c7142', '#b98b54', '#cfa468')
HIDE = ('#38211a', '#552f20', '#70432c', '#8d5b3b')
DECK_GREEN = ('#20392c', '#2c4d3a', '#3b6249')
OARS = sheet('oars'); green = dict(zip('DGH', DECK_GREEN))
OARS.put('shaft', on_end(art("""
    bwwwwwbbbbwwwbbb
    sssbbbssssssbbss""", ink(SPRUCE)))); OARS.put('side', on_end(art("""
    ssbbbbbsssssbbbs
    dssssssddsssssdd""", ink(SPRUCE)))); OARS.put('grip', art("""
    wb
    bs
    bs
    wb
    bs
    sd""", ink(('#4f3420', '#6b472b', '#85603b', '#a07a4e')))); OARS.put('collar', art("""
    wbbs
    bbss
    dddd
    wbbs
    bsss""", ink(HIDE))); OARS.put('ledge', art("""
    asaaa
    aasaa
    saaas""", {'a': '#926c41', 's': '#85603a'})); OARS.put('worn_ledge', art("""
    asa
    aas
    saa""", {'a': '#6b4e30', 's': '#5e4229'}))
# One blade has kept its painted tip; the other's has gone on the stones of the landing.
OARS.put('tipped', art("""
    HGGGD
    HHGGD
    HGGGG
    HHGGD
    HGGDG
    GHbGG
    wbbbs
    wbbss
    wwbbs
    bwbbs
    bwbsb
    bwwbs""", ink(SPRUCE, **green))); OARS.put('worn', art("""
    bbwsG
    GbbbH
    wbbsG
    wbbbs
    wsbbs
    bsbbb
    bswbs
    bbwbs
    wbwbs
    wbbss""", ink(SPRUCE, **green)))


# An oar leans on the wall: at every joint it lies this much farther back. Under its leather it also comes in a little toward the other.
BACK = .4
LEFT_OAR, RIGHT_OAR = (11, 10.5), (3, 3.5)


def shaft(oar, first, joints):
    """An oar's shaft in one block, from its `first` joint up. Its two lowest lengths are where the hands have been."""
    e = []
    for k, (y0, y1) in enumerate(zip(joints, joints[1:]), first):
        x, z = oar[k > 2], 11 + BACK * k; front, side = (('@grip', 0, 6 - y1),) * 2 if k < 2 else (('@shaft', 0, 16 - y1), ('@side', 0, 16 - y1))
        e.append(b(x, y0, z, x + 2, y1, z + 2, side, OARS, north=front, up='@worn_ledge' if k < 2 else '@ledge', only=SIDES))
    return e


@piece('oars_low')
def oars_low():
    e = []
    for oar, joints, y in ((LEFT_OAR, (0, 2.6, 5, 7.8, 10.4, 13.2, 16), 5.8), (RIGHT_OAR, (0, 3, 5.6, 8.6, 11.2, 13.6, 16), 6.8)):
        # The leather that lies in the lock goes over the joint in the middle.
        e += shaft(oar, 0, joints) + [b(min(oar) - .3, y, 11.5, max(oar) + 2.3, y + 4, 14.5, '@collar', OARS)]
    return 'oars', e


@piece('oars_high')
def oars_high():
    e = []
    for oar, face, joints, top in ((LEFT_OAR, 'tipped', (0, .6, 3), 13), (RIGHT_OAR, 'worn', (0, .4, 2), 11)):
        foot, edge_ = joints[-1], oar[1] - 1.5

        def blade(x0, y0, x1, y1):
            at = ('@' + face, x0, top - y1); return b(edge_ + x0, y0, 14.9, edge_ + x1, y1, 15.9, '@side', OARS, north=at, south=at, up=('@' + face, x0, 0), down='@ledge')
        e += shaft(oar, 5, joints) + [blade(1, foot - .8, 4, foot + 1), blade(0, foot + 1, 5, top - 1), blade(1, top - 1, 4, top),
                                      b(edge_ + 2, foot, 14.2, edge_ + 3, top - 5.6, 14.9, ('@side', 1, 0), OARS, north=('@shaft', 0, 2), up='@ledge')]
    return 'oars', e


BRASS = ('#6b4a1c', '#94702a', '#c19a3e', '#e3c468')
STEEL = ('#454c51', '#69747a', '#949fa3', '#c3cbcb')
RODS = sheet('rods')
RODS.put('cork', art("""
    wb
    bs
    wb
    bb
    ws""", ink(('#8f6238', '#b3834c', '#cfa268', '#e2bd87'))))
for name, ramp in (('green', ('#1f3a30', '#2f5a48', '#47795f', '#c9a445')), ('honey', ('#7a4d1e', '#a8702c', '#cc9443', '#7f2b25')), ('wine', ('#4a1b1f', '#6e2a2c', '#93403c', '#d8cba6'))):
    # A blank of one color, whipped with thread of another where its rings are bound on.
    RODS.put(name, on_end(art('bbbwbbbsbbbbbwbb', ink(ramp)))); RODS.put(name + '_side', on_end(art('ssswsssdssssswss', ink(ramp))))
RODS.put('reel_black', art("""
    hyk
    kgk""", {'h': '#4b4d54', 'k': '#26272c', 'y': BRASS[3], 'g': BRASS[1]})); RODS.put('reel_brass', art("""
    wtb
    btd""", ink(BRASS, t='#d9d3bd'))); RODS.put('plate_black', art("""
    hk
    kk""", {'h': '#4b4d54', 'k': '#26272c'})); RODS.put('plate_brass', art("""
    wb
    bs""", ink(BRASS))); RODS.put('steel', art("""
    bw
    db""", ink(STEEL))); RODS.put('float', art("""
    rR
    wc""", {'r': '#d2402f', 'R': '#a52a22', 'w': '#f0eada', 'c': '#cfc7b2'})); RODS.put('float_top', art("""
    rr
    Rr""", {'r': '#d2402f', 'R': '#a52a22'})); RODS.put('line', on_end(art('wwcwwwcwwwwcwwcw', {'w': '#d9dcd2', 'c': '#b4bab4'})))


@piece('rods_low')
def rods_low():
    """A shelf for the butts, a board with teeth for the shafts. The third rod's float is hooked over a tooth, its line up to the tip."""
    e = [b(2, .8, 11.4, 14, 2.4, 16, 'cedar_x'), b(2, 11.2, 14, 14, 13, 16, 'cedar_x')] + [b(x0, 11.4, 12.2, x1, 12.8, 14, 'cedar_x', only=['north', 'east', 'west', 'up', 'down']) for x0, x1 in ((13, 14), (9.4, 10.6), (5.4, 6.6), (2, 3))]
    for x, name, metal, top, reel in ((12, 'green', 'black', 6, 6.4), (8, 'honey', 'brass', 7, 7.2), (4, 'wine', 'black', 5.2, 5.6)):
        e += [b(x - 1, 2.4, 12, x + 1, top, 14, '@cork', RODS, up='@plate_black'), b(x - .5, top, 12.5, x + .5, 16, 13.5, f'@{name}_side', RODS, north='@' + name, only=['north', 'east', 'west', 'south']),
              b(x - 1.5, reel, 10.6, x + 1.5, reel + 2, 12.6, '@plate_' + metal, RODS, north='@reel_' + metal, up='@reel_' + metal, down='@!reel_' + metal, south='@reel_' + metal),
              b(x - 2.3, reel + .5, 10.9, x - 1.5, reel + 1.1, 11.5, '@steel', RODS), b(x - .8, reel + 2.3, 12.2, x + .8, reel + 4.4, 13.8, '@cork', RODS)]
    return 'rods', e + [b(4.8, 12.8, 12, 6.8, 14.8, 14, '@float', RODS, up='@float_top', down='@!float'), b(5.65, 14.8, 12.85, 5.95, 16, 13.15, '@line', RODS, only=['north', 'south', 'east', 'west'])]


@piece('rods_high')
def rods_high():
    e = [b(2, 3, 13.4, 14, 4.5, 16, 'cedar_x')]
    for x, name, bend, top in ((12, 'green', 8, 14), (8, 'honey', 6, 10.4), (4, 'wine', 8.4, 12.4)):
        turn = {'spin': {'origin': [x, bend, 13], 'axis': 'z', 'angle': -22.5}} if name == 'wine' else {}
        def blank(half, y0, y1, at, **how):
            return b(x - half, y0, 13 - half, x + half, y1, 13 + half, (f'@{name}_side', 0, at), RODS, north=('@' + name, 0, at), **how)
        e += [blank(.4, 0, bend, 11 - bend), blank(.25, bend - .1, top, 4, **turn), b(x - .3, 1.7, 12, x + .3, 2.3, 12.6, '@steel', RODS), b(x - .25, bend - .8, 12.1, x + .25, bend - .3, 12.6, '@steel', RODS), b(x - .3, top, 12.5, x + .3, top + .5, 13.3, '@steel', RODS, **turn)]
    return 'rods', e + [b(5.65, 0, 12.85, 5.95, 12, 13.15, '@line', RODS)]


# ------------------------------------------------------------------------------------------------ on the floor
# What stands on boards shows no underside.
SIDES = ['north', 'south', 'east', 'west', 'up']
ROPE = sheet('rope', 16)
ROPE.put('lay', art("""
    wbsbwbsbwbsb
    bsdbbsdbbsdb""", ink(CORD))); ROPE.put('lay_up', on_end(art("""
    wbsbwbsbwbsb
    bsdbbsdbbsdb""", ink(CORD)))); ROPE.put('tar', art("""
    bsb
    sds""", ink(('#1f1815', '#2f2520', '#453730', '#5a4a40'))))


@piece('rope')
def rope():
    """Laid by hand, three rounds and none quite over the other; the end comes out from under the lowest."""
    def length(x0, y, z0, x1, z1, at, **turn):
        across = x1 - x0 > z1 - z0
        return b(x0, y, z0, x1, y + 1.3, z1, ('@lay', at, 0), ROPE, up=('@lay' if across else '@lay_up', *((at, 0) if across else (0, at))), only=SIDES, **turn)

    def round_(cx, cz, r, y, parts):
        """Eight lengths: four straight ones, and across each corner one more, a tenth higher so that no two tops lie in one plane."""
        half, t = r * .4142, 1.5; out = []
        for k in parts:
            far = k in (2, 6, 3, 5)
            if k in (2, 6):
                x0 = cx - r if k == 2 else cx + r - t; out.append(length(x0, y, cz - half, x0 + t, cz + half, k))
            else:
                turn = {'spin': {'origin': [cx, y, cz], 'axis': 'y', 'angle': 45 if k in (1, 5) else -45}} if k % 2 else {}
                z0 = cz + r - t if k in (3, 4, 5) else cz - r; out.append(length(cx - half, y + .1 * (k % 2), z0, cx + half, z0 + t, k, **turn))
        return out
    e = round_(8.4, 8.6, 4.3, 0, range(8)) + round_(8.8, 8.3, 4, 1.3, range(8)) + round_(8.3, 8.7, 3.8, 2.6, (1, 2, 3, 4, 5))
    # The last round goes down among the others at both its ends.
    e += [length(6.7, 2.6, 4.9, 9.9, 6.4, 0, spin={'origin': [6.7, 3.2, 5.6], 'axis': 'z', 'angle': -22.5}), length(10.6, 2.6, 7.1, 12.1, 10.3, 6, spin={'origin': [11.4, 3.2, 10.3], 'axis': 'x', 'angle': -22.5})]
    end = {'spin': {'origin': [6.8, 0, 5], 'axis': 'y', 'angle': -22.5}}
    return 'rope', e + [b(2.5, 0, 4.3, 6.9, 1.2, 5.7, ('@lay', 1, 0), ROPE, only=SIDES, **end), b(3.2, 0, 4.1, 4.3, 1.5, 5.9, '@tar', ROPE, only=SIDES, **end)]


ZINC = ('#5d686e', '#79868c', '#95a2a6', '#b2bdbf')
SHINE = '#d5dddb'
RUST = ('#54291b', '#7a3f23', '#a0592f', '#bf783f')
GLASS = {'brown': ('#351408', '#5e260f', '#8f3f15', '#dd8f42'), 'green': ('#1a3a25', '#2c5c38', '#437f4e', '#8cc08f'), 'clear': ('#6f8b90', '#9db7ba', '#c3d6d4', '#eef6f2')}


def glass(own, *colors, **caps):
    """The parts of the bottles that stand in a piece: the light runs down their left side. A cap is named for the neck it is on."""
    for name in colors:
        k = ink(GLASS[name]); own.put(name + '_neck', on_end(art('wbsbb', k))); own.put(name + '_mouth', art('d', k)); own.put(name + '_top', art("""
            bs
            ws""", k)); own.put(name + '_body', art("""
            wb
            ws
            bs
            ws
            bd""", k))
    for name, (color, dark, light) in caps.items():
        own.put(name + '_neck', on_end(art('cbwbs', ink(GLASS[color], c=dark)))); own.put(name + '_mouth', plain(1, 1, light))


def bottle(own, name, x, z, y0, y1, y2, spin=None):
    """A body two across from y0 to y1, and its neck up to y2."""
    turn = {'spin': {'origin': [x + 1, y0, z + 1], 'axis': spin[0], 'angle': spin[1]}} if spin else {}
    body = [b(x, y0, z, x + 2, y1, z + 2, f'@{name}_body', own, up=f'@{name}_top', only=SIDES, **turn)] if y1 > y0 else []
    return body + [b(x + .5, y1, z + .5, x + 1.5, y2, z + 1.5, f'@{name}_neck', own, up=f'@{name}_mouth', only=SIDES, **turn)]


CHEST = sheet('chest'); glass(CHEST, gold=('brown', '#a87d25', '#dcb650'), red=('green', '#9a2d27', '#d2523c'), blue=('clear', '#34608c', '#5b8fbf'), brass=('brown', '#8f6a20', '#c39a3c'), white=('green', '#b9b5a6', '#ece7d8'))
ENAMEL = ink(RED, c=CREAM[2], C=CREAM[1], h=CREAM[3], z=ZINC[2], Z=ZINC[1], H=SHINE, r=RUST[2], R=RUST[1])
CHEST.put('front', art("""
    zHHzzzzzzHzzzZ
    bwwwbbbbbbwbbs
    bbbbbbbbbbbbsb
    hhcccchcccccCc
    ccCccccccCccCC
    bbbbbbsbbbbssb
    sbbbbbbbbssbsr
    ssrssssssssrRs""", ENAMEL)); CHEST.put('end', art("""
    zzHzzzzZ
    bwwbbbbs
    bbbbbbbs
    hhccccCC
    ccccCccC
    bbbbbbss
    bbsbbbbs
    srssssrs""", ENAMEL)); CHEST.put('dent', art("""
    dbs
    sZd
    dbZ
    ssd""", ENAMEL)); CHEST.put('inside', art("""
    cccccccccccc
    CCcCCCCcCCCC
    CCCCCCCCCCCC
    CCCCCCCCCCCC
    CCCCCCCCCCCC
    CCCCCCCCCCCC
    CCCCCCCCCCCC
    CCCCCCCCCCCC""", ENAMEL)); CHEST.put('trim', art("""
    zHzzzzzHHzzzzz
    ZZzZZZZZzZZZZZ""", ENAMEL)); CHEST.put('trim_up', on_end(art('zzHzzzz', ENAMEL)))
CHEST.put('lid', art("""
    zHHzzzzzzHzzzZ
    bbwwbbbbbbbwbs
    hhcccchcccccCC
    cCccccccccCccC
    bbbbbbbbbbbbbs
    bbsbbbbbbssbbs
    ssssssssdsssdd""", ENAMEL)); CHEST.put('liner', art("""
    CCCCCCCCCCCC
    ChhccccccccC
    CcccccchcccC
    CcccccccccCC
    CcCccccccCCC
    CCCCCCCCCCCC""", ENAMEL)); CHEST.put('ice', art("""
    sbbwbbsbbwbb
    bwwbbsbbwwbs
    bbsbbwwbbbbb
    dsbbbbwbsbwb
    bbwwbbbbdsbb
    bbbwbsbbbbww""", ink(('#7fa3b8', '#a5c4d3', '#cbe0e8', '#f2f9f9')))); CHEST.put('lump', art("""
    wwb
    wbs
    bss""", ink(('#7fa3b8', '#a5c4d3', '#dcebf0', '#ffffff')))); CHEST.put('foot', art("""
    kkgkkkkkkkgkkk
    kkkkkkgkkkkkkk""", {'k': '#241f20', 'g': '#38302f'})); CHEST.put('steel', art("""
    HzzZ
    zzZZ
    HzZZ
    zZZZ""", ENAMEL))


@piece('ice_chest')
def ice_chest():
    """Steel, open: its lid leans back on the hinge. The corner at the right of the front has been dropped on something hard."""
    def wall(x0, y0, z0, x1, z1, y1=9, **faces):
        return b(x0, y0, z0, x1, y1, z1, None, CHEST, **faces)
    open_ = {'spin': {'origin': [8, 9, 10.5], 'axis': 'x', 'angle': 22.5}}
    e = [b(1.6, 0, 3.8, 14.4, 1, 9.8, '@foot', CHEST, only=['north', 'south', 'east', 'west']),
         wall(3, 1, 3, 15, 4, north='@front', south='@inside', east=('@end', 6.5, 0), west=('@end', 5, 0), up='@trim'), wall(1, 5, 3, 3, 4, north=('@front', 12, 0), south='@inside', west='@end', down='@foot', up=('@trim', 12, 0)),
         wall(1.7, 1, 3.6, 3, 4.6, 5, north='@dent', west=('@dent', 1, 0)), wall(1, 1, 4, 2, 10.5, west=('@end', 1, 0), east='@inside', north=('@end', 5, 0), south=('@front', 13, 0), up='@trim_up'),
         wall(14, 1, 4, 15, 10.5, east='@end', west='@inside', south=('@front', 0, 0), up='@trim_up'), wall(2, 1, 9.5, 14, 10.5, south=('@front', 1, 0), north='@inside', up='@trim'),
         b(2, 6.4, 4, 14, 7.3, 9.5, None, CHEST, up='@ice'), b(9.6, 7, 4.2, 12.4, 8.1, 6.4, '@lump', CHEST, spin={'origin': [11, 7, 5], 'axis': 'y', 'angle': 22.5}), b(3, 7, 7, 5.4, 7.9, 9.3, '@lump', CHEST),
         b(1, 9, 10.5, 15, 15.4, 11.6, None, CHEST, north='@lid', south='@lid', east=('@end', 0, 1), west=('@end', 6.9, 1), up='@trim', down='@foot', **open_), b(2, 9.7, 10.2, 14, 14.8, 10.6, '@liner', CHEST, only=['north', 'up', 'down', 'east', 'west'], **open_),
         b(7, 6.6, 2.5, 9, 9.2, 3, '@steel', CHEST), b(11.6, 1.6, 2.4, 12.8, 2.8, 3, ('@steel', 2, 1), CHEST)]
    for x0, x1, x2, x3 in ((15, 15.3, 15.3, 16), (.7, 1, 0, .7)):
        e += [b(x0, 6.4, 5, x1, 7.8, 9, '@steel', CHEST), b(x2, 5.8, 5.2, x3, 6.8, 8.8, '@steel', CHEST)]
    for name, x, z, y, spin in (('gold', 12, 7, 10.6, ('z', 22.5)), ('red', 8.4, 7.2, 11.2, None), ('blue', 5.6, 5, 10.7, ('x', -22.5)), ('brass', 6.6, 7.4, 10.4, ('z', 22.5)), ('white', 2.8, 4.6, 10.8, None)):
        e += bottle(CHEST, name, x - .5, z - .5, 7, 7, y, spin)
    return 'chest', e


def steps(sides, y0, y1, nudge=0, **faces):
    """A round body in steps: boxes set through one another, by half their width and half their depth. `nudge` parts their tops."""
    return [b(8 - w, y0 + i * nudge, 8 - d, 8 + w, y1 + i * nudge, 8 + d, **faces) for i, (w, d) in enumerate(sides)]


def hoop(half, reach, y0, y1, out, inner, top):
    """The open end of such a body, a pixel thick: four sides, and the four corners between them."""
    near, far = 8 - reach, 8 + reach; lo, hi = 8 - half, 8 + half; e = []
    for x0, z0, x1, z1, within in ((lo, near, hi, near + 1, ['south']), (lo, far - 1, hi, far, ['north']), (near, lo, near + 1, hi, ['east']), (far - 1, lo, far, hi, ['west']), (near + 1, near + 1, lo, lo, ['south', 'east']),
                                   (hi, near + 1, far - 1, lo, ['south', 'west']), (near + 1, hi, lo, far - 1, ['north', 'east']), (hi, hi, far - 1, far - 1, ['north', 'west'])):
        e.append(b(x0, y0, z0, x1, y1, z1, out, up=top, only=SIDES, **{f: inner for f in within}))
    return e


def rows(top, text, k):
    """A picture sixteen across of which a piece only shows some rows: those, from the row `top` on; above and below them their neighbors go on."""
    im = art(text, k); out = Image.new('RGBA', (16, 16))
    for y in range(16):
        line = im.crop((0, min(max(y - top, 0), im.height - 1), im.width, min(max(y - top, 0), im.height - 1) + 1))
        for x in range(16):
            out.putpixel((x, y), line.getpixel((min(max(x - (16 - im.width) // 2, 0), im.width - 1), 0)))
    return out


ZINCS = ink(ZINC, H=SHINE, r=RUST[2], R=RUST[1])
picture('zinc', rows(7, """
    wHwbwwHw
    dssddssd
    bwbbbbss
    bwwbbsbs
    HwwbwbbH
    dssdssdd
    bwbbbsbs
    bbwbrbss
    RrRsrrRs""", ZINCS)); picture('zinc_side', rows(7, """
    wwbHwbww
    sddssdss
    bbwbbsbs
    bwwbbbss
    wHwbbwwb
    ssdddsds
    bwbsbbbs
    rbwbbbrs
    rRrrsRrr""", ZINCS)); picture('zinc_in', rows(7, """
    bwbbbwbb
    ssbsssbs
    dsddsddd""", ZINCS)); picture('zinc_rim', rows(4, """
    wwHwwbww
    Hwwbwwww
    wwbwwwHw
    bwwwwwwb
    wwwwHwww
    wbwwwwww
    wwwHwwbw
    wwwwwwww""", ZINCS))
PAIL = sheet('pail', 16)
PAIL.put('water', art("""
    kkkkkk
    kmrrmk
    krkkrk
    krkkmk
    kkrrkk
    kkkkmk""", {'k': '#1d2d3d', 'm': '#36546b', 'r': '#86aabd'})); PAIL.put('wire', on_end(art("""
    bwbbwbbb
    ssdssdss""", ink(ZINC)))); PAIL.put('wire_x', art("""
    bwbbwbbb
    ssdssdss""", ink(ZINC))); PAIL.put('hold', art("""
    wbbs
    bsds""", ink(CEDAR[1:5]))); PAIL.put('ear', art("""
    wb
    bs""", ink(ZINC)))


@piece('pail')
def pail():
    """Under the leak. The wire has fallen forward and lies about the front, its wooden hold in the middle."""
    side = {'north': 'zinc', 'south': 'zinc', 'east': 'zinc_side', 'west': 'zinc_side', 'only': ['north', 'south', 'east', 'west']}
    e = steps(((2, 3), (3, 2)), 0, 3, **side) + steps(((2.5, 3.5), (3.5, 2.5)), 3, 6, **side) + hoop(2, 4, 6, 9, 'zinc', 'zinc_in', 'zinc_rim') + [b(5, 6, 5, 11, 7, 11, None, PAIL, up='@water')]
    for x0, x1, near in ((12, 12.4, 12.1), (3.6, 4, 3.5)):
        e += [b(x0, 6.8, 7.2, x1, 8.6, 8.8, '@ear', PAIL), b(near, 7.3, 3.4, near + .4, 7.7, 8.2, '@wire_x', PAIL, up='@wire', down='@wire', spin={'origin': [8, 7.5, 8], 'axis': 'x', 'angle': -22.5})]
    return 'pail', e + [b(3.5, 5.4, 3.3, 11, 5.8, 3.7, '@wire_x', PAIL), b(11, 5.41, 3.3, 12.5, 5.79, 3.7, '@wire_x', PAIL), b(6.2, 5.1, 3, 9.8, 6.1, 4, '@hold', PAIL)]


# From its lid down: rust along the worn rim and the two ribs, and where it has run from them; one stripe of cream between the ribs.
PARK = ink(('#1e3a2f', '#2a4f3f', '#386350', '#4a7a60'), r=RUST[2], R=RUST[1], D=RUST[0], o=RUST[3], c=CREAM[2], C=CREAM[1], h=CREAM[3])
picture('drum', art("""
    bbbbbbbbbbbbbbbb
    bboorwwrrobwrRrb
    bbbwwbbrbbbbssbb
    bbbwwbbbbbbbssbb
    bbwwbbbbbbsbbssb
    bbbwwbbbbbbssssb
    bbrorrwrrobrrRsb
    bbbwRbbbbrbbssRb
    bhhccccccccccCCb
    bchhccbccccCCCsb
    bbbwwbbbbbbbsssb
    bborrwwrrrobrrRb
    bbbwrbbbRbbbssbb
    bbbwwbbbbbbsssRb
    bbwbbbsbbbbbssRb
    bbRrRsrrRsRrRDDb""", PARK)); picture('drum_side', art("""
    bbbbbbbbbbbbbbbb
    bbrwworrwbrrrRRb
    bbbwbbbbbbbrssbb
    bbwwbbbbbbbbbssb
    bbbwwbbbsbbbsssb
    bbbwbbbbbbbbbssb
    bbwrrorrbwrorrRb
    bbbwwRbbbbbRsssb
    bchccccccccccCCb
    bcchccccbccCCCCb
    bbbwwbbbbbbssssb
    bbrrowwrrrbwrRRb
    bbbwwbbrbbbRsssb
    bbwwbbbbbbbbbssb
    bbbwbbbbsbbssRsb
    bbrRRrsrRrrRRDDb""", PARK)); picture('drum_in', art("""
    ssssssssssssssss
    DRRDDRRRDRRDDRRD
    ddDddddDdddddDdd
    kkkdkkkkkdkkkkdk
    kkkkkkkkkkkkkkkk""" + "\n    kkkkkkkkkkkkkkkk" * 11, PARK | {'k': '#15241e'})); picture('drum_rim', art("""
    rorrwwrorrrwbrro
    orwbrrrowbrrorrb
    rrowrrbwrroorrwr
    wrrorobrrrowbrro
    bworrrrorwrrrbwr
    rrrowbrrorrwwrro
    orrrrowrrbwrorrr
    rwbrorrrorrrowbr
    rorrrwbrrrorrrro
    wrrobrrowrrrbwrr
    rorrrrorrbwrorrw
    brrwrorrrorrrrob
    rroorrwbrrrowrrr
    wbrrrorrrwrrorrb
    rrorwrrrorrbrrwr
    orrrrbwrorrrrorr""", PARK))
BARREL = sheet('barrel'); glass(BARREL, 'brown', 'green')
BARREL.put('trash', art("""
    kkkkgkkkkk
    kgkppkkmkk
    kkpPPkgmmk
    kkkPkkkkkk
    kmkkkkRrkg
    kmmkgkrRkk
    kkkkkkkkkk
    gkppkkmkkk
    kkkPPkkmmk
    kkkkgkkkkk""", {'k': '#1c1a19', 'g': '#33302c', 'm': '#4a4a45', 'p': '#a89a7f', 'P': '#7d7159', 'r': '#a2352c', 'R': '#6e211d'}))
KRAFT = ('#7d5d38', '#9c7a4d', '#b8955f', '#d0b07a')
BARREL.put('bag', art("""
    wwbbsb
    wbbbsb
    wbbsbb
    bbbsbs
    bbsbbs""", ink(KRAFT))); BARREL.put('bag_top', art("""
    wbbbbw
    bddddb
    bdddds
    bddddb
    wbbbsb""", ink(KRAFT, d='#4a3520')))


@piece('barrel')
def barrel():
    """An oil drum somebody painted for the park, full to a hand below the rim."""
    side = {'north': 'drum', 'south': 'drum', 'east': 'drum_side', 'west': 'drum_side'}; round_ = ((3, 6), (5, 5), (6, 3))
    e = steps(round_, 0, 12, only=['north', 'south', 'east', 'west'], **side)
    for y in (4, 9):
        e += steps([(w + .4, d + .4) for w, d in round_], y, y + 1, .1, up='drum_rim', down='drum_in', **side)
    e += hoop(3, 6, 12, 15, 'drum', 'drum_in', 'drum_rim') + [b(3, 12, 3, 13, 12.7, 13, None, BARREL, up='@trash')]
    e += [b(7.6, 12.2, 6, 12.2, 15.2, 10, '@bag', BARREL, up='@bag_top', only=SIDES, spin={'origin': [10, 12, 8], 'axis': 'z', 'angle': 22.5})]
    return 'barrel', e + bottle(BARREL, 'brown', 4.2, 5, 12.5, 13.6, 15.7) + bottle(BARREL, 'green', 5.6, 8.6, 12.5, 13.2, 15.3, ('x', 22.5))


PINE = ('#6d4a2a', '#94683b', '#b58650', '#cfa46c')
CRATE = sheet('crate'); glass(CRATE, 'brown', 'green', 'clear')
CRATE.put('low', art("""
    wwbbbbwwbbbbbs
    bdbbsssbbbbsdb
    bsssbbbssssbbs""", ink(PINE))); CRATE.put('slat', art("""
    wwwbbrrrbbrbbb
    bdbbrbrrrrbsdb
    bbssbrrrssrbbs""", ink(PINE, r='#9a4b38'))); CRATE.put('end', art("""
    bbwwwbbbwb
    bbbbbbsssb
    bsddbbddbb
    ssbbbbbbbs
    bbsssbbssd""", ink(PINE))); CRATE.put('inner', art("""
    sssbbssssssbbs
    dssssddsssssss
    ssddsssssddssd
    ddssssddssssdd
    dddddddddddddd""", ink(PINE))); CRATE.put('floor', on_end(cedar(12, 14, 71, 1, 8, 5)))
CRATE.put('lath', art("""
    bbbwwbbbbswbbb
    ssdsssssdsssds
    dsdddsdddddsdd""", ink(PINE))); CRATE.put('lath_up', on_end(art('bbwwbbbbswbbbb', ink(PINE)))); CRATE.put('rope', art("""
    wbswbswb
    sdbsdbsd""", ink(CORD))); CRATE.put('rope_up', on_end(art("""
    wbswbswb
    sdbsdbsd""", ink(CORD)))); CRATE.put('base', art("""
    sbbs
    bddb
    bdsb
    sbbs""", ink(GLASS['brown'])))


@piece('crate')
def crate():
    """For empties. Twelve places; seven are taken, one of them by a bottle that somebody put in on its head."""
    def board(x0, y0, z0, x1, y1, z1, **faces):
        return b(x0, y0, z0, x1, y1, z1, None, CRATE, **faces)
    e = [board(1, 0, 2, 15, 2.6, 14, north='@low', south='@!low', east=('@low', 0, 0), west=('@low', 2, 0), up='@floor')]
    e += [board(1, 4, z, 15, 7, z + 1, north=out, south=back, east='@lath', west='@lath', up='@lath', down='@inner') for z, out, back in ((2, '@slat', '@inner'), (13, '@inner', '@low'))]
    e += [board(x, 2.6, 3, x + 1, 7.4, 13, east=out, west=back, north='@lath_up', south='@lath_up', up='@lath_up') for x, out, back in ((14, '@end', '@inner'), (1, '@inner', '@end'))]
    e += [board(2, 2.6, z, 14, 5.2, z + .5, north='@lath', south='@lath', up='@lath') for z in (6, 9.4)] + [board(x, 2.6, 3, x + .5, 5.1, 13, east='@lath', west='@lath', up='@lath_up') for x in (4.8, 7.8, 10.7)]
    e += [board(x0, 4.7, 5.6, x1, 5.7, 10.4, north='@rope', south='@rope', east='@rope', west='@rope', up='@rope_up', down='@rope_up') for x0, x1 in ((15, 15.9), (.1, 1))]
    for name, x, z, top in (('brown', 11.6, 3.5, 9.5), ('green', 5.5, 3.3, 9.2), ('brown', 8.6, 6.8, 9.6), ('clear', 2.4, 7.1, 9.3), ('brown', 5.7, 10.3, 9.4), ('green', 11.4, 10.6, 9.6)):
        e += bottle(CRATE, name, x, z, 2.6, 6.6, top)
    return 'crate', e + [board(2.5, 2.6, 10.2, 4.5, 6.9, 12.2, north='@brown_body', south='@brown_body', east='@brown_body', west='@brown_body', up='@base')]


WAX = ('#a8842c', '#cfae44', '#e8cc68', '#f6e6a0')
CANDLE = sheet('candle', 16)
CANDLE.put('tin', art("""
    wHwwbwww
    dssddssd
    bwwbbbsb
    bwbbsbbs
    RrsbbsrR""", ZINCS)); CANDLE.put('lip', art("""
    wHwbw
    bwkKw""", ZINCS | {'k': ZINC[0], 'K': '#3b3a38'})); CANDLE.put('lip_up', art("""
    w
    b
    w""", ZINCS)); CANDLE.put('soot', art("""
    kKkskKkk
    KKKkKKKK""", {'k': '#3b3a38', 'K': '#242322', 's': ZINC[0]})); CANDLE.put('wax', art("""
    sbbb
    bwwb
    bwwb
    bbbs""", ink(WAX))); CANDLE.put('wick', plain(1, 1, '#2b2320')); CANDLE.put('flame', art("""
    o
    y
    w""", {'o': '#f08a2c', 'y': '#ffc64e', 'w': '#fff3bd'})); CANDLE.put('tip', plain(1, 1, '#f08a2c')); CANDLE.put('wire', art('bwbbsb', ink(ZINC))); CANDLE.put('wire_up', on_end(art('bwbbsb', ink(ZINC))))


@piece('candle')
def candle():
    """Citronella, to keep the gnats off. Its flame shines of itself; the game gives the light."""
    e = [b(6, 0, 6, 10, 4, 10, ('@tin', 0, 1), CANDLE, only=['north', 'south', 'east', 'west'])]
    for x0, z0, x1, z1, within, top in ((5.8, 5.8, 10.2, 6.5, 'south', '@lip'), (5.8, 9.5, 10.2, 10.2, 'north', ('@lip', 0, 1)), (5.8, 6.5, 6.5, 9.5, 'east', '@lip_up'), (9.5, 6.5, 10.2, 9.5, 'west', '@lip_up')):
        e.append(b(x0, 4, z0, x1, 5, z1, '@tin', CANDLE, up=top, **{within: '@soot'}))
    for x in (10.2, 5.5):
        e.append(b(x, 4.3, 5.4, x + .3, 4.6, 8, '@wire', CANDLE, up='@wire_up', down='@wire_up', spin={'origin': [8, 4.45, 8], 'axis': 'x', 'angle': -22.5}))
    flame = [b(7.5, 4.9, 7.5, 8.5, 6.3, 8.5, ('@flame', 0, 1), CANDLE, only=SIDES, up='@tip'), b(7.75, 6.3, 7.75, 8.25, 7, 8.25, ('@flame', 0, 0), CANDLE, only=SIDES)]
    for f in flame:
        f['shade'] = False; f['neoforge_data'] = {'block_light': 15, 'sky_light': 0}
    whole = e + [b(5.6, 3.15, 5.3, 10.4, 3.45, 5.6, '@wire', CANDLE), b(6.4, 4, 6.4, 9.6, 4.4, 9.6, None, CANDLE, up='@wax'), b(7.8, 4.4, 7.8, 8.2, 5, 8.2, '@wick', CANDLE)] + flame
    # It stands on a table, whose top is three pixels below the candle's own cell.
    for f in whole:
        for corner in ('from', 'to'):
            f[corner] = [f[corner][0], round(f[corner][1] - 3, 4), f[corner][2]]
        if 'rotation' in f:
            f['rotation'] = f['rotation'] | {'origin': [f['rotation']['origin'][0], round(f['rotation']['origin'][1] - 3, 4), f['rotation']['origin'][2]]}
    return 'candle', whole


def states(kinds, models):
    variants = {f'facing={facing},kind={kind}': {'model': NS + F.home + kind, **({'y': y} if y else {})} for kind in kinds if kind in models for facing, y in FACING_Y.items()}
    return variants, {k for k in kinds if k in models}


if __name__ == '__main__':
    F.write(__doc__, "The boat shelter's gear", states)

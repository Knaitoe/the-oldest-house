#!/usr/bin/env python3
"""0.4.848 (docs/STAIRCASE_ROOMS_0_4_848.md): the house itself, round the rooms of the family off the great staircase, and the street before it.

Ruth, Jonah, Mara and Bell live in a brick terrace: warm, ordinary, a little worn. Their small things had been drawn already; what stood round them was
still the game's own planks, wool, birch and glass. Here is what the rooms and the street are built of (labyrinth/HouseholdRoomsRegistry.java):

- whole blocks: the dining room's paneling, plaster, the two floors of boards, the kitchen's linoleum and its glazed tiles, the airing cupboard's painted
  boards; outside, brick, slates (and a flight of them for the roof), flagstones, a curbstone, the road, and the sky of a night, of an early morning and of a wet day;
- household_room_door: the painted door of four panels between two rooms;
- leak_wallpaper: the roses on the walls, with a baseboard along the floor's course and a picture rail and a cornice along the ceiling's;
- household_window: a sash window, a piece to a block, bare or with one of three pairs of curtains;
- household_terrace: the windows and front doors of the houses across the street, let into the same brick.

Each picture that is laid many times is plain; what marks a block has now and then is on further looks of it that turn up rarely (tools/looks.py). A
pixel of a picture is a pixel of the model throughout. Run with --check to compare without writing.
"""
import json
import random
import re
import sys
from PIL import Image
import flicker
import looks
from fittings import FACING_Y, Family, put, stair_states
from redrawn import A, NS, ROOT, art, finish, mix, tone

HOME = 'block/household_house/'
JAVA = ROOT / 'src/main/java/io/github/knaitoe/theoldesthouse/labyrinth'
PICTURES, DATA = {}, {}

# The woodwork's paint, the cupboard's, the doors' green, brass; the paper's four; the dining room's oak and the two floors; what is laid and built outside.
PAINT, CREAM, GREEN, BRASS = '#e6e0d1', '#dccfb2', '#a9b498', '#b5975a'
GROUND, LEAF, STEM, ROSE = '#e6d8b8', '#a3a981', '#878f68', '#b9695a'
OAK, BOARDS, DARK_BOARDS = '#5d402b', '#8c6a47', '#523c2b'
BRICK, MORTAR, SLATE, STONE = '#78493c', '#5b4a43', '#465061', '#a19989'
PAVING, GRANITE, ASPHALT = '#7d7972', '#94959a', '#3b3c40'
NIGHT, DAWN, OVERCAST = '#0b0f1c', '#56637b', '#98a1ab'


# ------------------------------------------------------------------------------------------------ strokes
def new(w=16, h=16, c=None):
    im = Image.new('RGBA', (w, h), (0, 0, 0, 0))
    return fill(im, 0, 0, w, h, c) if c else im


def fill(im, x0, y0, x1, y1, c):
    """From one corner up to the other, as a box is told."""
    for y in range(y0, y1):
        for x in range(x0, x1):
            put(im, x, y, c)
    return im


def lift(im, x, y, k):
    """One pixel some steps lighter or darker than it was."""
    if 0 <= x < im.width and 0 <= y < im.height and im.getpixel((x, y))[3]:
        put(im, x, y, tone(im.getpixel((x, y)), k))


def cut(view, across, down):
    """One block's share of a picture several blocks wide."""
    return view.crop((across * 16, down * 16, across * 16 + 16, down * 16 + 16))


# ------------------------------------------------------------------------------------------------ whole blocks: indoors
def plaster(look=0):
    """An old ceiling: distemper over plaster, hardly a brush mark to be seen. In further looks a hair of a crack."""
    im = new(c='#dcd7c9'); rnd = random.Random(8101)
    for _ in range(5):
        x, y, n, k = rnd.randrange(12), rnd.randrange(16), rnd.randint(3, 5), rnd.choice((-4, 4))
        for i in range(n):
            lift(im, x + i, y, k)
    if look == 1:
        im = looks.crack(im, (3, 12), (1, -1), 9, 8102, -18)
    elif look == 2:
        im = looks.crack(im, (12, 11), (-1, -1), 7, 8105, -14)
    return im


# Each of the four boards of a block keeps its own tone in every look, so that it runs on from block to block for as long as the room is.
OWN = (0, 5, -4, 2)


def floorboards(base, look=0):
    """Four boards a block, running east and west. Further looks: another run of the grain, the end of a board, wear."""
    im = new(); rnd = random.Random(f'{base} {look % 4}')
    for n, own in enumerate(OWN):
        for y, k in enumerate((4, 0, -2, -26)):
            fill(im, 0, 4 * n + y, 16, 4 * n + y + 1, tone(base, own + k))
        for _ in range(2):
            x, y, long = rnd.randrange(1, 8), rnd.randrange(3), rnd.randint(4, 7); k = rnd.choice((-8, -8, 7))
            for i in range(long):
                lift(im, x + i, 4 * n + y, k)
    if look in END:
        n, x = END[look]
        fill(im, x, 4 * n, x + 1, 4 * n + 3, tone(base, OWN[n] - 26))
    elif look == 8:
        for x, y, long in ((2, 5, 6), (6, 6, 8), (4, 9, 9), (7, 4, 4), (3, 10, 4)):
            for i in range(long):
                lift(im, x + i, y, 9)
    return im


END = {4: (0, 5), 5: (1, 11), 6: (2, 4), 7: (3, 10)}


def lino(look=0):
    """Printed squares a quarter of a block wide, worn dull. In further looks a heel has left its mark, or a chair has been drawn back."""
    im = new(); cream, green = '#cdc3a7', '#95a18c'
    for y in range(16):
        for x in range(16):
            put(im, x, y, cream if (x // 4 + y // 4) % 2 == 0 else green)
    marks = {1: ((4, 10, -9), (5, 9, -18), (6, 9, -18), (7, 8, -9)), 2: ((8, 4, 8), (9, 4, 12), (10, 5, 12), (11, 5, 12), (12, 6, 8)),
             3: ((9, 12, -9), (10, 12, -15), (11, 11, -15), (12, 11, -9)), 4: ((3, 11, 8), (4, 11, 12), (5, 11, 12), (6, 12, 12), (7, 12, 8))}
    for x, y, k in marks.get(look, ()):
        lift(im, x, y, k)
    return im


def tiles(look=0):
    """Glazed white tiles, four a block, a light along the upper edge of each. In further looks one of them has crazed or is a shade off the rest."""
    im = new(); glaze, joint = '#e2e1d7', '#c5c3b7'
    for y in range(16):
        for x in range(16):
            u, v = x % 8, y % 8; put(im, x, y, joint if u == 7 or v == 7 else tone(glaze, 9 if v == 0 or u == 0 and v < 4 else -6 if v == 6 or u == 6 else 0))
    if look in (1, 2):
        i, j = ((1, 0), (0, 1))[look - 1]
        for y in range(7):
            for x in range(7):
                p = im.getpixel((i * 8 + x, j * 8 + y)); put(im, i * 8 + x, j * 8 + y, mix(p, '#d3c9a8', .22))
    elif look == 3:
        for x, y in ((9, 5), (10, 4), (11, 4), (12, 3), (12, 2)):
            lift(im, x, y, -20)
    return im


def painted_boards(look=0):
    """Tongue-and-groove boards painted cream, four a block, a groove between them. In further looks the paint is chipped down to the wood."""
    im = new()
    for x, k in enumerate((7, 0, -4, -28) * 4):
        fill(im, x, 0, x + 1, 16, tone(CREAM, k))
    x, y, n = {1: (4, 10, 3), 2: (12, 3, 2)}.get(look, (0, 0, 0))
    for i in range(n):
        put(im, x, y + i, mix(CREAM, '#a5835a', .6))
    return im


def wainscot(look=0):
    """Oak paneling a block high: a cap rail along the top, two sunk panels, a stile between them that the next block shares, and the baseboard."""
    im = new(c=OAK)
    for y, k in ((0, 36), (1, 16), (2, -30), (13, 24), (14, 2), (15, -24)):
        fill(im, 0, y, 16, y + 1, tone(OAK, k))
    # A panel lies deeper than its frame: its upper and left edges are in the frame's shadow, the lower and right ones catch the light.
    for x in (1, 9):
        fill(im, x, 4, x + 6, 12, tone(OAK, 8)); fill(im, x, 11, x + 6, 12, tone(OAK, 28)); fill(im, x + 5, 4, x + 6, 12, tone(OAK, 28)); fill(im, x, 4, x + 6, 5, tone(OAK, -28)); fill(im, x, 4, x + 1, 12, tone(OAK, -28))
    for x, y, n in {0: ((3, 6, 5), (12, 5, 4)), 1: ((4, 5, 4), (11, 7, 4)), 2: ((3, 5, 3), (11, 6, 5))}[look % 3]:
        for i in range(n):
            lift(im, x, y + i, -8)
    if look == 3:
        for x in (4, 5, 6, 7):
            lift(im, x, 14, 12)
    return im


def oak_top():
    im = new(c=tone(OAK, 10)); rnd = random.Random(8210)
    for _ in range(9):
        x, y, n = rnd.randrange(10), rnd.randrange(16), rnd.randint(4, 6)
        for i in range(n):
            lift(im, x + i, y, rnd.choice((-8, -8, 6)))
    return im


# ------------------------------------------------------------------------------------------------ whole blocks: outdoors
def brick(look=0):
    """Four courses of red-brown brick, every other one half a brick along, sooty mortar between them. In further looks one brick was fired darker, or has been
    put in new. The houses across the street are built of this very picture."""
    im = new(c=MORTAR); own = {(0, 0): 0, (0, 1): 5, (1, 0): -5, (1, 1): 3, (2, 0): 4, (2, 1): -4, (3, 0): 2, (3, 1): -3}
    # Only bricks that lie wholly within the block are ever another tone: half of one, cut off at the block's edge, would show where the blocks are.
    own.update({1: {(1, 1): -15}, 2: {(2, 1): -14}, 3: {(0, 1): 13}, 4: {(3, 1): -13}, 5: {(2, 0): 12}, 6: {(0, 0): -13}}.get(look, {}))
    for row in range(4):
        for y, k in enumerate((8, 0, -6)):
            for x in range(16):
                at = x + (4 if row % 2 else 0)
                if at % 8 != 7:
                    put(im, x, 4 * row + y, tone(BRICK, own[row, at // 8 % 2] + k))
    return im


# Where one slate ends and the next begins, in two courses that take turns; a slate is five or six pixels wide and shows eight of its length.
JOINTS = ((4, 9, 15), (1, 7, 12))


def slate(deep, along, look=0):
    """The color of a roof at a spot told by how far up the slope it is and how far along it. A course is eight pixels: the slate's worn lower edge, which
    catches the light, its face, and the shadow of the course above."""
    course, v = deep // 8 % 2, deep % 8; ends = JOINTS[course]; n = sum(e < along % 16 for e in ends) % 3
    own = ((0, 7, -5), (3, -6, 5))[course][n] + {1: {(0, 1): -14}, 2: {(1, 2): 12}, 3: {(1, 1): -10, (0, 2): 8}}.get(look, {}).get((course, n), 0)
    if along % 16 in ends:
        return tone(SLATE, -18)
    return tone(SLATE, own + (14, 2, 0, 0, 0, 0, -4, -22)[v])


def slates(look=0):
    im = new()
    for y in range(16):
        for x in range(16):
            put(im, x, y, slate(15 - y, x, look))
    return im


def slates_up(shape, look=0):
    """The same courses on a step of the roof looked down upon: it rises to the east, and goes round an outer or an inner corner of the roof."""
    im = new()
    for z in range(16):
        for x in range(16):
            deep, along = {'straight': (x, z), 'outer': (min(x, z), max(x, z)), 'inner': (max(x, z), min(x, z))}[shape]; put(im, x, z, slate(deep, along, look))
            if shape != 'straight' and x == z:
                put(im, x, z, tone(SLATE, 16 if shape == 'outer' else -30))
    return im


def specks(im, seed, many, tones):
    """Single grains, no two of them touching, not in the rows at the block's edge."""
    rnd = random.Random(seed); done = set()
    for _ in range(many):
        x, y = rnd.randrange(1, im.width - 1), rnd.randrange(1, im.height - 1)
        if not any((x + i, y + j) in done for i in (-2, -1, 0, 1, 2) for j in (-1, 0, 1)):
            done.add((x, y)); lift(im, x, y, rnd.choice(tones))
    return im


def paving(look=0):
    """One flag a block, a joint along two of its edges, so that two flags share one. Flags differ a shade; now and then one is cracked across."""
    base = tone(PAVING, (0, 5, -5)[look % 3]); im = specks(new(c=base), 8301 + look, 7, (-6, -6, 5))
    for i in range(1, 16):
        put(im, i, 1, tone(base, 7)); put(im, 1, i, tone(base, 7))
    for i in range(16):
        put(im, i, 0, tone(PAVING, -24)); put(im, 0, i, tone(PAVING, -24))
    if look == 6:
        for x, y in ((9, 1), (9, 2), (8, 3), (8, 4), (9, 5), (9, 6), (10, 7), (10, 8), (9, 9), (8, 10), (8, 11), (7, 12), (7, 13), (7, 14), (6, 15)):
            put(im, x, y, tone(PAVING, -20))
    return im


def curb(side, look=0):
    """A stone a block long. Its top is worn pale; from the side that is a pale edge over the gray."""
    im = specks(new(c=tone(GRANITE, 0 if side else 16)), 8310 + 10 * look + side, 16, (-8, -8, 7))
    if side:
        fill(im, 0, 0, 16, 1, tone(GRANITE, 28)); fill(im, 0, 1, 16, 2, tone(GRANITE, 14)); fill(im, 0, 1, 1, 16, tone(GRANITE, -26))
    else:
        for i in range(16):
            put(im, i, 0, tone(GRANITE, -22)); put(im, 0, i, tone(GRANITE, -22))
    return im


def road(look=0):
    """Asphalt at night: next to nothing on it. In a further look a crack that was filled with tar."""
    im = specks(new(c=ASPHALT), 8320, 12, (-4, 5))
    if look == 1:
        im = looks.crack(im, (3, 4), (1, 1), 9, 8321, -9)
    return im


def sky(name, look=0):
    """One color and nothing else, so that nobody can tell where one block ends; a rare look of the night has a star. The band over the roofs before sunrise
    goes from a dull rose up into the morning's own gray in four steps. On a wet day it is the pale gray of low cloud."""
    im = new(c={'night': NIGHT, 'overcast': OVERCAST}.get(name, DAWN))
    if name == 'night' and look:
        x, y, k = ((5, 9, 62), (11, 4, 44), (8, 12, 52))[look - 1]; put(im, x, y, tone(NIGHT, k))
    if name == 'dawn_low':
        for y0, y1, c in ((12, 16, '#a37a70'), (8, 12, '#907477'), (5, 8, '#7c6e7b'), (2, 5, '#69697c')):
            fill(im, 0, y0, 16, y1, c)
    return im


# ------------------------------------------------------------------------------------------------ the paper
ROSES = """
    ..rrr...........
    .rRRdr..........
    .rdrRr..........
    ..rdr...........
    ....sll.........
    .ll.sL..........
    ..Lss...........
    ...s............
    ...........rrr..
    ..........rdRRr.
    ..........rRrdr.
    ...........rdr..
    ..........lls...
    ...........Ls.ll
    ............ssL.
    .............s.."""


def paper(course='middle'):
    """Small roses, each with two leaves, in rows that take turns: a print that has faded halfway into its ground."""
    rose, leaf, stem = mix(ROSE, GROUND, .52), mix(LEAF, GROUND, .42), mix(STEM, GROUND, .38)
    im = art(ROSES, {'.': GROUND, 'l': leaf, 'L': tone(leaf, -6), 's': stem, 'r': rose, 'R': tone(rose, 10), 'd': tone(rose, -14)})
    if course == 'foot':
        # The paper was cut to end above a row of roses, not across their heads.
        fill(im, 0, 8, 16, 11, GROUND)
        for y, k in ((11, 14), (12, 0), (13, 0), (14, -10), (15, -34)):
            fill(im, 0, y, 16, y + 1, tone(PAINT, k))
    elif course == 'head':
        for y, c in enumerate((tone(PAINT, 14), tone(PAINT, 6), tone(PAINT, -16), tone(PAINT, -4), tone(PAINT, -4), tone(PAINT, 14), tone(PAINT, -18), tone(GROUND, -22))):
            fill(im, 0, y, 16, y + 1, c)
    return im


# ------------------------------------------------------------------------------------------------ the door between two rooms
def panel(im, x0, y0, x1, y1, base):
    """Sunk into its door: shadow along the upper and the left edge, light along the others."""
    fill(im, x0, y0, x1, y1, tone(base, 5)); fill(im, x0, y1 - 1, x1, y1, tone(base, 20)); fill(im, x1 - 1, y0, x1, y1, tone(base, 20)); fill(im, x0, y0, x1, y0 + 1, tone(base, -30)); fill(im, x0, y0, x0 + 1, y1, tone(base, -30))


def room_door():
    """Four panels, two tall over two short. The hinges are on the left; the knob, and the wood where hands have worn the paint through, on the right."""
    im = new(16, 32, GREEN)
    fill(im, 0, 0, 16, 1, tone(GREEN, 18)); fill(im, 0, 0, 1, 32, tone(GREEN, 12)); fill(im, 15, 1, 16, 32, tone(GREEN, -20)); fill(im, 0, 31, 16, 32, tone(GREEN, -30))
    for x0 in (3, 9):
        panel(im, x0, 3, x0 + 4, 15, GREEN); panel(im, x0, 20, x0 + 4, 28, GREEN)
    for y in (5, 25):
        put(im, 0, y, '#8d8468'); put(im, 0, y + 1, '#6b634c')
    fill(im, 13, 16, 15, 17, tone(BRASS, 34)); fill(im, 13, 17, 15, 18, tone(BRASS, -20)); fill(im, 13, 18, 15, 19, tone(GREEN, -26))
    for x, y, c in ((15, 14, '#b39a74'), (15, 15, '#a78c64'), (15, 16, '#a78c64'), (15, 19, '#b39a74'), (14, 14, tone(GREEN, 12)), (6, 30, tone(GREEN, 16)), (7, 30, tone(GREEN, 16)), (10, 29, tone(GREEN, 12)), (15, 29, '#b39a74')):
        put(im, x, y, c)
    return im


# ------------------------------------------------------------------------------------------------ boxes for the windows and the terrace
b = Family('household_window', 'household_house', 'HouseholdWindowBlock.java', 'Sash Window').b


def across(side):
    """Boxes for one piece of a window. What lies across it is told from the window's outer edge inward, so that its left and right pieces are one drawing;
    a middle piece has no such edge and is told from its left. Two of a box's faces are named by it too: `outer` and `inner`."""
    right = side == 'right'; way = {'outer': 'west' if right else 'east', 'inner': 'east' if right else 'west'}

    def at(near, far, y0, y1, z0, z1, all_, only, **more):
        x0, x1 = (near, far) if right else (16 - far, 16 - near)
        return b(x0, y0, z0, x1, y1, z1, all_, only=[way.get(f, f) for f in only], **more)
    return at


def glowing(e, light):
    e['shade'] = False
    for f in e['faces'].values():
        f['neoforge_data'] = {'block_light': light, 'sky_light': 0, 'ambient_occlusion': False}
    return e


def reached(boxes, light):
    """What is let into a wall, or stands out from it, is lit from the block it looks at, and to the side, above and below that is brick: pitch dark. So much
    light reaches those faces all the same."""
    for e in boxes:
        for side, i, end in (('east', 0, 'to'), ('west', 0, 'from'), ('up', 1, 'to'), ('down', 1, 'from')):
            if side in e['faces'] and e['from'][2] < 5 and (e['from'][2] < 0 or 0 < e[end][i] < 16):
                e['faces'][side]['neoforge_data'] = {'block_light': light, 'sky_light': 0}
    return boxes


def every(boxes):
    """The boxes in one row, whatever lists they came in, without those that show nothing."""
    out = []
    for e in boxes:
        out += every(e) if isinstance(e, list) else [e] if e['faces'] else []
    return out


def built(boxes, particle, layer=None, occlusion=False):
    boxes = every(boxes); used = sorted({f['texture'][1:] for e in boxes for f in e['faces'].values()})
    m = {'ambientocclusion': occlusion, 'textures': {**{u: NS + HOME + u for u in used}, 'particle': NS + HOME + particle}, 'elements': boxes}
    return {**m, 'render_type': 'minecraft:' + layer} if layer else m


# ------------------------------------------------------------------------------------------------ the sash window
SIDES = ('left', 'middle', 'right')


def window_view():
    """The whole of a window three blocks wide as one sees it from its room, or from the street: the frame, the two sashes and the rail where they meet."""
    im = new(48, 32); p = lambda k: tone(PAINT, k)
    fill(im, 0, 0, 48, 1, p(4)); fill(im, 0, 1, 48, 2, p(-24)); fill(im, 0, 2, 48, 3, p(12))
    fill(im, 0, 15, 48, 16, p(16)); fill(im, 0, 16, 48, 17, p(-22))
    fill(im, 0, 28, 48, 29, p(14)); fill(im, 0, 29, 48, 30, p(-4)); fill(im, 0, 30, 48, 31, p(-24)); fill(im, 0, 31, 48, 32, p(0))
    for x, k in ((0, 4), (1, -18), (46, -26), (47, 0)):
        fill(im, x, 0 if x in (0, 47) else 1, x + 1, 32, p(k))
    for x, k in ((2, 14), (45, 6)):
        fill(im, x, 2, x + 1, 30, p(k))
    for x in (15, 16, 31, 32):
        fill(im, x, 3, x + 1, 15, p(6)); fill(im, x, 17, x + 1, 28, p(6))
    # Where the paint has come off the wood: by the catch, and along the foot of the lower sash, where the wet runs.
    for x, y in ((21, 15), (22, 15), (38, 29), (39, 29), (40, 29), (39, 28), (6, 29)):
        put(im, x, y, mix(PAINT, '#a5835a', .55))
    return im


GLINTS = {'high_left': ((9, 4), (8, 5), (7, 6), (6, 7), (11, 5), (10, 6)), 'high_middle': ((12, 7), (11, 8), (10, 9)), 'high_right': ((5, 5), (4, 6), (3, 7), (6, 7), (5, 8)),
          'low_left': ((11, 6), (10, 7), (9, 8)), 'low_middle': ((6, 3), (5, 4), (4, 5), (3, 6), (7, 5), (6, 6)), 'low_right': ((10, 4), (9, 5), (8, 6), (7, 7))}


def glints(name):
    im = new()
    for i, (x, y) in enumerate(GLINTS[name]):
        put(im, x, y, '#e6eeee' if i < 4 else '#c3d0d2')
    return im


CLOTH = {'check': '#e6dfcf', 'rose': '#e9ddcf', 'red': '#7c2a28'}
BANDS = {'check': '#a9463d', 'rose': '#bf8b7f', 'red': '#a5843f'}


def cloth(kind):
    """What each pair of curtains is made of: gingham, a thin stuff with small roses on it, a heavy plain one."""
    im = new(c=CLOTH[kind])
    if kind == 'check':
        for y in range(16):
            for x in range(16):
                put(im, x, y, ('#e6dfcf', '#cc8f83', '#a9463d')[(x // 2 % 2 == 0) + (y // 2 % 2 == 0)])
    if kind == 'rose':
        colors = {'R': tone(ROSE, 34), 'r': tone(ROSE, 6), 'd': tone(ROSE, -26), 'l': LEAF}
        # The left curtain shows the stuff's left half, the right one the other: in each a rose by turns at one edge and at the other, a bud between.
        for x0, y0, drawn in ((1, 1, ('Rrr', 'rdr', 'lrl')), (4, 9, ('Rrr', 'rdr', 'lrl')), (5, 4, ('r', 'l')), (2, 13, ('r', 'l'))):
            for x1 in (x0, 16 - x0 - len(drawn[0])):
                for y, row in enumerate(drawn):
                    for x, c in enumerate(row):
                        put(im, x1 + x, y0 + y, colors[c])
    return im


def draped(kind, right):
    """A curtain two blocks high, seen from the room: cloth, with the folds it falls in."""
    im = new(16, 32); own = cloth(kind); folds = (-22, -6, 10, 2, -14, 6) if kind != 'red' else (-26, -6, 18, 4, -18, 10)
    for y in range(32):
        for x in range(16):
            near = 15 - x if right else x; put(im, x, y, tone(own.getpixel((x, y % 16)), folds[(near - 1) % 6]))
    return im


def curtain(kind, side, row):
    """One side's curtain, a block of it. It hangs from the rod in soft folds, is held to the wall by a band below the middle, and falls to the sill."""
    at = across(side)

    def fall(near, far, y0, y1, z0, *ends):
        """One fold or two; its ends are drawn where the cloth stops or steps back."""
        return at(near, far, y0, y1, z0, 3, 'cloth_' + kind, ['north', 'south', 'inner', *(['outer'] if near > 1 else []), *ends], north=f'{kind}_{row}_{side}')
    if row == 'high':
        return [fall(1, 3, 0, 13, 1.5), fall(3, 5, 0, 13, 1), fall(5, 7, 5, 13, 1.5, 'down'), fall(5, 6, 0, 5, 1.5)]
    return [fall(1, 3, 1, 16, 1.5), fall(3, 5, 1, 16, 1), fall(5, 6, 11, 16, 1.5, 'down'), fall(5, 6, 1, 6, 1.5, 'up'), at(1, 5.4, 8, 9, .7, 3.2, 'band_' + kind, ['north', 'south', 'inner', 'up', 'down'])]


def window(row, side, kind):
    """A block of a window. The lower sash is the one nearer the room; the upper one runs behind it, and they meet at one rail."""
    at = across(side); middle = side == 'middle'; view, back = f'{row}_{side}', f'{row}_' + SIDES[2 - SIDES.index(side)]; jamb, board = (0, 0) if middle else (2, 1)

    def wood(near, far, y0, y1, z0, z1, *ends):
        return at(near, far, y0, y1, z0, z1, 'paint', ['north', 'south', *ends], north=view, south=back)
    # The box the sashes run in, thin boards that line the opening in the wall before and behind it, and the two sills.
    if row == 'high':
        out = [wood(jamb, 16, 14, 16, 4, 12, 'down'), at(board, 16, 15, 16, 0, 4, 'paint', ['north', 'down']), at(board, 16, 15, 16, 12, 16, 'paint', ['south', 'down'])]
    else:
        out = [wood(jamb, 16, 0, 2, 4, 12, 'up'), at(0, 16, 0, 1, 0, 4, 'sill', ['north', 'up']), at(0, 16, 0, 2, 12, 16, 'stone', ['south', 'up'])]
    if not middle:
        low = row == 'low'; out += [wood(0, 2, 0, 16, 4, 12, 'inner'), at(0, 1, int(low), 16, 0, 4, 'paint', ['north', 'inner']), at(0, 1, 2 * low, 16, 12, 16, 'paint', ['south', 'inner'])]
    # The sash: its two rails, its stile, half a glazing bar toward each neighbor, and the glass.
    if row == 'high':
        y0, y1, z = 1, 13, 8; out += [wood(jamb, 16, 0, 1, 5, 11, 'up'), wood(jamb, 16, 13, 14, 8, 11, 'down')]
    else:
        y0, y1, z = 4, 15, 5; out += [wood(jamb, 16, 15, 16, 5, 11, 'down'), wood(jamb, 16, 2, 4, 5, 8, 'up')]
    out += [wood(15.5, 16, y0, y1, z + 1, z + 2, 'outer'), wood(0, .5, y0, y1, z + 1, z + 2, 'inner') if middle else wood(2, 3, y0, y1, z, z + 3, 'inner'),
            at(.5 if middle else 3, 15.5, y0, y1, z + 1.5, z + 1.5, None, ['north', 'south'], north='glass_' + view, south='glass_' + back)]
    # Brass: the catch on the rail where the sashes meet, and what one lifts the lower one by.
    if row == 'high' and middle:
        out.append(at(6, 10, 1, 1.5, 6, 7.5, 'rod', ['north', 'south', 'outer', 'inner', 'up']))
    if row == 'low' and not middle:
        out.append(at(8, 11, 2.5, 3.5, 4.5, 5, 'rod', ['north', 'outer', 'inner', 'up', 'down']))
    if kind != 'none' and row == 'high':
        out.append(at(board, 16, 13, 14, 1, 2, 'rod', ['north', 'south', 'up', 'down']))
        if kind == 'check':
            out.append(at(jamb, 16, 11, 14, .5, 1, 'cloth_check', ['north', 'south', 'up', 'down']))
        if not middle:
            out += [at(1, 2, 12.5, 14.5, .5, 2.5, 'rod', ['north', 'south', 'inner', 'up', 'down']), at(1, 2, 13, 14, 2.5, 4, 'rod', ['inner', 'up', 'down'])]
    if kind != 'none' and not middle:
        out += curtain(kind, side, row)
    return built(out, 'paint', 'cutout')


# ------------------------------------------------------------------------------------------------ the houses across the street
def dressed():
    """The stone about their windows and doors: a lintel along the top of the picture, a sill and a step lower down, each paler along its upper edge."""
    im = new(c=STONE)
    for y, k in {0: 16, 3: -18, 12: 18, 13: -8, 14: 14, 15: -14}.items():
        fill(im, 0, y, 16, y + 1, tone(STONE, k))
    return im


def street_sash():
    """Two blocks by two of painted wood, seen from the street; the panes are other pictures behind it. Less white than indoors."""
    p = lambda k: tone(PAINT, k - 22); im = new(32, 32, p(0))
    fill(im, 6, 5, 26, 6, p(14)); fill(im, 6, 15, 26, 16, p(18)); fill(im, 6, 16, 26, 17, p(-20)); fill(im, 6, 25, 26, 26, p(12)); fill(im, 6, 26, 26, 27, p(0)); fill(im, 5, 27, 27, 28, p(-14))
    return im


def panes(lit):
    """Behind the sashes: dark glass with a glint and curtains half drawn, or closed curtains with the light on behind them."""
    im = new(32, 32)
    for y in range(32):
        for x in range(32):
            near = max(0, min(x, 31 - x) - 5)
            if lit:
                c = tone('#e6b05a', (-16, 6, 14, -6, -20, 4, 16, 2, -14, 8, 30)[near]) if y > 6 else tone('#c98f43', (-10, 4, 8)[near % 3])
            else:
                c = tone('#4d4a4d', (4, -8, 6, -10, 4, -6)[near]) if near < 6 else '#1b2230'
            put(im, x, y, c)
    if not lit:
        for x, y in ((14, 8), (13, 9), (12, 10), (20, 7), (19, 8), (14, 19), (13, 20), (21, 18), (20, 19), (19, 20)):
            put(im, x, y, '#3e506c')
    return im


def street_door():
    """Four panels under a fanlight, dark green; the letter plate, the knocker and the knob stand out from it and are boxes of their own."""
    green = '#33503f'; im = new(16, 32, green)
    fill(im, 2, 9, 14, 10, tone(green, -20)); fill(im, 2, 10, 3, 30, tone(green, 12)); fill(im, 13, 10, 14, 30, tone(green, -14)); fill(im, 2, 29, 14, 30, tone(green, -16))
    for x in (4, 9):
        panel(im, x, 11, x + 3, 19, green); panel(im, x, 23, x + 3, 28, green)
    fill(im, 2, 5, 14, 8, '#1b2230')
    for x, y in ((3, 7), (4, 6), (5, 5), (10, 6), (9, 7)):
        put(im, x, y, '#3e506c')
    wood = tone(PAINT, -22)
    for x in (5, 10):
        fill(im, x, 5, x + 1, 8, wood)
    return im


def terrace_window(row, side, lit):
    """A quarter of a window: brick, and in it the opening, two pixels deep before the frame; the upper sash stands before the lower one."""
    at, glass = across(side), f'{"lit" if lit else "dark"}_{row}_{side}'

    def wood(near, far, y0, y1, z0, z1, *ends):
        return at(near, far, y0, y1, z0, z1, 'street_wood', ['north', *ends], north=f'street_{row}_{side}')
    out = [b(0, 0, 5, 16, 16, 16, 'brick', only=['south', 'east', 'west', 'up', 'down']), at(0, 5, 0, 16, 0, 5, 'brick', ['north', 'outer', 'inner', 'up', 'down'])]
    if row == 'high':
        out += [at(5, 16, 12, 16, 0, 5, 'brick', ['north', 'up', 'down'], down='stone'), at(3, 16, 12, 16, -1, 0, 'dressed', ['north', 'outer', 'up', 'down'], up='stone', down='stone'),
                wood(5, 6, 0, 12, 2, 5, 'inner'), wood(6, 16, 11, 12, 2, 5, 'down'), wood(6, 7, 0, 11, 3, 5, 'inner'), wood(7, 16, 10, 11, 3, 5, 'down'),
                wood(7, 16, 0, 1, 3, 5, 'up', 'down'), wood(15.5, 16, 1, 10, 3.5, 4.5, 'outer')]
        pane = at(7, 16, 1, 10, 4, 4, glass, ['north'])
    else:
        out += [at(5, 16, 0, 4, 0, 5, 'brick', ['north', 'up', 'down'], up='stone'), at(4, 16, 2, 4, -1, 0, 'dressed', ['north', 'outer', 'up', 'down'], up='stone', down='stone'),
                wood(5, 6, 4, 16, 2, 5, 'inner'), wood(6, 16, 4, 5, 2, 5, 'up'), wood(6, 7, 5, 16, 4, 5, 'inner'), wood(7, 16, 5, 7, 4, 5, 'up'),
                wood(7, 16, 15, 16, 4, 5, 'down'), wood(15.5, 16, 7, 15, 4, 5, 'outer')]
        pane = at(7, 16, 7, 15, 4.5, 4.5, glass, ['north'])
    return built([*reached(out, 11 if lit else 6), glowing(pane, 15) if lit else pane], 'brick', None, True)


def terrace_door(row):
    """A front door one block wide: a stone step, the frame, the leaf set back in it, a rail, the fanlight and a lintel over all."""
    wood, leaf = 'street_wood', f'street_door_{row}'
    out = [b(0, 0, 5, 16, 16, 16, 'brick', only=['south', 'east', 'west', 'up', 'down']), b(0, 0, 0, 1, 16, 5, 'brick', only=['north', 'east', 'west', 'up', 'down']), b(15, 0, 0, 16, 16, 5, 'brick', only=['north', 'east', 'west', 'up', 'down'])]
    if row == 'low':
        out += [b(1, 0, -2, 15, 2, 3, 'dressed', only=['north', 'east', 'west', 'up', 'down'], up='stone', down='stone'), b(1, 2, 2, 2, 16, 5, wood, only=['north', 'east']), b(14, 2, 2, 15, 16, 5, wood, only=['north', 'west']),
                b(2, 2, 3, 14, 16, 5, leaf, only=['north']), b(6, 10, 2.5, 10, 11, 3, 'rod', only=['north', 'east', 'west', 'up', 'down']), b(3, 11, 2, 4, 12, 3, 'rod', only=['north', 'east', 'west', 'up', 'down'])]
    else:
        out += [b(1, 12, 0, 15, 16, 5, 'brick', only=['up', 'down'], down='stone'), b(0, 12, -1, 16, 16, 0, 'dressed', only=['north', 'east', 'west', 'up', 'down'], up='stone', down='stone'),
                b(1, 0, 2, 2, 12, 5, wood, only=['north', 'east']), b(14, 0, 2, 15, 12, 5, wood, only=['north', 'west']), b(2, 11, 2, 14, 12, 5, wood, only=['north', 'down']), b(2, 7, 2, 14, 8, 5, wood, only=['north', 'up', 'down']),
                b(2, 0, 3, 14, 7, 5, leaf, only=['north']), b(2, 8, 4, 14, 11, 4, leaf, only=['north']), b(7.5, 0, 2.5, 8.5, 2, 3, 'rod', only=['north', 'east', 'west', 'up', 'down'])]
    return built(reached(out, 6), 'brick', None, True)


# ------------------------------------------------------------------------------------------------ writing it all down
def names(file, enum, drawn):
    """What the Java calls the values of one of its properties; they have to be the ones that are drawn here."""
    text = (JAVA / file).read_text(); at = text.index(f'enum {enum} implements StringRepresentable {{'); at = text.index('{', at) + 1
    kinds = [k.strip().lower() for k in text[at:text.index(';', at)].split(',') if k.strip()]; assert set(kinds) == set(drawn), (file, enum, 'drawn here or named there, not both', sorted(set(kinds) ^ set(drawn)))
    return kinds


def picture(name, im):
    assert HOME + name not in PICTURES, name
    PICTURES[HOME + name] = im
    return NS + HOME + name


def cube(name, looks_of, turns=(0,)):
    """`looks_of`: the pictures of a whole block, each with how often it is laid, the plain one first."""
    (plain, often), *marked = looks_of; picture(name, plain)
    DATA[f'models/{HOME}{name}.json'] = {'parent': 'minecraft:block/cube_all', 'textures': {'all': NS + HOME + name}}
    DATA[f'blockstates/household_{name}.json'] = {'variants': {'': {'model': NS + HOME + name}}}
    if marked or turns != (0,):
        looks.looks(PICTURES, DATA, 'household_' + name, HOME + name, often, marked, turns, '{}'.format)


def materials():
    cube('ceiling', [(plaster(), 50), (plaster(1), 1), (plaster(2), 1)], looks.EVERY_WAY)
    for name, base in (('boards', BOARDS), ('dark_boards', DARK_BOARDS)):
        cube(name, [(floorboards(base), 12), *((floorboards(base, n), 10) for n in (1, 2, 3)), *((floorboards(base, n), 3) for n in END), (floorboards(base, 8), 1)])
    cube('lino', [(lino(), 24), *((lino(n), 1) for n in (1, 2, 3, 4))])
    cube('tiles', [(tiles(), 24), *((tiles(n), 1) for n in (1, 2, 3))])
    cube('cupboard', [(painted_boards(), 30), *((painted_boards(n), 1) for n in (1, 2))])
    cube('brick', [(brick(), 18), *((brick(n), 1) for n in range(1, 7))])
    cube('slates', [(slates(), 12), *((slates(n), 1) for n in (1, 2, 3))])
    cube('paving', [(paving(), 6), *((paving(n), often) for n, often in ((1, 4), (2, 4), (3, 6), (4, 4), (5, 4), (6, 1)))])
    cube('road', [(road(), 60), (road(1), 1)], looks.EVERY_WAY)
    # Paneling: one picture on all four sides, plain oak over and under it.
    picture('oak', oak_top()); every_ = []
    for n, often in ((0, 6), (1, 6), (2, 6), (3, 1)):
        name = 'wainscot' + (f'_{n}' if n else ''); side = picture(name, wainscot(n))
        DATA[f'models/{HOME}{name}.json'] = {'parent': 'minecraft:block/cube_column', 'textures': {'side': side, 'end': NS + HOME + 'oak'}}; every_.append({'model': NS + HOME + name, 'weight': often})
    DATA['blockstates/household_wainscot.json'] = {'variants': {'': every_}}
    side = picture('curb', curb(1)); every_ = []
    for n in range(3):
        name = 'curb' + (f'_{n}' if n else ''); top = picture(f'curb_top_{n}', curb(0, n)); every_.append({'model': NS + HOME + name, 'weight': 1})
        DATA[f'models/{HOME}{name}.json'] = {'parent': 'minecraft:block/cube_bottom_top', 'textures': {'side': side, 'top': top, 'bottom': top}}
    DATA['blockstates/household_curb.json'] = {'variants': {'': every_}}
    # The sky shines by itself, as much on every side and in any light, so that it is one sky and not a box of blocks.
    for name, stars in (('night', (60, 1, 1, 1)), ('dawn', (1,)), ('dawn_low', (1,)), ('overcast', (1,))):
        states = []
        for n, often in enumerate(stars):
            full = name + (f'_{n}' if n else ''); own = picture(full, sky(name, n)); states.append({'model': NS + HOME + full, **({'weight': often} if len(stars) > 1 else {})})
            DATA[f'models/{HOME}{full}.json'] = {'parent': NS + HOME + name, 'textures': {'sky': own}} if n else {
                'parent': 'minecraft:block/block', 'ambientocclusion': False, 'textures': {'sky': own, 'particle': '#sky'}, 'elements': [
                    {'from': [0, 0, 0], 'to': [16, 16, 16], 'shade': False, 'neoforge_data': {'block_light': 15, 'sky_light': 15}, 'faces': {
                        f: {'texture': '#sky', 'cullface': f} for f in ('north', 'south', 'east', 'west', 'up', 'down')}}]}
        DATA[f'blockstates/household_{name}.json'] = {'variants': {'': states if len(states) > 1 else states[0]}}


def slate_stairs():
    """The game's own flight, but its courses run along the roof on every step and go round its corners."""
    for shape in ('straight', 'outer', 'inner'):
        up = picture('slates_' + shape, slates_up(shape)); own = {'side': NS + HOME + 'slates', 'top': up, 'bottom': NS + HOME + 'slates'}
        DATA[f'models/{HOME}slate_stairs_{shape}.json'] = {'parent': 'minecraft:block/' + {'straight': 'stairs', 'outer': 'outer_stairs', 'inner': 'inner_stairs'}[shape], 'textures': own}
    DATA['blockstates/household_slate_stairs.json'] = {'variants': stair_states((NS + HOME + 'slate_stairs', ''), uvlock=False)}


def door():
    view = room_door()
    for n, half in enumerate(('top', 'bottom')):
        picture('door_' + half, view.crop((0, 16 * n, 16, 16 * n + 16)))
    own = {half: NS + HOME + 'door_' + half for half in ('bottom', 'top')}; variants = {}
    for half, name in (('lower', 'bottom'), ('upper', 'top')):
        for hinge in ('left', 'right'):
            for opened in (False, True):
                model = f'door_{name}_{hinge}' + ('_open' if opened else '')
                DATA[f'models/{HOME}{model}.json'] = {'parent': 'minecraft:block/' + model, 'render_type': 'minecraft:cutout', 'textures': own}
                for facing, y in {'east': 0, 'south': 90, 'west': 180, 'north': 270}.items():
                    y = (y + (90 if hinge == 'left' else 270) * opened) % 360
                    variants[f'facing={facing},half={half},hinge={hinge},open={str(opened).lower()}'] = {'model': NS + HOME + model, **({'y': y} if y else {})}
    DATA['blockstates/household_room_door.json'] = {'variants': variants}


def papers():
    kinds = names('HouseholdPaperBlock.java', 'Course', ('middle', 'foot', 'head'))
    PICTURES['block/leak_wallpaper'] = paper(); plain = NS + 'block/leak_wallpaper'
    DATA['models/block/leak_wallpaper.json'] = {'parent': 'minecraft:block/cube_all', 'textures': {'all': plain}}
    for course in ('foot', 'head'):
        DATA[f'models/{HOME}paper_{course}.json'] = {'parent': 'minecraft:block/cube_column', 'textures': {'side': picture('paper_' + course, paper(course)), 'end': plain}}
    DATA['blockstates/leak_wallpaper.json'] = {'variants': {f'course={k}': {'model': NS + ('block/leak_wallpaper' if k == 'middle' else HOME + 'paper_' + k)} for k in kinds}}


def windows():
    parts = names('HouseholdWindowBlock.java', 'Part', [f'{row}_{side}' for row in ('low', 'high') for side in SIDES]); kinds = names('HouseholdWindowBlock.java', 'Curtain', ('none', *CLOTH)); view = window_view()
    picture('paint', new(c=PAINT)); picture('sill', new(c=tone(PAINT, 8))); picture('stone', specks(new(c=STONE), 8330, 14, (-7, 6))); picture('rod', new(c=BRASS))
    for i, side in enumerate(SIDES):
        for j, row in enumerate(('high', 'low')):
            picture(f'{row}_{side}', cut(view, i, j)); picture(f'glass_{row}_{side}', glints(f'{row}_{side}'))
    for kind in CLOTH:
        picture('cloth_' + kind, cloth(kind)); picture('band_' + kind, new(c=BANDS[kind]))
        for side in ('left', 'right'):
            for j, row in enumerate(('high', 'low')):
                picture(f'{kind}_{row}_{side}', cut(draped(kind, side == 'right'), 0, j))
    variants = {}
    for piece in parts:
        row, side = piece.split('_')
        for kind in kinds:
            # No curtain hangs before the lower middle piece, so that all four are one.
            shown = 'none' if piece == 'low_middle' else kind; model = f'window_{piece}' + ('' if shown == 'none' else '_' + shown); DATA[f'models/{HOME}{model}.json'] = window(row, side, shown)
            for facing, y in FACING_Y.items():
                variants[f'curtain={kind},facing={facing},part={piece}'] = {'model': NS + HOME + model, **({'y': y} if y else {})}
    DATA['blockstates/household_window.json'] = {'variants': variants}


def terraces():
    kinds = names('HouseholdTerraceBlock.java', 'Kind', [f'{lit}_{row}_{side}' for lit in ('dark', 'lit') for row in ('low', 'high') for side in ('left', 'right')] + ['door_low', 'door_high'])
    variants = {}; picture('dressed', dressed()); picture('street_wood', new(c=tone(PAINT, -22)))
    for i, side in enumerate(('left', 'right')):
        for j, row in enumerate(('high', 'low')):
            for name, view in (('street', street_sash()), ('dark', panes(False)), ('lit', panes(True))):
                picture(f'{name}_{row}_{side}', cut(view, i, j))
    for j, row in enumerate(('high', 'low')):
        picture('street_door_' + row, cut(street_door(), 0, j))
    for kind in kinds:
        what, *rest = kind.split('_')
        DATA[f'models/{HOME}terrace_{kind}.json'] = terrace_door(*rest) if what == 'door' else terrace_window(*rest, what == 'lit')
        for facing, y in FACING_Y.items():
            variants[f'facing={facing},kind={kind}'] = {'model': NS + HOME + 'terrace_' + kind, **({'y': y} if y else {})}
    DATA['blockstates/household_terrace.json'] = {'variants': variants}


CALLED = {'wainscot': 'Oak Paneling', 'ceiling': 'Old Plaster Ceiling', 'boards': 'Worn Floorboards', 'dark_boards': 'Dark Floorboards', 'lino': 'Checkered Linoleum', 'tiles': 'White Wall Tiles',
          'cupboard': 'Painted Boards', 'brick': 'Terrace Brick', 'slates': 'Roof Slates', 'slate_stairs': 'Roof Slate Stairs', 'paving': 'Paving Flag', 'curb': 'Curbstone', 'road': 'Asphalt',
          'night': 'Night Sky', 'dawn': 'Morning Sky', 'dawn_low': 'Sky Before Sunrise', 'overcast': 'Gray Sky', 'room_door': 'Painted Room Door', 'window': 'Sash Window', 'terrace': 'House Across the Street'}


def called():
    """What the blocks are called."""
    path = A / 'lang/en_us.json'; lang = json.loads(path.read_text()); own = {'block.the_oldest_house.household_' + k: v for k, v in CALLED.items()}
    own['block.the_oldest_house.leak_wallpaper'] = 'Faded Rose Wallpaper'
    if '--check' in sys.argv:
        assert all(lang.get(k) == v for k, v in own.items()), [k for k, v in own.items() if lang.get(k) != v]
    elif any(lang.get(k) != v for k, v in own.items()):
        path.write_text(flicker.dumps({**lang, **own}, indent=2, ensure_ascii=False) + '\n')


def main():
    drawn = [n[len('household_'):] for n in json.loads('[' + re.search(r'MATERIAL_NAMES=List\.of\((.*?)\);', (JAVA / 'HouseholdRoomsRegistry.java').read_text(), re.S).group(1) + ']')]
    materials(); slate_stairs(); door(); papers(); windows(); terraces()
    missing = [n for n in drawn if f'blockstates/household_{n}.json' not in DATA]; assert not missing, ('whole blocks nobody drew', missing)
    assert {n[len('blockstates/household_'):-5] for n in DATA if n.startswith('blockstates/household_')} == set(CALLED), 'a block without a name'
    shown = {t[len(NS):] for m in DATA.values() for t in m.get('textures', {}).values() if t.startswith(NS)}; assert set(PICTURES) == shown, ('pictures no model uses', sorted(set(PICTURES) ^ shown))
    called()
    finish(__doc__, 'household_house', PICTURES, DATA, 'the household\'s house and street')


if __name__ == '__main__':
    main()

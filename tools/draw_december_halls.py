"""The halls and hazards of the owner's list of December 7. 0.4.801, the Delivery Passage: the roll cages' wire, taped boxes and the
six printed pictures on the boxes (a lamp, an armchair, a clock, a kettle, a rug, a standard lamp), the cage's two halves as models,
its states and its name, and the room's one rug, four blocks by four. 0.4.802, the Soft Landing: the carpet, flat, sagging, dimpled, rolled back and lifted. 0.4.803, the Room Above: the
lath and plaster ceiling, whole and cracked. 0.4.804, the closing fire doors: the doors shut and open, what holds them, the bays,
and the extinguisher and stacking chair as things to carry. 0.4.840: the carpet is an even pile with more than one look, the shut door
two leaves that meet in the middle, and the small things each show pieces of a picture cut to their size. --check verifies
everything."""
from pathlib import Path
from PIL import Image, ImageDraw
import argparse, json, random
import flicker
import looks
from redrawn import Sheet, art, part

ROOT = Path(__file__).resolve().parents[1]; A = ROOT / 'src/main/resources/assets/the_oldest_house'; NS = 'the_oldest_house:'
PICTURES = ['lamp', 'armchair', 'clock', 'kettle', 'rug', 'standard_lamp']
CARD, CARD_DARK, CARD_LIGHT, TAPE, INK = '#a9804f', '#7d5c37', '#c49a66', '#c9b38a', '#2b2622'


def mesh():
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    for i in range(0, 16, 5):
        d.line((i, 0, i, 15), fill='#8e9396'); d.line((0, i, 15, i), fill='#8e9396')
    d.rectangle((0, 0, 15, 15), outline='#6f7477'); d.line((1, 1, 14, 1), fill='#b5babd')
    return im


def card():
    im = Image.new('RGBA', (16, 16), CARD); d = ImageDraw.Draw(im)
    d.line((0, 7, 15, 7), fill=CARD_DARK); d.line((0, 8, 15, 8), fill=TAPE); d.line((0, 15, 15, 15), fill=CARD_DARK)
    d.line((7, 0, 7, 6), fill=TAPE); d.line((1, 1, 5, 1), fill=CARD_LIGHT); d.line((9, 10, 13, 10), fill=CARD_LIGHT)
    return im


def box():
    """0.4.846: the parts store's cardboard box: its top, ten pixels a side, taped along the middle, and below it a long side, ten by five. The roll cages' card had been pressed onto it
    whole, on every face."""
    im = Image.new('RGBA', (16, 16), CARD)
    im.alpha_composite(art("""
        oooooooooo
        o........o
        o.ll.....o
        o........o
        tttttttttt
        ssssssssss
        o........o
        o.....ll.o
        o........o
        oooooooooo
        llllllllll
        ..........
        ..pppp....
        ..........
        oooooooooo""", {'o': '#96703f', 'l': CARD_LIGHT, 't': TAPE, 's': '#b49d74', 'p': CARD_DARK}), (0, 0))
    return im


def wheel():
    im = Image.new('RGBA', (16, 16), '#2e2c2b'); d = ImageDraw.Draw(im); d.rectangle((5, 5, 10, 10), fill='#5b5753')
    return im


def picture(name):
    """A box's side with a label printed in one ink: the thing inside, drawn plainly, as a catalog would. 0.4.846: the box is twelve pixels wide and shows the
    twelve in the middle of the picture, so that the label, ten by ten, has a rim of cardboard all around it."""
    im = card(); d = ImageDraw.Draw(im)
    d.rectangle((3, 3, 12, 12), fill='#e3d8c2')
    if name == 'lamp':
        d.polygon([(5, 4), (10, 4), (11, 8), (4, 8)], outline=INK); d.line((7, 9, 7, 11), fill=INK); d.line((5, 12, 10, 12), fill=INK)
    elif name == 'armchair':
        d.rectangle((5, 4, 10, 8), outline=INK); d.rectangle((3, 7, 12, 10), outline=INK); d.line((4, 11, 4, 12), fill=INK); d.line((11, 11, 11, 12), fill=INK)
    elif name == 'clock':
        d.ellipse((4, 4, 11, 11), outline=INK); d.line((7, 5, 7, 8), fill=INK); d.line((7, 8, 9, 9), fill=INK)
    elif name == 'kettle':
        d.polygon([(5, 6), (10, 6), (11, 11), (4, 11)], outline=INK); d.arc((5, 3, 10, 8), 180, 360, fill=INK); d.line((11, 8, 12, 7), fill=INK)
    elif name == 'rug':
        d.rectangle((4, 5, 11, 10), outline=INK); d.rectangle((6, 7, 9, 8), outline=INK)
        for x in (4, 6, 8, 10, 11): d.point((x, 11), fill=INK); d.point((x, 4), fill=INK)
    elif name == 'standard_lamp':
        d.polygon([(6, 3), (9, 3), (10, 6), (5, 6)], outline=INK); d.line((7, 7, 7, 11), fill=INK); d.line((5, 12, 10, 12), fill=INK)
    return im


def carpet(seed, base='#5e2a23', trodden=False):
    """0.4.840: a low even pile, every second row a shade darker, and here and there a pixel or two of it lying the other way. It was drawn with a frame, bars
    and flecks at fixed places, and a floor of it read as red boards nailed down."""
    im = Image.new('RGBA', (16, 16)); rnd = random.Random(seed)
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), tuple(v + (0 if y % 2 else 4) for v in looks._rgb(base)) + (255,))
    for _ in range(18):
        x, y, k = rnd.randrange(16), rnd.randrange(16), rnd.choice((-3, 3))
        for i in range(rnd.randint(1, 2)):
            looks.tint(im, (x + i) % 16, y, k, 1)
    if trodden:   # where feet have pressed the pile down it is a little paler, and that thins out toward the pile that stands
        for y, row in enumerate(TRODDEN, 2):
            for x, c in enumerate(row):
                if c != '.':
                    looks.tint(im, x, y, '#7c4d43', {'1': .1, '2': .19}[c])
    return im


TRODDEN = ('......11........', '....11111..1....', '..1.112211......', '...11222211.1...', '..1112222211....', '...1122222111...', '.1..1222222111..', '...111222221.1..',
           '....1112221.1...', '.....111211.....', '..1...1111......', '........1.......')


def carpet_roll():
    """The rolled carpet: in the first four rows and columns the end of the roll, wound, with the hessian showing between two turns of pile; below that its
    side, the rows of the pile running round it, darker in the last row, where it lies on the floor."""
    im = Image.new('RGBA', (16, 16)); rnd = random.Random(812)
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), tuple(v + (0 if x % 2 else 4) + rnd.choice((-2, 0, 0, 0, 2)) - 10 * (y == 15) for v in looks._rgb('#5e2a23')) + (255,))
    for y, row in enumerate(('rrrr', 'rhhr', 'rdhr', 'rrrh')):
        for x, c in enumerate(row):
            im.putpixel((x, y), looks._rgb({'r': '#5a2821', 'h': '#8a7a62', 'd': '#3a1a15'}[c]) + (255,))
    return im


RUG_WIDE, RUG_DEEP = 4, 4


def rug():
    """The Delivery Passage room's one rug (the owner, December 8: "the rug is fucked up": it was sixteen little rugs), painted
    whole at sixteen pixels a block, four by four. A worn wool rug of the kind the boxes picture: a dark binding, a faded red border
    with a cream guard either side and small tan squares along it, a dusty rose field with a little abrash, a stepped medallion in
    the middle in navy and cream with navy corners, and the pile worn pale along the west side, where feet go between the door and
    the armchair. Each block shows its own sixteen pixels of it."""
    import random
    W, H = RUG_WIDE * 16, RUG_DEEP * 16
    im = Image.new('RGBA', (W, H)); px = im.load(); rng = random.Random(801)
    for y in range(H):
        for x in range(W):
            k = rng.randint(-6, 6) + (4 if (y // 9) % 2 else 0)
            px[x, y] = (0x8a + k, 0x5a + k, 0x52 + k, 255)
    d = ImageDraw.Draw(im)
    d.rectangle((0, 0, W - 1, H - 1), outline='#3a2622'); d.rectangle((1, 1, W - 2, H - 2), outline='#4a302a')
    d.rectangle((2, 2, W - 3, H - 3), outline='#d2bf98')
    d.rectangle((3, 3, W - 4, 8), fill='#7a2e28'); d.rectangle((3, H - 9, W - 4, H - 4), fill='#7a2e28')
    d.rectangle((3, 3, 8, H - 4), fill='#7a2e28'); d.rectangle((W - 9, 3, W - 4, H - 4), fill='#7a2e28')
    for i in range(11, W - 10, 6):
        for (x0, y0) in ((i, 5), (i, H - 7), (5, i), (W - 7, i)):   # 0.4.846: squares; diamonds three pixels across are plus signs
            d.rectangle((x0, y0, x0 + 1, y0 + 1), fill='#c49a66')
    d.rectangle((9, 9, W - 10, H - 10), outline='#d2bf98')
    cx, cy = W // 2, H // 2
    for r_, col in ((15, '#d2bf98'), (13, '#2f4a5c'), (9, '#8a5a52'), (7, '#d2bf98'), (5, '#2f4a5c'), (2, '#7a2e28')):
        d.polygon([(cx, cy - r_), (cx + r_, cy), (cx, cy + r_), (cx - r_, cy)], fill=col)
    for (sx, sy) in ((1, 1), (-1, 1), (1, -1), (-1, -1)):
        x0, y0 = (10 if sx > 0 else W - 11), (10 if sy > 0 else H - 11)
        d.polygon([(x0, y0), (x0 + sx * 7, y0), (x0, y0 + sy * 7)], fill='#2f4a5c')
    for y in range(10, H - 10):
        for x in range(10, 26):
            r0, g0, b0, a0 = px[x, y]
            if (x + y * 3) % 5: px[x, y] = (min(255, r0 + 14), min(255, g0 + 12), min(255, b0 + 10), a0)
    return im


def underside():
    im = Image.new('RGBA', (16, 16), '#8a7a62'); d = ImageDraw.Draw(im)
    for y in range(1, 16, 3): d.line((0, y, 15, y), fill='#7a6b55')
    return im


# How the plaster has cracked: a few strokes and the lath that shows. 0.4.846 (docs/LAST_DRAWINGS_0_4_846.md): three ways; it had been the same crack in every block.
CRACKS = {1: (((2, 3, 6, 7), (6, 7, 5, 11), (6, 7, 12, 9), (12, 9, 14, 13)), (7, 8, 9, 8)),
          2: (((13, 2, 10, 5), (10, 5, 11, 8), (10, 5, 5, 6), (5, 6, 2, 10), (11, 8, 9, 13)), (7, 6, 8, 6)),
          3: (((3, 13, 6, 10), (6, 10, 10, 11), (6, 10, 7, 5), (7, 5, 12, 2)), (6, 7, 6, 8))}


def plaster(cracked=0):
    im = Image.new('RGBA', (16, 16), '#cfc6b2'); d = ImageDraw.Draw(im)
    for x, y in ((3, 2), (11, 4), (6, 9), (13, 12), (1, 13)): d.point((x, y), fill='#bdb39d')
    d.line((0, 15, 15, 15), fill='#b7ad97')
    if cracked:
        strokes, bare = CRACKS[cracked]
        for stroke in strokes: d.line(stroke, fill='#6d6250')
        d.rectangle(bare, fill='#8b6f4a')
    return im


def lath():
    im = Image.new('RGBA', (16, 16), '#3b2f24'); d = ImageDraw.Draw(im)
    for y in range(1, 16, 4): d.rectangle((0, y, 15, y + 1), fill='#7d6243')
    return im


DOOR, DOOR_DARK, DOOR_LIGHT, STEEL, GLASS, WIRE = '#6f7d74', '#56625a', '#87958b', '#a3a6a8', '#a9bcc0', '#7d8b8e'


def bar(d, x0, x1, ends):
    """The push bar across a leaf, with the bracket at its end and its shadow under it."""
    d.line((x0, 1, x1, 1), fill='#c9cccd'); d.line((x0, 2, x1, 2), fill=STEEL); d.line((x0, 3, x1, 3), fill=DOOR_DARK)
    for x in ends: d.line((x, 1, x, 2), fill='#7c8082')


def kick(d, x0, x1):
    d.rectangle((x0, 11, x1, 15), fill=STEEL); d.line((x0, 11, x1, 11), fill='#c4c7c9'); d.line((x0, 15, x1, 15), fill='#8b8e90')


def glass(d, x0, x1):
    """A wired pane in its frame, the wires two pixels apart."""
    d.rectangle((x0, 2, x1, 14), fill=GLASS, outline=DOOR_DARK)
    for y in (5, 8, 11): d.line((x0 + 1, y, x1 - 1, y), fill=WIRE)
    for x in range(x0 + 3 if x1 - x0 > 5 else x0 + 2, x1 - 1, 3): d.line((x, 3, x, 13), fill=WIRE)
    d.line((x0 + 1, 3, x1 - 1, 3), fill='#96a9ad')


def hinge_side(d, x=0):
    """The side a leaf hangs by: in the shade of the frame, with a hinge to each half."""
    d.line((x, 0, x, 15), fill=DOOR_DARK); d.line((x, 5, x, 7), fill=STEEL); d.point((x, 8), fill='#3f4a43')


def leaf(half):
    """0.4.840: the outer block of a shut leaf, hinges on the left. The leaf goes on into the middle block (meet), so nothing ends at the right side of this
    picture: before, each of the three blocks was a panel with edges and a push bar of its own."""
    im = Image.new('RGBA', (16, 16), DOOR); d = ImageDraw.Draw(im)
    if half == 'lower':
        bar(d, 3, 15, (3,)); kick(d, 2, 15)
    else:
        d.line((0, 0, 15, 0), fill=DOOR_DARK); glass(d, 5, 14)
    hinge_side(d)
    return im


def meet(half):
    """The middle block, where the two leaves meet: the same from either side, a dark seam with a pale edge to each leaf, the bars ending short of it."""
    im = Image.new('RGBA', (16, 16), DOOR); d = ImageDraw.Draw(im)
    if half == 'lower':
        bar(d, 0, 4, (4,)); bar(d, 11, 15, (11,)); kick(d, 0, 5); kick(d, 10, 15)
    else:
        d.line((0, 0, 15, 0), fill=DOOR_DARK)
    for x in (6, 9): d.line((x, 0, x, 15), fill=DOOR_LIGHT)
    d.rectangle((7, 0, 8, 15), fill='#38413c')
    return im


def leaf_open(half):
    """A leaf standing back in the depth of the doorway, nine pixels of it: hinges on the left, everything on it that a shut one has, only narrower."""
    im = Image.new('RGBA', (16, 16), DOOR); d = ImageDraw.Draw(im)
    if half == 'lower':
        bar(d, 2, 6, (2, 6)); kick(d, 1, 7)
    else:
        d.line((0, 0, 15, 0), fill=DOOR_DARK); glass(d, 2, 6)
    d.line((8, 0, 8, 15), fill=DOOR_LIGHT); hinge_side(d)
    return im


def door_edge():
    """The narrow sides of a leaf: the one it hangs by in the first two columns, plain steel-gray paint in the rest."""
    im = Image.new('RGBA', (16, 16), DOOR_DARK); d = ImageDraw.Draw(im)
    d.rectangle((0, 5, 1, 7), fill='#7c8082'); d.line((0, 8, 1, 8), fill='#3f4a43')
    return im


def plain(colour, edge=None):
    im = Image.new('RGBA', (16, 16), colour); d = ImageDraw.Draw(im)
    if edge: d.rectangle((0, 0, 15, 15), outline=edge)
    return im


# 0.4.850: the wooden wedge, a pixel to a pixel of the model: the one under the door, then the two on the store's box.
OAK = {'l': '#a07f56', 'o': '#8a6a45', 'g': '#7c5e3c', 'd': '#6d5234'}
WEDGE = Sheet('block/fire_door/wedge')
WEDGE.put('top', art("""
    llllll
    oogggo
    oooooo
    ggoogg
    dddddd""", OAK))
WEDGE.put('side', art("""
    oooooo
    dggddd""", OAK))
WEDGE.put('end', art("""
    ogggo
    dgogd""", OAK))
WEDGE.put('small_top', art("""
    lod
    lod
    lgd
    lgd
    lod
    lod""", OAK))
WEDGE.put('small_side', art('oogggo', OAK))
WEDGE.put('small_end', art('ogo', OAK))


def extinguisher_sheet():
    """0.4.840: the extinguisher as the item is drawn, unrolled. Five columns and ten rows are its side, lit down the left and dark down the right, with the
    label round it; beside them its top; then the black valve and lever, and in the last column the hose with its horn."""
    im = Image.new('RGBA', (16, 16), '#b3231e'); d = ImageDraw.Draw(im)
    d.rectangle((0, 3, 4, 5), fill='#e8e2d0')
    d.line((0, 0, 0, 9), fill='#d8463e'); d.line((4, 0, 4, 9), fill='#8a1a16'); d.line((0, 3, 0, 5), fill='#f3efe2'); d.line((4, 3, 4, 5), fill='#bfb69f')
    d.line((0, 9, 4, 9), fill='#7a1713'); d.rectangle((6, 1, 8, 3), fill='#c7332c'); d.line((0, 10, 4, 10), fill='#c7332c')
    d.rectangle((10, 0, 14, 15), fill='#2b2622'); d.line((10, 0, 14, 0), fill='#4b443d'); d.point((12, 2), fill='#b9bcbd')
    d.line((15, 0, 15, 15), fill='#24201e'); d.line((15, 7, 15, 9), fill='#4b443d')
    return im


def chair_sheet():
    """The chair's blue plastic: twelve by twelve pixels of it are the seat with its front at the top, the last eight rows of them the back upside down; below
    and beside them its narrow sides."""
    im = Image.new('RGBA', (16, 16), '#264d73'); d = ImageDraw.Draw(im)
    d.rectangle((1, 1, 10, 10), fill='#2f5d8a'); d.line((0, 0, 11, 0), fill='#3a6c9c'); d.line((0, 12, 11, 12), fill='#4a7cab')
    return im


def steel_sheet():
    """Dull steel: a chair's leg with its rubber foot in the first column, the plate of the bracket on the wall with its two screws, and plain metal."""
    im = Image.new('RGBA', (16, 16), '#8d9192'); d = ImageDraw.Draw(im)
    d.line((0, 6, 0, 6), fill='#3a3735'); d.rectangle((2, 0, 6, 10), outline='#6f7375'); d.point((4, 1), fill='#4d5153'); d.point((4, 9), fill='#4d5153')
    return im


def extinguisher_item():
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    d.rectangle((5, 4, 10, 15), fill='#b3231e'); d.line((5, 4, 5, 15), fill='#d8463e'); d.rectangle((5, 8, 10, 10), fill='#e8e2d0')
    d.rectangle((6, 1, 9, 3), fill='#2b2622'); d.line((9, 2, 13, 6), fill='#2b2622'); d.line((13, 6, 13, 12), fill='#2b2622')
    return im


def chair_item():
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    d.rectangle((4, 1, 11, 6), fill='#2f5d8a'); d.rectangle((3, 8, 12, 9), fill='#2f5d8a'); d.line((4, 1, 11, 1), fill='#4a7cab')
    for x in (4, 11): d.line((x, 6, x, 15), fill='#8d9192')
    d.line((3, 10, 3, 15), fill='#8d9192'); d.line((12, 10, 12, 15), fill='#8d9192')
    return im


def textures():
    out = {'block/fire_door/door.png': plain(DOOR), 'block/fire_door/door_glass.png': leaf('upper'), 'block/fire_door/door_kick.png': leaf('lower'),
           'block/fire_door/meet_lower.png': meet('lower'), 'block/fire_door/meet_upper.png': meet('upper'),
           'block/fire_door/open_lower.png': leaf_open('lower'), 'block/fire_door/open_upper.png': leaf_open('upper'),
           'block/fire_door/edge.png': door_edge(), 'block/fire_door/wedge.png': WEDGE.image(), 'block/fire_door/red.png': extinguisher_sheet(),
           'block/fire_door/chair.png': chair_sheet(), 'block/fire_door/steel.png': steel_sheet(),
           'item/fire_extinguisher.png': extinguisher_item(), 'item/stacking_chair.png': chair_item(),'block/lath_ceiling/plaster.png': plaster(), **{f'block/lath_ceiling/cracked{n}.png': plaster(v) for v, n in ((1, ''), (2, '_2'), (3, '_3'))}, 'block/lath_ceiling/lath.png': lath(),'block/soft_carpet/carpet.png': carpet(804), 'block/soft_carpet/carpet_1.png': carpet(805), 'block/soft_carpet/carpet_2.png': carpet(806, trodden=True),
           'block/soft_carpet/roll.png': carpet_roll(), 'block/soft_carpet/dimpled.png': carpet(807, '#43201a'), 'block/soft_carpet/underside.png': underside(),
           'block/delivery/mesh.png': mesh(), 'block/delivery/card.png': card(), 'block/delivery/box.png': box(), 'block/delivery/wheel.png': wheel(), 'block/delivery/rug.png': rug()}
    for p in PICTURES: out[f'block/delivery/picture_{p}.png'] = picture(p)
    return out


def el(a, b, faces):
    return {'from': a, 'to': b, 'faces': {f: {'texture': '#' + t, 'uv': [0, 0, 16, 16]} for f, t in faces.items()}}


def cut(a, b, faces):
    """0.4.840: a piece whose faces each show a part of the picture exactly as large as they are, so that no picture is squeezed onto a small thing. A face is
    given as its picture, and the part then begins where the piece lies in its block, or as (picture, u, v) with the part's upper left corner; a fourth
    entry shows the part the other way round, 'x' from right to left or 'y' upside down."""
    (x0, y0, z0), (x1, y1, z1) = a, b; out = {}
    lies = {'north': (16 - x1, 16 - y1), 'south': (x0, 16 - y1), 'west': (z0, 16 - y1), 'east': (16 - z1, 16 - y1), 'up': (x0, z0), 'down': (x0, 16 - z1)}
    for face, t in faces.items():
        t = (t, *lies[face]) if isinstance(t, str) else t; u, v = t[1:3]; way = t[3] if len(t) > 3 else ''
        w = z1 - z0 if face in ('east', 'west') else x1 - x0; h = z1 - z0 if face in ('up', 'down') else y1 - y0
        uv = [u, v, u + w, v + h]
        out[face] = {'texture': '#' + t[0], 'uv': [uv[2], uv[1], uv[0], uv[3]] if way == 'x' else [uv[0], uv[3], uv[2], uv[1]] if way == 'y' else uv}
    return {'from': a, 'to': b, 'faces': out}


def extinguisher(x, y, z):
    """The extinguisher five pixels round and thirteen high, its corners cut so that it reads as a cylinder. Seen from the east its hose hangs on the right."""
    side = lambda u, w: {s: ('red', u + (0 if s in w else 1), 0) for s in SIDES}
    body = [cut([x, y, z + 1], [x + 5, y + 10, z + 4], {**side(0, ('north', 'south')), 'up': ('red', 5, 1), 'down': ('red', 5, 6)}),
            cut([x + 1, y, z], [x + 4, y + 10, z + 5], {**side(0, ('east', 'west')), 'up': ('red', 6, 0), 'down': ('red', 6, 5)})]
    dark = lambda u, v: {s: ('red', u, v) for s in (*SIDES, 'up', 'down')}
    hose = {s: ('red', 15, 0) for s in (*SIDES, 'up', 'down')}
    return body + [cut([x + 1, y + 10, z + 1], [x + 4, y + 11, z + 4], {**{s: ('red', 0, 10) for s in SIDES}, 'up': ('red', 6, 1)}),
                   cut([x + 2, y + 11, z + 1], [x + 3, y + 12, z + 4], {**dark(10, 3), 'east': ('red', 11, 2), 'west': ('red', 11, 2)}),
                   cut([x + 2, y + 12, z + 1], [x + 3, y + 13, z + 5], {**dark(10, 3), 'east': ('red', 10, 0), 'west': ('red', 10, 0)}),
                   cut([x + 2, y + 11, z], [x + 4, y + 12, z + 1], {**dark(10, 3)}),
                   cut([x + 4, y + 2, z], [x + 5, y + 12, z + 1], hose)]


SIDES = ('north', 'south', 'east', 'west')


def models():
    tex = {'mesh': NS + 'block/delivery/mesh', 'card': NS + 'block/delivery/card', 'wheel': NS + 'block/delivery/wheel', 'particle': NS + 'block/delivery/card'}
    shell = lambda h: el([1, 0, 1], [15, h, 15], {s: 'mesh' for s in SIDES})
    out = {}
    lower = [shell(16), cut([2, 1.5, 2], [14, 15.9, 14], {**{s: ('card', 2, 0) for s in SIDES}, 'up': ('card', 2, 2), 'down': ('card', 2, 2)}),
             el([1, 1, 1], [15, 1.5, 15], {'up': 'mesh', 'down': 'mesh'})]
    for x, z in ((1.5, 1.5), (12.5, 1.5), (1.5, 12.5), (12.5, 12.5)):
        lower.append(cut([x, 0, z], [x + 2, 1, z + 2], {s: ('wheel', 0, 0) for s in (*SIDES, 'down')}))
    out['models/block/delivery/cage_lower.json'] = {'render_type': 'minecraft:cutout', 'textures': tex, 'elements': lower}
    for p in PICTURES:
        t = dict(tex); t['picture'] = NS + f'block/delivery/picture_{p}'
        upper = [shell(14), el([1, 13.9, 1], [15, 14, 15], {'up': 'mesh', 'down': 'mesh'}),
                 cut([2, 0, 2], [14, 12, 14], {'north': ('picture', 2, 2), **{s: ('card', 2, 2) for s in ('south', 'east', 'west', 'up')}})]
        out[f'models/block/delivery/cage_upper_{p}.json'] = {'render_type': 'minecraft:cutout', 'textures': t, 'elements': upper}
    ct = lambda name: {'carpet': NS + 'block/soft_carpet/' + name, 'under': NS + 'block/soft_carpet/underside', 'particle': NS + 'block/soft_carpet/' + name}
    flat = lambda y0, y1: cut([0, y0, 0], [16, y1, 16], {**{s: ('carpet', 0, 0) for s in SIDES}, 'up': 'carpet', 'down': 'under'})
    for n in ('', '_1', '_2'):
        out[f'models/block/soft_carpet/flat{n}.json'] = {'textures': ct('carpet' + n), 'elements': [flat(15, 16)]}
        out[f'models/block/soft_carpet/sag{n}.json'] = {'textures': ct('carpet' + n), 'elements': [flat(14, 15)]}
    out['models/block/soft_carpet/dimpled.json'] = {'textures': ct('dimpled'), 'elements': [flat(14, 15)]}
    # Rolled back to the west wall: a roll along the wall, its row's floor left bare. 0.4.840: its corners are cut and its ends show how it is wound.
    roll = [cut([0, 16, 0], [4, 18, 16], {'north': ('roll', 0, 1, 'x'), 'south': ('roll', 0, 1), 'east': ('roll', 0, 14), 'west': ('roll', 0, 14), 'up': 'carpet', 'down': 'carpet'}),
            cut([1, 15, 0], [3, 19, 16], {'north': ('roll', 1, 0, 'x'), 'south': ('roll', 1, 0), 'east': ('roll', 0, 6), 'west': ('roll', 0, 6), 'up': 'carpet', 'down': 'under'})]
    out['models/block/soft_carpet/rolled.json'] = {'textures': {**ct('carpet'), 'roll': NS + 'block/soft_carpet/roll'}, 'elements': roll}
    out['models/block/soft_carpet/lifted.json'] = {'textures': ct('carpet'), 'elements': []}
    for crack in ('', 'cracked', 'cracked_2', 'cracked_3'):
        t = {'down': NS + 'block/lath_ceiling/' + (crack or 'plaster'), 'lath': NS + 'block/lath_ceiling/lath',
             'particle': NS + 'block/lath_ceiling/plaster'}
        out[f'models/block/lath_ceiling/{crack or "whole"}.json'] = {'textures': t, 'elements': [
            el([0, 0, 0], [16, 16, 16], {**{s: 'lath' for s in SIDES}, 'up': 'lath', 'down': 'down'})]}
    ft = {'door': NS + 'block/fire_door/door', 'glass': NS + 'block/fire_door/door_glass', 'kick': NS + 'block/fire_door/door_kick',
          'meet_lower': NS + 'block/fire_door/meet_lower', 'meet_upper': NS + 'block/fire_door/meet_upper',
          'open_lower': NS + 'block/fire_door/open_lower', 'open_upper': NS + 'block/fire_door/open_upper',
          'edge': NS + 'block/fire_door/edge', 'wedge': NS + 'block/fire_door/wedge', 'red': NS + 'block/fire_door/red',
          'chair': NS + 'block/fire_door/chair', 'steel': NS + 'block/fire_door/steel', 'box': NS + 'block/delivery/box', 'particle': NS + 'block/fire_door/door'}
    E = {**{s: ('edge', 8, 0) for s in SIDES}, 'up': ('edge', 0, 12), 'down': ('edge', 0, 12)}
    # 0.4.840: two leaves that meet in the middle of the middle block. The outer block is drawn for the west, hinges on the left as a reader from the south sees
    # it and on the right from the north; turned about it is the east one.
    for name, face in (('shut_lower', 'kick'), ('shut_glass', 'glass')):
        out[f'models/block/fire_door/{name}.json'] = {'textures': ft, 'elements': [cut([0, 0, 7], [16, 16, 9], {**E, 'south': (face, 0, 0), 'north': (face, 0, 0, 'x')})]}
    for name, face in (('shut_middle', 'meet_lower'), ('shut_upper', 'meet_upper')):
        out[f'models/block/fire_door/{name}.json'] = {'textures': ft, 'elements': [cut([0, 0, 7], [16, 16, 9], {**E, 'south': (face, 0, 0), 'north': (face, 0, 0)})]}
    for side, (x0, x1), inner, outer, way in (('west', (0, 2), 'east', 'west', ''), ('east', (14, 16), 'west', 'east', 'x')):
        for half in ('lower', 'upper'):
            out[f'models/block/fire_door/open_{side}_{half}.json'] = {'textures': ft, 'elements': [
                cut([x0, 0, 0], [x1, 16, 9], {**E, inner: ('open_' + half, 0, 0, way), outer: 'door', 'south': ('edge', 0, 0)})]}
    out['models/block/fire_door/open_mid.json'] = {'textures': ft, 'elements': []}
    wood = {**ft, 's': ft['wedge']}
    out['models/block/fire_door/held_wedge.json'] = {'textures': wood, 'elements': [part(WEDGE, [5, 0, 6], [11, 2, 11], 'end', north='side', south='side', up='top', down='top')]}
    out['models/block/fire_door/held_extinguisher.json'] = {'textures': ft, 'elements': extinguisher(5, 0, 5)}

    def seated(z, deep, top):
        """The chair with its back to the south, its seat from `z` for `deep` pixels: 0.4.840, each face a part of the picture as large as it is."""
        back = z + deep - 2 if top == 16 else z + deep - 1
        parts = [cut([2, 7, z], [14, 8, z + deep], {'north': ('chair', 0, 12), 'south': ('chair', 0, 13), 'east': ('chair', 0, 13), 'west': ('chair', 0, 13),
                                                    'up': ('chair', 0, 0), 'down': ('chair', 0, 12 - deep, 'y')}),
                 cut([2, 8, back], [14, top, back + 1], {'north': ('chair', 0, 20 - top, 'y'), 'south': ('chair', 0, 20 - top, 'y'), 'east': ('chair', 13, 0),
                                                         'west': ('chair', 13, 0), 'up': ('chair', 0, 12)})]
        for x in (2, 13):
            for at in ((z, z + deep - 1) if top == 16 else (z, z + deep - 1)):
                parts.append(cut([x, 0, at], [x + 1, 7, at + 1], {**{s: ('steel', 0, 0) for s in SIDES}, 'down': ('steel', 0, 6)}))
        return parts

    seat = seated(2, 12, 16)
    out['models/block/fire_door/held_chair.json'] = {'textures': ft, 'elements': seat}
    # Match the four-pixel slit in FireDoorBlock: each leaf has moved a pixel back, so its pale edge stands at the slit.
    for half in ('lower', 'upper'):
        out[f'models/block/fire_door/ajar_{half}.json'] = {'textures': ft, 'elements': [
            cut([left, 0, 7], [right, 16, 9], {**E, 'south': ('meet_' + half, u, 0), 'north': ('meet_' + half, 10 - u, 0)}) for left, right, u in ((0, 6, 1), (10, 16, 9))]}
    # The chair rests against the north side. Leave the entry face unobstructed.
    rail = cut([1, 14, 5.9], [15, 15, 7], {s: ('steel', *at) for s, at in {'north': (1, 12), 'south': (1, 12), 'east': (8, 0), 'west': (8, 0), 'up': (1, 12), 'down': (1, 12)}.items()})
    out['models/block/fire_door/barred.json'] = {'textures': ft, 'elements': out['models/block/fire_door/shut_middle.json']['elements'] + [rail] + seated(-5, 11, 14)}
    out['models/block/fire_door/store_chair.json'] = {'textures': ft, 'elements': seat}
    # The tape runs down the box's two ends: their patch is half of the top, turned.
    parcel = cut([3, 0, 3], [13, 5, 13], {'north': ('box', 0, 10), 'south': ('box', 0, 10), 'up': ('box', 0, 0), 'down': ('box', 0, 0)})
    for s in ('east', 'west'):
        parcel['faces'][s] = {'texture': '#box', 'uv': [0, 0, 5, 10], 'rotation': 90}
    out['models/block/fire_door/store_box.json'] = {'textures': wood, 'elements': [
        parcel,
        *(part(WEDGE, [x, 5, 5], [x + 3, 6, 11], north='small_end', south='small_end', east='small_side', west='small_side', up='small_top') for x in (4, 8))]}
    out['models/block/fire_door/store_box_empty.json'] = {'textures': ft, 'elements': [parcel]}
    # The bracket: a plate on the wall that shows above the extinguisher's shoulders, and an arm to either side of it.
    bracket = [cut([0, 3, 5], [1, 14, 10], {**{s: ('steel', 8, 0) for s in SIDES}, 'east': ('steel', 2, 0), 'up': ('steel', 8, 0), 'down': ('steel', 8, 0)})]
    for z in (5, 9):
        bracket.append(cut([1, 8, z], [2, 10, z + 1], {s: ('steel', 8, 0) for s in ('north', 'south', 'east', 'up', 'down')}))
    out['models/block/fire_door/store_extinguisher.json'] = {'textures': ft, 'elements': bracket + extinguisher(1, 2, 5)}
    out['models/block/fire_door/store_bracket.json'] = {'textures': ft, 'elements': bracket}
    out['models/block/fire_door/store_none.json'] = {'textures': ft, 'elements': []}
    for item in ('fire_extinguisher', 'stacking_chair'):
        out[f'models/item/{item}.json'] = {'parent': 'minecraft:item/generated', 'textures': {'layer0': NS + 'item/' + item}}
    return out


LAYS = ['flat', 'sag', 'dimpled', 'rolled', 'lifted']
FACING_Y = {'north': 0, 'east': 90, 'south': 180, 'west': 270}


def rug_models():
    """One model a cell: a carpet's thickness, its own share of the one rug on top, the rug's edge on its sides."""
    out = {}; tex = {'rug': NS + 'block/delivery/rug', 'particle': NS + 'block/delivery/rug'}
    s = 16 / RUG_WIDE
    turn = {'west': {'rotation': 270}, 'east': {'rotation': 90}}  # 0.4.846: the rug's two side edges lie along the model's, a pixel to a pixel
    for c in range(RUG_WIDE * RUG_DEEP):
        e, n = c % RUG_WIDE, c // RUG_WIDE; u, v = e * s, n * s
        faces = {'up': [u, v, u + s, v + s], 'down': [u, v, u + s, v + s], 'north': [u, v, u + s, v + .25], 'south': [u, v + s - .25, u + s, v + s],
                 'west': [u, v, u + .25, v + s], 'east': [u + s - .25, v, u + s, v + s]}
        out[f'models/block/delivery/rug_{c}.json'] = {'textures': tex, 'elements': [
            {'from': [0, 0, 0], 'to': [16, 1, 16], 'faces': {f: {'texture': '#rug', 'uv': uv, **({'cullface': 'down'} if f == 'down' else {}), **turn.get(f, {})} for f, uv in faces.items()}}]}
    return out


def files():
    out = dict(models()); out.update(rug_models()); variants = {}
    for facing, y in FACING_Y.items():
        for half in ('lower', 'upper'):
            for p in PICTURES:
                v = {'model': NS + ('block/delivery/cage_lower' if half == 'lower' else f'block/delivery/cage_upper_{p}')}
                if y: v['y'] = y
                for rolling in ('false', 'true'): variants[f'facing={facing},half={half},picture={p},rolling={rolling}'] = v
    out['blockstates/delivery_cage.json'] = {'variants': variants}
    out['blockstates/delivery_rug.json'] = {'variants': {f'cell={c}': {'model': NS + f'block/delivery/rug_{c}'} for c in range(RUG_WIDE * RUG_DEEP)}}
    carpet_variants = {}
    roll_y = {'west': 0, 'north': 90, 'east': 180, 'south': 270}
    for facing in FACING_Y:
        for lay in LAYS:
            v = {'model': NS + 'block/soft_carpet/' + lay}
            if lay == 'rolled' and roll_y[facing]: v['y'] = roll_y[facing]
            # 0.4.840: the carpet that lies has three looks, one of them trodden and rare; a tile that gives underfoot keeps the look it had.
            if lay in ('flat', 'sag'): v = [{'model': v['model'] + n, 'weight': often} for n, often in (('', 14), ('_1', 14), ('_2', 1))]
            carpet_variants[f'facing={facing},lay={lay}'] = v
    out['blockstates/soft_carpet.json'] = {'variants': carpet_variants}
    out['blockstates/lath_ceiling.json'] = {'variants': {'cracked=false': {'model': NS + 'block/lath_ceiling/whole'},
                                                         'cracked=true': [{'model': NS + 'block/lath_ceiling/cracked' + n} for n in ('', '_2', '_3')]}}
    doors = {}
    for col in ('west', 'mid', 'east'):
        for half in ('lower', 'upper'):
            for opened in ('false', 'true'):
                for wedge in ('none', 'wedge', 'extinguisher', 'chair'):
                    if opened == 'false':
                        m = ('shut_middle' if half == 'lower' else 'shut_upper') if col == 'mid' else 'shut_lower' if half == 'lower' else 'shut_glass'
                    elif col == 'mid':
                        m = 'held_' + wedge if half == 'lower' and wedge != 'none' else 'open_mid'
                    else:
                        m = f'open_{col}_{half}'
                    key = f'column={col},half={half},open={opened},wedge={wedge}'
                    if opened == 'false' and col == 'mid':
                        if half == 'lower' and wedge == 'chair':
                            m = 'barred'
                        doors['ajar=true,' + key] = {'model': NS + 'block/fire_door/ajar_' + half}
                        key = 'ajar=false,' + key
                    doors[key] = {'model': NS + 'block/fire_door/' + m, **({'y': 180} if opened == 'false' and col == 'east' else {})}
    out['blockstates/fire_door.json'] = {'variants': doors}
    stores = {}
    for kind in ('box', 'extinguisher', 'chair'):
        for left in range(3):
            m = {'box': 'store_box' if left else 'store_box_empty', 'extinguisher': 'store_extinguisher' if left else 'store_bracket',
                 'chair': 'store_chair' if left else 'store_none'}[kind]
            # 0.4.840: the chair stands with its back to the bay's rear wall, which is to the west.
            stores[f'kind={kind},left={left}'] = {'model': NS + 'block/fire_door/' + m, **({'y': 90} if m == 'store_chair' else {})}
    out['blockstates/wedge_store.json'] = {'variants': stores}
    return out


NAMES = {'block.the_oldest_house.delivery_cage': 'Roll Cage', 'block.the_oldest_house.delivery_rug': 'Rug', 'block.the_oldest_house.soft_carpet': 'Fitted Carpet',
         'block.the_oldest_house.lath_ceiling': 'Lath and Plaster', 'block.the_oldest_house.fire_door': 'Fire Door',
         'block.the_oldest_house.wedge_store': 'Door Bay', 'item.the_oldest_house.fire_extinguisher': 'Fire Extinguisher',
         'item.the_oldest_house.stacking_chair': 'Stacking Chair'}


def main():
    check = argparse.ArgumentParser(description=__doc__); check.add_argument('--check', action='store_true'); check = check.parse_args().check
    images, data = textures(), files()
    for rel, im in images.items():
        path = A / 'textures' / rel
        if check:
            with Image.open(path) as actual: assert actual.convert('RGBA').tobytes() == im.tobytes(), rel
        else:
            path.parent.mkdir(parents=True, exist_ok=True); im.save(path, optimize=True)
    for rel, obj in data.items():
        path = A / rel
        if check: assert json.loads(path.read_text()) == flicker.settled(obj), rel
        else: path.parent.mkdir(parents=True, exist_ok=True); path.write_text(flicker.dumps(obj, indent=2) + '\n')
    lang_path = A / 'lang/en_us.json'; lang = json.loads(lang_path.read_text())
    if check:
        for key, name in NAMES.items(): assert lang.get(key) == name, key
    else:
        lang.update(NAMES); lang_path.write_text(flicker.dumps(lang, indent=2, ensure_ascii=False) + '\n')
    print(('Verified' if check else 'Drew') + f' the December halls: {len(images)} textures, {len(data)} models and states.')


if __name__ == '__main__':
    main()

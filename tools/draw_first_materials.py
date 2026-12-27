"""0.4.846: walls, floors and a few things of the oldest stories, sixteen pixels to a block like everything round them.

They were the last ones still drawn finer than the game: papers, carpets and floors at thirty-two or sixty-four pixels to a block, and whole pictures
pressed onto faces a quarter as large. The owner: "when you come across textures like this, where the quality is out of whack with the rest of the
mod/minecraft, please revise them." This draws them again, a pixel of the picture to a pixel of the model, the light from above and the left, in the
colors they had, for the rooms are lit for them:

- the seance: the drawing room's dark paper with its medallions, and the paneled wainscot under it;
- the yellow wallpaper: two vines that sway, eight frames as before, and the same paper with the woman behind it, torn from the plaster, and both.
  The pattern gives way a pixel around her, or she could not be told from it at all. The two strips that hang loose are thin boxes of the model, each
  over its own place in the picture;
- the hotel: the carpet's diamonds, the stenciled tulips, the wainscot and the pressed ceiling;
- the crimson hall's floor, red tiles with dark joints, with a few worn ones among them, and the siding of the house at Devil's Rock with its joints,
  a nail, a dent and some mildew;
- the square taped off on the fan room's carpet, and what the tape left when it was peeled;
- the tree in the rabbit's hollow: the two letters, and on the block under them the little rabbit, cut into the bark of the logs themselves;
- the crack in Usher's vault, now through the vault's own stone (tools/draw_usher_art.py), three looks that all come in and go out in the same place;
- the orange fence around the hole in the elk's hill, the compressor on the lake house's raft, the apple tub on Costume Night, and the household's
  notebook, each face its own part of the picture.

Blocks, models, states and pictures keep their names and their boxes. New are the further looks of the floor, the siding and the crack, the carved trunk's
rabbit, and the notebook's page. art/inventory/redrawn/first_materials.json records what each picture replaced. --check verifies
everything; --sheet PATH writes a contact sheet.
"""
import random
from redrawn import FACES, NS, Sheet, art, finish, flat, part, tone
from looks import looks
from tile_marks import drawn
from draw_cold_room_art import shade
from draw_usher_art import vault
from PIL import Image


# ------------------------------------------------------------------------------------------------ what the pictures have in common
def over(im, rows, ink, x=0, y=0):
    """Pixels written out, laid over a copy of a picture."""
    im = im.copy(); top = art(rows, ink); im.paste(top, (x, y), top)
    return im


def round_(im, rows, ink, x, y):
    """The same for a pattern that repeats: what runs out at one side of the tile comes in again at the other."""
    im = im.copy(); top = art(rows, ink)
    for j in range(top.height):
        for i in range(top.width):
            if top.getpixel((i, j))[3]:
                im.putpixel(((x + i) % 16, (y + j) % 16), top.getpixel((i, j)))
    return im


def rows_of(im, tones, y0=0):
    """Whole rows, each one color with a shade from pixel to pixel."""
    for j, (c, k) in enumerate(tones):
        for x in range(im.width):
            im.putpixel((x, y0 + j), shade(c, k))
    return im


def woven(color, seed, step=4, w=16, h=16, run=(2, 5)):
    """Cloth: short runs along the weave, one shade lighter or darker than their neighbors, going on across the tile's edge."""
    rnd = random.Random(seed); im = Image.new('RGBA', (w, h))
    for y in range(h):
        x = start = rnd.randrange(w); k = rnd.choice((-1, 0, 1))
        while x < start + w:
            for _ in range(rnd.randint(*run)):
                if x < start + w:
                    im.putpixel((x % w, y), shade(color, k * step)); x += 1
            k = rnd.choice([v for v in (-1, 0, 0, 1) if v != k])
    return im


def grained(w, h, color, seed, along='y', step=5):
    """Wood in three tones: streaks along the grain, none shorter than three pixels, and no two of one tone side by side at the same height."""
    rnd = random.Random(seed); im = Image.new('RGBA', (w, h)); n, m = (w, h) if along == 'y' else (h, w)
    for a in range(n):
        k = rnd.choice((-1, 0, 0, 1)); b = 0
        while b < m:
            run = rnd.randint(3, 7)
            for c in range(b, min(m, b + run)):
                im.putpixel((a, c) if along == 'y' else (c, a), shade(color, k * step))
            b += run; k = max(-1, min(1, k + rnd.choice((-1, 0, 1))))
    return im


def line(im, x0, y0, x1, y1, c, k=0):
    for y in range(min(y0, y1), max(y0, y1) + 1):
        for x in range(min(x0, x1), max(x0, x1) + 1):
            im.putpixel((x, y), shade(c, k))
    return im


def frame(im, x0, y0, x1, y1, above, below):
    """A field with an edge: its upper and left side one color, its lower and right side another."""
    line(im, x0, y1, x1, y1, below); line(im, x1, y0, x1, y1, below); line(im, x0, y0, x1, y0, above); line(im, x0, y0, x0, y1, above)
    return im


def every_side(name):
    return {'parent': 'minecraft:block/cube_all', 'textures': {'all': NS + name}}


pictures, data = {}, {}


def whole(block, picture, im, plain=1, marked=()):
    """A block that shows one picture on all its sides, and, where there are any, its further looks."""
    pictures[picture] = im
    data[f'models/block/{block}.json'] = every_side(picture)
    data[f'blockstates/{block}.json'] = {'variants': {'': {'model': NS + 'block/' + block}}}
    if marked:
        looks(pictures, data, block, picture, plain, marked, key='{}'.format)


# ------------------------------------------------------------------------------------------------ the seance's drawing room
def seance_paper():
    im = flat(16, 16, '#5d4a3f', 84611, 2)
    for x, y in ((0, 0), (8, 8)):
        im = round_(im, """
            ..rrr..
            .r.d.r.
            r.....r
            rd.h.dr
            r.....r
            .r.d.r.
            ..rrr..""", {'r': '#7a6147', 'd': '#6b5442', 'h': '#9a7b57'}, x, y)
        im = round_(im, """
            .r.
            r.r
            .r.""", {'r': '#735b45'}, x + 10, y + 2)
    return im


def seance_wainscot():
    im = grained(16, 16, '#3f2a22', 84612, step=4)
    rows_of(im, [('#6b4a30', 0), ('#54392a', 0), ('#241815', 0)])
    frame(im, 2, 4, 13, 13, '#231714', '#6b4a30')
    rows_of(im, [('#4a3226', 0)], 15)
    return im


whole('seance_wallpaper', 'block/seance_wallpaper', seance_paper())
whole('seance_wainscot', 'block/seance_wainscot', seance_wainscot())


# ------------------------------------------------------------------------------------------------ the yellow wallpaper
# Eight frames, as before. The two vines sway a pixel to the side and back; at the tile's upper and lower edge they stay where they are.
SWAY = (-1, -1, 0, 0, 1, 1, -1, -1)
STEM = {-1: (0, 1, 1, 2, 2, 2, 1, 1, 0, -1, -1, -2, -2, -2, -1, 0),
        0: (0, 1, 1, 2, 2, 2, 1, 1, 0, -1, -2, -3, -3, -3, -2, -1),
        1: (0, 1, 2, 3, 3, 3, 2, 1, 0, -1, -2, -3, -3, -3, -2, -1)}
VINE = '#6b642e'
BLOOM = {'l': '#7f7634', 'r': '#8a7531', 'd': '#c0a24a'}
# Her outline, both hands against the paper. She leans first and then follows.
WOMAN = """
    .......oo.......
    ......oooo......
    .o....oooo....o.
    .oo...oooo...oo.
    ..o....oo....o..
    ..oo...oo...oo..
    ...oooooooooo...
    ....oooooooo....
    .....oooooo.....
    ......oooo......
    ......oooo......
    .....oooooo.....
    .....oooooo.....
    ....oooooooo....
    ....oooooooo....
    ................"""
# Where the paper has come off: # is plaster, s plaster in the shadow of the paper, k a crack in it, e the paper's torn edge, c the two strips that
# still hang there, loose before the wall (the model has a thin box for each).
TORN = """
    ....ssss..ss....
    ..ss##k#ss##s...
    .s####k####cs#..
    .s#####k###cs#e.
    ..s####k###cs##e
    ..s####k###Cs#e.
    ..s#####k##cs#e.
    ..cs#######cs##e
    ..cs#######cs##e
    ..Cs#######Cs#e.
    ..cs#######cs#e.
    ..cs#######Cs##e
    ..Cs#######s###e
    ..cs##########e.
    ..c#####ee###e..
    ..ceeeee..eee..."""


def rows(text):
    return [r.strip() for r in text.strip('\n').split('\n')]


def yellow_paper(sway, woman, peeled):
    ground = flat(16, 16, '#ae9243', 84614, 2); im = ground.copy(); stems = set()
    for cx, down in ((4, 0), (12, 5)):
        im = round_(im, """
            ..r.
            .rdr
            rddr
            .rr.""", BLOOM, cx - 2, down + 3)
        im = round_(im, """
            .ll
            ll.""", BLOOM, cx + STEM[sway][12] + 1, down + 11)
        im = round_(im, """
            ll.
            .ll""", BLOOM, cx + STEM[sway][4] + 1, down + 2)
        stems |= {((cx + STEM[sway][y]) % 16, (y + down) % 16) for y in range(16)}
    for spot in stems:
        im.putpixel(spot, shade(VINE, 0))
    torn = {(x, y): c for y, r in enumerate(rows(TORN)) for x, c in enumerate(r) if c != '.'} if peeled else {}
    wall = flat(16, 16, '#b7ad97', 84615, 3)
    for spot, c in torn.items():
        im.putpixel(spot, wall.getpixel(spot) if c == '#' else shade({'s': '#8f856d', 'k': '#978d77', 'e': '#d2bd78', 'c': '#b99d4e', 'C': '#c9ae60'}[c], 0))
    if woman:
        her = {(x + (sway == 1 or sway == 0 and y < 8), y) for y, r in enumerate(rows(WOMAN)) for x, c in enumerate(r) if c == 'o'}
        for x, y in her:                        # the pattern gives way round her, or she could not be told from it
            for spot in ((x + i, y + j) for i in (-1, 0, 1) for j in (-1, 0, 1)):
                if spot not in her and spot not in torn and 0 < spot[0] < 15 and 0 < spot[1] < 15:
                    im.putpixel(spot, ground.getpixel(spot))
        for spot in her:
            im.putpixel(spot, shade('#5d5434' if spot in torn else '#8a7c3a' if spot in stems and spot[1] > 6 else '#6b602d', 0))
    return im


SHOWN = {}
for woman in (False, True):
    for peeled in (False, True):
        name = 'nursery_wallpaper' + ('_figure' if woman else '') + ('_peeled' if peeled else '')
        strip = Image.new('RGBA', (16, 128))
        for n, sway in enumerate(SWAY):
            strip.paste(yellow_paper(sway, woman, peeled), (0, 16 * n))
        pictures['block/' + name] = strip
        paper_on = {'surface': NS + 'block/' + name, 'particle': NS + 'block/' + name}
        boxes = [{'from': [0, 0, 0], 'to': [16, 16, 16], 'faces': {f: {'texture': '#surface', 'uv': [0, 0, 16, 16]} for f in FACES}}]
        if peeled:                              # the two strips hang loose before the wall, each over its own place in the picture
            for lo, hi in (((2, 0, 16), (3, 9, 16.25)), ((11, 4, 16), (12, 14, 16.25))):
                boxes.append(part(None, lo, hi, '#surface', only=('south', 'east', 'west', 'up', 'down')))
        data[f'models/block/{name}.json'] = {'textures': paper_on, 'elements': boxes, 'ambientocclusion': True}
        data[f'textures/block/{name}.png.mcmeta'] = {'animation': {'frametime': 6, 'interpolate': False}}
        SHOWN[f'figure={woman},peeled={peeled}'.lower()] = {'model': NS + 'block/' + name}
data['blockstates/nursery_wallpaper.json'] = {'variants': SHOWN}


# ------------------------------------------------------------------------------------------------ the hotel
def hotel_carpet():
    im = woven('#461c26', 84621)
    for x, y in ((0, 0), (8, 8)):
        im = round_(im, """
            .....o.....
            ....o.o....
            ...o...o...
            ..o..i..o..
            .o..iii..o.
            o..iicii..o
            .o..iii..o.
            ..o..i..o..
            ...o...o...
            ....o.o....
            .....o.....""", {'o': '#97793f', 'i': '#5f5334', 'c': '#c6aa6f'}, x, y)
    return im


def hotel_paper():
    im = flat(16, 16, '#ab9a76', 84622, 2)
    for x, y in ((1, 0), (9, 8)):
        im = round_(im, """
            .h.h.
            .hhh.
            .hhk.
            ..s..
            l.s.l
            ll.ll
            .lsl.
            ..s..""", {'h': '#975d43', 'k': '#7f4c37', 's': '#726e48', 'l': '#807a53'}, x, y)
        im = round_(im, 'd', {'d': '#8f805c'}, x + 10, y + 3)
    return im


def hotel_wainscot():
    im = grained(16, 16, '#3d281f', 84623, step=4)
    rows_of(im, [('#8f6b3a', 0), ('#5f4128', 0), ('#1e1716', 0)])
    frame(im, 2, 4, 13, 14, '#241817', '#6f4d30'); line(im, 4, 6, 11, 12, '#483024'); line(im, 4, 6, 11, 6, '#5d4230')
    return im


def hotel_ceiling():
    im = flat(16, 16, '#d9ceb1', 84624, 2); lit, low, deep = '#ebe0c4', '#c4b793', '#b0a27c'
    frame(im, 0, 0, 15, 15, lit, low)
    return over(im, """
        ...dddd....
        ..d.....l..
        .d.......l.
        d...ddd...l
        d..dll.k..l
        d..dl..k..l
        d..d..kk..l
        d...kkk...l
        .l.......l.
        ..l.....l..
        ...lllll...""", {'l': lit, 'd': low, 'k': deep}, 2, 2)


pictures['block/stanley/carpet'] = hotel_carpet()
data['models/block/hotel_carpet.json'] = {'parent': 'minecraft:block/carpet', 'textures': {'wool': NS + 'block/stanley/carpet'}}
whole('hotel_wallpaper', 'block/stanley/wallpaper', hotel_paper())
whole('hotel_wainscot', 'block/stanley/wainscot', hotel_wainscot())
whole('hotel_ceiling', 'block/stanley/ceiling', hotel_ceiling())


# ------------------------------------------------------------------------------------------------ the crimson hall's floor
def crimson_floor():
    im = Image.new('RGBA', (16, 16)); joint = '#461f1a'
    for n, (x, y, base) in enumerate(((0, 0, '#76312a'), (8, 0, '#73302a'), (0, 8, '#742f27'), (8, 8, '#783328'))):
        im.paste(flat(7, 7, base, 84631 + n, 2), (x, y)); line(im, x, y, x + 6, y, tone(base, 9)); line(im, x, y + 6, x + 6, y + 6, tone(base, -8))
        line(im, x + 7, y, x + 7, y + 7, joint); line(im, x, y + 7, x + 7, y + 7, joint)
    return im


def worn_tiles(im):
    """What a hundred years of dancing do to a tile floor: a tile that has lost its corner, a crack through another, a dull path, a tile put in later."""
    chip = drawn(im, (8, 8), ['cco', 'co', 'o'], {'c': (70, 31, 26), 'o': -7})
    crack = drawn(im, (1, 1), ['....o', '...o', '..oo', '..o', '.o'], {'o': -17})
    dull = drawn(im, (9, 2), ['.aa.', 'aaaa', '.aaa'], {'a': 5})
    later = im.copy()
    for y in range(8, 15):
        for x in range(7):
            later.putpixel((x, y), shade(later.getpixel((x, y)), 10 if y > 8 else 6))
    return [(chip, 1), (crack, 1), (dull, 1), (later, 1)]


tiles = crimson_floor()
whole('crimson_floor', 'block/crimson_floor', tiles, 18, worn_tiles(tiles))


# ------------------------------------------------------------------------------------------------ the siding of the house at Devil's Rock
def siding():
    """Four boards to a block, each with its lit upper edge and, under it, the shadow of the one above."""
    im = Image.new('RGBA', (16, 16)); rnd = random.Random(84641)
    for y in range(0, 16, 4):
        rows_of(im, [('#96917a', 0), ('#807d69', 0), ('#7c7966', 0), ('#4d4b3e', 0)], y)
        for _ in range(3):
            x, j = rnd.randrange(16), y + rnd.choice((1, 2))
            for i in range(rnd.randint(3, 5)):
                im.putpixel(((x + i) % 16, j), shade('#78755f', 0))
    return im


def worn_boards(im):
    """Where two boards meet, a nail that has rusted, a dent, and mildew in the shadow of a board."""
    seam = drawn(im, (5, 4), ['s', 's', 's'], {'s': (74, 72, 60)})
    other = drawn(im, (11, 12), ['s', 's', 's'], {'s': (74, 72, 60)})
    nail = drawn(im, (9, 8), ['n', 'r', 'r'], {'n': (86, 80, 66), 'r': (118, 98, 72)})
    dent = drawn(im, (4, 13), ['aaa', '.bb'], {'a': -9, 'b': 9})
    mildew = drawn(im, (8, 5), ['..mm', 'mmmmm'], {'m': (103, 107, 82)})
    return [(seam, 1), (other, 1), (nail, 1), (dent, 1), (mildew, 1)]


boards = siding()
whole('manufactured_siding', 'block/manufactured_siding', boards, 18, worn_boards(boards))


# ------------------------------------------------------------------------------------------------ the tape on the fan room's carpet
def tape(peeled):
    """Where the fan hangs, a square had been taped off on the carpet. Peeled, it leaves its glue, dark with dirt, and one end that held on."""
    im = woven('#5d554a', 84651)
    if peeled:
        im = over(im, """
            gggggggg.ggggg
            g............g
            g............g
            .............g
            g............g
            g............g
            g............g
            g.............
            g............g
            g............g
            g............g
            g............g
            g............g
            ggggg.gggggggg""", {'g': '#403e36'}, 1, 1)
        return over(im, 'uttttu', {'t': '#a39b7c', 'u': '#7f785f'}, 4, 1)
    return over(im, """
        utttttttttttTT
        t............t
        t............t
        t............t
        t............t
        T............t
        T............t
        t............t
        t............t
        t............t
        t............t
        t............t
        t............u
        tttttTTttttttt""", {'t': '#cec7a3', 'T': '#d9d3b3', 'u': '#b3ab87'}, 1, 1)


whole('elk_tape', 'block/elk_tape', tape(False))
whole('elk_tape_peeled', 'block/elk_tape_peeled', tape(True))


# ------------------------------------------------------------------------------------------------ the tree in the rabbit's hollow
def cut(rows, x, y, wood):
    """Cut through the bark into the pale wood: the upper and left edge of each stroke lies in the bark's shadow. The bark itself is the log's."""
    rows = [r.strip() for r in rows.strip().split('\n')]; im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    open_ = {(x + i, y + j) for j, r in enumerate(rows) for i, c in enumerate(r) if c == '#'}
    for a, b in open_:
        for spot in ((a - 1, b), (a, b - 1)):
            if spot not in open_:
                im.putpixel(spot, shade('#2c2114', 0))
    for spot in open_:
        im.putpixel(spot, shade(wood, 0))
    return im


CUT = '#c3a573'


def letters():
    """The two letters he cut."""
    return cut("""
        #.....#####
        #.......#..
        #.......#..
        #.......#..
        #.......#..
        #.......#..
        ####....#..""", 2, 7, CUT)


def rabbit():
    """The little rabbit he cut under them, sitting up: long ears, an eye, and a back that runs down to the tuft of the tail."""
    return cut("""
        ..#.#.....
        ..#.#.....
        ..#.#.....
        ..#.#.....
        .####.....
        ##.##.....
        ######....
        .######...
        .#######..
        .########.
        .#########
        .##.#####.""", 3, 2, CUT)


def trunk(cuts=None):
    """A block of the tree: an oak log like those above and under it. What is cut into it lies over the two sides that look away from each other, as the grass
    lies over the sides of its block."""
    log = {'end': 'minecraft:block/oak_log_top', 'side': 'minecraft:block/oak_log'}
    if not cuts:
        return {'parent': 'minecraft:block/cube_column', 'textures': log}
    def cube(faces):
        return {'from': [0, 0, 0], 'to': [16, 16, 16], 'faces': {f: {'texture': '#' + t, 'uv': [0, 0, 16, 16], 'cullface': f} for f, t in faces.items()}}
    return {'parent': 'minecraft:block/block', 'render_type': 'minecraft:cutout_mipped', 'textures': {'particle': log['side'], **log, 'cut': NS + cuts}, 'elements': [
        cube({f: 'end' if f in ('up', 'down') else 'side' for f in FACES}), cube({f: 'cut' for f in ('north', 'south')})]}


# 0.4.846: two such blocks stand one above the other in the tree, and both showed the whole carving. Now the upper one (the trunk mark) has the letters
# and the lower one the rabbit "under them", as the story tells it. The lower one is also the piece a reader takes home.
pictures['block/rabbit_carved_trunk'] = letters(); pictures['block/rabbit_carved_trunk_rabbit'] = rabbit()
# Until Father has cut it, on the last morning, both blocks are the logs they are.
data['blockstates/rabbit_carved_trunk.json'] = {'variants': {'cut=true': {'model': NS + 'block/rabbit_carved_trunk'}, 'cut=false': {'model': NS + 'block/rabbit_carved_trunk_bare'}}}
data['models/block/rabbit_carved_trunk_bare.json'] = trunk()
data['models/block/rabbit_carved_trunk.json'] = trunk('block/rabbit_carved_trunk_rabbit')
for n in range(4):
    data[f'models/block/literary_trunk_mark_{n}.json'] = trunk(None if n == 1 else 'block/rabbit_carved_trunk')


# ------------------------------------------------------------------------------------------------ the crack in Usher's vault
def crack(run, side):
    """The vault's own stone (tools/draw_usher_art.py) with the crack through it. Every look has it come in at the top and go out at the bottom in the
    same two columns, so it runs on from block to block. Its right lip catches the light."""
    im = vault()
    for y, xs in enumerate(run):
        lip = (max(xs) + 1, y); im.putpixel(lip, shade(im.getpixel(lip), 14))
        for x in xs:
            im.putpixel((x, y), (13, 14, 14, 255))
    for spot in side:
        im.putpixel(spot, (30, 31, 29, 255))
    return im


CRACKS = [crack(((7, 8), (8,), (8, 9), (9,), (8, 9), (7, 8), (6, 7), (6,), (6, 7), (7, 8), (8,), (8, 9), (8,), (7, 8), (7,), (7, 8)),
                ((10, 3), (11, 4), (12, 4), (5, 7), (4, 8), (3, 8))),
          crack(((7, 8), (7,), (6, 7), (6,), (5, 6), (6,), (6, 7), (7, 8), (8,), (8, 9), (9,), (9,), (8, 9), (8,), (8,), (7, 8)),
                ((4, 4), (3, 5), (2, 5), (10, 10), (11, 11), (12, 11))),
          crack(((7, 8), (8,), (8,), (7, 8), (7,), (7, 8), (8, 9), (9, 10), (9,), (8, 9), (8,), (7, 8), (6, 7), (7,), (7, 8), (7, 8)),
                ((10, 6), (11, 5), (12, 5), (6, 11), (5, 12), (4, 12)))]
whole('usher_crack', 'block/usher_crack', CRACKS[0], 1, [(im, 1) for im in CRACKS[1:]])


# ------------------------------------------------------------------------------------------------ the fence around the hole in the elk's hill
def mesh():
    """Orange plastic netting, a hand's breadth to a mesh: lit along the upper side of each cross strand, darker below."""
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            across = y % 4 in (0, 3) or y in (0, 15)
            if across or x % 4 in (0, 3):
                im.putpixel((x, y), shade('#f4842f' if y % 4 == 3 or y == 0 else '#d6610f' if across else '#ec701a', 0))
    return im


pictures['block/safety_fence'] = mesh()
NET = {'mesh': NS + 'block/safety_fence', 'particle': NS + 'block/safety_fence', 'post': 'minecraft:block/green_terracotta'}
for name, box in (('post', part(None, (7.25, 0, 7.25), (8.75, 16, 8.75), '#post')), ('side', part(None, (8, 0, 0), (8, 16, 8), '#mesh', only=('east', 'west')))):
    data[f'models/block/safety_fence_{name}.json'] = {'ambientocclusion': False, 'textures': NET, 'elements': [box], 'render_type': 'minecraft:cutout'}
SIDES = (('north', 0), ('east', 90), ('south', 180), ('west', 270))
data['blockstates/safety_fence.json'] = {'multipart': [{'apply': {'model': NS + 'block/safety_fence_post'}}] + [
    {'when': {way: 'true'}, 'apply': {'model': NS + 'block/safety_fence_side', **({'y': y} if y else {})}} for way, y in SIDES]}


# ------------------------------------------------------------------------------------------------ several pictures on one model
def worn_by(key, box):
    """part() calls a sheet's picture #s. Where a model wears several sheets, each box says which one it means."""
    for f in box['faces'].values():
        f['texture'] = '#' + key if f['texture'] == '#s' else f['texture']
    return box


# ------------------------------------------------------------------------------------------------ the compressor on the lake house's raft
TANK, ENGINE, IRON = '#a32f25', '#787c78', '#3f3d3a'


def compressor():
    tank, engine, base, dial = (Sheet('block/lake_house_compressor_' + n) for n in ('tank', 'engine', 'base', 'gauge'))
    # The tank lies on its side, so the light runs along its shoulder; a band around it, and rust where water stands.
    side = art("""
        hhhqhhhhhh
        lllDllllll
        rrrDrrrrrr
        rrrDrrrrro
        dodDddoodd""", {'h': '#c8473a', 'q': '#94362b', 'l': '#b0342a', 'r': TANK, 'D': '#7d251d', 'd': '#87251c', 'o': '#76402a'})
    tank.put('side', side)
    tank.put('top', flat(10, 8, tone(TANK, 14), 84661, 3))
    engine.put('fins', art("""
        hhhhhhh
        dddddds
        lllllls
        dddddds""", {'h': tone(ENGINE, 26), 'l': tone(ENGINE, 12), 's': ENGINE, 'd': tone(ENGINE, -30)}))
    engine.put('top', art("""
        hhhhhhh
        hlllllL
        hldldlL
        hldldlL
        hlllllL
        LLLLLLL""", {'h': tone(ENGINE, 26), 'l': tone(ENGINE, 8), 'L': tone(ENGINE, -8), 'd': tone(ENGINE, -34)}))
    dial.put('dial', art("""
        hkccrkh
        lccncrl
        lcncccl
        dkcwwkd""", {'h': tone(ENGINE, 26), 'l': tone(ENGINE, 8), 'd': tone(ENGINE, -30), 'k': '#5b5f5d', 'c': '#e8e2ce', 'w': '#d2cbb4', 'n': '#24211f',
                       'r': '#be281e'}))
    # The skid, and on it the flywheel in its guard.
    base.put('skid', grained(12, 10, IRON, 84662, along='x', step=4))
    base.put('edge', art('qqqqqqqqqqqq', {'q': tone(IRON, 14)}))
    base.put('wheel', art("""
        khhk
        hddl
        hqql
        hqql
        hddl
        kllk""", {'k': '#33312f', 'd': '#262523', 'h': '#6d6a65', 'q': '#8d8a83', 'l': '#55524e'}))
    base.put('guard', art("""
        hh
        ql
        ql
        ql
        ql
        ll""", {'h': '#6d6a65', 'q': '#55524e', 'l': '#454340'}))
    boxes = [worn_by('base', part(base, (2, 0, 3), (14, 1, 13), 'edge', up='skid', down='skid')),
             worn_by('tank', part(tank, (3, 1, 4), (13, 6, 12), 'side', up='top', down='top')),
             worn_by('engine', part(engine, (4, 6, 5), (11, 10, 11), 'fins', only=('south', 'east', 'west', 'up', 'down'), up='top', down='top')),
             worn_by('base', part(base, (11, 4, 6), (13, 10, 10), 'guard', east='wheel', west='wheel')),
             worn_by('base', part(base, (9, 10, 8), (10, 11.5, 9), 'guard'))]
    boxes[2]['faces']['north'] = {'uv': dial.uv('dial', 7, 4, False), 'texture': '#gauge'}
    for sheet in (tank, engine, base, dial):
        pictures[sheet.name] = sheet.image()
    wears = {k: NS + 'block/lake_house_compressor_' + k for k in ('tank', 'engine', 'base', 'gauge')}
    data['models/block/lake_house_compressor.json'] = {'textures': {**wears, 'particle': wears['tank']}, 'elements': boxes}
    data['blockstates/lake_house_compressor.json'] = {'variants': {f'facing={way},running={on}': {'model': NS + 'block/lake_house_compressor', **({'y': y} if y else {})}
                                                                  for way, y in SIDES for on in ('false', 'true')}}


compressor()


# ------------------------------------------------------------------------------------------------ the apple tub on Costume Night
def tub_side():
    """Staves two pixels wide with a joint between, the rim's end grain above, and two iron hoops."""
    im = Image.new('RGBA', (16, 16)); stave, joint, hoop = '#7e5834', '#67462a', '#46464a'
    for x in range(16):
        for y in range(16):
            k = 3 if x % 3 == 1 else -3
            im.putpixel((x, y), shade(joint if x % 3 == 0 else stave, 0 if x % 3 == 0 else k))
    rnd = random.Random(84671)
    for _ in range(9):
        x, y = rnd.choice([x for x in range(16) if x % 3]), rnd.randrange(8, 14)
        for j in range(3):
            im.putpixel((x, min(15, y + j)), shade(im.getpixel((x, min(15, y + j))), -9))
    for x in range(16):
        im.putpixel((x, 7), shade('#8d6639', 0 if x % 3 else -18))
    for y in (9, 13):
        for x in range(16):
            im.putpixel((x, y), shade(hoop, 22 if x % 8 == 3 else 10 if x % 8 in (2, 4) else 0))
    return im


def tub_top():
    im = Image.new('RGBA', (16, 16)); water = '#284660'
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), shade('#8d6639' if x in (0, 1, 14, 15) or y in (0, 1, 14, 15) else water, 0))
    line(im, 2, 2, 13, 2, tone(water, -14)); line(im, 2, 2, 2, 13, tone(water, -14))
    ink = {'h': '#e2574d', 'r': '#ba1e22', 'd': '#8f181c', 'g': '#5c8433', 'w': '#5f86a6', 'v': '#35597a'}
    apple = """
        .rg.
        hrrr
        rrrd
        .dd."""
    for x, y in ((3, 2), (9, 3), (6, 6), (3, 10), (10, 9)):
        im = over(im, apple, ink, x, y)
    for x, y, run in ((6, 5, 'v'), (11, 7, 'vw'), (3, 7, 'vv'), (7, 12, 'wv')):
        im = over(im, run, ink, x, y)
    return im


pictures['block/costume_tub_side'] = tub_side(); pictures['block/costume_tub_top'] = tub_top()
data['models/block/costume_apple_tub.json'] = {
    'textures': {'side': NS + 'block/costume_tub_side', 'top': NS + 'block/costume_tub_top', 'particle': NS + 'block/costume_tub_side'},
    'elements': [part(None, (1, 0, 1), (15, 9, 15), '#side', up='#top')]}


# ------------------------------------------------------------------------------------------------ the household's notebook
def notebook():
    cover, page = Sheet('block/notebook_cover'), Sheet('block/notebook_page')
    cloth = '#582d2b'
    lid = woven(cloth, 84681, 5, 12, 10); frame(lid, 0, 0, 11, 9, tone(cloth, 12), tone(cloth, -14))
    cover.put('lid', lid); cover.put('edge', woven(tone(cloth, -8), 84682, 4, 12, 1)); cover.put('spine', woven(tone(cloth, 5), 84683, 5, 1, 9))
    page.put('page', art("""
        ccccccccccc
        cwwcwccwwwc
        ccccccccccc
        cwcwwccwcwc
        ccccccccccc
        cwwwcccwwcc
        ccccccccccc
        cwwcccccccc
        ddddddddddd""", {'c': '#e6dcba', 'w': '#6f675c', 'd': '#d3c69f'}))
    page.put('leaves', art('cdccdcdccdc', {'c': '#d8cca6', 'd': '#bfb28b'}))
    boxes = [worn_by('notebook_cover', part(cover, (2, 0, 3), (14, .5, 13), 'edge', up='lid', down='lid')),
             worn_by('paper', part(page, (2.5, .5, 3.5), (13.5, 1.5, 12.5), 'leaves', up='page', down=None)),
             worn_by('notebook_cover', part(cover, (7.5, 1.5, 3.5), (8.5, 1.7, 12.5), 'edge', up='spine', down=None))]
    for sheet in (cover, page):
        pictures[sheet.name] = sheet.image()
    data['models/block/note_housekeeping.json'] = {
        'parent': 'minecraft:block/block', 'textures': {'notebook_cover': NS + cover.name, 'paper': NS + page.name, 'particle': NS + page.name}, 'elements': boxes}


notebook()


if __name__ == '__main__':
    finish(__doc__, 'first_materials', pictures, data, 'the walls, floors and fittings of the oldest stories')

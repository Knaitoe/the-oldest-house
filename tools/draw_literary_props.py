"""0.4.843: the props of the oldest stories, each with a shape and faces of its own (block literary_prop).

They were among the first things made for the House: every box one plain color with a fine noise over it, or a whole painted square of 64
pixels squeezed onto each small face, so that a door panel turned up on a table leg and a clock's dial was four times finer than the wall
behind it. The owner: "when you come across textures like this, where the quality is out of whack with the rest of the mod/minecraft,
please revise them." This draws them again, a pixel of the picture to a pixel of the model, the light from above and the left:

- clock: a tall case clock, two blocks high. Dial with hands, a glass door, its pendulum and two weights behind it; plain boards at the back;
- coffin: shoulders and a tapering foot. Stage 0 is open at the head, its lining and pillow to be seen and nobody in it, the lower leaf of
  the lid still on; 1 to 3 are shut;
- fan: what does not turn of a ceiling fan (client/LiteraryRenderers draws rod, hub and blades): the cup under the rod, and the lamp under
  the hub, dark at stage 1;
- miniature: the stand a small room is shown on (the room itself is drawn over it), its ground plan in low card walls, another at each stage;
- tripod, light_stand: a film crew's; tape_x: two strips of cloth tape on the floor; receiver: a desk radio with a handset;
- belongings: a suitcase, clothes and a book tied up with string, each stage another person's;
- cylinder: a wax phonograph cylinder standing in its round box; ledger 0 to 2: account books; page: a loose sheet, one corner lifting;
- photo 0 and 3: a family of four, and two children grown up; television: a wooden table set (the renderer lays its picture on the glass);
- jar: a preserving jar with grass and two grasshoppers (the fireflies in it are drawn by client/FireflyJar);
- hard_hat: a yellow helmet, upright at 0 and 3 and turned over on its crown at 1 and 2;
- camera 0: the scene camera of older worlds.

And the dark paneling of the older rooms' walls (block literary_dark_panel): one framed field to a block.

tools/draw_family_photographs.py keeps photo 1 and 2, tools/draw_rock_cameras.py camera 1 to 3, tools/draw_cabin_objects.py ledger 3. The
models keep their names, so a House that stands already shows the new ones. --check verifies everything; --sheet PATH writes a contact sheet.
"""
import random
from redrawn import Sheet, art, finish, flat, model, part, speck, tone
from fittings import put
from draw_cold_room_art import shade
from PIL import Image

OAK, OAK_L, OAK_D, SEAM = '#5b3824', '#7c5135', '#422819', '#2b1910'
BRASS, BRASS_L, BRASS_D = '#a98646', '#d2b36b', '#765a2c'
LINEN, LINEN_L, LINEN_D = '#d8cdb3', '#e8dfc9', '#b8ab8d'
POLISHED = '#ecd595'
PIECES = {}


# ------------------------------------------------------------------------------------------------ what the pictures have in common
def grained(w, h, color, seed, along='y', step=6):
    """Wood in three tones: streaks along the grain, none shorter than three pixels."""
    rnd = random.Random(seed); im = Image.new('RGBA', (w, h)); n, m = (w, h) if along == 'y' else (h, w)
    for a in range(n):
        k = rnd.choice((-1, 0, 0, 1)); b = 0
        while b < m:
            run = rnd.randint(3, 7)
            for c in range(b, min(m, b + run)):
                im.putpixel((a, c) if along == 'y' else (c, a), shade(color, k * step))
            b += run; k = max(-1, min(1, k + rnd.choice((-1, 0, 1))))
    return im


def lit(im, top=16, left=8, right=-10, bottom=-18):
    """An edge all round: lighter above and at the left, darker opposite. 0 leaves a side as it is."""
    w, h = im.size
    for y in range(h):
        for x in range(w):
            k = top if y == 0 and top else bottom if y == h - 1 and bottom else left if x == 0 and left else right if x == w - 1 and right else 0
            if k:
                im.putpixel((x, y), shade(im.getpixel((x, y)), k))
    return im


def line(im, x0, y0, x1, y1, c):
    """A straight run of pixels, both ends in it."""
    for y in range(min(y0, y1), max(y0, y1) + 1):
        for x in range(min(x0, x1), max(x0, x1) + 1):
            put(im, x, y, c)
    return im


def put_all(im, c, *spots):
    for x, y in spots:
        put(im, x, y, c)
    return im


def panel(im, x0, y0, x1, y1, light, dark):
    """A raised field: its upper and left edges catch the light."""
    line(im, x0, y1, x1, y1, dark); line(im, x1, y0, x1, y1, dark); line(im, x0, y0, x1, y0, light); line(im, x0, y0, x0, y1, light)
    return im


def over(im, rows, ink, x=0, y=0):
    """Pixels written out, laid over a picture."""
    top = art(rows, ink); im.paste(top, (x, y), top)
    return im


def glowing(*boxes):
    """A lit glass is as bright in a dark room as in a bright one, and the same from every side."""
    for e in boxes:
        e['shade'] = False; e['neoforge_data'] = {'block_light': 15, 'sky_light': 15}
    return list(boxes)


def turned(axis, angle, *origin):
    return {'origin': list(origin), 'axis': axis, 'angle': angle}


def piece(kind, *stages):
    def keep(draw):
        PIECES[kind] = (stages, draw)
        return draw
    return keep


# ------------------------------------------------------------------------------------------------ the tall case clock
@piece('clock', 0, 1, 2, 3)
def clock():
    s = Sheet('block/literary_props/clock', 64); n = 84210
    s.put('foot', lit(grained(12, 2, OAK, n, 'x'))); s.put('ledge', lit(grained(12, 12, OAK_L, n + 1, 'x'), 8, 8, -8, -8))
    s.put('plinth', panel(lit(grained(10, 5, OAK, n + 2)), 2, 1, 7, 3, SEAM, OAK_L)); s.put('plinth_side', lit(grained(10, 5, OAK, n + 3)))
    door = put_all(lit(grained(8, 12, OAK_L, n + 4), 0, 10, -10, 8), BRASS_L, (7, 5)); door.paste((0, 0, 0, 0), (1, 1, 7, 11))
    s.put('door', over(door, """
        ..g...
        .g....
        g.....
        ......
        ......
        ......
        ......
        ......
        .....g
        ....g.""", {'g': '#93a49c'}, 1, 1))
    s.put('side', lit(grained(8, 12, OAK, n + 5), 0, 14, -12, 0)); s.put('inside', flat(8, 12, '#2c1a11', n + 6, 2))
    s.put('back', lit(line(grained(8, 12, OAK_D, n + 7), 3, 0, 3, 11, SEAM), 0, 8, -8, 0))
    s.put('works', art("""
        c.r.c
        l.r.c
        b.r.c
        b.r.l
        d.r.b
        ..r.b
        ..r.d""", {'r': BRASS_D, 'c': '#5f4a2b', 'l': BRASS_L, 'b': BRASS, 'd': BRASS_D}))
    s.put('bob', art('.Ll.\nLllb\nllbb\n.bb.', {'L': POLISHED, 'l': BRASS_L, 'b': BRASS}))
    s.put('bob_side', art('.\nl\nb\n.', {'l': BRASS, 'b': BRASS_D})); s.put('bob_top', art('.LL.', {'L': POLISHED}))
    s.put('molding', lit(grained(12, 1, OAK_L, n + 8, 'x'), 6, 0, 0, 0)); s.put('step', flat(8, 1, tone(OAK_L, -8), n + 9, 3)); s.put('under', flat(12, 12, OAK_D, n + 10, 2))
    s.put('dial', over(grained(10, 8, OAK_D, n + 11), '''
        ...cmmc...
        ..ccchcc..
        .cccchccc.
        .mccchccm.
        .mccchccm.
        .ccccchcc.
        ..ccccch..
        ...cmmc...''', {'c': '#dccfab', 'm': '#77603f', 'h': '#241d17'}))
    s.put('light', over(lit(grained(9, 8, OAK, n + 12), 0, 14, -12, 0), '''
        .........
        .........
        ..DDDDD..
        ..DkkkD..
        ..Dkkkl..
        ..Dkkkl..
        ..lllll..
        .........''', {'D': SEAM, 'l': OAK_L, 'k': '#1c1512'}))
    back = lit(grained(10, 8, OAK_D, n + 13), 0, 8, -8, 0); panel(back, 2, 1, 7, 6, SEAM, OAK); put(back, 6, 4, BRASS); s.put('hatch', back)
    # A pillar goes up through the cornice and ends as a brass ball over it.
    s.put('column', art('L\nb\nb\nb\nl\nl\nl\nl\nl\nl\nb', {'L': BRASS_L, 'b': BRASS, 'l': OAK_L})); s.put('column_side', art('b\nd\nd\nd\nk\nk\nk\nk\nk\nk\nd', {'b': BRASS, 'd': BRASS_D, 'k': OAK}))
    s.put('ball', flat(1, 1, BRASS_L, 1, 0)); s.put('knob', art('Ll\nlb', {'L': POLISHED, 'l': BRASS_L, 'b': BRASS}))
    e = [part(s, (2, 0, 2), (14, 2, 14), 'foot', up='ledge', down=None),
         part(s, (3, 2, 3), (13, 7, 13), 'plinth_side', north='plinth', up=('ledge', 1, 1), down=None),
         # The case is hollow: two sides and a back, the glazed door before it, and behind the glass the pendulum and two weights.
         part(s, (4, 7, 4), (5, 19, 12), only=('west', 'east', 'south'), west='side', east='inside', south=('back', 0, 0)),
         part(s, (11, 7, 4), (12, 19, 12), only=('west', 'east', 'south'), east='side', west='inside', south=('back', 7, 0)),
         part(s, (5, 7, 11), (11, 19, 12), only=('north', 'south'), north=('inside', 1, 0), south=('back', 1, 0)),
         part(s, (4, 7, 4), (12, 19, 4), only=('north',), north='door'), part(s, (5.5, 12, 7), (10.5, 19, 7), only=('north',), north='works'),
         part(s, (6, 8, 6), (10, 12, 7), only=('north', 'east', 'west', 'up'), all_='bob_side', north='bob', up='bob_top'),
         # The hood, wider than the case and with a pillar at each corner of its front.
         part(s, (2, 19, 2), (14, 20, 14), 'molding', up='ledge', down='under'),
         part(s, (3, 20, 4), (13, 28, 13), only=('north', 'south', 'east', 'west'), all_='light', north='dial', south='hatch'),
         *[part(s, (x, 20, 3), (x + 1, 31, 4), 'column_side', north='column', up='ball', down=None) for x in (3, 12)],
         part(s, (2, 28, 2), (14, 29, 14), 'molding', up='ledge', down='under'), part(s, (4, 29, 4), (12, 30, 12), 'step', up=('ledge', 2, 2), down=None),
         part(s, (7, 30, 4), (9, 31, 6), 'knob', down=None)]
    return s, {stage: e for stage in range(4)}


# ------------------------------------------------------------------------------------------------ the coffin
# Its plan from the head (z 0) to the foot: how far each stretch reaches to either side of the middle. The lid stands a pixel over the chest.
LID = ((0, 1, 4), (1, 2, 5), (2, 5, 6), (5, 9, 5), (9, 13, 4), (13, 16, 3))
CHEST = ((1, 2, 4), (2, 5, 5), (5, 9, 4), (9, 13, 3), (13, 15, 2))
FIELD = ((2, 9, 4), (9, 14, 2))
LEAF, LEAF_FIELD = LID[4:], ((10, 14, 2),)


def on(plan, x, z):
    return any(a <= z < b and 8 - h <= x < 8 + h for a, b, h in plan)


def rimmed(im, plan, x0, z0, light, dark):
    """The pixels along a plan's own edge: lighter toward the head and the left, darker opposite."""
    for z in range(im.height):
        for x in range(im.width):
            X, Z = x + x0, z + z0
            if on(plan, X, Z):
                k = light if not on(plan, X - 1, Z) or not on(plan, X, Z - 1) else dark if not on(plan, X + 1, Z) or not on(plan, X, Z + 1) else 0
                im.putpixel((x, z), shade(im.getpixel((x, z)), k))
    return im


def tufted(w, h, seed):
    """Pale cloth, quilted: a seam across at every third pixel."""
    im = flat(w, h, LINEN, seed, 1)
    for z in range(2, h, 3):
        line(im, 0, z, w - 1, z, LINEN_D)
    return im


def on_plan(im, plan, x0, z0):
    """What of a picture lies on a plan; the rest of it is left clear."""
    out = Image.new('RGBA', im.size, (0, 0, 0, 0))
    for z in range(im.height):
        for x in range(im.width):
            if on(plan, x + x0, z + z0):
                out.putpixel((x, z), im.getpixel((x, z)))
    return out


def around(plan, k):
    return plan[k - 1][2] if k else 0, plan[k + 1][2] if k + 1 < len(plan) else 0


def stepped(s, plan, y0, y1, side, up=None, down=None, z0=0):
    """A flat thing with a stepped outline: a box to each stretch of its plan, a step's face only where it shows. Tops lie on 14 wide patches."""
    out = []
    for k, (a, b, h) in enumerate(plan):
        before, after = around(plan, k)
        out.append(part(s, (8 - h, y0, a), (8 + h, y1, b), side, north=side if before < h else None, south=side if after < h else None,
                        up=(up, 7 - h, a - z0) if up else None, down=(down, 7 - h, a - z0) if down else None))
    return out


def walled(s, plan, y1, outside, inside, rim):
    """The same outline as a wall a pixel thick, its boards outside and its lining inside: the first stretch closes the end."""
    a, b, h = plan[0]; out = [part(s, (8 - h, 0, a), (8 + h, y1, b), outside, south=inside, up=(rim, 7 - h, a), down=None)]
    for k, (a, b, h) in list(enumerate(plan))[1:]:
        before, after = around(plan, k)
        for x, face, back in ((8 - h, 'west', 'east'), (7 + h, 'east', 'west')):
            out.append(part(s, (x, 0, a), (x + 1, y1, b), None, up=(rim, x - 1, a), north=outside if before < h else inside, south=outside if after < h else None, **{face: outside, back: inside}))
    return out


@piece('coffin', 0, 1, 2, 3)
def coffin():
    s = Sheet('block/literary_props/coffin', 48); n = 84230; wood = '#62402b'
    lid = rimmed(rimmed(grained(14, 16, wood, n), LID, 1, 0, 18, -16), FIELD, 1, 0, 26, -22)
    over(lid, 'Llll\nlbbd', {'L': POLISHED, 'l': BRASS_L, 'b': BRASS, 'd': BRASS_D}, 5, 5)
    s.put('lid', put_all(lid, BRASS, (4, 1), (9, 1), (2, 7), (11, 7), (3, 12), (10, 12), (5, 15), (8, 15)))
    leaf = rimmed(rimmed(grained(14, 7, wood, n + 9), LEAF, 1, 9, 18, -16), LEAF_FIELD, 1, 9, 26, -22); s.put('leaf', put_all(leaf, BRASS, (3, 3), (10, 3), (5, 6), (8, 6)))
    s.put('edge', flat(12, 1, tone(wood, 16), n + 1, 3)); s.put('ridge', flat(12, 1, tone(wood, 4), n + 2, 3)); s.put('rim', grained(14, 16, tone(wood, 18), n + 4))
    side = lit(grained(14, 6, wood, n + 3, 'x'), -20, 0, 0, 14); s.put('side', line(side, 0, 3, 13, 3, tone(wood, -26)))
    s.put('bar', art('dbbd', {'b': BRASS, 'd': BRASS_D})); s.put('bar_top', art('l\nL\nL\nl', {'l': BRASS_L, 'L': POLISHED}))
    s.put('bed', on_plan(tufted(8, 7, n + 5), ((2, 5, 4), (5, 9, 3)), 4, 2)); s.put('hung', lit(flat(10, 6, LINEN_D, n + 6, 2), 16, 0, 0, -16))
    s.put('pillow', over(lit(flat(8, 3, '#f4eedd', n + 7, 1), 6, 4, -8, -12), '........\n..dddd..\n........', {'d': '#ded4bb'})); s.put('pillow_front', lit(flat(8, 2, LINEN_L, n + 8, 1), 0, 0, -8, -26))
    bars = [part(s, (x, 3, 5), (x + 1, 4, 9), 'bar', up='bar_top', down='bar_top') for x in (3, 12)]
    shut = stepped(s, CHEST, 0, 6, 'side') + stepped(s, LID, 6, 7, 'edge', 'lid', 'rim') + stepped(s, FIELD, 7, 8, 'ridge', 'lid')
    # Open at the head: walls and a bed as far as the lower leaf of the lid; what lies under that is one piece, cloth to the front.
    foot = stepped(s, CHEST[3:], 0, 6, 'side'); foot[0]['faces']['north'] = part(s, (5, 0, 9), (11, 6, 13), None, north='hung')['faces']['north']
    leaf = stepped(s, LEAF, 6, 7, 'edge', 'leaf', 'rim', 9) + stepped(s, LEAF_FIELD, 7, 8, 'ridge', 'leaf', z0=9)
    open_ = walled(s, CHEST[:3], 6, 'side', 'hung', 'rim') + [part(s, (4, 1, 2), (12, 1, 9), None, up='bed'), part(s, (4, 1, 2), (12, 3, 5), 'pillow_front', up='pillow', down=None)] + foot + leaf
    return s, {0: open_ + bars, **{stage: shut + bars for stage in (1, 2, 3)}}


# ------------------------------------------------------------------------------------------------ the ceiling fan: what of it stands still
@piece('fan', 0, 1, 2, 3)
def fan():
    """The hub fills x and z 5 to 11, y 9.52 to 13.52, and turns; the rod over it is two pixels wide. What stands here keeps out of both planes."""
    s = Sheet('block/literary_props/fan', 32); n = 84250; s.put('plate', lit(flat(6, 6, BRASS, n + 7, 3), 14, 8, -8, -14))
    s.put('cup', lit(flat(4, 3, BRASS, n, 3), 18, 8, -12, -22)); s.put('cup_top', lit(flat(4, 4, BRASS, n + 1, 3), 14, 8, -8, -14)); s.put('neck', lit(flat(3, 1, BRASS_L, n + 2, 2), 0, 6, -10, 0))
    for name, glass, light, dark in (('lit', '#f2dfa9', '#fff4d2', '#d9b975'), ('out', '#949b96', '#b4bab4', '#767d79')):
        s.put(name, over(flat(6, 2, glass, n + 3, 0), 'l.....\ndddddd', {'l': light, 'd': dark})); s.put(name + '_low', flat(4, 1, dark, n + 4, 0))
        s.put(name + '_under', over(flat(6, 6, glass, n + 5, 0), 'dddddd\nd....d\nd....d\nd....d\nd....d\ndddddd', {'d': dark}))
        s.put(name + '_middle', over(flat(4, 4, light, n + 6, 0), 'gggg\ng..g\ng..g\ngggg', {'g': glass}))

    def still(name):
        cup = [part(s, (6, 13, 6), (10, 15, 10), 'cup', up='cup_top', down=None), part(s, (6.5, 15, 6.5), (9.5, 16, 9.5), 'neck', up='cup_top', down=None),
               part(s, (6, 9, 6), (10, 10, 10), ('cup', 0, 1), up=None, down=None)]
        bowl = [part(s, (5, 7, 5), (11, 9, 11), name, up='plate', down=name + '_under'), part(s, (6, 6, 6), (10, 7, 10), name + '_low', up=None, down=name + '_middle')]
        return cup + (glowing(*bowl) if name == 'lit' else bowl)
    return s, {stage: still('out' if stage == 1 else 'lit') for stage in range(4)}


# ------------------------------------------------------------------------------------------------ the model stand
PLANS = {0: """
    ########.###
    #tttt#bbbbb#
    #tttt#bbbbb#
    #tttt#bbbbb#
    #tttt.bbbbb#
    #tttt#bbbbb#
    ##.###bbbbb#
    #bbbbbbbbbb#
    #bbbbbbbbbb#
    #bbbbbbbbbb#
    #bbbbbbbbbb#
    ############""", 1: """
    #####.######
    #bbbbbbb#tt#
    #bbbbbbb#tt#
    #bbbbbbb#tt#
    #bbbbbbb.tt#
    #bbbbbbb####
    #bbbbbbbbbb#
    ####.#######
    #bbbb.tttttt
    #bbbb#tttttt
    #bbbb#tttttt
    ######tttttt""", 2: """
    ############
    #bbbb#bbbbb#
    #bbbb#bbbbb#
    #bbbb#bbbbb#
    #bbbb.bbbbb#
    ###.########
    ttttttttttt#
    ttttttttttt#
    ######.#####
    ....#bbbbb#.
    ....#bbbbb#.
    ....#######.""", 3: """
    ############
    #bbbbbbbbbb#
    #bbbbbbbbbb#
    #bb######bb#
    #bb#tttt#bb#
    #bb#tttt.bb#
    #bb#tttt#bb#
    #bb######bb#
    #bbbbbbbbbb#
    #bbbbbbbbbb#
    #bbbbbbbbbb#
    #####.######"""}


def plan(rows):
    """The floors a stand's little house has, boards and tiles on the pale card, and where its walls run: along first, what is left across."""
    rows = [r.strip() for r in rows.strip().split('\n')]; assert len(rows) == 12 and all(len(r) == 12 for r in rows)
    im = flat(16, 16, '#cfc5a9', 84271, 2)
    for y, r in enumerate(rows):
        for x, c in enumerate(r):
            if c == 'b':
                put(im, x + 2, y + 2, tone('#a98356', 8 if (x + 3 * (y // 2)) % 5 else -8) if y % 2 else '#a98356')
            elif c == 't':
                put(im, x + 2, y + 2, '#b9c0b3' if (x + y) % 2 else '#99a49b')
    walls, left = [], {(x, y) for y, r in enumerate(rows) for x, c in enumerate(r) if c == '#'}
    for across in (False, True):
        for x, y in sorted(left, key=lambda p: p if across else p[::-1]):
            n = 0
            while (x + n * (not across), y + n * across) in left:
                n += 1
            if n > (1 if not across else 0):
                run = {(x + k * (not across), y + k * across) for k in range(n)}; left -= run
                walls.append((x + 2, y + 2, x + 2 + (n if not across else 1), y + 2 + (n if across else 1)))
    return im, walls


@piece('miniature', 0, 1, 2, 3)
def miniature():
    s = Sheet('block/literary_props/miniature', 64); n = 84270; walnut = '#5e3d28'; card = '#e6dfcc'
    s.put('foot', flat(16, 1, tone(walnut, -12), n, 3)); s.put('ledge', lit(grained(16, 16, walnut, n + 1, 'x'), 12, 8, -8, -8)); s.put('under', flat(16, 16, tone(walnut, -24), n + 2, 2))
    s.put('apron', lit(grained(14, 2, walnut, n + 3, 'x'), -14, 0, 0, 0))
    s.put('front', over(s.pictures['apron'].copy(), 'Llll\nlbbd', {'L': POLISHED, 'l': BRASS_L, 'b': BRASS, 'd': BRASS_D}, 5, 0))
    s.put('molding', grained(16, 1, tone(walnut, 20), n + 4, 'x')); s.put('card', flat(12, 12, card, n + 5, 2)); s.put('cut', flat(12, 1, tone(card, -22), n + 6, 2))
    looks = {}
    for stage, rows in PLANS.items():
        floor, looks[stage] = plan(rows); top = lit(grained(16, 16, tone(walnut, 20), n + 7, 'x'), 12, 8, -8, -10); top.paste(floor.crop((1, 1, 15, 15)), (1, 1)); s.put(f'plan_{stage}', top)
    base = [part(s, (0, 0, 0), (16, 1, 16), 'foot', up='ledge', down=None), part(s, (1, 1, 1), (15, 3, 15), 'apron', north='front', up=None, down=None)]
    return s, {stage: base + [part(s, (0, 3, 0), (16, 4, 16), 'molding', up=f'plan_{stage}', down='under')] +
               [part(s, (x0, 4, z0), (x1, 5, z1), 'cut', up='card', down=None) for x0, z0, x1, z1 in walls] for stage, walls in looks.items()}


# ------------------------------------------------------------------------------------------------ the film crew's tripod and lamp
def leg(s, name, top, thick, length, angle, axis, sign, x=8, z=8):
    """A leg hangs straight down from its joint and is then swung outward there; the length is what brings its foot to the ground."""
    w = thick / 2; return part(s, (x - w, top - length, z - w), (x + w, top, z + w), None, spin=turned(axis, sign * angle, x, top, z),
                               only=('north', 'south', 'east', 'west', 'down'), north=name, south=name, east=name, west=name, down='foot')


@piece('tripod', 0, 1, 2, 3)
def tripod():
    s = Sheet('block/literary_props/tripod', 32); n = 84290; black, gray = '#2c2f33', '#6d7377'
    s.put('leg', art('\n'.join('gddddddcddddk'), {'g': gray, 'd': '#43484d', 'c': '#8d9498', 'k': '#17191b'})); s.put('foot', flat(1, 1, '#17191b', 1, 0))
    s.put('column', art('gG\ndg\ndg\ndd', {'g': gray, 'G': '#8d9498', 'd': '#43484d'})); s.put('head', lit(flat(4, 2, '#43484d', n, 3), 18, 0, -8, -10)); s.put('head_top', flat(4, 4, '#565c61', n + 1, 3))
    s.put('rod', flat(5, 1, '#33373b', n + 8, 3)); s.put('rod_up', art('g\ng\nd\nk\nk', {'k': '#17191b', 'd': '#43484d', 'g': gray})); s.put('rod_end', flat(1, 1, '#17191b', 1, 0))
    s.put('matte', art("""
        dGGGGd
        GkkkkG
        Gkbnkg
        Gknnkg
        Gkkkkg
        dggggd""", {'d': black, 'G': '#565c61', 'g': '#3d4146', 'k': '#101216', 'b': '#8fb4cc', 'n': '#2c4a66'}))
    s.put('matte_side', art('G\ng\ng\ng\ng\nd', {'G': '#565c61', 'g': '#3d4146', 'd': black})); s.put('barrel', lit(flat(4, 4, '#1d1f22', n + 2, 2), 16, 0, 0, 0))
    s.put('side', art("""
        LLLLLLL
        gGGGGGg
        gkkGrGg
        gkkGGGg
        ddddddd""", {'L': '#7f868a', 'g': '#4b5156', 'G': '#565c61', 'k': '#23262a', 'r': '#b0352c', 'd': black}))
    s.put('far', art("""
        LLLLLLL
        gGGGGGg
        gGccGGg
        gGccGGg
        ddddddd""", {'L': '#7f868a', 'g': '#4b5156', 'G': '#565c61', 'c': '#8d9498', 'd': black}))
    s.put('back', art("""
        LLLLLL
        gGGGGg
        gGkkGg
        gGkkGg
        dddddd""", {'L': '#7f868a', 'g': '#4b5156', 'G': '#565c61', 'k': '#23262a', 'd': black}))
    s.put('top', lit(flat(6, 7, '#6a7175', n + 3, 3), 12, 6, -8, -8)); s.put('grip', lit(flat(2, 5, '#3d4146', n + 4, 2), 14, 8, 0, 0)); s.put('grip_side', flat(5, 1, '#33373b', n + 5, 2))
    s.put('finder', lit(flat(5, 2, '#33373b', n + 6, 2), 14, 0, 0, 0)); s.put('eye', art('GG\ngk', {'G': '#565c61', 'g': '#33373b', 'k': '#101216'})); s.put('finder_top', flat(2, 5, '#4b5156', n + 7, 2))
    e = [leg(s, 'leg', 12.2, 1, 12.998, 22.5, axis, sign, x, 5) for axis, sign, x in (('z', 1, 8.5), ('z', -1, 7.5), ('x', -1, 8))] + [
         part(s, (7, 10, 4), (9, 14, 6), 'column', up=None, down=('head_top', 0, 0)), part(s, (6, 14, 3), (10, 16, 7), 'head', up='head_top', down='head_top'),
         part(s, (6.5, 14.5, 6.5), (7.5, 15.5, 11), None, west=('rod', 0, 0), east=('rod', 0, 0), up='rod_up', down='rod_up', south='rod_end', spin=turned('x', 22.5, 7, 15, 6.5)),
         part(s, (5, 16, 1), (11, 22, 2), 'matte_side', north='matte', south='matte', up=('top', 0, 1), down=('top', 0, 6)), part(s, (6, 17, 2), (10, 21, 4), 'barrel', north=None, south=None),
         part(s, (5, 16, 4), (11, 21, 11), None, north='back', south='back', west='side', east='far', up='top', down='top'),
         part(s, (7, 21, 5), (9, 22, 6), ('grip_side', 0, 0), up=None, down=None), part(s, (7, 21, 9), (9, 22, 10), ('grip_side', 0, 0), up=None, down=None),
         part(s, (7, 22, 5), (9, 23, 10), 'grip_side', up='grip', down='grip'), part(s, (3, 18, 5), (5, 20, 10), 'finder', north='eye', south='eye', up='finder_top', down='finder_top')]
    return s, {stage: e for stage in range(4)}


@piece('light_stand', 0, 1, 2, 3)
def light_stand():
    s = Sheet('block/literary_props/light_stand', 48); n = 84310; black, dark, gray, pale = '#25282b', '#3a3f43', '#6d7377', '#9aa1a5'
    s.put('leg', art('\n'.join('gddddcddk'), {'g': gray, 'd': dark, 'c': pale, 'k': '#17191b'})); s.put('foot', flat(1, 1, '#17191b', 1, 0))
    s.put('pole', art('\n'.join(['cg', 'gd'] + ['pg'] * 11 + ['gd']), {'c': '#c3c9cc', 'p': pale, 'g': gray, 'd': dark})); s.put('tube', art('p\ng\ng', {'p': pale, 'g': gray}))
    s.put('collar', flat(4, 1, dark, n, 3)); s.put('collar_top', flat(4, 4, gray, n + 1, 3))
    s.put('bracket', flat(10, 2, dark, n + 2, 3)); s.put('arm', lit(flat(2, 6, dark, n + 3, 3), 16, 8, 0, 0)); s.put('bolt', over(s.pictures['arm'].copy(), 'pg\ngk', {'p': pale, 'g': gray, 'k': '#17191b'}, 0, 1))
    s.put('lens', art("""
        kkGGGGkk
        kGyyyyGk
        GywwwwyG
        GyWWwwyG
        GyWWwwyG
        GywwwwyG
        kGyyyyGk
        kkGGGGkk""", {'k': black, 'G': '#565c61', 'y': '#c9b98c', 'w': '#eee3bd', 'W': '#fffbe9'}))
    s.put('flank', over(lit(flat(6, 8, dark, n + 4, 2), 18, 8, -8, -10), """
        ......
        ......
        .kkkk.
        ......
        .kkkk.
        ......
        .kkkk.
        ......""", {'k': '#191b1d'}))
    s.put('rear', lit(flat(8, 8, dark, n + 5, 2), 18, 8, -8, -10)); s.put('crown', over(lit(flat(8, 6, '#4b5156', n + 6, 2), 14, 8, -8, -8), """
        ........
        .kkkkkk.
        ........
        .kkkkkk.
        ........
        ........""", {'k': '#191b1d'}))
    s.put('cap', over(lit(flat(6, 6, black, n + 7, 2), 18, 8, 0, 0), """
        ......
        ......
        ..rr..
        ......
        ....pp
        ....pp""", {'r': '#a8362c', 'p': '#0f1011'})); s.put('cap_side', lit(flat(6, 2, black, n + 8, 2), 16, 0, 0, 0)); s.put('cap_edge', flat(2, 6, black, n + 9, 2))
    s.put('door', lit(flat(8, 4, black, n + 10, 2), 0, 0, 0, 26)); s.put('door_in', lit(flat(8, 4, gray, n + 11, 2), 0, 0, 0, 18)); s.put('leaf', flat(4, 8, black, n + 12, 2)); s.put('leaf_in', flat(4, 8, gray, n + 13, 2))
    s.put('thin', flat(8, 1, '#4b5156', n + 14, 2)); s.put('thin_up', flat(1, 8, '#4b5156', n + 15, 2))
    doors = [part(s, (4, 29, 1), (12, 29.5, 5), 'thin', up='door', down='door_in', spin=turned('x', 22.5, 8, 29, 5)),
             part(s, (4, 20.5, 1), (12, 21, 5), 'thin', up='door_in', down='door', spin=turned('x', -22.5, 8, 21, 5)),
             part(s, (3.5, 21, 1), (4, 29, 5), 'thin_up', west='leaf', east='leaf_in', spin=turned('y', 22.5, 4, 25, 5)),
             part(s, (12, 21, 1), (12.5, 29, 5), 'thin_up', east='leaf', west='leaf_in', spin=turned('y', -22.5, 12, 25, 5))]
    e = [leg(s, 'leg', 6.5, 1, 8.692, 45, axis, sign, x) for axis, sign, x in (('z', 1, 8.5), ('z', -1, 7.5), ('x', -1, 8))] + [
         part(s, (7, 2, 7), (9, 16, 9), 'pole', up='collar_top', down='collar_top'), part(s, (6, 6, 6), (10, 7, 10), 'collar', up='collar_top', down='collar_top'),
         part(s, (7.5, 16, 7.5), (8.5, 19, 8.5), 'tube', up=None, down=None), part(s, (3, 19, 7), (13, 20, 9), 'bracket'),
         part(s, (3, 20, 7), (4, 26, 9), 'arm', west='bolt', down=None), part(s, (12, 20, 7), (13, 26, 9), 'arm', east='bolt', down=None),
         part(s, (4, 21, 5), (12, 29, 11), 'flank', north='lens', south='rear', up='crown', down='crown'), part(s, (5, 22, 11), (11, 28, 13), 'cap_edge', south='cap', north=None, up='cap_side', down='cap_side')]
    return s, {stage: e + doors for stage in range(4)}


@piece('tape_x', 0, 1, 2, 3)
def tape():
    s = Sheet('block/literary_props/tape_x', 16); ink = {'l': '#e6dcc0', 'c': '#d8cdae', 'd': '#c4b794', 'D': '#b3a581'}
    s.put('one', art("""
        .lclclclclclc.
        cdcdDdcdcdcdcd""", ink)); s.put('two', art("""
        clclclclclclcl
        .dcdcdcDdcdcd.""", ink)); s.put('edge', flat(14, 1, '#a99b78', 84331, 3))
    return s, {stage: [part(s, (1, 0, 7), (15, .16, 9), None, up='one', spin=turned('y', 45, 8, 0, 8)), part(s, (1, 0, 7), (15, .32, 9), None, up='two', spin=turned('y', -45, 8, 0, 8))] for stage in range(4)}


# ------------------------------------------------------------------------------------------------ somebody's things, tied up
STRING = '#cdb98a'


def strung(im, *columns):
    for x in columns:
        line(im, x, 0, x, im.height - 1, STRING)
    return im


def suitcase(s, name, leather, trim, band, seed):
    """Lies flat, its handle to the front. The string runs round it at x 5 and x 10."""
    top = grained(14, 10, leather, seed, 'x', 4); lit(top, 14, 8, -8, -10)
    for x in (0, 1, 12, 13):
        for y in (0, 1, 8, 9):
            put(top, x, y, trim)
    over(top, 'ww\nrr\nwW', {'w': '#e4dabd', 'W': '#cfc3a1', 'r': band}, 11, 4)  # A label from a journey, on the lid beside the clothes.
    s.put(name + '_top', strung(top, 4, 9))
    front = lit(grained(14, 5, leather, seed + 1, 'x', 4), 12, 0, 0, -14); line(front, 0, 2, 13, 2, tone(leather, -34))
    back = front.copy()
    for im in (front, back):
        for x in (0, 13):
            for y in (0, 1, 3, 4):
                put(im, x, y, trim)
    for x in (2, 10):
        put_all(front, BRASS_L, (x, 1), (x + 1, 1)); put_all(front, BRASS, (x, 2), (x + 1, 2)); put_all(front, BRASS_D, (x, 3), (x + 1, 3))
    s.put(name + '_front', strung(front, 4, 9)); s.put(name + '_back', strung(back, 4, 9))
    end = lit(grained(10, 5, leather, seed + 2, 'x', 4), 12, 0, 0, -14); line(end, 0, 2, 9, 2, tone(leather, -34))
    for x in (0, 9):
        for y in (0, 1, 3, 4):
            put(end, x, y, trim)
    s.put(name + '_end', end); s.put(name + '_grip', flat(4, 1, tone(leather, -26), seed + 3, 2))


def packed(s, name):
    return [part(s, (1, 0, 3), (15, 5, 13), name + '_end', north=name + '_front', south=name + '_back', up=name + '_top', down=None), part(s, (6, 2, 2), (10, 3, 3), name + '_grip', south=None),
            part(s, (3, 5, 4), (12, 7, 12), name + '_fold', south=(name + '_fold', 0, 0), up=name + '_cloth', down=None, east=name + '_roll', west=name + '_roll')]


@piece('belongings', 0, 1, 2, 3)
def belongings():
    s = Sheet('block/literary_props/belongings', 64); n = 84340
    # A work shirt and a book; a blouse and a pair of shoes; a jersey and a cap. The collar lies to the front.
    for name, leather, trim, band, cloth, seed in (('a', '#73503a', '#4a3226', '#a3392f', '#6f8ba3', n), ('b', '#5d6650', '#3b4033', '#a3392f', '#d3c7ad', n + 10), ('c', '#7a3f38', '#4b2925', '#40677e', '#b98a3c', n + 20)):
        suitcase(s, name, leather, trim, band, seed)
        w, d, k = tone(cloth, 26), tone(cloth, -18), tone(cloth, -34)
        fold = flat(9, 8, cloth, seed + 4, 2)
        if name == 'a':
            over(fold, """
                ...dwwwd.
                ..wwkkwwd
                ...ww.wd.
                .....d...
                d....k..d
                d....d..d
                d....k..d
                d....d..d""", {'w': w, 'd': d, 'k': k})
        elif name == 'b':
            over(fold, """
                ..wwkkww.
                .wwwkkwww
                .w.wwww.w
                ....dd...
                d.w..w..d
                d...dd..d
                d.w..w..d
                d...dd..d""", {'w': w, 'd': d, 'k': k})
        else:
            over(fold, """
                ..kwwwwk.
                ...kkkk..
                wwwwwwwww
                rrrrrrrrr
                wwwwwwwww
                d.......d
                d.......d
                d.......d""", {'w': '#d9d0b8', 'd': d, 'k': k, 'r': '#93382f'})
        s.put(name + '_cloth', strung(fold, 2, 7)); side = flat(9, 2, cloth, seed + 5, 2); line(side, 0, 1, 8, 1, d); s.put(name + '_fold', strung(side, 1, 6)); roll = flat(8, 2, cloth, seed + 6, 2); s.put(name + '_roll', line(roll, 0, 1, 7, 1, d))
    red = '#8d3a32'
    s.put('book_top', strung(over(lit(flat(7, 5, red, n + 31, 2), 14, 8, -10, -12), """
        .......
        ..yyy..
        .......
        .......
        .......""", {'y': BRASS_L}), 1, 6)); s.put('book_spine', strung(over(lit(flat(7, 2, red, n + 32, 2), 12, 0, 0, -10), '..yyy..\n.......', {'y': BRASS_L}), 0, 5))
    s.put('book_pages', art('pPpPpP', {'p': '#dccfae', 'P': '#c6b68f'})); s.put('book_inside', flat(7, 5, tone(red, -26), n + 36, 2))
    s.put('shoe', art('DDddd\nDdddd\nkkkkk', {'D': '#6b5140', 'd': '#553f31', 'k': '#231b15'})); s.put('shoe_toe', art('Dd\nkk', {'D': '#6b5140', 'd': '#553f31', 'k': '#231b15'}))
    s.put('shoe_top', art("""
        Dd
        dd
        Dd""", {'D': '#7b5f4a', 'd': '#634a39'})); s.put('shoe_mouth', art('ll\noo', {'l': '#cdbb93', 'o': '#17110d'}))
    green = '#3f5a4a'
    s.put('cap', lit(flat(5, 2, green, n + 33, 2), 12, 6, -8, -14)); s.put('cap_front', over(s.pictures['cap'].copy(), '.....\n.www.', {'w': '#d9d0b8'}))
    s.put('cap_top', over(lit(flat(5, 5, green, n + 34, 2), 12, 8, -6, -8), '..d..\n..d..\nddLdd\n..d..\n..d..', {'d': tone(green, -10), 'L': tone(green, 26)})); s.put('visor', lit(flat(5, 2, tone(green, -8), n + 35, 2), 16, 0, 0, 0))
    book = [part(s, (4, 7, 5), (11, 7.5, 10), ('book_top', 0, 4), north=('book_spine', 0, 1.5), up='book_inside', down=None), part(s, (4, 8.5, 5), (11, 9, 10), ('book_top', 0, 4), north='book_spine', up='book_top', down='book_inside'),
            part(s, (4, 7.5, 5), (11, 8.5, 5.5), 'book_inside', north=('book_spine', 0, .5), up=None, down=None), part(s, (4.5, 7.5, 5.5), (10.5, 8.5, 9.5), 'book_pages', north=None, up=None, down=None)]
    shoes = [e for x in (5, 8) for e in (part(s, (x, 7, 5), (x + 2, 9, 8), ('shoe', 0, 1), north='shoe_toe', south=None, up='shoe_top', down=None),
                                         part(s, (x, 7, 8), (x + 2, 10, 10), ('shoe', 0, 0), north='shoe_top', south=('shoe', 1, 0), up='shoe_mouth', down=None))]
    cap = [part(s, (5, 7, 6), (10, 9, 11), 'cap', north='cap_front', up='cap_top', down=None), part(s, (5, 7, 4), (10, 7.5, 6), ('visor', 0, 0), south=None, up='visor', down=None)]
    return s, {0: packed(s, 'a') + book, 1: packed(s, 'b') + shoes, 2: packed(s, 'c') + cap, 3: packed(s, 'a') + book}


# ------------------------------------------------------------------------------------------------ the wax cylinder
def round_(s, x0, z0, x1, z1, y0, y1, side, up, down=None):
    """An upright round thing with its corners cut: a middle box and a narrower one at either side of it."""
    w = x1 - x0
    return [part(s, (x0 + 1, y0, z0), (x1 - 1, y1, z1), (side, 1, 0), up=(up, 1, 0) if up else None, down=(down, 1, 0) if down else None, east=(side, 0, 0), west=(side, 0, 0)),
            *[part(s, (x, y0, z0 + 1), (x + 1, y1, z1 - 1), None, **{face: (side, 1, 0), 'north': (side, w - 1 if x == x0 else 0, 0), 'south': (side, 0 if x == x0 else w - 1, 0),
                                                                    'up': (up, x - x0, 1) if up else None, 'down': (down, x - x0, 1) if down else None}) for x, face in ((x0, 'west'), (x1 - 1, 'east'))]]


@piece('cylinder', 0, 1, 2, 3)
def cylinder():
    s = Sheet('block/literary_props/cylinder', 32); wax = {'L': '#a06c42', 'l': '#835231', 'w': '#6d4326', 'd': '#52301a', 'k': '#24140c'}
    s.put('tube', art("""
        bBBBBBBb
        gGGGGGGd
        gPPPPPPd
        gPttttPd
        gPPPPPPd
        dbbbbbbd""", {'B': BRASS_L, 'b': BRASS, 'g': '#4d5a4a', 'G': '#5c6b58', 'd': '#38433a', 'P': '#ddd2b2', 't': '#7a6a4d'}))
    s.put('mouth', art("""
        .bBBBBb.
        bBccccBb
        BccccccB
        BccccccB
        BccccccB
        BccccccB
        bBccccbb
        .bBBBbb.""", {'B': BRASS_L, 'b': BRASS, 'c': '#cfc6ae'}))
    s.put('wax', art("""
        lLLllw
        wllwwd
        dwwddd
        wllwwd
        dwwddd""", wax)); s.put('end', art("""
        .LLLL.
        LddddL
        LdkkkL
        LdkkkL
        LkkkkL
        .lLLl.""", wax))
    e = round_(s, 4, 4, 12, 12, 0, 6, 'tube', 'mouth') + round_(s, 5, 5, 11, 11, 6, 11, 'wax', 'end')
    return s, {stage: e for stage in range(4)}


# ------------------------------------------------------------------------------------------------ two photographs in their frames
SEPIA = {'s': '#cfc3a6', 'S': '#c2b597', 't': '#a89a7a', 'T': '#988a6b', 'g': '#7d7057', 'G': '#6e624b', 'n': '#ddc6a4', 'N': '#c9ae8a', 'h': '#33291f', 'H': '#5b4632', 'Y': '#b99a68',
         'f': '#463b30', 'F': '#372e25', 'w': '#e6dec8', 'm': '#8a6a58', 'M': '#775a4a', 'b': '#5d6660', 'c': '#b7a583', 'C': '#a3916f'}
FAMILY = """
    ssssSSssssss
    shhhsssssSSs
    shnnsHHHssss
    snnnsHnnHsss
    ffwffHnnHsss
    ffwffmmmmHHs
    ffwfYYYmmHHH
    fFffYnnMmnnH
    fFffnnnMmnnH
    fFffbbbbmccc
    gFffbbbbMccc
    ggffbbbbgcCc"""
GROWN = """
    aaaaAaaaaaaa
    aaaaaarraWWa
    aWWaarrrraaa
    aaaaarrrraaa
    aahhhnnnhaaa
    ahhnnhnnaaAa
    vahnnhteeVvv
    vVhnhteeeevV
    ddwwwdeEeeeV
    ddwwwdeEeeee
    ddwwwdeeeene
    dndwddjjjjjG"""
COLOR = {'a': '#a9c3cf', 'A': '#bcd0d8', 'W': '#dfe6e6', 'v': '#6f8a58', 'V': '#5d774a', 'G': '#7c8b63', 'n': '#d9ab86', 'h': '#5b3b28', 'r': '#b8433a', 't': '#e0b48e',
         'd': '#4f6f94', 'w': '#e8e2d4', 'e': '#d99a2e', 'E': '#b97f22', 'j': '#39414f'}


@piece('photo', 0, 3)
def photo():
    s = Sheet('block/literary_props/photo', 64); n = 84360; wood = '#4e3726'
    for name, rows, ink, mat in (('family', FAMILY, SEPIA, '#d8ccad'), ('grown', GROWN, COLOR, '#d8ccad')):
        im = lit(flat(14, 14, mat, n, 1), -34, -20, 8, 10); im.paste(art(rows, ink), (1, 1)); s.put(name, im)
    s.put('rail', lit(flat(16, 2, tone(wood, 6), n + 1, 3), 14, 0, 0, -12)); s.put('stile', lit(flat(2, 14, wood, n + 2, 3), 0, 12, -10, 0)); s.put('top', flat(16, 2, tone(wood, 14), n + 3, 3)); s.put('under', flat(16, 2, tone(wood, -20), n + 4, 2))
    s.put('back', over(flat(14, 14, '#6f5c43', n + 5, 3), '\n'.join(['.' * 14] * 2 + ['......BB......'] + ['......kk......'] + ['.' * 14] * 10), {'B': BRASS, 'k': '#3a2e20'}))

    def framed(name):
        return [part(s, (1, 1, 15), (15, 15, 16), None, north=name, south='back'),
                part(s, (0, 15, 14), (16, 16, 16), 'under', north='rail', south=('rail', 0, 1), up='top', down='under', east='top', west='top'),
                part(s, (0, 0, 14), (16, 1, 16), 'under', north=('rail', 0, 1), south=('rail', 0, 1), up='top', down='under', east='top', west='top'),
                *[part(s, (x, 1, 14), (x + 1, 15, 16), None, north=('stile', 0 if x else 1, 0), south=('stile', 1, 0), east='stile', west='stile') for x in (0, 15)]]
    return s, {0: framed('family'), 3: framed('grown')}


# ------------------------------------------------------------------------------------------------ the television
@piece('television', 0, 1, 2, 3)
def television():
    """The renderer lays its picture over x 4 to 14, y 2 to 10, at z 3.6: the glass is there and a little behind it, the knobs beside it."""
    s = Sheet('block/literary_props/television', 64); n = 84400; teak, black = '#7b5232', '#1f1b18'
    front = grained(14, 10, teak, n, 'x'); over(front, """
        ..............
        .kkkkkkkkkk...
        .kkBBGGGGkk...
        .kBWBGGGGgk...
        .kBBGGGGggk...
        .kGGGGGgggk...
        .kGGGGggggk...
        .kkGGgggkkk...
        .kkkkkkkkkk...
        ..............""", {'k': '#12100f', 'g': '#1d2725', 'G': '#24302e', 'B': '#30403d', 'b': '#3d504c', 'W': '#70857e'})
    s.put('front', over(front, 'cC\nCc', {'c': '#9a8258', 'C': '#7c6644'}, 12, 7))  # The speaker's cloth, under the two knobs.
    s.put('rail', grained(12, 1, tone(teak, 14), n + 1, 'x')); s.put('post', flat(1, 8, tone(teak, 4), n + 2, 3)); s.put('knob', art('lb\nbk', {'l': '#e2d3ab', 'b': '#b39d6b', 'k': '#4a3d27'})); s.put('knob_side', flat(2, 1, '#8b7748', n + 3, 2))
    s.put('side', lit(grained(9, 10, teak, n + 4, 'x'), 14, 6, -8, -18)); s.put('top', lit(grained(14, 9, tone(teak, 12), n + 5, 'x'), 10, 8, -8, -12))
    s.put('board', lit(flat(14, 10, '#54402e', n + 6, 3), 8, 4, -6, -14)); s.put('rail_top', flat(12, 1, tone(teak, 22), n + 12, 3))
    s.put('hump', over(lit(flat(10, 8, '#3d3027', n + 7, 2), 12, 6, -6, -10), """
        ..........
        .kkkkkkkk.
        ..........
        .kkkkkkkk.
        ..........
        .kkkkkkkk.
        ..........
        ....bb....""", {'k': '#17120f', 'b': '#8d8a80'})); s.put('hump_side', lit(flat(2, 8, '#3d3027', n + 8, 2), 12, 0, 0, -10)); s.put('hump_top', flat(10, 2, '#4a3b30', n + 9, 2))
    s.put('foot', flat(1, 1, BRASS_D, n + 10, 0)); s.put('stand', lit(flat(4, 3, black, n + 11, 2), 16, 8, 0, 0)); s.put('rod', art('ccccp', {'c': '#aeb3b4', 'p': '#e0e3e2'}))
    e = [part(s, (1, 1, 4), (15, 11, 13), 'side', north='front', south='board', up='top', down='board'), part(s, (3, 2, 13), (13, 10, 15), 'hump_side', north=None, south='hump', up='hump_top', down='hump_top'),
         part(s, (3, 10, 3.5), (15, 11, 4), 'rail', south=None, up='rail_top', down='rail_top'), part(s, (3, 1, 3.5), (15, 2, 4), 'rail', south=None, up='rail_top', down='rail_top'),
         *[part(s, (x, 2, 3.5), (x + 1, 10, 4), 'post', south=None, up=None, down=None) for x in (3, 14)],
         *[part(s, (1, y, 3.5), (3, y + 2, 4), 'post', north='knob', south=None, up='knob_side', down='knob_side') for y in (8, 5)],
         *[part(s, (x, 0, z), (x + 1, 1, z + 1), 'foot', up=None, down=None) for x in (2, 13) for z in (5, 11)], part(s, (6, 11, 7), (10, 12, 10), ('stand', 0, 0), up='stand', down=None),
         part(s, (8.5, 11.5, 8.25), (13.5, 12, 8.75), 'rod', west=None, spin=turned('z', 22.5, 8.5, 11.5, 8.5)), part(s, (2.5, 11.5, 8.25), (7.5, 12, 8.75), '!rod', east=None, spin=turned('z', -22.5, 7.5, 11.5, 8.5))]
    return s, {stage: e for stage in range(4)}


# ------------------------------------------------------------------------------------------------ the radio with the handset
@piece('receiver', 0, 1, 2, 3)
def receiver():
    s = Sheet('block/literary_props/receiver', 48); n = 84420; steel, black = '#59625c', '#1f2123'
    ink = {'L': '#7d877f', 'G': steel, 'g': '#4a524d', 'd': '#363c39', 'k': '#1b1e1d', 'a': '#d9a64a', 'A': '#efcf86', 'n': '#7a2b22', 'c': '#c4c7bd', 'C': '#8d928a', 'r': '#c33b2f'}
    s.put('face', art("""
        LLLLLLLLLLLL
        GkGkGGaAnaaG
        GkGkGGaaaaaG
        GkGkGGcGcGrg
        gdddddddddgd""", ink)); s.put('flank', over(lit(flat(10, 5, steel, n, 2), 22, 6, -8, -26), """
        ..........
        ..kkkkkk..
        ..........
        ..kkkkkk..
        ..........""", ink))
    s.put('rear', over(lit(flat(12, 5, steel, n + 1, 2), 22, 6, -8, -26), """
        ............
        .kkkkkk..cc.
        ............
        .kkkkkk..kk.
        ............""", ink)); s.put('lid', lit(flat(12, 10, tone(steel, 16), n + 2, 2), 12, 8, -8, -10))
    s.put('cup', lit(flat(4, 2, black, n + 3, 2), 34, 0, 0, -8)); s.put('cup_top', lit(flat(3, 4, '#2c2f31', n + 4, 2), 26, 14, 0, 0)); s.put('grip', flat(4, 1, '#2c2f31', n + 5, 2)); s.put('grip_top', lit(flat(4, 2, '#2c2f31', n + 6, 2), 30, 0, 0, 0))
    s.put('cord', art('kgkgk', {'k': black, 'g': '#4a4f52'})); s.put('coil', art('k\ng', {'k': black, 'g': '#4a4f52'})); s.put('rest', flat(4, 1, '#c4c7bd', n + 7, 2))
    e = [part(s, (2, 0, 3), (14, 5, 13), 'flank', north='face', south='rear', up='lid', down=None), *[part(s, (x, 5, 6), (x + 3, 7, 10), 'cup', up='cup_top', down=None) for x in (3, 10)],
         part(s, (6, 6, 7), (10, 7, 9), 'grip', east=None, west=None, up='grip_top', down='grip_top'), part(s, (7, 5, 7.5), (9, 5.5, 8.5), 'rest', down=None),
         part(s, (11, 5, 10), (12, 5.5, 12), ('cord', 0, 0), north=None, up='coil', down=None), part(s, (6, 5, 11), (11, 5.5, 12), 'cord', east=None, up='cord', down=None)]
    return s, {stage: e for stage in range(4)}


# ------------------------------------------------------------------------------------------------ paper and books
@piece('page', 0, 1, 2, 3)
def page():
    """Torn out of a book along its left edge; the corner at the foot of the right one lifts."""
    s = Sheet('block/literary_props/page', 16)
    sheet = art("""
        ppppppppPp
        .piiipppPp
        ppppppppPp
        piiipiiipP
        .pppppppPp
        piiiiipiPp
        ppppPppppp
        .iipiiiipp
        ppppppPppp
        piiiipippe
        .ppppppPee
        ppppppPeEE""", {'p': '#e2d8bb', 'P': '#d6cba9', 'i': '#716d74', 'e': '#cbbf9b', 'E': '#b9ac86'})
    s.put('page', sheet); s.put('edge', flat(12, 1, '#b5a988', 84431, 2)); s.put('under', flat(3, 3, '#c3b78f', 84432, 2))
    e = [part(s, (3, 0, 2), (13, .25, 11), 'edge', west=None, up='page', down=None), part(s, (3, 0, 11), (10, .25, 14), 'edge', north=None, west=None, up=('page', 0, 9), down=None),
         part(s, (10, 0, 11), (13, .25, 14), 'edge', west=None, up=('page', 7, 9), down='under', spin=turned('z', 22.5, 10, .25, 12.5))]
    return s, {stage: e for stage in range(4)}


@piece('ledger', 0, 1, 2)
def ledger():
    """Whoever stands before it has the spine at the left hand and the title the right way up; a strap holds it shut on the right."""
    s = Sheet('block/literary_props/ledger', 64); n = 84440; looks = {}
    s.put('pages', art('ppppqppppp\nqqqqqqqPqq', {'p': '#cfc3a1', 'q': '#b9ad8c', 'P': '#a0957a'}))
    for k, (cover, corner, strap) in enumerate((('#7b4c34', '#4a2d20', '#3a241b'), ('#47553f', '#7a5a3a', '#5a3f2a'), ('#6a3330', '#41211f', '#321a18'))):
        top = lit(flat(12, 12, cover, n + k, 3), 16, 10, -12, -20); line(top, 2, 1, 2, 10, tone(cover, -22)); line(top, 3, 1, 3, 10, tone(cover, 12))
        put_all(top, corner, (10, 0), (11, 0), (11, 1), (11, 10), (10, 11), (11, 11)); over(top, 'PPPPPP\nPiiiiP\nPPPPPP', {'P': '#d3c7a4', 'i': '#6b604a'}, 4, 1)
        line(top, 7, 5, 11, 5, tone(strap, 18)); line(top, 7, 6, 11, 6, strap); put_all(top, BRASS_L, (6, 5), (7, 5)); put_all(top, BRASS_D, (6, 6), (7, 6)); s.put(f'top_{k}', top)
        s.put(f'edge_{k}', flat(12, 1, tone(cover, -8), n + 10 + k, 3)); s.put(f'low_{k}', flat(12, 1, tone(cover, -18), n + 20 + k, 3)); s.put(f'inside_{k}', flat(12, 12, tone(cover, -30), n + 30 + k, 2))
        spine = lit(flat(12, 4, cover, n + 40 + k, 3), 14, 0, 0, -18)
        for x in (1, 3, 8, 10):
            line(spine, x, 0, x, 3, tone(cover, 20 if x in (1, 10) else -24))
        s.put(f'spine_{k}', line(spine, 4, 1, 7, 2, '#c8b88f')); s.put(f'strap_{k}', art('Ss\nSs', {'S': tone(strap, 18), 's': strap})); looks[k] = None

    def bound(k):
        edge, low, inside, spine, strap = (f'{name}_{k}' for name in ('edge', 'low', 'inside', 'spine', 'strap'))
        return [part(s, (2, 0, 2), (14, 1, 14), low, east=(spine, 0, 3), up=inside, down=None), part(s, (3, 1, 3), (13, 3, 13), 'pages', east=None, up=None, down=None),
                part(s, (13, 1, 2), (14, 3, 14), None, east=(spine, 0, 1), west=inside, north=(spine, 0, 1), south=(spine, 0, 1)), part(s, (2, 3, 2), (14, 4, 14), edge, east=(spine, 0, 0), up=f'!top_{k}', down=inside),
                part(s, (2, 1, 7), (3, 3, 9), None, west=strap, north=strap, south=strap)]
    return s, {k: bound(k) for k in looks}


# ------------------------------------------------------------------------------------------------ the grasshopper jar
@piece('jar', 0, 1, 2, 3)
def jar():
    """
    Glass is drawn as its edges and a glint, since the block's layer knows no half clear pixel. Its fireflies drift between two and seven pixels up
    (client/FireflyJar) and are mostly looked down at, so the grass and the two grasshoppers keep to the bottom and the lid is no wider than the neck.
    """
    s = Sheet('block/literary_props/jar', 32); n = 84460; ink = {'e': '#8fae9f', 'E': '#b5cfc0', 'd': '#6f9082', 'w': '#dcebe0'}
    # The glass is two boxes laid across one another: each has a pane to the front and back, and at its sides only what shows beyond the other. An upright edge is
    # drawn on one side of a corner only, and the shoulder only where the light catches it.
    s.put('pane', art('\n'.join(('EEEEEE', '.w....', '.w....', '......', '......', '......', '......', '......', 'eeeeed')), ink))
    s.put('corner', art('\n'.join(['E......e'] + ['e......d'] * 7 + ['d......d']), ink)); s.put('rims', art('\n'.join(['E......E'] + ['........'] * 7 + ['e......d']), ink)); s.put('inner', art('\n'.join(['dddddd'] + ['......'] * 7 + ['dddddd']), {'d': '#5d7c6f'}))
    s.put('shoulder', art("""
        .EE.....
        E.......
        E.......
        ........
        ........
        .......e
        .......e
        .....ee.""", ink))
    s.put('lid', over(flat(6, 2, '#7a7a58', n, 0), """
        llllll
        l.d.d.""", {'l': '#a3a27c', 'd': '#5c5d42'})); s.put('lid_top', over(lit(flat(6, 6, '#77775a', n + 1, 2), 20, 12, -14, -20), """
        ......
        ..k...
        ....k.
        .k....
        ...k..
        ......""", {'k': '#25271c'})); s.put('lid_under', flat(6, 6, '#55563f', n + 2, 2))
    litter = speck(flat(8, 8, '#6d7a41', n + 3, 4), n + 4, ['#8b8a4b', '#54632f'], .3)  # From glass to glass, the corners cut like the jar's.
    for at in ((0, 0), (7, 0), (0, 7), (7, 7)):
        litter.putpixel(at, (0, 0, 0, 0))
    s.put('litter', litter)
    s.put('blades', art("""
        .g....g.
        .g.g..g.
        gg.ggg.g""", {'g': '#4d5f35'}))
    hopper = {'a': '#8f9c4a', 'B': '#dfe67e', 'b': '#b7ca50', 'h': '#90a83a', 'l': '#75852f'}
    s.put('climbs', art("""
        a..h.
        Bbbhl
        .l.l.""", hopper)); s.put('sits', art("""
        .h..a
        lhbbB
        .l.l.""", hopper))
    glass = [part(s, (5, 0, 4), (11, 9, 12), 'corner', only=('north', 'south', 'east', 'west'), north='pane', south='pane'), part(s, (4, 0, 5), (12, 9, 11), 'rims', only=('north', 'south', 'east', 'west'), east='pane', west='pane'),
             *[part(s, (5, 0, z), (11, 9, z), None, **{face: 'inner'}) for z, face in ((4, 'south'), (12, 'north'))], *[part(s, (x, 0, 5), (x, 9, 11), None, **{face: 'inner'}) for x, face in ((4, 'east'), (12, 'west'))]]
    e = glass + round_(s, 5, 5, 11, 11, 9, 11, 'lid', 'lid_top', 'lid_under') + [
        part(s, (4, 1, 4), (12, 1, 12), None, up='litter'), part(s, (4, 9, 4), (12, 9, 12), 'shoulder'),
        part(s, (4, 1, 8), (12, 4, 8), None, north='blades', south='blades', spin=turned('y', 45, 8, 0, 8)), part(s, (5, 1, 5.5), (10, 4, 5.5), None, north='climbs', south='climbs'), part(s, (6, 1, 10.5), (11, 4, 10.5), None, north='sits', south='sits')]
    return s, {stage: e for stage in range(4)}


# ------------------------------------------------------------------------------------------------ the hard hat
@piece('hard_hat', 0, 1, 2, 3)
def hard_hat():
    """Upright at 0 and, scuffed, at 3; turned over on its crown at 1 and 2, the band and webbing to be seen that hold it on a head."""
    s = Sheet('block/literary_props/hard_hat', 48); n = 84480; yellow, light, dark = '#e4b22c', '#f7d768', '#b4861b'
    shell = lit(flat(8, 3, yellow, n, 3), 18, 8, -14, -24); s.put('shell', shell); s.put('badge', over(shell.copy(), '........\n...ww...\n........', {'w': '#efe9d6'}))
    s.put('scuffed', over(shell.copy(), '........\n.ss..s..\n..s.....', {'s': '#8f6f2e'})); s.put('dome', lit(flat(8, 8, yellow, n + 1, 3), 16, 12, -10, -14)); s.put('crown', flat(6, 1, tone(yellow, 10), n + 2, 3)); s.put('crown_top', lit(flat(6, 6, tone(yellow, 14), n + 3, 3), 14, 10, -10, -12))
    s.put('ridge', flat(8, 1, light, n + 4, 2)); s.put('ridge_top', art('\n'.join(['Ll'] * 8), {'L': '#fde694', 'l': light})); s.put('peak', lit(flat(8, 3, yellow, n + 5, 3), 18, 10, -10, 0)); s.put('lip', flat(8, 1, dark, n + 6, 3))
    # Turned over, the shell opens upward: a bright rim, the ridge running down over it at the front and back.
    bowl = lit(flat(8, 3, yellow, n + 7, 3), 22, 8, -12, -24); worn = over(bowl.copy(), '........\n.s....s.\n.....ss.', {'s': '#8f6f2e'})
    for name, im in (('bowl', bowl), ('worn', worn)):
        s.put(name, im); s.put(name + '_ridge', line(line(im.copy(), 3, 0, 3, 2, '#fde694'), 4, 0, 4, 2, light))
    s.put('lining', line(lit(flat(8, 3, '#8a6a1c', n + 8, 2), 10, 0, 0, -26), 0, 1, 7, 1, '#a9a89e')); s.put('deep', flat(6, 6, '#5f4814', n + 9, 2)); s.put('rim', lit(flat(8, 8, tone(yellow, 20), n + 10, 3), 10, 8, -8, -8))
    s.put('webbing', art("""
        G....g
        .G..g.
        ..Gg..
        ..gG..
        .g..G.
        g....G""", {'G': '#a9a89e', 'g': '#85847b'})); s.put('strap', art('kkbkk', {'k': '#33332f', 'b': '#b3b6b2'})); s.put('strap_down', art('k\nb\nk\nk', {'k': '#33332f', 'b': '#b3b6b2'}))

    def upright(face, side):
        shell = round_(s, 4, 5, 12, 13, 0, 3, side, 'dome'); shell[0]['faces']['north'] = part(s, (5, 0, 5), (11, 3, 13), None, north=(face, 1, 0))['faces']['north']
        return shell + [part(s, (5, 3, 6), (11, 4, 12), 'crown', up='crown_top', down=None), part(s, (7, 4, 6), (9, 5, 12), 'ridge', up='ridge_top', down=None),
                        part(s, (7, 3, 5), (9, 4, 6), 'ridge', south=None, up='ridge_top', down=None), part(s, (7, 3, 12), (9, 4, 13), 'ridge', north=None, up='ridge_top', down=None),
                        part(s, (4, 0, 4), (12, 1, 6), 'lip', south=None, up=('peak', 0, 1), down='peak'), part(s, (5, 0, 3), (11, 1, 4), 'lip', south=None, up=('peak', 1, 0), down='peak')]

    def turned_over(bowl):
        walls = [part(s, (5, 1, z), (11, 4, z + 1), bowl, up=('rim', 1, z - 5), down='lip', **{out: (bowl + '_ridge', 1, 0), back: 'lining'}) for z, out, back in ((5, 'north', 'south'), (12, 'south', 'north'))]
        walls += [part(s, (x, 1, 6), (x + 1, 4, 12), bowl, up=('rim', x - 4, 1), down=('rim', x - 4, 1), **{out: (bowl, 1, 0), back: 'lining'}) for x, out, back in ((4, 'west', 'east'), (11, 'east', 'west'))]
        return [part(s, (5, 0, 6), (11, 1, 12), 'crown', up='deep', down=None), part(s, (5, 2.5, 6), (11, 2.5, 12), None, up='webbing', down='webbing'), *walls,
                part(s, (4, 3, 4), (12, 4, 5), 'lip', up=('peak', 0, 1), down='peak'), part(s, (5, 3, 3), (11, 4, 4), 'lip', south=None, up=('peak', 1, 0), down='peak')]
    # The chin strap has fallen out over the edge.
    strap = [part(s, (10.75, 2.5, 9), (11, 4, 10), 'strap_down', east=None, up=None, down=None), part(s, (10.75, 4, 9), (12.25, 4.25, 10), 'strap', down=None), part(s, (12, .25, 9), (12.25, 4, 10), 'strap_down', up=None, down=None), part(s, (12, 0, 9), (13, .25, 13), 'strap', up='strap_down', down=None)]
    return s, {0: upright('badge', 'shell'), 1: turned_over('bowl'), 2: turned_over('worn') + strap, 3: upright('scuffed', 'scuffed')}


# ------------------------------------------------------------------------------------------------ the scene camera of older worlds
@piece('camera', 0)
def camera():
    s = Sheet('block/literary_props/camera', 48); n = 84500; olive, dark = '#7b8271', '#474c43'
    s.put('foot', flat(8, 1, dark, n, 2)); s.put('foot_top', lit(flat(8, 8, '#5b6156', n + 1, 2), 12, 8, -8, -10)); s.put('post', art('Gg\nGg', {'G': '#8d9388', 'g': '#5b6156'}))
    s.put('side', over(lit(flat(8, 6, olive, n + 2, 3), 18, 8, -8, -20), """
        ........
        .kkk..c.
        .kkk....
        .kkk..r.
        ........
        ........""", {'k': '#2b2f2a', 'c': '#c9cabb', 'r': '#a4392f'})); s.put('far', over(lit(flat(8, 6, olive, n + 3, 3), 18, 8, -8, -20), """
        ........
        ..dddd..
        ..dccd..
        ..dccd..
        ..dddd..
        ........""", {'d': dark, 'c': '#9aa08f'}))
    s.put('front', lit(flat(6, 6, olive, n + 4, 3), 18, 8, -8, -20)); s.put('back', over(lit(flat(6, 6, olive, n + 5, 3), 18, 8, -8, -20), """
        ......
        .kkkk.
        .kggk.
        .kkkk.
        ......
        ......""", {'k': '#2b2f2a', 'g': '#5d7d84'})); s.put('top', lit(flat(6, 8, tone(olive, 14), n + 6, 3), 10, 8, -8, -8))
    s.put('lens', art("""
        dGGd
        Gnkg
        Gkkg
        dggd""", {'d': dark, 'G': '#6b7067', 'g': '#363a34', 'n': '#8fb4cc', 'k': '#14222c'})); s.put('barrel', lit(flat(4, 4, '#33372f', n + 7, 2), 22, 0, 0, 0)); s.put('hood', flat(4, 1, dark, n + 8, 2)); s.put('hood_top', lit(flat(4, 3, '#5b6156', n + 11, 2), 12, 0, 0, 0))
    s.put('finder', lit(flat(6, 2, dark, n + 9, 2), 20, 0, 0, 0)); s.put('finder_top', lit(flat(3, 6, '#5b6156', n + 10, 2), 12, 0, -8, 0)); s.put('eye', art('GGg\ngkg', {'G': '#6b7067', 'g': dark, 'k': '#14222c'}))
    s.put('crank', art('ck', {'c': '#c9cabb', 'k': '#5b6156'}))
    e = [part(s, (4, 0, 4), (12, 1, 12), 'foot', up='foot_top', down=None), part(s, (7, 1, 7), (9, 3, 9), 'post', up=None, down=None), part(s, (5, 3, 4), (11, 9, 12), None, north='front', south='back', west='side', east='far', up='top', down='top'),
         part(s, (6, 4, 2), (10, 8, 4), 'barrel', north='lens', south=None), part(s, (6, 8, 1), (10, 9, 4), 'hood', south=None, up='hood_top', down='hood_top'), part(s, (6, 9, 5), (9, 11, 11), 'finder', north='eye', south='eye', up='finder_top', down=None), part(s, (3, 6, 8), (5, 7, 9), 'crank', east=None)]
    return s, {0: e}


# ------------------------------------------------------------------------------------------------ the paneling
def paneling():
    """A framed field to every block: stiles at its sides that run on into the next block's, the field raised in the middle, and above and below it the moldings of the
    wainscot in the confession room, at the same heights (tools/draw_vignette_interiors.py, wainscot())."""
    oak = '#4b3d31'; im = grained(16, 16, oak, 8431, step=4)
    for x, k in ((2, -15), (3, -6), (12, -6), (13, 7)):
        line(im, x, 3, x, 11, tone(oak, k))
    for x, k in ((4, 8), (11, -10)):
        line(im, x, 4, x, 10, tone(oak, k))
    for y, k in ((3, -8), (11, 3)):
        line(im, 3, y, 12, y, tone(oak, k))
    line(im, 4, 4, 11, 4, tone(oak, 11)); line(im, 4, 10, 11, 10, tone(oak, -12))
    for y, k in ((0, 11), (1, 0), (2, -14), (12, -14), (13, 11), (14, 0), (15, -4)):
        line(im, 0, y, 15, y, tone(oak, k))
    return im


# ------------------------------------------------------------------------------------------------ writing them
def everything():
    pictures, data = {'block/literary_dark_panel': paneling()}, {'blockstates/literary_dark_panel.json': {'variants': {'': {'model': 'the_oldest_house:block/literary_dark_panel'}}},
        'models/block/literary_dark_panel.json': {'parent': 'minecraft:block/cube_all', 'textures': {'all': 'the_oldest_house:block/literary_dark_panel'}}}
    for kind, (stages, draw) in PIECES.items():
        s, looks = draw(); assert tuple(sorted(looks)) == stages, (kind, sorted(looks))
        pictures[s.name] = s.image()
        for stage, e in looks.items():
            data[f'models/block/literary_{kind}_{stage}.json'] = model(s, e, 's', occlusion=False)
    return pictures, data


if __name__ == '__main__':
    finish(__doc__, 'literary_props', *everything(), "the oldest stories' props")

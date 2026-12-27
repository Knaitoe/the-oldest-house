"""The family's car at night, the window and the wheel of the car in the lay-by, and the household's camp on the last landing (0.4.847).

These are twenty-three kinds of the one block that furnishes the rooms on the great staircase (leak_prop). Each had been a few boxes in
the game's own wool, concrete and iron with the whole picture squeezed onto every side, so that a cup was a cube of concrete and a spoon
a splinter of iron, both drawn many times finer than the wall behind them. Here each is drawn for itself, a pixel of the picture to a
pixel of the model, in the place and about the size and colors it had.

The car: the seat with its bolsters, its head rest on two posts and the worn patch at its edge; the belt, fastened across an empty seat;
the handbrake let down and pulled up; the passenger's windscreen misted over, and with the patch a sleeve has cleared; the road map, folded
open; the driver's window that a sleeping head has misted, clear where it leaned; the steering wheel. The camp: four enamel cups and five spoons (the four, and the one that
was in a coat), apart and counted; the lamp, out and burning low; the last candle, whole, and cut in half with the other half shut in the
tin; three tins and the lids they ate from; the morning's list on a bag; the line with its socks; Bell's coat on the seat by the wall;
the blanket roll; and the one segment of the orange that Ruth kept back.

    python3 tools/draw_staircase_road_and_camp.py            writes the pictures, the models and the record of them
    python3 tools/draw_staircase_road_and_camp.py --check    says whether what is there is what this draws
"""
import math
from PIL import Image
from draw_cold_room_art import shade
from draw_household_car import one
from redrawn import Sheet, art, finish, flat, model, part, tone

F = 'block/staircase_road/'


class Things:
    """Pieces that share a sheet. A box is given a picture for each side it shows; the same picture goes on the sheet once."""
    def __init__(self, name, size):
        self.sheet, self.keys, self.kinds, self.clear = Sheet(F + name, size), {}, {}, set()

    def key(self, im):
        k = (im.size, im.tobytes())
        if k not in self.keys:
            self.keys[k] = f'{len(self.keys):03d}'
            self.sheet.put(self.keys[k], im)
        return self.keys[k]

    def box(self, kind, lo, hi, all_=None, spin=None, glow=None, **faces):
        """A side is a picture of its own size, or a way to draw one of any size; `all_` is for every side but the underside, which must be named."""
        wide = {'north': (0, 1), 'south': (0, 1), 'east': (2, 1), 'west': (2, 1), 'up': (0, 2), 'down': (0, 2)}; out = {}
        for f, (a, b) in wide.items():
            look = faces.get(f, all_ if f != 'down' else None)
            if look is None:
                continue
            w, h = (math.ceil(round(hi[i] - lo[i], 4)) for i in (a, b))
            if w and h:
                out[f] = self.key(look(w, h) if callable(look) else look)
        self.kinds.setdefault(kind, []).append((lo, hi, out, spin, glow))

    def models(self):
        """glow: how brightly the box shines by itself, whatever light falls on it."""
        out = {}
        for kind, boxes in self.kinds.items():
            parts = []
            for lo, hi, faces, spin, glow in boxes:
                e = part(self.sheet, lo, hi, spin=spin, **faces)
                if glow is not None:
                    e['shade'] = False
                    for face in e['faces'].values():
                        face['neoforge_data'] = {'block_light': glow, 'sky_light': 0}
                parts.append(e)
            # What one looks through half and half says so itself: every other thing of leak_prop is there or not (its layer is the block's, in the code).
            out[kind] = model(self.sheet, parts, particle=True, occlusion=False, render='translucent' if kind in self.clear else None)
        return out


def turn(axis, angle, *at):
    return {'angle': angle, 'axis': axis, 'origin': list(at)}


def put(im, color, *spots):
    for x, y in spots:
        im.putpixel((x, y), shade(color, 0))
    return im


def stuff(mid, light=None, dark=None, spread=1):
    """A way to draw a side of any size in one material: the edge the light falls on, the edge it does not reach, and one color between."""
    def look(w, h):
        im = flat(w, h, mid, w * 97 + h * 13 + int(mid[1:], 16), spread)
        if light and h > 1:
            put(im, light, *((x, 0) for x in range(w)))
        if dark and h > 2:
            put(im, dark, *((x, h - 1) for x in range(w)))
        return im
    return look


# ------------------------------------------------------------------------------------------------ the car
CLOTH, CLOTH_L, CLOTH_D, PIPE = '#474f56', '#566067', '#3c444a', '#78848b'
WORN = '#69727a'
BLACK, BLACK_L, BLACK_D = '#25272c', '#34373e', '#1b1c20'
STEEL, STEEL_L, STEEL_D = '#8b9499', '#bcc5c9', '#5c656b'
RED, RED_L = '#b92f2c', '#dc4d44'


def ribbed(w, h):
    """The cloth of a seat's middle, sewn in four upright ribs that run on from the back over the cushion."""
    im = flat(w, h, CLOTH, 41 + h, 1)
    for x in range(0, w, 2):
        put(im, CLOTH_L, *((x, y) for y in range(h)))
    return im


def edged(side, w, h):
    """A bolster with a line of piping down one side: 0 is the left as looked at, 1 the right."""
    im = flat(w, h, CLOTH, w * 7 + h, 1)
    return put(im, PIPE, *((side * (w - 1), y) for y in range(h)))


def car_seat(t):
    k, cloth, plain, dark, steel = 'car_seat', stuff(CLOTH, CLOTH_L, CLOTH_D), stuff(CLOTH, CLOTH_L), stuff(BLACK, BLACK_L, BLACK_D), stuff(STEEL, STEEL_L, STEEL_D)
    for x in (3, 12):
        t.box(k, [x, 0, 3], [x + 1, 1, 14], steel)
    t.box(k, [2, 1, 3], [14, 3, 13], dark, up=None)
    t.box(k, [14, 1, 8], [15, 3, 10], stuff(BLACK_L, STEEL_D))
    # The cushion: its middle is seven pixels up, where one sits; the bolsters on either side are one more, and carry the belt.
    top = ribbed(8, 9); put(top, WORN, (0, 0), (1, 0), (2, 0), (0, 1), (1, 1), (0, 2))
    t.box(k, [4, 3, 3], [12, 7, 12], up=top, north=ribbed(8, 4))
    t.box(k, [4, 3, 2], [12, 6, 3], up=ribbed(8, 1), north=cloth)
    for x in (1, 12):
        t.box(k, [x, 3, 3], [x + 3, 8, 14], cloth, up=edged(x == 1, 3, 11), north=plain)
        t.box(k, [x, 3, 2], [x + 3, 7, 3], cloth)
    # The back leans by a pixel halfway up.
    t.box(k, [4, 3, 12], [12, 12, 14], north=ribbed(8, 9), up=stuff(CLOTH_L), south=stuff(BLACK, BLACK_L, BLACK_D))
    pocket = stuff(BLACK, BLACK_L)(8, 8); put(pocket, BLACK_L, *((x, 3) for x in range(1, 7))); put(pocket, BLACK_D, *((x, 4) for x in range(1, 7)), *((x, y) for x in (0, 7) for y in range(3, 8)))
    t.box(k, [4, 12, 13], [12, 20, 15], plain, north=ribbed(8, 8), south=pocket, down=stuff(BLACK_D))
    for x in (1, 12):
        t.box(k, [x, 8, 11], [x + 3, 12, 14], plain, north=edged(x == 12, 3, 4))
        t.box(k, [x, 12, 12], [x + 3, 18, 15], plain, north=edged(x == 12, 3, 6), down=stuff(CLOTH_D))
    # The head rest on its two posts.
    for x in (6, 9):
        t.box(k, [x, 20, 13], [x + 1, 22, 14], stuff(STEEL), up=None)
    t.box(k, [5, 22, 12], [11, 25, 15], dark, down=stuff(BLACK_D))
    for x in (4, 11):
        t.box(k, [x, 22, 12], [x + 1, 24, 14], dark, down=stuff(BLACK_D))


STRAP, STRAP_L, STRAP_D = '#202227', '#3b3f47', '#17181b'


def belt(t):
    """Over the driver's seat, whose cushion begins sixteen pixels farther down: from the shoulder across to the buckle, and over the lap."""
    k, dark = 'belt', stuff(BLACK, BLACK_L, BLACK_D)

    def slanting(rows, first):
        """The strap across the seat's back: three pixels of it to a row, each row one farther out than the one below."""
        im = Image.new('RGBA', (10, rows), (0, 0, 0, 0))
        for y in range(rows):
            put(im, STRAP, *((7 - first - y + i, y) for i in range(3)))
        return im
    for lo, hi, im in (([3, -4, 11.75], [13, 2, 11.75], slanting(6, 0)), ([3, -6, 10.75], [13, -4, 10.75], slanting(2, 6))):
        t.box(k, lo, hi, north=im, south=im.transpose(Image.Transpose.FLIP_LEFT_RIGHT))
    t.box(k, [9, -4, 10.75], [12, -4, 11.75], up=stuff(STRAP), down=stuff(STRAP_D))
    t.box(k, [3, 1, 11], [6, 2, 12], stuff(BLACK_L), down=stuff(BLACK_D))
    lap = flat(7, 2, STRAP, 3, 0); put(lap, STRAP_L, *((x, 0) for x in range(7)))
    t.box(k, [4, -8, 9], [11, -7.5, 11], stuff(STRAP), up=lap, down=stuff(STRAP_D))
    t.box(k, [3, -8, 9], [4, -7.5, 11], stuff(STEEL, STEEL_L))
    t.box(k, [11, -8, 9], [13, -6, 11], dark, up=art("RR\nKK", {'R': RED_L, 'K': BLACK_L}), north=art("RR\nKK", {'R': RED, 'K': BLACK}))


def handbrake(t):
    dark = stuff(BLACK, BLACK_L, BLACK_D)
    top = stuff('#33363c')(4, 8); put(top, BLACK_D, *((x, y) for x in (1, 2) for y in range(1, 7)))
    ring = art("""LlLlL
                  kbkbk""", {'L': '#4a4e56', 'l': BLACK_L, 'k': BLACK, 'b': BLACK_D})
    over = art("""LL
                  kk
                  LL
                  kk
                  LL""", {'L': '#4a4e56', 'k': BLACK_L})
    for k, spin in (('handbrake_down', None), ('handbrake_up', turn('x', -45, 8, 3, 5.5))):
        t.box(k, [6, 0, 4], [10, 2, 12], stuff('#33363c', '#454950', BLACK), up=top)
        t.box(k, [7, 2, 4.5], [9, 3, 7], stuff(BLACK_D, BLACK_L))
        t.box(k, [7.5, 2.5, 6], [8.5, 3.5, 9], stuff(STEEL, STEEL_L), spin=spin)
        t.box(k, [7, 2, 8], [9, 4, 13], dark, east=ring, west=ring, up=over, down=stuff(BLACK_D), spin=spin)
        t.box(k, [7.5, 2.5, 13], [8.5, 3.5, 13.5], stuff(STEEL_L), spin=spin)


# Mist on glass, from the thinnest to the thickest: one color, and only how much of it lies there differs. A drop that has run down is brighter.
MIST = {'1': ('#b7c4cd', 70), '2': ('#b7c4cd', 105), '3': ('#bac7cf', 140), '4': ('#bfcbd2', 170), 'o': ('#dce6ea', 170)}


def misted(pane, rows, left, top):
    """The pane of a window with mist on it. The window's own frame stays; its few pale strokes are gone, for they are what a clear pane shows."""
    im = pane.copy(); rows = rows.split()
    for y in range(im.height):
        for x in range(im.width):
            c = rows[y - top][x - left] if 0 <= y - top < len(rows) and 0 <= x - left < len(rows[0]) else None
            if c is not None:
                im.putpixel((x, y), shade(*MIST[c][:1], 0, MIST[c][1]) if c in MIST else (0, 0, 0, 0))
    return im


def windscreen(t):
    """The passenger's third of the car's windscreen (SCREEN_RIGHT of draw_household_car.py), from within: the mist closes in from the corners and
    thins out toward the middle of the car, where the air comes up. Drops have run down it. Then a sleeve has gone over it once."""
    fogged = """
        122333333444444
        112223333334444
        111222220333444
        011122220233344
        011022220223334
        001022220222034
        001012222022033
        001012222022o33
        001101222022233
        011101222o22233
        011101222223334
        111201222233344
        11222o223333444
        122222333334444"""
    wiped = """
        122333333444444
        112223333334444
        112233333333444
        012310000133344
        013100000013334
        021000000001334
        020000000001333
        021000000011233
        013100000111333
        012321111203334
        111230333303334
        112221222232344
        12222o233313444
        2223333333o4444"""
    (lo, hi, faces), = drawn = one('screen_right'); assert len(drawn) == 1 and lo[2] == hi[2]
    for k, rows in (('windscreen_fogged', fogged), ('windscreen_wiped', wiped)):
        im = misted(faces['south'], rows, 0, 1); t.clear.add(k)
        t.box(k, lo, hi, south=im, north=im.transpose(Image.Transpose.FLIP_LEFT_RIGHT))


def road_map(t):
    sheet = art("""PGGPPPPYPPPP
                   GGGPPPYPPBBP
                   GGPPPPYPBBBP
                   PPPPTTYPPBPP
                   RRRRTTRRPPPP
                   PPPPPYPPRRRR
                   PPPGPYPPPPPG
                   PPGGPPYPPPGG
                   PPPPPPYPPPPG""", {'P': '#e9e4d2', 'G': '#a8c088', 'Y': '#dcb03c', 'R': '#c2403a', 'B': '#6aa3cb', 'T': '#a5968c'})
    for x in range(12):
        for y in range(9):
            c = sheet.getpixel((x, y)); sheet.putpixel((x, y), shade(c, {3: -26, 4: 6, 7: -26, 8: 6}.get(x, 0) - (8 if 4 <= x < 8 else 0)))
    t.box('road_map', [2, 0, 3], [14, .5, 12], stuff('#cfc9b4'), up=sheet, down=stuff('#d9d3bf'))


def bell_window(t):
    """The driver's window (GLASS_LEFT of draw_household_car.py) misted by the breath of whoever slept against it: the glass is clear where a
    head has leaned, and a shoulder under it."""
    rows = """
        112233333334444
        112222333333444
        011222111123344
        011221000012334
        011210000001334
        001210000001333
        001210000001233
        001210000001233
        001221000012233
        011222100122333
        011222100122333
        112211000122234
        112210000000134
        122100000000013"""
    t.clear.add('bell_window')
    for lo, hi, faces in one('glass_left'):
        if lo[0] == hi[0]:
            west = misted(faces['west'], rows, 0, 0); faces = {'west': west, 'east': west.transpose(Image.Transpose.FLIP_LEFT_RIGHT)}
        t.box('bell_window', lo, hi, **faces)


def car_wheel(t):
    k, rim, light, low = 'car_wheel', stuff('#2b2d33'), stuff('#42454d'), stuff(BLACK_D)
    gray = stuff('#3a3d44', '#50545c', BLACK)
    a, b = 8 - 5 * math.tan(math.pi / 8), 8 + 5 * math.tan(math.pi / 8)
    for lo, hi in (([a, 12, 6], [b, 13, 7]), ([a, 3, 6], [b, 4, 7]), ([3, a, 6], [4, b, 7]), ([12, a, 6], [13, b, 7])):
        t.box(k, lo, hi, rim, up=light, down=low)
    off = 4.5 * math.sqrt(.5)
    for sx, sy in ((-1, 1), (1, 1), (-1, -1), (1, -1)):
        x, y = 8 + sx * off, 8 + sy * off
        t.box(k, [x - 2, y - .5, 6.05], [x + 2, y + .5, 6.95], rim, up=light, down=low, east=None, west=None, spin=turn('z', -45 * sx * sy, x, y, 6.5))
    for lo, hi in (([4, 7, 6.25], [6, 9, 6.75]), ([10, 7, 6.25], [12, 9, 6.75]), ([7, 4, 6.25], [9, 6, 6.75])):
        t.box(k, lo, hi, gray, down=low)
    pad = art("""LLLL
                 LhhL
                 LhhL
                 kkkk""", {'L': '#50545c', 'h': '#3a3d44', 'k': BLACK})
    t.box(k, [6, 6, 6], [10, 10, 7], gray, north=pad, down=low)
    # The column behind the hub, and the two stalks on it.
    t.box(k, [7, 0, 7], [9, 9, 9], stuff(BLACK, BLACK_L, BLACK_D))
    for x in (4, 9):
        t.box(k, [x, 10, 7.5], [x + 3, 10.5, 8], light, down=low)
    t.box(k, [7, 9, 7], [9, 11, 8.5], stuff(BLACK, BLACK_L, BLACK_D))


# ------------------------------------------------------------------------------------------------ the camp
RIM = '#27314a'
ENAMEL = {'white': ('#e2e5e1', '#f0f2ef', '#c3c9c7'), 'blue': ('#2f86bd', '#4a9fd2', '#246a98'), 'red': ('#a83330', '#c44a44', '#832727')}


def cup(t, k, x, y, z, color, hand, worn=False):
    """An enamel cup three pixels wide and three high on a narrower foot, white within, its rim and its handle dark: `hand` is the side of the handle."""
    mid, light, dark = ENAMEL[color]
    wall = art("""LLL
                  mmm
                  ddd""", {'L': light, 'm': mid, 'd': dark})
    if worn:
        put(wall, '#7f878b', (0, 1))
    inner, rim, y0 = stuff('#aab2b3', '#c9cfce'), stuff(RIM), y + .5
    end = wall.crop((2, 0, 3, 3))
    t.box(k, [x, y0, z], [x + 3, y + 3, z + .5], north=wall, south=inner, east=end, west=end, up=rim)
    t.box(k, [x, y0, z + 2.5], [x + 3, y + 3, z + 3], south=wall, north=inner, east=end, west=end, up=rim)
    t.box(k, [x, y0, z + .5], [x + .5, y + 3, z + 2.5], west=wall.crop((1, 0, 3, 3)), east=inner, up=rim)
    t.box(k, [x + 2.5, y0, z + .5], [x + 3, y + 3, z + 2.5], east=wall.crop((1, 0, 3, 3)), west=inner, up=rim)
    t.box(k, [x + .5, y, z + .5], [x + 2.5, y + 1, z + 2.5], stuff(dark), up=stuff('#8f9799'))
    dx, dz = {'east': (1, 0), 'west': (-1, 0), 'south': (0, 1), 'north': (0, -1)}[hand]

    def loop(near, far, low, high):
        """A bit of the handle, from so far out of the cup to so far."""
        lo, hi = [0, y + low, 0], [0, y + high, 0]
        for i, d, at in ((0, dx, x), (2, dz, z)):
            lo[i], hi[i] = (at + 1.25, at + 1.75) if not d else sorted((at + 1.5 + d * (1.5 + near), at + 1.5 + d * (1.5 + far)))
        t.box(k, lo, hi, rim, down=rim)
    loop(0, 1, 2, 2.5); loop(0, 1, .5, 1); loop(.5, 1, 1, 2)


def cups(t):
    cup(t, 'camp_cups', 2, 0, 3, 'white', 'east'); cup(t, 'camp_cups', 9, 0, 4, 'blue', 'north')
    cup(t, 'camp_cups', 3, 0, 9, 'red', 'south'); cup(t, 'camp_cups', 10, 0, 10, 'white', 'west', True)
    for i, (color, hand) in enumerate((('white', 'east'), ('white', 'south'), ('blue', 'east'), ('red', 'south'))):
        cup(t, 'camp_cups_counted', 5, i * 3, 5, color, hand, i == 1)


SPOON, BRASS = ('#d9dee0', '#7e878c'), ('#cdb47e', '#776440')


def spoon(t, k, x, y, z, bowl, metal=SPOON, angle=0):
    """Six pixels long with its middle at x, z; `bowl` is the side its bowl points to, before it is turned by `angle`."""
    light, dark = metal; side = stuff(light); spin = turn('y', angle, x, y, z) if angle else None
    for wide, a, b, up in ((.35, -3, -2.6, side), (.6, -2.6, -.6, stuff(dark)), (.35, -.6, 0, side), (.25, 0, 3, side)):
        if bowl in ('south', 'east'):
            a, b = -b, -a
        lo, hi = ([x - wide, y, z + a], [x + wide, y + .4, z + b]) if bowl in ('north', 'south') else ([x + a, y, z - wide], [x + b, y + .4, z + wide])
        t.box(k, lo, hi, side, up=up, spin=spin)


def spoons(t):
    """Four that match and the one that was in a coat: strewn about, and then the four laid in a row with the odd one across them."""
    for x, z, bowl, angle in ((3, 7, 'north', 0), (6.5, 7, 'north', -22.5), (9, 8, 'south', -22.5), (11, 10, 'south', 0)):
        spoon(t, 'camp_spoons', x, 0, z, bowl, SPOON, angle)
    spoon(t, 'camp_spoons', 5, 0, 12, 'west', BRASS)
    for i in range(4):
        spoon(t, 'camp_spoons_counted', 5.6 + i * 1.6, 0, 9, 'north')
    spoon(t, 'camp_spoons_counted', 8, .4, 10.75, 'west', BRASS)


# ---- the lamp
ZINC, ZINC_L, ZINC_D, ZINC_S = '#8f9ba0', '#b7c1c4', '#6f7a80', '#59636a'


def lamp(t):
    """A hurricane lamp: the tank, the burner in its collar, a glass that is its edges and a glint, the hood, and the wire one carries it by."""
    zinc, side = stuff(ZINC, ZINC_L, ZINC_D), stuff(ZINC, None, ZINC_D)
    dark = art("""e...
                  e.g.
                  e.g.
                  e...""", {'e': '#a9bfc8', 'g': '#d8e6ea'})
    # Burning low: the flame fills the foot of the glass, and the top of it only glows.
    lit = art("""aooa
                 oyyo
                 yYYy
                 yYYy""", {'a': '#a9602a', 'o': '#e08e34', 'y': '#ffc558', 'Y': '#ffedb0'})
    for k, glow in (('camp_lamp', None), ('camp_lamp_lit', 15)):
        t.box(k, [5, 0, 6], [11, 2, 10], zinc); t.box(k, [6, 0, 5], [10, 2, 6], zinc); t.box(k, [6, 0, 10], [10, 2, 11], zinc)
        t.box(k, [6, 2, 6], [10, 3, 10], stuff('#a8884c', '#c9ab6a'))
        t.box(k, [6, 3, 6], [10, 7, 10], lit if glow else dark, up=None, glow=glow)
        if not glow:
            t.box(k, [7.5, 3, 7.5], [8.5, 5, 8.5], stuff('#2b2b2e', '#d9d0b8'))
        t.box(k, [6, 7, 6], [10, 8, 10], stuff(ZINC, ZINC_L), down=stuff('#ffb84a' if glow else ZINC_S)); t.box(k, [7, 8, 7], [9, 9, 9], stuff(ZINC_D, ZINC))
        for x in (5, 10.5):
            t.box(k, [x, 2, 7.75], [x + .5, 9.5, 8.25], stuff(ZINC_S))
        t.box(k, [5, 9.5, 7.75], [11, 10, 8.25], stuff(ZINC_S, ZINC), down=stuff(ZINC_S))


# ---- the candle, the knife and the tin
WAX, WAX_L, WAX_D = '#e6dcc0', '#f6f0dc', '#c9bc98'
BOARD, BOARD_L, BOARD_D = '#8a6238', '#a57a4a', '#694826'


def candle(t):
    top = art("""LLLLLLLL
                 mmmmdmmm
                 mdmmmmmm
                 ddddddmd""", {'L': BOARD_L, 'm': BOARD, 'd': BOARD_D})
    for k, high in (('camp_candle', 5.5), ('camp_candle_cut', 2.5)):
        t.box(k, [4, 0, 6], [12, .5, 10], stuff(BOARD_D), up=top)
        side = stuff(WAX, WAX_L, WAX_D)
        t.box(k, [5, .5, 7.5], [7, high, 9.5], side, up=art("Ll\nlw", {'L': WAX_L, 'l': WAX_L, 'w': WAX}))
        t.box(k, [5.75, high, 8.25], [6.25, high + .5, 8.75], stuff('#1d1b1a'))
        # The knife lies before it: four pixels of blade and a handle of dark wood. Once it has cut, there is wax on its tip.
        t.box(k, [5, .5, 6], [9, .75, 7], stuff('#9aa3a7'), up=art("dLLL", {'d': '#7e878c' if high > 3 else WAX, 'L': '#d3d9db'}))
        t.box(k, [9, .5, 6], [12, 1, 7], stuff('#4a3323'), up=art("kbk", {'k': '#4a3323', 'b': '#6b4c34'}))
    k = 'camp_candle'
    t.box(k, [4.5, .5, 8], [5, 3, 9], stuff(WAX_D, WAX)); t.box(k, [7, .5, 7.5], [7.5, 1.5, 8.5], stuff(WAX_D, WAX))
    k = 'camp_candle_cut'
    t.box(k, [2, 0, 2], [5, 2, 5], art("""BBB
                                         bbb""", {'B': '#4d7a63', 'b': '#3c6350'}), up=None)
    t.box(k, [2, 2, 2], [5, 3, 5], stuff(ZINC, ZINC_L), up=art("""LLL
                                                                   LdL
                                                                   LLm""", {'L': ZINC_L, 'm': ZINC, 'd': ZINC_D}))


# ---- the tins and their lids
BANDS = {'tomato': ('#a33a2e', '#c25a44'), 'peas': ('#4f7d46', '#6b9a5c'), 'peach': ('#c98a35', '#e0a850')}
LABEL = '#e9dcba'


def tin(t, x, z, high, band):
    """A round tin four pixels across, its paper band between two rims of bare metal, open, with a little left at the bottom."""
    k, (mid, light) = 'camp_tins', BANDS[band]
    rows = [ZINC_L] + ([light] if high > 3 else []) + [mid] * (high - 3 + (high == 3)) + [ZINC]
    narrow = Image.new('RGBA', (1, high))
    for y, c in enumerate(rows):
        put(narrow, c, (0, y))
    wide = narrow.resize((2, high), 0); front = put(wide.copy(), LABEL, (0, 2), (1, 2)) if high > 3 else wide
    inner, rim = stuff(ZINC_S, ZINC), stuff(ZINC_L)
    t.box(k, [x + 1, 0, z], [x + 3, high, z + 1], north=front, south=inner, east=narrow, west=narrow, up=rim)
    t.box(k, [x + 1, 0, z + 3], [x + 3, high, z + 4], south=front, north=inner, east=narrow, west=narrow, up=rim)
    t.box(k, [x, 0, z + 1], [x + 1, high, z + 3], west=front, east=inner, north=narrow, south=narrow, up=rim)
    t.box(k, [x + 3, 0, z + 1], [x + 4, high, z + 3], east=front, west=inner, north=narrow, south=narrow, up=rim)
    t.box(k, [x + 1, 0, z + 1], [x + 3, 1, z + 3], up=stuff(tone(mid, -30)))


def tins(t):
    """Three tins and three lids: one hangs on yet, and two lie on the stone, which is what they ate from."""
    tin(t, 2, 3, 3, 'tomato'); tin(t, 9, 9, 5, 'peas'); tin(t, 3, 9, 5, 'peach')
    # The low one's lid is bent up, its edge as the opener left it.
    jag = art("""LL.L
                 LLLL
                 .mm.""", {'L': ZINC_L, 'm': ZINC})
    t.box('camp_tins', [2, 3, 6.75], [6, 6, 6.75], north=jag, south=jag.transpose(Image.Transpose.FLIP_LEFT_RIGHT), spin=turn('x', 45, 4, 3, 6.75))
    lid = art(""".LL.
                 LmsL
                 LssL
                 .LL.""", {'L': ZINC_L, 'm': ZINC, 's': '#b98a4a'}); edge = stuff(ZINC)
    for x, z in ((5.5, 5.5), (9, 3)):
        for x0, z0, x1, z1 in ((1, 0, 3, 4), (0, 1, 1, 3), (3, 1, 4, 3)):
            t.box('camp_tins', [x + x0, 0, z + z0], [x + x1, .4, z + z1], edge, up=lid.crop((x0, z0, x1, z1)))


# ---- the list on a bag
CANVAS, CANVAS_L, CANVAS_D, CANVAS_S = '#72492a', '#8a5c38', '#5a3920', '#452a18'
LEATHER, LEATHER_L = '#35241a', '#4f3827'
PAPER, PAPER_L, INK = '#ddd6c1', '#efeada', '#8a868a'


def camp_list(t):
    k, sack = 'camp_list', stuff(CANVAS, CANVAS_L, CANVAS_D)
    t.box(k, [2, 0, 4], [14, 5, 13], sack)
    lid = stuff(CANVAS_L)(10, 7); put(lid, LEATHER, *((x, y) for x in (1, 8) for y in range(7)))
    t.box(k, [3, 5, 5], [13, 6, 12], stuff(CANVAS_L, None, CANVAS), up=lid)
    # The flap comes over the front, held by two straps.
    flap = stuff(CANVAS_L, '#9c6c45', CANVAS)(10, 4)
    put(flap, LEATHER, *((x, y) for x in (1, 8) for y in range(4))); put(flap, STEEL_L, (1, 2), (8, 2))
    over = stuff('#9c6c45')(10, 2); put(over, LEATHER_L, (1, 0), (1, 1), (8, 0), (8, 1))
    t.box(k, [3, 2, 3], [13, 6, 5], stuff(CANVAS, CANVAS_L), north=flap, up=over, down=stuff(CANVAS_S), south=None)
    t.box(k, [2, 0, 3], [14, 2, 4], sack)
    paper = art("""PPPPPPPP
                   PiPiiiPP
                   PPPPPPPP
                   PiPiiiiP
                   PPPPPPPP
                   PiPiiPPP""", {'P': PAPER_L, 'i': INK}).transpose(Image.Transpose.ROTATE_180)
    t.box(k, [4, 6, 6], [12, 6.1, 12], stuff(PAPER), up=paper)
    pencil = turn('y', 22.5, 6.5, 6.1, 8)
    t.box(k, [6.25, 6.1, 7], [6.75, 6.4, 10], stuff('#b98a2c', '#dcae48'), spin=pencil); t.box(k, [6.25, 6.1, 6.25], [6.75, 6.4, 7], stuff('#2e2a28'), spin=pencil)


# ---- the line and what dries on it
ROPE, ROPE_D = '#cbbd98', '#a3946e'


def camp_line(t):
    k, rope, mirrored = 'camp_line', flat(16, 1, ROPE, 9, 0), Image.Transpose.FLIP_LEFT_RIGHT
    put(rope, ROPE_D, *((x, 0) for x in range(1, 16, 4)))
    t.box(k, [0, 13, 7.75], [16, 13.5, 8.25], north=rope, south=rope, up=rope, down=stuff(ROPE_D))
    for x, (mid, light, dark, toe) in ((2, ('#6b7278', '#868d93', '#545a60', '#8f969c')), (10, ('#7a4c2b', '#946240', '#5e3820', '#c2a06a'))):
        leg = art("""LL
                     dd
                     mm""", {'L': light, 'm': mid, 'd': dark})
        foot = art("""mmm.
                      tmmt""", {'m': mid, 't': toe})
        t.box(k, [x, 10, 7.75], [x + 2, 13, 8.25], north=leg, south=leg, east=stuff(mid, light), west=stuff(mid, light))
        t.box(k, [x, 9, 7.75], [x + 3, 10, 8.25], stuff(mid), north=foot.crop((0, 0, 3, 1)), south=foot.crop((0, 0, 3, 1)))
        t.box(k, [x, 8, 7.75], [x + 4, 9, 8.25], stuff(mid), south=foot.crop((0, 1, 4, 2)), north=foot.crop((0, 1, 4, 2)).transpose(mirrored), east=stuff(toe), down=stuff(dark))
        t.box(k, [x + .5, 12, 7.5], [x + 1.5, 13.25, 8.5], stuff('#b99463', '#d2b080'), down=stuff('#8d6c42'))


# ---- the coat on the seat by the wall
STONE, STONE_L, STONE_D, JOINT = '#77777a', '#909093', '#626265', '#4c4c50'
COAT, COAT_L, COAT_D, COAT_S = '#7a4c2b', '#95643f', '#603a21', '#472a18'
LINING = '#b79a63'


def camp_coat(t):
    """Bell's coat, spread buttons up over a seat of two courses of stone: its collar to the wall, a sleeve down either side, its hem over the front."""
    k, cloth, low = 'camp_coat', stuff(COAT, COAT_L), stuff(COAT_S)

    def blocks(w):
        im = stuff(STONE, STONE_L, STONE_D)(w, 7)
        put(im, JOINT, *((x, 3) for x in range(w)), *((w // 2, y) for y in range(4, 7)), *((x, y) for x in (w // 4, w - w // 4) for y in range(3)))
        return put(im, STONE_L, *((x, 4) for x in range(w) if x != w // 2))
    t.box(k, [2, 0, 4], [14, 7, 13], north=blocks(12), south=blocks(12), east=blocks(9), west=blocks(9), up=stuff(STONE_L))
    # As one stands before it: the hem is the nearest row, and its left half is laid over its right.
    top = art("""mmmlsmmm
                 mmmlsbmm
                 dddlsddd
                 mmmlsmmm
                 mmmlsbmm
                 mmmlsmmm
                 mmmlsmmm
                 mmmlsbmm
                 mmmlsmmm""", {'m': COAT, 'l': COAT_L, 's': COAT_S, 'd': COAT_D, 'b': '#d9c48e'})
    t.box(k, [4, 7, 3], [12, 7.5, 12], stuff(COAT_D), up=top)
    hem = art("""mmmlsmmm
                 mmmlsmmm
                 mdmlsmmm
                 ddddsddd""", {'m': COAT, 'l': COAT_L, 's': COAT_S, 'd': COAT_D}).transpose(Image.Transpose.FLIP_LEFT_RIGHT)
    t.box(k, [4, 3, 3], [12, 7, 4], north=hem, east=stuff(COAT_D), west=stuff(COAT_D), down=low)
    # The collar, turned down, and the lining in the neck.
    t.box(k, [5, 7.5, 10], [7, 8, 13], stuff(COAT_L), up=stuff(COAT_L)); t.box(k, [9, 7.5, 10], [11, 8, 13], stuff(COAT_L), up=stuff(COAT_L))
    t.box(k, [7, 7.5, 12], [9, 8, 13], stuff(COAT_L)); t.box(k, [7, 7.5, 11], [9, 7.6, 12], up=stuff(LINING))
    cuff = stuff(COAT, COAT_L)(3, 5); put(cuff, COAT_S, *((x, 3) for x in range(3)))
    for x, out in ((2, 1), (12, 14)):
        t.box(k, [x, 7, 8], [x + 2, 8, 11], cloth, up=stuff(COAT))
        t.box(k, [out, 3, 8], [out + 1, 8, 11], cuff.crop((0, 0, 1, 5)), east=cuff, west=cuff, up=stuff(COAT), down=stuff(LINING))


# ---- the blanket roll
WOOL, WOOL_L, WOOL_D = '#a12b27', '#bd433b', '#82201f'


def camp_roll(t):
    """Rolled tight, the turns of it showing at its ends, with two straps round it."""
    k, wool, mirrored = 'camp_roll', stuff(WOOL, WOOL_L, WOOL_D), Image.Transpose.FLIP_LEFT_RIGHT

    def striped(w, h):
        return put(wool(w, h), '#d3bf95', *((x, y) for x in (1, 10) for y in range(h)))
    spiral = art(""".dddd.
                    LLLLLd
                    LdddLd
                    LdLdLd
                    LdLLLd
                    .dddd.""", {'d': '#6c1919', 'L': '#ad3630'})
    for z0, z1, y0, y1 in ((5, 9, 0, 6), (4, 5, 1, 5), (9, 10, 1, 5)):
        end = spiral.crop((z0 - 4, 6 - y1, z1 - 4, 6 - y0)); other = spiral.transpose(mirrored).crop((10 - z1, 6 - y1, 10 - z0, 6 - y0))
        t.box(k, [2, y0, z0], [14, y1, z1], striped, west=end, east=other)
    strap = stuff(BLACK, BLACK_L)
    for x in (4, 11):
        t.box(k, [x, 0, 4.8], [x + 1, 6.2, 9.2], strap)
        t.box(k, [x, .8, 3.9], [x + 1, 5.2, 4.8], strap, down=stuff(BLACK_D)); t.box(k, [x, .8, 9.2], [x + 1, 5.2, 10.1], strap, down=stuff(BLACK_D))
        t.box(k, [x - .5, 2, 3.8], [x + 1.5, 4, 4], stuff(STEEL, STEEL_L), down=stuff(STEEL_D))


def camp_kept(t):
    """What Ruth kept back for Jonah: a segment of the orange, on its side."""
    t.box('camp_kept', [7, 0, 7.5], [9, .2, 8.5], stuff('#e08a2c'), up=stuff('#f0a040'))
    t.box('camp_kept', [7.5, 0, 7], [8.5, .2, 7.5], stuff('#e08a2c'), up=stuff('#f0a040'))
    t.box('camp_kept', [7, 0, 8.5], [9, .2, 9], stuff('#f4e2bc'))


SHEETS = (('car', 64, (car_seat, belt, handbrake)), ('glass', 48, (windscreen, bell_window)), ('road', 32, (road_map, car_wheel)),
          ('table', 32, (cups, spoons)), ('lamp', 32, (lamp, candle)), ('stores', 48, (tins, camp_list, camp_line)), ('bedding', 48, (camp_coat, camp_roll, camp_kept)))


def pictures_and_models():
    sheets = []
    for name, size, pieces in SHEETS:
        t = Things(name, size); sheets.append(t)
        for piece in pieces:
            piece(t)
    pictures, data = {}, {}
    for t in sheets:
        data.update({f'models/block/leak/{kind}.json': m for kind, m in t.models().items()})
        pictures[t.sheet.name] = t.sheet.image()
    return pictures, data


if __name__ == '__main__':
    finish(__doc__, 'staircase_road', *pictures_and_models(), "the family's car, the lay-by's window and wheel, and the camp on the last landing")

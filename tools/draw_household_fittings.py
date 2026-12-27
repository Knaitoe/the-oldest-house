#!/usr/bin/env python3
"""What stands and hangs in the household's rooms off the great staircase (0.4.848, docs/STAIRCASE_ROOMS_0_4_848.md).

Behind the doors in the staircase's wall lie rooms of a family, Ruth, Jonah, Mara and Bell, and in each of them a reader does a small chore. The things a
hand takes up there have pictures of their own; around them the counters were still rows of the game's planks, the stove was its furnace, and nothing hung on
the walls. Here are the pieces those rooms are furnished with, one block, household_fitting, a kind to each (labyrinth/HouseholdFittingBlock.java names them):

  the kitchen     floor units under one wooden worktop, painted a pale blue-green long ago: two doors, three drawers, the one under the sink with a curtain
                  before it, and the plain back half of a deep counter; a white gas cooker; a cream larder two blocks high; three shelves, with plates and
                  cups, with jars, with books; the tins for tea, sugar and flour; a scrubbed table
  the front room  a tiled fireplace with dead coals in its grate, and lit; the coal scuttle; two framed pictures and a sampler
  upstairs        a walnut wardrobe two blocks high, pegs with a raincoat, a scarf and an umbrella, a wicker bin for the linen, an aspidistra on its stand,
                  a glass that somebody has knocked over
  the hatch       the painted casing round the serving hatch, in three pieces; it is hung in the upper row of blocks and stands on the sill in the lower

A piece is drawn as it stands facing north, its back at the wall. A pixel of a picture is a pixel of the model throughout, and what stands side by side goes
on into its neighbor: the worktop, a shelf's board and the head of the casing have no edge where two pieces meet. Run with --check to compare without writing.
"""
import random
from PIL import Image
from draw_cold_room_art import rgb
from fittings import FACING_Y, Family, put
from redrawn import FACES, NS, art, part, size_of, tone

F = Family('household_fitting', 'household_fittings', 'HouseholdFittingBlock.java', 'Household Fitting')
SIDES = ('north', 'south', 'east', 'west')


# ------------------------------------------------------------------------------------------------ strokes
def plain(w, h, c):
    return Image.new('RGBA', (w, h), (*rgb(c)[:3], 255))


def fill(im, x0, y0, x1, y1, c):
    """A field of one color, both ends counted."""
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            put(im, x, y, c)
    return im


def ring(im, x0, y0, x1, y1, lit, dark):
    """The edges of a field: lit along the top and the left, dark along the right and the foot. The other way round it lies sunk."""
    fill(im, x0, y1, x1, y1, dark); fill(im, x1, y0, x1, y1, dark); fill(im, x0, y0, x1, y0, lit); fill(im, x0, y0, x0, y1 - 1, lit)
    return im


def over(im, rows, ink, x=0, y=0):
    """A picture written out in letters laid on another; where it has no color the one below stays."""
    top = art(rows, ink); im.paste(top, (x, y), top)
    return im


def timber(w, h, base, seed, along='x', lively=1, lifts=None, runs_on=False):
    """Planed wood. Every fiber has a tone of its own, and a stretch or two of it lies a shade off that. With `runs_on` the two pixels at either end are left
    in the fiber's own tone, so that the same wood goes on in the next piece; `lifts` gives the fibers' tones where several pictures must share them."""
    rnd = random.Random(seed); im = Image.new('RGBA', (w, h)); far, wide = (w, h) if along == 'x' else (h, w); lo, hi = (2, far - 2) if runs_on else (0, far)
    for v in range(wide):
        own = lifts[v] if lifts else rnd.choice((-5, -2, 0, 0, 2, 5)) * lively; row = [own] * far
        for _ in range(max(1, far // 8)):
            n = rnd.randint(3, 6); at = rnd.randint(lo, max(lo, hi - n)); step = rnd.choice((-6, -4, 4, 6)) * lively
            for u in range(at, min(at + n, hi)):
                row[u] = own + step
        for u in range(far):
            put(im, *((u, v) if along == 'x' else (v, u)), tone(base, round(row[u])))
    return im


def on(key, left, top):
    """A patch laid out over the whole of a thing: its first pixel lies at the point (left, top) for whoever looks at that side, and a box takes the part of
    it that it covers. From above, left and top are x and z as on the map; with a ! before the name they are the greatest x and z, and the picture is the
    right way up for somebody who stands before the thing."""
    return key, left, top, 'on'


class Bench:
    """A sheet, what is painted on it, and the boxes that show it. No face may be larger than its patch: a pixel here is a pixel there."""
    def __init__(self, name, size):
        self.name, self.sheet = name, F.sheet(name, size)

    def paint(self, key, im, ink=None):
        self.sheet.put(key, art(im, ink) if ink else im)

    def box(self, x0, y0, z0, x1, y1, z1, all_=None, only=None, spin=None, glow=0, **faces):
        """`spin` is an axis, an angle and the point it is turned about; `glow` the light a face shines with by itself."""
        lo, hi, specs = (x0, y0, z0), (x1, y1, z1), {}
        for f in only or FACES:
            spec = faces.get(f, all_)
            if spec is None:
                continue
            key, dx, dy, *laid = spec if isinstance(spec, tuple) else (spec, 0, 0); w, h = size_of(lo, hi, f)
            if laid:
                turned = key.startswith('!')
                dx = {'north': dx - x1, 'south': x0 - dx, 'west': z0 - dx, 'east': dx - z1, 'up': dx - x1 if turned else x0 - dx, 'down': x0 - dx}[f]
                dy = {'up': dy - z1 if turned else z0 - dy, 'down': dy - z1}.get(f, dy - y1)
            pw, ph = self.sheet.pictures[key.lstrip('!')].size
            assert min(w, h) <= 0 or dx >= 0 and dy >= 0 and dx + w <= pw and dy + h <= ph, (self.name, key, f, (dx, dy, w, h), 'is not on its patch', (pw, ph), (lo, hi))
            specs[f] = (key, dx, dy)
        e = part(self.sheet, lo, hi, only=tuple(specs) or ('up',), spin=spin and {'origin': list(spin[2]), 'axis': spin[0], 'angle': spin[1]}, **specs)
        if glow:
            e['shade'] = False
            for f in e['faces'].values():
                f['neoforge_data'] = {'block_light': glow, 'sky_light': 0}
        return e

    def kind(self, name, boxes):
        """`boxes` is a function that gives them, so that everything has been painted by the time the first is laid."""
        F.pieces[name] = lambda: (self.name, boxes())


# How far each row of a round thing n pixels across is drawn in.
ROUND = {3: (0, 0, 0), 4: (1, 0, 0, 1), 5: (1, 0, 0, 0, 1), 6: (1, 0, 0, 0, 0, 1), 7: (2, 1, 0, 0, 0, 1, 2), 8: (2, 1, 0, 0, 0, 0, 1, 2), 9: (3, 1, 1, 0, 0, 0, 1, 1, 3), 10: (3, 1, 1, 0, 0, 0, 0, 1, 1, 3)}

STEEL = {'h': '#e9eef0', 'l': '#c3ccd1', 'w': '#9da8af', 'd': '#77838b', 'k': '#525d65'}
BRASS = {'g': '#f0d584', 'b': '#c59b3f', 'd': '#8b6726'}
IRON = {'h': '#6b6864', 'l': '#4a4744', 'w': '#34322f', 'd': '#211f1d'}


# ------------------------------------------------------------------------------------------------ the floor units and their worktop
K = Bench('kitchen', 128)
# Blue-green gloss paint of long ago, and what it shows where it has come off: the wood.
PAINT, BARE, WORKTOP, KNOB = '#b0ccc1', '#b99a70', '#a97c4c', '#c7965c'
COAT = {'L': tone(PAINT, 26), 'p': PAINT, 'i': tone(PAINT, -8), 'h': tone(PAINT, 14), 's': tone(PAINT, -28), 'd': tone(PAINT, -48), 'k': tone(PAINT, -36), 'w': BARE}
# Two boards to a block, each fiber the same tone in every unit: a joint in the middle and one at the back.
FIBERS = (16, 5, 0, -3, 2, 0, -4, -20, 3, 0, 4, -2, 0, 3, -3, -20)


def worktops():
    for n in range(4):
        # The first is the counter's back half; the others lie over the front units and have a worn, lighter edge toward the room.
        K.paint(f'top_{n}', timber(16, 16, WORKTOP, 11 + n, lifts=(0, *FIBERS[1:]) if n == 0 else FIBERS, runs_on=True))
    K.paint('top_edge', timber(16, 2, WORKTOP, 15, lifts=(10, -18), runs_on=True)); K.paint('top_end', timber(16, 2, tone(WORKTOP, -6), 16, lifts=(8, -16)))
    K.paint('under', plain(16, 16, '#3b322a'))


worktops()
K.paint('kick', timber(16, 2, '#4c4740', 21, lifts=(-14, 0), runs_on=True)); K.paint('kick_end', plain(16, 2, '#4c4740'))
# The side of a unit: one painted board, a brush's breadth darker toward the floor.
side = plain(16, 12, PAINT); fill(side, 0, 0, 15, 0, COAT['s']); fill(side, 0, 11, 15, 11, COAT['s'])
K.paint('unit_side', side); K.paint('carcass', plain(16, 12, COAT['s']))
K.paint('door_left', """
    kkkkkkk
    LLLLLLs
    Lppppps
    Lppppps
    Lpdddps
    Lpdihps
    Lpdihps
    Lpdihps
    Lpdihps
    Lphhhps
    Lpppwps
    sssssss""", COAT)
K.paint('door_right', """
    kkkkkkk
    LLLLLLs
    Lppppps
    Lppppps
    Lpdddps
    Lpdihps
    Lpdihps
    Lpdihps
    Lpdihps
    Lphhhps
    Lppppps
    sssssss""", COAT)
K.paint('door_edge', 'k\nL\np\np\np\np\np\np\np\np\np\ns', COAT)
K.paint('drawer_top', """
    kkkkkkkkkkkkkk
    Lpppppppppppps
    Lpppppppppppps
    ssssssssssssss""", COAT)
K.paint('drawer', """
    LLLLLLLLLLLLLs
    Lpppppppppppps
    Lpppppppppppps
    ssssssssssssss""", COAT)
K.paint('drawer_low', """
    LLLLLLLLLLLLLs
    Lpppppppppppps
    Lppwpppppppppd
    ssssssssssssss""", COAT)
K.paint('drawer_edge', 'L\np\np\ns', COAT); K.paint('front_edge', plain(14, 1, COAT['s']))
wood = {'h': tone(KNOB, 34), 'l': tone(KNOB, 12), 'w': tone(KNOB, -10), 'd': tone(KNOB, -44)}
K.paint('knob', 'hl\nwd', wood); K.paint('knob_side', 'l\nd', wood); K.paint('knob_top', 'hl', wood)


def knob(x, y, z=0):
    return K.box(x, y, z, x + 2, y + 2, z + 1, 'knob_side', south=None, north='knob', up='knob_top', down=('knob', 0, 1))


def unit(top, front=2):
    """What every floor unit has: a board set back at the foot, the painted case and the worktop over the whole block."""
    return [K.box(0, 0, front + 1, 16, 2, 16, only=('north', 'east', 'west'), north='kick', east='kick_end', west='kick_end'),
            K.box(0, 2, front, 16, 14, 16, only=('north', 'east', 'west', 'down'), north='carcass', east='unit_side', west='unit_side', down='under'),
            K.box(0, 14, 0, 16, 16, 16, only=('north', 'east', 'west', 'up'), north='top_edge', east='top_end', west='top_end', up=top), K.box(0, 14, 0, 16, 16, 2, only=('down',), down='under')]


K.kind('base_doors', lambda: [unit('top_1'), K.box(8, 2, 1, 15, 14, 2, 'door_edge', south=None, up=None, north='door_left', down='front_edge'),
                              K.box(1, 2, 1, 8, 14, 2, 'door_edge', south=None, up=None, north='door_right', down='front_edge'), knob(9, 10), knob(5, 10)])
K.kind('base_drawers', lambda: [unit('top_2'), *(K.box(1, y, 1, 15, y + 4, 2, 'drawer_edge', south=None, up=None, north=name, down='front_edge') for y, name in ((10, 'drawer_top'), (6, 'drawer'), (2, 'drawer_low'))),
                                *(knob(7, y) for y in (11, 7, 3))])

# Under the sink a curtain hides the pipes: a red check washed pale, gathered in folds two pixels wide.
CHECK = {'c': '#efe5cf', 'C': '#dccfb4', 'm': '#d79a88', 'M': '#bd7f6e', 'r': '#b95f52', 'R': '#9c4c42'}
curtain = Image.new('RGBA', (12, 11))
for y in range(11):
    for x in range(12):
        near = x // 2 % 2 == 0; thread = 'cmr'[(y // 2 % 2) + (0 if near else 1)]
        put(curtain, x, y, tone(CHECK[thread], (6 if x % 4 == 0 else 0) if near else -22 if x % 4 == 2 else -12))
fill(curtain, 0, 0, 11, 0, CHECK['M'])
K.paint('curtain', curtain); K.paint('curtain_side', plain(2, 11, CHECK['M'])); K.paint('curtain_foot', plain(12, 2, CHECK['R']))
frame = plain(16, 12, PAINT); fill(frame, 0, 0, 15, 0, COAT['k']); fill(frame, 0, 1, 0, 11, COAT['L']); fill(frame, 14, 2, 14, 10, COAT['L']); fill(frame, 1, 2, 1, 11, COAT['s']); fill(frame, 15, 1, 15, 11, COAT['s']); fill(frame, 0, 11, 15, 11, COAT['s'])
fill(frame, 2, 1, 13, 1, COAT['s'])
K.paint('sink_frame', frame); K.paint('frame_side', plain(2, 12, COAT['d']))


def under_sink():
    front = on('sink_frame', 16, 14)
    out = [unit('top_3', 3), K.box(0, 12, 1, 16, 14, 3, only=('north', 'east', 'west', 'down'), north=front, east='frame_side', west='frame_side', down='under'),
           K.box(14, 2, 1, 16, 12, 3, only=('north', 'east', 'west', 'down'), north=front, east=('unit_side', 0, 2), west='frame_side', down='frame_side'),
           K.box(0, 2, 1, 2, 12, 3, only=('north', 'east', 'west', 'down'), north=front, west=('unit_side', 0, 2), east='frame_side', down='frame_side')]
    for i in range(6):
        near = i % 2 == 0; x1 = 14 - 2 * i
        out.append(K.box(x1 - 2, 1, 1.5 if near else 2.25, x1, 12, 3, only=('north', 'east', 'west', 'down') if near else ('north', 'down'), north=on('curtain', 14, 12), east='curtain_side', west='curtain_side', down='curtain_foot'))
    return out


K.kind('base_sink', under_sink)

# The back half of a counter two blocks deep.
back = plain(16, 12, PAINT)
for x in (3, 7, 11, 15):
    fill(back, x, 0, x, 11, COAT['s'])
K.paint('boarded', back); K.paint('upstand', timber(16, 2, WORKTOP, 17, lifts=(14, -10), runs_on=True)); K.paint('upstand_top', timber(16, 2, WORKTOP, 18, lifts=(6, 18), runs_on=True)); K.paint('upstand_end', timber(2, 2, WORKTOP, 19, lifts=(4, -14)))
K.kind('base_back', lambda: [K.box(0, 0, 0, 16, 2, 16, only=SIDES[:1] + SIDES[2:], north='kick', east='kick_end', west='kick_end'),
                             K.box(0, 2, 0, 16, 14, 16, only=('north', 'east', 'west'), north='boarded', east='unit_side', west='unit_side'),
                             K.box(0, 14, 0, 16, 16, 16, only=('north', 'east', 'west', 'up'), north='top_edge', east='top_end', west='top_end', up='top_0'),
                             K.box(0, 16, 14, 16, 18, 16, only=('north', 'east', 'west', 'up'), north='upstand', east='upstand_end', west='upstand_end', up='!upstand_top')])


# ------------------------------------------------------------------------------------------------ the cooker
ENAMEL = {'h': '#fbf9f2', 'w': '#ebe8de', 'v': '#dcd8cc', 'd': '#c3bfb1', 'l': '#a29d8f', 'k': '#6f6b61', 'x': '#1f2226', 'y': '#2c3036', 'z': '#59616a', 'b': '#b79468'}
K.paint('cook_front', """
    hhhhhhhhhhhhhhhd
    hwwwwwwwwwwwwwwd
    hwwwwwwwwwwwwwwd
    hwwwwwwwwwwwwwwd
    llllllllllllllll
    dhhhhhhhhhhhhhdd
    dhwwwwwwwwwwwwdd
    dhwllllllllllwdd
    dhwlxxxxxzyxhwdd
    dhwlxxxxzyxxhwdd
    dhwwhhhhhhhhhwdd
    dddddddddddddddl""", ENAMEL)
K.paint('cook_side', ring(plain(15, 12, ENAMEL['w']), 0, 0, 14, 11, ENAMEL['h'], ENAMEL['d'])); K.paint('cook_foot', plain(14, 2, IRON['d']))
K.paint('hob_edge', 'h' * 15 + 'v', ENAMEL)
K.paint('hob', """
    hhhhhhhhhhhhhhhh
    hwwwwwwwwwwwwwwd
    hwlllllwwlllllwd
    hwldddvwwldddvwd
    hwldddvwwldddvwd
    hwldddvwwldddvwd
    hwvvvvvwwvvvvvwd
    hwwwwwwwwwwwwwwd
    hwlllllwwlllllwd
    hwldddvwwldddvwd
    hwldddvwwldddvwd
    hwldddvwwldddbwd
    hwvvvvvwwvvvbbwd
    hwwwwwwwwwwwwwwd
    vddddddddddddddd""", ENAMEL)
K.paint('splash', """
    hhhhhhhhhhhhhhhd
    hwwwwwwwwwwwwwwd
    hwwwwwwwwwwwwwwd
    hwwwwwwwwwwwwwwd
    ddddddddddddddll""", ENAMEL)
K.paint('splash_top', 'v' * 16, ENAMEL); K.paint('splash_side', 'h\nw\nw\nw\nd', ENAMEL)
K.paint('bar', plain(16, 1, '#4f4b47')); K.paint('hob_bar', plain(2, 5, '#4f4b47')); K.paint('bar_side', plain(16, 1, IRON['w'])); K.paint('burner_top', 'hll\nlww\nlwd', {'h': '#c9ccca', 'l': '#a3a7a6', 'w': '#838786', 'd': '#6a6d6c'})
K.paint('dial', 'lw\nwd', {'l': '#57544f', 'w': '#2f2d2b', 'd': '#1f1d1c'}); K.paint('dial_mark', 'cw\nwd', {'c': '#f3efe2', 'w': '#2f2d2b', 'd': '#1f1d1c'}); K.paint('rail', 'h' * 5 + 'l' * 7, STEEL); K.paint('rail_side', 'd' * 12, STEEL)
CLOTH = {'w': '#f2efe6', 'v': '#dcd8cb', 'b': '#5b7fa6', 'B': '#4a6b90'}
K.paint('towel', """
    wwwv
    wwwv
    bbbB
    wwwv
    wwwv
    bbbB""", CLOTH)
K.paint('towel_side', 'v\nv\nB\nv\nv\nB', CLOTH)


def cooker():
    """Four burners under one iron grate. Its bars end at y 16, where a kettle's ring stands."""
    out = [K.box(1, 0, 4, 15, 2, 16, only=('north', 'east', 'west'), north='cook_foot', east='cook_foot', west='cook_foot'),
           K.box(0, 2, 2, 16, 13, 16, only=('north', 'east', 'west', 'down'), north=on('cook_front', 16, 14), east=on('cook_side', 16, 14), west=on('cook_side', 1, 14), down='under'),
           K.box(0, 13, 1, 16, 14, 16, only=('north', 'east', 'west', 'up', 'down'), north='hob_edge', east=on('cook_side', 16, 14), west=on('cook_side', 1, 14), up=on('!hob', 16, 16), down='under'),
           K.box(0, 14, 15, 16, 19, 16, only=('north', 'east', 'west', 'up'), north='splash', east='splash_side', west='splash_side', up='splash_top')]
    out += [K.box(x, 10, 1, x + 2, 12, 2, 'dial', south=None, north='dial_mark') for x in (12, 9, 5, 2)]
    out += [K.box(2, 8, 0, 14, 9, 1, 'rail', down='rail_side'), K.box(3, 8, 1, 4, 9, 2, 'rail_side', south=None, north=None), K.box(12, 8, 1, 13, 9, 2, 'rail_side', south=None, north=None),
            K.box(9, 9, -.5, 13, 9.5, 1.5, 'towel', only=('up', 'east', 'west', 'north', 'south')), K.box(9, 4, -.5, 13, 9, 0, 'towel_side', north=('towel', 0, 1), south=None, up=None, down='towel'),
            K.box(9, 5, 1, 13, 9, 1.5, 'towel_side', north=None, south=None, up=None, down='towel')]
    out += [K.box(1, 15, z, 15, 16, z + 1, 'bar_side', up='bar', down=None) for z in (2, 8, 13)]
    for z0, z1 in ((3, 8), (9, 13)):
        out += [K.box(x0, 15, z0, x1, 16, z1, 'bar_side', only=('east', 'west', 'up'), up='hob_bar') for x0, x1 in ((1, 2), (7, 9), (14, 15))]
    out += [K.box(x, 14, z, x + 1, 15, z + 1, 'bar_side', only=SIDES) for x in (1, 14) for z in (2, 8, 13)] + [K.box(7, 14, z, 9, 15, z + 1, 'bar_side', only=SIDES) for z in (2, 13)]
    return out + [K.box(x, 14, z, x + 3, 15, z + 3, 'bar_side', up='burner_top', down=None) for x in (3, 10) for z in (4, 9.5)]


K.kind('cooker', cooker)


# ------------------------------------------------------------------------------------------------ the larder, the table, the tins
S = Bench('stores', 128)
# A tall cupboard in cream gloss, a door above and a door below, the upper one with wire mesh in it, so that the food keeps cool and the flies stay out.
CREAM = '#e3d8b7'
GLOSS = {'L': tone(CREAM, 18), 'p': CREAM, 'i': tone(CREAM, -8), 'h': tone(CREAM, 12), 's': tone(CREAM, -28), 'd': tone(CREAM, -52), 'k': tone(CREAM, -82)}
case = plain(16, 16, CREAM); fill(case, 0, 0, 0, 15, GLOSS['L']); fill(case, 15, 0, 15, 15, GLOSS['s']); S.paint('case', case)
flank = plain(13, 16, CREAM); fill(flank, 6, 0, 6, 15, GLOSS['s']); fill(flank, 7, 0, 7, 15, GLOSS['L']); S.paint('flank', flank)
S.paint('case_foot', plain(14, 2, tone(CREAM, -104))); S.paint('case_low', plain(16, 16, '#5a5240'))
S.paint('larder_door', """
    LLLLLLLLLLLs
    Lpppppppppps
    Lpddddddddps
    Lpdiiiiiihps
    Lpdiiiiiihps
    Lpdiiiiiihps
    Lpdiiiiiihps
    Lpdiiiiiihps
    Lpdiiiiiihps
    Lphhhhhhhhps
    Lpppppppppps
    ssssssssssss""", GLOSS)
# Behind the mesh a shelf with a pie dish and a jug on it, and a bowl below; the wire lies over them on every other pixel, so that they are only just there.
mesh = art("""
    kkkkkkkk
    kkkkkjjk
    kkkkkjjj
    kccckjjk
    kccccjjk
    bbbbbbbb
    kkkkkkkk
    kkwwwwkk""", {'k': '#5a574a', 'c': '#85694a', 'j': '#94948a', 'b': '#6d5f46', 'w': '#6d7f8c'})
for y in range(8):
    for x in range(8):
        if (x + y) % 2:
            put(mesh, x, y, '#7f7c6d')
door = art("""
    LLLLLLLLLLLs
    Lpppppppppps
    Lpddddddddps
    Lpdiiiiiihps
    Lpdiiiiiihps
    Lpdiiiiiihps
    Lpdiiiiiihps
    Lpdiiiiiihps
    Lpdiiiiiihps
    Lpdiiiiiihps
    Lphhhhhhhhps
    ssssssssssss""", GLOSS)
door.paste(mesh, (2, 2)); fill(door, 2, 2, 9, 2, GLOSS['d']); S.paint('mesh_door', door)
S.paint('larder_edge', 'L\np\np\np\np\np\np\np\np\np\np\ns', GLOSS); S.paint('larder_under', plain(12, 1, GLOSS['d'])); S.paint('larder_over', plain(12, 1, GLOSS['L']))
S.paint('knob', 'hl\nwd', wood); S.paint('knob_side', 'l\nd', wood); S.paint('hinge', 'l\nw', STEEL)
S.paint('cornice', 'L' * 15 + 's\n' + 'p' * 15 + 's\n' + 's' * 15 + 'd', GLOSS); S.paint('cornice_side', 'L' * 15 + '\n' + 'p' * 15 + '\n' + 's' * 15, GLOSS); S.paint('cornice_top', ring(plain(16, 15, tone(CREAM, 4)), 0, 0, 15, 14, GLOSS['L'], GLOSS['s']))


def larder(name, y, knob_y):
    """A door, its knob on the one side and its two hinges on the other."""
    return [S.box(2, y, 2, 14, y + 12, 3, 'larder_edge', south=None, north=name, up='larder_over', down='larder_under'), S.box(3, knob_y, 1, 5, knob_y + 2, 2, 'knob_side', south=None, north='knob', up='knob', down=('knob', 0, 1)),
            *(S.box(14, y + at, 2.5, 15, y + at + 2, 3, 'hinge', south=None, east=None) for at in (1, 9))]


S.kind('larder_low', lambda: [S.box(1, 0, 4, 15, 2, 16, 'case_foot', only=('north', 'east', 'west')), S.box(0, 2, 3, 16, 16, 16, only=('north', 'east', 'west', 'down'), north='case', east='flank', west='flank', down='case_low'),
                              larder('larder_door', 3, 11)])
S.kind('larder_high', lambda: [S.box(0, 0, 3, 16, 14, 16, only=('north', 'east', 'west'), north='case', east='flank', west='flank'), larder('mesh_door', 1, 3),
                               S.box(0, 13, 2, 16, 14, 3, 'cornice_side', south=None, up=None, north=('cornice', 0, 2), down='case_low', east=('cornice_side', 0, 2), west=('cornice_side', 0, 2)),
                               S.box(0, 14, 1, 16, 16, 16, 'cornice_side', south=None, north='cornice', up='!cornice_top', down='case_low')])

# A deal table scrubbed white, its legs left as they were.
DEAL = '#d6be95'
boards = timber(16, 16, DEAL, 41, lifts=(6, 0, 3, -20, 4, 0, 0, -20, 2, 5, 0, -20, 0, 3, 0, -4))
ring(boards, 0, 0, 15, 15, tone(DEAL, 16), tone(DEAL, -26)); fill(boards, 11, 9, 12, 9, tone(DEAL, -30)); fill(boards, 4, 5, 6, 5, tone(DEAL, -14))
S.paint('deal', boards); S.paint('deal_edge', timber(16, 2, DEAL, 42, lifts=(8, -24)))
LEG = '#b08a5a'
leg = {'l': tone(LEG, 20), 'w': LEG, 'd': tone(LEG, -26), 'k': tone(LEG, -48)}
S.paint('leg', '\n'.join(['kk'] + ['lw'] * 4 + ['ld'] + ['lw'] * 6 + ['ld', 'dd']), leg); S.paint('leg_dark', '\n'.join(['kk'] + ['wd'] * 12 + ['dd']), leg)
S.paint('apron', over(timber(12, 3, tone(LEG, -6), 43, lively=.6), 'k' * 12, leg)); S.paint('apron_low', plain(12, 1, leg['k'])); S.paint('table_low', plain(16, 16, tone(LEG, -52)))
S.paint('table_drawer', """
    llllllld
    lwwwwwwd
    dddddddd""", leg); S.paint('table_drawer_side', 'l\nw\nd', leg)
S.kind('table', lambda: [S.box(0, 14, 0, 16, 16, 16, 'deal_edge', up='!deal', down='table_low'), *(S.box(x, 0, z, x + 2, 14, z + 2, 'leg_dark', up=None, down=None, north='leg', west='leg') for x in (1, 13) for z in (1, 13)),
                         S.box(3, 11, 2, 13, 14, 3, 'apron', up=None, east=None, west=None, down='apron_low'), S.box(3, 11, 13, 13, 14, 14, 'apron', up=None, east=None, west=None, down='apron_low'),
                         *(S.box(x, 11, 3, x + 1, 14, 13, 'apron', only=('east', 'west')) for x in (2, 13)),
                         S.box(4, 11, 1, 12, 14, 2, 'table_drawer_side', south=None, up=None, north='table_drawer', down='apron_low'), S.box(7, 12, 0, 9, 13, 1, 'knob', south=None)])

# Three tins of one set, cream enamel with a colored band: the big one for flour, the others for sugar and tea.
TINS = {'flour': '#4f7397', 'sugar': '#b4564a', 'tea': '#5b8354'}
for name, c in TINS.items():
    wide, high = {'flour': (5, 7), 'sugar': (4, 5), 'tea': (4, 4)}[name]; tin = plain(wide, high, '#efe8d3')
    fill(tin, 0, 0, 0, high - 1, '#faf5e6'); fill(tin, wide - 1, 0, wide - 1, high - 1, '#cdc4aa'); fill(tin, 0, high - 1, wide - 1, high - 1, '#b9b096')
    band = high // 2; fill(tin, 0, band, wide - 1, band, c); put(tin, wide - 1, band, tone(c, -24)); put(tin, 0, band, tone(c, 20))
    S.paint(name, tin); lid = ring(plain(wide, wide, c), 0, 0, wide - 1, wide - 1, tone(c, 26), tone(c, -26)); S.paint(name + '_lid', lid); S.paint(name + '_rim', over(plain(wide, 1, c), 'l' + '.' * (wide - 2) + 'd', {'l': tone(c, 22), 'd': tone(c, -26)}))


def tin(name, x, z):
    n, h = S.sheet.pictures[name].size
    return [S.box(x, 0, z, x + n, h, z + n, name, up=None, down=None), S.box(x, h, z, x + n, h + 1, z + n, name + '_rim', up='!' + name + '_lid', down=None), S.box(x + n / 2 - .5, h + 1, z + n / 2 - .5, x + n / 2 + .5, h + 2, z + n / 2 + .5, 'knob', down=None)]


S.kind('caddies', lambda: [tin('flour', 10.5, 8), tin('sugar', 5.5, 9), tin('tea', .75, 9)])


# ------------------------------------------------------------------------------------------------ the shelves
W = Bench('shelves', 64)
SHELF = '#8d6440'
W.paint('board', timber(16, 7, SHELF, 51, lifts=(12, 3, 0, -3, 2, -2, 0), runs_on=True)); W.paint('board_edge', timber(16, 1, tone(SHELF, 10), 52, runs_on=True, lifts=(0,))); W.paint('board_low', timber(16, 7, tone(SHELF, -36), 53, lifts=(2, 0, 0, -2, 0, 2, 0), runs_on=True)); W.paint('board_end', plain(7, 1, tone(SHELF, -6)))
W.paint('iron', plain(6, 6, IRON['w'])); W.paint('iron_up', plain(1, 6, IRON['l'])); W.paint('iron_low', plain(1, 6, IRON['d']))
CHINA = {'h': '#ffffff', 'w': '#f0eee6', 'v': '#dcd9cd', 'd': '#bdb9ac', 'b': '#6f8fae', 'B': '#557593', 'g': '#7fa67a', 'G': '#628a5e'}
W.paint('plate', """
    ..hwww..
    .hbbbbw.
    hbvvvvbw
    wbvwwhbw
    wbvwwhbw
    wbvhhhbv
    .wbbbbv.
    ..wvvv..""", CHINA)
W.paint('dish', """
    .hwww.
    hwggww
    wgvwgw
    wgwhgv
    wwggvv
    .wvvv.""", CHINA)
W.paint('plate_edge', 'wwwwwwww\nvvvvvvvv', CHINA)


def standing(key, x, z, y=6, thick=.75):
    """A round plate on its edge, leaning back against the wall."""
    n = W.sheet.pictures[key].width; cut = ROUND[n]; out = []; a = 0; lean = ('x', 22.5, (8, y, z))
    while a < n:
        b = a
        while b < n and cut[b] == cut[a]:
            b += 1
        k = cut[a]; rim = 'plate_edge' if b - a < 3 else 'plate_side'
        out.append(W.box(x + k, y + n - b, z, x + n - k, y + n - a, z + thick, spin=lean, north=(key, k, a), up='plate_edge' if a == 0 or cut[a - 1] > k else None, east=rim, west=rim)); a = b
    return out


W.paint('plate_side', 'w\nw\nv\nv', CHINA)
CUP = {'h': '#f6f0df', 'c': '#e2d9c1', 'e': '#c6bb9f', 'k': '#968b70', 'b': '#5fb0d6', 'B': '#2f86b8', 'd': '#1f6390', 'x': '#184762'}
W.paint('cup_a', 'hcc\nhce\ncee', CUP); W.paint('cup_a_in', 'kkk\nkee\nkee', CUP); W.paint('cup_b', 'bBB\nbBd\nBdd', CUP); W.paint('cup_b_in', 'xxx\nxdd\nxdd', CUP); W.paint('hook', 'g\nb', BRASS)


def hung(name, x, z=11):
    """A cup by its ear on a hook under the board, its mouth to one side."""
    tip = ('z', 22.5, (x + 1.5, 4, z + 1.5))
    return [W.box(x + 1, 3.5, z + 1, x + 2, 5, z + 2, 'hook', up=None), W.box(x + 1, 3, z + 1, x + 2, 4, z + 2, name, only=('north', 'south', 'east', 'west', 'up'), spin=tip),
            W.box(x, 0, z, x + 3, 3, z + 3, name, west=name + '_in', spin=tip)]


def shelf():
    out = [W.box(0, 5, 9, 16, 6, 16, only=('north', 'east', 'west', 'up', 'down'), north='board_edge', east='board_end', west='board_end', up='board', down='board_low')]
    for x in (2, 13):
        out += [W.box(x, 4, 10, x + 1, 5, 16, 'iron', up=None, south=None, north='iron_up', down='iron_low'), W.box(x, 0, 15, x + 1, 4, 16, 'iron', up=None, south=None, north='iron_up', down='iron_low'),
                W.box(x, 3.25, 11, x + 1, 4, 16, 'iron', south=None, north='iron_up', down='iron_low', spin=('x', 45, (x + .5, 4, 11)))]
    return out


W.kind('shelf_plates', lambda: [shelf(), standing('plate', 7, 12.5), standing('dish', 1, 13), hung('cup_a', 9), hung('cup_b', 4)])

JARS = {'g': '#cfdcd8', 'G': '#a9bbb7', 'h': '#f2f8f6', 'r': '#efe8d4', 'R': '#d8cfb6', 'l': '#d57c3c', 'L': '#b9622a', 'j': '#8e2538', 'J': '#671528', 'k': '#b4b8b8', 'K': '#868c8e', 'c': '#efe7d6', 'C': '#c25a50', 't': '#3f6f78', 'T': '#2f555d', 'y': '#e2b95c', 'Y': '#c0923a', 'n': '#5c8f98'}
W.paint('rice', 'ghgG\nhrrR\nhrrR\nhrrR\nhrRR', JARS); W.paint('lentils', 'ghgG\nhllL\nhllL\nhlLL', JARS); W.paint('cap', 'kkkK', JARS); W.paint('cap_top', 'kkkK\nkkkK\nkkkK\nKKKK', JARS)
W.paint('jam', 'hjJ\ngjJ', JARS); W.paint('jam_cap', 'cCc', JARS); W.paint('jam_top', 'cCc\nCcC\ncCc', JARS)
W.paint('biscuits', 'nnnnT\ntyytT\ntyYtT\nTTTTT', JARS); W.paint('biscuits_lid', 'nnnnT', JARS); W.paint('biscuits_top', 'nnnnt\nntttT\nntytT\nntttT\ntTTTT', JARS)


def jar(name, x, z, cap='cap', top='cap_top'):
    n, h = W.sheet.pictures[name].size
    return [W.box(x, 6, z, x + n, 6 + h, z + n, name, up=None, down=None), W.box(x, 6 + h, z, x + n, 7 + h, z + n, cap, up='!' + top, down=None)]


W.kind('shelf_jars', lambda: [shelf(), jar('rice', 11.5, 11), jar('lentils', 7, 11.5), jar('jam', 5, 9.5, 'jam_cap', 'jam_top'), jar('biscuits', .5, 10.5, 'biscuits_lid', 'biscuits_top')])
# Cookery and garden books, their backs rubbed pale at the ends, with a line or a label where the title was; from the left hand to the right.
BOOKS = (('#a5493c', 2, 7, 'band'), ('#d8c9a2', 1, 6, 'line'), ('#5f7f56', 2, 8, 'label'), ('#3f5a78', 1, 7, 'line'), ('#c4923d', 2, 6, 'band'), ('#6f4a5c', 1, 7, 'line'), ('#7a5a3c', 2, 8, 'label'))
for n, (c, wide, high, mark) in enumerate(BOOKS):
    spine = plain(wide, high, c); fill(spine, 0, 0, 0, high - 1, tone(c, 16)); fill(spine, 0, 0, wide - 1, 0, tone(c, 30)); fill(spine, 0, high - 1, wide - 1, high - 1, tone(c, 22))
    if mark == 'band':
        fill(spine, 0, 2, wide - 1, 2, '#dcbf74'); fill(spine, 0, high - 3, wide - 1, high - 3, '#dcbf74')
    elif mark == 'label':
        fill(spine, 0, 2, wide - 1, 3, '#e6dabb'); put(spine, wide - 1, 3, '#cbbd99')
    else:
        put(spine, 0, 2, tone(c, 48 if n != 1 else -60)); put(spine, 0, 3, tone(c, 48 if n != 1 else -60))
    W.paint(f'spine_{n}', spine); cover = plain(5, high, tone(c, -8)); fill(cover, 0, 0, 4, 0, tone(c, 14)); fill(cover, 0, high - 1, 4, high - 1, tone(c, -26)); W.paint(f'cover_{n}', cover)


def book(n, x, z=11, spin=None):
    _, wide, high, _ = BOOKS[n]
    return W.box(x, 6, z, x + wide, 6 + high, z + 5, f'cover_{n}', only=('north', 'east', 'west', 'up') + (('down',) if spin else ()), north=f'spine_{n}', up='leaves', down='leaves', spin=spin)


W.paint('leaves', art('ee\npp\nqp\npp\npq', {'e': '#b9a783', 'p': '#ece2c6', 'q': '#d8cba8'}))
W.kind('shelf_books', lambda: [shelf(), [book(n, x, z) for n, x, z in ((0, 13, 10), (1, 12, 11), (2, 10, 10), (3, 9, 10), (4, 7, 11), (5, 6, 10))], book(6, 1, 10, ('z', -22.5, (3, 6, 12)))])


# ------------------------------------------------------------------------------------------------ the front room
P = Bench('front_room', 128)
# A fireplace of the thirties: bottle-green tiles four pixels wide, an iron mouth, a slab of the same tiles before it and a wooden shelf over it.
TILE = '#456f5b'
GLAZE = {'L': tone(TILE, 30), 'p': TILE, 'g': '#b3d3c0', 'j': tone(TILE, -42), 's': tone(TILE, -16)}


def tiles(w, h, glints=()):
    """Glazed tiles, each with a lit rim above and to the left and a joint below and to the right; the glaze of one is a shade off that of the next."""
    im = Image.new('RGBA', (w, h))
    for y in range(h):
        for x in range(w):
            u, v = x % 4, y % 4; own = (0, 6, -6, 0, -4, 5)[(x // 4 * 2 + y // 4 * 3) % 6]
            put(im, x, y, GLAZE['j'] if u == 3 or v == 3 else tone(GLAZE['L'], own) if u == 0 or v == 0 else tone(GLAZE['p'], own))
    for x, y in glints:
        put(im, x, y, GLAZE['g'])
    return im


front = tiles(16, 13, ((0, 0), (12, 0), (8, 0), (0, 4), (12, 8))); fill(front, 0, 12, 15, 12, GLAZE['j']); P.paint('tiles', front)
P.paint('tile_side', tiles(8, 13, ((4, 0),))); P.paint('slab', tiles(16, 16, ((4, 12), (12, 12)))); P.paint('slab_edge', art('LLLjLLLjLLLjLLLj', GLAZE))
MANTEL = '#7d5334'
P.paint('mantel', timber(16, 11, MANTEL, 61, lifts=(2, 0, -3, 3, 0, -2, 4, 0, -3, 2, 14), runs_on=True)); P.paint('mantel_edge', timber(16, 2, MANTEL, 62, lifts=(18, -16), runs_on=True)); P.paint('mantel_end', timber(11, 2, tone(MANTEL, -4), 63, lifts=(12, -14)))
P.paint('mantel_low', plain(16, 16, tone(MANTEL, -44)))
P.paint('mouth', plain(16, 16, IRON['w'])); P.paint('mouth_lit', plain(16, 16, IRON['l'])); P.paint('iron', plain(6, 6, IRON['w'])); P.paint('iron_up', plain(6, 6, IRON['h']))
SOOT = {'a': '#2b2624', 'b': '#221e1c', 'c': '#1a1716', 'd': '#37302c'}
GLOW = {'a': '#7a4022', 'b': '#50291a', 'c': '#331f19', 'd': '#a85a2a'}
fireback = """
    ccccccc
    ccccccc
    ccccccc
    cbbbbbc
    bbbbbbb
    bbaaabb
    baaaaab
    baadaab
    aadddaa"""
P.paint('back', fireback, SOOT); P.paint('back_lit', fireback, GLOW)
cheek = 'ccccccc\nccccccc\nccccccc\nccbbbbb\ncbbbbbb\ncbbbaaa\nbbbaaaa\nbbaaaad\nbbaaadd'
for name, ink in (('', SOOT), ('_lit', GLOW)):
    P.paint('cheek' + name, cheek, ink); P.paint('cheek_turned' + name, art(cheek, ink).transpose(Image.Transpose.FLIP_LEFT_RIGHT))
COAL = {'h': '#5c5f66', 'l': '#3c3e44', 'w': '#292b2f', 'd': '#191a1d', 'a': '#8f8a80', 'A': '#6e6961'}
EMBER = {'h': '#ffd06a', 'l': '#ff9a35', 'w': '#dd5a1c', 'd': '#8e2c14', 'a': '#3a2a26', 'A': '#241b1a'}
heap = """
    whwdlw
    ldwwdh
    dwhldw
    wlddwl
    hwdwhd
    dwwldw"""
P.paint('heap', heap, COAL); P.paint('heap_lit', """
    lhwalw
    wdlhAw
    awhlwd
    lwAdlh
    hlwahw
    dwlhwA""", EMBER)
P.paint('lump', 'hlw\nlww\nwdd', COAL); P.paint('lump_side', 'lww\nwdd\nddd', COAL); P.paint('lump_ash', 'haa\naAw\nAwd', COAL)
P.paint('lump_lit', 'hhl\nhlw\nlwd', EMBER); P.paint('lump_side_lit', 'llw\nwwd\ndaA', EMBER); P.paint('lump_dark', 'dwA\nAad\nAAa', EMBER)
P.paint('ash', 'aAaaAa\nAaaAaA', COAL); P.paint('ash_lit', 'dAwadA\nAadAwa', EMBER)
FLAME = {'y': '#ffe58a', 'w': '#fff6c8', 'o': '#ffae38', 'r': '#f06f1c'}
P.paint('flame_foot', 'yo\nwy', FLAME); P.paint('flame_tip', 'r\no', FLAME); P.paint('flame_top', 'oy\nro', FLAME)


def hearth(lit):
    q = '_lit' if lit else ''; glow = 15 if lit else 0
    out = [P.box(0, 0, 1, 16, 1, 16, only=('north', 'east', 'west', 'up'), north='slab_edge', east='slab_edge', west='slab_edge', up='!slab'),
           P.box(12, 1, 8, 16, 14, 16, only=('north', 'east', 'west'), north=on('tiles', 16, 14), east='tile_side', west=None), P.box(0, 1, 8, 4, 14, 16, only=('north', 'west'), north=on('tiles', 16, 14), west='tile_side'),
           P.box(4, 10, 8, 12, 14, 16, only=('north', 'down'), north=on('tiles', 16, 14), down='mouth'),
           P.box(0, 14, 5, 16, 16, 16, only=('north', 'east', 'west', 'up', 'down'), north='mantel_edge', east='mantel_end', west='mantel_end', up='!mantel', down='mantel_low'),
           # The iron mouth: a rim about the opening, a pixel proud of the tiles.
           P.box(11, 1, 7, 12, 10, 9, 'mouth', up=None, down=None, south=None, north='mouth_lit'), P.box(4, 1, 7, 5, 10, 9, 'mouth', up=None, down=None, south=None), P.box(4, 10, 7, 12, 11, 8, 'mouth', south=None, up='mouth_lit'),
           P.box(11, 1, 9, 12, 10, 15, only=('west',), west='cheek' + q), P.box(4, 1, 9, 5, 10, 15, only=('east',), east='cheek_turned' + q), P.box(5, 1, 15, 11, 10, 16, only=('north',), north='back' + q)]
    # The basket: two bars from rim to rim, and the ash that has fallen through.
    out += [P.box(5, y, 8, 11, y + 1, 9, 'iron', only=('north', 'up', 'down'), north='iron_up', up='iron_up') for y in (2, 4)]
    out += [P.box(5, 1, 9, 11, 1.5, 11, only=('north', 'up'), up='ash' + q, north='ash' + q)]
    # The coals behind it, banked toward the back; what glows shines by itself, the crust on it does not.
    out += [P.box(5, 2, 9, 11, 5, 15, only=('north', 'up'), north='heap' + q, up='heap' + q, glow=glow)]
    lumps = ((8.5, 5, 9.5, 10.5, 6, 11.5), (5.5, 5, 10, 7.5, 6, 12), (7, 5, 11.5, 9, 7, 13.5), (9, 5, 12, 11, 7, 14), (5, 5, 12.5, 7, 7, 14.5))
    for i, at in enumerate(lumps):
        crust = lit and i in (1, 3); face = 'lump_dark' if crust else 'lump_side' + q; top = 'lump_dark' if crust else 'lump_ash' if not lit and i in (0, 4) else 'lump' + q
        out.append(P.box(*at, face, south=None, down=None, up=top, glow=0 if crust else glow))
    if lit:
        # Four small flames, each a stem a pixel and a half thick that ends in a point; none is as high as its neighbor.
        for x, y, z, foot, tip in ((7.25, 7, 12, 1, 1.5), (5.5, 6, 11, 1, 1), (9.75, 7, 12.5, 1, 1), (9, 6, 10, 1, 1)):
            out += [P.box(x, y, z, x + 1.5, y + foot, z + 1.5, 'flame_foot', south=None, down=None, up='flame_top', glow=15), P.box(x + .5, y + foot, z + .5, x + 1, y + foot + tip, z + 1, 'flame_tip', south=None, down=None, up='flame_top', glow=15)]
    return out


P.kind('hearth', lambda: hearth(False)); P.kind('hearth_lit', lambda: hearth(True))


# The scuttle: a black bucket that widens upward, a brass rim, a hoop with a wooden grip fallen toward the back, coals, and the tongs standing in them.
JAPAN = {'h': '#66676d', 'l': '#46474d', 'w': '#2f3035', 'd': '#212226', 'k': '#17181b'}
P.paint('bucket', """
    lhwwwwwwwd
    lhwwwwwwwd
    lhwwwwwwwd
    llwwwwwwdd""", JAPAN)
P.paint('bucket_low', 'lhwwwwwd\nlhwwwwwd\nddddddkk', JAPAN); P.paint('bucket_foot', 'lwwwwd', JAPAN)
P.paint('brim', 'gggbbbbbbd', BRASS); P.paint('brim_top', plain(10, 1, BRASS['g'])); P.paint('brim_side', plain(1, 10, BRASS['g'])); P.paint('brim_in', plain(10, 1, BRASS['d']))
P.paint('coal', """
    wdwlwdwd
    dlhwdwlw
    whlwwdwd
    wwddwlhw
    dwlwdhlw
    wlhwdwwd
    dwlwwdwl
    wdwdwlwd""", COAL)
P.paint('hoop', plain(1, 8, '#4a4744')); P.paint('hoop_top', plain(12, 1, '#6b6864')); P.paint('grip', 'hlllld\nwwwwdd', {'h': '#c08d58', 'l': '#a87643', 'w': '#8a5e34', 'd': '#6b4726'})
P.paint('tong', '\n'.join('hl' + 'l' * 3 + 'w' * 4), {'h': '#cfd6d9', 'l': '#a5afb5', 'w': '#7b868d'}); P.paint('tong_top', 'hll', {'h': '#cfd6d9', 'l': '#a5afb5'}); P.paint('brass', 'gb\nbd', BRASS)


def scuttle():
    out = [P.box(5, 0, 5, 11, 1, 11, 'bucket_foot', only=SIDES)]
    for a, b in ((0, 1), (1, 0)):
        out += [P.box(4 + a, 1, 4 + b, 12 - a, 4, 12 - b, 'bucket_low', only=SIDES), P.box(3 + a, 4, 3 + b, 13 - a, 8, 13 - b, 'bucket', only=SIDES)]
    out += [P.box(4, 8, 3, 12, 9, 4, 'brim', down=None, up='brim_top', south='brim_in', east='brim_in', west='brim_in'), P.box(4, 8, 12, 12, 9, 13, 'brim', down=None, up='brim_top', north='brim_in', east='brim_in', west='brim_in'),
            P.box(3, 8, 4, 4, 9, 12, 'brim', only=('west', 'east', 'up'), up='brim_side', east='brim_in'), P.box(12, 8, 4, 13, 9, 12, 'brim', only=('west', 'east', 'up'), up='brim_side', west='brim_in')]
    out += [P.box(4, 7, 4, 12, 8.25, 12, only=('up',), up='coal'), *(P.box(*at, 'lump_side', down=None, up='lump') for at in ((4.5, 8, 5, 7.5, 10, 8), (8, 8, 4.5, 11, 9.5, 7.5), (7, 8, 8, 10, 10.5, 11), (4.5, 8, 8.5, 6.5, 9.5, 10.5)))]
    back = ('x', 22.5, (8, 8, 8)); lean = ('z', 22.5, (6, 9, 6))
    out += [P.box(x, 7, 7.5, x + 1, 14, 8.5, 'hoop', down=None, spin=back) for x in (2, 13)] + [P.box(2, 14, 7.5, 14, 15, 8.5, 'hoop_top', spin=back), P.box(5, 13.75, 7.25, 11, 15.25, 8.75, 'grip', east='brass', west='brass', spin=back)]
    return out + [P.box(x, 8, 6, x + 1, 16, 7, 'tong', down=None, spin=lean) for x in (4.5, 6.5)] + [P.box(4.5, 16, 6, 7.5, 17, 7, 'tong_top', spin=lean), P.box(5.5, 17, 6, 6.5, 18, 7, 'brass', down=None, spin=lean)]


P.kind('coal_scuttle', scuttle)

# Two framed pictures and a sampler. Nobody is in them.
VIEW = {'s': '#cddfe3', 'S': '#bcd1d8', 'c': '#eef3ee', 'f': '#93b0a6', 'F': '#7f9f95', 'm': '#87a765', 'M': '#6f9050', 'n': '#567a3f', 'N': '#456633', 'r': '#efe7d0', 'R': '#d3c8a8', 't': '#33512c'}
P.paint('hills', """
    ssssssssss
    ssccsssfff
    sfffssffFF
    fffFfmmmmm
    mmmmmmmrmm
    MmmrrrrRnn
    nrrrRnnnNN""", VIEW)
SEA = {'s': '#9fbcc4', 'c': '#bccfd0', 'w': '#fdfaf0', 'v': '#ece5d2', 'm': '#4d3a2c', 'h': '#54362a', 'H': '#38231c', 'g': '#4f8a77', 'G': '#3d7061', 'l': '#8fc0ab', 'r': '#b04a3c'}
P.paint('ship', """
    ssssmrssss
    sssvmwsccc
    ccvvmwwsss
    svvvmwwwss
    ggHhhhhhgg
    GlgHhhhglG
    GGgGlGGGgG""", SEA)
LINEN = {'n': '#ebe1c8', 'b': '#5d7ea3', 'r': '#b5503f', 'R': '#5b5560', 'g': '#5b8a4a', 'G': '#40692f', 't': '#7a5636', 'w': '#f6efdc', 'e': '#7fa565', 'd': '#4d6b58'}
P.paint('stitches', """
    bnbnbnbnbn
    nnnnnnnnnb
    bnnnRRnnnn
    nnnRRRRnnb
    bgnrrrrngn
    ggGrwrrggG
    bgGrrdrngG
    ntnrrdrntb
    beeeeeeeen
    nbnbnbnbnb""", LINEN)
for name, c in (('gilt', '#b98f45'), ('walnut', '#5d3c26'), ('oak', '#8f6a3d')):
    P.paint(name, over(plain(12, 1, c), 'l' * 11 + 'd', {'l': tone(c, 26), 'd': tone(c, -26)})); P.paint(name + '_low', plain(12, 1, tone(c, -22)))
    P.paint(name + '_side', '\n'.join('l' + 'w' * 11), {'l': tone(c, 26), 'w': c}); P.paint(name + '_dark', plain(1, 12, tone(c, -26)))


def framed(picture, wood, y0, y1):
    return [P.box(2, y1 - 1, 15, 14, y1, 16, wood, south=None, down=wood + '_low', east=wood + '_side', west=wood + '_side'), P.box(2, y0, 15, 14, y0 + 1, 16, wood + '_low', south=None, up=wood),
            P.box(13, y0 + 1, 15, 14, y1 - 1, 16, wood + '_side', only=('north', 'east', 'west'), west=wood + '_dark'), P.box(2, y0 + 1, 15, 3, y1 - 1, 16, wood + '_dark', only=('north', 'east', 'west'), east=wood + '_side'),
            P.box(3, y0 + 1, 15.5, 13, y1 - 1, 16, only=('north',), north=picture)]


P.kind('frame_hills', lambda: framed('hills', 'gilt', 4, 13)); P.kind('frame_ship', lambda: framed('ship', 'walnut', 4, 13)); P.kind('sampler', lambda: framed('stitches', 'oak', 3, 15))


# ------------------------------------------------------------------------------------------------ upstairs
U = Bench('upstairs', 128)
# The wardrobe: walnut, a strip of mirror down its middle between two lines of paler wood, a door on either side, a brass key in the right one.
WALNUT, INLAY = '#7a5236', '#c79d62'
GRAIN = (0, 4, -4, 2, -2, 5, -5, 0, 3, -3, 2, 0, -4, 4, 0, -2)
wide_case = timber(16, 16, WALNUT, 71, along='y', lifts=GRAIN, runs_on=True)
for x, c in ((0, tone(WALNUT, 20)), (15, tone(WALNUT, -26))):
    fill(wide_case, x, 0, x, 15, c)
U.paint('wardrobe', wide_case); U.paint('wardrobe_side', timber(13, 16, tone(WALNUT, -6), 72, along='y', lifts=(3, -3, 0, 4, -4, 2, 0, -2, 3, 0, -4, 2, 0), runs_on=True))
U.paint('plinth', timber(16, 2, tone(WALNUT, -30), 73, lifts=(8, -8))); U.paint('wardrobe_low', plain(16, 16, tone(WALNUT, -52)))
MIRROR = {'m': '#a9babd', 'l': '#c6d4d5', 'h': '#e6eeec', 'd': '#8a9da2', 'k': '#6b7d83', 'i': INLAY, 'I': tone(INLAY, -20)}
glass = plain(6, 28, MIRROR['m']); fill(glass, 1, 0, 1, 27, MIRROR['d']); fill(glass, 1, 1, 4, 1, MIRROR['k'])
for at, c in ((6, 'l'), (7, 'l'), (9, 'h'), (19, 'h'), (20, 'l'), (21, 'l')):
    for x in range(4):
        put(glass, 1 + x, at + 3 - x, MIRROR[c])
fill(glass, 0, 0, 5, 0, INLAY); fill(glass, 0, 0, 0, 27, INLAY); fill(glass, 5, 0, 5, 27, tone(INLAY, -20)); fill(glass, 0, 26, 5, 27, tone(INLAY, -20)); fill(glass, 1, 25, 4, 25, MIRROR['l'])
U.paint('mirror', glass)
for name, high in (('low', 13), ('high', 12)):
    pane = timber(4, high, tone(WALNUT, 6), 74 if name == 'low' else 75, along='y', lively=1.4, lifts=(0, 6, -6, 0), runs_on=True); ring(pane, 0, 0, 3, high - 1, tone(WALNUT, 32), tone(WALNUT, -30))
    # Each door goes on from the lower block into the upper: no edge where the two meet.
    y = 0 if name == 'low' else high - 1; put(pane, 0, y, tone(WALNUT, 32)); fill(pane, 1, y, 2, y, tone(WALNUT, 6)); put(pane, 3, y, tone(WALNUT, -30))
    U.paint('pane_' + name, pane)
U.paint('pane_edge', plain(1, 13, WALNUT)); U.paint('pane_top', plain(4, 1, tone(WALNUT, 20))); U.paint('crown', over(timber(16, 2, WALNUT, 76, lifts=(24, -4)), '.' * 15 + 'd\n' + '.' * 15 + 'd', {'d': tone(WALNUT, -26)})); U.paint('crown_side', timber(15, 2, WALNUT, 77, lifts=(20, -8)))
U.paint('crown_top', timber(16, 15, tone(WALNUT, -8), 78)); U.paint('brass', 'gb\nbd', BRASS)


def wardrobe(high):
    y0, y1, name = (0, 13, 'high') if high else (3, 16, 'low')
    out = [U.box(0, 0 if high else 2, 3, 16, 14 if high else 16, 16, only=('north', 'east', 'west', 'down'), north='wardrobe', east='wardrobe_side', west='wardrobe_side', down=None if high else 'wardrobe_low'),
           U.box(5, y0, 2.5, 11, y1, 3, only=('north', 'up', 'down'), north=('mirror', 0, 0 if high else 13), up='crown' if high else None, down=None if high else 'crown')]
    for x in (1, 11):
        out.append(U.box(x, y0, 2, x + 4, y0 + 12 if high else y1, 3, 'pane_edge', south=None, north='pane_' + name, up='pane_top' if high else None, down='pane_top' if not high else None))
    return out + ([U.box(0, 14, 1, 16, 16, 16, 'crown_side', south=None, north='crown', up='crown_top', down='wardrobe_low')] if high else
                  [U.box(1, 0, 4, 15, 2, 16, 'plinth', only=('north', 'east', 'west')), U.box(4, 13, 1.5, 5, 15, 2, 'brass', south=None, down=None), U.box(4, 13, .5, 5, 14, 1.5, 'brass', south=None)])


U.kind('wardrobe_low', lambda: wardrobe(False)); U.kind('wardrobe_high', lambda: wardrobe(True))


# Pegs beside a door: a child's yellow raincoat, a striped scarf and a rolled umbrella, and one peg left free.
PEGBOARD = '#8a6440'
U.paint('pegboard', timber(16, 2, PEGBOARD, 81, lifts=(14, -10), runs_on=True)); U.paint('pegboard_side', plain(1, 2, tone(PEGBOARD, -20))); U.paint('pegboard_low', plain(16, 1, tone(PEGBOARD, -40)))
U.paint('peg', 'bd', BRASS); U.paint('peg_end', 'g', BRASS); U.paint('peg_top', 'g\ng', BRASS)
OILSKIN = {'h': '#fbe07a', 'y': '#edc544', 'w': '#d9ab32', 's': '#b58625', 'd': '#8d651c', 'k': '#4b3b28'}
# The coat as somebody sees it who stands before it: a turned-down collar about a dark neck, sloping shoulders, buttons down the middle, a pocket flap on either side.
U.paint('coat', """
    ...hkw...
    ..hhkww..
    hhhyyywww
    ..syyys..
    ..sykys..
    ..syyys..
    ..sykys..
    ..syyys..
    ..ddkdd..
    ..hyyyw..
    ..hyyyw..
    ..ssssd..""", OILSKIN)
U.paint('coat_side', '\n'.join(['yw'] * 3 + ['ws'] * 8 + ['sd']), OILSKIN); U.paint('coat_top', 'hhhhyywww\nyyyyywwww', OILSKIN); U.paint('neck', 'hkh\nhkw', OILSKIN)
U.paint('sleeve', 'hy\nhy\nhy\nyw\nhy\nhy\nsd', OILSKIN); U.paint('sleeve_off', 'yw\nyw\nyw\nws\nyw\nyw\nsd', OILSKIN); U.paint('coat_low', plain(9, 2, OILSKIN['d']))
WOOL = {'r': '#a5433c', 'R': '#8a342f', 'c': '#eadfc4', 'C': '#d2c4a3', 'b': '#4d6b8e', 'B': '#3f5878'}
scarf = art('\n'.join(['rrR', 'rrR', 'ccC', 'bbB', 'ccC', 'rrR', 'rrR', 'rrR', 'ccC', 'bbB', 'ccC', 'r.R']), WOOL); U.paint('scarf', scarf)
U.paint('scarf_side', '\n'.join('RRCBCRRRCBCR'), WOOL); U.paint('scarf_top', 'rrR\nrrR\nRRR', WOOL)
GAMP = {'h': '#6a6d78', 'l': '#444753', 'w': '#2d2f38', 'd': '#1c1d23', 'c': '#a5723f', 'C': '#80552c', 'i': '#d3dade', 'I': '#8b969d', 'b': '#c59b3f'}
U.paint('gamp', """
    h.w
    hld
    hwd
    hwd
    bbd
    lwd""", GAMP)
U.paint('gamp_low', 'hd\nhd\nld\nld', GAMP); U.paint('gamp_side', 'lw\nlw\nlw\nlw\nbb\nwd', GAMP); U.paint('gamp_top', 'lww\nwwd', GAMP); U.paint('crook', 'c\nc\nC\nC', GAMP); U.paint('crook_top', 'ccC', GAMP); U.paint('ferrule', 'i\nI', GAMP)


def pegs():
    out = [U.box(0, 13, 15, 16, 15, 16, 'pegboard_side', south=None, north='pegboard', up='pegboard', down='pegboard_low')]
    out += [U.box(x, 13, 13, x + 1, 14, 15, south=None, down=None, up='peg_top', north='peg_end', east='peg', west='peg') for x in (2, 5, 8, 13)]
    # The coat, hung by its loop from the third peg.
    coat = on('coat', 13, 13)
    out += [U.box(7, 12, 13, 10, 13, 15, 'coat_side', only=('north', 'east', 'west', 'up'), north=coat, up='neck'), U.box(6, 11, 13, 11, 12, 15, 'coat_side', south=None, north=coat, up='coat_top', down=None),
            U.box(4, 10, 13, 13, 11, 15, 'coat_side', south=None, north=coat, up='coat_top', down='coat_low'), U.box(6, 1, 13, 11, 10, 15, 'coat_side', only=('north', 'east', 'west', 'down'), north=coat, down='coat_low'),
            U.box(11, 3, 13, 13, 10, 14.5, 'coat_side', only=('north', 'east', 'west', 'down'), north='sleeve', down='coat_low'), U.box(4, 3, 13, 6, 10, 14.5, 'coat_side', only=('north', 'east', 'west', 'down'), north='sleeve_off', down='coat_low')]
    # The scarf, laid over its peg, one end longer than the other.
    out += [U.box(1, 13, 12.5, 4, 14, 13, 'scarf_top', south=None, down=None), U.box(1, 14, 12.5, 4, 14.5, 15, 'scarf_top', down=None, south=None), U.box(1, 4, 12.5, 4, 13, 13, 'scarf_side', up=None, down=None, north='scarf', south='scarf'),
            U.box(.5, 1, 14, 3.5, 13, 14.5, 'scarf_side', up=None, down=None, north='scarf', south=None)]
    # The umbrella by its crook.
    return out + [U.box(12, 14, 13.5, 15, 15, 14.5, 'crook_top'), U.box(12, 12.5, 13.5, 13, 14, 14.5, 'crook', up=None), U.box(14, 10, 13.5, 15, 14, 14.5, 'crook', up=None, down=None),
                  U.box(13, 5, 13, 16, 11, 15, 'gamp_side', south=None, north='gamp', up=None, down='gamp_top'), U.box(13.5, 1.5, 13.25, 15.5, 5, 14.75, 'gamp_side', south=None, north='gamp_low', up=None, down='gamp_top'), U.box(14, 0, 13.5, 15, 1.5, 14.5, 'ferrule', up=None, down=None)]


U.kind('coat_pegs', pegs)

# An aspidistra: long dark leaves, each on a stalk of its own, out of a pot with a honey-brown glaze, on a little stand.
POT = {'h': '#e8b56a', 'l': '#c5843f', 'w': '#a4632d', 'd': '#7c4520', 'k': '#54301a', 'e': '#3a2a1d', 'E': '#4a3726'}
U.paint('pot', """
    lhwwwwwd
    lhwwwwwd
    lhwwwwwd
    lwwwwwdd""", POT)
U.paint('pot_foot', 'lwwwwd\nddddkk', POT)
U.paint('pot_top', """
    ..llll..
    .lkkkkw.
    lkeEeekw
    lkEeeEkw
    lkeeEekw
    lkeEeekd
    .wkkkkd.
    ..wwdd..""", POT)
STAND = '#6b4429'
U.paint('stand_top', ring(plain(8, 8, STAND), 0, 0, 7, 7, tone(STAND, 24), tone(STAND, -20))); U.paint('stand_edge', art('llllllld', {'l': tone(STAND, 12), 'd': tone(STAND, -20)})); U.paint('stand_leg', '\n'.join(['k'] + ['w'] * 4 + ['d']), {'k': tone(STAND, -40), 'w': STAND, 'd': tone(STAND, -24)})
LEAF = {'h': '#5f9750', 'l': '#417a3a', 'g': '#2f602f', 'd': '#234a26', 'k': '#1a381d', 's': '#58702f'}
U.paint('leaf', """
    ..l..
    .hgd.
    .hgd.
    hlgdd
    hlgdd
    lhgdd
    llgdk
    lhgdk
    .lgd.
    .lgk.
    ..s..
    ..s..
    ..s..""", LEAF)
U.paint('leaf_short', """
    ..l..
    .hgd.
    hlgdd
    lhgdd
    llgdk
    lhgdk
    .lgd.
    ..s..
    ..s..""", LEAF)


def leaf(key, along, x, z, lean=0, turn=None):
    """A leaf with its broad side to the north and the south, or, with `along` z, to the east and the west; it leans about its foot."""
    _, high = U.sheet.pictures[key].size; y = 11.5; spin = turn or lean and (('x' if along == 'x' else 'z'), lean, (x, y, z)) or None
    if along == 'x':
        return U.box(x - 2.5, y, z, x + 2.5, y + high, z, only=('north', 'south'), north=key, south=key, spin=spin)
    return U.box(x, y, z - 2.5, x, y + high, z + 2.5, only=('east', 'west'), east=key, west=key, spin=spin)


def aspidistra():
    out = [U.box(4, 6, 4, 12, 7, 12, 'stand_edge', up='stand_top', down='stand_top'), *(U.box(x, 0, z, x + 1, 6, z + 1, 'stand_leg', up=None, down=None) for x in (4.5, 10.5) for z in (4.5, 10.5)),
           U.box(5, 7, 5, 11, 8, 11, 'pot_foot', up=None, down=None), U.box(4, 8, 5, 12, 12, 11, 'pot', only=SIDES), U.box(5, 8, 4, 11, 12, 12, 'pot', only=SIDES), U.box(4, 11, 4, 12, 12, 12, only=('up',), up='pot_top')]
    upright = lambda x, z, a: ('y', a, (x, 12, z))
    out += [leaf('leaf', 'x', 8, 8, turn=upright(8, 8, 45)), leaf('leaf', 'x', 7.5, 8.5, turn=upright(7.5, 8.5, -45))]
    out += [leaf('leaf', 'x', 8.5, 7, -22.5), leaf('leaf', 'x', 7.5, 9, 22.5), leaf('leaf', 'z', 9, 8.5, -22.5), leaf('leaf', 'z', 7, 7.5, 22.5)]
    return out + [leaf('leaf_short', 'x', 6.5, 6.5, -45), leaf('leaf_short', 'x', 9.5, 9.5, 45), leaf('leaf_short', 'z', 9.5, 6.5, -45), leaf('leaf_short', 'z', 6.5, 9.5, 45)]


U.kind('plant_stand', aspidistra)

# The linen bin: wicker, a plaited rim, a lid, and the corner of a pillowcase that was not pushed down all the way.
WICKER = '#bd935a'


def wicker(w, h, base=WICKER):
    """Canes woven over and under: along a row four tones follow one another, and in the next row they start half a turn later."""
    im = Image.new('RGBA', (w, h))
    for y in range(h):
        for x in range(w):
            put(im, x, y, tone(base, (-30, 13, 2, -4)[(x + y % 2 * 2) % 4]))
    return im


def plait(w):
    return art(''.join('hwd'[x % 3] for x in range(w)), {'h': tone(WICKER, 28), 'w': tone(WICKER, 10), 'd': tone(WICKER, -18)})


U.paint('wicker', wicker(10, 10)); U.paint('wicker_foot', wicker(8, 1, base=tone(WICKER, -36))); U.paint('plait', plait(12)); U.paint('lid', wicker(12, 12, base=tone(WICKER, 4)))
U.paint('lid_low', plain(12, 12, tone(WICKER, -50))); U.paint('lid_mid', plait(8)); U.paint('grip', 'hl\nwd', wood); U.paint('grip_side', 'lw', wood)
U.paint('linen', """
    wwbw
    wwbw
    wwbw
    .wbv""", {'w': '#f1ede0', 'v': '#d8d2c0', 'b': '#7f9cc0'}); U.paint('linen_side', 'v\nv\nv\nv', {'v': '#d8d2c0'})


def linen_bin():
    out = [U.box(4, 0, 4, 12, 1, 12, 'wicker_foot', only=SIDES)]
    for a, b in ((0, 1), (1, 0)):
        out += [U.box(3 + a, 1, 3 + b, 13 - a, 11, 13 - b, 'wicker', only=SIDES), U.box(2 + a, 11, 2 + b, 14 - a, 12, 14 - b, 'plait', only=(*SIDES, *(('up', 'down') if a else ())), up=('lid', 1, 0), down=('lid_low', 1, 0))]
    out += [U.box(2, 11, 3, 3, 12, 13, only=('up', 'down'), up=('lid', 0, 1), down='lid_low'), U.box(13, 11, 3, 14, 12, 13, only=('up', 'down'), up=('lid', 11, 1), down='lid_low')]
    return out + [U.box(4, 12, 4, 12, 13, 12, 'lid_mid', down=None, up=('lid', 2, 2)), U.box(7, 13, 7, 9, 14, 9, 'grip_side', down=None, up='grip'), U.box(5, 7.5, 2.5, 9, 11, 3, 'linen_side', only=('north', 'east', 'west'), north='linen')]


U.kind('linen_bin', linen_bin)

# A glass that lies on its side, the water run out of it. Only its rims, its edges and a glint or two are there; one looks through the rest.
TUMBLER = {'h': '#f4fbfb', 'l': '#cfe2e6', 'w': '#a9c4cc', 'd': '#7f9ea8'}
U.paint('mouth', """
    .lhl.
    l...w
    l...w
    w...d
    .wwd.""", TUMBLER)
U.paint('tumbler_top', 'lhhhhl\n......', TUMBLER); U.paint('tumbler_side', 'l..hl.\nl.hl..\nwwwwww', TUMBLER)
U.paint('foot', '.ll.\nlhlw\nllww\n.wd.', TUMBLER); U.paint('foot_edge', 'h\nl\nw\nw', TUMBLER)
U.paint('water', 'lww\nhww\nwwd', {'h': '#eef8fb', 'l': '#c2dde6', 'w': '#9dc3d1', 'd': '#7fa9ba'}); U.paint('drop', 'hw', {'h': '#e4f3f7', 'w': '#9dc3d1'}); U.paint('water_side', plain(5, 1, '#86afbf'))


def fallen():
    """It lies a little askew, wider at its mouth than at its foot."""
    askew = ('y', 22.5, (8, 0, 8)); b = lambda *at, **more: U.box(*at, spin=askew, **more)
    return [b(5, 0, 5.5, 5, 5, 10.5, only=('west', 'east'), west='mouth', east='mouth'), b(5, 4.5, 7, 11, 4.5, 9, only=('up', 'down'), up='tumbler_top', down='tumbler_top'),
            b(5, 1, 6, 11, 4, 10, only=('north', 'south'), north='tumbler_side', south='tumbler_side'), b(11, .5, 6, 12, 4.5, 10, only=('east', 'west'), east='foot', west='foot'),
            b(11, .5, 7, 12, 4.5, 9, only=('up',), up='foot_edge'), b(11, 1.5, 6, 12, 3.5, 10, only=('north', 'south'), north='foot_edge', south='foot_edge'), b(5, .5, 7, 11, .5, 9, only=('up',), up='tumbler_top'),
            U.box(1, 0, 6, 4, .25, 9, 'water_side', down=None, up='water'), U.box(0, 0, 7, 1, .25, 9, 'water_side', down=None, east=None, up='water'), U.box(2, 0, 10, 4, .25, 11, 'water_side', down=None, up='drop'), U.box(5, 0, 12, 6, .25, 13, 'water_side', down=None, up='drop')]


U.kind('glass_fallen', fallen)


# ------------------------------------------------------------------------------------------------ the hatch
H = Bench('hatch', 64)
GLOSSY = '#e6dfc9'
SMOOTH = {'L': tone(GLOSSY, 18), 'p': GLOSSY, 's': tone(GLOSSY, -26), 'd': tone(GLOSSY, -48)}
H.paint('head', 'L' * 16 + '\n' + 'p' * 16 + '\n' + 's' * 16, SMOOTH); low = plain(16, 18, tone(GLOSSY, -10)); fill(low, 0, 0, 15, 0, SMOOTH['s']); fill(low, 0, 17, 15, 17, SMOOTH['s']); H.paint('head_low', low)
H.paint('head_end', 'L\np\ns', SMOOTH); H.paint('head_top', 'L' * 16, SMOOTH)
jamb = plain(2, 27, GLOSSY); fill(jamb, 0, 0, 0, 26, SMOOTH['L']); fill(jamb, 1, 0, 1, 26, tone(GLOSSY, -14)); fill(jamb, 0, 0, 1, 0, SMOOTH['s']); H.paint('jamb', jamb)
H.paint('lining', plain(14, 27, tone(GLOSSY, -6))); H.paint('jamb_back', plain(2, 27, SMOOTH['s'])); SILL = -14
H.paint('jamb_out', plain(1, 27, SMOOTH['s']))


def hatch(jamb_at=None):
    """The jambs stand on the sill in the block below: a post at each of the wall's two faces, and between them a thinner board, so that a bowl on the sill clears it."""
    lo, hi = (0, 16) if jamb_at is None else (0, 14) if jamb_at else (2, 16)
    out = [H.box(0, 13, -1, 16, 16, 17, only=('north', 'south'), north='head', south='head'),
           H.box(lo, 13, -1, hi, 16, 17, only=('down',), down='head_low'), H.box(0, 15, -1, 16, 16, 0, only=('up',), up='head_top'), H.box(0, 15, 16, 16, 16, 17, only=('up',), up='head_top')]
    if jamb_at is not None:
        inner, outer = ('west', 'east') if jamb_at else ('east', 'west'); edge = 15 if jamb_at else 0
        out.append(H.box(edge, SILL, 1, edge + 1, 13, 15, only=(inner,), **{inner: 'lining'}))
        for z0, face, off in ((-1, 'north', 'south'), (15, 'south', 'north')):
            out.append(H.box(jamb_at, SILL, z0, jamb_at + 2, 13, z0 + 2, only=(face, off, inner), **{face: 'jamb', off: 'jamb_back', inner: 'lining'}))
        # The casing's outer edge stands a hair inside its block: right on the border it would be lit as the wall beside it is, which is not at all.
        x0, x1 = (jamb_at, jamb_at + 1.98) if jamb_at else (.02, 2)
        for z in (-1, 16):
            out += [H.box(x0, SILL, z, x1, 13, z + 1, only=(outer,), **{outer: 'jamb_out'}), H.box(x0, 13, z, x1, 16, z + 1, only=(outer,), **{outer: 'head_end'})]
    return out


H.kind('hatch_left', lambda: hatch(14)); H.kind('hatch_middle', lambda: hatch()); H.kind('hatch_right', lambda: hatch(0))


# ------------------------------------------------------------------------------------------------ the states
def states(kinds, models):
    return {f'facing={facing},kind={kind}': {'model': NS + F.home + kind, **({'y': y} if y else {})} for kind in kinds if kind in models for facing, y in FACING_Y.items()}, set(kinds) & models


if __name__ == '__main__':
    F.write(__doc__, "The household's fittings", states)

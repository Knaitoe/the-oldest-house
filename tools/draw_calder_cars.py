"""Bike night (0.4.484): the cars of Calder Falls.

The proposal's traffic: "a station wagon with wood panels, a pickup, a long sedan, a muscle car with its windows down", each "a car
driving its lane with its headlights on". Draws, in native Minecraft pixels from fixed seeds, the four cars that drive, two more
that stand parked (a sedan and a pickup in other paint, 0.4.485), and nothing else: each
car's paint (plain, and as its side has it, with the bright strip along the belt and the seams of its doors), the wagon's wood, the
sedan's vinyl roof, the muscle car's striped top, glass, the dark inside of a car, chrome, the grille, a headlight and a tail light
(both lit: a car here is never seen with them off), the tyre and its hubcap, the underside, and the pumpkins in the pickup's bed.

0.4.715, The list's car door: the blue sedan also comes with its driver's door open. Its body is drawn again with the door cut out of
its left side (the car's -z, the north side of one facing east), showing the car inside: the floor, the bench seat and its back, the
wheel, the dash and the far side's lining; and the door is a model of its own, hinged at its front edge (HINGE), with its outside in
the car's paint, its window, its handle, and its lining and armrest inside, which the game swings open by turning it about the hinge.

A car is four and a half blocks long, and a model's piece may not reach more than a block outside its own block, so each car is two
models, its front half and its back half, drawn by the game end to end (client/CarLook). No piece is longer than sixteen pixels
either way: a longer one would have its picture stretched over it, and everything here is sixteen pixels to the block. So a car is
built in its own space (x along it, the front at +x; y up from the road; z across it) out of boxes that are cut wherever they
cross a sixteen-pixel line, and each cut piece takes the part of its picture that lies where it is. A strip painted on one row of
a side's picture is therefore one strip along the whole car.

The lit parts (headlights and tail lights) are a third model for each car, drawn over the others at full brightness. The wheel is
one model for all of them, and a wider one for the muscle car's back axle; the game turns it.

Writes the models and the entity's name. --check verifies everything. --sheet PATH draws a page for review: every car from the
side, from above, from the front and from behind.

Drawing or checking, it refuses a model in which two faces of different colours lie in one plane and overlap (tools/flicker.py).
"""
from pathlib import Path
import argparse
import json
import flicker
import math
from PIL import Image

from draw_borrasca_town_art import shade, new, fill, dot, element
from flicker import fights

ROOT = Path(__file__).resolve().parents[1]
A = ROOT / 'src/main/resources/assets/the_oldest_house'
NS = 'the_oldest_house:'
DIR = 'block/calder_car/'
P = NS + DIR
# The four that drive, and two that stand in the burger place's lot all night (0.4.485): a sedan and a pickup in other paint.
# 0.4.736: and The list's deputy's patrol car, a sedan in two tones with a light bar (TownCar.CRUISER).
KINDS = ('wagon', 'pickup', 'sedan', 'muscle', 'blue', 'white', 'cruiser')
FACES = ('north', 'south', 'east', 'west', 'up', 'down')
# Half a car's length and half its width, in pixels; where its axles are along it; a wheel's radius, and how high its hub is.
L, W = 36, 15
AXLE, RADIUS, HUB = 21, 5.5, 5.5
# What is added to a car's own x to put each half inside a model's reach, and to its z.
FRONT, BACK, ACROSS = -10, 26, 8
PAINT = {'wagon': '#c4b188', 'pickup': '#8c392c', 'sedan': '#2e4a3d', 'muscle': '#b5461f', 'blue': '#4f7391', 'white': '#d6d2c6', 'cruiser': '#dcdbd5'}
SLIP = .05
# 0.4.715: the blue sedan's driver's door, along the car between its back and front edges; where it hinges (x, z); and what is added to
# the car's own x and z to put the door's model in a model's reach.
DOOR_X = (-1, 13)
HINGE = (13, -15)
DOOR_DX, DOOR_DZ = 3, 24


# ---------------------------------------------------------------------------------------------------------------- the pictures
def paint(kind, seed):
    return new(PAINT[kind], seed, 3)


def side(kind, seed):
    """A car's side: its paint, the bright strip along the belt, the dark sill under the doors, and a door's seam every block."""
    im = new(PAINT[kind], seed, 3)
    for y in range(16):
        dot(im, 0, y, shade(PAINT[kind], -30))
    fill(im, 0, 6, 16, 7, '#c9ccd0')
    fill(im, 0, 11, 16, 13, shade(PAINT[kind], -42))
    if kind == 'cruiser':
        # 0.4.736: the patrol car's two tones: dark below the belt, its own paint above.
        for y in range(7, 16):
            for x in range(1, 16):
                dot(im, x, y, shade('#1d1f22', (x * 7 + y * 3) % 5 - 2))
        fill(im, 0, 7, 16, 8, '#c9ccd0')
    return im


def wood():
    """The wagon's panels: boards along the car, in a pale frame top and bottom."""
    im = new('#7b5330', 48101, 4)
    for y in (5, 9):
        fill(im, 0, y, 16, y + 1, '#5f3f22')
    for x, y in ((3, 3), (11, 7), (6, 10), (13, 4)):
        dot(im, x, y, '#684626')
    fill(im, 0, 4, 16, 5, '#d8c9a0'); fill(im, 0, 10, 16, 11, '#d8c9a0')
    for y in range(4, 11):
        dot(im, 0, y, '#d8c9a0')
    return im


def vinyl():
    im = new('#1d1c1b', 48102, 4)
    for y in range(0, 16, 4):
        for x in range((y // 4) % 2, 16, 2):
            dot(im, x, y, '#2a2826')
    return im


def striped(kind, seed):
    """The muscle car from above: two black stripes down the middle of it."""
    im = new(PAINT[kind], seed, 3)
    fill(im, 0, 1, 16, 3, '#161616'); fill(im, 0, 13, 16, 15, '#161616')
    return im


def glass():
    """A window at night: dark, with the street's light lying across it."""
    im = new('#18222b', 48103, 2)
    for i in range(16):
        dot(im, i, 15 - i, '#31434f')
        if i < 15:
            dot(im, i + 1, 15 - i, '#24323c')
    return im


def inside():
    return new('#0d0d0f', 48104, 2)


def chrome():
    im = new('#b9bcc0', 48105, 3)
    fill(im, 0, 0, 16, 1, '#dfe2e5'); fill(im, 0, 15, 16, 16, '#8e9196')
    return im


def grille():
    """Dark, with bright bars across it two pixels apart."""
    im = new('#151517', 48106, 2)
    for y in range(1, 16, 3):
        fill(im, 0, y, 16, y + 1, '#a9acb1')
    return im


def headlight():
    """Lit: a warm white lens in a bright ring."""
    im = new('#fff3c4', 48107, 2)
    for x in range(16):
        for y in range(16):
            if x % 5 == 0 or y % 4 == 0:
                dot(im, x, y, '#f2dc93')
    return im


def taillight():
    im = new('#c2241c', 48108, 4)
    for y in range(0, 16, 3):
        fill(im, 0, y, 16, y + 1, '#e9483a')
    return im


def tyre():
    return new('#19191b', 48109, 3)


def hubcap():
    """A wheel from the side: the bright cap, a dark ring of holes round it, and the tyre."""
    im = new('#19191b', 48110, 2)
    fill(im, 5, 5, 11, 11, '#b9bcc0'); fill(im, 6, 4, 10, 12, '#b9bcc0'); fill(im, 4, 6, 12, 10, '#b9bcc0')
    for x, y in ((6, 6), (9, 6), (6, 9), (9, 9)):
        dot(im, x, y, '#4b4d52')
    fill(im, 7, 7, 9, 9, '#e3e5e8')
    return im


def under():
    return new('#101012', 48111, 2)


def doorcard():
    """0.4.715: a door's lining: dark vinyl in panels, a seam round them, and the bright trim along its top."""
    im = new('#262a33', 48114, 3)
    for y in (4, 10):
        fill(im, 0, y, 16, y + 1, '#1a1d24')
    for x in (0, 8):
        for y in range(4, 16):
            dot(im, x, y, '#1a1d24')
    fill(im, 0, 0, 16, 1, '#8e9196')
    return im


def seat():
    """0.4.715: a bench seat's vinyl, tucked and rolled: pleats along it, each with a lighter crown."""
    im = new('#2b2f3a', 48115, 3)
    for x in range(0, 16, 4):
        for y in range(16):
            dot(im, x, y, '#1c1f27'); dot(im, x + 2, y, '#363b48')
    return im


def pumpkin():
    im = new('#d9731c', 48112, 4)
    for x in (0, 5, 10, 15):
        for y in range(16):
            dot(im, x, y, '#b3570f')
    fill(im, 6, 0, 10, 1, '#5d6b2a')
    return im


def bed():
    """The pickup's bed: worn boards."""
    im = new('#6b6a66', 48113, 5)
    for y in (3, 7, 11, 15):
        fill(im, 0, y, 16, y + 1, '#4f4e4a')
    return im


def textures():
    out = {}
    for i, kind in enumerate(KINDS):
        out[f'{DIR}{kind}.png'] = paint(kind, 48120 + i)
        out[f'{DIR}{kind}_side.png'] = side(kind, 48130 + i)
    out.update({DIR + 'muscle_top.png': striped('muscle', 48140), DIR + 'wood.png': wood(), DIR + 'vinyl.png': vinyl(), DIR + 'glass.png': glass(),
                DIR + 'inside.png': inside(), DIR + 'chrome.png': chrome(), DIR + 'grille.png': grille(), DIR + 'headlight.png': headlight(),
                DIR + 'taillight.png': taillight(), DIR + 'tyre.png': tyre(), DIR + 'hubcap.png': hubcap(), DIR + 'under.png': under(),
                DIR + 'pumpkin.png': pumpkin(), DIR + 'bed.png': bed(), DIR + 'doorcard.png': doorcard(), DIR + 'seat.png': seat(),
                DIR + 'bar_red.png': bar('#d0281f', 48150), DIR + 'bar_blue.png': bar('#2a52c9', 48151)})
    return out


# ---------------------------------------------------------------------------------------------------------------- the pieces
def cuts(lo, hi):
    """Where a length is cut, so that no piece of it crosses a sixteen-pixel line."""
    out = [lo]; k = math.floor(lo / 16) * 16 + 16
    while k < hi - 1e-6:
        out.append(k); k += 16
    out.append(hi)
    return out


def tile(v0, v1):
    base = math.floor(v0 / 16 + 1e-9) * 16
    return round(v0 - base, 3), round(v1 - base, 3)


def box(parts, lo, hi, tex):
    """A box in the car's own space, cut on the sixteen-pixel lines. {@code tex} is one picture for every face, or a picture for each
    of: side (north and south), end (east and west), top, under, and any face by its own name. A face that would lie against the
    next cut piece of the same box is left out."""
    if isinstance(tex, str):
        tex = {'all': tex}

    def pick(face):
        group = {'north': 'side', 'south': 'side', 'east': 'end', 'west': 'end', 'up': 'top', 'down': 'under'}[face]
        return tex.get(face, tex.get(group, tex.get('all')))
    xs, ys, zs = cuts(lo[0], hi[0]), cuts(lo[1], hi[1]), cuts(lo[2], hi[2])
    for i in range(len(xs) - 1):
        for j in range(len(ys) - 1):
            for k in range(len(zs) - 1):
                x0, x1, y0, y1, z0, z1 = xs[i], xs[i + 1], ys[j], ys[j + 1], zs[k], zs[k + 1]
                lx, ly, lz = tile(x0, x1), tile(y0, y1), tile(z0, z1)
                uv = {'south': [lx[0], 16 - ly[1], lx[1], 16 - ly[0]], 'north': [16 - lx[1], 16 - ly[1], 16 - lx[0], 16 - ly[0]],
                      'east': [16 - lz[1], 16 - ly[1], 16 - lz[0], 16 - ly[0]], 'west': [lz[0], 16 - ly[1], lz[1], 16 - ly[0]],
                      'up': [lx[0], lz[0], lx[1], lz[1]], 'down': [lx[0], 16 - lz[1], lx[1], 16 - lz[0]]}
                outer = {'west': i == 0, 'east': i == len(xs) - 2, 'down': j == 0, 'up': j == len(ys) - 2, 'north': k == 0, 'south': k == len(zs) - 2}
                faces = {f: pick(f) for f in FACES if outer[f] and pick(f)}
                if faces:
                    parts.append(element([round(x0, 3), round(y0, 3), round(z0, 3)], [round(x1, 3), round(y1, 3), round(z1, 3)], faces,
                                         {f: [round(v, 3) for v in uv[f]] for f in faces}))


def both(parts, lo, hi, tex):
    """The same box on each side of the car."""
    box(parts, lo, hi, tex)
    box(parts, [lo[0], lo[1], -hi[2]], [hi[0], hi[1], -lo[2]], tex)


class Car:
    def __init__(self, kind):
        self.kind, self.body, self.lit = kind, [], []
        self.skin = {'side': kind + '_side', 'end': kind, 'top': kind, 'under': 'under'}


def lower(c, top=13, back_top=None, back_from=None, door=None):
    """The body below the windows: a tub between the wheels, and the sides with their arches cut out. The pickup's is lower behind its cab.
    0.4.715: with a door (its span along the car), the door is cut out of the left side: there only the sill is left, and the tub there
    is the car's floor."""
    p, skin = c.body, c.skin
    spans = [(-L, L, top)] if back_from is None else [(-L, back_from, back_top), (back_from, L, top)]
    for x0, x1, t in spans:
        if door:
            # behind the door, the floor under it, and in front of it; their faces toward the open door are the car's dark inside
            box(p, [x0, 3.5, -10.5], [door[0], t, 10.5], {'top': skin['top'], 'under': 'under', 'west': skin['end'], 'east': 'inside'})
            box(p, [door[0], 3.5, -10.5], [door[1], 5, 10.5], {'top': 'inside', 'under': 'under'})
            box(p, [door[1], 3.5, -10.5], [x1, t, 10.5], {'top': skin['top'], 'under': 'under', 'east': skin['end'], 'west': 'inside'})
        else:
            box(p, [x0, 3.5, -10.5], [x1, t, 10.5], {'top': skin['top'], 'under': 'under', 'end': skin['end']})
        cut = sorted({x0, x1} | {v for v in (-AXLE - 7, -AXLE + 7, AXLE - 7, AXLE + 7) if x0 < v < x1})
        for a, b in zip(cut, cut[1:]):
            arch = any(abs((a + b) / 2 - s * AXLE) < 7 for s in (-1, 1))
            if not arch or t > 11.5:
                lo, hi = [a, 11.5 if arch else 3.5, 10.5], [b, t, W]
                if not door:
                    both(p, lo, hi, skin); continue
                box(p, lo, hi, skin)
                left = sorted({a, b} | {v for v in door if a < v < b})
                for u, v in zip(left, left[1:]):
                    inside = door[0] <= u and v <= door[1]
                    box(p, [u, lo[1], -W], [v, 5.5 if inside else hi[1], -10.5], skin)
    both(p, [-L - 1.5, 4, -W - .5], [-L, 6.5, 0], 'chrome')      # bumpers, in two halves so that neither is longer than a block
    both(p, [L, 4, -W - .5], [L + 1.5, 6.5, 0], 'chrome')
    box(p, [L, 7.5, -8.5], [L + .3, 12, 8.5], 'grille')
    for s in (-1, 1):
        z0, z1 = (9, 14) if s > 0 else (-14, -9)
        box(c.lit, [L, 8, z0], [L + .35, 11.5, z1], 'headlight')
        box(c.lit, [-L - .35, 8, z0], [-L, 11, z1], 'taillight')


def cabin(c, x0, x1, back=3, front=3, roof=None, pillars=(), open_sides=False, low=13, mid=17.5, top=21.5, door=None):
    """The glass, in two steps so that the screens lean; its pillars, in the car's paint and a little proud of the glass; and the roof.
    0.4.715: with a door, the glass over it has no left side, and nothing between it and the rest of the glass: it is the car's inside."""
    p, skin = c.body, c.skin
    pane = {'side': 'inside' if open_sides else 'glass', 'end': 'glass', 'top': 'glass'}
    if door:
        d0 = door[0] + .2                                  # a little in front of the pillar behind the door, so their ends never share a plane
        box(p, [x0, low, -14], [d0, mid, 14], {'west': 'glass', 'side': 'glass', 'top': 'glass', 'east': 'inside'})
        box(p, [d0, low, -14], [x1, mid, 14], {'south': 'glass', 'east': 'glass', 'top': 'glass'})
        box(p, [x0 + back, mid, -14], [d0, top, 14], {'west': 'glass', 'side': 'glass', 'top': 'glass', 'east': 'inside'})
        box(p, [d0, mid, -14], [x1 - front, top, 14], {'south': 'glass', 'east': 'glass', 'top': 'glass'})
    else:
        box(p, [x0, low, -14], [x1, mid, 14], pane)
        box(p, [x0 + back, mid, -14], [x1 - front, top, 14], pane)
    for a, b, full in pillars:
        # A pillar at an end of the glass stands a little past it, and none of them ends level with the glass: no two faces share a plane.
        shift = .2 if b == x1 else -.2 if a == x0 else 0
        both(p, [a + shift, low, 13.6], [b + shift, top - SLIP if full else mid + SLIP, 14.4], {'side': skin['end'], 'end': skin['end'], 'top': skin['end']})
    box(p, [x0 + back - .5, top, -14.5], [x1 - front + .5, top + 1.5, 14.5], {'all': roof or c.kind, 'under': 'inside'})


def wagon():
    c = Car('wagon'); lower(c)
    cabin(c, -34, 13, back=1.5, pillars=((11, 13, False), (-3, -1, True), (-19, -17, True), (-34, -32, False)))
    for a, b in ((-L + 1, -AXLE - 7), (-AXLE + 7, AXLE - 7), (AXLE + 7, L - 1)):       # the wood, between the arches
        both(c.body, [a, 5.5, W], [b, 12, W + .3], {'side': 'wood', 'end': 'wood', 'top': 'wood', 'under': 'wood'})
    for z in (-10.5, 9.5):                                                           # the roof rack
        box(c.body, [-30, 23, z], [4, 23.8, z + 1], 'chrome')
    for x in (-29, -14, 1):
        box(c.body, [x, 23.8, -10.5], [x + 1, 24.4, 10.5], 'chrome')
    return c


def pickup(name='pickup', pumpkins=True):
    c = Car(name); lower(c, back_top=9, back_from=-2)
    # The bed: its floor is the lowered tub, boarded over; its walls, its front and its gate. Two pumpkins ride in it.
    for a, b, low in ((-L, -AXLE - 7, 9), (-AXLE - 7, -AXLE + 7, 11.5), (-AXLE + 7, -2, 9)):      # its walls, clear of the wheels under them
        both(c.body, [a, low, 13], [b, 15, W], c.skin)
    box(c.body, [-3.5, 9, -13], [-2, 15, 13], {'side': c.kind, 'end': c.kind, 'top': c.kind})
    box(c.body, [-L, 9, -13], [-L + 1.5, 15, 13], {'side': c.kind, 'end': c.kind, 'top': c.kind})
    box(c.body, [-L + 1.5, 9, -13], [-3.5, 9.3, 13], {'top': 'bed'})
    cabin(c, -2, 14, back=0, front=2.5, pillars=((12, 14, False), (-2, 0, True)))
    if pumpkins:
        box(c.body, [-23, 9.3, -8], [-17, 14.3, -2], 'pumpkin'); box(c.body, [-29, 9.3, 2], [-24, 13.3, 7], 'pumpkin')
        box(c.body, [-20.5, 14.3, -5.5], [-19.5, 15.5, -4.5], 'vinyl'); box(c.body, [-27, 13.3, 4], [-26, 14.4, 5], 'vinyl')
    return c


def sedan(name='sedan', door=None):
    c = Car(name); lower(c, door=door)
    cabin(c, -17, 13, roof='vinyl', pillars=((11, 13, False), (-3, -1, True), (-17, -15, False)), door=door)
    if door:
        interior(c, door)
    return c


def cruiser():
    """0.4.736: The list's deputy's patrol car: the sedan in two tones with its own roof, a spotlight on the driver's pillar, and a light
    bar across the roof whose two lamps are lit."""
    c = Car('cruiser'); lower(c)
    cabin(c, -17, 13, pillars=((11, 13, False), (-3, -1, True), (-17, -15, False)))
    box(c.body, [10.6, 17.4, -16.2], [12.4, 18.8, -14.6], 'chrome')                      # the spotlight, on the driver's pillar
    box(c.body, [-3.5, 23.05, -11], [3.5, 23.6, 11], {'all': 'chrome', 'under': 'under'})   # the bar's base, on the roof
    box(c.lit, [-3, 23.6, -10.5], [3, 25.4, -0.2], 'bar_red')                            # the bar: one lamp each side
    box(c.lit, [-3, 23.6, 0.2], [3, 25.4, 10.5], 'bar_blue')
    return c


def bar(colour, seed):
    """0.4.736: a lamp of the patrol car's light bar, lit: its colour behind ribbed glass."""
    im = new(colour, seed, 4)
    for x in range(0, 16, 3):
        fill(im, x, 0, x + 1, 16, shade(colour, 40))
    return im


def interior(c, door):
    """0.4.715: what is seen through the open door: the far side's lining, the bench seat and its back, the wheel on its column, the
    dash, and the inside of the windscreen and of the roof over the front."""
    p = c.body; d0, d1 = door
    box(p, [d0, 5, 10], [d1, 21.4, 10.3], {'north': 'inside'})                               # the far side, lined
    box(p, [d0, 5, -10.4], [7, 8.5, 9.8], {'top': 'seat', 'north': 'seat', 'east': 'seat'})   # the bench
    box(p, [-2.6, 8.5, -10.4], [0, 17, 9.8], {'top': 'seat', 'north': 'seat', 'east': 'seat'})  # its back
    box(p, [8.4, 10.5, -8.6], [9, 16.5, -3.4], {'all': 'vinyl'})                              # the wheel, seen edge on
    box(p, [9, 12.6, -6.4], [11, 13.4, -5.6], {'all': 'inside'})                              # its column
    box(p, [11, 10.8, -13.8], [12.6, 13.5, 9.8], {'top': 'vinyl', 'west': 'inside', 'north': 'inside'})   # the dash
    box(p, [12.6, 13.6, -13.9], [12.8, 17.4, 9.9], {'west': 'inside'})                      # the windscreen, from inside
    box(p, [9.6, 17.6, -13.9], [9.8, 21.4, 9.9], {'west': 'inside'})
    box(p, [9.8, 17.3, -13.9], [12.6, 17.45, 9.9], {'down': 'inside'})                       # the step of the screen, from under it


def door_parts():
    """0.4.715: the driver's door, shut, in the car's own space: its panel in the car's paint, the sill's dark band under it and the
    belt's strip across it as the side has them; its window in its frame; its handle; inside, its lining and armrest."""
    parts = []; d0, d1 = DOOR_X; skin = {'north': 'blue_side', 'south': 'doorcard', 'top': 'blue', 'end': 'blue', 'under': 'blue'}
    box(parts, [d0, 5.5, -W], [d1, 13, -12.8], skin)
    box(parts, [d0, 13, -14.6], [d0 + .8, 20.5, -13.4], {'all': 'blue'})                     # the frame behind the glass
    box(parts, [d0 + .8, 13, -14.2], [d1 - 2, 17.5, -13.8], {'side': 'glass', 'end': 'glass', 'top': 'glass'})
    box(parts, [d0 + .8, 17.5, -14.2], [d1 - 3, 20.5, -13.8], {'side': 'glass', 'end': 'glass'})
    box(parts, [d0, 20.5, -14.6], [d1 - 3, 21.2, -13.4], {'all': 'blue'})                    # the frame over it
    box(parts, [1.5, 10.5, -W - .35], [4.5, 11.2, -W], {'all': 'chrome'})                     # the handle
    box(parts, [2, 9, -12.8], [9, 10, -11.8], {'all': 'vinyl'})                               # the armrest
    box(parts, [8, 11, -12.8], [9, 11.6, -12.6], {'all': 'chrome'})                           # the lever inside
    out = []
    for e in parts:
        f = dict(e); f['from'] = [round(e['from'][0] + DOOR_DX, 3), e['from'][1], round(e['from'][2] + DOOR_DZ, 3)]
        f['to'] = [round(e['to'][0] + DOOR_DX, 3), e['to'][1], round(e['to'][2] + DOOR_DZ, 3)]
        out.append(f)
    return out


def muscle():
    c = Car('muscle'); c.skin = {**c.skin, 'top': 'muscle_top'}; lower(c)
    cabin(c, -16, 6, back=4, front=3, roof='muscle_top', pillars=((4, 6, False), (-16, -14, False)), open_sides=True, top=20.5)
    box(c.body, [-24, 13, -13], [-16, 16, 13], {'side': c.kind, 'end': c.kind, 'top': 'muscle_top'})      # the fastback, stepping down
    box(c.body, [14, 13, -4], [24, 14.5, 4], {'side': 'vinyl', 'end': 'grille', 'top': 'vinyl'})            # the scoop
    box(c.body, [-L, 15, -13], [-L + 3, 16, 13], {'all': c.kind})                                       # the spoiler, on two posts
    both(c.body, [-L + 1, 13, 9], [-L + 2, 15, 10.5], {'all': c.kind})
    return c


CARS = {'wagon': wagon, 'pickup': pickup, 'sedan': sedan, 'muscle': muscle, 'blue': lambda: sedan('blue'), 'white': lambda: pickup('white', False), 'cruiser': cruiser}


def wheel(wide):
    """A wheel about (8, 8): the tyre an eight-sided ring made of four slabs through the hub, each a hair narrower than the last so
    that no two of their sides share a plane; and a cap on each face of it."""
    parts = []; half = round(RADIUS * math.tan(math.pi / 8), 3)
    for i, (dims, angle) in enumerate((((RADIUS, half), 0), ((half, RADIUS), 0), ((RADIUS, half), 45), ((RADIUS, half), -45))):
        w = wide / 2 - i * SLIP
        # 0.4.846: a patch of the rubber as large as each face; a patch of twelve pixels by twelve had been pressed onto all of them, two and three to one.
        x, y, z = (round(2 + 2 * v, 3) for v in (*dims, w))
        uv = {'north': [2, 2, x, y], 'south': [2, 2, x, y], 'east': [2, 2, z, y], 'west': [2, 2, z, y], 'up': [2, 2, x, z], 'down': [2, 2, x, z]}
        parts.append(element([round(8 - dims[0], 3), round(8 - dims[1], 3), round(8 - w, 3)], [round(8 + dims[0], 3), round(8 + dims[1], 3), round(8 + w, 3)],
                             {'all': 'tyre'}, uv, {'angle': angle, 'axis': 'z', 'origin': [8, 8, 8]} if angle else None))
    w = wide / 2 + .2
    parts.append(element([4, 4, round(8 - w, 3)], [12, 12, round(8 + w, 3)], {'north': 'hubcap', 'south': 'hubcap'}, {'north': [4, 4, 12, 12], 'south': [4, 4, 12, 12]}))
    return parts


def shifted(parts, front):
    """One half of a car's pieces, moved into a model's reach."""
    out = []
    for e in parts:
        x0, x1 = e['from'][0], e['to'][0]
        if (front and x0 < -1e-6) or (not front and x1 > 1e-6) or (front and x1 <= 1e-6 and x0 <= -1e-6):
            continue
        if not front and x0 >= -1e-6:
            continue
        dx = FRONT if front else BACK
        f = dict(e); f['from'] = [round(e['from'][0] + dx, 3), e['from'][1], round(e['from'][2] + ACROSS, 3)]
        f['to'] = [round(e['to'][0] + dx, 3), e['to'][1], round(e['to'][2] + ACROSS, 3)]
        out.append(f)
    return out


def model(parts, particle):
    keys = sorted({f['texture'][1:] for e in parts for f in e['faces'].values()})
    return {'ambientocclusion': False, 'render_type': 'minecraft:cutout', 'textures': {**{k: P + k for k in keys}, 'particle': P + particle}, 'elements': parts}


def models():
    m = {}
    for kind, build in CARS.items():
        c = build()
        m[f'{kind}_front'] = model(shifted(c.body, True), kind)
        m[f'{kind}_back'] = model(shifted(c.body, False), kind)
        m[f'{kind}_lit_front'] = model(shifted(c.lit, True), 'headlight')
        m[f'{kind}_lit_back'] = model(shifted(c.lit, False), 'taillight')
    # 0.4.715: the blue sedan with its driver's door open, and the door.
    c = sedan('blue', door=DOOR_X)
    m['blue_open_front'] = model(shifted(c.body, True), 'blue')
    m['blue_open_back'] = model(shifted(c.body, False), 'blue')
    m['blue_door'] = model(door_parts(), 'blue')
    m['wheel'] = model(wheel(4), 'tyre')
    m['wheel_wide'] = model(wheel(5), 'tyre')
    return m


def files():
    return {f'models/{DIR}{key}.json': obj for key, obj in models().items()}


NAMES = {'entity.the_oldest_house.town_car': 'Car'}


# ---------------------------------------------------------------------------------------------------------------- review
def review(path):
    """Every car from the side, from above, from the front and from behind, at four screen pixels to the pixel: each face painted from
    its own picture, the nearer over the farther."""
    images = {k.split(DIR)[1][:-4]: v for k, v in textures().items()}
    S = 4

    def paste(page, ox, oy, tex, uv, x0, y0, x1, y1, flip=False):
        im = images[tex]; u0, v0, u1, v1 = uv
        w, h = max(1, round((x1 - x0) * S)), max(1, round((y1 - y0) * S))
        for i in range(w):
            for j in range(h):
                u = u0 + (u1 - u0) * (i + .5) / w; v = v0 + (v1 - v0) * (j + .5) / h
                px = im.getpixel((min(15, max(0, int(u))), min(15, max(0, int(v)))))
                X, Y = ox + round(x0 * S) + i, oy - round(y1 * S) + j
                if 0 <= X < page.width and 0 <= Y < page.height and px[3]:
                    page.putpixel((X, Y), px)
    page = Image.new('RGBA', (1500, len(CARS) * 250 + 20), (70, 84, 96, 255))
    for row, (kind, build) in enumerate(CARS.items()):
        c = build(); parts = c.body + c.lit; oy = 20 + row * 250 + 150
        # the side, seen from +z: south faces, the nearer (greater z) last
        for e in sorted((e for e in parts if 'south' in e['faces']), key=lambda e: e['to'][2]):
            f = e['faces']['south']; paste(page, 190, oy, f['texture'][1:], f['uv'], e['from'][0], e['from'][1], e['to'][0], e['to'][1])
        for s in (-1, 1):                                                                    # the wheels, as discs
            for i in range(-22, 23):
                for j in range(-22, 23):
                    if i * i + j * j <= 22 * 22:
                        page.putpixel((190 + s * AXLE * S + i, oy - round(HUB * S) + j), (25, 25, 27, 255) if i * i + j * j > 10 * 10 else (185, 188, 192, 255))
        # from above: up faces, the higher last. x across the page, z down it.
        for e in sorted((e for e in parts if 'up' in e['faces']), key=lambda e: e['to'][1]):
            f = e['faces']['up']; paste(page, 560, oy - 20, f['texture'][1:], f['uv'], e['from'][0], -e['to'][2], e['to'][0], -e['from'][2])
        # the front: east faces, the nearer (greater x) last. z across the page, mirrored as it is seen.
        for e in sorted((e for e in parts if 'east' in e['faces']), key=lambda e: e['to'][0]):
            f = e['faces']['east']; paste(page, 980, oy, f['texture'][1:], f['uv'], -e['to'][2], e['from'][1], -e['from'][2], e['to'][1])
        for e in sorted((e for e in parts if 'west' in e['faces']), key=lambda e: -e['from'][0]):
            f = e['faces']['west']; paste(page, 1280, oy, f['texture'][1:], f['uv'], e['from'][2], e['from'][1], e['to'][2], e['to'][1])
    page.save(path)


def main():
    args = argparse.ArgumentParser()
    args.add_argument('--check', action='store_true')
    args.add_argument('--sheet')
    args = args.parse_args()
    if args.sheet:
        review(args.sheet); return
    check = args.check
    images, data = textures(), files()
    names = {k.split(DIR)[1] for k in images}
    for key, obj in data.items():
        for tex in obj['textures'].values():
            assert tex.split(DIR)[1] + '.png' in names, (key, tex)
        for e in obj['elements']:
            for v in e['from'] + e['to']:
                assert -16 <= v <= 32, (key, e['from'], e['to'])
            for a, b in zip(e['from'], e['to']):
                assert b - a <= 16 + 1e-6, (key, e['from'], e['to'])
            for f in e['faces'].values():
                assert all(0 <= v <= 16 for v in f['uv']), (key, e['from'], e['to'], f)
        clash = fights(obj['elements'])
        assert not clash, (key, [(obj['elements'][a]['from'], obj['elements'][a]['to'], fa, obj['elements'][b]['from'], obj['elements'][b]['to'], fb, n)
                                 for a, fa, b, fb, n in clash[:4]])
    for rel, im in images.items():
        path = A / 'textures' / rel
        if check:
            with Image.open(path) as actual:
                assert actual.convert('RGBA').tobytes() == im.tobytes(), rel
        else:
            path.parent.mkdir(parents=True, exist_ok=True); im.save(path, optimize=True)
    for rel, obj in data.items():
        path = A / rel
        if check:
            assert json.loads(path.read_text()) == flicker.settled(obj), rel
        else:
            path.parent.mkdir(parents=True, exist_ok=True); path.write_text(flicker.dumps(obj, indent=2) + '\n')
    lang_path = A / 'lang/en_us.json'; lang = json.loads(lang_path.read_text())
    for key, name in NAMES.items():
        if check:
            assert lang.get(key) == name, key
        else:
            lang[key] = name
    if not check:
        lang_path.write_text(flicker.dumps(lang, indent=2, ensure_ascii=False) + '\n')
    print(('Verified' if check else 'Drew') + f" Calder Falls's cars: {len(images)} textures, {len(data)} models.")


if __name__ == '__main__':
    main()

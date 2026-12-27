#!/usr/bin/env python3
"""The bathroom of the trailer in the goatman's woods, drawn again (0.4.843): its sink, its toilet and the window over them.

Each of the three had one picture of 256 pixels or more squeezed onto small boxes: chrome in stripes finer than any block's, a sink whose bowl was painted on
a flat lid, so that it looked the same with water in it and without. Here a pixel of a picture is a pixel of the model. The sink is a hollow basin on the
wall with a drain in it, a ledge that bears the tap and its two knobs, and the bent pipe below; with the plug in, water stands in it. The toilet has a seat
with a round front over a bowl one can look into. The window has a frame with a sill, and a sash of its own with one pane, hung by its upper edge; open, the
sash is swung in.

They are the family's own pictures. The three older ones (trailer_sink_atlas, trailer_toilet_atlas, trailer_bathroom_window) stay where they are because
art/inventory/cast_0465.json holds them, but no model shows them any more. Run with '--check' to confirm the committed files.
"""
from boxwork import Boxwork, art, even, plate, put, tube, lying
from redrawn import finish, flat, tone

CHINA, RIM, SHADE, INSIDE = '#e4ded2', '#f3efe7', '#c4bcae', '#d3ccbf'
CHROME, SHINE, DULL, HOLE = '#a3abaf', '#d9dfe1', '#6c757a', '#3f4549'
WATER, DEEP, GLINT = '#7fabba', '#648f9f', '#b9d8e0'
china, chrome = plate(CHINA, 9, -18), tube(CHROME, lift=22)


def under(base=CHINA, shadow=1):
    """What stands below an edge that juts out over it: its upper rows lie in the shadow of that edge."""
    def paint(w, h):
        im = plate(base, 0, -18)(w, h)
        for x in range(w):
            for y in range(min(shadow, h)):
                put(im, x, y, tone(base, -30))
        return im
    return paint


def hollow(w, h):
    """The inner side of a wall: darker toward the bottom."""
    im = flat(w, h, INSIDE, f'hollow {w} {h}', 1)
    for x in range(w):
        put(im, x, h - 1, tone(INSIDE, -14))
    return im


def pool(im, x0, y0, x1, y1, cut=0):
    """Still water: dark along the two sides that keep the light off it, one glint."""
    for y in range(y0, y1):
        for x in range(x0, x1):
            if cut and x in (x0, x1 - 1) and y in (y0, y1 - 1):
                continue
            put(im, x, y, DEEP if x == x0 or y == y0 else WATER)
    return im


# ------------------------------------------------------------------------------------------------ the sink
def sink():
    B = Boxwork('block/trailer_fixtures/sink'); b = B.box
    # Its bottom as somebody bent over it sees it: shadow by the wall and on the left, and the drain.
    empty = flat(10, 9, INSIDE, 'basin', 1)
    for x in range(10):
        put(empty, x, 0, tone(INSIDE, -20))
    for y in range(9):
        put(empty, 0, y, tone(INSIDE, -20))
    empty.paste(art(['lllc', 'lddm', 'lddm', 'cmmm'], {'l': SHINE, 'c': CHROME, 'm': DULL, 'd': HOLE}), (3, 3))
    full = pool(flat(10, 9, WATER, 'water', 1), 0, 0, 10, 9)
    for x, y in ((6, 2), (7, 2), (5, 3), (3, 6), (4, 6)):
        put(full, x, y, GLINT)
    ledge = plate(RIM, 4, -12)(12, 2)

    def knob(ink):
        top = art(['sc', 'cd'], {'s': SHINE, 'c': CHROME, 'd': DULL}); put(top, 0, 0, ink)
        return top
    boxes = [
        # the basin: a bottom and four walls, its corners cut
        b(3, 8, 4, 13, 9, 13, even(SHADE), up=empty, down=even(tone(SHADE, -10))),
        b(3, 9, 3, 13, 12, 4, china, south=hollow, up=even(RIM), down=even(SHADE)),
        b(2, 9, 4, 3, 12, 13, china, east=hollow, up=even(RIM), down=even(SHADE)),
        b(13, 9, 4, 14, 12, 13, china, west=hollow, up=even(RIM), down=even(SHADE)),
        b(2, 9, 13, 14, 13, 15, china, up=ledge, down=even(SHADE)),
        b(2, 9, 15, 14, 14, 15.5, china, up=even(RIM), down=even(SHADE)),
        # the tap and its knobs
        b(7, 13, 13, 9, 15, 15, chrome, up=even(SHINE), down=None),
        b(7, 14, 9, 9, 15, 13, lying(CHROME), up=plate(SHINE, 0, -26), down=even(DULL), south=None),
        b(7, 13, 9, 9, 14, 10, even(CHROME), up=None, down=even(HOLE)),
        b(11, 13, 13, 13, 14, 15, even(CHROME), up=knob('#b8432f'), down=None),
        b(3, 13, 13, 5, 14, 15, even(CHROME), up=knob('#3f6fa3'), down=None),
        # the drain below it, bent once before it goes into the wall
        b(7, 3, 7, 9, 8, 9, chrome, up=None, down=even(DULL)),
        b(7, 3, 9, 9, 5, 11, lying(CHROME), up=even(SHINE), down=even(DULL), north=None, south=None),
        b(7, 3, 11, 9, 7, 13, chrome, up=even(SHINE), down=even(DULL)),
        b(7, 5, 13, 9, 7, 15.5, lying(CHROME), up=even(SHINE), down=even(DULL), north=None)]
    B.piece('models/block/trailer/sink_empty.json', boxes)
    B.piece('models/block/trailer/sink_filled.json', boxes + [b(3, 10, 4, 13, 11, 13, None, up=full)])
    return B


# ------------------------------------------------------------------------------------------------ the toilet
def toilet():
    B = Boxwork('block/trailer_fixtures/toilet'); b = B.box
    bowl = flat(6, 9, INSIDE, 'bowl', 1)
    for x in range(6):
        put(bowl, x, 3, tone(INSIDE, -20))
    for y in range(3, 9):
        put(bowl, 0, y, tone(INSIDE, -20))
    pool(bowl, 1, 4, 5, 8, cut=1); put(bowl, 3, 5, GLINT); put(bowl, 2, 6, GLINT)
    # The seat in one piece, though it is five boxes: a ring with a round front, light along its far and its left edge.
    ring = art([
        'llllllllll',
        'lsssssssss',
        'ls......sd',
        'ls......sd',
        'ls......sd',
        'ls......sd',
        'ls......sd',
        'ls......sd',
        'lssssssssd',
        '.dddddddd.'], {'l': '#f8f5ee', 's': '#ece7dc', 'd': '#d8d1c4'})
    seat = B.whole(3, 8, 2, 13, 9, 12, even('#dcd6c9'), up=ring, down=even(SHADE))
    tank = under()(8, 7)
    B.piece('models/block/trailer/toilet.json', [
        b(5, 0, 5, 11, 1, 14, china, up=even(RIM), down=even(SHADE)),
        b(6, 1, 6, 10, 4, 13, under(), up=None, down=None),
        b(5, 4, 4, 11, 6, 13, under(), up=bowl, down=even(SHADE)),
        # the bowl's walls, in the shadow of the seat; the last goes on back as the shelf that bears the tank
        b(4, 6, 3, 12, 8, 4, under(), south=hollow, up=None, down=even(SHADE)),
        b(4, 6, 4, 5, 8, 12, under(), east=hollow, up=None, down=even(SHADE)),
        b(11, 6, 4, 12, 8, 12, under(), west=hollow, up=None, down=even(SHADE)),
        b(5, 6, 10, 11, 8, 14, china, north=hollow, up=even(RIM), down=even(SHADE)),
        b(4, 8, 2, 12, 9, 3, of=seat), b(5, 8, 3, 11, 9, 4, of=seat), b(5, 8, 10, 11, 9, 12, of=seat, down=None),
        b(3, 8, 3, 5, 9, 12, of=seat), b(11, 8, 3, 13, 9, 12, of=seat),
        b(4, 8, 12, 12, 15, 15, china, north=tank, up=None, down=even(SHADE)),
        b(3, 15, 11, 13, 16, 15, even('#dcd6c9'), up=plate(RIM, 5, -12), down=even(SHADE)),
        b(8, 13, 11, 11, 14, 12, even(CHROME), north=art(['sco'], {'s': DULL, 'c': SHINE, 'o': CHROME}), up=even(SHINE), down=even(DULL), south=None)])
    return B


# ------------------------------------------------------------------------------------------------ the window
def window():
    B = Boxwork('block/trailer_fixtures/window'); b = B.box
    frame, sash, seam = '#cdc1aa', '#ece4d4', '#8d8270'
    wood, light, dark = even(frame), even(tone(frame, 14)), even(tone(frame, -24))
    pane = art(['............'] * 11, {})
    for x, y in ((1, 4), (2, 3), (3, 2), (4, 1), (9, 9), (10, 8)):
        put(pane, x, y, '#dcebee' if y < 6 else '#c2dbe1')
    around = [
        b(0, 0, 7.5, 16, 2, 8.5, plate(frame, 14, -24), up=light, down=dark),
        b(0, 2, 7.5, 1, 15, 8.5, wood, east=dark, up=None, down=None),
        b(15, 2, 7.5, 16, 15, 8.5, wood, west=light, up=None, down=None),
        b(0, 15, 7.5, 16, 16, 8.5, wood, up=light, down=dark)]
    lit, low = even(sash), even(tone(sash, -30))
    latch = flat(12, 1, tone(sash, -8), 'rail', 1); put(latch, 5, 0, '#9c7b3c'); put(latch, 6, 0, '#6f5527')

    def hung(spin):
        return [
            b(1, 2, 7, 2, 15, 8, lit, east=low, up=lit, down=low, spin=spin),
            b(14, 2, 7, 15, 15, 8, lit, west=lit, up=lit, down=low, spin=spin),
            b(2, 14, 7, 14, 15, 8, lit, east=None, west=None, down=low, spin=spin),
            b(2, 2, 7, 14, 3, 8, even(tone(sash, -8)), north=latch, east=None, west=None, up=lit, down=low, spin=spin),
            b(2, 3, 7.4, 14, 14, 7.6, None, north=pane, south=pane.transpose(0), spin=spin)]
    B.piece('models/block/trailer/bathroom_window_closed.json', around + hung(None), render='cutout')
    B.piece('models/block/trailer/bathroom_window_open.json', around + hung({'origin': [8, 15, 7.5], 'axis': 'x', 'angle': 45}), render='cutout')
    return B


def main():
    pictures, data = {}, {}
    for B in (sink(), toilet(), window()):
        data.update(B.models()); pictures[B.sheet.name] = B.sheet.image()
    finish(__doc__, 'trailer_fixtures', pictures, data, "the trailer's sink, toilet and bathroom window")


if __name__ == '__main__':
    main()

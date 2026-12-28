#!/usr/bin/env python3
"""Five things of the bar at the last stop (0.4.850): the stool, the booth's table, the lamp over the pool table, the cap that lies by the broken post
out in the field, and the tray on the cabinets behind the counter.

Each of their sides had been two or three pixels of a color card stretched over it, so that a pixel of the stool's foot was as large as four of the
floor it stands on. Every side has a patch of its own size here, a pixel to a unit. The ring for the feet is a ring now and not a plate, and the
underside of the table is wood.

The rest of the bar, and the color card its other small things use, are drawn by tools/generate_last_stop_assets.py.

Usage: python3 tools/draw_last_stop_fittings.py [--check]
"""
from redrawn import NS, Sheet, art, finish, model, part

STEEL = {'L': '#e2e6ea', 'l': '#d0d5da', 'c': '#bcc1c8', 'd': '#9aa0a8', 'D': '#7b818a', 'k': '#5c6169'}
SEAT = {'r': '#8c1c22', 'R': '#a02a2e', 'd': '#70141a', 'D': '#5a0f15', 'b': '#3c0a0e'}
SHADE = {'L': '#3a8058', 'l': '#2d6a48', 'g': '#245c3a', 'd': '#1c4a2e', 'D': '#143824', 'w': '#e6ddc4', 'b': '#ffeeba', 'B': '#fff8dc', 'k': '#17171a', 'K': '#26262a', 'y': '#caa24c'}
CAP = {'R': '#c83a34', 'r': '#b02422', 'd': '#8e1c1c', 'D': '#701616', 'w': '#ece8e0', 'W': '#f8f4ec', 'g': '#cfcabf', 'G': '#b4afa4', 'k': '#2a2224', 'y': '#e0b040'}
TRAY = {'W': '#f6f3ea', 'w': '#ece9df', 'g': '#d6d2c6', 'G': '#bcb8ac', 'r': '#b02422', 'R': '#c8403a', 'd': '#8e1c1c', 'c': '#efe6cc', 'y': '#deb85c', 'Y': '#f0d488', 'o': '#b08a3c', 'L': '#e8f6f2', 'q': '#c8e0d8', 'e': '#aecdc4', 'E': '#94b6ac'}
KETCHUP = {'R': '#d0403a', 'r': '#b02422', 'd': '#8a1a1a', 'w': '#ece9df', 'g': '#cfcabf'}

SHEET = Sheet('block/last_stop/fittings', 48)
PATCHES = [
    (STEEL, {
        # A round foot as well as sixteen pixels can: its corners in shadow, the light on it from the upper left.
        'foot': '''dlllld
                   lLLlcc
                   lLlccd
                   llcccd
                   lccddd
                   dcdddD''',
        'foot_edge': 'lllccd',
        'post': '''Lc
                   Lc
                   ld
                   ld
                   Lc
                   ld
                   ld
                   ld
                   ld
                   dD''',
        'ring': '''.llllcc.
                   l.....cc
                   L......d
                   l......d
                   l......d
                   c......D
                   cc....dD
                   .cdddDD.''',
        'ring_edge': '.Lllccd.',
        'band': 'lLLlllccd',
        'rim': 'lLllllcllllcllcd',
        'box': '''LLl
                  ldd
                  ldd''',
        'box_side': '''Ll
                       cd
                       cd''',
        # The box of paper napkins: the slot with a white corner standing out of it.
        'box_top': '''lll
                      dkd'''}),
    (SEAT, {
        # Vinyl drawn down to a button in the middle, and a welt around the edge.
        'seat': '''drrrrrrD
                   rRRRRRrd
                   rRRRRrrd
                   rRRDbrrd
                   rRRbDrrd
                   rRrrrrrd
                   rrrrrrdd
                   DddddddD''',
        'seat_side': '''RRRrrrrd
                        rddrrddD'''}),
    (SHADE, {
        # Enameled tin, a seam at each corner, and white inside with the bulb's light on it.
        'shade': '''lLLLLLlllg
                    lLLllllggg
                    gllggggggd
                    dggggddddD''',
        'shade_top': '''lLLLLLllgg
                        LlllllgggD
                        LlgggggddD
                        LlggggggdD
                        LlggyyggdD
                        LlggyyggdD
                        LlggggggdD
                        lggggggddD
                        ggddddddDD
                        gDDDDDDDDD''',
        'inside': '''wwwwwwwwww
                     wbbbbbbbbw
                     wbbBBBBbbw
                     wbBBBBBBbw
                     wbBBBBBBbw
                     wbBBBBBBbw
                     wbBBBBBBbw
                     wbbBBBBbbw
                     wbbbbbbbbw
                     wwwwwwwwww''',
        'bulb': 'bBBb',
        'cord': '''K
                   k
                   K
                   k'''}),
    (CAP, {
        # The crown from above: the button, four seams, red foam before and white mesh behind.
        'crown': '''RRrrrd
                    RRrrrd
                    Rrwwrd
                    gwwwwg
                    wgwgwg
                    gwgwgG''',
        'front': '''RRRrrr
                    Rwwwwr
                    rryyrd''',
        'side': '''RRrwgw
                   Rrrgwg
                   rrdwgG''',
        'back': '''gwgwgw
                   wkkkkg
                   gwgwgG''',
        # The brim, its two front corners cut; its edge runs around them.
        'brim': '''.Rr.
                   RRrr
                   Rrrd''',
        'brim_front': '.rr.',
        'brim_side': '.rd',
        'crown_edge': 'Rrrrdd',
        'mesh_edge': 'gwgwgG',
        'shell': '''kkkkkk
                    kkkkkk
                    kkkkkk
                    kkkkkk
                    kkkkkk
                    kkkkkk'''}),
    (TRAY, {
        'tray': '''gwwwwwwg
                   wWwwwwww
                   wwwwwwww
                   wwwwwwwg
                   wwwwwwgg
                   gwwwwwgG''',
        'tray_edge': 'WWwwwwgg',
        # A can of coffee with a paper label and a brass lid.
        'can': '''RRr
                  ccc
                  rrd
                  ddd''',
        'glass': '''Lq
                    qe
                    ee''',
        'glass_top': '''Lq
                        qE''',
        'lid': 'Yyo',
        'lid_top': '''Yyy
                      yoy
                      yyo'''}),
    (KETCHUP, {'ketchup': '''R
                             r
                             w
                             r''',
               'nozzle': 'w',
               'red': 'r'}),
]
for ink, patches in PATCHES:
    for key, rows in patches.items():
        SHEET.put(key, art(rows, ink))


def p(lo, hi, all_=None, **more):
    return part(SHEET, lo, hi, all_, **more)


POST = [p((7, 1, 7), (9, 8, 9), None, north='post', south='post', east='post', west='post')]
STOOL = [p((5, 0, 5), (11, 1, 11), 'foot_edge', up='foot', down='foot'), *POST,
         p((4, 4, 4), (12, 4.5, 12), 'ring_edge', up='ring', down='ring'),
         p((4, 8, 4), (12, 10, 12), 'seat_side', up='seat', down='seat'),
         p((3.8, 8.5, 3.8), (12.2, 9, 12.2), 'band', only=('north', 'south', 'east', 'west'))]
TABLE = [p((5, 0, 5), (11, 1, 11), 'foot_edge', up='foot', down='foot'),
         p((7, 1, 7), (9, 11, 9), None, north='post', south='post', east='post', west='post'),
         p((0, 11, 0), (16, 12, 16), 'rim', up='#f', down='#d'),
         p((6, 12, 7), (9, 14.5, 9), 'box', up='box_top', east='box_side', west='box_side', only=('north', 'south', 'east', 'west', 'up')),
         p((11, 12, 7), (12, 15, 8), 'ketchup', up='red', only=('north', 'south', 'east', 'west', 'up')),
         p((11.25, 15, 7.25), (11.75, 16, 7.75), 'nozzle', only=('north', 'south', 'east', 'west', 'up'))]
GLOW = {'neoforge_data': {'block_light': 15, 'sky_light': 15}}
LAMP = [p((7.5, 12, 7.5), (8.5, 16, 8.5), 'cord', up='cord', down='cord'), p((3, 8, 3), (13, 12, 13), 'shade', up='shade_top', only=('north', 'south', 'east', 'west', 'up')),
        {**p((3, 7.98, 3), (13, 8, 13), 'inside', only=('down',)), **GLOW}, {**p((6, 7, 6), (10, 8, 10), 'bulb', down=('inside', 3, 3), only=('north', 'south', 'east', 'west', 'down')), **GLOW}]
CAP_LEFT = [p((5, 0, 6), (11, 2.5, 12), None, north='front', south='back', east='!side', west='side', up='crown', down='shell'),
            p((5.5, 2.5, 6.5), (10.5, 3, 11.5), 'crown_edge', up='crown', south='mesh_edge', only=('north', 'south', 'east', 'west', 'up')),
            p((6, 0, 3), (10, .5, 6), None, up='brim', down='!brim', north='brim_front', west='brim_side', east='!brim_side')]


def glass(x, y, z):
    """A small tumbler."""
    return p((x - 1, y, z - 1), (x + 1, y + 3, z + 1), 'glass', up='glass_top', only=('north', 'south', 'east', 'west', 'up'))


BACK_BAR = [p((0, 0, 1), (16, 10, 16), '#d', north='#c', up='#t'),
            p((1.5, 10, 4), (9, 10.5, 10), 'tray_edge', up='tray', only=('north', 'south', 'east', 'west', 'up')), glass(3, 10.5, 6), glass(6, 10.5, 8),
            p((11.5, 10, 6), (14.5, 13.5, 9), 'can', only=('north', 'south', 'east', 'west')),
            p((11.5, 13.5, 6), (14.5, 14.5, 9), 'lid', up='lid_top', only=('north', 'south', 'east', 'west', 'up'))]
OWN = NS + 'block/last_stop/'
MODELS = {
    'stool': model(SHEET, STOOL, 's', render='cutout'),
    'booth_table': model(SHEET, TABLE, None, render='cutout', f=OWN + 'formica', d=OWN + 'dark_wood'),
    'pool_lamp': model(SHEET, LAMP, 's', render='cutout'),
    'cap': model(SHEET, CAP_LEFT, 's', render='cutout'),
    'back_bar_1': model(SHEET, BACK_BAR, None, render='cutout', c=OWN + 'cabinet', t=OWN + 'counter_top', d=OWN + 'dark_wood'),
}

if __name__ == '__main__':
    finish(__doc__, 'last_stop_fittings', {SHEET.name: SHEET.image()}, {f'models/block/last_stop_{name}.json': m for name, m in MODELS.items()}, "the bar's fittings")

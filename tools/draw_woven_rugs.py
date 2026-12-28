#!/usr/bin/env python3
"""0.4.846: the stories' rugs, runners and mats, each woven for its own room (docs/LAST_DRAWINGS_0_4_846.md).

They had been squares of the game's wool side by side, a flat field of one color with no edge. A rug has a border now on every side where it
ends, whatever its size. Each weave is one sheet of sixteen pieces, sixteen pixels to a block: which of its four sides end there, counted
north 1, east 2, south 4, west 8. The pattern of the field runs on from block to block, and so does the border along an edge.
"""
import random

from PIL import Image

import redrawn
from redrawn import NS, mix, tone
from draw_cold_room_art import shade

FAR = 99


def row(line, inks):
    """A course of the border: one letter for each pixel along the edge, over and over."""
    return lambda along: inks[line[along % len(line)]]


def plain(color):
    return lambda along: color


def band(rows, inks):
    return [row(line, inks) for line in rows]


def solid(*colors):
    return [plain(color) for color in colors]


# --- what the fields are woven in: every one of them comes round again after sixteen pixels -------------------------------------------------
def dotted(ground, ink, spots, heart=None):
    """A small cross at each spot."""
    marks = {}
    for (cx, cy) in spots:
        for dx, dy in ((0, 0), (1, 0), (-1, 0), (0, 1), (0, -1)):
            marks[((cx + dx) % 16, (cy + dy) % 16)] = heart if heart and dx == dy == 0 else ink
    return lambda x, y: marks.get((x, y), ground)


def drawn(rows, inks):
    """A pattern written out, eight or sixteen pixels each way."""
    return lambda x, y: inks[rows[y % len(rows)][x % len(rows[0])]]


def stripes(colors, across=True):
    return lambda x, y: colors[(y if across else x) % len(colors)]


def net(ground, line, knot, size=16, between=False):
    """Diamonds, and a knot in the middle of each: in the middle of every block, or where four of them meet."""
    half = size // 2; away = half if between else 0

    def at(x, y):
        x, y = x + away, y + away
        u, v = abs(x % size - half + .5), abs(y % size - half + .5)
        return line if u + v == half else knot if u + v == 1 else ground
    return at


def rings(ground, inks, between=False):
    """A medallion in every block, or where four of them meet: inks from its middle outward."""
    def at(x, y):
        if between:
            x, y = (x + 8) % 16, (y + 8) % 16
        return inks.get(int(abs(x - 7.5) + abs(y - 7.5)), ground)
    return at


def check(a, b):
    """A lumberman's check: two colors in squares, and where one crosses the other every second thread of each."""
    both = mix(a, b, .5)

    def at(x, y):
        u, v = x // 8, y // 8
        return a if u == v == 0 else b if u == v == 1 else mix(both, a if (x + y) % 2 else b, .35)
    return at


def twill(a, b):
    """The slant of a woolen blanket."""
    return lambda x, y: a if (x + y) % 4 < 2 else b


def coir(ground, seed):
    """Short stiff fibers, no two alike."""
    rnd = random.Random('coir ' + seed); look = [[rnd.choice((-13, -7, -3, 0, 0, 4, 9)) for _ in range(16)] for _ in range(16)]
    return lambda x, y: shade(tone(ground, 0), look[y][x])


def rags(colors, seed):
    """Strips of old cloth woven across: every row its own color, every few pixels another scrap."""
    rnd = random.Random('rags ' + seed); cuts = [[rnd.choice((-9, -4, 0, 0, 5)) for _ in range(6)] for _ in range(16)]; off = [rnd.randrange(3) for _ in range(16)]
    return lambda x, y: shade(tone(colors[y % len(colors)], 0), cuts[y][((x + off[y]) % 16) // 3])


KEY = ('xxxxxx..', 'x....x..', 'x.xx.x..', '..x..xxx')
LEAVES = ('..x.....', '.xox..x.', '..x..xox', '......x.')
WAVE = ('x...xxx.', '.x.x...x', '..x.....')
LOZENGE = ('................', '....x...........', '...x.x..........', '..x.l.x.........', '.x.lol.x........', '..x.l.x.........', '...x.x..........', '....x...........', '................', '............x...', '...........x.x..',
           '..........x.l.x.', '.........x.lol.x', '..........x.l.x.', '...........x.x..', '............x...')
VINE = ('....xx..........', '...x..x.....o...', '..x....x...ooo..', '..x.....x...o...', '...x.....x..x...', '....x.....xx....', '.....x...x......', 'xx....xxx.......',
        '..x...........xx', '...x....xx...x..', '.o..x..x..x.x...', 'ooo..xx....x....', '.o....x.........', '.x.....x........', '..x.....x.....xx', '...xxx...xxxxx..')
PINES = ('................', '...l.........o..', '..xxx...........', '...x............', '..xxx...........', '.xxxxx.....l....', '...o......xxx...', '...o.......x....', '..........xxx...', '.........xxxxx..', '...........o....', '...........o....', '.....o..........', '................', '................', '................')
WHEELS = ('....xxxxxxxx....', '..xxooooooooxx..', '.xxoollllllooxx.', '.xoll......lloxx'[:16], 'xxol..xxxx..loxx', 'xol..xxooxx..lox', 'xol.xxollox..lox'[:16], 'xol.xollllox.lox',
          'xol.xollllox.lox', 'xol..xollox..lox'[:16], 'xol..xxooxx..lox', 'xxol..xxxx..loxx', '.xoll......lloxx'[:16], '.xxoollllllooxx.', '..xxooooooooxx..', '....xxxxxxxx....')
# The manor's (0.4.850): beads and blossoms by turns down the middle of a runner, a briar along one, and the bands of a flat-woven rug.
LINKS = ('.....oxhhxo.....', '......oxxo......', '.....l.oo.l.....', '......l..l......', '.......xx.......', '......xoox......', '.....xo..ox.....', '....xo.hh.ox....',
         '....xo.hh.ox....', '.....xo..ox.....', '......xoox......', '.......xx.......', '......l..l......', '.....l.oo.l.....', '......oxxo......', '.....oxhhxo.....')
BRIAR = ('................', '................', '................', '................', '.......o......xx', 'x.....oho....x..', '.x.....o..l.x...', '..xxx.....lx....',
         '.....x....x.l...', '......x..x..l..o', 'o......xx.....oh', '...............o', '................', '................', '................', '................')
KILIM = ('dddddddddddddddd', 'aaaaaaaaaaaaaaaa', 'bb..bb..bb..bb..', 'aaaaaaaaaaaaaaaa', '...cc......cc...', '..cbbc....cbbc..', '.cbccbc..cbccbc.', 'cbccccbccbccccbc',
         'cbccccbccbccccbc', '.cbccbc..cbccbc.', '..cbbc....cbbc..', '...cc......cc...', 'aaaaaaaaaaaaaaaa', 'bb..bb..bb..bb..', 'aaaaaaaaaaaaaaaa', 'dddddddddddddddd')
BUNTING = ('aaaaaaa.bbbbbbb.', '.aaaaa...bbbbb..', '..aaa.....bbb...', '...a.......b....')

# --- the rugs: the border from the outside in, and the field. `ends`: another border where a rug is cut across ----------------------------
WEAVES = {
    # The painted interior's parlor: the pattern its rug always had, with a border at last.
    'parlor': dict(edge=solid('#33281d', '#5b4934', '#a3946c', '#5b4934', '#5b4934', '#a3946c'), field=drawn(LOZENGE, {'.': '#62664f', 'x': '#8a8a69', 'o': '#b1a27e', 'l': '#6c6f55'})),
    # The hotel: the dining room's carpet, the caretaker's, two bedrooms' and a bathroom's mat.
    'hotel_dining': dict(edge=solid('#2a1416', '#a58445') + band(KEY, {'x': '#94703c', '.': '#3b1b20'}) + solid('#a58445', '#54191e'),
                         field=dotted('#6d2529', '#571a1f', ((4, 4), (12, 12)), '#a07a42')),
    'hotel_music': dict(edge=solid('#26362c', '#3b5142', '#3b5142', '#b3a67c', '#3b5142'), field=net('#7f7550', '#968a60', '#4d5a41')),
    'hotel_red': dict(edge=solid('#3c1d1c', '#cdb891') + band(LEAVES, {'x': '#a9695a', 'o': '#d9c49a', '.': '#5c2826'}) + solid('#cdb891'),
                      field=dotted('#87403a', '#a4604f', ((4, 4), (12, 12)), '#d2b78c')),
    'hotel_blue': dict(edge=solid('#1f2c3f', '#b5a47a', '#2f435c') + band(WAVE, {'x': '#8fa3b4', '.': '#2f435c'}) + solid('#2f435c', '#b5a47a'),
                       field=net('#41597a', '#50698a', '#a9b4b8', 8)),
    'hotel_bath': dict(edge=solid('#b9b4a8', '#dedacf', '#dedacf', '#a9a598'), field=stripes(('#dbd7cc', '#dbd7cc', '#cbc6ba', '#cbc6ba'))),
    # The front room somebody keeps in the corner house: gray and green, with the red of the paper's flowers.
    'corner': dict(edge=solid('#424c49', '#66726e', '#c9c0a6', '#66726e') + band(('..x...o.', '.x.x.oxo', 'x...x.o.'), {'x': '#a9ab93', 'o': '#8f4a3f', '.': '#66726e'}) + solid('#66726e', '#c9c0a6'),
                   field=drawn(VINE, {'.': '#87918c', 'x': '#7a8580', 'o': '#959d95'})),
    # The Mother's den: strips of whatever was worn through, woven across, and a fringe at both ends.
    'den': dict(edge=solid('#3a2b20'), ends=[row('ab', {'a': '#c4ab7c', 'b': '#5a4430'}), row('ab', {'a': '#a98f63', 'b': '#7a5f40'}), plain('#4a3626')],
                field=rags(('#7b4b2d', '#7b4b2d', '#6a3f28', '#a8894f', '#a8894f', '#3f342c', '#3f342c', '#7f3a2d', '#7f3a2d', '#7f3a2d', '#53616d', '#53616d', '#bda97e', '#6a4a30', '#6a4a30', '#8d6b41'), 'den')),
    # The house of the missing sleep: the bathroom's mat, the child's stars, the big bedroom's roses, the runner down the hall between them.
    'sleep_bath': dict(edge=solid('#6d9092', '#a9c7c5', '#a9c7c5', '#7ea1a2'), field=stripes(('#93b7b6', '#93b7b6', '#83a8a8', '#83a8a8'))),
    'sleep_stars': dict(edge=solid('#1f2c44', '#8ea3b6', '#28395a', '#28395a'), field=dotted('#33496e', '#c9b876', ((8, 7), (0, 15)), '#efe2ac')),
    'sleep_roses': dict(edge=solid('#5d4a47', '#c8bba9') + band(('..o...x.', '.ooo.x..', '..o.x...', '...x....'), {'o': '#c78f86', 'x': '#7d7f66', '.': '#8a625e'}) + solid('#c8bba9'),
                        field=dotted('#a3978a', '#94887b', ((4, 4), (12, 12)), '#b58f86')),
    'sleep_hall': dict(edge=solid('#2c3527', '#5a6848', '#c6ba91', '#5a6848'), field=dotted('#6a7852', '#586642', ((8, 3), (0, 11)), '#b0654c')),
    # The child's corner in Hide and Clap: bunting along the edge, and dots.
    'clap': dict(edge=solid('#5a4326') + band(BUNTING, {'a': '#a4483a', 'b': '#4c6a84', '.': '#e0cd97'}) + solid('#b08a3c'),
                 field=dotted('#c69d45', '#d9b663', ((4, 4), (12, 12)), '#ecdcab')),
    # The cabin at Pinehook: a lumberman's check.
    'cabin': dict(edge=solid('#1d1819', '#4a1f20', '#1d1819'), field=check('#7c2b27', '#262021')),
    # The nursery: faded to the color of its paper, with the same curls along the edge.
    'nursery': dict(edge=solid('#46361c', '#7d6130') + band(('..xxx...', '.x...x..', 'xx.x..xx', '...xx...'), {'x': '#a98d4c', '.': '#6b5127'}) + solid('#7d6130'),
                    field=drawn(VINE, {'.': '#b99e55', 'x': '#a48943', 'o': '#c8b06a'})),
    # The Whalestoe's office: ribbed matting, bound along the edge.
    'ward': dict(edge=solid('#2a231c', '#473a2c'), field=stripes(('#66543f', '#5b4a37', '#4a3c2d', '#5b4a37'))),
    # The window cleaner's corridor, and the aisle of Peabody & Sons.
    'corridor': dict(edge=solid('#2b1416', '#5b2123', '#a98a4d', '#5b2123'), field=rings('#7a2c2b', {1: '#c3a566', 2: '#4d1b1e', 3: '#a98a4d', 4: '#5b2123'})),
    'aisle': dict(edge=solid('#1f1012', '#3b161b', '#86693a', '#3b161b'), field=dotted('#4c1d24', '#43181f', ((4, 4), (12, 12)), '#5e2a30')),
    # Zampano's: the runner down his hall, the carpet under his desk, the mat the cat keeps before his door.
    'zampano_hall': dict(edge=solid('#1d232b') + band(('..o.', '....'), {'o': '#c2b08a', '.': '#2d3a4a'}) + solid('#a98956'),
                         field=rings('#6b3528', {1: '#d0bd92', 2: '#2d3a4a', 3: '#2d3a4a', 4: '#8f5138', 5: '#53271f'})),
    'zampano_study': dict(edge=solid('#1f1a17', '#7a3b2c') + band(LEAVES, {'x': '#b3925c', 'o': '#d1c099', '.': '#66301f'}) + solid('#7a3b2c'),
                          field=rings('#36424f', {1: '#c2ad80', 2: '#7a3b2c', 3: '#7a3b2c', 4: '#53616d', 5: '#29333e'}, between=True)),
    'zampano_mat': dict(edge=solid('#4a3823', '#5f4a2f'), field=coir('#8a6d44', 'cat')),
    # Borrasca: the ranger station's, what the children hauled up into the tree house, the rugs of four homes, Earl's blanket, the service
    # station's mat.
    'ranger': dict(edge=solid('#1f241b', '#5a4a30', '#c2b083', '#5a4a30', '#2c3a2a'), field=drawn(PINES, {'.': '#3f5238', 'x': '#2f3f2c', 'o': '#6a5335', 'l': '#51663f'})),
    'treehouse': dict(edge=solid('#4b2c26'), ends=[row('ab', {'a': '#cbb891', 'b': '#7a4a3c'}), plain('#5f342b')],
                      field=rags(('#8f3f36', '#8f3f36', '#a35247', '#c4b189', '#8f3f36', '#5b6b70', '#5b6b70', '#8f3f36', '#a35247', '#a35247', '#c4b189', '#c4b189', '#6d3029', '#6d3029', '#8a7a4a', '#8f3f36'), 'tree')),
    'home_wheel': dict(edge=solid('#4a2a1a', '#b5642f', '#d9b878'), field=drawn(WHEELS, {'.': '#6b3d22', 'x': '#c0702f', 'o': '#dcb673', 'l': '#8c4f27'})),
    'home_braid': dict(edge=solid('#2f221a', '#8a6a48', '#4d3626', '#8a6a48'), field=drawn(('xx..oo..', '.xx..oo.', '..xx..oo', 'o..xx..o', 'oo..xx..', '.oo..xx.', '..oo..xx', 'x..oo..x'), {'.': '#5a3f2c', 'x': '#75563a', 'o': '#93754d'})),
    'home_moss': dict(edge=solid('#26301f', '#a99e6e') + band(LEAVES, {'x': '#8d9a5c', 'o': '#c6b87c', '.': '#3c4a2d'}) + solid('#a99e6e'), field=dotted('#55663a', '#48582f', ((4, 4), (12, 12)), '#7d8a50')),
    'home_teal': dict(edge=solid('#38403f', '#b9b5a4', '#b9b5a4', '#46787a'), field=stripes(('#a7a598', '#a7a598', '#a7a598', '#a7a598', '#5f8a89', '#a7a598', '#5f8a89', '#a7a598'))),
    'earl': dict(edge=solid('#3f4035'), field=twill('#66664f', '#5a5a45'), ends=solid('#3f4035', '#66664f', '#8a3a30', '#8a3a30', '#66664f', '#8a3a30')),
    # Blankets of the two camps, the explorers' and the one on the great stair's landing.
    'camp_brown': dict(edge=solid('#33251a'), field=twill('#6a4c33', '#5c412b'), ends=solid('#33251a', '#6a4c33', '#6a4c33', '#271c15', '#271c15', '#271c15', '#6a4c33', '#271c15')),
    'camp_gray': dict(edge=solid('#35373a'), field=twill('#7b7c78', '#6d6e6b'), ends=solid('#35373a', '#7b7c78', '#8d3f36', '#8d3f36', '#7b7c78', '#8d3f36')),
    'landing_brown': dict(edge=solid('#3a2a1c'), field=twill('#80613f', '#715435'), ends=solid('#3a2a1c', '#80613f', '#d1bd91', '#d1bd91', '#80613f', '#d1bd91')),
    'landing_green': dict(edge=solid('#232c22'), field=twill('#4d5e45', '#43523c'), ends=solid('#232c22', '#4d5e45', '#1f2620', '#1f2620', '#4d5e45', '#1f2620')),
    'station': dict(edge=solid('#1b1d1f', '#2c2f32'), field=stripes(('#3b3f42', '#24272a', '#3b3f42', '#33373a'), across=False)),
    # The black floor of the studio in Dead Air: a rubber mat for whoever stands at the prompter all night.
    'studio': dict(edge=solid('#101112', '#1f2123'), field=drawn(('x.x.', '....', 'x.x.', '....'), {'.': '#2a2d2f', 'x': '#1a1c1e'})),
    # Mara's cotton blanket, folded on the cot. The red one across a bunk aboard the Elk's yacht.
    'cot': dict(edge=solid('#c3bfb2'), field=twill('#e2dfd3', '#d8d4c6'), ends=solid('#c3bfb2', '#e2dfd3', '#6f8aa3', '#6f8aa3', '#e2dfd3')),
    'crew': dict(edge=solid('#5a1c1a'), field=twill('#96302b', '#872a26'), ends=solid('#5a1c1a', '#96302b', '#2c1a19', '#2c1a19', '#96302b', '#2c1a19')),
    # The mats: inside the household's door on the great stair, by the bed in the sphinx's dream, in the trailer's bathroom.
    'household': dict(edge=solid('#333a2b', '#4a543c', '#333a2b'), field=coir('#84663f', 'household')),
    'dream': dict(edge=solid('#4a4650'), ends=[row('ab', {'a': '#cfc6b4', 'b': '#6f6a78'}), plain('#4a4650')],
                  field=rags(('#8c7f8f', '#8c7f8f', '#a79a98', '#6f7487', '#6f7487', '#b9ad9c', '#8f6f74', '#8f6f74'), 'dream')),
    'trailer_bath': dict(edge=solid('#6f7440', '#8b9054'), field=drawn(('x..o', '.xx.', '.ox.', 'x..x'), {'.': '#ddd5be', 'x': '#cfc6ab', 'o': '#e8e2d0'})),
    # The household's rooms off the great staircase (0.4.848): under the table on Sundays, by the beds, before the fire in the front room.
    'lunch': dict(edge=solid('#1f2927', '#3d534d', '#cbbb93') + band(LEAVES, {'x': '#8c9c7a', 'o': '#bb6a5d', '.': '#3d534d'}) + solid('#cbbb93'),
                  field=dotted('#4b635a', '#40574f', ((4, 4), (12, 12)), '#ab8a60')),
    'rag': dict(edge=solid('#5d5a55'), ends=[row('ab', {'a': '#d9d0bb', 'b': '#7d776c'}), plain('#6b6761')],
                field=rags(('#8c9db0', '#8c9db0', '#c9bfa8', '#b98078', '#b98078', '#d4cbb6', '#6f8197', '#6f8197', '#c9bfa8', '#c9bfa8', '#9a8f7c', '#b98078', '#8c9db0', '#8c9db0', '#d4cbb6', '#7e8a70'), 'rag')),
    'hearth': dict(edge=solid('#2a1b18', '#6b382e', '#c4a066', '#6b382e') + band(('..x...x.', '.x.x.x.x'), {'x': '#a8764a', '.': '#5a2f28'}) + solid('#c4a066'),
                   field=net('#7b4336', '#8a5241', '#cda872', between=True)),
    # The manor's own (0.4.850): the runner down both of its halls, and on past the door at the end of the lower one; the one across the half
    # landing; the rug in the loft; the long one in the gallery.
    'manor_hall': dict(edge=solid('#260e11', '#551a1d', '#b48f4e', '#551a1d'), field=drawn(LINKS, {'.': '#6b2225', 'x': '#4a1519', 'o': '#a8844a', 'h': '#cfb27a', 'l': '#8a4a35'})),
    'manor_landing': dict(edge=solid('#1b2a20', '#35513c', '#b7a56c', '#35513c'), field=drawn(BRIAR, {'.': '#456549', 'x': '#2f4a35', 'o': '#a9a05f', 'h': '#cfc48c', 'l': '#8c9a5e'})),
    'manor_loft': dict(edge=solid('#24281d', '#4c5a3b'), ends=[row('ab', {'a': '#cdbd90', 'b': '#5a5a3c'}), plain('#3a4530')],
                       field=drawn(KILIM, {'.': '#5d6b45', 'a': '#3f4d33', 'b': '#c0a968', 'c': '#8d4a33', 'd': '#54663f'})),
    'manor_gallery': dict(edge=solid('#232a33', '#aeb2ad', '#3d4957') + band(LEAVES, {'x': '#8fa0ab', 'o': '#c9c3ad', '.': '#3d4957'}) + solid('#aeb2ad'),
                          field=rings('#5b6a79', {1: '#c9c3ad', 2: '#3d4957', 3: '#3d4957', 4: '#8493a0', 5: '#4c5a68'}, between=True)),
    # The cloth on the awnings of Borrasca's six shops, striped from the wall to the street.
    'awning_diner': dict(edge=solid('#74241f'), field=stripes(('#a8352e',) * 4 + ('#e2d6b8',) * 4)),
    'awning_antiques': dict(edge=solid('#26391f'), field=stripes(('#3f5f3a',) * 4 + ('#cdc198',) * 4)),
    'awning_station': dict(edge=solid('#aaa695'), field=stripes(('#e0dccd',) * 6 + ('#b8502f',) * 2)),
    'awning_doctor': dict(edge=solid('#6d8b99'), field=stripes(('#95b7c5',) * 2 + ('#e6e3d8',) * 2)),
    'awning_drug': dict(edge=solid('#1f5352'), field=stripes(('#2f7a78',) * 4 + ('#e6e0cc',) * 4)),
    'awning_bar': dict(edge=solid('#151210'), field=stripes(('#26211e',) * 5 + ('#5a2c26',) * 3)),
    # The flat in Second Person, from the first autumn on.
    'flat': dict(edge=solid('#573526', '#d5c39c', '#8b4b31'), field=drawn(('x.......', '.x.....x', '..x...x.', '...x.x..', '....x...', 'o.......', '.o.....o', '........'), {'.': '#a96540', 'x': '#d5c39c', 'o': '#7f4430'})),
}


def nearest(x, y, sides):
    """
    How far a pixel lies from the nearest edge, how far along it, and whether that edge is a cut end. A runner a block wide is cut at its two
    short ends, whichever way it lies; a wider rug at its north and its south.
    """
    north, east, south, west = (bool(sides & bit) for bit in (1, 2, 4, 8)); across = north and south and not (east and west)
    best = min(((y if north else FAR), 0, x, not across), ((15 - y if south else FAR), 1, x, not across),
               ((x if west else FAR), 2, y, across), ((15 - x if east else FAR), 3, y, across))
    return best[0], best[2], best[3]


def color(weave, x, y, sides):
    d, along, end = nearest(x, y, sides); edge = weave.get('ends', weave['edge']) if end else weave['edge']
    return edge[d](along) if d < len(edge) else weave['field'](x, y)


def sheet(name, weave=None):
    weave = weave or WEAVES[name]; rnd = random.Random('rug ' + name); thread = [[rnd.randint(-2, 2) for _ in range(16)] for _ in range(16)]
    im = Image.new('RGBA', (64, 64))
    for sides in range(16):
        for y in range(16):
            for x in range(16):
                c = color(weave, x, y, sides); c = tone(c, 0) if isinstance(c, str) else c
                im.putpixel((sides % 4 * 16 + x, sides // 4 * 16 + y), shade(c, thread[y][x] + (2 if (x + y) % 2 else -2)))
    return im


def laid(name, wide, deep, weave=None):
    """A whole rug as it lies, to be looked at."""
    s = sheet(name, weave); im = Image.new('RGBA', (wide * 16, deep * 16))
    for x in range(wide):
        for z in range(deep):
            sides = (z == 0) + 2 * (x == wide - 1) + 4 * (z == deep - 1) + 8 * (x == 0)
            im.paste(s.crop((sides % 4 * 16, sides // 4 * 16, sides % 4 * 16 + 16, sides // 4 * 16 + 16)), (x * 16, z * 16))
    return im


def piece(sides):
    """A piece of a rug a pixel thick: its share of the sheet on top, and along each side the outermost thread."""
    u, v = sides % 4 * 4, sides // 4 * 4
    return {'parent': 'minecraft:block/block', 'textures': {'particle': '#rug', 'rug': f'{NS}block/woven_rug/{next(iter(WEAVES))}'}, 'elements': [{'from': [0, 0, 0], 'to': [16, 1, 16], 'faces': {
        'up': {'uv': [u, v, u + 4, v + 4], 'texture': '#rug'}, 'down': {'uv': [u, v, u + 4, v + 4], 'texture': '#rug', 'cullface': 'down'},
        'north': {'uv': [u + 4, v, u, v + .25], 'texture': '#rug', 'cullface': 'north'}, 'south': {'uv': [u, v + 3.75, u + 4, v + 4], 'texture': '#rug', 'cullface': 'south'},
        'west': {'uv': [u, v, u + .25, v + 4], 'texture': '#rug', 'rotation': 270, 'cullface': 'west'}, 'east': {'uv': [u + 3.75, v, u + 4, v + 4], 'texture': '#rug', 'rotation': 90, 'cullface': 'east'}}}]}


# The rugs a chair or a table on legs stands on, and the floors they lie on (WovenRugFloorBlock): there the rug's piece lies in the floor itself.
UNDER = {'hotel_dining': 'minecraft:block/dark_oak_planks', 'hotel_music': f'{NS}block/stanley/lino', 'parlor': 'minecraft:block/dark_oak_planks',
         'home_wheel': 'minecraft:block/oak_planks', 'zampano_study': 'minecraft:block/dark_oak_planks', 'lunch': f'{NS}block/household_house/dark_boards',
         'rag': f'{NS}block/household_house/boards', 'hearth': f'{NS}block/household_house/boards'}


def floor(sides):
    u, v = sides % 4 * 4, sides // 4 * 4; side = {'texture': '#floor'}
    return {'parent': 'minecraft:block/block', 'textures': {'particle': '#rug', 'rug': f'{NS}block/woven_rug/{next(iter(UNDER))}', 'floor': next(iter(UNDER.values()))}, 'elements': [{'from': [0, 0, 0], 'to': [16, 16, 16], 'faces': {
        'up': {'uv': [u, v, u + 4, v + 4], 'texture': '#rug', 'cullface': 'up'}, **{to: {**side, 'cullface': to} for to in ('down', 'north', 'south', 'west', 'east')}}}]}


def pictures():
    return {f'block/woven_rug/{name}': sheet(name) for name in WEAVES}


def data():
    out = {f'models/block/woven_rug/piece_{sides}.json': piece(sides) for sides in range(16)}; states = {}
    for name in WEAVES:
        for sides in range(16):
            out[f'models/block/woven_rug/{name}_{sides}.json'] = {'parent': f'{NS}block/woven_rug/piece_{sides}', 'textures': {'rug': f'{NS}block/woven_rug/{name}'}}
            ends = ','.join(f'{side}={str(bool(sides & bit)).lower()}' for side, bit in (('east', 2), ('north', 1), ('south', 4)))
            states[f'{ends},weave={name},west={str(bool(sides & 8)).lower()}'] = {'model': f'{NS}block/woven_rug/{name}_{sides}'}
    out['blockstates/woven_rug.json'] = {'variants': states}
    out.update({f'models/block/woven_rug/floor_{sides}.json': floor(sides) for sides in range(16)}); states = {}
    for name, boards in UNDER.items():
        for sides in range(16):
            out[f'models/block/woven_rug/{name}_floor_{sides}.json'] = {'parent': f'{NS}block/woven_rug/floor_{sides}', 'textures': {'rug': f'{NS}block/woven_rug/{name}', 'floor': boards}}
            ends = ','.join(f'{side}={str(bool(sides & bit)).lower()}' for side, bit in (('east', 2), ('north', 1), ('south', 4)))
            states[f'{ends},weave={name},west={str(bool(sides & 8)).lower()}'] = {'model': f'{NS}block/woven_rug/{name}_floor_{sides}'}
    out['blockstates/woven_rug_floor.json'] = {'variants': states}
    return out


if __name__ == '__main__':
    redrawn.finish(__doc__, 'woven_rug', pictures(), data(), "the stories' rugs", record=False)

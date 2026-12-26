"""0.4.827, the story details at the game's own scale (docs/TEXTURES_0_4_827.md).

The owner, of three textures of the elk fan room: "when you come across textures like this, where the quality is out of whack with the
rest of the mod/minecraft, please revise them." Those three, and the pieces here with them, were squares of 64 pixels cut from a painted
sheet, the whole square squeezed onto every face of every box: a skull painted on all six sides of a crate, a doll with buttons on its
feet. Devil's Rock's pieces were drawn again in 0.4.241 (tools/draw_devils_rock_props.py) and the household's furniture in 0.4.453. This
draws the rest of the vignette_detail kinds: a pixel of the picture to a pixel of the model, each face its own part of its sheet.

The files keep their names, so a House that stands already shows the new ones. The outlines a hand meets are kept too
(house/VignetteDetailBlock), but for the elk's skull, which has antlers now, and the chess pieces.

- review_diary: an open field notebook, two exercise books and a pencil, the paper strip over a sealed box;
- review_notice, review_lake_map: what is pinned on the two boards on posts; review_chess: a board with a game on it;
- review_train, review_toy_blocks, review_doll, review_child_wall, hunt_child_fabric: a nursery's;
- hunt_recorder, hunt_tools, hunt_fan_diagram, hunt_cushion, hunt_curtain, hunt_fan_wallpaper, hunt_family_board: a living room's;
- hunt_hide, hunt_hunter_canvas, hunt_skull: a hunter's; entity/costume_scarecrow: the stands' costume;
- father_drag_snow (0.4.839), in four variants and four bends: the floor of the trench Father's leg has plowed at Holy Rabbit.

art/inventory/redrawn/story_details.json records what each replaced. --check verifies everything; --sheet PATH writes a contact sheet.
"""
import math
import random
import flicker
import redrawn
from redrawn import Sheet, art, flat, mix, part, speck, tone
from draw_cold_room_art import shade
from PIL import Image

WOOD = 'the_oldest_house:block/review_reading_wood'
PAGE, PAGE_D, INK = '#ddd2b4', '#bbad89', '#6d6350'
CORK, CORK_D, WHITE, YELLOW, SHADOW = '#a67c50', '#8f683f', '#e2dbc8', '#d9c78d', '#785433'
BONE, BONE_D, DARK, ANTLER, TIP = '#d6ccb0', '#b3a584', '#33291f', '#87694a', '#c9b48c'


# ------------------------------------------------------------------------------------------------ paper and books
def books():
    s = Sheet('block/review_diary', 32)
    s.put('pages', art('''
        PPPPDdPPPP
        PiiiDdiiiP
        PPPPDdPPPP
        PiiPDdiiPP
        PPPPDdPPPP
        PiiiDdPjPP
        PPPPDdjjjP
        PiPPDdPjPP
        PPPPDrPPPP''', {'P': PAGE, 'D': '#b4a682', 'd': '#cbbe9c', 'i': INK, 'j': '#87694a', 'r': '#9b2f2b'}))
    s.put('edges', art('\n'.join(('eEeeEeeeEeeEe', 'EeeEeeEeeEeeE')), {'e': PAGE, 'E': PAGE_D}))
    s.put('leaf', flat(11, 10, '#cdc09d', 82801, 2))
    cover = flat(12, 11, '#3d4d3f', 82802, 3)
    for x, y in ((0, 0), (10, 0), (0, 9), (10, 9)):
        for dx, dy in ((0, 0), (1, 0), (0, 1), (1, 1)):
            cover.putpixel((x + dx, y + dy), shade('#7d5b38', 4 if dx == dy == 0 else 0))
    s.put('cover', cover)
    s.put('under', flat(13, 12, '#7a3a33', 82803, 3))
    marbled = art('''
        kkm.mm.mmmm.
        kkmm..mmm.mm
        kkm.LLLLLLm.
        kkmmLiiiiL.m
        kk.mLLLLLLmm
        kkm.LiiiLLm.
        kkmmLLLLLL.m
        kk.mm.mm.mmm
        kkmm.mmm.m.m
        kkm.mm.mmmm.
        kkmmm.mm.mm.''', {'k': '#1e1e23', 'm': '#313239', '.': '#73747c', 'L': PAGE, 'i': INK})
    s.put('composition', marbled)
    s.put('pencil', art('pfyyyt', {'p': '#c98a86', 'f': '#9a9a9c', 'y': '#cfa034', 't': '#e0c391'}))
    tape = flat(4, 14, '#cbb98e', 82804, 3)
    for y in range(14):
        tape.putpixel((0, y), shade('#b5a276', 0))
    for x, y in ((1, 6), (2, 6), (1, 7), (2, 7)):
        tape.putpixel((x, y), shade('#97312b', 8 if (x, y) == (1, 6) else 0))
    s.put('tape', tape)
    # The notebook lies open on its cover for whoever stands before it: what is written there reads the right way up from the front.
    notebook = [part(s, [2, 0, 2], [14, .5, 13], 'cover'),
                part(s, [2.5, .5, 2.5], [13.5, 2, 12.5], 'edges', up='leaf', down=None),
                part(s, [3, 2, 3], [13, 2.3, 12], 'edges', up='!pages', down=None)]
    stack = [part(s, [1, 0, 2], [14, 1, 14], 'edges', up='under', down='under'),
             part(s, [3, 1, 1], [15, 2, 12], 'edges', up='!composition', down='under'),
             part(s, [2, 2, 4], [8, 2.7, 4.5], 'pencil', east=('pencil', 5, 0), west='pencil', down=None)]
    box = [part(None, [1, 0, 1], [15, 11, 15], '#w'), part(s, [6, 11, 1], [10, 11.2, 15], None, up='tape', only=('up',)), part(s, [6, 6.5, .8], [10, 11.2, 1], None, north=('tape', 0, 9), only=('north',))]
    return s, {'review_field_notebook': redrawn.model(s, notebook, 'cover'), 'review_diary_stack': redrawn.model(s, stack, 'composition'),
               'review_sealed_box': redrawn.model(s, box, None, w=WOOD)}


# ------------------------------------------------------------------------------------------------ boards on posts
def board(s, face):
    """The post, the board, and what is pinned on it, clear of the board's edge all round."""
    return [part(None, [7, 0, 7], [9, 10, 9], '#w'), part(None, [1, 10, 7], [15, 25, 9], '#w'), part(s, [2, 11, 6.8], [14, 24, 7], face)]


def notices():
    s = Sheet('block/review_notice', 16)
    s.put('notices', art('''
        cccdccccccdc
        cWrWWccYYgYc
        cWttWscYttYs
        cWWWWscYYYYs
        cWttWscYtYYs
        cWWWWscYYYYs
        ccssssccssss
        dccFFrFFcWrW
        cccFPQQFsWtW
        ccdFPPQFsWWW
        cccFPPPFsWtW
        cccFFFFFsWWW
        cdccssssscss''', {'c': CORK, 'd': CORK_D, 's': SHADOW, 'W': WHITE, 'Y': YELLOW, 't': '#7d7363', 'r': '#b13a31', 'g': '#4d7a52',
                          'F': '#d5cfbf', 'P': '#454f4b', 'Q': '#8b9a92'}))
    return s, {'review_notice_board': redrawn.model(s, board(s, 'notices'), 'notices', w=WOOD)}


def lake():
    s = Sheet('block/review_lake_map', 16)
    s.put('lake', art('''
        emmmmmmmmmme
        mtmmtmmmtmmm
        mmtmmbbbmmtm
        mtmbbbBbbmmm
        mmbbBBBbbmtm
        mmbBBBBbmmmm
        mtbbBBbbmmpm
        mmmbbbbmppkm
        mtmmbbmpmmmm
        mmmtmmpmmtmm
        mtmmmpmmtmmm
        mmmmpmmmmmtm
        emmmpmmmmmme''', {'m': '#cbb98a', 'e': '#ab9666', 't': '#667f4c', 'b': '#7ba2ae', 'B': '#5e8898', 'p': '#8f6f44', 'k': '#a8322b'}))
    return s, {'review_map_board': redrawn.model(s, board(s, 'lake'), 'lake', w=WOOD)}


# ------------------------------------------------------------------------------------------------ the chess table's game
GAME = {'w': 'Kg1 Rf1 Qd2 Bb3 Nf3 Pa2 Pb2 Pd4 Pf2 Pg2 Ph3', 'b': 'Kg8 Rf8 Qe7 Bc8 Nc6 Pa7 Pb7 Pe5 Pf7 Pg6 Ph7'}


def chess():
    s = Sheet('block/review_chess', 16)
    s.put('squares', art('\n'.join(''.join('wb'[(x + y) % 2] for x in range(8)) for y in range(8)), {'w': '#d6c197', 'b': '#5a3a27'}))
    s.put('w', art('hw\nwd', {'h': '#efe6cc', 'w': '#dfd3b3', 'd': '#bfb08b'})); s.put('b', art('hw\nwd', {'h': '#4a403b', 'w': '#2f2824', 'd': '#201b19'}))
    e = [part(None, [1, 0, 1], [15, 1, 15], '#w'), part(s, [2, 1, 2], [14, 1.2, 14], '#w', stretch=True, up='squares', down=None)]
    for side, men in GAME.items():
        for man in men.split():
            x, z = 2.75 + 1.5 * 'abcdefgh'.index(man[1]), 2.75 + 1.5 * (int(man[2]) - 1); z = 16 - z
            body, high = {'P': (.25, 1), 'R': (.4, 1.35), 'N': (.3, 1.5), 'B': (.28, 1.8), 'Q': (.32, 2.1), 'K': (.34, 2.4)}[man[0]]
            e += [part(s, [x - .45, 1.2, z - .45], [x + .45, 1.55, z + .45], side, stretch=True), part(s, [x - body, 1.55, z - body], [x + body, 1.2 + high, z + body], side, stretch=True)]
            if man[0] in 'KQ':
                w = .12 if man[0] == 'K' else .22
                e.append(part(s, [x - w, 1.2 + high, z - w], [x + w, 1.6 + high, z + w], side, stretch=True))
            if man[0] == 'N':
                e.append(part(s, [x - .25, 2.2, z - .6], [x + .25, 2.7, z - .3], side, stretch=True))
    return s, {'review_chess': redrawn.model(s, e, 'squares', w=WOOD)}


# ------------------------------------------------------------------------------------------------ the nursery
def train():
    s = Sheet('block/review_train', 32)
    R, RD, RL, B, BD, G, GD, K = '#a63a30', '#86291f', '#bd5144', '#3a5c7d', '#2b4660', '#d1a546', '#a37c2f', '#2b2a2c'
    s.put('side', art('''
        RRRRRRRRRRRRRR
        RrrrrrrrrrrrrR
        gGGGGGGGGGGGGg
        dRRRRRRRRRRRRd''', {'R': R, 'r': RL, 'g': GD, 'G': G, 'd': RD}))
    s.put('front', art('RRRRRR\nRyYYyR\ngGGGGg\ndRRRRd', {'R': R, 'y': '#e8d79b', 'Y': '#f4ecc4', 'g': GD, 'G': G, 'd': RD}))
    s.put('back', art('RRRRRR\nRRkkRR\ngGGGGg\ndRRRRd', {'R': R, 'k': K, 'g': GD, 'G': G, 'd': RD}))
    top = flat(14, 6, RL, 82811, 3)
    for x in range(14):
        top.putpixel((x, 0), shade(R, 0)); top.putpixel((x, 5), shade(R, 0))
    s.put('top', top)
    s.put('cabside', art('BBBBBB\nBwwwwB\nBwWwwB\nBwwwwB\nBBBBBB\nbbbbbb', {'B': B, 'b': BD, 'w': '#a8bcc0', 'W': '#cfdcdc'}))
    s.put('cabfront', art('BBBBB\nBwwwB\nBwWwB\nBBBBB\nBBBBB\nbbbbb', {'B': B, 'b': BD, 'w': '#a8bcc0', 'W': '#cfdcdc'}))
    s.put('roof', flat(7, 7, '#2f4a66', 82812, 3)); s.put('roofedge', flat(7, 1, '#26405a', 82813, 2))
    s.put('stack', art('kkk\nggg\nkkk\nkkk\nKkk', {'k': K, 'K': '#3b3a3d', 'g': G})); s.put('stacktop', art('kkk\nkok\nkkk', {'k': '#39383b', 'o': '#121213'}))
    s.put('dome', art('GgG\nggg', {'G': '#e2bd63', 'g': G})); s.put('domeside', art('GgG\nddd', {'G': G, 'g': G, 'd': GD}))
    s.put('wheel', art('kkkkk\nkrrrk\nkrGrk\nkrrrk\nkkkkk', {'k': K, 'r': R, 'G': G})); s.put('tread', flat(3, 3, '#242326', 82814, 2))
    body = part(s, [1, 3, 4], [15, 7, 10], 'side', up='top', down='top', east='front', west='back')
    cab = [part(s, [9, 7, 4.5], [14, 13, 9.5], 'cabside', up='roof', down='roof', north='cabfront', south='cabfront', west=('cabfront', 0, 0), east=('cabfront', 0, 0)),
           part(s, [8, 13, 3.5], [15, 14, 10.5], 'roofedge', up='roof', down='roof')]
    stack = part(s, [2, 7, 5.5], [5, 12, 8.5], 'stack', up='stacktop', down='stacktop')
    dome = part(s, [6, 7, 6], [8, 9, 8], ('domeside', 0, 0), up=('dome', 0, 0), down=('dome', 0, 0))
    wheels = []
    for x in (1.5, 9.5):
        for z in (3, 10):
            for lo, hi, dx, dy in (((x + 1, 0), (x + 4, 1), 1, 4), ((x, 1), (x + 5, 4), 0, 1), ((x + 1, 4), (x + 4, 5), 1, 0)):
                wheels.append(part(s, [lo[0], lo[1], z], [hi[0], hi[1], z + 1], None, north=('wheel', dx, dy), south=('wheel', dx, dy), east='tread', west='tread',
                                   only=('north', 'south', 'east', 'west')))
            wheels.append(part(s, [x + 1, 0, z], [x + 4, 5, z + 1], 'tread', only=('up', 'down')))
    return s, {'review_train': redrawn.model(s, [body, *cab, stack, dome, *wheels], 'side')}


LETTERS = {'A': '.x.|x.x|xxx|x.x|x.x', 'B': 'xx.|x.x|xx.|x.x|xx.', 'C': '.xx|x..|x..|x..|.xx', 'E': 'xxx|x..|xx.|x..|xxx', 'H': 'x.x|x.x|xxx|x.x|x.x', 'O': '.x.|x.x|x.x|x.x|.x.',
           'S': '.xx|x..|.x.|..x|xx.', 'T': 'xxx|.x.|.x.|.x.|.x.'}


def blocks():
    s = Sheet('block/review_toy_blocks', 32); colors = ['#a5342c', '#2f5680', '#3f7340', '#b07a1f']; keys = []
    for n, letter in enumerate('ABCEHOST'):
        im = flat(5, 5, '#d8bf90', 82821 + n, 3)
        for y, row in enumerate(LETTERS[letter].split('|')):
            for x, mark in enumerate(row):
                if mark == 'x':
                    im.putpixel((1 + x, y), shade(colors[n % 4], 0))
        s.put(letter, im); keys.append(letter)
    for n, c in enumerate(colors):                  # the tops: a painted square with the wood left round it
        im = flat(5, 5, '#c9ae7e', 82831 + n, 3)
        for x in (1, 2, 3):
            for y in (1, 2, 3):
                im.putpixel((x, y), shade(c, 8 if x == y == 2 else 0))
        s.put('top%d' % n, im)
    e = []
    for n, (lo, hi) in enumerate((([1, 0, 2], [6, 5, 7]), ([7, 0, 6], [12, 5, 11]), ([3, 5, 4], [8, 10, 9]), ([10, 0, 1], [15, 5, 6]))):
        side = [keys[(n * 3 + k) % 8] for k in range(4)]
        e.append(part(s, lo, hi, 'top%d' % n, **dict(zip(redrawn.FACES[:4], side))))
    return s, {'review_toy_blocks': redrawn.model(s, e, 'A')}


def doll():
    s = Sheet('block/review_doll', 32); C, CD, Y = '#d3bf9b', '#bca680', '#8d4a30'
    def cloth(rows, dark, light, mid):
        return art(rows, {'a': dark, 'b': mid, 'c': light, 'n': C, 'm': CD, 'k': '#2a2422', 's': '#7e6a4d', 'y': Y, 'Y': '#a45c3c', 'r': '#a8453a', 'w': '#ddd3bf', 'p': '#c98f7c', 'g': '#332a28'})
    dress = ('#8e2f2a', '#d4b9a0', '#ad5a4c')
    s.put('face', cloth('yYyyYyy\nyyYyyYy\nyknnnky\nynnnnny\nnpsnspn', *dress)); s.put('hair', cloth('yYyyYyy\nyyYyyYy\nYyyYyyy\nyyYyyYy\nyYyyyYy', *dress))
    s.put('headside', cloth('yYyyYy\nyyYyyy\nyYyynn\nyyYnnn\nyynnnn', *dress)); s.put('headside2', cloth('yYyyYy\nyyYyyy\nnnyyYy\nnnnyyY\nnnnnyy', *dress))
    s.put('hairtop', cloth('yYyyYyy\nyyYYyyY\nYyyYyYy\nyyYyYyy\nyYyyyYy\nyyYyyYy', *dress))
    ging = '\n'.join(''.join('a' if (x % 2 == 0 and y % 2 == 0) else 'c' if (x % 2 and y % 2) else 'b' for x in range(8)) for y in range(7))
    s.put('gingham', cloth(ging, *dress)); s.put('collar', cloth('ccwwwwcc\nbccwwccb\n' + '\n'.join(ging.split('\n')[2:]), *dress))
    s.put('sleeve', cloth('aba\nbcb\naba\nbcb\nnnn\nnmn', *dress)); s.put('leg', cloth('www\nrrr\nwww\nrrr\nggg', *dress)); s.put('shoe', cloth('ggg\nggg\nggg', *dress)); s.put('hand', cloth('nnn\nnmn\nnnn', *dress))
    e = [part(s, [4.5, 0, 5], [7.5, 5, 8], 'leg', down='shoe', up='shoe'), part(s, [8.5, 0, 5], [11.5, 5, 8], 'leg', down='shoe', up='shoe'),
         part(s, [4, 5, 4], [12, 11, 9], None, north=('collar', 0, 0), south='gingham', east=('gingham', 0, 0), west=('gingham', 0, 0), up='gingham', down='gingham'),
         part(s, [4.5, 11, 3.5], [11.5, 16, 9.5], None, north='face', south='hair', east='headside', west='headside2', up='hairtop', down='hairtop'),
         part(s, [1, 5, 5], [4, 11, 8], 'sleeve', up='hand', down='hand'), part(s, [12, 5, 5], [15, 11, 8], 'sleeve', up='hand', down='hand')]
    return s, {'review_doll': redrawn.model(s, e, 'gingham')}


def child_wall():
    s = Sheet('block/review_child_wall', 16)
    s.put('wall', art('''
        abbaabbaabbaabba
        abbaabbaabYaabba
        abYaabbaaYYYabba
        aYYYabbaabYaabba
        abYaabbaabbaabba
        abbaabbaabbaaTba
        abbaabRaabbaTbTa
        abbaaRRRabbaTTTa
        abbaRRRRRbbaTbTa
        aSbabWWWabbaabba
        aSbabWDWabbaabba
        SSSabWDWabGaGbGa
        GSGaGGGGGGGGGGGG
        abbaabbaabbaabba
        abbaabbaabbaabba
        abbaabbaabbaabba''', {'a': '#cfcbbd', 'b': '#bfc3bd', 'Y': '#cda43f', 'R': '#b4534a', 'W': '#d9c9a3', 'D': '#6e4b33', 'T': '#5c7fa6', 'S': '#7a5aa0', 'G': '#62905a'}))
    s2 = [part(s, [0, 0, 15.8], [16, 16, 16], None, north='wall', only=('north',)), part(None, [0, 0, 15.8], [16, 16, 16], '#s', only=('up', 'down', 'east', 'west', 'south'))]
    return s, {'review_child_wall': redrawn.model(s, s2, 'wall')}


def child_fabric():
    s = Sheet('block/hunt_child_fabric', 16)
    s.put('cloth', art('''
        bbbbbbcbbbbbbbbb
        bbmmbbbbbbbbsbbb
        bmmbbbbbbbbsssbb
        bmmbbbbbbbbbsbbb
        bmmmbbbbkbbbbbbb
        bbmmmbbbkwbbbbbb
        bbbbbbbbkwwbbbcb
        bcbbbbbbkwwwbbbb
        bbbbbbbbkbbbbbbb
        bbbbbhhhhhhhbbbb
        bbsbbbhhhhhbbbbb
        bsssbbbbbbbbbmbb
        bbsbbbbbbbbbmmbb
        bbbbbcbbbbbbbmmb
        bbbbbbbbbbbbbbbb
        CCCCCCCCCCCCCCCC''', {'b': '#4a6d82', 'c': '#5c8095', 'm': '#d9c07a', 's': '#cfd0c4', 'k': '#6e4b33', 'w': '#ddd6c3', 'h': '#a5563f', 'C': '#3a586b'}))
    s2 = [part(s, [0, 0, 15.8], [16, 16, 16], None, north='cloth', only=('north',)), part(None, [0, 0, 15.8], [16, 16, 16], '#s', only=('up', 'down', 'east', 'west', 'south'))]
    return s, {'hunt_child_fabric': redrawn.model(s, s2, 'cloth')}


# ------------------------------------------------------------------------------------------------ the living room
def recorder():
    s = Sheet('block/hunt_recorder', 16); ink = {'k': '#2e2f33', 'K': '#3a3c41', 'l': '#4a4c52', 's': '#8d9094', 'w': '#5d6b70', 'W': '#73858a', 'o': '#d3cdbd', 'g': '#1d1e21', 'r': '#a8342c', 'b': '#c9c6bb'}
    s.put('top', art('''
        lllllllllllk
        lwwwwwwKgkgk
        lwoWWowKkgkk
        lwWWWWwKgkgk
        lwwwwwwKkgkk
        lKKKKKKKKKKk
        lrkbkbkbkbKk
        lrkbkbkbkbKk
        kkkkkkkkkkkk''', ink))
    s.put('front', art('KKKKKKKKKKKK\nkrkbkbkbkssk\ngggggggggggg', ink)); s.put('side', art('KKKKKKKKK\nkkkkkkssk\nggggggggg', ink)); s.put('base', flat(11, 1, '#1f2023', 82831, 2))
    e = [part(s, [2, 0, 3], [14, 3, 12], None, north='front', south=('front', 0, 0), east='side', west='side', up='!top'),
         part(s, [2.5, 3, 10], [13.5, 3.6, 10.6], ('base', 0, 0))]
    return s, {'hunt_recorder': redrawn.model(s, e, 'top')}


def tools():
    s = Sheet('block/hunt_tools', 32); steel, dark = '#6c6f70', '#4c4f51'
    floor = flat(14, 12, '#5b5f60', 82841, 3)
    for x, y in ((3, 2), (4, 2), (9, 8), (10, 9), (11, 4), (2, 9)):
        floor.putpixel((x, y), shade('#6b5445', 0))
    s.put('floor', floor); s.put('rim', flat(14, 2, steel, 82842, 3)); s.put('under', flat(14, 12, dark, 82843, 2)); s.put('long', flat(1, 11, steel, 82847, 3))
    s.put('red', flat(6, 3, '#a43a2e', 82844, 4)); s.put('steel', flat(8, 3, '#a9adac', 82845, 4)); s.put('grip', flat(6, 3, '#35507a', 82846, 4))
    e = [part(s, [1, 0, 2], [15, .6, 14], 'rim', up='floor', down='under')]
    e += [part(s, lo, hi, 'rim', down=None) for lo, hi in (([1, .6, 2], [15, 2, 2.8]), ([1, .6, 13.2], [15, 2, 14]))]
    e += [part(s, lo, hi, None, east='rim', west='rim', up='long', only=('east', 'west', 'up')) for lo, hi in (([1, .6, 2.8], [1.8, 2, 13.2]), ([14.2, .6, 2.8], [15, 2, 13.2]))]
    turn = lambda a, x, z: {'origin': [x, 1, z], 'axis': 'y', 'angle': a}
    e += [part(s, [3, .6, 4], [7, 1.8, 5.2], 'red', spin=turn(22.5, 7, 4.6)), part(s, [7, .9, 4.35], [12, 1.4, 4.85], 'steel', spin=turn(22.5, 7, 4.6))]
    e += [part(s, [3, .6, 9.6], [8, 1.3, 10.4], 'grip', spin=turn(22.5, 8, 10)), part(s, [3, .7, 9.6], [8, 1.4, 10.4], 'grip', spin=turn(-22.5, 8, 10)),
          part(s, [7.6, .6, 9.4], [9.4, 1.5, 10.6], 'steel'), part(s, [9.4, .7, 9.5], [12, 1.3, 9.95], 'steel'), part(s, [9.4, .7, 10.05], [12, 1.3, 10.5], 'steel')]
    return s, {'hunt_tool_tray': redrawn.model(s, e, 'rim')}


def diagram():
    s = Sheet('block/hunt_fan_diagram', 16)
    s.put('sheet', art('''
        eppppppppppppe
        pppiiippppttpp
        pppioippppppkp
        pppioipppttppp
        ppppiipppppppp
        pppppipiiiippp
        piiipaaiooippp
        pioooaapiiippp
        piiiipippppttp
        ppppppiipppppp
        ppppppioippttp
        pkppppioipppkp
        pttpppiiippppp
        eppppppppppppe''', {'p': '#cdb98c', 'e': '#b39d6f', 'i': '#544d3f', 'o': '#a99a74', 'a': '#2f2b26', 't': '#8d8163', 'k': '#5a6f78'}))
    e = [part(s, [1, 1, 15.7], [15, 15, 16], None, north='sheet', only=('north',)), part(None, [1, 1, 15.7], [15, 15, 16], '#s', only=('south', 'east', 'west', 'up', 'down'))]
    for x, y in ((1.5, 14), (13.5, 14), (1.5, 1.5), (13.5, 1.5)):
        e.append(part(s, [x, y, 15.5], [x + 1, y + .5, 15.7], ('sheet', 4, 6)))
    return s, {'hunt_repair_diagram': redrawn.model(s, e, 'sheet')}


def cushion():
    s = Sheet('block/hunt_cushion', 32); ink = {'r': '#8e3630', 'R': '#a0453b', 'c': '#d8c7a0', 'b': '#3f5a70', 'd': '#742a26'}
    s.put('top', art('''
        rrRrrrrRrr
        rRrrccrrRr
        rrrcbbcrrr
        RrcbccbcrR
        rrrcbbcrrr
        rRrrccrrRr
        rrRrrrrRrr''', ink))
    s.put('edge', art('rRrrrRrrrR\nrrrRrrrRrr\ndddddddddd', ink))
    e = [part(s, [3.5, -8, 3.5], [12.5, -5.4, 9.5], 'edge', up=('top', .5, .5), down=('top', .5, .5)), part(s, [3, -7.6, 3], [13, -5.8, 10], ('edge', 0, .2), up='top', down='top'),
         part(s, [4.5, -5.4, 4.5], [11.5, -5, 8.5], ('edge', 1, 0), up=('top', 1.5, 1.5), down=None)]
    return s, {'hunt_cushion': redrawn.model(s, e, 'top')}


def curtain():
    s = Sheet('block/hunt_curtain', 16); rows = []
    for y in range(16):
        row = []
        for x in range(16):
            base = {0: '#c9c2ab', 1: '#d6cfb8', 2: '#cdc6af', 3: '#76805a', 4: '#838d65', 5: '#6b7551', 6: '#d2cbb4', 7: '#bdb69f'}[x % 8]
            row.append(tone(base, -10 if y == 15 else -5 if (x + y // 5) % 8 == 7 else 0))
        rows.append(row)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), shade(rows[y][x], 0))
    s.put('cloth', im)
    e = [part(s, [x, 0, z], [x + 2, 16, z + .6], None, north=('cloth', x, 0), south=('cloth', x, 0), only=('north', 'south')) for x, z in ((0, 15), (2, 15.3), (4, 15), (6, 15.3), (8, 15), (10, 15.3), (12, 15), (14, 15.3))]
    e += [part(s, [x, 0, 15], [x, 16, 15.9], None, east=('cloth', 0, 0), west=('cloth', 0, 0), only=('east', 'west')) for x in (0, 2, 4, 6, 8, 10, 12, 14, 16)]
    return s, {'hunt_curtain': redrawn.model(s, e, 'cloth')}


def trellis():
    s = Sheet('block/hunt_fan_wallpaper', 16); im = flat(16, 16, '#cfc4a4', 82851, 1)
    for i in range(16):
        for x in (i, 15 - i):
            im.putpixel((x, i), shade('#b9b08f', 0))
    for cx, cy in ((0, 0), (8, 8)):
        for dx, dy, c in ((0, 0, '#b06a55'), (1, 0, '#6f9187'), (-1, 0, '#6f9187'), (0, 1, '#6f9187'), (0, -1, '#6f9187')):
            im.putpixel(((cx + dx) % 16, (cy + dy) % 16), shade(c, 0))
    s.put('paper', im)
    e = [part(s, [0, 0, 15.8], [16, 16, 16], None, north='paper', only=('north',)), part(None, [0, 0, 15.8], [16, 16, 16], '#s', only=('up', 'down', 'east', 'west', 'south'))]
    return s, {'hunt_fan_wallpaper': redrawn.model(s, e, 'paper')}


def family():
    s = Sheet('block/hunt_family_board', 16)
    s.put('board', art('''
        wwwwwwwwwwwwwwww
        wccccccccccccccw
        wcFFFFFFcFFFFFcw
        wcFaaaaFcFbbbFcw
        wcFaphaFcFbBbFsw
        wcFapppFsFgggFsw
        wcFappaFsFFFFFsw
        wcFFFFFFscssssdw
        wccssssssccccccw
        wcYYYYcFFFFFFccw
        wcYttYsFhahaFscw
        wcYYYYsFppppFscw
        wcYtYYsFppppFscw
        wcYYYYsFFFFFFscw
        wccssssccssssscw
        wwwwwwwwwwwwwwww''', {'w': '#5c4028', 'c': CORK, 'd': CORK_D, 's': SHADOW, 'F': '#ded8c8', 'a': '#8c9998', 'b': '#a9b7b6', 'B': '#c9c08e', 'g': '#5d6a4c', 'p': '#3f4546',
                             'h': '#b98f73', 'Y': '#d2c69c', 't': '#8d8163'}))
    e = [part(s, [0, 0, 15], [16, 16, 16], None, north='board', only=('north',)), part(None, [0, 0, 15], [16, 16, 16], '#s', only=('up', 'down', 'east', 'west', 'south'))]
    return s, {'hunt_family_board': redrawn.model(s, e, 'board')}


# ------------------------------------------------------------------------------------------------ the hunter's
def carcass():
    s = Sheet('block/hunt_hide', 32); rnd = random.Random(82861); top = Image.new('RGBA', (14, 14)); side = Image.new('RGBA', (14, 5))
    for y in range(14):
        for x in range(14):
            back = abs(x - 6.5); c = '#5a4230' if back < 1 else '#6d513a' if back < 3 else '#7d6047'
            c = '#b39a74' if y > 11 and back < 3 else '#4c382a' if y < 3 else c
            top.putpixel((x, y), shade(c, rnd.randint(-4, 4)))
    for y in range(5):
        for x in range(14):
            side.putpixel((x, y), shade(('#7d6047', '#77593f', '#6d513a', '#5e4632', '#4c3a2b')[y], rnd.randint(-4, 4)))
    s.put('top', top); s.put('side', side); s.put('hoof', flat(2, 2, '#2b2420', 82862, 2)); s.put('leg', flat(4, 3, '#5b4431', 82863, 4))
    s.put('cut', art('hhhhhhhhhhh\nhhrrrrrrrhh\nhrrwwRrrrrh\nhrrrwrrRrrh\nhhrrrrrrrhh', {'h': '#6d513a', 'r': '#7d2f2a', 'R': '#96403a', 'w': '#cdbfa6'}))
    canvas = Sheet('block/hunt_hunter_canvas', 16); weave = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            weave.putpixel((x, y), shade('#8b8260' if (x + y) % 2 else '#857c5b', -10 if x in (5, 11) else -6 if y == 9 else 0))
    for x, y in ((6, 6), (7, 6), (8, 6), (6, 7), (7, 7), (8, 7), (9, 7), (7, 8), (8, 8)):
        weave.putpixel((x, y), shade('#6d4a3b', 0))
    canvas.put('weave', weave)
    e = [part(s, [1, 0, 4], [15, 5, 15], 'side', up='top', down='top', west='cut')]
    for x in (2.5, 5, 10, 12.5):
        e += [part(s, [x, .4, 1], [x + 1.4, 1.9, 4], 'leg'), part(s, [x - .1, .3, 0], [x + 1.5, 2, 1], 'hoof')]
    e += [part(None, [4, 5, 5], [13, 5.8, 14], '#c'), part(None, [5, 5.8, 6], [12, 6.6, 13], '#c'), part(None, [13, 2, 5.5], [13.4, 5.8, 13.5], '#c'), part(None, [4.5, 2.6, 3.6], [12.5, 5.8, 4], '#c'), part(None, [4, 5.8, 9], [13, 6.1, 10], '#c')]
    return (s, canvas), {'hunt_carcass': redrawn.model(s, e, 'top', c='the_oldest_house:block/hunt_hunter_canvas')}


def skull():
    """The elk's skull on its jaw, the nose to the front, an antler sweeping back from each side of the crown."""
    s = Sheet('block/hunt_skull', 32); B = {'b': BONE, 'B': '#e3dabf', 'd': BONE_D, 'k': DARK, 'n': '#8d7f62'}
    s.put('crown', art('bBBBBb\nbBbbBb\nbbdbbb\nbBbdbb\nbbbdbb\ndbbbbd', B)); s.put('face', art('bBBBBb\nkkbbkk\nkkbbkk\nbbddbb\ndbbbbd', B)); s.put('cheek', art('bbBBbb\nbkkkbb\nbkkkbd\nbbkbbd\nddbbdn', B))
    s.put('back', art('dbbbbd\nbbbbbb\nbdkkdb\nbdkkdb\nddbbdd', B)); s.put('nose', art('bBBb\nbbbb\nBbbB\nbbbb\nbddb\nkkkk', B)); s.put('tip', art('kkkk\nbkkb\nddbb', B)); s.put('jaw', art('bbBBbb\nbbbbbb\nnBnBnB', B))
    s.put('horn', speck(flat(8, 9, ANTLER, 82871, 5), 82872, ['#6f5439'], .12)); s.put('point', flat(3, 3, TIP, 82873, 4)); s.put('burr', flat(3, 2, '#6a5038', 82874, 4)); s.put('under', flat(6, 6, BONE_D, 82875, 3))
    e = [part(s, [5, .5, 6.5], [11, 5.5, 12.5], None, north='face', south='back', east='cheek', west='cheek', up='crown', down='under'),
         part(s, [6, .5, .5], [10, 3.5, 6.5], None, north='tip', east='jaw', west='jaw', up='nose', down=('under', 0, 0)),
         part(s, [4.5, 4.2, 7], [5, 5.2, 9.5], ('under', 0, 0)), part(s, [11, 4.2, 7], [11.5, 5.2, 9.5], ('under', 0, 0))]
    for m in (0, 1):                      # 0 the left of the picture, 1 its mirror
        def box(x0, y0, z0, x1, y1, z1, what, spin=None):
            lo, hi = ([x0, y0, z0], [x1, y1, z1]) if not m else ([16 - x1, y0, z0], [16 - x0, y1, z1])
            if spin:
                axis, a, (ox, oy, oz) = spin
                spin = {'origin': [16 - ox if m else ox, oy, oz], 'axis': axis, 'angle': -a if m and axis in 'yz' else a}
            e.append(part(s, lo, hi, what, spin=spin))
        root = (10.6, 5.5, 10.5)
        box(9.6, 5.2, 9.6, 11.2, 6.2, 11.2, ('burr', 0, 0))
        lean = ('z', -22.5, root)
        box(10, 6, 9.8, 11.2, 13.4, 11, 'horn', lean); box(10.1, 13.4, 9.9, 11.1, 15.2, 10.9, 'point', lean)
        box(10.1, 7, 5.6, 11, 7.9, 9.8, 'horn', lean); box(10.2, 7.1, 4.4, 10.9, 7.8, 5.6, 'point', lean)
        box(10.1, 9.6, 6.6, 11, 10.4, 9.8, 'horn', lean); box(10.2, 9.7, 5.6, 10.9, 10.3, 6.6, 'point', lean)
        box(10.1, 12.2, 11, 11, 13, 14, 'horn', lean); box(10.2, 12.3, 14, 10.9, 12.9, 15, 'point', lean)
    return s, {'hunt_elk_skull': redrawn.model(s, e, 'crown')}


def flashlight():
    s = Sheet('block/review_flashlight', 16); K = {'k': '#2c2d30', 'l': '#3b3d41', 'd': '#212225', 's': '#9b9ea0', 'S': '#b9bcbc', 'y': '#c9c2a2', 'w': '#dcd7bd', 'r': '#a03a30'}
    s.put('barrel', art('ldldldldlll\nkdkdkdkdkkk\nddddddddddd', K)); s.put('top', art('ldldldldrll\nkdkdkdkdrkk\nddddddddddd', K)); s.put('cap', art('kkk\nkdk\nkkk', K))
    s.put('head', art('SSs\nSss\nsss\nsss', K)); s.put('headtop', art('sSS\nsSs\nsSs\nsSs\nsss', K)); s.put('lens', art('sssss\nsyyys\nsywys\nsssss', K)); s.put('ring', flat(5, 4, '#7d8082', 82881, 3))
    e = [part(s, [2, .5, 5], [12, 3.5, 8], 'barrel', up=('top', 0, 0), west='cap', east='cap'), part(s, [12, 0, 4], [15, 4, 9], ('ring', 0, 0), up='headtop', down='headtop', north=('head', 0, 0), south=('head', 0, 0), east='lens', west='ring')]
    return s, {'review_flashlight': redrawn.model(s, e, 'barrel')}


# ------------------------------------------------------------------------------------------------ the costume stands' scarecrow
def scarecrow():
    """A player's skin: a burlap head sewn shut, a plaid shirt, patched trousers, straw at every end."""
    im = Image.new('RGBA', (64, 64), (0, 0, 0, 0)); rnd = random.Random(82891)
    SACK, SEAM, STRAW, DEEP = '#b0935e', '#6b5434', '#d0ad55', '#a5822f'

    def sack(x, y):
        return shade(SACK if (x + y) % 2 else '#a88b57', rnd.randint(-3, 3))

    def plaid(x, y):
        return shade('#3f2a28' if x % 4 == 0 and y % 4 == 0 else '#57302c' if x % 4 == 0 or y % 4 == 0 else '#8b4438' if (x % 4 == 2 or y % 4 == 2) else '#7a3a31', rnd.randint(-2, 2))

    def denim(x, y):
        return shade('#46525f' if (x + y) % 2 else '#424d5a', rnd.randint(-2, 2))

    def straw(x, y):
        return shade((STRAW, DEEP, '#dcbf72', STRAW)[(x * 3 + y // 2) % 4], rnd.randint(-3, 3))

    def box(u, v, w, h, d, at):
        for y in range(d):
            for x in range(2 * w):
                im.putpixel((u + d + x, v + y), at(x, 0))
        for y in range(h):
            for x in range(2 * (w + d)):
                im.putpixel((u + x, v + d + y), at(x, y))
    put = lambda x, y, c: im.putpixel((x, y), shade(c, 0))
    box(0, 0, 8, 8, 8, sack)
    for x, y in ((9, 10), (10, 10), (9, 11), (10, 11)):               # one eye is a coat button
        put(x, y, '#2b2523')
    put(10, 10, '#6d6660')
    for x, y in ((12, 9), (14, 9), (13, 10), (12, 11), (14, 11)):      # and one is a cross of thread
        put(x, y, '#2b2523')
    for x in range(9, 15):
        put(x, 14, SEAM)
    for x in (10, 12, 14):
        put(x, 13, '#2b2523'); put(x, 15, '#2b2523')
    for x in range(0, 32):                                              # the rope that ties the sack
        put(x, 15, '#8a7550' if x % 2 else '#725f3f') if not 9 <= x <= 14 else None
    for x in (3, 4, 20, 21, 27):                                        # seams down the sides and the back
        for y in (9, 11, 13):
            put(x, y, SEAM)
    box(16, 16, 8, 12, 4, plaid)
    for x in range(16, 40):
        put(x, 30, '#8a7550' if x % 2 else '#725f3f'); im.putpixel((x, 31), denim(x, 31))
    for y in range(20, 30):
        put(24, y, '#4b2a27')
    for y in (21, 24, 27):
        put(24, y, '#cdbf9d')
    for x, y in ((21, 25), (22, 25), (21, 26), (22, 26)):               # a patch on the breast
        put(x, y, '#5b6f7c')
    for x in (20, 22, 25, 27):
        im.putpixel((x, 20), straw(x, 20))
    for u, v in ((40, 16), (32, 48)):
        box(u, v, 4, 12, 4, lambda x, y: straw(x, y) if y > 9 or (y == 9 and x % 3 == 0) else plaid(x, y))
        for x in range(4, 8):
            for y in range(4):
                im.putpixel((u + 4 + x, v + y), straw(x, y))
    for u, v in ((0, 16), (16, 48)):
        box(u, v, 4, 12, 4, lambda x, y: straw(x, y) if y > 9 or (y == 9 and x % 3 == 1) else denim(x, y))
        for x in range(4, 8):
            for y in range(4):
                im.putpixel((u + 4 + x, v + y), straw(x, y))
    for x, y in ((5, 24), (6, 24), (5, 25), (6, 25), (4, 25)):          # a patch on one knee, a tear with straw in it on the other
        put(x, y, '#87513c')
    for x, y in ((21, 56), (22, 57)):
        im.putpixel((x, y), straw(x, y))
    return im


def drag_marks():
    # 0.4.839: the snow Father has come over, his trail running up the picture: the furrow of the leg he drags, its rims pushed up; to one
    # side of it the boot he walks on, to the other, now and then, the hole of the stick he leans on. The furrow leaves every picture where
    # it enters the next, so any of the four may follow any other. (It had been two zigzags, four times as fine as the snow beside them.)
    pictures, models, choices = {}, {}, []
    across = {5: '#ffffff', 6: '#b3c4cf', 7: '#c6d4dc', 8: '#d3dee5', 9: '#cdd9e1', 10: '#dde7ec', 11: '#ffffff'}

    def laid(name, im):
        pictures['block/' + name] = im
        models[f'models/block/{name}.json'] = {'parent': 'minecraft:block/cube_bottom_top', 'textures': {
            'top': redrawn.NS + 'block/' + name, 'bottom': 'minecraft:block/snow', 'side': 'minecraft:block/snow'}}
        return redrawn.NS + 'block/' + name

    for v, (sway, boot, stick, weight) in enumerate(((0, 4, None, 3), (1, None, 6, 3), (-1, 9, 2, 2), (0, None, None, 2))):
        rnd = random.Random(83900 + v); im = flat(16, 16, '#f6fbfb', 83910 + v, 4)
        for y in range(16):
            at = 6 + round(sway * math.sin(math.pi * y / 15))
            for x, c in across.items():
                im.putpixel((x + at - 6, y), shade(c, rnd.randint(-3, 3) if c != '#ffffff' else 0))
            # Where the toe of the boot has caught.
            if y % 7 == (2 + 3 * v) % 7:
                im.putpixel((at + 2, y), shade('#aebfca', 0)); im.putpixel((at + 3, y), shade('#b9c8d2', 0))
        if boot is not None:
            for dy, row in enumerate(('.oo', 'ooo', 'oOo', '.Oo', '.oo', '...', '.oo')):
                for dx, c in enumerate(row):
                    if c != '.':
                        im.putpixel((1 + dx, boot + dy), shade('#c9d6de' if c == 'o' else '#bccbd5', rnd.randint(-2, 2)))
        if stick is not None:
            im.putpixel((13, stick), shade('#93a7b5', 0)); im.putpixel((13, stick + 1), shade('#a9bac5', 0)); im.putpixel((13, stick - 1), shade('#ffffff', 0))
        choices.append({'model': laid('father_drag_snow' + (f'_{v}' if v else ''), im), 'weight': weight})
    variants = {'way=straight': choices}
    # Where the trench bears off by a block it does so within a row, and two pieces side by side make the bend: a quarter turn round the
    # corner toward which it goes, and one round the corner it comes from.
    for k, (way, cx, cy, turned) in enumerate((('to_east', 16, 16, True), ('from_west', 0, 0, False), ('to_west', 0, 16, False), ('from_east', 16, 0, True))):
        rnd = random.Random(83920 + k); im = flat(16, 16, '#f6fbfb', 83930 + k, 4)
        for y in range(16):
            for x in range(16):
                r = math.hypot(x + .5 - cx, y + .5 - cy); c = across.get(int(16 - r if turned else r))
                if c:
                    im.putpixel((x, y), shade(c, rnd.randint(-3, 3) if c != '#ffffff' else 0))
        variants[f'way={way}'] = {'model': laid('father_drag_snow_' + way, im)}
    models['blockstates/father_drag_snow.json'] = {'variants': variants}
    return pictures, models


def main():
    pictures, data = {'entity/costume_scarecrow': scarecrow()}, {}
    for mine, made in zip((pictures, data), drag_marks()):
        mine.update(made)
    for piece in (books, notices, lake, chess, train, blocks, doll, child_wall, child_fabric, recorder, tools, diagram, cushion, curtain, trellis, family, carcass, skull, flashlight):
        sheets, models = piece()
        for s in sheets if isinstance(sheets, tuple) else (sheets,):
            pictures[s.name] = s.image()
        data.update({f'models/block/{k}.json': v for k, v in models.items()})
    redrawn.finish(__doc__, 'story_details', pictures, data, 'the story details')


if __name__ == '__main__':
    main()

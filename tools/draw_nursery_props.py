#!/usr/bin/env python3
"""The toys of the child's room (0.4.850): the ball, the top, the jack in his box, the music box, the night light, the bear, the rocking
horse, the doll, the train, the dollhouse and the drawings on the wall, and what the room hangs over the bed.

Their faces had been drawn eight pixels to a face, or sixteen to a side, and squeezed onto faces of three to nine units, so that their pixels
were two or three times smaller than those of everything around them. Their bodies had the opposite fault: three pixels of a color card stretched
over a whole side, a pixel as large as four. Every side has a patch of its own size here, a pixel to a unit. The train's window no longer lies on
the top of its boiler, the dollhouse has windows that its roof does not cut off, and in the open one the bed that was pushed aside and the gap in
the floor under it can be seen. The three hanging letter blocks are five units wide now instead of three, for a letter takes three pixels across
and five up and needs bare wood on either side of it.

The rest of the room, and the color card its furniture and small bricks use, are drawn by tools/generate_nursery_assets.py.

Usage: python3 tools/draw_nursery_props.py [--check]
"""
import copy
import math
import random

from PIL import Image

from generate_nursery_assets import HOOK, WOODS, box, color, string
from redrawn import FACES as SIDES, NS, Sheet, art, finish, shade, size_of

# ---- the plain sides ------------------------------------------------------------------------------------------------------------------
PLAIN = {'red': '#c43430', 'blue': '#3c68c4', 'yellow': '#e8c038', 'white': '#ece8e0', 'pink': '#e896aa', 'fur': '#946238', 'mane': '#623e22', 'black': '#242226',
         'gold': '#deb240', 'silver': '#b4b8be', 'cream': '#eedcb4', 'skin': '#ecc4a0', 'purple': '#8c60b4', 'gray': '#78787c'}
SOFT = {'fur', 'mane'}


def plain(name, w, h):
    """A side with nothing on it: lit along its upper and its left edge, darker along the lower and the right one, a pixel here and there a shade off."""
    rnd = random.Random(f'{name} {w} {h}'); im = Image.new('RGBA', (w, h)); lit, dim, off, often = (8, -14, 7, .3) if name in SOFT else (15, -24, 8, .1)
    for y in range(h):
        for x in range(w):
            up, down = h > 1 and y == 0, h > 1 and y == h - 1
            left, right = w > 2 and x == 0, w > 2 and x == w - 1
            k = dim if down or right else lit if up or left else 0
            im.putpixel((x, y), shade(PLAIN[name], k + (rnd.choice((-off, off // 2)) if rnd.random() < often else 0)))
    return im


# ---- what is painted on them ----------------------------------------------------------------------------------------------------------
HORSE = {'L': '#f4f0e8', 'w': '#ece8e0', 'g': '#c2bab0', 'n': '#7c706a', 'E': '#141214', 'm': '#5c3c22', 'M': '#6e4a2c', 'r': '#b83430', 's': '#d8d2c6'}
RED = {'L': '#e25a50', 'l': '#d0403a', 'r': '#c43430', 'd': '#a62a28', 'D': '#8a2222', 'W': '#f4f0e8', 'w': '#e4ded2', 'g': '#c0b8ac', 'y': '#e8c038', 'Y': '#f4d458'}
BLUE = {'B': '#4f7cd6', 'b': '#3c68c4', 'd': '#30549f', 'D': '#284888', 'y': '#e8c038', 'Y': '#f4d458', 'r': '#c43430', 'k': '#1c1a20', 'K': '#141218'}
PINK = {'P': '#f2a8ba', 'p': '#e896aa', 'q': '#c87f92', 'w': '#f4f0e8', 'y': '#e8c038', 'v': '#5a2a48', 'V': '#6c3658', 's': '#ecc4a0', 'h': '#ecc850'}
GOLD = {'G': '#f0ca5c', 'g': '#deb240', 'o': '#c89c34', 'd': '#b08828', 'm': '#a9c4cc', 'M': '#dcecee', 'n': '#8fadb8'}
FUR = {'F': '#a0693c', 'f': '#946238', 'd': '#7e5230', 't': '#c49c6e', 'T': '#d0aa7c', 'k': '#141214', 'n': '#623e22'}
HAIR = {'H': '#e2bc46', 'h': '#ecc850', 'i': '#cfa63a', 's': '#ecc4a0', 'S': '#dcb08c', 'b': '#4a68a8', 'c': '#ecb8a0', 'o': '#dc8c80'}

HEAD_ART = {
    # The doll: a fringe, eyes set too far apart, a small painted mouth.
    'doll': ('''HhhH
                bssb
                cooc''', HAIR),
    # The jack: his hat's brim, black eyes, a red nose and a grin from cheek to cheek.
    'jack': ('''PPPPP
                wkwkw
                gwrwg
                wgggw''', {'P': '#8c60b4', 'w': '#f0ece4', 'k': '#141214', 'r': '#d22828', 'g': '#a82c38'}),
    # The bear: two button eyes and a pale muzzle with a nose on it.
    'bear': ('''FfffF
                fkfkf
                ftktf
                dtttd''', FUR),
    # The horse's head from the side that has its nose at the left: an eye, a red bridle, a gray muzzle, the mane down the back.
    'horse': ('''LLLm
                 wEwM
                 wwrm
                 rrwM
                 nggm''', HORSE),
    # And from the front: the forelock, the noseband and two nostrils.
    'horse_front': ('''LmML
                       wwww
                       wwww
                       rrrr
                       nggn''', HORSE),
}
TOY_ART = {
    # A rubber ball with a white stripe around it.
    'ball': ('''drrrrd
                rLLrrr
                WWWWWw
                wwwwwg
                rrrrrd
                Dddddd''', RED),
    'ball_top': ('''drrrrd
                    rLLrrr
                    rLlrrr
                    rrrrrr
                    rrrrrd
                    drrrdd''', RED),
    # The top: a blue ring on its yellow shoulder.
    'top_yellow': ('''YYyyy
                      YbbbY
                      ybYby
                      ybbby
                      yyyyo''', {'Y': '#f4d458', 'y': '#e8c038', 'o': '#c8a02c', 'b': '#3c68c4'}),
    # The jack's box: a diamond on every side of it, a smaller one on its lid; open, it is dark inside.
    'jack_side': ('''BBBBBBBd
                     BbbyybbD
                     BbyyyybD
                     ByyrryyD
                     ByyrryyD
                     BbyyyybD
                     BbbyybbD
                     dDDDDDDD''', BLUE),
    'jack_hole': ('''BBBBBBBd
                     BKKKKKKD
                     BKkkkkkD
                     BKkkkkkD
                     BKkkkkkD
                     BKkkkkkD
                     BKkkkkkD
                     dDDDDDDD''', BLUE),
    'jack_lid': ('''LLLLLLLLd
                    LrrrrrrrD
                    LrrrYrrrD
                    LrrYYyrrD
                    LrYYbyyrD
                    LrrYyyrrD
                    LrrryrrrD
                    LrrrrrrrD
                    dDDDDDDDD''', {**RED, 'b': '#3c68c4'}),
    'jack_lid_back': ('''LLLLLLLLd
                         LrrrYrrrD
                         LrrYYyrrD
                         LrYYbyyrD
                         LrrYyyrrD
                         dDDDyDDDD''', {**RED, 'b': '#3c68c4'}),
    'jack_lid_in': ('''LLLLLLLLd
                       LddddddrD
                       LddddddrD
                       LddddddrD
                       LrrrrrrrD
                       dDDDDDDDD''', RED),
    'jack_spring': ('''Ss
                       kd
                       Ss
                       kd''', {'S': '#d4d8dc', 's': '#b4b8be', 'd': '#8a8e94', 'k': '#6a6e74'}),
    'jack_cheek': ('''PPPPp
                      wwwwg
                      wwowg
                      gwwwg''', {'P': '#8c60b4', 'p': '#78509c', 'w': '#f0ece4', 'g': '#d2ccc2', 'o': '#e8a89c'}),
    'jack_hat': ('''PPPPp
                    Pqqqp
                    Pqqqp
                    Pqqqp
                    ppppp''', {'P': '#9a6cc4', 'p': '#78509c', 'q': '#5e3e7c'}),
    'jack_tip': ('''Ppp
                    pYp
                    ppd''', {'P': '#a478cc', 'p': '#8c60b4', 'd': '#78509c', 'Y': '#f4d458'}),
    # The music box: two daisies on its front, a plum lining; a mirror in its lid.
    'music_front': ('''PPPPPPPq
                       PpwppwpQ
                       PwywwywQ
                       qQwQQwQQ''', {**PINK, 'Q': '#b06c80'}),
    'music_open': ('''PPPPPPPq
                      PvvvvvvQ
                      PvVVVVvQ
                      PvVVVVvQ
                      PvvvvvvQ
                      qQQQQQQQ''', {**PINK, 'Q': '#b06c80'}),
    'music_lid': ('''GGGGGGGGd
                     GgggggggD
                     GgooooogD
                     GgogGgogD
                     GgooooogD
                     GgggggggD
                     dDDDDDDDD''', {**GOLD, 'D': '#987220'}),
    'music_mirror': ('''GGGGGGGGd
                        GmmmmmMmD
                        GmmmmMmnD
                        GmmmMmnnD
                        GmmMmnnnD
                        dDDDDDDDD''', {**GOLD, 'D': '#987220'}),
    'music_dancer': ('''s
                        P
                        w''', PINK),
    # The night light's cap: a white heart, the right way up for whoever stands before it.
    'light_cap': ('''PPPPPPq
                     PppppPQ
                     PppwppQ
                     PpwwwpQ
                     PpwpwpQ
                     PpppppQ
                     qQQQQQQ''', {**PINK, 'Q': '#b06c80'}),
    # The bear's pale belly, the pads of his feet, a paw a shade darker than its arm.
    'bear_belly': ('''FffffF
                      ffttff
                      ftTttf
                      ftTttf
                      ffttfd
                      dddddd''', FUR),
    'bear_pad': ('''tT
                    nt''', FUR),
    'bear_arm': ('''Ff
                    ff
                    nn''', FUR),
    'bear_paw': ('''F
                    f
                    n''', FUR),
    # The horse: gray dapples on its flank and rump, a black hoof to every leg, a mane that runs back from the forelock, a saddle with yellow piping.
    'horse_flank': ('''LLLLLLLLLw
                       wwswwwwwww
                       wwwwwwswws
                       wwwwwwwwsw
                       gsssssssgg''', HORSE),
    'horse_rump': ('''LLLLLw
                      wwwsww
                      wswwww
                      wwwwsw
                      gsssgg''', HORSE),
    'horse_leg': ('''w
                     s
                     n''', HORSE),
    'horse_crown': ('''wmMw
                       wMmw
                       wmMw
                       wMmw''', HORSE),
    'horse_mane': ('''mM
                      Mm
                      mM
                      Mm''', HORSE),
    'saddle': ('''yyyyyY
                  rrrrrr
                  rLLrrd
                  yyyyyo''', {**RED, 'o': '#c8a02c'}),
    'saddle_side': ('yrdo', {**RED, 'o': '#c8a02c'}),
    'saddle_end': ('Yyyyyo', {**RED, 'o': '#c8a02c'}),
    # The doll: a white collar and hem, yellow hair down her back.
    'doll_skirt': ('''qppq
                      Pppq
                      Pppq
                      Ppqq
                      wwww''', PINK),
    'doll_bodice': ('''pwp
                       Ppq''', PINK),
    'doll_side': ('''shhh
                     sshH
                     SshH''', HAIR),
    'doll_back': ('''hhhh
                     hHhh
                     HhhH''', HAIR),
    'doll_fringe': ('''hhhHh
                       HhHhH''', HAIR),
    'doll_crown': ('''hhihh
                      hhihh
                      Hhihh
                      hhihH''', HAIR),
    'doll_arm': ('''p
                    s
                    s''', {**PINK}),
}
TRAIN = {'R': '#dc4c44', 'r': '#c43430', 'd': '#a22a28', 'D': '#842020', 'g': '#deb240', 'G': '#f0ca5c', 'o': '#b08828', 'B': '#c4e0f2', 'b': '#96c4e6', 'c': '#7aa8cc',
         'k': '#242226', 'K': '#3a383e', 'j': '#18161a', 's': '#78787c', 'S': '#9c9ca2', 't': '#54545a', 'y': '#f8e08a'}
TRAIN_ART = {
    # The boiler between its bands, the smokebox door in front with a lamp over it.
    'boiler': ('''RRGRRRGR
                  rrgrrrgr
                  rrgrrrgr
                  rrgrrrgr
                  DDoDDDoD''', TRAIN),
    'boiler_top': ('''RrrrrD
                      RrrrrD
                      GggggO
                      RrrrrD
                      RrrrrD
                      RrrrrD
                      GggggO
                      RrrrrD''', {**TRAIN, 'O': '#987220'}),
    'smokebox': ('''KkyykK
                    kSSSSk
                    kSttsk
                    kSttsk
                    jksskj''', TRAIN),
    # The cab: a window to every side and two in front, a way in at the back.
    'cab_side': ('''RRRRRd
                    rBbbbd
                    rbbbcd
                    rbbccd
                    rrrrrd
                    Gggggo
                    DDDDDD''', TRAIN),
    'cab_front': ('''RRRRRRRd
                     rBbrrBbd
                     rbcrrbcd
                     rrrrrrrd
                     rrrrrrrd
                     Gggggggo
                     DDDDDDDD''', TRAIN),
    'cab_back': ('''RRRRRRRd
                    rjjjjjjd
                    rjkkkkjd
                    rjkkkkjd
                    rrrrrrrd
                    Gggggggo
                    DDDDDDDD''', TRAIN),
    'cab_roof': ('''GGGGGGGGg
                    Ggggggggo
                    Ggggggggo
                    Ggggggggo
                    Ggggggggo
                    Ggggggggo
                    goooooooo''', TRAIN),
    'frame': ('''KKKKKKKKKKKKKK
                 kkkkkkkkkkkkkk''', TRAIN),
    'buffer': ('''KKKKKKKK
                  ksskkssk''', TRAIN),
    'wheel': ('''sSs
                 SWS
                 tst''', {**TRAIN, 'W': '#c8c8cc'}),
    'chimney': ('''Gg
                   Kk
                   Kk''', TRAIN),
    'soot': ('''kj
                jj''', TRAIN),
}
HOUSE = {'p': '#e6a8b4', 'q': '#dc9ca8', 'Q': '#c48894', 'w': '#f0ece4', 'v': '#d6d0c6', 'b': '#5a8cc4', 'B': '#7eaadc', 'D': '#8c5632', 'd': '#aa6e40', 'e': '#c08250', 'y': '#e8c038',
         'c': '#ecdcbe', 'C': '#dccaa8', 'u': '#c8dcec', 'U': '#b4ccde', 'f': '#966438', 'F': '#7c5030', 'K': '#0c0a0c', 'R': '#c44640', 'r': '#a63834', 'W': '#fbf8f0', 'h': '#7c5030',
         't': '#a0703e', 'g': '#6ea05a', 'G': '#5a8a4a', 'm': '#e8b04c'}
# The front: a window over each side of the hall, one beside the door, and the little door a real house would have.
FRONT = '''
pwwwwppppwwwwq
pwBbwppqpwBbwp
pwbbwpqppwbbwp
qvvvvqpppvvvvp
pppqpppqpppqpp
pwwwwqpppDDDDq
pwBbwpppqDdeDp
pwbbwppqpDddDp
qvvvvpqppDdyDp
QQQQQQQQQDddDQ
'''
SIDE = '''
pwwwwppwwwwq
pwBbwpqwBbwp
pwbbwqpwbbwp
qvvvvppvvvvp
pppqpppqpppq
pwwwwqpwwwwp
pwBbwppwBbwp
pwbbwpqwbbwp
qvvvvqpvvvvp
QQQQQQQQQQQQ
'''
# Inside: upstairs the bed stands pushed against the wall, and where it stood there is a gap in the floor.
INSIDE = '''
cccccccccvvvvc
cccCccccCvBbvc
hccccccccvvvvc
hWRRRRcCcccccc
hwwwwhccccccCc
ffffFKKKKFffff
uuuuuuuuuuuuuu
uttttuuuuggggu
utUUtuuuggGGgu
FFFFFFFFFFFFFF
'''


def sheet_of(name, size, patches):
    s = Sheet(name, size)
    for key, (rows, ink) in patches.items():
        s.put(key, art(rows, ink))
    return s


def shingles(w, h):
    """The roof from above, its courses two wide and running from gable to gable, every other one half a shingle on."""
    rnd = random.Random(8500); im = Image.new('RGBA', (w, h)); tones = [rnd.choice((-5, 0, 0, 5)) for _ in range(w * h)]
    for y in range(h):
        for x in range(w):
            course = min(x, w - 1 - x) // 2; one = (y + course % 2 * 2) // 4
            k = -17 if (y + course % 2 * 2) % 4 == 3 else tones[one * 7 + course] + (5 if min(x, w - 1 - x) % 2 else -4)
            im.putpixel((x, y), shade('#623e22', k))
    return im


def eaves(w, h):
    rnd = random.Random(8501 + w); im = Image.new('RGBA', (w, h))
    for y in range(h):
        for x in range(w):
            im.putpixel((x, y), shade('#623e22', (10 if y == 0 else -10) + (-9 if x % 4 == 3 else rnd.choice((0, 0, 4)))))
    return im


# ---- the letter blocks and the cut-outs ------------------------------------------------------------------------------------------------
# The letter blocks: bare wood with the letter painted down the whole of it, and a rim in its color around the ends.
LETTERS = {'a': ('#dc7068', '#b02c28', '.#./#.#/###/#.#/#.#'), 'b': ('#6f94e0', '#2a50b0', '##./#.#/##./#.#/##.'),
           'c': ('#74bc72', '#2a7a3a', '###/#../#../#../###'), 'd': ('#eebc4c', '#b8700c', '##./#.#/#.#/#.#/##.')}
WOOD, GRAIN = '#f4e8c8', '#e4d2a4'

PAPER = {'p': '#eee4cc', 'e': '#cabea2', 'k': '#5e5852', 'R': '#d25a5a', 'r': '#b04448', 'B': '#5a82c8', 'b': '#4468a8'}
DOLLS = '''
.ppp.ppp.
.kpk.kpk.
.ppp.ppp.
ppRpppBpp
.RRR.BBB.
.rRr.bBb.
.e.e.e.e.
'''
CUT = {'s': '#28242a', 'Y': '#f0d25a', 'y': '#d4b242', 'M': '#eaeada', 'm': '#ccccba'}
STAR = '''
..s...
..s...
..s...
..s...
..Y...
.YYY..
YYYYY.
.yYy..
..y...
......
'''
MOON = '''
..s...
..s...
..s...
..s...
.MMM..
MMM...
MM....
MMM.m.
.mmmm.
......
'''


def letter_blocks():
    s = Sheet('block/nursery_letter_blocks')
    for key, (rim, ink, rows) in LETTERS.items():
        rows = rows.split('/')
        s.put(key, art('\n'.join('w' + row.replace('.', 'w') + 'w' for row in rows), {'#': ink, 'w': WOOD}))
        s.put(key + '_end', art('rrrrr/rwwwr/rgggr/rwwwr/rrrrr'.replace('/', '\n'), {'r': rim, 'w': WOOD, 'g': GRAIN}))
    return s


def cut_outs(*laid):
    """Cut-outs side by side, everything around them clear."""
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for x, rows in laid:
        im.paste(art(rows, {**CUT, **PAPER}), (x, 0))
    return im


# ---- the toys -------------------------------------------------------------------------------------------------------------------------
def piece(lo, hi, all_=None, **faces):
    """
    One box, told by what is on its sides: the name of a patch, or of a plain color, which gets a patch of the size of the side. '~' mirrors a patch,
    and (patch, across, down) starts inside it. What the sheets have to hold is only known when every toy has been told.
    """
    return lo, hi, {f: faces.get(f, all_) for f in SIDES if faces.get(f, all_)}


BALL = [piece((5, 0, 5), (11, 6, 11), 'ball', up='ball_top', down='ball_top')]
TOP = [piece((7, 0, 7), (9, 2, 9), 'silver'), piece((5, 2, 5), (11, 4, 11), 'red'), piece((5.5, 4, 5.5), (10.5, 6, 10.5), 'yellow', up='top_yellow'),
       piece((7.5, 6, 7.5), (8.5, 8, 8.5), 'black')]


def jack_box(up):
    return [piece((4, 0, 4), (12, 8, 12), 'jack_side', up=up, down='blue'), piece((12, 4, 7.5), (14, 5, 8.5), 'silver'), piece((13, 4, 6.5), (14, 6, 7.5), 'red')]


JACK_SHUT = [*jack_box('blue'), piece((3.5, 8, 3.5), (12.5, 9, 12.5), 'red', up='jack_lid')]
JACK_OUT = [*jack_box('jack_hole'), piece((3.5, 8, 12), (12.5, 14, 13), 'red', north='jack_lid_in', south='jack_lid_back'), piece((7, 8, 7), (9, 11, 9), 'jack_spring'),
            piece((5.5, 11, 5.5), (10.5, 15, 10.5), 'jack_cheek', north='jack', up='jack_hat', down='white'), piece((6.5, 15, 6.5), (9.5, 16, 9.5), 'purple', up='jack_tip')]
MUSIC = [piece((4, 0, 7), (12, 4, 13), 'pink', north='music_front', up='music_open')]
MUSIC_SHUT = [*MUSIC, piece((3.5, 4, 6.5), (12.5, 5, 13.5), 'gold', up='music_lid')]
MUSIC_OPEN = [*MUSIC, piece((3.5, 4, 12.5), (12.5, 10, 13.5), 'gold', north='music_mirror', south=('music_lid', 0, 0)), piece((7.5, 4, 9.5), (8.5, 7, 10.5), 'music_dancer', up='skin', down='white')]
LIGHT = [piece((6, 0, 6), (10, 1, 10), 'white'), piece((5, 1, 5), (11, 6, 11), '#l'), piece((4.5, 6, 4.5), (11.5, 7, 11.5), 'pink', up='light_cap')]
TEDDY = [piece((5, 0, 5), (11, 6, 10), 'fur', north='bear_belly'), piece((5.5, 6, 5), (10.5, 10, 9), 'fur', north='bear'),
         piece((5, 9, 6), (6.5, 10.5, 7.5), 'mane'), piece((9.5, 9, 6), (11, 10.5, 7.5), 'mane'),
         *[piece((x, 2, 6), (x + 1, 5, 8), 'fur', east='bear_arm', west='bear_arm', north='bear_paw', south='bear_paw', down='mane') for x in (4, 11)],
         *[piece((x, 0, 3), (x + 2, 2, 5), 'mane', north='bear_pad') for x in (5, 9)]]
HORSE_TOY = [piece((2, 0, 1), (3, 2, 15), '#r'), piece((13, 0, 1), (14, 2, 15), '#r'),
             piece((5, 5, 3), (11, 10, 13), 'white', west='horse_flank', east='~horse_flank', north='horse_rump', south='horse_rump'),
             *[piece((x, 2, z), (x + 1, 5, z + 1), 'horse_leg', up='white', down='black') for x in (5, 10) for z in (4, 11)],
             piece((3, 2, 4), (13, 3, 5), 'red'), piece((3, 2, 11), (13, 3, 12), 'red'),
             piece((6, 9, 1), (10, 14, 5), 'white', north='horse_front', west='horse', east='~horse', up='horse_crown'),
             piece((7, 11, 4), (9, 15, 6), 'horse_mane', up=('horse_mane', 0, 0), down='mane'), piece((5, 10, 6), (11, 11, 10), 'red', up='saddle', west='saddle_side', east='~saddle_side', north='saddle_end', south='saddle_end'),
             piece((7, 7, 13), (9, 10, 15), ('horse_mane', 0, 0))]
DOLL = [piece((6, 0, 6), (10, 5, 10), 'doll_skirt', up='pink', down='white'), piece((6.5, 5, 6.5), (9.5, 7, 9.5), 'pink', north='doll_bodice'),
        piece((6, 7, 6), (10, 10, 10), 'skin', north='doll', west='doll_side', east='~doll_side', south='doll_back', up=('doll_crown', 0, 0)),
        piece((5.8, 9, 6.5), (10.2, 10.5, 10.2), 'doll_fringe', up='doll_crown', down='doll_crown'),
        *[piece((x, 4, 7), (x + 1, 7, 8), 'doll_arm', up='pink', down='skin') for x in (5.5, 9.5)]]
DRAWINGS = [piece((1, 2, 15), (15, 14, 16), 'cream', north='#p')]
TRAIN_TOY = [piece((4, 1, 1), (12, 3, 15), 'frame', north='buffer', south='buffer', up='black', down='black'),
             *[piece((x, 0, z), (x + 1, 3, z + 3), 'gray', east='wheel', west='wheel') for x in (3, 12) for z in (3, 10)],
             piece((5, 3, 1), (11, 8, 9), 'boiler', east='~boiler', north='smokebox', south='black', up='boiler_top', down='black'),
             piece((4, 3, 9), (12, 10, 15), 'cab_side', east='~cab_side', north='cab_front', south='cab_back', up='black', down='black'),
             piece((7, 8, 2), (9, 11, 4), 'chimney', up='soot', down='soot'), piece((3.5, 10, 8.5), (12.5, 11, 15.5), 'gold', up='cab_roof', down='cab_roof')]
ROOF = [piece((1, 10, 4), (15, 12, 16), ('verge', 0, 0), up='shingles', down='shingles', east='eave', west='eave'),
        piece((3, 12, 4), (13, 14, 16), ('verge', 2, 0), up=('shingles', 2, 0), down=('shingles', 2, 0), east='eave', west='eave'),
        piece((5, 14, 4), (11, 15, 16), ('verge', 4, 0), up=('shingles', 4, 0), down=('shingles', 4, 0), east='eave', west='eave')]
HOUSE_SHUT = [piece((1, 0, 4), (15, 10, 16), None, north='front', south='back', east='side', west='side'), *ROOF]
HOUSE_OPEN = [piece((1, 0, 5), (15, 10, 16), north='#i', south='back', east=('side', 0, 0), west=('side', 0, 0)), *ROOF,
              piece((1, 0, 0), (2, 10, 5), ('front', 0, 0), west=('front', 9, 0), east='leaf')]

HEADS = sheet_of('block/nursery_faces', 16, HEAD_ART)
TOYS = sheet_of('block/nursery_toys', 64, TOY_ART)
ENGINE = sheet_of('block/nursery_train', 32, TRAIN_ART)
HOUSES = Sheet('block/nursery_dollhouse', 32)
BLOCKS = letter_blocks()
for key, rows in (('front', FRONT), ('side', SIDE)):
    HOUSES.put(key, art(rows, HOUSE))
HOUSES.put('back', art('\n'.join('Q' * 14 if y == 9 else ''.join('q' if (x + y) % 4 == 3 else 'p' for x in range(14)) for y in range(10)), HOUSE))
HOUSES.put('leaf', art('ccccc\ncccCc\nccccc\ncCccc\nccccc\nFFFFF\nuuuuu\nuuUuu\nuuuuu\nFFFFF', HOUSE))
HOUSES.put('shingles', shingles(14, 12)); HOUSES.put('verge', eaves(14, 2)); HOUSES.put('eave', eaves(12, 2))

# Which sheets a toy may take from, the first of them its own, and the other pictures it has.
KEPT = {'ball': (BALL, [TOYS], {}), 'top_0': (TOP, [TOYS], {}), 'jack_box_0': (JACK_SHUT, [TOYS], {}), 'jack_box_1': (JACK_OUT, [TOYS, HEADS], {}),
        'music_box_0': (MUSIC_SHUT, [TOYS], {}), 'music_box_1': (MUSIC_OPEN, [TOYS], {}), 'night_light_0': (LIGHT, [TOYS], {'l': 'nursery_lamp'}),
        'night_light_1': (LIGHT, [TOYS], {'l': 'nursery_lamp_off'}), 'teddy': (TEDDY, [TOYS, HEADS], {}), 'rocking_horse_0': (HORSE_TOY, [TOYS, HEADS], {'r': 'nursery_red_wood'}),
        'doll': (DOLL, [TOYS, HEADS], {}), 'drawings_0': ([*DRAWINGS, piece((7.5, 12.5, 14.8), (8.5, 13.5, 15), 'red')], [TOYS], {'p': 'nursery_drawing'}),
        'drawings_1': ([*DRAWINGS, piece((7.5, 12.5, 14.8), (8.5, 13.5, 15), 'blue')], [TOYS], {'p': 'nursery_drawing_below'}), 'train': (TRAIN_TOY, [ENGINE], {}),
        'dollhouse_0': (HOUSE_SHUT, [HOUSES], {}), 'dollhouse_1': (HOUSE_OPEN, [HOUSES], {'i': 'nursery_dollhouse_inside'})}
PARTICLE = {'night_light_0': 'nursery_lamp', 'night_light_1': 'nursery_lamp_off', 'drawings_0': 'nursery_drawing', 'drawings_1': 'nursery_drawing_below',
            'train': 'nursery_train', 'dollhouse_0': 'nursery_dollhouse', 'dollhouse_1': 'nursery_dollhouse'}


def told(spec):
    key, across, down = spec if isinstance(spec, tuple) else (spec, 0, 0)
    return key.lstrip('~'), across, down, key.startswith('~')


def sides_of(elements):
    for lo, hi, faces in elements:
        for f, spec in faces.items():
            yield (*told(spec), *size_of(lo, hi, f))


for name, (elements, sheets, _) in KEPT.items():
    for key, _, _, _, w, h in sides_of(elements):
        if key in PLAIN and f'{key} {math.ceil(w)} {math.ceil(h)}' not in sheets[0].pictures:
            sheets[0].put(f'{key} {math.ceil(w)} {math.ceil(h)}', plain(key, math.ceil(w), math.ceil(h)))


def boxes(elements, sheets):
    """The boxes of a toy as the game wants them; the letters are the pictures of `sheets`, in their order."""
    out = []
    for lo, hi, faces in elements:
        laid = {}
        for f, spec in faces.items():
            key, across, down, mirrored = told(spec); w, h = size_of(lo, hi, f)
            if key.startswith('#'):
                laid[f] = {'texture': key}
                continue
            if key in PLAIN:
                key = f'{key} {math.ceil(w)} {math.ceil(h)}'
            n, sheet = next((n, s) for n, s in enumerate(sheets) if key in s.pictures)
            u0, v0, u1, v1 = sheet.uv((key, across, down), w, h, False)
            laid[f] = {'texture': '#' + 'sf'[n], 'uv': [u1, v0, u0, v1] if mirrored else [u0, v0, u1, v1]}
        out.append({'from': list(lo), 'to': list(hi), 'faces': laid})
    return out


def model(elements, particle='nursery_white_wood', **textures):
    used = {f['texture'][1:] for e in elements for f in e['faces'].values()}
    named = {k: v for k, v in {'s': 'nursery_swatches', **WOODS, **textures}.items() if k in used}
    return {'parent': 'minecraft:block/block', 'render_type': 'minecraft:cutout', 'ambientocclusion': False,
            'textures': {**{k: NS + 'block/' + v for k, v in named.items()}, 'particle': NS + 'block/' + particle}, 'elements': elements}


def toy(name, change=lambda e: e):
    elements, sheets, others = KEPT[name]
    return model(change(boxes(elements, sheets)), PARTICLE.get(name, 'nursery_white_wood'), **{'sf'[n]: s.name.split('/')[1] for n, s in enumerate(sheets)}, **others)


def turned(axis, angle, origin=(8, 0, 8)):
    def by(elements):
        for e in elements:
            e['rotation'] = {'origin': list(origin), 'axis': axis, 'angle': angle}
        return elements
    return by


def moved(across=0, up=0):
    """The same thing `across` farther back (the doll on the shelf) and `up` higher or lower (in the chest)."""
    def by(elements):
        for e in elements:
            for end in ('from', 'to'):
                e[end][1] += up; e[end][2] += across
        return elements
    return by


def hanging_blocks():
    """Three blocks from one bar, half a unit between them and each at a height of its own; the next letter on each next side."""
    out = [*copy.deepcopy(HOOK), box((2, 13.5, 7.75), (14, 14, 8.25), 'w')]
    for x, low, first in ((2.5, 6.5, 0), (8, 4, 1), (13.5, 8, 2)):
        side = {f: ('b', BLOCKS.uv('abcd'[(first + n) % 4], 5, 5, False)) for n, f in enumerate(('north', 'east', 'south', 'west'))}
        end = 'abcd'[first] + '_end'
        out += [box((x - 2.5, low, 5.5), (x + 2.5, low + 5, 10.5), 'b', overrides={**side, 'up': ('b', BLOCKS.uv(end, 5, 5, False)), 'down': ('b', BLOCKS.uv(end, 5, 5, False))}),
                string(x, 8, low + 5, 13.5)]
    return out


def hanging_dolls():
    """A square frame on four strings to the ceiling, a chain of paper dolls hanging from each side of it."""
    out = [box((3, 12.5, 2.75), (13, 13, 3.25), 'w'), box((3, 12.5, 12.75), (13, 13, 13.25), 'w'),
           box((2.75, 12.5, 3), (3.25, 13, 13), 'w'), box((12.75, 12.5, 3), (13.25, 13, 13), 'w'), *[string(x, z, 13, 16) for x in (3, 13) for z in (3, 13)]]
    for lo, hi, sides in (((3.5, 5.5, 3), (12.5, 12.5, 3), ('north', 'south')), ((3.5, 5, 13), (12.5, 12, 13), ('north', 'south')),
                          ((3, 5.5, 3.5), (3, 12.5, 12.5), ('east', 'west')), ((13, 6, 3.5), (13, 13, 12.5), ('east', 'west'))):
        out.append(box(lo, hi, 'p', [0, 0, 9, 7], faces_=sides))
    return out


def mobile():
    star, moon = [0, 0, 6, 10], [8, 0, 14, 10]
    return [box((2, 14, 7.5), (14, 14.5, 8.5), 'w'), box((7.5, 14, 2), (8.5, 14.5, 14), 'w'), color((7.75, 14.5, 7.75), (8.25, 16, 8.25), 'black'),
            box((1, 4, 8), (7, 14, 8), 'o', star, faces_=('north', 'south')), box((9, 4, 8), (15, 14, 8), 'o', moon, faces_=('north', 'south')),
            box((8, 4, 1), (8, 14, 7), 'o', star, faces_=('east', 'west')), box((8, 4, 9), (8, 14, 15), 'o', moon, faces_=('east', 'west'))]


def models():
    return {**{name: toy(name) for name in KEPT},
            'top_1': toy('top_0', turned('z', 45, (8, 3, 8))), 'rocking_horse_1': toy('rocking_horse_0', turned('x', 22.5)),
            'rocking_horse_2': toy('rocking_horse_0', turned('x', -22.5)), 'doll_shelf': toy('doll', moved(across=2)), 'doll_chest': toy('doll', moved(up=-7)),
            'blocks_hanging': model(hanging_blocks(), b='nursery_letter_blocks'), 'doll_hanging': model(hanging_dolls(), p='nursery_paper_dolls'),
            'mobile': model(mobile(), o='nursery_mobile')}


def inside():
    """The open house takes its picture as the game lays it: the last ten rows, from the second pixel to the fifteenth."""
    im = Image.new('RGBA', (16, 16), shade(HOUSE['c'], 0)); im.paste(art(INSIDE, HOUSE), (1, 6))
    return im


PICTURES = {'block/nursery_faces': HEADS.image(), 'block/nursery_toys': TOYS.image(), 'block/nursery_train': ENGINE.image(), 'block/nursery_dollhouse': HOUSES.image(),
            'block/nursery_dollhouse_inside': inside(), 'block/nursery_letter_blocks': BLOCKS.image(),
            'block/nursery_paper_dolls': cut_outs((0, DOLLS)), 'block/nursery_mobile': cut_outs((0, STAR), (8, MOON))}

if __name__ == '__main__':
    finish(__doc__, 'nursery_props', PICTURES, {f'models/block/nursery_{name}.json': m for name, m in models().items()}, "the child's toys")

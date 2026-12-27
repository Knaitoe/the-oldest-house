"""0.4.846: what is printed, written or shown on the small things of the quiet rooms, each drawn at the size of the face it lies on, a letter to a pixel.

These had been whole pictures of sixteen pixels pressed onto faces of eight, ten or twelve, so their lines were finer than the walls behind them. Each now keeps
what tells it from the next thing: the tin's sun and the words beside it, the sign's heading, the paper's photograph, the magazine's pears, the days of the month,
the lake on the postcard, the mantel clock's hands, the set's five pictures, the radio's dial, the plate, the meal and the dog's bowl.

A picture lies in the upper left corner of its sheet, and the rest of the sheet is its own paper, metal or cloth, which the thin sides of the thing show.
"""
import random

from PIL import Image

from redrawn import art

PAPER, TIN = '#ead9b4', '#b03a2e'
# Name: the sheet's ground (a color, or @ and the name of a cloth of the same rooms), its colors, its rows.
PRINTS = {
    # The two halves of one lid: the maker's sun on the left, four lines of color on the right. The rim runs around the two together.
    'tin_lid_left': (PAPER, dict(R=TIN, r='#8a2b22', s='#e8b63c', S='#c98a22', k='#5a3a1a'), """
        RRRRRRRRRRRRRRR
        R......S.......
        R...S.....S....
        R.....SSS......
        R....SkskS.....
        R..S.SsssS.S...
        R....SkkkS.....
        R.....SSS......
        R...S.....S....
        R......S.......
        rrrrrrrrrrrrrrr"""),
    'tin_lid_left_written': (PAPER, dict(R=TIN, r='#8a2b22', s='#e8b63c', S='#c98a22', w='#4a3d33'), """
        RRRRRRRRRRRRRRR
        R.S...S........
        R..SSS...ww.www
        R..SsS.........
        R..SSS...www.w.
        R.S...S........
        R..............
        R.www.ww.wwww..
        R..............
        R..............
        rrrrrrrrrrrrrrr"""),
    'tin_lid_right': (PAPER, dict(R=TIN, r='#8a2b22', S='#c98a22'), """
        RRRRRRRRRRRRRRR
        ..............R
        .RRRRRRRRRRRR.R
        ..............R
        .SSSSSSSS.....R
        ..............R
        .RRRRRRRRRRRR.R
        ..............R
        .SSSSSSSSSS...R
        ..............R
        rrrrrrrrrrrrrrr"""),
    # The reception's sign: a bold heading over two lines of small type.
    'placard': ('#efe8d4', dict(F='#7d6a4c', f='#93805f', n='#3b3a40', g='#77736b'), """
        ffffffffffff
        f..........F
        f.nnnnnnnn.F
        f..nnnnnn..F
        f..........F
        f.ggg.gggg.F
        f..........F
        f..gg.ggg..F
        f..........F
        FFFFFFFFFFFF"""),
    # The county paper: its masthead, a photograph, columns of type.
    'newsprint': ('#d8d2bf', dict(k='#2e2b26', g='#a59f8e', P='#8b8577', p='#6a655a', e='#c4bda8'), """
        ............
        .kkkkkkkkkk.
        ............
        .gggg.PPPPP.
        ......PPpPP.
        .gggg.pppPp.
        ......ppppp.
        .gggg.gggg..
        eeeeeeeeeeee"""),
    # County and Garden: two pears and a leaf under its title.
    'magazine_cover': ('#7f9a5c', dict(c='#e9e2c8', t='#4f6b39', y='#c9b552', Y='#a8933c', k='#5a3d22', l='#4f7a3d', d='#5d7342'), """
        ccccccccccc
        cttttctttcc
        ccccccccccc
        ...k.......
        ..yy...k...
        ..yyY.yy...
        .yyyY.yyY..
        .yyyYyyyYl.
        .yyYYyyyYll
        ..YYdyYYdll
        ddddddddddd"""),
    # The month's days under a brown band, and the same page written over.
    'calendar': ('#d8cfb5', dict(B='#7e6953', b='#6a5745', l='#cbbf9f', k='#8b8069', e='#c0b698'), """
        BBBBBBBBBBBB
        BBllllllllBB
        bbbbbbbbbbbb
        ...........e
        .k.k.k.k.k.e
        ...........e
        .k.k.k.k.k.e
        ...........e
        .k.k.k.k.k.e
        ...........e
        .k.k.k.k.k.e
        ...........e
        .k.k.k.k...e
        ...........e
        eeeeeeeeeeee"""),
    'calendar_written': ('#d8cfb5', dict(B='#7e6953', b='#6a5745', l='#cbbf9f', k='#a3987f', e='#c0b698', w='#46402f'), """
        BBBBBBBBBBBB
        BBllllllllBB
        bbbbbbbbbbbb
        ...........e
        .k.k.k.k.k.e
        .www.wwwww.e
        ...........e
        .k.k.k.k.k.e
        .ww.wwww...e
        ...........e
        .k.k.k.k.k.e
        .wwww.www..e
        ...........e
        .ww.www....e
        eeeeeeeeeeee"""),
    # A lake under hills, and the back of the same card: its stamp and what was written on it.
    'postcard': ('#ddd5bc', dict(s='#9db1b4', h='#6f8368', H='#566a58', w='#5f8088', W='#82a0a4'), """
        ..........
        .ssssssss.
        .sshsssss.
        .shhHsshs.
        .hhHHHhHH.
        .wwwwWWww.
        .wWWwwwww.
        .........."""),
    'postcard_written': ('#ddd5bc', dict(w='#514938', r='#a5493c', R='#83372d', e='#c6bda1'), """
        ..........
        .......rr.
        .wwww..RR.
        ..........
        .ww.wwww..
        ..........
        .wwww.ww..
        .........."""),
    # The mantel clock, at four.
    'clockface': ('#6e5b42', dict(b='#a8925f', d='#85714a', c='#e0d8bd', m='#8b8069', k='#38362e'), """
        ..bbbb..
        .bcmccb.
        bcckcccb
        bcckcccb
        bmckkcmd
        bcccckcd
        bccccccd
        .bcmccd.
        ..dddd.."""),
    # The waiting room's set: rain drifting over a coast, tomorrow's weather, a notice, nothing at all.
    'forecast': ('#4b6573', dict(y='#e2bd58', c='#d5dacb', C='#a7b1a6', r='#86b2c6', g='#38505c', l='#b9c4b8'), """
        ..........
        .....yyy..
        ...ccyyyy.
        ..cccccyy.
        .cccccccc.
        .CCCCCCCC.
        ..r..r..r.
        .r..r..r..
        gggggggggg
        glllgllglg"""),
    'notice': ('#6f7052', dict(h='#c9c39f', t='#b3ae89'), """
        ..........
        .hhhhhhhh.
        .hhhhhhhh.
        ..........
        .tttttt...
        ..........
        .tttttttt.
        ..........
        .tttt.....
        .........."""),
    'screen_off': ('#1f2524', dict(k='#161a19', l='#39433f', m='#2a3230'), """
        kkkkkkkkkk
        k........k
        k.lll....k
        k.lm.....k
        k.m......k
        k........k
        k........k
        k........k
        k........k
        kkkkkkkkkk"""),
    # The card from under the door, folded once, two lines in a hand.
    'hall_card': ('#efe6cf', dict(w='#5b4a3a', e='#d0c4a4', E='#dfd4b9'), """
        ........
        .wwwwww.
        EEEEEEEE
        .wwww...
        eeeeeeee"""),
    # Meat, beans and mash on the plate.
    'food': ('#d8c79f', dict(p='#efe5c8', m='#a5683d', M='#7f4a2a', h='#c08455', g='#6f8b45', G='#4f6a33', w='#f7eccb', W='#d9c592'), """
        ........
        .pppppp.
        .hmmpww.
        .mmmpwW.
        .mMMppp.
        .ppggGp.
        .ppGgpp.
        ........"""),
    'bowl_top': ('#c7cdd0', dict(d='#98a1a5', W='#3f5c71', w='#53758d', l='#8fb0c3'), """
        ......d
        .WWWWWd
        .Wwwwwd
        .Wwllwd
        .Wwwwwd
        .Wwwwwd
        ddddddd"""),
    # A white plate with a blue line inside the rim, clean and after supper.
    'china': ('#e2ded3', dict(b='#7288ab', w='#f1eee6', s='#dcd7ca'), """
        ...........
        .bbbbbbbbb.
        .bsssssssb.
        .bswwwwwwb.
        .bswwwwwwb.
        .bswwwwwwb.
        .bswwwwwwb.
        .bswwwwwwb.
        .bswwwwwwb.
        .bbbbbbbbb.
        ..........."""),
    'china_eaten': ('#e2ded3', dict(b='#7288ab', w='#f1eee6', s='#dcd7ca', m='#a07850', M='#8a5a3a', p='#d3bf95', g='#6e8a3a'), """
        ...........
        .bbbbbbbbb.
        .bsssssssb.
        .bswwwwgwb.
        .bswmmwwwb.
        .bsmMwppwb.
        .bswwpppwb.
        .bswwwwwwb.
        .bswgwwMwb.
        .bbbbbbbbb.
        ..........."""),
    # Written on in ballpoint: a line along each side, and two short ones on the toe, before the laces.
    'plimsolls_written': ('@plimsolls', dict(b='#2c4a9a', l='#f7f3e6', d='#a89f8a', k='#5a5346'), """
        ..........
        .bb.b.bb.b
        ..........
        ..........
        ..........
        .b.b......
        .bbb......
        ..b.......
        .lll......
        .ddd......
        .lll......
        .kkk......
        .kkk......
        .........."""),
    # A concert's ring on a black shirt, what stood in it half washed out.
    'tee_jeans_front': ('@tee_jeans', dict(k='#2e3033', o='#c4bda9', r='#a3654a', d='#3c3e42'), """
        ..kkkk..
        ...kk...
        ..oooo..
        .o....o.
        .o.r..o.
        .orrrro.
        .o....o.
        ..oooo..
        ........
        dddddddd"""),
    # The radio, lit and switched off.
    'radio_front': ('#7a5233', dict(l='#946744', d='#5d3d25', g='#cdbb94', G='#a8946d', y='#f0d78a', r='#b0302a', k='#2b2420'), """
        llllllllll
        .gggg.yry.
        .GGGG.yry.
        .gggg.....
        .GGGG.k.k.
        dddddddddd"""),
    'radio_front_off': ('#7a5233', dict(l='#946744', d='#5d3d25', g='#cdbb94', G='#a8946d', y='#8f8a78', r='#6e5a48', k='#2b2420'), """
        llllllllll
        .gggg.yry.
        .GGGG.yry.
        .gggg.....
        .GGGG.k.k.
        dddddddddd"""),
    'outlet': ('#e9e4d6', dict(k='#3a3a38', s='#c7c0ad'), """
        ....
        .kk.
        .ss.
        .kk.
        .ss.
        ssss"""),
    # A warm pane between two posts.
    'lamp_glass': ((244, 226, 170, 200), dict(k='#3b3a36', l=(255, 243, 205, 200)), "\n".join(['k.l.k'] * 16)),
}
COAST = ('........LL', '......LLll', '.....Llnnl'.replace('n', 'l'), '....Llllll', '...Lllllll', '..LLllllll', '.Lllllllll', 'LLllllllll', 'llllllllll', 'llllllllll')


def radar():
    """Eight pictures, one under the other: rain drifting over a coast from the west, and the beam that goes round."""
    sea, land, coast, beam = '#22383d', '#30503c', '#6f8a5c', '#a5c48a'
    rain = {'g': '#5c9163', 'y': '#c3b35c', 'r': '#c07743'}
    cloud = ('.ggg.', 'gyyyg', 'gyryg', '.ggg.')
    ways = [(1, 0), (1, 1), (0, 1), (-1, 1), (-1, 0), (-1, -1), (0, -1), (1, -1)]
    sheet = Image.new('RGBA', (16, 128), sea)
    for n in range(8):
        im = Image.new('RGBA', (16, 16), sea)
        paint = art("\n".join(COAST), {'L': coast, 'l': land})
        im.paste(paint, (0, 0), paint)
        # Two clouds eight pixels apart, a pixel on at every picture, so that the last leads into the first.
        for first in (n - 8, n, n + 8):
            for y, row in enumerate(cloud):
                for x, c in enumerate(row):
                    if c != '.' and 0 <= first + x < 10:
                        im.putpixel((first + x, 3 + y), art(c, {c: rain[c]}).getpixel((0, 0)))
        for k in range(5):
            x, y = 5 + ways[n][0] * k, 5 + ways[n][1] * k
            if 0 <= x < 10 and 0 <= y < 10:
                im.putpixel((x, y), art('b', {'b': beam}).getpixel((0, 0)))
        sheet.paste(im, (0, n * 16))
    return sheet


def snow():
    """No picture on the set: four of them, each scattered anew."""
    tones = [(66, 69, 64, 255), (88, 91, 86, 255), (112, 115, 110, 255), (141, 144, 138, 255)]
    rng = random.Random(8460)
    sheet = Image.new('RGBA', (16, 64))
    sheet.putdata([rng.choice(tones) for _ in range(16 * 64)])
    return sheet


def tiles(out):
    for name, (ground, ink, rows) in PRINTS.items():
        front = art(rows, ink)
        im = out[ground[1:]].copy() if isinstance(ground, str) and ground[0] == '@' else Image.new('RGBA', (16, 16), ground)
        im.paste(front, (0, 0), front)
        out[name] = im
    out['radar'] = radar()
    out['snow'] = snow()

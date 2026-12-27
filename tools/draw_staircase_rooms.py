#!/usr/bin/env python3
"""
0.4.847: the things of three rooms on the way down the great staircase, drawn again: the front room, the mending room and the settee
somebody sleeps on. They had been handfuls of boxes in the game's own wool, concrete, planks and iron with a whole block's picture squeezed
onto every face, so their pixels came out many times finer than the wall beside them. Here each thing has a shape of its own and a picture
of its own, a pixel of the picture to a pixel of the model.

The clipboard on the dresser, bare and with the shopping list; the radio, on and off; the cabinet with its one drawer, shut and open; the
biscuit tin of buttons, shut and open; the wall clock; the ceiling lamp, lit and dark; the small lamp on its cord; the standard lamp; the
sewing box, before and after the needle is threaded; the blue coat on its table, in five stages; and the two halves of the settee. The kinds
keep their names, their places and their sizes. What two kinds of one thing share is drawn by the same lines here, so that only what a reader
has changed is seen to change. Everything is a kind of the block leak_prop (StaircaseLeakProps).
"""
import random
from PIL import Image
import redrawn
from redrawn import Sheet, art, model, part, tone
from draw_cold_room_art import shade

KINDS = 'models/block/leak/%s.json'
SHEETS, MODELS = {}, {}


# ---------------------------------------------------------------- strokes

def plain(w, h, c):
    return Image.new('RGBA', (w, h), shade(c, 0))


def fill(im, x0, y0, x1, y1, c):
    """Both ends counted."""
    for y in range(max(y0, 0), min(y1, im.height - 1) + 1):
        for x in range(max(x0, 0), min(x1, im.width - 1) + 1):
            im.putpixel((x, y), shade(c, 0))
    return im


def rim(im, lit, dark):
    """The light comes from above and from the left: those two edges lit, the other two in shade."""
    w, h = im.size
    fill(im, 0, h - 1, w - 1, h - 1, dark); fill(im, w - 1, 0, w - 1, h - 1, dark)
    fill(im, 0, 0, w - 1, 0, lit); fill(im, 0, 0, 0, h - 2, lit)
    return im


def wood(w, h, c, seed, along='x', streaks=.03):
    """Planed wood: each fiber keeps one tone for a stretch, and here and there a darker streak runs a pixel or three along it."""
    rnd = random.Random(seed); im = Image.new('RGBA', (w, h)); lines, long = (h, w) if along == 'x' else (w, h)
    for n in range(lines):
        own = rnd.choice((-5, 0, 0, 5)); at = 0
        while at < long:
            run = rnd.randint(4, 9); k = own + rnd.choice((0, 0, -4, 3))
            for p in range(at, min(at + run, long)):
                im.putpixel((p, n) if along == 'x' else (n, p), shade(c, k))
            at += run
    for _ in range(round(w * h * streaks)):
        n, p = rnd.randrange(lines), rnd.randrange(long)
        for q in range(p, min(p + rnd.randint(2, 3), long)):
            im.putpixel((q, n) if along == 'x' else (n, q), shade(c, -14))
    return im


def cloth(w, h, c, seed, share=.16, deep=6):
    """Wool: short threads, two pixels each, a little lighter or darker than the rest."""
    rnd = random.Random(seed); im = plain(w, h, c)
    for _ in range(round(w * h * share / 2)):
        x, y = rnd.randrange(w), rnd.randrange(h); fill(im, x, y, x + 1, y, tone(c, rnd.choice((-deep, deep))))
    return im


def over(im, rows, ink, x=0, y=0):
    """A letter picture laid on another."""
    top = art(rows, ink); im.paste(top, (x, y), top)
    return im


# ---------------------------------------------------------------- boxes

class Thing:
    """The boxes of one kind. A box that does not fit its patch is kept in mind until all are tried, so that one run names every fault."""
    def __init__(self, sheet):
        self.sheet, self.boxes, self.faults = sheet, [], []

    def box(self, x0, y0, z0, x1, y1, z1, all_=None, spin=None, glow=0, only=None, **faces):
        turn = {'origin': list(spin[2]), 'axis': spin[0], 'angle': spin[1]} if spin else None
        try:
            e = part(self.sheet, [x0, y0, z0], [x1, y1, z1], all_, spin=turn, only=only, **faces)
        except AssertionError as fault:
            self.faults.append(fault); return
        if glow:
            e['shade'] = False
            for f in e['faces'].values():
                f['neoforge_data'] = {'block_light': glow, 'sky_light': 0}
        self.boxes.append(e)

    def disc(self, y0, y1, d, up=None, down=None, side=None, glow=0, x=8, z=8):
        """A round plate d pixels across, its edge in steps, about (x, z)."""
        step = {4: (1, 0), 5: (1, 0, 0), 6: (1, 0, 0), 8: (2, 1, 0, 0), 10: (2, 1, 0, 0, 0)}[d]; step += step[::-1][d % 2:]; at = 0
        while at < d:
            to = at
            while to < d and step[to] == step[at]:
                to += 1
            i, x0, z0 = step[at], x - d / 2, z - d / 2; faces = {}
            if up:
                faces['up'] = (up, at, i)
            if down:
                faces['down'] = (down, at, i)
            if side:
                faces.update(north=(side, d - to, 0), south=(side, at, 0), west=(side, i, 0), east=(side, i, 0))
            self.box(x0 + at, y0, z0 + i, x0 + to, y1, z0 + d - i, glow=glow, **faces)
            at = to

    def done(self):
        assert not self.faults, self.faults
        return self.boxes


def sheet(name, size, pictures):
    s = Sheet('block/staircase_rooms/' + name, size)
    for key, im in pictures.items():
        s.put(key, im)
    SHEETS[s.name] = s
    return s


def kind(name, thing):
    MODELS[KINDS % name] = model(thing.sheet, thing.done(), particle=True, occlusion=False, render='cutout')


BRASS, BRASS_LIT, BRASS_DARK = '#b5975a', '#dcc080', '#7a6236'
IRON, IRON_LIT, IRON_DARK = '#6a6c74', '#9a9da6', '#404249'
WALLS = ('north', 'south', 'east', 'west')


# ---------------------------------------------------------------- the front room (and the rooms that share its things)

def the_list():
    """A small clipboard lies on the dresser, and the shopping list goes under its clip. Four lines are all that eight pixels hold: three are crossed out in red
    pencil, the last one still wants buying."""
    leather, seam = '#3f5a4c', '#2c4036'
    board = rim(plain(10, 8, leather), tone(leather, 16), seam); fill(board, 2, 2, 7, 5, tone(leather, 6))
    paper = art("""
        wwwwwwww
        wrRRrRrw
        llllllll
        wrRrRRRr
        cccccccc
        wrRRRrww
        llllllll
        wkkwkkkw""", {'w': '#ece5d2', 'l': '#dfe0d6', 'c': '#d9d0b8', 'k': '#2d2f42', 'r': '#cb6c5e', 'R': '#654d59'})
    s = sheet('list', 32, {'board': board, 'paper': paper, 'clip': art("sttt", {'s': '#d8dbe0', 't': '#a9adb6'}), 'edge': plain(10, 1, seam), 'pale': plain(8, 1, '#cfc5ac')})
    for name in ('list_spot', 'list'):
        t = Thing(s); top = .2
        t.box(3, 0, 4, 13, .2, 12, 'edge', up='board', down=None)
        if name == 'list':
            t.box(4, .2, 4, 12, .3, 12, 'pale', up='paper', down=None); top = .3
        t.box(6, top, 4, 10, top + .1, 5, 'clip', down=None)
        kind(name, t)


def radio():
    """A table radio in a wooden case, its front to the south, its back board to the north with the slots its valves shine through: in one room it is seen from
    the one side and in another from the other."""
    case = '#7d5936'; lit, dark = tone(case, 24), tone(case, -28); base = '#4b3220'
    front = art("""
        lcCcCcwwwwwd
        lCcCcCwwwwwd
        lcCcCcwwwwwd
        bbbbbbbbbbbb""", {'l': tone(case, 16), 'w': case, 'd': dark, 'b': base, 'c': '#3b2d27', 'C': '#4e3c33'})
    back = art("""
        eccccccccccf
        ec.c.c.c.ccf
        ec.c.c.c.ccf
        fffffffffkff""", {'e': '#97794f', 'c': '#86693f', 'f': '#665035', 'k': '#231d1c'})
    ink = {'g': '#e6eda6', 'h': '#f6f8cf', 'm': '#98a662', 'n': '#d2432f', 'x': '#43493a', 'y': '#4f563f', 'z': '#2f3329', 'v': '#6b372d'}
    s = sheet('radio', 32, {
        'front': front, 'back': back, 'top': rim(wood(12, 5, case, 11), lit, tone(case, -12)), 'lid': rim(wood(10, 5, tone(case, 10), 12), tone(lit, 10), case), 'brow': plain(10, 1, lit),
        'side': fill(rim(wood(5, 4, case, 13), lit, dark), 0, 3, 4, 3, base), 'end': plain(5, 1, tone(case, 6)), 'strip': rim(plain(1, 4, '#86693f'), '#97794f', '#665035'), 'ledge': plain(12, 1, '#97794f'),
        'on': art("ghhg\nmgnm", ink), 'off': art("yxxy\nzxvz", ink), 'frame': plain(4, 1, '#4f3a24'), 'frameend': plain(1, 2, '#4f3a24'),
        'knob': plain(1, 1, '#d9c9a0'), 'knobtop': plain(1, 1, '#efe4c4'), 'knobside': plain(1, 1, '#9c8c66'),
        'works_on': art("""
            aaaaaaaaaaaa
            aaababbabaaa
            aabbabbabbaa
            aaaaaaaaaaaa""", {'a': '#c8702c', 'b': '#ffd27a'}),
        'works_off': plain(12, 4, '#241c1a')})
    for name, on in (('radio', True), ('radio_off', False)):
        t = Thing(s)
        t.box(2, 0, 3, 14, 4, 8, up='top', south='front', east='side', west='side')
        t.box(2, 0, 2.3, 14, 4, 3, only=('north',), north='works_on' if on else 'works_off', glow=12 if on else 0)
        t.box(2, 0, 2, 14, 4, 3, up='ledge', north='back', east='strip', west='strip')
        t.box(3, 4, 3, 13, 5, 8, up='lid', south='brow', north='brow', east='end', west='end')
        t.box(9, 2, 8, 13, 4, 8.2, up='frame', down='frame', east='frameend', west='frameend')
        t.box(9, 2, 8, 13, 4, 8.2, only=('south',), south='on' if on else 'off', glow=15 if on else 0)
        for x in (9, 12):
            t.box(x, 1, 8, x + 1, 2, 8.4, 'knobside', south='knob', up='knobtop', north=None)
        kind(name, t)


# A biscuit tin that holds buttons now: a rose in a cream oval on its lid.
TIN, TIN_LIT, TIN_DARK, BAND = '#a4a9b0', '#d3d7db', '#6e737c', '#5d8187'
ROSE = {'s': TIN_LIT, 'S': TIN, 'd': TIN_DARK, 'b': '#3f6a70', 'B': '#335860', 'c': '#eadfc2', 'C': '#d3c5a2', 'r': '#b8393a', 'R': '#8f2a31', 'p': '#d8605a', 'g': '#4f7a45', 'm': BAND}


def tin():
    lid = art("""
        .ssssssss.
        sbbccccbbd
        sbccprccBd
        scgprRrccd
        sccrRrrgCd
        sbccrrcCBd
        sbbCCCCBBd
        .dddddddd.""", ROSE)
    s = sheet('button_tin', 32, {
        'lid': lid, 'wall': art("sssssssssd\nddmmmmmmdd", ROSE), 'wall8': art("sssssssd\ndmmmmmmd", ROSE),
        'inside': art("""
            .llllllll.
            lmmmmmmmmd
            lmmmhhmmmd
            lmhhmmmmmd
            lmmmmmmmmd
            lmmmmmmmmd
            lmmmmmmmmd
            .dddddddd.""", {'l': TIN_LIT, 'm': '#8d929a', 'h': '#b9bdc3', 'd': TIN_DARK}),
        'edge': rim(plain(1, 8, TIN), TIN_LIT, TIN_DARK), 'rim': plain(10, 1, TIN_LIT), 'rimside': plain(1, 8, TIN_LIT), 'inner': plain(10, 2, '#5c6169'),
        'heap': art("""
            kkgkkukk
            kwkkkkbk
            gkkkukkk
            kkukkkwk
            kbkkgkkk""", {'k': '#26242c', 'g': '#8f7035', 'b': '#3b6786', 'w': '#9d9686', 'u': '#2f3c74'}),
        # The five the story counts: black horn, brass off a uniform, blue glass, shell a little chipped, and one covered in the coat's own blue.
        'horn': art(".hh.\nhokd\nkkod\n.dd.", {'k': '#4a4551', 'h': '#8b8594', 'd': '#2a2730', 'o': '#08060a'}), 'brass': art(".GG.\nGWgg\nGggy\n.yy.", {'g': '#d6ab54', 'G': '#f0cf80', 'W': '#fff4c8', 'y': '#a37830'}),
        'glass': art(".Bb.\nBobv\nbbov\n.vv.", {'b': '#58a0d0', 'B': '#b8e2f7', 'v': '#35759f', 'o': '#1d4a69'}), 'own': art(".Uu.\nUUuv\nuuuv\n.vv.", {'u': '#4459ab', 'U': '#7186d0', 'v': '#2f3f80'}),
        'shell': art(".WWW.\nWosoW\nWsssw\nWosow\n.Ww..", {'W': '#f6f1e6', 'w': '#dcd4c4', 's': '#c3b9a5', 'o': '#4f4839'}),
        'horn_s': art(".kk.", {'k': '#151318'}), 'brass_s': art(".kk.", {'k': '#86622a'}), 'glass_s': art(".kk.", {'k': '#2a5f85'}), 'own_s': art(".kk.", {'k': '#273468'}), 'shell_s': art(".kkk.", {'k': '#a59c8a'})})
    # The reader stands at the tin's north, so the lid is upright from there.
    t = Thing(s)
    t.box(4, 0, 4, 12, 2, 12, up=('!lid', 1, 0), north=('wall', 1, 0), south=('wall', 1, 0), east='wall8', west='wall8')
    t.box(3, 0, 5, 4, 2, 11, up=('!lid', 9, 1), west=('wall8', 1, 0), north=('wall', 9, 0), south=('wall', 0, 0))
    t.box(12, 0, 5, 13, 2, 11, up=('!lid', 0, 1), east=('wall8', 1, 0), north=('wall', 0, 0), south=('wall', 9, 0))
    kind('button_tin', t)
    t = Thing(s)
    t.box(4, 0, 4, 12, 2, 5, up='rim', north=('wall', 1, 0), south='inner', east='rimside', west='rimside')
    t.box(4, 0, 10, 12, 2, 11, up='rim', north='inner', south=('wall', 1, 0), east='rimside', west='rimside')
    t.box(3, 0, 5, 4, 2, 10, up='rimside', west=('wall8', 1, 0), east='inner', north='rimside', south='rimside')
    t.box(12, 0, 5, 13, 2, 10, up='rimside', east=('wall8', 1, 0), west='inner', north='rimside', south='rimside')
    t.box(4, 0, 5, 12, 1, 10, only=('up',), up='heap')
    for key, x, y, z, d, spin in (('horn', 8, 1.5, 5, 4, None), ('brass', 4, 1.7, 5, 4, None), ('glass', 3.5, 2.2, 6.9, 4, None), ('own', 8.5, 2.1, 6.9, 4, None), ('shell', 5.5, 2.7, 6.1, 5, ('x', -22.5))):
        t.box(x, y, z, x + d, y + .5, z + d, key + '_s', up='!' + key, down=None, spin=spin and (*spin, (x + d / 2, y, z + d / 2)))
    # The lid leans on the tin's back with its bare inside to the reader; its picture is on the other side.
    t.box(4, 0, 11, 12, 8, 12, up='rim', north=('inside', 1, 0), south=('lid', 1, 0), east='edge', west='edge')
    t.box(3, 1, 11, 4, 7, 12, up='rim', down='rim', north=('inside', 9, 1), south=('lid', 0, 1), west='edge')
    t.box(12, 1, 11, 13, 7, 12, up='rim', down='rim', north=('inside', 0, 1), south=('lid', 9, 1), east='edge')
    kind('button_tin_open', t)


def cabinet():
    """A small cabinet of spruce with one drawer of oak, waxed along its runners. Most readers come up to its back, so that is finished as its front is. In the open
    drawer lies the tin of buttons, its rose seen from farther off."""
    spruce, oak = '#735436', '#a8834f'; lit, dark, low = tone(spruce, 12), tone(spruce, -28), tone(spruce, -20)
    back = wood(14, 11, spruce, 21, 'y')
    fill(back, 0, 0, 13, 1, lit); fill(back, 0, 9, 13, 10, tone(spruce, -8)); fill(back, 0, 0, 1, 9, lit); fill(back, 12, 1, 13, 10, tone(spruce, -8))
    fill(back, 5, 3, 5, 7, low); fill(back, 8, 3, 8, 7, low); fill(back, 2, 2, 11, 2, dark); fill(back, 2, 2, 2, 8, dark); fill(back, 3, 8, 11, 8, tone(spruce, 20)); fill(back, 11, 3, 11, 8, tone(spruce, 20))
    side = wood(13, 11, spruce, 22, 'y'); fill(side, 0, 0, 0, 10, lit); fill(side, 12, 0, 12, 10, low); fill(side, 0, 10, 12, 10, low); fill(side, 0, 0, 12, 0, dark)
    doors = art("""
        aaaaaaaaaaaaaa
        adddddeadddddb
        admmmlkkdmmmlb
        adllllfadllllb
        bbbbbbbbbbbbbb""", {'a': lit, 'b': low, 'd': dark, 'm': spruce, 'l': tone(spruce, 20), 'e': dark, 'f': tone(spruce, 20), 'k': BRASS})
    top = rim(wood(16, 15, '#866640', 25), '#a07f54', '#6f5333'); lip = wood(16, 2, '#7b5c3a', 26); fill(lip, 0, 0, 15, 0, '#957449')
    runner = wood(10, 4, tone(oak, -6), 27); fill(runner, 0, 3, 9, 3, '#e4dcc0'); fill(runner, 0, 0, 9, 0, tone(oak, 18))
    s = sheet('cabinet', 48, {
        'top': top, 'lip': lip, 'back': back, 'side': side, 'doors': doors, 'stile': wood(1, 6, spruce, 28, 'y'), 'rail': plain(12, 1, dark), 'leg': rim(wood(2, 3, tone(spruce, -8), 29, 'y'), spruce, dark),
        'plate': rim(wood(12, 5, oak, 23), tone(oak, 24), tone(oak, -34)), 'platein': wood(12, 5, tone(oak, -12), 24), 'platetop': plain(12, 1, tone(oak, 30)), 'plateside': rim(plain(1, 5, tone(oak, -8)), tone(oak, 14), tone(oak, -30)), 'plateunder': plain(12, 1, tone(oak, -34)),
        'pull': art("illd", {'i': IRON_LIT, 'l': IRON, 'd': IRON_DARK}), 'pulltop': plain(4, 1, IRON_LIT), 'pullend': plain(1, 1, IRON_DARK),
        'runner': runner, 'wall': wood(10, 3, tone(oak, -26), 30), 'floor': wood(10, 10, tone(oak, -14), 31), 'edge': plain(1, 10, tone(oak, 22)), 'hole': plain(14, 12, '#1f1610'),
        'tinlid': art("""
            ssssss
            scprcd
            scrRCd
            dddddd""", ROSE), 'tinside': art("sssssd\ndmmmmd", ROSE)})
    for name, out in (('drawer', 0), ('drawer_open', 6)):
        t = Thing(s); hole = 'hole' if out else None
        for x in (1, 13):
            for z in (1, 12):
                t.box(x, 0, z, x + 2, 3, z + 2, 'leg', only=WALLS)
        t.box(1, 3, 1, 15, 8, 14, only=WALLS, north=('back', 0, 6), south='doors', west=('side', 0, 6), east=('side', 0, 6))
        t.box(1, 8, 1, 2, 14, 14, north=('back', 13, 0), south='stile', west='side', east=hole)
        t.box(14, 8, 1, 15, 14, 14, north=('back', 0, 0), south='stile', east='side', west=hole)
        t.box(2, 8, 1, 14, 14, 2, north=('back', 1, 0), south=hole)
        t.box(2, 13, 13, 14, 14, 14, south='rail', down='rail')
        t.box(0, 14, 0, 16, 16, 15, 'lip', up='top', down=None)
        t.box(2, 8, 14 + out, 14, 13, 15 + out, south='plate', up='platetop', down='plateunder', east='plateside', west='plateside', north='platein' if out else None)
        t.box(6, 10, 15 + out, 10, 11, 16 + out, south='pull', up='pulltop', down='pull', east='pullend', west='pullend')
        if out:
            t.box(2, 8, 2, 14, 8, 10, only=('up',), up='hole')
            t.box(2, 8, 10, 3, 12, 20, west='runner', up='edge', down='edge'); t.box(13, 8, 10, 14, 12, 20, east='runner', up='edge', down='edge')
            t.box(3, 9, 10, 3, 12, 20, only=('east',), east='wall'); t.box(13, 9, 10, 13, 12, 20, only=('west',), west='wall')
            t.box(3, 8, 10, 13, 9, 20, up='floor', down='floor')
            t.box(5, 9, 15, 11, 11, 19, 'tinside', up='tinlid', down=None)
        kind(name, t)


def clock():
    """A schoolroom clock: a round case, a small box under it for the pendulum, twelve marks and two hands, a little after six."""
    case = '#6f4c2f'; lit, dark = tone(case, 26), tone(case, -26)
    dial = art("""
        ..nwmwn..
        .wwwwwww.
        nwwwwwwwn
        wwwwwwwww
        mwwwwwwwm
        wwwwwwwww
        nwwwwwwwn
        .wwwwwww.
        ..nwmwn..""", {'w': '#efebdf', 'm': '#2f2a2c', 'n': '#b4ab98'})
    drop = art("""
        lllllc
        cskkkd
        ckBbkd""", {'l': lit, 'c': case, 'd': dark, 'k': '#221a18', 's': '#3a302c', 'B': BRASS_LIT, 'b': BRASS})
    s = sheet('clock', 32, {
        'bezel': rim(plain(10, 10, case), lit, dark), 'back': wood(10, 10, dark, 41), 'dial': dial, 'side': wood(2, 10, tone(case, -4), 42, 'y'), 'step': plain(10, 2, lit), 'under': plain(10, 2, dark), 'drop': drop, 'dropside': wood(2, 3, tone(case, -6), 43, 'y'),
        'dialtop': art('..bbbbb..', {'b': BRASS}), 'dialside': art('. . b b b b b . .'.replace(' ', '\n'), {'b': BRASS_DARK}), 'hand': plain(1, 4, '#262226'), 'hub': plain(1, 1, BRASS_LIT)})
    t = Thing(s)
    for x0, y0, x1, y1 in ((3, 5, 13, 11), (4, 4, 12, 5), (4, 11, 12, 12), (5, 3, 11, 4), (5, 12, 11, 13)):
        t.box(x0, y0, 0, x1, y1, 1.7, south=('bezel', x0 - 3, 13 - y1), north=('back', 13 - x1, 13 - y1), up='step', down='under', east='side', west='side')
    t.box(5, 0, 0, 11, 3, 1.7, south='drop', north='back', down='under', east='dropside', west='dropside')
    t.box(3.5, 3.5, 1.7, 12.5, 12.5, 2, north=None, south='dial', up='dialtop', down='dialtop', east='dialside', west='dialside')
    t.box(7.5, 5.5, 2, 8.5, 8.5, 2.15, 'hand', north=None)
    t.box(7.5, 8, 2.15, 8.5, 11.5, 2.27, 'hand', north=None, spin=('z', -22.5, (8, 8, 2)))
    t.box(7.5, 7.5, 2.27, 8.5, 8.5, 2.32, only=('south',), south='hub')
    kind('clock', t)


def ceiling_lamp():
    """A shallow bowl of white glass in a brass ring, on a short rod from the ceiling."""
    s = sheet('ceiling_lamp', 32, {
        'rose': plain(6, 6, BRASS_LIT), 'roseside': plain(6, 1, BRASS), 'rod': rim(plain(1, 2, BRASS), BRASS_LIT, BRASS_DARK),
        'ringtop': rim(plain(10, 10, BRASS), BRASS_LIT, BRASS_DARK), 'ringside': art("llllbbbbbb", {'l': BRASS_LIT, 'b': BRASS}), 'ringunder': plain(10, 10, BRASS_LIT),
        'on_side': plain(8, 1, '#ffe6ab'), 'on_wide': plain(8, 8, '#ffedbf'), 'on_low': fill(plain(6, 6, '#fff3cd'), 1, 1, 4, 4, '#fffef4'), 'on_lowside': plain(6, 1, '#fff3cf'),
        'off_side': plain(8, 1, '#a4a8a4'), 'off_wide': plain(8, 8, '#b6bab5'), 'off_low': fill(plain(6, 6, '#d4d7d1'), 2, 2, 3, 3, '#aeb2ad'), 'off_lowside': plain(6, 1, '#b2b6b1')})
    for name, on in (('light', True), ('light_off', False)):
        t = Thing(s); a = 'on_' if on else 'off_'; g = 15 if on else 0
        t.disc(15, 16, 6, up='rose', down='rose', side='roseside')
        t.box(7.5, 13, 7.5, 8.5, 15, 8.5, 'rod', only=WALLS)
        t.disc(12, 13, 10, up='ringtop', down='ringunder', side='ringside')
        t.disc(11, 12, 8, down=a + 'wide', side=a + 'side', glow=g)
        t.disc(10, 11, 6, down=a + 'low', side=a + 'lowside', glow=g)
        kind(name, t)


def small_lamp():
    """A lamp over a cooker or a table: a yellow enamel shade on a long cord, white inside, its bulb showing under it. It is always lit, and never bright."""
    yellow = '#d3a13a'
    s = sheet('small_lamp', 32, {
        'cord': plain(1, 25, '#3b2f2a'), 'rose': plain(4, 4, '#8a6a45'), 'roseside': plain(4, 1, '#6b5034'), 'cap': rim(plain(2, 1, BRASS), BRASS_LIT, BRASS), 'captop': plain(2, 2, BRASS_LIT),
        'tier1': art("llyyyyyydd", {'l': tone(yellow, 14), 'y': tone(yellow, -8), 'd': tone(yellow, -30)}), 'tier2': plain(8, 1, yellow), 'tier3': plain(4, 1, tone(yellow, 10)),
        'top1': plain(10, 10, tone(yellow, 14)), 'top2': plain(8, 8, tone(yellow, 22)), 'top3': plain(4, 4, tone(yellow, 30)), 'inside': fill(plain(10, 10, '#ffdf96'), 2, 2, 7, 7, '#ffecb6'), 'bulb': plain(2, 2, '#fffef2'), 'bulbside': plain(2, 1, '#fff6d6')})
    t = Thing(s)
    t.box(6, 31, 6, 10, 32, 10, 'roseside', up='rose', down='rose'); t.box(7.5, 6, 7.5, 8.5, 31, 8.5, 'cord', only=WALLS)
    t.box(7, 5, 7, 9, 6, 9, 'cap', up='captop', down=None)
    t.box(6, 4, 6, 10, 5, 10, 'tier3', up='top3', down=None); t.disc(3, 4, 8, up='top2', side='tier2'); t.disc(2, 3, 10, up='top1', side='tier1'); t.disc(2, 3, 10, down='inside', glow=12)
    t.box(7, 1, 7, 9, 2, 9, 'bulbside', up=None, down='bulb', glow=15)
    kind('small_light', t)


# ---------------------------------------------------------------- the mending room

def standard_lamp():
    """A lamp on a pole, with a shade of yellow cloth in pleats that is open below: whoever is low enough looks up into it at the bulb."""
    lit, mid, dark, hem, trim = '#ffe49c', '#f8cf73', '#e2a94c', '#9c5a34', '#c98644'

    def pleats(w, h, first, below, above=None):
        """Folds three pixels wide that run on from the lower part of the shade into the upper."""
        im = Image.new('RGBA', (w, h))
        for x in range(w):
            fill(im, x, 0, x, h - 1, (lit, mid, dark)[(x + first) % 3])
        fill(im, 0, h - 1, w - 1, h - 1, below)
        if above:
            fill(im, 0, 0, w - 1, 0, above)
        return im
    inner = Image.new('RGBA', (8, 5))
    for x in range(8):
        fill(inner, x, 0, x, 4, ('#fff3c8', '#ffeab0', '#ffe198')[(x + 1) % 3])
    ring = plain(10, 10, lit); under = plain(8, 8, '#ffeaae'); fill(under, 2, 2, 5, 5, '#fff6d6'); low, high = pleats(8, 5, 1, hem), pleats(8, 4, 1, mid, trim); fill(high, 0, 3, 7, 3, '#eebf62')
    s = sheet('standard_lamp', 32, {
        'foot': rim(plain(8, 8, '#5a4230'), '#6f543f', '#443022'), 'footside': art("llllbbbb", {'l': '#6a4b33', 'b': '#4c3524'}), 'boss': plain(2, 2, BRASS_LIT), 'bossside': plain(2, 1, BRASS),
        'pole': fill(plain(1, 21, BRASS), 0, 10, 0, 10, BRASS_DARK), 'low': low, 'high': high, 'inner': inner, 'corner': pleats(1, 5, 2, hem), 'ring': ring, 'braid': plain(10, 1, hem), 'braidside': plain(1, 10, hem),
        'under': under, 'top': rim(plain(8, 8, trim), tone(trim, 14), trim), 'bulb': plain(2, 2, '#fffdf0'), 'bulbside': plain(2, 4, '#fff8dc'), 'chain': plain(1, 5, BRASS)})
    t = Thing(s); g = 13
    t.disc(0, 1, 8, up='foot', side='footside'); t.box(7, 1, 7, 9, 2, 9, 'bossside', up='boss', down=None)
    t.box(7.5, 2, 7.5, 8.5, 22, 8.5, 'pole', only=WALLS)
    t.box(4, 22, 3, 12, 27, 4, north='low', south='inner', up=('ring', 1, 0), down='braid', east='corner', west='corner', glow=g)
    t.box(4, 22, 12, 12, 27, 13, south='low', north='inner', up=('ring', 1, 9), down='braid', east='corner', west='corner', glow=g)
    t.box(3, 22, 4, 4, 27, 12, west='low', east='inner', up=('ring', 0, 1), down='braidside', north='corner', south='corner', glow=g)
    t.box(12, 22, 4, 13, 27, 12, east='low', west='inner', up=('ring', 9, 1), down='braidside', north='corner', south='corner', glow=g)
    t.box(5, 27, 4, 11, 31, 12, north=('high', 1, 0), south=('high', 1, 0), up=('top', 1, 0), down=('under', 1, 0), east=('high', 0, 0), west=('high', 0, 0), glow=g)
    t.box(4, 27, 5, 5, 31, 11, west=('high', 1, 0), north=('high', 7, 0), south=('high', 0, 0), up=('top', 0, 1), down=('under', 0, 1), glow=g)
    t.box(11, 27, 5, 12, 31, 11, east=('high', 1, 0), north=('high', 0, 0), south=('high', 7, 0), up=('top', 7, 1), down=('under', 7, 1), glow=g)
    t.box(7, 22, 7, 9, 26, 9, 'bulbside', down='bulb', up='bulb', glow=15)
    t.box(9.25, 19, 7.75, 9.75, 23, 8.25, 'chain', up=None, down=None); t.box(9, 18, 7.5, 10, 19, 8.5, 'chain')
    kind('lamp_stand', t)


def sewing_box():
    """An oak sewing box, its two drawers to the north where the reader stands. In the tray on top are a red pincushion with pins and a needle in it and a reel of
    white thread. Once the needle is threaded, the thread hangs from its eye over the front of the box down to the knot in its end."""
    oak = '#8d6a3f'; lit, dark, foot = tone(oak, 26), tone(oak, -28), '#4d3820'; red = '#b03a38'
    front = art("""
        aaaaaaaaaaaa
        addddbaddddb
        admmlbadmmlb
        adlllbadlllb
        bbbbbbbbbbbb
        ffffffffffff""", {'a': lit, 'b': dark, 'd': tone(oak, -14), 'm': tone(oak, 8), 'l': tone(oak, 20), 'f': foot})
    s = sheet('sewing_box', 32, {
        'front': front, 'back': fill(rim(wood(12, 6, oak, 52), lit, dark), 0, 5, 11, 5, foot), 'side': fill(rim(wood(7, 6, oak, 51), lit, dark), 0, 5, 6, 5, foot),
        'rim': plain(12, 1, lit), 'rimside': plain(1, 7, lit), 'rail': wood(12, 2, tone(oak, 6), 53), 'railside': wood(7, 2, tone(oak, 6), 54), 'railin': plain(10, 2, dark), 'tray': plain(10, 5, '#4d3a4a'), 'knob': plain(1, 1, BRASS_LIT), 'knobside': plain(1, 1, BRASS),
        'red': art("""
            .rlr.
            rllrs
            rlrrs
            rrrss
            .sss.""", {'r': red, 'l': tone(red, 30), 's': tone(red, -28)}),
        'redside': art("lrrrs\nrrrss\nsssss", {'l': tone(red, 30), 'r': red, 's': tone(red, -28)}), 'leaf': art(".gg\nggG\nG..", {'g': '#6b9653', 'G': '#4b7540'}),
        'reel': rim(plain(4, 4, '#c79a5e'), '#e0ba80', '#96703e'), 'reelside': plain(1, 4, '#ab8049'), 'reeltop': plain(1, 4, '#e0ba80'), 'thread': art("www\nggg\nwww", {'w': '#f4f1e8', 'g': '#cfcabd'}),
        'steel': plain(1, 4, '#dfe5ec'), 'pin': plain(1, 2, '#aab0ba'), 'white': plain(1, 1, '#f2eee2'), 'yellow': plain(1, 1, '#e6b93e'), 'blue': plain(1, 1, '#5b86c8'), 'line': plain(1, 6, '#fbf9f2')})
    for name, threaded in (('sewing_box', False), ('sewing_threaded', True)):
        t = Thing(s)
        t.box(2, 0, 5, 14, 6, 12, only=WALLS, north='front', south='back', east='side', west='side')
        t.box(3, 6, 6, 13, 6, 11, only=('up',), up='tray')
        t.box(2, 6, 5, 14, 8, 6, up='rim', north='rail', south='rail', east='railside', west='railside')
        t.box(2, 6, 11, 14, 8, 12, up='rim', north='rail', south='rail', east='railside', west='railside')
        t.box(2, 6, 6, 3, 8, 11, up='rimside', west='railside', east='railin'); t.box(13, 6, 6, 14, 8, 11, up='rimside', east='railside', west='railin')
        for x in (4.5, 10.5):
            t.box(x, 3, 4.5, x + 1, 4, 5, 'knobside', north='knob', up='knob', south=None)
        t.disc(6, 9, 5, up='!red', side='redside', x=5.5, z=8.5)
        t.box(4, 9, 7, 7, 9.2, 10, only=('up',), up='!leaf')
        for x, z, c in ((3.5, 9, 'white'), (7, 7.25, 'yellow'), (3.75, 6.5, 'blue')):
            t.box(x, 9, z, x + .5, 10, z + .5, 'pin', only=WALLS); t.box(x - .25, 10, z - .25, x + .75, 11, z + .75, c)
        t.box(5.25, 9, 6.25, 5.75, 12, 6.75, 'steel', down=None)
        t.box(8, 6, 7, 9, 10, 11, 'reelside', west='reel', east='reel', up='reeltop', down=None); t.box(12, 6, 7, 13, 10, 11, 'reelside', west='reel', east='reel', up='reeltop', down=None)
        t.box(9, 6.5, 7.5, 12, 9.5, 10.5, 'thread', east=None, west=None, down=None)
        if threaded:
            t.box(5.2, 8, 4.4, 5.8, 11.9, 5, 'line', down=None, spin=('x', 22.5, (5.5, 8, 5)))
            t.box(5.25, 3, 4.4, 5.75, 8.2, 5, 'line', down=None)
            t.box(5, 2, 4.2, 6, 3, 5, 'line')
        kind(name, t)


def coat():
    """The blue coat lies on its back on the dark table with its collar at the far end, as whoever stands at the table's north sees it. The third of its four buttons
    is gone and the front falls open there. The sleeve to the reader's right has its seam burst with the pale lining showing; then it is turned inside out; or it is
    sewn shut at the cuff with great white stitches; or sewn as it should be. Last a brass button off a uniform sits among the black ones and the front lies closed."""
    blue = '#3b4c93'
    ink = {'B': blue, 'l': tone(blue, 22), 'b': tone(blue, -12), 's': tone(blue, -30), 'v': tone(blue, 12), 'C': '#2a3568', 'c': '#394685', 'L': tone(blue, 34), 'n': '#b9c6dc', 'N': '#8fa0c2', 'M': '#7183ab', 'K': '#141219', 'k': '#f0ecdf', 'W': '#f3f0e6'}
    chest = """
        CcccccC
        lCNNNCs
        lCNNMCs
        lLCMCLs
        lBLLLBs
        lBbKbBs
        lBBBsBs
        lBBKsBs"""
    closed = """
        lBBBBsBBs
        lBBBBsBBs
        lBBBBsBBs
        lssBKsBss
        bbbbbsbbs"""
    fallen = """
        lBBBNsBBs
        lBBnksBBs
        lBBnnsBBs
        lssBKsBss
        bbbbbsbbs"""
    oak = '#3f2a18'; top = wood(16, 16, oak, 61); fill(top, 0, 5, 15, 5, tone(oak, -14)); fill(top, 0, 10, 15, 10, tone(oak, -14)); rim(top, tone(oak, 16), tone(oak, -14))
    sleeves = {'burst': 'lBs lBs lns nnB nNs lnn lNs lBs CcC', 'turned': 'nns nsN nsn nsN nsN nsn nsN nsN NnN', 'shut': 'lBs lBs lBs lBs lBs lBs WsW WBW sss', 'sewn': 'lBs lBs lvs lBs lvs lBs lvs lBs CcC'}
    s = sheet('coat', 48, {
        'top': top, 'lip': plain(16, 1, tone(oak, 6)), 'leg': rim(wood(2, 10, tone(oak, -4), 62, 'y'), tone(oak, 12), tone(oak, -14)), 'apron': wood(12, 2, tone(oak, -8), 63), 'under': plain(16, 16, tone(oak, -14)),
        'chest': art(chest, ink), 'closed': art(closed, ink), 'fallen': art(fallen, ink), 'hem': plain(9, 1, tone(blue, -22)), 'flank': plain(8, 1, tone(blue, -10)), 'collar': art("ccccccc\nCcccccC", ink), 'wing': art("cC\ncC", ink), 'collarside': plain(7, 1, '#232c58'),
        'cuff': art("CNC", ink), 'cuffshut': art("WBW", ink), 'armside': plain(9, 1, tone(blue, -14)), 'pale': plain(9, 1, '#a3b1cd'), 'paleend': plain(3, 1, '#8797b8'), 'loose': plain(1, 1, '#f3f0e6'),
        'left': art('lBs lBs lBs lBs lBs lBs CcC'.replace(' ', '\n'), ink), 'brass': plain(1, 1, '#f7d88a'), 'brassside': plain(1, 1, '#b98a3a'), **{k: art(v.replace(' ', '\n'), ink) for k, v in sleeves.items()}})
    for name, sleeve, button in (('coat_sleeve', 'burst', False), ('coat_turned', 'turned', False), ('coat_shut', 'shut', False), ('coat_sewn', 'sewn', False), ('coat_buttoned', 'sewn', True)):
        t = Thing(s)
        for x in (1, 13):
            for z in (1, 13):
                t.box(x, 0, z, x + 2, 10, z + 2, 'leg', only=WALLS)
        for z in (1.5, 13.5):
            t.box(2, 8, z, 14, 10, z + 1, 'apron', only=('north', 'south')); t.box(z, 8, 2, z + 1, 10, 14, 'apron', only=('east', 'west'))
        t.box(0, 10, 0, 16, 11, 16, 'lip', up='top', down='under')
        # x runs to the reader's left: what they see at the right of the coat has the smallest x.
        t.box(5, 11, 6, 12, 12, 14, up='!chest', only=('up', 'south', 'east', 'west'), south='hem', east='flank', west='flank')
        t.box(4, 11, 1, 13, 12, 6, up='!closed' if button else '!fallen', only=('up', *WALLS), north='hem', south='hem', east='flank', west='flank')
        t.box(5, 12, 13, 12, 12.5, 14, 'collarside', up='!collar', down=None); t.box(5.5, 12, 11, 7.5, 12.4, 13, 'collarside', up='!wing', down=None); t.box(9.5, 12, 11, 11.5, 12.4, 13, 'collarside', up='!wing', down=None)
        t.box(10.3, 11, 5.5, 13.3, 11.8, 12.5, up='!left', only=('up', *WALLS), north='cuff', south='hem', east='armside', west='armside', spin=('y', -22.5, (11.8, 11, 12.5)))
        out = sleeve == 'turned'; side, end = ('pale', 'paleend') if out else ('armside', 'cuffshut' if sleeve == 'shut' else 'cuff'); turn = ('y', 22.5, (5.2, 11, 12.5))
        t.box(3.7, 11, 3.5, 6.7, 11.8, 12.5, up='!' + sleeve, only=('up', *WALLS), north=end, south='hem', west=side, east=side, spin=turn)
        if sleeve == 'burst':
            t.box(2.7, 11, 6.5, 3.7, 11.3, 7, 'loose', only=('up', 'north', 'south', 'west'), spin=turn)
        if button:
            t.box(8, 12, 4, 9, 12.6, 5, 'brassside', up='brass', down=None)
        kind(name, t)


# ---------------------------------------------------------------- the settee

def settee():
    """A deep blue settee with piped cushions on wooden feet, over two cells. Somebody is asleep on it, and nobody can say who: the red blanket is drawn over them. It
    rises and sinks by a pixel. When they wake it is thrown back over their feet, and there are only the bare seat and the hollow in the pillow to see."""
    blue = '#2b387c'; pipe = '#6074b8'; shadow = tone(pipe, -44); red = '#9a322f'; cream = '#ddcfa6'; under = '#c07a68'; pillow = '#e3ddcb'

    def piped(w, h, c, seed, edges):
        im = cloth(w, h, c, seed)
        for e, at in (('b', (0, h - 1, w - 1, h - 1)), ('r', (w - 1, 0, w - 1, h - 1)), ('t', (0, 0, w - 1, 0)), ('l', (0, 0, 0, h - 1))):
            if e in edges:
                fill(im, *at, shadow if e in 'br' else pipe)
        return im

    def blanket(w, h, seed, stripes, c=red):
        im = cloth(w, h, c, seed, .14)
        for x in stripes:
            fill(im, x, 0, x, h - 1, cream)
        return im
    back = piped(14, 5, blue, 71, 'tblr')
    for x in (4, 9):
        fill(back, x, 2, x, 2, tone(blue, -34)); fill(back, x, 1, x, 1, tone(blue, 20))
    front = blanket(16, 6, 73, (7, 9)); fill(front, 0, 4, 15, 4, tone(red, -30)); feet_front = blanket(16, 6, 74, (8, 10)); fill(feet_front, 0, 4, 15, 4, tone(red, -30))
    hollow = piped(14, 11, tone(blue, 6), 75, 'tblr'); fill(hollow, 5, 3, 9, 7, tone(blue, -6)); fill(hollow, 5, 3, 9, 3, tone(blue, -14))
    s = sheet('settee', 48, {
        'joint': cloth(12, 5, tone(blue, -12), 91), 'foot': rim(plain(2, 2, '#5a3d27'), '#7a5638', '#3c2819'), 'rail': cloth(14, 3, tone(blue, -12), 70), 'seat': piped(14, 11, tone(blue, 6), 75, 'tblr'), 'hollow': hollow, 'seatfront': piped(14, 2, blue, 76, 'tlr'),
        'back': back, 'frame': piped(16, 2, tone(blue, 4), 78, 't'), 'behind': cloth(16, 12, tone(blue, -8), 79), 'frametop': piped(16, 2, tone(blue, 12), 80, 'b'), 'cushiontop': plain(14, 2, tone(blue, 14)), 'end': cloth(3, 12, tone(blue, -8), 82),
        'armfront': piped(2, 8, tone(blue, -2), 83, 'lr'), 'armside': cloth(14, 8, tone(blue, -6), 84), 'rollfront': art("ppq\npsq", {'p': pipe, 's': tone(blue, -20), 'q': shadow}), 'rolltop': piped(3, 14, tone(blue, 14), 85, 'lr'), 'rollunder': plain(3, 14, tone(blue, -30)), 'rollside': piped(14, 2, tone(blue, 2), 86, 'b'),
        'pillow': rim(plain(5, 9, pillow), '#f4f0e4', '#c9c1ab'), 'dent': rim(plain(5, 5, '#c9c2ad'), '#b0a891', '#dcd5c2'), 'pillowside': art("eeeeeeeee\nmmmmmmmmm\nsssssssss", {'e': '#ece7d9', 'm': '#d8d1be', 's': '#b5ad97'}),
        'redtop': blanket(16, 12, 72, (6, 8)), 'redfront': front, 'redend': cloth(12, 5, tone(red, -14), 87, .14), 'feettop': blanket(16, 12, 77, (5, 7)), 'feetfront': feet_front,
        'under': blanket(6, 12, 88, (1, 3), under), 'underside': cloth(12, 3, tone(under, -24), 89, .14), 'underfront': blanket(6, 3, 90, (2, 4), tone(under, -8))})

    def frame(t, feet, seat='seat'):
        """Everything but the bedding. The one half has its arm at x 16 and the other at x 0; they meet at the seam between their two seat cushions."""
        inner = 'east' if feet else 'west'

        def box(x0, y0, z0, x1, y1, z1, all_=None, **k):
            t.box(16 - x1 if feet else x0, y0, z0, 16 - x0 if feet else x1, y1, z1, all_, **k)
        for z in (2, 13):
            box(0, 0, z, 1, 2, z + 2, 'foot', only=WALLS); box(13, 0, z, 15, 2, z + 2, 'foot', only=WALLS)
        box(0, 2, 2, 14, 5, 14, north='rail', **{inner: 'joint'})
        box(0, 5, 1, 14, 7, 12, north='seatfront', up=seat, **{inner: 'joint'})
        box(0, 5, 12, 14, 7, 14, only=(inner,), **{inner: 'joint'}); box(0, 7, 12, 14, 12, 14, north='back', **{inner: 'joint'}); box(0, 7, 12, 13, 12, 14, only=('up',), up='cushiontop')
        box(0, 2, 14, 16, 14, 16, south='behind', up='frametop', east='end', west='end'); box(0, 12, 14, 16, 14, 16, only=('north',), north='frame')
        box(14, 2, 1, 16, 10, 14, north='armfront', east='armside', west='armside')
        box(13, 10, 0, 16, 12, 14, up='rolltop', north='rollfront', south=None, east='rollside', west='rollside', down='rollunder')

    def red_(t, x0, y0, z0, x1, y1, z1, row=0, feet=False):
        top, face = ('feettop', 'feetfront') if feet else ('redtop', 'redfront')
        t.box(x0, y0, z0, x1, y1, z1, 'redend', up=(top, x0, max(z0 - 1, 0)), north=(face, 16 - x1, row), south=(face, 16 - x1, 0), down=None)

    def head(t, covered=True):
        t.box(9, 7, 2, 14, 9, 11, 'pillowside', up=None, down=None, west=None if covered else 'pillowside')
        t.box(9, 9, 4, 14, 9, 9, only=('up',), up='dent')
        t.box(9, 9, 2, 14, 10, 4, 'pillowside', up='pillow', down=None); t.box(9, 9, 9, 14, 10, 11, 'pillowside', up=('pillow', 0, 7), down=None)
    for name, breath in (('sleeper_in', 1), ('sleeper_out', 0)):
        t = Thing(s); frame(t, False); head(t)
        red_(t, 0, 7, 1, 10, 8, 12); red_(t, 0, 3, 0, 10, 8, 1)
        red_(t, 0, 8, 3, 3, 9, 10); red_(t, 3, 8, 2, 9, 9 + breath, 11); red_(t, 4, 9 + breath, 4, 8, 10 + breath, 9); red_(t, 9, 8, 4, 12, 11, 9)
        kind(name, t)
    t = Thing(s); frame(t, False, 'hollow'); head(t, False)
    red_(t, 0, 7, 1, 4, 8, 12); red_(t, 0, 3, 0, 4, 8, 1); red_(t, 0, 8, 3, 2, 9, 10)
    # What lay over them is turned back over their feet, its paler underside up, in a fold thicker toward the back of the seat.
    t.box(4, 7, 1, 6, 10, 12, 'underside', up=('under', 4, 0), north=('underfront', 0, 0), south=('underfront', 0, 0), down=None)
    t.box(1, 8, 1, 4, 9, 3, 'underside', up=('under', 1, 0), north=('underfront', 2, 2), south=('underfront', 2, 2), down=None); t.box(1, 9, 3, 4, 10, 10, 'underside', up=('under', 1, 2), north=('underfront', 2, 2), south=('underfront', 2, 2), down=None)
    t.box(1, 8, 10, 4, 9, 12, 'underside', up=('under', 1, 9), north=('underfront', 2, 2), south=('underfront', 2, 2), down=None)
    kind('sleeper_awake', t)
    t = Thing(s); frame(t, True)
    red_(t, 3, 7, 1, 16, 8, 12, feet=True); red_(t, 3, 3, 0, 16, 8, 1, feet=True); red_(t, 7, 8, 3, 16, 9, 10, feet=True); red_(t, 4, 8, 4, 7, 11, 9, feet=True)
    kind('settee_feet', t)


def main():
    for draw in (the_list, radio, tin, cabinet, clock, ceiling_lamp, small_lamp, standard_lamp, sewing_box, coat, settee):
        draw()
    redrawn.finish(__doc__, 'staircase_rooms', {name: s.image() for name, s in SHEETS.items()}, MODELS, 'the front room, the mending room and the settee down the great staircase')


if __name__ == '__main__':
    main()

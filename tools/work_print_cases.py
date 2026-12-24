"""Work print, 0.4.830: what stands on the closed shop's shelves (docs/WORK_PRINT_0_4_203.md).

The covers had been a title band over a few squares of color. Each is a film of its own now, by its name in the shop's ledger: a horror
picture as somebody would have made it who lives in this game. A case is five pixels wide and seven high, at the game's own sixteen to a
block, so a cover is one thing that can be told across the shop: a face, a hand out of the ground, a boat before a drain.
"""
import random
from PIL import Image
from draw_cold_room_art import shade
from redrawn import Sheet, art, part

INK = {'k': '#141417', 'K': '#28282f', 'g': '#474a53', 'G': '#7f838d', 'w': '#c6cad1', 'W': '#f3f1e8',
       'r': '#8c1d1b', 'R': '#d8382c', 'o': '#b9591a', 'O': '#f0922c', 'y': '#cf9f2e', 'Y': '#f7dc6a',
       'e': '#1d4a26', 'E': '#3d8f3c', 'L': '#7ed957', 'n': '#141d3a', 'N': '#2b4a88', 'b': '#4a83c4', 'B': '#a8d0ec',
       't': '#0c343d', 'T': '#1f7a80', 'C': '#5ce6da', 'p': '#43205c', 'P': '#8a43b4', 'V': '#e98af5',
       'd': '#38241a', 'D': '#694428', 'a': '#96683b', 'A': '#c99d62', 'S': '#e8d3a4', 'f': '#d9a688', 'F': '#a8694f',
       'i': '#ddd6ca', 'I': '#aea598', 'm': '#f0a3a8', 'M': '#c4616f'}

# name in the code: (title, the line on the cover, spine color, the cover)
TITLES = {
    # ------------------------------------------------------------------ the shop's own handful
    'mining': ('The Mining', 'All mine and no craft.', 'D', """
        RkRRk
        aLELa
        LkLkL
        ELkLE
        LkkkL
        akEka
        aDaDa"""),
    'nightmare': ('A Nightmare on Oak Street', 'Whatever you do, do not stay up.', 'n', """
        nnnYY
        bnnYY
        bNNNb
        nLNLn
        nnNnn
        WRRRR
        WkWWk"""),
    'him': ('Him', 'He is down there with the pipes.', 'g', """
        GgGRR
        kkkRR
        WkWkg
        kkkkg
        gkgkg
        bDaDb
        bBbbB"""),
    'chickens': ('The Chickens', 'There was one on the fence. Then there were four.', 'b', """
        RWRRW
        BWWWB
        BkWkB
        BOOOB
        BWRWB
        WWWWW
        EeEEe"""),
    'nosferender': ('Nosferender', 'A symphony of blocks. Do not look at him.', 'k', """
        wGwwG
        GkkkG
        VVkVV
        kkkkk
        GkkkG
        kGkGk
        kGkGk"""),
    'quiet': ('A Quiet Cave', 'Stay on the wool.', 't', """
        CkkkC
        CTTTC
        kTtTk
        kSSSk
        TtCtT
        tCtCt
        WkWWk"""),
    # ------------------------------------------------------------------ the rest of the wall
    'motel': ('Bedrock Motel', 'Twelve rooms, twelve vacancies.', 'w', """
        RkRRk
        wwwBb
        wkwkw
        kkkkw
        kkkww
        kkkww
        kkkww"""),
    'wail': ('Wail', 'What is your favorite scary mob?', 'W', """
        RkRkR
        WWWWW
        WkWkW
        WGWGW
        WWkWW
        WWWWW
        wkwkw"""),
    'stonecutter': ('The Taiga Stonecutter', 'Who will be left, and what will be left of the stone?', 'e', """
        YkYYk
        ewGwe
        wGgGw
        GgRgG
        wGgGw
        ewGwe
        aDaDa"""),
    'pumpkin': ('Pumpkin Night', 'He wore it so nobody would mind if he looked.', 'o', """
        kkEkk
        oOOOo
        OkOkO
        OOkOO
        OkYkO
        oOOOo
        WkWWk"""),
    'golem': ('Frankengolem', 'Four of iron and one of pumpkin.', 'I', """
        kkYkk
        iiiiE
        gIiIg
        iRiRi
        iiFiE
        iIFIi
        EkEEk"""),
    'silverfish': ('Silverfish', 'In the mine, everyone can hear you dig.', 'k', """
        wkwkw
        kkkkk
        kkPkk
        kPpPk
        kpLpk
        kPLPk
        eLLLe"""),
    'cleric': ('The Cleric', 'One weak potion. One golden apple.', 'K', """
        pppDp
        pYDYp
        YYYYY
        YWYYy
        YYYYy
        pYyyp
        WkWWk"""),
    'static': ('Static', 'It is all square in there.', 'N', """
        BkBBk
        ggggg
        gBwBg
        gwBwg
        gBkBg
        gkkkg
        kkkkk"""),
    'drowned': ('Dawn of the Drowned', 'When there is no more room in the river.', 'T', """
        ROYOR
        OYYYO
        OTTTO
        TCTCT
        TTTTT
        bBbBb
        WnWWn"""),
    'dirt': ('Evil Dirt', 'Nobody planted that.', 'd', """
        YnYYn
        nEnEE
        nEEEn
        nnEEn
        nnEnn
        EeEeE
        DdDDd"""),
    'slime': ('The Slime', 'Hit it and there are two.', 'E', """
        WkWWk
        kkkkk
        LLLLL
        LeLeL
        LLLLL
        LLeLL
        EEEEE"""),
    'small': ('Small Zombie', 'He fits through the gap.', 'R', """
        YkYYk
        kEEEk
        EEEEE
        EkEkE
        EEeEE
        RbRbR
        NbbbN"""),
    'cactus': ('Cactushead', 'He has such points to show you.', 'e', """
        NkNNk
        wEEEw
        EkEkE
        wEEEw
        EEwEE
        wkkkw
        EEEEE"""),
    'omen': ('Bad Omen', 'You should not have hit the one with the flag.', 'r', """
        RkRRk
        GGGGG
        kkGkk
        GWGWG
        GGgGG
        GGgGG
        TgggT"""),
    'wolf': ('Good Boy', 'You gave him a bone. You did not give him two.', 'g', """
        GkkkG
        GGGGG
        wRGRw
        GwSwG
        kSkSk
        kWrWk
        RkRRk"""),
    'bee': ('The Bee', 'Be very sorry.', 'y', """
        nknkn
        yYYYy
        RRYRR
        YYYYY
        ddddd
        YYYYY
        kkWkk"""),
    'cat': ('Cat Sematary', 'Sometimes three hearts is better.', 'k', """
        kNNNk
        kkkkk
        kLkLk
        kkMkk
        kWkWk
        GgNGg
        OkOOk"""),
    'minecart': ('Minecartine', 'She came with the rails.', 'r', """
        WkWWk
        nnnnn
        rRRRr
        YRRRY
        rRRRr
        kgkgk
        aGaGa"""),
    'husk': ('The Husk', 'He did not burn.', 'S', """
        OkOOk
        SASAS
        SSASS
        SkSkS
        ASASA
        SkkkS
        yAyAy"""),
    'bat': ('Count Bat', 'He squeaks. Then he bites.', 'p', """
        nYYYn
        YYYYY
        kYYYk
        kkkkk
        YkkkY
        nYkYn
        RkRRk"""),
    'spider': ('Eight Legs and a Bow', 'It has a rider.', 'w', """
        RkRRk
        kwwwk
        wkkkw
        kRkRk
        kkRkk
        wkkkw
        kwwwk"""),
    'hayman': ('The Hay Man', 'The harvest wants a word.', 'y', """
        nnYnn
        nnyYn
        YYyYY
        nnYyn
        nYnYn
        ROYOR
        WrWWr"""),
    'witch': ('The Witch of the Swamp Hut', 'She drinks before every fight.', 'P', """
        ppkpp
        pkkkp
        kkLkk
        fkfkf
        ffFff
        pfFLp
        WpWWp"""),
    'fog': ('Render Distance', 'It is out there. It has not loaded yet.', 'w', """
        WWWWW
        wwwww
        wGwGw
        wwwww
        GwGGw
        EGEEG
        kWkkW"""),
    'dig': ('Never Dig Straight Down', 'You were told.', 'O', """
        EEEEE
        DkkkD
        gkfkg
        gkbkg
        gkkkg
        gOYOg
        OYOYO"""),
    'sheep': ('Silence of the Sheep', 'She has stopped.', 'W', """
        WWWWW
        WmmmW
        kWmWk
        mmmmm
        mOaOm
        WmmmW
        RkRRk"""),
    'stew': ('Suspicious Stew', 'It depends on the flower.', 'D', """
        WeWWe
        eeeRe
        eYebe
        DoOoD
        DDDDD
        eDDDe
        eeeee"""),
    'cabin': ('The Cabin in the Oaks', 'It was three blocks high and had no door.', 'e', """
        nYnnn
        EnDnE
        EDDDE
        DDDDD
        DYDkD
        aaaka
        RnRRn"""),
    'redstone': ('Paranormal Redstone', 'Nobody had wired it.', 'e', """
        EkkkR
        eEEEe
        eEkke
        eEkke
        eEkke
        EEEEE
        EkEEk"""),
    'later': ('Twenty-Eight Nights Later', 'Nobody had slept through one of them.', 'R', """
        RRRRR
        RRRkR
        kRRkR
        kRWkk
        kkWkk
        kkkkk
        RkRRk"""),
}

W, H = 5, 7


# 0.4.831: the six whose tapes are still in them, as they lie in a hand: the same pictures, nine by twelve.
IN_HAND = {
    'mining': """
        kkkkkkkkk
        kWkWWkWWk
        aDaaDaaDa
        aLLELLEDa
        DLkkLkkLa
        aEkkLkkLD
        aLLLkLLEa
        DELkkkLLa
        aLLkkkELD
        aDLkEkLDa
        aDaDDaDaa
        DaaDaaDaa""",
    'nightmare': """
        nnnnnnnYY
        nWnnnnYYY
        nnnnnnnYY
        bnnnnnnnb
        bbNnnnNbb
        NbbNNNbbN
        nNNLNLNNn
        nnnNNNnnn
        nnnnNnnnn
        WWnnnnnnn
        WWRRRRRRR
        drrrrrrrd""",
    'him': """
        GgGGgGRRG
        gGgGgRRRR
        kkkkkRRRR
        kkkkkrRRr
        kWWkWWkGk
        kkkkkkkGk
        kkkkkkkkk
        gkkkkkkkg
        bBbbDbbBb
        bbDAADbBb
        BbbDDbbbb
        bbBbbbBbb""",
    'chickens': """
        BBBRRRBBB
        BBWWWWWBB
        BBkWWWkBB
        BBWOOOWBB
        BBWoooWBB
        BWWWRWWWB
        WWiWRWiWW
        WWWWWWWWW
        BWWiWiWWB
        AAAAAAAAA
        BDBBDBBDB
        EEeEEEeEE""",
    'nosferender': """
        wWwwwwwwG
        wwkkkkkwG
        wwkkkkkwG
        wwVVkVVwG
        GwkkkkkwG
        GwwkkkwwG
        GkkkkkkkG
        kwGkkkGwk
        kwGkkkGwk
        kGgkgkgGk
        GGgkgkgGG
        gggkgkggg""",
    'quiet': """
        kCkkkkkCk
        CCkkkkkCC
        kCTTTTTCk
        kkTTTTTkk
        kkTtttTkk
        kkSSSSSkk
        tTSkSkSTt
        tTTtCtTTt
        tTtCtCtTt
        kTTtCtTTk
        kkkkkkkkk
        WiWWiWWiW"""}


# 0.4.831: the shop's four posters, thirteen by twenty in their frames, each for a film somebody can put on.
POSTERS = {
    'chickens': """
        OOOOOOOOOOOOO
        OkkkOkkkkkkkO
        OOOOOOOOOOOOO
        OOOOORRROOOOO
        OOOOWWRWWOOOO
        oOOWWWWWWWOOo
        oOOWkWWWkWOOo
        oOOWkWWWkWOOo
        oooWWOOOWWooo
        oooWWoooWWooo
        oooiWWRWWiooo
        ooiWWWRWWWioo
        ooWWWWWWWWWoo
        oiWWWWWWWWWio
        oWWiWWWWWiWWo
        rWWiWWWWWiWWr
        AAAAAAAAAAAAA
        DDaDDDaDDDaDD
        eEaEeEaEEeaEe
        eedeeedeeedee""",
    'nosferender': """
        wwwwwwwwwwwww
        wkkkkkkkkkkkw
        wwwwwwwwwwwww
        WWWWkkkkkWWWW
        WWWkkkkkkkWWW
        WWWkkkkkkkWWW
        WWWVVVkVVVWWW
        WWWkkkkkkkWWW
        kWkWkkkkkWkWk
        kkkWWkkkWWkkk
        WkWWWkkkWWWkW
        WkkWkkkkkWkkW
        wwkkkkkkkkkww
        wwGGkkkkkGGww
        wwGGGkkkGGGGG
        wwGGGkkkGGggg
        GGGGgkgkggggg
        GGGGgkgkggKKK
        ggggKkKkKKKKK
        ggggKkKkKKKKK""",
    'nightmare': """
        nnnnnnnnnnnnn
        nRRnRRRRnRRRn
        nnnnnnnnnnnnn
        nnWnnnnnnYYYn
        nnnnnnnnnYYYn
        bnnnnnnnnYYYn
        bbnnnnnnnnnbb
        NbbNnnnnnNbbN
        nNbbNNNNNbbNn
        nnNbNLNLNbNnn
        nnnNNNNNNNnnn
        nnnnnNNNnnnnn
        nWnnnnNnnnnnn
        nnnnnnnnnnWnn
        DnnnDDDDDnnnD
        DWWDfffffDWWD
        DWWfWkfWkfWWD
        DRRfffffffRRD
        DRRRRRRRRRRRD
        DrrrrrrrrrrrD""",
    'mining': """
        yyyyyyyyyyyyy
        ykkkykkkkkkky
        yyyyyyyyyyyyy
        aaDaaaDaaaDaa
        aDLLaLLLLDaDa
        aLLLLLLLLLEaa
        DELkkLLLkkLDa
        aLLkkLLLkkLLD
        aLELLLkLLLELa
        DLLLLkkkLLLLa
        aELLkkkkkLLED
        aLLLkkkkkLLLa
        DLELkkEkkLELa
        aDLLkLLLkLLDa
        aaELLLELLLEaD
        DaDLLaDLLDaaa
        aaDaaaDaaGGaa
        aaDaaaDaaGGaa
        aaDaaaDaaaDaa
        DDDDDDDDDDDDD"""}
SHEETS = tuple(POSTERS)


def one_sheet(name):
    """A poster on a picture of its own, in the upper left corner."""
    im = Image.new('RGBA', (16, 32), INK['k']); im.paste(art(POSTERS[name], INK), (0, 0)); return im


def in_hand(name):
    """A case as an item: its shell, the strip of its spine at the left, and the cover."""
    im = Image.new('RGBA', (16, 16)); px = im.load(); ink = {k: tuple(int(v[i:i + 2], 16) for i in (1, 3, 5)) + (255,) for k, v in INK.items()}
    for y in range(1, 15):
        for x in range(2, 14):
            px[x, y] = ink['g'] if y == 1 and x < 13 or x == 2 and y < 14 else ink['k'] if x == 13 or y == 14 else ink['K']
    spine = ink[TITLES[name][2]]
    for y in range(2, 14):
        px[3, y] = spine
    im.paste(art(IN_HAND[name], INK), (4, 2)); return im


def boards(w, h, base, seed):
    """Dark shop shelving: a grain a shade apart from row to row."""
    rnd = random.Random(seed); im = Image.new('RGBA', (w, h))
    for y in range(h):
        k = rnd.randint(-4, 4)
        for x in range(w):
            if rnd.random() < .12:
                k = rnd.randint(-5, 5)
            im.putpixel((x, y), shade(base, k - (8 if y % 5 == 4 else 0)))
    return im


def cover(name):
    """A film's cover, as it faces out from the shelf."""
    return art(TITLES[name][3], INK)


def sides(name):
    """The case's color, and the copies that stand behind it: light, dark, light, dark. Laid across its side and down its top."""
    im = Image.new('RGBA', (4, 1)); base = INK[TITLES[name][2]]
    for x in range(4):
        im.putpixel((x, 0), shade(base, (10, -26, 2, -34)[x]))
    return im


# Which film stands where on each shelf: the upper row and the lower one, from the left as a reader sees them. What stands on the wall under CULT, what under NEW, and what in the middle.
LOOKS = {
    'shelf_0': ('pumpkin', 'slime', 'fog', 'dig', None, 'stew'), 'shelf_1': ('bee', 'sheep', 'cabin', 'small', 'wail', 'redstone'), 'shelf_2': ('mining', 'mining', 'later', 'wolf', 'cactus', 'husk'),
    'shelf_cult_0': ('nosferender', 'golem', 'bat', 'witch', 'hayman', 'motel'), 'shelf_cult_1': ('chickens', 'chickens', 'husk', 'silverfish', 'cat', 'omen'),
    'shelf_cult_2': ('stonecutter', 'drowned', 'dirt', 'nosferender', 'spider', 'cleric'), 'shelf_cult_3': ('motel', 'pumpkin', 'static', 'minecart', None, 'golem'),
    'shelf_new_0': ('quiet', 'quiet', 'fog', 'him', 'wail', 'sheep'), 'shelf_new_1': ('nightmare', 'nightmare', 'cabin', 'mining', 'redstone', 'dig'),
    'shelf_new_2': ('him', 'him', 'later', 'stew', 'quiet', 'small'), 'shelf_new_3': ('mining', 'chickens', 'wail', 'nightmare', 'cactus', None)}
# The three on the ends of the middle racks, under their own NEW.
DISPLAY = ('him', 'mining', 'quiet')


def left(slot):
    """Where a case begins on its shelf, in the model's own sixteenths (its front to the north, so the reader's left is the greater x)."""
    return 10.7 - 5.2 * slot


def case(s, name, x, y, z, deep=3.75):
    """One film on a shelf: its cover to the front, its copies behind it."""
    return [part(s, (x, y, z), (x + W, y + H, z + deep), None, north=name, only=('north',)),
            part(s, (x, y, z), (x + W, y + H, z + deep), None, stretch=True, east='!' + name + ' side', west=name + ' side', only=('east', 'west')),
            part(s, (x, y, z), (x + W, y + H, z + deep), None, stretch=True, up=name + ' top', only=('up',))]


def table():
    """What the game reads (labyrinth/VideoCases.java): every film's name and line, which stands where, the upper row first, an empty name for a gap, and which the four posters are for."""
    return {'titles': {k: {'name': v[0], 'line': v[1]} for k, v in TITLES.items()},
            'shelves': {**{k: [n or '' for n in v] for k, v in LOOKS.items()}, 'shelf_3': ['', '', '', *DISPLAY]}, 'posters': list(SHEETS)}


def on_sheet(s, names):
    for n in names:
        s.put(n, cover(n)); s.put(n + ' side', sides(n)); s.put(n + ' top', sides(n).transpose(Image.ROTATE_90).transpose(Image.FLIP_TOP_BOTTOM))


def shelves():
    """Every shelf of tapes: two boards with their strips of price tags, the cases standing on them, a dark back."""
    s = Sheet('block/work_print/cases', 64); on_sheet(s, TITLES)
    s.put('tags', art("PPRRPPPRRPPPRRPP", {'P': '#ddd6c4', 'R': '#b83a30'})); s.put('board', boards(16, 14, '#5a4636', 81)); s.put('back', boards(16, 16, '#32261c', 82)); s.put('end', boards(14, 16, '#54412f', 83))
    out = {}
    for look, names in LOOKS.items():
        es = [part(s, (.25, y, 2), (15.75, y + 1, 16), 'board', north='tags', only=('north', 'up', 'down')) for y in (0, 8)]
        es += [part(s, (0, 0, 2), (.25, 16, 16), 'end', north=('end', 0, 0), only=('north', 'west', 'east', 'up')), part(s, (15.75, 0, 2), (16, 16, 16), 'end', north=('end', 0, 0), only=('north', 'west', 'east', 'up')),
               part(s, (0, 0, 15), (16, 16, 16), 'back', only=('north', 'south', 'up'), up=('back', 0, 0))]
        for i, n in enumerate(names):
            if n:
                es += case(s, n, left(i % 3), 9 if i < 3 else 1, 3.1 + .35 * ((i * 7 + len(look) * 3 + ord(look[-1])) % 4))
        out[look] = es
    return s, out


def sheet(path, names=None, cell=26, columns=9):
    """Every cover enlarged, with its title: for looking at."""
    import textwrap
    from PIL import ImageDraw, ImageFont
    names = list(names or TITLES); w = W * cell + 22; h = H * cell + 52; font = ImageFont.load_default(15)
    out = Image.new('RGB', (columns * w, -(-len(names) // columns) * h), '#14161b'); d = ImageDraw.Draw(out)
    for i, n in enumerate(names):
        x, y = i % columns * w + 11, i // columns * h + 8
        out.paste(cover(n).resize((W * cell, H * cell), Image.NEAREST).convert('RGB'), (x, y))
        d.multiline_text((x, y + H * cell + 4), '\n'.join(textwrap.wrap(TITLES[n][0], 17)), font=font, fill='#e8e4d8', spacing=2)
    out.save(path)


if __name__ == '__main__':
    import sys
    sheet(sys.argv[1])

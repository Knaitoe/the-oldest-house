"""We Used to Live Here (0.4.833): the photograph on the wall of the copied home, and the one that hangs there from the sixth visit on.

Two framed prints of the same house: with the three who live there, and with the four who say they have lived there for a long time. The
frame is the same, down to the dust along its top. Sixteen pixels to a block; the prints face north and the block state turns them. They
are stages 1 and 2 of the literary_prop block's photograph; tools/generate_literary_assets.py draws the other two and leaves these to this
tool. Run with --check to confirm the committed files.
"""
from redrawn import Sheet, art, finish, flat, model, part, speck, tone

INK = {
    's': '#d6cbb1', 'S': '#cabfa4', 'r': '#6a5947', 'R': '#584939', 'w': '#ab9c7f', 'W': '#9c8d71', 'g': '#e4dcc6', 'd': '#4b3d2f',
    'l': '#8c7e62', 'L': '#7d7055', 'p': '#b3a585', 'h': '#33291f', 'H': '#c9b185', 'n': '#ddc6a4', 'f': '#463b30', 'F': '#372e25', 'm': '#8a6a58',
    'M': '#775a4a', 'c': '#c3b18f', 'C': '#b29f7d', 'k': '#5d6660', 'K': '#4f5751', 'b': '#a5806a',
}
THREE = art('''
    SSssssssssssss
    sssssrrrrsssss
    ssssrrggrrssss
    sssrrrggrrrsss
    ssRRRRRRRRRRss
    swwhhwhhwwwwws
    sWwnnwnnwwddws
    swffFwmmwhhdws
    sWffFwmmwnndWs
    LwffFmmmmccdwL
    lLffFmmMmcCpll
    llllllllllpppl
''', INK)
FOUR = art('''
    SSssssssssssss
    sssssrrrrsssss
    ssssrrggrrssss
    sssrrrggrrrsss
    ssRRRRRRRRRRss
    sHHwwhhwwwwwws
    snnwwnnwHHddws
    kkKwbbMwnnhhws
    kkKwbbMwccnnWs
    kkKbbbMbccffwL
    kkKbbbMbcCfFll
    llllllllllpppl
''', INK)
WOOD = '#4e3726'


def frame(seed, name, picture, dust):
    s = Sheet('block/family_photo/' + name, 32)
    s.put('print', picture)
    long = flat(16, 1, tone(WOOD, 8), seed, 3)
    s.put('long', long)
    s.put('upright', flat(1, 12, WOOD, seed + 1, 3))
    s.put('foot', flat(16, 1, tone(WOOD, -10), seed + 2, 3))
    s.put('side', flat(2, 12, tone(WOOD, -8), seed + 3, 2))
    top = flat(16, 2, tone(WOOD, 4), seed + 4, 3)
    s.put('top', speck(top, seed + 5, ['#a39a8b', '#b0a798'], .3) if dust else top)
    s.put('under', flat(16, 2, tone(WOOD, -20), seed + 6, 2))
    s.put('end', flat(2, 1, tone(WOOD, -8), seed + 7, 2))
    s.put('back', flat(16, 14, '#6f5c43', seed + 8, 3))
    return s


def hung(s):
    return model(s, [
        part(s, (1, 2, 15), (15, 14, 16), only=('north', 'south'), north='print', south='back'),
        part(s, (0, 14, 14), (16, 15, 16), north='long', south='foot', up='top', down='under', east='end', west='end'),
        part(s, (0, 1, 14), (16, 2, 16), north='foot', south='foot', up='under', down='under', east='end', west='end'),
        part(s, (0, 2, 14), (1, 14, 16), only=('north', 'south', 'east', 'west'), all_='upright', east='side', west='side'),
        part(s, (15, 2, 14), (16, 14, 16), only=('north', 'south', 'east', 'west'), all_='upright', east='side', west='side'),
    ], particle='s', occlusion=False)


SHEETS = {1: frame(8331, 'three', THREE, True), 2: frame(8331, 'four', FOUR, True)}

if __name__ == '__main__':
    finish(__doc__, 'family_photographs', {s.name: s.image() for s in SHEETS.values()},
           {f'models/block/literary_photo_{stage}.json': hung(s) for stage, s in SHEETS.items()}, 'the family\'s photographs', record=False)

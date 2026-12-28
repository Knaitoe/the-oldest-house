#!/usr/bin/env python3
"""0.4.850: what stands and lies along the trail in Borrasca's woods, a pixel of the picture to a pixel of the model: the knapsack left there, the padlock
(loose, and on the gate in the fence), the ridge lamp lit and dark, the four markers with their numbers, the hazard tape, the boot prints that lead uphill and
the name patch. They had shown whole squares of the trail's atlas, squeezed onto every side of every box, so that the same strap or stripe came back at four sizes.

The atlas (textures/entity/borrasca_trail_atlas.png) is drawn by tools/generate_borrasca_trail_assets.py for the trail's whole blocks, the bark, the plain fence and
what is held in the hand; the block states of all these are written there too. Here are the pictures in textures/block/borrasca_trail/ and the models that show
them. --check verifies everything; --sheet PATH writes a contact sheet.
"""
from PIL import Image
from generate_borrasca_trail_assets import ATLAS, GLYPHS, wires
from redrawn import Sheet, art, finish, model, part

HOME = 'block/borrasca_trail/'


def plain(w, h, color):
    return art('\n'.join(['a' * w] * h), {'a': color})


# ---------------------------------------------------------------------------------------------------------------- the knapsack
# Teal canvas, tan webbing, pale buckles. Its front looks north: a flap over the top, held by two straps, and a pocket low on the front.
CANVAS = {'h': '#5c9088', 't': '#457770', 'T': '#3b6962', 'd': '#2c4b46', 'S': '#b09d70', 's': '#8e7d58', 'n': '#6c5e41', 'b': '#d8cfaa', 'z': '#b9b49a'}
pack = Sheet(HOME + 'pack', 32)
pack.put('front', art('''
    hhShhhhShh
    ttSttttStt
    ttsttttstt
    ddsddddsdd
    TTsTTTTsTT
    TTsTTTTsTT
    TTnTTTTnTT
    TTsTTTTsTT
    dTsTTTTsTd
    ddnddddndd''', CANVAS))
pack.put('pocket', art('''
    hShhhhSh
    dsdzzdsd
    TbTTTTbT
    dnddddnd''', CANVAS))
pack.put('side', art('''
    hhhhhhhhhh
    tttttttttt
    tttttttttt
    dddddddddd
    TTThhhhTTT
    TTdttttdTT
    TTdttttdTT
    TTdttttdTT
    dTTddddTTd
    dddddddddd''', CANVAS))
# The back, that lies against whoever carries it: a pad, and the two shoulder straps from the top down to the corners.
pack.put('back', art('''
    hhhSSSShhh
    ttSsttsStt
    tSshhhhsSt
    tSsttttsSt
    tSsttttsSt
    tSsttttsSt
    tbsttttsbt
    TsTTTTTTsT
    sTTTTTTTTs
    dddddddddd''', CANVAS))
pack.put('top', art('''
    ThShhhhShT
    hhShhhhShh
    ttsttttstt
    ttsttttstt
    ttsddddstt
    ttsttttstt
    ttsttttstt
    ttsttttstt
    ttsttttstt
    TtsttttstT''', CANVAS))
pack.put('bottom', plain(10, 10, CANVAS['d']))
# A blanket rolled up under the flap's straps, and its ends.
pack.put('roll', art('''
    ShhhhS
    sTTTTs''', CANVAS))
pack.put('roll_top', art('''
    ShhhhS
    SttttS''', CANVAS))
pack.put('roll_end', art('''
    ht
    Td''', CANVAS))
PACK = [part(pack, [3, 0, 3], [13, 10, 13], north='front', south='back', east='side', west='side', up='top', down='bottom'),
        part(pack, [5, 10, 5], [11, 12, 7], north='roll', south='roll', east='roll_end', west='roll_end', up='roll_top', down='bottom'),
        part(pack, [4, 3, 2], [12, 7, 3], north='pocket', south='bottom', east=('side', 0, 4), west=('side', 0, 4), up=('front', 1, 0), down='bottom')]

# ---------------------------------------------------------------------------------------------------------------- the padlock
BRASS = {'H': '#cbb67d', 'g': '#a88e58', 'G': '#8f774a', 'r': '#6f5d3a', 'd': '#5b4c32', 'k': '#24221d'}
STEEL = {'h': '#b9c0ba', 'm': '#9aa19c', 'M': '#858c87', 'd': '#6f7772'}
lock = Sheet(HOME + 'lock')
lock.put('front', art('''
    HHHHHH
    HgrrGG
    grkkrG
    grkkrG
    GGrrGd
    dddddd''', BRASS))
lock.put('back', art('''
    HHHHHH
    HggggG
    gggggG
    gggggG
    GGGGGd
    dddddd''', BRASS))
lock.put('side', art('''
    HHH
    ggG
    ggG
    ggG
    GGd
    ddd''', BRASS))
lock.put('top', art('''
    HHHHHH
    gggggg
    gggggg''', BRASS))
lock.put('bar', art('''
    hhhhhhhhhhhhhhh
    mmmmmmmmmmmmmmm
    MMMMMMMMMMMMMMM''', STEEL))
lock.put('leg', art('''
    hm
    mM
    mM''', STEEL))


def padlock(x=0, y=0, z=0):
    """The lock's own boxes, its body hanging below the shackle; the keyhole is in the middle of the side toward the reader."""
    def at(lo, hi, **faces):
        return part(lock, [lo[0] + x, lo[1] + y, lo[2] + z], [hi[0] + x, hi[1] + y, hi[2] + z], **faces)
    out = [at([5.25, 3, 3], [10.75, 9, 6], north='front', south=('back', .25, 0), east='side', west='side', up=('top', .25, 0), down=('top', .25, 0))]
    out[0]['faces']['down']['uv'] = lock.uv(('back', .25, 3), 5.5, 3, False)
    for lo, hi in (([5.75, 9, 4], [7, 12, 5.25]), ([9, 9, 4], [10.25, 12, 5.25])):
        out.append(at(lo, hi, all_='leg'))
    for lo, hi in (([6.5, 12.75, 4], [9.5, 13.5, 5.25]), ([6, 12, 4], [7.5, 12.75, 5.25]), ([8.5, 12, 4], [10, 12.75, 5.25])):
        out.append(at(lo, hi, all_='bar'))
    return out


# The latch is on the near side of the wire, with its eye through the shackle.
LATCH = [part(lock, [.6, 10.25, 6], [15.4, 11.25, 8.55], all_='bar'), part(lock, [7.5, 10.25, 3.75], [8.5, 11.25, 6], all_='bar')]

# ---------------------------------------------------------------------------------------------------------------- the ridge lamp
# One case and one lens in rings, on all sides but the top, which has its vents; lit it is all amber, dark it is steel around black glass with a glint in it.
LAMP = {
    'front': '''
        hhhhhhhhhhhhhhhh
        hbBBBBOOOOBBBBbD
        hBBBOOLLLLOOBBBD
        hBBBOLGMMLLOBBBD
        hBBOLGMMMMLLOBBD
        hBBOLMMWWMMLOBBD
        hBBOLMMWWMMLOBBD
        hBBOLLMMMMLLOBBD
        hBBBOLLMMLLOBBBD
        hBBBOOLLLLOOBBBD
        hbBBBBOOOOBBBBbD
        DDDDDDDDDDDDDDDD''',
    'side': '''
        hhhhhhhhhh
        hbBBBBBBbD
        hBBOOOOBBD
        hBOLLLLOBD
        hOLGMMMLOD
        hOLMWWMLOD
        hOLMWWMLOD
        hOLMMMMLOD
        hBOLLLLOBD
        hBBOOOOBBD
        hbBBBBBBbD
        DDDDDDDDDD''',
    'top': '''
        hhhhhhhhhhhhhhhh
        hbBBBBBBBBBBBBbD
        hBBOOOOOOOOOOBBD
        hBBBBBBBBBBBBBBD
        hBBLLLLLLLLLLBBD
        hBBBBBBBBBBBBBBD
        hBBOOOOOOOOOOBBD
        hBBBBBBBBBBBBBBD
        hbBBBBBBBBBBBBbD
        DDDDDDDDDDDDDDDD''',
    'under': '''
        hhhhhhhhhhhhhhhh
        hbBBBBOOOOBBBBbD
        hBBBBOLLLLOBBBBD
        hBBBOLGMMMLOBBBD
        hBBBOLMWWMLOBBBD
        hBBBOLMWWMLOBBBD
        hBBBOLMMMMLOBBBD
        hBBBBOLLLLOBBBBD
        hbBBBBOOOOBBBBbD
        DDDDDDDDDDDDDDDD''',
}
LIT = {'h': '#8a7a4c', 'B': '#6b5e3b', 'D': '#4c4229', 'b': '#a8986a', 'O': '#c9a245', 'L': '#e9c866', 'M': '#f6e39a', 'G': '#f6e39a', 'W': '#fff6cf'}
DARK = {'h': '#b9c0ba', 'B': '#979e99', 'D': '#6f7772', 'b': '#666e69', 'O': '#79817c', 'L': '#454d4a', 'M': '#363d3b', 'G': '#8b9794', 'W': '#2b3130'}
LAMPS = {}
for name, ink in (('lamp', LIT), ('lamp_off', DARK)):
    LAMPS[name] = s = Sheet(HOME + name, 32)
    for key, rows in LAMP.items():
        s.put(key, art(rows, ink))

# ---------------------------------------------------------------------------------------------------------------- the markers
# Four gray boards nailed to a batten at either end, one of them split, moss low down where the rain sits; the number is of small enamel plates.
WOOD = {'l': '#938c7b', 'm': '#7d7666', 'n': '#6a6354', 'c': '#4d473c', 'd': '#3f3a31', 'k': '#2c2822', 'g': '#5b6b3c', 'G': '#6f8048'}
marker = Sheet(HOME + 'marker', 32)
marker.put('front', art('''
    llllllllllllllll
    mmkmmmmmnnnmmkmm
    mmmmmnnmmmmmmmmm
    dddddddddddddddd
    llllllllllllllll
    mmkmmnnnmmmmmkmm
    nnmmmmmccccmmmmn
    dddddddddddddddd
    llllllllllllllll
    mmkmmmmmmmmmmkmm
    mmmmnnnnmmmnnnmm
    dddddddddddddddd
    lGGlllllllllllll
    GgkgGmmmmnnmmkmm
    gggggggmmmmmmmnn
    dddddddddddddddd''', WOOD))
marker.put('side', art('''
    ll
    mn
    nm
    dd
    ll
    mm
    mn
    dd
    ll
    nm
    mm
    dd
    ll
    mn
    gm
    dd''', WOOD))
marker.put('top', art('''
    llllllllllllllll
    mmmnnmmmmmmnnnmm''', WOOD))
marker.put('foot', plain(16, 2, WOOD['d']))
marker.put('plate', plain(2, 2, '#ded8bd'))
marker.put('rim', plain(2, 2, '#8f8a77'))


def number(digit):
    """Seven rows of three, a plate for each mark, read from the north."""
    size, plates = 1.45, []
    for row, line in enumerate(GLYPHS[digit]):
        for col, mark in enumerate(line):
            if mark == '1':
                x, y = 5.5 + (2 - col) * size, 2.7 + (6 - row) * size
                plates.append(part(marker, [x, y, 13.8], [x + size * .88, y + size * .88, 13.88], 'rim', north='plate'))
    return plates


# ---------------------------------------------------------------------------------------------------------------- the tape
# Yellow and black by fours, a step to the row, so that the stripes wind around the band and run on into the next block's.
TAPE = {'Y': '#e6cb4e', 'y': '#d0b036', 'k': '#2b2b26', 'K': '#403f38'}


def band(rows, west=True):
    """One side of the band, `rows` naming for each row, from the top, how far around it lies; seen with the west on the left or on the right."""
    im = Image.new('RGBA', (16, len(rows)))
    for y, turn in enumerate(rows):
        for c in range(16):
            x = c if west else 15 - c
            ink = 'Yk' if y == 0 else 'yk'
            im.putpixel((c, y), art(ink[(x + turn) // 4 % 2], TAPE).getpixel((0, 0)))
    return im


tape = Sheet(HOME + 'tape')
tape.put('north', band((0, 1), west=False)); tape.put('under', band((3, 2))); tape.put('south', band((5, 4))); tape.put('over', band((7, 6)))
tape.put('end', art('''
    YY
    yy''', TAPE))
# The two ends that hang from the knots: a tail as wide as the tape, the stripes across it.
tape.put('tail', art('''
    YY
    yk
    kk
    ky
    yy''', TAPE))
tape.put('tail_edge', art('''
    Y
    y
    k
    k
    y''', TAPE))


def tail(lo, hi):
    return part(tape, lo, hi, north='tail_edge', south='tail_edge', east='tail', west='tail', up='tail_edge', down='tail_edge')


# ---------------------------------------------------------------------------------------------------------------- the tracks
# Heavy boots going uphill in the trail's red clay, the left foot and then the right, pressed in and wet, the clay pushed up behind each heel. The toes are at the
# top of the picture; the story lays the tracks facing south, down the hill (BorrascaStory.fit), so the picture is turned half around on the model.
CLAY = {'c': '#8b583c', 'C': '#96623f', 'o': '#7f4f36', 'D': '#5a3626', 'e': '#4a2c20', 'r': '#ab774f', 'p': '#a49c8c', 'q': '#746c5e'}
tracks = Sheet(HOME + 'tracks')
tracks.put('top', art('''
    cccCccccDDDccc
    cpqccoccDDDDcc
    cccccccceeeerc
    CcccccccDDDDrc
    cccoccccoDDccc
    ccccccCccDDrcc
    ccccccccceerCc
    ccDDDccccrrccc
    cDDDDccCcccccc
    ceeeerccccccoc
    cDDDDrcccccqpc
    cCDDocccoccccc
    coDDrccccccCcc
    cceercCccccccc''', CLAY))
tracks.put('edge', plain(14, 1, CLAY['o']))

# ---------------------------------------------------------------------------------------------------------------- the name patch
# Maroon cloth, a hem turned in around it and a cream running stitch.
CLOTH = {'h': '#874349', 'm': '#7a3a40', 'n': '#713439', 'd': '#5a282e', 's': '#d8c090'}
patch = Sheet(HOME + 'patch')
patch.put('top', art('''
    hhhhhhhhhhhhhh
    hsmssmssmssmsd
    hmnnnnnnnnnnmd
    hsnmmmmmmmmnsd
    hsnmmmmmmmmnsd
    hmnmmmmmmmmnmd
    hsnmmmmmmmmnsd
    hsnmmmmmmmmnsd
    hmnmmmmmmmmnmd
    hsnmmmmmmmmnsd
    hsnmmmmmmmmnsd
    hmnnnnnnnnnnmd
    hsmssmssmssmsd
    dddddddddddddd''', CLOTH))
patch.put('edge', plain(14, 1, CLOTH['d']))
SHEETS = [pack, lock, *LAMPS.values(), marker, tape, tracks, patch]


def files():
    m = {'pack': model(pack, PACK), 'lock': model(lock, padlock(0, -3, 2))}
    m['locked_fence'] = model(lock, [*wires(), *LATCH, *padlock()], particle=True, atlas=ATLAS)
    for name, s in LAMPS.items():
        m[name] = model(s, [part(s, [0, 2, 3], [16, 14, 13], north='front', south='front', east='side', west='side', up='top', down='under')])
    for name, digit in zip(('one', 'two', 'three', 'four'), '1234'):
        m['marker_' + name] = model(marker, [part(marker, [0, 0, 14], [16, 16, 16], north='front', south='front', east='side', west='side', up='top', down='foot'), *number(digit)])
    m['tape'] = model(tape, [part(tape, [0, 9, 7], [16, 11, 9], north='north', south='south', up='over', down='under', east='end', west='end'),
                             tail([1, 6, 7], [2, 10, 9]), tail([14, 8, 7], [15, 13, 9])])
    m['tracks'] = model(tracks, [part(tracks, [1, .01, 1], [15, .15, 15], 'edge', up='!top', down='top')])
    m['patch'] = model(patch, [part(patch, [1, 0, 1], [15, 1, 15], 'edge', up='top', down='top')])
    return {f'models/block/borrasca_trail_{name}.json': value for name, value in m.items()}


if __name__ == '__main__':
    finish(__doc__, 'borrasca_trail_props', {s.name: s.image() for s in SHEETS}, files(), "the props along Borrasca's trail", record=False)

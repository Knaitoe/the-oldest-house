#!/usr/bin/env python3
"""The oldest things a player carries, drawn again at the size of the game's own items (0.4.846, docs/TEXTURES_0_4_827.md has the rule).

Fifteen flat items: the blindfold of the clapping game, the cat's collar, the six essays dry and soaked, three smartphones, the scratch ticket,
the wrapped bundle that stands for both hands being full, the enamel plate and the walkie-talkie. They had been painted at 32 pixels with some
hundreds of colors, so that in a slot they lay beside the game's items like photographs. Now each is sixteen by sixteen, a few tones to a
material, with a dark outline of its own color.

And the keepsakes that have a model of their own: the first novels' things, the hotel's, the film set's camera and bulb, the diving helmet, the
two snow globes and the arm a reader can give at the cabin. Their boxes lie where they lay and are held as they were held; but each small face had
taken a whole picture of 16 to 512 pixels, so that its pixels came out two to twenty times finer than those of the block beside it. Here every face
has a patch of its own, exactly as large as the face: a pixel of the picture is a pixel of the model.

    python3 tools/draw_first_items.py            writes the pictures and the models
    python3 tools/draw_first_items.py '--check'  confirms the committed files
"""
from PIL import Image
from redrawn import FACES, NS, Sheet, art, finish, flat, in_slot, part
from draw_cold_room_art import shade

HOME = 'item/first_items/'
PICTURES, DATA = {}, {}


# ------------------------------------------------------------------------------------------------ strokes
def drawn(rows, ink):
    """As redrawn.art(), and a small patch may stand on one line, its rows parted by '/'; an ink may be see-through: (color, strength)."""
    rows = rows.replace('/', '\n'); im = art(rows, {k: v[0] if isinstance(v, tuple) else v for k, v in ink.items()})
    for y, r in enumerate(r.strip() for r in rows.strip().split('\n')):
        for x, c in enumerate(r):
            if isinstance(ink.get(c), tuple):
                im.putpixel((x, y), (*im.getpixel((x, y))[:3], ink[c][1]))
    return im


def lit(im, top=0, left=0, right=0, foot=0):
    """The outermost row or column of each side, lighter or darker by so much."""
    w, h = im.size
    for y in range(h):
        for x in range(w):
            k = top if y == 0 and top else foot if y == h - 1 and foot else left if x == 0 and left else right if x == w - 1 and right else 0
            if k:
                im.putpixel((x, y), shade(im.getpixel((x, y)), k))
    return im


def mirrored(im):
    return im.transpose(Image.Transpose.FLIP_LEFT_RIGHT)


class Thing:
    """The sheets of one thing. box() is one box of a model, each face named by its patch; model() hands a model over, with the way it is held."""
    def __init__(self, name, size=32, **more):
        self.on, self.sheets = {}, {'s': Sheet(name, size), **{t: Sheet(*v) for t, v in more.items()}}

    def put(self, key, im, on='s'):
        self.sheets[on].put(key, im); self.on[key] = on
        return im

    def draw(self, ink, on='s', **patches):
        for key, rows in patches.items():
            self.put(key, drawn(rows, ink), on)

    def box(self, lo, hi, all_=None, **faces):
        laid = {}
        for f in FACES:
            spec = faces.get(f, all_)
            if spec is not None:
                tag = self.on[(spec[0] if isinstance(spec, tuple) else spec).lstrip('!')]
                laid[f] = {**part(self.sheets[tag], lo, hi, only=[f], **{f: spec})['faces'][f], 'texture': '#' + tag}
        return {'from': list(lo), 'to': list(hi), 'faces': laid}

    def model(self, item, boxes, display, particle='s', **other):
        used = {f['texture'][1:] for e in boxes for f in e['faces'].values()}; display = {**display, 'gui': in_slot(boxes, display['gui'])}
        textures = {t: NS + s.name for t, s in self.sheets.items() if t in used}
        DATA[f'models/item/{item}.json'] = {'textures': {**textures, 'particle': textures.get(particle, particle)}, 'elements': boxes, 'display': display, **other}
        PICTURES.update({s.name: s.image() for s in self.sheets.values()})


def held(turn, scale, move=(0, 0, 0)):
    return {'rotation': list(turn), 'translation': list(move), 'scale': [scale] * 3}


# ------------------------------------------------------------------------------------------------ flat items
FLAT = {}


def flat_item(name, ink, rows):
    FLAT[name] = art(rows, ink); assert FLAT[name].size == (16, 16), name


# A band of black cloth tied into a ring, seen from a little above: its front hangs in folds, the knot and one of its ends are at the right.
flat_item('blindfold', {'o': '#121118', 'd': '#24232d', 'm': '#363542', 'l': '#4e4c5d', 'h': '#6d6a7d'}, '''
    ................
    ................
    ................
    ...ooooooo......
    .oodddddddoo....
    oddo.....oddooo.
    olo.......olohlo
    ohloo...oolhomlo
    ollhhooohhllooo.
    omllllhhlllmolo.
    .ommmllllmmoolmo
    ..ooddmmddoo.omo
    ....oooooo..olmo
    ............omo.
    .............o..
    ................''')

# A cat's red collar seen the same way: a small brass bell hangs from the middle of its front, the buckle is beside it.
flat_item('cat_collar', {'o': '#44101a', 'd': '#741a26', 'm': '#a82632', 'r': '#c93a3f', 'h': '#e5675c', 'g': '#dca433', 'G': '#a06d1e', 'y': '#fbe48c', 'k': '#5a3a10'}, '''
    ................
    ................
    ....oooooooo....
    ..oommmmmmmmoo..
    .omddoooooodmmo.
    .oro........omo.
    .ohroo....oorro.
    .ohrrhoooohrkkk.
    ..orrrhhhhrkygk.
    ..omrrrrrrrkgGk.
    ...oommkkmmmkko.
    .....okyGkooo...
    .....kyggGk.....
    .....kgkkGk.....
    ......kkkk......
    ................''')

# The essays: one, two or three sheets lie one behind the other, and the mark at the head of the first is red, blue or orange.
ONE = '''
    ................
    ...ooooooooo....
    ...ohhhhhhhpo...
    ...ohMMhiihpo...
    ...ohMMhpppso...
    ...ohppppppso...
    ...ohiiipiipo...
    ...ohpppppppo...
    ...ohiipiiipo...
    ...ohpppppppo...
    ...ohiiiipipo...
    ...ohppppppso...
    ...ohiiippseo...
    ...opppppseoo...
    ...oooooooo.....
    ................'''
TWO = '''
    ................
    ....ooooooooo...
    ....ohhhhhhhpo..
    ..ooooooooohpo..
    ..ohhhhhhhpopo..
    ..ohMMhiihposo..
    ..ohMMhpppsopo..
    ..ohppppppsopo..
    ..ohiiipiiposo..
    ..ohpppppppopo..
    ..ohiipiiipopo..
    ..ohpppppppoo...
    ..ohiiiippso....
    ..opppppseoo....
    ..oooooooo......
    ................'''
THREE = '''
    .....ooooooooo..
    .....ohhhhhhhpo.
    ...ooooooooohpo.
    ...ohhhhhhhpopo.
    .ooooooooohposo.
    .ohhhhhhhpopopo.
    .ohMMhiihposopo.
    .ohMMhpppsopoo..
    .ohppppppsopo...
    .ohiiipiiposo...
    .ohpppppppopo...
    .ohiipiiipoo....
    .ohppppppso.....
    .oppppppseo.....
    .ooooooooo......
    ................'''
# Out of the water: gray, the lower half dark with it, the ink of the mark running, drops at the foot.
ONE_WET = '''
    ................
    ...ooooooooo....
    ...ohhhhhhhpo...
    ...ohMMhjjhpo...
    ...ohMMhpppso...
    ...ohNpppppso...
    ...opjjpijpo....
    ...oppppjppso...
    ...opjjpjijpo...
    ...oppspppsso...
    ...osjjsjsseo...
    ...ossessssso...
    ...oeeseeseo....
    ...ooeewoeoo....
    .....oow.ow.....
    ......W...w.....'''
TWO_WET = '''
    ................
    ....ooooooooo...
    ....ohhhhhhhpo..
    ..ooooooooohpo..
    ..ohhhhhhhpopo..
    ..ohMMhjjhposo..
    ..ohMMhpppsopo..
    ..ohNpppppsoso..
    ..opjjpijposo...
    ..oppppjppsoeo..
    ..opjjpjijpoeo..
    ..osppsppsseoo..
    ..osjssjsseow...
    ..oeesseeeo.W...
    ..ooewoeoo......
    ....W.ow........'''
THREE_WET = '''
    .....ooooooooo..
    .....ohhhhhhhpo.
    ...ooooooooohpo.
    ...ohhhhhhhposo.
    .ooooooooohpopo.
    .ohhhhhhhpososo.
    .ohMMhjjhpopoeo.
    .ohMMhpppsosoeo.
    .ohNpppppsoseoo.
    .opjjpijpoeow...
    .oppppjppsoeo...
    .osjjsjsseooW...
    .osessssseo.....
    .oeewseeeo......
    ..ooWoewo.......
    .....o.W........'''
DRY = {'o': '#6b4a2a', 'p': '#ecd9ae', 'h': '#f8ebc9', 's': '#d3b683', 'e': '#b48f5a', 'i': '#6d5742'}
WET = {'o': '#3b4450', 'p': '#c3c9cb', 'h': '#dde2e2', 's': '#9da9b0', 'e': '#74879a', 'i': '#7c8790', 'j': '#97a1a8', 'w': '#5c86b4', 'W': '#8fbde0'}
for number, dry, wet, mark, faded, run in (('one', ONE, ONE_WET, '#b8302c', '#b04a4c', '#c58a8a'), ('two', TWO, TWO_WET, '#2f5aa0', '#3f64a4', '#8499be'),
                                           ('three', THREE, THREE_WET, '#d3701f', '#b97a2e', '#c4a57c')):
    flat_item('dried_essay_' + number, {**DRY, 'M': mark}, dry)
    flat_item('waterlogged_essay_' + number, {**WET, 'M': faded, 'N': run}, wet)

# Three smartphones. The black one: dark glass with a glint in its upper corner.
flat_item('phone', {'o': '#0b0b0f', 'e': '#50525d', 'G': '#1a1b22', 'W': '#757b8b', 'w': '#454a57', 'k': '#121217', 'b': '#33353e'}, '''
    ................
    .....oooooo.....
    ....oeeeeeeo....
    ....oebkkbbo....
    ....oWwwGGGo....
    ....owwGGGGo....
    ....owGGGGGo....
    ....oGGGGGGo....
    ....oGGGGGGo....
    ....oGGGGGGo....
    ....oGGGGGGo....
    ....oGGGGGGo....
    ....oebeebbo....
    ....obbbbbbo....
    .....oooooo.....
    ................''')

# The old man's: worn gold all round, the glass broken from the corner it fell on.
flat_item('harrigans_phone', {'Y': '#b9862f', 'y': '#f0cd7c', 'k': '#6e4c1c', 'G': '#17181f', 'c': '#7f8996', 'C': '#dbe2e9'}, '''
    ................
    .....yYYYYk.....
    ....yGGGGGGY....
    ....YGGGGGcY....
    ....YGGGGcGk....
    ....yGGGGcGY....
    ....YGGGcGGY....
    ....YGGGcGGk....
    ....kcGcGGGY....
    ....YcGcGGck....
    ....YCcGccGY....
    ....YCCcGGGY....
    ....kCCCccGY....
    ....YYYkYYYk....
    .....kYYYkk.....
    ................''')

# The one from the lake: dark blue glass, a frame that is pale and wet where the light falls, drops on it and one falling. It stands upright in the
# middle of its picture, and client/LakePhoneClient.java lays it on its side from there when it is raised to the eye.
flat_item('lake_phone', {'L': '#c6d4e0', 'M': '#9fb2c4', 'l': '#7f96ab', 'E': '#2f3d55', 'b': '#3b69b4', 'v': '#2c4f8c', 'n': '#142142', 'w': '#6ea3d6', 'W': '#d9effc'}, '''
    ................
    .....LLLLMM.....
    ....LnnnnnnE....
    ....LnnvvbnE....
    ....LnvvbnnE....
    ....MvvbnnnE....
    ....MvbnnWnE....
    ....MbnnnwnE....
    ....MnnnnnnE....
    ....lnWnnnnE....
    ....lnwnnnnE....
    ....lnnnnWnE....
    ....lnnnnwnE....
    ....lnnnnnnE....
    .....EEEEEE.....
    .......w........''')

# The silver of the panel is rubbed away in the middle, and there is a cherry under it.
flat_item('scratch_ticket', {'o': '#4e1218', 'R': '#e25a4e', 'r': '#c42f33', 'd': '#8e2028', 'C': '#fbf0d2', 'c': '#ecdcb4', 'e': '#cbb588', 'W': '#c9ced4', 'S': '#a3a9b1', 's': '#7c828b',
                             'g': '#4f8a3c'}, '''
    ................
    ..oooooooooooo..
    ..oRrrrrrrrrdo..
    ..orCCCCrCCCdo..
    ..orrrrrrrrrdo..
    ..occcccccccco..
    ..ocWWWWWWWSeo..
    ..ocWCCCCSWSeo..
    ..ocWWCrgCCSeo..
    ..ocWCrrCCSSeo..
    ..ocWCCCCCWSeo..
    ..ocssssssSseo..
    ..occcccccceeo..
    ..orrrrrrrrddo..
    ..oooooooooooo..
    ................''')

# ShallowsBurdenItem: the grip on what is carried to the water, which takes both hands. Gray blankets in folds, two cords round them.
flat_item('shallows_burden', {'o': '#34333a', 'd': '#6e6c74', 'm': '#97959b', 'l': '#bdbbbd', 'h': '#dcdad6', 'k': '#4b3a2c', 'K': '#7a5d40'}, '''
    ................
    ................
    ................
    ....ooooooooo...
    ..oohkhhhhkhhoo.
    .ohhkhhhhkhhhhlo
    ohhkhhhhkhhhhllo
    olkKllllkKllllmo
    ommkmmmmmkmmmmdo
    olldkllldkllldmo
    oddmkdddmkdddmdo
    .olldklllkkllmo.
    ..ooookoooookoo.
    ......kk....k...
    ................
    ................''')

flat_item('trailer_plate', {'b': '#4c76bd', 'B': '#33549a', 'c': '#eadfc2', 'C': '#d3c5a0', 'h': '#fbf5e2', 's': '#c0b08a', 'k': '#2a2c38'}, '''
    ................
    ................
    ................
    .....bbbbbb.....
    ...bbhhhhhhbb...
    ..bhhhhhhcccbB..
    .bhhhcssssccccB.
    .bhhcsccccsccCB.
    .bhcsccccccscCB.
    .bhcsccccccscCB.
    .kccchcccchccCB.
    ..BcCchhhhcCCB..
    ...BBCCCCCCBk...
    .....BBBBBB.....
    ................
    ................''')

flat_item('walkie_talkie', {'o': '#1b1d12', 'n': '#33371f', 'k': '#2b2e1f', 'e': '#4a4f3a', 'h': '#8b9260', 'l': '#747b4c', 'm': '#5a613a', 'd': '#42482a', 'g': '#242817', 'b': '#a9a67c',
                            'W': '#ffc46a', 'w': '#b85a18', 'y': '#ee8d2c'}, '''
    ..........oo....
    ..........eo....
    ..........eo....
    ..........eo....
    .....kk...eo....
    ....okkoooeoo...
    ....ohhhhhhmo...
    ....ohWymmmdo...
    ....olywmmmdo...
    ...nolgmgmgdo...
    ...nolmgmgmdo...
    ...nolgmgmgdo...
    ....olmmmmmdo...
    ....olbbbbmdo...
    ....omddddddo...
    .....ooooooo....''')

for name, picture in FLAT.items():
    PICTURES['item/' + name] = picture
    if name != 'phone':  # tools/draw_age_art.py writes the phone's model: it has the handset in it.
        DATA[f'models/item/{name}.json'] = {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'{NS}item/{name}'}}
DATA['models/item/blindfold.json']['display'] = {'head': {'scale': [0, 0, 0]}}  # client/BlindfoldWornLayer.java draws the cloth on the head.


# ------------------------------------------------------------------------------------------------ the first novels' keepsakes
LITERARY = {'gui': held((25, -35, 0), .9), 'ground': {'translation': [0, 2, 0], 'scale': [.5, .5, .5]}, 'thirdperson_righthand': held((0, 0, 0), .65, (0, 2, 0)),
            'firstperson_righthand': held((0, -45, 15), .75, (0, 2, 0))}
CLASSIC = {'gui': held((30, 225, 0), .95), 'ground': held((0, 0, 0), .45, (0, 2, 0)), 'fixed': {'rotation': [0, 180, 0], 'scale': [.75, .75, .75]},
           'firstperson_righthand': held((0, 30, 0), .65, (0, 2, 0)), 'thirdperson_righthand': held((75, 45, 0), .65, (0, 1, 0))}
WOOD = {'L': '#7c5135', 'l': '#6a432c', 'w': '#573522', 'd': '#422819', 'k': '#2b1910'}
BRASS = {'Y': '#e8cc88', 'L': '#d2b36b', 'b': '#a98646', 'd': '#765a2c', 'k': '#4d3a1c'}
IRON = {'L': '#7b8285', 'l': '#5c6265', 'i': '#45494b', 'd': '#323536', 'k': '#1f2122'}
PAPER = {'P': '#efe6cd', 'p': '#dad0b1', 'q': '#bfb38f', 't': '#6b5a44'}


def folio():
    """The pages she kept: sheets of the yellow paper, written on and bound along one side, the loose edge of them curling up."""
    t = Thing('item/wallpaper_folio'); ink = {'h': '#e0ca82', 'y': '#c7ae5e', 'd': '#a8914a', 'D': '#836d37', 'i': '#5d4727', 'k': '#4a3420', 'b': '#6b5033'}
    t.draw(ink, page='hhhhhhhy/yiiiiyyy/yyyyyyyy/yiiyiiiy/yyyyyyyy/yiiiiiyy/yyyyyyyy/yiyiiiyy/yyyyyyyy/yiiiyiiy/yyyyyyyy/yiiyyyyd', edge='hyyhyyyhyyyd', end='hy/yd/Dd',
           curl='hh/yD/Dy/yy/yD/Dy/yy/yD/Dy/yy/yD/dd', curl_side='hyhyyhyyhyyd/yDyyDyyDyyDd',  # the pattern of the wallpaper, where its back turns up
           binding='kb/kd/kb/kb/kb/kd/kb/kb/kb/kd/kb/kb', spine='kbbkbbkbbkbb/kbbkbbkbbkbb/kbbkbbkbbkbb')
    t.put('under', flat(12, 12, ink['d'], 84601, 2))
    t.model('wallpaper_folio', [
        t.box((2, 3, 2), (14, 4, 14), 'edge', up='under', down='under'), t.box((2, 4, 2), (4, 5, 14), 'edge', north='end', south='end', up='binding', down='binding'),
        t.box((4, 4, 2), (12, 4.5, 14), 'edge', up='page', down='under'), t.box((11, 4.5, 2), (13, 5.5, 14), 'edge', north='end', south='end', up='curl', down='curl'),
        t.box((12, 5.5, 2), (14, 7, 14), 'curl_side', north='end', south='end', up='curl', down='curl'),
        t.box((1, 2.5, 2), (2, 5, 14), 'spine', north='end', south='end', up='binding', down='binding')], CLASSIC, ambientocclusion=True)


def planchette():
    """An empty sitting: the heart-shaped board on three brass feet, the round window near its point."""
    t = Thing('item/seance_planchette'); ink = {'L': '#8a5a3c', 'l': '#6d422b', 'w': '#54301f', 'd': '#3d2216', 'Y': '#e8cc88', 'b': '#bc9a58', 'B': '#8a6b34', 'g': '#1c2326', 'G': '#8fb0ae'}
    t.draw(ink, edge='lwlwwlwlww/dddddddddd', foot='Lw/bB', foot_end='bB/BB', board='''
        LLLLLLLLLL
        Lwwlwwwwwd
        Lwlwwwwlwd
        Llwwwlwwwd
        Lwwwwwwlwd
        dlwYYYbwld
        ..YbGgBd..
        ..YbggBd..
        ..lbBBwd..
        ...Llwd...
        ...dddd...''')
    t.put('under', flat(10, 11, ink['d'], 84611, 2))
    boxes = [t.box((3, 4, 3), (13, 5.5, 9), 'edge', up='board', down='under'), t.box((5, 4, 9), (11, 5.5, 12), 'edge', up=('board', 2, 6), down='under'),
             t.box((6, 4, 12), (10, 5.5, 14), 'edge', up=('board', 3, 9), down='under')]
    t.model('seance_planchette', boxes + [t.box((x, 2, z), (x + 2, 4, z + 2), 'foot', up='foot_end', down='foot_end') for x, z in ((3, 4), (11, 4), (7, 11))], CLASSIC, ambientocclusion=True)


def cylinders():
    """Three rolls of brown wax between brass plates. One, two or three strips of paper around the wax tell them apart, and as many dots on the label."""
    t = Thing(HOME + 'wax_cylinder'); wax = {**PAPER, 'L': '#a06c42', 'l': '#835231', 'w': '#6d4326', 'd': '#52301a'}
    t.draw(BRASS, plate='kdbbbbdk/dLLLLLbd/bLbbbbdb/bLbkkbdb/bLbkkbdb/bLbbbbdb/dbddddbd/kdbbbbdk', rim='dYLbbbdk'); t.draw(wax, label='PPPPPp/pppppp/qqqqqq'); t.put('end', flat(6, 6, wax['w'], 84621, 2))
    for name, strips, count in (('one', (4,), 'PPtPPp'), ('two', (3, 5), 'PtPtPp'), ('three', (2, 4, 6), 'tPtPtp')):
        t.draw(wax, **{'wax_' + name: '/'.join('pPPppq' if y in strips else ('lLlwwd', 'wlwwdd')[y % 2] for y in range(9)), 'label_' + name: f'PPPPPp/{count}/pppppq'})
    for name in ('one', 'two', 'three'):
        t.model('wax_cylinder_' + name, [
            t.box((4, 0, 4), (12, 1, 12), 'rim', up='plate', down='plate'), t.box((5, 1, 5), (11, 10, 11), 'wax_' + name, up='end', down='end'),
            t.box((4, 10, 4), (12, 11, 12), 'rim', up='plate', down='plate'), t.box((5, 4, 4.8), (11, 7, 5), 'label', north='label_' + name)], LITERARY)


def photograph():
    """Four people before a gray cloth, in a wooden frame. It shows its picture on either side, for a slot of the inventory shows the back of it."""
    t = Thing(HOME + 'literary_photograph', 48)
    ink = {'e': WOOD['k'], 'g': '#887a5f', 'G': '#9c8d70', 'h': '#33291f', 'H': '#6b4d35', 'n': '#e6cda8', 'N': '#bfa27d', 'k': '#372e25', 'K': '#4a3e33', 'w': '#e6dec8', 'm': '#94705c', 'M': '#775a4a',
           'c': '#c9bb9c', 'C': '#a3936f', 'b': '#5d6660'}
    t.draw(ink, picture='''
        eeeeeeeeeeeeee
        egggGGGGGGggge
        eggGGGGGGGGGge
        eggkkGGGGhhGge
        egGnNGGGhnNhge
        egGnNGGGhnNhge
        egKkwkGGGmMGGe
        eKkkwkHHmmMMGe
        eKkkkknNmmMHHe
        eKkkkkwwmmMnNe
        eKkkkkwcmmMbbe
        eKKkkkccmmMbbe
        eKKKkkcCmmMbbe
        eeeeeeeeeeeeee''', thin='e' * 14, thin_up='/'.join('e' * 14))
    frame = lit(flat(16, 16, WOOD['w'], 84631, 3), 26, 14, -16, -22); frame.paste(t.sheets['s'].pictures['picture'], (1, 1)); t.put('framed', frame)
    t.put('rail', lit(flat(16, 3, WOOD['l'], 84632, 3), top=12, foot=-14)); t.put('stile', lit(flat(3, 16, WOOD['w'], 84633, 3), left=12, right=-14))
    t.model('literary_photograph', [t.box((0, 0, 13), (16, 16, 16), 'framed', east='stile', west='stile', up='rail', down='rail'),
                                    t.box((1, 1, 12.8), (15, 15, 13), 'picture', south=None, east='thin_up', west='thin_up', up='thin', down='thin')], LITERARY)


def knife():
    """The father's knife: a wooden grip with brass pins, a brass guard, the blade ground bright along one edge."""
    t = Thing(HOME + 'father_knife', 32); steel = {'W': '#f2f6f6', 'L': '#c4ccce', 'l': '#a3acaf', 'i': '#838b8f', 'd': '#626a6e'}
    t.draw({**WOOD, 'b': BRASS['L']}, grip='lw/bw/ld/wd/bw/ld/dk', butt='wd/dk'); t.draw(BRASS, guard='YLbbbd', guard_top='YLLLLb/Lbbbbd/Lbbbbd/bddddk', guard_end='Lbbd')
    t.draw(steel, blade='ilW/ilW/ilW/ilW/ilW/ilW/ilW', ground='WL/WL/WL/WL/WL/WL/Ll', back='id/id/id/id/id/id/id', top='iiL/ddl', tip='W/W', tip_side='WL/WL')
    t.put('blade_rear', mirrored(t.sheets['s'].pictures['blade']))
    t.model('father_knife', [
        t.box((7, 0, 7), (9, 7, 9), 'grip', up='butt', down='butt'), t.box((5, 7, 6), (11, 8, 10), 'guard', east='guard_end', west='guard_end', up='guard_top', down='guard_top'),
        t.box((7, 8, 7), (10, 15, 9), None, south='blade', north='blade_rear', east='ground', west='back', up='top', down='top'),
        t.box((8, 15, 7), (9, 17, 9), 'tip', east='tip_side', west='tip_side')], LITERARY)


def meal():
    """Three strips of roasted meat on a folded hide."""
    t = Thing(HOME + 'father_meal', m=('item/father_meat0491', 16)); hide = {'L': '#87654a', 'l': '#755540', 'h': '#654732', 'd': '#4f3626', 'k': '#38261a'}
    meat = {'L': '#c98a63', 'p': '#ad5d45', 'r': '#914a28', 'b': '#7b3215', 'k': '#4d2110'}
    t.put('floor', lit(flat(12, 12, hide['h'], 84641, 3), 12, 8, -12, -14)); t.draw(hide, edge='llhlhhlhhhhd/hdhhdhhdhhdk/kdkkdkkkdkkk', fold='Ll/lh/Ll/Ll/lh/Ll/Ll/lh/Ll/Ll/lh/Ll', fold_end='Ll/ld/dk')
    t.draw(meat, 'm', strip='prb/Lpr/bbk/rpb/rLp/kbb/prb/rpr/bbk', strip_b='rpr/kbb/pLr/rpb/bkb/Lpr/rpb/bbk/rrb', flank='rprrbrprb/brrbkrrbb/kbbkkbbkk', cut='pLr/rpb/bkk')
    boxes = [t.box((2, 1, 2), (14, 2.5, 14), 'edge', up='floor', down='floor')]
    boxes += [t.box((x, 2.5, 2), (x + 2, top, 14), 'edge', north='fold_end', south='fold_end', up='fold', down='fold') for x, top in ((2, 5), (12, 4.5))]
    boxes += [t.box(lo, hi, 'flank', north='cut', south='cut', up=top, down='strip')
              for lo, hi, top in (((4, 2.5, 3), (6.5, 5, 12), 'strip'), ((7, 2.5, 4), (9.5, 5.5, 13), 'strip_b'), ((10, 2.5, 4), (12, 4.5, 11), ('strip', 0, 1)))]
    t.model('father_meal', boxes, LITERARY, 'm')


def tooth():
    """An elk's eyetooth, root up: one piece of ivory over all four boxes, lit down its left, stained brown toward the end that wore."""
    t = Thing(HOME + 'elk_tooth'); ink = {'H': '#fffbe6', 'i': '#f5ebcd', 'c': '#dccb9d', 's': '#b7a272', 'b': '#bd8f50', 'B': '#946636', 'd': '#6e4c28'}
    front = drawn('..Hi../..ic../.Hiic./.Hiic./.Hiic./.Hiic./.Hiic./HHiiic/HHiiic/HHiiic/Hiiiic/iiiicc/iicbbs/.cbbB./.bBBd.', ink)
    side = drawn('ic/ic/ic/ic/ic/ic/ic/ic/ic/ic/ic/cs/cb/bB/Bd', ink)
    for key, x, y, w, h in (('tip', 2, 0, 2, 2), ('root', 1, 2, 4, 5), ('crown', 0, 7, 6, 6), ('foot', 1, 13, 4, 2)):
        t.put(key, front.crop((x, y, x + w, y + h))); t.put(key + '_side', side.crop((0, y, 2, y + h)))
    t.draw(ink, top='HHiiic/Hiiicc', under='cbbbBB/bbBBBd')
    t.model('elk_tooth', [t.box(lo, hi, key, east=key + '_side', west=key + '_side', up='under' if key == 'foot' else 'top', down='under' if key in ('foot', 'crown') else 'top')
                          for key, lo, hi in (('foot', (6, 1, 7), (10, 3, 9)), ('crown', (5, 3, 7), (11, 9, 9)), ('root', (6, 9, 7), (10, 14, 9)), ('tip', (7, 14, 7), (9, 16, 9)))], LITERARY)


def film():
    """A black cassette: a paper label with a red line on its lid, the two windows with the reels under it, another label along the back."""
    t = Thing(HOME + 'family_film', 48); ink = {**IRON, **PAPER, 'r': '#a8443a', 'b': BRASS['b'], 'B': BRASS['L'], 'D': BRASS['d'], 'n': '#131415'}
    t.draw(ink, lid='''
        llllllllllll
        lPPPPPPPPPpd
        lrrrrrrrrrrd
        lPtttPttPPpd
        lPpppppppppd
        liiiiiiiiiid
        linnniinnnid
        lnbBnnnbBnnd
        linnniinnnid
        dddddddddddd''', spine='llllllllllll/iiiiiiiiiiid/iPPPPPPPPpid/iptttpttppid/iiiiiiiiiiid/dddddddddddd', reel='DBBD/BnBb/BBnb/DbbD', reel_side='BbbD', reel_up='B/b/b/D',
           label='PttP/pppq', sliver='PPPP', sliver_up='P/p')
    t.put('end', lit(flat(10, 6, IRON['i'], 84651, 2), 24, 0, -12, -16)); t.put('front', lit(flat(12, 6, IRON['i'], 84653, 2), 24, 14, -12, -16)); t.put('under', flat(12, 10, IRON['d'], 84652, 2))
    boxes = [t.box((2, 5, 3), (14, 11, 13), 'end', north='front', south='spine', up='lid', down='under')]
    boxes += [t.box((x, 6, 2), (x + 4, 10, 3), 'reel_up', north='reel', south=None, up='reel_side', down='reel_side') for x in (3, 9)]
    t.model('family_film', boxes + [t.box((6, 7, 1.8), (10, 9, 2), 'sliver_up', north='label', south='label', up='sliver', down='sliver')], LITERARY)


def stew():
    """An iron pot on its board, full to the rim: brown gravy, carrots, potatoes, a few peas."""
    t = Thing(HOME + 'family_stew'); ink = {'g': '#6b3a1e', 'G': '#7f4826', 'd': '#522a15', 'o': '#d9822f', 'O': '#b5621f', 'p': '#dcc07a', 'P': '#b99a58', 'e': '#7f9147'}
    t.draw(ink, stew='GggggGgg/gppGoogd/gpPgoOgg/ggggggpp/googegpP/goOgggeg/gggppggg/dggpPggd', gravy='GggGgggd')
    t.draw(IRON, rim='/'.join(['LLLLLLLLLl'] + ['Lddddddddl'] * 8 + ['llllllllli']), pot='LLLlllllli/iiiiiiiiid/dddddddddk'); t.draw(WOOD, board='LLwlLwwl/wddwwddk')
    t.put('board_top', flat(8, 8, WOOD['l'], 84661, 3)); t.put('under', flat(10, 10, IRON['d'], 84662, 2))
    t.model('family_stew', [t.box((4, 0, 4), (12, 2, 12), 'board', up='board_top', down='board_top'), t.box((3, 2, 3), (13, 5, 13), 'pot', up='rim', down='under'),
                            t.box((4, 5, 4), (12, 6, 12), 'gravy', up='stew', down='stew')], LITERARY)


def key(item, bars, front, ink, display, **other):
    """A key two pixels thick, cut out of one drawing of its front: light along the top and the left of each bar, dark below and on the right."""
    t = Thing(HOME + item); front = drawn(front, ink); w = front.width; x0, y1 = min(b[0] for b in bars), max(b[3] for b in bars); boxes = []
    t.put('front', front); t.put('rear', mirrored(front))
    for n, (a, b, c, d) in enumerate(bars):
        t.draw(ink, **{f'left{n}': '/'.join(['Lb'] * (d - b - 1) + ['bd']), f'right{n}': '/'.join(['bd'] * (d - b - 1) + ['dk']), f'top{n}': 'L' * (c - a) + '/' + 'b' * (c - a)})
    for n, (a, b, c, d) in enumerate(bars):
        boxes.append(t.box((a, b, 7), (c, d, 9), f'top{n}', south=('front', a - x0, y1 - d), north=('rear', w - (c - x0), y1 - d), west=f'left{n}', east=f'right{n}'))
    t.model(item, boxes, display, **other)


def wheel_house_key():
    key('wheel_house_key', ((4, 10, 6, 16), (10, 10, 12, 16), (6, 14, 10, 16), (6, 10, 10, 12), (7, 2, 9, 10), (9, 2, 12, 4)), '''
        LYYLLLLb
        YLbbbbbd
        Lb....Ld
        Lb....bd
        LbLLLLbd
        bddLdddk
        ...Ld...
        ...Lb...
        ...bd...
        ...Lb...
        ...Lb...
        ...Lb...
        ...LbLLb
        ...bdbdk''', BRASS, LITERARY)


# ------------------------------------------------------------------------------------------------ the hotel's
HOTEL = {'gui': held((28, -35, 0), .85), 'ground': {'translation': [0, 2, 0], 'scale': [.5, .5, .5]}, 'thirdperson_righthand': held((0, 0, 0), .6, (0, 2, 0)),
         'firstperson_righthand': held((0, -45, 15), .7, (0, 2, 0))}
GILT = {'Y': '#fbe5a4', 'L': '#ecc878', 'b': '#c79c47', 'd': '#80602a', 'k': '#5a421b'}


def hotel_master_key():
    key('hotel_master_key', ((5, 5, 7, 15), (9, 5, 11, 15), (7, 13, 9, 15), (7, 5, 9, 7), (7, 1, 9, 5), (9, 1, 12, 3)), '''
        LYYLLb.
        YLbbbd.
        Lb..Ld.
        Lb..bd.
        Lb..Ld.
        Lb..bd.
        Lb..Ld.
        Lb..bd.
        LbLLbd.
        bdLddk.
        ..Ld...
        ..bd...
        ..LbLLb
        ..bdbdk''', GILT, HOTEL, ambientocclusion=True)


def hotel_drink():
    """A gilt-rimmed glass on a brass coaster, two thirds full of something amber, with ice in it."""
    t = Thing(HOME + 'hotel_drink'); ink = {**GILT, 'W': '#f4faf8', 'w': '#d5e2e0', 'g': '#b3c6c6', 'G': '#8fa6a8', 'a': '#c9722b', 'A': '#e39a45', 'o': '#a5511d', 'O': '#7c3a14', 'i': '#efd9b0', 'I': '#dcae72'}
    t.draw(ink, glass='WwwwwG/WwwggG/WwwggG/wAAAAg/wAiiao/waiIao/wAaaaO/waaaoO/waaooO/wWwggG', mouth='YLLLLb/LAAaab/LAiiab/LaiIab/Laaaod/bbbddd', band='YLLbbd',
           tray='/'.join(['YLLLLLLb'] + ['Lbbbbbbd'] * 6 + ['bddddddk']), tray_side='LLbbbbdd')
    t.model('hotel_drink', [
        t.box((4, 1, 4), (12, 2, 12), 'tray_side', up='tray', down='tray'), t.box((5, 2, 5), (11, 12, 11), 'glass', up='mouth', down='mouth'),
        t.box((6, 3, 6), (10, 11, 10), ('glass', 1, 1), up=('mouth', 1, 1), down=('mouth', 1, 1)), t.box((5, 12, 5), (11, 13, 11), 'band', up='mouth', down='mouth')], HOTEL, ambientocclusion=True)


def hotel_photograph():
    """Closing night: the chandelier, a row standing, two sitting on the floor and a place left between them. The print too shows its picture on either side."""
    t = Thing(HOME + 'hotel_photograph', 48)
    ink = {'P': '#efe5ca', 'p': '#ded3b6', 'q': '#bfb294', 't': '#b4a98b', 'T': '#928870', 'd': '#6d644f', 'w': '#fff8e0', 'y': '#e6cf94', 'h': '#33291f', 'H': '#7a5f3c', 'n': '#e6cda2', 'k': '#2a241e',
           'c': '#efe5c8', 's': '#c2b08a', 'f': '#5b5443', 'F': '#857d67'}
    t.draw(ink, picture='''
        tTTTTTyTTTTt
        TdTTwywywTdT
        TdTTTywyTTdT
        ThTTTTThTTdT
        TnTTHTTnTThT
        kwkTnTkwkTnT
        kkkncnkkknsn
        kkkccckkksss
        fhfcccFFfsHs
        fnffFFFFffnf
        cccfFFFFfkwk
        ccccFFFFkkkk''', edge='PPppppppppppqq', edge_up='/'.join('PPppppppppppqq'), sliver='q' * 12, sliver_up='/'.join('q' * 12))
    whole = lit(flat(14, 14, ink['p'], 84671, 1), 14, 8, -14, -20); whole.paste(t.sheets['s'].pictures['picture'], (1, 1)); t.put('print', whole)
    t.model('hotel_photograph', [t.box((1, 1, 7), (15, 15, 8), 'print', east='edge_up', west='edge_up', up='edge', down='edge'),
                                 t.box((2, 2, 6.8), (14, 14, 7.1), 'picture', south=None, east='sliver_up', west='sliver_up', up='sliver', down='sliver')], HOTEL, ambientocclusion=True)


# ------------------------------------------------------------------------------------------------ the film set's
def camcorder():
    """The gray camera: the lens and the red lamp in front, the tape's door on one side and the grip on the other, the little screen folded out."""
    t = Thing(HOME + 'camcorder', 48)
    ink = {'W': '#b9bdc4', 'L': '#94979e', 'g': '#6c6e74', 'd': '#4f5157', 'D': '#3a3c41', 'k': '#1b1c1f', 'n': '#101114', 'b': '#2f5f8f', 'B': '#86b7dc', 'r': '#d8372c', 'c': '#9fb87e', 'C': '#5c7350', 'w': '#dfe2e4'}
    t.draw(ink, front='LLLLLLLLLL/gggggggkgk/gggggggkgk/gggggggggg/gggggggrgd/dddddddddD', rear='LLLLLLLLLL/gkkkggddgd/gknkgdddgd/gkkkgdddwd/ggggggdggd/dddddddddD',
           door='LLLLLLL/gdddddd/gdkkkWg/gdnkkWg/gdWWWWg/dddddDD', grip='LLLLLLL/gDDDDDg/gkDkDkg/gkDkDkg/gdddddg/dddddDD', lens='dkkd/kBbk/kbnk/dkkd', barrel='kDkd/kLkd/kDkd/nknD', barrel_up='kDDk/DLLD/kDDk/dggd',
           handle='WLLLLd/gDkkDd', handle_up='WLLLLL', handle_end='L/d', screen='kkk/Bbr/bBb/CcC/kkk', screen_rear='LLg/ggd/ggd/ggd/ddD', screen_side='L/g/g/g/d', screen_up='LLg',
           top='WLLLLLLLLL/Lggggggggd/Lgggggkkgd/Lggggggggd/Lgrgkkgkgd/Lggggggggd/gddddddddD')
    t.put('under', flat(10, 7, ink['d'], 84681, 2))
    t.model('camcorder', [
        t.box((3, 6, 5), (13, 12, 12), None, north='front', south='rear', west='door', east='grip', up='top', down='under'),
        t.box((6, 7, 1), (10, 11, 5), None, north='lens', east='!barrel', west='barrel', up='barrel_up', down='barrel_up'), t.box((4, 12, 7), (10, 14, 8), 'handle', east='handle_end', west='handle_end', up='handle_up', down=None),
        t.box((12, 7, 5), (15, 12, 6), 'screen_side', north='screen_rear', south='screen', up='screen_up', down='screen_up')],
        {'gui': held((20, 135, 0), .9, (0, -1, 0)), 'thirdperson_righthand': held((0, -90, 0), .75, (0, 2, 0)), 'firstperson_righthand': held((0, 0, 0), .7, (0, 1, 0)), 'ground': held((0, 0, 0), .5, (0, 3, 0))},
        gui_light='side')


def bulb():
    """A frosted bulb with its screw."""
    t = Thing(HOME + 'fan_lightbulb'); ink = {'W': '#ffffff', 'w': '#eef1ee', 'g': '#d3dbdb', 'd': '#b1bdc0', 'D': '#8b999e', 'L': '#d2d6d8', 'l': '#9ba0a4', 'm': '#6c7175', 'k': '#43474b', 'n': '#26282b'}
    t.draw(ink, globe='gwwwwwgd/wWWwwwgg/wWwwwwgg/wwwwwwgd/gwwwwggd/dggggddD', crown='gwwwwggd/wWWWwwgg/wWWwwwgg/wWwwwwgg/wwwwwwgg/wwwwwggd/gwwwgggd/dggggddD', cap='wWWwgg/wwwggd', cap_top='gwwwwg/wWWWwg/wWWwwg/wWwwwg/wwwwgg/ggggdd',
           neck='gwwgd/dggdD', screw='LLlm/kmmn/LLlk', screw_end='mllk/lkkm/lkkm/kmmn')
    t.model('fan_lightbulb', [
        t.box((6, 1, 6), (10, 4, 10), 'screw', up='screw_end', down='screw_end'), t.box((5.5, 4, 5.5), (10.5, 6, 10.5), 'neck', up=('crown', 1, 1), down=('crown', 1, 1)),
        t.box((4, 6, 4), (12, 12, 12), 'globe', up='crown', down='crown'), t.box((5, 12, 5), (11, 14, 11), 'cap', up='cap_top', down='cap_top')],
        {'gui': held((25, 35, 0), .9), 'firstperson_righthand': held((0, -40, 0), .6, (0, 2, 0))}, 'minecraft:block/white_concrete')


# ------------------------------------------------------------------------------------------------ the diving helmet
def helmet():
    """Worn on the head as this very model, and carried; lake_gold_helmet.json has it for a parent. The large window looks north, a small one to
    either side; the collar has its bolts, the crown its valve, and the hose comes in at the back."""
    t = Thing('item/lake_house_helmet', 48, port=('item/lake_house_helmet_port', 32), collar=('item/lake_house_helmet_collar', 48))
    gold = {'Y': '#f8e09a', 'L': '#ebc96a', 'l': '#dfb64c', 'g': '#d2a438', 'd': '#b0832c', 'D': '#8a6420', 'k': '#5e4216', 'G': '#17292d', 'q': '#8fb4b2', 'p': '#355257'}
    bronze = {'L': '#c49a48', 'l': '#a37638', 'b': '#7f592b', 'd': '#624320', 'k': '#432c14', 'n': '#1c1610'}
    t.draw(gold, side='''
        dLLLLLLLLLLLLLld
        LlYlgLlglgLgglgD
        LYLLllllggggggdD
        LlLLlllggggggggD
        LlLlllgggggggggD
        LYlllggggggggggD
        LllllgggggggggdD
        LllllggggggggggD
        LYlggggggggggggD
        lllgggggggggggdD
        llggggggggggggdD
        lgYggdgdgdgdgdgD
        dddddddddddDDDDk''', crown='''
        lLLLLLLLLLLLLLld
        LlllllllllllllgD
        LlYllLllLllLllgD
        LlllllllllllgggD
        LllllLLLLlllgggD
        LlLlLYllggglgggD
        LlllLlggggglgggD
        LlllLlggggglgggD
        LlLlLlggggglgggD
        LllllgggggglgggD
        LllllgllllglgggD
        LlLlllllgggggggD
        LllllggggggggggD
        LllLggLggLggLggD
        lgggggggggggggdD
        dDDDDDDDDDDDDDDk''')
    t.draw(gold, 'port', port='YlLLLLlgY/lLGGGGGgd/LGqqGGGGD/LGqGGGGGD/LGGGGGGGD/LGGGGGGGD/gGGGGGpGD/ggGGGpGdD/YdDDDDDDL', pane='lLLLLg/LqGGGD/LGGGGD/LGGGGD/gDDDDD', lip='LlllgggdD', lip_up='L/l/l/l/g/g/g/d/D')
    t.put('back', flat(9, 9, gold['d'], 84691, 2), 'port')
    t.draw(bronze, 'collar', hem='llllllllllllllllll/bbLbbbLbbbLbbbLbbb/ddkdddkdddkdddkddd', valve='lLbd/bbdk', valve_top='lLLb/Lkkb/Lkkd/bbdd', hose='lLLb/Lnnb/Lnnd/bbdd', hose_side='bLb/bbd/bbd/dkd', hose_up='bbbd/Llld/bbdd')
    t.put('ring', lit(flat(18, 18, bronze['b'], 84692, 2), 34, 24, -20, -26), 'collar'); t.put('under', lit(flat(18, 18, bronze['d'], 84693, 2), -8, -8, -8, -8), 'collar')
    t.model('lake_house_helmet', [
        t.box((0, 3, 0), (16, 16, 16), 'side', up='crown', down='under'), t.box((-1, 0, -1), (17, 3, 17), 'hem', up='ring', down='under'),
        t.box((3.5, 5, -1), (12.5, 14, 0), 'lip_up', north='port', south='back', up='lip', down='lip'),
        t.box((-1, 7, 5), (0, 12, 11), 'lip_up', west='pane', east='back', up=('lip_up', 0, 1), down=('lip_up', 0, 1)),
        t.box((16, 7, 5), (17, 12, 11), 'lip_up', east='pane', west='back', up=('lip_up', 0, 1), down=('lip_up', 0, 1)),
        t.box((6, 16, 6), (10, 18, 10), 'valve', up='valve_top', down='valve_top'), t.box((6, 8, 16), (10, 12, 18.5), 'hose', east='hose_side', west='hose_side', up='hose_up', down='hose_up')],
        {'gui': held((30, 225, 0), .625), 'ground': held((0, 0, 0), .25, (0, 3, 0)), 'fixed': held((0, 0, 0), .5), 'thirdperson_righthand': held((75, 45, 0), .375, (0, 2.5, 0)),
         'firstperson_righthand': held((0, 45, 0), .4), 'firstperson_lefthand': held((0, 225, 0), .4), 'head': held((0, 0, 0), 1)})


# ------------------------------------------------------------------------------------------------ the cabin's bargain
CABIN = {'gui': held((25, -35, 0), .9), 'ground': {'translation': [0, 2, 0], 'scale': [.5, .5, .5]}, 'fixed': {'translation': [0, 0, 0], 'scale': [.9, .9, .9]},
         'thirdperson_righthand': held((0, 0, 0), .55, (0, 2, 0)), 'firstperson_righthand': held((0, -35, 10), .7, (0, 3, 0)), 'firstperson_lefthand': held((0, -35, 10), .7, (0, 3, 0))}


def globes():
    """The cabin in its glass, snow falling; and the same after its fall: a hole broken in its top, a thin crack running down the glass from it."""
    t = Thing('item/cabin_globe_base', 32, scene=('item/cabin_globe_scene', 16), glass=('item/cabin_globe_glass', 32), broken=('item/cabin_globe_glass_cracked', 32))
    wood = {'y': '#b98c4c', 'Y': '#8e6734', 'l': '#6b442d', 'w': '#4f3120', 'd': '#392216', 'k': '#25160e'}
    t.draw(wood, base='yyyyyyyyYY/lwwlwwwlwd/dddddddddk', foot='llwlwwwlwwd'); t.put('top', lit(flat(11, 11, wood['w'], 84701, 2), 24, 16, -12, -14))
    # The little world inside: snow, a strip of the lake, a cabin with a lit window.
    t.draw({'S': '#f4f8fa', 's': '#d5e0e8', 'b': '#42627e', 'w': '#5c3d29', 'W': '#74503a', 'y': '#f5cf6e', 'k': '#2a1c16', 'r': '#34241c', 'R': '#4a342a'}, 'scene',
           snow='SSSSs/SSSSs/SSSSS/bbSSS/bbbSs', wall='Wyw/Wwk', gable='Wyw/Www', roof='RrrR/rrrr/Rrrr', eave='rrrr', bank='sssss')
    glass = {'_': ('#c4deec', 52), 'e': ('#e6f4fa', 128), 'd': ('#b4d0e0', 104), 'W': '#ffffff', 'o': ('#ffffff', 200), 'k': '#4b5964', 'x': ('#c4deec', 0)}
    t.draw(glass, 'glass', pane='''
        eeeeeeee
        eWW____d
        eW___o_d
        e______d
        e_o____d
        e______d
        e____o_d
        e______d
        e_o____d
        dddddddd''', lid='eeeeee/dddddd', lid_top='eeeeee/eWW__d/eW___d/e____d/e____d/dddddd', shoulder='/'.join(['e' * 8] + ['e______d'] * 6 + ['d' * 8]))
    # Only one pair of sides has the long crack: on all four of them it stood around the cabin like bars.
    t.draw(glass, 'broken', pane_b='eeekeeee/eWk____d/eWk__o_d/e__k___d/e___k__d/eo__k__d/dddddddd', side_b='eeeeeeee/eW_____d/eW___o_d/e______d/e_o____d/e____o_d/dddddddd',
           lid_b='exxkee/eWk__d/eW_k_d/e__k_d/ddkddd', lid_side_b='eexxke/e__xkd/eW_k_d/e____d/dddddd', lid_top_b='eexxxe/e_kxxx/e__xxd/e_kx_d/e____d/dddddd',
           shoulder_b='/'.join(['eeekeeee'] + ['e______d'] * 6 + ['d' * 8]))
    for item, b, water, side, lid_side in (('cabin_snow_globe', '', 13, 'pane', 'lid'), ('cabin_cracked_snow_globe', '_b', 9.5, 'side_b', 'lid_side_b')):
        t.model(item, [
            t.box((3, 0, 3), (13, 3, 13), 'base', up='top', down='top'), t.box((2.5, 0, 2.5), (13.5, 1, 13.5), 'foot', up='top', down='top'),
            t.box((5.5, 3, 5.5), (10.5, 3.2, 10.5), 'bank', up='snow', down='snow'), t.box((6.5, 3.2, 7), (9.5, 5.2, 9.5), 'gable', south='wall', up='roof', down='roof'),
            t.box((6.2, 5.2, 6.8), (9.8, 5.8, 9.7), 'eave', up='roof', down='roof'),
            t.box((4, 3, 4), (12, water, 12), 'pane' + b, east=side, west=side, up='shoulder' + b, down='shoulder' + b),
            t.box((5, water, 5), (11, 14, 11), 'lid' + b, east=lid_side, west=lid_side, up='lid_top' + b, down='lid_top' + b)], CABIN, render_type='minecraft:translucent')


def given_arm():
    """The arm a reader gave: the cut end wrapped in linen that is soaked through, the hand hanging down."""
    t = Thing('item/cabin_given_arm', 16)
    ink = {'P': '#f0e9d9', 'p': '#ded5c1', 'q': '#b8ad95', 'R': '#a3302a', 'r': '#7a231f', 'k': '#521613', 'L': '#d6b392', 'l': '#c8a382', 'm': '#b48f71', 'd': '#97745a', 'D': '#795943'}
    t.draw(ink, wrap='PpPp/qRrq', cut='PpPp/pRrq/PrkR/pqRp', skin='''
        rkr
        Rrd
        lrd
        lmd
        lmd
        Lmd
        Lmd
        lmd
        lmd
        lmd
        mdD''', inner='''
        krr
        rmr
        lmr
        dDd
        lmd
        lmd
        Lmd
        Lmd
        lmd
        lmd
        mdD''', hand='Llmd/LdmD/LdmD', tips='mdmD/dDdD/dDdD', thumb='Lm/ld')
    t.model('cabin_given_arm', [
        t.box((6.5, 2, 6.5), (9.5, 13, 9.5), 'skin', south='inner', west='inner', up='cut', down='tips'), t.box((6.2, 13, 6.2), (9.8, 15, 9.8), 'wrap', up='cut', down='cut'),
        t.box((6.4, 0, 6.6), (9.6, 2.2, 9.4), 'hand', up='tips', down='tips'), t.box((9.3, .8, 7), (10.4, 2.4, 8.4), 'thumb')], CABIN)


for draw in (folio, planchette, cylinders, photograph, knife, meal, tooth, film, stew, wheel_house_key, hotel_master_key, hotel_drink, hotel_photograph, camcorder, bulb, helmet, globes, given_arm):
    draw()

if __name__ == '__main__':
    finish(__doc__, 'first_items', PICTURES, DATA, 'the oldest things a player carries')

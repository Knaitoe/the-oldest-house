"""He Did It (docs/superpowers/specs/2026-12-13-he-did-it-design.md): the family house's fittings (HeDidItBlock), drawn facing north,
and the drawing hung on a wall (TheDrawing.Hung). An evening in a family house: the furniture cozy and a little worn, the light warm.

- TABLE: a cell of the kitchen table, bare (0), a place laid with supper, a fork and a cup of milk (1), the cup knocked over and the
  milk run across the top and over the edge (2).
- FRIENDS_PLACE: the same table, his place: bare (0, the table's own bare model), a full plate (1), half eaten (2), crumbs (3).
- CHAIR: a painted kitchen chair, plain (0), Bea's, with a cushion (1), his, with a crayon drawing taped to the back (2).
- SINK: the sink in its counter and cupboard, the tap at the back: clean (0), dirty plates in it (1), the tap running into the
  clean sink (2), the tap running over the plates (3).
- FRIDGE: an old cream fridge, two blocks: the lower half (0), the upper with Bea's drawing held by magnets (1), the same with one
  of the little figures scribbled out in black (2).
- BATH: a white tub two cells long: the tap end (0) and the far end (1), empty; the tap end running and the far end filling (2, 3).
  The tap end's facing points to the far end.
- KID_BED: Bea's bed under a quilt with stars on it: the head with the pillow (0) and the foot (1). The head's facing points to the
  foot.
- WARDROBE: painted, two blocks: bottom (0) and top (1) shut; bottom (2) and top (3) with the door standing open, dark inside,
  shoes on the floor of it and clothes on the rail.
- HALL_TABLE: the narrow hall table, bare (0), with the parents' note (1), with the note and a sheet torn from a drawing pad (2,
  the account).
- LAUNDRY: a wicker basket, upright and full (0), on its side and the clothes tipped out across the floor (1).
- SOFA: two cells, the left end (0, its arm on the east of the model, the viewer's left from in front) and the right (1); the left
  end with the corner of a picture book showing from under the cushion (2).
- CHEST: the blanket chest in the cellar, shut (0), its lid up with a folded tartan blanket in it (1), its lid up and empty (2).
- LAMP: a bedside lamp on a little table, lit (0) and out (1).
- BULB: a bare bulb on its cord from the ceiling, lit (0) and out (1).

The drawing (he_did_it_drawing): a child's crayon drawing on a sheet hung flat on the wall, its facing out into the room; his free
hand empty (holding=false) or holding a little box of crayons (holding=true). The strip along the bottom is left clear for the
name written there in the game.

Some faces are the cold room's own (tools/draw_cold_room_art.py): the bulb's flex and the tap's metal.
Writes the textures, the models and both block states, and the blocks' names. --check verifies everything.
"""
from pathlib import Path
import argparse
import json
import random
import flicker
from PIL import Image
import draw_cold_room_art as cold

ROOT = Path(__file__).resolve().parents[1]
A = ROOT / 'src/main/resources/assets/the_oldest_house'
NS = 'the_oldest_house:'
P = NS + 'block/he_did_it/'
C = NS + 'block/cold_room/'
new, fill, dot, line, frame, shade = cold.new, cold.fill, cold.dot, cold.line, cold.frame, cold.shade
PINE, CHINA, BAND, MILK, CREAM = '#c9a674', '#f4f2ec', '#5a7aa8', '#f6f4ee', '#e8dfc4'
CRAYON_BLUE, CRAYON_LINE, PAPER = '#2e44a0', '#1a2462', '#f6f2e6'
FULL = [0, 0, 16, 16]


def grid(palette, rows):
    """A picture drawn pixel by pixel, one character a pixel; '.' is clear."""
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(rows):
        assert len(row) == 16, row
        for x, ch in enumerate(row):
            if ch != '.':
                dot(im, x, y, palette[ch])
    return im


def plank(seed, base, seams=(), knots=0):
    # Wood: a little grain running along it, seams between the boards, and a knot or two.
    im = new(base, seed, 3); rnd = random.Random(seed + 1)
    for _ in range(5):
        y = rnd.randrange(16)
        for x in range(16):
            if rnd.random() < .6:
                dot(im, x, y, shade(base, -9))
    for y in seams:
        for x in range(16):
            dot(im, x, y, shade(base, -30))
    for _ in range(knots):
        x, y = rnd.randrange(2, 14), rnd.randrange(2, 14)
        dot(im, x, y, shade(base, -38)); dot(im, x + 1, y, shade(base, -24))
    return im


# ------------------------------------------------------------------------------------------------ textures: the kitchen
def table_top():
    # Scrubbed pine boards, gone pale down the middle where the plates go, a ring from a hot pan.
    im = plank(12101, PINE, seams=(3, 8, 13), knots=1)
    for x, y in ((10, 4), (11, 4), (12, 5), (12, 6), (11, 7), (10, 7), (9, 6), (9, 5)):
        dot(im, x, y, '#a88454')
    return im


def plate(stage):
    # The supper on a white plate with a blue rim, seen from above: mashed potato, peas and a slice of meat in gravy (0); half of it
    # gone, the peas pushed about (1); nothing but crumbs and a smear of gravy (2). The corners are clear: the plate is round.
    rows = ['................',
            '.....oooooo.....',
            '...oowwwwwwoo...',
            '..owwwwwwwwwwo..',
            '..owwwwwwwwwwo..',
            '.owwwwwwwwwwwwo.',
            '.owwwwwwwwwwwwo.',
            '.owwwwwwwwwwwwo.',
            '.owwwwwwwwwwwwo.',
            '.owwwwwwwwwwwwo.',
            '.owwwwwwwwwwwwo.',
            '..owwwwwwwwwwo..',
            '..owwwwwwwwwwo..',
            '...oowwwwwwoo...',
            '.....oooooo.....',
            '................']
    im = grid({'o': BAND, 'w': CHINA}, rows)
    potato = ((4, 4), (5, 4), (6, 4), (3, 5), (4, 5), (5, 5), (6, 5), (7, 5), (3, 6), (4, 6), (5, 6), (6, 6), (7, 6), (4, 7), (5, 7), (6, 7))
    peas = ((9, 4), (11, 4), (10, 5), (12, 5), (9, 6), (11, 6), (10, 7), (12, 7), (11, 8))
    meat = ((5, 9), (6, 9), (7, 9), (8, 9), (4, 10), (5, 10), (6, 10), (7, 10), (8, 10), (9, 10), (5, 11), (6, 11), (7, 11), (8, 11))
    gravy = ((9, 9), (10, 10), (10, 11), (9, 12), (4, 11), (8, 12))
    if stage == 0:
        for x, y in potato:
            dot(im, x, y, '#efe2b0')
        for x, y in ((4, 4), (5, 4), (3, 5)):
            dot(im, x, y, '#fbf2cc')
        dot(im, 5, 5, '#e6c860')  # a knob of butter melting into it
        for x, y in peas:
            dot(im, x, y, '#5a9a3a')
        for x, y in meat:
            dot(im, x, y, '#7a4a30')
        for x, y in gravy:
            dot(im, x, y, '#8a5a34')
    elif stage == 1:
        for x, y in potato[:7]:
            dot(im, x, y, '#efe2b0')
        for x, y in ((3, 6), (5, 7), (7, 7)):
            dot(im, x, y, '#e2d6a8')
        for x, y in peas[:4]:
            dot(im, x, y, '#5a9a3a')
        dot(im, 6, 11, '#5a9a3a')
        for x, y in meat[:5]:
            dot(im, x, y, '#7a4a30')
        for x, y in gravy[:4] + ((6, 10), (7, 10)):
            dot(im, x, y, '#9a6a44')
    else:
        for x, y in ((4, 6), (8, 10), (10, 5), (6, 11), (11, 9), (5, 8)):
            dot(im, x, y, '#d8c89a')
        for x, y in ((7, 9), (8, 9), (9, 10), (9, 11), (8, 12)):
            dot(im, x, y, '#b48a62')
    return im


def china():
    # A plate's or a cup's side: white china with a blue band.
    im = new(CHINA, 12102, 1)
    for x in range(16):
        dot(im, x, 1, BAND); dot(im, x, 2, BAND)
    return im


def milk():
    im = new(MILK, 12103, 1)
    for x in range(16):
        dot(im, x, 0, '#ffffff')
    return im


def spill():
    # Milk run out across the top: a long puddle from the cup to the edge, thinning at its lobes. Clear round it.
    rows = ['................',
            '...mmmmmm.......',
            '..mmmmmmmmm.....',
            '..mmmmmmmmmmm...',
            '...mmmmmmmmmmm..',
            '....mmmmmmmmmm..',
            '.....mmmmmmmmm..',
            '......mmmmmmm...',
            '.......mmmmmm...',
            '........mmmmm...',
            '.........mmmm...',
            '..........mmm...',
            '..........mm....',
            '..........mm....',
            '..........mm....',
            '................']
    im = grid({'m': MILK}, rows)
    for x, y in ((4, 2), (5, 2), (6, 3), (9, 5), (10, 6)):
        dot(im, x, y, '#ffffff')
    return im


def chair_paint():
    # A kitchen chair painted duck-egg blue, the paint worn to the wood where hands and feet go.
    im = new('#9ec4be', 12104, 3); rnd = random.Random(12105)
    for _ in range(9):
        dot(im, rnd.randrange(16), rnd.randrange(16), '#b08a5a')
    for i in range(16):
        dot(im, i, 0, '#b4d4ce')
    return im


def cushion():
    # A red gingham cushion with a tie at each back corner.
    im = new('#e8dcd4', 12106, 1)
    for y in range(16):
        for x in range(16):
            a, b = (x // 2) % 2, (y // 2) % 2
            if a and b:
                dot(im, x, y, '#a8302c')
            elif a or b:
                dot(im, x, y, '#d07a70')
    frame(im, '#e8a8a0', '#8a2826')
    return im


def tape():
    im = new('#ece4c0', 12107, 2)
    return im


def cupboard_front():
    # The sink cupboard's two painted doors, cream, each with a little brass knob; the paint chipped low down where feet kick it.
    im = new(CREAM, 12108, 2)
    for y in range(16):
        dot(im, 0, y, '#c8bea2'); dot(im, 15, y, '#c8bea2'); dot(im, 7, y, '#b4aa8e'); dot(im, 8, y, '#f2ead4')
    for x in range(16):
        dot(im, x, 15, '#8a7e66'); dot(im, x, 14, '#a89c82')
    dot(im, 5, 6, '#b08a3a'); dot(im, 10, 6, '#b08a3a')
    for x, y in ((3, 13), (4, 13), (12, 12)):
        dot(im, x, y, '#b0956a')
    return im


def cupboard_side():
    return new(CREAM, 12109, 2)


def counter():
    # The counter top: speckled pale green laminate.
    im = new('#b8ccb4', 12110, 2); rnd = random.Random(12111)
    for _ in range(22):
        dot(im, rnd.randrange(16), rnd.randrange(16), rnd.choice(('#98ac94', '#d4e2d0', '#8a9a88')))
    return im


def counter_edge():
    # The counter's front edge: a band of the laminate under its aluminum trim.
    im = counter()
    for x in range(16):
        dot(im, x, 0, '#c8ccd0'); dot(im, x, 1, '#9aa0a6'); dot(im, x, 15, '#8a9088')
    return im


def enamel():
    # White enamel, a little crazed.
    im = new('#eceae4', 12112, 2)
    for x, y in ((3, 4), (4, 5), (11, 9), (12, 10)):
        dot(im, x, y, '#d8d6d0')
    return im


def basin():
    # The basin's floor: white enamel to a plughole on its chain.
    im = enamel()
    for x, y in ((7, 7), (8, 7), (7, 8), (8, 8)):
        dot(im, x, y, '#6a6e72')
    dot(im, 7, 7, '#3a3c40')
    for x, y in ((9, 7), (10, 6), (11, 6), (12, 5)):
        dot(im, x, y, '#a8acb0')
    return im


def dirty_plate():
    # A plate gone in to soak: china with the blue band, smeared with gravy and potato.
    im = new(CHINA, 12113, 2)
    for x in range(16):
        dot(im, x, 0, BAND); dot(im, x, 15, BAND)
    for y in range(16):
        dot(im, 0, y, BAND); dot(im, 15, y, BAND)
    for x, y in ((4, 4), (5, 4), (6, 5), (9, 8), (10, 8), (10, 9), (5, 10), (6, 11), (11, 4)):
        dot(im, x, y, '#a07a52')
    for x, y in ((7, 6), (8, 6), (4, 9)):
        dot(im, x, y, '#e2d4a0')
    return im


def water(seed=12114, base='#8ab4c8'):
    # Water standing: pale blue, catching the light in short strokes.
    im = new(base, seed, 3); rnd = random.Random(seed + 1)
    for _ in range(7):
        x, y = rnd.randrange(14), rnd.randrange(16)
        dot(im, x, y, '#dceef4'); dot(im, x + 1, y, '#c4e0ea')
    return im


def stream():
    # Water running from a tap: a column of streaks.
    im = new('#a8cede', 12116, 4)
    for y in range(16):
        dot(im, (y // 3) % 4 + 4, y, '#eaf6fa'); dot(im, (y // 2) % 3 + 9, y, '#d4eaf2')
    return im


def fridge_enamel():
    # The fridge's cream enamel, yellowed with years.
    im = new('#e6dcbe', 12117, 2)
    for i in range(16):
        dot(im, 0, i, '#f2eace'); dot(im, i, 0, '#f2eace')
    return im


def fridge_low():
    # The lower door: its seam with the upper, a kick grille along the floor, a scuff.
    im = fridge_enamel()
    for x in range(16):
        dot(im, x, 15, '#3a3834'); dot(im, x, 14, '#5a5650')
        dot(im, x, 13, '#8a867c' if x % 2 else '#4a4842')
    for y in range(13):
        dot(im, 15, y, '#c4ba9c'); dot(im, 0, y, '#c4ba9c')
    dot(im, 4, 9, '#b4aa8c'); dot(im, 5, 9, '#b4aa8c')
    return im


def fridge_top():
    # The upper door, rounded over at the top, a chrome badge near it.
    im = fridge_enamel()
    for y in range(16):
        dot(im, 15, y, '#c4ba9c'); dot(im, 0, y, '#c4ba9c')
    for x in range(16):
        dot(im, x, 0, '#d4caac'); dot(im, x, 1, '#f4ecd2')
    for x in range(6, 10):
        dot(im, x, 3, '#c8ccd0')
    dot(im, 6, 3, '#8a9096'); dot(im, 9, 3, '#8a9096')
    return im


def chrome():
    im = new('#b8bcc0', 12118, 3)
    for i in range(16):
        dot(im, i, 0, '#e8ecee'); dot(im, 0, i, '#e8ecee'); dot(im, i, 15, '#7a7e84')
    return im


def magnet(color, seed):
    im = new(color, seed, 4)
    for i in range(16):
        dot(im, i, 0, shade(color, 40))
    return im


def fridge_drawing(scribbled):
    # Bea's drawing, held on the fridge door: the tall dark-blue figure with the huge round head, very long arms and short legs, holding
    # hands with the small girl in the yellow cardigan; beside them three little stick figures, a sun, the grass. Scribbled (2): the
    # stick figure nearest them gone under hard black crayon.
    im = new(PAPER, 12161, 1)
    blue, edge, red, graphite = CRAYON_BLUE, CRAYON_LINE, '#d0302a', '#3a3a3e'
    head = ['.DDDDD.',
            'DBkBkBD',
            'DBBBBBD',
            'DrBBBrD',
            'DBrrrBD',
            '.DDDDD.']
    for j, row in enumerate(head):
        for i, ch in enumerate(row):
            if ch != '.':
                dot(im, i, 1 + j, {'D': edge, 'B': blue, 'k': '#141418', 'r': red}[ch])
    for x, y in ((3, 7), (3, 8), (2, 9), (4, 9), (2, 10), (4, 10)):            # body and short legs
        dot(im, x, y, blue)
    for x, y in ((2, 7), (1, 8), (0, 9), (0, 10), (0, 11), (1, 12)):           # an arm hanging to the ground
        dot(im, x, y, blue)
    for x, y in ((4, 7), (5, 8), (6, 8), (7, 8)):                              # an arm out to her hand
        dot(im, x, y, blue)
    # Bea: brown hair, her face, the yellow cardigan, her legs.
    for x, y in ((8, 6), (9, 6), (10, 6), (8, 7), (10, 7)):
        dot(im, x, y, '#7a4a2a')
    dot(im, 9, 7, '#e8b898'); dot(im, 10, 5, '#c8302c')
    for x in (8, 9, 10):
        dot(im, x, 8, '#e8c030'); dot(im, x, 9, '#e8c030')
    for x, y in ((8, 10), (10, 10), (8, 11), (10, 11)):
        dot(im, x, y, '#e8b898')
    # The three little stick figures.
    for cx, top in ((12, 8), (15, 8), (13, 2)):
        dot(im, cx, top, graphite); dot(im, cx, top + 1, graphite); dot(im, cx, top + 2, graphite)
        dot(im, cx - 1, top + 1, graphite); dot(im, cx + 1, top + 1, graphite)
        dot(im, cx - 1, top + 3, graphite); dot(im, cx + 1, top + 3, graphite)
    for x, y in ((14, 0), (15, 0), (15, 1), (14, 1)):                          # the sun in the corner
        dot(im, x, y, '#f0c020')
    for x in range(16):                                                         # the grass
        dot(im, x, 13, '#5aa040')
    if scribbled:
        # The nearest little figure scribbled out, round and round, the crayon pressed so hard it shines.
        for y in range(7, 13):
            for x in range(11, 14):
                dot(im, x, y, '#141416')
        for x, y in ((11, 6), (12, 6), (13, 13), (12, 13), (10, 12), (14, 8)):
            dot(im, x, y, '#141416')
        for x, y in ((12, 8), (11, 10), (13, 11)):
            dot(im, x, y, '#4a4a52')
    return im


def bath():
    # The tub's white enamel outside, its roll top catching the light.
    im = new('#f0eee8', 12119, 2)
    for x in range(16):
        dot(im, x, 0, '#fcfcfa'); dot(im, x, 1, '#e2e0da'); dot(im, x, 15, '#cac8c2')
    return im


def bath_inner():
    im = new('#e8e8e4', 12120, 2)
    for x, y in ((6, 5), (7, 5), (9, 11)):
        dot(im, x, y, '#d4d6d4')
    return im


def bed_paint():
    # The little bed's frame, painted white, chipped at the edges.
    im = new('#ece8de', 12121, 2); rnd = random.Random(12122)
    for _ in range(5):
        dot(im, rnd.randrange(16), rnd.randrange(16), '#b89a72')
    for i in range(16):
        dot(im, i, 0, '#f8f6f0')
    return im


def quilt():
    # A child's quilt, deep blue with yellow stars and a little moon, its stitching in rows.
    im = new('#3a5490', 12123, 3)
    for y in range(0, 16, 4):
        for x in range(0, 16, 2):
            dot(im, x, y, '#4a64a0')
    for cx, cy in ((3, 3), (11, 2), (7, 8), (13, 10), (2, 12), (9, 14)):
        for dx, dy in ((0, 0), (1, 0), (-1, 0), (0, 1), (0, -1)):
            dot(im, cx + dx, cy + dy, '#f0d050')
        dot(im, cx, cy, '#fff0a0')
    for x, y in ((14, 5), (15, 5), (14, 6)):
        dot(im, x, y, '#e8e4d0')
    return im


def kid_pillow():
    im = new('#f4f0f0', 12124, 2)
    frame(im, '#fcfafa', '#d4cccc')
    for x, y in ((4, 6), (8, 9), (11, 5)):
        dot(im, x, y, '#e8a8b8')  # little pink flowers on the slip
    return im


def sheet():
    im = new('#f2f0ea', 12125, 1)
    for x in range(16):
        dot(im, x, 3, '#dcdad2')
    return im


def wardrobe_paint():
    return plank(12126, '#c4d0b0')


def wardrobe_door(top):
    # A painted panel door, sage green: a raised panel, its edge in shadow, and the knob on the lower half's top (shut).
    im = new('#c4d0b0', 12127 + top, 2)
    for y in range(16):
        dot(im, 0, y, '#a8b494'); dot(im, 15, y, '#dce6cc')
    y0, y1 = (2, 16) if not top else (0, 13)
    for y in range(y0, y1):
        dot(im, 3, y, '#a4b090'); dot(im, 12, y, '#dce6cc')
    for x in range(3, 13):
        if top:
            dot(im, x, 13, '#a4b090')
        else:
            dot(im, x, 2, '#dce6cc')
    if not top:
        dot(im, 2, 3, '#a8843a'); dot(im, 2, 4, '#7a5e24')
    else:
        for x in range(16):
            dot(im, x, 15, '#8a967a')
    return im


def dark():
    # The inside of a cupboard at evening: nearly black, the boards just showing.
    im = new('#2a221c', 12129, 2)
    for x in (4, 9, 14):
        for y in range(16):
            dot(im, x, y, '#1e1814')
    return im


def shoe(color, seed):
    im = new(color, seed, 3)
    for x in range(16):
        dot(im, x, 15, '#2a2420'); dot(im, x, 14, shade(color, -30))
    return im


def garment(color, seed, pattern):
    # A dress or a coat on its hanger, folds running down it.
    im = new(color, seed, 3)
    for x in (3, 8, 12):
        for y in range(16):
            dot(im, x, y, shade(color, -16))
    if pattern == 'spots':
        for x, y in ((2, 3), (6, 6), (10, 2), (13, 8), (5, 11), (9, 13)):
            dot(im, x, y, '#f4f0e8')
    if pattern == 'stripes':
        for y in range(1, 16, 3):
            for x in range(16):
                dot(im, x, y, '#e8e4dc')
    return im


def hall_wood():
    return plank(12130, '#6a4a32', seams=(7,), knots=1)


def note():
    # The parents' note: a sheet of lined notepaper folded once, a few lines in a grown-up's ballpoint across it, signed under them.
    im = new('#f6f4ec', 12131, 1)
    for y in (2, 5, 8, 11, 14):
        for x in range(16):
            dot(im, x, y, '#c4d4e2')
    for y in range(16):
        dot(im, 1, y, '#e4a4a4')
    for y, x0, x1 in ((4, 3, 14), (7, 3, 13), (10, 3, 11), (13, 8, 13)):
        for x in range(x0, x1):
            if (x * 5 + y) % 4:
                dot(im, x, y, '#2a3a6a')
    for y in range(16):
        dot(im, 15, y, '#d8d4c8')
    return im


def pad_sheet():
    # A sheet torn from a drawing pad: thick white cartridge paper, its top edge ragged where it came off the spiral, and on it a few
    # big uneven lines in pencil.
    im = new('#fbfaf6', 12132, 1)
    for x in range(16):
        if x % 3 != 1:
            dot(im, x, 0, '#d8d4cc')
        else:
            im.putpixel((x, 0), (0, 0, 0, 0))
    for x in range(1, 16, 3):
        dot(im, x, 1, '#c8c4bc')
    rnd = random.Random(12133)
    for y in (4, 7, 10, 13):
        for x in range(2, 14 if y < 13 else 9):
            if rnd.random() < .8:
                dot(im, x, y + rnd.choice((0, 0, 1)), '#5a5a60')
    return im


def wicker():
    # Wicker woven over and under.
    im = new('#c4a46a', 12134, 3)
    for y in range(16):
        for x in range(16):
            if (x // 2 + y // 2) % 2:
                dot(im, x, y, '#a8884e')
            if y % 4 == 0:
                dot(im, x, y, '#8a6c3a')
    return im


def clothes():
    # A muddle of the day's clothes: a striped top, socks, a blue skirt, a white vest.
    im = new('#d8d4cc', 12135, 3)
    fill(im, 0, 0, 7, 6, '#c84a3a')
    for y in (1, 3, 5):
        for x in range(7):
            dot(im, x, y, '#f0e6dc')
    fill(im, 8, 0, 16, 7, '#3e5a9a'); fill(im, 3, 8, 11, 13, '#f2f0ea'); fill(im, 11, 9, 16, 16, '#e8c040')
    fill(im, 0, 12, 4, 16, '#6aa0c8')
    for x in range(16):
        dot(im, x, 7, '#a8a49a')
    return im


def sofa():
    # The sofa's covering: a worn rose-colored velour, its nap rubbed flat in places.
    im = new('#a86a62', 12136, 3); rnd = random.Random(12137)
    for _ in range(14):
        dot(im, rnd.randrange(16), rnd.randrange(16), '#b87e74')
    for _ in range(6):
        dot(im, rnd.randrange(16), rnd.randrange(16), '#8e5650')
    return im


def sofa_cushion():
    im = sofa()
    frame(im, '#bc8278', '#7e4a44')
    for x in (5, 10):
        dot(im, x, 8, '#7e4a44')
    return im


def storybook():
    # A picture book's corner: a bright glossy cover with a red border, part of a big yellow sun and the curl of a green hill.
    im = new('#5aa0d8', 12138, 2)
    for i in range(16):
        dot(im, i, 0, '#c8302c'); dot(im, i, 1, '#c8302c'); dot(im, 0, i, '#c8302c'); dot(im, 1, i, '#c8302c')
    fill(im, 2, 10, 16, 16, '#6ab048')
    for x, y in ((4, 4), (5, 4), (6, 4), (4, 5), (5, 5), (6, 5), (5, 3), (5, 6), (3, 5), (7, 5)):
        dot(im, x, y, '#f4d040')
    for x in range(9, 14):
        dot(im, x, 6, '#f6f2e6')
    return im


def chest_wood():
    # The blanket chest: dark-stained elm, dulled with the cellar's damp, iron corners.
    im = plank(12139, '#5a3e2a', seams=(5, 10))
    for x, y in ((0, 0), (1, 0), (0, 1), (15, 0), (14, 0), (15, 1), (0, 15), (1, 15), (0, 14), (15, 15), (14, 15), (15, 14)):
        dot(im, x, y, '#2a2a2c')
    return im


def chest_lid():
    im = chest_wood()
    dot(im, 7, 13, '#a8843a'); dot(im, 8, 13, '#a8843a'); dot(im, 7, 14, '#2a2a2c'); dot(im, 8, 14, '#2a2a2c')
    return im


def tartan():
    # A folded tartan blanket: red and green, crossed with dark lines and a yellow thread.
    im = new('#a8302c', 12140, 2)
    for i in range(16):
        for j in range(16):
            if i % 8 in (2, 3) or j % 8 in (2, 3):
                dot(im, i, j, '#2a5a3a')
            if i % 8 == 6 or j % 8 == 6:
                dot(im, i, j, '#1a2a3a')
            if i % 8 == 0 and j % 8 == 0:
                dot(im, i, j, '#e8c040')
    return im


def tartan_fold():
    # The blanket's folded edge, seen from the side: its layers.
    im = tartan()
    for y in range(1, 16, 3):
        for x in range(16):
            dot(im, x, y, '#5a1a18')
    return im


def lamp_table():
    return plank(12141, '#e4dcc8')


def lamp_base():
    # A glazed pottery base, rose pink.
    im = new('#d89aa0', 12142, 3)
    for y in range(16):
        dot(im, 1, y, '#ecc2c6')
    return im


def shade_fabric(lit):
    # The pleated fabric shade, glowing warm with the bulb in it (0), or gray with it out (1).
    base = '#f4d698' if lit else '#a8a49a'
    im = new(base, 12143 + lit, 2)
    for x in range(0, 16, 2):
        for y in range(16):
            dot(im, x, y, shade(base, -10 if lit else -12))
    for x in range(16):
        dot(im, x, 0, shade(base, -34)); dot(im, x, 15, shade(base, -34))
    return im


def bulb(lit):
    base = '#fff4c8' if lit else '#b4b0a4'
    im = new(base, 12145 + lit, 2)
    for x, y in ((5, 5), (6, 5), (5, 6)):
        dot(im, x, y, '#ffffff' if lit else '#d4d0c8')
    return im


def socket():
    im = new('#a88a52', 12147, 3)
    for x in range(16):
        dot(im, x, 4, '#7a6236'); dot(im, x, 9, '#7a6236')
    return im


# ------------------------------------------------------------------------------------------------ textures: the drawing on the wall
def wall_drawing(holding):
    # The sheet hung on the wall: crayon on cheap paper. The tall dark-blue figure with the huge round head and the wide red smile,
    # arms too long, legs too short, holding hands with a small stick figure; his other hand hanging empty, or (holding) holding a
    # little red box of crayons, their tips showing. The element shows columns and rows 1 to 14; the bottom two rows are left clear
    # for the name written there in the game.
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    fill(im, 1, 1, 15, 15, PAPER)
    rnd = random.Random(12148)
    for _ in range(10):
        dot(im, rnd.randrange(1, 15), rnd.randrange(1, 13), '#ebe5d4')
    blue, edge, red = CRAYON_BLUE, CRAYON_LINE, '#d0302a'
    # His head: huge and round, outlined, the outline gone past itself at the top and one side as a child's does.
    head = ['..DDDDD..',
            '.DBBBBBD.',
            'DBBkBkBBD',
            'DBBBBBBBD',
            'DBrBBBrBD',
            'DBBrrrBBD',
            '.DBBBBBD.',
            '..DDDDD..']
    for j, row in enumerate(head):
        for i, ch in enumerate(row):
            if ch != '.':
                dot(im, 2 + i, 1 + j, {'D': edge, 'B': blue, 'k': '#141418', 'r': red}[ch])
    dot(im, 9, 1, edge); dot(im, 11, 4, edge)
    # A stick of a body and short legs.
    for y in (9, 10):
        dot(im, 6, y, blue)
    for x, y in ((5, 11), (7, 11), (5, 12), (7, 12)):
        dot(im, x, y, blue)
    # Arms too long: one hanging down nearly to the floor, one out to the little figure's hand.
    for x, y in ((5, 9), (4, 10), (3, 11)):
        dot(im, x, y, blue)
    for x, y in ((7, 9), (8, 9), (9, 9), (10, 9)):
        dot(im, x, y, blue)
    if holding:
        # In his free hand, a little red box of crayons, a yellow and a green tip showing from it.
        for x, y in ((1, 11), (2, 11), (1, 12), (2, 12)):
            dot(im, x, y, '#c8302c')
        dot(im, 1, 10, '#f0c020'); dot(im, 2, 10, '#4aa040')
    else:
        # Empty: the hand hanging open, its fingers drawn as lines.
        dot(im, 2, 12, blue); dot(im, 1, 12, edge); dot(im, 3, 12, edge)
    # The little stick figure he holds by the hand: a ring of a head, a line of a body, its arm up to his.
    graphite = '#3a3a3e'
    for x, y in ((11, 6), (12, 6), (13, 6), (11, 7), (13, 7), (11, 8), (12, 8), (13, 8), (12, 9), (12, 10), (11, 9), (13, 10),
                 (11, 11), (10, 12), (13, 11), (14, 12)):
        dot(im, x, y, graphite)
    return im


def paper_back():
    im = new('#ece6d4', 12149, 1)
    return im


def textures():
    faces = {
        'table_top': table_top(), 'table_wood': plank(12150, PINE), 'supper': plate(0), 'supper_half': plate(1), 'supper_crumbs': plate(2),
        'china': china(), 'milk': milk(), 'spill': spill(), 'chair_paint': chair_paint(), 'cushion': cushion(), 'tape': tape(),
        'cupboard_front': cupboard_front(), 'cupboard_side': cupboard_side(), 'counter': counter(), 'counter_edge': counter_edge(),
        'enamel': enamel(), 'basin': basin(), 'dirty_plate': dirty_plate(), 'water': water(), 'stream': stream(),
        'fridge': fridge_enamel(), 'fridge_low': fridge_low(), 'fridge_top': fridge_top(), 'chrome': chrome(),
        'magnet_red': magnet('#c8302c', 12151), 'magnet_yellow': magnet('#e8c030', 12152), 'magnet_green': magnet('#4a9a48', 12153),
        'fridge_drawing': fridge_drawing(False), 'fridge_drawing_scribbled': fridge_drawing(True),
        'bath': bath(), 'bath_inner': bath_inner(), 'bath_water': water(12154, '#9ac4d4'),
        'bed_paint': bed_paint(), 'quilt': quilt(), 'kid_pillow': kid_pillow(), 'sheet': sheet(),
        'wardrobe_paint': wardrobe_paint(), 'wardrobe_door_low': wardrobe_door(0), 'wardrobe_door_top': wardrobe_door(1), 'dark': dark(),
        'shoe_red': shoe('#a8302c', 12155), 'shoe_brown': shoe('#6a4226', 12156), 'boot_blue': shoe('#4a6a9a', 12157),
        'dress': garment('#e8c040', 12158, 'spots'), 'coat': garment('#8a3a3a', 12159, ''), 'shirt': garment('#6aa0c8', 12160, 'stripes'),
        'hall_wood': hall_wood(), 'note': note(), 'pad_sheet': pad_sheet(),
        'wicker': wicker(), 'clothes': clothes(), 'sofa': sofa(), 'sofa_cushion': sofa_cushion(), 'storybook': storybook(),
        'chest_wood': chest_wood(), 'chest_lid': chest_lid(), 'tartan': tartan(), 'tartan_fold': tartan_fold(),
        'lamp_table': lamp_table(), 'lamp_base': lamp_base(), 'shade_lit': shade_fabric(1), 'shade_unlit': shade_fabric(0),
        'bulb_lit': bulb(1), 'bulb_unlit': bulb(0), 'socket': socket(),
        'drawing_empty': wall_drawing(False), 'drawing_holding': wall_drawing(True), 'paper_back': paper_back(),
    }
    return {f'block/he_did_it/{k}.png': v for k, v in faces.items()}


# ------------------------------------------------------------------------------------------------ models
element = cold.element


def model(elements, textures, particle):
    def where(v):
        return v if ':' in v else P + v
    return {'ambientocclusion': False, 'textures': {**{k: where(v) for k, v in textures.items()}, 'particle': where(particle)},
            'elements': elements, 'render_type': 'minecraft:cutout'}


def glowing(e):
    """A face that gives light (a lit shade, a lit bulb) is drawn without the side's shadow."""
    e['shade'] = False
    return e


def table_model(supper=None, laid=False, spilt=False):
    # A cell of the kitchen table: the scrubbed top at twelve, an apron under its edge, four turned legs; a place laid toward its
    # north edge, where the chair is.
    t = {'w': 'table_wood', 'o': 'table_top', 'p': 'china', 's': supper or 'supper', 'f': C + 'metal', 'm': 'milk', 'l': 'spill'}
    e = [element([0, 11, 0], [16, 12, 16], {'all': 'w', 'up': 'o'}),
         element([0.5, 9.5, 0.5], [15.5, 11, 1.5], {'all': 'w'}), element([0.5, 9.5, 14.5], [15.5, 11, 15.5], {'all': 'w'})]
    for x, z in ((1, 1), (13, 1), (1, 13), (13, 13)):
        e.append(element([x, 0, z], [x + 2, 9.5, z + 2], {'all': 'w'}))
    if supper:
        # The plate: its round picture laid over a thin disc of china, a heap of potato standing up off it.
        e += [element([4, 12, 3], [12, 12.5, 11], {'up': 's', 'north': 'p', 'south': 'p', 'east': 'p', 'west': 'p'},
                      uv={'up': FULL, 'north': [4, 1, 12, 1.5], 'south': [4, 1, 12, 1.5], 'east': [3, 1, 11, 1.5], 'west': [3, 1, 11, 1.5]})]
        if supper == 'supper':
            e.append(element([6, 12.5, 5], [8, 13.5, 7], {'all': 's'}, uv={'up': [4, 4, 8, 8], 'north': [4, 5, 8, 6],
                     'south': [4, 5, 8, 6], 'east': [4, 5, 8, 6], 'west': [4, 5, 8, 6]}))
        # The fork beside it.
        e.append(element([12.5, 12, 4], [13.2, 12.3, 10], {'all': 'f'}))
    if laid and not spilt:
        # A cup of milk beyond the plate.
        e.append(element([2, 12, 11.5], [4.5, 15, 14], {'north': 'p', 'south': 'p', 'east': 'p', 'west': 'p', 'up': 'm', 'down': 'p'}))
    if spilt:
        # The cup on its side, its mouth to the north, and the milk out of it, widening across the boards to the edge and over it, and
        # a pool of it on the floor.
        e += [element([9.5, 12, 12.5], [12, 14.5, 15.5], {'south': 'p', 'east': 'p', 'west': 'p', 'up': 'p', 'down': 'p', 'north': 'm'}),
              element([0, 12, 0], [16, 12.1, 16], {'up': 'l'}, uv={'up': FULL}),
              element([5, 6, -0.1], [6.2, 12.1, 0], {'north': 'm', 'south': 'm'}),
              element([3, 0, -2.5], [8, 0.1, 0], {'up': 'm'}, uv={'up': [3, 0, 8, 2.5]})]
    return model(e, t, 'table_top')


def chair_model(stage):
    # A painted kitchen chair: seat at eight, four legs with a stretcher, the back's two posts and three rails at the south.
    t = {'w': 'chair_paint', 'c': 'cushion', 'd': 'fridge_drawing', 't': 'tape', 'b': 'paper_back'}
    e = [element([3, 8, 3], [13, 9, 13], {'all': 'w'})]
    for x, z in ((3, 3), (11.5, 3), (3, 11.5), (11.5, 11.5)):
        e.append(element([x, 0, z], [x + 1.5, 8, z + 1.5], {'all': 'w'}))
    e += [element([4.5, 3, 3.5], [11.5, 4, 4.5], {'all': 'w'}), element([4.5, 3, 11.5], [11.5, 4, 12.5], {'all': 'w'}),
          element([3, 9, 11.5], [4.5, 17, 13], {'all': 'w'}), element([11.5, 9, 11.5], [13, 17, 13], {'all': 'w'}),
          element([4.5, 14.5, 11.75], [11.5, 16.5, 12.75], {'all': 'w'}), element([4.5, 11, 11.75], [11.5, 12, 12.75], {'all': 'w'})]
    if stage == 1:
        e.append(element([3.5, 9, 3.5], [12.5, 10.5, 11.5], {'all': 'c'}))
    if stage == 2:
        # His picture, taped to the back of the backrest by its corners, out toward whoever comes up behind his chair.
        e += [element([4.5, 9.25, 12.75], [11.5, 16.25, 12.85], {'south': 'd', 'north': 'b'}, uv={'south': FULL}),
              element([4.5, 15.75, 12.85], [5.75, 16.5, 12.95], {'south': 't', 'north': 't'}),
              element([10.25, 15.75, 12.85], [11.5, 16.5, 12.95], {'south': 't', 'north': 't'})]
    return model(e, t, 'chair_paint')


def sink_model(stage):
    # The cupboard under, the counter round a basin four deep, the tap at the back with its two handles.
    plates, running = stage in (1, 3), stage in (2, 3)
    t = {'c': 'cupboard_front', 's': 'cupboard_side', 'k': 'counter', 'g': 'counter_edge', 'e': 'enamel', 'b': 'basin', 'm': C + 'metal',
         'h': 'chrome', 'p': 'dirty_plate', 'q': 'china', 'w': 'water', 'r': 'stream'}
    e = [element([1, 0, 2], [15, 11, 16], {'all': 's', 'north': 'c'}, uv={'north': [1, 5, 15, 16]}),
         element([0.5, 11, 1.5], [15.5, 15, 4], {'north': 'g', 'up': 'k', 'south': 'e', 'east': 's', 'west': 's', 'down': 's'},
                 uv={'north': [0.5, 0, 15.5, 4]}),
         element([0.5, 11, 12], [15.5, 15, 16], {'up': 'k', 'north': 'e', 'east': 's', 'west': 's', 'south': 's'}),
         element([0.5, 11, 4], [3, 15, 12], {'up': 'k', 'east': 'e', 'west': 's'}),
         element([13, 11, 4], [15.5, 15, 12], {'up': 'k', 'west': 'e', 'east': 's'}),
         element([3, 11, 4], [13, 11.25, 12], {'up': 'b'}),
         element([7, 15, 13], [9, 18, 14.5], {'all': 'm'}), element([7.25, 17, 9.5], [8.75, 18, 13], {'all': 'm'}),
         element([7.25, 16.25, 9.5], [8.75, 17, 10.5], {'all': 'm'}),
         element([4.5, 15, 13], [5.5, 16.5, 14], {'all': 'h'}), element([10.5, 15, 13], [11.5, 16.5, 14], {'all': 'h'})]
    if plates:
        # Supper's plates stacked to soak, one leaning up against the side, a cup on its side.
        for i, y in enumerate((11.25, 11.75, 12.25)):
            e.append(element([4 + i * .5, y, 5 + i * .25], [10.5 + i * .5, y + .5, 11 + i * .25], {'all': 'q', 'up': 'p'}, uv={'up': FULL}))
        e += [element([4.5, 11.25, 11], [10.5, 15.5, 11.5], {'all': 'q', 'north': 'p'}, uv={'north': FULL}),
              element([11, 11.25, 6], [12.75, 13.25, 8], {'all': 'q'})]
    if running:
        # The tap running: a column from the spout to the water standing in the basin.
        level = 12.5 if plates else 13.5
        e += [element([7.5, level, 9.75], [8.5, 16.25, 10.25], {'north': 'r', 'south': 'r', 'east': 'r', 'west': 'r'}),
              element([3, 11.25, 4], [13, level, 12], {'up': 'w'})]
    return model(e, t, 'enamel')


def fridge_model(stage):
    # The old cream fridge, standing out from the wall: the lower half with its kick grille, the upper rounded over with the handle
    # and Bea's drawing held to the door by three magnets.
    t = {'f': 'fridge', 'l': 'fridge_low', 'u': 'fridge_top', 'h': 'chrome', 'd': 'fridge_drawing' if stage < 2 else 'fridge_drawing_scribbled',
         'r': 'magnet_red', 'y': 'magnet_yellow', 'g': 'magnet_green'}
    if stage == 0:
        return model([element([1, 0, 2], [15, 16, 16], {'all': 'f', 'north': 'l'}, uv={'north': FULL})], t, 'fridge')
    e = [element([1, 0, 2], [15, 13, 16], {'all': 'f', 'north': 'u'}, uv={'north': [0, 3, 16, 16]}),
         element([1.5, 13, 2.5], [14.5, 14, 15.5], {'all': 'f'}), element([2.5, 14, 3.5], [13.5, 14.5, 14.5], {'all': 'f'}),
         element([12.5, 2, 1.25], [13.5, 8, 2], {'all': 'h'}),
         element([3, 1.5, 1.85], [11.5, 10, 2], {'north': 'd'}, uv={'north': FULL})]
    for x, y, c in ((3.25, 8.75, 'r'), (10, 8.75, 'y'), (6.5, 1.75, 'g')):
        e.append(element([x, y, 1.35], [x + 1.25, y + 1, 1.85], {'all': c}))
    return model(e, t, 'fridge')


def bath_model(stage):
    # The white tub, two cells long: high sides and an inside floor, the end wall at the south for the tap end and at the north for the
    # far end. The tap end's mixer is on its wall, and running (2) a column falls to the water filling the tub.
    tap = stage % 2 == 0
    t = {'b': 'bath', 'i': 'bath_inner', 'w': 'bath_water', 'r': 'stream', 'h': 'chrome'}
    e = [element([0, 0, 0], [1.5, 9, 16], {'all': 'b', 'east': 'i'}), element([14.5, 0, 0], [16, 9, 16], {'all': 'b', 'west': 'i'}),
         element([1.5, 0, 0], [14.5, 1.5, 16], {'all': 'b', 'up': 'i'})]
    if tap:
        e.append(element([1.5, 0, 14.5], [14.5, 9, 16], {'all': 'b', 'north': 'i'}))
        e += [element([7, 6.5, 12.5], [9, 7.5, 14.5], {'all': 'h'}), element([7.25, 6, 12.5], [8.75, 6.5, 13.25], {'all': 'h'}),
              element([4.5, 9, 14.75], [5.5, 10.5, 15.75], {'all': 'h'}), element([10.5, 9, 14.75], [11.5, 10.5, 15.75], {'all': 'h'})]
    else:
        e.append(element([1.5, 0, 0], [14.5, 9, 1.5], {'all': 'b', 'south': 'i'}))
    if stage >= 2:
        far = 14.5 if tap else 16
        near = 0 if tap else 1.5
        e.append(element([1.5, 1.5, near], [14.5, 4.5, far], {'up': 'w'}))
        if tap:
            e.append(element([7.5, 4.5, 12.6], [8.5, 6, 13.15], {'north': 'r', 'south': 'r', 'east': 'r', 'west': 'r'}))
    return model(e, t, 'bath')


def kid_bed_model(stage):
    # Bea's little bed: a white-painted frame, the mattress under the starry quilt, its sides hanging over; at the head (0) the
    # quilt turned back from the pillow and the headboard with its rounded top, at the foot (1) a lower footboard.
    head = stage == 0
    t = {'w': 'bed_paint', 'q': 'quilt', 's': 'sheet', 'p': 'kid_pillow'}
    e = [element([0.5, 1.5, 0], [15.5, 3, 16], {'all': 'w'})]
    if head:
        e += [element([0.5, 3, 0], [15.5, 6, 9], {'all': 's', 'up': 'q', 'north': 'q', 'east': 'q', 'west': 'q'}),
              element([0.25, 3, 0], [15.75, 6.1, 8], {'east': 'q', 'west': 'q'}),
              element([0.5, 3, 9], [15.5, 5.5, 14.5], {'all': 's'}),
              element([0.5, 6, 8], [15.5, 6.5, 9.5], {'all': 's', 'up': 's'}),
              element([3, 5.5, 10], [13, 8, 14], {'all': 'p'}),
              element([0, 0, 14.5], [1.5, 14, 16], {'all': 'w'}), element([14.5, 0, 14.5], [16, 14, 16], {'all': 'w'}),
              element([1.5, 3, 14.75], [14.5, 12, 15.75], {'all': 'w'}), element([3, 12, 14.75], [13, 13, 15.75], {'all': 'w'}),
              element([0, 0, 0], [1.5, 1.5, 1.5], {'all': 'w'}), element([14.5, 0, 0], [16, 1.5, 1.5], {'all': 'w'})]
    else:
        e += [element([0.5, 3, 1.25], [15.5, 6, 16], {'all': 'q'}),
              element([0.25, 2, 1.25], [15.75, 6.1, 16], {'east': 'q', 'west': 'q'}),
              element([0, 0, 0], [1.5, 9, 1.5], {'all': 'w'}), element([14.5, 0, 0], [16, 9, 1.5], {'all': 'w'}),
              element([1.5, 3, 0.25], [14.5, 8, 1.25], {'all': 'w'}),
              element([0, 0, 14.5], [1.5, 1.5, 16], {'all': 'w'}), element([14.5, 0, 14.5], [16, 1.5, 16], {'all': 'w'})]
    return model(e, t, 'quilt')


def wardrobe_model(stage):
    # The painted wardrobe, two blocks, its door a single panel hung on the west: shut (0, 1), or standing open on its hinge (2, 3),
    # dark inside, with her shoes on the floor of it (bottom) and her clothes on the rail (top).
    top, open_ = stage % 2 == 1, stage >= 2
    t = {'w': 'wardrobe_paint', 'd': 'wardrobe_door_top' if top else 'wardrobe_door_low', 'k': 'dark', 'r': 'shoe_red',
         'b': 'shoe_brown', 'u': 'boot_blue', 'x': 'dress', 'c': 'coat', 's': 'shirt', 'h': 'chrome'}
    if not open_:
        e = [element([1, 0, 2], [15, 14 if top else 16, 16], {'all': 'w', 'north': 'd'}, uv={'north': [0, 2, 16, 16] if top else FULL})]
        if top:
            e.append(element([0.5, 14, 1.5], [15.5, 16, 16], {'all': 'w'}))
        else:
            e.append(element([0.5, 0, 1.5], [15.5, 1.5, 16], {'all': 'w'}))
        return model(e, t, 'wardrobe_paint')
    height = 14 if top else 16
    e = [element([1, 0, 15], [15, height, 16], {'all': 'w', 'north': 'k'}),
         element([1, 0, 2], [2, height, 15], {'all': 'w', 'east': 'k'}), element([14, 0, 2], [15, height, 15], {'all': 'w', 'west': 'k'})]
    if top:
        e += [element([0.5, 14, 1.5], [15.5, 16, 16], {'all': 'w'}), element([2, 13, 2], [14, 14, 15], {'down': 'k'}),
              element([2, 11.5, 8.5], [14, 12, 9], {'all': 'h'})]
        # Her clothes on hangers: a yellow dress with white spots, a red coat, a striped top.
        for x0, x1, low, tex in ((3, 6, 2, 'x'), (6.5, 9.5, 4, 'c'), (10, 13, 6, 's')):
            e.append(element([x0, low, 7], [x1, 11.5, 10.5], {'all': tex}))
    else:
        e += [element([0.5, 0, 1.5], [15.5, 1.5, 16], {'all': 'w', 'up': 'k'})]
        # Her shoes on the floor of it: red ones with straps, brown school shoes, blue boots.
        for x0, z0, tex, h in ((2.5, 4, 'r', 2.5), (5.5, 5, 'b', 2.5), (9, 3.5, 'u', 5)):
            e += [element([x0, 1.5, z0], [x0 + 1.25, 1.5 + h, z0 + 3], {'all': tex}),
                  element([x0 + 1.5, 1.5, z0 + .5], [x0 + 2.75, 1.5 + h, z0 + 3.5], {'all': tex})]
    # The door, open out into the room on its hinge at the west edge.
    e.append(element([1.5, 0, 1], [14.5, height, 2], {'all': 'w', 'north': 'd', 'south': 'k'}, uv={'north': [1, 16 - height, 15, 16], 'south': [1, 16 - height, 15, 16]},
                     rotation={'origin': [1.5, 8, 2], 'axis': 'y', 'angle': 45}))
    return model(e, t, 'wardrobe_paint')


def hall_table_model(stage):
    # A narrow hall table against the wall, dark and polished; the parents' note (1), and beside it the sheet from the drawing pad (2).
    t = {'w': 'hall_wood', 'n': 'note', 'a': 'pad_sheet'}
    e = [element([1, 12, 9], [15, 13, 16], {'all': 'w'}), element([1.5, 10.5, 9.5], [14.5, 12, 15.5], {'all': 'w'})]
    for x, z in ((1.5, 9.5), (13.5, 9.5), (1.5, 14.5), (13.5, 14.5)):
        e.append(element([x, 0, z], [x + 1, 12, z + 1], {'all': 'w'}))
    if stage >= 1:
        e.append(element([2.5, 13, 10.5], [7.5, 13.25, 14.5], {'up': 'n', 'north': 'n', 'south': 'n', 'east': 'n', 'west': 'n'}, uv={'up': FULL}))
    if stage == 2:
        e.append(element([8.5, 13, 10], [14, 13.15, 15.5], {'up': 'a', 'north': 'a', 'south': 'a', 'east': 'a', 'west': 'a'}, uv={'up': FULL}))
    return model(e, t, 'hall_wood')


def laundry_model(stage):
    # The wicker basket, upright with the clothes heaped over its rim (0), or on its side by the wall, its mouth to the room and the
    # clothes tipped out of it across the floor (1).
    t = {'w': 'wicker', 'c': 'clothes', 'k': 'dark'}
    if stage == 0:
        e = [element([3, 0, 3], [13, 9, 13], {'all': 'w', 'up': 'c'}),
             element([4, 9, 4], [11, 10.5, 11], {'all': 'c'}), element([6, 10.5, 5], [9, 11.25, 9], {'all': 'c'}),
             element([2.5, 7.5, 7], [3, 8.5, 9], {'all': 'w'}), element([13, 7.5, 7], [13.5, 8.5, 9], {'all': 'w'})]
        return model(e, t, 'wicker')
    e = [element([3, 0, 8], [13, 0.5, 16], {'all': 'w', 'up': 'k'}), element([3, 7.5, 8], [13, 8, 16], {'all': 'w', 'down': 'k'}),
         element([3, 0.5, 8], [3.5, 7.5, 16], {'all': 'w', 'east': 'k'}), element([12.5, 0.5, 8], [13, 7.5, 16], {'all': 'w', 'west': 'k'}),
         element([3.5, 0.5, 15.5], [12.5, 7.5, 16], {'all': 'w', 'north': 'k'}),
         element([4, 0.5, 9], [12, 2, 15], {'all': 'c'}),
         element([1, 0, 1], [8, 0.75, 7], {'all': 'c'}), element([7, 0, 3], [13, 1, 9.5], {'all': 'c'}),
         element([10, 0, 0.5], [15, 0.5, 3.5], {'all': 'c'}), element([3, 0.75, 2], [6, 1.5, 5], {'all': 'c'})]
    return model(e, t, 'wicker')


def sofa_model(stage):
    # The sofa against the wall: its base, two seat cushions' worth to a cell, the back at the south, the arm at the end. The left end
    # (0, 2) has its arm at the east of the model, the right end (1) at the west.
    left = stage != 1
    t = {'s': 'sofa', 'c': 'sofa_cushion', 'b': 'storybook'}
    ax = (13, 16) if left else (0, 3)
    e = [element([0, 0, 1], [16, 5, 15], {'all': 's'}),
         element([0, 5, 11], [16, 14, 15], {'all': 's'}),
         element([ax[0], 5, 1], [ax[1], 11, 15], {'all': 's'}),
         element([3 if not left else 0, 5, 1.5], [16 if not left else 13, 7.5, 11], {'all': 'c'})]
    if stage == 2:
        # The corner of the picture book pushed under the cushion, showing at its front.
        e.append(element([5.5, 5, -0.5], [10, 5.75, 4], {'all': 'b'}, uv={'up': [0, 0, 4.5, 4.5], 'north': [0, 0, 4.5, 0.75]},
                         rotation={'origin': [8, 5, 2], 'axis': 'y', 'angle': 22.5}))
    return model(e, t, 'sofa')


def chest_model(stage):
    # The blanket chest in the cellar: shut (0); its lid up against the wall behind it, a folded tartan blanket in it (1), empty (2).
    t = {'w': 'chest_wood', 'l': 'chest_lid', 'k': 'dark', 't': 'tartan', 'f': 'tartan_fold'}
    if stage == 0:
        return model([element([1, 0, 3], [15, 9, 13], {'all': 'w'}), element([0.5, 9, 2.5], [15.5, 11, 13.5], {'all': 'w', 'north': 'l'},
                                                                                 uv={'north': [0.5, 12, 15.5, 14]})], t, 'chest_wood')
    e = [element([1, 0, 3], [15, 9, 4], {'all': 'w', 'south': 'k'}), element([1, 0, 12], [15, 9, 13], {'all': 'w', 'north': 'k'}),
         element([1, 0, 4], [2, 9, 12], {'all': 'w', 'east': 'k'}), element([14, 0, 4], [15, 9, 12], {'all': 'w', 'west': 'k'}),
         element([2, 0, 4], [14, 1, 12], {'up': 'k'}),
         element([0.5, 9, 13], [15.5, 20, 15], {'all': 'w'}, uv={'north': [0.5, 2.5, 15.5, 13.5], 'south': [0.5, 2.5, 15.5, 13.5],
                 'east': [1, 2.5, 3, 13.5], 'west': [13, 2.5, 15, 13.5]})]
    if stage == 1:
        e.append(element([2.5, 1, 4.5], [13.5, 7, 11.5], {'all': 'f', 'up': 't'}))
    return model(e, t, 'chest_wood')


def lamp_model(stage):
    # A little painted bedside table, and on it the lamp: a pink pottery base, the stem, a pleated fabric shade, lit (0) or out (1).
    lit = stage == 0
    t = {'w': 'lamp_table', 'b': 'lamp_base', 's': 'shade_lit' if lit else 'shade_unlit', 'm': C + 'metal'}
    e = [element([3, 7, 3], [13, 8, 13], {'all': 'w'}), element([3.5, 0, 3.5], [12.5, 7, 12.5], {'all': 'w'}),
         element([6.5, 8, 6.5], [9.5, 10, 9.5], {'all': 'b'}), element([7.5, 10, 7.5], [8.5, 11.5, 8.5], {'all': 'm'})]
    sides = {'north': 's', 'south': 's', 'east': 's', 'west': 's', 'up': 's', 'down': 's'}
    a, b = element([5, 11, 5], [11, 13, 11], sides), element([5.5, 13, 5.5], [10.5, 14.5, 10.5], sides)
    if lit:
        a, b = glowing(a), glowing(b)
    return model(e + [a, b], t, 'lamp_table')


def bulb_model(stage):
    # A bare bulb hanging from the ceiling on its flex: the brass holder and the pear of the glass, lit (0) or out (1).
    lit = stage == 0
    t = {'f': C + 'flex', 's': 'socket', 'g': 'bulb_lit' if lit else 'bulb_unlit'}
    g = [element([6.5, 9, 6.5], [9.5, 11.5, 9.5], {'all': 'g'}), element([7, 8.5, 7], [9, 9, 9], {'all': 'g'})]
    if lit:
        g = [glowing(x) for x in g]
    return model([element([7.5, 13, 7.5], [8.5, 16, 8.5], {'all': 'f'}), element([7, 11.5, 7], [9, 13, 9], {'all': 's'})] + g, t,
                 'bulb_lit' if lit else 'bulb_unlit')


def drawing_model(holding):
    # The sheet on the wall: fourteen pixels square, one thick, flat against the wall behind it (the south of the model), the drawing
    # out toward the room.
    t = {'d': 'drawing_holding' if holding else 'drawing_empty', 'b': 'paper_back'}
    return model([element([1, 1, 15], [15, 15, 16], {'north': 'd', 'south': 'b', 'east': 'b', 'west': 'b', 'up': 'b', 'down': 'b'},
                          uv={'north': [1, 1, 15, 15]})], t, 'drawing_empty')


def models():
    m = {'table_0': table_model(), 'table_1': table_model('supper', laid=True), 'table_2': table_model('supper', laid=True, spilt=True),
         'friends_place_1': table_model('supper'), 'friends_place_2': table_model('supper_half'), 'friends_place_3': table_model('supper_crumbs')}
    for s in range(3):
        m[f'chair_{s}'] = chair_model(s); m[f'hall_table_{s}'] = hall_table_model(s); m[f'chest_{s}'] = chest_model(s)
        m[f'fridge_{s}'] = fridge_model(s); m[f'sofa_{s}'] = sofa_model(s)
    for s in range(4):
        m[f'sink_{s}'] = sink_model(s); m[f'bath_{s}'] = bath_model(s); m[f'wardrobe_{s}'] = wardrobe_model(s)
    for s in range(2):
        m[f'kid_bed_{s}'] = kid_bed_model(s); m[f'laundry_{s}'] = laundry_model(s); m[f'lamp_{s}'] = lamp_model(s); m[f'bulb_{s}'] = bulb_model(s)
    m['drawing_empty'] = drawing_model(False); m['drawing_holding'] = drawing_model(True)
    return m


KINDS = ['table', 'friends_place', 'chair', 'sink', 'fridge', 'bath', 'kid_bed', 'wardrobe', 'hall_table', 'laundry', 'sofa', 'chest',
         'lamp', 'bulb']
STAGES = {'table': 3, 'friends_place': 4, 'chair': 3, 'sink': 4, 'fridge': 3, 'bath': 4, 'kid_bed': 2, 'wardrobe': 4, 'hall_table': 3,
          'laundry': 2, 'sofa': 3, 'chest': 3, 'lamp': 2, 'bulb': 2}
# His place bare is the table bare.
SAME = {'friends_place_0': 'table_0'}
STAGE_MAX = 4
FACING_Y = {'north': 0, 'east': 90, 'south': 180, 'west': 270}
NAMES = {'block.the_oldest_house.he_did_it_fitting': 'Family House Fitting', 'block.the_oldest_house.he_did_it_drawing': 'The Drawing'}


def files():
    out = {f'models/block/he_did_it/{k}.json': v for k, v in models().items()}
    variants = {}
    for kind in KINDS:
        for facing, y in FACING_Y.items():
            for stage in range(STAGE_MAX):
                drawn = f'{kind}_{stage if stage < STAGES[kind] else 0}'
                v = {'model': P + SAME.get(drawn, drawn)}
                if y:
                    v['y'] = y
                variants[f'facing={facing},kind={kind},stage={stage}'] = v
    out['blockstates/he_did_it_fitting.json'] = {'variants': variants}
    variants = {}
    for facing, y in FACING_Y.items():
        for holding in ('false', 'true'):
            v = {'model': P + ('drawing_holding' if holding == 'true' else 'drawing_empty')}
            if y:
                v['y'] = y
            variants[f'facing={facing},holding={holding}'] = v
    out['blockstates/he_did_it_drawing.json'] = {'variants': variants}
    return out


def main():
    args = argparse.ArgumentParser(description=__doc__); args.add_argument('--check', action='store_true'); check = args.parse_args().check
    images, data = textures(), files()
    ms = models()
    for key, obj in ms.items():
        for tex in obj['textures'].values():
            if tex.startswith(P):
                assert f'block/he_did_it/{tex[len(P):]}.png' in images, (key, tex)
            elif tex.startswith(C):
                assert (A / 'textures/block/cold_room' / (tex[len(C):] + '.png')).exists(), (key, tex)
    for state in data['blockstates/he_did_it_fitting.json']['variants'].values():
        assert f'models/block/he_did_it/{state["model"][len(P):]}.json' in data, state
    # Each stage a kind uses is drawn differently from the one before it, and the drawing's two hands differ.
    for kind, n in STAGES.items():
        for s in range(1, n):
            assert ms[f'{kind}_{s}'] != ms.get(f'{kind}_{s - 1}', ms['table_0']), (kind, s)
    assert images['block/he_did_it/drawing_empty.png'].tobytes() != images['block/he_did_it/drawing_holding.png'].tobytes()
    for rel, im in images.items():
        path = A / 'textures' / rel
        if check:
            with Image.open(path) as actual:
                assert actual.convert('RGBA').tobytes() == im.tobytes(), rel
        else:
            path.parent.mkdir(parents=True, exist_ok=True); im.save(path, optimize=True)
    for rel, obj in data.items():
        path = A / rel
        if check:
            assert json.loads(path.read_text()) == flicker.settled(obj), rel
        else:
            path.parent.mkdir(parents=True, exist_ok=True); path.write_text(flicker.dumps(obj, indent=2) + '\n')
    lang_path = A / 'lang/en_us.json'; lang = json.loads(lang_path.read_text())
    if check:
        for key, name in NAMES.items():
            assert lang.get(key) == name, key
    else:
        lang.update(NAMES); lang_path.write_text(flicker.dumps(lang, indent=2, ensure_ascii=False) + '\n')
    print(('Verified' if check else 'Drew') + f' He Did It: {len(images)} textures, {len(data)} models and states.')


if __name__ == '__main__':
    main()

"""He Did It (docs/design/specs/2026-12-13-he-did-it-design.md): the family house's fittings (HeDidItBlock), drawn facing north,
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

The house itself (hdi_*, HeDidItRegistry.MATERIAL_NAMES and its stairs, slab and door): each room papered, tiled or painted of its
own, its skirting and top course, a swirled plaster ceiling, the hall's varnished boards, the landing's and stairs' fitted carpet, the
living room's patterned carpet, Bea's painted boards, the kitchen's quarry-tile vinyl, the bathroom's cushioned vinyl, the cellar's
whitewashed brick, concrete floor and joisted ceiling and its painted steps; outside, the house's brick, its clay roof tiles and the
red-tiled front steps. Each material is drawn from one repeat in up to eight looks, the plain one laid most and the marked ones now
and then (OFTEN), every one listed in its block state, so the game picks among them by position. The doors are four-panel doors
painted white; the hall side of each (the side it faces) has a brass bolt high up.

The new fittings: TOILET (lid down 0, up 1), BASIN (dry 0, the tap running 1), TOWEL_RAIL (the towel on it 0, on the floor 1),
BANISTER (a run of spindles 0, the newel post 1), COATS (the hall's rail by the front door 0, the cupboard's under the stairs 1),
VACUUM (the upright in the cupboard), WINDOW (the landing window's lower 0 and upper 1 halves, the evening outside), PENDANT (an opal
glass pendant light, lit 0 or out 1).

Helpers come from tools/draw_cold_room_art.py; every picture here is drawn here.
Writes the textures, the models and both block states, and the blocks' names. --check verifies everything.
"""
from pathlib import Path
import argparse
import json
import math
import random
import flicker
from PIL import Image
import draw_cold_room_art as cold
import tile_marks

ROOT = Path(__file__).resolve().parents[1]
A = ROOT / 'src/main/resources/assets/the_oldest_house'
NS = 'the_oldest_house:'
P = NS + 'block/he_did_it/'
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

# ------------------------------------------------------------------------------------------------ textures: the house itself
# The house's own shell (HeDidItRegistry.MATERIAL_NAMES, hdi_<name>): a family house on three floors, papered and painted room by
# room. Every wall, floor and ceiling has one repeat that runs on across all its looks, so neighbors join; the game picks one by position.
# 0.4.843: the looks had been laid as often one as another, and the marks on them (a crack, a nail, a pale square) could be counted in rows,
# each at the same spot of its block. The look laid most is plain now; what marks there are lie on further looks that turn up here and there
# (OFTEN), every one of another shape and at another place, and the ground under them is the same in all.
def tint(im, box, k):
    # Lighten (k > 0) or darken a rectangle of a picture, keeping its grain.
    x0, y0, x1, y1 = box; px = im.load()
    for y in range(max(0, y0), min(16, y1)):
        for x in range(max(0, x0), min(16, x1)):
            r, g, b, a = px[x, y]
            px[x, y] = (max(0, min(255, r + k)), max(0, min(255, g + k)), max(0, min(255, b + k)), a)


def paste_rows(im, src, y0, y1):
    for y in range(y0, y1):
        for x in range(16):
            im.putpixel((x, y), src.getpixel((x, y)))


def motif(im, rows, at, colors):
    # A part of a repeat, sign by sign; what runs out on one side comes in again on the other, where the next block goes on with it.
    for j, row in enumerate(rows):
        for i, sign in enumerate(row):
            if sign in colors:
                dot(im, (at[0] + i) % 16, (at[1] + j) % 16, colors[sign])


# A nail hole, and a wall rubbed by hands and shoulders: uneven patches a shade darker. As tile_marks.drawn takes them.
NAIL = ('n', '-'), {'n': -112, '-': -26}
RUBS = (('    ---  ', ' ------- ', '---------', ' ------  ', '   ----- ', '      -  '), ('  --     ', ' -----   ', '-------- ', '  -------', '    ---- '))


def nail(im, at):
    return tile_marks.drawn(im, at, *NAIL)


def rubbed(im, at, which, k):
    return tile_marks.drawn(im, at, RUBS[which], {'-': k})


SPRIG = ('..R..', '.rr..', '.rr.l', 'l.sl.', '.ls..', '..s..')


def hall_paper(v, lower=True):
    # The hall and landing paper: a small sprig repeat on cream, half-dropped so it runs on from block to block. Its looks: plain (0);
    # rubbed at hip height where hands go by (1, 2); a nail hole left where a picture hung (3). 0.4.843: the sprig is a bud between
    # its leaves; it had come out as a digit, and a seam and a paler square had stood in every fourth block. `lower`: with the lower of its two.
    im = new('#e4d8bc', 12201, 2)
    for at in ((2, 2), (10, 10))[:2 if lower else 1]:
        motif(im, SPRIG, at, {'s': '#8e976c', 'l': '#abb282', 'r': '#bb7a5e', 'R': '#ca9072'})
    for x, y in ((12, 4), (4, 12)):
        dot(im, x, y, '#d2c5a6'); dot(im, x + 1, y + 1, '#d2c5a6')
    if v == 1:
        im = rubbed(im, (4, 7), 0, -5)
    if v == 2:
        im = rubbed(im, (5, 3), 1, -5)
    if v == 3:
        im = nail(im, (10, 5))
    return im


def rail(v):
    # The hall's top course: the paper, a painted picture rail across it, the band above it painted cream; a picture hook left on (1, 2).
    im = hall_paper(0)
    band = new('#ece2cc', 12210, 1); paste_rows(im, band, 0, 4)
    for x in range(16):
        dot(im, x, 4, '#e2d8c0'); dot(im, x, 5, '#f8f2e4'); dot(im, x, 6, '#e6dcc6'); dot(im, x, 7, '#b4a88e')
    if v:
        x = (0, 5, 12)[v]
        dot(im, x, 6, '#d8b868'); dot(im, x, 7, '#a8843a'); dot(im, x, 8, '#8a6a2a'); dot(im, x + (1 if v == 1 else -1), 8, '#a8843a')
    return im


# What shoes and toys leave on a skirting board, by look: short smears, never two alike.
SCUFFS = (None, ((3, 13), ('  --.', ' .-  ')), ((9, 13), ('.-   ', '  -. ')))


def skirting(im, v):
    # A papered wall's bottom course: the room's paper, then the skirting board, gloss paint over a moulded top, a shadow where it
    # meets the floor. 0.4.843: the scuffs are faint smears in two looks of three; they had been black pairs, like dominoes laid along it.
    for x in range(16):
        dot(im, x, 10, shade(im.getpixel((x, 10)), -18)); dot(im, x, 11, '#fbf8f0'); dot(im, x, 12, '#e2ddd0')
    fill(im, 0, 13, 16, 16, '#efebe0')
    for x in range(16):
        dot(im, x, 15, '#b8b2a4')
    return tile_marks.drawn(im, *SCUFFS[v], {'-': -30, '.': -15}) if v and SCUFFS[v] else im


ROSES = (('.rL', 'rRr', 'gr.'), ('Lr.', 'rRr', '.rg'))


def sitting_paper(v):
    # The living room's paper: a soft sage with a cream trellis and a rose in each of its diamonds. Its looks: plain (0); rubbed behind
    # where the chairs stood (1, 2); a nail hole (3). 0.4.843: the roses have a leaf and lean by turns; they had been plus signs.
    im = new('#9eac88', 12230, 2)
    for y in range(16):
        for x in range(16):
            if (x + y) % 8 == 0 or (x - y) % 8 == 0:
                dot(im, x, y, '#bcc49e')
    for cx, cy in ((4, 0), (12, 0), (0, 4), (8, 4), (4, 8), (12, 8), (0, 12), (8, 12)):
        motif(im, ROSES[cy // 4 % 2], (cx - 1, cy - 1), {'r': '#b47868', 'R': '#c88a78', 'L': '#d29a86', 'g': '#84956c'})
    if v == 1:
        im = rubbed(im, (2, 6), 0, -5)
    if v == 2:
        im = rubbed(im, (5, 3), 1, -5)
    if v == 3:
        im = nail(im, (8, 7))
    return im


STAR = ('..Y..', 'yYYYy', '.yYy.', '.y.y.')


def bedroom_paper():
    # Bea's paper: pale sky blue with little yellow stars and white dots, and no mark on it: it was hung new for her. 0.4.843: the stars have
    # five points; they had been plus signs, with a moon that read as a letter, a cloud or a lifted seam in every other block.
    im = new('#c4d6ea', 12240, 2)
    for x, y in ((12, 4), (4, 12), (8, 8), (0, 0)):
        dot(im, x, y, '#eef4fa')
    for at in ((2, 3), (10, 11)):
        motif(im, STAR, at, {'y': '#ecc848', 'Y': '#fae68a'})
    return im


SCRIBBLES = (((6, 5), ('....r..r.', '.r.rr.rr.', '.rrr.rr.r', 'r.r..r..r')), ((6, 5), ('....r.r.r', '..rr.r.rr', '.r.rr.rr.', 'rr.r.rr..', 'r.r.r....')))


def bedroom_skirting(v):
    # The skirting in Bea's room, and in two looks a crayon scribble just above it, where she could reach: red, back and forth (1), and
    # green, a patch filled in (2).
    im = skirting(bedroom_paper(), 0)
    if v:
        at, rows = SCRIBBLES[v - 1]; motif(im, rows, at, {'r': ('#cc4038', '#5a9a58')[v - 1]})
    return im


ROSETTE = ('l.....l', '..bBb..', '.bBBBb.', '.BByBB.', '.bBBBb.', '..bBb..', 'l.....l')


def kitchen_tile(v):
    # The kitchen's glazed tiles, cream, two to a block each way, with the grout gone a little gray. Its looks: plain (0); one patterned
    # tile with a blue flower (1, 3); a hairline crack across one (2).
    im = new('#ece4cc', 12250, 1)
    for i in range(16):
        dot(im, i, 0, '#b8b09c'); dot(im, 0, i, '#b8b09c'); dot(im, i, 8, '#b8b09c'); dot(im, 8, i, '#b8b09c')
    for ox, oy in ((1, 1), (9, 1), (1, 9), (9, 9)):
        dot(im, ox + 1, oy + 1, '#fbf8ee'); dot(im, ox + 2, oy + 1, '#f6f2e4')
        for i in range(7):
            dot(im, ox + i, oy + 6, '#e4dcc4'); dot(im, ox + 6, oy + i, '#e4dcc4')
    if v in (1, 3):
        motif(im, ROSETTE, (9, 1) if v == 1 else (1, 9), {'B': '#3a5a9a', 'b': '#6a8ac0', 'l': '#d0dce8', 'y': '#e8c040'})
    if v == 2:
        im = tile_marks.drawn(im, (1, 10), ('.     ', '--    ', '  -   ', '  --. '), {'-': -36, '.': -18})
    return im


def kitchen_paint(v):
    # The kitchen's walls above the tiles: a warm yellow eggshell, roller-stippled. Its looks: plain (0); steam and grease gone into it, a
    # shade (1); a nail hole where a calendar hung (2); a hairline crack (3).
    im = new('#e2cf8a', 12260, 3)
    if v == 1:
        im = rubbed(im, (3, 6), 0, -5)
    if v == 2:
        im = nail(im, (10, 4))
    if v == 3:
        im = tile_marks.drawn(im, (4, 2), ('.   ', '-   ', ' -  ', ' -- ', '  - ', '  -.'), {'-': -30, '.': -15})
    return im


def kitchen_tile_top(v):
    # The top course of tiles: one row of them, a rounded edge tile along their top, the painted wall above.
    im = kitchen_paint(0)
    paste_rows(im, kitchen_tile((0, 2, 3)[v]), 8, 16)
    for x in range(16):
        dot(im, x, 6, '#f8f2e0'); dot(im, x, 7, '#cfc6ae'); dot(im, x, 5, shade(im.getpixel((x, 5)), -14))
    return im


DUCK = ('..yy..', '..yko.', 'y.yyy.', 'yYyyy.', '.ddd..')


def bath_tile(v):
    # The bathroom's small tiles, pale aqua, four to a row, white grout. Its looks: plain (0); one deeper blue tile among them (1, 3); a
    # duck sticker stuck on at bath height (2).
    im = new('#b4d4d0', 12270, 2)
    for i in range(16):
        for k in (0, 4, 8, 12):
            dot(im, i, k, '#e6eeea'); dot(im, k, i, '#e6eeea')
    for ox in (1, 5, 9, 13):
        for oy in (1, 5, 9, 13):
            dot(im, ox, oy, '#c8e2de')
    if v in (1, 3):
        x, y = (9, 5) if v == 1 else (5, 9)
        fill(im, x, y, x + 3, y + 3, '#6a9cb4'); dot(im, x, y, '#8ab8cc')
    if v == 2:
        motif(im, DUCK, (5, 5), {'y': '#f0c830', 'Y': '#f8dc60', 'd': '#d2a420', 'o': '#e07a20', 'k': '#2a2a2a'})
    return im


def bath_paint(v):
    # The bathroom walls above the tiles: pale green-white gloss; a run in it (1), a nail hole (2).
    im = new('#dde8e2', 12280, 2)
    if v == 1:
        im = tile_marks.drawn(im, (10, 4), ('. ', '- ', '- ', ' -', ' -', ' ='), {'.': -7, '-': -12, '=': -22})
    if v == 2:
        im = nail(im, (6, 5))
    return im


def bath_border(v):
    # The bathroom's border course: the small tiles below, a band of border tiles with a blue wave across them, the paint above.
    im = bath_paint(0)
    paste_rows(im, bath_tile(0), 9, 16)
    fill(im, 0, 3, 16, 9, '#f2f4f0')
    for x in range(16):
        crest = (6, 5, 4, 4, 5, 6, 7, 7)[x % 8]
        dot(im, x, 3, '#d2dad6'); dot(im, x, 9, '#e6eeea'); dot(im, x, crest, '#3a6a9a'); dot(im, x, crest + 1, '#7ba3c8')
    for x in (0, 8):
        for y in range(3, 9):
            dot(im, x, y, '#d2dad6')
    return im


# Where the plasterer's hand went round, by look: the middles of his swirls, those at the corners the same in every one.
SWIRLS = (((8, 8),), ((5, 10), (11, 4)), ((10, 9),))


def ceiling(v):
    # The ceilings: painted plaster finished in swirls, the way it was done when the house was done up: short strokes of the comb, each a
    # piece of a circle, laid round and round. 0.4.843: four fans had stood at the same places in every block like worn stamps, with a crack
    # and a yellowed square; the strokes lie close now and each wholly in its block, so that it is laid in all four turns. A crack in one (3).
    rnd = random.Random(12290 + v); im = new('#ece8de', 12290, 1); there = set()
    around = ((0, 0), (16, 0), (0, 16), (16, 16)) + SWIRLS[v % 3]
    for _ in range(400):
        x, y = rnd.uniform(0, 16), rnd.uniform(0, 16)
        cx, cy = min(around, key=lambda c: math.hypot(x - c[0], y - c[1])); r = math.hypot(x - cx, y - cy)
        a, way, long, stroke = math.atan2(y - cy, x - cx), rnd.choice((1, -1)), rnd.randint(3, 6), []
        for i in range(long * 3):
            p = math.floor(cx + math.cos(a + way * i / (3 * max(r, 1))) * r), math.floor(cy + math.sin(a + way * i / (3 * max(r, 1))) * r)
            if p not in stroke and len(stroke) < long:
                stroke.append(p)
        if r < 2 or not all(0 <= x < 16 and 0 <= y < 16 for x, y in stroke) or any((x + i, y + j) in there for x, y in stroke for i in (-1, 0, 1) for j in (-1, 0, 1)):
            continue
        there.update(stroke)
        for x, y in stroke:
            dot(im, x, y, shade(im.getpixel((x, y)), -6))
            if y < 15 and (x, y + 1) not in stroke:
                dot(im, x, y + 1, shade(im.getpixel((x, y + 1)), 4))
    return tile_marks.drawn(im, (4, 5), (' --      ', '   -     ', '   -     ', '    --  -', '      -- '), {'-': -30}) if v == 3 else im


# The boards of a floor, four to a block: how much each is lighter or darker than the rest, the same in every look, for a board runs on
# from block to block. And by look which boards end in it, and where: a board is longer than a block, so most looks have no end.
BOARD_TONES = (-5, 3, -2, 5)
BOARD_ENDS = ({}, {}, {1: 6}, {3: 10}, {0: 12}, {2: 2, 0: 6})


def boards_along(v, base, seed, across=False, ends=(-34, -38)):
    # Floorboards four pixels wide, each its own shade, the grain in faint runs along them. Across: they run the other way. 0.4.843: every
    # board of every block had had an end with two dark nails by it, which made ladder rungs of them; an end is in a further look with one.
    # `ends`: how much darker the gap and its nail are.
    im = new(base, seed, 1); rnd = random.Random(seed + 1 + v)
    for b, k in enumerate(BOARD_TONES):
        for along in range(16):
            for w in range(4):
                x, y = (b * 4 + w, along) if not across else (along, b * 4 + w)
                dot(im, x, y, shade(im.getpixel((x, y)), k) if w else shade(base, -44))
    tile_marks.grain(im, rnd, 12, [n for n in range(16) if n % 4], (-9, 5), across=across)
    for b, at in BOARD_ENDS[v].items():
        tile_marks.end(im, (b * 4 + 1, b * 4 + 3), at, *ends, across)
    return im


def hall_boards(v):
    # The hall's boards, honey-colored pine under old varnish, running the length of the hall.
    return boards_along(v, '#a8743e', 12300)


# Where the paint has gone from the edge of a board, by look: which row, how far along and how long.
BARE = {6: ((3, 3, 5), (2, 6, 1)), 7: ((9, 10, 3), (13, 2, 2))}


def bedroom_boards(v):
    # Bea's floor: boards painted a pale gray-cream, running across the room, in two looks the paint worn through to the wood along an edge.
    im = boards_along(v if v < 6 else 0, '#cfc6b0', 12350, across=True, ends=(-30, -24))
    for y, x0, long in BARE.get(v, ()):
        for x in range(x0, x0 + long):
            dot(im, x, y, '#bda889')
    return im


def landing_carpet(v):
    # The landing's fitted carpet, a heathered moss green, laid in all four turns. 0.4.843: forty flecks thrown down at random clotted into
    # blots that came back in every block, and a paler strip ran down one in four; the flecks are fewer, of closer tones and evenly strewn.
    im = new('#6c7454', 12400, 2)
    for i, (x, y) in enumerate(tile_marks.strewn(random.Random(12401 + v), 26, 2.2)):
        dot(im, x, y, ('#767e5c', '#636b4c', '#7a785a', '#686e44')[i % 4])
    return im


def stair_carpet():
    # The stairs' carpet: the landing's.
    return landing_carpet(0)


def stair_riser():
    # The risers between the treads: the same carpet in the shade of the step above, the brass stair rod across the foot of each.
    im = landing_carpet(1); tint(im, (0, 0, 16, 16), -8)
    for y in (6, 14):
        for x in range(16):
            dot(im, x, y, '#c8a048'); dot(im, x, y + 1, '#8a6a2a')
    return im


def sitting_carpet(v):
    # The living room's low-pile patterned carpet: a deep rust ground with a small gold lattice and a cream dot in each diamond, as
    # carpets in such houses were. Its looks: plain (0); a crayon dropped in the pile (1); a little red toy brick (2). 0.4.843: the lattice
    # has its lines; only their crossings had been drawn, and what had come of it was rows of bright dots.
    im = new('#8a3e2c', 12420, 2)
    for i, (x, y) in enumerate(tile_marks.strewn(random.Random(12421), 18, 2.5)):
        dot(im, x, y, ('#803928', '#934632')[i % 2])
    for y in range(16):
        for x in range(16):
            if (x + y) % 8 == 4 or (x - y) % 8 == 4:
                dot(im, x, y, '#b07a38' if (x + y) % 8 == (x - y) % 8 else '#9b5834')
            elif (x + y) % 8 == 0 and (x - y) % 8 == 0:
                dot(im, x, y, '#b88c5a')
    if v == 1:
        motif(im, ('bwwbt', ' ssss'), (9, 10), {'b': '#2e44a0', 'w': '#5a74cc', 't': '#1e2c6c', 's': '#6a2c20'})
    if v == 2:
        motif(im, ('RrRr', 'rrrr', 'dddd'), (4, 4), {'R': '#ee6a5e', 'r': '#d03a34', 'd': '#7a1a16'})
    return im


def kitchen_lino(v):
    # The kitchen floor: sheet vinyl printed as quarry tiles, terracotta in two shades, gray lines for grout. Its looks: plain (0); a scuff
    # where a chair is dragged (1, 3); a small scorch (2). 0.4.843: the two shades had shifted from look to look, and the pattern with them.
    im = new('#a65c3c', 12430, 2)
    for ty in (0, 8):
        for tx in (0, 8):
            tint(im, (tx, ty, tx + 8, ty + 8), 6 if (tx + ty) % 16 else -4)
    for i in range(16):
        dot(im, i, 0, '#8a7c6c'); dot(im, 0, i, '#8a7c6c'); dot(im, i, 8, '#8a7c6c'); dot(im, 8, i, '#8a7c6c')
    if v == 1:
        im = tile_marks.drawn(im, (2, 10), ('      -- ', '   ---   ', ' --      ', '-        '), {'-': 11})
    if v == 2:
        im = tile_marks.drawn(im, (10, 3), (' .. ', '.=-.', ' -= ', '  . '), {'.': -13, '-': -30, '=': -52})
    if v == 3:
        im = tile_marks.drawn(im, (9, 9), ('-     ', '--    ', ' --   ', '   -- ', '     -'), {'-': 11})
    return im


def bathroom_vinyl(v):
    # The bathroom floor: cushioned vinyl, small blue and cream checks in a white grid, quite unlike the kitchen's. Its looks: plain (0); a
    # few of the checks worn paler (1). 0.4.843: its blue marks had been drawn as plus signs, and a seam, a ring and a pale square lay on every other block.
    im = new('#e2dac4', 12440, 1)
    for y in range(16):
        for x in range(16):
            if x % 4 == 0 or y % 4 == 0:
                dot(im, x, y, '#f2eee2')
            elif (x // 4 + y // 4) % 2:
                dot(im, x, y, '#9bb0cc' if x % 4 == y % 4 == 2 else '#a9bbd2')
    if v == 1:
        tint(im, (9, 5, 12, 8), 9); tint(im, (5, 9, 8, 12), 12); tint(im, (9, 9, 12, 12), -5)
    return im


# The bricks whose whitewash has come off, by look: laid over the wall, = is the bare brick, - where the wash is only a film.
FLAKES = (None, ((2, 4), ('   -==- ', ' -=====-', '  -==-  ')), ((9, 1), (' -= ', '-==-')), ((6, 8), ('-==--  ', '=====-=', ' --===-')),
          ((2, 12), ('  ---- ', ' ------', '   --- ')), ((9, 4), ('   -- ', ' -===-', '  -==-')))


def cellar_brick(v):
    # The cellar's walls: brick under whitewash, the wash flaking off to the red underneath in places, the mortar courses showing.
    # The looks differ in where it has flaked. 0.4.843: the bare spots had been one small red square over and over, and a dashed line of damp
    # had run through one look in four.
    im = new('#d8d4c6', 12450, 2)
    for y in (3, 7, 11, 15):
        for x in range(16):
            dot(im, x, y, '#bab4a4')
    for row, y0 in enumerate((0, 4, 8, 12)):
        for x in ((5, 13) if row % 2 == 0 else (1, 9)):
            for y in range(y0, y0 + 3):
                dot(im, x, y, '#bab4a4')
    if v:
        at, rows = FLAKES[v]; motif(im, rows, at, {'=': '#9a5a44', '-': '#c2a596'})
    return im


# What has happened to a floor of poured concrete, by look: a crack that wanders, one shorter, oil gone into it, whitewash dripped on it.
CONCRETE_MARKS = (None, ((3, 5), ('  --      ', '-=  =-    ', '      ==  ', '        - ')), ((9, 3), ('-    ', '=    ', ' =   ', ' =-  ', '   = ', '   - ')),
                  ((4, 5), ('   ..   ', ' .oo.o. ', '.ooooo. ', ' .ooo.. ', '   .    ')), ((5, 4), (' v    ', '    w ', '  vw  ', '  w   ', '      ', '     v')))


def cellar_floor(v):
    # The cellar floor: bare concrete, laid in all four turns; a crack in one look (1) and a shorter one (2), an old oil stain (3), whitewash
    # dripped on another (4).
    im = new('#8c8880', 12460, 3)
    return tile_marks.drawn(im, *CONCRETE_MARKS[v], {'-': -14, '=': -30, '.': -8, 'o': -20, 'v': 20, 'w': 38}) if v else im


def cellar_joists(v):
    # The cellar's ceiling: the underside of the hall's floorboards with a joist across them, rough sawn. Two looks of other grain (0, 1), a
    # knot in a board (2), a nail come through beside the joist (3).
    im = new('#7a6448', 12470, 2); rnd = random.Random(12471 + v)
    for b, k in enumerate((-3, 4, 0, -5)):
        tint(im, (0, b * 4 + 1, 16, b * 4 + 4), k)
        for x in range(16):
            dot(im, x, b * 4, '#5a4832')
    tile_marks.grain(im, rnd, 10, [n for n in range(16) if n % 4], (-9, 6), across=True)
    if v == 2:
        im = tile_marks.drawn(im, (11, 9), ('.-- ', '-==-', ' --.'), {'.': -8, '-': -14, '=': -30})
    if v == 3:
        im = tile_marks.drawn(im, (3, 6), ('n', '-'), {'n': 34, '-': -26})
    joist = new('#6a5238', 12475, 2)
    tile_marks.grain(joist, rnd, 3, (7, 8), (-9, 6), long=(4, 8))
    for y in range(16):
        dot(im, 6, y, '#4a3a26'); dot(im, 9, y, '#4a3a26')
        for x in (7, 8):
            im.putpixel((x, y), joist.getpixel((x, y)))
    return im


def cellar_step():
    # The cellar stair's steps: concrete, a band of white paint along each edge so the step can be seen in the dark.
    im = new('#8a867e', 12480, 3)
    for x in range(16):
        dot(im, x, 0, '#e8e4d8'); dot(im, x, 1, '#d8d4c8')
        if x % 5 == 2:
            dot(im, x, 1, '#9a968e')
    return im


# How much each brick is darker or lighter than the rest, course by course, the same in every look: one of the second and fourth course runs
# on into the next block. By course: the brick from the left edge, the next, and the piece of the first again at the right edge.
BRICKS = ((-6, 4), (0, -9, 0), (7, -3), (-4, 5, -4))


def house_brick(v):
    # Outside: the house's brick, a warm orange-red laid in stretcher bond, the mortar pale. Each brick its own shade; one burnt darker in two
    # looks (1, 2), an air brick with its holes in one (3).
    im = new('#a8583a', 12490, 2)
    for row, y0 in enumerate((0, 4, 8, 12)):
        joints = (7, 15) if row % 2 == 0 else (3, 11)
        start = 0
        for n, j in enumerate(joints + (16,)):
            if start < 16:
                tint(im, (start, y0, j, y0 + 3), BRICKS[row][n])
            start = j + 1
        for x in joints:
            for y in range(y0, y0 + 3):
                dot(im, x, y, '#c8bca6')
        for x in range(16):
            dot(im, x, y0 + 3, '#c8bca6')
    if v in (1, 2):
        x0, x1, y0 = ((4, 11, 4), (0, 7, 8))[v - 1]; fill(im, x0, y0, x1, y0 + 3, '#84432f')
    if v == 3:
        fill(im, 8, 8, 15, 11, '#b0694a')
        for x in (9, 11, 13):
            dot(im, x, 9, '#4a2a20'); dot(im, x, 8, '#8a4c36')
    return im


# The shade of each roof tile, four to a course; in the second and fourth course the last runs on into the next block.
ROOF = ((-5, 3, -1, 6), (4, -6, 2, -2), (0, 5, -7, 2), (-3, 6, -1, 3))


def roof_tiles(v):
    # The roof: plain clay tiles, dark red-brown, laid in courses each half a tile over from the last, a little lichen on two looks (1, 3),
    # one tile slipped a little (2).
    im = new('#6e3a2a', 12500, 2)
    for row, y0 in enumerate((0, 4, 8, 12)):
        off = 0 if row % 2 == 0 else 2
        for tx, k in enumerate(ROOF[row]):
            tint(im, (off + tx * 4, y0, off + tx * 4 + 4, y0 + 4), k)
            tint(im, (off + tx * 4 - 16, y0, off + tx * 4 - 12, y0 + 4), k)
        for x in range(16):
            dot(im, x, y0 + 3, '#3a1e16'); dot(im, x, y0, shade(im.getpixel((x, y0)), 10))
        for tx in range(4):
            for y in range(y0, y0 + 3):
                dot(im, (off + tx * 4) % 16, y, '#4a2618')
    if v == 1:
        motif(im, ('  .g ', ' gGg.', '.gg. ', '     ', '  g. '), (9, 4), {'g': '#84805a', 'G': '#949266', '.': '#7a5a42'})
    if v == 3:
        motif(im, ('gG  ', '.gg.', '  . '), (3, 12), {'g': '#84805a', 'G': '#949266', '.': '#7a5a42'})
    if v == 2:
        for x in range(5, 8):
            dot(im, x, 8, '#4a2618'); dot(im, x, 11, '#6a3626'); dot(im, x, 12, '#3a1e16')
    return im


def front_step(v):
    # The front steps: red quarry tiles, four to a block, polished by years of feet; a little paler where everyone treads (1).
    im = new('#9c4232', 12510, 2)
    for tx, ty, k in ((0, 0, -3), (8, 0, 4), (0, 8, 5), (8, 8, -2)):
        tint(im, (tx, ty, tx + 8, ty + 8), k)
    for i in range(16):
        for k in (0, 8):
            dot(im, i, k, '#6a2a20'); dot(im, k, i, '#6a2a20')
    if v:
        im = tile_marks.drawn(im, (3, 3), ('   ---   ', ' -------  ', '--------- ', ' -------- ', '  -- ---- ', '     --   '), {'-': 5})
    return im


# ------------------------------------------------------------------------------------------------ textures: its doors
def door_half(top, hall):
    # The house's doors: four-panel doors painted white gloss, a brass knob. Its hall side (hall) has a brass barrel bolt high on the
    # latch side, out of a child's reach; the knob side is the right of the picture. Grubby fingermarks round the knob.
    im = new('#eee8da', 12520 + top * 2 + hall, 2)
    for y in range(16):
        dot(im, 0, y, '#d6d0c2'); dot(im, 15, y, '#d6d0c2')
    panels = ((2, 2, 7, 16), (9, 2, 14, 16)) if top else ((2, 0, 7, 12), (9, 0, 14, 12))
    for x0, y0, x1, y1 in panels:
        for x in range(x0, x1):
            if y0:
                dot(im, x, y0, '#c8c2b2')
            if y1 < 16:
                dot(im, x, y1 - 1, '#fbf8f0')
        for y in range(y0, y1):
            dot(im, x0, y, '#c8c2b2'); dot(im, x1 - 1, y, '#f8f4ea')
    if top:
        for x in range(16):
            dot(im, x, 0, '#d6d0c2')
    else:
        for x in range(16):
            dot(im, x, 15, '#bcb6a8')
        dot(im, 12, 1, '#c8a048'); dot(im, 13, 1, '#a88430'); dot(im, 12, 2, '#a88430'); dot(im, 13, 2, '#7a5e20')
        for x, y in ((11, 3), (13, 4), (14, 2)):
            dot(im, x, y, '#d0c8b4')
    if top and hall:
        # The bolt: a brass plate on the door, its barrel, the knob of the slide, and the keep on the frame's edge.
        for x in range(10, 15):
            dot(im, x, 5, '#c8a048'); dot(im, x, 7, '#8a6a2a')
        for x in range(10, 16):
            dot(im, x, 6, '#a88430')
        dot(im, 12, 4, '#c8a048'); dot(im, 12, 3, '#e0c070')
        dot(im, 15, 5, '#7a5e20'); dot(im, 15, 7, '#7a5e20')
    return im


# ------------------------------------------------------------------------------------------------ textures: the new fittings
def porcelain():
    im = new('#f4f4ee', 12530, 1)
    for i in range(16):
        dot(im, i, 0, '#ffffff'); dot(im, i, 15, '#dcdcd6')
    return im


def toilet_seat():
    # The toilet seen from above, its seat up: a white ring of the pan's rim round the water in the bowl.
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y in range(16):
        for x in range(16):
            d = ((x - 7.5) / 7.5) ** 2 + ((y - 8.5) / 8.5) ** 2
            if d <= 1:
                dot(im, x, y, '#f2f2ec')
            if d <= .45:
                dot(im, x, y, '#dcdcd6')
            if d <= .3:
                dot(im, x, y, '#9cc4d0' if y > 7 else '#e6e6e0')
    return im


def toilet_lid():
    # The lid down: an oval of white plastic, its hinge at the back.
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y in range(16):
        for x in range(16):
            d = ((x - 7.5) / 7.5) ** 2 + ((y - 8.5) / 8.5) ** 2
            if d <= 1:
                dot(im, x, y, '#f4f2ea' if d < .7 else '#dedad0')
    for x, y in ((5, 4), (6, 4), (4, 5)):
        dot(im, x, y, '#ffffff')
    return im


def basin_top():
    # The washbasin from above: a china rim round its bowl, the plughole, a bar of soap in the dish at the back.
    im = porcelain()
    for y in range(3, 14):
        for x in range(2, 14):
            if ((x - 7.5) / 5.5) ** 2 + ((y - 8) / 5) ** 2 <= 1:
                dot(im, x, y, '#e2e2dc')
    dot(im, 7, 9, '#6a6e72'); dot(im, 8, 9, '#4a4c50')
    fill(im, 11, 1, 14, 3, '#e8a8b8'); dot(im, 11, 1, '#f4c8d0')
    return im


def towel():
    # A bath towel, deep blue terry with two white stripes near its end, its loops catching the light.
    im = new('#3e6aa0', 12540, 4)
    for y in (11, 13):
        for x in range(16):
            dot(im, x, y, '#eef0f2')
    rnd = random.Random(12541)
    for _ in range(18):
        dot(im, rnd.randrange(16), rnd.randrange(11), '#5280b4')
    for x in range(0, 16, 2):
        dot(im, x, 15, '#2e5480')
    return im


def banister_paint():
    # The banister's spindles and newel post: white gloss, gone gray where small hands hold on.
    im = new('#f0ece2', 12550, 2)
    for y in range(16):
        dot(im, 0, y, '#fcfaf4'); dot(im, 15, y, '#d6d0c4')
    for x, y in ((5, 6), (6, 6), (5, 7), (9, 9)):
        dot(im, x, y, '#d8d2c4')
    return im


def handrail():
    # The handrail: mahogany-stained, polished by hands along its top.
    im = plank(12551, '#5e3622')
    for x in range(16):
        dot(im, x, 0, '#8a5a3a'); dot(im, x, 1, '#7a4c30')
    return im


def hook_board():
    # The coat rail's board, painted white like the woodwork, its brass hooks.
    im = new('#ece8dc', 12552, 2)
    for x in range(16):
        dot(im, x, 0, '#f8f6ee'); dot(im, x, 15, '#c8c2b4')
    return im


def raincoat():
    # A child's yellow raincoat, shiny, its seams darker and two toggles down the front.
    im = new('#ecc432', 12553, 3)
    for y in range(16):
        dot(im, 7, y, '#c49a1c'); dot(im, 8, y, '#f8dc68')
    for y in (4, 9):
        dot(im, 6, y, '#5a3a1c'); dot(im, 9, y, '#5a3a1c')
    for x, y in ((3, 2), (3, 3), (12, 6), (12, 7)):
        dot(im, x, y, '#fbe88a')
    return im


def coat_cloth(color, seed, weave=None):
    # A grown-up's coat: wool, a fold or two, its buttons; tweed flecked (weave).
    im = new(color, seed, 3)
    for y in range(16):
        dot(im, 4, y, shade(color, -14)); dot(im, 11, y, shade(color, -14))
    for y in (3, 8, 13):
        dot(im, 8, y, shade(color, -40))
    if weave:
        rnd = random.Random(seed + 1)
        for _ in range(30):
            dot(im, rnd.randrange(16), rnd.randrange(16), rnd.choice(weave))
    return im


def scarf():
    # A knitted scarf, red with white bands.
    im = new('#c0302c', 12560, 3)
    for y in range(16):
        if y % 6 in (2, 3):
            for x in range(16):
                dot(im, x, y, '#f0ece4')
        for x in range(0, 16, 2):
            dot(im, x, y, shade(im.getpixel((x, y)), -10))
    return im


def welly(color, seed):
    # Rubber boots, glossy, a paler band at the top and a dark sole.
    im = new(color, seed, 3)
    for x in range(16):
        dot(im, x, 0, shade(color, 30)); dot(im, x, 1, shade(color, 18)); dot(im, x, 14, '#2a2622'); dot(im, x, 15, '#1e1a18')
    for y in range(2, 13):
        dot(im, 3, y, shade(color, 26))
    return im


def vacuum_bag():
    # The upright vacuum's cloth bag, gray-blue, zipped up its front, a little dusty.
    im = new('#7a8aa0', 12570, 3)
    for y in range(16):
        dot(im, 8, y, '#5a6a80' if y % 2 else '#a8b0bc')
    for x, y in ((3, 12), (4, 13), (12, 11)):
        dot(im, x, y, '#9aa0a8')
    return im


def vacuum_body():
    # Its hood and base: red plastic, a chrome strip, the dark bumper at the bottom.
    im = new('#b8302a', 12571, 3)
    for x in range(16):
        dot(im, x, 3, '#d0d4d8'); dot(im, x, 4, '#9aa0a6'); dot(im, x, 14, '#2a2624'); dot(im, x, 15, '#1a1816')
    for x in range(16):
        dot(im, x, 0, '#d8524a')
    return im


def sky(half):
    # Out of the landing window, sixteen by thirty-two in two halves: the evening's last deep blue going to a dull orange glow at the
    # rooftops; the street's roofs dark against it, a chimney, a neighbor's window lit yellow, and the streetlamp's glow below.
    full = Image.new('RGBA', (16, 32), (0, 0, 0, 0))
    top, low = (34, 40, 86), (176, 112, 86)
    for y in range(32):
        t = min(1, y / 22)
        c = tuple(round(top[i] + (low[i] - top[i]) * t ** 1.6) for i in range(3))
        for x in range(16):
            full.putpixel((x, y), c + (255,))
    rnd = random.Random(12580)
    for _ in range(3):
        full.putpixel((rnd.randrange(16), rnd.randrange(8)), (200, 204, 220, 255))
    roof = [22, 22, 21, 20, 19, 19, 20, 21, 22, 23, 23, 22, 21, 21, 22, 23]
    for x in range(16):
        for y in range(roof[x], 32):
            full.putpixel((x, y), (30, 26, 34, 255))
    for y in range(16, 19):
        for x in (11, 12):
            full.putpixel((x, y), (30, 26, 34, 255))
    for y in range(25, 28):
        for x in range(4, 7):
            full.putpixel((x, y), (236, 200, 104, 255))
    full.putpixel((5, 25), (180, 146, 70, 255)); full.putpixel((5, 26), (180, 146, 70, 255)); full.putpixel((5, 27), (180, 146, 70, 255))
    for y in range(28, 32):
        for x in range(10, 16):
            d = ((x - 13) ** 2 + (y - 30) ** 2) ** .5
            if d < 3.2:
                full.putpixel((x, y), (232, 150, 70, 255) if d > 1.2 else (252, 214, 140, 255))
    # The glass catching the room's light: a pale streak across it.
    for i in range(5):
        x, y = 2 + i, 10 + i * 2
        r, g, b, a = full.getpixel((x, y)); full.putpixel((x, y), (min(255, r + 40), min(255, g + 40), min(255, b + 40), a))
    return full.crop((0, 0, 16, 16) if half else (0, 16, 16, 32))


def window_paint():
    im = new('#f2eee4', 12581, 2)
    for i in range(16):
        dot(im, i, 15, '#d2ccbe'); dot(im, 15, i, '#d2ccbe')
    return im


def curtain():
    # The landing curtains: cotton with a small orange-and-brown flower on cream, gathered into folds.
    im = new('#e6d8b8', 12582, 2)
    for x in range(16):
        for y in range(16):
            if x % 4 == 0:
                dot(im, x, y, '#cdbf9e')
            if x % 4 == 2:
                dot(im, x, y, '#f0e4c8')
    for cx, cy in ((2, 3), (10, 7), (6, 12), (14, 14)):
        for dx, dy in ((0, 0), (1, 0), (0, 1), (1, 1)):
            dot(im, cx + dx, cy + dy, '#d0783a')
        dot(im, cx + 1, cy + 2, '#7a5a2a')
    return im


def globe(lit):
    # The pendant lights upstairs and in the kitchen: an opal glass dome, glowing warm with the light on (0), milky gray off (1).
    base = '#fff0cc' if lit else '#cfcbc0'
    im = new(base, 12583 + lit, 2)
    for x in range(16):
        dot(im, x, 15, shade(base, -24)); dot(im, x, 0, shade(base, 10))
    for y in range(3, 8):
        dot(im, 4, y, '#ffffff' if lit else '#e2ded6')
    return im


def ceiling_rose():
    im = new('#f0ece2', 12585, 1)
    frame(im, '#f8f6ee', '#d4cec0')
    return im


def flex():
    # A light's flex: white cord, twisted.
    im = new('#ece8de', 12586, 2)
    for y in range(0, 16, 3):
        for x in range(16):
            dot(im, x, y, '#d4d0c4')
    return im


def metal():
    # Brushed steel for the cutlery, the lamp's stem, the taps' bodies.
    im = new('#a8acb2', 12587, 3)
    for y in range(0, 16, 2):
        for x in range(16):
            if (x + y) % 5 == 0:
                dot(im, x, y, '#c4c8cc')
    return im


MATERIAL_VARIANTS = {
    'hall_paper': hall_paper, 'hall_rail': rail, 'hall_skirting': lambda v: skirting(hall_paper(0, lower=False), v),
    'sitting_paper': sitting_paper, 'sitting_skirting': lambda v: skirting(sitting_paper(0), v),
    'bedroom_paper': lambda v: bedroom_paper(), 'bedroom_skirting': bedroom_skirting,
    'kitchen_tile': kitchen_tile, 'kitchen_tile_top': kitchen_tile_top, 'kitchen_paint': kitchen_paint,
    'bath_tile': bath_tile, 'bath_border': bath_border, 'bath_paint': bath_paint,
    'ceiling': ceiling, 'hall_boards': hall_boards, 'landing_carpet': landing_carpet, 'sitting_carpet': sitting_carpet,
    'bedroom_boards': bedroom_boards, 'kitchen_lino': kitchen_lino, 'bathroom_vinyl': bathroom_vinyl,
    'cellar_brick': cellar_brick, 'cellar_floor': cellar_floor, 'cellar_joists': cellar_joists,
    'house_brick': house_brick, 'roof_tiles': roof_tiles, 'front_step': front_step,
}
# How often each look of a material is laid beside the others: the plain ones first and most.
OFTEN = {
    'hall_paper': (20, 2, 2, 1), 'hall_rail': (16, 1, 1), 'hall_skirting': (8, 1, 1),
    'sitting_paper': (20, 2, 2, 1), 'sitting_skirting': (8, 1, 1), 'bedroom_paper': (1,), 'bedroom_skirting': (16, 1, 1),
    'kitchen_tile': (18, 1, 1, 1), 'kitchen_tile_top': (16, 1, 1), 'kitchen_paint': (16, 2, 1, 1),
    'bath_tile': (20, 2, 1, 2), 'bath_border': (1,), 'bath_paint': (18, 1, 1),
    'ceiling': (12, 12, 12, 1), 'hall_boards': (6, 6, 1, 1, 1, 1), 'landing_carpet': (1, 1), 'sitting_carpet': (40, 1, 1),
    'bedroom_boards': (6, 6, 1, 1, 1, 1, 1, 1), 'kitchen_lino': (20, 2, 1, 2), 'bathroom_vinyl': (6, 1),
    'cellar_brick': (16, 1, 1, 1, 1, 1), 'cellar_floor': (24, 1, 1, 1, 1), 'cellar_joists': (8, 8, 1, 1),
    'house_brick': (30, 3, 3, 1), 'roof_tiles': (24, 1, 1, 1), 'front_step': (4, 1),
}
VARIANTS = {name: len(often) for name, often in OFTEN.items()}
# What is mere grain, without a joint, a board or a pattern, is laid in all four turns.
TURNED = ('ceiling', 'landing_carpet', 'cellar_floor')


def laid(name):
    # The looks of a material as its block state lists them.
    return [{'model': NS + f'block/hdi_{name}_{v}', **({'y': y} if y else {}), 'weight': often}
            for v, often in enumerate(OFTEN[name]) for y in ((0, 90, 180, 270) if name in TURNED else (0,))]


def house_textures():
    faces = {}
    for name, draw in MATERIAL_VARIANTS.items():
        for v in range(VARIANTS[name]):
            faces[f'{name}_{v}'] = draw(v)
    faces.update({
        'stair_carpet': stair_carpet(), 'stair_riser': stair_riser(), 'cellar_step': cellar_step(),
        'door_bottom': door_half(0, 0), 'door_top': door_half(1, 0), 'door_bottom_hall': door_half(0, 1), 'door_top_hall': door_half(1, 1),
        'porcelain': porcelain(), 'toilet_seat': toilet_seat(), 'toilet_lid': toilet_lid(), 'basin_top': basin_top(), 'towel': towel(),
        'banister_paint': banister_paint(), 'handrail': handrail(), 'hook_board': hook_board(), 'raincoat': raincoat(),
        'coat_navy': coat_cloth('#2e3a5a', 12561), 'coat_tweed': coat_cloth('#7a6648', 12562, ('#5a4a34', '#9a8462', '#6a3a2a')),
        'anorak': coat_cloth('#5a6a52', 12563), 'scarf': scarf(), 'welly_red': welly('#b8302a', 12564), 'welly_green': welly('#3a5a3a', 12565),
        'vacuum_bag': vacuum_bag(), 'vacuum_body': vacuum_body(), 'sky_high': sky(1), 'sky_low': sky(0), 'window_paint': window_paint(),
        'curtain': curtain(), 'globe_lit': globe(1), 'globe_unlit': globe(0), 'ceiling_rose': ceiling_rose(), 'flex': flex(), 'metal': metal(),
    })
    return faces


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
    house = house_textures()
    assert not set(house) & set(faces), set(house) & set(faces)
    faces.update(house)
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
    t = {'w': 'table_wood', 'o': 'table_top', 'p': 'china', 's': supper or 'supper', 'f': 'metal', 'm': 'milk', 'l': 'spill'}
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
    t = {'c': 'cupboard_front', 's': 'cupboard_side', 'k': 'counter', 'g': 'counter_edge', 'e': 'enamel', 'b': 'basin', 'm': 'metal',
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
    t = {'w': 'lamp_table', 'b': 'lamp_base', 's': 'shade_lit' if lit else 'shade_unlit', 'm': 'metal'}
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
    t = {'f': 'flex', 's': 'socket', 'g': 'bulb_lit' if lit else 'bulb_unlit'}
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

def toilet_model(stage):
    # The toilet against the wall: the pan on its pedestal, the low cistern behind it with its chrome lever; the lid down (0), or up
    # against the cistern with the seat and the water showing (1).
    t = {'p': 'porcelain', 's': 'toilet_seat', 'l': 'toilet_lid', 'h': 'chrome'}
    e = [element([5, 0, 5], [11, 6, 12], {'all': 'p'}),
         element([3.5, 6, 2], [12.5, 8, 12], {'all': 'p', 'up': 's'}, uv={'up': FULL}),
         element([2.5, 8, 12], [13.5, 15, 16], {'all': 'p'}),
         element([2, 15, 11.5], [14, 16, 16], {'all': 'p'}),
         element([12.5, 13, 11.25], [13.5, 13.75, 12], {'all': 'h'})]
    if stage == 0:
        e.append(element([3.5, 8, 2], [12.5, 8.75, 11.5], {'all': 'p', 'up': 'l'}, uv={'up': FULL}))
    else:
        e.append(element([3.5, 8, 11], [12.5, 15, 11.75], {'all': 'p', 'north': 'l'}, uv={'north': FULL}))
    return model(e, t, 'porcelain')


def basin_model(stage):
    # The washbasin on its pedestal against the wall, two taps at the back, a china cup with two toothbrushes on its shelf; the cold
    # tap left running into it (1).
    t = {'p': 'porcelain', 'b': 'basin_top', 'h': 'chrome', 'w': 'water', 'r': 'stream', 'y': 'magnet_yellow', 'g': 'magnet_green'}
    e = [element([6, 0, 9], [10, 9, 14], {'all': 'p'}),
         element([2, 9, 5], [14, 12, 16], {'all': 'p', 'up': 'b'}, uv={'up': [0, 2, 16, 16]}),
         element([4.5, 12, 13.5], [5.5, 14, 14.5], {'all': 'h'}), element([10.5, 12, 13.5], [11.5, 14, 14.5], {'all': 'h'}),
         element([10.5, 13.5, 12], [11.5, 14, 13.5], {'all': 'h'}),
         element([2.5, 12, 13], [4, 14, 14.5], {'all': 'p'}),
         element([2.9, 14, 13.4], [3.3, 16, 13.8], {'all': 'y'}), element([3.3, 14, 13.7], [3.7, 15.5, 14.1], {'all': 'g'})]
    if stage == 1:
        e += [element([10.75, 10, 11.75], [11.25, 13.5, 12.25], {'north': 'r', 'south': 'r', 'east': 'r', 'west': 'r'}),
              element([4, 10.5, 7], [12, 11, 13], {'up': 'w'})]
    return model(e, t, 'porcelain')


def towel_rail_model(stage):
    # A chrome towel rail on the wall, the blue towel hung over it (0), or the rail bare and the towel dropped in a heap on the floor (1).
    t = {'h': 'chrome', 't': 'towel'}
    e = [element([2, 11, 13], [3, 13, 16], {'all': 'h'}), element([13, 11, 13], [14, 13, 16], {'all': 'h'}),
         element([2, 11.5, 12.5], [14, 12.5, 13.5], {'all': 'h'})]
    if stage == 0:
        e += [element([3.5, 3, 11.75], [12.5, 13, 12.5], {'all': 't'}, uv={'north': [0, 3, 16, 16], 'south': [0, 3, 16, 16]}),
              element([3.5, 6, 13.5], [12.5, 13, 14.25], {'all': 't'}),
              element([3.5, 12.5, 12.5], [12.5, 13, 13.5], {'all': 't'})]
    else:
        e += [element([3, 0, 5], [13, 1.5, 13], {'all': 't'}), element([5, 1.5, 6], [11, 2.5, 11], {'all': 't'})]
    return model(e, t, 'towel')


def banister_model(stage):
    # The banister: a run of turned spindles between the handrail and the base rail, running across the cell east to west (0); or the
    # newel post at the end of a run, its cap rounded off (1).
    t = {'w': 'banister_paint', 'r': 'handrail'}
    if stage == 1:
        e = [element([5, 0, 5], [11, 13, 11], {'all': 'w'}), element([5.5, 13, 5.5], [10.5, 15, 10.5], {'all': 'w'}),
             element([4.5, 15, 4.5], [11.5, 17, 11.5], {'all': 'r'}), element([5.5, 17, 5.5], [10.5, 18, 10.5], {'all': 'r'})]
        return model(e, t, 'banister_paint')
    e = [element([0, 14, 6.5], [16, 16, 9.5], {'all': 'r'}), element([0, 0, 7], [16, 1.5, 9], {'all': 'w'})]
    for x in (1.25, 5.25, 9.25, 13.25):
        e += [element([x, 1.5, 7.25], [x + 1.5, 4, 8.75], {'all': 'w'}),
              element([x + .25, 4, 7.5], [x + 1.25, 11.5, 8.5], {'all': 'w'}),
              element([x, 6, 7.25], [x + 1.5, 7, 8.75], {'all': 'w'}),
              element([x, 11.5, 7.25], [x + 1.5, 14, 8.75], {'all': 'w'})]
    return model(e, t, 'banister_paint')


def edge_rail_model(stage):
    # The same banister round the stairwell, fixed to the side of the landing's floor: a painted board on the floor's edge, the spindles
    # standing out of it and the handrail over them, all in the first three texels of the open cell. A run along the edge (0); the post
    # where two edges meet, with the run that comes to it from either side (1); the post a run ends at (2).
    t = {'w': 'banister_paint', 'r': 'handrail'}

    def spindle(at, turned=False):
        out = []
        for y0, y1, thin in ((-4, 4, 0), (4, 11.5, .25), (6, 7, 0), (11.5, 14, 0)):
            lo, hi = [at + thin, y0, .75 + thin], [at + 1.5 - thin, y1, 2.25 - thin]
            if turned:
                lo, hi = [lo[2], lo[1], lo[0]], [hi[2], hi[1], hi[0]]
            out.append(element(lo, hi, {'all': 'w'}))
        return out

    def post(x):
        return [element([x, -6, 0], [x + 5, 13, 5], {'all': 'w'}), element([x + .5, 13, .5], [x + 4.5, 15, 4.5], {'all': 'w'}),
                element([x - .5, 15, -.5], [x + 5.5, 17, 5.5], {'all': 'r'}), element([x + .5, 17, .5], [x + 4.5, 18, 4.5], {'all': 'r'})]
    x0, x1 = (5, 16) if stage == 1 else (0, 11) if stage == 2 else (0, 16)
    e = [element([x0, 14, 0], [x1, 16, 3], {'all': 'r'}), element([x0, -6, 0], [x1, 0, 1], {'all': 'w'})]
    for x in {0: (1.25, 5.25, 9.25, 13.25), 1: (9.25, 13.25), 2: (1.25, 5.25)}[stage]:
        e += spindle(x)
    if stage == 1:
        e += [element([0, 14, 5], [3, 16, 16], {'all': 'r'}), element([0, -6, 5], [1, 0, 16], {'all': 'w'})] + spindle(9.25, True) + spindle(13.25, True) + post(0)
    if stage == 2:
        e += post(11)
    return model(e, t, 'banister_paint')


def coats_model(stage):
    # A coat rail on the wall with its hooks. By the front door (0): Bea's yellow raincoat on a low hook, a grown-up's navy coat, her
    # red boots and a pair of big green ones under them. In the cupboard under the stairs (1): an old tweed coat, a green anorak, a
    # scarf hung over the end hook.
    t = {'b': 'hook_board', 'h': 'socket', 'y': 'raincoat', 'n': 'coat_navy', 'r': 'welly_red', 'g': 'welly_green', 'w': 'coat_tweed',
         'a': 'anorak', 's': 'scarf'}
    e = [element([0, 13, 15], [16, 15, 16], {'all': 'b'})]
    for x in (3.5, 8, 12.5):
        e.append(element([x, 12.5, 14], [x + 1, 14, 15], {'all': 'h'}))
    if stage == 0:
        e += [element([1.5, 5, 12.5], [6.5, 13, 14.5], {'all': 'y'}), element([2.5, 12.5, 13], [5.5, 14, 14.5], {'all': 'y'}),
              element([7, 1, 12], [13.5, 13, 14.75], {'all': 'n'}), element([8.5, 12.5, 12.5], [12, 14, 14.5], {'all': 'n'})]
        for x, z, tex, h in ((1.5, 5, 'r', 4), (3.5, 5.5, 'r', 4), (9, 7, 'g', 6), (11.5, 6.5, 'g', 6)):
            e += [element([x, 0, z], [x + 1.75, h, z + 2.5], {'all': tex}),
                  element([x, 0, z - 1.25], [x + 1.75, 1.5, z], {'all': tex})]
    else:
        e += [element([1.5, 0, 12], [7, 13, 14.75], {'all': 'w'}), element([2.5, 12.5, 12.5], [6, 14, 14.5], {'all': 'w'}),
              element([7.5, 4, 12.25], [12, 13, 14.5], {'all': 'a'}), element([8.5, 12.5, 12.75], [11.5, 14, 14.5], {'all': 'a'}),
              element([12.5, 2, 13.25], [14.5, 13.75, 14.5], {'all': 's'})]
    return model(e, t, 'hook_board')


def vacuum_model(stage):
    # The vacuum cleaner in the cupboard under the stairs: an upright, its red hood and base, the cloth bag up the handle, the flex wound
    # round its hooks.
    t = {'b': 'vacuum_body', 'g': 'vacuum_bag', 'm': 'metal', 'f': 'flex', 'k': 'dark'}
    e = [element([4, 0, 3], [12, 3, 11], {'all': 'b'}, uv={'north': [0, 0, 16, 6], 'south': [0, 0, 16, 6]}),
         element([4.5, 0, 2.5], [11.5, 1, 3], {'all': 'k'}),
         element([6, 3, 7], [10, 5, 11], {'all': 'b'}),
         element([5.5, 5, 8], [10.5, 14, 12], {'all': 'g'}),
         element([7.5, 14, 9.5], [8.5, 16, 10.5], {'all': 'm'}), element([6.5, 15, 9.5], [9.5, 16, 10.5], {'all': 'b'}),
         element([10.5, 6, 9], [11.5, 13, 11], {'all': 'f'})]
    return model(e, t, 'vacuum_bag')


def window_model(stage):
    # The landing window, two blocks high, set in the wall: its painted frame and glazing bars, the evening outside (the sky picture,
    # split between the two), curtains drawn back at either side, the sill at the bottom (0) and the curtain rail at the top (1).
    top = stage == 1
    t = {'f': 'window_paint', 's': 'sky_high' if top else 'sky_low', 'c': 'curtain'}
    e = [element([0, 0, 13], [16, 16, 16], {'north': 's', 'south': 'f', 'east': 'f', 'west': 'f', 'up': 'f', 'down': 'f'}, uv={'north': FULL}),
         element([0, 0, 6], [2, 16, 13], {'all': 'f'}), element([14, 0, 6], [16, 16, 13], {'all': 'f'}),
         element([7.5, 0, 11.5], [8.5, 16, 13], {'all': 'f'})]
    if top:
        e += [element([2, 14, 6], [14, 16, 13], {'all': 'f'}), element([2, 7.5, 11.5], [14, 8.5, 13], {'all': 'f'}),
              element([0, 14.5, 3], [16, 15.25, 4], {'all': 'f'})]
        drop = 0
    else:
        e += [element([0, 0, 2], [16, 2, 13], {'all': 'f'}), element([2, 7.5, 11.5], [14, 8.5, 13], {'all': 'f'})]
        drop = 2
    e += [element([0, drop, 4], [3, 14.5 if top else 16, 5.5], {'all': 'c'}), element([13, drop, 4], [16, 14.5 if top else 16, 5.5], {'all': 'c'})]
    return model(e, t, 'window_paint')


def pendant_model(stage):
    # A pendant light: the plaster ceiling rose, the flex, an opal glass dome over the bulb; lit (0) or out (1).
    lit = stage == 0
    t = {'r': 'ceiling_rose', 'f': 'flex', 'g': 'globe_lit' if lit else 'globe_unlit', 's': 'socket', 'b': 'bulb_lit' if lit else 'bulb_unlit'}
    g = [element([4.5, 7, 4.5], [11.5, 9.5, 11.5], {'north': 'g', 'south': 'g', 'east': 'g', 'west': 'g', 'down': 'b', 'up': 'g'},
                 uv={'down': [5, 5, 11, 11]}),
         element([5.5, 9.5, 5.5], [10.5, 10.5, 10.5], {'all': 'g'})]
    if lit:
        g = [glowing(x) for x in g]
    e = [element([6, 15.5, 6], [10, 16, 10], {'all': 'r'}), element([7.5, 11.5, 7.5], [8.5, 15.5, 8.5], {'all': 'f'}),
         element([7, 10.5, 7], [9, 11.5, 9], {'all': 's'})]
    return model(e + g, t, 'globe_lit' if lit else 'globe_unlit')


def new_kind_models():
    m = {}
    for s in range(2):
        m[f'toilet_{s}'] = toilet_model(s); m[f'basin_{s}'] = basin_model(s); m[f'towel_rail_{s}'] = towel_rail_model(s)
        m[f'banister_{s}'] = banister_model(s); m[f'coats_{s}'] = coats_model(s); m[f'window_{s}'] = window_model(s)
        m[f'pendant_{s}'] = pendant_model(s)
    m['vacuum_0'] = vacuum_model(0)
    for s in range(3):
        m[f'edge_rail_{s}'] = edge_rail_model(s)
    return m


# ------------------------------------------------------------------------------------------------ the house's own blocks
DOOR_FACES = {
    'bottom_left': {'down': ([16, 13, 0, 16], 90), 'north': ([3, 0, 0, 16], 0), 'south': ([0, 0, 3, 16], 0), 'west': ([0, 0, 16, 16], 0), 'east': ([16, 0, 0, 16], 0)},
    'bottom_left_open': {'down': ([0, 16, 16, 13], 90), 'north': ([0, 0, 3, 16], 0), 'south': ([0, 0, 3, 16], 0), 'west': ([16, 0, 0, 16], 0), 'east': ([0, 0, 16, 16], 0)},
    'bottom_right': {'down': ([0, 13, 16, 16], 90), 'north': ([3, 0, 0, 16], 0), 'south': ([0, 0, 3, 16], 0), 'west': ([16, 0, 0, 16], 0), 'east': ([0, 0, 16, 16], 0)},
    'bottom_right_open': {'down': ([16, 16, 0, 13], 90), 'north': ([3, 0, 0, 16], 0), 'south': ([3, 0, 0, 16], 0), 'west': ([0, 0, 16, 16], 0), 'east': ([16, 0, 0, 16], 0)},
    'top_left': {'up': ([0, 3, 16, 0], 90), 'north': ([3, 0, 0, 16], 0), 'south': ([0, 0, 3, 16], 0), 'west': ([0, 0, 16, 16], 0), 'east': ([16, 0, 0, 16], 0)},
    'top_left_open': {'up': ([0, 3, 16, 0], 270), 'north': ([0, 0, 3, 16], 0), 'south': ([0, 0, 3, 16], 0), 'west': ([16, 0, 0, 16], 0), 'east': ([0, 0, 16, 16], 0)},
    'top_right': {'up': ([0, 0, 16, 3], 270), 'north': ([3, 0, 0, 16], 0), 'south': ([0, 0, 3, 16], 0), 'west': ([16, 0, 0, 16], 0), 'east': ([0, 0, 16, 16], 0)},
    'top_right_open': {'up': ([0, 0, 16, 3], 90), 'north': ([3, 0, 0, 16], 0), 'south': ([3, 0, 0, 16], 0), 'west': ([0, 0, 16, 16], 0), 'east': ([16, 0, 0, 16], 0)},
}
CULL = {'down': 'down', 'up': 'up', 'north': 'north', 'south': 'south', 'west': 'west'}


def door_model(name):
    # The vanilla door's own shape and mapping, but its two broad faces drawn apart: the face toward the way the door faces (east of the
    # model shut, west of it open, as the game turns it) is the hall side, with the bolt; the other is the room side.
    half = name.split('_')[0]; hall_face = 'west' if name.endswith('_open') else 'east'
    faces = {}
    for face, (uv, rot) in DOOR_FACES[name].items():
        f = {'uv': uv, 'texture': '#' + (half + '_hall' if face == hall_face else half)}
        if rot:
            f['rotation'] = rot
        if face in CULL:
            f['cullface'] = CULL[face]
        faces[face] = f
    return {'ambientocclusion': False, 'render_type': 'minecraft:cutout',
            'textures': {half: P + 'door_' + half, half + '_hall': P + 'door_' + half + '_hall', 'particle': P + 'door_' + half},
            'elements': [{'from': [0, 0, 0], 'to': [3, 16, 16], 'faces': faces}]}


def door_state():
    v = {}
    for h in ('lower', 'upper'):
        for hinge in ('left', 'right'):
            for opened in (False, True):
                n = ('bottom' if h == 'lower' else 'top') + '_' + hinge + ('_open' if opened else '')
                for face, rot in (('east', 0), ('south', 90), ('west', 180), ('north', 270)):
                    y = (rot + (90 if hinge == 'left' else -90)) % 360 if opened else rot
                    e = {'model': NS + 'block/hdi_door_' + n}
                    if y:
                        e['y'] = y
                    v[f'facing={face},half={h},hinge={hinge},open={str(opened).lower()}'] = e
    return {'variants': v}


def stairs_state(name):
    base = {'east': 0, 'south': 90, 'west': 180, 'north': 270}; v = {}
    for f in ['east', 'north', 'south', 'west']:
        for half in ['bottom', 'top']:
            for shape in ['inner_left', 'inner_right', 'outer_left', 'outer_right', 'straight']:
                suffix = '' if shape == 'straight' else '_' + shape.split('_')[0]
                y = base[f]
                if shape != 'straight':
                    y += (-90 if shape.endswith('left') else 0) if half == 'bottom' else (0 if shape.endswith('left') else 90)
                e = {'model': NS + f'block/{name}{suffix}', 'uvlock': True}
                if half == 'top':
                    e['x'] = 180
                if y % 360:
                    e['y'] = y % 360
                v[f'facing={f},half={half},shape={shape}'] = e
    return {'variants': v}


# The stairs and slab (HeDidItRegistry): their top, side and underside faces.
STAIRS = {'hdi_stairs': ('stair_carpet', 'stair_riser', 'hall_boards_0'), 'hdi_cellar_steps': ('cellar_step', 'cellar_step', 'cellar_floor_0'),
          'hdi_roof_stairs': ('roof_tiles_0',) * 3, 'hdi_front_steps': ('front_step_0',) * 3}
SLABS = {'hdi_roof_slab': 'roof_tiles'}


def house_files():
    out = {}
    for name in MATERIAL_VARIANTS:
        for v in range(VARIANTS[name]):
            out[f'models/block/hdi_{name}_{v}.json'] = {'parent': 'minecraft:block/cube_all', 'textures': {'all': P + f'{name}_{v}'}}
        out[f'blockstates/hdi_{name}.json'] = {'variants': {'': laid(name)}}
    for name, (top, side, bottom) in STAIRS.items():
        t = {'top': P + top, 'side': P + side, 'bottom': P + bottom}
        for suffix, parent in (('', 'stairs'), ('_inner', 'inner_stairs'), ('_outer', 'outer_stairs')):
            out[f'models/block/{name}{suffix}.json'] = {'parent': 'minecraft:block/' + parent, 'textures': t}
        out[f'blockstates/{name}.json'] = stairs_state(name)
    for name, mat in SLABS.items():
        t = {side: P + f'{mat}_0' for side in ('top', 'side', 'bottom')}
        out[f'models/block/{name}.json'] = {'parent': 'minecraft:block/slab', 'textures': t}
        out[f'models/block/{name}_top.json'] = {'parent': 'minecraft:block/slab_top', 'textures': t}
        out[f'blockstates/{name}.json'] = {'variants': {'type=bottom': {'model': NS + f'block/{name}'}, 'type=top': {'model': NS + f'block/{name}_top'},
                                                       'type=double': laid(mat)}}
    for name in DOOR_FACES:
        out[f'models/block/hdi_door_{name}.json'] = door_model(name)
    out['blockstates/hdi_door.json'] = door_state()
    return out


HOUSE_NAMES = {
    'hdi_hall_paper': 'Hall Wallpaper', 'hdi_hall_rail': 'Hall Wallpaper with Picture Rail', 'hdi_hall_skirting': 'Hall Baseboard',
    'hdi_sitting_paper': 'Living Room Wallpaper', 'hdi_sitting_skirting': 'Living Room Baseboard', 'hdi_bedroom_paper': 'Starry Wallpaper',
    'hdi_bedroom_skirting': 'Bedroom Baseboard', 'hdi_kitchen_tile': 'Kitchen Tiles', 'hdi_kitchen_tile_top': 'Kitchen Tiles, Top Row',
    'hdi_kitchen_paint': 'Kitchen Wall', 'hdi_bath_tile': 'Bathroom Tiles', 'hdi_bath_border': 'Bathroom Border Tiles',
    'hdi_bath_paint': 'Bathroom Wall', 'hdi_ceiling': 'Swirled Plaster Ceiling', 'hdi_hall_boards': 'Hall Floorboards',
    'hdi_landing_carpet': 'Landing Carpet', 'hdi_sitting_carpet': 'Living Room Carpet', 'hdi_bedroom_boards': 'Painted Floorboards',
    'hdi_kitchen_lino': 'Kitchen Floor', 'hdi_bathroom_vinyl': 'Bathroom Floor', 'hdi_cellar_brick': 'Whitewashed Cellar Brick',
    'hdi_cellar_floor': 'Cellar Floor', 'hdi_cellar_joists': 'Cellar Ceiling', 'hdi_house_brick': 'Family House Brick',
    'hdi_roof_tiles': 'Roof Tiles', 'hdi_front_step': 'Front Step Tiles', 'hdi_stairs': 'Carpeted Stairs', 'hdi_cellar_steps': 'Cellar Steps',
    'hdi_roof_stairs': 'Roof Tile Stairs', 'hdi_roof_slab': 'Roof Tile Slab', 'hdi_front_steps': 'Front Steps', 'hdi_door': 'Painted Panel Door',
}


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
    m.update(new_kind_models())
    return m


KINDS = ['table', 'friends_place', 'chair', 'sink', 'fridge', 'bath', 'kid_bed', 'wardrobe', 'hall_table', 'laundry', 'sofa', 'chest',
         'lamp', 'bulb', 'toilet', 'basin', 'towel_rail', 'banister', 'coats', 'vacuum', 'window', 'pendant', 'edge_rail']
STAGES = {'table': 3, 'friends_place': 4, 'chair': 3, 'sink': 4, 'fridge': 3, 'bath': 4, 'kid_bed': 2, 'wardrobe': 4, 'hall_table': 3,
          'laundry': 2, 'sofa': 3, 'chest': 3, 'lamp': 2, 'bulb': 2,
          'toilet': 2, 'basin': 2, 'towel_rail': 2, 'banister': 2, 'coats': 2, 'vacuum': 1, 'window': 2, 'pendant': 2, 'edge_rail': 3}
# His place bare is the table bare.
SAME = {'friends_place_0': 'table_0'}
STAGE_MAX = 4
FACING_Y = {'north': 0, 'east': 90, 'south': 180, 'west': 270}
NAMES = {'block.the_oldest_house.he_did_it_fitting': 'Family House Fitting', 'block.the_oldest_house.he_did_it_drawing': 'The Drawing',
         **{'block.the_oldest_house.' + k: v for k, v in HOUSE_NAMES.items()}}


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
    out.update(house_files())
    return out


def main():
    args = argparse.ArgumentParser(description=__doc__); args.add_argument('--check', action='store_true'); check = args.parse_args().check
    images, data = textures(), files()
    ms = models()
    # Every face is the house's own: no model names another place's picture or the game's.
    for key, obj in list(ms.items()) + [(k, v) for k, v in data.items() if k.startswith('models/')]:
        for tex in obj.get('textures', {}).values():
            assert tex.startswith(P), (key, tex)
            assert f'block/he_did_it/{tex[len(P):]}.png' in images, (key, tex)
    for rel, obj in data.items():
        if rel.startswith('blockstates/hdi_'):
            for state in obj['variants'].values():
                for v in state if isinstance(state, list) else [state]:
                    assert f'models/block/{v["model"][len(NS + "block/"):]}.json' in data, (rel, v)
    # The faces of a material are all different, and all of a size.
    for name in MATERIAL_VARIANTS:
        drawn = [images[f'block/he_did_it/{name}_{v}.png'].tobytes() for v in range(VARIANTS[name])]
        assert len(set(drawn)) == len(drawn), name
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

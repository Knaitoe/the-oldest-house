"""0.4.769: the porch's parent (HouseReadPorch.COOK), the one who cooked and the one in the front-room chair, now one person and
drawn as one: brown hair tied back, a plain face, a faded blue-green shirt with the sleeves rolled to the elbow, an apron over it,
dark trousers and worn shoes. The cast model's own layout (client.LiteraryRenderers.CastModel), 128 by 64; only the head, body,
arms and legs are drawn, which is all the silhouette role shows. Run from the repository root."""
from PIL import Image

OUT = 'src/main/resources/assets/the_oldest_house/textures/entity/literary_read_parent.png'
im = Image.new('RGBA', (128, 64), (0, 0, 0, 0))
px = im.load()

HAIR, HAIR_D, HAIR_L = (78, 55, 40), (58, 40, 30), (98, 72, 52)
SKIN, SKIN_D, SKIN_L = (190, 146, 116), (168, 124, 98), (204, 162, 132)
SHIRT, SHIRT_D, SHIRT_L = (86, 108, 112), (66, 86, 92), (108, 130, 132)
APRON, APRON_D, APRON_L = (210, 202, 184), (184, 176, 158), (226, 220, 204)
TROUSER, TROUSER_D = (66, 60, 58), (52, 47, 46)
SHOE, SHOE_D = (60, 44, 34), (44, 32, 26)
EYE_W, EYE, BROW, MOUTH = (226, 222, 214), (58, 48, 40), (64, 46, 34), (150, 98, 86)


def noise(x, y):
    return (x * 7 + y * 13 + (x * y) % 5) % 6


def fill(x0, y0, x1, y1, base, dark=None, light=None):
    for y in range(y0, y1):
        for x in range(x0, x1):
            n = noise(x, y)
            px[x, y] = (dark if n == 0 and dark else light if n == 5 and light else base) + (255,)


def put(x, y, c):
    px[x, y] = c + (255,)


# Head: 8 by 8 by 8 at (0, 0). Faces: top (8,0) bottom (16,0) right (0,8) front (8,8) left (16,8) back (24,8).
fill(8, 0, 16, 8, HAIR, HAIR_D, HAIR_L)
fill(16, 0, 24, 8, SKIN_D)
for x0 in (0, 16, 24):
    fill(x0, 8, x0 + 8, 16, HAIR, HAIR_D, HAIR_L)
# Sides: hair over the top three rows and at the back, the ear and cheek below in front.
for x0, front_cols in ((0, range(4, 8)), (16, range(0, 4))):
    for y in range(11, 16):
        for x in front_cols:
            put(x0 + x, y, SKIN if y < 15 else SKIN_D)
    put(x0 + (5 if x0 == 0 else 2), 12, SKIN_D)
# Back: the hair tied back in a knot low on the head.
fill(27, 12, 29, 14, HAIR_D)
put(27, 12, HAIR)
# Front face.
fill(8, 8, 16, 16, SKIN, None, SKIN_L)
for x in range(8, 16):
    put(x, 8, HAIR)
    put(x, 9, HAIR if x in (8, 9, 10, 13, 14, 15) else HAIR_L if x in (11,) else SKIN)
put(8, 10, HAIR)
put(15, 10, HAIR)
put(8, 11, HAIR_D)
put(15, 11, HAIR_D)
for x in (9, 10):
    put(x, 11, BROW)
for x in (13, 14):
    put(x, 11, BROW)
put(9, 12, EYE_W)
put(10, 12, EYE)
put(13, 12, EYE)
put(14, 12, EYE_W)
put(11, 13, SKIN_D)
put(12, 13, SKIN_D)
for x in (11, 12):
    put(x, 14, MOUTH)
for x in range(9, 15):
    put(x, 15, SKIN_D)

# Body: 8 by 12 by 4 at (16, 16). Top (20,16) bottom (28,16) right (16,20) front (20,20) left (28,20) back (32,20).
fill(20, 16, 28, 20, SHIRT, SHIRT_D)
fill(28, 16, 36, 20, SHIRT_D)
fill(16, 20, 40, 32, SHIRT, SHIRT_D, SHIRT_L)
# A faint check in the shirt.
for y in range(20, 32):
    for x in range(16, 40):
        if (x + 1) % 4 == 0 or y % 4 == 3:
            r, g, b, _ = px[x, y]
            px[x, y] = (max(0, r - 8), max(0, g - 8), max(0, b - 8), 255)
# The open collar.
put(23, 20, SKIN)
put(24, 20, SKIN)
put(23, 21, SKIN_D)
put(24, 21, SKIN_D)
# The apron: a bib from the chest down over the front, its neck strap, the ties round the waist and a bow at the back.
fill(21, 22, 27, 32, APRON, APRON_D, APRON_L)
for y in (20, 21):
    put(21, y, APRON_D)
    put(26, y, APRON_D)
for x in range(16, 40):
    if not 21 <= x < 27:
        put(x, 27, APRON_D)
fill(35, 26, 37, 29, APRON_D)
put(34, 27, APRON)
put(37, 27, APRON)
# A pocket, and a stain from the counter.
for x in range(22, 26):
    put(x, 29, APRON_D)
put(22, 30, APRON_D)
put(25, 30, APRON_D)
put(24, 24, (176, 150, 120))

# Arms: 4 by 12 by 4 at (40, 16); the same again for the left at (32, 48). Sleeves rolled to the elbow, forearms and hands bare.
for ax, ay in ((40, 16), (32, 48)):
    fill(ax + 4, ay, ax + 8, ay + 4, SHIRT, SHIRT_D)
    fill(ax + 8, ay, ax + 12, ay + 4, SKIN_D)
    fill(ax, ay + 4, ax + 16, ay + 9, SHIRT, SHIRT_D, SHIRT_L)
    for x in range(ax, ax + 16):
        put(x, ay + 9, SHIRT_L)
    fill(ax, ay + 10, ax + 16, ay + 16, SKIN, SKIN_D, SKIN_L)
    for x in range(ax, ax + 16):
        put(x, ay + 15, SKIN_D)

# Legs: 4 by 12 by 4 at (0, 16); the same again for the left at (16, 48). Trousers, the apron's skirt over the front to the knee,
# and shoes.
for lx, ly in ((0, 16), (16, 48)):
    fill(lx + 4, ly, lx + 8, ly + 4, TROUSER, TROUSER_D)
    fill(lx + 8, ly, lx + 12, ly + 4, SHOE_D)
    fill(lx, ly + 4, lx + 16, ly + 14, TROUSER, TROUSER_D)
    fill(lx + 4, ly + 4, lx + 8, ly + 9, APRON, APRON_D, APRON_L)
    for x in range(lx + 4, lx + 8):
        put(x, ly + 9, APRON_D)
    fill(lx, ly + 14, lx + 16, ly + 16, SHOE, SHOE_D)

im.save(OUT)

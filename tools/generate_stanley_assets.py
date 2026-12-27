"""Original fitted Stanley cast and Edwardian hotel materials. No source geometry or saved originals change."""
from pathlib import Path
from PIL import Image, ImageDraw
import math, random

A = Path(__file__).resolve().parents[1] / 'src/main/resources/assets/the_oldest_house'
T = A / 'textures/block/stanley'
T.mkdir(parents=True, exist_ok=True)

def base(name, color, grain=False, size=32):
    im = Image.new('RGBA', (size, size))
    rng = random.Random('stanley:' + name)
    for y in range(size):
        for x in range(size):
            n = rng.randrange(-3, 4) + (int(4 * math.sin(x * .47 + math.sin(y * .14))) if grain else 0)
            im.putpixel((x, y), tuple(max(0, min(255, c + n)) for c in color) + (255,))
    return im

def save(name, im):
    im.save(T / (name + '.png'), optimize=True)

walnut = base('walnut', (63, 39, 30), True)
d = ImageDraw.Draw(walnut)
for x in (2, 10, 18, 26):
    d.line((x, 0, x, 31), fill=(83, 53, 34, 255))
    d.line((x + 1, 0, x + 1, 31), fill=(39, 25, 23, 255))
save('walnut', walnut)
for name, color in [('brass', (149, 112, 54)), ('steel', (43, 48, 46)), ('rubber', (71, 47, 37)), ('paper', (223, 212, 183)), ('food', (146, 73, 36))]:
    im = base(name, color)
    d = ImageDraw.Draw(im)
    if name == 'brass':
        d.line((0, 4, 31, 4), fill=(200, 169, 99, 255))
        d.line((0, 27, 31, 27), fill=(93, 91, 59, 255))
    if name == 'steel':
        for x in (3, 27):
            for y in (3, 27):
                d.rectangle((x, y, x + 1, y + 1), fill=(124, 112, 86, 255))
        d.line((2, 30, 29, 30), fill=(114, 71, 39, 255))
    if name == 'rubber':
        for y in range(2, 32, 4):
            d.line((0, y, 31, y), fill=(101, 71, 47, 255))
    if name == 'paper':
        for y in range(5, 31, 5):
            d.line((3, y, 28, y), fill=(179, 169, 145, 255))
    save(name, im)

# 0.4.846: the carpet, the wallpaper, the wainscot and the ceiling are drawn by tools/draw_first_materials.py, their blocks' models too, for they were
# twice as fine as the blocks beside them.
keys = base('keys', (232, 222, 196))
d = ImageDraw.Draw(keys)
for x in range(0, 32, 4):
    d.line((x, 0, x, 31), fill=(96, 83, 60, 255))
for x in (4, 9, 17, 22, 27):
    d.rectangle((x, 0, x + 2, 19), fill=(29, 24, 25, 255))
    d.line((x, 0, x, 17), fill=(74, 58, 44, 255))
save('keys', keys)
patch = base('patch', (140, 116, 79), True)
d = ImageDraw.Draw(patch)
for x, y in [(3, 12), (11, 8), (22, 15), (13, 26)]:
    d.ellipse((x, y, x + 7, y + 4), fill=(119, 98, 67, 255))
save('patch', patch)

# The photograph of closing night belongs to draw_hotel_props.py (0.4.843).
for pressure in range(4):
    im = base('gauge', (45, 47, 42))
    d = ImageDraw.Draw(im)
    d.ellipse((2, 2, 29, 29), fill=(166, 127, 60, 255), outline=(83, 69, 44, 255), width=2)
    d.ellipse((5, 5, 26, 26), fill=(221, 211, 177, 255))
    for i in range(9):
        a = math.radians(145 + i * 28)
        d.line((16 + 10 * math.cos(a), 16 + 10 * math.sin(a), 16 + 8 * math.cos(a), 16 + 8 * math.sin(a)), fill=(72, 66, 48, 255))
    a = math.radians(145 + pressure * 75)
    d.line((16, 16, 16 + 9 * math.cos(a), 16 + 9 * math.sin(a)), fill=(122, 32, 29, 255), width=2)
    d.rectangle((15, 15, 17, 17), fill=(81, 64, 40, 255))
    save('gauge_' + str(pressure), im)

roles = [('porter', (82, 27, 35), (185, 143, 110)), ('bartender', (39, 41, 39), (205, 163, 126)), ('scarred_guest', (85, 81, 60), (179, 147, 119)), ('pianist', (35, 32, 34), (176, 137, 108)), ('dancer', (45, 39, 37), (189, 145, 110)), ('dancer_dress', (93, 67, 87), (206, 164, 131))]
for index, (name, color, skin) in enumerate(roles):
    # Painted production skins are reviewed raster assets. Regenerating room materials must not replace them.
    skin_path = A / 'textures/entity' / ('stanley_' + name + '.png')
    if skin_path.exists():
        continue
    im = Image.new('RGBA', (128, 64), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    d.rectangle((0, 16, 63, 63), fill=color + (255,))
    d.rectangle((0, 0, 31, 15), fill=skin + (255,))
    hair = (52 + index * 3, 41 + index * 2, 33 + index * 2, 255) if index != 3 else (113, 105, 92, 255)
    d.rectangle((8, 0, 15, 7), fill=hair)
    for x0, x1 in ((0, 7), (16, 23), (24, 31)):
        d.rectangle((x0, 8, x1, 15), fill=hair)
    d.rectangle((8, 8, 15, 9), fill=hair)
    for x in (9, 14):
        d.point((x, 11), fill=(37, 34, 31, 255))
    d.line((10, 14, 13, 14), fill=(118, 75, 59, 255))
    if index == 2:
        d.line((12, 9, 11, 11, 13, 13, 12, 15), fill=(120, 73, 59, 255))
    if index == 1:
        d.line((10, 13, 13, 13), fill=hair)
    d.rectangle((0, 16, 15, 31), fill=(30, 27, 28, 255))
    d.rectangle((0, 28, 15, 31), fill=(24, 22, 22, 255))
    d.line((4, 29, 11, 29), fill=(88, 66, 47, 255))
    d.rectangle((20, 20, 27, 22), fill=(224, 214, 191, 255))
    d.polygon([(20, 22), (23, 25), (24, 23), (27, 22)], fill=(218, 206, 177, 255))
    d.line((24, 24, 24, 31), fill=(155, 115, 62, 255))
    d.rectangle((40, 26, 55, 27), fill=(222, 210, 181, 255))
    d.rectangle((40, 28, 55, 31), fill=skin + (255,))
    d.rectangle((64, 0, 103, 23), fill=color + (255,))
    if index == 0:
        d.line((64, 11, 103, 11), fill=(186, 145, 66, 255))
    d.rectangle((64, 30, 95, 63), fill=color + (255,))
    for y in range(34, 63, 6):
        d.line((65, y, 93, y + 1), fill=tuple(max(0, c - 11) for c in color) + (255,))
    d.rectangle((96, 0, 119, 22), fill=(225, 214, 187, 255))
    d.line((99, 11, 115, 11), fill=(192, 180, 154, 255))
    d.rectangle((96, 24, 101, 31), fill=skin + (255,))
    d.rectangle((104, 24, 114, 41), fill=(218, 194, 131, 255))
    d.line((105, 24, 105, 39), fill=(244, 230, 187, 255))
    d.rectangle((116, 24, 127, 40), fill=(66, 81, 54, 255))
    d.rectangle((119, 29, 125, 31), fill=(211, 196, 155, 255))
    d.rectangle((100, 44, 121, 53), fill=(218, 208, 178, 255))
    im.resize((512, 256), Image.Resampling.NEAREST).save(skin_path, optimize=True)

# 0.4.846: no model is laid over with these materials here any more. The props have sheets of their own (draw_hotel_props.py, 0.4.843), and so have the
# rooms' walls, floor and ceiling (draw_first_materials.py) and the keepsakes (draw_first_items.py).
print('Updated the hotel materials that are drawn here; existing painted cast atlases remain intact.')

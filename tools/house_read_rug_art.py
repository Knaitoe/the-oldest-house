"""0.4.769 (the owner: "This needs to be turned into an actual rug."): the rug under the kitchen table, set into the floor.

The kitchen's rug was a runner fitting in every block around the table and chairs, so it lay as about twenty small mats, each with
its own border. It is now one rug, painted here at full size in native sixteen-pixel blocks: nine blocks east to west (the table's
long way) by five north to south, so the table and all four chairs stand on it with a block of rug to spare all around. A dark
binding; a navy main border of gold rosettes and sage buds between cream guards; a brick red field with a little abrash; a stepped
central medallion in navy, ivory and red with a pendant at each end; navy spandrels in the field's corners; small gold flowers;
and a cream fringe at the two short ends, lying out on the floor. The reds, golds and navy are the old runner's own.

The rug is part of the floor: the read_kitchen_rug block stands in for the kitchen's read_linoleum under the rug, one block for
each of the 45 cells (its cell property, north row first, west to east). Each cell's model shows its own sixteen pixels of the one
rug picture on top, by uv, and the linoleum on every other face, so the rug runs flush and unbroken under every leg. Where the
rug's margins and fringe leave floor showing, the picture shows the linoleum exactly as the floor block draws it (read from the
shipped linoleum tile), so the rug's outer cells meet the plain floor without a seam. The picture is 256 pixels square for the
atlas; what is not rug is more linoleum.

    python3 tools/house_read_rug_art.py                  writes the picture, the 45 models and the block state
    python3 tools/house_read_rug_art.py --check          verifies them, and that the rug's size in cells is the game's
    python3 tools/house_read_rug_art.py --preview DIR    also writes enlarged previews: the picture, the rug laid in the
                                                         kitchen floor around the table's and chairs' places, and a low view
"""
from pathlib import Path
from PIL import Image, ImageDraw
import argparse, io, random, re
import flicker

ROOT = Path(__file__).resolve().parents[1]
A = ROOT / 'src/main/resources/assets/the_oldest_house'
NS = 'the_oldest_house'
WIDE, DEEP = 9, 5
CELLS = WIDE * DEEP
SIZE = 256
FLOOR = f'{NS}:block/house_read/linoleum'
RUG = f'{NS}:block/house_read/kitchen_rug'
NAME = 'read_kitchen_rug'

# The old runner's palette, and the kitchen's sage for the buds.
BIND = (42, 30, 32)
NAVY = (47, 74, 92)
NAVY_DARK = (36, 56, 72)
RED = (123, 63, 54)
MADDER = (156, 62, 54)
GOLD = (199, 154, 91)
GOLD_DARK = (164, 122, 66)
CREAM = (217, 192, 138)
IVORY = (228, 212, 172)
SAGE = (122, 140, 108)
FRINGE = (232, 222, 196)
FRINGE_TIP = (206, 194, 164)

# The rug in the picture: its body, then a fringe out over the floor at the short ends.
X0, X1, Y0, Y1 = 6, 136, 2, 76
CX, CY = (X0 + X1) // 2, (Y0 + Y1) // 2
BAND = 11


def _rng(name):
    return random.Random(769 + sum(map(ord, name)) * 13)


def _jitter(c, k):
    return tuple(max(0, min(255, v + k)) for v in c[:3])


def _linoleum():
    with Image.open(A / 'textures/block/house_read/linoleum.png') as tile:
        return tile.convert('RGBA')


def _diamond(dx, dy):
    """A stepped distance from the middle: one a pixel across, four for every two rows, so the outlines climb in stairs."""
    return abs(dx) + 4 * ((abs(dy) + 1) // 2)


def _region(px, inside):
    """Fills the pixels inside a shape in one color and draws its edge (inside pixels with a neighbor outside) in another."""
    def paint(fill, edge=None, box=None):
        x0, y0, x1, y1 = box or (X0, Y0, X1, Y1)
        for y in range(y0, y1 + 1):
            for x in range(x0, x1 + 1):
                if not inside(x, y):
                    continue
                rim = edge is not None and any(not inside(x + dx, y + dy) for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))
                px[x, y] = (edge if rim else fill) + (255,)
    return paint


def rug():
    """The whole rug, sixteen pixels to a block, north at the top and west at the left, over the floor it lies on."""
    floor = _linoleum()
    im = Image.new('RGBA', (WIDE * 16, DEEP * 16))
    for bx in range(WIDE):
        for by in range(DEEP):
            im.paste(floor, (bx * 16, by * 16))
    px = im.load()
    rng = _rng('field')
    # The field, with a little abrash: the red runs in bands across the weave, from one fringe to the other.
    bands = {}
    for x in range(X0, X1 + 1):
        bands[x] = (0 if (x - X0) % 31 < 19 else 5) + (-3 if (x - X0) % 23 < 6 else 0)
    for y in range(Y0, Y1 + 1):
        for x in range(X0, X1 + 1):
            v = rng.random()
            px[x, y] = _jitter(RED, bands[x] + (6 if v > .93 else -6 if v < .08 else 0)) + (255,)
    # The border, ring by ring from the binding in: binding, cream guard, the navy main border, cream guard, a dotted gold guard.
    for y in range(Y0, Y1 + 1):
        for x in range(X0, X1 + 1):
            d = min(x - X0, X1 - x, y - Y0, Y1 - y)
            if d == 0:
                px[x, y] = BIND + (255,)
            elif d in (1, 9):
                px[x, y] = _jitter(CREAM, -4 if rng.random() < .12 else 0) + (255,)
            elif 2 <= d <= 8:
                px[x, y] = _jitter(NAVY, -4 if rng.random() < .14 else 3 if rng.random() < .08 else 0) + (255,)
            elif d == 10:
                along = x if y - Y0 == d or Y1 - y == d else y
                px[x, y] = (GOLD if along % 2 == 0 else BIND) + (255,)
    # The main border's motif, along its middle (five in from the edge): a gold rosette every eight pixels, a sage bud between.
    def rosette(x, y):
        for dy in range(-2, 3):
            for dx in range(-2, 3):
                s = abs(dx) + abs(dy)
                if s <= 2:
                    px[x + dx, y + dy] = (GOLD if s == 2 else MADDER if s == 1 else IVORY) + (255,)

    def bud(x, y, along_x):
        px[x, y] = IVORY + (255,)
        for k in (-1, 1):
            px[(x, y + k) if along_x else (x + k, y)] = SAGE + (255,)
    top, bottom, left, right = Y0 + 5, Y1 - 5, X0 + 5, X1 - 5
    for x in range(left, right + 1, 8):
        rosette(x, top); rosette(x, bottom)
        if x + 4 < right:
            bud(x + 4, top, True); bud(x + 4, bottom, True)
    for y in range(top, bottom + 1, 8):
        rosette(left, y); rosette(right, y)
        if y + 4 < bottom:
            bud(left, y + 4, False); bud(right, y + 4, False)
    # The field's own edges, and its corners: navy spandrels cut on the same stairs as the medallion, a red heart in each.
    fx0, fy0, fx1, fy1 = X0 + BAND, Y0 + BAND, X1 - BAND, Y1 - BAND
    field = (fx0, fy0, fx1, fy1)

    def corner(reach):
        # Outside the field counts as inside, so a spandrel's edge is drawn only where it meets the red.
        def inside(x, y):
            if not (fx0 <= x <= fx1 and fy0 <= y <= fy1):
                return True
            return _diamond(min(x - fx0, fx1 - x), min(y - fy0, fy1 - y)) <= reach
        return inside
    _region(px, corner(24))(NAVY, GOLD, field)
    _region(px, corner(11))(MADDER, CREAM, field)
    # The medallion: a stepped lozenge in rings, navy, ivory, red, navy, and a gold heart.
    def medallion(reach):
        return lambda x, y: _diamond(x - CX, y - CY) <= reach
    _region(px, medallion(32))(NAVY, BIND)
    _region(px, medallion(27))(IVORY, GOLD)
    _region(px, medallion(20))(MADDER, BIND)
    _region(px, medallion(12))(NAVY, GOLD)
    _region(px, medallion(6))(GOLD, GOLD_DARK)
    px[CX, CY] = MADDER + (255,)
    for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
        px[CX + dx, CY + dy] = IVORY + (255,)
    # Small flowers around the ivory ring, gold dots around the inner navy ring, small gold flowers along the outer navy one.
    def mirrored(points):
        return {(sx * dx, sy * dy) for dx, dy in points for sx in (1, -1) for sy in (1, -1)}
    for dx, dy in mirrored(((23, 0), (0, 11), (12, 6))):
        x, y = CX + dx, CY + dy
        px[x, y] = MADDER + (255,)
        for ex, ey in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            px[x + ex, y + ey] = NAVY + (255,)
    for dx, dy in mirrored(((9, 0), (0, 4), (5, 2))):
        px[CX + dx, CY + dy] = GOLD + (255,)
    for dx, dy in mirrored(((29, 0), (21, 4), (13, 8), (5, 12))):
        px[CX + dx, CY + dy] = CREAM + (255,)
    # A pendant at each end of the long way: a navy stem from the medallion's point to a small lozenge, then a cream finial.
    for side in (1, -1):
        for k in range(33, 37):
            px[CX + side * k, CY] = NAVY + (255,)
        lx = CX + side * 40
        _region(px, lambda x, y, lx=lx: abs(x - lx) + abs(y - CY) <= 3)(NAVY, BIND)
        px[lx, CY] = GOLD + (255,)
        for k in (44, 45, 46):
            px[CX + side * k, CY] = CREAM + (255,)
        px[CX + side * 45, CY - 1] = CREAM + (255,)
        px[CX + side * 45, CY + 1] = CREAM + (255,)
    # Small gold flowers scattered in the red, the same each way from the middle.
    def flower(x, y):
        px[x, y] = IVORY + (255,)
        for ex, ey in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            px[x + ex, y + ey] = GOLD + (255,)
        for ex, ey in ((1, 1), (-1, 1), (1, -1), (-1, -1)):
            px[x + ex, y + ey] = _jitter(RED, -14) + (255,)
    for dx, dy in mirrored(((0, 21), (18, 19), (35, 16), (37, 7), (50, 10))):
        flower(CX + dx, CY + dy)
    for dx, dy in mirrored(((9, 22), (27, 14), (44, 21), (47, 3), (27, 23))):
        px[CX + dx, CY + dy] = CREAM + (255,)
    # The fringe at both short ends: the warps knotted off in pairs, lying out over the floor.
    for y in range(Y0 + 1, Y1):
        if (y - Y0) % 3 == 0:
            continue
        for k in range(1, 5):
            color = FRINGE_TIP if k == 4 else _jitter(FRINGE, -10 if k == 1 else 0)
            px[X0 - k, y] = color + (255,)
            px[X1 + k, y] = color + (255,)
    return im


def texture():
    """The picture the cells take their tops from: the rug in its corner of a square for the atlas, the rest the floor."""
    floor = _linoleum()
    im = Image.new('RGBA', (SIZE, SIZE))
    for bx in range(SIZE // 16):
        for by in range(SIZE // 16):
            im.paste(floor, (bx * 16, by * 16))
    im.paste(rug(), (0, 0))
    return im


def uv(cell):
    """The cell's sixteen pixels of the picture, in model uv (sixteen to the picture's width)."""
    x, z = cell % WIDE, cell // WIDE
    k = 16 * 16 // SIZE
    return [x * k, z * k, (x + 1) * k, (z + 1) * k]


def model(cell):
    side = lambda face: {'uv': [0, 0, 16, 16], 'texture': '#floor', 'cullface': face}
    faces = {face: side(face) for face in ('down', 'north', 'south', 'west', 'east')}
    faces['up'] = {'uv': uv(cell), 'texture': '#rug', 'cullface': 'up'}
    return {'parent': 'minecraft:block/block', 'textures': {'particle': FLOOR, 'floor': FLOOR, 'rug': RUG},
            'elements': [{'from': [0, 0, 0], 'to': [16, 16, 16], 'faces': {f: faces[f] for f in ('down', 'up', 'north', 'south', 'west', 'east')}}]}


def outputs():
    out = {}
    buf = io.BytesIO()
    texture().save(buf, format='PNG')
    out['textures/block/house_read/kitchen_rug.png'] = buf.getvalue()
    for cell in range(CELLS):
        out[f'models/block/{NAME}_{cell}.json'] = (flicker.dumps(model(cell), indent=2) + '\n').encode()
    state = {'variants': {f'cell={cell}': {'model': f'{NS}:block/{NAME}_{cell}'} for cell in range(CELLS)}}
    out[f'blockstates/{NAME}.json'] = (flicker.dumps(state, indent=2) + '\n').encode()
    return out


def java_cells():
    """The game's own count of cells, from HouseReadRug."""
    text = (ROOT / 'src/main/java/io/github/knaitoe/theoldesthouse/labyrinth/HouseReadRug.java').read_text()
    wide, deep = (int(re.search(name + r'=(\d+)', text).group(1)) for name in ('WIDE', 'DEEP'))
    return wide, deep


# ---- Previews, for looking at: never shipped.
def _laid(out):
    """The kitchen's whole floor as the game lays it, x -5..5 and z -11..1 (the rug at x -4..4, z -7..-3), each rug cell's top
    cut from the shipped picture by its own model's uv."""
    import json
    floor = _linoleum()
    pic = Image.open(io.BytesIO(out['textures/block/house_read/kitchen_rug.png'])).convert('RGBA')
    im = Image.new('RGBA', (11 * 16, 13 * 16))
    for bx in range(11):
        for bz in range(13):
            x, z = bx - 5, bz - 11
            tile = floor
            if -4 <= x <= 4 and -7 <= z <= -3:
                cell = (z + 7) * WIDE + (x + 4)
                u0, v0, u1, v1 = json.loads(out[f'models/block/{NAME}_{cell}.json'])['elements'][0]['faces']['up']['uv']
                s = SIZE / 16
                tile = pic.crop((round(u0 * s), round(v0 * s), round(u1 * s), round(v1 * s)))
            im.paste(tile, (bx * 16, bz * 16))
    return im


def preview(out, folder):
    folder = Path(folder)
    folder.mkdir(parents=True, exist_ok=True)
    pic = Image.open(io.BytesIO(out['textures/block/house_read/kitchen_rug.png'])).convert('RGBA')
    pic.resize((SIZE * 6, SIZE * 6), Image.NEAREST).save(folder / 'kitchen_rug_texture_x6.png')
    laid = _laid(out)
    scale = 5
    big = laid.resize((laid.width * scale, laid.height * scale), Image.NEAREST)
    # The table's and chairs' places over the floor, as legs and outlines (the table x -2..2 at z -5, chairs N, S, W and E).
    over = Image.new('RGBA', big.size, (0, 0, 0, 0))
    d = ImageDraw.Draw(over)
    def block(x, z):
        return ((x + 5) * 16 * scale, (z + 11) * 16 * scale)
    def outline(x0, z0, x1, z1, color):
        a, b = block(x0, z0)
        c, e = block(x1 + 1, z1 + 1)
        d.rectangle((a + 6, b + 6, c - 6, e - 6), outline=color, width=4)
    outline(-2, -5, 2, -5, (250, 250, 240, 200))
    for x, z in ((0, -4), (0, -6), (-3, -5), (3, -5)):
        outline(x, z, x, z, (250, 240, 200, 170))
        a, b = block(x, z)
        for lx, lz in ((3, 3), (12, 3), (3, 12), (12, 12)):
            d.rectangle((a + lx * scale, b + lz * scale, a + (lx + 1) * scale, b + (lz + 1) * scale), fill=(60, 40, 30, 230))
    for x, lx in ((-2, 2), (2, 13)):
        a, b = block(x, -5)
        for lz in (2, 13):
            d.rectangle((a + lx * scale, b + lz * scale, a + (lx + 1) * scale, b + (lz + 1) * scale), fill=(60, 40, 30, 230))
    Image.alpha_composite(big, over).save(folder / 'kitchen_rug_in_floor_x5.png')
    # The same with the block grid drawn faintly, to see the rug cross every cell boundary unbroken.
    grid = big.copy()
    g = ImageDraw.Draw(grid)
    for k in range(0, grid.width + 1, 16 * scale):
        g.line((k, 0, k, grid.height), fill=(255, 255, 255, 60))
    for k in range(0, grid.height + 1, 16 * scale):
        g.line((0, k, grid.width, k), fill=(255, 255, 255, 60))
    grid.save(folder / 'kitchen_rug_cells_x5.png')
    # A low view across the floor from the kitchen door's side, as a reader at the table might see it.
    w, h = 1200, 640
    src = laid.resize((laid.width * 4, laid.height * 4), Image.NEAREST)
    sw, sh = src.size
    # Map the output's corners to the floor's: the far edge narrow at the top, the near edge wide at the bottom.
    far, near = (-sw * .12, sh * .02, sw * 1.12, sh * .02), (sw * .3, sh * .8, sw * .7, sh * .8)
    coeffs = _perspective([(0, 0), (w, 0), (w, h), (0, h)], [(far[0], far[1]), (far[2], far[3]), (near[2], near[3]), (near[0], near[1])])
    view = src.transform((w, h), Image.PERSPECTIVE, coeffs, Image.BILINEAR)
    sky = Image.new('RGBA', (w, h), (60, 58, 52, 255))
    Image.alpha_composite(sky, view).save(folder / 'kitchen_rug_low_view.png')


def _perspective(dst, src):
    """PIL's eight perspective coefficients taking output points dst to input points src."""
    rows, rhs = [], []
    for (x, y), (u, v) in zip(dst, src):
        rows.append([x, y, 1, 0, 0, 0, -u * x, -u * y]); rhs.append(u)
        rows.append([0, 0, 0, x, y, 1, -v * x, -v * y]); rhs.append(v)
    n = 8
    m = [r + [b] for r, b in zip(rows, rhs)]
    for i in range(n):
        p = max(range(i, n), key=lambda r: abs(m[r][i]))
        m[i], m[p] = m[p], m[i]
        for r in range(n):
            if r != i:
                f = m[r][i] / m[i][i]
                m[r] = [a - f * b for a, b in zip(m[r], m[i])]
    return [m[i][n] / m[i][i] for i in range(n)]


def main():
    p = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    p.add_argument('--check', action='store_true')
    p.add_argument('--preview', metavar='DIR')
    args = p.parse_args()
    assert java_cells() == (WIDE, DEEP), (java_cells(), (WIDE, DEEP))
    assert SIZE % 16 == 0 and 256 % SIZE == 0 and WIDE * 16 <= SIZE and DEEP * 16 <= SIZE, SIZE
    out = outputs()
    for path, raw in out.items():
        dest = A / path
        if args.check:
            assert dest.is_file(), path
            if path.endswith('.png'):
                with Image.open(dest) as actual, Image.open(io.BytesIO(raw)) as wanted:
                    assert actual.convert('RGBA').tobytes() == wanted.convert('RGBA').tobytes(), path
            else:
                assert dest.read_bytes() == raw, path
        else:
            dest.parent.mkdir(parents=True, exist_ok=True)
            dest.write_bytes(raw)
    if args.preview:
        preview(out, args.preview)
    print(f'{len(out)} kitchen rug resources match: one rug in {CELLS} floor cells.' if args.check else f'Wrote {len(out)} kitchen rug resources.')


if __name__ == '__main__':
    main()

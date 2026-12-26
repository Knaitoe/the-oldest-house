"""0.4.840 (docs/TILES_0_4_840.md): what the tools that draw the rooms' and the painted halls' tiles share beside tools/looks.py: flecks strewn evenly over
a tile, boards with their grain and their ends, mud along a wall, and a mark drawn by hand, sign by sign, where chance would sooner or later draw a letter or an arrow.
"""


def strewn(rnd, many, apart, free=lambda x, y: True, size=16):
    """Places for `many` flecks, no two of them nearer than `apart`, the next tile's counted too. Thrown down by chance alone some lie in a knot, and a knot is
    what the eye finds again in the next square."""
    out = []
    for _ in range(4000):
        if len(out) == many:
            return out
        x, y = rnd.randrange(size), rnd.randrange(size)
        far = all(min(abs(x - a), size - abs(x - a)) ** 2 + min(abs(y - b), size - abs(y - b)) ** 2 >= apart ** 2 for a, b in out)
        if far and free(x, y):
            out.append((x, y))
    raise ValueError(f'no room for {many} flecks {apart} apart')


def _shift(im, p, k):
    im.putpixel(p, tuple(max(0, min(255, v + k)) for v in im.getpixel(p)[:3]) + (255,))


def grain(im, rnd, many, lanes, tones, long=(3, 6), across=False):
    """The grain of boards, laid on the tile itself: `many` faint runs along them, each a few pixels long and one wide, in the pixel columns `lanes` (in rows,
    if the boards lie `across`), lighter and darker by turns. Where one would lie on another it stops, for the two together would be a mark."""
    lanes = list(lanes); rnd.shuffle(lanes); there = set()
    for i in range(many):
        lane, at = lanes[i % len(lanes)], rnd.randrange(16)
        for a in range(at, min(16, at + rnd.randint(*long))):
            p = (a, lane) if across else (lane, a)
            if p in there:
                break
            there.add(p); _shift(im, p, tones[i % len(tones)])


def end(im, board, at, k, nail=0, across=False):
    """Where a board ends, drawn on the tile itself: a dark line over the lanes `board` (first and last) at the height `at`, and if there is a `nail`, one
    plain nail three pixels off it. Two of them, or one that touched the line, made a figure of it: a table, a face, a letter."""
    first, last = board
    for lane in range(first, last + 1):
        _shift(im, (at, lane) if across else (lane, at), k)
    if nail:
        lane, by = first + 1 + at % 2, at + 3 if at < 8 else at - 3
        _shift(im, (by, lane) if across else (lane, by), nail)


def adzed(im, rnd, many, apart, tones, free=lambda x: True, upright=False):
    """The marks of the adze in hewn timber, drawn on the tile itself: `many` shallow bites three pixels long across the grain, each lit along one side and dark
    along the other (`tones`), only in pixel columns that are `free`, and no two nearer than `apart`, for two that met at a seam would make a cross of it. Set
    at even heights, as they had been, they made lines from block to block."""
    bite = lambda x, y: [((x, y + i), (x + 1, y + i)) if upright else ((x + i, y), (x + i, y + 1)) for i in range(3)]
    for x, y in strewn(rnd, many, apart, lambda x, y: all(max(p) < 16 and free(p[0]) for pair in bite(x, y) for p in pair)):
        for lit, dark in bite(x, y):
            _shift(im, lit, tones[0]); _shift(im, dark, tones[1])


# How high mud has been splashed up a wall's foot, by look and pixel column. Every look begins and ends at one height, so that one block's mud goes on in the
# next, and the heights go in short runs: column by column by chance they made a comb of it, and hills with bare ground between them made a row of hedgehogs.
SPLASHED = ('1122111331122211', '1112331112211321', '1221112231113311', '1133221111223111')


def mud(im, rnd, look, color):
    """Mud along the foot of a wall, drawn on the tile itself."""
    c = tuple(int(color[i:i + 2], 16) for i in (1, 3, 5)) + (255,)
    for x, high in enumerate(SPLASHED[look]):
        for y in range(im.height - int(high), im.height):
            im.putpixel((x, y), c); _shift(im, (x, y), rnd.randint(-7, 5))


def drawn(im, at, rows, tones):
    """A mark laid over a copy of the tile. Each sign in `rows` is one of `tones`: a number darkens or lightens the pixel that is there by so much in all three
    channels, a color takes its place, and a sign that is not among them leaves it. A mark that ran out over the edge would be cut off there by a neighbor."""
    im = im.copy()
    for j, row in enumerate(rows):
        for i, sign in enumerate(row):
            if sign in tones:
                x, y, tone = at[0] + i, at[1] + j, tones[sign]
                assert 0 < x < im.width - 1 and 0 <= y < im.height, ('a mark runs out of its tile', at, rows)
                if isinstance(tone, int):
                    _shift(im, (x, y), tone)
                else:
                    im.putpixel((x, y), tuple(tone[:3]) + (255,))
    return im

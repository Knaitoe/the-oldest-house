"""0.4.839 (docs/UNFINISHED_CORNERS_0_4_839.md, docs/TILES_0_4_840.md): a tile with more than one look, and the marks its further looks carry.

A crack or a scuff drawn into a tile is in every square the tile is laid in, and what was meant for wear comes out as a pattern. So the tile itself is
drawn plain and laid the most, and what marks it lies on further pictures of its own that turn up now and then; where nothing in a picture says which way is
up, each is turned as well, and one drawing makes four. The game picks a look by the spot, so everybody sees the same one there, in old worlds too.
"""
import math
import random

NS = 'the_oldest_house:'
EVERY_WAY = (0, 90, 180, 270)


def looks(images, data, block, picture, plain, marked, turns=(0,), key='{}.png'.format, mirrored=False):
    """`block` is the block's id and `picture` its plain picture, which the tool has drawn already; `plain` how often it is laid; `marked` the further
    pictures, each with how often; `key` the name a picture goes by in `images`. With `mirrored` each of the further pictures also comes left for right, which
    is for whatever has no joint along its left or right side. Adds the pictures and models, and writes the block's states anew."""
    model = data[f'blockstates/{block}.json']['variants']['']
    model = (model[0] if isinstance(model, list) else model)['model'].split(':')[1]
    own = data[f'models/{model}.json']
    assert own == {'parent': 'minecraft:block/cube_all', 'textures': {'all': NS + picture}} and key(picture) in images, (block, picture, own)
    every = []
    for v, (im, often) in enumerate([(None, plain), *marked]):
        n = f'_{v}' if v else ''
        if v:
            images[key(picture + n)] = im
            data[f'models/{model}{n}.json'] = {'parent': 'minecraft:block/cube_all', 'textures': {'all': NS + picture + n}}
        every += [{'model': NS + model + n, **({'y': y} if y else {}), 'weight': often} for y in turns]
        if v and mirrored:
            data[f'models/{model}{n}_mirrored.json'] = {'parent': 'minecraft:block/cube_mirrored_all', 'textures': {'all': NS + picture + n}}
            every += [{'model': NS + model + n + '_mirrored', 'weight': often}]
    data[f'blockstates/{block}.json'] = {'variants': {'': every}}


def turned(data, *blocks):
    """A grain that has no way up: its one picture is laid in all four turns, and what is lighter or darker in it stands at another place each time. Not for
    what has a joint at its edge, furrows, boards or stripes."""
    for block in blocks:
        states = data[f'blockstates/{block}.json']['variants']
        assert list(states) == [''] and 'model' in states[''], (block, states)
        states[''] = [{**states[''], **({'y': y} if y else {})} for y in EVERY_WAY]


def laid(data, *blocks):
    """0.4.855: what runs one way, a runner between its borders or a floor of boards, lies the way the game says it was laid (LaidBlock), so that it still runs
    along its hall where that is laid behind a door that looks another way. Comes last: it turns every look the block has."""
    for block in blocks:
        states = data[f'blockstates/{block}.json']['variants']
        assert list(states) == [''], (block, list(states))
        every = states.pop('')
        for i, way in enumerate(('north', 'east', 'south', 'west')):
            now = []
            for one in every if isinstance(every, list) else [every]:
                one = {**one, 'y': (one.get('y', 0) + 90 * i) % 360}
                now.append(one if one['y'] else {k: v for k, v in one.items() if k != 'y'})
            states[f'laid={way}'] = now if isinstance(every, list) else now[0]


# The marks. Each is laid over a copy of the picture and lies wholly inside it: one that ran out over the edge would be cut off there by a neighbor.

def _rgb(c):
    return tuple(int(c[i:i + 2], 16) for i in (1, 3, 5)) if isinstance(c, str) else tuple(c[:3])


def tint(im, x, y, to, much):
    """One pixel drawn some way toward another color; `to` may be a number instead, which only darkens or lightens it."""
    if 0 <= x < im.width and 0 <= y < im.height:
        p = im.getpixel((x, y))
        if p[3]:
            c = tuple(v + to for v in p[:3]) if isinstance(to, int) else _rgb(to)
            im.putpixel((x, y), tuple(max(0, min(255, round(a + (b - a) * much))) for a, b in zip(p, c)) + (p[3],))


def crack(im, at, run, steps, seed, to=-34):
    """A crack from `at` the way `run` points (each of its two steps -1, 0 or 1), never straight for more than two pixels, and faint at either end."""
    im = im.copy(); rnd = random.Random(seed); (x, y), (dx, dy) = at, run
    ways = [(dx, dy), (dx, 0), (0, dy)] if dx and dy else [(dx, dy), (dx or 1, dy or 1), (dx or -1, dy or -1)]
    last = []
    for i in range(steps):
        assert 0 < x < im.width - 1 and 0 < y < im.height - 1, ('a crack runs out of its tile', at, run, steps, seed, (x, y))
        tint(im, x, y, to, .5 if i in (0, steps - 1) else 1)
        step = rnd.choice([w for w in ways if last[-2:] != [w, w]]); last.append(step)
        x += step[0]; y += step[1]
    return im


def spot(im, at, r, seed, to=-22, much=1, rim=False):
    """Something that soaked in or was spilled, a few pools run together: strongest in the middle and broken at its edge, or, with `rim`, dried to a ring."""
    im = im.copy(); rnd = random.Random(seed); pools = [(*at, r * .7)]
    for _ in range(3):
        way = rnd.uniform(0, 2 * math.pi); pools.append((at[0] + math.cos(way) * r * .5, at[1] + math.sin(way) * r * .5, r * rnd.uniform(.35, .6)))
    for y in range(im.height):
        for x in range(im.width):
            d = min(math.hypot(x - cx, y - cy) / out for cx, cy, out in pools) + rnd.uniform(-.1, .1)
            if d <= 1:
                tint(im, x, y, to, much * ((1 if d > .7 else .3) if rim else (1 if d < .62 else .5)))
    return im


def cells(points, size=16):
    """Stones or plates that fill a tile and go on across its edges: for each pixel the number of the point it is nearest to, and how far it is inside that
    one's border (0 on the border itself)."""
    out = {}
    for y in range(size):
        for x in range(size):
            near = sorted((min(math.hypot(x - px - ox, y - py - oy) for ox in (-size, 0, size) for oy in (-size, 0, size)), i) for i, (px, py) in enumerate(points))
            out[x, y] = near[0][1], near[1][0] - near[0][0]
    return out

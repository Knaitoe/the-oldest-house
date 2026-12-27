"""0.4.827: what the tools that draw the old painted textures again have in common (docs/TEXTURES_0_4_827.md).

A Sheet holds the faces of a piece side by side, a pixel of the picture to a pixel of the model, and part() is one box of a model with
each face on its own patch of the sheet. finish() writes or checks what a tool draws, and keeps the record in art/inventory/redrawn/ of
every picture the 0.4.100 inventory knows that was drawn again under its old name (tools/verify_character_art.py reads those records).
"""
from pathlib import Path
import argparse
import hashlib
import json
import math
import random
import textwrap
import flicker
from PIL import Image, ImageDraw
from draw_cold_room_art import rgb, shade

ROOT = Path(__file__).resolve().parents[1]
A = ROOT / 'src/main/resources/assets/the_oldest_house'
NS = 'the_oldest_house:'
RECORDS = ROOT / 'art/inventory/redrawn'
CATALOG = ROOT / 'art/inventory/character_review_04100.json'
FACES = ('north', 'south', 'east', 'west', 'up', 'down')


def mix(c1, c2, t):
    a, b = (rgb(c) if isinstance(c, str) else c[:3] for c in (c1, c2))
    return '#%02x%02x%02x' % tuple(round(a[i] + (b[i] - a[i]) * t) for i in range(3))


def tone(c, k):
    return '#%02x%02x%02x' % shade(c, k)[:3]


def art(rows, ink):
    """A picture written out: a letter to a pixel, each letter a color of `ink` (a space or a letter without one stays clear)."""
    rows = [r.strip() for r in textwrap.dedent(rows).strip('\n').split('\n')]
    assert len({len(r) for r in rows}) == 1, ('Uneven rows', [len(r) for r in rows], rows[0])
    im = Image.new('RGBA', (len(rows[0]), len(rows)), (0, 0, 0, 0))
    for y, r in enumerate(rows):
        for x, c in enumerate(r):
            if c in ink:
                im.putpixel((x, y), shade(ink[c], 0))
    return im


def flat(w, h, color, seed, spread=2):
    """One color, a shade or two from pixel to pixel."""
    rnd = random.Random(seed); im = Image.new('RGBA', (w, h))
    for y in range(h):
        for x in range(w):
            im.putpixel((x, y), shade(color, rnd.randint(-spread, spread)))
    return im


def speck(im, seed, colors, share):
    """A few pixels of other colors, never two touching."""
    rnd = random.Random(seed); done = set(); w, h = im.size
    for _ in range(round(w * h * share)):
        x, y = rnd.randrange(w), rnd.randrange(h)
        if any((x + dx, y + dy) in done for dx in (-1, 0, 1) for dy in (-1, 0, 1)):
            continue
        done.add((x, y)); im.putpixel((x, y), shade(rnd.choice(colors), 0))
    return im


class Sheet:
    """Square, sixteen pixels or a multiple of it to a side. The patches are laid when the first of them is asked for, the largest first."""
    def __init__(self, name, size=16):
        self.name, self.size, self.pictures, self.at = name, size, {}, None

    def put(self, key, im):
        assert key not in self.pictures and self.at is None, key
        self.pictures[key] = im

    def lay(self):
        if self.at is None:
            self.at, taken = {}, set()
            for key, im in sorted(self.pictures.items(), key=lambda kv: (-kv[1].width * kv[1].height, kv[0])):
                w, h = im.size
                spot = next(((x, y) for y in range(self.size - h + 1) for x in range(self.size - w + 1)
                             if not any((x + i, y + j) in taken for j in range(h) for i in range(w))), None)
                assert spot, (self.name, key, (w, h), 'does not fit')
                self.at[key] = spot; taken |= {(spot[0] + i, spot[1] + j) for j in range(h) for i in range(w)}
        return self.at

    def image(self):
        """What is left free takes the color beside it, so that the smaller copies the game draws farther off have no dark rim."""
        im = Image.new('RGBA', (self.size, self.size), (0, 0, 0, 0)); boxes = [(*self.lay()[k], *p.size) for k, p in self.pictures.items()]
        for k, p in self.pictures.items():
            im.paste(p, self.at[k])
        px = im.load(); filled = {}
        for y in range(self.size):
            for x in range(self.size):
                if not any(ax <= x < ax + w and ay <= y < ay + h for ax, ay, w, h in boxes):
                    _, ax, ay, w, h = min((max(ax - x, 0, x - ax - w + 1) + max(ay - y, 0, y - ay - h + 1), ax, ay, w, h) for ax, ay, w, h in boxes)
                    filled[x, y] = px[min(max(x, ax), ax + w - 1), min(max(y, ay), ay + h - 1)]
        for at, c in filled.items():
            px[at] = c
        return im

    def uv(self, spec, w, h, stretch):
        key, dx, dy = spec if isinstance(spec, tuple) else (spec, 0, 0)
        turned = key.startswith('!'); key = key.lstrip('!'); (x, y), (pw, ph) = self.lay()[key], self.pictures[key].size
        if stretch:
            w, h = pw, ph
        assert dx + w <= pw + 1e-6 and dy + h <= ph + 1e-6, (self.name, key, (w, h), 'is more than its patch', (pw, ph))
        k = 16 / self.size
        u = [round(v * k, 4) for v in (x + dx, y + dy, x + dx + w, y + dy + h)]
        return [u[2], u[3], u[0], u[1]] if turned else u


def size_of(lo, hi, face):
    x, y, z = (hi[i] - lo[i] for i in range(3))
    return {'north': (x, y), 'south': (x, y), 'east': (z, y), 'west': (z, y), 'up': (x, z), 'down': (x, z)}[face]


def seen(elements, turn):
    """The least and the greatest across and up of a thing made of boxes, turned as the game turns it for a slot, from the middle of its block."""
    def turned(p, angles):
        x, y, z = p; a, b, c = (math.radians(v) for v in angles)
        x, y = x * math.cos(c) - y * math.sin(c), x * math.sin(c) + y * math.cos(c)
        x, z = x * math.cos(b) + z * math.sin(b), z * math.cos(b) - x * math.sin(b)
        return x, y * math.cos(a) - z * math.sin(a), y * math.sin(a) + z * math.cos(a)
    at = []
    for e in elements:
        r = e.get('rotation'); o = r['origin'] if r else (0, 0, 0)
        for x in (e['from'][0], e['to'][0]):
            for y in (e['from'][1], e['to'][1]):
                for z in (e['from'][2], e['to'][2]):
                    p = (x - o[0], y - o[1], z - o[2])
                    if r:
                        p = turned(p, [r['angle'] if r['axis'] == axis else 0 for axis in 'xyz'])
                    at.append(turned([p[i] + o[i] - 8 for i in range(3)], turn))
    return min(p[0] for p in at), min(p[1] for p in at), max(p[0] for p in at), max(p[1] for p in at)


def in_slot(elements, gui, fill=0):
    """
    0.4.846: how a thing made of boxes stands in its slot of the inventory: seen from the angle `gui` gives, its middle in the slot's middle, at the scale `gui`
    gives or as much smaller as it must be to stay within the slot's sixteen pixels. (Plates, coats and a compass had hung over the edge.) A small thing is
    brought up to `fill` pixels.
    """
    turn = gui.get('rotation', [0, 0, 0]); x0, y0, x1, y1 = seen(elements, turn); size = max(x1 - x0, y1 - y0)
    scale = math.floor(min(max(gui['scale'][0], fill / size), 15.5 / size) * 100 + 1e-6) / 100
    return {'rotation': list(turn), 'translation': [round(-scale * (x0 + x1) / 2, 2) + 0.0, round(-scale * (y0 + y1) / 2, 2) + 0.0, 0], 'scale': [scale] * 3}


def _where(lo, hi, face):
    """The game's own place for a face on its picture, brought back onto the picture where the box reaches beyond its cell."""
    x0, y0, z0, x1, y1, z1 = *lo, *hi
    u = {'north': (16 - x1, 16 - y1), 'south': (x0, 16 - y1), 'west': (z0, 16 - y1), 'east': (16 - z1, 16 - y1), 'up': (x0, z0), 'down': (x0, 16 - z1)}[face]
    w, h = size_of(lo, hi, face); assert w <= 16 and h <= 16, (lo, hi)
    at = []
    for v, n in zip(u, (w, h)):
        v %= 16
        at.append(v if v + n <= 16 else 16 - n)
    return [round(v, 4) for v in (at[0], at[1], at[0] + w, at[1] + h)]


def part(sheet, lo, hi, all_=None, stretch=False, spin=None, only=None, **faces):
    """One box. A face names a patch of the sheet ('!' turns it half round; (patch, across, down) starts inside it) or, with '#', another picture."""
    out = {}
    for f in only or FACES:
        spec = faces.get(f, all_)
        if spec is None:
            continue
        w, h = size_of(lo, hi, f)
        if w <= 0 or h <= 0:
            continue
        if isinstance(spec, str) and spec.startswith('#'):
            out[f] = {'uv': _where(lo, hi, f), 'texture': spec}
        else:
            out[f] = {'uv': sheet.uv(spec, w, h, stretch), 'texture': '#s'}
    e = {'from': [round(v, 4) for v in lo], 'to': [round(v, 4) for v in hi], 'faces': out}
    if spin:
        e['rotation'] = spin
    return e


def model(sheet, elements, particle=None, occlusion=True, render=None, **other):
    named = {f['texture'][1:] for e in elements for f in e['faces'].values()}
    textures = {k: v for k, v in {'s': NS + sheet.name if sheet else None, **other}.items() if k in named}
    m = {'ambientocclusion': occlusion, 'textures': {**textures, 'particle': textures.get('s') if particle else next(iter(other.values()), textures.get('s'))}, 'elements': elements}
    if render:
        m['render_type'] = 'minecraft:' + render
    return m


def known():
    return json.loads(CATALOG.read_text())['unchanged_png_sha256']


def finish(doc, family, pictures, data, what, record=True):
    """Writes or checks a tool's pictures ({'block/x': image}) and its other files ({'models/block/x.json': object})."""
    args = argparse.ArgumentParser(description=doc); args.add_argument('--check', action='store_true')
    args.add_argument('--sheet', default=None, help='also write a contact sheet of every picture to this path')
    opts = args.parse_args(); check = opts.check
    for rel, im in pictures.items():
        path = A / 'textures' / (rel + '.png')
        if check:
            with Image.open(path) as actual:
                assert actual.convert('RGBA').tobytes() == im.convert('RGBA').tobytes() and actual.size == im.size, rel
        else:
            path.parent.mkdir(parents=True, exist_ok=True); im.save(path, optimize=True)
    for rel, obj in data.items():
        path = A / rel
        for ref in obj.get('textures', {}).values():
            if ref.startswith(NS):
                assert (A / 'textures' / (ref[len(NS):] + '.png')).is_file(), (rel, ref)
        if check:
            assert json.loads(path.read_text()) == flicker.settled(obj), rel
        else:
            path.parent.mkdir(parents=True, exist_ok=True); path.write_text(flicker.dumps(obj, indent=2) + '\n')
    if record:
        old = known(); rows = []
        for rel, im in sorted(pictures.items()):
            path = f'src/main/resources/assets/the_oldest_house/textures/{rel}.png'
            if path in old:
                rows.append({'path': path, 'review_04100_sha256': old[path], 'sha256': hashlib.sha256((ROOT / path).read_bytes()).hexdigest(), 'size': list(im.size)})
        text = json.dumps({'authorization': 'Owner, 23 December 2026: "when you come across textures like this, where the quality is out of whack with the rest of the mod/minecraft, please revise them."',
                           'repainted': rows}, indent=1) + '\n'
        place = RECORDS / (family + '.json')
        if check:
            assert place.read_text() == text, place
        else:
            place.parent.mkdir(parents=True, exist_ok=True); place.write_text(text)
    if opts.sheet:
        contact(pictures, opts.sheet)
    print(('Verified ' if check else 'Drew ') + f'{what}: {len(pictures)} pictures, {len(data)} models and states.')


def contact(pictures, path, cell=176, wide=8):
    names = sorted(pictures); high = -(-len(names) // wide); s = Image.new('RGBA', (wide * (cell + 8), high * (cell + 22)), (28, 28, 30, 255)); pen = ImageDraw.Draw(s)
    for i, n in enumerate(names):
        im = pictures[n].convert('RGBA'); im = im.crop((0, 0, im.width, min(im.height, im.width * 2))); k = cell / max(im.size)
        im = im.resize((round(im.width * k), round(im.height * k)), 0); x, y = i % wide * (cell + 8), i // wide * (cell + 22)
        s.paste(im, (x, y), im); pen.text((x, y + cell + 3), n.split('/', 1)[-1], fill=(230, 230, 230, 255))
    s.save(path)

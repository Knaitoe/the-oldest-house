"""0.4.843: what the tools have in common that build a piece box by box and draw every face of it in its own size (tools/draw_institute_ward.py,
tools/draw_camp_decor.py, tools/draw_deck_fittings.py, tools/draw_trailer_fixtures.py).

A face is given as a picture exactly as large as itself, or as a painter: a function that is asked for a picture of so many pixels by so many. So a drawer's
front cannot turn up on a table leg, and no picture is squeezed. Equal pictures are laid on the sheet once. What lies on top of a piece is given the way
somebody standing before it sees it. redrawn.part() and redrawn.model() do the rest.
"""
import math
import redrawn
from redrawn import FACES, NS, Sheet, flat, mix, model, part, size_of, tone
from draw_cold_room_art import rgb


def put(im, x, y, c):
    if 0 <= x < im.width and 0 <= y < im.height:
        im.putpixel((x, y), (*(rgb(c) if isinstance(c, str) else c)[:3], 255))


def art(rows, ink):
    """redrawn.art(), which also takes the rows one by one."""
    return redrawn.art(rows if isinstance(rows, str) else '\n'.join(rows), ink)


# ------------------------------------------------------------------------------------------------ painters
def even(base, spread=1):
    """One color, hardly a shade from pixel to pixel."""
    return lambda w, h: flat(w, h, base, f'{base} {w} {h}', spread)


def plate(base, light=9, dark=-15, chips=(), bare='#5b5048', stain='#9c7a5c', spread=1):
    """A sheet of painted metal or a board: its upper and left edge take the light, the lower and right one lie in shadow. `chips` are pixels at an edge
    where a knock has taken the paint off; one counted from the other end is negative."""
    def paint(w, h):
        im = flat(w, h, base, f'{base} {w} {h}', spread)
        for x in range(w):
            for y in range(h):
                if w > 1 and x == w - 1 or h > 1 and y == h - 1:
                    put(im, x, y, tone(base, dark))
                elif h > 1 and y == 0:
                    put(im, x, y, tone(base, light))
                elif w > 1 and x == 0:
                    put(im, x, y, tone(base, light // 2))
        gone = {(x % w, y % h) for x, y in chips}
        for x, y in sorted(gone):
            assert x in (0, 1, w - 2, w - 1) or y in (0, 1, h - 2, h - 1), ('paint chips at an edge', (w, h), (x, y))
            put(im, x, y, bare)
            if y + 1 < h and (x, y + 1) not in gone:
                put(im, x, y + 1, mix(base, stain, .45))
        return im
    return paint


def tube(base, foot=0, rubber='#2e2f30', lift=14):
    """A tube or a post standing up: light down one side of it and dark down the other, on `foot` pixels of black rubber."""
    def paint(w, h):
        im = flat(w, h, base, f'{base} {w} {h}', 1)
        for x in range(w):
            for y in range(h):
                if w > 1 and x in (0, w - 1):
                    put(im, x, y, tone(base, lift if x == 0 else -lift - 4))
                if y >= h - foot:
                    put(im, x, y, tone(rubber, 0 if x else 14))
        return im
    return paint


def lying(base, lift=14):
    """The same tube lying: light along its upper side and dark along the lower."""
    def paint(w, h):
        im = flat(w, h, base, f'{base} {w} {h}', 1)
        for x in range(w):
            if h > 1:
                put(im, x, 0, tone(base, lift)); put(im, x, h - 1, tone(base, -lift - 4))
        return im
    return paint


# ------------------------------------------------------------------------------------------------ boxes
class Boxwork:
    """One sheet and the pieces drawn on it. The sheet is as small as its pictures allow."""
    def __init__(self, name):
        self.sheet, self.keys, self.pieces = Sheet(name), {}, {}

    def key(self, im):
        im = im.convert('RGBA'); known = (im.size, im.tobytes())
        if known not in self.keys:
            self.keys[known] = f'p{len(self.keys):03d}'; self.sheet.put(self.keys[known], im)
        return self.keys[known]

    def box(self, x0, y0, z0, x1, y1, z1, all_=None, spin=None, glow=None, of=None, **faces):
        """`all_` is for every face not named on its own; None leaves a face out, '#name' is another picture at the game's own place on it, and with
        `of` (from whole()) a face takes what falls on it of the picture of the whole."""
        lo, hi = (x0, y0, z0), (x1, y1, z1); assert all(a < b for a, b in zip(lo, hi)), (lo, hi); out = {}
        for f in FACES:
            face = faces.pop(f, of['faces'][f] if of else all_); w, h = (math.ceil(v - 1e-6) for v in size_of(lo, hi, f))
            if of and face is not None and face is of['faces'][f]:
                (a, b, c), (d, e, g) = of['lo'], of['hi']
                x, y = {'north': (d - x1, e - y1), 'south': (x0 - a, e - y1), 'west': (z0 - c, e - y1), 'east': (g - z1, e - y1), 'up': (d - x1, g - z1), 'down': (x0 - a, g - z1)}[f]
                assert x == int(x) and y == int(y) and x + w <= face.width and y + h <= face.height, (lo, hi, f)
                face = face.crop((int(x), int(y), int(x) + w, int(y) + h))
            if callable(face):
                face = face(w, h)
            if face is None or isinstance(face, str):
                out[f] = face
                continue
            assert face.size == (w, h), (self.sheet.name, lo, hi, f, 'is', (w, h), 'and its picture', face.size)
            out[f] = self.key(face.rotate(180) if f == 'up' else face)
        assert not faces, faces
        return {'lo': lo, 'hi': hi, 'faces': out, 'spin': spin, 'glow': glow}

    @staticmethod
    def whole(x0, y0, z0, x1, y1, z1, all_=None, **faces):
        """The pictures of something that is put together of several boxes, drawn as if it were one."""
        lo, hi = (x0, y0, z0), (x1, y1, z1); out = {}
        for f in FACES:
            face = faces.pop(f, all_); w, h = (math.ceil(v - 1e-6) for v in size_of(lo, hi, f)); out[f] = face(w, h) if callable(face) else face
            assert out[f] is None or out[f].size == (w, h), (lo, hi, f, (w, h), out[f].size)
        assert not faces, faces
        return {'lo': lo, 'hi': hi, 'faces': out}

    def piece(self, name, elements, **told):
        """`told` goes to redrawn.model(): the pictures of materials by name, the first of them what its crumbs are made of, `render` for glass."""
        assert name not in self.pieces, name
        self.pieces[name] = (elements, told)

    def fit(self):
        for size in (16, 32, 48, 64):
            self.sheet.size, self.sheet.at = size, None
            try:
                return self.sheet.lay()
            except AssertionError:
                if size == 64:
                    raise

    def models(self):
        out = {}; self.fit()
        for name, (elements, told) in self.pieces.items():
            made = []
            for e in elements:
                one = part(self.sheet, e['lo'], e['hi'], None, spin=e['spin'], **e['faces']); assert one['faces'], (name, e['lo'], e['hi'])
                if e['glow'] is not None:
                    one['shade'] = False; one['neoforge_data'] = {'block_light': e['glow'], 'sky_light': 0}
                made.append(one)
            out[name] = model(self.sheet, made, **told)
        return out


def lifted(elements, by):
    """The same boxes, so much higher."""
    out = []
    for e in elements:
        spin = e['spin'] and {**e['spin'], 'origin': [e['spin']['origin'][0], e['spin']['origin'][1] + by, e['spin']['origin'][2]]}
        out.append({**e, 'lo': (e['lo'][0], e['lo'][1] + by, e['lo'][2]), 'hi': (e['hi'][0], e['hi'][1] + by, e['hi'][2]), 'spin': spin})
    return out


def extent(elements):
    return tuple(min(e['lo'][i] for e in elements) for i in range(3)), tuple(max(e['hi'][i] for e in elements) for i in range(3))


def weighted(models, turns=(0,), y=0):
    """Several looks under one key: `models` is a list of (model, how often)."""
    every = [{'model': NS + m, **({'y': (y + t) % 360} if (y + t) % 360 else {}), 'weight': often} for m, often in models for t in turns]
    return every

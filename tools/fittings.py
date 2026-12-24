"""0.4.830: what the tools have in common that draw a family of fittings, one block of many kinds (tools/draw_lake_landing.py, tools/draw_lake_house_rooms.py).

A Family holds the materials (pictures of sixteen pixels), the sheets a piece's own faces lie on, and the pieces, each a list of boxes in the
model's own pixels, drawn as it stands facing north. One pixel of a picture is a pixel of the model throughout. write() makes the models and the
block's states out of them, and refuses a kind nobody drew, a picture nothing uses, and a face larger than its patch.
"""
import json
import random
import sys
import flicker
from PIL import Image
from redrawn import A, NS, ROOT, Sheet, finish, flat, model, part, speck, tone
from draw_cold_room_art import rgb, shade

FACING_Y = {'north': 0, 'east': 90, 'south': 180, 'west': 270}


def put(im, x, y, c):
    if 0 <= x < im.width and 0 <= y < im.height:
        im.putpixel((x, y), (*(rgb(c) if isinstance(c, str) else c)[:3], 255))


def grain(base, seed, along='x', joints=0, spread=5, knots=2):
    """Boards or a single timber: long streaks a shade apart, a knot or two, and a dark joint every `joints` pixels."""
    rnd = random.Random(seed); im = Image.new('RGBA', (16, 16))
    for v in range(16):
        lift = rnd.choice((-6, -3, 0, 0, 3, 5)); u = 0
        while u < 16:
            run = rnd.randint(3, 8); step = rnd.randint(-spread, spread)
            for k in range(u, min(16, u + run)):
                im.putpixel((k, v) if along == 'x' else (v, k), shade(base, lift + step + rnd.randint(-1, 1)))
            u += run
    for _ in range(knots):
        u, v = rnd.randrange(2, 13), rnd.randrange(1, 14)
        for d, k in ((0, -34), (1, -22)):
            im.putpixel((u + d, v) if along == 'x' else (v, u + d), shade(base, k))
    if joints:
        for v in range(joints - 1, 16, joints):
            for u in range(16):
                im.putpixel((u, v) if along == 'x' else (v, u), shade(base, -48 + rnd.randint(-3, 3)))
    return im


def linen(base, seed, creases=5):
    rnd = random.Random(seed); im = flat(16, 16, base, seed, 2)
    for _ in range(creases):
        x, y, n = rnd.randrange(12), rnd.randrange(16), rnd.randint(3, 6)
        for k in range(n):
            put(im, x + k, y + (k // 3), tone(base, -12))
    return im


def stair_states(model, extra='', uvlock=True):
    """The states of a flight of stairs, the game's own way: models `model`_straight, _inner and _outer, drawn rising to the east."""
    out = {}
    for facing, y0 in {'east': 0, 'south': 90, 'west': 180, 'north': 270}.items():
        for half in ('bottom', 'top'):
            for shape in ('straight', 'inner_left', 'inner_right', 'outer_left', 'outer_right'):
                y = y0 - (90 if half == 'bottom' and shape.endswith('left') else 0) + (90 if half == 'top' and shape.endswith('right') else 0)
                v = {'model': f'{model[0]}_{shape.split("_")[0]}{model[1]}', **({'x': 180} if half == 'top' else {}), **({'y': y % 360} if y % 360 else {})}
                if len(v) > 1 and uvlock:
                    v['uvlock'] = True
                out[f'{extra}facing={facing},half={half},shape={shape}'] = v
    return out


class Patches(Sheet):
    """A sheet whose patches may stand a face up to a third larger than themselves: a fold of cloth is one swatch whatever its size."""
    misfits = []

    def uv(self, spec, w, h, stretch):
        key, dx, dy = spec if isinstance(spec, tuple) else (spec, 0, 0); pw, ph = self.pictures[key.lstrip('!')].size
        if w > (pw - dx) * 1.34 or h > (ph - dy) * 1.34:
            Patches.misfits.append(f'{self.name} {key}: a face of {w:g} by {h:g} on a patch of {pw} by {ph}')
        return super().uv(spec, min(w, pw - dx), min(h, ph - dy), stretch)


class Family:
    def __init__(self, block, folder, java, name, own=()):
        """`block` is its id, `folder` where its models and pictures are, `java` the class whose enum Kind names the pieces."""
        self.block, self.home, self.java, self.name = block, f'block/{folder}/', ROOT / 'src/main/java/io/github/knaitoe/theoldesthouse/labyrinth' / java, name
        self.pictures, self.pieces, self.sheets, self.walls = {}, {}, {}, dict(own)
        # Pieces some other block of the family shows.
        self.elsewhere = set()

    def picture(self, name, im):
        assert name not in self.pictures, name
        self.pictures[name] = im
        return name

    def sheet(self, name, size=32):
        self.sheets[name] = Patches(self.home + name, size)
        return self.sheets[name]

    def piece(self, kind, look=''):
        """Names one look of a kind; the function below it returns the boxes, or the sheet they use and the boxes, facing north."""
        def wrap(fn):
            key = kind + (f'_{look}' if look else ''); assert key not in self.pieces, key
            self.pieces[key] = fn
            return fn
        return wrap

    def b(self, x0, y0, z0, x1, y1, z1, all_=None, sheet=None, spin=None, only=None, **faces):
        """A box; plain names are materials, names with a leading @ are patches of `sheet`. One longer than its picture is made of two."""
        for i, (lo, hi, back, front) in enumerate(((x0, x1, 'west', 'east'), (y0, y1, 'down', 'up'), (z0, z1, 'north', 'south'))):
            if hi - lo > 16:
                cut = 16 if lo < 16 < hi and i == 1 else lo + 16
                first, second = [x0, y0, z0, x1, y1, z1], [x0, y0, z0, x1, y1, z1]; first[i + 3] = cut; second[i] = cut
                sides = only or ('north', 'south', 'east', 'west', 'up', 'down')
                return [self.b(*first, all_, sheet, spin, [f for f in sides if f != front], **faces), self.b(*second, all_, sheet, spin, [f for f in sides if f != back], **faces)]
        sheet = self.sheets[sheet] if isinstance(sheet, str) else sheet

        def ref(v):
            if v is None:
                return None
            if isinstance(v, tuple):
                return (v[0].lstrip('@'), *v[1:])
            return v[1:] if v.startswith('@') else '#' + v
        return part(sheet, (x0, y0, z0), (x1, y1, z1), ref(all_), spin=spin, only=only, **{k: ref(v) for k, v in faces.items()})

    def build(self, name):
        out = self.pieces[name](); sheet, boxes = out if isinstance(out, tuple) else (None, out); flat_ = []

        def level(of):
            for e in of:
                if isinstance(e, list):
                    level(e)
                elif e['faces']:
                    flat_.append(e)
        level(boxes); drawn = {f['texture'] for e in flat_ for f in e['faces'].values()}
        used = sorted(t[1:] for t in drawn if t != '#s')
        return model(self.sheets[sheet] if sheet and '#s' in drawn else None, flat_, particle=True if sheet and '#s' in drawn else None, occlusion=False, render='cutout',
                     **{u: self.walls.get(u, NS + self.home + u) for u in used})

    def kinds(self):
        text = self.java.read_text(); head = 'enum Kind implements StringRepresentable {'; at = text.index(head) + len(head)
        return [k.strip().lower() for k in text[at:text.index(';', at)].split(',') if k.strip()]

    def write(self, doc, what, states, more=None, names=None):
        """`states(kind, look)` gives the block states one look of a kind is shown for, as {variant: extra turn}; `more` other pictures and files."""
        partial = '--partial' in sys.argv
        if partial:
            sys.argv.remove('--partial')
        kinds = self.kinds(); models = {n: self.build(n) for n in self.pieces}; assert not Patches.misfits, '\n'.join(sorted(set(Patches.misfits)))
        for name, sheet in self.sheets.items():
            self.pictures[name] = sheet.image()
        variants, shown = states(kinds, set(models)); missing = [k for k in kinds if k not in shown]
        assert partial or not missing, ('kinds without a model', missing)
        if partial:
            print('not drawn yet:', ' '.join(missing))
        used = {v['model'].rsplit('/', 1)[1] for v in variants.values()}
        assert partial or used == set(models) - self.elsewhere, ('models no state shows', sorted(set(models) - used - self.elsewhere))
        data = {f'models/{self.home}{n}.json': m for n, m in models.items()}; data[f'blockstates/{self.block}.json'] = {'variants': variants}
        named = {t.rsplit('/', 1)[1] for m in models.values() for t in m['textures'].values() if t.startswith(NS + self.home)}
        assert partial or set(self.pictures) == named, ('pictures no model uses', sorted(set(self.pictures) - named))
        pictures = {self.home + n: im for n, im in self.pictures.items()}
        if more:
            pictures.update(more[0]); data.update(more[1])
        lang_path = A / 'lang/en_us.json'; lang = json.loads(lang_path.read_text()); check = '--check' in sys.argv
        for key, value in {self.block: self.name, **(names or {})}.items():
            # A kind's own name, for whoever builds with it at home, is given whole: piece.the_oldest_house.<block>.<kind>.
            key = key if key.startswith('piece.') else 'block.the_oldest_house.' + key
            if check:
                assert lang.get(key) == value, key
            elif lang.get(key) != value:
                lang[key] = value; lang_path.write_text(flicker.dumps(lang, indent=2, ensure_ascii=False) + '\n')
        finish(doc, self.block, pictures, data, what, record=False)

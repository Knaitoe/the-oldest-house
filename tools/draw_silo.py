"""The Silo: authored native pixel tiles and identical render/collision timber cuboids."""
import argparse
import json
import flicker
from pathlib import Path
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / 'src/main/resources/assets/the_oldest_house'
# 0.4.827: table_top is a board of a table, table_left and table_right its corners with the one leg at their left or right hand; 'table',
# four legs to every board, stands in older worlds only. 0.4.828: swing_end is the end of the porch swing's seat that a chain comes down to.
KINDS = ('door_low', 'door_high', 'table', 'joist', 'swing', 'table_top', 'table_left', 'table_right', 'swing_end')


def paintings():
    out = {}
    im = Image.new('RGBA', (16, 16), '#85877b'); d = ImageDraw.Draw(im)
    for x in (1, 5, 9, 13):
        d.line((x, 0, x, 15), fill='#a0a295'); d.line((x+1, 0, x+1, 15), fill='#686f65')
    d.line((0, 15, 15, 15), fill='#525e57')
    out['tin'] = im
    im = Image.new('RGBA', (16, 16), '#414b48'); d = ImageDraw.Draw(im)
    d.line((0, 0, 15, 0), fill='#65716a'); d.line((0, 15, 15, 15), fill='#2f3937')
    for x, y in ((2, 2), (13, 13)):
        d.rectangle((x, y, x+1, y+1), fill='#788079')
    out['steel'] = im
    im = Image.new('RGBA', (16, 16), '#6f9198'); d = ImageDraw.Draw(im)
    for x, y, to, c in ((2, 3, 7, '#75979d'), (9, 6, 14, '#6b8c94'), (1, 9, 5, '#6b8c94'), (7, 12, 12, '#75979d')):
        d.line((x, y, to, y), fill=c)
    d.line((0, 15, 15, 15), fill='#596f73'); out['sky'] = im
    im = Image.new('RGBA', (16, 16), '#a1803d'); d = ImageDraw.Draw(im)
    colors = ('#c39c4d', '#d7b66b', '#b18a3f', '#8a6a34')
    for row, y in enumerate(range(-1, 17, 3)):
        for col, x in enumerate(range(-2, 17, 4)):
            x += (row % 2)*2
            d.rectangle((x, y, x+2, y+1), fill=colors[(row+col*3) % 4])
            d.point((x, y+2), fill='#735731')
    out['corn'] = im
    im = Image.new('RGBA', (16, 16), '#765a40'); d = ImageDraw.Draw(im)
    for y, c in ((0, '#4f4535'), (1, '#9a7950'), (7, '#5c4936'), (15, '#4f4535')):
        d.line((0, y, 15, y), fill=c)
    for x, y in ((2, 4), (8, 11), (12, 3)):
        d.line((x, y, x+3, y), fill='#8a6846')
    d.line((10, 7, 10, 13), fill='#4f4535'); out['wood'] = im
    im = Image.new('RGBA', (16, 16), '#b9b69e'); d = ImageDraw.Draw(im)
    for x in (2, 9):
        d.rectangle((x, 2, x+4, 13), outline='#8c8c78'); d.line((x+1, 3, x+3, 3), fill='#d0cbb0')
    d.rectangle((14, 7, 15, 8), fill='#4f594f'); d.line((4, 14, 8, 14), fill='#765a40'); out['door'] = im
    im = Image.new('RGBA', (16, 16), '#b4a68b'); d = ImageDraw.Draw(im)
    d.line((0, 0, 15, 0), fill='#d0c5a7'); d.line((0, 15, 15, 15), fill='#766750')
    for xy in ((3, 5, 7, 5), (9, 12, 13, 12), (6, 10, 7, 9)):
        d.line(xy, fill='#978b73')
    out['table'] = im
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    for x in (2, 12):
        d.rectangle((x, 0, x+1, 15), fill='#84664b'); d.line((x, 0, x, 15), fill='#b09265')
    for y in (1, 5, 9, 13):
        d.rectangle((2, y, 13, y+1), fill='#84664b'); d.line((3, y, 12, y), fill='#a18a62')
    out['ladder'] = im
    im = Image.new('RGBA', (16, 16), '#c6bd99'); d = ImageDraw.Draw(im)
    d.rectangle((0, 0, 15, 15), outline='#a79c7b')
    for y, right in ((3, 12), (5, 13), (7, 10), (9, 12), (11, 7)):
        d.line((3, y, right, y), fill='#655f50')
    out['paper'] = im
    return out


def boxes(kind, strain):
    """Model pixels; all slopes are actual stepped native surfaces, including the broken opening."""
    # 0.4.828: the joists lie level with the steel they are let into, and carry the window frame that stands on them.
    top = 15 if kind.startswith('table') else 16 if kind in ('door_high', 'joist') else 8 if kind.startswith('swing') else 12
    lo, hi = (5, 11) if kind == 'joist' else (1, 15)
    surface = 'table' if kind.startswith('table') else 'door' if kind.startswith('door') else 'wood'
    out = []
    for x in range(0, 16, 4):
        if strain == 4 and x in (4, 8):
            continue
        sag = (0, .5, 1.5, 3.5, 5)[strain] * (1 if x in (4, 8) else .25)
        tilt = (0, 0, .5, 1.5, 2)[strain] * (x/4)
        y = max(1, top-sag-tilt)
        left, right = ((0, 1.5) if x == 0 else (14.5, 16)) if strain == 4 else (x, x+3.875)
        out.append(([left, y-1.5, lo], [right, y, hi], surface))
    if kind == 'table':
        for x in (1, 13):
            for z in (1, 13):
                out.append(([x, 0, z], [x+1.5, 12.5, z+1.5], 'wood'))
    if kind in ('table_left', 'table_right'):
        x = 1 if kind == 'table_left' else 13
        out.append(([x, 0, 1], [x+1.5, 12.5, 2.5], 'wood'))
    if kind.startswith('door') and strain < 4:
        # 0.4.828: the doors lie between joists, which go on from one to the next and are caught in the wall. They had lain side by side
        # on the air. Where the boards give way at last the joists break with them.
        out.extend([([0, top-3.5, 0], [16, top, 1], 'wood'), ([0, top-3.5, 15], [16, top, 16], 'wood')])
    if kind == 'swing_end':
        out.append(([7.25, 8, 7.25], [8.75, 16, 8.75], 'steel'))
    if kind.startswith('swing'):
        out.extend([([0, 8, 0], [1.5, 16, 2], 'steel'), ([14.5, 8, 0], [16, 16, 2], 'steel')])
        out.append(([1.5, 11, 0], [14.5, 15, 1.5], 'wood'))
    return out


# 0.4.840 (docs/TILES_0_4_840.md): a rust mark had been drawn into the tin itself and so came back in every square of the shaft, as did the streak on the steel
# and two clouds overhead. The tiles are plain now, and these turn up here and there: how often the plain one is laid, and then each of the others.
OFTEN = {'tin': (12, 1, 1, 1, 1), 'steel': (8, 1, 1, 1), 'sky': (7, 2, 2, 1, 1)}


def looks():
    """The further looks of the three tiles that cover the shaft, by their names and numbers."""
    plain, out = paintings(), {}
    rust, dark, faint = '#806247', '#6b543f', '#837565'
    marks = {
        # Rust that has run down from the seam over it, a patch along the seam below, a few specks, and one long run in the hollow of a rib.
        'tin_1': {rust: ((6, 0), (7, 1), (7, 2), (8, 0)), dark: ((7, 0),), faint: ((7, 3), (7, 4), (9, 0))},
        'tin_2': {rust: ((2, 13), (3, 12), (4, 12), (4, 14), (5, 13), (3, 14)), dark: ((3, 13), (4, 13)), faint: ((4, 11), (6, 14), (1, 14))},
        'tin_3': {rust: ((11, 3), (12, 4)), dark: ((12, 3),), faint: ((13, 5), (11, 7), (12, 1))},
        'tin_4': {rust: ((14, 4), (14, 5), (14, 6), (14, 7)), dark: ((14, 3),), faint: ((14, 8), (14, 9), (14, 10), (15, 4))},
        # The paint gone along a scratch, under a rivet, and off the plate's upper edge.
        'steel_1': {'#685542': ((9, 5), (9, 6), (10, 7), (10, 8)), '#544f45': ((9, 4), (10, 9), (10, 10))},
        'steel_2': {'#685542': ((2, 4), (3, 4), (2, 5), (2, 6)), '#544f45': ((3, 5), (2, 7), (2, 8))},
        'steel_3': {'#685542': ((10, 1), (11, 1), (12, 1), (11, 2)), '#544f45': ((9, 1), (12, 2), (11, 3))},
    }
    for name, colors in marks.items():
        im = plain[name.split('_')[0]].copy()
        for c, at in colors.items():
            for xy in at:
                im.putpixel(xy, tuple(int(c[i:i+2], 16) for i in (1, 3, 5))+(255,))
        out[name] = im
    # A cloud with a flat foot, a small one, a wisp; and the paint coming off the tin, down from the seam.
    for name, rows in {
        'sky_1': ((5, 4, 7, '#c0c6ac'), (6, 3, 10, '#c0c6ac'), (7, 1, 12, '#c0c6ac'), (8, 3, 11, '#a8b9a6')),
        'sky_2': ((9, 9, 11, '#c0c6ac'), (10, 6, 13, '#c0c6ac'), (11, 7, 12, '#a8b9a6')),
        'sky_3': ((4, 6, 12, '#a8b9a6'), (5, 3, 8, '#a8b9a6'), (11, 2, 5, '#a8b9a6')),
        'sky_4': ((0, 5, 9, '#85877b'), (1, 6, 9, '#85877b'), (2, 7, 9, '#85877b'), (3, 7, 8, '#85877b'), (4, 8, 8, '#85877b'), (5, 8, 8, '#7b8f8f')),
    }.items():
        im = plain['sky'].copy(); d = ImageDraw.Draw(im)
        for y, x0, x1, c in rows:
            d.line((x0, y, x1, y), fill=c)
        out[name] = im
    return out


def model(cuboids):
    textures = {k: f'the_oldest_house:block/silo/{k}' for k in paintings()}
    textures['particle'] = textures['wood']
    return {'textures': textures, 'elements': [
        {'from': a, 'to': b, 'faces': {face: {'texture': '#'+material} for face in ('down', 'up', 'north', 'south', 'west', 'east')}}
        for a, b, material in cuboids]}


def outputs():
    out = {}
    def js(path, obj): out[ASSETS/path] = flicker.dumps(obj, separators=(',', ':'))+'\n'
    for name in ('tin', 'steel', 'sky', 'corn'):
        js(Path('models/block')/f'silo_{name}.json', {'parent': 'minecraft:block/cube_all', 'textures': {'all': f'the_oldest_house:block/silo/{name}'}})
        every = [{'model': f'the_oldest_house:block/silo_{name}'+(f'_{i}' if i else ''), 'weight': often} for i, often in enumerate(OFTEN.get(name, ()))]
        js(Path('blockstates')/f'silo_{name}.json', {'variants': {'': every or {'model': f'the_oldest_house:block/silo_{name}'}}})
    for name in looks():
        js(Path('models/block')/f'silo_{name}.json', {'parent': 'minecraft:block/cube_all', 'textures': {'all': f'the_oldest_house:block/silo/{name}'}})
    variants = {}
    for i, kind in enumerate(KINDS):
        for strain in range(5):
            name=f'silo/{kind}_{strain}'
            js(Path('models/block')/(name+'.json'), model(boxes(kind, strain)))
            for face, turn in (('north', 0), ('east', 90), ('south', 180), ('west', 270)):
                variants[f'kind={kind},strain={strain},facing={face}']={'model': 'the_oldest_house:block/'+name, 'y': turn}
    js(Path('blockstates/silo_timber.json'), {'variants': variants})
    js(Path('models/block/silo_ladder.json'), {'parent': 'minecraft:block/ladder', 'textures': {'texture': 'the_oldest_house:block/silo/ladder'}})
    js(Path('blockstates/silo_ladder.json'), {'variants': {f'facing={f}': {'model': 'the_oldest_house:block/silo_ladder', 'y': y} for f, y in (('north',0),('east',90),('south',180),('west',270))}})
    for shape in ('bottom', 'top', 'open'):
        js(Path('models/block')/f'silo_hatch_{shape}.json', {'parent': 'minecraft:block/template_orientable_trapdoor_'+shape, 'textures': {'texture': 'the_oldest_house:block/silo/tin'}})
    hatch={}
    for f, y in (('north',0),('east',90),('south',180),('west',270)):
        for half in ('bottom','top'):
            for opened in (False, True):
                hatch[f'facing={f},half={half},open={str(opened).lower()}']={'model': f'the_oldest_house:block/silo_hatch_{"open" if opened else half}', 'y': y}
    js(Path('blockstates/silo_hatch.json'), {'variants': hatch})
    js(Path('models/block/silo_paper.json'), model([([2,0,2],[14,.5,14],'paper')]))
    js(Path('models/block/silo_paper_empty.json'), {'elements': [],'textures':{'particle':'the_oldest_house:block/silo/wood'}})
    js(Path('blockstates/silo_paper.json'), {'variants': {'present=true':{'model':'the_oldest_house:block/silo_paper'},'present=false':{'model':'the_oldest_house:block/silo_paper_empty'}}})
    source='package io.github.knaitoe.theoldesthouse.labyrinth;\n\n/** Generated with the production native block models by tools/draw_silo.py. */\nfinal class SiloTimberShapes {\n    private SiloTimberShapes(){}\n    static double[][] boxes(int kind,int strain){return switch(kind*5+strain){\n'
    for i, kind in enumerate(KINDS):
        for strain in range(5):
            coords=','.join('{'+','.join(str(v) for v in (*a,*b))+'}' for a,b,_ in boxes(kind,strain))
            source+=f'        case {i*5+strain}->new double[][]{{{coords}}};\n'
    source+='        default->throw new IllegalArgumentException("Silo timber shape");\n    };}\n}\n'
    out[ROOT/'src/main/java/io/github/knaitoe/theoldesthouse/labyrinth/SiloTimberShapes.java']=source
    return out


def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--check',action='store_true');args=p.parse_args()
    for name, im in {**paintings(), **looks()}.items():
        path=ASSETS/'textures/block/silo'/f'{name}.png'
        assert im.size==(16,16) and len(im.getcolors(256))<=7
        if args.check:
            assert path.is_file() and Image.open(path).convert('RGBA').tobytes()==im.tobytes(),f'Stale silo tile {name}'
        else:
            path.parent.mkdir(parents=True,exist_ok=True);im.save(path)
    for path, text in outputs().items():
        if args.check:
            assert path.is_file() and path.read_text()==text,f'Stale silo geometry {path}'
        else:
            path.parent.mkdir(parents=True,exist_ok=True);path.write_text(text)
    print(f'Nine authored 16px tiles and {len(looks())} further looks of three of them; {5*len(KINDS)} native timber states with matching render/collision cuboids; ladder, hatch and finite paper mounts.')


if __name__=='__main__':main()

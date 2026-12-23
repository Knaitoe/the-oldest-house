#!/usr/bin/env python3
"""0.4.827: the walls, floors and fittings that were painted at 32 to 512 pixels to a block, drawn again at the game's sixteen.

Mr. Harrigan's paper and carpet, the model home's papers, rug and television, the leaves' paper on the staircase, the institute's peeling
paint, the nightclub's brick, boards, speaker and sign, the letter slot, the board at the outgoing mail and the great room's rug. Each keeps
its name, its colors and its place (docs/TEXTURES_0_4_827.md).
"""
import random

from PIL import Image

import redrawn
from redrawn import NS, art, flat
from draw_cold_room_art import shade


def grain(im, seed, spread=2, share=1.0):
    """The same picture with a shade or two of difference from pixel to pixel, as cloth, paper and brick have."""
    rnd = random.Random(seed); out = im.copy()
    for y in range(im.height):
        for x in range(im.width):
            c = im.getpixel((x, y))
            if c[3] and rnd.random() < share:
                out.putpixel((x, y), shade('#%02x%02x%02x' % c[:3], rnd.randint(-spread, spread)))
    return out


def quarters(a, b):
    """Two eight-pixel squares laid as a checkerboard: what stands in one row stands half a repeat along in the next."""
    im = Image.new('RGBA', (16, 16))
    for x, y, q in ((0, 0, a), (8, 0, b), (0, 8, b), (8, 8, a)):
        im.paste(q, (x, y))
    return im


def harrigan_wallpaper():
    ink = {'.': '#d8ceb3', 'a': '#b9ae8b', 'b': '#9b906b', 'c': '#e4dbc4'}
    leaf = art("""
        ...b....
        ..aba...
        .abcba..
        ab.b.ba.
        a.aba.a.
        .abcba..
        ..aba...
        ...b....""", ink)
    bud = art("""
        a.....a.
        .a...a..
        ...a....
        ..aba...
        ...a....
        .a...a..
        a.....a.
        ........""", ink)
    return grain(quarters(leaf, bud), 827001, 1)


def harrigan_carpet():
    ink = {'.': '#6a1519', 'd': '#4d0d12', 'm': '#8a3528', 'g': '#a9663c'}
    rose = art("""
        ...d....
        .d.m.d..
        ..mgm...
        dmgdgmd.
        ..mgm...
        .d.m.d..
        ...d....
        ........""", ink)
    knot = art("""
        m.....m.
        .d...d..
        ...d....
        ..dmd...
        ...d....
        .d...d..
        m.....m.
        ........""", ink)
    return grain(quarters(rose, knot), 827002, 2)


def model_home_materials():
    """Four sixteen-pixel squares, as the models take them: the flowered paper, the nursery's sky, the rug, and a dark screen."""
    flowers = grain(art("""
        ................
        ..p.........l...
        .prp.......prp..
        ..p.l.......p...
        ..l..........l..
        ...l............
        ................
        ......l.........
        .....pp.........
        ....prp.........
        .....l..........
        ......l.....p...
        ...........prp..
        ..........l.p...
        ...........l....
        ................""", {'.': '#e8dbc2', 'p': '#d9a79a', 'r': '#bf6f68', 'l': '#8f9a78'}), 827003, 1)
    sky = grain(art("""
        ................
        ....ww......y...
        ..wwwww....yyy..
        .wwwwwww....y...
        ..ssssss........
        ................
        ................
        .y..............
        ................
        .........www....
        .......wwwwww...
        ......wwwwwwww..
        .......ssssss...
        ..y.............
        .yyy............
        ..y.............""", {'.': '#9ab6d1', 'w': '#e4e9ee', 's': '#c9d5e0', 'y': '#e6d08e'}), 827004, 1)
    rug = grain(art("""
        c......rr......c
        .r....r..r....r.
        ..r..r.nn.r..r..
        ...rr.n..n.rr...
        ...rr.n..n.rr...
        ..r..r.nn.r..r..
        .r....r..r....r.
        r......cc......r
        r......cc......r
        .r....r..r....r.
        ..r..r.nn.r..r..
        ...rr.n..n.rr...
        ...rr.n..n.rr...
        ..r..r.nn.r..r..
        .r....r..r....r.
        c......rr......c""", {'.': '#2a3150', 'r': '#8c3638', 'n': '#4a5479', 'c': '#d7c49a'}), 827005, 2)
    im = Image.new('RGBA', (32, 32))
    for x, y, q in ((0, 0, flowers), (16, 0, sky), (0, 16, rug), (16, 16, flat(16, 16, '#1c2430', 827006, 1))):
        im.paste(q, (x, y))
    return im


def model_home_static():
    """Snow on a television: twelve frames, gray with a brighter band drifting down, never black against white."""
    im = Image.new('RGBA', (16, 16 * 12)); rnd = random.Random(827007)
    for f in range(12):
        for y in range(16):
            band = 14 if (y - f * 4) % 48 < 5 else 0
            for x in range(16):
                v = rnd.choice((62, 78, 96, 112, 128, 146, 160)) + band
                im.putpixel((x, f * 16 + y), (v, v, min(255, v + 8), 255))
    return im


def leak_wallpaper():
    """Sage sprigs and small red flowers on a paper gone the color of cream, faded close to it."""
    ink = {'.': '#e6d8b8', 'l': '#a3a981', 'd': '#878f68', 'r': '#b9695a', 'p': '#d3bd97'}
    return grain(art("""
        ...l........r...
        ...l.l.....rpr..
        .l.dl.......r...
        ..ld........d...
        ...d.l....l.d...
        .l.dl......ld...
        ..ld........d...
        ...d............
        ....r......l....
        ...rpr.....l.l..
        ....r....l.dl...
        ....d.....ld....
        ....d.l....d.l..
        ....dl...l.dl...
        ....d.....ld....
        ...........d....""", ink), 827008, 1)


def institute_paint(kind=''):
    """Old green paint. Most blocks of a wall are whole; here and there one has let go of its plaster, and one is cracked."""
    ink = {'.': '#7e9179', 'e': '#93a58c', 'k': '#66785f', 'p': '#b5aa95', 'q': '#a3987f', 'c': '#5a6a55', 's': '#758870'}
    rows = {'': """
        ................
        ................
        ......s.........
        ................
        ................
        ............s...
        ..s.............
        ................
        ................
        ........s.......
        ................
        ................
        .............s..
        ....s...........
        ................
        ................""", '_peeling': """
        ................
        .....eee........
        ...eeppqe.......
        ...eppppqk......
        ..eppqpppqk.....
        ..epppppppk.....
        ..kqpppqppqk....
        ...kpppppqqk....
        ...kqppqppk.....
        ....kkqppqk.....
        ......kqqk......
        .......kk.......
        ..........ee....
        .........epqk...
        ..........kk....
        ................""", '_cracked': """
        .........c......
        .........c......
        ........c.......
        ........c.......
        .......cc.......
        .......c........
        ......ce........
        .....cepk.......
        .....cqpk.......
        ....c.kk........
        ....c...........
        ...cc...........
        ...c............
        ...c............
        ................
        ................"""}[kind]
    return grain(art(rows, ink), 827009 + 100 * len(kind), 2)


def whale_mail_slot():
    ink = {'.': '#222d45', 'h': '#33405c', 'd': '#161e31', 'b': '#07090e', 'm': '#5a667c', 'r': '#6b4630'}
    return grain(art("""
        hhhhhhhhhhhhhhhd
        h.............dd
        h.r.........r.dd
        h.............dd
        h.mmmmmmmmmmm.dd
        h.mbbbbbbbbbd.dd
        h.mbbbbbbbbbd.dd
        h.ddddddddddd.dd
        h.............dd
        h........r....dd
        h.............dd
        h.............dd
        h..r..........dd
        h.r.........r.dd
        hddddddddddddddd
        dddddddddddddddd""", ink), 827010, 1)


def mail_plaque():
    """The top ten rows are the board as the model shows it."""
    ink = {'f': '#4a2f1b', 'g': '#6b472a', '.': '#e3d8b8', 'k': '#2d2a28', 'w': '#cfc29d'}
    im = art("""
        gggggggggggggggg
        gwwwwwwwwwwwwwwf
        g.k.k.kkk.k.k..f
        g.kkk.k.k.k.k..f
        g.kkk.kkk.k.k..f
        g.k.k.k.k.k.k..f
        g.k.k.k.k.k.kk.f
        g..............f
        gw............wf
        ffffffffffffffff""", ink)
    out = Image.new('RGBA', (16, 16), im.getpixel((0, 9))); out.paste(im, (0, 0)); return out


# ---------------------------------------------------------------------------------------------------- the nightclub

def club_floor():
    """Old boards, four to a block, each with one end showing."""
    ink = {'.': '#2f241f', 'l': '#392d27', 'd': '#281e1a', 's': '#1a1310', 'n': '#4b3e36'}
    return grain(art("""
        ..lll.....d.....
        .......ll.......
        d...........nsl.
        ssssssssssssssss
        ....sn....ll....
        ll.......d......
        ......ll.......d
        ssssssssssssssss
        ...d.......sn...
        .lll..........l.
        .........dd.....
        ssssssssssssssss
        .nsl......lll...
        ......d.........
        ...........l..d.
        ssssssssssssssss""", ink), 827011, 2)


def club_wall():
    ink = {'.': '#2b2b30', 'l': '#3a3a41', 'd': '#222226', 'm': '#141417'}
    return grain(art("""
        lllllllmllllllll
        ......dm.......d
        d.....dm....d..d
        mmmmmmmmmmmmmmmm
        lllmlllllllmllll
        ..dm......dm....
        ..dm.d....dm..d.
        mmmmmmmmmmmmmmmm
        lllllllmllllllll
        .d....dm.......d
        ......dm..d....d
        mmmmmmmmmmmmmmmm
        lllmlllllllmllll
        ..dm......dm....
        d.dm...d..dm....
        mmmmmmmmmmmmmmmm""", ink), 827012, 2)


def club_speaker():
    ink = {'e': '#424246', 'f': '#242426', 'b': '#161618', 'r': '#0c0c0d', 'a': '#4d4d52', 'c': '#2b2b2e', 'i': '#212124', 'd': '#36363a', 'h': '#5b5b61', 's': '#77777c'}
    return grain(art("""
        eeeeeeeeeeeeeeef
        esbbbbbbbbbbbbsf
        ebbbbraaaarbbbbf
        ebbraarrrraarbbf
        ebbarrccccrrabbf
        ebrarcccccccrarf
        ebarccciiicccraf
        ebarcciddiiccraf
        ebarccidhdiccraf
        ebarcciiddiccraf
        ebrarcciiiccrarf
        ebbarrccccccrabf
        ebbraarrrrraarbf
        ebbbbraaaaarbbbf
        esbbbbbbbbbbbbsf
        ffffffffffffffff""", ink), 827013, 1)


def club_exit():
    """The sign's face is the top six rows."""
    ink = {'g': '#0b3a1c', 'k': '#062611', 'L': '#8dfaa6'}
    im = art("""
        kkkkkkkkkkkkkkkk
        gLLLgLgLgLgLLLgg
        gLgggLgLgLggLggg
        gLLgggLggLggLggg
        gLgggLgLgLggLggg
        gLLLgLgLgLggLggg""", ink)
    out = Image.new('RGBA', (16, 16), im.getpixel((0, 0))); out.paste(im, (0, 0)); return out


def club_small():
    """The tumbler, its water and the strobe's lens on one sheet: they had whole glass blocks squeezed onto faces of a few pixels."""
    sheet = redrawn.Sheet('block/nightclub_pieces')
    glass = {'w': '#e4f0f2', 'g': '#a9c2c8', 'h': '#f6fcfd'}
    sheet.put('side', art("""
        wwwwww
        g.h..g
        g.h..g
        g....g
        gggggg""", glass))
    sheet.put('foot', art('gwwwwg', glass))
    sheet.put('base', art("""
        gggggg
        gwwwwg
        gwggwg
        gwggwg
        gwwwwg
        gggggg""", glass))
    sheet.put('water', art("""
        6666
        6776
        6666
        5665""", {'5': '#6f9fb8', '6': '#86b4c9', '7': '#a9cfdd'}))
    sheet.put('lens', art("""
        cccccccc
        cwwbwwbc
        cwwbwwbc
        cbbbbbbc
        cwwbwwbc
        cwwbwwbc
        cbbbbbbc
        cccccccc""", {'c': '#cfd6da', 'w': '#ffffff', 'b': '#e6ecef'}))
    return sheet


def tumbler(sheet, full):
    part = redrawn.part
    out = [part(sheet, [5, 0, 5], [11, 1, 11], 'foot', up='base', down='base')]
    for x in (5, 10):
        out.append(part(sheet, [x, 1, 5], [x + 1, 6, 11], None, west='side', east='side', north=('side', 0, 0), south=('side', 0, 0), up=('base', 0, 0)))
    for z in (5, 10):
        out.append(part(sheet, [6, 1, z], [10, 6, z + 1], None, north=('side', 1, 0), south=('side', 1, 0), up=('base', 1, 0)))
    if full:
        out.append(part(sheet, [6, 1, 6], [10, 4, 10], 'water', down=None))
    return out


# ---------------------------------------------------------------------------------------------------- the great room's rug

RUGS = {
    'authored': {'.': '#4a2c1d', 'd': '#38200f', 'a': '#7a4220', 'o': '#b0702f', 'c': '#d5bd92', 'f': '#5c3823'},
    'shifted': {'.': '#7b2626', 'd': '#4d171b', 'a': '#9c3838', 'o': '#c07d43', 'c': '#d9b57c', 'f': '#8a2d2c'},
}


def rug_field(ink):
    """One weave that runs on from block to block: a lattice of small stars with a flower in every other diamond."""
    star = art("""
        c......c
        .a....a.
        ..a..a..
        ...oo...
        ...oo...
        ..a..a..
        .a....a.
        c......c""", ink)
    flower = art("""
        c..dd..c
        .a....a.
        ..o..o..
        d..cc..d
        d..cc..d
        ..o..o..
        .a....a.
        c..dd..c""", ink)
    return quarters(star, flower)


def rug(ink, rim, seed):
    """`rim`: how many of its sides are the rug's own edge: none, the north, or the north and the west."""
    im = rug_field(ink); band = [ink['c'], ink['d'], ink['o'], ink['d'], ink['a']]
    for y in range(16):
        for x in range(16):
            deep = min([99] + ([y] if rim > 0 else []) + ([x] if rim > 1 else []))
            if deep < len(band):
                im.putpixel((x, y), shade(band[deep], 0))
                along = y if rim > 1 and x == deep else x
                if deep == 2 and along % 4 == 1:
                    im.putpixel((x, y), shade(ink['c'], 0))
    return grain(im, seed, 2)


# ---------------------------------------------------------------------------------------------------- the lot

def pictures():
    out = {'harrigan_wallpaper0490': harrigan_wallpaper(), 'harrigan_carpet0490': harrigan_carpet(), 'model_home_materials': model_home_materials(),
           'model_home_static': model_home_static(), 'leak_wallpaper': leak_wallpaper(), 'institute_paint': institute_paint(),
           'institute_paint_peeling': institute_paint('_peeling'), 'institute_paint_cracked': institute_paint('_cracked'),
           'whale_mail_slot': whale_mail_slot(), 'mail_plaque': mail_plaque(), 'nightclub_floor': club_floor(), 'nightclub_wall': club_wall(),
           'nightclub_speaker': club_speaker(), 'nightclub_exit0490': club_exit()}
    for i, (name, ink) in enumerate(RUGS.items()):
        for rim, end in enumerate(('', '_edge', '_corner')):
            out[f'great_room_rug_{name}{end}'] = rug(ink, rim, 827020 + 10 * i + rim)
    out['nightclub_pieces'] = club_small().image()
    return {'block/' + k: v for k, v in out.items()}



RIMS = {'center': ('', 0), 'north': ('_edge', 0), 'east': ('_edge', 90), 'south': ('_edge', 180), 'west': ('_edge', 270),
        'north_west': ('_corner', 0), 'north_east': ('_corner', 90), 'south_east': ('_corner', 180), 'south_west': ('_corner', 270)}


def data():
    """The models and states that go with them; what is not here keeps the model it had."""
    out = {'blockstates/institute_paint.json': {'variants': {'': [
        {'model': NS + 'block/institute_paint', 'weight': 14}, {'model': NS + 'block/institute_paint_peeling'}, {'model': NS + 'block/institute_paint_cracked'}]}}}
    for kind in ('', '_peeling', '_cracked'):
        out[f'models/block/institute_paint{kind}.json'] = {'parent': 'minecraft:block/cube_all', 'textures': {'all': NS + 'block/institute_paint' + kind}}
    small = club_small()
    for name, full in (('glass', True), ('glass_empty', False)):
        out[f'models/block/nightclub_{name}.json'] = redrawn.model(small, tumbler(small, full), particle=True)
    lens = redrawn.part(small, [4, 13.8, 4], [12, 14, 12], ('lens', 0, 0))
    lens['shade'] = False; lens['neoforge_data'] = {'block_light': 15, 'sky_light': 0}
    housing = redrawn.part(small, [3, 14, 3], [13, 16, 13], '#black')
    for stage in (1, 2):
        out[f'models/block/nightclub_strobe_{stage}.json'] = redrawn.model(small, [housing, lens], occlusion=False, black='minecraft:block/black_concrete')
    for name in RUGS:
        rug_name = 'great_room_rug_' + name
        out[f'blockstates/{rug_name}.json'] = {'variants': {f'rim={rim}': {'model': NS + 'block/' + rug_name + end, **({'y': turn} if turn else {})}
                                                            for rim, (end, turn) in RIMS.items()}}
        for end in ('', '_edge', '_corner'):
            out[f'models/block/{rug_name}{end}.json'] = {'parent': 'minecraft:block/carpet', 'textures': {'wool': NS + 'block/' + rug_name + end}}
    return out


if __name__ == '__main__':
    redrawn.finish(__doc__, 'painted_rooms', pictures(), data(), 'the painted rooms')

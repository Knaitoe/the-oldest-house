#!/usr/bin/env python3
"""The plain walls of two old houses, drawn again with more than one look (0.4.846): the whitewash of the cottage in Three Fingers (block cottage, kind
whitewash) and the plaster of the manor by the lake with its cornice (block manor, kinds plaster and cornice).

Each of them had been one picture with a crack in it, so the same crack ran down every block of a wall, and the whitewash had a damp corner besides, which
stood in a row at the foot of each course. Now the plain picture carries no mark and is laid the most, and what marks it lies on further pictures that turn up
now and then (tools/looks.py says why). The dentils of the cornice come round evenly at the edge of a block, where two had stood side by side.

This tool puts its own keys into blockstates/cottage.json and blockstates/manor.json and leaves the others there to the tools that draw them
(tools/generate_paw_assets.py, tools/draw_cot_and_chessboard.py, tools/generate_thin_rooms_assets.py). tools/draw_party_walls.py reads these pictures: run it
after this one. Run with '--check' to confirm the committed files.
"""
import json
import looks
from redrawn import A, NS, finish, flat

LIME, PLASTER = '#d6d0c0', '#ded8ca'
FACINGS = ('north', 'east', 'south', 'west')


def whitewash(look):
    """Lime over rough stone. In a further look it has cracked, or the damp stands in it, or a piece has come off the stone."""
    im = flat(16, 16, LIME, 811, 4)
    if look == 1:
        return looks.crack(im, (4, 3), (1, 1), 8, 812, -40)
    if look == 2:
        return looks.spot(im, (7, 8), 5.6, 813, '#bdb193', .38)
    if look == 3:
        im = looks.spot(im, (8, 7), 4.4, 815, '#e4dfd1', .7)
        return looks.spot(im, (8, 8), 3.6, 815, '#aaa28f', .7)
    return im


def plaster(look):
    """Painted plaster, an old white. In a further look it has a hair crack, or a bloom of damp that has dried to an edge."""
    im = flat(16, 16, PLASTER, 1062, 3)
    if look == 1:
        return looks.crack(im, (3, 12), (1, -1), 8, 1063, -36)
    if look == 2:
        return looks.spot(im, (8, 7), 5.4, 1064, '#c9bd9f', .42, rim=True)
    return im


def cornice(look):
    """The top course of a wall: a molding with dentils under the ceiling, the plaster below it. In its further look the plaster has cracked."""
    im = flat(16, 16, PLASTER, 1065, 3)
    if look == 1:
        im = looks.crack(im, (5, 13), (1, -1), 6, 1066, -36)
    for x in range(16):
        for y, c in ((0, '#f0ece2'), (5, '#b4aca0'), (6, '#ece6da'), (15, '#aaa296')):
            im.putpixel((x, y), tuple(int(c[i:i + 2], 16) for i in (1, 3, 5)) + (255,))
        if x % 4 in (1, 2):
            im.putpixel((x, 3), (196, 188, 174, 255)); im.putpixel((x, 4), (206, 199, 186, 255))
    return im


# kind: (block, how often each look is laid, what draws it, what lies on top of it and beneath). A marked look without anything over it is laid mirrored as
# often as not, so that one drawing makes two.
WALLS = {'whitewash': ('cottage', (24, 2, 2, 2), whitewash, None), 'plaster': ('manor', (24, 2, 2), plaster, None), 'cornice': ('manor', (12, 1), cornice, 'plaster')}


def main():
    pictures, data = {}, {}
    states = {block: json.loads((A / f'blockstates/{block}.json').read_text())['variants'] for block in ('cottage', 'manor')}
    for kind, (block, often, paint, over) in WALLS.items():
        shown = []
        for look, weight in enumerate(often):
            n = f'_{look}' if look else ''; picture = f'block/{block}/{kind}{n}'; pictures[picture] = paint(look); side = NS + picture; model = f'block/{block}_{kind}{n}'
            if over:
                top = NS + f'block/{block}/{over}'
                data[f'models/{model}.json'] = {'parent': 'minecraft:block/cube', 'textures': {'particle': side, **{d: side for d in ('north', 'south', 'east', 'west')}, 'up': top, 'down': top}}
            else:
                data[f'models/{model}.json'] = {'parent': 'minecraft:block/cube_all', 'textures': {'all': side}}
            if look and not over:
                data[f'models/{model}_mirrored.json'] = {'parent': 'minecraft:block/cube_mirrored_all', 'textures': {'all': side}}
                shown += [{'model': f'{NS}{model}{m}', 'weight': weight // 2} for m in ('', '_mirrored')]
            else:
                shown.append({'model': f'{NS}{model}', 'weight': weight})
        mine = [k for k in states[block] if f'kind={kind},' in k]; assert mine and {k.split(',')[0][7:] for k in mine} == set(FACINGS), (kind, mine)
        for k in mine:
            states[block][k] = shown
    for block, variants in states.items():
        data[f'blockstates/{block}.json'] = {'variants': variants}
    finish(__doc__, 'plain_plasters', pictures, data, 'the plain walls of the cottage and of the manor')


if __name__ == '__main__':
    main()

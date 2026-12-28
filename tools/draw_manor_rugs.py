#!/usr/bin/env python3
"""0.4.850: the rugs of the manor's study and its two bedrooms, each in the coloring it was laid in and the one the House gives it one night
(docs/THE_MANOR_0_4_850.md).

They had been one square of weave over and over, with nothing along the edge. Each is one rug now, as the great room's has been since 0.4.827.
They are woven like the stories' rugs, in sheets of sixteen pieces (tools/draw_woven_rugs.py), and keep their old names. The pattern of a rug is
the same in both of its colorings.
"""
import redrawn
from redrawn import NS
from draw_woven_rugs import band, drawn, net, sheet, solid


def four(quarter):
    """A pattern the same on all four sides, from its upper left quarter."""
    half = [line + line[::-1] for line in quarter]
    return tuple(half + half[::-1])


BEADS = ('.xx.', '.xx.')
STARS = ('...x....', '..xox...', '...x...x')
MEDALLION = four(('oh.xxlo.', 'hh.xllo.', '..xxllo.', 'xxxllo..', 'xllllo..', 'llloo...', 'ooo....x', '......xx'))
ROSES = ('................', '..hhh...........', '.hoxoh......l...', '.hxoxh.....lsl..', '.hoxoh......l...', '..hhh...........', '................', '................',
         '................', '................', '...........hhh..', '...l......hoxoh.', '..lsl.....hxoxh.', '...l......hoxoh.', '...........hhh..', '................')


# Each rug's colors: its edge, the dark and the plain ground, a light one, two golds and a green or a brown for the leaves.
def study(c):
    return dict(edge=solid(c['edge'], c['gold'], c['dark']) + band(BEADS, {'x': c['gold'], '.': c['dark']}) + solid(c['dark'], c['gold']), field=net(c['ground'], c['light'], c['gold'], 8))


def principal(c):
    return dict(edge=solid(c['edge'], c['gold'], c['dark']) + band(STARS, {'x': c['light'], 'o': c['pale'], '.': c['dark']}) + solid(c['dark'], c['gold']),
                field=drawn(MEDALLION, {'.': c['ground'], 'x': c['dark'], 'o': c['gold'], 'l': c['light'], 'h': c['pale']}))


def literary(c):
    return dict(edge=solid(c['edge'], c['dark'], c['gold'], c['dark'], c['dark'], c['dark'], c['gold']),
                field=drawn(ROSES, {'.': c['ground'], 'x': c['light'], 'o': c['pale'], 'h': c['gold'], 'l': c['leaf'], 's': c['pale']}))


RED = dict(edge='#2b1013', dark='#4c1a1d', ground='#742c2b', light='#8f473a', gold='#b58f55', pale='#dcc48d', leaf='#a07548')
TEAL = dict(edge='#13242b', dark='#1f3d48', ground='#2f5a66', light='#497985', gold='#b7a26a', pale='#ddd0a0', leaf='#7f9c8a')
BROWN = dict(edge='#20160f', dark='#39271a', ground='#5a3f2a', light='#7a5a3c', gold='#ab8655', pale='#d6bd8a', leaf='#8a7048')
BLUE = dict(edge='#182434', dark='#2a4058', ground='#46688a', light='#6286a5', gold='#c0ac72', pale='#e3d8ae', leaf='#8fa6a4')
RUGS = {'study_rug': (study, RED, TEAL), 'principal_rug': (principal, RED, BROWN), 'literary_rug': (literary, BLUE, RED)}
# Which piece of the sheet lies at each place of a rug: which of its sides end there, north 1, east 2, south 4, west 8.
SIDES = {'center': 0, 'north': 1, 'north_east': 3, 'east': 2, 'south_east': 6, 'south': 4, 'south_west': 12, 'west': 8, 'north_west': 9}


def colorings():
    return {f'{name}_{coloring}': (weave, colors) for name, (weave, *both) in RUGS.items() for coloring, colors in zip(('authored', 'shifted'), both)}


def pictures():
    return {f'block/{name}': sheet(name, weave(colors)) for name, (weave, colors) in colorings().items()}


def data():
    out = {}
    for name in colorings():
        for sides in SIDES.values():
            out[f'models/block/manor_rug/{name}_{sides}.json'] = {'parent': f'{NS}block/woven_rug/piece_{sides}', 'textures': {'rug': f'{NS}block/{name}'}}
        out[f'blockstates/{name}.json'] = {'variants': {f'rim={rim}': {'model': f'{NS}block/manor_rug/{name}_{sides}'} for rim, sides in SIDES.items()}}
    return out


if __name__ == '__main__':
    redrawn.finish(__doc__, 'manor_rugs', pictures(), data(), "the rugs of the manor's study and bedrooms")

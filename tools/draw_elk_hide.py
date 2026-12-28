#!/usr/bin/env python3
"""0.4.850: the elk's hide as it lies by the carcass, folded in three layers with two corners hanging over and a flap at one side (the four stages of
literary_elk_hide, all of them alike). The whole square of fur had been squeezed onto every fold, down to edges a pixel high; now each face takes as much of it as it
is large, a pixel of the picture to a pixel of the model.

The picture, elk_fur, is drawn by tools/generate_elk_yacht_assets.py, and the block states are told there. --check verifies the models.
"""
from redrawn import NS, finish

FUR = NS + 'block/elk_fur'
FOLDS = [([0, 0, 1], [16, 2, 15]), ([1, 2, 2], [15, 4, 14]), ([3, 4, 4], [13, 5, 12]),
         ([12, 0, 0], [16, 1, 3]), ([0, 0, 13], [4, 1, 16]), ([14, 2, 5], [16, 3, 9])]


def fold(lo, hi):
    """One fold. Its top shows the fur where it lies, so the dark line of the spine runs on over the folds from north to south. At its north and south edge
    the fur is seen on end, the spine in the middle; over the east and west edge it bends down, its strands along the edge."""
    (x0, y0, z0), (x1, y1, z1) = lo, hi
    high = y1 - y0
    end = [16 - x1, 0, 16 - x0, high]
    faces = {'up': {'uv': [x0, z0, x1, z1]}, 'down': {'uv': [x0, 16 - z1, x1, 16 - z0]}, 'north': {'uv': end}, 'south': {'uv': [x0, 16 - high, x1, 16]},
             'east': {'uv': [x1 - high, z0, x1, z1], 'rotation': 90}, 'west': {'uv': [x0, z0, x0 + high, z1], 'rotation': 270}}
    return {'from': lo, 'to': hi, 'faces': {f: {'texture': '#fur', **face} for f, face in faces.items()}}


def files():
    hide = {'ambientocclusion': True, 'textures': {'fur': FUR, 'particle': FUR}, 'elements': [fold(lo, hi) for lo, hi in FOLDS]}
    return {f'models/block/literary_elk_hide_{stage}.json': hide for stage in range(4)}


if __name__ == '__main__':
    finish(__doc__, 'elk_hide', {}, files(), "the elk's hide", record=False)

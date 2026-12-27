#!/usr/bin/env python3
"""The split-feed figure's baseball bat (0.4.201; owner: "the dagger/weapon in the npc's hand should be more apparent").

The found text has him "dragging the baseball bat along the drywall". The old model was a thin stick of stripped oak drawn at
six tenths, which read as a knife. This one is a bat: a knob, a taped grip, a taper and a thick barrel with a burnt-in brand,
held at nearly full size. Its sixteen-pixel sheet is drawn here at vanilla's scale.

0.4.846: every side of it had taken the whole sheet, so that grain, tape and brand came out two to four times finer than the pixels of a block.
Each face has a patch of its own size now, and the brand is burned into two sides of the barrel instead of into every wood face.
"""
import argparse, io, json
import flicker
from pathlib import Path
from PIL import Image
from redrawn import Sheet, art, part

ROOT = Path(__file__).resolve().parents[1]
A = ROOT / 'src/main/resources/assets/the_oldest_house'
TEX = 'the_oldest_house:item/hallway_bat'
INK = {'t': '#262428', 'T': '#4a464c', 'k': '#19181b',
       'L': '#e2ca9c', 'w': '#ceb07c', 'm': '#bf9f6c', 'd': '#b09060', 'D': '#94764c', 'B': '#7a5230', 'b': '#9a7047'}
# The grip's tape is wound on the bias; the wood is lit along its left, its grain in a few long strokes.
PATCHES = {
    'knob': 'Ttt', 'butt': 'ttt/tTt/ttk', 'grip': 'tt/tT/Tt/tt/tT/Tt/tt',
    'taper': 'Lm/Lm/Lm/wd/wd',
    'barrel': 'Lwwd/Lwmd/Lwmd/Lwmd/Lwmd/Lmwd/Lmwd/Lmwd/Lmwd/wmwd',
    'brand': 'Lwwd/Lmwd/Lmbd/LbBd/LBbd/Lbwd/Lwmd/Lwmd/Lwmd/wwmd',
    'end': 'Lwd', 'rings': 'Lww/wDd/wdd', 'shoulder': 'LLLL/LLLw/LLLw/Lwww'}


def sheet():
    s = Sheet('item/hallway_bat')
    for key, rows in PATCHES.items():
        s.put(key, art(rows.replace('/', '\n'), INK))
    return s


def box(fr, to, side, end, **faces):
    piece = part(SHEET, fr, to, side, up=end, down=end, **faces)
    return {**piece, 'faces': {f: {**v, 'texture': '#bat'} for f, v in piece['faces'].items()}}


SHEET = sheet()


def model():
    return {
        'parent': 'minecraft:block/block',
        'textures': {'bat': TEX, 'particle': TEX},
        'elements': [
            box([6.5, 0, 6.5], [9.5, 1, 9.5], 'knob', 'butt'),              # the knob
            box([7.25, 1, 7.25], [8.75, 8, 8.75], 'grip', 'butt'),          # the taped grip
            box([7, 8, 7], [9, 13, 9], 'taper', 'shoulder'),                # the taper
            box([6.25, 13, 6.25], [9.75, 23, 9.75], 'barrel', 'shoulder', north='brand', south='brand'),  # the barrel
            box([6.5, 23, 6.5], [9.5, 23.5, 9.5], 'end', 'rings'),          # the rounded end
        ],
        'display': {
            'gui': {'rotation': [25, 225, 0], 'translation': [0, -1.5, 0], 'scale': [0.62, 0.62, 0.62]},
            'ground': {'rotation': [0, 0, 0], 'translation': [0, 2, 0], 'scale': [0.5, 0.5, 0.5]},
            'fixed': {'rotation': [0, 90, 0], 'translation': [0, -2, 0], 'scale': [0.7, 0.7, 0.7]},
            'firstperson_righthand': {'rotation': [0, 90, 45], 'translation': [0, -1, 0], 'scale': [0.7, 0.7, 0.7]},
            'thirdperson_righthand': {'rotation': [0, 90, 135], 'translation': [0, 2, -1], 'scale': [0.85, 0.85, 0.85]},
        },
    }


def files():
    b = io.BytesIO(); SHEET.image().save(b, format='PNG')
    return {A / 'textures/item/hallway_bat.png': b.getvalue(),
            A / 'models/item/hallway_bat.json': flicker.dumps(model(), indent=2) + '\n'}


def main():
    p = argparse.ArgumentParser(); p.add_argument('--check', action='store_true'); check = p.parse_args().check
    for path, data in files().items():
        if check:
            assert path.exists(), path
            if isinstance(data, str):
                assert json.loads(path.read_text()) == json.loads(data), path
            else:
                assert Image.open(path).convert('RGBA').tobytes() == Image.open(io.BytesIO(data)).convert('RGBA').tobytes(), path
        else:
            path.parent.mkdir(parents=True, exist_ok=True)
            path.write_text(data) if isinstance(data, str) else path.write_bytes(data)
    print(('Verified' if check else 'Drew') + " the hallway bat: knob, taped grip, barrel and brand, held near full size.")


if __name__ == '__main__':
    main()

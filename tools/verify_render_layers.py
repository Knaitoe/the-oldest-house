#!/usr/bin/env python3
"""0.4.826: a block's picture suits the layer it is drawn on (docs/PROJECT_REVIEW_2026_12_22.md).

The game draws a block on one of three kinds of layer. The solid one ignores how clear a pixel is, so a clear pixel shows the color
stored under it, mostly black. The cutout ones leave a pixel out or draw it whole: faint glass becomes a gray sheet. Only the
translucent one lets what stands behind show through. The ticket booth's glass in the waxworks hid the woman behind it for months,
since nothing broke: this looks at every face of every block model and says where a picture asks for more than its layer gives.
"""
import json
import math
import sys
from functools import lru_cache
from pathlib import Path

from PIL import Image

ASSETS = Path(__file__).resolve().parent.parent / 'src/main/resources/assets/the_oldest_house'
# Blocks whose layer is set in the client's code and not in their models (ItemBlockRenderTypes.setRenderLayer).
IN_CODE = {'trailer_bathroom_window': 'cutout', 'nightclub': 'cutout_mipped', 'hazard_piece': 'translucent', 'leak_prop': 'cutout', 'silo_ladder': 'cutout',
           'uncanny_furniture': 'cutout', 'domestic_fitting': 'cutout', 'literary_prop': 'cutout', 'uncanny_diner_door': 'cutout', 'uncanny_restroom_door': 'cutout'}
# Looked at and right as they are: the part of the name, and why.
ALLOWED = {
    'horror/log': 'ink on a paper', 'horror/transcript': 'ink on a folder', 'horror/footnote': 'ink on a paper',
    'corner/jar_': "only the jar's edges are painted, and an edge drawn whole reads as glass",
    'read_screen_': 'a mesh with real holes in it', 'feet_up/cobweb': 'thread', 'last_stop_neon_beer': 'the glow round the letters, on the sign',
    'night_collection/wall_notice_0': 'tape at the corners', 'borrasca_shop/wristband_0': 'blood',
    'crossing/feed_gate_3': 'the dark under a gate', 'crossing/source_2': 'wet weed',
    'tank/outlet_1': 'falling water, broken up by holes', 'truant_service/pipe_2': 'steam, broken up by holes',
    'read_porch_light': 'the frosted glass of a lamp', 'read_deck_lantern': 'the frosted glass of a lamp',
}
FAINT, WHOLE = 26, 230  # under a tenth the cutout layer leaves a pixel out; over nine tenths nobody sees that it is drawn whole


@lru_cache(None)
def alpha(name):
    ns, path = name.split(':', 1) if ':' in name else ('minecraft', name)
    if ns != 'the_oldest_house': return None
    file = ASSETS / 'textures' / (path + '.png')
    if not file.is_file(): return None
    im = Image.open(file).convert('RGBA')
    if file.with_suffix('.png.mcmeta').is_file() and im.height > im.width: im = im.crop((0, 0, im.width, im.width))
    return im.getchannel('A')


@lru_cache(None)
def model(name):
    """A model's textures, elements and layer, its parents' taken in. A parent of the game's own is taken to show the whole picture."""
    ns, path = name.split(':', 1) if ':' in name else ('minecraft', name)
    if ns != 'the_oldest_house': return {}, None, None
    data = json.loads((ASSETS / 'models' / (path + '.json')).read_text())
    textures, elements, layer = model(data['parent']) if 'parent' in data else ({}, None, None)
    return {**textures, **data.get('textures', {})}, data.get('elements', elements), data.get('render_type', layer)


def faces(textures, elements):
    if elements is None:
        for key in textures:
            if key != 'particle': yield key, (0, 0, 16, 16)
        return
    for e in elements:
        (x0, y0, z0), (x1, y1, z1) = e['from'], e['to']
        own = {'down': (x0, 16 - z1, x1, 16 - z0), 'up': (x0, z0, x1, z1), 'north': (16 - x1, 16 - y1, 16 - x0, 16 - y0),
               'south': (x0, 16 - y1, x1, 16 - y0), 'west': (z0, 16 - y1, z1, 16 - y0), 'east': (16 - z1, 16 - y1, 16 - z0, 16 - y0)}
        for side, face in e.get('faces', {}).items(): yield face['texture'].lstrip('#'), tuple(face.get('uv', own[side]))


def layers():
    """Every block model a blockstate names, with the layer it is drawn on."""
    for file in sorted((ASSETS / 'blockstates').glob('*.json')):
        state = json.loads(file.read_text()); named = []
        for v in state.get('variants', {}).values(): named += v if isinstance(v, list) else [v]
        for part in state.get('multipart', []): named += part['apply'] if isinstance(part['apply'], list) else [part['apply']]
        for name in sorted({v['model'] for v in named}):
            yield file.stem, name, IN_CODE.get(file.stem)


def main():
    seen, found = set(), {}
    for block, name, coded in layers():
        if (name, coded) in seen or not name.startswith('the_oldest_house:'): continue
        seen.add((name, coded))
        textures, elements, layer = model(name)
        layer = coded or (layer or 'solid').split(':')[-1]
        if layer.startswith('translucent'): continue
        worst = (0, 0, '')
        for key, (u0, v0, u1, v1) in faces(textures, elements):
            value = textures.get(key); hops = 0
            while isinstance(value, str) and value.startswith('#') and hops < 10: value = textures.get(value[1:]); hops += 1
            a = alpha(value) if isinstance(value, str) else None
            if a is None: continue
            w, h = a.size
            x0, x1 = sorted((u0 * w / 16, u1 * w / 16)); y0, y1 = sorted((v0 * h / 16, v1 * h / 16))
            box = max(0, math.floor(x0 + .01)), max(0, math.floor(y0 + .01)), min(w, max(1, math.ceil(x1 - .01))), min(h, max(1, math.ceil(y1 - .01)))
            size = (box[2] - box[0]) * (box[3] - box[1])
            if box[2] <= box[0] or box[3] <= box[1]: continue
            tones = a.crop(box).histogram()
            clear = sum(tones[:FAINT]) if layer == 'solid' else 0
            half = sum(tones[128 if layer == 'cutout_mipped' else FAINT:WHOLE])
            # Any clear pixel shows on the solid layer. An edge softened here and there does no harm on either; a pane does.
            if clear: worst = max(worst, (1 + clear / size, clear, value.split(':')[-1] + ' are clear'))
            elif half / size > .35: worst = max(worst, (half / size, half, value.split(':')[-1] + ' let something through'))
        if worst[0]: found[name] = f'{name.split(":")[-1].removeprefix("block/")} ({block}) is drawn {layer}, and {worst[1]} pixels of a face of {worst[2]}'
    wrong = [line for name, line in found.items() if not any('block/' + part in name for part in ALLOWED)]
    idle = [part for part in ALLOWED if not any('block/' + part in name for name in found)]
    if wrong or idle:
        print('\n'.join(sorted(wrong) + [f'{part} is allowed for, and nothing asks for it any more' for part in idle]))
        print(f'{len(wrong)} block models ask for more than their layer gives')
        return 1
    print(f'render layers: {len(seen)} block models, each picture suits the layer it is drawn on')
    return 0


if __name__ == '__main__': sys.exit(main())

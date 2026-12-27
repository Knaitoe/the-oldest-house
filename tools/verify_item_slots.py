#!/usr/bin/env python3
"""0.4.846: a thing carried stays inside its slot of the inventory.

An item drawn from boxes is turned and scaled for its slot by its model's `gui` display. Seventy-five of them reached over the slot's edge into the ones beside it: the
diner's plates, the coatroom's coats and boots, a compass, a cane. redrawn.in_slot() works the place out from the boxes; this looks at every item, with the
display its parents give it, and names each that reaches more than a pixel out. (The stories' building pieces are fitted by client.PieceClient.)
"""
import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from redrawn import seen  # noqa: E402

MODELS = Path(__file__).resolve().parents[1] / 'src/main/resources/assets/the_oldest_house/models'
# The game's own parent of every block, for an item that is shown as its block is.
BLOCK = {'rotation': [30, 225, 0], 'translation': [0, 0, 0], 'scale': [0.625] * 3}


def whole(path):
    """An item's boxes and the display it is shown in a slot with, its own or the nearest parent's; no boxes for a flat picture."""
    boxes = gui = None
    while True:
        m = json.loads(path.read_text(encoding='utf-8'))
        boxes = boxes or m.get('elements')
        gui = gui or m.get('display', {}).get('gui')
        parent = m.get('parent', '')
        if not parent.startswith('the_oldest_house:'):
            return boxes, gui or (BLOCK if parent.startswith('minecraft:block/') else {})
        path = MODELS / (parent.split(':')[1] + '.json')


def main():
    items, wrong = 0, []
    for path in sorted((MODELS / 'item').rglob('*.json')):
        boxes, gui = whole(path)
        if not boxes:
            continue
        items += 1
        scale, move = gui.get('scale', [1])[0], gui.get('translation', [0, 0, 0])
        x0, y0, x1, y1 = (v * scale + move[i % 2] for i, v in enumerate(seen(boxes, gui.get('rotation', [0, 0, 0]))))
        out = max(-x0, -y0, x1, y1) - 8
        if out > 1:
            wrong.append(f'{path.relative_to(MODELS / "item").with_suffix("")}: {out:.1f} pixels out of its slot')
    for w in wrong:
        print(w)
    print(f'{items} items drawn from boxes, {len(wrong) or "none"} out of their slot.')
    if '--check' in sys.argv and wrong or items < 150:
        sys.exit(1)


if __name__ == '__main__':
    main()

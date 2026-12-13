"""Food goes off in the House (0.4.818): spoiled food, one 16x16 item in vanilla's manner.

A shapeless lump gone gray-green, darker where it has sunk, with pale fuzz of mold on top and a few dark spots. It stands for any food
that went off (its name says which: "Spoiled Bread"). Also writes its model, its names, and its place in the composter (NeoForge's
compostables data map), and --check verifies everything.
"""
from pathlib import Path
import argparse
import json
import random
import flicker
from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
A = ROOT / 'src/main/resources/assets/the_oldest_house'
COMPOST = ROOT / 'src/main/resources/data/neoforge/data_maps/item/compostables.json'
NAMES = {'item.the_oldest_house.spoiled_food': 'Spoiled Food', 'item.the_oldest_house.spoiled_food.of': 'Spoiled %s'}
MODEL = {'parent': 'minecraft:item/generated', 'textures': {'layer0': 'the_oldest_house:item/spoiled_food'}}
COMPOSTABLES = {'values': {'the_oldest_house:spoiled_food': {'chance': 0.65}}}

OUTLINE = (52, 48, 30, 255)
BODY = [(112, 108, 64), (104, 102, 58), (118, 112, 68), (98, 96, 56)]
SUNK = [(82, 80, 46), (76, 76, 44)]
MOLD = [(196, 204, 168), (184, 196, 156), (206, 212, 182)]
SPOT = (58, 56, 36)


def lump():
    """Which pixels the lump covers: a low, lopsided mound."""
    rows = {4: (6, 10), 5: (4, 12), 6: (3, 13), 7: (2, 13), 8: (2, 14), 9: (2, 14), 10: (2, 14), 11: (3, 14), 12: (3, 13), 13: (5, 11)}
    return {(x, y) for y, (a, b) in rows.items() for x in range(a, b + 1)}


def texture():
    r = random.Random(818)
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    cells = lump()
    for x, y in sorted(cells):
        edge = any((x + dx, y + dy) not in cells for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))
        if edge:
            color = OUTLINE
        elif y >= 11 or (x, y) in {(9, 9), (10, 9), (10, 10), (11, 10)}:
            color = r.choice(SUNK) + (255,)
        elif y <= 6 and r.random() < .75:
            color = r.choice(MOLD) + (255,)
        else:
            color = r.choice(BODY) + (255,)
        im.putpixel((x, y), color)
    for x, y in ((6, 8), (11, 7), (5, 10), (8, 11)):
        im.putpixel((x, y), SPOT)
    return im


def main():
    check = argparse.ArgumentParser(); check.add_argument('--check', action='store_true'); check = check.parse_args().check
    im = texture(); path = A / 'textures/item/spoiled_food.png'; model = A / 'models/item/spoiled_food.json'
    lang_path = A / 'lang/en_us.json'; lang = json.loads(lang_path.read_text())
    if check:
        with Image.open(path) as actual:
            assert actual.convert('RGBA').tobytes() == im.tobytes(), path.name
        assert json.loads(model.read_text()) == flicker.settled(MODEL), model.name
        assert json.loads(COMPOST.read_text()) == flicker.settled(COMPOSTABLES), COMPOST.name
        for key, name in NAMES.items():
            assert lang.get(key) == name, key
    else:
        path.parent.mkdir(parents=True, exist_ok=True); im.save(path, optimize=True)
        model.write_text(flicker.dumps(MODEL, indent=2) + '\n')
        COMPOST.parent.mkdir(parents=True, exist_ok=True); COMPOST.write_text(flicker.dumps(COMPOSTABLES, indent=2) + '\n')
        lang.update(NAMES); lang_path.write_text(flicker.dumps(lang, indent=2, ensure_ascii=False) + '\n')
    print(('Verified' if check else 'Drew') + ' spoiled food: its texture, model, names and place in the composter.')


if __name__ == '__main__':
    main()

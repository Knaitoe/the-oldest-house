"""Art for the House's read of a reader's age (0.4.372): Harrigan's spare as a handset with buttons.

A candybar phone, upright like the clock and the compass: a stub aerial, an earpiece, a small green screen with a line of text on it, three
columns of keys below. The existing phone item keeps its own texture; custom_model_data 1 selects this one.

0.4.846: drawn again at the sixteen pixels of the game's own items; it had been thirty-two, with keys too small to be seen in a slot. The
picture is written out below, and --check compares it with the file.

  python3 tools/draw_age_art.py           draws the handset, its model and the phone's override
  python3 tools/draw_age_art.py --check   verifies all three
"""
import json
import sys
from pathlib import Path
from redrawn import art

ASSETS = Path(__file__).resolve().parents[1] / 'src/main/resources/assets/the_oldest_house'
TEXTURE = ASSETS / 'textures/item/phone_handset.png'
MODEL = ASSETS / 'models/item/phone_handset.json'
PHONE = ASSETS / 'models/item/phone.json'
HANDSET_MODEL = {'parent': 'minecraft:item/generated', 'textures': {'layer0': 'the_oldest_house:item/phone_handset'}}
OVERRIDE = {'predicate': {'custom_model_data': 1}, 'model': 'the_oldest_house:item/phone_handset'}

INK = {'o': '#1f2126', 'e': '#6d7179', 'm': '#4b4f56', 'd': '#393c42',      # the case: outline, lit edge, face, shaded edge
       'k': '#b4b8be', 's': '#16171a', 'z': '#2a2f2a', 'L': '#a3c083', 'i': '#4f6840'}  # keys, earpiece, the screen's rim, the screen, its text
HANDSET = """
    .........oo.....
    .........eo.....
    .........eo.....
    ....oooooooo....
    ....oeksskdo....
    ....oezzzzdo....
    ....oLLLLLLo....
    ....oLiiLLLo....
    ....oLLLLLLo....
    ....oezzzzdo....
    ....okmkmkdo....
    ....oemmmmdo....
    ....okmkmkdo....
    ....oemmmmdo....
    ....okmkmkdo....
    ....oooooooo...."""


def phone_model():
    model = json.loads(PHONE.read_text())
    overrides = [o for o in model.get('overrides', []) if o.get('predicate', {}).get('custom_model_data') != 1]
    model['overrides'] = overrides + [OVERRIDE]
    return model


def check():
    from PIL import Image
    with Image.open(TEXTURE) as saved:
        assert saved.size == (16, 16) and saved.convert('RGBA').tobytes() == art(HANDSET, INK).tobytes(), TEXTURE
    assert json.loads(MODEL.read_text()) == HANDSET_MODEL, MODEL
    assert OVERRIDE in json.loads(PHONE.read_text()).get('overrides', []), PHONE
    print('Verified the handset texture, its model and the phone override.')


def main():
    if '--check' in sys.argv:
        check()
        return
    art(HANDSET, INK).save(TEXTURE)
    MODEL.write_text(json.dumps(HANDSET_MODEL, indent=2) + '\n')
    PHONE.write_text(json.dumps(phone_model(), indent=2) + '\n')
    check()


if __name__ == '__main__':
    main()

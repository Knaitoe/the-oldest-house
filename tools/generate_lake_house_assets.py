"""The house at the bottom of the lake: sounds, models and names written in code.

- Three original subtitled sounds under sounds/lake_house/: the compressor's engine, the canoe scraping the culvert, and
  air hissing into the tanks. Each gets its sounds.json entry and subtitle.
- The lent gear's item models: the tanks and flashlight are flat icons. The diving helmet is built of elements, so it reads as
  a helmet in the hand and is worn whole on the head (the vanilla head layer draws any worn item model); since 0.4.846 its
  model and its pictures belong to tools/draw_first_items.py.
- The names of the canoe, the gear and the compressor.

The textures are drawn by tools/draw_lake_house_art.py. Run both again only to redraw. The compressor on the raft, its pictures, its model
and its states, is tools/draw_first_materials.py's since 0.4.846.
Usage: python3 tools/generate_lake_house_assets.py
"""
from pathlib import Path
import json
import flicker

import numpy as np
import soundfile

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / 'src/main/resources/assets/the_oldest_house'
RATE = 22050
NS = 'the_oldest_house'


def t_of(seconds):
    return np.arange(round(RATE * seconds)) / RATE


def noise(seconds, seed):
    return np.random.default_rng(seed).uniform(-1, 1, round(RATE * seconds))


def lowpass(signal, alpha):
    out = np.zeros_like(signal)
    acc = 0.0
    for i, v in enumerate(signal):
        acc += alpha * (v - acc)
        out[i] = acc
    return out


def normalize(signal, peak=.8):
    return signal / max(1e-9, np.max(np.abs(signal))) * peak


# ------------------------------------------------------------------------------------------------ sounds
def compressor():
    """A small petrol engine on a raft, one second of it: a thudding single cylinder, valve clatter and a belt's whine."""
    seconds = 1.0
    t = t_of(seconds)
    beat = 9.0  # firings a second
    phase = (t * beat) % 1.0
    thump = np.exp(-phase * 18) * (np.sin(2 * np.pi * 62 * t) + .6 * np.sin(2 * np.pi * 124 * t))
    clatter = lowpass(noise(seconds, 31), .55) * np.exp(-((phase - .45) % 1.0) * 40) * .35
    whine = np.sin(2 * np.pi * (410 + 6 * np.sin(2 * np.pi * 3 * t)) * t) * .05
    rumble = lowpass(noise(seconds, 33), .03) * .5
    # Fade the ends a touch so the clip repeats each second without a click.
    envelope = np.clip(t / .02, 0, 1) * np.clip((seconds - t) / .02, 0, 1)
    return normalize((thump + clatter + whine + rumble) * envelope, .7)


def scrape():
    """A canoe's hull dragged along wet concrete: a gritty, juddering scrape that catches and slips."""
    seconds = .9
    t = t_of(seconds)
    grit = noise(seconds, 41)
    body = lowpass(grit, .25) - lowpass(grit, .04)
    stick = (np.sin(2 * np.pi * 17 * t + 2 * np.sin(2 * np.pi * 3 * t)) > .2).astype(float)
    stick = lowpass(stick, .02)
    hull = np.sin(2 * np.pi * 140 * t) * lowpass(noise(seconds, 43), .01) * 1.5
    envelope = np.clip(t / .08, 0, 1) * np.clip((seconds - t) / .25, 0, 1)
    return normalize((body * (.4 + .6 * stick) + hull * .3) * envelope)


def hiss():
    """Compressed air into a tank: a hard hiss that rises, holds and falls away as the needle stops."""
    seconds = 1.4
    t = t_of(seconds)
    air = noise(seconds, 51)
    hissing = air - lowpass(air, .35)
    envelope = np.clip(t / .12, 0, 1) * np.clip((seconds - t) / .5, 0, 1)
    tone = np.sin(2 * np.pi * (2400 + 300 * t) * t) * .04
    click = np.zeros_like(t)
    n = round(RATE * .03)
    click[:n] = lowpass(noise(.03, 53), .6)[:n] * np.exp(-np.arange(n) / (RATE * .006))
    return normalize(hissing * envelope * .9 + tone * envelope + click)


SOUNDS = {
    'compressor': (compressor, 'Compressor chugs', 24),
    'scrape': (scrape, 'Canoe scrapes concrete', 20),
    'hiss': (hiss, 'Air hisses into tanks', 16),
}


# ------------------------------------------------------------------------------------------------ names
NAMES = {
    'item.the_oldest_house.lake_house_flashlight': 'Flashlight',
    'item.the_oldest_house.lake_house_helmet': 'Gold diving helmet',
    'item.the_oldest_house.lake_house_tanks': 'Air tanks',
    'block.the_oldest_house.lake_house_compressor': 'Compressor',
    'entity.the_oldest_house.lake_house_canoe': 'Green canoe',
}


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    original = path.read_text() if path.exists() else '\n'
    text = flicker.dumps(data, indent=2, ensure_ascii=False)
    if original.endswith('\n'):
        text += '\n'
    path.write_text(text)


def main():
    folder = ASSETS / 'sounds/lake_house'
    folder.mkdir(parents=True, exist_ok=True)
    table = json.loads((ASSETS / 'sounds.json').read_text())
    lang = json.loads((ASSETS / 'lang/en_us.json').read_text())
    for name, (make, subtitle, reach) in SOUNDS.items():
        soundfile.write(str(folder / f'{name}.ogg'), make().astype(np.float32), RATE, format='OGG', subtype='VORBIS')
        table[f'lake_house.{name}'] = {'subtitle': f'subtitles.{NS}.lake_house.{name}',
                                       'sounds': [{'name': f'{NS}:lake_house/{name}', 'stream': False, 'attenuation_distance': reach}]}
        lang[f'subtitles.{NS}.lake_house.{name}'] = subtitle
    lang.update(NAMES)
    write_json(ASSETS / 'sounds.json', table)
    write_json(ASSETS / 'lang/en_us.json', lang)
    write_json(ASSETS / 'models/item/lake_house_tanks.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'{NS}:item/lake_house_tanks'}})
    write_json(ASSETS / 'models/item/lake_house_flashlight.json', {'parent': 'minecraft:item/handheld', 'textures': {'layer0': f'{NS}:item/lake_house_flashlight'}})
    print('wrote three sounds, the gear models and the names')


if __name__ == '__main__':
    main()

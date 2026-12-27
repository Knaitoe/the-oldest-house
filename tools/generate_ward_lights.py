#!/usr/bin/env python3
"""The two sounds of the hospital's ceiling lights (0.4.77). The lamp itself, lit and dark, is drawn by tools/draw_institute_ward.py (0.4.843).

The hum is a mains buzz with its harmonics and a slow beat; the flicker is the click and stutter of a tube catching.
Nothing is sampled. Both are subtitled.
Run from the repository root:
    python3 tools/generate_ward_lights.py
"""
import json
from pathlib import Path

import numpy as np
import soundfile

ROOT = Path(__file__).resolve().parents[1]
A = ROOT / 'src/main/resources/assets/the_oldest_house'
RATE = 22050


def hum():
    t = np.arange(int(RATE * 3.0)) / RATE
    buzz = sum(a * np.sign(np.sin(2 * np.pi * f * t)) * 0.25 + a * np.sin(2 * np.pi * f * t) for f, a in ((120, .5), (240, .3), (360, .14), (480, .06)))
    beat = 1 + .18 * np.sin(2 * np.pi * .7 * t)
    rng = np.random.default_rng(477)
    hiss = rng.normal(0, .02, t.size)
    out = (buzz * beat + hiss) * .22
    # Loop cleanly: the cycle count is whole at 3 seconds, and a short crossfade covers the hiss.
    fade = int(RATE * .05)
    out[:fade] = out[:fade] * np.linspace(0, 1, fade) + out[-fade:] * np.linspace(1, 0, fade)
    return out[:-fade]


def flicker():
    t = np.arange(int(RATE * .7)) / RATE
    rng = np.random.default_rng(4771)
    out = np.zeros_like(t)
    # Three clicks of the starter, each a burst of buzz that catches and drops.
    for start, length, level in ((.0, .06, .9), (.16, .1, .7), (.38, .22, 1.0)):
        a, b = int(start * RATE), int((start + length) * RATE)
        seg = t[a:b] - start
        tone = np.sign(np.sin(2 * np.pi * 120 * seg)) * .4 + np.sin(2 * np.pi * 240 * seg) * .4
        env = np.exp(-seg * 18) * level
        out[a:b] += (tone + rng.normal(0, .3, seg.size)) * env
        click = int(RATE * .004)
        out[a:a + click] += rng.normal(0, 1, click) * level
    return np.clip(out * .45, -1, 1)


def main():
    folder = A / 'sounds/ward'
    folder.mkdir(parents=True, exist_ok=True)
    cues = {'hum': (hum, 'Fluorescent light hums'), 'flicker': (flicker, 'Fluorescent light flickers')}
    sounds = json.loads((A / 'sounds.json').read_text())
    lang = json.loads((A / 'lang/en_us.json').read_text())
    for name, (make, subtitle) in cues.items():
        soundfile.write(str(folder / f'{name}.ogg'), make().astype(np.float32), RATE, format='OGG', subtype='VORBIS')
        sounds[f'ward.{name}'] = {'sounds': [{'name': f'the_oldest_house:ward/{name}', 'attenuation_distance': 10}], 'subtitle': f'subtitles.the_oldest_house.ward.{name}'}
        lang[f'subtitles.the_oldest_house.ward.{name}'] = subtitle
    (A / 'sounds.json').write_text(json.dumps(sounds, indent=2) + '\n')
    (A / 'lang/en_us.json').write_text(json.dumps(lang, indent=2, ensure_ascii=False) + '\n')
    print('Wrote the hum and the flicker of the ward lights.')


if __name__ == '__main__':
    main()

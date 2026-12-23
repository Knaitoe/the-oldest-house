"""Camp Blood's small radio and its ping-pong ball (0.4.828, docs/CAMP_BLOOD_CABINS_0_4_828.md).

The radio: six seconds of a slow dance band on a summer night, through a speaker the size of a jam jar lid. It joins on to itself, so the
set can play it over until somebody turns it off or its batteries go. An original tune over a plain round of four chords. The ball: a
serve, a bounce on either side of the net, and then the floor, quicker and quieter, until it rolls.

Synthesized from oscillators and noise with Movie Night's building blocks; no recordings. Mono, so Minecraft places them where they are.
Run from the repository root. An existing file is kept, so a committed sound only changes when it is deleted first.
"""
import json
import sys
from pathlib import Path

ROWS = {'camp_radio': ('A small radio plays a slow tune', 24), 'camp_pingpong': ('A ball bounces away', 24)}
ASSET_ROOT = Path(__file__).resolve().parents[1] / 'src/main/resources/assets/the_oldest_house'
LENGTH = 6.0  # seconds: CampFittingBlock.TUNE, 120 ticks


def check():
    sounds = json.loads((ASSET_ROOT / 'sounds.json').read_text())
    lang = json.loads((ASSET_ROOT / 'lang/en_us.json').read_text())
    for name, (subtitle, reach) in ROWS.items():
        path = ASSET_ROOT / f'sounds/literary/{name}.ogg'
        assert path.exists() and path.stat().st_size > 1000, path
        assert sounds[f'literary.{name}'] == {'sounds': [{'name': f'the_oldest_house:literary/{name}', 'attenuation_distance': reach}], 'subtitle': f'subtitles.the_oldest_house.literary.{name}'}, name
        assert lang[f'subtitles.the_oldest_house.literary.{name}'] == subtitle, name
    print("Verified Camp Blood's radio and its ping-pong ball.")


if __name__ == '__main__' and '--check' in sys.argv:
    check()
    sys.exit(0)

import numpy as np  # noqa: E402
import soundfile  # noqa: E402

from generate_movie_night_audio import ASSETS, RATE, seconds, times, band, bass, envelope, note, normalized, update  # noqa: E402

rng = np.random.default_rng(828)
BEAT = LENGTH / 8


def around(out, sound, at):
    """Laid in at this second; what rings on past the end comes in again at the beginning, so the tune has no seam."""
    start = seconds(at)
    idx = (np.arange(len(sound)) + start) % len(out)
    np.add.at(out, idx, sound)


def sax(freq, length):
    """The lead: a reed with a breath on it, and a slow shake that comes in late on the long notes."""
    n = seconds(length)
    t = times(n)
    shake = 1 + .008 * np.sin(2 * np.pi * 5.2 * t) * np.minimum(1, np.maximum(0, t - .18) / .25)
    phase = 2 * np.pi * np.cumsum(freq * shake) / RATE
    tone = sum(np.sin(k * phase) / k ** (.75 if k % 2 else 1.1) for k in range(1, 9))
    edge = np.minimum(1, t / .035) * np.minimum(1, (t[-1] - t) / .07)
    return (tone + band(rng.standard_normal(n), 900, 3500) * .12) * edge


def keys(freqs, length):
    """The piano's right hand, three to the beat."""
    n = seconds(length)
    t = times(n)
    return sum(np.sin(2 * np.pi * f * t) + .4 * np.sin(4 * np.pi * f * t) + .15 * np.sin(6 * np.pi * f * t) for f in freqs) * envelope(n, .003, .16) / len(freqs)


def camp_radio():
    out = np.zeros(seconds(LENGTH))
    chords = [('G2', ['B3', 'D4', 'G4']), ('E2', ['B3', 'E4', 'G4']), ('C3', ['C4', 'E4', 'G4']), ('D3', ['A3', 'D4', 'F#4'])]
    for i, (root, chord) in enumerate(chords):
        start = i * 2 * BEAT
        for k, (step, length) in enumerate(((0, 1.2), (1, .7), (5 / 3, .35))):
            around(out, bass(note(root) * (1.5 if k == 1 else 1), length * BEAT) * .5, start + step * BEAT)
        for k in range(6):
            around(out, keys([note(c) for c in chord], BEAT * .5) * (.3 if k % 3 == 0 else .19), start + k * BEAT / 3)
        n = seconds(.12)
        around(out, band(rng.standard_normal(n), 1500, 7000) * envelope(n, .001, .035) * .3, start + BEAT)
    # The tune, in thirds of a beat: a climb, a long note let down, and a turn that leads back to the start.
    at = 0
    for name, thirds in (('D5', 2), ('B4', 1), ('D5', 3), ('G5', 2), ('F#5', 1), ('E5', 3), ('E5', 2), ('D5', 1), ('C5', 1), ('E5', 2), ('D5', 3), ('A4', 1), ('B4', 2)):
        around(out, sax(note(name), thirds * BEAT / 3 * .95) * .13, at * BEAT / 3)
        at += thirds
    assert at == 24, at
    # The set: a narrow band with a tinny ring in it, driven a little too hard, and the night's hiss under it.
    x = band(np.tile(out, 3), 420, 3000)
    x = (x + .9 * band(x, 1100, 2500))[len(out):2 * len(out)]
    x = np.tanh(x / np.abs(x).max() * .9)
    hiss = band(np.tile(rng.standard_normal(len(out)), 3), 1200, 6000)[len(out):2 * len(out)]
    return x + hiss * .012


def camp_pingpong():
    out = np.zeros(seconds(3.0))

    def knock(at, freq, low, loud, length=.045):
        """A hollow ball on something hard: its own ring, the board's knock under it, and the tick of the shell."""
        n = seconds(length * 3)
        t = times(n)
        ring = np.sin(2 * np.pi * freq * t) * envelope(n, .0004, length * .42) + .45 * np.sin(2 * np.pi * freq * 1.62 * t) * envelope(n, .0004, length * .25)
        under = np.sin(2 * np.pi * low * t) * envelope(n, .001, length * .7)
        tick = band(rng.standard_normal(n), 2500, 9000) * envelope(n, .0003, .006)
        i = seconds(at)
        out[i:i + n] += ((ring + .7 * under + .5 * tick) * loud)[:len(out) - i]
    knock(.02, 720, 240, 1, .06)
    knock(.17, 1180, 420, .8)
    knock(.44, 1150, 400, .62)
    at, gap, loud = .86, .36, .7
    while gap > .024:
        knock(at, 930 + rng.uniform(-25, 25), 175, loud)
        at, gap, loud = at + gap, gap * .8, loud * .83
    # It rolls the last of the way, over the joints between the boards.
    n = seconds(.5)
    roll = band(rng.standard_normal(n), 300, 1500) * np.linspace(1, 0, n) ** 1.5 * .035
    i = seconds(at)
    out[i:i + n] += roll[:max(0, len(out) - i)]
    for k in range(3):
        knock(at + .09 + k * .13, 880, 160, .05 - k * .012, .02)
    return out


MAKERS = {'camp_radio': camp_radio, 'camp_pingpong': camp_pingpong}


def main():
    for name, (subtitle, reach) in ROWS.items():
        target = ASSETS / f'sounds/literary/{name}.ogg'
        if not target.exists():
            soundfile.write(str(target), normalized(MAKERS[name]()).astype(np.float32), RATE, format='OGG', subtype='VORBIS')
        update(ASSETS / 'sounds.json', f'literary.{name}', {'sounds': [{'name': f'the_oldest_house:literary/{name}', 'attenuation_distance': reach}], 'subtitle': f'subtitles.the_oldest_house.literary.{name}'})
        update(ASSETS / 'lang/en_us.json', f'subtitles.the_oldest_house.literary.{name}', subtitle)
    check()


if __name__ == '__main__':
    main()

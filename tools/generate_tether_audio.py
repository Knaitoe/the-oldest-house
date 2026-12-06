"""Original sound for Tether (0.4.779, docs/TETHER_0_4_779.md):
- the reader's own breathing inside the helmet: slow and close, in for 1.6 seconds and out for 2.2, a faint click of the suit's valve
  at each turn, two breaths to a nine-second loop, the second a little unlike the first;
- (0.4.780, docs/TETHER_0_4_780.md) the same breathing quickened, for the second tether and the reel's start: in for 0.9 seconds and
  out for 1.1, shallower, four breaths to the same nine-second loop, each a little unlike the last.

Synthesized from noise with Movie Night's building blocks; no recordings. The loop wraps: its noise is shaped in one pass over the
whole loop and every breath has died away before the loop's end, so the end runs into the start. Existing files are kept.
"""
import json
import sys
from pathlib import Path

ROWS = {
    'breath': ('Your breathing', 4),
    'breath_quick': ('Your breathing quickens', 4),
}
LOOP = 9.0
ASSET_ROOT = Path(__file__).resolve().parents[1] / 'src/main/resources/assets/the_oldest_house'


def entry(name, reach):
    return {'sounds': [{'name': f'the_oldest_house:tether/{name}', 'attenuation_distance': reach}], 'subtitle': f'subtitles.the_oldest_house.tether.{name}'}


def check():
    sounds = json.loads((ASSET_ROOT / 'sounds.json').read_text())
    lang = json.loads((ASSET_ROOT / 'lang/en_us.json').read_text())
    for name, (subtitle, reach) in ROWS.items():
        path = ASSET_ROOT / f'sounds/tether/{name}.ogg'
        assert path.exists() and path.stat().st_size > 1000, path
        assert sounds[f'tether.{name}'] == entry(name, reach), name
        assert lang[f'subtitles.the_oldest_house.tether.{name}'] == subtitle, name
    print(f'Verified Tether\'s {len(ROWS)} original cues.')


if __name__ == '__main__' and '--check' in sys.argv:
    check()
    sys.exit(0)

import numpy as np  # noqa: E402
import soundfile  # noqa: E402
from generate_movie_night_audio import ASSETS, RATE, seconds, times, band, normalized, update  # noqa: E402

rng = np.random.default_rng(779)


def periodic_noise(n, low, high):
    """Noise shaped in one pass over the whole loop, so it wraps: a band from low to high Hz, unit loudness."""
    f = np.fft.rfftfreq(n, 1 / RATE)
    spectrum = np.fft.rfft(rng.standard_normal(n)) * (f / (f + low)) ** 2 / (1 + (f / high) ** 6)
    x = np.fft.irfft(spectrum, n=n)
    return x / max(np.std(x), 1e-8)


def swell(t, start, length, peak):
    """A breath's loudness: up quickly, held, and let go, zero outside its span; peak is where in the span it is loudest (0 to 1)."""
    u = np.clip((t - start) / length, 0, 1)
    rise = np.clip(u / peak, 0, 1)
    fall = np.clip((1 - u) / (1 - peak), 0, 1)
    inside = (t >= start) & (t <= start + length)
    return np.where(inside, np.sin(rise * np.pi / 2) ** 2 * np.sin(fall * np.pi / 2) ** 1.5, 0.0)


def click(n, at, loud):
    """The valve: a dry tick of a few milliseconds, high and small."""
    out = np.zeros(n)
    k = seconds(0.006)
    tick = rng.standard_normal(k) * np.exp(-np.arange(k) / (k / 5))
    start = seconds(at)
    out[start:start + k] += band(tick, 2500, 9000)[:max(0, min(k, n - start))] * loud
    return out


def helmet(x):
    """A small hard room around the head: a few close reflections off the visor and the shell."""
    out = x.copy()
    for delay, gain in ((0.0021, 0.42), (0.0037, 0.3), (0.0058, 0.2), (0.0089, 0.12)):
        out += np.roll(x, seconds(delay)) * gain
    return out


def breath():
    n = seconds(LOOP)
    t = times(n)
    air_in = periodic_noise(n, 700, 3200)
    air_out = periodic_noise(n, 280, 1700)
    chest = periodic_noise(n, 90, 320)
    out = np.zeros(n)
    # Two breaths: in for 1.6 s, out for 2.2 s, then a held moment; the second a touch deeper and later than the first.
    for start, depth in ((0.15, 1.0), (4.6, 1.12)):
        inhale = swell(t, start, 1.6, 0.7) * depth
        exhale = swell(t, start + 1.7, 2.2, 0.25) * depth
        out += air_in * inhale * 0.55 + air_out * exhale * 0.7 + chest * exhale * 0.18
        out += click(n, start + 1.62, 0.5 * depth) + click(n, start + 3.95, 0.3 * depth)
    return helmet(out)


def breath_quick():
    n = seconds(LOOP)
    t = times(n)
    air_in = periodic_noise(n, 760, 3400)
    air_out = periodic_noise(n, 320, 1900)
    chest = periodic_noise(n, 100, 340)
    out = np.zeros(n)
    # Four breaths, in for 0.9 s and out for 1.1 s, shallower than the slow ones; each a touch unlike the last.
    for start, depth in ((0.1, 0.72), (2.32, 0.78), (4.55, 0.7), (6.8, 0.8)):
        inhale = swell(t, start, 0.9, 0.65) * depth
        exhale = swell(t, start + 0.95, 1.1, 0.3) * depth
        out += air_in * inhale * 0.6 + air_out * exhale * 0.66 + chest * exhale * 0.14
        out += click(n, start + 0.92, 0.42 * depth)
    return helmet(out)


MAKERS = {'breath': breath, 'breath_quick': breath_quick}


def main():
    folder = ASSETS / 'sounds/tether'
    folder.mkdir(parents=True, exist_ok=True)
    for name, (subtitle, reach) in ROWS.items():
        target = folder / f'{name}.ogg'
        if not target.exists():
            soundfile.write(str(target), normalized(MAKERS[name]()).astype(np.float32), RATE, format='OGG', subtype='VORBIS')
        update(ASSETS / 'sounds.json', f'tether.{name}', entry(name, reach))
        update(ASSETS / 'lang/en_us.json', f'subtitles.the_oldest_house.tether.{name}', subtitle)


if __name__ == '__main__':
    main()

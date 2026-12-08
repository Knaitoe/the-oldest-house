"""Original sounds for Last Weekend at Pinehook (0.4.364):
- knuckles rapping on a window pane;
- the breaker going, and the cabin's hum with it;
- something heavy going over in the shed;
- a camera's flash charging and going off;
- a tape going into the deck.
0.4.811 (the owner: "ensure to add audio cues to the movies too"): the two films' soundtracks, as heard through the television's small
speaker (everything kept between 250 and 4000 Hz): Casey's wedding film (an organ chord, a slide whistle as the groom trips, the cake
going, a laugh track) and the rented slasher (crickets by the lake, a low drone rising as the figure comes up behind her, the stabbing
strings, her scream).

Synthesized from oscillators and noise with Movie Night's building blocks; no recordings. Existing files are kept.
"""
import json
import sys
from pathlib import Path

ROWS = {
    'knock': ('Knuckles rap on glass', 16),
    'breaker': ('The power cuts out', 16),
    'crash': ('Something crashes in the shed', 24),
    'flash': ('A camera flashes', 10),
    'tape': ('A tape slots into the deck', 8),
    'film_organ': ('On the television: a wedding organ', 12),
    'film_trip': ('On the television: a slide whistle', 12),
    'film_splat': ('On the television: a cake goes over', 12),
    'film_laugh': ('On the television: a laugh track', 12),
    'film_crickets': ('On the television: crickets by a lake', 12),
    'film_drone': ('On the television: an ominous drone', 12),
    'film_stab': ('On the television: stabbing strings', 12),
    'film_scream': ('On the television: a scream', 14),
}
ASSET_ROOT = Path(__file__).resolve().parents[1] / 'src/main/resources/assets/the_oldest_house'


def check():
    sounds = json.loads((ASSET_ROOT / 'sounds.json').read_text())
    lang = json.loads((ASSET_ROOT / 'lang/en_us.json').read_text())
    for name, (subtitle, reach) in ROWS.items():
        path = ASSET_ROOT / f'sounds/pinehook/{name}.ogg'
        assert path.exists() and path.stat().st_size > 1000, path
        assert sounds[f'pinehook.{name}'] == {'sounds': [{'name': f'the_oldest_house:pinehook/{name}', 'attenuation_distance': reach}], 'subtitle': f'subtitles.the_oldest_house.pinehook.{name}'}, name
        assert lang[f'subtitles.the_oldest_house.pinehook.{name}'] == subtitle, name
    print(f'Verified Pinehook\'s {len(ROWS)} original cues.')


if __name__ == '__main__' and '--check' in sys.argv:
    check()
    sys.exit(0)

import numpy as np  # noqa: E402
import soundfile  # noqa: E402
from generate_movie_night_audio import ASSETS, RATE, seconds, times, band, envelope, adsr, place, normalized, update  # noqa: E402

rng = np.random.default_rng(6400)


def knock():
    n = seconds(0.9)
    out = np.zeros(n)
    for at in (0.0, 0.18, 0.36):
        k = seconds(0.09)
        t = times(k)
        tap = band(rng.standard_normal(k), 900, 5200) * envelope(k, 0.0005, 0.012)
        ring = np.sin(2 * np.pi * 2350 * t) * envelope(k, 0.0005, 0.03) * 0.35
        place(out, tap + ring, at)
    return out


def breaker():
    n = seconds(1.6)
    out = np.zeros(n)
    k = seconds(0.12)
    place(out, band(rng.standard_normal(k), 150, 2400) * envelope(k, 0.001, 0.025), 0.0)
    k = seconds(1.4)
    t = times(k)
    freq = 60 * (1 - 0.6 * t / 1.4)
    hum = np.sin(2 * np.pi * np.cumsum(freq) / RATE) * np.linspace(0.5, 0.0, k) ** 1.5
    place(out, hum * 0.6, 0.05)
    return out


def crash():
    n = seconds(1.3)
    out = np.zeros(n)
    k = seconds(0.5)
    place(out, band(rng.standard_normal(k), 60, 900) * envelope(k, 0.002, 0.12), 0.0)
    for at in (0.08, 0.2, 0.31, 0.5):
        k = seconds(0.25)
        place(out, band(rng.standard_normal(k), 300, 4000) * envelope(k, 0.001, 0.05) * (0.3 + 0.5 * rng.random()), at)
    return out


def flash():
    n = seconds(1.0)
    out = np.zeros(n)
    k = seconds(0.7)
    t = times(k)
    whine = np.sin(2 * np.pi * (2000 + 3500 * t / 0.7) * t) * adsr(k, 0.05, 0.1) * 0.25
    place(out, whine, 0.0)
    k = seconds(0.08)
    place(out, band(rng.standard_normal(k), 1500, 9000) * envelope(k, 0.0005, 0.015), 0.72)
    return out


def tape():
    n = seconds(1.1)
    out = np.zeros(n)
    k = seconds(0.1)
    place(out, band(rng.standard_normal(k), 400, 3000) * envelope(k, 0.001, 0.02), 0.0)
    k = seconds(0.12)
    place(out, band(rng.standard_normal(k), 200, 1800) * envelope(k, 0.001, 0.03), 0.25)
    k = seconds(0.7)
    t = times(k)
    whirr = band(rng.standard_normal(k), 600, 2400) * (0.6 + 0.4 * np.sin(2 * np.pi * 30 * t)) * adsr(k, 0.1, 0.2) * 0.3
    place(out, whirr, 0.38)
    return out


def speaker(x):
    """Through the television's small speaker."""
    return band(x, 250, 4000)


def organ():
    n = seconds(2.6)
    t = times(n)
    out = np.zeros(n)
    for f in (174.6, 220.0, 261.6, 349.2):
        for h, a in ((1, 1), (2, .5), (3, .25), (4, .18)):
            out += np.sin(2 * np.pi * f * h * t) * a * (1 + .004 * np.sin(2 * np.pi * 5.5 * t))
    return speaker(out * adsr(n, .12, .6))


def trip():
    n = seconds(.9)
    out = np.zeros(n)
    k = seconds(.6)
    t = times(k)
    freq = 1900 * (1 - .75 * t / .6)
    place(out, np.sin(2 * np.pi * np.cumsum(freq) / RATE) * adsr(k, .02, .1) * .5, 0.0)
    k = seconds(.3)
    place(out, band(rng.standard_normal(k), 60, 700) * envelope(k, .002, .06), .6)
    return speaker(out)


def splat():
    n = seconds(.7)
    out = np.zeros(n)
    k = seconds(.5)
    wet = band(rng.standard_normal(k), 200, 1600) * envelope(k, .003, .09)
    place(out, wet, 0.0)
    for at in (.12, .2, .31):
        k = seconds(.08)
        place(out, band(rng.standard_normal(k), 800, 3000) * envelope(k, .001, .02) * .4, at)
    return speaker(out)


def laugh():
    """A studio audience: a dozen voices, each a run of "ha"s on its own pitch and pace, rising and dying away together."""
    n = seconds(3.0)
    out = np.zeros(n)
    for voice in range(12):
        f0 = rng.uniform(130, 320)
        rate = rng.uniform(4.2, 6.0)
        start = rng.uniform(0, .35)
        count = int(rng.integers(6, 12))
        for i in range(count):
            k = seconds(.11)
            t = times(k)
            saw = 2 * ((f0 * (1 - .1 * i / count) * t) % 1) - 1
            ha = band(saw + .3 * rng.standard_normal(k), 500, 1500) * envelope(k, .01, .05)
            place(out, ha * (1 - i / (count + 2)), start + i / rate)
    return speaker(out * adsr(n, .15, .9))


def crickets():
    n = seconds(3.2)
    out = np.zeros(n)
    for c in range(3):
        f = rng.uniform(3600, 4300)
        at = rng.uniform(0, .3)
        while at < 3.0:
            k = seconds(.16)
            t = times(k)
            chirp = np.sin(2 * np.pi * f * t) * (np.sin(2 * np.pi * 30 * t) > 0) * adsr(k, .01, .03)
            place(out, chirp * .3, at)
            at += rng.uniform(.4, .7)
    return speaker(out + band(rng.standard_normal(n), 300, 1200) * .02)


def drone():
    n = seconds(3.4)
    t = times(n)
    freq = 55 + 30 * (t / 3.4) ** 2
    phase = 2 * np.pi * np.cumsum(freq) / RATE
    out = (np.sin(phase) + .6 * np.sin(2 * phase) + .4 * np.sin(3.01 * phase) + .3 * np.sin(4.02 * phase)) * np.linspace(.2, 1, n)
    return speaker(out * adsr(n, .6, .3))


def stab():
    """Four strokes on high strings, a semitone apart, each a sharp bow scrape."""
    n = seconds(1.6)
    out = np.zeros(n)
    for i, f in enumerate((1318.5, 1396.9, 1318.5, 1396.9)):
        k = seconds(.3)
        t = times(k)
        saw = sum(np.sin(2 * np.pi * f * h * t * (1 + .003 * j)) / h for h in range(1, 6) for j in (-1, 1))
        bow = band(rng.standard_normal(k), 2000, 6000) * .3
        place(out, (saw * .4 + bow) * envelope(k, .004, .12), i * .34)
    return speaker(out)


def scream():
    n = seconds(1.9)
    t = times(n)
    freq = 820 + 520 * np.minimum(1, t / .25) - 160 * np.maximum(0, t - 1.2) + 30 * np.sin(2 * np.pi * 7 * t)
    phase = 2 * np.pi * np.cumsum(freq) / RATE
    saw = sum(np.sin(h * phase) / h for h in range(1, 8))
    voice = band(saw, 900, 3400) + band(rng.standard_normal(n), 2000, 5000) * .25
    return speaker(voice * adsr(n, .05, .5))


MAKERS = {'knock': knock, 'breaker': breaker, 'crash': crash, 'flash': flash, 'tape': tape,
          'film_organ': organ, 'film_trip': trip, 'film_splat': splat, 'film_laugh': laugh, 'film_crickets': crickets,
          'film_drone': drone, 'film_stab': stab, 'film_scream': scream}


def main():
    folder = ASSETS / 'sounds/pinehook'
    folder.mkdir(parents=True, exist_ok=True)
    for name, (subtitle, reach) in ROWS.items():
        target = folder / f'{name}.ogg'
        if not target.exists():
            soundfile.write(str(target), normalized(MAKERS[name]()).astype(np.float32), RATE, format='OGG', subtype='VORBIS')
        update(ASSETS / 'sounds.json', f'pinehook.{name}',
               {'sounds': [{'name': f'the_oldest_house:pinehook/{name}', 'attenuation_distance': reach}], 'subtitle': f'subtitles.the_oldest_house.pinehook.{name}'})
        update(ASSETS / 'lang/en_us.json', f'subtitles.the_oldest_house.pinehook.{name}', subtitle)


if __name__ == '__main__':
    main()

"""The camp's two games (0.4.829, docs/CAMP_GAMES_0_4_829.md): the ball on a paddle, on the table, in the net and on the floor, and a paddle put down;
a bow drawn and loosed, an arrow into the straw or into anything else, an end's arrows pulled; and a sheet taken off its nail.

Synthesized from oscillators and noise with Movie Night's building blocks; no recordings. Mono, so Minecraft places them where they are. The knocks
one hears most come in more than one take. Run from the repository root. An existing file is kept, so a committed sound only changes when it is
deleted first.
"""
import json
import sys
from pathlib import Path

# id: (subtitle, how far it carries, takes)
ROWS = {
    'table_tennis.hit': ('Paddle hits ball', 20, 3),
    'table_tennis.table': ('Ball bounces on table', 20, 3),
    'table_tennis.net': ('Ball hits net', 14, 1),
    'table_tennis.floor': ('Ball bounces on floor', 16, 2),
    'table_tennis.paddle': ('Paddle knocks on table', 14, 1),
    'archery.draw': ('Bow drawn', 10, 1),
    'archery.loose': ('Bow loosed', 24, 2),
    'archery.straw': ('Arrow hits straw', 28, 2),
    'archery.wide': ('Arrow goes wide', 28, 1),
    'archery.pull': ('Arrows pulled from straw', 16, 1),
    'camp_plan.taken': ('Sheet taken off its nail', 12, 1),
}
ASSET_ROOT = Path(__file__).resolve().parents[1] / 'src/main/resources/assets/the_oldest_house'


def files(name):
    folder, leaf = name.split('.'); takes = ROWS[name][2]
    return [f'{folder}/{leaf}' if takes == 1 else f'{folder}/{leaf}_{i + 1}' for i in range(takes)]


def entry(name):
    subtitle, reach, _ = ROWS[name]
    return {'sounds': [{'name': f'the_oldest_house:{f}', 'attenuation_distance': reach} for f in files(name)], 'subtitle': f'subtitles.the_oldest_house.{name}'}


def check():
    sounds = json.loads((ASSET_ROOT / 'sounds.json').read_text()); lang = json.loads((ASSET_ROOT / 'lang/en_us.json').read_text())
    for name, (subtitle, _, _) in ROWS.items():
        for f in files(name):
            path = ASSET_ROOT / f'sounds/{f}.ogg'; assert path.exists() and path.stat().st_size > 1000, path
        assert sounds[name] == entry(name), name
        assert lang[f'subtitles.the_oldest_house.{name}'] == subtitle, name
    print(f"Verified the camp's two games: {len(ROWS)} sounds, {sum(len(files(n)) for n in ROWS)} takes.")


if __name__ == '__main__' and '--check' in sys.argv:
    check(); sys.exit(0)

import numpy as np  # noqa: E402
import soundfile  # noqa: E402

from generate_movie_night_audio import ASSETS, RATE, seconds, times, band, envelope, normalized, update  # noqa: E402

rng = np.random.default_rng(829)


def noise(n):
    return rng.standard_normal(n)


def laid(out, sound, at):
    i = seconds(at); k = min(len(sound), len(out) - i)
    if k > 0:
        out[i:i + k] += sound[:k]


def knock(freq, low, length, tick=.5, under=.7, shell=1.62):
    """A hollow ball on something hard: its own ring, what it struck under it, and the tick of the shell."""
    n = seconds(length * 4); t = times(n)
    ring = np.sin(2 * np.pi * freq * t) * envelope(n, .0004, length * .42) + .45 * np.sin(2 * np.pi * freq * shell * t) * envelope(n, .0004, length * .25)
    return ring + under * np.sin(2 * np.pi * low * t) * envelope(n, .001, length * .7) + tick * band(noise(n), 2500, 9000) * envelope(n, .0003, .006)


def hit(take):
    """Pimpled rubber over ply: lower than the table, with a slap to it."""
    out = np.zeros(seconds(.22)); f = (760, 800, 725)[take]
    laid(out, knock(f, 265 + 12 * take, .05, tick=.35, under=.9, shell=1.48), .002)
    n = seconds(.03); laid(out, band(noise(n), 900, 3600) * envelope(n, .0006, .007) * .7, .002)
    return out


def table(take):
    out = np.zeros(seconds(.2)); laid(out, knock((1180, 1150, 1215)[take], (420, 405, 436)[take], .042), .002); return out


def floor(take):
    out = np.zeros(seconds(.22)); laid(out, knock((930, 905)[take], (172, 180)[take], .046, tick=.4, under=1), .002); return out


def net(_):
    """The cord gives; the ball drops dead."""
    out = np.zeros(seconds(.5)); n = seconds(.2)
    laid(out, band(noise(n), 250, 1500) * envelope(n, .004, .03), .003); laid(out, band(noise(n), 1500, 5000) * envelope(n, .002, .012) * .5, .003)
    for i, at in enumerate((.05, .085, .125, .175)):
        k = seconds(.05); laid(out, band(noise(k), 1800, 5200) * envelope(k, .002, .008) * (.22 - i * .045), at)
    laid(out, knock(1120, 400, .03) * .16, .3); laid(out, knock(1120, 400, .03) * .07, .37)
    return out


def paddle(_):
    out = np.zeros(seconds(.4))
    for at, f, loud in ((.004, 410, 1), (.075, 455, .45), (.115, 430, .2)):
        n = seconds(.12); t = times(n)
        wood = sum(np.sin(2 * np.pi * f * k * t) * envelope(n, .0006, .024 / k ** .6) / k for k in (1, 2.3, 3.9))
        laid(out, (wood + band(noise(n), 1500, 5500) * envelope(n, .0004, .005) * .6) * loud, at)
    return out


def draw(_):
    """The limbs take the strain: a slow creak that climbs, and the string going tight."""
    n = seconds(.95); t = times(n); out = np.zeros(n); at = .06
    while at < .86:
        k = seconds(.03); f = 210 + 170 * at; u = times(k)
        laid(out, (np.sin(2 * np.pi * f * u) + .6 * np.sin(2 * np.pi * f * 2.7 * u) + band(noise(k), 700, 3000) * .5) * envelope(k, .001, .006) * (.25 + .5 * at) * rng.uniform(.5, 1), at)
        at += rng.uniform(.018, .034) * (1.35 - .7 * at)
    pull = band(noise(n), 500, 2200) * np.sin(np.pi * np.minimum(1, t / .95)) ** 1.5 * .10
    hum = np.sin(2 * np.pi * np.cumsum(95 + 60 * t / .95) / RATE) * np.minimum(1, t / .4) * np.minimum(1, (.95 - t) / .12) * .06
    return out + pull + hum


def loose(take):
    """A slap of the string, the hum it leaves in the limbs, and the arrow's own breath going away."""
    n = seconds(.55); t = times(n); f = (148, 139)[take]
    string = sum(np.sin(2 * np.pi * f * k * (1 + .0006 * k * k) * t + k) * envelope(n, .0006, .11 / k ** .55) / k ** .8 for k in range(1, 9))
    slap = band(noise(n), 1200, 6500) * envelope(n, .0004, .009) * 1.5
    limbs = np.sin(2 * np.pi * 72 * t) * envelope(n, .002, .07) * .9
    breath = band(noise(n), 700, 3800) * np.minimum(1, t / .02) * np.exp(-t / .085) * .55
    return string * .5 + slap + limbs + breath


def straw(take):
    n = seconds(.45); t = times(n)
    thump = np.sin(2 * np.pi * np.cumsum(np.maximum(62, (128, 118)[take] - 420 * t)) / RATE) * envelope(n, .0012, .06) * 1.5
    crunch = band(noise(n), 500, 5200) * envelope(n, .0008, .035)
    out = thump + crunch
    for i in range(5):
        k = seconds(.03); laid(out, band(noise(k), 2500, 8000) * envelope(k, .001, .006) * rng.uniform(.08, .22), .05 + i * rng.uniform(.03, .05))
    return out


def wide(_):
    """Point first into turf or a board, and the shaft shaking itself still."""
    n = seconds(.6); t = times(n)
    thump = np.sin(2 * np.pi * np.cumsum(np.maximum(70, 170 - 600 * t)) / RATE) * envelope(n, .001, .045) * 1.3
    knock_ = band(noise(n), 700, 3500) * envelope(n, .0006, .016)
    shake = (np.sin(2 * np.pi * 96 * t) + .5 * np.sin(2 * np.pi * 192 * t) + .3 * band(noise(n), 300, 1600)) * (.5 + .5 * np.sin(2 * np.pi * 27 * t)) * np.minimum(1, t / .015) * np.exp(-t / .13) * .55
    return thump + knock_ + shake


def pull(_):
    out = np.zeros(seconds(1.0))
    for at, loud in ((.03, 1), (.33, .8), (.6, .9)):
        n = seconds(.24); t = times(n)
        slide = band(noise(n), 1400, 6500) * np.sin(np.pi * t / .24) ** 2 * (.6 + .4 * np.sin(2 * np.pi * 41 * t))
        laid(out, slide * loud * .8, at); k = seconds(.08); laid(out, band(noise(k), 300, 1500) * envelope(k, .001, .014) * loud, at + .2)
    return out


def taken(_):
    """The paper tears a little at the nail, and is shaken out flat."""
    out = np.zeros(seconds(.7)); at = .02
    while at < .16:
        k = seconds(.02); laid(out, band(noise(k), 2200, 9000) * envelope(k, .0005, .003) * rng.uniform(.4, 1), at); at += rng.uniform(.006, .014)
    for at, loud in ((.2, .7), (.34, 1), (.48, .5)):
        n = seconds(.13); t = times(n); laid(out, band(noise(n), 1100, 7000) * np.sin(np.pi * t / .13) ** 1.5 * (.55 + .45 * np.sin(2 * np.pi * 63 * t + at * 40)) * loud * .55, at)
    return out


MAKERS = {'table_tennis.hit': hit, 'table_tennis.table': table, 'table_tennis.net': net, 'table_tennis.floor': floor, 'table_tennis.paddle': paddle,
          'archery.draw': draw, 'archery.loose': loose, 'archery.straw': straw, 'archery.wide': wide, 'archery.pull': pull, 'camp_plan.taken': taken}


def main():
    for name, (subtitle, _, takes) in ROWS.items():
        for i, f in enumerate(files(name)):
            path = ASSETS / f'sounds/{f}.ogg'
            if not path.exists():
                path.parent.mkdir(parents=True, exist_ok=True)
                soundfile.write(str(path), normalized(MAKERS[name](i)).astype(np.float32), RATE, format='OGG', subtype='VORBIS')
        update(ASSETS / 'sounds.json', name, entry(name)); update(ASSETS / 'lang/en_us.json', f'subtitles.the_oldest_house.{name}', subtitle)
    check()


if __name__ == '__main__':
    main()

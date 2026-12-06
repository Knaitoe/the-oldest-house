"""Original sound for Further Down (0.4.782, docs/FURTHER_DOWN_0_4_782.md), the knock hall's flats answering a knock:
- the kid's knocks back, small and low on the door: three quick taps of a small fist;
- heavy footsteps crossing a room inside, toward the door;
- the other hit: one sharp, flat smack, and nothing after it;
- a small rubber ball rolling out under a door and across a carpet, slowing, stopping;
- a dog's claws scratching at the inside of a door, in three short bouts;
- water rising behind a door: a filling bath's rush and the deepening note of the water in it;
- a tap turned off: the squeak of its head and the rush cut short;
- a tap dripping once into standing water;
- a television clicking off: the hiss cut, a crackle of the screen as it dies.

0.4.783, the old woman's door (docs/FURTHER_DOWN_0_4_783.md):
- a door chain slid off its track and let drop: links rattling, the slide, a clink against the frame;
- a door slammed hard: the crack of the edge in the frame, a heavy thump, the frame rattling after it;
- the television door: a door creaking slowly open on dry hinges, and a television's static, a hiss with the screen's crackle in it;
- the silent door's ending: many hands knocking on one door, a few at first and then all of them, each keeping its own time.

No sound here is a voice. Synthesized from oscillators and noise with Movie Night's building blocks; no recordings. Run from the
repository root or tools/. Existing files are kept, so the committed sounds only change when they are deleted first.
"""
import json
import sys
from pathlib import Path

# The cues and their subtitles: the check below needs nothing but these and the files.
ROWS = {
    'small_knock': 'Small knocks, low on a door',
    'heavy_steps': 'Heavy footsteps',
    'hit': 'A sharp hit',
    'ball_roll': 'A small ball rolls',
    'scratch': 'Scratching at a door',
    'water_rise': 'Water rising behind a door',
    'tap_off': 'A tap is turned off',
    'drip': 'A tap drips',
    'tv_off': 'A television clicks off',
    'door_chain': 'A door chain comes off',
    'slam': 'A door slams',
    'door_creak': 'A door creaks open',
    'tv_static': 'Television static',
    'many_hands': 'Many hands knock on a door',
}
ASSET_ROOT = Path(__file__).resolve().parents[1] / 'src/main/resources/assets/the_oldest_house'


def entry(name):
    return {'subtitle': f'subtitles.the_oldest_house.house_read.{name}', 'sounds': [{'name': f'the_oldest_house:house_read/{name}', 'stream': False}]}


def check():
    sounds = json.loads((ASSET_ROOT / 'sounds.json').read_text())
    lang = json.loads((ASSET_ROOT / 'lang/en_us.json').read_text())
    for name, subtitle in ROWS.items():
        path = ASSET_ROOT / f'sounds/house_read/{name}.ogg'
        assert path.exists() and path.stat().st_size > 1000, path
        assert sounds[f'house_read.{name}'] == entry(name), name
        assert lang[f'subtitles.the_oldest_house.house_read.{name}'] == subtitle, name
    print(f'Verified Further Down\'s {len(ROWS)} original cues.')


if __name__ == '__main__' and '--check' in sys.argv:
    check()
    sys.exit(0)

import numpy as np  # noqa: E402
import soundfile  # noqa: E402

sys.path.insert(0, str(Path(__file__).resolve().parent))
from generate_movie_night_audio import ASSETS, RATE, seconds, times, band, envelope, adsr, place, normalized, update  # noqa: E402

rng = np.random.default_rng(782)


def small_knock():
    # A small fist on a panel door, low down: three quick, light taps, the wood ringing higher and thinner than a grown hand's knock.
    out = np.zeros(seconds(1.0))
    for i, at in enumerate((.05, .21, .36)):
        m = seconds(.1)
        body = sum(np.sin(2 * np.pi * f * times(m)) * w for f, w in ((260, 1), (420, .5), (700, .2))) * envelope(m, .001, .03)
        tap = band(rng.standard_normal(m), 1800, 5200) * envelope(m, .0004, .004) * .35
        place(out, (body + tap) * (.8 - .08 * i), at)
    return band(out, 150, 3500)


def heavy_steps():
    # A grown man's steps across a floor inside, coming nearer: five heavy heel strikes, the boards answering each, louder as they come.
    out = np.zeros(seconds(3.2))
    for i in range(5):
        m = seconds(.35)
        t = times(m)
        heel = (np.sin(2 * np.pi * 58 * t) + .6 * np.sin(2 * np.pi * 91 * t)) * envelope(m, .002, .07)
        board = band(rng.standard_normal(m), 90, 420) * envelope(m, .003, .05) * .6
        creak = np.sin(2 * np.pi * (310 + 40 * t) * t) * envelope(m, .03, .08) * (.12 if i % 2 else 0)
        place(out, (heel + board + creak) * (.45 + .14 * i), .1 + i * .58)
    return band(out, 35, 1200)


def hit():
    # One sharp, flat smack, close behind the door: a crack of skin on skin with a dull body under it, and nothing after.
    m = seconds(.4)
    t = times(m)
    crack = band(rng.standard_normal(m), 900, 4200) * envelope(m, .0003, .012)
    body = (np.sin(2 * np.pi * 140 * t) + band(rng.standard_normal(m), 120, 600) * .5) * envelope(m, .001, .03) * .55
    out = np.zeros(seconds(1.0))
    place(out, crack + body, .02)
    return band(out, 80, 6000)


def ball_roll():
    # A small rubber ball out under a door and across a carpet: a soft bump on the sill, a low rolling hush slowing to nothing.
    n = seconds(2.2)
    t = times(n)
    m = seconds(.1)
    out = np.zeros(n)
    place(out, np.sin(2 * np.pi * 180 * times(m)) * envelope(m, .001, .02) * .6, .03)
    speed = np.clip(1 - t / 2.0, 0, 1)
    roll = band(rng.standard_normal(n), 70, 380) * speed ** 1.5 * (.7 + .3 * np.sin(2 * np.pi * (3 + 6 * speed) * t)) * .5
    return band(out + roll * adsr(n, .05, .2), 50, 1500)


def scratch():
    # A dog's claws dragged down the inside of a door: three bouts of quick rasping strokes, as through wood.
    out = np.zeros(seconds(2.6))
    for bout, start in enumerate((.05, .95, 1.8)):
        for k in range(4):
            m = seconds(.12)
            stroke = band(rng.standard_normal(m), 900, 3000) * adsr(m, .01, .05) * (.7 + .3 * np.sin(2 * np.pi * 70 * times(m)))
            place(out, stroke * (.6 + .1 * bout), start + k * .15)
    return band(out, 300, 3200)


def water_rise():
    # A bath filling behind a door: the rush from the tap, and under it the water's note deepening as it rises.
    n = seconds(3.0)
    t = times(n)
    rush = band(rng.standard_normal(n), 300, 2400) * .35
    fill = np.sin(2 * np.pi * (420 - 120 * t / 3.0) * t) * (.5 + .5 * np.sin(2 * np.pi * 7 * t)) * .06
    gurgle = band(rng.standard_normal(n), 120, 500) * (.5 + .5 * np.sin(2 * np.pi * 1.3 * t)) * .25
    return band((rush + fill + gurgle) * adsr(n, .4, .6), 80, 2600)


def tap_off():
    # A tap turned off: the rush running, the metal head squeaking round, the rush narrowing to nothing.
    n = seconds(1.6)
    t = times(n)
    flow = band(rng.standard_normal(n), 300, 2400) * np.clip((1.1 - t) / .6, 0, 1) * .35
    m = seconds(.35)
    s = times(m)
    squeak = np.sin(2 * np.pi * (1300 + 500 * s / .35) * s) * adsr(m, .03, .08) * .18
    out = flow.copy()
    place(out, squeak, .45)
    return band(out, 120, 4000)


def drip():
    # One drop into standing water: the plink's quick upward bend and a small hollow note after it.
    m = seconds(.5)
    t = times(m)
    drop = np.sin(2 * np.pi * (900 + 1300 * np.minimum(t, .025) / .025) * t) * envelope(m, .001, .03)
    drop += np.sin(2 * np.pi * 210 * t) * envelope(m, .001, .06) * .25
    out = np.zeros(seconds(.8))
    place(out, drop, .02)
    return band(out, 100, 4000)


def tv_off():
    # A television switched off behind a door: a click, the hiss cut dead, and the screen's crackle as it dies down.
    out = np.zeros(seconds(1.2))
    m = seconds(.25)
    place(out, band(rng.standard_normal(m), 400, 1800) * np.clip(1 - times(m) / .05, 0, 1) * .35, 0)
    k = seconds(.03)
    place(out, band(rng.standard_normal(k), 1500, 5000) * envelope(k, .0003, .004) * .7, .05)
    for i in range(10):
        c = seconds(.015)
        place(out, band(rng.standard_normal(c), 2500, 7000) * envelope(c, .0003, .003) * (.4 - .035 * i), .1 + i * .07 + rng.uniform(0, .03))
    return band(out, 200, 8000)


def door_chain():
    # A chain slid along its track and let drop: a run of small metal links knocking, the knob grating along, then the free end swinging
    # against the frame twice.
    out = np.zeros(seconds(1.1))
    for i in range(9):
        m = seconds(.05)
        link = sum(np.sin(2 * np.pi * f * times(m)) * w for f, w in ((3150, 1), (4620, .6), (6900, .3))) * envelope(m, .0005, .012)
        place(out, link * (.35 + .05 * (i % 3)), .03 + i * .045 + rng.uniform(0, .01))
    n = seconds(.35)
    place(out, band(rng.standard_normal(n), 1800, 6000) * adsr(n, .02, .1) * .25, .05)
    for at, k in ((.62, 1), (.84, .6)):
        m = seconds(.2)
        clink = sum(np.sin(2 * np.pi * f * times(m)) * w for f, w in ((2380, 1), (3870, .7), (5210, .4))) * envelope(m, .0008, .06)
        place(out, clink * .8 * k, at)
    return band(out, 900, 9000)


def slam():
    # A door slammed hard in its frame: the crack of the edge, the heavy thump of it home, and the frame and its glass rattling after.
    out = np.zeros(seconds(1.2))
    m = seconds(.5)
    t = times(m)
    thump = (np.sin(2 * np.pi * 72 * t) + .7 * np.sin(2 * np.pi * 118 * t) + .3 * np.sin(2 * np.pi * 190 * t)) * envelope(m, .002, .09)
    crack = band(rng.standard_normal(m), 700, 4500) * envelope(m, .0004, .015)
    place(out, thump + crack * .9, .01)
    for i in range(6):
        k = seconds(.03)
        place(out, band(rng.standard_normal(k), 1500, 5000) * envelope(k, .0005, .01) * (.3 - .04 * i), .12 + i * .05 + rng.uniform(0, .015))
    return band(out, 40, 7000)


def door_creak():
    # A door swinging slowly open on dry hinges: a rasping groan that slides up and back down in pitch as it goes, catching twice.
    total = 1.6
    n = seconds(total)
    t = times(n)
    pitch = 260 + 140 * np.sin(np.pi * t / total) + 40 * np.sin(2 * np.pi * 1.3 * t)
    phase = 2 * np.pi * np.cumsum(pitch) / RATE
    rasp = sum(np.sign(np.sin(k * phase)) * w for k, w in ((1, 1), (2, .5), (3, .3)))
    stick = .6 + .4 * (np.sin(2 * np.pi * 31 * t) > -.2)
    for at in (.45, 1.05):
        i = int(at * RATE)
        stick[i:i + seconds(.06)] *= .15
    out = rasp * stick * adsr(n, .08, .25) * .4 + band(rng.standard_normal(n), 1200, 4000) * adsr(n, .05, .2) * .08
    return band(out, 180, 3600)


def tv_static():
    # A television on a channel with nothing on it, as heard across a small room: an even hiss, the screen's fine crackle in it, and
    # the low buzz of the set.
    n = seconds(2.4)
    t = times(n)
    hiss = band(rng.standard_normal(n), 2000, 9000) * .5
    crackle = np.zeros(n)
    for _ in range(70):
        m = seconds(.004)
        place(crackle, band(rng.standard_normal(m), 3000, 8000) * envelope(m, .0002, .0015) * rng.uniform(.3, .9), rng.uniform(0, 2.35))
    buzz = .08 * np.sign(np.sin(2 * np.pi * 60 * t)) * .5
    return (hiss + crackle + band(buzz, 50, 400)) * adsr(n, .02, .2)


def many_hands():
    # Many hands knocking on one door from the hall's side, as heard from just behind it: knuckles and fists of different weights, each
    # keeping its own time, a few at first and then all of them, the door thudding in its frame under them.
    out = np.zeros(seconds(3.6))
    for hand in range(9):
        weight, pitch, gap = rng.uniform(.5, 1), rng.uniform(.75, 1.3), rng.uniform(.16, .32)
        at = hand * .24 + rng.uniform(0, .1)
        while at < 3.3:
            m = seconds(.12)
            body = sum(np.sin(2 * np.pi * f * pitch * times(m)) * w for f, w in ((110, 1), (190, .7), (340, .35))) * envelope(m, .001, .045)
            tap = band(rng.standard_normal(m), 900, 4000) * envelope(m, .0005, .006) * .3
            place(out, (body + tap) * weight * rng.uniform(.7, 1), at)
            at += gap * rng.uniform(.8, 1.25)
    return band(out, 60, 3000) * adsr(len(out), .02, .25)


MAKERS = {'small_knock': small_knock, 'heavy_steps': heavy_steps, 'hit': hit, 'ball_roll': ball_roll, 'scratch': scratch,
          'water_rise': water_rise, 'tap_off': tap_off, 'drip': drip, 'tv_off': tv_off, 'door_chain': door_chain, 'slam': slam,
          'door_creak': door_creak, 'tv_static': tv_static, 'many_hands': many_hands}


def main():
    folder = ASSETS / 'sounds/house_read'
    folder.mkdir(parents=True, exist_ok=True)
    for name, subtitle in ROWS.items():
        target = folder / f'{name}.ogg'
        if not target.exists():
            soundfile.write(str(target), normalized(MAKERS[name]()).astype(np.float32), RATE, format='OGG', subtype='VORBIS')
        update(ASSETS / 'sounds.json', f'house_read.{name}', entry(name))
        update(ASSETS / 'lang/en_us.json', f'subtitles.the_oldest_house.house_read.{name}', subtitle)


if __name__ == '__main__':
    main()

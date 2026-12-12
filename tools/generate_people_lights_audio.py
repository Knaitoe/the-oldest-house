"""Original sounds for After the People Lights Have Gone Off (0.4.253): Kelly's chair rolling on each of the ground floor's surfaces (the
foyer's large tiles, the living room's boards, the kitchen's small tiles, the hall runner), and the quieter sound of someone pulling
themselves along a floor in the dark, breathing. 0.4.817 (the reader is Mark) adds the prologue's and the nights' cues: a drop falling
three storeys and its splash in sawdust, the squirrel's chatter, the lighter rattling in the bucket, drops into sawdust and a giggle
from above, the bedroom door's brass tongue, the car hitting the deer beyond the trees, and the deer.

Synthesized from oscillators and noise with Movie Night's building blocks; no recordings. Run from the repository root. Existing files
are kept, so the committed sounds only change when they are deleted first.
"""
import json
import sys
from pathlib import Path

# The cues, their subtitles and how far they carry. The chair is heard through the house; the pulling only close by.
ROWS = {
    'wheels_tile': ('Wheels roll on tile', 14),
    'wheels_wood': ('Wheels roll on boards', 14),
    'wheels_kitchen': ('Wheels roll on kitchen tile', 14),
    'wheels_runner': ('Wheels roll on a runner, softly', 8),
    'pulling': ('Someone pulls along the floor, breathing', 6),
    'straw_drop': ('A drop falls a long way', 10),
    'splash': ('Something small splashes into sawdust', 10),
    'squirrel': ('A squirrel chatters', 12),
    'bucket': ('A lighter rattles in a bucket', 8),
    'drops': ('Drops land in sawdust, one, then another', 10),
    'giggle': ('Someone giggles, up high', 10),
    'latch': ('A brass tongue snicks home', 6),
    'crash': ('Tires, metal, a long scrape, far off', 24),
    'deer': ('A deer screams', 24),
}
ASSET_ROOT = Path(__file__).resolve().parents[1] / 'src/main/resources/assets/the_oldest_house'


def check():
    sounds = json.loads((ASSET_ROOT / 'sounds.json').read_text())
    lang = json.loads((ASSET_ROOT / 'lang/en_us.json').read_text())
    for name, (subtitle, reach) in ROWS.items():
        path = ASSET_ROOT / f'sounds/people/{name}.ogg'
        assert path.exists() and path.stat().st_size > 1000, path
        assert sounds[f'people.{name}'] == {'sounds': [{'name': f'the_oldest_house:people/{name}', 'attenuation_distance': reach}], 'subtitle': f'subtitles.the_oldest_house.people.{name}'}, name
        assert lang[f'subtitles.the_oldest_house.people.{name}'] == subtitle, name
    print(f'Verified the house\'s {len(ROWS)} original cues.')


if __name__ == '__main__' and '--check' in sys.argv:
    check()
    sys.exit(0)

import numpy as np  # noqa: E402
import soundfile  # noqa: E402

from generate_movie_night_audio import ASSETS, RATE, seconds, times, band, envelope, adsr, place, normalized, update  # noqa: E402

rng = np.random.default_rng(253)
LENGTH = 1.6


def roll(low, high, grain, joints, joint_low, joint_high, rumble):
    """A chair's wheels over a floor: the tyres' hiss in the floor's own band, a low rumble, and a tick each time a wheel crosses a seam."""
    n = seconds(LENGTH)
    t = times(n)
    out = band(rng.standard_normal(n), low, high) * grain * (.85 + .15 * np.sin(2 * np.pi * 2.1 * t))
    out += np.sin(2 * np.pi * rumble * t) * .08 * (1 + .3 * np.sin(2 * np.pi * 1.4 * t))
    out += band(rng.standard_normal(n), 60, 260) * .2
    for at in joints:
        k = seconds(.05)
        place(out, band(rng.standard_normal(k), joint_low, joint_high) * envelope(k, .001, .012) * .5, at)
        place(out, band(rng.standard_normal(k), joint_low, joint_high) * envelope(k, .001, .012) * .35, at + .07)
    return out * adsr(n, .12, .3)


def wheels_tile():
    # Large tiles: a hard, bright hiss and a clack at each wide grout line.
    return roll(900, 4200, .3, (.25, .78, 1.3), 1500, 4000, 70)


def wheels_wood():
    # Boards: warmer and lower, a hollow knock each time a wheel crosses a board's end, the odd creak.
    out = roll(250, 1600, .32, (.18, .5, .83, 1.16), 300, 1100, 55)
    k = seconds(.3)
    tk = times(k)
    place(out, np.sin(2 * np.pi * (480 + 90 * np.sin(2 * np.pi * 3 * tk)) * tk) * adsr(k, .05, .15) * .12, .9)
    return out


def wheels_kitchen():
    # Small tiles: a quick patter of seams, closer together than the foyer's, and a little brighter.
    return roll(1200, 5000, .26, [.12 + i * .17 for i in range(8)], 2000, 5200, 75)


def wheels_runner():
    # The runner: the tyres nearly silent on the pile, a soft brush and a low pressure through the boards beneath.
    n = seconds(LENGTH)
    t = times(n)
    out = band(rng.standard_normal(n), 200, 900) * .22 * (.8 + .2 * np.sin(2 * np.pi * 1.7 * t))
    out += band(rng.standard_normal(n), 50, 180) * .18
    return out * adsr(n, .2, .4)


def pulling():
    # In the dark: a body drawn along a floor by its arms, a slide of cloth on boards, a breath in and out with each pull.
    out = np.zeros(seconds(3.2))
    for i, at in enumerate((.1, 1.15, 2.2)):
        k = seconds(.55)
        tk = times(k)
        slide = band(rng.standard_normal(k), 300, 2400) * adsr(k, .08, .25) * (.6 + .4 * np.sin(2 * np.pi * 1.6 * tk)) * .45
        place(out, slide, at)
        b = seconds(.45)
        breath = band(rng.standard_normal(b), 500, 2000) * adsr(b, .12, .25) * .28
        place(out, breath, at + .5)
        palm = seconds(.06)
        place(out, band(rng.standard_normal(palm), 200, 900) * envelope(palm, .001, .015) * .5, at - .02)
    return out


def tick(k, low, high, gain, decay=.012):
    return band(rng.standard_normal(seconds(k)), low, high) * envelope(seconds(k), .001, decay) * gain


def straw_drop():
    # One drop let go from a straw at the loft's edge: the straw's wet release, then nothing, then a faint tick far below.
    out = np.zeros(seconds(1.1))
    place(out, tick(.08, 1800, 6000, .5, .02), .02)
    n = seconds(.3)
    t = times(n)
    place(out, np.sin(2 * np.pi * (2400 - 1800 * t / .3) * t) * envelope(n, .005, .06) * .12, .08)
    place(out, tick(.05, 2500, 7000, .22, .01), .95)
    return out


def splash():
    # A drop into sawdust three storeys down: a soft slap, a short scatter of grains.
    out = np.zeros(seconds(.6))
    place(out, tick(.06, 400, 2400, .6, .02), .02)
    place(out, band(rng.standard_normal(seconds(.3)), 2000, 8000) * envelope(seconds(.3), .005, .07) * .3, .05)
    return out


def squirrel():
    # A squirrel's chatter: a fast run of harsh chips, each a short burst with a falling pitch, then a slower pair.
    out = np.zeros(seconds(1.6))
    at = .05
    for i in range(11):
        k = seconds(.05)
        tk = times(k)
        f = 2600 + 400 * np.sin(i) - 9000 * tk
        chip = np.sin(2 * np.pi * f * tk) * envelope(k, .002, .02) * .55
        chip += band(rng.standard_normal(k), 2000, 7000) * envelope(k, .001, .015) * .3
        place(out, chip, at)
        at += .07 if i < 8 else .22
    return out


def bucket():
    # The car's lighter against the inside of a cardboard bucket, once, when it is set down: a tap, a roll, a second tap.
    out = np.zeros(seconds(.8))
    place(out, tick(.06, 900, 3600, .55, .02), .02)
    k = seconds(.25)
    tk = times(k)
    place(out, band(rng.standard_normal(k), 600, 2600) * adsr(k, .03, .1) * (.6 + .4 * np.sin(2 * np.pi * 14 * tk)) * .3, .1)
    place(out, tick(.05, 1000, 3800, .4, .015), .4)
    place(out, band(rng.standard_normal(seconds(.2)), 150, 500) * envelope(seconds(.2), .003, .06) * .35, .02)
    return out


def drops():
    # Into sawdust in the dark foyer, one, then another: two soft slaps with a scatter of grains, the second a little later and lower.
    out = np.zeros(seconds(1.4))
    for at, low in ((.05, 500), (.85, 380)):
        place(out, tick(.06, low, low * 6, .55, .02), at)
        place(out, band(rng.standard_normal(seconds(.25)), 1800, 7000) * envelope(seconds(.25), .005, .06) * .25, at + .03)
    return out


def giggle():
    # Up high, a young woman's giggle: five short voiced puffs stepping up and back, breathy, with a sung tone under each.
    out = np.zeros(seconds(1.3))
    for i, (at, f) in enumerate(((.05, 520), (.2, 580), (.35, 640), (.52, 600), (.72, 540))):
        k = seconds(.13)
        tk = times(k)
        voiced = (np.sin(2 * np.pi * f * tk) + .5 * np.sin(2 * np.pi * 2 * f * tk) + .25 * np.sin(2 * np.pi * 3 * f * tk)) * envelope(k, .01, .05) * .22
        breath = band(rng.standard_normal(k), 1200, 4500) * envelope(k, .005, .05) * .22
        place(out, voiced + breath, at)
    return out


def latch():
    # The bedroom door's brass tongue going home: a short metal click, a hollow knock through the door, a faint ring.
    out = np.zeros(seconds(.5))
    place(out, tick(.04, 2500, 9000, .6, .01), .02)
    place(out, tick(.08, 150, 700, .5, .03), .03)
    k = seconds(.3)
    place(out, np.sin(2 * np.pi * 3100 * times(k)) * envelope(k, .001, .05) * .1, .03)
    return out


def crash():
    # From beyond the trees to the south: tires locking, the metal of a hood taking a deer, and a long scrape to a stop.
    out = np.zeros(seconds(2.8))
    k = seconds(.5)
    tk = times(k)
    place(out, band(rng.standard_normal(k), 800, 3200) * adsr(k, .05, .15) * (.7 + .3 * np.sin(2 * np.pi * 30 * tk)) * .35, 0)
    place(out, tick(.3, 100, 1800, .9, .08), .5)
    place(out, band(rng.standard_normal(seconds(.25)), 2000, 6000) * envelope(seconds(.25), .002, .06) * .4, .52)
    k = seconds(1.6)
    tk = times(k)
    place(out, band(rng.standard_normal(k), 300, 2400) * adsr(k, .05, .6) * (.6 + .4 * np.sin(2 * np.pi * 7 * tk)) * .3, .75)
    return band(out, 60, 2800)


def deer():
    # The deer: a hoarse scream, high and wavering, falling off at the end, far off.
    n = seconds(1.5)
    t = times(n)
    f = 1150 + 60 * np.sin(2 * np.pi * 9 * t) - 350 * np.maximum(0, t - .9)
    phase = 2 * np.pi * np.cumsum(f) / RATE
    out = (np.sin(phase) + .6 * np.sin(2 * phase) + .35 * np.sin(3 * phase)) * adsr(n, .08, .35) * .3
    out += band(rng.standard_normal(n), 900, 4000) * adsr(n, .08, .35) * .22
    return out


MAKERS = {'wheels_tile': wheels_tile, 'wheels_wood': wheels_wood, 'wheels_kitchen': wheels_kitchen, 'wheels_runner': wheels_runner, 'pulling': pulling,
          'straw_drop': straw_drop, 'splash': splash, 'squirrel': squirrel, 'bucket': bucket, 'drops': drops, 'giggle': giggle, 'latch': latch,
          'crash': crash, 'deer': deer}


def main():
    folder = ASSETS / 'sounds/people'
    folder.mkdir(parents=True, exist_ok=True)
    for name, (subtitle, reach) in ROWS.items():
        target = folder / f'{name}.ogg'
        if not target.exists():
            soundfile.write(str(target), normalized(MAKERS[name]()).astype(np.float32), RATE, format='OGG', subtype='VORBIS')
        update(ASSETS / 'sounds.json', f'people.{name}',
               {'sounds': [{'name': f'the_oldest_house:people/{name}', 'attenuation_distance': reach}], 'subtitle': f'subtitles.the_oldest_house.people.{name}'})
        update(ASSETS / 'lang/en_us.json', f'subtitles.the_oldest_house.people.{name}', subtitle)


if __name__ == '__main__':
    main()

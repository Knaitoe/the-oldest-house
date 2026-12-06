"""Original sounds for Until Evening (0.4.770, docs/UNTIL_EVENING_0_4_770.md):
- the night coach's engine pulling, and idling at a stop (loops);
- the wind driving snow at the coach and the terminal (a loop);
- the coach's door, a hiss of air and the fold of the leaf;
- the kiosk's register keyed and its drawer, and the kiosk's bell rung once;
- the terminal's lights humming (a loop);
- the bay doors rolling down, slat over slat, to the floor;
- 0.4.772: the loudspeaker's chime, and a voice through it, words lost in the horn (the caption carries them);
- 0.4.775: a snack machine taking coins and dropping what was chosen; coins into a pay phone; the line's static in four depths, each
  worse than the last; and blows, dull and close.
- 0.4.776: knuckles on the steel staff door, three raps; and the power going, a breaker's clunk and the lights' hum winding down.

Synthesized from oscillators and noise with Movie Night's building blocks; no recordings. The loops are made to wrap: every tone
has a whole number of cycles in the loop, every swell repeats a whole number of times, and their noise is shaped in one pass over
the whole loop, so the end runs into the start. Existing files are kept.
"""
import json
import sys
from pathlib import Path

ROWS = {
    'engine': ('Coach engine runs', 24),
    'idle': ('Coach engine idles', 20),
    'wind': ('Wind drives snow', 24),
    'coach_door': ('Coach door hisses', 16),
    'register': ('Register rings up', 12),
    'kiosk_bell': ('Bell rings', 16),
    'hum': ('Lights hum', 12),
    'bay_door': ('Bay doors roll down', 32),
    'chime': ('Loudspeaker chimes', 48),
    'speaker': ('A voice on the loudspeaker', 48),
    'vend': ('Machine drops a snack', 16),
    'coin': ('Coins drop', 8),
    'line_1': ('Phone line hisses', 6),
    'line_2': ('Phone line crackles', 6),
    'line_3': ('Phone line breaks up', 6),
    'line_4': ('Phone line roars', 6),
    'blow': ('Blows land', 16),
    'knock': ('Knocking on a steel door', 16),
    'power': ('The power goes out', 48),
}
LOOPS = {'engine': 4.0, 'idle': 3.0, 'wind': 6.0, 'hum': 4.0}
ASSET_ROOT = Path(__file__).resolve().parents[1] / 'src/main/resources/assets/the_oldest_house'


def entry(name, reach):
    return {'sounds': [{'name': f'the_oldest_house:lowry/{name}', 'attenuation_distance': reach}], 'subtitle': f'subtitles.the_oldest_house.lowry.{name}'}


def check():
    sounds = json.loads((ASSET_ROOT / 'sounds.json').read_text())
    lang = json.loads((ASSET_ROOT / 'lang/en_us.json').read_text())
    for name, (subtitle, reach) in ROWS.items():
        path = ASSET_ROOT / f'sounds/lowry/{name}.ogg'
        assert path.exists() and path.stat().st_size > 1000, path
        assert sounds[f'lowry.{name}'] == entry(name, reach), name
        assert lang[f'subtitles.the_oldest_house.lowry.{name}'] == subtitle, name
    print(f'Verified Until Evening\'s {len(ROWS)} original cues.')


if __name__ == '__main__' and '--check' in sys.argv:
    check()
    sys.exit(0)

import numpy as np  # noqa: E402
import soundfile  # noqa: E402
from generate_movie_night_audio import ASSETS, RATE, seconds, times, band, envelope, adsr, place, normalized, update  # noqa: E402

rng = np.random.default_rng(770)


def periodic_noise(n, low, high):
    """Noise shaped in one pass over the whole loop, so it wraps: a band from low to high Hz, unit loudness."""
    f = np.fft.rfftfreq(n, 1 / RATE)
    spectrum = np.fft.rfft(rng.standard_normal(n)) * (f / (f + low)) ** 2 / (1 + (f / high) ** 6)
    x = np.fft.irfft(spectrum, n=n)
    return x / max(np.std(x), 1e-8)


def cycles(t, length, hz):
    """A frequency moved to the nearest whole number of cycles in the loop."""
    return 2 * np.pi * round(hz * length) / length * t


def engine():
    length = LOOPS['engine']
    n = seconds(length)
    t = times(n)
    # A diesel at road speed: a low fundamental and its harmonics, the cylinders' beat on top, and road roar under the floor.
    fire = 0.75 + 0.25 * np.sin(cycles(t, length, 9.0)) ** 2
    rumble = sum(a * np.sin(cycles(t, length, 36 * k)) for k, a in ((1, 1.0), (2, 0.6), (3, 0.35), (4, 0.2), (6, 0.08)))
    roar = periodic_noise(n, 60, 420) * 0.35 + periodic_noise(n, 400, 1600) * 0.06
    return np.tanh((rumble * fire * 0.5 + roar) * 1.4)


def idle():
    length = LOOPS['idle']
    n = seconds(length)
    t = times(n)
    # Lower and rougher: the beat uneven, the body shaking, nothing of the road.
    beat = 0.6 + 0.25 * np.sin(cycles(t, length, 6.0)) + 0.15 * np.sin(cycles(t, length, 4.0) + 1.3)
    body = sum(a * np.sin(cycles(t, length, 24 * k)) for k, a in ((1, 1.0), (2, 0.7), (3, 0.45), (5, 0.15)))
    rattle = periodic_noise(n, 90, 700) * 0.18 * (0.5 + 0.5 * np.sin(cycles(t, length, 12.0)) ** 8)
    return np.tanh((body * beat * 0.55 + rattle) * 1.6)


def wind():
    length = LOOPS['wind']
    n = seconds(length)
    t = times(n)
    # Gusts that swell and drop, snow hissing on the glass, and a thin whistle through a seal at the top of each gust.
    gust = 0.55 + 0.25 * np.sin(cycles(t, length, 1 / 6)) + 0.12 * np.sin(cycles(t, length, 2 / 6) + 0.7) + 0.08 * np.sin(cycles(t, length, 3 / 6) + 2.1)
    body = periodic_noise(n, 180, 1500)
    hiss = periodic_noise(n, 2500, 7000) * 0.25
    whistle = periodic_noise(n, 820, 980) * 0.3 * np.clip(gust - 0.7, 0, 1) * 3
    return (body * gust + hiss * gust ** 2 + whistle) * 0.5


def hum():
    length = LOOPS['hum']
    n = seconds(length)
    t = times(n)
    # Mains hum from the tubes' ballasts, with the buzz of their harmonics and a faint flutter.
    tone = sum(a * np.sin(cycles(t, length, 60 * k)) for k, a in ((1, 0.5), (2, 1.0), (3, 0.3), (4, 0.25), (6, 0.12), (8, 0.08), (12, 0.04)))
    flutter = 1 + 0.04 * np.sin(cycles(t, length, 0.5)) + 0.02 * np.sin(cycles(t, length, 1.75))
    return tone * flutter + periodic_noise(n, 2000, 6000) * 0.02


def coach_door():
    n = seconds(1.2)
    out = np.zeros(n)
    # The air let go, then the leaf folding back and stopping.
    k = seconds(0.55)
    place(out, band(rng.standard_normal(k), 1800, 9000) * adsr(k, 0.01, 0.35) * 0.7, 0.0)
    k = seconds(0.35)
    t = times(k)
    place(out, band(rng.standard_normal(k), 200, 1600) * envelope(k, 0.02, 0.12) * 0.35, 0.45)
    k = seconds(0.2)
    t = times(k)
    clunk = (band(rng.standard_normal(k), 60, 500) + np.sin(2 * np.pi * 95 * t) * 0.8) * envelope(k, 0.001, 0.05)
    place(out, clunk * 0.9, 0.82)
    return out


def register():
    n = seconds(1.0)
    out = np.zeros(n)
    # Three keys, the drawer running out on its rollers, and the bell in the till.
    for at in (0.0, 0.11, 0.21):
        k = seconds(0.05)
        place(out, band(rng.standard_normal(k), 1200, 6000) * envelope(k, 0.0005, 0.008) * 0.6, at)
    k = seconds(0.32)
    t = times(k)
    rollers = band(rng.standard_normal(k), 300, 2200) * (0.6 + 0.4 * np.sin(2 * np.pi * 40 * t)) * adsr(k, 0.02, 0.08) * 0.45
    place(out, rollers, 0.34)
    k = seconds(0.1)
    place(out, band(rng.standard_normal(k), 80, 700) * envelope(k, 0.001, 0.03) * 0.7, 0.64)
    k = seconds(0.5)
    t = times(k)
    ding = sum(a * np.sin(2 * np.pi * f * t) for f, a in ((1760, 1.0), (3520, 0.3), (4840, 0.15))) * envelope(k, 0.001, 0.18) * 0.35
    place(out, ding, 0.38)
    return out


def kiosk_bell():
    n = seconds(1.6)
    out = np.zeros(n)
    # A counter bell struck once: a bright tap and its uneven partials dying away.
    k = seconds(1.5)
    t = times(k)
    ring = sum(a * np.sin(2 * np.pi * f * t) * np.exp(-t / d) for f, a, d in ((2480, 1.0, 0.55), (5960, 0.45, 0.25), (8170, 0.2, 0.12), (2493, 0.6, 0.6)))
    k2 = seconds(0.02)
    place(out, band(rng.standard_normal(k2), 3000, 10000) * envelope(k2, 0.0002, 0.004) * 0.5, 0.0)
    place(out, ring * 0.5, 0.0)
    return out


def bay_door():
    n = seconds(2.8)
    out = np.zeros(n)
    # Slat over slat as the door unrolls, quicker as it goes, a low drum of the steel, and the bottom rail hitting the floor.
    at = 0.0
    while at < 2.2:
        k = seconds(0.06)
        t = times(k)
        clank = band(rng.standard_normal(k), 400, 4200) * envelope(k, 0.0005, 0.015) + np.sin(2 * np.pi * (700 + 300 * rng.random()) * t) * envelope(k, 0.0005, 0.02) * 0.3
        place(out, clank * (0.35 + 0.25 * rng.random()), at)
        at += 0.075 - 0.025 * at / 2.2 + 0.01 * rng.random()
    k = seconds(2.3)
    t = times(k)
    drum = band(rng.standard_normal(k), 50, 300) * adsr(k, 0.2, 0.3) * (0.7 + 0.3 * np.sin(2 * np.pi * 7 * t)) * 0.4
    place(out, drum, 0.0)
    k = seconds(0.5)
    t = times(k)
    thud = (band(rng.standard_normal(k), 40, 400) + np.sin(2 * np.pi * 62 * t)) * envelope(k, 0.001, 0.12)
    place(out, thud * 0.9, 2.25)
    return out


def chime():
    n = seconds(2.6)
    out = np.zeros(n)
    # Two struck tones through a ceiling horn, high then low, each with a little of its octave and twelfth.
    for at, f in ((0.0, 784.0), (0.55, 622.0)):
        k = seconds(1.9)
        t = times(k)
        tone = sum(a * np.sin(2 * np.pi * f * m * t) * np.exp(-t / d) for m, a, d in ((1, 1.0, 0.9), (2, 0.3, 0.4), (3, 0.12, 0.25)))
        place(out, tone * 0.5, at)
    return band(out, 300, 4000)


def speaker():
    n = seconds(7.0)
    out = np.zeros(n)
    # A voice through the horn: a buzz with a falling pitch, shaped syllable by syllable by moving resonances, words parted by gaps,
    # a hiss now and then for a consonant; then the horn's narrow band and its soft clipping.
    at = 0.25
    while at < 6.5:
        for _ in range(int(rng.integers(1, 4))):
            d = 0.08 + 0.14 * rng.random()
            k = seconds(d)
            t = times(k)
            f0 = 150 - 30 * at / 6.5 + 12 * rng.standard_normal()
            buzz = sum(np.sin(2 * np.pi * f0 * h * t) / h for h in range(1, int(3400 / f0)))
            spectrum = np.fft.rfft(buzz)
            f = np.fft.rfftfreq(k, 1 / RATE)
            f1, f2 = 300 + 500 * rng.random(), 900 + 1300 * rng.random()
            shape = np.exp(-((f - f1) / 120) ** 2) + 0.7 * np.exp(-((f - f2) / 180) ** 2) + 0.25 * np.exp(-((f - 2600) / 300) ** 2)
            syllable = np.fft.irfft(spectrum * shape, n=k) * adsr(k, 0.015, 0.04)
            place(out, syllable / max(np.max(np.abs(syllable)), 1e-6) * (0.6 + 0.4 * rng.random()), at)
            if rng.random() < 0.35:
                h = seconds(0.05)
                place(out, band(rng.standard_normal(h), 2500, 6000) * envelope(h, 0.004, 0.02) * 0.25, at + d)
            at += d + 0.02
        at += 0.12 + 0.2 * rng.random()
    out = band(out, 300, 3400)
    out = np.tanh(2.5 * out / max(np.max(np.abs(out)), 1e-6)) / np.tanh(2.5)
    return out + band(rng.standard_normal(n), 1000, 6000) * 0.01


def coins(out, start, count):
    # Coins down a chute: each a bright clink with its own ring, a little quicker each time, the last one landing in the box.
    at = start
    for i in range(count):
        k = seconds(0.18)
        t = times(k)
        f = 3200 + 900 * rng.random()
        clink = sum(a * np.sin(2 * np.pi * f * m * t) * np.exp(-t / d) for m, a, d in ((1, 1.0, 0.05), (1.47, 0.5, 0.03), (2.3, 0.3, 0.02)))
        k2 = seconds(0.01)
        place(out, band(rng.standard_normal(k2), 2500, 9000) * envelope(k2, 0.0002, 0.003) * 0.4, at)
        place(out, clink * 0.35, at)
        at += 0.16 - 0.02 * i + 0.03 * rng.random()
    return at


def vend():
    n = seconds(1.8)
    out = np.zeros(n)
    # Two coins in, the motor turning the coil, and what was chosen dropping into the tray.
    at = coins(out, 0.0, 2)
    k = seconds(0.7)
    t = times(k)
    motor = (np.sin(2 * np.pi * 110 * t) * 0.6 + band(rng.standard_normal(k), 200, 1200) * 0.4) * adsr(k, 0.05, 0.1) * (0.8 + 0.2 * np.sin(2 * np.pi * 9 * t))
    place(out, motor * 0.35, at + 0.1)
    k = seconds(0.3)
    t = times(k)
    thunk = (band(rng.standard_normal(k), 60, 600) + np.sin(2 * np.pi * 80 * t) * 0.7) * envelope(k, 0.001, 0.06)
    place(out, thunk * 0.9, at + 0.9)
    return out


def coin():
    n = seconds(1.0)
    out = np.zeros(n)
    coins(out, 0.0, 3)
    return out


def line(depth):
    def make():
        n = seconds(5.0)
        t = times(n)
        # The line: a hiss that grows with the depth, crackle that comes in bursts, and from the third depth the line dropping out
        # and coming back, a roar over all of it at the last.
        hiss = band(rng.standard_normal(n), 400, 3400) * (0.08 + 0.1 * depth)
        crackle = np.zeros(n)
        for _ in range(int(20 * depth)):
            k = seconds(0.004 + 0.01 * rng.random())
            place(crackle, band(rng.standard_normal(k), 1000, 6000) * envelope(k, 0.0003, 0.003) * (0.3 + 0.4 * rng.random()), rng.random() * 4.9)
        out = hiss + crackle * (0.4 + 0.2 * depth)
        if depth >= 3:
            gate = (np.sin(2 * np.pi * (0.6 + 0.3 * depth) * t + rng.random() * 6) > -0.3 + 0.2 * (depth - 3)).astype(float)
            out = out * (0.25 + 0.75 * band(gate, 0.1, 30))
        if depth >= 4:
            out = out + band(rng.standard_normal(n), 80, 900) * 0.35
        return out * adsr(n, 0.05, 0.3)
    return make


def blow():
    n = seconds(0.5)
    out = np.zeros(n)
    # A fist landing: a slap on cloth, a dull thump under it, and a short breath of air.
    k = seconds(0.05)
    place(out, band(rng.standard_normal(k), 800, 5000) * envelope(k, 0.0005, 0.012) * 0.6, 0.0)
    k = seconds(0.3)
    t = times(k)
    thump = (band(rng.standard_normal(k), 40, 300) + np.sin(2 * np.pi * (70 + 20 * rng.random()) * t) * 0.9) * envelope(k, 0.002, 0.07)
    place(out, thump, 0.005)
    k = seconds(0.15)
    place(out, band(rng.standard_normal(k), 300, 1500) * adsr(k, 0.02, 0.08) * 0.15, 0.08)
    return out


def knock():
    n = seconds(1.1)
    out = np.zeros(n)
    # Three raps of a knuckle on a steel door: a bright tick, the panel's dull ring under it.
    for at in (0.0, 0.3, 0.6):
        k = seconds(0.04)
        place(out, band(rng.standard_normal(k), 1200, 6000) * envelope(k, 0.0005, 0.008) * 0.5, at)
        k = seconds(0.4)
        t = times(k)
        ring = (np.sin(2 * np.pi * 310 * t) * 0.6 + np.sin(2 * np.pi * 523 * t) * 0.3 + np.sin(2 * np.pi * 871 * t) * 0.15) * envelope(k, 0.001, 0.08)
        thump = band(rng.standard_normal(k), 60, 400) * envelope(k, 0.001, 0.03) * 0.8
        place(out, ring * 0.7 + thump, at + 0.002)
    return out


def power():
    n = seconds(3.0)
    out = np.zeros(n)
    # The breakers going: a heavy clunk, and the lights' hum falling in pitch and dying away.
    k = seconds(0.25)
    t = times(k)
    clunk = (band(rng.standard_normal(k), 50, 600) + np.sin(2 * np.pi * 55 * t) * 0.8) * envelope(k, 0.001, 0.05)
    place(out, clunk, 0.0)
    k = seconds(2.6)
    t = times(k)
    phase = 2 * np.pi * np.cumsum(120 * np.exp(-t / 0.9)) / RATE
    hum = (np.sin(phase) + 0.4 * np.sin(2 * phase) + 0.2 * np.sin(3 * phase)) * np.exp(-t / 0.7) * 0.5
    place(out, hum, 0.03)
    return out


MAKERS = {'engine': engine, 'idle': idle, 'wind': wind, 'coach_door': coach_door, 'register': register, 'kiosk_bell': kiosk_bell, 'hum': hum, 'bay_door': bay_door, 'chime': chime, 'speaker': speaker,
          'vend': vend, 'coin': coin, 'line_1': line(1), 'line_2': line(2), 'line_3': line(3), 'line_4': line(4), 'blow': blow,
          'knock': knock, 'power': power}


def main():
    folder = ASSETS / 'sounds/lowry'
    folder.mkdir(parents=True, exist_ok=True)
    for name, (subtitle, reach) in ROWS.items():
        target = folder / f'{name}.ogg'
        if not target.exists():
            soundfile.write(str(target), normalized(MAKERS[name]()).astype(np.float32), RATE, format='OGG', subtype='VORBIS')
        update(ASSETS / 'sounds.json', f'lowry.{name}', entry(name, reach))
        update(ASSETS / 'lang/en_us.json', f'subtitles.the_oldest_house.lowry.{name}', subtitle)


if __name__ == '__main__':
    main()

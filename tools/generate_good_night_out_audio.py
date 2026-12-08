"""Original sound for A Good Night Out (0.4.810, docs/GOOD_NIGHT_OUT_0_4_810.md), from the owner's design document of December 7:
"a single recognizable human-to-animal vocal arc, breath, shoe tear, bone/fabric pressure, mouth distortion, impact, whimper, distant
woodland retreat. No stock howl as sole transformation."

- the dining room's music: a thirty-two-second party tune that loops (each speaker plays its own copy, all in step, so a smashed one
  goes quiet by itself), at a hundred and twenty beats to the minute, a kick on every beat, a jumping bass, an electric piano, horns
  and a tune over them;
- its heavier turn, after the change: the same tempo, a distorted bass pounding sixteenths, a low organ in a minor key, the kick on
  every beat;
- Daniel's laugh, a man's, loud and happy; the change, one arc from a man's groan through a crack and a tearing of cloth to a growl;
  the beast's breath, its snarl, its roar and its whimper;
- a table or a partition smashed; a speaker smashed, its last squeal and crackle; branches breaking in the woods, going away; the
  bartender counting coins out of the till.

Synthesized with Movie Night's building blocks; no recordings. The two music loops wrap: each is built over exactly its phrase and every
note has died away (or is carried round) by the end. Existing files are kept.
"""
import json
import sys
from pathlib import Path

ROWS = {
    'hall': ('Dance music plays', 32),
    'pressure': ('Heavy music pounds', 32),
    'laugh': ('A man laughs', 16),
    'change': ('A man groans, and it becomes a growl', 24),
    'breath': ('Something breathes heavily', 16),
    'snarl': ('Something snarls', 20),
    'roar': ('Something roars', 48),
    'whimper': ('Something whimpers', 16),
    'smash': ('Furniture smashes', 24),
    'speaker': ('A speaker squeals and dies', 24),
    'woods': ('Branches break in the woods, going away', 48),
    'till': ('Coins are counted', 12),
}
PHRASE = 8.0
# The music once more for each of the club's four speakers (GoodNightRegistry.music), pointing at the same recording.
SPEAKERS = 4
ASSET_ROOT = Path(__file__).resolve().parents[1] / 'src/main/resources/assets/the_oldest_house'


def entry(name, reach):
    return {'sounds': [{'name': f'the_oldest_house:good_night/{name}', 'attenuation_distance': reach}],
            'subtitle': f'subtitles.the_oldest_house.good_night.{name}'}


def check():
    sounds = json.loads((ASSET_ROOT / 'sounds.json').read_text())
    lang = json.loads((ASSET_ROOT / 'lang/en_us.json').read_text())
    for name, (subtitle, reach) in ROWS.items():
        path = ASSET_ROOT / f'sounds/good_night/{name}.ogg'
        assert path.exists() and path.stat().st_size > 1000, path
        assert sounds[f'good_night.{name}'] == entry(name, reach), name
        assert lang[f'subtitles.the_oldest_house.good_night.{name}'] == subtitle, name
    for name in ('hall', 'pressure'):
        for k in range(SPEAKERS):
            assert sounds[f'good_night.{name}_{k}'] == entry(name, ROWS[name][1]), f'{name}_{k}'
    print(f'Verified A Good Night Out\'s {len(ROWS)} original cues.')


if __name__ == '__main__' and '--check' in sys.argv:
    check()
    sys.exit(0)

import numpy as np  # noqa: E402
import soundfile  # noqa: E402
from generate_movie_night_audio import ASSETS, RATE, seconds, times, band, envelope, normalized, update, note  # noqa: E402

rng = np.random.default_rng(810)
BEAT = 60 / 120


def noise(n):
    return rng.standard_normal(n)


def wrap_place(out, sound, at):
    """A sound set into a loop at a time; whatever runs past the end comes round to the start."""
    start = seconds(at) % len(out)
    for k in range(len(sound)):
        out[(start + k) % len(out)] += sound[k]


def kick(length=.32, low=48):
    n = seconds(length); t = times(n)
    f = low + 90 * np.exp(-t / .03)
    return np.sin(2 * np.pi * np.cumsum(f) / RATE) * envelope(n, .002, .09)


def brush(length=.18):
    n = seconds(length)
    return band(noise(n), 2500, 9000) * envelope(n, .004, .06) * .5


def snare(length=.22):
    n = seconds(length); t = times(n)
    return (band(noise(n), 1200, 7000) * .7 + np.sin(2 * np.pi * 190 * t) * .4) * envelope(n, .002, .07)


def organ(freqs, length, bright=1.0):
    n = seconds(length); t = times(n)
    x = sum(np.sin(2 * np.pi * f * t) + .5 * bright * np.sin(4 * np.pi * f * t) + .25 * bright * np.sin(6 * np.pi * f * t) for f in freqs)
    vib = 1 + .03 * np.sin(2 * np.pi * 6.2 * t)
    return x * vib * np.minimum(1, t / .02) * np.minimum(1, (length - t) / .05) / len(freqs)


def pluck_bass(freq, length):
    n = seconds(length); t = times(n)
    x = np.sin(2 * np.pi * freq * t) + .35 * np.sin(4 * np.pi * freq * t)
    return x * envelope(n, .005, .25) * np.minimum(1, (length - t) / .03)


HALL_PHRASE = 32.0
CHORDS = {'Fmaj7': ('F3', 'A3', 'C4', 'E4'), 'Dm7': ('D3', 'F3', 'A3', 'C4'), 'Gm7': ('G3', 'A#3', 'D4', 'F4'), 'C7': ('C3', 'E3', 'G3', 'A#3'),
          'A#maj7': ('A#2', 'D3', 'F3', 'A3'), 'Am7': ('A2', 'C3', 'E3', 'G3'), 'C7sus': ('C3', 'F3', 'G3', 'A#3'), 'D7': ('D3', 'F#3', 'A3', 'C4')}
# Sixteen bars: the verse twice (F, D minor, G minor, C), a lift (B flat, A minor, G minor, C), the verse's turn with a drum fill back
# to the top.
SONG = ['Fmaj7', 'Dm7', 'Gm7', 'C7'] * 2 + ['A#maj7', 'Am7', 'Gm7', 'C7sus'] + ['Fmaj7', 'D7', 'Gm7', 'C7']
HOOK = [('C5', 0, .5), ('D5', .5, .5), ('F5', 1, 1), ('E5', 2, .5), ('D5', 2.5, .5), ('C5', 3, 1), ('A4', 4, .5), ('C5', 4.5, .5), ('D5', 5, 1.5),
        ('C5', 6.5, .5), ('A4', 7, 1), ('A#4', 8, .5), ('D5', 8.5, .5), ('G5', 9, 1), ('F5', 10, .5), ('E5', 10.5, .5), ('D5', 11, .5),
        ('C5', 11.5, .5), ('E5', 12, 1), ('G5', 13, 1), ('A#5', 14, 1), ('A5', 15, 1)]
LIFT = [('D5', 0, 2), ('F5', 2, 2), ('E5', 4, 2), ('C5', 6, 2), ('D5', 8, 1), ('F5', 9, 1), ('A5', 10, 2), ('G5', 12, 3), ('E5', 15, 1)]
TURN = HOOK[:11] + [('A#4', 8, .5), ('D5', 8.5, .5), ('G5', 9, 1), ('F5', 10, .5), ('E5', 10.5, .5), ('C5', 11, 1), ('F5', 12, 2.5)]


def epiano(freqs, length):
    """An electric piano: a bell struck over a sine, the bell dying fast."""
    n = seconds(length); t = times(n); x = np.zeros(n)
    for f in freqs:
        x += np.sin(2 * np.pi * f * t + 1.6 * np.exp(-t / .12) * np.sin(2 * np.pi * f * 2 * t))
    return x * envelope(n, .003, .45) * np.minimum(1, (length - t) / .03) / len(freqs)


def brass(freqs, length):
    """A horn section's stab: bright saws, a little apart, the brightness opening and closing."""
    n = seconds(length); t = times(n); x = np.zeros(n)
    for f in freqs:
        for d in (.997, 1.003):
            x += 2 * ((f * d * t) % 1) - 1
    x = band(x / (2 * len(freqs)), None, 2600)
    return x * np.minimum(1, t / .015) * np.minimum(1, (length - t) / .04) * (.75 + .25 * np.exp(-t / .08))


def strings(freqs, length):
    n = seconds(length); t = times(n); x = np.zeros(n)
    for f in freqs:
        for d in (.994, 1.0, 1.006):
            x += 2 * ((f * 2 * d * t + d) % 1) - 1
    return band(x / (3 * len(freqs)), 200, 3000) * np.minimum(1, t / .35) * np.minimum(1, (length - t) / .3)


def lead(freq, length):
    """The tune: a reedy square with a singer's vibrato coming in late."""
    n = seconds(length); t = times(n)
    vib = 1 + .006 * np.sin(2 * np.pi * 5.5 * t) * np.minimum(1, t / .25)
    phase = np.cumsum(freq * vib) / RATE
    x = np.sign(np.sin(2 * np.pi * phase)) * .6 + np.sin(4 * np.pi * phase) * .3
    return band(x, None, 3800) * np.minimum(1, t / .01) * np.minimum(1, (length - t) / .04) * (.8 + .2 * np.exp(-t / .1))


def disco_bass(freq, length):
    n = seconds(length); t = times(n)
    x = 2 * ((freq * t) % 1) - 1
    return band(x, None, 900) * envelope(n, .004, .18) * np.minimum(1, (length - t) / .02)


def hat(length=.05, open_=False):
    n = seconds(length)
    return band(noise(n), 7000, None) * envelope(n, .001, .1 if open_ else .012)


def clap():
    n = seconds(.2); x = np.zeros(n); t = times(n)
    for k, at in enumerate((0, .011, .022)):
        m = seconds(.15); b = band(noise(m), 900, 6000) * envelope(m, .001, .03 if k < 2 else .07); s0 = seconds(at)
        x[s0:s0 + m] += b[:n - s0]
    return x


def hall():
    """The dining room's dance music before the change (the owner, December 8: "something that's a little more exciting than what's
    currently there", "nothing as severe as what comes after the transformation"): a Friday-night party tune at the same hundred and
    twenty, thirty-two seconds before it comes round. A four-on-the-floor kick, claps on two and four, the hats ticking and opening;
    a bass jumping its octaves; an electric piano pushing the off-beats; horns stabbing into each bar; a tune on top that comes in on
    the verse's second time, strings under the lift, and a drum fill that throws it back to the top. Major, bright, and danceable."""
    n = seconds(HALL_PHRASE); out = np.zeros(n)
    for bar, name in enumerate(SONG):
        chord = [note(c) for c in CHORDS[name]]; root = chord[0]; at0 = bar * 4 * BEAT
        lift = 8 <= bar < 12
        for e in range(8):
            at = at0 + e * BEAT / 2
            f = root / 2 * (2 if e % 2 else 1)
            if e == 7 and bar % 4 == 3: f = root / 2 * 1.5
            wrap_place(out, disco_bass(f, BEAT * .45) * .55, at)
            wrap_place(out, hat(.05, open_=e % 2 == 1) * (.22 if e % 2 else .12), at)
            wrap_place(out, hat(.03) * .07, at + BEAT / 4)
        for beat in range(4):
            at = at0 + beat * BEAT
            fill = bar == 15 and beat >= 2
            wrap_place(out, kick(.3, 50) * .9, at)
            if beat % 2 == 1 and not fill: wrap_place(out, clap() * .5, at)
            if fill:
                for s in range(4): wrap_place(out, snare(.12) * (.25 + .08 * s + (beat - 2) * .15), at + s * BEAT / 4)
        for off in (0, 1.5, 2.5, 3.5):
            wrap_place(out, epiano([c * 2 for c in chord], BEAT * (.9 if off == 0 else .4)) * .2, at0 + off * BEAT)
        if not lift:
            wrap_place(out, brass([c * 2 for c in chord[1:]], BEAT * .22) * .16, at0 - BEAT * .5)
            wrap_place(out, brass([c * 2 for c in chord[1:]], BEAT * .3) * .2, at0)
        else:
            wrap_place(out, strings(chord[1:], 4 * BEAT) * .14, at0)
    # The crash at the top, out of the fill.
    m = seconds(1.6); wrap_place(out, band(noise(m), 4000, None) * envelope(m, .002, .5) * .2, 0)
    for start, tune in ((4, HOOK), (8, LIFT), (12, TURN)):
        for name, beat, length in tune:
            wrap_place(out, lead(note(name), length * BEAT * .92) * (.17 if tune is LIFT else .15), (start * 4 + beat) * BEAT)
    return band(out, 40, 12000)


def drive(x, amount):
    return np.tanh(x * amount) / np.tanh(amount)


def pressure():
    n = seconds(PHRASE); out = np.zeros(n)
    roots = ('E2', 'E2', 'C2', 'D2')
    for bar, root in enumerate(roots):
        f = note(root)
        for s in range(16):
            at = bar * 4 * BEAT + s * BEAT / 4
            m = seconds(BEAT / 4 * .92); t = times(m)
            saw = 2 * ((f * t) % 1) - 1
            wrap_place(out, drive(saw * envelope(m, .002, .2), 4) * (.42 if s % 4 else .5), at)
            if s % 4 == 0:
                wrap_place(out, kick(.36, 42) * 1.0, at)
            if s % 8 == 4:
                wrap_place(out, drive(snare(.3), 2) * .5, at)
            wrap_place(out, band(noise(seconds(.05)), 6000, 12000) * envelope(seconds(.05), .001, .02) * .25, at)
        wrap_place(out, organ([f * 2, f * 2 * 1.189, f * 3], 4 * BEAT * .97, .3) * .22, bar * 4 * BEAT)
    return drive(band(out, 35, 7000), 1.6)


def voice(f0, n, formants, breath=.15, jitter=.01):
    """A voice: a glottal buzz on a pitch line, shaped by its mouth (formant bands), with breath in it."""
    f0 = np.broadcast_to(f0, (n,)).astype(float) * (1 + jitter * band(noise(n), None, 30) / 3)
    phase = np.cumsum(f0) / RATE
    buzz = (phase % 1) ** 3 - .25
    src = buzz + breath * noise(n)
    return sum(band(src, f * .8, f * 1.25, .5) * g for f, g in formants)


A_VOWEL = ((700, 1.0), (1150, .6), (2500, .25))


def laugh():
    n = seconds(1.7); out = np.zeros(n)
    for k in range(6):
        m = seconds(.17); t = times(m)
        f0 = 170 - k * 9 + 30 * np.exp(-t / .05)
        h = band(noise(seconds(.05)), 1500, 5000) * envelope(seconds(.05), .005, .02) * .4  # the "h"
        ha = voice(f0, m, A_VOWEL) * envelope(m, .01, .07)
        at = .02 + k * .23 + (k > 3) * .06
        out[seconds(at):seconds(at) + len(h)] += h
        out[seconds(at) + seconds(.03):seconds(at) + seconds(.03) + m] += ha
    return out


def growl_voice(n, f0_from, f0_to, rough=.6):
    t = times(n)
    f0 = np.geomspace(f0_from, f0_to, n)
    flutter = 1 + rough * (np.sin(2 * np.pi * 27 * t) > 0) * .5
    v = voice(f0 * (1 + .04 * np.sin(2 * np.pi * 9 * t)), n, ((400, 1.0), (900, .7), (2200, .3)), breath=.4, jitter=.04)
    return drive(v * flutter, 2.5)


def change():
    n = seconds(6.0); out = np.zeros(n)
    # A man's groan that goes down and roughens; a crack of bone; cloth tearing; and it comes out a growl.
    m = seconds(3.2); t = times(m)
    groan = voice(np.geomspace(150, 95, m), m, ((600, 1.0), (1000, .5), (2400, .2)), breath=.2, jitter=.02) * np.minimum(1, t / .3) * np.minimum(1, (3.2 - t) / .4)
    out[:m] += groan * .7
    for at, loud in ((1.4, 1.0), (2.1, .7), (2.35, .8)):
        c = seconds(.06); out[seconds(at):seconds(at) + c] += band(noise(c), 300, 4000) * envelope(c, .0005, .012) * loud
    tear = seconds(.9); tt = times(tear)
    rip = band(noise(tear), 1500, 8000) * (np.sin(2 * np.pi * 60 * tt) > -.2) * np.minimum(1, tt / .05) * np.exp(-tt / .5)
    out[seconds(2.6):seconds(2.6) + tear] += rip * .6
    g = seconds(2.8); gt = times(g)
    out[seconds(3.1):seconds(3.1) + g] += growl_voice(g, 110, 70) * np.minimum(1, gt / .3) * np.minimum(1, (2.8 - gt) / .6) * .9
    return out


def breath():
    n = seconds(1.6); t = times(n)
    inhale = band(noise(n), 300, 1800) * np.clip(np.sin(np.pi * t / .6), 0, 1) * (t < .6) * .6
    exhale = band(noise(n), 150, 1200) * np.clip(np.sin(np.pi * (t - .7) / .8), 0, 1) * (t > .7)
    rumble = np.sin(2 * np.pi * 55 * t) * (t > .7) * np.clip(np.sin(np.pi * (t - .7) / .8), 0, 1) * .3
    return inhale + exhale + rumble


def snarl():
    n = seconds(1.1); t = times(n)
    return growl_voice(n, 95, 80, .9) * np.minimum(1, t / .05) * np.minimum(1, (1.1 - t) / .25)


def roar():
    n = seconds(2.4); t = times(n)
    f0 = 90 + 60 * np.sin(np.pi * np.clip(t / 2.0, 0, 1)) ** 1.5
    v = voice(f0, n, ((500, 1.0), (1100, .8), (2600, .35)), breath=.5, jitter=.05)
    body = drive(v * 2, 3) + band(noise(n), 60, 400) * .4
    return body * np.minimum(1, t / .12) * np.minimum(1, (2.4 - t) / .8)


def whimper():
    n = seconds(1.0); t = times(n)
    f0 = 560 + 300 * np.sin(np.pi * np.clip(t / .5, 0, 1)) - 200 * np.clip((t - .5) / .5, 0, 1)
    v = voice(f0, n, ((900, .6), (1800, 1.0), (3000, .3)), breath=.25)
    return v * np.minimum(1, t / .05) * np.minimum(1, (1.0 - t) / .3)


def smash():
    n = seconds(1.0); out = np.zeros(n)
    out += band(noise(n), 200, 3500) * envelope(n, .001, .12)
    for k in range(7):
        c = seconds(.04); at = .01 + rng.random() * .45
        out[seconds(at):seconds(at) + c] += band(noise(c), 800, 6000) * envelope(c, .0005, .01) * (1 - k * .1)
    t = times(n)
    out += np.sin(2 * np.pi * 110 * t) * envelope(n, .001, .08) * .6  # the thump of it
    return out


def speaker():
    n = seconds(1.2); t = times(n)
    squeal = np.sin(2 * np.pi * np.cumsum(2400 + 900 * t) / RATE) * np.exp(-t / .15) * .5
    crackle = band(noise(n), 1000, 6000) * (rng.random(n) < .02) * 3 * np.exp(-t / .6)
    pop = band(noise(n), 40, 400) * envelope(n, .001, .05)
    hum = np.sin(2 * np.pi * 50 * t) * np.exp(-t / .4) * .3
    return squeal + crackle + pop + hum


def woods():
    n = seconds(4.5); out = np.zeros(n); t = times(n)
    out += band(noise(n), 400, 4000) * .08 * np.exp(-t / 3)  # leaves going by
    at = .1
    for k in range(14):
        loud = np.exp(-at / 1.6)
        c = seconds(.07)
        crack = band(noise(c), 600 - 30 * k, 5000 - 250 * k) * envelope(c, .0005, .02) * loud
        out[seconds(at):seconds(at) + c] += crack
        at += .18 + rng.random() * .22
        if at > 4.3:
            break
    return out


def coin(freq):
    n = seconds(.35); t = times(n)
    return sum(np.sin(2 * np.pi * freq * r * t) * g for r, g in ((1, 1), (2.76, .5), (5.4, .25))) * envelope(n, .0005, .07)


def till():
    n = seconds(1.8); out = np.zeros(n)
    at = .05
    for k in range(9):
        c = coin(3200 + rng.random() * 1400) * (.6 + .4 * rng.random())
        e = min(n, seconds(at) + len(c)); out[seconds(at):e] += c[:e - seconds(at)]
        at += .12 + rng.random() * .1
    d = seconds(.3); out[seconds(1.45):seconds(1.45) + d] += band(noise(d), 200, 1800) * envelope(d, .005, .08) * .6  # the drawer
    return out


MAKERS = {'hall': hall, 'pressure': pressure, 'laugh': laugh, 'change': change, 'breath': breath, 'snarl': snarl, 'roar': roar,
          'whimper': whimper, 'smash': smash, 'speaker': speaker, 'woods': woods, 'till': till}


def main():
    folder = ASSETS / 'sounds/good_night'
    folder.mkdir(parents=True, exist_ok=True)
    for name, (subtitle, reach) in ROWS.items():
        target = folder / f'{name}.ogg'
        if not target.exists():
            soundfile.write(str(target), normalized(MAKERS[name]()).astype(np.float32), RATE, format='OGG', subtype='VORBIS')
        update(ASSETS / 'sounds.json', f'good_night.{name}', entry(name, reach))
        update(ASSETS / 'lang/en_us.json', f'subtitles.the_oldest_house.good_night.{name}', subtitle)
    for name in ('hall', 'pressure'):
        for k in range(SPEAKERS):
            update(ASSETS / 'sounds.json', f'good_night.{name}_{k}', entry(name, ROWS[name][1]))


if __name__ == '__main__':
    main()

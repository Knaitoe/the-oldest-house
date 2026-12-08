#!/usr/bin/env python3
"""Daniel, the man and the beast as one rig, and his skin (0.4.810, A Good Night Out).

From the owner's design document of December 7: "No blackout, hard model swap or forced camera." And for the beast: "A heavy,
forward-weighted torso carries the threat of violence; long arms and distinctly tapered claws give him predatory reach. His head is
narrow and angular, with a believable jaw and both upper and lower teeth. Eyes are small, recessed and non-emissive, not oversized or
cartoonishly angry. Dark directional fur, torn pale shirt, trousers and belt preserve Daniel's identity. Avoid rounded muzzle,
exaggerated overbite, fluffy mane, heroic posture and mascot-like expressions."

So there is one rig. Every joint has a place for the man and a place for the beast, and carries two sets of boxes: the man's
(prefixed man_) and the beast's (beast_). The model (client/DanielModel.java) moves each joint between its two places as the change
goes on, grows the beast's boxes out through the man's clothes, and stretches the man's until they are gone.

- the man: a person of the cast, built to a player's measure (an eight-pixel head, a twelve-pixel body, arms and legs), every face of
  him cut from the sheet tools/paint_character_skins.py paints for him, as it paints Ruth and the guests: short dark hair, a heavy
  brow, a pale shirt with its buttons, dark trousers and shoes, and a charcoal jacket over it that comes off at the start of the turn
  (its body and sleeves are their own parts, man_jacket..., drawn a little out from the shirt as a player's outer layer is);
- the beast, after the concept the owner approved: hips under the same belt and the trousers' seat, a narrow waist and a bare belly
  with the muscle showing, a deep chest and heavy shoulders carried well forward, the shirt left only in rags over the shoulders;
  a mane of dark locks standing out from the back of the head, the neck, the shoulders and the upper back, each a broad root, a
  narrower middle and a point; a narrow skull with a hard brow, small dark eyes sunk under it, a long muzzle that narrows in two
  steps to the nose and a jaw of its own, teeth top and bottom; tall pointed ears, broad at the root and red-dark inside; long thin
  arms, a dark palm, four long fingers spread apart and a thumb, each ending in a long claw that tapers to a point; legs that bend
  the way a dog's do, the trousers torn off at the knee, long dark feet with clawed toes.

This file is the one place the model is written down. It draws the skin (textures/entity/daniel.png, 256 by 256, one texel to a model
pixel) and writes the parts, and the table of the joints' two places, into DanielModel.java between marked lines.

    python3 tools/draw_daniel.py           # draw the skin and write the parts
    python3 tools/draw_daniel.py --check   # verify both
"""
from pathlib import Path
import sys

sys.path.insert(0, str(Path(__file__).resolve().parent))
import draw_minotaur as M  # noqa: E402  the box, the packing, the faces and the painter are the Minotaur's
import paint_character_skins as P  # noqa: E402  the man is painted by the cast's painter, as Ruth and the guests are
from dataclasses import replace  # noqa: E402
from PIL import Image  # noqa: E402

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / 'src/main/resources/assets/the_oldest_house/textures/entity/daniel.png'
MODEL = ROOT / 'src/main/java/io/github/knaitoe/theoldesthouse/client/DanielModel.java'
M.WIDTH, M.HEIGHT = 256, 256
DENSITY = 4  # texels to a model pixel in daniel.png: the cast's own density; the beast's texels are drawn once and set down 4 by 4

# Daniel as a man, painted by tools/paint_character_skins.py: dark hair cut short, a heavy brow, a white shirt, dark trousers.
# The jacket is the same man in his dark jacket over the shirt; its torso and sleeves are drawn a little out from the shirt's,
# as a player's outer layer is, so taking it off leaves the shirt under it.
MAN = P.Look('#d0a688', '#2e2420', 'short', '#dcd8ce', '#2c3040', 'shirt', '#3a2a20', eyes='#4a3a2e', age=1, jaw='square',
             brow='heavy', shoes='#1c1a1a')
LOOKS = {'shirt': MAN, 'jacket': replace(MAN, style='jacket', cloth='#3c3c40', accent='#dcd8ce')}
HEAD, HAT, TORSO, ARM, LEG = (0, 0, 8, 8, 8), (32, 0, 8, 8, 8), (16, 16, 8, 12, 4), (40, 16, 4, 12, 4), (0, 16, 4, 12, 4)
BEGIN = '        // <parts: written by tools/draw_daniel.py; change them there>\n'
END = '        // </parts>\n'
JBEGIN = '    // <joints: written by tools/draw_daniel.py; change them there>\n'
JEND = '    // </joints>\n'

M.RAMPS.update({
    'skin': ((126, 88, 70), (148, 106, 86), (168, 124, 102), (186, 140, 117), (202, 156, 132), (216, 171, 147)),
    'hair': ((26, 20, 17), (36, 28, 23), (47, 36, 29), (58, 45, 36), (70, 55, 44), (82, 65, 52)),
    'shirt': ((150, 146, 136), (172, 168, 158), (192, 189, 179), (208, 205, 196), (222, 219, 211), (234, 232, 225)),
    'trousers': ((28, 30, 38), (36, 39, 49), (45, 48, 60), (54, 58, 71), (64, 68, 82), (75, 79, 94)),
    'jacket': ((34, 34, 36), (44, 44, 47), (54, 54, 58), (64, 64, 68), (75, 75, 80), (87, 87, 92)),
    'belt': ((30, 20, 14), (42, 28, 19), (54, 37, 25), (66, 46, 32), (78, 56, 39), (90, 66, 46)),
    'buckle': ((112, 84, 34), (140, 108, 46), (166, 132, 60), (190, 156, 76), (210, 178, 96), (228, 200, 120)),
    'shoe': ((14, 13, 13), (20, 19, 19), (28, 26, 26), (36, 34, 34), (46, 44, 43), (58, 55, 54)),
    'fur': ((50, 26, 19), (66, 35, 26), (84, 46, 33), (102, 57, 41), (120, 69, 50), (138, 82, 60)),
    'mane': ((30, 17, 13), (42, 24, 18), (55, 31, 23), (68, 39, 29), (82, 48, 35), (98, 58, 42)),
    'rag': ((96, 90, 80), (114, 108, 97), (132, 125, 113), (148, 141, 128), (164, 156, 142), (178, 170, 155)),
    'ear_in': ((70, 30, 28), (88, 40, 36), (106, 50, 44), (124, 60, 52), (140, 70, 60), (156, 82, 70)),
    'fur_pale': ((104, 96, 88), (122, 114, 105), (140, 131, 121), (156, 147, 137), (172, 163, 152), (188, 179, 168)),
    'skin_dark': ((26, 19, 17), (36, 27, 24), (46, 35, 31), (57, 44, 39), (68, 53, 47), (80, 63, 56)),
})
M.HOW.update({'skin': (2.8, .9, .4, 0), 'hair': (2.4, .6, .9, .2), 'shirt': (2.8, .8, .4, 0), 'trousers': (2.5, .8, .5, 0),
              'jacket': (2.5, .8, .5, 0), 'belt': (2.5, .5, .4, 0), 'buckle': (3.2, 1.0, .3, 0), 'shoe': (2.4, 1.0, .3, 0),
              'fur': (2.5, 1.1, .55, .22), 'mane': (2.2, 1.0, .7, .3), 'ear_in': (2.6, .7, .5, 0), 'rag': (2.6, .9, .7, .1), 'fur_pale': (2.6, .8, 1.0, .3), 'skin_dark': (2.5, .9, .5, 0)})
Box, Part, CLEAR, SIDES = M.Box, M.Part, M.CLEAR, M.SIDES


# ---- How the pieces are painted ------------------------------------------------------------------------------------

def strands(t):
    """Fur that lies one way: down, in streaks, a dark line between locks now and then."""
    if t.face in SIDES:
        lock = M.chance(t.seed, t.x, 11)
        lv = t.level() + (lock - .5) * .7 - (.7 if M.chance(t.seed, t.x, t.y // 3, 5) < .1 else 0)
        return t.tone(lv)


def ragged(t):
    """Torn cloth: the foot of each side frayed away, holes here and there, nothing under the bottom."""
    if t.face == 'bottom':
        return CLEAR
    if t.face in SIDES:
        gone = 1 + (M.chance(t.seed, t.x, 3) < .55) + (t.h >= 5 and M.chance(t.seed, t.x, 9) < .4)
        if t.y >= t.h - gone:
            return CLEAR
        if t.h >= 4 and t.w >= 4 and M.chance(t.seed, t.x, t.y, 17) < .06:
            return CLEAR


def rag_shirt(t):
    """What is left of the shirt across his chest: frayed at every edge, a button or two still on it."""
    if t.face in ('top', 'bottom'):
        return CLEAR
    if t.face in SIDES:
        edge = min(t.x, t.w - 1 - t.x, t.y, t.h - 1 - t.y)
        if edge == 0 and M.chance(t.seed, t.x, t.y, 2) < .55:
            return CLEAR
        if t.face == 'front' and t.x == t.w - 1 and t.y % 3 == 1:
            return (220, 216, 204, 255)
        if M.chance(t.seed, t.x, t.y, 4) < .08:
            return CLEAR


def abs_(t):
    """The belly bare of all but short fur: a line down the middle and the muscle in rows either side of it."""
    if t.face == 'front':
        if abs(t.mid()) < .6:
            return t.tone(t.level() - 1.0)
        if t.y % 2 == 1:
            return t.tone(t.level() - .7)
        return t.tone(t.level() + .3)
    return strands(t)


def pecs(t):
    """The chest: two slabs of muscle, a shadow under each and a groove between."""
    if t.face == 'front':
        m = t.mid()
        if abs(m) < .6 or t.y == t.h - 2:
            return t.tone(t.level() - 1.0)
        if t.y < 2 and abs(m) > t.w / 2 - 2.5:
            return t.tone(t.level() - .5)  # where the shoulder meets it
        if t.y == t.h - 1:
            return t.tone(t.level() - .3)
        return t.tone(t.level() + .4)
    return strands(t)


def spike(t):
    """A lock of the mane: dark at the root, lighter at the point, streaked."""
    if t.face == 'bottom':
        return CLEAR
    if t.face in SIDES:
        streak = (M.chance(t.seed, t.x, 7) - .5) * 1.4
        return t.tone(t.level() + streak + (.8 if t.y == 0 else 0) - (.6 if t.y == t.h - 1 else 0))


def lock_tip(t):
    r = M.lock(t)
    return r if r is not None else strands(t)






def buckle(t):
    if t.face == 'front' and 0 < t.x < t.w - 1:
        return t.tone(t.level() - 1.4)


def skull(t):
    """The beast's face: a hard dark brow, and under it, small and sunk, eyes that are still brown."""
    if t.face == 'front':
        m = t.mid()
        if t.y <= 1:
            return t.tone(t.level('fur') - 1, 'fur')
        if t.y == 2 and 1 <= abs(m) <= 2:
            return (40, 22, 16, 255)  # the socket
        if t.y == 3 and abs(m) == 1.5:
            return (94, 58, 32, 255)  # the eye, small, brown, no light of its own
        if t.y == 3 and abs(m) == 2.5:
            return (32, 18, 14, 255)
        return strands(t)
    return strands(t)


def brow(t):
    if t.face in ('front', 'bottom'):
        return t.tone(t.level() - 1)


def snout(t):
    """Long and narrow, the lip dark along its foot, lighter along the bridge."""
    if t.face in SIDES and t.y == t.h - 1:
        return (28, 18, 16, 255)
    if t.face == 'bottom':
        return M.opaque(M.MOUTH)
    if t.face == 'top':
        return t.tone(t.level() + .4)


def nose(t):
    if t.face == 'front' and t.y == t.h - 1 and abs(t.mid()) == 1:
        return (10, 8, 8, 255)


def teeth(t):
    """Teeth set in a row, each its own, the gaps dark: upper and lower meet."""
    if t.face in SIDES:
        if t.x % 2 == 1:
            return (58, 30, 26, 255)
        return t.tone(t.level() + (.6 if t.y == 0 else 0))
    if t.face in ('top', 'bottom'):
        return M.opaque(M.MOUTH) if t.y % 2 else None


def jaw_bone(t):
    if t.face == 'top':
        return M.opaque(M.MOUTH)
    if t.face in SIDES and t.y == 0:
        return (28, 18, 16, 255)
    return strands(t)


def ear(t):
    """The ear's hollow faces forward and a little out, red-dark inside a rim of fur."""
    if t.face == 'front' and 0 < t.x < t.w - 1 and t.y > 0:
        return t.tone(t.level('ear_in') - .3 * t.y, 'ear_in')
    return strands(t)


def claw_tone(top, bottom):
    """A run of a claw: its tone goes from top to bottom down the side, a lighter edge along the front."""
    def hook(t):
        if t.face in ('top', 'bottom'):
            return t.tone(top + (.6 if t.face == 'top' else -.6))
        along = (t.y + .5) / t.h
        return t.tone(top + (bottom - top) * along + M.LIGHT[t.face] * .4 + (.5 if t.face == 'front' else 0))
    return hook


def claw_of(part, length):
    """A claw that narrows to a point: three runs, each drawn smaller than its piece of the skin than the one above (a box can be
    no less than a pixel, but it can be drawn less), ivory at the root and grey toward the point."""
    a = length // 3 + (length % 3 > 0)
    b = (length - a) // 2 + ((length - a) % 2)
    c = length - a - b
    part.box('root', (-.5, .5), (-a, 0), (-.5, .5), 'claw', hook=claw_tone(5, 4), share=f'claw{a}a')
    mid = part.box('mid', (-.5, .5), (-a - b + .3, -a + .3), (-.5, .5), 'claw', hook=claw_tone(4, 3), share=f'claw{b}b')
    point = part.box('point', (-.5, .5), (-length + .6, -a - b + .6), (-.5, .5), 'claw', hook=claw_tone(3, 1.5), share=f'claw{c}c')
    mid.grow, point.grow = -.15, -.3


def claw(t):
    """A claw: ivory where it leaves the finger, going grey and darker down to the point, a lighter edge along its front."""
    if t.face == 'top':
        return t.tone(t.level() + 1)
    if t.face == 'bottom':
        return t.tone(1.2)  # the point, seen end on
    along = (t.y + .5) / t.h
    return t.tone(4.9 - 3.0 * along ** 1.2 + M.LIGHT[t.face] * .4 + (.5 if t.face == 'front' else 0))


def palm(t):
    if t.face == 'bottom':
        return t.tone(t.level() - .6)
    if t.face == 'front' and t.y == t.h - 1 and t.x % 2 == 0:
        return t.tone(t.level() + 1)



def seam(t):
    """Trousers: a crease down the front."""
    if t.face == 'front' and abs(t.mid()) < .6:
        return t.tone(t.level() - .6)


# ---- The rig -------------------------------------------------------------------------------------------------------

BEAST = {}  # joint -> (at, rot) in the beast's pose; the parts are built in the man's


def joint(parent, name, man_at, beast_at, beast_rot=(0, 0, 0), man_rot=(0, 0, 0)):
    p = parent.part(name, man_at, man_rot)
    BEAST[name] = (beast_at, beast_rot)
    return p


def rounded(part, name, x, y, z, mat, hook=None, inset=1):
    """A mass with its edges and corners taken off: three boxes in a cross, each the full size one way and inset the other two,
    so from any side its outline steps in at the corners instead of meeting square."""
    (x0, x1), (y0, y1), (z0, z1) = x, y, z
    i = inset
    part.box(f'{name}_x', (x0, x1), (y0 + i, y1 - i), (z0 + i, z1 - i), mat, hook=hook)
    part.box(f'{name}_y', (x0 + i, x1 - i), (y0, y1), (z0 + i, z1 - i), mat, hook=hook)
    part.box(f'{name}_z', (x0 + i, x1 - i), (y0 + i, y1 - i), (z0, z1), mat, hook=hook)


def tuft(parent, name, at, rot, w=3, length=6):
    """One lock of the mane, standing out from where it grows: a broad root, a narrower middle, a point."""
    p = parent.part(name, at, rot)
    a = max(1, round(length * .4))
    b = max(1, round(length * .35))
    c = max(1, length - a - b)
    p.box('root', (-w / 2, w / 2), (0, a), (-1, 1), 'mane', hook=spike, share=f'tuft{w}x{a}')
    p.box('mid', (-(w - 1) / 2, (w - 1) / 2), (a, a + b), (-.5, .5), 'mane', hook=spike, share=f'tuft{w - 1}x{b}m')
    p.box('point', (-.5, .5), (a + b, a + b + c), (-.5, .5), 'mane', hook=spike, share=f'tuft1x{c}p')
    return p


def tufts(parent, prefix, rows):
    """Locks in pairs, one each side of the midline (x of 0 makes one lock), mirrored."""
    for k, (x, y, z, rx, rz, w, length) in enumerate(rows):
        if x == 0:
            tuft(parent, f'{prefix}{k}', (0, y, z), (rx, 0, 0), w, length)
        else:
            tuft(parent, f'{prefix}{k}r', (-x, y, z), (rx, 0, -rz), w, length)
            tuft(parent, f'{prefix}{k}l', (x, y, z), (rx, 0, rz), w, length)


def torn(b, *faces):
    """The faces of a piece that were inside him until it tore: raw flesh."""
    b.flesh = faces
    return b


def sinews(part, name, rows, length=2):
    """Strands of him still holding across a tear: they stretch as it opens and then go."""
    for k, y in enumerate(rows):
        b = part.box(f'{name}{k}', (-length / 2, length / 2), (y, y + 1), (-.5, .5), 'skin', share=f'sinew{length}')
        b.flesh = ('top', 'bottom', 'right', 'front', 'left', 'back')


def shell(joint_part, name, box, look, region, rows, splits):
    """The man's skin over one piece of him, as a hollow shell of tiles a pixel thick: on each face of the box, the face cut by
    splits[face] = (cols, rows) into uneven tiles. Each tile is its own part, its pivot at the top of its outer face, so it can crack,
    curl away from that edge and slough off on its own. The outside of a tile is the cast painter's; its underside and edges are
    the raw flesh that was under him. Tiles are named man_<name>_<face letter><n>; DanielModel reads the face from the letter."""
    (x0, x1), (y0, y1), (z0, z1) = box
    r0 = rows[0]
    n = 0
    for face, (cs, rs) in splits.items():
        for a, b in zip(cs, cs[1:]):
            for p_, q in zip(rs, rs[1:]):
                if face == 'front':
                    at = (x0 + (a + b) / 2, y1 - p_, z0)
                    bx = ((x0 + a, x0 + b), (y1 - q, y1 - p_), (z0, z0 + 1))
                    crop = (a, b, r0 + p_, r0 + q)
                elif face == 'back':
                    at = (x1 - (a + b) / 2, y1 - p_, z1)
                    bx = ((x1 - b, x1 - a), (y1 - q, y1 - p_), (z1 - 1, z1))
                    crop = (a, b, r0 + p_, r0 + q)
                elif face == 'right':
                    at = (x0, y1 - p_, z1 - (a + b) / 2)
                    bx = ((x0, x0 + 1), (y1 - q, y1 - p_), (z1 - b, z1 - a))
                    crop = (a, b, r0 + p_, r0 + q)
                elif face == 'left':
                    at = (x1, y1 - p_, z0 + (a + b) / 2)
                    bx = ((x1 - 1, x1), (y1 - q, y1 - p_), (z0 + a, z0 + b))
                    crop = (a, b, r0 + p_, r0 + q)
                else:  # top
                    at = (x0 + (a + b) / 2, y1, z1 - (p_ + q) / 2)
                    bx = ((x0 + a, x0 + b), (y1 - 1, y1), (z1 - q, z1 - p_))
                    crop = (a, b, p_, q)
                t = joint_part.part(f'man_{name}_{face[0]}{n}', at)
                rel = tuple((lo - c, hi - c) for (lo, hi), c in zip(bx, at))
                b_ = t.box('skin', *rel, 'skin', share=f'{name}.{face}{n}')
                b_.tile = (look, region, face, crop, box, r0, bx)
                n += 1


def painted(part, name, x, y, z, look, region, rows=None, grow=0, cols=None):
    """A box of the man's whose faces are cut from the cast painter's sheet: region is the piece of the player's skin it wears,
    rows the band of that piece's sides it takes (an arm in three lengths takes its upper, middle and lower rows), cols the band
    across it (the shirt in two halves, to tear apart, each takes its own half of the front, back, top and bottom)."""
    b = part.box(name, x, y, z, 'skin')
    b.paint, b.grow = (look, region, rows or (0, region[3]), cols or (0, region[2])), grow
    return b


def build():
    root = Part('root')
    hips = joint(root, 'hips', (0, 12, 0), (0, 17, 1))
    bh = hips.part('beast_hips', (0, 0, 0))
    rounded(bh, 'seat', (-5, 5), (-3, 1), (-3.5, 3.5), 'trousers', hook=seam)
    bh.box('belt', (-5.5, 5.5), (1, 2), (-4, 4), 'belt')
    bh.box('buckle', (-1, 1), (.5, 2.5), (-4.6, -3.6), 'buckle', hook=buckle)
    bh.box('waist', (-4, 4), (2, 4), (-2.5, 2.5), 'fur', hook=strands)

    body = joint(hips, 'body', (0, 2, 0), (0, 3, 0), (.6, 0, 0))
    painted(body.part('man_jacket', (0, 0, 0)), 'torso', (-4, 4), (-2, 10), (-2, 2), 'jacket', TORSO, grow=.25)
    # His chest and back: shirt and skin together, sloughing off in sheets as the beast's chest swells out of him.
    shell(body, 'body', ((-4, 4), (-2, 10), (-2, 2)), 'shirt', TORSO, (0, 12), {
        'front': ([0, 3, 5, 8], [0, 4, 7, 12]), 'back': ([0, 4, 8], [0, 3, 8, 12]),
        'right': ([1, 3], [0, 5, 12]), 'left': ([1, 3], [0, 6, 12]), 'top': ([1, 4, 7], [1, 3])})
    sinews(body.part('man_sinew', (0, 0, -1.5)), 'strand', (0, 3, 5, 8))
    bb = body.part('beast_body', (0, 0, 0))
    rounded(bb, 'belly', (-4.5, 4.5), (0, 7), (-3.5, 3.5), 'fur', hook=abs_)
    rounded(bb, 'ribs', (-6, 6), (5, 10), (-4, 4), 'fur', hook=strands)
    rounded(bb, 'chest', (-7.5, 7.5), (9, 14), (-5, 4), 'fur', hook=pecs)
    rounded(bb, 'shoulders', (-8.5, 8.5), (12, 16), (-4, 5), 'fur', hook=strands)
    rounded(bb, 'hump', (-5, 5), (14, 17.5 + .5), (-2, 6), 'mane', hook=strands)
    bb.box('drape', (-8, -5), (9, 15), (-5.6, -4.6), 'rag', sym=True, hook=ragged)
    bb.box('drape_back', (-8, -5), (10, 16), (4.6, 5.6), 'rag', sym=True, hook=ragged)
    # The locks lie back along the spine and off the shoulders, pointing down the back: the body leans forward 0.6, so a lock
    # turned back 2 points back and a little up.
    tufts(bb, 'beast_mane', (
        (0, 16.5, 5, -2.0, 0, 4, 7), (0, 12.5, 5.5, -2.15, 0, 3, 6), (0, 8.5, 4.5, -2.3, 0, 3, 5),
        (3.5, 16, 4.5, -1.85, .4, 3, 6), (6.5, 14.5, 3, -1.6, .8, 3, 5), (4, 11.5, 5, -2.1, .45, 3, 5),
    ))

    neck = joint(body, 'neck', (0, 9, 0), (0, 15, -3), (-.85, 0, 0))
    bn = neck.part('beast_neck', (0, 0, 0))
    rounded(bn, 'neck', (-3, 3), (-2, 4), (-3, 3), 'fur', hook=strands)
    tufts(bn, 'beast_ruff', ((0, 3, 2.5, -1.45, 0, 4, 7), (2.5, 2.5, 2, -1.3, .5, 3, 6), (3, .5, 0, -.6, 1.2, 2, 4)))
    head = joint(neck, 'head', (0, 1, 0), (0, 3, -2), (.3, 0, 0))
    mhd = head.part('man_head', (0, 0, 0))
    # His face and skull above the mouth: the skin sloughs off the bone as the muzzle and the brow come through it.
    shell(mhd, 'head', ((-4, 4), (3, 8), (-4, 4)), 'shirt', HEAD, (0, 5), {
        'front': ([0, 3, 5, 8], [0, 2, 5]), 'back': ([0, 4, 8], [0, 5]), 'right': ([1, 4, 7], [0, 5]), 'left': ([1, 3, 7], [0, 5]),
        'top': ([1, 4, 7], [1, 4, 7])})
    if sheet('shirt').crop(box_px(HAT)).getbbox():
        painted(mhd, 'hat', (-4, 4), (0, 8), (-4, 4), 'shirt', HAT, grow=.5)
    bhd = head.part('beast_head', (0, 0, 0))
    rounded(bhd, 'skull', (-3, 3), (-1, 5), (-5, 2), 'fur', hook=skull)
    bhd.box('brow', (-3.5, 3.5), (3, 5), (-5.5, -4.5), 'fur', hook=brow)
    bhd.box('cheek', (-4, -3), (-1, 3), (-4, 1), 'fur', sym=True, hook=strands)
    bhd.box('muzzle', (-2.5, 2.5), (-1, 3), (-8, -5), 'fur', hook=snout)
    bhd.box('snout', (-2, 2), (-1, 2), (-12, -8), 'fur', hook=snout)
    bhd.box('bridge', (-1.5, 1.5), (3, 4), (-8, -5), 'fur', hook=strands)
    bhd.box('ridge', (-1, 1), (2, 3), (-11.5, -8.5), 'fur', hook=strands)
    bhd.box('nose', (-1.5, 1.5), (0, 2), (-12.8, -11.8), 'skin_dark', hook=nose)
    bhd.box('teeth', (-2, 2), (-2, -1), (-11.5, -5.5), 'teeth', hook=teeth)
    bhd.box('fang', (-2, -1), (-4, -2), (-11, -10), 'teeth', sym=True)
    tufts(bhd, 'beast_crest', ((0, 4.5, 1, -1.7, 0, 3, 5), (3.5, 0, 0, -1.2, 1.3, 2, 4)))
    jaw = joint(head, 'jaw', (0, 0, -2), (0, -1, -4))
    # The man's mouth and chin hang from the jaw too: when the jaw goes, his goes with it, pulled down and open.
    torn(painted(jaw.part('man_jaw', (0, 0, 0)), 'face', (-4, 4), (0, 3), (-2, 6), 'shirt', HEAD, (5, 8)), 'top')
    bj = jaw.part('beast_jaw', (0, 0, 0))
    bj.box('jaw', (-1.5, 1.5), (-2, 0), (-8, 0), 'fur', hook=jaw_bone)
    bj.box('teeth', (-1.5, 1.5), (0, 1), (-7.5, -1.5), 'teeth', hook=teeth)
    bj.box('fang', (-1.5, -.5), (1, 2), (-7, -6), 'teeth', sym=True)
    ear_j = joint(head, 'right_ear', (-3, 4, 0), (-2, 5, 0), (-.25, 0, -.22))
    be = ear_j.part('beast_right_ear', (0, 0, 0))
    be.box('ear', (-1.5, 1.5), (0, 3), (-.5, .5), 'fur', hook=ear)
    be.box('upper', (-1, 1), (3, 5), (-.5, .5), 'fur', hook=ear)
    be.box('tip', (-.5, .5), (5, 7), (-.5, .5), 'fur', hook=lock_tip)

    arm = joint(body, 'right_arm', (-5, 8, 0), (-8, 13.5, -1), (-.75, 0, .05))
    # His arms: the skin and the sleeve over them slough off as the beast's arms swell inside.
    shell(arm, 'right_arm', ((-3, 1), (-3, 2), (-2, 2)), 'shirt', ARM, (0, 5), {
        'front': ([0, 2, 4], [0, 3, 5]), 'back': ([0, 2, 4], [0, 2, 5]), 'right': ([1, 3], [0, 5]), 'left': ([1, 3], [0, 5]),
        'top': ([1, 3], [1, 3])})
    painted(arm.part('man_right_jacket', (0, 0, 0)), 'sleeve', (-3, 1), (-3, 2), (-2, 2), 'jacket', ARM, (0, 5), grow=.25)
    ba = arm.part('beast_right_arm', (0, 0, 0))
    rounded(ba, 'deltoid', (-3.5, 1.5), (-4, 2), (-2.5, 2.5), 'fur', hook=strands)
    ba.box('biceps', (-3, 1), (-7, -3), (-2, 2), 'fur', hook=strands)
    ba.box('upper', (-2.5, .5), (-10, -6), (-1.5, 1.5), 'fur', hook=strands)
    ba.box('sleeve', (-3.5, 1.5), (-1, 2), (-2.5, 2.5), 'rag', hook=ragged)
    fore = joint(arm, 'right_forearm', (0, -3, 0), (-1, -10, 0), (-.3, 0, 0))
    shell(fore, 'right_forearm', ((-3, 1), (-5, 0), (-2, 2)), 'shirt', ARM, (5, 10), {
        'front': ([0, 2, 4], [0, 2, 5]), 'back': ([0, 2, 4], [0, 3, 5]), 'right': ([1, 3], [0, 3, 5]), 'left': ([1, 3], [0, 2, 5])})
    painted(fore.part('man_right_jacket_cuff', (0, 0, 0)), 'sleeve', (-3, 1), (-5, 0), (-2, 2), 'jacket', ARM, (5, 10), grow=.25)
    bf = fore.part('beast_right_forearm', (0, 0, 0))
    bf.box('elbow', (-1.5, 1.5), (-1, 1), (-1, 2), 'fur', hook=strands)
    bf.box('forearm', (-2, 2), (-6, 0), (-1.5, 1.5), 'fur', hook=strands)
    bf.box('wrist', (-1.5, 1.5), (-12, -5), (-1, 1), 'fur', hook=strands)
    bf.box('tuft', (-2, -1), (-6, -1), (-.5, 1.5), 'mane', hook=lock_tip)
    hand = joint(fore, 'right_hand', (0, -5, 0), (0, -12, 0))
    painted(hand.part('man_right_hand', (0, 0, 0)), 'hand', (-3, 1), (-2, 0), (-2, 2), 'shirt', ARM, (10, 12))
    bhn = hand.part('beast_right_hand', (0, 0, 0))
    bhn.box('palm', (-2.5, 2.5), (-4, 0), (-1, 1), 'skin_dark', hook=palm)
    thumb = bhn.part('beast_right_thumb', (2.5, -1.5, -.5), (-.4, 0, .5))
    thumb.box('thumb', (-.5, .5), (-3, 0), (-.5, .5), 'skin_dark', share='thumb')
    claw_of(thumb.part('beast_right_thumb_claw', (0, -3, 0), (-.5, 0, 0)), 4)
    fingers = joint(hand, 'right_fingers', (0, -2, 0), (0, -4, 0), (.1, 0, 0))
    claws = joint(fingers, 'right_claws', (0, -1, 0), (0, -4, 0), (0, 0, 0))
    bfi = fingers.part('beast_right_fingers', (0, 0, 0))
    claws.part('beast_right_claws', (0, 0, 0))
    # Three long fingers a pixel apart, fanning from the knuckle; each bends once at the last joint and its claw hooks on from
    # there, so the hand hangs open like a rake.
    for k in range(3):
        f = bfi.part(f'beast_right_finger{k}', (-2 + 2 * k, 0, 0), (0, 0, (1 - k) * .3))
        f.box('finger', (-.5, .5), (-4, 0), (-.5, .5), 'skin_dark', share='finger')
        tip = f.part(f'beast_right_finger{k}_tip', (0, -4, 0), (-.3, 0, 0))
        tip.box('finger', (-.5, .5), (-2, 0), (-.5, .5), 'skin_dark', share='finger_tip')
        claw_of(tip.part(f'beast_right_claw{k}', (0, -2, 0), (-.4, 0, 0)), 6)

    leg = joint(hips, 'right_leg', (-2, 0, 0), (-3.5, 0, 0), (-.45, 0, .05))
    painted(leg.part('man_right_leg', (0, 0, 0)), 'thigh', (-2, 2), (-6, 0), (-2, 2), 'shirt', LEG, (0, 6))
    bl = leg.part('beast_right_leg', (0, 0, 0))
    rounded(bl, 'thigh', (-3, 3), (-7, 1), (-3, 3), 'trousers', hook=seam)
    bl.box('torn', (-3, 3), (-10, -7), (-3, 3), 'trousers', hook=ragged)
    bl.box('knee', (-2.5, 2.5), (-10, -6), (-2.5, 2.5), 'fur', hook=strands)
    shin = joint(leg, 'right_shin', (0, -6, 0), (0, -9, 0), (1.05, 0, 0))
    shell(shin, 'right_shin', ((-2, 2), (-6, 0), (-2, 2)), 'shirt', LEG, (6, 12), {
        'front': ([0, 2, 4], [0, 3, 6]), 'back': ([0, 4], [0, 6]), 'right': ([1, 3], [0, 6]), 'left': ([1, 3], [0, 4, 6])})
    bs = shin.part('beast_right_shin', (0, 0, 0))
    bs.box('shin', (-2, 2), (-4, 0), (-2, 2), 'fur', hook=strands)
    bs.box('ankle', (-1.5, 1.5), (-8, -3), (-1.5, 1.5), 'fur', hook=strands)
    bs.box('rag', (-2.5, 2.5), (-3, 0), (-2.5, 2.5), 'trousers', hook=ragged)
    bs.box('calf', (-1.5, 1.5), (-5, -1), (2, 3), 'fur', hook=lock_tip)
    foot = joint(shin, 'right_foot', (0, -6, 0), (0, -8, 0), (-.6, 0, 0))
    bft = foot.part('beast_right_foot', (0, 0, 0))
    bft.box('instep', (-1.5, 1.5), (-6, 0), (-1.5, 1.5), 'fur', hook=strands)
    bft.box('toes', (-2, 2), (-8, -6), (-4, 1), 'skin_dark')
    for k in range(4):
        bft.box(f'toe_claw{k}', (-2 + k, -1 + k), (-8, -7), (-5, -4), 'claw', share='toe_claw')

    for kids in (head.kids, body.kids, hips.kids):
        for p in [p for p in kids if p.name.startswith('right_')]:
            made = M.other_side(p)
            kids.append(made)
            mirror_names(p, made)
    # The jacket he picks up off the floor, carried in his left hand.
    left_hand = next(p for p in root.walk() if p.name == 'left_hand')
    left_hand.part('beast_held', (0, -2, 0)).box('jacket', (-2, 2), (-9, 0), (-1, 2), 'jacket', hook=ragged)

    # Stand each pose on the ground: the hips go up or down until the lowest corner is at the floor.
    for which, test in (('man', lambda n: n.startswith('man_')), ('beast', lambda n: n.startswith('beast_'))):
        saved = swap(root, which)
        low = min(y for part, m in M.poses(root) if test(part.name) and part.name != 'beast_held' for y in M.corners_up(part, m))
        h = next(p for p in root.walk() if p.name == 'hips')
        h.at = (h.at[0], h.at[1] - low, h.at[2])
        if which == 'beast':
            BEAST['hips'] = (h.at, h.rot)
        restore(saved)
    return root


def mirror_names(right, left):
    """M.other_side renames each part; the beast's place of each mirrored joint is the right one's, mirrored."""
    rights, lefts = list(right.walk()), list(left.walk())
    for r, l in zip(rights, lefts):
        if r.name in BEAST:
            (x, y, z), (rx, ry, rz) = BEAST[r.name]
            BEAST[l.name] = ((-x, y, z), (rx, -ry, -rz))


def swap(root, which):
    saved = []
    for p in root.walk():
        if p.name in BEAST:
            saved.append((p, p.at, p.rot))
            if which == 'beast':
                p.at, p.rot = BEAST[p.name]
    return saved


def restore(saved):
    for p, at, rot in saved:
        p.at, p.rot = at, rot


# ---- The man's faces, from the cast painter ------------------------------------------------------------------------

_SHEETS = {}


def sheet(look):
    if look not in _SHEETS:
        _SHEETS[look] = P.paint(LOOKS[look])
    return _SHEETS[look]


def box_px(region, look='shirt'):
    """The whole of a piece of the player's skin, in the painter's texels."""
    k = sheet(look).width // LOOKS[look].logical
    u, v, w, h, d = region
    return (u * k, v * k, (u + 2 * (w + d)) * k, (v + d + h) * k)


def flesh(w, h, seed):
    """Raw flesh, at the skin's density: a dark wet red, the tone moving slowly across it in soft patches, a few thin pale strands
    of sinew along its length, and a wet light where it catches. One mark to a model pixel, so it sits with the cast's painting."""
    import random
    rnd = random.Random(seed)
    art = Image.new('RGBA', (w * DENSITY, h * DENSITY))
    ramp = ((54, 10, 14), (70, 14, 18), (86, 18, 22), (102, 24, 26), (118, 32, 32), (140, 44, 42))
    lv = [[2 + rnd.random() * 1.6 for _ in range(w)] for _ in range(h)]
    for _ in range(2):  # soften: each mark leans toward its neighbours
        lv = [[(lv[y][x] * 2 + sum(lv[yy][xx] for yy, xx in ((y - 1, x), (y + 1, x), (y, x - 1), (y, x + 1))
                                    if 0 <= yy < h and 0 <= xx < w)) / (2 + sum(1 for yy, xx in ((y - 1, x), (y + 1, x), (y, x - 1), (y, x + 1))
                                                                                if 0 <= yy < h and 0 <= xx < w)) for x in range(w)] for y in range(h)]
    strand = rnd.randrange(w) if w > 1 and rnd.random() < .6 else -1
    for y in range(h):
        for x in range(w):
            c = ramp[max(0, min(5, round(lv[y][x] - (.8 if y == h - 1 else 0))))]
            if x == strand and rnd.random() < .75:
                c = (150, 96, 86)
            if rnd.random() < .06:
                c = (178, 82, 78)  # wet
            for dy in range(DENSITY):
                for dx in range(DENSITY):
                    art.putpixel((x * DENSITY + dx, y * DENSITY + dy), c + (255,))
    return art


def outside(face, tb, shellbox, r0):
    """Where a tile's face sits on the face of the skin it was cut from, as (col0, col1, row0, row1) in that face's texels, if it is
    on his outside at all; None if it faces in, or is a cut edge between tiles."""
    (x0, x1), (y0, y1), (z0, z1) = shellbox
    (a0, a1), (b0, b1), (c0, c1) = tb
    rows = (y1 - b1 + r0, y1 - b0 + r0)
    if face == 'front' and c0 == z0:
        return (a0 - x0, a1 - x0) + rows
    if face == 'back' and c1 == z1:
        return (x1 - a1, x1 - a0) + rows
    if face == 'right' and a0 == x0:
        return (z1 - c1, z1 - c0) + rows
    if face == 'left' and a1 == x1:
        return (c0 - z0, c1 - z0) + rows
    if face == 'top' and b1 == y1 and r0 == 0:
        return (a0 - x0, a1 - x0, z1 - c1, z1 - c0)
    return None


def paint_man(root, im):
    """daniel.png at the cast's density: the beast's texels set down DENSITY by DENSITY, then each of the man's faces cut from
    the painter's sheet and laid over its place."""
    big = im.resize((im.width * DENSITY, im.height * DENSITY), Image.Resampling.NEAREST)
    for part in root.walk():
        for b in part.boxes:
            if b.of is not None or not (hasattr(b, 'paint') or hasattr(b, 'flesh') or hasattr(b, 'tile')):
                continue
            if hasattr(b, 'tile'):  # a tile of his skin: the painter's art on every face that is on his outside, flesh on the rest
                look, region, outer, _, shellbox, r0, tb = b.tile
                src = sheet(look)
                k = src.width // LOOKS[look].logical
                net = P.net(*region)
                for face, (x0, y0, w, h) in M.faces(b).items():
                    crop = outside(face, tb, shellbox, r0)
                    if crop is not None:
                        pa, pc = net[face][:2]
                        a, e, c, f = crop
                        cut = src.crop((round((pa + a) * k), round((pc + c) * k), round((pa + e) * k), round((pc + f) * k)))
                        big.paste(cut.resize((w * DENSITY, h * DENSITY), Image.Resampling.NEAREST), (x0 * DENSITY, y0 * DENSITY))
                    else:
                        big.paste(flesh(w, h, f'{b.key}{face}'), (x0 * DENSITY, y0 * DENSITY))
                continue
            if not hasattr(b, 'paint'):  # a sinew: flesh all over
                for n, (face, (x0, y0, w, h)) in enumerate(M.faces(b).items()):
                    big.paste(flesh(w, h, f'{b.key}{face}'), (x0 * DENSITY, y0 * DENSITY))
                continue
            look, region, (r0, r1), (c0, c1) = b.paint
            src = sheet(look)
            k = src.width // LOOKS[look].logical
            piece = P.net(*region)
            for face, (x0, y0, w, h) in M.faces(b).items():
                if face in getattr(b, 'flesh', ()):
                    big.paste(flesh(w, h, f'{b.key}{face}'), (x0 * DENSITY, y0 * DENSITY))
                    continue
                a, c, e, f = piece[face]
                if face not in ('top', 'bottom'):
                    c, f = c + r0, c + r1
                if face in ('front', 'top', 'bottom'):
                    a, e = a + c0, a + c1
                elif face == 'back':  # the back is seen from behind: its left is the body's right
                    a, e = e - c1, e - c0
                cut = src.crop((a * k, c * k, e * k, f * k)).resize((w * DENSITY, h * DENSITY), Image.Resampling.NEAREST)
                big.paste(cut, (x0 * DENSITY, y0 * DENSITY))
    return big


# ---- The joint table -----------------------------------------------------------------------------------------------

def joints(root):
    names = [p.name for p in root.walk() if p.name in BEAST]
    def row(at, rot):
        return '{' + ','.join(f'{M.num(v)}' for v in (at[0], -at[1], at[2], rot[0], rot[1], rot[2])).replace('F', 'F') + '}'
    man = {p.name: (p.at, p.rot) for p in root.walk() if p.name in BEAST}
    out = ['    private static final String[] JOINTS={' + ','.join(f'"{n}"' for n in names) + '};\n']
    out.append('    private static final float[][] MAN={' + ','.join(row(*man[n]) for n in names) + '},\n')
    out.append('        BEAST={' + ','.join(row(*BEAST[n]) for n in names) + '};\n')
    out.append('    private static final Map<String,String[]> CHILDREN=new HashMap<>();\n    static{\n')
    for p in root.walk():
        if p.kids:
            out.append(f'        CHILDREN.put("{p.name}",new String[]{{' + ','.join(f'"{k.name}"' for k in p.kids) + '});\n')
    out.append('    }\n')
    return ''.join(out)


def main():
    root = build()
    rows = M.pack(root)
    im = paint_man(root, M.draw(root))
    code = M.java(root)
    table = joints(root)
    source = MODEL.read_text(encoding='utf-8')
    a, b = source.index(BEGIN) + len(BEGIN), source.index(END)
    c, d = source.index(JBEGIN) + len(JBEGIN), source.index(JEND)
    boxes = sum(len(p.boxes) for p in root.walk())
    parts = sum(1 for _ in root.walk())
    if sys.argv[1:] == ['--check']:
        assert Image.open(OUT).convert('RGBA').tobytes() == im.tobytes(), 'daniel.png differs from tools/draw_daniel.py'
        assert source[a:b] == code, 'DanielModel.java: the parts differ from tools/draw_daniel.py'
        assert source[c:d] == table, 'DanielModel.java: the joint table differs from tools/draw_daniel.py'
        print(f'Verified Daniel: {boxes} boxes in {parts} parts; the skin uses {rows} of {M.HEIGHT} rows.')
        return
    im.save(OUT)
    MODEL.write_text(source[:a] + code + source[b:c] + table + source[d:], encoding='utf-8')
    print(f'Drew Daniel: {boxes} boxes in {parts} parts; the skin uses {rows} of {M.HEIGHT} rows.')


if __name__ == '__main__':
    main()

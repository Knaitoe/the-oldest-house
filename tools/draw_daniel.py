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

- the man: a pale shirt with its buttons, dark trousers and a belt with a brass buckle, black shoes, short dark hair, and a charcoal
  jacket over it all that comes off at the start of the turn (its body and sleeves are their own parts, man_jacket...);
- the beast: hips under the same belt and the trousers' seat, a lean belly, a deep chest and heavy shoulders carried forward, the
  shirt in rags across the chest and back, a ridge of dark fur down the spine and a pale streak over each shoulder; a neck carried
  low; a narrow skull with a hard brow, small dark eyes sunk under it, a long angular snout and a jaw of its own, teeth top and
  bottom, ears that lie back; long arms, a forearm as long as the upper arm, a dark palm, four fingers and a thumb, each finger ending
  in a claw that tapers to a dark point; legs that bend the way a dog's do, the trousers torn off at the knee, long dark feet with
  clawed toes.

This file is the one place the model is written down. It draws the skin (textures/entity/daniel.png, 256 by 256, one texel to a model
pixel) and writes the parts, and the table of the joints' two places, into DanielModel.java between marked lines.

    python3 tools/draw_daniel.py           # draw the skin and write the parts
    python3 tools/draw_daniel.py --check   # verify both
"""
from pathlib import Path
import sys

sys.path.insert(0, str(Path(__file__).resolve().parent))
import draw_minotaur as M  # noqa: E402  the box, the packing, the faces and the painter are the Minotaur's
from PIL import Image  # noqa: E402

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / 'src/main/resources/assets/the_oldest_house/textures/entity/daniel.png'
MODEL = ROOT / 'src/main/java/io/github/knaitoe/theoldesthouse/client/DanielModel.java'
M.WIDTH, M.HEIGHT = 256, 256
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
    'fur': ((58, 30, 22), (74, 40, 29), (90, 50, 36), (106, 60, 43), (122, 71, 51), (138, 82, 60)),
    'fur_pale': ((104, 96, 88), (122, 114, 105), (140, 131, 121), (156, 147, 137), (172, 163, 152), (188, 179, 168)),
    'skin_dark': ((26, 19, 17), (36, 27, 24), (46, 35, 31), (57, 44, 39), (68, 53, 47), (80, 63, 56)),
})
M.HOW.update({'skin': (2.8, .9, .4, 0), 'hair': (2.4, .6, .9, .2), 'shirt': (2.8, .8, .4, 0), 'trousers': (2.5, .8, .5, 0),
              'jacket': (2.5, .8, .5, 0), 'belt': (2.5, .5, .4, 0), 'buckle': (3.2, 1.0, .3, 0), 'shoe': (2.4, 1.0, .3, 0),
              'fur': (2.5, .9, 1.1, .34), 'fur_pale': (2.6, .8, 1.0, .3), 'skin_dark': (2.5, .9, .5, 0)})
Box, Part, CLEAR, SIDES = M.Box, M.Part, M.CLEAR, M.SIDES


# ---- How the pieces are painted ------------------------------------------------------------------------------------

def strands(t):
    """Fur that lies one way: down, in streaks, a dark line between locks now and then."""
    if t.face in SIDES:
        lock = M.chance(t.seed, t.x, 11)
        lv = t.level() + (lock - .5) * 1.2 - (.9 if M.chance(t.seed, t.x, t.y // 3, 5) < .12 else 0)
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


def lock_tip(t):
    r = M.lock(t)
    return r if r is not None else strands(t)


def shirt_front(t):
    """The shirt: a placket down the middle with its buttons, a darker crease at the waist."""
    if t.face == 'front':
        if abs(t.mid()) < .6:
            return t.tone(t.level() - .7) if t.y % 3 == 1 else t.tone(t.level() - .3)
        if t.y == t.h - 1:
            return t.tone(t.level() - .6)
    if t.face == 'top' and abs(t.mid()) < 1.6:
        return t.tone(t.level('skin'), 'skin')  # the open collar


def jacket_front(t):
    """The jacket open over the shirt: lapels, and the shirt between them."""
    if t.face == 'front':
        if abs(t.mid()) < 1.6 - min(t.y, 3) * .2 and t.y < t.h - 1:
            return t.tone(t.level('shirt'), 'shirt') if abs(t.mid()) >= .6 or t.y % 3 != 1 else t.tone(t.level('shirt') - .7, 'shirt')
        if abs(t.mid()) < 2.6 and t.y < 4:
            return t.tone(t.level() - .8)  # the lapel's shadow
        if t.y in (5, 6) and abs(t.mid()) > 2.6:
            return t.tone(t.level() - .5)  # pocket flaps
    if t.face == 'top' and abs(t.mid()) < 1.6:
        return CLEAR


def face(t):
    """His face: brows, eyes that are a man's, the nose's shadow, a mouth that is near a smile."""
    if t.face != 'front':
        return None
    x, y, m = t.x, t.y, t.mid()
    if y == 2 and 1 <= abs(m) <= 2:
        return (54, 38, 30, 255)  # the brows
    if y == 3 and 1 <= abs(m) <= 2:
        return (244, 240, 232, 255) if abs(m) == 2.5 else (60, 46, 36, 255) if abs(m) == 1.5 else (236, 232, 224, 255)
    if y == 4 and abs(m) < 1:
        return t.tone(t.level() - 1)
    if y == 5 and abs(m) < 2:
        return (132, 76, 66, 255) if abs(m) < 1.6 else t.tone(t.level() - .6)


def hair(t):
    if t.face == 'front' and t.y == t.h - 1 and 0 < t.x < t.w - 1:
        return CLEAR  # the hairline, the forehead under it
    if t.face in SIDES and t.y == t.h - 1 and M.chance(t.seed, t.x, 1) < .4:
        return CLEAR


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
    if t.face == 'front' and 0 < t.x < t.w - 1 and t.y > 0:
        return t.tone(t.level('skin_dark') + 1, 'skin_dark')
    return strands(t)


def claw(t):
    """A claw tapers: pale at the root, dark at the point, the last texels cut away to a point."""
    if t.face in ('top', 'bottom'):
        return t.tone(t.level() + (1 if t.face == 'top' else -1))
    along = (t.y + .5) / t.h
    if along > .8 and t.face in ('right', 'left'):
        return CLEAR
    return t.tone(4.4 - 4.2 * along ** 1.3 + M.LIGHT[t.face] * .4)


def palm(t):
    if t.face == 'bottom':
        return t.tone(t.level() - .6)
    if t.face == 'front' and t.y == t.h - 1 and t.x % 2 == 0:
        return t.tone(t.level() + 1)


def shoe(t):
    if t.face in SIDES and t.y == t.h - 1:
        return t.tone(t.level() - 1)
    if t.face == 'top' and t.y < 2:
        return t.tone(t.level() + .8)  # the toe's shine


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


def build():
    root = Part('root')
    hips = joint(root, 'hips', (0, 12, 0), (0, 17, 1))
    mh = hips.part('man_hips', (0, 0, 0))
    mh.box('seat', (-4, 4), (-1, 1), (-2, 2), 'trousers')
    mh.box('belt', (-4.5, 4.5), (1, 2), (-2.5, 2.5), 'belt')
    mh.box('buckle', (-1, 1), (.5, 2.5), (-3, -2), 'buckle', hook=buckle)
    bh = hips.part('beast_hips', (0, 0, 0))
    bh.box('seat', (-5, 5), (-3, 1), (-3.5, 3.5), 'trousers', hook=seam)
    bh.box('belt', (-5.5, 5.5), (1, 2), (-4, 4), 'belt')
    bh.box('buckle', (-1, 1), (.5, 2.5), (-4.6, -3.6), 'buckle', hook=buckle)
    bh.box('waist', (-5, 5), (2, 4), (-3.5, 3.5), 'fur', hook=strands)

    body = joint(hips, 'body', (0, 2, 0), (0, 3, 0), (.45, 0, 0))
    mb = body.part('man_body', (0, 0, 0))
    mb.box('shirt', (-4, 4), (0, 9), (-2, 2), 'shirt', hook=shirt_front)
    mj = body.part('man_jacket', (0, 0, 0))
    mj.box('jacket', (-4.5, 4.5), (-1, 9), (-2.5, 2.5), 'jacket', hook=jacket_front)
    bb = body.part('beast_body', (0, 0, 0))
    bb.box('belly', (-5.5, 5.5), (0, 6), (-4, 4), 'fur', hook=strands)
    bb.box('chest', (-7, 7), (5, 14), (-5, 4), 'fur', hook=strands)
    bb.box('shoulders', (-8, 8), (11, 15), (-4, 5), 'fur', hook=strands)
    for k, (x0, y0, y1, z0) in enumerate(((-1, 13, 18, 4), (-1, 9, 14, 4.5), (-1, 4, 9, 4.2))):
        bb.box(f'ridge{k}', (x0, x0 + 2), (y0, y1), (z0, z0 + 2), 'fur', hook=lock_tip, share='beast_body.ridge')
    bb.box('streak', (-8.5, -5.5), (13, 16), (-3, 3), 'fur_pale', sym=True, hook=lock_tip)
    bb.box('rag_front_r', (-6, -1), (3, 10), (-5.5, -4.5), 'shirt', hook=rag_shirt)
    bb.box('rag_front_l', (1, 6), (2, 9), (-5.5, -4.5), 'shirt', hook=rag_shirt)
    bb.box('rag_back', (-6, 6), (4, 11), (4, 5), 'shirt', hook=rag_shirt)
    bb.box('rag_collar', (-6, -3), (13, 15), (-5.5, -4.5), 'shirt', sym=True, hook=rag_shirt)

    neck = joint(body, 'neck', (0, 9, 0), (0, 14, -3), (-.75, 0, 0))
    neck.part('man_neck', (0, 0, 0)).box('neck', (-1.5, 1.5), (0, 1), (-1.5, 1.5), 'skin')
    neck.part('beast_neck', (0, 0, 0)).box('neck', (-3, 3), (-2, 4), (-3, 3), 'fur', hook=strands)
    head = joint(neck, 'head', (0, 1, 0), (0, 3, -2), (.3, 0, 0))
    mhd = head.part('man_head', (0, 0, 0))
    mhd.box('head', (-3, 3), (0, 6), (-3, 3), 'skin', hook=face)
    mhd.box('hair', (-3.5, 3.5), (4, 7), (-3.5, 3.5), 'hair', hook=hair)
    mhd.box('hair_back', (-3.5, 3.5), (1, 4), (2.5, 3.5), 'hair', hook=hair)
    mhd.box('ear', (-4, -3), (2, 4), (-.5, .5), 'skin', sym=True)
    bhd = head.part('beast_head', (0, 0, 0))
    bhd.box('skull', (-3, 3), (-1, 5), (-5, 2), 'fur', hook=skull)
    bhd.box('brow', (-3.5, 3.5), (3, 5), (-5.5, -4.5), 'fur', hook=brow)
    bhd.box('cheek', (-4, -3), (-1, 3), (-4, 0), 'fur', sym=True, hook=strands)
    bhd.box('snout', (-2, 2), (-1, 2), (-11, -5), 'fur', hook=snout)
    bhd.box('bridge', (-1.5, 1.5), (2, 3), (-10, -5), 'fur', hook=strands)
    bhd.box('nose', (-1.5, 1.5), (1, 2), (-11.6, -10.6), 'skin_dark', hook=nose)
    bhd.box('teeth', (-2, 2), (-2, -1), (-10.5, -5.5), 'teeth', hook=teeth)
    bhd.box('fang', (-2, -1), (-3, -2), (-10, -9), 'teeth', sym=True)
    bhd.box('mane', (-3, 3), (1, 5), (2, 3), 'fur', hook=lock_tip)
    jaw = joint(head, 'jaw', (0, 0, -2), (0, -1, -4))
    bj = jaw.part('beast_jaw', (0, 0, 0))
    bj.box('jaw', (-2, 2), (-2, 0), (-6, 0), 'fur', hook=jaw_bone)
    bj.box('teeth', (-2, 2), (0, 1), (-6, -1), 'teeth', hook=teeth)
    bj.box('fang', (-2, -1), (1, 2), (-5.5, -4.5), 'teeth', sym=True)
    ear_j = joint(head, 'right_ear', (-3, 4, 0), (-2, 5, -1), (-.35, 0, -.3))
    be = ear_j.part('beast_right_ear', (0, 0, 0))
    be.box('ear', (-1, 1), (0, 4), (-.5, .5), 'fur', hook=ear)
    be.box('tip', (-.5, .5), (4, 6), (-.5, .5), 'fur', hook=lock_tip)

    arm = joint(body, 'right_arm', (-5, 8, 0), (-8.5, 13, -1), (-.55, 0, .14))
    arm.part('man_right_arm', (0, 0, 0)).box('sleeve', (-3, 1), (-5, 1), (-2, 2), 'shirt')
    arm.part('man_right_jacket', (0, 0, 0)).box('sleeve', (-3.5, 1.5), (-5, 1), (-2.5, 2.5), 'jacket')
    ba = arm.part('beast_right_arm', (0, 0, 0))
    ba.box('deltoid', (-4, 2), (-3, 3), (-3, 3), 'fur', hook=strands)
    ba.box('upper', (-3, 1), (-11, -2), (-2.5, 2.5), 'fur', hook=strands)
    ba.box('sleeve', (-3.5, 1.5), (-5, -1), (-3, 3), 'shirt', hook=ragged)
    fore = joint(arm, 'right_forearm', (0, -5, 0), (-1, -11, 0), (-.3, 0, 0))
    mf = fore.part('man_right_forearm', (0, 0, 0))
    mf.box('cuff', (-3, 1), (-2, 0), (-2, 2), 'shirt')
    mf.box('forearm', (-2.5, .5), (-5, -2), (-1.5, 1.5), 'skin')
    fore.part('man_right_jacket_cuff', (0, 0, 0)).box('sleeve', (-3.5, 1.5), (-4, 0), (-2.5, 2.5), 'jacket')
    bf = fore.part('beast_right_forearm', (0, 0, 0))
    bf.box('forearm', (-2, 2), (-11, 0), (-2, 2), 'fur', hook=strands)
    bf.box('tuft', (-2.5, -1.5), (-6, -1), (-1, 2), 'fur', hook=lock_tip)
    hand = joint(fore, 'right_hand', (-1, -5, 0), (0, -11, 0))
    hand.part('man_right_hand', (0, 0, 0)).box('hand', (-1.5, 1.5), (-2, 0), (-1.5, 1.5), 'skin')
    bhn = hand.part('beast_right_hand', (0, 0, 0))
    bhn.box('palm', (-2.5, 2.5), (-3, 0), (-2, 2), 'skin_dark', hook=palm)
    bhn.box('thumb', (2, 3), (-4, -1), (-2.5, -1.5), 'skin_dark')
    bhn.box('thumb_claw', (2, 3), (-7, -4), (-2.5, -1.5), 'claw', hook=claw, share='claw_short')
    fingers = joint(hand, 'right_fingers', (0, -2, 0), (0, -3, 0), (.2, 0, 0))
    claws = joint(fingers, 'right_claws', (0, -1, 0), (0, -3, 0), (.3, 0, 0))
    bfi, bcl = fingers.part('beast_right_fingers', (0, 0, 0)), claws.part('beast_right_claws', (0, 0, 0))
    for k in range(4):
        x0 = -2.5 + k * 1.25
        bfi.box(f'finger{k}', (x0, x0 + 1), (-3, 0), (-.5, .5), 'skin_dark', share='finger')
        bcl.box(f'claw{k}', (x0, x0 + 1), (-5, 0), (-.5, .5), 'claw', hook=claw, share='claw_long')

    leg = joint(hips, 'right_leg', (-2, 0, 0), (-3.5, 0, 0), (-.45, 0, .05))
    leg.part('man_right_leg', (0, 0, 0)).box('thigh', (-2, 2), (-6, 0), (-2, 2), 'trousers', hook=seam)
    leg.part('beast_right_leg', (0, 0, 0)).box('thigh', (-3, 3), (-9, 1), (-3, 3), 'trousers', hook=seam)
    shin = joint(leg, 'right_shin', (0, -6, 0), (0, -9, 0), (1.05, 0, 0))
    ms = shin.part('man_right_shin', (0, 0, 0))
    ms.box('shin', (-2, 2), (-4, 0), (-2, 2), 'trousers', hook=seam)
    ms.box('shoe', (-2, 2), (-6, -4), (-3, 2), 'shoe', hook=shoe)
    bs = shin.part('beast_right_shin', (0, 0, 0))
    bs.box('shin', (-2, 2), (-8, 0), (-2, 2), 'fur', hook=strands)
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
    im = M.draw(root)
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

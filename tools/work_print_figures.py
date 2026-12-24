"""Work print, 0.4.830: the suit on its form, the bare form, and the House's camera on its tripod (docs/WORK_PRINT_0_4_203.md).

They were boxes of one color each and stood no higher than the counter. Here each is drawn as what it is, a pixel of its sheet to a
pixel of the model: the suit of sewn sacking with its hood, its empty trouser legs and its gloves; the canvas form under it with its
seams, its waist and its iron foot; the camera with its two film magazines, lens, finder and door; the tripod of ash and steel. The suit
as it is worn, folded, and the camera as it is carried are drawn with the same cloth and the same metal. draw_work_print_art.py writes
all of it out with the rest of the shop.

A figure stands in one cell and reaches into the one above, where WorkPrintBlock's own unseen stage keeps its place.
"""
import random
from PIL import Image
from draw_cold_room_art import rgb, shade
from redrawn import FACES, NS, Sheet, art, model, part

HOME = 'block/work_print/'
SACKING, SEAM, THREAD, ROPE = '#7f6a48', '#33281a', '#b9a678', '#b7a47d'
GLOVE, BOOT = '#2f2722', '#2a211a'
CANVAS, TAPE = '#c4b594', '#a39270'
IRON, STEEL, BLACK = '#2f3136', '#8b9098', '#232428'
ASH, WALNUT = '#96784d', '#5c4230'
# The cloth's own colors from light to dark, the seam and its thread, and the cloths of its patches.
SEWN = {'L': '#9c8560', 'l': '#8d7753', 'm': '#7f6a48', 'd': '#6c593b', 'D': '#57472f', 's': SEAM, 't': THREAD, 'T': '#a08d62', 'e': '#4d3e29', 'E': '#3b2e1e', 'p': '#6f6c57', 'q': '#625f4c'}
FORM = {'W': '#dccfb0', 'w': '#d0c2a1', 'c': '#c4b594', 'k': '#b3a380', 'K': '#9c8c6a', 'S': '#a39270', 'T': '#85765a', 'b': '#8b7350', 'B': '#a48c66', 'o': '#6e6047'}


def bump(im, x, y, k):
    """One pixel lighter or darker by k, if it is there and drawn."""
    if 0 <= x < im.width and 0 <= y < im.height:
        r, g, b, a = im.getpixel((x, y))
        if a:
            im.putpixel((x, y), (*shade((r, g, b), k)[:3], a))


def dot(im, x, y, c):
    if 0 <= x < im.width and 0 <= y < im.height:
        im.putpixel((x, y), (*(rgb(c) if isinstance(c, str) else c)[:3], 255))


def clear(im, *spots):
    for x, y in spots:
        im.putpixel((x, y), (0, 0, 0, 0))


# ------------------------------------------------------------------------------------------------ cloth
def sacking(w, h, seed, folds, base=SACKING, foot=-10):
    """Sewn sacking: folds that wander as they come down, a thick thread here and there, darker toward the foot."""
    rnd = random.Random(seed); im = Image.new('RGBA', (w, h)); lean = 0
    for y in range(h):
        if y and rnd.random() < .14:
            lean = max(-1, min(1, lean + rnd.choice((-1, 1))))
        for x in range(w):
            k = folds[min(len(folds) - 1, max(0, x + lean))] + rnd.randint(-1, 1) + round(foot * y / max(1, h - 1))
            im.putpixel((x, y), shade(base, k))
    for _ in range(w * h // 32):
        x, y = rnd.randrange(w), rnd.randrange(h)
        for i in range(2):
            bump(im, x + i, y, 7)
    return im


def seam(im, x, rows, first=1, step=3):
    """A seam down the cloth, pulled together with coarse thread."""
    for y in rows:
        dot(im, x, y, SEAM); bump(im, x + 1, y, -10)
    for y in list(rows)[first::step]:
        for i in (-1, 0, 1):
            dot(im, x + i, y, THREAD if i else '#a89668')
    return im


def patch(im, x, y, w, h, cloth):
    """A piece of another cloth let in, its stitches at the corners and along the sides."""
    for j in range(h):
        for i in range(w):
            dot(im, x + i, y + j, shade(cloth, (3 if (i + j) % 2 else -3) - 3 * j))
    for i in range(w):
        bump(im, x + i, y + h, -16)
    for i, j in ((-1, 0), (w, h - 1), (0, -1), (w - 1, h)):
        dot(im, x + i, y + j, THREAD)
    return im


BODY = (-20, -5, 7, 3, -9, 8, 1, -17)
SIDE = (-14, 4, -4, -16)


def body(side, w=8, h=12):
    if side == 'front':
        return art("""
            DdddsddD
            dlltstld
            dLLmsmLd
            lLlmspqp
            dLlmsqpT
            dlltsppq
            dlmmsmld
            DmdmsdmD
            DldlsdlD
            dLdtstLd
            dlmmsmld
            DmdmsdmD""", SEWN)
    if side == 'back':
        im = seam(sacking(w, h, 612, (-18, 4, 13, 2, -4, 9, 0, -20)), 3, range(h), 1, 4)
        return patch(im, 5, 3, 2, 3, '#84583c')
    return sacking(w, h, 613 if side == 'left' else 614, (-14, 8, 0, -16))


def hem(w, seed):
    """The jacket's lower edge, come apart: threads of uneven length."""
    im = sacking(w, 3, seed, (-8, 2, -4, 4, -10, 0), foot=-14); rnd = random.Random(seed)
    for x in range(w):
        n = rnd.choice((0, 0, 1, 1, 2))
        clear(im, *[(x, 2 - i) for i in range(n)])
    return im


def hood(side):
    if side == 'front':
        # No face: only the seam, a brow with nothing under it, and two stains, low and too far apart.
        return art("""
            dlLtstld
            dLLmsmLd
            lLLmsmLl
            dlltstld
            eEdmsmEe
            demmsmed
            dmmtstmd
            DdDDsDdD""", SEWN)
    if side == 'back':
        im = seam(sacking(8, 8, 622, (-22, 4, 14, 2, -2, 10, 0, -22), foot=-22), 3, range(8), 1, 3)
        return patch(im, 5, 1, 2, 3, '#6f6c57')
    if side == 'top':
        return art("""
            dmlmslmd
            mlLtstlm
            lLLmsLLm
            mLLmsLlm
            mlLtstlm
            lLLmsLLl
            mlLmsLlm
            dmltstmd""", SEWN)
    return sacking(8, 8, 624 if side == 'left' else 625, (-16, 0, 12, 6, -4, 9, 2, -18) if side == 'left' else (-18, 2, 10, -3, 5, 13, 0, -16), foot=-22)


def crown(w, h, seed):
    return sacking(w, h, seed, (-4, 6, 10, 6, 8, -2), foot=0)


def rope(w, h, seed=0):
    """Rope, its strands aslant."""
    im = Image.new('RGBA', (w, h))
    for y in range(h):
        for x in range(w):
            im.putpixel((x, y), shade(ROPE, (14, -4, -30)[(x + 2 * y + seed) % 3]))
    return im


def sleeve(w, h, seed, tail=True):
    """A sleeve too long for anybody, creased where an elbow would be and again below it, bound at the cuff."""
    im = sacking(w, h, seed, (-8, 8, 3, -12)[:w] if w > 3 else (-3, 8, -10), foot=-10)
    for y in (4, 9):
        for x in range(w):
            bump(im, x, y + (x if seed % 2 else w - 1 - x), -13); bump(im, x, y + 1 + (x if seed % 2 else w - 1 - x), 6)
    if tail:
        for x in range(w):
            dot(im, x, h - 1, THREAD if x % 2 else '#8f7c55')
    return im


def leather(w, h, seed, base=GLOVE):
    rnd = random.Random(seed); im = Image.new('RGBA', (w, h))
    for y in range(h):
        for x in range(w):
            im.putpixel((x, y), shade(base, (12 if x == 0 else -4 if x == w - 1 else 3) + rnd.randint(-2, 2) - y))
    return im


def knuckles(w, h, seed):
    im = leather(w, h, seed)
    for x in range(0, w, 2):
        bump(im, x, h - 1, 22)
    for x in range(w):
        bump(im, x, 0, -10)
    return im


def finger(n, seed):
    """One finger of a glove, a joint more than a hand has."""
    im = leather(1, n, seed)
    for y in range(1, n, 2):
        bump(im, 0, y, 16)
    bump(im, 0, n - 1, -14)
    return im


def trouser(w, h, seed):
    im = sacking(w, h, seed, (-10, 8, -14) if w == 3 else (-14, 2, 7, -14), foot=-12)
    for x in range(w):
        bump(im, x, 0, -14)
    return im


def boot(w, h, seed, sole=True):
    im = leather(w, h, seed, BOOT)
    if sole:
        for x in range(w):
            dot(im, x, h - 1, shade('#15110d', 3 if x % 2 else 0))
    return im


TAG = art("""
    hs
    pp
    rr
    pq""", {'h': '#6b5b3a', 's': '#d8c698', 'p': '#d8c698', 'q': '#b9a673', 'r': '#a23a2c'})


# ------------------------------------------------------------------------------------------------ the form
def canvas(w, h, seed, round_=(-16, -3, 6, 9, 6, 2, -5, -18), foot=-6):
    """Stretched canvas over a rounded form: lighter along the middle, darker where it turns away."""
    rnd = random.Random(seed); im = Image.new('RGBA', (w, h))
    for y in range(h):
        for x in range(w):
            at = round_[round(x * (len(round_) - 1) / max(1, w - 1))]
            im.putpixel((x, y), shade(CANVAS, at + rnd.randint(-2, 2) + round(foot * y / max(1, h - 1))))
    return im


def sewn(im, spots):
    for x, y in spots:
        dot(im, x, y, TAPE)
    return im


def chest(side):
    if side == 'front':
        return art("""
            kcwWWwcK
            kSwWWwSK
            kcSbBScK
            KcSWwSkK
            KcSWwSkK
            KkSwcSKK""", FORM)
    return art("""
        kwWcSwck
        kSWoSwSK
        KwSWSScK
        KcSoSSkK
        KcSWSSkK
        KkSoSSKK""", FORM)


def waist(back=False):
    return art("""
        KcWwcK
        TSTSTS
        KcwwkK""" if not back else """
        KcWScK
        STSTST
        KcwSkK""", FORM)


def hips(side):
    return art("""
        kwSWwSck
        kwSWwSck
        KcSwcSkK
        KkSkkSKK""" if side == 'front' else """
        kwSWSSck
        kwSoSSck
        KcSwSSkK
        KkSkSSKK""", FORM)


def armhole():
    """The plate where an arm would go, and its screw."""
    im = Image.new('RGBA', (3, 4))
    for y in range(4):
        for x in range(3):
            im.putpixel((x, y), shade(WALNUT, (10 if x == 1 else -4) - 3 * y))
    dot(im, 1, 1, '#b39a62')
    return im


def wood(w, h, seed, base=WALNUT):
    rnd = random.Random(seed); im = Image.new('RGBA', (w, h))
    for x in range(w):
        k = (12 if x == w // 2 else -8 if x in (0, w - 1) else 2)
        for y in range(h):
            im.putpixel((x, y), shade(base, k + rnd.randint(-3, 3)))
    return im


def iron(w, h, seed, base=IRON, rim=True):
    """Cast iron or black enamel: a light upper edge, the rest a shade or two."""
    rnd = random.Random(seed); im = Image.new('RGBA', (w, h))
    for y in range(h):
        for x in range(w):
            im.putpixel((x, y), shade(base, rnd.randint(-2, 2) + (22 if rim and y == 0 else 8 if x == 0 else -6 if x == w - 1 else 0)))
    return im


def foot():
    """The stand's foot from above: an iron plate with a paler rim and a screw at each corner."""
    im = Image.new('RGBA', (10, 10)); rnd = random.Random(661)
    for x in range(10):
        for y in range(10):
            corner = (x < 2 or x > 7) and (y < 2 or y > 7); edge = x in (0, 9) or y in (0, 9) or (x in (2, 7) and y in (0, 1, 8, 9)) or (y in (2, 7) and x in (0, 1, 8, 9))
            im.putpixel((x, y), shade(IRON, (18 if edge else 0) + rnd.randint(-2, 2) - (0 if not corner else 0)))
    return im


def tube(h, seed, base=STEEL):
    im = Image.new('RGBA', (1, h)); rnd = random.Random(seed)
    for y in range(h):
        im.putpixel((0, y), shade(base, rnd.randint(-5, 5) - (26 if y in (0, h - 1) else 0)))
    return im


def stand(s, top):
    """The foot and the pole both looks share."""
    return [part(s, (5, 0, 3), (11, 1, 13), 'edge', north=('edge', 2, 0), south=('edge', 2, 0), up=('foot', 2, 0), down=('foot', 2, 0)),
            part(s, (3, 0, 5), (5, 1, 11), 'edge', only=('north', 'south', 'west', 'up', 'down'), up=('foot', 0, 2), down=('foot', 0, 2)),
            part(s, (11, 0, 5), (13, 1, 11), 'edge', only=('north', 'south', 'east', 'up', 'down'), up=('foot', 8, 2), down=('foot', 8, 2)),
            part(s, (6.5, 1, 6.5), (9.5, 2, 9.5), 'boss', only=('north', 'south', 'east', 'west', 'up'), up='bossup'),
            part(s, (7.5, 2, 7.5), (8.5, top, 8.5), 'pole', only=('north', 'south', 'east', 'west'))]


def metalwork(s):
    s.put('foot', foot()); s.put('edge', iron(10, 1, 662)); s.put('boss', iron(3, 1, 663, '#3c3f45')); s.put('bossup', iron(3, 3, 664, '#43464d', rim=False))
    s.put('pole', tube(10, 665, '#585c64'))


def suit():
    s = Sheet(HOME + 'suit', 48); metalwork(s)
    for side in ('front', 'back', 'left', 'right'):
        s.put('body_' + side, body(side, 8 if side in ('front', 'back') else 4)); s.put('hood_' + side, hood(side))
    s.put('hood_top', hood('top')); s.put('crown', crown(6, 6, 626)); s.put('crownside', crown(6, 1, 627)); s.put('under', sacking(8, 8, 628, (-34,) * 8, foot=0))
    s.put('hem', hem(9, 631)); s.put('hemside', hem(5, 632)); s.put('rope', rope(9, 1)); s.put('knot', rope(2, 2, 1)); s.put('end', rope(1, 4, 1)); s.put('neck', rope(7, 1, 2))
    for i in range(4):
        s.put(f'sleeve{i}', sleeve(3, 12, 633 + i))
    s.put('shoulder', crown(3, 3, 638))
    for i in range(2):
        s.put(f'hand{i}', knuckles(3, 3, 671 + i)); s.put(f'leg{i}', trouser(3, 6, 673 + i)); s.put(f'boot{i}', boot(3, 2, 675 + i)); s.put(f'bootside{i}', boot(5, 2, 677 + i))
    s.put('toe', leather(3, 5, 679, '#3a2f26'))
    for n in (3, 4):
        s.put(f'finger{n}', finger(n, 680 + n))
    s.put('tag', TAG); s.put('string', tube(2, 684, '#cbbb90'))

    def arm(x, near, far):
        """A sleeve, its glove and four fingers of uneven length."""
        out = [part(s, (x, 8, 6.5), (x + 3, 20, 9.5), near, north=near, south=far, west=near, east=far, up='shoulder', down='hand0'),
               part(s, (x, 5, 6.5), (x + 3, 8, 9.5), 'hand0', only=('north', 'south', 'east', 'west', 'down'), south='hand1', east='hand1')]
        for dx, dz, n in ((0, 0, 4), (2, 0, 3), (0, 2, 3), (2, 2, 4)):
            out.append(part(s, (x + dx, 5 - n, 6.5 + dz), (x + dx + 1, 5, 7.5 + dz), f'finger{n}', only=('north', 'south', 'east', 'west', 'down'), down=(f'finger{n}', 0, n - 1)))
        return out

    def leg(x, i):
        return [part(s, (x, 3, 6.5), (x + 3, 9, 9.5), f'leg{i}', only=('north', 'south', 'east', 'west')),
                part(s, (x, 1, 4.75), (x + 3, 3, 9.75), f'boot{i}', only=('north', 'south', 'east', 'west', 'up'), east=f'bootside{i}', west=f'bootside{i}', up='toe')]

    es = stand(s, 9) + leg(4, 0) + leg(9, 1) + arm(1, 'sleeve0', 'sleeve1') + arm(12, 'sleeve2', 'sleeve3')
    es += [part(s, (4, 9, 6), (12, 21, 10), 'body_front', south='body_back', east='body_left', west='body_right', up=('hood_top', 0, 0), down=('under', 0, 0)),
           part(s, (3.75, 8, 5.75), (12.25, 11, 10.25), 'hem', only=('north', 'south', 'east', 'west'), east='hemside', west='hemside'),
           part(s, (3.75, 12.5, 5.75), (12.25, 13.5, 10.25), 'rope', only=('north', 'south', 'east', 'west')),
           part(s, (5.5, 12, 5.25), (7.5, 14, 5.75), 'knot'),
           part(s, (5.75, 8.5, 5.4), (6.75, 12, 5.7), 'end'),
           part(s, (4.75, 20.5, 5.25), (11.25, 21.5, 10.75), 'neck', only=('north', 'south', 'east', 'west')),
           part(s, (4, 21.25, 4), (12, 29.25, 12), 'hood_front', south='hood_back', east='hood_left', west='hood_right', up='hood_top', down='under'),
           part(s, (5, 29.25, 5), (11, 30.25, 11), 'crownside', only=('north', 'south', 'east', 'west', 'up'), up='crown'),
           part(s, (13.25, 6.25, 6.2), (14.25, 8.25, 6.45), 'string', only=('north', 'south')),
           part(s, (12.75, 2.75, 6.1), (14.75, 6.75, 6.35), 'tag')]
    return s, es


def form():
    s = Sheet(HOME + 'form', 32); metalwork(s)
    s.put('chest_front', chest('front')); s.put('chest_back', chest('back')); s.put('chest_side', canvas(4, 6, 643, (-14, 0, -2, -16)))
    s.put('waist', waist()); s.put('waistside', art("""
        KckK
        STST
        KkkK""", FORM)); s.put('waistback', waist(True))
    s.put('hips_front', hips('front')); s.put('hips_back', hips('back')); s.put('hips_side', canvas(5, 4, 653, (-16, -4, 0, -6, -18), foot=-22))
    s.put('yoke', canvas(6, 1, 654, foot=0)); s.put('yokeside', canvas(3, 1, 655, (-10, 0, -10))); s.put('flat', canvas(8, 5, 656, (-6, 0, 4, 6, 6, 4, 0, -6), foot=0))
    s.put('neck', canvas(3, 2, 657, (-20, -4, -22), foot=6)); s.put('cap', wood(4, 1, 658)); s.put('captop', wood(4, 4, 659, '#6d4f39')); s.put('knob', wood(2, 2, 660, '#73543d'))
    s.put('armhole', armhole()); s.put('armrim', wood(4, 4, 666)); s.put('shade', canvas(8, 5, 667, (-46,) * 8, foot=0))
    es = stand(s, 10) + [
        part(s, (7, 8, 7), (9, 10, 9), ('knob', 0, 0), only=('north', 'south', 'east', 'west', 'down')),
        part(s, (4, 10, 5.5), (12, 14, 10.5), 'hips_front', south='hips_back', east='hips_side', west='hips_side', up='flat', down='shade'),
        part(s, (5, 14, 6), (11, 17, 10), 'waist', only=('north', 'south', 'east', 'west'), south='waistback', east='waistside', west='waistside'),
        part(s, (4, 17, 6), (12, 23, 10), 'chest_front', south='chest_back', east='chest_side', west='chest_side', up='flat', down='shade'),
        part(s, (5, 23, 6.5), (11, 24, 9.5), 'yoke', only=('north', 'south', 'east', 'west', 'up'), east='yokeside', west='yokeside', up='flat'),
        part(s, (6.5, 24, 6.5), (9.5, 26, 9.5), 'neck', only=('north', 'south', 'east', 'west')),
        part(s, (6, 26, 6), (10, 27, 10), 'cap', up='captop', down='captop'),
        part(s, (7, 27, 7), (9, 29, 9), 'knob', only=('north', 'south', 'east', 'west', 'up')),
        part(s, (3.5, 18.5, 6.5), (4, 22.5, 9.5), 'armrim', west='armhole', north=('armhole', 0, 0), south=('armhole', 0, 0), only=('north', 'south', 'west', 'up', 'down')),
        part(s, (12, 18.5, 6.5), (12.5, 22.5, 9.5), 'armrim', east='armhole', north=('armhole', 0, 0), south=('armhole', 0, 0), only=('north', 'south', 'east', 'up', 'down'))]
    return s, es


# ------------------------------------------------------------------------------------------------ the camera
def enamel(w, h, seed, base=BLACK):
    """Black crackle enamel, worn to a paler line along its edges."""
    rnd = random.Random(seed); im = Image.new('RGBA', (w, h))
    for y in range(h):
        for x in range(w):
            im.putpixel((x, y), shade(base, rnd.randint(-3, 3) + (30 if y == 0 else 14 if x in (0, w - 1) else -6 if y == h - 1 else 0)))
    return im


METAL = {'r': '#4c4f57', 'k': '#232428', 'e': '#16171a', 'l': '#34363c', 'b': '#c9a45a', 'B': '#dcbb74', 'n': '#a8843f', 'C': '#b8bcc4', 'c': '#8b9098', 'O': '#595d66', 'o': '#43464e', 'q': '#383b42', 'd': '#dad4c0', 'D': '#a8a390',
         'h': '#6e727c', 'g': '#4b4e57', 'x': '#5d6169', 'v': '#c4c8cf', 'w': '#9da2aa'}


def door(side):
    """The camera's side, nine pixels long: the film door with its plate and latch under the finder; across from it the motor's round cover and the footage counter."""
    return art("""
        rrrrrrrrr
        kkkkkkkkk
        kkkkkkkkk
        klllllllk
        kbBnkkkCk
        eeeeeeeee""" if side == 'left' else """
        rrrrrrrrr
        kkoOOokdk
        kkOwvOkDk
        kkOxwOkkk
        kkqOOqkbk
        eeeeeeeee""", METAL)


HOLES = (((1, 1), (4, 1), (4, 4), (1, 4)), ((2, 1), (4, 2), (3, 4), (1, 3)))


def magazines(turn=0):
    """The two film magazines side on: a reel's round plate each, four holes round its hub. While the camera runs they go round."""
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0)); plate = art("""
        ohhhho
        hOOOOg
        hOvwOg
        hOwxOg
        gOOOOq
        ogggqq""", METAL)
    for i, ahead in ((0, 0), (6, 1)):
        im.paste(plate, (i, 0))
        for x, y in HOLES[(turn + ahead) % 2]:
            dot(im, i + x, y, '#1d1e22')
    return im


def running():
    """The same going round: two pictures one under the other, three ticks each."""
    strip = Image.new('RGBA', (16, 32), (0, 0, 0, 0))
    for i in range(2):
        strip.paste(magazines(i), (0, 16 * i))
    return strip


def ash(w, h, seed, shoe=0):
    """A tripod's leg: ash worn pale along one edge, with a steel shoe on the lower half of it."""
    rnd = random.Random(seed); im = Image.new('RGBA', (w, h))
    for y in range(h):
        for x in range(w):
            im.putpixel((x, y), shade(ASH, (0 if w == 1 else 12 if x == 0 else -12) + rnd.randint(-5, 5)))
    for y in range(h - shoe, h):
        for x in range(w):
            dot(im, x, y, shade('#4a4d55', -10 * (y - h + shoe)))
    return im


def camera_sheet():
    s = Sheet(HOME + 'camera', 48)
    s.put('door_left', door('left')); s.put('door_right', door('right'))
    s.put('back', art("""
        iiiiii
        ibbggi
        ibbggi
        ibbbbi
        icbbri
        iiiiii""", {'i': '#383a40', 'b': '#202126', 'g': '#dad6c6', 'c': '#8b9098', 'r': '#8a2a20'}))
    s.put('front', art("""
        iiiiii
        ijssji
        ijssji
        ijssji
        ijjjji
        cccccc""", {'i': '#3c3e44', 'j': '#2b2d32', 's': '#1a1b1e', 'c': '#6c7078'}))
    s.put('top', enamel(6, 9, 703)); s.put('under', enamel(6, 9, 704, '#1a1b1e'))
    s.put('glass', art("""
        rRRr
        RabR
        RcdR
        qRRq""", {'r': '#3c3f46', 'R': '#737881', 'q': '#33353b', 'a': '#a9cbe8', 'b': '#38588a', 'c': '#223a66', 'd': '#5a3a72'}))
    s.put('barrel', art("""
        Rkw
        RkS
        RkS
        qkt""", {'R': '#737881', 'q': '#4a4d55', 'k': '#1d1e22', 'w': '#b8bcc4', 'S': '#8b9098', 't': '#5d6169'}))
    s.put('box', enamel(6, 6, 705, '#1f2024')); s.put('boxin', iron(6, 6, 706, '#141518', rim=False))
    s.put('lid', iron(3, 6, 708, '#4a4d55', rim=False)); s.put('throat', iron(3, 1, 709, '#6c7078'))
    s.put('finder', art("""
        SkkkkkkkkkS
        dKKKKKKKKKd""", {'S': '#a4a9b1', 'd': '#6c7078', 'k': '#4a4d55', 'K': '#2a2b30'}))
    s.put('findertop', art("""
        SkkkkkkkkkS
        SkkkkkkkkkS""", {'S': '#b8bcc4', 'k': '#5a5e67'}))
    s.put('eye', art("""
        aR
        Rk""", {'a': '#8fb4d8', 'R': '#2c4468', 'k': '#1b2436'})); s.put('cup', iron(3, 3, 710, '#17171a')); s.put('cupend', art("""
        ccc
        cgc
        ccc""", {'c': '#1b1b1e', 'g': '#5b7fa6'}))
    s.put('lamp', art('dD', {'d': '#5a1c16', 'D': '#3c110d'})); s.put('lit', art('lL', {'l': '#ff5a3c', 'L': '#ffb090'}))
    s.put('crank', art("""
        sS
        s.
        s.
        d.""", {'s': '#a4a9b1', 'S': '#d0d4da', 'd': '#6c7078', '.': '#8b9098'})); s.put('grip', wood(2, 2, 717))
    return s


def tripod_sheet():
    s = Sheet(HOME + 'tripod', 32)
    s.put('plate', iron(6, 1, 711, '#6c7078')); s.put('plateup', iron(6, 6, 712, '#4a4d55', rim=False)); s.put('ball', iron(3, 2, 713, STEEL)); s.put('ballup', iron(3, 3, 714, '#7b8088', rim=False))
    s.put('leg0', ash(2, 10, 715)); s.put('leg1', ash(2, 10, 716)); s.put('low', ash(1, 9, 720, 3)); s.put('clamp', iron(3, 3, 721, '#5d6169')); s.put('bar', art('ssssssgggg', {'s': '#8f949c', 'g': '#1b1b1e'})); s.put('barup', art("""
        s
        s
        s
        s
        s
        s
        g
        g
        g
        g""", {'s': '#b8bcc4', 'g': '#2a2b30'}))
    s.put('crown', wood(4, 1, 718, '#7d6340')); s.put('crownup', wood(4, 4, 719, ASH)); s.put('screw', art("""
        S
        d""", {'S': '#d0d4da', 'd': '#8b9098'}))
    return s


def tripod(s):
    """Three legs of ash that meet the floor under a steel head, and the bar the head is turned with, toward whoever stands behind it."""
    top, long_ = 16.25, 17.35

    def leg(i, axis, angle):
        """The upper half two pixels wide, a clamp, and the thinner lower half that slides out of it."""
        spin = {'origin': [8, top, 8], 'axis': axis, 'angle': angle}; sides = ('north', 'south', 'east', 'west', 'down')

        def rod(key, wide, deep, y0, y1, only=sides, **more):
            a, b = (wide, deep) if axis == 'z' else (deep, wide)
            return part(s, (8 - a / 2, y0, 8 - b / 2), (8 + a / 2, y1, 8 + b / 2), key, only=only, spin=spin, **more)
        return [rod(f'leg{i}', 2, 1.5, 7, top, down=(f'leg{i}', 0, 8)), rod('low', 1, 1, top - long_, 7, down=('low', 0, 8)),
                rod('clamp', 2.5, 2, 6.5, 8, FACES)]
    return leg(0, 'z', 22.5) + leg(1, 'z', -22.5) + leg(0, 'x', 22.5) + [
            part(s, (6, 15.5, 6), (10, 16.5, 10), 'crown', up='crownup', down='crownup'),
            part(s, (6.5, 16.5, 6.5), (9.5, 18, 9.5), 'ball', only=('north', 'south', 'east', 'west')),
            part(s, (5, 18, 5), (11, 19, 11), 'plate', up='plateup', down='plateup'),
            part(s, (7.5, 17, 9), (8.5, 18, 19), None, east='!bar', west='bar', south=('bar', 9, 0), up='barup', down='barup', spin={'origin': [8, 17.5, 9], 'axis': 'x', 'angle': 22.5})]


def screw(s):
    """What the camera is held by, seen when it is off."""
    return [part(s, (7.5, 19, 7.5), (8.5, 20, 8.5), 'screw', only=('north', 'south', 'east', 'west', 'up'))]


def camera(s, on):
    """The camera, its lens to the north: the body, the lens inside its square hood, the finder along its left, the crank on its right, the magazines on top."""
    def reel(z):
        """A magazine, round as boxes can be: a middle slice, and a shorter one before and behind it."""
        out = []
        for z0, z1, y0, y1 in ((z + 1, z + 5, 25, 31), (z, z + 1, 26, 30), (z + 5, z + 6, 26, 30)):
            e = part(s, (6.5, y0, z0), (9.5, y1, z1), 'lid', only=('up', 'down') + (('north',) if z0 == z else ()) + (('south',) if z1 == z + 6 else ()))
            e['faces']['west'] = {'uv': [z0 - 2, 31 - y1, z1 - 2, 31 - y0], 'texture': '#r'}; e['faces']['east'] = {'uv': [14 - z1, 31 - y1, 14 - z0, 31 - y0], 'texture': '#r'}
            if z1 - z0 > 1.5:
                for f in ('north', 'south'):
                    e['faces'][f] = {'uv': s.uv('lid', 3, 6, False), 'texture': '#s'}
            out.append(e)
        return out

    lamp = 'lit' if on else 'lamp'
    es = [part(s, (5, 19, 3.5), (11, 25, 12.5), 'front', south='back', west='door_left', east='door_right', up='top', down='under'),
          part(s, (6, 20, .5), (10, 24, 3.5), 'glass', only=('north', 'east', 'west', 'up', 'down'), west='barrel', east='!barrel', up=('box', 1, 1), down=('box', 1, 1)),
          # The hood round the lens: four thin walls, dark inside.
          part(s, (5, 24.5, -1.5), (11, 25, 1), 'box', down='boxin'), part(s, (5, 19, -1.5), (11, 19.5, 1), 'box', up='boxin'),
          part(s, (5, 19.5, -1.5), (5.5, 24.5, 1), 'box', only=('north', 'south', 'east', 'west'), east='boxin'), part(s, (10.5, 19.5, -1.5), (11, 24.5, 1), 'box', only=('north', 'south', 'east', 'west'), west='boxin'),
          part(s, (3.5, 22.5, 2), (5, 24.5, 13), None, north='eye', west='finder', up=None, down=None),
          part(s, (3.25, 22, 13), (5.25, 25, 14.5), 'cup', south=('cupend', 0, 0)),
          # The lamp that says it is running, one before and one behind.
          part(s, (9.75, 25, 3.75), (10.75, 26, 4.75), lamp), part(s, (5.25, 25, 11.25), (6.25, 26, 12.25), lamp),
          part(s, (11, 21.5, 8), (12, 22.5, 9), ('crank', 0, 0)), part(s, (12, 18.5, 8), (12.5, 22.5, 9), 'crank', only=('north', 'south', 'east', 'west')),
          part(s, (12.5, 18.5, 7.75), (14.5, 20, 9.25), 'grip')]
    finder = next(e for e in es if e['from'] == [3.5, 22.5, 2]); finder['faces']['up'] = {'uv': s.uv('findertop', 11, 1.5, False), 'texture': '#s', 'rotation': 90}
    if on:
        for e in es:
            if e['from'][1] == 25 and e['to'][1] == 26:
                e['shade'] = False; e['neoforge_data'] = {'block_light': 15, 'sky_light': 15}
    return es + reel(2) + reel(8)


def unseen():
    """The cell over a figure: nothing is drawn in it, and it is still part of the figure under a hand."""
    return {'textures': {'particle': NS + HOME + 'suit'}, 'elements': []}


TURNING = {'animation': {'frametime': 3}}


def on_its_tripod(on):
    """The two together: the legs from their own sheet, the reels from theirs, which moves while the camera runs."""
    legs, box = tripod_sheet(), camera_sheet(); es = tripod(legs)
    for e in es:
        for face in e['faces'].values():
            face['texture'] = '#t'
    return model(box, es + camera(box, on), particle=True, occlusion=False, render='cutout', t=NS + legs.name, r=NS + HOME + ('camera_reels_running' if on else 'camera_reels'))


def models():
    """The mannequin dressed and bare, the tripod with the camera idle, running and gone, and the cell over each."""
    out = {}
    for key, (sheet, es) in (('mannequin_0', suit()), ('mannequin_1', form())):
        out[key] = model(sheet, es, particle=True, occlusion=False, render='cutout')
    for i in range(2):
        out[f'tripod_{i}'] = on_its_tripod(bool(i))
    legs = tripod_sheet(); out['tripod_2'] = model(legs, tripod(legs) + screw(legs), particle=True, occlusion=False, render='cutout')
    out['mannequin_2'] = out['tripod_3'] = unseen()
    return out


def pictures():
    out = {sheet.name + '.png': sheet.image() for sheet in (suit()[0], form()[0], camera_sheet(), tripod_sheet())}
    out[HOME + 'camera_reels.png'] = magazines(); out[HOME + 'camera_reels_running.png'] = running()
    return out


# ------------------------------------------------------------------------------------------------ worn, folded, carried
def worn():
    """The suit on whoever wears it: the player's own net, the arms two pixels longer (client WorkPrintCostumeLayer)."""
    im = Image.new('RGBA', (64, 64), (0, 0, 0, 0))

    def box(u, v, w, h, d, sides, top, under):
        for picture, at in zip((*sides, top, under), ((u, v + d), (u + d, v + d), (u + d + w, v + d), (u + 2 * d + w, v + d), (u + d, v), (u + d + w, v))):
            im.paste(picture, at)
    box(0, 0, 8, 8, 8, (hood('right'), hood('front'), hood('left'), hood('back')), hood('top'), sacking(8, 8, 628, (-34,) * 8, foot=0))

    def belted(picture, knot=False):
        picture.paste(rope(picture.width, 1, 1), (0, 8))
        for x in range(picture.width):
            bump(picture, x, 9, -12)
        if knot:
            for x, y, c in ((5, 7, ROPE), (6, 7, '#8f7c55'), (5, 9, '#8f7c55'), (6, 9, ROPE), (5, 10, ROPE), (5, 11, '#8f7c55')):
                dot(picture, x, y, c)
        return picture
    box(16, 16, 8, 12, 4, (belted(body('right')), belted(body('front'), True), belted(body('left')), belted(body('back'))), crown(8, 4, 691), sacking(8, 4, 692, (-34,) * 8, foot=0))

    def arm(seed):
        """Eight pixels of sleeve and six of glove, the last three of them fingers. Only the two that reach past the wearer's own hand have air between them."""
        out = Image.new('RGBA', (4, 14), (0, 0, 0, 0)); out.paste(sleeve(4, 8, seed), (0, 0)); out.paste(knuckles(4, 3, seed + 10), (0, 8)); out.paste(leather(4, 3, seed + 20), (0, 11))
        dot(out, 2, 11, '#14100e'); clear(out, (2, 12), (2, 13), (0, 13))
        for x, y in ((0, 12), (1, 12), (3, 12)):
            bump(out, x, y, 16)
        return out
    box(40, 16, 4, 14, 4, [arm(734 + i) for i in range(4)], crown(4, 4, 693), leather(4, 4, 694))

    def leg(seed, inner=None):
        """A trouser leg and its boot; the column where the two legs meet lies in shadow, or they read as one."""
        out = sacking(4, 12, seed, (-12, 6, 2, -14), foot=-14); out.paste(boot(4, 3, seed + 10), (0, 9))
        for x in range(4):
            bump(out, x, 5 + x // 2, -12)
        if inner is not None:
            for y in range(12):
                bump(out, inner, y, -26)
        return out
    box(0, 16, 4, 12, 4, [leg(764), leg(765, 3), leg(766), leg(767, 0)], sacking(4, 4, 695, (-20,) * 4, foot=0), leather(4, 4, 696, '#1a1510'))
    return im


def folded():
    """The suit over an arm: the hood on top with its seam, the rest folded under the rope, a glove hanging out of it."""
    return art("""
        ................
        ....dlLlld......
        ...dLLtstLd.....
        ...lLLmsmLl.....
        ...dlltstld.....
        ...eEdmsmEe.....
        ..DdDtsstDdD....
        .dlLLlmslLLld...
        .dLLlmdsdmlLld..
        .rRrRrRrRrRrRr..
        .DmldmlmldmlmD..
        .dlLlllLLlllgg..
        .DmmmdmmmdmmGg..
        ..DDDDDDDDDDgGg.
        ............g.g.
        ............g.g.""", {**SEWN, 'r': '#cdbb91', 'R': '#93805a', 'g': '#40352d', 'G': '#2a221d'})


def carried():
    """The camera in a pack: side on, its lens to the right."""
    return art("""
        ................
        ..hhh...hhh.....
        .hkOkg.hkOkg....
        .hOvOg.hOvOg....
        .gkOkq.gkOkq....
        ..gggrRrggq.....
        .rrrrrrrrrr..oo.
        .kkoOokkdkk..kk.
        .kkOvOkkDkkcckka
        .kkoOokkkkkCCkka
        .kkkkkkbBnkcckkA
        .kkkkkkkkkk..kk.
        .eeeeeeeeee..ee.
        ...xxxxxx.......
        ....xxxx........
        ................""", {**METAL, 'R': '#c0342a', 'a': '#8fb4d8', 'A': '#38588a'})

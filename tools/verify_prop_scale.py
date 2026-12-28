#!/usr/bin/env python3
"""0.4.850: a block is drawn sixteen pixels to its side, and so is what stands on it.

A small model with a whole picture on a small side shows that picture three or four times as fine as the wall behind it, and looks as if it had
come out of another game. One whose picture is drawn out over a side larger than it has pixels for looks as strange: a pixel of the bar
stool's foot was as large as four of the floor's. This asks every side of every block model that is at least two pixels wide and two high, whether the
picture on it is ours or the game's.
Half as many again pass, twenty-four pixels to a block: a side twelve wide with a picture of sixteen on it is not seen to be finer. The other way
a side of four by four or more needs eleven to a block, along its height or its width.

Three kinds of thing may be finer, or coarser. A patch of one tone has nothing in it that could be. A thing one reads has to be read. And a few are
stretched where they are shown, or need their pixels for what is done with them. The last two are named below with their reason; a new name there is
a decision, not a way to make this pass, and a name that nothing needs anymore has to go.
"""
import json
import re
import sys
from functools import lru_cache
from pathlib import Path

from PIL import Image

ASSETS = Path(__file__).resolve().parent.parent / 'src/main/resources/assets/the_oldest_house'
MOST = 24
LEAST = 11
LEAST_SIDE = 2
BROAD_SIDE = 4
ONE_TONE = 14
READ = {
    r'block/institute_.*': 'the institute\'s notices and the numbers of its rooms',
    r'block/(letter|paper|waterline_note|review_missing_notice)': 'a letter, a page, a note, a notice',
    r'block/good_night_out/(card|club_card|menu_0|poster|fire_sign_(in|out)|club_sign_[lr])': 'the evening\'s cards, menu, posters and signs',
    r'block/other_platform/(timetable|notice_\d)': 'the timetable and the notices',
    r'block/proofrock_sign(_back)?': 'the town\'s sign',
    r'block/people/card_\w+': 'what is written on the moving boxes',
    r'block/fallow/maps_header|block/not_yet/screen_words|block/life_stage/keep_out': 'words on a rack, a screen and a door',
    r'block/work_print/till_display|block/the_list/clock_radio|block/lowry/dash_clock(_night)?|block/people/clock_face': 'figures and hands that tell something',
    r'block/pell/tin_front': 'the number on the letterbox',
    r'block/house_read/hall_carving': 'two words a child has cut into the door',
    r'block/stanley/party': 'a photograph',
}
OTHER = {
    r'block/bar/dartboard_face': 'one throws at its rings and its numbers (docs/DARTS_0_4_415.md)',
    r'block/night_collection/truck_\w+': 'a display stretches each of the truck\'s parts to its size',
    r'block/(cottage/chessboard|review_chess)': 'a square of the board is one pixel',
    r'minecraft:block/black_concrete': 'black all over; the game\'s own pictures are not at hand here to ask',
}
MEANT = {**READ, **OTHER}


@lru_cache(None)
def model(name):
    path = ASSETS / 'models' / (name + '.json')
    return json.loads(path.read_text(encoding='utf-8')) if path.is_file() else None


def ours(name):
    return name.split(':', 1)[1] if name.startswith('the_oldest_house:') else None


def resolved(name):
    """The pictures a model ends up with and its elements; None where the shape is the game's own."""
    pictures, elements, seen = {}, None, 0
    while name and seen < 20:
        doc = model(name)
        if doc is None:
            break
        for key, value in doc.get('textures', {}).items():
            pictures.setdefault(key, value if isinstance(value, str) else value.get('sprite', ''))
        if elements is None and 'elements' in doc:
            elements = doc['elements']
        name, seen = ours(doc.get('parent', '')), seen + 1
    return pictures, elements


def picture_of(pictures, value):
    for _ in range(10):
        if not value or not value.startswith('#'):
            break
        value = pictures.get(value[1:])
    return ours(value) or value if value else None


@lru_cache(None)
def frame(name):
    """The first frame of a picture of ours, or None where there is no such file."""
    path = ASSETS / 'textures' / (name + '.png')
    if not path.is_file():
        return None
    im = Image.open(path).convert('RGBA')
    w, h = im.size
    moving = path.with_name(path.name + '.mcmeta')
    if moving.is_file():
        how = json.loads(moving.read_text(encoding='utf-8')).get('animation', {})
        w, h = (how.get('width', w), how.get('height', h)) if 'width' in how or 'height' in how else (min(w, h), min(w, h))
    return im.crop((0, 0, w, h))


@lru_cache(None)
def one_tone(name, box):
    """Whether the patch of the picture that is shown has nothing to tell apart in it."""
    im = frame(name)
    x0, y0, x1, y1 = box
    patch = im.crop((int(x0), int(y0), max(int(x0) + 1, -int(-x1 // 1)), max(int(y0) + 1, -int(-y1 // 1))))
    seen = [p[:3] for _, p in patch.getcolors(patch.width * patch.height) if p[3] > 25]
    return not seen or max(max(c) - min(c) for c in zip(*seen)) <= ONE_TONE


def main():
    fine, coarse, sides, models, needed = {}, {}, 0, 0, set()
    for path in sorted((ASSETS / 'models/block').rglob('*.json')):
        name = str(path.relative_to(ASSETS / 'models').with_suffix(''))
        pictures, elements = resolved(name)
        models += 1
        shown = []
        if elements is None:
            # The game's own shapes lay a picture on a whole block, one to one.
            for key, value in pictures.items():
                if key != 'particle':
                    shown.append((key, picture_of(pictures, value), 16, 16, (0, 0, 16, 16)))
        for element in elements or ():
            dx, dy, dz = (abs(element['to'][i] - element['from'][i]) for i in range(3))
            for side, face in element.get('faces', {}).items():
                w, h = (dx, dy) if side in ('north', 'south') else (dz, dy) if side in ('east', 'west') else (dx, dz)
                if face.get('rotation', 0) % 180:
                    w, h = h, w
                shown.append((side, picture_of(pictures, face.get('texture')), w, h, tuple(face.get('uv') or (0, 0, w, h))))
        for side, picture, w, h, (u0, v0, u1, v1) in shown:
            if not picture or min(w, h) < LEAST_SIDE:
                continue
            theirs = ':' in picture
            im = None if theirs else frame(picture)
            if im is None and not theirs:
                continue
            sides += 1
            wide, high = (16, 16) if theirs else im.size
            across, down = abs(u1 - u0) * wide / w, abs(v1 - v0) * high / h
            most = max(across, down)
            if most <= MOST + .01 and (most >= LEAST - .01 or min(w, h) < BROAD_SIDE):
                continue
            meant = [p for p in MEANT if re.fullmatch(p, picture)]
            needed.update(meant)
            if meant:
                continue
            box = (min(u0, u1) * wide / 16, min(v0, v1) * high / 16, max(u0, u1) * wide / 16, max(v0, v1) * high / 16)
            if theirs or not one_tone(picture, box):
                (fine if most > MOST else coarse).setdefault(picture, []).append((most, name, side, w, h))
    for picture, where in sorted(fine.items(), key=lambda kv: -max(kv[1])[0]) + sorted(coarse.items(), key=lambda kv: min(kv[1])[0]):
        most, name, side, w, h = (max if picture in fine else min)(where)
        print(f'{picture}: {most:.0f} pixels to a block on {name}, {side} ({w:g} by {h:g})' + (f' and {len(where) - 1} other sides' if len(where) > 1 else ''))
    if fine or coarse:
        sys.exit(f'{len(fine)} pictures are shown finer than the blocks around them and {len(coarse)} coarser. Draw them at sixteen pixels to a block (tools/redrawn.py)')
    if len(needed) < len(MEANT):
        sys.exit('these may be finer or coarser and no longer are, so take them off the list: ' + ', '.join(p for p in MEANT if p not in needed))
    print(f'{sides} sides of {models} block models show their pictures as fine as the blocks around them')


if __name__ == '__main__':
    main()

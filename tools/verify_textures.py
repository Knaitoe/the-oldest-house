"""Decode every shipped PNG and validate every chunk, including bytes after IDAT.

Minecraft's native decoder rejects malformed trailing chunks that permissive image
viewers accept. The 0.4.29 rug and wardrobe were two such files.
"""
from pathlib import Path
import json
import struct
import zlib
from PIL import Image

root = Path(__file__).resolve().parents[1] / 'src/main/resources/assets/the_oldest_house/textures'
count = 0
uneven = []
for path in sorted(root.rglob('*.png')):
    raw = path.read_bytes()
    assert raw[:8] == b'\x89PNG\r\n\x1a\n', path
    offset = 8
    ended = False
    while offset < len(raw):
        assert offset + 12 <= len(raw), f'{path}: truncated chunk'
        size = struct.unpack('>I', raw[offset:offset + 4])[0]
        end = offset + 12 + size
        assert end <= len(raw), f'{path}: truncated payload'
        kind = raw[offset + 4:offset + 8]
        payload = raw[offset + 4:offset + 8 + size]
        crc = struct.unpack('>I', raw[offset + 8 + size:end])[0]
        assert zlib.crc32(payload) & 0xffffffff == crc, f'{path}: bad {kind!r} CRC'
        offset = end
        if kind == b'IEND':
            assert size == 0 and offset == len(raw), f'{path}: bytes after IEND'
            ended = True
            break
    assert ended, f'{path}: missing IEND'
    with Image.open(path) as image:
        image.load()
        assert image.width > 0 and image.height > 0, path
        # 0.4.826: the game draws a block farther off from a copy of its picture halved up to four times. One of 1254 pixels cannot be
        # halved evenly: its edge falls inside a pixel, and the film set's floor and the club's walls showed pale seams between blocks.
        if path.relative_to(root).parts[0] in ('block', 'item'):
            odd = [side for side in image.size if side >= 16 and side % 16]
            if odd: uneven.append(f'{path.relative_to(root)} {image.width}x{image.height}')
    count += 1
assert not uneven, 'These cannot be halved four times over: ' + ', '.join(uneven)
print(f'Decoded {count} native PNG textures; all chunk CRCs valid, and every block and item picture halves evenly.')

# 0.4.832: from 0.4.827 on the rugs of Bly's manor lay on their floors as streaks: the hem's strip, one row of the picture, had been given to
# the whole of their tops. No side eight pixels wide and high that can be seen from above or beside shows one row or column of a pattern
# drawn out over all of it.
models = root.parent / 'models'
known, pictures = {}, {}


def model(name):
    if name not in known:
        space, _, path = name.rpartition(':')
        file = models / f'{path}.json'
        known[name] = json.loads(file.read_text(encoding='utf-8')) if space == 'the_oldest_house' and file.exists() else {}
    return known[name]


def materials(document, depth=0):
    parent = document.get('parent')
    found = materials(model(parent), depth + 1) if parent and depth < 9 else {}
    return {**found, **document.get('textures', {})}


def picture(name):
    if name not in pictures:
        space, _, path = name.rpartition(':')
        file = root / f'{path}.png'
        pictures[name] = Image.open(file).convert('RGBA') if space == 'the_oldest_house' and file.exists() else None
        if pictures[name] and file.with_name(file.name + '.mcmeta').exists():
            pictures[name] = pictures[name].crop((0, 0, pictures[name].width, min(pictures[name].size)))
    return pictures[name]


drawn = 0
streaked = []
for path in sorted(models.rglob('*.json')):
    document = json.loads(path.read_text(encoding='utf-8'))
    named = materials(document) if document.get('elements') else {}
    for element in document.get('elements', []):
        wide, high, deep = (b - a for a, b in zip(element['from'], element['to']))
        for side, face in element['faces'].items():
            drawn += 1
            if side == 'down' or 'uv' not in face:
                continue
            across, down = (wide, deep) if side == 'up' else (wide, high) if side in ('north', 'south') else (deep, high)
            if min(across, down) < 8:
                continue
            name = face['texture']
            while name.startswith('#'):
                name = named.get(name[1:], '')
            image = picture(name)
            if not image:
                continue
            (left, right), (top, bottom) = (sorted((face['uv'][i] * size / 16, face['uv'][i + 2] * size / 16)) for i, size in enumerate(image.size))
            if (bottom - top <= 1.01 and right - left >= 8) or (right - left <= 1.01 and bottom - top >= 8):
                strip = image.crop((int(left), int(top), max(int(left) + 1, round(right)), max(int(top) + 1, round(bottom))))
                if len(strip.getcolors()) > 1:
                    streaked.append(f'{path.relative_to(models).with_suffix("")} {side}')
assert not streaked, 'One row of a pattern is drawn out over the whole of these sides: ' + ', '.join(streaked)
print(f'Looked at {drawn} sides of the models; none is one row of its picture drawn out over all of it.')

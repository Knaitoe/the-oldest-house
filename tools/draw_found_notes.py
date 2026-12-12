#!/usr/bin/env python3
"""Ten found papers, using the House's existing bitmap fonts and paper helpers.

Art only: does not register blocks, change note selection, or place papers.
python3 tools/draw_found_notes.py [--check] [--preview]
The JSON beside the review sheets is the text and layout source.
"""
import argparse
import json
import random
from pathlib import Path

from PIL import Image, ImageDraw
import draw_horror_art as paper
from generate_writing_fonts import GLYPHS

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / 'src/main/resources/assets/the_oldest_house'
ART = ROOT / 'art/found_notes'
SOURCE = ART / 'notes.json'
INK = '#34353c'


class Lettering:
    """Read the packaged bitmap provider, without regenerating anyone's fonts."""
    def __init__(self, name):
        self.name = name
        self.tiles = {}
        if name == 'print':
            for ch, pattern in GLYPHS.items():
                rows = pattern.split('/')
                tile = Image.new('RGBA', (max(map(len, rows)), 9))
                for y, row in enumerate(rows):
                    for x, bit in enumerate(row):
                        if bit == '1':
                            tile.putpixel((x, y), (255, 255, 255, 255))
                self.tiles[ch] = tile
        else:
            definition = json.loads((ASSETS / f'font/{name}.json').read_text())
            provider = next(p for p in definition['providers'] if p['type'] == 'bitmap')
            atlas = Image.open(ASSETS / 'textures' / provider['file'].split(':')[1]).convert('RGBA')
            cw, ch = atlas.width // 16, atlas.height // len(provider['chars'])
            for y, row in enumerate(provider['chars']):
                for x, char in enumerate(row):
                    tile = atlas.crop((x*cw, y*ch, (x+1)*cw, (y+1)*ch))
                    self.tiles[char] = tile.resize((8, 9), Image.Resampling.NEAREST)

    def advance(self, char):
        if char == ' ':
            return 4
        assert char in self.tiles, (self.name, char)
        bounds = self.tiles[char].getbbox()
        return bounds[2] + 1 if bounds else 3

    def width(self, text):
        return sum(self.advance(c) for c in text)

    def line(self, im, text, x, y, color):
        for char in text:
            if char != ' ':
                tile = self.tiles[char]
                ink = Image.new('RGBA', tile.size, color)
                ink.putalpha(tile.getchannel('A'))
                assert x >= 16 and y >= 12 and x + tile.width <= 240 and y + 9 <= 244, (text, x, y)
                im.alpha_composite(ink, (x, y))
            x += self.advance(char)
        return x


FONTS = {}


def font(name):
    if name not in FONTS:
        FONTS[name] = Lettering(name)
    return FONTS[name]


def write(im, group):
    face = font(group.get('hand', 'reply1'))
    x, y = group['at']
    start = x
    width = group.get('width', 200)
    spacing = group.get('leading', 12)
    for paragraph in group['text'].split('\n'):
        if not paragraph:
            y += spacing
            continue
        line = ''
        for word in paragraph.split(' '):
            assert face.width(word) <= width, word
            if line and face.width(line + ' ' + word) > width:
                face.line(im, line, start, y, group.get('ink', INK))
                y += spacing
                line = word
            else:
                line += (' ' if line else '') + word
        if line:
            face.line(im, line, start, y, group.get('ink', INK))
            y += spacing
    if group.get('strike'):
        d = ImageDraw.Draw(im)
        d.line((start - 2, group['at'][1] + 4, start + face.width(group['text']) + 2,
                group['at'][1] + 3), fill=group.get('ink', INK))
    return y


def sheet(note, index):
    im = Image.new('RGBA', (256, 256))
    d = ImageDraw.Draw(im)
    box = tuple(note.get('paper', [16, 12, 240, 244]))
    d.rectangle(box, fill=note['stock'])
    rnd = random.Random(120710 + index)
    # Small clusters from the same paper palette; leave the writing field clean.
    for _ in range(42):
        x = rnd.randint(box[0] + 1, box[2] - 1)
        y = rnd.choice([box[1] + 2, box[3] - 3, rnd.randint(box[1] + 1, box[3] - 1)])
        if x > box[0] + 10 and x < box[2] - 10 and box[1] + 10 < y < box[3] - 10:
            continue
        d.line((x, y, min(x+2, box[2]), y), fill=note.get('wear', '#d4cbb6'))
    d.line((box[0], box[3], box[2], box[3]), fill=note.get('wear', '#c7bda8'))
    kind = note['kind']
    if kind in ('ruled', 'child', 'communal'):
        for y in range(42, box[3]-5, 12):
            d.line((box[0]+5, y, box[2]-5, y), fill='#ced6d7')
        d.line((32, box[1]+3, 32, box[3]-3), fill='#d5aaa4')
    if kind == 'invoice':
        d.rectangle((24, 22, 231, 45), outline='#8a969b')
        d.line((24, 62, 231, 62), fill='#aab2b4')
        d.rectangle((142, 210, 227, 231), outline='#85574e')
        font('print').line(im, 'RETURN CALL', 148, 217, '#85574e')
    if kind == 'delivery':
        d.rectangle((23, 23, 231, 46), fill='#d9be69')
        d.rectangle((24, 57, 31, 64), outline='#55565b')
        d.line((25, 60, 27, 62, 30, 58), fill='#3e495c')
        d.rectangle((24, 213, 231, 238), outline='#a7a193')
        # A warehouse's assembled-table pictogram.
        d.rectangle((31, 219, 54, 222), fill='#6e6b60')
        d.rectangle((33, 223, 35, 233), fill='#6e6b60')
        d.rectangle((50, 223, 52, 233), fill='#6e6b60')
        font('print').line(im, 'ASSEMBLED', 66, 217, '#67675f')
        font('print').line(im, 'DO NOT FLAT-PACK', 66, 229, '#67675f')
    if kind == 'lunch':
        # The reverse of a menu: a small printed school mark at the foot.
        d.line((26, 212, 230, 212), fill='#b9c4bc')
        font('print').line(im, 'PLEASE RETURN MENU ON FRIDAY', 30, 222, '#8d9c8b')
    if kind == 'shopping':
        d.rectangle((23, 19, 232, 23), fill='#b4bfb0')
        d.line((23, 24, 232, 24), fill='#86917e')
    if kind in ('ruled', 'argument'):
        # Torn spiral edge, deliberately outside the text margin.
        for y in range(23, box[3]-5, 15):
            d.rectangle((box[0], y, box[0]+3, y+4), fill=(0,0,0,0))
    if kind in ('letter', 'collection'):
        d.line((box[0]+2, 126, box[2]-2, 126), fill='#dcd3bf')
        d.line((box[0]+2, 127, box[2]-2, 127), fill='#f0eadb')
    if kind == 'joists':
        # A rough material sketch; no route map for an unbuilt room.
        for x in (48, 91, 134, 177):
            d.rectangle((x, 184, x+4, 221), outline='#726c5b')
        d.line((43, 198, 191, 198), fill='#726c5b')
        font('reply3').line(im, 'crosspieces', 61, 229, '#5b5b53')
    if kind == 'child':
        # The child has drawn a glove below the directions.
        d.line((79, 201, 79, 183, 84, 183, 84, 198, 86, 181, 91, 181, 92, 199,
                96, 184, 100, 185, 99, 205, 105, 201, 110, 205, 101, 216, 82, 216, 76, 207, 79, 201),
               fill='#526789', width=1)
    if kind == 'collection':
        d.rectangle((202, 202, 222, 216), fill='#6b8056')
        d.rectangle((204, 217, 207, 226), fill='#6d5741')
        d.rectangle((217, 217, 220, 226), fill='#6d5741')
    for group in note['writing']:
        bottom = write(im, group)
        assert bottom <= box[3] - 2, (note['id'], bottom)
    return im


def thumbnail(note, index):
    # Reuse the original 16px paper ground, keeping readable text in the GUI sheet.
    im = paper.log_page() if note['kind'] == 'invoice' else paper.listing()
    im = im.copy()
    d = ImageDraw.Draw(im)
    if note['kind'] == 'delivery':
        d.rectangle((1, 1, 14, 3), fill='#c2a34e')
    elif note['kind'] == 'child':
        d.line((3, 3, 11, 4), fill='#435c88')
        d.line((3, 6, 12, 7), fill='#435c88')
    elif note['kind'] == 'shopping':
        d.line((2, 11, 11, 10), fill='#974d42')
    elif note['kind'] == 'collection':
        d.rectangle((10, 10, 13, 13), fill='#6b8056')
    elif note['kind'] == 'letter':
        d.rectangle((1, 9, 14, 15), fill='#ede6d2')
    elif note['kind'] == 'communal':
        d.line((3, 5, 11, 5), fill='#6f4e3d')
        d.line((3, 8, 13, 8), fill='#4a6273')
    elif note['kind'] == 'argument':
        d.line((2, 2, 12, 2), fill='#3e3d3a')
    elif note['kind'] == 'joists':
        d.rectangle((2, 11, 13, 14), fill='#ded6bf')
        for x in (3, 6, 9, 12):
            d.line((x, 11, x, 14), fill='#726c5b')
    elif note['kind'] == 'lunch':
        d.line((2, 14, 12, 14), fill='#8d9c8b')
    return im


def preview(notes, sheets):
    outputs = {}
    for batch in range(2):
        board = Image.new('RGBA', (1072, 1730), '#272b2c')
        for i, note in enumerate(notes[batch*5:batch*5+5]):
            x, y = 16 + (i%2)*528, 20 + (i//2)*568
            image = sheets[note['id']].resize((512, 512), Image.Resampling.NEAREST)
            board.alpha_composite(image, (x, y))
            label = f"{batch*5+i+1:02d} / " + note['label'].upper()
            # Preview captions also use the project's glyphs.
            cap = Image.new('RGBA', (256, 20))
            font('print').line(cap, label, 16, 12, '#ded9c8')
            board.alpha_composite(cap.resize((512,40), Image.Resampling.NEAREST), (x, y+510))
        outputs[ART / f'review_0{batch+1}.png'] = board.convert('RGB')
    return outputs


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument('--check', action='store_true')
    parser.add_argument('--preview', action='store_true')
    args = parser.parse_args()
    notes = json.loads(SOURCE.read_text())
    assert len(notes) == 10 and len({n['id'] for n in notes}) == 10
    sheets = {n['id']: sheet(n, i) for i,n in enumerate(notes)}
    outputs = {}
    for i,n in enumerate(notes):
        outputs[ASSETS / f"textures/gui/found_notes/{n['id']}.png"] = sheets[n['id']]
        outputs[ASSETS / f"textures/block/found_notes/{n['id']}.png"] = thumbnail(n, i)
    if args.preview:
        outputs.update(preview(notes, sheets))
    for path, expected in outputs.items():
        if args.check:
            with Image.open(path) as actual:
                assert actual.mode == expected.mode and actual.size == expected.size
                assert actual.tobytes() == expected.tobytes(), path
        else:
            path.parent.mkdir(parents=True, exist_ok=True)
            expected.save(path, optimize=True)
    print(('Verified' if args.check else 'Drew') + f' {len(notes)} papers, {len(outputs)} images; all lettering fits.')


if __name__ == '__main__':
    main()

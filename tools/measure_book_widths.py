#!/usr/bin/env python3
"""How far every letter moves the pen, in each hand and in the game's own print: what house/BookPages measures a book's page with.

The game reads a letter's width from its font's sheet: the last column with ink in it, scaled to the height the font is drawn at and
rounded, and one pixel more. The hands are measured here the same way. The game's own sheets are not in this repository, so its print is
written down below by width; the client's font check (client/WritingFontSmoke) holds every number in the file against the game itself.

    python3 tools/measure_book_widths.py            writes data/the_oldest_house/correspondence/widths.json
    python3 tools/measure_book_widths.py --check    fails if the file is not what the sheets say
"""
import json
import sys
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
FONTS = ROOT / 'src/main/resources/assets/the_oldest_house'
DEST = ROOT / 'src/main/resources/data/the_oldest_house/correspondence/widths.json'
# minecraft:default, the letters and marks a found paper may use. Whatever is not here is taken for nine wide (house/BookPages). The section
# sign is left out on purpose: the game reads it as the start of a color code and draws neither it nor the letter after it.
PLAIN = {
    2: "!',.:;i|\u00a1\u00a6\u00b7\u0131",
    3: "`l\u00b4\u00ec\u00ed\u2018\u2019\u201a\u2022\u2032",
    4: " \"()*I[]t{}\u00a8\u00b9\u00cc\u00cd\u00ce\u00cf\u00ee\u00ef\u2010\u2011\u2039\u203a",
    5: "<>fk\u00aa\u00b0\u00b2\u00b3\u00ba\u201c\u201d\u201e\u2033",
    6: "#$%&+-/0123456789=?ABCDEFGHJKLMNOPQRSTUVWXYZ\\^_abcdeghjmnopqrsuvwxyz\u00a2\u00a3\u00a5\u00ac\u00af\u00b1\u00b5"
       "\u00bf\u00c0\u00c1\u00c2\u00c3\u00c4\u00c5\u00c7\u00c8\u00c9\u00ca\u00cb\u00d1\u00d2\u00d3\u00d4\u00d5\u00d6\u00d7\u00d8"
       "\u00d9\u00da\u00db\u00dc\u00dd\u00de\u00df\u00e0\u00e1\u00e2\u00e3\u00e4\u00e5\u00e7\u00e8\u00e9\u00ea\u00eb\u00f0\u00f1"
       "\u00f2\u00f3\u00f4\u00f5\u00f6\u00f7\u00f8\u00f9\u00fa\u00fb\u00fc\u00fd\u00fe\u00ff\u2020\u2191\u2193",
    7: "@~\u00ab\u00b6\u00bb\u00d0\u2013",
    8: "\u00a4\u00a9\u00ae\u00bc\u00bd\u00be\u2026\u2190\u2192",
    9: "\u2014",
    10: "\u00c6\u00e6\u0152\u0153",
}


def measured(name):
    """The letters a hand has a drawing of, by width; a font that only points at another is that other."""
    providers = json.loads((FONTS / f'font/{name}.json').read_text(encoding='utf-8'))['providers']
    widths = {}
    for provider in providers:
        if provider['type'] == 'space':
            for letter, wide in provider['advances'].items():
                widths.setdefault(letter, int(wide))
        elif provider['type'] == 'reference' and provider['id'].startswith('the_oldest_house:'):
            for letter, wide in measured(provider['id'].split(':')[1]).items():
                widths.setdefault(letter, wide)
        elif provider['type'] == 'bitmap':
            sheet = Image.open(FONTS / 'textures' / provider['file'].split(':')[1]).convert('RGBA').getchannel('A')
            rows = provider['chars']
            wide, high = sheet.width // len(rows[0]), sheet.height // len(rows)
            for y, row in enumerate(rows):
                for x, letter in enumerate(row):
                    if letter == '\0' or letter in widths:
                        continue
                    ink = sheet.crop((x * wide, y * high, (x + 1) * wide, (y + 1) * high)).getbbox()
                    widths[letter] = int(.5 + (ink[2] if ink else 0) * provider.get('height', 8) / high) + 1
    return widths


def grouped(widths):
    out = {}
    for letter, wide in sorted(widths.items()):
        out.setdefault(str(wide), []).append(letter)
    return {wide: ''.join(out[wide]) for wide in sorted(out, key=int)}


def table():
    plain = [letter for letters in PLAIN.values() for letter in letters]
    assert len(plain) == len(set(plain)), 'a letter of the game\'s own print stands in two groups'
    assert set(map(chr, range(32, 127))) <= set(plain), 'the game\'s own print wants all of ASCII'
    fonts = {'default': {str(wide): ''.join(sorted(letters)) for wide, letters in PLAIN.items()}}
    for path in sorted((FONTS / 'font').glob('*.json')):
        fonts[path.stem] = grouped(measured(path.stem))
    return json.dumps(fonts, ensure_ascii=False, indent=1) + '\n'


if __name__ == '__main__':
    text = table()
    if '--check' in sys.argv:
        if not DEST.exists() or DEST.read_text(encoding='utf-8') != text:
            sys.exit(f'{DEST.relative_to(ROOT)} is not what the fonts\' sheets say: run tools/measure_book_widths.py')
        print(f'{len(json.loads(text))} fonts: every letter as wide as its sheet draws it')
    else:
        DEST.write_text(text, encoding='utf-8')
        print(f'wrote {DEST.relative_to(ROOT)}')

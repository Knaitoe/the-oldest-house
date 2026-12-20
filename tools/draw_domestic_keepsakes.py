#!/usr/bin/env python3
"""The small things kept from the drawers and wardrobe tops of the four empty homes (labyrinth/DomesticSearch.java), 16x16, in
vanilla's item style: Ben's first tooth, Mara's punch card, Kit's bell clapper, Ada's blue thread, the photograph of Kit, the
unsigned birthday card, the school portrait with its proofs, and the paper pattern for a child's coat.

Each icon is drawn pixel by pixel from a grid below, one character a pixel, with its own small palette; '.' is clear.
Run with python3 from the repository root (--check compares instead of writing). Writes textures/item/<id>.png and its item
model, and checks that the names are in the language file. No other file is touched.
"""
import json
import sys
from pathlib import Path
from PIL import Image

ROOT = Path('src/main/resources/assets/the_oldest_house')
NS = 'the_oldest_house:'

NAMES = {
    'domestic_first_tooth': 'Ben’s First Tooth',
    'domestic_punch_card': 'Mara’s Punch Card',
    'domestic_bell_clapper': 'Kit’s Bell Clapper',
    'domestic_blue_thread': 'Ada’s Blue Thread',
    'domestic_kit_photograph': 'Photograph of Kit',
    'domestic_birthday_card': 'Unsigned Birthday Card',
    'domestic_school_portrait': 'School Portrait',
    'domestic_coat_pattern': 'Coat Pattern',
}


def rgba(h):
    h = h.lstrip('#')
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (255,)


ART = {
    # A milk tooth on the torn corner of its school envelope: the crown worn, one short root, a pencil mark on the paper.
    'domestic_first_tooth': ({'o': '#3a332b', 'e': '#d8c9a0', 'E': '#bfae82', 'p': '#6b6253', 'w': '#f4efe2', 'W': '#d9d2c0', 'r': '#c9a9a0'}, [
        '................',
        '................',
        '................',
        '......oooo......',
        '.....owwwwo.....',
        '....owwwwWwo....',
        '....owwwwWWo....',
        '....owWwwWWo....',
        '.....owwWWo.....',
        '..oooowrrWoooo..',
        '..oeeeorroeeEo..',
        '..oeppeooeeeEo..',
        '..oeeeeeeeeEEo..',
        '..oeepppeeeEo...',
        '..oeeeeeeEEo....',
        '..oooooooooo....',
    ]),
    # A record shop's loyalty card: a little disc printed at the head, two rows of holes punched through, one square left.
    'domestic_punch_card': ({'o': '#3a2f2a', 'c': '#e4d6b0', 'C': '#c9b98f', 'k': '#2b2622', 'r': '#b5483c', 'h': '#6f6552', 'q': '#f2e8cb'}, [
        '................',
        '................',
        '..oooooooooooo..',
        '..occcccccccCo..',
        '..ockkkccrrrCo..',
        '..okkrkkccccCo..',
        '..ockkkccrrcCo..',
        '..occcccccccCo..',
        '..ochchchchcCo..',
        '..occcccccccCo..',
        '..ochchchcqcCo..',
        '..occcccccccCo..',
        '..oCCCCCCCCCCo..',
        '..oooooooooooo..',
        '................',
        '................',
    ]),
    # The brass striker out of a bicycle bell: a round head on a bent spring arm, worn bright where it struck.
    'domestic_bell_clapper': ({'o': '#3d2e14', 'b': '#c9a24a', 'B': '#a37f32', 'h': '#f0d98a', 'd': '#7a5c22', 's': '#8c8f94', 'S': '#5f6368'}, [
        '................',
        '................',
        '..........ooo...',
        '.........obhbo..',
        '........obhbbBo.',
        '........obbbBBo.',
        '........oBbBBdo.',
        '.........oBBdo..',
        '........oSooo...',
        '.......oSso.....',
        '......oSso......',
        '.....oSso.......',
        '..oooSso........',
        '.oSsssso........',
        '.oSSooo.........',
        '..oo............',
    ]),
    # A paper twist of thread: the paper screwed shut at both ends, a few turns of thread showing where it has come open.
    'domestic_blue_thread': ({'o': '#3a332b', 'p': '#e6dcc2', 'P': '#c8bc9c', 't': '#4f78b8', 'T': '#2f5290', 'l': '#8fb0e0'}, [
        '................',
        '................',
        '............oo..',
        '...........opo..',
        '..........opPo..',
        '.....oooooPPo...',
        '....opppppPo....',
        '...opptltppPo...',
        '...optlttTpPo...',
        '...opttTtTpPo...',
        '...oppTtTppPo...',
        '....oPppppPo.t..',
        '...oPPooooo..t..',
        '..opPo......t...',
        '..opo......tt...',
        '..oo............',
    ]),
    # A snapshot with a white border: a small figure upright on a bicycle, both arms out, the road going off behind.
    'domestic_kit_photograph': ({'o': '#2b2622', 'w': '#ece6d6', 'W': '#cfc7b2', 's': '#b9c4c9', 'g': '#8d9a8a', 'r': '#6f6a5f', 'k': '#33302b', 'f': '#d6b89a'}, [
        '................',
        '..oooooooooooo..',
        '..owwwwwwwwwWo..',
        '..owssssssssWo..',
        '..owsssffsssWo..',
        '..owsskkkkksWo..',
        '..owssskkkssWo..',
        '..owgggkkgggWo..',
        '..owggkgkkggWo..',
        '..owgkrkgkrkWo..',
        '..owgkkkgkkkWo..',
        '..owrrrrrrrrWo..',
        '..owwwwwwwwwWo..',
        '..oWWWWWWWWWWo..',
        '..oooooooooooo..',
        '................',
    ]),
    # A folded card standing a little open: a cake with one candle on the front, the inside left blank.
    'domestic_birthday_card': ({'o': '#3a2f2a', 'c': '#f0e6cf', 'C': '#d3c6a8', 'i': '#fbf6e8', 'k': '#c98a8a', 'K': '#a86a6a', 'y': '#e8c65a', 'f': '#e07a3a', 'p': '#8a8372'}, [
        '................',
        '................',
        '...oooooooo.....',
        '...occcccccoo...',
        '...occcfcccoio..',
        '...occcycccoio..',
        '...occcycccoio..',
        '...ockkkkkcoio..',
        '...ocKkkkKcoio..',
        '...ockkkkkcoio..',
        '...occccccCoio..',
        '...ocpppccCoio..',
        '...occccCCCoio..',
        '...oooooooooio..',
        '...........ooo..',
        '................',
    ]),
    # A school portrait in its card mount, the strip of small proofs still joined along the bottom edge.
    'domestic_school_portrait': ({'o': '#2b2622', 'm': '#7a6a52', 'M': '#5c4f3c', 'b': '#9fb0bf', 'f': '#d9bb9c', 'h': '#5a4632', 's': '#e9e4d6', 'j': '#4a5a78', 'w': '#ece6d6', 'W': '#cfc7b2'}, [
        '................',
        '..oooooooooo....',
        '..ommmmmmmMo....',
        '..ombbbbbbMo....',
        '..ombbhhbbMo....',
        '..ombhffhbMo....',
        '..ombbffbbMo....',
        '..ombsjjsbMo....',
        '..ombjjjjbMo....',
        '..omMMMMMMMo....',
        '..oooooooooooo..',
        '..owbwbwbwbwWo..',
        '..owfwfwfwfwWo..',
        '..owjwjwjwjwWo..',
        '..oooooooooooo..',
        '................',
    ]),
    # Brown pattern paper folded in four: the outline of a small sleeve in dashes, a dart marked, a pin still through it.
    'domestic_coat_pattern': ({'o': '#3d2f1e', 'p': '#b99a6a', 'P': '#9a7d52', 'q': '#cfb382', 'd': '#4a3a26', 's': '#c8ccd0', 'r': '#b5483c'}, [
        '................',
        '................',
        '..ooooooooooo...',
        '..oqqqqqqqqpPo..',
        '..oqdpdpdpqpPo..',
        '..oqppppppdpPo..',
        '..oqdppppppqPo..',
        '..oqppdppdpqPo..',
        '..oqdppdpppqPo..',
        '..oqpppprspqPo..',
        '..oqdpdpdsdqPo..',
        '..oqppppppsqPo..',
        '..opppppppppPo..',
        '..oPPPPPPPPPPo..',
        '..ooooooooooo...',
        '................',
    ]),
}


def icon(palette, rows):
    assert len(rows) == 16 and all(len(r) == 16 for r in rows), [len(r) for r in rows]
    image = Image.new('RGBA', (16, 16))
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch != '.':
                image.putpixel((x, y), rgba(palette[ch]))
    return image


def outputs():
    out = {}
    for name, (palette, rows) in ART.items():
        out[ROOT / f'textures/item/{name}.png'] = icon(palette, rows)
        out[ROOT / f'models/item/{name}.json'] = json.dumps({'parent': 'minecraft:item/generated', 'textures': {'layer0': NS + 'item/' + name}}, indent=2) + '\n'
    return out


def main():
    check = '--check' in sys.argv
    bad = []
    for path, value in outputs().items():
        if isinstance(value, str):
            if check:
                if not path.exists() or path.read_text() != value:
                    bad.append(path)
            else:
                path.parent.mkdir(parents=True, exist_ok=True)
                path.write_text(value)
        else:
            if check:
                if not path.exists() or list(Image.open(path).convert('RGBA').getdata()) != list(value.getdata()):
                    bad.append(path)
            else:
                path.parent.mkdir(parents=True, exist_ok=True)
                value.save(path)
    lang = json.loads((ROOT / 'lang/en_us.json').read_text())
    for name, text in NAMES.items():
        if lang.get('item.the_oldest_house.' + name) != text:
            bad.append(f'lang: item.the_oldest_house.{name} should be {text!r}')
    if bad:
        print('\n'.join(map(str, bad)))
        sys.exit(1)


if __name__ == '__main__':
    main()

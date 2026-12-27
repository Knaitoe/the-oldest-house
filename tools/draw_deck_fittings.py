#!/usr/bin/env python3
"""What stands and hangs on the decks of the yacht in Elk Carcasses, drawn again (0.4.843): her stainless rail and the life ring on the saloon's wall.

The ring had been five striped boxes that left a square hole, and the rail a chrome gradient squeezed onto a tube one pixel thick. Here a pixel of a picture
is a pixel of the model. The rail is three tones of steel: a flat handrail that runs on over the posts without a break, a thin tube below it, and posts on
round feet. The ring is eight-sided, orange with four white bands, a line made fast across each slanting side and a loop to hang it by.

tools/generate_elk_yacht_assets.py draws the rest of the yacht. The ring has no outline to meet a hand; the rail has the one every pane of the game's has.
Run with '--check' to confirm the committed files.
"""
from boxwork import Boxwork, art, even, put
from fittings import FACING_Y
from redrawn import NS, finish, flat, tone

LIGHT, STEEL, DARK = '#d2d8d9', '#a9b1b4', '#747d82'


def rail():
    """One pixel of tube is as thin as a rail can be; it stands on the middle of its block, half a pixel to each side."""
    B = Boxwork('block/yacht_rail'); b = B.box; end = even(STEEL)

    def along(base):
        """The handrail from the middle of a block to its edge; the last pixel before the post is the socket it sits in."""
        def paint(w, h):
            im = flat(w, h, base, f'rail {base}', 1)
            for x in range(w):
                for y in range(h):
                    if (y == 0 if h > w else x == 0):
                        put(im, x, y, tone(base, -26))
            return im
        return paint
    top = along(LIGHT)
    west = along(STEEL)(7, 1)
    B.piece('models/block/yacht_rail_post.json', [
        b(7, 0, 7, 9, 1, 9, even(STEEL), up=even(LIGHT), down=even(tone(STEEL, -14))),
        b(7.5, 1, 7.5, 8.5, 15, 8.5, post_tube, up=None, down=None),
        b(7, 15, 7, 9, 16, 9, even(STEEL), up=even(LIGHT), down=even(tone(STEEL, -14)))], occlusion=False)
    B.piece('models/block/yacht_rail_side.json', [
        b(7, 15, 0, 9, 16, 7, end, up=top, down=even(tone(STEEL, -14)), west=west.transpose(0), east=west, south=None),
        b(7.5, 8, 0, 8.5, 9, 7.5, end, up=even(LIGHT), down=even(tone(STEEL, -14)), south=None)], occlusion=False)
    return B


def post_tube(w, h):
    """A post: in the shadow of the handrail at its head."""
    im = flat(w, h, STEEL, 'post', 1)
    for x in range(w):
        put(im, x, 0, DARK); put(im, x, 1, tone(STEEL, -14))
    return im


def ring():
    B = Boxwork('block/life_ring'); orange, white, line = '#dd6424', '#e6e2d8', '#a8a498'
    mask = ['...xxxxxx...', '..xxxxxxxx..', '.xxxxxxxxxx.', 'xxxx....xxxx', 'xxx......xxx', 'xxx......xxx', 'xxx......xxx', 'xxx......xxx', 'xxxx....xxxx', '.xxxxxxxxxx.', '..xxxxxxxx..', '...xxxxxx...']
    face = flat(12, 12, orange, 'ring', 1)

    def on(x, y):
        return 0 <= x < 12 and 0 <= y < 12 and mask[y][x] == 'x'
    for y in range(12):
        for x in range(12):
            base = white if min(abs(x - 5.5), abs(y - 5.5)) < 1 else orange
            lit = 14 if not on(x, y - 1) or not on(x - 1, y) else -22 if not on(x, y + 1) or not on(x + 1, y) else 0
            put(face, x, y, tone(base, lit))

    def edge(w, h):
        """The bands go round."""
        im = flat(w, h, tone(orange, -8), 'edge', 1)
        for x in range(w):
            for y in range(h):
                if abs((x if w > h else y) - 5.5) < 1:
                    put(im, x, y, tone(white, -10))
        return im
    # The saloon has one on its window: from inside it is seen from behind.
    W = B.whole(2, 2, 14, 14, 14, 16, edge, north=face, south=face)
    spans = [(5, 13, 11, 14), (4, 12, 12, 13), (3, 11, 13, 12), (2, 5, 5, 11), (11, 5, 14, 11), (5, 10, 6, 11), (10, 10, 11, 11), (5, 5, 6, 6), (10, 5, 11, 6), (3, 4, 13, 5), (4, 3, 12, 4), (5, 2, 11, 3)]
    e = [B.box(x0, y0, 14, x1, y1, 16, of=W) for x0, y0, x1, y1 in spans]
    for x, y, angle in ((3.5, 12.5, 45), (12.5, 12.5, -45), (3.5, 3.5, -45), (12.5, 3.5, 45)):
        e.append(B.box(x - 1.5, y - .3, 14.4, x + 1.5, y + .3, 15.2, even(line), up=even(tone(line, 12)), south=None, spin={'origin': [x, y, 15], 'axis': 'z', 'angle': angle}))
    e.append(B.box(7, 14, 15, 9, 15, 16, even(line), down=None))
    for stage in range(4):
        B.piece(f'models/block/literary_life_ring_{stage}.json', e)
    return B


def main():
    pictures, data = {}, {}
    for B in (rail(), ring()):
        data.update(B.models()); pictures[B.sheet.name] = B.sheet.image()
    side = f'{NS}block/yacht_rail_side'
    data['blockstates/yacht_rail.json'] = {'multipart': [{'apply': {'model': f'{NS}block/yacht_rail_post'}}] + [{'when': {f: 'true'}, 'apply': {'model': side, **({'y': y} if y else {})}} for f, y in FACING_Y.items()]}
    finish(__doc__, 'deck_fittings', pictures, data, "the yacht's rail and life ring")


if __name__ == '__main__':
    main()

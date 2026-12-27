"""The bedside exorcism's writing desk: a top of three boards, a rail behind the drawer, and four legs.

0.4.846: its boxes are where they were. One picture of sixteen by sixteen had been pressed onto every face of every box, so that on the legs the
grain was eight times finer than on the top; now each face wears its own piece of the desk's wood, a pixel of the picture to a pixel of the model,
in the brown of the drawer that runs in it (tools/draw_ghosts_set.py). art/inventory/redrawn/ghosts_writing_desk.json records what the picture
replaced. --check verifies everything; --sheet PATH writes a contact sheet.
"""
import json
from redrawn import A, NS, Sheet, finish, model, part, tone
from draw_ghosts_set import STATES, TURN, rect, timber

WOOD = '#6a4a2e'


def desk():
    sheet = Sheet('block/ghosts/wood', 32)
    top = timber(16, 14, 84691, WOOD, along='x')
    for y in (4, 9):                            # the joints between its three boards
        rect(top, 0, y, 15, y, WOOD, -20)
    sheet.put('top', top); sheet.put('edge', timber(16, 2, 84692, tone(WOOD, 6), along='x', rim=False))
    sheet.put('rail', timber(14, 2, 84693, tone(WOOD, -6), along='x', rim=False)); sheet.put('leg', timber(2, 13, 84694, WOOD, rim=False)); sheet.put('foot', timber(2, 2, 84695, tone(WOOD, -14), rim=False))
    legs = [part(sheet, (x, 0, z), (x + 2, 13, z + 2), 'leg', up='foot', down='foot') for x in (1, 13) for z in (2, 12)]
    boxes = [part(sheet, (0, 13, 1), (16, 15, 15), 'edge', up='top', down='top'), part(sheet, (1, 11, 12), (15, 13, 14), 'rail', east='foot', west='foot'), *legs]
    return sheet, model(sheet, boxes, True)


def states():
    """The desk's four states in the set's file. The others are tools/draw_ghosts_set.py's and stay as they are."""
    now = json.loads((A / STATES).read_text())
    for facing, y in TURN.items():
        key = f'kind=writing_desk,facing={facing}'
        assert key in now['variants'], key
        now['variants'][key] = {'model': NS + 'block/ghosts_writing_desk', 'y': y}
    return now


if __name__ == '__main__':
    sheet, drawn = desk()
    finish(__doc__, 'ghosts_writing_desk', {sheet.name: sheet.image()}, {'models/block/ghosts_writing_desk.json': drawn, STATES: states()}, 'the writing desk and its four states')

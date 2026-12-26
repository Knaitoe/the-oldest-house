#!/usr/bin/env python3
"""The number plates on the Stanley's doors (0.4.840, docs/TILES_0_4_840.md): the picture and the model of hotel_room_plaque.

The plate had been three pixels high with a molding above and below, and the number was as high as all of it: the figures ran out over the frame at the top
and the bottom, between dark specks that had been meant for screws. The plate fills the outline a hand meets now (house/HotelRoomPlaqueBlock), its brass is
plain where the number stands, and the number is three pixels high in a field of four (client/HotelRoomPlaqueRenderer draws it). A pixel of the picture is a
pixel of the model. art/inventory/redrawn/hotel_plaque.json records what it replaced; --check verifies everything.
"""
from redrawn import Sheet, finish, flat, model, part

BRASS, LIT, DIM, SIDE = '#b4863c', '#dcb055', '#84602a', '#96702f'


def plate():
    s = Sheet('block/hotel_room_plaque', 16)
    field = flat(12, 4, BRASS, 84001, 2)
    for y in range(4):
        # The plate is dished a little: its two ends turn away from the light.
        for x in (0, 11):
            field.paste(flat(1, 1, SIDE, 84010 + y + x, 2), (x, y))
    s.put('field', field)
    s.put('top', flat(12, 2, LIT, 84002, 2)); s.put('over', flat(10, 1, LIT, 84003, 2)); s.put('under', flat(10, 1, DIM, 84004, 2))
    s.put('below', flat(12, 2, DIM, 84005, 2)); s.put('side', flat(2, 4, SIDE, 84006, 2)); s.put('end', flat(2, 1, SIDE, 84007, 2))
    # The model faces south and hangs on the wall at its north side, where nobody sees it.
    seen = ('south', 'east', 'west')
    parts = [part(s, (2, 6, 0), (14, 10, 1.5), 'side', south='field', up='top', down='below', only=(*seen, 'up', 'down')),
             part(s, (3, 10, 0), (13, 11, 1.5), 'end', south='over', up='top', only=(*seen, 'up')),
             part(s, (3, 5, 0), (13, 6, 1.5), 'end', south='under', down='below', only=(*seen, 'down'))]
    return s, parts


def main():
    s, parts = plate()
    finish(__doc__, 'hotel_plaque', {s.name: s.image()}, {'models/block/hotel_room_plaque.json': model(s, parts, particle=True)}, "the Stanley's number plates")


if __name__ == '__main__':
    main()

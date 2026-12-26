"""0.4.839 (docs/UNFINISHED_CORNERS_0_4_839.md): a tile with more than one look.

A crack or a scuff drawn into a tile is in every square the tile is laid in, and what was meant for wear comes out as a pattern. So the tile itself is
drawn plain and laid the most, and what marks it lies on further pictures of its own that turn up now and then; where nothing in a picture says which way is
up, each is turned as well, and one drawing makes four. The game picks a look by the spot, so everybody sees the same one there, in old worlds too.
"""
NS = 'the_oldest_house:'
EVERY_WAY = (0, 90, 180, 270)


def looks(images, data, block, picture, plain, marked, turns=(0,)):
    """`block` is the block's id and `picture` its plain picture, which the tool has drawn already; `plain` how often it is laid; `marked` the further
    pictures, each with how often. Adds the pictures and models, and writes the block's states anew."""
    every = []
    for v, (im, often) in enumerate([(None, plain), *marked]):
        own = f'_{v}' if v else ''
        if v:
            images[f'{picture}{own}.png'] = im
            data[f'models/block/{block}{own}.json'] = {'parent': 'minecraft:block/cube_all', 'textures': {'all': f'{NS}{picture}{own}'}}
        every += [{'model': f'{NS}block/{block}{own}', **({'y': y} if y else {}), 'weight': often} for y in turns]
    data[f'blockstates/{block}.json'] = {'variants': {'': every}}

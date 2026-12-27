#!/usr/bin/env python3
"""Draws the walls between two rooms, one paper on each side (PartyWalls.java, 0.4.845).

There is no picture of its own here. Every paper keeps the looks it has, and the game picks among them on each side: a paper's face is its
picture on the side the wall faces, round both ends, and on top and foot; its back is the same picture on the one side behind. A pair of
papers is the face of the first and the back of the second. A floor over a room (OVERHEAD in the source) is the boards or tiles on top and round
the sides, and beneath them the ceiling of that room.

`--check` says whether what ships is what this draws.
"""
import json
import pathlib
import re
import sys

import redrawn

ROOT = pathlib.Path(__file__).resolve().parents[1]
ASSETS = ROOT / 'src/main/resources/assets/the_oldest_house'
JAVA = ROOT / 'src/main/java/io/github/knaitoe/theoldesthouse/labyrinth/PartyWalls.java'
NS = 'the_oldest_house:'
TURN = {'north': 0, 'east': 90, 'south': 180, 'west': 270}
# The game's own blocks that stand in such walls, and the picture they wear all around, or on their sides and at both ends.
GAMES = {'minecraft:bricks': 'bricks', 'minecraft:smooth_stone': 'smooth_stone', 'minecraft:smooth_sandstone': 'sandstone_top',
         'minecraft:chiseled_sandstone': ('chiseled_sandstone', 'sandstone_top'), 'minecraft:smooth_quartz': 'quartz_block_bottom',
         **{f'minecraft:{name}': name for name in ('white_terracotta', 'light_gray_terracotta', 'light_blue_terracotta', 'yellow_terracotta', 'oak_planks', 'spruce_planks')}}
PLAIN = {'north', 'false', '0'}


def pairs(listed_as='MEET'):
    """The papers that meet, as the source names them."""
    listed = re.search(listed_as + r'=List\.of\((.*?)\);', JAVA.read_text(encoding='utf-8'), re.S).group(1)
    found = [tuple(two.split(' ')) for two in re.findall(r'"([^"]+)"', listed)]
    assert found and all(len(two) == 2 for two in found) and len(set(found)) == len(found), found
    return found


def plain(paper):
    """A paper's name without brackets and prefixes."""
    return re.sub(r'\[kind=(\w+)]', r'_\1', paper.replace('minecraft:', ''))


def looks(paper):
    """A paper's looks: what its sides, its top and its foot show, whether they are mirrored, and how often the game picks it."""
    if paper in GAMES:
        side, end = GAMES[paper] if isinstance(GAMES[paper], tuple) else (GAMES[paper],) * 2
        return [(f'minecraft:block/{side}', f'minecraft:block/{end}', f'minecraft:block/{end}', False, 1)]
    block, _, kind = paper.rstrip(']').partition('[kind=')
    state = json.loads((ASSETS / 'blockstates' / f'{block}.json').read_text(encoding='utf-8'))['variants']
    fitting = [shown for key, shown in state.items() if all(v == kind if p == 'kind' else v in PLAIN for p, _, v in (one.partition('=') for one in key.split(',') if one))]
    assert len(fitting) == 1, (paper, len(fitting), 'states look like it')
    out = []
    for one in fitting[0] if isinstance(fitting[0], list) else fitting:
        assert 'x' not in one, (paper, 'is laid on its side')
        textures, name = {}, one['model']
        while name.startswith(NS):
            model = json.loads((ASSETS / 'models' / (name[len(NS):] + '.json')).read_text(encoding='utf-8'))
            textures = {**model.get('textures', {}), **textures}
            if 'elements' in model:  # A cube written out, one whole picture on all six sides.
                one_box, = model['elements']; worn, = {(face['texture'], *face['uv']) for face in one_box['faces'].values()}
                assert (one_box['from'], one_box['to'], worn[1:], len(one_box['faces'])) == ([0, 0, 0], [16, 16, 16], (0, 0, 16, 16), 6), (name, 'is no plain cube')
                textures['all'] = textures[worn[0][1:]]; name = 'minecraft:block/cube_all'
            else:
                name = model['parent']
        kind = name.split(':')[-1]
        side, top, foot = {'block/cube_all': ('all', 'all', 'all'), 'block/cube_mirrored_all': ('all', 'all', 'all'), 'block/cube_bottom_top': ('side', 'top', 'bottom'),
                           'block/cube_column': ('side', 'end', 'end'), 'block/cube': ('north', 'up', 'down')}[kind]
        assert kind != 'block/cube' or len({textures[s] for s in ('north', 'east', 'south', 'west')}) == 1, (paper, 'shows each side something else')
        out.append((textures[side], textures[top], textures[foot], kind == 'block/cube_mirrored_all', one.get('weight', 1)))
    return out


def cube(sides, side, top, foot, mirrored):
    """The named sides of a whole block."""
    names = {'up': '#top', 'down': '#foot'}
    faces = {s: {**({'uv': [16, 0, 0, 16]} if mirrored else {}), 'texture': names.get(s, '#side'), 'cullface': s} for s in sides}
    used = {'side': side, **({'top': top, 'foot': foot} if 'up' in sides else {}), 'particle': side}
    return {'parent': 'minecraft:block/block', 'textures': used, 'elements': [{'from': [0, 0, 0], 'to': [16, 16, 16], 'faces': faces}]}


def draw():
    data, halves = {}, {}
    for paper in sorted({p for two in pairs() for p in two}):
        for i, (side, top, foot, mirrored, weight) in enumerate(looks(paper)):
            for half, sides in (('face', ('north', 'east', 'west', 'up', 'down')), ('back', ('south',))):
                name = f'block/party_wall/{plain(paper)}_{half}_{i}'
                data[f'models/{name}.json'] = cube(sides, side, top, foot, mirrored)
                halves.setdefault((paper, half), []).append((NS + name, weight))
    for front, back in pairs():
        parts = []
        for paper, half in ((front, 'face'), (back, 'back')):
            for facing, turn in TURN.items():
                shown = [{'model': m, **({'y': turn} if turn else {}), **({'weight': w} if w > 1 else {})} for m, w in halves[paper, half]]
                parts.append({'when': {'facing': facing}, 'apply': shown if len(shown) > 1 else shown[0]})
        data[f'blockstates/wall_{plain(front)}__{plain(back)}.json'] = {'multipart': parts}
    for over, under in pairs('OVERHEAD'):
        (_, top, _, _, _), = looks(over); shown = []
        for i, (_, _, foot, mirrored, weight) in enumerate(looks(under)):
            name = f'block/party_wall/floor_{plain(over)}__{plain(under)}_{i}'
            floor, ceiling = cube(('north', 'east', 'south', 'west', 'up'), top, top, foot, False), cube(('down',), foot, foot, foot, mirrored)
            floor['elements'][0]['faces'].update(ceiling['elements'][0]['faces']); data[f'models/{name}.json'] = floor
            shown.append({'model': NS + name, **({'weight': weight} if weight > 1 else {})})
        data[f'blockstates/floor_{plain(over)}__{plain(under)}.json'] = {'variants': {'': shown if len(shown) > 1 else shown[0]}}
    return data


def used(data):
    """Only the halves a pair of papers uses."""
    laid = [one['apply'] for obj in data.values() for one in obj.get('multipart', ())] + [obj['variants'][''] for obj in data.values() if 'variants' in obj]
    asked = {part['model'] for one in laid for part in (one if isinstance(one, list) else [one])}
    return {name: obj for name, obj in data.items() if name.startswith('blockstates/') or NS + name[len('models/'):-len('.json')] in asked}


if __name__ == '__main__':
    made = used(draw())
    ships = {p.relative_to(ASSETS).as_posix() for p in [*(ASSETS / 'models/block/party_wall').glob('*.json'), *(ASSETS / 'blockstates').glob('wall_*__*.json'), *(ASSETS / 'blockstates').glob('floor_*__*.json')]}
    redrawn.finish(__doc__, 'party_walls', {}, made, 'the walls between two rooms', record=False)
    for name in sorted(ships - set(made)):
        assert '--check' not in sys.argv, ('no pair of papers needs this any more', name)
        (ASSETS / name).unlink()

"""0.4.827, the two cameras of Devil's Rock (docs/TEXTURES_0_4_827.md, docs/DEVILS_ROCK_REWORK.md).

The design asks for "the camera on its tripod facing the couch" in the living room and "a trail camera strapped to a trunk facing" the
rock. Both had been one gray box with a lens, stood on the floor in the one place and in the air beside its tree in the other.

- literary_camera_1: a camcorder with its screen folded out, on a tripod's three legs;
- literary_camera_2: the trail camera, its back against the trunk behind it and its strap round the trunk's two sides;
- literary_camera_3: the strap across the far side of the trunk, in the cell behind it.

They are stages 1 to 3 of the literary prop's camera. Stage 0 is a camera on a low stand (tools/draw_literary_props.py), for the rooms of
older worlds, where the one block stands for both.

--check verifies everything; --sheet PATH writes a contact sheet.
"""
import json
import redrawn
from redrawn import A, NS, Sheet, art, flat, part

SHELL, SHELL_D, SHELL_L = '#7d8286', '#5e6367', '#a3a8ab'
LEG, LEG_D, LEG_L = '#33363a', '#232528', '#4c5055'
OLIVE, BROWN, MOSS, DARK = '#5b6043', '#4a3e2c', '#777c56', '#262a22'
WEB, WEB_D, BUCKLE = '#3a4031', '#2d3226', '#17191a'


def camcorder():
    s = Sheet('block/devils_rock_camcorder', 32)
    s.put('left', art('''
        LLLLLLLLL
        SSSSSSSSk
        SDDDDDSSk
        SDDDDDSSk
        ddddddddk''', {'L': SHELL_L, 'S': SHELL, 'D': SHELL_D, 'd': '#4a4e52', 'k': '#26282b'}))
    # The hand strap and the maker's plate, on the side away from the screen.
    s.put('right', art('''
        LLLLLLLLL
        kSwwSSSSS
        kbbbbbbSS
        kSSSSrSSS
        kdddddddd''', {'L': SHELL_L, 'S': SHELL, 'w': '#c9cbc7', 'b': '#2b2d30', 'r': '#a1332c', 'd': '#4a4e52', 'k': '#26282b'}))
    s.put('back', art('''
        LkkL
        kkkk
        kbrk
        kbbk
        dkkd''', {'L': SHELL_L, 'k': '#26282b', 'b': '#3b3e42', 'r': '#c2362d', 'd': '#4a4e52'}))
    s.put('front', art('''
        LLLL
        SkkS
        SkkS
        SkkS
        dddd''', {'L': SHELL_L, 'S': SHELL, 'k': '#1d1f21', 'd': '#4a4e52'}))
    s.put('top', art('''
        SmmS
        SmmS
        SSSS
        SSSS
        SDDS
        SSSS
        SSrS
        SSSS
        kkkk''', {'S': SHELL_L, 'm': '#55595d', 'D': SHELL_D, 'r': '#a1332c', 'k': '#26282b'}))
    s.put('glass', art('''
        kbk
        bcB
        kBk''', {'k': '#1d1f21', 'b': '#33506a', 'B': '#22384c', 'c': '#9fc0d4'}))
    s.put('barrel', flat(3, 3, '#1f2124', 82851, 2))
    # What it sees: the couch and the wall behind it, and the red dot that says it is running.
    s.put('screen', art('''
        kkkkk
        krggk
        kgggk
        khhhk
        kkkkk''', {'k': '#1c1e20', 'r': '#d23b30', 'g': '#5f7886', 'h': '#3d5262'}))
    s.put('lid', art('''
        LLLLL
        SSSSS
        SSSSS
        SSSSS
        ddddd''', {'L': SHELL_L, 'S': SHELL, 'd': SHELL_D}))
    s.put('leg', art('\n'.join(['lk'] * 4 + ['LL'] + ['lk'] * 5 + ['LL'] + ['kk'] * 4), {'l': LEG, 'k': LEG_D, 'L': LEG_L}))
    s.put('head', flat(4, 4, LEG, 82852, 3))
    s.put('bar', art('k\nl\nl\nl\nl\nk', {'k': '#1b1c1e', 'l': LEG_L}))
    s.put('grip', art('klllkk', {'k': '#1b1c1e', 'l': LEG_L}))
    legs = [part(s, [7.5, .4, 7.5], [8.5, 15, 8.5], None, north='leg', south='leg', east='leg', west='leg', down='head',
                 spin={'origin': [8, 15, 8], 'axis': axis, 'angle': angle}) for axis, angle in (('z', 22.5), ('z', -22.5), ('x', -22.5))]
    body = [part(s, [7.25, 9, 7.25], [8.75, 15, 8.75], 'leg', up=None, down='head'),
            part(s, [6, 15, 6], [10, 16, 10], 'head'),
            part(s, [5, 15, 9], [6, 16, 15], None, up='bar', down='bar', east='grip', west='grip', south='head', spin={'origin': [6, 15.5, 9], 'axis': 'x', 'angle': 22.5}),
            part(s, [6, 16, 4], [10, 21, 13], None, north='front', south='back', east='left', west='right', up='top', down='top'),
            part(s, [6.5, 17, 2], [9.5, 20, 4], 'barrel', north='glass', south=None),
            part(s, [10, 16, 6], [15, 21, 7], None, north='lid', south='screen', east='lid', up='lid', down=('lid', 0, 4))]
    return s, legs + body


def trail_camera():
    s = Sheet('block/devils_rock_trail_camera', 32)
    ink = {'o': OLIVE, 'b': BROWN, 'm': MOSS, 'k': DARK, 'e': '#6d2a26', 'E': '#94403a', 'g': '#2f4658', 'c': '#9db8c6', 'w': '#cfcdbd', 'W': '#a9a797'}
    s.put('front', art('''
        kkkkkk
        kekEek
        kEekek
        obkkbo
        ookgkm
        bokckb
        ombbko
        owwwWm
        bwwWWo
        obomob''', ink))
    s.put('side', art('''
        omoo
        ooob
        boom
        bboo
        obmo
        oobb
        moob
        moob
        ooom
        bboo''', ink))
    s.put('top', art('''
        obooom
        oobbom
        mooboo
        ommoob''', ink))
    s.put('web', art('''
        wdwwdwwwdwwdwwwd
        dwwdwwdwwwdwwdww''', {'w': WEB, 'd': WEB_D}))
    s.put('edge', flat(1, 16, WEB_D, 82861, 2))
    s.put('buckle', art('''
        kkkk
        kwwk
        kkkk''', {'k': BUCKLE, 'w': '#4c5250'}))
    # The camera sits flat on the bark; the strap goes behind it and round the trunk, which fills the cell to the south.
    camera = [part(s, [5, 3, 12], [11, 13, 15.75], None, north='front', east='side', west='side', up='top', down='top'),
              part(s, [5, 12.4, 11], [11, 13, 12], 'top')]
    strap = [part(s, [0, 7, 15.75], [16, 9, 16], None, north='web', up='web', down='web'),
             part(s, [-.25, 7, 16], [0, 9, 32], None, west='web', up='edge', down='edge', north='edge'),
             part(s, [16, 7, 16], [16.25, 9, 32], None, east='web', up='edge', down='edge', north='edge'),
             part(s, [12, 6.5, 15.5], [16, 9.5, 15.75], None, north='buckle', up='buckle', down='buckle', west='buckle')]
    back = [part(s, [0, 7, 15.75], [16, 9, 16], None, north='web', up='web', down='web')]
    return s, camera + strap, back


def main():
    c, tripod = camcorder(); t, strapped, back = trail_camera()
    data = {'models/block/literary_camera_1.json': redrawn.model(c, tripod, 'left', occlusion=False),
            'models/block/literary_camera_2.json': redrawn.model(t, strapped, 'side', occlusion=False),
            'models/block/literary_camera_3.json': redrawn.model(t, back, 'side', occlusion=False)}
    states = json.loads((A / 'blockstates/literary_prop.json').read_text())
    for stage in range(4):
        for facing, turn in (('north', 0), ('east', 90), ('south', 180), ('west', 270)):
            states['variants'][f'facing={facing},kind=camera,stage={stage}'] = {'model': f'{NS}block/literary_camera_{stage}', 'y': turn}
    data['blockstates/literary_prop.json'] = states
    redrawn.finish(__doc__.split('\n')[0], 'rock_cameras', {s.name: s.image() for s in (c, t)}, data, "Devil's Rock's cameras", record=False)


if __name__ == '__main__':
    main()

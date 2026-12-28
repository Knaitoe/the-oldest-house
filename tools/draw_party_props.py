#!/usr/bin/env python3
"""The props of the two parties (0.4.850): Costume Night's bulbs, candy pail and radio, and Movie Night's projector, film cans, speaker, popcorn and mortars.

Each of them had a whole picture of sixteen pixels squeezed onto a face of eight or ten, so that their pixels were two or three times smaller than those of
everything around them. A pixel of the picture is a pixel of the model now. The projector's body, the speaker's cabinet and the mortars' tubes had been plain
iron and black concrete; they have metal, wood and pipe of their own. Three pictures are new for it: movie_projector_body, movie_speaker_box and
movie_mortar_top, the top and the bottom of the mortars' crate; its sides and the tubes are in movie_mortar.
The cloth under the popcorn, the popcorn itself, the ridged sides of the film cans, the rest of the two parties and every state are still told by
tools/draw_movie_night_art.py and tools/draw_costume_night_art.py. Run with --check to confirm the committed files.
"""
from redrawn import NS, Sheet, art, finish, size_of

T = NS + 'block/'
BLACK, IRON = 'minecraft:block/black_concrete', 'minecraft:block/iron_block'
SIDES = ('north', 'south', 'east', 'west')
ALL = (*SIDES, 'up', 'down')


# ------------------------------------------------------------------------------------------------ boxes
def sheet(name, **patches):
    s = Sheet('block/' + name)
    for key, im in patches.items():
        s.put(key, im)
    return s


def lies(lo, hi, face):
    """Where on its picture the game puts a face of a box: a tile laid through the block."""
    (x0, y0, z0), (x1, y1, z1) = lo, hi
    return {'north': [16 - x1, 16 - y1, 16 - x0, 16 - y0], 'south': [x0, 16 - y1, x1, 16 - y0], 'east': [16 - z1, 16 - y1, 16 - z0, 16 - y0],
            'west': [z0, 16 - y1, z1, 16 - y0], 'up': [x0, z0, x1, z1], 'down': [x0, z0, x1, z1]}[face]


def box(lo, hi, faces):
    """
    One box of a model. A face is '#name' (a picture laid through the block), ('#name', [uv]) (a place on it), or (sheet, patch[, how]): the patch as it is
    drawn, 'over' turned half around, 'mirror' left for right, 'left' and 'right' a quarter around, its upper edge to that side of the face.
    """
    out = {}
    for f in ALL:
        spec = faces.get(f, faces.get('all'))
        if spec is None:
            continue
        if isinstance(spec, str):
            out[f] = {'texture': spec, 'uv': lies(lo, hi, f)}
        elif isinstance(spec[0], str):
            out[f] = {'texture': spec[0], 'uv': spec[1]}
        else:
            s, key, how = (*spec, None)[:3]; w, h = size_of(lo, hi, f)
            u0, v0, u1, v1 = s.uv(key, *((h, w) if how in ('left', 'right') else (w, h)), False)
            out[f] = {'texture': '#' + s.name.rsplit('/', 1)[1], 'uv': {'over': [u1, v1, u0, v0], 'mirror': [u1, v0, u0, v1]}.get(how, [u0, v0, u1, v1])}
            if how in ('left', 'right'):
                out[f]['rotation'] = 270 if how == 'left' else 90
    return {'from': list(lo), 'to': list(hi), 'faces': out}


def model(sheets, elements, particle, cutout=False, **other):
    textures = {**{s.name.rsplit('/', 1)[1]: NS + s.name for s in sheets}, **other, 'particle': NS + particle.name}
    return {**({'render_type': 'minecraft:cutout'} if cutout else {}), 'textures': textures, 'elements': elements}


# ------------------------------------------------------------------------------------------------ Costume Night
def bulbs():
    """Three colored bulbs on a wire, red, yellow and green: a cube of two pixels each, lit with a glint in it, or dark."""
    lit = {'r': '#ff5c46', 'R': '#ffa08c', 'y': '#ffd660', 'Y': '#fff4b4', 'g': '#78e678', 'G': '#c4ffbe'}
    dark = {'r': '#5c3632', 'R': '#70443e', 'y': '#685c3a', 'Y': '#7c6e48', 'g': '#3a543a', 'G': '#4a684a'}
    pictures, models = [], {}
    for name, ink, rows in (('costume_bulbs', lit, '{0}{1}\n{1}{1}'), ('costume_bulbs_off', dark, '{0}{0}\n{1}{1}')):
        s = sheet(name, **{c: art(rows.format(c.upper(), c), ink) for c in 'ryg'})
        parts = [box((0, 13, 7.5), (16, 13.5, 8.5), {'all': '#wire'})]
        for c, x in zip('ryg', (1.5, 6.5, 11.5)):
            parts += [box((x + .5, 12, 7.25), (x + 1.5, 13, 8.75), {'all': '#wire'}), box((x, 10, 7), (x + 2, 12, 9), {'all': (s, c)})]
        pictures.append(s); models[name] = model([s], parts, s, wire=BLACK)
    return pictures, models


def candy_pail():
    """A plastic pail with a pumpkin's face and ribs, heaped with sweets in twists of paper."""
    ink = {'L': '#fa9632', 'o': '#ec7a18', 'd': '#d06612', 'b': '#b8560e', 'k': '#1e140a'}
    face = sheet('costume_pail_face', face=art('''
        LLLLLLLL
        okooooko
        okkookko
        oooooooo
        okokkoko
        dkkkkkkd''', ink))
    side = sheet('costume_pail_side', side=art('''
        LLLLLLLL
        oodoodoo
        oodoodoo
        oodoodoo
        oodoodoo
        ddbddbdd''', ink), under=art('''
        dddddddd
        dbbbbbbd
        dbddddbd
        dbddddbd
        dbddddbd
        dbddddbd
        dbbbbbbd
        dddddddd''', ink))
    sweets = sheet('costume_candy', heap=art('''
        LLLLLLLL
        LRrwYysL
        LrrGgyPL
        LsOggwpL
        LYoowRrL
        LyysPrrL
        LwGgpsOL
        LLLLLLLL''', {'R': '#f04a40', 'r': '#c02424', 'Y': '#ffe06a', 'y': '#e0b02c', 'P': '#7e58b4', 'p': '#553886', 'O': '#ff9a3c', 'o': '#dc6c18',
                     'G': '#58ae60', 'g': '#33783e', 'w': '#e6e0d0', 's': '#5a2c14', 'L': ink['L']}))
    parts = [box((4, 0, 4), (12, 6, 12), {'all': (side, 'side'), 'north': (face, 'face'), 'down': (side, 'under'), 'up': (sweets, 'heap', 'over')}),
             box((7.5, 6, 3.5), (8.5, 9, 4), {'all': '#dark'}), box((7.5, 6, 12), (8.5, 9, 12.5), {'all': '#dark'}), box((7.5, 8.5, 4), (8.5, 9, 12), {'all': '#dark'})]
    return [face, side, sweets], {'costume_candy_bowl': model([side, face, sweets], parts, side, dark=BLACK)}


def radio():
    """A portable radio in a walnut case: a cloth grille, a dial that glows while there is power, and a knob."""
    wood = {'L': '#8a5a36', 'w': '#6e4628', 'v': '#623d22', 'd': '#4c2f1a', 'k': '#24180f'}
    front = '''
        LLLLLLLLLL
        wccccwAAAw
        wsssswakaw
        wccccwwwww
        wsssswdkdw
        wccccwkKkw
        wsssswdkdw
        dddddddddd'''
    cloth = {**wood, 'c': '#b4a078', 's': '#8c7858', 'K': '#5a4c40'}
    lit = sheet('costume_radio_front', front=art(front, {**cloth, 'A': '#ffdc8c', 'a': '#ffc45a'}))
    off = sheet('costume_radio_front_off', front=art(front, {**cloth, 'A': '#564a36', 'a': '#463c2c'}))
    case = sheet('costume_radio_side', back=art('''
        LLLLLLLLLL
        wwwwwwwwww
        wwkkkkkkww
        wwwwwwwwww
        wwkkkkkkww
        wwwwwwwwww
        wvvwwwvvvw
        dddddddddd''', wood), side=art('''
        LLLLLL
        wvwwvw
        wvwwvw
        wvwwvw
        wvwwvw
        wvwwvw
        wvwwvw
        dddddd''', wood), top=art('''
        LLLLLLLLLL
        LwwwwwwwwL
        LvvvwwwvvL
        LwwwwwwwwL
        LwwvvvvwwL
        LLLLLLLLLL''', wood))
    models = {}
    for name, s in (('costume_radio', lit), ('costume_radio_off', off)):
        parts = [box((3, 0, 5), (13, 8, 11), {'north': (s, 'front'), 'south': (case, 'back'), 'east': (case, 'side'), 'west': (case, 'side'), 'up': (case, 'top'), 'down': (case, 'top')}),
                 box((5, 8, 7.5), (11, 9, 8.5), {'all': '#dark'}), box((11, 8, 9), (11.5, 15, 9.5), {'all': '#iron'})]
        models[name] = model([s, case], parts, case, dark=BLACK, iron=IRON)
    return [lit, off, case], models


# ------------------------------------------------------------------------------------------------ Movie Night
def projector():
    """A film projector in gunmetal: the lens on its mount, vents in the sides and the back, and two reels of film standing on it."""
    metal = {'L': '#646b71', 'm': '#464b50', 'n': '#3c4145', 'd': '#2e3235', 'k': '#17181a', 's': '#565c62'}
    face = sheet('movie_projector', front=art('''
        LLLLLLLLLL
        mmmkkkkmmm
        mmkddddkmm
        mmkddddkmm
        mmkddddkmm
        mmkddddkmm
        mmmkkkkmmm
        ssssssssss
        dddddddddd''', metal), glass=art('''
        dLLd
        LWcd
        Lcbd
        dddd''', {**metal, 'W': '#f0f6fa', 'c': '#a8c4d6', 'b': '#6e8ea6'}), barrel=art('''
        LdL
        ndn
        ndn
        ddd''', metal), above=art('''
        LLLL
        dddd
        LLLL''', metal))
    body = Sheet('block/movie_projector_body', 32)
    for key, rows in (('side', '''
        LLLLLLLLLL
        mmmmmmmmmm
        mmmmmkkkkm
        mmmmmmmmmm
        mmmmmkkkkm
        mmmmmmmmmm
        mmmmmkkkkm
        ssssssssss
        dddddddddd'''), ('back', '''
        LLLLLLLLLL
        mmmmmmmmmm
        mnnnnnnnnm
        mnkkkkkknm
        mnnnnnnnnm
        mnkkkkkknm
        mnnnnnnnnm
        ssssssssss
        dddddddddd'''), ('top', '''
        LLLLLLLLLL
        LssssssssL
        LssssssssL
        LssssssssL
        LnnnnnnnnL
        LssssssssL
        LssssssssL
        LssssssssL
        LssssssssL
        LLLLLLLLLL'''), ('under', '\n'.join(['d' * 10] * 10))):
        body.put(key, art(rows, metal))
    tin = {'K': '#5c6268', 'L': '#a4aab0', 'M': '#7c8288', 'g': '#5c6268', 'h': '#141517', 'H': '#c4c9ce', 'e': '#6a7076'}
    reel = sheet('movie_reel', large=art('''
        KLLLLK
        LghhgL
        LhHHhL
        MhHHhM
        MghhgM
        KMMMMK''', tin), small=art('''
        KLLLLK
        LghhgL
        LhHHhM
        MghhgM
        KMMMMK''', tin), edge=art('''
        KK
        ee
        ee
        ee
        ee
        KK''', tin), edge_small=art('''
        KK
        ee
        ee
        ee
        KK''', tin))

    def wheel(lo, hi, side, edge):
        return box(lo, hi, {'east': (reel, side), 'west': (reel, side), 'north': (reel, edge), 'south': (reel, edge), 'up': (reel, 'edge'), 'down': (reel, 'edge')})
    parts = [box((3, 0, 3), (13, 9, 13), {'north': (face, 'front'), 'south': (body, 'back'), 'west': (body, 'side'), 'east': (body, 'side', 'mirror'), 'up': (body, 'top'), 'down': (body, 'under')}),
             box((6, 3, 0), (10, 7, 3), {'north': (face, 'glass'), 'west': (face, 'barrel'), 'east': (face, 'barrel', 'mirror'), 'up': (face, 'above'), 'down': (face, 'above')}),
             wheel((7, 9, 2), (9, 15, 8), 'large', 'edge'), wheel((7, 9, 9), (9, 14, 15), 'small', 'edge_small')]
    return [face, body, reel], {'movie_projector': model([face, body, reel], parts, body)}


def film_cans():
    """Three flat tins of film, one on another: the round of the lid, and a paper label with a line of writing on it."""
    lid = sheet('movie_can_top', lid=art('''
        nLLLLLLn
        LmmmmmmL
        LmmmmmmL
        LmpppPmL
        LmpbbpmL
        LmppppmL
        LmmmmmmL
        nLLLLLLn''', {'L': '#8e9296', 'm': '#767a7e', 'n': '#5e6266', 'p': '#d6ccaa', 'P': '#e8e0c2', 'b': '#783c28'}))
    parts = [box(lo, hi, {'all': '#side', 'up': (lid, 'lid', 'over'), 'down': (lid, 'lid')})
             for lo, hi in (((4, 0, 4), (12, 2, 12)), ((3.5, 2, 4.5), (11.5, 4, 12.5)), ((4.5, 4, 3.5), (12.5, 6, 11.5)))]
    m = model([lid], parts, lid, side=T + 'movie_can_side'); m['textures']['particle'] = T + 'movie_can_side'
    return [lid], {'movie_film_cans': m}


def speaker():
    """A box speaker on a short post: one cone behind black cloth, a tan rail above and below, and the housing of the magnet behind."""
    ink = {'T': '#6e6756', 't': '#5a5446', 'c': '#35322e', 'C': '#46423c', 'k': '#121212', 'n': '#201f1d', 'g': '#5a554d', 'G': '#7e776a',
           'L': '#3e3c39', 'm': '#2a2927', 'd': '#1e1d1c'}
    front = sheet('movie_speaker', front=art('''
        TTTTTTTTTT
        cCcCccCcCc
        ccckkkkccc
        cCkknnkkCc
        ccknGgnkcc
        ccknggnkcc
        cCkknnkkCc
        ccckkkkccc
        cCcCccCcCc
        tttttttttt''', ink), side=art('''
        TTT
        LmL
        LmL
        LmL
        LmL
        LmL
        LmL
        LmL
        LmL
        ttt''', ink), top=art('''
        TTTTTTTTTT
        LLLLLLLLLL
        TTTTTTTTTT''', ink))
    cabinet = sheet('movie_speaker_box', back=art('''
        TTTTTTTTTT
        LgmmmmmmgL
        LmmmmmmmmL
        LmmmmmmmmL
        LmmmmmmmmL
        LmmmmmmmmL
        LmmmmmmmmL
        LmmmmmmmmL
        LgmmmmmmgL
        tttttttttt''', ink), housing=art('''
        LLLLLL
        LmmmmL
        LmmmmL
        LmmmmL
        LmmmmL
        dddddd''', ink))
    parts = [box((3, 3, 2), (13, 13, 5), {'north': (front, 'front'), 'south': (cabinet, 'back'), 'east': (front, 'side'), 'west': (front, 'side'), 'up': (front, 'top'), 'down': (front, 'top')}),
             box((5, 5, 5), (11, 11, 11), {'all': (cabinet, 'housing')}), box((7, 0, 9), (9, 6, 11), {'all': '#iron'})]
    return [front, cabinet], {'movie_speaker': model([front, cabinet], parts, front, iron=IRON)}


def popcorn():
    """A tub of popcorn in red and white stripes on the checkered cloth, standing, and lying with its corn spilled."""
    ink = {'R': '#c42824', 'r': '#a82020', 'W': '#ece8de', 'w': '#d0cabc', 'e': '#faf6ec', 'E': '#d83c34'}
    tub = sheet('movie_popcorn', stripes=art('''
        EeEe
        RWRW
        RWRW
        RWRW
        RWRW
        rwrw''', ink), under=art('''
        wwww
        wWWw
        wWWw
        wwww''', ink))
    pictures = {'cloth': T + 'movie_blanket', 'corn': T + 'movie_popcorn_top'}
    cloth = box((0, 0, 0), (16, 1, 16), {'all': '#cloth'})
    corn, edge = ('#corn', [0, 9, 4, 13]), ('#corn', [0, 10, 4, 11])
    standing = [cloth, box((6, 1, 6), (10, 6, 10), {f: (tub, 'stripes') for f in SIDES}), box((6, 6, 6), (10, 7, 10), {'all': edge, 'up': corn, 'down': corn})]
    lying = [cloth, box((5, 1, 6), (11, 5, 10), {**{f: (tub, 'stripes', 'right' if f == 'north' else 'left') for f in ('north', 'south', 'up', 'down')}, 'west': corn, 'east': (tub, 'under')}),
             box((1, 1.1, 1), (15, 1.1, 15), {'up': '#kernels'})]
    return [tub], {'movie_popcorn': model([tub], standing, tub, **pictures), 'movie_popcorn_spilled': model([tub], lying, tub, cutout=True, **pictures, kernels=T + 'movie_kernels')}


def mortars():
    """A box of firework mortars: boards with a painted red band, and three black tubes with open mouths."""
    wood = {'L': '#745438', 'm': '#5e442e', 'n': '#543c28', 'd': '#3c2a1c', 'R': '#b0241e', 'r': '#8c1c18'}
    pipe = {'l': '#3a3d42', 'h': '#2e3135', 'p': '#24262a', 'q': '#1b1d20', 'o': '#0a0a0b'}
    crate = sheet('movie_mortar', side=art('''
        LLLLLLLLLLLL
        dmmmmnnmmmmd
        dRRRRRRRRRRd
        drrrrrrrrrrd
        dmnnmmmmnnmd
        dddddddddddd''', wood), tube=art('''
        llll
        phpq
        phpq
        phpq
        phpq''', pipe), mouth=art('''
        llll
        lool
        lool
        llll''', pipe))
    boards = sheet('movie_mortar_top', top=art('''
        LLLLLLLLLLLL
        mmmmnnnmmmmm
        dddddddddddd
        LLLLLLLLLLLL
        mmnnnmmmmnnm
        dddddddddddd
        LLLLLLLLLLLL
        mmmmmmnnnmmm
        dddddddddddd
        LLLLLLLLLLLL
        mnnmmmmmmnmm
        dddddddddddd''', wood))
    tube = {**{f: (crate, 'tube') for f in SIDES}, 'up': (crate, 'mouth'), 'down': (crate, 'mouth')}
    parts = [box((2, 0, 2), (14, 6, 14), {'all': (crate, 'side'), 'up': (boards, 'top'), 'down': (boards, 'top')}),
             box((3, 6, 3), (7, 10, 7), tube), box((9, 6, 4), (13, 10, 8), tube), box((5, 6, 9), (9, 11, 13), tube)]
    return [crate, boards], {'movie_mortar': model([crate, boards], parts, crate)}


def main():
    pictures, data = {}, {}
    for prop in (bulbs, candy_pail, radio, projector, film_cans, speaker, popcorn, mortars):
        sheets, models = prop()
        pictures.update({s.name: s.image() for s in sheets})
        data.update({f'models/block/{name}.json': m for name, m in models.items()})
    finish(__doc__, 'party_props', pictures, data, "the two parties' props")


if __name__ == '__main__':
    main()

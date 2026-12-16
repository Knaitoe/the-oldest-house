"""Build the cast's small, transparent expression cells from the mod's existing pixel palettes.

Each portrait occupies one row of 16 cells in the atlas. Within the portrait's
row the five looks have three columns each. Above the join those columns are eyes
(open, lowered, closed), below it they are speech (rest, small, wide). The neutral
cell is empty so the base skin and any seams, freckles or other marks show through.
"""
import argparse
from types import SimpleNamespace
from pathlib import Path
import re
from PIL import Image, ImageDraw
from paint_character_skins import LOOKS, EYESET, rgb, shade, mix

ROOT = Path(__file__).resolve().parents[1]
JAVA = ROOT / 'src/main/java/io/github/knaitoe/theoldesthouse/client/EnsembleFaces.java'
ART = ROOT / 'src/main/resources/assets/the_oldest_house/textures/entity'
SIZE = 16
BASE, WORRIED, WORN, SET, ATTENTIVE = range(5)


def names():
    listing = re.search(r'SKINS = """(.*?)"""', JAVA.read_text(), re.S).group(1).split()
    assert len(set(listing)) == len(listing) <= 512
    assert sum(s.startswith('literary_lowry_') for s in listing) == 44
    return listing


def features(name, look, mood, step):
    cell = Image.new('RGBA', (SIZE, SIZE))
    d = ImageDraw.Draw(cell)
    skin, hair = rgb(look.skin), rgb(look.hair)
    brow = mix(shade(hair, -12), shade(skin, -54), .22)
    lash = mix((37, 31, 32), hair, .28)
    # Spectacle rims are on rows 6 and 9. The aperture is the same for all makes.
    eyes = (3, 10) if look.glasses else EYESET[look.eyeset]
    for side, x in enumerate(eyes):
        outer, inner = (x, x+2) if not side else (x+2, x)
        # Keep the sheriff's native moving brows and the seams on the mended faces.
        if mood and not name.startswith(('borrasca_', 'literary_notyet_', 'literary_read_')):
            if look.glasses:
                if mood in (WORRIED, ATTENTIVE):
                    d.line((x+1, 5, inner, 5), fill=brow)
            else:
                d.rectangle((x, 5, x+2, 6), fill=skin)
                if mood == SET:
                    rows = (5, 6, 6)
                elif mood == WORRIED:
                    rows = (6, 6, 5)
                elif mood == ATTENTIVE and side == 0:
                    rows = (5, 5, 5)
                else:
                    rows = (6, 6, 6)
                for col, y in zip((outer, x+1, inner), rows):
                    d.point((col, y), fill=brow)
        if step or mood in (WORN, SET):
            d.line((x, 7, x+2, 7), fill=shade(skin, -24 if mood == SET else -12))
        if step == 2:
            d.line((x, 8, x+2, 8), fill=lash)
        elif step == 1 and (look.eyeset == 'narrow' or mood in (WORN, SET)):
            d.point((outer, 8), fill=shade(skin, -22))
        if mood == WORN and not look.glasses:
            d.line((x, 9, x+2, 9), fill=shade(skin, -28))

    # Preserve the mouth's span, moustache and the child's smaller jaw.
    short = look.mouth == 'small' or look.face_style == 'child'
    inside = mix((45, 24, 29), shade(skin, -84), .14)
    lip = shade(skin, -49)
    if not name.startswith('borrasca_') and not look.beard:
        if mood in (WORRIED, WORN):
            d.point((6, 14), fill=lip)
            d.point((9, 14), fill=lip)
        elif mood == SET:
            d.line((6, 13, 9, 13), fill=shade(lip, -12))
    if step:
        d.line((7, 13, 8, 13), fill=inside)
        if step == 2:
            width = 1 if short else 2
            d.rectangle((8-width, 13, 7+width, 14), fill=inside)
            d.line((7, 14, 8, 14), fill=mix(inside, (152, 77, 73), .48))
            if mood == SET and not short:
                d.line((7, 13, 8, 13), fill=mix(skin, (229, 216, 189), .7))
    return cell


def build():
    atlas = Image.new('RGBA', (1024, 2048))
    for i, name in enumerate(names()):
        assert (ART / (name + '.png')).is_file(), name
        key = name.removesuffix('_cut') + '_thin' if name.startswith('literary_lowry_') and name.endswith('_cut') else name
        if name.startswith('literary_read_'):
            # Alex and Ren share the shelter painter's grid, with their own skin tones.
            with Image.open(ART / (name + '.png')) as original:
                face = original.convert('RGB').crop((32, 32, 64, 64)).resize((16, 16), Image.Resampling.NEAREST)
            look = SimpleNamespace(skin=face.getpixel((7, 5)), hair=face.getpixel((4, 6)),
                                   eyeset='', mouth='', face_style='', glasses=False, beard=False)
        else:
            look = LOOKS[key]
        for mood in range(5):
            cells = [features(name, look, mood, step) for step in range(3)]
            if not mood:
                assert not cells[0].getbbox()
            assert len({c.crop((0, 10, 16, 16)).tobytes() for c in cells}) == 3, name
            assert cells[0].crop((0, 0, 16, 10)).tobytes() != cells[2].crop((0, 0, 16, 10)).tobytes()
            for step, cell in enumerate(cells):
                atlas.paste(cell, (256*(i%4) + SIZE*(3*mood + step), SIZE*(i//4)))
    return atlas


if __name__ == '__main__':
    parser = argparse.ArgumentParser()
    parser.add_argument('--check', action='store_true')
    path = ART / 'ensemble_faces.png'
    image = build()
    if parser.parse_args().check:
        with Image.open(path) as actual:
            assert actual.size == image.size and actual.convert('RGBA').tobytes() == image.tobytes(), path
    else:
        image.save(path, optimize=True)

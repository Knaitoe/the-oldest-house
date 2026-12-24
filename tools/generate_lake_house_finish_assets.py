"""Native pixel materials for the lake-house continuation, the light one takes home, and its cast's skins. Prior art is never rewritten.

0.4.830: the furniture of the drowned house, its walls, floors and stair are drawn by tools/draw_lake_house_rooms.py. The first pictures of them
(textures/block/lake_*.png) are kept, as the art inventory of 0.4.100 lists them; only the light still uses some.
"""
from pathlib import Path
import json
import flicker
import random
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[1]
A = ROOT / 'src/main/resources/assets/the_oldest_house'


def write(path, value):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(flicker.dumps(value, indent=2, ensure_ascii=False) + '\n', encoding='utf-8')


def material(name, colors, pattern):
    rng = random.Random(name)
    im = Image.new('RGBA', (16, 16))
    px = im.load()
    for y in range(16):
        for x in range(16):
            c = colors[rng.randrange(len(colors))]
            if pattern == 'wood':
                c = colors[(x // 4 + (y // 7 if x % 4 == 0 else 0)) % len(colors)]
            elif pattern == 'tile':
                c = colors[0 if x % 8 == 0 or y % 8 == 0 else 1 + (x // 8 + y // 8) % (len(colors) - 1)]
            elif pattern == 'cloth':
                c = colors[(x + 2 * y) % len(colors)]
            elif pattern == 'wall':
                c = colors[0 if y in (0, 15) else 1 + ((x // 4 + y // 4) % (len(colors) - 1))]
            px[x, y] = (*c, 255)
    p = A / 'textures/block' / (name + '.png')
    p.parent.mkdir(parents=True, exist_ok=True)
    im.save(p)


def box(start, end, texture, uv=None):
    face = {'texture': '#' + texture}
    if uv:
        face['uv'] = uv
    return {'from': start, 'to': end, 'faces': {d: dict(face) for d in ('north', 'south', 'east', 'west', 'up', 'down')}}


def skin(name, wax=False):
    # Finished cast atlases are painted assets; rebuilding fittings must preserve them.
    target = A/'textures/entity'/('literary_'+name+'.png')
    if target.exists():
        return
    im = Image.new('RGBA', (128, 64), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    palettes = {'skin': (216, 197, 148) if wax else (237, 217, 206), 'hair': (44, 31, 25), 'swimsuit': (36, 65, 93)}
    def cube(u, v, w, h, depth, color):
        for x0, y0, x1, y1, shade in [(u+depth,v,u+depth+w,v+depth,1.1),(u+depth+w,v,u+depth+2*w,v+depth,.75),(u,v+depth,u+depth,v+depth+h,.85),(u+depth,v+depth,u+depth+w,v+depth+h,1),(u+depth+w,v+depth,u+2*depth+w,v+depth+h,.9),(u+2*depth+w,v+depth,u+2*depth+2*w,v+depth+h,.82)]:
            d.rectangle((int(x0),int(y0),int(x1)-1,int(y1)-1), fill=tuple(min(255,int(c*shade)) for c in color)+(255,))
    cube(0,0,8,8,8,palettes['skin'])
    cube(16,16,8,12,4,(19,22,21) if wax else palettes['swimsuit'])
    cube(40,16,4,12,4,palettes['skin'])
    cube(0,16,4,12,4,palettes['skin'] if wax else palettes['skin'])
    if wax:
        cube(96,28,10,14,6,(18,20,20))
        # Wax face deliberately contains no eyes, mouth, nose or human expression.
        d.rectangle((8,8,15,15),fill=palettes['skin']+(255,))
    else:
        cube(32,0,8,8,8,palettes['hair'])
        # Paint only the hairline and crown on the overlay; leave the actual face unobstructed.
        d.rectangle((40,11,47,15),fill=(0,0,0,0));d.rectangle((40,8,47,10),fill=(63,43,31,255))
        for x in (9,14):
            d.point((x,11),fill=(23,27,25,255));d.point((x,10),fill=(53,33,24,255))
        d.rectangle((11,14,12,14),fill=(100,57,46,255))
        d.rectangle((20,20,27,21),fill=palettes['skin']+(255,));d.rectangle((22,20,25,23),fill=palettes['skin']+(255,))
        # A navy two-piece: an opaque swim top, a bare midriff, and shorts-cut bottoms.
        for x0,x1 in ((16,19),(20,27),(28,31),(32,39)):
            d.rectangle((x0,25,x1,28),fill=palettes['skin']+(255,))
        d.rectangle((0,20,15,22),fill=palettes['swimsuit']+(255,));d.rectangle((4,21,7,23),fill=(44,77,103,255))
        d.line((20,22,20,24),fill=(62,101,126,255));d.line((27,22,27,24),fill=(21,47,72,255))
        d.rectangle((44,28,47,31),fill=palettes['skin']+(255,))
        d.rectangle((4,31,7,31),fill=(220,197,185,255))
    target.parent.mkdir(parents=True,exist_ok=True);im.resize((512,256),Image.Resampling.NEAREST).save(target)


def main():
    palette = {
        'wood': ([(55,45,34),(74,57,39),(82,64,45),(65,51,36)],'wood'),
        'brass': ([(87,70,31),(166,139,61),(188,158,79)],'tile'),
        'glass': ([(54,77,75),(66,93,88),(45,66,64)],'tile'),
        'cloth': ([(61,75,64),(65,79,68),(58,71,60)],'cloth'),
        'marble': ([(83,91,86),(181,186,175),(193,196,187)],'tile'),
        'felt': ([(24,59,45),(29,65,48),(33,72,51)],'cloth'),
        'ball': ([(179,152,47),(193,174,92),(220,207,153)],'cloth'),
        'cedar': ([(118,74,42),(139,88,49),(151,101,57)],'wood'),
        'linen': ([(185,178,151),(202,193,168),(196,186,158)],'cloth'),
        'porcelain': ([(176,190,181),(219,225,207),(203,214,196)],'tile'),
        'ash': ([(33,35,33),(53,55,49),(71,72,63)],'cloth'),
        'books': ([(41,39,31),(98,56,41),(54,78,69),(129,117,87)],'wood'),
        'runner': ([(79,21,25),(112,34,37),(126,42,42)],'cloth'),
        'glow': ([(204,165,72),(243,220,147),(234,199,105)],'tile'),
        'stone': ([(45,56,52),(99,119,101),(112,130,108)],'tile'),
        'black_dress': ([(16,21,22),(23,29,29),(29,33,33)],'cloth'),
        'house_floor': ([(70,57,43),(96,72,49),(82,62,44)],'wood'),
        'house_wall': ([(40,57,51),(126,130,93),(114,123,88),(118,126,92)],'wall'),
        'house_pool_stone': ([(50,72,57),(106,130,96),(141,154,110)],'tile'),
        'house_cedar': ([(107,66,37),(133,81,44),(149,98,52)],'wood'),
    }
    for name,(colors,pattern) in palette.items():material('lake_'+name,colors,pattern)
    for face in (False,True):
        im=Image.new('RGBA',(16,16),(47,69,57,255));d=ImageDraw.Draw(im)
        d.rectangle((0,12,15,15),fill=(57,43,29,255));d.ellipse((2,5,7,12),fill=(148,103,42,255));d.rectangle((9,7,13,12),fill=(98,122,77,255))
        if face:
            d.ellipse((3,1,12,13),fill=(184,165,113,255));d.rectangle((5,5,6,6),fill=(32,37,28,255));d.rectangle((10,5,11,6),fill=(32,37,28,255));d.line((7,11,10,11),fill=(62,49,32,255))
        im.save(A/'textures/block'/('lake_face.png' if face else 'lake_still_life.png'))
    home={'ambientocclusion': False, 'textures': {'glass': 'the_oldest_house:block/lake_glow', 'brass': 'the_oldest_house:block/lake_brass', 'particle': 'the_oldest_house:block/lake_wood'}}
    home['elements']=[box([4,1,4],[12,11,12],'glass'),box([3,0,3],[13,2,13],'brass'),box([3,11,3],[13,13,13],'brass'),box([6,13,7],[10,16,9],'brass')]
    write(A/'models/block/lake_house_home_light.json',home)
    write(A/'blockstates/lake_house_home_light.json',{'variants':{'':{'model':'the_oldest_house:block/lake_house_home_light'}}})
    write(A/'models/item/lake_house_light.json',{'parent':'the_oldest_house:block/lake_house_home_light'})
    write(A/'models/item/lake_gold_helmet.json',{'parent':'the_oldest_house:item/lake_house_helmet'})
    write(A/'models/item/lake_found_flashlight.json',{'parent':'the_oldest_house:item/lake_house_flashlight'})
    write(A/'particles/lake_house_bubble.json',{'textures':['minecraft:bubble']})
    skin('lake_tess');skin('lake_wax',True)
    lang_path=A/'lang/en_us.json';lang=json.loads(lang_path.read_text())
    lang.update({'block.the_oldest_house.lake_house_home_light':'The house light','item.the_oldest_house.lake_house_light':'The house light','item.the_oldest_house.lake_gold_helmet':'The gold helmet','item.the_oldest_house.lake_found_flashlight':'The flashlight that found you','entity.the_oldest_house.lake_house_dress':'A dress in the water','entity.the_oldest_house.lake_house_seat':'A dry chair'})
    write(lang_path,lang)
    print('Wrote the original cast skins and the bound artifact models.')


if __name__=='__main__':main()

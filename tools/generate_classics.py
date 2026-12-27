"""Author the seance's cast for the first of the two classic wings, and the names of both.

The rooms' own walls belong to tools/draw_first_materials.py, the two keepsakes to tools/draw_first_items.py (0.4.846).
"""
from pathlib import Path
import json,math,random
import flicker
from PIL import Image,ImageDraw

ROOT=Path(__file__).resolve().parents[1]
A=ROOT/'src/main/resources/assets/the_oldest_house'
def save(name,image):
    p=A/name;p.parent.mkdir(parents=True,exist_ok=True);image.save(p,optimize=True)
# 0.4.846: the seance's paper and wainscot and the yellow wallpaper with its four models, states and frames are drawn by
# tools/draw_first_materials.py, for they were twice as fine as the blocks beside them.
# The marquetry table belongs to draw_hotel_props.py (0.4.843).
# 0.4.846: the planchette and the folio of pages are drawn by tools/draw_first_items.py, each on a sheet at one pixel to a pixel.

def skin(name,cloth,hair,flesh):
    # Standard humanoid UVs plus explicit veil/skirt/cuff islands in the right half.
    im=Image.new('RGBA',(128,64));d=ImageDraw.Draw(im);rng=random.Random(name)
    for box,color in [((0,0,32,16),hair),((16,16,40,32),cloth),((40,16,56,32),cloth),((0,16,16,32),(37,31,30)),((16,48,32,64),(37,31,30)),((32,48,48,64),cloth)]:
        for y in range(box[1],box[3]):
            for x in range(box[0],box[2]):
                n=rng.randrange(-7,8);im.putpixel((x,y),tuple(max(0,min(255,c+n)) for c in color)+(255,))
    d.rectangle((8,8,15,15),fill=flesh+(255,));d.rectangle((0,8,7,15),fill=flesh+(255,));d.rectangle((16,8,23,15),fill=flesh+(255,))
    d.rectangle((8,8,15,9),fill=hair+(255,));d.line((9,10,10,10),fill=(51,39,32,255));d.line((13,10,14,10),fill=(51,39,32,255))
    for x in (9,13):d.point((x,11),fill=(214,210,192,255));d.point((x+1,11),fill=(48,60,61,255))
    d.point((11,12),fill=tuple(max(0,c-22) for c in flesh)+(255,));d.line((11,14,12,14),fill=(133,83,75,255))
    for box in [(40,28,56,32),(32,60,48,64)]:d.rectangle((box[0],box[1],box[2]-1,box[3]-1),fill=flesh+(255,))
    d.rectangle((20,20,27,21),fill=(215,204,181,255));d.line((24,22,24,30),fill=(27,24,23,255));
    for y in (23,26,29):d.point((25,y),fill=(157,133,84,255))
    for y in range(64):
        for x in range(64,96):
            n=int(math.sin(x*1.2)*9)+rng.randrange(-4,5);im.putpixel((x,y),tuple(max(0,min(255,c+n)) for c in cloth)+(255,))
    d.rectangle((96,0,127,23),fill=(206,192,162,255));
    if name=='medium':
        for y in range(24):
            for x in range(64,96):
                if (x+y)%4==0:im.putpixel((x,y),(30,27,26,110))
    save('textures/entity/seance_'+name+'.png',im)
skin('medium',(49,46,54),(91,86,83),(186,165,149));skin('mother',(79,67,58),(71,44,30),(212,182,153));skin('father',(64,75,73),(58,49,40),(199,171,143));skin('daughter',(183,174,151),(132,97,62),(224,194,164))
lang=A/'lang/en_us.json';strings=json.loads(lang.read_text());strings.update({'item.the_oldest_house.seance_planchette':'An empty sitting','item.the_oldest_house.wallpaper_folio':'The pages she kept','block.the_oldest_house.nursery_wallpaper':'Nursery wallpaper','block.the_oldest_house.seance_table':'Marquetry table','block.the_oldest_house.seance_wallpaper':'Drawing-room wallpaper','block.the_oldest_house.seance_wainscot':'Paneled wainscot','entity.the_oldest_house.seance_actor':'Someone at the table'});lang.write_text(flicker.dumps(strings,indent=2)+'\n')
print('Generated four cast skins and the names of the two wings.')

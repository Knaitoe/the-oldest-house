"""The Barrett home's first plain materials, the picture-book page, the camcorder's frame on the screen and the two names in the language
file.

The painted cast is imported unchanged from painted and deliberately retained. Cast art and hashes: docs/GHOSTS_CAST_AND_TAKE_0_4_88.md.
Since 0.4.843 every room surface, piece of furniture, meal and state of the block ghosts_set is drawn by tools/draw_ghosts_set.py and the
later draw_ghosts_* tools, the writing desk's wood too since 0.4.846 (tools/draw_ghosts_writing_desk.py); of the pictures written here only the
white of the ritual cloth is still worn by something, and the others stay because the character review names them.
"""
from pathlib import Path
import json, random
import flicker
from PIL import Image, ImageDraw

ROOT=Path(__file__).resolve().parents[1]
A=ROOT/'src/main/resources/assets/the_oldest_house'
T=A/'textures/block/ghosts';T.mkdir(parents=True,exist_ok=True)
E=A/'textures/entity'
palette={'metal':(56,64,61),'cream':(225,215,183),'cardboard':(164,133,90),
         'denim':(64,82,114),'red':(126,47,36),'green':(89,115,61),'cloth':(126,139,155),'white':(220,218,199)}
for name,c in palette.items():
    im=Image.new('RGBA',(16,16));d=ImageDraw.Draw(im);rng=random.Random(name)
    for y in range(16):
        for x in range(16):
            n=rng.randint(-4,4);im.putpixel((x,y),tuple(max(0,min(255,v+n)) for v in c)+(255,))
    if name=='metal':
        for x,y in ((2,2),(13,2),(2,13),(13,13)):d.point((x,y),fill='#b9b5a0')
    im.save(T/f'{name}.png')
# Specific surfaces: noodles, sequins, a tape label, controls and the child's vines.
for name in ('spaghetti','spaghetti_plain','hat','controls','label','vines','plaster'):
    im=Image.new('RGBA',(16,16), '#d8d2b5');d=ImageDraw.Draw(im)
    if name in ('spaghetti','spaghetti_plain'):
        d.ellipse((1,1,14,14),fill='#ede6c8',outline='#969d87');d.ellipse((4,4,11,11),fill='#a75536' if name=='spaghetti' else '#c5b272')
        for x,y in ((5,5),(8,5),(6,8),(9,9)):d.line((x,y,x+2,y+1),fill='#d3b374')
    if name=='hat':
        d.rectangle((0,0,15,15),fill='#74638e')
        for y in range(2,16,4):
            for x in range((y//4)%2,16,4):d.point((x,y),fill='#d7c3be');d.point((x+1,y+1),fill='#a79fbc')
    if name=='controls':
        d.rectangle((0,0,15,15),fill='#343e3a');d.rectangle((2,2,13,7),fill='#608479');d.line((3,5,11,5),fill='#acc3a1')
        for x in (3,7,11):d.rectangle((x,10,x+1,11),fill='#9d9e83')
        d.point((13,13),fill='#b34c38')
    if name=='label':
        d.rectangle((0,0,15,15),fill='#394541');d.rectangle((2,3,13,9),fill='#d2c9ac');d.line((4,5,11,5),fill='#655a47');d.line((4,7,9,7),fill='#655a47');d.rectangle((3,11,5,13),fill='#989a83');d.rectangle((10,11,12,13),fill='#989a83')
    if name=='vines':
        d.rectangle((0,0,15,15),fill='#d6c9a6')
        for x in (2,7,12):d.line((x,15,x+2,0),fill='#53794a',width=1)
        for x,y in ((4,3),(7,7),(12,4),(3,11),(10,13)):d.rectangle((x,y,x+1,y+1),fill='#739355')
    if name=='plaster':
        d.rectangle((0,0,15,15),fill='#c7b99f');d.line((3,0,5,6,3,10,4,15),fill='#877a62');d.line((10,1,9,5,12,9,11,15),fill='#a0967c')
        for x,y in ((4,5),(10,10)):d.rectangle((x,y,x+2,y+1),fill='#716652');d.line((x,y+2,x+2,y+2),fill='#e1d3b7')
    im.save(T/f'{name}.png')
source=ROOT/'tools/asset_sources/ghosts_picture_book.png'
if source.exists():
    # Technical texture import: retain the supplied artwork and its aspect, quantizing only to the native pixel grid.
    Image.open(source).convert('RGBA').resize((64,64),Image.Resampling.NEAREST).save(T/'drawing.png')
else:raise FileNotFoundError(source)

# Painted cast atlases are original painted imports. Never regenerate the retired flat-colour skins.
for name in ('marjorie','merry','john','sarah','barry','father_wanderly','marjorie_dinner','john_hand'):
    if not (E/f'ghosts_{name}.png').exists():raise FileNotFoundError(E/f'ghosts_{name}.png')

# 0.4.846: the camcorder in the hand is drawn by tools/draw_first_items.py, on a sheet of its own at one pixel to a pixel.
gui=Image.new('RGBA',(24,16));d=ImageDraw.Draw(gui);d.rectangle((1,2,18,13),outline='#d5cdb4');d.rectangle((18,5,23,10),outline='#d5cdb4');d.rectangle((3,4,16,11),outline='#767e6f');gui.save(A/'textures/gui/camcorder.png')
lang=A/'lang/en_us.json';data=json.loads(lang.read_text());data['item.the_oldest_house.camcorder']='Production camcorder';data['block.the_oldest_house.ghosts_set']='Barrett home';lang.write_text(flicker.dumps(data,ensure_ascii=False,indent=2)+'\n')
print(f'Generated {len(palette)+7+1} home textures and the frame of the camcorder on the screen; the eight fitted cast atlases are in place.')

# The camera case gets its states after this pass.
import runpy
runpy.run_path(str(ROOT/'tools/update_ghosts_fixture_models.py'),run_name='__main__')

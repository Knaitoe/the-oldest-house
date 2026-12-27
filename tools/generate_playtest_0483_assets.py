"""The camp's iron beds and their blankets, the cottage chessmen and the jointed-paw atlas. No existing skin is replaced.

The rest of block camp_decor is drawn elsewhere: its walls and floors by tools/draw_camp_boards.py since 0.4.828, what hangs on the walls by
tools/draw_camp_decor.py since 0.4.843."""
from pathlib import Path
import json, random
import flicker
from PIL import Image, ImageDraw

ROOT=Path(__file__).resolve().parents[1]
A=ROOT/'src/main/resources/assets/the_oldest_house'
T=A/'textures/block/camp'
T.mkdir(parents=True,exist_ok=True)
M=A/'models/block'
NS='the_oldest_house:block/camp/'
DIRS=('north','south','east','west','up','down')

def save(name,paint,size=16):
    im=Image.new('RGBA',(size,size));d=ImageDraw.Draw(im);r=random.Random(name)
    paint(im,d,r);im.save(T/f'{name}.png',optimize=True)

def iron(im,d,r):
    for y in range(16):
        for x in range(16):
            n=r.randint(-5,5);im.putpixel((x,y),(58+n,65+n,61+n,255))
    d.line((0,0,15,0),fill='#84908a');d.line((0,15,15,15),fill='#333d38')
    for x,y in ((2,2),(13,2),(2,13),(13,13)):d.point((x,y),fill='#acaa8c')
    d.rectangle((11,7,13,9),fill='#795538')
save('iron',iron)
COLORS=[(111,57,44),(70,92,80),(72,85,112),(133,111,60),(109,75,90),(93,97,73)]
for i,c in enumerate(COLORS):
    def blanket(im,d,r,c=c):
        for y in range(16):
            for x in range(16):
                n=(8 if x%4==0 else 0)+(7 if y%4==0 else 0)+r.randint(-3,3)
                im.putpixel((x,y),tuple(min(255,v+n) for v in c)+(255,))
        d.rectangle((0,0,15,3),fill='#c6bea4');d.line((0,3,15,3),fill='#a49b7e');d.line((0,14,15,14),fill='#383c34')
    save(f'blanket_{i}',blanket)
BOXES={
 'bed_head':[(0,12,0,16,16,16),(0,0,0,2,21,2),(14,0,0,16,21,2),(2,17,0,14,21,2)],
 'bed_foot':[(0,12,0,16,16,16),(0,0,14,2,17,16),(14,0,14,16,17,16),(2,15,14,14,17,16)]}
variants={k:v for k,v in json.loads((A/'blockstates/camp_decor.json').read_text())['variants'].items() if 'kind=bed_' not in k}
for kind,boxes in BOXES.items():
    for stage in range(6):
        textures={'main':NS+'iron','iron':NS+'iron','mattress':NS+f'blanket_{stage}','particle':NS+'iron'}
        els=[{'from':list(b[:3]),'to':list(b[3:]),'faces':{d:{'texture':'#mattress' if n==0 else '#iron','uv':[0,0,16,16]} for d in DIRS}} for n,b in enumerate(boxes)]
        model=f'camp_{kind}_{stage}'
        (M/f'{model}.json').write_text(flicker.dumps({'parent':'minecraft:block/block','render_type':'minecraft:cutout','textures':textures,'elements':els},separators=(',',':'))+'\n')
        for facing,y in [('north',0),('east',90),('south',180),('west',270)]:variants[f'facing={facing},kind={kind},stage={stage}']={'model':'the_oldest_house:block/'+model,**({'y':y} if y else {})}
(A/'blockstates/camp_decor.json').write_text(flicker.dumps({'variants':variants},separators=(',',':'))+'\n')

# Native cottage board, with individually modelled contrasting chessmen.
im=Image.new('RGBA',(32,32),'#705437');d=ImageDraw.Draw(im)
for z in range(8):
    for x in range(8):d.rectangle((4+3*x,4+3*z,6+3*x,6+3*z),fill='#c7b58c' if (x+z)%2==0 else '#493d2f')
d.rectangle((2,2,29,29),outline='#af9060');im.save(A/'textures/block/cottage/chessboard.png',optimize=True)
els=[{'from':[1,0,1],'to':[15,1,15],'faces':{d:{'texture':'#board'} for d in DIRS}}]
for color,zs in [('white',(0,1)),('black',(6,7))]:
    for z in zs:
        for x in range(8):
            if (color,z,x) in [('white',1,4),('black',6,3)]:continue
            px,pz=2+x*1.5,2+z*1.5;h=2.8 if z in (0,7) and x in (3,4) else 2.2 if z in (0,7) else 1.7
            for frm,to in [([px-.45,1,pz-.45],[px+.45,1.5,pz+.45]),([px-.27,1.5,pz-.27],[px+.27,h,pz+.27]),([px-.4,h,pz-.4],[px+.4,h+.4,pz+.4])]:els.append({'from':frm,'to':to,'faces':{d:{'texture':'#'+color} for d in DIRS}})
(M/'cottage_chessboard.json').write_text(flicker.dumps({'parent':'minecraft:block/block','textures':{'board':'the_oldest_house:block/cottage/chessboard','white':'minecraft:block/sandstone_top','black':'minecraft:block/black_terracotta','particle':'the_oldest_house:block/cottage/chessboard'},'elements':els},separators=(',',':'))+'\n')
moved=json.loads((M/'cottage_chessboard.json').read_text())
for e in moved['elements']:
    x=(e['from'][0]+e['to'][0])/2;z=(e['from'][2]+e['to'][2])/2
    if e['from'][1]>=1 and abs(x-6.5)<.1 and abs(z-3.5)<.1:
        for key in ('from','to'):e[key][2]+=3
(M/'cottage_chessboard_move.json').write_text(flicker.dumps(moved,indent=1)+'\n')
p=A/'blockstates/cottage.json';table=json.loads(p.read_text())
for facing,y in [('north',0),('east',90),('south',180),('west',270)]:
    for stage in range(2):table['variants'][f'facing={facing},kind=chessboard,stage={stage}']={'model':'the_oldest_house:block/cottage_chessboard'+('_move' if stage else ''),**({'y':y} if y else {})}
p.write_text(flicker.dumps(table,indent=1)+'\n')

# Jointed-paw UV atlas: opaque native cube faces, dry creases and lighter tendons.
im=Image.new('RGBA',(64,32));d=ImageDraw.Draw(im);r=random.Random(483)
for y in range(32):
    for x in range(64):
        n=r.randint(-9,9);im.putpixel((x,y),(122+n,96+n,65+n,255))
for x in (2,8,14,26,31):d.line((x,0,x+1,28),fill='#a89470');d.line((x+2,0,x+2,28),fill='#554533')
for box in ((1,3,18,7),(2,9,19,10),(0,16,7,17),(12,16,19,17),(24,16,31,17)):d.rectangle(box,outline='#4e3d2d')
for x in (1,5,13,17,25,29):d.point((x,15),fill='#dac397')
im.save(A/'textures/entity/paw_clutch.png',optimize=True)
im=Image.new('RGBA',(16,16),(0,0,0,0));d=ImageDraw.Draw(im);d.rectangle((1,4,14,12),fill='#d5ccac',outline='#8a7c5d');d.line((2,5,7,9,13,5),fill='#a69873');d.rectangle((7,8,9,10),fill='#875647');im.save(A/'textures/item/mill_letter.png',optimize=True)
(A/'models/item/mill_letter.json').write_text(flicker.dumps({'parent':'minecraft:item/generated','textures':{'layer0':'the_oldest_house:item/mill_letter'}})+'\n')
p=A/'lang/en_us.json';lang=json.loads(p.read_text());lang['block.the_oldest_house.camp_decor']='Camp furnishing';lang['item.the_oldest_house.mill_letter']='Envelope from the mill';p.write_text(flicker.dumps(lang,indent=2,ensure_ascii=False)+'\n')
print('The camp beds and their seven pictures; modelled chessboard; jointed paw and readable envelope art')

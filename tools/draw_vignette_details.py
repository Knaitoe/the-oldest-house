"""Native sixteen-pixel appliance, porcelain and archival steel. No resampling."""
from pathlib import Path
from PIL import Image,ImageDraw
import argparse,io,json
import flicker
ROOT=Path(__file__).resolve().parents[1];A=ROOT/'src/main/resources/assets/the_oldest_house'
p=argparse.ArgumentParser();p.add_argument('--check',action='store_true');check=p.parse_args().check;out={};tiles=[]
def tile(c):
 im=Image.new('RGBA',(16,16),c);tiles.append(im);return ImageDraw.Draw(im)
d=tile('#a5aba3');d.line((0,0,15,0),fill='#d4d5c4');d.line((0,15,15,15),fill='#636f6b')
for y in (3,7,11):d.line((1,y,14,y),fill='#929d96');d.line((2,y+1,13,y+1),fill='#b4b8ac')
d=tile('#d5d5c2');d.line((0,0,15,0),fill='#efead3');d.line((0,15,15,15),fill='#8a9a91');d.point((12,11),fill='#b1b8a8')
d=tile('#272f2d');d.line((0,0,15,0),fill='#4f5e58');d.line((0,15,15,15),fill='#17211e')
d=tile('#435c5a')
for y in (2,5,8,11,14):
 for x in (2,5,8,11,14):d.point((x,y),fill='#71817a')
d=tile('#d2c9a8');d.rectangle((0,0,15,15),outline='#8d8b70');d.line((3,5,12,5),fill='#6e796d');d.line((4,8,10,8),fill='#81836d')
d=tile('#60664f');d.line((0,0,15,0),fill='#93977a');d.line((0,15,15,15),fill='#373f37')
for x,y in ((1,11),(11,2),(14,13)):d.point((x,y),fill='#8d795a');d.point((x+1,y),fill='#a0926a')
d=tile('#72775a');d.rectangle((0,0,15,15),outline='#394638');d.line((1,1,14,1),fill='#a0a183');d.line((1,14,14,14),fill='#515d47');d.point((2,12),fill='#a38d62');d.point((3,12),fill='#bcac7e')
d=tile('#55402a');d.line((5,0,5,15),fill='#88714a');d.line((9,0,9,15),fill='#302e23');d.point((3,5),fill='#b59460')
d=tile('#6e9a9b');d.line((0,4,15,4),fill='#a1b9af');d.line((0,11,15,11),fill='#56858b')
d=tile('#bd7c38');d.rectangle((3,3,12,12),fill='#e5bf61');d.rectangle((5,5,10,10),fill='#f1d584')
d=tile('#b9c7af');d.rectangle((0,0,15,15),outline='#81998f');d.rectangle((3,3,12,12),fill='#dbd5ba')
d=tile('#c5a16a');d.rectangle((0,0,15,15),outline='#806344');d.line((2,1,13,1),fill='#e0c08b');d.point((5,7),fill='#98784c')
d=tile('#93afb1');d.polygon([(0,3),(3,0),(10,0),(0,10)],fill='#b7c9c2');d.polygon([(7,15),(15,7),(15,12),(12,15)],fill='#789898');d.line((1,1,14,1),fill='#d4dbcc')
atlas=Image.new('RGBA',(128,64),(0,0,0,0))
for i,im in enumerate(tiles):atlas.paste(im,(i%8*16,i//8*16))
b=io.BytesIO();atlas.save(b,format='PNG');out[A/'textures/block/details/atlas.png']=b.getvalue()
import random
def grimy_wall(look=0):
 """0.4.201 (owner: the diner's restroom "should be appropriately grungy"): yellowed square tiles, dirty grout and grime gathered at the joints; in
 further looks a cracked tile, a chipped one, rust run from the grout, or two of these. Four tiles a block, as the old clean ones."""
 rnd=random.Random(20131);im=Image.new('RGBA',(16,16));d=ImageDraw.Draw(im)
 for tx in (0,8):
  for ty in (0,8):
   base=rnd.choice(((198,192,162),(190,185,154),(203,196,165),(185,181,151)))
   d.rectangle((tx,ty,tx+7,ty+7),fill=base+(255,))
   for _ in range(5):
    x,y=tx+rnd.randrange(1,7),ty+rnd.randrange(1,7);c=tuple(v-rnd.randrange(8,18) for v in base);d.point((x,y),fill=c+(255,))
   d.line((tx+1,ty+1,tx+6,ty+1),fill=tuple(min(255,v+12) for v in base)+(255,))
 for i in (0,8):d.line((i,0,i,15),fill='#5d5745');d.line((0,i,15,i),fill='#5d5745')
 for x,y in ((1,7),(7,9),(9,15),(15,4),(8,6),(0,12)):d.point((x,y),fill='#3f3a2c')
 if look in (1,4):d.line((10,1,12,3,12,5,14,7),fill='#7d7560')
 if look==2:d.rectangle((6,14,7,15),fill='#8d8670');d.point((7,13),fill='#8d8670')
 if look in (3,4):
  for y,c in ((9,'#8a6a42'),(10,'#977652'),(11,'#a58a63'),(12,'#b29b74'),(13,'#b8a37d')):d.point((8,y),fill=c)
 if look==5:d.rectangle((1,9,6,14),fill='#837a64');d.line((1,9,6,9),fill='#6b634f');d.point((3,11),fill='#9a917a');d.point((5,13),fill='#746b57')
 return im
def grimy_floor(look=0):
 """Small gray-green floor tiles gone dark at the joints; in a further look a stain has spread over some of them."""
 rnd=random.Random(20132);im=Image.new('RGBA',(16,16));d=ImageDraw.Draw(im)
 for tx in range(0,16,4):
  for ty in range(0,16,4):
   base=rnd.choice(((112,122,112),(104,114,105),(118,126,115),(98,108,100)))
   if (tx//4+ty//4)%5==0:base=(168,164,142)
   d.rectangle((tx,ty,tx+3,ty+3),fill=base+(255,));d.point((tx+1,ty+1),fill=tuple(min(255,v+10) for v in base)+(255,))
 for i in range(0,16,4):d.line((i,0,i,15),fill='#33392f');d.line((0,i,15,i),fill='#33392f')
 for x,y in ((2,13),(3,14),(13,2),(14,3),(14,14),(6,9)):d.point((x,y),fill='#4e4a35')
 if look:
  for x,y in ((9,9),(10,9),(9,10),(10,10),(11,10),(11,9),(9,11),(11,11),(12,11),(11,12),(12,12),(13,12),(12,13),(10,11)):d.point((x,y),fill='#5f5a3e')
 return im
# 0.4.840 (docs/TILES_0_4_840.md): each in several looks, the ones without a broken tile laid the most.
for name,draw,often in (('bathroom_wall',grimy_wall,(8,2,2,2,1,1)),('bathroom_floor',grimy_floor,(5,1))):
 ways=[]
 for v,weight in enumerate(often):
  own=name+(f'_{v}' if v else '');b=io.BytesIO();draw(v).save(b,format='PNG');out[A/f'textures/block/uncanny/{own}.png']=b.getvalue()
  out[A/f'models/block/uncanny/{own}.json']=flicker.dumps({'parent':'minecraft:block/cube_all','textures':{'all':f'the_oldest_house:block/uncanny/{own}'}}).encode()
  ways.append({'model':f'the_oldest_house:block/uncanny/{own}','weight':weight})
 out[A/f'blockstates/uncanny_{name}.json']=flicker.dumps({'variants':{'':ways}}).encode()
out[A/'models/block/service_fitting.json']=flicker.dumps({'textures':{'particle':'the_oldest_house:block/interiors/iron'},'elements':[]}).encode()
out[A/'blockstates/service_fitting.json']=flicker.dumps({'variants':{f'kind={k},facing={f}':{'model':'the_oldest_house:block/service_fitting'} for k in ('drawer','toilet','basin','mirror','dryer','soap','microwave','toaster','kettle','roach') for f in ('north','east','south','west')}}).encode()
for path,data in out.items():
 if check:assert path.read_bytes()==data,path
 else:path.parent.mkdir(parents=True,exist_ok=True);path.write_bytes(data)
print(('Verified' if check else 'Painted')+' native archival steel, porcelain/appliance atlas and grimy restroom tiles.')

"""Authored sixteen-pixel breakfast/menu art and native served-plate models."""
from pathlib import Path
import argparse,json
import flicker
from PIL import Image,ImageDraw
from redrawn import Sheet,art,in_slot,part
ROOT=Path(__file__).resolve().parents[1];A=ROOT/'src/main/resources/assets/the_oldest_house'
ORDERS=('pancakes','waffles','eggs_cheese','grits')
def food(name):
 """A dish as the menu promises it."""
 im=Image.new('RGBA',(16,16),'#b28b4d');d=ImageDraw.Draw(im)
 if name=='pancakes':
  d.ellipse((0,3,15,15),fill='#8e5e30');d.ellipse((1,1,14,13),fill='#d6ad66');d.arc((2,2,13,12),10,150,fill='#e5c17e',width=1)
  d.polygon([(4,2),(11,3),(12,7),(8,10),(3,8)],fill='#81502b');d.rectangle((6,4,9,6),fill='#efd678')
 elif name=='waffles':
  d.rectangle((1,1,14,14),fill='#ddb46b');d.rectangle((2,2,13,13),outline='#ad7e3b')
  for x in (4,8,12):d.line((x,2,x,13),fill='#a47437')
  for y in (4,8,12):d.line((2,y,13,y),fill='#a47437')
  d.rectangle((6,6,8,8),fill='#f0d67e')
 elif name=='eggs_cheese':
  d.rectangle((0,0,15,15),fill='#b2a782')
  d.polygon([(1,4),(3,2),(8,2),(10,4),(14,5),(14,10),(11,14),(4,13),(1,10)],fill='#e2dbc1')
  for x,y in ((5,5),(10,9)):
   d.ellipse((x-2,y-2,x+2,y+2),fill='#e4ba4f');d.point((x-1,y-1),fill='#f6d574')
  for x,y in ((2,8),(5,11),(11,4),(8,13)):d.line((x,y,x+2,y+1),fill='#e4c46c')
 else:
  d.ellipse((0,0,15,15),fill='#ded2a9');d.ellipse((1,1,14,14),fill='#cdc091')
  for x,y in ((2,5),(3,9),(5,2),(7,6),(8,11),(11,4),(12,10),(5,13),(10,14)):
   d.line((x,y,x+1,y),fill='#e5d9b3');d.point((x,y+1),fill='#b4a67d')
 return im

# 0.4.846: the plate and the four dishes as they are served, each gone bad in its own way. They had lain on their boxes as whole pictures, so that
# their pixels were half the size of the counter's; each face has a patch of its own size now, and a bite takes pixels away in place of squeezing them.
# r and R the plate's rim. e a burned edge, p, q and P dough from its shade to its lit parts, s what soaked it, b butter, w white of egg, y yolk, c cheese, g grits, m and M mold,
# l a larva with its dark end L.
INK={'a':'#d8d8bf','A':'#e4e4cf','b':'#c8cbb6','r':'#9daea0','R':'#6c837c','e':'#585343','p':'#7f8060','q':'#8f8d66','P':'#a5a079','s':'#3e4738','B':'#b2af79','m':'#344537','M':'#899b68','l':'#d2c7a2','L':'#78765c',
     'w':'#9caa8a','W':'#b3bf9f','y':'#6b6140','Y':'#95874d','c':'#535b4a','C':'#6f763e','g':'#7c8664','G':'#a0a079','d':'#4b5841'}
SERVED={
 'plate':{'top':"""
  RRRRRRRRRRRR
  RrrrrrrrrrrR
  RrAAAAAAaarR
  RrAaaaaaaarR
  RrAaaaaaaarR
  RrAaaaaaaarR
  RrAaaaaaaarR
  RrAaaaaaaarR
  RraaaaaaabrR
  RraaaaaabbrR
  RrrrrrrrrrrR
  RRRRRRRRRRRR""",'side':'RaaAaaaaaaaR','post':'\n'.join('aaAaaaaaaa'),'foot':'RrrrrrrrrrrR','bowl':'AAbbbbbr\nbbrrrrrR'},
 'pancakes':{'top':"""
  eepPPPee
  epPsssPe
  pPsBBssp
  pssBBssp
  PsssssmM
  pmMsslmp
  emmPplpe
  eepppLee""",'side':'epsPpspp','side2':'eeseeees','side1':'pPpppPep'},
 'waffles':{'top':"""
  ePPPPqqqe
  PsPsqsqsp
  PPqqqqmmp
  PsqBBqmMp
  qqqBBqqqp
  qsqsqsqsp
  qmmqqlqqp
  qMmsqsLsp
  epppppppe""",'side':'qpqqpqpqp\nesesesese'},
 'eggs_cheese':{'top':"""
  cccCwwccc
  cwWWWwwCc
  cWyYwwwwc
  wWyywwwww
  CwwwwmMww
  cwwwwmYyw
  ccCwlwyyc
  mmcwLwwcc
  cmcCcwccc""",'side':'cwwCcwwcc\ncccCccccc'},
 'grits':{'top':"""
  GGgGGgG
  GggggdG
  ggGgmMg
  Gdgggmg
  gglgggG
  mMLgGgg
  GmggGGg""",'side':'GgGgdGg'}}
SHEETS={name:Sheet('item/diner/'+('' if name=='plate' else 'spoiled_')+name) for name in SERVED}
for name,patches in SERVED.items():
 for key,rows in patches.items():SHEETS[name].put(key,art(rows,INK))

def paintings():
 out={}
 for s in SHEETS.values():out[s.name.rsplit('/',1)[1]]=s.image()
 for name in ORDERS:
  out['fresh_'+name]=food(name)
  icon=Image.new('RGBA',(16,16));d=ImageDraw.Draw(icon);d.ellipse((0,4,15,15),fill='#70847a');d.ellipse((1,3,14,14),fill='#d6d8c3');top=food(name).resize((11,9),Image.Resampling.NEAREST);mask=Image.new('L',(11,9));ImageDraw.Draw(mask).ellipse((0,0,10,8),fill=255);icon.paste(top,(2,4),mask);out['icon_'+name]=icon
 menu=Image.new('RGBA',(16,16));d=ImageDraw.Draw(menu);d.rectangle((2,0,13,15),fill='#5b4431');d.rectangle((3,1,12,14),fill='#c9ba8f');d.line((4,3,11,3),fill='#765b3d');d.line((4,4,11,4),fill='#765b3d')
 for y,x in ((7,10),(9,11),(11,9)):d.line((4,y,x,y),fill='#887450')
 d.point((11,13),fill='#ac9569');out['menu']=menu
 return out

def cuboid(a,b,texture,name='plate',sides='side',top='side'):
 e=part(SHEETS[name],a,b,sides,up=top,down=top)
 for f in e['faces'].values():f['texture']='#'+texture
 return e
# 0.4.846: every dish stands in the slot alike, however high it is and however much of it has been eaten.
IN_SLOT=in_slot([{'from':[2,0,2],'to':[14,4,14]}],{'rotation':[35,135,0],'scale':[1.1]*3})
def plate(name,bites=0):
 cut=3.5+9*(7-bites)/7  # what is left of the food ends here
 def dish(a,b,sides='side'):return [cuboid(a,(min(b[0],cut),b[1],b[2]),'food',name,sides,top='top')] if a[0]<cut else []
 elements=[cuboid((2,0,2),(14,1,14),'plate',sides='foot',top='top'),cuboid((2,1,2),(14,1.5,3),'plate'),cuboid((2,1,13),(14,1.5,14),'plate'),cuboid((2,1,3),(3,1.5,13),'plate',top='post'),cuboid((13,1,3),(14,1.5,13),'plate',top='post')]
 if name=='grits':elements +=[cuboid((4,1,4),(12,3,12),'plate',sides='bowl',top=('top',2,2))]+dish((4.5,3,4.5),(11.5,3.5,11.5))
 elif name=='pancakes':
  for y,sides in ((1,'side1'),(2,'side2'),(3,'side')):elements +=dish((4,y,4),(12,y+1,12),sides)
 else:elements +=dish((3.5,1,3.5),(12.5,2.5,12.5))
 return {'parent':'minecraft:block/block','textures':{'particle':'the_oldest_house:item/diner/spoiled_'+name,'plate':'the_oldest_house:item/diner/plate','food':'the_oldest_house:item/diner/spoiled_'+name},'elements':elements,'display':{'gui':IN_SLOT,'ground':{'rotation':[0,0,0],'translation':[0,0,0],'scale':[1,1,1]},'fixed':{'rotation':[0,0,0],'translation':[0,0,0],'scale':[1,1,1]},'firstperson_righthand':{'rotation':[0,0,0],'translation':[0,3,0],'scale':[.8,.8,.8]},'thirdperson_righthand':{'rotation':[0,0,0],'translation':[0,3,0],'scale':[.8,.8,.8]}}}

def assets():
 out={}
 for name in ORDERS:
  out['models/item/diner/'+name+'.json']=plate(name)
  for bite in range(1,7):out[f'models/item/diner/{name}_bite_{bite}.json']=plate(name,bite)
  out['models/item/diner/icon_'+name+'.json']={'parent':'minecraft:item/generated','textures':{'layer0':'the_oldest_house:item/diner/icon_'+name}}
 for item,prefix in [('second_waitress_meal',''),('diner_breakfast','icon_')]:
  fallback=plate('pancakes') if item=='second_waitress_meal' else {'parent':'minecraft:item/generated','textures':{'layer0':'the_oldest_house:item/diner/icon_pancakes'}}
  fallback['overrides']=[{'predicate':{'custom_model_data':i+1},'model':'the_oldest_house:item/diner/'+prefix+name} for i,name in enumerate(ORDERS)]
  if item=='second_waitress_meal':fallback['overrides'] +=[{'predicate':{'custom_model_data':bite*10+i+1},'model':f'the_oldest_house:item/diner/{name}_bite_{bite}'} for bite in range(1,7) for i,name in enumerate(ORDERS)]
  out['models/item/'+item+'.json']=fallback
 out['models/item/second_waitress_menu.json']={'parent':'minecraft:item/generated','textures':{'layer0':'the_oldest_house:item/diner/menu'}}
 return out

def main():
 p=argparse.ArgumentParser();p.add_argument('--check',action='store_true');check=p.parse_args().check
 for name,im in paintings().items():
  path=A/'textures/item/diner'/(name+'.png')
  if check:
   with Image.open(path) as saved:assert saved.convert('RGBA').tobytes()==im.tobytes(),name
  else:path.parent.mkdir(parents=True,exist_ok=True);im.save(path,optimize=True)
 for name,obj in assets().items():
  path=A/name
  if check:assert json.loads(path.read_text())==flicker.settled(obj),name
  else:path.parent.mkdir(parents=True,exist_ok=True);path.write_text(flicker.dumps(obj,indent=2)+'\n')
 print(('Verified' if check else 'Painted')+' four ordinary menu breakfasts, four individually spoiled plates, the legacy plate fallback and one handed menu.')
if __name__=='__main__':main()

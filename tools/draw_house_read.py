"""Authored native pixel tiles and fitted meshes for the ordinary coatroom and porch."""
from pathlib import Path
from PIL import Image,ImageColor,ImageDraw
import argparse,io,json,math,random
import flicker
from house_read_moments_art import EXTRA_PARTS, tiles as more_tiles, models as more_models
import house_read_materials_art as materials
import house_read_rooms160_art as rooms160
import house_read_kitchen_art as kitchen
import house_read_wardrobe_art as wardrobe
import house_read_porch_art as porch
import house_read_hall_art as hall
import house_read_prints_art as prints
from redrawn import in_slot
ROOT=Path(__file__).resolve().parents[1];A=ROOT/'src/main/resources/assets/the_oldest_house'
SIDES=['up','down','north','south','east','west']
# 0.4.840: a face shows a piece of its picture as large as itself, sixteen pixels to a block. The whole picture had been laid on every
# face whatever its size, so a chair's leg two pixels wide carried sixteen columns of grain, squeezed to stripes.
# 0.4.846: only the vanity's doors, a block wide, are still one picture seen whole on a face at least this wide and this high. The coats, pages, dials and
# screens are drawn at their own size in a corner of their sheets (house_read_prints_art, rooms160.hanging).
WHOLE={'vanity_front':(6,5)}
# The corner a face is cut from, across and down (None: where it lies), so that a small part meets the band, the bulb or the lacing
# drawn for it and not the end of a line drawn for a larger face.
CORNER={'string_bulb':(0,0),'glass':(4,2),'denim':(2,None),'rose':(3,4),'sage':(3,4),'bulb':(0,0),'slip':(0,0),'towel_blue':(None,7),'fridge_front':(0,0),'lampshade':(None,10),'butter':(5,5),'milk':(1,1),'milk_top':(3,3),'bowl':(None,0),
 **dict.fromkeys([*prints.PRINTS,'radar','snow'],(0,0)),'hall_tag':(3,6),'hall_rubber':(6,6),'hall_glass':(0,3),'hall_glass_off':(0,3),'peep_lit':(7,7)}
# Pictures drawn in lines: the way the lines are stacked (0 across the picture, 1 down it), and where a part no wider than the last
# number is cut, clear of a seam or a band. The lines run along a face's longer side, as boards and rails do.
LINES={'oak':(0,(4,9),3),'tin':(1,(9,),6),'chrome':(1,(3,),15)}
# Pictures with a lit edge drawn one pixel in from their border: a face begins on that edge, and a sliver is cut from the plain middle.
EDGED=('rubber','porcelain','amber','label')
# The glass, the bulbs and the shades of the rooms' lamps.
GLOWS=('#bulb','#string_bulb','#lamp_glass','#lampshade','#panel_light')
def _share(a,b,side,t):
 """The piece of picture t (a name, or a name with the corner to cut from, or with a whole uv) that one side of a cuboid shows."""
 name,at=(t[0],t[1:]) if isinstance(t,tuple) else (t,CORNER.get(t));face={'texture':'#'+name}
 if at and len(at)==4:face['uv']=list(at);return face
 x,y,z=(b[i]-a[i] for i in range(3));wide,high={'up':(x,z),'down':(x,z),'north':(x,y),'south':(x,y),'west':(z,y),'east':(z,y)}[side]
 if name in WHOLE and wide>=WHOLE[name][0] and high>=WHOLE[name][1] and not isinstance(t,tuple):face['uv']=[0,0,16,16];return face
 if wide>16 or high>16:return face
 lies={'up':(a[0],a[2]),'down':(a[0],16-b[2]),'north':(16-b[0],16-b[1]),'south':(a[0],16-b[1]),'west':(a[2],16-b[1]),'east':(16-b[2],16-b[1])}[side]
 if name in EDGED and not isinstance(t,tuple):at=(1,1) if min(wide,high)>=3 else (3,3)
 u,v=(lies[i] if not at or at[i] is None else at[i] for i in range(2))
 if name in LINES:
  stacked,starts,most=LINES[name]
  if wide!=high and (wide>high)==(stacked==0):wide,high,u,v=high,wide,v,u;face['rotation']=90 if stacked==0 else 270
  narrow=[wide,high][stacked];start=starts[math.floor([u,v][stacked])//2%len(starts)]
  if narrow<=most:start+=(narrow<2 and name=='chrome')
  elif stacked==0 and narrow<=most+1:start-=1
  else:start=[u,v][stacked]
  if stacked:v=start
  else:u=start
 begin=lambda lies,size:max(0,min(math.floor(lies+1e-6)%16,16-math.ceil(size-1e-6)))
 u,v=begin(u,wide),begin(v,high);face['uv']=[_pixels(u),_pixels(v),_pixels(u+wide),_pixels(v+high)];return face
def _pixels(n):n=round(n,4);return int(n) if n==int(n) else n
def cube(a,b,t):return {'from':a,'to':b,'faces':{f:_share(a,b,f,t) for f in SIDES}}
def faced(a,b,t,**faces):
 """A cuboid whose named faces (south, down, ...) carry their own texture."""
 c=cube(a,b,t)
 for face,texture in faces.items():c['faces'][face]=_share(a,b,face,texture)
 return c
def _between(a,b):
 """The tone half way between two."""
 a,b=(ImageColor.getrgb(c) for c in (a,b));return tuple((x+y)//2 for x,y in zip(a,b))
def outputs():
 out={};tiles={}
 colors={'oak':('#8e6e43','#5f4b33','#b19660'),'brass':('#a18b51','#695d3d','#cfb773'),'glass':('#8caaa6','#728e8a','#bed0c6'),'trench':('#b59d73','#8c7758','#d3bb8e'),'boot':('#65513b','#423b2e','#8f7754'),'cream':('#d8d1b5','#afa990','#efe5c7'),'curtain':('#794841','#5c3733','#9f6454'),'metal':('#9b9d91','#727970','#c2c0ae')}
 for name,(mid,dark,light) in colors.items():
  im=Image.new('RGBA',(16,16),mid);d=ImageDraw.Draw(im);rng=random.Random(138+sum(map(ord,name)))
  # 0.4.840: a speck is half as strong as the material's own lines now that it is a whole pixel on a small part.
  for _ in range(22):x,y=rng.randrange(16),rng.randrange(16);d.point((x,y),fill=_between(mid,dark if rng.randrange(2) else light))
  if name=='oak':
   for x in [2,7,12]:d.line((x,0,x,15),fill=dark);d.line((x+1,2,x+1,13),fill=light)
  elif name=='glass':
   for x,y,long in [(3,1,5),(3,5,4)]:d.line((x,y,x+long,y+long),fill=_between(mid,light))
  elif name=='curtain':
   for x in range(0,16,4):d.line((x,0,x,15),fill=dark);d.line((x+1,0,x+1,15),fill=light)
  tiles[name]=im
 # Carved rail and the folded slip are blank first. Only their unseen state gains marks. 0.4.163: the porch rail is
 # painted white like the rest of the railing, so the carving is cut into the painted wood.
 painted=materials.textures()['rail']
 for name,base in [('rail_written','rail'),('slip','cream'),('slip_written','cream')]:
  im=(painted if base=='rail' else tiles[base]).copy();d=ImageDraw.Draw(im)
  # 0.4.840: the words run in one line along the middle of the rail's two sides, three pixels high, with clean wood at the rail's end
  # and before its post. Its picture had been squeezed onto every side of it.
  if name=='rail_written':
   for first,last in [(0,1),(3,4),(6,9),(11,13),(15,15)]:d.line((first,2,last,2),fill='#564b3b')
  else:
   # 0.4.840: the slip is cut from this corner at its own size, clean paper with its few words on it.
   d.rectangle((0,0,6,7),fill=colors['cream'][0])
   if 'written' in name:
    for y,first,last in [(1,1,2),(1,4,4),(3,1,1),(3,3,4),(5,1,3)]:d.line((first,y,last,y),fill='#564b3b')
  tiles[name]=im
 # 0.4.840: the lacing of the lace-ups and the work boots: a dark tongue under cream laces. It had been a plain cream panel.
 im=Image.new('RGBA',(16,16),'#54442f');d=ImageDraw.Draw(im)
 for y in range(0,16,2):d.line((0,y,15,y),fill='#b8b092')
 tiles['laces']=im
 # 0.4.840: two furled umbrellas for the coatroom's stand: the cloth in folds, strapped round once.
 for name,(mid,dark,light) in {'umbrella_black':('#2e2f35','#212227','#43454d'),'umbrella_red':('#7a343a','#5c262b','#96484c')}.items():
  im=Image.new('RGBA',(16,16),mid);d=ImageDraw.Draw(im)
  for x in range(1,16,2):d.line((x,0,x,15),fill=dark)
  d.line((0,0,15,0),fill=light);d.line((0,3,15,3),fill=light)
  tiles[name]=im
 for half in ['bottom','top']:
  im=Image.new('RGBA',(16,16),(0,0,0,0));d=ImageDraw.Draw(im);d.rectangle((0,0,15,15),outline='#a79570',width=2)
  if half=='bottom':d.rectangle((1,11,14,14),fill='#8e7954');d.rectangle((11,6,12,7),fill='#bfa968')
  for x in range(2,14,2):d.line((x,2,x,13),fill=(100,109,91,95))
  for y in range(2,14,2):d.line((2,y,13,y),fill=(100,109,91,95))
  tiles['screen_'+half]=im
 # 0.4.397 (owner: "please improve the mailbox texture"): the porch's mailbox is a galvanised rural box, drawn as one atlas:
 # the door (u0-6, v0-5) with a rolled rim, a rounded top and a pull latch; the back (u7-13, v0-4); the sides (u0-13, v5-9) and
 # the top (u0-13, v9-15), pressed with ribs and spotted with rust; the painted flag (u13-16, v0-3) and its arm (u13-16, v5-6).
 # The post is weathered cedar, not the oak the old box shared.
 im=Image.new('RGBA',(16,16),(0,0,0,0));d=ImageDraw.Draw(im);rng=random.Random(397)
 tin,shade,shine,rim,rust='#a9adaa','#808683','#c9ccc6','#6d7370','#8a5a3a'
 d.rectangle((0,0,5,4),fill=tin);d.rectangle((0,0,5,4),outline=rim)
 for x,y in [(0,0),(5,0)]:d.point((x,y),fill=(0,0,0,0))
 d.line((1,1,4,1),fill=shine);d.rectangle((2,2,3,2),fill='#3f4441');d.point((2,3),fill=shade);d.point((3,3),fill=shade)
 d.rectangle((7,0,12,3),fill=shade);d.line((7,0,12,0),fill=rim);d.point((9,1),fill=tin);d.point((11,2),fill=rust)
 d.rectangle((0,5,12,8),fill=tin);d.line((0,5,12,5),fill=shine);d.line((0,8,12,8),fill=shade)
 for x in [3,6,9]:d.line((x,5,x,8),fill=shade);d.line((x+1,6,x+1,7),fill=shine)
 d.rectangle((0,9,12,14),fill=tin)
 for y in [10,12,14]:d.line((0,y,12,y),fill=shade)
 for y in [9,11,13]:d.line((0,y,12,y),fill=shine)
 for _ in range(7):x,y=rng.randrange(13),rng.randrange(5,15);d.point((x,y),fill=rust)
 for x,y in [(0,8),(12,8),(0,14),(12,14)]:d.point((x,y),fill=rim)
 d.rectangle((13,0,15,2),fill='#b0372c');d.line((13,0,15,0),fill='#cf5543');d.line((13,2,15,2),fill='#7d2620');d.point((15,1),fill='#7d2620')
 d.rectangle((13,5,15,5),fill='#8e2a22')
 own={'mailbox':im}
 im=Image.new('RGBA',(16,16),'#7d7468');d=ImageDraw.Draw(im);rng=random.Random(3970)
 for x in [1,5,10,14]:d.line((x,0,x,15),fill='#5d564d')
 for x in [3,8,12]:d.line((x,1,x,14),fill='#9a9183')
 for _ in range(10):x,y=rng.randrange(16),rng.randrange(16);d.point((x,y),fill='#4f4942' if rng.randrange(2) else '#a39a8c')
 d.line((0,0,15,0),fill='#5d564d')
 own['mailbox_post']=im
 for name,image in own.items():
  buf=io.BytesIO();image.save(buf,format='PNG');out['textures/block/house_read/'+name+'.png']=buf.getvalue()
 more_tiles(tiles);rooms160.tiles(tiles);kitchen.tiles(tiles);wardrobe.tiles(tiles);porch.tiles(tiles);hall.tiles(tiles);prints.tiles(tiles)
 for name,im in tiles.items():
  buf=io.BytesIO();im.save(buf,format='PNG');out['textures/block/house_read/'+name+'.png']=buf.getvalue()
 textures={n:'the_oldest_house:block/house_read/'+n for n in tiles}
 RAIL,ROPE='the_oldest_house:block/house_read/rail','the_oldest_house:block/house_read/rope'
 def model(name,elements,layer=None,extra=None):
  # 0.4.842: what gives the light is seen lit, whatever falls on it. A lamp's bulb and its shade had been as dim as the wall behind them.
  if not name.endswith('_turned'):
   for e in elements:
    if e['faces'] and all(f['texture'] in GLOWS for f in e['faces'].values()):
     e['neoforge_data']={'block_light':15,'sky_light':15}
     if not any('shade' in f['texture'] for f in e['faces'].values()):e['shade']=False
    else:
     for f in e['faces'].values():
      if f['texture'] in GLOWS:f['neoforge_data']={'block_light':15,'sky_light':15,'ambient_occlusion':False}
     if any(f['texture'] in GLOWS for f in e['faces'].values()):e['shade']=False
  # And what reaches well past its own block is lit alike all over. The game reckons the shade of a corner from the four blocks round it, and past those it only
  # goes on with the sum: a mat two blocks wide lay there black at one end. Where only a piece or two stands up out of the block, as a tap does or the back of
  # a chair, these are lit so by themselves: a whole sink had been brighter than the counter beside it for the sake of its tap.
  past=[e for e in elements if min(e['from'])<-2.5 or max(e['to'])>18.5]
  if len(past)*2>=len(elements) or any(min(e['from'])<-2.5 or max(e['to'][0],e['to'][2])>18.5 for e in past):past=elements
  for e in past:e['neoforge_data']=dict(e.get('neoforge_data',{}),ambient_occlusion=False)
  # Only the pictures it shows: every model had named all of them.
  shown={f['texture'][1:] for e in elements for f in e['faces'].values()};named=dict(textures,**(extra or {}))
  data={'ambientocclusion':True,'textures':dict({k:v for k,v in named.items() if k in shown},particle=textures.get(name,textures['oak'])),'elements':elements}
  if layer:data['render_type']='minecraft:'+layer
  out['models/block/read_'+name+'.json']=(flicker.dumps(data,indent=2)+'\n').encode()
 parts=['wool','trench','barn','wool_boots','trench_boots','barn_boots','towel','mirror','mirror_top','umbrella','radiator','curtain','rail','swing','mailbox','plate','covered_mirror']
 for n in parts:
  if n in ['wool','trench','barn']:
   # 0.4.160: each coat hangs on its own wall hook and has its own cut: a long charcoal overcoat, a belted tan trench, a
   # short olive barn jacket with a corduroy collar.
   # 0.4.840: the hanger's wire reaches up to the hook; the coats had hung a pixel under it, on nothing.
   frame=[cube([7,28,0],[9,29,3],'brass'),cube([7,29,2],[9,31,3],'brass'),cube([7.5,27,2.1],[8.5,28,2.9],'metal'),cube([3,26,1.5],[13,27,3.5],'oak')]
   # 0.4.846: each box shows its own part of the coat's front (rooms160.hanging), shoulders and sleeves too.
   top={'wool':3,'trench':5,'barn':13}[n];piece=lambda a,b,side=rooms160.SIDE:rooms160.hung(faced,n+'_front',n,a,b,side)
   garment=[piece([3,22,2],[13,26,7],rooms160.SLEEVE)]+[piece([x,top+4,2.6],[x+2,22.5,6.4],rooms160.SLEEVE) for x in (2,12)]
   if n=='trench':garment+=[piece([4,12,2.2],[12,25,6.8]),piece([3.5,top,2],[12.5,12.5,7]),faced([3.8,11,1.9],[12.2,12.2,7.1],('trench_belt',0,8),south=('trench_belt',0,0)),cube([3.2,25.5,3.5],[5,26.5,5.5],n),cube([11,25.5,3.5],[12.8,26.5,5.5],n)]
   else:garment+=[piece([4,top,2.2],[12,25,6.8]),cube([4.5,25.5,1.8],[11.5,26.8,6],'boot') if n=='barn' else piece([4.5,25.5,1.8],[11.5,26.8,6])]
   model(n,frame+garment);model(n+'_turned',frame)
  elif 'boots' in n:
   # Tall heavy leather lace-ups, black heeled ankle boots, tan work boots on a thick sole.
   pair=lambda make:[e for x in (0,8) for e in make(x)]
   if n=='wool_boots':elements=pair(lambda x:[cube([x+2,0,3],[x+7,1,13],'sole'),cube([x+2.2,1,3.2],[x+6.8,4,12.8],'boot'),cube([x+2.4,4,8],[x+6.6,11,12.6],'boot'),cube([x+3,4.2,7.9],[x+6,10,8.1],'laces')])
   elif n=='trench_boots':elements=pair(lambda x:[cube([x+3,0,10],[x+6,2.5,13],'boot_black'),cube([x+3,0,3],[x+6,1,6],'boot_black'),cube([x+2.5,1,3.2],[x+6.5,5,12.5],'boot_black'),cube([x+2.7,5,8],[x+6.3,8.5,12.3],'boot_black')])
   else:elements=pair(lambda x:[cube([x+1.5,0,2.5],[x+7,2,13],'sole'),cube([x+2,2,3],[x+6.5,7,12.5],'boot_tan'),cube([x+2.2,7,7],[x+6.3,8,12.3],'boot'),cube([x+2.8,3,2.9],[x+5.7,6.8,3.05],'laces')])
   model(n,elements);model(n+'_turned',[cube([2,0,3],[14,.5,13],'rubber')])
  elif n in ['mirror','mirror_top']:
   low,high=(0,15) if n=='mirror_top' else (1,16)
   elements=[cube([0,0,0],[1,16,2],'brass'),cube([15,0,0],[16,16,2],'brass'),cube([1,low,0],[15,high,.5],'oak'),cube([1,low,.55],[15,high,.7],'glass'),cube([1,15 if n=='mirror_top' else 0,0],[15,16 if n=='mirror_top' else 1,2],'brass')];model(n,elements);model(n+'_turned',[cube([0,0,0],[16,16,2],'oak')])
  elif n=='umbrella':
   # 0.4.840: two umbrellas stand in it, and the slip hangs folded over the rail on the side toward the hall. It had been an empty
   # frame with a white card lying on the air half way up.
   posts=[cube([x,1,z],[x+1,13,z+1],'brass') for x in [3,12] for z in [3,12]]
   rails=[cube([3,13,3],[13,14,4],'brass'),cube([3,13,12],[13,14,13],'brass'),cube([3,13,4],[4,14,12],'brass'),cube([12,13,4],[13,14,12],'brass')]
   def furled(x,z,top,cloth,handle):return [cube([x+.5,1,z+.5],[x+1.5,2.5,z+1.5],'metal'),cube([x,2.5,z],[x+2,top,z+2],(cloth,0,0)),cube([x+.5,top,z+.5],[x+1.5,top+1,z+1.5],'metal')]+handle
   crook=[cube([7.5,12,9.5],[8.5,16,10.5],'boot'),cube([7.5,15,7.5],[8.5,16,9.5],'boot'),cube([7.5,13.5,7.5],[8.5,15,8.5],'boot')]
   knob=[cube([9.5,11,5.5],[10.5,13.5,6.5],'boot'),cube([9,13.5,5],[11,15,7],'boot')]
   elements=[cube([3,0,3],[13,1,13],'brass')]+posts+rails+furled(7,9,11,'umbrella_black',crook)+furled(9,5,10,'umbrella_red',knob)
   slip=[cube([2.7,14.05,5],[4.3,14.3,11],'slip'),cube([4.05,10.5,5],[4.3,14.05,11],'slip')]
   model(n,elements+slip+[cube([2.7,7.5,5],[2.95,14.05,11],'slip')]);model(n+'_written',elements+slip+[faced([2.7,7.5,5],[2.95,14.05,11],'slip',west=('slip_written',0,0))])
  elif n=='covered_mirror':model(n,[cube([0,0,.2],[16,16,2.2],'cream')])
  elif n=='radiator':model(n,[cube([x,1,0],[x+1.5,14,3],'metal') for x in [1,4,7,10,13]]+[cube([0,3,.5],[16,5,2.5],'metal'),cube([0,11,.5],[16,13,2.5],'metal')])
  elif n=='towel':model(n,[cube([2,0,2],[14,3,14],'cream'),cube([3,3.05,3],[13,4,13],'cream')])
  elif n=='curtain':model(n,[cube([0,0,1],[16,16,3],'curtain')])
  elif n=='rail':
   # 0.4.163 (owner: "other texture issue"): the last section of the white porch railing, by the steps: an end post and a
   # top rail reaching on into the next rail's post, as a fence joins, with the words carved along it. Below it stays open,
   # the gap a reader on the lawn looks through at the lit window.
   def section(top):return [cube([11,0,6],[15,16,10],'rail'),faced([-6,12,7],[12,15,9],'rail',north=top,south=top)]
   model(n,section('rail'),extra={'rail':RAIL});model(n+'_written',section('rail_written'),extra={'rail':RAIL})
  elif n=='swing':
   # 0.4.163 (owner: "swing textures are still disconnected"): two of these make one plank seat at sitting height, each
   # hung by its rope, which runs up into the rope above as the chain template does.
   rope=[{'from':[6.5,8,8],'to':[9.5,16,8],'rotation':{'origin':[8,8,8],'axis':'y','angle':45},'shade':False,'faces':{'north':{'uv':[0,0,3,8],'texture':'#rope'},'south':{'uv':[0,0,3,8],'texture':'#rope'}}},
         {'from':[8,8,6.5],'to':[8,16,9.5],'rotation':{'origin':[8,8,8],'axis':'y','angle':45},'shade':False,'faces':{'west':{'uv':[3,0,6,8],'texture':'#rope'},'east':{'uv':[3,0,6,8],'texture':'#rope'}}}]
   model(n,[cube([0,6,3],[16,8,13],'oak')]+rope,extra={'rope':ROPE})
   # 0.4.172 (owner: "The rope swing should be interactive"): while a reader swings, the seat and its ropes are drawn moving
   # with them (HouseReadSwing), and the still ones are hidden.
   model(n+'_turned',[],extra={'rope':ROPE})
  elif n=='mailbox':
   # 0.4.397: a rural box on a cedar post and cross-board, the door to the north with a latch, a rounded top in two steps, and
   # the flag down along its east side (the box is empty). Every face is mapped to its own part of the atlas, pixel for pixel. 0.4.846: the two steps of
   # its top too, which had each shown the whole of it.
   def mb(a,b,t,**uv):return {'from':a,'to':b,'faces':{f:dict({'texture':'#'+t,'uv':u[:4]},**({'rotation':u[4]} if len(u)>4 else {})) for f,u in uv.items()}}
   side,top,door,back=[0,5,13,9],[0,9,13,15,90],[0,1,6,5],[7,0,13,4]
   model(n,[
    mb([7,0,7],[9,12.5,9],'mailbox_post',north=[7,3.5,9,16],south=[7,3.5,9,16],east=[7,3.5,9,16],west=[7,3.5,9,16],down=[7,7,9,9]),
    mb([5,12.5,3],[11,13,15],'mailbox_post',north=[5,0,11,.5],south=[5,0,11,.5],east=[1,0,13,.5],west=[1,0,13,.5],up=[5,1,11,13],down=[5,1,11,13]),
    mb([5,13,2],[11,17,15],'mailbox',south=back,east=side,west=side,up=top,down=top),
    mb([5.5,17,2],[10.5,17.75,15],'mailbox',north=[.5,0,5.5,.75],south=[7.5,0,12.5,.75],east=[0,5,13,5.75],west=[0,5,13,5.75],up=[0,9.5,13,14.5,90]),
    mb([6.5,17.75,2],[9.5,18.25,15],'mailbox',north=[1.5,0,4.5,.5],south=[8.5,0,11.5,.5],east=[0,5,13,5.5],west=[0,5,13,5.5],up=[0,10.5,13,13.5,90]),
    mb([5,13,1.6],[11,17,2],'mailbox',north=door,east=[0,1,.4,5],west=[5.6,1,6,5],up=[0,4,6,4.4],down=[0,4,6,4.4]),
    mb([7.5,14.8,1.2],[8.5,15.6,1.6],'mailbox',north=[2,2,3,3],east=[2,2,3,3],west=[2,2,3,3],up=[2,2,3,3],down=[2,2,3,3]),
    mb([11,15,6],[11.3,15.6,13],'mailbox',east=[13,5,16,5.6],west=[13,5,16,5.6],up=[13,5,16,5.3],down=[13,5,16,5.3]),
    mb([11,14.4,3.2],[11.3,16.6,6],'mailbox',east=[13,0,16,2.2],west=[13,0,16,2.2],north=[13,0,13.3,2.2],south=[13,0,13.3,2.2],up=[13,0,16,.3],down=[13,2,16,2.3]),
   ],layer='cutout',extra={k:'the_oldest_house:block/house_read/'+k for k in own})
  else:model(n,[cube([3,0,3],[13,.6,13],'cream'),cube([4,.65,4],[12,.9,12],'food')])
 more_models(out,model,cube,faced);rooms160.models(model,cube,faced);kitchen.models(model,cube,faced);wardrobe.models(model,cube,faced);porch.models(model,cube,faced);hall.models(model,cube,faced)
 parts+=EXTRA_PARTS+rooms160.PARTS+kitchen.PARTS+wardrobe.PARTS+porch.PARTS+hall.PARTS
 out['textures/block/house_read/radar.png.mcmeta']=(flicker.dumps({'animation':{'frametime':8}},indent=2)+'\n').encode()
 out['textures/block/house_read/juke_tube.png.mcmeta']=(flicker.dumps({'animation':{'frametime':3,'width':32,'height':32}},indent=2)+'\n').encode()
 out['textures/block/house_read/snow.png.mcmeta']=(flicker.dumps({'animation':{'frametime':2}},indent=2)+'\n').encode()
 hall.extra(out,flicker.dumps)
 variants={}
 for n in parts:
  # 0.4.782: the hall's parts show both turned and lifted.
  if n in hall.PARTS:
   for face,rot in [('south',0),('west',90),('north',180),('east',270)]:
    for turned in [False,True]:
     for lifted in range(4):variants[f'part={n},facing={face},lifted={lifted},turned={str(turned).lower()}']={'model':'the_oldest_house:block/read_'+hall.variant(n,turned,lifted),'y':rot}
   continue
  for face,rot in [('south',0),('west',90),('north',180),('east',270)]:
   for turned in [False,True]:
    for writing in [False,True]:
     suffix='_turned' if turned and n in parts[:6]+wardrobe.PARTS+['mirror','mirror_top','swing'] else '_written' if writing and n in ['rail','umbrella'] else ''
     if n in ['glasses','phone','light_switch','tap','sink']+rooms160.TURNED and turned:suffix='_turned'
     if n in ['calendar','postcard','jukebox'] and writing:suffix='_written'
     if n in kitchen.PARTS:suffix='_turned' if turned and n in kitchen.TURNED else '_written' if writing and n in kitchen.WRITTEN else ''
     if n in porch.PARTS:suffix='_turned' if turned and n in porch.TURNED else '_written' if writing and n in porch.WRITTEN else ''
     if n=='crt':
      # 0.4.783: the knock hall's set turned is off (dark glass); on snow's channel the client draws the hall from behind over it.
      if writing:continue
      for selected in range(4):
       variants[f'part=crt,facing={face},lifted={selected},turned={str(turned).lower()}']={'model':'the_oldest_house:block/read_crt'+('_off' if turned else '_channel_'+str(selected) if selected else ''),'y':rot}
      continue
     if n.startswith('routine_'):
      if turned or writing:continue
      for selected in range(4):
       suffix=('_lifted_'+str(selected) if selected else '') if n.startswith('routine_') else ('_channel_'+str(selected) if selected else '')
       variants[f'part={n},facing={face},lifted={selected}']={'model':'the_oldest_house:block/read_'+n+suffix,'y':rot}
     else:variants[f'part={n},facing={face},turned={str(turned).lower()},writing={str(writing).lower()}']={'model':'the_oldest_house:block/read_'+n+suffix,'y':rot}
 out['blockstates/read_fitting.json']=(flicker.dumps({'variants':variants},indent=2)+'\n').encode()
 variants={}
 for half in ['lower','upper']:
  for hinge in ['left','right']:
   for opened in [False,True]:
    n=('bottom' if half=='lower' else 'top')+'_'+hinge+('_open' if opened else '')
    out['models/block/read_screen_'+n+'.json']=(flicker.dumps({'parent':'minecraft:block/door_'+n,'render_type':'minecraft:cutout','textures':{'bottom':textures['screen_bottom'],'top':textures['screen_top']}},indent=2)+'\n').encode()
    for face,rot in [('east',0),('south',90),('west',180),('north',270)]:variants[f'facing={face},half={half},hinge={hinge},open={str(opened).lower()}']={'model':'the_oldest_house:block/read_screen_'+n,'y':(rot+(90 if hinge=='left' else -90) if opened else rot)%360}
 out['blockstates/read_screen_door.json']=(flicker.dumps({'variants':variants},indent=2)+'\n').encode()
 for name in parts[:6]+wardrobe.PARTS:out['models/item/read_'+name+'.json']=(flicker.dumps({'parent':'the_oldest_house:block/read_'+name,'display':{'gui':in_slot(json.loads(out['models/block/read_'+name+'.json'])['elements'],{'rotation':[20,-35,0],'scale':[.65]*3})}},indent=2)+'\n').encode()
 # 0.4.161: the worn coats and boots, each drawn to its own fitted mesh layout.
 for n,im in {**rooms160.worn(),**wardrobe.worn()}.items():
  buf=io.BytesIO();im.save(buf,format='PNG');out['textures/entity/house_read/'+n+'.png']=buf.getvalue()
 # 0.4.160: flat sprites for everything held in the hand; an empty cone is its own picture.
 for name,im in rooms160.sprites().items():
  buf=io.BytesIO();im.save(buf,format='PNG');out['textures/item/read_'+name+'.png']=buf.getvalue()
 for name in rooms160.SPRITES:
  if name=='cone_empty':continue
  data={'parent':'minecraft:item/generated','textures':{'layer0':'the_oldest_house:item/read_'+name}}
  if name=='cone':data['overrides']=[{'predicate':{'custom_model_data':1},'model':'the_oldest_house:item/read_cone_empty'}]
  out['models/item/read_'+name+'.json']=(flicker.dumps(data,indent=2)+'\n').encode()
 out['models/item/read_cone_empty.json']=(flicker.dumps({'parent':'minecraft:item/generated','textures':{'layer0':'the_oldest_house:item/read_cone_empty'}},indent=2)+'\n').encode()
 # 0.4.846: the dog's ball in the hand shows its pictures as it does in the grass. The whole of them had been pressed onto its four pixels.
 ball=faced([6,6,6],[10,10,10],('ball',6,6),up=('ball',0,1),down=('ball',0,1));palm=lambda turn,up,size:{'rotation':turn,'translation':[0,up,0],'scale':[size]*3}
 out['models/item/read_ball.json']=(flicker.dumps({'textures':{t:'the_oldest_house:block/house_read/ball' for t in ('ball','particle')},'elements':[ball],'display':{'gui':{'rotation':[30,225,0],'scale':[2.4]*3},'ground':{'translation':[0,-2,0],'scale':[1]*3},'fixed':{'scale':[2]*3},
  **{'thirdperson_'+hand:palm([75,45,0],2.5,1) for hand in ('righthand','lefthand')},**{'firstperson_'+hand:palm([0,45,0],1,1.6) for hand in ('righthand','lefthand')}}},indent=2)+'\n').encode()
 # 0.4.160: the rooms' own building materials.
 for name,im in materials.textures().items():
  buf=io.BytesIO();im.save(buf,format='PNG');out['textures/block/house_read/'+name+'.png']=buf.getvalue()
 materials.blocks(out)
 # 0.4.842: what falls on the boat shelter's lake.
 for name,im in (('lake_rain',materials.rain()),('lake_rings',materials.rings())):buf=io.BytesIO();im.save(buf,format='PNG');out['textures/environment/'+name+'.png']=buf.getvalue()
 kitchen.write(out,textures)
 # 0.4.159: the House's version of a reader wears these over their own skin, only in glass and copies.
 # 0.4.223 (owner: "weird glasses overlay?"): the near-black frames covered the pupils and read as a band across the eyes. Thin
 # gold wire now: rims over each lens and a bridge across the brow row, the lenses themselves open over both eye pixels, a rim
 # at each outer and inner edge on the eye row, hinges at the sides, and two arms back to the ears (their own cubes, at 20,0).
 im=Image.new('RGBA',(64,32),(0,0,0,0));d=ImageDraw.Draw(im);rim='#9b7b3c';lit='#caa65c';bridge='#7f6431'
 for col,c in enumerate([None,rim,lit,bridge,bridge,lit,rim,None]):
  if c:d.point((1+col,1),fill=c)
 for col in (0,3,4,7):d.point((1+col,2),fill=rim)
 for x in (0,9):d.line((x,1,x,2),fill=rim)
 d.rectangle((20,0,31,5),fill=rim)
 buf=io.BytesIO();im.save(buf,format='PNG');out['textures/entity/house_read/specs.png']=buf.getvalue()
 # 0.4.223: what the reader sees with the waiting room's reading glasses on: the rims, out of focus, at the edges of sight.
 view=Image.new('RGBA',(320,180),(0,0,0,0));v=ImageDraw.Draw(view)
 for x0 in (8,166):v.rounded_rectangle((x0,26,x0+146,190),radius=46,outline=(58,44,22,170),width=7)
 v.arc((146,18,174,46),200,340,fill=(58,44,22,170),width=6)
 from PIL import ImageFilter
 view=view.filter(ImageFilter.GaussianBlur(5))
 buf=io.BytesIO();view.save(buf,format='PNG');out['textures/gui/house_read/reading_glasses.png']=buf.getvalue()
 im=Image.new('RGBA',(64,32),(0,0,0,0));d=ImageDraw.Draw(im);rng=random.Random(159)
 for y in range(0,10):
  for x in range(0,18):v=34+rng.randrange(18);d.point((x,y),fill=(v,v-2,v-4,236))
 buf=io.BytesIO();im.save(buf,format='PNG');out['textures/entity/house_read/veil.png']=buf.getvalue()
 return out
def audit_models(out):
 for path,raw in out.items():
  if not path.startswith('models/block/'):continue
  elements=json.loads(raw).get('elements',[])
  for i,left in enumerate(elements):
   for right in elements[i+1:]:
    for axis in range(3):
     for side in ['from','to']:
      if abs(left[side][axis]-right[side][axis])>1e-8:continue
      others=[a for a in range(3) if a!=axis]
      if all(min(left['to'][a],right['to'][a])-max(left['from'][a],right['from'][a])>1e-8 for a in others):raise AssertionError(f'Overlapping coplanar exterior faces: {path}, axis {axis}, {side}')
def geometry(out):
 parts=['wool','trench','barn','wool_boots','trench_boots','barn_boots','towel','mirror','mirror_top','umbrella','radiator','curtain','rail','swing','mailbox','plate','covered_mirror']+EXTRA_PARTS+rooms160.PARTS+kitchen.PARTS+wardrobe.PARTS+porch.PARTS+hall.PARTS
 def held(e):
  # A pipe that leans (0.4.842, the swing's frame) takes up the space it is seen in, as far as its cell goes up and down.
  turn=e.get('rotation')
  if not turn or turn['axis']!='x':return e['from']+e['to']
  a,(_,oy,oz)=math.radians(turn['angle']),turn['origin'];at=[((y-oy)*math.cos(a)-(z-oz)*math.sin(a)+oy,(y-oy)*math.sin(a)+(z-oz)*math.cos(a)+oz) for y in (e['from'][1],e['to'][1]) for z in (e['from'][2],e['to'][2])]
  return [_pixels(v) for v in (e['from'][0],max(0,min(y for y,_ in at)),min(z for _,z in at),e['to'][0],min(16,max(y for y,_ in at)),max(z for _,z in at))]
 def array(elements):return 'new double[][]{'+','.join('{'+','.join(str(v) for v in held(e))+'}' for e in elements)+'}'
 lines=['package io.github.knaitoe.theoldesthouse.labyrinth;','', '// Generated by tools/draw_house_read.py from the exact shipped model cuboids.', 'import java.util.EnumMap;', 'import net.minecraft.world.level.block.Block;', 'import net.minecraft.world.level.block.HorizontalDirectionalBlock;', 'import net.minecraft.world.level.block.state.BlockState;', 'import net.minecraft.world.phys.shapes.*;', 'import static io.github.knaitoe.theoldesthouse.labyrinth.HouseReadPropBlock.*;', '', 'public final class HouseReadGeometry {', '    private static final EnumMap<Part,VoxelShape[]> SHAPES=new EnumMap<>(Part.class);', '    static {']
 for name in parts:
  normal=json.loads(out['models/block/read_'+name+'.json'])['elements'];turned=json.loads(out.get('models/block/read_'+name+'_turned.json',out['models/block/read_'+name+'.json']))['elements'];lines.append('        add(Part.'+name.upper()+','+array(normal)+','+array(turned)+');')
 for name in hall.LIFTED:
  for index in range(1,4):lines.append('        lifted(Part.'+name.upper()+','+str(index)+','+array(json.loads(out['models/block/read_'+hall.variant(name,False,index)+'.json'])['elements'])+');')
 for name in ['routine_a','routine_b','routine_c','routine_d','routine_e','routine_f','routine_g','routine_h']:
  for index in range(1,4):lines.append('        lifted(Part.'+name.upper()+','+str(index)+','+array(json.loads(out['models/block/read_'+name+'_lifted_'+str(index)+'.json'])['elements'])+');')
 lines+=['    }', '    private HouseReadGeometry(){}', '    private static void add(Part part,double[][] normal,double[][] turned){', '        var states=new VoxelShape[8];', '        for(int state=0;state<8;state++){var result=Shapes.empty();for(var v:(state<4?normal:turned)){double x=v[0],y=v[1],z=v[2],X=v[3],Y=v[4],Z=v[5];for(int n=0;n<state%4;n++){double next=16-Z,NEXT=16-z;z=x;Z=X;x=next;X=NEXT;}result=Shapes.or(result,Block.box(x,y,z,X,Y,Z));}states[state]=result.optimize();}', '        SHAPES.put(part,states);', '    }', '    private static void lifted(Part part,int index,double[][] cubes){var states=SHAPES.get(part);if(states.length<32)states=java.util.Arrays.copyOf(states,32);for(int r=0;r<4;r++){var shape=Shapes.empty();for(var v:cubes){double x=v[0],y=v[1],z=v[2],X=v[3],Y=v[4],Z=v[5];for(int n=0;n<r;n++){double next=16-Z,NEXT=16-z;z=x;Z=X;x=next;X=NEXT;}shape=Shapes.or(shape,Block.box(x,y,z,X,Y,Z));}states[index*8+r]=states[index*8+4+r]=shape.optimize();}SHAPES.put(part,states);}',
 '    public static VoxelShape shape(BlockState state){int rotation=switch(state.getValue(HorizontalDirectionalBlock.FACING)){case WEST->1;case NORTH->2;case EAST->3;default->0;};var states=SHAPES.get(state.getValue(PART));return states[rotation+(state.getValue(TURNED)?4:0)+(states.length>8?state.getValue(LIFTED)*8:0)];}', '}', '']
 return '\n'.join(lines).encode()
if __name__=='__main__':
 p=argparse.ArgumentParser(description=__doc__);p.add_argument('--check',action='store_true');args=p.parse_args();out=outputs();audit_models(out)
 for path,raw in out.items():
  dest=A/path
  if args.check:assert dest.read_bytes()==raw,path
  else:dest.parent.mkdir(parents=True,exist_ok=True);dest.write_bytes(raw)
 dest=ROOT/'src/main/java/io/github/knaitoe/theoldesthouse/labyrinth/HouseReadGeometry.java';raw=geometry(out)
 if args.check:assert dest.read_bytes()==raw,'shared native cuboids'
 else:dest.write_bytes(raw)
 print(f'{len(out)} native resources and shared collision match; no overlapping coplanar exterior faces.' if args.check else f'Wrote {len(out)} native resources and shared collision.')

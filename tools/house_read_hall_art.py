"""0.4.782: Further Down, the knock hall: the light under its doors, its peepholes and the things that come out from under them.

Every door has a peephole (a pinprick of warm light, or black once something is looking through it) and a lamp over it. Under the
music and dog doors a warm strip of light, which feet break pair by pair (lifted 1 and 2) until it is blocked end to end (lifted 3);
under the television's a blue flicker. The water door's foot seeps and then pools (lifted 1 to 3), and its peephole streams and
pours (lifted 1 to 3, the face bowed at 3). The kid's door has "hit me" carved low in it. The card, the collar tag and the small
rubber ball lie on the hall carpet.

0.4.783: behind the old woman's door, newspapers stacked to the ceiling in bundles (lifted: four ways of stacking them), a child's coat
on a low hook, and under her door the light broken by her shape sitting against it."""
from PIL import Image,ImageDraw
import random
from redrawn import art
PARTS=['under_light','under_blue','under_water','peephole','carving','hall_lamp','invitation','collar_tag','rubber_ball','newspapers','child_coat','under_shadow','threshold']
TURNED=['under_light','under_blue','peephole','hall_lamp']
LIFTED=['under_light','under_water','peephole','newspapers']
WRITTEN=[]
def _rng(name):return random.Random(7820+sum(map(ord,name))*13)
def variant(n,turned,lifted):
 """The model a hall part's state shows. The light under a door that has gone out is dark however many feet stand there."""
 name=n
 if n in TURNED and turned:name+='_turned'
 if n in LIFTED and lifted and not(n=='under_light' and turned):name+='_lifted_'+str(lifted)
 return name
def variants():
 return sorted({variant(n,t,k) for n in PARTS for t in (False,True) for k in range(4)})
def tiles(out):
 # Warm lamplight spilled on a carpet, brightest at the door's edge.
 im=Image.new('RGBA',(16,16));d=ImageDraw.Draw(im)
 for y in range(16):d.line((0,y,15,y),fill=(255,226-y*3,150-y*4,255))
 out['hall_light']=im
 # The same strip with nothing lit: shadow on the carpet.
 im=Image.new('RGBA',(16,16),'#2a221d');d=ImageDraw.Draw(im);rng=_rng('shadow')
 for _ in range(20):d.point((rng.randrange(16),rng.randrange(16)),fill=rng.choice(['#241d19','#30271f']))
 out['hall_shadow']=im
 # A television's light under a door: four frames of uneven blue, flickering.
 im=Image.new('RGBA',(16,64));d=ImageDraw.Draw(im);rng=_rng('blue')
 for f,base in enumerate([(120,170,235),(80,120,200),(150,195,250),(95,140,215)]):
  for y in range(16):
   for x in range(16):
    j=rng.randrange(-18,18);d.point((x,f*16+y),fill=(max(0,min(255,base[0]+j)),max(0,min(255,base[1]+j)),max(0,min(255,base[2]+j)),255))
 out['hall_blue']=im
 # Water on the carpet: a dark wet stain with a lighter sheen.
 im=Image.new('RGBA',(16,16),(52,64,72,200));d=ImageDraw.Draw(im);rng=_rng('water')
 for _ in range(26):d.point((rng.randrange(16),rng.randrange(16)),fill=rng.choice([(90,112,126,210),(40,50,58,200),(120,146,160,190)]))
 out['hall_water']=im
 # The door's cream paint dark with water, run down in streaks. 0.4.786 (owner: "particles are slightly messed up for the water
 # door"): this was dark brown wood, so on the cream doors the water read as two brown sticks.
 im=Image.new('RGBA',(16,16),(176,171,156,255));d=ImageDraw.Draw(im);rng=_rng('wet')
 for x in range(1,16,3):d.line((x,0,x,15),fill=(156,152,139,255))
 for x in range(2,16,5):d.line((x,rng.randrange(6),x,15),fill=(198,206,206,255))
 for _ in range(12):d.point((rng.randrange(16),rng.randrange(16)),fill=rng.choice([(214,224,228,255),(146,142,130,255)]))
 out['hall_wet']=im
 # 0.4.786: water running down the face, thin and clear: pale, with a light catching it along its length.
 im=Image.new('RGBA',(16,16),(176,204,218,150));d=ImageDraw.Draw(im);rng=_rng('trickle')
 for x in range(16):
  if x%4==1:d.line((x,0,x,15),fill=(236,246,250,210))
  elif x%4==3:d.line((x,0,x,15),fill=(132,164,182,170))
 for _ in range(10):d.point((rng.randrange(16),rng.randrange(16)),fill=(250,253,255,230))
 out['hall_trickle']=im
 # The peephole's lens: lit warm, or black.
 im=Image.new('RGBA',(16,16),'#ffe2a0');d=ImageDraw.Draw(im);d.rectangle((5,5,10,10),fill='#fff3cf')
 out['peep_lit']=im
 im=Image.new('RGBA',(16,16),'#0b0908')
 out['peep_dark']=im
 # A lamp's glass shade, lit and unlit.
 im=Image.new('RGBA',(16,16),'#f6e7bf');d=ImageDraw.Draw(im)
 for y in range(0,16,4):d.line((0,y,15,y),fill='#efd9a6')
 out['hall_glass']=im
 im=Image.new('RGBA',(16,16),'#77705f');d=ImageDraw.Draw(im)
 for y in range(0,16,4):d.line((0,y,15,y),fill='#6a6455')
 out['hall_glass_off']=im
 # "hit me", cut into the door's paint by a child, low and uneven: the bare wood shows in the scratches. The top half of the tile
 # carries the letters at twice the hall's grain; the decal shows its top left 28 by 14.
 im=Image.new('RGBA',(32,32),(0,0,0,0));d=ImageDraw.Draw(im)
 letters={'h':['100','100','111','101','101'],'i':['1','0','1','1','1'],'t':['010','111','010','010','011'],
          'm':['00000','11010','10101','10101','10101'],'e':['000','111','101','110','011']}
 x=1
 for ch,dy in zip('hit me',[3,5,3,0,6,4]):
  if ch==' ':x+=3;continue
  rows=letters[ch]
  for r,row in enumerate(rows):
   for c,bit in enumerate(row):
    if bit=='1':d.point((x+c,dy+r),fill='#d9b98a');d.point((x+c,dy+r+1),fill=(60,40,26,255)) if (r==len(rows)-1 or rows[r+1][c]!='1') else None
  x+=len(rows[0])+1
 out['hall_carving']=im
 # A dog's collar tag: worn brass, the name scratched off.
 im=Image.new('RGBA',(16,16),'#b8a260');d=ImageDraw.Draw(im);rng=_rng('tag')
 for _ in range(30):d.point((rng.randrange(16),rng.randrange(16)),fill=rng.choice(['#9c8749','#d1bd7d','#a89252']))
 for x in range(3,13):d.point((x,7+(x%2)),fill='#7b6a37')
 # 0.4.840: the tag is two and a half pixels wide and shows only this corner: worn brass and one scratch through the name. The row of dots
 # had turned into a checkerboard on it.
 d.rectangle((3,6,5,8),fill='#b8a260');d.line((3,6,5,6),fill='#d1bd7d');d.line((3,7,4,7),fill='#7b6a37')
 out['hall_tag']=im
 # A small red rubber ball, scuffed.
 im=Image.new('RGBA',(16,16),'#b8322b');d=ImageDraw.Draw(im);rng=_rng('ball')
 d.rectangle((3,3,6,6),fill='#d65a4f')
 for _ in range(14):d.point((rng.randrange(16),rng.randrange(16)),fill=rng.choice(['#9a2822','#c4433a']))
 out['hall_rubber']=im
 # 0.4.783: the edges of newspapers in a bundle, yellowed, page on page, the bundles tied with twine.
 im=Image.new('RGBA',(16,16),'#d6cdb4');d=ImageDraw.Draw(im);rng=_rng('papers')
 for y in range(16):d.line((0,y,15,y),fill=rng.choice(['#d8d0b8','#c9c0a5','#e3dcc6','#cfc6ab']) if y%5 else '#a89e84')
 for y in range(16):d.point((7,y),fill='#8a6f48');d.point((8,y),fill='#6f5838')
 out['hall_papers']=im
 # A small coat, faded blue, two buttons, and its lining showing at the hood.
 im=Image.new('RGBA',(16,16),'#5a7fa8');d=ImageDraw.Draw(im);rng=_rng('coat')
 for _ in range(26):d.point((rng.randrange(16),rng.randrange(16)),fill=rng.choice(['#4f7299','#6489b2','#527699']))
 # 0.4.846: its front lies in the upper left corner at the coat's own size, a letter to a pixel from x 2 and y 13.5 on, and each box shows its own part of it.
 front=art("""
  ...lttttl...
  ...lttttl...
  ..lllddlll..
  .....db.....
  .....d......
  .....d......
  .....db.....
  ..ll.d.lll..
  dddd.d.ddddd
  .....db.....
  ..dddddddd..""",dict(l='#6f94bb',d='#466686',b='#d9cfa8',t='#c9b48a'));im.paste(front,(0,0),front)
 out['hall_coat']=im
def extra(out,dumps):
 out['textures/block/house_read/hall_blue.png.mcmeta']=(dumps({'animation':{'frametime':3}},indent=2)+'\n').encode()
def _glow(e,light=15):
 e['shade']=False;e['neoforge_data']={'block_light':light,'sky_light':light};return e
def models(model,cube,faced):
 C=cube;M=model
 # The light under a door, spilled on the carpet against it (north, the door, at facing south). Feet break it in pairs.
 gaps={0:[],1:[(5.5,7.5),(8.5,10.5)],2:[(1.5,3.5),(5.5,7.5),(8.5,10.5),(12.5,14.5)]}
 for k,cut in gaps.items():
  pieces,x=[],0
  for a,b in cut+[(16,16)]:
   if a>x:pieces.append(_glow(C([x,0,0],[a,.2,2.5],'hall_light')))
   if b>a:pieces.append(C([a,0,0],[b,.2,2.5],'hall_shadow'))
   x=b
  M('under_light'+('' if k==0 else '_lifted_'+str(k)),pieces,layer='cutout')
 M('under_light_lifted_3',[C([0,0,0],[16,.2,2.5],'hall_shadow')],layer='cutout')
 M('under_light_turned',[C([0,0,0],[16,.2,2.5],'hall_shadow')],layer='cutout')
 M('under_blue',[_glow(C([0,0,0],[16,.2,2],'hall_blue'))],layer='cutout')
 M('under_blue_turned',[C([0,0,0],[16,.2,2],'hall_shadow')],layer='cutout')
 # Under the water door: a dry dark gap, a seep, spreading, and a wide pool with the door's face bowed out above it.
 M('under_water',[C([0,0,0],[16,.2,1],'hall_shadow')],layer='cutout')
 # 0.4.786: the water from the peephole runs on down the lower half of the door into the seep.
 M('under_water_lifted_1',[C([0,0,0],[16,.2,1],'hall_shadow'),C([5,0,1],[11,.25,3],'hall_water'),C([7.5,.22,0],[8.5,16,.25],'hall_trickle')],layer='translucent')
 M('under_water_lifted_2',[C([0,0,0],[16,.2,1],'hall_shadow'),C([2,0,1],[14,.25,6],'hall_water'),C([7.4,.22,0],[8.6,16,.3],'hall_trickle')],layer='translucent')
 M('under_water_lifted_3',[C([0,0,1.5],[16,.25,10],'hall_water'),C([1,0,0],[15,16,1.5],'hall_wet'),C([7.4,.27,1.5],[8.6,16,1.7],'hall_trickle')],layer='translucent')
 # The peephole, at eye height in the door's upper half: a brass ring round a lens.
 def ring(z0,z1):
  return [C([7,10,z0],[9,10.5,z1],'brass'),C([7,8.5,z0],[9,9,z1],'brass'),C([7,9,z0],[7.5,10,z1],'brass'),C([8.5,9,z0],[9,10,z1],'brass')]
 for turned in (False,True):
  lens=lambda z0,z1:(C([7.5,9,z0],[8.5,10,z1],'peep_dark') if turned else _glow(C([7.5,9,z0],[8.5,10,z1],'peep_lit')))
  t='_turned' if turned else ''
  M('peephole'+t,ring(0,.5)+[lens(0,.3)],layer='cutout')
  # 1: streaks down the face from the hole; 2: water pouring out of it; 3: pouring, the face bowed out round it.
  # 0.4.786: what runs down the face is water (hall_trickle), not wet wood or the stain on the carpet, and it runs on down the lower
  # half of the door to where it pools (the foot's models below).
  M('peephole'+t+'_lifted_1',ring(0,.5)+[lens(0,.3),C([7.6,0,0],[8.2,8.5,.2],'hall_trickle'),C([8.4,2,0],[8.8,8.5,.15],'hall_trickle')],layer='translucent')
  M('peephole'+t+'_lifted_2',ring(0,.5)+[lens(0,.3),C([7.4,0,0],[8.6,8.5,.3],'hall_trickle'),C([7.6,6,.5],[8.4,9,2],'hall_trickle')],layer='translucent')
  M('peephole'+t+'_lifted_3',[C([1,0,0],[15,16,1.2],'hall_wet')]+ring(1.2,1.7)+[lens(1.2,1.5),C([7.4,0,1.2],[8.6,8.5,1.5],'hall_trickle'),C([7.6,6,1.7],[8.4,9,3.2],'hall_trickle')],layer='translucent')
 # "hit me", low on the kid's door: a thin decal against the door's face.
 M('carving',[{'from':[1,2,0],'to':[15,9,.1],'faces':{'south':{'texture':'#hall_carving','uv':[0,0,14,7]},'north':{'texture':'#hall_carving','uv':[0,0,14,7]}}}],layer='cutout')
 # The lamp over a door: a glass shade on a short brass stem from the ceiling.
 M('hall_lamp',[C([6.5,14.5,6.5],[9.5,16,9.5],'brass'),_glow(C([5,12,5],[11,14.5,11],'hall_glass'))],layer='cutout')
 M('hall_lamp_turned',[C([6.5,14.5,6.5],[9.5,16,9.5],'brass'),C([5,12,5],[11,14.5,11],'hall_glass_off')],layer='cutout')
 M('invitation',[C([4,0,5],[12,.2,10],'hall_card')],layer='cutout')
 M('collar_tag',[C([7,0,7],[9.5,.3,9.5],'hall_tag'),C([7.6,0,9.5],[8.9,.25,10.3],'brass')],layer='cutout')
 M('rubber_ball',[C([6.5,0,6.5],[9.5,3,9.5],'hall_rubber')],layer='cutout')
 # 0.4.783: newspapers stacked to the ceiling, bundle on bundle, none quite square on the one under it.
 stacks={0:[(1,0,1,15,6,15),(2,6,1.5,15,11,14),(1,11,2,14.5,16,15)],1:[(1.5,0,1.5,14.5,5,14.5),(1,5,1,15,10,15),(2.5,10,1,15,16,14)],
         2:[(1,0,2,15,4,15),(1.5,4,1,14,9,14.5),(1,9,1.5,15,13,15),(2,13,2,14,16,14)],3:[(2,0,1,15,7,15),(1,7,2,14,12,15),(1.5,12,1.5,15,16,14.5)]}
 for k,bundles in stacks.items():M('newspapers'+('' if k==0 else '_lifted_'+str(k)),[C([a,b,c],[d,e,f],'hall_papers') for a,b,c,d,e,f in bundles])
 # A child's coat on a low hook on the wall (the wall north, at facing south): the hook at a child's height, the hood, the sleeves.
 def small(a,b):
  share=('hall_coat',round(a[0]-2,2),13.5-b[1],round(b[0]-2,2),13.5-a[1]);over=('hall_coat',2,12)
  return faced(a,b,('hall_coat',12,0),south=share,north=share,up=over,down=over)
 M('child_coat',[C([7,13,0],[9,14,2.2],'brass'),small([5.5,11.5,.5],[10.5,13.5,2.5]),small([4,3,.5],[12,11.5,3]),small([2.6,5,1],[4,11,2.6]),small([12,5,1],[13.4,11,2.6])],layer='cutout')
 # The light under her door broken by her shape, sitting against it on the other side.
 # The threshold of a doorway nobody goes through: nothing to see.
 M('threshold',[])
 M('under_shadow',[_glow(C([0,0,0],[3.5,.2,2.5],'hall_light')),C([3.5,0,0],[12.5,.2,2.5],'hall_shadow'),_glow(C([12.5,0,0],[16,.2,2.5],'hall_light'))],layer='cutout')

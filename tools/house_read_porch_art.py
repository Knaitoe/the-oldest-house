"""0.4.766: the porch's three small things, as native 16-pixel tiles and fitted meshes.

The strap on its nail beside the screen door, the small shoes on the top step with their toes to the wall, and the glass of
milk the one who cooked sets at the reader's plate.

0.4.769: the dog's den under the porch (an old blanket folded into a bed, and its water bowl), the supper on the porch table
(meatloaf, mashed potatoes with butter and peas, a fork; half eaten as writing, the plate cleared as turned), and the dog's ball
in the yard.

0.4.842: what hangs on the walls of the house: the family's photographs, too small and too brown for a face, and a stitched sampler.
And the swing set has a frame of its own, pipes that lean together at either end and a bar across. It had been two of the porch's
square white posts with a beam across, like a gate."""
from PIL import Image,ImageColor,ImageDraw
import math,random
from redrawn import art
PARTS=['strap','shoes','milk','den','bowl','supper','ball','photographs','sampler','frame_foot','frame_low','frame_stay','frame_high','frame_neck','frame_end','frame_bar']
# 0.4.769: the supper half eaten (writing) and eaten (turned).
# 0.4.842: a stretch of the swing's bar with a rope tied to it (turned).
TURNED=['supper','frame_bar']
WRITTEN=['supper']
def _rng(name):return random.Random(7660+sum(map(ord,name))*17)
def tiles(out):
 # A worn leather strap: dark edges, a lighter middle, a stitched line either side and scuffs.
 im=Image.new('RGBA',(16,16),'#6b4426');d=ImageDraw.Draw(im);rng=_rng('strap')
 for y in range(16):d.point((0,y),fill='#4d2f19');d.point((15,y),fill='#4d2f19')
 for y in range(1,16,2):d.point((3,y),fill='#a37a4f');d.point((12,y),fill='#a37a4f')
 for _ in range(26):d.point((rng.randrange(1,15),rng.randrange(16)),fill=rng.choice(['#7c5230','#5c391f','#86593a']))
 out['strap']=im
 # Small canvas shoes: a faded upper with an eyelet row and a rubber toe band.
 im=Image.new('RGBA',(16,16),'#7f8fa3');d=ImageDraw.Draw(im);rng=_rng('shoe')
 for _ in range(40):d.point((rng.randrange(16),rng.randrange(16)),fill=rng.choice(['#72829a','#8d9cae','#7889a0']))
 for y in (4,7,10):d.point((6,y),fill='#d9d6cc');d.point((9,y),fill='#d9d6cc')
 for y in (5,8):d.line((6,y,9,y),fill='#e9e6dc')
 d.line((0,14,15,14),fill='#d8d3c4');d.line((0,15,15,15),fill='#c6c0ae')
 out['shoe']=im
 im=Image.new('RGBA',(16,16),'#d8d3c4');d=ImageDraw.Draw(im);rng=_rng('sole')
 for _ in range(30):d.point((rng.randrange(16),rng.randrange(16)),fill=rng.choice(['#c9c3b1','#e2ddd0']))
 out['shoe_sole']=im
 # A tumbler of milk: the white fill below a clear rim, a highlight down one side.
 im=Image.new('RGBA',(16,16),'#f3f1ea');d=ImageDraw.Draw(im)
 d.rectangle((0,0,15,2),fill='#cfd8d8');d.line((0,3,15,3),fill='#e4e2da')
 for y in range(4,16):d.point((2,y),fill='#ffffff');d.point((13,y),fill='#dedbd2')
 out['milk']=im
 im=Image.new('RGBA',(16,16),'#f6f4ee');d=ImageDraw.Draw(im);d.rectangle((0,0,15,15),outline='#cfd8d8');d.point((5,5),fill='#ffffff');d.point((6,5),fill='#ffffff')
 out['milk_top']=im
 # 0.4.769: an old wool blanket folded for a dog's bed: faded green and rust plaid, worn thin in the middle, a few hairs.
 im=Image.new('RGBA',(16,16),'#6e7a5a');d=ImageDraw.Draw(im);rng=_rng('den')
 for i in (3,4,11,12):d.line((i,0,i,15),fill='#8a5a3a');d.line((0,i,15,i),fill='#8a5a3a')
 for i in (7,8):d.line((i,0,i,15),fill='#d8cfa8');d.line((0,i,15,i),fill='#d8cfa8')
 for _ in range(30):d.point((rng.randrange(16),rng.randrange(16)),fill=rng.choice(['#5f6a4c','#7b8766','#a08a6a']))
 for _ in range(6):x,y=rng.randrange(1,14),rng.randrange(1,15);d.line((x,y,x+1,y),fill='#c9b48a')
 out['den_blanket']=im
 # The dog's bowl: dented steel, its rim bright, water standing in it.
 im=Image.new('RGBA',(16,16),'#8f979b');d=ImageDraw.Draw(im);rng=_rng('bowl')
 for _ in range(24):d.point((rng.randrange(16),rng.randrange(16)),fill=rng.choice(['#7d8589','#a3abaf']))
 d.line((0,0,15,0),fill='#c7cdd0');d.line((0,1,15,1),fill='#b2b9bc')
 out['bowl']=im
 im=Image.new('RGBA',(16,16),'#9aa2a6');d=ImageDraw.Draw(im)
 d.rectangle((0,0,15,15),outline='#c7cdd0');d.rectangle((1,1,14,14),outline='#7d8589')
 d.rectangle((2,2,13,13),fill='#4f6f86');d.line((4,4,7,4),fill='#7f9fb4');d.point((10,9),fill='#6d8ea4')
 out['bowl_top']=im
 # Supper: a white plate with a blue line inside the rim; meatloaf, glazed on top; mashed potatoes; peas; a pat of butter.
 im=Image.new('RGBA',(16,16),'#f1eee6');d=ImageDraw.Draw(im)
 d.rectangle((0,0,15,15),outline='#dedad0');d.rectangle((1,1,14,14),outline='#6f86a8');d.rectangle((2,2,13,13),outline='#e8e4da')
 out['china']=im
 im=out['china'].copy();d=ImageDraw.Draw(im);rng=_rng('eaten')
 for _ in range(10):d.point((rng.randrange(4,12),rng.randrange(4,12)),fill=rng.choice(['#b9a27a','#8a5a3a','#6e8a3a']))
 d.line((5,9,9,7),fill='#a07850');d.line((6,10,10,8),fill='#c8b48e')
 out['china_eaten']=im
 im=Image.new('RGBA',(16,16),'#7a4a2c');d=ImageDraw.Draw(im);rng=_rng('loaf')
 for _ in range(46):d.point((rng.randrange(16),rng.randrange(16)),fill=rng.choice(['#6a3e24','#8a5836','#93623e','#5c3520']))
 for _ in range(10):d.point((rng.randrange(16),rng.randrange(16)),fill='#b08458')
 out['meatloaf']=im
 im=Image.new('RGBA',(16,16),'#9a2e1e');d=ImageDraw.Draw(im);rng=_rng('glaze')
 for _ in range(40):d.point((rng.randrange(16),rng.randrange(16)),fill=rng.choice(['#b23a24','#862618','#c24a2e']))
 out['meatloaf_top']=im
 im=Image.new('RGBA',(16,16),'#ece4c8');d=ImageDraw.Draw(im);rng=_rng('mash')
 for _ in range(50):d.point((rng.randrange(16),rng.randrange(16)),fill=rng.choice(['#e2d8b8','#f4eeda','#d8ccaa']))
 out['mash']=im
 im=Image.new('RGBA',(16,16),'#f0d470');d=ImageDraw.Draw(im);d.rectangle((0,0,15,15),outline='#e2c25a')
 out['butter']=im
 im=Image.new('RGBA',(16,16),'#4f7a2c');d=ImageDraw.Draw(im);rng=_rng('peas')
 for y in range(0,16,3):
  for x in range((y//3)%2,16,3):d.point((x,y),fill='#78a443');d.point((x+1,y+1),fill='#3d6420')
 out['peas']=im
 # The ball: an old red rubber ball, scuffed, a pale band round it where the paint has worn.
 im=Image.new('RGBA',(16,16),'#b8322a');d=ImageDraw.Draw(im);rng=_rng('ball')
 for _ in range(40):d.point((rng.randrange(16),rng.randrange(16)),fill=rng.choice(['#a42a24','#c63e32','#9a2620']))
 d.line((0,7,15,7),fill='#e6d6b6');d.line((0,8,15,8),fill='#d4c2a0')
 for _ in range(8):d.point((rng.randrange(16),rng.randrange(16)),fill='#6e2a22')
 out['ball']=im
 # Three photographs in their frames: somebody grown with a child beside them, the house, and a dog.
 im=Image.new('RGBA',(16,16),'#4b3222')
 ink={'o':'#4b3222','O':'#6a4a31','k':'#2f211a','K':'#4a3b31','s':'#cdbf9a','S':'#bdae87','H':'#4a3a2b','T':'#6d5a45','h':'#5b4632','t':'#94805e','g':'#a08f69','r':'#5d5044','w':'#ddd2b3','v':'#7b6a50','D':'#53432f'}
 for at,rows in (((0,0),'''
  OOOOOO
  OsssSo
  OsHsSo
  OsTSho
  OsTtto
  OSTTto
  Oggggo
  oooooo'''),((7,0),'''
  KKKKKKKK
  KsssssSk
  KssrrsSk
  KswwvwSk
  Kggwggvk
  kkkkkkkk'''),((7,7),'''
  OOOOO
  OsssO
  OsDDo
  OgDgo
  ooooo''')):im.paste(art(rows,ink),at)
 out['photographs']=im
 # The sampler: a house and two trees in thread on linen, a line of letters under them, a border of crosses.
 im=Image.new('RGBA',(16,16),'#5e4028')
 im.paste(art('''
  BBBBBBBBBBBB
  BrcrcrcrcrcB
  BccccRRccccB
  BcgcRRRRcgcB
  BgGgcWWcgGgB
  BcgccWDccgcB
  BccccccccccB
  BckkckkkckcB
  BcrcrcrcrcrB
  bbbbbbbbbbbb''',{'B':'#7a5636','b':'#5e4028','c':'#e2d8bd','r':'#a8473a','R':'#93392f','g':'#6f8a5a','G':'#54704a','W':'#c8b98f','D':'#6b4a30','k':'#50607c'}),(0,0))
 out['sampler']=im
 # The swing set: red enamel on pipes, four strips of three pixels side by side, faded where the sun gets at it, chipped to the iron at its joints.
 im=Image.new('RGBA',(16,16),'#8a3f37');rng=_rng('swing')
 for strip in range(4):
  for y in range(16):
   for x,tone in enumerate(('#a5584b','#8f443b','#73332d')):im.putpixel((strip*4+x,y),ImageColor.getrgb(tone)+(255,))
   im.putpixel((strip*4+3,y),ImageColor.getrgb('#73332d')+(255,))
  for _ in range(2):
   y=rng.randrange(1,14);x=strip*4+rng.randrange(3);im.putpixel((x,y),ImageColor.getrgb('#54382c')+(255,));im.putpixel((x,y+1),ImageColor.getrgb('#6a4636')+(255,))
 out['swing_paint']=im;out['swing_bar']=im.transpose(Image.Transpose.TRANSPOSE)
 im=Image.new('RGBA',(16,16),'#4a4644');rng=_rng('iron')
 for _ in range(60):im.putpixel((rng.randrange(16),rng.randrange(16)),ImageColor.getrgb(rng.choice(['#56514e','#3f3b3a','#5f4334','#54504c']))+(255,))
 out['swing_iron']=im
def models(model,cube,faced):
 C=cube;M=model
 # The strap: a nail high on the wall and the strap hanging from it, folded once, with a buckle at the bottom.
 M('strap',[C([7.5,13,0],[8.5,14,2.2],'metal'),C([7,3,.6],[9,13,1.4],'strap'),C([6.8,4,1.4],[9.2,5.5,1.8],'metal'),C([7.2,12,1.4],[8.8,13,1.9],'strap')])
 # Two small shoes side by side on the step, toes to the wall (north at facing south).
 # 0.4.767: a stair's upper tread is only its back half (z 0 to 8), and the shoes ran from 3 to 12, so their heels hung in the
 # air half a block above the lower tread. They now stand wholly on the upper tread, a little shorter.
 shoes=[]
 for x in (3,9):
  # 0.4.840: a cream lace over each instep and the rubber band across the toe, each from its own place in the picture.
  shoes+=[C([x,0,.5],[x+4,1,8],'shoe_sole'),faced([x+.25,1,3.5],[x+3.75,3.5,8],('shoe',1,8),up='shoe_sole'),faced([x+.5,1,1],[x+3.5,2.2,3.5],('shoe',1,8),up=('shoe',6,4),north=('shoe',1,14))]
 M('shoes',shoes)
 M('milk',[faced([6,0,6],[10,6.5,10],'milk',up='milk_top',down='milk_top')])
 # 0.4.769: the den, folded blanket on the dirt with its edge rolled up round three sides, the bowl beside it.
 M('den',[C([1,0,1],[15,2,15],'den_blanket'),C([1,2,1],[15,4,3.5],'den_blanket'),C([1,2,3.5],[3.5,3.5,15],'den_blanket'),C([12.5,2,3.5],[15,3.5,15],'den_blanket')])
 M('bowl',[faced([4.5,0,4.5],[11.5,2.5,11.5],'bowl',up='bowl_top',down='bowl')])
 # Supper on its plate, the fork laid on the right. Half eaten: half the meatloaf, a scrape of potato, a few peas. Eaten: the plate
 # with its smears and crumbs, the fork across it.
 plate=faced([2.5,0,2.5],[13.5,.6,13.5],'china',up='china')
 fork=[C([11.2,.6,5],[11.8,.9,11.5],'metal'),C([11,.6,11.5],[12,.9,13],'metal')]
 M('supper',[plate,faced([4,.6,5],[8.5,2.6,9],'meatloaf',up='meatloaf_top'),C([8.6,.6,4.5],[11,2,8],'mash'),C([8.9,2,5.1],[10.5,2.6,7.4],'mash'),
  C([9.3,2.6,5.6],[10.1,2.8,6.6],'butter'),C([4.5,.6,9.5],[9.5,1.2,12],'peas')]+fork)
 M('supper_written',[plate,faced([4,.6,5],[6.2,2.6,9],'meatloaf',up='meatloaf_top'),C([8.3,.6,5],[10.2,1.1,7.5],'mash'),C([5,.6,10],[7,1.1,11.5],'peas')]+fork)
 M('supper_turned',[faced([2.5,0,2.5],[13.5,.6,13.5],'china',up='china_eaten'),C([5,.6,7.7],[11.5,.9,8.3],'metal'),C([3.5,.6,7.5],[5,.9,8.5],'metal')])
 M('ball',[faced([6,0,6],[10,4,10],('ball',6,6),up=('ball',0,1),down=('ball',0,1))])
 # Each frame is as thick as a pixel, its picture on the front and its own wood round the sides.
 def framed(x,y,wide,high,deep,sheet,u,v):
  return faced([x,y,0],[x+wide,y+high,deep],(sheet,u,v),up=(sheet,u,v),down=(sheet,u,v+high-1),west=(sheet,u,v),east=(sheet,u+wide-1,v))
 M('photographs',[framed(1,4,6,8,.9,'photographs',0,0),framed(8,8,8,6,.7,'photographs',7,0),framed(9,2,5,5,.8,'photographs',7,7)])
 M('sampler',[framed(2,3,12,10,.9,'sampler',0,0)])
 # The frame, a cell of it to a model. Its pipes lean by 22.5 degrees and meet right under the bar, four blocks up, so their feet stand well out on
 # either side: low down each of the two has the cells beside the ropes' own, with a stay between them, and higher up both are in the same one.
 lean=math.tan(math.radians(22.5));strips=(0,4,8,12)
 def pipe(level,side,cell,end=0):
  z=8+side*((54-16*level)*lean-16*cell);thin=.05*(side<0)
  return {'from':[6.5+thin,-.7-end,round(z-1.5,4)],'to':[9.5-thin,16.7,round(z+1.5,4)],'rotation':{'origin':[8,8,round(z,4)],'axis':'x','angle':-22.5*side},
          'faces':{f:{'uv':[strips[(i+level)%4],0,strips[(i+level)%4]+3,16],'texture':'#swing_paint'} for i,f in enumerate(('north','south','west','east'))}}
 def bar(x0,x1):return {'from':[x0,0,6.5],'to':[x1,3,9.5],'faces':{f:{'uv':[0,strips[i],x1-x0,strips[i]+3],'texture':'#swing_bar'} for i,f in enumerate(('north','south','up','down'))}}
 stay=[{'from':[7,8,z],'to':[9,10,z+15],'faces':{f:dict({'uv':[0,strips[i],15,strips[i]+2],'texture':'#swing_bar'},**({'rotation':90} if f in ('up','down') else {})) for i,f in enumerate(('west','east','up','down'))}} for z in (-7,8)]
 M('frame_foot',[pipe(0,1,1,2)]);M('frame_low',[pipe(1,1,1)]);M('frame_stay',stay);M('frame_high',[pipe(2,1,0),pipe(2,-1,0)]);M('frame_neck',[pipe(3,1,0),pipe(3,-1,0)])
 M('frame_end',[C([5.5,-4.5,4.5],[10.5,4,11.5],'swing_iron'),bar(3,5.5),bar(10.5,16)])
 M('frame_bar',[bar(0,16)]);M('frame_bar_turned',[bar(0,16),C([6,-.6,6],[10,3.6,10],'swing_iron')])

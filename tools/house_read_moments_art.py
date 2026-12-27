"""Native sixteen-pixel domestic materials and fitted cuboids for the remaining quiet rooms."""
from PIL import Image, ImageDraw
import io,json,math
EXTRA_PARTS=['clock_base','clock_face','bell','calendar','reception','crt','cooler','paper','magazines','glasses','phone','armchair','sink','tap','cabinet','routine_a','routine_b','routine_c','routine_d','routine_e','routine_f','routine_g','routine_h','light_switch','postcard','jukebox','jukebox_top','string_light','rowboat','bottle','ashtray']
# The two tools in each routine block, by item (0.4.167). Sets: 0, 1, 2, 12 wrapped; 3, 4, 5, 13 braided and oiled;
# 6, 7, 8, 14 brushed dry; 9, 10, 11, 15 washed and barbered.
ROUTINE_PAIRS=[(0,12),(1,2),(3,13),(4,5),(6,14),(7,8),(9,15),(10,11)]
# 0.4.842: the shelter's jukebox from the front, a letter a pixel, from its arch down to its plinth: t where a lit tube stands before the case.
JUKE_FRONT=("wwwwttttttwwww","wwttttttttttww","wtttcCCCCctttw","wttcCCCCCCcttw","ttcCCCCCCCCctt","ttcCCCCCCaActt","ttcCCCCCaACctt","ttcCKKKaKKcctt","ttcKkkDDkkKctt","ttccKKKKKKcctt",
 "ttGYGGYYGGYGtt","ttGGGGGGGGGGtt","ttGGGGGGGGGGtt","ttGGGGGGGGGGtt","ttggggggggggtt","ttgGGGYYGGGgtt","ttGRrRGGRrRGtt","ttGrGrRRrGrGtt","ttGRGRYYRGRGtt","ttGrGrRRrGrGtt","ttGRrRGGRrRGtt","ttGrRrRRrRrGtt",
 "GYGGGGGGGGGGYG","wwwwwwwwwwwwww","wwwwwwwwwwwwww")
JUKE_INK={'w':'#4a2c18','t':'#4a2c18','c':'#e8a94e','C':'#f6cd84','a':'#8f938e','A':'#d5d8d0','K':'#1b191c','k':'#38343b','D':'#c0483c','G':'#b48f48','Y':'#ecd28a','g':'#85682f','R':'#7a2736','r':'#5c1b29'}
def _blend(stops,s):
 """The color s of the way along a row of (place, color)."""
 for (a,one),(b,two) in zip(stops,stops[1:]):
  if s<=b:
   k=max(0,(s-a)/(b-a));return tuple(round(int(one[i:i+2],16)*(1-k)+int(two[i:i+2],16)*k) for i in (1,3,5))
 return tuple(int(stops[-1][1][i:i+2],16) for i in (1,3,5))
def jukebox(out):
 """Its case, its front, what stands on its title cards, and the lit tubes round it, up which bubbles go, six pictures one after the other."""
 im=Image.new('RGBA',(16,16),'#6b4226');d=ImageDraw.Draw(im)
 for x,y,long,c in [(1,2,9,'#5c3820'),(4,8,6,'#7a4e2f'),(6,1,5,'#5c3820'),(9,6,8,'#7a4e2f'),(11,0,6,'#5c3820'),(13,9,6,'#5c3820'),(15,3,7,'#7a4e2f')]:d.line((x,y,x,y+long),fill=c)
 out['juke_case']=im
 im=Image.new('RGBA',(32,32),'#4a2c18')
 for y,row in enumerate(JUKE_FRONT):
  for x,c in enumerate(row):im.putpixel((x,y),tuple(int(JUKE_INK[c][i:i+2],16) for i in (1,3,5))+(255,))
 # The ledge with its buttons, from above.
 for x in range(10):
  im.putpixel((16+x,0),(180,143,72,255));im.putpixel((16+x,1),(216,75,58,255) if x%3==0 else (239,230,200,255) if x%3==1 else (180,143,72,255))
 out['jukebox']=im
 im=Image.new('RGBA',(16,16),'#f2e8cb');d=ImageDraw.Draw(im)
 for x in (1,6):d.line((x,0,x+1,0),fill='#8c7c66');d.line((x,1,x+2,1),fill='#c65a48');d.point((x+1,2),fill='#8c7c66')
 d.line((4,0,4,2),fill='#b48f48');d.line((5,0,5,2),fill='#b48f48');out['songstrips']=im
 # The bulbs strung under the shelter's beams, warmer than a room's.
 im=Image.new('RGBA',(16,16),'#ffdc96');d=ImageDraw.Draw(im);d.rectangle((0,2,15,15),fill='#ffe8b4');out['string_bulb']=im
 # The strangers' beer: brown glass with the light along one side, a paper label that goes round it, a red crown cap.
 im=Image.new('RGBA',(16,16),'#4a2d18');d=ImageDraw.Draw(im)
 for x,width in ((0,4),(4,3),(7,2)):
  d.line((x,0,x,15),fill='#6b4322');d.line((x+width-1,0,x+width-1,15),fill='#38210f')
  if width>2:d.line((x+1,0,x+1,15),fill='#8d5d31')
 for x,y in ((0,8),(7,2),(7,3)):d.point((x,y),fill='#c79a63')
 d.line((0,10,3,10),fill='#2f1b0c');d.rectangle((12,0,15,15),fill='#5a371c');out['bottle_glass']=im
 im=Image.new('RGBA',(16,16),'#e3d6b4');d=ImageDraw.Draw(im);d.line((0,1,15,1),fill='#a8352a');d.line((0,2,15,2),fill='#d2c39c')
 for x,y,c in ((0,0,'#c4b48c'),(1,2,'#8b7a58'),(2,2,'#8b7a58'),(5,0,'#8b7a58'),(6,0,'#b3a37b'),(5,2,'#8b7a58'),(9,0,'#2f5a41'),(10,0,'#2f5a41'),(9,1,'#efe5c7'),(10,1,'#efe5c7'),(9,2,'#8b7a58'),(13,2,'#8b7a58'),(14,0,'#8b7a58'),(15,2,'#b3a37b')):d.point((x,y),fill=c)
 out['bottle_label']=im
 im=Image.new('RGBA',(16,16),'#b03b2e');d=ImageDraw.Draw(im);d.line((0,0,15,0),fill='#d15a49')
 for x in range(1,16,2):d.point((x,0),fill='#8f2c22')
 d.point((0,2),fill='#d86c58');out['bottle_cap']=im
 stops=[(0,'#ffe28e'),(.2,'#ffc451'),(.42,'#ff8f3e'),(.68,'#ee5a62'),(1,'#a8488e')];sheet=Image.new('RGBA',(32,192),(0,0,0,0))
 for n in range(6):
  for y,row in enumerate(JUKE_FRONT):
   for x in range(-1,15):
    # A pixel's own row and column, or, at the sides of the tube, those of the pixel beside it.
    k=min(13,max(0,x))
    if row[k]!='t':continue
    off=abs(k-6.5);s=.36*off/6.5 if y<4 else .36+.64*(y-4)/17;c=_blend(stops,s)
    inner=y>=4 and k in (1,12) or y==1 and 2<off<5;along=(24-y if y>=4 else round(22+6.5-off))-n
    if inner and along%6==0:c=(255,247,216)
    elif k in (0,13) or y==0:c=tuple(round(v*.88) for v in c)
    sheet.putpixel((x+1,n*32+y),c+(255,))
 out['juke_tube']=sheet
def tiles(out):
 palettes={'porcelain':('#dbd8c2','#aaa98f','#f1ead5'),'paper':('#d5ccb2','#a99e82','#ede3c8'),'denim':('#526f80','#354e60','#8198a3'),'rubber':('#414645','#262c2b','#666c65'),'amber':('#ac8046','#725837','#cfaa62'),'sage':('#859683','#546e62','#b0bda2'),'rose':('#a77f7b','#795c61','#d0b1a0'),'label':('#cec8ac','#99957f','#e7dfc4')}
 for name,(mid,dark,light) in palettes.items():
  im=Image.new('RGBA',(16,16),mid);d=ImageDraw.Draw(im)
  if name=='paper':
   for y,length in [(3,11),(5,10),(7,12),(10,8),(12,11)]:d.line((2,y,length,y),fill=dark)
   d.line((2,1,13,1),fill=dark)
  elif name in ['denim','sage','rose']:
   for y in range(2,16,4):
    for x in range(1,16,4):d.line((x,y,x+1,y+1),fill=light)
   d.line((1,0,1,15),fill=dark)
  else:
   d.line((1,1,14,1),fill=light);d.line((1,2,1,13),fill=light);d.line((2,14,14,14),fill=dark)
  out[name]=im
 # 0.4.840: the rowboat's canvas cover, drawn over her ridge pole and laced down along both sides. It had been the dotted cloth of a wash bag.
 im=Image.new('RGBA',(16,16),'#859683');d=ImageDraw.Draw(im)
 for y,c in ((0,'#728371'),(5,'#91a28e'),(6,'#7b8c79'),(11,'#728371')):d.line((0,y,15,y),fill=c)
 for x in (3,11):
  for y,step in ((0,1),(11,-1)):d.line((x,y+step,x,y+3*step),fill='#7b8c79');d.line((x+1,y+step,x+1,y+2*step),fill='#8d9e8a');d.point((x,y),fill='#c5bc9c')
 out['boat_cover']=im
 face=Image.new('RGBA',(16,16),'#c9c0a3');d=ImageDraw.Draw(face);d.rectangle((0,0,15,15),outline='#6e5b42');d.rectangle((2,2,13,13),outline='#91815e')
 for x,y in [(8,3),(12,8),(8,12),(3,8)]:d.point((x,y),fill='#484c40')
 d.line((8,8,8,4),fill='#44483d');d.line((8,8,11,10),fill='#44483d');out['clockface']=face
 for name,written in [('calendar',False),('calendar_written',True),('postcard',False),('postcard_written',True)]:
  im=Image.new('RGBA',(16,16),'#d8cfb5');d=ImageDraw.Draw(im)
  if 'postcard' in name and not written:d.rectangle((1,1,14,8),fill='#87999b');d.rectangle((1,9,14,14),fill='#637d7e');d.polygon([(1,9),(5,5),(9,9),(14,7),(14,10)],fill='#566a58')
  elif 'calendar' in name:
   d.rectangle((0,0,15,3),fill='#7e6953')
   for x in range(2,15,3):
    for y in range(5,12,3):d.point((x,y),fill='#796e58')
  if written:
   for y,length in [(5,12),(8,13),(11,11),(14,12)]:d.line((2,y,length,y),fill='#514938')
  out[name]=im
 jukebox(out)
 # A low-resolution animated weather radar, authored directly at native texel scale.
 frames=Image.new('RGBA',(16,128))
 for n in range(8):
  im=Image.new('RGBA',(16,16),'#283f3c');d=ImageDraw.Draw(im)
  for x in [3,8,13]:d.line((x,0,x,15),fill='#36554d')
  for y in [4,9,14]:d.line((0,y,15,y),fill='#36554d')
  d.line((1,13,5,8,9,9,14,3),fill='#84926b')
  for k in range(3):
   x=(n+k*4)%18-2;d.rectangle((x,3+k*3,x+3,5+k*3),fill=['#567e5d','#8d9b61','#baaa6d'][k])
  d.line((8,8,8+int(7*math.cos(n*math.pi/4)),8+int(7*math.sin(n*math.pi/4))),fill='#9ebc86');frames.paste(im,(0,n*16))
 out['radar']=frames
 forecast=Image.new('RGBA',(16,16),'#435964');d=ImageDraw.Draw(forecast);d.rectangle((0,12,15,15),fill='#a9b8ae');d.rectangle((2,3,6,6),fill='#b6c0b5');d.rectangle((5,2,12,6),fill='#cbd1bd')
 for x in [4,7,10]:d.line((x,8,x-1,10),fill='#829fa6')
 for x,h in [(2,2),(5,3),(8,2),(11,1)]:d.line((x,14,x,14-h),fill='#62786e')
 out['forecast']=forecast
 notice=Image.new('RGBA',(16,16),'#797959');d=ImageDraw.Draw(notice);d.rectangle((1,1,14,3),fill='#c3bd9a')
 for y,length in [(6,12),(8,10),(10,13),(13,8)]:d.line((2,y,length,y),fill='#d1c9a8')
 out['notice']=notice
 snow=Image.new('RGBA',(16,64))
 for frame in range(4):
  im=Image.new('RGBA',(16,16));d=ImageDraw.Draw(im)
  for y in range(16):
   for x in range(16):v=65+((x*17+y*29+frame*31)%67);d.point((x,y),fill=(v,v+3,v-2,255))
  snow.paste(im,(0,frame*16))
 out['snow']=snow
 # 0.4.783 (docs/FURTHER_DOWN_0_4_783.md): the knock hall's set, off: dark glass, a little green, a soft highlight in its upper corner.
 off=Image.new('RGBA',(16,16),'#1c2120');d=ImageDraw.Draw(off)
 d.rectangle((1,1,14,14),fill='#232a28');d.line((2,2,5,2),fill='#3a4441');d.line((2,3,3,3),fill='#323b38');d.line((1,15,15,15),fill='#151918')
 out['screen_off']=off

def models(out,model,cube,faced):
 def C(a,b,t):return cube(a,b,t)
 def M(n,e,layer=None):model(n,e,layer)
 M('clock_base',[C([2,0,3],[14,2,13],'oak'),C([3,2,4],[13,16,12],'oak'),C([5,4,12.05],[11,14,12.2],'glass'),C([7,5,12.25],[9,11,12.5],'brass')])
 M('clock_face',[C([3,0,4],[13,13,12],'oak'),C([1,13,2],[15,15,14],'oak'),C([4,2,12.05],[12,11,12.3],'clockface')])
 M('bell',[C([3,0,3],[13,1,13],'rubber'),C([4,1,4],[12,3,12],'brass'),C([6,3,6],[10,4,10],'brass'),C([7,4,7],[9,5,9],'metal')])
 for written in [False,True]:
  M('calendar'+('_written' if written else ''),[C([2,1,0],[14,16,.5],'calendar_written' if written else 'calendar')])
 M('reception',[C([0,0,1],[1,16,3],'oak'),C([15,0,1],[16,16,3],'oak'),C([1,15,1],[15,16,3],'oak'),C([1,0,1],[15,1,3],'oak'),C([1,1,1.2],[15,15,1.5],'frosted')],'translucent')
 cart=[C([x,0,z],[x+2,7,z+2],'metal') for x in [1,13] for z in [2,12]]+[C([0,7,1],[16,8,15],'metal'),C([2,8,3],[14,10,14],'rubber'),C([4,8.5,14.05],[12,9.2,14.2],'metal'),C([1,10.1,2],[15,23,14],'rubber'),C([2,11,14.05],[12,21,14.2],'radar'),C([13,13,14.1],[14.1,15,15.2],'brass')]
 for i in range(4):
  e=[dict(x) for x in cart]
  if i==1:e[-2]=C([2,11,14.05],[12,21,14.2],'forecast')
  if i==2:e[-2]=C([2,11,14.05],[12,21,14.2],'notice')
  if i==3:e[-2]=C([2,11,14.05],[12,21,14.2],'snow')
  M('crt'+('' if i==0 else '_channel_'+str(i)),e)
 off=[dict(x) for x in cart];off[-2]=C([2,11,14.05],[12,21,14.2],'screen_off');M('crt_off',off)
 M('cooler',[C([3,0,3],[13,15,13],'porcelain'),C([4,15,4],[12,16,12],'metal'),C([5,16.1,5],[11,24,11],'glass'),C([6,9,13.1],[8,10,15],'brass'),C([9,9,13.1],[11,10,15],'sage'),C([4,5,13.1],[12,6,15.5],'metal')])
 M('paper',[C([2,0,3],[14,.4,12],'newsprint')]);M('magazines',[C([2,0,2],[13,.8,13],'sage'),C([3,.85,3],[14,1.3,14],'magazine_cover')])
 glasses=[C([2,0,7],[6,.5,10],'rubber'),C([10,0,7],[14,.5,10],'rubber'),C([6,.1,8],[10,.4,8.7],'brass'),C([2,.55,9.2],[2.5,2,14],'rubber'),C([13.5,.55,9.2],[14,2,14],'rubber')]
 M('glasses',glasses);M('glasses_turned',[])
 phone=[C([4,0,4],[12,.8,15],'rubber'),C([4.5,.85,4.5],[11.5,.95,14.5],'glass'),C([7,.98,13.5],[9,1.1,13.9],'cream')]
 # Taken, the phone leaves its charging cable coiled on the armrest, still plugged in.
 M('phone',phone);M('phone_turned',[C([9,0,11],[15,.3,11.6],'rubber'),C([9,0,11.6],[9.6,.3,14],'rubber'),C([9.6,0,13.4],[13,.3,14],'rubber'),C([13,0,13],[14.5,.8,14.6],'cream')])
 M('armchair',[C([1,0,2],[3,5,4],'oak'),C([13,0,2],[15,5,4],'oak'),C([1,0,12],[3,5,14],'oak'),C([13,0,12],[15,5,14],'oak'),C([1,5,2],[15,8,14],'denim'),C([1,8,2],[15,17,5],'denim'),C([0,8,5.1],[2,11,15],'oak'),C([14,8,5.1],[16,11,15],'oak')])
 M('sink',[C([1,0,1],[15,13,15],'sage'),C([0,13,0],[16,14,16],'porcelain'),C([0,14,0],[16,16,2],'porcelain'),C([0,14,14],[16,16,16],'porcelain'),C([0,14,2],[2,16,14],'porcelain'),C([14,14,2],[16,16,14],'porcelain')])
 tap=[C([7,0,2],[9,7,4],'metal'),C([7,7,2],[9,8,10],'metal'),C([3,0,2],[6,1,5],'metal'),C([10,0,2],[13,1,5],'metal')];M('tap',tap);M('tap_turned',tap+[C([7.6,1,8.5],[8.4,6.95,9.5],'glass')])
 M('cabinet',[C([0,0,0],[16,16,16],'cream'),C([1,2,16.05],[7.5,13,16.2],'oak'),C([8.5,2,16.05],[15,13,16.2],'oak'),C([0,16.05,0],[1,30,15],'cream'),C([15,16.05,0],[16,30,15],'cream'),C([1,16.05,0],[15,30,1],'cream'),C([0,30,0],[16,31,15],'cream')])
 def routine(i,x):
  if i in [0,11]:return [C([x-2,0,5],[x+2,1,12],'rose' if i==0 else 'cream'),C([x-1.7,1.05,5.5],[x+1.7,1.6,11.5],'rose' if i==0 else 'cream')]
  if i in [1,10]:return [C([x-1.8,0,6],[x+1.8,2.8,10],'cream' if i==1 else 'metal'),C([x-1.9,2.85,5.9],[x+1.9,3.5,10.1],'sage' if i==1 else 'rubber')]
  if i in [3,7]:return [C([x-1.5,0,6.5],[x+1.5,4,9.5],'amber' if i==3 else 'porcelain'),C([x-.9,4.05,7],[x+.9,5.3,9],'rubber'),C([x-1.2,1,9.55],[x+1.2,2.8,9.65],'label')]
  if i==5:return [C([x-1.9,0,5.5],[x+1.9,.5,11.5],'porcelain'),C([x-1.5,.55,7],[x-.3,1.2,10],'rubber'),C([x+.3,.55,7],[x+1.5,1.2,10],'rose')]
  if i==6:return [C([x-.6,0,4],[x+.6,.8,7],'oak'),C([x-1.7,0,7],[x+1.7,1.2,11],'oak'),C([x-1.5,1.25,7.2],[x+1.5,1.8,10.8],'rubber')]
  if i==8:return [C([x-1.8,0,6],[x-.7,2.5,11],'amber'),C([x+.7,0,6],[x+1.8,2.5,11],'amber'),C([x-.65,1.5,7],[x+.65,2.4,10],'brass')]
  # 0.4.167 (owner: "More hair styles would still be appropriate"): a satin bonnet, an edge brush, hot rollers, a wave brush.
  if i==12:return [C([x-2.5,0,5],[x+2.5,1.2,11],'rose'),C([x-2,1.25,5.5],[x+2,2.2,10.5],'rose'),C([x-2.6,0,11],[x+2.6,.6,11.6],'cream')]
  if i==13:return [C([x-.4,0,3.5],[x+.4,.5,9],'rubber'),C([x-1.1,0,9],[x+1.1,.8,11.5],'rubber'),C([x-1,.85,9.2],[x+1,1.3,11.3],'cream')]
  if i==14:return [C([x-2.5,0,4.5],[x+2.5,.8,11.5],'rose')]+[C([x-2,.85,5+k*2.2],[x+2,2.1,6.6+k*2.2],'cream' if k%2==0 else 'amber') for k in range(3)]
  if i==15:return [C([x-1.9,0,5.5],[x+1.9,1.4,11],'oak'),C([x-1.7,1.45,5.7],[x+1.7,1.9,10.8],'rubber')]
  return [C([x-1.8,0,5],[x+1.8,.65,6],'rubber')]+[C([x-1.8+k*.8,0,6],[x-1.4+k*.8,.65,10 if i!=4 else 12],'rubber') for k in range(5)]
 # 0.4.167 (owner: "some overlap the others"): sixteen tools, two to a block, each in its own half of the counter, a set's
 # two blocks side by side wherever the reader's counter puts them.
 for name,pair in zip(['routine_a','routine_b','routine_c','routine_d','routine_e','routine_f','routine_g','routine_h'],ROUTINE_PAIRS):
  pieces=[routine(item,4+8*i) for i,item in enumerate(pair)]
  for selected in range(4):M(name+('' if selected==0 else '_lifted_'+str(selected)),[part for i,parts in enumerate(pieces) if i+1!=selected for part in parts])
 for item in range(16):M('routine_item_'+str(item),routine(item,8))
 M('light_switch',[C([5,4,0],[11,12,.4],'cream'),C([7,7,.4],[9,11,1.2],'rubber')]);M('light_switch_turned',[C([5,4,0],[11,12,.4],'cream'),C([7,5,.4],[9,9,1.2],'rubber')])
 # Tucked at the edge of the mirror frame beside it.
 for written in [False,True]:M('postcard'+('_written' if written else ''),[C([0,4,0],[10,12,.3],'postcard_written' if written else 'postcard')])
 # 0.4.842: a jukebox as tall as the reader's chest, arched, with a lit tube all round its front, a record turning behind the glass, title cards over a
 # ledge of buttons and gilt bars over red cloth. It had been a wooden box with a gray square. It is drawn from the floor up and cut in two at a block's
 # height, since the eye finds only what stands in the cell it looks into.
 low,high=[],[]
 def juke(a,b,t='juke_case',glow=False,**faces):
  for half,foot in ((low,0),(high,16)):
   y0,y1=max(a[1],foot),min(b[1],foot+16)
   if y1<=y0:continue
   e=faced([a[0],y0-foot,a[2]],[b[0],y1-foot,b[2]],t,**{side:make(y0,y1) for side,make in faces.items()})
   if glow:e['shade']=False;e['neoforge_data']={'block_light':15,'sky_light':15}
   half.append(e)
 front=lambda x0,x1,sheet='jukebox',at=1:lambda y0,y1:(sheet,(x0-at)/2,(25-y1)/2,(x1-at)/2,(25-y0)/2)
 def tube(x0,x1,y0,y1):
  # Its picture lies one pixel in, with a further row of pixels to either side of it for the tube's own sides.
  side=lambda x:front(x,x+1,'juke_tube',0)
  juke([x0,y0,12],[x1,y1,13],'juke_tube',True,south=front(x0,x1,'juke_tube',0),west=side(x0),east=side(x1-1),up=lambda a,b:('juke_tube',x0/2,(25-b)/2,x1/2,(26-b)/2),down=lambda a,b:('juke_tube',x0/2,(24-a)/2,x1/2,(25-a)/2),north=front(x0,x1,'juke_tube',0))
 juke([1,0,.5],[15,2,13.5]);juke([1,2,1],[15,21,12],south=front(1,15));juke([2,21,1],[14,23,12],south=front(2,14));juke([3,23,1],[13,24,12],south=front(3,13));juke([5,24,1],[11,25,12],south=front(5,11))
 for x0,x1,y0,y1 in [(1,3,3,21),(13,15,3,21),(2,4,21,22),(12,14,21,22),(2,5,22,23),(11,14,22,23),(3,13,23,24),(5,11,24,25)]:tube(x0,x1,y0,y1)
 for x0,x1,y0,y1 in [(3,13,15,21),(4,12,21,22),(5,11,22,23)]:juke([x0,y0,12],[x1,y1,12.2],'jukebox',True,south=front(x0,x1),west=front(x0,x0+1),east=front(x1-1,x1),up=lambda a,b:('jukebox',2,1.5,2.5,2),down=lambda a,b:('jukebox',2,1.5,2.5,2),north=front(x0,x1))
 juke([3,3,12],[13,10,12.3],'juke_case',south=front(3,13));juke([3,10,12],[13,11,14],'juke_case',south=front(3,13),up=lambda a,b:('jukebox',8,0,13,1))
 juke([3,11,12],[13,14,12.4],'juke_case',True,south=lambda a,b:('songstrips',0,0,10,3),up=lambda a,b:('songstrips',4,0,5,1),west=lambda a,b:('songstrips',4,0,5,3),east=lambda a,b:('songstrips',4,0,5,3))
 card=C([5.5,11,12.8],[10.5,15,13],('slip_written',0,0))
 M('jukebox',low);M('jukebox_written',low+[card]);M('jukebox_top',high)
 # 0.4.828: the string is stapled to the beam over it; it had hung a finger's breadth under it, on nothing.
 M('string_light',[C([0,14,7],[16,14.4,8],'rubber'),C([7,11,7],[9,13.9,9],'string_bulb')]+[C([x,14.4,7.2],[x+.5,16,7.8],'rubber') for x in [.5,15]])
 # 0.4.828: the boat lies in the water and is made fast to the dock. It had floated a hand's breadth over the lake.
 # 0.4.840: her planks run from end to end, in lengths of a block or less, each showing its own share of the grain. The whole
 # picture had been drawn out over forty pixels.
 def planks(a,b,t,*cuts):
  ends=[a[0],*cuts,b[0]];out=[C([x,*a[1:]],[to,*b[1:]],t) for x,to in zip(ends,ends[1:])]
  for piece in out[:-1]:piece['faces'].pop('east')
  for piece in out[1:]:piece['faces'].pop('west')
  return out
 M('rowboat',planks([-12,-4,3],[28,-2,13],'oak',0,16)+[C([-14,-2,1],[-12,2,15],'oak'),C([28,-2,1],[30,2,15],'oak')]+planks([-12,-2,0],[28,2,2],'oak',0,16)+planks([-12,-2,14],[28,2,16],'oak',0,16)
  +planks([-11.9,-1.95,2.1],[27.9,1.5,13.9],('boat_cover',None,0),0,12,24)+[C([-16,-.6,7.6],[-14,-.1,8.4],'rubber')])
 M('ashtray',[C([4,0,4],[12,.5,12],'glass'),C([4,.5,4],[12,1.4,5],'glass'),C([4,.5,11],[12,1.4,12],'glass'),C([4,.5,5],[5,1.4,11],'glass'),C([11,.5,5],[12,1.4,11],'glass'),C([6,.5,7],[9.5,.95,7.6],'cream')])
 # 0.4.842: a bottle of beer, a crown cap on a long neck and a paper label round it. It had been a pale box with a box on it.
 def glass(a,b,u,v,**more):return faced(a,b,('bottle_glass',u,v),up=('bottle_glass',12,v),down=('bottle_glass',12,0),**more)
 M('bottle',[glass([6.4,0,6.4],[9.6,1.2,9.6],0,9),faced([6.3,1.2,6.3],[9.7,4.2,9.7],'bottle_label',north=('bottle_label',0,0),east=('bottle_label',4,0),south=('bottle_label',8,0),west=('bottle_label',12,0),up=('bottle_glass',12,0),down=('bottle_glass',12,0)),
  glass([6.4,4.2,6.4],[9.6,5.4,9.6],0,8),glass([6.9,5.4,6.9],[9.1,6.1,9.1],4,6),glass([7.4,6.1,7.4],[8.6,8.7,8.6],7,2),
  faced([7.2,8.7,7.2],[8.8,9.3,8.8],('bottle_cap',0,0),up=('bottle_cap',0,2),down=('bottle_cap',0,2))])
 # Worn glasses and the bottle keep their authored cuboids; everything held in the hand is a flat sprite (0.4.160).
 for name in ['glasses','bottle']:
  data={'parent':'the_oldest_house:block/read_'+name}
  if name=='glasses':data['display']={'head':{'rotation':[90,0,0],'translation':[0,0,1],'scale':[1,1,1]},'gui':{'rotation':[-75,0,0],'translation':[0,-2,0],'scale':[1.25,1.25,1.25]}}
  out['models/item/read_'+name+'.json']=(json.dumps(data,indent=2)+'\n').encode()

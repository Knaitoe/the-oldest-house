"""0.4.160: the quiet rooms' own building materials, so no room stands in plain vanilla blocks.

Every texture is a native sixteen-pixel tile drawn here; every model uses a vanilla template (cube, column, slab, stairs,
fence, gate, pane, door, carpet, chain) so the blocks connect, rotate and collide exactly like their vanilla kin.
"""
from PIL import Image, ImageDraw
import io, json, random
import looks

NS='the_oldest_house'
def _rng(name):return random.Random(160+sum(map(ord,name))*7)
def _speckle(im,name,colours,count):
 d=ImageDraw.Draw(im);rng=_rng(name)
 for _ in range(count):d.point((rng.randrange(16),rng.randrange(16)),fill=rng.choice(colours))
 return im
# 0.4.840 (docs/TILES_0_4_840.md): what whole walls and floors are made of. Each picture lies in every square, so the plain one has nothing in it the eye
# finds again, and a butt joint, a knot, a scuff or a crack lies on further pictures (look 1, 2, ...) that turn up now and then.
def _tone(c,k=0):
 """A color k steps lighter or darker, its three channels together; lighter is a little warmer, darker a little cooler."""
 return tuple(max(0,min(255,round(v+k*much))) for v,much in zip((int(c[i:i+2],16) for i in (1,3,5)),(1,.95,.85)))+(255,)
def _seed(name,look):return random.Random(840+sum(map(ord,name))*7+look*101)
def _put(im,spots,colour):
 for x,y,k in spots:im.putpixel((x,y),_tone(colour,k))
def _tints(im,spots):
 for x,y,k in spots:looks.tint(im,x,y,k,1)
def _stipple(im,name,steps,gap=2,count=256):
 """Close tones strewn evenly over a tile and across its edges, no two of them touching, so nothing clumps into a spot of its own."""
 rng=_seed(name,0);cells=[(x,y) for x in range(16) for y in range(16)];rng.shuffle(cells);kept=[]
 far=lambda a,b:min(abs(a-b),16-abs(a-b))
 for x,y in cells:
  if len(kept)<count and all(far(x,p)+far(y,q)>=gap for p,q in kept):looks.tint(im,x,y,steps[len(kept)%len(steps)],1);kept.append((x,y))
 return im
def _boards(name,mid,seam,widths,look=0,upright=False,streaks=2,run=(3,7),deep=7,light=5,edge=(3,-2),joints={},knots={}):
 """Boards that run on from square to square. `widths` gives each its width, seam included, and its own step of tone, which is the same in every look;
 `joints` and `knots` say on which board and how far along it one lies. The grain is a few short runs of close tones, clear of the tile's edges."""
 im=Image.new('RGBA',(16,16),mid);rng=_seed(name,look);y=0
 put=lambda x,y,c:im.putpixel((y,x) if upright else (x,y),c)
 for n,(wide,k) in enumerate(widths):
  own=lambda row:k+(edge[0] if row==0 else edge[1] if row==wide-2 else 0)
  for x in range(16):
   for row in range(wide-1):put(x,y+row,_tone(mid,own(row)))
   put(x,y+wide-1,_tone(seam))
  for i,row in enumerate(rng.sample(range(wide-1),min(streaks,wide-1))):
   long=rng.randint(*run);x=rng.randint(1,14-long)
   for a in range(long):put(x+a,y+row,_tone(mid,own(row)+(light if (i+n)%2 else -deep)))
  if n in joints:
   for row in range(wide-1):put(joints[n],y+row,_tone(seam,4))
  if n in knots:
   x=knots[n];m=y+(wide-1)//2
   for a in range(-2,4):put(x+a,m,_tone(mid,k-deep-2))
   for a in (-1,0,1):put(x+a,m-1,_tone(mid,k-deep));put(x+a+1,m+1,_tone(mid,k-deep))
   put(x,m,_tone(seam,6));put(x+1,m,_tone(seam,12))
  y+=wide
 return im
def floorboards(look=0):
 where={2:dict(joints={0:11,2:4}),3:dict(joints={1:6,3:12}),4:dict(joints={0:5,3:9}),5:dict(joints={1:13},knots={2:6})}.get(look,{})
 return _boards('floorboards','#6a4a32','#3f2b1d',[(4,0),(4,-5),(4,3),(4,-2)],look,**where)
def porch_boards(look=0):
 where={2:dict(joints={0:5,2:12}),3:dict(joints={1:10,3:4}),4:dict(joints={3:11})}.get(look,{})
 return _boards('porch_boards','#7f8b92','#5b666c',[(4,0),(4,-4),(4,3),(4,-1)],look,streaks=1,deep=5,**where)
def rain():
 """0.4.842: the rain on the shelter's lake, four blocks of it one over the other, as the game's own is cut: thin streaks, thinning out upward, gray where the game's are blue."""
 im=Image.new('RGBA',(64,256),(0,0,0,0));rng=_seed('lake_rain',0);kept=[]
 while len(kept)<30:
  x,y,long=rng.randrange(1,63),rng.randrange(256),rng.randint(12,34)
  if any(abs(x-a)<2 and min((y-b)%256,(b-y)%256)<60 or abs(x-a)<5 and min((y-b)%256,(b-y)%256)<20 for a,b in kept):continue
  kept.append((x,y));most=rng.choice([92,120,150,188])
  for k in range(long):im.putpixel((x,(y-k)%256),(196,206,218,round(most*(1-k/long)**.8)))
 return im
def rings():
 """0.4.842: where the lake's rain lands, eight squares side by side: a drop's rings on the water as they widen and thin out, its crown on boards and earth, and a plain bright one."""
 im=Image.new('RGBA',(128,16),(0,0,0,0))
 for n,(r,alpha) in enumerate(((.7,235),(2.4,200),(3.9,140),(5.3,85),(6.7,45))):
  for y in range(16):
   for x in range(16):
    far=((x-7.5)**2+(y-7.5)**2)**.5
    if abs(far-r)<.55 and (n<4 or (x*3+y*5)%7>2):im.putpixel((n*16+x,y),(198,208,220,alpha))
 for n,spots in ((5,((7,15,220),(8,15,220),(7,14,200),(6,14,120),(9,14,150),(8,13,120))),(6,((5,13,150),(10,12,170),(7,12,110),(4,15,90),(11,15,90),(8,15,120)))):
  for x,y,alpha in spots:im.putpixel((n*16+x,y),(204,214,226,alpha))
 for y in range(16):
  for x in range(16):im.putpixel((112+x,y),(206,216,228,255))
 return im
def pavilion(look=0):
 where={2:dict(joints={1:5}),3:dict(joints={0:11}),4:dict(joints={2:8}),5:dict(knots={2:9})}.get(look,{})
 return _boards('pavilion','#746b54','#4c4a3b',[(5,0),(5,-6),(6,4)],look,upright=True,streaks=3,run=(4,9),deep=7,light=6,edge=(6,-2),**where)
def panels(look=0):
 # A wall's height of them stands in the waiting room: the boards go up past the block's edge, and no rail crosses them.
 where={2:dict(knots={2:6}),3:dict(knots={0:9})}.get(look,{})
 return _boards('panels','#947457','#66533f',[(6,0),(4,-7),(6,4)],look,upright=True,run=(5,11),deep=5,edge=(9,-3),**where)
def wallpaper():
 """A printed leaf in a half-drop, in the paper's own tones."""
 im=Image.new('RGBA',(16,16),'#bdb497');steps={'s':-16,'l':-7,'h':8}
 leaf=('....h..','...hll.','..hlsl.','.hllsl.','.llsll.','.lsll..','.lsl...','..s....','.s.....')
 for y,row in enumerate(leaf):
  for x,c in enumerate(row):
   if c in steps:_put(im,[(x,y,steps[c]),(15-x,(y+8)%16,steps[c])],'#bdb497')
 return im
def clapboard(look=0):
 im=Image.new('RGBA',(16,16))
 for y,k in ((0,0),(8,-3)):
  for x in range(16):
   for row in range(8):im.putpixel((x,y+row),_tone('#8d927f') if row==0 else _tone('#c8c4ad',k+(12 if row==1 else 3 if row<5 else -2)))
 if look in (1,2,3):
  x,y={1:(5,0),2:(11,8),3:(12,0)}[look];_put(im,[(x,y+row,14) for row in range(1,8)],'#8d927f')
 return im
def linoleum(look=0):
 im=Image.new('RGBA',(16,16),'#a7a18c');d=ImageDraw.Draw(im);d.rectangle((0,0,7,7),fill='#807d70');d.rectangle((8,8,15,15),fill='#807d70')
 im=_stipple(im,'linoleum',(-3,3),3)
 if look==1:_tints(im,[(10,3,-9),(11,3,-17),(12,4,-17),(13,4,-10)])
 if look==2:_tints(im,[(x,y,7 if x in (2,6) or y in (10,13) else 10) for y,(a,b) in ((10,(3,5)),(11,(2,6)),(12,(2,5)),(13,(4,6))) for x in range(a,b+1)])
 return im
def tile(look=0):
 im=Image.new('RGBA',(16,16),'#718575')
 _put(im,[(cx+x,cy+y,6 if 0 in (x,y) else -5 if 6 in (x,y) else 0) for cx in (1,9) for cy in (1,9) for y in range(7) for x in range(7)],'#9fae9a')
 if look==1:_put(im,[(12,3,-4),(11,4,-4)],'#c9cfb5')
 if look==2:_tints(im,[(3,9,-14),(3,10,-24),(4,11,-24),(4,12,-24),(5,13,-18),(6,13,-12)])
 if look==3:_put(im,[(3,3,-8),(4,3,-8)],'#c9cfb5')
 return im
def shingles(look=0):
 # Courses of tabs eight wide, no slot over another; a tab keeps its tone in every look.
 im=Image.new('RGBA',(16,16));rng=_seed('shingles',look)
 for row,(off,tabs) in enumerate(((3,(0,-3)),(7,(3,-1)),(1,(-3,1)),(5,(2,-4)))):
  y=row*4
  for x in range(16):
   k=tabs[(x-off)//8%2];_put(im,[(x,y,k+6),(x,y+1,k),(x,y+2,k)],'#4b4846');im.putpixel((x,y+3),_tone('#2f2d2c'))
  _put(im,[(x%16,y+a,0) for x in (off,off+8) for a in (1,2)],'#3a3735')
  for _ in range(4):
   x,a,k=rng.randint(1,14),rng.randrange(1,3),rng.choice((-5,5))
   if (x-off)%8:looks.tint(im,x,y+a,k,1)
 if look==1:_put(im,[(9,6,0),(10,6,0),(10,5,6)],'#2f2d2c')
 if look==2:_put(im,[(3,9,-4),(4,9,2),(5,9,-1),(5,10,4),(6,10,2),(7,10,-4),(4,10,-2)],'#55584b')
 if look==3:_tints(im,[(8,13,9),(9,13,13),(10,13,9),(9,14,13),(10,14,13),(11,14,8)])
 return im
def shake(look=0):
 # Split shakes, taller than they are wide, some hanging a little lower than their neighbors: (where one begins, its tone, how much shorter it is).
 im=Image.new('RGBA',(16,16));rng=_seed('shake',look)
 for row,course in enumerate((((2,0,0),(6,-6,1),(9,4,0),(14,-3,1)),((0,-4,1),(4,3,0),(8,-1,0),(12,-7,1)))):
  y=row*8
  for x in range(16):
   at,k,short=next((c for c in reversed(course) if x>=c[0]),course[-1])
   for a in range(8):im.putpixel((x,y+a),_tone('#46392b') if a==7-short else _tone('#3a2f24') if a>7-short else _tone('#4f4232') if x==at else _tone('#6b5b47',k+(5 if a==0 else 0)))
  for n,(at,k,short) in enumerate(course):
   wide=(course[(n+1)%4][0]-at)%16
   for step in (6,-6):
    x,a=(at+rng.randint(1,wide-1))%16,rng.randint(0,3);_tints(im,[(x,y+b,step) for b in range(a,a+rng.randint(2,3))])
 if look==1:_put(im,[(11,3,14),(11,4,4),(11,5,0),(11,6,0)],'#46392b')
 if look==2:_put(im,[(5,13,2),(6,13,2),(6,14,0),(5,14,0),(5,12,10)],'#3a2f24')
 if look==3:_put(im,[(3,3,4),(4,3,12)],'#46392b');_tints(im,[(3,2,-9),(4,4,-9),(3,4,-9)])
 return im
def lot_wall(look=0):
 im=Image.new('RGBA',(16,16),'#a59e91');rng=_seed('lot_wall',look)
 for row,tones in enumerate(((0,-7),(4,-2),(-5,3),(2,-9))):
  for n,k in enumerate(tones):
   x0,y=row%2*4+n*8,row*4;_put(im,[((x0+x)%16,y+a,k+(6,0,-5)[a]) for x in range(1,8) for a in range(3)],'#8b5b4c')
   for _ in range(2):looks.tint(im,(x0+rng.randint(1,7))%16,y+rng.randrange(3),rng.choice((-6,6)),1)
 if look==1:_put(im,[(13,4,-12),(14,4,-12),(14,5,-12)],'#a59e91')
 if look==2:_tints(im,[(9,8,14),(10,8,18),(11,8,14),(10,9,18),(11,9,18),(12,9,14),(11,10,12)])
 return im
def carpet():return _stipple(Image.new('RGBA',(16,16),'#5d6670'),'carpet',(-5,4))
def ceiling(look=0):
 im=_stipple(Image.new('RGBA',(16,16),'#e3dfd3'),'ceiling',(-4,4,-3),3)
 return looks.crack(im,(5,3),(0,1),9,8401,-16) if look==1 else looks.crack(im,(4,10),(1,0),8,8407,-14) if look==2 else im
def ceiling_tile(look=0):
 im=Image.new('RGBA',(16,16),'#dcd8cb');d=ImageDraw.Draw(im)
 for y in range(3,15,3):
  for x in range(3 if y%2 else 4,15,3):d.point((x,y),fill='#cdc8ba')
 d.line((1,1,15,1),fill='#e8e4d8');d.line((1,1,1,15),fill='#e8e4d8');d.line((0,0,15,0),fill='#a7a294');d.line((0,0,0,15),fill='#a7a294')
 return looks.spot(im,(9,8),4.6,8411,'#b9a984',.55,True) if look==1 else looks.spot(im,(6,10),3.2,8414,'#b9a984',.45,True) if look==2 else im
def trim(look=0):
 # One long beam under the porch's roof: a joint in it now and then, and nothing else.
 im=Image.new('RGBA',(16,16),'#e6e2d6');d=ImageDraw.Draw(im)
 for y,c in ((0,'#eeeade'),(14,'#dbd7ca'),(15,'#c4beae')):d.line((0,y,15,y),fill=c)
 if look:x=5 if look==1 else 11;d.line((x,0,x,14),fill='#cfc9ba')
 return im
def asphalt(look=0):
 im=_stipple(Image.new('RGBA',(16,16),'#3c3f42'),'asphalt',(-7,7,-5,6,-9),2,56)
 return looks.crack(im,(3,2),(1,1),10,8423,-16) if look==1 else looks.crack(im,(12,3),(0,1),9,8426,-16) if look==2 else im
def asphalt_line(look=0):
 im=asphalt();_put(im,[(x,y,0 if x in (7,8) else -5) for y in range(16) for x in range(6,10)],'#cfcfc4')
 for x,y,much in {1:((6,4,1),(6,5,1),(7,5,.5),(9,11,1),(8,11,.4)),2:((9,3,1),(9,4,1),(8,3,.4),(6,9,1),(6,12,.6)),3:((7,7,.5),(8,7,.7),(9,7,1),(8,8,.5),(6,2,1))}.get(look,()):looks.tint(im,x,y,'#4a4d50',much)
 return im
def overcast():return _stipple(Image.new('RGBA',(16,16),'#8d9497'),'overcast',(-2,2),3)
def night():
 # 0.4.842: rain cloud after dark, over the boat shelter's lake and behind the bathroom's window. One color and no other: it is drawn in a light of its own,
 # the same on every side, and nothing on it or between two squares of it shows where the sky has its corners.
 return Image.new('RGBA',(16,16),'#151b27')
# 0.4.842: the boat shelter's boards where the rain gets at them, its open roof, and the bathroom's floor.
def pavilion_wet(look=0):
 where={2:dict(joints={1:5}),3:dict(joints={0:11}),4:dict(joints={2:8})}.get(look,{})
 return _boards('pavilion_wet','#575140','#34332a',[(5,0),(5,-5),(6,3)],look,upright=True,streaks=3,run=(4,9),deep=6,light=10,edge=(8,-2),**where)
def roof_boards(look=0):
 # What the shakes are nailed to, seen from below.
 where={2:dict(joints={0:6}),3:dict(joints={1:10}),4:dict(knots={1:8})}.get(look,{})
 return _boards('roof_boards','#7a6347','#4a3b2a',[(8,0),(8,-6)],look,upright=True,streaks=3,run=(4,9),deep=6,light=5,edge=(5,-2),**where)
def roof_edge():
 # The end of a course: the shakes' butts from outside, a board from inside. The upper half is an upper slab's, the lower a lower one's.
 im=Image.new('RGBA',(16,16),'#66533c')
 for y in (0,8):
  for x in range(16):_put(im,[(x,y,9),(x,y+6,-8),(x,y+7,-24)],'#66533c')
  _put(im,[((x+a)%16,y+b,k) for x,b,k,long in ((1,2,-5,9),(8,4,-5,11),(13,3,4,8)) for a in range(long)],'#66533c')
 return im
def bath_tile(look=0):
 # Small eight-sided tiles with dark dots between their corners.
 im=Image.new('RGBA',(16,16),'#d3d0c2')
 _put(im,[(x,y,-22) for x in range(16) for y in range(16) if x%8==0 or y%8==0],'#d3d0c2')
 _put(im,[(cx+x,cy+y,5) for cx in (0,8) for cy in (0,8) for x,y in ((2,1),(3,1),(4,1),(5,1),(1,2),(1,3),(1,4),(1,5))],'#d3d0c2')
 _put(im,[((cx+x)%16,(cy+y)%16,0 if x or y else 9) for cx in (0,8) for cy in (0,8) for x in (-1,0,1) for y in (-1,0,1)],'#4b6152')
 if look==1:_tints(im,[(11,11,-15),(12,12,-20),(12,13,-20),(13,14,-15)])
 if look==2:_put(im,[(cx,cy,-9) for cx in range(2,7) for cy in range(2,7)],'#d3d0c2')
 if look==3:_put(im,[(cx,cy,-7) for cx in range(10,15) for cy in range(2,7)],'#d3d0c2')
 return im
def wainscot():
 # It is only ever one block high: the cap and the foot belong to it, and its top is a plain painted ledge.
 im=Image.new('RGBA',(16,16),'#a9b29a');d=ImageDraw.Draw(im)
 for x in (0,4,8,12):d.line((x,0,x,15),fill='#8b9580');d.line((x+1,0,x+1,15),fill='#b6bfa7')
 for y,c in ((0,'#c9d0bb'),(1,'#b6bfa7'),(2,'#8b9580'),(13,'#c1c9b3'),(14,'#a9b29a'),(15,'#97a18b')):d.line((0,y,15,y),fill=c)
 return im
def counter():
 im=_boards('counter','#b99a72','#8e7051',[(4,0),(4,-4),(4,3),(4,-1)],upright=True,streaks=1,run=(4,8),deep=5,light=4,edge=(4,-2));d=ImageDraw.Draw(im)
 d.rectangle((0,0,15,1),fill='#d8cbb0');d.line((0,2,15,2),fill='#8e7051');d.rectangle((0,14,15,15),fill='#5f4a35');return im
def counter_top():return _stipple(Image.new('RGBA',(16,16),'#d8cbb0'),'counter_top',(-5,4),4)
# Which pictures a block has beside its plain one: how often the plain one is laid, then each further look with how often it is, and the turns they are laid in.
# Boards have a second plain one with other grain. What has a joint at its edge, boards or stripes is never turned.
FURTHER={'wallpaper':(1,[],(0,)),'panels':(8,[(1,8),(2,1),(3,1)],(0,)),'linoleum':(10,[(1,1),(2,1)],(0,180)),'tile':(14,[(1,1),(2,1),(3,1)],(0,)),
 'carpet':(1,[],looks.EVERY_WAY),'floorboards':(3,[(1,3),(2,1),(3,1),(4,1),(5,1)],(0,)),'porch_boards':(3,[(1,3),(2,1),(3,1),(4,1)],(0,)),
 'pavilion':(6,[(1,6),(2,2),(3,2),(4,2),(5,1)],(0,)),'clapboard':(12,[(1,1),(2,1),(3,1)],(0,)),'shingles':(12,[(1,1),(2,1),(3,1)],(0,)),'shake':(12,[(1,1),(2,1),(3,1)],(0,)),
 'ceiling':(20,[(1,1),(2,1)],looks.EVERY_WAY),'ceiling_tile':(40,[(1,1),(2,1)],(0,)),'trim':(10,[(1,1),(2,1)],(0,)),'asphalt':(16,[(1,1),(2,1)],looks.EVERY_WAY),
 'asphalt_line':(14,[(1,1),(2,1),(3,1)],(0,)),'overcast':(1,[],looks.EVERY_WAY),'lot_wall':(12,[(1,1),(2,1)],(0,)),
 'pavilion_wet':(6,[(1,6),(2,2),(3,2),(4,2)],(0,)),'roof_boards':(6,[(1,6),(2,2),(3,2),(4,1)],(0,)),'bath_tile':(20,[(1,1),(2,2),(3,2)],(0,))}
def surface(name,look=0):draw=globals()[name];return draw(look) if FURTHER[name][1] else draw()
def textures():
 t={name:surface(name) for name in FURTHER}
 t.update(night=night(),roof_edge=roof_edge(),wainscot=wainscot(),wainscot_top=Image.new('RGBA',(16,16),'#bcc4ae'),counter=counter(),counter_top=counter_top())
 # The porch: white posts, rails, lattice and windows.
 im=Image.new('RGBA',(16,16),'#e3dfd2');d=ImageDraw.Draw(im);d.line((0,0,0,15),fill='#c8c2b3');d.line((15,0,15,15),fill='#c8c2b3');d.line((1,0,1,15),fill='#f1ede1')
 _speckle(im,'post_side',['#d7d2c4','#ece8dc'],20);t['post_side']=im
 im=Image.new('RGBA',(16,16),'#d9d4c6');d=ImageDraw.Draw(im);d.rectangle((0,0,15,15),outline='#bfb9aa');d.rectangle((3,3,12,12),outline='#e9e5d9');t['post_end']=im
 t['rail']=_speckle(Image.new('RGBA',(16,16),'#e0dccf'),'rail',['#cfc9ba','#ece8dc','#c4bead'],46)
 t['picket']=_speckle(Image.new('RGBA',(16,16),'#d2cdbf'),'picket',['#bdb7a7','#e2ddd0','#a9a393','#c7c1b2'],70)
 im=Image.new('RGBA',(16,16),(0,0,0,0));d=ImageDraw.Draw(im)
 # Open diamond lattice: two crossing laths every eight texels, gaps left clear.
 for k in range(-16,32,8):
  for w in (0,1):d.line((k+w,0,k+15+w,15),fill='#e7e3d7');d.line((k+15+w,0,k+w,15),fill='#d6d1c3')
 t['lattice']=im
 im=Image.new('RGBA',(16,16),(0,0,0,0));d=ImageDraw.Draw(im);d.rectangle((7,0,8,15),fill='#d4cfc1');t['lattice_edge']=im
 im=Image.new('RGBA',(16,16),(196,214,214,58));d=ImageDraw.Draw(im)
 for k in [(3,11,6,8),(4,13,9,8),(9,6,11,4)]:d.line(k,fill=(232,240,238,120))
 d.rectangle((0,0,15,15),outline='#ebe7dc');d.line((0,8,15,8),fill='#ebe7dc');d.line((8,0,8,15),fill='#ebe7dc');t['window']=im
 im=Image.new('RGBA',(16,16),(0,0,0,0));d=ImageDraw.Draw(im);d.rectangle((7,0,8,15),fill='#ebe7dc');t['window_edge']=im
 # Doors: a white panel door, an office door with frosted glass, and a rough boathouse door.
 def door(name,mid,dark,light,top):
  im=Image.new('RGBA',(16,16),mid);d=ImageDraw.Draw(im);d.rectangle((0,0,15,15),outline=dark)
  if top=='panels':d.rectangle((3,2,12,13),outline=dark);d.line((4,3,11,3),fill=light)
  elif top=='frosted':d.rectangle((3,2,12,12),fill='#c9d3d2');d.rectangle((3,2,12,12),outline=dark);d.line((4,4,9,4),fill='#e6ecea')
  elif top=='planks':
   for x in [4,8,12]:d.line((x,0,x,15),fill=dark)
   d.line((1,4,14,4),fill=dark)
  elif top=='bottom_panels':d.rectangle((3,2,12,13),outline=dark);d.point((13,1),fill='#b39a55');d.point((13,2),fill='#8f7a42')
  elif top=='bottom_planks':
   for x in [4,8,12]:d.line((x,0,x,15),fill=dark)
   d.line((1,11,14,11),fill=dark);d.point((13,1),fill='#6b6b66')
  _speckle(im,name,[light,dark],12);t[name]=im
 door('panel_door_top','#e4e0d4','#bdb7a8','#f1ede2','panels');door('panel_door_bottom','#e4e0d4','#bdb7a8','#f1ede2','bottom_panels')
 door('office_door_top','#a3825d','#7c6245','#bb9a74','frosted');door('office_door_bottom','#a3825d','#7c6245','#bb9a74','bottom_panels')
 door('boathouse_door_top','#6f6455','#4f473d','#857a68','planks');door('boathouse_door_bottom','#6f6455','#4f473d','#857a68','bottom_planks')
 # The shelter: weathered dock rails and posts.
 t['dock_rail']=_speckle(Image.new('RGBA',(16,16),'#7d776c'),'dock_rail',['#6d675d','#8c867a','#5f5a51'],80)
 im=Image.new('RGBA',(16,16),'#77705f');d=ImageDraw.Draw(im)
 for x in [3,7,11]:d.line((x,0,x,15),fill='#655f50')
 _speckle(im,'dock_post_side',['#857d6b','#5d5749'],30);t['dock_post_side']=im
 im=Image.new('RGBA',(16,16),'#857c69');d=ImageDraw.Draw(im);d.ellipse((2,2,13,13),outline='#6d6555');d.ellipse((5,5,10,10),outline='#6d6555');t['dock_post_end']=im
 # A rope for the swing: the chain template samples two three-texel strips.
 im=Image.new('RGBA',(16,16),(0,0,0,0));d=ImageDraw.Draw(im)
 for y in range(16):
  for x in range(6):d.point((x,y),fill='#b49b6f' if (x+y)%3 else '#8f7a55')
 t['rope']=im
 return t

BLOCKS=[
 # (id, kind, textures)
 ('read_wallpaper','cube',{'all':'wallpaper'}),('read_clapboard','cube',{'all':'clapboard'}),('read_linoleum','cube',{'all':'linoleum'}),
 ('read_panels','cube',{'all':'panels'}),('read_tile','cube',{'all':'tile'}),('read_pavilion','cube',{'all':'pavilion'}),
 ('read_carpet','cube',{'all':'carpet'}),('read_ceiling_tile','cube',{'all':'ceiling_tile'}),('read_ceiling','cube',{'all':'ceiling'}),
 ('read_counter','topped',{'top':'counter_top','side':'counter'}),('read_asphalt','cube',{'all':'asphalt'}),('read_asphalt_line','cube',{'all':'asphalt_line'}),
 ('read_lot_wall','cube',{'all':'lot_wall'}),('read_overcast','cube',{'all':'overcast'}),('read_porch_boards','cube',{'all':'porch_boards'}),
 ('read_shingles','cube',{'all':'shingles'}),('read_trim','cube',{'all':'trim'}),('read_floorboards','cube',{'all':'floorboards'}),
 ('read_wainscot','topped',{'top':'wainscot_top','side':'wainscot'}),('read_night','sky',{'all':'night'}),
 ('read_pavilion_wet','cube',{'all':'pavilion_wet'}),('read_bath_tile','cube',{'all':'bath_tile'}),('read_lined','lined',{'out':'clapboard','in':'wallpaper'}),
 ('read_roof_slab','roof',{'top':'shake','bottom':'roof_boards','side':'roof_edge'}),
 ('read_post','pillar',{'end':'post_end','side':'post_side'}),('read_dock_post','pillar',{'end':'dock_post_end','side':'dock_post_side'}),
 ('read_porch_board_slab','slab',{'all':'porch_boards','double':'read_porch_boards'}),('read_shingle_slab','slab',{'all':'shingles','double':'read_shingles'}),
 ('read_shake_slab','slab',{'all':'shake','double':None}),
 ('read_porch_step','stairs',{'all':'porch_boards'}),('read_dock_step','stairs',{'all':'pavilion'}),('read_shingle_stairs','stairs',{'all':'shingles'}),
 ('read_rail','fence',{'all':'rail'}),('read_picket','fence',{'all':'picket'}),('read_dock_rail','fence',{'all':'dock_rail'}),
 ('read_gate','gate',{'all':'picket'}),
 ('read_window','pane',{'pane':'window','edge':'window_edge'}),('read_lattice','pane',{'pane':'lattice','edge':'lattice_edge'}),
 ('read_panel_door','door',{'top':'panel_door_top','bottom':'panel_door_bottom'}),('read_office_door','door',{'top':'office_door_top','bottom':'office_door_bottom'}),
 ('read_boathouse_door','door',{'top':'boathouse_door_top','bottom':'boathouse_door_bottom'}),
 ('read_rope','chain',{'all':'rope'}),
]
def _tex(name):return f'{NS}:block/house_read/{name}'
def _model(data,name,model):data[f'models/block/{name}.json']=model
def _state(data,name,state):data[f'blockstates/{name}.json']=state
def _every(picture):
 """The looks of a material as (the ending of its models, its picture, how often it is laid)."""
 plain,marked,_=FURTHER[picture];return [('',picture,plain)]+[(f'_{look}',f'{picture}_{look}',often) for look,often in marked]
def _worn(state,picture):
 """0.4.840: a slab or a step of a material shows the same looks as its whole block, under the states it has always had."""
 for key,one in state['variants'].items():state['variants'][key]=[{**one,'model':one['model']+look,'weight':often} for look,_,often in _every(picture)]
 return state
FACES=['north','east','south','west']
def _stairs_state(m):
 base={'east':0,'south':90,'west':180,'north':270};v={}
 for f in ['east','north','south','west']:
  for half in ['bottom','top']:
   for shape in ['inner_left','inner_right','outer_left','outer_right','straight']:
    model=m('' if shape=='straight' else '_'+shape.split('_')[0]);y=base[f]
    if shape!='straight':y+=(-90 if shape.endswith('left') else 0) if half=='bottom' else (0 if shape.endswith('left') else 90)
    e={'model':model,'uvlock':True}
    if half=='top':e['x']=180
    if y%360:e['y']=y%360
    v[f'facing={f},half={half},shape={shape}']=e
 return {'variants':v}
def _gate_state(m):
 base={'south':0,'west':90,'north':180,'east':270};v={}
 for f in ['east','north','south','west']:
  for wall in ['false','true']:
   for opened in ['false','true']:
    e={'model':m(('_wall' if wall=='true' else '')+('_open' if opened=='true' else '')),'uvlock':True}
    if base[f]:e['y']=base[f]
    v[f'facing={f},in_wall={wall},open={opened}']=e
 return {'variants':v}
def _fence_state(m):
 parts=[{'apply':{'model':m('_post')}}]
 for face,y in zip(FACES,[0,90,180,270]):
  a={'model':m('_side'),'uvlock':True}
  if y:a['y']=y
  parts.append({'apply':a,'when':{face:'true'}})
 return {'multipart':parts}
def _pane_state(m):
 return {'multipart':[{'apply':{'model':m('_post')}},{'apply':{'model':m('_side')},'when':{'north':'true'}},{'apply':{'model':m('_side'),'y':90},'when':{'east':'true'}},
  {'apply':{'model':m('_side_alt')},'when':{'south':'true'}},{'apply':{'model':m('_side_alt'),'y':90},'when':{'west':'true'}},{'apply':{'model':m('_noside')},'when':{'north':'false'}},
  {'apply':{'model':m('_noside_alt')},'when':{'east':'false'}},{'apply':{'model':m('_noside_alt'),'y':90},'when':{'south':'false'}},{'apply':{'model':m('_noside'),'y':270},'when':{'west':'false'}}]}
def _door_state(m):
 v={}
 for half in ['lower','upper']:
  for hinge in ['left','right']:
   for opened in [False,True]:
    n=('bottom' if half=='lower' else 'top')+'_'+hinge+('_open' if opened else '')
    for face,rot in [('east',0),('south',90),('west',180),('north',270)]:
     y=(rot+(90 if hinge=='left' else -90))%360 if opened else rot;e={'model':m('_'+n)}
     if y:e['y']=y
     v[f'facing={face},half={half},hinge={hinge},open={str(opened).lower()}']=e
 return {'variants':v}
def blocks(out):
 """Models and blockstates for every material, with the vanilla templates' own state logic."""
 data={};images={}
 for name,kind,tex in BLOCKS:
  m=lambda suffix='',name=name:f'{NS}:block/{name}{suffix}'
  if kind=='cube':
   picture=tex['all'];_model(data,name,{'parent':'minecraft:block/cube_all','textures':{'all':_tex(picture)}});_state(data,name,{'variants':{'':{'model':m()}}})
   if picture in FURTHER:
    plain,marked,turns=FURTHER[picture];images[picture]=surface(picture)
    if marked:looks.looks(images,data,name,'block/house_read/'+picture,plain,[(surface(picture,look),often) for look,often in marked],turns,key=lambda path:path.rsplit('/',1)[1])
    elif len(turns)>1:looks.turned(data,name)
  elif kind=='topped':
   # 0.4.840: a counter's top and a wainscot's ledge are plain. They had been the front's picture, with its edge strip and its grooves on the top as well.
   _model(data,name,{'parent':'minecraft:block/cube_bottom_top','textures':{'top':_tex(tex['top']),'bottom':_tex(tex['top']),'side':_tex(tex['side'])}});_state(data,name,{'variants':{'':{'model':m()}}})
  elif kind=='sky':
   # Its own light and no shade: the sides, the top and the corners between them are one color.
   own={'block_light':15,'sky_light':15,'ambient_occlusion':False}
   _model(data,name,{'parent':'minecraft:block/block','ambientocclusion':False,'textures':{'particle':_tex(tex['all']),'all':_tex(tex['all'])},
    'elements':[{'from':[0,0,0],'to':[16,16,16],'shade':False,'neoforge_data':own,'faces':{side:{'texture':'#all','cullface':side} for side in ('down','up','north','south','west','east')}}]})
   _state(data,name,{'variants':{'':{'model':m()}}})
  elif kind=='lined':
   # Boards outside, paper on the side it faces. The ends of a wall show boards.
   for look,picture,_ in _every(tex['out']):
    _model(data,name+look,{'parent':'minecraft:block/cube','textures':{'particle':_tex(picture),**{side:_tex(picture) for side in ('down','up','south','west','east')},'north':_tex(tex['in'])}})
   _state(data,name,{'variants':{f'facing={face}':[{'model':m(look),**({'y':y} if y else {}),'weight':often} for look,_,often in _every(tex['out'])] for face,y in (('north',0),('east',90),('south',180),('west',270))}})
  elif kind=='roof':
   # A slab with shakes above and boards below, whose looks go by the boards: they are what is seen. A mark on the shakes comes with plain boards.
   above,below=_every(tex['top']),_every(tex['bottom'])
   pairs=[(above[0][1],picture,often) for _,picture,often in below]+[(picture,below[i%2][1],often) for i,(_,picture,often) in enumerate(above) if i]
   for i,(up,down,_) in enumerate(pairs):
    three={'top':_tex(up),'bottom':_tex(down),'side':_tex(tex['side'])};look=f'_{i}' if i else ''
    _model(data,name+look,{'parent':'minecraft:block/slab','textures':three});_model(data,name+'_top'+look,{'parent':'minecraft:block/slab_top','textures':three})
    _model(data,name+'_double'+look,{'parent':'minecraft:block/cube_bottom_top','textures':three})
   _state(data,name,{'variants':{f'type={kind_}':[{'model':m(half+(f'_{i}' if i else '')),'weight':often} for i,(_,_,often) in enumerate(pairs)] for kind_,half in (('bottom',''),('double','_double'),('top','_top'))}})
  elif kind=='pillar':
   _model(data,name,{'parent':'minecraft:block/cube_column','textures':{'end':_tex(tex['end']),'side':_tex(tex['side'])}})
   _model(data,name+'_horizontal',{'parent':'minecraft:block/cube_column_horizontal','textures':{'end':_tex(tex['end']),'side':_tex(tex['side'])}})
   _state(data,name,{'variants':{'axis=x':{'model':m('_horizontal'),'x':90,'y':90},'axis=y':{'model':m()},'axis=z':{'model':m('_horizontal'),'x':90}}})
  elif kind=='slab':
   for look,picture,_ in _every(tex['all']):
    all3={'bottom':_tex(picture),'top':_tex(picture),'side':_tex(picture)}
    _model(data,name+look,{'parent':'minecraft:block/slab','textures':all3});_model(data,name+'_top'+look,{'parent':'minecraft:block/slab_top','textures':all3})
    if not tex['double']:_model(data,name+'_double'+look,{'parent':'minecraft:block/cube_all','textures':{'all':_tex(picture)}})
   double=f"{NS}:block/{tex['double']}" if tex['double'] else m('_double')
   _state(data,name,_worn({'variants':{'type=bottom':{'model':m()},'type=double':{'model':double},'type=top':{'model':m('_top')}}},tex['all']))
  elif kind=='stairs':
   for look,picture,_ in _every(tex['all']):
    all3={'bottom':_tex(picture),'top':_tex(picture),'side':_tex(picture)}
    for suffix,parent in [('','stairs'),('_inner','inner_stairs'),('_outer','outer_stairs')]:_model(data,name+suffix+look,{'parent':'minecraft:block/'+parent,'textures':all3})
   _state(data,name,_worn(_stairs_state(m),tex['all']))
  elif kind=='fence':
   for suffix,parent in [('_post','fence_post'),('_side','fence_side')]:_model(data,name+suffix,{'parent':'minecraft:block/'+parent,'textures':{'texture':_tex(tex['all'])}})
   _state(data,name,_fence_state(m))
  elif kind=='gate':
   for suffix,parent in [('','template_fence_gate'),('_open','template_fence_gate_open'),('_wall','template_fence_gate_wall'),('_wall_open','template_fence_gate_wall_open')]:_model(data,name+suffix,{'parent':'minecraft:block/'+parent,'textures':{'texture':_tex(tex['all'])}})
   _state(data,name,_gate_state(m))
  elif kind=='pane':
   for suffix in ['_post','_side','_side_alt','_noside','_noside_alt']:_model(data,name+suffix,{'parent':'minecraft:block/template_glass_pane'+suffix,'render_type':'minecraft:translucent','textures':{'pane':_tex(tex['pane']),'edge':_tex(tex['edge'])}})
   _state(data,name,_pane_state(m))
  elif kind=='door':
   for half in ['bottom','top']:
    for hinge in ['left','right']:
     for opened in ['','_open']:_model(data,f'{name}_{half}_{hinge}{opened}',{'parent':f'minecraft:block/door_{half}_{hinge}{opened}','render_type':'minecraft:cutout','textures':{'bottom':_tex(tex['bottom']),'top':_tex(tex['top'])}})
   _state(data,name,_door_state(m))
  elif kind=='carpet':_model(data,name,{'parent':'minecraft:block/carpet','textures':{'wool':_tex(tex['all'])}});_state(data,name,{'variants':{'':{'model':m()}}})
  elif kind=='chain':
   _model(data,name,{'parent':'minecraft:block/chain','render_type':'minecraft:cutout','textures':{'particle':_tex(tex['all']),'all':_tex(tex['all'])}})
   _state(data,name,{'variants':{'axis=x':{'model':m(),'x':90,'y':90},'axis=y':{'model':m()},'axis=z':{'model':m(),'x':90}}})
 for path,value in data.items():out[path]=(json.dumps(value,indent=2)+'\n').encode()
 for picture,(_,marked,_) in FURTHER.items():
  for look,_ in marked:images[f'{picture}_{look}']=surface(picture,look)
 for name,im in images.items():
  buf=io.BytesIO();im.save(buf,format='PNG');out[f'textures/block/house_read/{name}.png']=buf.getvalue()

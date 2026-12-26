"""Additive, authored native-pixel materials and fitted room objects.

Every model and its native collision are generated from the same physical cuboids.
No historical NPC sheets, original puzzle textures, containers or loot are replaced.
"""
from pathlib import Path
import argparse, io, json, random, re
import flicker
from PIL import Image, ImageDraw
ROOT=Path(__file__).resolve().parents[1]
A=ROOT/'src/main/resources/assets/the_oldest_house'
P='the_oldest_house:block/interiors/'
PAINT={}; OUT={}; M={}
def tile(name,bg):
 im=Image.new('RGBA',(16,16),bg);PAINT[name]=im;return ImageDraw.Draw(im)
def wood(name,bg,dark,light,vertical=False):
 d=tile(name,bg)
 for y in (0,5,10,15):
  d.line((y,0,y,15) if vertical else (0,y,15,y),fill=dark)
 for x,y,w in ((2,2,6),(8,7,4),(1,12,5),(11,3,3)):
  d.line((y,x,y,x+w) if vertical else (x,y,x+w,y),fill=light)
 return d
def paper(name,bg,ink,pattern):
 d=tile(name,bg)
 if pattern=='stripe':
  for x in (1,5,9,13):d.line((x,0,x,15),fill=ink)
 elif pattern=='rose':
  for x,y in ((3,3),(11,11)):
   for dx,dy in ((0,0),(-1,-1),(1,-1)):d.point((x+dx,y+dy),fill=ink)
   d.line((x,y+1,x,y+3),fill='#79836c');d.point((x+1,y+2),fill='#79836c')
 elif pattern=='star':
  for x,y in ((3,3),(11,11)):d.line((x-2,y,x+2,y),fill=ink);d.line((x,y-2,x,y+2),fill=ink)
 elif pattern=='damask':
  for x,y in ((4,4),(12,12)):d.line((x,y-3,x-2,y,x,y+3,x+2,y,x,y-3),fill=ink);d.point((x,y),fill=ink)
 elif pattern=='cracks':
  d.line((1,0,2,3,1,6,3,8,2,11),fill=ink);d.line((14,9,13,12,14,15),fill=ink)
 d.point((7,13),fill=ink)
 return d
paper('sickroom_plaster','#82755c','#615b4c','cracks');wood('sickroom_boards','#665139','#352e25','#826748')
paper('clap_stars','#a2b9b2','#d8ce99','star');wood('clap_boards','#b49b71','#75674f','#c4ae87')
paper('hill_roses','#c2b6a2','#967d81','rose');wood('hill_dado','#687b79','#3f514f','#8b9c91',True);wood('hill_floor','#544537','#302c26','#72604b')
paper('workshop_plaster','#cec8ad','#a1a18d','cracks');wood('bench','#9d7950','#5c4931','#b99361')
d=tile('cutting_mat','#46625b')
for a in (0,4,8,12):d.line((a,0,a,15),fill='#6e8b73');d.line((0,a,15,a),fill='#6e8b73')
d.line((1,14,14,1),fill='#c1b67d')
paper('usher_linen','#68675d','#44483e','stripe');wood('usher_boards','#4f5043','#2f352c','#69705d')
d=tile('vault_stone','#555b52')
for y in (0,8,15):d.line((0,y,15,y),fill='#343f38')
for x,y in ((0,0),(8,8)):d.line((x,y,x,y+7),fill='#343f38')
d.line((3,1,4,4,3,7),fill='#7b846c');d.line((13,10,12,15),fill='#3c5041')
paper('crimson_silk','#753b3f','#9b5654','damask');wood('crimson_walnut','#4a342b','#251f1d','#73513a')
paper('trailer_paper','#c1b39a','#9b8d73','stripe')
d=tile('trailer_vinyl','#b9b49a');d.rectangle((0,0,7,7),fill='#84938b');d.rectangle((8,8,15,15),fill='#84938b')
for x,y in ((2,4),(9,11),(13,2)):d.line((x,y,x+2,y+1),fill='#797e70')
paper('confession_paper','#847455','#a38c61','stripe');wood('confession_oak','#493c30','#292721','#6c5842',True)
paper('watchroom_flowers','#c4c7b6','#8b98a4','rose');wood('watchroom_boards','#b69265','#735b41','#c6a878')
wood('holiday_pine','#a48757','#6d593d','#bf9d69',True)
d=tile('holiday_tile','#8faaa5')
for a in (0,8):d.line((a,0,a,15),fill='#d6d6bc');d.line((0,a,15,a),fill='#d6d6bc')
d.point((4,11),fill='#617d7e');d.point((11,4),fill='#b6c9bb')
paper('karen_paper','#a9a4b4','#d1c6c2','stripe')
d=tile('karen_cork','#9c7958')
for x,y in ((1,2),(4,12),(9,3),(13,11),(6,7),(3,14),(11,8)):d.point((x,y),fill='#695842');d.point(((x+2)%16,(y+1)%16),fill='#b3946d')
wood('nursery_paint','#c8c0a1','#8c8e7b','#e3dbbd');wood('nursery_linen','#c6bf9e','#a1957b','#ded4b3');wood('camp_canvas','#77755c','#4b5143','#959276')
for args in [('oak','#80613e','#493c2b','#a6804e'),('darkwood','#49362b','#28221e','#6d5037'),('whitewood','#b6b7a0','#7b8b80','#d5d4b6'),('bluewood','#627c85','#3a535e','#819697'),('linen','#c8bfa3','#a1957b','#e0d5b8')]:wood(*args)
for n,c,edge in [('iron','#596460','#303c3a'),('brass','#aa8950','#665537'),('enamel','#d2cfb8','#8d9e93'),('blue_enamel','#6d969b','#456870'),('water','#598a91','#9fbeb2'),('ink','#292d2b','#53635c'),('amber','#c6a76c','#e0c58a')]:
 d=tile(n,c);d.rectangle((0,0,15,15),outline=edge);d.line((2,2,12,2),fill=edge)
d=tile('paper','#d8ceb3')
for y,w in ((3,10),(6,8),(9,11),(12,6)):d.line((2,y,w,y),fill='#7a7763')
d.line((1,0,1,15),fill='#b39b7b')
d=tile('keys','#e4dcc1')
for x in (0,4,8,12):d.line((x,0,x,15),fill='#4c4b40')
for x in (1,9):d.rectangle((x,0,x+1,8),fill='#303630')
d=tile('photo','#635d59');d.rectangle((1,1,14,14),outline='#c7b797');d.rectangle((5,3,10,7),fill='#aca090');d.rectangle((3,8,12,13),fill='#353f42');d.line((6,5,9,5),fill='#544b44')
d=tile('spools','#756d58')
for x in (4,11):d.ellipse((x-3,5,x+3,11),fill='#b6b39d',outline='#333f3c');d.point((x,8),fill='#353c37')
d=tile('thread','#bbb29b')
for y in (3,5,7,9,11,13):d.line((1,y,14,y),fill='#8d8b74')
d=tile('model_plan','#cfc4a4');d.rectangle((1,1,14,14),outline='#81755b');d.rectangle((3,3,12,11),outline='#536e73');d.line((8,3,8,7),fill='#536e73');d.line((3,8,6,8),fill='#536e73');d.rectangle((10,5,11,7),fill='#76856e');d.line((3,13,9,13),fill='#8c7856')
d=tile('usher_portrait','#5a5146');d.rectangle((0,0,15,15),outline='#9a7844');d.rectangle((2,2,13,13),fill='#303a34');d.rectangle((6,3,9,7),fill='#9b987a');d.line((6,5,9,5),fill='#494e40');d.rectangle((4,8,11,13),fill='#4a4c41');d.point((10,4),fill='#6f705b')
d=tile('height_marks','#b2b09c')
for y in (1,4,7,10,13):d.line((5,y,9,y),fill='#5b645d')
d.line((6,3,12,3),fill='#887267');d.line((7,9,12,9),fill='#887267')
d=tile('karen_board','#8f7353');d.rectangle((0,0,15,15),outline='#584d3d')
for x,y in ((2,2),(9,4),(3,9)):d.rectangle((x,y,x+4,y+4),fill='#ded0af');d.rectangle((x+1,y+1,x+3,y+3),fill='#657c7f');d.point((x+2,y),fill='#ad6254')
# 0.4.839: the workshop's long window. A gray sheet had stood right behind its glass. Each pane shows its square of the dusk over the garden: the wall and
# the hedge in the lowest row, the pines over them, the sky at the top, and what crosses a pane's edge crosses it at the same height in every pane.
SKY=['#1c2740','#1f2b47','#23304e','#283655','#2d3c5b','#334260','#394865','#414e69','#4a546d','#555a70','#626072','#706672','#7f6d71','#8f756e','#a07e6a','#b08866']
def pane(name,row,shape,seed):
 rnd=random.Random(seed);im=Image.new('RGBA',(16,16));PAINT[name]=im;px=im.load()
 def put_(x,y,c):
  if 0<=x<16 and 0<=y<16:px[x,y]=tuple(int(c[i:i+2],16) for i in (1,3,5))+(255,)
 far,near,deep='#2b3340','#161d1c','#101514'
 for y in range(16):
  for x in range(16):put_(x,y,SKY[y*5//15] if row=='high' else SKY[min(15,5+y*11//13)] if row=='mid' else near)
 if row=='high':
  if shape=='star':put_(5,6,'#c9d2df');put_(11,10,'#7d8aa3')
  elif shape=='stars':put_(12,3,'#aab6cb');put_(3,11,'#66738e');put_(8,8,'#5a6783')
  elif shape=='cloud':
   for x0,x1,y in ((0,9,9),(3,13,10),(0,6,11)):
    for x in range(x0,x1):put_(x,y,'#3d4760')
 elif row=='mid':
  # A line of far woods under the last of the light, and the pines this side of it.
  for x in range(16):
   for y in range(12-(1 if x in (3,4,9,10,11) else 0),16):put_(x,y,far)
  for x0,top,h in {'pines':((5,4,12),(11,7,9)),'pine':((9,3,13),),'low':((4,10,6),(12,9,7)),'gap':(),'house':((3,6,10),)}[shape]:
   for y in range(top,16):
    w=(0,0,1,1,2,1,2,3,2,3,4,3,4,5)[min(13,y-top)]
    for x in range(x0-max(0,w),x0+max(0,w)+1):put_(x,y,near)
  if shape=='house':
   for y in range(9,14):
    for x in range(9,14):put_(x,y,deep)
   for x in range(8,15):put_(x,9,deep)
   for x in range(10,13):put_(x,8,deep)
   put_(11,11,'#e0b065');put_(11,12,'#c08a48')
  for x in range(16):put_(x,15,near)
 else:
  # The garden wall, a course of coping on it, the hedge behind and the grass before, a little of the room's own light on it.
  for x in range(16):
   for y in range(0,3):put_(x,y,'#1c2523' if (x*3+y*5+seed)%7==0 else near)
   put_(x,3,'#4b4d4c')
   for y in range(4,11):put_(x,y,'#2e3131' if y in (6,9) or (x+(4 if y in (7,8) else 0))%8==0 else ('#3b3d3c' if rnd.random()<.8 else '#424544'))
   for y in range(11,16):put_(x,y,'#26301f' if (x*5+y*3+seed)%6 else '#33401f')
  if shape in ('ivy','creeper'):
   for x,y in ((5,3),(5,4),(6,4),(6,5),(5,6),(7,6),(6,7),(7,8),(6,9),(5,9)) if shape=='ivy' else ((9,2),(10,3),(11,3),(9,4),(10,4),(12,4),(11,5),(9,6),(12,6),(11,7)):put_(x,y,'#1d2a1c')
  elif shape=='pot':
   for x in range(9,13):put_(x,11,'#6b4632');put_(x,12,'#5a3a2a')
   for x,y in ((9,10),(10,9),(11,8),(12,9),(10,10),(11,10),(12,10)):put_(x,y,'#202c1d')
 # The sashes: dark wood, the light side of each bar toward the room's lamps.
 for i in range(16):
  put_(i,0,'#4a3826');put_(0,i,'#4a3826');put_(i,15,'#2a2017');put_(15,i,'#2a2017')
PANES={'low':[('wall',5),('ivy',1),('creeper',1),('pot',1)],'mid':[('low',3),('pine',2),('pines',2),('gap',2)],'high':[('clear',7),('cloud',2),('star',1),('stars',1)]}
for r_,shapes in PANES.items():
 for i,(shape,_) in enumerate(shapes):pane(f'workshop_panes_{r_}_{shape}',r_,shape,40+i)
pane('workshop_panes_mid_house','mid','house',47)
PAINT['workshop_panes']=PAINT.pop('workshop_panes_low_wall')
SURFACES=['workshop_panes','sickroom_plaster','sickroom_boards','clap_stars','clap_boards','hill_roses','hill_dado','hill_floor','workshop_plaster','usher_linen','usher_boards','vault_stone','crimson_silk','crimson_walnut','trailer_paper','trailer_vinyl','confession_paper','confession_oak','watchroom_flowers','watchroom_boards','holiday_pine','holiday_tile','karen_paper','karen_cork']
for n in SURFACES:M[n]=([(0,0,0,16,16,16,n)],None)
def put(n,parts,active=None):M[n]=(parts,active)
def desk(mat,top):return [(0,14,0,16,16,16,top)]+[(x,0,z,x+2,14,z+2,mat) for x in (1,13) for z in (1,13)]
def cabinet(n,mat,inside):
 base=[(0,0,2,16,2,16,mat),(0,2,2,2,16,16,mat),(14,2,2,16,16,16,mat),(2,2,14,14,16,16,mat),(2,14,2,14,16,14,mat),(2,7,3,14,8,14,mat)]
 shut=base+[(2,2,1,14,14,3,mat),(11,7,0,12,9,1,'brass')]
 opened=base+[(3,2,9,7,6,13,inside),(9,8,10,12,13,13,inside),(13,2,0,15,14,12,mat),(12,7,1,13,9,2,'brass')]
 put(n,shut,opened)
for n,mat,inside in [('medicine_press','darkwood','enamel'),('toy_cupboard','bluewood','amber'),('linen_press','nursery_paint','nursery_linen'),('model_drawers','bench','paper'),('usher_press','darkwood','linen'),('dictation_files','confession_oak','paper'),('watchroom_drawer','whitewood','spools'),('trailer_cupboard','oak','enamel'),('holiday_larder','holiday_pine','blue_enamel'),('slide_cabinet','bluewood','photo')]:cabinet(n,mat,inside)
def basin(mat,enamel):
 # A real open well: rim, recessed bowl floor and water occupy separate heights.
 return [(0,0,0,16,12,16,mat),(0,12,0,2,16,16,enamel),(14,12,0,16,16,16,enamel),
         (2,12,0,14,16,3,enamel),(2,12,13,14,16,16,enamel),(2,12,3,14,12.5,13,'ink'),
         (11,16-2,13,12,16,14,'iron'),(9,15,12,12,16,13,'iron')]
for n,mat,enamel in [('sickroom_washstand','darkwood','enamel'),('trailer_sink','whitewood','enamel'),('holiday_sink','holiday_pine','blue_enamel')]:
 base=basin(mat,enamel)
 put(n,base,base+[(2.1,13,3.1,13.9,13.15,12.9,'water'),(9.3,13.2,11.8,9.6,15,12.1,'water')])
for n,mat in [('bedside_lamp','brass'),('task_lamp','iron'),('karen_lamp','bluewood'),('hill_lamp','whitewood')]:
 base=[(4,0,4,12,1,12,mat),(7,1,7,9,9,9,mat),(3,7,3,13,12,13,'linen')];put(n,base,base[:-1]+[(3,7,3,13,12,13,'amber')])
base=[(1,0,2,15,2,14,'darkwood'),(2,2,3,14,3,11,'keys'),(2,3,11,14,12,14,'bluewood')];put('toy_piano',base,base+[(8,3,3,10,3.5,9,'ink')])
put('rocking_horse',[(2,0,3,4,2,15,'oak'),(12,0,3,14,2,15,'oak'),(3,2,6,5,7,8,'oak'),(11,2,6,13,7,8,'oak'),(3,7,5,13,10,12,'bluewood'),(3,9,3,7,15,7,'oak')],[(2,0,1,4,2,13,'oak'),(12,0,1,14,2,13,'oak'),(3,2,4,5,7,6,'oak'),(11,2,4,13,7,6,'oak'),(3,7,3,13,10,10,'bluewood'),(3,9,1,7,15,5,'oak')])
put('sewing_basket',[(2,0,2,14,8,14,'oak'),(3,8,3,13,9,13,'linen')],[(2,0,2,14,8,14,'oak'),(3,8,12,13,15,13,'linen'),(4,5,4,7,10,8,'thread'),(9,5,5,12,9,9,'bluewood')])
put('craft_bench',desk('bench','cutting_mat'));put('drafting_board',[(1,0,1,15,1,15,'bench'),(2,1,2,14,2,14,'paper'),(2,2,12,14,2.5,13,'brass')])
base=[(1,0,1,15,1,15,'bench'),(2,1,3,4,2,13,'iron'),(6,1,2,8,3,11,'oak'),(10,1,10,13,5,13,'blue_enamel')];put('model_tools',base,base+[(7,1,12,10,2,14,'linen')])
# Piano's lid is behind its keyboard: the player can actually see the keys from above.
base=[(0,12,8,16,14,16,'darkwood'),(0,9,1,16,10,8,'keys'),(0,0,1,2,9,3,'darkwood'),(14,0,1,16,9,3,'darkwood'),(0,0,13,2,12,15,'darkwood'),(14,0,13,16,12,15,'darkwood')]
put('usher_spinet',base+[(0,14,8,16,16,16,'darkwood')],base+[(0,14,14,16,16,16,'darkwood')])
put('cylinder_cabinet',desk('crimson_walnut','crimson_walnut')+[(1,5,8,15,6,15,'crimson_walnut'),(2,6,10,6,10,14,'brass'),(9,6,10,13,10,14,'brass')])
put('cylinder_horn',[(2,0,3,13,3,13,'darkwood'),(6,3,6,10,5,10,'brass'),(8,5,8,10,9,10,'brass'),(6,9,6,12,11,12,'brass'),(4,11,4,14,13,14,'brass'),(5,13,5,13,13.5,13,'ink')])
put('folding_music_stand',[(3,0,4,13,1,12,'iron'),(7,1,7,9,10,9,'iron'),(2,10,8,14,15,10,'darkwood'),(3,11,7,13,15,8,'paper')])
put('dictation_desk',desk('confession_oak','confession_oak'));put('ink_set',[(1,0,2,15,1,14,'darkwood'),(2,1,3,11,1.5,13,'paper'),(12,1,3,15,4,6,'ink'),(10,1,10,14,2,11,'brass')])
base=[(4,0,4,12,1,12,'darkwood'),(5,1,5,11,4,11,'brass'),(7,4,7,9,5,9,'iron')];put('desk_bell',base,base[:-1]+[(7,3.5,7,9,4,9,'iron')])
put('watchroom_tripod_case',[(1,0,3,15,4,13,'bluewood'),(2,4,4,14,5,12,'iron')],[(1,0,3,15,4,13,'bluewood'),(2,4,12,14,14,13,'bluewood'),(3,2,5,5,5,11,'iron'),(8,2,5,13,6,10,'ink')])
put('watchroom_tape',[(1,0,2,15,3,14,'bluewood'),(2,3,2,14,4,14,'bluewood')],[(1,0,2,15,3,14,'bluewood'),(2,3,13,14,13,14,'bluewood'),(2,2,4,14,4,12,'spools')])
put('holiday_crockery',[(1,0,2,15,2,14,'blue_enamel'),(2,2,3,8,3,10,'enamel'),(10,2,7,14,7,11,'blue_enamel')])
put('karen_slide_sorter',[(1,0,1,15,2,15,'bluewood'),(2,2,2,14,2.5,14,'photo')],[(1,0,1,15,2,15,'bluewood'),(2,2,2,14,2.5,14,'amber')])
put('camp_kit',[(1,0,1,15,8,15,'camp_canvas'),(2,8,2,14,9,14,'camp_canvas')],[(1,0,1,15,8,15,'camp_canvas'),(2,8,13,14,15,14,'camp_canvas'),(3,5,3,7,10,7,'enamel'),(9,5,5,12,9,12,'linen')])
for n,mat in [('model_plan','model_plan'),('usher_portrait','usher_portrait'),('hill_height_marks','height_marks'),('karen_noticeboard','karen_board')]:
 put(n,[(0,0,14,16,16,16,'bench' if n=='model_plan' else 'darkwood'),(1,1,13.5,15,15,14,mat)])
put('crimson_coat_hook',[(1,10,14,15,13,16,'crimson_walnut'),(3,9,10,5,12,14,'brass'),(11,9,10,13,12,14,'brass'),(10,1,11,14,10,14,'crimson_silk')])
put('camp_worktable',desk('oak','camp_canvas'))
put('seance_sideboard',desk('darkwood','darkwood')+[(0,2,8,16,12,16,'darkwood'),(2,3,7,7,10,8,'oak'),(9,3,7,14,10,8,'oak')])
put('tea_service',[(1,0,2,15,1,14,'brass'),(3,1,6,7,4,10,'enamel'),(8,1,4,13,7,9,'blue_enamel'),(7,4,3,9,6,7,'blue_enamel')])
put('parlour_music_box',[(2,0,3,14,5,13,'darkwood'),(3,5,4,13,6,12,'oak')],[(2,0,3,14,5,13,'darkwood'),(3,5,12,13,13,13,'oak'),(4,3,6,12,5,10,'brass'),(6,5,6,10,6,10,'iron')])
cabinet('watchroom_cupboard','whitewood','enamel')
put('kitchen_worktable',desk('oak','enamel'))
# Cabin furniture: cut planks and log rails, made for this room rather than diner formica.
wood('cabin_planks','#795333','#4d3826','#a17449')
wood('cabin_bark','#59432f','#322d24','#7a5d3c',True)
d=tile('log_end','#b49460');d.rectangle((1,1,14,14),outline='#5b432e');d.rectangle((3,3,12,12),outline='#927046');d.rectangle((6,6,9,9),outline='#725137')
d=tile('pot_clay','#79543c');d.line((1,2,14,2),fill='#ae7c52');d.line((2,14,13,14),fill='#4e3d30')
d=tile('fern_leaf','#4c6240');d.line((2,14,13,1),fill='#768554')
for x,y in ((4,11),(7,8),(10,5)):d.line((x-3,y-2,x+2,y+2),fill='#303f30')
put('cabin_table',[(0,13,0,16,16,16,'cabin_planks')]+[(x,0,z,x+3,13,z+3,'cabin_bark') for x in (1,12) for z in (1,12)]+[(2,4,7,14,6,9,'cabin_bark')])
seat=[(1,6,2,15,9,14,'cabin_planks')]+[(x,0,z,x+3,6,z+3,'cabin_bark') for x in (1,12) for z in (2,11)]
put('cabin_stool',seat)
# 0.4.839: a workbench several cells long stands on the legs of its ends or corners. Each cell had had four of its own.
top_=[(0,14,0,16,16,16,'bench')];mat_=[(0,14,0,16,15.8,16,'bench'),(1.5,15.8,1.5,14.5,16,14.5,'cutting_mat')]
put('bench_end',top_+[(1,0,1,3,14,3,'bench'),(13,0,1,15,14,3,'bench'),(3,11,1,13,14,2,'bench'),(1,11,3,2,14,16,'bench'),(14,11,3,15,14,16,'bench')])
put('bench_middle',mat_+[(1,11,0,2,14,16,'bench'),(14,11,0,15,14,16,'bench')])
put('bench_corner',top_+[(1,0,1,3,14,3,'bench'),(3,11,1,16,14,2,'bench'),(1,11,3,2,14,16,'bench')])
put('bench_edge',mat_+[(0,11,1,16,14,2,'bench')])
# 0.4.839: where two runs of open trapdoors stand along two walls for a wainscot, the corner between them: a panel on either wall, in the game's own picture.
put('panel_corner',[(0,0,13,16,16,16,'minecraft:dark_oak_trapdoor'),(13,0,0,16,16,13,'minecraft:dark_oak_trapdoor')])
put('cabin_chair',seat+[(1,9,12,4,16,15,'cabin_bark'),(12,9,12,15,16,15,'cabin_bark'),(4,11,13,12,15,15,'cabin_planks')])
put('cabin_fern',[(4,0,4,12,6,12,'pot_clay'),(3,5,3,13,7,13,'pot_clay'),(5,7,5,11,7.5,11,'ink'),(7,7.5,7,8,14,8,'fern_leaf'),(3,10,7,12,11,8,'fern_leaf'),(6,12,4,7,13,12,'fern_leaf'),(9,8,5,10,12,6,'fern_leaf')])
# One continuous two-cell steel bin, with a cavity and separate ribbed rubber lids.
d=tile('bin_steel','#576345');d.line((0,0,15,0),fill='#86916b');d.line((0,15,15,15),fill='#303b30')
for x in (3,8,13):d.line((x,2,x,13),fill='#3e4e38');d.line((x+1,3,x+1,12),fill='#657353')
for x,y in ((1,12),(11,3),(7,14),(14,9)):d.point((x,y),fill='#98704a');d.point((x,y-1),fill='#b49263')
d=tile('bin_lid','#30382f')
for x in (2,6,10,14):d.line((x,1,x,14),fill='#4d5847');d.line((x+1,2,x+1,14),fill='#232c27')
d.line((1,1,14,1),fill='#68705c')
for name,left in [('dumpster_left',True),('dumpster_right',False)]:
 base=[(1,2,1,16 if left else 15,3,15,'bin_steel'),(0 if left else 1,3,1,16,13,3,'bin_steel'),(0 if left else 1,3,13,16,13,15,'bin_steel'),
       (0 if left else 14,3,3,2 if left else 16,13,13,'bin_steel'),(2,0,3,5,2,6,'iron'),(2,0,10,5,2,13,'iron'),(11,0,3,14,2,6,'iron'),(11,0,10,14,2,13,'iron'),
       (0,12,0,16,13,3,'bin_steel'),(0,12,13,16,14,16,'bin_steel')]
 closed=base+[(0,14,0,16,16,16,'bin_lid'),(5,13,0,11,14,1,'iron')]
 opened=base+[(0,3,14,16,16,16,'bin_lid'),(5,7,13,11,8,14,'iron'),(3,3,5,10,6,11,'paper'),(10,3,4,14,5,8,'camp_canvas')]
 put(name,closed,opened)
ACTIVE=[n for n,(parts,a) in M.items() if a is not None]
# North-facing solids. One source drives native JSON models and the game's actual collision.
geo=['package io.github.knaitoe.theoldesthouse.labyrinth;','/** Generated by tools/draw_vignette_interiors.py; mesh and collision share cuboids. */','final class VignetteInteriorGeometry {',' static double[][] boxes(VignetteInteriorBlock.Kind kind,boolean active){return switch(kind){']
variants={}
for name,(normal,active) in M.items():
 for state,parts in [(False,normal),(True,active if active is not None else normal)]:
  modelname=name+('_active' if state and active is not None else '')
  elements=[]
  for x0,y0,z0,x1,y1,z1,mat in parts:
   assert 0<=x0<x1<=16 and 0<=y0<y1<=16 and 0<=z0<z1<=16,(name,mat)
   game=mat.startswith('minecraft:')
   uvs={'north':[16-x1,16-y1,16-x0,16-y0],'south':[x0,16-y1,x1,16-y0],'east':[16-z1,16-y1,16-z0,16-y0],'west':[z0,16-y1,z1,16-y0],'up':[x0,z0,x1,z1],'down':[x0,16-z1,x1,16-z0]}
   # An open trapdoor shows its picture upside down, and its edge is the picture's first three rows.
   if game:uvs={'north':[0,16,16,0],'south':[0,16,16,0],'east':[0,16,16,0],'west':[0,16,16,0],'up':[0,3,16,0],'down':[0,0,16,3]}
   turned={'rotation':90} if game and x1-x0<z1-z0 else {}
   elements.append({'from':[x0,y0,z0],'to':[x1,y1,z1],'faces':{f:{'texture':'#'+mat.split(':')[-1],'uv':uv,**(turned if f in ('up','down') else {}),**({'cullface':f} if name in SURFACES else {})} for f,uv in uvs.items()}})
  mats=sorted({b[6] for b in parts});assert all(m in PAINT or m.startswith('minecraft:') for m in mats)
  at=lambda m:m.replace(':',':block/') if ':' in m else P+m
  obj={'ambientocclusion':True,'textures':{**{m.split(':')[-1]:at(m) for m in mats},'particle':at(mats[0])},'elements':elements}
  OUT[A/f'models/block/interiors/{modelname}.json']=flicker.dumps(obj,separators=(',',':'))+'\n'
  for facing,rot in [('north',0),('east',90),('south',180),('west',270)]:
   obj={'model':'the_oldest_house:block/interiors/'+modelname}
   if rot:obj['y']=rot
   variants[f'active={str(state).lower()},facing={facing},kind={name}']=obj
 if name=='workshop_panes':
  # The row by the facing: south the lowest, west the one over it, north and east the sky; the one lit window far off is the used state of the middle row.
  def look(texture):
   if texture!='workshop_panes':OUT[A/f'models/block/interiors/{texture}.json']=flicker.dumps({'parent':P+'workshop_panes','textures':{'workshop_panes':P+texture,'particle':P+texture}},separators=(',',':'))+'\n'
   return P+texture
  for state in (False,True):
   for facing,r_ in (('south','low'),('west','mid'),('north','high'),('east','high')):
    drawn=[{'model':look('workshop_panes' if shape=='wall' else f'workshop_panes_{r_}_{shape}'),'weight':w} for shape,w in PANES[r_]]
    variants[f'active={str(state).lower()},facing={facing},kind={name}']={'model':look('workshop_panes_mid_house')} if state and r_=='mid' else drawn
 def arr(parts):return 'new double[][]{'+','.join('{'+','.join(str(c) for c in b[:6])+'}' for b in parts)+'}'
 geo.append(f' case {name.upper()} -> '+(f'active?{arr(active)}:{arr(normal)}' if active is not None else arr(normal))+';')
geo+=[' };}','}'];OUT[ROOT/'src/main/java/io/github/knaitoe/theoldesthouse/labyrinth/VignetteInteriorGeometry.java']='\n'.join(geo)+'\n'
OUT[A/'blockstates/vignette_interior.json']=flicker.dumps({'variants':variants},separators=(',',':'))+'\n'
for n,im in PAINT.items():
 b=io.BytesIO();im.save(b,format='PNG');OUT[A/f'textures/block/interiors/{n}.png']=b.getvalue()
block=ROOT/'src/main/java/io/github/knaitoe/theoldesthouse/labyrinth/VignetteInteriorBlock.java'
if block.exists():
 body=block.read_text().split('enum Kind implements StringRepresentable {',1)[1].split(';',1)[0]
 assert set(re.findall(r'\b[A-Z][A-Z_]+\b',body))=={n.upper() for n in M},'Unrendered or stale registry kind'
p=argparse.ArgumentParser();p.add_argument('--check',action='store_true');args=p.parse_args();bad=[]
for path,value in OUT.items():
 data=value.encode() if isinstance(value,str) else value
 if args.check:
  if not path.exists() or path.read_bytes()!=data:bad.append(str(path.relative_to(ROOT)))
 else:path.parent.mkdir(parents=True,exist_ok=True);path.write_bytes(data)
if bad:raise SystemExit('Stale interior assets: '+', '.join(bad))
print(f'{len(PAINT)} pixel tiles; {len(M)} kinds; {len(ACTIVE)} usable fittings; mesh/collision parity checked.')

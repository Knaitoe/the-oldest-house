#!/usr/bin/env python3
"""Import the painted material tiles and author native UV models/audio. No invented texture paths."""
from pathlib import Path
import json, math, random, struct, subprocess, wave
import flicker
R=Path(__file__).resolve().parents[1]
A=R/'src/main/resources/assets/the_oldest_house'
def write(path,data):
 p=A/path;p.parent.mkdir(parents=True,exist_ok=True);p.write_text(flicker.dumps(data,indent=2)+'\n')
def cube(bounds,texture):
 return {'from':bounds[:3],'to':bounds[3:],'faces':{face:{'texture':'#'+texture} for face in ['up','down','north','south','east','west']}}
# sealed_window, archive_paper and the archive key and ribbon sprites belong to generate_playtest_assets.py (0.4.64).
# The institute's paint, in three pictures, belongs to draw_painted_rooms.py (0.4.827).
# The plaster belongs to draw_zampano_naturalized.py, in all its looks (0.4.840).
for name in ['cell_gouges','well_carvings']:
 write(f'blockstates/{name}.json',{'variants':{'':{'model':f'the_oldest_house:block/{name}'}}})
 write(f'models/block/{name}.json',{'parent':'minecraft:block/cube_all','textures':{'all':f'the_oldest_house:block/{name}'}})
from generate_well_model import write_model
write_model(A)
# The projector, the incubator, the mail slot and the shelf of files belong to draw_hotel_props.py (0.4.843).
for name,texture in [('cat_collar','minecraft:item/lead')]:write(f'models/item/{name}.json',{'parent':'minecraft:item/generated','textures':{'layer0':texture}})
write('models/item/walkie_talkie.json',{'parent':'minecraft:block/block','textures':{'case':'minecraft:block/gray_concrete','metal':'minecraft:block/iron_block','particle':'minecraft:block/gray_concrete'},'elements':[cube([4,2,5,12,13,11],'case'),cube([5,13,7,6,20,8],'metal'),cube([5,8,4.6,11,12,5],'metal')],'display':{'gui':{'rotation':[20,35,0],'translation':[0,-2,0],'scale':[.85,.85,.85]},'firstperson_righthand':{'rotation':[0,-45,0],'translation':[1,3,0],'scale':[.5,.5,.5]}}})
# A distinct compressed bitmap provider in the established handwriting system.
from generate_writing_fonts import make as make_font
make_font('pelafina')
rng=random.Random(423);rate=22050
for name,duration in [('monitor',1.2),('shutter',.28),('radio',1.0),('collapse',2.7)]:
 samples=[];low=0
 for i in range(int(rate*duration)):
  t=i/rate;noise=rng.uniform(-1,1);low=.975*low+.025*noise
  if name=='monitor':v=(math.sin(t*2*math.pi*760)+.25*math.sin(t*2*math.pi*1140))*.19*(1 if .12<t% .4<.27 else 0)
  elif name=='shutter':v=noise*.4*math.exp(-t*22)+(noise*.2*math.exp(-(t-.13)*40) if t>.13 else 0)
  elif name=='radio':v=(noise*.12+math.sin(t*2*math.pi*290)*.05)*math.sin(math.pi*t/duration)**2
  else:v=(low*4*.3+math.sin(t*2*math.pi*43)*.11+noise*.06)*math.sin(math.pi*t/duration)**.7
  samples.append(struct.pack('<h',int(max(-.85,min(.85,v))*32767)))
 folder=A/'sounds/novel';folder.mkdir(parents=True,exist_ok=True);wav=folder/(name+'.wav')
 with wave.open(str(wav),'wb') as f:f.setnchannels(1);f.setsampwidth(2);f.setframerate(rate);f.writeframes(b''.join(samples))
 subprocess.run(['ffmpeg','-loglevel','error','-y','-i',str(wav),'-c:a','libvorbis','-q:a','4',str(folder/(name+'.ogg'))],check=True);wav.unlink()
sounds=json.loads((A/'sounds.json').read_text())
for name,subtitle in [('monitor','The monitor calls'),('shutter','A shutter closes'),('radio','Radio static'),('collapse','The House breaks')]:
 sounds['novel.'+name]={'sounds':[{'name':'the_oldest_house:novel/'+name,'stream':False}],'subtitle':'subtitles.the_oldest_house.novel.'+name}
write('sounds.json',sounds)
lang=json.loads((A/'lang/en_us.json').read_text())
for name,label in [('cat_collar','A Cat\'s Collar'),('well_ribbon','A Ribbon from the Well'),('archive_key','The Key from the Mat'),('walkie_talkie','Tom\'s Walkie-talkie')]:lang['item.the_oldest_house.'+name]=label
for name,label in [('vulture','Vulture'),('novel_actor','A Familiar Figure')]:lang['entity.the_oldest_house.'+name]=label
for name,subtitle in [('monitor','The monitor calls'),('shutter','A shutter closes'),('radio','Radio static'),('collapse','The House breaks')]:lang['subtitles.the_oldest_house.novel.'+name]=subtitle
write('lang/en_us.json',lang)
print('Novel UV models, handwriting provider and four original mono cues ready.')

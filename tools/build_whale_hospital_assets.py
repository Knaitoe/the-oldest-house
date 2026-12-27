#!/usr/bin/env python3
"""What is left here of the hospital's shapes that follow the game's own: the panes of ribbed glass, the pigeonholes' sides, and the states of the stairs and the
slab.

0.4.843: the ward's materials, its walls and floors, its furniture, the notebook, the filing cabinet and the doors were cut from one painting at 32 pixels
to a block, and this tool wrote them. They are drawn at the game's own scale now, by tools/draw_institute_ward.py, and so are the rail, the stairs and the
slab themselves; what is left here is made of those materials.
"""
from pathlib import Path
import json
import flicker

ROOT = Path(__file__).resolve().parents[1]
A = ROOT / 'src/main/resources/assets/the_oldest_house'


def write(path, data):
    p = A / path
    p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text(flicker.dumps(data, indent=2) + '\n')


def native_shapes():
    # Native stair rotations and hinges come from the existing vanilla-shaped staircase mapping.
    data=json.loads((A/'blockstates/staircase_stairs.json').read_text())
    for key,entry in list(data['variants'].items()):
        if isinstance(entry,list):
            # 0.4.657: the staircase's stairs pick among its flags; the ward's have one, turned as the first is.
            entry={k:v for k,v in entry[0].items() if k!='weight'};data['variants'][key]=entry
        suffix=entry['model'].split('/')[-1]
        entry['model']='the_oldest_house:block/ward_'+('inner_stairs' if 'inner' in suffix else 'outer_stairs' if 'outer' in suffix else 'stairs')
    write('blockstates/institute_stairs.json',data)
    write('blockstates/institute_slab.json',{'variants':{f'type={k}':{'model':'the_oldest_house:block/ward_'+v} for k,v in [('bottom','slab'),('top','slab_top'),('double','slab_double')]}})
    for part in ['post','side','side_alt','noside','noside_alt']:
        write('models/block/ward_glass_'+part+'.json',{'parent':'minecraft:block/template_glass_pane_'+part,'textures':{'pane':'the_oldest_house:block/ward/glass','edge':'the_oldest_house:block/ward/enamel'}})
    # The familiar native connected-pane geometry, with hospital ribbed glass.
    pane={'multipart':[{'apply':{'model':'the_oldest_house:block/ward_glass_post'}}]}
    for f,y in [('north',0),('east',90),('south',180),('west',270)]:
        for connected in [True,False]:
            pane['multipart'].append({'when':{f:str(connected).lower()},'apply':{'model':'the_oldest_house:block/ward_glass_'+('side' if connected else 'noside'),**({'y':y} if y else {})}})
    write('blockstates/institute_glass.json',pane)
    # Cubby fronts and all approved original PNGs remain exact; exposed sides become painted cabinetry.
    for n in range(1,13):
        p=A/f'models/block/pigeonhole_{n}.json'
        model=json.loads(p.read_text());model['textures']['side']='the_oldest_house:block/ward/cabinet';model['textures']['top']='the_oldest_house:block/ward/laminate';write(f'models/block/pigeonhole_{n}.json',model)


if __name__ == '__main__':
    native_shapes()
    path=A/'lang/en_us.json';lang=json.loads(path.read_text())
    lang.update({f'block.the_oldest_house.institute_{k}':v for k,v in {'fixture':'Ward fitting','cabinet':'Ward cabinet','notebook':'Bedside notebook','rail':'Enamel ward rail','stairs':'Institute stairs','slab':'Institute shelf','glass':'Ribbed hospital glass','door':'Painted ward door','locked_door':'Locked ward door'}.items()})
    path.write_text(flicker.dumps(lang,indent=2,ensure_ascii=False)+'\n')
    tag=ROOT/'src/main/resources/data/minecraft/tags/block/fences.json';tag.parent.mkdir(parents=True,exist_ok=True)
    old=json.loads(tag.read_text()) if tag.exists() else {'replace':False,'values':[]}
    if 'the_oldest_house:institute_rail' not in old['values']:old['values'].append('the_oldest_house:institute_rail')
    tag.write_text(flicker.dumps(old,indent=2)+'\n')
    print('Wrote the ribbed glass of the ward, the sides of the pigeonholes and the states of the stairs and the slab.')

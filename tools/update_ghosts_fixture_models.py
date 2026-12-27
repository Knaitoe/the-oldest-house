#!/usr/bin/env python3
"""The camcorder's faces, cut from the original painted atlases, and the states of the crew's camera case. No picture is written.

Until 0.4.841 this refitted every model of the block ghosts_set to the atlases as well; tools/draw_ghosts_set.py draws those now, and
tools/draw_barrett_home.py the open and the closed case."""
from pathlib import Path
import json
import flicker

ROOT=Path(__file__).resolve().parents[1]
A=ROOT/'src/main/resources/assets/the_oldest_house'
MATERIALS=['wallpaper','floor','ceiling','tile','panel','wood','formica','metal','cream','cardboard','denim','red','green','cloth','white','plaster']
EQUIPMENT=['hat','controls','label','vines','book_red','book_blue','paper','enamel']

def atlas_uv(index,columns,rows):
    x=index%columns*16/columns;y=index//columns*16/rows
    return [x,y,x+16/columns,y+16/rows]

def fit(model):
    for key,value in list(model.get('textures',{}).items()):
        name=value.rsplit('/',1)[-1]
        if name in MATERIALS:sheet='materials_atlas';uv=atlas_uv(MATERIALS.index(name),4,4)
        elif name in EQUIPMENT:sheet='equipment_atlas';uv=atlas_uv(EQUIPMENT.index(name),4,2)
        else:continue
        model['textures'][key]='the_oldest_house:block/ghosts/'+sheet
        for element in model.get('elements',[]):
            for face in element['faces'].values():
                if face['texture']=='#'+key:face['uv']=uv
    return model

def main():
    for name in ['materials_atlas','equipment_atlas']:
        if not (A/f'textures/block/ghosts/{name}.png').is_file():raise FileNotFoundError(name)
    # Native case contents and lid state are independent of private filming days.
    (A/'blockstates/ghosts_case.json').write_text(flicker.dumps({'variants':{f'facing={face},open={str(opened).lower()}':{'model':'the_oldest_house:block/ghosts_case_'+('open' if opened else 'closed'),'y':angle} for face,angle in [('north',0),('east',90),('south',180),('west',270)] for opened in [False,True]}},indent=2)+'\n')
    item=A/'models/item/camcorder.json';obj=json.loads(item.read_text());item.write_text(flicker.dumps(fit(obj),indent=2)+'\n')

if __name__=='__main__':main()

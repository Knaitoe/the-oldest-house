"""Package the original painted material atlas into game UVs and native meshes.

0.4.827: everything this sheet put on a model is drawn as pixel art by tools/draw_story_details.py now. Run again, this would put the
painted squares back, so it no longer runs; it stays as the record of how they were cut.
"""
from pathlib import Path
import json, re, shutil, sys
import flicker
from PIL import Image

ROOT=Path(__file__).resolve().parents[1]
ASSET=ROOT/'src/main/resources/assets/the_oldest_house'
NAMES=['fan_wallpaper','fan_oak','fan_enamel','fan_diagram','tools','cushion','curtain','leather',
       'hide','skull','hunter_canvas','birch_bark','fern','family_board','recorder','child_fabric']
PROPS={
 'tool_tray': [('tools',[1,0,2,15,2,14])],
 'repair_diagram':[('fan_diagram',[1,1,15.7,15,15,16])],
 'fan_wallpaper':[('fan_wallpaper',[0,0,15.8,16,16,16])],
 'curtain':[('curtain',[0,0,15,16,16,16])],
 'cushion':[('cushion',[3,-8,3,13,-5,10])],
 'carcass':[('hide',[1,0,1,15,5,15]),('hunter_canvas',[3,5,4,13,7,12])],
 'elk_skull':[('skull',[3,0,3,13,5,13]),('hide',[1,4,2,4,7,5]),('hide',[12,4,2,15,7,5])],
 'low_branch':[('fern',[0,8,0,16,16,16])],
 'family_board':[('family_board',[0,0,15,16,16,16])],
 'recorder':[('recorder',[2,0,3,14,3,12])],
 'child_fabric':[('child_fabric',[0,0,15.8,16,16,16])],
}
def run(sheet):
    im=Image.open(sheet).convert('RGBA'); tiles={}
    for i,name in enumerate(NAMES):
        x,y=i%4,i//4
        tile=im.crop((round(im.width*x/4),round(im.height*y/4),round(im.width*(x+1)/4),round(im.height*(y+1)/4))).resize((64,64),Image.Resampling.NEAREST)
        tile.save(ASSET/f'textures/block/hunt_{name}.png',optimize=True);tiles[name]=tile
    # Keep the existing image tiles and any separately packed manuscript models unchanged.
    source=(ROOT/'src/main/java/io/github/knaitoe/theoldesthouse/house/VignetteDetailBlock.java').read_text()
    if 'TOOL_TRAY' not in source:source=source.replace('CHILD_WALL;','CHILD_WALL, '+', '.join(k.upper() for k in PROPS)+';')
    for name in PROPS:source=re.sub(r'^\s*case '+name.upper()+r' ->[^\n]+\n','',source,flags=re.M)
    entries=[]
    for name,cubes in PROPS.items():
        textures={m:'the_oldest_house:block/hunt_'+m for m,_ in cubes}
        elements=[{'from':b[:3],'to':b[3:],'faces':{f:{'uv':[0,0,16,16],'texture':'#'+m} for f in ['north','south','east','west','up','down']}} for m,b in cubes]
        model={'ambientocclusion':True,'textures':dict(textures,particle=next(iter(textures.values()))),'elements':elements}
        (ASSET/f'models/block/hunt_{name}.json').write_text(flicker.dumps(model,indent=2)+'\n')
        if name=='carcass':
            for stage in range(4):(ASSET/f'models/block/literary_elk_hide_{stage}.json').write_text(flicker.dumps(model,indent=2)+'\n')
        entries.append('            case '+name.upper()+' -> new double[][]{'+','.join('{'+','.join(str(v) for v in b)+'}' for _,b in cubes)+'};')
    source=source.replace('        };VoxelShape shape=', '\n'.join(entries)+'\n        };VoxelShape shape=')
    (ROOT/'src/main/java/io/github/knaitoe/theoldesthouse/house/VignetteDetailBlock.java').write_text(source)
    p=ASSET/'blockstates/vignette_detail.json';states=json.loads(p.read_text())
    for name in PROPS:
        for face,turn in [('north',0),('east',90),('south',180),('west',270)]:
            states['variants'][f'facing={face},kind={name}']={'model':'the_oldest_house:block/hunt_'+name,'y':turn}
    p.write_text(flicker.dumps(states,indent=2)+'\n')
    # 0.4.452: the reading desk is no longer put on this sheet's oak. It has three sixteen-pixel pictures of its own, and
    # tools/draw_reading_desk.py writes its model.
    art=ROOT/'art/hunt_review_0455';art.mkdir(parents=True,exist_ok=True);shutil.copy2(sheet,art/'material-atlas.png')
    print(f'Packed {len(NAMES)} original painted materials and {len(PROPS)} distinct native prop meshes.')
if __name__=='__main__':sys.exit('Superseded in 0.4.827 by tools/draw_story_details.py.')

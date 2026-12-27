"""Small, deliberately drawn native-pixel cabin journal, and the grasshopper jar as it is held in the hand.

Only the cabin's spare ledger stage is replaced. Original item IDs and BEs stay. The jar that stands in a room is drawn by
tools/draw_literary_props.py (0.4.843).
0.4.846: the jar in the hand is that same jar, grass and grasshoppers and all; it had been an empty one of its own, its glass and lid twice as fine as a block. The
journal's faces each show a piece of their picture as large as they are; every one, down to the covers' thin edges, had shown the whole of it.
"""
from pathlib import Path
from PIL import Image, ImageDraw
import argparse, io, json
import flicker

ROOT=Path(__file__).resolve().parents[1]
A=ROOT/'src/main/resources/assets/the_oldest_house'
PREFIX='the_oldest_house:block/cabin/'

def cuboid(a,b,mat,top,side):
    """A box: its top and bottom show their own share of the picture, its sides a strip of it as high as they are, from the row `side` down."""
    w,h,d=(round(b[i]-a[i],4) for i in range(3));along=[a[0],side,b[0],round(side+h,4)];across=[a[2],side,b[2],round(side+h,4)];lies=[a[0],a[2],b[0],b[2]]
    uv={'north':along,'south':along,'east':across,'west':across,'up':lies,'down':lies}
    return {'from':a,'to':b,'faces':{f:{'texture':'#'+(top if f in ('up','down') else mat),'uv':uv[f]} for f in uv}}

def journal_model():
    return {'ambientocclusion':True,'textures':{'cover':PREFIX+'journal_cover','pages':PREFIX+'journal_pages','spine':PREFIX+'journal_spine','particle':PREFIX+'journal_cover'},'elements':[
        cuboid([2,0,2],[14,.6,14],'spine','cover',0),cuboid([2.8,.6,2.5],[13.5,2.5,13.5],'pages','pages',4),
        cuboid([2,2.5,2],[14,3.1,14],'spine','cover',1),cuboid([2,.6,2],[2.8,2.5,14],'spine','spine',4)]}

def outputs():
    out={};images={}
    # The cover, twelve pixels a side as the journal is, in the middle of its sheet: a dark back, a ruled border, a label with two lines on it.
    im=Image.new('RGBA',(16,16),'#665040');d=ImageDraw.Draw(im)
    d.rectangle((4,3,12,12),outline='#7f6550');d.rectangle((2,2,2,13),fill='#352f29');d.rectangle((3,2,3,13),fill='#54412f')
    d.rectangle((6,5,10,8),fill='#b3ac8e');d.line((7,6,9,6),fill='#5c5a49');d.line((7,7,8,7),fill='#8d8870');d.point((12,12),fill='#a08462')
    images['journal_cover']=im
    im=Image.new('RGBA',(16,16),'#cfc3a1');d=ImageDraw.Draw(im)
    for y in (2,5,9,12):d.line((0,y,15,y),fill='#a99e83')
    images['journal_pages']=im
    im=Image.new('RGBA',(16,16),'#4d3d32');d=ImageDraw.Draw(im)
    d.line((0,1,15,1),fill='#5b493b');d.rectangle((4,4,5,5),fill='#80644b');d.rectangle((10,4,11,5),fill='#80644b')
    images['journal_spine']=im
    im=Image.new('RGBA',(8,8),(0,0,0,0));d=ImageDraw.Draw(im);d.rectangle((2,2,5,5),fill=(151,185,72,48));d.rectangle((3,3,4,4),fill=(238,246,151,255));images['firefly']=im
    for name,im in images.items():
        data=io.BytesIO();im.save(data,format='PNG');out[A/f'textures/block/cabin/{name}.png']=data.getvalue()
    out[A/'models/block/literary_ledger_3.json']=journal_model()
    out[A/'models/item/grasshopper_jar.json']={'parent':'the_oldest_house:block/literary_jar_0','render_type':'minecraft:cutout','display':{'gui':{'rotation':[20,35,0],'scale':[.9,.9,.9]},'ground':{'translation':[0,2,0],'scale':[.6,.6,.6]}}}
    return {p:(flicker.dumps(v,indent=2)+'\n').encode() if isinstance(v,dict) else v for p,v in out.items()}

if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('--check',action='store_true');args=p.parse_args();bad=[]
    for path,data in outputs().items():
        if args.check:
            if not path.exists() or path.read_bytes()!=data:bad.append(str(path.relative_to(ROOT)))
        else:path.parent.mkdir(parents=True,exist_ok=True);path.write_bytes(data)
    if bad:raise SystemExit('Outdated cabin assets: '+', '.join(bad))
    print('Cabin-only journal, the jar in the hand and four native-pixel materials checked.')

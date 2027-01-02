#!/usr/bin/env python3
"""Reproducible 16-pixel environment art and collision-matched models for the 0.4.80 gray hazards.

Only hazard_* assets and the new quiet-walker atlas are written. Existing cast and room art is never touched.
"""
from pathlib import Path
import hashlib
import json
import flicker
import random
from PIL import Image, ImageDraw
from looks import tint

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / 'src/main/resources/assets/the_oldest_house'
KINDS = 'locker_wall frosted_crate compressor heat_lamp hook ship_plate rail sculk_boards maze_panel mirror_glass net parlour_wall narrow_arch skirt_gap number_four sconce cistern_tile pit_stone pressure_panel drift_tile parlor_ceiling parlor_floor'.split()
PALETTES = [(147,167,168),(133,117,94),(71,82,84),(99,88,60),(150,158,156),(72,99,104),(126,140,138),(50,45,40),(105,110,99),(161,186,188),(106,105,76),(178,161,126),(133,107,76),(117,91,64),(199,192,155),(89,72,49),(103,133,127),(59,67,69),(99,102,100),(98,108,114),(203,195,176),(108,79,52)]

def write_json(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(flicker.dumps(obj, indent=2) + '\n')

def texture(kind, palette, dark=False):
    rng = random.Random('hazard_' + kind + ('_off' if dark else ''))
    image = Image.new('RGBA', (16,16))
    for y in range(16):
        for x in range(16):
            n = rng.choice((-9,-6,-3,0,0,2,5,8))
            image.putpixel((x,y), tuple(max(0,min(255,c+n)) for c in palette)+(255,))
    d=ImageDraw.Draw(image)
    steel=(60,75,77,255); edge=(41,51,51,255); warm=(250,172,72,255)
    if kind=='compressor':
        d.rectangle((1,1,14,14),outline=edge);d.rectangle((3,3,12,11),fill=(36,47,49))
        for y in (4,6,8,10):d.line((4,y,11,y),fill=(126,143,140))
        d.rectangle((3,13,8,13),fill=(155,159,138));d.point((12,13),fill=(209,98,65))
    elif kind in ('heat_lamp','sconce'):
        d.rectangle((1,1,14,14),fill=edge);d.rectangle((3,3,12,12),fill=(68,66,56) if dark else warm)
        for x in (4,7,10):d.line((x,2,x,13),fill=steel)
        if not dark:d.line((5,4,5,11),fill=(255,218,138));d.line((8,4,8,11),fill=(255,218,138))
        for x,y in ((1,1),(14,1),(1,14),(14,14)):d.point((x,y),fill=(171,173,153))
    elif kind in ('ship_plate','rail'):
        d.rectangle((0,0,15,15),outline=steel);d.line((0,14,15,14),fill=edge)
        for x,y in ((2,2),(13,2),(2,13),(13,13)):d.rectangle((x,y,x+1,y+1),fill=(142,159,151));d.point((x+1,y+1),fill=edge)
        if kind=='ship_plate':d.line((4,7,11,7),fill=(51,77,83));d.line((3,8,10,8),fill=(116,132,124));d.point((1,11),fill=(132,82,55));d.point((2,10),fill=(132,82,55))
    elif kind=='maze_panel':
        d.rectangle((0,0,15,15),outline=(47,54,49));d.line((3,0,3,15),fill=(128,132,116));d.line((12,0,12,15),fill=(76,82,75))
        for y in (2,13):d.rectangle((1,y,2,y+1),fill=(166,163,133));d.rectangle((13,y,14,y+1),fill=(166,163,133))
        d.line((8,4,7,8),fill=(88,96,86));d.point((8,9),fill=(88,96,86))
    elif kind=='mirror_glass':
        for y in range(16):
            for x in range(16):image.putpixel((x,y),(158+x*2,188+y,193+y,64 if 0<x<15 and 0<y<15 else 180))
        d=ImageDraw.Draw(image);d.line((1,14,14,1),fill=(227,239,231,95));d.line((2,14,14,2),fill=(222,238,232,55));d.rectangle((0,0,15,15),outline=(66,86,86,190))
    elif kind=='net':
        image=Image.new('RGBA',(16,16));d=ImageDraw.Draw(image)
        for n in (0,4,8,12,15):d.line((n,0,n,15),fill=(152,142,97,255));d.line((0,n,15,n),fill=(107,105,67,255))
        for x in (0,4,8,12):
            for y in (0,4,8,12):d.rectangle((x,y,x+1,y+1),fill=(190,168,118,255))
    elif kind=='number_four':
        d.rectangle((0,0,15,15),fill=(58,59,53));d.rectangle((1,1,14,14),fill=(207,197,157));d.rectangle((2,2,13,13),outline=(136,128,92))
        glyph=['101','101','111','001','001']
        for y,row in enumerate(glyph):
            for x,bit in enumerate(row):
                if bit=='1':d.rectangle((5+x*2,3+y*2,6+x*2,4+y*2),fill=(34,35,32))
        for x,y in ((1,1),(14,1),(1,14),(14,14)):d.point((x,y),fill=(245,233,181))
    elif kind=='cistern_tile':
        for n in (0,8,15):d.line((0,n,15,n),fill=(56,82,80));d.line((n,0,n,15),fill=(56,82,80))
        d.line((1,1,6,1),fill=(174,193,176));d.line((9,9,14,9),fill=(174,193,176));d.point((3,14),fill=(75,105,91))
    elif kind=='pit_stone':
        for y in (0,8,15):d.line((0,y,15,y),fill=(24,31,34))
        d.line((7,0,7,7),fill=(24,31,34));d.line((3,8,3,15),fill=(24,31,34));d.line((12,8,12,15),fill=(24,31,34))
        d.line((8,1,14,1),fill=(90,99,97));d.line((4,9,10,9),fill=(90,99,97))
    elif kind=='pressure_panel':
        d.rectangle((0,0,15,15),outline=(42,46,44));d.rectangle((2,2,13,13),outline=(140,143,130))
        for x in (4,7,10):d.line((x,4,x,11),fill=(52,61,57))
        d.point((2,2),fill=(195,166,99));d.point((13,13),fill=(195,166,99))
    elif kind=='drift_tile':
        for n in range(16):
            if n%4==0:d.line((0,n,15,n),fill=(59,79,85));d.line((n,0,n,15),fill=(59,79,85))
        d.rectangle((6,6,9,9),outline=(153,169,161));d.point((7,5),fill=(189,190,151))
    return image

# 0.4.840 (docs/TILES_0_4_840.md): what these halls are lined and floored with. One latch had stood on every plate of the cold store, four stars of frost on
# every side of every crate, three glints in every board of the quiet hall, and the parlors' wall had been drawn whole, paper, rail and paneling, into one
# block, which made stripes of it, on the ceiling too. Each has looks now, chosen by the spot, the plain one the most often.
RIME=(222,236,234)

def grain(seed,palette,spread):
    rng=random.Random('hazard_'+seed);image=Image.new('RGBA',(16,16))
    for y in range(16):
        for x in range(16):
            n=rng.choice(spread);image.putpixel((x,y),tuple(max(0,min(255,c+n)) for c in palette)+(255,))
    return image

def locker_wall(look,palette):
    """A cold room's plate, and rime that has crept out of a joint: thinner toward its ends, so that it stops before the next plate."""
    im=grain(f'locker_{look}',palette,(-4,-3,-1,0,0,0,1,2,4));seam=(60,75,77)
    for n in range(16):tint(im,0,n,seam,1);tint(im,n,15,seam,1)
    for n in range(1,16):tint(im,n,0,(196,212,210),.55)
    for n in range(15):tint(im,1,n,(190,206,204),.35);tint(im,15,n,(104,122,124),.45)
    for x,y in ((3,2),(13,2),(3,12),(13,12)):tint(im,x,y,(188,201,198),1);tint(im,x+1 if x<8 else x,y+1,(104,121,123),1)
    # Out of a corner, along both joints, and gone before it reaches the next; for each look the corner (right, low), how far along and how far up.
    rng=random.Random(f'hazard_rime_plate_{look}')
    for right,below,along,up in {1:((0,1,9,6),),2:((1,0,7,8),),3:((1,1,6,4),(0,0,4,3))}.get(look,()):
        for y in range(up):
            for x in range(along):
                near=1-x/along-y/up+rng.uniform(-.16,.16)
                if near>0:tint(im,14-x if right else 2+x-1,14-y if below else 1+y,RIME,.24+.62*min(1,near))
    if look==4:  # a run of meltwater, frozen on its way down
        for y in range(1,12):tint(im,10 if y<6 else 9,y,(184,199,197),.5 if y<8 else .28)
    return im

def frosted_crate(look,palette,top=False):
    """Boards in a frame of battens, rimed over from above."""
    im=grain(f'crate_{look}_{top}',palette,(-6,-4,-2,0,0,1,3,5));dark=(84,72,57);batten=(116,101,80)
    if top:
        for y in (5,10):
            for x in range(16):tint(im,x,y,dark,.75)
        rng=random.Random(f'hazard_rime_top_{look}')
        for y in range(16):
            for x in range(16):tint(im,x,y,RIME,(max(.38,.86-.05*min(x,y,15-x,15-y)) if y not in (5,10) else .55)*rng.uniform(.82,1))
        return im
    rng=random.Random(f'hazard_wood_{look}')
    for y in (5,10):
        for x in range(3,13):tint(im,x,y,dark,.85)
    for _ in range(7):
        x=rng.randrange(3,10);y=rng.choice((3,4,7,8,12))
        for k in range(rng.randrange(2,4)):tint(im,x+k,y,dark,.22)
    for y in range(16):
        for x in range(16):
            if y<2 or y>13 or x<3 or x>12:n=rng.choice((-4,-2,0,0,2,3))+(6 if y<2 or y>13 else 0);tint(im,x,y,tuple(c+n for c in batten),1)
    for y in range(2,14):tint(im,3,y,dark,.55);tint(im,12,y,dark,.35)
    for x in range(3,13):tint(im,x,2,dark,.55)
    for n in range(16):tint(im,n,15,dark,.6);tint(im,0,n,dark,.35);tint(im,15,n,dark,.35)
    for x,y in ((1,1),(14,1),(1,14),(14,14)):tint(im,x,y,(66,62,56),1)
    rng=random.Random(f'hazard_rime_{look}')
    for x,h in enumerate(((3,4,4,3,2,2,1,1,2,2,3,2,1,2,3,3),(2,2,3,3,4,5,4,3,2,1,1,1,2,2,2,1),(1,2,2,1,1,1,2,3,3,2,2,3,4,4,5,4))[look]):
        for k in range(h):tint(im,x,k,RIME,(.95,.85,.68,.5,.32)[k]*rng.uniform(.86,1))
    for x in ((4,5,9,10),(6,7,8),(4,8,9,10,11))[look]:tint(im,x,6,RIME,.55)
    for x in ((7,8,11),(4,5,10),(5,6))[look]:tint(im,x,11,RIME,.5)
    for x,h in enumerate(((1,2,1,0,0,0,0,0,0,0,0,0,0,1,1,1),(0,1,0,0,0,0,0,0,0,0,0,1,1,2,2,1),(2,1,1,1,0,0,0,0,0,0,0,0,0,0,1,0))[look]):
        for k in range(h):tint(im,x,15-k,RIME,.6-.2*k)
    return im

def hook(look,palette):
    """Drawn at its own size, as the rail is: bare steel, bright down one edge."""
    im=grain('hook',palette,(-3,-2,0,0,1,2))
    for y in range(16):tint(im,7,y,(196,204,200),.5);tint(im,8,y,(104,114,114),.35)
    return im

def sculk_boards(look,palette):
    """Dark boards with something here and there in their joints; the last two lie over what listens (stage 1), where it has come up through every one."""
    im=grain(f'sculk_{look}',palette,(-4,-2,-1,0,0,1,2,4));deep=(13,62,68);mid=(20,104,104);light=(84,190,176)
    for x in (0,5,10):
        for y in range(16):tint(im,x,y,(14,20,22),1);tint(im,x+1,y,(88,72,55),.6)
    for y in range(16):tint(im,15,y,(88,72,55),.28)
    for x in (3,8,13):tint(im,x,1,(18,18,17),.7)
    rng=random.Random(f'hazard_grain_{look}')
    for _ in range(4):
        x=rng.choice((3,4,8,9,13,14));y=rng.randrange(2,11)
        for k in range(rng.randrange(2,5)):tint(im,x,y+k,(30,28,26),.45)
    for grown,tips in {1:((((5,4),(5,5),(6,5),(5,6),(6,6),(5,7)),((5,5),(6,6))),),2:((((10,9),(10,10),(9,10),(10,11),(11,11),(10,12),(11,12)),((10,10),(11,11))),(((0,2),(1,2),(0,3)),((0,2),))),
            3:((((0,11),(0,12),(1,12),(0,13),(1,13)),((1,12),)),(((5,1),(5,2),(4,2)),((5,2),)))}.get(look,()):
        for x,y in grown:tint(im,x,y,deep,.85)
        for x,y in tips:tint(im,x,y,light if (x+y)%3 else mid,1)
    if look>3:
        rng=random.Random(f'hazard_grown_{look}')
        for x in (0,5,10):
            at=rng.randrange(0,5)
            while at<16:
                run=rng.randrange(3,7)
                for y in range(at,min(16,at+run)):
                    tint(im,x,y,deep,1)
                    if rng.random()<.6:tint(im,x+1,y,deep,.9)
                    if x and rng.random()<.45:tint(im,x-1,y,deep,.85)
                    if rng.random()<.2:tint(im,x+2,y,deep,.7)
                tint(im,x+rng.choice((0,0,1)),min(15,at+rng.randrange(0,run)),light if rng.random()<.5 else mid,1)
                at+=run+rng.randrange(2,6)
    return im

def parlour_wall(look,palette):
    """The parlors' paper: a sprig between faint stripes. The second has come up at its seam, the third was browned by somebody's lamp."""
    im=grain(f'parlor_paper_{look}',palette,(-3,-2,-1,0,0,0,1,2,3));leaf=(118,121,84);bud=(150,82,66);stem=(136,132,94)
    for x in (0,8):
        for y in range(16):tint(im,x,y,(156,137,101),.42);tint(im,x+1,y,(197,182,149),.3)
    for x,y in ((5,3),(13,11)):
        tint(im,x,y,bud,1);tint(im,x,y-1,bud,.65)
        for k in (1,2,3):tint(im,x,y+k,stem,.85)
        for dx,dy in ((-1,1),(1,2),(-1,3)):tint(im,x+dx,y+dy,leaf,.85)
        tint(im,x+2,y+1,leaf,.45);tint(im,x-2,y+2,leaf,.45)
    if look==1:
        for y in range(5,13):tint(im,8,y,(110,94,68),.6);tint(im,9,y,(210,197,168),.6)
    if look==2:
        for y in range(16):
            for x in range(16):
                far=(x-7.5)**2/30+(y-8)**2/44
                if far<1:tint(im,x,y,(136,112,76),.28*(1-far))
    return im

def paneling(look=0,palette=None):
    """The course under the paper: a rail, one raised panel to a block, and a baseboard. The low ways from parlor to parlor are cut into the same."""
    im=grain('parlor_dado',(98,74,52),(-4,-3,-1,0,0,1,2,4));high=(152,120,84);low=(56,41,30)
    for x in range(16):
        tint(im,x,0,high,1);tint(im,x,1,(122,94,65),.8);tint(im,x,2,low,1);tint(im,x,12,low,1);tint(im,x,13,(120,92,64),.85);tint(im,x,14,(80,59,41),.5);tint(im,x,15,low,1)
    for x in range(2,14):tint(im,x,4,low,.85);tint(im,x,10,high,.55)
    for y in range(4,11):tint(im,2,y,low,.85);tint(im,13,y,high,.5)
    for x in range(4,12):tint(im,x,6,high,.4);tint(im,x,8,low,.3)
    for y in range(6,9):tint(im,4,y,high,.35);tint(im,11,y,low,.35)
    return im

def parlor_ceiling(look,palette):
    im=grain(f'parlor_ceiling_{look}',palette,(-3,-2,-1,0,0,0,1,2,3))
    if look==1:
        for x,y,much in ((3,3,.35),(4,3,.55),(5,4,.6),(5,5,.6),(6,6,.55),(7,6,.6),(8,6,.6),(9,7,.55),(9,8,.5),(10,9,.5),(12,9,.3),(11,9,.45),(9,5,.4),(10,4,.3)):tint(im,x,y,(150,141,121),much)
    if look==2:
        for x,y,much in ((4,11,.3),(5,10,.5),(5,9,.6),(6,8,.6),(6,7,.55),(7,6,.5),(7,5,.45),(8,4,.3)):tint(im,x,y,(150,141,121),much)
    return im

def parlor_floor(look,palette):
    """Narrow boards that run the length of the rooms, four to a block; they go on into the next block, so each has the same color in every look, and only their ends lie elsewhere."""
    im=grain(f'parlor_floor_{look}',palette,(-3,-2,0,0,1,3));rng=random.Random(f'hazard_ends_{look}')
    for n,shade in enumerate(((4,3,2),(-6,-5,-4),(10,8,7),(-1,-1,0))):
        for x in range(n*4,n*4+4):
            for y in range(16):p=im.getpixel((x,y));tint(im,x,y,tuple(a+b for a,b in zip(p[:3],shade)),1)
        for y in range(16):tint(im,n*4,y,(58,41,27),.75);tint(im,n*4+1,y,(146,112,76),.18)
        for _ in range(2):
            x=n*4+rng.randrange(1,4);y=rng.randrange(0,12)
            for k in range(rng.randrange(3,6)):tint(im,x,y+k,(84,60,39),.35)
    for n,y in (((0,4),(2,11)),((1,7),(3,2)),((3,13),(0,9)),())[look]:
        for x in range(n*4+1,n*4+4):tint(im,x,y,(58,41,27),.7);tint(im,x,y+1,(146,112,76),.2)
    return im

# For each: how it is drawn, how often each look turns up, and the looks of its second stage where that is another thing.
DRAWN={'locker_wall':(locker_wall,(9,2,2,2,1),None),'frosted_crate':(frosted_crate,(1,1,1),None),'hook':(hook,(1,),None),'sculk_boards':(sculk_boards,(10,2,2,2),(4,5)),
       'parlour_wall':(parlour_wall,(8,1,1),()),'narrow_arch':(paneling,(1,),None),'skirt_gap':(paneling,(1,),None),'parlor_ceiling':(parlor_ceiling,(9,1,1),None),'parlor_floor':(parlor_floor,(1,1,1,1),None)}

def element(a,b,tex,own=False):
    """One box; with own, each side shows the part of the picture that lies where it lies itself."""
    return {'from':a,'to':b,'faces':{face:{'texture':'#all'} if own else {'texture':'#all','uv':[0,0,16,16]} for face in ('down','up','north','south','west','east')}}

def model(kind, off=False, small=False):
    name='hazard_'+kind+('_off' if off else '')
    tex='the_oldest_house:block/'+name
    boxes=[([0,0,0],[16,16,16])]
    # 0.4.839: a length of ship's rail, that runs the way the passage does. A post with one bar across it had looked like the cross on a grave.
    if kind=='rail':boxes=[([6.5,0,1],[9.5,13,4]),([6.5,0,12],[9.5,13,15]),([6,13,0],[10,16,16]),([7,6,4],[9,8,12])]
    elif kind=='hook':boxes=[([7,8,7],[9,16,9]),([7,5,7],[13,8,9]),([11,8,7],[13,11,9])]
    elif kind=='number_four':boxes=[([14,0,0],[16,16,16])]
    elif kind in ('net','sculk_boards'):boxes=[([0,14,0],[16,16,16])]
    elif kind=='narrow_arch':boxes=[([0,0,0],[4,16,16]),([12,0,0],[16,16,16]),([4,12,0],[12,16,16])] if small else [([0,0,0],[3,16,16]),([13,0,0],[16,16,16]),([3,15,0],[13,16,16])]
    elif kind=='skirt_gap':boxes=[([0,0,0],[5,16,16]),([11,0,0],[16,16,16]),([5,10,0],[11,16,16])]
    return {'ambientocclusion':kind not in ('mirror_glass','heat_lamp','sconce'),'render_type':'minecraft:translucent' if kind=='mirror_glass' else 'minecraft:cutout','textures':{'all':tex,'particle':tex},'elements':[element(a,b,tex,kind in ('rail','hook','narrow_arch','skirt_gap','net','number_four','sculk_boards')) for a,b in boxes]}

def plate(palette,look):
    """0.4.840 (docs/TILES_0_4_840.md): every plate of the listing hall had the same stiffener across it and the same rust at its left edge. Beside the first: a plain
    plate, one rusting from a rivet down, one patched, one with its paint worn."""
    rng=random.Random(f'hazard_ship_plate_{look}');image=texture('ship_plate',palette)
    inside=[(x,y) for y in range(2,13) for x in range(2,14) if not (x in (2,3,12,13) and y in (2,3))]
    for at in inside+[(1,10),(1,11)]:
        n=rng.choice((-7,-4,-2,0,0,2,4,6));image.putpixel(at,tuple(max(0,min(255,c+n)) for c in palette)+(255,))
    marks={2:((13,4,(126,82,56)),(13,5,(112,74,54)),(13,6,(98,76,62)),(13,7,(86,84,76))),3:tuple((x,y,(86,112,115)) for y in (6,7,8,9) for x in range(6,11))+((6,6,(116,132,124)),(10,6,(116,132,124)),(6,9,(116,132,124)),(10,9,(116,132,124))),4:((4,9,(98,120,119)),(5,9,(104,126,124)),(5,10,(96,116,116)),(6,10,(98,120,119)),(9,5,(94,114,114)),(10,5,(100,122,120)))}
    for x,y,c in marks.get(look,()):image.putpixel((x,y),c+(255,))
    return image

def drawn(kind,palette,manifest,variants):
    """The pictures, models and states of one of the pieces above."""
    draw,often,second=DRAWN[kind]
    def lay(name,image,crowned=None):
        for file,im in ((name,image),*(((name+'_top',crowned),) if crowned else ())):
            path=ASSETS/'textures/block'/f'{file}.png';im.save(path);manifest.append({'file':str(path.relative_to(ROOT)),'size':[16,16],'sha256':hashlib.sha256(path.read_bytes()).hexdigest()})
        own=model(kind);tex='the_oldest_house:block/'+name
        if name!='hazard_'+kind and not crowned:own={'parent':'the_oldest_house:block/hazard_'+kind}
        own['textures']={'all':tex,'particle':tex}
        if crowned:
            own['textures']['top']=tex+'_top'
            for face in ('down','up'):own['elements'][0]['faces'][face]['texture']='#top'
        write_json(ASSETS/'models/block'/f'{name}.json',own)
    def states(names,weights):return {'model':'the_oldest_house:block/'+names[0]} if len(names)==1 else [{'model':'the_oldest_house:block/'+n,**({'weight':w} if w>1 else {})} for n,w in zip(names,weights)]
    names=[f'hazard_{kind}'+(f'_{look}' if look else '') for look in range(len(often))]
    ways=(0,90,180,270) if kind=='parlor_ceiling' else (0,)  # a crack overhead has no way up: one drawing makes four
    for look,name in enumerate(names):lay(name,draw(look,palette),frosted_crate(look,palette,True) if kind=='frosted_crate' else None)
    here=states(names,often)
    if len(ways)>1:here=[{**state,'y':y} if y else state for y in ways for state in here]
    variants[f'kind={kind},stage=0']=variants[f'kind={kind},stage=1']=here
    if kind=='sculk_boards':
        over=[f'hazard_{kind}_{look}' for look in second]
        for look,name in zip(second,over):lay(name,draw(look,palette))
        variants[f'kind={kind},stage=1']=states(over,(1,1))
    if kind=='parlour_wall':lay('hazard_parlor_dado',paneling());variants[f'kind={kind},stage=1']=states(['hazard_parlor_dado'],(1,))
    if kind=='narrow_arch':write_json(ASSETS/'models/block/hazard_narrow_arch_small.json',model(kind,small=True));variants[f'kind={kind},stage=1']=states(['hazard_narrow_arch_small'],(1,))

def main():
    manifest=[];variants={}
    for kind,palette in zip(KINDS,PALETTES):
        if kind in DRAWN:
            drawn(kind,palette,manifest,variants);continue
        for stage in (0,1):
            off=stage==1 and kind in ('heat_lamp','sconce')
            name='hazard_'+kind+('_off' if off else '')
            variants[f'kind={kind},stage={stage}']={'model':'the_oldest_house:block/'+name}
            # 0.4.854: the same plate on the north side of its cell, for the landing laid behind a door that looks south (HazardBlock.rotate).
            if stage and kind=='number_four':variants[f'kind={kind},stage={stage}']['y']=270
            if stage and not off:continue
            path=ASSETS/'textures/block'/f'{name}.png';path.parent.mkdir(parents=True,exist_ok=True);texture(kind,palette,off).save(path)
            write_json(ASSETS/'models/block'/f'{name}.json',model(kind,off))
            manifest.append({'file':str(path.relative_to(ROOT)),'size':[16,16],'sha256':hashlib.sha256(path.read_bytes()).hexdigest()})
    plates=[{'model':'the_oldest_house:block/hazard_ship_plate','weight':3}]
    for look,weight in ((1,9),(2,2),(3,1),(4,1)):
        name=f'hazard_ship_plate_{look}';plate(PALETTES[KINDS.index('ship_plate')],look).save(ASSETS/'textures/block'/f'{name}.png')
        write_json(ASSETS/'models/block'/f'{name}.json',{'parent':'the_oldest_house:block/hazard_ship_plate','textures':{'all':f'the_oldest_house:block/{name}','particle':f'the_oldest_house:block/{name}'}})
        plates.append({'model':f'the_oldest_house:block/{name}',**({'weight':weight} if weight>1 else {})})
    for stage in (0,1):variants[f'kind=ship_plate,stage={stage}']=plates
    write_json(ASSETS/'blockstates/hazard_piece.json',{'variants':variants})
    # A faceless, elongated native humanoid, classic 128x64 atlas. Extensions stay invisible.
    figure=Image.new('RGBA',(128,64));d=ImageDraw.Draw(figure);rng=random.Random(480)
    for x0,y0,w,h in ((0,0,32,16),(16,16,24,16),(40,16,16,16),(0,16,16,16)):
        for y in range(y0,y0+h):
            for x in range(x0,x0+w):
                c=rng.choice((17,20,24,28,32));figure.putpixel((x,y),(c,c+4,c+3,255))
    d.line((20,20,20,31),fill=(53,58,47));d.line((22,20,22,31),fill=(8,12,11));d.line((46,20,46,30),fill=(43,50,43));d.line((6,20,6,30),fill=(43,50,43))
    path=ASSETS/'textures/entity/literary_quiet_walker.png';figure.save(path);manifest.append({'file':str(path.relative_to(ROOT)),'size':[128,64],'sha256':hashlib.sha256(path.read_bytes()).hexdigest()})
    write_json(ROOT/'art/inventory/hazards_0480.json',{'layout':41,'slots':[78,93],'textures':manifest})
    print(f'{len(manifest)} textures, {len(variants)} block states; every box as large as the block that stands there')

if __name__=='__main__':main()

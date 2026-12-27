"""Draw the Barretts' papers, laptop, stored cross and camera-only shrine at native pixel scale.

0.4.325 adds the sisters' plan: Merry's glittery pocket pad, the sugar and flour canisters (closed, and left open with a spoon and
spilled powder), the small capped jar of white powder on the shrine's bench, and the empty jar Merry sets down by the cross.

0.4.846: every picture had been squeezed whole onto every face, a slip's 32 pixels onto 12 and a cross's arm two pixels wide showing the sixteen columns of a
block. A pixel of a picture is a pixel of the model now: what has a front of its own is drawn at that front's size, and a plain material lies on a face at the
game's own place, a patch as large as the face."""
from pathlib import Path
from PIL import Image, ImageDraw
import argparse, io, json, random
import flicker
import redrawn
import tile_marks
from redrawn import art

ROOT=Path(__file__).resolve().parents[1]
A=ROOT/'src/main/resources/assets/the_oldest_house'
FACES=('north','south','east','west','up','down')

def corner(size,*drawings):
    """Drawings laid into a picture, each with the place of its upper left corner; what they leave free takes the color of the first one's last pixel."""
    im=Image.new('RGBA',(size,size),drawings[0][0].getpixel((drawings[0][0].width-1,drawings[0][0].height-1)))
    for drawing,x,y in drawings:im.paste(drawing,(x,y))
    return im

SLIP={'p':'#e4ddc7','h':'#8b9798','r':'#9b5e52','l':'#aaa393'}
LAPTOP={'c':'#777b79','h':'#8b8f8d','k':'#323839','K':'#454c4d','t':'#5a6263','b':'#43596a','B':'#8fa1ac','p':'#deded4','d':'#415868','g':'#9a9c95','y':'#d9ce87'}
JAR={'L':'#dfeceb','g':'#b9cac8','G':'#a3b5b3','w':'#e9e6dc','v':'#d3cfc3','d':'#dedad0'}
TIN={'h':'#e9e2cf','c':'#ddd5c0','d':'#bfb6a0','b':'#6e898b','B':'#5b7476','w':'#ece6d4'}
PAD={'g':'#8c8b84','y':'#d8b739','L':'#f7e68c','d':'#b9982b','W':'#fff6c6'}
def paintings():
    out={}
    # A slip from the bank, twelve pixels by ten: a heading, what is owed line by line with its sums to the right, and the total in red.
    out['paper']=corner(16,(art("""
        pppppppppppp
        phhhhhhppppp
        pppppppppppp
        plllllppllpp
        pppppppppppp
        pllllllpllpp
        pppppppppppp
        plllppprrrpp
        ppppppprrrpp
        pppppppppppp""",SLIP),0,0))
    # The laptop. Whoever uses it sits to the north, so the touchpad is at the top of the picture and the last row of keys below, by the screen.
    out['keyboard']=corner(16,(art("""
        hhhhhhhhhhhh
        ccccttttcccc
        ccccttttcccc
        cccccccccccc
        ckckkkkkkckc
        cccccccccccc
        kkckkckkckkc
        cccccccccccc
        ckkckkckkckk
        cccccccccccc""",LAPTOP),0,0))
    # Her shot of it says that a large 4 is to be seen above the paragraphs; the paragraph she had selected is the yellow one.
    out['screen']=corner(16,(art("""
        bBBBbbbbbbbb
        pppppppppppp
        pdpdpppppppp
        pdpdpggggggp
        pdddpppppppp
        pppdpggggppp
        pppdpppppppp
        pyyyyyyyyyyp
        pggggggggppp""",LAPTOP),0,0))
    for name,color in [('pewter','#777870'),('cloth','#d7d0b8')]:
        im=Image.new('RGBA',(16,16),color);d=ImageDraw.Draw(im)
        if name=='pewter':
            for box,c in [((1,2,3,5),'#8a8980'),((9,1,11,3),'#969489'),((4,10,7,13),'#62665d'),((12,8,14,10),'#686c62')]:d.rectangle(box,fill=c)
            d.line((3,1,3,8),fill='#99988c')
        else:
            for x in (2,6,11,14):d.line((x,0,x,15),fill='#c4bca4')
            for box in ((1,11,4,14),(10,7,12,9),(6,14,10,15)):d.rectangle(box,fill='#b5a98e')
        out[name]=im
    # Merry's pocket pad: a glittery yellow cover under its spiral, the page edges showing.
    out['pad']=corner(16,(art("""
        gdgdgd
        yyyyyy
        yLyyyd
        yyyyWd
        yyyyyd
        yyWyyd
        Lyyydd""",PAD),0,0))
    # The jar: a small glass jar, full of white powder or empty but for a dusting at the bottom.
    out['jar_full']=corner(16,(art("LgG\nwww\nwwv\nwvv",JAR),0,0));out['jar_empty']=corner(16,(art("LgG\nLgG\nLgG\nddd",JAR),0,0))
    # The canisters: cream enamel with a band round them. Four and a half pixels are too few for the word on it, and any mark there read as a letter.
    out['canister_sugar']=corner(16,(art("""
        hcccd
        hcccd
        bbbbB
        bbbbB
        hcccd
        hcccd
        ddddd""",TIN),0,0));out['canister_flour']=corner(16,(art("""
        hcccd
        hcccd
        bbbbB
        bbbbB
        bbbbB
        hcccd
        hcccd
        ddddd""",TIN),0,0))
    powder=Image.new('RGBA',(16,16),'#ece9df');d=ImageDraw.Draw(powder)
    for x,y in ((1,2),(5,6),(9,3),(13,10),(3,12),(11,14),(7,9)):d.point((x,y),fill='#d6d1c4')
    out['powder']=powder
    out.update(shrine_paintings())
    picture=Image.new('RGBA',(32,32),'#7b5d3a');d=ImageDraw.Draw(picture)
    d.rectangle((2,2,29,29),fill='#b2a17d');d.polygon([(3,23),(12,15),(22,20),(28,14),(28,28),(3,28)],fill='#696e50')
    for x,c in ((7,'#6f4b3f'),(18,'#645643')):
        d.rectangle((x,9,x+3,12),fill='#c1ab85');d.polygon([(x,13),(x+3,13),(x+6,25),(x-3,25)],fill=c)
    d.rectangle((22,23,27,26),fill='#d8d1b1');d.rectangle((26,21,28,24),fill='#d8d1b1');out['picture']=picture
    return out

SHRINE={'k':'#120d0a','b':'#2c241c','B':'#221b15','s':'#77604c','g':'#8a8a80','r':'#523927','o':'#3f4035','w':'#8b857a','W':'#a39c8f','t':'#3a3530','x':'#4a2f27',
        'c':'#4a4237','C':'#574d40','e':'#352f27','f':'#292420','a':'#4a4337','n':'#6f6553','N':'#5a5243'}
def shrine_paintings():
    """0.4.325 (owner: "texture custom blocks for the effigy. they should be dark and ominous. still painted in minecraft's vanilla
    style"): the shrine's own materials, 16 pixels to the block like vanilla's, in a few close dark tones each. 0.4.846: the bench is 24 pixels long, the
    cross 32 high and the cloths hang 22 down, so wood, cloth and pewter are pictures of 32 pixels here, at the same sixteen to a block."""
    out={}
    # Bench wood stained almost black: planks four pixels wide, each with its grain, the seams darker still; a knot here and there.
    wood=Image.new('RGBA',(32,32),'#2e2219');d=ImageDraw.Draw(wood);rng=random.Random(325)
    for row in range(8):
        y=row*4;d.line((0,y+3,31,y+3),fill='#160f0b')
        for x in range(0,32,16):
            at=(x+3+row*7)%32;d.line((at,y+1,min(31,at+5),y+1),fill='#3b2b1f');d.line(((at+8)%32,y+2,min(31,(at+8)%32+3),y+2),fill='#241a13');d.line(((at+12)%32,y,min(31,(at+12)%32+2),y),fill='#36281d')
    for x,y in ((11,5),(20,17),(5,26),(27,9)):d.line((x,y,x+1,y),fill='#140e0a')
    out['altar_wood']=wood
    # Drop cloth gone gray-brown with damp, five pixels wide and 22 long: folds down its length, a tide line, rust-colored stains low down.
    def hanging(stains,tide):
        im=Image.new('RGBA',(5,22),'#3b3631');px=im.load();c=lambda h:tuple(int(h[i:i+2],16) for i in (1,3,5))+(255,)
        for y in range(22):
            for x,fold in ((1,'#2c2824'),(3,'#46403a')):px[x,y]=c(fold)
            if y>=tide:
                for x in range(5):px[x,y]=c(('#312c28','#26221f','#312c28','#3a352f','#312c28')[x])
        for x,y in stains:px[x,y]=c('#4a2f27')
        for x in range(0,5,2):px[x,21]=c('#26221f')
        return im
    out['shroud']=corner(32,(hanging([(2,16),(2,17),(3,17),(2,18),(3,18),(3,19),(3,20),(0,19),(0,20)],14),0,0),(hanging([(0,15),(1,15),(1,16),(0,17),(1,17),(1,18),(1,19),(4,18),(4,19),(3,20),(4,20)],13),5,0))
    # Pewter blackened with tarnish: a few duller patches, and fewer highlights where it was handled.
    tarnish=Image.new('RGBA',(32,32),'#454741');d=ImageDraw.Draw(tarnish);rng=random.Random(326)
    for n,(x,y) in enumerate(tile_marks.strewn(rng,20,5,size=32)):
        w,h=rng.choice(((2,3),(3,2),(2,2),(1,3)));d.rectangle((x,y,min(31,x+w-1),min(31,y+h-1)),fill=('#383a36','#50524c','#2f312d','#50524c','#383a36','#62645d')[n%6])
    out['tarnish']=tarnish
    # The rag over the head: filthy, folded over, darker at its hem.
    out['rag']=corner(16,(art("""
        cccccc
        Ccccce
        cCccec
        ccCcec
        cccecc
        eeeeee""",SHRINE),0,0),(art("cCccec\nccCecc\neeeeee",SHRINE),6,0))
    # Two dim pictures in black frames: a robed man with a knife raised over a kneeling figure, and a lamb tied on a stone.
    out['icon_knife']=corner(16,(art("""
        kkkkkk
        kbbbgk
        kbsgbk
        krrbbk
        krrbsk
        krrook
        krrook
        kkkkkk""",SHRINE),0,0));out['icon_lamb']=corner(16,(art("""
        kkkkkk
        kbbbbk
        kbbbbk
        kbbbWk
        kwwwWk
        kwxwbk
        kttttk
        kkkkkk""",SHRINE),0,0))
    # Candle stubs: grimy tallow, dark wax run down one side.
    out['wax']=corner(16,(art("aa\nnN\nnN\nnn",SHRINE),0,0))
    return out

def cats(vines):
    im=Image.new('RGBA',(64,48),'#e7ddbf');d=ImageDraw.Draw(im)
    d.line((31,0,31,47),fill='#d5c8a5');d.line((4,42,59,42),fill='#92875e')
    d.line((7,40,7,16,29,4,56,16,56,40),fill='#947b61',width=2)
    for x,y,size,shirt in [(19,13,12,'#8c8982'),(41,22,9,'#ac6749')]:
        d.rectangle((x,y,x+size,y+size),fill='#a17b4c');d.polygon([(x,y),(x+2,y-5),(x+5,y),(x+size-5,y),(x+size-2,y-5),(x+size,y)],fill='#a17b4c')
        d.rectangle((x,y+size,x+size,y+size+9),fill=shirt);d.line((x+2,y+size+10,x+2,41),fill='#746c5d',width=2);d.line((x+size-2,y+size+10,x+size-2,41),fill='#746c5d',width=2)
        d.point((x+3,y+4),fill='#433e33');d.point((x+size-3,y+4),fill='#433e33');d.line((x+4,y+8,x+size-4,y+8),fill='#69513c')
        if size==9:
            d.rectangle((x+1,y+2,x+4,y+5),outline='#4c4c43');d.rectangle((x+5,y+2,x+8,y+5),outline='#4c4c43')
    d.line((30,31,35,33,42,34),fill='#a17b4c',width=2)
    if vines:
        for points in [[(1,46),(6,38),(4,31),(10,24),(8,15),(13,8),(11,2)],[(60,46),(54,38),(56,28),(50,21),(52,12),(46,5)],[(3,40),(15,36),(24,38),(34,32),(47,35),(60,29)]]:
            d.line(points,fill='#466b3c',width=2)
            for x,y in points[1:-1]:d.polygon([(x,y),(x+4,y-3),(x+4,y),(x+1,y+2)],fill='#66834d')
    return im

def box(lo,hi,texture,over=None,rotation=None):
    """One box. A texture is a material, which lies at the game's own place; or (name, x, y), the patch of a drawing that begins there. Either is as large as the face."""
    faces={}
    for f in FACES:
        spec=(over or {}).get(f,texture);name,*at=spec if isinstance(spec,tuple) else (spec,);w,h=redrawn.size_of(lo,hi,f);size=SIZES.get(name,16)
        if not at:
            x0,y0,z0,x1,y1,z1=*lo,*hi
            own={'north':(16-x1,16-y1),'south':(x0,16-y1),'west':(z0,16-y1),'east':(16-z1,16-y1),'up':(x0,z0),'down':(x0,16-z1)}[f]
            at=[v%size if v%size+n<=size else size-n for v,n in zip(own,(w,h))]
        assert at[0]+w<=size and at[1]+h<=size,(name,at,w,h)
        faces[f]={'texture':'#'+name,'uv':[round(v*16/size,4) for v in (at[0],at[1],at[0]+w,at[1]+h)]}
    result={'from':list(lo),'to':list(hi),'faces':faces}
    if rotation:result['rotation']=rotation
    return result

SIZES={n:im.width for n,im in paintings().items()}
def models():
    textures={n:'the_oldest_house:block/ghosts_lore/'+n for n in SIZES}
    textures.update(wood='minecraft:block/spruce_planks',dark='minecraft:block/gray_concrete',black='minecraft:block/black_concrete',particle='the_oldest_house:block/ghosts_lore/pewter')
    base=[box((2,-1,4),(14,0,14),'dark',{'up':('keyboard',0,0)})]
    closed=base+[box((2,0,4),(14,1,14),'dark')]
    opened=base+[box((2,0,12),(14,9,13),'black',{'north':('screen',0,0)}, {'origin':[8,0,12],'axis':'x','angle':22.5})]
    slip=lambda lo,hi:box(lo,hi,('paper',0,12),{'up':('paper',0,0),'down':('paper',0,0)})
    papers=[slip((2,0,3),(14,.2,13)),slip((3,.2,4),(15,.4,14)),box((9,.4,10),(12,.55,10.3),'pewter'),box((11.7,.4,10),(12,.55,13),'pewter')]
    # The stored cross as the novel has it: tarnished and smeared with dirt, a dirty rag over the head.
    cross=[box((7,0,8),(9,32,10),'tarnish'),box((-2,23,8),(18,26,10),'tarnish'),box((5,24,5),(11,30,10.5),('rag',0,0))]
    # 0.4.325: the shrine in its own dark materials (shrine_paintings): black-stained bench, damp drop cloths, tarnished figure and
    # cross, a filthy rag, two dim pictures, and three burnt-down candles on the bench.
    shrine=[box((-4,7,2),(20,9,15),'altar_wood'),box((-3,0,3),(-1,7,5),'altar_wood'),box((17,0,12),(19,7,14),'altar_wood'),
            box((-4,10,14),(1,32,14.3),('shroud',0,0)),box((15,10,14),(20,32,14.3),('shroud',5,0)),
            box((5.5,16,6),(10.5,24.4,8),'tarnish'),box((0,22,6),(16,23.5,8),'tarnish'),
            box((6,9,6.5),(7.5,16,8),'tarnish'),box((8.5,9,6.5),(10,16,8),'tarnish'),box((5,14,5.5),(11,17,8.5),('rag',6,0)),
            box((-3,9,12),(3,17,12.4),'altar_wood',{'north':('icon_knife',0,0)}),box((13,9,12),(19,17,12.4),'altar_wood',{'north':('icon_lamb',0,0)}),
            box((-2.5,9,4),(-1,11.5,5.5),('wax',0,0)),box((-1.9,11.5,4.6),(-1.6,12.3,4.9),'dark'),
            box((12,9,3.5),(13.5,10.5,5),('wax',0,0)),box((15.5,9,5),(17,12,6.5),('wax',0,0)),box((16.1,12,5.6),(16.4,12.8,5.9),'dark')]
    pad=[box((5,0,6),(10.5,.6,13),('paper',0,12),{'up':('pad',0,0),'down':('pad',0,0)}),box((11.5,0,6.5),(12.1,.5,12.5),'dark')]
    def canister(x0,word_,h,lid):
        out=[box((x0,0,6),(x0+4.5,h,10.5),('canister_'+word_,0,0),{'up':'pewter' if lid else 'powder','down':'pewter'})]
        if lid:out.append(box((x0-.2,h,5.8),(x0+4.7,h+.6,10.7),'pewter'))
        return out
    closed_tins=canister(2.5,'sugar',7,True)+canister(9,'flour',8,True)
    open_tins=canister(2.5,'sugar',7,False)+canister(9,'flour',8,False)+[
        box((1,0,11.5),(5.5,.5,15.5),'pewter'),box((9.5,0,11.8),(14,.5,15.8),'pewter'),
        box((6,0,4),(7.6,.3,12),'pewter'),box((6.2,.3,3.2),(7.4,.6,4.6),'pewter'),
        box((5.5,0,12),(9,.12,14),'powder'),box((7.5,0,14),(9.5,.1,15.5),'powder'),box((0.5,0,4.5),(2.5,.1,6),'powder')]
    jar_on_bench=[box((2.5,9,8),(5.5,12.5,11),('jar_full',0,0)),box((2.3,12.5,7.8),(5.7,13.3,11.2),'pewter')]
    empty=[box((6.5,0,3),(9.5,3.5,6),('jar_empty',0,0)),box((6.3,3.5,2.8),(9.7,4.3,6.2),'pewter')]
    return {name:{'textures':textures,'elements':elements,'ambientocclusion':True} for name,elements in {
        'bank_slips':papers,'laptop_closed':closed,'laptop_study':opened,'stored_cross':cross,'basement_effigy':shrine,
        'plan_pad':pad,'canisters':closed_tins,'canisters_open':open_tins,'basement_effigy_jar':shrine+jar_on_bench,'empty_jar':empty}.items()}

def main():
    parser=argparse.ArgumentParser();parser.add_argument('--check',action='store_true');args=parser.parse_args();files={}
    for name,im in paintings().items():
        buf=io.BytesIO();im.save(buf,format='PNG');files[A/('textures/block/ghosts_lore/'+name+'.png')]=buf.getvalue()
    for suffix,flag in [('',False),('_vines',True)]:
        buf=io.BytesIO();cats(flag).save(buf,format='PNG');files[A/('textures/gui/ghosts_sister_cats'+suffix+'.png')]=buf.getvalue()
    states=A/'blockstates/ghosts_set.json';current=json.loads(states.read_text());variants={}
    for name,model in models().items():
        files[A/('models/block/ghosts_'+name+'.json')]=(flicker.dumps(model,indent=2)+'\n').encode()
        for facing,y in [('north',0),('east',90),('south',180),('west',270)]:variants['kind='+name+',facing='+facing]={'model':'the_oldest_house:block/ghosts_'+name,'y':y}
    if args.check:
        for path,raw in files.items():assert path.read_bytes()==raw,path
        for key,value in variants.items():assert current['variants'].get(key)==value,key
    else:
        for path,raw in files.items():path.parent.mkdir(parents=True,exist_ok=True);path.write_bytes(raw)
        current['variants'].update(variants);states.write_text(flicker.dumps(current,indent=2)+'\n')
    print(('Verified' if args.check else 'Drew')+' the Ghosts family papers, laptop, cross, lens images, the sisters\' plan and the sister-cats drawing.')
if __name__=='__main__':main()

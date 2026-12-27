"""Small native paper surfaces. Drawings and inscriptions are readable shared originals in game.

0.4.846: each picture was sixteen pixels wide and squeezed onto a sheet of ten or twelve, or onto the award's plate of eight. Each is
drawn at the size of what it lies on now, with what its own page says of it: the two beside the blue bicycle, the five in the windows,
Kit on her first ride, the cup on the plate."""
from pathlib import Path
import argparse,json,copy
import flicker
import redrawn
from PIL import Image
from redrawn import Sheet,art,part
ROOT=Path(__file__).resolve().parents[1];A=ROOT/'src/main/resources/assets/the_oldest_house'
KINDS=['note','drawing','photo','award','recipe','family_drawing','couple']
INK={'p':'#cfbea0','P':'#e1d1b2','q':'#b9a98b','k':'#7a786b','g':'#789269','b':'#9c795c','B':'#667f8a','r':'#9d6a5a','w':'#7a8e93','s':'#bfae92','a':'#a3644f','A':'#bd8468',
     'c':'#d2c6a5','S':'#81917e','G':'#636d56','h':'#c3a58a','H':'#5d4a3a','u':'#586e79','U':'#4a5d67','m':'#947863','M':'#7f6654','n':'#94715d','t':'#39403c',
     'o':'#a78a48','O':'#d0b56b','L':'#e0c783','d':'#86703a','D':'#675940'}
FRONTS={
    'note':"""
        PPPPPPPPPPPP
        pkkkkppppppp
        pppppppppppp
        pkkkkkkkkppp
        pppppppppppp
        pkkkkkkkkkpp
        pppppppppppp
        pkkkkkkppppp
        pppppppppppp
        pppppppppppp
        ppppppkkkkpp
        qqqqqqqqqqqq""",
    # Ada's apple cake: what goes in, line by line, and the apple beside it.
    'recipe':"""
        PPPPPPPPPPPP
        pkkkkkpppppp
        pppppppppgpp
        pkkkkpppgppp
        ppppppaagaap
        pkkkppaAaaap
        ppppppaaaarp
        pkkkkppaarpp
        pppppppppppp
        pkkkkkkkpppp
        pppppppppppp
        qqqqqqqqqqqq""",
    # Two stick figures behind a blue bicycle. The taller one's hand is enormous and lies over the smaller one's.
    'drawing':"""
        pbbbpppppp
        pbbbppaaap
        ppbpppaaap
        bbbbbbpapp
        ppbpbbaaap
        ppbBpppaBp
        pbpBBBBBBp
        pBBBppBBBp
        pBpBppBpBp
        gBBBggBBBg""",
    # Five people in the windows of a narrow house, and the place downstairs where one was rubbed out.
    'family_drawing':"""
        pppprrpppp
        ppprpprppp
        pprpppprpp
        prrrrrrrrp
        prwpwpwprp
        prwpwpwprp
        prpppppprp
        prwpwpssrp
        prwpwpssrp
        gggggggggg""",
    # Kit on the bicycle and Martin running beside it.
    'photo':"""
        cccccccccc
        cSSHHSSSSc
        cSShhSSSSc
        cSuuuSHHSc
        cSuuuhhhSc
        cSuuUSnnSc
        cGuUGaaaac
        cGUUttGttc
        cGUGttGttc
        cccccccccc""",
    'couple':"""
        cccccccccc
        cSSSSSSSSc
        cSHHSSHHSc
        cShhSSHhSc
        cuuuSmmmmc
        cuuuummmMc
        cuuUummmMc
        cGuUGGmMGc
        cGuUGGmMGc
        cccccccccc""",
    # A cup over the line with the name on it.
    'award':"""
        LOOOOOOo
        odLLLLdo
        oOLLLLOo
        oOLLLLOo
        oddLLddo
        oddLLddo
        odLLLLdo
        odDDDDdo
        oooooood"""}
def sheets():
    out={}
    for name in KINDS:
        s=Sheet('block/domestic_record/'+name);s.put('front',art(FRONTS[name],INK))
        if name=='award':
            s.put('side',art("Oo\noo\noo\noo\noo\noo\noo\noo\ndd",INK));s.put('top',art("LOOOOOOo\noooooood",INK));s.put('stem',art("Oo\nod\ndD",INK))
        else:s.put('edge',art({'note':'q','recipe':'q'}.get(name,'c' if name in ('photo','couple') else 'p')*s.pictures['front'].width,INK))
        out[name]=s
    return out
SHEETS=sheets()
def box(a,b,t):return part(None,a,b,'#'+t)
def on(kind,a,b,**faces):
    """A box with this kind's own picture on it, each face on a patch as large as the face."""
    e=part(SHEETS[kind],a,b,**faces)
    for f in e['faces'].values():f['texture']='#art' if f['texture']=='#s' else f['texture']
    return e
def models():
    out={};variants={}
    for kind in KINDS:
        for present in (False,True):
            texture='the_oldest_house:block/domestic_record/'+kind
            tex={'art':texture,'wood':'the_oldest_house:block/household/walnut','paper':'the_oldest_house:block/domestic/cardboard','particle':texture}
            if kind in ('note','recipe'):
                ps=[on(kind,(2,0,2),(14,.5,14),up='front',down=('front',0,0),north='edge',south='edge',east='edge',west='edge') if present else box((2,0,2),(14,.5,14),'paper')]
            elif kind=='award':
                ps=[box((3,0,3),(13,2,13),'wood')]
                if present:ps +=[on(kind,(7,2,7),(9,5,9),north='stem',south='stem',east='stem',west='stem'),on(kind,(4,5,7),(12,14,9),north='front',south='front',east='side',west='side',up='top',down='top')]
            else:
                ps=[box((2,2,14),(14,14,16),'wood')]
                if present:ps +=[on(kind,(3,3,13.9),(13,13,14),north='front',east='front',west='front',up='edge',down='edge')]
            name=f'domestic_record/{kind}_{int(present)}';out[A/f'models/block/{name}.json']={'parent':'minecraft:block/block','textures':tex,'elements':ps}
            for drop in range(17):
                lowered=kind in ('note','recipe','award')
                target=name
                if lowered and drop:
                    target=name+f'_drop_{drop}';shifted=copy.deepcopy(ps)
                    for element in shifted:
                        element['from'][1]-=drop;element['to'][1]-=drop
                    out[A/f'models/block/{target}.json']={'parent':'minecraft:block/block','textures':tex,'elements':shifted}
                for f,rot in [('north',0),('east',90),('south',180),('west',270)]:variants[f'kind={kind},facing={f},present={str(present).lower()},drop={drop}']={'model':'the_oldest_house:block/'+target,'y':rot}
    out[A/'blockstates/domestic_record.json']={'variants':variants};return out
def main():
    ap=argparse.ArgumentParser();ap.add_argument('--check',action='store_true');args=ap.parse_args()
    for n,s in SHEETS.items():
        im=s.image();p=A/f'textures/block/domestic_record/{n}.png'
        if args.check:
            with Image.open(p) as old:assert old.convert('RGBA').tobytes()==im.tobytes(),n
        else:p.parent.mkdir(parents=True,exist_ok=True);im.save(p,optimize=True)
    for p,data in models().items():
        if args.check:assert json.loads(p.read_text())==flicker.settled(data),str(p)
        else:p.parent.mkdir(parents=True,exist_ok=True);p.write_text(flicker.dumps(data,indent=2)+'\n')
    print('Verified seven original paintings, finite/empty mounts and native support-height variants.')
if __name__=='__main__':main()

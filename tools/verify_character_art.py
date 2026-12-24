"""Check the historical baseline, shared-painter skins and native production mesh catalog."""
from pathlib import Path
from io import BytesIO
import hashlib
import json
import argparse
import zipfile
from PIL import Image
from paint_character_skins import LOOKS, ONE_PIECE, TRUANT_INK, net, rgb
from character_art_catalog import entries

ROOT=Path(__file__).resolve().parents[1]
CATALOG=ROOT/'art/inventory/character_review_04100.json'
PROP_REVIEW=ROOT/'art/inventory/devils_rock_props_0241.json'
FAMILY_REVIEW=ROOT/'art/inventory/painted_family_04123.json'
PORTRAIT_REVIEW=ROOT/'art/inventory/manor_portraits_04223.json'
MERRY_REVIEW=ROOT/'art/inventory/ghosts_merry_04242.json'
MERRY_PATH='src/main/resources/assets/the_oldest_house/textures/entity/ghosts_merry.png'
MARJORIE_REVIEW=ROOT/'art/inventory/ghosts_marjorie_04318.json'
MARJORIE_PATHS={'src/main/resources/assets/the_oldest_house/textures/entity/ghosts_marjorie'+phase+'.png' for phase in ('','_dinner')}
MARJORIE_HAIR_NETS=((80,0,8,6,1),(80,8,8,10,1),(101,0,2,10,1),(111,0,2,9,1))
SISTERS_REVIEW=ROOT/'art/inventory/ghosts_sisters_04320.json'
FRECKLES_REVIEW=ROOT/'art/inventory/ghosts_merry_04321.json'
BEARDS_REVIEW=ROOT/'art/inventory/beards_04328.json'
BOY_REVIEW=ROOT/'art/inventory/caged_boy_04585.json'
TRUANT_REVIEW=ROOT/'art/inventory/truant_ink_04591.json'
TRUANT_PATHS={'src/main/resources/assets/the_oldest_house/textures/entity/literary_truant'+phase+'.png' for phase in ('','_leer')}
BOY_PATH='src/main/resources/assets/the_oldest_house/textures/entity/caged_child.png'
ELK_REVIEW=ROOT/'art/inventory/elk_eyes_04656.json'
ELK_PATHS={'src/main/resources/assets/the_oldest_house/textures/entity/literary_elk'+sheet+'.png' for sheet in ('','_wounded','_carcass','_carcass_skinned')}
GIRL_REVIEW=ROOT/'art/inventory/clap_girl_04656.json'
STAIR_REVIEW=ROOT/'art/inventory/staircase_stone_04657.json'
HALVED_REVIEW=ROOT/'art/inventory/halved_sheets_04826.json'
REDRAWN_REVIEWS=ROOT/'art/inventory/redrawn'
NPC_REVIEW=ROOT/'art/inventory/npc_variety_04679.json'
TESS_REVIEW=ROOT/'art/inventory/lake_tess_04830.json'
TESS_PATH='src/main/resources/assets/the_oldest_house/textures/entity/literary_lake_tess.png'
GIRL_PATH='src/main/resources/assets/the_oldest_house/textures/entity/clap_ghost_girl.png'
GIRL_MODEL=ROOT/'art/clap_ghost_girl.model.json'
# The slim player model's two layers: head and hat, body and jacket, each arm and its sleeve (three pixels wide), each leg and its trouser.
BOY_NETS=((0,0,8,8,8),(32,0,8,8,8),(16,16,8,12,4),(16,32,8,12,4),(40,16,3,12,4),(40,32,3,12,4),(32,48,3,12,4),(48,48,3,12,4),(0,16,4,12,4),(0,32,4,12,4),(16,48,4,12,4),(0,48,4,12,4))
MERRY_HAIR_NETS=((80,0,3,7,3),(96,0,2,3,2),(110,0,4,2,3))
FAMILY_PATHS={'src/main/resources/assets/the_oldest_house/textures/entity/literary_family_'+role+phase+'.png'
              for role in ('father','mother','child') for phase in ('','_changed')}


def reviewed_repaints(review):
    """Current approved paintings, shared by source and actual playable-JAR checks."""
    changed={r['path']:r for r in review['repainted']}
    # Only the six explicitly requested family sheets supersede their historical hashes.
    family={r['path']:r for r in json.loads(FAMILY_REVIEW.read_text())['repainted']}
    assert set(family)==FAMILY_PATHS
    for path,row in family.items():
        assert row['review_04100_sha256']==changed[path]['sha256'],('Historical family review changed',path)
        assert row['size']==changed[path]['size'] and row['alpha_sha256']==changed[path]['alpha_sha256'],('Family UV/alpha changed',path)
    # 0.4.242: Merry's sheet, painted again with longer hair at the owner's request; it supersedes only her own 0.4.100 hash.
    merry={r['path']:r for r in json.loads(MERRY_REVIEW.read_text())['repainted']}
    assert set(merry)=={MERRY_PATH}
    for path,row in merry.items():
        assert row['review_04100_sha256']==changed[path]['sha256'],('Historical Merry review changed',path)
        assert row['size']==changed[path]['size'] and row['alpha_sha256']==changed[path]['alpha_sha256'],('Merry UV/alpha changed',path)
    # The requested younger face and long hair supersede only Marjorie's normal and dinner paintings.
    marjorie={r['path']:r for r in json.loads(MARJORIE_REVIEW.read_text())['repainted']}
    assert set(marjorie)==MARJORIE_PATHS
    for path,row in marjorie.items():
        assert row['review_04100_sha256']==changed[path]['sha256'],('Historical Marjorie review changed',path)
        assert row['size']==changed[path]['size'] and row['review_04100_alpha_sha256']==changed[path]['alpha_sha256'],('Marjorie baseline changed',path)
    previous={**changed,**family,**merry,**marjorie}
    sisters={r['path']:r for r in json.loads(SISTERS_REVIEW.read_text())['repainted']}
    assert set(sisters)==MARJORIE_PATHS|{MERRY_PATH}
    for path,row in sisters.items():
        assert row['previous_sha256']==previous[path]['sha256'] and row['previous_alpha_sha256']==previous[path]['alpha_sha256'],('Previous sisters review changed',path)
        assert row['size']==previous[path]['size'],('Sisters atlas size changed',path)
        if path in MARJORIE_PATHS:assert row['alpha_sha256']==previous[path]['alpha_sha256'],('Marjorie alpha changed',path)
    current={**previous,**sisters}
    freckles={r['path']:r for r in json.loads(FRECKLES_REVIEW.read_text())['repainted']}
    assert set(freckles)=={MERRY_PATH}
    row=freckles[MERRY_PATH];prior=current[MERRY_PATH]
    assert row['review_04320_sha256']==prior['sha256'] and row['review_04320_alpha_sha256']==prior['alpha_sha256'], 'Previous Merry review changed'
    assert row['size']==prior['size'] and row['alpha_sha256']==prior['alpha_sha256'], 'Merry UV/alpha changed with freckles'
    current={**current,**freckles}
    # 0.4.328: the cast's beards, each sheet superseding only its own previous approved painting, with its size and opacity kept.
    beards={r['path']:r for r in json.loads(BEARDS_REVIEW.read_text())['repainted']}
    assert len(beards)==24 and not any('/borrasca_' in path for path in beards)
    for path,row in beards.items():
        prior=current[path]
        assert row['previous_sha256']==prior['sha256'] and row['previous_alpha_sha256']==prior['alpha_sha256'],('Previous beard review changed',path)
        assert row['size']==prior['size'] and row['alpha_sha256']==prior['alpha_sha256'],('Beard repaint changed UV/alpha',path)
    current={**current,**beards}
    # 0.4.585: the boy in the cell, painted by his own tool at the owner's request. His sheet supersedes only his own previous approved
    # painting. Its opacity changes with it: his arms are the slim model's and the model's second layer is painted (see main).
    boy={r['path']:r for r in json.loads(BOY_REVIEW.read_text())['repainted']}
    assert set(boy)=={BOY_PATH}
    row=boy[BOY_PATH];prior=current[BOY_PATH]
    assert row['previous_sha256']==prior['sha256'] and row['previous_alpha_sha256']==prior['alpha_sha256'],'Previous review of the boy changed'
    assert row['size']==prior['size'],'The boy\'s atlas size changed'
    current={**current,**boy}
    # 0.4.656: the elk's eyes, painted mirror-symmetric so that the glow drawn over them when its eyes shine lies on both (the owner:
    # "its glowing eyes are on the front of its head while it still has its normal black eyes on the side"). Its four sheets
    # supersede only their own previous approved paintings, with their size and opacity kept.
    elk={r['path']:r for r in json.loads(ELK_REVIEW.read_text())['repainted']}
    assert set(elk)==ELK_PATHS
    for path,row in elk.items():
        prior=current[path]
        assert row['previous_sha256']==prior['sha256'] and row['previous_alpha_sha256']==prior['alpha_sha256'],('Previous review of the elk changed',path)
        assert row['size']==prior['size'] and row['alpha_sha256']==prior['alpha_sha256'],('The elk\'s opacity changed with its eyes',path)
    current={**current,**elk}
    # 0.4.679, the owner: "Once you're finished, can you do a pass over each vignette and work to vary the npcs? Their faces,
    # hairstyles, and even body compositions?" (tools/paint_character_skins.py, vary_cast). Each sheet supersedes only its own previous
    # approved painting. Its size is kept, and its opacity changes only on the head's second layer, where a new cut carries its volume
    # (held when the record was written; alpha_outside_hat_sha256 is the opacity everywhere else).
    npc={r['path']:r for r in json.loads(NPC_REVIEW.read_text())['repainted']}
    assert npc and not any('/borrasca_' in path or '/ghosts_' in path for path in npc)
    for path,row in npc.items():
        prior=current[path]
        assert row['previous_sha256']==prior['sha256'] and row['previous_alpha_sha256']==prior['alpha_sha256'],('Previous review changed',path)
        assert row['size']==prior['size'],('A varied sheet changed its atlas size',path)
    current={**current,**npc}
    # 0.4.830: Tess at the lake house, at the owner's request: a navel, an even scatter of freckles, and a swimsuit that is one suit
    # from every side (tools/paint_character_skins.py). Her sheet supersedes only its own previous painting; size and opacity are kept.
    tess={r['path']:r for r in json.loads(TESS_REVIEW.read_text())['repainted']}
    assert set(tess)=={TESS_PATH}
    for path,row in tess.items():
        prior=current[path]
        assert row['previous_sha256']==prior['sha256'] and row['previous_alpha_sha256']==prior['alpha_sha256'],('Previous review of Tess changed',path)
        assert row['size']==prior['size'] and row['alpha_sha256']==prior['alpha_sha256'],('Tess\'s size or opacity changed',path)
    return {**current,**tess}


def swimsuits(sheet):
    """What is wrong with the swimsuits of the cast. A suit is the same suit from every side: its neckline is even about the middle,
    a bare arm has a bare shoulder, and the bands of a two-piece go on round the corners of the body. (Until 0.4.830 the two pieces
    were painted on the front alone, over a body that was a dark shirt from the side and from behind, and one notch stood in the
    neckline to one side of the middle.) `sheet` gives a sheet by its name."""
    wrong=[]
    for name,look in LOOKS.items():
        if look.style!='swim':continue
        im=sheet(name);cloth,trim=rgb(look.cloth),rgb(look.accent)
        def suit(box,x,y):
            # x and y on the painter's grid, two pixels of the sheet to one of its own: the cloth in any of its shades, or the trim.
            c=im.getpixel((round(box[0]*4)+x*2,round(box[1]*4)+y*2))[:3]
            return c==trim or sum(abs(a-b) for a,b in zip(c,cloth))<60
        body=net(16,16,8,12,4);front=body['front']
        uneven=[(x,y) for y in range(12) for x in range(8) if suit(front,x,y)!=suit(front,15-x,y)]
        if uneven:wrong.append((name,'the neckline is not even about the middle',uneven))
        if look.sleeve==0:
            for u,v in ((40,16),(32,48)):
                top=net(u,v,4,12,4)['top']
                if any(suit(top,x,y) for x in range(8) for y in range(8)):wrong.append((name,'a sleeve on the shoulder of a bare arm',(u,v)))
        if look.mark in ONE_PIECE:continue
        for one,other,a,b in (('front','right',0,7),('front','left',15,0),('back','left',0,7),('back','right',15,0)):
            broken=[y for y in range(24) if suit(body[one],a,y)!=suit(body[other],b,y)]
            if broken:wrong.append((name,f'the suit breaks off between the {one} and the {other} side',broken))
    return wrong


def main():
    parser=argparse.ArgumentParser();parser.add_argument('--jar',action='store_true');args=parser.parse_args()
    review=json.loads(CATALOG.read_text());changed=reviewed_repaints(review)
    # Preserve the historical 0.4.100 inventory, including its original machine atlas.
    # The later Drisking human sheets are explicitly included in LOOKS.
    assert review['excluded']==['Borrasca']
    assert set(changed).isdisjoint(review['unchanged_png_sha256'])
    assert len(changed)+len(review['unchanged_png_sha256'])==review['png_count']==769
    packaged=None
    if args.jar:
        jars=[p for p in (ROOT/'build/libs').glob('this_house_has_ghosts_in_it-*.jar') if not p.stem.endswith(('-sources','-javadoc'))]
        assert len(jars)==1,jars
        packaged=zipfile.ZipFile(jars[0]);assert packaged.testzip() is None
    def read(path):
        return packaged.read(path.removeprefix('src/main/resources/')) if packaged else (ROOT/path).read_bytes()
    # 0.4.223: the manor's five family portraits, repainted at the owner's request; each supersedes only its own historical hash.
    portraits={r['path']:r for r in json.loads(PORTRAIT_REVIEW.read_text())['repainted']}
    assert len(portraits)==5 and all(path.endswith('_portrait.png') for path in portraits)
    # 0.4.241: Devil's Rock's generated prop crops, redrawn as pixel art at the owner's request (tools/draw_devils_rock_props.py).
    props={r['path']:r for r in json.loads(PROP_REVIEW.read_text())['repainted']}
    assert len(props)==4 and all('/review_' in path for path in props)
    # 0.4.656, the owner: "Can you improve the texture for the ghost girl from hide and clap?" (tools/draw_clap_girl.py).
    girl={r['path']:r for r in json.loads(GIRL_REVIEW.read_text())['repainted']}
    assert set(girl)=={GIRL_PATH}
    # 0.4.657, the owner: "Feel free to rework the texture of the staircase too". The treads' stone, drawn at sixteen pixels by
    # tools/draw_stair_well_art.py; it supersedes only its own historical hash.
    stair={r['path']:r for r in json.loads(STAIR_REVIEW.read_text())['repainted']}
    assert set(stair)=={'src/main/resources/assets/the_oldest_house/textures/block/staircase_stone.png'}
    # 0.4.826: seven paintings on sheets of 512, which the game can halve; the same paintings, averaged down (see the record's note).
    halved={r['path']:r for r in json.loads(HALVED_REVIEW.read_text())['resized']}
    assert len(halved)==7 and all('/block/' in path for path in halved)
    # 0.4.827: the painted pictures drawn again at the game's own scale, a record for each family of them (tools/redrawn.py).
    redrawn={}
    for record in sorted(REDRAWN_REVIEWS.glob('*.json')):
        for row in json.loads(record.read_text())['repainted']:
            assert row['path'] not in redrawn,('Drawn again by two tools',row['path']);redrawn[row['path']]=row
    assert not set(redrawn)-set(review['unchanged_png_sha256']),'A record of a picture the review never knew'
    for path,digest in review['unchanged_png_sha256'].items():
        if path in redrawn:
            row=redrawn[path];assert row['review_04100_sha256']==digest,('Historical review of a redrawn picture changed',path)
            raw=read(path);assert hashlib.sha256(raw).hexdigest()==row['sha256'],('A picture changed since it was drawn again',path)
            assert list(Image.open(BytesIO(raw)).size)==row['size'],path
            continue
        if path in halved:
            row=halved[path];assert row['review_04100_sha256']==digest,('Historical review of a resized sheet changed',path)
            raw=read(path);assert hashlib.sha256(raw).hexdigest()==row['sha256'],('A resized sheet changed since it was resized',path)
            assert list(Image.open(BytesIO(raw)).size)==row['size'] and row['size'][0]==512,path
            continue
        if path in props:
            row=props[path];assert row['review_04100_sha256']==digest,('Historical prop review changed',path)
            raw=read(path);assert hashlib.sha256(raw).hexdigest()==row['sha256'],('Devil\'s Rock prop changed since its redrawing',path)
            assert list(Image.open(BytesIO(raw)).size)==row['size'],path
            continue
        if path in stair:
            row=stair[path];assert row['review_04100_sha256']==digest,('Historical review of the staircase stone changed',path)
            raw=read(path);assert hashlib.sha256(raw).hexdigest()==row['sha256'],('The staircase stone changed since it was redrawn',path)
            assert list(Image.open(BytesIO(raw)).size)==row['size']==[16,16],path
            continue
        if path in girl:
            row=girl[path];assert row['review_04100_sha256']==digest,('Historical review of the girl changed',path)
            raw=read(path);assert hashlib.sha256(raw).hexdigest()==row['sha256'],('The girl from the wardrobe changed since her repaint',path)
            im=Image.open(BytesIO(raw)).convert('RGBA');assert list(im.size)==row['size'],path
            alpha=im.getchannel('A');assert hashlib.sha256(alpha.tobytes()).hexdigest()==row['alpha_sha256'],path
            # On the cast's grid: every pixel painted on her is a 2x2 square of the sheet.
            half=im.resize((im.width//2,im.height//2),Image.Resampling.NEAREST)
            assert half.resize(im.size,Image.Resampling.NEAREST).tobytes()==im.tobytes(),('Off-grid art',path)
            # Her opacity is her model's nets, each filled to its corners, and nothing else; without her neck's, the old sheet's.
            nets=Image.new('L',im.size,0);neck=None
            for part in json.loads(GIRL_MODEL.read_text())['parts']:
                for cube in part['cubes']:
                    (u,v),(w,h,d)=cube['uv'],cube['size'];box=(u*4,v*4,(u+2*(w+d))*4,(v+d+h)*4);nets.paste(255,box)
                    if cube['name']=='neck':neck=box
            assert alpha.tobytes()==nets.tobytes(),('The girl is painted outside her model, or a face of her is not painted',path)
            alpha.paste(0,neck);assert hashlib.sha256(alpha.tobytes()).hexdigest()==row['previous_alpha_sha256'],('Her opacity changed beyond her neck',path)
            continue
        if path in portraits:
            row=portraits[path];assert row['review_04100_sha256']==digest,('Historical portrait review changed',path)
            raw=read(path);assert hashlib.sha256(raw).hexdigest()==row['sha256'],('Manor portrait changed since its repaint',path)
            im=Image.open(BytesIO(raw)).convert('RGBA');assert list(im.size)==row['size'] and hashlib.sha256(im.getchannel('A').tobytes()).hexdigest()==row['alpha_sha256'],path
            continue
        assert hashlib.sha256(read(path)).hexdigest()==digest,('Unreviewed/excluded painting changed',path)
    for path,row in changed.items():
        raw=read(path);assert hashlib.sha256(raw).hexdigest()==row['sha256'],path
        im=Image.open(BytesIO(raw)).convert('RGBA');assert list(im.size)==row['size'],path
        assert hashlib.sha256(im.getchannel('A').tobytes()).hexdigest()==row['alpha_sha256'],path
        if path in MARJORIE_PATHS:
            # Only the newly occupied hair nets may extend the historical opacity mask.
            alpha=im.getchannel('A')
            for dims in MARJORIE_HAIR_NETS:
                for box in net(*dims).values():alpha.paste(0,tuple(round(v*4) for v in box))
            assert hashlib.sha256(alpha.tobytes()).hexdigest()==row['review_04100_alpha_sha256'],('Marjorie original UV/alpha changed',path)
        if path==MERRY_PATH:
            alpha=im.getchannel('A')
            for dims in MERRY_HAIR_NETS:
                for box in net(*dims).values():alpha.paste(0,tuple(round(v*4) for v in box))
            assert hashlib.sha256(alpha.tobytes()).hexdigest()==row['previous_alpha_sha256'],('Merry original UV/alpha changed',path)
        if path==BOY_PATH:
            # Nothing of the boy is painted outside the slim model's two layers and the two swatches. (That every face of the first
            # layer is opaque is checked with the rest of the cast, below.)
            alpha=im.getchannel('A')
            for box in [(0,0,8,8),(24,0,32,8)]+[box for dims in BOY_NETS for box in net(*dims).values()]:alpha.paste(0,tuple(round(v*4) for v in box))
            assert alpha.getextrema()==(0,0),('The boy is painted outside his model',path)
    # 0.4.591: the ink on the Truant's hands, painted as stains at the owner's request ("truant's hands have blue specks"). His two
    # sheets are later than the 0.4.100 catalogue; each supersedes only its own previous painting, with its size and opacity kept.
    # No ink on them stands alone: every pixel of it touches another, so it is a stain and not a speck; and none of the old bright
    # ink is left.
    truant={r['path']:r for r in json.loads(TRUANT_REVIEW.read_text())['repainted']}
    assert set(truant)==TRUANT_PATHS
    for path,row in truant.items():
        raw=read(path);assert hashlib.sha256(raw).hexdigest()==row['sha256'],('The Truant changed since his ink was repainted',path)
        im=Image.open(BytesIO(raw)).convert('RGBA');assert list(im.size)==row['size'],path
        assert hashlib.sha256(im.getchannel('A').tobytes()).hexdigest()==row['alpha_sha256']==row['previous_alpha_sha256'],('The Truant\'s opacity changed',path)
        half=im.convert('RGB').resize((im.width//2,im.height//2),Image.Resampling.NEAREST)
        ink={(x,y) for y in range(half.height) for x in range(half.width) if half.getpixel((x,y))==rgb(TRUANT_INK)}
        assert ink and all(any((x+dx,y+dy) in ink for dx,dy in ((1,0),(-1,0),(0,1),(0,-1))) for x,y in ink),('A speck of ink on the Truant',path)
        assert not any(colour==(0x2c,0x38,0x58) for _,colour in half.getcolors(half.width*half.height)),('The old bright ink is on the Truant',path)
    wrong=swimsuits(lambda name:Image.open(BytesIO(read('src/main/resources/assets/the_oldest_house/textures/entity/'+name+'.png'))).convert('RGBA'))
    assert not wrong,('A swimsuit that is not the same suit from every side',wrong)
    # Check the exact cell order the renderer reads, both in resources and in the packaged mod.
    from draw_ensemble_faces import build as paint_faces
    expected=paint_faces()
    with Image.open(BytesIO(read('src/main/resources/assets/the_oldest_house/textures/entity/ensemble_faces.png'))) as atlas:
        assert atlas.size==expected.size and atlas.convert('RGBA').tobytes()==expected.tobytes(),'Stale speech and blink atlas'
    for name,look in LOOKS.items():
        path='src/main/resources/assets/the_oldest_house/textures/entity/'+name+'.png'
        im=Image.open(BytesIO(read(path))).convert('RGBA')
        if look.cut=='bob' or look.mark=='winter':
            # The second layer must meet the crown on all sides and leave the brows and lids clear.
            alpha=im.getchannel('A')
            assert alpha.crop((128,32,256,34)).getextrema()==(255,255),('Detached hair or cap',name)
            assert alpha.crop((160,42,192,52)).getextrema()==(0,0),('Hidden expression',name)
        # Every authored pixel exports as an exact 2x2 square. No antialiased portrait detail survives.
        half=im.resize((im.width//2,im.height//2),Image.Resampling.NEAREST)
        assert half.resize(im.size,Image.Resampling.NEAREST).tobytes()==im.tobytes(),('Off-grid art',name)
        for box in [(0,0,8,8),(24,0,32,8)]:
            swatch=im.crop(tuple(v*4 for v in box))
            assert len(swatch.getcolors(swatch.width*swatch.height))==1 and swatch.getchannel('A').getextrema()==(255,255),('Broken elbow/knee swatch',name)
        arms=3 if name.startswith('lake_witch') or name=='caged_child' else 4
        for cube in [net(0,0,8,8,8),net(16,16,8,12,4),net(40,16,arms,12,4),net(0,16,4,12,4),net(32,48,arms,12,4),net(16,48,4,12,4)]:
            for face,box in cube.items():
                rect=tuple(round(v*4) for v in box);alpha=im.getchannel('A').crop(rect)
                assert alpha.getextrema()==(255,255),('Unpainted native base face',name,face,box)
    from draw_backseat_stowaway import NETS, net as creature_net
    neck=Image.open(BytesIO(read('src/main/resources/assets/the_oldest_house/textures/entity/uncanny_bent_neck.png'))).convert('RGBA')
    for box in net(0,32,2,4,2).values():assert neck.crop(tuple(v*4 for v in box)).getchannel('A').getextrema()==(255,255),'injured neck has an opaque dedicated net'
    creature=Image.open(BytesIO(read('src/main/resources/assets/the_oldest_house/textures/entity/backseat_stowaway.png'))).convert('RGBA')
    assert creature.size==(256,256)
    native=creature.resize((64,64),Image.Resampling.NEAREST)
    assert native.resize(creature.size,Image.Resampling.NEAREST).tobytes()==creature.tobytes(),'Off-grid Backseat creature'
    for name,dims in NETS.items():
        for face,box in creature_net(*dims).items():
            assert native.getchannel('A').crop(box).getextrema()==(255,255),('Unpainted creature face',name,face)
    runtime=json.loads(read('src/main/resources/assets/the_oldest_house/character_art.json'))
    assert runtime==entries(),'Native review catalog differs from the actual production mesh selection'
    assert {r['name'] for r in runtime if r['model']=='borrasca'}=={'borrasca_'+p for p in ('kyle','kimber','sheriff','prescott','worker','worker_two','eli','wren','kelly_grown','dana','dana_aside','dana_scream')}
    print(f"Verified {len(changed)} catalogued paintings including {len(FAMILY_PATHS)} refreshed family sheets, {len(runtime)} human model selections including Drisking, all opaque native base faces and {len(review['unchanged_png_sha256'])} unchanged historical PNGs.")
    if packaged:packaged.close()


if __name__=='__main__':main()
